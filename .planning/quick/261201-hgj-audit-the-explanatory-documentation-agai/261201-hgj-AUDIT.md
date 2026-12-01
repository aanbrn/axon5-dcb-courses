# Reader-first audit of the explanatory documentation

## Method

- Date: 2026-12-01.
- Audited HEAD: `b1c33df`. The audited pages (`docs/event-model/` and `README.md`) last changed in `d1cfa67` (Phase 03
  merge), which is the HEAD the plan was written on, so the text read is the text of `d1cfa67`.
- Tool: `claude --version` printed `2.1.333 (Claude Code)`. Every agent ran with the model alias `sonnet`; the answer
  JSON names the model id `claude-sonnet-5-5` under `modelUsage`.
- Test: the reader test of `scripts/adr/reader-test.sh` (DOC-03), run over each explanatory section instead of over the
  `### Coming from aggregates` subsection of an ADR. Three fresh print-mode agents (`claude -p --safe-mode --tools ""
  --no-session-persistence --model sonnet`) read the section as the reader below, each retold it, and a fresh judge for
  each retelling compared the retelling with the points of the section. The judge never sees the section.
- Rule (AD-5, author decision of 2026-12-01, plan 03-30): a term or outside reference counts only when the section
  contains it and at least two of the three readers report it, in the same words or one inside the other. A report of
  one reader only is listed and fails nothing. A section passes the script's own test when no term and no outside
  reference counts, at least two readers call it clear after one reading, and at least two judges find every point of
  each of the three headings conveyed.
- Rounds: each section got exactly one round of three reader runs and three judge runs, with three sections running in
  parallel (the overview lead alone first, as the tracer).

Reader definition, a fenced copy of `reader-system.txt` of section 9011 (the same file in every section):

```text
You are a backend developer who has built event-sourced systems with Axon Framework 4. You know aggregates well: one
aggregate per entity, each with its own stream of events; a command loads one aggregate, changes it and appends new
events; two commands that change the same aggregate at the same time collide on its version number, so one of them
fails or is retried; a rule that spans several aggregates needs extra machinery such as a saga or a lookup table.

You have never read about Dynamic Consistency Boundaries (DCB) and you do not know its vocabulary, for example: tag,
criteria or criterion, consistency marker, knowledge marker, append condition, conditional append, sourcing or to
source events, consistency boundary, decision model. You know nothing about the project the text comes from beyond
what the text itself says.

Answer from the text only. Do not fill a gap with what you might know about DCB or guess about the project. When the
text does not explain something you need, report it.
```

Harness: a temporary copy of the script differs from `scripts/adr/reader-test.sh` in exactly one line, the text
extraction. The prompts, schemas, agent flags, retry, majority rule and `verdict.jq` are byte-identical. The output of
`diff scripts/adr/reader-test.sh "$H/reader-test-section.sh"`:

```diff
152c152
< awk '/^### Coming from aggregates$/ { s = 1; next } s && /^#/ { exit } s' "$adr" >"$out/text-$n.md"
---
> cp "$adr" "$out/text-$n.md"
```

Extraction rule, implemented by `extract.sh <page> <section>`, where `<section>` is an exact heading line or `lead`:

- Skip the YAML front matter: a first line `---` and everything up to and including the next `---` line.
- A named section runs from its exact heading line, included, up to the line before the next line that starts with
  `## `, or to the end of the file. Its `###` subsections are included.
- `lead` runs from the first line that starts with `# `, included, up to the line before the first line that starts
  with `## `.
- The Markdown stays raw and unchanged, including HTML `<picture>` elements, link targets and the trailing blank line.

Section numbering: `90PS`, where `P` is the page (1 overview, 2 create-course, 3 register-student, 4 subscribe-student,
5 unsubscribe-student, 6 README) and `S` the section on the page in reading order (1 to 3). For example 9042 is the
`## Examples` section of `subscribe-student.md`.

Points convention: the planner wrote one block of points per tested section from the section's own content, before any
run, and committed it in `261201-hgj-PLAN.md`. Each block has the three headings Scenario, With aggregates and With DCB.
No audited section says anything about an aggregate design (the README lead names aggregates only as what the project
replaces), so under With aggregates every block holds the single point `Nothing to convey: ...`. This is the
nothing-to-convey marker. The report writes "n/a: nothing to convey" next to the With aggregates judge count, and its
second verdict, "on the headings with page content", leaves that heading out.

## Limitations

- The reader task is byte-identical to the ADR one. It calls every section "one subsection of an architecture decision
  record" and asks for `scenario`, `with_aggregates` and `with_dcb`. The audit therefore measures the shape of the
  reader-first rule, not a genre-neutral reading. The genre line is a known distortion of the test.
- `clear_after_one_reading` asks whether the reader could also explain what happens with aggregates to a colleague.
  Where a section says nothing about aggregates, a reader can answer false for that reason alone. The report separates
  that cause from content gaps for every section that is not clear (the "Why readers were not clear" bullet).
- Readers see raw Markdown, including the `<picture>` HTML and the alt text of a diagram, not the rendered diagram.
- Each section is read without the rest of its page and without the other pages, so a term that another section of the
  page explains still counts as unexplained here.
- The points were written by the planner from the page content, not by the page author. A point can be stricter or
  looser than what the page means to convey.
- One round of three runs per section carries run-to-run variance. A section near a threshold could land on the other
  side in a second round. The plan fixes one round to keep the evidence uniform.
- The front matter descriptions were not tested, and neither was any exempt reference material (see the exempt table).

## Page: docs/event-model/overview.md

### Sections

| Section                | Status                                                              |
| ---------------------- | ------------------------------------------------------------------- |
| lead (title paragraph) | tested as 9011                                                      |
| `## Board`             | tested as 9012                                                      |
| `## Slices`            | tested as 9013                                                      |
| `## Checks`            | exempt: maintainer reference, the build checks that guard the pages |

### Points checklist

**9011 lead**

```text
Scenario
- In the order a user meets them: a student is registered, a course is created, the student subscribes to the course,
  and the student gives the seat up again.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- Each of the four commands is a separate slice with its own decision model and its own consistency boundary, and the
  page lays them out on one timeline.
```

**9012 `## Board`**

```text
Scenario
- One timeline shows each of the four commands followed by the event it records: RegisterStudent then
  StudentRegistered, CreateCourse then CourseCreated, SubscribeStudent then StudentSubscribed, UnsubscribeStudent then
  StudentUnsubscribed.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- A command decides from events that other commands appended: SubscribeStudent reads the earlier StudentRegistered and
  CourseCreated, and UnsubscribeStudent reads the subscription of the student to the course.
- An event that other slices read appears once on the board, where it is first appended, and keeps one type name on
  every page.
```

**9013 `## Slices`**

```text
Scenario
- Four commands, each with its own page: register a student, create a course, subscribe a student to a course and
  unsubscribe a student from a course.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- Each command's decision covers only a narrow part of the history: the registrations of one student; the creations of
  one course ID and of one normalised name; the seats of one course and the courses of one student; the subscriptions
  of one pair of course and student.
- So only commands on the same student, course ID, name, course or pair conflict, and commands on different ones never
  do.
```

### Results

#### 9011 Event model overview, lead

- Counted unexplained terms (AD-5): "command service", "consistency boundary", "decision model", "phase 3", "slice"
- Counted outside references (AD-5): "each one is a slice with its own page", "the command service of phase 3"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 3 of 3
- Missed points: none
- Reported by one reader only: "this page puts them on one timeline"
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, for both reasons. Each reader says the text gives no
  aggregate version and names no consequence (missing aggregate contrast), and each asks what a slice, a decision model
  and a consistency boundary are (section content). One open question, from reader 1: "What is a slice, and why does
  each command get one?".
- Outcome: local gaps

#### 9012 Event model overview, Board

- Counted unexplained terms (AD-5): "board", "frames", "position", "slice"
- Counted outside references (AD-5): "on every page that names it", "overview.mmd", "source:
  [overview.mmd](overview.mmd)"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 0 of 3
- Missed points: 3 of 3 judges: an event that other slices read appears once on the board, where it is first appended,
  and keeps one type name on every page; 1 of 3 judges: a command decides from events that other commands appended
- Reported by one reader only: "overview-dark.svg", "overview-light.svg", "overview.mmd", "timeline"
- Reported but not in the text (not counted): "reads (as in 'subscribestudent reads studentregistered')", "source:
  overview.mmd"
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "What does it mean for a
  command to 'read' events, and how does it read them?"
- Outcome: content does not get across

#### 9013 Event model overview, Slices

- Counted unexplained terms (AD-5): "axis", "boundary of the decision", "normalised name", "slice", "slices"
- Counted outside references (AD-5): "[create course](create-course.md)", "[register student](register-student.md)",
  "[subscribe student](subscribe-student.md)", "[unsubscribe student](unsubscribe-student.md)"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 1 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 2 of 3
- Missed points: 2 of 3 judges: four commands, each with its own page; 1 of 3 judges: each command's decision covers
  only a narrow part of the history
- Reported by one reader only: "seats"
- Reported but not in the text (not counted): "create course (create-course.md)", "register student
  (register-student.md)", "subscribe student (subscribe-student.md)", "unsubscribe student (unsubscribe-student.md)"
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "How is the boundary of a
  decision defined and enforced technically?"
- Outcome: content does not get across

## Page: docs/event-model/create-course.md

### Sections

| Section                          | Status                                                                                    |
| -------------------------------- | ----------------------------------------------------------------------------------------- |
| `## Command`                     | tested as 9021                                                                            |
| `## Diagram`                     | exempt: an image with its alt text and a source link, which a text-only reader cannot see |
| `## Examples`                    | tested as 9022                                                                            |
| `## Consistency boundary`        | tested as 9023                                                                            |
| `## Rejection codes`             | exempt: a lookup table                                                                    |
| `## Related tests and decisions` | exempt: links to tests and ADRs                                                           |

### Points checklist

**9021 `## Command`**

```text
Scenario
- An admin creates a course with a client-generated ID, a name and a capacity between 1 and 1000, and gets Created or a
  rejection with a stable code.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- Two rules guard the creation, checked in a fixed order: an existing course ID is reported before a taken name, so a
  repeated command always gets the same code.
- Names are compared in one normalised form (NFKC, white space collapsed, trimmed, lower case), so "Event Modeling",
  "event MODELING" and the same words in full-width letters are one name.
```

**9022 `## Examples`**

```text
Scenario
- Admins create courses: with a new name, with a name another course holds in another spelling, with an ID that
  exists, by repeating the same command, and twelve admins creating one name at the same time.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- A creation with an existing ID is rejected with course-already-exists and one with a taken normalised name with
  course-name-taken; the ID rule is reported first, and a rejection appends no event.
- A course of another name does not affect the decision, because the decision reads only the creations of its own ID
  and its own normalised name.
- When twelve admins create one name at once, exactly one course is created: the other attempts conflict, are retried
  transparently, see the winner and are rejected with course-name-taken.
```

**9023 `## Consistency boundary`**

```text
Scenario
- Two creations at the same time, with the same course ID or with names that normalise to the same name, or with a
  different ID and a different name.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The decision reads only the course creations that carry this ID or this normalised name, so two creations with
  different IDs and different names never conflict, while a concurrent creation of the same ID or name does.
- Even the very first creation of an ID or a name is written on a condition that rejects a concurrent creation of the
  same ID or name.
```

### Results

#### 9021 Create course, Command

- Counted unexplained terms (AD-5): "bff", "decision", "phase 5", "stable code", "the bff from phase 5", "the decision"
- Counted outside references (AD-5): "the bff from phase 5"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 2 of 3
- Missed points: 1 of 3 judges: two rules guard the creation, checked in a fixed order
- Reported by one reader only: "created", "nfkc", "until then the command is sent directly"
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "What is Phase 5 and what does
  the BFF do?"
- Outcome: local gaps

#### 9022 Create course, Examples

- Counted unexplained terms (AD-5): "appends conflict", "axon server", "boundary", "conflict", "course-name=event
  modeling", "course=<id>", "created", "nfkc", "real axon server", "sources", "tags", "the decision", "the decision
  sources no event at all"
- Counted outside references (AD-5): none
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 0 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 0 of 3
- Missed points: 3 of 3 judges: admins create courses in several cases (a new name, another spelling, an existing ID, a
  repeated command, twelve admins at once); 3 of 3 judges: a creation with an existing ID is rejected with
  course-already-exists and one with a taken normalised name with course-name-taken, and a rejection appends no event
- Reported by one reader only: "normalised", "tagged"
- Reported but not in the text (not counted): "normalises", "sourcing"
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "What exactly is the boundary
  and how is it defined from the tags?"
- Outcome: content does not get across

#### 9023 Create course, Consistency boundary

- Counted unexplained terms (AD-5): "boundary", "carries a condition", "command service", "consistency boundary",
  "course-name=<normalised name>", "course=<id>", "criterion (tag or event type)", "decision", "idempotency key",
  "normalised name", "source events", "tag", "the append of a first creation still carries a condition", "the decision
  is created"
- Counted outside references (AD-5): "(adr-0021)", "adr-0021"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 2 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 3 of 3
- Missed points: 1 of 3 judges: two creations at the same time, with the same course ID, the same normalised name or
  neither
- Reported by one reader only: none
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 3: "What is a tag and how do tags
  get attached to events?"
- Outcome: local gaps

## Page: docs/event-model/register-student.md

### Sections

| Section                          | Status                                                                                    |
| -------------------------------- | ----------------------------------------------------------------------------------------- |
| `## Command`                     | tested as 9031                                                                            |
| `## Diagram`                     | exempt: an image with its alt text and a source link, which a text-only reader cannot see |
| `## Examples`                    | tested as 9032                                                                            |
| `## Consistency boundary`        | tested as 9033                                                                            |
| `## Rejection codes`             | exempt: a lookup table                                                                    |
| `## Related tests and decisions` | exempt: links to tests and ADRs                                                           |

### Points checklist

**9031 `## Command`**

```text
Scenario
- An admin registers a student with an ID and a name, and gets Registered or a rejection with a stable code.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The name is trimmed and limited to 100 characters before the command exists, so the decision never sees a blank
  name.
```

**9032 `## Examples`**

```text
Scenario
- An admin registers a new student, a student whose ID is already registered, and a student while another student is
  registered.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- A second registration of the same ID is rejected with student-already-registered and appends no event.
- Another student's registration does not affect the decision, because the decision reads only the registrations of
  this one student ID.
```

**9033 `## Consistency boundary`**

```text
Scenario
- Two registrations at the same time, of the same student ID or of different students.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The decision reads only the registrations of this one student, so registrations of different students never
  conflict, while a concurrent registration of the same ID does.
- Even the very first registration is written on a condition that rejects a concurrent registration of the same ID.
```

### Results

#### 9031 Register student, Command

- Counted unexplained terms (AD-5): "bff", "phase 5", "stable code", "the decision"
- Counted outside references (AD-5): "the bff from phase 5"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 1 of 3
- Missed points: 2 of 3 judges: the name is trimmed and limited to 100 characters before the command exists
- Reported by one reader only: none
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "What is the BFF and what does
  it do between the admin and the command service?"
- Outcome: content does not get across

#### 9032 Register student, Examples

- Counted unexplained terms (AD-5): "boundary", "command service", "decision model", "idempotency criterion", "outside
  the boundary", "registered", "sources", "sources no event at all", "sources the events of type",
  "student-already-registered", "student=<id>", "tag", "tagged", "the boundary", "the decision sources", "the decision
  sources no event at all"
- Counted outside references (AD-5): "adr-0021"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 3 of 3
- Missed points: none
- Reported by one reader only: "dispatches a command"
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 2: "How is the boundary defined
  and who defines it?"
- Outcome: local gaps

#### 9033 Register student, Consistency boundary

- Counted unexplained terms (AD-5): "boundary", "command service", "condition", "consistency boundary", "criterion",
  "criterion (tag or event type)", "decision", "idempotency key", "source events", "student=<id>", "tag", "the append of
  a first registration still carries a condition", "the decision is created"
- Counted outside references (AD-5): "(adr-0021)", "adr-0021"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 3 of 3
- Missed points: none
- Reported by one reader only: "consistency boundary", "studentregistered"
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "What is the condition on the
  append and how is it checked against concurrent writes?"
- Outcome: local gaps

## Page: docs/event-model/subscribe-student.md

### Sections

| Section                          | Status                                                                                    |
| -------------------------------- | ----------------------------------------------------------------------------------------- |
| `## Command`                     | tested as 9041                                                                            |
| `## Diagram`                     | exempt: an image with its alt text and a source link, which a text-only reader cannot see |
| `## Examples`                    | tested as 9042                                                                            |
| `## Consistency boundary`        | tested as 9043                                                                            |
| `## Rejection codes`             | exempt: a lookup table                                                                    |
| `## Related tests and decisions` | exempt: links to tests and ADRs                                                           |

### Points checklist

**9041 `## Command`**

```text
Scenario
- A student subscribes to a course, and gets Subscribed or a rejection with a stable code.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- One decision spans one course and one student, because it protects two rules at once: a course never holds more
  students than its capacity, and a student never holds more than three courses at the same time.
- The rules are checked in a fixed order (unknown student, unknown course, already subscribed, three-course limit,
  full course), and a command that breaks several gets the first.
- A command that runs out of conflict retries gets a typed overload, a failure of the infrastructure and not a
  business rejection.
```

**9042 `## Examples`**

```text
Scenario
- Students subscribe to courses: with a free seat, for the last seat, to a full course, to a fourth course, as unknown
  students or to unknown courses, and in races such as forty students for ten seats and one student for four courses
  at the same time.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- A rejection appends nothing, and when several rules are broken the first in a fixed order is reported.
- Subscriptions of other students to other courses do not affect the decision and never conflict with it.
- In a race, conflicting attempts are retried without the caller noticing: forty students for ten seats end with
  exactly ten subscribed and thirty rejected as course-full, and one student racing for four courses ends with exactly
  three, with no technical error for any caller.
```

**9043 `## Consistency boundary`**

```text
Scenario
- Two subscriptions at the same time compete for the last seat of a course, or for the third course of one student,
  while other students subscribe to other courses.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The decision reads the events of one course (its creation, the subscriptions to it and the seats given up) and of
  one student (the registration, the student's subscriptions and the seats given up).
- A subscription conflicts only with a concurrent change of the seats taken in this course or of the courses held by
  this student; subscriptions of other students to other courses never cause a retry.
- A course rename that a coming phase adds is not among the event types the decision reads, so it never conflicts with
  a subscription.
```

### Results

#### 9041 Subscribe student, Command

- Counted unexplained terms (AD-5): "adr-0024", "axes", "axis", "bff", "conflict retries", "phase 5", "stable code",
  "subs-07", "typed overload"
- Counted outside references (AD-5): "(subs-07, adr-0024)", "adr-0024", "subs-07", "the bff from phase 5"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 2 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 0 of 3
- Missed points: 3 of 3 judges: a command that runs out of conflict retries gets a typed overload; 2 of 3 judges: one
  decision spans one course and one student, because it protects two rules at once; 2 of 3 judges: the rules are checked
  in a fixed order; 1 of 3 judges: a student subscribes to a course, and gets Subscribed or a rejection with a stable
  code
- Reported by one reader only: "command service"
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "How are conflicts detected
  between two concurrent commands touching the same course or the same student?"
- Outcome: content does not get across

#### 9042 Subscribe student, Examples

- Counted unexplained terms (AD-5): "axis", "axon server", "boundary", "commandoverloaded", "conflict retry",
  "course=<id>", "decision record", "every command held back until all ten have decided", "first round conflicts",
  "fold", "folds", "held back until all ten have decided", "real axon server", "share no tag", "sources", "student
  axis", "student=<id>", "tag", "tagged", "tags", "the boundary", "the decision", "the decision record", "the facts it
  folds", "the first round", "the first round conflicts", "the student axis", "typed overload"
- Counted outside references (AD-5): none
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 0 of 3
- Missed points: 3 of 3 judges: a rejection appends nothing, and when several rules are broken the first in a fixed
  order is reported
- Reported by one reader only: "axes", "decided that a seat is free", "subscribed"
- Reported but not in the text (not counted): "sourcing"
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "What does 'folds' mean for
  the events read, and how is the state computed?"
- Outcome: content does not get across

#### 9043 Subscribe student, Consistency boundary

- Counted unexplained terms (AD-5): "axis", "command service", "consistency boundary", "course=<id>", "criterion (tag or
  event type)", "folds", "idempotency key", "phase 8", "source events", "student=<id>", "tag", "the condition", "the
  condition that rejects", "the condition that rejects a concurrent subscription", "the decision is created", "the
  decision is created even when no event exists yet"
- Counted outside references (AD-5): "(adr-0021)", "adr-0021", "phase 8"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 3 of 3
- Missed points: none
- Reported by one reader only: none
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "What is a 'decision' and how
  is it created when no events exist?"
- Outcome: local gaps

## Page: docs/event-model/unsubscribe-student.md

### Sections

| Section                          | Status                                                                                    |
| -------------------------------- | ----------------------------------------------------------------------------------------- |
| `## Command`                     | tested as 9051                                                                            |
| `## Diagram`                     | exempt: an image with its alt text and a source link, which a text-only reader cannot see |
| `## Examples`                    | tested as 9052                                                                            |
| `## Consistency boundary`        | tested as 9053                                                                            |
| `## Rejection codes`             | exempt: a lookup table                                                                    |
| `## Related tests and decisions` | exempt: links to tests and ADRs                                                           |

### Points checklist

**9051 `## Command`**

```text
Scenario
- A student gives up a seat in a course, and gets Unsubscribed or the rejection not-subscribed.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The only rule is that this pair of course and student holds a seat now, which means its last subscription event is a
  subscription.
- An unknown student or an unknown course gets the same answer, not-subscribed, on purpose, because the decision
  checks no existence; the existence rules belong to subscribing.
```

**9052 `## Examples`**

```text
Scenario
- A student unsubscribes after subscribing, without ever having subscribed, a second time, after subscribing again,
  and at the same moment as another pair subscribes and a course is created.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- Only the last subscription event of the pair counts: when it is a subscription the result is Unsubscribed;
  otherwise, including for an unknown student or course, the result is not-subscribed and nothing is appended.
- The decision does not read the student's other courses or the course's other students, and an unsubscribe, a
  subscription of another pair and a course creation at the same moment conflict with nothing.
```

**9053 `## Consistency boundary`**

```text
Scenario
- One student unsubscribes from one course while other changes happen at the same time, to the same pair or to other
  students and courses.

With aggregates
- Nothing to convey: the section says nothing about an aggregate design.

With DCB
- The decision reads only the subscription and unsubscription events of exactly this pair, so it conflicts only with a
  concurrent change of the same pair, never with the student's other courses or the course's other students.
- It never reads the course or the student themselves, and even with no events yet the write carries the condition
  that rejects a concurrent change of the pair.
```

### Results

#### 9051 Unsubscribe student, Command

- Counted unexplained terms (AD-5): "bff", "command service", "holds a seat", "phase 5", "slice", "subscribe slice",
  "the command service", "the subscribe slice"
- Counted outside references (AD-5): "belong to the subscribe slice", "the bff from phase 5", "the existence rules,
  student-not-found and course-not-found, belong to the subscribe slice."
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 3 of 3
- Missed points: none
- Reported by one reader only: "rule stays as narrow as it can be", "the pair"
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "How is the last subscription
  event of a course-student pair found, given there is no aggregate for the pair?"
- Outcome: local gaps

#### 9052 Unsubscribe student, Examples

- Counted unexplained terms (AD-5): "append conflicts", "axon server", "created", "criterion", "decision",
  "not-subscribed", "outside the boundary", "restricted to the types", "sources", "subscribed", "tag", "tags", "the
  boundary", "the decision", "unsubscribed"
- Counted outside references (AD-5): none
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 3 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 2 of 3
- Missed points: 1 of 3 judges: only the last subscription event of the pair counts
- Reported by one reader only: "course=<id>", "every attempt is the first one", "held back until all three have
  decided", "student=<id>"
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 2: "How does the append decide
  that two decisions conflict? Is it by shared tags?"
- Outcome: local gaps

#### 9053 Unsubscribe student, Consistency boundary

- Counted unexplained terms (AD-5): "boundary", "command service", "consistency boundary", "course=<id> and
  student=<id>", "criterion", "criterion (tag or event type)", "idempotency key", "one criterion", "source events",
  "tag", "tag criterion", "the condition that rejects a concurrent change", "the decision", "the decision is created",
  "the decision is created even when no event exists yet", "the idempotency key of the command"
- Counted outside references (AD-5): "(adr-0021)", "adr-0021"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 2 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 3 of 3
- Missed points: 1 of 3 judges: one student unsubscribes from one course while other changes happen at the same time
- Reported by one reader only: "studentsubscribed", "studentunsubscribed"
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "What are tags and how are
  they attached to events?"
- Outcome: local gaps

## Page: README.md

### Sections

| Section                | Status                                  |
| ---------------------- | --------------------------------------- |
| lead (title paragraph) | tested as 9061                          |
| `## Quick start`       | exempt: setup steps, reference material |
| `## Licence`           | exempt: licence terms, reference material |

### Points checklist

**9061 lead**

```text
Scenario
- The project is a reference implementation of the domain where students subscribe to courses, built on Axon
  Framework 5 to production-grade standards and aimed at developers moving from Axon 4 aggregates.

With aggregates
- Nothing to convey: the section names aggregates only as what the project replaces and says nothing about what
  happens with them.

With DCB
- The project uses Dynamic Consistency Boundaries (DCB) instead of aggregates, inspired by the article "Killing the
  Aggregate".
```

### Results

#### 9061 Axon 5 DCB Courses, lead

- Counted unexplained terms (AD-5): "axon framework 5", "dcb", "dynamic consistency boundaries (dcb)", "production-grade
  standards", "reuse status"
- Counted outside references (AD-5): "inspired by the article killing the aggregate"
- Clear after one reading: 0 of 3 readers
- Judges: Scenario 2 of 3, With aggregates 3 of 3 (n/a: nothing to convey), With DCB 2 of 3
- Missed points: 1 of 3 judges: the project is a reference implementation of the domain where students subscribe to
  courses, built on Axon Framework 5 to production-grade standards; 1 of 3 judges: the project uses Dynamic Consistency
  Boundaries (DCB) instead of aggregates, inspired by the article
- Reported by one reader only: "killing the aggregate", "observability"
- Reported but not in the text (not counted): none
- AD-5 verdict as computed: fail; on the headings with page content: fail
- Why readers were not clear: all three readers answered false, and each gave both reasons: the text tells nothing about
  an aggregate design (missing aggregate contrast), and their open questions ask what the terms and mechanisms of the
  section mean (section content). Classification: both. One open question, from reader 1: "What is a concrete scenario,
  such as two students subscribing at the same time, and how does each approach handle it?"
- Outcome: local gaps
