package com.eaioc.controlplane.accounting.measurement;

import static com.eaioc.controlplane.accounting.measurement.MeasurementTestFixtures.executionEntry;
import static com.eaioc.controlplane.accounting.measurement.MeasurementTestFixtures.tokens;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.ledger.DuplicateLedgerEntryException;
import com.eaioc.controlplane.accounting.ledger.LedgerCostReporter;
import com.eaioc.controlplane.accounting.ledger.MissingTenantIdException;
import com.eaioc.controlplane.accounting.measurement.MeasurementAttempt.Outcome;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * {@code REM-P0.1.B-03} acceptance for the execution measurement record store: "Retry attempts are
 * recorded inside one record and never as extra entries", per-attempt provenance round-trip, and
 * "tenant isolation of the record store", with the Failure-Path "attempt-count with a failed attempt".
 */
class ExecutionMeasurementStoreTest {

    private final ExecutionMeasurementStore store = new ExecutionMeasurementStore();

    // ------------------------------------------------------------------ retries inside one record

    @Test
    void theFirstAttempt_createsTheOneRecord_numberedOne() {
        ExecutionMeasurementRecord record =
            store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));

        assertThat(record.tenantId()).isEqualTo("tenant-a");
        assertThat(record.requestId()).isEqualTo("request-1");
        assertThat(record.attemptCount()).isEqualTo(1);
        assertThat(record.attempts().get(0).attemptNumber()).isEqualTo(1);
        assertThat(record.attempts().get(0).outcome()).isEqualTo(Outcome.SUCCEEDED);
        assertThat(store.find("tenant-a", "request-1")).contains(record);
    }

    @Test
    void aFailedAttemptFollowedBySuccessfulRetry_isTwoAttemptsInsideOneRecord() {
        store.recordAttempt("tenant-a", "request-1", Outcome.FAILED, Map.of());
        ExecutionMeasurementRecord record =
            store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));

        assertThat(record.attemptCount()).isEqualTo(2);
        assertThat(record.attempts()).extracting(MeasurementAttempt::outcome)
            .containsExactly(Outcome.FAILED, Outcome.SUCCEEDED);
        assertThat(record.attempts()).extracting(MeasurementAttempt::attemptNumber).containsExactly(1, 2);
    }

    @Test
    void multipleRetries_areNumberedInOrder_insideTheSameRecord() {
        store.recordAttempt("tenant-a", "request-1", Outcome.FAILED, Map.of());
        store.recordAttempt("tenant-a", "request-1", Outcome.FAILED, Map.of());
        ExecutionMeasurementRecord record =
            store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));

        assertThat(record.attemptCount()).isEqualTo(3);
        assertThat(record.attempts()).extracting(MeasurementAttempt::attemptNumber).containsExactly(1, 2, 3);
        assertThat(record.attempts()).extracting(MeasurementAttempt::outcome)
            .containsExactly(Outcome.FAILED, Outcome.FAILED, Outcome.SUCCEEDED);
    }

    @Test
    void allAttemptsFailing_leavesOneRecordHoldingEveryFailedAttempt_andNoSuccess() {
        store.recordAttempt("tenant-a", "request-1", Outcome.FAILED, Map.of());
        store.recordAttempt("tenant-a", "request-1", Outcome.FAILED, Map.of());
        ExecutionMeasurementRecord record = store.recordAttempt("tenant-a", "request-1", Outcome.FAILED, Map.of());

        assertThat(record.attemptCount()).isEqualTo(3);
        assertThat(record.attempts()).extracting(MeasurementAttempt::outcome).containsOnly(Outcome.FAILED);
    }

    @Test
    void retriesAndTheLedgerAreIndependent_oneLogicalExecutionStillYieldsExactlyOneLedgerEntry() {
        CostLedgerStore ledger = new CostLedgerStore();
        ExecutionLedgerWriter writer = new ExecutionLedgerWriter(ledger);
        LedgerCostReporter reporter = new LedgerCostReporter(ledger);

        store.recordAttempt("tenant-a", "request-1", Outcome.FAILED, Map.of());
        store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));

        // the measurement store is entirely separate from the ledger: nothing was written to it
        assertThat(writer.findExisting("tenant-a", "request-1")).isEmpty();

        // one logical execution => one ledger entry, however many attempts the record holds
        writer.write(executionEntry("tenant-a", "request-1", true, 100L));
        assertThat(reporter.getRequestCost("request-1", "tenant-a")).isPresent();
        assertThat(store.find("tenant-a", "request-1").orElseThrow().entryId())
            .isEqualTo(writer.findExisting("tenant-a", "request-1").orElseThrow().entryId());
    }

    @Test
    void aRejectedDuplicateLedgerWrite_doesNotBlockRecordingTheIncurredAttempt() {
        CostLedgerStore ledger = new CostLedgerStore();
        ExecutionLedgerWriter writer = new ExecutionLedgerWriter(ledger);
        store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));
        writer.write(executionEntry("tenant-a", "request-1", true, 100L));

        // the concurrent duplicate: the second provider call happened, its ledger write is rejected
        assertThatThrownBy(() -> writer.write(executionEntry("tenant-a", "request-1", true, 100L)))
            .isInstanceOf(DuplicateLedgerEntryException.class);
        ExecutionMeasurementRecord record =
            store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));

        // the incurred-cost fact is kept (as a further attempt; this record cannot tell it from a retry)
        assertThat(record.attemptCount()).isEqualTo(2);
    }

    // ------------------------------------------------------------------ provenance round trip, never zero

    @Test
    void perAttemptProvenance_roundTrips_andAnUnmeasuredValueNeverBecomesZero() {
        Map<String, Measurement> first = Map.of(
            "input_tokens", Measurement.measured(BigDecimal.valueOf(100), "tokens"),
            "output_tokens", Measurement.estimated(BigDecimal.valueOf(20), "tokens"),
            "cost", Measurement.notMeasured("USD"));
        Map<String, Measurement> second = Map.of(
            "input_tokens", Measurement.measured(BigDecimal.valueOf(100), "tokens"),
            "cost", Measurement.derived(new BigDecimal("0.0105"), "USD", List.of("input_tokens", "rate_card")));
        store.recordAttempt("tenant-a", "request-1", Outcome.FAILED, first);
        store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, second);

        ExecutionMeasurementRecord record = store.find("tenant-a", "request-1").orElseThrow();
        Map<String, Measurement> a1 = record.attempts().get(0).measurements();
        Map<String, Measurement> a2 = record.attempts().get(1).measurements();

        assertThat(a1.get("input_tokens").provenance()).isEqualTo(Measurement.Provenance.DIRECTLY_MEASURED);
        assertThat(a1.get("output_tokens").provenance()).isEqualTo(Measurement.Provenance.ESTIMATED);
        assertThat(a1.get("cost").provenance()).isEqualTo(Measurement.Provenance.NOT_MEASURED);
        assertThat(a1.get("cost").value()).as("unmeasured is never zero").isNull();
        assertThat(a2.get("cost").provenance()).isEqualTo(Measurement.Provenance.DERIVED);
        assertThat(a2.get("cost").derivedFrom()).containsExactly("input_tokens", "rate_card");
        assertThat(a2.get("cost").value()).isEqualByComparingTo("0.0105");
        // a name that was never recorded for an attempt is simply absent, never defaulted to zero
        assertThat(a2).doesNotContainKey("output_tokens");
    }

    @Test
    void anInvalidAttempt_isRejected_andLeavesTheStoreUnchanged() {
        store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));
        Map<String, Measurement> laundering = Map.of(
            "input_tokens", Measurement.notMeasured("tokens"),
            "cost", Measurement.derived(BigDecimal.TEN, "USD", List.of("input_tokens")));

        assertThatThrownBy(() -> store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, laundering))
            .isInstanceOf(IllegalArgumentException.class);

        assertThat(store.find("tenant-a", "request-1").orElseThrow().attemptCount()).isEqualTo(1);
        // and the next valid attempt is numbered 2, not 3
        assertThat(store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(1, 1)).attemptCount())
            .isEqualTo(2);
    }

    @Test
    void aFirstAttemptThatIsInvalid_createsNoRecordAtAll() {
        assertThatThrownBy(() -> store.recordAttempt("tenant-a", "request-1", null, Map.of()))
            .isInstanceOf(NullPointerException.class);

        assertThat(store.find("tenant-a", "request-1")).isEmpty();
    }

    // ------------------------------------------------------------------ tenant isolation

    @Test
    void sameRequestIdUnderTwoTenants_isTwoIndependentRecords() {
        store.recordAttempt("tenant-a", "shared-request", Outcome.FAILED, Map.of());
        store.recordAttempt("tenant-a", "shared-request", Outcome.SUCCEEDED, tokens(100, 20));
        store.recordAttempt("tenant-b", "shared-request", Outcome.SUCCEEDED, tokens(7, 7));

        assertThat(store.find("tenant-a", "shared-request").orElseThrow().attemptCount()).isEqualTo(2);
        ExecutionMeasurementRecord b = store.find("tenant-b", "shared-request").orElseThrow();
        assertThat(b.attemptCount()).isEqualTo(1);
        assertThat(b.tenantId()).isEqualTo("tenant-b");
        assertThat(b.attempts().get(0).measurements().get("input_tokens").value()).isEqualByComparingTo("7");
    }

    @Test
    void crossTenantRead_returnsNothing_neverAnotherTenantsRecord() {
        store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));

        assertThat(store.find("tenant-b", "request-1")).isEmpty();
        assertThat(store.find("tenant-never-seen", "request-1")).isEmpty();
    }

    @Test
    void anotherTenantsAttempts_neverAttachToThisTenantsRecord() {
        store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));
        store.recordAttempt("tenant-b", "request-1", Outcome.FAILED, Map.of());

        assertThat(store.find("tenant-a", "request-1").orElseThrow().attemptCount()).isEqualTo(1);
        assertThat(store.find("tenant-a", "request-1").orElseThrow().attempts().get(0).outcome())
            .isEqualTo(Outcome.SUCCEEDED);
    }

    @Test
    void nullOrBlankTenantOrRequest_isRejected_onEveryOperation() {
        assertThatThrownBy(() -> store.recordAttempt(null, "r", Outcome.SUCCEEDED, Map.of()))
            .isInstanceOf(MissingTenantIdException.class);
        assertThatThrownBy(() -> store.recordAttempt(" ", "r", Outcome.SUCCEEDED, Map.of()))
            .isInstanceOf(MissingTenantIdException.class);
        assertThatThrownBy(() -> store.recordAttempt("t", " ", Outcome.SUCCEEDED, Map.of()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> store.find(null, "r")).isInstanceOf(MissingTenantIdException.class);
        assertThatThrownBy(() -> store.find("t", null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void publicSurface_hasNoListAll_andEveryMethodTakesAStringIdentifierFirst() {
        // mirrors CostLedgerTenantIsolationTest's structural guard for the ledger store. It proves the
        // surface is exactly {recordAttempt, find} with a String first parameter; that the first String
        // is the TENANT is proven behaviorally by the cross-tenant tests above, not by this check.
        Set<String> declared = new HashSet<>();
        for (Method m : ExecutionMeasurementStore.class.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                declared.add(m.getName());
                assertThat(m.getParameterTypes()[0]).as(m.getName() + " first parameter is tenantId").isEqualTo(String.class);
            }
        }
        assertThat(declared).containsExactlyInAnyOrder("recordAttempt", "find");
        assertThat(ExecutionMeasurementStore.class.getMethods())
            .filteredOn(m -> m.getDeclaringClass() == ExecutionMeasurementStore.class)
            .extracting(Method::getName)
            .containsExactlyInAnyOrder("recordAttempt", "find");
    }

    // ------------------------------------------------------------------ snapshots and concurrency

    @Test
    void returnedRecords_areImmutableSnapshots() {
        ExecutionMeasurementRecord afterFirst =
            store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));
        store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(1, 1));

        assertThat(afterFirst.attemptCount()).as("an earlier snapshot never changes").isEqualTo(1);
        assertThatThrownBy(() -> afterFirst.attempts().add(afterFirst.attempts().get(0)))
            .isInstanceOf(UnsupportedOperationException.class);
        assertThat(store.find("tenant-a", "request-1").orElseThrow().attemptCount()).isEqualTo(2);
    }

    @Test
    void concurrentAttempts_areAllRecordedInOneRecord_withDistinctConsecutiveNumbers() throws Exception {
        final int threads = 32;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<ExecutionMeasurementRecord>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                go.await();
                return store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(1, 1));
            }));
        }
        assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
        go.countDown();
        Set<Integer> returnedCounts = new HashSet<>();
        for (Future<ExecutionMeasurementRecord> f : futures) {
            returnedCounts.add(f.get(20, TimeUnit.SECONDS).attemptCount());
        }
        pool.shutdownNow();

        ExecutionMeasurementRecord record = store.find("tenant-a", "request-1").orElseThrow();
        assertThat(record.attemptCount()).isEqualTo(threads);
        assertThat(record.attempts().stream().map(MeasurementAttempt::attemptNumber).collect(Collectors.toSet()))
            .hasSize(threads);
        assertThat(returnedCounts).as("each caller saw a distinct post-append count").hasSize(threads);
    }

    @Test
    void theRecord_exposesTheLedgerIdentityOfItsExecution() {
        ExecutionMeasurementRecord record =
            store.recordAttempt("tenant-a", "request-1", Outcome.SUCCEEDED, tokens(100, 20));

        assertThat(record.entryId()).isEqualTo(ExecutionEntryIdentity.entryIdFor("tenant-a", "request-1"));
    }

    @Test
    void aRecordMustHoldNumberedAttempts() {
        MeasurementAttempt one = new MeasurementAttempt(1, Outcome.SUCCEEDED, Map.of());
        MeasurementAttempt three = new MeasurementAttempt(3, Outcome.SUCCEEDED, Map.of());

        assertThatThrownBy(() -> new ExecutionMeasurementRecord("t", "r", List.of()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionMeasurementRecord("t", "r", List.of(one, three)))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionMeasurementRecord(" ", "r", List.of(one)))
            .isInstanceOf(MissingTenantIdException.class);
    }
}
