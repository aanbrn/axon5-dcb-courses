---
id: "UP-0017"
product: "detekt"
product-version: "2.0.0-alpha.7"
status: "reported"
workaround: true
upstream: ["https://github.com/detekt/detekt/issues/5501"]
reported: "2022-11-03"
updated: "2026-12-14"
---

# UP-0017: detekt resolves precompiled script plugins without a Gradle script definition

## Symptom

`:build-logic:detektMain` prints "There were 564 compiler errors found during analysis. This affects accuracy of
reporting." With `debug.set(true)`, every listed error sits in one of the eight precompiled script plugins under
`build-logic/src/main/kotlin` (`courses.*.gradle.kts`). They are members of the implicit `Project` receiver (`tasks`,
`layout`, `providers`, `dependencies`), classes that Gradle imports into every Kotlin script by default (`Test`,
`Provider`, `PathSensitivity`, `Directory`, `JvmTestSuite`) and the accessors that the `kotlin-dsl` plugin generates
(`testing`, `kotlin`, `kover`, `ktfmt`, `implementation`). Each of these types is on detekt's classpath. The message is
seldom seen, because the task usually comes from the build cache.

The impact is partial. Rules that need type information still report script code whose types resolve without the
receiver: a probe reported `UnnecessaryNotNullOperator` on `probeText!!` and `UnnecessarySafeCall` on `inner?.trim()`
inside a `tasks.register { }` block, both on values with a declared `String` type, and missed `enabled!!`, a member of
the receiver. Observed on 2026-11-28 with detekt 2.0.0-alpha.6, Gradle 9.9.2 and Kotlin 2.4.21. The hand-written `.kt`
sources of build-logic, the build-logic test compilations and every module report no compiler error.

Observed again on 2026-12-07 with detekt 2.0.0-alpha.7, Gradle 9.9.3 and Kotlin 2.4.21: `:build-logic:detektMain` prints
"There were 597 compiler errors found during analysis", and every listed error sits in one of the eight precompiled
script plugins (`courses.kotlin-library` 165, `courses.root` 130, `courses.governance` 128, `courses.test-suites` 69,
`courses.coverage` 45, `courses.architecture-tests` 30, `courses.licences` 23, `courses.settings` 7). The defect is
unchanged.

Observed once more on 2026-12-13 with detekt 2.0.0-alpha.7, Gradle 9.9.3 and Kotlin 2.5.0: the task printed 597 compiler
errors with the same per-file counts, and a scratch copy with detekt 2.0.0-alpha.8, which is built on Kotlin 2.5.0 and
the official Analysis API artifacts, printed the same 597. A newer detekt does not change this defect.

## Minimal reproduction

A `kotlin-dsl` project with the detekt 2.0.0-alpha.6 or 2.0.0-alpha.7 Gradle plugin, `detekt { debug.set(true) }`, and a precompiled
script plugin `src/main/kotlin/demo.gradle.kts` containing `tasks.register("demo") { description = "demo" }`. The
type-resolved task of the main compilation (`detektMain`) reports `unresolved reference 'tasks'` and
`unresolved reference 'description'`. This repository showed it with that construct in a probe script of build-logic, in
a scratch copy, rather than in a separate project.

## Root cause

detekt 2.0.0-alpha.6 adds `.kts` files to the one source module of its standalone Kotlin Analysis API session
(`EnvironmentFacade` in `detekt-core`, `dev/detekt/core/settings/EnvironmentAware.kt`) and registers no script
definition, so it cannot know that a precompiled project script has `Project` as its receiver, the Gradle default
imports and the generated accessors. detekt/detekt#5501 (open since detekt 1.22, label `never gets stale`) reports that
`detektMain` fails on a project with precompiled script plugins; on detekt 1.x the analysis crashed, and on
2.0.0-alpha.6 it completes with the unresolved references above.

## Workaround

The scripts are analysed by `detektPrecompiledScripts`, a type-resolved task of build-logic with the classpath and the
language version of `detektMain`, because the rules that need type information report the script code that resolves, and
analysing the scripts without type information would drop those findings. Every other detekt task of this repository
fails on compiler errors in its analysis (`DetektCompilerErrorGate`, see docs/tooling.md): the type-resolved tasks of
every module, and in build-logic `detektMain` (the `.kt` sources), `detektTest` and `detektFunctionalTest`.
`detektPrecompiledScripts` is the one task outside that gate, because its compiler errors are this defect, and the
marker `UPSTREAM: UP-0017` sits above its registration in `build-logic/build.gradle.kts`. Code that needs full type
resolution belongs in the `.kt` sources of build-logic.

## Removal criteria

A detekt release that analyses Gradle precompiled script plugins with Gradle's script definitions, closed through
detekt/detekt#5501 or a linked change. A Renovate pull request that bumps `detekt` shows this record in its advisory.
Then move the scripts back into `detektMain` and delete `detektPrecompiledScripts` with its marker, so that the
compiler-error gate covers them too.

## How to verify removal

In a scratch copy, set `debug.set(true)` on `detektPrecompiledScripts` in `build-logic/build.gradle.kts` and run
`./gradlew :build-logic:detektPrecompiledScripts --rerun`. The record is resolved when the output has no "compiler errors
found during analysis" line.

## Prior reports

No search for an existing report was recorded at the time. The record reports through the existing issue
[detekt/detekt#5501](https://github.com/detekt/detekt/issues/5501), opened on 2022-11-03 by someone else, instead of
opening a new one. A comment with the behaviour of 2.0.0-alpha.6 is not published. Where and with which queries #5501
was found, and on which day, are not recorded.

## Upstream issue draft

Not needed: detekt/detekt#5501 (opened 2022-11-03, open, labels `bug`, `core` and `never gets stale`) reports the gap. A
comment with the 2.0.0-alpha.6 behaviour, or a reaction, is posted only after the author approves the text.
