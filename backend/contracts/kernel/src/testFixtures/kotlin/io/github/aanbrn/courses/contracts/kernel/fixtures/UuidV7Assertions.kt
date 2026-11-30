// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel.fixtures

import io.kotest.matchers.shouldBe
import java.util.UUID

private const val UUID_VERSION_7 = 7
private const val IETF_VARIANT = 2

/**
 * Asserts that this UUID is a UUIDv7 with the IETF variant.
 *
 * Version 7 is the time-ordered layout of RFC 9562. [UUID.variant] reports the IETF (RFC 9562) variant as 2. This is
 * the one definition of "a UUIDv7" for the tests of the kernel and of the services, so a change to the rule is one
 * edit.
 */
fun UUID.shouldBeUuidV7() {
    version() shouldBe UUID_VERSION_7
    variant() shouldBe IETF_VARIANT
}

/**
 * Asserts that this text is the canonical lower-case form of a UUIDv7 with the IETF variant.
 *
 * The text is parsed and checked with [UUID.shouldBeUuidV7]. Re-rendering the parsed UUID must give back the same text,
 * which rejects upper-case and every other non-canonical spelling.
 */
fun String.shouldBeUuidV7() {
    val uuid = UUID.fromString(this)
    uuid.shouldBeUuidV7()
    uuid.toString() shouldBe this
}
