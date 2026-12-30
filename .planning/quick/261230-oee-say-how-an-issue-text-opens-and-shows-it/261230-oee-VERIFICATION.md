---
phase: quick-261230-oee
verified: 2026-12-30T11:28:25Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/skills/contribute-to-axoniq/SKILL.md"
  - ".claude/skills/upstream-contribution/SKILL.md"
  - ".claude/skills/writing-for-readers/SKILL.md"
  - ".planning/quick/261230-oee-say-how-an-issue-text-opens-and-shows-it/261230-oee-PLAN.md"
  - ".planning/quick/261230-oee-say-how-an-issue-text-opens-and-shows-it/261230-oee-SUMMARY.md"
  - "docs/templates/upstream-issue.md"
covered_digest: "v4:sha256:ea2cce4dc048dbb8c1a97e49a69333d6a74f519003479a182006ddee6e07e895"
behavior_unverified: 0
overrides_applied: 3
overrides:
  - must_have: "An agent that drafts an issue from the skills alone opens it with what came before, why it comes up now and the problem, names all cases together in the steps, and neither promises nor offers a fix"
    reason: "The author's rule of 2026-12-30 replaces the ban: a defect is reported in any case, the issue offers a pull request when the defect is critical for this repository or interesting to it, and otherwise the agent asks the author"
    accepted_by: "repository author, as reported by the orchestrating session"
    accepted_at: "2026-12-30"
  - must_have: "Read with the new texts, the published AxonIQ/AxonFramework#5446 passes, and its drafts fail at each place that the dry read names"
    reason: "Under the same rule the offer of case 9 no longer fails by itself: it depends on the weight of the defect or on the answer of the author"
    accepted_by: "repository author, as reported by the orchestrating session"
    accepted_at: "2026-12-30"
  - must_have: "The skeleton of an issue has a place for the introduction above its sections and asks for no offer of a fix"
    reason: "The skeleton keeps its optional sentence that offers to send a fix, and upstream-contribution says when to write it"
    accepted_by: "repository author, as reported by the orchestrating session"
    accepted_at: "2026-12-30"
re_verification:
  previous_status: passed
  previous_score: 6/6
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261230-oee: Verification Report

**Goal:** `writing-for-readers` no longer bans a cause in the opening and says what opens a text and what never does.
Each lesson of AxonIQ/AxonFramework#5446 has one owner, `contribute-to-axoniq` says that the REST API drops the type of
an issue, the issue skeleton agrees, and `.claude/CLAUDE.md` is what `generate-claude-md` gives.

**Verified at:** b371dd5f on `gsd/phase-4-issue-text-lessons`, against `origin/main` at 67eacd15
**Status:** passed. Three truths are met in the form that the author chose, not in the wording of the plan.
**Re-verification:** Yes, of fdb7b80b..b371dd5f, the merge of `main` included

The rules under check are instructions, so they were judged from their words. No agent drafted an issue as a trial.

## The departure from the plan

The plan bans the offer of a fix in every issue. The author replaced the ban with a rule of their own, as the
orchestrating session reports it. It stands in `upstream-contribution`, "Writing the text", lines 85 to 87, and
`contribute-to-axoniq` no longer says anything on an offer. The verifier saw the commits and not the exchange with the
author. This is no gap.

These parts describe the earlier text of 3a6d9b90:

- **PLAN:** the second, third and fifth truths (lines 24, 25 and 27), the owner table (line 92), the decisions on the
  skeleton and on the pointer (lines 112 and 113), points 2 to 4 of the action of Task 1 and its `done` (lines 169 to
  172 and 188), case 9 of the dry read (line 149), threat T-oee-03 (line 244), the source audit (line 263) and the patch
  block (lines 291 to 402). The patch no longer applies in reverse at HEAD.
- **SUMMARY:** `provides` and `key-decisions` (lines 12 and 35), coverage D1 (line 43), the accomplishments (lines 88 to
  91), case 9 (line 123), the pointer remark under the check questions (lines 152 to 153) and the ADR-0029 tables (lines
  162 and 181).

## Observable truths

| #   | Truth                                                              | Status            | Evidence                                                                                                                                                     |
| --- | ------------------------------------------------------------------ | ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 1   | A cause in one plain sentence passes, an opening with versions not | VERIFIED          | `writing-for-readers` lines 49 to 52, unchanged since the first round                                                                                        |
| 2   | An issue has the introduction and the cases together, and no offer | PASSED (override) | `upstream-contribution` lines 75 to 84. The offer follows lines 85 to 87                                                                                     |
| 3   | The published #5446 passes, and its drafts fail where named        | PASSED (override) | It has the introduction, both cases and no offer. The other places of the drafts still fail                                                                  |
| 4   | Each lesson stands as a rule in one place                          | VERIFIED          | Every text: `writing-for-readers`. Every issue, the offer included: `upstream-contribution`. The issue type: `contribute-to-axoniq`. No text still has a ban |
| 5   | The skeleton has a place for the introduction and asks no offer    | PASSED (override) | Lines 4 and 11 hold the place. Lines 41 and 42 are those of the base, with the optional offer                                                                |
| 6   | No rule on the length of a text, and no description changes        | VERIFIED          | No `description:` line is in the diff. The author confirmed `the problem in a sentence or two`                                                               |

**Score:** 6/6

## The offer against its neighbours

- **ADR-0030** has no rule on an offer in an issue. The bullet leaves its approval gate and its one pointer to the
  likely place as they are.
- **Replying in a thread**, line 123, `Offer nothing that nobody needs, and no follow-up work before somebody asks for
it`, stands under the rules of a reply. The new bullet is about the issue text, so they do not clash.
- **`contribute-to-gsd-core`** forbids code before the approval label. An offer is no code.
- **The offers in the gsd-core issues** of 2026-12-06 and 2026-12-07 were decisions of the author, which the bullet's
  `otherwise ask the author` covers.
- **The skeleton** allows one optional sentence, and the skill says when to write it.
- **The ban** stands in no live text. `git grep` finds only a decision on one draft in quick task 261207-thx.

## ADR-0029 on the files that changed

`upstream-contribution` and the skeleton answer all five questions with yes. The offer concerns every upstream project,
so its place is the skill that every upstream text loads, and not the skill of one project. `contribute-to-axoniq` is
again as at 8bb74c40. The answer for `writing-for-readers` is unchanged: its point 5, check question 5 and triage
restate ADR-0044, held by a pending todo.

## Checks at b371dd5f

- `verify.artifacts` 5 of 5, `verify.key-links` 1 of 1.
- Prettier, catalog version: passes on `upstream-contribution` and the skeleton. `contribute-to-axoniq` keeps its two
  old places.
- `scripts/lint.sh typos vale editorconfig claude-md claude-md-citations link-cycles link-anchors reuse`: 8 passed
  (Vale: 0 errors, 5 warnings in other files).
- `./gradlew spotlessCheck checkAdrs`: BUILD SUCCESSFUL.
- The diff against `origin/main` names the four files, the PLAN and the SUMMARY.

## Advisory (new scope, unevidenced)

None.

## Information (none blocks the goal)

1. `upstream-contribution` line 85 speaks of a defect. An enhancement, a feature request or a documentation gap has no
   rule on the offer.
2. `writing-for-readers` line 43: `It is also too early to write` points back past the `Reason:` sentence to a rule
   that does not use the words `too early`.
3. `writing-for-readers` line 149, Sources: `symptoms before diagnosis` is the credit for an idea and no rule.
4. The pending todo of 2026-12-23 on the meaning rule names lines 56-58, 85 and 113-116 of `writing-for-readers`. The
   places are now at line 59 onwards, line 97 and lines 127 to 131.
5. The reasons that quote the drafts of #5446 cannot be checked in the repository. The published issue fits them.

## Human verification required

None.

---

_Verifier: Claude (gsd-verifier)_
