// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.architecture.catalogue

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test

/**
 * [Requirements] reads the requirement lines of `.planning/REQUIREMENTS.md`, which the business-rule catalogue joins to
 * the tests that carry a requirement ID (D-31, TEST-15).
 */
class RequirementsTest {
    @Test
    fun `a checked and an unchecked requirement line are read into ID, status and text`() {
        val requirements =
            Requirements.parse(
                """
                ### Subscriptions

                - [x] **SUBS-05**: Course capacity is never exceeded, even under concurrent attempts
                - [ ] **WAIT-01**: Subscribing to a full course places the student on the waiting list
                """
                    .trimIndent(),
            )

        requirements shouldBe
            listOf(
                Requirement(
                    "SUBS-05",
                    complete = true,
                    text = "Course capacity is never exceeded, even under concurrent attempts",
                ),
                Requirement(
                    "WAIT-01",
                    complete = false,
                    text = "Subscribing to a full course places the student on the waiting list",
                ),
            )
    }

    @Test
    fun `requirements are grouped under the section heading that precedes them, in file order`() {
        val sections =
            Requirements.sections(
                """
                ## v1 Requirements

                ### Courses

                - [ ] **COURSE-01**: Admin can create a course

                ### Students

                - [x] **STUD-02**: Commands referencing a non-existent student are rejected
                - [ ] **STUD-01**: Admin can register a student
                """
                    .trimIndent(),
            )

        sections.map { it.title } shouldBe listOf("Courses", "Students")
        sections.map { section -> section.requirements.map { it.id } } shouldBe
            listOf(listOf("COURSE-01"), listOf("STUD-02", "STUD-01"))
    }

    @Test
    fun `a deferred requirement without a checkbox is read as not complete`() {
        val requirements =
            Requirements.parse(
                """
                ### Security

                - **AUTH-01**: User authenticates via OAuth2
                """
                    .trimIndent(),
            )

        requirements shouldBe listOf(Requirement("AUTH-01", complete = false, text = "User authenticates via OAuth2"))
    }

    @Test
    fun `the traceability table and other prose are ignored`() {
        val requirements =
            Requirements.parse(
                """
                ### Subscriptions

                - [x] **SUBS-01**: Student can subscribe to a course with a free seat

                ## Traceability

                | Requirement | Phase   | Status   |
                | ----------- | ------- | -------- |
                | SUBS-01     | Phase 3 | Complete |
                | SUBS-02     | Phase 3 | Pending  |

                Some prose that mentions **SUBS-03** in passing.
                """
                    .trimIndent(),
            )

        requirements.map { it.id } shouldBe listOf("SUBS-01")
    }

    @Test
    fun `a duplicate requirement ID is rejected and named`() {
        val failure =
            shouldThrow<IllegalArgumentException> {
                Requirements.parse(
                    """
                    ### Subscriptions

                    - [x] **SUBS-01**: Student can subscribe
                    - [ ] **SUBS-01**: Student can subscribe, again
                    """
                        .trimIndent(),
                )
            }

        failure.message.orEmpty() shouldContain "SUBS-01"
    }

    @Test
    fun `an ID that is not upper-case letters, a hyphen and two digits is rejected and named`() {
        listOf("SUBS-5", "subs-05", "SUBS-005", "SUBS05").forEach { id ->
            val failure =
                shouldThrow<IllegalArgumentException> {
                    Requirements.parse("### Subscriptions\n\n- [ ] **$id**: Some rule")
                }

            failure.message.orEmpty() shouldContain id
        }
    }

    @Test
    fun `a requirement line before any section heading is rejected`() {
        shouldThrow<IllegalArgumentException> { Requirements.parse("- [ ] **SUBS-01**: Some rule") }
    }
}
