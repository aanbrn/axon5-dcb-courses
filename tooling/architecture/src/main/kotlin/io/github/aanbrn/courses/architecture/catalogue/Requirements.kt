// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.catalogue

/**
 * One requirement of `.planning/REQUIREMENTS.md`.
 *
 * @property id the requirement ID, such as `SUBS-05`
 * @property complete whether the line is checked (`[x]`)
 * @property text the requirement text after the colon
 */
data class Requirement(val id: String, val complete: Boolean, val text: String)

/**
 * The requirements below one `###` heading of `.planning/REQUIREMENTS.md`.
 *
 * @property title the text of the heading
 * @property requirements the requirements of the section, in file order
 */
data class RequirementSection(val title: String, val requirements: List<Requirement>)

/**
 * Reads the requirement lines of `.planning/REQUIREMENTS.md`, which the business-rule catalogue joins to the tests that
 * carry a requirement ID (D-31, TEST-15).
 *
 * A requirement line is a bullet that starts with an ID in bold, as `- [x] **SUBS-05**: text`; a deferred requirement
 * has no checkbox and counts as not complete. Every other line is ignored: prose, the headings of the file and the rows
 * of the traceability table.
 */
object Requirements {
    /** The format of a requirement ID: upper-case letters, a hyphen and two digits. */
    val ID_FORMAT = Regex("^[A-Z]+-[0-9]{2}$")

    private val LINE = Regex("""^- (?:\[([ xX])] )?\*\*([^*]+)\*\*: (.*)$""")
    private val SECTION_HEADING = Regex("""^### (.+)$""")
    private val TOP_HEADING = Regex("""^#{1,2} .*$""")

    /**
     * Reads the requirement lines of [markdown], grouped by the `###` heading above them.
     *
     * @param markdown the text of the requirements file
     * @return the sections that hold at least one requirement, in file order
     * @throws IllegalArgumentException if an ID does not match [ID_FORMAT], if an ID occurs twice, or if a requirement
     *   line comes before any `###` heading or below a `#` or `##` heading that follows the last `###` heading
     */
    fun sections(markdown: String): List<RequirementSection> {
        val sections = mutableListOf<RequirementSection>()
        val seen = mutableSetOf<String>()
        var title: String? = null
        var current = mutableListOf<Requirement>()

        fun close() {
            title?.takeIf { current.isNotEmpty() }?.let { sections += RequirementSection(it, current) }
            current = mutableListOf()
        }

        markdown.lineSequence().forEach { line ->
            val heading = SECTION_HEADING.matchEntire(line)
            when {
                heading != null -> {
                    close()
                    title = heading.groupValues[1].trim()
                }
                TOP_HEADING.matches(line) -> {
                    close()
                    title = null
                }
                else ->
                    LINE.matchEntire(line)?.let { match ->
                        val requirement = requirementOf(match, seen)
                        requireNotNull(title) { "Requirement ${requirement.id} comes before any ### heading" }
                        current += requirement
                    }
            }
        }
        close()
        return sections
    }

    /**
     * Reads the requirement lines of [markdown] without their sections.
     *
     * @param markdown the text of the requirements file
     * @return the requirements in file order
     * @throws IllegalArgumentException as [sections] does
     */
    fun parse(markdown: String): List<Requirement> = sections(markdown).flatMap { it.requirements }

    private fun requirementOf(match: MatchResult, seen: MutableSet<String>): Requirement {
        val (box, id, text) = match.destructured
        require(ID_FORMAT.matches(id)) {
            "Malformed requirement ID '$id': it must be upper-case letters, a hyphen and two digits, such as SUBS-05"
        }
        require(seen.add(id)) { "Requirement ID $id occurs more than once" }
        return Requirement(id, complete = box.equals("x", ignoreCase = true), text = text.trim())
    }
}
