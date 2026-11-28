package com.eaioc.controlplane.providers.adapters.anthropic;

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

    private final AnthropicConfig config;
    private final HttpTransport transport;
    private final URI endpoint;

    public AnthropicMessagesExecutionPort(AnthropicConfig config, HttpTransport transport) {
        this.config = Objects.requireNonNull(config, "config");
        this.transport = Objects.requireNonNull(transport, "transport");
        this.endpoint = config.baseUrl().resolve("/v1/messages");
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
            throw new ExecutionProviderException(request.requestId(), request.tenantId());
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
        } catch (HttpTransport.TransportTimeoutException e) {
            log("PROVIDER_TIMEOUT", request, null, elapsedMs(start));
            throw new ExecutionTimeoutException(request.requestId(), request.tenantId(), request.timeoutMs());
        } catch (HttpTransport.ResponseTooLargeException e) {
            log("PROVIDER_RESPONSE_TOO_LARGE", request, null, elapsedMs(start));
            throw new ExecutionProviderException(request.requestId(), request.tenantId());
        } catch (IOException e) {
            log("PROVIDER_CONNECTION_FAILED", request, null, elapsedMs(start));
            throw new ExecutionProviderException(request.requestId(), request.tenantId());
        } catch (RuntimeException e) {
            // An unchecked failure from a transport is not a network condition: it is a defect (or a hostile
            // transport). It stays fail-closed (a typed provider failure, nothing echoed, never a result with
            // fabricated usage) but is logged under its own event so it is not mistaken for a connection
            // problem. Only the exception class name is logged: its message could carry credential or prompt.
            log("PROVIDER_TRANSPORT_DEFECT", request, null, elapsedMs(start));
            LOG.error("event_type=PROVIDER_TRANSPORT_DEFECT component_id=PROVIDER-ADAPTER exception_class={} "
                + "tenant_id={} request_id={}", e.getClass().getName(), request.tenantId(), request.requestId());
            throw new ExecutionProviderException(request.requestId(), request.tenantId());
        }
        long latencyMs = elapsedMs(start);

        if (response == null || response.status() != 200 || response.body() == null) {
            log("PROVIDER_HTTP_ERROR", request, response == null ? null : response.status(), latencyMs);
            throw new ExecutionProviderException(request.requestId(), request.tenantId());
        }
        try {
            return parse(request, response.body(), latencyMs);
        } catch (ExecutionProviderException e) {
            log("PROVIDER_RESPONSE_INVALID", request, response.status(), latencyMs);
            throw e;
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
