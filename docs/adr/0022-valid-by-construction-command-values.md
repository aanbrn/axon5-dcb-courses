---
status: "accepted"
date: "2026-12-01"
decision-makers: ["repository author (decisions D-13, D-14 and D-15 of phase 03)"]
---

# ADR-0022: Command input is valid by construction, and course names have one normalisation

## Context and Problem Statement

### Coming from aggregates

Two administrators open the course form at the same moment. One types "Event Modeling". The other types "event
modeling" with a double space and a small first letter. To a person these are one name, and the system must never hold
two courses under the same name. Both press Create within the same instant.

With aggregates, every course is an aggregate with its own stream of events, and a command loads only the aggregate it
changes. Each create command starts a brand-new course, so it finds nothing to collide with, and both succeed. The
catalogue now lists two courses with one name. Teams usually patch this in one of three ways, and each has a visible
price. A table of names, filled by an event handler after the course is created, leaves a short window in which a second
course slips through. One registry aggregate that holds every name in the system makes every course creation wait in
line behind all the others, whatever its name. A reservation saga reserves the name, creates the course and releases the
name again if the creation fails, which adds extra steps and extra states to design, test and repair.

Here the decision to create a course first reads the event store for every earlier "course created" fact that carries
this name. If it finds one, it rejects the command. If it finds none, it writes the new "course created" fact with a
condition attached: write this only if no other course has been created under this name since the read. The store checks
that condition at the moment of writing and refuses the write when it fails. So when the two administrators race, the
first gets the course, the second write is refused, and the second administrator is told that the name is taken. There
is no registry, no second table and no saga: the rule lives in the one decision and the one write that creates the
course.

All of this rests on what "the same name" means. The decision does not compare the text as typed. It compares one
canonical form of it, with surrounding spaces removed, runs of spaces reduced to one, letters in lower case and
look-alike characters such as full-width letters made plain, so that both spellings above give the same value. The store
compares that value exactly, so two spellings are the same name only when they produce an identical value. The value is
stored with every course that exists, so the rule that produces it cannot change later: a changed rule would give old
courses a different value, and duplicates of them would slip in unnoticed.

### In this project

Two questions come up as soon as the first command reaches the command service. Where is invalid input stopped, and what
makes two course names "the same name"?

A course name that is empty, far too long or full of control characters is not a business rejection: no rule of the
domain was broken, the request was malformed. If it travels as a plain string, every decision has to check it, the
rejection codes fill up with input errors, and a malformed value can reach an event. Uniqueness of the course name
(COURSE-02) needs a single, precise definition of equality: `Event Modeling`, `event  modeling` and the full-width
`Ｅvent Modeling` are one name for a reader. Axon Server matches tag values exactly and case-sensitively, so whatever
produces the value of the `course-name` tag defines uniqueness for every course that is ever created.

## Decision Drivers

- A decision checks business rules only, and a rejection code is a business code only.
- An invalid value cannot be constructed, so no code below the API boundary meets one.
- One function defines "the same name", and nothing else may produce the tag value.
- The tag value stays readable in the event explorer.
- No heavy dependency for rare cases.
- The persisted tag value is one-way: changing its definition later breaks uniqueness silently.

## Considered Options

- Valid-by-construction value types in the command contract (`CourseName`, `Capacity`, `StudentName`), with the
  construction failure mapped to 400 by the BFF (chosen).
- Rejection codes for invalid input, so that every failure is a typed rejection of the command.
- Validation in the handler or in the BFF only, with plain strings in the contract.
- For the uniqueness key: Unicode NFKC, `Locale.ROOT` lower case, NFKC again, collapsed white space and trim, written to
  the tag in readable form (chosen).
- For the uniqueness key: ICU4J full case folding (`NFKC_Casefold`).
- For the uniqueness key: a hash of the normalised string as the tag value, the fallback if the tag limits had been a
  problem.

## Decision Outcome

Chosen options: "valid-by-construction value types" and "one kernel function with NFKC, `Locale.ROOT` lower case, NFKC
again, white space collapse and trim", because together they keep input errors out of the domain and keep the
definition of uniqueness in one place, with no dependency.

- **Validation is not rejection (D-14).** Command contracts carry value types whose constructor refuses an invalid
  value. A decision never sees a malformed name, so it checks business rules only, and the rejection codes of the
  contracts are business codes only. The BFF maps a construction failure to 400 in Phase 5. On the Jackson path the
  values are read only through their validating constructors, so an invalid JSON value fails with the original
  `IllegalArgumentException` as the cause.
- **The bounds (D-15).** A course name has 1 to 100 Unicode code points after trimming, counted as code points so that a
  supplementary character counts once, and no control or format character (Unicode categories `Cc` and `Cf`, such as the
  zero-width space or the right-to-left override); its display form is kept as written, and the
  constructor refuses an untrimmed value instead of repairing it. A capacity is between 1 and 1000. A student has a
  display name of 1 to 100 code points under the same rules, no email and no uniqueness. The limit of three courses per
  student is a constant of the domain code (`MAX_COURSES_PER_STUDENT`), not configuration.
- **One normalisation (D-13).** `normalizeCourseName` is the only producer of the uniqueness key: format characters
  (category `Cf`) are dropped, then NFKC, then `lowercase(Locale.ROOT)`, so that the result never depends on the
  default locale of the JVM, then NFKC again, then every run of white space becomes one space, then trim. The decision
  that rejects a taken name and the `course-name` tag use this one function, through `CourseName.normalized`.
- **Where the key lives.** `CourseCreated` carries both the display `name` and the `normalizedName`, and the latter is
  the value of the `course-name` tag, so the fact records the key its uniqueness was checked with. The create-course
  decision sources the events that carry the course ID or the normalised name, restricted to course creations, so a
  creation of any other course is outside its boundary.
- **The collapse comes before the trim.** The first design trimmed first. Kotlin's `trim` does not treat the next-line
  character U+0085 as white space, but the Unicode-aware collapse does, so `"a\u0085"` became `"a "` and a second
  normalisation changed it again. Collapsing first keeps the function idempotent. The flaw was found while the function
  was designed, before any value was persisted, and the idempotence property now pins the order.
- **Lower casing sits between two NFKC passes.** The first design lower-cased last, after the trim. Lower casing NFKC
  text does not always give NFKC text. The Turkish dotted capital letter U+0130 becomes `i` and a combining dot above,
  which NFKC moves behind a following mark below such as U+0316. Some letters with a mark have a composed form only in
  lower case, such as `h` with a line below (U+1E96) or the Greek alpha with an accent and an iota below (U+1FB4). So
  `H` followed by a combining macron below and U+1E96 were two names, and a second normalisation changed the first
  result. An NFKC pass after the lower casing removes both flaws. The first NFKC stays before the lower casing, because
  NFKC turns compatibility characters such as the modifier letter capital C U+A7F2 into capital letters. The white space
  collapse and the trim now run last, on the final text. The idempotence property found the flaw in CI, before any value
  was persisted.
- **Invisible characters are refused and dropped.** Neither `trim` nor the white space collapse treats a format
  character as white space, and NFKC keeps it, so `Ma\u200Bth` was a different course name from `Math` that no reader
  can tell apart, and a name of one zero-width space was valid and blank. The value types now refuse a format character
  like a control character, and `normalizeCourseName` drops them before NFKC (after NFKC a mark could compose with the
  letter before it and break idempotence), so the validity rule and the uniqueness key agree. The drop was added
  before any value was persisted.
- **No hash.** A probe against the pinned Axon Server accepted and exactly matched tag values of 70 019 bytes, Unicode,
  white space, control characters and the empty string. No limit appears in a realistic range, so the readable
  normalised name goes into the tag and the hash fallback is not needed.
- **No ICU4J.** Lower casing is not case folding, so a few spellings that differ only in case stay different names.
  Full case folding would equate `Straße` and `STRASSE`. It would also equate the two small Greek sigmas. Lower casing
  turns a capital sigma at the end of a word into the final sigma `ς` and anywhere else into `σ`, so `ΑΣ` gives `ας`
  while `Ασ` gives `ασ`. The symbol form of the capital sigma, U+03F9, lower-cases to its small symbol form U+03F2,
  which NFKC turns into `ς`, while NFKC turns U+03F9 itself into the plain capital sigma, which lower-cases to `σ`. Case
  folding needs a large dependency for rare cases, and the project accepts that such spellings stay different names.

### Consequences

- Good, because a decision and a rejection code deal with business rules only, and an invalid value cannot reach an
  event, a tag or a decision.
- Good, because uniqueness has one definition that is a pure function, covered by properties.
- Good, because the tag value is readable in the explorer and in the decision records.
- Bad, because the normalised name is persisted in tags, so the function is one-way: Axon Server matches the exact
  value, so changing the function silently breaks the uniqueness of every course created before the change. A different
  definition needs a migration, not an edit.
- Bad, because some spellings that a reader may consider equal stay different names, as the case folding above shows.
- Bad, because refusing every format character also refuses the zero-width joiner of emoji sequences such as a family
  emoji and the zero-width non-joiner that Persian and some Indic scripts need. The project accepts this for the
  course name, where uniqueness matters, and for the student name, which has no spelling that needs them in the
  reference domain; revisit it when a real name needs one.
- Bad, because the BFF of Phase 5 must translate a construction failure into a 400 response. Until then the check is a
  contract of the value types and not an API behaviour.

### Confirmation

- `CourseNameTest` pins the function and the type: examples for trimming, inner white space, full-width letters,
  non-breaking spaces and compatibility forms, the Turkish dotted capital letter under a `tr-TR` default locale and
  before marks of a lower, the same and a higher combining class, capitals whose composed form exists only in lower
  case, compatibility characters that NFKC turns into capitals, idempotence for every capital followed by every
  non-spacing mark and the same key for it as for its lower-case spelling, except U+03F9 of the sigma limit above,
  idempotence over the whole Unicode range and invariance under surrounding white space as properties, the bounds of 1
  and 100 code points and the refusal of control and format characters, including a name of one invisible character
  and the dropping of format characters by the function. `StudentNameTest` pins the same refusal for student names.
  `CapacityTest` pins 1 and 1000 and the refusal of everything outside. `JsonRoundTripTest` pins the JSON path through
  the validating constructors.
- `CreateCourseTest` is the business specification of the decision: a name that differs only in case and white space is
  taken, full-width letters are the same name, the ID rule wins over the name rule, a creation with another name is
  outside the boundary, and the created event is tagged with the course and its normalised name.
- `EventTagsTest` checks that `CourseCreated` resolves the `course-name` tag from `normalizedName`.

## Pros and Cons of the Options

### Valid-by-construction value types (chosen)

- Good, because the invalid state is not representable and the domain code needs no defensive checks.
- Bad, because every contract that carries such a value needs its Jackson wiring, which `CoursesJsonModule` provides.

### Rejection codes for invalid input

- Good, because every failure of a command would be one typed result.
- Bad, because input errors and business rules would share one code space and one catalogue, and every decision would
  carry the validation.

### Validation in the handler or in the BFF only

- Bad, because a second caller, such as an automation, skips the check, and the rule is repeated wherever the string is
  used.

### NFKC, `Locale.ROOT` lower case, NFKC, collapse and trim, as a readable tag (chosen)

- Good, because it needs the JDK only and the value stays readable.
- Bad, because lower casing is not case folding, as noted above.

### ICU4J case folding

- Good, because it is the most complete notion of "the same text".
- Bad, because of the dependency for rare cases, and because the function would still be one-way.

### A hash as the tag value

- Good, because the length is fixed.
- Bad, because the tag is unreadable in the explorer, and the probe showed no limit that would need it.

## More Information

- Decisions D-13, D-14 and D-15 of phase 3. The tag limits probe of 2026-11-26 is in the research record of the phase.
- [ADR-0007](0007-kotlin-ids-tags-and-serialization.md) records the Jackson wiring that the value types rely on.
- Revisit this decision when a real course name exposes two spellings that must be one name (extend the function and
  migrate), or when the BFF of Phase 5 shows that 400 is not enough to explain a refused value.
- The update of 2026-11-30 (plan 03-26, UAT gap G-03-20) changed no decision. It added the subsection Coming from
  aggregates to the Context for readers who move from aggregates to DCB. The full comparison per scenario follows with
  DOC-07 and DOC-08 in Phase 13.
- The update of 2026-12-01 (plan 03-30, UAT gap G-03-116) changed no decision. It rewrote the subsection Coming from
  aggregates as a scenario for a reader who knows aggregates and not DCB, moved it to the start of the Context and put
  the rest of the Context, unchanged, under In this project. Diagrams, code and the comparison across scenarios follow
  with DOC-07 and DOC-08 in Phase 13.
- The update of 2026-12-01 (debug session course-name-not-idempotent) changed the normalisation order to NFKC,
  `Locale.ROOT` lower case, NFKC again, collapse and trim. Lower casing NFKC text does not always give NFKC text, so the
  old order gave a key that a second normalisation changed and gave different keys to two spellings that differ only in
  case.
