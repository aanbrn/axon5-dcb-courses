// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic.governance

import org.gradle.api.Action
import org.gradle.api.Task
import org.gradle.api.logging.StandardOutputListener
import org.gradle.api.tasks.VerificationException

// region DetektCompilerErrorGate
/**
 * Fails a detekt task whose analysis reported compiler errors.
 *
 * detekt analyses with its own Kotlin compiler. When that compiler cannot resolve code, because the project is newer
 * than detekt's Kotlin, a classpath entry is missing or the code relies on a compiler plugin that detekt does not
 * apply, the rules that need type resolution can miss findings. detekt has no option to fail on such errors and writes
 * them to no report: it prints one header line, `There were N compiler errors found during analysis.`, and the task
 * stays green. The gate reads that line from the output of its own task and fails the task with a message that names
 * the task and the count.
 *
 * Gradle hands a task-level output listener the output of every task that runs at the same time, so the gate keeps only
 * what is written on the thread that runs the actions of its task. Its state exists only during execution, because the
 * configuration cache serializes the gate with its task and a JDK buffer captured at configuration time does not
 * serialize. Use [attachTo] to wire a gate to a task. One gate is shared by the two actions of its task, which keeps
 * its identity under the configuration cache.
 *
 * The gate works only while detekt runs in the Gradle process: with the Gradle property `detekt.use.worker.api` set to
 * `true` the output would arrive on another thread and the gate would stay silent. It also depends on the text of
 * detekt's header. The functional test `a compiler error in detekt's analysis fails detekt` pins both, and the suite
 * runs again on every change of the version catalog and the Gradle version.
 *
 * `build-logic/build.gradle.kts` holds a verbatim copy of this region, because a build script cannot load classes of
 * the build it configures. `QualityGatesFunctionalTest` fails when the two differ, so a change goes into both.
 */
class DetektCompilerErrorGate private constructor(private val taskPath: String) : StandardOutputListener {
    @Volatile private var thread: Thread? = null
    @Volatile private var buffer: StringBuilder? = null

    /** Keeps [output] when it is written on the thread that runs the actions of the gated task. */
    override fun onOutput(output: CharSequence) {
        val current = buffer
        if (current != null && Thread.currentThread() === thread) {
            synchronized(current) { current.append(output) }
        }
    }

    private fun start(task: Task) {
        thread = Thread.currentThread()
        buffer = StringBuilder()
        task.logging.addStandardOutputListener(this)
        task.logging.addStandardErrorListener(this)
    }

    private fun verify(task: Task) {
        task.logging.removeStandardOutputListener(this)
        task.logging.removeStandardErrorListener(this)
        val current = checkNotNull(buffer) { "The compiler-error gate of $taskPath did not start." }
        val text = synchronized(current) { current.toString() }
        val count = HEADER.find(text)?.groupValues?.get(1)?.toInt() ?: return
        val noun = if (count == 1) "error" else "errors"
        throw VerificationException(
            "detekt reported $count compiler $noun in the analysis of $taskPath, so rules that need type " +
                "resolution can miss findings. List them by setting `debug` to true on the task and running it with " +
                "`--rerun`; docs/tooling.md names the known causes.",
        )
    }

    private class StartAction(private val gate: DetektCompilerErrorGate) : Action<Task> {
        override fun execute(task: Task) {
            gate.start(task)
        }
    }

    private class VerifyAction(private val gate: DetektCompilerErrorGate) : Action<Task> {
        override fun execute(task: Task) {
            gate.verify(task)
        }
    }

    /** The detekt header that the gate looks for, and the entry point that wires a gate to a task. */
    companion object {
        /** The first sentence of detekt's header; its first group is the number of compiler errors. */
        private val HEADER = Regex("There were (\\d+) compiler errors found during analysis\\.")

        /**
         * Adds a gate to [task]: its start action runs first and its verify action runs after the other actions. The
         * gate names the task by its path, with the name of its build in front when that build is an included one, read
         * now because a task may not reach its project while it runs. So the task of build-logic reads
         * `:build-logic:detektMain` and not `:detektMain`.
         */
        fun attachTo(task: Task) {
            val gradle = task.project.gradle
            val buildPrefix = if (gradle.parent == null) "" else ":" + gradle.rootProject.name
            val gate = DetektCompilerErrorGate(buildPrefix + task.path)
            task.doFirst(StartAction(gate))
            task.doLast(VerifyAction(gate))
        }
    }
}
// endregion
