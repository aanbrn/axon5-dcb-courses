// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.qodana

import io.github.aanbrn.courses.buildlogic.childElements
import org.w3c.dom.Element

/** Where the Qodana profile is committed. */
internal const val PROFILE_PATH = ".qodana/profiles/courses.xml"

private val TOOL_ATTRIBUTES = setOf("class", "enabled", "level", "enabled_by_default")
private val OPTION_ATTRIBUTES = setOf("name", "value")

/**
 * The exact inspection profile the Qodana gate may run.
 *
 * @property name the value of the `myName` option
 * @property levels the allowed inspection tools, each with the `level` it must keep
 * @property options the exact option of every tool, keyed `<tool>.<option>`
 * @property disabled the allowed tools the profile must switch off, a subset of the keys of [levels]
 */
internal class ProfilePolicy(
    val name: String,
    val levels: Map<String, String>,
    val options: Map<String, String>,
    val disabled: Set<String>,
)

/** Every way the root element of the profile differs from [policy]. */
internal fun profileProblems(root: Element, policy: ProfilePolicy): List<String> {
    if (root.tagName != "profile") {
        return listOf("$PROFILE_PATH: the root element must be <profile>, not <${root.tagName}>")
    }
    val problems = root.attributeProblems("$PROFILE_PATH <profile>", setOf("version")).toMutableList()
    if (root.getAttribute("version") != "1.0") {
        problems += "$PROFILE_PATH: <profile> version is `${root.getAttribute("version")}`, expected `1.0`"
    }
    val (options, others) = root.childElements().partition { it.tagName == "option" }
    val (tools, unexpected) = others.partition { it.tagName == "inspection_tool" }
    problems += unexpected.map { "$PROFILE_PATH: element <${it.tagName}> is not allowed" }
    problems += nameProblems(options, policy.name)
    problems += toolsProblems(tools, policy)
    return problems
}

private fun nameProblems(options: List<Element>, expected: String): List<String> {
    val problems = mutableListOf<String>()
    val values = optionValues("$PROFILE_PATH <profile>", options, problems)
    val actual = values["myName"]
    if (actual != expected) {
        problems += "$PROFILE_PATH: the profile name is `${actual ?: "missing"}`, expected `$expected`"
    }
    (values.keys - "myName").sorted().forEach { problems += "$PROFILE_PATH: <profile> option `$it` is not allowed" }
    return problems
}

private fun optionValues(where: String, options: List<Element>, problems: MutableList<String>): Map<String, String> {
    val values = linkedMapOf<String, String>()
    for (option in options) {
        problems += option.attributeProblems("$where <option>", OPTION_ATTRIBUTES)
        val name = option.getAttribute("name")
        if (name in values) {
            problems += "$where: option `$name` is declared twice"
        }
        values[name] = option.getAttribute("value")
    }
    return values
}

private fun toolsProblems(tools: List<Element>, policy: ProfilePolicy): List<String> {
    val problems = mutableListOf<String>()
    val byName = tools.groupBy { it.getAttribute("class") }
    for ((name, elements) in byName) {
        when {
            name !in policy.levels ->
                problems +=
                    "inspection tool `$name` is not allowed; the profile may configure only " +
                        policy.levels.keys.sorted().joinToString { "`$it`" }
            elements.size > 1 -> problems += "inspection tool `$name` is declared ${elements.size} times"
            else -> problems += toolProblems(name, elements.single(), policy)
        }
    }
    (policy.levels.keys - byName.keys).sorted().forEach { problems += "inspection tool `$it` is missing" }
    return problems
}

private fun toolProblems(name: String, tool: Element, policy: ProfilePolicy): List<String> {
    val problems = tool.attributeProblems("inspection tool `$name`", TOOL_ATTRIBUTES).toMutableList()
    val state = (name !in policy.disabled).toString()
    val expectedAttributes = mapOf("enabled" to state, "enabled_by_default" to state, "level" to policy.levels[name])
    for ((attribute, expected) in expectedAttributes) {
        if (tool.hasAttribute(attribute) && tool.getAttribute(attribute) != expected) {
            problems += "inspection tool `$name`: $attribute is `${tool.getAttribute(attribute)}`, expected `$expected`"
        }
    }
    val (options, others) = tool.childElements().partition { it.tagName == "option" }
    problems += others.map { "inspection tool `$name`: element <${it.tagName}> is not allowed" }
    val actual = optionValues("inspection tool `$name`", options, problems)
    val expected = policy.options.filterKeys { it.startsWith("$name.") }.mapKeys { it.key.removePrefix("$name.") }
    problems += optionProblems(name, expected, actual)
    return problems
}

private fun optionProblems(tool: String, expected: Map<String, String>, actual: Map<String, String>): List<String> =
    (expected.keys + actual.keys).sorted().mapNotNull { option ->
        when {
            option !in actual -> "`$tool.$option` is missing"
            option !in expected -> "`$tool.$option` is not allowed"
            actual[option] != expected[option] ->
                "`$tool.$option` is `${actual[option]}`, expected `${expected[option]}`"
            else -> null
        }
    }
