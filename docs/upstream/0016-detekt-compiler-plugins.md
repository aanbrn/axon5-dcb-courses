---
id: "UP-0016"
product: "detekt"
product-version: "2.0.0-alpha.7"
status: "reported"
workaround: true
upstream: ["https://github.com/detekt/detekt/issues/7531"]
reported: "2024-08-10"
updated: "2027-01-01"
---

# UP-0016: detekt does not apply the SAM-with-receiver plugin, so the bodies of Gradle `Action` lambdas stay unresolved

## Symptom

With `debug.set(true)`, `:build-logic:detektMain` listed 32 compiler errors in the nine Gradle `Action` lambdas of eight
build-logic `.kt` files: unresolved `executable`, `args`, `standardOutput`, `errorOutput`, `isIgnoreExitValue` and
`commandLine` inside `ExecOperations.exec { }`, and unresolved `isDirectory`, `relativePath` and `file` inside
`FileTree.visit { }`. The compiler builds these lambdas, because the `kotlin-dsl` plugin applies the SAM-with-receiver
compiler plugin for `org.gradle.api.HasImplicitReceiver`, which makes the parameter of a Gradle `Action` the receiver of
the lambda. detekt type-checks the same code without that plugin, so the lambda bodies resolve to nothing.

The impact is that rules which need type information miss whatever stands in such a body. A probe `!isDirectory!!` in
the `visit` lambda of `AdrCheck` passed detekt before the workaround, with four unresolved references on that line, and
`UnnecessaryNotNullOperator` reports it after the workaround. In build-logic detekt is the only gate for the unnecessary
`!!`, the unnecessary `?.` and the impossible cast, because the `kotlin-dsl` plugin compiles at language version 2.2
(ADR-0018). Observed on 2026-11-28 with detekt 2.0.0-alpha.6, Gradle 9.9.2 and Kotlin 2.4.21. The module compilations
do not use the `kotlin-dsl` plugin and reported no compiler error.

Observed again on 2026-12-07 with detekt 2.0.0-alpha.7, Gradle 9.9.3 and Kotlin 2.4.21. The minimal reproduction below,
a probe file `tree.visit { if (!isDirectory) files++ }` in `build-logic/src/main/kotlin/`, makes `detektMain` of
build-logic report `unresolved reference 'isDirectory'` at its own line, so the defect is unchanged. The alpha.7 release
notes mention neither script definitions nor compiler-plugin support, and `detekt-compiler-plugin` and
`enableCompilerPlugin` are removed.

## Minimal reproduction

A `kotlin-dsl` project with the detekt 2.0.0-alpha.6 or 2.0.0-alpha.7 Gradle plugin, `detekt { debug.set(true) }`, and
this file in `src/main/kotlin`:

```kotlin
internal fun count(tree: org.gradle.api.file.FileTree): Int {
    var files = 0
    tree.visit { if (!isDirectory) files++ }
    return files
}
```

`./gradlew detektMain` prints `unresolved reference 'isDirectory'` and the line "There were N compiler errors found
during analysis. This affects accuracy of reporting." This repository showed it with the same `visit` construct in a
probe file of build-logic, in a scratch copy, rather than in a separate project. Passing
`-Xplugin=<kotlin-sam-with-receiver-compiler-plugin-embeddable jar>` and
`-P plugin:org.jetbrains.kotlin.samWithReceiver:annotation=org.gradle.api.HasImplicitReceiver` through the task's
`freeCompilerArgs` reaches the detekt command line and changes nothing.

## Root cause

detekt 2.0.0-alpha.6 analyses through a standalone Kotlin Analysis API session that `EnvironmentFacade` in
`detekt-core` (`dev/detekt/core/settings/EnvironmentAware.kt`) builds with one source module. It never registers
compiler plugins: `createCompilerConfiguration` parses `freeCompilerArgs` but loads no plugin, and the session builder's
`registerCompilerPluginServices` is not called. detekt/detekt#7531 tracks compiler plugin support. Its examples are the
`kotlinx.serialization` and `parcelize` plugins, the cause is the same, and the maintainers plan it for
detekt 2.1.0 (milestone since 2026-12-24). The switch to the official Analysis API artifacts that blocked it,
detekt/detekt#9676, came with 2.0.0-alpha.8, and that release still registers no compiler plugin. The pull request
detekt/detekt#9331, which registered the plugin services, was closed unmerged.

## Workaround

Each call site passes an anonymous function with an explicit receiver, `fun ExecSpec.() { ... }` or
`fun FileVisitDetails.() { ... }`, where a lambda would rely on the SAM-with-receiver plugin. The compiler converts it
to the same `Action`, and detekt resolves the body because the receiver type is written in Kotlin. New build-logic code
that passes a lambda to a Gradle `Action` parameter brings the defect back and uses the same form.

The `action-lambda` rule of `checkBuildScripts` keeps the form in place for the calls this code makes. It fails the
build on a line of a build-logic `.kt` source under `src/main/kotlin` that passes a lambda to `exec`, `javaexec` or
`visit`, and its message links to this record. Other `Action` parameters, such as those of `register`, `named`,
`configureEach` and `copy`, are not checked, because the build-logic `.kt` sources pass no lambda to them. The rule
covers the `.kt` sources only; the precompiled script plugins are the subject of UP-0017.

- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/GitIgnoredPaths.kt`: `runGit`.
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt`: `binaryVersion`.
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt`: `runDocker`.
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/NumberedRecordRules.kt`: `readAll`.
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheck.kt`: `check` and
  the `action-lambda` rule, one marker each.
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ImageReferenceCheck.kt`: `check`.
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt`: `scanMarkers`.
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt`: `generate`, two
  markers.

## Removal criteria

A detekt release that applies the compiler plugins of the analysed compilation, closed through detekt/detekt#7531 or a
linked change, together with a way for the type-resolved Gradle task to receive the SAM-with-receiver plugin of
`kotlin-dsl`, whether the detekt Gradle plugin passes it on its own or through a documented option. A Renovate pull
request that bumps `detekt` shows this record in its advisory. The `action-lambda` rule and its two functional tests in
`BuildScriptLintCheckFunctionalTest` exist only to keep the workaround in place, so they go together with the anonymous
functions.

## How to verify removal

In a scratch copy, set `debug.set(true)` in the `detekt` block of `build-logic/build.gradle.kts`, turn the marked
anonymous function in `NumberedRecordRules.kt` back into a lambda (`files.asFileTree.visit { ... }`), and run
`./gradlew :build-logic:detektMain --rerun`. The removal is safe when the debug output lists no compiler error in a
`.kt` file. Then remove the `action-lambda` rule from `BuildScriptLintCheck` with its two functional tests, turn every
other marked site back into a lambda, and run `./gradlew -p build-logic check` and `./gradlew checkBuildScripts`.

## Prior reports

No search for an existing report was recorded at the time. The record reports through the existing issue
[detekt/detekt#7531](https://github.com/detekt/detekt/issues/7531), opened on 2024-08-10 by someone else, instead of
opening a new one. A comment that adds the `kotlin-dsl` case is not published. Where and with which queries #7531 was
found, and on which day, are not recorded.

## Upstream issue draft

Not needed: detekt/detekt#7531 (opened 2024-08-10, open, labels `bug` and `gradle-plugin`) is the defect. On
2026-12-11 someone else reported the `kotlin-dsl` case for the rule `UnusedParameter` in detekt/detekt#9981. The open
detekt/detekt#10045 fixes only that rule, so this defect stays when detekt/detekt#9981 closes. A comment or a reaction
is posted only after the author approves it.
