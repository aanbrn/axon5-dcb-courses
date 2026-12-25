---
id: "UP-0035"
product: "detekt"
product-version: "2.0.0-alpha.7"
status: "reported"
workaround: true
upstream: ["https://github.com/detekt/detekt/issues/9992", "https://github.com/detekt/detekt/pull/9993"]
reported: "2026-12-14"
updated: "2026-12-25"
---

# UP-0035: detekt's Gradle plugin analyses at detekt's own Kotlin version when the build sets none

## Symptom

The detekt Gradle plugin gives the type-resolved task of a compilation (`detektMain`, `detektTest`, and so on) a Kotlin
language version and an API version only when the compile task of that compilation sets one. A project that sets
neither, which is the usual case, gets no `--language-version` and no `--api-version` on detekt's command line, so
detekt analyses the code at the language version of the Kotlin compiler that detekt itself bundles. While the Kotlin
Gradle plugin's default differs from that compiler, code that is valid for the project can come back as
`There were N compiler errors found during analysis. This affects accuracy of reporting.` on tasks that the plugin
configures, and the task stays green.

Observed in this repository on 2026-12-13 with detekt 2.0.0-alpha.7, Kotlin Gradle plugin 2.5.0 and Gradle 9.9.3 (quick
task 261213-wqa): of the 27 type-resolved detekt tasks that have sources, 13 printed the header. One of them is
`:build-logic:detektMain` and belongs to UP-0017. The other 12 are this gap: `:command-service` (`detektMain`,
`detektTest`, `detektTestFixtures`, `detektComponentTest`, `detektIntegrationTest`, `detektStaleSuppressionMain`),
`:architecture-rules` (`detektMain`, `detektArchitectureTest`), `:code-rules` (`detektTest`, `detektArchitectureTest`)
and `:contracts-kernel` (`detektMain`, `detektTest`). The errors were of two kinds, and only the smaller kind is cleared
by the fix of this record. Name-based destructuring (`(val prefix, val uuid) = ...`, `val [uuid, window] = ...`) was
reported as `the feature "name based destructuring" is experimental and should be enabled explicitly`, because Kotlin
2.5 made it stable and Kotlin 2.4.10, which detekt 2.0.0-alpha.7 bundles, still marks it experimental. It made up 178 of
the 181 errors counted in that run, and no language version clears it: detekt's compiler 2.4.10 reports the feature as
experimental whatever version it is given (the control run below shows it), so it needed the bridge flag described under
Workaround until detekt itself ran on Kotlin 2.5. The other 3 errors are the `Uuid.generateV4` and `Uuid.generateV7`
factories, reported as `this declaration needs opt-in` because they need no opt-in at API version 2.5. They disappear
when detekt is given language and API version 2.5, which is the fix this record prepares, and that is why the
reproduction below uses the `Uuid` factories.

Observed again outside this repository on 2026-12-14 (Minimal reproduction below): detekt 2.0.0-alpha.7 prints the
header and passes no language version, an explicit language and API version in the compile task clears it, and detekt
2.0.0-alpha.8 prints no header only because it is built on Kotlin 2.5.0. Its plugin still passes no language version.
`SharedTasks.kt` is byte-identical at the tag `v2.0.0-alpha.8` and at `main` (`243ae073`, pushed 2026-12-13): it sets
the `languageVersion` and `apiVersion` conventions of both registration functions from the compile task only, with no
fallback.

The gap is open whenever the Kotlin Gradle plugin's default language version differs from the Kotlin that the latest
detekt bundles, so it comes back with each Kotlin language release until a detekt release is built on it. No date is
claimed here: the next language release and the next detekt release are not published dates.

The reverse direction exists too, and it is a problem of the current release. A project on Kotlin Gradle plugin 2.4.21
(default language version 2.4) that detekt 2.0.0-alpha.8 analyses at language version 2.5, because its compiler is
Kotlin 2.5.0, can get compiler errors for code that is valid at 2.4. Probed on 2026-12-14 with the first candidate taken
from the Kotlin 2.5 compatibility guide (the smart cast after an equality check that Kotlin 2.5 disables, KTLC-410,
`kotlinlang.org/docs/compatibility-guide-25.html`): in a project with `kotlin("jvm") version "2.4.21"` and
`dev.detekt` 2.0.0-alpha.8, one function `fun <T : CharSequence?> firstLength(a: String?, b: T): Int { if (a == b) {
return a.length }; return 0 }` compiles at 2.4, and `detektMain` prints `There were 1 compiler errors found during
analysis` (`unsafe call on receiver of nullable type`) with no `--language-version` on the command line. With the language
and API version set to 2.4 in `compilerOptions` the plugin passes `--api-version 2.4 --language-version 2.4` and no header
appears (logs `repro-reverse-c1-base.log` and `repro-reverse-c1-control.log`, kept outside the repository). One candidate
of the three allowed was enough.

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
```

Command: `./gradlew detektMain` (the project has no wrapper of its own, so the repository's wrapper ran it with `-p`). The
project compiles (`compileKotlin` is green at the default language and API version 2.5), and `detektMain` prints, with
the build still green:

```text
There were 1 compiler errors found during analysis. This affects accuracy of reporting.
Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages.
```

With `detekt { debug = true }` added to `build.gradle.kts`, the task prints the error (`this declaration needs opt-in.
Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' or '@OptIn(kotlin.uuid.ExperimentalUuidApi::class)'` at
`Demo.kt:3:23`) and the command line it hands to the CLI. That line carries `--analysis-mode full` and `--jvm-target 25`
and has neither `--language-version` nor `--api-version`.

Outcomes of the runs (logs `repro-r3-*.log` kept outside the repository, each starting with its versions and command line
and ending with its exit status; the first round of runs used two calls, `generateV7` and `generateV4`, and 2 errors,
and the second call was dropped because it shows nothing the first does not):

- Base, detekt 2.0.0-alpha.7: header with 1 error, no `--language-version` on the command line, build successful.
- Control, the same project with `kotlin { compilerOptions { languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5);
apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5) } }`: the plugin forwards `--language-version 2.5`
  and `--api-version 2.5`, and no header appears. The snippet is the one of the issue draft, in its full-name form (the
  short name `KotlinVersion` resolves to `kotlin.KotlinVersion` without an import and does not compile), and it was run
  again exactly as the draft writes it, with and without `debug = true` (fix round 2, logs `e2e-control.log` and
  `e2e-control-debug.log`: no header, and the command line carries `--api-version 2.5 --language-version 2.5`).
- detekt 2.0.0-alpha.8, the base project otherwise unchanged (first round, two calls): no header and no
  `--language-version` on the command line. The symptom is hidden because alpha.8 bundles Kotlin 2.5.0, not because the
  plugin passes a version.

Constructs tried (at most four are allowed, two were needed):

1. Name-based destructuring in both forms (`(val first, val second) = pair` and `val [first, second] = pair`). Base:
   header with 3 errors, `the feature "name based destructuring" is experimental and should be enabled explicitly`.
   Control with explicit language and API version 2.5: the same 3 errors. Rejected, because the control does not clear
   it (detekt's compiler 2.4.10 marks the feature experimental regardless of the language version).
2. The `Uuid.generateV7` factory (and, in the first round, `generateV4`), which needs an opt-in below API version 2.5.
   Base: header with the opt-in error. Control: no header. Kept in `Demo.kt`, and the issue may promise only this.

Reverse direction, on the current release: the same `settings.gradle.kts`, a `build.gradle.kts` with
`kotlin("jvm") version "2.4.21"`, `id("dev.detekt") version "2.0.0-alpha.8"` and `detekt { debug = true }`, and a
`Demo.kt` that holds only

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

`compileKotlin` is green, and `detektMain` prints `There were 1 compiler errors found during analysis`
(`unsafe call on receiver of nullable type 'T & String?'`) with no `--language-version` on the command line. The control
with language and API version 2.4 in `kotlin { compilerOptions }` passes `--api-version 2.4 --language-version 2.4`
and prints no header. The one candidate taken from the Kotlin 2.5 compatibility guide worked, so the other two were not
tried.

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
and asserts the explicit values for the test compilation (lines 69-70). The history of the two assertions, read in the
clone with `git log -S`, says they were not a decision about the default. `ca29f288dc` (detekt/detekt#4801, 2022-05-03,
"Add tests for #4786") added `doesNotContain("--language-version")` for the main compilation together with the explicit
`languageVersion = "1.6"` on the test task, as the control of a test that the explicit value reaches the command line;
the plugin had no convention at all then. `a4a4bf7d38` (detekt/detekt#7399, 2024-06-24) added `doesNotContain("--api-version")`
beside it in the same way when the API version argument came in. The conventions came from `97c9dfaa49`
(detekt/detekt#7400, "Use Kotlin compilation compiler options as detekt defaults", merged 2024-06-24, body "Partial fix
for #4465"), which changed only `SharedTasks.kt` and no test, so the assertions stayed true because the test project's
compile task sets nothing. Nothing in that history, and no comment in the code, says that detekt should analyse at its own
version when the build sets none.

The CLI side, read in the clone at `243ae073`: `CliArgs.kt` (lines 230-251) accepts `--api-version` and
`--language-version` only if `LanguageVersion.fromFullVersionString` knows the value and does not mark it unsupported
(detekt/detekt#9410), and `KotlinEnvironmentUtils.kt` passes them on only when they are not null. The set that
`CliArgs.kt` filters (`LanguageVersion.entries` without the unsupported ones, which are the entries below
`FIRST_SUPPORTED`) is the Kotlin compiler's own: in `kotlin-analysis-api-surface` 2.5.0, the artifact that the CLI loads
`LanguageVersion` from (`detekt-cli/build.gradle.kts`) at the `kotlin-analysisApi` version of `243ae073`,
`LanguageVersion.FIRST_SUPPORTED` is 2.2 and the last entry is 2.7, so the CLI accepts 2.2 to 2.7. The CLI's own error
message agrees with it: `--language-version 2.1` and `2.8` print `expected one of [2.2, 2.3, 2.4, 2.5, 2.6, 2.7]` and
exit 1, `2.2` and `2.7` exit 0 (the hand check of fix round 2, log `cli-range-check.log`, with the CLI jar of the base
commit). Probes of 2026-12-14 agree with it: an explicit `2.2`,
`2.6` and `2.7` are accepted, and `2.1`, `3.0` and `9.9` make the task fail with `There was a problem running detekt.`
(the CLI's usage error is not printed in the build output). The plugin's other tasks (`detektMain`, `detektBaselineMain`
and their siblings for every compilation) all come from the two registration functions: `DetektJvmCompilations.kt`,
`DetektKmpJvmCompilations.kt` and `DetektAndroidCompilations.kt` are their only callers, so one change covers the JVM,
Android and shared-project cases.

How the related work differs is in Prior reports. The closest, detekt/detekt#7471, passes the versions of source sets to
the tasks without type resolution; it concerns other tasks and another source of the versions.

## Workaround

`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts` hands each type-resolved detekt task the versions the
compile task uses. Lines 103-104 define `effectiveLanguageVersion` as the compile task's `languageVersion` with the
fallback `orElse(KotlinVersion.DEFAULT)`, line 112 holds the marker `UPSTREAM: UP-0035` on its own line, line 113 sets
the task's `languageVersion` convention from it, and lines 114-116 set the `apiVersion` convention to the compile task's
API version, falling back to the effective language version, which is what the compiler does when it sets none.

Observed in this repository on 2026-12-14 (HEAD `c6b2c844`, detekt 2.0.0-alpha.7, Kotlin Gradle plugin 2.5.0, no module
sets a language or API version): `./gradlew :contracts-kernel:detektMain --rerun` with detekt's debug output switched on
by an init script (no repository file changed) printed a command line with `--analysis-mode full`, `--language-version
2.5` and `--api-version 2.5`, so our `orElse(KotlinVersion.DEFAULT)` fallback hands detekt the plugin default (2.5)
although the compile task sets no version. The same command line carries the bridge flag
`-Xname-based-destructuring=only-syntax`. The workaround has no range check: the default of this repository's Kotlin
Gradle plugin (2.5) lies inside what detekt 2.0.0-alpha.7 accepts, so the task runs.

`DetektCompilerErrorGate` (docs/tooling.md) fails the type-resolved tasks of this repository when the header comes back,
so the symptom cannot return unnoticed.

The bridge flag that the same block passed on the observed command line was a separate matter: it covered the
destructuring errors that the version fix cannot clear on detekt 2.0.0-alpha.7. It was not part of this record, and it
left on 2026-12-20 (quick task 261220-b9r), when detekt 2.0.0-alpha.8 analysed the modules without it.

- `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`: the `languageVersion` and `apiVersion` conventions of
  the type-resolved detekt task (one `UPSTREAM: UP-0035` marker).

## Removal criteria

A detekt release whose plugin, when the compile task sets no language version, hands the type-resolved task the language
version that the compiler uses by default (as far as the CLI accepts it), and an API version that follows it, observed as
in How to verify removal. This record's own pull request or another change may bring it. Then delete the two
conventions, `effectiveLanguageVersion`, `compileOptions` and the marker.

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
  default outside that range would reach the rejection instead of a silent analysis; the fix therefore passes a default
  only inside the range of the CLI of the same release.
- [#7399](https://github.com/detekt/detekt/pull/7399), merged 2024-06-24: added the `--api-version` CLI argument.
  [#9880](https://github.com/detekt/detekt/issues/9880) and [#9881](https://github.com/detekt/detekt/pull/9881), merged
  2026-11-11: the plugin's own API and language version. Neither touches the task conventions.
- [#9948](https://github.com/detekt/detekt/pull/9948), open: analyses the source sets of a project that targets several
  platforms as separate modules. It edits `SharedTasks.kt` near the same functions (it adds a `sourceFragments`
  convention) but not the version conventions, so it is no competing change; the fix may need a rebase over it.

Reported on 2026-12-14, after a last search that found no new report or competing pull request and an unchanged
`upstream/main` (`b8e3d96962`):

- [#9992](https://github.com/detekt/detekt/issues/9992), the issue, from the issue draft below.
- [#9993](https://github.com/detekt/detekt/pull/9993), the pull request `Fixes #9992`, from the pull request draft below,
  branch `fix/type-resolution-default-language-version` of the fork `aanbrn/detekt` at `498025969a`, opened ready for
  review. The author chose to open it right after the issue (decision (a)), kept the build-time read of the CLI's range
  of language versions (decision (b)) and the commit as it is.

## Contract

Since 2026-12-15 (`a0e5d001b7`, after the maintainer review described under Upstream fix) the contract is this. The
language version is the one the compile task sets, else the default of the Kotlin Gradle plugin (`KotlinVersion.DEFAULT`).
The API version is the one the compile task sets, else the language version of the receiving task, so a pair stays valid
(X-1). A value set on the detekt task wins. The plugin does not check the default against the versions that the CLI
accepts: a default that detekt does not support fails the task, the same way an unsupported version set on the compile
task already does in core, and a value set on the detekt task is the way out. The author decided this on 2026-12-15,
replacing the rule of 2026-12-14 that no task may start to fail: a clear failure for a Kotlin version that detekt does
not support is a reasonable outcome, and every check the plugin could make without the CLI's own `LanguageVersion` is a
guess. The failure is not clear: with both flags rejected the CLI's message does not reach the Gradle output
(Maintainer review of 2026-12-14 and the simpler fix); the reply asks the maintainer whether to fix that here or apart. Outside the promise, as
before: a version given only through free compiler arguments, a CLI replaced through the `detekt` configuration or
`detektClasspath`, and a `kotlin.compilerVersion` that differs from the default of the Kotlin Gradle plugin. The text
below is the contract of the first version (`498025969a`, `5683203d83`), kept as history.

The contract of the fix prepared in a scratch clone of detekt/detekt (ADR-0013, amendment of 2026-12-11), written before
the first line of the fix and revised on 2026-12-14 after the first, the second and the third fresh-agent review and
after the Codex review (see Changes of the contract). Core is `registerJvmCompilationDetektTask` and
`registerJvmCompilationCreateBaselineTask` in `SharedTasks.kt` at `243ae073`, with the CLI that receives their
arguments.

The promise is limited to the CLI that the plugin itself brings: with it, no task starts to fail because that CLI
rejects a version that the plugin added. It is not a promise that the findings stay the same, because analysis at the
right version can change what detekt reports, which is the point of the change. A build that replaces that CLI through
the `detekt` configuration or `detektClasspath`, or that sets `kotlin.compilerVersion` (so that its compiler is another
Kotlin than the one of the Gradle plugin, and the default of the plugin may not be what that compiler uses), chose its
own tool and is outside the promise. So is a build that sets only the API version on the detekt task itself, above the
default of the Kotlin Gradle plugin: it chose its own versions, and the same API version on the compile task would fail
`compileKotlin`. The `toolVersion` check stays as the guard for the common route to another CLI.

- Differences from core: the `languageVersion` and `apiVersion` conventions of the type-resolved detekt task and of the
  create-baseline task of a compilation are set by one function, `setKotlinVersionConventions`, from the compile task
  and from the values of the receiving task itself. Language version: the one the compile task sets, else the default
  of the Kotlin Gradle plugin (`KotlinVersion.DEFAULT`) if it is passable. API version: the one the compile task sets,
  else the language version that the receiving task ends up with (its own `languageVersion` property, a value set on
  the task included), if that is passable. A version is passable when all three conditions hold: (a) it lies inside the
  range of language versions that the CLI of the same release accepts, from `LanguageVersion.FIRST_SUPPORTED` to the
  last entry of `LanguageVersion` (2.2 to 2.7 at `243ae073`), (b) the `freeCompilerArgs` of the receiving task, which
  hold those of the compile task unless the build changes them, carry neither `-language-version` nor `-api-version`,
  also in the `=` form, and (c) the `toolVersion` of the `detekt` extension equals the version of the plugin, which is
  its default, because only that CLI has the range that the plugin knows. Where a version is not passable nothing is
  added, exactly as in core. So five cases change: neither version set on the compile task, only the language version
  set there (the API version is added), only the API version set there (the language version is added), only a language
  version set on the detekt task itself (the API version follows it, where core gave the compile task's or none), and
  only an API version set on the detekt task itself (the language version, the compile task's or none in core, is the
  default when the compile task sets none). `KotlinVersion.DEFAULT` takes its value from the
  Kotlin Gradle plugin on the build's classpath, not from the API jar that the detekt plugin is compiled against
  (2.1.0): the plugin built with the fix and published to the local Maven repository passes `--language-version 2.5
--api-version 2.5` with Kotlin Gradle plugin 2.5.0, `2.4` for both with 2.4.21, and nothing with 2.1.21 (the end-to-end
  runs of the last code round, in the Pull request plan).
- Why the receiving task's own values: the earlier versions of the fix read the compile task's values only. A language
  version of 2.2 set on the detekt task then gave a pair with the API version 2.3 that the convention took from the
  compile task, and the compiler rejects that pair (the Codex review of 2026-12-14, X-1). The free-argument check read
  the compile task's list, while the task has a list of its own that it forwards (X-2). The API version convention now
  follows the receiving task's own `languageVersion` property, and the check reads the receiving task's list. The
  other half of X-1, an API version of 2.5 set alone on the task beside the default language version 2.4, is not
  guarded: a build that sets only the API version on the detekt task itself, above the default of the Kotlin Gradle
  plugin, chose its own versions, the same API version on the compile task would fail `compileKotlin`, and so the build
  is outside the promise.
- No cycle: the API version convention reads the `languageVersion` property of the same task, and the language version
  convention reads only the compile task, the free arguments and the tool version, so Gradle sees no circular
  evaluation. The first design of the last code round also made the language version convention read the task's
  `apiVersion`, to leave out the default language version beside an API version that the build set on the task. That
  failed 8 of the 35 cases of `DetektJvmSpec` with `CircularEvaluationException: Circular evaluation detected: task
':detektMain' property 'apiVersion'` (`logs/r6/naive-cycle.log`) and was held together with a thread-local guard
  (`PeerRead`). The author removed the guard and the rule that needed it on 2026-12-14 (Changes of the contract).
- How the plugin knows the range: the plugin build reads `LanguageVersion.FIRST_SUPPORTED` and the last entry of
  `LanguageVersion` from `kotlin-analysis-api-surface` at the `kotlin-analysisApi` version in an isolated class loader,
  and writes both into `BuildConfig`. That is the artifact the CLI loads `LanguageVersion` from, and `CliArgs` accepts
  the entries that are not below `FIRST_SUPPORTED`, so the plugin reads the same artifact that the CLI checks against,
  from one version key, and the CLI's own spec (`CliArgsSpec`) pins the start of its list. The plugin assumes that the
  accepted entries run without a gap from the first supported one to the last one, which holds for 2.2 to 2.7, whereas
  `CliArgs` asks `isUnsupported` of each entry on its own (the Codex review, X-6). A test cannot compare the range with
  the CLI, because the plugin's test classpath does not hold the CLI; the hand check of 2026-12-14 (Root cause) shows
  that the CLI's accepted set is `[2.2, 2.3, 2.4, 2.5, 2.6, 2.7]`, which are the two ends in `BuildConfig`. The artifact
  is already in the version catalog, so the cost is a short block and two configurations in the build script of the
  plugin. The alternative, a constant in the plugin that is updated with each Kotlin bump, would drift without a sign.
  The first version of the fix read the range from `kotlin-compiler-embeddable`, which holds the same class but is not
  the artifact that the CLI loads; the second review asked for the exact artifact.
- Boundary rule: everything else behaves as core. A language or API version that the compile task sets passes unchanged
  (even one that the CLI rejects, as in core), and a value set on the detekt task itself still wins over the convention.
  The source-set tasks without type resolution (detekt/detekt#7471), `jvmTarget` and `optIn` are not touched, and
  `freeCompilerArgs` is only read. Only the two registration functions and their helper change, so every kind of
  compilation that the plugin handles (JVM, Android, Kotlin targets of a shared project) behaves alike; only the JVM
  ones are tested here.
- Rejections that the fix adds: none, for the CLI that the plugin itself brings. A default outside the range is left
  out, so that CLI never receives a version that its own release rejects (probes of 2026-12-14, see Root cause: `2.1`,
  `3.0` and `9.9` are rejected, `2.2` to `2.7` are accepted), and a `toolVersion` that selects another CLI release gets
  no default, so that CLI is handed no version whose range the plugin does not know. A CLI that the build replaces
  through the `detekt` configuration or `detektClasspath` can keep the plugin's own `toolVersion`, so the check cannot
  see it; such a build chose its tool and is outside the promise, as is a `kotlin.compilerVersion` that makes the
  compiler differ from the default of the Kotlin Gradle plugin. An API version above the default language version (only
  the API version set on the compile task) is refused by `compileKotlin` itself, with `-api-version (2.5) cannot be
greater than -language-version (2.4)`, before any detekt task runs, in core as well (logs `e2e-api-only-compile.log`
  and `e2e-api-only-base-compile.log`). A build that sets only such an API version on the detekt task itself gets the
  default language version beside it, a pair that the compiler would refuse on the compile task; it chose its own
  versions and is outside the promise. Below the default the pair is valid: an API version of 2.3 on the detekt task
  gets `--language-version 2.5` beside it (`logs/r7/e2e-task-api.log`).
- Changes of the contract: on 2026-12-14, after the first review, the author replaced the unconditional fallback (which
  could make the task fail for a Kotlin Gradle plugin below or far above the CLI's range, and could put a default API
  version beside a language version of `freeCompilerArgs`) with the conditions (a) and (b) above. After the second
  review the orchestrator added condition (c), following the author's rule that no task may start to fail: a
  `toolVersion` that selects another CLI may reject a default that this plugin's CLI accepts. The same round took the
  range from `kotlin-analysis-api-surface` and made the free-arguments match exact (`-language-version` and
  `-api-version`, with or without `=value`, and no other argument). After the third review the author decided on
  2026-12-14 to change no code and to narrow the promise to the CLI that the plugin itself brings: a CLI replaced
  through the `detekt` configuration or `detektClasspath`, and a `kotlin.compilerVersion` that differs from the default
  of the Kotlin Gradle plugin, are named as outside it. The third round changed only comments and texts. After the
  Codex review the author decided on 2026-12-14 on one last code round, with no review round after it: the decision
  uses the values of the receiving task itself (X-1 and X-2 above), and the promise is worded as "no task starts to fail
  because the CLI rejects a version that the plugin added" (X-3). In that round the language version convention also
  read the task's `apiVersion`, which made a cycle that a thread-local guard (`PeerRead`) held. The author then
  decided on 2026-12-14 (Part G) to remove the guard and the one rule that needed it, "no default language version
  beside an API version set on the detekt task": the language version convention no longer reads the task's API
  version, so the conventions have no cycle, and a build that sets only the API version on the detekt task itself,
  above the default of the Kotlin Gradle plugin, is named as outside the promise. On 2026-12-15, after the maintainer
  review, the author removed the conditions (b) and (c) and the build-time read of the range, then, after a short-lived
  window of three versions below detekt's own Kotlin to one above it, the range check itself (the top of this section).
- Open question to the maintainers: whether the maintainers want the no-flag behaviour that `DetektJvmSpec` pins for the
  main compilation changed. The history says the assertions were added as controls, not as a decision (see Root cause),
  so the pull request changes them and says so.

## Upstream issue draft

Target: `detekt/detekt`, created with `gh issue create` from the template `.github/ISSUE_TEMPLATE/bug_report.md` (the
template sets the label `bug`), with the body below, which writes out the template's headings. Nothing is posted until
the author approves the text.

Title: `detektMain` reports "compiler errors found during analysis" for valid code when the build sets no language version

````markdown
## Expected Behavior

My project uses the Kotlin Gradle plugin 2.4.21 and detekt 2.0.0-alpha.8, the latest release, and sets no language or API version, so Kotlin compiles it at its default, 2.4. I expect `detektMain` to analyse the code at that same language and API version, as it does when the compile task sets them explicitly.

## Observed Behavior

`compileKotlin` succeeds, but `detektMain` reports a compiler error for the same code, and the build still succeeds. Whatever else it prints, its output has this line:

```text
There were 1 compiler errors found during analysis. This affects accuracy of reporting.
```

Without debug output, a second line says how to see the error. With `detekt { debug = true }`, as in the first reproduction below, detekt prints the error itself, `unsafe call on receiver of nullable type`, and the CLI command that the task runs. That command has neither `--language-version` nor `--api-version`. detekt 2.0.0-alpha.8 is built on Kotlin 2.5.0, so it analyses the code at 2.5 while the project compiles at 2.4.

The other direction is the same. With detekt 2.0.0-alpha.7, which is built on Kotlin 2.4.10, on Kotlin Gradle plugin 2.5.0 (second reproduction below), `detektMain` reports that `Uuid.generateV7()` needs an opt-in, although the project compiles without it. Its CLI command has neither flag either.

## Steps to Reproduce

A new Gradle project, run with Gradle 9.9.3.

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
    kotlin("jvm") version "2.4.21"
    id("dev.detekt") version "2.0.0-alpha.8"
}

repositories {
    mavenCentral()
}

detekt {
    debug = true
}
```

`src/main/kotlin/Demo.kt`:

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

Run `gradle compileKotlin detektMain`. This compiles with Kotlin 2.4. Kotlin 2.5 no longer smart-casts `a` to a non-null type after `a == b` here, which is why `detektMain` reports the error.

Second reproduction, with the previous release: change the plugin versions to `kotlin("jvm") version "2.5.0"` and `id("dev.detekt") version "2.0.0-alpha.7"`, and replace `Demo.kt` with

```kotlin
import kotlin.uuid.Uuid

fun newId(): String = Uuid.generateV7().toString()
```

Run the same command. `Uuid.generateV7()` needs no opt-in at API version 2.5, which is what the project compiles with. detekt passes no `--api-version` here, so it analyses at the API version that follows its own language version, 2.4, where the opt-in is required.

Setting both versions in `build.gradle.kts` makes the error go away in both projects. Use `KOTLIN_2_4` for the first and `KOTLIN_2_5` for the second:

```kotlin
kotlin {
    compilerOptions {
        languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_4)
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_4)
    }
}
```

## Context

#9293 asked for a way to switch off the one-line summary `There were N compiler errors found during analysis`; the answer there was that it should not appear for tasks that the Gradle plugin configures and that the cause should be fixed. This looks like such a cause: the plugin sets the language and API version of the `detektMain` task only from the compile task, so a build that sets none gets none ([`registerJvmCompilationDetektTask`](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt#L44-L49)). I have a fix with tests ready and can open a pull request.

## Your Environment

- Version of detekt used: 2.0.0-alpha.8 (first reproduction), 2.0.0-alpha.7 (second)
- Version of Gradle used (if applicable): 9.9.3, with the Kotlin Gradle plugin 2.4.21 and 2.5.0 respectively
- Gradle scan link (add `--scan` option when running the gradle task): none
- Operating System and version: macOS 27.2.1, Temurin JDK 25
- Link to your project (if it's a public repository): none, the files above reproduce it

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

## Pull request draft

Target: the body of `detekt/detekt#9993`, to be replaced with `gh pr edit 9993 --body-file` after the author's approval;
the title stays. The text follows the shape of the `upstream-contribution` skill and the description rule of detekt's
`AGENTS.md` (the AI footer is the only AI line).

Title: Pass the Kotlin Gradle plugin's default language and API version to type resolution tasks

````markdown
When a build sets no Kotlin language version, detekt now analyses it at the version the compiler uses, so valid code no longer shows up as `compiler errors found during analysis`.

Fixes #9992

## Problem

Take detekt 2.0.0-alpha.8 and a project on Kotlin Gradle plugin 2.4.21 that sets no language version. This function compiles:

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

But `detektMain` reports `unsafe call on receiver of nullable type` on `a.length` and prints `There were 1 compiler errors found during analysis`. detekt 2.0.0-alpha.8 is built on Kotlin 2.5.0 and analyses the code at 2.5, and Kotlin 2.5 no longer smart-casts `a` to non-null after `a == b` when the type of `b` is a type parameter with a nullable bound.

It happens the other way round, too. detekt 2.0.0-alpha.7 is built on Kotlin 2.4.10. In a project on Kotlin Gradle plugin 2.5.0, a call of `Uuid.generateV7()` compiles, because at 2.5 it needs no opt-in, but detekt analyses it at 2.4 and asks for one.

The cause is in the plugin. The detekt and create baseline tasks take the language and API version only from the Kotlin compile task. When the build sets none, which is the usual case, the tasks pass neither `--language-version` nor `--api-version`, and the CLI falls back to the Kotlin version it is built on. Setting both versions in `compilerOptions` makes the message go away in both projects.

## Solution

Each version now resolves in this order: the value set on the detekt task, else the one set on the compile task, else a default. The default language version is the Kotlin Gradle plugin's (`KotlinVersion.DEFAULT`), and the default API version is the task's own language version, which is what the compiler does when a build sets neither.

`DetektJvmSpec` asserted that the main compilation passes no `--language-version` and no `--api-version`. Those two assertions, added in #4801 and #7399 without a stated reason for the no-flag behaviour, now expect the default.

## Behavior change

- A build that sets no version: the tasks now pass `--api-version X.Y --language-version X.Y`, with X.Y the Kotlin Gradle plugin's default. Analysing at that version can change what detekt finds.
- A default that detekt does not support, such as 2.1 of Kotlin Gradle plugin 2.1 for detekt built on Kotlin 2.5, now fails the task, as an unsupported version set on the compile task already does. Gradle then shows only `There was a problem running detekt.`, because the CLI rejects both flags (see the review thread). Setting a version that detekt supports on the detekt task, such as `languageVersion = "2.2"`, keeps such a build green.
- A version given only through free compiler arguments is not read, so the tasks get the default next to it.

## Verification

- `DetektJvmSpec`: the main compilation gets the default, and a language version set on the detekt task is passed as the API version too, for the detekt and the create baseline task.
- The plugin's `build -x detekt` with `-PwarningsAsErrors=true`, its self-analysis and `buildHealth` pass on JDK 17.
- By hand on JDK 25, with the plugin published to the local Maven repository: Kotlin Gradle plugin 2.4.21 gets 2.4 and the smart cast example prints no compiler errors; 2.5.0 with `toolVersion = "2.0.0-alpha.7"` gets 2.5 and the `Uuid` example prints none; 2.1.21 fails `detektMain` as described.

Not run: JDK 21 and the Android cases (no Android SDK here).

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

## Pull request draft

Target: the body of `detekt/detekt#9993`, to be replaced with `gh pr edit 9993 --body-file` after the author's approval;
the title stays. The text follows the shape of the `upstream-contribution` skill and the description rule of detekt's
`AGENTS.md` (the AI footer is the only AI line).

Title: Pass the Kotlin Gradle plugin's default language and API version to type resolution tasks

````markdown
Most builds don't set a Kotlin language version. With this change, detekt analyses them at the version the compiler uses, so valid code no longer shows up as `compiler errors found during analysis`.

Fixes #9992

## Problem

Take detekt 2.0.0-alpha.8 and a project on Kotlin Gradle plugin 2.4.21 that sets no language version. This function compiles:

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

But `detektMain` reports `unsafe call on receiver of nullable type` on `a.length` and prints `There were 1 compiler errors found during analysis`. detekt 2.0.0-alpha.8 is built on Kotlin 2.5.0 and analyses the code at 2.5, and Kotlin 2.5 no longer smart-casts `a` to non-null after `a == b` when the type of `b` is a type parameter with a nullable bound.

It happens the other way round, too. detekt 2.0.0-alpha.7 is built on Kotlin 2.4.10. In a project on Kotlin Gradle plugin 2.5.0, a call of `Uuid.generateV7()` compiles, because at 2.5 it needs no opt-in, but detekt analyses it at 2.4 and asks for one.

The cause is in the plugin. The detekt and create baseline tasks take the language and API version only from the Kotlin compile task. When the build sets none, which is the usual case, the tasks pass neither `--language-version` nor `--api-version`, and the CLI falls back to the Kotlin version it is built on. Setting both versions in `compilerOptions` makes the message go away in both projects.

## Solution

The plugin does what the Kotlin compiler does when a build sets no version: the language version is the Kotlin Gradle plugin's default (`KotlinVersion.DEFAULT`), and the API version is the language version. The detekt and create baseline tasks now get both. A version set on the compile task passes unchanged, a version set on the detekt task wins, and the API version follows the language version of the task it is passed to.

The default is not checked against the versions that detekt supports. A project whose Kotlin Gradle plugin default detekt does not support, such as 2.1 for detekt built on Kotlin 2.5, now fails the task, the same way it fails today when it sets that version on the compile task. Setting a version on the detekt task restores the previous behaviour.

`DetektJvmSpec` asserted that the main compilation passes no `--language-version` and no `--api-version`. Those two assertions, controls added in #4801 and #7399, now expect the default.

## Behavior change

In short: where a build sets no version, the tasks now get the one the compiler would use, and every version a build sets stays. Analysing at the right version can change what detekt finds, which is the point of the change.

- Nothing set on the compile task: both tasks get `--api-version X.Y --language-version X.Y`, with X.Y the Kotlin Gradle plugin's default.
- Only one of the two versions set on the compile task: the tasks keep it and get the other one, the language version from the default and the API version from the language version.
- A language version set on the detekt task: the API version follows it, unless the compile task sets an API version.
- A default that detekt does not support, such as 2.1 of Kotlin Gradle plugin 2.1 for detekt built on Kotlin 2.5: the task fails, as it does today when the compile task sets that version.

A version that a build gives only through free compiler arguments is not read. `registerJvmCompilationDetektTask` and `registerJvmCompilationCreateBaselineTask` serve the JVM, Android and Kotlin multiplatform tasks alike, so they change alike.

## Verification

I checked the change in three ways: the spec, the plugin's own build and self-analysis, and runs by hand with the plugin published to the local Maven repository.

- Spec: `DetektJvmSpec` builds the project with `ProjectBuilder` and reads the arguments that the tasks pass. The new cases: nothing set passes the default for both versions; versions of the compile task pass unchanged; a language version on the detekt task wins and the API version follows it.
- Build: `./gradlew -pdetekt-gradle-plugin build -x detekt` (with `-PwarningsAsErrors=true`), `./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures` and `./gradlew :detekt-gradle-plugin:buildHealth` pass on JDK 17, run with `--rerun-tasks` and without the build cache.
- By hand: Kotlin Gradle plugin 2.5.0 passes 2.5 for both versions. 2.4.21 passes 2.4, and the smart cast example above prints no message, where the released 2.0.0-alpha.8 prints it. 2.1.21 passes 2.1 and `detektMain` fails, as described above. For the `Uuid` example of the issue, Kotlin Gradle plugin 2.5.0 with the 2.0.0-alpha.7 CLI selected passes 2.5 and prints no compiler error.

Not run: JDK 21 and 25, the Android cases (no Android SDK here) and the configuration cache.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

## Upstream fix

### CLA, DCO and the rules for AI-assisted pull requests

Checked on 2026-12-14 in the clone at `243ae073` and through read-only `gh` calls.

- detekt asks for no CLA and no DCO sign-off. `.github/CONTRIBUTING.md` and `README.md` mention neither. `AGENTS.md`
  ends with "This project is licensed under the Apache License 2.0. By contributing, you agree that your contributions
  will be licensed under the same terms", which is a licence statement, not an agreement to sign. No workflow under
  `.github/workflows/` runs a CLA or DCO check (`codecoverage`, `danger`, `deploy-snapshot`, `execute-detekt`, `fossascan`,
  `gradle-dependency-submission`, `labeler`, `pre-merge`, `stale`, `verify-website-generators`, `website`).
- The checks of two recent pull requests from outside contributors, detekt/detekt#9973 and #9983 (both merged on
  2026-12-13), list `Danger JS`, `Danger`, `build-detekt-docs`, `build-detekt-sample-extensions`, `build-health`, `cli`,
  `codecov/patch`, `codecov/project`, `compile-test-snippets`, `detekt`, five `gradle (...)` jobs, `label-pr`,
  `publish-code-coverage`, `verify-generated-config-file`, `verify-generators-parity` and `warnings-as-errors`, all
  passing, and no CLA or DCO bot. Their commits carry no `Signed-off-by` line (#9973 has one in two commit bodies, which
  is the author's choice: #9983, #9968 and #9954 have none and merged all the same).
- The rules for AI-assisted pull requests are in `AGENTS.md` ("AI Contribution Policy") and in `.github/CONTRIBUTING.md`
  ("A note on AI-generated contributions"). The pull request follows them: the commit has a `Co-authored-by`-style
  trailer that names the AI agent (the trailer of the commit reads `Co-Authored-By: Claude Opus 5.5
<noreply@anthropic.com>`), the description says that an AI coding agent helped (the footer), a bug fix comes with
  regression tests, `./gradlew build` and `detektMain detektTest` run before the push, and a person reads the code and
  writes every reply to a review comment (no batch or copied AI replies). `AGENTS.md` also says a pull request "should
  not be reviewed by the same AI model that authored them"; the review stage of this task uses other models than the
  one that wrote the patch, and the author decides whether that satisfies the rule.
- `.github/PULL_REQUEST_TEMPLATE.md` holds only comments (search for a similar pull request first, link the issues).
  `bots/dangerfile.js` warns when a change under `src/main/kotlin` has no change under `src/test/kotlin`, which the pull
  request has, and warns when an accepted pull request has no milestone, which is the maintainers' step.

### Pull request plan

This is the plan of the first version, kept as history. The rework after the review is under Maintainer review of
2026-12-14 and the simpler fix, further down.

Gate decision, first: does the issue go first, with the pull request waiting for the maintainers' answer, or do both go
together? The rule of the `upstream-contribution` skill is that when a defect might be intentional and nothing proves
either way, the issue goes first. The history in Root cause says the no-flag behaviour was not a decision: its two
assertions are controls of a test from 2022 that predates the conventions, #7400 added the conventions without touching
the spec, and a maintainer wrote in #9293 (2026-04-30 and 2026-08-10) that the message should not appear for tasks that
the plugin configures and that such a case should be fixed at its root, given a reproducer. The evidence points to an
unintended gap, so the condition of the rule does not hold. The plan is to publish the issue first, because the pull
request must link it and the maintainer asked for a reproducer, and to open the pull request right after it with
`Fixes #<issue number>`. One thing stays with the author, because the history cannot answer it: whether the maintainers
should answer the issue before any code arrives, which also decides whether they accept a build-time read of the
CLI's range of language versions (from an artifact that the catalog already holds) or prefer a constant. If the author wants an answer
first, the pull request waits for it; the patch does not depend on the choice.

- Base `MB`: `b8e3d969625fd8c93e67593cda86578e8a1d68e2`, the head of `upstream/main` fetched on 2026-12-14 before the
  approval message. The work was done on `243ae073170b456a5e27a39311986c1e88386d25`; the one commit between them
  (#9990, lock file maintenance) changes only `bots/yarn.lock` and `website/yarn.lock`, so the rebased diff is byte for
  byte the one before. Branch `B`: `fix/type-resolution-default-language-version`, one commit,
  `498025969abb5e5a5c511a6c7d844ab895094e73` (amended after each review round, after the last code round and after the
  removal of the guard, then rebased and amended for the final text check; the earlier versions were `a0d2320e24`, `ef945bdc55`, `ac3491355e`,
  `1c1e3eb846`, `b9837e5217`, `f8db5a903a`, `4e9de81e6e` and `90a90e2ed6`), never pushed; the
  scratch clone has only the remote `upstream`. The diff is kept as `detekt-fix.diff`
  in the quick-task directory of this task.
- Open pull request detekt/detekt#9948 edits `SharedTasks.kt` near the same two functions (a `sourceFragments`
  convention, not the version conventions), so a rebase may be needed before publication.
- Files: `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt` (the two registration
  functions and the helpers), `detekt-gradle-plugin/build.gradle.kts` (the two configurations `cliKotlinLibraries` and
  `cliKotlinClasspath`, the `buildConfig` fields and the block that reads the range from `kotlin-analysis-api-surface`)
  and `detekt-gradle-plugin/src/test/kotlin/dev/detekt/gradle/DetektJvmSpec.kt`. The version catalog does not change.
  The pull request changes no documentation: the website (`website/docs`) does not mention the language or API version
  options of the tasks.
- Commit subject and body, verbatim:

  ```text
  Pass default Kotlin versions to type resolution

  The detekt and create baseline tasks of a compilation took their
  language and API version from the Kotlin compile task only. When the
  compile task set none, which is the usual build, the task got none and
  detekt analysed the code at the language version of its own compiler.
  With a Kotlin Gradle plugin newer or older than that compiler, valid
  code came back as "compiler errors found during analysis".

  Fall back to the default of the Kotlin Gradle plugin for the language
  version and to the language version of the task for the API version, as
  the compiler defaults them. The fallback applies only when the selected
  tool version is the one of this plugin, the CLI of that release accepts
  the version, and the free compiler arguments of the task carry no
  language or API version. Otherwise nothing is passed, as before. The
  accepted range is read at build time from the Kotlin analysis API
  artifact that the CLI loads LanguageVersion from. A version set on the
  compile task or on the detekt task still wins, and when the compile
  task sets no API version, the API version follows a language version
  that is set on the detekt task.

  DetektJvmSpec asserted that the main compilation passes no version.
  Those assertions were the controls of the test for explicit versions,
  so they now expect the version of the applied Kotlin Gradle plugin.

  Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>
  ```

- Verification, JDK Temurin 17.0.21.1 (some plugin tests run only on JDK 19 or lower), Gradle 9.9.4 of the clone,
  every run with `--no-daemon`, no GitHub token in the environment, logs with their exit status kept outside the
  repository. Upstream CI also runs JDK 21 and 25, which were not run here. Every run of the last two code rounds used
  `-PenablePTS=false` and `--rerun-tasks` (or `--rerun` on the test task), and each log shows no `FROM-CACHE` test task,
  because the second review found test results that came from the build cache.
  - Removal of the guard (Part G, author decision of 2026-12-14), the commit `4e9de81e6e`. `PeerRead` and the rule "no
    default language version beside an API version set on the detekt task" are gone; one spec case changed (an API
    version below the default language version passes unchanged beside the default language version) and the case of an
    API version above the default is no longer tested, because that build is outside the promise. Every log is in
    `logs/r7`, starts with its versions, `HEAD` and command line and ends with its exit status.
    - The spec of the commit against the production code of the previous commit (`f8db5a903a`): 34 tests, 1 failed, exit
      1 (`spec-on-previous.log`): the case where only an API version of 2.2 is set on the detekt task, for both tasks,
      which got no `--language-version`. Semantic assessment: the target ran and failed on the planned assertion for the
      planned reason, with no setup or compile fault. With the change: 34 of 34 pass, 0 skipped, no
      `CircularEvaluationException` (`spec.log`, exit 0, 21 tasks executed).
    - The spec against the unchanged plugin sources of the base (the 23 cases that do not call
      `setKotlinVersionConventions` run, the other 11 cannot compile there): 9 failed and 14 passed, exit 1
      (`base-recount.log`). The 9 are the default versions of the main, baseline and test compilations, the plugin's own
      `toolVersion` set explicitly, the look-alike argument `-language-version-info` on the compile task and on the
      detekt task, and the three cases where only one version is set on the detekt task.
    - `./gradlew -PenablePTS=false -PwarningsAsErrors=true --rerun-tasks -pdetekt-gradle-plugin build -x detekt`
      (`plugin-build.log`): exit 0, BUILD SUCCESSFUL after 2 minutes 25 seconds, 22 tasks executed, none from the cache;
      unit suite 53 tests, none skipped (34 of them `DetektJvmSpec`), `functionalTest` 148 tests with 29 skipped,
      `functionalTestMinSupportedGradle` 2 tests.
    - `./gradlew -PenablePTS=false --rerun-tasks -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest
detektTestFixtures` (`plugin-detekt.log`): exit 0, BUILD SUCCESSFUL after 19 seconds, 13 tasks executed.
    - End to end with `main-SNAPSHOT` republished from this commit (`publish.log`; the jar holds no `PeerRead` class) and
      the CLI of the same release (`e2e-*.log`): Kotlin Gradle plugin 2.5.0 passes `--api-version 2.5 --language-version
2.5` and prints no header; 2.4.21 passes `2.4` for both, and the smart cast example prints no header, where the
      released alpha.8 prints it (`e2e-reverse-base.log`); 2.1.21 (JDK 17) passes neither flag and is green; the
      2.0.0-alpha.7 CLI selected through `toolVersion` gets no default and prints its header, by design; the control
      with explicit versions prints no header; an API version of 2.5 on the compile task fails in `compileKotlin` with and
      without the patch. A detekt task that sets only `languageVersion = "2.3"` passes `--language-version 2.3
--api-version 2.3` (`e2e-task-lang.log`), and one that sets only `apiVersion = "2.3"` passes `--api-version 2.3
--language-version 2.5` (`e2e-task-api.log`); both print the header, because the `Uuid` demo needs an opt-in at
      2.3.
    - Configuration cache, by hand on `detektMain` of a Kotlin Gradle plugin 2.5.0 project (`cc-run1.log` to
      `cc-run4.log`): the first run (`clean compileKotlin detektMain`) stored an entry and the second reused it; the
      third run (`compileKotlin detektMain --rerun`) stored its own and the fourth reused it; `detektMain` ran with both
      flags in all four runs. No log of this round holds `CircularEvaluationException` (the runs of the first attempt
      are in `cc-superseded/`).
  - Rebase onto `b8e3d96962` (2026-12-14), the commit `90a90e2ed6`: the diff against the new base equals the one
    before (`cmp`). The plugin build with `-PenablePTS=false --rerun-tasks -PwarningsAsErrors=true` (exit 0, 2 minutes
    1 second, 22 tasks executed) and the self-analysis of the four source sets (exit 0, 13 tasks executed) pass, with no
    `FROM-CACHE` line in either log (`logs/r8`).
  - Final check of the pull request text against the code (ADR-0013 step 6, a fresh agent on Opus), the commit
    `498025969a`: one HIGH finding (the API version follows a language version set on the detekt task only when the
    compile task sets no API version) and LOW wording findings, all fixed in the texts, the KDoc and the commit message,
    with no change of logic. The self-analysis of `detektMain` and `DetektJvmSpec` (34 of 34) pass again with
    `--rerun-tasks` and no `FROM-CACHE` line (`logs/r8/final-kdoc.log`).
  - Last code round (Part F), the commit `f8db5a903a` (first amended as `b9837e5217`; the two style findings of the
    self-analysis in the new spec went into the commit afterwards). It ran the code with the guard `PeerRead`, which
    Part G removed, so its entries are history. Every log is in `logs/r6` and starts with its
    versions, `HEAD` and command line and ends with its exit status.
    - Test first: the new and tightened cases of `DetektJvmSpec` against the production code of the previous round
      (`1c1e3eb846`), `./gradlew -PenablePTS=false -pdetekt-gradle-plugin test --rerun --tests
'dev.detekt.gradle.DetektJvmSpec*'`, no `FROM-CACHE`: 35 tests, 6 failed, exit 1 (`red.log`). Each of the 6 fails
      for both tasks, `detektMain` and `detektBaselineMain`, with the planned assertion: the four cases where only one
      version is set on the detekt task (language 2.3 on the task with the compile task's 2.3 got `--api-version 2.3`
      where 2.2 is expected, language alone got the default API version, and an API version below and one above the
      default got `--language-version 2.4` beside it) and two cases where a version in the free arguments of the detekt
      task got the defaults beside it. Semantic assessment: the target tests ran and failed on the planned assertion for
      the planned reason, with no setup or compile fault. The tightened compile-side cases pass on the old code. With
      the implementation: 35 of 35 pass, 0 skipped (`green.log`, exit 0, no `FROM-CACHE`).
    - The first implementation of the specified design (each convention reads the other property of the same task)
      failed 8 of the 35 cases with `CircularEvaluationException: Circular evaluation detected: task ':detektMain'
property 'apiVersion'` (`naive-cycle.log`). The `PeerRead` guard of the Contract fixed it; nothing else in the
      design changed.
    - The spec against the unchanged plugin sources of the base (the 22 cases that do not call
      `setKotlinVersionConventions` run, the other 13 cannot compile there): 8 failed and 14 passed, exit 1, no
      `FROM-CACHE` (`base-recount.log`). The 8 are the default versions of the main, baseline and test compilations, the
      plugin's own `toolVersion` set explicitly, the look-alike argument `-language-version-info` on the compile task
      and on the detekt task, and the two cases where a language version set on the detekt task decides the API
      version.
    - `./gradlew -PenablePTS=false -PwarningsAsErrors=true --rerun-tasks -pdetekt-gradle-plugin build -x detekt`
      (`plugin-build.log`): exit 0, BUILD SUCCESSFUL after 1 minute 59 seconds, 22 tasks executed and none from the
      cache; unit suite 54 tests, none skipped (35 of them `DetektJvmSpec`), `functionalTest` 148 tests with 29
      skipped (the Android cases and one case of `ReportMergeSpec`), `functionalTestMinSupportedGradle` 2 tests. The
      first attempt (`plugin-build-attempt1-testkit-lock-contention.log`) failed 5 functional cases with `Timeout
waiting to lock journal cache` in the TestKit directory, an environment fault in no way related to the change,
      and passed unchanged on the rerun.
    - `./gradlew -PenablePTS=false --rerun-tasks -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest
detektTestFixtures` (`plugin-detekt.log`): exit 0, BUILD SUCCESSFUL after 19 seconds, 13 tasks executed, no
      `FROM-CACHE`. The first attempt (`plugin-detekt-attempt1-style-findings.log`) failed `detektTest` with two
      findings in the new spec (`Indentation` and `FunctionSignature`), fixed in the same commit.
    - End to end with `main-SNAPSHOT` republished from this commit (`publish.log`) and the CLI of the same release
      (`e2e-*.log`): Kotlin Gradle plugin 2.5.0 passes `--api-version 2.5 --language-version 2.5` and prints no header;
      2.4.21 passes `2.4` for both, and the smart cast example prints no header, where the released alpha.8 prints it
      (`e2e-reverse-base.log`); 2.1.21 (JDK 17 through the clone's wrapper, as before) passes neither flag and is green;
      the 2.0.0-alpha.7 CLI selected through `toolVersion` gets no default and the `Uuid` project prints its header, by
      design; the control with explicit 2.5 and alpha.7 prints no header (`e2e-control.log`); only an API version of 2.5
      on the compile task fails in `compileKotlin` with and without the patch (`e2e-api-only-*.log`). New for this
      round: a detekt task that sets only `languageVersion = "2.3"` passes `--api-version 2.3 --language-version 2.3`
      (`e2e-task-lang.log`), and one that sets only `apiVersion = "2.3"` passes `--api-version 2.3` and no language
      version (`e2e-task-api.log`); both print the header, because the `Uuid` demo needs an opt-in at 2.3.
    - Configuration cache, by hand on `detektMain` of a Kotlin Gradle plugin 2.5.0 project (`cc-run1.log` to
      `cc-run3.log`): the first run stored an entry, the second (with `--rerun`) stored its own, the third reused it,
      and `detektMain` ran with both flags in all three runs. The first attempt of the reuse runs (without `--rerun`,
      `cc-first-attempt/`) found `detektMain` up to date and printed no command, which is why `--rerun` was added.
    - The issue draft run as written (`issue-*.log`, files generated from the draft by `scripts/make-issue-projects.py`
      of the scratch directory): alpha.8 with Kotlin Gradle plugin 2.4.21 prints the one-line summary and, with
      `debug = true`, the error `unsafe call on receiver of nullable type` and a CLI command with neither flag, and
      without `debug` it adds the hint line; alpha.7 with Kotlin Gradle plugin 2.5.0 prints the opt-in error and a
      command with neither flag; both controls with explicit versions print nothing and pass `--language-version` and
      `--api-version` (`2.4` and `2.5`). All five runs end with the build successful.
  - The entries below are the runs of the earlier rounds, kept as the history of the decision. They ran code that has
    since changed (the helpers `effectiveLanguageVersion` and `effectiveApiVersion` no longer exist).
  - Test first: `./gradlew -PenablePTS=false -pdetekt-gradle-plugin test --rerun --tests 'dev.detekt.gradle.DetektJvmSpec*'`
    with the new spec cases and helpers present, but the helpers ignoring `toolVersion` and the old prefix match of the
    free arguments: 28 tests, 4 failed on the planned assertions (three cases of another `toolVersion`, which still got
    the default versions, and the free argument `-language-version-info`, which was taken for a version), exit 1,
    `RED_EVIDENCE_OK` for two of the failing targets. Semantic assessment: the target tests ran and failed on the
    planned assertion for the planned reason, with no setup, compile or fixture fault. With the real implementation, 28
    of 28 pass, exit 0. An earlier version of the implementation computed the condition in a `map` over the task
    provider, which Gradle refuses before the compile task has run (`ProducerNotCompletedException`); the condition is
    now read through `flatMap` of the property.
  - The 17 cases of the spec that check task arguments, run against the unchanged plugin sources of the base (the 11
    that call the new helpers cannot run there): 5 failed (the main, baseline and test compilation default versions, the
    free argument that only looks like a version option, and the plugin's own `toolVersion` set explicitly), 12 passed,
    exit 1.
  - `./gradlew -PenablePTS=false -PwarningsAsErrors=true --rerun-tasks -pdetekt-gradle-plugin build -x detekt`: exit 0,
    BUILD SUCCESSFUL after 4 minutes 19 seconds, 32 tasks executed and none from the cache. The unit suite ran 47 tests with none skipped,
    `functionalTest` 148 tests with 29 skipped (28 cases of `DetektAndroidSpec` and of the Android cases of
    `DetektMultiplatformSpec` that need an Android SDK, and one case of `ReportMergeSpec`), `functionalTestMinSupportedGradle` 2 tests. The skipped
    number differs from the 31 of the first rounds because it is now summed from the XML reports. The first run with
    warnings as errors failed on a Java type mismatch warning in the new code (a `map` that returns null), which is why
    the helper's type is `Provider<KotlinVersion?>`.
  - `./gradlew -PenablePTS=false --rerun-tasks -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest
detektTestFixtures`, the verification of detekt's `AGENTS.md` and the code-style step (its formatting rules): exit 0,
    13 tasks executed. Earlier runs reported findings in the new code (`NoNameShadowing`, `SpacingAroundRangeOperator`,
    `HasPlatformType`, `FunctionSignature` and wrapping rules), fixed in the same commit.
  - End to end with the plugin built from the branch and published to the local Maven repository as `main-SNAPSHOT`
    (`-Dsnapshot=true`), and the CLI of the earlier base publication, which is built on Kotlin 2.5.0 (logs
    `e2e-*.log` of fix round 2, each with its versions, command line and exit status). Kotlin Gradle plugin 2.5.0 with
    that CLI passed `--api-version 2.5 --language-version 2.5` and printed no header. 2.4.21 passed `--language-version 2.4
--api-version 2.4`, and the reverse reproduction (Kotlin 2.4.21, the smart cast after an equality check) printed no
    header, where the released 2.0.0-alpha.8 printed it (`e2e-reverse-base.log`). 2.1.21, whose default is below the
    CLI's range, passed neither flag and the task was green (JDK 17 through the clone's wrapper, because the wrapper of
    this repository runs JDK 25 and Kotlin 2.1.21 fails its JVM target check). With the 2.0.0-alpha.7 CLI selected
    through `toolVersion` the plugin now passes no default, so the `Uuid` project printed its header and the opt-in error
    there, exactly as with the released plugin: this run is not cleared by the patch, by design (condition (c) of the
    Contract), and the first reproduction of the issue cannot be shown fixed with this branch, because the branch's CLI
    is built on Kotlin 2.5.0. The control of the issue, run as the draft writes it, printed no header
    (`e2e-control.log`). The case that sets only an API version (2.5 on Kotlin Gradle plugin 2.4.21) fails in `compileKotlin`
    with and without the patch (`e2e-api-only-*.log`). The CLI accepts an explicit `2.2` and fails on an explicit `2.1`,
    the edge that the range follows (logs `probe-explicit-*.log` and `cli-range-check.log`).
  - Text round after the third review (comments in `SharedTasks.kt` and in the build script of the plugin only, no
    logic and no test changed): both gates above rerun on the amended commit without cache, `-PenablePTS=false` and
    `--rerun-tasks`, JDK 17, `--no-daemon`, no GitHub token, and no `FROM-CACHE` line in either log. The build:
    exit 0, 32 tasks executed, BUILD SUCCESSFUL after 2 minutes 32 seconds. The self-analysis: exit 0, 23 tasks
    executed, BUILD SUCCESSFUL after 33 seconds (`logs/r4/plugin-build.log` and `plugin-detekt.log`; the logs start
    with the previous amendment as `HEAD`, because the comment edits were amended into the commit after the runs). The one
    manual check added by this round: with the plugin of this branch, `detektMain` of a Kotlin Gradle plugin 2.5.0
    project stored a configuration cache entry on the first run and reused it on a repeat of the same command, and the
    command line carried `--api-version 2.5 --language-version 2.5` in both runs (`logs/r4/cc-run*.log`). The plugin
    that the run used was the `main-SNAPSHOT` of the earlier amendment, which differs from the amended commit by
    comments only.
- Not applicable, with the evidence of 2026-12-14: Qodana (ADR-0013 steps 3 and 4) needs an inspection profile that the
  upstream project commits for IntelliJ IDEA, and detekt commits none (`.idea` holds only `icon.svg`) and no code style
  scheme, so the code-style step is detekt's own self-analysis above. Local CodeRabbit does not apply: detekt has no
  `.coderabbit.yaml`, no CodeRabbit activity shows in the search API, and the last six pull requests had human
  reviewers. The clone's `gradle-wrapper.jar` is the published jar of Gradle 9.8.2 (the last release that
  regenerated it) while the properties pin 9.9.4 with a SHA-256 of the distribution, so the jar's checksum was compared
  with Gradle's published list and matched 9.8.2, not 9.9.4.

### Maintainer review of 2026-12-14 and the simpler fix

The review: 3flex, 2026-12-14T21:34:20Z, changes requested at `5683203d83`, no inline comments,
https://github.com/detekt/detekt/pull/9993#pullrequestreview-6339999915. The notification e-mail of the first version
read: "> Prepared with an AI coding agent / No kidding. / Can we start with a minimal reproducer please? This looks like
an over-engineered solution and I think this can be fixed with something much simpler." At 2026-12-15T00:25:53Z the
review was edited to the quote of the footer and the last sentence only. The reproducers are in #9992, under Steps to
Reproduce.

The author decided on 2026-12-15 to rework the pull request into the simplest fix and to review the code himself before
anything is published. The rework went through two intermediate shapes that his review cut back: a range check from
three versions below detekt's own Kotlin (documented) to one above (only observed), and a helper
`siblingTask.setKotlinVersionConventions(detektTask...)` that reversed the reading order of the neighbouring
`detektTask.x.convention(siblingTask...)` lines. He then decided that an unsupported default may fail the task, as an
unsupported explicit version already does (Contract).

The new commit is `a0e5d001b725e7e5252c9e38a6902992d33d369c` on top of `5683203d83`, not pushed, in the scratch clone. It
adds `.orElse(detektTask.languageVersion)` to the API version convention and `.orElse(KotlinVersion.DEFAULT.version)` to
the language version convention of both registration functions, and nothing else in production code. Against the base
`b8e3d96962` (`git diff --numstat`): the build script 1 and 0 (the Kotlin Gradle plugin API on the unit test suite,
which `buildHealth` asks for because the spec reads `KotlinVersion`), `SharedTasks.kt` 5 and 0, `DetektJvmSpec.kt` 19
and 2: the two assertions of the main test expect the default, and one new test sets a language version on the detekt
and the create baseline task and expects it as the API version too.

The independent reviews of 2026-12-15 (a fresh agent on Opus and Codex, fact pass and reader pass; findings only) led
to the commit's earlier form `1e0759a4e1` being cut further: two of its three new tests repeated the main test or
checked behaviour the change does not touch, and their helpers went with them. The texts were corrected where every
pass agreed: setting a version on the detekt task does not restore the old no-flag behaviour, it keeps a build green;
the failure for an unsupported default is not "the same" as before, because core passed one flag; the manual runs
were on JDK 25; the free compiler arguments case is named again. Declined: dropping the motive paragraph of the reply
(the author asked for it), keeping the CLI question out of the reply (the author chose to ask), a test of Gradle's
convention precedence, and rewording the pushed commit `498025969a`.

Verification on JDK 17 through the clone's wrapper, `--no-daemon`, no GitHub token, `-PenablePTS=false`, the build cache
off, logs kept outside the repository (`logs/r14` for `a0e5d001b7`, `logs/r13` for the end-to-end runs of
`1e0759a4e1`, whose production code is the same):

- `DetektJvmSpec`: 3 of 3 pass.
- `-PwarningsAsErrors=true --rerun-tasks -pdetekt-gradle-plugin build -x detekt`, the self-analysis
  (`detektMain detektTest detektFunctionalTest detektTestFixtures`) and `:detekt-gradle-plugin:buildHealth`: exit 0.
- End to end on JDK 25 with the plugin published to the local Maven repository, each `clean compileKotlin detektMain`: Kotlin
  Gradle plugin 2.5.0 passes `--api-version 2.5 --language-version 2.5`; 2.4.21 with the smart cast example passes 2.4
  and prints no compiler-errors message; 2.5.0 with the 2.0.0-alpha.7 CLI selected (the `Uuid.generateV7()` example of
  the issue) passes 2.5 and prints no compiler-errors message; 2.1.21 fails `detektMain`.

The 2.1.21 failure shows only `Execution failed for task ':detektMain'` and `There was a problem running detekt.`, also
with `--stacktrace` (`e2e-kgp21-stacktrace.log`). Replaying the task's arguments against the CLI jar shows why. With
one rejected option the CLI's exception carries `"2.1" passed to --language-version, expected one of [...]`, and the
plugin shows it. With both `--api-version 2.1` and `--language-version 2.1` rejected, Clikt throws one
`MultiUsageError` whose message is null; `parseArguments` (`Main.kt`) passes it on as
`HandledArgumentViolation(e.message, usageText)`, and the plugin's `processResult` (`DetektInvoker.kt`) falls back to
its fixed text. The standalone CLI still prints the errors through the usage text. So the change makes this worse
for a build that sets only a language version of 2.1 on the compile task in core: core passes one flag and shows the
message, the new code passes both. The Clikt 5.2.1 sources (`core/exceptions.kt`, `output/AbstractHelpFormatter.kt`)
confirm it: `MultiUsageError` is built with a null message and only when there is more than one error, and Clikt itself
renders every error through `formatMessage` in the formatted help, which detekt keeps as `usageText`. Some single
Clikt errors also leave the message null by design, so the messages of `MultiUsageError.errors` would not cover them;
the guess at the fix, not verified, is to use the `usageText` when the message is null. No detekt issue reports it. On 2026-12-15 the author chose to ask the maintainer in the reply whether to fix it in
this pull request or in a separate one; a pending todo tracks it.

Published on 2026-12-15 after the author's review and approval: `a0e5d001b7` pushed on top of `5683203d83` without a
force-push, the pull request body replaced with the Pull request draft above, and the reply posted at the author's
request (https://github.com/detekt/detekt/pull/9993#issuecomment-7723002002, with the AI footer by his decision). The
re-request of the review failed with HTTP 404, because a contributor from a fork cannot request reviewers; the
`@3flex` mention of the reply notifies the maintainer instead. Waiting for the maintainer's answer, which also decides
the pending todo on the hidden CLI error.

### Approval of 2026-12-24

On 2026-12-16T21:24:13Z the maintainer `3flex` wrote to the maintainer `cortinico` that he would review again when he
had a chance, or that another maintainer could look if it was urgent
(https://github.com/detekt/detekt/pull/9993#issuecomment-7786255964). On 2026-12-24T20:26:05Z `cortinico` approved
`a0e5d001b7`: the code looks good, the blast radius is limited, and the fix can
be merged and included in the next alpha (https://github.com/detekt/detekt/pull/9993#pullrequestreview-6500760192).

The changes requested by `3flex` on 2026-12-14 still stand, so the pull request is blocked from merging with every check
green. Nobody has answered the question about the hidden CLI error, so its todo keeps waiting. The next step is the
maintainers' merge, and no reply from this side is needed.

## Possible follow-up

A "fail on compiler errors" option for the type resolution tasks is the other half of what this repository's
`DetektCompilerErrorGate` does (docs/tooling.md): it fails a task when the header `compiler errors found during analysis`
appears, because in detekt the header is the only sign and the build stays green, as #9293 describes. Search of
2026-12-14 in the issues and pull requests of detekt/detekt (read-only `gh search`): `fail on compiler errors`,
`compiler errors fail build`, `compiler errors type resolution fail`, `treat compiler errors as failure` and `compiler
errors found during analysis fail` return nothing, in issues and in pull requests. The hits for `compiler errors` are
reports of other causes of the same header (#9602, #7531, #9793, #9304, #9402, #9138) and #9293, which asks to silence
the message, so nobody has asked to make it fail.

Recommendation: worth proposing, as its own feature issue, and not before the maintainers have answered the
language-version issue. It has to be opt-in and off by default, because the open reports above show causes that a
project cannot fix today, and a hard failure would break builds that pass now; its name and default are the
maintainers' call. Waiting also keeps this fix small, and it removes the cause that this repository met, which is what
makes the option less urgent for most users. Nothing of it is in the pull request.
