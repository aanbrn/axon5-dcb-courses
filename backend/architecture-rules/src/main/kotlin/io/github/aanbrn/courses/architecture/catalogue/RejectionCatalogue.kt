// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.catalogue

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import com.lemonappdev.konsist.api.declaration.KoPropertyDeclaration
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.github.aanbrn.courses.coderules.KotlinCodeView
import io.github.aanbrn.courses.coderules.isTest

/**
 * The catalogue of the rejection codes of the commands, read from the Kotlin sources (D-17, D-34, TEST-15).
 *
 * A rejection code is a stable public identifier, so the catalogue is derived and never written by hand:
 * - [literals] finds every `RejectionCode("…")` literal of the contracts, so a rule can check that each code is
 *   declared once and is well-formed;
 * - [rejections] reads each property of an `object *Rejection` that holds such a literal, with the command it belongs
 *   to, the rule that its KDoc states and the tests that reference it;
 * - [technicalCodes] reads the codes that are not business rejections, such as the overload code;
 * - [stability] reads what `RejectionCode` promises about a released code;
 * - [render] writes the page `docs/catalogues/rejection-codes.md`.
 *
 * Source text is searched through `KotlinCodeView`, so a code in a comment, a string or a test name is never taken for
 * a declaration or a reference.
 */
object RejectionCatalogue {
    /** The file name of the generated page, below `docs/catalogues`. */
    const val PAGE_NAME = "rejection-codes.md"

    /** The command column of a code that every state-changing command can answer with. */
    private const val EVERY_COMMAND = "every command"

    /** The cell of a code that no test references. */
    private const val NO_TEST = "no test"

    private val CODE_LITERAL = Regex("""RejectionCode\(\s*"( *)"\s*\)""")
    private val TECHNICAL_CODE = Regex("""const\s+val\s+CODE\b[^=\n]*=\s*"( *)"""")
    private val FUNCTION_NAME = Regex("""fun\s+`[^`\n]*`""")

    /**
     * A `RejectionCode("…")` literal in the source.
     *
     * @property code the text of the code
     * @property location the file and line of the literal, for a failure message
     */
    data class CodeLiteral(val code: String, val location: String)

    /**
     * A business rejection code with everything the page says about it.
     *
     * @property code the code text, such as `course-full`
     * @property constant the constant that declares it, such as `SubscribeStudentRejection.COURSE_FULL`
     * @property command the command whose result carries it, or `null` for a code that every command can answer with
     * @property rule the first sentence of the KDoc of the constant
     * @property tests the tests that reference the constant, as `TestClass: prose name`, sorted
     */
    data class RejectionEntry(
        val code: String,
        val constant: String,
        val command: String?,
        val rule: String,
        val tests: List<String>,
    )

    /**
     * A code that is not a business rejection: no result type declares it and no rule of the domain produces it.
     *
     * @property code the code text
     * @property carriedBy the constant that holds it, such as `CommandOverloaded.CODE`
     * @property meaning the first sentence of the KDoc of the class that carries it
     */
    data class TechnicalCode(val code: String, val carriedBy: String, val meaning: String)

    /**
     * Finds every `RejectionCode("…")` literal of [contracts], wherever it is declared.
     *
     * @param contracts the sources to search
     * @return the literals, in the order of the files and of the text
     */
    fun literals(contracts: KoScope): List<CodeLiteral> =
        contracts.files.flatMap { file ->
            SourceText.quotedValues(file.text, CODE_LITERAL).map { [code, line] ->
                CodeLiteral(code, "${ArchitectureScopes.relativePath(file.path)}:$line")
            }
        }

    /**
     * Reads the business rejection codes of [contracts] with their rules and the tests of [tests] that reference them.
     *
     * Every property of an `object *Rejection` whose initializer is a `RejectionCode("…")` literal is one code. A test
     * references a code when its function names the constant, as `SubscribeStudentRejection.COURSE_FULL`, in its body,
     * or calls a function or reads a property of the same file that does. The result is sorted by command, with the
     * codes of every command last, and then by code.
     *
     * @param contracts the contracts sources
     * @param tests the test sources
     * @return the codes
     */
    fun rejections(contracts: KoScope, tests: KoScope): List<RejectionEntry> {
        val references = TestReferences(tests.files)
        return contracts.files
            .flatMap { file -> rejectionsOf(file, references) }
            .sortedWith(compareBy<RejectionEntry> { it.command == null }.thenBy { it.command }.thenBy { it.code })
    }

    /**
     * Reads the technical codes of [contracts]: a `const val CODE = "…"` in the companion of a class.
     *
     * @param contracts the contracts sources
     * @return the codes, sorted by code
     */
    fun technicalCodes(contracts: KoScope): List<TechnicalCode> =
        contracts.files
            .flatMap { file ->
                file.classes().flatMap { owner ->
                    owner.companionObjects().flatMap { companion ->
                        companion.properties(includeNested = false).flatMap { property ->
                            SourceText.quotedValues(property.text, TECHNICAL_CODE).map { [code, _] ->
                                TechnicalCode(
                                    code,
                                    "${owner.name}.${property.name}",
                                    SourceText.firstSentence(owner.kDoc?.description),
                                )
                            }
                        }
                    }
                }
            }
            .sortedBy { it.code }

    /**
     * Reads what `RejectionCode` promises about a released code, which is the second paragraph of its KDoc.
     *
     * The paragraph has to start with "A code", so that another paragraph never takes its place on the page.
     *
     * @param contracts the contracts sources
     * @return the first sentence of the paragraph
     * @throws IllegalArgumentException if there is no such paragraph
     */
    fun stability(contracts: KoScope): String {
        val description = contracts.classes().single { it.name == "RejectionCode" }.kDoc?.description.orEmpty()
        val promise = description.substringAfter("\n\n", missingDelimiterValue = "").trimStart()
        require(promise.startsWith("A code ")) {
            "The second paragraph of the KDoc of RejectionCode has to say how stable a code is and to start with " +
                "\"A code\", because the catalogue of the rejection codes shows its first sentence"
        }
        return SourceText.firstSentence(promise)
    }

    /**
     * Renders the page of the rejection codes.
     *
     * @param stability the sentence that says how stable a code is
     * @param rejections the business rejection codes, in the order of the table
     * @param technical the technical codes, in the order of the table
     * @return the page text, formatted as Prettier formats it, ending with a line break
     */
    fun render(stability: String, rejections: List<RejectionEntry>, technical: List<TechnicalCode>): String =
        listOf(
                PageOrigin.NOTE,
                "# Rejection codes",
                introduction(stability),
                "## Business rejections",
                BUSINESS_INTRODUCTION,
                rejectionTable(rejections),
                "## Technical codes",
                TECHNICAL_INTRODUCTION,
                technicalTable(technical),
            )
            .joinToString(separator = "\n\n", postfix = "\n")

    /**
     * Reads the sources of the repository and renders the page.
     *
     * @return the page text, the same text `./gradlew generateCatalogues` writes
     */
    fun page(): String {
        val contracts = ArchitectureScopes.contractsProduction()
        val rejections = rejections(contracts, ArchitectureScopes.backendTests())
        return render(stability(contracts), rejections, technicalCodes(contracts))
    }

    private fun rejectionsOf(file: KoFileDeclaration, references: TestReferences): List<RejectionEntry> {
        val command = file.classes(includeNested = false).firstOrNull { it.hasAnnotationWithName("Command") }?.name
        return file
            .objects(includeNested = false)
            .filter { it.name.endsWith("Rejection") }
            .flatMap { table ->
                table.properties(includeNested = false).mapNotNull { property ->
                    val code = SourceText.quotedValues(property.text, CODE_LITERAL).singleOrNull()?.first
                    code?.let {
                        val constant = "${table.name}.${property.name}"
                        RejectionEntry(
                            code = it,
                            constant = constant,
                            command = command,
                            rule = SourceText.firstSentence(property.kDoc?.description),
                            tests = references.testsReferencing(table.name, property.name),
                        )
                    }
                }
            }
    }

    private fun rejectionTable(rejections: List<RejectionEntry>): String =
        if (rejections.isEmpty()) {
            "There is no rejection code."
        } else {
            MarkdownTable.render(
                header = listOf("Code", "Command", "Rule", "Tests"),
                rows =
                    rejections.map { (val code, val command, val rule, val tests) ->
                        listOf(
                            "`$code`",
                            command?.let { "`$it`" } ?: EVERY_COMMAND,
                            rule,
                            tests.takeIf { it.isNotEmpty() }?.joinToString("<br>") { "`$it`" } ?: NO_TEST,
                        )
                    },
            )
        }

    private fun technicalTable(technical: List<TechnicalCode>): String =
        if (technical.isEmpty()) {
            "There is no technical code."
        } else {
            MarkdownTable.render(
                header = listOf("Code", "Carried by", "Meaning"),
                rows =
                    technical.map { (val code, val carriedBy, val meaning) ->
                        listOf("`$code`", "`$carriedBy`", meaning)
                    },
            )
        }

    /** The references of the test functions of a set of files to the constants of the rejection tables. */
    private class TestReferences(files: List<KoFileDeclaration>) {
        private val views: List<FileView> = files.map { FileView(it) }

        /** The tests that name `owner.constant`, directly or through a helper of the same file. */
        fun testsReferencing(owner: String, constant: String): List<String> {
            val reference = Regex("""\b${Regex.escape(owner)}\s*\.\s*${Regex.escape(constant)}\b""")
            return views.flatMap { it.testsReferencing(reference) }.distinct().sorted()
        }
    }

    /** The test functions and the helpers of one test file, as masked text. */
    private class FileView(private val file: KoFileDeclaration) {
        private val tests = file.functions(includeLocal = false).filter { it.isTest() }.map { it.name to it.codeText() }
        private val helpers: List<Pair<String, String>> =
            file.functions(includeLocal = false).filterNot { it.isTest() }.map { it.name to it.codeText() } +
                file.properties().map { it.name to it.codeText() }

        fun testsReferencing(reference: Regex): List<String> {
            val names = helperNamesReaching(reference)
            return tests
                .filter { [_, code] -> reference.containsMatchIn(code) || names.any { it.containsMatchIn(code) } }
                .map { [name, _] -> "${file.name}: $name" }
        }

        /** The names of the helpers that name the constant, or call another helper that does, as word patterns. */
        private fun helperNamesReaching(reference: Regex): List<Regex> {
            val reaching = mutableListOf<Regex>()
            var grown = true
            while (grown) {
                grown = false
                helpers.forEach { [name, code] ->
                    val pattern = Regex("""\b${Regex.escape(name)}\b""")
                    val reached = reference.containsMatchIn(code) || reaching.any { it.containsMatchIn(code) }
                    if (reached && reaching.none { it.pattern == pattern.pattern }) {
                        reaching += pattern
                        grown = true
                    }
                }
            }
            return reaching
        }

        /** The code of a function without its comments, literals and the prose name that follows `fun`. */
        private fun KoFunctionDeclaration.codeText(): String =
            KotlinCodeView.of(text).replaceFirst(FUNCTION_NAME, "fun name")

        private fun KoPropertyDeclaration.codeText(): String = KotlinCodeView.of(text)
    }
}

/** Reads text out of Kotlin sources and KDoc for the catalogues. */
private object SourceText {
    private val LINK = Regex("""\[([^\[\]]+)](?!\()""")
    private val FIRST_SENTENCE = Regex("""^(.+?[.!?])(?:\s|$)""")
    private val WHITESPACE = Regex("""\s+""")

    /**
     * The first sentence of a KDoc description, with the KDoc links turned into code spans and the line breaks into
     * spaces.
     */
    fun firstSentence(description: String?): String {
        val text = description.orEmpty().replace(WHITESPACE, " ").trim()
        val sentence = FIRST_SENTENCE.find(text)?.groupValues?.get(1) ?: text
        return sentence.replace(LINK, "`$1`")
    }

    /**
     * The text of every literal that [pattern] matches in [text], with its line number.
     *
     * The pattern is matched against the `KotlinCodeView` of the text, in which the content of every literal is blank,
     * and so it must capture the blank content of the literal in group 1; the value comes from the same range of the
     * original text, because the view has the length of the source.
     */
    fun quotedValues(text: String, pattern: Regex): List<Pair<String, Int>> {
        val view = KotlinCodeView.of(text)
        return pattern
            .findAll(view)
            .map { match ->
                val range = checkNotNull(match.groups[1]).range
                text.substring(range.first, range.last + 1) to view.lineOf(range.first)
            }
            .toList()
    }

    private fun String.lineOf(offset: Int): Int = substring(0, offset).count { it == '\n' } + 1
}

private fun introduction(stability: String): String =
    "A command that breaks a business rule does not fail: it answers with a `Rejected` result that carries the stable " +
        "code of the rule. $stability Every code is lower-case kebab-case and is declared exactly once, in the " +
        "contracts. " +
        PageOrigin.sentence("the contracts and the tests")

private const val BUSINESS_INTRODUCTION =
    "The rule is the first sentence of the documentation of the constant. The tests are those that reference the " +
        "constant, directly or through a helper of the same test file; a code that no test references fails the build."

private const val TECHNICAL_INTRODUCTION =
    "A technical code is not a rule of the domain: no result type declares it and no business rule produces it. A " +
        "command that fails with one did not reach a decision, and the dispatcher answers with a transient error."
