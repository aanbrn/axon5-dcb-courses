---
phase: quick-261216-k8z
plan: 01
subsystem: docs
tags: [adr, adr-0029, workflow-hardening, zizmor]

requires:
  - phase: quick-261215-i6k
    provides: the amendment of 2026-12-15 of ADR-0001 that moves here
  - phase: quick-261216-doa
    provides: ADR-0001 narrowed once already, and the review that found this split
provides:
  - ADR-0040, the one owner of the workflow hardening rules beyond the token grants of a job
  - ADR-0001 narrowed to token permissions, required contexts and the zizmor-step token rule
affects: [docs/tooling.md, .planning/codebase/CONVENTIONS.md, ADR-0031, ADR-0033]

actuals:
  tokens: 4200
  tasks: 2
  commits: 2
plan_head_before: 1d7cb5d308e54b5ca48b8123a3ff40e2cfb2736c
plan_head_after: 62ea5fa46f06d06fc86e8980bc24cfe0a3a040c2

tech-stack:
  added: []
  patterns: [partial supersession as prose in More Information and an update note, one-way plain-text citation of the owner]

key-files:
  created:
    - docs/adr/0040-workflow-hardening-rules.md
  modified:
    - docs/adr/0001-workflow-permissions-and-required-checks.md
    - .planning/todos/completed/2026-12-16-split-the-workflow-hardening-amendment-out-of-adr-0001.md

key-decisions:
  - "ADR-0040 restates the amendment of 2026-12-15 in its current form with five rules and adds, drops and widens none"
  - "ADR-0001 cites ADR-0040 as a plain-text ID in a dated update note only, so the link graph stays one-way"

requirements-completed: []

duration: 35min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-k8z Plan 01: Split the workflow hardening amendment out of ADR-0001 Summary

**ADR-0040 now owns the workflow hardening rules (zizmor personas, permission comments, concurrency groups, reporting
jobs, event values through `env`, escaped log text), and ADR-0001 keeps only token permissions, the two required contexts
and the rule that the job token reaches the zizmor step alone.**

## Performance

- **Duration:** about 35 min
- **Tasks:** 2
- **Files modified:** 4 (ADR-0040 created, ADR-0001 edited, the todo moved and extended, this SUMMARY)

## Accomplishments

- ADR-0040 states the five rules once as a decision, with the three weighed options, Consequences, Confirmation (what is
  automated, what is a review duty, and that no check runs the pedantic or auditor persona) and the measurement of
  2026-12-16 (pedantic persona clean; six `secrets-outside-env` findings from the auditor persona, five in `ci.yml` and one in
  `settings-drift.yml`).
- ADR-0001 lost the amendment of 2026-12-15 and its update note and gained one dated update note that cites ADR-0040 as a
  plain-text ID. No other line changed against `f256b067`.
- The todo is closed in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: move the hardening rules, ADR-0040 and ADR-0001** - `d62ca921` (docs)
2. **Task 2: close the todo with an Outcome note** - `62ea5fa4` (docs)

This SUMMARY is left uncommitted for the orchestrator.

## Moved rules

| Base lines (f256b067) | Content                                                                                           | Destination                                                                                 | Form                                  |
| --------------------- | ------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------- | ------------------------------------- |
| 1-40                  | front matter, Context, Considered Options, the three Decision Outcome bullets                     | stays                                                                                       | unchanged (the `date` was already the execution day) |
| 42-44                 | amendment of 2026-12-10: the job token reaches the zizmor step alone, ADR-0036 cited               | stays                                                                                       | unchanged                             |
| 45-58                 | the blank line and the amendment of 2026-12-15                                                    | ADR-0040 Decision Outcome (five rules), Confirmation (how each is checked), More Information (origin) | restated in current form; the closing sentence on adding rules dropped as amendment history |
| 60-73                 | Consequences, ADR-0003 residual and ADR-0037 bullet included                                      | stay                                                                                        | unchanged                             |
| 77-78                 | update note of 2026-12-02                                                                         | stays                                                                                       | unchanged                             |
| 79-81                 | update note of 2026-12-15                                                                         | dropped; ADR-0040 More Information names the origin                                         | dropped                               |
| 82-86                 | update note of 2026-12-16 (261216-doa)                                                            | stays                                                                                       | unchanged                             |
| new                   | update note of 261216-k8z                                                                         | ADR-0001, last bullet of More Information                                                   | added, cites ADR-0040 by plain-text ID |

## Places that cite ADR-0001 for a hardening rule

Result of `git grep -n -F -e 'ADR-0001' -e '0001-workflow-permissions'` and of a search for the moved rules, on the final
tree (`62ea5fa4`), outside ADR-0001 and ADR-0040. None of these files was edited (D-04).

Cite ADR-0001 for a moved hardening rule, ordinary artifacts: none. No workflow, script, page or skill names ADR-0001 as
the owner of a persona, permission-comment, concurrency, reporting-job, `env` or log-text rule, so no pending todo has a
citation to repoint (pending todo for each: none).

Cite ADR-0001 for a moved hardening rule, records (keep their citations, ADR-0029 Rule 4): `.planning/RETROSPECTIVE.md:121-123`
("hardened workflows behind aggregator jobs ... Owners: ... ADR-0001"; the owner list is the retrospective's record of
what routed where), and the planning history below.

Cite ADR-0001 for a hardening rule that stays: `docs/tooling.md:1242` (an action pinned by commit SHA with a version
comment). It stays only until the finding of the ADR-0029 review below is acted on.

Restate a moved rule without citing ADR-0001:

- `.planning/codebase/CONVENTIONS.md:475-477` (the workflow only wires `env:` values into a tested script). It is the source
  of the generated Conventions section of `.claude/CLAUDE.md`, so the copy exists twice. Pending todos:
  `2026-12-14-make-the-codebase-map-follow-adr-0029.md` and `2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md`.
- `docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md:46` (the advisory job has read-only permissions,
  posts no comment, and record text is escaped so it cannot inject a workflow command). It is a record and the shape of
  the advisory job is its own decision. Pending todo: none.
- `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:40,110-112` (the stop-commands form, see the notes).
  Pending todo: none.

Comments that apply a moved rule to their own lines (a comment owns a fact about its block, ADR-0029; no change):
`scripts/doctor.sh:1009-1010`, `scripts/upstream/changed-dependencies.sh:24`, `scripts/ci/retry-on-rate-limit.sh:28`,
`scripts/ci/wait-for-wrapper-validation.sh:31`, `scripts/ci/functional-test-inputs.sh:49` and
`.github/workflows/scorecard.yml:22` (concurrency group).

Cite rules that stay in ADR-0001 (contexts, permissions; no change needed): `.github/workflows/ci.yml:5,202`,
`.github/workflows/gradle-wrapper-validation.yml:12`, `scripts/ci/functional-test-inputs.sh:10`, `docs/tooling.md:1254`,
`.planning/PROJECT.md:148`, `docs/adr/0002-codeql-kotlin-analysis.md:41`,
`docs/adr/0003-governance-gate-trust-boundary.md:84`, `docs/adr/0004-gsd-configuration.md:121`,
`docs/adr/0010-test-levels-as-jvm-test-suites.md:152`, `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:196`,
`docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:37,376`, `docs/adr/0036-one-lint-script-for-local-and-ci-runs.md:19,27,48,102`,
`docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md:61`.

Mentions that are no rule citation: `.planning/codebase/STRUCTURE.md:32`, `.planning/ROADMAP.md:152`,
`.planning/STATE.md:183,430,444`, `.planning/v1-phase-02-MILESTONE-AUDIT.md:21`, the fixture strings of
`AdrCheckFunctionalTest.kt` and `scripts/test-lint.sh:1431`.

Planning-history records keep their citations (ADR-0029, Rule 4): 72 files under `.planning/` cite ADR-0001, among them
`.planning/quick/` 45, `.planning/phases/` 18, `.planning/todos/` 5, `.planning/quick-batches/` 3 and `.planning/debug/` 1. The
count includes this item's own plan, the completed todo of this item and the ones of 261216-doa.

## ADR-0029 review

The review gives findings only. It does not say whether a text is clear; the author alone decides that.

**ADR-0040.** Purpose: it decides which rules every GitHub Actions workflow keeps beyond its token grants, and how each is
checked.

1. One purpose, one reason to change: yes. It changes with the workflow hardening practice, and every rule it holds is
   part of that practice.
2. Every rule written only here, copied from no owner and copied by no other artifact: no. Inside ADR-0040 nothing is
   copied from an owner. Outside it, `.planning/codebase/CONVENTIONS.md:475-477` (and through it the generated section of
   `.claude/CLAUDE.md`) restates the `env` rule, ADR-0031 restates the read-only shape of the advisory job and the
   escaping of record text, and ADR-0033 restates the log rule with the stop-commands form. D-04 forbids editing them
   here, so the copies are findings, not fixes: the codebase map and hand-written CLAUDE.md todos cover the first, and
   ADR-0031 and ADR-0033 are records that can keep a reason they cite.
3. Every link points to the owner of something it uses, none back: yes. The one link is ADR-0001, the owner of the
   permission model that the rules build on. ADR-0001 cites ADR-0040 by plain-text ID.

**ADR-0001 as changed.** Purpose: it decides the workflow token permissions and the two required status contexts.

1. One purpose, one reason to change: no. The first Decision Outcome bullet still holds the supply-chain rule that every
   third-party action is pinned by full commit SHA with a version comment, a hardening rule that changes with the pinning
   practice (Renovate's digest handling, `docs/tooling.md:1242`) and not with the token permissions. Proposal: move that
   clause to ADR-0040 together with the citation at `docs/tooling.md:1242`, in a labelled change that may edit the page.
   `persist-credentials: false` is a token rule and belongs here.
2. Every rule written only here: no. The token rule of the zizmor step is still restated in the section Lint of
   `docs/tooling.md`, the header of `scripts/lint.sh` and the comment above the lint steps in `ci.yml`, as the review of
   261216-doa found. Proposal: repoint them in the tooling-page todo and in a labelled change of the two governed files.
3. Every link points to the owner of something it uses, none back: yes. The one link, ADR-0003, points to the owner of the
   accepted governance-gate residual. ADR-0036, ADR-0037 and ADR-0040 are plain-text citations.

## Notes for the orchestrator

- **Stop-commands mismatch, for the author.** `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:40,110-112`
  and `scripts/ci/functional-test-inputs.sh:48,157-166` write the changed-file listing inside a `::stop-commands::` block with
  a random token, and `scripts/ci/test-functional-test-inputs.sh` proves it. The log rule of ADR-0040 names two forms
  (behind a fixed prefix, or escaped) and keeps the rule as it was written in the amendment. The author decides whether
  ADR-0040 names the third form or whether the script changes; this item changed neither.
- **SHA-pinning finding.** See question 1 for ADR-0001 above: the pinning clause of the first Decision Outcome bullet is a
  second reason to change. It stays here because moving it would leave the Markdown link at `docs/tooling.md:1242`
  stale while D-04 forbids editing the page. Suggest a todo that moves the clause and repoints the link together.
- **STATE.md.** Close the todo line 183 (`Split the workflow hardening amendment out of ADR-0001`) and add the quick task to
  the table. This item did not touch STATE.md.
- **checkAdrs.** The report `build/reports/governance/adrs.txt` is empty on the final commit: no problem and no numbering
  gap appeared, because the worktree holds ADR-0001 to ADR-0040 and nothing after. The merge of 261216-k8w, 261216-k8y
  and 261216-k90 (ADR-0041 to ADR-0043) keeps the sequence whole.
- **Edit hooks.** No governed path was edited (`docs/adr/**` and `.planning/todos/**` are not governed).
- **Finding outside this item.** The second todo of the same review, `2026-12-14-make-docs-tooling-md-follow-adr-0029.md`,
  still needs the line for the section Lint token rule (see the review of 261216-doa).

## Deviations from Plan

None - plan executed exactly as written. The SUMMARY stays uncommitted as the dispatch constraints ask.

## Verification

All commands ran from the worktree root.

- `mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`: "No findings to report"
  (5 ignored, 6 suppressed); the auditor persona printed 6 `secrets-outside-env` findings (`ci.yml` lines 80, 149, 260, 397, 534
  and `settings-drift.yml` line 45), on base `1d7cb5d3`.
- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL` on `62ea5fa4` (and on the content of `d62ca921` before its commit). The `checkAdrs` report is empty.
- `mise x -- scripts/lint.sh`: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, exit 0, on `62ea5fa4`.
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles`: 5 of 5 passed, `link-cycles` reports no cycle
  (116 dependencies from 194 links between 71 artifacts), on `d62ca921`.
- Task 1 loops: moved-terms 0 (10 at base), `ADR-0040` in ADR-0001 1 and in its 261216-k8z note 1, Markdown link to ADR-0040
  in ADR-0001 0, link to ADR-0001 in ADR-0040 1, `261215-i6k` in ADR-0040 3, `261216-k8z` 2, `^amendment of` in ADR-0040 0,
  `job token` in ADR-0001 Decision Outcome 1, `Amendment of 2026-12-10` 1, `Amendment of 2026-12-15` 0, `Updated on 2026-12-15`
  0, both dates 1, new-line guard 0, lost-line guard 0, on `d62ca921` and again on `62ea5fa4`.
- Task 2 checks: pending todo gone and completed todo present, Outcome names `261216-k8z` and `ADR-0040`, the five SUMMARY
  headings present, every required citation file and `stop-commands` named in this SUMMARY, and only the planned files in
  the `261216-k8z` commits (`docs/adr/0001-...`, `docs/adr/0040-...` and the todo).
- No Kotlin or Gradle file changed, so Qodana did not run.
- Commits measured from the ledger: `git rev-list --count 1d7cb5d3..HEAD` = 2.

## Self-Check: PASSED

- FOUND: `docs/adr/0040-workflow-hardening-rules.md`
- FOUND: `.planning/todos/completed/2026-12-16-split-the-workflow-hardening-amendment-out-of-adr-0001.md`
- FOUND: `d62ca921`, `62ea5fa4` in the history of HEAD
