---
phase: quick-261218-ts5
plan: 01
subsystem: tooling
tags: [adr-0029, adr-0044, skill, writing-for-readers]
requires: []
provides:
  - "The writing-for-readers skill cites ADR-0044 for the length rule instead of restating it"
affects: [writing-for-readers skill]
actuals:
  tokens: 400
  tasks: 2
  commits: 1
plan_head_before: d6284c299416cc684ba521c0ac7999799b051dfe
plan_head_after: 2a945f9f8023c05e575b580ebe2e11805d3041b9
key-files:
  created: []
  modified:
    - .claude/skills/writing-for-readers/SKILL.md
    - .planning/todos/completed/2026-12-18-cite-adr-0044-for-the-length-rule-in-the-writing-for-readers.md
key-decisions:
  - "The detail-tree sentence stays word for word in the first bullet of Not this skill, because only the skill states it"
duration: 15min
completed: 2026-12-18
status: complete
---

# Quick 261218-ts5: Cite ADR-0044 for the length rule in the writing-for-readers skill Summary

**The first bullet of Not this skill now reads "No length norms (ADR-0044)." and keeps the skill's own sentence on the
about 5-7 points of the detail tree; the todo is closed in the same commit.**

## Accomplishments

- Replaced the first bullet of Not this skill (lines 123-124 at f6adeb97) with the D-A text: the clause that ADR-0044
  owns (no counts of words, sentences or paragraphs, in either direction) is gone, and a plain-text citation of ADR-0044
  stands in its place. The detail-tree sentence is unchanged.
- Moved the todo to `.planning/todos/completed/` with an Outcome note, in the same commit as the skill edit.
- Left the front matter, and so the `description`, byte-identical. No regeneration of `.claude/CLAUDE.md`.

## Task Commits

1. **Task 1: Cite ADR-0044 in the no-length-norm bullet of the skill and close the todo** - `2a945f9f` (docs)
2. **Task 2: SUMMARY and full verification** - no commit (the SUMMARY stays uncommitted for the batch orchestrator)

## Lines 105 and 111

Re-read on the edited skill; the expected answers of the plan hold.

- Line 105 ("Give no overall verdict on whether the text is clear or ready.") stays. It is part of the reader-pass brief,
  whose reader has nothing but the brief, so an ADR ID there would be a reference that reader cannot open (the brief's
  own question 4). It tells the reviewer to give findings only; it is not a statement of the length rule.
- Line 109 ("Never add a remark about the size of the text or a target size to the request.") stays. It is the skill's own
  step for filling the brief and names no length norm for a text.
- Line 111 ("The author's agent judges every finding ... by the meaning rule of ADR-0044:") stays. It already cites
  ADR-0044 for the meaning rule and restates none of its conditions; the four bullets below it are the skill's working
  detail, re-judged and kept by quick task 261217-kf0.

## ADR-0029 review

Purpose of the skill in one sentence: how to write a text that a person reads and how the reader pass of the reviews is
run.

1. One purpose, one reason to change: yes.
2. Every rule written only here: yes. The length rule is cited to ADR-0044 (the edited bullet) and the meaning rule on
   line 111. The detail tree (pattern point 6 and the kept sentence of Not this skill) is stated only here.
3. Every link points to the owner of something it uses: yes. Both citations of ADR-0044 are plain-text IDs, and ADR-0044
   names no skill, so nothing points back.

Findings: none outside the bullet of D-A.

Copies of the length rule outside the planning history, from
`git grep -n -I -i -e 'length norm' -e 'either direction' -e 'counts of words' -e 'target size'` (excluding
`.planning/quick`, `.planning/quick-batches`, `.planning/phases`, `.planning/todos`, `.planning/debug`) on the item
commit:

- `.claude/skills/writing-for-readers/SKILL.md:109`: the skill's own step for the brief (line 109), see above. Stays.
- `.claude/skills/writing-for-readers/SKILL.md:123`: the edited bullet, now a citation. This item.
- `.planning/notes/explain-from-simple-to-complex.md:63`: a record (ADR-0029 rule 4), keeps its text.
- `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:44`: the owner of the rule.

## Deviations from Plan

None - plan executed exactly as written.

## Notes for the orchestrator

- `.planning/STATE.md` lists this todo at its pending path under Pending Todos (line 174 at the base commit, as a link
  to `.planning/todos/pending/2026-12-18-cite-adr-0044-...`). The executor did not touch STATE.md; the batch completion
  updates it.
- The skill's `description` did not change, so no regeneration of `.claude/CLAUDE.md` is needed (the `claude-md` lint
  step passed).
- No sibling item of batch 261218-ts0 touches the skill, ADR-0044 or this todo.
- No governed path changed (`.claude/skills/**` and `.planning/todos/**` are outside `governance/governed-paths.txt`).

## Verification

All on item commit `2a945f9f8023c05e575b580ebe2e11805d3041b9`, in the worktree, with only this SUMMARY untracked.

- Task 1 text gate (strip-diff against f6adeb97, folded bullet equals the D-A text, pending todo absent, title and
  Outcome in the completed todo, HEAD paths equal skill + completed todo + pending todo, no uncommitted change under
  `.claude/skills` or `.planning/todos`), run in zsh: passed.
- `mise x -- ./gradlew spotlessCheck --console=plain`: BUILD SUCCESSFUL.
- `mise x -- scripts/lint.sh` (full, exit 0): `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, then
  `lint: all selected steps passed`. zizmor ran without a skip or partial notice. No Kotlin or Gradle file changed, so
  Qodana and the architecture suites did not run.
- Task 2 text gate (SUMMARY sections and `status: complete`, HEAD is the item commit, only the SUMMARY untracked): the
  conditions hold on the final file.

## Self-Check: PASSED

- Commit `2a945f9f` is HEAD of the worktree branch and contains exactly the skill, the completed todo and the removal of
  the pending todo.
- The SUMMARY is the only untracked file.
