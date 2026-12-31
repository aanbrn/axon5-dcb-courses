// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.backendrules

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import com.lemonappdev.konsist.api.declaration.KoPropertyDeclaration
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotBeEmpty
import java.nio.file.Path
import kotlin.io.path.writeText
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Every value class in the type of an `@EventTag` property declares its own `toString()`.
 *
 * IDEM-04 and ADR-0007 own the text of an ID, ADR-0026 the slices whose criteria read the tag, and UP-0004 the resolver
 * that writes it.
 *
 * Without a `toString()` of its own, the event and the criteria agree on the generated text, such as
 * `XId(raw=0190...)`, only until the class or its property is renamed or criteria are built from the canonical text,
 * and then the criteria miss the events already stored, without an error.
 *
 * Only a `toString()` in the body of the value class counts: an interface cannot implement one, and the generated text
 * names the class even when the wrapped value has a text of its own.
 *
 * The type is read by the names in the written type, so nullable types and collection elements at any depth are seen,
 * and an inferred type is reported. Which other types an event may hold is the rule of [EventsPackageArchitectureTest].
 *
 * The annotation is read by its name on the property itself, with a use-site target or without one. A tag written on an
 * accessor, through an import alias or inside `@EventTags` is not seen.
 */
class EventTagValueArchitectureTest {
    @Test
    fun `every value class in the type of a tagged property declares its own toString`() {
        val backend = ArchitectureScopes.backend()

        withClue("no tagged property was found, so the scope or the annotation lookup is wrong") {
            taggedProperties(backend).shouldNotBeEmpty()
        }
        val violations = violations(backend).map { "${it.location}: ${it.text}" }
        withClue("write the type of the tagged property, and a toString() in every value class it names (UP-0004)") {
            violations.shouldBeEmpty()
        }
    }

    @Test
    fun `a value class with only the text of the compiler is reported`(@TempDir directory: Path) {
        val scope =
            probeScope(
                directory,
                """
                package probe

                interface Prefixed {
                    fun toString(prefix: String): String
                }

                @JvmInline value class TextlessId(val raw: String)

                @JvmInline
                value class OwnTextId(val raw: String) {
                    override fun toString(): String = raw
                }

                @JvmInline value class WrapperId(val wrapped: OwnTextId)

                @JvmInline
                value class LookalikeId(val raw: String) : Prefixed {
                    override fun toString(prefix: String): String = prefix.plus(raw)

                    companion object {
                        override fun toString(): String = "LookalikeId"
                    }
                }

                class ProbeEvent(
                    @EventTag(key = "plain") val plain: TextlessId,
                    @EventTag(key = "nullable") val nullable: TextlessId?,
                    @EventTag(key = "list") val list: List<TextlessId>,
                    @EventTag(key = "nested") val nested: Set<List<TextlessId?>>?,
                    @EventTag(key = "wrapper") val wrapper: WrapperId,
                    @EventTag(key = "lookalike") val lookalike: LookalikeId,
                ) {
                    @get:EventTag(key = "getter")
                    val getter: TextlessId
                        get() = plain

                    @get:EventTag(key = "inferred")
                    val inferred
                        get() = plain
                }
                """
                    .trimIndent(),
            )

        violations(scope).map { it.name } shouldContainExactlyInAnyOrder
            listOf("plain", "nullable", "list", "nested", "wrapper", "lookalike", "getter", "inferred")
    }

    @Test
    fun `a value class with its own toString and an untagged property are accepted`(@TempDir directory: Path) {
        val scope =
            probeScope(
                directory,
                """
                package probe

                @JvmInline value class TextlessId(val raw: String)

                @JvmInline
                value class OwnTextId(val raw: String) {
                    override fun toString(): String = raw
                }

                class ProbeEvent(
                    @EventTag(key = "own") val own: OwnTextId,
                    @EventTag(key = "list") val list: List<OwnTextId>,
                    @EventTag(key = "string") val string: String,
                    val untagged: TextlessId,
                )
                """
                    .trimIndent(),
            )

        taggedProperties(scope).map { it.name } shouldContainExactlyInAnyOrder listOf("own", "list", "string")
        violations(scope).map { it.name }.shouldBeEmpty()
    }

    private fun probeScope(directory: Path, source: String): KoScope {
        directory.resolve("Probe.kt").writeText(source)
        return Konsist.scopeFromExternalDirectory(directory.toString())
    }

    private fun taggedProperties(scope: KoScope): List<KoPropertyDeclaration> =
        scope.properties().filter { property -> property.annotations.any { it.name == "EventTag" } }

    /** The tagged properties of [scope] without a written type, or whose type names a value class without a text. */
    private fun violations(scope: KoScope): List<KoPropertyDeclaration> {
        val textless = scope.classes().filter { it.hasValueModifier && !declaresToString(it) }.map { it.name }.toSet()
        return taggedProperties(scope).filter { property ->
            val type = property.type?.text
            type == null || IDENTIFIER.findAll(type).any { it.value in textless }
        }
    }

    /** Whether the body of [declaration] itself overrides `toString()`; a companion object does not count. */
    private fun declaresToString(declaration: KoClassDeclaration): Boolean =
        declaration.functions(includeNested = false, includeLocal = false).any {
            it.name == "toString" && it.hasOverrideModifier && it.parameters.isEmpty()
        }

    private companion object {
        val IDENTIFIER = Regex("""\w+""")
    }
}
