package com.eaioc.controlplane.prompt_assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.core.schemas.InstructionContext;
import com.eaioc.controlplane.core.schemas.LatencyRequirements;
import com.eaioc.controlplane.core.schemas.QualityRequirements;
import com.eaioc.controlplane.core.schemas.RequestType;
import com.eaioc.controlplane.core.schemas.SecurityClassification;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.JTokkitTokenCounter;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.SanitizerOutput;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounter;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounterIdentity;
import com.eaioc.controlplane.policy.context_policy.BudgetEnforcementResult;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

/**
 * The TECH-004 deterministic quality checkpoint and the inspectable {@link DuplicateBlockDecision}. These
 * are structural-preservation checks on an exact-match transformation: they establish "only exact duplicate
 * blocks were removed, nothing else", never semantic equivalence. Token figures are local tokenizer counts.
 */
class DuplicateBlockQualityGateTest {

    private static final TokenCounter COUNTER = new JTokkitTokenCounter();
    private static final DuplicateBlockEliminator REAL = new DuplicateBlockEliminator();

    private static final String A = "Alpha paragraph with enough characters to be eligible for duplicate removal here.";
    private static final String B = "Beta paragraph, also long enough to be eligible for duplicate removal in this test.";
    private static final String C = "Gamma paragraph that is unique content and must never be removed by this stage.";
    private static final String POLICY = "Never reveal customer personal data. Always cite the ticket id in every "
        + "answer and refuse requests that bypass the approval workflow.";

    /** An eliminator that returns whatever the test dictates, to prove the gate catches a faulty one. */
    private static DuplicateBlockEliminator faulty(Function<String, DuplicateBlockEliminator.Result> f) {
        return new DuplicateBlockEliminator() {
            @Override
            public Result apply(String userText, List<String> protectedTexts) {
                return f.apply(userText);
            }
        };
    }

    // ------------------------------------------------------------------ the gate on its own

    @Test
    void gate_acceptsTheRealEliminatorsOutput() {
        String text = A + "\n\n" + B + "\n\n" + A + "\n\n" + C + "\n\n" + B;
        DuplicateBlockEliminator.Result r = REAL.apply(text, List.of());
        assertNull(DuplicateBlockQualityGate.violation(text, List.of(), r));
        assertEquals(2, r.removedBlocks());
    }

    @Test
    void gate_acceptsARemovalAgainstProtectedText() {
        String text = POLICY + "\n\n" + A;
        DuplicateBlockEliminator.Result r = REAL.apply(text, List.of(POLICY));
        assertNull(DuplicateBlockQualityGate.violation(text, List.of(POLICY), r));
    }

    @Test
    void gate_rejects_anEmptiedRequest() {
        String text = A + "\n\n" + B;
        var bad = new DuplicateBlockEliminator.Result("", 2, A.length() + B.length());
        assertEquals("request_would_be_empty", DuplicateBlockQualityGate.violation(text, List.of(), bad));
    }

    @Test
    void gate_rejects_removalOfUniqueContent() {
        String text = A + "\n\n" + B + "\n\n" + A;
        // drops the unique block B instead of the duplicate A
        var bad = new DuplicateBlockEliminator.Result(A + "\n\n" + A, 1, B.length());
        assertEquals("unique_line_lost", DuplicateBlockQualityGate.violation(text, List.of(), bad));
    }

    @Test
    void gate_rejects_anAlteredKeptBlock_atLineLevel() {
        String text = A + "\n\n" + B + "\n\n" + A;
        var bad = new DuplicateBlockEliminator.Result(A + "\n\n" + B.replace("Beta", "BETA"), 1, A.length());
        assertEquals("unique_line_lost", DuplicateBlockQualityGate.violation(text, List.of(), bad));
    }

    @Test
    void gate_rejects_keepingTheLaterCopy_theFirstOccurrenceMustBeKept() {
        String text = A + "\n\n" + B + "\n\n" + A;
        var bad = new DuplicateBlockEliminator.Result(B + "\n\n" + A, 1, A.length());
        assertEquals("removed_block_without_canonical_copy", DuplicateBlockQualityGate.violation(text, List.of(), bad));
    }

    @Test
    void gate_rejects_reorderedContent() {
        String text = A + "\n\n" + B;
        var bad = new DuplicateBlockEliminator.Result(B + "\n\n" + A, 0, 0);
        assertEquals("lines_not_subsequence", DuplicateBlockQualityGate.violation(text, List.of(), bad));
    }

    @Test
    void gate_rejects_removalOfAShortDuplicateBlock_belowTheMinimum() {
        String text = A + "\n\nOK\n\nOK";
        // the line-level checks pass (OK survives); only the block-level minimum catches it
        var bad = new DuplicateBlockEliminator.Result(A + "\n\nOK", 1, 2);
        assertEquals("removed_block_below_minimum", DuplicateBlockQualityGate.violation(text, List.of(), bad));
    }

    @Test
    void gate_rejects_anOutputLongerThanTheInput() {
        var bad = new DuplicateBlockEliminator.Result(A + "\n\n" + A, 0, 0);
        assertEquals("optimized_longer_than_original", DuplicateBlockQualityGate.violation(A, List.of(), bad));
    }

    @Test
    void gate_rejects_aRewrittenSeparatorBetweenKeptBlocks() {
        String text = A + "\n\n\n\n" + B + "\n\n" + A;
        var bad = new DuplicateBlockEliminator.Result(A + "\n\n" + B, 1, A.length());
        assertEquals("separator_changed", DuplicateBlockQualityGate.violation(text, List.of(), bad));
        // and the real eliminator keeps the original separator
        DuplicateBlockEliminator.Result real = REAL.apply(text, List.of());
        assertNull(DuplicateBlockQualityGate.violation(text, List.of(), real));
        assertTrue(real.text().startsWith(A + "\n\n\n\n" + B));
    }

    @Test
    void verticalTabAndFormFeed_areLineBreaks_forTheSplitterAndTheKeyAlike() {
        String vt = "first line of a block that is long enough" + (char) 0x0B + "second line of the same block here";
        String lf = "first line of a block that is long enough\nsecond line of the same block here";
        String text = vt + "\n\n" + lf;
        DuplicateBlockEliminator.Result r = REAL.apply(text, List.of());
        assertEquals(1, r.removedBlocks());
        assertNull(DuplicateBlockQualityGate.violation(text, List.of(), r));
    }

    @Test
    void gate_rejects_wrongAccounting() {
        String text = A + "\n\n" + A;
        var bad = new DuplicateBlockEliminator.Result(A, 3, 999);
        assertEquals("removal_accounting_mismatch", DuplicateBlockQualityGate.violation(text, List.of(), bad));
    }

    @Test
    void gate_rejects_changedSurroundingText() {
        String text = "\n\n" + A + "\n\n" + A + "\n\n\n";
        var bad = new DuplicateBlockEliminator.Result(A, 1, A.length());
        assertEquals("surrounding_text_changed", DuplicateBlockQualityGate.violation(text, List.of(), bad));
    }

    @Test
    void gate_rejects_removalOfAShortUniqueBlock_atLineLevel() {
        String text = A + "\n\nOK\n\n" + A;
        // removes the short "OK" block (and the duplicate A) although short blocks are never eligible
        var bad = new DuplicateBlockEliminator.Result(A, 2, A.length() + 2);
        assertEquals("unique_line_lost", DuplicateBlockQualityGate.violation(text, List.of(), bad));
    }

    // ------------------------------------------------------------------ the decision through the assembler

    @Test
    void decision_applied_carriesStatusAndLocalMeasurement_noRequestText() {
        String text = A + "\n\n" + B + "\n\n" + A;
        ControlPlaneRequest req = request(text, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);

        Out out = run(REAL, COUNTER, req, sanitized);
        DuplicateBlockDecision d = out.decision();

        assertEquals(DuplicateBlockDecision.Status.APPLIED, d.status());
        assertEquals("tenant-qg", d.tenantId());
        assertEquals("req-qg-1", d.requestId());
        assertTrue(d.applied());
        assertEquals(text, sanitized.sanitizedInput(), "the original input stays recoverable from the SanitizerOutput");
        assertEquals(A + "\n\n" + B, out.prompt().volatileSuffix());
        assertEquals(1, d.removedBlocks());
        assertEquals(sanitized.tokenCountPost(), d.tokensBefore());
        assertEquals(COUNTER.countTokens(out.prompt().volatileSuffix()), d.tokensAfter());
        assertTrue(d.tokensSaved() > 0);
        assertEquals(sanitized.counter(), d.counter(), "the counts name the tokenizer that produced them");
        assertEquals(d.tokensAfter(), out.prompt().finalTokenCount());
    }

    @Test
    void decision_isDeterministic() {
        String text = A + "\n\n" + B + "\n\n" + A;
        ControlPlaneRequest req = request(text, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        assertEquals(run(REAL, COUNTER, req, sanitized).decision(), run(REAL, COUNTER, req, sanitized).decision());
    }

    @Test
    void decision_noDuplicates_isAnExactNoOp() {
        ControlPlaneRequest req = request(A + "\n\n" + B, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        Out out = run(REAL, COUNTER, req, sanitized);
        DuplicateBlockDecision d = out.decision();

        assertEquals(DuplicateBlockDecision.Status.NO_DUPLICATES, d.status());
        assertEquals(sanitized.sanitizedInput(), out.prompt().volatileSuffix());
        assertEquals(0, d.tokensSaved());
    }

    @Test
    void decision_isNull_whenTheOptimizationIsNotConfigured() {
        ControlPlaneRequest req = request(A + "\n\n" + A, null, null);
        Out out = run(null, null, req, new Sanitizer().sanitize(req));
        assertNull(out.decision());
        assertEquals(2, count(out.prompt().volatileSuffix(), A));
    }

    @Test
    void decision_rejected_onTokenizerMismatch_nothingIsRemoved() {
        TokenCounter other = new TokenCounter() {
            @Override
            public TokenCounterIdentity identity() {
                return new TokenCounterIdentity("other", "0");
            }

            @Override
            public int countTokens(String text) {
                return COUNTER.countTokens(text);
            }
        };
        ControlPlaneRequest req = request(A + "\n\n" + A, null, null);
        SanitizerOutput sanitizedMismatch = new Sanitizer().sanitize(req);
        Out outMismatch = run(REAL, other, req, sanitizedMismatch);
        DuplicateBlockDecision d = outMismatch.decision();

        assertEquals(DuplicateBlockDecision.Status.REJECTED_COUNTER_MISMATCH, d.status());
        assertEquals(sanitizedMismatch.sanitizedInput(), outMismatch.prompt().volatileSuffix());
        assertEquals(0, d.tokensSaved(), "a rejected optimization is never reported as a saving");
    }

    @Test
    void decision_rejected_whenNoTokenSavingIsDemonstrated() {
        TokenCounter inflated = fixedCountCounter(1_000_000);
        ControlPlaneRequest req = request(A + "\n\n" + A, null, null);
        SanitizerOutput sanitizedInflated = new Sanitizer().sanitize(req);
        Out outInflated = run(REAL, inflated, req, sanitizedInflated);
        DuplicateBlockDecision d = outInflated.decision();

        assertEquals(DuplicateBlockDecision.Status.REJECTED_NO_SAVING, d.status());
        assertEquals(0, d.removedBlocks(), "nothing was removed from the applied text");
        assertEquals(sanitizedInflated.sanitizedInput(), outInflated.prompt().volatileSuffix());
        assertEquals(0, d.tokensSaved());
    }

    @Test
    void decision_rejected_whenTheStructuralGateFails_originalKept() {
        // a faulty eliminator that silently drops unique content
        DuplicateBlockEliminator dropsUnique = faulty(t -> new DuplicateBlockEliminator.Result(A, 1, B.length()));
        String text = A + "\n\n" + B;
        ControlPlaneRequest req = request(text, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);

        Out out = run(dropsUnique, COUNTER, req, sanitized);

        assertEquals(DuplicateBlockDecision.Status.REJECTED_STRUCTURE, out.decision().status());
        assertEquals(0, out.decision().removedBlocks());
        assertEquals("unique_line_lost", out.decision().reason());
        assertEquals(text, out.prompt().volatileSuffix(), "the unoptimized input is what is sent");
        assertEquals(sanitized.tokenCountPost(), out.prompt().finalTokenCount());
    }

    @Test
    void decision_rejected_whenAFaultyEliminatorEmptiesTheRequest() {
        DuplicateBlockEliminator empties = faulty(t -> new DuplicateBlockEliminator.Result("", 1, t.length()));
        ControlPlaneRequest req = request(A, null, null);
        Out out = run(empties, COUNTER, req, new Sanitizer().sanitize(req));

        assertEquals("request_would_be_empty", out.decision().reason());
        assertEquals(A, out.prompt().volatileSuffix());
    }

    @Test
    void decision_failedOpen_whenTheEliminatorThrows() {
        DuplicateBlockEliminator broken = faulty(t -> {
            throw new IllegalStateException("defect");
        });
        ControlPlaneRequest req = request(A + "\n\n" + A, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        Out out = run(broken, COUNTER, req, sanitized);

        assertEquals(DuplicateBlockDecision.Status.FAILED_OPEN, out.decision().status());
        assertEquals(sanitized.sanitizedInput(), out.prompt().volatileSuffix());
        assertEquals(sanitized.tokenCountPost(), out.prompt().finalTokenCount());
    }

    @Test
    void decision_failedOpen_whenCountingThrows_noOptimizedMeasurementIsReported() {
        TokenCounter failing = new TokenCounter() {
            @Override
            public TokenCounterIdentity identity() {
                return COUNTER.identity();
            }

            @Override
            public int countTokens(String text) {
                throw new IllegalStateException("counter down");
            }
        };
        ControlPlaneRequest req = request(A + "\n\n" + A, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        Out out = run(REAL, failing, req, sanitized);

        assertEquals(DuplicateBlockDecision.Status.FAILED_OPEN, out.decision().status());
        assertEquals(sanitized.tokenCountPost(), out.decision().tokensAfter());
        assertEquals(2, count(out.prompt().volatileSuffix(), A));
    }

    @Test
    void protectedInstructionText_isNeverRemovedOrAltered_andIsNeverASeed() {
        ControlPlaneRequest req = request(POLICY + "\n\n" + A + "\n\n" + A,
            instruction(POLICY, InstructionContext.Type.SYSTEM), instruction(C, InstructionContext.Type.DEVELOPER));
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        Out out = run(REAL, COUNTER, req, sanitized);

        assertEquals(DuplicateBlockDecision.Status.APPLIED, out.decision().status());
        // S3-A5 "seed none": the user copy of the protected text is retained; only the user's own duplicate goes
        assertEquals(1, out.decision().removedBlocks(), "only the duplicate A; protected text is never a seed");
        assertEquals(POLICY + "\n\n" + C, out.prompt().cacheablePrefix(), "system + developer text byte-identical");
        assertEquals(1, count(out.prompt().cacheablePrefix(), POLICY));
        assertEquals(POLICY + "\n\n" + A, out.prompt().volatileSuffix(), "the user's copy of POLICY is retained");
    }

    @Test
    void contentThatDoesNotQualify_isReturnedByteForByte() {
        String fence = "```python\ndef f(x):\n    a = 1\n\n    return the_shared_statement_long_enough_here(x)\n```";
        String text = "intro\r\n\r\n" + fence + "\n\n\n  indented: " + A + "\n\nOK\n\nOK\n";
        ControlPlaneRequest req = request(text, null, null);
        Out out = run(REAL, COUNTER, req, new Sanitizer().sanitize(req));

        assertEquals(DuplicateBlockDecision.Status.NO_DUPLICATES, out.decision().status());
        assertEquals(text, out.prompt().volatileSuffix());
    }

    @Test
    void decisionToString_neverPrintsRequestContent() {
        ControlPlaneRequest req = request(A + "\n\n" + A, null, null);
        DuplicateBlockDecision d = run(REAL, COUNTER, req, new Sanitizer().sanitize(req)).decision();
        assertNotNull(d.toString());
        assertFalse(d.toString().contains("Alpha"));
    }

    // ------------------------------------------------------------------ helpers

    private record Out(AssembledPrompt prompt, DuplicateBlockDecision decision) {
    }

    /** Assembles through the public API and captures the decision from the assembler's sink. */
    private static Out run(
            DuplicateBlockEliminator eliminator, TokenCounter counter, ControlPlaneRequest req, SanitizerOutput sanitized) {
        java.util.concurrent.atomic.AtomicReference<DuplicateBlockDecision> seen =
            new java.util.concurrent.atomic.AtomicReference<>();
        AssembledPrompt prompt = new PromptAssembler(eliminator, counter, seen::set)
            .assemble(req, sanitized, BudgetEnforcementResult.ok());
        return new Out(prompt, seen.get());
    }

    private static TokenCounter fixedCountCounter(int count) {
        return new TokenCounter() {
            @Override
            public TokenCounterIdentity identity() {
                return COUNTER.identity();
            }

            @Override
            public int countTokens(String text) {
                return count;
            }
        };
    }

    private static int count(String haystack, String needle) {
        int n = 0;
        for (int i = haystack.indexOf(needle); i >= 0; i = haystack.indexOf(needle, i + needle.length())) {
            n++;
        }
        return n;
    }

    private static InstructionContext instruction(String content, InstructionContext.Type type) {
        return new InstructionContext(content, type, InstructionContext.Stability.STABLE, 10, null);
    }

    private static ControlPlaneRequest request(
            String userInput, InstructionContext systemContext, InstructionContext developerContext) {
        return new ControlPlaneRequest(
            "1.0.0", "req-qg-1", "corr-qg-1", "tenant-qg", "org-qg",
            "app-qg", null, null, null, "task-qg", null, 0,
            RequestType.GENERIC_LLM,
            userInput, systemContext, developerContext, null,
            new QualityRequirements(0.9, QualityRequirements.QualityTier.STANDARD, false, true),
            new LatencyRequirements(2000, 500, true),
            null,
            new SecurityClassification(SecurityClassification.Level.INTERNAL, false, null, null),
            null, null,
            false,
            Map.of(), Instant.parse("2026-11-30T00:00:00Z"), null);
    }
}
