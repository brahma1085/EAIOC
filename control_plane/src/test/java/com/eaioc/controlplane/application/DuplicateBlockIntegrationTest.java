package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.ExecutionTestSupport.command;
import static com.eaioc.controlplane.application.ExecutionTestSupport.constrained;
import static com.eaioc.controlplane.application.ExecutionTestSupport.fullyReported;
import static com.eaioc.controlplane.application.ExecutionTestSupport.policy;
import static com.eaioc.controlplane.application.ExecutionTestSupport.request;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.JTokkitTokenCounter;
import com.eaioc.controlplane.prompt_assembler.DuplicateBlockDecision;
import com.eaioc.controlplane.prompt_assembler.DuplicateBlockDecisionSink;
import com.eaioc.controlplane.prompt_assembler.DuplicateBlockEliminator;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

/**
 * TECH-004 interim stage through the REAL production composition root and central execution layer: default
 * configuration does not optimize, explicit opt-in does, the security instruction and the execution
 * boundaries are unchanged, and an optimization failure never rejects an authorized request. Only the
 * labelled stand-ins of {@link ExecutionTestSupport} are substituted; no provider, no key, no live call.
 */
class DuplicateBlockIntegrationTest {

    private static final String PROPERTY = "eaioc.optimization.duplicate-block-elimination.enabled";
    private static final String BLOCK = "java.lang.IllegalStateException: connection pool exhausted while "
        + "acquiring a connection for tenant-a (waited 30000 ms)";
    private static final String USER = BLOCK + "\n\nwhat is two plus two?\n\n" + BLOCK;

    private static AnnotationConfigApplicationContext start(ScriptedExecutionPort port, String propertyValue) {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext();
        if (propertyValue != null) {
            ctx.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(PROPERTY, propertyValue)));
        }
        ExecutionTestSupport.register(ctx, ExecutionTestSupport.Stand.full(port));
        ctx.refresh();
        return ctx;
    }

    private static int count(String haystack, String needle) {
        int n = 0;
        for (int i = haystack.indexOf(needle); i >= 0; i = haystack.indexOf(needle, i + needle.length())) {
            n++;
        }
        return n;
    }

    private static ExecutionOutcome run(AnnotationConfigApplicationContext c) {
        ControlPlaneRequest req = request("req-dd-int", "tenant-a", USER, constrained());
        return c.getBean(CentralExecutionLayer.class).execute(command(req, policy("tenant-a")));
    }

    @Test
    void defaultConfiguration_doesNotOptimize_theProviderReceivesBothCopies() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = start(port, null)) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals(2, count(port.receivedRequests().get(0).promptContent(), BLOCK));
        }
    }

    @Test
    void explicitFalse_doesNotOptimize() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = start(port, "false")) {
            run(c);
            assertEquals(2, count(port.receivedRequests().get(0).promptContent(), BLOCK));
        }
    }

    @Test
    void explicitOptIn_optimizesTheUserInput_andKeepsTheSecurityInstructionVerbatim() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        try (AnnotationConfigApplicationContext c = start(port, "true")) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            String prompt = port.receivedRequests().get(0).promptContent();
            assertEquals(1, count(prompt, BLOCK), "the duplicate is removed from the user input");
            assertTrue(prompt.contains("what is two plus two?"));
            assertEquals(1, count(prompt, ExecutionTestSupport.SECURITY_INSTRUCTION),
                "the security-classified instruction reaches the provider exactly once, verbatim");
            assertEquals(1, port.callCount());
        }
    }

    @Test
    void optIn_publishesAnInspectableDecision_withTheSanitizersTokenizer() {
        List<DuplicateBlockDecision> decisions = new java.util.concurrent.CopyOnWriteArrayList<>();
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        AnnotationConfigApplicationContext c = new AnnotationConfigApplicationContext();
        c.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(PROPERTY, "true")));
        ExecutionTestSupport.register(c, ExecutionTestSupport.Stand.full(port));
        c.registerBean("decisionSink", DuplicateBlockDecisionSink.class, () -> decisions::add);
        c.refresh();
        try (c) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals(1, decisions.size());
            DuplicateBlockDecision d = decisions.get(0);
            assertEquals(DuplicateBlockDecision.Status.APPLIED, d.status());
            assertEquals(USER, d.originalText(), "the original input is recoverable from the decision");
            assertEquals("tenant-a", d.tenantId());
            assertEquals("req-dd-int", d.requestId());
            assertEquals(new JTokkitTokenCounter().identity(), d.counter());
            assertTrue(d.tokensSaved() > 0);
            assertEquals(1, count(d.appliedText(), BLOCK));
        }
    }

    @Test
    void anOptimizationFailure_doesNotRejectTheAuthorizedExecution_andTheOriginalIsSent() {
        ScriptedExecutionPort port = ScriptedExecutionPort.script(fullyReported("four", 30, 5));
        AnnotationConfigApplicationContext c = new AnnotationConfigApplicationContext();
        ExecutionTestSupport.register(c, ExecutionTestSupport.Stand.full(port));
        DuplicateBlockEliminator broken = new DuplicateBlockEliminator() {
            @Override
            public Result apply(String userText, List<String> protectedTexts) {
                throw new IllegalStateException("defect");
            }
        };
        c.registerBean("failingAssembler", PromptAssembler.class,
            () -> new PromptAssembler(broken, new JTokkitTokenCounter()), bd -> bd.setPrimary(true));
        c.refresh();
        try (c) {
            ExecutionOutcome o = run(c);

            assertEquals(ExecutionOutcome.Status.COMPLETED, o.status(), o.toString());
            assertEquals(2, count(port.receivedRequests().get(0).promptContent(), BLOCK),
                "fail-open: the original, unoptimized input is sent");
        }
    }
}
