package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.EaiocCliTest.args;
import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;

/** A marker prompt, response and secret appear in no log, error or report. */
class CliRedactionTest {

    private static final String PROMPT = "MARKER-PROMPT-7f3a";
    private static final String RESPONSE = "MARKER-RESPONSE-9c1d";
    private static final String SECRET = "sk-test-FAKE-MARKER-SECRET";

    @TempDir
    Path dir;

    private static String capturedLogs(Runnable action) {
        Logger root = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        root.addAppender(appender);
        try {
            action.run();
        } finally {
            root.detachAppender(appender);
        }
        StringBuilder all = new StringBuilder();
        for (ILoggingEvent event : appender.list) {
            all.append(event.getFormattedMessage()).append('\n');
            if (event.getThrowableProxy() != null) {
                all.append(event.getThrowableProxy().getMessage()).append('\n');
            }
        }
        return all.toString();
    }

    private EaiocCliTest.Result[] run(ExecutionPort port, String[] args) {
        EaiocCliTest.Result[] result = new EaiocCliTest.Result[1];
        String logs = capturedLogs(
            () -> result[0] = EaiocCliTest.invoke(new EaiocCliTest.TestBackend(port), PROMPT, args));
        assertThat(logs).doesNotContain(PROMPT, RESPONSE, SECRET);
        assertThat(result[0].err()).doesNotContain(PROMPT, RESPONSE, SECRET);
        return result;
    }

    private String[] argsUnchecked(String mode) {
        try {
            return args(dir, mode);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    @Test
    void anAcceptedResponseGoesOnlyToStandardOutput() throws IOException {
        EaiocCliTest.Result[] r0 = new EaiocCliTest.Result[1];
        String captured = capturedLogs(() -> r0[0] = EaiocCliTest.invoke(
            new EaiocCliTest.TestBackend(EaiocCliTest.answering(RESPONSE)), PROMPT, argsUnchecked("--run")));
        assertThat(captured).contains("CENTRAL_EXECUTION_COMPLETED");   // the capture really sees the logs
        assertThat(captured).doesNotContain(PROMPT, RESPONSE, SECRET);
        EaiocCliTest.Result r = run(EaiocCliTest.answering(RESPONSE), args(dir, "--run"))[0];
        assertThat(r.code()).isZero();
        assertThat(r.out()).isEqualTo(RESPONSE);
    }

    @Test
    void withheldResponsesAndFailuresCarryNoContentOrExceptionText() throws IOException {
        EaiocCliTest.Result filtered = run(ScriptedExecutionPort.script(new ScriptedExecutionPort.Respond(
            RESPONSE, com.eaioc.controlplane.providers.adapters.ExecutionResult.FinishReason.CONTENT_FILTER,
            new ExecutionUsage(1, 1, 0L, 0L), 1L, null, 0L, 0L)), args(dir, "--run"))[0];
        assertThat(filtered.code()).isEqualTo(6);
        assertThat(filtered.out()).isEmpty();
        EaiocCliTest.Result failed = run(request -> {
            throw new IllegalStateException(SECRET + " " + request.promptContent());
        }, args(dir, "--run"))[0];
        assertThat(failed.code()).isEqualTo(5);
        assertThat(failed.out()).isEmpty();
    }

    @Test
    void refusalsEchoNoValueAndNoUnknownKey() throws IOException {
        for (var change : List.of(
                new String[] {SECRET, "value"},
                new String[] {"level", SECRET},
                new String[] {"timeoutMs", SECRET},
                new String[] {"unsupported", SECRET})) {
            String[] args = args(dir, "--run");
            CliConfigurationTest.file(dir, "run.properties",
                CliConfigurationTest.with(CliConfigurationTest.runValues(), change[0], change[1]));
            EaiocCliTest.Result r = run(null, args)[0];
            assertThat(r.code()).isEqualTo(2);
        }
        String[] args = args(dir, "--run", "--" + SECRET);
        assertThat(run(null, args)[0].code()).isEqualTo(2);
    }
}
