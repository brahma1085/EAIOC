package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.EaiocCliTest.answering;
import static com.eaioc.controlplane.application.EaiocCliTest.args;
import static org.assertj.core.api.Assertions.assertThat;

import com.eaioc.controlplane.output_controls.ValidatedOutput;
import com.eaioc.controlplane.providers.adapters.ExecutionFailureException.Classification;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionResult.FinishReason;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.adapters.ProviderSelectionException;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Every exit code and trigger of the exit-code contract. Triggers the packaged jar can produce are also
 * exercised through it ({@code PackagedCliIT}); those it cannot produce are exercised only here.
 */
class CliExitCodeTest {

    @TempDir
    Path dir;

    private EaiocCliTest.Result run(ExecutionPort port) throws IOException {
        return EaiocCliTest.invoke(new EaiocCliTest.TestBackend(port), "hello", args(dir, "--run"));
    }

    /** A session that returns whatever the supplier gives (or throws what it throws). */
    private static EaiocCli.Backend returning(Supplier<ExecutionOutcome> outcome) {
        return new EaiocCli.Backend() {
            @Override
            public void checkRegistration(String providerId) {
            }

            @Override
            public EaiocCli.Session open(CliConfiguration.Settings settings) {
                return new EaiocCli.Session() {
                    @Override
                    public ExecutionOutcome execute(ExecutionCommand command) {
                        return outcome.get();
                    }

                    @Override
                    public void close() {
                    }
                };
            }
        };
    }

    private EaiocCliTest.Result run(Supplier<ExecutionOutcome> outcome) throws IOException {
        return EaiocCliTest.invoke(returning(outcome), "hello", args(dir, "--run"));
    }

    private static ExecutionOutcome completed(FinishReason reason, boolean truncated) {
        return new ExecutionOutcome(ExecutionOutcome.Status.COMPLETED, "r", "t", List.of(), List.of(),
            new ValidatedOutput("WITHHELD-TEXT", truncated, 3), null, null, true, reason);
    }

    private static ExecutionOutcome stopped(ExecutionOutcome.Status status, String reason, boolean invoked,
            Classification classification) {
        return new ExecutionOutcome(status, "r", "t", List.of(reason), List.of(), null, null, null, invoked, null,
            classification);
    }

    private static void assertWithheld(EaiocCliTest.Result r, int code) {
        assertThat(r.code()).as(r.err()).isEqualTo(code);
        assertThat(r.out()).isEmpty();
        assertThat(r.err().strip()).endsWith("exit_code=" + code);
        assertThat(r.err()).doesNotContain("WITHHELD-TEXT").doesNotContain("\tat ");
    }

    // ---- 1 --------------------------------------------------------------------------------------

    @Test
    void code1_anUnexpectedErrorBeforeExecution() throws IOException {
        for (boolean duringCheck : List.of(true, false)) {
            EaiocCli.Backend backend = new EaiocCli.Backend() {
                @Override
                public void checkRegistration(String providerId) {
                    if (duringCheck) {
                        throw new IllegalStateException("secret internal detail");
                    }
                }

                @Override
                public EaiocCli.Session open(CliConfiguration.Settings settings) {
                    throw new IllegalStateException("secret internal detail");
                }
            };
            EaiocCliTest.Result r = EaiocCliTest.invoke(backend, "hello", args(dir, "--run"));
            assertWithheld(r, 1);
            assertThat(r.err()).contains("No provider call was made").doesNotContain("secret internal detail");
        }
    }

    @Test
    void code1_andCode2_whenReadingStandardInputFails() throws IOException {
        for (boolean ioFailure : List.of(true, false)) {
            java.io.InputStream broken = new java.io.InputStream() {
                @Override
                public int read() throws IOException {
                    if (ioFailure) {
                        throw new IOException("closed");
                    }
                    throw new IllegalStateException("secret internal detail");
                }
            };
            java.io.ByteArrayOutputStream err = new java.io.ByteArrayOutputStream();
            EaiocCliTest.TestBackend backend = new EaiocCliTest.TestBackend(null);
            int code = EaiocCli.run(args(dir, "--run"), broken, new java.io.PrintStream(new java.io.ByteArrayOutputStream()),
                new java.io.PrintStream(err), backend);
            assertThat(code).isEqualTo(ioFailure ? 2 : 1);
            assertThat(err.toString()).doesNotContain("secret internal detail");
            assertThat(backend.checks + backend.opens).isZero();
        }
    }

    // ---- 3 --------------------------------------------------------------------------------------

    @Test
    void code3_gateBlocks_neverReachTheProvider() throws IOException {
        record Case(String file, String key, String value, String rule) {
        }
        for (Case c : List.of(
                new Case("policy", "tenantId", "tenant-other", "POLICY_TENANT_MISMATCH"),
                new Case("policy", "effectiveUntil", "2026-02-01T00:00:00Z", "POLICY_EXPIRED"),
                new Case("policy", "effectiveFrom", "2999-01-01T00:00:00Z", "POLICY_NOT_YET_EFFECTIVE"),
                new Case("policy", "maxCostPerRequest", "5", "POLICY_COST_CAP_CURRENCY_UNESTABLISHED"),
                new Case("policy", "maxInputTokens", "100000", "TOKENIZER_UNRESOLVED"),
                new Case("run", "maxOutputTokens", "0", "INVALID_REQUEST_LIMIT"))) {
            String[] args = args(dir, "--run");
            boolean run = c.file().equals("run");
            CliConfigurationTest.file(dir, c.file() + ".properties", CliConfigurationTest.with(
                run ? CliConfigurationTest.runValues() : CliConfigurationTest.policyValues(), c.key(), c.value()));
            ScriptedExecutionPort port = answering("never");
            EaiocCliTest.Result r = EaiocCliTest.invoke(new EaiocCliTest.TestBackend(port), "hello", args);
            assertWithheld(r, 3);
            assertThat(r.err()).contains("BLOCKED_BY_POLICY_GATE", c.rule(), "provider_invoked=false");
            assertThat(port.callCount()).isZero();
        }
    }

    @Test
    void code3_aDuplicateIsRejectedByTheRealLayer_withoutASecondProviderCall() throws IOException {
        ScriptedExecutionPort port = answering("first");
        EaiocCliTest.TestBackend backend = new EaiocCliTest.TestBackend(port);
        backend.wrap = session -> new EaiocCli.Session() {
            @Override
            public ExecutionOutcome execute(ExecutionCommand command) {
                session.execute(command);
                return session.execute(command);
            }

            @Override
            public void close() {
                session.close();
            }
        };
        EaiocCliTest.Result r = EaiocCliTest.invoke(backend, "hello", args(dir, "--run"));
        assertWithheld(r, 3);
        assertThat(r.err()).contains("REJECTED_DUPLICATE");
        assertThat(port.callCount()).isEqualTo(1);
    }

    // ---- 4 --------------------------------------------------------------------------------------

    @Test
    void code4_aProviderFailureWithADefiniteAnswer() throws IOException {
        for (Classification c : List.of(Classification.DEFINITELY_NOT_EXECUTED, Classification.NON_RETRYABLE)) {
            EaiocCliTest.Result r = run(ScriptedExecutionPort.script(ScriptedExecutionPort.failClassified(c)));
            assertWithheld(r, 4);
            assertThat(r.err()).contains("central_status=PROVIDER_FAILED", "provider_failure_class=" + c);
        }
    }

    // ---- 5 --------------------------------------------------------------------------------------

    private static void assertUncertain(EaiocCliTest.Result r) {
        assertWithheld(r, 5);
        assertThat(r.err()).contains("OUTCOME UNKNOWN", "Do not rerun automatically");
    }

    @Test
    void code5_uncertainProviderOutcomes() throws IOException {
        assertUncertain(run(ScriptedExecutionPort.script(
            ScriptedExecutionPort.failClassified(Classification.OUTCOME_UNCERTAIN))));
        assertUncertain(run(ScriptedExecutionPort.script(ScriptedExecutionPort.failProvider())));
        assertUncertain(run(ScriptedExecutionPort.script(ScriptedExecutionPort.failTimeout())));
        assertUncertain(run((ExecutionPort) request -> {
            throw new IllegalStateException("untyped port failure");
        }));
        assertUncertain(run(() -> stopped(ExecutionOutcome.Status.PROVIDER_FAILED, "PROVIDER_ERROR", true, null)));
    }

    @Test
    void code5_anAccountingRecordFailure_reportsTheResultAsUnknown() throws IOException {
        EaiocCliTest.Result r = run(() -> stopped(ExecutionOutcome.Status.FAILED_CLOSED, "ACCOUNTING_RECORD_FAILED",
            true, Classification.NON_RETRYABLE));
        assertUncertain(r);
        assertThat(r.err()).contains("result_received=unknown", "provider_finish_reason=unknown",
            "ledger_entry=none", "usage_and_cost=NOT_MEASURED");
    }

    @Test
    void code5_anyUnexpectedThrowableFromExecutionOnward() throws IOException {
        for (Supplier<ExecutionOutcome> failing : List.<Supplier<ExecutionOutcome>>of(
                () -> {
                    throw new IllegalStateException("secret internal detail");
                },
                () -> {
                    throw new OutOfMemoryError("secret internal detail");
                },
                () -> null)) {
            EaiocCliTest.Result r = run(failing);
            assertUncertain(r);
            assertThat(r.err()).contains("request_id=").doesNotContain("secret internal detail");
        }
        EaiocCliTest.TestBackend closeFails = new EaiocCliTest.TestBackend(answering("done"));
        closeFails.wrap = session -> new EaiocCli.Session() {
            @Override
            public ExecutionOutcome execute(ExecutionCommand command) {
                return session.execute(command);
            }

            @Override
            public void close() {
                session.close();
                throw new IllegalStateException("close failed");
            }
        };
        assertUncertain(EaiocCliTest.invoke(closeFails, "hello", args(dir, "--run")));
    }

    @Test
    void code5_aResponseThatCannotBeEncodedAsUtf8_isNotWritten() throws IOException {
        assertUncertain(run(answering("broken \uD800 surrogate")));
    }

    // ---- 6 --------------------------------------------------------------------------------------

    @Test
    void code6_everyNonStopFinishReason_isWithheld() throws IOException {
        for (FinishReason reason : List.of(FinishReason.CONTENT_FILTER, FinishReason.ERROR, FinishReason.TOOL_CALLS,
                FinishReason.MAX_TOKENS)) {
            EaiocCliTest.Result r = run(ScriptedExecutionPort.script(new ScriptedExecutionPort.Respond(
                "WITHHELD-TEXT", reason, new ExecutionUsage(5, 2, 0L, 0L), 3L, null, 0L, 0L)));
            assertWithheld(r, 6);
            // the central layer still reports its lifecycle as COMPLETED: that is not acceptance
            assertThat(r.err()).contains("central_status=COMPLETED", "provider_finish_reason=" + reason,
                "response_disposition=WITHHELD");
        }
        assertWithheld(run(() -> completed(null, false)), 6);
    }

    @Test
    void code6_truncationRecordsWhichMechanism() throws IOException {
        assertThat(run(() -> completed(FinishReason.MAX_TOKENS, false)).err())
            .contains("response truncated: provider token limit");
        assertThat(run(() -> completed(FinishReason.STOP, true)).err())
            .contains("response truncated: output controls");
        EaiocCliTest.Result both = run(() -> completed(FinishReason.MAX_TOKENS, true));
        assertWithheld(both, 6);
        assertThat(both.err()).contains("response truncated: provider token limit and output controls");
    }

    @Test
    void code6_theRealOutputControlsShortenAStopResponse_andItIsWithheld() throws IOException {
        String[] args = args(dir, "--run");
        CliConfigurationTest.file(dir, "run.properties",
            CliConfigurationTest.with(CliConfigurationTest.runValues(), "maxOutputTokens", "3"));
        EaiocCliTest.Result r = EaiocCliTest.invoke(
            new EaiocCliTest.TestBackend(answering("WITHHELD-TEXT ".repeat(40))), "hello", args);
        assertWithheld(r, 6);
        assertThat(r.err()).contains("provider_finish_reason=STOP", "response truncated: output controls");
    }

    @Test
    void code6_outputRejected() throws IOException {
        EaiocCliTest.Result r = run(() -> stopped(ExecutionOutcome.Status.OUTPUT_REJECTED, "OUTPUT_CONTROLS_FAILED",
            true, null));
        assertWithheld(r, 6);
        assertThat(r.err()).contains("OUTPUT_REJECTED", "A rerun is a new execution and may bill again");
    }

    private static final String BLANK_DETAIL = "response_detail=response text is empty or whitespace-only";

    @Test
    void code6_aStopResponseWithNoUsableText_isWithheld_afterExactlyOneCall() throws IOException {
        for (String blank : List.of("", " ", "     ", "\t", "\t\t\t", "\n", "\r", "\r\n\r\n", " \t\r\n \n\t ", "\u3000", "\u2028")) {
            ScriptedExecutionPort port = answering(blank);
            EaiocCliTest.Result r = run(port);
            assertWithheld(r, 6);
            assertThat(r.err()).contains(BLANK_DETAIL, "response_disposition=WITHHELD",
                "A rerun is a new execution and may bill again").doesNotContain("\t");
            // the lifecycle and the accounting say what happened: the provider ran and was recorded
            assertThat(r.err()).contains("central_status=COMPLETED", "provider_invoked=true", "result_received=true",
                "provider_finish_reason=STOP", "ledger_entry=recorded", "ledger_verified=false",
                "savings=NOT_MEASURED");
            assertThat(port.callCount()).isEqualTo(1);
        }
    }

    @Test
    void aWithheldBlankResponse_leavesTheSameAccountingRecordAsAnAcceptedOne() throws IOException {
        EaiocCliTest.Result accepted = run(answering("usable"));
        EaiocCliTest.Result withheld = run(answering(""));
        assertThat(accepted.code()).isZero();
        assertThat(withheld.code()).isEqualTo(6);
        assertThat(accountingFields(withheld)).isNotEmpty().isEqualTo(accountingFields(accepted));
    }

    /**
     * The report's accounting section. A measurement keeps its name and whether it has a value; its number
     * may differ (timings, local estimates). Every other line is kept whole.
     */
    private static List<String> accountingFields(EaiocCliTest.Result r) {
        return r.err().lines().dropWhile(l -> !l.equals("accounting")).takeWhile(l -> !l.equals("limitations"))
            .map(l -> l.strip().startsWith("measurement ")
                ? l.strip().split("=", 2)[0] + (l.endsWith("NOT_MEASURED") ? " NOT_MEASURED" : " measured")
                : l.strip())
            .toList();
    }

    @Test
    void code0_usableTextIsWrittenExactly_surroundingWhitespaceIncluded() throws IOException {
        for (String usable : List.of("x", "0", ".", "  \t answer \r\n\r\n", "\n\nfirst\n\n  second  \n")) {
            ScriptedExecutionPort port = answering(usable);
            EaiocCliTest.Result r = run(port);
            assertThat(r.code()).as(r.err()).isZero();
            assertThat(r.out()).isEqualTo(usable);
            assertThat(r.err()).contains("response_disposition=ACCEPTED_AND_WRITTEN");
            assertThat(port.callCount()).isEqualTo(1);
        }
    }

    /** Pins the defined boundary: "whitespace-only" is Java {@code String.isBlank()}, nothing wider. */
    @Test
    void code0_charactersJavaDoesNotCountAsWhitespaceAreNotBlank() throws IOException {
        for (String notBlank : List.of("\u00a0", "\u2007", "\u202f", "\u200b", "\ufeff", String.valueOf((char) 0x85))) {
            EaiocCliTest.Result r = run(answering(notBlank));
            assertThat(r.code()).as(r.err()).isZero();
            assertThat(r.out()).isEqualTo(notBlank);
        }
    }

    @Test
    void aBlankResponse_doesNotChangeWhatOtherFinishReasonsOrTruncationReport() throws IOException {
        for (FinishReason reason : List.of(FinishReason.CONTENT_FILTER, FinishReason.ERROR, FinishReason.TOOL_CALLS)) {
            EaiocCliTest.Result r = run(ScriptedExecutionPort.script(new ScriptedExecutionPort.Respond(
                "  ", reason, new ExecutionUsage(5, 0, 0L, 0L), 3L, null, 0L, 0L)));
            assertWithheld(r, 6);
            assertThat(r.err()).contains("response_detail=finish reason is not STOP: " + reason);
        }
        EaiocCliTest.Result limit = run(ScriptedExecutionPort.script(new ScriptedExecutionPort.Respond(
            "", FinishReason.MAX_TOKENS, new ExecutionUsage(5, 0, 0L, 0L), 3L, null, 0L, 0L)));
        assertThat(limit.err()).contains("response_detail=response truncated: provider token limit");

        EaiocCliTest.Result controls = run(() -> blankCompleted(FinishReason.STOP, true));
        assertWithheld(controls, 6);
        assertThat(controls.err()).contains("response_detail=response truncated: output controls");
        EaiocCliTest.Result noReason = run(() -> blankCompleted(null, false));
        assertWithheld(noReason, 6);
        assertThat(noReason.err()).contains("response_detail=finish reason is not STOP: none");
    }

    private static ExecutionOutcome blankCompleted(FinishReason reason, boolean truncated) {
        return new ExecutionOutcome(ExecutionOutcome.Status.COMPLETED, "r", "t", List.of(), List.of(),
            new ValidatedOutput("  ", truncated, 1), null, null, true, reason);
    }

    // ---- 7 --------------------------------------------------------------------------------------

    @Test
    void code7_noProviderPort_throughTheRealLayer() throws IOException {
        EaiocCliTest.Result r = run((ExecutionPort) null);
        assertWithheld(r, 7);
        assertThat(r.err()).contains("NO_PROVIDER", "This invocation made no provider call.");
    }

    @Test
    void code7_failedClosedBeforeTheProvider_andEverySelectionFailure() throws IOException {
        assertWithheld(run(() -> stopped(ExecutionOutcome.Status.FAILED_CLOSED, "PRE_EXECUTION_GATE_FAILED",
            false, null)), 7);
        for (ProviderSelectionException.Reason reason : ProviderSelectionException.Reason.values()) {
            EaiocCli.Backend backend = new EaiocCli.Backend() {
                @Override
                public void checkRegistration(String providerId) {
                }

                @Override
                public EaiocCli.Session open(CliConfiguration.Settings settings) {
                    // as the application context wraps a failing provider bean
                    throw new IllegalStateException("wrapper", new ProviderSelectionException(reason));
                }
            };
            EaiocCliTest.Result r = EaiocCliTest.invoke(backend, "hello", args(dir, "--run"));
            assertWithheld(r, 7);
            assertThat(r.err()).contains(reason.name()).doesNotContain("wrapper");
        }
    }

    // ---- precedence -----------------------------------------------------------------------------

    @Test
    void anAccountingFailureOutranksEveryOtherClassification() {
        for (ExecutionOutcome.Status status : ExecutionOutcome.Status.values()) {
            if (status != ExecutionOutcome.Status.COMPLETED) {
                assertThat(CliReport.classify(stopped(status, "ACCOUNTING_RECORD_FAILED", true,
                    Classification.DEFINITELY_NOT_EXECUTED)).exitCode()).isEqualTo(5);
            }
        }
    }
}
