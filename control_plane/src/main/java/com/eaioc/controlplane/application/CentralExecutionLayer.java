package com.eaioc.controlplane.application;

import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.Measurement;
import com.eaioc.controlplane.accounting.producer.ExecutionEntryProducer;
import com.eaioc.controlplane.accounting.producer.ExecutionEvidence;
import com.eaioc.controlplane.accounting.producer.LocalMeasurements;
import com.eaioc.controlplane.accounting.producer.ProducedEntry;
import com.eaioc.controlplane.core.schemas.BudgetConstraints;
import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.output_controls.CandidateOutput;
import com.eaioc.controlplane.output_controls.MalformedOutputException;
import com.eaioc.controlplane.output_controls.OutputController;
import com.eaioc.controlplane.output_controls.ValidatedOutput;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.SanitizerOutput;
import com.eaioc.controlplane.policy.context_policy.ActualCost;
import com.eaioc.controlplane.policy.context_policy.BudgetEnforcementResult;
import com.eaioc.controlplane.policy.context_policy.CostReconciler;
import com.eaioc.controlplane.policy.context_policy.CostReconciliation;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetDecision;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetGate;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetRequest;
import com.eaioc.controlplane.policy.context_policy.ProviderBoundInputs;
import com.eaioc.controlplane.prompt_assembler.AssembledPrompt;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import com.eaioc.controlplane.providers.adapters.ExecutionFailureException;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionProviderException;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionTimeoutException;
import com.eaioc.controlplane.providers.profiles.AssemblyPhase;
import com.eaioc.controlplane.providers.profiles.PricingResolution;
import com.eaioc.controlplane.providers.profiles.PricingSource;
import com.eaioc.controlplane.providers.profiles.ProviderBoundInput;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The central EAIOC execution layer ({@code REM-P0.6.C-01}, Q6): the one place that composes the
 * approved P0 components into a runnable request path and the only production caller of
 * {@link ExecutionPort#invoke}.
 *
 * <pre>
 * duplicate check -&gt; provider present? -&gt; sanitize -&gt; declared overhead established? -&gt;
 * pre-assembly gate -&gt; assemble -&gt; post-assembly gate (the exact text to be sent) -&gt; provider port
 * -&gt; output controls -&gt; producer (ledger via ExecutionLedgerWriter only) -&gt; cost reconciliation
 * </pre>
 *
 * <p><b>Fail-open only for optimization, fail-closed for policy, pricing, provider and accounting
 * (root rule 2).</b> No optimization stage exists in P0, so nothing here is fail-open except the
 * advisory cost reconciliation. A BLOCK, a missing/expired/tenant-mismatched policy, missing pricing,
 * an unestablished overhead or tokenizer, an unavailable provider and any exception from a mandatory
 * stage each end without a provider call (or, after a call, without returning a response if the
 * incurred cost cannot be recorded).
 *
 * <p><b>Documented decisions (not silent):</b>
 * <ul>
 *   <li>The gate result maps to the assembler's {@link BudgetEnforcementResult} only on ALLOW; it is
 *       never defaulted. {@code PolicyBudgetEnforcer} is not called (its check needs a prior verified
 *       ledger entry) and has no post-execution role here.
 *   <li>The post-assembly gate input counts exactly the text sent ({@code assembledContext} = the
 *       provider prompt; the other parts are empty), so nothing is counted twice or omitted. Regions are
 *       never filtered or truncated, so security-classified instructions are never dropped (rule 6).
 *   <li>The flattening of the assembler's three regions into one prompt (newline-joined, empty
 *       regions skipped) is an interim, unit-local choice; the corpus has no rule for it.
 *   <li>A ledger entry is written for any execution that <em>may have reached</em> the provider,
 *       including a provider failure (unverified, usage NOT MEASURED, never zero). Because Q9 allows one
 *       entry per (tenant, request) and rejects a duplicate, <b>an uncertain, non-retryable or completed
 *       first execution consumes its request id</b>. <b>Exception (operator-authorized U1+U2):</b> a provider
 *       failure the adapter classifies {@code DEFINITELY_NOT_EXECUTED} (evidence that nothing was
 *       transmitted) writes no entry and no attempt, leaves the id unconsumed and is reported as
 *       {@link ExecutionOutcome#resubmittable()} (a concurrent same-id submission is rejected as
 *       {@code DUPLICATE_REQUEST_IN_FLIGHT} while this one is in flight, so it cannot consume the id; across
 *       separate processes the flag remains "as of that call", and {@code providerInvoked} is {@code false} there because the
 *       provider did not execute even though the port was called); nothing retries automatically. A failure the adapter
 *       does not classify is {@code OUTCOME_UNCERTAIN}. A BLOCKed request writes no entry and is
 *       resubmittable. Completed-duplicate behavior (reject) is unchanged.
 *   <li>Admission is atomic <b>within one process</b>: an in-flight reservation per (tenant, request) is taken
 *       before the ledger existence check and released only when the outcome is final, so two concurrent
 *       callers can never both reach the provider (the loser is {@code REJECTED_DUPLICATE} /
 *       {@code DUPLICATE_REQUEST_IN_FLIGHT}, no work done, nothing consumed). It is <b>not</b> distributed:
 *       multiple control-plane instances or a durable store are ADR-gated and not covered. If accounting
 *       fails after a provider call ({@code ACCOUNTING_RECORD_FAILED}) no ledger entry exists, so a
 *       process-local tombstone keeps the identity consumed: a later same-id submission is
 *       {@code REJECTED_DUPLICATE} / {@code DUPLICATE_REQUEST_ACCOUNTING_UNRECORDED} and never reaches the
 *       provider. The tombstone is in memory only (lost on restart, absent in other instances) and there is
 *       no recovery path: the operator must reconcile with the provider out of band and use a new request id.
 *       A process restart clears the tombstone and silently re-admits the id. An {@code Error} (not a
 *       {@code RuntimeException}) thrown by accounting bypasses the tombstone; the reason code stays
 *       {@code DUPLICATE_REQUEST_ACCOUNTING_UNRECORDED} even if another writer later created the entry.
 *   <li>No provider cache write is requested (the worst-case bound assumes none).
 *   <li>Gate WARNINGs proceed, are carried in the outcome and logged; no durable audit sink exists
 *       ({@code SOURCE-GAP-EXECPLAN-01}/{@code -35}), and no source makes durable evidence mandatory
 *       for the advisory warnings the gate can emit.
 * </ul>
 *
 * <p>Never logs prompt, response or hint content. {@code event_type=CENTRAL_EXECUTION_COMPLETED} and
 * {@code component_id=CENTRAL-EXECUTION} are local identifiers (no match in {@code interfaces.md}
 * §23.2; no canonical component ID exists); {@code span_id} is a fresh UUID linking to no span
 * ({@code SOURCE-GAP-EXECPLAN-29}).
 */
public final class CentralExecutionLayer {

    private static final Logger LOG = LoggerFactory.getLogger(CentralExecutionLayer.class);

    private final Sanitizer sanitizer;
    private final PreExecutionBudgetGate gate;
    private final PromptAssembler assembler;
    private final OutputController outputController;
    private final ExecutionEntryProducer producer;
    private final ExecutionLedgerWriter ledgerWriter;
    private final CostReconciler reconciler;
    private final PricingSource pricingSource;
    private final Clock clock;
    private final AssemblyOverhead overhead;   // nullable: unestablished
    private final ExecutionPort port;          // nullable: no provider configured
    /** Process-local in-flight reservations, keyed by length-prefixed (tenant, request); see {@link #execute}. */
    private final java.util.Set<String> inFlight = java.util.concurrent.ConcurrentHashMap.newKeySet();
    /**
     * Process-local tombstones: identities whose provider call was made but whose ledger entry could not be
     * written. Added before the reservation is released, so no caller can slip between. Lives for the process
     * lifetime (one short key per accounting failure); no automatic recovery exists or is invented -- see the
     * class documentation.
     */
    private final java.util.Set<String> accountingUnrecorded = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static String identityKey(ControlPlaneRequest request) {
        return request.tenantId().length() + ":" + request.tenantId() + ":" + request.requestId();
    }

    public CentralExecutionLayer(
            Sanitizer sanitizer,
            PreExecutionBudgetGate gate,
            PromptAssembler assembler,
            OutputController outputController,
            ExecutionEntryProducer producer,
            ExecutionLedgerWriter ledgerWriter,
            CostReconciler reconciler,
            PricingSource pricingSource,
            Clock clock,
            AssemblyOverhead overhead,
            ExecutionPort port) {
        this.sanitizer = Objects.requireNonNull(sanitizer, "sanitizer");
        this.gate = Objects.requireNonNull(gate, "gate");
        this.assembler = Objects.requireNonNull(assembler, "assembler");
        this.outputController = Objects.requireNonNull(outputController, "outputController");
        this.producer = Objects.requireNonNull(producer, "producer");
        this.ledgerWriter = Objects.requireNonNull(ledgerWriter, "ledgerWriter");
        this.reconciler = Objects.requireNonNull(reconciler, "reconciler");
        this.pricingSource = Objects.requireNonNull(pricingSource, "pricingSource");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.overhead = overhead;
        this.port = port;
    }

    public ExecutionOutcome execute(ExecutionCommand command) {
        Objects.requireNonNull(command, "command");
        ControlPlaneRequest request = command.request();
        // Atomic in-flight reservation (process-local): at most one caller per (tenant_id, request_id) is inside
        // admission-to-ledger-write at a time, so the best-effort ledger existence check can no longer race
        // with a concurrent same-id execution. Held until the outcome is final (ledger entry written, or, for a
        // DEFINITELY_NOT_EXECUTED / pre-provider stop, nothing written): the release is derived from that final
        // state, never from "an exception was thrown" -- a consumed id is protected by its ledger entry, which
        // is written before the reservation is released.
        String key = identityKey(request);
        if (!inFlight.add(key)) {
            ExecutionOutcome rejected = stop(request, ExecutionOutcome.Status.REJECTED_DUPLICATE,
                "DUPLICATE_REQUEST_IN_FLIGHT");
            log(rejected, request.correlationId());
            return rejected;
        }
        try {
            if (accountingUnrecorded.contains(key)) {
                // The provider was invoked for this identity but its accounting could not be recorded: the
                // execution may have happened, so the identity stays consumed (as an uncertain outcome's is).
                ExecutionOutcome rejected = stop(request, ExecutionOutcome.Status.REJECTED_DUPLICATE,
                    "DUPLICATE_REQUEST_ACCOUNTING_UNRECORDED");
                log(rejected, request.correlationId());
                return rejected;
            }
            ExecutionOutcome outcome = run(command, request);
            log(outcome, request.correlationId());
            return outcome;
        } finally {
            inFlight.remove(key);
        }
    }

    private ExecutionOutcome run(ExecutionCommand command, ControlPlaneRequest request) {
        Instant started = clock.instant();

        // 1. duplicate (conventions.md §4.5 graceful dedup): before any work, provider count stays 0.
        try {
            if (ledgerWriter.findExisting(request.tenantId(), request.requestId()).isPresent()) {
                return stop(request, ExecutionOutcome.Status.REJECTED_DUPLICATE, "DUPLICATE_REQUEST_ID");
            }
        } catch (RuntimeException e) {
            return stop(request, ExecutionOutcome.Status.FAILED_CLOSED, "DUPLICATE_CHECK_FAILED");
        }

        // 2. a provider must be configured (the app starts without one and then refuses fail closed).
        if (port == null) {
            return stop(request, ExecutionOutcome.Status.NO_PROVIDER, "NO_EXECUTION_PORT_CONFIGURED");
        }

        // 3. sanitize (T1.1); a failure is a mandatory-stage failure.
        SanitizerOutput sanitized;
        try {
            sanitized = sanitizer.sanitize(request);
        } catch (RuntimeException e) {
            return stop(request, ExecutionOutcome.Status.FAILED_CLOSED, "SANITIZATION_FAILED");
        }

        // 4. the declared overhead must be established (no sourced figure exists; never defaulted to 0).
        if (overhead == null) {
            return stop(request, ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, "ASSEMBLY_OVERHEAD_UNESTABLISHED");
        }
        long overheadTokens = overhead.tokens();

        // 5. pre-assembly gate; any exception is a deny (gate design §9.3).
        PreExecutionBudgetDecision pre;
        try {
            ProviderBoundInput preInput =
                ProviderBoundInputs.forPreAssembly(request, sanitized.sanitizedInput(), overheadTokens);
            pre = gate.evaluate(new PreExecutionBudgetRequest(
                request, command.providerId(), command.modelId(), preInput, command.policy()));
        } catch (RuntimeException e) {
            return stop(request, ExecutionOutcome.Status.FAILED_CLOSED, "PRE_EXECUTION_GATE_FAILED");
        }
        if (pre.blocked()) {
            return blocked(request, pre);
        }

        // 6. assemble; ok() only because the gate ALLOWed (never a hollow default).
        AssembledPrompt prompt;
        String promptContent;
        try {
            prompt = assembler.assemble(request, sanitized, BudgetEnforcementResult.ok());
            promptContent = join(prompt);
        } catch (RuntimeException e) {
            return stop(request, ExecutionOutcome.Status.FAILED_CLOSED, "PROMPT_ASSEMBLY_FAILED");
        }

        // 7. post-assembly gate over exactly what will be sent; an overrun is a BLOCK, not a re-estimate.
        PreExecutionBudgetDecision post;
        try {
            ProviderBoundInput postInput = new ProviderBoundInput(
                AssemblyPhase.POST_ASSEMBLY, "", "", "", promptContent, List.of(), overheadTokens);
            post = gate.evaluate(new PreExecutionBudgetRequest(
                request, command.providerId(), command.modelId(), postInput, command.policy()));
        } catch (RuntimeException e) {
            return stop(request, ExecutionOutcome.Status.FAILED_CLOSED, "POST_ASSEMBLY_GATE_FAILED");
        }
        if (post.blocked()) {
            return blocked(request, post);
        }
        List<PreExecutionBudgetDecision.Finding> warnings = mergeWarnings(pre, post);

        // 8. build the provider request and invoke (the only production call site of the port).
        Long cap = post.limits().outputCapTokens();
        Integer maxOutputTokens = cap == null ? null : (int) Math.min(cap, Integer.MAX_VALUE);
        ExecutionRequest providerRequest;
        try {
            providerRequest = new ExecutionRequest(
                request.requestId(), request.tenantId(), command.modelId(), command.providerId(),
                promptContent, maxOutputTokens, command.timeoutMs(), request.requestId(), Map.of());
        } catch (RuntimeException e) {
            return stop(request, ExecutionOutcome.Status.FAILED_CLOSED, "PROVIDER_REQUEST_INVALID");
        }

        ExecutionResult result;
        try {
            result = port.invoke(providerRequest);
        } catch (RuntimeException failure) {
            String reason = failure instanceof ExecutionTimeoutException ? "PROVIDER_TIMEOUT"
                : failure instanceof ExecutionProviderException ? "PROVIDER_ERROR"
                : failure instanceof ExecutionFailureException ? "PROVIDER_FAILURE"
                : "PROVIDER_PORT_FAILURE";
            // What the adapter could establish about execution. Anything it did not classify (an untyped port
            // failure included) is OUTCOME_UNCERTAIN: never assumed not-executed, never assumed zero cost.
            ExecutionFailureException.Classification failureClass = failure instanceof ExecutionFailureException f
                ? f.classification() : ExecutionFailureException.Classification.OUTCOME_UNCERTAIN;
            if (failureClass == ExecutionFailureException.Classification.DEFINITELY_NOT_EXECUTED) {
                // The provider provably did not execute: no usage or cost exists, so no ledger entry and no
                // measurement attempt is recorded and the (tenant, request) id is NOT consumed. Observability is
                // the central WARNING line (provider_failure_class) plus the adapter's own diagnostic.
                return new ExecutionOutcome(ExecutionOutcome.Status.PROVIDER_FAILED, request.requestId(),
                    request.tenantId(), List.of(reason), warnings, null, null, null, false, null, failureClass);
            }
            return recordAndFinish(command, request, providerRequest, sanitized, null, null, post, warnings,
                ExecutionOutcome.Status.PROVIDER_FAILED, reason, started, failureClass);
        }

        // 9. output controls: validate against the schema, enforce the effective output limit.
        ValidatedOutput validated = null;
        String outputReason = null;
        try {
            Map<String, Object> fields = command.responseFieldExtractor().apply(result.content());
            CandidateOutput candidate = new CandidateOutput(result.content(), fields);
            validated = outputController.enforce(
                request.requestId(), request.tenantId(), candidate, command.schema(),
                effectiveBudget(request.budgetConstraints(), cap));
        } catch (MalformedOutputException e) {
            outputReason = "OUTPUT_MALFORMED";
        } catch (RuntimeException e) {
            outputReason = "OUTPUT_CONTROLS_FAILED";
        }

        ExecutionOutcome.Status status =
            validated != null ? ExecutionOutcome.Status.COMPLETED : ExecutionOutcome.Status.OUTPUT_REJECTED;
        return recordAndFinish(command, request, providerRequest, sanitized, result, validated, post, warnings,
            status, outputReason, started, null);
    }

    // ------------------------------------------------------------------------------------------------

    private ExecutionOutcome recordAndFinish(
            ExecutionCommand command, ControlPlaneRequest request, ExecutionRequest providerRequest,
            SanitizerOutput sanitized, ExecutionResult result, ValidatedOutput validated, PreExecutionBudgetDecision post,
            List<PreExecutionBudgetDecision.Finding> warnings,
            ExecutionOutcome.Status status, String reason, Instant started,
            ExecutionFailureException.Classification failureClass) {
        List<String> reasons = reason == null ? List.of() : List.of(reason);
        ProducedEntry produced;
        try {
            Instant now = clock.instant();
            PricingResolution pricing = resolvePricing(command);
            LocalMeasurements local = new LocalMeasurements(
                (long) sanitized.tokenCountPre(), (long) sanitized.tokenCountPost(),
                null, validated == null ? null : (long) validated.finalTokenCount(),
                Math.max(0L, Duration.between(started, now).toMillis()));
            ExecutionEvidence evidence = ExecutionEvidence.of(
                providerRequest, request.organizationId(), request.taskId(),
                request.agentId(), request.sessionId(), now, result, pricing, local);
            produced = producer.produce(evidence);
        } catch (RuntimeException e) {
            // Accounting could not be recorded: never return a response that has no ledger evidence. The provider
            // was invoked, so it may have executed: keep the identity consumed (no usage/cost is invented and no
            // "not executed" claim is made; failureClass is the adapter's own, null for a returned result).
            accountingUnrecorded.add(identityKey(request));
            return new ExecutionOutcome(ExecutionOutcome.Status.FAILED_CLOSED, request.requestId(),
                request.tenantId(), List.of("ACCOUNTING_RECORD_FAILED"), warnings, null, null, null, true,
                null, failureClass);
        }
        CostReconciliation reconciliation = reconcile(request, post, produced);
        return new ExecutionOutcome(status, request.requestId(), request.tenantId(), reasons, warnings,
            validated, produced, reconciliation, true, result == null ? null : result.finishReason(), failureClass);
    }

    private PricingResolution resolvePricing(ExecutionCommand command) {
        try {
            PricingResolution resolved = pricingSource.resolve(command.providerId(), command.modelId());
            return resolved == null ? PricingResolution.invalid("pricing source returned null") : resolved;
        } catch (RuntimeException e) {
            return PricingResolution.invalid("pricing source failed");
        }
    }

    private CostReconciliation reconcile(
            ControlPlaneRequest request, PreExecutionBudgetDecision post, ProducedEntry produced) {
        if (post.estimate() == null) {
            return null;
        }
        try {
            // Actual cost only when the producer honestly derived it; otherwise unavailable (never zero).
            boolean derived = produced.fieldProvenance().get("retained.actual_cost") == Measurement.Provenance.DERIVED;
            ActualCost actual = derived
                ? new ActualCost(BigDecimal.valueOf(produced.entry().actualCost()), produced.entry().currency(),
                    "execution-entry-producer")
                : ActualCost.unavailable();
            return reconciler.reconcile(request.tenantId(), request.requestId(), request.correlationId(),
                post.estimate(), actual, post.limits().costCapUsd());
        } catch (RuntimeException e) {
            // advisory accounting only; the recorded ledger entry stands. Content-free diagnostic.
            LOG.warn("event_type=CENTRAL_EXECUTION_RECONCILIATION_SKIPPED component_id=CENTRAL-EXECUTION "
                    + "message=\"cost reconciliation could not be computed\" tenant_id={} request_id={} "
                    + "correlation_id={} span_id={} parent_span_id=null fields={}",
                request.tenantId(), request.requestId(), request.correlationId(), UUID.randomUUID(),
                Map.of("exception_type", e.getClass().getSimpleName()));
            return null;
        }
    }

    private static BudgetConstraints effectiveBudget(BudgetConstraints original, Long cap) {
        if (cap == null) {
            return original;
        }
        int effective = (int) Math.min(cap, Integer.MAX_VALUE);
        if (original == null) {
            return new BudgetConstraints(null, effective, null, null);
        }
        return new BudgetConstraints(
            original.maxInputTokens(), effective, original.maxCostUsd(), original.maxReasoningTokens());
    }

    private static List<PreExecutionBudgetDecision.Finding> mergeWarnings(
            PreExecutionBudgetDecision pre, PreExecutionBudgetDecision post) {
        List<PreExecutionBudgetDecision.Finding> all = new ArrayList<>(pre.warnings());
        for (PreExecutionBudgetDecision.Finding f : post.warnings()) {
            if (all.stream().noneMatch(x -> x.ruleId().equals(f.ruleId()))) {
                all.add(f);
            }
        }
        return all;
    }

    private static String join(AssembledPrompt p) {
        StringBuilder sb = new StringBuilder();
        for (String part : List.of(p.cacheablePrefix(), p.semiStableRegion(), p.volatileSuffix())) {
            if (!part.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(part);
            }
        }
        return sb.toString();
    }

    private static ExecutionOutcome stop(ControlPlaneRequest request, ExecutionOutcome.Status status, String reason) {
        return new ExecutionOutcome(status, request.requestId(), request.tenantId(), List.of(reason),
            List.of(), null, null, null, false);
    }

    private static ExecutionOutcome blocked(ControlPlaneRequest request, PreExecutionBudgetDecision decision) {
        List<String> reasons = decision.blockingFindings().stream()
            .map(PreExecutionBudgetDecision.Finding::ruleId).distinct().toList();
        return new ExecutionOutcome(ExecutionOutcome.Status.BLOCKED_BY_POLICY_GATE, request.requestId(),
            request.tenantId(), reasons, decision.warnings(), null, null, null, false);
    }

    private static void log(ExecutionOutcome o, String correlationId) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("status", o.status());
        fields.put("reason_codes", o.reasonCodes());
        fields.put("warning_count", o.warnings().size());
        fields.put("provider_invoked", o.providerInvoked());
        // Provider-reported finish reason (null = no provider result), and whether the provider itself
        // stopped at the output-token limit. Distinct from OUTPUT_VALIDATED, which reports only EAIOC's own
        // truncation. Evidence only: it does not change status.
        fields.put("provider_finish_reason", o.providerFinishReason());
        fields.put("provider_output_truncated", o.providerOutputTruncated());
        // What the adapter could establish about execution after a provider failure (null = no provider failure):
        // DEFINITELY_NOT_EXECUTED (resubmittable), OUTCOME_UNCERTAIN (id consumed, usage unknown) or NON_RETRYABLE.
        fields.put("provider_failure_class", o.providerFailureClassification());
        fields.put("ledger_entry_verified",
            o.producedEntry() == null ? null : o.producedEntry().entry().verified());
        String line = "event_type=CENTRAL_EXECUTION_COMPLETED component_id=CENTRAL-EXECUTION "
            + "message=\"central execution finished\" tenant_id={} request_id={} correlation_id={} "
            + "span_id={} parent_span_id=null fields={}";
        if (o.status() == ExecutionOutcome.Status.COMPLETED && !o.providerOutputTruncated()) {
            LOG.info(line, o.tenantId(), o.requestId(), correlationId, UUID.randomUUID(), fields);
        } else {
            LOG.warn(line, o.tenantId(), o.requestId(), correlationId, UUID.randomUUID(), fields);
        }
    }
}
