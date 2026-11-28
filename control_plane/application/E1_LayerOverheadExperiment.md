# E1 — Layer Overhead Experiment: specification and runbook (`REM-P0.6.C-02`)

Governing text: the committed registration in `docs/execution-plan.md` v1.1.26 (row `REM-P0.6.C-02`). This note is the operational runbook; if it differs from the plan, **the plan wins**. Executed only on the operator's explicit `Execute REM-P0.6.C-02`; it does not authorize anything else.

## What it measures (and what it does not)
The **absolute** in-process latency, allocation and (where measurable) CPU time that `CentralExecutionLayer.execute` adds over an equivalent direct `ExecutionPort.invoke`, under a local, deterministic, non-network, single-thread workload with a test-double port. It does **not** establish provider cost or token savings, quality, production or real-provider latency, concurrency behavior, durable-store overhead, component attribution or statistical significance. It sets no performance target and never expresses overhead as a percentage of a provider call.

## Files
- Harness (test tree, new, same package as the package-private `ExecutionTestSupport`): `control_plane/src/test/java/com/eaioc/controlplane/application/LayerOverheadExperiment.java`. The class name has no `*Test` suffix, so the default surefire build does not discover it; it is additionally gated by `-Deaioc.e1=true`.
- Raw samples and per-run summaries (gitignored): `control_plane/target/e1/run<k>/` — `raw_latency_<W>_<variant>.csv`, `raw_alloc_<W>_<variant>.csv`, `summary.csv`, `env.txt`, `integrity.txt`. **`mvn clean` deletes them; copy them out first.**
- Results record: `control_plane/application/E1_LayerOverheadResults.md`.

## Control and treatment
- **C (control):** build the `ExecutionRequest` the layer builds (same tenant, provider/model ids, prompt text — prebuilt once outside timing —, `maxOutputTokens` 200, timeout, unique id of the same shape) and call the same port; fold the response length into a sink.
- **T (treatment):** `CentralExecutionLayer.execute(command)` constructed without Spring from the real collaborators, same port, unique request ids, labelled test pricing (explicit USD), labelled test character-counter tokenizer, `AssemblyOverhead(0)`.
- Two logging variants, each its own block: **off** (logback root level OFF) and **fmt** (root INFO, a discarding appender that formats each message).
- Workloads: **W1KB** and **W8KB** user input (deterministic ASCII); fixed system instruction; fixed 200-char response; fully reported usage (cached, reasoning, cache read/write 0).

## Procedure per JVM run (one `mvn` invocation = one fresh JVM)
Environment capture and timer calibration; then for each workload and each logging variant (a block): fresh layer and stores, `System.gc()` outside any window, warm-up 10,000 invocations per arm (discarded, alternating), one untimed capture call per arm (compares model, provider, `maxOutputTokens`, timeout, tenant, id shape, hints, prompt SHA-256; verifies the control emits no log line), Pass 1 = 10,000 measured iterations per arm with order alternating by iteration parity (`System.nanoTime` only; GC count/time and JIT compile-time deltas; heap after), Pass 2 = 2,000 iterations with `getCurrentThreadAllocatedBytes` (and thread CPU time only if the resolution check passes, else `NOT MEASURED`), integrity assertions (abort on failure), raw CSVs and summary rows.

## Commands (five separate invocations; logging-variant order and workload order alternate across JVMs)
Run from `control_plane/`, **only after** an explicit `Execute REM-P0.6.C-02`:
```
mvn -o test -Dtest='LayerOverheadExperiment#runExperiment' -Deaioc.e1=true -Deaioc.e1.run=<1..5> \
    -Deaioc.e1.logfirst=<off|fmt> -Deaioc.e1.wfirst=<1|8> \
    -DargLine="-Xms512m -Xmx512m -XX:+UseSerialGC -XX:+AlwaysPreTouch"
```
Executed plan: `(run, logfirst, wfirst)` = (1,off,1) (2,fmt,8) (3,fmt,1) (4,off,8) (5,off,1). Skip check: the same command without `-Deaioc.e1=true` reports the tests as skipped. Failure-path check: `-Dtest='LayerOverheadExperiment#failurePathAbortsOnABrokenPort' -Deaioc.e1=true -Deaioc.e1.selftest=true` (a port that stops echoing request ids must abort the run through the integrity assertions).
Preconditions to record at the start: a green full-workspace `mvn clean test` baseline with its result line; AC power, a high-performance power plan and no other heavy process (observed load is recorded in `env.txt` and in the results).

## Aggregation and reporting
Across the five runs, for every statistic report the per-run values, the median, the minimum, the maximum and the relative range `(max − min) / median` (arithmetic over the five `summary.csv` files; no pooled test and no confidence interval). Incremental latency is reported as (a) the distribution of the paired difference `d_i = T_i − C_i` (p50/p95/p99) and (b) `p99(T) − p99(C)`, never merged; absolute units only. Outliers are never removed; report calls above 10× p50 and the GC events in the same window. Drift = second-half vs first-half p50 of each window. A second execution, if made, is compared by counting how many of its per-run medians fall inside the first execution's min–max range and by how much any fall outside; a disagreement is reported, not explained away.

## Hard acceptance criteria (from the plan)
(1) all runs complete with no exception in a measured window; (2) every treatment call `COMPLETED`; (3) exactly one ledger entry per treatment request id, all `verified = false`; (4) equal port-call counts between arms; (5) equal prompt hashes between arms; (6) raw samples and the environment header present; (7) default build unchanged; (8) production code, `pom.xml` and existing tests byte-unchanged. Repeatability figures are observations, not pass/fail thresholds.

## Limitations (verbatim in the results)
Instant test-double port; in-memory stores that grow only in T; a test tokenizer cheaper than a network count; real JTokkit counting in the Sanitizer and OutputController mixed with the test counter in the gate; `Clock.fixed` (cheaper than a real clock); single thread; one power-managed laptop whose observed load and power plan are recorded; JIT and GC effects remain; ~100 ns timer granularity; thread CPU time likely unavailable on Windows; no component attribution.


---

## Refinement (E1-refined) — added after the original execution

Authorized by the operator's bounded "E1 Measurement Refinement & Repeat" instruction (2026-11-27/28). Test-tree-only; no production, `pom.xml` or existing-test change; the original dataset is immutable and unchanged.

**Harness change (only):** in the original harness the control arm read `res.content().length()` inside its timed region while the treatment arm did not read its response at all. The refined harness adds `consume(outcome)` (reads `outcome.output().content().length()`, 0 if no output) **inside the treatment's timed region** in Pass 1 (both arm orders) and Pass 2, so both arms do equivalent response-consumption work. Workload, warm-up (10,000), measured (10,000/arm), Pass 2 (2,000), five JVMs, `(run, logfirst, wfirst)` plan, flags, alternation and all integrity assertions are unchanged. New: output root `target/e1-refined/` (property `eaioc.e1.out`, default `e1-refined`; original `target/e1/` is never written by this version), request-id prefix `e1r-`, richer `env.txt` (OS caption/build, CPU model/cores/threads, RAM, Maven version, collectors, power plan and AC state, external PowerShell load samples, harness variant, arm/variant/workload order) and per-block rows in `summary.csv` (UTC timestamp, in-JVM system CPU load, process CPU load and process CPU time over the Pass-1 window).
**Original harness preserved** as `control_plane/target/e1-refined/analysis/LayerOverheadExperiment.original.java.txt` (SHA-256 `bf47b194…3bc8`, the value in every original `env.txt`); refined harness SHA-256 `08a94cec91a9aed3092a3b28c003864eb4bfe6f30d0cc4497f1d44d29054c723`.

**Refined commands** (from `control_plane/`; same as above, new output root): `mvn -o test -Dtest='LayerOverheadExperiment#runExperiment' -Deaioc.e1=true -Deaioc.e1.run=<k> -Deaioc.e1.logfirst=<..> -Deaioc.e1.wfirst=<..> -DargLine="-Xms512m -Xmx512m -XX:+UseSerialGC -XX:+AlwaysPreTouch"` for `(1,off,1) (2,fmt,8) (3,fmt,1) (4,off,8) (5,off,1)`, driven by `target/e1-refined/runbatch.ps1`. Refined raw data: `control_plane/target/e1-refined/run1..5/`; analysis scripts and aggregates: `.../analysis/`.
