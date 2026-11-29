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

/** Reads the requirement lines of `.planning/REQUIREMENTS.md`. */
object Requirements {
    /** The format of a requirement ID: upper-case letters, a hyphen and two digits. */
    val ID_FORMAT = Regex("^[A-Z]+-[0-9]{2}$")

    /**
     * Reads the requirement lines of [markdown], grouped by the `###` heading above them.
     *
     * @param markdown the text of the requirements file
     * @return the sections that hold at least one requirement, in file order
     */
    fun sections(markdown: String): List<RequirementSection> = emptyList()

    /**
     * Reads the requirement lines of [markdown] without their sections.
     *
     * @param markdown the text of the requirements file
     * @return the requirements in file order
     */
    fun parse(markdown: String): List<Requirement> = sections(markdown).flatMap { it.requirements }
}
