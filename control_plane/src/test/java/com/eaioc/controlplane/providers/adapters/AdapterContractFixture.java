package com.eaioc.controlplane.providers.adapters;

/**
 * The only thing an adapter's contract test supplies to {@link AbstractExecutionPortContract}: a way to
 * obtain an {@link ExecutionPort} whose underlying provider behaves as a neutral {@link Reply} describes,
 * and a count of the provider-bound attempts made. All provider-specific wire knowledge (HTTP bodies,
 * status codes, SDK calls) lives in the implementation of this interface, never in the shared assertions.
 */
public interface AdapterContractFixture {

    /** What the provider does, described without any provider vocabulary. */
    record Reply(Kind kind, String content, long inputTokens, long outputTokens, Long cachedInputTokens) {

        public enum Kind {
            /** A normal completion with the given content and provider-reported usage. */
            SUCCESS,
            /** A response that is otherwise valid but reports no (or unusable) required usage. */
            USAGE_ABSENT,
            /** A response that cannot be interpreted at all. */
            UNPARSEABLE,
            /** The provider answers with an error indication after receiving the request. */
            PROVIDER_ERROR_RESPONSE,
            /** The request's timeout elapses after it was sent. */
            TIMEOUT,
            /** The connection to the provider is never established (nothing was transmitted). */
            CONNECTION_NEVER_ESTABLISHED
        }

        public static Reply success(String content, long in, long out, Long cachedIn) {
            return new Reply(Kind.SUCCESS, content, in, out, cachedIn);
        }

        public static Reply of(Kind kind) {
            return new Reply(kind, "", 0, 0, null);
        }
    }

    /** The provider id this adapter serves (what its results must echo). */
    String providerId();

    /** A port whose provider behaves as {@code reply} describes. */
    ExecutionPort portReplying(Reply reply);

    /** Provider-bound attempts made so far by every port this fixture created (0 if none reached the provider). */
    int providerAttempts();

    /** Whether this adapter can represent {@code kind}; an unsupported kind makes its contract tests skip, not pass. */
    boolean supports(Reply.Kind kind);

    /**
     * Whether the adapter classifies a connection that was never established as
     * {@code DEFINITELY_NOT_EXECUTED}. The {@code ExecutionFailureException} Javadoc names this as an example of
     * such evidence but does not make it mandatory for every adapter (the default is {@code OUTCOME_UNCERTAIN}),
     * so this is the project's U1 adapter convention ({@code RealProviderExecution.md}), opt-in per fixture.
     */
    boolean classifiesNeverEstablishedConnectionAsNotExecuted();

    /**
     * Whether the adapter refuses a request addressed to a different provider id before any provider attempt
     * (the U1 convention in {@code RealProviderExecution.md}; not part of the {@link ExecutionPort} Javadoc).
     */
    boolean refusesForeignProviderIds();
}
