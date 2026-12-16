---
phase: quick-261216-nef
plan: 01
subsystem: docs
tags: [adr-0029, adr-0030, adr-0044, claude-code-skills, upstream-contribution]
requires:
  - phase: ADR-0029
    provides: rule 2 (one owner, no copy) and the review question applied to the skill
  - phase: ADR-0030
    provides: the owner of the upstream process that the skill restated
provides:
  - the upstream-contribution skill on top of ADR-0030, with citations of ADR-0030, ADR-0044 and ADR-0013 instead of copies
  - the Project Skills row of .claude/CLAUDE.md regenerated from the new description
affects: [.claude/CLAUDE.md, docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md, docs/tooling.md, docs/templates/upstream-issue.md]
actuals:
  tokens: 6500
  tasks: 3
  commits: 4
tech-stack:
  added: []
  patterns: [a rule is cited at the lifecycle step where it applies, an ID of a record that does not exist yet is plain text, a kept detail keeps its reason]
key-files:
  created:
    - .planning/todos/completed/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md
  modified:
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/CLAUDE.md
key-decisions:
  - "The review brief of an upstream issue draft has one owner, ADR-0030 (part Reviews); the skill cites it without a bullet name"
  - "ADR-0044 is cited by plain-text ID only, because its file exists only after sibling 261216-ned merges"
  - "The self-contained text, verified statements and obvious answers became citations, because ADR-0030 absorbed them"
requirements-completed: []
duration: about 30 min
completed: 2026-12-16
status: complete
plan_head_before: 5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca
plan_head_after: 3d099ae1b4cebbbda4891d32a59ffef037881415
commits: 4
---

# Phase quick-261216-nef Plan 01: Make the upstream-contribution skill follow ADR-0029 Summary

**The upstream-contribution skill now says it works on top of ADR-0030 and cites ADR-0030, ADR-0044 and ADR-0013 at each lifecycle step instead of restating about a dozen rules, while every working detail that no other artifact holds stays word for word with its reason.**

## Performance

- **Tasks:** 3 of 3
- **Files:** the skill, one generated row of `.claude/CLAUDE.md`, the todo moved to `completed/`, this SUMMARY
- **Commits:** `c09131d9` (Task 1), `6fbaf5af` (Task 2), `4e6a8d9e` (Task 3, the todo), `3d099ae1` (fix of the todo, see Deviations)

## Accomplishments

- The description, the introduction and the second bullet of Start here name ADR-0030 as the base. ADR-0030 carries its
  path in a code span, ADR-0044 is a plain-text ID, and ADR-0013 is named once, for the upstream records.
- `generate-claude-md` rewrote exactly one line of `.claude/CLAUDE.md`, the upstream-contribution row of the Project
  Skills table.
- The body cites ADR-0030 with the part and, where it is outside the two bullets that 261216-ned moves, the bullet name:
  search first, plain issue texts, the approval gate, the section Contract, behaving as core, scope of a fix, step 4 of
  the pull request steps, local CodeRabbit findings, triage against the contract, widening the contract, the Discourse
  forum and the answers to maintainers. The judging of findings and the author's confirmation of clarity are cited as
  ADR-0044.
- No dated locator of the old ADR remains in the skill, and ADR-0013 is cited on one line.
- The todo is closed with an Outcome note and two new `files:` entries.

## Decisions

Planning decisions D-A to D-N applied as written.

- The text of the skill does not name a bullet for the review brief (D-A, D-J): 261216-ned moves two bullets out of
  part Reviews and keeps the brief there, so the part alone stays correct.
- The first bullet of Start here stays (D-L): it uses the pattern, the check and the reader pass of
  `writing-for-readers`, which does not link back.
- One body bullet had a line of 122 columns after the edit (the detail-tree bullet of the pull request body). The
  continuation was rewrapped with line breaks moved only, and the text is unchanged.

## Citations in the skill

Lines are those of the base skill at `5a0fe3ac`.

| Base line | Old citation | New citation | Owner and rule now cited |
| --- | --- | --- | --- |
| 3 | "on top of ADR-0013" (description) | "on top of ADR-0030" | ADR-0030, the upstream process; the row of `.claude/CLAUDE.md` follows |
| 9 | "on top of the rules of ADR-0013" | "on top of the rules of ADR-0030" | ADR-0030 |
| 16 | ADR-0013, section Publication, steps 1 to 7 and every amendment | ADR-0030 with its path; ADR-0044 by ID; ADR-0013 for the records | ADR-0030 (six parts), ADR-0044 (two rules on texts people read), ADR-0013 (records, workaround markers) |
| 24 | ADR-0013, amendments of 2026-12-06 and 2026-12-08 | "The search of ADR-0030 (part Search first)" | ADR-0030, Search first |
| 38 | ADR-0013, amendment of 2026-12-11 | "ADR-0030, part Texts for maintainers, bullet Plain issue texts" | ADR-0030, Plain issue texts |
| 47 | ADR-0013, amendment of 2026-12-12 | "ADR-0030 (part Reviews) ... and ADR-0044" | ADR-0030 part Reviews (the brief), ADR-0044 (findings judged by their meaning) |
| 53 | ADR-0013, second amendment of 2026-12-12 | same bullet as line 47 | ADR-0044 (clarity confirmed by the author alone), ADR-0030 part Reviews (the reader pass) |
| 62 | ADR-0013, amendment of 2026-11-28 | removed with its copy; covered by "approval gate of ADR-0030" and by the pointer of base line 146 | ADR-0030, bullets Verified and Answers to maintainer responses |
| 72 | ADR-0013, amendment of 2026-12-11 | "the section Contract that ADR-0030 requires (part The contract of a fix)" | ADR-0030, The section Contract |
| 75 | ADR-0013, amendment of 2026-12-11 | "(part The contract of a fix, bullet Behaves as core)" | ADR-0030, Behaves as core |
| 82 | ADR-0013, amendment of 2026-12-12 | removed with the clause on meaning | `writing-for-readers` (writing rule) and ADR-0044 |
| 86 | ADR-0013, amendment of 2026-12-08 | "(part The contract of a fix, bullet Scope of a fix)" | ADR-0030, Scope of a fix |
| 93 | ADR-0013 step 4 | "step 4 of its pull request steps" | ADR-0030, pull request steps, step 4 |
| 103 | "the second amendment of 2026-12-10" (no ID) | "(part Reviews, bullet Local CodeRabbit findings)" | ADR-0030, Local CodeRabbit findings |
| 111 | ADR-0013, amendment of 2026-12-11 | "(part The contract of a fix, bullet Triage against the contract)" | ADR-0030, Triage against the contract |
| 124 | ADR-0013, amendment of 2026-12-08 | citation dropped; the checklist stays | no citation; the checklist is the skill's own |
| 126 | ADR-0013, amendment of 2026-12-11 | folded into the approval message bullet: "(part The contract of a fix, bullet Widening the contract)" | ADR-0030, Widening the contract |
| 131 | ADR-0013, Discourse paragraph | "(part Texts for maintainers, bullet The Discourse forum)" | ADR-0030, The Discourse forum |
| 132 | ADR-0013, amendment of 2026-12-08 | removed with its copy; covered by the pointer of base line 146 | ADR-0030, Answer to an approach suggestion |
| 146 | ADR-0013, amendment of 2026-11-28 | "(part Texts for maintainers)" | ADR-0030, Answers to maintainer responses |

### Outside the skill

`git grep -n -F upstream-contribution` outside the skill, `.planning/quick`, `.planning/quick-batches`,
`.planning/phases` and `.planning/todos`, at the final commit. Every hit is in the list of the plan, so none is new.

| File and line | Verdict |
| --- | --- |
| `.claude/CLAUDE.md:443` | regenerated here |
| `.gitignore:23-27`, `scripts/doctor.sh:934`, `:945`, `:952`, `scripts/test-doctor.sh:1379` | the tracked-path allow-list, unchanged by this task |
| `.planning/REQUIREMENTS.md:213`, `.planning/RETROSPECTIVE.md:132`, `.planning/knowledge-reconciliation.md:12` | record or planning history, name no rule of the skill that moved |
| `.planning/STATE.md:163` | the todo line, path under `pending/`; the batch completion updates it |
| `.planning/STATE.md:382`, `:415` | planning history |
| `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md:18` | a record |
| `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md:28`, `:35`, `:60-61`, `:120`, `:124` | line 61 says the skill works "on top of ADR-0013"; sibling 261216-nel owns that repoint |
| `docs/upstream/0035-detekt-plugin-default-language-version.md:550`, `:605`, `:701` | a record; line 701 quotes the kept rule on an intentional-looking defect, which stays in the skill |

## Removed copies and their owners

| Base lines | Rule by subject | Owner and place | Replaced by |
| --- | --- | --- | --- |
| 24-25 | search first, add to an existing report | ADR-0030, part Search first | the pointer of the first bullet of Before drafting |
| 37-39 | the plain issue text and the sentence test | ADR-0030, Plain issue texts; the sentence test belongs to question 3 of the check of `writing-for-readers` | one citation bullet |
| 43-50 | the brief of the fact pass, the meaning criterion with the UP-0031 and UP-0032 reasons | ADR-0030 part Reviews (brief), ADR-0044 (meaning), each with its own reasons | one citation bullet |
| 51-53 | the reader pass as a separate run, findings only, the author alone confirms clarity | ADR-0044 and `docs/tooling.md` "Reviews" | the same citation bullet |
| 54, 62 | self-contained text, verified statements, no obvious answers | ADR-0030, approval gate (Self-contained, Verified) and Answers to maintainer responses | the disclosure bullet and the closing pointer |
| 74-78 | judging a behaviour of core, with the UP-0004 reason | ADR-0030, Behaves as core | one citation bullet |
| 81-82 | the clause that every part of the body makes the meaning fuller | `writing-for-readers` and ADR-0044 | the clause was deleted |
| 86 | the scope of a fix | ADR-0030, Scope of a fix | one citation bullet |
| 93-95 | Qodana with the upstream profile and a probe | ADR-0030, pull request steps, step 4 | one citation bullet |
| 103-109 | local CodeRabbit findings, out-of-scope check, triage entries | ADR-0030, Local CodeRabbit findings and Triage against the contract | one citation bullet |
| 110-114 | the findings table and the boundary rule | ADR-0030, Triage against the contract | one citation bullet |
| 125-127 | an item that widens the contract | ADR-0030, Widening the contract | a clause of the approval message bullet |
| 131-133, 146 | Discourse, an approach suggestion, answers to maintainers | ADR-0030, The Discourse forum, Answer to an approach suggestion and Answers to maintainer responses | two pointers |

## Kept working details

Each stays word for word with its reason. No other artifact holds it: the reverse `git grep -F` of the distinctive phrases
(see the ADR-0029 review) finds none outside the skill.

- The pacing of the GitHub search API, 30 and 10 requests a minute (base 24-27; plan 02-16).
- An intentional-looking defect goes first as a question (28-30; UP-0018).
- The CLA or DCO step in the plan of every pull request (31-33).
- The shape of a forum topic (40-42; forum topic 6865 of UP-0032).
- The exact footer, the only AI line, shown in the approved draft, and no Claude Code line upstream (55-58; #5338,
  #5359). ADR-0030 only requires a disclosure "in the form that the already published texts use".
- The intentional `@login` mention at draft stage (59-61).
- The measure of a pull request and the rough budget (66-70).
- The Contract written from the brief, in the template shape, kept current, and the documented limitation (71-73).
- Asking before adding behaviour and table-driven tests (79, 80).
- The parts of the body, its first paragraph and the detail tree (81-85; UP-0035), and the UP-0004 size reason (88-89).
- The plain reproduction (96-99; UP-0002) and the throwaway resource (100-102; plan 02-26).
- The endgame stopping rule (115-117; UP-0004).
- The approval message checklist (121-124), because no other artifact lists what the message carries.
- Joined paragraphs before `gh` (128-130; #5372).
- The forum post check, drafts first in a status report and short watches (137-145).

## ADR-0029 review

The three questions of the Confirmation section of ADR-0029.

| Question | Answer |
| --- | --- |
| 1. Purpose in one sentence, one reason to change? | Yes: the working details of every text or patch that goes upstream, on top of ADR-0030; it changes when a working detail of the upstream lifecycle changes. |
| 2. Every rule written only here, copied from no owner and by no other artifact? | Yes. The skill states no rule of ADR-0030, ADR-0044 or ADR-0013 in its own words. The reverse search for the phrases "30 requests a minute", "Contributor License Agreement", "Prepared with an AI coding agent", "gh pr ready", "stopping rule", "hand-wrapped", "framed as a question", "Collapse characterisation" and "what a user of the project gains" finds no copy outside the skill, the planning history and `docs/upstream/`. "one clear question" is found in `.claude/skills/writing-for-readers/SKILL.md:32` (forum topic 6865 as an example of a text that works, kept as a reason by quick task 261215-vhm) and in a note of `.planning/notes/explain-from-simple-to-complex.md:32`, which is a record. |
| 3. Every link points to the owner of something the skill uses, none back to a user, none a mere mention? | Yes. Start here points to `writing-for-readers` (pattern, check, reader pass), ADR-0030 by path (the rule), `docs/tooling.md` (commands) and the two templates (shapes). ADR-0044 and ADR-0013 are plain-text IDs. None of `docs/tooling.md`, `docs/templates/` or `writing-for-readers` names this skill, so no link points back, and `link-cycles` reports no cycle (117 dependencies from 191 links between 73 artifacts). The first bullet of Start here uses `writing-for-readers` as the layer this skill builds on (D-L). |

A "no" would be a finding, never a verdict on clarity. There was none, so no fix commit was needed.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] The Outcome note was too long for git to see the todo move as a rename**
- **Found during:** Task 3 (the gate of the numstat lines of the todo rename read 2, expected 1)
- **Issue:** the first Outcome note made the closed todo 4779 bytes against 2291 bytes of the original, below the 50 percent
  similarity that `git diff -M` needs, so the move showed as a delete and an add.
- **Fix:** the Outcome note was shortened to one paragraph that still names 261216-nef, ADR-0030, ADR-0044, ADR-0013 and
  the SUMMARY; the todo is now 3801 bytes and `git diff -M --numstat` shows `18 0` as one rename.
- **Files modified:** `.planning/todos/completed/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md`
- **Verification:** the Task 3 gate and the full lint pass on the final commit.
- **Committed in:** `3d099ae1`

---

**Total deviations:** 1 auto-fixed (1 bug in a deliverable of this task)
**Impact on plan:** none on the skill; the todo record is shorter than first written.

## Issues Encountered

None.

## Notes for the orchestrator

- `.claude/CLAUDE.md` changed in one generated row only, written by `generate-claude-md` (the regeneration printed
  `"action": "updated"` with an empty `sections_fallback`; `git diff --numstat` shows `1 1`). Sibling 261216-nei edits
  the hand-written part of the same file, so the claude-md step should run again on the merged tree.
- The ADR-0044 citations (two lines) are plain-text IDs and are correct once 261216-ned merges. The citation
  "ADR-0030 (part Reviews)" for the brief matches the bullet that 261216-ned keeps there.
- The copies of ADR-0030 rules in `docs/tooling.md` and the two upstream templates belong to 261216-nee and 261216-neh.
  ADR-0043:61 ("on top of ADR-0013") belongs to 261216-nel.
- `checkAdrs` is not part of this item's gates; the full `scripts/lint.sh` passed on the committed tree.
- No governed path changed. STATE.md is unchanged. The SUMMARY is not committed.

## Verification

Every command ran from the worktree root through `mise x --`. Gate scripts are in the private log directory of the run.

| Command | Result | Commit |
| --- | --- | --- |
| `env -i PATH HOME GSD_HOME=<empty dir> node <main checkout>/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` | `"action": "updated"`, empty `sections_fallback`; `git diff --numstat` of `.claude/CLAUDE.md` is `1 1` | before `c09131d9` |
| Task 1 gate: description, introduction and Start here phrases, no path of ADR-0013 or ADR-0044, regenerated row, one changed line, no body line over 120 columns, Prettier 3 on standard input `diff`, `mise x -- ./gradlew spotlessCheck --console=plain -q`, `mise x -- scripts/lint.sh claude-md link-cycles typos latin-script editorconfig` | exit 0; 5 lint steps passed | `c09131d9` |
| Task 2 gate: no dated locator, ADR-0013 on 1 line and ADR-0044 on 2, 13 new citations and 35 kept details present, 15 removed copies absent, headings equal the base, Prettier `diff`, `mise x -- scripts/lint.sh link-cycles typos latin-script editorconfig` | exit 0 after the 122-column line was rewrapped; 4 lint steps passed | `6fbaf5af` |
| Task 3 gate: todo in `completed/` and gone from `pending/`, one Outcome note with the five names, two `files:` entries, one rename with no deleted line, at least 3 commits of the item, no file changed outside the plan, SUMMARY status and six headings, description and CLAUDE.md numstat as in Task 1, `mise x -- ./gradlew spotlessCheck --console=plain -q`, `mise x -- scripts/lint.sh` | exit 0; first run failed the rename check, fixed by `3d099ae1`; final run: `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, claude-md "7 sections equal what generate-claude-md writes (GSD 1.24.0)", link-cycles "117 dependencies from 191 links between 73 artifacts, no cycle" | `3d099ae1` |
| `git grep -n -F upstream-contribution` outside the skill and the planning history | every hit is in the list above | `3d099ae1` |

No Kotlin or Gradle file changed, so `scripts/qodana.sh` and the module checks did not run (section 3 of
`verify-touched-modules`).

## Self-Check: PASSED

The created todo and the edited skill exist, the four commits are ancestors of HEAD, and the SUMMARY is the only
untracked file.
