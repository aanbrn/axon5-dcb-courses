// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture

import com.lemonappdev.konsist.api.container.KoScope
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * Event properties use permissive types only (D-20).
 *
 * A stored event must stay readable after a rule of a value type tightens: a `CourseName` that now rejects a character
 * would fail to deserialise a fact that was valid when it was written. So an event holds IDs, `String`, `Int`, `Long`,
 * `Boolean`, lists and sets of these, their nullable forms, and classes of the events module, which are subject to the
 * same rule. The validating value types of the kernel (`CourseName`, `StudentName`, `Capacity`, `IdempotencyKey`) never
 * appear in an event.
 *
 * Every class of the production sources of the events module is checked, so a nested class that an event refers to is
 * checked too, and a reference to a class of the module is sound.
 */
class EventsPackageArchitectureTest {
    private val eventsProduction: KoScope =
        BackendScopes.contracts().slice { file ->
            ArchitectureScopes.sourceSetOf(file.path) == ArchitectureScopes.PRODUCTION_SOURCE_SET &&
                file.path.replace('\\', '/').contains("/${BackendScopes.CONTRACTS_ROOT}/events/src/")
        }

    @Test
    fun `every property of an event module class has a permissive type`() {
        val classes = eventsProduction.classes()
        val local = classes.map { it.name }.toSet()
        val declared = classes.flatMap { declaration ->
            val parameters = declaration.primaryConstructor?.parameters.orEmpty().map { it.type.text }
            val properties = declaration.properties().mapNotNull { it.type?.text }
            (parameters + properties).distinct().map { type -> "${declaration.name}: $type" }
        }

        withClue("the events module holds no class property, so the scope or the type lookup is wrong") {
            declared.shouldNotBeEmpty()
        }
        val violations = declared.filterNot { isPermissive(it.substringAfter(": "), local) }
        withClue("an event property uses a validating or unknown type (D-20)") { violations.shouldBeEmpty() }
    }

    @Test
    fun `the events scope holds the event classes`() {
        val names = eventsProduction.classes().map { it.name }

        names.shouldNotBeEmpty()
        names.contains("CourseCreated") shouldBe true
    }

    @Test
    fun `the validating kernel types are not permissive in an event`() {
        listOf("CourseName", "StudentName", "Capacity", "IdempotencyKey", "List<CourseName>", "Set<Capacity>?")
            .forEach {
                withClue("$it must be rejected") { isPermissive(it, LOCAL_CLASSES) shouldBe false }
            }
    }

    @Test
    fun `the permissive types of D-20 are accepted in their plain, nullable and collection forms`() {
        listOf(
                "CourseId",
                "StudentId",
                "String",
                "Int",
                "Long",
                "Boolean",
                "String?",
                "List<String>",
                "Set<CourseId>?",
                "List<AppendedEvent>",
                "List<List<Int>>",
                "AppendedTag?",
            )
            .forEach { withClue("$it must be accepted") { isPermissive(it, LOCAL_CLASSES) shouldBe true } }
    }

    @Test
    fun `a class that is neither a permissive type nor declared in the events module is rejected`() {
        listOf("UUID", "Instant", "Map<String, String>", "List<Unknown>", "Any").forEach {
            withClue("$it must be rejected") { isPermissive(it, LOCAL_CLASSES) shouldBe false }
        }
    }

    private companion object {
        val LOCAL_CLASSES = setOf("AppendedEvent", "AppendedTag")

        /** The types an event property may have besides the classes of the events module. */
        val PERMISSIVE_TYPES = setOf("CourseId", "StudentId", "String", "Int", "Long", "Boolean")

        val COLLECTION = Regex("^(?:List|Set)<(.+)>$")

        /**
         * Whether [type], as written in source, is permissive.
         *
         * @param type the source text of a property type
         * @param local the names of the classes the events module declares
         */
        fun isPermissive(type: String, local: Set<String>): Boolean {
            val plain = type.trim().removeSuffix("?")
            val element = COLLECTION.matchEntire(plain)?.groupValues?.get(1)
            return if (element != null) isPermissive(element, local) else plain in PERMISSIVE_TYPES || plain in local
        }
    }
}
