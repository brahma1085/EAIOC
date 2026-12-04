package com.eaioc.controlplane.providers.adapters;

import static org.assertj.core.api.Assertions.assertThat;

import com.eaioc.controlplane.providers.adapters.ProviderSelectionException.Reason;
import com.eaioc.controlplane.providers.adapters.anthropic.AnthropicProviderFactory;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Every fail-closed case of provider selection and creation ({@code REM-P0.6.C-05}). No network call. */
public class ProviderSelectionTest {

    @TempDir
    Path dir;

    private static final String SERVICE = "META-INF/services/" + ProviderFactory.class.getName();
    private static final String FAKE_KEY = "sk-test-FAKE-selection";

    // ---- test registrations ------------------------------------------------------------------

    public static class Alpha implements ProviderFactory {
        public String providerId() {
            return "alpha";
        }

        public ExecutionPort create(Map<String, String> environment) {
            return request -> null;
        }
    }

    public static final class AlphaAgain extends Alpha {
    }

    public static final class Beta extends Alpha {
        @Override
        public String providerId() {
            return "beta";
        }
    }

    public static final class NullId extends Alpha {
        @Override
        public String providerId() {
            return null;
        }
    }

    public static final class BlankId extends Alpha {
        @Override
        public String providerId() {
            return "  ";
        }
    }

    public static final class ThrowingId extends Alpha {
        @Override
        public String providerId() {
            throw new IllegalStateException("secret detail");
        }
    }

    public static final class ThrowingConstructor extends Alpha {
        public ThrowingConstructor() {
            throw new IllegalStateException("secret detail");
        }
    }

    public static final class FailingCreate extends Alpha {
        @Override
        public ExecutionPort create(Map<String, String> environment) {
            throw new IllegalStateException("secret detail");
        }
    }

    public static final class ErrorOnCreate extends Alpha {
        @Override
        public ExecutionPort create(Map<String, String> environment) {
            throw new NoClassDefFoundError("missing/Thing");
        }
    }

    public static final class NullCreate extends Alpha {
        @Override
        public ExecutionPort create(Map<String, String> environment) {
            return null;
        }
    }

    public static final class NotAFactory {
    }

    /** A loader whose only provider registrations are the given class names. */
    private ClassLoader registrations(String... classNames) throws IOException {
        Path file = Files.createTempFile(dir, "registration", ".txt");
        Files.write(file, List.of(classNames), StandardCharsets.UTF_8);
        URL url = file.toUri().toURL();
        return new ClassLoader(ProviderSelectionTest.class.getClassLoader()) {
            @Override
            public Enumeration<URL> getResources(String name) throws IOException {
                return name.equals(SERVICE) ? Collections.enumeration(List.of(url)) : super.getResources(name);
            }
        };
    }

    private static String name(Class<?> type) {
        return type.getName();
    }

    private static void assertRefused(Runnable action, Reason reason) {
        try {
            action.run();
        } catch (ProviderSelectionException refusal) {
            assertThat(refusal.reason()).isEqualTo(reason);
            assertThat(refusal.getMessage()).isNull();
            assertThat(refusal.getCause()).isNull();
            assertThat(refusal.toString()).doesNotContain("secret detail").doesNotContain(FAKE_KEY);
            return;
        }
        throw new AssertionError("expected refusal " + reason);
    }

    // ---- selection ---------------------------------------------------------------------------

    @Test
    void selectsTheNamedRegistration() throws IOException {
        ClassLoader loader = registrations(name(Alpha.class), name(Beta.class));
        assertThat(ProviderFactory.select("beta", loader)).isInstanceOf(Beta.class);
        assertThat(ProviderFactory.open("alpha", Map.of(), loader)).isNotNull();
    }

    @Test
    void noSelectionOrBlankId_refuses_evenWithExactlyOneProvider() throws IOException {
        ClassLoader loader = registrations(name(Alpha.class));
        assertRefused(() -> ProviderFactory.select(null, loader), Reason.NO_PROVIDER_SELECTED);
        assertRefused(() -> ProviderFactory.select("", loader), Reason.NO_PROVIDER_SELECTED);
        assertRefused(() -> ProviderFactory.select("   ", loader), Reason.NO_PROVIDER_SELECTED);
    }

    @Test
    void unknownIdOrNoImplementation_refuses() throws IOException {
        ClassLoader one = registrations(name(Alpha.class));
        ClassLoader none = registrations();
        assertRefused(() -> ProviderFactory.select("gamma", one), Reason.UNKNOWN_PROVIDER);
        assertRefused(() -> ProviderFactory.select("ALPHA", one), Reason.UNKNOWN_PROVIDER);
        assertRefused(() -> ProviderFactory.select("alpha", none), Reason.UNKNOWN_PROVIDER);
    }

    @Test
    void duplicateIdAnywhere_refuses_evenWhenAnotherIdIsSelected() throws IOException {
        ClassLoader loader = registrations(name(Alpha.class), name(AlphaAgain.class), name(Beta.class));
        assertRefused(() -> ProviderFactory.select("alpha", loader), Reason.DUPLICATE_PROVIDER_ID);
        assertRefused(() -> ProviderFactory.select("beta", loader), Reason.DUPLICATE_PROVIDER_ID);
    }

    @Test
    void anyBrokenRegistration_refusesTheWholeSelection() throws IOException {
        for (String broken : List.of("com.eaioc.missing.NoSuchFactory", name(NotAFactory.class),
                name(ThrowingConstructor.class), name(NullId.class), name(BlankId.class), name(ThrowingId.class))) {
            ClassLoader loader = registrations(name(Beta.class), broken);
            assertRefused(() -> ProviderFactory.select("beta", loader), Reason.REGISTRATION_BROKEN);
        }
    }

    @Test
    void creationFailureOrNullPort_refuses_withNoFallback() throws IOException {
        for (Class<?> type : List.of(FailingCreate.class, ErrorOnCreate.class, NullCreate.class)) {
            ClassLoader loader = registrations(name(type), name(Beta.class));
            assertRefused(() -> ProviderFactory.open("alpha", Map.of(), loader), Reason.CREATION_FAILED);
        }
    }

    // ---- the packaged adapter's factory --------------------------------------------------------

    private static Map<String, String> settings() {
        Map<String, String> env = new HashMap<>();
        env.put("EAIOC_ANTHROPIC_API_KEY", FAKE_KEY);
        env.put("EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS", "64");
        env.put("EAIOC_ANTHROPIC_BASE_URL", "http://127.0.0.1:1");
        env.put("EAIOC_ANTHROPIC_VERSION", "2023-06-01");
        env.put("EAIOC_ANTHROPIC_CONNECT_TIMEOUT_MS", "1000");
        env.put("EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL", "true");
        return env;
    }

    @Test
    void everyRequiredSettingMustBePresentAndNonBlank_soNoBuiltInDefaultIsReached() {
        AnthropicProviderFactory factory = new AnthropicProviderFactory();
        assertThat(factory.create(settings())).isNotNull();
        for (String required : List.of("EAIOC_ANTHROPIC_API_KEY", "EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS",
                "EAIOC_ANTHROPIC_BASE_URL", "EAIOC_ANTHROPIC_VERSION", "EAIOC_ANTHROPIC_CONNECT_TIMEOUT_MS")) {
            Map<String, String> missing = settings();
            missing.remove(required);
            assertRefused(() -> factory.create(missing), Reason.CREATION_FAILED);
            Map<String, String> blank = settings();
            blank.put(required, "  ");
            assertRefused(() -> factory.create(blank), Reason.CREATION_FAILED);
        }
    }

    @Test
    void invalidSettingsAndAnUnconfirmedNonOfficialAddress_refuse() {
        AnthropicProviderFactory factory = new AnthropicProviderFactory();
        Map<String, String> unconfirmed = settings();
        unconfirmed.remove("EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL");
        assertRefused(() -> factory.create(unconfirmed), Reason.CREATION_FAILED);
        Map<String, String> notANumber = settings();
        notANumber.put("EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS", "many");
        assertRefused(() -> factory.create(notANumber), Reason.CREATION_FAILED);
        Map<String, String> clearText = settings();
        clearText.put("EAIOC_ANTHROPIC_BASE_URL", "http://example.invalid");
        assertRefused(() -> factory.create(clearText), Reason.CREATION_FAILED);
    }
}
