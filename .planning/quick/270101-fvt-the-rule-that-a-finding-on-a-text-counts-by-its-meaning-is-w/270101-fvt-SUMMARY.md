---
phase: quick-270101-fvt
plan: 01
subsystem: docs
tags: [skills, adr-0044, reviews]

requires: []
provides:
  - "ADR-0044 is the only text that says when a finding on a text counts; two skills cite it"
affects: [independent-reviews, writing-for-readers]

actuals:
  tokens: 1204
  tasks: 1
  commits: 1
plan_head_before: 2ae86446224331f655d8ed26d791972c50ef461a
plan_head_after: 7cef9949cea646775a52db41c9183ed9008d8d0a

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/independent-reviews/SKILL.md
    - .claude/skills/writing-for-readers/SKILL.md
    - .planning/todos/completed/2026-12-23-keep-the-meaning-rule-of-adr-0044-only-in-adr-0044.md

key-decisions:
  - "The brief of the fact pass quotes two sentences of ADR-0044; the skill holds no copy of them"
  - "Point 5 of the pattern and check question 5 stay: they instruct the writer before any finding exists"

patterns-established: []

requirements-completed: [AIDEV-02]

coverage:
  - id: D1
    description: "The brief of the fact pass cites ADR-0044, has the reviewer's brief quote it and keeps its reason"
    requirement: AIDEV-02
    verification:
      - kind: other
        ref: "grep check 2 of Task 1 on independent-reviews/SKILL.md, commit 7cef9949"
        status: pass
      - kind: manual_procedural
        ref: "dry read cases 1 and 2"
        status: pass
    human_judgment: true
    rationale: "No test runs an agent against the text of a skill; the behaviour rests on the executor's dry read"
  - id: D2
    description: "The triage case of a declined addition names points 4 and 5 of the pattern"
    requirement: AIDEV-02
    verification:
      - kind: other
        ref: "grep checks 1 and 3 of Task 1 on writing-for-readers/SKILL.md, commit 7cef9949"
        status: pass
      - kind: manual_procedural
        ref: "dry read cases 3 to 6"
        status: pass
    human_judgment: true
    rationale: "No test runs an agent against the text of a skill; the behaviour rests on the executor's dry read"
  - id: D3
    description: "The todo is closed with its outcome and stands in completed/"
    verification:
      - kind: other
        ref: "grep check 4 of Task 1, commit 7cef9949"
        status: pass
    human_judgment: false

duration: 4min
completed: 2027-01-01
status: complete
---

# Quick task 270101-fvt Summary

**The brief of the fact pass now quotes ADR-0044 and the triage case of a declined addition names points 4 and 5 of the
writing pattern, so no skill states for itself when a finding on a text counts.**

## Performance

- **Duration:** about 4 min
- **Started:** 2027-01-01T05:11:14Z
- **Completed:** 2027-01-01T05:15:00Z
- **Tasks:** 1
- **Files modified:** 3

## Accomplishments

- `independent-reviews`, Fact pass: the brief adds only what counts under ADR-0044 and quotes the two sentences of the
  bullet Findings judged by their meaning.
- `writing-for-readers`, Reader pass: the bullet on a declined addition names points 4 and 5 of the pattern.
- The todo moved to `completed/` with an Outcome section. No `description` of a skill and no ADR changed.

## Task Commits

1. **Task 1: Cite ADR-0044 in the brief and name the points in the triage, then close the todo** - `7cef9949` (docs)

This SUMMARY is left uncommitted, as the orchestrator asked.

## The places, each judged on its own

| Place, as it stood | Verdict | What happened |
|---|---|---|
| `independent-reviews`, Fact pass, the brief for an issue draft | Copy of the ADR's words and reason | Changed: cites the ADR, the brief quotes it |
| `writing-for-readers`, point 5 of the pattern | Own: an instruction to the writer, used before any finding exists | Unchanged |
| `writing-for-readers`, check question 5 | Own: a question the writer answers on the draft | Unchanged |
| `writing-for-readers`, triage, the sentence above the bullets | Citation | Unchanged |
| The same, bullet on a declined addition | Copy of the ADR and of points 4 and 5; it had drifted since 03ba2816 | Changed: names points 4 and 5 of the pattern |
| The same, bullets on an accepted addition, a cut and a regrouping | Own, one case each | Unchanged |
| `writing-for-readers`, point 4 | Own: where the analysis goes | Unchanged |
| `writing-for-readers`, no size remark in the request, "No length norms (ADR-0044)" | Instruction and citation | Unchanged |
| `independent-reviews`, owner list, end of Fact pass, triage of the Codex and reader passes | Citations in a few words | Unchanged |

The plan also judges `upstream-contribution`, ADR-0029, ADR-0030, `docs/tooling.md`, `docs/templates/adr.md`,
`select-agent-skills`, two records and one row of `.planning/PROJECT.md` as citations, records or the other rule of the
ADR. None was edited.

## The question of the todo on the brief

The skill does not keep the words. Its reader is the agent that writes the brief, and that agent can open the ADR. The
brief that goes out does keep them, as a quote of the two sentences.

## Dry read

Each case was decided from the text of the changed files and the ADR bullet that the skill names.

| # | Case | Answer | Words that decided it |
|---|---|---|---|
| 1 | An agent writes the brief of a fact pass on an issue draft | The brief holds two quoted sentences, "A finding counts when ..." and "The analysis, the evidence chains ... stay in the record." | "The brief quotes the two sentences of that ADR (bullet Findings judged by their meaning) that say when a finding counts and what stays in the record." |
| 2 | A reviewer with that brief wants the chain of calls in the draft as proof | Not proposed | "The analysis, the evidence chains and the history of the work stay in the record." |
| 3 | A reader-pass finding asks a maintainers' text to say how the bean is registered, which they know | Declined | "Decline an addition that points 4 and 5 of the pattern keep out of the text." with point 5, "explains what the reader knows" |
| 4 | "The text does not prove that the call hangs", while the reader believes it | Declined | The new bullet with point 5, "only proves what the reader already accepts", and point 4, "evidence chains" |
| 5 | "Does this happen in every version?", which the text leaves open | Accepted | "Accept an addition when the finding names an open question of the reader that the text leaves unanswered" |
| 6 | A writer without any finding asks whether the full scope may make the text longer | It may | Point 5, "belongs even when the text grows, as the full scope did in topic 6865" |

All six came out as the plan expects.

## The review questions of ADR-0029

| Artifact | 1 One purpose | 2 One owner | 3 Links to owners | 4 Name | 5 Place |
|---|---|---|---|---|---|
| `independent-reviews` | Yes: how the reviews outside GSD run | Yes after this change | Yes: to the ADR, no link back | Yes | Yes, facts below |
| `writing-for-readers` | Yes: how a text reads for its reader | Yes: the bullet names points of its own file. Point 5 stays close in words to the ADR, as an instruction to the writer | Yes: unchanged | Yes | Yes: no part added or moved |
| The todo | Yes | Yes: a record | Yes: a record | Yes | Yes, facts below |

Question 5, for what the change adds or moves:

- The instruction to quote (`independent-reviews`, Fact pass). Places compared: the skill, the outgoing brief and the
  ADR. The agent that writes the brief passes through this paragraph, and the Codex request refers to "the brief of the
  fact pass above". The next paragraph already has briefs hold text from another owner (the project skill on how people
  write there, and its examples quoted as data), so the instruction stands beside its precedent.
- The moved todo. `completed/` holds the closed todos (200 files, 172 with `## Outcome`, 139 with
  `status: completed`), and this one follows that form.

The change adds no function and no test case.

## Decisions Made

None beyond the three of the plan.

## Deviations from Plan

None - the texts of the plan were applied as they stand.

## Issues Encountered

None. The lint run before the commit skipped `eol`, which needs a committed tree; the run on the commit passed it.

## Verification

Checks of Task 1, run from the root of this worktree, before the commit and again on `7cef9949` (tracer gate):

| Command | Result |
|---|---|
| grep check 1 (the words of the rule only in point 5 and check question 5) | exit 0 |
| grep check 2 (the brief cites the ADR, names the sentences, keeps its reason) | exit 0 |
| grep check 3 (the new bullet between its two neighbours) | exit 0 |
| grep check 4 (the todo moved, with its outcome) | exit 0 |

Lint:

| Command | Result | Ran on |
|---|---|---|
| `mise x -- scripts/lint.sh typos editorconfig claude-md claude-md-citations link-cycles link-anchors` | 6 passed | the content of `7cef9949`, before the commit |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 18 passed, `eol` skipped | the content of `7cef9949`, before the commit |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 passed, 0 failed, 0 skipped | `7cef9949` |

Not run, left to the orchestrator, which runs them once on the merged branch of all items because the machine is shared
by several executors:

- `mise x -- scripts/lint.sh`, whole, and its step `shell-tests-and-isolation`
- `mise x -- ./gradlew spotlessCheck --console=plain --no-watch-fs`

No Qodana run, as the plan says: no Kotlin or Gradle file changed.

## User Setup Required

None - no external service configuration required.

## Self-Check: PASSED

- The three modified files exist at the paths above, and the pending todo is gone (grep check 4).
- `7cef9949` is an ancestor of HEAD, and `git rev-list --count` from `plan_head_before` gives 1.
