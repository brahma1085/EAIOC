# REM-P0.1.D-01 — Test Environment Safety Assessment

**Read-only assessment. It authorizes nothing and changes no plan, runbook, source, test or configuration.** The unit `REM-P0.1.D-01 — Execution Evidence Line and Usage-Provenance Labelling` stays REGISTERED — NOT EXECUTED — NOT EXECUTION-AUTHORIZED (`Execute`: NOT RECEIVED). Date 2026-12-29.

**Result: `NO SAFE HARNESS CONFIRMED`.** Section 5 names the smallest operator action. Nothing here was run: no Maven, test, build, network probe, DNS lookup, firewall change, service start or credential read.

## 1. Provenance

| Item | Value | Label |
|---|---|---|
| Repo / branch | `D:/GenAI/Practice/Tok_Agent`, `main` | VERIFIED |
| `HEAD` = `origin/main` | `4f0eb26bbaf1f369202ab2bbcf9be8ba9e4200a2`, tree clean | VERIFIED |
| Plan | `docs/execution-plan.md` v1.1.63 (§18.14.13: test-safety constraint adopted, baseline `mvn -o clean test` to run inside the Execute workflow) | VERIFIED |
| Evidence level in this note | source and configuration **inspection only**; no behavioral evidence of any isolation | — |

## 2. Test inventory (source inspection; nothing executed)

**The only non-loopback destination in the test tree** is `JdkHttpTransportEvidenceTest.aConnectTimeoutToAnUnroutableAddress_isNotEstablished_whenTheEnvironmentProducesOne` (`providers/adapters/anthropic/JdkHttpTransportEvidenceTest.java`, lines ~130-142): `new JdkHttpTransport(300)` posts to `http://10.255.255.1:81/v1/messages` (5000 ms request timeout; `@Timeout` 30 s). It catches the throwable and then calls `Assumptions.assumeTrue(t instanceof ConnectionNotEstablishedException || t instanceof TransportTimeoutException, ...)`; only then does it assert `ConnectionNotEstablishedException`. Its own comment says the outcome depends on the network.

- **Expects success?** No. It expects a connect-phase failure.
- **What passes:** a connect timeout (a black-holed address) classified as "connection not established".
- **What skips:** any other exception (for example an immediate "unreachable" or "access denied") makes `assumeTrue` false, so the test is **SKIPPED by its own assumption**, not failed and not passed.
- **Hang risk:** bounded (300 ms connect timeout, 30 s `@Timeout`).
- **Conflict (inference, not run):** the test can only *pass* when the packet is silently dropped and the connect times out. An effective egress block that returns an immediate error (the usual result of a reject or "network unreachable") would turn it into a skip. Whether a given block drops silently or rejects was **not verified** and cannot be without a probe.

**Loopback listeners in the `mvn -o clean test` suite** (all bind loopback only; port 0 = OS-chosen):

| Test class | Listener | Bind |
|---|---|---|
| `JdkHttpTransportEvidenceTest` | 3 × `ServerSocket(0, 1, InetAddress.getLoopbackAddress())` (lines 52, 86, 109) | loopback |
| `AnthropicFailureClassificationTest` | 2 × `ServerSocket(0, 1, getLoopbackAddress())` (169, 181) | loopback |
| `AnthropicMessagesExecutionPortTest` | 6 × `HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0)` (264, 368, 425, 450, 491, 501) | `127.0.0.1` |
| `AnthropicObservationTest` | `HttpServer` (164) | `127.0.0.1` |
| `RealProviderAdapterIntegrationTest` | `HttpServer` (59) | `127.0.0.1` |

`ApplicationScopeTest` only scans source for the strings `ServerSocket` and `HttpServer`; it opens none. **Not in the baseline suite:** `PackagedCliIT` (HttpServer on `127.0.0.1`, plus one wildcard `new ServerSocket(0)` at line 407 that is closed immediately to obtain a closed port) — it matches `*IT.java` and runs only in the `integration-test` phase.

## 3. What `mvn -o clean test` includes (configuration inspection)

- `control_plane/pom.xml` (parent `spring-boot-starter-parent` 4.1.0): the only Surefire configuration is an `integration-test`-phase execution `packaged-jar-tests` that includes `**/*IT.java` and sets `failIfNoTests`. `mvn clean test` stops before that phase, so **no `*IT` test and no packaging runs**. The parent POM (read from the local repository, 4.1.0) contains no Surefire include or exclude override, so the default test execution uses Surefire's default name patterns (`*Test`, `*Tests`, `Test*`, `*TestCase`); the Surefire version was not resolved from the effective POM, so this is an inference.
- `JdkHttpTransportEvidenceTest` and every listener class above match `*Test` and are included. No profile, tag, `skip` property, `@Disabled` or `excludedGroups` was found.
- `@EnabledIfSystemProperty` classes (`RealProviderDemo`, `LayerOverheadExperiment`) are not `*Test` names and are not run by default; `AbstractExecutionPortContract` is abstract and runs only through its fixtures. Its `assumeTrue` calls are the source of the recorded baseline skips (plan record: 884 run, 0 failures, 0 errors, **3 skipped**; their identity was reported as `ScriptedPortContractTest` by the S4-47 review and is **not re-verified here**).
- **Offline:** `-o` needs the local repository. `~/.m2/repository` exists (87 top-level directories); its completeness was not checked and `~/.m2/settings.xml` was **not read** (it may hold credentials).

## 4. Isolation options actually present on this machine

Observed read-only: not an administrator in this shell; Windows Defender Firewall service running and all three profiles enabled with default outbound action `NotConfigured` (no profile-level outbound block); at least 10 enabled inbound **allow** rules (the listing was capped at 10) named "Java(TM) Platform SE binary", none outbound or block; `JAVA_HOME=C:\Program Files\Java\jdk-25`; Maven 3.9.9; no proxy, `MAVEN_OPTS` or `JAVA_TOOL_OPTIONS` set; no `EAIOC_*` or `ANTHROPIC*` environment variable names set.

| Option | Observed availability | Blocks egress? | Keeps loopback? | Offline Maven? | Admin / other needs | Status |
|---|---|---|---|---|---|---|
| **A. Container with no network** (`docker --network none`) | Docker Desktop CLI present (`docker.exe` 29.7.2); **no Docker process or service was observed running**; daemon state and local images **not probed** | Yes in principle (isolated namespace, loopback only) | Yes in principle (inside the namespace) | **Unknown**: needs a local image containing JDK 25 and Maven 3.9.9 and a mount of the working tree and `.m2`; none confirmed; pulling an image needs network (a separate decision) | Docker Desktop must be started by the operator; image preparation | **Not confirmed**; also a Linux run changes the environment (the recorded baselines are Windows), so results need comparison by test identity |
| **B. WSL2 / VM** | `wsl.exe` present, `WSLService` running; the only registered distro is `docker-desktop` (an internal Docker distro); no Windows Sandbox, Hyper-V tooling, Multipass, VirtualBox or QEMU found | — | — | — | — | **Not viable** as found |
| **C. Windows Firewall outbound block scoped to the JDK `java.exe`** | Firewall service running; profiles enabled; no existing outbound block for Java | Possible; scope and effect not established | Not established (Windows Firewall treatment of loopback and the exact rule scope must be checked and then demonstrated) | Yes (no network needed) | **Administrator elevation** (this shell is not elevated) and an operator-created rule; it also affects any other `java.exe` use while active | **Not confirmed**; reversible by removing or disabling the rule |
| D. JVM/proxy settings or code/test changes | — | Not an egress block | — | — | Would modify configuration or tests | **Excluded** (out of scope) |

Neither A nor C is *configured*, *enforced* or *behaviorally demonstrated* today. No option has been verified to preserve loopback.

## 5. Recommendation and the smallest operator action

**`NO SAFE HARNESS CONFIRMED`.** I recommend **no** option as confirmed. If the Product Owner wants one explored, **Option A** is the most self-contained (no change to host firewall policy, easy cleanup), subject to the unknowns above; **Option C** is the fallback if A's image cannot be prepared.

Smallest operator action before any later `Execute`:
1. For A: start Docker Desktop and report, from local state only (no pull), whether the daemon runs and whether a local image with JDK 25 and Maven 3.9.9 exists. If none exists, preparing one needs network access and therefore a separate, explicit decision.
2. Or for C: from an **elevated** session, create a program-scoped outbound block for the JDK `java.exe` that leaves loopback (`127.0.0.0/8`, `::1`) permitted, then record the rule (enabled, direction, action, program, remote-address scope) with read-only firewall queries. That establishes only **configured/enforced**; **behavioral demonstration** needs a separately authorized verification, which this assessment does not perform.
3. In either case decide the `10.255.255.1:81` question below before the run.

## 6. Decision still needed from the Product Owner (narrow)

Under any effective block that does not silently drop packets, the `10.255.255.1:81` test is **expected to skip itself** (a fourth skip beyond the three recorded). The adopted constraint says no test is silently skipped and a full pass is never claimed with safety-induced skips. Choose one:
- **(i)** Accept that this single, self-declared environment-dependent test is reported **by name as skipped** under isolation, the baseline is reported as "pass with the named skips", and no "full pass" is claimed; or
- **(ii)** Authorize a separate, narrowly scoped test-design correction that gives this test a deterministic local seam. That is a test change outside this unit's scope and not part of `REM-P0.1.D-01`.

Do not allow the external connection, weaken the assertion, or change production timeouts to resolve this.

## 7. Configured / enforced / demonstrated — status today

| Level | Status |
|---|---|
| Configured | **None.** No isolation exists. |
| Enforced | **None.** |
| Behaviorally demonstrated | **None.** No probe or test was run. |

## 8. What did not happen

No test, Maven, build or runtime; no network connection, DNS lookup, ping or socket probe; no firewall, service, adapter or route change; no Docker or WSL command beyond locating executables and reading the WSL distro list from the registry; no credential or secret read; no provider activity; no plan, runbook, source or configuration edit.

## 9. Terminal status

`REM-P0.1.D-01: REGISTERED — NOT EXECUTED — NOT EXECUTION-AUTHORIZED`
`TEST SAFETY: CONSTRAINT ACCEPTED; SAFE HARNESS NOT CONFIRMED`
`BASELINE TESTS: NOT RUN`
`FIREWALL / NETWORK SETTINGS: NOT CHANGED`
`PROVIDER / CREDENTIAL / SPEND: NOT USED OR AUTHORIZED`
`D-38 / D-40 / C-05: UNCHANGED`
`WHOLE-PRODUCT AUDIT: NOT REPEATED`


---

## Addendum (2026-12-29) — Option (i) decision and environment-control findings

**Decisions and state.** The Product Owner accepted **Option (i)** for the one named test only; it is recorded in `docs/execution-plan.md` §18.14.13 (v1.1.64) with the exact result handling. No other test has a skip allowance. Nothing here is an `Execute`. Unit status unchanged: REGISTERED — NOT EXECUTED — NOT EXECUTION-AUTHORIZED. Section 6 above is resolved by this decision; the rest of this note's findings stand.

**A. Docker local state (read-only; observed 2026-12-29).** `docker version` reports client 29.7.2 and **no server**: the daemon pipe (`dockerDesktopLinuxEngine`) does not exist, and no Docker Desktop process is running. I did not start Docker Desktop. Because the daemon is unavailable, **local images were not listed and no image was inspected or run**; whether a local image with JDK 25 and Maven 3.9.9 exists is **unknown**. The `--network none` evidence (only `lo` present) was therefore **not obtained**. No pull, build or mount was attempted. **Docker harness: NOT AVAILABLE as found.**

**B. Windows Firewall fallback (read-only inspection only; no rule created).**
- Exact Java executable Maven uses: `C:\Program Files\Java\jdk-25\bin\java.exe` (exists; product version 25.0.1.0; `JAVA_HOME` points to `C:\Program Files\Java\jdk-25`). Surefire forks the JVM of the running Maven, which on this machine is that executable (inference; confirm with the Surefire report's `java.home` at run time).
- No outbound rule exists for that program, and no rule named `EAIOC*` exists. Profiles are enabled with default outbound `NotConfigured`. The current shell is **not elevated**.
- **Justified?** A reversible rule is **expressible** (a block rule with explicit remote-address ranges that omit `127.0.0.0/8` and `::1`), but three points are **not verified on this host** and so the rule is **not yet justified as safe**: (1) that the range syntax is accepted for both IPv4 and IPv6 in one rule; (2) that Windows Firewall leaves loopback traffic untouched in the way assumed (the documented precedence that an explicit block overrides an allow rule is cited from general Windows documentation, not verified here); (3) the effective result for the named test (an immediate error rather than a timeout would make it self-skip). Result for this task: **`NO SAFE HOST-FIREWALL CONFIGURATION CONFIRMED`.**

**Proposal only — not executed, requires an elevated PowerShell session and a separate explicit operator approval.**
```
# create (unique name; scope = exactly this java.exe; blocks every non-loopback IPv4 and IPv6 destination; does not touch defaults, profiles, adapters or routes)
New-NetFirewallRule -DisplayName 'EAIOC-D01-NoEgress-Java25' -Direction Outbound -Action Block `
  -Program 'C:\Program Files\Java\jdk-25\bin\java.exe' -Profile Any -Enabled True `
  -RemoteAddress @('0.0.0.0-126.255.255.255','128.0.0.0-255.255.255.255','::-::','::2-ffff:ffff:ffff:ffff:ffff:ffff:ffff:ffff')
# inspect (read-only): rule, program scope, address scope
Get-NetFirewallRule -DisplayName 'EAIOC-D01-NoEgress-Java25' | Format-List DisplayName,Direction,Action,Enabled,Profile
Get-NetFirewallRule -DisplayName 'EAIOC-D01-NoEgress-Java25' | Get-NetFirewallApplicationFilter | Format-List Program
Get-NetFirewallRule -DisplayName 'EAIOC-D01-NoEgress-Java25' | Get-NetFirewallAddressFilter | Format-List RemoteAddress
# rollback (either)
Disable-NetFirewallRule -DisplayName 'EAIOC-D01-NoEgress-Java25'
Remove-NetFirewallRule  -DisplayName 'EAIOC-D01-NoEgress-Java25'
```
If `New-NetFirewallRule` rejects any range, or the inspection does not show exactly this scope, the operator removes the rule and reports; the loopback exemption is not approximated. The rule also blocks the machine's own non-loopback addresses and every other use of that `java.exe` while it is enabled.

**C. Recommended single harness and limits.** None confirmed. Candidates, in order: (1) Docker `--network none` (preferred, if the operator starts Docker Desktop and a local JDK 25 + Maven 3.9.9 image already exists; preparing one needs a separate network decision); a Linux container differs from the Windows baselines, so results are compared by exact test identity and the run is not claimed OS-equivalent; (2) the firewall rule above (host-wide for that `java.exe`; elevation required).

**D. Configured / enforced / demonstrated.** Configured: none. Enforced: none (no rule exists; no daemon). Behaviorally demonstrated: none. After an operator creates the rule: *configured* once the creation command succeeds; *enforced* only when the read-only inspection above shows the rule enabled with exactly the stated program and address scope; *behaviorally demonstrated* only by a separately authorized check, because the named test's pass (`ConnectionNotEstablishedException`) is ambiguous (it also occurs with no block when a packet is silently dropped), while its self-skip proves only that the connection failed with another error, and a no-exception skip proves the block failed.

**E. Later baseline profile (not run; for the separate Execute).** Docker route: `docker run --rm --pull=never --network none` with the repository mounted only at Execute time as the working tree (`/workspace/control_plane`), only the Maven repository cache mounted (assess whether it must be writable for offline metadata), no `settings.xml`, no home directory, no Docker socket or host networking, no provider or secret environment variables, then exactly `mvn -o clean test`. Firewall route: operator creates and inspects the rule, then exactly `mvn -o clean test` from `control_plane` on the host. In both: no `-DskipTests`, `-DskipITs`, excludes, tags, profiles or renamed tests; capture the Maven summary and every Surefire XML; list every skip by class, method and reason; show that each loopback-listener class executed and passed; stop if dependencies are missing offline (no download), if isolation is not active, or if a non-loopback interface is reachable; if Maven fails, start no implementation.

**F. Status.** `NO SAFE HARNESS CONFIRMED — ONE SPECIFIC ENVIRONMENT DECISION REQUIRED`: choose route (1) (operator starts Docker Desktop and reports local images; image preparation, if needed, needs its own network decision) or route (2) (operator approves the firewall proposal for application from an elevated session). No test, Maven, build, external network, firewall change, provider call, credential or spend activity occurred in this task.
