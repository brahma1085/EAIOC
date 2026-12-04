package com.eaioc.controlplane.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.policy.context_policy.OptimizationPolicy;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Configuration loading: required, optional, unknown, duplicate and blank keys, strict parsing, and every
 * unsupported requirement. The static builders are the shared fixtures of the command-line tests.
 */
class CliConfigurationTest {

    @TempDir
    Path dir;

    static Map<String, String> runValues() {
        Map<String, String> v = new LinkedHashMap<>();
        v.put("schemaVersion", "1.0.0");
        v.put("applicationId", "app-cli");
        v.put("providerId", "anthropic");
        v.put("modelId", "model-under-test");
        v.put("timeoutMs", "30000");
        v.put("maxOutputTokens", "200");
        v.put("assemblyOverheadTokens", "0");
        v.put("level", "PUBLIC");
        v.put("containsPii", "false");
        v.put("minQualityScore", "0.8");
        v.put("qualityTier", "STANDARD");
        v.put("allowDegraded", "false");
        v.put("validationRequired", "false");
        v.put("interactive", "true");
        v.put("taskId", "task-cli");
        v.put("tenantId", "tenant-cli");
        v.put("organizationId", "org-cli");
        return v;
    }

    static Map<String, String> policyValues() {
        Map<String, String> v = new LinkedHashMap<>();
        v.put("policyId", "policy-cli");
        v.put("policyVersion", "1.0.0");
        v.put("schemaVersion", "1.0.0");
        v.put("tenantId", "tenant-cli");
        v.put("organizationId", "org-cli");
        v.put("effectiveFrom", "2026-01-01T00:00:00Z");
        v.put("enabledStages", "[]");
        v.put("disabledStages", "[]");
        v.put("optimizationDepth", "STANDARD");
        v.put("requireNetSavings", "false");
        v.put("modelAllowlist", "[]");
        v.put("modelDenylist", "[]");
        v.put("defaultModelId", "model-under-test");
        v.put("cascadeEnabled", "false");
        v.put("minQualityScore", "0.8");
        v.put("minTaskSuccessRate", "0.8");
        v.put("maxRegressionDelta", "0.1");
        v.put("exactCacheEnabled", "false");
        v.put("semanticCacheEnabled", "false");
        v.put("semanticSimilarityThreshold", "0.9");
        v.put("cachePiiProhibited", "true");
        v.put("piiHandling", "BLOCK");
        v.put("complianceFrameworks", "[]");
        v.put("rolloutPct", "1.0");
        v.put("shadowMode", "false");
        v.put("createdBy", "operator");
        v.put("changeReason", "local test");
        return v;
    }

    static Map<String, String> pricingValues() {
        Map<String, String> v = new LinkedHashMap<>();
        v.put("providerId", "anthropic");
        v.put("modelId", "model-under-test");
        v.put("pricingVersion", "test-v1");
        v.put("currency", "USD");
        v.put("inputPricePer1k", "0.001");
        v.put("outputPricePer1k", "0.002");
        v.put("supportsReasoningControls", "false");
        v.put("provenance", "TEST ONLY");
        return v;
    }

    static Path file(Path dir, String name, Map<String, String> values) throws IOException {
        List<String> lines = new ArrayList<>();
        values.forEach((k, v) -> lines.add(k + "=" + v));
        return Files.write(dir.resolve(name), lines, StandardCharsets.UTF_8);
    }

    static Map<String, String> with(Map<String, String> values, String key, String value) {
        Map<String, String> copy = new LinkedHashMap<>(values);
        if (value == null) {
            copy.remove(key);
        } else {
            copy.put(key, value);
        }
        return copy;
    }

    private CliConfiguration.Settings load(Map<String, String> run, Map<String, String> policy) throws IOException {
        return CliConfiguration.load(file(dir, "run.properties", run), file(dir, "policy.properties", policy), null);
    }

    private void assertRefused(Map<String, String> run, Map<String, String> policy, String messagePart) {
        assertThatThrownBy(() -> load(run, policy))
            .isInstanceOf(CliConfiguration.Refusal.class)
            .hasMessageContaining(messagePart);
    }

    @Test
    void aValidPairLoads_withAbsentOptionalsLeftAbsent() throws IOException {
        CliConfiguration.Settings s = load(runValues(), policyValues());
        assertThat(s.providerId()).isEqualTo("anthropic");
        assertThat(s.budget().maxOutputTokens()).isEqualTo(200);
        assertThat(s.budget().maxInputTokens()).isNull();
        assertThat(s.budget().maxCostUsd()).isNull();
        assertThat(s.budget().maxReasoningTokens()).isNull();
        assertThat(s.classification().piiCategories()).isNull();
        assertThat(s.classification().dataResidency()).isNull();
        assertThat(s.latency().maxE2eLatencyMs()).isNull();
        assertThat(s.latency().maxTtftMs()).isNull();
        assertThat(s.overhead().tokens()).isZero();
        assertThat(s.pricing()).isNull();
        OptimizationPolicy p = s.policy();
        assertThat(p.effectiveUntil()).isNull();
        assertThat(p.maxCostPerRequest()).isNull();
        assertThat(p.maxMonthlyCost()).isNull();
        assertThat(p.dataResidency()).isNull();
        assertThat(p.approvedBy()).isNull();
        assertThat(p.modelAllowlist()).isEmpty();
        assertThat(p.rolloutPct()).isEqualTo(1.0);
    }

    @Test
    void everyRequiredKeyIsRequired_inBothFilesAndInPricing() throws IOException {
        for (String key : runValues().keySet()) {
            assertRefused(with(runValues(), key, null), policyValues(), "missing required key " + key);
        }
        for (String key : policyValues().keySet()) {
            assertRefused(runValues(), with(policyValues(), key, null), "missing required key " + key);
        }
        Path run = file(dir, "run.properties", runValues());
        Path policy = file(dir, "policy.properties", policyValues());
        for (String key : pricingValues().keySet()) {
            Path pricing = file(dir, "pricing.properties", with(pricingValues(), key, null));
            assertThatThrownBy(() -> CliConfiguration.load(run, policy, pricing))
                .hasMessageContaining("missing required key " + key);
        }
    }

    @Test
    void blankUnknownAndDuplicateKeys_areRefused() throws IOException {
        for (String key : List.of("tenantId", "organizationId", "providerId", "modelId", "taskId")) {
            assertRefused(with(runValues(), key, "   "), policyValues(), "blank value for key " + key);
            assertRefused(with(runValues(), key, ""), policyValues(), "blank value for key " + key);
        }
        assertRefused(with(runValues(), "maxInputTokens", "10"), policyValues(), "run file: unknown key");
        assertRefused(with(runValues(), "maxCostUsd", "1"), policyValues(), "run file: unknown key");
        assertRefused(runValues(), with(policyValues(), "perIntentOverrides", "x"), "policy file: unknown key");

        Path run = file(dir, "run.properties", runValues());
        Files.writeString(run, "level=PUBLIC\n", java.nio.file.StandardOpenOption.APPEND);
        Path policy = file(dir, "policy.properties", policyValues());
        assertThatThrownBy(() -> CliConfiguration.load(run, policy, null)).hasMessageContaining("duplicate key");
    }

    @Test
    void parsingIsStrict_andValuesAreNeverEchoed() throws IOException {
        Map<String, List<String>> bad = Map.of(
            "timeoutMs", List.of("0", "-1", "1.5", "abc", "99999999999"),
            "maxOutputTokens", List.of("ten", "1e3"),
            "assemblyOverheadTokens", List.of("-1", "x"),
            "containsPii", List.of("FALSE", "no"),
            "level", List.of("public", "SECRETVALUE"),
            "minQualityScore", List.of("NaN", "Infinity", "1e999", "high"),
            "qualityTier", List.of("standard"),
            "interactive", List.of("1"));
        for (Map.Entry<String, List<String>> e : bad.entrySet()) {
            for (String value : e.getValue()) {
                assertThatThrownBy(() -> load(with(runValues(), e.getKey(), value), policyValues()))
                    .isInstanceOf(CliConfiguration.Refusal.class)
                    .hasMessage("run file: invalid value for key " + e.getKey());
            }
        }
        assertRefused(runValues(), with(policyValues(), "effectiveFrom", "yesterday"), "invalid value for key effectiveFrom");
        assertRefused(runValues(), with(policyValues(), "modelAllowlist", "a,,b"), "invalid value for key modelAllowlist");
        assertRefused(runValues(), with(policyValues(), "rolloutPct", "NaN"), "invalid value for key rolloutPct");
    }

    @Test
    void controlCharactersInAValue_areRefused() {
        for (String bad : List.of("a\\nb", "a\\tb", "a\\u2028b")) {
            assertRefused(with(runValues(), "tenantId", bad), policyValues(), "invalid value for key tenantId");
        }
    }

    @Test
    void everyUnsupportedRequirement_isRefused() {
        for (String level : List.of("INTERNAL", "CONFIDENTIAL", "RESTRICTED")) {
            assertRefused(with(runValues(), "level", level), policyValues(), "level other than PUBLIC");
        }
        assertRefused(with(runValues(), "containsPii", "true"), policyValues(), "containsPii");
        assertRefused(with(runValues(), "piiCategories", "email"), policyValues(), "piiCategories");
        assertRefused(with(runValues(), "dataResidency", "eu"), policyValues(), "dataResidency");
        assertRefused(with(runValues(), "dataResidency", "[]"), policyValues(), "dataResidency");
        assertRefused(with(runValues(), "validationRequired", "true"), policyValues(), "validationRequired");

        assertRefused(runValues(), with(policyValues(), "dataResidency", "eu"), "dataResidency");
        assertRefused(runValues(), with(policyValues(), "dataResidency", "[]"), "dataResidency");
        for (String list : List.of("modelAllowlist", "modelDenylist", "enabledStages", "disabledStages",
                "complianceFrameworks")) {
            assertRefused(runValues(), with(policyValues(), list, "x"), "non-empty " + list);
        }
        assertRefused(runValues(), with(policyValues(), "piiHandling", "SCRUB"), "piiHandling");
        assertRefused(runValues(), with(policyValues(), "piiHandling", "PASSTHROUGH_WITH_AUDIT"), "piiHandling");
        assertRefused(runValues(), with(policyValues(), "shadowMode", "true"), "shadowMode");
        for (String pct : List.of("0", "0.5", "0.999", "1.1", "100")) {
            assertRefused(runValues(), with(policyValues(), "rolloutPct", pct), "rolloutPct");
        }
        assertRefused(runValues(), with(policyValues(), "maxMonthlyCost", "100"), "maxMonthlyCost");
        assertRefused(runValues(), with(policyValues(), "organizationId", "org-other"), "organizationId differs");
    }

    @Test
    void rolloutPctNumericallyEqualToOne_isAccepted_howeverSpelled() throws IOException {
        for (String one : List.of("1", "1.0", "1.000", "1.0000000000000000000000", "+1", "1e0", "10e-1")) {
            assertThat(load(runValues(), with(policyValues(), "rolloutPct", one)).policy().rolloutPct())
                .as(one).isEqualTo(1.0);
        }
    }

    @Test
    void rolloutPctThatOnlyRoundsToOne_isRefused_aboveAndBelow() {
        for (String above : List.of("1.0000000000000000001", "1.00000000000000001", "1.0000000000000001",
                "1000000000000000001e-18")) {
            assertRefused(runValues(), with(policyValues(), "rolloutPct", above), "rolloutPct other than 1.0");
        }
        for (String below : List.of("0.9999999999999999999", "0.99999999999999999", "-1")) {
            assertRefused(runValues(), with(policyValues(), "rolloutPct", below), "rolloutPct other than 1.0");
        }
    }

    @Test
    void anUnparseableOrNonFiniteRolloutPct_isAnInvalidValue() {
        for (String invalid : List.of("one", "NaN", "Infinity", "-Infinity", "1,0", "100%", "0x1p0", "1.0f", "1e400")) {
            assertThatThrownBy(() -> load(runValues(), with(policyValues(), "rolloutPct", invalid)))
                .as(invalid)
                .isInstanceOf(CliConfiguration.Refusal.class)
                .hasMessage("policy file: invalid value for key rolloutPct");
        }
    }

    @Test
    void anExplicitEmptyPiiCategoryList_andAnyFullCoverageSpelling_areAccepted() throws IOException {
        assertThat(load(with(runValues(), "piiCategories", "[]"), policyValues()).classification().piiCategories())
            .isEmpty();
        assertThat(load(runValues(), with(policyValues(), "rolloutPct", "1")).policy().rolloutPct()).isEqualTo(1.0);
    }

    @Test
    void whatTheExistingGateJudges_isLeftForTheGate() throws IOException {
        assertThat(load(with(runValues(), "maxOutputTokens", "0"), policyValues()).budget().maxOutputTokens()).isZero();
        assertThat(load(runValues(), with(policyValues(), "tenantId", "tenant-other")).policy().tenantId())
            .isEqualTo("tenant-other");
        assertThat(load(runValues(), with(policyValues(), "maxCostPerRequest", "1")).policy().maxCostPerRequest())
            .isEqualTo(1.0);
    }

    @Test
    void pricingIsOptional_andAnInvalidDefinitionIsRefused() throws IOException {
        Path run = file(dir, "run.properties", runValues());
        Path policy = file(dir, "policy.properties", policyValues());
        Path good = file(dir, "pricing.properties", pricingValues());
        assertThat(CliConfiguration.load(run, policy, good).pricing().currency()).isEqualTo("USD");
        for (Map<String, String> bad : List.of(
                with(pricingValues(), "currency", "usd"),
                with(pricingValues(), "inputPricePer1k", "-1"),
                with(pricingValues(), "outputPricePer1k", "free"),
                with(pricingValues(), "supportsReasoningControls", "true"),
                with(pricingValues(), "outputLimitTokens", "0"))) {
            Path pricing = file(dir, "pricing-bad.properties", bad);
            assertThatThrownBy(() -> CliConfiguration.load(run, policy, pricing))
                .hasMessage("pricing file: the pricing definition is invalid");
        }
    }

    @Test
    void filesMustBeReadableStrictUtf8_andABytOrderMarkIsTolerated() throws IOException {
        Path run = file(dir, "run.properties", runValues());
        Path policy = file(dir, "policy.properties", policyValues());
        assertThatThrownBy(() -> CliConfiguration.load(dir.resolve("absent"), policy, null))
            .hasMessage("run file cannot be read");
        Path latin1 = Files.write(dir.resolve("latin1"), new byte[] {'a', '=', (byte) 0xE9});
        assertThatThrownBy(() -> CliConfiguration.load(latin1, policy, null)).hasMessage("run file is not valid UTF-8");
        Path badEscape = Files.writeString(dir.resolve("escape"), "a=\\u12");
        assertThatThrownBy(() -> CliConfiguration.load(badEscape, policy, null)).hasMessage("run file cannot be parsed");
        Path bom = Files.writeString(dir.resolve("bom"), "\uFEFF" + Files.readString(run));
        assertThat(CliConfiguration.load(bom, policy, null).schemaVersion()).isEqualTo("1.0.0");
    }

    @Test
    void inputIsStrictUtf8_nonBlank_andUnaltered() {
        String text = "  héllo 世界\r\nline two\n";
        assertThat(CliConfiguration.decodeInput(text.getBytes(StandardCharsets.UTF_8))).isEqualTo(text);
        assertThatThrownBy(() -> CliConfiguration.decodeInput(new byte[0])).hasMessage("input is empty or blank");
        assertThatThrownBy(() -> CliConfiguration.decodeInput(" \n".getBytes(StandardCharsets.UTF_8)))
            .hasMessage("input is empty or blank");
        assertThatThrownBy(() -> CliConfiguration.decodeInput(new byte[] {(byte) 0xC3}))
            .hasMessage("input is not valid UTF-8");
    }

    @Test
    void theShippedExampleFiles_areAcceptedAsWritten() {
        Path examples = Path.of("examples", "cli");
        CliConfiguration.Settings s = CliConfiguration.load(examples.resolve("run.properties"),
            examples.resolve("policy.properties"), examples.resolve("pricing.properties"));
        assertThat(s.providerId()).isEqualTo("anthropic");
        assertThat(s.pricing()).isNotNull();
    }
}
