// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

/** Covers the tag registry, the message namespace and the rejection-code contract of the kernel. */
class KernelContractTest {

    @Test
    fun `the course tag key is the course TypeID prefix`() {
        Tags.COURSE shouldBe "course"
        Tags.COURSE shouldBe CourseId.PREFIX
    }

    @Test
    fun `the student tag key is the student TypeID prefix`() {
        Tags.STUDENT shouldBe "student"
        Tags.STUDENT shouldBe StudentId.PREFIX
    }

    @Test
    fun `the course name tag key is course-name`() {
        Tags.COURSE_NAME shouldBe "course-name"
    }

    @Test
    fun `the idempotency tag key is idempotency`() {
        Tags.IDEMPOTENCY shouldBe "idempotency"
    }

    @Test
    fun `the decision tag key is decision`() {
        Tags.DECISION shouldBe "decision"
    }

    @Test
    fun `the message namespace is courses`() {
        MessageNamespace.COURSES shouldBe "courses"
    }

    @Test
    fun `the diagnostics namespace is courses-diagnostics`() {
        MessageNamespace.DIAGNOSTICS shouldBe "courses-diagnostics"
    }

    @Test
    fun `the idempotency key metadata key is idempotencyKey`() {
        MetadataKeys.IDEMPOTENCY_KEY shouldBe "idempotencyKey"
    }

    @Test
    fun `the command fingerprint metadata key is commandFingerprint`() {
        MetadataKeys.COMMAND_FINGERPRINT shouldBe "commandFingerprint"
    }

    @Test
    fun `the command id metadata key is commandId`() {
        MetadataKeys.COMMAND_ID shouldBe "commandId"
    }

    @Test
    fun `the attempt metadata key is attempt`() {
        MetadataKeys.ATTEMPT shouldBe "attempt"
    }

    @Test
    fun `a kebab-case rejection code keeps its value and prints as that value`() {
        val code = RejectionCode("course-full")

        code.value shouldBe "course-full"
        code.toString() shouldBe "course-full"
    }

    @Test
    fun `a rejection code with a single word and digits is accepted`() {
        RejectionCode("limit2").value shouldBe "limit2"
    }

    @Test
    fun `an empty rejection code is rejected`() {
        shouldThrow<IllegalArgumentException> { RejectionCode("") }
    }

    @Test
    fun `a rejection code with upper-case letters or spaces is rejected`() {
        shouldThrow<IllegalArgumentException> { RejectionCode("Course Full") }
        shouldThrow<IllegalArgumentException> { RejectionCode("Course-full") }
    }

    @Test
    fun `a rejection code with a leading hyphen is rejected`() {
        shouldThrow<IllegalArgumentException> { RejectionCode("-full") }
    }

    @Test
    fun `a rejection code with a doubled or trailing hyphen is rejected`() {
        shouldThrow<IllegalArgumentException> { RejectionCode("course--full") }
        shouldThrow<IllegalArgumentException> { RejectionCode("course-") }
    }

    @Test
    fun `a rejection exposes its code through the shared contract`() {
        val rejection =
            object : Rejection {
                override val code = RejectionCode("course-full")
            }

        rejection.code shouldBe RejectionCode("course-full")
    }
}
