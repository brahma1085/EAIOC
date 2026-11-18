package com.eaioc.controlplane.providers.adapters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;

/**
 * {@code REM-P0.5.C-01} Deliverable (2): unit-local typed failures for provider error and timeout. The
 * structure tests pin the Architect pre-flight condition that no free-text or cause path is offered:
 * no constructor accepts a message or a cause, so the API gives neither prompt content nor a vendor
 * exception a way into a failure (a structural limit, not a proof about the identifier strings a caller
 * supplies).
 */
class ExecutionFailureTest {

    @Test
    void theFailuresShareOneAbstractBase_andNeitherSubclassIsExtensible() {
        assertThat(Modifier.isAbstract(ExecutionFailureException.class.getModifiers())).isTrue();
        assertThat(ExecutionFailureException.class.isSealed()).isTrue();
        assertThat(ExecutionFailureException.class.getPermittedSubclasses())
            .containsExactlyInAnyOrder(ExecutionProviderException.class, ExecutionTimeoutException.class);
        // the only constructor that accepts a message is package-private: no outside code can compose one
        for (Constructor<?> constructor : ExecutionFailureException.class.getDeclaredConstructors()) {
            assertThat(Modifier.isPublic(constructor.getModifiers()) || Modifier.isProtected(constructor.getModifiers()))
                .isFalse();
        }
        assertThat(ExecutionProviderException.class.getSuperclass()).isEqualTo(ExecutionFailureException.class);
        assertThat(ExecutionTimeoutException.class.getSuperclass()).isEqualTo(ExecutionFailureException.class);
        assertThat(Modifier.isFinal(ExecutionProviderException.class.getModifiers())).isTrue();
        assertThat(Modifier.isFinal(ExecutionTimeoutException.class.getModifiers())).isTrue();
        assertThat(RuntimeException.class).isAssignableFrom(ExecutionFailureException.class);
    }

    @Test
    void noConstructorAcceptsFreeTextBeyondIdentifiers_orACause() {
        // identifiers are Strings, timeoutMs is an int; there is no message parameter and no Throwable
        for (Class<?> type : new Class<?>[] {
            ExecutionFailureException.class, ExecutionProviderException.class, ExecutionTimeoutException.class}) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                for (Class<?> parameter : constructor.getParameterTypes()) {
                    assertThat(Throwable.class.isAssignableFrom(parameter))
                        .as("%s must have no cause parameter", type.getSimpleName()).isFalse();
                    assertThat(parameter == String.class || parameter == int.class)
                        .as("%s parameter %s must be an identifier (String) or the int timeout",
                            type.getSimpleName(), parameter.getSimpleName()).isTrue();
                }
            }
        }
        // the provider failure takes exactly (requestId, tenantId); the timeout adds the int timeout
        assertThat(ExecutionProviderException.class.getConstructors()[0].getParameterCount()).isEqualTo(2);
        assertThat(ExecutionTimeoutException.class.getConstructors()[0].getParameterCount()).isEqualTo(3);
    }

    @Test
    void providerFailure_carriesIdentifiersAndAFixedContentFreeMessage() {
        ExecutionProviderException failure = new ExecutionProviderException("request-1", "tenant-a");

        assertThat(failure.requestId()).isEqualTo("request-1");
        assertThat(failure.tenantId()).isEqualTo("tenant-a");
        assertThat(failure.getMessage()).contains("request-1").contains("tenant-a").contains("no result");
        assertThat(failure.getCause()).isNull();
    }

    @Test
    void timeoutFailure_carriesTheElapsedTimeout() {
        ExecutionTimeoutException timeout = new ExecutionTimeoutException("request-1", "tenant-a", 1_500);

        assertThat(timeout.timeoutMs()).isEqualTo(1_500);
        assertThat(timeout.getMessage()).contains("1500").contains("request-1").contains("tenant-a");
        assertThat(timeout.getCause()).isNull();
    }

    @Test
    void aFailureWithoutIdentifiers_isRejected() {
        assertThatThrownBy(() -> new ExecutionProviderException(null, "tenant-a")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ExecutionProviderException("request-1", null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ExecutionTimeoutException(null, "tenant-a", 1))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void everyFailureTypeDeclaresASerialVersionUid() throws Exception {
        for (Class<?> type : new Class<?>[] {
            ExecutionFailureException.class, ExecutionProviderException.class,
            ExecutionTimeoutException.class, MissingTenantIdException.class}) {
            java.lang.reflect.Field uid = type.getDeclaredField("serialVersionUID");
            uid.setAccessible(true);
            assertThat(uid.getLong(null)).isEqualTo(1L);
        }
    }

    @Test
    void noNewControlPlaneErrorCodeIsInvolved_theFailuresAreUnitLocalRuntimeExceptions() {
        assertThat(ExecutionFailureException.class.getPackageName()).isEqualTo("com.eaioc.controlplane.providers.adapters");
        assertThat(RuntimeException.class).isAssignableFrom(ExecutionFailureException.class);
        assertThat(RuntimeException.class).isAssignableFrom(MissingTenantIdException.class);
    }
}
