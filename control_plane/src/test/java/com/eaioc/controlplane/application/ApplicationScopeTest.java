package com.eaioc.controlplane.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Source-scan guards for REM-P0.6.C-01's structural rules (Q6: no bypass of the central layer). */
class ApplicationScopeTest {

    private static final Path MAIN = Paths.get("src", "main", "java", "com", "eaioc", "controlplane");

    private static List<Path> mainFiles() throws IOException {
        try (Stream<Path> s = Files.walk(MAIN)) {
            return s.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        }
    }

    private static String code(Path p) throws IOException {
        // strip comments so Javadoc mentions never count as usage
        return Files.readString(p).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\n]*", "");
    }

    private static boolean inPackage(Path p, String pkg) {
        return p.toString().replace('\\', '/').contains("/controlplane/" + pkg + "/");
    }

    // ---- P1 / S3-B-24: the local-only boundary is checkable (REM-P0.5.B-01, T42-T43) ----

    @Test
    void noWebStarterInThePom() throws IOException {
        String pom = Files.readString(Paths.get("pom.xml"));
        for (String artifact : List.of("spring-boot-starter-web", "spring-boot-starter-webflux", "spring-boot-starter-tomcat",
                "spring-boot-starter-jetty", "spring-boot-starter-reactor-netty", "spring-boot-starter-undertow",
                "spring-webmvc", "spring-webflux")) {
            assertFalse(pom.contains("<artifactId>" + artifact + "</artifactId>"), "web artifact present: " + artifact);
        }
    }

    @Test
    void noListeningSocketOrControllerInMain() throws IOException {
        for (Path p : mainFiles()) {
            String c = code(p);
            for (String forbidden : List.of("ServerSocket", "HttpServer", "@RestController", "@Controller",
                    "ServerSocketChannel", "AsynchronousServerSocketChannel")) {
                assertFalse(c.contains(forbidden), p + " contains " + forbidden);
            }
        }
    }

    @Test
    void theProviderPortIsInvokedOnlyByTheCentralLayer() throws IOException {
        Set<String> importers = new TreeSet<>();
        Set<String> invokers = new TreeSet<>();
        for (Path p : mainFiles()) {
            if (inPackage(p, "providers/adapters")) {
                continue;
            }
            String c = code(p);
            if (c.contains("providers.adapters.ExecutionPort")) {
                importers.add(p.getFileName().toString());
            }
            if (c.matches("(?s).*\\bport\\.invoke\\(.*") || c.contains(".invoke(")) {
                invokers.add(p.getFileName().toString());
            }
        }
        assertEquals(Set.of("CentralExecutionLayer.java", "ControlPlaneConfiguration.java"), importers);
        assertEquals(Set.of("CentralExecutionLayer.java"), invokers);
    }

    @Test
    void noProductionClassOutsideApplicationDependsOnApplication() throws IOException {
        for (Path p : mainFiles()) {
            if (!inPackage(p, "application")) {
                assertFalse(code(p).contains("controlplane.application"), p + " depends on the composition root");
            }
        }
    }

    @Test
    void theApplicationPackageWritesTheLedgerOnlyThroughTheProducerPath() throws IOException {
        for (Path p : mainFiles()) {
            if (inPackage(p, "application")) {
                String c = code(p);
                assertFalse(c.contains("CostLedgerStore") && !p.getFileName().toString().equals("EaiocApplication.java"),
                    p + " must not touch CostLedgerStore directly");
                assertFalse(c.matches("(?s).*\\.write\\(.*"), p + " must not write a ledger entry itself");
            }
        }
    }

    @Test
    void wholeTree_onlyTheSanctionedWriterWritesToTheLedgerStore() throws IOException {
        Set<String> writers = new TreeSet<>();
        for (Path p : mainFiles()) {
            if (inPackage(p, "accounting/ledger")) {
                continue;
            }
            String c = code(p);
            if (c.contains("CostLedgerStore") && c.contains("store.write(")) {
                writers.add(p.getFileName().toString());
            }
        }
        assertEquals(Set.of("ExecutionLedgerWriter.java"), writers);
    }

    @Test
    void noTestOnlyOrVendorIdentityLeaksIntoProductionApplicationCode() throws IOException {
        for (Path p : mainFiles()) {
            if (inPackage(p, "application")) {
                String c = code(p).toLowerCase();
                for (String forbidden : List.of("scripted", "openai", "anthropic", "gemini", "claude", "gpt",
                        "test-provider", "test-model", "src/test")) {
                    assertFalse(c.contains(forbidden), p + " contains " + forbidden);
                }
            }
        }
    }

    @Test
    void theApplicationPackageContainsExactlyTheExpectedUnitLocalClasses() throws IOException {
        Set<String> names = new TreeSet<>();
        for (Path p : mainFiles()) {
            if (inPackage(p, "application")) {
                names.add(p.getFileName().toString());
            }
        }
        assertEquals(Set.of("AssemblyOverhead.java", "CentralExecutionLayer.java", "ControlPlaneConfiguration.java",
            "EaiocApplication.java", "ExecutionCommand.java", "ExecutionOutcome.java",
            "EaiocCli.java", "CliConfiguration.java", "CliReport.java"), names);
        assertTrue(Files.notExists(MAIN.resolve("core").resolve("schemas").resolve("ExecutionOutcome.java")));
    }
}
