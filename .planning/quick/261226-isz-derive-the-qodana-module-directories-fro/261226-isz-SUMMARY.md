---
phase: quick-261226-isz
plan: 01
subsystem: infra
tags: [gradle, build-logic, qodana, governance, isolated-projects, testkit]

requires: []
provides:
  - "The Qodana policy takes the expected build directories from the projects and included builds"
  - "qodana.yaml is the one written list of build directories"
  - "Task checkQodanaConfiguration and class QodanaConfigurationCheck"
affects: [work-plan unit G12, work-plan unit E8, work-plan unit E12]

actuals:
  tokens: 11100 # chars/4 over the realized diff (44413 characters)
  tasks: 3
  commits: 4
plan_head_before: 18887ff8f402d843e1ca69ac83be0376ea59d8a2
plan_head_after: d35ae47e6d3256d324ea9f02e5c30204fdfaa212

tech-stack:
  added: []
  patterns:
    - "A root convention plugin reads project directories with allprojects and gradle.includedBuilds under isolated projects"

key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheck.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheckFunctionalTest.kt
    - .planning/todos/completed/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md
  modified:
    - build-logic/src/main/kotlin/courses.governance.gradle.kts
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaExcludeRules.kt
    - build-logic/build.gradle.kts
    - qodana.yaml
    - .qodana/entry-points.xml
    - .qodana/profiles/courses.xml
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/tooling.md

key-decisions:
  - "The expected build directories come from allprojects and gradle.includedBuilds; the plugin holds no list"
  - "An included build adds build, .gradle and .kotlin; a project of the main build adds build alone"

patterns-established: []

requirements-completed: [INFRA-12]

coverage:
  - id: D1
    description: "A project or included build whose directories qodana.yaml does not list fails the check, which names them; an extra path still fails"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheckFunctionalTest.kt (35 tests)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The task, class, test and report are named for the Qodana configuration, check still runs the task, and no living text names the old ones"
    requirement: INFRA-12
    verification:
      - kind: other
        ref: "./gradlew check --dry-run lists :checkQodanaConfiguration once; git grep for the old names outside dated history finds nothing"
        status: pass
    human_judgment: false
  - id: D3
    description: "The instruction for a new module stands once in qodana.yaml, which no longer points to docs/tooling.md; no setting or path entry changed"
    verification:
      - kind: other
        ref: "grep counts on qodana.yaml (1 instruction, 0 pointers) and 0 non-comment lines in its diff"
        status: pass
    human_judgment: false
  - id: D4
    description: "ADR-0018, the tooling page, the pending todos, the work plan and the closed todo describe the new behaviour"
    verification: []
    human_judgment: true
    rationale: "checkAdrs, Vale and the link checks pass, but no test judges whether the prose is right for its reader"
  - id: D5
    description: "The committed result passes the build-logic check, the full build, Qodana with zero problems and every lint step"
    requirement: INFRA-12
    verification:
      - kind: integration
        ref: "the closing gates of the Verification section, all on d35ae47e"
        status: pass
    human_judgment: false

duration: 25min
completed: 2026-12-26
status: complete
---

# Quick Task 261226-isz: Derive the Qodana module directories Summary

**The Qodana policy now takes the expected build directories from the projects and included builds of the build, so a
forgotten module fails `check` and `qodana.yaml` is the one list to edit.**

## Performance

- **Duration:** about 25 min
- **Started:** 2026-12-26T06:52:46Z
- **Completed:** 2026-12-26T07:17Z
- **Tasks:** 3
- **Files changed:** 17

## Accomplishments

- A new module or included build without its lines in `qodana.yaml` fails the build with the directories in the message.
- The governance plugin holds no module directory, and the path entries of `qodana.yaml` are unchanged.
- The check is `checkQodanaConfiguration` (`QodanaConfigurationCheck`), and every living citation follows.
- The todo is closed in `.planning/todos/completed/`.

## Task Commits

1. **Task 1: Take the build directories from the projects of the build** - `19095a31` (refactor)
2. **Task 2: Name the task and its class for the three files they check** - `25bf5c16` (refactor)
3. **Task 3: Let the citations follow and close the todo** - `6965b674` (docs(adr)), `d35ae47e` (docs(planning))

## Red tests before the change

Command, run with the new tests and the old plugin:
`mise x -- ./gradlew :build-logic:functionalTest --tests '*QodanaProfileCheckFunctionalTest' --console=plain`

Result: exit 1, `35 tests completed, 5 failed` (report timestamp 2026-12-26T06:53:18Z). These are the five that planning
expected:

```text
QodanaProfileCheckFunctionalTest > a new project fails until qodana yaml lists its build directory() FAILED
QodanaProfileCheckFunctionalTest > the committed files pass() FAILED
QodanaProfileCheckFunctionalTest > a second run with unchanged inputs is up to date and a later mutation is still caught() FAILED
QodanaProfileCheckFunctionalTest > a new included build fails and names its build and cache directories() FAILED
QodanaProfileCheckFunctionalTest > a removed excluded path fails and names the path as missing() FAILED
```

In all five the old plugin reported ``qodana.yaml: exclude `All` no longer covers `<path>` `` for the directories of the
real repository (`backend/*/build`, `platform/build`, `tooling/*/build`, `build-logic/{build,.gradle,.kotlin}`), which the
fixture does not have. `the committed files pass` and `a second run ...` failed as `UnexpectedBuildFailure`; the other
three failed on their assertion.

## Verification

Task gates, each on the content of its commit:

| Command | Result |
| --- | --- |
| `./gradlew :build-logic:functionalTest --tests '*QodanaProfileCheckFunctionalTest'` (Task 1) | BUILD SUCCESSFUL, 35 tests, 0 failed |
| `./gradlew checkQodanaProfile checkBuildScripts spotlessCheck :build-logic:detektMain :build-logic:detektPrecompiledScripts :build-logic:detektFunctionalTest` (Task 1) | BUILD SUCCESSFUL, configuration cache entry stored |
| `./gradlew :build-logic:functionalTest --tests '*QodanaConfigurationCheckFunctionalTest'` (Task 2) | BUILD SUCCESSFUL, 35 tests, 0 failed |
| `./gradlew checkQodanaConfiguration checkBuildScripts spotlessCheck :build-logic:detektMain :build-logic:detektPrecompiledScripts :build-logic:detektFunctionalTest` (Task 2) | BUILD SUCCESSFUL, configuration cache entry stored |
| `./gradlew check --dry-run \| grep -c '^:checkQodanaConfiguration '` (Task 2) | 1 |
| `git grep` for `checkQodanaProfile`, `QodanaProfileCheck`, `qodana-profile.txt` outside dated history (Task 3) | no match |
| closed-todo test of the plan (Task 3) | exit 0 |
| `./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest` (Task 3) | BUILD SUCCESSFUL |

Closing gates, all on `d35ae47e`, run side by side:

| Command | Result |
| --- | --- |
| `mise x -- ./gradlew :build-logic:check --console=plain` | exit 0, BUILD SUCCESSFUL in 4m 10s; 337 functional tests, 0 failed, 0 skipped |
| `mise x -- ./gradlew build --console=plain` | exit 0, BUILD SUCCESSFUL in 2m 19s, configuration cache entry stored |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261226-isz" scripts/qodana.sh` | exit 0, 0 problems, 58 modules, HEAD `d35ae47e` |
| `mise x -- scripts/lint.sh` | exit 0, 18 steps, 18 passed, 0 failed, 0 skipped, 0 partial |

The Qodana work directory was deleted after the pass.

## Decisions Made

None beyond the plan.

## Deviations from Plan

1. **[Rule 1 - Bug] A line citation of a pending todo moved.** The longer task name made me rewrap the header of
   `.qodana/profiles/courses.xml`, so the sentence that "Drop the pointer to docs/tooling.md" cites at `:4` now spans
   `:4-5`. The todo says `:4-5`, besides the new task name that the plan asked for. Commit `d35ae47e`.
2. **Commit trailer.** The commits end with `Co-Authored-By: Claude Sonnet 5.6`, not the `Claude Opus 5.6` of the task
   prompt, because the executor ran as Sonnet 5.6.
3. **One commit amended before any push.** `git mv` had staged the todo rename, so it entered the `docs(adr)` commit. I
   took it out with `git commit --amend` and committed it with the planning files, as the plan groups them.
4. **TDD evidence.** The tests ran red before the plugin changed, but there is no separate `test(...)` commit, because
   the plan orders one commit for Task 1, and I did not run `check tdd-red-evidence`. `workflow.tdd_mode` is not set.
5. **Line wrapping.** Prettier keeps prose lines as they are, so I rewrapped by hand the lines of ADR-0018 and of the
   work plan that the new names pushed past 120 columns.

## Issues Encountered

- Qodana took about 16 minutes, because its new work directory started with an empty Gradle cache.

## Known Stubs

None.

## User Setup Required

None.

## Next Phase Readiness

- Work-plan unit G12 adds a module's build directory in `qodana.yaml` only.
- `.planning/STATE.md` and `.planning/ROADMAP.md` were left to the orchestrator; this SUMMARY is not committed.
- The governed paths of this change need the `governance-approved` label on its pull request.

## Self-Check: PASSED

The three created files exist, and `19095a31`, `25bf5c16`, `6965b674` and `d35ae47e` are ancestors of HEAD.
