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
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.core.ObjectReadContext;
import tools.jackson.core.StreamReadConstraints;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.json.JsonFactory;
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
 * {@code null}, never zero. Cost is never taken from the provider; it is computed by EAIOC from usage and
 * operator-configured pricing. {@code time_to_first_token} is not measured (non-streaming): {@code null}.
 *
 * <p><b>Reasoning tokens ({@code REM-P0.6.C-06}).</b> {@code usage.output_tokens_details.thinking_tokens} →
 * {@code reasoningTokens}, declared {@code INCLUDED_IN_OUTPUT}: it is a breakdown of {@code output_tokens},
 * never an addition to it. The detail is optional. Absent or null stays {@code null}; an explicit zero stays
 * zero. A value that is not a non-negative integer fitting a {@code long} and no greater than
 * {@code output_tokens} (or a details member that is not an object) is dropped with one content-free warning,
 * and the billed response is still returned.
 *
 * <p><b>Bounded fallback for an unparsable optional detail.</b> The strict mapper is the only parser that can
 * accept a response and runs first. Only if it fails with a parser exception, one separate bounded scanner
 * looks for exactly one root {@code usage} object holding exactly one direct {@code output_tokens_details}
 * member and requires the whole document to be tokenizable up to its root close and end of input. If (and only
 * if) that member is uniquely identified and syntactically complete, its value, and nothing else, is replaced
 * by {@code null} in a copy of the text, and that complete copy must then pass the unchanged strict mapper and
 * the usual mandatory validation. The detail is then dropped (never zero) with the same single warning, which
 * is emitted only after all validation has succeeded. This tolerates, for example, a numeric token over the
 * strict parser's length limit, or a duplicate key, <em>inside that one optional value</em> and nowhere else:
 * malformed JSON, an ambiguous or missing target, and any invalid content outside the exact target still
 * reject the response. The scanner's number-length limit (4,194,304) is aligned with
 * {@code JdkHttpTransport}'s 4 MiB body cap; another {@code HttpTransport} need not enforce that cap, and a
 * scanner limit failure simply declines. The provider's own response-size limits are not known here.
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

    /**
     * The bounded scanner's own factory (never the strict mapper's, which is not reconfigured). Every feature
     * flag is the strict factory's (parity is pinned by a test); the constraints are pinned explicitly and
     * differ from the strict ones only in the number-length limit, so that a token the strict parser refuses
     * can still be tokenized and skipped. Duplicate detection is deliberately off here: duplicates inside the
     * discarded value must be tolerable, and the final strict parse rejects every duplicate that remains.
     */
    private static final JsonFactory LOCATOR_FACTORY = JsonFactory.builder()
        .streamReadConstraints(StreamReadConstraints.builder()
            .maxNestingDepth(500)
            .maxStringLength(100_000_000)
            .maxNameLength(50_000)
            .maxDocumentLength(-1L)
            .maxTokenCount(-1L)
            .maxNumberLength(4_194_304)
            .build())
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
        JsonNode root;
        try {
            // per-invocation holder (a local, never a field): true when the optional detail had to be discarded
            boolean[] detailDropped = new boolean[1];
            root = acceptedTree(request, response.body(), detailDropped);
            result = parse(request, root, latencyMs, detailDropped[0]);
        } catch (ExecutionProviderException e) {
            log("PROVIDER_RESPONSE_INVALID", request, response.status(), latencyMs);
            observe("RESPONSE_INVALID", response.status(), response.providerRequestId(), null, latencyMs, null, null);
            throw e;
        }
        observe("SUCCESS", response.status(), response.providerRequestId(), rawStopReason(root), latencyMs,
            result.cacheReadTokens(), result.cacheWriteTokens(), rawServedModel(root));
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

    /** The provider-echoed {@code model} string from the accepted tree (null when absent or not a string). */
    private static String rawServedModel(JsonNode root) {
        return stringOrNull(root.path("model"));
    }

    /** The provider's own {@code stop_reason} string from the accepted tree (null when absent). */
    private static String rawStopReason(JsonNode root) {
        return stringOrNull(root.path("stop_reason"));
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

    /**
     * The strict mapper is the only parser that accepts a response. If it fails with a parser exception, one
     * bounded fallback may remove the single optional {@code output_tokens_details} value (see the class
     * Javadoc) and the complete result is then re-submitted to the same strict mapper; any other outcome is the
     * ordinary invalid-response failure. At most one fallback attempt is made.
     */
    private static JsonNode acceptedTree(ExecutionRequest request, String body, boolean[] detailDropped) {
        try {
            return MAPPER.readTree(body);
        } catch (JacksonException strictFailure) {
            int[] range = locateOptionalDetail(body);
            if (range == null) {
                throw invalid(request);
            }
            String sanitized = body.substring(0, range[0]) + "null" + body.substring(range[1]);
            try {
                JsonNode tree = MAPPER.readTree(sanitized);
                detailDropped[0] = true;
                return tree;
            } catch (JacksonException e) {
                throw invalid(request);
            }
        }
    }

    /**
     * Independent bounded scanner: the UTF-16 range {@code [start, end)} of the value of the one direct
     * {@code output_tokens_details} member of the one root {@code usage} object, or {@code null} (decline).
     * It never accepts anything itself. It declines unless the document is a root object that tokenizes
     * completely, to its root close and then to end of input, with exactly one root {@code usage} (an object)
     * and exactly one direct {@code output_tokens_details} member in it. Member names are matched only as
     * property-name tokens at those two exact nesting positions; any parser exception declines.
     */
    private static int[] locateOptionalDetail(String body) {
        try (JsonParser p = LOCATOR_FACTORY.createParser(ObjectReadContext.empty(), body)) {
            if (p.nextToken() != JsonToken.START_OBJECT) {
                return null;
            }
            int usageMembers = 0;
            int detailMembers = 0;
            long start = -1;
            long end = -1;
            JsonToken kind = null;
            while (p.nextToken() == JsonToken.PROPERTY_NAME) {
                boolean isUsage = "usage".equals(p.currentName());
                JsonToken value = p.nextToken();
                if (!isUsage) {
                    p.skipChildren();
                    continue;
                }
                usageMembers++;
                if (value != JsonToken.START_OBJECT) {
                    return null;
                }
                while (p.nextToken() == JsonToken.PROPERTY_NAME) {
                    boolean isDetail = "output_tokens_details".equals(p.currentName());
                    JsonToken v = p.nextToken();
                    if (!isDetail) {
                        p.skipChildren();
                        continue;
                    }
                    detailMembers++;
                    kind = v;
                    start = p.currentTokenLocation().getCharOffset();
                    if (v == JsonToken.START_OBJECT || v == JsonToken.START_ARRAY) {
                        p.skipChildren();       // returning normally is not proof of completeness: keep scanning
                    } else if (v == JsonToken.VALUE_STRING) {
                        p.finishToken();
                    }
                    end = p.currentLocation().getCharOffset();
                }
                if (p.currentToken() != JsonToken.END_OBJECT) {
                    return null;                // usage object not closed (or document ended)
                }
            }
            if (p.currentToken() != JsonToken.END_OBJECT || p.nextToken() != null) {
                return null;                    // root not closed, or anything after the root value
            }
            if (usageMembers != 1 || detailMembers != 1 || !exactRange(body, kind, start, end)) {
                return null;
            }
            return new int[] {(int) start, (int) end};
        } catch (JacksonException e) {
            return null;
        }
    }

    /**
     * Defensive boundary check of a scanner range on the same String (never identity proof): in bounds, the
     * first and last code units fit the token kind, a name separator precedes it and a member or object
     * delimiter follows it.
     */
    private static boolean exactRange(String body, JsonToken kind, long start, long end) {
        if (kind == null || start < 0 || start >= end || end > body.length()) {
            return false;
        }
        int s = (int) start;
        int e = (int) end;
        char first = body.charAt(s);
        char last = body.charAt(e - 1);
        boolean shape = switch (kind) {
            case START_OBJECT -> first == '{' && last == '}';
            case START_ARRAY -> first == '[' && last == ']';
            case VALUE_STRING -> first == '"' && last == '"' && e - s >= 2;
            case VALUE_NUMBER_INT, VALUE_NUMBER_FLOAT -> (first == '-' || (first >= '0' && first <= '9'))
                && last >= '0' && last <= '9';
            case VALUE_TRUE -> body.startsWith("true", s) && e - s == 4;
            case VALUE_FALSE -> body.startsWith("false", s) && e - s == 5;
            case VALUE_NULL -> body.startsWith("null", s) && e - s == 4;
            default -> false;
        };
        if (!shape) {
            return false;
        }
        int before = s - 1;
        while (before >= 0 && Character.isWhitespace(body.charAt(before))) {
            before--;
        }
        int after = e;
        while (after < body.length() && Character.isWhitespace(body.charAt(after))) {
            after++;
        }
        return before >= 0 && body.charAt(before) == ':'
            && after < body.length() && (body.charAt(after) == ',' || body.charAt(after) == '}');
    }

    private ExecutionResult parse(ExecutionRequest request, JsonNode root, long latencyMs, boolean detailDropped) {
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

        ExecutionUsage executionUsage = new ExecutionUsage(input, output, cacheRead,
            detailDropped ? droppedDetail(request) : reasoningTokens(request, usage, output),
            ExecutionUsage.ReasoningInclusion.INCLUDED_IN_OUTPUT);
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

    /**
     * The optional {@code thinking_tokens} breakdown of {@code output_tokens}. Unlike a cache member, an
     * unusable value never rejects the billed response: it is dropped (never zero) with one warning.
     */
    private static Long reasoningTokens(ExecutionRequest request, JsonNode usage, long outputTokens) {
        JsonNode details = usage.path("output_tokens_details");
        if (details.isMissingNode() || details.isNull()) {
            return null;
        }
        if (details.isObject()) {
            JsonNode node = details.path("thinking_tokens");
            if (node.isMissingNode() || node.isNull()) {
                return null;
            }
            Long value = nonNegativeIntegral(node);
            if (value != null && value <= outputTokens) {
                return value;
            }
        }
        return droppedDetail(request);
    }

    /** The single warning path for an optional detail that is not used; the value is unknown (null), never zero. */
    private static Long droppedDetail(ExecutionRequest request) {
        LOG.warn("event_type=PROVIDER_USAGE_DETAIL_INVALID component_id=PROVIDER-ADAPTER "
                + "message=\"optional usage detail ignored\" tenant_id={} request_id={} correlation_id={} span_id={} "
                + "parent_span_id=null fields={}",
            request.tenantId(), request.requestId(), request.costTrackingId(), UUID.randomUUID(),
            Map.of("member", "output_tokens_details"));
        return null;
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
