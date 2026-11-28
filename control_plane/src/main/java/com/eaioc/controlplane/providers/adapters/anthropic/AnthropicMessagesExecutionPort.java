package com.eaioc.controlplane.providers.adapters.anthropic;

import com.eaioc.controlplane.providers.adapters.ExecutionFailureException;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionProviderException;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionTimeoutException;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import java.io.IOException;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The first real provider adapter: one {@link ExecutionPort} over the Anthropic Messages HTTP API, with
 * no vendor SDK. It is the only place that knows the wire format; core code depends on {@link ExecutionPort}
 * only (root rule 1). {@code ADR-0005} stays {@code PROPOSED}; this adapter is the implementation-driven
 * evidence for it, not its ratification.
 *
 * <p><b>One call is one provider attempt: no retry, ever</b> (port contract). A request that may have
 * reached the provider is never repeated here, so a billable execution is never duplicated by the adapter;
 * whether and how to retry is a decision above this class and no such decision exists yet. Failures:
 * a timeout throws {@link ExecutionTimeoutException}; a connection failure, any non-200 status (4xx incl.
 * 429, 5xx), invalid JSON, a missing/invalid {@code content} array, or missing/invalid/negative
 * {@code input_tokens}/{@code output_tokens} throws {@link ExecutionProviderException}. <b>Usage is never
 * fabricated</b>: an unreadable usage object means no result.
 *
 * <p><b>Usage mapping (provider-reported, not estimated):</b> {@code input_tokens} → {@code inputTokens},
 * {@code output_tokens} → {@code outputTokens} (the API excludes cache tokens from {@code input_tokens});
 * {@code cache_read_input_tokens} → {@code cachedInputTokens} <i>and</i> {@code cacheReadTokens};
 * {@code cache_creation_input_tokens} → {@code cacheWriteTokens}. <b>Consequence:</b> {@code inputTokens}
 * is the provider's <em>non-cache</em> input count, not total input; no total is computed here (the
 * adapter never fabricates or sums), and the accounting layer does not present it as a total when cache
 * tokens above zero are reported. An absent optional member stays
 * {@code null}, never zero. No reasoning-token member is reported by the API, so {@code reasoningTokens}
 * stays {@code null}. Cost is never taken from the provider; it is computed by EAIOC from usage and
 * operator-configured pricing. {@code time_to_first_token} is not measured (non-streaming): {@code null}.
 *
 * <p><b>Identity.</b> The returned result carries the <em>requested</em> provider and model ids (the port
 * contract); the provider-echoed model string is not surfaced (a provider alias may differ). Finish reason:
 * {@code end_turn}/{@code stop_sequence}→STOP, {@code max_tokens}→MAX_TOKENS, {@code tool_use}→TOOL_CALLS,
 * {@code refusal}→CONTENT_FILTER, anything else→ERROR (a returned, billable result; the closed enum has no
 * other member). Only {@code text} content blocks are concatenated.
 *
 * <p><b>No content or credential in logs or exceptions.</b> Log lines carry ids, status codes and latency
 * only. Pass-through of {@code providerHints} is not implemented (hints are ignored).
 */
public final class AnthropicMessagesExecutionPort implements ExecutionPort {

    public static final String PROVIDER_ID = "anthropic";

    private static final Logger LOG = LoggerFactory.getLogger(AnthropicMessagesExecutionPort.class);
    /** Strict: duplicate keys (at any depth) and trailing tokens after the root value are rejected, not resolved. */
    private static final JsonMapper MAPPER = JsonMapper.builder()
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
        .build();

    /** Provider-supplied text surfaced to an observer must be a short, plain identifier (never free text). */
    private static final Pattern SAFE_TOKEN = Pattern.compile("[A-Za-z0-9._:\\-]{1,128}");

    /**
     * A content-free, per-attempt observation for diagnostics and evidence ({@code REM-P0.6.C-04C}). It exists
     * so an operator can see what the exchange actually produced without any of it being invented: every
     * member that the exchange did not yield is {@code null} (not captured), never a default.
     *
     * <p>Never carries the prompt, the response content, the credential or a raw body. {@code outcome} is one
     * of {@code SUCCESS}, {@code TIMEOUT}, {@code CONNECTION_FAILED}, {@code RESPONSE_TOO_LARGE},
     * {@code TRANSPORT_DEFECT}, {@code HTTP_ERROR}, {@code RESPONSE_INVALID}, {@code PROVIDER_ID_MISMATCH}.
     * {@code httpStatus} is {@code null} when no HTTP response was obtained. {@code providerRequestId} and
     * {@code providerStopReason} are the provider's own strings, surfaced only when they are short plain
     * identifiers (otherwise {@code null}). {@code latencyMs} is the adapter-measured wall-clock time of the
     * single attempt (end-to-end of the exchange, not time-to-first-token). The cache counts are the
     * provider-reported usage members, {@code null} when absent.
     *
     * <p>{@code providerServedModel} is the {@code model} string the provider echoed in a successful response,
     * surfaced only when it is a short plain identifier (otherwise, and for every non-success outcome,
     * {@code null}). It is <b>observational evidence only</b>: it is distinct from the requested model id,
     * which remains {@link ExecutionResult#modelId()} and the key for pricing; nothing in accounting reads it.
     */
    public record Observation(
        String outcome, Integer httpStatus, String providerRequestId, String providerStopReason,
        Long latencyMs, Long cacheReadInputTokens, Long cacheCreationInputTokens, String providerServedModel) {

        /** Observation without served-model evidence ({@code providerServedModel} = {@code null}). */
        public Observation(String outcome, Integer httpStatus, String providerRequestId, String providerStopReason,
                Long latencyMs, Long cacheReadInputTokens, Long cacheCreationInputTokens) {
            this(outcome, httpStatus, providerRequestId, providerStopReason, latencyMs,
                cacheReadInputTokens, cacheCreationInputTokens, null);
        }
    }

    private final AnthropicConfig config;
    private final HttpTransport transport;
    private final URI endpoint;
    private final Consumer<Observation> observer;   // nullable: no observer

    public AnthropicMessagesExecutionPort(AnthropicConfig config, HttpTransport transport) {
        this(config, transport, null);
    }

    /**
     * @param observer optional; called exactly once per {@link #invoke} that reaches the provider-id check, the
     *     transport or response parsing (success and every typed failure on those paths) with a content-free
     *     {@link Observation}. <b>Not covered:</b> an unchecked failure while building the request body
     *     (pre-existing, before the transport) and any non-typed unchecked failure from response parsing
     *     propagate unobserved. An observer that throws never changes the attempt's behavior or outcome.
     */
    public AnthropicMessagesExecutionPort(AnthropicConfig config, HttpTransport transport, Consumer<Observation> observer) {
        this.config = Objects.requireNonNull(config, "config");
        this.transport = Objects.requireNonNull(transport, "transport");
        this.endpoint = config.baseUrl().resolve("/v1/messages");
        this.observer = observer;
    }

    /** Production convenience with an observer. */
    public static AnthropicMessagesExecutionPort withJdkTransport(AnthropicConfig config, Consumer<Observation> observer) {
        return new AnthropicMessagesExecutionPort(config, new JdkHttpTransport(config.connectTimeoutMs()), observer);
    }

    private void observe(String outcome, Integer status, String requestId, String stopReason, Long latencyMs,
            Long cacheRead, Long cacheCreation) {
        observe(outcome, status, requestId, stopReason, latencyMs, cacheRead, cacheCreation, null);
    }

    private void observe(String outcome, Integer status, String requestId, String stopReason, Long latencyMs,
            Long cacheRead, Long cacheCreation, String servedModel) {
        if (observer == null) {
            return;
        }
        try {
            observer.accept(new Observation(outcome, status, safe(requestId), safe(stopReason), latencyMs,
                cacheRead, cacheCreation, safe(servedModel)));
        } catch (RuntimeException ignored) {
            // an observer must never change a billable attempt's behavior or outcome
        }
    }

    private static String safe(String providerText) {
        return providerText != null && SAFE_TOKEN.matcher(providerText).matches() ? providerText : null;
    }

    /** Production convenience: the JDK transport. */
    public static AnthropicMessagesExecutionPort withJdkTransport(AnthropicConfig config) {
        return new AnthropicMessagesExecutionPort(config, new JdkHttpTransport(config.connectTimeoutMs()));
    }

    @Override
    public ExecutionResult invoke(ExecutionRequest request) {
        Objects.requireNonNull(request, "request");
        if (!PROVIDER_ID.equals(request.providerId())) {
            // a mis-routed request must never be served and attributed to another provider
            log("PROVIDER_ID_MISMATCH", request, null, 0L);
            observe("PROVIDER_ID_MISMATCH", null, null, null, null, null, null);
            // refused locally before anything was built or transmitted: provably not executed
            throw new ExecutionProviderException(request.requestId(), request.tenantId(),
                ExecutionFailureException.Classification.DEFINITELY_NOT_EXECUTED);
        }
        String body = buildBody(request);
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("content-type", "application/json");
        headers.put("x-api-key", config.apiKey());
        headers.put("anthropic-version", config.apiVersion());

        long start = System.nanoTime();
        HttpTransport.Response response;
        try {
            response = transport.post(endpoint, headers, body, request.timeoutMs());
        } catch (HttpTransport.ConnectionNotEstablishedException e) {
            // the connection was never established, so no request was transmitted (documented JDK semantics)
            log("PROVIDER_CONNECTION_NOT_ESTABLISHED", request, null, elapsedMs(start));
            observe("CONNECTION_NOT_ESTABLISHED", null, null, null, elapsedMs(start), null, null);
            throw new ExecutionProviderException(request.requestId(), request.tenantId(),
                ExecutionFailureException.Classification.DEFINITELY_NOT_EXECUTED);
        } catch (HttpTransport.TransportTimeoutException e) {
            log("PROVIDER_TIMEOUT", request, null, elapsedMs(start));
            observe("TIMEOUT", null, null, null, elapsedMs(start), null, null);
            throw new ExecutionTimeoutException(request.requestId(), request.tenantId(), request.timeoutMs());
        } catch (HttpTransport.ResponseTooLargeException e) {
            log("PROVIDER_RESPONSE_TOO_LARGE", request, null, elapsedMs(start));
            observe("RESPONSE_TOO_LARGE", null, null, null, elapsedMs(start), null, null);
            throw new ExecutionProviderException(request.requestId(), request.tenantId());
        } catch (IOException e) {
            log("PROVIDER_CONNECTION_FAILED", request, null, elapsedMs(start));
            observe("CONNECTION_FAILED", null, null, null, elapsedMs(start), null, null);
            throw new ExecutionProviderException(request.requestId(), request.tenantId());
        } catch (RuntimeException e) {
            // An unchecked failure from a transport is not a network condition: it is a defect (or a hostile
            // transport). It stays fail-closed (a typed provider failure, nothing echoed, never a result with
            // fabricated usage) but is logged under its own event so it is not mistaken for a connection
            // problem. Only the exception class name is logged: its message could carry credential or prompt.
            log("PROVIDER_TRANSPORT_DEFECT", request, null, elapsedMs(start));
            LOG.error("event_type=PROVIDER_TRANSPORT_DEFECT component_id=PROVIDER-ADAPTER exception_class={} "
                + "tenant_id={} request_id={}", e.getClass().getName(), request.tenantId(), request.requestId());
            observe("TRANSPORT_DEFECT", null, null, null, elapsedMs(start), null, null);
            throw new ExecutionProviderException(request.requestId(), request.tenantId());
        }
        long latencyMs = elapsedMs(start);

        if (response == null || response.status() != 200 || response.body() == null) {
            log("PROVIDER_HTTP_ERROR", request, response == null ? null : response.status(), latencyMs);
            observe("HTTP_ERROR", response == null ? null : response.status(),
                response == null ? null : response.providerRequestId(), null, latencyMs, null, null);
            throw new ExecutionProviderException(request.requestId(), request.tenantId(),
                httpFailureClassification(response == null ? null : response.status()));
        }
        ExecutionResult result;
        try {
            result = parse(request, response.body(), latencyMs);
        } catch (ExecutionProviderException e) {
            log("PROVIDER_RESPONSE_INVALID", request, response.status(), latencyMs);
            observe("RESPONSE_INVALID", response.status(), response.providerRequestId(), null, latencyMs, null, null);
            throw e;
        }
        observe("SUCCESS", response.status(), response.providerRequestId(), rawStopReason(response.body()), latencyMs,
            result.cacheReadTokens(), result.cacheWriteTokens(), rawServedModel(response.body()));
        return result;
    }

    /**
     * Classification of a non-success HTTP answer. Deliberately narrow: only the client-error statuses whose
     * standard HTTP meaning (RFC 9110 section 15.5) is "this request, as sent, will not be accepted" are
     * {@code NON_RETRYABLE}: 400, 401, 403, 404 and 413. That is HTTP-standard reasoning, <b>not</b> verified
     * Anthropic billing or execution semantics, so it claims nothing about whether execution or cost
     * occurred. Everything else (429, any 5xx including 529, any other status, a non-200 success shape, no
     * response at all) stays {@code OUTCOME_UNCERTAIN}: nothing in this repository establishes that those were
     * not executed, and 429/5xx in particular are transient and ambiguous.
     */
    static ExecutionFailureException.Classification httpFailureClassification(Integer status) {
        if (status != null && (status == 400 || status == 401 || status == 403 || status == 404 || status == 413)) {
            return ExecutionFailureException.Classification.NON_RETRYABLE;
        }
        return ExecutionFailureException.Classification.OUTCOME_UNCERTAIN;
    }

    /** The provider-echoed {@code model} string from an already-validated body (null when absent or not a string). */
    private static String rawServedModel(String body) {
        try {
            return stringOrNull(MAPPER.readTree(body).path("model"));
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** The provider's own {@code stop_reason} string from an already-validated body (null when absent). */
    private static String rawStopReason(String body) {
        try {
            return stringOrNull(MAPPER.readTree(body).path("stop_reason"));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String buildBody(ExecutionRequest request) {
        ObjectNode root = MAPPER.createObjectNode();
        root.put("model", request.modelId());
        root.put("max_tokens", request.maxOutputTokens() != null ? request.maxOutputTokens() : config.defaultMaxTokens());
        ArrayNode messages = root.putArray("messages");
        ObjectNode user = messages.addObject();
        user.put("role", "user");
        user.put("content", request.promptContent());
        return MAPPER.writeValueAsString(root);
    }

    private ExecutionResult parse(ExecutionRequest request, String body, long latencyMs) {
        JsonNode root;
        try {
            root = MAPPER.readTree(body);
        } catch (JacksonException e) {
            throw invalid(request);
        }
        if (root == null || !root.isObject()) {
            throw invalid(request);
        }
        JsonNode contentNode = root.path("content");
        if (!contentNode.isArray()) {
            throw invalid(request);
        }
        StringBuilder text = new StringBuilder();
        for (JsonNode block : contentNode) {
            if ("text".equals(stringOrNull(block.path("type"))) && block.path("text").isString()) {
                text.append(block.path("text").asString());
            }
        }

        JsonNode usage = root.path("usage");
        Long input = nonNegativeIntegral(usage.path("input_tokens"));
        Long output = nonNegativeIntegral(usage.path("output_tokens"));
        if (!usage.isObject() || input == null || output == null) {
            throw invalid(request);
        }
        Long cacheRead = optionalNonNegative(usage, "cache_read_input_tokens", request);
        Long cacheWrite = optionalNonNegative(usage, "cache_creation_input_tokens", request);

        ExecutionUsage executionUsage = new ExecutionUsage(input, output, cacheRead, null);
        return new ExecutionResult(request.requestId(), request.providerId(), request.modelId(), text.toString(),
            finishReason(stringOrNull(root.path("stop_reason"))), executionUsage, latencyMs, null,
            cacheRead, cacheWrite);
    }

    private static Long optionalNonNegative(JsonNode usage, String name, ExecutionRequest request) {
        JsonNode node = usage.path(name);
        if (node.isMissingNode() || node.isNull()) {
            return null;
        }
        Long value = nonNegativeIntegral(node);
        if (value == null) {
            throw invalid(request);
        }
        return value;
    }

    private static Long nonNegativeIntegral(JsonNode node) {
        if (node == null || !node.isIntegralNumber() || !node.canConvertToLong()) {
            return null;
        }
        long v = node.longValue();
        return v < 0 ? null : v;
    }

    private static String stringOrNull(JsonNode node) {
        return node != null && node.isString() ? node.asString() : null;
    }

    private static ExecutionResult.FinishReason finishReason(String stopReason) {
        if (stopReason == null) {
            return ExecutionResult.FinishReason.ERROR;
        }
        return switch (stopReason) {
            case "end_turn", "stop_sequence" -> ExecutionResult.FinishReason.STOP;
            case "max_tokens" -> ExecutionResult.FinishReason.MAX_TOKENS;
            case "tool_use" -> ExecutionResult.FinishReason.TOOL_CALLS;
            case "refusal" -> ExecutionResult.FinishReason.CONTENT_FILTER;
            default -> ExecutionResult.FinishReason.ERROR;
        };
    }

    private static ExecutionProviderException invalid(ExecutionRequest request) {
        return new ExecutionProviderException(request.requestId(), request.tenantId());
    }

    private static long elapsedMs(long startNanos) {
        return Math.max(0L, (System.nanoTime() - startNanos) / 1_000_000L);
    }

    /** Content-free diagnostic: ids, status and latency only. */
    private static void log(String event, ExecutionRequest request, Integer status, long latencyMs) {
        LOG.warn("event_type={} component_id=PROVIDER-ADAPTER message=\"provider attempt did not return a usable result\" "
                + "tenant_id={} request_id={} correlation_id={} span_id={} parent_span_id=null fields={}",
            event, request.tenantId(), request.requestId(), request.costTrackingId(), UUID.randomUUID(),
            Map.of("http_status", status == null ? "none" : status, "latency_ms", latencyMs));
    }
}
