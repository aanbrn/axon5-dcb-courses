// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.buildlogic

/**
 * The directories that the file scans of the build leave out, because they are generated, vendored or owned by another
 * tool.
 *
 * `.planning` and `.claude` are owned by GSD, whose generated documents follow no format of this repository. `.gsd`
 * holds GSD's self-ignored runtime state, such as dispatch sentinels. `gradle-user-home` and `profile-out*` are written
 * into the project by gradle-profiler. A name that ends in `*` stands for every directory whose name starts with the
 * text before the star.
 *
 * Konsist does not read this list. By itself it skips only directories whose name starts with a dot, `node_modules` and
 * the build output of a module. Add any other directory only when it holds no `.kt` file below a `src` directory.
 * Otherwise the architecture rules scan files that are no input of their task, and an edit there gets a stale result
 * from the cache.
 */
object ExcludedDirectories {
    /** The names of the directories, at any depth. A trailing star matches any ending. */
    val NAMES: List<String> =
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

    /** [NAMES] as Ant patterns that match every file below such a directory. */
    val PATTERNS: List<String> = NAMES.map { "**/$it/**" }
}
