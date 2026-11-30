package com.eaioc.controlplane.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.eaioc.controlplane.providers.adapters.ExecutionFailureException.Classification;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionProviderException;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Provider independence boundary (Core Provider Independence Principle), checked against the code:
 * (1) the whole production tree outside the one provider adapter package names no vendor and imports no
 * adapter implementation (provider identity stays data); (2) the generic core runs, unmodified, through a
 * hand-written {@code ExecutionPort} that is not the scripted double and is not any vendor's adapter,
 * for success, definitely-not-executed, uncertain outcomes and duplicate protection.
 */
class ProviderIndependenceBoundaryTest {

    private static final Path MAIN = Paths.get("src", "main", "java", "com", "eaioc", "controlplane");
    private static final String ADAPTER_PKG = "/controlplane/providers/adapters/anthropic/";
    private static final List<String> VENDOR_TOKENS = List.of("anthropic", "claude", "openai", "gemini", "mistral",
        "cohere", "bedrock", "vertex", "azure", "llama", "deepseek", "grok", "gpt-");
    // Pins the vendors known today; add a name here when a new vendor is introduced.

    private static List<Path> genericCoreFiles() throws IOException {
        try (Stream<Path> s = Files.walk(MAIN)) {
            return s.filter(p -> p.toString().endsWith(".java"))
                .filter(p -> !p.toString().replace('\\', '/').contains(ADAPTER_PKG))
                .collect(Collectors.toList());
        }
    }

    private static String code(Path p) throws IOException {
        // string-literal aware: a vendor endpoint inside a literal ("https://api.vendor...") must still be seen
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("\"(?:\\\\.|[^\"\\\\\n])*\"|/\\*.*?\\*/|//[^\n]*", java.util.regex.Pattern.DOTALL)
            .matcher(Files.readString(p));
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(out,
                m.group().startsWith("\"") ? java.util.regex.Matcher.quoteReplacement(m.group()) : "");
        }
        m.appendTail(out);
        return out.toString();
    }

    @Test
    void genericCore_namesNoVendor_andImportsNoVendorAdapter() throws IOException {
        List<Path> files = genericCoreFiles();
        assertTrue(files.size() > 100, "the scan must actually cover the production tree");
        List<String> violations = new ArrayList<>();
        for (Path p : files) {
            // the repository file name "CLAUDE.md" in exception messages is not the vendor
            String c = code(p).toLowerCase().replace("claude.md", "");
            for (String v : VENDOR_TOKENS) {
                if (c.contains(v)) {
                    violations.add(p + " names '" + v + "'");
                }
            }
            if (c.contains("providers.adapters.anthropic")) {
                violations.add(p + " depends on the vendor adapter package");
            }
        }
        assertEquals(List.of(), violations);
    }

    @Test
    void theVendorAdapterIsReachedOnlyThroughTheNeutralPort_noGenericClassReferencesItsTypes() throws IOException {
        for (Path p : genericCoreFiles()) {
            String c = code(p);
            assertFalse(c.contains("AnthropicMessagesExecutionPort") || c.contains("AnthropicConfig")
                || c.contains("HttpTransport"), p + " references an adapter implementation type");
        }
    }

    // ---- the generic core through a different, hand-written implementation of the neutral port ----

    /** TEST ONLY: a non-vendor port written from the neutral contract alone; scripts outcomes by call number. */
    private static final class AlternativePort implements ExecutionPort {
        int calls;
        Classification failFirstWith;

        @Override
        public com.eaioc.controlplane.providers.adapters.ExecutionResult invoke(ExecutionRequest r) {
            calls++;
            if (calls == 1 && failFirstWith != null) {
                throw new ExecutionProviderException(r.requestId(), r.tenantId(), failFirstWith);
            }
            return new com.eaioc.controlplane.providers.adapters.ExecutionResult(
                r.requestId(), r.providerId(), r.modelId(), "four",
                com.eaioc.controlplane.providers.adapters.ExecutionResult.FinishReason.STOP,
                new com.eaioc.controlplane.providers.adapters.ExecutionUsage(30, 5, 0L, 0L), 10L, null, 0L, 0L);
        }
    }

    private static ExecutionCommand cmd(String id) {
        return ExecutionTestSupport.command(
            ExecutionTestSupport.request(id, "tenant-a", "hello", ExecutionTestSupport.constrained()),
            ExecutionTestSupport.policy("tenant-a"));
    }

    @Test
    void genericCore_completesAndProtectsIdentity_throughAnAlternativePort() {
        AlternativePort port = new AlternativePort();
        try (AnnotationConfigApplicationContext c = ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(port))) {
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);
            ExecutionOutcome ok = layer.execute(cmd("req-alt-1"));
            assertEquals(ExecutionOutcome.Status.COMPLETED, ok.status());
            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, layer.execute(cmd("req-alt-1")).status());
            assertEquals(1, port.calls);
        }
    }

    @Test
    void genericCore_honoursTheNeutralFailureClassification_throughAnAlternativePort() {
        // definitely not executed: nothing recorded, resubmittable, second submission executes
        AlternativePort notExecuted = new AlternativePort();
        notExecuted.failFirstWith = Classification.DEFINITELY_NOT_EXECUTED;
        try (AnnotationConfigApplicationContext c =
                 ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(notExecuted))) {
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);
            ExecutionOutcome first = layer.execute(cmd("req-alt-2"));
            assertTrue(first.resubmittable());
            assertTrue(first.producedEntry() == null);
            assertEquals(ExecutionOutcome.Status.COMPLETED, layer.execute(cmd("req-alt-2")).status());
            assertEquals(2, notExecuted.calls);
        }
        // uncertain: unverified entry, identity consumed, no second execution
        AlternativePort uncertain = new AlternativePort();
        uncertain.failFirstWith = Classification.OUTCOME_UNCERTAIN;
        try (AnnotationConfigApplicationContext c =
                 ExecutionTestSupport.start(ExecutionTestSupport.Stand.full(uncertain))) {
            CentralExecutionLayer layer = c.getBean(CentralExecutionLayer.class);
            ExecutionOutcome first = layer.execute(cmd("req-alt-3"));
            assertTrue(first.outcomeUncertain());
            assertFalse(first.producedEntry().entry().verified());
            assertEquals(ExecutionOutcome.Status.REJECTED_DUPLICATE, layer.execute(cmd("req-alt-3")).status());
            assertEquals(1, uncertain.calls);
        }
    }
}
