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
experimental whatever version it is given (the control run below shows it), so it needs the bridge flag described under
Workaround until detekt itself runs on Kotlin 2.5. The other 3 errors are the `Uuid.generateV4` and `Uuid.generateV7`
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
alpha.8). So for the 79 days from 2.5.0-Beta1 on 2026-09-23 to 2.0.0-alpha.8 on 2026-12-11, the latest detekt release
(alpha.6 until 2026-11-29, then alpha.7) bundled a Kotlin older than the plugin default, and 9 of those days came after
the final 2.5.0. The window before it lasted 74 days from 2.4.0-Beta1 to alpha.4, 10 of them after the final 2.4.0. The
Kotlin documentation says language releases come once in 6 months (`kotlinlang.org/docs/releases.html`), and 2.4.0
(2026-06-03) and 2.5.0 (2026-12-02) are six months apart, so a Kotlin 2.6 beta is to be expected around late March 2027
and the next window with it. That last statement is a forecast from two intervals, not a published date.

The reverse direction exists too, and it is a problem of the current release. A project on Kotlin Gradle plugin 2.4.21
(default language version 2.4) that detekt 2.0.0-alpha.8 analyses at language version 2.5, because its compiler is
Kotlin 2.5.0, can get compiler errors for code that is valid at 2.4. Probed on 2026-12-14 with the first candidate taken
from the Kotlin 2.5 compatibility guide (the smart cast after an equality check that Kotlin 2.5 disables, KTLC-410,
`kotlinlang.org/docs/compatibility-guide-25.html`): in a project with `kotlin("jvm") version "2.4.21"` and
`dev.detekt` 2.0.0-alpha.8, one function `fun <T : CharSequence?> firstLength(a: String?, b: T): Int { if (a == b) {
return a.length }; return 0 }` compiles at 2.4, and `detektMain` prints `There were 1 compiler errors found during
analysis` (`unsafe call on receiver of nullable type`) with no `--language-version` on the command line. With the language
and API version set to 2.4 in `compilerOptions` the plugin passes `--language-version 2.4 --api-version 2.4` and no header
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
- Control, the same project with `kotlin { compilerOptions { languageVersion.set(KotlinVersion.KOTLIN_2_5);
apiVersion.set(KotlinVersion.KOTLIN_2_5) } }`: the plugin forwards `--language-version 2.5` and `--api-version 2.5`,
  and no header appears.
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
with language and API version 2.4 in `kotlin { compilerOptions }` passes `--language-version 2.4 --api-version 2.4`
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
`CliArgs.kt` filters (`LanguageVersion.entries` without the unsupported ones) is the Kotlin compiler's own: in
`kotlin-compiler-embeddable` 2.5.0, the version of `kotlin-analysisApi` at `243ae073`, `LanguageVersion.FIRST_SUPPORTED`
is 2.2 and the last entry is 2.7, so the CLI accepts 2.2 to 2.7. Probes of 2026-12-14 agree with it: an explicit `2.2`,
`2.6` and `2.7` are accepted, and `2.1`, `3.0` and `9.9` make the task fail with `There was a problem running detekt.`
(the CLI's usage error is not printed in the build output). The plugin's other tasks (`detektMain`, `detektBaselineMain`
and their siblings for every compilation) all come from the two registration functions: `DetektJvmCompilations.kt`,
`DetektKmpJvmCompilations.kt` and `DetektAndroidCompilations.kt` are their only callers, so one change covers the JVM,
Android and shared-project cases.

How the related work differs is in Prior reports. The closest, detekt/detekt#7471, passes the versions of source sets to
the tasks without type resolution; it concerns other tasks and another source of the versions.

## Workaround

`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts` hands each type-resolved detekt task the versions the
compile task uses. Lines 107-108 define `effectiveLanguageVersion` as the compile task's `languageVersion` with the
fallback `orElse(KotlinVersion.DEFAULT)`, line 116 holds the marker `UPSTREAM: UP-0035` on its own line, line 117 sets
the task's `languageVersion` convention from it, and lines 118-120 set the `apiVersion` convention to the compile task's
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

The bridge flag in the same block is a separate matter: it covers the destructuring errors that the version fix cannot
clear on detekt 2.0.0-alpha.7, and its own removal trigger is stated in the code comment (a detekt release whose analysis
runs on Kotlin 2.5 or later, 2.0.0-alpha.8 being the first). It is not part of this record and stays as it is.

- `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`: the `languageVersion` and `apiVersion` conventions of
  the type-resolved detekt task (one `UPSTREAM: UP-0035` marker).

## Removal criteria

A detekt release whose plugin, when the compile task sets no language version, hands the type-resolved task the language
version that the compiler uses by default (as far as the CLI accepts it), and an API version that follows it, observed as
in How to verify removal. This record's own pull request or another change may bring it. Then delete the two
conventions, `effectiveLanguageVersion` and the marker, and keep `compileOptions`, which the bridge flag still uses.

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

Nothing has been reported upstream yet; the issue and pull request drafts follow below.

## Contract

The contract of the fix prepared in a scratch clone of detekt/detekt (ADR-0013, amendment of 2026-12-11), written before
the first line of the fix and revised on 2026-12-14 after the first fresh-agent review (see Changes of the contract).
Core is `registerJvmCompilationDetektTask` and `registerJvmCompilationCreateBaselineTask` in `SharedTasks.kt` at
`243ae073`, with the CLI that receives their arguments.

- Differences from core: when the compile task of a compilation sets no language version, the `languageVersion`
  convention of the type-resolved detekt task and of the create-baseline task of that compilation falls back to
  `KotlinVersion.DEFAULT`, the default of the Kotlin Gradle plugin, so the argument is no longer left out. When the
  compile task sets no API version, the `apiVersion` convention falls back to the language version that applies, as the
  compiler defaults it. A default is passed only when both conditions hold: (a) it lies inside the range of language
  versions that the CLI of the same release accepts, which is the range of the Kotlin compiler the CLI is built on (2.2
  to 2.7 at `243ae073`), and (b) the `freeCompilerArgs` of the compile task carry neither `-language-version` nor
  `-api-version`. Otherwise nothing is passed, exactly as in core. `KotlinVersion.DEFAULT` takes its value from the
  Kotlin Gradle plugin on the build's classpath, not from the API jar that the detekt plugin is compiled against (2.1.0):
  the plugin built with the fix and published to the local Maven repository passed `--language-version 2.5 --api-version
2.5` with Kotlin Gradle plugin 2.5.0 and `--language-version 2.4 --api-version 2.4` with 2.4.21, and nothing with 2.1.21
  (logs `e2e-r2-kgp24.log`, `e2e-r2-kgp25.log` and `e2e-r2-kgp21.log`, 2026-12-14).
- How the plugin knows the range: the plugin build reads `LanguageVersion.FIRST_SUPPORTED` and the last entry of
  `LanguageVersion` from `kotlin-compiler-embeddable` at the `kotlin-analysisApi` version, which is the compiler the CLI
  filters in `CliArgs` (`entries` without the unsupported ones), and writes both into `BuildConfig`. The range cannot fall
  behind the CLI, because both come from one version key. The alternative, a constant in the plugin that is updated with
  each Kotlin bump, would drift without a sign. The cost is one catalog entry and a short block in the build script of the
  plugin.
- Boundary rule: everything else behaves as core. A language or API version that the compile task sets passes unchanged
  (even one that the CLI rejects, as in core), and a value set on the detekt task itself still wins over the convention.
  The source-set tasks without type resolution (detekt/detekt#7471), `jvmTarget` and `optIn` are not touched, and
  `freeCompilerArgs` is only read. Only the two registration functions change, so every kind of compilation that the
  plugin handles (JVM, Android, Kotlin targets of a shared project) behaves alike.
- Rejections that the fix adds: none. A default outside the range is left out, so the CLI never receives a version that
  its own release rejects (probes of 2026-12-14, see Root cause: `2.1`, `3.0` and `9.9` are rejected, `2.2` to `2.7` are
  accepted). The one remaining way to a mismatch is a `toolVersion` that points at the CLI of another release than the
  plugin, whose range may differ; the pull request text says so.
- Changes of the contract: on 2026-12-14, after the first review, the author replaced the unconditional fallback (which
  could make the task fail for a Kotlin Gradle plugin below or far above the CLI's range, and could put a default API
  version beside a language version of `freeCompilerArgs`) with the conditions (a) and (b) above.
- Open question to the maintainers: whether the maintainers want the no-flag behaviour that `DetektJvmSpec` pins for the
  main compilation changed. The history says the assertion was added as a control, not as a decision (see Root cause), so
  the pull request changes it and says so.

## Upstream issue draft

Target: `detekt/detekt`, created with `gh issue create` from the template `.github/ISSUE_TEMPLATE/bug_report.md` (the
template sets the label `bug`), with the body below, which writes out the template's headings. Nothing is posted until
the author approves the text.

Title: `detektMain` reports "compiler errors found during analysis" for valid code when the build sets no language version

````markdown
## Expected Behavior

My project uses the Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7 and sets no language or API version, so Kotlin compiles it at its default, 2.5. I expect `detektMain` to analyse the code at that same language and API version, as it does when the compile task sets them explicitly.

## Observed Behavior

`compileKotlin` is green and `detektMain` finishes green too, but it prints a warning for code that compiles:

```text
There were 1 compiler errors found during analysis. This affects accuracy of reporting.
Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages.
```

The warning says that detekt's results for these files may be inaccurate, so findings can be missing, and the green build gives no other sign of it.

With `detekt { debug = true }` the error reads `this declaration needs opt-in. Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' or '@OptIn(kotlin.uuid.ExperimentalUuidApi::class)'`, for `Uuid.generateV7()`, which needs no opt-in at API version 2.5. The command line that the task hands to the CLI carries `--analysis-mode full` and `--jvm-target 25` but neither `--language-version` nor `--api-version`, so detekt analyses the code at the language version of the Kotlin it is built on, which is 2.4 for 2.0.0-alpha.7.

When the compile task sets both versions, with `kotlin { compilerOptions { languageVersion.set(KotlinVersion.KOTLIN_2_5); apiVersion.set(KotlinVersion.KOTLIN_2_5) } }`, the plugin passes `--language-version 2.5 --api-version 2.5` and the warning is gone.

2.0.0-alpha.8 prints no warning for this project, but only because it is built on Kotlin 2.5.0. With Kotlin Gradle plugin 2.4.21 it shows the problem the other way round (the second reproduction below): detekt analyses at 2.5 while the project compiles at 2.4. So the problem appears whenever the Kotlin Gradle plugin's default language version differs from the Kotlin that detekt is built on, and it will appear again after the next Kotlin language release, until a detekt release is built on it.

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

Run `gradle detektMain`.

Second reproduction, on the current release: change the plugin versions to `kotlin("jvm") version "2.4.21"` and `id("dev.detekt") version "2.0.0-alpha.8"`, add `detekt { debug = true }` to `build.gradle.kts`, and replace `Demo.kt` with

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

This compiles with Kotlin 2.4. Kotlin 2.5 no longer smart-casts `a` to a non-null type after `a == b` here, and detekt analyses at 2.5, so `detektMain` prints `There were 1 compiler errors found during analysis` and, with `debug = true`, the error `unsafe call on receiver of nullable type`. Setting the language and API version to 2.4 in `compilerOptions` makes the message go away.

## Context

I met this when I moved a multi-module project to Kotlin 2.5.0 and its detekt tasks printed the message. Most of the errors there were name-based destructuring, which the Kotlin inside 2.0.0-alpha.7 rejects at any language version, so setting the versions cleared only the `Uuid` ones. #9293 asked for a way to switch the message off; the answer there was that it should not appear for tasks that the Gradle plugin configures and that the cause should be fixed. This looks like such a cause: the plugin sets the language and API version of the `detektMain` task only from the compile task, so a build that sets none gets none ([`registerJvmCompilationDetektTask`](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt#L44-L49)). I have a fix ready: when the compile task sets none, the plugin passes the Kotlin Gradle plugin's default, but only if the CLI accepts that version. I can open a pull request if you want it.

## Your Environment

- Version of detekt used: 2.0.0-alpha.7 (2.0.0-alpha.8 sets the versions the same way)
- Version of Gradle used (if applicable): 9.9.3, with the Kotlin Gradle plugin 2.5.0
- Gradle scan link (add `--scan` option when running the gradle task): none
- Operating System and version: macOS 27.2.1, Temurin JDK 25
- Link to your project (if it's a public repository): none, the three files above reproduce it

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

## Pull request draft

Target: `detekt/detekt:main`, from the branch `fix/type-resolution-default-language-version` of a fork, opened with
`gh pr create` after the issue exists. The number of the issue replaces `<issue number>` in the body, which is not
known before the issue is posted. The text follows the shape of the `upstream-contribution` skill and the description
rule of detekt's `AGENTS.md` (the AI footer is the only AI line).

Title: Pass the Kotlin Gradle plugin's default language and API version to type resolution tasks

````markdown
A build that sets no Kotlin language or API version is now analysed at the Kotlin Gradle plugin's default version, so `detektMain` no longer reports `compiler errors found during analysis` for valid code when that default differs from the Kotlin that detekt is built on. The default is passed only when the detekt CLI accepts it and the compile task's `freeCompilerArgs` set no version, so no task starts to fail that did not fail before.

Fixes #<issue number>

## Problem

The plugin sets the language and API version of the detekt task and of the create baseline task of a compilation from the Kotlin compile task and from nothing else. A compile task that sets none, which is the usual build, leaves them unset, so the tasks pass neither `--language-version` nor `--api-version`, and the CLI analyses at the language version of the Kotlin it is built on.

That goes wrong when the Kotlin Gradle plugin's default version differs from it. With Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7, which is built on Kotlin 2.4.10, a file that calls `Uuid.generateV7()` compiles, because the call needs no opt-in at API version 2.5, but detekt analyses it at 2.4, where the call needs an opt-in, and `detektMain` prints `There were 1 compiler errors found during analysis`. With detekt 2.0.0-alpha.8, which is built on Kotlin 2.5.0, and Kotlin Gradle plugin 2.4.21 it is the other way round: Kotlin 2.5 no longer smart-casts `a` to non-null after `a == b` when `b` has a type parameter with a nullable bound, so detekt, which analyses at 2.5, reports an error for code that compiles at 2.4. Setting both versions in `compilerOptions` clears both messages.

## Solution

When the compile task sets no language version, both tasks get the Kotlin Gradle plugin's default (`KotlinVersion.DEFAULT`), and when it sets no API version, the API version follows the language version, as it does in the Kotlin compiler. A default is passed only if:

- the CLI of the same release accepts it. The CLI rejects versions that its Kotlin compiler does not support (#9410, currently 2.2 to 2.7), so the plugin needs the same range. The plugin's build reads it from `LanguageVersion` in `kotlin-compiler-embeddable`, at the `kotlin-analysisApi` version that the CLI is built on, and keeps it in `BuildConfig` next to `KOTLIN_IMPLEMENTATION_VERSION`.
- the compile task's `freeCompilerArgs` carry neither `-language-version` nor `-api-version`. A version there is the build's own choice, and a default beside it could contradict it.

Otherwise the tasks get no version, as before. A version that the compile task sets passes unchanged, and a value set on the detekt task still wins. The core of it:

```kotlin
internal fun Provider<KotlinJvmCompile>.effectiveLanguageVersion(
    supported: ClosedRange<StdlibKotlinVersion> = cliLanguageVersions,
): Provider<String> =
    flatMap { it.compilerOptions.languageVersion }
        .orElse(passableDefault(KotlinVersion.DEFAULT, supported))
        .map { it.version }

private fun Provider<KotlinJvmCompile>.passableDefault(
    version: KotlinVersion,
    supported: ClosedRange<StdlibKotlinVersion>,
): Provider<KotlinVersion?> =
    flatMap { it.compilerOptions.freeCompilerArgs }.map<KotlinVersion?> { freeCompilerArgs ->
        if (version.version.toStdlibKotlinVersion() in supported && freeCompilerArgs.none { it.isVersionOption() }) {
            version
        } else {
            null
        }
    }
```

`effectiveApiVersion` has the same shape, with the language version that applies as the fallback of the API version.

The assertions in `DetektJvmSpec` that the main compilation passes no `--language-version` and no `--api-version` were not a decision about the default, so I replaced them with the expected default. #4801 added the first one next to a test that an explicit version on the test compilation reaches the command line, when the plugin did not set any version, and the main compilation was the contrast of that test. #7399 added the API version twin in the same way. #7400 later added the conventions without touching the spec, so the assertions kept passing only because the test build's compile task sets nothing. If no version was meant for a build like that, please tell me.

## Behavior change

A build that sets no version now gets `--language-version X.Y --api-version X.Y` on both tasks, with X.Y the Kotlin Gradle plugin's default, when the CLI accepts X.Y and `freeCompilerArgs` carry no version. In every other case the tasks get what they got before, so none fails that did not fail before. A Kotlin Gradle plugin 2.1 is one such case: its default 2.1 is below the 2.2 that this CLI accepts, so it still gets no version flags. Versions that the compile task or the detekt task sets pass as before, rejected ones included. The tasks without type resolution and the `jvmTarget` and `optIn` conventions do not change. The range is that of the CLI of the same release, so a `toolVersion` that selects another release may accept a different one.

## Alternative

The range could be a constant in the plugin that someone updates with each Kotlin bump, but it would fall behind silently when `kotlin-analysisApi` changes, so I read it from the compiler. The price is one more dependency, `kotlin-compiler-embeddable` at the `kotlin-analysisApi` version, which only the plugin's build script uses, and a short block there.

## Verification

- `DetektJvmSpec` grows from 7 to 22 cases. 16 of them check the arguments of the tasks, and 7 of those fail without the change: the default versions of the main, baseline and test compilation, the API version that follows an explicit language version, and the default language version beside an explicit API version. The other 9 pass either way and pin what does not change: explicit versions, values set on the detekt task, and `freeCompilerArgs`. The last 6 check the range with a given range at both of its edges, and that the real range holds the Kotlin that detekt is built on. The expected values come from the version of the Kotlin Gradle plugin that the test applies, not from `KotlinVersion.DEFAULT`.
- `./gradlew -pdetekt-gradle-plugin build -x detekt` and `./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures` pass on JDK 17, the first with `-PwarningsAsErrors=true`. The Android tests were skipped, because no Android SDK was available.
- With the plugin built from this branch and published to the local Maven repository, Kotlin Gradle plugin 2.5.0 passes `--language-version 2.5 --api-version 2.5` and the first example prints no message, also with the 2.0.0-alpha.7 CLI selected through `toolVersion`. 2.4.21 passes `2.4` for both and the second example prints no message. 2.1.21, whose default is below the range, passes neither flag and `detektMain` stays green.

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
compiler's range (a new dependency in the plugin's build script) or prefer a constant. If the author wants an answer
first, the pull request waits for it; the patch does not depend on the choice.

- Base `MB`: `243ae073170b456a5e27a39311986c1e88386d25`, the head of `upstream/main` fetched on 2026-12-14 right before
  the commit (an unchanged head at a second fetch). Branch `B`: `fix/type-resolution-default-language-version`, one
  commit, `ef945bdc55deb9273f10752a62df8c723b59f2ef` (amended once after the first review; the first version was
  `a0d2320e24`), never pushed; the scratch clone has only the remote `upstream`. The diff is kept as `detekt-fix.diff`
  in the quick-task directory of this task.
- Open pull request detekt/detekt#9948 edits `SharedTasks.kt` near the same two functions (a `sourceFragments`
  convention, not the version conventions), so a rebase may be needed before publication.
- Files: `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt` (the two registration
  functions and the helpers), `detekt-gradle-plugin/build.gradle.kts` (the `kotlinCompiler` configuration, the
  `buildConfig` fields and the block that reads the range), `gradle/libs.versions.toml` (one line for
  `kotlin-compiler-embeddable` at the `kotlin-analysisApi` version) and
  `detekt-gradle-plugin/src/test/kotlin/dev/detekt/gradle/DetektJvmSpec.kt`. The pull request changes no documentation:
  the website (`website/docs`) does not mention the language or API version options of the tasks.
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
  version and to the effective language version for the API version, as
  the compiler defaults them. The fallback applies only when the CLI of
  the same release accepts that version and the free compiler arguments
  of the compile task carry no language or API version. Otherwise nothing
  is passed, as before. The accepted range is read at build time from the
  Kotlin compiler that the CLI is built on, so it follows
  kotlin-analysisApi. A version set on the compile task or on the detekt
  task still wins.

  DetektJvmSpec asserted that the main compilation passes no version. That
  assertion was the control of the test for explicit versions, so it now
  expects the version of the applied Kotlin Gradle plugin.

  Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>
  ```

- Verification, JDK Temurin 17.0.21.1 (some plugin tests run only on JDK 19 or lower), Gradle 9.9.4 of the clone,
  every run with `--no-daemon`, no GitHub token in the environment, logs with their exit status kept outside the
  repository. Upstream CI also runs JDK 21 and 25, which were not run here.
  - Test first: `./gradlew -pdetekt-gradle-plugin test --tests 'dev.detekt.gradle.DetektJvmSpec*'` with the new spec
    cases and the new helpers present but ignoring the range and the free arguments: 22 tests, 7 failed on the planned
    assertions (a default left out below and above the range, an explicit language version outside the range with a
    default API version beside it, and the free-arguments cases), exit 1, `RED_EVIDENCE_OK` for two of the failing
    targets. Semantic assessment: the target tests ran and failed on the planned assertion for the planned reason, with no
    setup, compile or fixture fault. With the real implementation, 22 of 22 pass, exit 0. A first version of the
    implementation computed the condition in a `map` over the task provider, which Gradle refuses before the compile task
    has run (`ProducerNotCompletedException`); the condition is now read through `flatMap` of the property.
  - The same spec without the six range cases, run against the unchanged plugin sources of the base: 16 tests, 7 failed
    (the default versions, and the API version beside an explicit language version or the language version beside an
    explicit API version), 9 passed, exit 1.
  - `./gradlew -pdetekt-gradle-plugin -PwarningsAsErrors=true build -x detekt`: exit 0. The unit suite ran 41 tests with
    none skipped, `functionalTest` 148 tests with 31 skipped (30 specs that need an Android SDK and one case of
    `ReportMergeSpec`), `functionalTestMinSupportedGradle` 2 tests. The first run with warnings as errors failed on a Java
    type mismatch warning in the new code (a `map` that returns null), which is why the helper's type is
    `Provider<KotlinVersion?>`.
  - `./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures`, the verification of
    detekt's `AGENTS.md` and the code-style step (its formatting rules): exit 0 on the commit. The first runs reported
    findings in the new code (`NoNameShadowing`, `SpacingAroundRangeOperator`, `HasPlatformType` and wrapping rules),
    fixed in the same commit.
  - End to end with the plugin built from the branch and published to the local Maven repository as `main-SNAPSHOT`
    (`-Dsnapshot=true`, plugin only, the CLI of the earlier base publication): Kotlin Gradle plugin 2.5.0 printed
    `--language-version 2.5 --api-version 2.5`, also with the CLI of 2.0.0-alpha.7 selected through `toolVersion`, where
    the project of the issue (one `generateV7` call) printed no `compiler errors found during analysis` line while the
    released alpha.7 plugin printed it; 2.4.21 printed `--language-version 2.4 --api-version 2.4`; the reverse
    reproduction (Kotlin 2.4.21, the smart cast after an equality check) printed no header, where 2.0.0-alpha.8 printed
    it; and 2.1.21, whose default is below the CLI's range, printed neither flag and the task was green. The CLI accepts
    an explicit `2.2` and fails on an explicit `2.1`, the edge that the range follows (logs `probe-explicit-*.log`).
- Not applicable, with the evidence of 2026-12-14: Qodana (ADR-0013 steps 3 and 4) needs an inspection profile that the
  upstream project commits for IntelliJ IDEA, and detekt commits none (`.idea` holds only `icon.svg`) and no code style
  scheme, so the code-style step is detekt's own self-analysis above. Local CodeRabbit does not apply: detekt has no
  `.coderabbit.yaml`, no CodeRabbit activity shows in the search API, and the last six pull requests had human
  reviewers. The clone's `gradle-wrapper.jar` is the published jar of Gradle 9.8.2 (the last release that
  regenerated it) while the properties pin 9.9.4 with a SHA-256 of the distribution, so the jar's checksum was compared
  with Gradle's published list and matched 9.8.2, not 9.9.4.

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
