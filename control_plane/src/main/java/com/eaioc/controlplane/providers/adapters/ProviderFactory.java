package com.eaioc.controlplane.providers.adapters;

import java.util.HashMap;
import java.util.Map;
import java.util.ServiceLoader;

/**
 * Interim, provider-neutral extension point for choosing one provider by configuration
 * ({@code REM-P0.6.C-05}, decision H2; {@code ADR-0005} stays {@code PROPOSED}). Implementations are
 * registered for {@link ServiceLoader}; each needs a public no-argument constructor without side
 * effects and reads its settings only in {@link #create}.
 *
 * <p>Selection fails closed: there is never a default provider and never a fallback.
 */
public interface ProviderFactory {

    /** The stable id an operator selects this provider by. */
    String providerId();

    /** Builds the port from environment-style settings. Any failure refuses the selection. */
    ExecutionPort create(Map<String, String> environment);

    /**
     * Returns the single registered factory with the given id without creating anything. A blank id, an
     * unknown id, a duplicate id anywhere in the registrations, or any broken registration refuses.
     */
    static ProviderFactory select(String providerId, ClassLoader loader) {
        if (providerId == null || providerId.isBlank()) {
            throw new ProviderSelectionException(ProviderSelectionException.Reason.NO_PROVIDER_SELECTED);
        }
        Map<String, ProviderFactory> byId = new HashMap<>();
        try {
            for (ProviderFactory factory : ServiceLoader.load(ProviderFactory.class, loader)) {
                String id = factory.providerId();
                if (id == null || id.isBlank()) {
                    throw new ProviderSelectionException(ProviderSelectionException.Reason.REGISTRATION_BROKEN);
                }
                if (byId.put(id, factory) != null) {
                    throw new ProviderSelectionException(ProviderSelectionException.Reason.DUPLICATE_PROVIDER_ID);
                }
            }
        } catch (ProviderSelectionException refusal) {
            throw refusal;
        } catch (RuntimeException | Error broken) {
            // ServiceConfigurationError, linkage errors and failing constructors all refuse the whole selection.
            throw new ProviderSelectionException(ProviderSelectionException.Reason.REGISTRATION_BROKEN);
        }
        ProviderFactory selected = byId.get(providerId);
        if (selected == null) {
            throw new ProviderSelectionException(ProviderSelectionException.Reason.UNKNOWN_PROVIDER);
        }
        return selected;
    }

    /** {@link #select} followed by {@link #create}; a creation failure or a null port refuses. */
    static ExecutionPort open(String providerId, Map<String, String> environment, ClassLoader loader) {
        ProviderFactory factory = select(providerId, loader);
        ExecutionPort port;
        try {
            port = factory.create(environment);
        } catch (RuntimeException | Error failure) {
            throw new ProviderSelectionException(ProviderSelectionException.Reason.CREATION_FAILED);
        }
        if (port == null) {
            throw new ProviderSelectionException(ProviderSelectionException.Reason.CREATION_FAILED);
        }
        return port;
    }
}
