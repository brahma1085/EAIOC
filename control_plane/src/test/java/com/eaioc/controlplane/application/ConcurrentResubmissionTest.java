package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.ExecutionTestSupport.command;
import static com.eaioc.controlplane.application.ExecutionTestSupport.constrained;
import static com.eaioc.controlplane.application.ExecutionTestSupport.policy;
import static com.eaioc.controlplane.application.ExecutionTestSupport.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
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
 * Atomic request admission (process-local). The ledger existence check alone is best-effort (a second
 * caller could pass it before the first writes its entry and both reach the provider -- the former
 * characterization of this class). {@code CentralExecutionLayer} now holds an atomic in-flight
 * reservation per (tenant, request) from admission until the outcome is final, so a concurrent
 * same-identity caller is rejected before any work and the provider is reached once. The latch-gated
 * port makes the interleaving deterministic (no sleeps).
 */
class ConcurrentResubmissionTest {

    /** TEST ONLY: the first caller blocks inside the provider until released; records provider calls. */
    static final class GatedPort implements ExecutionPort {
        final CountDownLatch inside = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        final AtomicInteger calls = new AtomicInteger();

        @Override
        public ExecutionResult invoke(ExecutionRequest r) {
            calls.incrementAndGet();
            inside.countDown();
            try {
                release.await(10, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return new ExecutionResult(r.requestId(), r.providerId(), r.modelId(), "four",
                ExecutionResult.FinishReason.STOP, new ExecutionUsage(30, 5, 0L, 0L), 10L, null, 0L, 0L);
        }
    }

    @Test
    void concurrentSameRequest_secondCallerIsRejectedInFlight_providerInvokedExactlyOnce() throws Exception {
        GatedPort port = new GatedPort();
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port))) {
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);
            ExecutionCommand cmd = command(request("req-atomic", "tenant-a", "hello", constrained()), policy("tenant-a"));
            ExecutorService pool = Executors.newFixedThreadPool(2);
            try {
                Future<ExecutionOutcome> first = pool.submit(() -> layer.execute(cmd));
                assertTrue(port.inside.await(10, TimeUnit.SECONDS), "first caller is inside the provider");

                ExecutionOutcome second = pool.submit(() -> layer.execute(cmd)).get(10, TimeUnit.SECONDS);
                assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, second.status());
                assertEquals(List.of("DUPLICATE_REQUEST_IN_FLIGHT"), second.reasonCodes());
                assertEquals(false, second.providerInvoked());
                assertEquals(1, port.calls.get(), "the provider was reached once");

                port.release.countDown();
                assertEquals(ExecutionOutcome.Status.COMPLETED, first.get(10, TimeUnit.SECONDS).status());
                assertEquals(1, port.calls.get());
                assertEquals(1, c.getBean(ExecutionMeasurementStore.class).find("tenant-a", "req-atomic")
                    .orElseThrow().attemptCount());
                // after completion the id is protected by the ledger entry (Q9: completed duplicate rejected)
                ExecutionOutcome later = layer.execute(cmd);
                assertEquals(List.of("DUPLICATE_REQUEST_ID"), later.reasonCodes());
                assertEquals(1, port.calls.get());
            } finally {
                port.release.countDown();
                pool.shutdownNow();
            }
        }
    }

    @Test
    void reservationIsPerTenantAndRequest_distinctIdentitiesAreNotBlocked() throws Exception {
        GatedPort port = new GatedPort();
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port))) {
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);
            ExecutorService pool = Executors.newFixedThreadPool(2);
            try {
                Future<ExecutionOutcome> a = pool.submit(() -> layer.execute(
                    command(request("req-x", "tenant-a", "hello", constrained()), policy("tenant-a"))));
                assertTrue(port.inside.await(10, TimeUnit.SECONDS));
                port.release.countDown();   // later callers pass straight through
                ExecutionOutcome otherTenant = layer.execute(
                    command(request("req-x", "tenant-b", "hello", constrained()), policy("tenant-b")));
                ExecutionOutcome otherRequest = layer.execute(
                    command(request("req-y", "tenant-a", "hello", constrained()), policy("tenant-a")));
                assertEquals(ExecutionOutcome.Status.COMPLETED, a.get(10, TimeUnit.SECONDS).status());
                assertEquals(ExecutionOutcome.Status.COMPLETED, otherTenant.status());
                assertEquals(ExecutionOutcome.Status.COMPLETED, otherRequest.status());
                assertEquals(3, port.calls.get());
            } finally {
                port.release.countDown();
                pool.shutdownNow();
            }
        }
    }

    @Test
    void reservationIsReleasedWhenThePortThrows_theNextCallIsNeverRejectedInFlight() {
        AtomicInteger calls = new AtomicInteger();
        ExecutionPort throwing = r -> {
            calls.incrementAndGet();
            throw new IllegalStateException("adapter defect");
        };
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(throwing))) {
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);
            ExecutionCommand cmd = command(request("req-thr", "tenant-a", "hello", constrained()), policy("tenant-a"));
            assertEquals(ExecutionOutcome.Status.PROVIDER_FAILED, layer.execute(cmd).status());
            ExecutionOutcome again = layer.execute(cmd);
            assertEquals(List.of("DUPLICATE_REQUEST_ID"), again.reasonCodes(),
                "uncertain outcome: id consumed by its ledger entry, not stuck in flight");
            assertEquals(1, calls.get());
        }
    }

    @Test
    void reservationIsReleasedWhenTheCallEndsAnyWay_soAPreProviderStopIsResubmittable() {
        // no provider configured -> refused before any provider work; the id must not stay reserved
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(null))) {
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);
            ExecutionCommand cmd = command(request("req-rel", "tenant-a", "hello", constrained()), policy("tenant-a"));
            assertEquals(ExecutionOutcome.Status.NO_PROVIDER, layer.execute(cmd).status());
            assertEquals(ExecutionOutcome.Status.NO_PROVIDER, layer.execute(cmd).status(), "not stuck as in-flight");
        }
    }

}
