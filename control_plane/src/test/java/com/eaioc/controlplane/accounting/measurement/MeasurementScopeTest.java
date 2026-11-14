package com.eaioc.controlplane.accounting.measurement;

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
 * Structural scope guard for {@code REM-P0.1.B-03} (Architect pre-flight C7): the new package depends
 * only on the JDK, SLF4J, Spring's {@code @Component} and the ledger's <em>public</em> API; the
 * measurement side never touches the ledger and the ledger writer never touches the measurement side;
 * no provider, vendor or tokenizer token appears in the new main sources. The file set is derived from
 * the package directory, not from a hard-coded list.
 *
 * <p>The exact file list in the first test is an intentional scope guard: a follow-on unit that
 * legitimately extends this package (for example {@code REM-P0.1.B-04}) must update it.
 *
 * <p>That {@code accounting.ledger} and every approved P0 class are unchanged is checked by
 * {@code git diff} at AI Verification and by the unmodified, green
 * {@code CostLedgerTenantIsolationTest} — not by this test, which cannot see history.
 */
class MeasurementScopeTest {

    private static final Path PACKAGE_DIR = Path.of(
        "src", "main", "java", "com", "eaioc", "controlplane", "accounting", "measurement");

    private static final Pattern IMPORT = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.]+)", Pattern.MULTILINE);

    private static final Pattern VENDOR = Pattern.compile(
        "(?i)\\b(openai|anthropic|claude|gpt-?\\d*|gemini|mistral|llama|cohere|bedrock|jtokkit|tiktoken)\\b");

    private static List<Path> mainSources() throws IOException {
        assertThat(PACKAGE_DIR).as("run from the control_plane module").isDirectory();
        try (Stream<Path> s = Files.list(PACKAGE_DIR)) {
            return s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
        }
    }

    private static String stripComments(String source) {
        return source.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)//.*$", "");
    }

    private static List<String> imports(Path file) throws IOException {
        String code = stripComments(Files.readString(file));
        List<String> out = new ArrayList<>();
        Matcher m = IMPORT.matcher(code);
        while (m.find()) {
            out.add(m.group(1));
        }
        return out;
    }

    @Test
    void thePackageHoldsExactlyTheSevenProductionClassesPlusTheNameHelper() throws IOException {
        assertThat(mainSources()).extracting(p -> p.getFileName().toString()).containsExactlyInAnyOrder(
            "ExecutionEntryIdMismatchException.java",
            "ExecutionEntryIdentity.java",
            "ExecutionLedgerWriter.java",
            "ExecutionMeasurementRecord.java",
            "ExecutionMeasurementStore.java",
            "Measurement.java",
            "MeasurementAttempt.java",
            "MeasurementNames.java");
    }

    @Test
    void importsAreLimitedToTheJdk_Slf4j_SpringComponent_andTheLedgersPublicApi() throws IOException {
        for (Path file : mainSources()) {
            for (String imported : imports(file)) {
                boolean allowed = imported.startsWith("java.")
                    || imported.startsWith("org.slf4j.")
                    || imported.equals("org.springframework.stereotype.Component")
                    || imported.startsWith("com.eaioc.controlplane.accounting.ledger.");
                assertThat(allowed).as(file.getFileName() + " imports " + imported).isTrue();
            }
        }
    }

    @Test
    void noPolicyBenchmarkingEvaluationProviderCoreOrPipelineDependency() throws IOException {
        for (Path file : mainSources()) {
            for (String imported : imports(file)) {
                assertThat(imported)
                    .as(file.getFileName() + " imports " + imported)
                    .doesNotContain(".policy.")
                    .doesNotContain(".benchmarking.")
                    .doesNotContain(".evaluation.")
                    .doesNotContain(".providers.")
                    .doesNotContain(".core.")
                    .doesNotContain(".pipeline.");
            }
        }
    }

    @Test
    void theMeasurementSideNeverTouchesTheLedger_andTheLedgerWriterNeverTouchesTheMeasurementSide() throws IOException {
        for (Path file : mainSources()) {
            String name = file.getFileName().toString();
            String code = stripComments(Files.readString(file));
            boolean measurementSide = name.equals("Measurement.java") || name.equals("MeasurementAttempt.java")
                || name.equals("ExecutionMeasurementRecord.java") || name.equals("ExecutionMeasurementStore.java");
            if (measurementSide) {
                assertThat(code).as(name).doesNotContain("CostLedgerStore").doesNotContain("CostLedgerEntry")
                    .doesNotContain("ExecutionLedgerWriter");
                // the only ledger import the measurement side may have is the tenant exception
                assertThat(imports(file)).as(name).allMatch(i -> !i.startsWith("com.eaioc.controlplane.accounting.ledger.")
                    || i.endsWith(".MissingTenantIdException"));
            }
            if (name.equals("ExecutionLedgerWriter.java")) {
                assertThat(code).as(name).doesNotContain("ExecutionMeasurementStore")
                    .doesNotContain("ExecutionMeasurementRecord").doesNotContain("MeasurementAttempt");
            }
        }
    }

    @Test
    void noProviderVendorOrTokenizerTokenInTheNewMainSources() throws IOException {
        for (Path file : mainSources()) {
            Matcher m = VENDOR.matcher(stripComments(Files.readString(file)));
            assertThat(m.find()).as(file.getFileName() + " contains a vendor token").isFalse();
        }
    }

    @Test
    void theLedgerWriterOffersOnlyTheSanctionedWriteAndTheExistenceCheck() {
        List<String> publicMethods = new ArrayList<>();
        for (var m : ExecutionLedgerWriter.class.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                publicMethods.add(m.getName());
            }
        }
        assertThat(publicMethods).containsExactlyInAnyOrder("write", "findExisting");
    }

    @Test
    void noCanonicalLedgerFieldIsAdded_theRecordHoldsNoLedgerEntry() {
        for (var component : ExecutionMeasurementRecord.class.getRecordComponents()) {
            assertThat(component.getType().getName()).doesNotContain("CostLedgerEntry");
        }
        assertThat(ExecutionMeasurementRecord.class.getRecordComponents())
            .extracting(c -> c.getName())
            .containsExactly("tenantId", "requestId", "attempts");
    }
}
