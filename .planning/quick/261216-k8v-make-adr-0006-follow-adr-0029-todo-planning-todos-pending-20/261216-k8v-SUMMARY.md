---
phase: quick-261216-k8v
plan: 01
subsystem: docs
tags: [adr, adr-0029, decision-record-capture, creation-slices, conflict-retry]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this change applies to ADR-0006
provides:
  - ADR-0006 narrowed to decision-record capture, with the retry reduced to what capture needs and a citation of ADR-0024
  - the creation-slice rule stated once, in ADR-0026, as the bullet Creation slices
affects: [the spike-findings skill, ADR-0024 line 134, the codebase map, the todo list in STATE.md]
actuals:
  tasks: 2
  commits: 2
tech-stack:
  added: []
  patterns: [one ADR per reason to change, a rule has one owner and others cite it by plain-text ID or link from the user]
key-files:
  created:
    - .planning/todos/completed/2026-12-14-make-adr-0006-follow-adr-0029.md
  modified:
    - docs/adr/0006-decision-record-capture.md
    - docs/adr/0026-one-narrow-decision-model-per-slice.md
key-decisions:
  - "The Retries bullet of ADR-0006 keeps only the per-attempt record and cites ADR-0024 for the placement (D-A)"
  - "The creation-slice rule moves to ADR-0026 in its current form and ADR-0006 keeps a citation (D-D, D-E)"
requirements-completed: []
duration: about 25 min
completed: 2026-12-16
status: complete
plan_head_before: 1d7cb5d308e54b5ca48b8123a3ff40e2cfb2736c
plan_head_after: 20be538c042f94ead07585410c3971950b4b59db
commits: 2
---

# Phase quick-261216-k8v Plan 01: Make ADR-0006 follow ADR-0029 Summary

**ADR-0006 now decides only how decision records are captured; its retry bullet cites ADR-0024 for the placement, and the creation-slice rule has one owner, the new bullet Creation slices of ADR-0026.**

## Performance

- **Tasks:** 2 of 2
- **Files:** 2 ADRs changed, 1 todo moved to `completed/` with an Outcome note, this SUMMARY
- **Commits:** `5d295f1d` (Task 1, the two ADRs), `20be538c` (Task 2, the todo)

## Accomplishments

- ADR-0006 lost the drifted copy of the retry placement. The bullet Retries says that each retry is a new attempt of the
  same command with a record of its own, numbered by the command identifier, and links ADR-0024 as the owner of where
  and how a conflict is retried. The consequence on the order constant, the entry of the remote-conflict record (UP-0003)
  and the dispatch-side clause of the update of 2026-11-28 left with it.
- The creation-slice rule is stated once, in ADR-0026, between The decision model and The creator, in its current form,
  with a dated update note. ADR-0006 keeps a citation at the end of its consequence on decisions that source nothing.
- Every unit of the two ADRs that the plan does not name is byte-identical to f256b067, which the gate of Task 1
  proved with diffs, and each ADR carries 2026-12-16 and one update note that says it changed no decision.
- The todo is closed with an Outcome note.

## Task Commits

1. **Task 1: reduce ADR-0006 to the capture and move the creation-slice rule to ADR-0026** - `5d295f1d` (docs)
2. **Task 2: close the todo (SUMMARY left uncommitted for the orchestrator)** - `20be538c` (docs)

## Decisions

- **D-A (the retry bullet).** Executed as proposed. The label is Retries and the text is: each retry of a conflict, which
  ADR-0024 places and bounds, is a new attempt of the same command, the decorator writes a record of its own for it and
  numbers the attempts of one command by the command identifier. It carries the only link to ADR-0024.
- **D-B (the order constant).** The Bad consequence on the order constant of the distributed command bus is deleted;
  ADR-0024 states the same consequence in its own Consequences.
- **D-C (what the copy took with it).** The bullet Upstream records drops the remote-conflict record (UP-0003) and keeps
  UP-0001, UP-0002 and UP-0015 with their parentheses, joined as "A, B and C". The update note of 2026-11-28 keeps the
  repeated read, commit 7941ef2, UP-0015, plan 03-11 and the Confirmation part, and loses the dispatch-side clause and
  its experiment.
- **D-D (the owner of the creation-slice rule).** ADR-0026 gets the bullet Creation slices with the proposed text and no
  link, because ADR-0006 uses ADR-0026 and not the reverse. The decision-makers and Confirmation of ADR-0026 stay as
  they are: the bullet about the test class of each slice already covers `CreateCourseTest` and `RegisterStudentTest`.
- **D-E (the citation in ADR-0006).** The bullet Creation commands is deleted. The consequence on decisions that source
  nothing keeps its text and ends with "(see Creation slices in ADR-0026)", linked.
- **D-F (dates and notes).** Both ADRs carry 2026-12-16 in `date:` and one update note as the last bullet of More
  Information, starting "The update of 2026-12-16 (quick task 261216-k8v) changed no decision." The notes use plain-text
  IDs only.

## Change map

Units of ADR-0006 and ADR-0026 at f256b067. Every other unit is unchanged and byte-identical.

| Unit at f256b067 | Destination | Form | Why |
| --- | --- | --- | --- |
| ADR-0006 front matter, `date:` | ADR-0006 | replaced (2026-12-16) | the template pairs an update note with a new date |
| ADR-0006 title, Context, Decision Drivers, Considered Options (lines 7-34) | ADR-0006 | unchanged | they state the capture; line 26 is the need that the bullet Retries serves |
| ADR-0006 chosen-option paragraph and "How the pieces fit:" | ADR-0006 | unchanged | capture |
| **Capture** (Decision Outcome bullet) | ADR-0006 | unchanged | the decision itself |
| **The conflicting event** (Decision Outcome bullet) | ADR-0006 | unchanged | part of the capture (UP-0002, UP-0015) |
| **Retries on the handling side** (Decision Outcome bullet) | ADR-0006 bullet **Retries** | replaced | rule 2 of ADR-0029: the placement belongs to ADR-0024, and the copy had drifted |
| **Creation commands** (Decision Outcome bullet) | ADR-0026 bullet **Creation slices** | deleted here, added there | rule 1 of ADR-0029: a modelling rule that has nothing to do with capture |
| Consequences: slices never see capture, every retry is a full record, `@Internal` interface | ADR-0006 | unchanged | capture |
| Consequences: the retry placement depends on the order constant | ADR-0024 (already states it) | deleted | the retry left, so did its consequence (D-B) |
| Consequences: decisions that source nothing leave a gap | ADR-0006 | kept, citation of ADR-0026 appended | the gap is a capture consequence, the rule is not (D-E) |
| Consequences: a conflict whose event is not shown yet delays the retry | ADR-0006 | unchanged | the repeated read is capture |
| Confirmation, Pros and Cons of the Options | ADR-0006 | unchanged | capture |
| More Information: spike, decisions, revisit | ADR-0006 | unchanged | capture |
| More Information: Upstream records | ADR-0006 | cut | the entry of UP-0003 went with the retry (D-C) |
| More Information: update of 2026-11-28 | ADR-0006 | cut to its capture part | the dispatch-side clause belongs to ADR-0024 (D-C) |
| New | ADR-0006 update note of 2026-12-16 | added | names what left and where it went (D-F) |
| ADR-0026 front matter, `date:` | ADR-0026 | replaced (2026-12-16) | an update note comes with a new date |
| ADR-0026 The slice, The decision model | ADR-0026 | unchanged | |
| New | ADR-0026 bullet **Creation slices**, between The decision model and The creator | added | one owner of the rule (D-D) |
| ADR-0026 The creator, The handler, the table, No shared model, Consequences, Confirmation, Pros and Cons | ADR-0026 | unchanged | the table applies the new rule and still reads the same |
| ADR-0026 More Information | ADR-0026 | unchanged, update note appended | D-F |

## ADR-0029 review

**ADR-0006.** Purpose: one decorator on the event storage engine records every command attempt, with no capture code in
any slice.

1. One purpose and one reason to change: yes. It changes when Axon offers a supported extension point or changes
   `EventStorageEngine`, which the Revisit bullet names. The retry placement and the slice modelling no longer move it.
2. Every rule written only here: yes. The bullet Retries states one capture fact, a record per attempt numbered by the
   command identifier, and leaves the placement, the order, the policy and the back-off to ADR-0024. ADR-0020 owns how
   the reference (`commandId`, `attempt`) is stored on the record and the event, and the bullet does not restate that.
   The creation-slice rule is cited, not stated.
3. Every link points to the owner of something it uses: yes. ADR-0024 for the placement, ADR-0026 for the creation-slice
   rule, UP-0001, UP-0002 and UP-0015 as reason citations. ADR-0024 links back to ADR-0006 (below), but a link out of a
   record is a reason citation and `link-cycles` reads none.

**ADR-0026.** Purpose: every command slice has one narrow decision model whose criteria are the boundary of its rule.

1. One purpose and one reason to change: yes. The bullet Creation slices says what the criteria of a creating slice must
   hold, which is the boundary question the ADR already answers.
2. Every rule written only here: yes. The new bullet does not repeat the creator bullet (that one explains why a forced
   creator keeps the sourcing so that the append carries a condition, this one says which criteria a creation needs) and
   the table only applies the rule. The spike-findings skill restates it (see the table below), which an open todo
   covers.
3. Every link points to the owner of something it uses: yes. The bullet adds no link, and the link set of the file is the
   one of f256b067.

Findings that this item cannot fix inside the two ADRs:

- `docs/adr/0024-bounded-conflict-retry-and-typed-overload.md:134` says that ADR-0024 "refines the retry sketched in"
  ADR-0006, "which had a fixed number of attempts and exponential back-off". ADR-0006 no longer sketches a retry.
  Proposal: reword the sentence to say that ADR-0024 replaced the first retry, with the date, and drop the link text that
  points at a bullet that is gone. ADR-0024 was not edited.

## Citations and restatements of ADR-0006

Hits of the commands of the plan at the committed HEAD, outside the planning history and `docs/upstream/`. G marks a
governed path (`governance/governed-paths.txt` names none of these files), GEN a line inside the generated sections of
`.claude/CLAUDE.md`.

| File:line | Cites or restates | Now in | Repointing todo |
| --- | --- | --- | --- |
| `.claude/CLAUDE.md:278` (GEN, source `.planning/codebase/ARCHITECTURE.md:64`) | cites ADR-0006 for the decorator workarounds of the capture (the row of `DecisionCaptureEngine`) | stays in ADR-0006 | none |
| `.planning/STATE.md:154` | lists the pending todo `2026-12-14-make-adr-0006-follow-adr-0029` by its old `pending/` path | the todo is in `completed/` now | none: the orchestrator updates STATE.md when it closes the batch |
| `.planning/STATE.md:257` | history row of quick task 261128-e19, which updated ADR-0006 | history, stays | none |
| `.planning/codebase/ARCHITECTURE.md:64` | cites ADR-0006 for the capture workarounds | stays in ADR-0006 | none |
| `.planning/codebase/CONCERNS.md:233` | cites ADR-0006 for per-slice stamping as the fallback, which stays in ADR-0006 | stays in ADR-0006 | none |
| `.planning/codebase/INTEGRATIONS.md:39` | cites ADR-0006 for the decorator of `EventStorageEngine` | stays in ADR-0006 | none |
| `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:49` | cites ADR-0006 for the per-slice stamping fallback | stays in ADR-0006 | none |
| `docs/adr/0020-decision-records-as-diagnostic-events.md:42` | cites ADR-0006 for how a record is captured | stays in ADR-0006 | none |
| `docs/adr/0020-decision-records-as-diagnostic-events.md:202` | cites ADR-0006 for the extension point that the revisit criterion waits for | stays in ADR-0006 | none |
| `docs/adr/0024-bounded-conflict-retry-and-typed-overload.md:134` | cites ADR-0006 for the retry it sketched, a rule that left ADR-0006 | ADR-0024 itself | none: reported as a finding above |
| `docs/adr/0026-one-narrow-decision-model-per-slice.md:189` | names ADR-0006 as the former place of the creation-slice rule in the new update note | ADR-0026 | none |
| `.claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md:25-47, 62-66, 78-79` | restates the retry placement that ADR-0006 used to carry (decorator at `MIN+10`, no `RetryScheduler`, default placement) | ADR-0024 | `.planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md` |
| `.claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md:67-69` | restates the creation-slice rule | ADR-0026 | `.planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md`, which names the ADR-0006 todo as the place of the owner; that owner is ADR-0026 now |
| `.claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/README.md:74-78, 102` | restates the retry placement | ADR-0024 | the same spike-findings todo |
| `.claude/skills/spike-findings-axon5-dcb-courses/sources/001-decision-record-capture/README.md:90-92` | restates the creation-slice rule | ADR-0026 | the same spike-findings todo |
| `.planning/codebase/ARCHITECTURE.md:139, 254, 258` and `.claude/CLAUDE.md:393, 397` | state the current retry placement (`ConflictRetryingCommandBus`, no `RetryScheduler`) | ADR-0024 and `retry/ConflictRetry.kt` | `2026-12-14-make-the-codebase-map-follow-adr-0029.md` and `2026-12-14-make-the-hand-written-claude-md-follow-adr-0029.md` already cover the codebase map and the hand-written part |
| `.planning/spikes/WRAP-UP-SUMMARY.md:26` | restates the creation-slice rule in the spike wrap-up | ADR-0026 | none: a spike record, listed with the planning history |

The skill files are not edited by this item, and ADR-0024 is only reported on.

Record classes that cite ADR-0006 and stay, with the counts at the committed HEAD:

- `docs/upstream/`: 1 file, 2 lines. Links out of a record are reason citations (ADR-0029 rule 4).
- `.planning/quick/`: 8 files, 135 lines. Planning history, reason citations.
- `.planning/phases/`: 10 files, 25 lines. Planning history, reason citations.
- `.planning/todos/`: 3 files, 13 lines, among them this item's closed todo. Planning history.
- `.planning/debug/`: 3 files, 6 lines. Planning history.
- `.planning/spikes/`: the spike record of the creation-slice rule stays as the finding it is.

## Notes for the orchestrator

- `checkAdrs` passed with no gap report in this worktree (ADR-0001 to ADR-0039, no ADR added by this item).
- No pending todo covers: the sentence of ADR-0024 line 134 (finding above), and the line of
  `.planning/spikes/WRAP-UP-SUMMARY.md` that restates the creation-slice rule (a spike record, left as it is).
- The todo `.planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md` (section Full-read audit
  findings) points to the ADR-0006 todo for the owner of the creation-slice rule. That owner is ADR-0026 now. The
  spike-findings skill stays unedited, so that todo needs its own decision.
- `.planning/STATE.md:154` still lists the closed todo under its `pending/` path. The batch completion updates it.
- The sibling items reserve ADR-0040 to ADR-0043, so nothing here collides with them. This item changed only the two
  ADRs, the todo and this directory.

## Verification

Commands run from the repository root through `mise x --` where the plan names it.

- Task 1 gate (the automated block of the plan: diffs against f256b067, the label sequence, the required parts, the
  negative literals, the link sets, then the commands below), run on `5d295f1d`: exit 0.
- `bash scripts/adr/shape-check.sh docs/adr/0026-one-narrow-decision-model-per-slice.md`: exit 0, on `5d295f1d` and on
  `20be538c`.
- `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain`: BUILD SUCCESSFUL, no gap report, on `5d295f1d`.
- `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles`: 6 steps, 6 passed, on `5d295f1d`.
- Task 2 gate (the automated block of the plan: SUMMARY sections and entries, every bold label of the base Decision
  Outcome, every citing file, the todo moved, Latin script, the scope of the changed paths, the uncommitted paths), then
  `bash scripts/adr/shape-check.sh docs/adr/0026-one-narrow-decision-model-per-slice.md`, then
  `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  (BUILD SUCCESSFUL; the tasks were up to date or came from the build cache, because the second commit moved only a
  planning todo that none of them reads) and `mise x -- scripts/lint.sh` (14 steps, 14 passed,
  0 failed): exit 0, on `20be538c` with this SUMMARY uncommitted.
- No Kotlin or Gradle file changed, so Qodana did not run.

## Self-Check: PASSED

- `docs/adr/0006-decision-record-capture.md`, `docs/adr/0026-one-narrow-decision-model-per-slice.md` and
  `.planning/todos/completed/2026-12-14-make-adr-0006-follow-adr-0029.md` exist; the pending todo is gone.
- Commits `5d295f1d` and `20be538c` are ancestors of HEAD, and `plan_head_before` (1d7cb5d3) to HEAD holds exactly two
  commits.
