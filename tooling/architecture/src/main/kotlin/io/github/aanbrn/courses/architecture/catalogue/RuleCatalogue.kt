// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.catalogue

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration

/** The business-rule catalogue: the tests that prove each requirement, read from their `@Tag` annotations. */
object RuleCatalogue {
    /** The file name of the generated page, below `docs/catalogues`. */
    const val PAGE_NAME = "business-rules.md"

    /** The requirement prefixes of the domain rules, whose complete requirements must be proved by a tagged test. */
    val DOMAIN_PREFIXES: List<String> = listOf("COURSE", "STUD", "SUBS", "XFER", "WAIT", "IDEM")

    /**
     * A test function with what the rules need to know about it.
     *
     * @property path the repository-relative path of the file
     * @property level the suite level: `unit`, `component` or `integration`
     * @property owner the test class, with its enclosing classes
     * @property name the function name without backticks
     * @property tags the values of the `@Tag` annotations of the function and of its enclosing classes
     * @property proseName whether the function name is a backticked name
     * @property nestedProseNames whether every enclosing `@Nested` class has a backticked name
     */
    data class TestFunction(
        val path: String,
        val level: String,
        val owner: String,
        val name: String,
        val tags: List<String>,
        val proseName: Boolean,
        val nestedProseNames: Boolean,
    ) {
        /** The label of the test in the page: the owner and the name. */
        val label: String
            get() = "$owner: $name"
    }

    /**
     * A test with one requirement tag.
     *
     * @property tag the tag value
     * @property level the suite level
     * @property path the repository-relative path of the file
     * @property label the owner and the name of the test
     */
    data class TaggedTest(val tag: String, val level: String, val path: String, val label: String)

    /** The test sources of the backend: the unit, component and integration tests of every module. */
    fun backendTests(): KoScope = RejectionCatalogue.backendTests()

    /** The sections of `.planning/REQUIREMENTS.md`. */
    fun requirementSections(): List<RequirementSection> = emptyList()

    /**
     * Reads the test functions of [classes], with the nested classes.
     *
     * @param classes the top-level test classes
     * @return the functions annotated `@Test` or `@ParameterizedTest`
     */
    fun testFunctions(classes: List<KoClassDeclaration>): List<TestFunction> = emptyList()

    /**
     * Lists one entry for each requirement tag of each test of [tests].
     *
     * @param tests the test sources
     * @return the tagged tests
     */
    fun taggedTests(tests: KoScope): List<TaggedTest> = emptyList()

    /**
     * Describes each tag that names no requirement of [requirements].
     *
     * @param tagged the tagged tests
     * @param requirements the requirements
     * @return one message for each unknown tag, with the file and the tag
     */
    fun unknownTags(tagged: List<TaggedTest>, requirements: List<Requirement>): List<String> = emptyList()

    /**
     * Finds the complete domain requirements that no tagged test proves.
     *
     * @param requirements the requirements
     * @param tagged the tagged tests
     * @return the requirements without a tagged test
     */
    fun untestedCompleteRequirements(requirements: List<Requirement>, tagged: List<TaggedTest>): List<Requirement> =
        emptyList()

    /**
     * Renders the page of the business rules.
     *
     * @param sections the requirement sections
     * @param tagged the tagged tests
     * @return the page text
     */
    fun render(sections: List<RequirementSection>, tagged: List<TaggedTest>): String = ""

    /**
     * Finds the functions that [source] declares with a backticked name, ignoring comments and literals.
     *
     * @param source the Kotlin source text
     * @return the names without backticks, in the order of the text
     */
    fun backtickedFunctionNames(source: String): List<String> = emptyList()

    /** Reads the repository and renders the page. */
    fun page(): String = ""
}
