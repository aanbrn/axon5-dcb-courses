---
phase: quick-270101-fvr
plan: 01
subsystem: tooling
tags: [bash, awk, lint, hooks, adr-0029]

requires: []
provides:
  - Shared shell file comments that say what a file holds and how to load it, with no list of loading scripts
  - The functions printable_path, make_skills_env and stage_and_commit
affects: [scripts/lint, scripts/lib, scripts/governance]

actuals:
  tokens: 6654
  tasks: 2
  commits: 2
commits: 2
plan_head_before: 2ae86446224331f655d8ed26d791972c50ef461a
plan_head_after: 2a713e03a328cb6b81c2f558de30b0d2a8f0bcc6

tech-stack:
  added: []
  patterns:
    - A shared shell file names what it holds and how to load it, not who loads it

key-files:
  created:
    - .planning/todos/completed/2026-12-23-stop-the-shared-shell-libraries-from-naming-the-scripts-that.md
  modified:
    - scripts/lib/claude-files.sh
    - scripts/lib/claude-md-sections.sh
    - scripts/lib/markdown-links.awk
    - scripts/governance/governed-hook.sh
    - scripts/governance/hook-paths.sh
    - scripts/governance/hook-protocol.sh
    - scripts/lint/harness.sh
    - scripts/lint/claude-tracking.sh
    - scripts/lint/skill-mapping.sh
    - scripts/lint/test-claude-tracking.sh
    - scripts/lint/test-skill-mapping.sh

key-decisions:
  - "None beyond the plan: its patches were applied as written"

patterns-established: []

requirements-completed: [CICD-08, AIDEV-08]

coverage:
  - id: D1
    description: "No comment of a shared shell file names a script that loads it, and the first commit changes comments only"
    verification:
      - kind: other
        ref: "Task 1 verify commands 1 to 3 (reverse patch check, git diff -I '^#', grep for loader names)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The three functions have their new names in every definition and call, and both checks behave as before"
    verification:
      - kind: other
        ref: "git apply --reverse --check of both patches; grep for the old names"
        status: pass
      - kind: integration
        ref: "scripts/lint/test-claude-tracking.sh (36 passed)"
        status: pass
      - kind: integration
        ref: "scripts/lint/test-skill-mapping.sh (38 passed)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo is closed with its outcome"
    verification:
      - kind: other
        ref: "git apply --reverse --check of both patches, the moved todo included"
        status: pass
    human_judgment: false
  - id: D4
    description: "The whole scripts/lint.sh passes with every shell test in it, and spotlessCheck passes"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh and mise x -- ./gradlew spotlessCheck on the merged branch"
        status: unknown
    human_judgment: true
    rationale: "Not run by the executor: the batch leaves both to the orchestrator, once on the merged branch"

duration: 5min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-fvr: Shared shell file comments and three function names

**The comments of seven shared shell files no longer list their loaders, and three functions are named after what they
do: `printable_path`, `make_skills_env` and `stage_and_commit`.**

## Performance

- **Duration:** about 5 min
- **Started:** 2027-01-01T05:11:23Z
- **Completed:** 2027-01-01T05:16:15Z
- **Tasks:** 2
- **Files modified:** 12 (11 shell files and the moved todo)

## Task Commits

1. **Task 1: Take the names of the loading scripts out of the comments** - `01efea63` (docs)
2. **Task 2: Name three shared functions after what they do, and close the todo** - `2a713e03` (refactor)

## Deviations from Plan

The code and the texts are as the plan's two patches show them: the changed lines of each commit equal the `-` and `+`
lines of its patch. Every shell file was changed with the Edit tool only.

The batch rules changed which checks ran, not what was built:

- The whole `scripts/lint.sh` (with the step `shell-tests-and-isolation`) and `./gradlew spotlessCheck` were not run.
  `scripts/lint.sh --skip shell-tests-and-isolation` ran instead.
- The tests of the changed files ran one by one, as `verify-before-commit` asks for a changed shell script.

## Issues Encountered

None.

## ADR-0029, question 5

No new function and no new test case. The three renamed functions stay where they were: `printable_path` in
`scripts/lib/claude-files.sh` and `make_skills_env` and `stage_and_commit` in `scripts/lint/harness.sh`, each in a file
that all its users already load.

## Verification

- `git apply --reverse --check` with the `--include` options of Task 1, verify 1: exit 0, on `01efea63`.
- `git diff -I '^#' --exit-code` of the first commit against its parent on `scripts`, Task 1, verify 2: exit 0, on
  `01efea63` and again on `2a713e03`.
- `grep -nE` for loader names in the comments of the shared files, Task 1, verify 3: no match, on `01efea63` and again on
  `2a713e03`.
- `env -u GH_TOKEN mise x -- scripts/lint.sh shellcheck editorconfig reuse typos latin-script`: 5 steps passed, on
  `01efea63`.
- `scripts/governance/test-hook-protocol.sh`: 45 passed, 0 failed, on the content of `01efea63`.
- `scripts/governance/test-ask-governed-edit.sh`: 64 passed, 0 failed, on the content of `01efea63`.
- `scripts/governance/test-ask-governed-merge.sh`: 170 passed, 0 failed, on the content of `01efea63`.
- `scripts/governance/test-deny-claude-md-managed-edit.sh`: 67 passed, 0 failed, on the content of `01efea63`.
- `scripts/lint/test-claude-tracking.sh`: 36 passed, 0 failed, on the content of `2a713e03`.
- `scripts/lint/test-skill-mapping.sh`: 38 passed, 0 failed, on the content of `2a713e03`.
- `git apply --reverse --check` of the whole plan, Task 2, verify 1: exit 0, on `2a713e03`.
- `grep -rnE` for the old function names in `scripts`, Task 2, verify 2: no match, on `2a713e03`.
- `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation`: 19 steps passed, 0 failed, 0 skipped, on
  `2a713e03`.
- `mise x -- ./gradlew spotlessCheck --console=plain --no-watch-fs`, Task 2, verify 3: not run, left to the
  orchestrator.
- `mise x -- scripts/lint.sh`, Task 2, verify 4: not run, left to the orchestrator.

The hook tests and the two lint tests ran on the working tree just before the commit that holds that content.

## User Setup Required

None - no external service configuration required.

## Next Steps for the Orchestrator

- Run `spotlessCheck` and the whole `scripts/lint.sh` on the merged branch.
- Remove the row of the todo from `.planning/STATE.md`.
- The pull request touches `scripts/governance/**`, `scripts/lib/**` and `scripts/lint/**`, so it needs the label
  `governance-approved`.

## Self-Check: PASSED

The completed todo exists, the pending one is gone, and `01efea63` and `2a713e03` are ancestors of HEAD.
