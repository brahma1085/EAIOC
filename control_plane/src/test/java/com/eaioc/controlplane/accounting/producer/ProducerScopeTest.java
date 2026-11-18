package com.eaioc.controlplane.accounting.producer;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Structural scope guard for {@code REM-P0.1.B-04} (Architect pre-flight Q1, C9): the new package depends
 * only on the JDK and the <em>public</em> APIs it is allowed to consume ({@code accounting.ledger},
 * {@code accounting.measurement}, {@code providers.adapters}, {@code providers.profiles}); it never
 * touches {@code policy.*}, {@code core/}, benchmarking, evaluation, the Sanitizer, the Output
 * Controller or the Prompt Assembler; it uses no Spring and no logger; it never calls
 * {@code CostLedgerStore} directly (the sanctioned writer is the only write path), reads no clock and
 * assumes no currency. Comment-stripping is string-literal-aware, like {@code ExecutionPortScopeTest}.
 *
 * <p>That {@code MeasurementScopeTest}, {@code CostLedgerStore}, {@code LedgerCostReporter},
 * {@code BaselineRunner} and {@code CostLedgerEntry} are unchanged is checked by {@code git diff} at AI
 * Verification, not by this test, which cannot see history.
 */
class ProducerScopeTest {

    private static final Path PACKAGE_DIR = Path.of(
        "src", "main", "java", "com", "eaioc", "controlplane", "accounting", "producer");

    private static final Pattern IMPORT = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.]+)", Pattern.MULTILINE);

    private static final List<String> ALLOWED_EAIOC_IMPORTS = List.of(
        "com.eaioc.controlplane.accounting.ledger.CostLedgerEntry",
        "com.eaioc.controlplane.accounting.measurement.ExecutionEntryIdentity",
        "com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter",
        "com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementRecord",
        "com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore",
        "com.eaioc.controlplane.accounting.measurement.Measurement",
        "com.eaioc.controlplane.accounting.measurement.Measurement.Provenance",
        "com.eaioc.controlplane.accounting.measurement.MeasurementAttempt",
        "com.eaioc.controlplane.providers.adapters.ExecutionRequest",
        "com.eaioc.controlplane.providers.adapters.ExecutionResult",
        "com.eaioc.controlplane.providers.adapters.ExecutionUsage",
        "com.eaioc.controlplane.providers.profiles.ModelPricing",
        "com.eaioc.controlplane.providers.profiles.PricingResolution");

    private static final Pattern VENDOR = Pattern.compile(
        "(?i)\\b(openai|anthropic|claude|sonnet|opus|haiku|gpt-?\\d*|gemini|mistral|o?llama|cohere|bedrock|"
            + "vertex|azure|deepseek|grok|qwen|titan|jtokkit|tiktoken)\\b");

    private static final Pattern FORBIDDEN = Pattern.compile(
        "(@Component|@Service|@Configuration|LoggerFactory|\\bLogger\\b|CostLedgerStore|Instant\\.now|"
            + "System\\.currentTimeMillis|System\\.nanoTime|LocalDateTime\\.now|ZonedDateTime\\.now|\\bClock\\b|"
            + "\\bRandom\\b|UUID\\.randomUUID|ThreadLocalRandom|\\\"USD\\\"|org\\.springframework|org\\.slf4j|https?://)");

    private static List<Path> sources() throws IOException {
        assertThat(PACKAGE_DIR).as("run from the control_plane module").isDirectory();
        try (Stream<Path> s = Files.list(PACKAGE_DIR)) {
            List<Path> out = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
            assertThat(out).as("the producer package must hold main sources").isNotEmpty();
            return out;
        }
    }

    /** Removes comments but keeps string and character literal content (so a URL in a literal is seen). */
    private static String stripComments(String source) {
        StringBuilder out = new StringBuilder(source.length());
        int i = 0;
        int n = source.length();
        while (i < n) {
            char c = source.charAt(i);
            if (c == '"' || c == '\'') {
                out.append(c);
                i++;
                while (i < n) {
                    char d = source.charAt(i);
                    out.append(d);
                    i++;
                    if (d == '\\' && i < n) {
                        out.append(source.charAt(i));
                        i++;
                    } else if (d == c) {
                        break;
                    }
                }
            } else if (c == '/' && i + 1 < n && source.charAt(i + 1) == '/') {
                while (i < n && source.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && source.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(source.charAt(i) == '*' && source.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    private static List<String> imports(Path file) throws IOException {
        List<String> out = new ArrayList<>();
        Matcher m = IMPORT.matcher(stripComments(Files.readString(file)));
        while (m.find()) {
            out.add(m.group(1));
        }
        return out;
    }

    @Test
    void thePackageHoldsExactlyTheRegisteredMainFiles() throws IOException {
        assertThat(sources().stream().map(p -> p.getFileName().toString()).toList()).containsExactly(
            "EntryAssembler.java",
            "ExecutionEntryProducer.java",
            "ExecutionEvidence.java",
            "FieldSourceClass.java",
            "LedgerMember.java",
            "LocalMeasurements.java",
            "MemberKind.java",
            "MemberResolver.java",
            "ProducedEntry.java",
            "ResolvedMember.java",
            "UnevidencedMemberException.java");
    }

    @Test
    void everyEaiocImportIsOnTheAllowList_theJdkIsTheOnlyOtherDependency() throws IOException {
        for (Path file : sources()) {
            for (String imported : imports(file)) {
                if (imported.startsWith("com.eaioc.controlplane.accounting.producer.")) {
                    continue; // the package's own static imports (the member table's enum constants)
                }
                if (imported.startsWith("com.eaioc.")) {
                    assertThat(ALLOWED_EAIOC_IMPORTS).as("%s imports %s", file.getFileName(), imported).contains(imported);
                } else {
                    assertThat(imported).as("%s imports %s", file.getFileName(), imported).startsWith("java.");
                }
            }
        }
    }

    @Test
    void noDependencyOnPolicyCoreBenchmarkingEvaluationOrTheLocalMeasurementProducingPackages() throws IOException {
        List<String> banned = List.of(
            "com.eaioc.controlplane.policy", "com.eaioc.controlplane.core", "com.eaioc.controlplane.benchmarking",
            "com.eaioc.controlplane.evaluation", "com.eaioc.controlplane.output_controls",
            "com.eaioc.controlplane.prompt_assembler", "com.eaioc.controlplane.sanitizer");
        for (Path file : sources()) {
            String code = stripComments(Files.readString(file));
            for (String prefix : banned) {
                assertThat(code).as("%s must not reference %s", file.getFileName(), prefix).doesNotContain(prefix);
            }
        }
    }

    @Test
    void noVendorProviderOrTokenizerNameAnywhereInTheMainSources_includingLiterals() throws IOException {
        for (Path file : sources()) {
            Matcher m = VENDOR.matcher(stripComments(Files.readString(file)));
            boolean found = m.find();
            assertThat(found).as("%s must not name a vendor/model/tokenizer (found: %s)",
                file.getFileName(), found ? m.group() : "none").isFalse();
        }
    }

    @Test
    void noSpringNoLoggerNoDirectStoreWriteNoClockNoAssumedCurrencyNoUrl() throws IOException {
        for (Path file : sources()) {
            Matcher m = FORBIDDEN.matcher(stripComments(Files.readString(file)));
            boolean found = m.find();
            assertThat(found).as("%s must not use %s", file.getFileName(), found ? m.group() : "none").isFalse();
        }
    }

    @Test
    void theOnlyWritePathIsTheSanctionedWriter() throws IOException {
        String producer = stripComments(Files.readString(PACKAGE_DIR.resolve("ExecutionEntryProducer.java")));

        assertThat(producer).contains("writer.write(entry)");
        // exactly one write call exists in the whole class, and it is the sanctioned writer's
        assertThat(Pattern.compile("\\.write\\(").matcher(producer).results().count()).isEqualTo(1);
        assertThat(producer).containsOnlyOnce("writer.write(");
        for (Path file : sources()) {
            if (!file.getFileName().toString().equals("ExecutionEntryProducer.java")) {
                assertThat(stripComments(Files.readString(file))).as(file.getFileName().toString())
                    .doesNotContain(".write(");
            }
        }
    }
}
