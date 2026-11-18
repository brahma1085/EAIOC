package com.eaioc.controlplane.accounting.producer;

import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * Everything the producer may turn into one ledger entry for one logical execution ({@code REM-P0.1.B-04}
 * Deliverable (1)): the request, the provider result (absent when no result was obtained), the resolved
 * pricing, the plain local measurements and the identity the entry needs.
 *
 * <p><b>Real evidence only is reachable from outside this package.</b> The public factory
 * {@link #of} accepts the real inputs and nothing else; the channel for <em>explicit, caller-asserted
 * evidence</em> ({@link #withExplicit}) is package-private, so only a same-package {@code src/test}
 * fixture can supply it. No public member of this class or of {@link ExecutionEntryProducer} accepts a
 * measurement or a map of values, so a production caller cannot assert evidence the producer did not
 * derive (Architect pre-flight condition C1; reflection-tested). Real P0 inputs therefore always yield a
 * {@code verified = false} entry.
 *
 * <p><b>Unit-local guards, not sourced rules:</b> {@code organizationId} and {@code taskId} must be
 * non-blank ({@code organization_id} and {@code task_id} are non-nullable strings in
 * {@code interfaces.md} §28.1; {@code organizationId} is a pass-through with no tenant/organization
 * semantics, {@code SOURCE-GAP-EXECPLAN-46} stays open); {@code timestamp} is an input because the
 * producer reads no clock; a result must answer the request it is evidence for.
 */
public final class ExecutionEvidence {

    private static final int MAX_LABEL = 128;

    private final ExecutionRequest request;
    private final String organizationId;
    private final String taskId;
    private final String agentId;
    private final String sessionId;
    private final Instant timestamp;
    private final ExecutionResult result;
    private final PricingResolution pricing;
    private final LocalMeasurements local;
    private final boolean requireVerified;
    private final Map<String, Measurement> explicit;
    private final Map<String, String> labels;

    private ExecutionEvidence(
            ExecutionRequest request, String organizationId, String taskId, String agentId, String sessionId,
            Instant timestamp, ExecutionResult result, PricingResolution pricing, LocalMeasurements local,
            boolean requireVerified, Map<String, Measurement> explicit, Map<String, String> labels) {
        this.request = Objects.requireNonNull(request, "request");
        this.organizationId = requireNonBlank(organizationId, "organizationId");
        this.taskId = requireNonBlank(taskId, "taskId");
        this.agentId = agentId;
        this.sessionId = sessionId;
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.result = result;
        if (result != null && !result.requestId().equals(request.requestId())) {
            throw new IllegalArgumentException("the result must answer the request it is evidence for (request_id differs)");
        }
        this.pricing = Objects.requireNonNull(pricing, "pricing (use PricingResolution.notFound())");
        this.local = local == null ? LocalMeasurements.none() : local;
        this.requireVerified = requireVerified;
        this.explicit = Map.copyOf(explicit);
        this.labels = Map.copyOf(labels);
    }

    /**
     * Real evidence only. {@code result} is {@code null} when no result was obtained (the attempt
     * failed); {@code agentId} and {@code sessionId} are nullable pass-throughs.
     */
    public static ExecutionEvidence of(
            ExecutionRequest request, String organizationId, String taskId, String agentId, String sessionId,
            Instant timestamp, ExecutionResult result, PricingResolution pricing, LocalMeasurements local) {
        return new ExecutionEvidence(request, organizationId, taskId, agentId, sessionId, timestamp, result,
            pricing, local, false, Map.of(), Map.of());
    }

    /**
     * Demands a {@code verified = true} entry: if any non-nullable member is not evidenced, the producer
     * records the attempt, writes <b>nothing</b> to the ledger and throws
     * {@link UnevidencedMemberException}. It never builds a {@code verified = true} entry on a placeholder.
     */
    public ExecutionEvidence requiringVerified() {
        return new ExecutionEvidence(request, organizationId, taskId, agentId, sessionId, timestamp, result,
            pricing, local, true, explicit, labels);
    }

    /**
     * <b>Package-private on purpose.</b> Explicit, caller-asserted evidence keyed by member path (numeric
     * and boolean members; a boolean is 1 or 0) and labels for the string members. Caller-asserted
     * provenance is the {@code REM-P0.1.B-03} limitation: this channel exists so a labelled test fixture
     * can supply evidence for every member; it is not reachable from production code.
     */
    ExecutionEvidence withExplicit(Map<String, Measurement> numeric, Map<String, String> stringLabels) {
        Objects.requireNonNull(numeric, "numeric");
        Objects.requireNonNull(stringLabels, "stringLabels");
        for (Map.Entry<String, Measurement> e : numeric.entrySet()) {
            validateNumeric(LedgerMember.byPath(e.getKey()), e.getValue());
        }
        for (Map.Entry<String, String> e : stringLabels.entrySet()) {
            LedgerMember member = LedgerMember.byPath(e.getKey());
            if (member.kind() != MemberKind.LABEL) {
                throw new IllegalArgumentException(member.path() + " is not a label member");
            }
            String label = e.getValue();
            if (label == null || label.isBlank() || !label.equals(label.strip()) || label.length() > MAX_LABEL
                    || label.chars().anyMatch(Character::isISOControl)) {
                throw new IllegalArgumentException("invalid label for " + member.path());
            }
        }
        return new ExecutionEvidence(request, organizationId, taskId, agentId, sessionId, timestamp, result,
            pricing, local, requireVerified, numeric, stringLabels);
    }

    private static void validateNumeric(LedgerMember member, Measurement m) {
        Objects.requireNonNull(m, "measurement for " + member.path());
        if (member.kind() == MemberKind.LABEL) {
            throw new IllegalArgumentException(member.path() + " is a label member; supply it as a label");
        }
        if (m.provenance() == Measurement.Provenance.NOT_MEASURED) {
            throw new IllegalArgumentException("explicit evidence for " + member.path() + " must hold a value");
        }
        BigDecimal v = m.value();
        if (member.kind().integral()) {
            try {
                v.stripTrailingZeros().longValueExact();
            } catch (ArithmeticException notIntegral) {
                throw new IllegalArgumentException(member.path() + " must be an integer in range");
            }
        }
        if (member.kind() == MemberKind.SCORE && v.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(member.path() + " is a score in [0.0, 1.0]");
        }
        if (member.kind() == MemberKind.FLAG && v.compareTo(BigDecimal.ZERO) != 0 && v.compareTo(BigDecimal.ONE) != 0) {
            throw new IllegalArgumentException(member.path() + " is a boolean recorded as 1 or 0");
        }
    }

    private static String requireNonBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must be non-blank");
        }
        return value;
    }

    public ExecutionRequest request() {
        return request;
    }

    String organizationId() {
        return organizationId;
    }

    String taskId() {
        return taskId;
    }

    String agentId() {
        return agentId;
    }

    String sessionId() {
        return sessionId;
    }

    Instant timestamp() {
        return timestamp;
    }

    /** The provider result, or {@code null} when no result was obtained. */
    public ExecutionResult result() {
        return result;
    }

    PricingResolution pricing() {
        return pricing;
    }

    LocalMeasurements local() {
        return local;
    }

    boolean requiresVerified() {
        return requireVerified;
    }

    Map<String, Measurement> explicitEvidence() {
        return explicit;
    }

    Map<String, String> explicitLabels() {
        return labels;
    }

    /** Identifiers only; never request or response content. */
    @Override
    public String toString() {
        return "ExecutionEvidence[requestId=" + request.requestId() + ", tenantId=" + request.tenantId()
            + ", resultPresent=" + (result != null) + ", pricing=" + pricing.status() + "]";
    }
}
