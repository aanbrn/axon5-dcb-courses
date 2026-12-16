---
status: "accepted"
date: "2026-12-16"
decision-makers:
  ["repository author (decision D-13 of phase 03, moved from ADR-0022 by quick task 261216-dod on 2026-12-16)"]
---

# ADR-0039: One normalisation decides when two course names are the same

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

A question comes up as soon as the first command reaches the command service: what makes two course names "the same
name"? Uniqueness of the course name (COURSE-02) needs a single, precise definition of equality: `Event Modeling`,
`event  modeling` and the full-width `Ｅvent Modeling` are one name for a reader. Axon Server matches tag values exactly
and case-sensitively, so whatever produces the value of the `course-name` tag defines uniqueness for every course that
is ever created. The key is built from a valid `CourseName`, and what a name may hold is decided by
[ADR-0022](0022-valid-by-construction-command-values.md).

## Decision Drivers

- One function defines "the same name", and nothing else may produce the tag value.
- The tag value stays readable in the event explorer.
- No heavy dependency for rare cases.
- The persisted tag value is one-way: changing its definition later breaks uniqueness silently.

## Considered Options

- Unicode NFKC, `Locale.ROOT` lower case, NFKC again, collapsed white space and trim, written to the tag in readable
  form (chosen).
- ICU4J full case folding (`NFKC_Casefold`).
- A hash of the normalised string as the tag value, the fallback if the tag limits had been a problem.

## Decision Outcome

Chosen option: "one kernel function with NFKC, `Locale.ROOT` lower case, NFKC again, white space collapse and trim",
because it keeps the definition of uniqueness in one place, with no dependency.

- **One normalisation (D-13).** `normalizeCourseName` is the only producer of the uniqueness key: invisible and
  unassigned code points are dropped, then NFKC, then `lowercase(Locale.ROOT)`, so that the result never depends on the
  default locale of the JVM, then NFKC again, then every run of white space becomes one space, then trim. The decision
  that rejects a taken name and the `course-name` tag use this one function, through `CourseName.normalized`.
- **Where the key lives.** The value of the `course-name` tag is the key that `normalizeCourseName` produces.
  [ADR-0023](0023-event-catalogue-and-versioning.md) (D-21) owns the event that carries it, and
  [ADR-0026](0026-one-narrow-decision-model-per-slice.md) the criteria of the create-course decision that read it.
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
- **Invisible characters are dropped first.** Neither the white space collapse nor NFKC removes a format character, so
  `Ma\u200Bth` was a different course name from `Math` that no reader can tell apart. The same holds for the other
  default-ignorable code points: `Math` followed by U+FE0F was a second spelling of `Math`. So `normalizeCourseName`
  drops every code point that the value types refuse as invisible, unassigned or malformed
  ([ADR-0022](0022-valid-by-construction-command-values.md) lists them) before the first NFKC. An ignorable code point
  between a letter and a mark, or between two letters of a Hangul syllable, blocks their composition, so dropping it
  after NFKC would leave text that is not NFKC, and a mark could compose with the letter before it and break
  idempotence. This follows the `NFKC_Casefold` mapping of Unicode in removing default-ignorable code points from a
  comparison form. Because the drop and the refusal use the same code points, the validity rule and the uniqueness key
  agree. The drop was added before any value was persisted.
- **The key and the Unicode version of the JDK.** A valid name holds no unassigned code point
  ([ADR-0022](0022-valid-by-construction-command-values.md)), so a JDK upgrade cannot change a valid key by assigning a
  code point the key holds, as Unicode promises nothing about an unassigned code point. For an assigned character,
  Unicode keeps the NFKC form stable but not the lower-case mapping: Unicode 5.0 gave the capital A with stroke U+023A,
  assigned in Unicode 4.1, a lower-case mapping. So before the JDK moves to another Unicode version, the lower-case
  mappings and the NFKC forms of the characters assigned before are checked for changes, and a change needs a migration
  of the keys. The failure of `IgnorableCodePointsTest` on another Unicode version asks for these checks.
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

- Good, because uniqueness has one definition that is a pure function, covered by properties.
- Good, because the tag value is readable in the explorer and in the decision records.
- Bad, because the normalised name is persisted in tags, so the function is one-way: Axon Server matches the exact
  value, so changing the function silently breaks the uniqueness of every course created before the change. A different
  definition needs a migration, not an edit.
- Bad, because some spellings that a reader may consider equal stay different names, as the case folding above shows.

### Confirmation

- `CourseNameTest` pins the function: examples for trimming, inner white space, full-width letters, non-breaking spaces
  and compatibility forms, the Turkish dotted capital letter under a `tr-TR` default locale and before marks of a lower,
  the same and a higher combining class, capitals whose composed form exists only in lower case, compatibility
  characters that NFKC turns into capitals, idempotence for every capital followed by every non-spacing mark and the
  same key for it as for its lower-case spelling, except U+03F9 of the sigma limit above, idempotence over the whole
  Unicode range and invariance under surrounding white space as properties, and the dropping of format characters by
  the function. It pins the dropping of the first and the last code point of every default-ignorable range outside `Cf`,
  of unassigned code points and of lone surrogates, an ignorable code point before a mark or a Hangul vowel and, over
  every code point, that a name refuses a code point exactly when the function drops it. `IgnorableCodePointsTest`
  checks that the kernel drops every refused code point but the control characters.
- `CreateCourseTest` is the business specification of the key: a name that differs only in case and white space is
  taken, full-width letters are the same name, and the created event is tagged with the course and its normalised name.
- `EventTagsTest` checks that `CourseCreated` resolves the `course-name` tag from `normalizedName`.

## Pros and Cons of the Options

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

- Decision D-13 of phase 3. The tag limits probe of 2026-11-26 is in the research record of the phase.
- Revisit this decision when a real course name exposes two spellings that must be one name (extend the function and
  migrate).
- This ADR supersedes the course-name normalisation (D-13) of ADR-0022, which quick task 261216-dod moved here on
  2026-12-16 so that each ADR has one reason to change (ADR-0029).
