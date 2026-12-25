// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.diagrams

import io.github.aanbrn.courses.buildlogic.GradleFixture
import io.github.aanbrn.courses.buildlogic.changeCatalog
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat
import java.util.UUID
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/**
 * Proves that `checkDiagrams` fails on every drift between a Mermaid source and its committed SVGs without Docker, and
 * that `renderDiagrams` writes the stamped light and dark variants the check accepts (D-36).
 *
 * The fixture runs on a copy of the repository catalog whose `image-mermaid-cli` entry is replaced by [IMAGE], so a
 * renderer update in `gradle/libs.versions.toml` cannot break the tests. Rendering is driven through a fake `docker`
 * script that records its arguments and writes a small SVG the way `mermaid-cli` would, so no test needs Docker. Each
 * source carries a random comment, so a build cache entry of an earlier run never replaces a render that a test
 * observes.
 */
class DiagramsFunctionalTest {
    @TempDir lateinit var projectDir: Path

    private val fixture by lazy { diagramsFixture(includeBuildLogic = false) }

    private fun diagramsFixture(includeBuildLogic: Boolean): GradleFixture =
        GradleFixture(projectDir, includeBuildLogic).apply {
            file(
                "build.gradle.kts",
                """
                ${GradleFixture.HEADER}
                plugins { id("courses.root") }

                """
                    .trimIndent(),
            )
            changeCatalog { catalog -> catalog.replace(MERMAID_ENTRY, "image-mermaid-cli = \"$IMAGE\"") }
        }

    @Test
    fun `sources with matching light and dark SVG stamps pass`() {
        fixture.diagram()

        val result = fixture.run(CHECK)

        result.task(":$CHECK")?.outcome shouldBeIn GradleFixture.PASSED
    }

    @Test
    fun `a project without any diagram passes`() {
        val result = fixture.run(CHECK)

        result.task(":$CHECK")?.outcome shouldBeIn GradleFixture.PASSED
    }

    @Test
    fun `a source edited after rendering fails for both variants naming the source and the fix`() {
        fixture.diagram()
        fixture.file(SOURCE_PATH, "$SOURCE    extra --> node\n")

        val output = fixture.runAndFail(CHECK).output

        output shouldContain "$LIGHT_PATH: rendered from an older $SOURCE_PATH; run ./gradlew renderDiagrams"
        output shouldContain "$DARK_PATH: rendered from an older $SOURCE_PATH; run ./gradlew renderDiagrams"
    }

    @Test
    fun `an SVG edited by hand fails even though the source and the stamp are intact`() {
        fixture.diagram()
        val stamped = fixture.read(LIGHT_PATH)
        fixture.file(LIGHT_PATH, stamped.replace("<g/>", "<g id=\"hand-edit\"/>"))

        val output = fixture.runAndFail(CHECK).output

        output shouldContain "$LIGHT_PATH: content was edited after rendering"
        output shouldNotContain "$DARK_PATH:"
    }

    @Test
    fun `a missing dark variant fails naming the file`() {
        fixture.diagram()
        Files.delete(projectDir.resolve(DARK_PATH))

        val output = fixture.runAndFail(CHECK).output

        output shouldContain "$DARK_PATH: missing; run ./gradlew renderDiagrams"
        output shouldNotContain "$LIGHT_PATH:"
    }

    @Test
    fun `a missing light variant fails naming the file`() {
        fixture.diagram()
        Files.delete(projectDir.resolve(LIGHT_PATH))

        fixture.runAndFail(CHECK).output shouldContain "$LIGHT_PATH: missing; run ./gradlew renderDiagrams"
    }

    @Test
    fun `an SVG rendered with another image than the catalog pins fails naming both images`() {
        fixture.diagram(image = OTHER_IMAGE)

        val output = fixture.runAndFail(CHECK).output

        output shouldContain "$LIGHT_PATH: rendered with $OTHER_IMAGE but the catalog pins $IMAGE"
        output shouldContain "$DARK_PATH: rendered with $OTHER_IMAGE but the catalog pins $IMAGE"
    }

    @Test
    fun `a changed catalog image fails every SVG rendered with the previous one`() {
        fixture.diagram()
        fixture.run(CHECK)
        fixture.changeCatalog { catalog -> catalog.replace(IMAGE, OTHER_IMAGE) }

        val output = fixture.runAndFail(CHECK).output

        output shouldContain "$LIGHT_PATH: rendered with $IMAGE but the catalog pins $OTHER_IMAGE"
    }

    @Test
    fun `an SVG of either variant without a source fails naming the missing source`() {
        fixture.diagram()
        fixture.file("docs/orphan-light.svg", stamped(SOURCE, IMAGE, svgBody("light")))
        fixture.file("docs/orphan-dark.svg", stamped(SOURCE, IMAGE, svgBody("dark")))

        val output = fixture.runAndFail(CHECK).output

        output shouldContain "docs/orphan-light.svg: has no source docs/orphan.mmd"
        output shouldContain "docs/orphan-dark.svg: has no source docs/orphan.mmd"
    }

    @Test
    fun `an SVG whose first line is not a stamp fails`() {
        fixture.diagram()
        fixture.file(LIGHT_PATH, svgBody("light"))

        val output = fixture.runAndFail(CHECK).output

        output shouldContain "$LIGHT_PATH: does not start with a diagram stamp; run ./gradlew renderDiagrams"
    }

    @Test
    fun `every problem is reported in one failure`() {
        fixture.diagram()
        fixture.diagram(name = "second", directory = "docs/other")
        fixture.file(SOURCE_PATH, "$SOURCE    extra --> node\n")
        Files.delete(projectDir.resolve("docs/other/second-dark.svg"))

        val output = fixture.runAndFail(CHECK).output

        output shouldContain "$LIGHT_PATH: rendered from an older"
        output shouldContain "docs/other/second-dark.svg: missing"
    }

    @Test
    fun `check depends on checkDiagrams`() {
        // courses.root wires the root `check` to the `check` of the included build-logic, so this fixture includes it.
        val includedFixture = diagramsFixture(includeBuildLogic = true)
        // The dry run still builds the whole task graph, so the formatting tasks need the files they are configured
        // with.
        listOf(
                "config/spotless/license-header.txt",
                "config/spotless/license-header-shell.txt",
                ".prettierrc.yaml",
                ".taplo.toml",
                ".editorconfig",
                ".nvmrc",
            )
            .forEach { includedFixture.copyFromRepo(it) }

        val output = includedFixture.run("check", "--dry-run").output

        output shouldContain ":$CHECK "
    }

    @Test
    fun `a stamp is the first line of every rendered SVG and carries the source hash, the image and the SVG hash`() {
        val docker = fixture.withFakeDocker()
        fixture.diagram(rendered = false)

        val result = fixture.run(RENDER)

        result.task(":$RENDER")?.outcome shouldBeIn GradleFixture.PASSED
        val source = fixture.read(SOURCE_PATH)
        listOf("light", "dark").forEach { variant ->
            val svg = fixture.read("docs/event-model/slice-$variant.svg")
            val body = svg.substringAfter('\n')
            svg.substringBefore('\n') shouldBe stampLine(source, IMAGE, body)
            body shouldContain "theme=${if (variant == "light") "default" else "dark"}"
        }
        docker.calls().size shouldBe 2
    }

    @Test
    fun `rendering runs the pinned image once per variant with the documented arguments`() {
        val docker = fixture.withFakeDocker()
        fixture.diagram(rendered = false)

        fixture.run(RENDER)

        val calls = docker.calls()
        calls.single { "-o slice-light.svg" in it } shouldContain "-I slice-light -t default -b transparent"
        calls.single { "-o slice-dark.svg" in it } shouldContain "-I slice-dark -t dark -b transparent"
        calls.forEach { call ->
            call shouldStartWith "run --rm -u "
            call shouldContain " $IMAGE -i slice.mmd "
            call shouldContain ":/data "
        }
    }

    @Test
    fun `what renderDiagrams writes passes checkDiagrams and a second render is up to date`() {
        fixture.withFakeDocker()
        fixture.diagram(rendered = false)

        fixture.run(RENDER)
        fixture.run(CHECK).task(":$CHECK")?.outcome shouldBeIn GradleFixture.PASSED
        val second = fixture.run(RENDER).task(":$RENDER")?.outcome

        second shouldBeIn setOf(TaskOutcome.UP_TO_DATE, TaskOutcome.FROM_CACHE)
    }

    @Test
    fun `a renderer that fails names the diagram variant and shows what it printed`() {
        fixture.withFakeDocker(failWith = "Parse error on line 2")
        fixture.diagram(rendered = false)

        val output = fixture.runAndFail(RENDER).output

        output shouldContain "slice.mmd"
        output shouldContain "Parse error on line 2"
    }

    @Test
    fun `rendering without Docker on the PATH fails with a hint naming docker`() {
        fixture.diagram(rendered = false)
        val emptyBin = Files.createDirectories(projectDir.resolve("empty-bin"))

        val output = fixture.runAndFail(RENDER, path = emptyBin.toString()).output

        output shouldContain "docker"
        output shouldContain "mermaid-cli"
    }

    /**
     * Writes the diagram [name] under [directory]: its source and, unless [rendered] is false, the light and dark SVG
     * stamped as `renderDiagrams` stamps them, from [image].
     */
    private fun GradleFixture.diagram(
        name: String = "slice",
        directory: String = "docs/event-model",
        image: String = IMAGE,
        rendered: Boolean = true,
    ) {
        val source = SOURCE + "%% run ${UUID.randomUUID()}\n"
        file("$directory/$name.mmd", source)
        if (rendered) {
            listOf("light", "dark").forEach { variant ->
                file("$directory/$name-$variant.svg", stamped(source, image, svgBody(variant)))
            }
        }
    }

    /**
     * Replaces the `docker` of `renderDiagrams` with a script that appends its arguments to a log, one line per call,
     * and then either writes a small SVG to the file named by `-o` inside the mounted directory or, with [failWith],
     * prints that text on the standard error stream and exits with 3.
     */
    private fun GradleFixture.withFakeDocker(failWith: String? = null): FakeDocker {
        val log = projectDir.resolve("fake-docker.log")
        val script = projectDir.resolve("fake-docker.sh")
        val action =
            if (failWith == null) {
                $$"""printf '<svg><g/><!-- theme=%s -->%s</svg>\n' "$theme" "$(cat "$mount/$input")" > "$mount/$out""""
            } else {
                "echo '$failWith' >&2; exit 3"
            }
        Files.writeString(
            script,
            $$"""
            #!/usr/bin/env bash
            set -eu
            printf '%s\n' "$*" >> '$$log'
            mount=''; out=''; theme=''; input=''
            args=("$@")
            for ((i = 0; i < ${#args[@]}; i++)); do
                case "${args[i]}" in
                    -v) mount="${args[i+1]%%:*}" ;;
                    -o) out="${args[i+1]}" ;;
                    -t) theme="${args[i+1]}" ;;
                    -i) input="${args[i+1]}" ;;
                esac
            done
            $$action
            """
                .trimIndent() + "\n",
        )
        check(script.toFile().setExecutable(true)) { "Cannot make $script executable" }
        file(
            "build.gradle.kts",
            """
            ${GradleFixture.HEADER}
            import io.github.aanbrn.courses.buildlogic.diagrams.RenderDiagrams

            plugins { id("courses.root") }

            tasks.named<RenderDiagrams>("renderDiagrams") { docker.set("$script") }
            """
                .trimIndent() + "\n",
        )
        return FakeDocker(log)
    }

    /** The calls the fake `docker` script has recorded, one argument line each. */
    private class FakeDocker(private val log: Path) {
        fun calls(): List<String> = if (Files.exists(log)) Files.readAllLines(log) else emptyList()
    }

    private companion object {
        const val CHECK = "checkDiagrams"
        const val RENDER = "renderDiagrams"
        const val SOURCE_PATH = "docs/event-model/slice.mmd"
        const val LIGHT_PATH = "docs/event-model/slice-light.svg"
        const val DARK_PATH = "docs/event-model/slice-dark.svg"
        const val SOURCE = "flowchart LR\n    command --> event\n"

        /** The number of hexadecimal digits in a SHA-256 digest. */
        const val SHA256_HEX_LENGTH = 64

        /** A well-formed tag-and-digest reference under a registry that cannot exist. */
        fun reference(name: String, digitFill: Char): String =
            "registry.invalid/fixture/$name:1.0.0@sha256:" + digitFill.toString().repeat(SHA256_HEX_LENGTH)

        val IMAGE = reference("mermaid-cli", '5')
        val OTHER_IMAGE = reference("mermaid-cli", '6')

        /** The `image-mermaid-cli` line of the repository catalog. */
        val MERMAID_ENTRY = Regex("""(?m)^image-mermaid-cli = .*$""")

        /** A small SVG that is different for the light and the dark variant. */
        fun svgBody(variant: String): String = "<svg><g/><!-- variant=$variant --></svg>\n"

        fun sha256(text: String): String =
            HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.toByteArray()))

        /** The stamp line `renderDiagrams` writes for [source], [image] and the SVG [body] after the stamp. */
        fun stampLine(source: String, image: String, body: String): String =
            "<!-- diagram source-sha256=${sha256(source)} image=$image svg-sha256=${sha256(body)} -->"

        /** The SVG file text: the stamp, a line break, and the [body]. */
        fun stamped(source: String, image: String, body: String): String = stampLine(source, image, body) + "\n" + body
    }
}
