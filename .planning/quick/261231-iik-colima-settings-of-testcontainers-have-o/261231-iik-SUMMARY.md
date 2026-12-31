---
phase: quick-261231-iik
plan: 01
subsystem: tooling
tags: [testcontainers, colima, doctor, gradle, configuration-cache]

requires:
  - phase: quick-261231-iig
    provides: ADR-0033 as pull request 402 left it
provides:
  - The Testcontainers probe as the one owner of the colima settings, with a fix that works from the terminal
  - UP-0040, the Gradle defect that hid a variable exported between two runs, with its workaround and tests
affects: [doctor, container test suites, functional-test CI job]

actuals:
  tokens: 8541
  tasks: 3
  commits: 4
plan_head_before: 58331d45a31b184193ea080c9c9764f0f7fa623e
plan_head_after: 9c955866de3abad9941fbaf717c59323e5b83570

tech-stack:
  added: []
  patterns:
    - A variable of a Test or JavaExec task is set in doFirst, so the task takes the environment of its own run

key-files:
  created:
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestcontainersProbeFunctionalTest.kt
    - docs/upstream/0040-gradle-configuration-cache-keeps-environment.md
    - .planning/todos/completed/2026-12-30-give-the-colima-settings-of-testcontainers-one-owner.md
  modified:
    - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
    - tooling/doctor/build.gradle.kts
    - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
    - build-logic/build.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/TestSuitesFunctionalTest.kt
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - scripts/ci/functional-test-inputs.sh
    - docs/tooling.md
    - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md

key-decisions:
  - "The fix line of the probe is written as a multi-dollar string, which Qodana asked for; the printed text is the one of the plan"

requirements-completed: [TOOL-03, TOOL-04, UPS-01, UPS-02]

coverage:
  - id: D1
    description: A variable exported after a failed run reaches the probe and the container suites
    requirement: TOOL-03
    verification:
      - kind: integration
        ref: "TestSuitesFunctionalTest#a container suite sees a variable exported after the configuration cache entry was stored"
        status: pass
      - kind: integration
        ref: "TestcontainersProbeFunctionalTest#the probe gets the pinned Ryuk image and the environment of its own run"
        status: pass
    human_judgment: false
  - id: D2
    description: The componentTest and integrationTest suites still get the pinned Ryuk image and the switched-off update checker
    requirement: TOOL-04
    verification:
      - kind: integration
        ref: "TestSuitesFunctionalTest#the container suites get the pinned Ryuk image and switch the Axon update checker off"
        status: pass
    human_judgment: false
  - id: D3
    description: On a machine without a link at /var/run/docker.sock the probe fails, and its printed export command makes it pass
    requirement: TOOL-03
    verification:
      - kind: other
        ref: "Script P of the plan (proof.sh), run on macOS with colima"
        status: pass
    human_judgment: false
  - id: D4
    description: doctor.sh says what is set for Testcontainers, recognises colima through DOCKER_HOST and still checks its DNS
    requirement: TOOL-03
    verification:
      - kind: other
        ref: "bash scripts/test-doctor.sh"
        status: pass
    human_judgment: false
  - id: D5
    description: A pull request that changes only the build script of the probe runs the functional tests
    verification:
      - kind: other
        ref: "bash scripts/ci/test-functional-test-inputs.sh"
        status: pass
    human_judgment: false
  - id: D6
    description: The tooling page, the KDoc of the probe and UP-0040 describe the setup and the defect
    requirement: UPS-01
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkUpstreamRecords checkAdrs checkToolingInventory"
        status: pass
    human_judgment: true
    rationale: No check decides whether the prose is clear

duration: 57min
completed: 2026-12-31
status: complete
---

# Quick Task 261231-iik: Colima settings of Testcontainers Summary

**The Testcontainers probe alone prints the colima settings, the printed command works, and a variable exported after a failed run now reaches the probe and the container suites (UP-0040).**

## Performance

- **Duration:** about 57 min
- **Started:** 2026-12-31T11:36Z (taken from the time of the worktree files; no start stamp was recorded)
- **Completed:** 2026-12-31T12:33Z
- **Tasks:** 3 of 3
- **Files changed:** 13

## Accomplishments

- `testcontainersProbe` and the `componentTest` and `integrationTest` suites set their variables in `doFirst`, so a
  reused configuration cache entry no longer gives them the environment of an earlier run.
- The probe prints one command for colima with the two variables that work without a link at `/var/run/docker.sock`.
- `scripts/doctor.sh` reports only what is set, and recognises colima by the socket in `DOCKER_HOST`.
- `docs/tooling.md` names `./gradlew doctor` instead of listing settings.
- The todo is closed.

## Task Commits

1. **Task 1: a variable exported after a failed run reaches the probe and the suites** - `cc3ff1f4` (fix)
2. **Task 2: the probe alone says how to set up colima** - `2b35d431` (fix)
3. **Task 3: gates and todo** - `2e9c0252` (refactor, the Qodana finding), `9c955866` (docs, the todo)

This SUMMARY is not committed, because the quick workflow leaves the planning records to the orchestrator.

## Proof script output

The home folder is replaced by `HOME`. It ran on the content of `2b35d431`, and again on the content of `2e9c0252` with
the same lines.

```text
fail  testcontainers: Could not find a valid Docker environment. Please see logs and check configuration
      fix: colima: colima start && export DOCKER_HOST=unix://$HOME/.colima/default/docker.sock TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock
      fix: Docker Desktop: start Docker Desktop; Testcontainers detects it automatically
ok  testcontainers: unix://HOME/.colima/default/docker.sock, server 29.10.0, ryuk enabled
```

## Verification

Every Gradle command also had `--no-watch-fs`.

| Command | Result | Content of |
| --- | --- | --- |
| `./gradlew :build-logic:functionalTest --tests '*TestSuitesFunctionalTest*' --tests '*TestcontainersProbeFunctionalTest*'` | Failed as planned: 18 tests, the 2 expected ones failed | base with patches A, J, K |
| `./gradlew :build-logic:check` | BUILD SUCCESSFUL, before the commit and again after it | `cc3ff1f4` |
| `./gradlew :doctor:check doctor checkUpstreamRecords checkAdrs architectureTest spotlessCheck` | BUILD SUCCESSFUL, twice | `cc3ff1f4` |
| `bash scripts/ci/test-functional-test-inputs.sh` | 186 passed, 0 failed | `cc3ff1f4` |
| The two probe runs of Task 1 | exit 0: `ryuk disabled`, then `ryuk enabled` with a reused cache entry | `cc3ff1f4` |
| `./gradlew build` | BUILD SUCCESSFUL | `cc3ff1f4` |
| `bash scripts/test-doctor.sh` with patch G alone | 440 passed, 8 failed, as planned | `cc3ff1f4` with patch G |
| `bash scripts/test-doctor.sh` | 448 passed, 0 failed | `2b35d431` |
| `./gradlew :doctor:check doctor checkToolingInventory architectureTest spotlessCheck` | BUILD SUCCESSFUL | `2b35d431`, again `2e9c0252` |
| `./gradlew build` | BUILD SUCCESSFUL | `2b35d431` |
| `mise x -- scripts/qodana.sh` | exit 255, 1 problem (`CanConvertToMultiDollarString`) | `2b35d431` |
| `./gradlew build` | BUILD SUCCESSFUL | `2e9c0252` |
| `mise x -- scripts/qodana.sh` | exit 0, 0 problems, HEAD `2e9c0252` | `2e9c0252` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0, 19 of 19 steps | `9c955866` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | exit 0, 1 of 1 step, `test-doctor.sh` 448 passed | `9c955866` |
| `scripts/doctor.sh` | exit 1: only `gsd` fails, both Testcontainers lines are `ok` | `2b35d431`, again `9c955866` |

The `gsd` failure of `doctor.sh` is the known one of a worktree without a GSD installation. The install command that it
prints was not run.

## Governed files

`scripts/doctor.sh`, `scripts/ci/functional-test-inputs.sh`, `tooling/doctor/build.gradle.kts`,
`TestcontainersProbe.kt`, `courses.test-suites.gradle.kts` and `build-logic/build.gradle.kts`. All were changed with the
Edit tool only, and no edit was refused. The changes of Task 1 and Task 2 equal the patches of the plan line for line.
The pull request needs the label `governance-approved`.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Qodana finding in the fix line of the probe**

- **Found during:** Task 3
- **Issue:** patch E writes `\$HOME` in a plain string, and Qodana reports `CanConvertToMultiDollarString` on it.
- **Fix:** the string is written as `$$"..."` with a plain `$HOME`. The printed text is unchanged.
- **Files modified:** `tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt`
- **Committed in:** `2e9c0252`, one commit more than the plan names

### How the run differed

- The proof script and `scripts/doctor.sh` call Gradle themselves. They ran unchanged, with
  `GRADLE_OPTS=-Dorg.gradle.vfs.watch=false` in their environment in place of the flag; whether that switches file
  watching off was not checked. The Gradle calls of the pre-commit hook had neither.
- Task 1 and Task 2 are marked `tdd="true"`. The failing runs were seen, but no RED evidence record was written and
  `check tdd-red-evidence` was not run, and there is no separate `test(...)` commit, because the plan names one commit
  per task and `workflow.tdd_mode` is off.
- The regression-gate build also ran before the first commit, as `verify-before-commit` asks for a build-logic change.

**Total deviations:** 1 auto-fixed.
**Impact on plan:** none on behaviour.

## Issues Encountered

None.

## Known Stubs

None.

## User Setup Required

None.

## Self-Check: PASSED

The three created files exist, and `cc3ff1f4`, `2b35d431`, `2e9c0252` and `9c955866` are ancestors of HEAD.
