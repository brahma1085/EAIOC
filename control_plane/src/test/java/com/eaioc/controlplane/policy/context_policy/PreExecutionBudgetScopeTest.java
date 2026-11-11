package com.eaioc.controlplane.policy.context_policy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * REM-P0.4.B-01 scope tests: the unit's new classes carry no provider, ledger or vendor dependency,
 * create no {@code core/} type, hold no price in code, and expose no invocation handle. These are
 * structural checks of the unit's explicit exclusions (plan §18.14.9) run against the source and the
 * compiled classes. They do <em>not</em> prove that an approved P0 class is unmodified: that fact is
 * established by {@code git diff} against the approved commit, not by a unit test.
 *
 * <p>The scanned file set is derived from the two packages the unit owns: everything under
 * {@code providers/profiles} and everything under {@code policy/context_policy} except the four
 * pre-existing Capability 4 classes. A file added to either package later is therefore scanned too.
 * Tests assume Maven's working directory, the {@code control_plane} module.
 */
class PreExecutionBudgetScopeTest {

    private static final Path MAIN = Path.of("src", "main", "java", "com", "eaioc", "controlplane");

    /** The approved Capability 4 classes that predate this unit and are out of its scan. */
    private static final Set<String> PRE_EXISTING = Set.of(
        "PolicyBudgetEnforcer.java", "BudgetEnforcementResult.java", "PolicyViolation.java", "OptimizationPolicy.java");

    private static List<Path> newSources() throws IOException {
        List<Path> files = new ArrayList<>();
        Path profiles = MAIN.resolve("providers").resolve("profiles");
        Path policy = MAIN.resolve("policy").resolve("context_policy");
        assertTrue(Files.isDirectory(profiles), "run from the control_plane module: missing " + profiles.toAbsolutePath());
        assertTrue(Files.isDirectory(policy), "run from the control_plane module: missing " + policy.toAbsolutePath());
        try (Stream<Path> s = Files.list(profiles)) {
            s.filter(p -> p.toString().endsWith(".java")).forEach(files::add);
        }
        try (Stream<Path> s = Files.list(policy)) {
            s.filter(p -> p.toString().endsWith(".java"))
                .filter(p -> !PRE_EXISTING.contains(p.getFileName().toString()))
                .forEach(files::add);
        }
        return files;
    }

    private static String code(Path file) throws IOException {
        // strip comments so that explanatory prose does not trip the scans
        return Files.readString(file)
            .replaceAll("(?s)/\\*.*?\\*/", "")
            .replaceAll("(?m)//.*$", "");
    }

    @Test
    void theUnitOwnsTheExpectedNumberOfNewMainFiles() throws IOException {
        // 17 in providers/profiles and 9 in policy/context_policy; a change here should be deliberate
        assertEquals(26, newSources().size());
    }

    @Test
    void noNewClassImportsTheLedgerAccountingPipelineOrAnyProviderAdapter() throws IOException {
        for (Path p : newSources()) {
            for (String line : code(p).split("\n")) {
                if (line.startsWith("import ")) {
                    assertFalse(line.contains(".accounting."), p + ": " + line);
                    assertFalse(line.contains(".pipeline."), p + ": " + line);
                    assertFalse(line.contains(".benchmarking."), p + ": " + line);
                    assertFalse(line.contains(".evaluation."), p + ": " + line);
                    assertFalse(line.contains(".adapters."), p + ": " + line);
                    assertFalse(line.contains("LLMProvider"), p + ": " + line);
                }
            }
        }
    }

    @Test
    void theProfilesPackageImportsNothingFromThisProjectOnlyTheJdk() throws IOException {
        Path profiles = MAIN.resolve("providers").resolve("profiles");
        for (Path p : newSources()) {
            if (!p.startsWith(profiles)) {
                continue;
            }
            for (String line : code(p).split("\n")) {
                if (line.startsWith("import ")) {
                    assertFalse(line.startsWith("import com.eaioc."), p + " must be JDK-only: " + line);
                }
            }
        }
    }

    @Test
    void noVendorProviderModelOrTokenizerLibraryNameAppearsInTheNewMainCode() throws IOException {
        Pattern vendors = Pattern.compile(
            "\\b(?:anthropic|openai|claude|gpt|gemini|mistral|llama|cohere|bedrock|azure|vertex|langchain|jtokkit|tiktoken)\\b",
            Pattern.CASE_INSENSITIVE);
        for (Path p : newSources()) {
            Matcher m = vendors.matcher(code(p));
            assertFalse(m.find(), p + " mentions a vendor, model or tokenizer library: " + (m.hitEnd() ? "" : m.group()));
        }
    }

    @Test
    void noPriceOrCurrencyRateIsHardCodedInTheNewMainCode() throws IOException {
        // Only structural numeric literals are allowed: 0 and 1 (identities and bounds), 3 (the per-1,000
        // shift) and 24 (the supported decimal magnitude/precision bound). A price, rate or fraction would
        // show up as another integer, a decimal literal or an exponent literal.
        Pattern decimal = Pattern.compile("(?<![\\w.$])\\d+\\.\\d+(?![\\w.])");
        Pattern exponent = Pattern.compile("(?<![\\w.$])\\d+(?:\\.\\d+)?[eE][+-]?\\d+");
        Pattern integer = Pattern.compile("(?<![\\w.$])(\\d+)[lL]?(?![\\w.])");
        Set<String> allowedIntegers = Set.of("0", "1", "3", "24");
        for (Path p : newSources()) {
            String stripped = code(p).replaceAll("\"[^\"\\n]*\"", "\"\"");
            Matcher d = decimal.matcher(stripped);
            assertFalse(d.find(), p + " contains a decimal literal: " + (d.hitEnd() ? "" : d.group()));
            Matcher e = exponent.matcher(stripped);
            assertFalse(e.find(), p + " contains an exponent literal: " + (e.hitEnd() ? "" : e.group()));
            Matcher i = integer.matcher(stripped);
            while (i.find()) {
                assertTrue(allowedIntegers.contains(i.group(1)), p + " contains the numeric literal " + i.group(1));
            }
        }
    }

    @Test
    void noCoreTypeIsCreatedByThisUnit() throws IOException {
        for (Path p : newSources()) {
            String normalized = p.toString().replace('\\', '/');
            assertFalse(normalized.contains("/core/"), normalized);
        }
    }

    @Test
    void theDecisionEstimateAndReconciliationExposeNoInvocationHandleOrContinuation() {
        Set<Class<?>> handleTypes = Set.of(Runnable.class, Callable.class, Supplier.class, Function.class, Future.class);
        for (Class<?> type : List.of(PreExecutionBudgetDecision.class, CostEstimate.class, CostReconciliation.class)) {
            for (Method m : type.getMethods()) {
                if (m.getDeclaringClass() == Object.class) {
                    continue;
                }
                for (Class<?> handle : handleTypes) {
                    assertFalse(handle.isAssignableFrom(m.getReturnType()), type.getSimpleName() + "." + m.getName());
                }
                for (Class<?> parameter : m.getParameterTypes()) {
                    for (Class<?> handle : handleTypes) {
                        assertFalse(handle.isAssignableFrom(parameter), type.getSimpleName() + "." + m.getName());
                    }
                }
            }
            for (var component : type.getRecordComponents()) {
                for (Class<?> handle : handleTypes) {
                    assertFalse(handle.isAssignableFrom(component.getType()), type.getSimpleName() + "." + component.getName());
                }
            }
        }
    }

    @Test
    void gateEstimatorAndReconcilerHoldNoProviderOrLedgerTypedMember() {
        for (Class<?> type : List.of(PreExecutionBudgetGate.class, PreExecutionCostEstimator.class, CostReconciler.class)) {
            for (var field : type.getDeclaredFields()) {
                String name = field.getType().getName().toLowerCase();
                assertFalse(name.contains("accounting"), type.getSimpleName() + "." + field.getName());
                assertFalse(name.contains("ledger"), type.getSimpleName() + "." + field.getName());
                assertFalse(name.contains("provider") && name.contains("adapter"), type.getSimpleName() + "." + field.getName());
            }
            for (var constructor : type.getDeclaredConstructors()) {
                for (Class<?> p : constructor.getParameterTypes()) {
                    assertFalse(p.getName().toLowerCase().contains("ledger"), type.getSimpleName());
                }
            }
        }
    }

    @Test
    void estimateAndActualCostAreDistinctTypesAndReconciliationTakesTheActualType() throws NoSuchMethodException {
        assertFalse(ActualCost.class.isAssignableFrom(CostEstimate.class));
        assertFalse(CostEstimate.class.isAssignableFrom(ActualCost.class));
        Method reconcile = CostReconciler.class.getMethod("reconcile",
            String.class, String.class, CostEstimate.class, ActualCost.class, java.math.BigDecimal.class);
        assertEquals(ActualCost.class, reconcile.getParameterTypes()[3]);
    }

    @Test
    void thePublicGateOperationIsEvaluateOnly() {
        long publicMethods = java.util.Arrays.stream(PreExecutionBudgetGate.class.getDeclaredMethods())
            .filter(m -> Modifier.isPublic(m.getModifiers())).count();
        assertEquals(1, publicMethods, "the gate's only public operation is evaluate(...)");
    }
}
