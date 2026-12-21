---
phase: quick-261221-htm
plan: 01
subsystem: tooling
tags: [skills, writing-for-readers, adr-0029, adr-0044, adr-0030]

requires: []
provides:
  - "The writing-for-readers skill triages the findings of the reader pass only and leaves the fact-pass triage to ADR-0030 and ADR-0044"
affects: [independent-reviews, writing-for-readers]

actuals:
  tokens: 700
  tasks: 2
  commits: 1

plan_head_before: f3886c02dcd2f7d87f45ba271ab88696efb99b17
plan_head_after: 1576308065a4755d1df3e5ce4cd916ad4bf706cf

tech-stack:
  added: []
  patterns: ["One owner per triage rule (ADR-0029, rule 2)"]

key-files:
  created:
    - .planning/todos/completed/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md
  modified:
    - .claude/skills/writing-for-readers/SKILL.md

key-decisions:
  - "D-A: line 111 of the skill covers the findings of the reader pass only and still cites the meaning rule of ADR-0044"
  - "D-B: a new last bullet of Not this skill names ADR-0030 and ADR-0044 as plain-text IDs, and no skill, so no cycle with independent-reviews arises"
  - "D-C: nothing else changed, the description is byte-identical, so .claude/CLAUDE.md needs no regeneration"
  - "D-D: the todo was closed with todo complete plus an Outcome section in the item commit, staged with plain git"

requirements-completed: []

duration: 20min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-htm Plan 01: Limit the triage sentence of writing-for-readers to the reader pass Summary

**The triage sentence of the writing-for-readers skill now covers the findings of the reader pass only, and a new last bullet of Not this skill leaves the fact-pass triage to ADR-0030 and ADR-0044.**

## Performance

- **Duration:** 20 min (most of it the full lint run, 349 s in the shell-tests step)
- **Completed:** 2026-12-21T06:35:25Z
- **Tasks:** 2
- **Files modified:** 2 in the item commit (the skill, the todo move), plus this SUMMARY, left uncommitted

## Accomplishments

- Line 111 of `.claude/skills/writing-for-readers/SKILL.md` reads "The author's agent judges every finding of the reader pass by the meaning rule of ADR-0044:" (D-A). The four bullets under it are untouched.
- A new last bullet of Not this skill, "It does not triage the findings of the fact pass: ADR-0030 and ADR-0044 own that triage." (D-B). Both IDs are plain text and no skill is named.
- Against 21dac406 the skill differs by exactly these two lines. The front matter and the `description` are byte-identical (D-C).
- The todo is closed in the same commit (D-D): it lives in `.planning/todos/completed/` with `status: completed` and an `## Outcome` section, and the pending copy is gone.

## Task Commits

1. **Task 1: Limit the triage sentence to the reader pass, cite the fact-pass owners, close the todo in one commit** - `15763080` (docs)
2. **Task 2: Check the citers, review the skill against ADR-0029, write the SUMMARY, run the full verification** - no commit: it only writes this SUMMARY, which the batch coordinator commits

## Files Created/Modified

- `.claude/skills/writing-for-readers/SKILL.md` - the D-A line and the D-B bullet
- `.planning/todos/completed/2026-12-20-limit-the-triage-sentence-of-writing-for-readers-to-the-read.md` - the closed todo with its Outcome section (moved from `pending/` by `todo complete`)

## Citers of the triage sentence

Searched with `git grep -n -i -e 'writing-for-readers' -e 'Reader pass in the reviews' -e 'triage' -- .claude/skills docs AGENTS.md .github .claude/CLAUDE.md` on commit `15763080`. Every citer was read against the committed skill. None needed an edit.

| Citer | What it says | Answer |
| --- | --- | --- |
| `.claude/skills/independent-reviews/SKILL.md:16-17` | `writing-for-readers` owns the brief, the reader line and the triage of the reader pass (section "Reader pass in the reviews") | True as written: the skill still owns exactly that triage, in that section |
| `.claude/skills/independent-reviews/SKILL.md:91-92` | the section "Reader pass in the reviews" holds the request (brief and reader line) and the triage rule | True as written: the triage rule there is now the rule of the reader pass |
| `.claude/skills/independent-reviews/SKILL.md:51` | how the findings of the fact pass count is decided by ADR-0044 | True as written, and consistent with the new bullet, which names ADR-0044 |
| `.claude/skills/independent-reviews/SKILL.md:84-85` | triage follows ADR-0030 and ADR-0044 | True as written: the same two owners the new bullet names |
| `.claude/skills/independent-reviews/SKILL.md:109-111` | judge the findings of both passes by their meaning (ADR-0044) | True as written: independent of the skill |
| `.claude/skills/upstream-contribution/SKILL.md:14` | the skill holds the pattern, the check and the reader pass of the reviews | True as written: names no triage |
| `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md:70-71` | `writing-for-readers` holds the reader pass of the fresh-agent and Codex reviews | True as written |
| `docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md:85` | `writing-for-readers` holds how to write only and is self-contained | True as written, and now truer: the new bullet adds record IDs and no link |
| `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md:54` | the author's agent still judges each finding by the meaning rule | True as written: it is the owner of the rule |
| `.claude/CLAUDE.md:443` | the Project Skills row of the skill copies the `description` | True as written: the description is unchanged and the `claude-md` step passes |

Records that only give a reason or a date (ADR-0004 lines 179 and 543, ADR-0029 lines 23, 217 and 370, ADR-0030 and the upstream records under `docs/upstream/`, `docs/agent-skills-survey.md`) are listed as records. They keep their text (ADR-0029, rule 4). The todo and `.planning/notes/2026-12-20-adr-0029-audit-decisions.md` quote the old sentence and keep it.

## ADR-0029 review

The four questions of ADR-0029, section Confirmation, asked about the whole skill after the edit.

Purpose in one sentence: how to write a text that a person reads, from the first draft to the reader pass of the reviews, with one reason to change.

1. **Does the artifact have one purpose, stated in one sentence?** Yes. With the fact-pass triage gone, line 9 ("the order of a text for readers and the reader pass of the reviews. Facts and publication rules live elsewhere") and line 126 ("how to write only") agree with every section.
2. **Is every rule written only here, or cited to its owner?** Yes. The reader-pass triage is stated only here and cited by the review skill. The fact-pass triage is left to ADR-0030 and ADR-0044 by the new bullet. The meaning rule and the length rule are cited to ADR-0044.
3. **Does every link point to the owner of something this artifact uses?** Yes. The skill has no link in any form that ADR-0029 defines (Markdown link, path code span, skill-name code span). Its ADR and UP citations are plain-text record IDs, and ADR-0030 and ADR-0044 name no skill, so nothing points back. The `link-cycles` step finds no cycle (149 dependencies from 264 links between 91 artifacts).
4. **Does the name state the one purpose?** Yes. `writing-for-readers` states it, and the audit of 2026-12-20 proposed no rename.

No "no" found, so nothing is reported for change.

## Decisions Made

Followed the plan: D-A, D-B, D-C and D-D as stated. The one choice the plan made and this run kept: the D-B bullet cites ADR-0030 and ADR-0044 and no skill (see Notes).

## Deviations from Plan

None - plan executed exactly as written.

One procedural note, not a deviation of the work: the plan resolves the GSD tool through the `gitdir:` line of `.git`. In this worktree that line gave the main checkout, and `.claude/gsd-core/bin/gsd-tools.cjs` of the main checkout ran `todo complete` with `--cwd "$PWD"` as the plan says. The completed file appeared under this worktree and the pending copy was removed, so the "other planning root" stop condition did not apply.

## Issues Encountered

None. The full `scripts/lint.sh` run exceeded the shell tool's 180 s foreground window (shell-tests alone took 349 s) and ran as a background command; its own exit status and summary line were read from the output.

## Known Stubs

None.

## Notes for the orchestrator

- `.planning/STATE.md` still lists this todo at its pending path under Pending Todos (line 190 at 21dac406). The coordinator refreshes it; this run did not touch STATE.md.
- The `description` of the skill did not change, so `.claude/CLAUDE.md` needs no regeneration (the `claude-md` lint step reports 7 sections equal to what `generate-claude-md` writes).
- The item description listed `independent-reviews` among the owners to cite. The plan cites ADR-0030 and ADR-0044 only, and this run kept that. Reasons: the two ADRs state the triage rules and the review skill only cites them; the review skill already links to `writing-for-readers` through the code spans of its lines 16 and 91, so a code span back makes a two-artifact cycle (measured in the plan: "cycle of 2 artifacts"), and a plain-text mention back is a link that only mentions another artifact (ADR-0029, question 3); and ADR-0043 line 85 says the skill is self-contained.
- Sibling item 261221-hto edits `.claude/skills/independent-reviews/SKILL.md`. Its todos name other lines than the citing lines 16-17 and 91-92, which must keep naming only the reader-pass triage after that merge.
- No governed path changed (`.claude/skills/**` and `.planning/todos/**` are outside `governance/governed-paths.txt`).

## Verification

All on commit `15763080` (HEAD `1576308065a4755d1df3e5ce4cd916ad4bf706cf`), the only commit of this item, with only this SUMMARY untracked.

- Task 1 gate, text part (the skill equals 21dac406 plus the two planned lines, pending todo gone, completed todo lines and Outcome literals, HEAD commit paths equal to the skill, the completed todo and the pending todo, no uncommitted change under `.claude/skills` and `.planning/todos`): `TEXT_GATE_PASS`.
- `mise x -- scripts/lint.sh typos latin-script claude-tracking claude-md link-cycles eol`: `lint summary: 6 steps, 6 passed, 0 failed, 0 skipped, 0 partial`. `link-cycles: 149 dependencies from 264 links between 91 artifacts, no cycle`. The `claude-md` step printed the notice "no GSD installation in this checkout, using the GSD of the main checkout" and then "7 sections equal what generate-claude-md writes (GSD 1.25.0)".
- `mise x -- ./gradlew spotlessCheck --console=plain`: `BUILD SUCCESSFUL in 6s`.
- `mise x -- scripts/lint.sh` (full): `lint summary: 15 steps, 15 passed, 0 failed, 0 skipped, 0 partial`, exit 0. The shell-tests step reported `70 passed, 0 failed`.
- Pre-commit hook on the item commit: format, gitleaks, reuse, typos, vale and editorconfig passed.
- Task 2 gate, text part (the four SUMMARY sections and `status: complete`, HEAD commit paths equal to the skill and the two todo paths, no change to tracked files): passed (`m=0`) after this file was written, with only this SUMMARY untracked. The spotlessCheck and full lint runs above ran on the same commit before the SUMMARY existed; the SUMMARY is under `.planning/`, which neither formats.
- No Kotlin or Gradle file changed, so Qodana and the architecture suites did not run.

## Self-Check: PASSED

- The skill and the completed todo exist; the pending todo does not.
- Commit `15763080` is an ancestor of HEAD; `commits: 1` is measured from the ledger base `f3886c02` to `15763080`.
