---
status: "accepted"
date: "2026-12-16"
decision-makers: ["repository author (decisions D-19 to D-25 of phase 03)"]
---

# ADR-0023: Events are minimal, permissive facts with golden files and one versioning policy

## Context and Problem Statement

### Coming from aggregates

Alice subscribes to the course Event Modeling. That is one fact, and it concerns two things at once: the course now has
one more student, and Alice now has one more course.

With aggregates, an event belongs to the stream of exactly one aggregate, so it is stored either with the course or with
Alice. Whichever side gets it, the other side learns of the subscription only through a second event, usually raised by
a saga, or keeps its own copy of the other side's data to check its rules. Between the two events, or after one of them
fails, the course and the student disagree about whether Alice is subscribed. A copy goes stale as soon as the original
data changes.

Here the system stores one event for the fact and attaches two labels to it, one naming the course and one naming the
student. A label is a short name with a value, stored on the event, and it is how the system finds events later. When it
checks whether the course can take one more student, it looks up the events labelled with that course; when it checks
whether Alice may take one more course, it looks up the events labelled with Alice. Both checks find the same event, so
no second event, no saga and no copy are needed. The labels are stored with the event and never rewritten, and that has
a consequence which is easy to miss. If the label that names the student were renamed or reshaped later, the checks
would look for the new label and no longer find the old events, which keep the old one. Alice's earlier subscriptions
would stop counting towards her limit of three courses, and she could subscribe to a fourth one. A label therefore needs
the same care as the fields of an event, because a mistake in either stays in the stored history.

### In this project

An event is the one thing this system can never change after it is stored. Its type name, its fields and its version are
persisted with the first event (Phase 2 D-03), and every projection, decision and explorer that comes later reads what
was written then. Phase 3 stores the first events, so the rules for naming, shaping and evolving them have to exist now,
before a second author or a second phase adds an event that follows another habit.

The questions are how events are named, which types their fields may use, how much data a fact carries, how an event
changes without breaking the stored history, and where the actor that a later phase needs for a role switcher goes.

## Decision Drivers

- A fact stays readable after the validation rules of the domain change.
- A decision and a projection read the same fact, so it carries what they need and no more.
- An event that was stored once can always be read again, and a break is visible in the pull request that causes it.
- One naming rule for every phase, so a reader can guess an event name.
- An event class cannot slip past the tag and golden-file checks.
- Personal and session data stay out of the facts of the domain.

## Considered Options

- Short names of the form subject plus past-tense verb, with the context in the namespace (chosen), against names that
  repeat the context.
- Permissive types only in events (identifiers, `String`, `Int`), with the valid-by-construction types in commands
  (chosen), against the validating value types in events as well.
- `CourseCreated` carries the display `name` and the `normalizedName` that carries the tag (chosen), against the display
  name only with a computed tag.
- Minimal facts with no convenience copies of data, except a value that a decision needs to check a rule (chosen).
- A versioning policy with a golden JSON file per class and version, enforced by a rule (chosen), against a policy that
  lives only in a document.
- The actor in command and event metadata, never in the payload (chosen).

## Decision Outcome

Chosen options: the first of each pair, because together they keep the stored history readable and the rules checkable.

- **Naming (D-19).** An event is named by its subject and a verb in the past tense: `CourseCreated`,
  `StudentRegistered`, `StudentSubscribed`, `StudentUnsubscribed`, and later `CourseRenamed`, `CourseCapacityChanged`,
  `StudentTransferred` and `StudentWaitlisted`. The namespace carries the context, so the name stays short. How every
  message declares its namespace, name and version is decided in ADR-0042.
- **Permissive types (D-20).** An event field is an identifier, a `String` or an `Int`, never a validating type. A rule
  that tightens later, such as the length of a name, must not make a stored event unreadable. A command carries the
  validating types of [ADR-0022](0022-valid-by-construction-command-values.md); the event of the same fact stores the
  plain values.
- **Minimal facts (D-22).** An event holds identifiers and the values that changed. Projections take names from the
  course events; no event copies a name for convenience. One copy of data is allowed: a value that a decision needs in
  order to check a rule. The Phase 8 schedule slot is decided there.
- **The key beside the display value (D-21).** `CourseCreated` carries `name` and `normalizedName`, so the fact records
  the key its uniqueness was checked with. `CourseRenamed` of Phase 8 follows the same pattern for the old and the new
  name.
- **The events of Phase 3 (D-25).** All are version 1.

  | Event                            | Fields                                           | Tags                    |
  | -------------------------------- | ------------------------------------------------ | ----------------------- |
  | `courses.CourseCreated`          | `courseId`, `name`, `normalizedName`, `capacity` | `course`, `course-name` |
  | `courses.StudentRegistered`      | `studentId`, `name`                              | `student`               |
  | `courses.StudentSubscribed`      | `courseId`, `studentId`                          | `course`, `student`     |
  | `courses.StudentUnsubscribed`    | `courseId`, `studentId`                          | `course`, `student`     |
  | `DecisionRecorded` (diagnostics) | the record core of ADR-0020                      | `decision`              |

  Every event of a keyed command carries the tag `idempotency=<key>` as well, added centrally by
  [ADR-0021](0021-idempotency-keys-inside-the-decision.md), so it is not part of the class. The Phase 2 classes
  `CourseCreated` and `StudentSubscribed` changed to this shape, because nothing had been persisted outside test
  containers yet.

- **Versioning policy (D-23).** Adding an optional field with a default is compatible and keeps the version, because the
  old JSON still reads into the class. Any other change, such as removing, renaming or retyping a field, making a field
  required or changing what a field means, is a new version of the event plus an upcaster that reads the old form. The
  old version is never edited and never removed.
- **Golden files.** Every event class and every version has a hand-written JSON file under
  `backend/serialization-jackson/src/test/resources/golden/events/<Name>-v<version>.json` that must always read back
  into its class. A file is a fixture of compatibility: it is written once and never regenerated, and a new version adds
  a file. A class at version N needs the files of versions 1 to N, so the file of an old version cannot be dropped.
- **The actor (D-24).** The actor that the role switcher of Phase 7 needs never goes into an event payload. When it is
  needed it travels in command metadata and from there into event metadata, next to `commandId` and `attempt`. Phase 3
  builds nothing for it.
- **The catalogue.** `EventCatalogue` lists every event class, and a rule keeps the list complete, so a new event cannot
  exist without a tag expectation and a golden file.

### Consequences

- Good, because a stored event stays readable whatever happens to the validation rules, and a version that breaks
  readability fails a test and not a replay in production.
- Good, because the checks are mechanical: a forgotten golden file, a validating type in an event or an event missing
  from the catalogue fails the build.
- Good, because the payloads are small and free of the actor and of other data that a privacy rule might later restrict.
- Bad, because the minimal facts push work to the readers: every projection that shows a course name joins the course
  events, which Phase 4 accepts.
- Bad, because `CourseCreated` carries two names, and the pattern repeats for every renaming event of Phase 8.
- Bad, because the naming rule is mostly a convention. `MessageArchitectureTest` checks that the declared name is the
  class name, but not that the name is a subject plus a past-tense verb; review holds that part.
- Bad, because the fields of a stored event are one-way, like its name and version (ADR-0042): a wrong field costs an
  upcaster or a migration.

### Confirmation

- `EventsPackageArchitectureTest` (D-20) walks every class of the events module and rejects a property type outside
  identifiers, `String`, `Int`, `Long`, `Boolean`, lists and sets of these, their nullable forms and classes of the
  events module itself. It proves its own failing case through pure helper functions, because the tree conforms.
- `GoldenFileArchitectureTest` (D-23) requires a golden file for every `@Event` class and every version up to the
  current one, and requires every class to be listed in `EventCatalogue`. `GoldenEventJsonTest` reads each file into its
  class, compares it with a hand-built instance, and fails on an orphan file or a table row without a file.
- `EventTagsTest` (TEST-02) compares the tags that `KotlinTagResolver` resolves for every catalogued event with the
  table above, including both entity tags on a subscription, no duplicate key, and no `decision` tag on a domain event.

## Pros and Cons of the Options

### Short names with the context in the namespace (chosen)

- Good, because names read as plain facts and stay stable across phases.
- Bad, because the name is not unique outside its namespace.

### Validating value types in events

- Good, because the event could not hold an invalid value.
- Bad, because a stored event could become unreadable after a rule tightens, which is the failure the policy exists to
  prevent.

### The display name only, with a computed tag

- Good, because the event holds one name.
- Bad, because the key is then recomputed by whatever function is current. If that function changes, the key of an old
  event changes with it and the uniqueness history breaks. Storing the key records what was checked.

### Convenience copies of data

- Good, because a projection needs fewer joins.
- Bad, because a copied value is a second truth that can drift, and a stored copy cannot be corrected.

### A versioning policy in a document only

- Bad, because a document does not fail when the rule is broken.

## More Information

- Decisions D-19 to D-25 of phase 3.
- The tags of the events: [ADR-0007](0007-kotlin-ids-tags-and-serialization.md). The namespace, name and version of
  every message and their one-way persistence: ADR-0042. The diagnostics event:
  [ADR-0020](0020-decision-records-as-diagnostic-events.md).
- Revisit this decision when a real change needs a version 2 (this ADR then gains the first upcaster as its worked
  example), or when the minimal facts make a projection unreasonably expensive.
- The update of 2026-11-30 (plan 03-26, UAT gap G-03-20) changed no decision. It added the subsection Coming from
  aggregates to the Context for readers who move from aggregates to DCB. The full comparison per scenario follows with
  DOC-07 and DOC-08 in Phase 13.
- The update of 2026-12-01 (plan 03-32, UAT gap G-03-116) changed no decision. It rewrote the subsection Coming from
  aggregates as a scenario for a reader who knows aggregates and not DCB, moved it to the start of the Context and put
  the rest of the Context, unchanged, under In this project. Diagrams, code and the comparison across scenarios follow
  with DOC-07 and DOC-08 in Phase 13.
- The update of 2026-12-16 (quick task 261216-k8w) changed no decision. The message naming rule (D-03 of Phase 2) is
  owned by ADR-0042; this record cites it and keeps the event names, the catalogue and the versioning of events
  (ADR-0029).
