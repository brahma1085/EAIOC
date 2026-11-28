package com.eaioc.controlplane.providers.adapters.anthropic;

import java.net.URI;
import java.util.Map;
import java.util.Objects;

/**
 * Operator-supplied configuration of the single real provider adapter (MVP vertical slice). Nothing here
 * has a hard-coded credential, endpoint secret or price; the credential is read from the environment
 * by {@link #fromEnvironment} and is never rendered by {@link #toString()}.
 *
 * <p>Environment variables: {@code EAIOC_ANTHROPIC_API_KEY} (required), {@code EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS}
 * (required: the provider API requires an output cap on every request, and EAIOC invents none),
 * {@code EAIOC_ANTHROPIC_BASE_URL} (optional, default {@value #DEFAULT_BASE_URL}), {@code EAIOC_ANTHROPIC_VERSION}
 * (optional, default {@value #DEFAULT_API_VERSION}), {@code EAIOC_ANTHROPIC_CONNECT_TIMEOUT_MS}
 * (optional, default 5000).
 *
 * <p><b>Endpoint safety.</b> {@link #fromEnvironment} refuses any {@code EAIOC_ANTHROPIC_BASE_URL} other than the
 * official origin unless {@code EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL=true} is also set, so the API key
 * is never silently sent to another host. Redirects are never followed by the transport. The constructor
 * (used by tests and by code that builds the record deliberately) keeps only the structural rules below.
 * {@code anthropic-version} defaults to {@value #DEFAULT_API_VERSION} (still valid; the newest published
 * version is {@code 2026-10-21}, see the operator guide - not adopted here because that is a deliberate,
 * separate decision).
 *
 * <p>A non-HTTPS base URL is accepted only for a loopback host (a local test server); anything else
 * would send the credential in clear text and is rejected.
 */
public record AnthropicConfig(
    URI baseUrl,
    String apiKey,
    String apiVersion,
    int defaultMaxTokens,
    int connectTimeoutMs
) {

    public static final String DEFAULT_BASE_URL = "https://api.anthropic.com";
    public static final String DEFAULT_API_VERSION = "2023-06-01";

    public AnthropicConfig {
        Objects.requireNonNull(baseUrl, "baseUrl");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("an API key is required");
        }
        if (apiVersion == null || apiVersion.isBlank()) {
            throw new IllegalArgumentException("apiVersion must be non-blank");
        }
        if (defaultMaxTokens < 1) {
            throw new IllegalArgumentException("defaultMaxTokens must be at least 1");
        }
        if (connectTimeoutMs < 1) {
            throw new IllegalArgumentException("connectTimeoutMs must be positive");
        }
        requireHeaderSafe(apiKey, "apiKey");
        requireHeaderSafe(apiVersion, "apiVersion");
        String path = baseUrl.getRawPath();
        if (baseUrl.getRawUserInfo() != null || baseUrl.getRawQuery() != null || baseUrl.getRawFragment() != null
                || (path != null && !path.isEmpty() && !"/".equals(path))) {
            throw new IllegalArgumentException("baseUrl must be a bare origin (no path, user info, query or fragment)");
        }
        String scheme = baseUrl.getScheme();
        String host = baseUrl.getHost();
        boolean loopback = "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "[::1]".equals(host);
        if (host == null || !("https".equalsIgnoreCase(scheme) || ("http".equalsIgnoreCase(scheme) && loopback))) {
            throw new IllegalArgumentException("baseUrl must be https (http is allowed only for a loopback host)");
        }
    }

    /** Header values must be printable ASCII: a CR/LF or control character would be header injection or a runtime failure. */
    private static void requireHeaderSafe(String value, String name) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < 0x21 || c > 0x7E) {
                throw new IllegalArgumentException(name + " must contain only printable non-space ASCII characters");
            }
        }
    }

    /** Builds the configuration from environment-style variables; fails closed with a content-free message. */
    public static AnthropicConfig fromEnvironment(Map<String, String> env) {
        Objects.requireNonNull(env, "env");
        String key = env.get("EAIOC_ANTHROPIC_API_KEY");
        String maxTokens = env.get("EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS");
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("EAIOC_ANTHROPIC_API_KEY is not set");
        }
        if (maxTokens == null || maxTokens.isBlank()) {
            throw new IllegalArgumentException("EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS is not set");
        }
        String baseUrlText = env.get("EAIOC_ANTHROPIC_BASE_URL");
        if (baseUrlText != null && !baseUrlText.isBlank() && !sameOrigin(baseUrlText.trim(), DEFAULT_BASE_URL)
                && !"true".equals(env.get("EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL"))) {
            // The credential is sent to whatever host this names. A non-production endpoint (gateway, proxy,
            // local test server) must be a deliberate, second, explicit setting - a stray or injected base-URL
            // variable alone never redirects the API key. The message does not echo the URL or the key.
            throw new IllegalArgumentException(
                "EAIOC_ANTHROPIC_BASE_URL is not the official endpoint; set EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL=true to confirm");
        }
        try {
            return new AnthropicConfig(
                URI.create(baseUrlText == null || baseUrlText.isBlank() ? DEFAULT_BASE_URL : baseUrlText.trim()),
                key,
                env.getOrDefault("EAIOC_ANTHROPIC_VERSION", DEFAULT_API_VERSION),
                Integer.parseInt(maxTokens.trim()),
                Integer.parseInt(env.getOrDefault("EAIOC_ANTHROPIC_CONNECT_TIMEOUT_MS", "5000").trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("a numeric EAIOC_ANTHROPIC_* setting is not a valid integer");
        }
    }

    /** True only when both parse as URIs and have equal scheme, host and port (path is already restricted to root). */
    private static boolean sameOrigin(String candidate, String reference) {
        try {
            URI a = URI.create(candidate);
            URI b = URI.create(reference);
            return a.getScheme() != null && a.getHost() != null
                && a.getScheme().equalsIgnoreCase(b.getScheme())
                && a.getHost().equalsIgnoreCase(b.getHost())
                && a.getPort() == b.getPort();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Never renders the credential. */
    @Override
    public String toString() {
        return "AnthropicConfig[baseUrl=" + baseUrl + ", apiKey=<redacted>, apiVersion=" + apiVersion
            + ", defaultMaxTokens=" + defaultMaxTokens + ", connectTimeoutMs=" + connectTimeoutMs + "]";
    }
}
