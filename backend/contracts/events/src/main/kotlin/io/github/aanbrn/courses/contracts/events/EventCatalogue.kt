// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.events

import io.github.aanbrn.courses.contracts.events.diagnostics.DecisionRecorded
import kotlin.reflect.KClass

/**
 * The registry of every event class of the system, like the `Tags` registry for tag keys.
 *
 * Every class annotated with `@Event` in the production sources of this module is listed here. A Konsist rule keeps the
 * list complete (D-23), so a new event cannot be added without a golden JSON file and a tag expectation: the tests that
 * read the catalogue fail on an entry they do not know, and the rule fails on an event the catalogue does not list.
 */
object EventCatalogue {
    /** Every event class, in no particular order. */
    val all: List<KClass<*>> =
        listOf(
            CourseCreated::class,
            StudentRegistered::class,
            StudentSubscribed::class,
            StudentUnsubscribed::class,
            DecisionRecorded::class,
        )
}
