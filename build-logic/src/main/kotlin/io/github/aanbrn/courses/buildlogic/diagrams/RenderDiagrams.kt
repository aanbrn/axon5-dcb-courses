// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.diagrams

import com.sun.security.auth.module.UnixSystem
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.ProjectLayout
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import org.gradle.process.ExecSpec

/**
 * Renders every Mermaid source to a light and a dark SVG with the pinned `mermaid-cli` image (D-36).
 *
 * Run it after editing a diagram, then commit the changed SVGs; it is not part of `check`, which needs no Docker.
 * `checkDiagrams` fails until the SVGs are rendered again. For every `<name>.mmd` the task writes `<name>-light.svg`
 * with the `default` theme and `<name>-dark.svg` with the `dark` theme next to the source, both from the same bytes of
 * the source and in one run, and starts each file with the [DiagramStamp] of what it was rendered from.
 *
 * The renderer runs through `docker run`, with the directory of the source mounted at `/data` and the user of the build
 * as the user of the container, so the written files belong to the developer. The task is cacheable: the sources and
 * the [image] are its inputs, so an unchanged diagram is not rendered again, and two machines of different
 * architectures share the result, which is safe because `checkDiagrams` compares stamps and never rendered bytes.
 *
 * The task needs Docker on a Unix-like machine, because it passes the numeric user and group of the build to the
 * container.
 */
@CacheableTask
abstract class RenderDiagrams
@Inject
constructor(private val execOperations: ExecOperations, private val layout: ProjectLayout) : DefaultTask() {

    /** The Mermaid sources, the `.mmd` files. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val sources: ConfigurableFileCollection

    /** The full reference, tag and digest, of the `mermaid-cli` image that renders the diagrams. */
    @get:Input abstract val image: Property<String>

    /**
     * The absolute path of the `docker` executable, absent when Docker is not installed.
     *
     * It is not an input: where the renderer runs does not change what it renders.
     */
    @get:Internal abstract val docker: Property<String>

    /** The SVG files this task writes, a light and a dark variant next to every source. */
    @get:OutputFiles abstract val svgs: ConfigurableFileCollection

    init {
        svgs.from(
            sources.elements.map { locations ->
                locations.flatMap { location -> DiagramVariant.entries.map { it.fileFor(location.asFile) } }
            },
        )
    }

    /**
     * Renders both variants of every source and stamps them, and fails with the output of the renderer if one fails.
     */
    @TaskAction
    fun render() {
        val executable = docker.orNull ?: throw GradleException(dockerHint("docker was not found on the PATH"))
        val user = currentUser()
        sources.files
            .sortedBy { it.path }
            .forEach { source ->
                // The bytes are read once, so both variants carry the hash of the same source.
                val sourceBytes = source.readBytes()
                DiagramVariant.entries.forEach { variant ->
                    renderVariant(executable, user, source, sourceBytes, variant)
                }
            }
    }

    private fun renderVariant(
        executable: String,
        user: String,
        source: File,
        sourceBytes: ByteArray,
        variant: DiagramVariant,
    ) {
        val output = variant.fileFor(source)
        val stderr = ByteArrayOutputStream()
        val exitValue = runDocker(executable, dockerArguments(user, source, output, variant), stderr)
        val label = "${relative(source)} (${variant.suffix})"
        check(exitValue == 0) {
            "mermaid-cli failed with exit value $exitValue rendering $label:\n${stderr.toString(Charsets.UTF_8)}"
        }
        check(output.isFile) { "mermaid-cli finished without writing ${relative(output)} for $label" }
        output.writeBytes(DiagramStamp.stamp(sourceBytes, image.get(), output.readBytes()))
    }

    /**
     * Runs [executable] with [arguments], keeps what it prints on the error stream in [stderr], and returns its exit
     * value.
     */
    private fun runDocker(executable: String, arguments: List<String>, stderr: ByteArrayOutputStream): Int =
        try {
            // UPSTREAM: UP-0016 Not a lambda: detekt cannot resolve the receiver of an `Action` lambda.
            execOperations
                .exec(
                    fun ExecSpec.() {
                        this.executable = executable
                        args(arguments)
                        isIgnoreExitValue = true
                        standardOutput = ByteArrayOutputStream()
                        errorOutput = stderr
                    },
                )
                .exitValue
        } catch (failure: GradleException) {
            throw GradleException(dockerHint("docker could not be started: ${failure.message}"), failure)
        }

    /**
     * The arguments of `docker run` that render [source] to [output] with the theme of [variant]: the directory of the
     * source is mounted at `/data`, the diagram ID is the file name of the output, and the background is transparent.
     *
     * The container runs as [user], a user without an entry in the passwd file of the image, so `HOME` points at
     * `/tmp`: without a writable home the headless browser of the image stops at start with `chrome_crashpad_handler:
     * --database is required`.
     */
    private fun dockerArguments(user: String, source: File, output: File, variant: DiagramVariant): List<String> =
        buildList {
            addAll(listOf("run", "--rm", "-u", user, "-e", "HOME=/tmp"))
            addAll(listOf("-v", "${source.parentFile.absolutePath}:/data", image.get()))
            addAll(listOf("-i", source.name, "-o", output.name, "-I", output.nameWithoutExtension))
            addAll(listOf("-t", variant.theme, "-b", "transparent"))
        }

    private fun relative(file: File): String =
        layout.projectDirectory.asFile.toPath().relativize(file.toPath()).joinToString("/")

    private fun dockerHint(reason: String): String =
        "$reason. renderDiagrams runs the pinned mermaid-cli image (${image.get()}) with Docker; install and start " +
            "Docker, then run ./gradlew renderDiagrams again."

    /** The numeric user and group of the build as `uid:gid`, so that the container writes files the user owns. */
    private fun currentUser(): String = UnixSystem().let { "${it.uid}:${it.gid}" }
}
