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
            .map { [command, success] ->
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
            .map { [command, rejection] ->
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
    fun `a command whose sealed result has two successes fails and counts the cases`() {
        TwoSuccessesResult::class
            .sealedSubclasses
            .shouldContainExactlyInAnyOrder(
                TwoSuccessesResult.First::class,
                TwoSuccessesResult.Second::class,
                TwoSuccessesResult.Rejected::class,
            )

        val failure = shouldThrow<IllegalStateException> { outcomes.success(TwoSuccessesCommand::class.java) }

        failure.message.orEmpty() shouldContain TwoSuccessesResult::class.qualifiedName.orEmpty()
        failure.message.orEmpty() shouldContain "but has 2 and 1"
    }

    @Test
    fun `a command whose result is a type parameter fails because the result is not a sealed type`() {
        val failure = shouldThrow<IllegalStateException> { outcomes.success(GenericResultCommand::class.java) }

        failure.message.orEmpty() shouldContain "must be a sealed type"
        failure.message.orEmpty() shouldContain GenericResultCommand::class.qualifiedName.orEmpty()
    }

    @Test
    fun `a rejection case that is an interface has no primary constructor and is not a rejection case`() {
        InterfaceRejectionResult::class
            .sealedSubclasses
            .shouldContainExactlyInAnyOrder(
                InterfaceRejectionResult.Done::class,
                InterfaceRejectionResult.Refused::class,
            )

        val failure = shouldThrow<IllegalStateException> { outcomes.success(InterfaceRejectionCommand::class.java) }

        failure.message.orEmpty() shouldContain "but has 1 and 0"
    }

    @Test
    fun `a rejection case whose constructor takes another type than a rejection code is not a rejection case`() {
        WrongParameterResult::class
            .sealedSubclasses
            .shouldContainExactlyInAnyOrder(
                WrongParameterResult.Done::class,
                WrongParameterResult.Rejected::class,
            )

        val failure = shouldThrow<IllegalStateException> { outcomes.success(WrongParameterCommand::class.java) }

        failure.message.orEmpty() shouldContain "but has 1 and 0"
    }

    @Test
    fun `a rejection case whose constructor takes two parameters is not a rejection case`() {
        TwoParametersResult::class
            .sealedSubclasses
            .shouldContainExactlyInAnyOrder(
                TwoParametersResult.Done::class,
                TwoParametersResult.Rejected::class,
            )

        val failure = shouldThrow<IllegalStateException> { outcomes.success(TwoParametersCommand::class.java) }

        failure.message.orEmpty() shouldContain "but has 1 and 0"
    }

    @Test
    fun `a rejection case without parameters is not a rejection case`() {
        NoParameterResult::class
            .sealedSubclasses
            .shouldContainExactlyInAnyOrder(
                NoParameterResult.Done::class,
                NoParameterResult.Rejected::class,
            )

        val failure = shouldThrow<IllegalStateException> { outcomes.success(NoParameterCommand::class.java) }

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

    /** A command whose sealed result declares two successes. */
    data class TwoSuccessesCommand(val id: String) : StateChangingCommand<TwoSuccessesResult>

    /** A sealed result with two success objects and a rejection. */
    sealed interface TwoSuccessesResult {
        /** The first success. */
        data object First : TwoSuccessesResult

        /** The second success. */
        data object Second : TwoSuccessesResult

        /** The rejection. */
        data class Rejected(val code: RejectionCode) : TwoSuccessesResult
    }

    /** A command whose result is a type parameter of its own class. */
    class GenericResultCommand<R : Any> : StateChangingCommand<R>

    /** A command whose rejection case is an interface. */
    data class InterfaceRejectionCommand(val id: String) : StateChangingCommand<InterfaceRejectionResult>

    /** A sealed result whose only other case is an interface, which has no primary constructor. */
    sealed interface InterfaceRejectionResult {
        /** The success. */
        data object Done : InterfaceRejectionResult

        /** A case that no constructor builds. */
        interface Refused : InterfaceRejectionResult
    }

    /** A command whose rejection case takes a text. */
    data class WrongParameterCommand(val id: String) : StateChangingCommand<WrongParameterResult>

    /** A sealed result whose other case takes a text instead of a rejection code. */
    sealed interface WrongParameterResult {
        /** The success. */
        data object Done : WrongParameterResult

        /** A case that takes a text. */
        data class Rejected(val reason: String) : WrongParameterResult
    }

    /** A command whose rejection case takes two parameters. */
    data class TwoParametersCommand(val id: String) : StateChangingCommand<TwoParametersResult>

    /** A sealed result whose other case takes a rejection code and a second parameter. */
    sealed interface TwoParametersResult {
        /** The success. */
        data object Done : TwoParametersResult

        /** A case that takes two parameters. */
        data class Rejected(val code: RejectionCode, val detail: String) : TwoParametersResult
    }

    /** A command whose other result case takes no parameter. */
    data class NoParameterCommand(val id: String) : StateChangingCommand<NoParameterResult>

    /** A sealed result whose other case is a class with an empty constructor. */
    sealed interface NoParameterResult {
        /** The success. */
        data object Done : NoParameterResult

        /**
         * A case that takes no parameter. It stays a class, not an object, because the case under test is an empty
         * primary constructor; equality is by type, as it would be for an object.
         */
        class Rejected : NoParameterResult {
            override fun equals(other: Any?): Boolean = other is Rejected

            override fun hashCode(): Int = Rejected::class.hashCode()
        }
    }

    private companion object {
        val REUSED = IdempotencyRejection.IDEMPOTENCY_KEY_REUSED
    }
}
