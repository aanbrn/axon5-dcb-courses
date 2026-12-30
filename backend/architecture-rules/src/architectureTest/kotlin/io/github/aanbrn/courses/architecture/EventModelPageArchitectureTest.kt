// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.Konsist
import io.github.aanbrn.courses.architecture.catalogue.Requirements
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Test

/**
 * Every command handler has an Event Modeling page, and every test, rejection code, requirement and type that a page
 * names exists (D-35, DOC-05, T-03-24).
 *
 * The pages under `docs/event-model` are the public specification of the slices, so a page that no longer matches the
 * code is a false statement. Nothing generates the pages or the tests from each other; this rule keeps them together:
 * - The kebab-case of the command class that a `@CommandHandler` of the command service takes names the page
 *   `docs/event-model/<kebab>.md`, and the same directory holds the diagram source `<kebab>.mmd` and both rendered
 *   diagrams `<kebab>-light.svg` and `<kebab>-dark.svg`. A handler without its page, or a page without its diagram
 *   files, fails here; `checkDiagrams` independently fails a committed SVG that no longer matches its source.
 * - The diagram of a slice has a `cmd` frame for the command of the slice.
 * - The overview board `overview.md` has its source and both renderings, links the page of every handled command, and
 *   shows exactly the frames of the slice diagrams, each once. An event that two slices share, such as
 *   `StudentSubscribed`, is therefore one frame of one timeline position on the overview and carries the same type name
 *   on the slice pages.
 * - Every example of a page ends with a line `Test:` followed by the backticked prose name of a test (the convention of
 *   `docs/templates/event-model-slice.md`), and that name is the name of a test function in one of the test classes
 *   that the page links.
 * - A page links the two generated catalogues, which own the rejection codes and the business rules. A code or a
 *   requirement ID that it names is a row there, so a renamed code or rule fails here, and no table of the page repeats
 *   a row. A code span in kebab case counts as a code, unless it is a key of the tag registry.
 * - The backend declares or imports every type that a page or the overview names, which is every code span in Pascal
 *   case, and every command and event of a diagram. The alt text of a diagram names each of its frames, and a word in
 *   it such as `StudentExpelled`, in Pascal case with two humps or more, is the name of a frame. A renamed command or
 *   event fails here.
 *
 * The command handlers come from the production sources of the command service, which are non-empty through the four
 * slices of Phase 3 that the first test names.
 */
class EventModelPageArchitectureTest {
    private val directory: Path = ArchitectureScopes.repositoryRoot.resolve(EVENT_MODEL_DIRECTORY)

    private val handledCommands: List<String> =
        BackendScopes.commandServiceProduction()
            .classes(includeNested = true)
            .asSequence()
            .flatMap { it.functions() }
            .filter { it.hasAnnotationWithName("CommandHandler") }
            .map { handler ->
                checkNotNull(handler.parameters.firstOrNull()) {
                        "${handler.containingFile.name}: handler '${handler.name}' takes no command parameter"
                    }
                    .type
                    .name
            }
            .distinct()
            .sorted()
            .toList()

    /** The keys of the tag registry, because one such as `course-name` has the form of a rejection code. */
    private val tagKeys: Set<String> =
        ArchitectureScopes.contracts()
            .objects()
            .single { it.name == "Tags" }
            .properties()
            .mapNotNull { it.value }
            .toSet()

    /** The pages of the slices and the overview, by the name that a page shares with its diagram files. */
    private val pages: List<String> = handledCommands.map(::kebabCase) + OVERVIEW

    @Test
    fun `the command service handles the four commands of the phase`() {
        handledCommands.shouldContainAll(
            "CreateCourse",
            "RegisterStudent",
            "SubscribeStudent",
            "UnsubscribeStudent",
        )
    }

    @Test
    fun `every handled command has a page, a diagram source and both rendered diagrams`() {
        withClue("a command handler has no page or diagram file under $EVENT_MODEL_DIRECTORY (D-35)") {
            missingArtifacts(handledCommands, existingFiles()).shouldBeEmpty()
        }
    }

    @Test
    fun `the diagram of a slice has a frame for its command`() {
        val withoutCommandFrame = handledCommands.filterNot { command ->
            Frame("cmd", command) in frames(read("${kebabCase(command)}.mmd"))
        }

        withClue("the diagram source of a slice has no 'cmd' frame for its command (D-35)") {
            withoutCommandFrame.shouldBeEmpty()
        }
    }

    @Test
    fun `the overview board and its diagrams exist`() {
        val existing = existingFiles()

        withClue("the overview board lacks a file under $EVENT_MODEL_DIRECTORY (D-35)") {
            overviewArtifacts().filterNot { it in existing }.shouldBeEmpty()
        }
    }

    @Test
    fun `the overview links the page of every handled command`() {
        val overview = read("overview.md")

        withClue("overview.md does not link the page of a handled command (D-35)") {
            handledCommands.map { "${kebabCase(it)}.md" }.filterNot { page -> "($page)" in overview }.shouldBeEmpty()
        }
    }

    @Test
    fun `the overview shows the frames of the slice diagrams and shows each frame once`() {
        val overview = frames(read("overview.mmd"))
        val slices = handledCommands.flatMap { frames(read("${kebabCase(it)}.mmd")) }.toSet()

        withClue("a frame appears twice on the overview, but a shared event has one position on one timeline") {
            overview.groupBy { it }.filterValues { it.size > 1 }.keys.shouldBeEmpty()
        }
        withClue("the overview lacks a frame that a slice diagram has") { (slices - overview.toSet()).shouldBeEmpty() }
        withClue("the overview shows a frame that no slice diagram has") { (overview.toSet() - slices).shouldBeEmpty() }
    }

    @Test
    fun `every example of a page names a test`() {
        val withoutTest = handledCommands.associateWith { examplesWithoutTest(read("${kebabCase(it)}.md")) }

        withClue("an example of a page has no 'Test:' line (T-03-24)") {
            withoutTest.filterValues { it.isNotEmpty() }.shouldBeEmpty()
        }
    }

    @Test
    fun `every test that an example cites is a test function of a class that the page links`() {
        val unresolved = handledCommands.associateWith { command ->
            val page = read("${kebabCase(command)}.md")
            val sources = linkedSources(page).map { directory.resolve(it).normalize() }
            val missing = sources.filterNot(Files::isRegularFile).map { "no file at $it" }
            val available = sources.filter(Files::isRegularFile).flatMap(::testFunctionNames).toSet()
            missing + unresolvedTests(page, available).map { "no test function named `$it`" }
        }

        withClue(
            "a page cites a test that no linked test class declares, or links a file that does not exist (T-03-24)",
        ) {
            unresolved.filterValues { it.isNotEmpty() }.shouldBeEmpty()
        }
    }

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

    @Test
    fun `the backend declares or imports every type that a page names and every command and event of its diagram`() {
        val backend = ArchitectureScopes.backend()
        val known =
            backend.classesAndInterfacesAndObjects(includeNested = true).map { it.name }.toSet() +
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

    @Test
    fun `the alt text of no diagram names a frame that the diagram lacks`() {
        val unknown = pages.associateWith { altTextNamesWithoutFrame(read("$it.md"), read("$it.mmd")) }

        withClue(
            "the alt text of a diagram names a frame that the diagram does not show; a word in Pascal case with two " +
                "humps or more is read as the name of a frame",
        ) {
            unknown.filterValues { it.isNotEmpty() }.shouldBeEmpty()
        }
    }

    @Test
    fun `the kebab-case of a command class names its page`() {
        kebabCase("RegisterStudent") shouldBe "register-student"
        kebabCase("CreateCourse") shouldBe "create-course"
        kebabCase("UnsubscribeStudent") shouldBe "unsubscribe-student"
        kebabCase("Subscribe") shouldBe "subscribe"
    }

    @Test
    fun `a command without a page, a diagram source or a rendered diagram is reported by name`() {
        val complete = artifactsOf("register-student").toSet()

        missingArtifacts(listOf("RegisterStudent"), complete).shouldBeEmpty()
        missingArtifacts(listOf("RegisterStudent", "Ghost"), complete) shouldBe
            mapOf("Ghost" to listOf("ghost.md", "ghost.mmd", "ghost-light.svg", "ghost-dark.svg"))
        missingArtifacts(listOf("RegisterStudent"), complete - "register-student-dark.svg") shouldBe
            mapOf("RegisterStudent" to listOf("register-student-dark.svg"))
    }

    @Test
    fun `a test name is cited by a Test line only`() {
        val page =
            """
            ### A case
            - Given: `StudentRegistered` for a student.
            - Test: `the first test`
            Test: `the second test`
            - Tests: [`SomeTest`](SomeTest.kt), tagged `STUD-01`.
            """
                .trimIndent()

        citedTestNames(page) shouldBe listOf("the first test", "the second test")
    }

    @Test
    fun `an example without a Test line is reported by its heading`() {
        val page =
            """
            ## Examples

            ### A named example

            - Given: nothing.
            - Test: `a named test`

            ### An unnamed example

            - Given: nothing.
            - Then: something.

            ## Consistency boundary

            ### Not an example
            """
                .trimIndent()

        examplesWithoutTest(page) shouldBe listOf("An unnamed example")
        examplesWithoutTest("## Examples\n\n## Rejection codes") shouldBe emptyList()
    }

    @Test
    fun `a cited test that no linked class declares is reported by its name`() {
        val page = "- Test: `exists`\n- Test: `drifted away`"

        unresolvedTests(page, setOf("exists", "another")) shouldBe listOf("drifted away")
        unresolvedTests(page, setOf("exists", "drifted away")).shouldBeEmpty()
    }

    @Test
    fun `the linked Kotlin files of a page are read from its Markdown links`() {
        val page =
            """
            - Tests: [`AFirstTest`](../../backend/a/FirstTest.kt), tagged `STUD-01`, and
                [`ASecondTest`](../../backend/b/SecondTest.kt).
            - Decisions: [ADR-0007](../adr/0007-kotlin-ids-tags-and-serialization.md).
            """
                .trimIndent()

        linkedSources(page) shouldBe listOf("../../backend/a/FirstTest.kt", "../../backend/b/SecondTest.kt")
    }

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

    @Test
    fun `the types that a page names are its code spans in Pascal case and the commands and events of its diagram`() {
        val page = "`SeatTaken` follows `TakeSeat` with the tag `course=<id>`, see `seat-taken.mmd`, `NFKC` and Seat."
        val diagram = "tf 01 ui SeatScreen\ntf 02 cmd SellSeat\ntf 03 evt SeatGone"

        namedTypes(page, diagram) shouldBe setOf("SeatTaken", "TakeSeat", "SellSeat", "SeatGone")
    }

    @Test
    fun `a frame that the alt text of the diagram does not name is reported by its name`() {
        val page =
            """
            The event `SeatTaken`.
            <img alt="The command TakeSeat, then the event SeatTakenAgain.">
            """
                .trimIndent()

        framesWithoutAltText(page, "tf 01 cmd TakeSeat\ntf 02 evt SeatTaken") shouldBe listOf("SeatTaken")
    }

    @Test
    fun `a name in the alt text that no frame of the diagram has is reported`() {
        val page = """<img alt="The command TakeSeat, then the event SeatTaken, not NFKC, IDs or SeatExpelled.">"""

        altTextNamesWithoutFrame(page, "tf 01 cmd TakeSeat\ntf 02 evt SeatTaken") shouldBe listOf("SeatExpelled")
    }

    @Test
    fun `the frames of a diagram source are read with their type and name`() {
        val source =
            """
            eventmodeling

            tf 01 cmd RegisterStudent
            tf 02 evt StudentRegistered

            """
                .trimIndent()

        frames(source) shouldBe listOf(Frame("cmd", "RegisterStudent"), Frame("evt", "StudentRegistered"))
    }

    private fun existingFiles(): Set<String> =
        if (Files.isDirectory(directory)) {
            Files.list(directory).use { stream -> stream.map { it.fileName.toString() }.toList().toSet() }
        } else {
            emptySet()
        }

    private fun read(fileName: String): String {
        val file = directory.resolve(fileName)
        check(Files.isRegularFile(file)) { "$fileName is missing under $EVENT_MODEL_DIRECTORY" }
        return Files.readString(file)
    }

    /**
     * A frame of an Event Modeling diagram source.
     *
     * @property type the frame type, such as `cmd` or `evt`
     * @property name the type name that the frame shows
     */
    private data class Frame(val type: String, val name: String)

    private companion object {
        const val EVENT_MODEL_DIRECTORY = "docs/event-model"
        const val OVERVIEW = "overview"

        /** Wider than `isTest` of `:code-rules`, because a page may also cite a repeated test or a test factory. */
        val TEST_FUNCTION_ANNOTATIONS = listOf("Test", "ParameterizedTest", "RepeatedTest", "TestFactory")

        val CITED_TEST = Regex("""^\s*(?:[-*]\s+)?Test:\s*`([^`]+)`""", RegexOption.MULTILINE)
        val LINKED_KOTLIN_FILE = Regex("""]\(([^)\s]+\.kt)\)""")
        val FRAME = Regex("""^\s*tf\s+\d+\s+(\w+)\s+(\S+)""", RegexOption.MULTILINE)
        val TYPE_NAME = Regex("""`([A-Z][A-Za-z0-9]*[a-z][A-Za-z0-9]*)`""")
        val ALT_TEXT = Regex("""\balt="([^"]*)"""")
        val NO_WORD = Regex("""\W+""")
        val TWO_HUMPS = Regex("""[A-Z][a-z0-9]+(?:[A-Z][A-Za-z0-9]*)+""")
        val ROW_KEY = Regex("""^\|\s*`([^`]+)`\s*\|""", RegexOption.MULTILINE)

        /** The link of each generated catalogue, with the pattern of the names in a page that must be a row of it. */
        val CATALOGUE_KEYS: Map<String, Regex> =
            mapOf(
                // Stricter than `RejectionCode`, which allows one word: a code span of one word is ordinary text.
                "../catalogues/rejection-codes.md" to Regex("""`([a-z0-9]+(?:-[a-z0-9]+)+)`"""),
                "../catalogues/business-rules.md" to Regex("""\b(${Requirements.ID_FORMAT.pattern})\b"""),
            )
        val CAMEL_CASE_BOUNDARY = Regex("(?<=[a-z0-9])(?=[A-Z])")

        /** The kebab-case of a command class name, which names the page and the diagram files of its slice. */
        fun kebabCase(className: String): String = className.replace(CAMEL_CASE_BOUNDARY, "-").lowercase()

        /** The files of a slice or of the overview, by the kebab-case name that they share. */
        fun artifactsOf(name: String): List<String> =
            listOf("$name.md", "$name.mmd", "$name-light.svg", "$name-dark.svg")

        fun overviewArtifacts(): List<String> = artifactsOf(OVERVIEW)

        /**
         * The files that each of [commands] lacks among [existing], by command; a command with every file is absent.
         */
        fun missingArtifacts(commands: List<String>, existing: Set<String>): Map<String, List<String>> =
            commands
                .associateWith { command -> artifactsOf(kebabCase(command)).filterNot { it in existing } }
                .filterValues { it.isNotEmpty() }

        /** The prose names that the `Test:` lines of [page] cite, in page order. */
        fun citedTestNames(page: String): List<String> = CITED_TEST.findAll(page).map { it.groupValues[1] }.toList()

        /** The cited test names of [page] that are not in [available]. */
        fun unresolvedTests(page: String, available: Set<String>): List<String> =
            citedTestNames(page).filterNot { it in available }

        /** The relative paths of the Kotlin files that [page] links. */
        fun linkedSources(page: String): List<String> =
            LINKED_KOTLIN_FILE.findAll(page).map { it.groupValues[1] }.toList()

        /**
         * The headings of the examples of [page] that have no `Test:` line.
         *
         * An example is a third-level heading inside the `## Examples` section, and its `Test:` line must come before
         * the next heading.
         */
        fun examplesWithoutTest(page: String): List<String> {
            val withoutTest = mutableListOf<String>()
            var inExamples = false
            var current: String? = null
            var currentHasTest = false

            fun closeExample() {
                current?.takeUnless { currentHasTest }?.let(withoutTest::add)
                current = null
            }
            page.lines().forEach { line ->
                when {
                    line.startsWith("## ") -> {
                        closeExample()
                        inExamples = line.removePrefix("## ").trim() == "Examples"
                    }
                    inExamples && line.startsWith("### ") -> {
                        closeExample()
                        current = line.removePrefix("### ").trim()
                        currentHasTest = false
                    }
                    CITED_TEST.containsMatchIn(line) -> currentHasTest = true
                }
            }
            closeExample()
            return withoutTest
        }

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
                key.findAll(page)
                    .map { it.groupValues[1] }
                    .toSet()
                    .filterNot { it in rows || it in tags }
                    .map { "`$it` is no row of $link" }
            val repeated = rowKeys(page).intersect(rows).map { "a table repeats the row `$it` of $link" }
            return listOf(unlinked, unknown, repeated).flatten()
        }

        /** The types that [page] names in code spans, with the commands and events that its [diagram] shows. */
        fun namedTypes(page: String, diagram: String): Set<String> =
            TYPE_NAME.findAll(page).map { it.groupValues[1] }.toSet() +
                frames(diagram).filter { it.type == "cmd" || it.type == "evt" }.map { it.name }

        /** The names of the frames of [diagram] that the alt text in [page] lacks. */
        fun framesWithoutAltText(page: String, diagram: String): List<String> {
            val words = altTextWords(page)
            return frames(diagram).map { it.name }.filterNot { it in words }
        }

        /** The words of the alt text in [page] that read as type names and name no frame of [diagram]. */
        fun altTextNamesWithoutFrame(page: String, diagram: String): List<String> {
            val names = frames(diagram).map { it.name }.toSet()
            return altTextWords(page).filter { TWO_HUMPS.matches(it) && it !in names }
        }

        /** The words of the alt texts in [page]. */
        fun altTextWords(page: String): Set<String> =
            ALT_TEXT.findAll(page).flatMap { it.groupValues[1].split(NO_WORD) }.toSet()

        /** The frames of a diagram source, in order. */
        fun frames(source: String): List<Frame> =
            FRAME.findAll(source).map { Frame(it.groupValues[1], it.groupValues[2]) }.toList()

        /**
         * The names of the test functions that a Kotlin file declares.
         *
         * Konsist resolves the path of a file against the repository root, so the absolute path is made relative to it.
         */
        fun testFunctionNames(file: Path): Set<String> =
            Konsist.scopeFromFile(ArchitectureScopes.relativePath(file.toString()))
                .classes(includeNested = true)
                .flatMap { it.functions() }
                .filter { function -> function.hasAnnotationWithName(TEST_FUNCTION_ANNOTATIONS) }
                .map { it.name }
                .toSet()
    }
}
