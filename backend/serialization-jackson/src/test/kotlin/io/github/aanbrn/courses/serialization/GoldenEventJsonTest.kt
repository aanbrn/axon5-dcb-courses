// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.serialization

import io.github.aanbrn.courses.contracts.events.CourseCreated
import io.github.aanbrn.courses.contracts.events.EventCatalogue
import io.github.aanbrn.courses.contracts.events.StudentRegistered
import io.github.aanbrn.courses.contracts.events.StudentSubscribed
import io.github.aanbrn.courses.contracts.events.StudentUnsubscribed
import io.github.aanbrn.courses.contracts.events.diagnostics.AppendedEvent
import io.github.aanbrn.courses.contracts.events.diagnostics.AppendedTag
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionOutcomes
import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionRecorded
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.github.aanbrn.courses.contracts.kernel.fixtures.TestIds
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.name
import kotlin.io.path.readText
import kotlin.reflect.KClass
import org.axonframework.messaging.eventhandling.annotation.Event
import org.junit.jupiter.api.Test

/**
 * The golden JSON of every event class and version must always deserialise to an equal object (D-23, T-03-38).
 *
 * A golden file is a fixture of compatibility, not a snapshot: it records what a stored fact looked like when its
 * version was released, and it is never regenerated from the current class. When a rule of a value type tightens or a
 * property changes, the stored facts keep their old JSON, so the old file must still read. A new event version adds a
 * new file next to the old one.
 *
 * The expected instances are built by hand from fixed test IDs. A file belongs to the event class named in its file
 * name, `<Name>-v<version>.json`; the Konsist rule `GoldenFileArchitectureTest` requires a file per class and version
 * in the source tree, and this test fails on an orphan file or on a catalogued class without a file.
 */
class GoldenEventJsonTest {
    private val mapper = coursesJsonMapper()

    private val course = TestIds.courseId(1)
    private val student = TestIds.studentId(1)

    /** The hand-built instance every golden file must read as, by the file name without its extension. */
    private val expected: Map<String, Any> =
        mapOf(
            "CourseCreated-v1" to CourseCreated(course, "Domain-Driven Design", "domain-driven design", CAPACITY),
            "StudentRegistered-v1" to StudentRegistered(student, "Ada Lovelace"),
            "StudentSubscribed-v1" to StudentSubscribed(course, student),
            "StudentUnsubscribed-v1" to StudentUnsubscribed(course, student),
            "DecisionRecorded-v1" to
                DecisionRecorded(
                    commandId = "0b7c2f3e-6f3a-4d0e-9a53-4d2f6e1c8a11",
                    commandType = "courses.SubscribeStudent",
                    attempt = 2,
                    sourcingCriteria = listOf("tag(course=$course) OR tag(student=$student)"),
                    knowledgeMarker = "marker-41",
                    appendCriteria = "tag(course=$course) OR tag(student=$student)",
                    appendMarker = "marker-41",
                    outcome = DecisionOutcomes.COMMITTED,
                    rejectionCode = null,
                    markerAfterCommit = "marker-42",
                    failureType = null,
                    appendedEvents =
                        listOf(
                            AppendedEvent(
                                "courses.StudentSubscribed#1",
                                listOf(AppendedTag(Tags.COURSE, "$course"), AppendedTag(Tags.STUDENT, "$student")),
                            ),
                        ),
                ),
        )

    @Test
    fun `the catalogue is not empty`() {
        EventCatalogue.all.shouldNotBeEmpty()
    }

    @Test
    fun `every golden file reads as its hand-built expected event`() {
        val files = goldenFiles()
        files.shouldNotBeEmpty()

        files.forEach { file ->
            val entry = file.name.removeSuffix(".json")
            val eventClass = catalogued(entry.substringBeforeLast("-v"))

            withClue("$entry must be listed in `expected` and read as that instance") {
                expected.keys.contains(entry) shouldBe true
                mapper.readValue(file.readText(), eventClass.java) shouldBe expected.getValue(entry)
            }
        }
    }

    @Test
    fun `every catalogued event has a golden file for its current version`() {
        val fileNames = goldenFiles().map { it.name }.toSet()

        EventCatalogue.all.forEach { eventClass ->
            val event = eventClass.java.getAnnotation(Event::class.java)

            withClue("${eventClass.simpleName} has no golden file for version ${event.version}") {
                fileNames.contains("${event.name}-v${event.version}.json") shouldBe true
            }
        }
    }

    @Test
    fun `every golden file belongs to a catalogued event and to a version it has had`() {
        val orphans =
            goldenFiles()
                .map { it.name }
                .filterNot { fileName ->
                    val entry = fileName.removeSuffix(".json")
                    val name = entry.substringBeforeLast("-v")
                    val version = entry.substringAfterLast("-v").toIntOrNull()
                    val current =
                        EventCatalogue.all
                            .map { it.java.getAnnotation(Event::class.java) }
                            .firstOrNull { it.name == name }
                            ?.version
                            ?.toIntOrNull()
                    version != null && current != null && version in 1..current
                }

        withClue("a golden file belongs to no event class or version of the catalogue") { orphans.shouldBeEmpty() }
    }

    @Test
    fun `every row of the expected table has its golden file`() {
        val fileEntries = goldenFiles().map { it.name.removeSuffix(".json") }.toSet()

        withClue("a row of the expected table has no golden file") { (expected.keys - fileEntries).shouldBeEmpty() }
    }

    private fun catalogued(name: String): KClass<*> =
        requireNotNull(EventCatalogue.all.firstOrNull { it.java.getAnnotation(Event::class.java).name == name }) {
            "The golden file names the event $name, which is not in the EventCatalogue"
        }

    private fun goldenFiles(): List<Path> {
        val directory = javaClass.getResource(GOLDEN_DIRECTORY)?.let { Path.of(it.toURI()) } ?: return emptyList()
        return Files.list(directory).use { stream -> stream.filter { it.name.endsWith(".json") }.toList() }
    }

    private companion object {
        const val GOLDEN_DIRECTORY = "/golden/events"
        const val CAPACITY = 30
    }
}
