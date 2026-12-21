---
phase: quick-261221-x4s
plan: 01
subsystem: upstream
tags: [upstream-records, UP-0004, UP-0020, UP-0032, work-plan]

requires:
  - phase: quick-261221-x4s
    provides: the plan of this task
provides:
  - UP-0020 records the approval of #5392, the red check and the posted reply
  - UP-0004 records the merge of #4995, the replies on #5387, the open point of the hook and the Next steps of 2026-12-21
  - UP-0032 records post 4, the reviews of both replies, the approval and post 5
  - The work plan holds G7a, the narrowed G7 and U1-U3 with their Waits rows
affects: [upstream-contribution, orchestrate-gsd, work-plan]

plan_head_before: e47b8d78c2afc1892fd4cd92a71af0cc798b0e75
plan_head_after: a2fe2be1fc9c778dee22a916cd831168fa34e7ef

actuals:
  tokens: 5150
  tasks: 3
  commits: 3

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - docs/upstream/0020-record-component-tag-resolved-twice.md
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/upstream/0032-tag-resolver-contract.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md

key-decisions:
  - "The reply on #5392 is recorded as Markdown source in a fenced block, because Vale reports its exclamation mark inside a blockquote and the skill forbids switching a rule off"
  - "No row for #4995 in the Waits table: it merged and nothing waits on it"
  - "The timing of U3 stays open as the author's decision"

requirements-completed: [UPS-01, UPS-03]

duration: 18min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-x4s Plan 01: Record the upstream events of 2026-12-21 Summary

**The approval of #5392, the merge of #4995, the hook choice on #5387 and the forum answer with its reviewed reply are recorded once each in UP-0020, UP-0004 and UP-0032, and the work plan schedules G7a and U1-U3.**

## Performance

- **Duration:** about 18 min
- **Started:** 2026-12-21T17:10Z (approximate)
- **Completed:** 2026-12-21T17:28Z
- **Tasks:** 3
- **Files modified:** 5 outside `.planning/quick/`

## Accomplishments

- UP-0020 ends with the approval of #5392 (review 6443234311 at 15:31:25Z), the maintainer's question quoted exactly,
  the cause of the red JDK 25 check, and the reply of 15:52:40Z (comment 7917939269) in a fenced block equal to the live
  body. It links UP-0032 for the reviews and UP-0004 for the hook.
- UP-0004 records the merge of #4995 with the two null fixes of #5328 in `main`, the two replies of 2026-12-18 that the
  record never held (the request for an opt-in issue and the focus comment), the choice of the hook on 2026-12-21 with
  the open point between that comment and post 4, and Next steps of 2026-12-21. The two last Contract bullets no longer
  wait.
- UP-0032 records post 4 in brief, the reviews of both replies with every finding and disposition of the orchestrator's
  notes, the approval, and post 5 as a blockquote equal to the live `/raw/6865/5`.
- The work plan holds G7a before G7, G7 depending on G7a and F5, units U1-U3, the new Waits rows and the completeness
  row. The contract todo points to U1.

## Task Commits

1. **Task 1: UP-0020 approval and reply (tracer)** - `2bff9bb4` (docs)
2. **Task 2: UP-0004 and UP-0032** - `f20ad331` (docs)
3. **Task 3: work plan and contract todo** - `a2fe2be1` (docs, amended once before any push, see Deviations)

## Files Created/Modified

- `docs/upstream/0020-record-component-tag-resolved-twice.md` - approval section, Prior reports sentence, `updated`
- `docs/upstream/0004-tag-resolver-value-classes.md` - three new sections, two Contract bullets, `updated`
- `docs/upstream/0032-tag-resolver-contract.md` - two new sections, Prior reports sentence, `updated`
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` - G7a, G7, U1-U3, Waits rows, completeness row
- `.planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md` - Answered section

## Live facts against the plan (read 2026-12-21, 17:16Z to 17:19Z, GET requests only)

| Fact | Plan | Live | Difference |
| --- | --- | --- | --- |
| #4995 merged, head, merge commit, milestone | 12:22:03Z, `976274051d`, `652735362f`, 5.5.0 | same | none |
| `smcvb` review of #4995 | 6438649839, 10:40:28Z | same | none |
| CodeRabbit 4970600634 and reply 5000851049 | 2026-12-17T23:17:04Z, 2026-12-21T12:04:17Z | same | none |
| CodeRabbit review 6439877099 | 12:11:32Z, two Minor findings | same (lines 63 and 79) | none |
| Co-authored commits | `2a317e18c0`, `efc24427c8` | same; fix commit `976274051d` committed 12:02:30Z | none |
| #5387 comment 7843568358, reply 4978804602, comment 7916946431 | 14:35:44Z, 14:35:42Z (thread 4966347274), 15:18:16Z | same; body of the last equals I5 | none |
| #5387 state | open, not a draft, `241723f188`, blocked, three reviewers | same | none |
| `smcvb` on #5387 | "no comment after 2026-12-11" | no issue comment, review comment or review at all | stated as "no comment or review" in UP-0004 |
| #5392 review 6443234311 | APPROVED 15:31:25Z on `724ebe0656` | same; the question is on line 8 of the body | none |
| #5392 comment 7917939269 | 15:52:40Z, body equals I2 | same, equal to I2 | none |
| #5392 state | open, not merged, `724ebe0656`, unstable | same | none |
| Topic 6865 posts 4 and 5 | 15:01:30Z staff and moderator, 15:54:08Z reply to post 4 | same; raw 4 equals I4 and raw 5 equals I3 | none |

## Corrections to the task brief (from the plan objective, all applied)

- The opt-in issue request of 2026-12-18 and the focus comment are recorded in UP-0004; U3 is added.
- #4995 is recorded with the two Minor findings on the author's own commit, not on the co-authored ones.
- The #5392 reply is in a fenced block, because Vale reports the exclamation mark of its first sentence in a blockquote.
  Post 5 stays a blockquote and passes Vale.
- The two Contract bullets that waited on answers are updated.
- No search before the two replies is stated plainly in both Prior reports sections.
- No Waits row for #4995.
- The contract todo points to U1.

## Verification

| Command | Result | Commit |
| --- | --- | --- |
| Task 1 automated verify (`bash`, includes `./gradlew checkUpstreamRecords spotlessCheck --console=plain -q` and `scripts/lint.sh editorconfig typos vale latin-script eol`) | exit 0; fenced text equals the live comment body | `2bff9bb4` |
| Task 2 automated verify (same two commands plus the live raw post 5 comparison) | exit 0; blockquote equals live `/raw/6865/5` | `f20ad331` |
| Task 3 automated verify, `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q` | exit 0 | `a2fe2be1` |
| Task 3 automated verify, `mise x -- scripts/lint.sh` (all steps) | 17 steps, 17 passed, 0 failed, 0 skipped; shell tests 70 passed, 0 failed | `a2fe2be1` |
| `git diff --name-only` against the fork point | only the five files outside `.planning/quick/` | `a2fe2be1` |

Vale printed three warnings in `docs/agent-skills-survey.md` (first person), a file this task does not touch; the step
passed with 0 errors. Qodana did not run: no Kotlin or Gradle file changed (section 3 of `verify-before-commit`).

## Decisions Made

- The reviews table of UP-0032 lists the failed first Codex run nowhere, as the plan says.
- Raised-by cells use "Opus" and "Codex" as the orchestrator's notes name them, with "reader pass" where the notes name it.
- G7a keeps `workaround: false` until G7 adds the marker (ADR-0013), as planned.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Gate pattern `| U1 ` matched two rows of the Waits table**
- **Found during:** Task 3 (the verify script exited without output)
- **Issue:** the plan words the condition of the U2 row as "U1 published, ...", so its second cell also starts with
  `| U1 ` and the gate that wants exactly one such row failed.
- **Fix:** the condition cell reads "The issues and pull request of U1 published, then after the push the maintainers'
  review of #5387". Same meaning, no new fact.
- **Files modified:** `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`
- **Commit:** folded into `a2fe2be1` by amending the unpushed commit before the final verify run.

**2. [Rule 1 - Bug] Vale spelling error on "redeclared"**
- **Found during:** Task 2 (lint before the commit)
- **Fix:** reworded to "a field that a subclass declares again", following the order of `verify-before-commit`
  (reword before any vocabulary entry). No commit held the word.
- **Files modified:** `docs/upstream/0032-tag-resolver-contract.md`
- **Commit:** `f20ad331`

**Total deviations:** 2 auto-fixed (2 Rule 1). **Impact:** wording only; no scope change.

### Other observations

- The live body of comment 7917939269 has its exclamation mark inside the first sentence ("... sample app! I have
  nothing ..."), not as the first character; the fenced block holds it byte for byte.
- The contract todo still says 5.4.1 for the POM in its Problem section; G7a says to read the POM at the catalog
  version 5.4.3, as the plan instructs.

## Known Stubs

None.

## Threat Flags

None. Only GET requests reached GitHub and the forum; nothing was posted, edited or pushed.

## Decisions for the author

1. **When to answer MateuszNaKodach's request of 2026-12-18 to open the opt-in issue (unit U3, UP-0004).** The request
   has waited since 2026-12-18 and no issue is open. ADR-0030 asks for a short acknowledgment soon when the answer takes
   time. The timing is open and recorded as the author's decision.
2. **Whether the missing search before the two replies of 2026-12-21 belongs in the next `reconcile-knowledge` run
   (UP-0020, UP-0032).** Both Prior reports sections say that no search was recorded before the replies.

## Self-Check: PASSED

- Files: all five modified files exist and match the verify gates.
- Commits `2bff9bb4`, `f20ad331` and `a2fe2be1` are ancestors of HEAD (3 commits since `e47b8d78`).
