---
phase: quick-261216-doa
plan: 01
subsystem: docs
tags: [adr, adr-0029, lint, workflow-permissions, zizmor]

requires:
  - phase: quick-261210-jq8
    provides: the lint decision of the amendment of 2026-12-10 that moves here
provides:
  - ADR-0036, the one owner of the decision that the lint checks run through one script locally and in the CI lint job
  - ADR-0001 narrowed to token permissions, required contexts and the zizmor-step token rule
affects: [docs/tooling.md, scripts/lint.sh, .github/workflows/ci.yml, ADR-0037 (quick task 261216-dob)]

actuals:
  tokens: 3500
  tasks: 3
  commits: 3
plan_head_before: bfa064355c10ea14c129ac79791f951b25cdc6d4
plan_head_after: 5f9d5ebc71a36835c8d942052126c79a07d1a0e5

tech-stack:
  added: []
  patterns: [partial supersession as prose in More Information and an update note, one-way plain-text citation of the owner]

key-files:
  created:
    - docs/adr/0036-one-lint-script-for-local-and-ci-runs.md
  modified:
    - docs/adr/0001-workflow-permissions-and-required-checks.md
    - .planning/todos/completed/2026-12-14-make-adr-0001-follow-adr-0029.md

key-decisions:
  - "ADR-0036 owns the two-step lint job and states no fallback check, flag or workflow-step command; it links the section Lint of docs/tooling.md for them"
  - "ADR-0001 keeps the token paragraph, labelled amendment of 2026-12-10, and cites ADR-0036 and ADR-0037 as plain-text IDs so the link graph stays one-way"

requirements-completed: []

duration: 40min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-doa Plan 01: Make ADR-0001 follow ADR-0029 Summary

**ADR-0036 now owns the one-script lint decision (local run and CI `lint` job, two workflow steps), and ADR-0001 keeps only
token permissions, the two required contexts and the rule that the job token reaches the zizmor step alone.**

## Performance

- **Duration:** about 40 min
- **Tasks:** 3
- **Files modified:** 4 (ADR-0036 created, ADR-0001 edited, the todo moved and extended, this SUMMARY)

## Accomplishments

- ADR-0036 states the lint decision once, in its current form, with only the decision and its reason, and cites the
  section Lint of `docs/tooling.md` for the fallbacks and invocations.
- ADR-0001 lost the rest of the amendment of 2026-12-10, the consequence on adding a lint check and the update note of
  2026-12-10; it gained a dated update note and a citation of ADR-0036.
- The ruleset consequence of ADR-0001 is one sentence that cites ADR-0037 instead of restating ADR-0003.
- The todo is closed in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: move the lint decision, ADR-0036 and ADR-0001** - `38b5d5a0` (docs)
2. **Task 2: cite the owner of the main ruleset settings** - `d1c4f040` (docs)
3. **Task 3: close the todo with an Outcome note** - `5f9d5ebc` (docs)

This SUMMARY is left uncommitted for the orchestrator.

## Moved rules

| Base lines (639cfc95) | Content                                                                                       | Destination                                                                                  | Form                              |
| --------------------- | --------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- | --------------------------------- |
| 1-41                  | front matter, Context, Considered Options, three Decision Outcome bullets                     | stays                                                                                        | only the `date` line changed      |
| 42-44                 | the lint job runs the script in CI mode, developers run it before a push, the push of 2026-11-24 | ADR-0036 Context and Decision Outcome                                                        | restated in current form          |
| 45-47                 | the job never skips; a local run skips three named checks                                     | ADR-0036 states that the job skips nothing and a local run may fall back; names and conditions are cited from `docs/tooling.md` (Lint) | decision kept, details cited      |
| 47-48                 | the job installs exactly the script's tools; the test fails on drift                          | ADR-0036 Decision Outcome and Confirmation                                                   | restated in current form          |
| 48-49                 | the script is a governed path (ADR-0015)                                                      | ADR-0036 Consequences                                                                        | linked ADR-0015                   |
| 49-52                 | token only in the zizmor step; second step without a token; the test proves the cover         | token rule stays in ADR-0001; two-step shape in ADR-0036; commands cited from `docs/tooling.md` | split by owner                    |
| 52-53                 | two steps replace eleven                                                                      | ADR-0036 Consequences                                                                        | restated                          |
| 55-67                 | amendment of 2026-12-15                                                                       | stays                                                                                        | unchanged                         |
| 69-81                 | the five first Consequences, ADR-0003 residual link included                                  | stay                                                                                         | unchanged                         |
| 82-86                 | the ruleset bullet restating ADR-0003                                                         | one sentence citing ADR-0037                                                                 | replaced by a plain-text citation |
| 87-89                 | how to add a lint check                                                                       | ADR-0036 Consequences                                                                        | moved                             |
| 93-94                 | update note of 2026-12-02                                                                     | stays                                                                                        | unchanged                         |
| 95-96                 | update note of 2026-12-10                                                                     | dropped; ADR-0036 More Information names the origin                                          | dropped                           |
| 97-99                 | update note of 2026-12-15                                                                     | stays                                                                                        | unchanged                         |

## Places that cite ADR-0001 for a moved rule

Result of `git grep -n -F -e 'ADR-0001' -e '0001-workflow-permissions'` on the final tree, outside ADR-0001. None of
these files was edited (D-06).

Cite the moved lint decision (new owner ADR-0036):

| Place                                                      | Rule it cites                                               | Pending todo that repoints it                                                                 |
| ---------------------------------------------------------- | ----------------------------------------------------------- | --------------------------------------------------------------------------------------------- |
| `docs/tooling.md:324`                                      | `scripts/lint.sh` holds every check of the CI Lint job (ADR-0001) | `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` exists, but covers only the Shell tests bullet of the Lint section; see the notes below |
| `scripts/lint.sh:3`                                        | the checks of the CI Lint job (ADR-0001, amendment of 2026-12-10) | none; governed path                                                                           |
| `docs/adr/0019-prose-linting-and-spell-checking.md:113`    | the `typos` and `vale` steps run by the Lint job (ADR-0001, amendment of 2026-12-10) | none; a record, cites a reason and keeps it                       |

Cite the moved ruleset settings (new owner ADR-0037): none outside ADR-0001. `docs/adr/0003-governance-gate-trust-boundary.md:93`
cites ADR-0001 for the consequence that the contexts bind administrators; that consequence still sits in ADR-0001, now as a
one-sentence citation of ADR-0037, so ADR-0003 and ADR-0001 cite each other as records, which the link check does not read.

Restate the moved lint decision without citing ADR-0001:

- `docs/tooling.md:324-326` and `docs/tooling.md:343-353` (fallbacks, `--ci`, the two invocations, the token).
- `scripts/lint.sh:3-4` and `scripts/lint.sh:11-13` (the two steps and the token).
- The comment above the two lint steps in `.github/workflows/ci.yml:476-480`.

Cite rules that stay in ADR-0001 (no change needed): `.github/workflows/ci.yml:5,202`,
`.github/workflows/gradle-wrapper-validation.yml:12`, `scripts/ci/functional-test-inputs.sh:10`,
`docs/tooling.md:1242,1254`, `.planning/PROJECT.md:148`, `docs/adr/0002-codeql-kotlin-analysis.md:41`,
`docs/adr/0003-governance-gate-trust-boundary.md:93,110`, `docs/adr/0004-gsd-configuration.md:121`,
`docs/adr/0010-test-levels-as-jvm-test-suites.md:152`, `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:196`,
`docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:37,376`.

Mentions that are no rule citation: `.planning/codebase/STRUCTURE.md:32`, `.planning/ROADMAP.md:152`,
`.planning/STATE.md:154,431`, `.planning/RETROSPECTIVE.md:122`, `.planning/v1-phase-02-MILESTONE-AUDIT.md:21`, the fixture
strings in `AdrCheckFunctionalTest.kt` and `scripts/test-lint.sh:1431`. `docs/adr/0036-one-lint-script-for-local-and-ci-runs.md`
cites ADR-0001 for the token rule, which stays there.

Planning-history records keep their citations (ADR-0029, Rule 4): 62 files cite ADR-0001, among them `.planning/quick/` 38,
`.planning/phases/` 18, `.planning/todos/` 3, `.planning/quick-batches/` 2 and `.planning/debug/` 1. This count includes this
item's own plan and the closed todo.

## ADR-0029 review

The review gives findings only. It does not say whether a text is clear; the author alone decides that.

**ADR-0036.** Purpose: it decides that the lint checks run through one script locally and in the CI `lint` job, in two
workflow steps.

1. One purpose, one reason to change: yes. It changes when the lint job's shape changes.
2. Every rule written only here, copied from no owner and copied by no other artifact: no. The section Lint of
   `docs/tooling.md`, the header of `scripts/lint.sh` and the comment above the lint steps in `ci.yml` restate the
   decision. This item may not edit them (D-06), so it is a finding for the tooling-page todo and a later labelled change.
   Inside ADR-0036 nothing is copied from an owner: the token rule is cited from ADR-0001.
3. Every link points to the owner of something it uses, none back: yes. It links ADR-0001 (token rule), ADR-0015 (governed
   path) and the section Lint of the tooling page (fallbacks and invocations); ADR-0001 cites ADR-0036 by plain-text ID.

**ADR-0001 as changed.** Purpose: it decides the workflow token permissions and the two required status contexts.

1. One purpose, one reason to change: no. Its amendment of 2026-12-15 adds workflow hardening rules (zizmor personas,
   `concurrency` groups, read-only reporting jobs, escaped log text) that change with the workflow hardening practice, not
   with permissions or contexts. Proposal: move the amendment of 2026-12-15 to an ADR of its own on workflow hardening.
2. Every rule written only here: no. The section Lint of the tooling page restates the token rule of the zizmor step, and
   ADR-0003 restates that the contexts bind administrators. Proposal: repoint both in their own todos.
3. Every link points to the owner of something it uses, none back: yes. The one remaining link, ADR-0003, points to the
   owner of the accepted governance-gate residual. ADR-0036 and ADR-0037 are plain-text citations of owners.

## Notes for the orchestrator

- **ADR-0037 citation.** ADR-0001 cites ADR-0037 as a plain-text ID, in the ruleset consequence and in the update note.
  If quick task 261216-dob does not land ADR-0037 as the owner of the no-bypass setting, replace the ID in both places with
  "ADR-0003, amendment of 2026-12-02". The two items share no file, so merge order does not matter for `checkAdrs`.
- **STATE.md.** Close the todo line 154 (`Make ADR-0001 follow ADR-0029`) and add the quick task to the table. This item
  did not touch STATE.md.
- **Governed lines to repoint in a later labelled change:** the header of `scripts/lint.sh` (lines 3-4 and 11-13) and the
  comment above the lint steps in `.github/workflows/ci.yml` (lines 476-480).
- **Finding outside this item.** The pending todo `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` covers only the Shell
  tests bullet of the Lint section. The decision text of the Lint section (`docs/tooling.md:324-353`: the ADR-0001 citation,
  the fallback list, the two invocations, the token) is not on it. It needs a line there, or a todo of its own.
- **Commits.** Three commits on branch `worktree-agent-a948b7633b7138533`, base `bfa06435`. The vale warning that appeared
  in the first Task 1 commit hook (a "will" in ADR-0036) was fixed by amending that unpushed commit before the final gates.

## Deviations from Plan

None - plan executed exactly as written. The SUMMARY and the todo were committed as the constraints of the dispatch ask:
the todo move is in `5f9d5ebc`, the SUMMARY stays uncommitted.

## Verification

All commands ran from the worktree root. Results are on the final commit `5f9d5ebc71a36835c8d942052126c79a07d1a0e5`.

- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL` (also on `38b5d5a0` and `d1c4f040`).
- `mise x -- scripts/lint.sh`: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial` (no local fallback), on
  `5f9d5ebc`.
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles`: 5 of 5 passed, `link-cycles` reports no
  cycle, on `38b5d5a0` and `d1c4f040`.
- Task 1 loops: moved-terms 0 (4 at base), restated-details 0 (5 at base), `ADR-0036` in ADR-0001 2, ADR-0001 link in
  ADR-0036 2, `261210-jq8` in ADR-0036 2, `^amendment of` in ADR-0036 0, `job token` in ADR-0001 Decision Outcome 1,
  `Amendment of 2026-12-15` 1, both dates 1, kept-text guards 0 and 0.
- Task 2 checks: `ADR-0037` in ADR-0001 2, `editing the ruleset` 0, `repair` 0, ADR-0003 link 1, `bypass actor` in
  Consequences 1, `ADR-0037` in the update note 1, kept-text guards 0 and 0.
- Task 3 checks: todo moved, Outcome names `261216-doa` and `ADR-0036`, no diff of `docs/tooling.md`, `scripts/` or
  `.github/` against `639cfc95`, no committed file outside the planned set.
- No Kotlin or Gradle file changed, so Qodana did not run.
- Commits measured from the ledger: `git rev-list --count bfa06435..HEAD` = 3.

## Self-Check: PASSED

- FOUND: `docs/adr/0036-one-lint-script-for-local-and-ci-runs.md`
- FOUND: `.planning/todos/completed/2026-12-14-make-adr-0001-follow-adr-0029.md`
- FOUND: `38b5d5a0`, `d1c4f040`, `5f9d5ebc` in the history of HEAD
