// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import io.github.aanbrn.courses.buildlogic.documents.UpstreamRecordRules.STATUS_WORKAROUND_REMOVED
import java.io.File
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.FileVisitDetails
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

private const val NO_VALUE = "-"

/**
 * Fails the build when the upstream records under `docs/upstream/` or the workaround markers in the sources disagree
 * (UPS-01, UPS-02).
 *
 * **Records.** Every record follows the [UpstreamRecordRules], and two records never share an `id`.
 *
 * **Markers.** A comment `UPSTREAM: UP-NNNN` next to a workaround must name an existing record, and a record whose
 * `workaround` is `true` has at least one marker unless its status is `workaround-removed`; a record with that status,
 * and a record with `workaround: false`, has none. A `wont-fix` record keeps its markers, because the workaround
 * becomes permanent (D-45). `UP-00010` and `UP-0001x` are malformed markers, not markers of another record.
 *
 * The task writes [index] from the valid records, sorted by `id`, as a Markdown table a documentation site can include
 * unchanged.
 */
@CacheableTask
abstract class UpstreamRecordCheck : DefaultTask() {

    /** The record files, the Markdown files directly in `docs/upstream/`, as a file tree rooted at the repository. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val records: ConfigurableFileCollection

    /** The text files scanned for markers, as a file tree rooted at the repository root. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val sources: ConfigurableFileCollection

    /**
     * Temporary bridge: marker IDs tolerated although no record exists yet, because the markers landed in the code
     * before the records did. An entry that has a record, or has no marker any more, is itself a problem, so the list
     * empties itself and never hides a marker for good. Empty by default.
     */
    @get:Input abstract val unrecordedMarkers: SetProperty<String>

    /** The file the sorted problems are written to; empty when records and markers agree. */
    @get:OutputFile abstract val report: RegularFileProperty

    /** The generated index of the valid records, a Markdown page with one table row per record. */
    @get:OutputFile abstract val index: RegularFileProperty

    /** Validates every record, scans the sources for markers, writes [report] and [index], and fails on problems. */
    @TaskAction
    fun check() {
        val validated = UpstreamRecordRules.validateAll(records)
        val markers = scanMarkers()
        val unrecorded = unrecordedMarkers.get()
        val problems = buildList {
            validated.flatMapTo(this) { it.problems }
            addAll(duplicateIds(validated))
            addAll(markers.problems)
            addAll(MarkerRules.consistency(validated, markers.found, unrecorded))
        }
        writeText(index.get().asFile, renderIndex(validated.mapNotNull { it.record }))
        warnAboutTolerated(markers.found, unrecorded)
        RecordProblem.failOn(
            problems = problems,
            report = report.get().asFile,
            kind = "upstream record",
            hint =
                "Every workaround carries an UPSTREAM marker naming a record in docs/upstream/, and a record " +
                    "whose workaround is gone has no marker left (UPS-01, UPS-02). Start from " +
                    "docs/templates/upstream-record.md.",
        )
    }

    private fun duplicateIds(records: List<ValidatedRecord>): List<RecordProblem> =
        NumberedRecordRules.duplicates("id", buildMap { records.forEach { r -> r.id?.let { put(r.path, it) } } })

    private fun scanMarkers(): Markers {
        val found = mutableListOf<Marker>()
        val problems = mutableListOf<RecordProblem>()
        // UPSTREAM: UP-0016 Not a lambda: detekt cannot resolve the receiver of an `Action` lambda.
        sources.asFileTree.visit(
            fun FileVisitDetails.() {
                if (!isDirectory) MarkerRules.scan(relativePath.pathString, file.readLines(), found, problems)
            },
        )
        return Markers(found, problems)
    }

    private fun warnAboutTolerated(markers: List<Marker>, unrecorded: Set<String>) {
        val tolerated = markers.filter { it.id in unrecorded }.map { it.id }.toSortedSet()
        if (tolerated.isNotEmpty()) {
            logger.warn("Tolerating markers without a record (unrecordedMarkers): {}", tolerated.joinToString())
        }
    }

    private fun writeText(file: File, text: String) {
        file.parentFile.mkdirs()
        file.writeText(text)
    }

    /** The site-ready page: a heading and one table row per record, sorted by `id`. */
    private fun renderIndex(rows: List<UpstreamRecord>): String = buildString {
        appendLine("# Upstream records")
        appendLine()
        appendLine("Generated by `checkUpstreamRecords` from `docs/upstream/`. Do not edit.")
        appendLine()
        appendLine("| ID | Title | Product | Status | Workaround | Upstream | Updated |")
        appendLine("| --- | --- | --- | --- | --- | --- | --- |")
        rows
            .sortedBy { it.id }
            .forEach { row ->
                val links = row.upstream.joinToString(", ") { cell(it) }.ifEmpty { NO_VALUE }
                val workaround = if (row.workaround) "yes" else "no"
                val title = cell(row.title)
                val product = cell(row.product)
                appendLine(
                    "| ${row.id} | $title | $product | ${row.status} | $workaround | $links | ${row.updated ?: NO_VALUE} |",
                )
            }
    }

    private fun cell(text: String): String = text.replace("|", "\\|")
}

/** One marker comment naming [id] on [line] of the file at [path]. */
private class Marker(val path: String, val line: Int, val id: String)

/** The markers found in the sources and the malformed ones reported as [problems]. */
private class Markers(val found: List<Marker>, val problems: List<RecordProblem>)

/** The marker rules, kept apart from the task so they read as one specification. */
private object MarkerRules {
    private const val MARKER = "UPSTREAM:"
    private const val UNRECORDED_PROPERTY = "unrecordedMarkers"

    /** A marker is the marker word directly after a comment opener; anything else is prose or data, never a marker. */
    private val CONTEXT = Regex("""(?:^|\s)(?://|/\*|\*|#|<!--|--)\s*""" + Regex.escape(MARKER) + "(.*)")
    private val VALID_MARKER = Regex("^ (UP-[0-9]{4})\\b")

    /** The two-way consistency of markers and records, and the hygiene of the temporary [unrecorded] list. */
    fun consistency(
        records: List<ValidatedRecord>,
        markers: List<Marker>,
        unrecorded: Set<String>,
    ): List<RecordProblem> {
        val recordIds = records.mapNotNull { it.fileId }.toSet()
        val markersById = markers.groupBy { it.id }
        return buildList {
            markers
                .filter { it.id !in recordIds && it.id !in unrecorded }
                .mapTo(this) { RecordProblem(it.path, it.line, "$MARKER ${it.id} names no record in docs/upstream/") }
            records.forEach { addAll(markerRule(it, markersById[it.fileId].orEmpty())) }
            unrecorded.sorted().forEach { addAll(unrecordedRule(it, records, markersById)) }
        }
    }

    private fun markerRule(record: ValidatedRecord, own: List<Marker>): List<RecordProblem> {
        val status = record.status
        val workaround = record.workaround
        return when {
            record.fileId == null || status == null || workaround == null -> emptyList()
            workaround && status != STATUS_WORKAROUND_REMOVED -> missingMarker(record, status, own)
            else -> {
                val reason = if (workaround) "status is $STATUS_WORKAROUND_REMOVED" else "workaround is false"
                own.map {
                    RecordProblem(
                        it.path,
                        it.line,
                        "$MARKER ${it.id} remains, but ${record.path} says $reason; remove it",
                    )
                }
            }
        }
    }

    private fun missingMarker(record: ValidatedRecord, status: String, own: List<Marker>): List<RecordProblem> =
        if (own.isEmpty()) {
            listOf(
                RecordProblem(
                    record.path,
                    0,
                    "workaround is true and status is $status, but no $MARKER ${record.fileId} marker exists; " +
                        "add it next to the workaround",
                ),
            )
        } else {
            emptyList()
        }

    private fun unrecordedRule(
        id: String,
        records: List<ValidatedRecord>,
        markersById: Map<String, List<Marker>>,
    ): List<RecordProblem> {
        val record = records.firstOrNull { it.fileId == id }
        return when {
            !UpstreamRecordRules.isId(id) ->
                listOf(RecordProblem(UNRECORDED_PROPERTY, 0, "`$id` is not an UP-NNNN identifier"))
            record != null ->
                listOf(
                    RecordProblem(UNRECORDED_PROPERTY, 0, "$id has a record (${record.path}); remove it from the list"),
                )
            markersById[id].isNullOrEmpty() ->
                listOf(RecordProblem(UNRECORDED_PROPERTY, 0, "no marker names $id any more; remove it from the list"))
            else -> emptyList()
        }
    }

    /** Adds the valid and reports the malformed markers of one source file. */
    fun scan(path: String, lines: List<String>, found: MutableList<Marker>, problems: MutableList<RecordProblem>) {
        lines.forEachIndexed { index, text ->
            val rest = if (MARKER in text) CONTEXT.find(text)?.groupValues?.get(1) else null
            if (rest != null) {
                val id = VALID_MARKER.find(rest)?.groupValues?.get(1)
                if (id != null) {
                    found += Marker(path, index + 1, id)
                } else {
                    val shown = "$MARKER${rest.trimEnd()}"
                    problems +=
                        RecordProblem(path, index + 1, "malformed marker `$shown`; write $MARKER UP-NNNN, four digits")
                }
            }
        }
    }
}
