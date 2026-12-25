// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.coverage

/**
 * The coverage policy of the backend (TEST-08, D-32): which classes form the high tier, which classes are excluded, and
 * the line and branch bounds of both scopes.
 *
 * Two scopes are measured. The whole backend is every class of the aggregated Kover report that is not excluded. The
 * high tier is the decision logic and the correctness mechanisms inside it: the command slices, decision capture,
 * conflict retry, idempotency, the tag resolver and the valid-by-construction kernel types.
 *
 * Rules that cannot be bent:
 * - Exclusions always win. A class that matches a pattern of [EXCLUDED_CLASSES] is outside both scopes even when it
 *   also matches a pattern of [HIGH_TIER_CLASSES].
 * - Exclusions are by package or class pattern only and each has its reason in [EXCLUDED_CLASSES]; no exclusion
 *   annotation exists anywhere, so code cannot opt itself out.
 * - The bounds only move up. A first measurement may justify raising one, never lowering one.
 * - Coverage is never bought with tests that execute code without asserting its behaviour.
 */
object CoverageTiers {
    /** Minimum line coverage of the high tier, in percent. */
    const val HIGH_LINE = 95

    /** Minimum branch coverage of the high tier, in percent. */
    const val HIGH_BRANCH = 90

    /** Minimum line coverage of the whole backend, in percent. */
    const val ALL_LINE = 80

    /** Minimum branch coverage of the whole backend, in percent. */
    const val ALL_BRANCH = 70

    private const val ROOT = "io.github.aanbrn.courses"

    /**
     * The class patterns of the high tier, in the syntax of Kover class filters: fully qualified JVM class names in
     * which `*` stands for any characters and `?` for one.
     */
    val HIGH_TIER_CLASSES: List<String> =
        listOf(
            "$ROOT.command.slice.*",
            "$ROOT.command.capture.*",
            "$ROOT.command.retry.*",
            "$ROOT.command.idempotency.*",
            "$ROOT.command.KotlinTagResolver*",
            "$ROOT.contracts.kernel.CourseName*",
            "$ROOT.contracts.kernel.Capacity*",
            "$ROOT.contracts.kernel.StudentName*",
            "$ROOT.contracts.kernel.IdempotencyKey*",
            "$ROOT.contracts.kernel.TypeId*",
            "$ROOT.contracts.kernel.CourseId*",
            "$ROOT.contracts.kernel.StudentId*",
        )

    /** The excluded class patterns, each with the reason it is excluded, in the syntax of [HIGH_TIER_CLASSES]. */
    val EXCLUDED_CLASSES: Map<String, String> =
        mapOf(
            "$ROOT.command.CommandServiceApplication*" to
                "The Spring Boot entry point: it only starts the context, which the component and integration " +
                    "suites do by starting it.",
            "$ROOT.command.CommandServiceConfiguration" to
                "Spring wiring: bean declarations with no logic, proven by the component test that starts the context.",
            "$ROOT.command.CommandServiceConfiguration$*" to
                "Spring wiring: the nested classes and lambdas of the configuration, proven the same way.",
            "$ROOT.command.CommandServiceConfigurationEnhancer*" to
                "Axon wiring: it registers components with the Axon configuration, proven by the component test.",
            "$ROOT.*.fixtures.*" to "Test fixtures: helpers that the tests use, not code of the backend.",
        )
}
