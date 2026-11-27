package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.ExecutionTestSupport.command;
import static com.eaioc.controlplane.application.ExecutionTestSupport.constrained;
import static com.eaioc.controlplane.application.ExecutionTestSupport.policy;
import static com.eaioc.controlplane.application.ExecutionTestSupport.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Characterizes (does not fix) the documented residual of {@code REM-P0.1.B-03}/Q9: the pre-provider
 * existence check is best-effort and not atomic. Two concurrent submissions of the same
 * (tenant, request) can both pass it and both reach the provider; the second ledger write is then
 * rejected. The contract's disposition for that case: one entry stays unchanged, a structured warning
 * is logged by the sanctioned writer, no response is returned for the loser, no savings are claimed,
 * and the incurred-cost fact is not silently lost (the attempt stays in the measurement record).
 */
class ConcurrentResubmissionTest {

    /** TEST ONLY: holds both callers inside the provider until both have passed the existence check. */
    static final class RendezvousPort implements ExecutionPort {
        final CountDownLatch bothInside = new CountDownLatch(2);
        final AtomicInteger calls = new AtomicInteger();

        @Override
        public ExecutionResult invoke(ExecutionRequest r) {
            calls.incrementAndGet();
            bothInside.countDown();
            try {
                bothInside.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return new ExecutionResult(r.requestId(), r.providerId(), r.modelId(), "four",
                ExecutionResult.FinishReason.STOP, new ExecutionUsage(30, 5, 0L, 0L), 10L, null, 0L, 0L);
        }
    }

    @Test
    void concurrentSameRequest_bothReachTheProvider_theLoserFailsClosedAndNoAccountingIsLost() throws Exception {
        RendezvousPort port = new RendezvousPort();
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port))) {
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);
            ExecutionCommand cmd = command(request("req-cc", "tenant-a", "hello", constrained()), policy("tenant-a"));
            ExecutorService pool = Executors.newFixedThreadPool(2);
            try {
                List<Future<ExecutionOutcome>> futures = new ArrayList<>();
                for (int i = 0; i < 2; i++) {
                    futures.add(pool.submit(() -> layer.execute(cmd)));
                }
                List<ExecutionOutcome> outcomes = new ArrayList<>();
                for (Future<ExecutionOutcome> f : futures) {
                    outcomes.add(f.get(20, TimeUnit.SECONDS));
                }
                long completed = outcomes.stream().filter(o -> o.status() == ExecutionOutcome.Status.COMPLETED).count();
                ExecutionOutcome loser = outcomes.stream()
                    .filter(o -> o.status() != ExecutionOutcome.Status.COMPLETED).findFirst().orElseThrow();

                assertEquals(2, port.calls.get());               // the residual: both reached the provider
                assertEquals(1, completed);                      // exactly one response is ever returned
                assertEquals(ExecutionOutcome.Status.FAILED_CLOSED, loser.status());
                assertEquals(List.of("ACCOUNTING_RECORD_FAILED"), loser.reasonCodes());
                assertNull(loser.output());
                assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-cc").isPresent());
                // the incurred-cost fact of both attempts is retained in the measurement record
                assertEquals(2, c.getBean(ExecutionMeasurementStore.class).find("tenant-a", "req-cc")
                    .orElseThrow().attemptCount());
            } finally {
                pool.shutdownNow();
            }
        }
    }
}
