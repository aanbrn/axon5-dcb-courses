---
phase: quick-261230-oee
plan: 01
subsystem: docs
tags: [skills, upstream-issue, writing-for-readers]

requires: []
provides:
  - writing-for-readers names what never opens a text and lets the first paragraph name the cause
  - upstream-contribution says how an issue opens and how it shows several cases
  - contribute-to-axoniq says who sets the type of an issue
  - the upstream issue skeleton has a place for the introduction and asks for no offer of a fix
affects: [upstream issue drafts, independent reviews of upstream texts]

actuals:
  tokens: 2063
  tasks: 2
  commits: 1
plan_head_before: 2e15da572a9f9f536d7234d3e75b5cd2a3d8aa42
plan_head_after: 3a6d9b90758e5c6497d4f9e0b723bf09812c011a

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/writing-for-readers/SKILL.md
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/skills/contribute-to-axoniq/SKILL.md
    - docs/templates/upstream-issue.md

key-decisions:
  - "None new: the patch of the plan was applied word for word, so the decisions of the plan stand"

patterns-established: []

requirements-completed: [AIDEV-02, UPS-03]

coverage:
  - id: D1
    description: "The four files hold the passages of the plan word for word and pass the named checks"
    requirement: AIDEV-02
    verification:
      - kind: other
        ref: "git apply --reverse --check on the patch block of the plan, at 3a6d9b90"
        status: pass
      - kind: other
        ref: "scripts/lint.sh typos vale editorconfig claude-md claude-md-citations link-cycles link-anchors reuse"
        status: pass
      - kind: other
        ref: "./gradlew spotlessCheck checkAdrs"
        status: pass
    human_judgment: false
  - id: D2
    description: "Read with the new texts, the twelve cases of the dry read end as the plan says"
    requirement: UPS-03
    verification:
      - kind: manual_procedural
        ref: "the section Dry read of this summary"
        status: pass
    human_judgment: true
    rationale: "The verdicts are one agent's reading of the words, and only the author confirms that a text is clear"

duration: 6min
completed: 2026-12-30
status: complete
---

# Quick task 261230-oee: How an issue text opens and shows its cases Summary

**The skills now say how an upstream issue opens, how it shows several cases and what it leaves out, and no longer forbid
naming a cause in the first paragraph.**

## Performance

- **Duration:** about 6 min
- **Started:** 2026-12-30T10:50:00Z
- **Tasks:** 2
- **Files modified:** 4

## Accomplishments

- `writing-for-readers`: versions, a test and a walk through the code never open a text; the first paragraph can name the
  cause; a text says what the code does; it cuts what the reader knows and what follows from the rest; it waits while the
  problem does not fit into one plain sentence.
- `upstream-contribution`: an issue opens with an introduction, neither promises nor offers a fix, and names several
  cases together in one order, each of them one that an application has.
- `contribute-to-axoniq`: a maintainer sets the type of an issue.
- The skeleton has a place for the introduction and asks for no offer of a fix.

## Task Commits

1. **Task 1: Put the new passages into the three skills and the skeleton** - `3a6d9b90` (docs)
2. **Task 2: Read the twelve cases and write the summary** - the commit of this file

## Checks

All ran on the content of `3a6d9b90`, once before the commit and once after it as the tracer gate.

| Check                                                                                                      | Result                                                                             |
| ---------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------- |
| `git apply --reverse --check` of the patch block                                                           | Exit 1 at `2e15da57` before the change, exit 0 after it                            |
| `npx prettier --check` on `writing-for-readers`, `upstream-contribution` and the skeleton, catalog version | Passed                                                                             |
| `scripts/lint.sh typos vale editorconfig claude-md claude-md-citations link-cycles link-anchors reuse`     | 8 passed, 0 failed; Vale reports 0 errors and 5 warnings, all in files not changed |
| `./gradlew spotlessCheck checkAdrs --console=plain --no-watch-fs`                                          | `BUILD SUCCESSFUL`                                                                 |

## Dry read

Each case was judged from the words of the new texts. The published issue was read from GitHub.

| #   | Verdict                                                    | Phrase that decided                                                                                                                                                           |
| --- | ---------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | Goes: not the opening of a text                            | "Never open with versions, a test or a walk through the code" (`writing-for-readers`, point 1)                                                                                |
| 2   | Passes, with the cause in it                               | "It names the cause too when the cause fits into one plain sentence next to its effect" (point 2); "the introduction counts as the first paragraph" (`upstream-contribution`) |
| 3   | Passes                                                     | "It names the cause too when the cause fits into one plain sentence next to its effect" (point 2)                                                                             |
| 4   | Goes: not the opening of a text                            | "a walk through the code" (point 1)                                                                                                                                           |
| 5   | Changes: the introduction is missing                       | "Never open with versions" (point 1); "An issue opens with an introduction" (`upstream-contribution`)                                                                         |
| 6   | Changes: both cases in the steps, the publish by hand goes | "names all of them together in the steps"; "not an event published by hand to an account that already has events"                                                             |
| 7   | Changes                                                    | "Say what the code does and not your own name for a mechanism" (point 3)                                                                                                      |
| 8   | Goes: one sentence names the class to register             | "An addition that explains what the reader knows" (point 5)                                                                                                                   |
| 9   | Goes                                                       | "Neither promise nor offer a fix" (`upstream-contribution`); the skeleton no longer asks for the offer                                                                        |
| 10  | Still passes                                               | "Enter through what the reader sees or knows: a scene" (point 1); "what happens, whom it concerns and how much" (point 2), both met by the first paragraph of the README      |
| 11  | Still passes                                               | "the first sentence answers the question that was asked" (`writing-for-readers`, By kind of text); no sentence forbids a fix as the opening any more                          |
| 12  | Stays empty until a maintainer sets it; no fault of ours   | "Without push access the REST API silently drops the type of an issue" (`contribute-to-axoniq`)                                                                               |

All twelve end as the table of the plan says.

Two readings are closer than the rest:

- **Case 2.** The introduction of the published issue names whom it concerns only as "the caller" and the class of the
  title, and gives the size of the problem as its effect and its two cases. That is enough for a maintainer, who owns the
  class. Which applications register the class stands first in "Steps to reproduce".
- **Case 11.** Point 2 read alone would ask a short reply for "whom it concerns and how much". "By kind of text" governs
  a reply, and the thread already holds both.

## Check questions on the published AxonIQ/AxonFramework#5446

Read as a maintainer who has not seen the problem.

| #   | Answer | Basis                                                                                                                                         |
| --- | ------ | --------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | Yes    | The title and the introduction: the class, the caller gets another exception instead of the append rejection, in two cases                    |
| 2   | Yes    | The method and its call in the introduction, then the setup, the cases, the expectation and the output, each where it is first needed         |
| 3   | Yes    | Every part of the introduction is needed there, and the rest is what the template and ADR-0030 ask for                                        |
| 4   | Yes    | No source link and no history of our runs; #5327 and #5338 are what came before, and the stack traces are the output                          |
| 5   | Yes    | No addition to cut, and no open question of a maintainer was found                                                                            |
| 6   | Yes    | The terms are those of the framework that the reader maintains                                                                                |
| 7   | Yes    | The introduction announces the problem and two cases, the headings are those of the template, and no list is longer than two or three entries |

The published issue has no permalink to the likely place; the method that the introduction names and the line in the
stack traces serve as the pointer, which the new point allows and does not require.

## The five questions of ADR-0029

Each file was read whole. "Yes" in question 2 means that no rule that this change adds stands in a second place.

| File                               | 1 one purpose                           | 2 one owner                      | 3 links to owners only                                                                                  | 4 name | 5 place                                      |
| ---------------------------------- | --------------------------------------- | -------------------------------- | ------------------------------------------------------------------------------------------------------- | ------ | -------------------------------------------- |
| `writing-for-readers/SKILL.md`     | Yes: how a text for a reader is written | Yes for the additions; see below | Yes: it adds no link, only reason citations                                                             | Yes    | Yes: every author of every text reads it     |
| `upstream-contribution/SKILL.md`   | Yes: how a text or patch goes upstream  | Yes                              | Yes: it uses the pattern of `writing-for-readers` and the pointer limit of ADR-0030; neither links back | Yes    | Yes: see below                               |
| `contribute-to-axoniq/SKILL.md`    | Yes: work in AxonIQ repositories        | Yes                              | Yes: the added link is the example of the fact                                                          | Yes    | Yes: see below                               |
| `docs/templates/upstream-issue.md` | Yes: the shape of an upstream issue     | Yes for the additions; see below | Yes: no link added                                                                                      | Yes    | Yes: the template of an issue without a form |

Facts for question 5:

- **The issue points.** Compared: `writing-for-readers` (every text), "Writing the text" of `upstream-contribution` (every
  upstream text) and the skill of one project. Whoever drafts an issue loads `upstream-contribution`, which starts with
  `writing-for-readers`. The new points stand between the point on the plain user report and the point on the form of a
  forum topic, so the forms of texts stand together.
- **The type of an issue.** The behaviour is GitHub's, but of the three projects with a skill only AxonIQ/AxonFramework
  types its issues: of the latest entries read on 2026-12-30, open-gsd/gsd-core and detekt/detekt had no typed issue.

The lessons in the other files, for question 2:

| Lesson                                                   | Owner                   | What the other files hold                                                                                       |
| -------------------------------------------------------- | ----------------------- | --------------------------------------------------------------------------------------------------------------- |
| What opens a text, the first paragraph, the cause        | `writing-for-readers`   | `upstream-contribution` cites it; the skeleton has a placeholder; `contribute-to-axoniq` describes target style |
| Say what the code does, cut what is known, wait to write | `writing-for-readers`   | No statement                                                                                                    |
| The introduction, no offer of a fix                      | `upstream-contribution` | The skeleton holds the place of the introduction and states no ban                                              |
| Several cases and their order                            | `upstream-contribution` | No statement                                                                                                    |
| The type of an issue                                     | `contribute-to-axoniq`  | No statement                                                                                                    |

Restatements that predate this change and were left as they are:

- `writing-for-readers`, point 5, check question 5 and the triage bullets restate the meaning rule of ADR-0044. The
  pending todo of 2026-12-23 on that rule holds it. The line numbers in the todo are stale after this change.
- The field "Likely place" of the skeleton repeats the one-pointer limit of ADR-0030.

## Decisions Made

None - followed the plan as specified.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Self-Check: PASSED

The four changed files and this summary exist, the commit `3a6d9b90` is an ancestor of HEAD, and the check of Task 2
finds a row for each of the twelve cases.
