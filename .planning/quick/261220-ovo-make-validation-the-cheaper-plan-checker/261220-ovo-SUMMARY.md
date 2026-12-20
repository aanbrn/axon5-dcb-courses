---
phase: quick-261220-ovo
plan: 01
subsystem: tooling
tags: [lint, renovate, gsd-config, plan-checker, working-rules]

requires: []
provides:
  - the renovate step of scripts/lint.sh checks every prBodyNotes entry (says "Ask Claude Code", names no command)
  - the plan checker runs on sonnet, recorded in ADR-0004 and pinned by the policy copy
  - the Working Rule "Starting quick tasks" and the orchestrate-gsd steps behind it
affects: [orchestrate-gsd, update-dependencies, scripts/lint.sh, ADR-0004]

actuals:
  tokens: 10600
  tasks: 3
  commits: 3

plan_head_before: 1a9b8124790ea2c5fd7ed0dfdfae2204fb47910d
plan_head_after: c3f001928c82f5d4843eb88b24381d2d14a9a8a1

tech-stack:
  added: []
  patterns: ["POSIX awk line scanner that fails closed on every form it cannot read"]

key-files:
  created: []
  modified:
    - scripts/lint.sh
    - scripts/test-lint.sh
    - renovate.json5
    - docs/upstream/0030-renovate-digest-stability-check-pending.md
    - docs/tooling.md
    - .planning/config.json
    - governance/gsd-config-policy.json
    - docs/adr/0004-gsd-configuration.md
    - .claude/CLAUDE.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .github/CONTRIBUTING.md
    - .planning/todos/pending/2026-12-20-reduce-scripts-lint-sh-to-a-launcher-of-separate-check-scrip.md

key-decisions:
  - "The note check is two self-contained functions in scripts/lint.sh (POSIX awk, no node), fail-closed (D-05)"
  - "The note of the Docker digest rule is deleted: it restated ADR-0046 and was the only one that told no one to ask Claude Code (D-06)"
  - "The plan checker runs on sonnet through model_overrides, ADR-0004 records options 37 and 38 (D-04)"

patterns-established:
  - "A Renovate note is enforced by the renovate lint step: it names the kind, says Ask Claude Code, holds no command in a code span"

requirements-completed: [CICD-08, CICD-04, AIDEV-05, DOC-03, AIDEV-02]

coverage:
  - id: D1
    description: "The renovate step fails on a note without Ask Claude Code, on a command in a code span and on a form it cannot read, and passes the 9 real notes"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "mise x -- bash scripts/test-lint.sh (442 passed, 0 failed); mise x -- scripts/lint.sh renovate (9 pull request notes checked)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The plan checker resolves to sonnet, the two configuration files agree, ADR-0004 records the decision"
    requirement: "AIDEV-05"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkGsdConfigPolicy checkAdrs; node gsd-tools.cjs resolve-model gsd-plan-checker --raw (sonnet)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The Working Rule, the orchestrate-gsd section and the description trigger are in place and the generated sections match their sources"
    requirement: "AIDEV-02"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh (claude-md step)"
        status: pass
    human_judgment: false

duration: 75min
completed: 2026-12-20
status: complete
---

# Phase quick-261220-ovo Plan 01: Make validation and the cheaper plan checker permanent Summary

**A fail-closed pull request note check in the renovate lint step (9 real notes pass), the plan checker on sonnet through `model_overrides` with ADR-0004, and the Working Rule that starts every quick task with `--validate` and an end-state description.**

## Performance

- **Duration:** about 75 min
- **Tasks:** 3
- **Files modified:** 12 (plus this SUMMARY)

## Accomplishments

- `scripts/lint.sh`: the `renovate` step runs `renovate-config-validator --strict renovate.json5`, then
  `renovate_notes_check` (awk program `renovate_notes_awk_program`), and fails when either fails. Each `prBodyNotes`
  entry must contain "Ask Claude Code" and must name no command in a code span (a blank outside the `word = word`
  form, a start with `./`, `../` or a slash, or an end in `.sh`). It reads only the forms `prBodyNotes: [` at the start
  of a line, double-quoted strings, commas and a closing bracket, and fails closed with the line number on everything
  else, on unpaired backticks, on an array that never closes, on a missing file and on a failed awk.
- `scripts/test-lint.sh`: 32 new cases (the pass, both failures, the fail-closed forms, a failing validator, a missing
  file), 442 cases in total, all passing.
- The note of the Docker digest rule is gone, so the real step reports 9 notes, the same number that Renovate's own
  extract dry run resolves.
- `model_overrides` gives `gsd-plan-checker` the value `sonnet` in `.planning/config.json` and
  `governance/gsd-config-policy.json`; ADR-0004 records the decision, options 37 and 38, the consequence, the revisit
  trigger and a dated update note.
- `.claude/CLAUDE.md` owns the Working Rule "Starting quick tasks"; the orchestrate-gsd skill holds the steps behind it
  and cites it, and its description now loads it when a quick task or batch starts; the Project Skills row is
  regenerated by `generate-claude-md`.

## Task Commits

1. **Task 1: note check of the renovate step (tracer, TDD)** - `125b7017` (feat)
2. **Task 2: plan checker on sonnet** - `9a04af5c` (chore)
3. **Task 3: starting quick tasks** - `c3f00192` (docs)

There is no separate `test(...)` commit for Task 1: the plan says the branch gets no commit with a failing case, so the
RED and GREEN states are one commit.

## TDD notes (Task 1)

- RED: the new cases were added first and run with `mise x -- bash scripts/test-lint.sh` before any implementation:
  417 passed, 25 failed. The 410 existing cases still passed, and the 25 failures were the planned assertions (exit 0
  where 1 was expected, and the missing `renovate: ... pull request notes checked` line). The output is not in a format
  of `gsd_run check tdd-red-evidence` (it is a bash test), so the RED assessment is mine: every failing case failed on
  the planned behaviour, none on a setup or syntax fault.
- GREEN: the first run after the implementation left one failure, the "array that is never closed" fixture: its `}`
  line made the scanner report an unexpected character instead of the end of the file, so the fixture was changed to end
  inside the array. After that 442 passed, 0 failed.

## Deviations from Plan

None - plan executed exactly as written, apart from two corrections of my own text found by the checks: the new header
and function comments of `scripts/lint.sh` and `docs/tooling.md` were rewrapped to 120 columns, and the fixture above.

**Total deviations:** 0 auto-fixed.

## Decisions for the author (planner decisions of the plan)

- D-03: `.github/CONTRIBUTING.md` now says `/gsd-quick --validate` with a description of what is true when the change is
  done; the `complete-hand-made-pull-request` skill and the generated "GSD Workflow Enforcement" list name `/gsd-quick`
  without the flag and were left alone.
- D-06: the note of the Docker digest rule is deleted (reverses D-02 of quick task 261219-p71). Every digest pull
  request also matches the container-images rule or the Qodana rule, whose notes say "Ask Claude Code". UP-0030 says
  where the reason lives now. Reversible in one commit.
- D-09: the T-39 todo lists the note check among the checks to move (`scripts/lint/renovate-notes.sh`).

## Verification

Commit of every command below: `c3f00192` (HEAD), unless another commit is named. Qodana did not run: no Kotlin or
Gradle file changed.

- `mise x -- bash scripts/test-lint.sh`: `442 passed, 0 failed` (RED run before the implementation: `417 passed, 25 failed`).
- `mise x -- scripts/lint.sh` (full, 14 steps): `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial` and
  `lint: all selected steps passed`; `renovate` printed `renovate: 9 pull request notes checked; each says "Ask Claude Code" and names no command`;
  the `shell-tests` step ran `442 passed, 0 failed` for this file.
- `mise x -- scripts/lint.sh renovate` on `125b7017`: exit 0, 9 notes checked. Mutations on scratch copies of
  `renovate.json5` (`Ask Claude Code` replaced, a `./gradlew build` span added, `prBodyNotes` quoted) each exit 1 with the
  line named.
- Renovate extract dry run (`LOG_LEVEL=debug LOG_FORMAT=json mise x -- renovate --platform=local --dry-run=extract`):
  exit 0, 9 `prBodyNotes` resolved, 9 say "Ask Claude Code", 0 on the rule with `statusCheckWhen`. Lookup dry run
  (`--dry-run=lookup`): exit 0, no error-level log line. Both on `125b7017`.
- `git diff -U0 d0fead1d -- renovate.json5`: no added line, the file only lost lines.
- `mise x -- ./gradlew spotlessCheck checkGsdConfigPolicy checkAdrs checkUpstreamRecords checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL`.
- `resolve-model gsd-plan-checker --raw`: `haiku` on the configuration of `d0fead1d`, `sonnet` after `9a04af5c`;
  `gsd-codebase-mapper`: `opus` before and after. The parsed difference of `.planning/config.json` to `d0fead1d` is the
  new key alone, `workflow._auto_chain_active` is `false`, and `.planning/config.json` equals the policy file.
- `scripts/doctor.sh` on `c3f00192`: `summary: 15 ok, 4 warn, 1 fail, 1 skip`. The one failure is `gsd`
  (`.claude/gsd-file-manifest.json is missing, so GSD is not installed`): this worktree holds no installation of the
  untracked GSD, and `scripts/doctor.sh` has no fallback to the main checkout as the `claude-md` lint step has. The
  `skip` is `gsd-capabilities`, which depends on it. The `gradle` check (`BUILD SUCCESSFUL`), docker, testcontainers and
  every other check are `ok`; the 4 warnings are the missing Axon platform token and three upstream-removal notices of
  records unrelated to this task. Doctor is therefore NOT counted as passed here: run it in the main checkout after
  the merge.

## ADR-0029 review (whole artifacts, answers as planned)

- `scripts/lint.sh`: Q1 and Q2 stay "no" with T-39 (and T-27, T-37, T-38, T-44, T-46, T-56); the new check is
  self-contained and T-39 lists it; Q3 yes (the check cites the owner of the note rule); Q4 yes.
- `scripts/test-lint.sh`: yes on all four.
- `renovate.json5`: existing "no" answers stay with T-23, T-25, T-57; Q2 improves with the deleted note.
- UP-0030: yes on all four. `docs/tooling.md`: existing "no" answers stay with T-24 to T-29, T-37; the new words cite the
  skill in plain words.
- `.planning/config.json`, `governance/gsd-config-policy.json`: existing "no" answers stay with T-08, T-15.
- ADR-0004: Q1 and Q4 stay "no" with T-15; the new decision cites the mapper decision and adds no GSD update-review step.
- `.claude/CLAUDE.md`: the new bullet owns its rule and names no skill; existing "no" answers stay with T-02, T-03, T-04,
  T-12, T-17, T-27.
- orchestrate-gsd skill: the new section cites the rule and copies none of its words; existing "no" answers stay with
  T-04, T-12. `.github/CONTRIBUTING.md`: existing "no" answers stay with T-24, T-29, T-36. The T-39 todo: yes.
- No new "no" without an owning todo was found.

## Known Stubs

None.

## Threat Flags

None. The change adds no endpoint, file access or trust boundary beyond the threat model of the plan.

## Issues Encountered

- `scripts/doctor.sh` fails its `gsd` check in the linked worktree (see Verification); this is the environment, not the
  change.
- The Edit tool refused a first edit of the orchestrate-gsd front matter until the whole front matter was sent; resent
  in full.

## Self-Check: PASSED

- Files exist: `scripts/lint.sh`, `scripts/test-lint.sh`, `renovate.json5`, `docs/adr/0004-gsd-configuration.md`,
  `.claude/CLAUDE.md`, `.claude/skills/orchestrate-gsd/SKILL.md`, `.github/CONTRIBUTING.md` (all found).
- Commits `125b7017`, `9a04af5c`, `c3f00192` are ancestors of HEAD.
- `git diff --name-only 1a9b8124..HEAD` lists only the paths of `files_modified`.
