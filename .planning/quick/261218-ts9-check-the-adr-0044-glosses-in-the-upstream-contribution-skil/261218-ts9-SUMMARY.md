---
phase: quick-261218-ts9
plan: 01
subsystem: docs
tags: [adr-0029, adr-0044, tooling-page, reader-pass]
requires: []
provides:
  - "The reader-pass paragraph of docs/tooling.md names the ADR-0044 clarity rule without restating its conditions"
  - "A verdict and a reason for each of the five ADR-0044 glosses"
affects: [docs/tooling.md]
actuals:
  tokens: 700
  tasks: 2
  commits: 2
plan_head_before: d6284c299416cc684ba521c0ac7999799b051dfe
plan_head_after: 14fbd997d1c73627ce3145660206cab77abead0e
tech-stack:
  added: []
  patterns: ["Cite a rule by its name and ID; the owner holds the conditions (ADR-0029, rule 2)"]
key-files:
  created: []
  modified:
    - docs/tooling.md
    - .planning/todos/completed/2026-12-18-check-the-adr-0044-glosses-in-upstream-contribution-and-the.md
key-decisions:
  - "Four of the five ADR-0044 glosses name the rule or the question it answers and stay; one restated a condition and was cut to the rule's name"
requirements-completed: []
duration: 15min
completed: 2026-12-18
status: complete
---

# Phase quick-261218-ts9 Plan 01: ADR-0044 glosses Summary

**The reader-pass paragraph of the tooling page now ends with the bare rule name "The author alone confirms the clarity of a text (ADR-0044)."; the other four ADR-0044 glosses stay, each with its reason recorded.**

## Performance

- **Duration:** about 15 min
- **Tasks:** 2
- **Files modified:** 2 (`docs/tooling.md`, the todo moved to completed)

## Accomplishments

- Cut the clause "Both reader passes give findings only, never a verdict, and" from `docs/tooling.md`. ADR-0044 and the reader-pass brief of `writing-for-readers` still state it.
- Checked the four other glosses by the ADR-0029 test (does it name the rule or restate its conditions) and kept them.
- Closed the todo with an Outcome note.

## Task Commits

1. **Task 1: keep only the name of the ADR-0044 clarity rule in the reader pass of the tooling page** - `6e4830f2` (docs)
2. **Task 2: close the todo on the ADR-0044 glosses** - `14fbd997` (docs)

The SUMMARY is left uncommitted for the orchestrator.

## Places checked

Lines are on the final tree.

| # | File, section, line | Gloss | Verdict | Reason |
|---|---|---|---|---|
| 1 | `.claude/skills/upstream-contribution/SKILL.md`, Start here, line 18 | "ADR-0044 holds the rules for every text people read: findings judged by their meaning, and clarity confirmed by the author alone." | No change | The two phrases are the bold names of the two rules of ADR-0044. The bullet is a map of owners (ADR-0030, ADR-0044, ADR-0013), so the reader learns which ADR to open. It states no condition. |
| 2 | Same skill, Writing the text, lines 42-44 | "ADR-0044, which says how their findings are judged and who confirms that a text is clear" | No change | It names the two questions ADR-0044 answers, not the answers. At the review step the drafter needs only to know which ADRs govern the two passes. |
| 3 | `docs/tooling.md`, Reviews, line 702 (second opinion) | "ADR-0044 (a finding counts by its meaning)" | No change | Five words that name the meaning rule where the reader triages the Codex findings. No condition. |
| 4 | `docs/tooling.md`, Reviews, line 727 (reader pass) | "judges the findings of both passes by their meaning (ADR-0044)" | No change | It names the meaning rule. The rest of the sentence is a step this page owns: the reader-pass findings are listed next to the fact-pass findings. |
| 5 | `docs/tooling.md`, Reviews, line 728 (reader pass) | Old: "Both reader passes give findings only, never a verdict, and the author alone confirms the clarity of a text (ADR-0044)." New: "The author alone confirms the clarity of a text (ADR-0044)." | Cut the clause before "the author alone" | The cut clause restates a condition of the clarity rule that its owner and the reader-pass brief also hold, so a change of either would leave this copy behind. The remaining sentence is the name of the rule, which the reader needs right here: no result of a pass makes the text ready to show, the author's reading does. The dropped condition is still stated in `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md` line 51 ("give findings only, never a verdict") and in `.claude/skills/writing-for-readers/SKILL.md` line 105 ("Give no overall verdict on whether the text is clear or ready."). |

## Notes for the orchestrator

- **STATE.md.** This item did not touch `.planning/STATE.md`. Remove the pending-todo line that links this todo's file (line 171 on this branch): `- [2026-12-18] [tooling] Check the ADR-0044 glosses in upstream-contribution and the tooling page — [todo file](.planning/todos/pending/2026-12-18-check-the-adr-0044-glosses-in-upstream-contribution-and-the.md)`. Add the quick-task row for `261218-ts9` (check the ADR-0044 glosses; commits `6e4830f2`, `14fbd997`; status Done). The pending todo `2026-12-18-cite-adr-0044-for-the-length-rule-in-the-writing-for-readers.md` is another item and stays.
- **Skill and `.claude/CLAUDE.md`.** `.claude/skills/upstream-contribution/SKILL.md` was not changed, because both of its glosses name the rule or the question. Its `description` is untouched, so `.claude/CLAUDE.md` was not regenerated, and the `claude-md` lint step passes.
- **Observation outside the todo.** The second-opinion sentence of `docs/tooling.md` (line 702) also glosses ADR-0030 as "a finding is fixed or answered with a reason". That is the whole one-clause rule of ADR-0030 (part Reviews, bullet Codex second opinion, line 147), with no further conditions, so by the same test it names the rule. No change, no todo.
- **Author's reading.** The changed sentence waits for the author's reading, which alone confirms its clarity (ADR-0044). No review of this result gives a verdict on clarity.
- **Sibling overlap.** The Reviews section of `docs/tooling.md` was identical to the batch base `f6adeb97` before the edit; only line 728 changed, so a merge with 261218-ts7 (Lint section) should not conflict.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None.

## Verification

Task 1 gates, on the working tree before commit `6e4830f2` (the Gradle and lint lines were run again on the final commit `14fbd997`, see below):

| Command | Result |
|---|---|
| `grep -c -F 'give findings only, never a verdict' docs/tooling.md` | 0 |
| `grep -c -x -F 'The author alone confirms the clarity of a text (ADR-0044).' docs/tooling.md` | 1 |
| `grep -c -x -F` of the reader-pass triage line | 1 |
| `grep -c -F` of the second-opinion triage line | 1 |
| `grep -c -F 'ADR-0044' docs/tooling.md` | 3 |
| Reviews-section diff against `f6adeb97`, `grep -c '^[<>]'` | 2 |
| `git diff --numstat HEAD -- docs/tooling.md`, sum of added and removed | 2 |
| `grep -c -F 'give findings only, never a verdict'` on ADR-0044 | 1 |
| `grep -c -F 'no overall verdict' .claude/skills/writing-for-readers/SKILL.md` | 1 |
| `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain` | BUILD SUCCESSFUL |
| `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles` | 5 steps, 5 passed, 0 failed, 0 skipped, 0 partial |

Task 2 gates, on `14fbd997`:

| Command | Result |
|---|---|
| Todo moved (`pending` absent, `completed` present) | 0 (pass) |
| Front matter, Problem and Solution of the todo byte for byte against `f6adeb97` | 0 (pass) |
| Outcome names 261218-ts9, ADR-0044, docs/tooling.md, upstream-contribution | 0 missing |
| Todo lines over 120 columns | 0 |
| Log guard: files of `261218-ts9` commits other than the tooling page and the todo paths | 0 |
| Diff `f6adeb97..HEAD` touching the skill or `.claude/CLAUDE.md` | 0 |
| `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain` | BUILD SUCCESSFUL |
| `mise x -- scripts/lint.sh` (full) | exit 0; lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial (shell-tests 70 passed, 0 failed) |

No Kotlin, Gradle or architecture-rule input changed, so no module check, architecture suite or Qodana run applies.

## Self-Check: PASSED

Both commits exist in the worktree history, `docs/tooling.md` holds the new sentence, and the todo sits in `.planning/todos/completed/`.
