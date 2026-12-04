package com.eaioc.controlplane.application;

import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.accounting.measurement.MeasurementAttempt;
import com.eaioc.controlplane.accounting.producer.ProducedEntry;
import com.eaioc.controlplane.providers.adapters.ExecutionFailureException;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.profiles.PricingDefinition;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Classifies one central outcome for the command line and renders the content-safe report
 * ({@code REM-P0.6.C-05}). Two things are kept apart: the central execution lifecycle (reported
 * verbatim) and CLI response acceptance. A central {@code COMPLETED} is not proof of an accepted
 * response.
 *
 * <p>The report holds no prompt, no response, no credential and no exception text. The disposition and
 * exit code are its <em>last</em> lines, so a report cut short by a write failure never claims success.
 */
final class CliReport {

    /** Exit codes (unit-local, not a public contract). */
    static final int ACCEPTED = 0;
    static final int UNEXPECTED_BEFORE_EXECUTION = 1;
    static final int CONFIGURATION_REFUSAL = 2;
    static final int EXECUTION_REFUSED = 3;
    static final int PROVIDER_FAILED = 4;
    static final int OUTCOME_UNCERTAIN = 5;
    static final int RESPONSE_WITHHELD = 6;
    static final int PROVIDER_UNAVAILABLE = 7;

    enum Disposition {
        ACCEPTED_AND_WRITTEN,
        WITHHELD,
        NOT_PRODUCED,
        UNKNOWN
    }

    record Verdict(int exitCode, Disposition disposition, String detail, String rerunGuidance) {
    }

    static final String UNKNOWN_OUTCOME_WARNING =
        "OUTCOME UNKNOWN: the provider may have executed and billed. Do not rerun automatically; "
            + "check with the provider first.";

    static final List<String> LIMITATIONS = List.of(
        "tenantId and organizationId are operator-supplied labels: no authentication, authorization or tenant isolation.",
        "The local policy file is not an enterprise policy authority. Only these policy checks are enforced: "
            + "tenant, effective window, structural validity, maxInputTokens, maxOutputTokens, maxCostPerRequest "
            + "and the unsupported-requirement refusals listed in CLI.md. Other policy fields are accepted and not "
            + "enforced. No new enterprise policy enforcement is implemented or claimed.",
        "--validate does not run the policy gate: a configuration that validates can still be refused.",
        "containsPii=false is an operator declaration, not PII detection. Input is not inspected for PII and "
            + "undeclared PII may be present: its absence cannot be "
            + "guaranteed. Use synthetic, non-sensitive input only. No PII detection, "
            + "scrubbing or protection is provided.",
        "No schema validation and no structured-output conformance is provided.",
        "Staged rollout is not implemented.",
        "Cost caps and input-token limits are unavailable (no production tokenizer for the pre-execution gate). "
            + "The output-token cap is not a spend limit.",
        "Output controls count tokens with a local cl100k_base estimator, not the provider's tokenizer.",
        "No price is assumed: without a pricing file there is no estimate; non-USD pricing yields no estimate.",
        "The ledger and duplicate protection are in memory and end with this process.",
        "Latency requirements, minQualityScore, qualityTier and allowDegraded are accepted but not enforced; "
            + "only the request timeout applies.",
        "UTC clock; provider response body capped at 4 MiB; redirects are not followed.",
        "Interruption leaves the outcome uncertain.",
        "An error or content-filtered provider response is not a success.",
        "The other application entry point (EaiocApplication) would also create a provider if EAIOC_PROVIDER is set.",
        "No savings are measured or claimed.");

    private CliReport() {
    }

    /** First match in the order 5, 4, 3, 7, 6, 0. */
    static Verdict classify(ExecutionOutcome o) {
        if (o.reasonCodes().contains("ACCOUNTING_RECORD_FAILED")) {
            return uncertain("accounting could not be recorded after the provider was invoked");
        }
        if (o.status() == ExecutionOutcome.Status.PROVIDER_FAILED) {
            ExecutionFailureException.Classification c = o.providerFailureClassification();
            if (c == ExecutionFailureException.Classification.DEFINITELY_NOT_EXECUTED) {
                return new Verdict(PROVIDER_FAILED, Disposition.NOT_PRODUCED, "provider failed; not executed",
                    "The provider did not execute. A rerun is a new request.");
            }
            if (c == ExecutionFailureException.Classification.NON_RETRYABLE) {
                return new Verdict(PROVIDER_FAILED, Disposition.NOT_PRODUCED, "provider rejected the request",
                    "Do not rerun unchanged. Whether execution or cost occurred is unknown.");
            }
            return uncertain("provider failure with an uncertain outcome");
        }
        return switch (o.status()) {
            case BLOCKED_BY_POLICY_GATE, REJECTED_DUPLICATE -> new Verdict(EXECUTION_REFUSED,
                Disposition.NOT_PRODUCED, "execution refused", "This invocation made no provider call.");
            case NO_PROVIDER, FAILED_CLOSED -> new Verdict(PROVIDER_UNAVAILABLE, Disposition.NOT_PRODUCED,
                "failed closed before the provider", "This invocation made no provider call.");
            case OUTPUT_REJECTED -> withheld("output controls rejected the response");
            case COMPLETED -> accept(o);
            case PROVIDER_FAILED -> throw new IllegalStateException("handled above");
        };
    }

    private static Verdict accept(ExecutionOutcome o) {
        boolean byProvider = o.providerOutputTruncated();
        boolean byControls = o.output().truncated();
        if (byProvider || byControls) {
            return withheld("response truncated: " + (byProvider && byControls
                ? "provider token limit and output controls"
                : byProvider ? "provider token limit" : "output controls"));
        }
        if (o.providerFinishReason() != ExecutionResult.FinishReason.STOP) {
            return withheld("finish reason is not STOP: "
                + (o.providerFinishReason() == null ? "none" : o.providerFinishReason()));
        }
        // exit 0 must mean usable text: blank is String.isBlank(), judged on exactly what would be written
        if (o.output().content().isBlank()) {
            return withheld("response text is empty or whitespace-only");
        }
        return new Verdict(ACCEPTED, Disposition.ACCEPTED_AND_WRITTEN, "response accepted",
            "A rerun is a new execution and may bill again.");
    }

    private static Verdict withheld(String detail) {
        return new Verdict(RESPONSE_WITHHELD, Disposition.WITHHELD, detail,
            "The provider executed and no response was accepted. A rerun is a new execution and may bill again.");
    }

    static Verdict uncertain(String detail) {
        return new Verdict(OUTCOME_UNCERTAIN, Disposition.UNKNOWN, detail, UNKNOWN_OUTCOME_WARNING);
    }

    static String render(
            CliConfiguration.Settings settings, String requestId, String correlationId,
            ExecutionOutcome outcome, Verdict verdict) {
        StringBuilder r = new StringBuilder("\nEAIOC CLI report\n");
        line(r, "request_id", requestId);
        line(r, "correlation_id", correlationId);
        line(r, "tenant_id (operator label)", settings.tenantId());
        line(r, "organization_id (operator label)", settings.organizationId());
        line(r, "provider_id", settings.providerId());
        line(r, "model_id", settings.modelId());

        r.append("central execution lifecycle (not response acceptance)\n");
        line(r, "central_status", outcome.status());
        line(r, "reason_codes", outcome.reasonCodes());
        line(r, "warning_rules", outcome.warnings().stream().map(w -> w.ruleId()).toList());
        boolean accountingFailed = outcome.reasonCodes().contains("ACCOUNTING_RECORD_FAILED");
        line(r, "provider_invoked", outcome.providerInvoked());
        boolean received = outcome.status() == ExecutionOutcome.Status.COMPLETED
            || outcome.status() == ExecutionOutcome.Status.OUTPUT_REJECTED;
        line(r, "result_received", accountingFailed ? "unknown" : received);
        line(r, "provider_finish_reason", accountingFailed ? "unknown" : orNone(outcome.providerFinishReason()));
        line(r, "provider_failure_class", orNone(outcome.providerFailureClassification()));

        measurements(r, outcome.producedEntry());
        pricing(r, settings);
        limitations(r);

        r.append("CLI response acceptance\n");
        line(r, "response_detail", verdict.detail());
        line(r, "rerun_guidance", verdict.rerunGuidance());
        line(r, "response_disposition", verdict.disposition());
        line(r, "exit_code", verdict.exitCode());
        return r.toString();
    }

    private static void measurements(StringBuilder r, ProducedEntry produced) {
        r.append("accounting\n");
        if (produced == null) {
            line(r, "ledger_entry", "none");
            line(r, "usage_and_cost", "NOT_MEASURED");
        } else {
            line(r, "ledger_entry", "recorded (in memory, this process only)");
            line(r, "ledger_verified", produced.entry().verified());
            List<MeasurementAttempt> attempts = produced.measurementRecord().attempts();
            Map<String, Measurement> latest = new TreeMap<>(attempts.get(attempts.size() - 1).measurements());
            latest.forEach((name, m) -> line(r, "measurement " + name,
                m.hasValue() ? m.value().toPlainString() + " " + m.unit() + " (" + m.provenance() + ")"
                    : "NOT_MEASURED"));
        }
        line(r, "savings", "NOT_MEASURED");
    }

    /** Says where any derived cost figure came from. */
    private static void pricing(StringBuilder r, CliConfiguration.Settings settings) {
        PricingDefinition p = settings.pricing();
        if (p == null) {
            line(r, "pricing", "none configured");
            return;
        }
        boolean applies = p.providerId().equals(settings.providerId()) && p.modelId().equals(settings.modelId());
        line(r, "pricing_version", p.pricingVersion());
        line(r, "pricing_provenance (operator text)", p.provenance());
        line(r, "pricing_applies", applies ? "yes" : "no (its provider/model differ from the run file)");
    }

    static void limitations(StringBuilder r) {
        r.append("limitations\n");
        for (String limitation : LIMITATIONS) {
            r.append("  - ").append(limitation).append('\n');
        }
    }

    private static Object orNone(Object value) {
        return value == null ? "none" : value;
    }

    /** One field per line; control characters in operator-supplied text cannot forge a line. */
    private static void line(StringBuilder r, String name, Object value) {
        String text = String.valueOf(value);
        r.append("  ").append(name).append('=');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            r.append(Character.isISOControl(c) || c == 0x2028 || c == 0x2029 ? '?' : c);
        }
        r.append('\n');
    }
}
