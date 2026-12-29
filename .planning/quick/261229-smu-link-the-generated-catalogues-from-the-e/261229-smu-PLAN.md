---
phase: quick-261229-smu
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CreateCourse.kt
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/RegisterStudent.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyRejection.kt
  - docs/catalogues/rejection-codes.md
  - docs/event-model/create-course.md
  - docs/event-model/register-student.md
  - docs/event-model/subscribe-student.md
  - docs/event-model/unsubscribe-student.md
  - docs/event-model/overview.md
  - docs/templates/event-model-slice.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-20-link-the-generated-catalogues-from-the-event-model-pages.md
files_deleted:
  - .planning/todos/pending/2026-12-20-link-the-generated-catalogues-from-the-event-model-pages.md
autonomous: true
requirements: [DOC-05, TEST-15]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Each of the four slice pages links both generated catalogues, repeats none of their rows and lists no requirement tags of tests, and still tells its story with the codes its examples need"
    - "`EventModelPageArchitectureTest` passes on the four pages and the overview, and fails on a page without a catalogue link, with a code or requirement ID that no catalogue row has, with a repeated row, with a type that the backend neither declares nor imports, or with an alt text that lacks a frame of its diagram"
    - "A correct page is not rejected for the key of a tag or for a type of a library that the backend uses, and every failure says how the test read the name"
    - "The catalogue of rejection codes names the requirement of every business code, so the pages lose no fact with their tables"
    - "The template asks for the same form, cites ADR-0017 instead of its reasons and holds no history"
    - "Every relative link of the pages resolves"
    - "Qodana reports zero problems and every lint step passes on the committed tree"
    - "The todo lies in `completed` with its outcome, and unit G10 of the work plan is marked as done"
  artifacts:
    - path: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt"
      provides: "The three new rules with their planted cases"
      contains: "every page links the catalogues, names only their rows and repeats none"
    - path: "docs/templates/event-model-slice.md"
      provides: "The form of a page with links instead of copies"
      contains: "Rejection codes and business rules: the generated catalogues own"
    - path: "docs/catalogues/rejection-codes.md"
      provides: "The requirement of every business code"
      contains: "A course with this identity already exists (IDEM-02)."
  key_links:
    - from: "docs/event-model/subscribe-student.md"
      to: "docs/catalogues/rejection-codes.md"
      via: "a link to the page of the catalogue, without an anchor"
      pattern: "\\]\\(\\.\\./catalogues/rejection-codes\\.md\\)"
    - from: "docs/event-model/subscribe-student.md"
      to: "docs/catalogues/business-rules.md"
      via: "a link to the page of the catalogue, without an anchor"
      pattern: "\\]\\(\\.\\./catalogues/business-rules\\.md\\)"
    - from: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt"
      to: "docs/catalogues/rejection-codes.md"
      via: "the rule reads the rows of the committed page"
      pattern: "\\.\\./catalogues/rejection-codes\\.md"
---

<objective>
An Event Modeling page names what is its own, the slice and its story, and links the generated catalogues for the rest.
The template asks for that form, the four pages follow it, and `EventModelPageArchitectureTest` checks it.

Purpose: the pages copy the rejection codes and the test tags by hand, and nothing checks the copies (ADR-0029, question
2, audit item T-33). They have drifted already: every page says that `idempotency-key-reused` means "used for another
command", while the code also answers with it for another payload of the same command.
Output: three new rules with planted cases, four pages and the overview, the template, the requirement of four more
codes in the catalogue, and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.planning/todos/pending/2026-12-20-link-the-generated-catalogues-from-the-event-model-pages.md
@backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt
@docs/templates/event-model-slice.md
@.claude/skills/verify-before-commit/SKILL.md
</context>

<planning_decisions>

**Tried before it was written.** Planning applied every block below in a throwaway clone of main at d0aff450. The rules
on the catalogues and on the types failed on the old pages, and the rule on the alt texts failed on a planted wrong one.
On the new pages the architecture suite and the lint steps of Task 1 passed. Planning also renamed the event
`StudentUnsubscribed`, the code `course-full` and the requirement SUBS-07 in the sources and regenerated the catalogues:
the test named each of the three on every page that used it. The rest of the Gradle checks passed on an earlier version
of the blocks only. Qodana and the full lint did not run.

**Every Gradle command carries `--no-watch-fs`.** On the loaded machine Gradle missed an edit made right before a build
several times and answered with the result of the old files, twice with a green run that had to be red. Four rounds of
the same steps with the option were right every time.

**1. Which facts stay on a page.** The page keeps its story: the examples with the code each one ends in, the order of
the checks, the boundary and the requirements it enforces. The catalogues own what a code means, its command, its
requirement, the text of a requirement and the tests that prove it.
*Against it:* the table showed all codes at one glance. But the subscribe page has that list with its order in the
section Command, the other pages have one or two codes, and no test can compare a meaning written by hand.

**2. The catalogue gets the requirement of four codes first.** Six of the ten constants name theirs in the KDoc sentence
that the catalogue shows. `course-already-exists`, `course-name-taken`, `student-already-registered` and
`idempotency-key-reused` do not, so only the tables of the pages say it, and it would be lost with them.
*Against it:* a documentation task touches the contracts. Only four KDoc comments change, no code.

**3. A link names the page of a catalogue, without an anchor.** The todo asks for links to the rows. A Markdown table
row has no anchor, and an HTML anchor written by the generator would fail the `link-anchors` step, which reads headings
only. The headings of `business-rules.md` come from `REQUIREMENTS.md`, and the rules of one slice lie under several of
them. The reader finds the row by the command, the code or the ID, and the test keeps the codes and IDs right.
*Against it:* the reader has to search the page. Each catalogue has about a dozen rows, and the slice page names the
key.

**4. What the test checks.** The links exist. Every code, requirement ID and type that a page names exists. No table row
of a page opens with the key of a catalogue row. The alt text of a diagram names each of its frames, because it holds
the events without code spans. The test does not check meanings, numbers or wording, and it does not ask for every code
of a command, because the catalogue is complete anyway.

It has to guess what a name is. A code span in kebab case is a rejection code, unless it is a key of the tag registry:
the template asks for the boundary as tags, and `course-name` looks like a code. A code span in Pascal case is a type,
and the imports of the backend count as well, so `EventCriteria` passes. Whatever the backend imports exists, so this
lets no old name through. The failure messages say how a name is read, and the template tells the author.
*Against it:* three kinds of correct text still fail. `command-service` has to lose its code span. A word such as
UTF-16 has the form of a requirement ID; no page needs one today. And a page cannot name a type that does not exist yet,
so `CourseRenamed` of Phase 8 becomes "the event of a rename" on the subscribe page: nothing keeps a guessed name right.

**5. The test reads the committed catalogue pages, not the generator.** That is the text the reader opens, and
`CatalogueArchitectureTest` in the same suite fails on a stale page. Both directories are declared inputs of the suite
already.

**6. Two places beyond the list of the todo.** The section Checks of `overview.md` lists the rules of the test, so the
list would be wrong after this change. It now says what the test is for and leaves the list to the KDoc of the test. The
register page also loses its links to two integration tests that no example names: which tests prove STUD-01 is a fact
of the catalogue.

**Where the todo and the task description differ.** The description also speaks of a renamed event. The todo is silent
on events, and no generated catalogue holds them. The plan follows the todo for the links and adds the check of the
names, because it costs one pattern and contradicts nothing in the todo.

**Governed paths: none is touched**, so the pull request needs no `governance-approved` label.

**Other lanes.** The ADR-0007 lane may change the bullet Decisions of `register-student.md`, so leave that bullet alone.
Other lanes also mark their units in the work plan, so find unit G10 by its text.

**What the next units meet.** G11: the relative path that its todo cites at line 341 of the test moves to line 470.
G12: the page test imports nothing from the catalogue package, so it can move to `:backend-rules` as it is.
`.planning/codebase/ARCHITECTURE.md` describes the test in the paragraph Documentation coupling. It stays true, so this
hot file is not touched.

**Owners.** ADR-0029 owns the rule against copies and the review questions, ADR-0017 the diagrams, ADR-0021 the
idempotency key. The KDoc of `EventModelPageArchitectureTest` owns the list of what is checked, the template the form of
a page, and the `*Rejection` objects the codes.

**Review questions of ADR-0029** (1 one purpose, 2 each rule at one owner, 3 links to owners, 4 the name, 5 the place)

| Artifact | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|
| The four pages | The slice and its story | Now yes, the copies are gone | To both catalogues, ADRs and the tests of the examples | yes | Unchanged |
| The template | The form of a page | Now yes, it cites ADR-0017 and the KDoc of the page test | Same links as a page, no cycle | yes | Unchanged |
| The page test | Pages match the code | The patterns find names in a page; the formats stay with `RejectionCode` and `Requirements`, the tag keys with `Tags` | Reads the pages it checks | yes | Beside the other rules on the pages |
| `overview.md` | One timeline of all slices | Now yes, no copied list | Unchanged | yes | Unchanged |
| The four constants | Unchanged | The requirement stands at its code, as for the other six | Reason citations | yes | Unchanged |

**GSD detectors.** API coverage: does not fire, no external API is integrated. Assumption delta: skipped, a quick task
has no roadmap section; judged by hand, no identity or data model changes. Schema gate: does not fire, no ORM file.
Security: see `<threat_model>`.

</planning_decisions>

<reference_code>

### Block A. The catalogue rule in `EventModelPageArchitectureTest`

New bullet of the class KDoc, after the bullet "Every example of a page ends with a line `Test:`":

```text
 * - A page links the two generated catalogues, which own the rejection codes and the business rules. A code or a
 *   requirement ID that it names is a row there, so a renamed code or rule fails here, and no table of the page repeats
 *   a row. A code span in kebab case counts as a code, unless it is a key of the tag registry.
```

After the property `handledCommands`:

```kotlin
    /** The keys of the tag registry, because one such as `course-name` has the form of a rejection code. */
    private val tagKeys: Set<String> =
        BackendScopes.contracts().objects().single { it.name == "Tags" }.properties().mapNotNull { it.value }.toSet()
```

The rule, before the test `the kebab-case of a command class names its page`:

```kotlin
    @Test
    fun `every page links the catalogues, names only their rows and repeats none`() {
        val problems = handledCommands.associateWith { command ->
            val page = read("${kebabCase(command)}.md")
            CATALOGUE_KEYS.flatMap { [link, key] -> catalogueProblems(page, link, key, rowKeys(read(link)), tagKeys) }
        }

        withClue(
            "a page breaks the rule about the generated catalogues of docs/templates/event-model-slice.md; a code " +
                "span in kebab case is read as a rejection code, unless it is a tag key, and a word such as SUBS-05 " +
                "as a requirement ID",
        ) {
            problems.filterValues { it.isNotEmpty() }.shouldBeEmpty()
        }
    }
```

The planted cases, before the test `the frames of a diagram source are read with their type and name`:

```kotlin
    @Test
    fun `a missing catalogue link, a name without a row and a repeated row are reported`() {
        val [codes, code] = CATALOGUE_KEYS.entries.first()
        val [rules, rule] = CATALOGUE_KEYS.entries.last()
        val rows = rowKeys("| Code or ID    |\n| `course-full` |\n| `SUBS-05`     |")
        val page =
            "Rejected with `course-full` (SUBS-05, ADR-0024) for `course=<id>`: [codes]($codes), [rules]($rules)."
        fun codeProblems(page: String) = catalogueProblems(page, codes, code, rows, tagKeys)
        fun ruleProblems(page: String) = catalogueProblems(page, rules, rule, rows, tagKeys)

        rows shouldBe setOf("course-full", "SUBS-05")
        codeProblems(page).shouldBeEmpty()
        ruleProblems(page).shouldBeEmpty()
        codeProblems("$page The tag key is `course-name`.").shouldBeEmpty()
        codeProblems("Rejected with `course-full`.") shouldBe listOf("no link to $codes")
        codeProblems("$page Or `course-is-full`.") shouldBe listOf("`course-is-full` is no row of $codes")
        ruleProblems("$page It keeps SUBS-55.") shouldBe listOf("`SUBS-55` is no row of $rules")
        codeProblems("$page\n\n| `course-full` | No seat is left. |") shouldBe
            listOf("a table repeats the row `course-full` of $codes")
    }
```

In the companion object, after `FRAME`:

```kotlin
        val ROW_KEY = Regex("""^\|\s*`([^`]+)`\s*\|""", RegexOption.MULTILINE)

        /** The link of each generated catalogue, with the pattern of the names in a page that must be a row of it. */
        val CATALOGUE_KEYS: Map<String, Regex> =
            mapOf(
                "../catalogues/rejection-codes.md" to Regex("""`([a-z0-9]+(?:-[a-z0-9]+)+)`"""),
                "../catalogues/business-rules.md" to Regex("""\b([A-Z]+-[0-9]{2})\b"""),
            )
```

In the companion object, before the function `frames`:

```kotlin
        /** The code spans that open the table rows of [page]: the key of every row of a catalogue. */
        fun rowKeys(page: String): Set<String> = ROW_KEY.findAll(page).map { it.groupValues[1] }.toSet()

        /** What [page] gets wrong about the catalogue behind [link], which has the keys [rows]; [tags] are no codes. */
        fun catalogueProblems(
            page: String,
            link: String,
            key: Regex,
            rows: Set<String>,
            tags: Set<String>,
        ): List<String> {
            val unlinked = listOf("no link to $link").filterNot { "]($link" in page }
            val unknown =
                (key.findAll(page).map { it.groupValues[1] }.toSet() - rows - tags).map { "`$it` is no row of $link" }
            val repeated = rowKeys(page).intersect(rows).map { "a table repeats the row `$it` of $link" }
            return unlinked + unknown + repeated
        }
```

### Block B. The KDoc sentences of the four codes

| Constant | KDoc |
|---|---|
| `CreateCourseRejection.COURSE_ALREADY_EXISTS` | `/** A course with this identity already exists (IDEM-02). */` |
| `CreateCourseRejection.COURSE_NAME_TAKEN` | `/** Another course already holds this name after normalisation (COURSE-02). */` |
| `RegisterStudentRejection.STUDENT_ALREADY_REGISTERED` | `/** A student with this identity is already registered (STUD-01). */` |
| `IdempotencyRejection.IDEMPOTENCY_KEY_REUSED` | `/** The key was first used with a different command or a different payload (IDEM-01). */` |

### Block C. The four pages

The whole section Rejection codes of each page, with the command of the page in place of `SubscribeStudent`:

```markdown
## Rejection codes

The [catalogue of rejection codes](../catalogues/rejection-codes.md) lists the codes of `SubscribeStudent`, each with
its rule and the tests that prove it. The codes that it lists for every command apply as well.
```

On `create-course.md` the table also says which rule owns the order of the checks. The section Command takes that over
in its paragraph "Two rules guard the creation":

```markdown
Two rules guard the creation, and COURSE-02 fixes their order: an existing course ID is reported before a taken name, so
the same repeated command always yields the same code. A name is compared by its normalised form (ADR-0039), so "Event
Modeling", "event MODELING" and the same words written with full-width letters are one name.
```

In the section Related tests and decisions the bullet Tests keeps the existing links to these classes, joined by commas
and "and" and closed by a full stop, and loses every "tagged" part:

| Page | Classes |
|---|---|
| `create-course.md` | `CreateCourseTest` and `DecisionCaptureIntegrationTest` |
| `register-student.md` | `RegisterStudentTest` |
| `subscribe-student.md` | `SubscribeStudentTest`, `SubscribeRaceIntegrationTest`, `NarrowBoundariesIntegrationTest` and `OverloadIntegrationTest` |
| `unsubscribe-student.md` | `UnsubscribeStudentTest` and `NarrowBoundariesIntegrationTest` |

After it comes a new bullet, the same on every page:

```markdown
- Business rules: the [catalogue of business rules](../catalogues/business-rules.md) lists each rule with the tests that
  prove it.
```

On `unsubscribe-student.md` the paragraph "Student and course existence" below the table goes away with the table: the
section Command says the same. Its link moves there, and the paragraph is wrapped again:

```markdown
The decision has one rule: the pair of course and student holds a seat now, which means the last subscription event of
the pair is a subscription. It checks no existence. A pair whose student or course does not exist has no subscription
events either, so it falls under the same answer as a pair that never subscribed, `not-subscribed`, on purpose, so the
rule stays as narrow as it can be. The existence rules, `student-not-found` and `course-not-found`, belong to the
[subscribe slice](subscribe-student.md).
```

### Block D. The rules on types and alt texts in `EventModelPageArchitectureTest`

The first sentence of the class KDoc, and a new bullet after the one of Block A:

```text
 * Every command handler has an Event Modeling page, and every test, rejection code, requirement and type that a page
 * names exists (D-35, DOC-05, T-03-24).
```

```text
 * - The backend declares or imports every type that a page or the overview names, which is every code span in Pascal
 *   case, and every event of a diagram. The alt text of a diagram names each of its frames. A renamed event fails here.
```

After the property `tagKeys`:

```kotlin
    /** The pages of the slices and the overview, by the name that a page shares with its diagram files. */
    private val pages: List<String> = handledCommands.map(::kebabCase) + OVERVIEW
```

The rules after the one of Block A, and the planted cases after those of Block A:

```kotlin
    @Test
    fun `the backend declares or imports every type that a page names and every event of its diagram`() {
        val backend = ArchitectureScopes.backend()
        val known =
            backend.classesAndInterfacesAndObjects(includeNested = true).map { it.name } +
                backend.imports.map { it.name.substringAfterLast('.') }
        val unknown = pages.associateWith { namedTypes(read("$it.md"), read("$it.mmd")) - known }

        withClue(
            "a page or its diagram names a type that the backend neither declares nor imports, such as a renamed " +
                "event; a code span in Pascal case is read as a type",
        ) {
            unknown.filterValues { it.isNotEmpty() }.shouldBeEmpty()
        }
    }

    @Test
    fun `the alt text of every diagram names each of its frames`() {
        val unnamed = pages.associateWith { framesWithoutAltText(read("$it.md"), read("$it.mmd")) }

        withClue("the alt text of a diagram does not name a frame that the diagram shows, such as a renamed event") {
            unnamed.filterValues { it.isNotEmpty() }.shouldBeEmpty()
        }
    }
```

```kotlin
    @Test
    fun `the types that a page names are its code spans in Pascal case and the events of its diagram`() {
        val page = "`SeatTaken` follows `TakeSeat` with the tag `course=<id>`, see `seat-taken.mmd`, `NFKC` and Seat."

        namedTypes(page, "tf 01 cmd TakeSeat\ntf 02 evt SeatGone") shouldBe setOf("SeatTaken", "TakeSeat", "SeatGone")
    }

    @Test
    fun `a frame that the alt text of the diagram does not name is reported by its name`() {
        val page = "The event `SeatTaken`.\n<img alt=\"The command TakeSeat, then the event SeatTakenAgain.\">"

        framesWithoutAltText(page, "tf 01 cmd TakeSeat\ntf 02 evt SeatTaken") shouldBe listOf("SeatTaken")
    }
```

In the companion object, the patterns before `ROW_KEY` and the functions before `frames`:

```kotlin
        val TYPE_NAME = Regex("""`([A-Z][A-Za-z0-9]*[a-z][A-Za-z0-9]*)`""")
        val ALT_TEXT = Regex("""\balt="([^"]*)"""")
        val NO_WORD = Regex("""\W+""")
```

```kotlin
        /** The types that [page] names in code spans, with the events that its [diagram] shows. */
        fun namedTypes(page: String, diagram: String): Set<String> =
            TYPE_NAME.findAll(page).map { it.groupValues[1] }.toSet() +
                frames(diagram).filter { it.type == "evt" }.map { it.name }

        /** The names of the frames of [diagram] that the alt text in [page] lacks. */
        fun framesWithoutAltText(page: String, diagram: String): List<String> {
            val words = ALT_TEXT.findAll(page).flatMap { it.groupValues[1].split(NO_WORD) }.toSet()
            return frames(diagram).map { it.name }.filterNot { it in words }
        }
```

### Block E. The texts of Task 2

`subscribe-student.md`, the last paragraph of Consistency boundary:

```markdown
The course axis is restricted to the three event types it folds. The event of a rename, which Phase 8 adds, carries the
tag `course=<id>` too, but its type is not in the list, so a rename stays outside the boundary and never conflicts with
a subscription.
```

`overview.md`, the whole text of Checks:

```markdown
`EventModelPageArchitectureTest` fails the build when the pages, their diagrams and this board no longer match each
other or the code, and its documentation lists every rule. `checkDiagrams` fails when a committed SVG no longer matches
its source (ADR-0017).
```

`event-model-slice.md`, the paragraph Diagram of the comment. The paragraph after it, "This template itself was never
checked", goes away:

```text
Diagram: the diagram is a rendered SVG, never a fenced Mermaid block (ADR-0017). Write the diagram source in
`<name>.mmd` next to the page, as Mermaid `eventmodeling`. Frames are `tf <number> <type> <Name>` with the types `ui`,
`cmd`, `evt`, `rmo` and `pcr`; the numbers are unique, and relations between neighbouring frames are inferred. Keep only
the frames the slice has today, so for example `tf 01 cmd <CommandName>` followed by `tf 02 evt <EventName>`. Then run
`./gradlew renderDiagrams` (needs Docker) to produce `<name>-light.svg` and `<name>-dark.svg` and commit both with the
source. `./gradlew checkDiagrams` runs in `check`, needs no Docker and fails when a committed SVG no longer matches its
source, so never edit an SVG by hand. The `<picture>` element below shows the dark variant to readers whose system
prefers a dark colour scheme and the light one to everyone else. A change of the frames of a slice changes the overview
board `overview.md` and its source `overview.mmd` in the same change: the board shows each frame once, and the
architecture test fails when the board and a slice diagram disagree about a frame.
```

`event-model-slice.md`, the last sentence of the paragraph Given/When/Then ("The architecture test checks only") goes
away, and a paragraph of its own follows instead:

```text
Checks: the architecture test reads a code span in kebab case as a rejection code, unless it is a tag key, and a code
span in Pascal case as a type that the backend declares or imports. Write any other name, such as that of a module,
without a code span. No test compares a number or a bound in the prose with the code, so do that yourself. The
documentation of `EventModelPageArchitectureTest` lists every check.
```

`event-model-slice.md`, the alt text of the diagram:

```markdown
  <img src="<name>-light.svg" alt="<one sentence that names every frame of the diagram and says how they relate>">
```

`event-model-slice.md`, the paragraph Rejection codes of the comment:

```text
Rejection codes and business rules: the generated catalogues own what a code means, the text of a requirement and the
tests that prove either of them. The page names a code or a requirement ID where its story needs one, such as in an
example, and links the two catalogue pages for the rest instead of repeating a row. The links carry no anchor, because a
row has none: the reader finds the row by the name of the command, the code or the ID.
```

`event-model-slice.md`, the section Rejection codes, and the two bullets that replace the bullet Tests:

```markdown
The [catalogue of rejection codes](../catalogues/rejection-codes.md) lists the codes of `<CommandName>`, each with its
rule and the tests that prove it. The codes that it lists for every command apply as well.
```

```markdown
- Tests: a link to every test class that holds a test of the examples.
- Business rules: the [catalogue of business rules](../catalogues/business-rules.md) lists each rule with the tests that
  prove it.
```

</reference_code>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: The four pages link the catalogues, and the page test checks it</name>
  <files>
    backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt,
    backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CreateCourse.kt,
    backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/RegisterStudent.kt,
    backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyRejection.kt,
    docs/catalogues/rejection-codes.md,
    docs/event-model/create-course.md,
    docs/event-model/register-student.md,
    docs/event-model/subscribe-student.md,
    docs/event-model/unsubscribe-student.md
  </files>
  <precondition>Docker runs (`docker info` succeeds), because the coverage rules run the suites of the command
  service.</precondition>
  <read_first>
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt
      (whole file)
    - the sections Rejection codes and Related tests and decisions of the four pages, and the section Command of
      docs/event-model/unsubscribe-student.md
  </read_first>
  <behavior>
    - A page without a link to a catalogue is reported with the missing link.
    - A code or a requirement ID that no row of the catalogue has is reported with its name. The key of a tag is not.
    - A table row that opens with the key of a catalogue row is reported as a repeated row.
    - The committed four pages have none of these problems.
  </behavior>
  <action>
    First add Block A to the test and leave the pages as they are. Run
    `mise x -- ./gradlew :architecture-rules:architectureTest --tests '*EventModelPageArchitectureTest' --no-watch-fs --console=plain`.
    Of the 17 tests only the new rule on the pages fails. Its message, in the XML report below
    `backend/architecture-rules/build/test-results/architectureTest/`, names both missing links for each of the four
    pages and 13 repeated rows in all. Keep the message for the SUMMARY. When another test fails or the message differs,
    stop and report.

    Then change the four KDoc comments as in Block B and nothing else in these files. Run
    `mise x -- ./gradlew :architecture-rules:generateCatalogues --no-watch-fs --console=plain` in an invocation of its
    own, because Gradle refuses the task together with a Spotless task. Four cells of
    `docs/catalogues/rejection-codes.md` change. Never edit a catalogue by hand.

    Then change the pages as in Block C. The bullet Decisions stays as it is on every page.

    Run `mise x -- ./gradlew spotlessApply --no-watch-fs --console=plain` and the verify commands, then commit
    everything in one commit:
    `docs(event-model): link the generated catalogues instead of copying their rows`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :architecture-rules:check :code-rules:architectureTest :contracts-kernel:check :contracts-commands:check checkDiagrams :koverVerify :checkCoverageTiers spotlessCheck --no-watch-fs --console=plain</automated>
    <automated>test "$(git diff --numstat "$(git merge-base HEAD origin/main)" -- docs/catalogues)" = "$(printf '4\t4\tdocs/catalogues/rejection-codes.md')" # four rows of one catalogue changed [HEAD=absent EXPECT==present]</automated>
    <automated>git grep -nE 'tagged .(SUBS|STUD|COURSE|IDEM)-' -- docs/event-model; test $? -eq 1 # matching lines [HEAD=11 EXPECT==0]</automated>
    <automated>perl -ne 'while (/\]\(([^)#:\s]+)/g) { -e "docs/event-model/$1" or $bad = print "$ARGV: $1\n" } END { exit !!$bad }' docs/event-model/*.md # guard: every relative link of the pages resolves</automated>
    <automated>mise x -- scripts/lint.sh typos vale latin-script link-cycles link-anchors editorconfig</automated>
  </verify>
  <done>The rule failed on the old pages and passes on the new ones, and the planted cases prove each of its three
  parts. The catalogue names a requirement for all ten business codes. One commit holds the change.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The page test checks every type and alt text of a page, and the template asks for the new form</name>
  <files>
    backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt,
    docs/event-model/subscribe-student.md,
    docs/event-model/overview.md,
    docs/templates/event-model-slice.md
  </files>
  <precondition>Task 1 is committed.</precondition>
  <read_first>
    - docs/templates/event-model-slice.md (whole file)
    - the section Checks of docs/event-model/overview.md
  </read_first>
  <behavior>
    - A type in a code span of a page or of the overview that no backend source declares or imports is reported with its
      page. The same holds for the name of an `evt` frame of a diagram source.
    - A tag, a file name, an abbreviation and a word without a code span are no types.
    - A frame that the alt text of its diagram does not name as a whole word is reported with its page.
  </behavior>
  <action>
    First add Block D to the test. The alt texts are right today, so plant a wrong one: write `CourseOpened` instead of
    `CourseCreated` in the alt text of `create-course.md`. Run the test class with the command of Task 1. Exactly two of
    the 21 tests fail: the rule on types names `CourseRenamed` on `subscribe-student`, and the rule on alt texts names
    `CourseCreated` on `create-course`. Keep both messages for the SUMMARY. When anything else fails or is named, stop
    and report.

    Then take the planted alt text back, so that `create-course.md` has no change, and change the texts as in Block E.

    Run `mise x -- ./gradlew spotlessApply --no-watch-fs --console=plain` and the verify commands, then commit:
    `test(architecture): check every type and alt text of an Event Modeling page`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :architecture-rules:check :code-rules:architectureTest checkDiagrams :koverVerify :checkCoverageTiers spotlessCheck --no-watch-fs --console=plain</automated>
    <automated>git grep -nE 'overlays a toolbar|never checked for rendering|checks only that' -- docs/templates/event-model-slice.md; test $? -eq 1 # matching lines [HEAD=3 EXPECT==0]</automated>
    <automated>test "$(grep -oF '](../catalogues/' docs/templates/event-model-slice.md | wc -l)" -eq 2 # catalogue links [HEAD=0 EXPECT==2]</automated>
    <automated>mise x -- scripts/lint.sh typos vale latin-script link-cycles link-anchors editorconfig</automated>
  </verify>
  <done>Both rules failed on the wrong names and pass now. The template describes the pages as they are, without
  reasons of ADR-0017 and without history. One commit holds the change.</done>
</task>

<task type="auto">
  <name>Task 3: Close the todo, mark the unit and run the last gates</name>
  <files>
    .planning/notes/2026-12-20-full-work-plan-to-phase-4.md,
    .planning/todos/completed/2026-12-20-link-the-generated-catalogues-from-the-event-model-pages.md
  </files>
  <precondition>Tasks 1 and 2 are committed.</precondition>
  <read_first>
    - .planning/todos/completed/2026-12-20-rename-subscriptionid-to-subscriptionkey.md (the form of a closed todo)
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md (units G9 and G10 only)
  </read_first>
  <action>
    In the work plan mark unit G10 as done in the form of unit G9. After its bold title comes "— done on", the date and
    ": quick task 261229-smu", and then what it did: it linked both catalogues from the four pages and the template, and
    the page test checks the links and every name. The files of the unit follow as a list item below, as in G9. Wrap at
    120 columns.

    Close the todo with the GSD verb, from the root of your checkout:
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete 2026-12-20-link-the-generated-catalogues-from-the-event-model-pages.md`.
    The verb moves the file and writes `completed` and `status`; do neither by hand. Then add a section Outcome at its
    end. It starts "Closed in quick task 261229-smu on" with the date that the verb wrote, and says in a short list: the
    pages and the template link both catalogues without an anchor, because a table row has none; four more codes name
    their requirement in the catalogue; the page test checks the links, the codes, the requirement IDs, the types and
    the alt texts of a page, and that no row is repeated. Stage the old and the new path with `git add`. Leave
    `.planning/STATE.md` to the orchestrator.

    Run `mise x -- ./gradlew spotlessApply --no-watch-fs --console=plain`. Commit as
    `docs(planning): close the todo on the catalogue links of the pages`, then run the verify commands on the committed
    tree.

    Qodana and the full lint take several minutes each. Give them a timeout of 1800000 ms, or run them as section 4 of
    `verify-before-commit` says, so that the exit status survives. Fix a finding at its cause, commit, and repeat the
    command. When Qodana has passed, delete the work directory that the command names.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :architecture-rules:check :code-rules:architectureTest :contracts-kernel:check :contracts-commands:check checkDiagrams :koverVerify :checkCoverageTiers spotlessCheck --no-watch-fs --console=plain</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-smu" scripts/qodana.sh</automated>
    <automated>mise x -- scripts/lint.sh</automated>
    <automated>t=2026-12-20-link-the-generated-catalogues-from-the-event-model-pages.md; grep -q '^status: completed$' ".planning/todos/completed/$t" && grep -q '^Closed in quick task 261229-smu on ' ".planning/todos/completed/$t" && test ! -e ".planning/todos/pending/$t"</automated>
    <automated>awk -v RS= '/^[*][*]G10[.]/ { gsub(/[ \n]+/, " "); if ($0 ~ /[*][*] — done on [0-9]+-[0-9]+-[0-9]+: quick task 261229-smu/) found = 1 } END { exit !found }' .planning/notes/2026-12-20-full-work-plan-to-phase-4.md # unit G10 marked as done [HEAD=0 EXPECT==1]</automated>
  </verify>
  <done>The Gradle checks, Qodana with zero problems and every step of the lint pass on the committed tree. The todo
  lies in `completed` with its outcome, and unit G10 is marked as done.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository -> public reader | The pages are the public specification of the slices; a reader builds a client on the codes they name |

No boundary changes. No input, permission, endpoint or dependency is added.

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-smu-01 | Tampering | A released rejection code changes together with its KDoc | medium | mitigate | `:contracts-commands:check`, `:contracts-kernel:check` and the suites behind `:koverVerify` run; Task 1 counts exactly four changed catalogue rows |
| T-smu-02 | Repudiation | The new rules pass without checking anything, so a wrong page looks proven | medium | mitigate | Each rule must first fail on an old or a planted wrong page with the expected message, and planted cases stay in the suite |
| T-smu-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- Each new rule fails with the message that Tasks 1 and 2 name, and passes on the new pages.
- The planted cases report a missing link, an unknown code, an unknown requirement ID, a repeated row, the types and a
  frame without its name in the alt text, and they accept the key of a tag.
- Four rows of the catalogue of rejection codes change, and `CatalogueArchitectureTest` finds both pages up to date.
- Every relative link of the pages resolves.
- `scripts/qodana.sh` reports zero problems and `scripts/lint.sh` passes every step on the committed tree.
</verification>

<success_criteria>
- Whoever renames an event, a rejection code or a requirement gets a failing build that names every page to change.
- Whoever changes the meaning of a rejection code changes it in one place, because no table of a page repeats it.
- A reader follows a slice from the command to the boundary on one page and opens a catalogue only for the full list.
</success_criteria>

<output>
Create `.planning/quick/261229-smu-link-the-generated-catalogues-from-the-e/261229-smu-SUMMARY.md` when done. It holds
the two failed runs with their messages, the result of each verify command with the commit it ran on, and every
deviation from this plan. The orchestrator commits it.
</output>
