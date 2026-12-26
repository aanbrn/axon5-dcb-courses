// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.documents

import org.gradle.api.file.FileCollection

/**
 * What an upstream record without problems says.
 *
 * @property path the repository-relative path of the record file.
 * @property id the `UP-NNNN` identifier.
 * @property title the text of the title heading.
 * @property product the `product` value.
 * @property status the `status` value.
 * @property workaround the `workaround` flag.
 * @property upstream the `upstream` links.
 * @property updated the `updated` date, or null when the record gives none.
 * @property removalCriteria the text of the section `## Removal criteria`, without blank lines around it.
 */
internal data class UpstreamRecord(
    val path: String,
    val id: String,
    val title: String,
    val product: String,
    val status: String,
    val workaround: Boolean,
    val upstream: List<String>,
    val updated: String?,
    val removalCriteria: String,
)

/**
 * The result of validating one record file.
 *
 * @property path the repository-relative path of the record file.
 * @property problems what is wrong with the record, empty when it is valid.
 * @property fileId the `UP-NNNN` derived from the file name, or null when the name is malformed.
 * @property id the `id` front matter value when it is a valid identifier.
 * @property status the `status` when it is one of the allowed values.
 * @property workaround the `workaround` flag when it is a boolean.
 * @property record what the record says, present only when it has no problems.
 */
internal data class ValidatedRecord(
    val path: String,
    val problems: List<RecordProblem>,
    val fileId: String?,
    val id: String?,
    val status: String?,
    val workaround: Boolean?,
    val record: UpstreamRecord?,
)

/**
 * The rules of one upstream record under `docs/upstream/` (UPS-01), which ADR-0013 decides.
 *
 * Every record follows the [NumberedRecordRules] with the keys and sections given here. ADR-0013 does not state the
 * types of the values: `product` and `product-version` are strings, `workaround` is `true` or `false`, `upstream` is a
 * list of strings, and `reported` and `updated` are each a date or `null`.
 */
internal object UpstreamRecordRules {
    /** The status of a record whose workaround is gone from the sources. */
    const val STATUS_WORKAROUND_REMOVED = "workaround-removed"

    /** The status of a record whose fix is released, while its workaround may still be in the sources. */
    const val STATUS_FIXED_UPSTREAM = "fixed-upstream"
    private const val PREFIX = "UP"
    private const val STATUS_OPEN = "open"
    private const val STATUS_REPORTED = "reported"
    private const val PRIOR_REPORTS = "Prior reports"
    private const val REMOVAL_CRITERIA = "Removal criteria"
    private val SETTLED = listOf(STATUS_WORKAROUND_REMOVED, "wont-fix")
    private val STATUSES = listOf(STATUS_OPEN, STATUS_REPORTED, STATUS_FIXED_UPSTREAM) + SETTLED
    private val ID = Regex("^$PREFIX-[0-9]{4}$")
    private val RULES =
        NumberedRecordRules(
            prefix = PREFIX,
            keys =
                listOf("id", "product", "product-version", "status", "workaround", "upstream", "reported", "updated"),
            sections =
                listOf(
                    "Symptom",
                    "Minimal reproduction",
                    "Root cause",
                    "Workaround",
                    REMOVAL_CRITERIA,
                    "How to verify removal",
                ),
        )

    /** Whether [value] is an `UP-NNNN` identifier. */
    fun isId(value: String): Boolean = ID.matches(value)

    /** Validates every record of [files], a file tree rooted at the repository, in the order of their paths. */
    fun validateAll(files: FileCollection): List<ValidatedRecord> = NumberedRecord.readAll(files).map(::validate)

    /**
     * What every record of [files] says, in the order of their paths, for a reader that must not miss one.
     *
     * @throws IllegalStateException when a record has problems, which `checkUpstreamRecords` reports.
     */
    fun readAll(files: FileCollection): List<UpstreamRecord> =
        validateAll(files).map { checkNotNull(it.record) { "${it.path} has problems, see checkUpstreamRecords" } }

    /**
     * Whether no release can change what happens to the workaround of [record], because it is gone or stays for good.
     * Every other status counts as unsettled, so a new one is never left out by accident.
     */
    fun isSettled(record: UpstreamRecord): Boolean = record.status in SETTLED

    private fun validate(file: NumberedRecord): ValidatedRecord {
        val problems = mutableListOf<RecordProblem>()
        val values = RULES.check(file, problems)?.let { Values(it, file.number) }
        return ValidatedRecord(
            path = file.path,
            problems = problems,
            fileId = file.number?.let(RULES::id),
            id = values?.id,
            status = values?.status,
            workaround = values?.workaround,
            record = values.takeIf { problems.isEmpty() }?.toRecord(file.path),
        )
    }

    /**
     * The front matter values of one record. Creating it validates them, the identifier in the title and the Prior
     * reports section.
     */
    private class Values(private val content: RecordContent, private val fileNumber: String?) {
        val id = idValue()
        val status = statusValue()
        val workaround = workaroundValue()
        private val product = content.text("product")
        private val upstream = upstreamValue()
        private val updated = date("updated")

        init {
            content.text("product-version")
            date("reported")
            lifecycle()
            checkTitleId()
            checkPriorReports()
        }

        /** What the record says; only a record without problems can tell. */
        fun toRecord(path: String): UpstreamRecord =
            UpstreamRecord(
                path = path,
                id = checkNotNull(id),
                title = checkNotNull(content.title).text,
                product = checkNotNull(product),
                status = checkNotNull(status),
                workaround = checkNotNull(workaround),
                upstream = checkNotNull(upstream),
                updated = updated,
                removalCriteria = checkNotNull(content.section(REMOVAL_CRITERIA)).content.joinToString("\n").trim('\n'),
            )

        private fun idValue(): String? {
            val value = content.text("id")
            val valid = value?.takeIf(::isId)
            when {
                value == null -> Unit
                valid == null ->
                    content.problem(content.line("id"), "`id` must be UP-NNNN with four digits, found `$value`")
                fileNumber != null && value != RULES.id(fileNumber) ->
                    content.problem(content.line("id"), "`id` $value does not match the file number $fileNumber")
            }
            return valid
        }

        private fun statusValue(): String? {
            val value = content.text("status")
            val valid = value?.takeIf { it in STATUSES }
            if (value != null && valid == null) {
                content.problem(
                    content.line("status"),
                    "`status` must be one of ${STATUSES.joinToString()}, found `$value`",
                )
            }
            return valid
        }

        private fun workaroundValue(): Boolean? {
            val entry = content.entry("workaround") ?: return null
            val value = (entry.value as? FrontMatter.Value.Flag)?.value
            if (value == null) content.problem(entry.line, "`workaround` must be true or false")
            return value
        }

        private fun upstreamValue(): List<String>? {
            val entry = content.entry("upstream") ?: return null
            val values = (entry.value as? FrontMatter.Value.Items)?.values
            if (values == null) {
                content.problem(entry.line, "`upstream` must be a list such as [] or [\"https://example.org\"]")
            } else {
                content.checkItems("upstream", values)
            }
            return values
        }

        /** The date of [key], or null for `null`, a missing key or an invalid value (the last two are reported). */
        private fun date(key: String): String? {
            val entry = content.entry(key) ?: return null
            return when (val value = entry.value) {
                FrontMatter.Value.Null -> null
                is FrontMatter.Value.Text if NumberedRecordRules.isDate(value.value) -> value.value
                else -> null.also { content.problem(entry.line, "`$key` must be a YYYY-MM-DD date or null") }
            }
        }

        /** A `reported` record needs the issue link and the date it was reported on. */
        private fun lifecycle() {
            if (status != STATUS_REPORTED) return
            if (upstream?.isEmpty() == true) {
                content.problem(
                    content.line("upstream"),
                    "status is $STATUS_REPORTED, so `upstream` needs at least one link",
                )
            }
            if (content.front.entries["reported"]?.value == FrontMatter.Value.Null) {
                content.problem(
                    content.line("reported"),
                    "status is $STATUS_REPORTED, so `reported` needs the date it was reported",
                )
            }
        }

        private fun checkTitleId() {
            val named = content.title?.id
            if (named != null && named != id) {
                content.problem(content.front.bodyStartLine, "the title heading names $named, but `id` is $id")
            }
        }

        /** Every valid status but `open` requires the section. */
        private fun checkPriorReports() {
            val section = content.section(PRIOR_REPORTS)
            if (section == null && status != null && status != STATUS_OPEN) {
                content.problem(
                    content.front.bodyStartLine,
                    "status is $status, so the section `## $PRIOR_REPORTS` is required: where and with " +
                        "which queries the search for an existing upstream report ran, on which day, and what it found",
                )
            }
        }
    }
}
