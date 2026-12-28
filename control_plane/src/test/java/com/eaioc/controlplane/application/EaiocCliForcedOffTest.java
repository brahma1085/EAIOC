package com.eaioc.controlplane.application;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

/**
 * REM-P0.5.B-01 (S3-B-12a, T05): the command line cannot enable the duplicate-block stage. The offline,
 * deterministic guard is a source check of the property map the real {@code SpringBackend} builds: the enable
 * property is set to {@code "false"} in the highest-precedence property source, so a stray system property or
 * environment variable cannot turn the stage on. Limit, stated plainly: this does not execute the CLI end to end;
 * doing so needs a provider endpoint (a loopback stub, as {@code PackagedCliIT}'s environment-variable analogue
 * uses), which this unit's no-network rule excludes. It is a structural guard, not a behavioral proof.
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
}
