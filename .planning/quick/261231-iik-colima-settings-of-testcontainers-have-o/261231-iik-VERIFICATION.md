---
phase: quick-261231-iik
verified: 2026-12-31T13:42:24Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - .planning/quick/261231-iik-colima-settings-of-testcontainers-have-o/261231-iik-PLAN.md
  - .planning/quick/261231-iik-colima-settings-of-testcontainers-have-o/261231-iik-SUMMARY.md
  - .planning/todos/completed/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md
  - build-logic/build.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestcontainersProbeFunctionalTest.kt
  - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
  - docs/tooling.md
  - docs/upstream/0040-gradle-configuration-cache-keeps-environment.md
  - scripts/ci/functional-test-inputs.sh
  - scripts/doctor.sh
  - scripts/test-doctor.sh
  - tooling/doctor/build.gradle.kts
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
covered_digest: "v4:sha256:76ed10aa622f0833625fd8087b247b5e62600695384ee86c9d829a180cbc80ea"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261231-iik: Verification Report

**Goal:** the Testcontainers probe is the one owner of the settings that Testcontainers needs for colima, those settings
work from the terminal, a variable exported after a failed run reaches the probe and the container suites (UP-0040,
gradle/gradle#30790), and `scripts/doctor.sh` and `docs/tooling.md` name the probe or say what they found.
**Verified:** 2026-12-31T13:42:24Z, lane HEAD 8e378c5a, change `76511fb3...HEAD`
**Status:** passed; the warning of the first run is resolved
**Re-verification:** yes. Quick task 261231-rat changed three covered files (`scripts/doctor.sh`,
`scripts/test-doctor.sh`, `docs/tooling.md`), and the report read `stale`

## Scope of this re-verification

- **What 261231-rat changed on purpose.** It removed the check of colima's DNS servers from `scripts/doctor.sh`, its
  advice and its tests. The author approved this, as `261231-rat-PLAN.md`, ADR-0034 (update of 2026-12-31) and UP-0011
  record: the slow lookups were a temporary local DNS problem and no defect of colima.
- **What it does to a must-have.** Truth 6 also said that doctor "still checks the DNS configuration of colima". That
  half no longer applies. The other half, colima is recognised through `DOCKER_HOST`, was checked again.
- **What was run again.** `test-doctor.sh`, one mutation of `doctor.sh`, two runs of `doctor.sh` against the real
  engine, `verify.artifacts` and `verify.key-links`.
- **What stands from the first run (lane HEAD 6815ecb2).** Every Gradle result, the proof of the printed command and
  the input list test: `git diff --stat 6815ecb2..HEAD` prints nothing for `build-logic`, `tooling`, `gradle`,
  `platform`, `backend` and `scripts/ci`.

## Goal Achievement

### Observable Truths

| #   | Truth                                                                                              | Status   | Evidence |
| --- | -------------------------------------------------------------------------------------------------- | -------- | -------- |
| 1   | On colima without a setting the probe fails, and its printed export command makes the next run pass | VERIFIED | Ran script P of the plan with the socket link hidden and an empty `user.home`: `fail`, then the two fix lines, then `ok  testcontainers: unix://HOME/.colima/default/docker.sock, server 29.10.0, ryuk enabled`. Same result with the old advice `tc.host=unix:///var/run/docker.sock` in the properties file. The `colima start &&` prefix is stripped by the script; in colima v0.10.3 `cmd/start.go` a running instance only warns and returns success |
| 2   | `scripts/doctor.sh`, `./gradlew doctor` and the probe task all show that command on failure         | VERIFIED | `doctor` depends on `testcontainersProbe` and its run shows the probe line; `check_gradle` runs `gradlew doctor --continue` without capturing the output |
| 3   | A variable exported after a failed run reaches the probe and the container suites                   | VERIFIED | Both functional tests pass, and both fail with the base build scripts. In the real build with a reused entry: `TESTCONTAINERS_RYUK_DISABLED=true` reached the probe, and a marker variable reached `:command-service:componentTest` and `integrationTest` (read by a scratch init script that stops before the tests). The minimal reproduction of UP-0040 prints `first first` with the line and `first second` without it |
| 4   | The two container suites still get the pinned Ryuk image and the switched-off update checker        | VERIFIED | The test passes, and fails when the two `environment` lines are removed; the real `:command-service` suites show both |
| 5   | `testcontainers-config` says what is set and no longer claims Testcontainers cannot find the engine | VERIFIED | Code, `test-doctor.sh`, and a real run: `ok  testcontainers-config: DOCKER_HOST set (unix), tc.host set, Ryuk enabled` |
| 6   | With `DOCKER_HOST` on a colima socket the script says it reached colima through `DOCKER_HOST` | VERIFIED | Real engine: `ok  docker: colima reachable through DOCKER_HOST`; a dead socket of a profile `work` gives `the engine of DOCKER_HOST does not answer` with `fix: colima start`. The tests cover both sockets of `default` and one of `work`. The DNS half of this truth was removed by 261231-rat (see above) and is not counted against it |
| 7   | The KDoc of the probe describes its output without naming `scripts/doctor.sh`                       | VERIFIED | `TestcontainersProbe.kt` names the script nowhere |
| 8   | A pull request that changes only the build script of the probe runs the functional tests on CI      | VERIFIED | Listed in `INPUTS`; without the line the two drift guard cases fail (184 passed, 2 failed). The new test class falls into lane 4, which runs every class the lists do not name |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Do the tests fail without the fix

| Part of the change | Without the fix | Result |
| ------------------ | --------------- | ------ |
| `doFirst` in both build scripts | base scripts in a scratch copy | 18 tests, the 2 expected ones fail; the removal command of UP-0040 selects exactly these 2 |
| Variables of the container suites | the two lines removed | the pinned-image test fails |
| `scripts/doctor.sh`, recognition of colima | the `context=colima` line removed, at 8e378c5a | 429 passed, 4 failed |
| Input list of CI | line removed | 184 passed, 2 failed |
| Fix line of the probe | not guarded | no committed test reads it (finding I1) |

### Required Artifacts and Key Links

`verify.artifacts` 5/5 passed, `verify.key-links` 5/5 verified. Level 4 (data flow) is not applicable. No `TBD`,
`FIXME`, `XXX`, `TODO`, `HACK` or `PLACEHOLDER` in the changed files outside `.planning`.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Module check and doctor | `mise x -- ./gradlew :doctor:check doctor --no-watch-fs` | BUILD SUCCESSFUL, probe `ok` | PASS |
| Functional tests | `:build-logic:functionalTest` with the two `--tests` filters | 17 + 1 tests, 0 failures | PASS |
| Shell tests | `bash scripts/test-doctor.sh`, at 8e378c5a | 433 passed, 0 failed | PASS |
| Input list | `bash scripts/ci/test-functional-test-inputs.sh` | 186 passed, 0 failed | PASS |

The whole lint, build and Qodana were not run by this verification. Probe scripts (`scripts/*/tests/probe-*.sh`): none declared.

The facts of UP-0040 were checked read-only on GitHub: #30790 is open with `has:workaround`, the `doFirst` comment and
the member's backlog answer exist, #30856 and #30869 are closed without a merge, and lines 133-138 at `v9.9.4` are
`getEnvironment()`.

### Requirements Coverage

| Requirement | Status    | Evidence |
| ----------- | --------- | -------- |
| TOOL-03     | SATISFIED | Truths 1, 2, 5, 6 |
| TOOL-04     | SATISFIED | Truths 1, 4. Note: the requirement says the `DOCKER_HOST`/Ryuk configuration is "documented"; its text now lives in the probe output and KDoc, and the page points to it |
| UPS-01      | SATISFIED | UP-0040 with marker in both places |
| UPS-02      | SATISFIED | UP-0040, section Prior reports |

## Findings

### Warning

None open.

- **W1, resolved by 261231-rat.** `.planning/spikes/CONVENTIONS.md:25` held
  `tc.host=unix:///var/run/docker.sock` as the colima setup of new spikes. The line now says that colima needs
  environment variables and that `./gradlew doctor` prints the command. No file outside the planning history and the
  shell test fixture names `tc.host` as advice.

### Info

- **I1. No regression test for the printed command.** A change of the fix line in `TestcontainersProbe.kt` fails nothing.
  The proof needs macOS with colima (script P, not committed), which CI does not have.
- **I2, resolved.** `.planning/STATE.md` no longer lists the closed todo.
- **I3. ADR-0029 question 2, partly older than this task.** The Ryuk variable, its catalog image and now the `doFirst`
  workaround are written in both `tooling/doctor/build.gradle.kts` and `courses.test-suites.gradle.kts`.
- **I4. Question 2, older.** "Is Ryuk disabled" is decided both in `TestcontainersProbe.isRyukDisabled` and in
  `check_testcontainers_config` of `scripts/doctor.sh`.
- **I5. Question 2, older.** What is not a functional test input is written both in ADR-0033 and in the header of
  `scripts/ci/functional-test-inputs.sh`; this task had to edit both.
- **I6. Inaccurate comment, older.** `courses.test-suites.gradle.kts:41` says the update checker is switched off "in
  every test JVM"; only `componentTest` and `integrationTest` get the variable.
- **I7. The script does not report the second variable.** `testcontainers-config` reports `DOCKER_HOST`, `tc.host`,
  `docker.host` and Ryuk, not `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE`. With only `DOCKER_HOST` set it says `ok` and the
  probe fails at Ryuk. The plan's table expects this.
- **I8. KDoc of `TestSuitesFunctionalTest`.** It now names the environment of the run, not the pinned image and update
  checker that the other new test proves.
- **I9. "colima needs variables".** `docs/tooling.md`, the spike conventions and the KDoc of `describeFailure` say so without the exception: with
  a link at `/var/run/docker.sock` none are needed. The next sentence ("when Testcontainers does not reach the
  engine") covers the reader.

### Advisory (New Scope, Unevidenced)

None.

## Review questions of ADR-0029

Asked of each whole changed artifact. Every answer not listed here is "yes".

| Artifact | No |
| -------- | -- |
| `TestcontainersProbe.kt` | Q2: I4 |
| `scripts/doctor.sh` | Q2: I4 |
| `tooling/doctor/build.gradle.kts`, `courses.test-suites.gradle.kts` | Q2: I3 (the convention also has I6, an accuracy point) |
| `docs/adr/0033`, `scripts/ci/functional-test-inputs.sh` | Q2: I5 |
| `build-logic/build.gradle.kts`, the two functional tests, `scripts/test-doctor.sh`, `docs/tooling.md`, UP-0040, the todo | none |

Question 5, places compared for what was added:

- **Test of the `:doctor` build script:** `:doctor` has no TestKit suite; `GradleFixture` and every test that copies a
  repository file live in `build-logic/src/functionalTest`, run by `functionalTest` and the lanes.
- **The two suite tests:** `TestSuitesFunctionalTest` proves what the suite JVMs get (native access);
  `images/ContainerImageInputsFunctionalTest` proves only that images are task inputs.
- **Recognition of colima by socket:** in `check_docker`, which names the engine. `check_colima` and `DOCKER_CONTEXT`
  are gone since 261231-rat.
- **UP-0040:** `docs/upstream/`, where ADR-0013 keeps upstream defects.

New classes, state and helpers:

- `TestcontainersProbeFunctionalTest` (class): `TestSuitesFunctionalTest` tests the convention on a `:lib` fixture and
  `ContainerImageInputsFunctionalTest` the suite inputs; neither reads the `:doctor` script with its `JavaExec` task.
- `TestcontainersProbeFunctionalTest.projectDir` (field, `@TempDir`): the usual fixture directory of each test class;
  JUnit gives each class its own.
- `PROBE`, `RYUK_IMAGE`, `NO_UPDATES` (constants, no state): the convention holds the variable names as literals; the
  tests repeat them as the expected contract.
- `via` (local of `check_docker`): no neighbour names the route to the engine; `check_testcontainers_config` reports only
  the scheme of `DOCKER_HOST`.
- `ryukImage` (local in two build scripts): carries the catalog provider into `doFirst`; see I3.
- New helpers: none.

## Human Verification

None required. Whether the new texts are clear is the author's to confirm at review (ADR-0044).

---

_Verified: 2026-12-31T13:42:24Z_
_Verifier: Claude (gsd-verifier)_
