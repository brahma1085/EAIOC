package com.eaioc.controlplane.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.policy.context_policy.BudgetEnforcementResult;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

/**
 * REM-P0.5.B-01 (S3-B-12a, T05): the command line cannot enable the duplicate-block stage. The offline,
 * deterministic guard is a source check of the property map the real {@code SpringBackend} builds: the enable
 * property is set to {@code "false"} in the highest-precedence property source, so a stray system property or
 * environment variable cannot turn the stage on. Limit, stated plainly: this does not execute the CLI end to end;
 * doing so needs a provider endpoint (a loopback stub, as {@code PackagedCliIT}'s environment-variable analogue
 * uses), which this unit's no-network rule excludes. It is a structural guard, not a behavioral proof.
 *
 * <p><b>Why the runtime T05 technique was not possible (S4-43 investigation):</b> the real
 * {@code EaiocCli.SpringBackend} selects its provider only through {@code ProviderFactory.open}, whose
 * {@code ServiceLoader} uses a fixed class loader and whose only registered factory is the real Anthropic one
 * (an HTTP adapter); {@code ServiceRegistrationTest} asserts that exactly that one factory is registered, so an
 * in-process fake would need a new global test registration or a production seam, both outside this unit. The
 * second test below is a <em>supplementary</em> behavioral check of the precedence mechanism the CLI relies on
 * (real composition root, real assembler bean, no provider, no network); it is not the CLI path.
 */
class EaiocCliForcedOffTest {

    @Test
    void theCliBackendForcesTheEnablePropertyOff_inTheHighestPrecedenceSource() throws IOException {
        String source = Files.readString(Paths.get(
            "src", "main", "java", "com", "eaioc", "controlplane", "application", "EaiocCli.java"));
        int addFirst = source.indexOf("getPropertySources().addFirst(new MapPropertySource(\"eaiocCli\"");
        assertTrue(addFirst >= 0, "the CLI property source is added first (highest precedence)");
        String map = source.substring(addFirst, source.indexOf("context.register(EaiocApplication.class)", addFirst));
        assertTrue(map.replaceAll("\\s+", " ")
                .contains("\"eaioc.optimization.duplicate-block-elimination.enabled\", \"false\""),
            "the enable property is forced to false for every CLI run");
    }

    @Test
    void supplementary_aHighestPrecedenceFalse_beatsAnAttemptedTruePropertyInTheRealCompositionRoot() {
        String key = "eaioc.optimization.duplicate-block-elimination.enabled";
        String block = "java.lang.IllegalStateException: connection pool exhausted while acquiring a connection "
            + "for tenant-a (waited 30000 ms)";
        String previous = System.getProperty(key);
        System.setProperty(key, "true");   // the attempted enable; always restored below
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            // the same pair the CLI backend places first (checked by the source test above); no provider is configured
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("eaiocCli", Map.of(key, "false")));
            context.register(EaiocApplication.class);
            context.refresh();

            ControlPlaneRequest request = ExecutionTestSupport.request(
                "req-t05", "tenant-a", block + "\n\n" + block, null);
            var out = context.getBean(PromptAssembler.class).assemble(
                request, new Sanitizer().sanitize(request), BudgetEnforcementResult.ok());

            int copies = 0;
            for (int i = out.volatileSuffix().indexOf(block); i >= 0;
                    i = out.volatileSuffix().indexOf(block, i + block.length())) {
                copies++;
            }
            assertEquals(2, copies, "the stage stayed off: both copies are present");
        } finally {
            if (previous == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, previous);
            }
        }
    }
}
