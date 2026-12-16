---
phase: quick-261216-dob
plan: 01
subsystem: docs
tags: [adr, adr-0029, governance, ruleset, scorecard]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this split applies to ADR-0003
provides:
  - ADR-0037, the bypass and review settings of the main ruleset, stated once in their current form
  - ADR-0003 narrowed to the trigger and checkout of the governance gate, with option 3 citing ADR-0037
affects: [docs/adr/0001-workflow-permissions-and-required-checks.md, docs/tooling.md, .planning/PROJECT.md]
actuals:
  tokens: 2100
  tasks: 2
  commits: 2
tech-stack:
  added: []
  patterns: [one ADR per reason to change, reason citations as plain-text IDs]
key-files:
  created:
    - docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
    - .planning/todos/completed/2026-12-14-make-adr-0003-follow-adr-0029.md
  modified:
    - docs/adr/0003-governance-gate-trust-boundary.md
key-decisions:
  - "ADR-0037 owns the main ruleset settings (D-A)"
  - "ADR-0003 returns byte for byte to its text before the amendment of 2026-12-02 outside option 3 (D-B)"
  - "ADR-0037 links its owners, ADR-0003 cites ADR-0037 by plain-text ID (D-C)"
requirements-completed: []
duration: about 20 min
completed: 2026-12-16
status: complete
plan_head_before: bfa064355c10ea14c129ac79791f951b25cdc6d4
plan_head_after: 25396e6befed8d6f59139ed5aad21495301b0a60
commits: 2
---

# Phase quick-261216-dob Plan 01: Make ADR-0003 follow ADR-0029 Summary

**ADR-0003 now decides only the trigger and checkout of the governance gate; the settings of the `main` ruleset (no bypass actor, stale approvals dismissed, no required approval, the Scorecard Branch-Protection reasoning) live in the new ADR-0037.**

## Performance

- **Tasks:** 2 of 2
- **Files:** 2 ADRs, 1 todo moved, this SUMMARY
- **Commits:** `48ea9e4b` (Task 1, both ADRs), `25396e6b` (Task 2, the todo move)

## Accomplishments

- ADR-0037 holds the settings with their reasons, the consequences for both required contexts and for a broken required
  check, the Scorecard tier reasoning (score stays 4, alert stays open), how a change of the declared ruleset takes
  effect, the confirmation, GH-06 and the revisit criterion. It has no amendment history in its decision.
- ADR-0003 got its Decision Outcome and When to revisit back byte for byte from before the amendment (`39ecc939~1`).
  Context, Consequences and the options other than option 3 are byte-identical to `639cfc95`. Option 3 keeps its
  argument and cites ADR-0037 for the missing bypass. More Information holds a dated update note.
- The todo is in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: ADR-0037 with the ruleset settings, ADR-0003 returned to its gate decision** - `48ea9e4b` (docs)
2. **Task 2: close the todo** - `25396e6b` (docs; this SUMMARY is left to the orchestrator)

## Decisions

- **D-A.** The new ADR is ADR-0037 at `docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md`,
  title as fixed. No other number was used.
- **D-B.** The amendment of 2026-12-02 is undone exactly: Decision Outcome and When to revisit are restored from
  `39ecc939~1`, the rest stays as at `639cfc95`, option 3 changes in one clause, and the front matter date is
  2026-12-16. The Context bullet on the declared ruleset stays (see the review below).
- **D-C.** ADR-0037 links ADR-0001 (the required contexts), ADR-0003 (every `pull_request` workflow runs from the pull
  request's own tree) and the Scorecard check page. ADR-0003 cites ADR-0037 by plain-text ID in option 3 and in the
  update note, so no Markdown link runs both ways.
- **D-D.** ADR-0037 states the settings in their current form. The one-time apply step became the rule of how a change
  of the declared ruleset takes effect. The earlier admin bypass is the situation in the Context. The GH-06 clause is
  the first More Information line. The revisit part that the amendment added is ADR-0037's revisit line. It has no Pros
  and Cons section, and each rejected option has one reason in the Decision Outcome and the Considered Options.
- **D-E.** `.github/rulesets/main.json`, the settings script and its tests, `docs/tooling.md`, `.planning/PROJECT.md`
  and every other ADR are unchanged. ADR-0001 belongs to sibling item 261216-doa.

## Move map

Source lines are those of ADR-0003 at `639cfc95`.

| Source in ADR-0003 at 639cfc95 | Destination | Form |
| --- | --- | --- |
| Line 3, date | ADR-0003 front matter | changed to 2026-12-16 |
| Lines 53-57, option 3 | ADR-0003 option 3 | argument kept; the clause on the bypass now ends in `(ADR-0037)`, with no amendment wording |
| Lines 83-90, paragraph 1 (settings and reasons) | ADR-0037 Decision Outcome; earlier admin bypass in ADR-0037 Context; GH-06 clause in ADR-0037 More Information | merged into current-form sentences |
| Lines 92-97, paragraph 2 (contexts bind everyone, repair through a pull request, outage waited out) | ADR-0037 Consequences | merged; links ADR-0001 and ADR-0003 |
| Lines 99-103, paragraph 3 (Scorecard tiers, score stays 4) | ADR-0037 Consequences | merged; the check page link moved with it |
| Lines 103-106, paragraph 3 (alert stays open, apply step) | ADR-0037 Consequences (alert) and Decision Outcome (how a change takes effect) | merged |
| Lines 143-145, More Information bullet | ADR-0003 More Information update note; history as one line of ADR-0037 More Information | replaced by the update note |
| Lines 154-157, closing paragraph of When to revisit | ADR-0003 text of `39ecc939~1`; the part on a required approval and the Scorecard score in ADR-0037's revisit line | split |

Nothing was dropped.

## ADR-0029 review

**ADR-0003.** Purpose: the governance gate runs from the pull request's own tree.

1. One purpose and one reason to change: no for the Consequences bullets of 2026-11-24. The Renovate version-only
   exemption and the two bullets on what the governed list covers decide the scope of `governance/governed-paths.txt`
   and of `check-pr.sh`. They change when a required job's configuration or an exemption changes, not when the trigger
   or the checkout of the gate changes, so they are a second reason to change. Everything else (Context, options,
   Decision Outcome, the other Consequences, When to revisit) belongs to the gate decision. Proposal: a later task
   moves the three bullets into an ADR on the governed list, and ADR-0003 cites it. Not fixed here, because D-B keeps
   Consequences byte for byte.
2. Every rule written only here: no for one copy. The Context bullet on the declared ruleset repeats "zero approving
   reviews and no code-owner review", which ADR-0037 now owns. Proposal: when that later task runs, shorten the bullet
   to "the declared ruleset requires a pull request into `main` and squash merging (ADR-0037 holds the review
   settings)". Not fixed here, because D-B keeps the Context unchanged. No other copy found.
3. Every link points to an owner, none back to a user: yes. The Reasons bullet links ADR-0015, which ADR-0003 uses as a
   reason; ADR-0001 and ADR-0037 are cited by plain-text ID. D-C settles the direction: ADR-0037 links its owners
   (ADR-0001, ADR-0003), and ADR-0003 cites ADR-0037 as a reason.

**ADR-0037.** Purpose: which bypass and review settings the `main` ruleset declares.

1. Yes. It changes when the declared ruleset settings, or the Scorecard reasoning for them, change.
2. Yes. The required contexts and the own-tree fact are used through links to ADR-0001 and ADR-0003, not restated. GH-06
   is named, not restated.
3. Yes. Three link targets, all owners of something used: ADR-0001, ADR-0003 and the Scorecard check page. It names no
   document, skill, template or planning file that applies or describes its rules. ADR-0003 holds no Markdown link to it.

No "no" on ADR-0037, so nothing needed a fix round.

## Citations of moved rules

Files outside the record class of ADR-0029 and other ADRs that cite ADR-0003, found with
`git grep -n -F -e 'ADR-0003' -e '0003-governance-gate' -- ':!docs/adr/0003-governance-gate-trust-boundary.md'`.
Lines are as of `25396e6b`. A governed path (`governance/governed-paths.txt`) is marked G.

| File:line | Cited rule | Now in | Repointing work |
| --- | --- | --- | --- |
| `.planning/PROJECT.md:137` | gate runs from the merge ref, accepted residual | stays in ADR-0003 | none |
| `.planning/PROJECT.md:150` | "ADR-0003 option 3" for why approvals stay off | option 3 still holds the reason; the ruleset settings and the Scorecard score now sit in ADR-0037 | none pending |
| `.planning/STATE.md:124` | WR-06 accepted as a residual | stays in ADR-0003 | none |
| `.planning/STATE.md:155` | the todo file, now in `.planning/todos/completed/` | closed | orchestrator, at batch completion |
| `.planning/codebase/INTEGRATIONS.md:140` | trigger and gate scripts | stays in ADR-0003 | none |
| `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheckFunctionalTest.kt:76,82,122,123,153,191` | fixture file name `0003-c.md` and a fixture title | not a citation | none |
| `docs/adr/0001-workflow-permissions-and-required-checks.md:80` | residual of the gate, when to revisit | stays in ADR-0003 | none |
| `docs/adr/0001-workflow-permissions-and-required-checks.md:82` | no bypass actor, "ADR-0003, amendment of 2026-12-02" | ADR-0037 | sibling item 261216-doa; see the notes below |
| `docs/adr/0004-gsd-configuration.md:122,161,507` | own-tree gate, maintainer's diff review, revisit on a second maintainer | stays in ADR-0003 | none |
| `docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:143,194,197` | the gate need not be self-contained, the maintainer's review is the control, the label | stays in ADR-0003 | none |
| `docs/adr/0016-ci-dependency-downloads.md:138` | the `governance-approved` label on governed files | stays in ADR-0003 | none |
| `docs/adr/0019-prose-linting-and-spell-checking.md:16` | the Vale configuration is a governed path | stays in ADR-0003 | none |
| `docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md:6,65,86,88` | own-tree fact (link), history of the moved settings | stays in ADR-0003 (own-tree fact), ADR-0037 (settings) | none |
| `docs/tooling.md:622` | the renovate version-only exemption excludes the GSD pin | stays in ADR-0003 | none |
| `docs/tooling.md:1280` | branch protection bullet, "ADR-0003 (amendment of 2026-12-02)" for the reasoning and the consequence for a failing required check | ADR-0037 | none: the pending todo for `docs/tooling.md` does not name the Branch protection bullet |
| `scripts/governance/check-pr.sh:36` G | the pin is never exempt from the label | stays in ADR-0003 | none |

Places that state a moved setting without citing ADR-0003, found with the settings grep of the plan:

- `.github/rulesets/main.json:11,19,20`: the declared settings themselves, not a copy.
- `.planning/REQUIREMENTS.md:193`: GH-06, the requirement the declared settings fulfil, not a copy.
- `.planning/PROJECT.md:150`: a Key Decisions row that copies the settings, the reason and the Scorecard score of
  ADR-0037, and cites ADR-0003 option 3 for the reason (above). By Decision Precedence the Key Decisions win; no pending
  todo covers it.
- `.planning/STATE.md:117`, `:294`: history lines (the bypass actor of plan 01-13, quick task 261202-9ls), not copies.
- `docs/adr/0001-workflow-permissions-and-required-checks.md:94`: a dated update note of 2026-12-02 that restates the
  consequence "required contexts bind administrators", a copy of ADR-0037's consequence; belongs to 261216-doa.
- `docs/tooling.md:1276-1284`: the Branch protection bullet copies the settings, the consequence for a failing
  required check, the Scorecard tier reasoning and the apply step, with its own link to the check page. No pending todo
  covers it.
- `scripts/apply-github-settings.sh` and `scripts/test-apply-github-settings.sh`: the mechanism and its tests, which
  ADR-0037 cites as its confirmation, not copies.
- `.planning/quick-batches/261216-do9/BATCH.json:34`: the description of this item, a record.

Record class (links out of a record cite reasons, ADR-0029 rule 4, so they stay), counted in this worktree:

- `docs/upstream/` and `docs/event-model/`: 0 files cite ADR-0003.
- `.planning/phases/`: 13 files, 99 lines.
- `.planning/quick/`: 27 files, 221 lines (this item's PLAN included).
- `.planning/quick-batches/`: 1 file, 3 lines.
- `.planning/todos/`: 3 files, 13 lines.
- `.planning/debug/`: 1 file, 5 lines.
- `.planning/RETROSPECTIVE.md`: 1 file, 1 line.
- `.planning/REQUIREMENTS.md`: 0 lines cite ADR-0003 (GH-06 is named in ADR-0037, not linked).
- `.planning/notes/`, `.planning/spikes/`, `.planning/seeds/`, `.planning/research/`, the milestone audits and the
  knowledge reconciliation log: 0 files.

## Notes for the orchestrator

- `checkAdrs` in this worktree reports only `docs/adr: ADR-0036 is missing; numbering runs from 0001 without gaps`,
  because sibling 261216-doa creates ADR-0036. The merged batch runs 0001 to 0039, and `checkAdrs` on it is yours.
- After 261216-doa and this item merge, ADR-0001 line 82 at `639cfc95` ("The ruleset declares no bypass actor
  ([ADR-0003](...), amendment of 2026-12-02)") cites ADR-0003 for the missing bypass, which now lives in ADR-0037. Its
  citation should name ADR-0037 (a plain-text citation, or a link to it, as 261216-doa decides). The note at ADR-0001
  line 94 restates the same consequence.
- STATE.md lines that cite ADR-0003: line 124 stays valid; line 155 links the todo at its old `pending/` path and needs
  the completion update for this item.
- Citations that no pending todo covers: `docs/tooling.md:1276-1284` (Branch protection bullet, whose todo list does not
  name it), `.planning/PROJECT.md:150` and the unchanged ADR-0003 findings of the review above (the governed-list
  bullets, the repeated approval counts in the Context).
- Governed paths among the citations: `scripts/governance/check-pr.sh:36`, which stays unchanged. No governed file
  changed in this item.
- The todo move was committed with plain git, so the removal under `pending/` is part of commit `25396e6b`.

## Deviations from Plan

None - plan executed exactly as written.

## Verification

Commands ran from the worktree root on `25396e6b` (the SUMMARY is uncommitted).

- The Task 1 `<automated>` command, verbatim from the plan: every text gate passed, then
  `mise x -- ./gradlew checkAdrs --console=plain` reported only the ADR-0036 gap, `spotlessCheck` ended
  `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles` passed
  6 of 6 steps. It ran on the content of `48ea9e4b`.
- The Task 2 `<automated>` command, verbatim from the plan, on `25396e6b` plus this uncommitted SUMMARY: every scope
  gate passed (all 12 citing files listed, all sections present, the todo gone from `pending/`, one Outcome heading,
  no path changed outside the plan, nothing uncommitted besides the SUMMARY). `checkAdrs` reported only the ADR-0036
  gap. `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest
  --console=plain` ended `BUILD SUCCESSFUL` (both architecture suites `FROM-CACHE`, because no input of theirs
  changed). `mise x -- scripts/lint.sh` passed `14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`; the only notice
  was that the `claude-md` step used the GSD of the main checkout because the worktree has no GSD installation.
- No Kotlin or Gradle file changed, so Qodana did not run; `scripts/adr/shape-check.sh` does not apply, because ADR-0037
  has no Coming from aggregates subsection.

## Self-Check: PASSED

- ADR-0037, ADR-0003 and the completed todo exist; the pending todo is gone.
- Commits `48ea9e4b` and `25396e6b` are ancestors of HEAD.
