// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import java.time.DateTimeException
import java.time.LocalDate
import org.gradle.api.file.FileCollection
import org.gradle.api.file.FileVisitDetails

/** One record file: its repository-relative [path] and [lines]. */
internal class NumberedRecord(val path: String, val lines: List<String>) {
    /** The four-digit number of the file name, or null when the name is malformed. */
    val number: String? = FILE_NAME.matchEntire(path.substringAfterLast('/'))?.groupValues?.get(1)

    /** Reads record files. */
    companion object {
        private val FILE_NAME = Regex("^([0-9]{4})-[a-z0-9-]+\\.md$")

        /** Reads [files], a file tree rooted at the repository, in the order of their paths. */
        fun readAll(files: FileCollection): List<NumberedRecord> {
            val records = mutableListOf<NumberedRecord>()
            // UPSTREAM: UP-0016 Not a lambda: detekt cannot resolve the receiver of an `Action` lambda.
            files.asFileTree.visit(
                fun FileVisitDetails.() {
                    if (!isDirectory) records += NumberedRecord(relativePath.pathString, file.readLines())
                },
            )
            return records.sortedBy { it.path }
        }
    }
}

/**
 * The rules that every kind of numbered record follows.
 *
 * **File.** A record is named `NNNN-<slug>.md`: four digits, a lowercase slug. Its identifier is the prefix of its kind
 * and the number.
 *
 * **Front matter.** The block is read by the [FrontMatter] subset parser, and a block outside that subset fails. So
 * does a key that the kind does not have. Where a rule reads a key, a value of a type that the key does not take, a
 * blank string and a blank item of a list fail, and a date is a day of the calendar written as `YYYY-MM-DD`. A missing
 * key fails too, unless the kind reads it only from [RecordContent.front].
 *
 * **Structure.** The first level-1 heading is `# <prefix>-NNNN: <title>`, and the level-2 sections of the kind exist
 * and are not empty. [MarkdownOutline] decides what a heading is.
 *
 * **Uniqueness.** No two records of a kind share the value that identifies them.
 *
 * What the values of the keys and the number in the title must be differs between the kinds, so each kind checks that
 * on the [RecordContent] that [check] returns.
 *
 * @param prefix what stands before the number in the identifier of a record, such as `ADR`.
 * @param keys the front matter keys a record may have.
 * @param sections the level-2 sections a record must have.
 */
internal class NumberedRecordRules(
    private val prefix: String,
    private val keys: List<String>,
    private val sections: List<String>,
) {
    private val title = Regex("^($prefix-[0-9]{4}): (\\S.*)$")

    /**
     * Adds what is wrong with the file name, the front matter keys, the title heading and the sections of [record] to
     * [problems] and returns its content, or null when its front matter cannot be read.
     */
    fun check(record: NumberedRecord, problems: MutableList<RecordProblem>): RecordContent? {
        if (record.number == null) {
            problems +=
                RecordProblem(record.path, 0, "the file name must match NNNN-<slug>.md: four digits, a lowercase slug")
        }
        val front =
            try {
                FrontMatter.parse(record.path, record.lines)
            } catch (failure: FrontMatter.Failure) {
                problems += RecordProblem(record.path, failure.line, "unsupported front matter: ${failure.reason}")
                return null
            }
        return RecordContent(record.path, front, title, problems).also(::checkShape)
    }

    /** The identifier of the record whose file name carries [number], such as `ADR-0001`. */
    fun id(number: String): String = "$prefix-$number"

    private fun checkShape(content: RecordContent) {
        content.front.entries
            .filterKeys { it !in keys }
            .forEach { (key, entry) -> content.problem(entry.line, "unknown front matter key `$key`") }
        if (content.title == null) {
            content.problem(content.front.bodyStartLine, "missing the title heading `# $prefix-NNNN: <title>`")
        }
        sections.forEach { name ->
            if (content.section(name) == null) {
                content.problem(content.front.bodyStartLine, "missing the section `## $name`")
            }
        }
    }

    /** The rules that do not depend on the kind of a record. */
    companion object {
        private val DATE = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")

        /** Whether [value] is a day of the calendar written as `YYYY-MM-DD`. */
        fun isDate(value: String): Boolean =
            DATE.matches(value) &&
                try {
                    LocalDate.parse(value)
                    true
                } catch (_: DateTimeException) {
                    false
                }

        /**
         * Reports every record of a group that shares one value, naming all the others.
         *
         * @param name what the value is, for the message.
         * @param values the value of each record by the path of its file; a record without one is left out.
         * @return one problem for each record that shares its value.
         */
        fun duplicates(name: String, values: Map<String, String>): List<RecordProblem> =
            values.keys
                .groupBy { values.getValue(it) }
                .filterValues { it.size > 1 }
                .flatMap { (value, paths) ->
                    paths.map { path ->
                        RecordProblem(path, 0, "duplicate $name $value, also in ${(paths - path).joinToString()}")
                    }
                }
    }
}

/**
 * The parsed content of one record, through which the rules read it and report what they find.
 *
 * @param path the repository-relative path of the record file.
 * @property front the parsed front matter and the body of the record.
 * @param titleForm the form of the title heading, with the identifier and the text as its two groups.
 * @param problems where [problem] adds what it is told.
 */
internal class RecordContent(
    private val path: String,
    val front: FrontMatter.Result,
    titleForm: Regex,
    private val problems: MutableList<RecordProblem>,
) {
    private val headings = MarkdownOutline.headings(front.body, front.bodyStartLine)

    /** The identifier and the text of the title heading, or null when the heading is missing or malformed. */
    val title: Title? =
        headings
            .firstOrNull { it.level == 1 }
            ?.let { titleForm.matchEntire(it.text) }
            ?.destructured
            ?.let { (id, text) -> Title(id, text) }

    /** The title heading `# <id>: <text>`. */
    class Title(val id: String, val text: String)

    /** Reports [message] on [line] of the record, or on the whole file when [line] is 0. */
    fun problem(line: Int, message: String) {
        problems += RecordProblem(path, line, message)
    }

    /** The line of [key], or 0 when it is missing. */
    fun line(key: String): Int = front.entries[key]?.line ?: 0

    /** The entry of [key], or null when it is missing, which is reported. */
    fun entry(key: String): FrontMatter.Entry? =
        front.entries[key].also { if (it == null) problem(0, "missing front matter key `$key`") }

    /** The string value of [key], or null when it is missing, not a string or blank, which is reported. */
    fun text(key: String): String? {
        val entry = entry(key) ?: return null
        val value = (entry.value as? FrontMatter.Value.Text)?.value
        return when {
            value == null -> null.also { problem(entry.line, "`$key` must be a string") }
            value.isBlank() -> null.also { problem(entry.line, "`$key` is empty") }
            else -> value
        }
    }

    /** Reports a blank item among [items], the list that [key] holds. */
    fun checkItems(key: String, items: List<String>) {
        if (items.any { it.isBlank() }) problem(line(key), "`$key` has an empty item")
    }

    /**
     * The level-2 section [name], or null when it is missing. An empty section is reported here; a missing one is left
     * to the caller.
     */
    fun section(name: String): MarkdownOutline.Heading? =
        headings
            .firstOrNull { it.level == 2 && it.text == name }
            ?.also { if (it.content.all(String::isBlank)) problem(it.line, "the section `## $name` is empty") }
}
