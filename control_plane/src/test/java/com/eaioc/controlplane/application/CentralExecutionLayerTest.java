package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.ExecutionTestSupport.MODEL;
import static com.eaioc.controlplane.application.ExecutionTestSupport.PROVIDER;
import static com.eaioc.controlplane.application.ExecutionTestSupport.SECURITY_INSTRUCTION;
import static com.eaioc.controlplane.application.ExecutionTestSupport.command;
import static com.eaioc.controlplane.application.ExecutionTestSupport.constrained;
import static com.eaioc.controlplane.application.ExecutionTestSupport.fullyReported;
import static com.eaioc.controlplane.application.ExecutionTestSupport.policy;
import static com.eaioc.controlplane.application.ExecutionTestSupport.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.benchmarking.BaselineRunner;
import com.eaioc.controlplane.benchmarking.NoBaselineMeasurementException;
import com.eaioc.controlplane.core.schemas.BudgetConstraints;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.policy.context_policy.CostReconciliation;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Integration tests of the REAL production composition root and central execution layer
 * ({@code REM-P0.6.C-01}). The whole chain is real (sanitizer, gates, assembler, output controls,
 * producer, ledger writer, reconciler); only the labelled stand-ins in {@link ExecutionTestSupport}
 * (scripted provider port, test pricing, test tokenizer, test overhead) are substituted.
 */
class CentralExecutionLayerTest {

    private static AnnotationConfigApplicationContext ctx(ScriptedExecutionPort port) {
        return ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port));
    }

    private static CentralExecutionLayer layer(AnnotationConfigApplicationContext c) {
        return c.getBean(CentralExecutionLayer.class);
    }

    // ------------------------------------------------------------------------------ positive path

    @Test
    void firstRequestRunsEndToEnd_throughTheRealChain_andIsRecordedUnverified() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest req = request("req-1", "tenant-a", "what is two plus two?", constrained());

            ExecutionOutcome o = layer(c).execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals("four", o.output().content());
            assertFalse(o.output().truncated());
            assertTrue(o.providerInvoked());
            assertEquals(1, port.callCount());
            // the security-classified instruction survives verbatim into what the provider receives (rule 6)
            String prompt = rawPrompt(port);
            assertTrue(prompt.contains(SECURITY_INSTRUCTION));
            assertTrue(prompt.contains("what is two plus two?"));
            // the effective output limit reaches the provider request
            assertEquals(200, port.receivedRequests().get(0).maxOutputTokens());
            // accounting: one ledger entry, unverified (nothing in P0 measures all 58 members)
            assertNotNull(o.producedEntry());
            assertFalse(o.producedEntry().entry().verified());
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-1").isPresent());
            // reconciliation: the cost was honestly derivable, so it is compared to the established estimate
            assertNotNull(o.reconciliation());
            assertEquals(CostReconciliation.Status.WITHIN_ESTIMATE, o.reconciliation().status());
            // the baseline reader still refuses an unverified entry (no fabricated baseline)
            assertThrows(NoBaselineMeasurementException.class,
                () -> c.getBean(BaselineRunner.class).runBaseline(req));
        }
    }

    @Test
    void warningOnlyRequestProceeds_andTheWarningIsCarriedNotDiscarded() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("ok", 20, 2));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            // no budget: no hard constraint, no output cap resolvable -> advisory estimate warning only
            ControlPlaneRequest req = request("req-w", "tenant-a", "hello", null);

            ExecutionOutcome o = layer(c).execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals(1, port.callCount());
            assertFalse(o.warnings().isEmpty());
            assertEquals("ADVISORY_ESTIMATE_NOT_ESTABLISHED", o.warnings().get(0).ruleId());
            assertFalse(o.producedEntry().entry().verified());
        }
    }

    @Test
    void outputOverTheEffectiveLimitIsTruncatedAndMarked() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("word ".repeat(500), 20, 500));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest req =
                request("req-t", "tenant-a", "tell me a lot", new BudgetConstraints(null, 5, 1.0, null));

            ExecutionOutcome o = layer(c).execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals(5, port.receivedRequests().get(0).maxOutputTokens());
            assertTrue(o.output().truncated());
            assertEquals(5, o.output().finalTokenCount());
        }
    }

    // ------------------------------------------------------------------------------ BLOCK paths

    @Test
    void costCapExceeded_isBlocked_providerNotCalled_noLedgerEntry_andIsResubmittable() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest tight = request("req-b", "tenant-a", "hello", new BudgetConstraints(null, 200, 1e-9, null));

            ExecutionOutcome blocked = layer(c).execute(command(tight, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, blocked.status());
            assertTrue(blocked.reasonCodes().contains("COST_CAP_EXCEEDED"));
            assertFalse(blocked.providerInvoked());
            assertEquals(0, port.callCount());
            assertNull(blocked.output());
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-b").isEmpty());

            // a BLOCKed request wrote no entry, so the same request id may be resubmitted
            ControlPlaneRequest ok = request("req-b", "tenant-a", "hello", constrained());
            ExecutionOutcome retried = layer(c).execute(command(ok, policy("tenant-a")));
            assertEquals(ExecutionOutcome.Status.COMPLETED, retried.status(), retried.toString());
            assertEquals(1, port.callCount());
        }
    }

    @Test
    void missingPolicy_failsClosed_providerNotCalled() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ExecutionOutcome o = layer(c).execute(
                command(request("req-p", "tenant-a", "hello", constrained()), null));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, o.status());
            assertEquals(java.util.List.of("POLICY_MISSING"), o.reasonCodes());
            assertEquals(0, port.callCount());
        }
    }

    @Test
    void expiredAndTenantMismatchedPolicies_failClosed_providerNotCalled() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ExecutionOutcome expired = layer(c).execute(command(
                request("req-e", "tenant-a", "hello", constrained()),
                policy("tenant-a", Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-06-01T00:00:00Z"))));
            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, expired.status());
            assertTrue(expired.reasonCodes().contains("POLICY_EXPIRED"));

            ExecutionOutcome mismatch = layer(c).execute(command(
                request("req-m", "tenant-a", "hello", constrained()), policy("tenant-b")));
            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, mismatch.status());
            assertTrue(mismatch.reasonCodes().contains("POLICY_TENANT_MISMATCH"));

            assertEquals(0, port.callCount());
        }
    }

    @Test
    void missingPrice_failsClosed_providerNotCalled() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        // production-default (empty) pricing; everything else is a stand-in
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(
                new ExecutionTestSupport.Stand(port, false, true, 0L))) {
            ExecutionOutcome o = layer(c).execute(
                command(request("req-np", "tenant-a", "hello", constrained()), policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, o.status());
            assertTrue(o.reasonCodes().contains("PRICING_NOT_FOUND"), o.toString());
            assertEquals(0, port.callCount());
        }
    }

    // ------------------------------------------------------------------------------ production defaults

    @Test
    void productionDefaults_startWithNoProvider_andRefuseExecutionFailClosed() {
        try (AnnotationConfigApplicationContext c =
                 ExecutionTestSupport.start(ExecutionTestSupport.Stand.productionDefaults())) {
            ExecutionOutcome o = layer(c).execute(
                command(request("req-d", "tenant-a", "hello", constrained()), policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.NO_PROVIDER, o.status());
            assertFalse(o.providerInvoked());
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-d").isEmpty());
        }
    }

    @Test
    void withAProviderButNoDeclaredOverhead_failsClosed_neverDefaultsToZero() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(
                new ExecutionTestSupport.Stand(port, true, true, null))) {
            ExecutionOutcome o = layer(c).execute(
                command(request("req-o", "tenant-a", "hello", null), policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, o.status());
            assertEquals(java.util.List.of("ASSEMBLY_OVERHEAD_UNESTABLISHED"), o.reasonCodes());
            assertEquals(0, port.callCount());
        }
    }

    @Test
    void noTokenizer_failsEveryHardConstrainedRequestClosed_requestBOpen() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(
                new ExecutionTestSupport.Stand(port, true, false, 0L))) {
            ExecutionOutcome o = layer(c).execute(
                command(request("req-k", "tenant-a", "hello", constrained()), policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, o.status());
            assertTrue(o.reasonCodes().contains("TOKENIZER_UNRESOLVED"), o.toString());
            assertEquals(0, port.callCount());
        }
    }

    // ------------------------------------------------------------------------------ duplicate / tenant

    @Test
    void duplicateRequestId_isRejectedBeforeAnyProviderCall_andTheFirstEntryIsUnchanged() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5), fullyReported("again", 1, 1));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest req = request("req-dup", "tenant-a", "hello", constrained());
            ExecutionOutcome first = layer(c).execute(command(req, policy("tenant-a")));
            assertEquals(ExecutionOutcome.Status.COMPLETED, first.status(), first.toString());
            var firstEntry = c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-dup").orElseThrow();

            ExecutionOutcome second = layer(c).execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, second.status());
            assertEquals(java.util.List.of("DUPLICATE_REQUEST_ID"), second.reasonCodes());
            assertEquals(1, port.callCount()); // the provider was not called again
            assertEquals(firstEntry,
                c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-dup").orElseThrow());
        }
    }

    @Test
    void theSameRequestIdUnderAnotherTenantIsNotADuplicate_tenantIsolation() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("a", 10, 1), fullyReported("b", 10, 1));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            assertEquals(ExecutionOutcome.Status.COMPLETED, layer(c).execute(command(
                request("shared", "tenant-a", "hello", constrained()), policy("tenant-a"))).status());
            ExecutionOutcome other = layer(c).execute(command(
                request("shared", "tenant-b", "hello", constrained()), policy("tenant-b")));

            assertEquals(ExecutionOutcome.Status.COMPLETED, other.status(), other.toString());
            assertEquals(2, port.callCount());
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-b", "shared").isPresent());
        }
    }

    // ------------------------------------------------------------------------------ provider / output failure

    @Test
    void providerFailure_recordsAnUnverifiedEntry_returnsNoResponse_andConsumesTheRequestId() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(
            ScriptedExecutionPort.failProvider(), fullyReported("never used", 1, 1));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest req = request("req-f", "tenant-a", "hello", constrained());

            ExecutionOutcome o = layer(c).execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.PROVIDER_FAILED, o.status());
            assertEquals(java.util.List.of("PROVIDER_ERROR"), o.reasonCodes());
            assertNull(o.output());
            assertTrue(o.providerInvoked());
            assertFalse(o.producedEntry().entry().verified());
            assertTrue(c.getBean(ExecutionMeasurementStore.class).find("tenant-a", "req-f").isPresent());

            // documented Q9 consequence: a failed first execution permanently consumes the request id
            ExecutionOutcome again = layer(c).execute(command(req, policy("tenant-a")));
            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, again.status());
            assertEquals(1, port.callCount());
        }
    }

    @Test
    void providerTimeout_isReportedDistinctly() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(ScriptedExecutionPort.failTimeout());
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ExecutionOutcome o = layer(c).execute(
                command(request("req-to", "tenant-a", "hello", constrained()), policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.PROVIDER_FAILED, o.status());
            assertEquals(java.util.List.of("PROVIDER_TIMEOUT"), o.reasonCodes());
        }
    }

    @Test
    void malformedOutput_returnsNoResponse_butTheIncurredCostIsStillRecorded() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("answer text", 30, 5));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ControlPlaneRequest req = request("req-mo", "tenant-a", "hello", constrained());
            // default extractor extracts nothing -> a schema with required fields rejects (fail closed)
            ExecutionCommand cmd = ExecutionCommand.of(req, PROVIDER, MODEL, 5_000, policy("tenant-a"),
                ExecutionTestSupport.schema());

            ExecutionOutcome o = layer(c).execute(cmd);

            assertEquals(ExecutionOutcome.Status.OUTPUT_REJECTED, o.status());
            assertEquals(java.util.List.of("OUTPUT_MALFORMED"), o.reasonCodes());
            assertNull(o.output());
            assertNotNull(o.producedEntry()); // incurred cost recorded even though the response is refused
            assertFalse(o.producedEntry().entry().verified());
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-mo").isPresent());
        }
    }

    @Test
    void outcomeToStringNeverRevealsResponseContent() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("SECRET-RESPONSE-TEXT", 10, 3));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ExecutionOutcome o = layer(c).execute(
                command(request("req-s", "tenant-a", "hello", constrained()), policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertFalse(o.toString().contains("SECRET-RESPONSE-TEXT"));
            assertEquals(Map.of(), java.util.Collections.emptyMap()); // keeps the Map import honest
        }
    }

    private static String rawPrompt(ScriptedExecutionPort port) {
        // ExecutionRequest.toString redacts the prompt; the record accessor is the only way to inspect it.
        return port.receivedRequests().get(0).promptContent();
    }

    // ------------------------------------------------------------------------------ fail-closed branches

    @Test
    void postAssemblyBlock_stopsTheProvider_whenOnlyTheAssembledTextBreaksTheBound() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        // TEST stand-in: a small count before assembly, a large one for the assembled prompt
        java.util.List<com.eaioc.controlplane.providers.profiles.AssemblyPhase> seen =
            new java.util.concurrent.CopyOnWriteArrayList<>();
        com.eaioc.controlplane.providers.profiles.TokenizerSource phased = (p, m) -> java.util.Optional.of(input -> {
            seen.add(input.phase());
            return new com.eaioc.controlplane.providers.profiles.TokenMeasurement("test-phased", "1.0", p, m,
                input.phase() == com.eaioc.controlplane.providers.profiles.AssemblyPhase.PRE_ASSEMBLY ? 10 : 1000,
                com.eaioc.controlplane.providers.profiles.TokenBoundClass.CERTIFIED_UPPER_BOUND);
        });
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.startWithTokenizer(
                ExecutionTestSupport.Stand.full(port), phased)) {
            ControlPlaneRequest req = request("req-pa", "tenant-a", "hello", new BudgetConstraints(null, 200, 0.001, null));

            ExecutionOutcome o = layer(c).execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, o.status(), o.toString());
            assertTrue(o.reasonCodes().contains("COST_CAP_EXCEEDED"));
            // both gates ran: the pre-assembly gate ALLOWed and only the post-assembly gate blocked
            assertEquals(java.util.List.of(com.eaioc.controlplane.providers.profiles.AssemblyPhase.PRE_ASSEMBLY,
                com.eaioc.controlplane.providers.profiles.AssemblyPhase.POST_ASSEMBLY), seen);
            assertEquals(0, port.callCount());
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-pa").isEmpty());
        }
    }

    @Test
    void ifAccountingCannotBeRecorded_noResponseIsReturned_failClosed() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ExecutionLedgerWriter failing = new ExecutionLedgerWriter(
                c.getBean(com.eaioc.controlplane.accounting.ledger.CostLedgerStore.class)) {
                @Override
                public void write(com.eaioc.controlplane.accounting.ledger.CostLedgerEntry entry) {
                    throw new IllegalStateException("ledger unavailable");
                }
            };
            CentralExecutionLayer broken = rebuild(c, failing, c.getBean(ExecutionLedgerWriter.class));

            ExecutionOutcome o = broken.execute(command(
                request("req-af", "tenant-a", "hello", constrained()), policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.FAILED_CLOSED, o.status());
            assertEquals(java.util.List.of("ACCOUNTING_RECORD_FAILED"), o.reasonCodes());
            assertNull(o.output()); // a response without ledger evidence is never returned
            assertTrue(o.providerInvoked());
        }
    }

    @Test
    void afterAccountingFailsFollowingAProviderCall_theIdentityStaysProtected_noSecondProviderExecution() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5), fullyReported("again", 30, 5));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ExecutionLedgerWriter failing = new ExecutionLedgerWriter(
                c.getBean(com.eaioc.controlplane.accounting.ledger.CostLedgerStore.class)) {
                @Override
                public void write(com.eaioc.controlplane.accounting.ledger.CostLedgerEntry entry) {
                    throw new IllegalStateException("ledger unavailable");
                }
            };
            CentralExecutionLayer broken = rebuild(c, failing, c.getBean(ExecutionLedgerWriter.class));
            ExecutionCommand cmd = command(request("req-af2", "tenant-a", "hello", constrained()), policy("tenant-a"));

            ExecutionOutcome first = broken.execute(cmd);
            assertEquals(java.util.List.of("ACCOUNTING_RECORD_FAILED"), first.reasonCodes());
            assertTrue(first.providerInvoked());
            assertEquals(1, port.callCount());
            assertTrue(first.identityConsumedWithoutLedgerEntry());
            assertFalse(first.resubmittable());
            // no ledger entry exists and no accounting certainty is invented
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-af2").isEmpty());
            assertNull(first.producedEntry());

            ExecutionOutcome second = broken.execute(cmd);

            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, second.status());
            assertEquals(java.util.List.of("DUPLICATE_REQUEST_ACCOUNTING_UNRECORDED"), second.reasonCodes());
            assertFalse(second.providerInvoked());
            assertEquals(1, port.callCount(), "the provider must not execute the protected identity again");

            // scoped to (tenant, request): other identities are unaffected
            assertEquals(ExecutionOutcome.Status.FAILED_CLOSED, broken.execute(
                command(request("req-af3", "tenant-a", "hello", constrained()), policy("tenant-a"))).status());
            assertEquals(2, port.callCount());
            assertEquals(ExecutionOutcome.Status.FAILED_CLOSED, broken.execute(
                command(request("req-af2", "tenant-b", "hello", constrained()), policy("tenant-b"))).status());
            assertEquals(3, port.callCount());
        }
    }

    @Test
    void ifTheDuplicateCheckFails_theRequestFailsClosedBeforeAnyProviderCall() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            ExecutionLedgerWriter failingCheck = new ExecutionLedgerWriter(
                c.getBean(com.eaioc.controlplane.accounting.ledger.CostLedgerStore.class)) {
                @Override
                public java.util.Optional<com.eaioc.controlplane.accounting.ledger.CostLedgerEntry> findExisting(
                        String tenantId, String requestId) {
                    throw new IllegalStateException("ledger unavailable");
                }
            };
            CentralExecutionLayer broken = rebuild(c, c.getBean(com.eaioc.controlplane.accounting.producer.ExecutionEntryProducer.class), failingCheck);

            ExecutionOutcome o = broken.execute(command(
                request("req-dc", "tenant-a", "hello", constrained()), policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.FAILED_CLOSED, o.status());
            assertEquals(java.util.List.of("DUPLICATE_CHECK_FAILED"), o.reasonCodes());
            assertEquals(0, port.callCount());
        }
    }

    @Test
    void logLinesCarryTheRequestsCorrelationId_andNeverPromptOrResponseContent() {
        ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger)
            org.slf4j.LoggerFactory.getLogger(CentralExecutionLayer.class);
        ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent> appender =
            new ch.qos.logback.core.read.ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("SECRET-RESPONSE-TEXT", 10, 3));
        try (AnnotationConfigApplicationContext c = ctx(port)) {
            layer(c).execute(command(
                request("req-lg", "tenant-a", "SECRET-USER-TEXT", constrained()), policy("tenant-a")));
        } finally {
            logger.detachAppender(appender);
        }
        assertEquals(1, appender.list.size());
        String line = appender.list.get(0).getFormattedMessage();
        assertTrue(line.contains("correlation_id=corr-req-lg"), line);
        assertTrue(line.contains("tenant_id=tenant-a") && line.contains("request_id=req-lg"), line);
        assertFalse(line.contains("SECRET-RESPONSE-TEXT") || line.contains("SECRET-USER-TEXT")
            || line.contains(SECURITY_INSTRUCTION), line);
    }

    /** Rebuilds the layer from the real beans, replacing only the ledger collaborators under test. */
    private static CentralExecutionLayer rebuild(
            AnnotationConfigApplicationContext c, Object producerOrWriter, ExecutionLedgerWriter checkWriter) {
        com.eaioc.controlplane.accounting.producer.ExecutionEntryProducer producer =
            producerOrWriter instanceof ExecutionLedgerWriter w
                ? new com.eaioc.controlplane.accounting.producer.ExecutionEntryProducer(
                    w, c.getBean(ExecutionMeasurementStore.class))
                : (com.eaioc.controlplane.accounting.producer.ExecutionEntryProducer) producerOrWriter;
        return new CentralExecutionLayer(
            c.getBean(com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer.class),
            c.getBean(com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetGate.class),
            c.getBean(com.eaioc.controlplane.prompt_assembler.PromptAssembler.class),
            c.getBean(com.eaioc.controlplane.output_controls.OutputController.class),
            producer, checkWriter,
            c.getBean(com.eaioc.controlplane.policy.context_policy.CostReconciler.class),
            ExecutionTestSupport.pricing(), java.time.Clock.fixed(ExecutionTestSupport.NOW, java.time.ZoneOffset.UTC),
            new AssemblyOverhead(0), c.getBean(com.eaioc.controlplane.providers.adapters.ExecutionPort.class));
    }

    @Test
    void executionCommandToStringRedactsTheRequestContent() {
        ExecutionCommand cmd = command(request("req-ts", "tenant-a", "SECRET-USER-TEXT", constrained()), policy("tenant-a"));

        String text = cmd.toString();

        assertFalse(text.contains("SECRET-USER-TEXT"));
        assertFalse(text.contains(SECURITY_INSTRUCTION));
        assertTrue(text.contains("request=<redacted>") && text.contains("requestId=req-ts"));
    }
}
