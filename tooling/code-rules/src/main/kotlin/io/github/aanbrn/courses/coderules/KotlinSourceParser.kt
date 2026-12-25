// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.coderules

import org.jetbrains.kotlin.CoreEnvironmentDeprecation
import org.jetbrains.kotlin.cli.extensionsStorage
import org.jetbrains.kotlin.cli.jvm.compiler.EnvironmentConfigFiles
import org.jetbrains.kotlin.cli.jvm.compiler.KotlinCoreEnvironment
import org.jetbrains.kotlin.com.intellij.openapi.util.Disposer
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtPsiFactory

/**
 * The one place of this module that sets up the Kotlin compiler front end.
 *
 * The compiler offers its parser only through an environment whose API it marks as internal or deprecated, so the
 * set-up lives here alone and its opt-ins are the visible break point of a Kotlin upgrade: a changed API fails the
 * compilation of this file in the Renovate pull request. One environment serves the whole JVM. It is created on the
 * first parse and never disposed, because the JVMs that load this module, the test suites and `generateCatalogues`, end
 * with it.
 */
internal object KotlinSourceParser {
    private val factory: KtPsiFactory by lazy { createFactory() }

    /**
     * Parses [source].
     *
     * The parser takes a carriage return for a bad character, because the compiler removes it before it parses, so each
     * one is read as a blank. Every offset of the tree is therefore an offset of [source].
     *
     * @param source the Kotlin source text
     * @param script whether the text is a `.kts` script, which the parser reads with a different grammar
     * @return the syntax tree of the text
     */
    fun parse(source: String, script: Boolean): KtFile =
        factory.createFile(if (script) "source.kts" else "source.kt", source.replace('\r', ' '))

    @OptIn(CoreEnvironmentDeprecation::class, CompilerConfiguration.Internals::class, ExperimentalCompilerApi::class)
    private fun createFactory(): KtPsiFactory {
        val configuration = CompilerConfiguration()
        // The environment looks up compiler plugins while it is built and fails without a storage for them.
        configuration.extensionsStorage = CompilerPluginRegistrar.ExtensionStorage()
        val environment =
            KotlinCoreEnvironment.createForProduction(
                Disposer.newDisposable("KotlinSourceParser"),
                configuration,
                EnvironmentConfigFiles.JVM_CONFIG_FILES,
            )
        return KtPsiFactory(environment.project, markGenerated = false)
    }
}
