// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.fixtures

import io.github.aanbrn.courses.command.CommandServiceConfigurationEnhancer
import io.github.aanbrn.courses.command.capture.DecisionRecorder
import io.github.aanbrn.courses.command.capture.RecordedTag
import io.github.aanbrn.courses.command.capture.registerDecisionRecorder
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.MetadataKeys
import io.github.aanbrn.courses.contracts.kernel.Tags
import io.kotest.matchers.shouldBe
import org.axonframework.eventsourcing.configuration.EventSourcingConfigurer
import org.axonframework.messaging.core.Metadata
import org.axonframework.test.fixture.AxonTestFixture

/**
 * The given-when-then fixture of the command service's decisions, on the production wiring.
 *
 * Decision tests run on an [AxonTestFixture] built from the same pieces as the service: the
 * [CommandServiceConfigurationEnhancer] (converter, tag resolver, decision capture, conflict retry) and the registered
 * command slices ([registerCommandSlices]). The events of the fixture live in an in-memory store, so a test needs no
 * container. A fixture that was wired differently from production would prove another system, which is why there is one
 * factory and no per-test wiring.
 *
 * The recorded messages of the fixture hold no tags, so a test asserts the tags and the boundary of a decision through
 * the decision record that its [CollectingDecisionRecorder] captured (see [shouldHaveAppended]).
 */
object CommandServiceFixture {

    /**
     * Creates a started fixture over the production enhancer and every command slice.
     *
     * The caller stops the fixture with [AxonTestFixture.stop] when it is done.
     *
     * @param recorder receives the decision record of every command attempt; the default discards the records
     * @return the started fixture
     */
    fun create(recorder: DecisionRecorder = DecisionRecorder {}): AxonTestFixture {
        val configurer =
            EventSourcingConfigurer.create().componentRegistry { registry ->
                registry.registerEnhancer(CommandServiceConfigurationEnhancer())
                registry.registerDecisionRecorder { recorder }
            }
        configurer.registerCommandSlices()
        return AxonTestFixture.with(configurer)
    }

    /**
     * Command metadata that carries an idempotency key, the way the BFF sends one with every state-changing command.
     *
     * @param key the key of the command; a fresh random key by default, because tests generate their own keys
     * @return metadata with the key under [MetadataKeys.IDEMPOTENCY_KEY]
     */
    fun keyed(key: IdempotencyKey = IdempotencyKey.random()): Metadata =
        Metadata.with(MetadataKeys.IDEMPOTENCY_KEY, key.toString())
}

/**
 * Asserts that the last committed decision appended exactly one event of [type], and that the domain tags of that event
 * are exactly [tags].
 *
 * This is the one definition of "the domain tags of an appended event" for every decision test: every tag of the event
 * except the one with the key [Tags.IDEMPOTENCY], compared as an exact set. The idempotency tag is excluded on purpose:
 * the idempotency mechanism adds it to every event appended in a command and asserts it separately, so the domain tag
 * sets stay exact when it does.
 *
 * @param type the stored message type with its version, such as `courses.StudentRegistered#1`
 * @param tags the expected domain tags as key to value pairs, such as `Tags.STUDENT to student.toString()`
 */
fun CollectingDecisionRecorder.shouldHaveAppended(type: String, vararg tags: Pair<String, String>) {
    (val appendedType = type, val appendedTags = tags) = committed().last().appendedEvents.single()

    appendedType shouldBe type
    appendedTags.filterNot { it.key == Tags.IDEMPOTENCY }.toSet() shouldBe
        tags.map { [key, value] -> RecordedTag(key, value) }.toSet()
}
