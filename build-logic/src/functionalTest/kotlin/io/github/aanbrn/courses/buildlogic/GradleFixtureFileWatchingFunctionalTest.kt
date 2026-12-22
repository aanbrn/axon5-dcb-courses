// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

import io.kotest.matchers.string.shouldContain
import java.nio.file.Path
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves that a fixture build does not watch the file system; [GradleFixture] says why.
 *
 * The assertion reads Gradle's own line about its watch mode, so a Gradle upgrade that changes its wording fails this
 * class in its own pull request.
 */
class GradleFixtureFileWatchingFunctionalTest {
    @TempDir lateinit var projectDir: Path

    @Test
    fun `a fixture build does not watch the file system`() {
        val output = GradleFixture.governance(projectDir).run("help", "--info").output

        output shouldContain "Watching the file system is configured to be disabled"
    }
}
