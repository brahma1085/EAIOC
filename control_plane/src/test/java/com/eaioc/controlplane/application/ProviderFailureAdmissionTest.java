package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.ExecutionTestSupport.command;
import static com.eaioc.controlplane.application.ExecutionTestSupport.constrained;
import static com.eaioc.controlplane.application.ExecutionTestSupport.fullyReported;
import static com.eaioc.controlplane.application.ExecutionTestSupport.policy;
import static com.eaioc.controlplane.application.ExecutionTestSupport.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionFailureException.Classification;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Operator-authorized U1+U2: what a classified provider failure does to execution admission. The approved Q9
 * identity ({@code (tenant_id, request_id)}) and the rejection of a completed duplicate are unchanged; only a
 * failure the adapter can prove did not execute leaves the id unconsumed. Nothing here retries.
 */
class ProviderFailureAdmissionTest {

    private static AnnotationConfigApplicationContext ctx(ExecutionPort port) {
        return ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port));
    }

    private static ExecutionOutcome run(AnnotationConfigApplicationContext c, ControlPlaneRequest req) {
        return c.getBean(CentralExecutionLayer.class).execute(command(req, policy(req.tenantId())));
    }

    private static ControlPlaneRequest req(String id) {
        return request(id, "tenant-a", "hello", constrained());
    }

    // ------------------------------------------------------------------ DEFINITELY_NOT_EXECUTED

    @Test
    void definitelyNotExecuted_writesNoEntryNoAttempt_andTheSameIdCanBeResubmitted() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(
            ScriptedExecutionPort.failClassified(Classification.DEFINITELY_NOT_EXECUTED),
            fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest r = req("req-ne");

            ExecutionOutcome first = run(c, r);

            assertEquals(ExecutionOutcome.Status.PROVIDER_FAILED, first.status());
            assertEquals(Classification.DEFINITELY_NOT_EXECUTED, first.providerFailureClassification());
            assertTrue(first.resubmittable());
            assertFalse(first.outcomeUncertain());
            assertFalse(first.providerInvoked(), "the provider provably did not execute");
            assertNull(first.output());
            assertNull(first.producedEntry(), "no usage or cost exists, so no entry is fabricated");
            assertNull(first.reconciliation());
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-ne").isEmpty());
            assertTrue(c.getBean(ExecutionMeasurementStore.class).find("tenant-a", "req-ne").isEmpty(),
                "a non-execution is not a provider attempt");

            ExecutionOutcome second = run(c, r);   // same logical (tenant, request): a caller-driven resubmission

            assertEquals(ExecutionOutcome.Status.COMPLETED, second.status(), second.toString());
            assertNull(second.providerFailureClassification());
            assertEquals(2, port.callCount());
            assertEquals(1, c.getBean(ExecutionMeasurementStore.class).find("tenant-a", "req-ne")
                .orElseThrow().attemptCount(), "the earlier non-execution does not taint the one real attempt");
            // and now the id IS consumed by the completed execution
            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, run(c, r).status());
            assertEquals(2, port.callCount());
        }
    }

    @Test
    void definitelyNotExecuted_isNeverRetriedAutomatically() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(
            ScriptedExecutionPort.failClassified(Classification.DEFINITELY_NOT_EXECUTED),
            fullyReported("would be a silent retry", 1, 1));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ExecutionOutcome o = run(c, req("req-no-auto"));

            assertEquals(ExecutionOutcome.Status.PROVIDER_FAILED, o.status());
            assertEquals(1, port.callCount(), "exactly one provider call: nothing retried by itself");
        }
    }

    // ------------------------------------------------------------------ OUTCOME_UNCERTAIN

    @Test
    void outcomeUncertain_recordsAnUnverifiedEntryWithUsageNotMeasured_neverZero_andLocksTheId() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(
            ScriptedExecutionPort.failClassified(Classification.OUTCOME_UNCERTAIN), fullyReported("never used", 1, 1));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest r = req("req-unc");

            ExecutionOutcome o = run(c, r);

            assertEquals(ExecutionOutcome.Status.PROVIDER_FAILED, o.status());
            assertEquals(Classification.OUTCOME_UNCERTAIN, o.providerFailureClassification());
            assertTrue(o.outcomeUncertain());
            assertFalse(o.resubmittable());
            assertTrue(o.providerInvoked(), "the provider may have executed");
            assertNull(o.output());
            assertFalse(o.producedEntry().entry().verified(), "no false verified usage");
            var prov = o.producedEntry().fieldProvenance();
            assertEquals(Measurement.Provenance.NOT_MEASURED, prov.get("retained.actual_input_tokens"));
            assertEquals(Measurement.Provenance.NOT_MEASURED, prov.get("retained.actual_output_tokens"));
            assertEquals(Measurement.Provenance.NOT_MEASURED, prov.get("retained.actual_cost"),
                "uncertain cost is never presented as zero");

            // blind replay is prevented: the id stays consumed and the provider is not called again
            ExecutionOutcome again = run(c, r);
            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, again.status());
            assertEquals(1, port.callCount());
        }
    }

    @Test
    void anUnclassifiedProviderFailureAndATimeout_areBothOutcomeUncertain() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(
            ScriptedExecutionPort.failProvider(), ScriptedExecutionPort.failTimeout());
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ExecutionOutcome plain = run(c, req("req-plain"));
            ExecutionOutcome timeout = run(c, req("req-timeout"));

            assertEquals(Classification.OUTCOME_UNCERTAIN, plain.providerFailureClassification());
            assertEquals(Classification.OUTCOME_UNCERTAIN, timeout.providerFailureClassification());
            assertEquals(List.of("PROVIDER_ERROR"), plain.reasonCodes());
            assertEquals(List.of("PROVIDER_TIMEOUT"), timeout.reasonCodes());
            assertTrue(plain.outcomeUncertain() && timeout.outcomeUncertain());
        }
    }

    @Test
    void anUntypedFailureFromThePort_isTreatedAsUncertain_neverAsNotExecuted() {
        ExecutionPort defective = (ExecutionRequest request) -> {
            throw new IllegalStateException("adapter defect");
        };
        try (AnnotationConfigApplicationContext c = ctx(defective)) {
            ExecutionOutcome o = run(c, req("req-defect"));

            assertEquals(ExecutionOutcome.Status.PROVIDER_FAILED, o.status());
            assertEquals(List.of("PROVIDER_PORT_FAILURE"), o.reasonCodes());
            assertEquals(Classification.OUTCOME_UNCERTAIN, o.providerFailureClassification());
            assertFalse(o.resubmittable());
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-defect").isPresent());
        }
    }

    @Test
    void aSameIdSubmissionWhileTheFirstIsInFlight_isRejectedInFlight_andNeverConsumesTheId() {
        // Deterministic: while the first submission's provider call is in flight, a second submission of the
        // same id is rejected by the atomic reservation (provider reached once); the first then fails as
        // definitely-not-executed, nothing was written, and the id is genuinely resubmittable.
        java.util.concurrent.atomic.AtomicReference<CentralExecutionLayer> layerRef =
            new java.util.concurrent.atomic.AtomicReference<>();
        ScriptedExecutionPort inner = ScriptedExecutionPort.script(fullyReported("won the race", 10, 2));
        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        ControlPlaneRequest r = req("req-race");
        ExecutionPort racing = (ExecutionRequest request) -> {
            if (calls.incrementAndGet() == 1) {
                ExecutionOutcome concurrent = layerRef.get().execute(command(r, policy("tenant-a")));
                assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, concurrent.status(), concurrent.toString());
                assertEquals(List.of("DUPLICATE_REQUEST_IN_FLIGHT"), concurrent.reasonCodes());
                throw new com.eaioc.controlplane.providers.adapters.ExecutionProviderException(
                    request.requestId(), request.tenantId(), Classification.DEFINITELY_NOT_EXECUTED);
            }
            return inner.invoke(request);
        };
        try (AnnotationConfigApplicationContext c = ctx(racing)) {
            layerRef.set(c.getBean(CentralExecutionLayer.class));

            ExecutionOutcome stale = run(c, r);

            assertTrue(stale.resubmittable());
            assertFalse(stale.providerInvoked(), "means 'the provider did not execute', although the port was called");
            assertFalse(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-race").isPresent(),
                "the rejected concurrent submission consumed nothing");
            assertEquals(ExecutionOutcome.Status.COMPLETED, run(c, r).status(),
                "the resubmission is admitted exactly once");
            assertEquals(2, calls.get(), "one failed call plus one resubmission; the rejected caller never reached the port");
        }
    }

    // ------------------------------------------------------------------ NON_RETRYABLE

    @Test
    void nonRetryable_keepsTheClassification_recordsTheEntry_andDoesNotReleaseTheId() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(
            ScriptedExecutionPort.failClassified(Classification.NON_RETRYABLE), fullyReported("never used", 1, 1));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest r = req("req-nr");

            ExecutionOutcome o = run(c, r);

            assertEquals(Classification.NON_RETRYABLE, o.providerFailureClassification());
            assertFalse(o.resubmittable());
            assertFalse(o.outcomeUncertain(), "NON_RETRYABLE is a different claim from OUTCOME_UNCERTAIN");
            assertTrue(o.providerInvoked());
            assertFalse(o.producedEntry().entry().verified());
            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, run(c, r).status());
            assertEquals(1, port.callCount(), "never retried, never replayed");
        }
    }

    // ------------------------------------------------------------------ success / duplicate / pre-provider unchanged

    @Test
    void aCompletedExecution_hasNoFailureClassification_andItsDuplicateIsStillRejected() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest r = req("req-ok");

            ExecutionOutcome ok = run(c, r);

            assertEquals(ExecutionOutcome.Status.COMPLETED, ok.status(), ok.toString());
            assertNull(ok.providerFailureClassification());
            assertFalse(ok.resubmittable());
            assertFalse(ok.outcomeUncertain());
            assertEquals(ExecutionResult.FinishReason.STOP, ok.providerFinishReason());
            ExecutionOutcome dup = run(c, r);
            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, dup.status());
            assertEquals(List.of("DUPLICATE_REQUEST_ID"), dup.reasonCodes());
            assertNull(dup.providerFailureClassification());
            assertEquals(1, port.callCount());
        }
    }

    @Test
    void aPreProviderRejection_isNotAProviderFailure_andCarriesNoClassification() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("unused", 1, 1));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            // no policy => the pre-execution gate refuses before any provider call
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(command(req("req-pre"), null));

            assertNotEquals(ExecutionOutcome.Status.PROVIDER_FAILED, o.status());
            assertNull(o.providerFailureClassification());
            assertFalse(o.providerInvoked());
            assertEquals(0, port.callCount());
        }
    }

    // ------------------------------------------------------------------ observability

    @Test
    void theCentralLogLine_namesTheClassification_andNeverLeaksPromptOrResponse() {
        Logger logger = (Logger) LoggerFactory.getLogger(CentralExecutionLayer.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            ScriptedExecutionPort port = ScriptedExecutionPort.script(
                ScriptedExecutionPort.failClassified(Classification.DEFINITELY_NOT_EXECUTED));
            try (AnnotationConfigApplicationContext c = ctx(port)) {
                run(c, request("req-log", "tenant-a", "SECRET-PROMPT-TEXT-8841", constrained()));
            }
            ILoggingEvent line = appender.list.stream()
                .filter(e -> e.getFormattedMessage().contains("event_type=CENTRAL_EXECUTION_COMPLETED"))
                .reduce((a, b) -> b).orElseThrow();
            String text = line.getFormattedMessage();
            assertEquals(Level.WARN, line.getLevel());
            assertTrue(text.contains("provider_failure_class=DEFINITELY_NOT_EXECUTED"), text);
            assertTrue(text.contains("provider_invoked=false"), text);
            assertFalse(text.contains("SECRET-PROMPT-TEXT-8841"));
        } finally {
            logger.detachAppender(appender);
        }
    }
}
