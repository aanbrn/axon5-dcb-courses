# Review briefs and review stage for UP-0035 (quick task 261214-ad2)

For the orchestrator. The four briefs below are the exact requests of the fresh-agent and Codex passes on the issue draft,
the patch and the pull request text of the record. Each brief sits in a four-backtick `text` fence under its
marker `<!-- brief:NAME -->`; the guide after `<!-- briefs:end -->` holds the review order, the stopping rule, the findings
table, the steps before the author's approval, the publication plan and the cleanup. The executor ran none of the reviews.
`<S>` in a brief stands for the absolute scratch root `${TMPDIR%/}/up35-detekt`.

<!-- brief:fact-issue -->

````text
You review a draft of an issue for the open-source project detekt/detekt before anyone posts it. The text is the title and body below; it reads as a user who hit the problem.

Check the facts, cut what a user who hit the problem would not write, and add only what makes the meaning fuller or clearer for the reader, never analysis or evidence chains, which stay in the record.

How to check:
- Verify every claim against the code and the record. The record of this problem is `docs/upstream/0035-detekt-plugin-default-language-version.md` in the repository that is your working directory; it holds the search, the reproduction, the logs it cites and the root cause. The detekt sources are a clone in `<S>/detekt`, with the base commit 243ae073170b456a5e27a39311986c1e88386d25 as `upstream/main`; read them there, never edit them. The reproduction projects are in `<S>` (`r3-base`, `r3-base-debug`, `r3-control`, `repro-alpha8`, `repro-reverse`, and the `r4-*` projects of the last round, among them `r4-control`, which holds the control snippet of the issue as written) and the logs in `<S>/logs`, `<S>/logs/r2` and `<S>/logs/r3`.
- Run a reproduction if in doubt, only in a copy of a project made under a new directory of your own, never in the repository or in the clone.
- Cite `path:line` for each finding and rate it HIGH, MEDIUM or LOW. A claim that is right but unsupported is a LOW; a wrong or misleading claim is a HIGH.
- Work read-only. Do not post, push or comment anywhere, and do not call any network service other than the dependency downloads that a reproduction needs.

The issue title:

`detektMain` reports "compiler errors found during analysis" for valid code when the build sets no language version

The issue body:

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

<!-- brief:fact-patch -->

````text
You review a change to the open-source project detekt/detekt before it is proposed as a pull request. Your working directory is a clone of detekt. The change is the one commit on top of the base commit 243ae073170b456a5e27a39311986c1e88386d25 on the branch `fix/type-resolution-default-language-version`: read it with `git diff 243ae073170b456a5e27a39311986c1e88386d25...HEAD`. The issue that it answers and the pull request text are below; you have nothing else, so judge the change by the code and the texts.

Work read-only. Never edit, stage or commit in this clone. If you probe by running code, do it only in a throwaway `git worktree add --detach <new directory outside the clone> HEAD` of the clone, remove it with `git worktree remove --force` afterwards, run Gradle with `--no-daemon` on JDK 17, and never pass `--scan`. Show each probe with its command and output.

Check:
- whether the change does what the pull request text says, line by line, and whether any outcome changes beyond it (other compilations, the Android and multiplatform callers of the two registration functions, explicit values, the selected `toolVersion`, the create baseline task, the command line that detekt receives);
- how the plugin learns the range of language versions that the CLI accepts (the build script of the plugin and `BuildConfig`), and whether that range can differ from what the CLI itself checks;
- the quality of the tests: determinism, whether the expected value is an oracle that does not mirror the implementation, whether each new case fails without the change for the right reason, and what is missing;
- every claim of the pull request text and of the issue against the code and the tests, including the numbers, the versions and the behaviour change.
Cite `path:line` for each finding, and rate it HIGH, MEDIUM or LOW. A wrong or misleading claim, or a defect in the change, is a HIGH.

The issue title:

`detektMain` reports "compiler errors found during analysis" for valid code when the build sets no language version

The issue body:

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

The pull request title:

Pass the Kotlin Gradle plugin's default language and API version to type resolution tasks

The pull request body:

Most builds don't set a Kotlin language version. For them, detekt analyses the code at the Kotlin version detekt itself is built on, not at the one the code is compiled with. When the two differ, valid code shows up as `compiler errors found during analysis`. With this change, the plugin passes the Kotlin Gradle plugin's default language and API version, so detekt reads the code as the compiler does.

Builds that set their versions themselves keep them. The plugin passes a default only when the detekt CLI of the same release accepts it, so no task starts to fail because of it. I have one question for you, at the end of the Solution section.

Fixes #<issue number>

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

The idea is to do what the Kotlin compiler does when a build sets no version: it uses the Kotlin Gradle plugin's default language version, and an API version equal to the language version. The plugin now gives the detekt and create baseline tasks the same values: `KotlinVersion.DEFAULT` for the language version, and the language version for the API version. A version that the build sets still wins, on the compile task as today and on the detekt task itself.

A default must not make a task fail, so the plugin passes one only when it is sure that the CLI takes it and that the build has not chosen otherwise:

- **The CLI accepts the version.** Since #9410 the CLI rejects versions that its Kotlin compiler does not support, which are those outside 2.2 to 2.7 for the current CLI. The plugin checks the default against the same range, and an API version that follows the language version as well.
- **The CLI is the plugin's own.** The plugin knows that range only for the CLI of its own release, so the `toolVersion` of the `detekt` extension must be the plugin's version, which is its default. A build that selects another detekt release through `toolVersion` gets no default. A CLI replaced through the `detekt` configuration or `detektClasspath` leaves `toolVersion` as it is, so the plugin cannot see it (see Limits under Behavior change).
- **The build has not set a version another way.** If the free compiler arguments of the detekt task, which are those of the compile task unless the build changes them, carry `-language-version` or `-api-version` (also as `-language-version=2.3`), that is the build's own choice, and a default beside it could contradict it.

When a check fails, the tasks get exactly what they got before. A version that the compile task sets passes unchanged, even one that the CLI does not accept, as today.

How the range gets into the plugin: the plugin's build reads both ends, `LanguageVersion.FIRST_SUPPORTED` and the last entry of `LanguageVersion`, from `kotlin-analysis-api-surface` at the `kotlin-analysisApi` version, the artifact that the CLI checks against. It reads them by reflection in an isolated class loader and keeps them in `BuildConfig` next to `KOTLIN_IMPLEMENTATION_VERSION`, so the range moves with every Kotlin update. The plugin assumes that every entry between the two ends is accepted, as it is for 2.2 to 2.7, whereas the CLI checks each entry on its own.

The precedence in detail: when the compile task sets no API version, the API version follows a language version that is set on the detekt task; an API version that the compile task sets still wins. The API version convention reads the language version of the same task, and the language version convention reads nothing from the task, so the two conventions form no cycle. The core of it:

```kotlin
internal fun Provider<KotlinJvmCompile>.setKotlinVersionConventions(
    languageVersion: Property<String>,
    apiVersion: Property<String>,
    freeCompilerArgs: ListProperty<String>,
    toolVersion: Provider<String>,
    supported: ClosedRange<StdlibKotlinVersion> = cliLanguageVersions,
) {
    val compileLanguageVersion = flatMap { it.compilerOptions.languageVersion }.map { it.version }
    val compileApiVersion = flatMap { it.compilerOptions.apiVersion }.map { it.version }

    fun passable(version: String, freeArgs: List<String>): String? =
        version.takeIf {
            toolVersion.get() == BuildConfig.DETEKT_VERSION &&
                it.toStdlibKotlinVersion() in supported &&
                freeArgs.none { arg -> arg.isVersionOption() }
        }

    languageVersion.convention(
        compileLanguageVersion.orElse(freeCompilerArgs.map<String?> { passable(KotlinVersion.DEFAULT.version, it) })
    )
    apiVersion.convention(
        compileApiVersion.orElse(
            freeCompilerArgs.map<String?> { freeArgs -> languageVersion.orNull?.let { passable(it, freeArgs) } }
        )
    )
}
```

`DetektJvmSpec` asserted that the main compilation passes no `--language-version` and no `--api-version`, and I replaced both assertions with the expected default. #4801 added the `--language-version` assertion in 2022 as the contrast to a test that a version set on the `detektTest` task reaches the command line, when the plugin set no version itself. #7399 added the `--api-version` assertion beside it in 2024, in the same way, and #7400 later added the conventions from the compile task. The assertions kept passing only because the test build's compile task sets nothing.

Was leaving the version out on purpose for a build that sets none? If so, please tell me and I will rework the change.

## Behavior change

In short: where a build leaves a version out, the tasks now get the one that the compiler would use, and every version that the build sets stays. Analysing at the right version can change what detekt finds, which is the point of the change, and with the CLI that the plugin itself brings no task starts to fail because the CLI rejects a version that the plugin added. All cases below apply only when the three conditions of the Solution hold.

Versions set on the compile task:

- Neither version: both tasks now get the default for both, `--api-version X.Y --language-version X.Y`, with X.Y the Kotlin Gradle plugin's default.
- Only the language version: the tasks now also get it as the API version. That changes the command line only, not the analysis, because the compiler does the same when no API version is given.
- Only the API version: the tasks now also get the default language version. (An API version above that default never reaches detekt: `compileKotlin` fails first with `-api-version (2.5) cannot be greater than -language-version (2.4)`, before and after the change.)

Versions set on the detekt task itself:

- Only a language version: the API version now follows it, where it was none, unless the compile task sets an API version, which still wins.
- Only an API version: the task keeps it, and the language version is now the default, where it was none, unless the compile task sets a language version, which stays. An API version above the default is outside the promise (see Limits).

Everything else stays as it was. A default that the CLI does not accept is not passed: a Kotlin Gradle plugin 2.1, whose default 2.1 is below the 2.2 that this CLI accepts, still gets no version flags. The tasks without type resolution and the `jvmTarget` and `optIn` conventions do not change. `registerJvmCompilationDetektTask` and `registerJvmCompilationCreateBaselineTask` register the JVM, Android and Kotlin multiplatform tasks alike, so they change alike; the new tests run the JVM ones, and the Android tests were skipped here because no Android SDK was available.

Limits. Three builds chose their own tool or versions and are outside that promise: a build that replaces the CLI through the `detekt` configuration or `detektClasspath`; a build that sets `kotlin.compilerVersion`, whose compiler may use another default than the Kotlin Gradle plugin's; and a build that sets only the API version on the detekt task itself, above the Kotlin Gradle plugin's default, which the same API version on the compile task would fail in `compileKotlin`.

## Alternative

The range could be a constant in the plugin that someone updates with each Kotlin bump, but it would fall behind silently when `kotlin-analysisApi` changes, so I read it from the artifact that the CLI checks against. That artifact is already in the version catalog, so the price is a short block in the plugin's build script.

## Verification

The change is checked in three ways. The plugin's spec pins every case of Behavior change on the command line that the tasks build, without running an analysis. The plugin's own build and self-analysis pass. Runs by hand with the patched plugin and its CLI show the effect on real projects, the smart cast example among them. Not covered by tests: that the range equals the CLI's list exactly, the configuration cache, and the Android and Kotlin multiplatform callers.

The spec:

- `DetektJvmSpec` builds the project with `ProjectBuilder` and reads the arguments that the tasks pass, so no analysis runs in it. It had 2 cases and has 34. Without the change 23 of the 34 can run (11 use `setKotlinVersionConventions` or `cliLanguageVersions`, which the base does not have), and 9 of those fail: the default versions of the detekt task of the main compilation, of its baseline task and of the test compilation, the plugin's own `toolVersion` set explicitly, a free argument that only looks like a version option (`-language-version-info`, once in the free arguments of the compile task and once in those of the detekt task), and the three cases where only one version is set on the detekt task (a language version that decides the API version, twice, and an API version that gets the default language version beside it). The other 14 pass either way and pin what does not change: explicit versions, values set on the detekt task, a version in the free arguments, and another `toolVersion`.
- The expected default in those cases is the major.minor of the Kotlin Gradle plugin that the fixture applies, 2.4.21, which the suite pins. It stands in for `KotlinVersion.DEFAULT`, so the test does not compare the constant with itself, and it assumes that the default of a Kotlin Gradle plugin is the major.minor of its release; that holds for 2.4.21 and is not checked for other releases.
- Every case that expects no version option from a free argument also asserts the exact `--api-version` and `--language-version` options that the task generates, counted, so that none is added beside a version of the build, and that the raw tokens of the free arguments reach the command line unchanged and in order. The cases of the detekt task run for the detekt task and for the baseline task.
- The remaining cases call `setKotlinVersionConventions` directly with a given range of versions, so that they do not depend on the Kotlin Gradle plugin that the test applies: a build that sets only the language version or only the API version, another `toolVersion`, and the range itself (both edges, one version outside on each side, a language version of the compile task outside the range); one more case checks that the real range, `cliLanguageVersions`, holds the Kotlin that detekt is built on.
- Whether the range equals the set that the CLI accepts is not tested, because the plugin's test classpath does not hold the CLI, and the plugin assumes that the accepted versions run without a gap from the first to the last. `CliArgsSpec` pins the start of the CLI's list, and I checked once by hand that the CLI's own error for `--language-version 2.1` lists `[2.2, 2.3, 2.4, 2.5, 2.6, 2.7]`, which are the two ends in `BuildConfig` and every version between them. A future gap in that list would not show in the plugin, and I would have to check it again after a Kotlin bump.

The build:

- `./gradlew -pdetekt-gradle-plugin build -x detekt` (with `-PwarningsAsErrors=true`) and `./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures` pass on JDK 17, run with `--rerun-tasks` so that no result comes from the build cache. The Android cases of `DetektAndroidSpec` and `DetektMultiplatformSpec` were skipped, as they need an Android SDK that I did not have.

By hand:

- With the plugin built from this branch and published to the local Maven repository, together with the CLI of the same detekt release (built on Kotlin 2.5.0). These runs are not part of the spec:
  - Kotlin Gradle plugin 2.4.21 passes `--api-version 2.4 --language-version 2.4`, and the smart cast example above prints no message, where the released 2.0.0-alpha.8 prints it. Kotlin Gradle plugin 2.5.0 passes `2.5` for both. 2.1.21, whose default is below the range, passes neither flag and `detektMain` stays green.
  - A detekt task that sets only `languageVersion = "2.3"` passes `--api-version 2.3 --language-version 2.3`, and one that sets only `apiVersion = "2.3"` passes `--api-version 2.3` and `--language-version 2.5`, the default.
  - The `Uuid` example of the issue cannot be shown fixed with this branch: its CLI is built on Kotlin 2.5.0 and analyses at 2.5 as before. The run that matters there is a build that pins the older CLI through `toolVersion = "2.0.0-alpha.7"`, which keeps today's behaviour by design: the plugin passes no default, and the example still prints its message.
  - `detektMain` of a Kotlin Gradle plugin 2.5.0 project stored a configuration cache entry on its first run and reused it on a repeat, and the same again with `--rerun`; the command line carried both flags in all four runs. No test covers that, or the Android and Kotlin multiplatform callers.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

<!-- brief:reader-issue -->

````text
Read the text below once, from the top, as this reader: a detekt maintainer who knows the Gradle plugin and has not seen this problem. You have nothing else: no repository, no records, no
other context. Answer in the order you read, and quote the text for every point.
1. After the first paragraph, in your own words: what is this about, does it concern you, and how much does it matter?
2. Where did you lose the thread? Quote the sentence and say what you lacked there: a term, a step, or why you should
care.
3. Which sentences or paragraphs could go without you missing anything?
4. Which term or reference did you have to guess?
Report only these four kinds of finding. Do not check facts, ask for evidence or review the style.
Give no overall verdict on whether the text is clear or ready.
The text: 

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

<!-- brief:reader-pr -->

````text
Read the text below once, from the top, as this reader: a detekt maintainer who reviews a change to the Gradle plugin and has read the linked issue. You have nothing else: no repository, no records, no
other context. Answer in the order you read, and quote the text for every point.
1. After the first paragraph, in your own words: what is this about, does it concern you, and how much does it matter?
2. Where did you lose the thread? Quote the sentence and say what you lacked there: a term, a step, or why you should
care.
3. Which sentences or paragraphs could go without you missing anything?
4. Which term or reference did you have to guess?
Report only these four kinds of finding. Do not check facts, ask for evidence or review the style.
Give no overall verdict on whether the text is clear or ready.
The text: 

Most builds don't set a Kotlin language version. For them, detekt analyses the code at the Kotlin version detekt itself is built on, not at the one the code is compiled with. When the two differ, valid code shows up as `compiler errors found during analysis`. With this change, the plugin passes the Kotlin Gradle plugin's default language and API version, so detekt reads the code as the compiler does.

Builds that set their versions themselves keep them. The plugin passes a default only when the detekt CLI of the same release accepts it, so no task starts to fail because of it. I have one question for you, at the end of the Solution section.

Fixes #<issue number>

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

The idea is to do what the Kotlin compiler does when a build sets no version: it uses the Kotlin Gradle plugin's default language version, and an API version equal to the language version. The plugin now gives the detekt and create baseline tasks the same values: `KotlinVersion.DEFAULT` for the language version, and the language version for the API version. A version that the build sets still wins, on the compile task as today and on the detekt task itself.

A default must not make a task fail, so the plugin passes one only when it is sure that the CLI takes it and that the build has not chosen otherwise:

- **The CLI accepts the version.** Since #9410 the CLI rejects versions that its Kotlin compiler does not support, which are those outside 2.2 to 2.7 for the current CLI. The plugin checks the default against the same range, and an API version that follows the language version as well.
- **The CLI is the plugin's own.** The plugin knows that range only for the CLI of its own release, so the `toolVersion` of the `detekt` extension must be the plugin's version, which is its default. A build that selects another detekt release through `toolVersion` gets no default. A CLI replaced through the `detekt` configuration or `detektClasspath` leaves `toolVersion` as it is, so the plugin cannot see it (see Limits under Behavior change).
- **The build has not set a version another way.** If the free compiler arguments of the detekt task, which are those of the compile task unless the build changes them, carry `-language-version` or `-api-version` (also as `-language-version=2.3`), that is the build's own choice, and a default beside it could contradict it.

When a check fails, the tasks get exactly what they got before. A version that the compile task sets passes unchanged, even one that the CLI does not accept, as today.

How the range gets into the plugin: the plugin's build reads both ends, `LanguageVersion.FIRST_SUPPORTED` and the last entry of `LanguageVersion`, from `kotlin-analysis-api-surface` at the `kotlin-analysisApi` version, the artifact that the CLI checks against. It reads them by reflection in an isolated class loader and keeps them in `BuildConfig` next to `KOTLIN_IMPLEMENTATION_VERSION`, so the range moves with every Kotlin update. The plugin assumes that every entry between the two ends is accepted, as it is for 2.2 to 2.7, whereas the CLI checks each entry on its own.

The precedence in detail: when the compile task sets no API version, the API version follows a language version that is set on the detekt task; an API version that the compile task sets still wins. The API version convention reads the language version of the same task, and the language version convention reads nothing from the task, so the two conventions form no cycle. The core of it:

```kotlin
internal fun Provider<KotlinJvmCompile>.setKotlinVersionConventions(
    languageVersion: Property<String>,
    apiVersion: Property<String>,
    freeCompilerArgs: ListProperty<String>,
    toolVersion: Provider<String>,
    supported: ClosedRange<StdlibKotlinVersion> = cliLanguageVersions,
) {
    val compileLanguageVersion = flatMap { it.compilerOptions.languageVersion }.map { it.version }
    val compileApiVersion = flatMap { it.compilerOptions.apiVersion }.map { it.version }

    fun passable(version: String, freeArgs: List<String>): String? =
        version.takeIf {
            toolVersion.get() == BuildConfig.DETEKT_VERSION &&
                it.toStdlibKotlinVersion() in supported &&
                freeArgs.none { arg -> arg.isVersionOption() }
        }

    languageVersion.convention(
        compileLanguageVersion.orElse(freeCompilerArgs.map<String?> { passable(KotlinVersion.DEFAULT.version, it) })
    )
    apiVersion.convention(
        compileApiVersion.orElse(
            freeCompilerArgs.map<String?> { freeArgs -> languageVersion.orNull?.let { passable(it, freeArgs) } }
        )
    )
}
```

`DetektJvmSpec` asserted that the main compilation passes no `--language-version` and no `--api-version`, and I replaced both assertions with the expected default. #4801 added the `--language-version` assertion in 2022 as the contrast to a test that a version set on the `detektTest` task reaches the command line, when the plugin set no version itself. #7399 added the `--api-version` assertion beside it in 2024, in the same way, and #7400 later added the conventions from the compile task. The assertions kept passing only because the test build's compile task sets nothing.

Was leaving the version out on purpose for a build that sets none? If so, please tell me and I will rework the change.

## Behavior change

In short: where a build leaves a version out, the tasks now get the one that the compiler would use, and every version that the build sets stays. Analysing at the right version can change what detekt finds, which is the point of the change, and with the CLI that the plugin itself brings no task starts to fail because the CLI rejects a version that the plugin added. All cases below apply only when the three conditions of the Solution hold.

Versions set on the compile task:

- Neither version: both tasks now get the default for both, `--api-version X.Y --language-version X.Y`, with X.Y the Kotlin Gradle plugin's default.
- Only the language version: the tasks now also get it as the API version. That changes the command line only, not the analysis, because the compiler does the same when no API version is given.
- Only the API version: the tasks now also get the default language version. (An API version above that default never reaches detekt: `compileKotlin` fails first with `-api-version (2.5) cannot be greater than -language-version (2.4)`, before and after the change.)

Versions set on the detekt task itself:

- Only a language version: the API version now follows it, where it was none, unless the compile task sets an API version, which still wins.
- Only an API version: the task keeps it, and the language version is now the default, where it was none, unless the compile task sets a language version, which stays. An API version above the default is outside the promise (see Limits).

Everything else stays as it was. A default that the CLI does not accept is not passed: a Kotlin Gradle plugin 2.1, whose default 2.1 is below the 2.2 that this CLI accepts, still gets no version flags. The tasks without type resolution and the `jvmTarget` and `optIn` conventions do not change. `registerJvmCompilationDetektTask` and `registerJvmCompilationCreateBaselineTask` register the JVM, Android and Kotlin multiplatform tasks alike, so they change alike; the new tests run the JVM ones, and the Android tests were skipped here because no Android SDK was available.

Limits. Three builds chose their own tool or versions and are outside that promise: a build that replaces the CLI through the `detekt` configuration or `detektClasspath`; a build that sets `kotlin.compilerVersion`, whose compiler may use another default than the Kotlin Gradle plugin's; and a build that sets only the API version on the detekt task itself, above the Kotlin Gradle plugin's default, which the same API version on the compile task would fail in `compileKotlin`.

## Alternative

The range could be a constant in the plugin that someone updates with each Kotlin bump, but it would fall behind silently when `kotlin-analysisApi` changes, so I read it from the artifact that the CLI checks against. That artifact is already in the version catalog, so the price is a short block in the plugin's build script.

## Verification

The change is checked in three ways. The plugin's spec pins every case of Behavior change on the command line that the tasks build, without running an analysis. The plugin's own build and self-analysis pass. Runs by hand with the patched plugin and its CLI show the effect on real projects, the smart cast example among them. Not covered by tests: that the range equals the CLI's list exactly, the configuration cache, and the Android and Kotlin multiplatform callers.

The spec:

- `DetektJvmSpec` builds the project with `ProjectBuilder` and reads the arguments that the tasks pass, so no analysis runs in it. It had 2 cases and has 34. Without the change 23 of the 34 can run (11 use `setKotlinVersionConventions` or `cliLanguageVersions`, which the base does not have), and 9 of those fail: the default versions of the detekt task of the main compilation, of its baseline task and of the test compilation, the plugin's own `toolVersion` set explicitly, a free argument that only looks like a version option (`-language-version-info`, once in the free arguments of the compile task and once in those of the detekt task), and the three cases where only one version is set on the detekt task (a language version that decides the API version, twice, and an API version that gets the default language version beside it). The other 14 pass either way and pin what does not change: explicit versions, values set on the detekt task, a version in the free arguments, and another `toolVersion`.
- The expected default in those cases is the major.minor of the Kotlin Gradle plugin that the fixture applies, 2.4.21, which the suite pins. It stands in for `KotlinVersion.DEFAULT`, so the test does not compare the constant with itself, and it assumes that the default of a Kotlin Gradle plugin is the major.minor of its release; that holds for 2.4.21 and is not checked for other releases.
- Every case that expects no version option from a free argument also asserts the exact `--api-version` and `--language-version` options that the task generates, counted, so that none is added beside a version of the build, and that the raw tokens of the free arguments reach the command line unchanged and in order. The cases of the detekt task run for the detekt task and for the baseline task.
- The remaining cases call `setKotlinVersionConventions` directly with a given range of versions, so that they do not depend on the Kotlin Gradle plugin that the test applies: a build that sets only the language version or only the API version, another `toolVersion`, and the range itself (both edges, one version outside on each side, a language version of the compile task outside the range); one more case checks that the real range, `cliLanguageVersions`, holds the Kotlin that detekt is built on.
- Whether the range equals the set that the CLI accepts is not tested, because the plugin's test classpath does not hold the CLI, and the plugin assumes that the accepted versions run without a gap from the first to the last. `CliArgsSpec` pins the start of the CLI's list, and I checked once by hand that the CLI's own error for `--language-version 2.1` lists `[2.2, 2.3, 2.4, 2.5, 2.6, 2.7]`, which are the two ends in `BuildConfig` and every version between them. A future gap in that list would not show in the plugin, and I would have to check it again after a Kotlin bump.

The build:

- `./gradlew -pdetekt-gradle-plugin build -x detekt` (with `-PwarningsAsErrors=true`) and `./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures` pass on JDK 17, run with `--rerun-tasks` so that no result comes from the build cache. The Android cases of `DetektAndroidSpec` and `DetektMultiplatformSpec` were skipped, as they need an Android SDK that I did not have.

By hand:

- With the plugin built from this branch and published to the local Maven repository, together with the CLI of the same detekt release (built on Kotlin 2.5.0). These runs are not part of the spec:
  - Kotlin Gradle plugin 2.4.21 passes `--api-version 2.4 --language-version 2.4`, and the smart cast example above prints no message, where the released 2.0.0-alpha.8 prints it. Kotlin Gradle plugin 2.5.0 passes `2.5` for both. 2.1.21, whose default is below the range, passes neither flag and `detektMain` stays green.
  - A detekt task that sets only `languageVersion = "2.3"` passes `--api-version 2.3 --language-version 2.3`, and one that sets only `apiVersion = "2.3"` passes `--api-version 2.3` and `--language-version 2.5`, the default.
  - The `Uuid` example of the issue cannot be shown fixed with this branch: its CLI is built on Kotlin 2.5.0 and analyses at 2.5 as before. The run that matters there is a build that pins the older CLI through `toolVersion = "2.0.0-alpha.7"`, which keeps today's behaviour by design: the plugin passes no default, and the example still prints its message.
  - `detektMain` of a Kotlin Gradle plugin 2.5.0 project stored a configuration cache entry on its first run and reused it on a repeat, and the same again with `--rerun`; the command line carried both flags in all four runs. No test covers that, or the Android and Kotlin multiplatform callers.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

<!-- briefs:end -->

# Guide for the orchestrator

This file is the whole review stage of quick task 261214-ad2. The executor ran no review pass of either kind and
triaged nothing. The four briefs above are complete requests; the paths in them name the scratch root `S`
(`${TMPDIR%/}/up35-detekt`) and the commit `MB` that the pull request plan of the record gives. Nothing in this stage
publishes anything: no push, no fork, no issue, no pull request, no comment.

## Review order (ADR-0013, amendment of 2026-12-10)

1. Fresh-agent passes, all four briefs, each as its own run on the Fable model. `fact-issue` and `fact-patch` get the
   tools and the working directory that their brief names; the two reader briefs run as in docs/tooling.md "The reader
   pass" (print mode, no tools, safe mode, an empty directory), with the model set to Fable instead of `sonnet`.
2. Triage of the findings of step 1 by the orchestrator, in the findings table below. Apply the accepted changes to the
   drafts in the record, to the patch in `S/detekt` (fold them into its one commit while it is unpublished) and to
   `detekt-fix.diff`.
3. Codex passes on the triaged texts and the patch, with the commands of docs/tooling.md "Reviews". Take each brief's
   fence as it reads after step 2 and write it to `S/review/<NAME>.txt` (`fact-issue.txt`, `fact-patch.txt`,
   `reader-issue.txt`, `reader-pr.txt`); in `fact-issue` replace `<S>` with the absolute scratch root
   (`sed "s#<S>#$S#g"`). Append the two sentences that every Codex request carries: "Write the review in
   English: it is stored as a file of a repository." and "Never open, read, print or quote `.env` or any other
   git-ignored file that can hold secrets." Send the file on standard input:

   ```bash
   MODEL=$(jq -r '.review.models.codex' .planning/config.json)
   EFFORT=$(jq -r '.review.effort.codex' .planning/config.json)
   EMPTY="${TMPDIR%/}/up35-detekt/review/empty"; mkdir -p "$EMPTY"; git -C "$EMPTY" init -q
   S="${TMPDIR%/}/up35-detekt"
   codex exec --sandbox read-only --ephemeral --model "$MODEL" -c model_reasoning_effort="$EFFORT" \
     --cd "$PWD" --output-last-message "$S/review/fact-issue.out.md" - <"$S/review/fact-issue.txt"
   codex exec --sandbox read-only --ephemeral --model "$MODEL" -c model_reasoning_effort="$EFFORT" \
     --cd "$S/detekt" --output-last-message "$S/review/fact-patch.out.md" - <"$S/review/fact-patch.txt"
   codex exec --sandbox read-only --ephemeral --model "$MODEL" -c model_reasoning_effort="$EFFORT" \
     --cd "$EMPTY" --output-last-message "$S/review/reader-issue.out.md" - <"$S/review/reader-issue.txt"
   codex exec --sandbox read-only --ephemeral --model "$MODEL" -c model_reasoning_effort="$EFFORT" \
     --cd "$EMPTY" --output-last-message "$S/review/reader-pr.out.md" - <"$S/review/reader-pr.txt"
   ```

   The model and the effort come from `review.models.codex` and `review.effort.codex` of `.planning/config.json`
   (`gpt-6.2-sol`, `high` when this file was written). Run `fact-issue` from the repository root of the checkout that
   holds the record, `fact-patch` from the clone, and both reader passes from the empty git directory, which is the
   only place where Codex reads no repository file. Pass no option that widens the sandbox, the approvals or the
   project trust. Every request leaves the machine; the author approved that on 2026-12-10 (docs/tooling.md "What leaves
   the machine").
4. Second triage, of the Codex findings, in the same table.
5. Write `CODEX-REVIEWS.md` in this directory with the verbatim Codex outputs, the findings table of both triages and
   the disposition of every finding. The orchestrator writes it; the executor did not.
6. The steps before approval below, then the author.

## Stopping rule (set before the first round)

- Patch rounds (`fact-patch`, then the fix of what it finds) repeat until a round has no HIGH finding, at most three
  rounds. Then one control review of the whole branch closes them.
- The fact pass of a text reruns only after a factual change to that text. A reader pass reruns after a section is
  rewritten.
- Later LOW findings become caveats in the text or in the pull request plan, with no new measurement rounds.
- A finding that needs a new measurement to judge is a MEDIUM at most unless it shows a wrong claim in a text.

## Findings table

One table for all passes and both triages. `Inside contract?` is decided by what the code does with the input
(ADR-0013, amendment of 2026-12-11), not by who raised it: an input on the own code path of the fix (the two
registration functions of `SharedTasks.kt`) is inside, and a silent wrong result there is a defect; an input that
behaves as core is outside and is answered by the Contract section of the record, never by code.

| Source | Finding | Severity | Inside contract? | Disposition |
| ------ | ------- | -------- | ---------------- | ----------- |
| `fact-issue` (fresh) |  | HIGH / MEDIUM / LOW | yes / no / not applicable (text) | fixed in `<where>` / declined because ... / to the author |
| `fact-patch` (Codex) | X-1: a version set on one property of the detekt task gives an invalid pair (task language 2.2 beside the compile task's API 2.3; task API 2.5 beside the default language 2.4) | HIGH | yes | fixed in `SharedTasks.kt` (`setKotlinVersionConventions`): the API version follows the task's own language version; four new cases of `DetektJvmSpec`, each for both tasks. The other half (the default language version beside an API version that is set alone on the task) was first guarded by a rule and the class `PeerRead`; the author removed both on 2026-12-14 (row G-1) |
| `fact-patch` (Codex) | X-2: the free-argument check reads the compile task's list, but the detekt task forwards its own | HIGH | yes | fixed in `SharedTasks.kt`: the check reads the receiving task's `freeCompilerArgs`; three new cases, each for both tasks |
| `fact-patch` (Codex) | X-3: "no task starts to fail" is too broad, because findings can differ at the right version | HIGH | not applicable (text) | fixed in the first paragraph and the Behavior change of the pull request text and in the Contract: "no task starts to fail because the CLI rejects a version that the plugin added", and analysis at the right version can change findings, which is the point |
| `fact-patch` (Codex) | X-4: the history of the two assertions is wrong (#4801 `--language-version`, #7399 `--api-version`, #7400 the conventions) | HIGH | not applicable (text) | fixed in the Solution section of the pull request text |
| `fact-patch` (Codex) | X-5: the helper tests still depend on the applied Kotlin Gradle plugin, the oracle is a proxy | HIGH | not applicable (text) | fixed in the Verification of the pull request text: the expected default is the major.minor of the Kotlin Gradle plugin that the fixture applies, which the suite pins, and it assumes that the default follows the release |
| `fact-patch` (Codex) | X-6: the range is assumed contiguous, and parity with the CLI is untested | MEDIUM | not applicable (text) | the assumption is stated in the Solution section and the Contract, with the hand check; no test, because the CLI is not on the plugin's test classpath |
| `fact-patch` (Codex) | X-7: the command tests should assert the raw tokens and the number of generated flags | MEDIUM | yes (tests) | fixed in `DetektJvmSpec`: every free-argument case asserts the exact generated version options (`assertGeneratedVersions`) and the raw tokens (`assertRawArguments`) |
| `fact-patch` (Codex) | X-8: end to end and configuration cache are manual | MEDIUM | not applicable (text) | kept manual; rerun after the change and stated in the Verification of the pull request text and in the record |
| `fact-issue` (Codex) | XI-1: the second reproduction with `debug = true` prints different output; quote only the shared first line | HIGH | not applicable (text) | fixed in Observed Behavior of the issue draft |
| `fact-issue` (Codex) | XI-2: the fix offer summarises the implementation | HIGH | not applicable (text) | fixed in Context of the issue draft: only the offer, no parenthesis |
| `fact-issue` (Codex) | XI-3: lead with 2.0.0-alpha.8 and Kotlin Gradle plugin 2.4.21 | MEDIUM | not applicable (text) | fixed: the issue leads with alpha.8, the alpha.7 case is second, the explicit-version workaround is stated once |
| `fact-issue` (Codex) | XI-4: describe the flags as missing from the CLI command printed in debug output | MEDIUM | not applicable (text) | fixed in Observed Behavior of the issue draft |
| `fact-issue` (Codex) | XI-5: drop the aside about the `Uuid` project on alpha.8 | LOW | not applicable (text) | fixed: the aside is gone |
| `fact-issue` (Codex) | XI-6: change the footer | LOW | not applicable (text) | declined: the footer is fixed by ADR-0013 |
| `reader-issue` (Codex) | XR-1 to XR-4: "green build" is ambiguous, the API version step is missing, the observation repeats, "the message" in #9293 is unclear | not applicable | not applicable (text) | fixed in the issue draft: "the build still succeeds", the API version follows the language version when none is passed, one statement of the observation, "the one-line summary" |
| `reader-issue` (Codex) | XR-5: the environment repeats, the footer | not applicable | not applicable (text) | kept: the template items and the footer stay |
| author decision (Part G, 2026-12-14) | G-1: the rule "no default language version beside an API version set on the detekt task" needed the cycle guard `PeerRead`; remove both | not applicable | not applicable (text and code) | fixed: the language version convention reads nothing from the task, so there is no cycle (spec 34 cases, no `CircularEvaluationException`, configuration cache stored and reused); the case of an API version set alone on the detekt task, above the default of the Kotlin Gradle plugin, is named as outside the promise in the KDoc, the Contract and the first paragraph of the pull request text; one spec case documents the case below the default; five cases change instead of four |
| `reader-pr` (Codex) | XR-6: the `kotlin.compilerVersion` sentence, the `toolVersion` proxy, "Otherwise the tasks get no version" misread, `effectiveApiVersion` has the same shape, the repeated exception, the look-alike argument, the purpose of the `Uuid` run | not applicable | not applicable (text) | fixed in the pull request text: each point rewritten, the exception said once, the look-alike token named (`-language-version-info`) |

Sources: `fact-issue`, `fact-patch`, `reader-issue`, `reader-pr`, each as `(fresh)` and `(Codex)`, and a later control
review of the branch. A disposition of "answered" or "by design" alone is not a disposition.

## Steps after the second triage and before the author's approval

1. Repeat the search of the record's section Prior reports right before the texts go to the author (issues, pull
   requests and discussions of detekt/detekt, read-only `gh` calls), and look at the pull requests that touch
   `SharedTasks.kt` (detekt/detekt#9948 was open on 2026-12-14 and edits it). A new report or a competing pull request
   stops the publication and goes to the author.
2. Sync the branch with the base: `git -C "$S/detekt" fetch upstream`. If `upstream/main` moved from the `MB` that the
   pull request plan names, rebase the branch, rerun the spec, the plugin build and the self-analysis of the pull
   request plan (`./gradlew -pdetekt-gradle-plugin ...` through `S/scripts/run-clone.sh`) and rewrite
   `detekt-fix.diff` with `git diff upstream/main...HEAD`. Update `MB` in the record and the permalinks of the issue
   draft.
3. The final review of ADR-0013 step 6: one fresh read-only agent checks the pull request text against the code after the
   sync, every claim, table and behaviour list.
4. The approval message (upstream-contribution, "Approval and publication") carries: the final issue text, the pull
   request text and the diff; the findings of the fresh-agent and Codex passes, fact and reader; the sentence that
   Qodana and local CodeRabbit do not apply (below); and the decisions asked of the author: (a) the issue-first gate of
   the record's pull request plan, (b) the range of language versions that the plugin reads at build time from
   `kotlin-analysis-api-surface`, the artifact that the CLI loads `LanguageVersion` from (the Contract), with the
   alternative of a constant that is updated with each Kotlin bump, and the rule that a `toolVersion` other than the
   plugin's own gets no default, (c) the narrowed promise, decided by the author on 2026-12-14 after the third review
   and listed so that the approval message states it: no task starts to fail because the CLI rejects a version that the
   plugin added holds for the CLI that the plugin itself brings (the findings can differ at the right version, which is
   the point), and a CLI replaced through the `detekt` configuration or `detektClasspath`, and a `kotlin.compilerVersion`
   that makes the compiler differ from the default of the Kotlin Gradle plugin, are named in the texts as outside it,
   with no code change for them, (c2) the last code round of 2026-12-14, approved by the author after the Codex review,
   which made the API version convention and the free-argument check read the values of the receiving detekt task and which
   no review round follows, (c3) the removal of the guard of 2026-12-14 (Part G): the class `PeerRead` and the rule that
   needed it, "no default language version beside an API version set on the detekt task", are gone, so the conventions
   have no cycle, and a build that sets only the API version on the detekt task itself, above the default of the Kotlin
   Gradle plugin, is named as outside the promise in the KDoc, the Contract and the pull request text, (d) whether detekt's `AGENTS.md` rule that a pull request is
   not reviewed by the model that wrote it is met by the reviews of this stage, (e) any item that widens the contract,
   each on its own and marked `widens the contract` (none so far).

## Steps of ADR-0013 that do not apply

- Step 3 and 4, Qodana: detekt commits no IntelliJ inspection profile (`.idea` holds only `icon.svg`) and no code style
  scheme, so there is no upstream profile to pass to `--profile-path`. The code-style step is the plugin's own detekt
  self-analysis with the ktlint wrapper (`detektMain detektTest detektFunctionalTest detektTestFixtures`), whose result
  is in the pull request plan.
- Local CodeRabbit: detekt has no `.coderabbit.yaml` and no CodeRabbit activity, and the last pull requests were reviewed
  by people, so ADR-0013's second amendment of 2026-12-06 does not apply. The record has no section for it.

## Publication plan (only after the author's approval)

Nothing below is done before the author approves the final texts and diff.

1. Fork `detekt/detekt` to the author's account (`gh repo fork --remote=false`) and add it to `S/detekt` as `origin`.
2. Search once more (step 1 above). Then open the issue with `gh issue create -R detekt/detekt --title ... --body-file`
   from the issue draft of the record. The `bug` label comes from the template; a person without triage rights may not
   be able to set it, so do not pass `--label`. Join every hand-wrapped paragraph and list item into one line before
   `gh issue create` and `gh pr create`, leave code blocks untouched and check that the words are unchanged.
3. Push the branch `fix/type-resolution-default-language-version` to the fork (a new name if anything was rebased; never
   force-push). Wait for the gate of the pull request plan: when it says "issue first", stop here until the maintainers
   answer; otherwise open the pull request with `gh pr create -R detekt/detekt --base main --head <fork>:<branch>`, the
   body from the record with `Fixes #<issue number>` filled in, one line per paragraph. A person without write access
   opens it as ready for review, not as a draft, once its CI is green.
4. After publication: record the links in the record (`status: reported`, `upstream`, `reported`, a Prior reports entry
   for each publication), answer maintainers in the thread, and have a human write every reply (detekt's `AGENTS.md`).

## Cleanup after the author's decision

- Delete `S` (`${TMPDIR%/}/up35-detekt`): it holds the clone with its branch, the reproduction projects and the logs. Keep
  the logs elsewhere first if a later pull request needs them.
- Delete `~/.m2/repository/dev/detekt` only if `S/logs/pre-state.txt` says it was absent before the first Gradle run
  (it was absent).
- List leftover processes with `pgrep -fl -- 'up35-detek[t]'` and stop each one by PID. Never run `./gradlew --stop`.
- The gradle distribution `gradle-9.9.4-bin.zip` that the clone's wrapper downloaded stays in `~/.gradle/wrapper/dists`
  (shared with other builds); it is not part of the cleanup.
