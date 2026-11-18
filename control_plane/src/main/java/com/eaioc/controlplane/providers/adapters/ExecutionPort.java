package com.eaioc.controlplane.providers.adapters;

/**
 * The minimal, vendor-free <b>LLM execution stage boundary</b> ({@code conventions.md} §6.1 stage 20)
 * delivered by {@code REM-P0.5.C-01} ({@code docs/execution-plan.md} §18.14.9, decision Q12).
 *
 * <p><b>Interim and deliberately partial.</b> It realizes only a single-attempt {@code invoke} and only
 * the request/result/usage members the central layer needs. It is <em>not</em> the full
 * {@code LLMProvider} of {@code interfaces.md} §7.1 and is named so that it does not claim to be (the
 * {@code PolicyBudgetEnforcer} precedent): there is no streaming, no batch, no embedding, no health or
 * availability, no capability profile, no retry policy and no cancellation. {@code ADR-0005} (provider
 * adapter implementation pattern) stays {@code PROPOSED}; Q12 authorizes only this limited internal
 * port, not any production vendor adapter. A future real adapter implements this interface in
 * {@code providers.adapters} and translates {@link ExecutionRequest} / {@link ExecutionResult} to and
 * from its own wire format; core code never imports it (root {@code CLAUDE.md} rule 1;
 * {@code conventions.md} §2.2).
 *
 * <p><b>Contract.</b>
 * <ul>
 *   <li>One call is one provider attempt. The port performs no retry; whether and how to retry is a
 *       decision of the central layer, and a provider attempt is never a logical request.</li>
 *   <li>A returned {@link ExecutionResult} carries the {@code request_id}, {@code provider_id} and
 *       {@code model_id} of the request it answers.</li>
 *   <li>When no result is obtained the implementation throws {@link ExecutionProviderException} (the
 *       provider failed) or {@link ExecutionTimeoutException} (the request's {@code timeoutMs}
 *       elapsed). It never fabricates a result and never substitutes zero for usage it could not
 *       obtain: an implementation that cannot report {@code input_tokens} or {@code output_tokens}
 *       cannot return a result.</li>
 *   <li>A result whose {@link ExecutionResult.FinishReason} is {@code ERROR} is a returned result
 *       (billable usage was reported) and is distinct from a thrown failure (no result obtained).</li>
 *   <li>Implementations must not log prompt or response content, and must not place content in
 *       exception messages.</li>
 * </ul>
 *
 * <p>The port carries no tokenizer, no token-bound logic and no pricing: provider-reported usage is
 * supplied as data and is never a pre-execution bound, and cost is computed by EAIOC from usage and
 * configured pricing, never taken from the provider (decisions Q3, Q5). This type is not Execution State
 * Manager state and owns no execution truth.
 */
public interface ExecutionPort {

    /**
     * Executes one provider attempt.
     *
     * @throws ExecutionProviderException if the provider failed and no result was obtained
     * @throws ExecutionTimeoutException if {@code request.timeoutMs()} elapsed before a result
     */
    ExecutionResult invoke(ExecutionRequest request);
}
