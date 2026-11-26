// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.CreateCourseResult
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.RegisterStudentResult
import io.github.aanbrn.courses.contracts.commands.SubscribeResult
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeResult
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.kernel.IdempotencyRejection
import io.github.aanbrn.courses.contracts.kernel.Rejection
import io.github.aanbrn.courses.contracts.kernel.RejectionCode
import io.github.aanbrn.courses.contracts.kernel.StateChangingCommand
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import java.net.URI
import java.nio.file.FileSystemAlreadyExistsException
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.name
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/**
 * The restoration of a command's outcome from the sealed result type that the command declares (RESEARCH Open Question
 * 2): the success is the declared `data object`, a rejection is built with the code it must carry, and a command whose
 * result has another shape is refused with a message that names it.
 */
class CommandOutcomesTest {
    private val outcomes = CommandOutcomes()

    @TestFactory
    fun `the success of every command is the object its result type declares`(): List<DynamicTest> =
        listOf(
                RegisterStudent::class.java to RegisterStudentResult.Registered,
                CreateCourse::class.java to CreateCourseResult.Created,
                SubscribeStudent::class.java to SubscribeResult.Subscribed,
                UnsubscribeStudent::class.java to UnsubscribeResult.Unsubscribed,
            )
            .map { (command, success) ->
                dynamicTest(command.simpleName) { outcomes.success(command) shouldBe success }
            }

    @TestFactory
    fun `a rejection of every command is the rejected case of its result type with the code`(): List<DynamicTest> =
        listOf(
                RegisterStudent::class.java to RegisterStudentResult.Rejected(REUSED),
                CreateCourse::class.java to CreateCourseResult.Rejected(REUSED),
                SubscribeStudent::class.java to SubscribeResult.Rejected(REUSED),
                UnsubscribeStudent::class.java to UnsubscribeResult.Rejected(REUSED),
            )
            .map { (command, rejection) ->
                dynamicTest(command.simpleName) { outcomes.rejected(command, REUSED) shouldBe rejection }
            }

    @Test
    fun `a rejection carries the code it was asked for`() {
        val rejection = outcomes.rejected(UnsubscribeStudent::class.java, RejectionCode("not-subscribed"))

        rejection.shouldBeInstanceOf<Rejection>().code shouldBe RejectionCode("not-subscribed")
    }

    @Test
    fun `a payload that is not a state changing command fails and names its class`() {
        val failure = shouldThrow<IllegalStateException> { outcomes.success(String::class.java) }

        failure.message.orEmpty() shouldContain "kotlin.String"
    }

    @Test
    fun `a command whose result type is not sealed fails and names the command`() {
        val failure = shouldThrow<IllegalStateException> { outcomes.success(OpenResultCommand::class.java) }

        failure.message.orEmpty() shouldContain OpenResultCommand::class.qualifiedName.orEmpty()
    }

    @Test
    fun `a command whose sealed result has no rejection case fails and names the result`() {
        SuccessOnlyResult::class.sealedSubclasses.map { it.objectInstance } shouldBe listOf(SuccessOnlyResult.Done)

        val failure = shouldThrow<IllegalStateException> { outcomes.rejected(SuccessOnlyCommand::class.java, REUSED) }

        failure.message.orEmpty() shouldContain SuccessOnlyResult::class.qualifiedName.orEmpty()
        failure.message.orEmpty() shouldContain "but has 1 and 0"
    }

    @Test
    fun `the list of state changing commands holds every command of the contracts`() {
        STATE_CHANGING_COMMANDS.shouldContainExactlyInAnyOrder(commandsOfTheContracts())
    }

    /** The classes of the commands package of the contracts that implement [StateChangingCommand]. */
    private fun commandsOfTheContracts(): List<Class<*>> {
        val packageName = RegisterStudent::class.java.packageName
        val directory = checkNotNull(RegisterStudent::class.java.classLoader.getResource(packageName.replace('.', '/')))
        return listing(directory.toURI())
            .map { it.name }
            .filter { it.endsWith(".class") && '$' !in it }
            .map { Class.forName("$packageName.${it.removeSuffix(".class")}") }
            .filter { StateChangingCommand::class.java.isAssignableFrom(it) }
    }

    /** The entries of a package directory, which is a plain directory or a directory inside a jar. */
    private fun listing(directory: URI): List<Path> =
        if (directory.scheme == "jar") {
            val jar = URI.create(directory.toString().substringBefore("!"))
            val fileSystem =
                try {
                    FileSystems.newFileSystem(jar, emptyMap<String, Any>())
                } catch (_: FileSystemAlreadyExistsException) {
                    FileSystems.getFileSystem(jar)
                }
            Files.list(fileSystem.getPath(directory.toString().substringAfter("!"))).use { it.toList() }
        } else {
            Files.list(Path.of(directory)).use { it.toList() }
        }

    /** A command whose result type is an open interface, which has no sealed cases to read. */
    data class OpenResultCommand(val id: String) : StateChangingCommand<OpenResult>

    /** An open result type. */
    interface OpenResult

    /** A command whose sealed result has a success and no rejection. */
    data class SuccessOnlyCommand(val id: String) : StateChangingCommand<SuccessOnlyResult>

    /** A sealed result with a success case only. */
    sealed interface SuccessOnlyResult {
        /** The only case. */
        data object Done : SuccessOnlyResult
    }

    private companion object {
        val REUSED = IdempotencyRejection.IDEMPOTENCY_KEY_REUSED
    }
}
