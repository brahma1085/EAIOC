package com.eaioc.controlplane.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import com.eaioc.controlplane.accounting.ledger.CostLedgerEntry;
import com.eaioc.controlplane.accounting.ledger.CostLedgerStore;
import com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter;
import com.eaioc.controlplane.accounting.measurement.ExecutionMeasurementStore;
import com.eaioc.controlplane.accounting.producer.ExecutionEntryProducer;
import com.eaioc.controlplane.output_controls.OutputController;
import com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer;
import com.eaioc.controlplane.policy.context_policy.CostReconciler;
import com.eaioc.controlplane.policy.context_policy.OptimizationPolicy;
import com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetGate;
import com.eaioc.controlplane.policy.context_policy.PreExecutionCostEstimator;
import com.eaioc.controlplane.prompt_assembler.PromptAssembler;
import com.eaioc.controlplane.providers.adapters.ExecutionPort;
import com.eaioc.controlplane.providers.adapters.ExecutionRequest;
import com.eaioc.controlplane.providers.adapters.ExecutionResult;
import com.eaioc.controlplane.providers.adapters.ExecutionUsage;
import com.eaioc.controlplane.providers.profiles.ConfiguredConversionSource;
import com.eaioc.controlplane.providers.profiles.PricingSource;
import com.eaioc.controlplane.providers.profiles.TokenizerSource;
import com.sun.management.HotSpotDiagnosticMXBean;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.slf4j.LoggerFactory;

/**
 * <b>E1 — layer-overhead experiment harness ({@code REM-P0.6.C-02}).</b> Measures the absolute
 * in-process latency (and, separately, allocation and, if measurable, CPU time) that
 * {@link CentralExecutionLayer#execute} adds over an equivalent direct {@link ExecutionPort#invoke},
 * under a local, deterministic, non-network, single-thread workload with a test-double port.
 *
 * <p><b>Test-tree only; no production, {@code pom.xml} or existing-test change.</b> The class name has
 * no {@code *Test} suffix so the default surefire includes skip it; it is additionally gated by the
 * system property {@code eaioc.e1=true}. It reuses the labelled test stand-ins of
 * {@link ExecutionTestSupport} (test pricing with an explicit USD, test character-counter tokenizer, test
 * {@link AssemblyOverhead}); it makes <b>no claim about real provider cost, price, tokenizer or bound</b>
 * and sets no performance target. End-to-end timing is not component attribution.
 *
 * <p>Control C = build the {@link ExecutionRequest} the layer would build and call the same port.
 * Treatment T = {@code CentralExecutionLayer.execute} built without Spring. Both arms use one shared
 * {@link FixedPort}. Pass 1 (latency) uses only {@code System.nanoTime}; Pass 2 (allocation/CPU) is a
 * separate pass and never mixed into Pass 1.
 */
@EnabledIfSystemProperty(named = "eaioc.e1", matches = "true")
class LayerOverheadExperiment {

    // ---- registered parameters (defaults = the registration; overridable only for the self-test) ----
    static final int WARMUP = Integer.getInteger("eaioc.e1.warmup", 10_000);
    static final int MEASURED = Integer.getInteger("eaioc.e1.measured", 10_000);
    static final int ALLOC_ITERS = Integer.getInteger("eaioc.e1.alloc", 2_000);
    static final String RUN = System.getProperty("eaioc.e1.run", "1");
    /** E1-refined output root; the original dataset under target/e1 is never written by this harness version. */
    static final String OUT = System.getProperty("eaioc.e1.out", "e1-refined");
    static final String LOG_FIRST = System.getProperty("eaioc.e1.logfirst", "off");
    static final String TENANT = "tenant-a";
    static final String PROVIDER = ExecutionTestSupport.PROVIDER;
    static final String MODEL = ExecutionTestSupport.MODEL;
    static final int TIMEOUT_MS = 5_000;
    static final int MAX_OUT = 200;
    static final int[] SIZES = {1024, 8192};
    static final String CONTENT_200 = "x".repeat(200);

    static volatile long SINK;
    static int BLOCK_INDEX;
    static final String[] COMPONENT_LOGGERS = {
        "com.eaioc.controlplane.pipeline.t1_context.sanitizer.Sanitizer",
        "com.eaioc.controlplane.prompt_assembler.PromptAssembler",
        "com.eaioc.controlplane.output_controls.OutputController",
        "com.eaioc.controlplane.policy.context_policy.PreExecutionBudgetGate",
        "com.eaioc.controlplane.policy.context_policy.CostReconciler",
        "com.eaioc.controlplane.accounting.measurement.ExecutionLedgerWriter",
        "com.eaioc.controlplane.accounting.ledger.LedgerObservability",
        "com.eaioc.controlplane.application.CentralExecutionLayer"};

    // ------------------------------------------------------------------ test doubles

    /** TEST ONLY: deterministic, instant, vendor-neutral port shared by both arms. */
    static final class FixedPort implements ExecutionPort {
        final ExecutionUsage usage;
        long calls;
        boolean capture;
        String lastPrompt;
        ExecutionRequest lastRequest;
        long breakAfter = -1;          // self-test: after this many calls return a result with another id

        FixedPort(ExecutionUsage usage) {
            this.usage = usage;
        }

        @Override
        public ExecutionResult invoke(ExecutionRequest r) {
            calls++;
            if (capture) {
                lastPrompt = r.promptContent();
                lastRequest = r;
            }
            String id = (breakAfter >= 0 && calls > breakAfter) ? "other-" + r.requestId() : r.requestId();
            return new ExecutionResult(id, r.providerId(), r.modelId(), CONTENT_200,
                ExecutionResult.FinishReason.STOP, usage, 0L, null, 0L, 0L);
        }
    }

    /** Logging variant T-fmt: formats every message, then discards it (no console or file I/O). */
    static final class FormatAppender extends AppenderBase<ILoggingEvent> {
        long lines;
        long chars;

        @Override
        protected void append(ILoggingEvent e) {
            lines++;
            chars += e.getFormattedMessage().length();
        }
    }

    record Rig(CentralExecutionLayer layer, ExecutionLedgerWriter writer) {
    }

    // ------------------------------------------------------------------ the registered experiment

    @Test
    void runExperiment() throws Exception {
        Path dir = Paths.get("target", OUT, "run" + RUN);
        Files.createDirectories(dir);
        writeEnvironment(dir);
        List<String> order = "fmt".equals(LOG_FIRST) ? List.of("fmt", "off") : List.of("off", "fmt");
        try (BufferedWriter summary = Files.newBufferedWriter(dir.resolve("summary.csv"), StandardCharsets.UTF_8)) {
            summary.write("run,workload,variant,arm,metric,value\n");
            int[] sizeOrder = "8".equals(System.getProperty("eaioc.e1.wfirst", "1")) ? new int[] {8192, 1024} : new int[] {1024, 8192};
            for (int size : sizeOrder) {
                for (String variant : order) {
                    runBlock(dir, summary, size, variant, WARMUP, MEASURED, ALLOC_ITERS, -1);
                }
            }
        }
        Files.writeString(dir.resolve("integrity.txt"),
            "run " + RUN + ": all integrity assertions passed for every block\n", StandardCharsets.UTF_8);
    }

    /** Registered failure-path: a port that stops echoing request ids must abort the run via the integrity checks. */
    @Test
    @EnabledIfSystemProperty(named = "eaioc.e1.selftest", matches = "true")
    void failurePathAbortsOnABrokenPort() throws Exception {
        Path dir = Paths.get("target", OUT, "selftest");
        Files.createDirectories(dir);
        try (BufferedWriter summary = Files.newBufferedWriter(dir.resolve("summary.csv"), StandardCharsets.UTF_8)) {
            AssertionError e = assertThrows(AssertionError.class,
                () -> runBlock(dir, summary, 1024, "off", 50, 50, 20, 10));
            assertTrue(e.getMessage().contains("integrity"), e.getMessage());
        }
    }

    // ------------------------------------------------------------------ one block

    private static void runBlock(Path dir, BufferedWriter summary, int size, String variant,
            int warmup, int measured, int allocIters, long breakAfter) throws Exception {
        String work = "W" + (size / 1024) + "KB";
        FormatAppender fmt = setLogging(variant);

        String userInput = userInput(size);
        String expectedPrompt = ExecutionTestSupport.SECURITY_INSTRUCTION + "\n" + userInput;
        String expectedHash = sha256(expectedPrompt);
        ExecutionUsage usage = new ExecutionUsage(size / 4, 60, 0L, 0L);
        FixedPort port = new FixedPort(usage);
        Rig rig = rig(port);
        OptimizationPolicy policy = ExecutionTestSupport.policy(TENANT);
        String prefix = "e1r-" + RUN + "-" + work + "-" + variant + "-";

        String controlPrompt = expectedPrompt;   // prebuilt once, outside every timed region
        ExecutionCommand[] warm = commands(prefix + "t-w-", warmup, userInput, policy);
        ExecutionCommand[] meas = commands(prefix + "t-m-", measured, userInput, policy);
        ExecutionCommand[] alloc = commands(prefix + "t-a-", allocIters, userInput, policy);
        ExecutionCommand[] probe = commands(prefix + "t-p-", 1, userInput, policy);
        String[] cWarm = ids(prefix + "c-w-", warmup);
        String[] cMeas = ids(prefix + "c-m-", measured);
        String[] cAlloc = ids(prefix + "c-a-", allocIters);
        String cProbe = prefix + "c-p-0";
        System.gc();   // outside every window: same starting heap state for each block

        Counters ctr = new Counters();

        // ---- warm-up (discarded): both arms, alternating
        timedPass(rig, port, ctr, warm, cWarm, controlPrompt, warmup);

        // ---- integrity capture: the prompt each arm actually sends (untimed)
        port.capture = true;
        ExecutionOutcome po = rig.layer().execute(probe[0]);
        String treatmentPrompt = port.lastPrompt;
        ExecutionRequest treatmentReq = port.lastRequest;
        long linesBeforeControl = fmt == null ? 0 : fmt.lines;
        port.invoke(controlRequest(cProbe, controlPrompt));
        ExecutionRequest controlReq = port.lastRequest;
        long linesAfterControl = fmt == null ? 0 : fmt.lines;
        port.capture = false;
        assertEquals(linesBeforeControl, linesAfterControl, "integrity: the control arm must emit no log line");
        assertEquals(treatmentReq.modelId(), controlReq.modelId(), "integrity: model differs between arms");
        assertEquals(treatmentReq.providerId(), controlReq.providerId(), "integrity: provider differs between arms");
        assertEquals(treatmentReq.maxOutputTokens(), controlReq.maxOutputTokens(), "integrity: maxOutputTokens differs between arms");
        assertEquals(treatmentReq.timeoutMs(), controlReq.timeoutMs(), "integrity: timeout differs between arms");
        assertEquals(treatmentReq.tenantId(), controlReq.tenantId(), "integrity: tenant differs between arms");
        assertEquals(treatmentReq.requestId().length(), controlReq.requestId().length(), "integrity: request-id shape differs between arms");
        assertEquals(treatmentReq.providerHints(), controlReq.providerHints(), "integrity: provider hints differ between arms");
        ctr.trt++;
        ctr.ctl++;
        if (po.status() != ExecutionOutcome.Status.COMPLETED) {
            ctr.nonCompleted++;
        }
        assertEquals(sha256(treatmentPrompt), sha256(controlReq.promptContent()), "integrity: prompt hashes differ between arms");
        assertEquals(expectedHash, sha256(treatmentPrompt), "integrity: sent prompt differs from the expected prompt");
        if (breakAfter >= 0) {
            port.breakAfter = port.calls + breakAfter;
        }

        // ---- Pass 1: latency (nanoTime only)
        boolean wantInfo = "fmt".equals(variant);
        for (String comp : COMPONENT_LOGGERS) {
            assertEquals(wantInfo, LoggerFactory.getLogger(comp).isInfoEnabled(), "integrity: effective INFO level of " + comp + " does not match variant " + variant);
        }
        com.sun.management.OperatingSystemMXBean osb =
            (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        osb.getCpuLoad();            // reset the "since last call" baseline
        osb.getProcessCpuLoad();
        long cpuProcBefore = osb.getProcessCpuTime();
        long linesBefore = fmt == null ? 0 : fmt.lines;
        long compBefore = ManagementFactory.getCompilationMXBean().getTotalCompilationTime();
        long[] gcBefore = gc();
        long wallStart = System.nanoTime();
        long[][] lat = timedPass(rig, port, ctr, meas, cMeas, controlPrompt, measured);
        long wallNs = System.nanoTime() - wallStart;
        long cpuProcAfter = osb.getProcessCpuTime();
        double sysLoadWindow = osb.getCpuLoad();     // system-wide load since the previous getCpuLoad call (approx. the Pass-1 window)
        double procLoadWindow = osb.getProcessCpuLoad();
        long[] gcAfter = gc();
        long compAfter = ManagementFactory.getCompilationMXBean().getTotalCompilationTime();
        long linesInWindow = fmt == null ? 0 : fmt.lines - linesBefore;
        Runtime rt = Runtime.getRuntime();
        long heapAfter = rt.totalMemory() - rt.freeMemory();
        long[] c = lat[0];
        long[] t = lat[1];
        long[] d = new long[measured];
        for (int i = 0; i < measured; i++) {
            d[i] = t[i] - c[i];
        }

        long[] dEven = new long[(measured + 1) / 2];
        long[] dOdd = new long[measured / 2];
        for (int i = 0; i < measured; i++) {
            if ((i & 1) == 0) {
                dEven[i / 2] = d[i];
            } else {
                dOdd[i / 2] = d[i];
            }
        }

        // ---- Pass 2: allocation / CPU (separate; never mixed into Pass 1)
        long[][] a2 = allocPass(rig, port, ctr, alloc, cAlloc, controlPrompt, allocIters);

        // ---- integrity assertions (abort on any failure)
        long expectedCtl = warmup + measured + allocIters + 1L;
        if (fmt != null) {
            assertTrue(linesInWindow > 0, "integrity: T-fmt appender received no event in the measured window");
            SINK ^= fmt.chars;
        } else {
            assertEquals(0L, linesInWindow, "integrity: T-off must deliver no event to any appender");
        }
        assertEquals(0L, ctr.nonCompleted, "integrity: " + ctr.nonCompleted + " treatment call(s) not COMPLETED");
        assertEquals(expectedCtl, ctr.ctl, "integrity: control execution count");
        assertEquals(expectedCtl, ctr.trt, "integrity: treatment execution count");
        assertEquals(ctr.ctl + ctr.trt, port.calls, "integrity: port call count must equal control + treatment executions (the two untimed capture calls are counted in both)");
        int entries = 0;
        for (ExecutionCommand[] group : new ExecutionCommand[][] {warm, meas, alloc, probe}) {
            for (ExecutionCommand cmd : group) {
                CostLedgerEntry e = rig.writer().findExisting(TENANT, cmd.request().requestId()).orElse(null);
                assertTrue(e != null, "integrity: no ledger entry for " + cmd.request().requestId());
                assertTrue(!e.verified(), "integrity: ledger entry must be verified=false");
                entries++;
            }
        }
        assertEquals((long) expectedCtl, (long) entries, "integrity: exactly one unverified ledger entry per treatment request id");

        // ---- raw samples
        try (BufferedWriter w = Files.newBufferedWriter(dir.resolve("raw_latency_" + work + "_" + variant + ".csv"), StandardCharsets.UTF_8)) {
            w.write("i,first_arm,control_ns,treatment_ns\n");
            for (int i = 0; i < measured; i++) {
                w.write(i + "," + ((i & 1) == 0 ? "C" : "T") + "," + c[i] + "," + t[i] + "\n");
            }
        }
        try (BufferedWriter w = Files.newBufferedWriter(dir.resolve("raw_alloc_" + work + "_" + variant + ".csv"), StandardCharsets.UTF_8)) {
            w.write("i,control_alloc_bytes,treatment_alloc_bytes,control_cpu_ns,treatment_cpu_ns\n");
            for (int i = 0; i < allocIters; i++) {
                w.write(i + "," + a2[0][i] + "," + a2[1][i] + "," + (a2[2] == null ? "NA" : a2[2][i]) + "," + (a2[3] == null ? "NA" : a2[3][i]) + "\n");
            }
        }

        // ---- summary rows
        String pre = RUN + "," + work + "," + variant + ",";
        BLOCK_INDEX++;
        stat(summary, pre, "C", "latency_ns", c);
        stat(summary, pre, "T", "latency_ns", t);
        stat(summary, pre, "T-C", "paired_diff_ns", d);
        summary.write(pre + "T-C,p99T_minus_p99C_ns," + (pct(sorted(t), 0.99) - pct(sorted(c), 0.99)) + "\n");
        stationarity(summary, pre, "C", c);
        stationarity(summary, pre, "T", t);
        stationarity(summary, pre, "T-C", d);
        summary.write(pre + "C,calls_above_10x_p50," + above(c) + "\n");
        summary.write(pre + "T,calls_above_10x_p50," + above(t) + "\n");
        summary.write(pre + "ALL,gc_count_in_window," + (gcAfter[0] - gcBefore[0]) + "\n");
        summary.write(pre + "ALL,gc_time_ms_in_window," + (gcAfter[1] - gcBefore[1]) + "\n");
        summary.write(pre + "ALL,heap_after_bytes," + heapAfter + "\n");
        summary.write(pre + "ALL,jit_compile_ms_in_pass1," + (compAfter - compBefore) + "\n");
        summary.write(pre + "ALL,log_events_in_pass1_window," + linesInWindow + "\n");
        summary.write(pre + "T-C,paired_diff_even_i_p50_ns(C_first)," + pct(sorted(dEven), 0.5) + "\n");
        summary.write(pre + "T-C,paired_diff_odd_i_p50_ns(T_first)," + pct(sorted(dOdd), 0.5) + "\n");
        summary.write(pre + "ALL,block_index," + BLOCK_INDEX + "\n");
        summary.write(pre + "ALL,block_timestamp_utc," + Instant.now() + "\n");
        summary.write(pre + "ALL,in_jvm_system_cpu_load_pass1_window," + String.format("%.3f", sysLoadWindow) + "\n");
        summary.write(pre + "ALL,in_jvm_process_cpu_load_pass1_window," + String.format("%.3f", procLoadWindow) + "\n");
        summary.write(pre + "ALL,in_jvm_process_cpu_time_ms_pass1," + TimeUnit.NANOSECONDS.toMillis(cpuProcAfter - cpuProcBefore) + "\n");
        summary.write(pre + "ALL,pass1_wall_ms," + TimeUnit.NANOSECONDS.toMillis(wallNs) + "\n");
        summary.write(pre + "ALL,iterations_per_arm," + measured + "\n");
        summary.write(pre + "C,alloc_bytes_mean," + mean(a2[0]) + "\n");
        summary.write(pre + "T,alloc_bytes_mean," + mean(a2[1]) + "\n");
        summary.write(pre + "C,alloc_bytes_p50," + pct(sorted(a2[0]), 0.5) + "\n");
        summary.write(pre + "T,alloc_bytes_p50," + pct(sorted(a2[1]), 0.5) + "\n");
        if (a2[2] != null) {
            summary.write(pre + "C,cpu_ns_p50," + pct(sorted(a2[2]), 0.5) + "\n");
            summary.write(pre + "T,cpu_ns_p50," + pct(sorted(a2[3]), 0.5) + "\n");
        } else {
            summary.write(pre + "ALL,cpu_ns,NOT MEASURED\n");
        }
        summary.write(pre + "T,ledger_entries_unverified," + entries + "\n");
        summary.write(pre + "T,treatment_not_completed," + ctr.nonCompleted + "\n");
        summary.write(pre + "ALL,control_executions," + ctr.ctl + "\n");
        summary.write(pre + "ALL,treatment_executions," + ctr.trt + "\n");
        summary.write(pre + "ALL,port_calls," + port.calls + "\n");
        summary.write(pre + "ALL,prompt_sha256," + expectedHash + "\n");
        if (fmt != null) {
            summary.write(pre + "T,log_lines_per_treatment_call," + String.format("%.2f", fmt.lines / (double) ctr.trt) + "\n");
        }
        rig = null;
        System.gc();
        summary.write(pre + "ALL,live_heap_after_forced_gc_bytes_block_end," + (rt.totalMemory() - rt.freeMemory()) + "\n");
        summary.flush();
        System.out.println("E1 run " + RUN + " " + work + " " + variant + ": C p50=" + pct(sorted(c), 0.5) + "ns T p50="
            + pct(sorted(t), 0.5) + "ns d p50=" + pct(sorted(d), 0.5) + "ns gc=" + (gcAfter[0] - gcBefore[0]));
    }

    // ------------------------------------------------------------------ timing passes

    static final class Counters {
        long ctl;
        long trt;
        long nonCompleted;
    }

    /** Pass 1 body (also used, discarded, for warm-up). Returns {controlNs[], treatmentNs[]}. */
    private static long[][] timedPass(Rig rig, FixedPort port, Counters ctr, ExecutionCommand[] cmds,
            String[] cids, String controlPrompt, int n) {
        long[] c = new long[n];
        long[] t = new long[n];
        long acc = 0;
        for (int i = 0; i < n; i++) {
            if ((i & 1) == 0) {
                long s = System.nanoTime();
                ExecutionRequest r = controlRequest(cids[i], controlPrompt);
                ExecutionResult res = port.invoke(r);
                long x = res.content().length();
                c[i] = System.nanoTime() - s;
                acc += x;
                ctr.ctl++;
                s = System.nanoTime();
                ExecutionOutcome o = rig.layer().execute(cmds[i]);
                long y = consume(o);
                t[i] = System.nanoTime() - s;
                acc += y;
                ctr.trt++;
                if (o.status() != ExecutionOutcome.Status.COMPLETED) {
                    ctr.nonCompleted++;
                }
            } else {
                long s = System.nanoTime();
                ExecutionOutcome o = rig.layer().execute(cmds[i]);
                long y = consume(o);
                t[i] = System.nanoTime() - s;
                acc += y;
                ctr.trt++;
                if (o.status() != ExecutionOutcome.Status.COMPLETED) {
                    ctr.nonCompleted++;
                }
                s = System.nanoTime();
                ExecutionRequest r = controlRequest(cids[i], controlPrompt);
                ExecutionResult res = port.invoke(r);
                long x = res.content().length();
                c[i] = System.nanoTime() - s;
                acc += x;
                ctr.ctl++;
            }
        }
        SINK ^= acc;
        return new long[][] {c, t};
    }

    /** E1-refined: the treatment arm reads the response content length inside its timed region, exactly as the control arm does. */
    private static long consume(ExecutionOutcome o) {
        return o.output() == null ? 0L : o.output().content().length();
    }

    private static final com.sun.management.ThreadMXBean TMX =
        (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
    private static final boolean CPU_OK = cpuResolutionOk();

    /** Pass 2 body. Returns {controlAlloc[], treatmentAlloc[], controlCpu[]|null, treatmentCpu[]|null}. */
    private static long[][] allocPass(Rig rig, FixedPort port, Counters ctr, ExecutionCommand[] cmds,
            String[] cids, String controlPrompt, int n) {
        long[] ca = new long[n];
        long[] ta = new long[n];
        long[] cc = CPU_OK ? new long[n] : null;
        long[] tc = CPU_OK ? new long[n] : null;
        long acc = 0;
        for (int i = 0; i < n; i++) {
            boolean controlFirst = (i & 1) == 0;
            for (int k = 0; k < 2; k++) {
                boolean control = (k == 0) == controlFirst;
                long a0 = TMX.getCurrentThreadAllocatedBytes();
                long u0 = CPU_OK ? TMX.getCurrentThreadCpuTime() : 0;
                if (control) {
                    ExecutionRequest r = controlRequest(cids[i], controlPrompt);
                    ExecutionResult res = port.invoke(r);
                    acc += res.content().length();
                    ctr.ctl++;
                } else {
                    ExecutionOutcome o = rig.layer().execute(cmds[i]);
                    acc += consume(o);
                    ctr.trt++;
                    if (o.status() != ExecutionOutcome.Status.COMPLETED) {
                        ctr.nonCompleted++;
                    }
                }
                long a1 = TMX.getCurrentThreadAllocatedBytes();
                long u1 = CPU_OK ? TMX.getCurrentThreadCpuTime() : 0;
                if (control) {
                    ca[i] = a1 - a0;
                    if (CPU_OK) {
                        cc[i] = u1 - u0;
                    }
                } else {
                    ta[i] = a1 - a0;
                    if (CPU_OK) {
                        tc[i] = u1 - u0;
                    }
                }
            }
        }
        SINK ^= acc;
        return new long[][] {ca, ta, cc, tc};
    }

    // ------------------------------------------------------------------ construction

    private static Rig rig(FixedPort port) {
        PricingSource pricing = ExecutionTestSupport.pricing();
        TokenizerSource tokenizer = (p, m) -> ExecutionTestSupport.charTokenizer(p, m);
        Clock clock = Clock.fixed(ExecutionTestSupport.NOW, ZoneOffset.UTC);
        PreExecutionBudgetGate gate = new PreExecutionBudgetGate(
            new PreExecutionCostEstimator(pricing, new ConfiguredConversionSource(List.of()), tokenizer), clock);
        CostLedgerStore store = new CostLedgerStore();
        ExecutionLedgerWriter writer = new ExecutionLedgerWriter(store);
        ExecutionEntryProducer producer = new ExecutionEntryProducer(writer, new ExecutionMeasurementStore());
        CentralExecutionLayer layer = new CentralExecutionLayer(new Sanitizer(), gate, new PromptAssembler(),
            new OutputController(), producer, writer, new CostReconciler(), pricing, clock,
            new AssemblyOverhead(0), port);
        return new Rig(layer, writer);
    }

    private static ExecutionCommand[] commands(String idPrefix, int n, String userInput, OptimizationPolicy policy) {
        ExecutionCommand[] out = new ExecutionCommand[n];
        for (int i = 0; i < n; i++) {
            out[i] = ExecutionTestSupport.command(
                ExecutionTestSupport.request(idPrefix + i, TENANT, userInput, ExecutionTestSupport.constrained()), policy);
        }
        return out;
    }

    private static String[] ids(String prefix, int n) {
        String[] s = new String[n];
        for (int i = 0; i < n; i++) {
            s[i] = prefix + i;
        }
        return s;
    }

    private static ExecutionRequest controlRequest(String id, String prebuiltPrompt) {
        return new ExecutionRequest(id, TENANT, MODEL, PROVIDER, prebuiltPrompt, MAX_OUT, TIMEOUT_MS, id, Map.of());
    }

    private static String userInput(int size) {
        String unit = "the quick brown fox jumps over the lazy dog. ";
        StringBuilder sb = new StringBuilder(size);
        while (sb.length() < size) {
            sb.append(unit);
        }
        sb.setLength(size);
        // a trailing space would be stripped by some normalizers; end with a letter so the text is stable
        sb.setCharAt(size - 1, 'x');
        return sb.toString();
    }

    // ------------------------------------------------------------------ logging variants

    private static FormatAppender setLogging(String variant) {
        Logger root = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
        root.detachAndStopAllAppenders();
        if ("off".equals(variant)) {
            root.setLevel(Level.OFF);
            return null;
        }
        FormatAppender a = new FormatAppender();
        a.setContext(root.getLoggerContext());
        a.start();
        root.addAppender(a);
        root.setLevel(Level.INFO);
        return a;
    }

    // ------------------------------------------------------------------ statistics

    private static long[] sorted(long[] x) {
        long[] s = x.clone();
        Arrays.sort(s);
        return s;
    }

    /** Nearest-rank percentile of an already sorted array. */
    private static long pct(long[] s, double p) {
        int idx = (int) Math.ceil(p * s.length) - 1;
        return s[Math.max(0, Math.min(s.length - 1, idx))];
    }

    private static double mean(long[] x) {
        double sum = 0;
        for (long v : x) {
            sum += v;
        }
        return sum / x.length;
    }

    private static long above(long[] x) {
        long limit = 10 * pct(sorted(x), 0.5);
        long n = 0;
        for (long v : x) {
            if (v > limit) {
                n++;
            }
        }
        return n;
    }

    private static void stat(BufferedWriter w, String pre, String arm, String metric, long[] x) throws IOException {
        long[] s = sorted(x);
        w.write(pre + arm + "," + metric + "_p50," + pct(s, 0.50) + "\n");
        w.write(pre + arm + "," + metric + "_p95," + pct(s, 0.95) + "\n");
        w.write(pre + arm + "," + metric + "_p99," + pct(s, 0.99) + "\n");
        w.write(pre + arm + "," + metric + "_max," + s[s.length - 1] + "\n");
        w.write(pre + arm + "," + metric + "_iqr," + (pct(s, 0.75) - pct(s, 0.25)) + "\n");
        w.write(pre + arm + "," + metric + "_mean," + String.format("%.1f", mean(x)) + "\n");
    }

    private static void stationarity(BufferedWriter w, String pre, String arm, long[] x) throws IOException {
        int h = x.length / 2;
        long first = pct(sorted(Arrays.copyOfRange(x, 0, h)), 0.5);
        long second = pct(sorted(Arrays.copyOfRange(x, h, x.length)), 0.5);
        w.write(pre + arm + ",stationarity_p50_first_half_ns," + first + "\n");
        w.write(pre + arm + ",stationarity_p50_second_half_ns," + second + "\n");
        w.write(pre + arm + ",stationarity_drift_pct," + String.format("%.2f", first == 0 ? 0.0 : 100.0 * (second - first) / first) + "\n");
    }

    private static long[] gc() {
        long count = 0;
        long time = 0;
        for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) {
            count += Math.max(0, b.getCollectionCount());
            time += Math.max(0, b.getCollectionTime());
        }
        return new long[] {count, time};
    }

    // ------------------------------------------------------------------ environment

    private static boolean cpuResolutionOk() {
        try {
            if (!TMX.isCurrentThreadCpuTimeSupported()) {
                return false;
            }
            long min = Long.MAX_VALUE;
            long prev = TMX.getCurrentThreadCpuTime();
            long end = System.nanoTime() + 60_000_000L;
            while (System.nanoTime() < end) {
                long cur = TMX.getCurrentThreadCpuTime();
                if (cur > prev) {
                    min = Math.min(min, cur - prev);
                    prev = cur;
                }
            }
            RESOLUTION_NS = min;
            return min != Long.MAX_VALUE && min <= 10_000L;
        } catch (RuntimeException e) {
            return false;
        }
    }

    static long RESOLUTION_NS = -1;

    private static void writeEnvironment(Path dir) throws Exception {
        List<String> l = new ArrayList<>();
        l.add("experiment=E1-refined run=" + RUN + " (dataset root target/" + OUT + "; original dataset target/e1 untouched)");
        l.add("run=" + RUN);
        l.add("timestamp=" + Instant.now());
        l.add("os.caption=" + exec(Paths.get("."), "powershell", "-NoProfile", "-Command",
            "(Get-CimInstance Win32_OperatingSystem | ForEach-Object { $_.Caption + ' build ' + $_.BuildNumber })"));
        l.add("cpu.model=" + exec(Paths.get("."), "powershell", "-NoProfile", "-Command",
            "(Get-CimInstance Win32_Processor | ForEach-Object { $_.Name + ' cores=' + $_.NumberOfCores + ' logical=' + $_.NumberOfLogicalProcessors + ' maxMHz=' + $_.MaxClockSpeed })"));
        l.add("ram.totalBytes=" + ((com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean()).getTotalMemorySize());
        l.add("maven.version=" + exec(Paths.get("."), "cmd", "/c", "mvn", "-v").lines().filter(x -> x.startsWith("Apache Maven")).findFirst().orElse("UNAVAILABLE"));
        StringBuilder gcs = new StringBuilder();
        for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) {
            gcs.append(b.getName()).append(';');
        }
        l.add("gc.collectors=" + gcs);
        l.add("java.home=" + System.getProperty("java.home"));
        l.add("harness.variant=E1-refined (treatment arm consumes response length inside timed region; control unchanged)");
        l.add("arm.order=alternating by iteration parity: even i = control first, odd i = treatment first (raw CSV first_arm column)");
        l.add("logging.variant.order=" + ("fmt".equals(LOG_FIRST) ? "fmt,off" : "off,fmt") + " workload.order=" + ("8".equals(System.getProperty("eaioc.e1.wfirst", "1")) ? "8KB,1KB" : "1KB,8KB"));
        l.add("ps.power.sample=" + exec(Paths.get("."), "powershell", "-NoProfile", "-Command",
            "(Get-CimInstance Win32_Battery | ForEach-Object { 'BatteryStatus=' + $_.BatteryStatus + ' EstChargeRemaining=' + $_.EstimatedChargeRemaining })"));
        l.add("ps.cpu.loadPercentage.samples=" + exec(Paths.get("."), "powershell", "-NoProfile", "-Command",
            "1..3 | ForEach-Object { (Get-CimInstance Win32_Processor).LoadPercentage; Start-Sleep -Milliseconds 700 }").replace("\n", ",").replace("\r", ""));
        l.add("java.version=" + System.getProperty("java.version") + " vendor=" + System.getProperty("java.vendor"));
        l.add("java.vm=" + System.getProperty("java.vm.name") + " " + System.getProperty("java.vm.version"));
        l.add("os=" + System.getProperty("os.name") + " " + System.getProperty("os.version") + " " + System.getProperty("os.arch"));
        l.add("availableProcessors=" + Runtime.getRuntime().availableProcessors());
        l.add("maxHeapBytes=" + Runtime.getRuntime().maxMemory());
        l.add("jvmArgs=" + ManagementFactory.getRuntimeMXBean().getInputArguments());
        HotSpotDiagnosticMXBean hs = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
        for (String f : new String[] {"Tier3InvocationThreshold", "Tier4InvocationThreshold", "Tier4CompileThreshold",
                "UseSerialGC", "UseG1GC", "TieredCompilation"}) {
            l.add("vmoption." + f + "=" + hs.getVMOption(f).getValue());
        }
        l.add("sysprop.eaioc.e1=" + System.getProperty("eaioc.e1") + " run=" + System.getProperty("eaioc.e1.run") + " logfirst=" + System.getProperty("eaioc.e1.logfirst") + " wfirst=" + System.getProperty("eaioc.e1.wfirst"));
        l.add("registered.warmup=" + WARMUP + " measured=" + MEASURED + " allocIterations=" + ALLOC_ITERS
            + " logfirst=" + LOG_FIRST + " sizes=" + Arrays.toString(SIZES));
        l.add("harness.sha256=" + sha256(Files.readString(Paths.get("src", "test", "java", "com", "eaioc",
            "controlplane", "application", "LayerOverheadExperiment.java"))));
        l.add("git.head=" + exec(Paths.get(".."), "git", "rev-parse", "HEAD"));
        l.add("git.status.porcelain=" + exec(Paths.get(".."), "git", "status", "--porcelain").replace("\n", " | "));
        l.add("power.plan=" + exec(Paths.get("."), "powercfg", "/getactivescheme"));
        l.add("battery.status(2=AC)=" + exec(Paths.get("."), "powershell", "-NoProfile", "-Command",
            "(Get-CimInstance Win32_Battery | Select-Object -ExpandProperty BatteryStatus) -join ','"));
        com.sun.management.OperatingSystemMXBean os =
            (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        os.getCpuLoad();
        Thread.sleep(1000);
        l.add("system.cpuLoad.before=" + os.getCpuLoad());
        l.add("thread.allocatedBytes.supported=" + TMX.isThreadAllocatedMemorySupported() + " enabled=" + TMX.isThreadAllocatedMemoryEnabled());
        l.add("thread.cpuTime.resolution.minPositiveIncrementNs=" + RESOLUTION_NS + " usable(<=10000ns)=" + CPU_OK);
        long[] cal = new long[1_000_000];
        for (int i = 0; i < cal.length; i++) {
            long a = System.nanoTime();
            cal[i] = System.nanoTime() - a;
        }
        long[] s = sorted(cal);
        l.add("timer.nanoTime.pairDelta.min=" + s[0] + " p50=" + pct(s, 0.5) + " p99=" + pct(s, 0.99) + " mean=" + String.format("%.1f", mean(cal)) + " (1,000,000 back-to-back pairs)");
        long[] aoverhead = new long[1000];
        for (int i = 0; i < aoverhead.length; i++) {
            long a = TMX.getCurrentThreadAllocatedBytes();
            aoverhead[i] = TMX.getCurrentThreadAllocatedBytes() - a;
        }
        l.add("alloc.probe.pairOverheadBytes.p50=" + pct(sorted(aoverhead), 0.5));
        for (int size : SIZES) {
            l.add("payload.W" + size / 1024 + "KB.prompt.sha256=" + sha256(ExecutionTestSupport.SECURITY_INSTRUCTION + "\n" + userInput(size)));
        }
        Files.write(dir.resolve("env.txt"), l, StandardCharsets.UTF_8);
    }

    private static String exec(Path wd, String... cmd) {
        try {
            Process p = new ProcessBuilder(cmd).directory(wd.toFile()).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            p.waitFor(10, TimeUnit.SECONDS);
            return out;
        } catch (Exception e) {
            return "UNAVAILABLE(" + e.getClass().getSimpleName() + ")";
        }
    }

    private static String sha256(String s) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
