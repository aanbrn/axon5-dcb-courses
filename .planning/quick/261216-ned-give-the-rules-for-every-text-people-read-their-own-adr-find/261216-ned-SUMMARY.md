---
phase: quick-261216-ned
plan: 01
subsystem: docs
tags: [adr, adr-0029, review-findings, clarity, writing-for-readers]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this split applies to ADR-0030
provides:
  - ADR-0044, the meaning rule and the clarity rule for every text people read, split out of ADR-0030 in their current form
  - ADR-0030 narrowed to the upstream process, with the brief of a fact pass on an upstream issue draft and a citation of ADR-0044 for both rules
affects: [docs/tooling.md, upstream-contribution skill, docs/templates, ADR-0013, ADR-0029, .planning/ROADMAP.md, .planning/PROJECT.md, .planning/STATE.md]
actuals:
  tokens: 2600
  tasks: 3
  commits: 2
tech-stack:
  added: []
  patterns: [one ADR per reason to change, reason citations as plain-text IDs, citations of owners instead of copies]
key-files:
  created:
    - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md
  modified:
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
    - .claude/skills/writing-for-readers/SKILL.md
key-decisions:
  - "ADR-0044 owns how review findings on every text people read are judged and who confirms clarity; ADR-0030 keeps the upstream process only"
  - "The two records cite each other by plain-text ID only, never by Markdown link"
  - "The records of this move cite the batch ID 261216-nec, because the typos gate rejects the task ID suffix ned"
requirements-completed: []
duration: about 35 min
completed: 2026-12-16
status: complete
plan_head_before: 5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca
plan_head_after: 6a99c08e87e4d1dc8967dc1976d7459d7ecba776
commits: 2
---

# Phase quick-261216-ned Plan 01: Give the rules for every text people read their own ADR Summary

**The meaning rule (review findings count when they make the meaning fuller or clearer) and the clarity rule (only the author confirms that a text is clear) now live in ADR-0044 with their driver, options and reasons; ADR-0030 decides the upstream process only, keeps the brief of a fact pass on an upstream issue draft and cites ADR-0044 for both rules.**

## Performance

- **Tasks:** 3 of 3
- **Files:** 1 ADR created, 1 ADR and 1 skill changed (one citation), this SUMMARY
- **Commits:** `975244c1` (Task 1, the tracer), `6a99c08e` (Task 2)
- **Tracer gate:** the verification of Task 1 ran end to end on its commit (content gate, Prettier through
  `spotlessCheck`, Vale, typos, link-cycles, latin-script, `checkAdrs`) before the expansion tasks; it passed with the
  deviation below.

## Accomplishments

- ADR-0044 states the two rules once, in their current form: the meaning bullet without its sentence on the brief, the
  clarity bullet without its upstream clause, both bold labels, the driver of ADR-0030 and its two options word for
  word, every dated reason (UP-0031, UP-0032, the calibration on four texts, the removal of the ADR reader test), the
  consequences, the confirmation and an origin note.
- ADR-0030 lost the driver, the two options and the two bullets. Its part Reviews holds the bullet Review brief for an
  issue draft, which cites the meaning rule of ADR-0044. Its Approval bullet cites ADR-0044 for where the clarity of an
  upstream text is confirmed. The front matter date already was the execution day, and a dated update note closes More
  Information.
- The skill `writing-for-readers` cites ADR-0044 in its triage paragraph and differs from the base in that citation only.

## Decisions

The planning decisions D-A to D-I applied as written, with one change of wording (see Deviations):

- D-A: new record `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md`, title as the plan gives it,
  `status: "accepted"`, `date` the execution day (2026-12-16), the decision-makers line of the plan, no aggregate
  subsection, no template comment, no `consulted` or `informed`. The decision outcome says "Chosen options" because it
  holds two.
- D-B: the driver (line 34), the options (lines 47-50) and the two bullets moved; the sentence on the brief stays in
  ADR-0030 as a bullet of its own with its UP-0031 reason, and the Approval bullet cites ADR-0044.
- D-C: the upstream clause of the clarity bullet is dropped, because the Approval bullet already states it.
- D-D: the UP-0031 event is cited by both records as a reason.
- D-E: ADR-0030 and ADR-0044 name each other by plain-text ID. ADR-0044 holds no Markdown link.
- D-F: ADR-0044 has no Pros and Cons section and no revisit criterion.
- D-G: the skill change is the citation only, without rewrapping.
- D-H: no todo is closed.
- D-I: every other place that states or cites the two rules is listed below and edited by none of this item.
- The starting commit of Task 1 is `5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca`, the dispatch commit, the same as
  `plan_head_before`. The precondition held: no change to ADR-0030 or the skill since `650839f6`, and no `0044-` file.

## Move map

Lines are those of `docs/adr/0030-upstream-publication-after-reviews-and-approval.md` at `650839f6`.

| ADR-0030 passage (line) | Destination | Form |
| --- | --- | --- |
| 34 driver "No model decides whether a text is clear." | ADR-0044 Decision Drivers | verbatim, after a new driver of ADR-0044 ("One rule for every text that people read, whether it leaves the repository or not.") |
| 47-48 option of the meaning rule | ADR-0044 Considered Options | verbatim |
| 49-50 option of the clarity rule | ADR-0044 Considered Options | verbatim |
| 183-186 and 189-193 meaning bullet, label and Why clause | ADR-0044 Decision Outcome | verbatim without the sentence of lines 187-189 |
| 187-189 sentence "So the brief ... never analysis or evidence chains." | ADR-0030 part Reviews, bullet Review brief for an issue draft | kept in ADR-0030, as a bullet of its own with its UP-0031 reason, and a citation of the meaning rule of ADR-0044 |
| 194-206 clarity bullet | ADR-0044 Decision Outcome | verbatim without the clause "; for an upstream text that is the reading before the approval" (line 197-198) |
| 197-198 that clause | ADR-0030 Approval bullet (lines 66-69) | dropped from the moved bullet (decision D-C); the Approval bullet already states it |
| 69 "(part Reviews)" | ADR-0030 Approval bullet | replaced by a citation of ADR-0044 |
| front matter `date` | ADR-0030 | already the execution day, unchanged |
| (new) update note | ADR-0030 More Information, last bullet | new, names ADR-0044 and the batch |
| (new) origin note | ADR-0044 More Information | new, names ADR-0030 as the record that held the rules until the split |
| every other line, 299 in all (1-2, 4-33, 35-46, 51-68, 70-182, 207-330) | ADR-0030 | unchanged, checked by a line-by-line comparison with the base |

Skill: `.claude/skills/writing-for-readers/SKILL.md` line 111, `(ADR-0013, amendment of 2026-12-12)` became `(ADR-0044)`.
No other character changed.

## ADR-0029 review

The three questions of the Confirmation section of ADR-0029.

| Question | ADR-0044 | ADR-0030 | `writing-for-readers` |
| --- | --- | --- | --- |
| 1. Purpose in one sentence, one reason to change? | Yes: how review findings on every text people read are judged and who confirms that a text is clear; it changes only when one of those two rules changes. | Yes, now: how an upstream text or patch is searched for, reviewed and published; it changes when the upstream process changes. | Yes: how to write a text for a reader; it changes with that discipline. |
| 2. Every rule written only here, copied from no owner and by no other artifact? | Yes: the two rules are written here once, and the upstream application of each stays in ADR-0030 as a citation. | Yes: the brief is the brief's own wording, and the two rules are cited from their owner, not copied. | No, and it predates this item: the triage sentence after line 111 restates the meaning rule of ADR-0044, kept on purpose by quick task 261215-vhm. Proposal for the author: reduce it to a use of the rule (for example "judges every finding by the meaning rule of ADR-0044") and keep its four bullets as the skill's working detail. No todo owns this. |
| 3. Every link points to the owner of something it uses, none back to a user or only mentioning another artifact? | Yes: it links nothing, and its origin note names ADR-0030 as a reason citation. | Yes: it cites ADR-0044, the owner of what it uses, by plain ID, and still links ADR-0013 as before. | Yes: it cites ADR-0044 as a plain ID and links nothing. |

A "no" is a finding, never a verdict on clarity. The one "no" predates this item, so no fix commit was needed.

## Citations of the moved rules

`git grep -n -i -F` of the plan's phrases (the two rules, the amendments, ADR-0030, ADR-0044) outside the two ADRs and
the planning history, at the final commit. A copy restates a rule; a citation gives an ID or a date that points to it.

| File and line | What it states or cites | Kind | Owner now | Who changes it |
| --- | --- | --- | --- | --- |
| `.claude/skills/upstream-contribution/SKILL.md:44-47` | the brief of an upstream issue draft and the meaning rule, "(ADR-0013, amendment of 2026-12-12)" | copy and citation | ADR-0030 for the brief, ADR-0044 for the rule | sibling 261216-nef |
| `.claude/skills/upstream-contribution/SKILL.md:52-53` | the findings-only rule and the author's clarity, "(ADR-0013, second amendment of 2026-12-12)" | copy and citation | ADR-0044 | sibling 261216-nef |
| `.claude/skills/upstream-contribution/SKILL.md:82` | the meaning rule applied to an issue, "(ADR-0013, amendment of 2026-12-12)" | citation | ADR-0044 | sibling 261216-nef |
| `.claude/skills/writing-for-readers/SKILL.md:111` | the triage rule, now "(ADR-0044)" | citation | ADR-0044 | this item, done |
| `.claude/skills/writing-for-readers/SKILL.md:85`, `:112-113`, `:125` | check question 5, the triage question and the no-length-norm rule, the skill's own working detail | copy (the triage sentence), see the review above | ADR-0044 | none; the proposal under ADR-0029 review is for the author |
| `docs/tooling.md:664-666` | the brief of an upstream issue draft, "(ADR-0013, amendment of 2026-12-12)" | copy and citation | ADR-0030 for the brief, ADR-0044 for the rule | sibling 261216-nee |
| `docs/tooling.md:726`, `:733-734` | the brief and the meaning rule, "(ADR-0013, amendment of 2026-12-12)" | copy and citation | ADR-0030, ADR-0044 | sibling 261216-nee |
| `docs/tooling.md:761-764` | "Findings, not verdicts", the clarity rule, "(ADR-0013, second amendment of 2026-12-12)" | copy and citation | ADR-0044 | sibling 261216-nee |
| `docs/templates/upstream-issue.md:11` | the brief of an upstream issue draft | copy | ADR-0030 | sibling 261216-neh |
| `docs/templates/adr.md:45-46` | the clarity rule for the aggregate subsection, "(author decision of 2026-12-12)" | copy and citation | ADR-0044 | none: no sibling item and no pending todo (see the notes) |
| `.planning/ROADMAP.md:387` | the DOC-03 row restates the clarity rule | copy | ADR-0044 | none: planning source, no sibling item and no pending todo (see the notes) |
| `.planning/PROJECT.md:117` | a Key Decisions row gives the author's reading as the reason | copy | ADR-0044 | none: sibling 261216-nek covers only line 150 (see the notes) |
| `.planning/STATE.md:134` | decision of 2026-12-12, "(ADR-0013, second amendment of 2026-12-12)" | citation | ADR-0044 | none: a record of the planning history, stays |
| `.planning/RETROSPECTIVE.md:135`, `:156` | the author confirms clarity, "model reviews give findings only" | record | ADR-0044 | none: a record (ADR-0029, rule 4) |
| `docs/adr/0013-upstream-records-and-workaround-markers.md:70` | "ADR-0030 decides the publication ... with all the amendments of this section" | citation | ADR-0030 | none: a record; ADR-0044 is reached through the update note of ADR-0030 (see the notes) |
| `docs/adr/0013-upstream-records-and-workaround-markers.md:102` | the dated update note of ADR-0013 | record | ADR-0030 | none: a record |
| `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:162` | "Amendment of 2026-12-12 (quick task 261212-hgg)" | false positive of the date pattern | none | none |
| `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:36-37` | the clarity rule, a Markdown link to ADR-0013, "second amendment of 2026-12-12" | copy and citation | ADR-0044 | sibling 261216-nel, which should repoint it to ADR-0044 and not to ADR-0030 (see the notes) |
| `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:179` | a "no" is never a verdict on clarity, which the author alone decides | use | ADR-0044 | none: a use of the rule, not a copy |
| `docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md:197` | "(ADR-0013, amendment of 2026-12-11)", a different amendment (plain issue texts) | false positive | none | none: a record |
| `docs/upstream/0035-detekt-plugin-default-language-version.md:950` | "findings only" in the account of a review | record | ADR-0044 | none: a record |

Planning history that names these phrases stays as it is (ADR-0029, rule 4): `.planning/quick/` 58 files,
`.planning/todos/` 15 files, `.planning/phases/` 2 files, `.planning/quick-batches/` 1 file, `.planning/debug/` 3 files
and `.planning/notes/` 1 file, besides this item's own plan and SUMMARY. `.planning/research/`, `.planning/seeds/`,
`.planning/spikes/`, `.claude/CLAUDE.md` and `.planning/codebase/` have no hit.

## Notes for the orchestrator

- No todo is closed (decision D-H): the source of the item is finding D-B in `261216-ano-SUMMARY.md`, and no pending todo
  holds it.
- The task ID of this item cannot be written in the two ADRs. `typos` reads `261216-ned` as the word `ned` and fails the
  Lint job and the pre-commit hook ("`ned` should be `need`, `end`, `nod`"). `_typos.toml` is governed, so this item did
  not edit it. Both records cite the batch ID `261216-nec`, which passes (see Deviations). If the author prefers the task
  ID, a pattern for `261216-ned` in `extend-ignore-re` of `_typos.toml` (governed, the author's decision) allows it, and
  both ADRs change in one word each. The sibling items `261216-nee` to `261216-nel` may meet the same finding: `typos`
  rejects the suffixes that are dictionary typos.
- `checkAdrs` passes in this worktree with an empty report. The sibling worktrees pass without ADR-0044, because 0044
  lies past their last number. The merged batch must run `mise x -- ./gradlew checkAdrs --console=plain` and find
  `build/reports/governance/adrs.txt` empty.
- `docs/adr/0029` lines 36-37 link to ADR-0013 for the clarity rule, which now lives in ADR-0044. Sibling 261216-nel
  should repoint the line to ADR-0044 and not to ADR-0030, if it takes the line.
- `docs/templates/adr.md` lines 45-46, `.planning/ROADMAP.md` line 387 and `.planning/PROJECT.md` line 117 restate the
  clarity rule, and no sibling item or pending todo covers them. A todo should take them, each citing ADR-0044.
- `.planning/STATE.md` line 134 cites the second amendment of ADR-0013, a record of the planning history.
- `docs/adr/0013` lines 70-71 still say that ADR-0030 holds all the amendments. A reader reaches ADR-0044 through the
  update note of ADR-0030.
- The predating finding on the triage sentence of `writing-for-readers` (ADR-0029 question 2) has no todo. The proposal is
  under ADR-0029 review.
- The line wrapping of `docs/adr/0044-...md` and the edited lines of ADR-0030 passed Prettier through `spotlessCheck`
  without a rewrite.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] The task ID `261216-ned` fails the typos gate**
- **Found during:** Task 1
- **Issue:** the plan prescribes the literal `261216-ned` in the origin note of ADR-0044 and in the update note of
  ADR-0030, and its gate greps for it. `typos` splits the ID and reports `ned` as a misspelling of `need`, `end` or
  `nod`, in both files, so the Lint job and the pre-commit hook fail. `_typos.toml` is a governed path that this item
  may not edit, and no inline suppression is allowed.
- **Fix:** both notes cite the quick batch `261216-nec` (which `typos` accepts and which names the batch that holds this
  item) instead of the quick task `261216-ned`. The Task 1 gate was run with that one substitution and passed. The commit
  messages keep the `docs(261216-ned)` form that the plan prescribes, because `typos` does not read them.
- **Files modified:** `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md`,
  `docs/adr/0030-upstream-publication-after-reviews-and-approval.md`
- **Verification:** `scripts/lint.sh vale typos link-cycles latin-script` passes 4 of 4 and the pre-commit hook passes.
- **Committed in:** `975244c1`

**2. [Rule 1 - Bug] Vale rejected "triages" in the Confirmation of ADR-0044**
- **Found during:** Task 1
- **Issue:** `Vale.Spelling` flags "triages" (the plan's suggested wording).
- **Fix:** reworded the sentence to "applies the meaning rule to each finding that a review returns".
- **Files modified:** `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md`
- **Verification:** Vale reports 0 errors.
- **Committed in:** `975244c1`

**Total deviations:** 2 auto-fixed (1 blocking, 1 bug). **Impact on plan:** the records cite the batch where the plan
cites the task, and one sentence of ADR-0044 reads differently from the plan's example. No rule changed.

## Issues Encountered

None besides the two findings above.

## Known Stubs

None.

## Threat Flags

None. The change adds no endpoint, no auth path, no file access and no schema.

## Verification

All commands ran from the worktree root. The Task 1 gate ran on `975244c1` and the Task 3 commands on `6a99c08e`, the
last commit (the SUMMARY is untracked).

| Command | Result | Commit |
| --- | --- | --- |
| the content part of the Task 1 gate (title, front matter, required sections and phrases of ADR-0044, the 299 kept lines of ADR-0030, the brief and its citations), run with `261216-nec` in place of `261216-ned` | `GATE1-CONTENT-OK` | `975244c1` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | `BUILD SUCCESSFUL` | `975244c1` |
| `mise x -- scripts/lint.sh vale typos link-cycles latin-script` | 4 of 4 passed (link-cycles: 117 dependencies, 72 artifacts, no cycle) | `975244c1` |
| `rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain` | `BUILD SUCCESSFUL`, empty report | `975244c1` |
| the Task 2 gate (the skill differs from the base in the citation only; one ADR line, ADR-0044) | passed | `6a99c08e` |
| `mise x -- scripts/lint.sh editorconfig typos latin-script link-cycles` | 4 of 4 passed | `6a99c08e` |
| `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL`, empty `build/reports/governance/adrs.txt` | `6a99c08e` |
| `mise x -- scripts/lint.sh` | `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial` (shell-tests included, 70 passed) | `6a99c08e` |

No Kotlin or Gradle file changed, so Qodana did not run. The pre-commit hook (format, gitleaks, reuse, typos, vale,
editorconfig) passed on both commits.

## Self-Check: PASSED

- Files: `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md`,
  `docs/adr/0030-upstream-publication-after-reviews-and-approval.md` and `.claude/skills/writing-for-readers/SKILL.md`
  exist.
- Commits `975244c1` and `6a99c08e` are ancestors of HEAD.
- The scope check holds: the two commits change only the three declared files.
