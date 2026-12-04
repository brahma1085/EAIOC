package com.eaioc.controlplane.providers.adapters.anthropic;

import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ProviderFactory;
import com.eaioc.controlplane.providers.adapters.ProviderSelectionException;
import java.util.List;
import java.util.Map;

/**
 * Registration of the existing adapter with the provider extension point ({@code REM-P0.6.C-05}).
 * Construction has no side effects; settings and the credential are read only by {@link #create}.
 *
 * <p>Every setting listed in {@link #REQUIRED_SETTINGS} must be present and non-blank: the built-in
 * defaults of {@link AnthropicConfig} are never reached through this factory. The existing endpoint
 * opt-in rule of {@link AnthropicConfig#fromEnvironment} still applies.
 */
public final class AnthropicProviderFactory implements ProviderFactory {

    static final List<String> REQUIRED_SETTINGS = List.of(
        "EAIOC_ANTHROPIC_API_KEY",
        "EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS",
        "EAIOC_ANTHROPIC_BASE_URL",
        "EAIOC_ANTHROPIC_VERSION",
        "EAIOC_ANTHROPIC_CONNECT_TIMEOUT_MS");

    public AnthropicProviderFactory() {
    }

    @Override
    public String providerId() {
        return AnthropicMessagesExecutionPort.PROVIDER_ID;
    }

    @Override
    public ExecutionPort create(Map<String, String> environment) {
        for (String name : REQUIRED_SETTINGS) {
            String value = environment.get(name);
            if (value == null || value.isBlank()) {
                throw new ProviderSelectionException(ProviderSelectionException.Reason.CREATION_FAILED);
            }
        }
        try {
            return AnthropicMessagesExecutionPort.withJdkTransport(AnthropicConfig.fromEnvironment(environment));
        } catch (RuntimeException invalid) {
            // the original message is not propagated: it is derived from environment settings
            throw new ProviderSelectionException(ProviderSelectionException.Reason.CREATION_FAILED);
        }
    }
}
