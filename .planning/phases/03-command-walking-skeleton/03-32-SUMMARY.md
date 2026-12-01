---
phase: 03-command-walking-skeleton
plan: 32
subsystem: docs
tags: [adr, documentation, reader-test, dcb, aggregates, uat-gap]

requires:
  - phase: 03-command-walking-skeleton
    provides: "plans 03-30 and 03-31: reader-test and shape-check scripts, the scenario-led template, ADR-0021, 0022 and 0024 rewritten"
provides:
  - "ADR-0020 Coming from aggregates rewritten as the cost DCB adds and the decision record that pays it, reader-tested"
affects: [03-command-walking-skeleton, phase-13-documentation]

actuals:
  tokens: 2000
  tasks: 1
  commits: 3

plan_head_before: 6676abb56b841045d6be2ba5814ed3588bda2384
plan_head_after: 1dda6b24ae3383f8e97862fafcccb3092106b13b

tech-stack:
  added: []
  patterns:
    - "Inverted case of the scenario-led Coming from aggregates subsection: what aggregates give for free, what DCB has to add"

key-files:
  created: []
  modified:
    - docs/adr/0020-decision-records-as-diagnostic-events.md

key-decisions:
  - "ADR-0023 stays unchanged in this branch: its reader test failed three rounds in the first attempt and three more in the second (a fresh cap after the author's decision), so Task 2 is blocked at the cap and Task 3 was not started"

requirements-completed: []

coverage:
  - id: D1
    description: "ADR-0020 opens its Context with a scenario-led Coming from aggregates subsection framed as a cost that DCB adds, with the rest of the Context unchanged under In this project and one G-03-116 note"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "scripts/adr/shape-check.sh docs/adr/0020-decision-records-as-diagnostic-events.md 2fa353d"
        status: pass
      - kind: other
        ref: "mise x -- scripts/adr/reader-test.sh docs/adr/0020-decision-records-as-diagnostic-events.md .planning/phases/03-command-walking-skeleton/03-32-PLAN.md <dir>"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest --console=plain"
        status: pass
    human_judgment: true
    rationale: "The author re-reads the rewritten subsections at UAT test 116; the reader test is evidence, not a replacement for that reading (AD-5)"
  - id: D2
    description: "ADR-0023 and ADR-0026 rewritten in the proven shape and the six ADRs checked together"
    requirement: DOC-03
    verification: []
    human_judgment: true
    rationale: "Not delivered: the ADR-0023 reader test failed three rounds in each of two attempts (Task 2 blocked at the cap) and Task 3 was not started"

duration: 45min
completed: 2026-12-01
status: halted
---

# Phase 03 Plan 32: Remaining Coming-from-aggregates rewrites (ADR-0020, 0023, 0026) Summary

**ADR-0020 now opens with the thirty-first rejected student and shows the decision record as the cost DCB adds over an aggregate stream, reader-tested; ADR-0023 is blocked at the three-round cap in two attempts (six rounds) and ADR-0026 was not started.**

## Status

`status: halted`. Task 1 (ADR-0020, tracer) is complete and committed. Task 2 (ADR-0023) failed its reader test in three
rounds in the first attempt and, after the author chose to retry in a fresh agent with a fresh cap (gate, scripts,
points blocks and AD-5 pass rule unchanged), in three more rounds in the second attempt. That is the cap of the plan
("After three failed rounds stop and report the task blocked with the last text and verdict") reached twice. Task 3 (ADR-0026, and the set-wide check of all six ADRs) has the precondition "Task 2 passed its reader test
in this worktree" and was not started. G-03-116 is therefore not closed: ADR-0023 and ADR-0026 still carry the old
subsection. The failing ADR-0023 text was reverted (`git checkout -- docs/adr/0023-event-catalogue-and-versioning.md`)
so the branch holds a consistent state; the last text is recorded below.

## Performance

- **Duration:** about 45 min (not measured to the second)
- **Completed:** 2026-12-01
- **Tasks:** 1 of 3 complete (Task 2 blocked, Task 3 not started)
- **Files modified:** 1

## Accomplishments

- ADR-0020 `### Coming from aggregates` rewritten as the inverted case: a course with thirty seats turns the
  thirty-first student away, and someone later asks why; an aggregate stream up to one version answers that for free;
  here no single stream describes what the decision read, and a rejection or lost race stores no business event, so a
  small diagnostic event per attempt pays the cost; no business decision reads it, so it never disturbs one.
- The subsection opens the Context, the original Context is unchanged under `### In this project`, and one dated More
  Information note (plan 03-32, G-03-116) says no decision changed.
- Reader test passed on the committed text with 3 of 3 readers clear, 3 of 3 judges per heading and nothing reported.

## Task Commits

1. **Task 1: ADR-0020 as the cost DCB adds** - `2a53831` (docs)
2. **Task 2: ADR-0023** - blocked at the cap, no commit
3. **Task 3: ADR-0026 and the set** - not started

**Plan metadata:** the commit of this SUMMARY.

## Reader test

### ADR-0020 (passed in round 3, then re-verified on the committed text)

| Round | Text | Directory | Result |
|-------|------|-----------|--------|
| 1 | first text | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.wLoYx2Rcdw` | FAIL: "the facts that business decisions read" and "up to which point in the history of the event store" counted by two or more readers; 1 of 3 readers clear; 2 of 3 judges found the With DCB points conveyed |
| 2 | second text | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.eJJli6Cpq5` | FAIL: "diagnostic event" and "the position of the newest event it had seen" counted; 3 of 3 clear; 2 of 3 With DCB |
| 3 | third text (committed in `2a53831`) | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.FnlJds1yIw` | PASS |
| 4 | the same text, full verify command after the commit | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.8WmOzbequ1` | PASS |

Compact verdicts:

- Round 1: `{"pass":false,"unexplained_terms":["the facts that business decisions read","up to which point in the history of the event store"],"outside_references":[],"reported_by_one_reader_only":["business event","diagnostic event","the view as the decision saw it","what the decision read"],"clear_runs":1,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":2}`
- Round 2: `{"pass":false,"unexplained_terms":["diagnostic event","the position of the newest event it had seen","the position of the newest event it had seen in the event store"],"outside_references":[],"reported_by_one_reader_only":["which events the decision asked for"],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":2}`
- Round 3: `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":2}`
- Round 4 (the passing round of record, on the committed text): `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`

Reported by one reader only (for the author's re-reading at UAT test 116), passing round of record (round 4): none.
Round 3 also reported none; the one-reader hints of the failed rounds ("business event", "the view as the decision saw
it", "what the decision read", "which events the decision asked for") belong to earlier wording that no longer exists in
the text, except that "which events the decision asked for" is still in the final text and is worth the author's reading.

First reader's retelling in round 4:

- scenario: A course has thirty seats. When a thirty-first student tries to subscribe, the system refuses. Afterwards a
  developer (bug report), a support person (upset student) or a demo screen listing all attempts wants to know why, i.e.
  what the system knew when it said no.
- with_aggregates: The command loads one aggregate, the course, as a single stream up to a known version. Replaying the
  stream to that version shows exactly the thirty subscriptions the command saw, and nothing else could have influenced
  it. So the version number is the memory of the decision and the stream is the evidence; the explanation comes almost
  for free.
- with_dcb: The project's subscription decision reads events about both the course (seats taken) and the student
  (courses already held), so it is not tied to one stream and no single stream/version describes what it saw. Newer
  events then erase that picture, and a rejection or lost race stores no business event. So for every command attempt the
  project stores a separate small event, a note about the attempt. It records which events the decision asked for, the
  number of the newest event seen (the store's global order number), and the outcome: stored, rejected, lost to another
  command, or technical failure. No business decision reads these notes, so writing them never causes collisions, waits
  or changed decisions. The outcome differs because the knowledge is written down explicitly instead of coming from the
  stream version.

Judges' missed points in round 4: none (`[[],[],[]]`). In round 3 one judge missed the "cost that DCB adds" sentence
of the With DCB block (the retelling said "cost of this design"); in round 4 all three judges found it.

DCB terms that remain in the subsection, with the words that explain them where they appear:

- "event store" and "stream": background words of the reader definition.
- The consistency check (what DCB calls the consistency marker) is told as "the number of the newest event it had seen
  (the event store numbers every event in the order it was stored)"; the criteria are told as "which events the
  decision asked for". No DCB term (tag, criteria, consistency marker, append condition, sourcing, consistency boundary)
  and no word "DCB" appears.

### ADR-0023 (blocked: three failed rounds in each of two attempts)

#### First attempt

| Round | Directory | Result |
|-------|-----------|--------|
| 1 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.WlUq3MFtAM` | FAIL: outside reference "the rules for naming, shaping and versioning events" (counted); 3 of 3 clear; all headings conveyed |
| 2 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.0cVeUTVaeI` | FAIL: no counted term or reference, 3 of 3 clear, but only 1 of 3 judges found the With DCB points conveyed (the labels and the rules for naming, shaping and versioning were missed) |
| 3 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.cQVfDL5CVl` | FAIL: outside reference "This project therefore sets its own rules for how events are named, shaped and versioned" (counted); 3 of 3 clear; all headings conveyed |

Compact verdicts:

- Round 1: `{"pass":false,"unexplained_terms":[],"outside_references":["the rules for naming, shaping and versioning events"],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`
- Round 2: `{"pass":false,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":["decisions","labels","migration"],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":1}`
- Round 3 (last): `{"pass":false,"unexplained_terms":[],"outside_references":["this project therefore sets its own rules for how events are named, shaped and versioned"],"reported_by_one_reader_only":["a decision about the course","decisions"],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`

What the three rounds show: the scenario, with-aggregates and with-DCB halves are conveyed and clear in every round. The
only recurring failure is the last sentence, which carries the point "the labels are part of what an event promises, which
is why the rules for naming, shaping and versioning events must cover them". Worded as a reference to rules ("the
rules for ...", "this project sets its own rules ..."), two or more readers report it as an outside reference. Worded
with no mention of rules (round 2: "the labels need the same care as the fields ... a wrong label costs a migration"),
no reader objects but two judges miss the point. A fourth attempt could state in the same sentence what the rules
require instead of naming them, for example that an event's name, its fields, its version and its labels are all fixed
once stored, so each is decided with care and the labels get the same checks as the fields; this is a suggestion, not
tried.

Last text of the subsection (round 3, reverted, not committed):

```text
Alice subscribes to the course Event Modeling. That is one fact, and it concerns two things at once: the course now has
one more student, and Alice now has one more course.

With aggregates, an event belongs to the stream of exactly one aggregate, so it is stored either with the course or with
Alice. Whichever side gets it, the other side learns of the subscription only through a second event, usually raised by
a saga, or keeps its own copy of the other side's data to check its rules. Between the two events, or after one of them
fails, the course and the student disagree about whether Alice is subscribed. A copy goes stale as soon as the original
data changes.

In this project the system stores one event for the fact and labels it with both the course and the student. A label is
a short name and value attached to an event, by which later decisions find it. A decision about the course and a
decision about Alice both find the same event, so no second event, no saga and no copy are needed. The labels are stored
with every event and cannot be changed afterwards, so they are part of what an event promises to everybody who reads it
in the future. This project therefore sets its own rules for how events are named, shaped and versioned, and the rules
cover the labels as well as the fields: a wrong label costs a migration, just as a wrong field does.
```

#### Second attempt (continuation agent, fresh three-round cap)

Applied the untried suggestion of the first attempt: the closing point no longer refers to "rules"; it says in plain
words what the care requires. No prompt, point or script was touched; the shape check passed in every round.

| Round | Directory | Result |
|-------|-----------|--------|
| 1 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.qFrmLkRhf7` | FAIL: outside reference "This ADR therefore asks the same care of all three" (counted, the writer's own wording); "decision", "decisions" and "labels" counted as unexplained terms; 2 of 3 clear; 0 of 3 judges found the With DCB points conveyed (the last paragraph was left out of every retelling) |
| 2 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.Y3QuFhMSro` | FAIL: no counted term or reference, 3 of 3 clear, but only 1 of 3 judges found the With DCB points conveyed (two retellings stopped after the lookup mechanism and dropped the closing paragraph about labels being stored once) |
| 3 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.sHM0co8yiZ` | FAIL: outside reference "the way events are named, shaped and versioned" (counted by two readers); no counted term; 2 of 3 clear; 3 of 3 judges found every heading conveyed |

Compact verdicts:

- Round 1: `{"pass":false,"unexplained_terms":["decision","decisions","labels"],"outside_references":["this adr therefore asks","this adr therefore asks the same care of all three"],"reported_by_one_reader_only":["adr"],"clear_runs":2,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":0}`
- Round 2: `{"pass":false,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":1}`
- Round 3 (last): `{"pass":false,"unexplained_terms":[],"outside_references":["the way events are named, shaped and versioned","the way events are named, shaped and versioned has to cover the labels too"],"reported_by_one_reader_only":[],"clear_runs":2,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`

What the second attempt shows, over both attempts:

- The scenario and With aggregates halves pass in all six rounds. The With DCB half is conveyed by the judges only when
  the closing point (the labels are stored with the event and cannot change, so they fall under the same care as the
  name, fields and version) sits inside the paragraph that tells the mechanism and the readers keep it in their
  retelling. Placed in its own paragraph (round 2), readers dropped it from the retelling.
- The closing point is the one sentence that names naming, shaping and versioning. Whenever it names them as
  something the project does elsewhere ("the rules for ...", "this project sets its own rules ...", "the way events are
  named, shaped and versioned has to cover ..."), two of three readers count it as an outside reference, in four of the
  six rounds. Round 3 of the second attempt had no counted term, with-DCB conveyed by 3 of 3 judges and only that one
  reference failing the round.
- Untried: state the requirements as the care a label is held to (an event is named for what happened, its fields stay
  readable when business rules change, a change that would break reading an old event gets a new version, and a label
  is chosen once and never edited) without any noun phrase that names a body of rules or a process, in the same
  paragraph as the mechanism. The count of clear readers also varies run to run (2 or 3 with similar wording), so a
  further attempt may need more than one try.

Last text of the subsection (second attempt, round 3, reverted, not committed):

```text
Alice subscribes to the course Event Modeling. That is one fact, and it concerns two things at once: the course now has
one more student, and Alice now has one more course.

With aggregates, an event belongs to the stream of exactly one aggregate, so it is stored either with the course or with
Alice. Whichever side gets it, the other side learns of the subscription only through a second event, usually raised by
a saga, or keeps its own copy of the other side's data to check its rules. Between the two events, or after one of them
fails, the course and the student disagree about whether Alice is subscribed. A copy goes stale as soon as the original
data changes.

In this project the system stores one event for the fact and attaches two labels to it, one naming the course and one
naming the student. A label is a short name with a value, stored on the event, and it is how the system finds events
later. When it decides whether the course can take one more student, it looks up the events labelled with that course;
when it decides whether Alice may take one more course, it looks up the events labelled with Alice. Both find the same
event, so no second event, no saga and no copy are needed.

The design has a price: everything the system finds events by is now stored in the event itself and cannot be changed
afterwards. A label is therefore part of what an event promises to everybody who reads it in the future, just like its
name and its fields, and it needs the same care. That is why the way events are named, shaped and versioned has to cover
the labels too: a name that says what happened, fields that stay readable when business rules change, a new version for
any change that would break reading an old event, and labels that are chosen once and never edited.
```

ADR-0026: not started.

## Verification

- `scripts/adr/shape-check.sh docs/adr/0020-decision-records-as-diagnostic-events.md 2fa353d` - `shape: PASS` on `2a53831`.
- `mise x -- scripts/adr/reader-test.sh docs/adr/0020-decision-records-as-diagnostic-events.md .planning/phases/03-command-walking-skeleton/03-32-PLAN.md <dir>` - `ADR-0020 reader test: PASS (majority of 3 runs)` on `2a53831` (round 4).
- `mise x -- ./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest --console=plain` - `BUILD SUCCESSFUL in 1s` on `2a53831` (Gradle output in `gradle.txt` of the round-4 directory).
- `mise x -- editorconfig-checker` - exit 0 on `2a53831`.
- `mise x -- vale --no-global --config .vale.ini docs/adr/0020-decision-records-as-diagnostic-events.md` - 0 errors, 0 warnings, 0 suggestions on `2a53831`.
- `mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/0020-decision-records-as-diagnostic-events.md` - exit 0 on `2a53831`.
- `grep -c 'G-03-116' docs/adr/0020-decision-records-as-diagnostic-events.md` - `1`.
- Not run: the set-wide checks of Task 3 (shape check over all six ADRs, script byte comparison, the other acceptance criteria of Task 3). No Kotlin or Gradle file changed, so Qodana is not required.
- `git status --short` was empty after the commit and after the revert of ADR-0023.

## Decisions Made

None - followed plan as specified. The stop at ADR-0023 is the plan's own cap.

## Deviations from Plan

None - plan executed exactly as written, up to the cap. One execution note, not a deviation of the plan text: the
per-plan commit ledger of protocol 0c could not be written (the shared git directory is outside the worktree for the
file tools), so `commits:` and `plan_head_before` were measured against the known base `6676abb` (the base the
orchestrator asserted) with `git rev-list --count 6676abb..HEAD` (3 before the final SUMMARY commit: the ADR-0020
commit, the first halt record and the orchestrator's merge commit; `plan_head_after` is the continuation base `1dda6b2`).

## Issues Encountered

- ADR-0023 reader test blocked at the three-round cap in the first attempt and again in the second attempt (a fresh
  cap, by the author's decision), as described above. Nothing was weakened: no prompt, point or script was touched.
- The sandbox refuses git commands compounded with `;`, `&&` or loops in a worktree, so git commands ran one per call.

## Known Stubs

None.

## Threat Flags

None.

## Next Phase Readiness

- Plan 03-32 is not finished. Two attempts (six rounds) on ADR-0023 failed, so a further dispatch needs an author
  decision on how to proceed (for example a third attempt with the untried wording above, or a change of the points
  block of ADR-0023, which the executor may not make). Task 3 (ADR-0026 and the set-wide check) has the precondition
  that Task 2 passed, so it stays not started. ADR-0020 does not need to be redone.
- UAT gap G-03-116 stays open for ADR-0023 and ADR-0026; ADR-0020 is ready for the author's re-reading at UAT test 116.

## Self-Check: PASSED

- `docs/adr/0020-decision-records-as-diagnostic-events.md` exists and holds the new subsection.
- Commit `2a53831` is an ancestor of HEAD.
- The six round directories of ADR-0023 (three per attempt) and the four of ADR-0020 are recorded above; the working tree was clean (ADR-0023 reverted with `git checkout -- docs/adr/0023-event-catalogue-and-versioning.md`) before this SUMMARY was rewritten.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-12-01*
