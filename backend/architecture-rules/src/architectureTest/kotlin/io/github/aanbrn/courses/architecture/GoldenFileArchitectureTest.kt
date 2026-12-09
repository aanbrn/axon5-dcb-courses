// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.container.KoScope
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.github.aanbrn.courses.coderules.KotlinCodeView
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Files
import org.junit.jupiter.api.Test

/**
 * Every event class and version has a golden JSON file, and every event class is in the catalogue (D-23, T-03-38).
 *
 * The golden files are the safety net of persisted facts: `GoldenEventJsonTest` reads each one into its event class, so
 * a change that makes a stored event unreadable fails a test. That net only holds when no event escapes it, so this
 * rule reads the `@Event` name and version of every production event, requires `golden/events/<Name>-v<version>.json`
 * for the version and for every earlier version, and requires the class in `EventCatalogue`, which the other tests
 * walk. A class that is missing from the catalogue, or a version without a file, fails here.
 */
class GoldenFileArchitectureTest {
    private val eventsProduction: KoScope =
        BackendScopes.contracts().slice { file ->
            ArchitectureScopes.sourceSetOf(file.path) == ArchitectureScopes.PRODUCTION_SOURCE_SET &&
                file.path.replace('\\', '/').contains("/${BackendScopes.CONTRACTS_ROOT}/events/src/")
        }

    private val events: List<EventRef> =
        eventsProduction.classes().mapNotNull { declaration ->
            val annotation = declaration.annotations.firstOrNull { it.name == "Event" }
            val arguments = annotation?.arguments.orEmpty().associateBy { it.name }
            val name = arguments["name"]?.text?.let(STRING_LITERAL::find)?.groupValues?.get(1)
            val version = arguments["version"]?.text?.let(STRING_LITERAL::find)?.groupValues?.get(1)
            if (annotation == null) null else EventRef(declaration.name, name.orEmpty(), version.orEmpty())
        }

    @Test
    fun `the events scope holds the event classes`() {
        events.shouldNotBeEmpty()
        events.map { it.className }.containsAll(listOf("CourseCreated", "DecisionRecorded")) shouldBe true
    }

    @Test
    fun `every event class and version has a golden file`() {
        val directory = ArchitectureScopes.repositoryRoot.resolve(GOLDEN_DIRECTORY)
        val existing =
            if (Files.isDirectory(directory)) {
                Files.list(directory).use { stream -> stream.map { it.fileName.toString() }.toList().toSet() }
            } else {
                emptySet()
            }

        withClue("an event class or version has no golden file under $GOLDEN_DIRECTORY (D-23)") {
            missingGoldenFiles(events, existing).shouldBeEmpty()
        }
    }

    @Test
    fun `every event class is listed in the event catalogue`() {
        val catalogue =
            Files.readString(ArchitectureScopes.repositoryRoot.resolve(CATALOGUE_FILE)).let(KotlinCodeView::of)

        withClue("an @Event class is missing from EventCatalogue (D-23)") {
            unlisted(events, catalogue).shouldBeEmpty()
        }
    }

    @Test
    fun `a missing golden file of a current or an earlier version is reported`() {
        val twoVersions = listOf(EventRef("CourseCreated", "CourseCreated", "2"))

        missingGoldenFiles(twoVersions, setOf("CourseCreated-v2.json")) shouldBe listOf("CourseCreated-v1.json")
        missingGoldenFiles(twoVersions, setOf("CourseCreated-v1.json")) shouldBe listOf("CourseCreated-v2.json")
        missingGoldenFiles(twoVersions, setOf("CourseCreated-v1.json", "CourseCreated-v2.json")).shouldBeEmpty()
    }

    @Test
    fun `an event class that the catalogue does not name is reported`() {
        val catalogue = "val all = listOf(CourseCreated::class)"
        val known = listOf(EventRef("CourseCreated", "CourseCreated", "1"))
        val unknown = listOf(EventRef("StudentRegistered", "StudentRegistered", "1"))

        unlisted(known, catalogue).shouldBeEmpty()
        unlisted(known + unknown, catalogue) shouldBe listOf("StudentRegistered")
    }

    @Test
    fun `a class name in a comment of the catalogue does not count as listed`() {
        val catalogue = KotlinCodeView.of("// StudentRegistered::class\nval all = listOf(CourseCreated::class)")

        unlisted(listOf(EventRef("StudentRegistered", "StudentRegistered", "1")), catalogue) shouldBe
            listOf("StudentRegistered")
    }

    /**
     * An `@Event` class.
     *
     * @property className the Kotlin class name
     * @property name the message name of the annotation, which names the golden file
     * @property version the message version of the annotation
     */
    private data class EventRef(val className: String, val name: String, val version: String)

    private companion object {
        const val GOLDEN_DIRECTORY = "backend/serialization-jackson/src/test/resources/golden/events"
        const val CATALOGUE_FILE =
            "backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/EventCatalogue.kt"

        val STRING_LITERAL = Regex(""""([^"]*)"""")

        /**
         * The golden files that [events] require and [existing] lacks.
         *
         * A numeric version `N` requires the files of versions 1 to `N`, because a stored event of any earlier version
         * must stay readable; any other version requires its own file only.
         */
        fun missingGoldenFiles(events: List<EventRef>, existing: Set<String>): List<String> =
            events
                .flatMap { (val name, val eventVersion = version) ->
                    val versions =
                        eventVersion.toIntOrNull()?.let { (1..it).map(Int::toString) } ?: listOf(eventVersion)
                    versions.map { version -> "$name-v$version.json" }
                }
                .filterNot { it in existing }

        /** The class names of [events] that the masked source of the catalogue does not name. */
        fun unlisted(events: List<EventRef>, catalogue: String): List<String> =
            events
                .map { it.className }
                .filterNot { Regex("\\b${Regex.escape(it)}::class\\b").containsMatchIn(catalogue) }
    }
}
