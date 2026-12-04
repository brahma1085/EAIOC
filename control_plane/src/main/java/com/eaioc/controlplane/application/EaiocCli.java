package com.eaioc.controlplane.application;

import com.eaioc.controlplane.core.schemas.ControlPlaneRequest;
import com.eaioc.controlplane.core.schemas.RequestType;
import com.eaioc.controlplane.output_controls.OutputSchema;
import com.eaioc.controlplane.providers.adapters.ProviderFactory;
import com.eaioc.controlplane.providers.adapters.ProviderSelectionException;
import com.eaioc.controlplane.providers.profiles.ConfiguredPricingSource;
import com.eaioc.controlplane.providers.profiles.PricingSource;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

/**
 * Local command-line application ({@code REM-P0.6.C-05}): one request per process through the existing
 * {@link CentralExecutionLayer}. A local development tool, not a production service: no authentication,
 * no durable state, no tenant isolation. Flags and exit codes are unit-local, not a public contract.
 *
 * <p>Standard output carries only an accepted response; the report, help and logs go to standard error.
 * No path prints exception message text or a stack trace. This class declares no logger and no static
 * state that would initialize logging before {@link #main} has selected the logging configuration.
 *
 * <p>Phases, in order: (a) flags, files, input, unsupported requirements; (b) provider registration and
 * application context; (c) building the request; (d) central execution; (e) classifying and writing.
 */
public final class EaiocCli {

    static final String HELP = """
        EAIOC command line (local development tool; synthetic, non-sensitive input only)

          --help                      print this text
          --validate                  check the files and the provider registration; executes nothing
          --run                       execute one request

          --config <run.properties>   required with --validate and --run
          --policy <policy.properties>  required with --validate and --run
          --pricing <pricing.properties>  optional
          --input <file>              UTF-8 request text; --run reads standard input without it
          --correlation-id <id>       optional; defaults to the generated request id

        Only an accepted response is written to standard output. Use it only when the exit code is 0.
        Exit codes: 0 accepted; 1 unexpected error before execution; 2 configuration refusal;
        3 execution refused; 4 provider failed with a definite answer; 5 outcome unknown, do not rerun
        automatically; 6 response rejected or withheld; 7 provider unavailable or failed closed.
        """;

    /** One started application, able to execute one command. */
    interface Session extends AutoCloseable {
        ExecutionOutcome execute(ExecutionCommand command);

        @Override
        void close();
    }

    /** The seam between the command line and the application; the production one is {@link SpringBackend}. */
    interface Backend {
        /** Checks provider registration without reading any provider setting. */
        void checkRegistration(String providerId);

        Session open(CliConfiguration.Settings settings);
    }

    private EaiocCli() {
    }

    public static void main(String[] args) {
        System.setProperty("logback.configurationFile", "eaioc-cli-logback.xml");   // before any logger exists
        PrintStream stdout = System.out;
        PrintStream stderr = System.err;
        System.setOut(stderr);   // nothing but the accepted response may reach standard output
        Thread.setDefaultUncaughtExceptionHandler((thread, failure) -> {
            // never print a stack trace; the main thread's own handling decides the exit code
        });
        int code;
        try {
            code = run(args, System.in, stdout, stderr, new SpringBackend());
        } catch (Throwable unexpected) {
            // run() handles every phase itself; if something still escapes, the phase is not known
            code = CliReport.OUTCOME_UNCERTAIN;
            emit(stderr, CliReport.UNKNOWN_OUTCOME_WARNING + "\nexit_code=" + code + "\n");
        }
        System.exit(code);
    }

    static int run(String[] args, InputStream stdin, PrintStream stdout, PrintStream stderr, Backend backend) {
        // ---- (a) flags, files, input, unsupported requirements --------------------------------
        Flags flags;
        CliConfiguration.Settings settings;
        String input = null;
        try {
            flags = Flags.parse(args);
            if (flags.mode == Mode.HELP) {
                return emit(stderr, HELP) ? CliReport.ACCEPTED : CliReport.UNEXPECTED_BEFORE_EXECUTION;
            }
            settings = CliConfiguration.load(flags.path("--config"), flags.path("--policy"),
                flags.values.containsKey("--pricing") ? flags.path("--pricing") : null);
            if (flags.values.containsKey("--input")) {
                input = CliConfiguration.decodeInput(CliConfiguration.readFile("input file", flags.path("--input")));
            } else if (flags.mode == Mode.RUN) {
                input = CliConfiguration.decodeInput(readAll(stdin));
            }
        } catch (CliConfiguration.Refusal refusal) {
            emit(stderr, "EAIOC refused: " + refusal.getMessage()
                + "\nNothing was executed.\nexit_code=" + CliReport.CONFIGURATION_REFUSAL + "\n");
            return CliReport.CONFIGURATION_REFUSAL;
        } catch (Throwable unexpected) {
            return beforeExecution(stderr);
        }

        // ---- (b) provider registration and application context --------------------------------
        Session session;
        try {
            backend.checkRegistration(settings.providerId());
            if (flags.mode == Mode.VALIDATE) {
                return validated(stderr);
            }
            session = backend.open(settings);
        } catch (Throwable failure) {
            ProviderSelectionException refusal = selectionFailure(failure);
            if (refusal == null) {
                return beforeExecution(stderr);
            }
            emit(stderr, "EAIOC provider unavailable: " + refusal.reason()
                + "\nNo provider call was made.\nexit_code=" + CliReport.PROVIDER_UNAVAILABLE + "\n");
            return CliReport.PROVIDER_UNAVAILABLE;
        }

        // ---- (c) the request -------------------------------------------------------------------
        String requestId;
        String correlationId;
        ExecutionCommand command;
        try {
            requestId = UUID.randomUUID().toString();
            correlationId = flags.values.getOrDefault("--correlation-id", requestId);
            command = command(settings, requestId, correlationId, input);
        } catch (Throwable unexpected) {
            closeQuietly(session);
            return beforeExecution(stderr);
        }

        // ---- (d) central execution and (e) outcome: from here any unexpected error is uncertain ----
        try {
            ExecutionOutcome outcome;
            try (Session open = session) {
                outcome = open.execute(command);
            }
            CliReport.Verdict verdict = CliReport.classify(outcome);
            // the report is rendered before anything is written: only a write failure may leave a response behind
            String report = CliReport.render(settings, requestId, correlationId, outcome, verdict);
            if (verdict.exitCode() == CliReport.ACCEPTED) {
                byte[] response = utf8(outcome.output().content());
                stdout.writeBytes(response);
                stdout.flush();
                if (stdout.checkError()) {
                    verdict = CliReport.uncertain("writing the response failed; standard output may hold "
                        + "partial text, which is not an accepted result");
                    report = CliReport.render(settings, requestId, correlationId, outcome, verdict);
                }
            }
            boolean reported = emit(stderr, report);
            // if the report cannot be written, the exit code is the only remaining signal
            return reported ? verdict.exitCode() : CliReport.OUTCOME_UNCERTAIN;
        } catch (Throwable unexpected) {
            emit(stderr, "\nEAIOC unexpected error after execution started.\n" + CliReport.UNKNOWN_OUTCOME_WARNING
                + "\nrequest_id=" + requestId + "\nexit_code=" + CliReport.OUTCOME_UNCERTAIN + "\n");
            return CliReport.OUTCOME_UNCERTAIN;
        }
    }

    /** The request: the approved inputs (D1-D3) and unit-specific constants for everything else. */
    private static ExecutionCommand command(
            CliConfiguration.Settings s, String requestId, String correlationId, String input) {
        ControlPlaneRequest request = new ControlPlaneRequest(
            s.schemaVersion(), requestId, correlationId, s.tenantId(), s.organizationId(),
            s.applicationId(), null, null, null, s.taskId(), null, 0,
            RequestType.GENERIC_LLM,
            input, null, null, null,
            s.quality(), s.latency(), s.budget(),
            s.classification(), List.of(), null,
            false,
            Map.of(), Instant.now(), null);
        // no required fields and the built-in extractor: no schema validation is performed
        return ExecutionCommand.of(request, s.providerId(), s.modelId(), s.timeoutMs(), s.policy(),
            new OutputSchema(List.of()));
    }

    private static int validated(PrintStream stderr) {
        StringBuilder text = new StringBuilder("EAIOC validation passed: the files are accepted and the provider "
            + "is registered. Nothing was executed, no provider setting was read, and the policy gate was not "
            + "run, so a run may still be refused.\n");
        CliReport.limitations(text);
        text.append("exit_code=0\n");
        return emit(stderr, text.toString()) ? CliReport.ACCEPTED : CliReport.UNEXPECTED_BEFORE_EXECUTION;
    }

    private static int beforeExecution(PrintStream stderr) {
        emit(stderr, "EAIOC unexpected error before execution. No provider call was made.\nexit_code="
            + CliReport.UNEXPECTED_BEFORE_EXECUTION + "\n");
        return CliReport.UNEXPECTED_BEFORE_EXECUTION;
    }

    /** Writes to the diagnostic stream; false when the write failed. */
    private static boolean emit(PrintStream stream, String text) {
        stream.print(text);
        stream.flush();
        return !stream.checkError();
    }

    private static byte[] utf8(String content) throws CharacterCodingException {
        java.nio.ByteBuffer encoded = StandardCharsets.UTF_8.newEncoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .encode(CharBuffer.wrap(content));
        byte[] out = new byte[encoded.remaining()];
        encoded.get(out);
        return out;
    }

    private static byte[] readAll(InputStream stdin) {
        try {
            return stdin.readAllBytes();
        } catch (IOException unreadable) {
            throw new CliConfiguration.Refusal("standard input cannot be read");
        }
    }

    private static ProviderSelectionException selectionFailure(Throwable failure) {
        Throwable current = failure;
        for (int depth = 0; current != null && depth < 32; depth++, current = current.getCause()) {
            if (current instanceof ProviderSelectionException refusal) {
                return refusal;
            }
        }
        return null;
    }

    private static void closeQuietly(Session session) {
        try {
            session.close();
        } catch (RuntimeException ignored) {
            // nothing was executed; the failure being reported already decides the exit code
        }
    }

    private enum Mode {
        HELP, VALIDATE, RUN
    }

    private record Flags(Mode mode, Map<String, String> values) {

        static Flags parse(String[] args) {
            Mode mode = null;
            Map<String, String> values = new HashMap<>();
            for (int i = 0; i < args.length; i++) {
                Mode requested = switch (args[i]) {
                    case "--help" -> Mode.HELP;
                    case "--validate" -> Mode.VALIDATE;
                    case "--run" -> Mode.RUN;
                    default -> null;
                };
                if (requested != null) {
                    if (mode != null) {
                        throw new CliConfiguration.Refusal("exactly one of --help, --validate, --run is allowed");
                    }
                    mode = requested;
                    continue;
                }
                String name = args[i];
                switch (name) {
                    case "--config", "--policy", "--pricing", "--input", "--correlation-id" -> {
                        if (i + 1 >= args.length || args[i + 1].isBlank() || args[i + 1].startsWith("--")) {
                            throw new CliConfiguration.Refusal("missing value for " + name);
                        }
                        if (CliConfiguration.hasControlCharacters(args[i + 1])) {
                            throw new CliConfiguration.Refusal("control character in the value of " + name);
                        }
                        if (values.put(name, args[++i]) != null) {
                            throw new CliConfiguration.Refusal("repeated flag " + name);
                        }
                    }
                    default -> throw new CliConfiguration.Refusal("unknown argument; see --help");
                }
            }
            if (mode == null) {
                throw new CliConfiguration.Refusal("one of --help, --validate, --run is required");
            }
            if (mode == Mode.HELP && !values.isEmpty()) {
                throw new CliConfiguration.Refusal("--help takes no other flags");
            }
            if (mode != Mode.HELP && (!values.containsKey("--config") || !values.containsKey("--policy"))) {
                throw new CliConfiguration.Refusal("--config and --policy are required");
            }
            return new Flags(mode, values);
        }

        Path path(String name) {
            try {
                return Path.of(values.get(name));
            } catch (java.nio.file.InvalidPathException invalid) {
                throw new CliConfiguration.Refusal("invalid path for " + name);
            }
        }
    }

    /** Starts the real composition root without {@code SpringApplication} (no banner, no external config). */
    static final class SpringBackend implements Backend {

        @Override
        public void checkRegistration(String providerId) {
            ProviderFactory.select(providerId, ProviderFactory.class.getClassLoader());
        }

        @Override
        public Session open(CliConfiguration.Settings settings) {
            AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
            // highest precedence: a stray environment variable can neither select a provider nor enable dedup
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("eaiocCli", Map.of(
                "eaioc.provider", settings.providerId(),
                "eaioc.optimization.duplicate-block-elimination.enabled", "false")));
            context.register(EaiocApplication.class);
            if (settings.pricing() != null) {
                context.registerBean("cliPricing", PricingSource.class,
                    () -> new ConfiguredPricingSource(List.of(settings.pricing())));
            }
            context.registerBean("cliAssemblyOverhead", AssemblyOverhead.class, settings::overhead);
            CentralExecutionLayer layer;
            try {
                context.refresh();
                layer = context.getBean(CentralExecutionLayer.class);
            } catch (Throwable failure) {
                context.close();
                throw failure;
            }
            return new Session() {
                @Override
                public ExecutionOutcome execute(ExecutionCommand command) {
                    return layer.execute(command);
                }

                @Override
                public void close() {
                    context.close();
                }
            };
        }
    }
}
