# Reader-first audit of the explanatory documentation

## Summary

| Page                                    | Type                                  | Tested sections                  | Outcomes                                                                  | Aggregate contrast | Recommendation          |
| --------------------------------------- | ------------------------------------- | -------------------------------- | ------------------------------------------------------------------------- | ------------------ | ----------------------- |
| docs/event-model/overview.md            | explanatory                           | 3 (9011, 9012, 9013)             | reaches the reader 0, local gaps 1, content does not get across 2         | absent             | scenario-first rewrite  |
| docs/event-model/create-course.md       | explanatory                           | 3 (9021, 9022, 9023)             | reaches the reader 0, local gaps 2, content does not get across 1         | absent             | scenario-first rewrite  |
| docs/event-model/register-student.md    | explanatory                           | 3 (9031, 9032, 9033)             | reaches the reader 0, local gaps 2, content does not get across 1         | absent             | scenario-first rewrite  |
| docs/event-model/subscribe-student.md   | explanatory                           | 3 (9041, 9042, 9043)             | reaches the reader 0, local gaps 1, content does not get across 2         | absent             | scenario-first rewrite  |
| docs/event-model/unsubscribe-student.md | explanatory                           | 3 (9051, 9052, 9053)             | reaches the reader 0, local gaps 3, content does not get across 0         | absent             | light edit              |
| README.md                               | reference apart from the lead         | 1 (9061, the lead paragraph)     | reaches the reader 0, local gaps 1, content does not get across 0         | absent             | light edit              |

Totals: 16 sections were tested, each by three readers and three judges in one round. None reaches the reader: 10 have
local gaps and 6 do not get across. Every section has at least one counted term, and no reader in any of the 48 runs
called a section clear after one reading, so all 16 fail the AD-5 verdict as the script computes it and on the headings
with page content. The 48 reader runs agree on the reason: each says the section tells nothing about an aggregate design,
and each also asks what the section's terms mean. The terms that recur across pages are tag, criterion, consistency
boundary, decision, sourcing, the idempotency key, "command service", "BFF" and "Phase 5", and "slice". Four of the six
pages (overview, create-course, register-student, subscribe-student) have a section that does not get across, and for
register-student that rests on one point of the Command section. The pages unsubscribe-student and README need
explanations only.

The rule asks an explanatory page for the visible consequence of an aggregate design. No event-model page carries one,
and the README lead names aggregates only as what the project replaces. Whether the slice pages should carry that
consequence, or leave it to the per-scenario comparison of DOC-07 (the AD-3 boundary), is the author's decision.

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

### Recommendation

Recommendation: scenario-first rewrite. Two of the three tested sections, 9012 (Board) and 9013 (Slices), are "content
does not get across".

Aggregate contrast: absent. The page says nothing about an aggregate design.

Evidence:

- 9012 Board: With DCB was conveyed by 0 of 3 judges. All three missed that an event other slices read appears once on
  the board, where it is first appended, and keeps one type name on every page, and one also missed that a command
  decides from events that other commands appended. Counted terms "board", "frames", "position", "slice" and the counted
  outside reference "on every page that names it". All three readers asked what it means for a command to "read" events
  and which scenario the page illustrates.
- 9013 Slices: Scenario was conveyed by 1 of 3 judges. Two missed that each of the four commands has its own page (the
  retellings list the four commands but not the pages), and one missed that each decision covers only a narrow part of
  the history. Counted terms "axis", "boundary of the decision", "normalised name", "slice", "slices"; the four page
  links count as outside references. All three readers asked how a boundary is defined and what a conflict leads to.
- 9011 lead (local gaps): counted terms "command service", "consistency boundary", "decision model", "phase 3", "slice"
  and outside references "each one is a slice with its own page" and "the command service of phase 3". All of them sit
  in the first two sentences of the page (lines 8 and 9), so each term needs its explanation in place there.
- What the rule's shape would add: a concrete courses-domain moment before the table of slices (the student who registers,
  the course that is created, the subscription that two people race for), the visible consequence of an aggregate design
  for that moment, and then the DCB answer, with "slice", "decision model", "consistency boundary" and the command
  service explained where they first appear.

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

### Recommendation

Recommendation: scenario-first rewrite. Section 9022 (Examples) is "content does not get across".

Aggregate contrast: absent. The page says nothing about an aggregate design.

Evidence:

- 9022 Examples: Scenario and With DCB were each conveyed by 0 of 3 judges. All three judges missed the cases of the
  section (a new name, another spelling, an existing ID, a repeated command, twelve admins at once) and the point that
  an existing ID is rejected with `course-already-exists`, a taken normalised name with `course-name-taken`, and a
  rejection appends no event. The retellings reduce 71 lines of Given, When and Then to the two rules and the twelve-admin
  race. 13 counted terms, among them "tags", "boundary", "sources", "the decision", "appends conflicts", "real axon
  server" and "nfkc"; no counted outside reference. The readers asked how a conflict between appends is detected and what
  the boundary and the tags are.
- 9021 Command (local gaps): counted terms "bff", "decision", "phase 5", "stable code", "the bff from phase 5", "the
  decision"; counted outside reference "the bff from phase 5", which first appears in the second sentence (line 11).
  One of three judges missed the fixed order of the two rules.
- 9023 Consistency boundary (local gaps): Scenario was conveyed by 2 of 3 judges (one missed the case of a different ID
  and a different name). 14 counted terms. The first ones in the section are in the table header, "Criterion (tag or
  event type)" and "Source events", and in the sentence on the decision that is created before any event exists (line
  110). The counted outside reference "ADR-0021" sits in the last sentence (line 112): state in place that every
  decision also carries an idempotency criterion and what it protects. Open questions to answer: what a tag is and how
  events get one, what the decision is when no event exists yet, and what the caller of a rejected command sees.
- What the rule's shape would add: a concrete courses-domain moment first (the page's own case of two admins creating the
  same course name in two spellings), the visible consequence of an aggregate design for it (what a course-ID aggregate
  sees of a name held by another course), and then the DCB answer, with tag, boundary, sourcing, decision and the
  condition on the append explained where they first appear.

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

### Recommendation

Recommendation: scenario-first rewrite. Section 9031 (Command) is "content does not get across".

Aggregate contrast: absent. The page says nothing about an aggregate design.

Evidence:

- 9031 Command: With DCB was conveyed by 1 of 3 judges. Two missed that the name is trimmed and limited to 100 characters
  before the command exists, so the decision never sees a blank name, and the readers wrote that the text does not say
  what the DCB design does. Counted terms "bff", "phase 5", "stable code", "the decision"; counted outside reference
  "the bff from phase 5" (line 11). Caveat: the section is a command description and holds one DCB-related point, so the
  rewrite verdict rests on that single point. The author may weigh this against the planner's points (see Limitations).
- 9032 Examples (local gaps): all three headings were conveyed by 3 of 3 judges. 16 counted terms, among them "boundary",
  "command service", "decision model", "idempotency criterion", "sources", "tag", "tagged" and "student-already-registered";
  counted outside reference "ADR-0021", in the last example (line 54): state in place that the command service adds an
  idempotency criterion to every decision and what it does. Open questions to answer: what the boundary is and who
  defines it, what it means for a decision to source events, and what happens when two registrations of one ID race.
- 9033 Consistency boundary (local gaps): all three headings were conveyed by 3 of 3 judges. 13 counted terms, the first
  ones in the table header ("Criterion (tag or event type)", "Source events") and in the sentence that says the decision
  is created before any event exists (line 64). The counted outside reference "ADR-0021" sits in the last sentence (line
  66). Open questions to answer: which business rule the boundary protects, how the condition on the append detects a
  concurrent registration when no event exists yet, and what happens to the losing command.
- What the rule's shape would add: a concrete courses-domain moment first (two admins registering the same student ID at
  once), the visible consequence of an aggregate design for it (the student ID names the aggregate, so the two collide on
  its version), and then the DCB answer, with the decision, the boundary, tags and the condition on the append explained
  where they first appear.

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

### Recommendation

Recommendation: scenario-first rewrite. Sections 9041 (Command) and 9042 (Examples) are "content does not get across".

Aggregate contrast: absent. The page says nothing about an aggregate design, although its two invariants lie across a
course and a student, the case an aggregate design handles worst.

Evidence:

- 9041 Command: Scenario was conveyed by 2 of 3 judges and With DCB by 0 of 3. Missed points: a command that runs out of
  conflict retries gets a typed overload (3 of 3 judges), one decision spans one course and one student because it
  protects two rules at once (2 of 3), the rules are checked in a fixed order (2 of 3), and the result is Subscribed or
  a rejection with a stable code (1 of 3). Counted terms "adr-0024", "axes", "axis", "bff", "conflict retries", "phase
  5", "stable code", "subs-07", "typed overload"; counted outside references "(subs-07, adr-0024)", "adr-0024",
  "subs-07", "the bff from phase 5". The readers asked how conflicts between concurrent subscriptions are detected and
  how many retries happen.
- 9042 Examples: With DCB was conveyed by 0 of 3 judges. All three missed that a rejection appends nothing and that
  the first of several broken rules in a fixed order is reported. 28 counted terms, the most of any section, among them
  "axis", "boundary", "commandoverloaded", "conflict retry", "decision record", "folds", "tags", "typed overload" and "real
  axon server"; no counted outside reference. The readers asked how a conflict between appends is detected and what
  "folds" means.
- 9043 Consistency boundary (local gaps): all three headings were conveyed by 3 of 3 judges. 16 counted terms and the
  counted outside references "ADR-0021" (the last sentence of the first paragraph) and "phase 8" (the sentence on
  `CourseRenamed`): state in place that the idempotency criterion is added to every decision and that the course rename
  arrives in a later phase.
- What the rule's shape would add: a concrete courses-domain moment first (the page's own case of forty students for ten
  seats, or one student for four courses), the visible consequence of an aggregate design for it (a rule across a course
  and a student that no single aggregate guards alone), and then the DCB answer, with axis, boundary, tags, folding and
  the typed overload explained where they first appear.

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

### Recommendation

Recommendation: light edit. No tested section is "content does not get across"; all three have local gaps (9051, 9052
and 9053), because every section has counted terms, and 9051 and 9053 also have counted outside references.

Aggregate contrast: absent. The page says nothing about an aggregate design.

Evidence:

- 9051 Command: Scenario, With aggregates and With DCB were conveyed by 3 of 3 judges. Counted terms "bff", "command
  service", "holds a seat", "phase 5", "slice", "subscribe slice", "the command service", "the subscribe slice". Where
  they first appear: "command service" (line 10), "BFF from Phase 5" (line 11), "holds a seat" (line 14) and "subscribe
  slice" (line 17). Counted outside references "the BFF from Phase 5" (state in place what the BFF is and that it arrives
  in Phase 5) and "the existence rules, student-not-found and course-not-found, belong to the subscribe slice" (state in
  place what the subscribe decision checks). Open questions to answer: how the last subscription event of the pair is
  found, what happens when two unsubscribes or an unsubscribe and a subscribe of one pair race, what a seat is, and how
  this design differs from an aggregate-based one.
- 9052 Examples: Scenario and With aggregates were conveyed by 3 of 3 judges and With DCB by 2 of 3 (one missed that only
  the last subscription event of the pair counts). 15 counted terms: "append conflicts", "axon server", "created",
  "criterion", "decision", "not-subscribed", "outside the boundary", "restricted to the types", "sources",
  "subscribed", "tag", "tags", "the boundary", "the decision", "unsubscribed". Where they first appear: "tags" (line 34,
  the first example), "outside the boundary" (the heading at line 73), "criterion" and "restricted to the types" (line
  87), "Axon Server" (line 94) and "append conflicts" (lines 97 and 98). No counted outside reference. Open questions to answer:
  how the append decides that two decisions conflict, who assigns tags and why these two, why an unknown student or
  course gets the same rejection, and what "every attempt is the first one" means.
- 9053 Consistency boundary: Scenario was conveyed by 2 of 3 judges (one missed the case of other changes at the same
  time) and With DCB by 3 of 3. 16 counted terms: the first are in the table header ("Criterion (tag or event type)",
  "Source events", line 103), then "the decision is created even when no event exists yet" and "the condition that
  rejects a concurrent change" (lines 109 and 110) and "idempotency key" (lines 110 and 111). The counted outside reference
  "ADR-0021" (line 111): state in place that the command service adds an idempotency criterion to every decision and
  what it protects. Open questions to answer: how the condition on the append detects a concurrent change of the pair
  when no event exists yet, what tags are and how events get them, and what happens to the losing command.
- Across the three sections the readers asked for the same missing pieces as on the other pages: what a tag, a
  criterion, the boundary and the decision are, and what an aggregate design would have done. None of that needs more
  than an explanation where the term first appears, because the Scenario and With DCB points were conveyed.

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

### Recommendation

Recommendation: light edit. The only tested section, the lead paragraph (9061), has local gaps: Scenario and With DCB
were each conveyed by 2 of 3 judges, but terms and a reference are counted. The page is otherwise reference material
(Quick start and Licence), and DOC-01 (Phase 13) plans its "why DCB" pitch, so a larger rewrite belongs there.

Aggregate contrast: absent. The lead names aggregates only as what the project replaces and says nothing about what
happens with them.

Evidence:

- 9061 lead: counted terms "axon framework 5", "dcb", "dynamic consistency boundaries (dcb)", "production-grade
  standards", "reuse status". "Axon Framework 5", "Dynamic Consistency Boundaries (DCB)" and "production-grade
  standards" first appear in the paragraph at line 5, so each needs its explanation there; "REUSE status" is the alt
  text of the badge at line 3, which a reader of the raw text meets before the paragraph.
- Counted outside reference: "inspired by the article Killing the Aggregate" (line 5): state in place what the article
  argues, in a sentence, so the paragraph stands without it.
- Missed points: one judge missed that the project is built to production-grade standards, and another that it was
  inspired by the article. Reported by one reader only: "killing the aggregate", "observability".
- Open questions to answer: which concrete scenario in the courses domain DCB handles differently from aggregates (two
  students subscribing at the same time), what goes wrong with aggregates there, what a Dynamic Consistency Boundary
  consists of, and what Axon 5 changes compared with Axon 4. A one-sentence moment of this kind is the "concrete
  scenario" that the rule asks for first, and DOC-01 can carry the full contrast.

## Exempt reference material

Reference and generated pages need accuracy and completeness, not a story, so the reader-first rule exempts them. The
README is reference apart from its lead paragraph.

| Page                                    | Section                                  | Reason                                                                       |
| --------------------------------------- | ---------------------------------------- | ---------------------------------------------------------------------------- |
| every audited page                      | YAML front matter                        | metadata                                                                     |
| docs/event-model/overview.md            | `## Checks`                              | maintainer reference: the build checks that guard the pages                  |
| docs/event-model/create-course.md       | `## Diagram`                             | an image with its alt text and a source link; a text-only reader cannot see it |
| docs/event-model/create-course.md       | `## Rejection codes`                     | a lookup table                                                               |
| docs/event-model/create-course.md       | `## Related tests and decisions`         | links to tests and ADRs                                                      |
| docs/event-model/register-student.md    | `## Diagram`                             | an image with its alt text and a source link; a text-only reader cannot see it |
| docs/event-model/register-student.md    | `## Rejection codes`                     | a lookup table                                                               |
| docs/event-model/register-student.md    | `## Related tests and decisions`         | links to tests and ADRs                                                      |
| docs/event-model/subscribe-student.md   | `## Diagram`                             | an image with its alt text and a source link; a text-only reader cannot see it |
| docs/event-model/subscribe-student.md   | `## Rejection codes`                     | a lookup table                                                               |
| docs/event-model/subscribe-student.md   | `## Related tests and decisions`         | links to tests and ADRs                                                      |
| docs/event-model/unsubscribe-student.md | `## Diagram`                             | an image with its alt text and a source link; a text-only reader cannot see it |
| docs/event-model/unsubscribe-student.md | `## Rejection codes`                     | a lookup table                                                               |
| docs/event-model/unsubscribe-student.md | `## Related tests and decisions`         | links to tests and ADRs                                                      |
| README.md                               | `## Quick start`                         | setup steps, reference material                                              |
| README.md                               | `## Licence`                             | licence terms, reference material                                            |

The README lead paragraph, the one prose passage a reader meets first, is not exempt: the plan tests it as 9061, on the
planner's choice, because six agent calls buy evidence on the first text every visitor reads.

## Raw output

- `$H` is `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261201-hgj-reader-audit` on the machine that ran the audit.
  It holds the harness copy, the extraction script, the 16 section files and the prompts, answers and verdicts of every
  section under `$H/out/NNNN/`. It is temporary and not committed.
- Attempts per section: 1 for every one of the 16 sections (9011, 9012, 9013, 9021, 9022, 9023, 9031, 9032, 9033, 9041,
  9042, 9043, 9051, 9052, 9053 and 9061). No section ended with exit status 2 and no tool timeout forced a second
  attempt. Every run ended with exit status 1, a failed AD-5 verdict, which is a result and was never retried.
