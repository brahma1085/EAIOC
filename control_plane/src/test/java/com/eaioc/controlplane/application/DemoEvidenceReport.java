package com.eaioc.controlplane.application;

import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.measurement.Measurement.Provenance;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicMessagesExecutionPort.Observation;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <b>TEST/DEMO ONLY</b> ({@code REM-P0.6.C-04C}). Renders the evidence of one execution as labelled lines so a
 * reader can never mistake a placeholder for a measurement. Every value carries a class:
 * <ul>
 *   <li>{@code PROVIDER_REPORTED} - taken from the provider exchange (status, request id, stop reason, usage);
 *   <li>{@code ADAPTER_MEASURED} - measured by the adapter (single-attempt wall clock);
 *   <li>{@code LEDGER_<PROVENANCE>} - a ledger member, labelled with the producer's own provenance;
 *   <li>{@code NOT_MEASURED} - the producer did not measure it; any numeric value in the entry is a
 *       <b>placeholder, not a measurement</b>, and is never printed as a result;
 *   <li>{@code NOT_CAPTURED} - the exchange did not yield it (no observation, absent header, null usage member).
 * </ul>
 * It never prints the prompt, the response content or any credential, and it invents no value.
 */
final class DemoEvidenceReport {

    static final String NOT_CAPTURED = "NOT_CAPTURED";
    static final String NOT_MEASURED = "NOT_MEASURED";

    private DemoEvidenceReport() {
    }

    static List<String> render(ExecutionOutcome o, Observation obs, String provider, String model, String apiVersion) {
        List<String> out = new ArrayList<>();
        out.add(line("provider", provider, "CONFIGURED"));
        out.add(line("model (requested)", model, "CONFIGURED"));
        out.add(line("api_version (configured)", apiVersion, "CONFIGURED"));
        out.add(line("execution status", o.status().toString(), "EAIOC"));
        out.add(line("provider invoked", String.valueOf(o.providerInvoked()), "EAIOC"));
        out.add(line("error classification", errorClass(o, obs), "EAIOC"));
        out.add(line("warning count", String.valueOf(o.warnings().size()), "EAIOC"));

        if (obs == null) {
            out.add(line("provider exchange", NOT_CAPTURED + " (no observation: the provider was not reached)", ""));
        } else {
            out.add(line("response status classification", obs.outcome(), "ADAPTER"));
            out.add(line("http status", obs.httpStatus() == null ? NOT_CAPTURED : String.valueOf(obs.httpStatus()),
                obs.httpStatus() == null ? "" : "PROVIDER_REPORTED"));
            out.add(line("provider request id", obs.providerRequestId() == null ? NOT_CAPTURED + " (absent or not a plain identifier)"
                : obs.providerRequestId(), obs.providerRequestId() == null ? "" : "PROVIDER_REPORTED"));
            out.add(line("model (provider-served, evidence only)", obs.providerServedModel() == null
                ? NOT_CAPTURED + " (absent or not a plain identifier)" : obs.providerServedModel(),
                obs.providerServedModel() == null ? "" : "PROVIDER_REPORTED (not the requested model; not used for pricing)"));
            out.add(line("stop reason (provider)", obs.providerStopReason() == null ? NOT_CAPTURED
                : obs.providerStopReason(), obs.providerStopReason() == null ? "" : "PROVIDER_REPORTED"));
            out.add(line("attempt latency ms", obs.latencyMs() == null ? NOT_CAPTURED : String.valueOf(obs.latencyMs()),
                obs.latencyMs() == null ? "" : "ADAPTER_MEASURED (wall clock of the single attempt; not time-to-first-token)"));
            out.add(line("timeout classification", "TIMEOUT".equals(obs.outcome()) ? "TIMED_OUT" : "NOT_TIMED_OUT", "ADAPTER"));
            out.add(line("cache read input tokens", count(obs.cacheReadInputTokens()), "PROVIDER_REPORTED"));
            out.add(line("cache creation input tokens", count(obs.cacheCreationInputTokens()), "PROVIDER_REPORTED"));
        }

        if (o.producedEntry() == null) {
            out.add(line("ledger entry", NOT_CAPTURED + " (accounting was not recorded for this outcome)", ""));
        } else {
            CostLedgerEntry e = o.producedEntry().entry();
            Map<String, Provenance> prov = o.producedEntry().fieldProvenance();
            out.add(line("ledger entry id", e.entryId(), "LEDGER"));
            out.add(line("ledger verified", String.valueOf(e.verified()),
                "LEDGER (false is expected for every real P0 entry)"));
            int total = prov.size();
            int unmeasured = o.producedEntry().unmeasuredMembers().size();
            out.add(line("unmeasured members", unmeasured + " of " + total
                + " (" + total + " = canonical + retained members; not canonical members alone)", "LEDGER"));
            out.add(member("provider input tokens (non-cache)", prov, "retained.actual_input_tokens", e.actualInputTokens()));
            out.add(member("provider output tokens", prov, "retained.actual_output_tokens", e.actualOutputTokens()));
            out.add(member("model latency ms", prov, "performance.model_latency_ms", e.performance().modelLatencyMs()));
            out.add(member("e2e latency ms (layer wall clock)", prov, "performance.e2e_latency_ms", e.performance().e2eLatencyMs()));
            out.add(member("ttft ms", prov, "performance.ttft_ms", e.performance().ttftMs()));
            out.add(member("cost.input", prov, "cost.input", e.cost().input()));
            out.add(member("cost.output", prov, "cost.output", e.cost().output()));
            out.add(member("cost.cache", prov, "cost.cache", e.cost().cache()));
            out.add(member("retained.actual_cost", prov, "retained.actual_cost", e.actualCost()));
            out.add(member("cost.baseline_estimated", prov, "cost.baseline_estimated", e.cost().baselineEstimated()));
            out.add(member("cost.net_savings", prov, "cost.net_savings", e.cost().netSavings()));
            out.add(member("retained.net_savings", prov, "retained.net_savings", e.netSavings()));
            out.add(line("currency / pricing version", e.currency() + " / " + e.pricingVersion(),
                "ATTRIBUTION (not a measurement)"));
        }

        var r = o.reconciliation();
        if (r == null) {
            out.add(line("reconciliation", NOT_CAPTURED + " (no estimate or no reconciliation result)", ""));
            out.add(line("estimated cost status", NOT_MEASURED, "no estimate established"));
            out.add(line("actual cost status", NOT_MEASURED, ""));
        } else {
            out.add(line("reconciliation status", r.status().toString(), "EAIOC"));
            out.add(line("estimated cost status", r.estimatedUsd() == null
                ? NOT_MEASURED + " (estimate not established)" : "ESTABLISHED " + r.estimatedUsd().toPlainString() + " USD", "EAIOC"));
            out.add(line("actual cost status", r.actualUsd() == null
                ? NOT_MEASURED + " (actual unavailable)" : "DERIVED " + r.actualUsd().toPlainString() + " USD", "EAIOC"));
        }
        return out;
    }

    private static String errorClass(ExecutionOutcome o, Observation obs) {
        if (o.status() == ExecutionOutcome.Status.COMPLETED) {
            return "NONE";
        }
        String reasons = o.reasonCodes().isEmpty() ? "" : " reasons=" + o.reasonCodes();
        return o.status() + (obs == null ? "" : " provider_outcome=" + obs.outcome()) + reasons;
    }

    /** A ledger member: the value is shown only when the producer measured/derived it; a placeholder is never shown as a result. */
    private static String member(String label, Map<String, Provenance> prov, String path, Object value) {
        Provenance p = prov.get(path);
        if (p == null) {
            return line(label, NOT_CAPTURED + " (member unknown to the producer)", "");
        }
        if (p == Provenance.NOT_MEASURED) {
            return line(label, NOT_MEASURED + " (any number stored in the entry is a placeholder, not a measurement)",
                "LEDGER_NOT_MEASURED");
        }
        return line(label, String.valueOf(value), "LEDGER_" + p);
    }

    private static String count(Long v) {
        return v == null ? NOT_CAPTURED + " (absent from provider usage; not zero)" : String.valueOf(v);
    }

    private static String line(String label, String value, String cls) {
        return String.format("%-36s: %s%s", label, value, cls.isEmpty() ? "" : "  [" + cls + "]");
    }
}
