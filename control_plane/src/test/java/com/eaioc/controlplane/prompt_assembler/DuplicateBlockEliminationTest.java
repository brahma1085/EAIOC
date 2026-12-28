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
    void nearDuplicates_areNotRemoved_onlyExactMatchesIgnoringLineEndingsAndTrailingWhitespace() {
        String a = "The deployment failed because the migration step timed out after thirty seconds.";
        String near = "The deployment failed because the migration step timed out after forty seconds.";
        String joined = a + "\n\n" + near;
        assertEquals(joined, ELIMINATOR.apply(joined, List.of()).text());

        // interior spacing is significant: it is not an exact duplicate
        String spaced = "The   deployment failed because the migration step\ttimed out after thirty seconds.";
        assertEquals(0, ELIMINATOR.apply(a + "\n\n" + spaced, List.of()).removedBlocks());
        // trailing whitespace is not significant
        assertEquals(a, ELIMINATOR.apply(a + "\n\n" + a + "   ", List.of()).text());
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
        // S3-A5 seed none (REM-P0.5.B-01): the user's own copy of the instruction text is retained, never dropped
        assertEquals(1, count(optimized.volatileSuffix(), POLICY), "the user copy of the instruction is retained");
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

    // ------------------------------------------------------------------ safety remediation (quality review)

    private static final String LONG_A = "Alpha paragraph with enough characters to be eligible for duplicate removal here.";
    private static final String LONG_B = "Beta paragraph, also long enough to be eligible for duplicate removal in this test.";

    @Test
    void wholeUserInputEqualToProtectedText_isANoOp_theRequestIsNeverErased() {
        DuplicateBlockEliminator.Result r = ELIMINATOR.apply(POLICY, List.of(POLICY));
        assertSame(POLICY, r.text());
        assertEquals(0, r.removedBlocks());

        String twoBlocks = POLICY + "\n\n" + ASK;
        DuplicateBlockEliminator.Result both = ELIMINATOR.apply(twoBlocks, List.of(POLICY, ASK));
        assertSame(twoBlocks, both.text());
    }

    @Test
    void indentationOrLayoutDifferences_areNotDuplicates() {
        String py1 = "def f(x):\n    if x:\n        return compute_the_important_value_for(x)";
        String py2 = "def f(x):\n    if x:\n    return compute_the_important_value_for(x)";
        assertEquals(0, ELIMINATOR.apply(py1 + "\n\n" + py2, List.of()).removedBlocks());

        String nested = "  child_key: a_sufficiently_long_value_to_pass_the_minimum_length_x";
        String top = "child_key: a_sufficiently_long_value_to_pass_the_minimum_length_x";
        assertEquals(0, ELIMINATOR.apply(nested + "\n\n" + top, List.of()).removedBlocks());

        // identical layout is still a duplicate
        assertEquals(1, ELIMINATOR.apply(py1 + "\n\n" + py1, List.of()).removedBlocks());
    }

    @Test
    void fencedCode_isOneBlock_neverSplitOnItsInternalBlankLines() {
        String shared = "    return the_shared_statement_that_is_long_enough_to_be_eligible(x)";
        String f1 = "```python\ndef f(x):\n    a = 1\n\n" + shared + "\n\n    b = 2\n```";
        String f2 = "```python\ndef g(x):\n    c = 3\n\n" + shared + "\n\n    d = 4\n```";
        String text = f1 + "\n\n" + f2;
        assertSame(text, ELIMINATOR.apply(text, List.of()).text(), "a shared fragment must not be cut out of a fence");

        // a whole identical fence is a genuine duplicate
        assertEquals(f1, ELIMINATOR.apply(f1 + "\n\n" + f1, List.of()).text());
    }

    @Test
    void originalSeparatorsAndTrailingTextArePreserved_onlyTheRemovedBlockGoes() {
        String text = LONG_A + "\r\n\r\n" + LONG_A + "\n\n\n\n" + LONG_B + "\n\n";
        // a removed block goes with the separator that followed it; every other separator is untouched
        assertEquals(LONG_A + "\r\n\r\n" + LONG_B + "\n\n", ELIMINATOR.apply(text, List.of()).text());

        String lead = "\n  " + LONG_A + "\n\n" + LONG_B + "\n\n  " + LONG_A + "\n";
        assertEquals("\n  " + LONG_A + "\n\n" + LONG_B + "\n", ELIMINATOR.apply(lead, List.of()).text());
    }

    @Test
    void boundary_39and40CollapsedCharacters() {
        String b39 = "a".repeat(39);
        String b40 = "b".repeat(40);
        assertEquals(0, ELIMINATOR.apply(b39 + "\n\n" + b39, List.of()).removedBlocks(), "39 is never eligible");
        assertEquals(1, ELIMINATOR.apply(b40 + "\n\n" + b40, List.of()).removedBlocks(), "40 is eligible");
    }

    @Test
    void crlfAndLfVariants_ofTheSameBlock_areDuplicates() {
        String crlf = "Line one of a block that is long enough\r\nline two of the same block continues here";
        String lf = "Line one of a block that is long enough\nline two of the same block continues here";
        assertEquals(1, ELIMINATOR.apply(crlf + "\n\n" + lf, List.of()).removedBlocks());
    }

    @Test
    void assembler_developerInstruction_isNeverASeed_theUserCopyIsRetained_andInstructionsStayIntact() {
        ControlPlaneRequest req = request(POLICY + "\n\n" + ASK, null,
            instruction(POLICY, InstructionContext.Type.DEVELOPER, InstructionContext.Stability.STABLE));
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        AssembledPrompt out = new PromptAssembler(ELIMINATOR, COUNTER)
            .assemble(req, sanitized, BudgetEnforcementResult.ok());

        assertEquals(POLICY, out.cacheablePrefix());
        assertEquals(1, count(out.volatileSuffix(), POLICY), "seed none: the user copy of protected text is retained");
        assertEquals(1, count(out.volatileSuffix(), ASK));
    }

    @Test
    void assembler_failsOpen_whenTheTokenCounterThrows_andKeepsTheOriginalCount() {
        TokenCounter failing = new TokenCounter() {
            @Override
            public com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounterIdentity identity() {
                return COUNTER.identity();
            }

            @Override
            public int countTokens(String text) {
                throw new IllegalStateException("counter down");
            }
        };
        ControlPlaneRequest req = request(STACK + "\n\n" + STACK, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);

        AssembledPrompt out = new PromptAssembler(ELIMINATOR, failing)
            .assemble(req, sanitized, BudgetEnforcementResult.ok());

        assertEquals(2, count(out.volatileSuffix(), STACK), "original input kept");
        assertEquals(sanitized.tokenCountPost(), out.finalTokenCount(), "no optimized measurement reported");
    }

    @Test
    void assembler_skipsTheOptimization_whenTheCounterIsNotTheSanitizersTokenizer() {
        TokenCounter other = new TokenCounter() {
            @Override
            public com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounterIdentity identity() {
                return new com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounterIdentity("other", "0");
            }

            @Override
            public int countTokens(String text) {
                return COUNTER.countTokens(text);
            }
        };
        ControlPlaneRequest req = request(STACK + "\n\n" + STACK, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);

        AssembledPrompt out = new PromptAssembler(ELIMINATOR, other)
            .assemble(req, sanitized, BudgetEnforcementResult.ok());

        assertEquals(2, count(out.volatileSuffix(), STACK));
        assertEquals(sanitized.tokenCountPost(), out.finalTokenCount());
    }

    @Test
    void assembler_leavesAnAllDuplicateOfProtectedInputIntact_soTheRequestIsStillSent() {
        ControlPlaneRequest req = request(POLICY, instruction(POLICY,
            InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE), null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        AssembledPrompt out = new PromptAssembler(ELIMINATOR, COUNTER)
            .assemble(req, sanitized, BudgetEnforcementResult.ok());

        assertEquals(1, count(out.volatileSuffix(), POLICY), "the user's request text must still be present");
    }

    @Test
    void tildeFence_isOneBlock_andABacktickFenceIsNotClosedByTildes() {
        String shared = "    return the_shared_statement_that_is_long_enough_to_be_eligible(x)";
        String f1 = "~~~\nhead one\n\n" + shared + "\n~~~";
        String f2 = "~~~\nhead two\n\n" + shared + "\n~~~";
        assertEquals(0, ELIMINATOR.apply(f1 + "\n\n" + f2, List.of()).removedBlocks());

        String open = "```\nfirst\n~~~\n\n" + shared + "\n\nsecond\n\n" + shared;
        assertEquals(0, ELIMINATOR.apply(open, List.of()).removedBlocks(), "~~~ does not close a ``` fence");
    }

    @Test
    void unclosedFence_swallowsTheRest_soNothingAfterItIsRemoved() {
        String text = "```\n" + LONG_A + "\n\n" + LONG_A;
        assertSame(text, ELIMINATOR.apply(text, List.of()).text());
    }

    @Test
    void otherLineTerminators_areBlockBoundariesAndArePreservedByteForByte() {
        String text = LONG_A + "\r\r" + LONG_B + "\r\r" + LONG_A + "\u2028\u2028" + LONG_B + "\u2028\u2028";
        // only the repeated A goes, with the separator that followed it; the rest is untouched
        DuplicateBlockEliminator.Result r = ELIMINATOR.apply(text, List.of());
        assertEquals(2, r.removedBlocks());
        assertEquals(LONG_A + "\r\r" + LONG_B + "  ", r.text()); // original trailing text kept
    }

    @Test
    void removalOrdering_firstBlockProtected_thenKeptFollowedByRemoved_andAllButOne() {
        // first block duplicates protected text: removed with its following separator
        assertEquals(LONG_B, ELIMINATOR.apply(LONG_A + "\n\n" + LONG_B, List.of(LONG_A)).text());
        // kept followed by several removed blocks keeps the trailing text
        assertEquals(LONG_A + "\n\n" + LONG_B + "\n",
            ELIMINATOR.apply(LONG_A + "\n\n" + LONG_B + "\n\n" + LONG_A + "\n\n" + LONG_B + "\n", List.of()).text());
        // all but one removed
        assertEquals(LONG_A, ELIMINATOR.apply(LONG_A + "\n\n" + LONG_A + "\n\n" + LONG_A, List.of()).text());
    }

    @Test
    void thresholdCountsCollapsedContent_soShortIndentedStructureIsNeverRemoved() {
        String list = "    - a\n    - b\n    - c\n    - d\n    - e\n    - f";
        String text = list + "\n\n" + list;
        assertSame(text, ELIMINATOR.apply(text, List.of()).text());
    }

    @Test
    void assembler_skipsWhenTheRecountIsNotASaving() {
        TokenCounter inflated = new TokenCounter() {
            @Override
            public com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounterIdentity identity() {
                return COUNTER.identity();
            }

            @Override
            public int countTokens(String text) {
                return 1_000_000;
            }
        };
        ControlPlaneRequest req = request(STACK + "\n\n" + STACK, null, null);
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        AssembledPrompt out = new PromptAssembler(ELIMINATOR, inflated)
            .assemble(req, sanitized, BudgetEnforcementResult.ok());

        assertEquals(2, count(out.volatileSuffix(), STACK), "no net saving: the original is kept");
        assertEquals(sanitized.tokenCountPost(), out.finalTokenCount());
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
            new Case("instruction repeated in user input (seed none: retained, no-op)",
                POLICY + "\n\n" + h + "\n\n" + ASK, policy, 0),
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
            // the assembler seeds no protected text (S3-A5), so the expected count is computed with an empty seed
            DuplicateBlockEliminator.Result r = ELIMINATOR.apply(c.userInput(), List.of());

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
