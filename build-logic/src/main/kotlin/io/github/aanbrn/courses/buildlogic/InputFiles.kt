// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import groovy.json.JsonException
import groovy.json.JsonSlurper
import java.io.File
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection

/**
 * Returns the one file of [files], an input that a task declares as a file collection because Gradle accepts a
 * collection whose file is missing. The task can then name the missing file itself.
 *
 * @param files the declared input, which holds one file
 * @param path the repository path of the file, used in the message
 * @param hint what to do when the file is missing, added to the message, or `null` when the path says enough
 * @throws GradleException when the file is missing
 */
internal fun requiredFile(files: ConfigurableFileCollection, path: String, hint: String? = null): File =
    files.files.singleOrNull()?.takeIf { it.isFile }
        ?: throw GradleException(listOfNotNull("$path is missing.", hint).joinToString(separator = " "))

/**
 * Parses the JSON [file]: an object becomes a [Map] and an array a [List].
 *
 * @throws GradleException when the file is not valid JSON
 */
internal fun parseJson(file: File): Any? =
    try {
        JsonSlurper().parse(file)
    } catch (e: JsonException) {
        throw GradleException("${file.name} is not valid JSON: ${e.message}", e)
    }
