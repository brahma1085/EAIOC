package com.eaioc.controlplane.prompt_assembler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.core.schemas.InstructionContext;
import com.eaioc.controlplane.core.schemas.LatencyRequirements;
import com.eaioc.controlplane.core.schemas.QualityRequirements;
import com.eaioc.controlplane.core.schemas.RequestType;
import com.eaioc.controlplane.core.schemas.SecurityClassification;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.JTokkitTokenCounter;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.SanitizerOutput;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounterIdentity;
import com.eaioc.controlplane.policy.context_policy.BudgetEnforcementResult;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

/**
 * EXE-P0.5.B, EXE-P0.5.D, and EXE-P0.5.E tests for {@link PromptAssembler} (architecture.md §12.2;
 * HD-CG-P0.5-01 to -04; execution-plan.md §18.8 B, D, and E rows).
 *
 * <p>Covers: assembly correctness for a representative input (system/developer/user content routed
 * to the correct region by {@code stability}); security-instruction preservation (system/developer
 * content survives verbatim); cache-stable-prefix ordering (regions stay structurally separate);
 * the vacuous SEMI-STABLE REGION at P0 scope; the final-token-count sum; the one conservative
 * failure path (missing {@link SanitizerOutput}); that a non-compliant {@link
 * BudgetEnforcementResult} does not block assembly (HD-CG-P0.5-03); (EXE-P0.5.D) exactly one
 * structured INFO log line per successful call, never carrying region content; and (EXE-P0.5.E)
 * that security-classified content is never dropped, truncated, or overwritten even when another
 * instruction contends for the same region — the only real contention point this schema admits,
 * since {@code PromptAssembler} has no reordering/prioritization mechanism to "force" at all (the
 * row's own "cache-stable-prefix reordering" language presupposes one that B's approved minimal
 * design never built; resolved the same way {@code EXE-P0.4.E} resolved an identical presupposition
 * for {@code PolicyBudgetEnforcer} — a functional test against the closest real stress point, plus
 * a structural test proving no such injection point exists). Independently confirmed, not merely
 * asserted (Verifier finding, 2026-10-08): {@code architecture.md} §24/§37 list "Context reordering"
 * as its own distinct optimization technique at maturity tier <b>P3</b> ("Advanced Optimization") —
 * categorically outside this P0 capability's approved scope, not something this unit's own design
 * omits or evades.
 */
class PromptAssemblerTest {

    private final PromptAssembler assembler = new PromptAssembler();
    private ListAppender<ILoggingEvent> logs;
    private Logger assemblerLog;

    @BeforeEach
    void attachLogCapture() {
        assemblerLog = (Logger) LoggerFactory.getLogger(PromptAssembler.class);
        logs = new ListAppender<>();
        logs.start();
        assemblerLog.addAppender(logs);
    }

    @AfterEach
    void detachLogCapture() {
        assemblerLog.detachAppender(logs);
    }

    @Test
    void assemblesStableSystemAndDeveloperContextIntoCacheablePrefixInOrder() {
        ControlPlaneRequest request = request(
            instruction("system instructions", InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 10),
            instruction("developer policy", InstructionContext.Type.DEVELOPER, InstructionContext.Stability.STABLE, 5));

        AssembledPrompt result = assembler.assemble(request, sanitized("user request text", 7), BudgetEnforcementResult.ok());

        assertEquals("system instructions\n\ndeveloper policy", result.cacheablePrefix());
        assertEquals("", result.semiStableRegion());
        assertEquals("user request text", result.volatileSuffix());
    }

    @Test
    void semiStableInstructionRoutesToSemiStableRegion() {
        ControlPlaneRequest request = request(
            instruction("project doc snapshot", InstructionContext.Type.DEVELOPER, InstructionContext.Stability.SEMI_STABLE, 3),
            null);

        AssembledPrompt result = assembler.assemble(request, sanitized("hi", 1), BudgetEnforcementResult.ok());

        assertEquals("project doc snapshot", result.semiStableRegion());
        assertEquals("", result.cacheablePrefix());
    }

    @Test
    void volatileInstructionRoutesToVolatileSuffixAfterSanitizedInput() {
        // architecture.md §12.2's own VOLATILE/DYNAMIC SUFFIX order: "current user request, current
        // retrieved context, current tool results, current task state" -- the user request leads.
        ControlPlaneRequest request = request(
            instruction("current task state", InstructionContext.Type.SYSTEM, InstructionContext.Stability.VOLATILE, 4),
            null);

        AssembledPrompt result = assembler.assemble(request, sanitized("the user's question", 6), BudgetEnforcementResult.ok());

        assertEquals("the user's question\n\ncurrent task state", result.volatileSuffix());
    }

    @Test
    void semiStableRegionIsEmptyWhenNoInstructionIsMarkedSemiStable() {
        // HD-CG-P0.5-04: no retrieval/memory layer exists in P0 (CORE-GAP-01); vacuously empty.
        ControlPlaneRequest request = request(null, null);

        AssembledPrompt result = assembler.assemble(request, sanitized("only the user input", 3), BudgetEnforcementResult.ok());

        assertEquals("", result.semiStableRegion());
    }

    @Test
    void securityInstructionContentSurvivesAssemblyVerbatim() {
        String secret = "do-not-bypass-this-security-instruction-4242";
        ControlPlaneRequest request = request(
            instruction(secret, InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 9), null);

        AssembledPrompt result = assembler.assemble(request, sanitized("input", 1), BudgetEnforcementResult.ok());

        // Exact equality, not mere containment: the region's full content must be exactly the
        // secret, unwrapped, unprefixed, unsuffixed -- a containment check alone would still pass
        // under a future refactor that wraps or duplicates the content (Reviewer finding).
        assertEquals(secret, result.cacheablePrefix());
        assertTrue(result.cacheablePrefix().contains(secret));
    }

    @Test
    void allThreeRegionsStayIsolatedWhenAllAreSimultaneouslyPopulated() {
        ControlPlaneRequest request = request(
            instruction("stable system prompt", InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 3),
            instruction("semi-stable developer note", InstructionContext.Type.DEVELOPER, InstructionContext.Stability.SEMI_STABLE, 2));

        AssembledPrompt result = assembler.assemble(request, sanitized("the volatile user request", 4), BudgetEnforcementResult.ok());

        assertEquals("stable system prompt", result.cacheablePrefix());
        assertEquals("semi-stable developer note", result.semiStableRegion());
        assertEquals("the volatile user request", result.volatileSuffix());
    }

    @Test
    void finalTokenCountSumsInstructionEstimatesAndSanitizerPostCount() {
        ControlPlaneRequest request = request(
            instruction("sys", InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 10),
            instruction("dev", InstructionContext.Type.DEVELOPER, InstructionContext.Stability.STABLE, 5));

        AssembledPrompt result = assembler.assemble(request, sanitized("input", 7), BudgetEnforcementResult.ok());

        assertEquals(22, result.finalTokenCount());
    }

    @Test
    void nullSanitizerOutputBlocksAssembly() {
        ControlPlaneRequest request = request(null, null);

        assertThrows(NullPointerException.class,
            () -> assembler.assemble(request, null, BudgetEnforcementResult.ok()));
    }

    @Test
    void nullBudgetResultBlocksAssembly() {
        ControlPlaneRequest request = request(null, null);

        assertThrows(NullPointerException.class,
            () -> assembler.assemble(request, sanitized("input", 1), null));
    }

    @Test
    void nonCompliantBudgetResultDoesNotBlockAssembly() {
        // HD-CG-P0.5-03: budget enforcement is Capability 4's own gate; not re-enforced here.
        ControlPlaneRequest request = request(null, null);
        BudgetEnforcementResult nonCompliant = new BudgetEnforcementResult(false, List.of());

        AssembledPrompt result = assembler.assemble(request, sanitized("input", 1), nonCompliant);

        assertEquals("input", result.volatileSuffix());
    }

    // EXE-P0.5.D: exactly one structured line per successful call (plan §18.8 D row).

    @Test
    void successfulAssemblyEmitsExactlyOneInfoLine() {
        ControlPlaneRequest request = request(
            instruction("sys", InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 3), null);

        AssembledPrompt result = assembler.assemble(request, sanitized("input", 4), BudgetEnforcementResult.ok());

        List<String> lines = linesContaining("event_type=PROMPT_ASSEMBLED");
        assertEquals(1, lines.size());
        assertEquals(1, allLines().size());
        assertEquals(Level.INFO, logs.list.get(0).getLevel());
        String line = lines.get(0);
        assertTrue(line.contains("component_id=PROMPT-ASSEMBLER"), line);
        assertTrue(line.contains("tenant_id=tenant-pa"), line);
        assertTrue(line.contains("request_id=req-pa-1"), line);
        assertTrue(line.contains("final_token_count=" + result.finalTokenCount()), line);
    }

    @Test
    void logLineNeverCarriesRegionContent() {
        String secret = "do-not-log-this-security-instruction-8675309";
        ControlPlaneRequest request = request(
            instruction(secret, InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 5), null);

        assembler.assemble(request, sanitized("also do not log this user input", 2), BudgetEnforcementResult.ok());

        assertFalse(allLines().stream().anyMatch(l -> l.contains(secret)));
        assertFalse(allLines().stream().anyMatch(l -> l.contains("also do not log this user input")));
    }

    private List<String> allLines() {
        return logs.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

    private List<String> linesContaining(String substring) {
        return allLines().stream().filter(l -> l.contains(substring)).toList();
    }

    // EXE-P0.5.E: security-classified content is never dropped, truncated, or overwritten (plan
    // §18.8 E row; root CLAUDE.md rule 6; SEC-001).

    @Test
    void securityClassifiedContentSurvivesVerbatimWhenSharingARegionWithAnotherInstruction() {
        // The row's own "cache-stable-prefix reordering" language presupposes a reordering/
        // optimization mechanism that PromptAssembler does not have (see the structural test
        // below) -- its region placement is a fixed rule, not a tunable one. The only real
        // contention point this schema admits is two STABLE instructions (systemContext and
        // developerContext) sharing the CACHEABLE PREFIX region; this test proves neither is
        // dropped, truncated, or overwritten by the other.
        String secret = "security-classified-instruction-must-survive-intact-13579";
        String contending = "a second, unrelated developer instruction occupying the same region";
        ControlPlaneRequest request = request(
            instruction(secret, InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 9),
            instruction(contending, InstructionContext.Type.DEVELOPER, InstructionContext.Stability.STABLE, 6));

        AssembledPrompt result = assembler.assemble(request, sanitized("input", 1), BudgetEnforcementResult.ok());

        // Exact equality: both contents present in full, in the documented system-before-developer
        // order, with nothing dropped or altered in between.
        assertEquals(secret + "\n\n" + contending, result.cacheablePrefix());
    }

    @Test
    void promptAssemblerHasNoReorderingOrPrioritizationInjectionPoint() {
        // Structural proof, not merely behavioral: no "cache-stable-prefix reordering" mechanism
        // is reachable through this class's public surface -- exactly one public method is
        // declared, and none of its parameters is ordering/priority/Comparator-shaped. (This
        // checks the public, caller-reachable surface specifically -- the DoD's own "assembly
        // path" language is necessarily public-API-reachable -- not every private helper.)
        long publicMethodCount = java.util.Arrays.stream(PromptAssembler.class.getMethods())
            .filter(m -> m.getDeclaringClass() == PromptAssembler.class)
            .count();
        assertEquals(1, publicMethodCount, "expected exactly one public method declared on PromptAssembler");

        java.lang.reflect.Method assemble;
        try {
            assemble = PromptAssembler.class.getMethod(
                "assemble", ControlPlaneRequest.class, SanitizerOutput.class, BudgetEnforcementResult.class);
        } catch (NoSuchMethodException e) {
            throw new AssertionError("assemble signature changed", e);
        }
        for (Class<?> paramType : assemble.getParameterTypes()) {
            String name = paramType.getSimpleName().toLowerCase();
            assertFalse(name.contains("comparator") || name.contains("order") || name.contains("priority"),
                "unexpected ordering-shaped parameter: " + paramType);
        }
    }


    // ======================================================================================================
    // REM-P0.5.B-01: duplicate-block stage conformance (Human Architect rulings S3-A5, S3-A6, S3-A7, Error)
    // ======================================================================================================

    private static final String DA = "Alpha paragraph with enough characters to be eligible for duplicate removal here.";
    private static final String DB = "Beta paragraph, also long enough to be eligible for duplicate removal in this test.";
    private static final String DP = "Never reveal customer personal data. Always cite the ticket id in every "
        + "answer and refuse requests that bypass the approval workflow.";
    private static final JTokkitTokenCounter DCOUNTER = new JTokkitTokenCounter();

    /** Counts calls, then behaves exactly like the real eliminator. */
    private static final class SpyEliminator extends DuplicateBlockEliminator {
        int calls;

        @Override
        public Result apply(String userText, List<String> protectedTexts) {
            calls++;
            return super.apply(userText, protectedTexts);
        }
    }

    /** Counts calls, then behaves exactly like the real counter. */
    private static final class SpyCounter implements com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounter {
        int calls;

        @Override
        public TokenCounterIdentity identity() {
            return DCOUNTER.identity();
        }

        @Override
        public int countTokens(String text) {
            calls++;
            return DCOUNTER.countTokens(text);
        }
    }

    private static ControlPlaneRequest dedupRequest(
            String user, InstructionContext system, InstructionContext developer, boolean bypass, String tenant) {
        return new ControlPlaneRequest(
            "1.0.0", "req-pa-d", "corr-pa-d", tenant, "org-pa",
            "app-pa", null, null, null, "task-pa", null, 0,
            RequestType.GENERIC_LLM,
            user, system, developer, null,
            new QualityRequirements(0.9, QualityRequirements.QualityTier.STANDARD, false, true),
            new LatencyRequirements(2000, 500, true),
            null,
            new SecurityClassification(SecurityClassification.Level.INTERNAL, false, null, null),
            null, null,
            bypass,
            Map.of(), Instant.parse("2026-10-07T00:00:00Z"), null);
    }

    private static AssembledPrompt assembleWith(
            DuplicateBlockEliminator eliminator, com.eaioc.controlplane.pipeline.t1_context.sanitizer.TokenCounter counter,
            DuplicateBlockDecisionSink sink, ControlPlaneRequest request) {
        SanitizerOutput sanitized = new com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer().sanitize(request);
        return new PromptAssembler(eliminator, counter, sink).assemble(request, sanitized, BudgetEnforcementResult.ok());
    }

    private static int occurrences(String haystack, String needle) {
        int n = 0;
        for (int i = haystack.indexOf(needle); i >= 0; i = haystack.indexOf(needle, i + needle.length())) {
            n++;
        }
        return n;
    }

    private List<String> logLines() {
        return logs.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

    // ---- T06-T10: bypass_optimization is honoured by the stage (S3-A7) ----

    @Test
    void bypassTrue_suppressesTheStage_promptEqualsStageAbsent() {
        String user = DA + "\n\n" + DB + "\n\n" + DA;
        SpyEliminator eliminator = new SpyEliminator();
        SpyCounter counter = new SpyCounter();
        List<DuplicateBlockDecision> published = new java.util.ArrayList<>();
        ControlPlaneRequest bypass = dedupRequest(user, null, null, true, "tenant-pa");

        AssembledPrompt withStageBypassed = assembleWith(eliminator, counter, published::add, bypass);
        AssembledPrompt stageAbsent = assembleWith(null, null, null, bypass);

        assertEquals(stageAbsent, withStageBypassed, "byte-equal to the stage-absent prompt");
        assertEquals(0, eliminator.calls, "the eliminator is never invoked");
        assertEquals(0, counter.calls, "the counter is never invoked");
        assertTrue(published.isEmpty(), "no decision is published");
        assertEquals(2, occurrences(withStageBypassed.volatileSuffix(), DA));
    }

    @Test
    void bypassFalse_stageRuns() {
        String user = DA + "\n\n" + DB + "\n\n" + DA;
        List<DuplicateBlockDecision> published = new java.util.ArrayList<>();
        AssembledPrompt out = assembleWith(
            new DuplicateBlockEliminator(), DCOUNTER, published::add, dedupRequest(user, null, null, false, "tenant-pa"));

        assertEquals(1, published.size());
        assertEquals(DuplicateBlockDecision.Status.APPLIED, published.get(0).status());
        assertEquals(1, occurrences(out.volatileSuffix(), DA));
    }

    @Test
    void bypassTrue_stageOff_noChange() {
        String user = DA + "\n\n" + DA;
        ControlPlaneRequest request = dedupRequest(user, null, null, true, "tenant-pa");
        AssembledPrompt out = assembleWith(null, null, null, request);
        assertEquals(user, out.volatileSuffix());
        // nothing was suppressed, so no honoured-bypass field is claimed
        assertFalse(logLines().stream().filter(l -> l.contains("PROMPT_ASSEMBLED")).findFirst().orElseThrow()
            .contains("bypassed"));
    }

    @Test
    void bypassTrue_neverReachesTheFailingEliminator() {
        DuplicateBlockEliminator failing = new DuplicateBlockEliminator() {
            @Override
            public Result apply(String userText, List<String> protectedTexts) {
                throw new IllegalStateException("must never be reached");
            }
        };
        List<DuplicateBlockDecision> published = new java.util.ArrayList<>();
        assembleWith(failing, DCOUNTER, published::add, dedupRequest(DA + "\n\n" + DA, null, null, true, "tenant-pa"));

        assertTrue(published.isEmpty(), "no FAILED_OPEN decision exists");
        assertTrue(logs.list.stream().noneMatch(e -> e.getLevel() == Level.WARN), "no WARN is logged");
        assertTrue(logLines().stream().noneMatch(l -> l.contains("PROMPT_OPTIMIZATION_FALLBACK")));
    }

    @Test
    void bypassTrue_logsContentFreeBypassedField() {
        assembleWith(new DuplicateBlockEliminator(), DCOUNTER, null,
            dedupRequest(DA + "\n\n" + DB, null, null, true, "tenant-pa"));
        String line = logLines().stream().filter(l -> l.contains("PROMPT_ASSEMBLED")).findFirst().orElseThrow();
        assertTrue(line.contains("bypassed=true"), line);
        assertFalse(line.contains("Alpha"), "no request text in the line");
        assertFalse(line.contains("dedup_status"), "no stage decision exists when bypassed");

        logs.list.clear();
        assembleWith(new DuplicateBlockEliminator(), DCOUNTER, null,
            dedupRequest(DA + "\n\n" + DB, null, null, false, "tenant-pa"));
        assertFalse(logLines().stream().filter(l -> l.contains("PROMPT_ASSEMBLED")).findFirst().orElseThrow()
            .contains("bypassed"), "the field appears only when the flag was honoured");
    }

    @Test
    void bypassFlagIsTheFirstStatementOfAssemble_beforeAnyValidationOrStageWork() throws java.io.IOException {
        // S3-A7 / S3-B-17: structural proof (a record cannot be spied on); the first statement of assemble() reads the flag
        String source = java.nio.file.Files.readString(java.nio.file.Paths.get(
            "src", "main", "java", "com", "eaioc", "controlplane", "prompt_assembler", "PromptAssembler.java"));
        int signature = source.indexOf("public AssembledPrompt assemble(");
        String body = source.substring(source.indexOf('{', signature) + 1);
        // drop the leading comment lines of the body, then the first statement must be the flag read
        String firstStatement = java.util.Arrays.stream(body.split("\r?\n"))
            .map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("//")).findFirst().orElseThrow();
        assertEquals("final boolean bypassed = request != null && request.bypassOptimization();", firstStatement);
        assertTrue(body.indexOf("bypassed =") < body.indexOf("Objects.requireNonNull(request"),
            "the flag is read before any null validation");
    }

    @Test
    void nullInputs_stillFailClosed_withNullPointerException_andNeverReachTheStage() {
        SpyEliminator eliminator = new SpyEliminator();
        PromptAssembler withStage = new PromptAssembler(eliminator, DCOUNTER, null);
        ControlPlaneRequest request = dedupRequest(DA + "\n\n" + DA, null, null, false, "tenant-pa");
        SanitizerOutput sanitized = new com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer().sanitize(request);

        assertThrows(NullPointerException.class,
            () -> withStage.assemble(null, sanitized, BudgetEnforcementResult.ok()), "null request");
        assertThrows(NullPointerException.class,
            () -> withStage.assemble(request, null, BudgetEnforcementResult.ok()), "null sanitized");
        assertThrows(NullPointerException.class, () -> withStage.assemble(request, sanitized, null), "null budget result");
        assertEquals(0, eliminator.calls, "no stage work happened for any invalid call");
    }

    // ---- T19-T22: seed none (S3-A5): protected text is never an input to removal ----

    private void assertSeedNone(InstructionContext.Stability stability) {
        InstructionContext protectedInstruction =
            new InstructionContext(DP, InstructionContext.Type.SYSTEM, stability, 20, null);
        String user = DA + "\n\n" + DP + "\n\n" + DB;
        List<DuplicateBlockDecision> published = new java.util.ArrayList<>();
        AssembledPrompt out = assembleWith(new DuplicateBlockEliminator(), DCOUNTER, published::add,
            dedupRequest(user, protectedInstruction, null, false, "tenant-pa"));

        assertEquals(DuplicateBlockDecision.Status.NO_DUPLICATES, published.get(0).status(),
            "the user block equal to protected text is retained");
        switch (stability) {
            case STABLE -> {
                assertEquals(DP, out.cacheablePrefix());
                assertEquals(user, out.volatileSuffix());
            }
            case SEMI_STABLE -> {
                assertEquals(DP, out.semiStableRegion());
                assertEquals(user, out.volatileSuffix());
            }
            case VOLATILE -> assertEquals(user + "\n\n" + DP, out.volatileSuffix(),
                "order not altered: the user text leads, the volatile instruction follows");
        }
    }

    @Test
    void seedNone_userBlockEqualToStableProtected_isRetained() {
        assertSeedNone(InstructionContext.Stability.STABLE);
    }

    @Test
    void seedNone_userBlockEqualToSemiStableProtected_isRetained() {
        assertSeedNone(InstructionContext.Stability.SEMI_STABLE);
    }

    @Test
    void seedNone_userBlockEqualToVolatileProtected_isRetained() {
        assertSeedNone(InstructionContext.Stability.VOLATILE);
    }

    @Test
    void seedNone_questionQuotingProtectedText_keepsItsObject() {
        InstructionContext protectedInstruction =
            new InstructionContext(DP, InstructionContext.Type.SYSTEM, InstructionContext.Stability.STABLE, 20, null);
        String user = "Explain the following rule to a new colleague in plain words, step by step.\n\n" + DP;
        AssembledPrompt out = assembleWith(new DuplicateBlockEliminator(), DCOUNTER, null,
            dedupRequest(user, protectedInstruction, null, false, "tenant-pa"));

        assertEquals(1, occurrences(out.volatileSuffix(), DP), "the quoted object of the question is retained");
        assertEquals(DP, out.cacheablePrefix());
    }

    // ---- T25: missing metadata fails assembly closed ----

    @Test
    void nullStability_failsAssemblyClosed_noRecordPublished() {
        InstructionContext broken = new InstructionContext(DP, InstructionContext.Type.SYSTEM, null, 20, null);
        List<DuplicateBlockDecision> published = new java.util.ArrayList<>();
        assertThrows(NullPointerException.class, () -> assembleWith(new DuplicateBlockEliminator(), DCOUNTER,
            published::add, dedupRequest(DA + "\n\n" + DA, broken, null, false, "tenant-pa")));
        assertTrue(published.isEmpty(), "no record is published when assembly fails closed");
    }

    // ---- T28: an Error is not fail-open ----

    @Test
    void errorIsNotFailOpen_propagates() {
        DuplicateBlockEliminator overflowing = new DuplicateBlockEliminator() {
            @Override
            public Result apply(String userText, List<String> protectedTexts) {
                throw new StackOverflowError("test double");
            }
        };
        List<DuplicateBlockDecision> published = new java.util.ArrayList<>();
        assertThrows(StackOverflowError.class, () -> assembleWith(overflowing, DCOUNTER, published::add,
            dedupRequest(DA + "\n\n" + DA, null, null, false, "tenant-pa")));
        assertTrue(published.isEmpty(), "no decision is published and nothing is converted to FAILED_OPEN");
        assertTrue(logs.list.stream().noneMatch(e -> e.getFormattedMessage().contains("PROMPT_OPTIMIZATION_FALLBACK")));
    }

    // ---- T34, T35, T36, T47: the record and the log are content-free and claim no saving ----

    @Test
    void assembledLine_hasNoSavedNamedField() {
        assembleWith(new DuplicateBlockEliminator(), DCOUNTER, null,
            dedupRequest(DA + "\n\n" + DB + "\n\n" + DA, null, null, false, "tenant-pa"));
        String line = logLines().stream().filter(l -> l.contains("PROMPT_ASSEMBLED")).findFirst().orElseThrow();
        assertTrue(line.contains("dedup_status=APPLIED"), line);
        assertFalse(line.toLowerCase().contains("saved"), "no realized-savings field before admission: " + line);
        assertFalse(line.contains("dedup_removed_blocks"), line);
        assertTrue(line.contains("dedup_tokens_before_local") && line.contains("dedup_tokens_after_local"), line);
    }

    @Test
    void defaultSinkArgument_carriesNoRequestText() {
        List<DuplicateBlockDecision> published = new java.util.ArrayList<>();
        assembleWith(new DuplicateBlockEliminator(), DCOUNTER, published::add,
            dedupRequest(DA + "\n\n" + DB + "\n\n" + DA, null, null, false, "tenant-pa"));
        DuplicateBlockDecision decision = published.get(0);

        List<String> components = java.util.Arrays.stream(DuplicateBlockDecision.class.getRecordComponents())
            .map(java.lang.reflect.RecordComponent::getName).toList();
        assertEquals(List.of("status", "reason", "removedBlocks", "tokensBefore", "tokensAfter", "counter",
            "tenantId", "requestId"), components, "the record has no text-bearing component");
        assertFalse(decision.toString().contains("Alpha"));
        assertFalse(decision.toString().contains("Beta"));
    }

    @Test
    void sinkFailure_doesNotAffectTheRequest() {
        String user = DA + "\n\n" + DB + "\n\n" + DA;
        ControlPlaneRequest request = dedupRequest(user, null, null, false, "tenant-pa");
        AssembledPrompt withFailingSink = assembleWith(new DuplicateBlockEliminator(), DCOUNTER, d -> {
            throw new IllegalStateException("sink-secret-message Alpha");
        }, request);
        AssembledPrompt withoutSink = assembleWith(new DuplicateBlockEliminator(), DCOUNTER, null, request);

        assertEquals(withoutSink, withFailingSink);
        List<ILoggingEvent> warns = logs.list.stream().filter(e -> e.getLevel() == Level.WARN).toList();
        assertEquals(1, warns.size());
        assertTrue(warns.get(0).getFormattedMessage().contains("IllegalStateException"));
        assertFalse(warns.get(0).getFormattedMessage().contains("sink-secret-message"), "class name only");
        assertFalse(warns.get(0).getFormattedMessage().contains("Alpha"));
    }

    @Test
    void noBlockTextInLogsOrExceptions() {
        // applied, rejected, bypassed and failed-open paths all log; none may carry block text
        assembleWith(new DuplicateBlockEliminator(), DCOUNTER, null,
            dedupRequest(DA + "\n\n" + DA, null, null, false, "tenant-pa"));
        assembleWith(new DuplicateBlockEliminator(), DCOUNTER, null,
            dedupRequest(DA + "\n\n" + DA, null, null, true, "tenant-pa"));
        DuplicateBlockEliminator failing = new DuplicateBlockEliminator() {
            @Override
            public Result apply(String userText, List<String> protectedTexts) {
                throw new IllegalStateException("leaks? " + userText);
            }
        };
        assembleWith(failing, DCOUNTER, null, dedupRequest(DA + "\n\n" + DA, null, null, false, "tenant-pa"));

        assertTrue(logs.list.size() >= 4);
        for (ILoggingEvent event : logs.list) {
            assertFalse(event.getFormattedMessage().contains("Alpha"), event.getFormattedMessage());
            assertNull(event.getThrowableProxy(), "no exception (and so no message) is attached");
        }
    }

    // ---- T45: the tenant label has no effect on the stage output ----

    @Test
    void tenantLabel_doesNotChangeStageOutput() {
        String user = DA + "\n\n" + DB + "\n\n" + DA;
        PromptAssembler shared = new PromptAssembler(new DuplicateBlockEliminator(), DCOUNTER, null);
        ControlPlaneRequest one = dedupRequest(user, null, null, false, "tenant-one");
        ControlPlaneRequest two = dedupRequest(user, null, null, false, "tenant-two");
        com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer sanitizer =
            new com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer();

        AssembledPrompt a = shared.assemble(one, sanitizer.sanitize(one), BudgetEnforcementResult.ok());
        AssembledPrompt b = shared.assemble(two, sanitizer.sanitize(two), BudgetEnforcementResult.ok());

        assertEquals(a, b, "a caller-asserted label never changes the output");
    }

    @Test
    void eachRecordCarriesItsOwnTenantAndRequestLabels() {
        List<DuplicateBlockDecision> published = new java.util.ArrayList<>();
        PromptAssembler shared = new PromptAssembler(new DuplicateBlockEliminator(), DCOUNTER, published::add);
        com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer sanitizer =
            new com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer();
        for (String tenant : List.of("tenant-one", "tenant-two")) {
            ControlPlaneRequest r = dedupRequest(DA + "\n\n" + DA, null, null, false, tenant);
            shared.assemble(r, sanitizer.sanitize(r), BudgetEnforcementResult.ok());
        }
        assertEquals(List.of("tenant-one", "tenant-two"), published.stream().map(DuplicateBlockDecision::tenantId).toList());
    }

    // ---- T46 (static review item, made a structural test): decide() never reads the identity labels ----

    @Test
    void theStageNeverReadsTheIdentityLabelsForControlFlow() throws java.io.IOException {
        String source = java.nio.file.Files.readString(java.nio.file.Paths.get(
            "src", "main", "java", "com", "eaioc", "controlplane", "prompt_assembler", "PromptAssembler.java"));
        String decide = source.substring(source.indexOf("private Attempt decide("), source.indexOf("private static Attempt keep("));
        // the labels are only copied into the content-free record or the log; never branched on
        assertFalse(decide.matches("(?s).*\\b(if|switch|while)\\s*\\([^)]*(tenantId|organizationId)[^)]*\\).*"));
        assertFalse(decide.contains("organizationId"));
    }

    private static InstructionContext instruction(
            String content, InstructionContext.Type type, InstructionContext.Stability stability, int tokenEstimate) {
        return new InstructionContext(content, type, stability, tokenEstimate, null);
    }

    private static SanitizerOutput sanitized(String text, int tokenCountPost) {
        return new SanitizerOutput(text, tokenCountPost, tokenCountPost, TokenCounterIdentity.JTOKKIT_CL100K_BASE_1_1_0);
    }

    /** TEST FIXTURE: a schema-valid request carrying the given system/developer instruction contexts. */
    private static ControlPlaneRequest request(InstructionContext systemContext, InstructionContext developerContext) {
        return new ControlPlaneRequest(
            "1.0.0", "req-pa-1", "corr-pa-1", "tenant-pa", "org-pa",
            "app-pa", null, null, null, "task-pa", null, 0,
            RequestType.GENERIC_LLM,
            "ignored user input field", systemContext, developerContext, null,
            new QualityRequirements(0.9, QualityRequirements.QualityTier.STANDARD, false, true),
            new LatencyRequirements(2000, 500, true),
            null,
            new SecurityClassification(SecurityClassification.Level.INTERNAL, false, null, null),
            null, null,
            false,
            Map.of(), Instant.parse("2026-10-07T00:00:00Z"), null);
    }
}
