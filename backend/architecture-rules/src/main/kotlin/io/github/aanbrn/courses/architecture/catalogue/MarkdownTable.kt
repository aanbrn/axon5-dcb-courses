// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.catalogue

/**
 * Renders a Markdown table in exactly the layout Prettier writes, so that a generated page is stable under the format
 * check of the repository (RESEARCH Pitfall 8).
 *
 * Prettier pads every cell of a column to the width of the widest cell, left-aligns the text and fills the separator
 * row with dashes to that width, never fewer than three. The width of a cell is its display width, not its character
 * count: a wide character of an East Asian script takes two columns and a combining mark takes none. The repository
 * sets `proseWrap: preserve`, for which Prettier keeps the aligned layout whatever the line length is.
 */
object MarkdownTable {
    /**
     * Renders a table with a header row, a separator row and one line per body row.
     *
     * A pipe inside a cell is escaped, because an unescaped one would start a new column, and a line break inside a
     * cell becomes a space, because a cell is one line of the table.
     *
     * @param header the header cells, at least one
     * @param rows the body rows, each with exactly as many cells as the header
     * @return the table without a trailing line break
     * @throws IllegalArgumentException if the header is empty or a row has a different number of cells than the header
     */
    fun render(header: List<String>, rows: List<List<String>>): String {
        require(header.isNotEmpty()) { "A table needs at least one column" }
        rows.forEachIndexed { index, row ->
            require(row.size == header.size) {
                "Row ${index + 1} has ${row.size} cells but the header has ${header.size}"
            }
        }
        val cells = (listOf(header) + rows).map { row -> row.map(::escape) }
        val widths =
            header.indices.map { column -> maxOf(MIN_SEPARATOR_WIDTH, cells.maxOf { displayWidth(it[column]) }) }
        val separator = widths.map { "-".repeat(it) }
        return (listOf(cells.first(), separator) + cells.drop(1))
            .mapIndexed { index, row ->
                val padded = if (index == 1) row else row.mapIndexed { column, cell -> pad(cell, widths[column]) }
                padded.joinToString(separator = " | ", prefix = "| ", postfix = " |")
            }
            .joinToString("\n")
    }

    /**
     * The number of terminal columns that [text] occupies, as Prettier counts them when it aligns a table.
     *
     * @param text the cell text
     * @return the display width
     */
    fun displayWidth(text: String): Int =
        text.codePoints().toArray().sumOf { codePoint ->
            when {
                isZeroWidth(codePoint) -> 0
                isWide(codePoint) -> 2
                else -> 1
            }
        }

    private fun escape(cell: String): String = cell.replace(LINE_BREAK, " ").replace("|", "\\|")

    private fun pad(cell: String, width: Int): String = cell + " ".repeat(width - displayWidth(cell))

    private fun isZeroWidth(codePoint: Int): Boolean = Character.getType(codePoint).toByte() in ZERO_WIDTH_TYPES

    private fun isWide(codePoint: Int): Boolean =
        Character.UnicodeScript.of(codePoint) in WIDE_SCRIPTS || Character.UnicodeBlock.of(codePoint) in WIDE_BLOCKS

    private val LINE_BREAK = Regex("""\s*[\r\n]+\s*""")

    private const val MIN_SEPARATOR_WIDTH = 3

    /** The general categories of the characters that take no column: combining marks and format characters. */
    private val ZERO_WIDTH_TYPES: Set<Byte> =
        setOf(Character.NON_SPACING_MARK, Character.ENCLOSING_MARK, Character.FORMAT)

    /** The scripts whose characters take two columns: the Han ideographs, kana, Hangul and Bopomofo. */
    private val WIDE_SCRIPTS: Set<Character.UnicodeScript> =
        setOf(
            Character.UnicodeScript.HAN,
            Character.UnicodeScript.HIRAGANA,
            Character.UnicodeScript.KATAKANA,
            Character.UnicodeScript.HANGUL,
            Character.UnicodeScript.BOPOMOFO,
        )

    /**
     * The blocks whose characters take two columns besides the wide scripts: CJK punctuation, enclosed and
     * compatibility CJK forms, the full-width forms and the emoji blocks. The text of the repository is ASCII for the
     * most part; the list only has to cover what a contributor can reasonably write into a rule.
     */
    private val WIDE_BLOCKS: Set<Character.UnicodeBlock> =
        setOf(
            Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION,
            Character.UnicodeBlock.ENCLOSED_CJK_LETTERS_AND_MONTHS,
            Character.UnicodeBlock.CJK_COMPATIBILITY,
            Character.UnicodeBlock.CJK_COMPATIBILITY_FORMS,
            Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS,
            Character.UnicodeBlock.EMOTICONS,
            Character.UnicodeBlock.MISCELLANEOUS_SYMBOLS_AND_PICTOGRAPHS,
            Character.UnicodeBlock.SUPPLEMENTAL_SYMBOLS_AND_PICTOGRAPHS,
        )
}
