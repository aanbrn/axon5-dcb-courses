// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * Requires [value] to be a valid display name (ADR-0022): it is already trimmed, holds 1 to [maxLength] Unicode code
 * points and holds no code point that [isRefusedInName] refuses. The function refuses and never repairs, so a caller
 * trims raw text first.
 *
 * @param value the name text to check
 * @param maxLength the longest name, in Unicode code points
 * @param label what the messages call the name, without the article
 * @throws IllegalArgumentException if [value] is not a valid name
 */
internal fun requireValidName(value: String, maxLength: Int, label: String) {
    require(value == value.trim()) { "A $label must not start or end with whitespace" }
    require(value.codePointCount(0, value.length) in 1..maxLength) { "A $label must hold 1 to $maxLength characters" }
    require(value.codePoints().noneMatch(::isRefusedInName)) {
        "A $label must not contain control, invisible, unassigned or malformed characters"
    }
}

/**
 * Whether a name refuses [codePoint]: a control character (category `Cc`) or an [ignorable][isIgnorableCodePoint] code
 * point.
 */
internal fun isRefusedInName(codePoint: Int): Boolean =
    Character.getType(codePoint) == Character.CONTROL.toInt() || isIgnorableCodePoint(codePoint)
