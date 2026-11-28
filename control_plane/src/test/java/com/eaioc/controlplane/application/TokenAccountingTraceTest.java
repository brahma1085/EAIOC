package com.eaioc.controlplane.application;

import static com.eaioc.controlplane.application.ExecutionTestSupport.SECURITY_INSTRUCTION;
import static com.eaioc.controlplane.application.ExecutionTestSupport.policy;
import static com.eaioc.controlplane.application.ExecutionTestSupport.request;
import static org.assertj.core.api.Assertions.assertThat;

import com.eaioc.controlplane.accounting.measurement.Measurement.Provenance;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.output_controls.OutputSchema;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.SanitizerOutput;
import com.eaioc.controlplane.policy.context_policy.BudgetEnforcementResult;
import com.eaioc.controlplane.prompt_assembler.AssembledPrompt;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicConfig;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicMessagesExecutionPort;
import com.eaioc.controlplane.providers.adapters.anthropic.HttpTransport;
import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.Encoding;
import com.knuddels.jtokkit.api.EncodingType;
import java.net.URI;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * {@code REM-P0.6.C-04C} token-accounting investigation, as executable offline evidence. It reproduces the
 * C-04B situation (real composition root, real adapter, the demo's fixture request, production-default pricing
 * and tokenizer, a declared overhead) against a scripted transport that reports the same provider usage
 * (23 input / 5 output). No network, no credential, no provider.
 *
 * <p>What it establishes (code facts, not a claim about the live run's exact console output):
 * <ul>
 *   <li>the provider-bound text is the security instruction and the user input joined by one newline, sent as
 *       ONE user message with no system field and no EAIOC framing;
 *   <li>the "final token count" the assembler reports is the sanitizer's counted user-input tokens PLUS the
 *       fixture instruction's <em>caller-declared</em> {@code tokenEstimate} (8); nothing counts the
 *       instruction text, the joining newline, message-role framing or provider-side formatting;
 *   <li>the provider's {@code input_tokens} is mapped as reported (no arithmetic, no local value substituted).
 * </ul>
 * What it cannot establish: how the provider's own tokenizer and message framing arrive at 23. That remainder
 * is reported as unexplained, not attributed to a defect.
 */
class TokenAccountingTraceTest {

    private static final String USER = "Reply with the single word: pong";
    private static final Encoding CL100K = Encodings.newDefaultEncodingRegistry().getEncoding(EncodingType.CL100K_BASE);

    private static final String BODY = "{\"content\":[{\"type\":\"text\",\"text\":\"pong\"}],\"stop_reason\":\"end_turn\","
        + "\"usage\":{\"input_tokens\":23,\"output_tokens\":5}}";

    @Test
    void theLocalCountAndTheProviderCount_measureDifferentThings_andTheMappingIsAsReported() {
        AtomicReference<String> sentBody = new AtomicReference<>();
        AtomicReference<AnthropicMessagesExecutionPort.Observation> obs = new AtomicReference<>();
        AnthropicConfig cfg = new AnthropicConfig(URI.create("https://api.example.test"), "sk-test-FAKE", "2023-06-01", 256, 1000);
        AnthropicMessagesExecutionPort adapter = new AnthropicMessagesExecutionPort(cfg, (u, h, b, t) -> {
            sentBody.set(b);
            return new HttpTransport.Response(200, BODY, "req_trace");
        }, obs::set);

        ControlPlaneRequest req = request("req-trace", "demo-tenant", USER, null);
        ExecutionOutcome o;
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(
                new ExecutionTestSupport.Stand(adapter, false, false, 5L))) {
            o = c.getBean(CentralExecutionLayer.class).execute(new ExecutionCommand(
                req, AnthropicMessagesExecutionPort.PROVIDER_ID, "model-x", 5_000, policy("demo-tenant"),
                new OutputSchema(List.of()), null));
        }
        assertThat(o.status()).as(o.toString()).isEqualTo(ExecutionOutcome.Status.COMPLETED);

        // 1. what is sent: one user message carrying instruction + "\n" + user input; no system field.
        String sentPrompt = SECURITY_INSTRUCTION + "\n" + USER;
        String body = sentBody.get();
        assertThat(body).contains("\"role\":\"user\"").doesNotContain("\"system\"");
        assertThat(body).contains("\"content\":\"" + sentPrompt.replace("\n", "\\n") + "\"");

        // 2. what the local figures count.
        SanitizerOutput sanitized = new Sanitizer().sanitize(req);
        AssembledPrompt assembled = new PromptAssembler().assemble(req, sanitized, BudgetEnforcementResult.ok());
        int userTokens = CL100K.countTokens(USER);
        int instructionTokens = CL100K.countTokens(SECURITY_INSTRUCTION);
        int wholeSentPromptTokens = CL100K.countTokens(sentPrompt);
        int declaredInstructionEstimate = 8; // ExecutionTestSupport's InstructionContext tokenEstimate (caller-declared)
        assertThat(sanitized.tokenCountPost()).as("sanitizer counts the user input only").isEqualTo(userTokens);
        assertThat(assembled.finalTokenCount())
            .as("assembler total = counted user input + the DECLARED instruction estimate; the instruction text is never counted")
            .isEqualTo(userTokens + declaredInstructionEstimate);
        // Pinned local evidence (deterministic offline JTokkit CL100K_BASE counts; a vocabulary change would surface here):
        // user 7, instruction 6, instruction+newline+user 14; the assembler's 15 = 7 counted + 8 declared. The provider
        // reported 23 for the same text: 9 more than the local count of the exact sent string, source NOT established
        // here (provider-side tokenizer and message framing are not observable offline).
        assertThat(userTokens).isEqualTo(7);
        assertThat(instructionTokens).isEqualTo(6);
        assertThat(wholeSentPromptTokens).isEqualTo(14);
        assertThat(assembled.finalTokenCount()).isEqualTo(15);

        // 3. the provider figure is mapped exactly as reported (no local substitution, no sum).
        var e = o.producedEntry().entry();
        assertThat(e.actualInputTokens()).isEqualTo(23L);
        assertThat(e.actualOutputTokens()).isEqualTo(5L);
        assertThat(o.producedEntry().fieldProvenance().get("retained.actual_input_tokens")).isEqualTo(Provenance.DIRECTLY_MEASURED);
        assertThat(o.producedEntry().fieldProvenance().get("retained.actual_output_tokens")).isEqualTo(Provenance.DIRECTLY_MEASURED);

        // 4. the observation and the ledger agree on what the provider exchange yielded.
        assertThat(obs.get().httpStatus()).isEqualTo(200);
        assertThat(obs.get().providerRequestId()).isEqualTo("req_trace");
        assertThat(obs.get().providerStopReason()).isEqualTo("end_turn");

        // 5. the local figure is an estimate, not the provider's: the two are different quantities.
        assertThat(assembled.finalTokenCount()).isNotEqualTo((int) e.actualInputTokens());
    }
}
