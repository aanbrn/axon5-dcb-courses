---
phase: quick-261214-nzs
plan: 01
subsystem: tooling
tags: [writing-for-readers, upstream-contribution, detail-tree, skills]
requires: []
provides:
  - "The detail tree as point 6 of the writing-for-readers pattern, with its sketch step, reason, check question and reader-pass question"
  - "A pull request body bullet in upstream-contribution that points to the detail tree"
  - "The closed todo on the detail tree"
affects: [writing-for-readers, upstream-contribution]
actuals:
  tokens: 4500
  tasks: 3
  commits: 5
plan_head_before: ce9d75b8443ded3082739b8300c616819fbdb3d5
plan_head_after: 1a03766487a07a8ace55f45992e3671fa9cbd078
commits: 5
tech-stack:
  added: []
  patterns: ["detail tree: about 5-7 points per level, count per level and never a length"]
key-files:
  created: [".planning/todos/completed/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md"]
  modified:
    - ".claude/skills/writing-for-readers/SKILL.md"
    - ".claude/skills/upstream-contribution/SKILL.md"
key-decisions:
  - "The writing-for-readers skill is self-contained: it holds how to write and links to no other document, no template and no upstream-contribution"
  - "docs/templates/doc-page.md and docs/templates/upstream-issue.md stay unchanged"
requirements-completed: [AIDEV-02, UPS-03]
duration: 70min
completed: 2026-12-14
status: complete
---

# Phase quick-261214-nzs Plan 01: Detail tree in writing-for-readers Summary

**The writing-for-readers skill now lays out every text as a detail tree, about 5-7 points per level, from the pattern through the check and the reader-pass brief, and upstream-contribution points its pull request body to it with UP-0035 as the reason.**

## Performance

- **Duration:** about 70 min, mostly waiting for the full lint (shell tests take about 5 minutes per run)
- **Tasks:** 3
- **Files modified:** 3 (plus the todo move)

## Accomplishments

- `writing-for-readers`: pattern point 6, the sketch step in Before drafting, the UP-0035 bullet in Why, check question 7,
  reader-pass brief question 5 in plain words (no term of the skill, no count, closing sentence names five kinds), a
  triage bullet that accepts a regrouping, and the per-level clarification in No length norms. The sentence that no
  check lets a model decide clarity and the size-remark rule are unchanged, and so is the front matter description.
- `upstream-contribution`: the pull request body bullet points to the detail tree, reason UP-0035 on 2026-12-14.
- The todo sits under `.planning/todos/completed/` with its outcome; the commit records the deletion of the pending file.

## Task Commits

1. **Task 1: teach writing-for-readers the detail tree (tracer)** - `e8bd0655`
2. **Task 2: point the pull request body at the detail tree** - `b8a39e3d`
3. **Task 3: close the todo** - `22024cf8`
4. **Deviation commit: keep the skill and the page template independent** - `0dc992f9`
5. **Deviation commit: make the skill self-contained** - `1a037664`

The tracer feedback gate ran after Task 1: interactive, `end-of-phase`, automated-only verify; the gates and the lint
steps passed again, so expansion continued.

## Files Created/Modified

- `.claude/skills/writing-for-readers/SKILL.md` - the detail tree rule everywhere the skill is used
- `.claude/skills/upstream-contribution/SKILL.md` - the pointer in the pull request body bullet
- `.planning/todos/completed/2026-12-14-teach-writing-for-readers-to-go-from-general-to-specific.md` - closed todo with outcome

## Decisions Made

- `docs/templates/upstream-issue.md` is unchanged (reason in the todo outcome: its sections are already a fixed top
  level held to a few sentences each, and point 6 covers a section that grows).
- `docs/templates/doc-page.md` is unchanged (author decision below).

## Deviations from Plan

Three author decisions of 2026-12-14 reached the executor through the coordinator while the plan ran. None is a bug or
a blocker; each narrows what the plan asked.

**1. [Author decision - doc-page.md, superseding the earlier clarification] The page template is left alone**
- **Found during:** Task 2
- **Issue:** The plan's Task 2 item 2 reworked `docs/templates/doc-page.md`. The first author clarification asked for
  the count sentence to cover the fixed sections, and the executor implemented it (commit `b8a39e3d`) with its own gate.
  A second decision replaced it: the skill and the documentation page template are independent, and the detail-tree
  rule lives only in the skill.
- **Fix:** Task 2 item 2 and every gate on `doc-page.md` were dropped. The file was restored to its batch base content in
  a new commit (`0dc992f9`, no history rewrite). The first clarification (the fixed sections count toward the top
  level) therefore has no effect in the final tree. The only `doc-page` mention in the skill (Start here) was removed.
- **Files modified:** `docs/templates/doc-page.md` (net: none), `.claude/skills/writing-for-readers/SKILL.md`
- **Commit:** `0dc992f9`

**2. [Author decision - no template links] The skill names no template**
- **Found during:** after Task 3
- **Reason:** the skill holds only how to write; the templates belong to their own processes (ADR-0013 and
  upstream-contribution for the issue template), which link to them.
- **Fix:** the sentence that names the shapes was removed from Start here, and the `docs/templates/adr.md` path was
  removed from the ADR bullet of By kind of text. Gate: `grep -c 'docs/templates/'` on the skill prints 0.
- **Commit:** `0dc992f9`, `1a037664`

**3. [Author decision - self-contained skill] The skill points to no other document for navigation**
- **Found during:** after Task 3
- **Reason:** the skill holds how to write and points to no other document for navigation; the documents that use it
  (`docs/tooling.md` Reviews, ADR-0013, ADR-0014) already link to the skill, so the direction is one way.
- **Fix:** removed every mention of `upstream-contribution` and `docs/tooling.md` from the skill, dropped the sentence
  that a Codex request appends two sentences from `docs/tooling.md`, dropped the empty Start here section (its sentence
  that no check lets a model decide clarity moved under the introduction), reworded the issue bullet to "the form of the
  target project decides the headings", and reworded the last bullet of Not this skill. Record IDs, dates and ADR
  amendments used as reasons of rules stay. Gate: `grep -cE 'upstream-contribution|docs/tooling.md|docs/templates/'`
  prints 0; the front matter description is unchanged.
- **Commit:** `1a037664`
- **Note for siblings:** the sibling quick task 261214-nzr, which may state the review model in the first paragraph of
  Reader pass in the reviews and the paragraph about a Codex request, will meet this rewording: the Codex paragraph now
  holds only the size-remark rule, and the first paragraph no longer names `docs/tooling.md`.

**Total deviations:** 3 author decisions, 0 auto-fixed.
**Impact on plan:** `docs/templates/doc-page.md` and `docs/templates/upstream-issue.md` end unchanged; the skill ends
with no outgoing navigation links.

## Issues Encountered

- Plan gates that counted on `docs/tooling.md` or Start here wording in the skill no longer apply after decisions 2 and
  3; the gates that guard the kept guarantees (no model verdict on clarity, size-remark rule, No length norms, front
  matter) still pass.
- A shell wait loop built on `pgrep -f lint.sh` matched its own command line; replaced with a single background run.

## Verification

- Skill gates (pattern point 6, check question 7, brief question 5 without count or the term "top level", five kinds,
  regrouping bullet, guarantees, 120 columns, front matter): pass.
- `grep -cE 'upstream-contribution|docs/tooling.md|docs/templates/'` on the skill: 0. `docs/templates/` diff against the
  batch base: empty.
- `mise x -- ./gradlew spotlessCheck --console=plain`: exit 0 on the committed tree.
- `mise x -- scripts/lint.sh typos latin-script claude-md` and `vale ...`: exit 0 after Tasks 1 and 2.
- Full `mise x -- scripts/lint.sh` on the final committed tree: see the result in the return message.
- No Kotlin or Gradle file changed, so no Qodana run.

## Known Stubs

None.

## Next Phase Readiness

Ready for the batch coordinator: it merges the branch and updates `.planning/STATE.md`. The orchestrator commits this
summary.

## Self-Check: PASSED

- Commits `e8bd0655`, `b8a39e3d`, `22024cf8`, `0dc992f9`, `1a037664` are ancestors of HEAD.
- The completed todo exists, the pending todo is deleted in the log since the batch base.
