package com.eaioc.controlplane.providers.adapters;

import static com.eaioc.controlplane.providers.adapters.ExecutionFixtures.SECRET_HINT;
import static com.eaioc.controlplane.providers.adapters.ExecutionFixtures.SECRET_PROMPT;
import static com.eaioc.controlplane.providers.adapters.ExecutionFixtures.SECRET_RESPONSE;
import static com.eaioc.controlplane.providers.adapters.ExecutionFixtures.request;
import static com.eaioc.controlplane.providers.adapters.ExecutionFixtures.usage;
import static com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort.failProvider;
import static com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort.failTimeout;
import static com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort.respond;
import static com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort.script;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eaioc.controlplane.providers.adapters.ExecutionResult.FinishReason;
import com.eaioc.controlplane.providers.adapters.ScriptedExecutionPort.Respond;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * {@code REM-P0.5.C-01} acceptance, exercised <em>through the port</em> with the deterministic test
 * adapter: the adapter reproduces scripted behavior exactly and counts calls; nullable usage members stay
 * nullable end to end (never defaulted to zero); errors and timeouts surface as typed failures;
 * {@code tenant_id} and {@code request_id} are carried; {@code provider_hints} is opaque; no content leaks
 * into failures. Failure paths: provider error; timeout; usage with null members; empty content; adapter
 * exhaustion (an unscripted call fails loudly).
 */
class ExecutionPortContractTest {

    private static ExecutionPort asPort(ScriptedExecutionPort adapter) {
        return adapter; // the consumer only ever sees the port type
    }

    @Test
    void aScriptedResponse_isReturnedExactly_andCarriesTheRequestsIdentifiers() {
        ScriptedExecutionPort adapter = script(new Respond(
            "the answer", FinishReason.MAX_TOKENS, new ExecutionUsage(120, 45, 30L, 8L), 77L, 12L, 5L, 3L));

        ExecutionResult result = asPort(adapter).invoke(request("tenant-a", "request-9"));

        assertThat(result.requestId()).isEqualTo("request-9");
        assertThat(result.providerId()).isEqualTo("provider-x");
        assertThat(result.modelId()).isEqualTo("model-x");
        assertThat(result.content()).isEqualTo("the answer");
        assertThat(result.finishReason()).isEqualTo(FinishReason.MAX_TOKENS);
        assertThat(result.usage()).isEqualTo(new ExecutionUsage(120, 45, 30L, 8L));
        assertThat(result.latencyMs()).isEqualTo(77L);
        assertThat(result.timeToFirstTokenMs()).isEqualTo(12L);
        assertThat(result.cacheReadTokens()).isEqualTo(5L);
        assertThat(result.cacheWriteTokens()).isEqualTo(3L);
    }

    @Test
    void nullableMembers_stayNull_endToEnd_neverDefaultedToZero() {
        ScriptedExecutionPort adapter = script(respond("ok", usage(10, 20)));

        ExecutionResult result = asPort(adapter).invoke(request());

        assertThat(result.usage().cachedInputTokens()).isNull();
        assertThat(result.usage().reasoningTokens()).isNull();
        assertThat(result.timeToFirstTokenMs()).isNull();
        assertThat(result.cacheReadTokens()).isNull();
        assertThat(result.cacheWriteTokens()).isNull();
        // the required members are real numbers, not defaults
        assertThat(result.usage().inputTokens()).isEqualTo(10L);
        assertThat(result.usage().outputTokens()).isEqualTo(20L);
    }

    @Test
    void aMeasuredZero_isDistinctFromAnAbsentValue() {
        ScriptedExecutionPort adapter = script(new Respond(
            "ok", FinishReason.STOP, new ExecutionUsage(5, 5, 0L, 0L), 0L, 0L, 0L, 0L));

        ExecutionResult result = asPort(adapter).invoke(request());

        assertThat(result.usage().cachedInputTokens()).isEqualTo(0L);
        assertThat(result.usage().reasoningTokens()).isEqualTo(0L);
        assertThat(result.timeToFirstTokenMs()).isEqualTo(0L);
        assertThat(result.cacheReadTokens()).isEqualTo(0L);
        assertThat(result.cacheWriteTokens()).isEqualTo(0L);
    }

    @Test
    void emptyContent_isPreservedExactly_notRejectedOrRewritten() {
        ScriptedExecutionPort adapter = script(respond("", usage(3, 0)));

        ExecutionResult result = asPort(adapter).invoke(request());

        assertThat(result.content()).isEmpty();
        assertThat(result.usage().outputTokens()).isZero();
    }

    @Test
    void aProviderError_surfacesAsATypedFailure_carryingOnlyIdentifiers() {
        ScriptedExecutionPort adapter = script(failProvider());

        assertThatThrownBy(() -> asPort(adapter).invoke(request("tenant-a", "request-9")))
            .isInstanceOf(ExecutionProviderException.class)
            .isInstanceOf(ExecutionFailureException.class)
            .satisfies(t -> {
                ExecutionFailureException failure = (ExecutionFailureException) t;
                assertThat(failure.requestId()).isEqualTo("request-9");
                assertThat(failure.tenantId()).isEqualTo("tenant-a");
                assertThat(failure.getMessage()).doesNotContain(SECRET_PROMPT).doesNotContain(SECRET_HINT);
                assertThat(failure.getCause()).isNull();
            });
    }

    @Test
    void aTimeout_surfacesAsATypedFailure_carryingTheRequestsTimeout() {
        ScriptedExecutionPort adapter = script(failTimeout());

        assertThatThrownBy(() -> asPort(adapter).invoke(request("tenant-a", "request-9")))
            .isInstanceOf(ExecutionTimeoutException.class)
            .satisfies(t -> {
                ExecutionTimeoutException timeout = (ExecutionTimeoutException) t;
                assertThat(timeout.timeoutMs()).isEqualTo(5_000);
                assertThat(timeout.requestId()).isEqualTo("request-9");
                assertThat(timeout.tenantId()).isEqualTo("tenant-a");
                assertThat(timeout.getMessage()).doesNotContain(SECRET_PROMPT).doesNotContain(SECRET_HINT);
            });
    }

    @Test
    void aProviderErrorAndATimeout_areDistinctTypes() {
        ScriptedExecutionPort adapter = script(failProvider(), failTimeout());

        assertThatThrownBy(() -> adapter.invoke(request())).isNotInstanceOf(ExecutionTimeoutException.class);
        assertThatThrownBy(() -> adapter.invoke(request())).isNotInstanceOf(ExecutionProviderException.class);
    }

    @Test
    void aFinishReasonOfError_isAReturnedResult_notAThrownFailure() {
        ScriptedExecutionPort adapter = script(new Respond(
            "partial", FinishReason.ERROR, usage(50, 2), 40L, null, null, null));

        ExecutionResult result = asPort(adapter).invoke(request());

        assertThat(result.finishReason()).isEqualTo(FinishReason.ERROR);
        assertThat(result.usage().inputTokens()).isEqualTo(50L); // billable usage is still reported
    }

    @Test
    void adapterExhaustion_failsLoudly_namingOnlyTheCallNumber() {
        ScriptedExecutionPort adapter = script(respond("only", usage(1, 1)));
        adapter.invoke(request());

        assertThatThrownBy(() -> adapter.invoke(request()))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("exhausted")
            .hasMessageContaining("#2")
            .satisfies(t -> assertThat(t.getMessage())
                .doesNotContain(SECRET_PROMPT).doesNotContain(SECRET_HINT));
        assertThat(adapter.callCount()).as("an unscripted call is still counted").isEqualTo(2);
    }

    @Test
    void anEmptyScript_failsOnTheFirstCall() {
        ScriptedExecutionPort adapter = script();

        assertThatThrownBy(() -> adapter.invoke(request())).isInstanceOf(IllegalStateException.class);
        assertThat(adapter.callCount()).isEqualTo(1);
    }

    @Test
    void theAdapter_isDeterministic_theSameScriptAndRequestsYieldEqualOutcomes() {
        for (int run = 0; run < 3; run++) {
            ScriptedExecutionPort a = script(respond("x", usage(7, 9)), failProvider(), failTimeout());
            ScriptedExecutionPort b = script(respond("x", usage(7, 9)), failProvider(), failTimeout());

            assertThat(a.invoke(request())).isEqualTo(b.invoke(request()));
            assertThatThrownBy(() -> a.invoke(request())).isInstanceOf(ExecutionProviderException.class);
            assertThatThrownBy(() -> b.invoke(request())).isInstanceOf(ExecutionProviderException.class);
            assertThatThrownBy(() -> a.invoke(request())).isInstanceOf(ExecutionTimeoutException.class);
            assertThatThrownBy(() -> b.invoke(request())).isInstanceOf(ExecutionTimeoutException.class);
        }
    }

    @Test
    void everyCallIsCounted_successesAndFailuresAlike_andScriptStepsAreConsumedInOrder() {
        ScriptedExecutionPort adapter = script(
            respond("one", usage(1, 1)), failProvider(), respond("three", usage(3, 3)));
        assertThat(adapter.callCount()).isZero();
        assertThat(adapter.remainingSteps()).isEqualTo(3);

        assertThat(adapter.invoke(request()).content()).isEqualTo("one");
        assertThatThrownBy(() -> adapter.invoke(request())).isInstanceOf(ExecutionProviderException.class);
        assertThat(adapter.invoke(request()).content()).isEqualTo("three");

        assertThat(adapter.callCount()).isEqualTo(3);
        assertThat(adapter.remainingSteps()).isZero();
    }

    @Test
    void tenantAndRequestIdentifiers_areCarriedOnEveryRequestTheAdapterReceives() {
        ScriptedExecutionPort adapter = script(respond("a", usage(1, 1)), respond("b", usage(1, 1)));

        // the SAME request id under two tenants stays two distinct, tenant-carrying requests
        ExecutionResult first = adapter.invoke(request("tenant-a", "shared-request"));
        ExecutionResult second = adapter.invoke(request("tenant-b", "shared-request"));

        List<ExecutionRequest> seen = adapter.receivedRequests();
        assertThat(seen).extracting(ExecutionRequest::tenantId).containsExactly("tenant-a", "tenant-b");
        assertThat(seen).extracting(ExecutionRequest::requestId).containsExactly("shared-request", "shared-request");
        assertThat(first.requestId()).isEqualTo("shared-request");
        assertThat(second.requestId()).isEqualTo("shared-request");
    }

    @Test
    void providerHints_reachTheAdapterOpaquely_andAreNotAFirstClassField() {
        ScriptedExecutionPort adapter = script(respond("ok", usage(1, 1)));
        ExecutionRequest sent = request();

        adapter.invoke(sent);

        assertThat(adapter.receivedRequests().get(0).providerHints()).isEqualTo(sent.providerHints());
        assertThat(adapter.receivedRequests().get(0).providerHints()).containsEntry("hint-key", SECRET_HINT);
    }

    @Test
    void responseContent_isNeverPrintedByAResultsToString() {
        ExecutionResult result = script(respond(SECRET_RESPONSE, usage(1, 1))).invoke(request());

        assertThat(result.toString()).doesNotContain(SECRET_RESPONSE).contains("redacted");
    }
}
