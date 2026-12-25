// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import java.util.Locale
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Fails the build when an architecture decision record under `docs/adr/` breaks the MADR front matter, numbering or
 * structure rules (DOC-03, D-38), which the comment in `docs/templates/adr.md` states. The template itself is never
 * checked.
 *
 * Every Markdown file directly in `docs/adr/` is an ADR and follows the [NumberedRecordRules]. The template does not
 * state that `decision-makers`, `consulted` and `informed` are a string or a list of strings, that `decision-makers` is
 * not empty, or that a `superseded by` status names another ADR.
 *
 * The task collects every problem of every file before it fails with one exception.
 */
@CacheableTask
abstract class AdrCheck : DefaultTask() {

    /** The ADR files, the Markdown files directly in `docs/adr/`, as a file tree rooted at the repository. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val adrs: ConfigurableFileCollection

    /** The file the sorted problems are written to; empty when every ADR follows the rules. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** Validates every ADR, writes [report] and fails with every problem found. */
    @TaskAction
    fun check() {
        RecordProblem.failOn(
            problems = AdrRules.validate(NumberedRecord.readAll(adrs)),
            report = report.get().asFile,
            kind = "ADR",
            hint =
                "Every ADR in docs/adr/ is named NNNN-<slug>.md, numbered from 0001 without gaps, and follows " +
                    "docs/templates/adr.md (DOC-03).",
        )
    }
}

/** The rules that only ADRs have, kept apart from the task so they read as one specification. */
private object AdrRules {
    private const val DIRECTORY = "docs/adr"
    private const val STATUS_SUPERSEDED_PREFIX = "superseded by ADR-"
    private val STATUSES = listOf("proposed", "accepted", "rejected", "deprecated")
    private val SUPERSEDED = Regex("^superseded by ADR-([0-9]{4})$")
    private val REQUIRED_KEYS = listOf("status", "date", "decision-makers")
    private val OPTIONAL_KEYS = listOf("consulted", "informed")
    private val RULES =
        NumberedRecordRules(
            prefix = "ADR",
            keys = REQUIRED_KEYS + OPTIONAL_KEYS,
            sections = listOf("Context and Problem Statement", "Considered Options", "Decision Outcome"),
        )

    fun validate(adrs: List<NumberedRecord>): List<RecordProblem> {
        val numbers = buildMap { adrs.forEach { adr -> adr.number?.let { put(adr.path, it) } } }
        val known = numbers.values.toSet()
        return buildList {
            adrs.forEach { validate(it, known, this) }
            addAll(NumberedRecordRules.duplicates("number", numbers))
            addAll(gaps(known))
        }
    }

    private fun validate(adr: NumberedRecord, known: Set<String>, problems: MutableList<RecordProblem>) {
        val content = RULES.check(adr, problems) ?: return
        checkTitleNumber(content, adr.number)
        Metadata(content, adr.number, known).validate()
    }

    private fun checkTitleNumber(content: RecordContent, number: String?) {
        val named = content.title?.id
        if (named != null && number != null && named != RULES.id(number)) {
            content.problem(
                content.front.bodyStartLine,
                "the title heading names $named, but the file name says $number",
            )
        }
    }

    /** Reports `0000`, and every number below the highest that has no file. */
    private fun gaps(known: Set<String>): List<RecordProblem> {
        val numbers = known.map { it.toInt() }
        val zero =
            if (0 in numbers) listOf(RecordProblem(DIRECTORY, 0, "ADR numbers start at 0001, not 0000"))
            else emptyList()
        val highest = numbers.maxOrNull() ?: 0
        val missing =
            (1..highest)
                .filter { it !in numbers }
                .map { number ->
                    val name = "%04d".format(Locale.ROOT, number)
                    RecordProblem(DIRECTORY, 0, "ADR-$name is missing; numbering runs from 0001 without gaps")
                }
        return zero + missing
    }

    /** Validates the front matter values of the ADR whose file name carries [number]. */
    private class Metadata(
        private val content: RecordContent,
        private val number: String?,
        private val known: Set<String>,
    ) {
        fun validate() {
            status()
            date()
            people("decision-makers", required = true)
            OPTIONAL_KEYS.forEach { people(it, required = false) }
        }

        private fun status() {
            val value = content.text("status") ?: return
            if (value in STATUSES) return
            val line = content.line("status")
            when (val target = SUPERSEDED.matchEntire(value)?.groupValues?.get(1)) {
                null ->
                    content.problem(
                        line,
                        "`status` must be one of ${STATUSES.joinToString()}, or `${STATUS_SUPERSEDED_PREFIX}NNNN`, " +
                            "found `$value`",
                    )
                number -> content.problem(line, "`status` makes ADR-$target supersede itself")
                !in known ->
                    content.problem(line, "`status` names ADR-$target, but no docs/adr/$target-<slug>.md exists")
            }
        }

        private fun date() {
            val value = content.text("date") ?: return
            if (!NumberedRecordRules.isDate(value)) {
                content.problem(content.line("date"), "`date` must be a valid YYYY-MM-DD date, found `$value`")
            }
        }

        /** A string or a list of strings; [required] keys must also be present and hold at least one person. */
        private fun people(key: String, required: Boolean) {
            val entry = (if (required) content.entry(key) else content.front.entries[key]) ?: return
            val names =
                when (val value = entry.value) {
                    is FrontMatter.Value.Text -> listOf(value.value)
                    is FrontMatter.Value.Items -> value.values
                    else -> null.also { content.problem(entry.line, "`$key` must be a string or a list of strings") }
                } ?: return
            content.checkItems(key, names)
            if (required && names.isEmpty()) content.problem(entry.line, "`$key` is empty")
        }
    }
}
