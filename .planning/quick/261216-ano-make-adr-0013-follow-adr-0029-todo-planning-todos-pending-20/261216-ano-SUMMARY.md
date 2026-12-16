---
phase: quick-261216-ano
plan: 01
subsystem: docs
tags: [adr, adr-0029, upstream, publication, advisory]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this split applies to ADR-0013
provides:
  - ADR-0030, the upstream publication process, one statement of each rule with its dated reason
  - ADR-0031, the dependency-update advisory with its options, consequences and confirmation
  - ADR-0013 narrowed to records, two-way markers and checkUpstreamRecords
affects: [docs/tooling.md, upstream-contribution skill, upstream templates, mise.upstream.toml, renovate.json5]
actuals:
  tasks: 3
  commits: 3
tech-stack:
  added: []
  patterns: [one ADR per reason to change, reason citations as plain-text IDs]
key-files:
  created:
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
    - docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md
    - .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md
  modified:
    - docs/adr/0013-upstream-records-and-workaround-markers.md
key-decisions:
  - "ADR-0030 for publication and ADR-0031 for the advisory (D-A)"
  - "The two rules of 2026-12-12 move into ADR-0030 with their written scope (D-B)"
  - "ADR-0030 owns the fact-pass brief of an issue draft; the reader-pass brief stays with its skill (D-C)"
requirements-completed: []
duration: about 50 min
completed: 2026-12-16
status: complete
plan_head_before: 4cfa74a83a0752f078d637a60b10ce1e176dfaab
plan_head_after: 25f911befb36827d2305708b4b9cf85c99d64080
commits: 3
---

# Phase quick-261216-ano Plan 01: Make ADR-0013 follow ADR-0029 Summary

**ADR-0013 now decides only records, two-way markers and `checkUpstreamRecords`; the publication process with all its dated amendments lives in ADR-0030 and the dependency-update advisory in ADR-0031.**

## Performance

- **Tasks:** 3 of 3
- **Files:** 3 ADRs, 1 todo moved, this SUMMARY
- **Commits:** `e442a3b6` (Task 1), `733cf1d0` (Task 2), `25f911be` (Task 3 todo move)

## Accomplishments

- ADR-0031 holds the advisory paragraph verbatim, its three options and their Pros and Cons, the three consequences, the
  confirmation and the mise-key rule with its reason (UP-0019, 2026-12-01).
- ADR-0030 states the publication process once, in six parts (approval gate, search first, texts for maintainers,
  reviews, pull request steps, contract of a fix), each rule with the dated event that prompted it and no amendment
  history. It links ADR-0013 only, for the record, the section Prior reports and `reported`.
- ADR-0013 keeps Records and markers (byte-identical to 39501581), the two-way marker subsection, Confirmation and
  Considered Options minus exactly the advisory parts, one pointer sentence under each of the two old headings, a new
  date and a dated update note. `docs/adr/` runs 0001 to 0031.
- The todo is in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: ADR-0031 complete, ADR-0030 with the approval gate, ADR-0013 narrowed outside the Publication body** -
   `e442a3b6` (docs)
2. **Task 2: the remaining publication rules into ADR-0030, the Publication body out of ADR-0013** - `733cf1d0` (docs)
3. **Task 3: close the todo** - `25f911be` (docs; the SUMMARY is left to the orchestrator)

## Decisions

- **D-A.** Both ADRs were created. The advisory is a purpose of its own under rule 1 of ADR-0029, and `checkAdrs`
  needs the numbering without a gap across the batch. The coupling it leaves: the `product` key of a record names the
  version sources that the advisory compares, and ADR-0031 links ADR-0013 for it. A new pin source therefore changes the
  Records bullet of ADR-0013 and the advisory paragraph of ADR-0031 together. The kept Records bullet still says "which
  is what the advisory matches" (see the review below).
- **D-B.** The two rules of 2026-12-12 moved into ADR-0030 as the bullets "Findings judged by their meaning" and
  "Clarity confirmed by the author alone", with their written scope, which covers decision documents, ADR sections and
  documentation pages. Finding for question 1 of ADR-0029 (below), proposal: a later task gives these two rules, which
  govern every text people read, their own ADR, and ADR-0030 then cites it for the part that concerns upstream texts.
- **D-C.** ADR-0030 owns what the brief of a fact pass on an upstream issue draft asks (inside "Findings judged by their
  meaning"). The reader-pass brief is not written in ADR-0030; it stays with the project skill that owns it. The copies
  in the tooling page, the upstream-contribution skill and the issue template are repointed by their own pending todos.

## Move map

Source lines are those of ADR-0013 at 39501581. "Verbatim" means the wording was kept, "merged" that amendments were
folded into the current form of the rule.

| Source in ADR-0013 at 39501581 | Destination | Form |
| --- | --- | --- |
| Context, 17-19, reminder clause | ADR-0031 Context | merged |
| Context, 17-19, when a defect is reported | ADR-0030 Context | merged; ADR-0013 keeps "how records and code stay consistent" |
| Driver, 25 (update surfaces workarounds) | ADR-0031 Decision Drivers | verbatim |
| Driver, 26 (approval before a third party) | ADR-0030 Decision Drivers | verbatim |
| Considered Options, 33-34 | ADR-0031 Considered Options | split into three bullets, named as the Pros and Cons headings |
| Decision Outcome, 39-40 | ADR-0013 (records and markers) and ADR-0031 (reminder half) | reason cut in two |
| Records and markers, 42-67 | ADR-0013 | unchanged |
| Advisory paragraph, 71-79 | ADR-0031 Decision Outcome | verbatim; ADR-0013 keeps heading plus one pointer |
| Approval and draft paragraph, 83-89 | ADR-0030, The approval gate | merged; the list of the first published batch and the per-record statuses dropped, each record holds its own |
| Discourse paragraph, 91-97 | ADR-0030, Texts for maintainers, "The Discourse forum" | merged, with its reason of 2026-11-25 |
| Pull request intro, 99-101 | ADR-0030, Pull request steps, opening sentence | merged, reason 2026-11-27 |
| **Fork.** (103) | ADR-0030 step 1 | verbatim |
| **Search first.** (105) | ADR-0030 step 2 | merged with part Search first and "Shared code first" |
| **Code style.** (108) | ADR-0030 step 3 | verbatim |
| **Inspection.** (111) | ADR-0030 step 4 | merged with "Inspection profile" (274) |
| **Review rounds.** (117) | ADR-0030 step 5 and Reviews, "Fresh agent" | merged; the scope stop is a pointer to The contract of a fix |
| **Final review.** (123) | ADR-0030 step 6 | verbatim |
| **Publication.** (125) | ADR-0030 step 7, The approval gate, "Re-requested review" | merged |
| Maintainer responses, 129-150 | ADR-0030, Texts for maintainers, "Answers to maintainer responses"; approval, self-containment, verification and disclosure sentences once in The approval gate | merged, reason AxonIQ/axoniq-framework#811 (UP-0003) |
| Search-first paragraph, 152-169 | ADR-0030, Search first (scope, existing report, record) and Reviews "Fresh agent" (the rest of the checklist) | merged; what Prior reports holds and `reported` stay in ADR-0013 Lifecycle, linked |
| Backfill of 18 records, 168-169 | ADR-0013 More Information (2026-12-06 entry) | records history stays; ADR-0030 cites it once as reason |
| Local CodeRabbit review, 171-187 | ADR-0030 Reviews, "Local CodeRabbit review" and "The CodeRabbit CLI and its version" | merged |
| Four free-only facts and URLs, 189-205 | ADR-0030 More Information | verbatim, as evidence of 2026-12-06 |
| Case in point CodeRabbit #5374, 207-208 | ADR-0030 Reviews, reason of the CodeRabbit review | merged |
| **Issue texts.** (213) | ADR-0030, Texts for maintainers, "Plain issue texts" | merged with 325; end-to-end check kept; reasons #5379 (UP-0026) and #7040 (UP-0025) |
| **Search right before each text.** (223) | ADR-0030 Search first, "Again before each text" | merged |
| **Answer to an approach suggestion.** (229) | ADR-0030 Texts for maintainers | merged |
| **Scope of a fix.** (235) | ADR-0030 The contract of a fix | merged |
| **Shared code first.** (240) | ADR-0030 The contract of a fix and step 2 | merged |
| **Stop and ask about scope.** (244) | ADR-0030 The contract of a fix and step 5 | merged |
| **Re-requested review.** (249) | ADR-0030 Texts for maintainers and step 7 | merged |
| **CodeRabbit version.** (253) | ADR-0030 Reviews, "The CodeRabbit CLI and its version" | merged |
| Codex second opinion, 261-269 | ADR-0030 Reviews, "Codex second opinion" | merged, with the OpenAI approval of 2026-12-10 |
| **Inspection profile.** (274) | ADR-0030 step 4 | merged |
| **Local CodeRabbit findings.** (279) | ADR-0030 Reviews, "Local CodeRabbit findings" | merged; the scope check goes to Triage against the contract |
| **Contract of a fix.** (292) | ADR-0030 The contract of a fix, "The section Contract" | merged; the clause on records without the section names UP-0001, UP-0020 and UP-0022 only, since UP-0004 and UP-0025 have it |
| **Triage against the contract.** (306) | ADR-0030 The contract of a fix | merged |
| **Widening the contract.** (314) | ADR-0030 The contract of a fix | merged |
| **Behaves as core.** (317) | ADR-0030 The contract of a fix | merged |
| **Plain issue texts.** (325) | ADR-0030 Texts for maintainers, "Plain issue texts" | merged with 213 |
| **Review brief for an issue draft.** (330) | ADR-0030 Reviews, "Findings judged by their meaning" | merged in the wording of 2026-12-12 |
| Meaning rule, 337-349 | ADR-0030 Reviews, "Findings judged by their meaning" | merged, scope kept (D-B); the "replaces" wording dropped |
| Clarity rule, 351-365 | ADR-0030 Reviews, "Clarity confirmed by the author alone" | merged; calibration as reason, reader-test removal and the kept shape check |
| Consequences, 370-371, 373-374, 375-376 | ADR-0031 Consequences | verbatim |
| Consequences, 372 clause, 379 | ADR-0030 Consequences | merged; ADR-0013 keeps "the same data feeds the documentation site" |
| Consequences, 369, 377-378 | ADR-0013 | unchanged |
| Confirmation, 386-387 (shell test, CI job) | ADR-0031 Confirmation | verbatim |
| Confirmation, 383-385, 388 | ADR-0013 | unchanged |
| Pros and Cons, 397-411 | ADR-0031 | verbatim; subsection Records and two-way markers stays |
| More Information, 415 | ADR-0013 (D-33, D-45, UPS-01, UPS-02), ADR-0031 (D-32, UPS-04), ADR-0030 (UPS-03) | split |
| More Information, 416 (templates line) | dropped | the record template is named in the Records bullet; neither new ADR names a template |
| More Information, 417-418 (revisit) | ADR-0031 (advisory half), ADR-0030 (gate half) | verbatim, split |
| More Information, 419-430, 435-459 (history entries) | dropped | git keeps them, the new ADRs cite the dates as reasons |
| More Information, 431-434 | ADR-0013 | kept for its records part only |
| More Information, 460-461 (skill pointer) | dropped | a mention, ADR-0029 question 3 |
| Change of 2026-12-01 (427-430) | ADR-0031 Decision Outcome, mise-key sentence | reason of the rule |

## ADR-0029 review

**ADR-0013.** Purpose: upstream defects are records with two-way workaround markers that `checkUpstreamRecords` checks.

1. One purpose, one reason to change: yes. It changes when the record format, the marker rules or the check change.
2. Every rule written only here, copied from no owner and by no other artifact: yes for its own text. Copies of its
   record rules in other artifacts are in the citation table and belong to the pending todos for the record template and
   the tooling page.
3. Every link points to an owner of something used, none back to a user, none a mention: no. Finding: the kept Records
   bullet says that the `product` key "is what the advisory matches", which mentions ADR-0031's subject. Kept rules are
   not reworded in this item. Proposal: drop that clause in the same change that repoints the record template, because
   ADR-0031 already links ADR-0013 for the key. ADR-0013 links no new ADR; it cites both by plain-text ID.

**ADR-0030.** Purpose: the process by which an upstream text or patch is searched for, reviewed and published.

1. Yes for the upstream process, no for two rules: "Findings judged by their meaning" and "Clarity confirmed by the
   author alone" cover texts that never leave the repository (decision documents, ADR sections, documentation pages).
   Finding, proposal: a later task moves those two rules into an ADR of their own (D-B). This item may use no other
   number.
2. Yes. The rules are written only here and copied from no owner; ADR-0030 links ADR-0013 for the record, the section
   Prior reports and `reported` instead of restating them. Copies in other artifacts are listed below.
3. Yes. One link target, ADR-0013, the owner of the record format that the gate uses. No back link points to a user and
   no document, skill or template is named.

**ADR-0031.** Purpose: a dependency update names the workarounds that it may make removable.

1. Yes. It changes when the update flow or the advisory script changes.
2. Yes. The `product` key, the `status` and Removal criteria are used through a link to ADR-0013, not restated.
3. Yes. One link target, ADR-0013, the owner of the record format that the advisory reads.

## Citations of moved rules

Ordinary artifacts and other ADRs that cite ADR-0013, found with
`git grep -n -F -e 'ADR-0013' -e '0013-upstream-records' -- ':!docs/adr/0013-upstream-records-and-workaround-markers.md'`.
Lines are as of `733cf1d0`. A governed path is marked G, a line inside the generated sections of `.claude/CLAUDE.md` is
marked GEN (owner: the skill description, ADR-0028).

| File:line | Cited rule | Now in | Repointing todo |
| --- | --- | --- | --- |
| `.claude/CLAUDE.md:299` GEN | markers and `checkUpstreamRecords` | stays in ADR-0013 | none (source: `.planning/codebase/ARCHITECTURE.md:88`) |
| `.claude/CLAUDE.md:443` GEN | upstream text or patch working details, "on top of ADR-0013" | ADR-0030 | upstream-contribution skill (its `description`) |
| `.claude/skills/upstream-contribution/SKILL.md:3` | the same description | ADR-0030 | upstream-contribution skill |
| `.claude/skills/upstream-contribution/SKILL.md:9,16` | section Publication, steps 1 to 7 | ADR-0030 | upstream-contribution skill |
| `.claude/skills/upstream-contribution/SKILL.md:24,38,47,53,62,72,75,82,86,93,111,124,126,131,132,146` | search first, plain issue text, meaning rule, clarity rule, no obvious answers, contract, scope, Qodana step 4, triage, re-request, widening, Discourse, approach suggestion, answers | ADR-0030 | upstream-contribution skill |
| `.claude/skills/writing-for-readers/SKILL.md:111` | meaning criterion of the triage | ADR-0030 | none (its todo is completed; the line still cites ADR-0013) |
| `.github/SECURITY.md:84` G | records and markers, and "published upstream after the author's approval" | ADR-0013 (records, markers) and ADR-0030 (approval) | none |
| `.planning/STATE.md:134,162,230,247,254,255,338,362` | clarity rule, the todo, and the quick tasks of Publication amendments | ADR-0030 (clarity rule, amendments), the todo is closed | none |
| `.planning/codebase/ARCHITECTURE.md:88` | markers | stays in ADR-0013 | none |
| `.planning/codebase/CONCERNS.md:11` | markers | stays in ADR-0013 | none |
| `.planning/codebase/CONVENTIONS.md:344` | markers and the check | stays in ADR-0013 | none |
| `.planning/codebase/STRUCTURE.md:35` | upstream records | stays in ADR-0013 | none |
| `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt:32` G | section Prior reports required past `open` | stays in ADR-0013 | none |
| `docs/adr/0004-gsd-configuration.md:459` | approval of the Codex lane (2026-12-10) | ADR-0030 | none (ADR, a record) |
| `docs/adr/0014-claude-code-skills-and-mcp-servers.md:172` | the skill `upstream-contribution` "on top of ADR-0013" | ADR-0030 | none (ADR, a record) |
| `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:40` | markers | stays in ADR-0013 | none |
| `docs/adr/0026-one-narrow-decision-model-per-slice.md:81,169` | markers | stays in ADR-0013 | none |
| `docs/adr/0027-axon-held-at-5-4-1-until-5-4-3.md:95` | the dependency-update advisory | ADR-0031 | none (ADR, a record) |
| `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:19,37,117` | clarity rule (37), the others cite ADR-0013 as an example | ADR-0030 (37) | none (ADR, a record) |
| `docs/adr/0030-upstream-publication-after-reviews-and-approval.md` | the record format, Prior reports, `reported` | stays in ADR-0013 | none (new) |
| `docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md` | the `product` key, `status`, Removal criteria | stays in ADR-0013 | none (new) |
| `docs/templates/upstream-issue.md:5,9,10,14` | Discourse, Codex, disclosure, plain issue text, review brief | ADR-0030 | upstream issue template |
| `docs/templates/upstream-record.md:49,51,54,58,66,67,86,115,126,130,134` | Codex, disclosure, local CodeRabbit review, Contract, approach suggestion, plain issue text, findings | ADR-0030 | upstream record template |
| `docs/tooling.md:88,660,665,733,763,1047,1066,1105` | local review, clarity rule, meaning rule, CodeRabbit CLI alone, findings | ADR-0030 | tooling page |
| `mise.upstream.toml:2` | the CodeRabbit CLI pin, "ADR-0013, Publication" | ADR-0030 | none |
| `renovate.json5:114` G | the CodeRabbit CLI version of the opt-in environment | ADR-0030 | none |
| `scripts/lint.sh:620` | the plain-text citation example | an example, not a rule | none |

Records, which keep their citations (ADR-0029 rule 4; links out of a record are reason citations):

- `docs/upstream/`: 19 files, 68 lines.
- `.planning/todos/`: 21 files, 80 lines.
- `.planning/debug/`: 4 files, 12 lines.
- `.planning/quick/`: 149 files, 1241 lines (before this SUMMARY).
- `.planning/quick-batches/`: 2 files, 2 lines.
- `.planning/phases/`: 12 files, 24 lines.
- `.planning/RETROSPECTIVE.md`: 1 file, 3 lines; `.planning/notes/`: 1 file, 1 line.
- `.planning/REQUIREMENTS.md`, the milestone audits and the knowledge reconciliation log: no hit.

## Notes for the orchestrator

- **ADR numbering.** `checkAdrs` passed in this worktree because 0030 and 0031 follow 0029. A sibling worktree that holds
  0032 to 0035 without these two fails it alone until 0030 and 0031 are merged; the merged batch has 0001 to 0035.
- **STATE.md lines that cite moved rules:** 134 (the clarity rule of 2026-12-12, now in ADR-0030), 162 (the pending todo
  line, now closed and in `completed/`), and the quick-task rows 230, 247, 254, 255, 338 and 362, which name the
  amendments that now live in ADR-0030. STATE.md was not edited. No pending todo covers it.
- **Governed paths among the citations:** `.github/SECURITY.md`, `renovate.json5` and `UpstreamRecordCheck.kt`. None was
  edited; the first two need a later change that the author approves.
- **Citations that no pending todo covers:** `.claude/skills/writing-for-readers/SKILL.md:111`, `.github/SECURITY.md:84`,
  `mise.upstream.toml:2`, `renovate.json5:114`, `.planning/STATE.md`, and the ADR lines in the table (records).
- **Hazard.** `docs/tooling.md`, the two skills and the two templates still say "ADR-0013, amendment of ..." and
  "ADR-0013 prescribes under Publication"; those pointers are stale until their pending todos run.
- **Landing of the dates.** ADR-0013 carries the date 2026-12-16 and a dated update note; ADR-0030 and ADR-0031 carry
  2026-12-16.

## Deviations from Plan

**1. [Rule 3 - Blocking] One gate item of Task 1 cannot hold before Task 2**
- **Found during:** Task 1
- **Issue:** the gate expects zero quick-task IDs of the moved amendments in ADR-0013 (`2612(04-t8e|06-qr3|...)`). Five
  of them sit in the body of the section Publication, which Task 2 removes, so the item was 5 after Task 1.
- **Fix:** Task 1 was committed with that item open and every other gate item green; the item was 0 after Task 2, and the
  whole Task 1 gate was run again on the Task 2 content.
- **Commit:** `e442a3b6`, `733cf1d0`

**2. [Rule 1 - Format] Prettier formatting of the ADR files**
- **Found during:** Task 2
- **Issue:** `spotlessCheck` failed on the Markdown of ADR-0030 and ADR-0013 after the second commit content was composed.
- **Fix:** `spotlessApply`, then every gate again, before the commit.
- **Commit:** `733cf1d0`

**Total deviations:** 2 (one blocked gate item, one formatting fix). **Impact:** none on the result.

## Issues Encountered

None.

## Known Stubs

None.

## Verification

All commands ran from the worktree root through `mise x --`; the content they ran on is the final committed ADR content
of `25f911be` (this SUMMARY is the only uncommitted file).

- Task 1 gate script (the plan's literals, section diffs against 39501581, `checkAdrs`, `spotlessCheck`,
  `scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles`): every item passed on `733cf1d0` content,
  after the Task 2 content; the item of Deviation 1 was 5 on `e442a3b6` and 0 on `733cf1d0`.
- Task 2 gate script (amendment paragraphs 0, Publication body 2 lines, distinctive literals out of ADR-0013 and into
  ADR-0030, no amendment phrase and no pointer to applying documents in the new ADRs, section diffs empty): all passed
  on `733cf1d0`.
- `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL` on `25f911be`.
- `mise x -- scripts/lint.sh`: see the line below.

  `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial` on `25f911be`, exit 0. The `claude-md` step printed the
  notice that it used the GSD of the main checkout, because this worktree has no GSD installation; it passed.

## Self-Check: PASSED

The three ADR/todo files exist, and `e442a3b6`, `733cf1d0` and `25f911be` are ancestors of HEAD. `git rev-list --count
4cfa74a8..HEAD` is 3, the value in the frontmatter.
