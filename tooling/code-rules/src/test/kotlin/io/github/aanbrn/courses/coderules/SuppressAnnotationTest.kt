// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/**
 * The parser of `@Suppress` annotations that the suppression rules share: the offsets and line of each annotation and
 * the string-literal ids of its argument list.
 *
 * Inputs that need quotes inside a literal are built from escaped quotes, so that the test source itself holds no
 * annotation outside a literal.
 */
class SuppressAnnotationTest {
    @Test
    fun `a single id is read with the offsets and line of the annotation`() {
        val source =
            """
            val a = 1
            @Suppress("UNCHECKED_CAST") val b = 2
            """
                .trimIndent()

        val annotations = SuppressAnnotation.findIn(source)

        annotations shouldHaveSize 1
        annotations.single().start shouldBe 10
        annotations.single().line shouldBe 2
        annotations.single().ids shouldBe listOf("UNCHECKED_CAST")
        annotations.single().end shouldBe source.indexOf(')')
    }

    @Test
    fun `several ids and a named vararg array are read in order`() {
        val plain = SuppressAnnotation.findIn("""@Suppress("A", "B") val x = 1""")
        val named = SuppressAnnotation.findIn("""@Suppress(names = ["C", "D"]) val y = 2""")

        plain.single().ids shouldBe listOf("A", "B")
        named.single().ids shouldBe listOf("C", "D")
    }

    @Test
    fun `use-site targets and the qualified name are annotations`() {
        val source =
            """
            @file:Suppress("A")
            @get:Suppress("B") val x = 1
            @kotlin.Suppress("C") val y = 2
            """
                .trimIndent()

        val annotations = SuppressAnnotation.findIn(source)

        annotations.map { it.ids } shouldBe listOf(listOf("A"), listOf("B"), listOf("C"))
        annotations.map { it.line } shouldBe listOf(1, 2, 3)
    }

    @Test
    fun `a multi-line annotation ends at its closing parenthesis`() {
        val source =
            """
            @Suppress(
                "TooGenericExceptionCaught",
            ) // reason
            val x = 1
            """
                .trimIndent()

        (val end, val ids) = SuppressAnnotation.findIn(source).single()

        ids shouldBe listOf("TooGenericExceptionCaught")
        end shouldBe source.indexOf(')')
        source.substring(0, end).count { it == '\n' } shouldBe 2
    }

    @Test
    fun `an annotation without an argument list has no ids and ends with its name`() {
        val source = "@Suppress\nval x = 1"

        (val end, val ids) = SuppressAnnotation.findIn(source).single()

        ids.shouldBeEmpty()
        end shouldBe "@Suppress".length - 1
    }

    @Test
    fun `an annotation in a comment or a string is not found`() {
        val quote = "\"\"\""
        val sources =
            listOf(
                """
                // @Suppress("A")
                val x = 1
                """
                    .trimIndent(),
                """
                /** @Suppress("A") */
                val x = 1
                """
                    .trimIndent(),
                """val s = "@Suppress(\"A\")"""",
                "val r = ${quote}@Suppress(\"A\")$quote",
            )

        sources.forEach { SuppressAnnotation.findIn(it).shouldBeEmpty() }
    }

    @Test
    fun `SuppressWarnings is not a Suppress annotation`() {
        SuppressAnnotation.findIn("@SuppressWarnings(\"A\") val x = 1").shouldBeEmpty()
    }

    @Test
    fun `SuppressWarnings is found only when asked for, in every form`() {
        val source =
            """
            @SuppressWarnings("A") val x = 1
            @java.lang.SuppressWarnings("B") val y = 2
            @file:SuppressWarnings("C")
            @Suppress("D") val z = 3
            """
                .trimIndent()

        val all = SuppressAnnotation.findIn(source, includeSuppressWarnings = true)

        all.map { it.ids } shouldBe listOf(listOf("A"), listOf("B"), listOf("C"), listOf("D"))
        all.map { it.name } shouldBe
            listOf("SuppressWarnings", "java.lang.SuppressWarnings", "SuppressWarnings", "Suppress")
        all.map { it.line } shouldBe listOf(1, 2, 3, 4)
        SuppressAnnotation.findIn(source).map { it.ids } shouldBe listOf(listOf("D"))
    }

    @Test
    fun `SuppressWarnings in a comment or a string is not found even when asked for`() {
        val sources =
            listOf(
                """
                // @SuppressWarnings("A")
                val x = 1
                """
                    .trimIndent(),
                """val s = "@SuppressWarnings(\"A\")"""",
                "@SuppressFBWarnings(\"A\") val y = 2",
            )

        sources.forEach { SuppressAnnotation.findIn(it, includeSuppressWarnings = true).shouldBeEmpty() }
    }

    @Test
    fun `the name is kept as written`() {
        SuppressAnnotation.findIn("@kotlin.Suppress(\"A\") val x = 1").single().name shouldBe "kotlin.Suppress"
        SuppressAnnotation.findIn("@file:Suppress(\"A\")").single().name shouldBe "Suppress"
    }

    @Test
    fun `a comment inside the argument list hides the ids it contains`() {
        val annotation = SuppressAnnotation.findIn("""@Suppress("A" /* "B" */, "C") val x = 1""").single()

        annotation.ids shouldBe listOf("A", "C")
    }

    @Test
    fun `an id keeps its own spelling`() {
        val annotation = SuppressAnnotation.findIn("""@Suppress(" unchecked_Cast ", "") val x = 1""").single()

        annotation.ids shouldBe listOf(" unchecked_Cast ", "")
    }

    @Test
    fun `an array form is read and starts at the at sign of its group`() {
        val source =
            """
            val a = 1
            @[Suppress("A")] val x = 1
            @[Suppress("B") Deprecated("x")] val y = 2
            """
                .trimIndent()

        val annotations = SuppressAnnotation.findIn(source)

        annotations.map { it.ids } shouldBe listOf(listOf("A"), listOf("B"))
        annotations.map { it.start } shouldBe listOf(source.indexOf("@["), source.lastIndexOf("@["))
        annotations.map { it.end } shouldBe listOf(source.indexOf(')'), source.indexOf("B") + "B\")".lastIndex)
        annotations.map { it.line } shouldBe listOf(2, 3)
    }

    @Test
    fun `an array form on a file is read`() {
        val annotation = SuppressAnnotation.findIn("@file:[Suppress(\"A\")]").single()

        annotation.ids shouldBe listOf("A")
        annotation.start shouldBe 0
        annotation.name shouldBe "Suppress"
    }

    @Test
    fun `an annotated expression of a script is found when the text is read as a script`() {
        val source =
            """
            val names = listOf("a")
            names.forEach { name -> @Suppress("A") println(name) }
            """
                .trimIndent()

        val annotation = SuppressAnnotation.findIn(source, script = true).single()

        annotation.ids shouldBe listOf("A")
        annotation.line shouldBe 2
        SuppressAnnotation.findIn(source).shouldBeEmpty()
    }
}
