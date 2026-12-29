// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.catalogue

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import com.lemonappdev.konsist.api.provider.KoAnnotationProvider
import io.github.aanbrn.courses.coderules.ArchitectureScopes
import io.github.aanbrn.courses.coderules.isTest
import kotlin.io.path.readText

/**
 * The catalogue of the business rules, read from the `@Tag` annotations of the tests (D-31, TEST-15).
 *
 * A test that proves a business rule carries the ID of the requirement as `@Tag("SUBS-05")`, on the function or on an
 * enclosing class, so a tag on a `@Nested` class applies to the functions inside it. The catalogue is derived and never
 * written by hand:
 * - [taggedTests] lists each requirement tag of each test with its suite level and file;
 * - [unknownTags] and [untestedCompleteRequirements] are the checks that keep tags and requirements in step;
 * - [render] writes the page `docs/catalogues/business-rules.md`, which shows for each requirement that has a tagged
 *   test its ID, its text and its tests, and fails when a tag names no requirement or when no test is tagged at all.
 */
object RuleCatalogue {
    /** The file name of the generated page, below `docs/catalogues`. */
    const val PAGE_NAME = "business-rules.md"

    /** The requirement prefixes of the domain rules, whose complete requirements must be proved by a tagged test. */
    val DOMAIN_PREFIXES: List<String> = listOf("COURSE", "STUD", "SUBS", "XFER", "WAIT", "IDEM")

    /**
     * A test function with what the rules need to know about it.
     *
     * @property path the repository-relative path of the file
     * @property level the suite level, such as `unit`
     * @property owner the test class, with its enclosing classes separated by ` > `
     * @property name the function name without backticks
     * @property tags the values of the `@Tag` annotations of the function and of its enclosing classes
     * @property declaration the function in its source
     */
    data class TestFunction(
        val path: String,
        val level: String,
        val owner: String,
        val name: String,
        val tags: List<String>,
        val declaration: KoFunctionDeclaration,
    ) {
        /** The label of the test in the page: the owner and the name. */
        val label: String
            get() = "$owner: $name"
    }

    /**
     * A test with one requirement tag.
     *
     * @property tag the value of the tag
     * @property level the suite level, such as `unit`
     * @property path the repository-relative path of the file
     * @property label the owner and the name of the test
     */
    data class TaggedTest(val tag: String, val level: String, val path: String, val label: String)

    /**
     * Reads the sections of `.planning/REQUIREMENTS.md`.
     *
     * @return the sections that hold at least one requirement, in file order
     */
    fun requirementSections(): List<RequirementSection> =
        Requirements.sections(ArchitectureScopes.repositoryRoot.resolve(REQUIREMENTS_PATH).readText())

    /**
     * Reads the test functions of [classes] and of the classes nested in them.
     *
     * @param classes the top-level test classes
     * @return the test functions with their tags
     * @throws IllegalArgumentException if a class lies in no suite of `ArchitectureScopes.backendTestSuites`
     */
    fun testFunctions(classes: List<KoClassDeclaration>): List<TestFunction> = classes.flatMap {
        TestReader.read(it, owner = it.name, inherited = emptyList())
    }

    /**
     * Lists one entry for each requirement tag of each test of [tests].
     *
     * @param tests the test sources
     * @return the tagged tests, one for each distinct tag of a test
     */
    fun taggedTests(tests: KoScope): List<TaggedTest> =
        testFunctions(tests.classes(includeNested = false)).flatMap { function ->
            function.tags.distinct().map { TaggedTest(it, function.level, function.path, function.label) }
        }

    /**
     * Describes each tag that names no requirement of [requirements]. A tag matches a requirement only with the same
     * case and the same digits, so `subs-05` and `SUBS-5` are unknown.
     *
     * @param tagged the tagged tests
     * @param requirements the requirements
     * @return one message for each unknown tag, with the file and the tag
     */
    fun unknownTags(tagged: List<TaggedTest>, requirements: List<Requirement>): List<String> {
        val known = requirements.map { it.id }.toSet()
        return tagged
            .filter { it.tag !in known }
            .map { (val tag, val path, val label) ->
                "$path: '$label' carries the tag '$tag', which names no requirement ID of $REQUIREMENTS_PATH"
            }
    }

    /**
     * Finds the complete domain requirements that no tagged test proves. A requirement is a domain requirement when its
     * ID starts with one of the [DOMAIN_PREFIXES].
     *
     * @param requirements the requirements
     * @param tagged the tagged tests
     * @return the requirements that are marked complete and have no tagged test
     */
    fun untestedCompleteRequirements(requirements: List<Requirement>, tagged: List<TaggedTest>): List<Requirement> {
        val proved = tagged.map { it.tag }.toSet()
        return requirements.filter { (val id, val complete) ->
            complete && id.substringBefore('-') in DOMAIN_PREFIXES && id !in proved
        }
    }

    /**
     * Renders the page of the business rules: for each section of the requirements file one table of the requirements
     * that have a tagged test, with the tests by level, file and name. A section without a tested requirement is left
     * out.
     *
     * @param sections the requirement sections, in the order of the page
     * @param tagged the tagged tests
     * @return the page text, formatted as Prettier formats it, ending with a line break
     * @throws IllegalArgumentException if no test is tagged, or a tag names no requirement
     */
    fun render(sections: List<RequirementSection>, tagged: List<TaggedTest>): String {
        require(tagged.isNotEmpty()) { "No test carries a requirement tag, so the rule catalogue would be empty" }
        val unknown = unknownTags(tagged, sections.flatMap { it.requirements })
        require(unknown.isEmpty()) { unknown.joinToString(separator = "\n", prefix = "Unknown requirement tags:\n") }
        val byTag = tagged.groupBy { it.tag }
        val tables = sections.mapNotNull { (val title, val requirements) ->
            val tested = requirements.filter { it.id in byTag }
            tested
                .takeIf { it.isNotEmpty() }
                ?.let {
                    listOf("## $title", PROSE_LINT_OFF, PageTables.requirementTable(it, byTag), PROSE_LINT_ON)
                }
        }
        return (listOf(PageOrigin.NOTE, "# Business rules", INTRODUCTION) + tables.flatten()).joinToString(
            separator = "\n\n",
            postfix = "\n",
        )
    }

    /**
     * Reads the repository and renders the page.
     *
     * @return the page text, the same text `./gradlew generateCatalogues` writes
     */
    fun page(): String = render(requirementSections(), taggedTests(ArchitectureScopes.backendTests()))

    private const val REQUIREMENTS_PATH = ".planning/REQUIREMENTS.md"
}

/**
 * The word of the page for each suite of the backend, in the order of the page: the suffix of its test classes without
 * `Test`, such as `component`, and `unit` for the suite whose suffix is `Test` alone.
 */
private val LEVELS: Map<String, String> =
    ArchitectureScopes.backendTestSuites.mapValues { [_, suffix] ->
        suffix.removeSuffix("Test").lowercase().ifEmpty { "unit" }
    }

/** Renders the tables of the page of the business rules. */
private object PageTables {
    /** One table with a row for each requirement: its ID, its text and its tests by level, file and name. */
    fun requirementTable(
        requirements: List<Requirement>,
        byTag: Map<String, List<RuleCatalogue.TaggedTest>>,
    ): String =
        MarkdownTable.render(
            header = listOf("ID", "Requirement", "Tests"),
            rows = requirements.map { (val id, val text) -> listOf("`$id`", text, testList(byTag.getValue(id))) },
        )

    private fun testList(tests: List<RuleCatalogue.TaggedTest>): String =
        tests
            .sortedWith(
                compareBy<RuleCatalogue.TaggedTest> { LEVELS.values.indexOf(it.level) }
                    .thenBy { it.path }
                    .thenBy { it.label },
            )
            .joinToString("<br>") { (val level, val path, val label) -> "$level: [${linkText(label)}](../../$path)" }

    private fun linkText(label: String): String = label.replace("[", "\\[").replace("]", "\\]")
}

/** Reads test functions and their tags out of Konsist declarations. */
private object TestReader {
    private val TAG = Regex("""^@Tag\(\s*"(.*)"\s*\)$""", RegexOption.DOT_MATCHES_ALL)

    fun read(
        declaration: KoClassDeclaration,
        owner: String,
        inherited: List<String>,
    ): List<RuleCatalogue.TestFunction> {
        val path = declaration.containingFile.path
        val level = levelOf(path)
        val tags = inherited + tagsOf(declaration)
        val own =
            declaration
                .functions(includeNested = false, includeLocal = false)
                .filter { it.isTest() }
                .map { function ->
                    RuleCatalogue.TestFunction(
                        path = ArchitectureScopes.relativePath(path),
                        level = level,
                        owner = owner,
                        name = function.name,
                        tags = tags + tagsOf(function),
                        declaration = function,
                    )
                }
        val nested =
            declaration.classes(includeNested = false).flatMap { inner ->
                read(inner, owner = "$owner > ${inner.name}", inherited = tags)
            }
        return own + nested
    }

    /** The value of each `@Tag("…")`; an annotation of another shape is kept whole, so it fails as an unknown tag. */
    private fun tagsOf(provider: KoAnnotationProvider): List<String> =
        provider.annotations
            .filter { it.name == "Tag" }
            .map { annotation -> TAG.matchEntire(annotation.text.trim())?.groupValues?.get(1) ?: annotation.text }

    private fun levelOf(path: String): String {
        val sourceSet = ArchitectureScopes.sourceSetOf(path)
        return requireNotNull(LEVELS[sourceSet]) {
            "$path lies in the source set '$sourceSet', which is not a test suite of the backend"
        }
    }
}

private val INTRODUCTION =
    "Every test that proves a business rule carries the ID of the requirement as a `@Tag`, so the tests read as a " +
        "specification: a rule, and the tests that prove it. " +
        PageOrigin.sentence("the requirements file and the tags") +
        " A tag names a requirement of `.planning/REQUIREMENTS.md` exactly, and a domain requirement that is marked " +
        "complete has at least one tagged test. The page lists the requirements that have a tagged test, in the " +
        "order of the requirements file. The tables copy the requirement text and the test names verbatim, so the " +
        "prose linter skips them."

/** Markdown comments that switch the prose linter (Vale) off around a table of copied text, and on again after it. */
private const val PROSE_LINT_OFF = "<!-- vale off -->"

private const val PROSE_LINT_ON = "<!-- vale on -->"
