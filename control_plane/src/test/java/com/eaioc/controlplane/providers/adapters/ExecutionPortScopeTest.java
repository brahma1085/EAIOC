package com.eaioc.controlplane.providers.adapters;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Structural scope guard for {@code REM-P0.5.C-01} (Architect pre-flight, conditions 5 and 7): the port
 * is vendor-free and credential-free; it imports only the JDK; it uses no Spring, no logging, no network
 * or file I/O; no {@code core/} source imports it (conventions §2.2); and the whole main tree imports no
 * HTTP client or provider SDK.
 *
 * <p><b>Scope of the identifier scan.</b> The vendor/model-identifier scan covers only this package's
 * main sources, comment-stripped, exactly like {@code MeasurementScopeTest}: a whole-tree identifier scan
 * would be born red, because approved sources legitimately contain {@code "CLAUDE.md"} in string
 * literals and {@code jtokkit} in the Sanitizer and Output Controller. The whole-tree check below is
 * therefore <em>import-only</em> and bans HTTP-client and provider-SDK packages.
 *
 * <p>That {@code pom.xml}, every approved P0 class and the existing tests are unchanged is verified by
 * {@code git diff} at AI Verification, not by this test, which cannot see history; the pom check below
 * only proves no provider or HTTP-client artifact is declared.
 */
class ExecutionPortScopeTest {

    private static final Path MAIN_ROOT = Path.of("src", "main", "java");
    private static final Path PACKAGE_DIR =
        MAIN_ROOT.resolve(Path.of("com", "eaioc", "controlplane", "providers", "adapters"));
    /** The single package sanctioned (by explicit operator decision) to import the JDK HTTP client. */
    private static final String SANCTIONED_ADAPTER_DIR = "/controlplane/providers/adapters/anthropic/";
    private static final Path CORE_DIR = MAIN_ROOT.resolve(Path.of("com", "eaioc", "controlplane", "core"));

    private static final Pattern IMPORT = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.]+)", Pattern.MULTILINE);

    private static final Pattern VENDOR = Pattern.compile(
        "(?i)\\b(openai|anthropic|claude|sonnet|opus|haiku|gpt-?\\d*|gemini|mistral|o?llama|cohere|bedrock|"
            + "vertex|azure|deepseek|grok|qwen|titan|jtokkit|tiktoken)\\b");

    private static final Pattern ENDPOINT_OR_CREDENTIAL = Pattern.compile(
        "(?i)(@Component|@Service|@Configuration|LoggerFactory|\\bLogger\\b|\\bapi[-_ ]?key\\b|\\bsecret\\b|"
            + "\\bpassword\\b|\\bbearer\\b|\\bcredential|\\bendpoint\\b|https?://)");

    /** Fully-qualified use of a network/IO/SDK type without an import (a bypass of the import-only scans). */
    private static final Pattern QUALIFIED_USE = Pattern.compile(
        "\\b(java\\.(net|io|nio)|javax|jakarta|org\\.springframework|org\\.slf4j|org\\.apache|okhttp3|io\\.netty|"
            + "reactor|com\\.openai|com\\.anthropic|software\\.amazon|com\\.azure|dev\\.langchain4j)\\.");

    private static final List<String> BANNED_IMPORT_PREFIXES = List.of(
        "java.net", "java.io", "java.nio", "javax.", "jakarta.",
        "org.springframework", "org.slf4j", "org.apache.", "okhttp3", "okio", "io.netty", "reactor.",
        "com.openai", "com.anthropic", "com.google.", "software.amazon", "com.azure", "ai.", "dev.langchain4j");

    private static final List<String> BANNED_TREE_IMPORT_PREFIXES = List.of(
        "java.net.http", "okhttp3", "org.apache.http", "org.apache.hc", "org.springframework.web",
        "org.springframework.http", "io.netty", "reactor.netty", "com.openai", "com.anthropic",
        "com.google.genai", "com.google.cloud", "software.amazon.awssdk", "com.azure", "dev.langchain4j");

    private static List<Path> packageSources() throws IOException {
        assertThat(PACKAGE_DIR).as("run from the control_plane module").isDirectory();
        try (Stream<Path> s = Files.list(PACKAGE_DIR)) {
            List<Path> sources = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
            // never let a scan pass vacuously on an empty file list
            assertThat(sources).as("the port package must hold main sources").isNotEmpty();
            return sources;
        }
    }

    /**
     * Removes {@code //} and block comments but <b>respects string and character literals</b>, so a URL or
     * vendor host inside a string literal survives for the scans (a regex that deleted everything after
     * {@code //} would cut {@code "https://host"} to {@code "https:} and blind the endpoint scan —
     * Reviewer finding, {@code REM-P0.5.C-01}). Text blocks are not used in this package and are not
     * handled specially.
     */
    static String stripComments(String source) {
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
        String code = stripComments(Files.readString(file));
        List<String> out = new ArrayList<>();
        Matcher m = IMPORT.matcher(code);
        while (m.find()) {
            out.add(m.group(1));
        }
        return out;
    }

    @Test
    void thePackageHoldsExactlyTheRegisteredMainFiles_nothingMore() throws IOException {
        List<String> names = packageSources().stream().map(p -> p.getFileName().toString()).toList();

        assertThat(names).containsExactly(
            "ExecutionFailureException.java",
            "ExecutionPort.java",
            "ExecutionProviderException.java",
            "ExecutionRequest.java",
            "ExecutionResult.java",
            "ExecutionTimeoutException.java",
            "ExecutionUsage.java",
            "MissingTenantIdException.java",
            "ProviderFactory.java",
            "ProviderSelectionException.java");
    }

    @Test
    void thePackageImportsOnlyTheJdk_noSpringNoLoggingNoNetworkNoIo() throws IOException {
        for (Path file : packageSources()) {
            for (String imported : imports(file)) {
                assertThat(imported).as("%s imports %s", file.getFileName(), imported).startsWith("java.");
                assertThat(BANNED_IMPORT_PREFIXES.stream().noneMatch(imported::startsWith))
                    .as("%s must not import %s", file.getFileName(), imported).isTrue();
            }
        }
    }

    @Test
    void thePackageMainSources_nameNoVendorProviderOrModelIdentifier() throws IOException {
        for (Path file : packageSources()) {
            String code = stripComments(Files.readString(file));
            Matcher m = VENDOR.matcher(code);
            boolean found = m.find();
            assertThat(found).as("%s must not name a vendor/model identifier (found: %s)",
                file.getFileName(), found ? m.group() : "none").isFalse();
        }
    }

    @Test
    void thePackageUsesNoSpringAnnotationNoLoggerAndNoCredentialOrEndpointVocabulary() throws IOException {
        for (Path file : packageSources()) {
            String code = stripComments(Files.readString(file));
            Matcher m = ENDPOINT_OR_CREDENTIAL.matcher(code);
            boolean found = m.find();
            assertThat(found).as("%s must stay credential-free, logger-free and bean-free (found: %s)",
                file.getFileName(), found ? m.group() : "none").isFalse();
        }
    }

    @Test
    void thePackageUsesNoFullyQualifiedNetworkIoOrSdkType_evenWithoutAnImport() throws IOException {
        for (Path file : packageSources()) {
            String code = stripComments(Files.readString(file));
            Matcher m = QUALIFIED_USE.matcher(code);
            boolean found = m.find();
            assertThat(found).as("%s must not use a network/IO/SDK type by qualified name (found: %s)",
                file.getFileName(), found ? m.group() : "none").isFalse();
        }
    }

    /**
     * Proves the scans can actually fire (Reviewer finding): the stripper keeps string-literal content,
     * so a URL or vendor host inside a string literal is seen, while real comments are removed.
     */
    @Test
    void theCommentStripperIsStringLiteralAware_soTheEndpointAndVendorScansCanFire() {
        String source = "String u = \"https://api.example-vendor.com/v1\"; // trailing comment about openai\n"
            + "/* block mentioning anthropic */ String ok = \"fine\"; char q = '\"'; String esc = \"a\\\"//b\";\n";

        String code = stripComments(source);

        assertThat(code).contains("https://api.example-vendor.com/v1");
        assertThat(code).doesNotContain("trailing comment").doesNotContain("openai")
            .doesNotContain("block mentioning").doesNotContain("anthropic");
        assertThat(code).contains("String ok = \"fine\"").contains("a\\\"//b");
        assertThat(ENDPOINT_OR_CREDENTIAL.matcher(code).find()).as("URL in a string literal is detected").isTrue();
        assertThat(VENDOR.matcher(stripComments("String h = \"api.openai.com\";")).find())
            .as("vendor host in a string literal is detected").isTrue();
        assertThat(VENDOR.matcher(stripComments("String h = \"ollama\";")).find()).isTrue();
        assertThat(QUALIFIED_USE.matcher(stripComments("var c = java.net.http.HttpClient.newBuilder();")).find())
            .as("a fully-qualified HTTP client use without an import is detected").isTrue();
    }

    @Test
    void thePortHasExactlyOneAbstractMethod_aSingleAttemptInvoke() {
        List<Method> abstractMethods = Arrays.stream(ExecutionPort.class.getDeclaredMethods())
            .filter(m -> Modifier.isAbstract(m.getModifiers())).toList();

        assertThat(abstractMethods).hasSize(1);
        assertThat(abstractMethods.get(0).getName()).isEqualTo("invoke");
        assertThat(abstractMethods.get(0).getParameterTypes()).containsExactly(ExecutionRequest.class);
        assertThat(abstractMethods.get(0).getReturnType()).isEqualTo(ExecutionResult.class);
        assertThat(ExecutionPort.class.isInterface()).isTrue();
    }

    @Test
    void noCoreSourceImportsTheProviderAdapters_conventionsSection22() throws IOException {
        assertThat(CORE_DIR).isDirectory();
        try (Stream<Path> s = Files.walk(CORE_DIR)) {
            for (Path file : s.filter(p -> p.toString().endsWith(".java")).toList()) {
                for (String imported : imports(file)) {
                    assertThat(imported).as("core source %s must not import providers.adapters", file.getFileName())
                        .doesNotContain("providers.adapters");
                }
            }
        }
    }

    @Test
    void theWholeMainTreeImportsNoHttpClientOrProviderSdk_importOnlyCheck() throws IOException {
        try (Stream<Path> s = Files.walk(MAIN_ROOT)) {
            for (Path file : s.filter(p -> p.toString().endsWith(".java")).toList()) {
                // The exemption is one file, not the package: only the JDK transport may import the HTTP client.
                boolean inSanctionedAdapter = file.toString().replace('\\', '/').contains(SANCTIONED_ADAPTER_DIR)
                    && file.getFileName().toString().equals("JdkHttpTransport.java");
                for (String imported : imports(file)) {
                    // Operator decision (real-provider MVP slice): exactly one adapter package may use the JDK
                    // HTTP client. Every other ban (SDKs, other HTTP stacks, web starters) still applies to it.
                    if (inSanctionedAdapter && imported.startsWith("java.net.http")) {
                        continue;
                    }
                    assertThat(BANNED_TREE_IMPORT_PREFIXES.stream().noneMatch(imported::startsWith))
                        .as("%s must not import %s", file, imported).isTrue();
                }
            }
        }
    }

    /** Every main source file in the tree, recursively, with a vacuity guard. */
    private static List<Path> allMainSources() throws IOException {
        try (Stream<Path> s = Files.walk(MAIN_ROOT)) {
            List<Path> files = s.filter(p -> p.toString().endsWith(".java")).sorted().toList();
            assertThat(files.size()).as("the recursive scan must see the real tree, not an empty one").isGreaterThan(50);
            return files;
        }
    }

    @Test
    void noMainSourceAnywhereInTheTree_usesTheHttpClientByQualifiedNameOrImport_exceptTheOneTransportFile() throws IOException {
        for (Path file : allMainSources()) {
            if (file.getFileName().toString().equals("JdkHttpTransport.java")
                    && file.toString().replace('\\', '/').contains(SANCTIONED_ADAPTER_DIR)) {
                continue;
            }
            String code = stripComments(Files.readString(file));
            assertThat(code).as("%s must not reference the JDK HTTP client (import or qualified use)", file)
                .doesNotContain("java.net.http");
            assertThat(code).as("%s must not use HttpClient by simple name", file).doesNotContain("HttpClient");
        }
    }

    @Test
    void theAdaptersTree_holdsOnlyTheSanctionedNestedPackageWithExactlyItsRegisteredFiles() throws IOException {
        List<String> subDirs;
        try (Stream<Path> s = Files.walk(PACKAGE_DIR)) {
            subDirs = s.filter(Files::isDirectory).filter(p -> !p.equals(PACKAGE_DIR))
                .map(p -> PACKAGE_DIR.relativize(p).toString().replace('\\', '/')).sorted().toList();
        }
        assertThat(subDirs).as("no unscanned nested directory may appear under providers/adapters").containsExactly("anthropic");
        try (Stream<Path> s = Files.list(PACKAGE_DIR.resolve("anthropic"))) {
            assertThat(s.map(p -> p.getFileName().toString()).sorted().toList()).containsExactly(
                "AnthropicConfig.java", "AnthropicMessagesExecutionPort.java", "AnthropicProviderFactory.java",
                "HttpTransport.java", "JdkHttpTransport.java");
        }
    }

    @Test
    void noSourceOutsideTheAnthropicPackage_importsTheAnthropicAdapter_providerSpecificLogicStaysOut() throws IOException {
        for (Path file : allMainSources()) {
            if (file.toString().replace('\\', '/').contains(SANCTIONED_ADAPTER_DIR)) {
                continue;
            }
            for (String imported : imports(file)) {
                assertThat(imported).as("%s must not import the provider-specific adapter", file)
                    .doesNotContain("providers.adapters.anthropic");
            }
            assertThat(stripComments(Files.readString(file))).as("%s must not name the adapter package", file)
                .doesNotContain("providers.adapters.anthropic");
        }
    }

    @Test
    void theNestedScan_wouldCatchAProhibitedImportInANestedFile() {
        // proves the recursive tree check can fire: a banned import inside a nested path is matched by the same predicate
        String nested = "package x;\nimport okhttp3.OkHttpClient;\nimport com.anthropic.client.AnthropicClient;\n";
        Matcher m = IMPORT.matcher(stripComments(nested));
        List<String> found = new ArrayList<>();
        while (m.find()) {
            found.add(m.group(1));
        }
        assertThat(found).hasSize(2);
        assertThat(found.stream().allMatch(i -> BANNED_TREE_IMPORT_PREFIXES.stream().anyMatch(i::startsWith))).isTrue();
    }

    @Test
    void thePomDeclaresNoProviderSdkOrHttpClientArtifact() throws IOException {
        String pom = Files.readString(Path.of("pom.xml")).toLowerCase();

        for (String artifact : List.of(
            "openai", "anthropic", "okhttp", "httpclient", "httpcomponents", "netty", "reactor",
            "spring-boot-starter-web", "spring-webflux", "langchain", "aws-sdk", "awssdk", "azure", "google-cloud")) {
            assertThat(pom).as("pom.xml must not declare %s", artifact).doesNotContain(artifact);
        }
    }
}
