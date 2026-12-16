---
phase: quick-261216-dod
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0022-valid-by-construction-command-values.md
  - docs/adr/0039-one-normalisation-for-course-names.md
  - governance/latin-script-allowlist.txt
  - .planning/todos/completed/2026-12-14-make-adr-0022-follow-adr-0029.md
  - .planning/quick/261216-dod-make-adr-0022-follow-adr-0029-todo-planning-todos-pending-20/261216-dod-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-adr-0022-follow-adr-0029.md
autonomous: true

must_haves:
  truths:
    - "ADR-0039 states the course-name normalisation (D-13) once, in its current form and with no amendment history: the scenario for readers coming from aggregates, the uniqueness question, its four drivers, its three options with their Pros and Cons, the function and its order, the drop of the code points that ADR-0022 refuses, the key under a change of the Unicode version, no hash, no case folding library, its consequences, its confirmation and its revisit criterion"
    - "ADR-0022 decides only valid-by-construction command values (D-14, D-15) and the code points that the value types refuse; its kept drivers, options, D-14 and D-15 bullets, consequences and Pros and Cons are byte-identical to 639cfc95 minus exactly the moved parts, and its Context has no scenario subsection, because an aggregate design decides input validity the same way"
    - "The two ADRs cite each other where the refused and the dropped code points must agree: ADR-0039 links ADR-0022 for the refused code points, ADR-0022 cites ADR-0039 by plain-text ID"
    - "The bullet Where the key lives in ADR-0039 says only that the course-name tag value comes from normalizeCourseName, and links ADR-0023 (D-21) for the event shape and ADR-0026 for the criteria"
    - "The latin-script allowlist entry for the Greek sigma forms names ADR-0039 instead of ADR-0022, with the same five code points and nothing else changed, and the latin-script step passes"
    - "`checkAdrs` reports nothing but the sibling gaps ADR-0036 to ADR-0038; spotlessCheck, both architecture suites, the shape check of ADR-0039 and the full scripts/lint.sh pass"
    - "The SUMMARY answers the three ADR-0029 review questions for both ADRs and lists every file outside the record class that cites ADR-0022, marking the citations of D-13; no code, test, event-model page or other document changes"
    - "The todo is in .planning/todos/completed/ with an Outcome note and gone from .planning/todos/pending/"
  artifacts:
    - path: "docs/adr/0039-one-normalisation-for-course-names.md"
      provides: "The course-name normalisation (D-13): the uniqueness key, normalizeCourseName, its order, the drop, the Unicode-version check, no hash, no ICU4J"
      contains: "# ADR-0039: One normalisation decides when two course names are the same"
    - path: "docs/adr/0022-valid-by-construction-command-values.md"
      provides: "Valid-by-construction command values (D-14, D-15) and the refused code points"
      contains: "# ADR-0022: Command input is valid by construction"
    - path: "governance/latin-script-allowlist.txt"
      provides: "The Greek sigma code points allowed in the ADR that now quotes them"
      contains: "docs/adr/0039-one-normalisation-for-course-names.md U+0391 U+03A3 U+03B1 U+03C2 U+03C3"
    - path: ".planning/quick/261216-dod-make-adr-0022-follow-adr-0029-todo-planning-todos-pending-20/261216-dod-SUMMARY.md"
      provides: "Decisions, move map, ADR-0029 review, citations of ADR-0022, notes for the orchestrator, verification"
      contains: "## Citations of ADR-0022"
  key_links:
    - from: "docs/adr/0039-one-normalisation-for-course-names.md"
      to: "docs/adr/0022-valid-by-construction-command-values.md"
      via: "a Markdown link where the drop uses the code points that the value types refuse, and where the In this project text says the key is built from a valid CourseName"
    - from: "docs/adr/0039-one-normalisation-for-course-names.md"
      to: "docs/adr/0023-event-catalogue-and-versioning.md"
      via: "a Markdown link with D-21 in the bullet Where the key lives, for the event that carries the key"
    - from: "docs/adr/0039-one-normalisation-for-course-names.md"
      to: "docs/adr/0026-one-narrow-decision-model-per-slice.md"
      via: "a Markdown link in the bullet Where the key lives, for the create-course criteria that read the key"
    - from: "governance/latin-script-allowlist.txt"
      to: "docs/adr/0039-one-normalisation-for-course-names.md"
      via: "the entry path of the five Greek code points of the bullet No ICU4J"
---

<objective>
Make ADR-0022 follow ADR-0029 (todo `.planning/todos/pending/2026-12-14-make-adr-0022-follow-adr-0029.md`). The todo
finds two decisions in ADR-0022 that change for different reasons: input validity (D-14, D-15), which changes when the
BFF finds that 400 is not enough, and the course-name uniqueness key (D-13), which changes when a real name needs two
spellings to count as one. Move D-13 into the new ADR-0039, stated once in its current form, and keep D-14 and D-15 in
ADR-0022. Cut the bullet Where the key lives to the D-13 fact and cite its owners. Apply the review question of ADR-0029
to both ADRs, list every citation of ADR-0022 in the SUMMARY, and close the todo.

Decisions that bind this plan (the planner's, reported to the orchestrator in the return):

- D-A (scenario and template): the subsection Coming from aggregates of ADR-0022 tells the race of two administrators
  over one course name and ends on what "the same name" means. That is the D-13 story, so it moves verbatim into ADR-0039
  with the heading In this project after it. ADR-0022 keeps neither heading: docs/templates/adr.md leaves the subsection
  out when an aggregate design would decide the same way, and an aggregate design also validates its input by
  construction.
- D-B (who owns the refused code points): the kernel set of code points that the value types refuse (format characters,
  the other default-ignorable code points written out from Unicode 16.0, unassigned code points, lone surrogates) stays
  in ADR-0022 with its reasons (blank-looking valid names, PRECIS), because `StudentName` refuses the same set and has no
  key. ADR-0039 owns the drop of that set before the first NFKC, the agreement of the two, and what the key needs when the
  Unicode version of the JDK changes. ADR-0039 links ADR-0022 where it uses the set; ADR-0022 cites ADR-0039 by
  plain-text ID, a reason citation under rule 4 of ADR-0029, so no link points back to a user (question 3).
- D-C (the governed allowlist): the bullet No ICU4J quotes five Greek letters (U+0391, U+03A3, U+03B1, U+03C2, U+03C3),
  allowed in ADR-0022 by an entry of `governance/latin-script-allowlist.txt`. The latin-script step of `scripts/lint.sh`
  fails on those letters in a file the list does not name and on an entry whose file no longer holds its code points, so
  the move cannot pass the Lint gate without the entry. The entry moves with the text: its path and its reason line name
  ADR-0039, its code points stay the same, and nothing else in the file changes. The item forbids edits of code and other
  documents; this governance entry is neither, and it is the one edit outside the two ADRs that the move requires. The
  path is governed (`governance/**`): the merge hook asks the author once, and the batch pull request needs the label
  `governance-approved`.
- D-D (confirmation of ADR-0039): its `CreateCourseTest` bullet keeps what confirms D-13 (a spelling that differs only in
  case and white space is taken, full-width letters are the same name, the created event is tagged with its normalised
  name) and drops the rule precedence (D-16) and the creation outside the boundary (the criteria of ADR-0026), for the
  same reason the item cuts the bullet Where the key lives: they confirm rules another artifact owns.
- D-E (history): ADR-0039 is new and carries no history; the dated reasons stay inside its bullets as they are today.
  ADR-0022 drops the update entries of 2026-11-30 and 2026-12-01 about the scenario subsection and the entry of the debug
  session course-name-not-idempotent, because their content leaves with D-13 and git keeps the history. It keeps the
  entry of the debug session course-name-ignorables cut to its value-type part, and adds one update note on the split.

`checkAdrs` and this item's worktree: the sibling items of this batch create ADR-0036, ADR-0037 and ADR-0038, which this
worktree does not hold, so `checkAdrs` reports exactly those three gaps here. The gates accept those three report lines
and nothing else. The merged batch has 0001 to 0039 without a gap; the orchestrator runs `checkAdrs` after the merge.

Purpose: one ADR, one reason to change (ADR-0029 rule 1), and one owner per rule (rule 2), so that a change of the
uniqueness key no longer amends the ADR of input validation, and the reverse.

Output: ADR-0039, a narrowed ADR-0022, the moved allowlist entry, the todo in `completed/` with an Outcome note, and the
SUMMARY.
</objective>

<planner_contributions>
- API Coverage Decision Checkpoint: detector run on the item description, `{"detected":false}` (exit 1, a real
  negative). The item moves documentation and integrates no external API or SDK. No coverage matrix.
- Assumption-Delta Architecture Checkpoint: `assumption-delta scan 261216-dod` returned
  `{"skipped":true,"reason":"phase_unresolved"}`, because a quick-batch item has no ROADMAP phase section. Not raised.
- Schema Push Detection Gate: no ORM schema file is in scope. Skipped.
- Security: the threat model below uses ASVS level 1 and blocks on `high`; no threat is left open at `high`.
</planner_contributions>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-14-make-adr-0022-follow-adr-0029.md
@docs/adr/0022-valid-by-construction-command-values.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md
@governance/latin-script-allowlist.txt
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Base commit of the plan: 639cfc95 (the batch base). Line numbers below refer to ADR-0022 at that commit.

Files and titles, fixed so that `files_modified` and the gates hold:

- ADR-0039: `docs/adr/0039-one-normalisation-for-course-names.md`, title
  `# ADR-0039: One normalisation decides when two course names are the same`.
- ADR-0022 keeps its file name; its title becomes `# ADR-0022: Command input is valid by construction`.

Letters outside the Latin script: the latin-script step reads every tracked file, `.planning/` included. Write the five
Greek letters only where they move verbatim (the bullet No ICU4J of ADR-0039). Everywhere else, the SUMMARY and the
todo included, name them by code point (`U+03C2`).

Move map (source in ADR-0022 at 639cfc95, destination, form). "O" is ADR-0022, "N" is ADR-0039.

- Front matter, lines 1-5. O: date the day of execution, decision-makers
  `["repository author (decisions D-14 and D-15 of phase 03)"]`. N: status "accepted", date the day of execution,
  decision-makers one quoted string that names the repository author, decision D-13 of phase 03, and the move from
  ADR-0022 by quick task 261216-dod on that day.
- Title, line 7: the two titles above.
- Context, lines 11-38 (the subsection Coming from aggregates with its heading): N, verbatim, as the first part of its
  Context (D-A). O keeps no subsection and no heading In this project.
- Line 40 (heading In this project): N, after the subsection.
- Lines 42-43 (the two questions): split. O opens its Context with the first question (where invalid input is stopped),
  N's In this project with the second (what makes two course names the same name), each one sentence made from the
  source sentence.
- Lines 45-47, up to "can reach an event.": O, verbatim.
- Lines 47-50, from "Uniqueness of the course name (COURSE-02)" to "ever created.": N, verbatim, followed by one sentence
  that the key is built from a valid `CourseName`, with a Markdown link to ADR-0022.
- Decision Drivers, lines 54-55: O. Lines 56-59: N, verbatim, as its whole Decision Drivers section.
- Considered Options, lines 63-66: O, verbatim. Lines 67-71: N, with the prefix "For the uniqueness key: " removed and
  the next letter capitalised.
- Chosen-option sentence, lines 75-77: split. O: `Chosen option: "valid-by-construction value types", because they keep
  input errors out of the domain.` N: `Chosen option: "one kernel function with NFKC, `Locale.ROOT` lower case, NFKC
  again, white space collapse and trim", because it keeps the definition of uniqueness in one place, with no
  dependency.`
- Line 79-83, Validation is not rejection (D-14): O, verbatim. Lines 84-89, The bounds (D-15): O, verbatim; its "(see
  below)" keeps pointing at the bullet on default-ignorable code points that stays in O.
- Lines 90-93, One normalisation (D-13): N, verbatim.
- Lines 94-97, Where the key lives: N, cut to one or two sentences: the value of the `course-name` tag is the key that
  `normalizeCourseName` produces; [ADR-0023](0023-event-catalogue-and-versioning.md) (D-21) owns the event that carries
  it, and [ADR-0026](0026-one-narrow-decision-model-per-slice.md) the criteria of the create-course decision that read
  it. No field list, no reason for the event shape, no description of the criteria.
- Lines 98-101, The collapse comes before the trim, and lines 102-110, Lower casing sits between two NFKC passes: N,
  verbatim.
- Lines 111-116, Invisible characters are refused and dropped: split (D-B).
  - O, bullet `**Invisible characters are refused.**`: `trim` does not treat a format character as white space, so a
    name of one zero-width space was valid and blank; the value types refuse a format character like a control
    character; one sentence that `normalizeCourseName` drops the same code points, so the validity rule and the
    uniqueness key agree, citing ADR-0039 by plain-text ID.
  - N, bullet `**Invisible characters are dropped first.**` (opens with the reason): the white space collapse and NFKC
    keep a format character, so the source's zero-width example name was a different course name from `Math` that no
    reader can tell apart; `normalizeCourseName` drops the code points that the value types refuse as invisible,
    unassigned or malformed (Markdown link to ADR-0022) before the first NFKC, because after NFKC a mark could compose
    with the letter before it and break idempotence; the sentence "so the validity rule and the uniqueness key agree";
    "The drop was added before any value was persisted."
- Lines 117-141, Invisible means default-ignorable, and unassigned code points count too: split (D-B).
  - O keeps the label and: a format character is not the only code point that renders as nothing; the list of the
    default-ignorable code points outside `Cf`; that they passed the validity rule, so a name of one U+3164 was valid
    and looked blank; the one kernel predicate and what it holds (format characters, other default-ignorable code
    points, unassigned code points including those Unicode never assigns such as U+FFFF, lone surrogates); both value
    types refuse it next to the control characters; PRECIS (RFC 8264) disallows default-ignorable and unassigned code
    points in a free-form string, and private use code points stay valid here (known limits under Consequences); the
    written-out list from the data of Unicode 16.0, the version of JDK 25; no stability guarantee (Unicode 14.0 added a
    Mongolian free variation selector), so `IgnorableCodePointsTest` fails as soon as the JDK implements another
    Unicode version, and its message asks for the list to be derived again; "A review found the gap, and it was closed
    before any value was persisted."
  - N, into `**Invisible characters are dropped first.**`: `Math` followed by U+FE0F was a second spelling of `Math`;
    the drop happens before the first NFKC, where the format characters are dropped, because an ignorable code point
    between a letter and a mark, or between two letters of a Hangul syllable, blocks their composition, so dropping it
    after NFKC would leave text that is not NFKC; this follows the `NFKC_Casefold` mapping of Unicode in removing
    default-ignorable code points from a comparison form.
  - N, new bullet `**The key and the Unicode version of the JDK.**`: because a valid name holds no unassigned code point
    (ADR-0022), a JDK upgrade cannot change a valid key by assigning a code point the key holds, as Unicode promises
    nothing about an unassigned code point; Unicode keeps the NFKC form of an assigned character stable but not its
    lower-case mapping (U+023A, assigned in Unicode 4.1, got one in Unicode 5.0); so before the JDK moves to another
    Unicode version, the lower-case mappings and the NFKC forms of the characters assigned before are checked for
    changes, a change needs a migration of the keys, and the failure of `IgnorableCodePointsTest` on another Unicode
    version asks for these checks.
- Lines 142-144, No hash, and lines 145-150, No ICU4J: N, verbatim (the latter holds the five Greek letters, D-C).
- Consequences: lines 154-155 and 162-182: O, verbatim. Lines 156, 157, 158-160 and 161: N, verbatim.
- Confirmation, lines 186-203: split. O: `CourseNameTest` pins the type (the bounds of 1 and 100 code points, the refusal
  of control and format characters including a name of one invisible character, the refusal of the first and the last
  code point of every default-ignorable range outside `Cf`, of unassigned code points and of lone surrogates, the
  assigned code points next to each range staying valid, an emoji with a variation selector, the blank-looking
  characters of the known limit); `StudentNameTest`; `IgnorableCodePointsTest` (the Unicode version, the samples
  against the Unicode data of the JDK, and that the kernel refuses exactly the code points the samples refuse);
  `CapacityTest`; `JsonRoundTripTest`. N: `CourseNameTest` pins the function (every example of lines 186-191, the
  idempotence and invariance properties, the dropping of the format characters, of the first and the last code point of
  every default-ignorable range outside `Cf`, of unassigned code points and of lone surrogates, an ignorable code point
  before a mark or a Hangul vowel, and over every code point that a name refuses a code point exactly when the function
  drops it); `IgnorableCodePointsTest` (that the kernel drops every refused code point but the control characters).
- Confirmation, lines 204-206, `CreateCourseTest`: N, its D-13 part only (D-D). Line 207, `EventTagsTest`: N, verbatim.
- Pros and Cons, lines 211-225: O, verbatim. Lines 227-240: N, verbatim.
- More Information, line 244: O `- Decisions D-14 and D-15 of phase 3.`; N `- Decision D-13 of phase 3. The tag limits
  probe of 2026-11-26 is in the research record of the phase.`
- Line 245 (ADR-0007, the Jackson wiring): O, verbatim.
- Lines 246-247 (revisit): split. O: revisit when the BFF of Phase 5 shows that 400 is not enough to explain a refused
  value. N: revisit when a real course name exposes two spellings that must be one name (extend the function and
  migrate).
- Lines 248-258 (updates of 2026-11-30, 2026-12-01 plan 03-30, and the debug session course-name-not-idempotent):
  dropped (D-E).
- Lines 259-265 (debug session course-name-ignorables): O, cut to its value-type part (the widened set of refused code
  points, the messages of the value types, the private use known limit, the Unicode version pinned to exactly 16.0);
  its parts on the drop, on the persisted keys and on the stability claim are dropped, because ADR-0039 states them as
  current rules.
- New, O: last More Information bullet, `The update of <day> (quick task 261216-dod) changed no decision. It moved the
  course-name normalisation (D-13) ... to ADR-0039 ...` naming what moved (the scenario subsection, the uniqueness key,
  its options, consequences and confirmation, the tag limits probe and its revisit criterion) and why (ADR-0029, each
  ADR one reason to change). Plain-text IDs only.
- New, N: last More Information bullet, one sentence that this ADR supersedes the course-name normalisation (D-13) of
  ADR-0022, moved on the day of execution by quick task 261216-dod so that each ADR has one reason to change
  (ADR-0029).
</context>

<tasks>

<!-- planner-discipline-allow: D-13 -->
<!-- planner-discipline-allow: ADR-0039 -->
<!-- planner-discipline-allow: docs/adr/0039-one-normalisation-for-course-names.md U+0391 U+03A3 U+03B1 U+03C2 U+03C3 -->
<!-- planner-discipline-allow: 0022 -->

<task type="tracer">
  <name>Task 1: Move the course-name normalisation into ADR-0039, narrow ADR-0022 and move the allowlist entry</name>
  <files>docs/adr/0039-one-normalisation-for-course-names.md, docs/adr/0022-valid-by-construction-command-values.md, governance/latin-script-allowlist.txt</files>
  <read_first>
    - docs/templates/adr.md (every section; the rules of the subsection Coming from aggregates)
    - docs/adr/0022-valid-by-construction-command-values.md at 639cfc95, whole
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, sections The four rules, Choosing the
      direction of a link and Confirmation
    - governance/latin-script-allowlist.txt, the header and the last entry
    - .claude/skills/writing-for-readers/SKILL.md (Before drafting, The pattern, Check before showing a draft)
  </read_first>
  <action>
Prove the split end to end in one commit, per D-A to D-E and the move map of the context: ADR-0039 is complete, ADR-0022
holds only D-14 and D-15, and the latin-script step accepts the Greek letters in their new file.

1. Create ADR-0039 from docs/templates/adr.md with the template comment deleted, section by section from the move map:
   front matter, title, Context (the moved subsection verbatim, then In this project), Decision Drivers, Considered
   Options, Decision Outcome (chosen-option sentence, then the bullets in this order: One normalisation (D-13), Where the
   key lives, The collapse comes before the trim, Lower casing sits between two NFKC passes, Invisible characters are
   dropped first, The key and the Unicode version of the JDK, No hash, No ICU4J), Consequences, Confirmation, Pros and
   Cons of the Options, More Information. Copy every unit marked verbatim byte for byte, the Greek letters included.
   Write the three split bullets and the In this project text yourself: reuse the source sentences where they are
   current, state each fact once, and name no document, skill or template that applies the rule. Its only Markdown links
   go to ADR-0022, ADR-0023 and ADR-0026.
2. Narrow ADR-0022 per the move map without rewording a kept unit: new title and front matter, the Context of two short
   paragraphs, the two kept drivers, the three kept options, the chosen-option sentence, the D-14 and D-15 bullets
   verbatim, the two split bullets on invisible code points (the agreement sentence cites ADR-0039 as a plain-text ID,
   never as a Markdown link), the kept consequences verbatim, the type part of Confirmation, the three kept Pros and Cons
   subsections verbatim, and More Information with the D-14/D-15 line, the ADR-0007 line, the BFF revisit criterion,
   the cut course-name-ignorables entry and the update note. Its only Markdown link stays the one to ADR-0007.
3. In governance/latin-script-allowlist.txt change exactly two lines (D-C): the reason line becomes
   `# ADR-0039 quotes the Greek sigma forms to show that lower casing is not case folding.` and the entry becomes
   `docs/adr/0039-one-normalisation-for-course-names.md U+0391 U+03A3 U+03B1 U+03C2 U+03C3`. Use the Edit tool, not a
   shell write. Change nothing else in the file.
4. Apply writing-for-readers to the texts you wrote (the In this project paragraph of ADR-0039, the Context of ADR-0022
   and the five split bullets): run its check before showing a draft and fix every no.
5. Stage the three files with `git add` (the latin-script step accepts an allowlist path only when it is tracked), run
   `mise x -- ./gradlew spotlessApply --console=plain` if `spotlessCheck` reports a Markdown difference and stage again,
   then run the verify command. Commit the three files:
   `docs(adr): split the course-name normalisation out of ADR-0022 into ADR-0039`.
  </action>
  <verify>
    <automated>O=docs/adr/0022-valid-by-construction-command-values.md; N=docs/adr/0039-one-normalisation-for-course-names.md; L=governance/latin-script-allowlist.txt; B=639cfc95; c() { sed '/<!--/,/-->/d' "$2" | tr '\n' ' ' | tr -s ' ' | grep -o -F -- "$1" | wc -l | tr -d ' '; }; g() { perl -CSD -ne '$n++ while /\x{'"$1"'}/g; END { print $n+0 }' "$2"; }; b() { awk -v L="$1" 'index($0, "- **" L) == 1 { f = 1; print; next } f && /^- |^$|^#/ { f = 0 } f'; }; s() { awk -v H="$1" '$0 == H { f = 1; print; next } f && /^#/ { f = 0 } f'; }; sec() { awk -v A="$1" -v Z="$2" '$0 == A { f = 1 } $0 == Z { f = 0 } f'; }; fm() { awk 'NR == 1 { next } /^---$/ { exit } 1' "$1"; }; D=$(date +%F); m=0; B0=$(git show "$B:$O") && BL=$(git show "$B:$L") && test -f "$N" && git ls-files --error-unmatch "$N" >/dev/null && test "$(grep -c -x '# ADR-0039: One normalisation decides when two course names are the same' "$N")" -ge 1 && test "$(grep -c -x '# ADR-0022: Command input is valid by construction' "$O")" -ge 1 && test "$(fm "$N" | grep -c -x 'status: "accepted"')" -ge 1 && test "$(fm "$N" | grep -c -x "date: \"$D\"")" -ge 1 && test "$(fm "$O" | grep -c -x "date: \"$D\"")" -ge 1 && test "$(fm "$N" | grep -c -e 'D-13')" -ge 1 && test "$(fm "$O" | grep -c -e 'D-13')" -eq 0 && for l in 'Two administrators open the course form' 'NFKC' 'ICU4J' 'STRASSE' '70 019 bytes' 'U+023A' 'U+A7F2' 'U+0085' 'u200Bth' 'A hash as the tag value' 'tag limits probe' 'EventTagsTest' 'CreateCourseTest' 'Locale.ROOT' 'idempoten' 'Turkish' 'COURSE-02' 'normalizedName' 'readable in the explorer' 'Chosen options:' 'plan 03-26' 'plan 03-30' 'course-name-not-idempotent' 'when a real course name exposes two spellings that must be one name' 'records the key its uniqueness was checked with' 'restricted to course creations' 'the ID rule wins over the name rule' 'outside the boundary' '### Coming from aggregates' '### In this project' '](0039-'; do test "$(c "$l" "$O")" -eq 0 || { echo "still in ADR-0022: $l"; m=1; }; done && for l in 'A course name that is empty, far too long or full of control characters is not a business rejection' 'Default_Ignorable_Code_Point' 'RFC 8264' 'U+3164' 'U+FFFF' 'CapacityTest' 'JsonRoundTripTest' 'StudentNameTest' 'IgnorableCodePointsTest' 'CourseNameTest' 'MAX_COURSES_PER_STUDENT' 'U+2800' 'U+E000' 'zero-width joiner' 'when the BFF of Phase 5 shows that 400 is not enough' 'Decisions D-14 and D-15 of phase 3' 'course-name-ignorables' 'quick task 261216-dod' 'Chosen option: "valid-by-construction value types"'; do test "$(c "$l" "$O")" -ge 1 || { echo "missing in ADR-0022: $l"; m=1; }; done && test "$(c 'ADR-0039' "$O")" -ge 2 && test "$(b 'Invisible characters are refused.' < "$O" | grep -c 'ADR-0039')" -ge 1 && test "$(b 'Invisible means default-ignorable, and unassigned code points count too.' < "$O" | grep -c 'RFC 8264')" -ge 1 && test "$(grep -o -E '\]\([^)#]+' "$O" | sort -u | tr '\n' ' ')" = '](0007-kotlin-ids-tags-and-serialization.md ' && for l in 'Two administrators open the course form' 'Uniqueness of the course name (COURSE-02) needs a single, precise definition of equality' 'Axon Server matches tag values exactly and case-sensitively' 'NFKC_Casefold' 'STRASSE' '70 019 bytes' 'U+023A' 'U+A7F2' 'U+0085' 'u200Bth' 'U+FE0F' 'Hangul' 'tag limits probe' 'EventTagsTest' 'CreateCourseTest' 'CourseNameTest' 'IgnorableCodePointsTest' 'Turkish' 'over every code point, that a name refuses a code point exactly when the function drops it' 'the validity rule and the uniqueness key agree' 'when a real course name exposes two spellings that must be one name' 'migration' 'quick task 261216-dod' 'Chosen option: "one kernel function with NFKC'; do test "$(c "$l" "$N")" -ge 1 || { echo "missing in ADR-0039: $l"; m=1; }; done && for l in 'records the key its uniqueness was checked with' 'restricted to course creations' 'the ID rule wins over the name rule' 'outside the boundary' 'CapacityTest' 'JsonRoundTripTest' 'StudentNameTest' 'MAX_COURSES_PER_STUDENT' 'The update of' 'plan 03-'; do test "$(c "$l" "$N")" -eq 0 || { echo "must not be in ADR-0039: $l"; m=1; }; done && test "$(grep -o -E '\]\([^)#]+' "$N" | sort -u | tr '\n' ' ')" = '](0022-valid-by-construction-command-values.md ](0023-event-catalogue-and-versioning.md ](0026-one-narrow-decision-model-per-slice.md ' && K=$(b 'Where the key lives.' < "$N" | tr '\n' ' ') && for l in 'normalizeCourseName' 'D-21' '](0023-event-catalogue-and-versioning.md)' '](0026-one-narrow-decision-model-per-slice.md)'; do printf '%s' "$K" | grep -q -F -- "$l" || { echo "missing in Where the key lives: $l"; m=1; }; done && ! printf '%s' "$K" | grep -q -e 'display' -e 'sources the events' && test "$(b 'Invisible characters are dropped first.' < "$N" | grep -c -F '](0022-valid-by-construction-command-values.md)')" -ge 1 && test "$(b 'The key and the Unicode version of the JDK.' < "$N" | grep -c -F 'U+023A')" -ge 1 && for p in 0391 03A3 03B1 03C2 03C3; do test "$(g "$p" "$O")" -eq 0 && test "$(g "$p" "$N")" -ge 1 || { echo "Greek U+$p not moved"; m=1; }; done && diff <(printf '%s\n' "$BL" | sed -e 's|^# ADR-0022 quotes the Greek sigma forms|# ADR-0039 quotes the Greek sigma forms|' -e 's|^docs/adr/0022-valid-by-construction-command-values[.]md U+|docs/adr/0039-one-normalisation-for-course-names.md U+|') "$L" && diff <(printf '%s\n' "$B0" | sec '## Decision Drivers' '## Considered Options' | awk '/^- (One function defines|The tag value stays readable|No heavy dependency|The persisted tag value)/ { s = 1; next } /^- |^$/ { s = 0 } !s') <(sec '## Decision Drivers' '## Considered Options' < "$O") && diff <(printf '%s\n' "$B0" | sec '## Considered Options' '## Decision Outcome' | awk '/^- For the uniqueness key:/ { s = 1; next } /^- |^$/ { s = 0 } !s') <(sec '## Considered Options' '## Decision Outcome' < "$O") && diff <(printf '%s\n' "$B0" | b 'Validation is not rejection (D-14).'; printf '%s\n' "$B0" | b 'The bounds (D-15).') <(b 'Validation is not rejection (D-14).' < "$O"; b 'The bounds (D-15).' < "$O") && diff <(printf '%s\n' "$B0" | sec '### Consequences' '### Confirmation' | awk '/^- (Good, because uniqueness has one|Good, because the tag value is readable|Bad, because the normalised name is persisted|Bad, because some spellings)/ { s = 1; next } /^- |^$/ { s = 0 } !s') <(sec '### Consequences' '### Confirmation' < "$O") && diff <(printf '%s\n' "$B0" | sec '## Pros and Cons of the Options' '## More Information' | awk '/^### (NFKC|ICU4J|A hash)/ { s = 1 } /^### (Valid-by|Rejection codes|Validation in)/ { s = 0 } !s') <(sec '## Pros and Cons of the Options' '## More Information' < "$O") && diff <(printf '%s\n' "$B0" | sec '### Coming from aggregates' '### In this project') <(sec '### Coming from aggregates' '### In this project' < "$N") && diff <(printf '%s\n' "$B0" | sec '## Decision Drivers' '## Considered Options' | awk '/^- (A decision checks|An invalid value cannot)/ { next } 1') <(sec '## Decision Drivers' '## Considered Options' < "$N") && for l in 'One normalisation (D-13).' 'The collapse comes before the trim.' 'Lower casing sits between two NFKC passes.' 'No hash.' 'No ICU4J.'; do diff <(printf '%s\n' "$B0" | b "$l") <(b "$l" < "$N") || { echo "bullet changed: $l"; m=1; }; done && for h in '### NFKC, `Locale.ROOT` lower case, NFKC, collapse and trim, as a readable tag (chosen)' '### ICU4J case folding' '### A hash as the tag value'; do diff <(printf '%s\n' "$B0" | s "$h") <(s "$h" < "$N") || { echo "subsection changed: $h"; m=1; }; done && test "$m" = 0 && bash scripts/adr/shape-check.sh "$N" && { rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain >/dev/null 2>&1; true; } && test -f build/reports/governance/adrs.txt && ! grep -v -x -E 'docs/adr: ADR-003[678] is missing; numbering runs from 0001 without gaps' build/reports/governance/adrs.txt | grep -q . && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles</automated>
    The gate runs in bash and in zsh; each literal loop sets a flag instead of ending the loop, so a failure in any item
    fails the gate (a plain `for ... || false; done` reports only its last item). Literals are counted in the flattened
    text, so Prettier's line wrapping does not matter. A planner dry run on a mock split passed it in both shells, and
    mutations of a moved literal, a verbatim bullet, a kept option, the allowlist (the old entry, an extra entry, an
    unchanged reason line), the cut bullet and the agreement citation each failed it. Baselines, measured at 639cfc95, in gate order:
    - ADR-0039 file, tracked: [HEAD=absent EXPECT==present @639cfc95]
    - ADR-0039 title line: [HEAD=error:2 EXPECT>=1 @639cfc95]
    - ADR-0022 title line: [HEAD=0 EXPECT>=1 @639cfc95]
    - ADR-0039 status and date lines: [HEAD=error:2 EXPECT>=1 @639cfc95]
    - today's date in the ADR-0022 front matter: [HEAD=0 EXPECT>=1 @639cfc95]
    - D-13 in the ADR-0039 front matter: [HEAD=error:2 EXPECT>=1 @639cfc95]
    - D-13 in the ADR-0022 front matter: [HEAD=1 EXPECT==0 @639cfc95]
    - each of the 30 moved literals in ADR-0022 (NFKC 35, Locale.ROOT 5, idempoten 7, ICU4J 3, Turkish 2, normalizedName 2, readable in the explorer 2, the others 1): [HEAD>=1 EXPECT==0 @639cfc95]
    - the Markdown link to ADR-0039 in ADR-0022: [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: a link from ADR-0022 back to ADR-0039, the user of its refused set]
    - each of the 19 kept literals in ADR-0022: [HEAD>=1 EXPECT>=1 @639cfc95], except `Decisions D-14 and D-15 of phase 3`, `quick task 261216-dod` and the new chosen-option sentence: [HEAD=0 EXPECT>=1 @639cfc95]
    - `ADR-0039` in ADR-0022: [HEAD=0 EXPECT>=2 @639cfc95]
    - `ADR-0039` in the bullet Invisible characters are refused: [HEAD=0 EXPECT>=1 @639cfc95]
    - `RFC 8264` in the kept bullet on default-ignorable code points: [HEAD=1 EXPECT>=1 @639cfc95 GUARD MUTATION: the PRECIS reason moved out of ADR-0022 with the drop]
    - link targets of ADR-0022 other than ADR-0007: [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: a new link out of ADR-0022]
    - each of the 24 literals in ADR-0039: [HEAD=error:2 EXPECT>=1 @639cfc95]
    - each of the 10 forbidden literals in ADR-0039: [HEAD=error:2 EXPECT==0 @639cfc95]
    - distinct link targets of ADR-0039, exactly ADR-0022, ADR-0023 and ADR-0026: [HEAD=error:2 EXPECT==3 @639cfc95]
    - the four required parts of Where the key lives in ADR-0039: [HEAD=0 EXPECT==4 @639cfc95]; the field list or the criteria text in it: [HEAD=present EXPECT==absent @639cfc95]
    - the ADR-0022 link in Invisible characters are dropped first: [HEAD=0 EXPECT>=1 @639cfc95]
    - U+023A in The key and the Unicode version of the JDK: [HEAD=0 EXPECT>=1 @639cfc95]
    - Greek U+0391, U+03A3, U+03B1, U+03C2, U+03C3 in ADR-0022, all five together (2, 1, 2, 3 and 4): [HEAD=12 EXPECT==0 @639cfc95]; each in ADR-0039: [HEAD=0 EXPECT>=1 @639cfc95]
    - diff lines of the allowlist against the base with exactly the reason line and the entry path renamed to ADR-0039: [HEAD=4 EXPECT==0 @639cfc95]
    - diff lines of the ADR-0022 drivers against the base minus the four moved: [HEAD=4 EXPECT==0 @639cfc95]
    - diff lines of the ADR-0022 options against the base minus the three moved: [HEAD=5 EXPECT==0 @639cfc95]
    - diff lines of the D-14 and D-15 bullets: [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: any edit of lines 79-89 of ADR-0022]
    - diff lines of the ADR-0022 consequences against the base minus the four moved: [HEAD=6 EXPECT==0 @639cfc95]
    - diff lines of the ADR-0022 Pros and Cons against the base minus the three moved: [HEAD=15 EXPECT==0 @639cfc95]
    - diff of the subsection Coming from aggregates in ADR-0039 against lines 11-38: [HEAD=error:2 EXPECT==0 @639cfc95]
    - diff of the ADR-0039 drivers against the four moved: [HEAD=error:2 EXPECT==0 @639cfc95]
    - diff of each of the five verbatim bullets and three Pros and Cons subsections in ADR-0039: [HEAD=error:2 EXPECT==0 @639cfc95]
    - exit status of `scripts/adr/shape-check.sh` on ADR-0039: [HEAD=error:2 EXPECT==0 @639cfc95]
    - `checkAdrs` report lines other than the sibling gaps 0036 to 0038: [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: a front-matter key outside the template, a title number other than 0039 or a missing required section in ADR-0039]
    - exit status of `spotlessCheck` and of the six lint steps: [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: a line that Prettier rewraps in ADR-0039, or Greek letters in a file the allowlist does not name]
  </verify>
  <done>ADR-0039 holds the whole of D-13 in its current form with the verbatim units unchanged, links only ADR-0022,
  ADR-0023 and ADR-0026, and passes the shape check; ADR-0022 holds only D-14, D-15 and the refused code points, cites
  ADR-0039 by plain-text ID, has no scenario subsection, and its kept units match 639cfc95; the allowlist entry names
  ADR-0039 with the same code points; `checkAdrs` reports only the sibling gaps; spotlessCheck and the lint steps pass;
  one commit holds the three files.</done>
</task>

<task type="auto">
  <name>Task 2: Apply the ADR-0029 review question, list every citation of ADR-0022, close the todo and verify</name>
  <files>.planning/quick/261216-dod-make-adr-0022-follow-adr-0029-todo-planning-todos-pending-20/261216-dod-SUMMARY.md, .planning/todos/completed/2026-12-14-make-adr-0022-follow-adr-0029.md, docs/adr/0039-one-normalisation-for-course-names.md, docs/adr/0022-valid-by-construction-command-values.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation (the three questions)
    - the two ADRs as committed by Task 1
    - .planning/todos/pending/2026-12-14-make-adr-0022-follow-adr-0029.md, whole, and
      .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md for the form of an Outcome note
    - .planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md for
      the form of the SUMMARY sections
  </read_first>
  <action>
Close the item: the review, the citation list, the todo and the full verification.

1. Answer the three yes-or-no questions of ADR-0029's Confirmation for ADR-0022 and ADR-0039, each with its one-sentence
   purpose first. A "no" that this item can fix inside the two ADRs without rewording a unit kept verbatim is fixed there,
   with a new commit, and Task 1's verify command must still pass afterwards. A "no" that needs another file is reported
   as a finding with a one-line proposal. Points to check: the scenario subsection of ADR-0039 retells the create-course
   race in plain words because the template requires it to read on its own, and is not a copy of the criteria of
   ADR-0026; `docs/event-model/create-course.md` restates the order of the normalisation (an event-model page, a
   record); the agreement sentence of ADR-0022 is a citation and not a second statement of the drop.
2. Build the citation list with
   `git grep -n -F -e 'ADR-0022' -e '0022-valid-by-construction' -- ':!docs/adr/0022-valid-by-construction-command-values.md'`.
   For every hit outside the planning history and `docs/upstream/` (the code and test comments, the codebase map,
   `.claude/CLAUDE.md`, `.planning/ROADMAP.md`, `.planning/STATE.md`, the other ADRs, the event-model pages, the
   allowlist as it was at 639cfc95), write one row: `file:line`, the rule the line cites, where that rule lives now
   ("ADR-0039" for D-13, the normalisation, its limits and the scenario subsection; "stays in ADR-0022" for D-14, D-15
   and the refused code points; "both" for a line that names both halves, such as the old title in a link text), and
   the pending todo that repoints it, or "none". Mark a governed path (`governance/governed-paths.txt`) with G and a
   line inside the generated sections of `.claude/CLAUDE.md` with GEN and its source line. For the planning history,
   write one line per class with the count of files and hit lines and why they stay (links out of a record are reason
   citations, ADR-0029 rule 4). Name the pending todo
   `.planning/todos/pending/2026-12-15-test-or-bound-the-nfkc-course-name-length-on-axon-server.md` separately: it says
   a bound on the normalised name amends ADR-0022, and that key now lives in ADR-0039.
3. Write the SUMMARY with `status: complete` in its front matter and the sections of the output block, and leave it
   uncommitted: the batch orchestrator commits it at completion. In Decisions, state D-A to D-E as executed. In Move
   map, one row per source unit of the move map in the plan context, every bold label of the base Decision Outcome
   among them, with its destination and whether it moved verbatim, was split, was cut or was dropped, and why. In Notes
   for the orchestrator: the sibling gaps of `checkAdrs`; the governed allowlist edit, which needs the label
   `governance-approved` on the batch pull request and the author's answer to the merge hook; the citations that no
   pending todo covers. Name the Greek letters only by code point.
4. Move the todo with `git mv .planning/todos/pending/2026-12-14-make-adr-0022-follow-adr-0029.md
   .planning/todos/completed/2026-12-14-make-adr-0022-follow-adr-0029.md` and append `## Outcome`: the day and quick
   task 261216-dod; what moved to ADR-0039 and what ADR-0022 keeps; the cut of Where the key lives; the allowlist entry
   that moved with the text; the findings of step 1; that the SUMMARY lists every citation of ADR-0022. Commit the move
   with plain git (the removal staged by `git mv`), not `gsd-tools query commit`, which can drop a file deletion
   (UP-0033): `docs: close the todo that makes ADR-0022 follow ADR-0029`. Do not edit `.planning/STATE.md`; the batch
   completion updates it. Do not run Prettier with write on `.planning/` files.
5. Run the verify command and record every command with its result in the SUMMARY section Verification. No Kotlin or
   Gradle file changes, so Qodana does not run.
  </action>
  <verify>
    <automated>S=.planning/quick/261216-dod-make-adr-0022-follow-adr-0029-todo-planning-todos-pending-20/261216-dod-SUMMARY.md; T=.planning/todos/completed/2026-12-14-make-adr-0022-follow-adr-0029.md; P=.planning/todos/pending/2026-12-14-make-adr-0022-follow-adr-0029.md; O=docs/adr/0022-valid-by-construction-command-values.md; N=docs/adr/0039-one-normalisation-for-course-names.md; L=governance/latin-script-allowlist.txt; m=0; x() { perl -CSD -ne '$n++ if /[^\p{Latin}\p{Common}\p{Inherited}\P{L}]/; END { print $n+0 }' "$1"; }; B0=$(git show 639cfc95:"$O") && G=$(git grep -l -F -e 'ADR-0022' -e '0022-valid-by-construction' -- ':!docs/adr/0022-valid-by-construction-command-values.md' ':!docs/upstream' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos' ':!.planning/debug' ':!.planning/notes' ':!.planning/spikes' ':!.planning/seeds' ':!.planning/research' ':!.planning/RETROSPECTIVE.md' ':!.planning/*-MILESTONE-AUDIT.md' ':!.planning/knowledge-reconciliation.md' ':!.planning/REQUIREMENTS.md') && test -f "$S" && for h in '## Decisions' '## Move map' '## ADR-0029 review' '## Citations of ADR-0022' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$h" "$S" || { echo "missing section: $h"; m=1; }; done && for l in '**ADR-0022.**' '**ADR-0039.**' "$L" '2026-12-15-test-or-bound-the-nfkc-course-name-length-on-axon-server' 'checkAdrs' 'governance-approved'; do grep -q -F -- "$l" "$S" || { echo "missing in SUMMARY: $l"; m=1; }; done && test "$(printf '%s\n' "$B0" | grep -o -E '^- \*\*[^*]+\*\*' | sed -E 's/^- \*\*(.*)\.\*\*$/\1/' | while IFS= read -r l; do grep -q -F -- "$l" "$S" || echo "missing label: $l"; done | tee /dev/stderr | wc -l | tr -d ' ')" -eq 0 && test "$(printf '%s\n' "$G" | while IFS= read -r f; do grep -q -F -- "$f" "$S" || echo "missing citing file: $f"; done | tee /dev/stderr | wc -l | tr -d ' ')" -eq 0 && test ! -e "$P" && test "$(grep -c -x '## Outcome' "$T")" -ge 1 && grep -q -F 'ADR-0039' "$T" && grep -q -F '261216-dod' "$T" && test "$(x "$S")" -eq 0 && test "$(x "$T")" -eq 0 && test "$m" = 0 && BASE=$(git merge-base HEAD gsd/phase-4-adr-0029-owners-2) && CH=$(git diff --name-only --no-renames "$BASE"...HEAD) && test -z "$(printf '%s\n' "$CH" | grep -v -F '.planning/quick/261216-dod-' | grep -v -x -F -e "$O" -e "$N" -e "$L" -e "$P" -e "$T")" && ST=$(git status --porcelain) && test -z "$(printf '%s\n' "$ST" | grep -v -F '.planning/quick/261216-dod-')" && bash scripts/adr/shape-check.sh "$N" && { rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain >/dev/null 2>&1; true; } && test -f build/reports/governance/adrs.txt && ! grep -v -x -E 'docs/adr: ADR-003[678] is missing; numbering runs from 0001 without gaps' build/reports/governance/adrs.txt | grep -q . && mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh</automated>
    Baselines, measured at 639cfc95, in gate order (no SUMMARY exists there; after Task 1 the allowlist no longer cites
    ADR-0022 and ADR-0039 does, so 11 files must still be listed; if the batch runs on a branch other than
    gsd/phase-4-adr-0029-owners-2, set BASE to the start commit that the dispatch names):
    - SUMMARY sections present: [HEAD=0 EXPECT==6 @639cfc95]
    - the six required SUMMARY entries (two review labels, the allowlist path, the length todo, checkAdrs, governance-approved): [HEAD=error:2 EXPECT==6 @639cfc95]
    - bold labels of the base Decision Outcome missing from the SUMMARY: [HEAD=10 EXPECT==0 @639cfc95]
    - files outside the record class that cite ADR-0022, missing from the SUMMARY: [HEAD=11 EXPECT==0 @639cfc95]
    - the pending todo: [HEAD=present EXPECT==absent @639cfc95]
    - Outcome heading in the completed todo: [HEAD=error:2 EXPECT>=1 @639cfc95]
    - lines with a letter outside the Latin script in the SUMMARY and in the completed todo: [HEAD=error:2 EXPECT==0 @639cfc95]
    - changed paths outside the plan's scope since the dispatch base: [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: an edit of CourseNameTest.kt, docs/event-model/create-course.md or STATE.md]
    - uncommitted paths other than this item's quick directory, in the item's worktree: [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: an uncommitted edit outside the item directory, such as a staged but uncommitted ADR change]
    - exit status of the shape check of ADR-0039: [HEAD=error:2 EXPECT==0 @639cfc95]
    - exit status of `checkAdrs` with the sibling gaps only, spotlessCheck, both architecture suites and the full lint: [HEAD=0 EXPECT==0 @639cfc95 GUARD MUTATION: a broken link, a stale allowlist entry or a malformed ADR front matter]
  </verify>
  <done>The SUMMARY holds D-A to D-E, the move map with every bold label and every other unit, the ADR-0029 answers for
  both ADRs with every fixable "no" fixed and every other one reported with a proposal, the citation table covering
  every file outside the record class that cites ADR-0022 with the D-13 citations marked, the notes for the orchestrator
  and the Verification list; the todo is in `completed/` with its Outcome and gone from `pending/`; only the plan's files
  changed; the shape check, `checkAdrs` (sibling gaps only), spotlessCheck, both architecture suites and the full
  `scripts/lint.sh` pass on the final commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| author decisions to ADR text | D-13, D-14 and D-15 are rewritten into two ADRs; a lost or altered rule changes what binds the course name and every command value |
| governance allowlist to the Lint gate | The allowlist decides which letters outside the Latin script pass; a wrong entry can excuse text in another language |
| this item to the sibling items of batch 261216-do9 | The ADR numbering is shared: a gap fails `checkAdrs` until the siblings merge |
| documentation to the public repository | The ADRs and the SUMMARY become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-dod-01 | Tampering | ADR-0039 | medium | mitigate | Task 1 diffs the scenario subsection, the four drivers, five bullets and three Pros and Cons subsections byte for byte against 639cfc95 and gates 24 distinctive literals into ADR-0039; Task 2 gates every bold label of the base into the SUMMARY move map |
| T-261216-dod-02 | Tampering | ADR-0022 kept rules | medium | mitigate | The D-14 and D-15 bullets, and the drivers, options, consequences and Pros and Cons minus exactly the moved units, are diffed against 639cfc95; 19 kept literals are gated in |
| T-261216-dod-03 | Elevation of privilege | governance/latin-script-allowlist.txt | medium | mitigate | The diff against the base is exactly the reason line and the entry line, with the same five code points on the file that now holds them; the latin-script step rejects an unused or stale entry; the merge hook asks the author and the batch pull request needs `governance-approved` (D-C) |
| T-261216-dod-04 | Denial of service | `checkAdrs` on the merged batch | medium | mitigate | The gates accept only the report lines of the sibling gaps 0036 to 0038 and run the check fresh each time; the SUMMARY tells the orchestrator to run `checkAdrs` after the merge |
| T-261216-dod-05 | Repudiation | readers following an old citation | low | mitigate | ADR-0022 keeps its file name and gets a dated update note that names ADR-0039; the SUMMARY lists every citation of ADR-0022 with its new owner, the pending length todo included |
| T-261216-dod-06 | Elevation of privilege | documents outside the item | low | mitigate | The scope gate of Task 2 fails on any changed path outside the declared files and this item's directory; code, tests, event-model pages and the codebase map are only listed |
| T-261216-dod-07 | Information disclosure | public ADR text | low | accept | Every moved sentence is already public in ADR-0022; no secret, token or account detail is added |
| T-261216-dod-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; Spotless, Vale, typos, ripgrep and the lint tools come from the pinned `mise.lock` |
</threat_model>

<verification>
- The Task 1 gate passes on its commit; the Task 2 gate passes on the final commit, and Task 1's gate still passes after
  any Task 2 fix of the ADRs.
- Checks that read `docs/adr/`: `checkAdrs` (front matter, numbering, title and required sections; sibling gaps
  0036 to 0038 only), `spotlessCheck` (Prettier on Markdown), the lint steps `link-cycles` (ADRs are records, links into
  them count), `vale`, `typos`, `editorconfig`, `reuse` and `latin-script` (with the allowlist), both architecture suites
  (run for every change under `docs/adr/` by the verify-touched-modules skill), and `scripts/adr/shape-check.sh` for
  ADR-0039, the only ADR of the item with a scenario subsection.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- ADR-0039 decides the course-name normalisation (D-13) and ADR-0022 the valid-by-construction command values (D-14,
  D-15); each rule is written once, and the two cite each other where the refused and the dropped code points agree.
- The bullet Where the key lives states only the D-13 fact and cites ADR-0023 (D-21) and ADR-0026.
- The Greek sigma letters and their allowlist entry moved together; the latin-script step passes.
- The SUMMARY lists every citation of ADR-0022 with its new owner and answers the ADR-0029 review question for both
  ADRs.
- The todo is closed with an Outcome note; only the declared files changed; every gate passes.
</success_criteria>

<output>
Create `.planning/quick/261216-dod-make-adr-0022-follow-adr-0029-todo-planning-todos-pending-20/261216-dod-SUMMARY.md`
with the sections `## Decisions` (D-A to D-E), `## Move map` (columns: Source in ADR-0022 at 639cfc95, Destination,
Form), `## ADR-0029 review` (per ADR, under the labels `**ADR-0022.**` and `**ADR-0039.**`: purpose sentence, questions
1 to 3, findings), `## Citations of ADR-0022` (columns: File:line, Cited rule, Now in, Repointing todo; then one count
line per record class), `## Notes for the orchestrator` (the sibling gaps of `checkAdrs`, the governed allowlist edit
and the label `governance-approved`, the pending length todo, citations that no pending todo covers) and
`## Verification`. Leave the SUMMARY uncommitted for the batch orchestrator.
</output>
