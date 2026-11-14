package com.eaioc.controlplane.accounting.measurement;

import static com.eaioc.controlplane.accounting.measurement.MeasurementTestFixtures.SECRET;
import static com.eaioc.controlplane.accounting.measurement.MeasurementTestFixtures.entryWithId;
import static com.eaioc.controlplane.accounting.measurement.MeasurementTestFixtures.executionEntry;
import static com.eaioc.controlplane.accounting.measurement.MeasurementTestFixtures.executionEntryWithSecretContent;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.ledger.DuplicateLedgerEntryException;
import com.eaioc.controlplane.accounting.ledger.MissingTenantIdException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

/**
 * {@code REM-P0.1.B-03} acceptance for the sanctioned write path and existence check: "A second write
 * through the sanctioned path is rejected and leaves the first entry retrievable and unchanged, and the
 * existence check reports the first entry so a caller can reject a resubmission before executing."
 * Uses the real {@link CostLedgerStore}; nothing is mocked.
 */
class ExecutionLedgerWriterTest {

    private final CostLedgerStore store = new CostLedgerStore();
    private final ExecutionLedgerWriter writer = new ExecutionLedgerWriter(store);

    private Logger writerLogger;
    private ListAppender<ILoggingEvent> logs;

    @BeforeEach
    void attachLogAppender() {
        writerLogger = (Logger) LoggerFactory.getLogger(ExecutionLedgerWriter.class);
        logs = new ListAppender<>();
        logs.start();
        writerLogger.addAppender(logs);
    }

    @AfterEach
    void detachLogAppender() {
        writerLogger.detachAppender(logs);
    }

    @Test
    void firstWrite_succeeds_andIsReadableUnderTheDeterministicIdentity() {
        CostLedgerEntry entry = executionEntry("tenant-a", "request-1", true, 1000L);

        writer.write(entry);

        assertThat(store.read("tenant-a", ExecutionEntryIdentity.entryIdFor("tenant-a", "request-1"))).contains(entry);
        assertThat(writer.findExisting("tenant-a", "request-1")).contains(entry);
        assertThat(logs.list).as("a successful write emits no writer warning").isEmpty();
    }

    @Test
    void existenceCheck_beforeAnyWrite_isEmpty() {
        assertThat(writer.findExisting("tenant-a", "request-1")).isEmpty();
    }

    @Test
    void duplicateResubmission_isRejected_andTheFirstEntryStaysRetrievableAndUnchanged() {
        CostLedgerEntry first = executionEntry("tenant-a", "request-1", true, 1000L);
        CostLedgerEntry resubmission = executionEntry("tenant-a", "request-1", true, 9999L);
        writer.write(first);

        assertThatThrownBy(() -> writer.write(resubmission)).isInstanceOf(DuplicateLedgerEntryException.class);

        assertThat(writer.findExisting("tenant-a", "request-1")).contains(first);
        assertThat(writer.findExisting("tenant-a", "request-1").orElseThrow().actualInputTokens()).isEqualTo(1000L);
        assertThat(store.read("tenant-a", first.entryId())).contains(first);
    }

    @Test
    void existenceCheck_reportsTheFirstEntry_soACallerCanRejectBeforeCallingTheProvider() {
        writer.write(executionEntry("tenant-a", "request-1", true, 1000L));

        assertThat(writer.findExisting("tenant-a", "request-1")).isPresent();
        assertThat(writer.findExisting("tenant-a", "request-2")).isEmpty();
    }

    @Test
    void nonConformingEntryId_isRejected_andNothingIsWritten() {
        CostLedgerEntry arbitraryId = entryWithId("some-arbitrary-id", "tenant-a", "request-1", true);

        assertThatThrownBy(() -> writer.write(arbitraryId)).isInstanceOf(ExecutionEntryIdMismatchException.class);

        assertThat(store.read("tenant-a", "some-arbitrary-id")).isEmpty();
        assertThat(writer.findExisting("tenant-a", "request-1")).isEmpty();
    }

    @Test
    void anIdentityBelongingToAnotherPair_isRejectedToo() {
        String otherPairsIdentity = ExecutionEntryIdentity.entryIdFor("tenant-a", "request-OTHER");

        assertThatThrownBy(() -> writer.write(entryWithId(otherPairsIdentity, "tenant-a", "request-1", true)))
            .isInstanceOf(ExecutionEntryIdMismatchException.class);
        assertThatThrownBy(() -> writer.write(entryWithId(
                ExecutionEntryIdentity.entryIdFor("tenant-b", "request-1"), "tenant-a", "request-1", true)))
            .isInstanceOf(ExecutionEntryIdMismatchException.class);
    }

    @Test
    void nullEntry_isRejected() {
        assertThatThrownBy(() -> writer.write(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void nullOrBlankTenant_isRejected_onTheExistenceCheck() {
        assertThatThrownBy(() -> writer.findExisting(null, "request-1")).isInstanceOf(MissingTenantIdException.class);
        assertThatThrownBy(() -> writer.findExisting(" ", "request-1")).isInstanceOf(MissingTenantIdException.class);
        assertThatThrownBy(() -> writer.findExisting("tenant-a", " ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aLedgerEntryWithoutATenant_cannotEvenBeConstructed() {
        assertThatThrownBy(() -> executionEntry(" ", "request-1", true, 1000L))
            .isInstanceOf(MissingTenantIdException.class);
    }

    @Test
    void sameRequestIdUnderTwoTenants_bothWriteIndependently() {
        CostLedgerEntry a = executionEntry("tenant-a", "shared-request", true, 1000L);
        CostLedgerEntry b = executionEntry("tenant-b", "shared-request", true, 2000L);

        writer.write(a);
        writer.write(b);

        assertThat(writer.findExisting("tenant-a", "shared-request")).contains(a);
        assertThat(writer.findExisting("tenant-b", "shared-request")).contains(b);
    }

    @Test
    void crossTenantExistenceCheck_neverObservesAnotherTenantsEntry() {
        writer.write(executionEntry("tenant-a", "request-1", true, 1000L));

        assertThat(writer.findExisting("tenant-b", "request-1")).isEmpty();
        assertThat(writer.findExisting("tenant-never-seen", "request-1")).isEmpty();
    }

    @Test
    void duplicateRejection_emitsOneStructuredWarning_withIdentifiersAndNeverContent() {
        writer.write(executionEntryWithSecretContent("tenant-a", "request-77"));

        assertThatThrownBy(() -> writer.write(executionEntryWithSecretContent("tenant-a", "request-77")))
            .isInstanceOf(DuplicateLedgerEntryException.class);

        assertThat(logs.list).hasSize(1);
        ILoggingEvent event = logs.list.get(0);
        String line = event.getFormattedMessage();
        assertThat(event.getLevel()).isEqualTo(Level.WARN);
        assertThat(line).contains("event_type=EXECUTION_ENTRY_DUPLICATE_REJECTED");
        assertThat(line).contains("message=\"duplicate execution ledger entry rejected; first entry unchanged\"");
        assertThat(line).contains("tenant_id=tenant-a");
        assertThat(line).contains("request_id=request-77");
        assertThat(line).contains("entry_id=" + ExecutionEntryIdentity.entryIdFor("tenant-a", "request-77"));
        assertThat(line).contains("savings_claim=none");
        assertThat(line).contains("first_entry_unchanged=true");
        assertThat(line).as("log lines never carry request content").doesNotContain(SECRET);
    }

    @Test
    void concurrentDuplicateSubmissions_exactlyOneWinsPerTenant_andTheLedgerHoldsOneEntryEach() throws Exception {
        final int threadsA = 16;
        final int threadsB = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threadsA + threadsB);
        CountDownLatch ready = new CountDownLatch(threadsA + threadsB);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger winsA = new AtomicInteger();
        AtomicInteger duplicatesA = new AtomicInteger();
        AtomicInteger winsB = new AtomicInteger();
        AtomicInteger duplicatesB = new AtomicInteger();
        List<CostLedgerEntry> winnersA = java.util.Collections.synchronizedList(new ArrayList<>());
        List<CostLedgerEntry> winnersB = java.util.Collections.synchronizedList(new ArrayList<>());
        List<Future<?>> futures = new ArrayList<>();

        // the SAME request id under two tenants (SCN-TEN-003): they must never interfere
        for (int i = 0; i < threadsA; i++) {
            final long tokens = 1000L + i;
            futures.add(pool.submit(() -> submit(ready, go, executionEntry("tenant-a", "shared-request", true, tokens),
                winsA, duplicatesA, winnersA)));
        }
        for (int i = 0; i < threadsB; i++) {
            final long tokens = 5000L + i;
            futures.add(pool.submit(() -> submit(ready, go, executionEntry("tenant-b", "shared-request", true, tokens),
                winsB, duplicatesB, winnersB)));
        }
        assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
        go.countDown();
        for (Future<?> f : futures) {
            f.get(20, TimeUnit.SECONDS);
        }
        pool.shutdownNow();

        assertThat(winsA.get()).as("exactly one winner for tenant-a").isEqualTo(1);
        assertThat(duplicatesA.get()).isEqualTo(threadsA - 1);
        assertThat(winsB.get()).as("exactly one winner for tenant-b").isEqualTo(1);
        assertThat(duplicatesB.get()).isEqualTo(threadsB - 1);
        assertThat(writer.findExisting("tenant-a", "shared-request")).contains(winnersA.get(0));
        assertThat(writer.findExisting("tenant-b", "shared-request")).contains(winnersB.get(0));
        // every losing write produced exactly one structured warning, no more
        assertThat(logs.list).hasSize((threadsA - 1) + (threadsB - 1));
    }

    private void submit(
            CountDownLatch ready,
            CountDownLatch go,
            CostLedgerEntry entry,
            AtomicInteger wins,
            AtomicInteger duplicates,
            List<CostLedgerEntry> winners) {
        ready.countDown();
        try {
            go.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return;
        }
        try {
            writer.write(entry);
            wins.incrementAndGet();
            winners.add(entry);
        } catch (DuplicateLedgerEntryException duplicate) {
            duplicates.incrementAndGet();
        }
    }
}
