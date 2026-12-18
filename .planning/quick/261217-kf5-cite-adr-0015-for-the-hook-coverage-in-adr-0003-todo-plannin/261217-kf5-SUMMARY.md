---
phase: quick-261217-kf5
plan: 01
subsystem: docs
tags: [adr, adr-0029, governance, hooks]
requires:
  - phase: ADR-0029
    provides: the review question applied to ADR-0003
  - phase: ADR-0015
    provides: the owner of the hook coverage that ADR-0003 now cites
provides:
  - ADR-0003 with one Reasons sentence on the ask rules and hooks that cites ADR-0015 for which changes they catch and miss
  - the first Consequences bullet of ADR-0003 without the change the ask rules miss
  - the todo closed with an Outcome note
affects: [docs/adr/0003-governance-gate-trust-boundary.md]
actuals:
  tokens: 1500
  tasks: 2
  commits: 1
plan_head_before: 827f9df10e1ebaa86411f36bc9fa58e0f0c709a9
plan_head_after: 9a6e4eb626d6627443e989cf2ff20221948ad913
tech-stack:
  added: []
  patterns: [one owner per rule, reason citations through the owner's existing link]
key-files:
  created:
    - .planning/todos/completed/2026-12-16-cite-adr-0015-for-the-hook-coverage-in-adr-0003.md
  modified:
    - docs/adr/0003-governance-gate-trust-boundary.md
key-decisions:
  - "ADR-0003 keeps why the residual is acceptable and leaves the hook coverage to ADR-0015 (D-A, D-B)"
requirements-completed: []
duration: 15min
completed: 2026-12-17
status: complete
---

# Phase quick-261217-kf5 Plan 01: Cite ADR-0015 for the hook coverage in ADR-0003 Summary

**ADR-0003 states why the residual is acceptable in one sentence and cites ADR-0015 for which changes the ask rules and
hooks catch and miss, so a change of that coverage amends ADR-0015 alone.**

## Decisions

- **D-A (the Reasons bullet).** The second Reasons bullet is the one sentence of the plan: the ask rules and the
  governance hooks of ADR-0015 ask the author to confirm agent changes to governed paths, the gate included (AIDEV-08),
  which makes an unconfirmed change to the gate unlikely; ADR-0015 states which changes they catch and which they miss.
  The existing Markdown link to ADR-0015 stays as the citation. Every fact removed is stated in ADR-0015 (The hooks,
  Coverage, Residual risks, which has "a guard rail, not a security boundary" at line 226).
- **D-B (the Consequences bullet).** The clause after "edits the gate itself," is now "even one the author confirmed".
  Lines 84-85 of the bullet are untouched, and so is its point: `governance-success` does not stop an agent change that
  edits the gate, and the maintainer's diff review covers that case.
- **D-C (date and note).** The front matter date is 2026-12-17, and one update note of quick task 261217-kf5 follows the
  note of 261216-k90 in More Information. It cites ADR-0015 and ADR-0029 by plain-text ID. `decision-makers` and every
  other line are unchanged; the strip-diff against 714f74af confirms it.
- **D-D (scope and closing).** One code commit, 9a6e4eb6, holds the ADR edit and the todo move
  (`pending/` to `completed/`, with an Outcome section). ADR-0015, ADR-0004, `.planning/STATE.md` and every other file
  are unchanged. This SUMMARY stays uncommitted.

## ADR-0029 review

**ADR-0003.** Purpose: the governance gate runs from the pull request's own tree, and that residual is accepted for a
one-maintainer repository.

1. One purpose and one reason to change: yes. After the three moves of the batch (ADR-0037 for the ruleset settings,
   ADR-0041 for the governed-list scope, ADR-0015 for the hook coverage), what is left changes only when the trigger, the
   checkout or the acceptance of the residual changes.
2. Every rule written only here: yes. I read the whole ADR. The ruleset settings are left to ADR-0037, the governed-list
   scope to ADR-0041 and the hook coverage to ADR-0015. The Context bullet that every file of the gate is governed stays
   as the premise of the own-tree argument, as the k90 review found. The first Consequences bullet no longer names a
   change the ask rules miss (D-B).
3. Every link points to the owner of something it uses: yes. The one Markdown link goes to ADR-0015, the owner of the
   hooks the second reason uses. ADR-0001, ADR-0037 and ADR-0041 are cited by plain-text ID. ADR-0015 links back to
   ADR-0003 (line 143); both are records, so links out of them cite reasons (ADR-0029 rule 4).

Findings: no "no" beyond the two places of D-A and D-B, so no stop-and-report condition arose.

## Citations of the replaced text

Citations of ADR-0003 outside the planning history (`git grep` of the plan, run on the final commit), kept where they
concern the hooks, the ask rules, a confirmation or the maintainer's review. None cites the text that D-A and D-B remove.

| File:line                                                             | Cites                                                                                       | Still holds                                                              |
| --------------------------------------------------------------------- | ------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------ |
| `docs/adr/0004-gsd-configuration.md:161`                              | the maintainer reviews the diff of every pull request                                       | Yes, ADR-0003 keeps the first Reasons bullet and the Consequences        |
| `docs/adr/0004-gsd-configuration.md:122`                              | the gate runs from the pull request's own tree, the maintainer's reading is the control     | Yes, the Decision Outcome and the Consequences state it                  |
| `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:143`      | ADR-0003 does not require the gate to be self-contained                                     | Yes, the own-tree argument is unchanged                                  |
| `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:194`      | `governance-success` and the maintainer's review stay the control, as ADR-0003 records      | Yes, ADR-0003 still records both                                         |
| `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:197`      | `governance-success` requires the `governance-approved` label (ADR-0001, ADR-0003)          | Yes, the Consequences still say the gate catches unlabelled changes      |
| `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:226`      | the hooks are a guard rail, not a security boundary                                         | Yes, it is ADR-0015's own statement                                      |
| `docs/adr/0016-ci-dependency-downloads.md:189`                        | a governed path needs the `governance-approved` label (ADR-0003, ADR-0015)                  | Yes, ADR-0003 still records the gate and cites ADR-0015                  |
| `.claude/skills/reconcile-knowledge/SKILL.md:93`                      | a governed path follows ADR-0003 and ADR-0015                                               | Yes, ADR-0003 holds the gate and links ADR-0015 for the hooks            |
| `.planning/STATE.md:165`                                              | links this todo at its pending path                                                         | No, the path moved; the batch completion updates STATE.md (see notes)    |

## Deviations from Plan

None - plan executed exactly as written.

Three rows go beyond the plan's citation list, found by the `git grep` of Task 2, and all hold: ADR-0004:122,
ADR-0016:189 and line 93 of the reconcile-knowledge skill.

## Notes for the orchestrator

- `.planning/STATE.md:165` lists this todo at its pending path `.planning/todos/pending/2026-12-16-cite-adr-0015-for-the-hook-coverage-in-adr-0003.md`.
  I did not touch STATE.md; the batch completion updates it.
- No sibling item touches ADR-0003, ADR-0015 or this todo (the scope diff against the batch branch holds only the three
  plan files).
- No governed path changed: `docs/adr/**` and `.planning/todos/**` are outside `governance/governed-paths.txt`, so no
  governance label is involved.
- The branch `gsd/phase-4-adr-0029-batch-5` exists in this repository, so the scope gate used its merge base.
- The commit used the trailer `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`, as the plan and the batch
  context require.

## Verification

- Task 1 gate (`/private/tmp/claude-501/-Users-afanasyev-Development-axon5-dcb-courses/4869e5f8-6bcc-481f-b6c0-b7049ad8fd53/scratchpad/kf5-v1.sh`, run with bash): the strip-diff against 714f74af, the D-A, D-B and D-C
  texts, the date, the todo move, the HEAD paths and the clean tree all passed; `checkAdrs spotlessCheck` ended
  BUILD SUCCESSFUL with an empty `build/reports/governance/adrs.txt`; `scripts/lint.sh editorconfig reuse typos vale
  latin-script link-cycles eol`: 7 passed, 0 failed, 0 skipped.
- The pre-commit hook (format, gitleaks, reuse, typos, vale, editorconfig) passed on the commit.
- Task 2 gate (`kf5-v2.sh`, bash, in the same scratchpad): the SUMMARY sections and `status: complete`, the scope diff
  against the merge base with `gsd/phase-4-adr-0029-batch-5` (only ADR-0003 and the two todo paths) and the clean tree
  passed; `checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` ended
  BUILD SUCCESSFUL (tasks up to date or from the build cache, as no Kotlin changed) with an empty adrs report; the full
  `scripts/lint.sh`: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial. A first run was terminated by the usage
  limit before it finished and was rerun in full the next day on the same commit.
- Qodana did not run (no Kotlin or Gradle file changed); `scripts/adr/shape-check.sh` does not apply.
