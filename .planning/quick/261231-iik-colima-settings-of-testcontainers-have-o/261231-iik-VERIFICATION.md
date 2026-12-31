---
phase: quick-261231-iik
verified: 2026-12-31T12:51:26Z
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
covered_digest: "v4:sha256:41ba6d7f946f43e5b06d105c1a1bde74c8d3c28d44a0e1e1cab11b8c2d7d9e80"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261231-iik: Verification Report

**Goal:** the Testcontainers probe is the one owner of the settings that Testcontainers needs for colima, those settings
work from the terminal, a variable exported after a failed run reaches the probe and the container suites (UP-0040,
gradle/gradle#30790), and `scripts/doctor.sh` and `docs/tooling.md` name the probe or say what they found.
**Verified:** 2026-12-31T12:51:26Z, lane HEAD 6815ecb2, change `76511fb3...HEAD`
**Status:** passed, with one warning (a stale copy of the old setting in the spike conventions)
**Re-verification:** no, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth                                                                                              | Status   | Evidence |
| --- | -------------------------------------------------------------------------------------------------- | -------- | -------- |
| 1   | On colima without a setting the probe fails, and its printed export command makes the next run pass | VERIFIED | Ran script P of the plan with the socket link hidden and an empty `user.home`: `fail`, then the two fix lines, then `ok  testcontainers: unix://HOME/.colima/default/docker.sock, server 29.10.0, ryuk enabled`. Same result with the old advice `tc.host=unix:///var/run/docker.sock` in the properties file. The `colima start &&` prefix is stripped by the script; in colima v0.10.3 `cmd/start.go` a running instance only warns and returns success |
| 2   | `scripts/doctor.sh`, `./gradlew doctor` and the probe task all show that command on failure         | VERIFIED | `doctor` depends on `testcontainersProbe` and its run shows the probe line; `check_gradle` runs `gradlew doctor --continue` without capturing the output |
| 3   | A variable exported after a failed run reaches the probe and the container suites                   | VERIFIED | Both functional tests pass, and both fail with the base build scripts. In the real build with a reused entry: `TESTCONTAINERS_RYUK_DISABLED=true` reached the probe, and a marker variable reached `:command-service:componentTest` and `integrationTest` (read by a scratch init script that stops before the tests). The minimal reproduction of UP-0040 prints `first first` with the line and `first second` without it |
| 4   | The two container suites still get the pinned Ryuk image and the switched-off update checker        | VERIFIED | The test passes, and fails when the two `environment` lines are removed; the real `:command-service` suites show both |
| 5   | `testcontainers-config` says what is set and no longer claims Testcontainers cannot find the engine | VERIFIED | Code, `test-doctor.sh`, and a real run: `ok  testcontainers-config: DOCKER_HOST unset, tc.host set, Ryuk enabled` |
| 6   | With `DOCKER_HOST` on a colima socket the script says so and still checks the DNS of colima         | VERIFIED | Real engine: `colima reachable through DOCKER_HOST` and `network.dns lists 2 servers`; a dead socket gives `the engine of DOCKER_HOST does not answer` with `fix: colima start` |
| 7   | The KDoc of the probe describes its output without naming `scripts/doctor.sh`                       | VERIFIED | `TestcontainersProbe.kt` names the script nowhere |
| 8   | A pull request that changes only the build script of the probe runs the functional tests on CI      | VERIFIED | Listed in `INPUTS`; without the line the two drift guard cases fail (184 passed, 2 failed). The new test class falls into lane 4, which runs every class the lists do not name |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Do the tests fail without the fix

| Part of the change | Without the fix | Result |
| ------------------ | --------------- | ------ |
| `doFirst` in both build scripts | base scripts in a scratch copy | 18 tests, the 2 expected ones fail; the removal command of UP-0040 selects exactly these 2 |
| Variables of the container suites | the two lines removed | the pinned-image test fails |
| `scripts/doctor.sh` | base script, new tests | 440 passed, 8 failed |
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
| Shell tests | `bash scripts/test-doctor.sh` | 448 passed, 0 failed | PASS |
| Input list | `bash scripts/ci/test-functional-test-inputs.sh` | 186 passed, 0 failed | PASS |

The whole lint, build and Qodana were not repeated. Probe scripts (`scripts/*/tests/probe-*.sh`): none declared.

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

- **W1. The old setting still stands as a convention.** `.planning/spikes/CONVENTIONS.md:25` reads
  "Testcontainers via `~/.testcontainers.properties` (`tc.host=unix:///var/run/docker.sock`) on colima." This task found
  that the setting changes nothing without a link that colima does not create. The file is planning history in the record
  class of ADR-0029, but it is not inert: the GSD spike workflow reads it and tells a new spike to follow it. The plan's
  "Searched, no change needed" list does not name it. It breaks none of the 8 must-haves, so it does not block; it is the
  one place found that contradicts the probe. Smallest fix: replace the line with a pointer to the fix that
  `./gradlew doctor` prints.

### Info

- **I1. No regression test for the printed command.** A change of the fix line in `TestcontainersProbe.kt` fails nothing.
  The proof needs macOS with colima (script P, not committed), which CI does not have.
- **I2. STATE.md still lists the closed todo.** `.planning/STATE.md:176` links the `pending/` path, which no longer
  exists. The plan leaves STATE.md to the orchestrator.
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
- **I9. "colima needs variables".** `docs/tooling.md` and the KDoc of `describeFailure` say so without the exception: with
  a link at `/var/run/docker.sock` none are needed. The page's next sentence ("when Testcontainers does not reach the
  engine") covers the reader.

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
- **Recognition of colima by socket:** in `check_docker`, which alone sets `DOCKER_CONTEXT` for `check_colima`.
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

_Verified: 2026-12-31T12:51:26Z_
_Verifier: Claude (gsd-verifier)_
