// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.diagrams

import java.io.File
import java.security.MessageDigest
import java.util.HexFormat

/**
 * The comment on the first line of every rendered diagram SVG that ties the file to the source and the renderer it came
 * from (D-36).
 *
 * The stamp holds three facts: the SHA-256 of the `.mmd` source ([sourceSha256]), the full reference of the renderer
 * image, tag and digest ([image]), and the SHA-256 of everything after the stamp line ([svgSha256]). `checkDiagrams`
 * compares these facts instead of re-rendering, so a drift is visible on every machine without Docker and without
 * byte-identical rendering across processor architectures: the source hash catches a source that changed after the
 * render, the SVG hash catches a hand edit, and the image catches a renderer that the catalog no longer pins.
 *
 * The line has the form `<!-- diagram source-sha256=<64 hex digits> image=<reference> svg-sha256=<64 hex digits> -->`.
 *
 * @property sourceSha256 the lower-case hexadecimal SHA-256 of the `.mmd` source file.
 * @property image the reference of the renderer image, which holds no whitespace and no `--`, because the stamp is an
 *   XML comment and the parser splits it on spaces.
 * @property svgSha256 the lower-case hexadecimal SHA-256 of the SVG content that follows the stamp line.
 */
data class DiagramStamp(val sourceSha256: String, val image: String, val svgSha256: String) {

    init {
        require(HEX_DIGEST.matches(sourceSha256)) { "The source hash must be $SHA256_HEX_LENGTH hex digits" }
        require(HEX_DIGEST.matches(svgSha256)) { "The SVG hash must be $SHA256_HEX_LENGTH hex digits" }
        require(image.isNotEmpty() && image.none { it.isWhitespace() } && !image.contains("--")) {
            "The image reference must be non-empty and hold no whitespace and no '--', but is '$image'"
        }
    }

    /** The stamp as the one comment line that starts a rendered SVG, without a line break. */
    fun render(): String = "<!-- diagram source-sha256=$sourceSha256 image=$image svg-sha256=$svgSha256 -->"

    /** Builds, parses and applies stamps. */
    companion object {
        /** The number of hexadecimal digits in a SHA-256 digest. */
        private const val SHA256_HEX_LENGTH = 64

        private val HEX_DIGEST = Regex("[0-9a-f]{$SHA256_HEX_LENGTH}")

        private val STAMP_LINE = Regex("""<!-- diagram source-sha256=(\S+) image=(\S+) svg-sha256=(\S+) -->""")

        /** The line break that ends the stamp line. */
        private const val LINE_BREAK = '\n'.code.toByte()

        /**
         * Parses one [line] as a stamp.
         *
         * @param line the first line of an SVG file, without its line break
         * @return the stamp, or null when the line is not exactly a stamp, which includes a stamp whose hashes are not
         *   64 lower-case hexadecimal digits
         */
        fun parse(line: String): DiagramStamp? {
            val groups = STAMP_LINE.matchEntire(line)?.groupValues ?: return null
            val (source, image, svg) = groups.drop(1)
            return if (HEX_DIGEST.matches(source) && HEX_DIGEST.matches(svg) && !image.contains("--")) {
                DiagramStamp(source, image, svg)
            } else {
                null
            }
        }

        /** Returns the lower-case hexadecimal SHA-256 of [bytes]. */
        fun sha256(bytes: ByteArray): String =
            HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))

        /**
         * Returns the file content of the SVG [content] stamped for [source] and [image]: the stamp line, a line break,
         * and [content] unchanged.
         *
         * @param source the bytes of the `.mmd` source the [content] was rendered from
         * @param image the reference of the renderer image that rendered it
         * @param content the SVG as the renderer wrote it
         */
        fun stamp(source: ByteArray, image: String, content: ByteArray): ByteArray {
            val line = DiagramStamp(sha256(source), image, sha256(content)).render()
            return line.toByteArray() + LINE_BREAK + content
        }

        /**
         * Splits the bytes of a rendered SVG file into its stamp and the content that follows the stamp line.
         *
         * @param file the bytes of an SVG file
         * @return the parts, or null when the first line of the file is not a stamp
         */
        fun split(file: ByteArray): StampedSvg? {
            val end = file.indexOf(LINE_BREAK)
            val stamp = if (end < 0) null else parse(String(file, 0, end, Charsets.UTF_8))
            return stamp?.let { StampedSvg(it, file.copyOfRange(end + 1, file.size)) }
        }
    }
}

/**
 * A rendered SVG file split at its stamp line.
 *
 * @property stamp the stamp on the first line.
 * @property content everything after the stamp line, which [DiagramStamp.svgSha256] covers.
 */
class StampedSvg(val stamp: DiagramStamp, val content: ByteArray) {

    /** The lower-case hexadecimal SHA-256 of [content], which is what [DiagramStamp.svgSha256] must equal. */
    val contentSha256: String
        get() = DiagramStamp.sha256(content)
}

/**
 * The two renderings of every diagram and their file names, which `renderDiagrams` writes and `checkDiagrams` reads.
 *
 * @property suffix the part of the file name before `.svg`, after the name of the source: `slice-light.svg`.
 * @property theme the Mermaid theme that renders the variant.
 */
enum class DiagramVariant(val suffix: String, val theme: String) {
    /** The rendering for a light page, in the `default` Mermaid theme. */
    LIGHT("light", "default"),

    /** The rendering for a dark page, in the `dark` Mermaid theme. */
    DARK("dark", "dark");

    /** Returns the SVG file of this variant that belongs to [source], next to it. */
    fun fileFor(source: File): File = source.resolveSibling("${source.nameWithoutExtension}-$suffix.svg")
}
