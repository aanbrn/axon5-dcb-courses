---
phase: quick-261230-pv6
plan: 01
subsystem: tooling
tags: [doctor, testcontainers, rename, governance]

requires: []
provides:
  - The Testcontainers probe in TestcontainersProbe.kt with the main class TestcontainersProbeKt
affects: [doctor, governed-paths, codebase-map]

actuals:
  tokens: 2613
  tasks: 1
  commits: 2
commits: 2
plan_head_before: 164a562e15a28035992e2b82e84cba29b0a976c3
plan_head_after: 6973ebde6b1531fca7ca23db5d49647ce34805e2

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt
    - .planning/todos/completed/2026-12-20-rename-doctor-kt-to-testcontainersprobe-kt.md
  modified:
    - tooling/doctor/build.gradle.kts
    - scripts/governance/test-check-pr.sh
    - .planning/codebase/ARCHITECTURE.md
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/STACK.md
    - .planning/codebase/STRUCTURE.md
    - .claude/CLAUDE.md

key-decisions:
  - "The module :doctor, its package and the task doctor keep their names (ADR-0034); only the file of the probe and its main class are renamed"

patterns-established: []

requirements-completed: [TOOL-03]

coverage:
  - id: D1
    description: "The task doctor runs the Testcontainers probe under the main class TestcontainersProbeKt, with the source of the probe unchanged"
    requirement: TOOL-03
    verification:
      - kind: other
        ref: "mise x -- ./gradlew :doctor:doctor :doctor:check :code-rules:architectureTest :architecture-rules:architectureTest spotlessCheck --console=plain --no-watch-fs"
        status: pass
      - kind: other
        ref: "git hash-object of TestcontainersProbe.kt equals 504e83c7a87a9ce31ffe5eacc4c6d9ef1b315f68"
        status: pass
    human_judgment: false
  - id: D2
    description: "The governance test proves that the file of the probe is a governed path under its new name"
    requirement: TOOL-03
    verification:
      - kind: other
        ref: "scripts/governance/test-check-pr.sh (172 passed, 0 failed)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The map documents and .claude/CLAUDE.md name TestcontainersProbe.kt, and no live file names the old file or main class"
    requirement: TOOL-03
    verification:
      - kind: other
        ref: "git grep for 'Doctor\\.kt' and DoctorKt outside the history records finds nothing"
        status: pass
      - kind: other
        ref: "scripts/lint.sh --skip shell-tests-and-isolation, step claude-md"
        status: pass
    human_judgment: false
  - id: D4
    description: "The todo on the name of the probe is closed with an Outcome section"
    verification:
      - kind: other
        ref: "grep for status: completed and ## Outcome in the file under .planning/todos/completed/, and no file left under pending/"
        status: pass
    human_judgment: false

duration: 7min
completed: 2026-12-30
status: complete
---

# Quick task 261230-pv6: the file of the Testcontainers probe Summary

**`Doctor.kt` is now `TestcontainersProbe.kt` with the main class `TestcontainersProbeKt`; the task `doctor` runs the
unchanged probe, every live reference is on the new name and the todo is closed.**

## Performance

- **Duration:** about 7 min
- **Started:** 2026-12-30T12:33:29Z
- **Completed:** 2026-12-30T12:40:37Z
- **Tasks:** 1
- **Files changed:** 9 (without this summary)

## Accomplishments

- The probe prints `ok  testcontainers: unix:///var/run/docker.sock, server 29.10.0, ryuk enabled` under its new main
  class.
- The build script, the governance boundary case, four map documents and the generated `.claude/CLAUDE.md` name the new
  file.
- The todo is closed.

## Task Commits

1. **Task 1, the rename with every live reference** - `43e2aee2` (refactor)
2. **Task 1, the closed todo** - `6973ebde` (docs)

## Decisions Made

None - followed the plan as specified.

## Deviations from Plan

None - plan executed exactly as written. As the brief of the batch asks, every Gradle call had `--no-watch-fs`, and the
lint ran as its whole first half, `scripts/lint.sh --skip shell-tests-and-isolation`, which includes every step that the
plan names.

## Governed files and approval

- The dispatch prompt states that the author approved, on 2026-12-30, the rename of the governed `Doctor.kt` to
  `TestcontainersProbe.kt` with one `git mv`. It ran as approved, and nothing else governed was written by a shell
  command.
- `tooling/doctor/build.gradle.kts` and `scripts/governance/test-check-pr.sh` were changed with the Edit tool.
- No prompt was declined and no edit was refused.
- The pull request needs the label `governance-approved`.

## Verification

| Command | Result | Commit |
|---------|--------|--------|
| `mise x -- ./gradlew :doctor:doctor :doctor:check :code-rules:architectureTest :architecture-rules:architectureTest spotlessCheck --console=plain --no-watch-fs` | `BUILD SUCCESSFUL`, exit 0 | staged content of `43e2aee2` |
| `test "$(git hash-object .../doctor/TestcontainersProbe.kt)" = 504e83c7a87a9ce31ffe5eacc4c6d9ef1b315f68` | exit 0 | staged content of `43e2aee2` |
| `scripts/governance/test-check-pr.sh` | 172 passed, 0 failed | staged content of `43e2aee2` |
| `git grep -n -e 'Doctor\.kt' -e DoctorKt -- <the exclusions of the plan>; test $? -eq 1` | exit 0, no live line | staged content of `43e2aee2` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 18 passed, `eol` skipped because the tree differed from HEAD | staged content of `43e2aee2` |
| `mise x -- scripts/lint.sh eol` | 1 passed | `43e2aee2` |
| `mise x -- scripts/qodana.sh` | exit 0, 0 problems, analysed HEAD `43e2aee2`, default work directory | `43e2aee2` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 passed, 0 failed, 0 skipped | `6973ebde` |

- In the Gradle run `:doctor:testcontainersProbe` executed. Both `architectureTest` tasks, `:doctor:compileKotlin` and
  `:doctor:detektMain` came `FROM-CACHE`, and `:doctor:test` has no sources.
- Of the shell tests only `scripts/governance/test-check-pr.sh` ran here. The orchestrator runs all shell tests once on
  the merged branch of the batch.
- The Solution of the todo also lists `scripts/doctor.sh`. The plan's verify block does not, and it was not run.

## Issues Encountered

None.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

Ready to merge back. `.planning/STATE.md` and the done line of unit F8 in the work plan are left to the orchestrator.

## Self-Check: PASSED

- `tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt`: found
- `.planning/todos/completed/2026-12-20-rename-doctor-kt-to-testcontainersprobe-kt.md`: found
- `43e2aee2` and `6973ebde`: both ancestors of HEAD
