package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.ExecutionTestSupport.command;
import static com.eaioc.controlplane.application.ExecutionTestSupport.constrained;
import static com.eaioc.controlplane.application.ExecutionTestSupport.fullyReported;
import static com.eaioc.controlplane.application.ExecutionTestSupport.policy;
import static com.eaioc.controlplane.application.ExecutionTestSupport.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.core.schemas.BudgetConstraints;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.JTokkitTokenCounter;
import com.eaioc.controlplane.prompt_assembler.DuplicateBlockDecision;
import com.eaioc.controlplane.prompt_assembler.DuplicateBlockDecisionSink;
import com.eaioc.controlplane.prompt_assembler.DuplicateBlockEliminator;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

/**
 * TECH-004 interim stage through the REAL production composition root and central execution layer: default
 * configuration does not optimize, explicit opt-in does, the security instruction and the execution
 * boundaries are unchanged, and an optimization failure never rejects an authorized request. Only the
 * labelled stand-ins of {@link ExecutionTestSupport} are substituted; no provider, no key, no live call.
 */
class DuplicateBlockIntegrationTest {

    private static final String PROPERTY = "eaioc.optimization.duplicate-block-elimination.enabled";
    private static final String BLOCK = "java.lang.IllegalStateException: connection pool exhausted while "
        + "acquiring a connection for tenant-a (waited 30000 ms)";
    private static final String USER = BLOCK + "\n\nwhat is two plus two?\n\n" + BLOCK;

    private static AnnotationConfigApplicationContext start(ScriptedExecutionPort port, String propertyValue) {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        if (propertyValue != null) {
            ctx.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(PROPERTY, propertyValue)));
        }
        ExecutionTestSupport.register(ctx, ExecutionTestSupport.Stand.full(port));
        ctx.refresh();
        return ctx;
    }

    private static int count(String haystack, String needle) {
        int n = 0;
        for (int i = haystack.indexOf(needle); i >= 0; i = haystack.indexOf(needle, i + needle.length())) {
            n++;
        }
        return n;
    }

    private static ExecutionOutcome run(AnnotationConfigApplicationContext c) {
        ControlPlaneRequest req = request("req-dd-int", "tenant-a", USER, constrained());
        return c.getBean(CentralExecutionLayer.class).execute(command(req, policy("tenant-a")));
    }

    @Test
    void defaultConfiguration_doesNotOptimize_theProviderReceivesBothCopies() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = start(port, null)) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals(2, count(port.receivedRequests().get(0).promptContent(), BLOCK));
        }
    }

    @Test
    void explicitFalse_doesNotOptimize() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = start(port, "false")) {
            run(c);
            assertEquals(2, count(port.receivedRequests().get(0).promptContent(), BLOCK));
        }
    }

    @Test
    void explicitOptIn_optimizesTheUserInput_andKeepsTheSecurityInstructionVerbatim() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = start(port, "true")) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            String prompt = port.receivedRequests().get(0).promptContent();
            assertEquals(1, count(prompt, BLOCK), "the duplicate is removed from the user input");
            assertTrue(prompt.contains("what is two plus two?"));
            assertEquals(1, count(prompt, ExecutionTestSupport.SECURITY_INSTRUCTION),
                "the security-classified instruction reaches the provider exactly once, verbatim");
            assertEquals(1, port.callCount());
        }
    }

    @Test
    void optIn_publishesAnInspectableDecision_withTheSanitizersTokenizer() {
        List<DuplicateBlockDecision> decisions = new java.util.concurrent.CopyOnWriteArrayList<>();
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        AnnotationConfigApplicationContext c = new AnnotationConfigApplicationContext();
        c.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(PROPERTY, "true")));
        ExecutionTestSupport.register(c, ExecutionTestSupport.Stand.full(port));
        c.registerBean("decisionSink", DuplicateBlockDecisionSink.class, () -> decisions::add);
        c.refresh();
        try (c) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals(1, decisions.size());
            DuplicateBlockDecision d = decisions.get(0);
            assertEquals(DuplicateBlockDecision.Status.APPLIED, d.status());
            assertTrue(!d.toString().contains("connection pool"), "the record carries no request text");
            assertEquals("tenant-a", d.tenantId());
            assertEquals("req-dd-int", d.requestId());
            assertEquals(new JTokkitTokenCounter().identity(), d.counter());
            assertTrue(d.tokensSaved() > 0);
            assertEquals(1, count(port.receivedRequests().get(0).promptContent(), BLOCK),
                "the deduplicated text is what the provider received");
        }
    }

    @Test
    void anOptimizationFailure_doesNotRejectTheAuthorizedExecution_andTheOriginalIsSent() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        AnnotationConfigApplicationContext c = new AnnotationConfigApplicationContext();
        ExecutionTestSupport.register(c, ExecutionTestSupport.Stand.full(port));
        DuplicateBlockEliminator broken = new DuplicateBlockEliminator() {
            @Override
            public Result apply(String userText, List<String> protectedTexts) {
                throw new IllegalStateException("defect");
            }
        };
        c.registerBean("failingAssembler", PromptAssembler.class,
            () -> new PromptAssembler(broken, new JTokkitTokenCounter()), bd -> bd.setPrimary(true));
        c.refresh();
        try (c) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals(2, count(port.receivedRequests().get(0).promptContent(), BLOCK),
                "fail-open: the original, unoptimized input is sent");
        }
    }

    // =================================================================================================
    // REM-P0.5.B-01: central-layer conformance of the interim stage (S3-A6 lifecycle, S3-A7, Error ruling)
    // =================================================================================================

    /** TEST stand-in tokenizer: a small count before assembly, a large one for the assembled prompt. */
    private static final com.eaioc.controlplane.providers.profiles.TokenizerSource PHASED = (p, m) ->
        java.util.Optional.of(input -> new com.eaioc.controlplane.providers.profiles.TokenMeasurement(
            "test-phased", "1.0", p, m,
            input.phase() == com.eaioc.controlplane.providers.profiles.AssemblyPhase.PRE_ASSEMBLY ? 10 : 1000,
            com.eaioc.controlplane.providers.profiles.TokenBoundClass.CERTIFIED_UPPER_BOUND));

    /** The real composition root with the phased stand-in tokenizer, the stage enabled and a decision sink. */
    private static AnnotationConfigApplicationContext startPhased(
            ScriptedExecutionPort port, List<DuplicateBlockDecision> decisions) {
        AnnotationConfigApplicationContext c = new AnnotationConfigApplicationContext();
        c.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(PROPERTY, "true")));
        c.register(EaiocApplication.class);
        c.registerBean("testClock", java.time.Clock.class,
            () -> java.time.Clock.fixed(ExecutionTestSupport.NOW, java.time.ZoneOffset.UTC));
        c.registerBean("testPort", com.eaioc.controlplane.providers.adapters.ExecutionPort.class, () -> port);
        c.registerBean("testPricing", com.eaioc.controlplane.providers.profiles.PricingSource.class,
            ExecutionTestSupport::pricing);
        c.registerBean("testTokenizer", com.eaioc.controlplane.providers.profiles.TokenizerSource.class, () -> PHASED);
        c.registerBean("testOverhead", AssemblyOverhead.class, () -> new AssemblyOverhead(0));
        c.registerBean("decisionSink", DuplicateBlockDecisionSink.class, () -> decisions::add);
        c.refresh();
        return c;
    }

    private static final BudgetConstraints TIGHT_COST = new BudgetConstraints(null, 200, 0.001, null);

    @Test
    void bypassTrue_doesNotSuppressSanitizerAdmissionOrGates() {
        // bypass suppresses only the stage: with the stage enabled and the flag set, the post-assembly gate
        // (a mandatory stage) still blocks, which also proves the Sanitizer, admission and the pre gate ran first
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        List<DuplicateBlockDecision> decisions = new java.util.concurrent.CopyOnWriteArrayList<>();
        try (AnnotationConfigApplicationContext c = startPhased(port, decisions)) {
            ControlPlaneRequest req = request("req-bp-1", "tenant-a", USER, TIGHT_COST, true);

            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, o.status(), o.toString());
            assertEquals(0, port.callCount());
            assertTrue(decisions.isEmpty(), "the stage did not run");
        }
    }

    @Test
    void bypassTrue_preGateBlockStillBlocks() {
        // a cost cap with no tokenizer fails closed at the pre-assembly gate whatever the bypass flag says
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(
                new ExecutionTestSupport.Stand(port, true, false, 0L))) {
            ControlPlaneRequest req = request("req-bp-2", "tenant-a", USER, constrained(), true);

            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, o.status(), o.toString());
            assertEquals(0, port.callCount());
        }
    }

    @Test
    void dedupApplied_postGateBlocks_noSentOrSavedClaim() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        List<DuplicateBlockDecision> decisions = new java.util.concurrent.CopyOnWriteArrayList<>();
        Logger assemblerLog = (Logger) LoggerFactory.getLogger(PromptAssembler.class);
        ListAppender<ILoggingEvent> logs = new ListAppender<>();
        logs.start();
        assemblerLog.addAppender(logs);
        try (AnnotationConfigApplicationContext c = startPhased(port, decisions)) {
            ControlPlaneRequest req = request("req-pg-1", "tenant-a", USER, TIGHT_COST);

            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, o.status(), o.toString());
            assertFalse(o.providerInvoked());
            assertEquals(0, port.callCount());
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-pg-1").isEmpty());
            // the record was published before the gate: APPLIED means applied to the assembled prompt, nothing more,
            // so a consumer must correlate (tenantId, requestId) with the outcome before counting anything
            assertEquals(1, decisions.size());
            assertEquals(DuplicateBlockDecision.Status.APPLIED, decisions.get(0).status());
            assertEquals("req-pg-1", decisions.get(0).requestId());
            // no outcome text or stage log line claims sent, executed or saved
            assertFalse(o.toString().toLowerCase().contains("saved"));
            for (ILoggingEvent e : logs.list) {
                String line = e.getFormattedMessage().toLowerCase();
                assertFalse(line.contains("saved") || line.contains("sent"), line);
            }
        } finally {
            assemblerLog.detachAppender(logs);
        }
    }

    @Test
    void dedupApplied_postGateAllows_providerReceivesDeduplicatedPrompt() {
        List<DuplicateBlockDecision> decisions = new java.util.concurrent.CopyOnWriteArrayList<>();
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        AnnotationConfigApplicationContext c = new AnnotationConfigApplicationContext();
        c.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(PROPERTY, "true")));
        ExecutionTestSupport.register(c, ExecutionTestSupport.Stand.full(port));
        c.registerBean("decisionSink", DuplicateBlockDecisionSink.class, () -> decisions::add);
        c.refresh();
        try (c) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals(1, count(port.receivedRequests().get(0).promptContent(), BLOCK));
            assertEquals(DuplicateBlockDecision.Status.APPLIED, decisions.get(0).status());
        }
    }

    @Test
    void replayOfConsumedId_rejectedBeforeTheStage() {
        List<DuplicateBlockDecision> decisions = new java.util.concurrent.CopyOnWriteArrayList<>();
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        AnnotationConfigApplicationContext c = new AnnotationConfigApplicationContext();
        c.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(PROPERTY, "true")));
        ExecutionTestSupport.register(c, ExecutionTestSupport.Stand.full(port));
        c.registerBean("decisionSink", DuplicateBlockDecisionSink.class, () -> decisions::add);
        c.refresh();
        try (c) {
            assertEquals(ExecutionOutcome.Status.COMPLETED, run(c).status());
            assertEquals(1, decisions.size());

            ExecutionOutcome replay = run(c);

            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, replay.status(), replay.toString());
            assertEquals(1, decisions.size(), "the stage did not run again and no second record exists");
            assertEquals(1, port.callCount());
        }
    }

    @Test
    void resubmissionAfterBlock_runsTheStageAgain() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        List<DuplicateBlockDecision> decisions = new java.util.concurrent.CopyOnWriteArrayList<>();
        try (AnnotationConfigApplicationContext c = startPhased(port, decisions)) {
            ControlPlaneRequest req = request("req-rs-1", "tenant-a", USER, TIGHT_COST);
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);

            ExecutionOutcome first = layer.execute(command(req, policy("tenant-a")));
            ExecutionOutcome second = layer.execute(command(req, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, first.status());
            assertEquals(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, second.status(),
                "a BLOCK consumes no id: the second attempt is evaluated afresh, not rejected as a duplicate");
            assertEquals(2, decisions.size(), "the stage ran again");
        }
    }

    @Test
    void dedupApplied_ledgerEntryStaysUnverified_noSavingField() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = start(port, "true")) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertFalse(o.producedEntry().entry().verified(), "nothing in P0 measures all 58 members");
            assertTrue(java.util.Arrays.stream(com.eaioc.controlplane.accounting.ledger.CostLedgerEntry.class
                    .getRecordComponents()).noneMatch(rc -> rc.getName().toLowerCase().contains("dedup")),
                "the ledger schema gained no deduplication or saving field");
        }
    }

    @Test
    void errorFromTheAssembler_propagatesUncaught_noProviderCall_noLedgerEntry_idStaysResubmittable() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        AtomicInteger calls = new AtomicInteger();
        DuplicateBlockEliminator overflowOnce = new DuplicateBlockEliminator() {
            @Override
            public Result apply(String userText, List<String> protectedTexts) {
                if (calls.getAndIncrement() == 0) {
                    throw new StackOverflowError("test double");
                }
                return super.apply(userText, protectedTexts);
            }
        };
        AnnotationConfigApplicationContext c = new AnnotationConfigApplicationContext();
        ExecutionTestSupport.register(c, ExecutionTestSupport.Stand.full(port));
        c.registerBean("errorAssembler", PromptAssembler.class,
            () -> new PromptAssembler(overflowOnce, new JTokkitTokenCounter()), bd -> bd.setPrimary(true));
        c.refresh();
        try (c) {
            // documents CURRENT behavior (Human Architect ruling 7): an Error is not mapped to a closed outcome
            assertThrows(StackOverflowError.class, () -> run(c));
            assertEquals(0, port.callCount(), "the provider was never invoked");
            assertTrue(c.getBean(ExecutionLedgerWriter.class).findExisting("tenant-a", "req-dd-int").isEmpty());

            ExecutionOutcome again = run(c);
            assertEquals(ExecutionOutcome.Status.COMPLETED, again.status(), "the id was never consumed: " + again);
        }
    }

    @Test
    void sanitizerFailure_isNotDowngradedByTheStage() {
        // a batch request without user input makes the Sanitizer throw (SOURCE-GAP-EXECPLAN-18): a mandatory-stage
        // failure stays closed even though the optional stage is enabled, and the stage never runs
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("x", 1, 1));
        List<DuplicateBlockDecision> decisions = new java.util.concurrent.CopyOnWriteArrayList<>();
        try (AnnotationConfigApplicationContext c = startPhased(port, decisions)) {
            ControlPlaneRequest base = request("req-sf-1", "tenant-a", "unused", constrained());
            ControlPlaneRequest batch = new ControlPlaneRequest(
                base.schemaVersion(), base.requestId(), base.correlationId(), base.tenantId(), base.organizationId(),
                base.applicationId(), base.agentId(), base.sessionId(), base.workflowId(), base.taskId(),
                base.parentTaskId(), base.iterationNumber(),
                com.eaioc.controlplane.core.schemas.RequestType.BATCH,
                null, base.systemContext(), base.developerContext(), base.agentState(),
                base.qualityRequirements(), base.latencyRequirements(), base.budgetConstraints(),
                base.securityClassification(), base.complianceRequirements(), base.freshnessRequirements(),
                false, base.metadata(), base.timestamp(), base.ttlMs());

            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(command(batch, policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.FAILED_CLOSED, o.status(), o.toString());
            assertTrue(o.reasonCodes().contains("SANITIZATION_FAILED"));
            assertEquals(0, port.callCount());
            assertTrue(decisions.isEmpty(), "the stage never ran");
        }
    }
}
