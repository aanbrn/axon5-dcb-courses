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
  - "ADR-0023 Coming from aggregates rewritten as one fact that concerns a course and a student, with the label consequence inside the story, reader-tested"
  - "ADR-0026 Coming from aggregates rewritten as a leave during a rush, reader-tested"
  - "set-wide check of all six ADRs of G-03-116 (shape, one note each, subsections open their Context, scripts unchanged, docs checks)"
affects: [03-command-walking-skeleton, phase-13-documentation]

actuals:
  tokens: 9000
  tasks: 3
  commits: 8

plan_head_before: 6676abb56b841045d6be2ba5814ed3588bda2384
plan_head_after: e1b9c821c8e779a39d36798d019038f04285abd2

tech-stack:
  added: []
  patterns:
    - "Inverted case of the scenario-led Coming from aggregates subsection: what aggregates give for free, what DCB has to add"
    - "Scenario-led Coming from aggregates subsection: one concrete moment, how aggregates model it, what visibly goes wrong, what DCB does"

key-files:
  created: []
  modified:
    - docs/adr/0020-decision-records-as-diagnostic-events.md
    - docs/adr/0023-event-catalogue-and-versioning.md
    - docs/adr/0026-one-narrow-decision-model-per-slice.md

key-decisions:
  - "AD-6 (author decision, plan revision 573b094): the last With DCB point of ADR-0023 shows a visible consequence inside the scenario (a label renamed or reshaped later hides the old events) instead of pointing at the ADR's rules for events; this passed the reader test in the first round of the third attempt"
  - "ADR-0026 text avoids the term decision model: all three readers counted it as unexplained in round 1 although the sentence defined it, so the subsection speaks of a small piece of code per command"

requirements-completed: [DOC-03]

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
    description: "ADR-0023 opens its Context with a scenario-led Coming from aggregates subsection about one fact for a course and a student, showing the label consequence inside the story (AD-6), with the rest of the Context unchanged under In this project and one G-03-116 note"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "scripts/adr/shape-check.sh docs/adr/0023-event-catalogue-and-versioning.md 2fa353d"
        status: pass
      - kind: other
        ref: "mise x -- scripts/adr/reader-test.sh docs/adr/0023-event-catalogue-and-versioning.md .planning/phases/03-command-walking-skeleton/03-32-PLAN.md <dir>"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest --console=plain"
        status: pass
    human_judgment: true
    rationale: "The author re-reads the rewritten subsections at UAT test 116 (AD-5)"
  - id: D3
    description: "ADR-0026 opens its Context with a scenario-led Coming from aggregates subsection about a leave during a rush, with the rest of the Context unchanged under In this project and one G-03-116 note; all six ADRs of the gap pass the set-wide checks"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "scripts/adr/shape-check.sh docs/adr/0026-one-narrow-decision-model-per-slice.md 2fa353d"
        status: pass
      - kind: other
        ref: "mise x -- scripts/adr/reader-test.sh docs/adr/0026-one-narrow-decision-model-per-slice.md .planning/phases/03-command-walking-skeleton/03-32-PLAN.md <dir>"
        status: pass
      - kind: other
        ref: "Task 3 verify command (shape check of all six ADRs, checkAdrs spotlessCheck :tooling:architecture:architectureTest, editorconfig-checker, Vale and typos over docs/adr/ and docs/templates/adr.md)"
        status: pass
    human_judgment: true
    rationale: "The author re-reads all six rewritten subsections at UAT test 116, together with the terms that one reader only reported (AD-5)"

duration: 90min
completed: 2026-12-01
status: complete
---

# Phase 03 Plan 32: Remaining Coming-from-aggregates rewrites (ADR-0020, 0023, 0026) Summary

**ADR-0020, ADR-0023 and ADR-0026 now open their Context with a scenario-led Coming from aggregates subsection that passed the reader test by the author's majority rule, and the set of six ADRs of G-03-116 passes every set-wide check.**

## Status

`status: complete`. All three tasks are done and committed. Task 1 (ADR-0020, tracer) passed in the first dispatch. Task 2
(ADR-0023) was halted at the three-round cap in two earlier dispatches (six failed rounds against the earlier last With
DCB point) and passed in round 1 of this dispatch, after the author's decision AD-6 (plan revision 573b094) replaced
that point. Task 3 (ADR-0026, then the set-wide check) passed with one failed round and one passing round. No prompt,
point or script was touched by the executor; both scripts under `scripts/adr/` still equal the blocks of plan 03-30.

## Performance

- **Duration:** about 90 min over three dispatches (not measured to the second)
- **Completed:** 2026-12-01
- **Tasks:** 3 of 3 complete
- **Files modified:** 3 (plus this SUMMARY)

## Accomplishments

- ADR-0020 `### Coming from aggregates` rewritten as the inverted case: a course with thirty seats turns the
  thirty-first student away, and someone later asks why; an aggregate stream up to one version answers that for free;
  here no single stream describes what the decision read, and a rejection or lost race stores no business event, so a
  small diagnostic event per attempt pays the cost; no business decision reads it, so it never disturbs one.
- ADR-0023 rewritten as one fact for two entities: Alice subscribes to Event Modeling; with aggregates the event lives
  in one stream, so a saga or a stale copy bridges the two sides; here one event carries two labels, found by checks
  about the course and about the student; the labels are stored and never rewritten, so a label renamed or reshaped
  later would hide Alice's earlier subscriptions from her limit of three courses, and a label needs the same care as the
  fields of an event. The consequence sits in the paragraph that explains how the labels let checks find the event, as
  AD-6 asked.
- ADR-0026 rewritten as a leave during a rush: with one course aggregate Bob's leave collides with the subscriptions of
  the rush and the per-student limit needs a saga; here every command has its own small piece of code that reads only
  what its rule needs, so Bob's leave is never blocked and a subscription checks the seat limit and the per-student limit
  in one step; a piece of code shared between commands would collide as often as the aggregate.
- Each subsection opens the Context, the original Context is unchanged under `### In this project`, and each ADR holds
  one dated More Information note (plan 03-32, G-03-116) that says no decision changed.
- The set of six ADRs (0020, 0021, 0022, 0023, 0024, 0026) passes the shape check against 2fa353d, holds one G-03-116
  note each, and every `### Coming from aggregates` subsection opens its Context.

## Task Commits

1. **Task 1: ADR-0020 as the cost DCB adds** - `2a53831` (docs)
2. **Task 2: ADR-0023, one fact for two entities** - `8b8b711` (docs); earlier dispatches left only halt records
   (`f5468b2`, `832d25c`)
3. **Task 3: ADR-0026, then the set** - `e1b9c82` (docs)

**Plan metadata:** the commit of this SUMMARY. `commits: 8` is `git rev-list --count 6676abb..e1b9c82`; it includes the
two halt-record commits, the two orchestrator merge commits and the plan revision `573b094`, and is measured before the
SUMMARY commit itself.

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

### ADR-0023 (passed in round 1 of the third attempt, after six failed rounds in two attempts against the earlier point)

#### Third attempt (this dispatch, after author decision AD-6, fresh three-round cap)

The text tells the label consequence inside Alice's story, in the paragraph that explains how the labels let checks find
the event, and never points at the ADR's rules, catalogue or way of naming, shaping and versioning events. The shape
check passed. The words "decision" and "decisions" were avoided for the checks that look events up, and "label" is
defined in the sentence where it first appears.

| Round | Text | Directory | Result |
|-------|------|-----------|--------|
| 1 | first text of the attempt (committed in `8b8b711`) | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.Q16dlK4w5a` | PASS: 3 of 3 clear, every heading conveyed by 3 of 3 judges |
| 2 | the same text, full verify command before the commit | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.G9XIy0WFn8` | PASS: the same counts |

Compact verdicts:

- Round 1: `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`
- Round 2 (the passing round of record, from the full verify command; the committed text): `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`

Reported by one reader only (for the author's re-reading at UAT test 116), passing round of record (round 2): none.
Round 1 also reported none.

First reader's retelling in round 1:

- scenario: Alice subscribes to the course Event Modeling. This single fact affects two things at once: the course gains
  a student and Alice gains a course. Rules on both sides (course capacity, Alice's limit of three courses) must be
  checked.
- with_aggregates: An event can live in only one aggregate's stream, so it is stored either with the course or with
  Alice. The other side learns about it only through a second event (usually raised by a saga) or by keeping its own
  copy of the other side's data to check rules. Between the two events, or if one fails, the course and the student
  disagree about whether Alice is subscribed. Copies also go stale as soon as the original data changes.
- with_dcb: The system stores one event for the subscription and attaches two labels to it, one naming the course and
  one naming the student. A label is a short name with a value, stored on the event and used to find events later. The
  course-capacity check looks up events labelled with the course. Alice's limit check looks up events labelled with
  Alice. Both checks find the same event, so no second event, saga or copy is needed and the two sides can't disagree.
  The outcome differs because one event is reachable from both sides. Labels are never rewritten. If the student label
  were renamed or reshaped later, checks would look for the new label and miss old events, so Alice's earlier
  subscriptions wouldn't count and she could take a fourth course. Labels need the same care as event fields.

Judges' missed points in the passing round: none (`[[],[],[]]`), in both rounds.

DCB terms that remain in the subsection, with the words that explain them where they appear:

- "label": "a short name with a value, stored on the event, and it is how the system finds events later", defined in
  the sentence where it first appears; the two labels are named as "one naming the course and one naming the student".
- "event" and "stream": background words of the reader definition. No tag, criteria, sourcing, consistency marker,
  decision identifier or the word "DCB" appears, and the subsection does not refer to the ADR's rules for events.

#### First attempt (earlier dispatch, against the earlier point)

| Round | Directory | Result |
|-------|-----------|--------|
| 1 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.WlUq3MFtAM` | FAIL: outside reference "the rules for naming, shaping and versioning events" (counted); 3 of 3 clear; all headings conveyed |
| 2 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.0cVeUTVaeI` | FAIL: no counted term or reference, 3 of 3 clear, but only 1 of 3 judges found the With DCB points conveyed (the labels and the rules for naming, shaping and versioning were missed) |
| 3 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.cQVfDL5CVl` | FAIL: outside reference "This project therefore sets its own rules for how events are named, shaped and versioned" (counted); 3 of 3 clear; all headings conveyed |

Compact verdicts:

- Round 1: `{"pass":false,"unexplained_terms":[],"outside_references":["the rules for naming, shaping and versioning events"],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`
- Round 2: `{"pass":false,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":["decisions","labels","migration"],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":1}`
- Round 3 (last): `{"pass":false,"unexplained_terms":[],"outside_references":["this project therefore sets its own rules for how events are named, shaped and versioned"],"reported_by_one_reader_only":["a decision about the course","decisions"],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`

What the three rounds showed: the scenario, with-aggregates and with-DCB halves were conveyed and clear in every round.
The only recurring failure was the last sentence, which carried the point "the labels are part of what an event promises,
which is why the rules for naming, shaping and versioning events must cover them". Worded as a reference to rules, two
or more readers reported it as an outside reference. Worded with no mention of rules (round 2), no reader objected but
two judges missed the point.

Last text of the first attempt (round 3, reverted, not committed):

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

#### Second attempt (earlier continuation dispatch, fresh three-round cap, against the earlier point)

The closing point no longer referred to "rules"; it said in plain words what the care requires. No prompt, point or
script was touched.

| Round | Directory | Result |
|-------|-----------|--------|
| 1 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.qFrmLkRhf7` | FAIL: outside reference "This ADR therefore asks the same care of all three" (counted, the writer's own wording); "decision", "decisions" and "labels" counted as unexplained terms; 2 of 3 clear; 0 of 3 judges found the With DCB points conveyed (the last paragraph was left out of every retelling) |
| 2 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.Y3QuFhMSro` | FAIL: no counted term or reference, 3 of 3 clear, but only 1 of 3 judges found the With DCB points conveyed (two retellings stopped after the lookup mechanism and dropped the closing paragraph about labels being stored once) |
| 3 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.sHM0co8yiZ` | FAIL: outside reference "the way events are named, shaped and versioned" (counted by two readers); no counted term; 2 of 3 clear; 3 of 3 judges found every heading conveyed |

Compact verdicts:

- Round 1: `{"pass":false,"unexplained_terms":["decision","decisions","labels"],"outside_references":["this adr therefore asks","this adr therefore asks the same care of all three"],"reported_by_one_reader_only":["adr"],"clear_runs":2,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":0}`
- Round 2: `{"pass":false,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":1}`
- Round 3 (last): `{"pass":false,"unexplained_terms":[],"outside_references":["the way events are named, shaped and versioned","the way events are named, shaped and versioned has to cover the labels too"],"reported_by_one_reader_only":[],"clear_runs":2,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`

What the six rounds of both attempts showed, which led to the author's decision AD-6: the With DCB half was conveyed by
the judges only when the closing point sat inside the paragraph that tells the mechanism and the readers kept it in
their retelling; and every phrasing that named naming, shaping and versioning as something done elsewhere was counted by
two of three readers as an outside reference. The third attempt applied exactly that: a visible consequence inside
Alice's story, in the mechanism paragraph, with no mention of the ADR's rules.

Last text of the second attempt (round 3, reverted, not committed):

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

### ADR-0026 (passed in round 2)

| Round | Text | Directory | Result |
|-------|------|-----------|--------|
| 1 | first text (used the words "decision model", defined in the sentence where they first appear) | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.yMD4vwgf11` | FAIL: "decision model" counted as an unexplained term by all three readers; 3 of 3 clear; every heading conveyed by 3 of 3 judges; no missed points |
| 2 | second text, "decision model" replaced by "a small piece of code" (committed in `e1b9c82`), run by the full verify command | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.26Dgy7OKwN` | PASS |

Compact verdicts:

- Round 1: `{"pass":false,"unexplained_terms":["decision model"],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`
- Round 2 (the passing round of record, the committed text): `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`

Reported by one reader only (for the author's re-reading at UAT test 116), passing round of record (round 2): none.
Round 1 also reported none.

First reader's retelling in round 2:

- scenario: A popular course opens for subscriptions and many students subscribe at the same moment. During this rush,
  Bob, who was already in the course, unsubscribes. The course also has a seat limit, and each student may be in at most
  three courses.
- with_aggregates: Creating the course, subscribing and unsubscribing all go to the single course aggregate. Each command
  loads the whole course history and writes against the version it loaded, so any two concurrent commands on the course
  collide. Bob's leave collides with the rush subscriptions and is retried or ends in a "too busy" answer, even though
  those subscriptions don't affect whether Bob can leave. The three-courses-per-student limit lives in the student
  aggregate, so a subscription can't check it in the same step. It needs a saga, which only settles the matter
  eventually.
- with_dcb: Each command has its own small piece of code. It reads only the past events its own rule needs, decides, and
  writes its new event only if none of the events it read has been added to since. Bob's leave reads only the
  subscription events for that one course and that one student, so the rush doesn't block it. A subscription reads that
  course and that student, a combination no single aggregate covers. The seat limit and the three-course limit are
  therefore both checked in one step. The code isn't shared between commands, because a shared piece would have to read
  everything all its commands need and would collide as often as the aggregate did. The outcome differs because each
  command conflicts only with changes to the events it actually read.

Judges' missed points in the passing round: none (`[[],[],[]]`).

DCB terms that remain in the subsection, with the words that explain them where they appear:

- None as terms. The decision model is told as "a small piece of code" that "reads the past events its own rule needs,
  decides, and writes its new event only if none of the events it read has been added to since" (the append condition in
  plain words); the criteria of the two models are told as "the subscription events of that one course and that one
  student" and "that course and that student and nothing else". No tag, criteria, sourcing, consistency marker, class
  name, decision identifier or the word "DCB" appears. "Aggregate" and "saga" are background words of the reader
  definition.
- Wording note for the author: the subsection says "a piece of code" for the project's decision model on purpose,
  because all three readers counted the defined term "decision model" as unexplained in round 1. The Decision Outcome
  keeps the term.

## Verification

- `scripts/adr/shape-check.sh <ADR> 2fa353d` - `shape: PASS` for ADR-0020, 0021, 0022, 0023, 0024 and 0026 on `e1b9c82`.
- `mise x -- scripts/adr/reader-test.sh <ADR> .planning/phases/03-command-walking-skeleton/03-32-PLAN.md <dir>` -
  `reader test: PASS (majority of 3 runs)` for ADR-0020 (`2a53831`), ADR-0023 (`8b8b711`) and ADR-0026 (`e1b9c82`).
- `mise x -- ./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest --console=plain` -
  `BUILD SUCCESSFUL in 906ms` on the final text of ADR-0026 (Gradle output in `gradle.txt` of
  `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.26Dgy7OKwN`), and `BUILD SUCCESSFUL in 1s` on the ADR-0023 text.
- `mise x -- editorconfig-checker` - exit 0 on both commits.
- `mise x -- vale --no-global --config .vale.ini docs/adr/ docs/templates/adr.md` - 0 errors, 0 warnings, 0 suggestions
  in 27 files on `e1b9c82`; the lefthook pre-commit Vale and typos steps passed on both commits.
- `mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/ docs/templates/adr.md` - exit 0 on `e1b9c82`.
- Set-wide acceptance criteria of Task 3 on `e1b9c82`: `scripts/adr/reader-test.sh` and `scripts/adr/shape-check.sh`
  equal the blocks of plan 03-30 byte for byte (`1` and `1`); the subsections that do not open their Context: `0`;
  ADRs holding `### In this project`: `6`; ADRs holding exactly one `G-03-116` note: `6`; shape check `1` for each of the
  six ADRs.
- `git diff --stat 2fa353d -- docs/ scripts/` lists exactly the six ADRs of the gap, `docs/templates/adr.md` and the
  four script files of plan 03-30.
- No Kotlin or Gradle file changed, so Qodana is not required for this plan (`.claude/skills/verify-touched-modules/SKILL.md`
  section 3); the execute-phase post-merge gate runs the full build and Qodana on the merged phase.
- The sandbox refused compound git commands, so the set-wide criteria ran from a temporary script outside the
  repository (`/tmp/t3-accept-a216.sh`); its awk, cmp and grep checks are those of the plan.

## Decisions Made

- AD-6 of the author (plan revision 573b094) was applied exactly: the label consequence is told inside Alice's story and
  does not point at the ADR's rules for events.
- ADR-0026 says "a small piece of code" for the decision model, after all three readers counted the defined term as
  unexplained (a writing choice within the plan, not a decision of the ADR).

## Deviations from Plan

None - plan executed exactly as written. One execution note, not a deviation of the plan text: the per-plan commit ledger
of protocol 0c could not be written by the file tools in earlier dispatches, so `commits:` and `plan_head_before` are
measured against the known base `6676abb` with `git rev-list --count 6676abb..e1b9c82` (8, measured before the SUMMARY
commit); that count includes the plan revision commit and the orchestrator merge commits.

## Issues Encountered

- ADR-0023 hit the three-round cap twice against the earlier last With DCB point and was unblocked by the author's
  decision AD-6; it then passed in the first round. Nothing was weakened: no prompt, point or script was touched.
- ADR-0026 failed round 1 on a term that the text defined in the sentence where it appeared; replacing the term with
  plain words fixed it in round 2.
- The sandbox refuses git commands compounded with `;`, `&&` or loops in a worktree, so git commands ran one per call.

## Known Stubs

None.

## Threat Flags

None.

## Next Phase Readiness

- Plan 03-32 is finished. UAT gap G-03-116 has its subsections delivered for all six ADRs across plans 03-30, 03-31 and
  03-32; the author can re-run UAT test 116, reading all six subsections and the one-reader reports listed per ADR in the
  SUMMARYs of the three plans (none are listed for ADR-0020, 0023 and 0026 in this plan; the remaining text that is
  still worth reading in ADR-0020 is "which events the decision asked for", reported by one reader in a failed round).
- Diagrams, code and the comparison across scenarios follow with DOC-07 and DOC-08 in Phase 13.

## Self-Check: PASSED

- `docs/adr/0020-decision-records-as-diagnostic-events.md`, `docs/adr/0023-event-catalogue-and-versioning.md` and
  `docs/adr/0026-one-narrow-decision-model-per-slice.md` exist and hold the new subsections.
- Commits `2a53831`, `8b8b711` and `e1b9c82` are ancestors of HEAD.
- The round directories of all three ADRs are recorded above; the working tree held no uncommitted change besides this
  SUMMARY.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-12-01*
