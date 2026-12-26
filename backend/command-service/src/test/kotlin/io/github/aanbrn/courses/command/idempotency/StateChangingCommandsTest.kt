// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command.idempotency

import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.kernel.StateChangingCommand
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import java.net.URI
import java.nio.file.FileSystemAlreadyExistsException
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.name
import org.junit.jupiter.api.Test

/**
 * The completeness of [STATE_CHANGING_COMMANDS]: it holds every command of the contracts. A command that the list
 * misses could not be found by its message type, so a resend of it over Axon Server would fail instead of returning the
 * original success (ADR-0021).
 */
class StateChangingCommandsTest {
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
}
