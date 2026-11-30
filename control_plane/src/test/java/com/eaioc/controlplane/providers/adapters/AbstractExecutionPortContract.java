package com.eaioc.controlplane.providers.adapters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.eaioc.controlplane.providers.adapters.AdapterContractFixture.Reply;
import com.eaioc.controlplane.providers.adapters.AdapterContractFixture.Reply.Kind;
import com.eaioc.controlplane.providers.adapters.ExecutionFailureException.Classification;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Reusable behavioral contract for any {@link ExecutionPort} adapter (the provider-neutral execution
 * boundary of {@code REM-P0.5.C-01} plus the U1+U2 failure-classification convention). A concrete adapter
 * test extends this class and supplies only an {@link AdapterContractFixture}; no assertion below names or
 * assumes a provider, wire format or status code.
 *
 * <p><b>What this validates:</b> only obligations the existing contracts already state ({@code ExecutionPort},
 * {@code ExecutionResult}, {@code ExecutionUsage}, {@code ExecutionFailureException} Javadoc and
 * {@code ExecutionPortDesign.md}). <b>What it deliberately does not decide:</b> whether input tokens include
 * cached tokens or output tokens include reasoning tokens ({@code ExecutionUsage} is silent; the generic
 * ledger resolver stays conservative and is tested in the producer tests). The usage test below pins only
 * that an adapter passes reported figures through <em>verbatim</em>, never recomputing a total.
 * Admission, identity protection and accounting belong to the generic core and are not asserted here.
 *
 * <p><b>Conventions, not port obligations (disclosed):</b> a neutral {@code SUCCESS} reply is expected to map to
 * {@code FinishReason.STOP} and its reported cached input to {@code usage.cachedInputTokens}; the "hints never change
 * the normalized result" test pins opacity as currently implemented (a future adapter that deliberately honours a
 * hint would need its own fixture decision); the two U1 classification tests are opt-in via the fixture.
 */
public abstract class AbstractExecutionPortContract {

    protected static final String SECRET_PROMPT = "CONTRACT-PROMPT-THAT-MUST-NEVER-LEAK";
    protected static final String SECRET_HINT = "CONTRACT-HINT-THAT-MUST-NEVER-LEAK";
    protected static final String SECRET_CONTENT = "contract response text";

    /** A fresh fixture per test (counters start at zero). */
    protected abstract AdapterContractFixture fixture();

    private static ExecutionRequest request(String providerId, Map<String, Object> hints) {
        return new ExecutionRequest("req-contract-1", "tenant-contract", "model-contract", providerId,
            SECRET_PROMPT, 256, 5_000, "req-contract-1", hints);
    }

    private static ExecutionRequest request(AdapterContractFixture f) {
        return request(f.providerId(), Map.of());
    }

    private static void requireSupport(AdapterContractFixture f, Kind kind) {
        assumeTrue(f.supports(kind), "adapter fixture cannot represent " + kind);
    }

    private static Throwable failureOf(AdapterContractFixture f, Reply reply) {
        Throwable t = catchThrowable(() -> f.portReplying(reply).invoke(request(f)));
        assertThat(t).as("a failure was expected for " + reply.kind()).isNotNull();
        return t;
    }

    // ------------------------------------------------------------------ successful execution

    @Test
    void success_returnsANormalizedResultThatEchoesTheRequestIdentity() {
        AdapterContractFixture f = fixture();
        ExecutionRequest req = request(f);

        ExecutionResult r = f.portReplying(Reply.success(SECRET_CONTENT, 12, 7, null)).invoke(req);

        assertThat(r.requestId()).isEqualTo(req.requestId());
        assertThat(r.providerId()).isEqualTo(req.providerId());
        assertThat(r.modelId()).isEqualTo(req.modelId());
        assertThat(r.content()).isEqualTo(SECRET_CONTENT);
        assertThat(r.finishReason()).isEqualTo(ExecutionResult.FinishReason.STOP);
        assertThat(f.providerAttempts()).isEqualTo(1);
    }

    @Test
    void success_reportsProviderUsageVerbatim_neverRecomputingATotal() {
        AdapterContractFixture f = fixture();

        ExecutionResult r = f.portReplying(Reply.success("x", 12, 7, 3L)).invoke(request(f));

        // Pass-through only. Whether 12 includes the 3 cached tokens is NOT asserted: the contract is silent.
        assertThat(r.usage().inputTokens()).isEqualTo(12L);
        assertThat(r.usage().outputTokens()).isEqualTo(7L);
        assertThat(r.usage().cachedInputTokens()).isEqualTo(3L);
    }

    @Test
    void unreportedOptionalUsage_staysNull_neverZero() {
        AdapterContractFixture f = fixture();

        ExecutionResult r = f.portReplying(Reply.success("x", 5, 2, null)).invoke(request(f));

        assertThat(r.usage().cachedInputTokens()).isNull();
        assertThat(r.usage().reasoningTokens()).isNull();
    }

    @Test
    void aMeasuredZero_isNotConfusedWithAnAbsentValue() {
        AdapterContractFixture f = fixture();

        ExecutionResult r = f.portReplying(Reply.success("x", 5, 2, 0L)).invoke(request(f));

        assertThat(r.usage().cachedInputTokens()).isEqualTo(0L);
    }

    @Test
    void emptyContent_isPreservedExactly() {
        AdapterContractFixture f = fixture();

        ExecutionResult r = f.portReplying(Reply.success("", 5, 0, null)).invoke(request(f));

        assertThat(r.content()).isEmpty();
        assertThat(r.usage().outputTokens()).isZero();
    }

    @Test
    void resultToString_neverPrintsContent() {
        AdapterContractFixture f = fixture();

        ExecutionResult r = f.portReplying(Reply.success(SECRET_CONTENT, 1, 1, null)).invoke(request(f));

        assertThat(r.toString()).doesNotContain(SECRET_CONTENT);
    }

    // ------------------------------------------------------------------ failures: never a fabricated result

    @Test
    void absentRequiredUsage_isAFailure_neverAResultWithZeroUsage() {
        AdapterContractFixture f = fixture();
        requireSupport(f, Kind.USAGE_ABSENT);

        Throwable t = failureOf(f, Reply.of(Kind.USAGE_ABSENT));

        assertThat(t).isInstanceOf(ExecutionFailureException.class);
        // a response WAS received, so the adapter has no evidence the provider did not execute
        assertThat(((ExecutionFailureException) t).classification())
            .isNotEqualTo(Classification.DEFINITELY_NOT_EXECUTED);
    }

    @Test
    void anUninterpretableResponse_isAFailure_neverClaimedAsNotExecuted() {
        AdapterContractFixture f = fixture();
        requireSupport(f, Kind.UNPARSEABLE);

        Throwable t = failureOf(f, Reply.of(Kind.UNPARSEABLE));

        assertThat(t).isInstanceOf(ExecutionFailureException.class);
        assertThat(((ExecutionFailureException) t).classification())
            .isNotEqualTo(Classification.DEFINITELY_NOT_EXECUTED);
    }

    @Test
    void anErrorResponse_isAFailure_neverClaimedAsNotExecuted() {
        AdapterContractFixture f = fixture();
        requireSupport(f, Kind.PROVIDER_ERROR_RESPONSE);

        Throwable t = failureOf(f, Reply.of(Kind.PROVIDER_ERROR_RESPONSE));

        assertThat(t).isInstanceOf(ExecutionFailureException.class);
        assertThat(((ExecutionFailureException) t).classification())
            .isNotEqualTo(Classification.DEFINITELY_NOT_EXECUTED);
    }

    @Test
    void aTimeoutAfterTheRequestWasSent_isATimeoutFailure_withAnUncertainOutcome() {
        AdapterContractFixture f = fixture();
        requireSupport(f, Kind.TIMEOUT);

        Throwable t = failureOf(f, Reply.of(Kind.TIMEOUT));

        assertThat(t).isInstanceOf(ExecutionTimeoutException.class);
        assertThat(((ExecutionFailureException) t).classification()).isEqualTo(Classification.OUTCOME_UNCERTAIN);
    }

    /** U1 ADAPTER CONVENTION (RealProviderExecution.md), not a port obligation: opt-in via the fixture. */
    @Test
    void aConnectionThatWasNeverEstablished_isDefinitelyNotExecuted_underTheU1Convention() {
        AdapterContractFixture f = fixture();
        requireSupport(f, Kind.CONNECTION_NEVER_ESTABLISHED);
        assumeTrue(f.classifiesNeverEstablishedConnectionAsNotExecuted(),
            "adapter does not claim the U1 never-established-connection convention");

        Throwable t = failureOf(f, Reply.of(Kind.CONNECTION_NEVER_ESTABLISHED));

        assertThat(t).isInstanceOf(ExecutionFailureException.class);
        assertThat(((ExecutionFailureException) t).classification()).isEqualTo(Classification.DEFINITELY_NOT_EXECUTED);
    }

    /** U1 ADAPTER CONVENTION (RealProviderExecution.md), not a port obligation: opt-in via the fixture. */
    @Test
    void aRequestForAnotherProviderId_isRefusedBeforeAnyProviderAttempt_underTheU1Convention() {
        AdapterContractFixture f = fixture();
        assumeTrue(f.refusesForeignProviderIds(), "adapter does not implement the foreign-provider refusal");
        ExecutionRequest foreign = request("some-other-provider", Map.of());

        Throwable t = catchThrowable(() -> f.portReplying(Reply.success("x", 1, 1, null)).invoke(foreign));

        assertThat(t).isInstanceOf(ExecutionFailureException.class);
        assertThat(((ExecutionFailureException) t).classification()).isEqualTo(Classification.DEFINITELY_NOT_EXECUTED);
        assertThat(f.providerAttempts()).isZero();
    }

    @Test
    void oneInvokeIsAtMostOneProviderAttempt_failuresAreNeverRetried() {
        int exercised = 0;
        for (Kind kind : Kind.values()) {
            if (kind == Kind.SUCCESS) {
                continue;
            }
            AdapterContractFixture f = fixture();
            if (!f.supports(kind)) {
                continue;
            }
            failureOf(f, Reply.of(kind));
            assertThat(f.providerAttempts()).as("attempts for " + kind).isEqualTo(1);
            exercised++;
        }
        assumeTrue(exercised > 0, "fixture represents no failure kind");
    }

    // ------------------------------------------------------------------ failure shape and the adapter boundary

    @Test
    void failuresAreNeutralTypedAndCarryOnlyIdentifiers_noContentNoHintsNoCause() {
        int exercised = 0;
        for (Kind kind : Kind.values()) {
            if (kind == Kind.SUCCESS) {
                continue;
            }
            AdapterContractFixture f = fixture();
            if (!f.supports(kind)) {
                continue;
            }
            ExecutionRequest req = request(f.providerId(), Map.of("contract-hint", SECRET_HINT));
            Throwable t = catchThrowable(() -> f.portReplying(Reply.of(kind)).invoke(req));

            assertThat(t).as(kind.name()).isInstanceOf(ExecutionFailureException.class);
            ExecutionFailureException failure = (ExecutionFailureException) t;
            assertThat(failure.getClass().getPackageName()).as("no vendor type reaches a consumer")
                .isEqualTo(ExecutionFailureException.class.getPackageName());
            assertThat(failure.requestId()).isEqualTo(req.requestId());
            assertThat(failure.tenantId()).isEqualTo(req.tenantId());
            assertThat(failure.getCause()).isNull();
            assertThat(String.valueOf(failure.getMessage()) + failure)
                .doesNotContain(SECRET_PROMPT).doesNotContain(SECRET_HINT);
            exercised++;
        }
        assumeTrue(exercised > 0, "fixture represents no failure kind");
    }

    @Test
    void opaqueProviderHints_neverChangeTheNormalizedResult_andNeverLeak() {
        AdapterContractFixture without = fixture();
        AdapterContractFixture with = fixture();

        ExecutionResult a = without.portReplying(Reply.success("x", 4, 2, 1L))
            .invoke(request(without.providerId(), Map.of()));
        ExecutionResult b = with.portReplying(Reply.success("x", 4, 2, 1L))
            .invoke(request(with.providerId(), Map.of("contract-hint", SECRET_HINT)));

        assertThat(b.requestId()).isEqualTo(a.requestId());
        assertThat(b.providerId()).isEqualTo(a.providerId());
        assertThat(b.modelId()).isEqualTo(a.modelId());
        assertThat(b.content()).isEqualTo(a.content());
        assertThat(b.finishReason()).isEqualTo(a.finishReason());
        assertThat(b.usage()).isEqualTo(a.usage());
        assertThat(b.toString()).doesNotContain(SECRET_HINT);
    }
}
