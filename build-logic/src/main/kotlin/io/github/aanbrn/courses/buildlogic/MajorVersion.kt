// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

/**
 * Reads the major version out of a version text.
 *
 * The text is trimmed and cut at its first dot, so `25`, `25` followed by a line break, and `25.0.1` all mean 25.
 *
 * @param text the version text
 * @return the major version, or `null` when the part before the first dot is not a number
 */
internal fun majorVersionOrNull(text: String): Int? = text.trim().substringBefore('.').toIntOrNull()
