---
phase: quick-261230-puz
plan: 01
subsystem: docs
tags: [adr, rename]
requires: []
provides:
  - "ADR-0011 in a file named after its title"
affects: []
actuals:
  tokens: 395
  tasks: 1
  commits: 1
commits: 1
plan_head_before: 72303aea176ffe83b5d25a104de2c0e70f9e0b2b
plan_head_after: c722bc8e6bef54154f4ac6efbca963f3d6522d42
tech-stack:
  added: []
  patterns: []
key-files:
  created:
    - docs/adr/0011-local-runtime-is-one-compose-project.md
    - .planning/todos/completed/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md
  modified: []
  deleted:
    - docs/adr/0011-local-runtime-and-doctor.md
    - .planning/todos/pending/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md
key-decisions: []
requirements-completed: [DOC-03]
coverage:
  - id: D1
    description: "The file of ADR-0011 is named after its title, and its text did not change"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "git hash-object of the renamed record equals 3c0d438e7a4e9758ba96e920d887a8613d937ee0"
        status: pass
    human_judgment: false
  - id: D2
    description: "The old file name stands only in completed todos, quick task and batch records, and phase records"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "git grep -lI local-runtime-and-doctor outside those paths finds nothing (status 1)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo of the rename is closed with an Outcome section"
    verification:
      - kind: other
        ref: "file is in .planning/todos/completed/ with status: completed; git show --name-status c722bc8e"
        status: pass
    human_judgment: false
duration: 4min
completed: 2026-12-30
status: complete
---

# Quick Task 261230-puz: The file of ADR-0011 is named after its title Summary

**ADR-0011 is now `docs/adr/0011-local-runtime-is-one-compose-project.md`, with the same text, and no live file names the
old path.**

## Performance

- **Duration:** about 4 min
- **Started:** 2026-12-30T12:11:23Z
- **Completed:** 2026-12-30T12:14:29Z
- **Tasks:** 1
- **Files:** 2 renamed, 1 of them edited

## Accomplishments

- The record has the name of its title, "The local runtime is one compose project".
- The todo is closed with `completed: 2026-12-30`, `status: completed` and an Outcome section.

## Task Commits

1. **Task 1: Name the file of ADR-0011 after its title** - `c722bc8e` (docs)

## Declared deletions

Both are renames with `git mv`:

- `docs/adr/0011-local-runtime-and-doctor.md` is now `docs/adr/0011-local-runtime-is-one-compose-project.md`.
- `.planning/todos/pending/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md` is now
  `.planning/todos/completed/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md`.

## Verification

All results below are for the content of `c722bc8e`.

- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest
  --console=plain --no-watch-fs`, run before the commit on the staged content that the commit holds: `BUILD SUCCESSFUL`.
  `checkAdrs` and `spotlessCheck` executed; `:architecture-rules:architectureTest` came from the build cache.
- The same command after the commit, with `--rerun` after each `architectureTest` task: `BUILD SUCCESSFUL`, both
  architecture suites executed, `checkAdrs` and `spotlessCheck` up to date.
- The search and hash command of the plan (`git grep -lI local-runtime-and-doctor ...` and `git hash-object ...`): exit
  status 0, before and after the commit.
- `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`: after the commit, 18 steps, 18 passed, 0 skipped. The
  run before the commit passed too, but skipped `eol` because the changes were not committed.

Not run here:

- `shell-tests-and-isolation`. The orchestrator runs the shell tests once on the merged branch of the batch.
- Qodana. No Kotlin or Gradle file changed.

## Decisions Made

None - followed the plan as specified.

## Deviations from Plan

No change to the result. The commands differ from the plan's text as the orchestrator's instructions ask:

- Lint ran as `scripts/lint.sh --skip shell-tests-and-isolation`, which includes the seven steps that the plan names,
  instead of the plan's command with those seven names.
- Gradle ran with `--no-watch-fs`.

## Left for the author

ADR-0009 still says in two places that the project path `:doctor` appears in ADR-0011 (line 100, the amendment of
2026-12-05, and lines 175-176, the consequence of the same date). That fact has stood in ADR-0034 since 2026-12-16. The
plan leaves it, because it amends another record.

## User Setup Required

None.

## Self-Check: PASSED

- FOUND: `docs/adr/0011-local-runtime-is-one-compose-project.md`
- FOUND: `.planning/todos/completed/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md`
- FOUND: commit `c722bc8e`
- The two old paths are gone.
