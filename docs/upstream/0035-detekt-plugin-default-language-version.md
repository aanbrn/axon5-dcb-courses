---
id: "UP-0035"
product: "kotlin"
product-version: "2.5.0"
status: "reported"
workaround: true
upstream: ["https://github.com/detekt/detekt/issues/9992", "https://github.com/detekt/detekt/pull/9993"]
reported: "2026-12-14"
updated: "2026-12-28"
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
and `:contracts-kernel` (`detektMain`, `detektTest`). The errors were of two kinds, and only the smaller kind goes away
when detekt gets another language version. Name-based destructuring (`(val prefix, val uuid) = ...`,
`val [uuid, window] = ...`) was reported as
`the feature "name based destructuring" is experimental and should be enabled explicitly`, because Kotlin 2.5 made it
stable and Kotlin 2.4.10, which detekt 2.0.0-alpha.7 bundles, still marks it experimental. It made up 178 of the 181
errors counted in that run, and no language version clears it: detekt's compiler 2.4.10 reports the feature as
experimental whatever version it is given (the control run below shows it), so it needed the bridge flag described under
Workaround until detekt itself ran on Kotlin 2.5. The other 3 errors are the `Uuid.generateV4` and `Uuid.generateV7`
factories, reported as `this declaration needs opt-in` because they need no opt-in at API version 2.5. They disappear
when detekt is given language and API version 2.5, which the workaround does, and that is why the reproduction below
uses the `Uuid` factories.

Observed again outside this repository on 2026-12-14 (Minimal reproduction below): detekt 2.0.0-alpha.7 prints the
header and passes no language version, an explicit language and API version in the compile task clears it, and detekt
2.0.0-alpha.8 prints no header only because it is built on Kotlin 2.5.0. Its plugin still passes no language version.
`SharedTasks.kt` is byte-identical at the tag `v2.0.0-alpha.8` and at `main` (`243ae073`, pushed 2026-12-13): it sets
the `languageVersion` and `apiVersion` conventions of both registration functions from the compile task only, with no
fallback.

The gap is open whenever the Kotlin Gradle plugin's default language version differs from the Kotlin that the latest
detekt bundles. So it can come back with each Kotlin language release, until Kotlin 2.5.20 sets both versions on the
compile tasks (Removal criteria).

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
`DetektKmpJvmCompilations.kt` and `DetektAndroidCompilations.kt` are their only callers, so the JVM, Android
and shared-project cases all have this gap.

How the related work differs is in Prior reports. The closest, detekt/detekt#7471, passes the versions of source sets to
the tasks without type resolution; it concerns other tasks and another source of the versions.

## Workaround

`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts` hands each type-resolved detekt task the versions the
compile task uses. `effectiveLanguageVersion` is the language version of the compile task, or `KotlinVersion.DEFAULT`
when that task sets none. Below the marker, the `languageVersion` convention of the detekt task takes it, and the
`apiVersion` convention takes the API version of the compile task, or else the same language version, which is what the
compiler does when a build sets none. `KotlinVersion.DEFAULT` is the right default here, because no module selects
another compiler through `kotlin.compilerVersion`.

Observed in this repository on 2026-12-14 (HEAD `c6b2c844`, detekt 2.0.0-alpha.7, Kotlin Gradle plugin 2.5.0, no module
sets a language or API version): `./gradlew :contracts-kernel:detektMain --rerun` with detekt's debug output switched on
by an init script (no repository file changed) printed a command line with `--analysis-mode full`, `--language-version
2.5` and `--api-version 2.5`, so our `orElse(KotlinVersion.DEFAULT)` fallback hands detekt the plugin default (2.5)
although the compile task sets no version. The same command line carries the bridge flag
`-Xname-based-destructuring=only-syntax`.

`DetektCompilerErrorGate` (docs/tooling.md) fails the type-resolved tasks of this repository when the header comes back,
so the symptom cannot return unnoticed.

The bridge flag that the same block passed on the observed command line was a separate matter: it covered the
destructuring errors that the version fix cannot clear on detekt 2.0.0-alpha.7. It was not part of this record, and it
left on 2026-12-20 (quick task 261220-b9r), when detekt 2.0.0-alpha.8 analysed the modules without it.

- `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`: the `languageVersion` and `apiVersion` conventions of
  the type-resolved detekt task (one `UPSTREAM: UP-0035` marker).

## Removal criteria

The workaround of this repository can go when its build is on Kotlin 2.5.20 or later. From that version on, the Kotlin
Gradle plugin sets the language version and the API version of every compile task
([KT-92039](https://youtrack.jetbrains.com/issue/KT-92039)), and the detekt plugin already passes on what the compile
task sets (Root cause). On 2026-12-27 the newest stable release is 2.5.0. KT-92039 is planned for 2.5.20-Beta2: with
2.5.20-Beta1 the detekt tasks still get no version (probe of 2026-12-27), because KT-85938, which that release contains,
sets the versions only for a compiler selected through `kotlin.compilerVersion`.

Then delete the two conventions, `effectiveLanguageVersion`, `compileOptions` and the marker.

No release of detekt ends the need. The pull request of this record changes what detekt says about the versions, not
which versions it uses. That is why the record names `kotlin` as its product, although the gap is in detekt: a pull
request that bumps `kotlin` shows this record in its advisory (ADR-0031).

## How to verify removal

In a scratch copy of this repository without the two conventions, on Kotlin 2.5.20 or later, run
`./gradlew :contracts-kernel:detektMain --rerun` with detekt's debug output. The record is resolved when the printed
command line carries `--language-version` and `--api-version`, both with the default of the Kotlin Gradle plugin (`2.5`
for Kotlin 2.5.20), and the output has no `compiler errors found during analysis` line. A detekt release that contains
the pull request shows the opposite case by itself: it prints `No language version is set.` when the version is missing.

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
  that the bundled compiler supports (2.0 to 2.5 at the time). So a project on an older Kotlin version cannot tell
  detekt its own version, and gets the CLI's rejection when it tries.
- [#7399](https://github.com/detekt/detekt/pull/7399), merged 2024-06-24: added the `--api-version` CLI argument.
  [#9880](https://github.com/detekt/detekt/issues/9880) and [#9881](https://github.com/detekt/detekt/pull/9881), merged
  2026-11-11: the plugin's own API and language version. Neither touches the task conventions.
- [#9948](https://github.com/detekt/detekt/pull/9948), open: analyses the source sets of a project that targets several
  platforms as separate modules. It touches the compiler configuration in `detekt-core`, but not the place of the
  message, so it is no competing change.

Reported on 2026-12-14, after a last search that found no new report or competing pull request:

- [#9992](https://github.com/detekt/detekt/issues/9992), the issue, from the issue draft below.
- [#9993](https://github.com/detekt/detekt/pull/9993), the pull request (section Upstream fix).

No search is recorded for the texts of 2026-12-15 and of the morning of 2026-12-27. The one of 2026-12-27 for the
current version covered the issues and pull requests in every state through the GitHub search API
(`"language version" warn` since 2026-06-01, `"effective" "language version"`, `"--language-version"`, `"KT-85938"`,
`"KT-92039"`, `"languageVersion"` and `"compiler errors found during analysis"` of the last weeks), the discussions
(`language version`) and the files of all 34 open pull requests. Nothing reports the gap a second time or proposes such
a message. Two open pull requests touch the same file or its neighbour,
[#9892](https://github.com/detekt/detekt/pull/9892) (one line of `Lifecycle.kt`) and #9948.

## Contract

The contract of `d3b8221c8e`, published since 2026-12-27. The commits after it, up to the head `fa2317aa55` of
2026-12-28, only move and complete its tests. Core is `Lifecycle.analyze()` in `detekt-core` at `b8e3d96962`, the commit
of `main` from which the branch starts.

- **Difference from core.** When detekt runs with type resolution (`--analysis-mode full`) and gets no language version,
  it prints the language version and the API version that it uses, and how to set another one. A language version counts
  as set when it comes as `--language-version` or as `-language-version` among the free compiler arguments.
- **Boundary.** Everything else behaves as core: the versions that detekt uses, the findings and the result of the run.
  Two cases that the proposal of `3flex` includes print nothing. Without type resolution, the plain `detekt` task and the
  source set tasks never get a version from the build, on no Kotlin version
  ([#7471](https://github.com/detekt/detekt/issues/7471)), so they would print the message in every build. When only the
  API version is missing, the compiler derives it from the language version, in the build of the project and in detekt
  alike. The fix has no documentation, because `3flex` asked for documentation changes in a pull request of their own;
  the body states the boundary.
- **Rejection.** None.
- **Changes of the contract.**
  - 2026-12-14, `498025969a`: the plugin passes the default of the Kotlin Gradle plugin, only when it can be sure that
    the CLI accepts it.
  - 2026-12-15, `a0e5d001b7`: it passes that default without the checks.
  - 2026-12-27, `603a0f65f7`: the default follows `compilerVersion`, and the API version is left to the compiler.
  - 2026-12-27, `d3b8221c8e`: the plugin passes no default, and detekt reports the versions instead, by the author's
    decision of 2026-12-27 to follow the proposal of `3flex`. This `widens the contract`, a separate decision of the
    author on 2026-12-27: a user of the CLI, who was outside of it before, sees the message too.
- **Open questions to the maintainers** about the intent of core: none.

## Local CodeRabbit review

Run on 2026-12-27 with CLI 1.0.0, the pinned version, on `51e40c61dc`, the first form of the commit that became
`603a0f65f7`. It compared the branch with `main` of detekt/detekt, whose merge base was
`b8e3d969625fd8c93e67593cda86578e8a1d68e2`. The CLI said that the repository is not connected to an organization of the
account and used the free allowance. It had no findings.

ADR-0030 asks for no run, because detekt does not use CodeRabbit (checked on 2026-12-14), and neither `d3b8221c8e` nor
the commits after it had one.

## Upstream issue draft

Published on 2026-12-14 as [detekt/detekt#9992](https://github.com/detekt/detekt/issues/9992), word for word, in the
headings of the template `.github/ISSUE_TEMPLATE/bug_report.md`.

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

Published on 2026-12-27 as the title and the body of [detekt/detekt#9993](https://github.com/detekt/detekt/pull/9993),
word for word. The earlier bodies are in the history of this record: the one of 2026-12-14, with its sections Solution,
Behavior change and Verification, at the commit `c78062c3`, and the one of 2026-12-15 at the commit `5b00b6ca`. The one
of the morning of 2026-12-27 is in the edit history of the pull request.

Title: Warn when no language version is set for type resolution

````markdown
When a build sets no Kotlin language version, the Gradle plugin passes none to detekt. The same happens when the CLI runs without `--language-version`. detekt then analyzes the code with the language version of the Kotlin it is built on. When the project compiles with another version, detekt can report compiler errors in code that compiles, as in #9992, and nothing in the output points to the reason.

Now detekt says which versions it uses and how to set another one:

```
No language version is set. The code is analyzed with language version 2.5 and API version 2.5.
Run detekt CLI with --language-version or set `kotlin { compilerOptions { languageVersion = ... } }` in Gradle to use the version your project compiles with.
```

It only does this with type resolution. The tasks that run without it, the plain `detekt` task and the source set tasks (#7471), don't get a version from the build, so they would print the message every time. It also stays silent when only the API version is missing, because the compiler derives that one from the language version.

In a Gradle build, `detektMain` and the other tasks that the plugin creates for a compilation take their versions from the compile task. They stop printing the message once the build sets a language version or moves to Kotlin 2.5.20, which will set the language and API version on the compile tasks ([KT-92039](https://youtrack.jetbrains.com/issue/KT-92039)). This PR doesn't change the versions detekt uses, so the errors of #9992 stay just as long.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

## Upstream fix

The pull request [detekt/detekt#9993](https://github.com/detekt/detekt/pull/9993) comes from the branch
`fix/type-resolution-default-language-version` of the fork `aanbrn/detekt`. At first it changed the versions that detekt
uses, and since 2026-12-27 it tells the user about them. Its approach changed three times, each time after a review of
the maintainer `3flex`.

### Earlier versions

- **2026-12-14, `498025969a` and `5683203d83`.** The plugin read the range of versions that the CLI accepts at build
  time and passed the default of the Kotlin Gradle plugin only inside it. `3flex` requested changes the same day: "This
  looks like an over-engineered solution and I think this can be fixed with something much simpler."
  ([review](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6339999915))
- **2026-12-15, `a0e5d001b7`.** The plugin passed that default without any check, as the language version and as the API
  version. The [reply](https://github.com/detekt/detekt/pull/9993#issuecomment-7723002002) also asked whether to fix,
  here or in a separate pull request, that Gradle hides the message of the CLI when the CLI rejects both versions.
  Nobody has answered that, and the pending todo "Offer detekt a fix for the hidden CLI argument error" tracks it.
- **2026-12-24.** `cortinico`, another maintainer, approved `a0e5d001b7`
  ([review](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6500760192)).
- **2026-12-27, `603a0f65f7`.** `3flex` had pointed to the fixes of Kotlin 2.5.20 on 2026-12-26 and offered two ways: to
  document the gap or to behave as those fixes
  ([review](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6517380050)). The author kept the fix in the
  code, so that nobody before Kotlin 2.5.20 has to set the versions by hand. The default followed `compilerVersion`, and
  the migration guide said what to set on Kotlin 2.1
  ([reply](https://github.com/detekt/detekt/pull/9993#issuecomment-8116720806)). Codex, two reader passes and the local
  CodeRabbit review had read earlier forms of it, with a longer body and reply. The author rejected those two texts,
  because they were not in the style of the project, and approved shorter ones. The code and the guide text that the
  open findings were about are gone.

The versions before `603a0f65f7`, with their contract, texts, reviews and checks, are told in full in this record as it
stood at the commit `5b00b6ca` of this repository.

### The review of 2026-12-27 and the current version

`3flex` requested changes again, two and a half hours after the reply
([review](https://github.com/detekt/detekt/pull/9993#pullrequestreview-6520981803)): "I still don't like this approach."
The review proposes instead to "add a warning if API version or language version isn't set, and report the effective API
and language version that will be used instead", in the CLI or in core, because the gap concerns everybody who runs the
CLI directly. Two inline comments ask to take the change of the migration guide
[out of the pull request](https://github.com/detekt/detekt/pull/9993#discussion_r5066013387) and to add functional
tests [for the default](https://github.com/detekt/detekt/pull/9993#discussion_r5066021657).

The author decided on the same day to follow the proposal, to warn only with type resolution, and to answer with a new
commit on top of the earlier ones instead of rewriting the branch. `d3b8221c8e` is that commit:

- **Code.** `Lifecycle.kt` in `detekt-core` prints the message right before detekt looks for compiler errors.
- **Tests.** They run detekt with type resolution: without a language version it names the versions it uses, and with
  one it prints nothing, for each way to set one. An older test in `RunnerSpec` of `detekt-cli` expects no output from a
  run without type resolution.
- **Nothing else.** The commit takes back what the earlier ones changed in the Gradle plugin and its tests, the build
  files and the migration guide, so the pull request changes only `Lifecycle.kt` and the file of the tests.

It goes less far than the proposal, and the boundary of the contract gives the reasons. The title and the body above
were published on 2026-12-27 together with
this [reply](https://github.com/detekt/detekt/pull/9993#issuecomment-8123879295):

```markdown
Agreed, that's better. d3b8221c8e takes the plugin change, its tests and the migration guide note out of this PR. Instead, detekt now prints a message with the language and API version it uses when no language version is set. It's in core, so the CLI has it too.

The message only appears with type resolution. Otherwise the plain `detekt` task would print it in every project, even on Kotlin 2.5.20, because it never gets a version from the build. When only the API version is missing, nothing is printed: the compiler takes it from the language version, so detekt already uses the right one.

This doesn't fix #9992 itself, Kotlin 2.5.20 will, so I took `Fixes #9992` out of the description. Fine with me if you close it together with this PR.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

The two inline comments got no answer of their own, by the author's decision: the code and the text that they are about
are gone, and the reply says so.

`d3b8221c8e` put the tests into `RunnerSpec`, away from the code they test. On 2026-12-28 the author asked whether the
change stands in the right places. The message does: core alone knows both the analysis mode and the versions in effect,
and the CLI and the Gradle tasks both run it. The tests did not, because the maintainers test a change of `Lifecycle.kt`
in `detekt-core`. The commit `6847b70bca` moved them into the new `LifecycleSpec` there. The move lost two checks, which
`03063185d7` brought back the same day: that the analysis ends without an error, and the option `-language-version 2.3`
in two arguments. `fa2317aa55` then made the test check the reason that the message gives. The title, the body and the
reply stayed as they were.

### Reviews before the publication

All passes ran on 2026-12-27. The fact passes read `873aab2279`, an earlier form of the published commit with the same
behaviour, and longer drafts of the texts. The reader passes read the drafts of the description and of the replies.

- Fresh agent on Claude Opus, fact pass: no HIGH finding.
- Codex, fact pass: one HIGH finding.
- Fresh agent on Claude Opus, reader pass, two rounds.
- Codex, reader pass, two rounds.

After the last reader pass the author shortened the reply and approved every text. No review read those last changes.

| Finding                                                                                                                                                                 | Inside contract?   | Answer                                                                                      |
| ----------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------ | ------------------------------------------------------------------------------------------- |
| Codex, HIGH: the prefix match of `-language-version` is wrong for a value of `-P`, for arguments after `--` and for an argument file that comes through the tooling API | No                 | Declined. The three inputs are exotic, and the only effect is a message too many or too few |
| Codex, MEDIUM: no test runs without `--api-version`                                                                                                                     | Yes                | Declined. The Gradle builds of the checks cover that case                                   |
| Codex, MEDIUM: setting `languageVersion` in the `kotlin` block can change how the project compiles                                                                      | Yes                | Declined. The sentence is the one that `DetektMessageCollector` already prints              |
| Opus, MEDIUM: #7471 was cited for the plain `detekt` task alone, but it is about the source set tasks                                                                   | Yes                | Fixed in the description and the contract, which name both                                  |
| Opus, MEDIUM: "each type resolution task" was too wide for the tasks that take their versions from the compile task                                                     | Yes                | Fixed: "the tasks that the plugin creates for a compilation"                                |
| Opus, MEDIUM: the advice does not help a detekt task that a build registers itself                                                                                      | Yes                | Declined, and told to the author                                                            |
| Opus, LOW: Kotlin 2.5.20 ends the case only for Gradle builds                                                                                                           | Yes                | Fixed: the description says so of the Gradle tasks alone                                    |
| Opus, LOW: a project on Kotlin 2.1 cannot follow the advice, because detekt does not accept that version                                                                | Yes                | Declined. The CLI then says which versions it accepts                                       |
| Readers: the reply and the answers repeated and did not connect with each other, and one promised more than the change does                                             | Not about the code | Fixed: one reply is left                                                                    |
| Readers: the footer about the AI agent could go                                                                                                                         | Not about the code | Declined, because ADR-0030 requires it                                                      |

### Reviews of the moved tests

`6847b70bca` and `03063185d7` were published on 2026-12-28 without the reviews that ADR-0030 asks for before a
publication, and the author was not told so. A fresh agent on Claude Opus and Codex then read each of them. `fa2317aa55`
had both reviews before the author approved it. No review had a HIGH finding. A finding that came back on a later commit
stands once.

Fixed in `03063185d7`:

- Opus and Codex, MEDIUM: a test that expects no output passes when the analysis fails.
- Opus and Codex, MEDIUM: the option in two arguments is no longer tested.

Fixed in `fa2317aa55`:

- Codex, LOW and then MEDIUM: the test passes when the message no longer says that no language version is set.
- Opus, LOW: the parameter `languageVersion` holds a whole option and hides the property of the same name.

Declined:

- Opus and Codex, LOW: no test of core runs without type resolution. `Default configuration without issues` in
  `RunnerSpec` fails when the message appears there.
- Codex, MEDIUM, and Opus, LOW: no test shows that the CLI passes the versions and both forms of the option on. The pull
  request changes no file of the CLI, and `CliArgsSpec` tests how the CLI reads its options.
- Codex, MEDIUM: no test leaves out the API version. The condition reads only the language version and the free compiler
  arguments.
- Codex, LOW: the tests that expect no output refuse any output, not only the message. `RunnerSpec` checks its output
  with `isEmpty()` too.
- Codex, LOW: the class name does not name the message, and a nested group could. A spec there has the name of the class
  it tests, as `DefaultConfigProviderSpec` beside it, and every test in the class is about this message, so a group
  would hold them all.
- Codex, LOW: the names of the helper and of the first test without a message could say more. `analyzeFull` names the
  analysis mode that it sets, and the name of the other test adds the free compiler arguments.
- Codex, LOW: the API version stands in the test twice, as the input and in the expected text. It is an example value
  that no other code owns.

Open in `fa2317aa55`, which the author approved for the push after seeing both:

- Opus, LOW: the test passes without the advice in the message.
- Codex, LOW: the test passes when any free compiler argument silences the message.

A local commit tried to close them. Codex found that it had lost the case without free arguments, which is the usual
one, and that the test still passed without the Gradle half of the advice. The commit was dropped, because the tests
would have grown for two LOW findings.

### Checks

Before the publication, on the merge of `873aab2279` with the `main` of that day (`1a5118c95a`): `./gradlew build`, the
detekt tasks of all modules, `buildHealth` and the build of the Gradle plugin with its functional tests passed, with
JDK 21. The Android tests were skipped, because no Android SDK is installed. The first new test fails without the
message, and the second when detekt does not look for a language version that is set.

`d3b8221c8e` replaced that commit before the publication. It differs only in how the source builds the string of the
message and in the names of the tests, so only the tests of core and the CLI and their detekt tasks ran again. The CI of
the pull request then passed on `d3b8221c8e` in all 21 checks.

Small Gradle builds of two modules ran the detekt of that merge. On Kotlin 2.5.0 without a version, `detektMain` and
the `detektMainJvm` of modules with `kotlin("multiplatform")` print the message once for each module, and the plain
`detekt` prints nothing. On Kotlin 2.4.21 with `languageVersion` set to 2.4, as the message advises, `detektMain` prints
nothing either.

Before each of `6847b70bca`, `03063185d7` and `fa2317aa55`, the build of core and the CLI with all their tests,
`buildHealth` and the detekt tasks of core passed on the branch, and so did those of the CLI, without `detektMain` for
`03063185d7`, which changes no file of the CLI. The other modules and the Gradle plugin, which `contribute-to-detekt`
names for a change of core too, were left out before the publication.

They ran on `fa2317aa55` right after it: the build and the detekt tasks of all modules, the build of the plugin with its
functional tests, and once more the detekt of the checkout over the whole repository. All passed, no test or check
result came from the build cache, and the 29 Android tests were skipped as before. The CI of the pull request passed on
all three commits, each time in all 21 checks, but took the results of the plugin tests from its build cache.

### What the pull request waits for

The review of `3flex`, which the author requested again on 2026-12-27. Until it comes, the changes that `3flex`
requested block the merge.

When the pull request is merged, the case stays open, because detekt still uses its own version. It ends with Kotlin
2.5.20 (Removal criteria).

## Possible follow-up

A "fail on compiler errors" option for the type resolution tasks is the other half of what this repository's
`DetektCompilerErrorGate` does (docs/tooling.md): it fails a task when the header `compiler errors found during analysis`
appears, because in detekt the header is the only sign and the build stays green, as #9293 describes. Search of
2026-12-14 in the issues and pull requests of detekt/detekt (read-only `gh search`): `fail on compiler errors`,
`compiler errors fail build`, `compiler errors type resolution fail`, `treat compiler errors as failure` and `compiler
errors found during analysis fail` return nothing, in issues and in pull requests. The hits for `compiler errors` are
reports of other causes of the same header (#9602, #7531, #9793, #9304, #9402, #9138) and #9293, which asks to silence
the message, so nobody has asked to make it fail.

Recommendation: worth proposing, as its own feature issue, and not before the maintainers have settled the pull request
of this record. It has to be opt-in and off by default, because the open reports above show causes that a project cannot
fix today, and a hard failure would break builds that pass now; its name and default are the maintainers' call. Kotlin
2.5.20 removes the cause that this repository met, which makes the option less urgent for most users. Nothing of it is
in the pull request.
