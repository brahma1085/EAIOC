package com.eaioc.controlplane.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.jar.JarFile;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The packaged jar run with {@code java -jar}, a cleared environment, a fake key and a loopback server.
 * <b>No external call is made.</b> Runs in {@code integration-test}, after packaging.
 */
class PackagedCliIT {

    private static final String KEY = "sk-test-FAKE-KEY-packaged-5151";
    private static final String PROMPT = "MARKER-PROMPT-synthetic: what is two plus two?";
    private static final String ANSWER = "MARKER-ANSWER four, 4, 四";

    @TempDir
    Path dir;

    private static HttpServer server;
    private static final AtomicInteger HITS = new AtomicInteger();
    private static final AtomicReference<String> BODY = new AtomicReference<>();
    private static final AtomicReference<String> SENT_KEY = new AtomicReference<>();
    private static volatile int status = 200;
    private static volatile String reply = "";
    private static volatile long delayMs;

    @BeforeAll
    static void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/messages", exchange -> {
            HITS.incrementAndGet();
            BODY.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            SENT_KEY.set(exchange.getRequestHeaders().getFirst("x-api-key"));
            try {
                Thread.sleep(delayMs);
                byte[] out = reply.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(status, out.length);
                exchange.getResponseBody().write(out);
            } catch (IOException ignored) {
                // the client gave up
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        }));
        server.start();
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
    }

    @BeforeEach
    void reset() {
        HITS.set(0);
        BODY.set(null);
        SENT_KEY.set(null);
        status = 200;
        delayMs = 0;
        reply = body("end_turn", ANSWER);
    }

    private static String body(String stopReason, String text) {
        String stop = stopReason == null ? "" : "\"stop_reason\":\"" + stopReason + "\",";
        return "{\"id\":\"msg_1\",\"type\":\"message\",\"model\":\"alias\",\"content\":[{\"type\":\"text\",\"text\":\""
            + text + "\"}]," + stop + "\"usage\":{\"input_tokens\":12,\"output_tokens\":7,"
            + "\"cache_read_input_tokens\":0,\"cache_creation_input_tokens\":0}}";
    }

    // ---- process helpers ------------------------------------------------------------------------

    private record Result(int code, String out, String err, byte[] outBytes) {
    }

    private static Path jar() {
        Path jar = Path.of(System.getProperty("eaioc.jar", ""));
        assertThat(jar).as("the packaged jar (system property eaioc.jar)").isRegularFile();
        return jar;
    }

    private static Map<String, String> settings() {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("EAIOC_ANTHROPIC_API_KEY", KEY);
        env.put("EAIOC_ANTHROPIC_DEFAULT_MAX_TOKENS", "64");
        env.put("EAIOC_ANTHROPIC_BASE_URL", "http://127.0.0.1:" + server.getAddress().getPort());
        env.put("EAIOC_ANTHROPIC_VERSION", "2023-06-01");
        env.put("EAIOC_ANTHROPIC_CONNECT_TIMEOUT_MS", "10000");
        env.put("EAIOC_ANTHROPIC_ALLOW_NON_DEFAULT_BASE_URL", "true");
        return env;
    }

    private Result java(Map<String, String> env, String stdin, String... args) {
        try {
            List<String> command = new ArrayList<>(List.of(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-jar", jar().toString()));
            command.addAll(List.of(args));
            Path out = Files.createTempFile(dir, "stdout", ".bin");
            Path err = Files.createTempFile(dir, "stderr", ".txt");
            ProcessBuilder builder = new ProcessBuilder(command)
                .redirectOutput(out.toFile()).redirectError(err.toFile());
            Map<String, String> environment = builder.environment();
            String systemRoot = System.getenv("SystemRoot");   // Windows needs it to open sockets
            environment.clear();
            if (systemRoot != null) {
                environment.put("SystemRoot", systemRoot);
            }
            environment.putAll(env);
            Process process = builder.start();
            try (OutputStream in = process.getOutputStream()) {
                in.write(stdin.getBytes(StandardCharsets.UTF_8));
            } catch (IOException closedEarly) {
                // the process may exit without reading its input
            }
            assertThat(process.waitFor(240, TimeUnit.SECONDS)).as("the process must finish").isTrue();
            byte[] outBytes = Files.readAllBytes(out);
            Result result = new Result(process.exitValue(), new String(outBytes, StandardCharsets.UTF_8),
                new String(Files.readAllBytes(err), StandardCharsets.UTF_8), outBytes);
            assertNeverLeaks(result);
            return result;
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    /** Holds for every run, whatever its outcome. */
    private static void assertNeverLeaks(Result r) {
        assertThat(r.out() + r.err()).doesNotContain(KEY);
        assertThat(r.err()).doesNotContain("MARKER-PROMPT", "MARKER-ANSWER", "Exception in thread", "\tat ",
            ":: Spring Boot ::");
        if (r.code() != 0) {
            assertThat(r.out()).as("no non-accepted response reaches standard output").isEmpty();
        }
    }

    private String[] files(String mode, Map<String, String> run, Map<String, String> policy, String... extra) {
        try {
            List<String> args = new ArrayList<>(List.of(mode,
                "--config", CliConfigurationTest.file(dir, "run.properties", run).toString(),
                "--policy", CliConfigurationTest.file(dir, "policy.properties", policy).toString()));
            args.addAll(List.of(extra));
            return args.toArray(String[]::new);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private String[] files(String mode) {
        return files(mode, CliConfigurationTest.runValues(), CliConfigurationTest.policyValues());
    }

    private static Map<String, String> run(String key, String value) {
        return CliConfigurationTest.with(CliConfigurationTest.runValues(), key, value);
    }

    private static Map<String, String> policy(String key, String value) {
        return CliConfigurationTest.with(CliConfigurationTest.policyValues(), key, value);
    }

    // ---- packaging ------------------------------------------------------------------------------

    @Test
    void theJarIsExecutable_andShipsTheRegistrationAndTheLoggingFile() throws IOException {
        try (JarFile jar = new JarFile(jar().toFile())) {
            assertThat(jar.getManifest().getMainAttributes().getValue("Start-Class"))
                .isEqualTo("com.eaioc.controlplane.application.EaiocCli");
            assertThat(jar.getManifest().getMainAttributes().getValue("Main-Class")).contains("JarLauncher");
            var registration = jar.getEntry(
                "BOOT-INF/classes/META-INF/services/com.eaioc.controlplane.providers.adapters.ProviderFactory");
            assertThat(registration).isNotNull();
            try (var in = jar.getInputStream(registration)) {
                assertThat(new String(in.readAllBytes(), StandardCharsets.UTF_8).strip())
                    .isEqualTo("com.eaioc.controlplane.providers.adapters.anthropic.AnthropicProviderFactory");
            }
            assertThat(jar.getEntry("BOOT-INF/classes/eaioc-cli-logback.xml")).isNotNull();
            assertThat(jar.stream().map(e -> e.getName()).filter(n -> n.contains("ScriptedExecutionPort")
                || n.contains("junit"))).isEmpty();
        }
    }

    @Test
    void helpAndValidationWork_withNoEnvironmentAtAll() {
        Result help = java(Map.of(), "", "--help");
        assertThat(help.code()).as(help.err()).isZero();
        assertThat(help.out()).isEmpty();
        assertThat(help.err()).contains("--run", "Exit codes");

        Result valid = java(Map.of(), "", files("--validate"));
        assertThat(valid.code()).as(valid.err()).isZero();
        assertThat(valid.out()).isEmpty();
        assertThat(valid.err()).contains("validation passed", "No savings are measured or claimed.");
        assertThat(HITS).hasValue(0);
    }

    // ---- success --------------------------------------------------------------------------------

    @Test
    void endToEnd_throughTheCentralLayerGatePortOutputControlsAndLedger() {
        Result r = java(settings(), PROMPT, files("--run"));
        assertThat(r.code()).as(r.err()).isZero();
        assertThat(r.outBytes()).isEqualTo(ANSWER.getBytes(StandardCharsets.UTF_8));
        assertThat(HITS).hasValue(1);
        assertThat(SENT_KEY).hasValue(KEY);
        assertThat(BODY.get()).contains(PROMPT, "\"max_tokens\":200", "model-under-test");
        assertThat(r.err()).contains(
            "event_type=SANITIZER_COMPLETED",
            "event_type=PRE_EXECUTION_BUDGET_ALLOWED",
            "event_type=PROMPT_ASSEMBLED",
            "event_type=OUTPUT_VALIDATED",
            "event_type=CENTRAL_EXECUTION_COMPLETED",
            "central_status=COMPLETED",
            "provider_finish_reason=STOP",
            "ledger_entry=recorded",
            "ledger_verified=false",
            "savings=NOT_MEASURED",
            "response_disposition=ACCEPTED_AND_WRITTEN");
        assertThat(r.err().strip()).endsWith("exit_code=0");
        assertThat(r.err()).doesNotContain(" DEBUG ", "org.springframework");
    }

    @Test
    void pricingAndAnInputFileWork() throws IOException {
        Path pricing = CliConfigurationTest.file(dir, "pricing.properties", CliConfigurationTest.pricingValues());
        Path input = Files.writeString(dir.resolve("input.txt"), PROMPT, StandardCharsets.UTF_8);
        Result r = java(settings(), "", files("--run", CliConfigurationTest.runValues(),
            CliConfigurationTest.policyValues(), "--pricing", pricing.toString(), "--input", input.toString(),
            "--correlation-id", "corr-packaged"));
        assertThat(r.code()).as(r.err()).isZero();
        assertThat(BODY.get()).contains(PROMPT);
        assertThat(r.err()).contains("correlation_id=corr-packaged", "measurement cost.input=");
    }

    @Test
    void strayEnvironmentVariables_neitherSelectAProviderNorEnableDeduplication() {
        Map<String, String> env = settings();
        env.put("EAIOC_PROVIDER", "no-such-provider");
        env.put("EAIOC_OPTIMIZATION_DUPLICATEBLOCKELIMINATION_ENABLED", "true");
        env.put("EAIOC_OPTIMIZATION_DUPLICATE_BLOCK_ELIMINATION_ENABLED", "true");
        String block = "same synthetic paragraph, long enough to be eligible for removal.";   // over 40 characters
        String repeated = block + "\n\n" + block;
        Result r = java(env, repeated, files("--run"));
        assertThat(r.code()).as(r.err()).isZero();
        assertThat(BODY.get()).contains(block + "\\n\\n" + block);
        assertThat(r.err()).doesNotContain("dedup_status");
    }

    // ---- code 2 ---------------------------------------------------------------------------------

    @Test
    void usageAndConfigurationErrors_exitTwo_withoutAnyProviderCall() {
        for (Result r : List.of(
                java(settings(), PROMPT),
                java(settings(), PROMPT, "--run"),
                java(settings(), PROMPT, "--nonsense"),
                java(settings(), "", files("--run")),
                java(settings(), PROMPT, files("--run", run("modelId", null), CliConfigurationTest.policyValues())),
                java(settings(), PROMPT, files("--run", run("providerId", null), CliConfigurationTest.policyValues())),
                java(settings(), PROMPT, files("--run", run("timeoutMs", "0"), CliConfigurationTest.policyValues())))) {
            assertThat(r.code()).as(r.err()).isEqualTo(2);
        }
        assertThat(HITS).hasValue(0);
    }

    @Test
    void unreadableMalformedAndInvalidFiles_exitTwo_withoutAnyProviderCall() throws IOException {
        String[] valid = files("--run");
        String run = valid[2];
        String policy = valid[4];
        String absent = dir.resolve("absent").toString();
        Path latin1 = Files.write(dir.resolve("latin1"), new byte[] {'a', '=', (byte) 0xE9});
        Path unparseable = Files.writeString(dir.resolve("unparseable"), "a=\\u12");
        Path duplicate = Files.writeString(dir.resolve("duplicate"),
            Files.readString(Path.of(run)) + "level=PUBLIC\n");
        Path badPricing = CliConfigurationTest.file(dir, "bad-pricing",
            CliConfigurationTest.with(CliConfigurationTest.pricingValues(), "currency", "usd"));
        List<String[]> cases = new ArrayList<>();
        for (String config : List.of(absent, latin1.toString(), unparseable.toString(), duplicate.toString())) {
            cases.add(new String[] {"--run", "--config", config, "--policy", policy});
        }
        cases.add(new String[] {"--run", "--config", run, "--policy", absent});
        for (String[] extra : List.of(
                new String[] {"--pricing", absent}, new String[] {"--pricing", badPricing.toString()},
                new String[] {"--input", absent}, new String[] {"--input", latin1.toString()})) {
            cases.add(new String[] {"--run", "--config", run, "--policy", policy, extra[0], extra[1]});
        }
        for (String[] args : cases) {
            Result r = java(settings(), PROMPT, args);
            assertThat(r.code()).as(String.join(" ", args) + r.err()).isEqualTo(2);
        }
        for (Map<String, String> bad : List.of(
                run("taskId", " "), run("unknownKey", "x"), run("interactive", "yes"), run("level", "public"))) {
            Result r = java(settings(), PROMPT, files("--run", bad, CliConfigurationTest.policyValues()));
            assertThat(r.code()).as(r.err()).isEqualTo(2);
        }
        assertThat(HITS).hasValue(0);
    }

    @Test
    void everyUnsupportedRequirement_exitsTwo_withoutAnyProviderCall_alsoUnderValidate() {
        List<Map<String, String>> runs = List.of(
            run("level", "INTERNAL"), run("containsPii", "true"), run("containsPii", null),
            run("piiCategories", "email"), run("dataResidency", "[]"), run("validationRequired", "true"),
            run("organizationId", "org-other"));
        List<Map<String, String>> policies = List.of(
            policy("dataResidency", "[]"), policy("modelAllowlist", "x"), policy("modelDenylist", "x"),
            policy("enabledStages", "x"), policy("disabledStages", "x"), policy("complianceFrameworks", "x"),
            policy("piiHandling", "SCRUB"), policy("shadowMode", "true"), policy("rolloutPct", "0.5"),
            policy("maxMonthlyCost", "10"));
        for (Map<String, String> run : runs) {
            Result r = java(settings(), PROMPT, files("--run", run, CliConfigurationTest.policyValues()));
            assertThat(r.code()).as(r.err()).isEqualTo(2);
        }
        for (Map<String, String> p : policies) {
            Result r = java(settings(), PROMPT, files("--run", CliConfigurationTest.runValues(), p));
            assertThat(r.code()).as(r.err()).isEqualTo(2);
        }
        assertThat(java(Map.of(), "", files("--validate", run("level", "RESTRICTED"),
            CliConfigurationTest.policyValues())).code()).isEqualTo(2);
        assertThat(HITS).hasValue(0);
    }

    @Test
    void aRolloutPctThatOnlyRoundsToOne_exitsTwo_beforeAnyProviderSettingIsRead() {
        for (String pct : List.of("1.0000000000000000001", "0.9999999999999999999")) {
            Map<String, String> unsupported = policy("rolloutPct", pct);
            // with no provider setting at all, a run that got as far as provider creation would exit 7
            for (Result r : List.of(
                    java(settings(), PROMPT, files("--run", CliConfigurationTest.runValues(), unsupported)),
                    java(Map.of(), PROMPT, files("--run", CliConfigurationTest.runValues(), unsupported)),
                    java(Map.of(), "", files("--validate", CliConfigurationTest.runValues(), unsupported)))) {
                assertThat(r.code()).as(pct + " " + r.err()).isEqualTo(2);
                assertThat(r.outBytes()).isEmpty();
                assertThat(r.err()).contains("rolloutPct other than 1.0");
            }
        }
        // the control for the claim above: an accepted value with no setting does reach provider creation
        Result accepted = java(Map.of(), PROMPT,
            files("--run", CliConfigurationTest.runValues(), policy("rolloutPct", "1.000")));
        assertThat(accepted.code()).as(accepted.err()).isEqualTo(7);
        assertThat(accepted.err()).contains("CREATION_FAILED");
        assertThat(HITS).hasValue(0);
    }

    // ---- code 3 ---------------------------------------------------------------------------------

    @Test
    void gateRefusals_exitThree_withoutAnyProviderCall() {
        for (Result r : List.of(
                java(settings(), PROMPT, files("--run", CliConfigurationTest.runValues(),
                    policy("tenantId", "tenant-other"))),
                java(settings(), PROMPT, files("--run", CliConfigurationTest.runValues(),
                    policy("effectiveUntil", "2026-02-01T00:00:00Z"))),
                java(settings(), PROMPT, files("--run", CliConfigurationTest.runValues(),
                    policy("maxCostPerRequest", "5"))),
                java(settings(), PROMPT, files("--run", CliConfigurationTest.runValues(),
                    policy("maxInputTokens", "100000"))),
                java(settings(), PROMPT, files("--run", run("maxOutputTokens", "0"),
                    CliConfigurationTest.policyValues())))) {
            assertThat(r.code()).as(r.err()).isEqualTo(3);
            assertThat(r.err()).contains("central_status=BLOCKED_BY_POLICY_GATE");
        }
        assertThat(HITS).hasValue(0);
    }

    // ---- codes 4 and 5 --------------------------------------------------------------------------

    @Test
    void aDefiniteProviderAnswer_exitsFour() throws IOException {
        status = 400;
        reply = "{\"error\":\"MARKER-ANSWER\"}";
        Result rejected = java(settings(), PROMPT, files("--run"));
        assertThat(rejected.code()).as(rejected.err()).isEqualTo(4);
        assertThat(rejected.err()).contains("provider_failure_class=NON_RETRYABLE");
        assertThat(HITS).hasValue(1);

        int closedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            closedPort = socket.getLocalPort();
        }
        Map<String, String> env = settings();
        env.put("EAIOC_ANTHROPIC_BASE_URL", "http://127.0.0.1:" + closedPort);
        Result refused = java(env, PROMPT, files("--run"));
        assertThat(refused.code()).as(refused.err()).isEqualTo(4);
        assertThat(refused.err()).contains("provider_failure_class=DEFINITELY_NOT_EXECUTED");
    }

    @Test
    void anUncertainOutcome_exitsFive_andSaysNotToRerun() {
        status = 500;
        assertUncertain(java(settings(), PROMPT, files("--run")));
        status = 200;
        reply = "not json";
        assertUncertain(java(settings(), PROMPT, files("--run")));
        reply = "x".repeat(4 * 1024 * 1024 + 1);
        assertUncertain(java(settings(), PROMPT, files("--run")));
        reply = body("end_turn", ANSWER);
        delayMs = 15_000;
        assertUncertain(java(settings(), PROMPT, files("--run", run("timeoutMs", "6000"),
            CliConfigurationTest.policyValues())));
        assertThat(HITS).hasValue(4);
    }

    private static void assertUncertain(Result r) {
        assertThat(r.code()).as(r.err()).isEqualTo(5);
        assertThat(r.err()).contains("OUTCOME UNKNOWN", "Do not rerun automatically",
            "provider_failure_class=OUTCOME_UNCERTAIN");
    }

    // ---- code 6 ---------------------------------------------------------------------------------

    @Test
    void responsesThatAreNotACompleteStop_areWithheldWithSix() {
        for (String stopReason : new String[] {"refusal", "tool_use", "max_tokens", "something_else", null}) {
            reply = body(stopReason, ANSWER);
            Result r = java(settings(), PROMPT, files("--run"));
            assertThat(r.code()).as(stopReason + " " + r.err()).isEqualTo(6);
            assertThat(r.err()).contains("response_disposition=WITHHELD");
        }
        reply = body("end_turn", "MARKER-ANSWER ".repeat(100));
        Result truncated = java(settings(), PROMPT, files("--run", run("maxOutputTokens", "5"),
            CliConfigurationTest.policyValues()));
        assertThat(truncated.code()).as(truncated.err()).isEqualTo(6);
        assertThat(truncated.err()).contains("response truncated: output controls");

        reply = body("max_tokens", "MARKER-ANSWER ".repeat(100));
        Result both = java(settings(), PROMPT, files("--run", run("maxOutputTokens", "5"),
            CliConfigurationTest.policyValues()));
        assertThat(both.code()).as(both.err()).isEqualTo(6);
        assertThat(both.err()).contains("response truncated: provider token limit and output controls");
    }

    @Test
    void aStopResponseWithNoUsableText_isWithheldWithSix_afterExactlyOneCall() {
        String noBlocks = body("end_turn", ANSWER).replaceFirst("\"content\":\\[[^\\]]*\\]", "\"content\":[]");
        String onlyAnotherBlockType = body("end_turn", ANSWER)
            .replaceFirst("\"type\":\"text\",\"text\"", "\"type\":\"thinking\",\"thinking\"");
        Map<String, String> replies = new LinkedHashMap<>();
        replies.put("empty text", body("end_turn", ""));
        replies.put("whitespace only", body("end_turn", "  \\t\\r\\n \\n "));
        replies.put("no content blocks", noBlocks);
        replies.put("only a non-text block", onlyAnotherBlockType);
        replies.forEach((name, answer) -> {
            HITS.set(0);
            reply = answer;
            Result r = java(settings(), PROMPT, files("--run"));
            assertThat(r.code()).as(name + " " + r.err()).isEqualTo(6);
            assertThat(r.outBytes()).as(name).isEmpty();
            assertThat(r.err()).contains("central_status=COMPLETED", "ledger_entry=recorded",
                "response_detail=response text is empty or whitespace-only", "response_disposition=WITHHELD");
            assertThat(r.err().strip()).endsWith("exit_code=6");
            assertThat(HITS).as(name + ": no automatic retry").hasValue(1);
        });
        assertThat(noBlocks).contains("\"content\":[]").doesNotContain("MARKER-ANSWER");
        assertThat(onlyAnotherBlockType).contains("\"thinking\"", "MARKER-ANSWER");

        // the control: usable text through the same jar is written exactly, surrounding whitespace included
        HITS.set(0);
        reply = body("end_turn", "  " + ANSWER + " \\n");
        Result accepted = java(settings(), PROMPT, files("--run"));
        assertThat(accepted.code()).as(accepted.err()).isZero();
        assertThat(accepted.outBytes()).isEqualTo(("  " + ANSWER + " \n").getBytes(StandardCharsets.UTF_8));
        assertThat(HITS).hasValue(1);
    }

    /** The boundary of the rule: "blank" is {@code String.isBlank()}, which does not count these. */
    @Test
    void aNonBreakingSpaceOrZeroWidthSpace_isNotBlank_andIsWrittenExactly() {
        Map<String, String> jsonEscapeToText = Map.of("\\u00a0", " ", "\\u200b", "​");
        jsonEscapeToText.forEach((escape, text) -> {
            HITS.set(0);
            reply = body("end_turn", escape);
            Result r = java(settings(), PROMPT, files("--run"));
            assertThat(r.code()).as(escape + " " + r.err()).isZero();
            assertThat(r.outBytes()).as(escape).isEqualTo(text.getBytes(StandardCharsets.UTF_8));
            assertThat(r.err()).contains("response_disposition=ACCEPTED_AND_WRITTEN")
                .doesNotContain("empty or whitespace-only");
            assertThat(HITS).as(escape).hasValue(1);
        });
    }

    /** A missing or null content array is an invalid reply, not blank text: its handling is unchanged. */
    @Test
    void aMissingOrNullContentField_staysAnInvalidProviderResponse_notABlankOne() {
        String valid = body("end_turn", ANSWER);
        String missing = valid.replaceFirst("\"content\":\\[[^\\]]*\\],", "");
        String nulled = valid.replaceFirst("\"content\":\\[[^\\]]*\\]", "\"content\":null");
        assertThat(missing).doesNotContain("\"content\"", "MARKER-ANSWER");
        assertThat(nulled).contains("\"content\":null").doesNotContain("MARKER-ANSWER");
        for (String answer : List.of(missing, nulled)) {
            HITS.set(0);
            reply = answer;
            Result r = java(settings(), PROMPT, files("--run"));
            assertUncertain(r);
            assertThat(r.err()).contains("central_status=PROVIDER_FAILED")
                .doesNotContain("empty or whitespace-only");
            assertThat(HITS).as("no automatic retry").hasValue(1);
        }
    }

    // ---- code 7 ---------------------------------------------------------------------------------

    @Test
    void providerUnavailability_exitsSeven_withoutAnyProviderCall() {
        Map<String, String> unknown = run("providerId", "no-such-provider");
        for (String mode : List.of("--run", "--validate")) {
            Result r = java(settings(), PROMPT, files(mode, unknown, CliConfigurationTest.policyValues()));
            assertThat(r.code()).as(r.err()).isEqualTo(7);
            assertThat(r.err()).contains("UNKNOWN_PROVIDER");
        }
        for (String name : settings().keySet()) {
            Map<String, String> env = settings();
            env.remove(name);
            Result r = java(env, PROMPT, files("--run"));
            assertThat(r.code()).as(name + " " + r.err()).isEqualTo(7);
            assertThat(r.err()).contains("CREATION_FAILED");
        }
        assertThat(HITS).hasValue(0);
    }
}
