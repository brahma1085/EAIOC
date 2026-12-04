package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.EaiocCliTest.answering;
import static com.eaioc.controlplane.application.EaiocCliTest.args;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Stream separation, write ordering and the two write failures of exit code 5. */
class CliStreamTest {

    @TempDir
    Path dir;

    /** Appends to a shared journal, tagged by stream, so the order across streams is visible. */
    private static final class Tagged extends OutputStream {
        private final StringBuilder journal;
        private final char tag;
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        Tagged(StringBuilder journal, char tag) {
            this.journal = journal;
            this.tag = tag;
        }

        @Override
        public void write(int b) {
            journal.append(tag);
            bytes.write(b);
        }
    }

    /** Accepts {@code limit} bytes and then fails, like a closed pipe or a full disk. */
    private static final class Failing extends OutputStream {
        private final int limit;
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        Failing(int limit) {
            this.limit = limit;
        }

        @Override
        public void write(int b) throws IOException {
            if (bytes.size() >= limit) {
                throw new IOException("closed");
            }
            bytes.write(b);
        }
    }

    private int run(OutputStream out, OutputStream err, String response, String... args) {
        return EaiocCli.run(args, new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)),
            new PrintStream(out, false), new PrintStream(err, false),
            new EaiocCliTest.TestBackend(answering(response)));
    }

    @Test
    void standardOutputHoldsExactlyTheResponseBytes_writtenBeforeTheReport() throws IOException {
        String response = "  ünï 世界\r\n{\"a\":1}\n\n";
        StringBuilder journal = new StringBuilder();
        Tagged out = new Tagged(journal, 'o');
        Tagged err = new Tagged(journal, 'e');
        assertThat(run(out, err, response, args(dir, "--run"))).isZero();
        assertThat(out.bytes.toByteArray()).isEqualTo(response.getBytes(StandardCharsets.UTF_8));
        assertThat(journal.indexOf("e")).isGreaterThan(journal.lastIndexOf("o"));
    }

    @Test
    void aFailedResponseWriteExitsFive_andTheReportNeverClaimsAcceptance() throws IOException {
        Failing out = new Failing(4);
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        assertThat(run(out, err, "a response longer than four bytes", args(dir, "--run"))).isEqualTo(5);
        String report = err.toString(StandardCharsets.UTF_8);
        assertThat(report).contains("partial text", "not an accepted result", "response_disposition=UNKNOWN",
            "OUTCOME UNKNOWN");
        assertThat(report).doesNotContain("ACCEPTED_AND_WRITTEN").doesNotContain("exit_code=0");
        assertThat(report.strip()).endsWith("exit_code=5");
    }

    @Test
    void aFailedReportWriteExitsFive_andACutReportNeverClaimsSuccess() throws IOException {
        for (int limit : new int[] {0, 40, 400}) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Failing err = new Failing(limit);
            assertThat(run(out, err, "complete response", args(dir, "--run"))).as("limit " + limit).isEqualTo(5);
            // the response was already written in full: only the exit code says it is not accepted
            assertThat(out.toString(StandardCharsets.UTF_8)).isEqualTo("complete response");
            assertThat(err.bytes.toString(StandardCharsets.UTF_8))
                .doesNotContain("ACCEPTED_AND_WRITTEN").doesNotContain("exit_code=0");
        }
    }

    @Test
    void whenNothingWasExecuted_aDiagnosticWriteFailureDoesNotTurnIntoAnUncertainOutcome() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertThat(run(out, new Failing(0), "never", "--run")).isEqualTo(2);
        assertThat(run(out, new Failing(0), "never", "--help")).isEqualTo(1);
        assertThat(run(out, new Failing(0), "never", args(dir, "--validate"))).isEqualTo(1);
        assertThat(out.size()).isZero();
    }
}
