package com.eaioc.controlplane.accounting.producer;

import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionResult.FinishReason;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.profiles.ModelPricing;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * <b>TEST FIXTURES ONLY — SYNTHETIC EVIDENCE, confined to {@code src/test}.</b> Every identifier, price
 * and number here is a neutral placeholder; none is a real provider, model, tenant or price.
 *
 * <p>{@link #fullyEvidenced} is the <em>only</em> way this unit ever produces a {@code verified = true}
 * entry: it supplies caller-asserted evidence for every member the producer cannot derive, through the
 * package-private {@code ExecutionEvidence#withExplicit} channel that no production caller can reach
 * ({@code REM-P0.1.B-04} acceptance: "a verified = true entry is produced only by a test fixture ... that
 * fixture is labelled and confined to src/test"). No main code contains synthetic evidence.
 */
final class ProducerFixtures {

    static final Instant TS = Instant.parse("2026-11-18T12:00:00Z");

    private ProducerFixtures() {
    }

    static ExecutionRequest request(String tenant, String requestId) {
        return new ExecutionRequest(requestId, tenant, "model-x", "provider-x", "synthetic prompt", 256, 5_000,
            "cost-track-1", Map.of());
    }

    /** Usage with cached-input and reasoning reported as zero: the unambiguous case. */
    static ExecutionUsage usageZeroCachedZeroReasoning() {
        return new ExecutionUsage(1_000L, 200L, 0L, 0L);
    }

    static ExecutionResult result(String requestId, ExecutionUsage usage, Long ttft, Long cacheRead, Long cacheWrite) {
        return new ExecutionResult(requestId, "provider-x", "model-x", "synthetic content", FinishReason.STOP,
            usage, 321L, ttft, cacheRead, cacheWrite);
    }

    /** A result whose every billing-relevant member is reported as zero (so cost is computable). */
    static ExecutionResult fullyReportedResult(String requestId) {
        return result(requestId, usageZeroCachedZeroReasoning(), 120L, 0L, 0L);
    }

    static ModelPricing pricingFor(String provider, String model, BigDecimal in, BigDecimal out,
            BigDecimal reasoningRate, boolean supportsReasoning) {
        return new ModelPricing(provider, model, "v1", "EUR", in, out, reasoningRate, supportsReasoning, null,
            "synthetic-test-config");
    }

    static PricingResolution foundPricing() {
        return PricingResolution.found(pricingFor("provider-x", "model-x",
            new BigDecimal("0.50"), new BigDecimal("1.50"), null, false));
    }

    static ExecutionEvidence evidence(
            ExecutionRequest request, ExecutionResult result, PricingResolution pricing, LocalMeasurements local) {
        return ExecutionEvidence.of(request, "org-1", "task-1", null, null, TS, result, pricing, local);
    }

    /** The most favourable <em>real</em> inputs: found pricing, full usage reported as zero, ttft, local counts. */
    static ExecutionEvidence maximallyFavourableReal(String tenant, String requestId) {
        return evidence(request(tenant, requestId), fullyReportedResult(requestId), foundPricing(),
            new LocalMeasurements(900L, 880L, 210L, 200L, 450L));
    }

    /**
     * Caller-asserted evidence for <b>every</b> member the producer cannot derive from the real inputs,
     * so every non-nullable member is evidenced and the entry is {@code verified = true}. The two HD-4
     * nullable members are left {@code null} where unavailable. {@code leaveOut} is the path of one member
     * to deliberately leave unevidenced (or {@code null} for none).
     */
    static ExecutionEvidence fullyEvidenced(String tenant, String requestId, String leaveOut) {
        ExecutionEvidence real = maximallyFavourableReal(tenant, requestId);
        EnumMap<LedgerMember, ResolvedMember> resolved = MemberResolver.resolve(real, 0);
        Map<String, Measurement> explicit = new HashMap<>();
        Map<String, String> labels = new HashMap<>();
        for (LedgerMember m : LedgerMember.values()) {
            if (m.path().equals(leaveOut) || m.nullable() || resolved.get(m).evidenced()) {
                continue;
            }
            if (m.kind() == MemberKind.LABEL) {
                labels.put(m.path(), "fixture-label");
            } else {
                explicit.put(m.path(), Measurement.measured(value(m.kind()), m.kind().unit()));
            }
        }
        return real.withExplicit(explicit, labels);
    }

    private static BigDecimal value(MemberKind kind) {
        return switch (kind) {
            case SCORE -> new BigDecimal("0.5");
            case FLAG -> BigDecimal.ONE;
            case MONEY -> new BigDecimal("1.25");
            case PERCENT -> BigDecimal.TEN;
            default -> BigDecimal.valueOf(7);
        };
    }
}
