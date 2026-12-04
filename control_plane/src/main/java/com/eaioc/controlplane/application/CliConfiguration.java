package com.eaioc.controlplane.application;

import com.eaioc.controlplane.core.schemas.BudgetConstraints;
import com.eaioc.controlplane.core.schemas.LatencyRequirements;
import com.eaioc.controlplane.core.schemas.QualityRequirements;
import com.eaioc.controlplane.core.schemas.SecurityClassification;
import com.eaioc.controlplane.policy.context_policy.OptimizationPolicy;
import com.eaioc.controlplane.providers.profiles.ConfiguredPricingSource;
import com.eaioc.controlplane.providers.profiles.PricingDefinition;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Loads and checks the command-line configuration files ({@code REM-P0.6.C-05}). Key spellings are
 * unit-local (documented in {@code CLI.md}); this is an interim single-operator source, not a policy
 * authority.
 *
 * <p>No value is supplied by this class: a required key that is absent or blank is refused, an absent
 * optional key means no value. Unknown and duplicate keys are refused. Security-affecting requirements
 * that the application does not enforce are refused rather than ignored. A refusal names known keys
 * only; it never echoes a value or an unknown key.
 */
final class CliConfiguration {

    /** A configuration refusal; the message is composed here and holds no operator-supplied text. */
    static final class Refusal extends RuntimeException {
        private static final long serialVersionUID = 1L;

        Refusal(String message) {
            super(message, null, false, false);
        }
    }

    /** Everything one run needs from the files. {@code pricing} is null when no pricing file was given. */
    record Settings(
        String schemaVersion, String applicationId, String providerId, String modelId, int timeoutMs,
        AssemblyOverhead overhead, BudgetConstraints budget, SecurityClassification classification,
        QualityRequirements quality, LatencyRequirements latency, String taskId, String tenantId,
        String organizationId, OptimizationPolicy policy, PricingDefinition pricing) {
    }

    private static final Set<String> RUN_REQUIRED = Set.of(
        "schemaVersion", "applicationId", "providerId", "modelId", "timeoutMs", "maxOutputTokens",
        "assemblyOverheadTokens", "level", "containsPii", "minQualityScore", "qualityTier", "allowDegraded",
        "validationRequired", "interactive", "taskId", "tenantId", "organizationId");
    private static final Set<String> RUN_OPTIONAL = Set.of(
        "piiCategories", "dataResidency", "maxE2eLatencyMs", "maxTtftMs");

    private static final Set<String> POLICY_REQUIRED = Set.of(
        "policyId", "policyVersion", "schemaVersion", "tenantId", "organizationId", "effectiveFrom",
        "enabledStages", "disabledStages", "optimizationDepth", "requireNetSavings", "modelAllowlist",
        "modelDenylist", "defaultModelId", "cascadeEnabled", "minQualityScore", "minTaskSuccessRate",
        "maxRegressionDelta", "exactCacheEnabled", "semanticCacheEnabled", "semanticSimilarityThreshold",
        "cachePiiProhibited", "piiHandling", "complianceFrameworks", "rolloutPct", "shadowMode", "createdBy",
        "changeReason");
    private static final Set<String> POLICY_OPTIONAL = Set.of(
        "effectiveUntil", "maxInputTokens", "maxOutputTokens", "maxCostPerRequest", "maxMonthlyCost",
        "maxE2eLatencyMs", "maxOptimizationOverheadMs", "dataResidency", "approvedBy");

    private static final Set<String> PRICING_REQUIRED = Set.of(
        "providerId", "modelId", "pricingVersion", "currency", "inputPricePer1k", "outputPricePer1k",
        "supportsReasoningControls", "provenance");
    private static final Set<String> PRICING_OPTIONAL = Set.of(
        "cachedInputPricePer1k", "reasoningPricePer1k", "outputLimitTokens");

    private CliConfiguration() {
    }

    static Settings load(Path runFile, Path policyFile, Path pricingFile) {
        ParsedFile run = ParsedFile.read("run file", runFile, RUN_REQUIRED, RUN_OPTIONAL);
        ParsedFile policy = ParsedFile.read("policy file", policyFile, POLICY_REQUIRED, POLICY_OPTIONAL);
        ParsedFile pricing = pricingFile == null
            ? null : ParsedFile.read("pricing file", pricingFile, PRICING_REQUIRED, PRICING_OPTIONAL);

        // ---- run file -----------------------------------------------------------------------
        int timeoutMs = run.integer("timeoutMs");
        if (timeoutMs < 1) {
            throw run.invalid("timeoutMs");
        }
        long overheadTokens = run.longValue("assemblyOverheadTokens");
        if (overheadTokens < 0) {
            throw run.invalid("assemblyOverheadTokens");
        }
        // a non-positive output-token cap is left for the existing gate to judge
        BudgetConstraints budget = new BudgetConstraints(null, run.integer("maxOutputTokens"), null, null);
        SecurityClassification classification = new SecurityClassification(
            run.enumValue("level", SecurityClassification.Level.class),
            run.bool("containsPii"),
            run.has("piiCategories") ? run.list("piiCategories") : null,
            run.has("dataResidency") ? run.list("dataResidency") : null);
        QualityRequirements quality = new QualityRequirements(
            run.decimal("minQualityScore"),
            run.enumValue("qualityTier", QualityRequirements.QualityTier.class),
            run.bool("allowDegraded"),
            run.bool("validationRequired"));
        LatencyRequirements latency = new LatencyRequirements(
            run.optionalInteger("maxE2eLatencyMs"), run.optionalInteger("maxTtftMs"), run.bool("interactive"));

        // ---- policy file ------------------------------------------------------------------------
        OptimizationPolicy optimizationPolicy = new OptimizationPolicy(
            policy.text("policyId"), policy.text("policyVersion"), policy.text("schemaVersion"),
            policy.text("tenantId"), policy.text("organizationId"),
            policy.instant("effectiveFrom"),
            policy.has("effectiveUntil") ? policy.instant("effectiveUntil") : null,
            policy.list("enabledStages"), policy.list("disabledStages"),
            policy.enumValue("optimizationDepth", OptimizationPolicy.OptimizationDepth.class),
            policy.bool("requireNetSavings"),
            policy.list("modelAllowlist"), policy.list("modelDenylist"),
            policy.text("defaultModelId"), policy.bool("cascadeEnabled"),
            policy.optionalInteger("maxInputTokens"), policy.optionalInteger("maxOutputTokens"),
            policy.has("maxCostPerRequest") ? policy.decimal("maxCostPerRequest") : null,
            policy.has("maxMonthlyCost") ? policy.decimal("maxMonthlyCost") : null,
            policy.optionalInteger("maxE2eLatencyMs"), policy.optionalInteger("maxOptimizationOverheadMs"),
            policy.decimal("minQualityScore"), policy.decimal("minTaskSuccessRate"),
            policy.decimal("maxRegressionDelta"),
            policy.bool("exactCacheEnabled"), policy.bool("semanticCacheEnabled"),
            policy.decimal("semanticSimilarityThreshold"), policy.bool("cachePiiProhibited"),
            policy.enumValue("piiHandling", OptimizationPolicy.PiiHandling.class),
            policy.has("dataResidency") ? policy.list("dataResidency") : null,
            policy.list("complianceFrameworks"),
            policy.decimal("rolloutPct"), policy.bool("shadowMode"),
            policy.text("createdBy"),
            policy.has("approvedBy") ? policy.text("approvedBy") : null,
            policy.text("changeReason"));

        PricingDefinition pricingDefinition = pricing == null ? null : pricingDefinition(pricing);

        refuseUnsupported(classification, quality, optimizationPolicy, policy.exactDecimal("rolloutPct"));
        if (!run.text("organizationId").equals(optimizationPolicy.organizationId())) {
            throw new Refusal("organizationId differs between the run file and the policy file");
        }

        return new Settings(
            run.text("schemaVersion"), run.text("applicationId"), run.text("providerId"), run.text("modelId"),
            timeoutMs, new AssemblyOverhead(overheadTokens), budget, classification, quality, latency,
            run.text("taskId"), run.text("tenantId"), run.text("organizationId"),
            optimizationPolicy, pricingDefinition);
    }

    private static PricingDefinition pricingDefinition(ParsedFile f) {
        PricingDefinition definition = new PricingDefinition(
            f.text("providerId"), f.text("modelId"), f.text("pricingVersion"), f.text("currency"),
            f.text("inputPricePer1k"), f.text("outputPricePer1k"),
            f.has("cachedInputPricePer1k") ? f.text("cachedInputPricePer1k") : null,
            f.has("reasoningPricePer1k") ? f.text("reasoningPricePer1k") : null,
            f.bool("supportsReasoningControls"),
            f.has("outputLimitTokens") ? f.longValue("outputLimitTokens") : null,
            f.text("provenance"));
        // the existing source judges rates, currency and limits; its detail text may echo values, so it is dropped
        PricingResolution resolution = new ConfiguredPricingSource(List.of(definition))
            .resolve(definition.providerId(), definition.modelId());
        if (resolution.status() != PricingResolution.Status.FOUND) {
            throw new Refusal("pricing file: the pricing definition is invalid");
        }
        return definition;
    }

    /**
     * Requirements the application does not enforce are refused, never silently ignored. The existing
     * gate is unchanged and still judges tenant, effective window, structural validity, token limits and
     * the per-request cost cap.
     */
    private static void refuseUnsupported(
            SecurityClassification classification, QualityRequirements quality, OptimizationPolicy policy,
            BigDecimal rolloutPct) {
        refuseIf(classification.level() != SecurityClassification.Level.PUBLIC, "run file: level other than PUBLIC");
        refuseIf(!Boolean.FALSE.equals(classification.containsPii()), "run file: containsPii other than false");
        refuseIf(classification.piiCategories() != null && !classification.piiCategories().isEmpty(),
            "run file: non-empty piiCategories");
        refuseIf(classification.dataResidency() != null,
            "run file: dataResidency (residency is not enforced; omit the key)");
        refuseIf(quality.validationRequired(), "run file: validationRequired=true");
        refuseIf(policy.dataResidency() != null,
            "policy file: dataResidency (residency is not enforced; omit the key, an empty list included)");
        refuseIf(!policy.modelAllowlist().isEmpty(), "policy file: non-empty modelAllowlist");
        refuseIf(!policy.modelDenylist().isEmpty(), "policy file: non-empty modelDenylist");
        refuseIf(!policy.enabledStages().isEmpty(), "policy file: non-empty enabledStages");
        refuseIf(!policy.disabledStages().isEmpty(), "policy file: non-empty disabledStages");
        refuseIf(!policy.complianceFrameworks().isEmpty(), "policy file: non-empty complianceFrameworks");
        refuseIf(policy.piiHandling() != OptimizationPolicy.PiiHandling.BLOCK, "policy file: piiHandling other than BLOCK");
        refuseIf(policy.shadowMode(), "policy file: shadowMode=true");
        // compared as written: as a double, values next to one round to 1.0 and would be accepted
        refuseIf(rolloutPct.compareTo(BigDecimal.ONE) != 0,
            "policy file: rolloutPct other than 1.0 (staged rollout is not implemented)");
        refuseIf(policy.maxMonthlyCost() != null, "policy file: maxMonthlyCost");
    }

    private static void refuseIf(boolean unsupported, String what) {
        if (unsupported) {
            throw new Refusal("unsupported requirement - " + what);
        }
    }

    /** Line breaks and other control characters would forge lines in the logs. */
    static boolean hasControlCharacters(String value) {
        return value.chars().anyMatch(c -> Character.isISOControl(c) || c == 0x2028 || c == 0x2029);
    }

    /** Strict UTF-8 request text, unaltered (from the input file or standard input). */
    static String decodeInput(byte[] bytes) {
        String text = decode(bytes, "input");
        if (text.isBlank()) {
            throw new Refusal("input is empty or blank");
        }
        return text;
    }

    static byte[] readFile(String what, Path path) {
        try {
            return Files.readAllBytes(path);
        } catch (IOException | RuntimeException unreadable) {
            throw new Refusal(what + " cannot be read");
        }
    }

    private static String decode(byte[] bytes, String what) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes))
                .toString();
        } catch (CharacterCodingException notUtf8) {
            throw new Refusal(what + " is not valid UTF-8");
        }
    }

    /** One parsed file with strict typed access. */
    private record ParsedFile(String name, Map<Object, Object> values) {

        static ParsedFile read(String name, Path path, Set<String> required, Set<String> optional) {
            String text = decode(readFile(name, path), name);
            if (text.startsWith(String.valueOf((char) 0xFEFF))) {
                text = text.substring(1);   // a byte-order mark written by some editors
            }
            List<Object> duplicates = new ArrayList<>();
            Properties properties = new Properties() {
                private static final long serialVersionUID = 1L;

                @Override
                public synchronized Object put(Object key, Object value) {
                    Object previous = super.put(key, value);
                    if (previous != null) {
                        duplicates.add(key);
                    }
                    return previous;
                }
            };
            try {
                properties.load(new StringReader(text));
            } catch (IOException | IllegalArgumentException unparseable) {
                throw new Refusal(name + " cannot be parsed");
            }
            if (!duplicates.isEmpty()) {
                throw new Refusal(name + ": duplicate key");
            }
            for (Object key : properties.keySet()) {
                if (!required.contains(key) && !optional.contains(key)) {
                    throw new Refusal(name + ": unknown key");
                }
            }
            for (String key : required.stream().sorted().toList()) {
                if (!properties.containsKey(key)) {
                    throw new Refusal(name + ": missing required key " + key);
                }
            }
            ParsedFile file = new ParsedFile(name, Map.copyOf(properties));
            for (Object key : file.values.keySet()) {
                if (((String) file.values.get(key)).isBlank()) {
                    throw new Refusal(name + ": blank value for key " + key);
                }
                if (hasControlCharacters((String) file.values.get(key))) {
                    throw new Refusal(name + ": invalid value for key " + key);
                }
            }
            return file;
        }

        Refusal invalid(String key) {
            return new Refusal(name + ": invalid value for key " + key);
        }

        boolean has(String key) {
            return values.containsKey(key);
        }

        String text(String key) {
            return (String) values.get(key);
        }

        boolean bool(String key) {
            return switch (text(key)) {
                case "true" -> true;
                case "false" -> false;
                default -> throw invalid(key);
            };
        }

        int integer(String key) {
            try {
                return Integer.parseInt(text(key));
            } catch (NumberFormatException notANumber) {
                throw invalid(key);
            }
        }

        Integer optionalInteger(String key) {
            return has(key) ? integer(key) : null;
        }

        long longValue(String key) {
            try {
                return Long.parseLong(text(key));
            } catch (NumberFormatException notANumber) {
                throw invalid(key);
            }
        }

        /** A finite decimal number; NaN, infinities and overflowing magnitudes are refused. */
        double decimal(String key) {
            double value;
            try {
                value = new BigDecimal(text(key)).doubleValue();
            } catch (NumberFormatException notANumber) {
                throw invalid(key);
            }
            if (!Double.isFinite(value)) {
                throw invalid(key);
            }
            return value;
        }

        /** The number as written, without rounding. Only for a key that {@link #decimal} has accepted. */
        BigDecimal exactDecimal(String key) {
            return new BigDecimal(text(key));
        }

        Instant instant(String key) {
            try {
                return Instant.parse(text(key));
            } catch (DateTimeParseException notAnInstant) {
                throw invalid(key);
            }
        }

        <E extends Enum<E>> E enumValue(String key, Class<E> type) {
            try {
                return Enum.valueOf(type, text(key));
            } catch (IllegalArgumentException unknown) {
                throw invalid(key);
            }
        }

        /** {@code []} is the explicitly empty list; otherwise comma-separated, non-blank entries. */
        List<String> list(String key) {
            String raw = text(key).strip();
            if (raw.equals("[]")) {
                return List.of();
            }
            List<String> out = new ArrayList<>();
            for (String part : raw.split(",", -1)) {
                if (part.isBlank()) {
                    throw invalid(key);
                }
                out.add(part.strip());
            }
            return List.copyOf(out);
        }
    }
}
