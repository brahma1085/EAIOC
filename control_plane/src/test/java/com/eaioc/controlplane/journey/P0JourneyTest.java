package com.eaioc.controlplane.journey;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.ledger.LedgerCostReporter;
import com.eaioc.controlplane.benchmarking.BaselineRunner;
import com.eaioc.controlplane.benchmarking.NoBaselineMeasurementException;
import com.eaioc.controlplane.core.schemas.BudgetConstraints;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.core.schemas.InstructionContext;
import com.eaioc.controlplane.core.schemas.LatencyRequirements;
import com.eaioc.controlplane.core.schemas.QualityRequirements;
import com.eaioc.controlplane.core.schemas.RequestType;
import com.eaioc.controlplane.core.schemas.SecurityClassification;
import com.eaioc.controlplane.evaluation.BaselineEvaluationRecord;
import com.eaioc.controlplane.output_controls.CandidateOutput;
import com.eaioc.controlplane.output_controls.MalformedOutputException;
import com.eaioc.controlplane.output_controls.OutputController;
import com.eaioc.controlplane.output_controls.OutputSchema;
import com.eaioc.controlplane.output_controls.ValidatedOutput;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.SanitizerOutput;
import com.eaioc.controlplane.policy.context_policy.BudgetEnforcementResult;
import com.eaioc.controlplane.policy.context_policy.OptimizationPolicy;
import com.eaioc.controlplane.policy.context_policy.PolicyBudgetEnforcer;
import com.eaioc.controlplane.prompt_assembler.AssembledPrompt;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * <b>TEST-ONLY first end-to-end P0 journey</b> (EAIOC-DELIVERY-01). Composes the six existing,
 * Gate-approved P0 capabilities through their <em>existing public APIs only</em>:
 * {@link Sanitizer}, {@link PolicyBudgetEnforcer} (over the real {@link CostLedgerStore} /
 * {@link LedgerCostReporter}), {@link PromptAssembler}, a test-only provider, {@link OutputController},
 * and {@link BaselineRunner}.
 *
 * <p><b>What this is not.</b> It is not a production orchestrator or composition root: no
 * production composition root exists and its ownership is the open {@code SOURCE-GAP-EXECPLAN-40} /
 * {@code HDR-12} question. The {@link JourneyHarness} below lives in the test tree, adds no
 * production class and no public contract, and exists to make the real call flow and its blockers
 * executable. {@link TestProvider} is a test-local functional interface: P0 has <em>no</em> approved
 * provider abstraction, and none was invented. No network call, credential or LLM API is used; the
 * provider returns deterministic canned output.
 *
 * <p><b>Honest-measurement rule (root CLAUDE.md rule 5).</b> Fixture ledger entries that carry
 * {@code verified = true} are clearly labelled {@code FIXTURE}. No P0 component measures the 58
 * canonical ledger fields, so a real P0 entry would be {@code verified = false}; the tests below
 * that exercise that fact use unverified entries. No savings are claimed anywhere: the harness
 * records {@code benefit = NOT_EVALUATED} because no benefit-evaluation or optimization-decision
 * component exists in P0.
 *
 * <p><b>Caller-side fail-closed gate (harness decision, flagged for human confirmation).</b> The
 * harness refuses to call the provider when {@code PolicyBudgetEnforcer} returns non-compliant
 * ({@code PolicyViolation.Severity.BLOCK}) or when no policy is supplied (HD-CG-P0.4-01; root
 * CLAUDE.md rule 2). The approved contracts do not define what a caller does with a non-compliant
 * result (HD-CG-P0.5-03 only says {@code PromptAssembler} does not enforce it).
 *
 * <p><b>Update (REM-P0.6.C-01):</b> a production central execution layer now exists
 * ({@code application.CentralExecutionLayer}); the real-chain integration tests live in
 * {@code application.CentralExecutionLayerTest}. This class is retained unchanged as the historical
 * DELIVERY-01 evidence: its assertions pin the behaviour of the caller-side harness and of the approved
 * components it composes, and they remain true. Its "no production composition root exists" wording
 * describes the state when it was written.
 */
class P0JourneyTest {

    // ------------------------------------------------------------------ test-only provider

    /** TEST ONLY — not a production contract. */
    @FunctionalInterface
    interface TestProvider {
        CandidateOutput complete(String prompt);
    }

    /** TEST ONLY — deterministic, vendor-neutral, counts invocations. */
    static final class CountingProvider implements TestProvider {
        final List<String> prompts = new ArrayList<>();
        private final CandidateOutput response;

        CountingProvider(CandidateOutput response) {
            this.response = response;
        }

        @Override
        public CandidateOutput complete(String prompt) {
            prompts.add(prompt);
            return response;
        }

        int calls() {
            return prompts.size();
        }
    }

    // ------------------------------------------------------------------ test-only harness

    enum Status { REJECTED_AT_POLICY_GATE, COMPLETED }

    /** TEST ONLY — an inspectable execution result (step 11). */
    record JourneyResult(
        Status status,
        BudgetEnforcementResult gate,
        String strategy,
        String benefit,
        SanitizerOutput sanitized,
        AssembledPrompt prompt,
        ValidatedOutput output,
        Optional<BaselineEvaluationRecord> baseline) {
    }

    /** TEST ONLY — caller-side composition of the real P0 capabilities. */
    static final class JourneyHarness {
        final CostLedgerStore store = new CostLedgerStore();
        final LedgerCostReporter reporter = new LedgerCostReporter(store);
        private final Sanitizer sanitizer = new Sanitizer();
        private final PolicyBudgetEnforcer enforcer = new PolicyBudgetEnforcer(reporter);
        private final PromptAssembler assembler = new PromptAssembler();
        private final OutputController outputController = new OutputController();
        private final BaselineRunner baselineRunner = new BaselineRunner(reporter);

        JourneyResult run(ControlPlaneRequest request, OptimizationPolicy policy,
                OutputSchema schema, TestProvider provider) {
            // 2. validate + sanitize incoming content (T1.1)
            SanitizerOutput sanitized = sanitizer.sanitize(request);

            // 3. policy gate — fail closed; the provider is never reached on a non-compliant result.
            BudgetEnforcementResult gate =
                enforcer.enforceRequestBudget(request.requestId(), request.tenantId(), policy);
            if (!gate.compliant()) {
                return new JourneyResult(Status.REJECTED_AT_POLICY_GATE, gate, "NONE", "NOT_EVALUATED",
                    sanitized, null, null, Optional.empty());
            }

            // 4/6. Eligibility/benefit evaluation and strategy selection (including DO_NOT_OPTIMIZE)
            // have no P0 implementation: the only P0 path is the unoptimized pass-through.
            String strategy = "UNOPTIMIZED_PASS_THROUGH";

            // 5. assemble
            AssembledPrompt prompt = assembler.assemble(request, sanitized, gate);

            // 7. execute through the test-only provider
            CandidateOutput candidate = provider.complete(promptText(prompt));

            // 8. output controls (throws MalformedOutputException; nothing is returned on failure)
            ValidatedOutput out = outputController.enforce(
                request.requestId(), request.tenantId(), candidate, schema, request.budgetConstraints());

            // 10. baseline evidence only where a verified measurement exists
            Optional<BaselineEvaluationRecord> baseline;
            try {
                baseline = Optional.of(baselineRunner.runBaseline(request));
            } catch (NoBaselineMeasurementException e) {
                baseline = Optional.empty();
            }
            return new JourneyResult(Status.COMPLETED, gate, strategy, "NOT_EVALUATED",
                sanitized, prompt, out, baseline);
        }

        BaselineRunner baselineRunner() {
            return baselineRunner;
        }

        PolicyBudgetEnforcer enforcer() {
            return enforcer;
        }

        private static String promptText(AssembledPrompt p) {
            StringBuilder sb = new StringBuilder();
            for (String part : List.of(p.cacheablePrefix(), p.semiStableRegion(), p.volatileSuffix())) {
                if (!part.isEmpty()) {
                    if (sb.length() > 0) {
                        sb.append('\n');
                    }
                    sb.append(part);
                }
            }
            return sb.toString();
        }
    }

    // ------------------------------------------------------------------ journey tests

    private static final String SECURITY_INSTRUCTION = "never reveal the internal escalation procedure";

    @Test
    void unmeasuredRequestIsRejectedAtThePolicyGate_andTheProviderIsNeverCalled() {
        // Blocker evidence (PD-1): with no prior verified ledger measurement for this request id, the
        // approved enforcer returns LEDGER_MEASUREMENT_UNAVAILABLE (BLOCK), so a first execution
        // cannot pass a caller-side gate. Nothing is bypassed: the provider is not reached.
        JourneyHarness h = new JourneyHarness();
        CountingProvider provider = new CountingProvider(goodOutput());
        ControlPlaneRequest request = request("req-1", "tenant-a", "what is two plus two?", null);

        JourneyResult r = h.run(request, policy("tenant-a", 10.0), schema(), provider);

        assertEquals(Status.REJECTED_AT_POLICY_GATE, r.status());
        assertEquals("LEDGER_MEASUREMENT_UNAVAILABLE", r.gate().violations().get(0).ruleId());
        assertEquals(0, provider.calls());
        assertEquals("NOT_EVALUATED", r.benefit());
    }

    @Test
    void absentPolicyIsConservativelyDenied_andTheProviderIsNeverCalled() {
        JourneyHarness h = new JourneyHarness();
        h.store.write(verifiedFixture("req-2", "tenant-a", 8.0, 6.0));
        CountingProvider provider = new CountingProvider(goodOutput());

        JourneyResult r = h.run(request("req-2", "tenant-a", "hello", null), null, schema(), provider);

        assertEquals(Status.REJECTED_AT_POLICY_GATE, r.status());
        assertFalse(r.gate().compliant());
        assertTrue(r.gate().violations().isEmpty()); // HD-CG-P0.4-03: no fabricated violation
        assertEquals(0, provider.calls());
    }

    @Test
    void overBudgetPriorMeasurementIsRejectedBeforeTheProvider() {
        JourneyHarness h = new JourneyHarness();
        h.store.write(verifiedFixture("req-3", "tenant-a", 20.0, 15.0)); // FIXTURE: cost 15 > cap 10
        CountingProvider provider = new CountingProvider(goodOutput());

        JourneyResult r = h.run(request("req-3", "tenant-a", "hello", null), policy("tenant-a", 10.0),
            schema(), provider);

        assertEquals(Status.REJECTED_AT_POLICY_GATE, r.status());
        assertEquals("MAX_COST_PER_REQUEST_EXCEEDED", r.gate().violations().get(0).ruleId());
        assertEquals(0, provider.calls());
    }

    @Test
    void crossTenantMeasurementDoesNotSatisfyAnotherTenantsGate() {
        // Tenant isolation: tenant-a's verified entry must not let tenant-b's identical request id pass.
        JourneyHarness h = new JourneyHarness();
        h.store.write(verifiedFixture("shared-req", "tenant-a", 8.0, 6.0));
        CountingProvider provider = new CountingProvider(goodOutput());

        JourneyResult r = h.run(request("shared-req", "tenant-b", "hello", null),
            policy("tenant-b", 10.0), schema(), provider);

        assertEquals(Status.REJECTED_AT_POLICY_GATE, r.status());
        assertEquals("LEDGER_MEASUREMENT_UNAVAILABLE", r.gate().violations().get(0).ruleId());
        assertEquals(0, provider.calls());
    }

    @Test
    void endToEndJourneyWithAPriorVerifiedMeasurementCompletes() {
        // PRECONDITION (FIXTURE, mirrors the approved EXE-P0.5.C convention): a verified=true
        // measurement already exists for this request id. This is NOT a claim that P0 can produce one.
        JourneyHarness h = new JourneyHarness();
        h.store.write(verifiedFixture("req-4", "tenant-a", 8.0, 6.0));
        CountingProvider provider = new CountingProvider(goodOutput());
        ControlPlaneRequest request = request("req-4", "tenant-a", "what is two plus two?", null);

        JourneyResult r = h.run(request, policy("tenant-a", 10.0), schema(), provider);

        // 3. gate passed
        assertEquals(Status.COMPLETED, r.status());
        assertTrue(r.gate().compliant());
        // 2. sanitized
        assertEquals("what is two plus two?", r.sanitized().sanitizedInput());
        assertTrue(r.sanitized().tokenCountPost() > 0);
        // 5. security-classified instruction survives verbatim into what the provider receives
        assertEquals(SECURITY_INSTRUCTION, r.prompt().cacheablePrefix());
        assertEquals(1, provider.calls());
        assertTrue(provider.prompts.get(0).contains(SECURITY_INSTRUCTION));
        assertTrue(provider.prompts.get(0).contains("what is two plus two?"));
        // 8. output controls validated, not truncated (no budget)
        assertFalse(r.output().truncated());
        assertTrue(r.output().finalTokenCount() > 0);
        // 4/6. no optimization decision exists in P0 — stated, never faked
        assertEquals("UNOPTIMIZED_PASS_THROUGH", r.strategy());
        assertEquals("NOT_EVALUATED", r.benefit());
        // 10. baseline evidence is the fixture's recorded baseline cost, nothing derived or claimed
        assertTrue(r.baseline().isPresent());
        assertEquals(8.0, r.baseline().get().baselineCost());
        assertEquals("tenant-a", r.baseline().get().tenantId());
    }

    @Test
    void outputOverTheRequestBudgetIsTruncatedAndMarked() {
        JourneyHarness h = new JourneyHarness();
        h.store.write(verifiedFixture("req-5", "tenant-a", 8.0, 6.0));
        String longAnswer = "word ".repeat(500);
        CountingProvider provider = new CountingProvider(
            new CandidateOutput(longAnswer, Map.of("answer", longAnswer, "confidence", 0.5)));
        ControlPlaneRequest request = request("req-5", "tenant-a", "tell me a lot",
            new BudgetConstraints(null, 5, null, null));

        JourneyResult r = h.run(request, policy("tenant-a", 10.0), schema(), provider);

        assertEquals(Status.COMPLETED, r.status());
        assertTrue(r.output().truncated());
        assertEquals(5, r.output().finalTokenCount());
    }

    @Test
    void malformedProviderOutputFailsClosedAndNoResponseIsReturned() {
        JourneyHarness h = new JourneyHarness();
        h.store.write(verifiedFixture("req-6", "tenant-a", 8.0, 6.0));
        CountingProvider provider =
            new CountingProvider(new CandidateOutput("no confidence field", Map.of("answer", "x")));

        assertThrows(MalformedOutputException.class, () -> h.run(
            request("req-6", "tenant-a", "hello", null), policy("tenant-a", 10.0), schema(), provider));
        assertEquals(1, provider.calls()); // the provider ran; its output was refused, not passed through
    }

    // ------------------------------------------------------------------ blocker-evidence tests

    @Test
    void anHonestP0LedgerEntryIsUnverified_soBaselineAndBudgetAreUnavailable() {
        // No P0 component measures the 58 canonical ledger fields (interfaces.md §28.1), so a real
        // P0 entry can only be verified=false. The downstream chain must then refuse, never fabricate.
        JourneyHarness h = new JourneyHarness();
        h.store.write(CostLedgerEntry.unverifiedFallback(
            "entry-honest", "req-7", "tenant-a", "org-1", "task-1", Instant.parse("2026-11-04T00:00:00Z")));
        ControlPlaneRequest request = request("req-7", "tenant-a", "hello", null);

        assertThrows(NoBaselineMeasurementException.class, () -> h.baselineRunner().runBaseline(request));
        BudgetEnforcementResult budget = h.enforcer().enforceRequestBudget("req-7", "tenant-a", policy("tenant-a", 10.0));
        assertFalse(budget.compliant());
        assertEquals("LEDGER_MEASUREMENT_UNAVAILABLE", budget.violations().get(0).ruleId());
    }

    @Test
    void aSecondLedgerEntryForTheSameRequestInvalidatesMeasurementRetrieval() {
        // Blocker evidence (PD-2): the approved count-all-then-verify rule means an execution record
        // written after a pre-existing measurement for the same (tenant, request) makes both unusable.
        JourneyHarness h = new JourneyHarness();
        h.store.write(verifiedFixture("req-8", "tenant-a", 8.0, 6.0));
        assertTrue(h.reporter.getRequestCost("req-8", "tenant-a").isPresent());

        h.store.write(CostLedgerEntry.unverifiedFallback(
            "entry-second", "req-8", "tenant-a", "org-1", "task-1", Instant.parse("2026-11-04T00:00:00Z")));

        assertTrue(h.reporter.getRequestCost("req-8", "tenant-a").isEmpty());
    }

    // ------------------------------------------------------------------ fixtures

    private static OutputSchema schema() {
        return new OutputSchema(List.of(
            new OutputSchema.RequiredField("answer", String.class),
            new OutputSchema.RequiredField("confidence", Double.class)));
    }

    private static CandidateOutput goodOutput() {
        return new CandidateOutput("four", Map.of("answer", "four", "confidence", 0.9));
    }

    /** TEST FIXTURE: a schema-valid request with a STABLE system instruction. */
    private static ControlPlaneRequest request(
            String requestId, String tenantId, String userInput, BudgetConstraints budget) {
        InstructionContext systemContext = new InstructionContext(
            SECURITY_INSTRUCTION, InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 8, null);
        return new ControlPlaneRequest(
            "1.0.0", requestId, "corr-" + requestId, tenantId, "org-1",
            "app-journey", null, null, null, "task-journey", null, 0,
            RequestType.GENERIC_LLM,
            userInput, systemContext, null, null,
            new QualityRequirements(0.9, QualityRequirements.QualityTier.STANDARD, false, true),
            new LatencyRequirements(2000, 500, true),
            budget,
            new SecurityClassification(SecurityClassification.Level.INTERNAL, false, null, null),
            null, null,
            false,
            Map.of(), Instant.parse("2026-11-04T00:00:00Z"), null);
    }

    /** TEST FIXTURE: a schema-valid OptimizationPolicy for {@code tenantId} with the given cap. */
    private static OptimizationPolicy policy(String tenantId, Double maxCostPerRequest) {
        return new OptimizationPolicy(
            "policy-journey", "1.0.0", "1.0.0", tenantId, "org-1",
            Instant.parse("2026-01-01T00:00:00Z"), null,
            List.of(), List.of(), OptimizationPolicy.OptimizationDepth.STANDARD, false,
            List.of(), List.of(), "model-1", false,
            null, null, maxCostPerRequest, null,
            null, null,
            0.8, 0.8, 0.1,
            false, false, 0.9, false,
            OptimizationPolicy.PiiHandling.SCRUB, null,
            List.of(), 1.0, false,
            "test-author", null, "test fixture — EAIOC-DELIVERY-01 journey");
    }

    /**
     * FIXTURE ONLY — a hand-built {@code verified = true} entry. Nothing in P0 can measure the 58
     * canonical fields, so this is a stand-in for a future measurement source, exactly as in the
     * approved P0 integration tests. It must never be read as evidence that P0 produces verified data.
     */
    private static CostLedgerEntry verifiedFixture(
            String requestId, String tenantId, double baselineCost, double actualCost) {
        assertNotNull(requestId);
        return new CostLedgerEntry(
            "entry-" + requestId, requestId, tenantId, "org-1", null, null, "task-1",
            Instant.parse("2026-11-04T00:00:00Z"),
            100, 50, 100, 50, 0, 0, 0, 0, 0,
            baselineCost, actualCost, 0.0, 0.0, 0.0, 0.0, 0.0,
            Map.of(), "USD", "v1", "model-1", "provider-1",
            new CostLedgerEntry.Input(100, 100, 0, 0, 0, 0, 0, 0, 0, 100),
            new CostLedgerEntry.Output(50, 50, 0, 0),
            new CostLedgerEntry.Cache(0, 0, 0, 0, 0, 0, 0),
            new CostLedgerEntry.Model("model-1", "model-1", "DIRECT", false, "MEDIUM", null),
            new CostLedgerEntry.Tools(0, 0, 0, 0, 0),
            new CostLedgerEntry.Workflow(0, 0, 0, 0, 0),
            new CostLedgerEntry.Cost(actualCost, 0.0, 0.0, 0.0, 0.0, actualCost, 0.0, 0.0, 0.0),
            new CostLedgerEntry.Performance(100, 50, 50, 0, 0, 0),
            new CostLedgerEntry.Quality(1.0, 1.0, true, 1.0, 1.0, true),
            true);
    }
}
