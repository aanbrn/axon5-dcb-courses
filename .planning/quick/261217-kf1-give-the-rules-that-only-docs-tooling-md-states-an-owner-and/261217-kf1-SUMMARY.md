---
phase: quick-261217-kf1
plan: 01
subsystem: docs
tags: [adr, tooling-page, renovate, qodana, detekt, doctor]
requires: []
provides:
  - "ADR-0046 owns the seven-day Renovate cooldown, its exceptions and where the hold lives"
  - "ADR-0034, ADR-0018, ADR-0035 and ADR-0019 own the rules that only docs/tooling.md stated"
affects: [docs/tooling.md, renovate.json5, qodana.yaml, scripts/doctor.sh, UP-0030]
actuals:
  tokens: 21000
  tasks: 3
  commits: 3
plan_head_before: 827f9df10e1ebaa86411f36bc9fa58e0f0c709a9
plan_head_after: d2ccd56c764f10936b919a057359e9b09f637a0e
tech-stack:
  added: []
  patterns: ["one owner per rule, citations elsewhere (ADR-0029)"]
key-files:
  created:
    - docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
    - .planning/todos/completed/2026-12-16-state-the-one-run-reports-every-check-rule-in-adr-0034.md
    - .planning/todos/completed/2026-12-16-give-the-tooling-page-rules-without-an-owner-an-owner.md
  modified:
    - docs/adr/0034-doctor-diagnoses-the-environment.md
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
    - docs/adr/0019-prose-linting-and-spell-checking.md
    - docs/tooling.md
    - docs/upstream/0030-renovate-digest-stability-check-pending.md
    - renovate.json5
    - qodana.yaml
    - scripts/doctor.sh
key-decisions:
  - "P1 ADR-0034 owns the one-run rule of D-28"
  - "P2 ADR-0018 owns the IDE parity rule"
  - "P3 the EditorConfigOptionRedundancy reason stays only in the qodana.yaml comment beside the entry"
  - "P4 ADR-0035 owns the compiler-diagnostic suppression ban reason and the Kotlin version of detekt's analysis"
  - "P5 ADR-0019 owns the upstream issue draft exception to British prose"
  - "P6 the new ADR-0046 owns the Renovate cooldown, its exceptions and the hold for lock file maintenance and Docker digests"
  - "P7 the workflow headers and the shell test own the wrapper validation design, no ADR added"
  - "P8 Gradle lock file maintenance stays switched off, its todo stays open"
requirements-completed: [DOC-03, TOOL-03, CICD-04]
duration: about 2 sessions (stopped at the usage limit once)
completed: 2026-12-18
status: complete
---

# Phase quick-261217-kf1 Plan 01: Owners for the rules that only the tooling page stated Summary

**Seven rules of docs/tooling.md moved to ADR-0034, ADR-0018, ADR-0035, ADR-0019 and a new ADR-0046 (Renovate cooldown), with the page, renovate.json5, qodana.yaml, the doctor.sh header and UP-0030 citing them, and both todos closed.**

## Accomplishments

- ADR-0034 states in its Diagnose only bullet that one run reports every check (D-28); the page and the `scripts/doctor.sh` header (also the `--help` text) cite it.
- ADR-0018 states the IDE parity rule; the page (tool table row and Qodana section), `qodana.yaml` and `renovate.json5` cite it. The EditorConfig exclusion reason stays only beside its `qodana.yaml` entry (the page points there).
- ADR-0035 states why a compiler-diagnostic suppression is forbidden and gains the section The Kotlin version of the analysis (Context, Considered Options, Decision Outcome, Consequences, Confirmation and More Information updated); the page cites both sections.
- ADR-0019 states the upstream issue draft exception; the page cites it.
- ADR-0046 owns the seven-day cooldown, the exception list (Qodana 2026.3, Gradle wrapper 9.9.3), the mise hold, the switched-off Gradle lock file maintenance (todo named by title) and the Docker digest hold; the page's three Renovate bullets, `renovate.json5` and UP-0030 cite it. It says nothing about the rebase setting.
- The wrapper validation note cites the two workflow headers and `scripts/ci/test-wait-for-wrapper-validation.sh` and keeps the procedure; no ADR added.
- Both todos closed with an Outcome; the Gradle lock file maintenance todo of 2026-12-07 stays pending.

## Task Commits

1. **Task 1: one-run rule of doctor** - `3307567c` (docs)
2. **Task 2: Qodana, detekt and prose rules** - `19dfe163` (docs)
3. **Task 3: Renovate cooldown ADR-0046 and citations** - `d2ccd56c` (docs)

## Owner of every moved rule

| Rule | Old place | Owner now |
|------|-----------|-----------|
| One run reports every check (D-28) | page (doctor), `doctor.sh` header | ADR-0034, Diagnose only |
| IDE parity | page (tool table, Qodana), `qodana.yaml`, `renovate.json5` | ADR-0018, The guard and the IDE |
| EditorConfigOptionRedundancy reason | page (Qodana) | comment beside the entry in `qodana.yaml` (unchanged) |
| Compiler-diagnostic suppression ban reason | page (Qodana, Suppressions) | ADR-0035, Stale suppressions |
| Kotlin version of detekt's analysis | page (Tools) | ADR-0035, The Kotlin version of the analysis |
| Upstream issue drafts keep upstream conventions | page (Language) | ADR-0019, Decision Outcome |
| Cooldown, exceptions, mise and Gradle lock file maintenance, Docker digests | page (Notes), `renovate.json5`, UP-0030 | ADR-0046 |
| Gradle wrapper validation design | page (Notes) | workflow headers and `test-wait-for-wrapper-validation.sh` (unchanged) |

## ADR-0029 review questions

Answers on the committed content. Q1 one purpose with one reason to change, Q2 every rule written only here, Q3 every link points to an owner of something it uses.

- ADR-0046: Q1 yes (the seven-day hold and where it is enforced; changes with Renovate or mise behaviour). Q2 yes (the rules left the page, `renovate.json5` comments and UP-0030 as citations; nothing copied from ADR-0045 or ADR-0018, they are cited). Q3 yes (links to ADR-0018, ADR-0045 and UP-0030 only; no link back to the page, which would close a cycle).
- ADR-0034: Q1 yes. Q2 yes, the page and the header now cite it. Q3 yes, unchanged links.
- ADR-0018: Q1 yes, the profile, entry points, plugin and IDE agreement. Q2 yes, IDE parity now only here. Q3 yes.
- ADR-0035: Q1 yes, detekt rule set, stale suppressions and detekt's analysis version, all changing when detekt or Kotlin changes. Q2 yes, the page cites both new sections. Q3 yes, the new link to UP-0035 points to the owner of the workaround.
- ADR-0019: Q1 yes. Q2 yes, the exception is written only here. Q3 yes.

## Deviations from Plan

None - plan executed exactly as written.

Notes: the wording of the new ADR-0035 Considered Options group uses only what quick task 261213-wqa weighed (no invented option); the run stopped at the usage limit after Task 2 and resumed from the committed state.

## Issues Encountered

- Vale rejected two words in the first draft of ADR-0046 ("datasource", "preset's"), reworded before the Task 3 commit.
- The pre-commit hook caught it, so the first attempt of the Task 3 commit did not happen; no history was rewritten.

## Verification

Run from the repository root in the worktree, every command through `mise x --`.

- `mise x -- ./gradlew checkAdrs checkUpstreamRecords checkQodanaProfile checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain --rerun-tasks`: BUILD SUCCESSFUL (35 tasks executed), on `d2ccd56c`.
- `mise x -- bash scripts/test-doctor.sh`: 478 passed, 0 failed, on `d2ccd56c` (the script changed only in its header comment in `3307567c`).
- `mise x -- bash scripts/test-qodana.sh`: 30 passed, 0 failed, on `d2ccd56c`.
- `mise x -- scripts/lint.sh` (all 14 steps): 14 passed, 0 failed, on `d2ccd56c`.
- Governed-diff guard `git diff -U0 827f9df1 -- renovate.json5 qodana.yaml scripts/doctor.sh` filtered for non-comment, non-string lines: no output, so every changed line is a comment or string line.
- The grep gates of Tasks 1, 2 and 3 (verify blocks): all pass on the final content.
- `scripts/qodana.sh` does not apply: no Kotlin or Gradle file changed.
- `./gradlew :koverVerify` and module `check` do not apply: no module source changed.

## Known Stubs

None.

## Threat Flags

None. Only comments and pull-request note strings changed in the governed files.

## Self-Check: PASSED

- FOUND: docs/adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md
- FOUND: .planning/todos/completed/2026-12-16-state-the-one-run-reports-every-check-rule-in-adr-0034.md
- FOUND: .planning/todos/completed/2026-12-16-give-the-tooling-page-rules-without-an-owner-an-owner.md
- FOUND: .planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md (still open)
- FOUND commits: 3307567c, 19dfe163, d2ccd56c
