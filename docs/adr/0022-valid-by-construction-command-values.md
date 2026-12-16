---
status: "accepted"
date: "2026-12-16"
decision-makers: ["repository author (decisions D-14 and D-15 of phase 03)"]
---

# ADR-0022: Command input is valid by construction

## Context and Problem Statement

As soon as the first command reaches the command service, one question comes up: where is invalid input stopped?

A course name that is empty, far too long or full of control characters is not a business rejection: no rule of the
domain was broken, the request was malformed. If it travels as a plain string, every decision has to check it, the
rejection codes fill up with input errors, and a malformed value can reach an event.

## Decision Drivers

- A decision checks business rules only, and a rejection code is a business code only.
- An invalid value cannot be constructed, so no code below the API boundary meets one.

## Considered Options

- Valid-by-construction value types in the command contract (`CourseName`, `Capacity`, `StudentName`), with the
  construction failure mapped to 400 by the BFF (chosen).
- Rejection codes for invalid input, so that every failure is a typed rejection of the command.
- Validation in the handler or in the BFF only, with plain strings in the contract.

## Decision Outcome

Chosen option: "valid-by-construction value types", because they keep input errors out of the domain.

- **Validation is not rejection (D-14).** Command contracts carry value types whose constructor refuses an invalid
  value. A decision never sees a malformed name, so it checks business rules only, and the rejection codes of the
  contracts are business codes only. The BFF maps a construction failure to 400 in Phase 5. On the Jackson path the
  values are read only through their validating constructors, so an invalid JSON value fails with the original
  `IllegalArgumentException` as the cause.
- **The bounds (D-15).** A course name has 1 to 100 Unicode code points after trimming, counted as code points so that a
  supplementary character counts once, no control character (Unicode category `Cc`) and no invisible or unassigned code
  point (see below), such as the zero-width space, the right-to-left override or a variation selector; its display form
  is kept as written, and the constructor refuses an untrimmed value instead of repairing it. A capacity is between 1
  and 1000. A student has a display name of 1 to 100 code points under the same rules, no email and no uniqueness. The
  limit of three courses per student is a constant of the domain code (`MAX_COURSES_PER_STUDENT`), not configuration.
- **Invisible characters are refused.** `trim` does not treat a format character as white space, so a name of one
  zero-width space was valid and blank. The value types now refuse a format character like a control character, and
  `normalizeCourseName` drops the same code points, so the validity rule and the uniqueness key agree (ADR-0039).
- **Invisible means default-ignorable, and unassigned code points count too.** A format character is not the only code
  point that renders as nothing. The Unicode property `Default_Ignorable_Code_Point` also holds, outside `Cf`, the
  combining grapheme joiner U+034F, the Hangul fillers U+115F, U+1160, U+3164 and U+FFA0, the Khmer inherent vowels
  U+17B4 and U+17B5, the variation selectors U+FE00 to U+FE0F and U+E0100 to U+E01EF, the four Mongolian free variation
  selectors, and reserved code points. They passed the validity rule, so a name of one U+3164 was valid and looked
  blank. One kernel predicate now holds the format characters, the other default-ignorable code points, every code point
  that the Unicode version of the JDK leaves unassigned, including the ones that Unicode never assigns such as U+FFFF,
  and a surrogate code point without its other half, which encodes no character. Both value types refuse it next to the
  control characters. This follows the PRECIS framework (RFC 8264) in disallowing default-ignorable and unassigned code
  points in a free-form string. PRECIS disallows more, such as private use code points, which stay valid here (see the
  known limits under Consequences). The JDK has no predicate for the property, so the kernel writes out its assigned
  part outside `Cf` from the data of Unicode 16.0, the version of JDK 25. The property has no stability guarantee
  (Unicode 14.0 added a Mongolian free variation selector), so `IgnorableCodePointsTest` fails as soon as the JDK
  implements a Unicode version other than 16.0, and its message asks for the list to be derived again from the data of
  the new version. A review found the gap, and it was closed before any value was persisted.

### Consequences

- Good, because a decision and a rejection code deal with business rules only, and an invalid value cannot reach an
  event, a tag or a decision.
- Bad, because refusing every format character also refuses the zero-width joiner of emoji sequences such as a family
  emoji and the zero-width non-joiner that Persian and some Indic scripts need. The project accepts this for the
  course name, where uniqueness matters, and for the student name, which has no spelling that needs them in the
  reference domain; revisit it when a real name needs one.
- Bad, because refusing the variation selectors refuses every spelling that needs one: the 207 emoji whose default
  presentation is text, such as the heart U+2764, the copyright sign and the trade mark sign, when they are typed with
  U+FE0F to show as emoji, the emoji keys made of a digit, U+FE0F and U+20E3, the ideographic variation sequences of
  Japanese and Chinese names, and Mongolian text with free variation selectors. The Hangul fillers are refused too. The
  project accepts this for both names, as for the zero-width joiner; the same emoji and ideographs stay valid without
  the selector. Revisit it when a real name needs one.
- Bad, because a character that Unicode assigned after the Unicode version of the JDK is refused until the JDK moves to
  that version, and the written-out default-ignorable code points must be derived again when it does.
- Bad, because a few characters look blank and are neither default-ignorable nor white space, such as U+2800
  `BRAILLE PATTERN BLANK`, U+1D159 `MUSICAL SYMBOL NULL NOTEHEAD` and U+16FE4 `KHITAN SMALL SCRIPT FILLER`. They stay
  valid, so a name of one of them looks blank. No Unicode property singles them out, and the project keeps no
  hand-picked list; it accepts this known limit.
- Bad, because a private use code point (Unicode category `Co`), such as U+E000, stays valid although PRECIS disallows
  it. It is assigned and not default-ignorable, but it means nothing outside a private agreement, so a reader may see
  no glyph, a placeholder box or a font's own symbol. The project accepts this known limit too.
- Bad, because the BFF of Phase 5 must translate a construction failure into a 400 response. Until then the check is a
  contract of the value types and not an API behaviour.

### Confirmation

- `CourseNameTest` pins the type: the bounds of 1 and 100 code points, the refusal of control and format characters,
  including a name of one invisible character, the refusal of the first and the last code point of every
  default-ignorable range outside `Cf`, of unassigned code points and of lone surrogates, the assigned code points right
  next to each range staying valid, an emoji with a variation selector and the blank-looking characters of the known
  limit. `StudentNameTest` pins the same refusal for student names and that a student name refuses exactly the code
  points that a course name refuses. `IgnorableCodePointsTest` fails when the JDK implements a Unicode version other
  than 16.0, checks the samples of the tests against the Unicode data of the JDK and checks, over every code point, that
  the kernel refuses exactly the code points that the samples refuse. `CapacityTest` pins 1 and 1000 and the refusal of
  everything outside. `JsonRoundTripTest` pins the JSON path through the validating constructors.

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

## More Information

- Decisions D-14 and D-15 of phase 3.
- [ADR-0007](0007-kotlin-ids-tags-and-serialization.md) records the Jackson wiring that the value types rely on.
- Revisit this decision when the BFF of Phase 5 shows that 400 is not enough to explain a refused value.
- The update of 2026-12-01 (debug session course-name-ignorables) widened the invisible characters from the category
  `Cf` to every default-ignorable code point of Unicode 16.0, every unassigned code point and every surrogate code point
  without its other half. Both value types refuse them, and their messages now name control, invisible, unassigned or
  malformed characters. Nothing had been persisted. The review of the change named private use code points as a known
  limit and pinned the Unicode version of the JDK to exactly 16.0.
- The update of 2026-12-16 (quick task 261216-dod) changed no decision. It moved the course-name normalisation (D-13) to
  ADR-0039: the scenario subsection Coming from aggregates, the uniqueness key with its options, consequences and
  confirmation, the probe of the tag limits and the criterion for revisiting the key. This ADR keeps the
  valid-by-construction command values (D-14 and D-15) and the code points that the value types refuse, so that each ADR
  has one reason to change (ADR-0029).
