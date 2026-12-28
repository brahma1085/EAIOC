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
