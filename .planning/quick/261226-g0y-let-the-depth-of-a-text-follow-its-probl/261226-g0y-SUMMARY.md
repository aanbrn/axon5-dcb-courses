---
phase: quick-261226-g0y
plan: 01
subsystem: docs
tags: [skills, writing-for-readers, upstream-contribution, contribute-to-axoniq, UP-0020]

requires: []
provides:
  - "The rule on the depth of a text, owned by writing-for-readers"
  - "A pull request body that follows the form of the target"
  - "How an issue for Axon starts, in contribute-to-axoniq"
affects: [upstream-texts, U4]

actuals:
  tokens: 1865
  tasks: 2
  commits: 2
plan_head_before: 435a533b0de1a4dd0d61fd5baaab3c88ec8f835b
plan_head_after: accf2d0b11866632aaaba09ad2fe731c65960ed5

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/writing-for-readers/SKILL.md
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/skills/contribute-to-axoniq/SKILL.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - docs/upstream/0020-record-component-tag-resolved-twice.md

key-decisions:
  - "The depth of a text follows its problem; writing-for-readers owns the rule"
  - "An upstream pull request body follows the form of the target on the terms of ADR-0030"
  - "An issue for Axon starts from the target's issue-from-notes"

requirements-completed: [UPS-03]

coverage:
  - id: D1
    description: "writing-for-readers states the depth of the detail tree and agrees with it in the sketch, the headings sentence and check question 7; upstream-contribution cites it for a body that follows the form of the target and loads the project skill for a lone issue"
    requirement: "UPS-03"
    verification:
      - kind: other
        ref: "check script of the plan against 8d0b0701: W1-W4, U1, U2"
        status: pass
      - kind: other
        ref: "mise x -- scripts/lint.sh (18 steps)"
        status: pass
    human_judgment: false
  - id: D2
    description: "contribute-to-axoniq says how an issue for Axon starts, and each linked quote stands in the comment behind its link"
    requirement: "UPS-03"
    verification:
      - kind: other
        ref: "check script of the plan (A2) and the 11-quote comparison through gh api"
        status: pass
    human_judgment: false
  - id: D3
    description: "The precedence sentence, the release-notes item, the record UP-0020 and unit U4 of the work plan are corrected"
    requirement: "UPS-03"
    verification:
      - kind: other
        ref: "check script of the plan (A1, A3, R1, N1-N3); spotlessCheck and checkUpstreamRecords"
        status: pass
    human_judgment: false
  - id: D4
    description: "An agent that follows the skills writes a one-line fix body on one level and unfolds a complex one under headings"
    verification: []
    human_judgment: true
    rationale: "No test can show how a later agent reads the rules; the executor's own reading is not proof"

duration: 10min
completed: 2026-12-26
status: complete
---

# Quick Task 261226-g0y: Let the depth of a text follow its problem

**The writing rules now end a simple text after one level and unfold a complex one under headings, an upstream pull
request body follows the form of its target, and an issue for Axon starts from Axon's own skill.**

## Performance

- **Duration:** about 10 min
- **Started:** 2026-12-26T05:03:45Z
- **Completed:** 2026-12-26T05:13:28Z
- **Tasks:** 2
- **Files modified:** 5

## Accomplishments

- `writing-for-readers` says how deep a text goes, in a second paragraph of point 6, with three sentences brought in line
- `upstream-contribution` prescribes no fixed body and sends a lone issue or comment to the skill of the project
- `contribute-to-axoniq` has a section on issues, the corrected precedence sentence and the corrected release-notes item
- The record UP-0020 names only what the author approved, and the work plan marks U4 done with what was dropped

## Task Commits

1. **Task 1: Give the detail tree its depth and let the pull request body cite it** - `4cda5678` (docs)
2. **Task 2: Tell how an issue for Axon starts, correct two items and UP-0020, close U4** - `accf2d0b` (docs)

SUMMARY, STATE and PLAN are not committed by the executor.

## Reading of task 1

Both changed skills were read as an agent that drafts two bodies for Axon Framework.

- **One-line fix:** no sentence asks for sections of its own. A heading of the target's own form stays, as the new
  paragraph of point 6 says.
- **Change with several parts:** no sentence lets the problem stand outside a heading.
- **Note, not a contradiction:** the first paragraph of point 6 still says that a text "then goes one level down". The
  second paragraph, which follows directly, limits that to a problem that needs it.

## Review questions of ADR-0029

Asked about each whole artifact after the change.

| Artifact | 1 one purpose | 2 one owner | 3 links | 4 name |
| --- | --- | --- | --- | --- |
| `writing-for-readers` | yes | yes for the new rule; check question 7 asks it again, as the question list does for every point | yes | yes |
| `upstream-contribution` | yes | yes, with the note below | yes | yes |
| `contribute-to-axoniq` | yes | yes | yes | yes |
| work plan, UP-0020 | as before | as before | as before | as before |

Note on question 2: the body bullet of `upstream-contribution` cites the detail tree for the depth, and then says for a
body that "a complex change gets sections ... and a simple change needs no sections of its own". That clause repeats the
outcome of the rule of `writing-for-readers`. The text is the approved one (U2) and was not changed.

## Verification

Task 1, run before commit `4cda5678` and again after it:

- Check script of the plan on the two skills: `holds W1, W2, W3, W4` and `holds U1, U2`, exit 0.
- `mise x -- scripts/lint.sh typos latin-script claude-tracking skill-mapping claude-md claude-md-citations link-cycles link-anchors`:
  8 steps, 8 passed, exit 0.
- `mise x -- ./gradlew spotlessCheck --console=plain`: `BUILD SUCCESSFUL` (before commit `4cda5678`).

Task 2, the verify block of the plan run verbatim on `accf2d0b`, exit 0:

- Check script: all five files hold their entries (W1-W4, U1, U2, A1-A3, N1-N3, R1).
- Quotes: `quotes checked: 11`, no `BAD` line.
- `gh api` for `issue-from-notes` at `8f1497e83b` and for AxonIQ/AxonFramework#5389: both passed.
- `mise x -- scripts/lint.sh`: 18 steps, 18 passed, 0 failed, 0 skipped, 0 partial (shell tests 421 s).
- `mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain`: `BUILD SUCCESSFUL`.
- `git diff --name-only 8d0b0701 HEAD`: the five files of `files_modified` and the PLAN.

No Qodana, `checkAdrs` or architecture suite: no Kotlin or Gradle file, no ADR and no document that they read changed.

## Decisions Made

None - followed the plan as written. No replacement text was changed during execution, so no sentence differs from the
plan of commit `435a533b`.

## Deviations from Plan

None in the files. In the run itself: the Task 2 verify call moved to the background after 180 s and was awaited until it
reported exit 0.

## Issues Encountered

None.

## Next Phase Readiness

The branch is ready to merge. `main` has moved since the branch started and was not merged here.

## Self-Check: PASSED

The five modified files and this SUMMARY exist, and `4cda5678` and `accf2d0b` are the two commits on top of `435a533b`.

## Fixes after the verification

The orchestrator took in the findings of the first verification on 2026-12-26:

- WR-01, `contribute-to-axoniq`: the rule on the sections of an issue now rests on the practice of the maintainers. The
  example of the target's skill shows a case where the description explains everything; for a complex problem the
  maintainers spread the material over the sections, as in AxonIQ/AxonFramework#5311. The texts A2 and U2 of the plan
  carry the new wording.
- WR-02, `upstream-contribution`: the bullet on the body cites the detail tree for the depth and the sections and names
  only the typical ones.
- WR-03, `writing-for-readers`: the two example texts are named for their order, not as models for headings.
- IN-01, `writing-for-readers`: point 6 goes one level down "where the problem needs it".

WR-03 and IN-01 are not entries of the plan, so its comparison script reports them as the only differences.

The second verification found one more, fixed in a commit of its own:

- WR-04 and IN-06, `contribute-to-axoniq`: the example is now named as that of `issue-from-notes`, and the practice of
  the maintainers as what they mostly do. Of their recent requests with 400 words or more, 8 of 9 spread the material.
