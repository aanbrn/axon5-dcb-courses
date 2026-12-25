// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.diagrams

import java.io.File

/**
 * The two renderings of every diagram and the file names that tie them to the Mermaid source.
 *
 * The source `slice.mmd` is rendered to `slice-light.svg` and `slice-dark.svg`, next to it.
 *
 * @property suffix the part of the file name that names the variant.
 * @property theme the Mermaid theme that renders the variant.
 */
enum class DiagramVariant(val suffix: String, val theme: String) {
    /** The rendering for a light page, in the `default` Mermaid theme. */
    LIGHT("light", "default"),

    /** The rendering for a dark page, in the `dark` Mermaid theme. */
    DARK("dark", "dark");

    /**
     * What the name of an SVG file of this variant ends with, after the name of the source without its extension: a
     * hyphen, [suffix] and `.svg`.
     */
    val fileNameEnding: String
        get() = "-$suffix.svg"

    /** Returns the SVG file of this variant that belongs to [source], next to it. */
    fun fileFor(source: File): File = source.resolveSibling(source.nameWithoutExtension + fileNameEnding)

    /** Returns the source file that the SVG file [svg] of this variant is rendered from, next to it. */
    fun sourceOf(svg: File): File = svg.resolveSibling(svg.name.removeSuffix(fileNameEnding) + ".$SOURCE_EXTENSION")

    /** Names the source of a diagram and finds the variant of an SVG file. */
    companion object {
        /** The extension of the Mermaid source of a diagram. */
        const val SOURCE_EXTENSION = "mmd"

        /** Returns the variant that the name of [svg] belongs to, or null when [svg] is not a rendered diagram. */
        fun of(svg: File): DiagramVariant? = entries.firstOrNull { svg.name.endsWith(it.fileNameEnding) }
    }
}
