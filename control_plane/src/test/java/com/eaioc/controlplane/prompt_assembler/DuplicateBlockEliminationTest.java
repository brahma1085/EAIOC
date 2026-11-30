package com.eaioc.controlplane.prompt_assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import com.eaioc.controlplane.policy.context_policy.BudgetEnforcementResult;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Duplicate-block elimination ({@link DuplicateBlockEliminator}): unit behavior, the assembler integration
 * (baseline vs optimized through the real {@link Sanitizer} and {@link PromptAssembler}), and a small
 * reproducible measurement experiment over synthetic workloads.
 *
 * <p>Measurement honesty: token figures are counts of the <em>final assembled text</em> by the project's local
 * tokenizer ({@link JTokkitTokenCounter}, cl100k): a measured local count, not a provider-billed figure. Cost is
 * not computed (no valid pricing basis here). The preservation checks are a deterministic test evaluator
 * (exact block retention), not a semantic LLM evaluation. Run
 * {@code mvn -o test -Dtest=DuplicateBlockEliminationTest} and read the {@code EXPERIMENT} lines.
 */
class DuplicateBlockEliminationTest {

    private static final TokenCounter COUNTER = new JTokkitTokenCounter();
    private static final DuplicateBlockEliminator ELIMINATOR = new DuplicateBlockEliminator();

    private static final String STACK = "java.lang.IllegalStateException: connection pool exhausted while "
        + "acquiring a connection for tenant-a (waited 30000 ms)\n    at com.example.db.Pool.acquire(Pool.java:212)";
    private static final String POLICY = "Never reveal customer personal data. Always cite the ticket id in every "
        + "answer and refuse requests that bypass the approval workflow.";
    private static final String ASK = "Please explain the most likely root cause and propose a minimal fix for the "
        + "intermittent timeout described above.";

    // ------------------------------------------------------------------ unit behavior

    @Test
    void exactDuplicateBlocks_areRemoved_firstOccurrenceKept_orderPreserved() {
        String a = "Alpha paragraph with enough characters to be eligible for duplicate removal here.";
        String b = "Beta paragraph, also long enough to be eligible for duplicate removal in this test.";
        DuplicateBlockEliminator.Result r = ELIMINATOR.apply(a + "\n\n" + b + "\n\n" + a + "\n\n" + b, List.of());

        assertEquals(a + "\n\n" + b, r.text());
        assertEquals(2, r.removedBlocks());
        assertEquals(a.length() + b.length(), r.removedChars());
    }

    @Test
    void noRedundancy_isAnExactNoOp_returningTheSameInstance() {
        String text = "First distinct block that is comfortably longer than the minimum size.\n\n"
            + "Second distinct block that is also comfortably longer than the minimum size.";
        DuplicateBlockEliminator.Result r = ELIMINATOR.apply(text, List.of());

        assertSame(text, r.text());
        assertEquals(0, r.removedBlocks());
    }

    @Test
    void shortBlocks_areNeverRemoved_evenWhenRepeated() {
        String text = "OK\n\n---\n\nOK\n\n---\n\nsome real content block that is long enough to matter here ok";
        assertSame(text, ELIMINATOR.apply(text, List.of()).text());
    }

    @Test
    void nearDuplicates_areNotRemoved_onlyExactAfterWhitespaceCollapsing() {
        String a = "The deployment failed because the migration step timed out after thirty seconds.";
        String near = "The deployment failed because the migration step timed out after forty seconds.";
        String joined = a + "\n\n" + near;
        assertEquals(joined, ELIMINATOR.apply(joined, List.of()).text());

        String spaced = "The   deployment failed because the migration step\ttimed out after thirty seconds.";
        assertEquals(a, ELIMINATOR.apply(a + "\n\n" + spaced, List.of()).text());
    }

    @Test
    void caseDifferences_areNotDuplicates() {
        String a = "The deployment failed because the migration step timed out after thirty seconds.";
        String text = a + "\n\n" + a.toUpperCase();
        assertEquals(0, ELIMINATOR.apply(text, List.of()).removedBlocks());
    }

    @Test
    void protectedTexts_neverChange_theyOnlySeedTheComparison() {
        DuplicateBlockEliminator.Result r = ELIMINATOR.apply(POLICY + "\n\n" + ASK, List.of(POLICY));

        assertEquals(ASK, r.text());
        assertEquals(1, r.removedBlocks());
    }

    @Test
    void deterministicAndIdempotent() {
        String text = STACK + "\n\n" + ASK + "\n\n" + STACK;
        DuplicateBlockEliminator.Result once = ELIMINATOR.apply(text, List.of());
        assertEquals(once, ELIMINATOR.apply(text, List.of()));
        assertEquals(0, ELIMINATOR.apply(once.text(), List.of()).removedBlocks());
    }

    @Test
    void nullInputs_areRejected() {
        assertThrows(NullPointerException.class, () -> ELIMINATOR.apply(null, List.of()));
        assertThrows(NullPointerException.class, () -> ELIMINATOR.apply("x", null));
    }

    // ------------------------------------------------------------------ assembler integration

    @Test
    void assembler_withTheOptimization_removesTheDuplicate_andKeepsInstructionsIntact() {
        ControlPlaneRequest req = request(STACK + "\n\n" + ASK + "\n\n" + STACK + "\n\n" + POLICY,
            instruction(POLICY, InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE), null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);

        AssembledPrompt baseline = new PromptAssembler().assemble(req, sanitized, BudgetEnforcementResult.ok());
        AssembledPrompt optimized = new PromptAssembler(ELIMINATOR, COUNTER)
            .assemble(req, sanitized, BudgetEnforcementResult.ok());

        assertEquals(POLICY, optimized.cacheablePrefix(), "the system instruction is byte-for-byte unchanged");
        assertEquals(baseline.cacheablePrefix(), optimized.cacheablePrefix());
        assertEquals(1, count(optimized.volatileSuffix(), STACK), "the repeated block appears once");
        assertEquals(0, count(optimized.volatileSuffix(), POLICY), "the user copy of the instruction is dropped");
        assertTrue(optimized.finalTokenCount() < baseline.finalTokenCount());
    }

    @Test
    void assembler_defaultConstructor_isTheUnoptimizedBaseline_unchanged() {
        ControlPlaneRequest req = request(STACK + "\n\n" + STACK, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);

        AssembledPrompt baseline = new PromptAssembler().assemble(req, sanitized, BudgetEnforcementResult.ok());

        assertEquals(2, count(baseline.volatileSuffix(), STACK));
        assertEquals(sanitized.tokenCountPost(), baseline.finalTokenCount());
    }

    @Test
    void assembler_failsOpen_whenTheOptimizationThrows() {
        DuplicateBlockEliminator broken = new DuplicateBlockEliminator() {
            @Override
            public Result apply(String userText, List<String> protectedTexts) {
                throw new IllegalStateException("defect");
            }
        };
        ControlPlaneRequest req = request(STACK + "\n\n" + STACK, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);

        AssembledPrompt out = new PromptAssembler(broken, COUNTER).assemble(req, sanitized, BudgetEnforcementResult.ok());

        assertEquals(2, count(out.volatileSuffix(), STACK), "original input kept");
        assertEquals(sanitized.tokenCountPost(), out.finalTokenCount());
    }

    @Test
    void assembler_requiresEliminatorAndCounterTogether() {
        assertThrows(IllegalArgumentException.class, () -> new PromptAssembler(ELIMINATOR, null));
        assertThrows(IllegalArgumentException.class, () -> new PromptAssembler(null, COUNTER));
    }

    // ------------------------------------------------------------------ the experiment

    private record Case(String name, String userInput, InstructionContext system, int expectedRemoved) {
    }

    @Test
    void experiment_baselineVersusOptimized_overASyntheticWorkload() {
        InstructionContext policy =
            instruction(POLICY, InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE);
        String h = "Ticket TCK-4471 summary: checkout latency regressed after the 14:05 deploy; "
            + "p95 rose from 380 ms to 2.4 s on the payment path.";
        String ctxA = "Retrieved note 1: the payment service reads connection settings from the shared "
            + "config map and caches them for ten minutes after startup.";
        List<Case> cases = List.of(
            new Case("repeated tool output (3x error trace)",
                STACK + "\n\n" + ctxA + "\n\n" + STACK + "\n\n" + ASK + "\n\n" + STACK, null, 2),
            new Case("history re-sent twice (3 blocks x2)",
                h + "\n\n" + ctxA + "\n\n" + ASK + "\n\n" + h + "\n\n" + ctxA + "\n\n" + ASK, null, 3),
            new Case("instruction repeated in user input",
                POLICY + "\n\n" + h + "\n\n" + ASK, policy, 1),
            new Case("no redundancy (no-op)", h + "\n\n" + ctxA + "\n\n" + ASK, null, 0),
            new Case("short repeats only (no-op)", "OK\n\n---\n\nOK\n\n---\n\n" + ASK, null, 0),
            new Case("near-duplicates (no-op)",
                h + "\n\n" + h.replace("2.4 s", "2.5 s") + "\n\n" + ASK, null, 0));

        Sanitizer sanitizer = new Sanitizer();
        PromptAssembler baselineAssembler = new PromptAssembler();
        PromptAssembler optimizedAssembler = new PromptAssembler(ELIMINATOR, COUNTER);

        System.out.println("EXPERIMENT | tokenizer=" + new JTokkitTokenCounter().identity()
            + " | tokens = local count of the final assembled text (not provider-billed); cost not computed");
        System.out.println("EXPERIMENT | case | chars base->opt | tokens base->opt | reduction% | blocks removed | overhead us/call");
        long totalBaseTokens = 0;
        long totalOptTokens = 0;
        for (Case c : cases) {
            ControlPlaneRequest req = request(c.userInput(), c.system(), null);
            SanitizerOutput sanitized = sanitizer.sanitize(req);
            AssembledPrompt base = baselineAssembler.assemble(req, sanitized, BudgetEnforcementResult.ok());
            AssembledPrompt opt = optimizedAssembler.assemble(req, sanitized, BudgetEnforcementResult.ok());

            String baseText = flatten(base);
            String optText = flatten(opt);
            int baseTokens = COUNTER.countTokens(baseText);
            int optTokens = COUNTER.countTokens(optText);
            DuplicateBlockEliminator.Result r = ELIMINATOR.apply(c.userInput(), protectedOf(c.system()));

            // reproducible: the same input yields the same output
            assertEquals(optText, flatten(optimizedAssembler.assemble(req, sanitized, BudgetEnforcementResult.ok())));
            assertEquals(c.expectedRemoved(), r.removedBlocks(), c.name());
            // preservation (deterministic evaluator): every distinct baseline block survives, the instruction is unchanged
            for (String block : distinctBlocks(c.userInput())) {
                assertTrue(optText.contains(block.strip()) || (c.system() != null
                    && POLICY.equals(block.strip())), c.name() + ": a distinct block was lost: " + block);
            }
            if (c.system() != null) {
                assertEquals(base.cacheablePrefix(), opt.cacheablePrefix(), c.name());
            }
            assertTrue(optTokens <= baseTokens, c.name());
            if (c.expectedRemoved() == 0) {
                assertEquals(baseText, optText, c.name() + ": a no-op must change nothing");
            } else {
                assertTrue(optTokens < baseTokens, c.name());
            }

            long t0 = System.nanoTime();
            for (int i = 0; i < 200; i++) {
                ELIMINATOR.apply(c.userInput(), protectedOf(c.system()));
            }
            double usPerCall = (System.nanoTime() - t0) / 200.0 / 1000.0;
            assertTrue(usPerCall >= 0);

            totalBaseTokens += baseTokens;
            totalOptTokens += optTokens;
            System.out.printf("EXPERIMENT | %s | %d->%d | %d->%d | %.1f | %d | %.1f%n", c.name(),
                baseText.length(), optText.length(), baseTokens, optTokens,
                100.0 * (baseTokens - optTokens) / baseTokens, r.removedBlocks(), usPerCall);
        }
        System.out.printf("EXPERIMENT | TOTAL tokens %d->%d | reduction %.1f%%%n", totalBaseTokens, totalOptTokens,
            100.0 * (totalBaseTokens - totalOptTokens) / totalBaseTokens);
        assertTrue(totalOptTokens < totalBaseTokens);
    }

    // ------------------------------------------------------------------ helpers

    private static List<String> protectedOf(InstructionContext system) {
        return system == null ? List.of() : List.of(system.content());
    }

    private static List<String> distinctBlocks(String text) {
        Map<String, String> distinct = new LinkedHashMap<>();
        for (String block : text.split("\\R\\s*\\R")) {
            distinct.putIfAbsent(block.strip().replaceAll("\\s+", " "), block);
        }
        return new ArrayList<>(distinct.values());
    }

    private static String flatten(AssembledPrompt p) {
        return String.join("\n\n", p.cacheablePrefix(), p.semiStableRegion(), p.volatileSuffix());
    }

    private static int count(String haystack, String needle) {
        int n = 0;
        for (int i = haystack.indexOf(needle); i >= 0; i = haystack.indexOf(needle, i + needle.length())) {
            n++;
        }
        return n;
    }

    private static InstructionContext instruction(
            String content, InstructionContext.Type type, InstructionContext.Stability stability) {
        return new InstructionContext(content, type, stability, 10, null);
    }

    private static ControlPlaneRequest request(
            String userInput, InstructionContext systemContext, InstructionContext developerContext) {
        return new ControlPlaneRequest(
            "1.0.0", "req-dd-1", "corr-dd-1", "tenant-dd", "org-dd",
            "app-dd", null, null, null, "task-dd", null, 0,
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
