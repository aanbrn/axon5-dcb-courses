---
phase: quick-261214-ssv
plan: 01
subsystem: docs-and-lint
tags: [adr-0029, link-cycles, lint, coupling, cohesion, audit]
requires: []
provides:
  - "ADR-0029: low coupling and high cohesion for every repository artifact"
  - "The link-cycles step of scripts/lint.sh, with fixture tests"
  - "An audit of 43 artifacts against ADR-0029 with 12 follow-up todos"
affects:
  - scripts/lint.sh
  - scripts/test-lint.sh
  - docs/tooling.md
  - .claude/CLAUDE.md
tech-stack:
  added: []
  patterns: ["Tarjan strongly connected components in POSIX awk", "record class as a fixed list in the lint step"]
key-files:
  created:
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  modified:
    - scripts/lint.sh
    - scripts/test-lint.sh
    - docs/tooling.md
    - .claude/CLAUDE.md
    - docs/templates/adr.md
    - docs/templates/doc-page.md
decisions:
  - "Alternative C of ADR-0029: the step reads every tracked Markdown file, and the links out of a fixed record class are not read"
  - "Each of the 28 cuts keeps the link that uses what the other artifact owns and drops the link that only mentions it"
metrics:
  commits: 3
  plan_head_before: c40670581a4017f77debcc6c4921c3107fee531a
  plan_head_after: 3b95beb8d83f9cc00b977aae53f1f082896f3836
  todos_filed: 12
  verdicts: 43
status: complete
actuals:
  tokens: 30700
  tasks: 3
  commits: 3
commits: 3
plan_head_before: c40670581a4017f77debcc6c4921c3107fee531a
plan_head_after: 3b95beb8d83f9cc00b977aae53f1f082896f3836
completed: 2026-12-14
---

# Phase quick-261214-ssv Plan 01: ADR-0029 on low coupling and high cohesion Summary

ADR-0029 and its `link-cycles` lint step, which found and now blocks a 13-artifact link cycle, plus an audit of 43
artifacts that filed 12 follow-up todos.

## What was built

- **Task 1** (commit `50572ecb`): the `link-cycles` step in `scripts/lint.sh` (tracked Markdown files, three link forms,
  a skill directory as one artifact, Tarjan components in POSIX awk, a deterministic report), its fixture tests in
  `scripts/test-lint.sh`, its documentation in `docs/tooling.md`, and the cuts that break the cycle.
- **Task 2** (commit `80171ad6`): `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md`, one Working
  Rules line in `.claude/CLAUDE.md`, and one pointer sentence each in `docs/tooling.md` (two places),
  `docs/templates/adr.md` and `docs/templates/doc-page.md`.
- **Task 3** (commit `3b95beb8`): the audit, 12 new pending todos, the outcome and the audit verdicts in the completed
  source todo, the `context_window` step in the plan-phase-4 todo, and the refreshed Pending Todos of `.planning/STATE.md`.

## The cycle and its cuts

The first run of the step on the real tree reported one cycle of 13 artifacts: `.claude/CLAUDE.md`, the skills
`dependency-conflict-resolver`, `dynamic-consistency-boundaries`, `orchestrate-gsd`, `reconcile-knowledge`,
`spring-context-di-reasoning`, `upstream-contribution` and `verify-touched-modules`, `.planning/PROJECT.md`,
`.planning/codebase/STACK.md`, `config/vale/README.md`, `docs/templates/upstream-record.md` and `docs/tooling.md`. This
matches the plan's prediction. After the cuts the step prints `link-cycles: 111 links between 67 artifacts, no cycle`.

Cuts, each by the rule "keep the link that uses what the other artifact owns, drop the one that only mentions it" (a
link in a file that GSD regenerates is cut on the other side):

- `.claude/CLAUDE.md`: the Shell tests link in the Build Rules bullet, the skill clause of the Working Rules intro and of
  the Shipping bullet.
- `docs/tooling.md`: Which Claude model (review briefs), Knowledge reconciliation (two sentences), the Technology Stack
  source list (so the regenerated `.planning/codebase/STACK.md` stays untouched), the tracked Claude Code files list
  (merged into one project skills bullet), "Adding a project skill" and the Upstream pull request review sentence.
- `.claude/skills/reconcile-knowledge/SKILL.md` route c, `.claude/skills/verify-touched-modules/SKILL.md` example list,
  `.claude/skills/dynamic-consistency-boundaries/README.md` (approval line, marketplace sentence, Renovate sentence),
  `config/vale/README.md`, `docs/templates/upstream-record.md` (the pin sentence) and `.planning/PROJECT.md` line 128.

`.planning/REQUIREMENTS.md` and `.planning/codebase/` are unchanged, and so is `.planning/config.json`.

## Mutation proof and portability

- Appending `` See also `docs/tooling.md`. `` to `docs/templates/upstream-record.md` made the step exit 1 and print the
  cycle of 2 artifacts with `docs/templates/upstream-record.md:138` and `docs/tooling.md:1080`. After
  `git checkout -- docs/templates/upstream-record.md` the step printed no cycle and the tree was clean.
- The pre-fix report was byte-identical under BSD awk (macOS), mawk (Ubuntu 24.04 default) and gawk 5.2.1 (Docker
  `ubuntu:24.04`). This covers the portability risk of the step. `scripts/test-lint.sh` itself was run on macOS only, and
  runs on the ubuntu runner in the CI `shell-tests` step.

## Audit

The Audit verdicts list sits in the completed source todo
`.planning/todos/completed/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md`, one line per artifact, and is
not repeated here.

- Verdicts: 43 (9 skills, 28 ADRs, 5 templates, `docs/tooling.md`).
- Todos filed: 12. Five are for skills (`upstream-contribution`, `reconcile-knowledge`, `dependency-conflict-resolver`,
  `spring-context-di-reasoning`, `spike-findings`), four for ADRs (0004, 0013, 0014, 0018), two for the upstream issue
  and record templates and one for `docs/tooling.md`. `writing-for-readers` keeps its existing todo, so 13 verdicts name a
  todo and 30 say `no violation found`.
- Read in full: 11 verdicts (5 skills, ADR-0028, the 5 templates).
- Read at partial depth, headings and named lines: 32 verdicts (4 skills, 27 ADRs, `docs/tooling.md`). Each states the
  ranges. A `no violation found` at this depth covers those lines only. The orchestrator's own audit replaces the
  partial-depth ADR verdicts, as its notes say.
  ADR-0011 is a boundary case: the compose runtime and `doctor` are judged one purpose, and the verdict says so.
- No model verdict on clarity is given for ADR-0029; the author alone confirms it at the pull request.

## Verification

Each command ran on the committed tree. The tree after `3b95beb8` equals the tree the commands ran on, so every command
below ran on `3b95beb8` unless noted.

| Command | Result | Commit |
| --- | --- | --- |
| `mise x -- scripts/lint.sh` (all 14 steps) | 14 passed, 0 failed, 0 skipped. `zizmor` ran online (6 s), `compose` ran its config check (0 s), `shell-tests` 313 s with 70 passed, 0 failed. | `3b95beb8` |
| `mise x -- scripts/lint.sh link-cycles` | pass, no cycle | `3b95beb8` |
| `mise x -- bash scripts/test-lint.sh` | 380 passed, 0 failed (last run after the Task 1 shellcheck fix) | `50572ecb` |
| `mise x -- ./gradlew spotlessApply checkToolingInventory spotlessCheck --console=plain` | BUILD SUCCESSFUL | `50572ecb` |
| `mise x -- ./gradlew spotlessApply checkAdrs checkToolingInventory spotlessCheck --console=plain` | BUILD SUCCESSFUL | `80171ad6` |
| Task 1 verify greps (`--list`, `Fourteen, in this order`, record class entry, `git diff --quiet 6699acdc -- .planning/REQUIREMENTS.md .planning/codebase/`) | all passed | `50572ecb` |
| Task 2 verify greps (ADR-0029 pointers, one `### Confirmation`, record class mentions) | all passed | `80171ad6` |
| Task 3 verify block (verdict coverage of 43 artifacts, each new todo cites ADR-0029, is named by a verdict line and sits in STATE.md, STATE.md equals `init.todos`, `git diff --quiet 6699acdc -- .planning/config.json`) | passed (`VERIFY3-OK`, 42 audited directories and files plus `docs/tooling.md`, 12 added todos) | `3b95beb8` |
| lefthook pre-commit hook (format, gitleaks, reuse, typos, vale, shellcheck, editorconfig) | passed on all three commits | each |

`scripts/qodana.sh` was not run: no Kotlin or Gradle source changed.

## Deviations from Plan

None. The plan was executed as written. The one fix, an SC2016 shellcheck finding in the new fixture lines of
`scripts/test-lint.sh` (backticks inside single quotes), was part of Task 1 and was solved by a `BT` variable.

## Auth gates

None.

## Known Stubs

None.

## Threat Flags

None. `scripts/lint.sh` is a governed path, so the pull request needs the `governance-approved` label (T-ssv-02). It was
edited with the file tools only. `.planning/config.json` is unchanged (T-ssv-06).

## Self-Check: PASSED

- `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md`: found.
- `.planning/todos/completed/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md`: found.
- 12 new files `.planning/todos/pending/2026-12-14-make-*-follow-adr-0029.md`: found.
- Commits `50572ecb`, `80171ad6` and `3b95beb8`: found in the history of `HEAD`.
