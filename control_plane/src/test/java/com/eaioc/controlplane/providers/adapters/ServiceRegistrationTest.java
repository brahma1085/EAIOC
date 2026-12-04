package com.eaioc.controlplane.providers.adapters;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;
import org.junit.jupiter.api.Test;

/** The exact shipped registration and its discovery ({@code REM-P0.6.C-05}, H3). */
class ServiceRegistrationTest {

    private static final String FACTORY =
        "com.eaioc.controlplane.providers.adapters.anthropic.AnthropicProviderFactory";

    @Test
    void theServiceFileHoldsExactlyTheOneFactoryLine() throws IOException {
        Path file = Path.of("src", "main", "resources", "META-INF", "services", ProviderFactory.class.getName());
        assertThat(Files.readAllLines(file)).containsExactly(FACTORY);
        try (var services = Files.list(file.getParent())) {
            assertThat(services.map(p -> p.getFileName().toString()).toList())
                .containsExactly(ProviderFactory.class.getName());
        }
    }

    @Test
    void discoveryFindsExactlyThatFactory() {
        List<String> found = ServiceLoader.load(ProviderFactory.class, ProviderFactory.class.getClassLoader())
            .stream().map(p -> p.type().getName()).toList();
        assertThat(found).containsExactly(FACTORY);
    }

    @Test
    void theRegisteredIdIsSelectableWithoutReadingAnySetting() {
        ProviderFactory selected = ProviderFactory.select("anthropic", ProviderFactory.class.getClassLoader());
        assertThat(selected.getClass().getName()).isEqualTo(FACTORY);
    }
}
