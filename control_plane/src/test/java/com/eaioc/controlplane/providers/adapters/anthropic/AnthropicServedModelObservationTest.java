package com.eaioc.controlplane.providers.adapters.anthropic;

import static org.assertj.core.api.Assertions.assertThat;

import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicMessagesExecutionPort.Observation;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Operator-authorized bounded remediation, provider-served-model observability: the response's {@code model}
 * is surfaced on the {@link Observation} as evidence only. {@link ExecutionResult#modelId()} stays the
 * <em>requested</em> id (it is the pricing key downstream), so nothing in accounting can change. Offline only.
 */
class AnthropicServedModelObservationTest {

    private static final String REQUESTED = "model-x";
    private static final AnthropicConfig CFG =
        new AnthropicConfig(URI.create("https://api.example.test"), "sk-test-FAKE-KEY-0123456789", "2023-06-01", 256, 1000);

    /** A valid response whose {@code model} member is the given raw JSON fragment (null = member omitted). */
    private static String body(String modelMember) {
        return "{" + (modelMember == null ? "" : "\"model\":" + modelMember + ",")
            + "\"content\":[{\"type\":\"text\",\"text\":\"hello\"}],\"stop_reason\":\"end_turn\","
            + "\"usage\":{\"input_tokens\":4,\"output_tokens\":2}}";
    }

    private static ExecutionRequest request() {
        return new ExecutionRequest("req-1", "tenant-a", REQUESTED, "anthropic", "prompt", 100, 2000, "req-1", Map.of());
    }

    private static Observation observeSuccess(String modelMember, ExecutionResult[] resultOut) {
        List<Observation> seen = new ArrayList<>();
        AnthropicMessagesExecutionPort port = new AnthropicMessagesExecutionPort(CFG,
            (u, h, b, t) -> new HttpTransport.Response(200, body(modelMember)), seen::add);
        resultOut[0] = port.invoke(request());
        assertThat(seen).hasSize(1);
        return seen.get(0);
    }

    @Test
    void echoedModelDifferentFromRequested_isCapturedAsEvidence_andResultKeepsTheRequestedId() {
        ExecutionResult[] r = new ExecutionResult[1];
        Observation o = observeSuccess("\"claude-dated-20250101\"", r);

        assertThat(o.providerServedModel()).isEqualTo("claude-dated-20250101");
        assertThat(o.providerServedModel()).isNotEqualTo(REQUESTED);
        // the pricing/accounting key is untouched: still the requested id, never the echoed one
        assertThat(r[0].modelId()).isEqualTo(REQUESTED);
    }

    @Test
    void echoedModelEqualToRequested_isCapturedAsIs() {
        ExecutionResult[] r = new ExecutionResult[1];
        assertThat(observeSuccess("\"model-x\"", r).providerServedModel()).isEqualTo("model-x");
        assertThat(r[0].modelId()).isEqualTo(REQUESTED);
    }

    @Test
    void missingNullNonStringBlankAndMalformedModel_areNotCaptured_andNeverChangeTheResult() {
        String[] unusable = {
            null,                      // member omitted
            "null",                    // JSON null
            "123",                     // number
            "true",                    // boolean
            "[\"claude-a\"]",          // array
            "{\"id\":\"claude-a\"}",   // object
            "\"\"",                    // empty
            "\"   \"",                 // blank
            "\"has space\"",           // not a plain identifier
            "\"line1\\nline2\"",       // control character
            "\"<script>x</script>\"",  // markup characters
            "\"" + "a".repeat(129) + "\""  // over the identifier length bound
        };
        for (String fragment : unusable) {
            ExecutionResult[] r = new ExecutionResult[1];
            Observation o = observeSuccess(fragment, r);
            assertThat(o.providerServedModel()).as("model=%s", fragment).isNull();
            assertThat(o.outcome()).as("model=%s", fragment).isEqualTo("SUCCESS");
            assertThat(r[0].modelId()).as("model=%s", fragment).isEqualTo(REQUESTED);
            assertThat(r[0].content()).as("model=%s", fragment).isEqualTo("hello");
        }
    }

    @Test
    void servedModelIsPresentOnlyOnSuccess_notOnFailureOutcomes() {
        List<Observation> seen = new ArrayList<>();
        AnthropicMessagesExecutionPort port = new AnthropicMessagesExecutionPort(CFG,
            (u, h, b, t) -> new HttpTransport.Response(500, body("\"claude-dated-20250101\"")), seen::add);
        try {
            port.invoke(request());
        } catch (RuntimeException expected) {
            // typed provider failure
        }
        assertThat(seen).hasSize(1);
        assertThat(seen.get(0).outcome()).isEqualTo("HTTP_ERROR");
        assertThat(seen.get(0).providerServedModel()).isNull();
    }

    @Test
    void anObserverThatThrows_stillNeverChangesTheResult() {
        AnthropicMessagesExecutionPort port = new AnthropicMessagesExecutionPort(CFG,
            (u, h, b, t) -> new HttpTransport.Response(200, body("\"claude-dated-20250101\"")),
            o -> {
                throw new IllegalStateException("observer defect");
            });
        ExecutionResult r = port.invoke(request());
        assertThat(r.modelId()).isEqualTo(REQUESTED);
        assertThat(r.content()).isEqualTo("hello");
    }

    @Test
    void theObservationNeverCarriesResponseContentOrCredentials() {
        ExecutionResult[] r = new ExecutionResult[1];
        String text = observeSuccess("\"claude-dated-20250101\"", r).toString();
        assertThat(text).doesNotContain("hello").doesNotContain("prompt").doesNotContain("sk-test");
    }

    @Test
    void theCompatibilityConstructor_leavesServedModelNull() {
        assertThat(new Observation("SUCCESS", 200, "req_a", "end_turn", 1L, null, null).providerServedModel()).isNull();
    }
}
