---
phase: quick-261223-ksh
plan: 01
subsystem: tooling
tags: [bash, github-settings, governance, drift-check, adr-0029]

requires: []
provides:
  - "scripts/github-settings.sh and scripts/test-github-settings.sh, the settings tool and its test under names that cover all three modes"
  - "One usage text (the script header) and one section list (the SECTIONS array)"
  - "A Settings drift workflow without a section list"
affects: [usage idiom sharing (doctor todo, audit T-44), docs/tooling.md trim (audit T-24)]

actuals:
  tokens: 10747
  tasks: 3
  commits: 4

tech-stack:
  added: []
  patterns:
    - "A script header is its usage text; a names array drives validation, labels and the check_<name> dispatch"

key-files:
  created:
    - .planning/todos/completed/2026-12-20-rename-apply-github-settings-sh-to-github-settings-sh-with-o.md
  modified:
    - scripts/github-settings.sh
    - scripts/test-github-settings.sh
    - .github/workflows/settings-drift.yml
    - governance/governed-paths.txt
    - .claude/settings.json
    - scripts/governance/test-check-pr.sh
    - docs/tooling.md
    - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/STRUCTURE.md

key-decisions:
  - "Task 2 is one commit, as the plan says: the RED run was observed and assessed, not committed separately"

requirements-completed: [GH-06, GH-07]

coverage:
  - id: D1
    description: "The script and its test are renamed, the script stays governed and its test stays ungoverned"
    requirement: "GH-06"
    verification:
      - kind: other
        ref: "bash scripts/governance/test-check-pr.sh (165 passed, 0 failed); ./gradlew checkClaudeAskRules"
        status: pass
    human_judgment: false
  - id: D2
    description: "--help and a usage error print the script header and the section names; the three modes behave as before"
    requirement: "GH-07"
    verification:
      - kind: unit
        ref: "bash scripts/test-github-settings.sh (147 passed, 0 failed)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The drift step passes --only only for recorded sections and calls nothing without the token"
    verification:
      - kind: manual_procedural
        ref: "Task 2 verify block: dry runs of the run body against a stub (unset, blank, set, no token)"
        status: pass
    human_judgment: false
  - id: D4
    description: "No current tracked file names the old script, ADR-0037 has its dated note and the todo is completed"
    verification:
      - kind: other
        ref: "Task 3 verify block (git grep and checksum gates); mise x -- scripts/lint.sh"
        status: pass
    human_judgment: false

duration: 18min
completed: 2026-12-23
status: complete
commits: 4
plan_head_before: 79c40908efdc8fef6adfb936cf7519c958b08846
plan_head_after: 3353d5a8ce5ba341be39c72754f7c0eb2f2d48c6
---

# Quick task 261223-ksh: Rename apply-github-settings.sh to github-settings.sh Summary

**The GitHub settings tool is now `scripts/github-settings.sh`, prints its own header as usage, keeps one `SECTIONS`
array, and the Settings drift workflow holds no section list.**

## Performance

- **Duration:** 18 min
- **Started:** 2026-12-23T08:31:46Z
- **Completed:** 2026-12-23T08:49:27Z
- **Tasks:** 3 of 3
- **Files changed:** 14 paths (two renamed scripts and one moved todo included)

## Accomplishments

- Renamed the script and its test with `git mv`; the workflow, the governed entry, the ask rule and the gate test took
  the new names in the same commit.
- The usage text is the script header plus a `Sections:` line, and the section names are written once in the script.
- The drift step passes `--only` only when `SETTINGS_DRIFT_SECTIONS` records sections.
- The test has 147 cases (133 before) and starts the script with a `PATH` of the fake `gh` and linked tools only.

## Task Commits

1. **Task 1: rename and repoint callers** - `7e09f214` (refactor)
2. **Task 2: one usage text and one section list** - `d970b323` (refactor)
3. **Task 3: docs, ADR-0037, map, seed, todos** - `0a9b78bd` (docs)
4. **Task 3: close the todo** - `3353d5a8` (docs)

## Decisions Made

None beyond the plan.

## Deviations from Plan

None - plan executed exactly as written.

## TDD Gate Compliance

Task 2 carries `tdd="true"` and was committed once (`d970b323`), as the plan says; quick tasks 261220-ovo and
261222-x36 did the same. There is no separate `test(...)` RED commit. `workflow.tdd_mode` is off and the plan type is
`execute`.

- **RED:** the new cases of blocks T4 and T5 against the Task 1 script gave `139 passed, 8 failed`, exit 1. The same
  eight cases failed after the allowlist `PATH` of blocks T1 to T3 was added.
- **Semantic assessment:** all eight failures are the planned assertions on the usage text and the section list (the
  `Sections:` line, the unknown-section message and the `--help` lines). No load, fixture or setup error.
- **Classifier:** `check tdd-red-evidence` was not run. The bash test prints its own `ok -` and `FAIL -` lines, which is
  none of the supported report formats, so the assessment above is the executor's.
- **GREEN:** `147 passed, 0 failed`.

## Verification

| Command or block | Result | Content it ran on |
| --- | --- | --- |
| Task 1 verify block (renamed test 133/0, gate test 165/0, checksums, dry run, `actionlint zizmor shellcheck`, `checkClaudeAskRules`) | `Task 1 verify: rc=0`, run before the commit and again as the tracer gate | `7e09f214` |
| Task 2 verify block (test 147/0, help and usage checksums, one section list, four dry runs, `actionlint zizmor shellcheck shell-tests-and-isolation`) | `Task 2 verify: rc=0` | `d970b323` |
| Partial Task 3 block (nine checksum, ADR and width gates) | `Task 3 verify: rc=0` | `0a9b78bd` |
| `mise x -- scripts/lint.sh` | `18 steps, 18 passed, 0 failed` | `3353d5a8` |
| `mise x -- ./gradlew checkClaudeAskRules checkAdrs checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL`; 44 actionable tasks: 18 executed, 14 from cache, 12 up-to-date (both architecture suites came from the build cache) | `3353d5a8` |
| Whole Task 3 verify block | `Task 3 verify: rc=0` | `3353d5a8` |

Qodana did not run, because no Kotlin or Gradle file changed. No command ran the script against GitHub, and no
repository variable or secret changed. The `claude-md` lint step passed, so `.claude/CLAUDE.md` did not change.

Paths changed since the plan commit, as the verify block printed them:

- `.claude/settings.json`
- `.github/workflows/settings-drift.yml`
- `.planning/codebase/CONVENTIONS.md`
- `.planning/codebase/STRUCTURE.md`
- `.planning/seeds/SEED-261128-fjg-mise-tasks-as-developer-entry-points.md`
- `.planning/todos/pending/...rename-apply-github-settings...md` moved to `.planning/todos/completed/`
- `.planning/todos/pending/2026-12-20-reduce-scripts-doctor-sh-to-environment-checks-without-inter.md`
- `.planning/todos/pending/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md`
- `docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md`
- `docs/tooling.md`
- `governance/governed-paths.txt`
- `scripts/apply-github-settings.sh` renamed to `scripts/github-settings.sh`
- `scripts/governance/test-check-pr.sh`
- `scripts/test-apply-github-settings.sh` renamed to `scripts/test-github-settings.sh`

## ADR-0029 Review

Questions: Q1 one purpose, Q2 each rule written only here, Q3 links point to owners, Q4 the name states the purpose.
None of the "no" answers comes from this change, and none was fixed here.

| Artifact | Q1 | Q2 | Q3 | Q4 |
| --- | --- | --- | --- | --- |
| `scripts/github-settings.sh` | yes | no | yes | yes |
| `scripts/test-github-settings.sh` | yes | no | yes | yes |
| `.github/workflows/settings-drift.yml` | yes | no | yes | yes |
| ADR-0037 | yes | no | yes | no |

- **Script, Q2:** the usage text and the section list are now written once. The usage idiom is shared with
  `scripts/lint.sh` and `scripts/doctor.sh` (covered by the doctor todo, audit T-44, amended here). The bullet "Settings
  as code" of `docs/tooling.md` repeats the mode rules (covered by the trim todo, audit T-24). The comment above
  `JQ_LIB` repeats the rule of ADR-0037 on undeclared rule parameters, with a citation; no pending todo covers it.
- **Test, Q2:** the same `docs/tooling.md` bullet repeats what the test header says about the fake `gh` (covered by the
  trim todo).
- **Workflow, Q2:** the header comment repeats that check mode issues GET requests only, and the Confirmation section of
  ADR-0037 repeats the triggers. No pending todo covers either. The todo on documenting the CI secrets covers only the
  plan citation in that comment.
- **ADR-0037, Q2:** the apply-after-merge rule is repeated by the bullet "Branch protection" of `docs/tooling.md`
  (covered by the trim todo).
- **ADR-0037, Q4:** the title names the bypass and approval decision, not the second one the record holds, that the file
  declares every rule parameter. No pending todo covers it.

## Issues Encountered

None.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

## Next Steps

- `.planning/STATE.md` is untouched; its Pending Todos entry is for the orchestrator.
- The pull request needs the `governance-approved` label, because it changes governed paths.

## Self-Check: PASSED

The four task commits are ancestors of `HEAD`, and the renamed script, its test, the completed todo and this summary
exist.

---
*Quick task: 261223-ksh*
*Completed: 2026-12-23*
