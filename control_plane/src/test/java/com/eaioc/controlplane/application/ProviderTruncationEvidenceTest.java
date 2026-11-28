package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.ExecutionTestSupport.command;
import static com.eaioc.controlplane.application.ExecutionTestSupport.constrained;
import static com.eaioc.controlplane.application.ExecutionTestSupport.fullyReported;
import static com.eaioc.controlplane.application.ExecutionTestSupport.policy;
import static com.eaioc.controlplane.application.ExecutionTestSupport.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Regression for the C-04D finding: a provider response that stopped at the output-token limit
 * ({@code stop_reason = max_tokens}, mapped to {@link ExecutionResult.FinishReason#MAX_TOKENS}) used to be
 * indistinguishable, in the execution outcome and the central log line, from a normal completion, because
 * {@link com.eaioc.controlplane.output_controls.OutputController} only reports EAIOC's own truncation.
 * The provider's report is now carried as evidence; the status is deliberately unchanged (no source
 * defines a "provider-truncated is unusable" policy).
 */
class ProviderTruncationEvidenceTest {

    private ListAppender<ILoggingEvent> appender;
    private Logger logger;

    @BeforeEach
    void attach() {
        logger = (Logger) LoggerFactory.getLogger(CentralExecutionLayer.class);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void detach() {
        logger.detachAppender(appender);
    }

    private static ScriptedExecutionPort.Respond maxTokens(String content) {
        return new ScriptedExecutionPort.Respond(content, ExecutionResult.FinishReason.MAX_TOKENS,
            new ExecutionUsage(30L, 64L, 0L, 0L), 25L, null, 0L, 0L);
    }

    private ILoggingEvent completedLine() {
        return appender.list.stream()
            .filter(e -> e.getFormattedMessage().contains("event_type=CENTRAL_EXECUTION_COMPLETED"))
            .reduce((a, b) -> b).orElseThrow();
    }

    @Test
    void providerMaxTokensStop_isCarriedAsEvidence_andIsDistinctFromEaiocOwnTruncation() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(maxTokens("a partial answer"));
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port))) {
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class)
                .execute(command(request("req-mt", "tenant-a", "explain", constrained()), policy("tenant-a")));

            assertEquals(ExecutionResult.FinishReason.MAX_TOKENS, o.providerFinishReason());
            assertTrue(o.providerOutputTruncated());
            // EAIOC's own truncation did not occur: the two signals are independent.
            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), "no new policy: status is unchanged");
            assertFalse(o.output().truncated());
            assertEquals("a partial answer", o.output().content());
        }
    }

    @Test
    void providerMaxTokensStop_isVisibleInTheCentralLogLine_atWarning() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(maxTokens("a partial answer"));
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port))) {
            c.getBean(CentralExecutionLayer.class)
                .execute(command(request("req-mt2", "tenant-a", "explain", constrained()), policy("tenant-a")));

            ILoggingEvent line = completedLine();
            assertEquals(Level.WARN, line.getLevel());
            String text = line.getFormattedMessage();
            assertTrue(text.contains("provider_finish_reason=MAX_TOKENS"), text);
            assertTrue(text.contains("provider_output_truncated=true"), text);
            assertFalse(text.contains("a partial answer"), "never response content");
        }
    }

    @Test
    void normalStop_isNotReportedAsTruncated_andStaysInfo() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port))) {
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class)
                .execute(command(request("req-ok", "tenant-a", "what is two plus two?", constrained()), policy("tenant-a")));

            assertEquals(ExecutionResult.FinishReason.STOP, o.providerFinishReason());
            assertFalse(o.providerOutputTruncated());
            ILoggingEvent line = completedLine();
            assertEquals(Level.INFO, line.getLevel());
            assertTrue(line.getFormattedMessage().contains("provider_finish_reason=STOP"));
            assertTrue(line.getFormattedMessage().contains("provider_output_truncated=false"));
        }
    }

    @Test
    void noProviderResult_hasNoFinishReason_neverDefaultedToANormalStop() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(ScriptedExecutionPort.failProvider());
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port))) {
            ExecutionOutcome o = c.getBean(CentralExecutionLayer.class)
                .execute(command(request("req-pf", "tenant-a", "x", constrained()), policy("tenant-a")));

            assertEquals(ExecutionOutcome.Status.PROVIDER_FAILED, o.status());
            assertNull(o.providerFinishReason());
            assertFalse(o.providerOutputTruncated());
            assertTrue(completedLine().getFormattedMessage().contains("provider_finish_reason=null"));
        }
    }
}
