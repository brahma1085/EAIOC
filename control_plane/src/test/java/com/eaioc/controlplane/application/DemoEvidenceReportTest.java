package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.ExecutionTestSupport.command;
import static com.eaioc.controlplane.application.ExecutionTestSupport.fullyReported;
import static com.eaioc.controlplane.application.ExecutionTestSupport.policy;
import static com.eaioc.controlplane.application.ExecutionTestSupport.request;
import static org.assertj.core.api.Assertions.assertThat;

import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicMessagesExecutionPort.Observation;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * {@code REM-P0.6.C-04C}: the demo's evidence rendering, exercised offline through the REAL composition root
 * with a scripted provider (no network, no credential). The rendering must label every value and must never
 * present a placeholder as a measurement.
 */
class DemoEvidenceReportTest {

    private static final String PROMPT_MARKER = "UNIQUE-PROMPT-MARKER-555";
    private static final Observation OBS = new Observation("SUCCESS", 200, "req_abc", "end_turn", 42L, null, null);

    private static String render(ScriptedExecutionPort.Step step, Observation obs) {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(step);
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port))) {
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class).execute(
                command(request("req-r", "tenant-a", PROMPT_MARKER, null), policy("tenant-a")));
            List<String> lines = DemoEvidenceReport.render(o, obs, "anthropic", "model-x", "2023-06-01");
            return lines.stream().collect(Collectors.joining("\n"));
        }
    }

    @Test
    void aSuccessfulExecution_showsEveryRequestedField_withItsClass() {
        String text = render(fullyReported("ok", 23, 5), OBS);
        assertThat(text).contains("provider ", "anthropic", "model (requested)", "model-x", "2023-06-01")
            .contains("http status", "200").contains("provider request id", "req_abc")
            .contains("stop reason (provider)", "end_turn").contains("attempt latency ms", "42")
            .contains("timeout classification", "NOT_TIMED_OUT")
            .contains("response status classification", "SUCCESS")
            .contains("ledger entry id", "ledger verified", "false").contains("unmeasured members", "of ")
            .contains("provider input tokens (non-cache)", "23").contains("provider output tokens", "5")
            .contains("reconciliation status", "estimated cost status", "actual cost status", "warning count")
            .contains("error classification", "NONE");
        assertThat(text).as("the observation reports no cache fields: not captured, never zero")
            .contains("cache read input tokens", "NOT_CAPTURED (absent from provider usage; not zero)");
    }

    @Test
    void placeholdersAreNeverPrintedAsMeasurements() {
        String text = render(fullyReported("ok", 23, 5), OBS);
        // P0 measures none of these: the stored 0.0 is a placeholder and must be reported as NOT_MEASURED
        assertThat(lineOf(text, "cost.baseline_estimated")).contains("NOT_MEASURED").contains("placeholder")
            .doesNotContain(": 0.0");
        assertThat(lineOf(text, "cost.net_savings")).contains("NOT_MEASURED").doesNotContain(": 0.0");
        assertThat(lineOf(text, "retained.net_savings")).contains("NOT_MEASURED").doesNotContain(": 0.0");
        assertThat(lineOf(text, "ttft ms")).contains("NOT_MEASURED");
    }

    @Test
    void cacheTokensAboveZero_makeTheProviderInputCountNotMeasured_notASilentTotal() {
        ScriptedExecutionPort.Respond cached = new ScriptedExecutionPort.Respond("ok", ExecutionResult.FinishReason.STOP,
            new ExecutionUsage(23L, 5L, 5L, 0L), 25L, null, 5L, 0L);
        String text = render(cached, new Observation("SUCCESS", 200, "req_c", "end_turn", 7L, 5L, 0L));
        assertThat(lineOf(text, "provider input tokens (non-cache)")).contains("NOT_MEASURED");
        assertThat(lineOf(text, "cache read input tokens")).contains("5").doesNotContain("NOT_CAPTURED");
        assertThat(lineOf(text, "cache creation input tokens")).contains("0").doesNotContain("NOT_CAPTURED");
    }

    @Test
    void aProviderFailure_isClassified_withoutInventingUsageOrALedgerValue() {
        String text = render(ScriptedExecutionPort.failProvider(), new Observation("HTTP_ERROR", 429, "req_f", null, 9L, null, null));
        assertThat(text).contains("error classification", "PROVIDER_FAILED", "provider_outcome=HTTP_ERROR", "PROVIDER_ERROR")
            .contains("http status", "429").contains("stop reason (provider)", "NOT_CAPTURED");
        assertThat(lineOf(text, "provider input tokens (non-cache)")).contains("NOT_MEASURED");
        assertThat(lineOf(text, "provider output tokens")).contains("NOT_MEASURED");
    }

    @Test
    void noObservation_isNotCaptured_andTheOutputCarriesNoPromptOrResponseContent() {
        String text = render(fullyReported("RESPONSE-CONTENT-777", 23, 5), null);
        assertThat(lineOf(text, "provider exchange")).contains("NOT_CAPTURED");
        assertThat(lineOf(text, "http status")).isEmpty();
        assertThat(text).doesNotContain(PROMPT_MARKER).doesNotContain("RESPONSE-CONTENT-777")
            .doesNotContain("sk-").doesNotContain("x-api-key");
    }

    private static String lineOf(String text, String label) {
        return text.lines().filter(l -> l.contains(label)).findFirst().orElse("");
    }
}
