package com.eaioc.controlplane.providers.adapters;

import static com.eaioc.controlplane.providers.adapters.ExecutionFixtures.SECRET_HINT;
import static com.eaioc.controlplane.providers.adapters.ExecutionFixtures.SECRET_PROMPT;
import static com.eaioc.controlplane.providers.adapters.ExecutionFixtures.SECRET_RESPONSE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.providers.adapters.ExecutionResult.FinishReason;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Value-type behavior of the port's request, usage and result: validation, nullable preservation,
 * redaction, opaque hints, and the exact member sets that keep the port minimal and justified from
 * {@code interfaces.md} §7.2 (the registered row's member lists are exhaustive).
 */
class ExecutionTypesTest {

    private static ExecutionRequest requestWith(
            String requestId, String tenantId, String modelId, String providerId, String prompt,
            Integer maxOutputTokens, int timeoutMs, String costTrackingId, Map<String, Object> hints) {
        return new ExecutionRequest(
            requestId, tenantId, modelId, providerId, prompt, maxOutputTokens, timeoutMs, costTrackingId, hints);
    }

    private static List<String> componentNames(Class<?> record) {
        return Arrays.stream(record.getRecordComponents()).map(RecordComponent::getName).toList();
    }

    // ----- ExecutionRequest ------------------------------------------------------------------

    @Test
    void request_membersAreExactlyTheRowsList_nothingMore() {
        assertThat(componentNames(ExecutionRequest.class)).containsExactly(
            "requestId", "tenantId", "modelId", "providerId", "promptContent",
            "maxOutputTokens", "timeoutMs", "costTrackingId", "providerHints");
    }

    @Test
    void request_aNullOrBlankTenant_isRejectedAndNeverDefaulted() {
        for (String bad : new String[] {null, "", "   ", "\t"}) {
            assertThatThrownBy(() -> requestWith("r", bad, "m", "p", "prompt", 10, 1000, "c", Map.of()))
                .isInstanceOf(MissingTenantIdException.class);
        }
    }

    @Test
    void request_everyOtherIdentifierMustBeNonBlank() {
        assertThatThrownBy(() -> requestWith(null, "t", "m", "p", "x", 10, 1000, "c", Map.of()))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("requestId");
        assertThatThrownBy(() -> requestWith("r", "t", " ", "p", "x", 10, 1000, "c", Map.of()))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("modelId");
        assertThatThrownBy(() -> requestWith("r", "t", "m", "", "x", 10, 1000, "c", Map.of()))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("providerId");
        assertThatThrownBy(() -> requestWith("r", "t", "m", "p", "x", 10, 1000, null, Map.of()))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("costTrackingId");
        assertThatThrownBy(() -> requestWith("r", "t", "m", "p", "  ", 10, 1000, "c", Map.of()))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("promptContent");
        assertThatThrownBy(() -> requestWith("r", "t", "m", "p", null, 10, 1000, "c", Map.of()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void request_maxOutputTokens_isNullableAndNeverDefaulted_butMustBePositiveWhenPresent() {
        ExecutionRequest unconstrained = requestWith("r", "t", "m", "p", "x", null, 1000, "c", Map.of());
        assertThat(unconstrained.maxOutputTokens()).isNull();

        assertThat(requestWith("r", "t", "m", "p", "x", 1, 1000, "c", Map.of()).maxOutputTokens()).isEqualTo(1);
        assertThatThrownBy(() -> requestWith("r", "t", "m", "p", "x", 0, 1000, "c", Map.of()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> requestWith("r", "t", "m", "p", "x", -5, 1000, "c", Map.of()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void request_timeoutMustBePositive() {
        assertThatThrownBy(() -> requestWith("r", "t", "m", "p", "x", 10, 0, "c", Map.of()))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("timeoutMs");
        assertThatThrownBy(() -> requestWith("r", "t", "m", "p", "x", 10, -1, "c", Map.of()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThat(requestWith("r", "t", "m", "p", "x", 10, 1, "c", Map.of()).timeoutMs()).isEqualTo(1);
    }

    @Test
    void request_providerHints_areOpaque_copiedAndImmutable() {
        Map<String, Object> source = new HashMap<>();
        source.put("k", "v");
        ExecutionRequest request = requestWith("r", "t", "m", "p", "x", 10, 1000, "c", source);

        source.put("later", "added");
        assertThat(request.providerHints()).containsOnlyKeys("k");
        assertThatThrownBy(() -> request.providerHints().put("x", "y"))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void request_providerHints_mustBeSuppliedAndHoldNoNulls() {
        assertThatThrownBy(() -> requestWith("r", "t", "m", "p", "x", 10, 1000, "c", null))
            .isInstanceOf(NullPointerException.class);
        Map<String, Object> withNull = new HashMap<>();
        withNull.put("k", null);
        assertThatThrownBy(() -> requestWith("r", "t", "m", "p", "x", 10, 1000, "c", withNull))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void request_toString_neverPrintsPromptContentOrHintValues_butKeepsIdentifiers() {
        String text = ExecutionFixtures.request().toString();

        assertThat(text).doesNotContain(SECRET_PROMPT).doesNotContain(SECRET_HINT);
        assertThat(text).contains("redacted").contains("tenant-a").contains("request-1");
    }

    // ----- ExecutionUsage --------------------------------------------------------------------

    @Test
    void usage_membersAreExactlyTheFive_inputAndOutputArePrimitives_countsNullable_inclusionNever() throws Exception {
        assertThat(componentNames(ExecutionUsage.class))
            .containsExactly("inputTokens", "outputTokens", "cachedInputTokens", "reasoningTokens",
                "reasoningInclusion"); // the fifth member: REM-P0.6.C-06
        // nullability exactly as interfaces.md §7.2 LLMUsage declares: input/output are non-nullable integers
        assertThat(ExecutionUsage.class.getDeclaredField("inputTokens").getType()).isEqualTo(long.class);
        assertThat(ExecutionUsage.class.getDeclaredField("outputTokens").getType()).isEqualTo(long.class);
        assertThat(ExecutionUsage.class.getDeclaredField("cachedInputTokens").getType()).isEqualTo(Long.class);
        assertThat(ExecutionUsage.class.getDeclaredField("reasoningTokens").getType()).isEqualTo(Long.class);
        assertThat(ExecutionUsage.class.getDeclaredField("reasoningInclusion").getType())
            .isEqualTo(ExecutionUsage.ReasoningInclusion.class);
        assertThat(ExecutionUsage.ReasoningInclusion.values()).containsExactly(
            ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT, ExecutionUsage.ReasoningInclusion.UNKNOWN);
    }

    @Test
    void usage_theFourArgumentConstructorDeclaresUnknownInclusion_andInclusionIsNeverNull() {
        ExecutionUsage four = new ExecutionUsage(10, 20, 0L, 5L);

        assertThat(four.reasoningInclusion()).isEqualTo(ExecutionUsage.ReasoningInclusion.UNKNOWN);
        assertThat(four).isEqualTo(
            new ExecutionUsage(10, 20, 0L, 5L, ExecutionUsage.ReasoningInclusion.UNKNOWN));
        assertThatThrownBy(() -> new ExecutionUsage(10, 20, 0L, 5L, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void usage_nullMembersStayNull_andAMeasuredZeroStaysZero() {
        ExecutionUsage absent = new ExecutionUsage(10, 20, null, null);
        ExecutionUsage zero = new ExecutionUsage(10, 20, 0L, 0L);

        assertThat(absent.cachedInputTokens()).isNull();
        assertThat(absent.reasoningTokens()).isNull();
        assertThat(zero.cachedInputTokens()).isEqualTo(0L);
        assertThat(zero.reasoningTokens()).isEqualTo(0L);
        assertThat(absent).isNotEqualTo(zero);
    }

    @Test
    void usage_valuesMustNotBeNegative() {
        assertThatThrownBy(() -> new ExecutionUsage(-1, 0, null, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionUsage(0, -1, null, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionUsage(0, 0, -1L, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionUsage(0, 0, null, -1L)).isInstanceOf(IllegalArgumentException.class);
        assertThat(new ExecutionUsage(0, 0, null, null).inputTokens()).isZero(); // a measured zero is legitimate
    }

    // ----- ExecutionResult -------------------------------------------------------------------

    @Test
    void result_membersAreExactlyTheRowsList_andCarryNoCostPricingOrCurrency() {
        List<String> names = componentNames(ExecutionResult.class);

        assertThat(names).containsExactly(
            "requestId", "providerId", "modelId", "content", "finishReason", "usage",
            "latencyMs", "timeToFirstTokenMs", "cacheReadTokens", "cacheWriteTokens");
        assertThat(names).noneMatch(n -> n.toLowerCase().contains("cost")
            || n.toLowerCase().contains("price") || n.toLowerCase().contains("pricing")
            || n.toLowerCase().contains("currency"));
    }

    @Test
    void result_finishReason_isTheClosedSection72Enum() {
        assertThat(FinishReason.values()).extracting(Enum::name)
            .containsExactly("STOP", "MAX_TOKENS", "TOOL_CALLS", "CONTENT_FILTER", "ERROR");
    }

    @Test
    void result_contentMayBeEmptyButNeverNull() {
        ExecutionUsage usage = new ExecutionUsage(1, 0, null, null);
        ExecutionResult empty = new ExecutionResult("r", "p", "m", "", FinishReason.STOP, usage, 1L, null, null, null);

        assertThat(empty.content()).isEmpty();
        assertThatThrownBy(() -> new ExecutionResult("r", "p", "m", null, FinishReason.STOP, usage, 1L, null, null, null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void result_requiredMembersAreValidated() {
        ExecutionUsage usage = new ExecutionUsage(1, 1, null, null);
        assertThatThrownBy(() -> new ExecutionResult(" ", "p", "m", "c", FinishReason.STOP, usage, 1L, null, null, null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionResult("r", "", "m", "c", FinishReason.STOP, usage, 1L, null, null, null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionResult("r", "p", null, "c", FinishReason.STOP, usage, 1L, null, null, null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionResult("r", "p", "m", "c", null, usage, 1L, null, null, null))
            .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ExecutionResult("r", "p", "m", "c", FinishReason.STOP, null, 1L, null, null, null))
            .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ExecutionResult("r", "p", "m", "c", FinishReason.STOP, usage, -1L, null, null, null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void result_nullableMembersAreNullableAndNonNegativeWhenPresent() {
        ExecutionUsage usage = new ExecutionUsage(1, 1, null, null);
        ExecutionResult absent = new ExecutionResult("r", "p", "m", "c", FinishReason.STOP, usage, 1L, null, null, null);
        assertThat(absent.timeToFirstTokenMs()).isNull();
        assertThat(absent.cacheReadTokens()).isNull();
        assertThat(absent.cacheWriteTokens()).isNull();

        assertThatThrownBy(() -> new ExecutionResult("r", "p", "m", "c", FinishReason.STOP, usage, 1L, -1L, null, null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionResult("r", "p", "m", "c", FinishReason.STOP, usage, 1L, null, -1L, null))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ExecutionResult("r", "p", "m", "c", FinishReason.STOP, usage, 1L, null, null, -1L))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void result_toString_neverPrintsContent() {
        ExecutionResult result = new ExecutionResult(
            "r", "p", "m", SECRET_RESPONSE, FinishReason.STOP, new ExecutionUsage(1, 1, null, null),
            1L, null, null, null);

        assertThat(result.toString()).doesNotContain(SECRET_RESPONSE).contains("redacted");
    }
}
