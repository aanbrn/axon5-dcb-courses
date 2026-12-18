---
phase: quick-261217-kf3
plan: 01
subsystem: docs
tags: [adr, adr-0029, workflow-hardening, zizmor, action-pins]

requires:
  - phase: quick-261216-k8z
    provides: ADR-0040, the owner of the workflow hardening rules, and the review that found the pin rule in ADR-0001
  - phase: quick-261217-kf1
    provides: the tooling page with its Renovate bullets moved to their owners, merged into the base
provides:
  - ADR-0040 with the rule on action pins as its sixth rule and its Confirmation measured with zizmor 1.33.1
  - ADR-0001 narrowed to token permissions, the job grants and the required contexts, with a dated note citing ADR-0040
  - the GitHub Actions updates bullet of docs/tooling.md linking the owner of the pins
affects: [docs/tooling.md, .planning/codebase/INTEGRATIONS.md, .planning/codebase/CONCERNS.md]

actuals:
  tokens: 4500
  tasks: 2
  commits: 3
plan_head_before: 4bde27c087b42b8c7fd71bc19b5f108087f31598
plan_head_after: e889b7ed78cbe030578e0874c98a07dbb1cbeb5a

tech-stack:
  added: []
  patterns: [one-way plain-text citation of the owner in a dated update note, link from the page that uses the rule to its owner]

key-files:
  created: []
  modified:
    - docs/adr/0040-workflow-hardening-rules.md
    - docs/adr/0001-workflow-permissions-and-required-checks.md
    - docs/tooling.md
    - .planning/todos/completed/2026-12-16-move-the-action-sha-pinning-rule-out-of-adr-0001.md

key-decisions:
  - "ADR-0040 states the rule on action pins in its current form as its sixth rule; the version-comment half is checked automatically only for a wrong comment, and a missing comment stays a review duty because only the pedantic persona reports it"
  - "ADR-0001 cites ADR-0040 as a plain-text ID in a dated update note only, so the link graph stays one-way"

requirements-completed: []

duration: 45min
completed: 2026-12-18
status: complete
---

# Phase quick-261217-kf3 Plan 01: Move the action SHA pinning rule out of ADR-0001 Summary

**ADR-0040 now owns the rule that every third-party action is pinned by full commit SHA with a version comment, stated
once in its current form with a Confirmation measured with zizmor 1.33.1; ADR-0001 keeps the token permissions,
`persist-credentials: false` and the required contexts and cites ADR-0040 in a dated note; the tooling page links
ADR-0040 for the pins.**

## Performance

- **Duration:** about 45 min, most of it the full `scripts/lint.sh` run (shell tests 312 s)
- **Tasks:** 2
- **Files modified:** 5 (two ADRs, the tooling page, the todo moved and extended, this SUMMARY)

## Accomplishments

- ADR-0040 has the sixth rule `**Action pins.**`, the sixth failure case in its Context, the count "Six rules", one Good
  consequence, a Confirmation for the pins, a second `decision-makers` item, the execution day and an update note naming
  261217-kf3.
- ADR-0001 deleted exactly three base lines (the date line, the shortened bullet line and the line that held the rest of
  the clause) and added the date, the shortened line and one update note.
- The one ordinary citation of ADR-0001 for the pins, the GitHub Actions updates bullet of `docs/tooling.md`, links
  ADR-0040.
- The todo is closed in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: move the pin rule, ADR-0040, ADR-0001 and the tooling page** - `2a233dbc` (docs)
2. **Task 1 fix: write "supply chain" without a hyphen in the two update notes (Vale `Google.LyHyphens`)** - `3d5a0f1f` (fix)
3. **Task 2: close the todo with an Outcome note** - `e889b7ed` (docs)

This SUMMARY is left uncommitted for the orchestrator, as the dispatch constraints ask.

## Moved rule

| Region                                  | Content                                                                                                      | Destination                                                                              | Form                                                                                                  |
| --------------------------------------- | ------------------------------------------------------------------------------------------------------------ | ---------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------- |
| ADR-0001 front matter, `date`           | `2026-12-16`                                                                                                 | stays                                                                                    | set to `2026-12-18`                                                                                   |
| ADR-0001 Decision Outcome, bullet 1     | clause "and every third-party action is pinned by full commit SHA with a version comment" (end of 2nd line, whole 3rd line) | ADR-0040 Decision Outcome, rule 6 `**Action pins.**`                                     | restated in current form; the bullet now ends after `persist-credentials: false`                      |
| ADR-0001 More Information               | new last bullet                                                                                              | ADR-0001                                                                                 | dated note of 261217-kf3 citing ADR-0040 as a plain-text ID, no Markdown link                         |
| ADR-0040 front matter                   | `date`, `decision-makers`                                                                                    | ADR-0040                                                                                 | execution day; second item for CICD-03 and the move                                                   |
| ADR-0040 Context                        | list of cases the job grants do not cover                                                                    | ADR-0040                                                                                 | sixth case (an action whose tag or branch its owner moves); the sentence on plans says first five       |
| ADR-0040 Decision Outcome               | count sentence, rule list                                                                                    | ADR-0040                                                                                 | "Six rules"; sixth bullet appended after the log text rule, no existing rule line moved               |
| ADR-0040 Consequences                   | one Good bullet                                                                                              | ADR-0040                                                                                 | an owner who moves a tag or a branch cannot change what a workflow runs                               |
| ADR-0040 Confirmation                   | count and how the rules are checked                                                                          | ADR-0040                                                                                 | "Three rules"; automated bullet for the pins (`unpinned-uses`, `ref-version-mismatch`); missing comment as review duty |
| ADR-0040 More Information               | new last bullet                                                                                              | ADR-0040                                                                                 | update note of 261217-kf3 with the measurement in words                                               |
| `docs/tooling.md`, GitHub Actions updates bullet | link label `ADR-0001` and target `adr/0001-workflow-permissions-and-required-checks.md`             | same line                                                                                | label `ADR-0040`, target `adr/0040-workflow-hardening-rules.md`; nothing else on the page changed     |

ADR-0040 keeps every base line of its five earlier rules, Consequences, Considered Options, Pros and Cons and More
Information, and still has exactly one Markdown link, the one to ADR-0001.

## Places that cite ADR-0001 for the pin rule

Result of `git grep -n -F -e 'ADR-0001' -e '0001-workflow-permissions'` and
`git grep -n -i -E 'commit SHA|SHA[- ]pin|pinned by (full )?commit|version comment|unpinned'` on the final tree
(`e889b7ed`), outside ADR-0001 and ADR-0040. Only `docs/tooling.md` was edited.

**Ordinary artifacts that cite ADR-0001 for the pin rule:** none now. At base there was one,
`docs/tooling.md` (GitHub Actions updates bullet, now line 1124), which links ADR-0040 after Task 1. Pending todo for
each other hit: none.

**Records that cite ADR-0001 for the pin rule (keep their text, ADR-0029 Rule 4):** `.planning/RETROSPECTIVE.md:121-123`
(owner list "hardened workflows behind aggregator jobs ... Owners: ... ADR-0001"), the 261216-k8z PLAN and SUMMARY, the
completed todo of 261216-k8z and this item's todo.

**Places that state the pins without citing an owner:**

- `.planning/codebase/INTEGRATIONS.md:125` ("every action pinned by commit SHA with a version comment") and
  `.planning/codebase/CONCERNS.md:145` ("Actions are SHA-pinned"). Both are files that `/gsd-map-codebase` regenerates.
  Pending todo: `2026-12-14-make-the-codebase-map-follow-adr-0029.md`.
- The inventory row of `docs/tooling.md:58` (version source "SHA pins in .github/workflows") names where the version
  lives, not the rule. Pending todo: none.
- Records: `.planning/REQUIREMENTS.md:13` (INFRA-09) and `:151` (CICD-03), `.planning/research/STACK.md:145`,
  `.planning/research/PITFALLS.md:531`, `:666`, `:708`, `:744`, `.planning/research/SUMMARY.md:169`,
  `.planning/RETROSPECTIVE.md:22`. They keep their text.

**SHA pins of other rules (no change):** `docs/adr/0014-claude-code-skills-and-mcp-servers.md:35,70,203`
(marketplace plugins), the skills part of `docs/tooling.md` (lines 773, 808, 867), `scripts/doctor.sh:723-743` (Claude
Code minimum for marketplaces pinned by commit), `docs/templates/upstream-record.md:47`, and the Renovate exemption of
`scripts/governance/check-pr.sh:5` with `scripts/governance/test-check-pr.sh:311`.

**Cite ADR-0001 for rules that stay (token grants, required contexts; no change):** `.github/workflows/ci.yml:5,202`,
`.github/workflows/gradle-wrapper-validation.yml:12`, `scripts/ci/functional-test-inputs.sh:10`, `.planning/PROJECT.md:148`,
`docs/adr/0002-codeql-kotlin-analysis.md:41`, `docs/adr/0003-governance-gate-trust-boundary.md:78`,
`docs/adr/0004-gsd-configuration.md:121`, `docs/adr/0010-test-levels-as-jvm-test-suites.md:152`,
`docs/adr/0015-governance-hooks-for-worktrees-and-merges.md:196`,
`docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md:37,397`,
`docs/adr/0036-one-lint-script-for-local-and-ci-runs.md:19,27,48,102`,
`docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md:61`,
`docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md:34`,
`docs/adr/0040-workflow-hardening-rules.md` (Context link and More Information).

**Mentions that are no rule citation:** `.planning/codebase/STRUCTURE.md:32`, `.planning/ROADMAP.md:152`,
`.planning/STATE.md` (todo line 170 and the quick-task table), `.planning/v1-phase-02-MILESTONE-AUDIT.md:21`, the fixture
strings of `AdrCheckFunctionalTest.kt`, `scripts/test-lint.sh:1431`, and the pending todo
`2026-12-17-name-ci-jobs-in-one-style.md`, which plans a job-naming rule for ADR-0001.

**Planning-history records (keep their citations, ADR-0029 Rule 4):** 97 files under `.planning/` cite ADR-0001, among
them `.planning/quick/` 60, `.planning/phases/` 18, `.planning/todos/` 8, `.planning/quick-batches/` 4 and
`.planning/debug/` 1. The count includes this item's own plan, the todo and the SUMMARY of 261216-k8z.

**Did 261217-kf1 move or change the pin citation?** No. The GitHub Actions updates bullet stayed in `docs/tooling.md`
with its ADR-0001 link, at line 1124 instead of 1176. kf1 did remove the other ADR-0001 citation of the page, the
"not a required context (ADR-0001)" clause of the Gradle wrapper validation bullet (base line 1188, a rule that stays
in ADR-0001; the page now points to the workflow headers there), so `docs/tooling.md` cites ADR-0001 nowhere any more.
That is why the repository-wide count of ADR-0001 citations fell by exactly the two lines of the repointed link.

## ADR-0029 review

The review gives findings only. It does not say whether a text is clear; the author alone decides that.

**ADR-0040.** Purpose: it decides which rules every GitHub Actions workflow keeps beyond its token grants, and how each
is checked.

1. One purpose, one reason to change: yes. The pin rule changes with supply-chain practice, like the other hardening
   rules.
2. Every rule written only here, copied from no owner and copied by no other artifact: no. Inside ADR-0040 nothing is
   copied from an owner. Outside it, `.planning/codebase/INTEGRATIONS.md:125` and `.planning/codebase/CONCERNS.md:145`
   describe the pins without naming ADR-0040, in files that `/gsd-map-codebase` regenerates; the copies of the earlier
   rules found by 261216-k8z (`.planning/codebase/CONVENTIONS.md`, ADR-0031, ADR-0033) are unchanged. They are
   findings, not fixes: the codebase-map todo covers the first two, the others are records. A fix inside ADR-0040 was
   not needed.
3. Every link points to the owner of something it uses, none back: yes. The one link is ADR-0001, the owner of the job
   grants that the rules build on. ADR-0001 cites ADR-0040 by plain-text ID, and the tooling page links ADR-0040 as the
   page that uses the pin rule.

**ADR-0001 as changed.** Purpose: it decides the workflow token permissions and the two required status contexts.

1. One purpose, one reason to change: yes. The first Decision Outcome bullet now holds the workflow-level `permissions: {}`,
   the job grants and `persist-credentials: false`, a rule about what the job token can reach. The pin rule is gone.
2. Every rule written only here: no, as found by 261216-doa and 261216-k8z and still true: the token rule of the zizmor
   step is restated in the section Lint of `docs/tooling.md` (the bullet "The token"), the header of `scripts/lint.sh`
   (lines 37-38) and a comment of `ci.yml` (line 481). Each cites ADR-0036 for where CI places the token. No pending
   todo covers it, because the tooling-page todo is closed. Proposal: one todo that makes the three places cite ADR-0001
   or ADR-0036 instead of restating the sentence.
3. Every link points to the owner of something it uses, none back: yes. The one link, ADR-0003, points to the owner of
   the accepted governance-gate residual. ADR-0036, ADR-0037 and ADR-0040 are plain-text citations.

**The GitHub Actions updates bullet of `docs/tooling.md`.** Purpose: it tells a maintainer how Renovate handles an action
that is pinned by commit SHA with a version comment.

1. One purpose, one reason to change: yes. It changes with the Renovate preset, not with the pin rule.
2. Every rule written only here: yes. The bullet uses the pin rule and does not restate it as a decision; it states how
   Renovate treats a pinned action, which no other artifact states.
3. Every link points to the owner of something it uses, none back: yes. It links ADR-0040, the owner of the pin rule, and
   ADR-0040 does not link the page.

## Deviations from Plan

**1. [Rule 1 - Bug] Vale warned about a hyphen in the update notes**

- **Found during:** Task 1 (the pre-commit hook after the first commit)
- **Issue:** `Google.LyHyphens` warned on "supply-chain" in the note of ADR-0001 and in the note of ADR-0040 (the plan's
  wording used the hyphen). The step passes with warnings, but the plan says to fix every finding in the text.
- **Fix:** "supply chain practice" in both notes, as the other ADRs write "supply chain".
- **Files modified:** `docs/adr/0001-workflow-permissions-and-required-checks.md`, `docs/adr/0040-workflow-hardening-rules.md`
- **Verification:** `scripts/lint.sh vale` reports 0 warnings; every Task 1 verify line was run again on the final content.
- **Committed in:** `3d5a0f1f`

**2. Planning-time line numbers.** The plan named `docs/tooling.md:1176` and `:1188` at base `714f74af`; 261217-kf1 moved
the first to line 1124 and removed the second. The citation was found by content, as the plan says; the final inventory
above records what kf1 changed. No line this item edits was edited by a sibling.

**Total deviations:** 1 auto-fixed (Rule 1), 1 adaptation to the merged sibling.
**Impact on plan:** none; the extra commit holds two characters of text.

## Notes for the orchestrator

- **STATE.md.** Close the todo line "Move the action SHA pinning rule out of ADR-0001" (line 170 of STATE.md at this
  base) and add the quick-task row for 261217-kf3. This item did not touch STATE.md or ROADMAP.md.
- **zizmor 1.33.1 measurements** (scratch workflows in a directory under the session scratchpad, removed afterwards;
  workflow-level `permissions: {}`, one job, one `actions/checkout` step with `persist-credentials: false`):
  - Offline, regular and pedantic persona: the action referenced by the tag `v7.0.1` gives `unpinned-uses` (error, exit 14)
    in both; the same action pinned by SHA gives no finding in either, with or without a version comment.
  - Online run (the token came from `gh auth token`, passed inline in `GH_TOKEN` of each single command, never printed
    or written): pinned by SHA without a comment gives no finding in the regular persona and `ref-version-mismatch`
    (help level, exit 12) in the pedantic persona; pinned by SHA with the comment `# v6.0.0` gives
    `ref-version-mismatch` (warning, exit 13) in both personas; the correct comment gives no finding.
  - So the online run took place. ADR-0040's Confirmation states: tag or branch and a wrong comment are automatic
    (the `lint` job runs the default persona online with a token); a missing comment is a review duty through the
    pedantic run. The repository passes the pedantic persona offline ("No findings to report").
- **261217-kf1** did not change where the pin citation lives (see the inventory above); it removed the other ADR-0001
  citation of the page, which is why `docs/tooling.md` now has no ADR-0001 citation at all.
- **checkAdrs.** The report `build/reports/governance/adrs.txt` is empty on the final commit: no problem, no gap in the
  numbering.
- **Governed paths.** None edited (`docs/adr/**`, `docs/tooling.md` and `.planning/todos/**` are not governed).
- **Job-naming todo.** `.planning/todos/pending/2026-12-17-name-ci-jobs-in-one-style.md` plans a job-naming rule in
  ADR-0001 itself. The review above asks whether a naming rule is a third reason to change of ADR-0001, which owns the
  workflow and required-check rules; the author places it (ADR-0001 or ADR-0040).
- **Finding outside this item.** The zizmor-step token rule restated in the tooling page, `scripts/lint.sh` and `ci.yml`
  has no todo (review question 2 for ADR-0001).

## Verification

All commands ran from the worktree root, on `e889b7ed` unless noted.

- Task 1 verify lines on `3d5a0f1f` (base = parent of the first 261217-kf3 commit):
  `commit SHA` in ADR-0001 0; `persist-credentials: false` in ADR-0001 Decision Outcome 1; ADR-0001 deleted lines 3;
  added-lines guard 0; `ADR-0040` in the 261217-kf3 note 1; `](0040-` in ADR-0001 0; both dates 1; the rule phrase in
  ADR-0040 Decision Outcome 1; rule bullets 6; `Five rules` 0; Context cases 6; `unpinned-uses` in Confirmation 1;
  `261217-kf3` in More Information 1 and in the front matter 1; Markdown links in ADR-0040 1; lost-line guard 0;
  ADR-0001 citation next to a pin phrase 0; ADR-0040 next to a pin phrase 7; repository-wide ADR-0001 citation difference 2.
- `mise x -- ./gradlew checkAdrs --console=plain`: `BUILD SUCCESSFUL`; the report is empty (0 lines).
- `mise x -- ./gradlew spotlessCheck checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL` (run on `3d5a0f1f`; the later commits change a Markdown todo and this SUMMARY only).
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles`: 5 of 5 passed, on `3d5a0f1f`.
- `mise x -- scripts/lint.sh` on `e889b7ed`: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, exit 0
  (zizmor ran online with the token from `gh auth token`; shell tests 70 passed, 0 failed).
- Task 2 checks: pending todo gone and completed todo present; Outcome names `261217-kf3` and `ADR-0040`; five SUMMARY
  headings present; `docs/tooling.md`, `.planning/RETROSPECTIVE.md`, `.planning/codebase/INTEGRATIONS.md`,
  `unpinned-uses` and `261217-kf1` named in this SUMMARY; only planned files in the 261217-kf3 commits (see below).
- No Kotlin or Gradle file changed, so Qodana did not run.
- Commits measured from the ledger: `git rev-list --count 4bde27c087b42b8c7fd71bc19b5f108087f31598..HEAD` = 3.

## Self-Check: PASSED

- FOUND: `docs/adr/0040-workflow-hardening-rules.md`
- FOUND: `.planning/todos/completed/2026-12-16-move-the-action-sha-pinning-rule-out-of-adr-0001.md`
- FOUND: `2a233dbc`, `3d5a0f1f`, `e889b7ed` in the history of HEAD
