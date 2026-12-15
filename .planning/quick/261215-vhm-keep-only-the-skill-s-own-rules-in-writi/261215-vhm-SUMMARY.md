---
phase: quick-261215-vhm
plan: 01
subsystem: tooling
tags: [skills, writing-for-readers, upstream-contribution, adr-0029]
requires: []
provides:
  - writing-for-readers holds only its own writing discipline and links to no other document
  - forum topic shape and the pull request first-paragraph sentence stated by upstream-contribution
affects: [writing-for-readers, upstream-contribution]
actuals:
  tokens: 1800
  tasks: 3
  commits: 3
plan_head_before: 411fae9a9b27400c9963a6a39919fb319cb8241a
plan_head_after: b6365fd15b36943005ff02702873896a07dce485
tech-stack:
  added: []
  patterns: [one owner per rule (ADR-0029 rule 2)]
key-files:
  created: []
  modified:
    - .claude/skills/writing-for-readers/SKILL.md
    - .claude/skills/upstream-contribution/SKILL.md
key-decisions:
  - "By kind of text: the issue, pull request body, forum topic and ADR section shapes go; the reply bullet, the README or documentation page bullet and the closing paragraph stay"
  - "The forum topic shape moves to upstream-contribution, because no document stated it"
  - "The findings-only rule goes from all four places in the skill; the brief's own no-verdict sentence stays"
requirements-completed: [AIDEV-02, UPS-03]
duration: 20 min
completed: 2026-12-15
status: complete
---

# Phase quick-261215-vhm Plan 01: Keep only the skill's own rules in writing-for-readers Summary

**writing-for-readers now holds its own writing discipline only (reader line, pattern with detail tree, check, reader-pass brief, triage) and links nowhere; the forum topic shape and the pull request first-paragraph sentence moved to upstream-contribution, and every other removed copy is stated by its owner.**

## Performance

- **Duration:** 20 min
- **Started:** 2026-12-15T15:36:00Z (approximate)
- **Completed:** 2026-12-15T15:57:00Z
- **Tasks:** 3
- **Files modified:** 2

## Accomplishments

- Removed four shapes, four findings-only passages, the reader-pass process and one source entry from `writing-for-readers`, each after an owner check.
- Added the two rules that no owner stated (forum topic shape, pull request first paragraph) to `upstream-contribution` first.
- Kept the reason citations, the brief word for word and the triage with its four bullets; the one wording change is "to either request" to "to the request".

## Task Commits

1. **Task 1: Move the forum topic shape to its owner and out of the skill** - `b6d4954b` (docs)
2. **Task 2: Remove the other three shapes, adding the missing pull request sentence first** - `42a1dda7` (docs)
3. **Task 3: Remove the copies of the review rules** - `b6365fd1` (docs)

## Removed copies and their owners

| # | Removed from `writing-for-readers` | Owner | Where the owner states it |
|---|---|---|---|
| 1 | Upstream issue shape (By kind of text) | ADR-0013 and the issue template | `docs/adr/0013-upstream-records-and-workaround-markers.md` lines 325-329 (bullet Plain issue texts, amendment of 2026-12-11); `docs/templates/upstream-issue.md` lines 13-17 (shape and the issue-form sentence). Also `upstream-contribution` section Writing the text, first bullet. No owner edit |
| 2 | Forum topic shape (By kind of text) | `upstream-contribution` | Stated by no document (`git grep 'one clear question'` found only the skill and planning records). Added as a bullet of section Writing the text in `.claude/skills/upstream-contribution/SKILL.md`, with its reason (topic 6865 of UP-0032) |
| 3 | Pull request body first-paragraph sentence (By kind of text) | `upstream-contribution` | Body bullet of section Size and scope of a fix pull request named the parts but not the first paragraph. Added "Its first paragraph says what a user of the project gains." to that bullet |
| 4 | ADR section for readers bullet (By kind of text) | ADR template | `docs/templates/adr.md` lines 31-46 (paragraph Coming from aggregates: one concrete moment, reads on its own; placement checked by `scripts/adr/shape-check.sh`). No owner edit |
| 5 | Findings-only rule, introduction paragraph (old lines 11-12) | ADR-0013 and `docs/tooling.md` | `docs/adr/0013-upstream-records-and-workaround-markers.md` lines 351-357 (second amendment of 2026-12-12); `docs/tooling.md` lines 760-765 (paragraph Findings, not verdicts). No owner edit |
| 6 | Findings-only rule, bridge sentence after the check (old line 100) | same as 5 | same as 5 |
| 7 | Findings-only rule, opening of Reader pass in the reviews (old lines 105-106) | same as 5 | same as 5 |
| 8 | Findings-only rule, last bullet of Not this skill (old line 143) | same as 5 | same as 5 |
| 9 | Reader-pass process: the fresh agent and Codex each run it apart from the fact check, text and one reader line only (old lines 104-105) | `docs/tooling.md` | lines 737-758 (paragraph The reader pass and its commands). No owner edit |
| 10 | Bug-writing-guidelines (Mozilla) source entry | none needed (source credit of the removed issue shape) | Its ideas were the issue shape of row 1 |

## Kept By kind of text bullets

- Reply in a running thread: the order of a reply and what to cut. No other document states it, so it is a writing rule of this skill.
- README or documentation page: choosing the kind of page for the reader (Diataxis). `docs/templates/doc-page.md` has no kind-of-page rule, so it stays. The Simon Tatham and Diataxis sources stay with the rules they back.
- Closing paragraph (texts read in order versus skimmed, and when headings are needed): a writing rule that no other document states.

## Pointing documents and description check

Read only, none edited:

- `docs/tooling.md` Reviews: the bullet that gives these texts the reader pass, and The reader pass, which names the section Reader pass in the reviews as the place of the brief and the triage rule. Still correct: the section keeps that name and both contents.
- ADR-0013 lines 348, 353, 456 and 459: describe the skill as holding the reader pass and stating the meaning criterion. Still correct. Line 459 says the skill "follows" the findings-only amendment; the brief keeps its no-verdict sentence, so that stays true.
- ADR-0014 section Project skill for texts people read: "the writing discipline, the check before a draft is shown and the reader pass". Still correct.
- `upstream-contribution`: the Start here bullet and the reader-pass bullet point at the skill by what stays. Still correct.
- Front-matter description of both skills is byte-equal to HEAD 84985292, and `.claude/CLAUDE.md` and `docs/` are unchanged (`git diff --quiet 84985292 -- .claude/CLAUDE.md docs/`). The `claude-md` lint step passes; `generate-claude-md` was not run.

## ADR-0029 review question

`writing-for-readers`:

1. Purpose in one sentence with one reason to change: yes (the writing discipline for texts a person reads).
2. Every rule written only here, copied from no owner: yes by the plan's decision. One point to note for the author: the todo's audit also listed the meaning criterion of the triage (ADR-0013, amendments of 2026-12-12) as a copy; the plan keeps the triage as the skill's own rule, with its ADR citation as a reason citation. It predates this plan and no pending todo owns it separately.
3. Every link points to an owner it uses: yes, the skill has no link, no `docs/` path and no skill path (`link-cycles` passes).

`upstream-contribution`:

1. Purpose in one sentence: yes.
2. Every rule written only here: no, predating. It copies the amendments of ADR-0013 and the reader pass of `docs/tooling.md` (for example the bullets on the issue brief and the reader pass of section Writing the text, and the findings rules of Verification). Owner todo: `.planning/todos/pending/2026-12-14-make-the-upstream-contribution-skill-follow-adr-0029.md`. The two rules added here (forum topic shape, pull request first paragraph) are written once, in this skill, and copied nowhere.
3. Every link points to an owner it uses: no, predating, the same todo owns it (mentions of ADR-0013, `docs/tooling.md` and the templates, and the Start here pointer to `writing-for-readers`). This plan added no link.

Copies of the triage criterion in `docs/tooling.md` belong to `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md`. The description of topic 6865 in Why is an example kept as a reason, not a copy of the new forum topic rule. Each "no" is a finding, never a verdict on clarity.

## Deviations from Plan

None - plan executed exactly as written. Two small notes:

- Commit trailers use `Co-Authored-By: Claude Sonnet 5.5`, the attribution the session names, not the Opus trailer of the dispatch constraints.
- `git diff 84985292..HEAD` also lists the quick PLAN.md, because the plan commit `411fae9a` sits above 84985292; against the plan base `411fae9a` only the two skill files differ.

## Issues Encountered

None.

## Known Stubs

None.

## Threat Flags

None. The change moves Markdown prose between two project skills.

## Verification

- `! grep ... '^- Forum topic:' ...` and the positive gates of Task 1 (skill count of `one clear question` is 1, upstream-contribution has it): pass, on `b6d4954b`.
- The Task 2 gates (three shape bullets and the Mozilla source gone; the reply bullet, the README bullet, `read in order`, Tatham and Diataxis kept; the first-paragraph sentence present): pass, on `42a1dda7`.
- The Task 3 gates (review-rule copies gone; `target size to the request.`, the paste sentence, `Give no overall verdict`, `Triage is one rule` and the four triage bullets present; no `](`, `` `docs/ `` or `.claude/skills/` in the skill; both descriptions equal to HEAD 84985292; `git diff --quiet 84985292 -- .claude/CLAUDE.md docs/`): pass, on `b6365fd1`.
- `npx --yes prettier@3.10.2 --check .claude/skills/writing-for-readers/SKILL.md .claude/skills/upstream-contribution/SKILL.md`: all files use Prettier code style, on `b6365fd1` (check only, no `--write`).
- `mise x -- scripts/lint.sh link-cycles claude-md typos latin-script` after Tasks 1 and 2: 4 steps, 4 passed.
- `mise x -- scripts/lint.sh`: 14 steps, 14 passed, 0 failed, 0 skipped, exit 0, on the committed clean tree `b6365fd1`.
- `mise x -- ./gradlew spotlessCheck --console=plain`: `BUILD SUCCESSFUL`, exit 0, on `b6365fd1`.
- Qodana and `checkAdrs` not run: no Kotlin, Gradle or ADR file changed (`verify-touched-modules`).

## Self-Check: PASSED

- FOUND: `.claude/skills/writing-for-readers/SKILL.md`, `.claude/skills/upstream-contribution/SKILL.md`
- FOUND commits: `b6d4954b`, `42a1dda7`, `b6365fd1` (ancestors of HEAD); `git rev-list --count 411fae9a..HEAD` is 3.
