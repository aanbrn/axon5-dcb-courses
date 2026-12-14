---
id: "UP-0035"
product: "detekt"
product-version: "2.0.0-alpha.7"
status: "open"
workaround: true
upstream: []
reported: null
updated: "2026-12-14"
---

# UP-0035: detekt's Gradle plugin analyses at detekt's own Kotlin version when the build sets none

## Symptom

The detekt Gradle plugin gives the type-resolved task of a compilation (`detektMain`, `detektTest`, and so on) a Kotlin
language version and an API version only when the compile task of that compilation sets one. A project that sets
neither, which is the usual case, gets no `--language-version` and no `--api-version` on detekt's command line, so
detekt analyses the code at the language version of the Kotlin compiler that detekt itself bundles. While the Kotlin
Gradle plugin is newer than that compiler, code that is valid for the project comes back as
`There were N compiler errors found during analysis. This affects accuracy of reporting.` on tasks that the plugin
configures, and the task stays green.

Observed in this repository on 2026-12-13 with detekt 2.0.0-alpha.7, Kotlin Gradle plugin 2.5.0 and Gradle 9.9.3 (quick
task 261213-wqa): of the 27 type-resolved detekt tasks that have sources, 13 printed the header. One of them is
`:build-logic:detektMain` and belongs to UP-0017. The other 12 are this gap: `:command-service` (`detektMain`,
`detektTest`, `detektTestFixtures`, `detektComponentTest`, `detektIntegrationTest`, `detektStaleSuppressionMain`),
`:architecture-rules` (`detektMain`, `detektArchitectureTest`), `:code-rules` (`detektTest`, `detektArchitectureTest`)
and `:contracts-kernel` (`detektMain`, `detektTest`). Every error was one of two kinds. Name-based destructuring
(`(val prefix, val uuid) = ...`, `val [uuid, window] = ...`) was reported as `the feature "name based destructuring" is
experimental and should be enabled explicitly`, because Kotlin 2.5 made it stable and Kotlin 2.4.10, which detekt
2.0.0-alpha.7 bundles, still marks it experimental. The `Uuid.generateV4` and `Uuid.generateV7` factories were reported
as `this declaration needs opt-in`, because they need no opt-in at API version 2.5.

Both kinds are the same defect only in part. The opt-in errors disappear when detekt is given language and API version
2.5, which is the fix this record prepares. The destructuring errors do not: detekt's compiler 2.4.10 reports the feature
as experimental whatever language version it is given (the control run below shows it), so they need the bridge flag
described under Workaround until detekt itself runs on Kotlin 2.5. That is why the reproduction below uses the
`Uuid` factories.

Observed again outside this repository on 2026-12-14 (Minimal reproduction below): detekt 2.0.0-alpha.7 prints the
header and passes no language version, an explicit language and API version in the compile task clears it, and detekt
2.0.0-alpha.8 prints no header only because it is built on Kotlin 2.5.0. Its plugin still passes no language version.
`SharedTasks.kt` is byte-identical at the tag `v2.0.0-alpha.8` and at `main` (`243ae073`, pushed 2026-12-13): it sets
the `languageVersion` and `apiVersion` conventions of both registration functions from the compile task only, with no
fallback.

The gap is open whenever the Kotlin Gradle plugin's default language version is newer than the Kotlin that the latest
detekt bundles. Measured dates, each from a cited source:

| Kotlin Gradle plugin | Published on Maven Central | `KotlinVersion.DEFAULT` observed | Next detekt release on that Kotlin |
| -------------------- | -------------------------- | -------------------------------- | ---------------------------------- |
| 2.4.0-Beta1          | 2026-03-31                 | 2.4                              | 2.0.0-alpha.4, 2026-06-13          |
| 2.4.0                | 2026-06-03                 | not probed                       | 2.0.0-alpha.4, 2026-06-13          |
| 2.5.0-Beta1          | 2026-09-23                 | 2.5                              | 2.0.0-alpha.8, 2026-12-11          |
| 2.5.0                | 2026-12-02                 | 2.5 (this repository)            | 2.0.0-alpha.8, 2026-12-11          |

Sources: the `Last-Modified` header of the `kotlin-gradle-plugin` POM files under
`repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-gradle-plugin/` (checked 2026-12-14); a scratch project per
pre-release that printed `KotlinVersion.DEFAULT` (2026-12-14); the release dates from `gh release list` of
detekt/detekt, and the Kotlin version each release bundles from `gradle/libs.versions.toml` at its tag (`kotlin` 2.3.21
at alpha.3, 2.4.0 at alpha.4 and alpha.5, 2.4.10 at alpha.6, `kotlin-analysisApi` 2.4.10 at alpha.7 and 2.5.0 at
alpha.8). So the window that an alpha.7 user saw lasted from 2.5.0-Beta1 on 2026-09-23 to 2.0.0-alpha.8 on 2026-12-11,
79 days, and 9 days of it after the final 2.5.0; the window before it lasted 74 days from 2.4.0-Beta1 to alpha.4, 10 of
them after the final 2.4.0. The Kotlin documentation says language releases come once in 6 months
(`kotlinlang.org/docs/releases.html`), and 2.4.0 (2026-06-03) and 2.5.0 (2026-12-02) are six months apart, so a Kotlin
2.6 beta is to be expected around late March 2027 and the next window with it. That last statement is a forecast from
two intervals, not a published date.

Not yet established, handed to the continuation of this task: the reverse direction, a project on Kotlin Gradle plugin
2.4.21 that detekt 2.0.0-alpha.8 now analyses at language version 2.5 (the section Prior reports and this one will state
its outcome, or that no candidate was found, before the issue draft is written).

## Minimal reproduction

A fresh Gradle project outside this repository, run with Gradle 9.9.3 on JDK 25. No language or API version is set
anywhere.

`settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "repro"
```

`build.gradle.kts`:

```kotlin
plugins {
    kotlin("jvm") version "2.5.0"
    id("dev.detekt") version "2.0.0-alpha.7"
}

repositories {
    mavenCentral()
}
```

`src/main/kotlin/Demo.kt`:

```kotlin
import kotlin.uuid.Uuid

fun newId(): String = Uuid.generateV7().toString()

fun randomId(): String = Uuid.generateV4().toString()
```

Command: `./gradlew detektMain`. The project compiles (`compileKotlin` is green at the default language and API version
2.5), and `detektMain` prints, with the build still green:

```text
There were 2 compiler errors found during analysis. This affects accuracy of reporting.
Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages.
```

With `detekt { debug = true }` added to `build.gradle.kts`, the task prints both errors (`this declaration needs opt-in.
Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' ...` at `Demo.kt:3:23` and `Demo.kt:5:26`) and the
command line it hands to the CLI. That line carries `--analysis-mode full` and `--jvm-target 25` and has neither
`--language-version` nor `--api-version`.

Outcomes of the runs (logs kept outside the repository, each starting with its versions and command line and ending with
its exit status):

- Base, detekt 2.0.0-alpha.7: header with 2 errors, no `--language-version` on the command line, build successful.
- Control, the same project with `kotlin { compilerOptions { languageVersion.set(KotlinVersion.KOTLIN_2_5);
apiVersion.set(KotlinVersion.KOTLIN_2_5) } }`: the plugin forwards `--language-version 2.5` and `--api-version 2.5`,
  and no header appears.
- detekt 2.0.0-alpha.8, the base project otherwise unchanged: no header and no `--language-version` on the command line.
  The symptom is hidden because alpha.8 bundles Kotlin 2.5.0, not because the plugin passes a version.

Constructs tried (at most four are allowed, two were needed):

1. Name-based destructuring in both forms (`(val first, val second) = pair` and `val [first, second] = pair`). Base:
   header with 3 errors, `the feature "name based destructuring" is experimental and should be enabled explicitly`.
   Control with explicit language and API version 2.5: the same 3 errors. Rejected, because the control does not clear
   it (detekt's compiler 2.4.10 marks the feature experimental regardless of the language version).
2. The `Uuid.generateV4` and `Uuid.generateV7` factories, which need an opt-in below API version 2.5. Base: header with 2
   errors. Control: no header. Kept in `Demo.kt`, and the issue may promise only this.

## Root cause

The plugin registers the type-resolved task of each compilation in `registerJvmCompilationDetektTask` and the
baseline task in `registerJvmCompilationCreateBaselineTask`
([`SharedTasks.kt` at `main`, lines 44-49 and 103-108](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt#L44-L49)).
Both set `apiVersion` and `languageVersion` conventions from
`siblingTask.flatMap { it.compilerOptions.<x> }.map { it.version }`. A `Property` that the compile task never set has no
value, so the convention has none either and the argument is left out. The file changed between `v2.0.0-alpha.7` and
`v2.0.0-alpha.8` only in the `classes` parameter and the return types of the registration functions, not in these lines.

`detekt-core` adds `-api-version` and `-language-version` to the compiler configuration only when the value is not null
([`KotlinEnvironmentUtils.kt`, lines 57-63](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-core/src/main/kotlin/dev/detekt/core/parser/KotlinEnvironmentUtils.kt#L57-L63))
and then lets the compiler set up its language version settings (line 83), so the language version of the bundled
compiler applies. The control run is consistent with that: an explicit 2.5 clears the opt-in errors.

The current behaviour is pinned by a test: `DetektJvmSpec` asserts `doesNotContain("--api-version")` and
`doesNotContain("--language-version")` for the main compilation
([lines 50-51](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/test/kotlin/dev/detekt/gradle/DetektJvmSpec.kt#L50-L51)),
and asserts the explicit values for the test compilation (lines 69-70). Whether the no-flag behaviour is deliberate is not
known yet. The conventions come from detekt/detekt#7400 ("Align API, language version and JVM target between detekt type
resolution tasks and Kotlin compilation tasks", merged 2024-06-24, body "Partial fix for #4465"); its history is read in
the fix task.

How the related work differs is in Prior reports. The closest, detekt/detekt#7471, passes the versions of source sets to
the tasks without type resolution; it concerns other tasks and another source of the versions.

## Workaround

`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts` hands each type-resolved detekt task the versions the
compile task uses. Line 108 defines `effectiveLanguageVersion` as the compile task's `languageVersion` with the fallback
`orElse(KotlinVersion.DEFAULT)`, line 116 sets the task's `languageVersion` convention from it, and lines 117-119 set the
`apiVersion` convention to the compile task's API version, falling back to the effective language version, as the
compiler defaults it. The marker `UPSTREAM: UP-0035` sits on its own line above the `languageVersion` convention.

Observed in this repository on 2026-12-14 (HEAD `c6b2c844`, detekt 2.0.0-alpha.7, Kotlin Gradle plugin 2.5.0, no module
sets a language or API version): `./gradlew :contracts-kernel:detektMain --rerun` with detekt's debug output switched on
by an init script (no repository file changed) printed a command line with `--analysis-mode full`, `--language-version
2.5` and `--api-version 2.5`, so our `orElse(KotlinVersion.DEFAULT)` fallback hands detekt the plugin default (2.5)
although the compile task sets no version. The same command line carries the bridge flag
`-Xname-based-destructuring=only-syntax`.

`DetektCompilerErrorGate` (docs/tooling.md) fails the type-resolved tasks of this repository when the header comes back,
so the symptom cannot return unnoticed.

The bridge flag in the same block is a separate matter: it covers the destructuring errors that the version fix cannot
clear on detekt 2.0.0-alpha.7, and its own removal trigger is stated in the code comment (a detekt release whose analysis
runs on Kotlin 2.5 or later, 2.0.0-alpha.8 being the first). It is not part of this record and stays as it is.

- `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`: the `languageVersion` and `apiVersion` conventions of
  the type-resolved detekt task (one `UPSTREAM: UP-0035` marker).

## Removal criteria

A detekt release whose plugin, when the compile task sets no language version, hands the type-resolved task the language
version that the compiler uses by default, and an API version that follows it, observed as in How to verify removal. This
record's own pull request or another change may bring it. Then delete the two conventions, `effectiveLanguageVersion` and
the marker, and keep `compileOptions`, which the bridge flag still uses.

## How to verify removal

In a scratch copy of this repository without the two conventions (and with a detekt release that has the change), run
`./gradlew :contracts-kernel:detektMain --rerun` with detekt's debug output. The record is resolved when the printed
command line carries `--language-version 2.5` and `--api-version 2.5` that the plugin produced, and the output has no
`compiler errors found during analysis` line.

## Prior reports

Search of 2026-12-14 in detekt/detekt: issues and pull requests (open, closed, merged and draft) through the GitHub
search API, discussions through the GraphQL search with a query document. detekt has no forum, and its Kotlin Slack
channel is not searchable.

| Query                                           | Issues | Pull requests | Discussions |
| ----------------------------------------------- | ------ | ------------- | ----------- |
| `language version`                              | 15     | 41            | 6           |
| `languageVersion`                               | 12     | 23            | 1           |
| `api version`                                   | 14     | 30            | 23          |
| `apiVersion`                                    | 6      | 11            | not run     |
| `compiler errors found during analysis`         | 10     | 2             | 0           |
| `compiler errors type resolution`               | 0      | 0             | 0           |
| `KotlinVersion.DEFAULT`                         | 0      | 0             | 0           |
| `SharedTasks`                                   | 7      | 22            | not run     |
| `name based destructuring`                      | 1      | 6             | 0           |
| `experimental and should be enabled explicitly` | 1      | 1             | not run     |
| `Kotlin 2.5`                                    | 11     | 16            | 0           |
| `registerJvmCompilationDetektTask`              | 1      | 2             | not run     |
| seven further phrasings of the gap (see below)  | 0 each | 0 each        | not run     |

The seven further phrasings returned no issue and no pull request: `default language version`, `newer Kotlin version
compiler errors`, `analysis Kotlin version older than project`, `unresolved reference newer Kotlin`, `type resolution
language version default`, `language version fallback` and `Kotlin Gradle plugin newer than detekt`. The list of open
pull requests (29 on 2026-12-14) was read as well. No open or draft issue or pull request reports this gap, and none
proposes a fallback for the language or API version. The discussion hits for `language version` and `api version` are
older questions (the one that mentions rule tests, #8530, is about writing a test against a given Kotlin version) and
none concerns the plugin's task conventions.

How each related item differs:

- [#9293](https://github.com/detekt/detekt/issues/9293), closed as not planned on 2026-11-16 after the stale bot: asks
  for a flag that disables the compiler errors message. The maintainer's answer (3flex, 2026-04-30 and 2026-08-10) is that
  the message should not appear for tasks that the Gradle plugin configures, that such a case should be fixed at its
  root, and that a reproducer is needed. This record is such a root cause; that issue asks to silence the symptom.
- [#4465](https://github.com/detekt/detekt/issues/4465), closed as completed on 2024-07-01: the plan to align the inputs
  of type-resolved tasks with the Kotlin compile tasks, which lists language version, API version, target and compiler
  arguments among the differences. [#7400](https://github.com/detekt/detekt/pull/7400) (merged 2024-06-24, "Partial fix for
  #4465") added the conventions that this record extends with a fallback.
- [#6198](https://github.com/detekt/detekt/issues/6198), open: overriding the Kotlin version that Gradle resolves for the
  detekt classpath on a Gradle Kotlin DSL build. It is about dependency resolution, not about the language version.
- [#7471](https://github.com/detekt/detekt/issues/7471), open with the labels `feature`, `gradle-plugin` and `blocked`:
  pass the language and API versions of source sets to the analysis tasks that run without type resolution, so that rules
  can use them. [#7482](https://github.com/detekt/detekt/pull/7482) did it (merged 2024-07-24) and
  [#7659](https://github.com/detekt/detekt/pull/7659) reverted it (merged 2024-09-23), because it read
  `sourceSet.languageSettings`, which Kotlin soft-deprecates
  ([#7638](https://github.com/detekt/detekt/issues/7638), KT-71478). Different tasks, a different source of the versions,
  and a different goal (rule behaviour, not compiler errors).
- [#9410](https://github.com/detekt/detekt/pull/9410), merged 2026-06-17: the CLI accepts only API and language versions
  that the bundled compiler supports (2.0 to 2.5 at the time). It matters for the fix, because a Kotlin Gradle plugin
  whose default is newer than the CLI knows would then reach that rejection instead of a silent analysis.
- [#7399](https://github.com/detekt/detekt/pull/7399), merged 2024-06-24: added the `--api-version` CLI argument.
  [#9880](https://github.com/detekt/detekt/issues/9880) and [#9881](https://github.com/detekt/detekt/pull/9881), merged
  2026-11-11: the plugin's own API and language version. Neither touches the task conventions.
- [#9948](https://github.com/detekt/detekt/pull/9948), open: analyses the source sets of a project that targets several
  platforms as separate modules. It edits `SharedTasks.kt` near the same functions (it adds a `sourceFragments`
  convention) but not the version conventions, so it is no competing change; the fix may need a rebase over it.

Nothing has been reported upstream yet; the issue and pull request drafts follow in the next steps of this task.
