// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

/** Where the Qodana configuration is committed. */
internal const val QODANA_CONFIG_PATH = "qodana.yaml"

private const val EXCLUDE_KEY = "exclude:"
private const val PATHS_LINE = "    paths:"
private const val PATH_PREFIX = "      - "
private const val GLOB_CHARACTERS = "*?[]{}"
private val NAME_LINE = Regex(" {2}- name: ([A-Za-z0-9_]+)")
private val PATH_VALUE = Regex("[A-Za-z0-9_./-]+")

/** One `- name:` item of the `exclude` list, with the directory prefixes listed under its `paths:` key. */
private class ExcludeEntry(val name: String) {
    var hasPaths = false
    val paths = mutableListOf<String>()
}

/**
 * Every way the `exclude` list of `qodana.yaml` differs from the [expected] policy, which maps each allowed inspection
 * name to the exact directory prefixes it may be excluded for.
 *
 * The file is read line by line in one fixed shape, never with a YAML library, so that anchors, aliases, flow lists,
 * quoting and inline comments cannot hide an exclusion from the check. Any line outside that shape is reported by its
 * number only, never by its text.
 */
internal fun excludeProblems(text: String, expected: Map<String, List<String>>): List<String> {
    val reader = ExcludeReader()
    reader.read(text)
    return reader.problems + policyProblems(reader.entries, expected)
}

/** Reads the `exclude` section of `qodana.yaml` and collects the entries it can parse and the lines it cannot. */
private class ExcludeReader {
    val entries = mutableListOf<ExcludeEntry>()
    val problems = mutableListOf<String>()
    private var sectionSeen = false
    private var inSection = false

    fun read(text: String) {
        text.lines().forEachIndexed { index, line -> accept(line, index + 1) }
    }

    private fun accept(line: String, number: Int) {
        when {
            line.isBlank() || line.trimStart().startsWith("#") -> Unit
            line == EXCLUDE_KEY -> startSection(number)
            !line.first().isWhitespace() -> inSection = false
            inSection -> acceptEntryLine(line, number)
        }
    }

    private fun startSection(number: Int) {
        if (sectionSeen) {
            problems += "$QODANA_CONFIG_PATH:$number: a second top-level `exclude:` key"
        }
        sectionSeen = true
        inSection = true
    }

    private fun acceptEntryLine(line: String, number: Int) {
        val name = NAME_LINE.matchEntire(line)?.groupValues?.get(1)
        when {
            name != null -> entries += ExcludeEntry(name)
            line == PATHS_LINE -> acceptPathsKey(number)
            line.startsWith(PATH_PREFIX) -> acceptPath(line.removePrefix(PATH_PREFIX), number)
            else -> unsupported(number)
        }
    }

    private fun acceptPathsKey(number: Int) {
        val entry = entries.lastOrNull()
        if (entry == null || entry.hasPaths) {
            unsupported(number)
        } else {
            entry.hasPaths = true
        }
    }

    private fun acceptPath(value: String, number: Int) {
        val entry = entries.lastOrNull()?.takeIf { it.hasPaths }
        when {
            entry == null -> unsupported(number)
            value.any { it in GLOB_CHARACTERS } ->
                problems +=
                    "$QODANA_CONFIG_PATH:$number: a glob path matches nothing in this Qodana CLI; " +
                        "only directory prefixes work"
            PATH_VALUE.matches(value) -> entry.paths += value
            else -> unsupported(number)
        }
    }

    private fun unsupported(number: Int) {
        problems += "$QODANA_CONFIG_PATH:$number: unsupported form in the exclude list"
    }
}

private fun policyProblems(entries: List<ExcludeEntry>, expected: Map<String, List<String>>): List<String> {
    val problems = mutableListOf<String>()
    entries
        .groupingBy { it.name }
        .eachCount()
        .filterValues { it > 1 }
        .keys
        .sorted()
        .forEach { problems += "$QODANA_CONFIG_PATH: exclude `$it` is declared more than once" }
    for (entry in entries.distinctBy { it.name }) {
        val allowed = expected[entry.name]
        if (allowed == null) {
            problems += "$QODANA_CONFIG_PATH: exclude `${entry.name}` is not allowed"
        } else {
            problems += pathProblems(entry, allowed)
        }
    }
    val present = entries.map { it.name }.toSet()
    (expected.keys - present).sorted().forEach { problems += "$QODANA_CONFIG_PATH: exclude `$it` is missing" }
    return problems
}

private fun pathProblems(entry: ExcludeEntry, allowed: List<String>): List<String> {
    if (entry.paths.isEmpty() && allowed.isNotEmpty()) {
        return listOf(
            "$QODANA_CONFIG_PATH: exclude `${entry.name}` has no paths, so it excludes the inspection for the " +
                "whole project",
        )
    }
    val listed = entry.paths.toSet()
    return (listed - allowed.toSet()).sorted().map {
        "$QODANA_CONFIG_PATH: exclude `${entry.name}` must not cover `$it`"
    } +
        (allowed.toSet() - listed).sorted().map {
            "$QODANA_CONFIG_PATH: exclude `${entry.name}` no longer covers `$it`"
        }
}
