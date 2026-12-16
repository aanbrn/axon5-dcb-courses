// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

/**
 * The message namespaces of the system.
 *
 * Every `@Event`, `@Command` and `@Query` declares a namespace (ADR-0042), and Axon Server stores a message type as
 * `<namespace>.<Name>#<version>`. Every domain message uses [COURSES]; technical diagnostics, which are not part of the
 * business history, use [DIAGNOSTICS].
 */
object MessageNamespace {
    /** The namespace of every domain message in this system. */
    const val COURSES = "courses"

    /** The namespace of technical diagnostics, such as the published decision records. */
    const val DIAGNOSTICS = "courses-diagnostics"
}
