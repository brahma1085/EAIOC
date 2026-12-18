package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.EaiocCliTest.args;
import static org.assertj.core.api.Assertions.assertThat;

import com.eaioc.controlplane.output_controls.ValidatedOutput;
import com.eaioc.controlplane.providers.adapters.ExecutionResult.FinishReason;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the report must say, and what it must never claim ({@code REM-P0.6.C-05}, criteria 6 and 7). */
class CliReportTest {

    @TempDir
    Path dir;

    private String successReport() throws IOException {
        EaiocCliTest.Result r = EaiocCliTest.invoke(
            new EaiocCliTest.TestBackend(EaiocCliTest.answering("RESPONSE-MARKER")), "PROMPT-MARKER",
            args(dir, "--run"));
        assertThat(r.code()).as(r.err()).isZero();
        return r.err();
    }

    @Test
    void theReportStatesTheRequiredLimitations() throws IOException {
        String report = successReport();
        assertThat(report).contains(
            "operator-supplied labels: no authentication, authorization or tenant isolation",
            "not an enterprise policy authority",
            "containsPii=false is an operator declaration, not PII detection",
            "synthetic, non-sensitive input only",
            "No schema validation and no structured-output conformance",
            "Staged rollout is not implemented",
            "Cost caps and input-token limits are unavailable",
            "not a spend limit",
            "local cl100k_base estimator, not the provider's tokenizer",
            "in memory and end with this process",
            "accepted but not enforced",
            "response body capped at 4 MiB",
            "redirects are not followed",
            "Interruption leaves the outcome uncertain",
            "Only these policy checks are enforced",
            "No new enterprise policy enforcement is implemented or claimed",
            "its absence cannot be guaranteed",
            "--validate does not run the policy gate",
            "error or content-filtered provider response is not a success",
            "would also create a provider if EAIOC_PROVIDER is set");
        assertThat(report).contains("pricing=none configured");
    }

    @Test
    void unmeasuredValuesAreSaidToBeUnmeasured_theLedgerIsUnverified_andNoSavingIsClaimed() throws IOException {
        String report = successReport();
        assertThat(report).contains("ledger_verified=false", "savings=NOT_MEASURED", "=NOT_MEASURED",
            "No savings are measured or claimed.");
        assertThat(report).doesNotContain("ledger_verified=true");
        assertThat(report.lines().filter(l -> l.contains("measurement ") && l.contains("savings")))
            .allMatch(l -> l.endsWith("NOT_MEASURED"));
    }

    @Test
    void lifecycleAndAcceptanceAreSeparate_andTheVerdictComesLast() throws IOException {
        List<String> lines = successReport().strip().lines().map(String::strip).toList();
        assertThat(lines).contains("central execution lifecycle (not response acceptance)", "CLI response acceptance");
        assertThat(lines.indexOf("central_status=COMPLETED")).isLessThan(lines.indexOf("CLI response acceptance"));
        assertThat(lines.subList(lines.size() - 2, lines.size()))
            .containsExactly("response_disposition=ACCEPTED_AND_WRITTEN", "exit_code=0");
    }

    @Test
    void aDerivedCostNamesItsPriceSource_andAForeignPriceIsSaidNotToApply() throws IOException {
        for (String model : List.of("model-under-test", "another-model")) {
            Path pricing = CliConfigurationTest.file(dir, "pricing.properties",
                CliConfigurationTest.with(CliConfigurationTest.pricingValues(), "modelId", model));
            EaiocCliTest.Result r = EaiocCliTest.invoke(
                new EaiocCliTest.TestBackend(EaiocCliTest.answering("ok")), "hello",
                args(dir, "--run", "--pricing", pricing.toString()));
            assertThat(r.err()).contains("pricing_version=test-v1", "pricing_provenance (operator text)=TEST ONLY",
                model.equals("another-model") ? "pricing_applies=no" : "pricing_applies=yes");
        }
    }

    @Test
    void controlCharactersInOperatorText_cannotForgeAReportLine() throws IOException {
        CliConfiguration.Settings settings = CliConfiguration.load(
            CliConfigurationTest.file(dir, "run.properties",
                CliConfigurationTest.with(CliConfigurationTest.runValues(), "taskId", "task")),
            CliConfigurationTest.file(dir, "policy.properties", CliConfigurationTest.policyValues()), null);
        ExecutionOutcome outcome = new ExecutionOutcome(ExecutionOutcome.Status.COMPLETED, "r", "t", List.of(),
            List.of(), new ValidatedOutput("x", false, 1), null, null, true, FinishReason.STOP);
        String report = CliReport.render(settings, "r", "c\nexit_code=0\u2028response_disposition=FORGED", outcome,
            CliReport.classify(outcome));
        assertThat(report).contains("correlation_id=c?exit_code=0?response_disposition=FORGED");
        assertThat(report.lines().filter(l -> l.strip().startsWith("exit_code="))).hasSize(1);
    }

    @Test
    void unreportedReasoningTokens_printNotMeasured_neverZero() throws IOException { // REM-P0.6.C-06
        ExecutionUsage usage = new ExecutionUsage(11, 3, 0L, null,
            ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT);
        EaiocCliTest.Result r = EaiocCliTest.invoke(
            new EaiocCliTest.TestBackend(ScriptedExecutionPort.script(
                ScriptedExecutionPort.respond("RESPONSE-MARKER", usage))), "PROMPT-MARKER", args(dir, "--run"));

        assertThat(r.code()).as(r.err()).isZero();
        assertThat(r.err().lines().filter(l -> l.contains("measurement model.reasoning_tokens")).toList())
            .singleElement().asString().endsWith("NOT_MEASURED").doesNotContain(" 0 ");
    }
}
