// SPDX-License-Identifier: MIT
import io.github.aanbrn.courses.buildlogic.ExecutableOnPath
import io.github.aanbrn.courses.buildlogic.diagrams.CheckDiagrams
import io.github.aanbrn.courses.buildlogic.diagrams.DiagramVariant
import io.github.aanbrn.courses.buildlogic.diagrams.RenderDiagrams
import io.github.aanbrn.courses.buildlogic.formatting.GitIgnoredPaths
import io.github.aanbrn.courses.buildlogic.formatting.VerifyFormatterBinary
import io.github.aanbrn.courses.buildlogic.formatting.VerifyNodeVersion
import io.github.aanbrn.courses.buildlogic.images.ComposeVersions
import io.github.aanbrn.courses.buildlogic.images.GenerateComposeVersions
import io.github.aanbrn.courses.buildlogic.readJavaMajorVersion
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.jvm.toolchain.JavaLanguageVersion

plugins {
    base
    id("com.diffplug.spotless")
}

val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()

// Directories that are generated, vendored or owned by another tool. `.planning` and `.claude` are
// owned by GSD, which would otherwise fail `spotlessCheck` on every generated document.
// `.gsd` holds GSD's self-ignored runtime state, such as dispatch sentinels.
// `gradle-user-home` and `profile-out*` are written into the project by gradle-profiler.
// Untracked files that git ignores are skipped as well (`gitIgnored` below); tracked files are always formatted.
// `LICENSES` holds the verbatim licence texts, `config/vale/styles/Google` the byte for byte copy of a vendored Vale
// style (config/vale/README.md) and `config/json-schemas/claude-code-settings.json` the byte for byte copy of the
// SchemaStore schema that its pin file records, so a formatter must never touch any of them.
val excludedDirectoryNames =
    listOf(
        "build",
        ".gradle",
        ".kotlin",
        "node_modules",
        ".git",
        ".idea",
        ".planning",
        ".claude",
        ".gsd",
        ".mise",
        "gradle-user-home",
        "profile-out*",
    )
val excluded =
    excludedDirectoryNames.map { "**/$it/**" } +
        listOf(
            "gradle/wrapper/**",
            "LICENSES/**",
            "config/vale/styles/Google/**",
            "config/json-schemas/claude-code-settings.json",
        )

/** The absolute path of [name] on the build's `PATH`, absent when the executable is not installed. */
fun executableOnPath(name: String): Provider<String> =
    providers.of(ExecutableOnPath::class.java) { parameters.executableName.set(name) }

// The untracked paths that git ignores, for example the `.playwright-mcp` directory of a Playwright MCP session.
// They are read once, at configuration, because Spotless needs a concrete file tree, as `taploPath.get()` below
// does. The value source leaves out the directories that are excluded by name already, so build outputs never
// change it, and it is empty outside the root of a git work tree, where only the static exclusions apply.
val gitIgnored: List<String> =
    providers
        .of(GitIgnoredPaths::class.java) {
            parameters.gitExecutable.set(executableOnPath("git"))
            parameters.workTree.set(layout.projectDirectory)
            parameters.coveredDirectoryNames.set(excludedDirectoryNames)
        }
        .get()

/**
 * Selects the repository files matching [globs] outside the [excluded] directories and the untracked [gitIgnored]
 * paths. A tracked file is always selected, even one that `.gitignore` matches.
 *
 * A FileTree is used because a string glob starting with `**` makes Spotless touch `Project.layout` on subprojects,
 * which isolated projects forbid.
 */
fun sources(vararg globs: String): FileTree =
    layout.projectDirectory.asFileTree.matching {
        include(*globs)
        exclude(excluded)
        exclude(gitIgnored)
    }

// `node` is resolved once from the build's `PATH` through `ExecutableOnPath`. The same path goes
// to `verifyNodeVersion` and to Spotless's Prettier step, so the guard checks the binary that
// formats. The environment provides the version named in `.nvmrc` (mise locally, setup-node in CI).
val nodePath = executableOnPath("node")
val verifyNodeVersion =
    tasks.register<VerifyNodeVersion>("verifyNodeVersion") {
        group = "verification"
        description = "Fails when the node on the build's PATH is not the major version .nvmrc names."
        nvmrc.set(layout.projectDirectory.file(".nvmrc"))
        executable.set(nodePath)
        output.set(layout.buildDirectory.file("verifyNodeVersion/node-major.txt"))
        // The result depends on the environment, not on declared inputs, so it is checked on every
        // build.
        outputs.upToDateWhen { false }
    }

// Spotless runs the formatter binaries pinned in `mise.toml`. They are resolved from the build's
// `PATH` through `ExecutableOnPath`, like `node`. A missing binary fails only the formatting tasks
// of that file type, with a `mise install` hint, never the configuration, so a Gradle run that does
// not format (such as the CodeQL compile) works without mise. An empty string means not found.
val taploConfig = layout.projectDirectory.file(".taplo.toml")
val taploPath = executableOnPath("taplo").orElse("")
val shfmtPath = executableOnPath("shfmt").orElse("")

/** Registers the task that checks that the formatter binary [tool], found at [path], runs. */
fun registerBinaryCheck(tool: String, path: Provider<String>) =
    tasks.register<VerifyFormatterBinary>("verify${tool.replaceFirstChar { it.uppercase() }}") {
        group = "verification"
        description = "Fails with a mise install hint when the $tool formatter binary is missing from the build's PATH."
        toolName.set(tool)
        executable.set(path)
        output.set(layout.buildDirectory.file("verify-formatter-binary/$tool.txt"))
        // The result depends on the environment, not on declared inputs, so it is checked on every
        // build.
        outputs.upToDateWhen { false }
    }

val verifyTaplo = registerBinaryCheck("taplo", taploPath)
val verifyShfmt = registerBinaryCheck("shfmt", shfmtPath)

// The one tracked file under `.claude` that is project-owned; the rest of `.claude` and all of
// `.planning` belong to GSD and stay outside the formatting contract.
val claudeSettings: FileTree = layout.projectDirectory.asFileTree.matching { include(".claude/settings.json") }

// The one line-width limit of every formatter. The same value is `max_line_length` in
// `.editorconfig`, `printWidth` in `.prettierrc.yaml` and `column_width` in `.taplo.toml`. detekt
// `MaxLineLength` (140) is only a backstop for lines that no formatter can break.
val maxLineWidth = 120

spotless {
    kotlin {
        target(sources("**/*.kt"))
        ktfmt(libs.versions.ktfmt.get()).kotlinlangStyle().configure { it.setMaxWidth(maxLineWidth) }
        licenseHeaderFile("config/spotless/license-header.txt")
    }
    kotlinGradle {
        target(sources("**/*.kts"))
        ktfmt(libs.versions.ktfmt.get()).kotlinlangStyle().configure { it.setMaxWidth(maxLineWidth) }
        // The delimiter matches the first line that is neither a comment nor blank, so the header
        // lands above the first statement.
        licenseHeaderFile("config/spotless/license-header.txt", "[^/\\s]")
    }
    format("prettier") {
        target(
            sources("**/*.json", "**/*.json5", "**/*.yml", "**/*.yaml", "**/*.md"),
            claudeSettings,
        )
        val prettier = prettier(mapOf("prettier" to libs.versions.prettier.get())).configFile(".prettierrc.yaml")
        // Only the node is set: Spotless takes npm from the same directory when it is there, and
        // starts it with that directory first on `PATH`, so npm and Prettier's server run this
        // node.
        nodePath.orNull?.let { prettier.nodeExecutable(it) }
    }
    format("toml") {
        target(sources("**/*.toml"))
        // `mise.lock` is generated and its extension is `.lock`, so it is never matched. Spotless
        // hashes the executable when the configuration cache is stored, so a missing taplo is
        // replaced by an existing file that is never run: `verifyTaplo` fails first, with the hint.
        nativeCmd(
            "taplo",
            taploPath.get().ifEmpty { taploConfig.asFile.absolutePath },
            listOf("fmt", "--config", taploConfig.asFile.absolutePath, "-"),
        )
    }
    shell {
        target(sources("**/*.sh"))
        // The version is pinned once, in `mise.toml`; `*` accepts whatever that provides.
        // The fallback name is never run: `verifyShfmt` fails first, and the value source is
        // re-checked on every build.
        shfmt("*").pathToExe(shfmtPath.get().ifEmpty { "shfmt" })
        // The delimiter matches the first line that is not an SPDX line, so only the SPDX line is
        // managed, and the shebang is skipped so that the header lands on line 2.
        // REUSE-IgnoreStart
        licenseHeaderFile(
                "config/spotless/license-header-shell.txt",
                "^(?!# SPDX-License-Identifier: )",
            )
            // REUSE-IgnoreEnd
            .skipLinesMatching("^#!.+?$")
    }
    // Plain-text files that have no type-specific formatter get whitespace and final-newline checks only; REUSE covers
    // their licence.
    format("misc") {
        target(
            sources(
                    "**/*.properties",
                    "**/*.scenarios",
                    "**/*.txt",
                    ".editorconfig",
                    ".gitattributes",
                    ".gitignore",
                    ".nvmrc",
                    ".java-version",
                    ".vale.ini",
                    ".env.example",
                    "NOTICE",
                    "governance/gsd-version",
                )
                .matching { exclude("gradle/gradle-daemon-jvm.properties") },
        )
        trimTrailingWhitespace()
        endWithNewline()
        leadingTabsToSpaces(2)
    }
}

// The binary and its version, and the configuration file the tool reads, are inputs of every TOML
// and shell task, so a cached result never survives a change to either.
val editorConfig = layout.projectDirectory.file(".editorconfig")

tasks
    .matching { it.name.startsWith("spotlessToml") }
    .configureEach {
        inputs.files(verifyTaplo.flatMap { it.output })
        inputs.file(taploConfig).withPropertyName("taploConfig").withPathSensitivity(PathSensitivity.RELATIVE)
    }

tasks
    .matching { it.name.startsWith("spotlessShell") }
    .configureEach {
        inputs.files(verifyShfmt.flatMap { it.output })
        inputs.file(editorConfig).withPropertyName("editorConfig").withPathSensitivity(PathSensitivity.RELATIVE)
    }

// The verified Node major is an input of every Prettier task, so a cached result never survives a
// Node switch.
tasks
    .matching { it.name.startsWith("spotlessPrettier") }
    .configureEach { inputs.files(verifyNodeVersion.flatMap { it.output }) }

// The container images of the version catalog reach Docker Compose through the committed `compose/versions.env`
// (INFRA-09, D-23). `checkComposeVersions` (courses.governance) fails `check` when that file is stale. The image set
// comes from `ComposeVersions.images`, the function `checkComposeVersions` uses too. The catalog is read here, outside
// the task action, because `the` inside it would look the extension up on the task.
val composeImages = ComposeVersions.images(the<VersionCatalogsExtension>().named("libs"))

tasks.register<GenerateComposeVersions>("generateComposeVersions") {
    group = "build setup"
    description = "Writes compose/versions.env from the image references in the version catalog."
    images.set(composeImages)
    target.set(layout.projectDirectory.file("compose/versions.env"))
}

// Documentation diagrams are Mermaid sources (`.mmd`) rendered to a light and a dark SVG by the `mermaid-cli` image of
// the catalog, pinned by tag and digest (D-36). `renderDiagrams` runs Docker on demand and is not part of `check`;
// `checkDiagrams` needs no Docker and fails `check` when a source, an SVG or the pinned image no longer agree with the
// stamp of the committed SVGs. `docker` is resolved from the build's `PATH` through `ExecutableOnPath`, like `node`,
// and absent when Docker is not installed, which fails only `renderDiagrams`, with a hint.
val docsDirectory = layout.projectDirectory.dir("docs")
val diagramSourcePattern = "**/*.${DiagramVariant.SOURCE_EXTENSION}"
val diagramSources = docsDirectory.asFileTree.matching { include(diagramSourcePattern) }
val diagramFileTree =
    docsDirectory.asFileTree.matching {
        include(diagramSourcePattern)
        include(DiagramVariant.entries.map { "**/*${it.fileNameEnding}" })
        exclude("**/node_modules/**", "**/build/**")
    }

val renderDiagrams =
    tasks.register<RenderDiagrams>("renderDiagrams") {
        group = "documentation"
        description =
            "Renders every docs/**/*.mmd to a light and a dark SVG with the pinned mermaid-cli image (Docker)."
        sources.from(diagramSources)
        image.set(libs.versions.image.mermaid.cli)
        docker.set(executableOnPath("docker"))
    }

val checkDiagrams =
    tasks.register<CheckDiagrams>("checkDiagrams") {
        group = "verification"
        description = "Fails when a committed diagram SVG differs from its .mmd source or the pinned renderer image."
        diagramFiles.from(diagramFileTree)
        image.set(libs.versions.image.mermaid.cli)
        report.set(layout.buildDirectory.file("reports/diagrams/check-diagrams.txt"))
        // Rendering rewrites the SVGs this task reads; when both are requested, the check sees the fresh files.
        mustRunAfter(renderDiagrams)
    }

tasks.named("check") { dependsOn(checkDiagrams) }

// build-logic is a separate included build: root `check` reaches its detekt, Dokka and TestKit
// checks through it.
tasks.named("check") { dependsOn(gradle.includedBuild("build-logic").task(":check")) }

// `.java-version` is the only place the JDK version lives (INFRA-09), so regenerating the daemon
// JVM criteria needs no command-line argument.
tasks.named<UpdateDaemonJvm>("updateDaemonJvm") {
    languageVersion.set(
        providers.fileContents(layout.projectDirectory.file(".java-version")).asText.map { text ->
            JavaLanguageVersion.of(readJavaMajorVersion(text))
        },
    )
}
