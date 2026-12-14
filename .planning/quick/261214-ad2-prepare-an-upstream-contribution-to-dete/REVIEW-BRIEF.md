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

My project uses the Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7 and sets no language or API version, so Kotlin compiles it at its default, 2.5. I expect `detektMain` to analyse the code at that same language and API version, as it does when the compile task sets them explicitly.

## Observed Behavior

`detektMain` reports compiler errors for code that compiles, and the build stays green. It does so with 2.0.0-alpha.7 on Kotlin Gradle plugin 2.5.0 (first reproduction below) and with the current release, 2.0.0-alpha.8, on Kotlin Gradle plugin 2.4.21 (second reproduction):

```text
There were 1 compiler errors found during analysis. This affects accuracy of reporting.
Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages.
```

The message says the errors affect the accuracy of reporting, and the green build gives no other sign of it.

With `detekt { debug = true }` in `build.gradle.kts`, the first reproduction shows the error `this declaration needs opt-in. Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' or '@OptIn(kotlin.uuid.ExperimentalUuidApi::class)'`, for `Uuid.generateV7()`, which needs no opt-in at API version 2.5. The command line that the task hands to the CLI has neither `--language-version` nor `--api-version`, so detekt analyses the code at the language version of the Kotlin that detekt is built on, which is 2.4 for 2.0.0-alpha.7.

When the compile task sets both versions, with `kotlin { compilerOptions { languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5); apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5) } }`, the plugin passes `--language-version 2.5 --api-version 2.5` and the message is gone.

So the message can appear whenever the Kotlin Gradle plugin's default language version differs from the Kotlin that detekt is built on, in either direction. 2.0.0-alpha.8 prints no message for the first project only because it is built on Kotlin 2.5.0, and the problem will come back with the next Kotlin language release, until a detekt release is built on it.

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

This compiles with Kotlin 2.4. Kotlin 2.5 no longer smart-casts `a` to a non-null type after `a == b` here, and detekt analyses at 2.5, so `detektMain` prints the message above and the error `unsafe call on receiver of nullable type`. Setting the language and API version to 2.4 in `compilerOptions` makes the message go away.

## Context

#9293 asked for a way to switch the message off; the answer there was that it should not appear for tasks that the Gradle plugin configures and that the cause should be fixed. This looks like such a cause: the plugin sets the language and API version of the `detektMain` task only from the compile task, so a build that sets none gets none ([`registerJvmCompilationDetektTask`](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt#L44-L49)). I have a fix ready: when the compile task sets none, the plugin passes the Kotlin Gradle plugin's default, but only if the CLI of the same release accepts that version; otherwise it passes nothing, as today. I can open a pull request if you want it.

## Your Environment

- Version of detekt used: 2.0.0-alpha.7 for the first reproduction, 2.0.0-alpha.8 for the second
- Version of Gradle used (if applicable): 9.9.3, with the Kotlin Gradle plugin 2.5.0 and 2.4.21 respectively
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

My project uses the Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7 and sets no language or API version, so Kotlin compiles it at its default, 2.5. I expect `detektMain` to analyse the code at that same language and API version, as it does when the compile task sets them explicitly.

## Observed Behavior

`detektMain` reports compiler errors for code that compiles, and the build stays green. It does so with 2.0.0-alpha.7 on Kotlin Gradle plugin 2.5.0 (first reproduction below) and with the current release, 2.0.0-alpha.8, on Kotlin Gradle plugin 2.4.21 (second reproduction):

```text
There were 1 compiler errors found during analysis. This affects accuracy of reporting.
Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages.
```

The message says the errors affect the accuracy of reporting, and the green build gives no other sign of it.

With `detekt { debug = true }` in `build.gradle.kts`, the first reproduction shows the error `this declaration needs opt-in. Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' or '@OptIn(kotlin.uuid.ExperimentalUuidApi::class)'`, for `Uuid.generateV7()`, which needs no opt-in at API version 2.5. The command line that the task hands to the CLI has neither `--language-version` nor `--api-version`, so detekt analyses the code at the language version of the Kotlin that detekt is built on, which is 2.4 for 2.0.0-alpha.7.

When the compile task sets both versions, with `kotlin { compilerOptions { languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5); apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5) } }`, the plugin passes `--language-version 2.5 --api-version 2.5` and the message is gone.

So the message can appear whenever the Kotlin Gradle plugin's default language version differs from the Kotlin that detekt is built on, in either direction. 2.0.0-alpha.8 prints no message for the first project only because it is built on Kotlin 2.5.0, and the problem will come back with the next Kotlin language release, until a detekt release is built on it.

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

This compiles with Kotlin 2.4. Kotlin 2.5 no longer smart-casts `a` to a non-null type after `a == b` here, and detekt analyses at 2.5, so `detektMain` prints the message above and the error `unsafe call on receiver of nullable type`. Setting the language and API version to 2.4 in `compilerOptions` makes the message go away.

## Context

#9293 asked for a way to switch the message off; the answer there was that it should not appear for tasks that the Gradle plugin configures and that the cause should be fixed. This looks like such a cause: the plugin sets the language and API version of the `detektMain` task only from the compile task, so a build that sets none gets none ([`registerJvmCompilationDetektTask`](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt#L44-L49)). I have a fix ready: when the compile task sets none, the plugin passes the Kotlin Gradle plugin's default, but only if the CLI of the same release accepts that version; otherwise it passes nothing, as today. I can open a pull request if you want it.

## Your Environment

- Version of detekt used: 2.0.0-alpha.7 for the first reproduction, 2.0.0-alpha.8 for the second
- Version of Gradle used (if applicable): 9.9.3, with the Kotlin Gradle plugin 2.5.0 and 2.4.21 respectively
- Gradle scan link (add `--scan` option when running the gradle task): none
- Operating System and version: macOS 27.2.1, Temurin JDK 25
- Link to your project (if it's a public repository): none, the files above reproduce it

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

The pull request title:

Pass the Kotlin Gradle plugin's default language and API version to type resolution tasks

The pull request body:

A build that sets no Kotlin language or API version is now analysed at the Kotlin Gradle plugin's default version, so `detektMain` no longer reports `compiler errors found during analysis` for valid code when that default differs from the Kotlin that detekt is built on. When the build sets only one of the two versions, the other one is passed as well. A default is passed only where the CLI accepts it, so no task starts to fail that did not fail before.

Fixes #<issue number>

## Problem

The detekt task and the create baseline task of a compilation take their language and API version from the Kotlin compile task of that compilation, and from nothing else. A compile task that sets none, which is the usual build, leaves them unset, so the tasks pass neither `--language-version` nor `--api-version`, and the CLI analyses at the language version of the Kotlin it is built on.

That goes wrong when the Kotlin Gradle plugin's default version differs from it, in either direction. detekt 2.0.0-alpha.8 is built on Kotlin 2.5.0, and with Kotlin Gradle plugin 2.4.21 this function compiles:

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

Kotlin 2.5 no longer smart-casts `a` to non-null after `a == b` when `b` has a type parameter with a nullable bound, so detekt, which analyses at 2.5, reports `unsafe call on receiver of nullable type` for it, and `detektMain` prints `There were 1 compiler errors found during analysis`. The other direction is detekt 2.0.0-alpha.7, built on Kotlin 2.4.10, with Kotlin Gradle plugin 2.5.0: a call of `Uuid.generateV7()` compiles, because it needs no opt-in at API version 2.5, but detekt analyses it at 2.4, where it does. In both projects, setting the language and API version in `compilerOptions` to the Kotlin Gradle plugin's own version makes the message go away.

## Solution

When the compile task sets no language version, both tasks get the Kotlin Gradle plugin's default (`KotlinVersion.DEFAULT`), and when it sets no API version, the API version follows the language version, as it does in the Kotlin compiler. A default is passed only if all of these hold:

- The CLI of the same release accepts it. The CLI rejects versions that its Kotlin compiler does not support (#9410), so the plugin needs the same range: from `LanguageVersion.FIRST_SUPPORTED` to the last entry of `LanguageVersion`, which is 2.2 to 2.7 for the CLI of this branch. The plugin's build reads both ends from `kotlin-analysis-api-surface` at the `kotlin-analysisApi` version, the artifact that the CLI takes `LanguageVersion` from, and keeps them in `BuildConfig` next to `KOTLIN_IMPLEMENTATION_VERSION`. An API version that follows the language version is checked against the range as well.
- The `toolVersion` of the `detekt` extension is the version of the plugin, which is its default. Only then does the plugin know which CLI receives the versions, so a build that selects another CLI gets no default.
- The compile task's `freeCompilerArgs` carry neither `-language-version` nor `-api-version`, also in the form `-language-version=2.3`. A version there is the build's own choice, and a default beside it could contradict it.

Otherwise the tasks get no version, as before. A version that the compile task sets passes unchanged, and a value set on the detekt task still wins. The core of it:

```kotlin
internal fun Provider<KotlinJvmCompile>.effectiveLanguageVersion(
    toolVersion: Provider<String>,
    supported: ClosedRange<StdlibKotlinVersion> = cliLanguageVersions,
): Provider<String> =
    flatMap { it.compilerOptions.languageVersion }
        .orElse(passableDefault(KotlinVersion.DEFAULT, toolVersion, supported))
        .map { it.version }

private fun Provider<KotlinJvmCompile>.passableDefault(
    version: KotlinVersion,
    toolVersion: Provider<String>,
    supported: ClosedRange<StdlibKotlinVersion>,
): Provider<KotlinVersion?> =
    flatMap { it.compilerOptions.freeCompilerArgs }.map<KotlinVersion?> { freeCompilerArgs ->
        if (
            toolVersion.get() == BuildConfig.DETEKT_VERSION &&
            version.version.toStdlibKotlinVersion() in supported &&
            freeCompilerArgs.none { it.isVersionOption() }
        ) {
            version
        } else {
            null
        }
    }
```

`effectiveApiVersion` has the same shape. Its fallback is the language version that applies, the one the compile task sets or else the default, and `passableDefault` checks that fallback too.

The assertions in `DetektJvmSpec` that the main compilation passes no `--language-version` and no `--api-version` were not meant as a decision about the default, so I replaced them with the expected default. #4801 (2022) added the first one as the contrast of a test that a language version set on the `detektTest` task reaches the command line, when the plugin set no version itself, and the one for the API version followed in the same way. #7400 later added the conventions from the compile task without touching the spec, so the assertions kept passing only because the test build's compile task sets nothing.

Was leaving the version out on purpose for a build that sets none? If so, please tell me and I will rework the change.

## Behavior change

Three cases change, each only when the three conditions above hold:

- The compile task sets neither version: both tasks now get `--language-version X.Y --api-version X.Y`, with X.Y the Kotlin Gradle plugin's default.
- It sets only the language version: the tasks keep it and now also get `--api-version` with the same value.
- It sets only the API version: the tasks keep it and now also get `--language-version` with the default. (An API version above that default does not compile, `-api-version (2.5) cannot be greater than -language-version (2.4)`, so detekt does not run there before or after.)

None of them fails that did not fail before, because every added value is one that the CLI of the same release accepts. Where a condition does not hold, the tasks get what they got before. A Kotlin Gradle plugin 2.1 is one such case: its default 2.1 is below the 2.2 that this CLI accepts, so it still gets no version flags. The tasks without type resolution and the `jvmTarget` and `optIn` conventions do not change. The JVM, Android and Kotlin multiplatform tasks are all registered by the same two functions, so they change alike; the new tests run the JVM ones, and the Android tests were skipped here because no Android SDK was available.

## Alternative

The range could be a constant in the plugin that someone updates with each Kotlin bump, but it would fall behind silently when `kotlin-analysisApi` changes, so I read it from the artifact that the CLI takes it from. That artifact is already in the version catalog, so the price is a short block in the plugin's build script.

## Verification

- `DetektJvmSpec` grows from 2 to 28 cases. 17 of them check the arguments that the tasks pass, and 5 of those fail without the change: the default versions of the main, baseline and test compilation, a free argument that only looks like a version option, and the plugin's own `toolVersion` set explicitly. The other 12 pass either way and pin what does not change: explicit versions, values set on the detekt task, `freeCompilerArgs`, and another `toolVersion`.
- The other 11 call the functions directly with a given range of versions, so that they do not depend on the Kotlin Gradle plugin version that the test applies: 4 for a build that sets only the language version or only the API version, 1 for another `toolVersion`, and 6 for the range itself (both edges, one version outside on each side, a language version of the compile task outside the range, and that the real range holds the Kotlin that detekt is built on). The expected default is the version of the Kotlin Gradle plugin that the test applies, not `KotlinVersion.DEFAULT`, so the test does not compare the constant with itself.
- Whether the range equals the set that the CLI accepts is not tested, because the plugin's test classpath does not hold the CLI. I checked it once by hand: the CLI's own error for `--language-version 2.1` lists `[2.2, 2.3, 2.4, 2.5, 2.6, 2.7]`, which are the two ends in `BuildConfig`.
- `./gradlew -pdetekt-gradle-plugin build -x detekt` (with `-PwarningsAsErrors=true`) and `./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures` pass on JDK 17, run with `--rerun-tasks` so that no result comes from the build cache.
- End to end, with the plugin built from this branch and published to the local Maven repository, and the CLI of the same build (built on Kotlin 2.5.0): Kotlin Gradle plugin 2.4.21 passes `--language-version 2.4 --api-version 2.4`, and the example above prints no message, where the released 2.0.0-alpha.8 prints it. Kotlin Gradle plugin 2.5.0 passes `2.5` for both. 2.1.21, whose default is below the range, passes neither flag and `detektMain` stays green. With the 2.0.0-alpha.7 CLI selected through `toolVersion`, the plugin passes no default, as before, so the `Uuid` example still prints its message there.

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

My project uses the Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7 and sets no language or API version, so Kotlin compiles it at its default, 2.5. I expect `detektMain` to analyse the code at that same language and API version, as it does when the compile task sets them explicitly.

## Observed Behavior

`detektMain` reports compiler errors for code that compiles, and the build stays green. It does so with 2.0.0-alpha.7 on Kotlin Gradle plugin 2.5.0 (first reproduction below) and with the current release, 2.0.0-alpha.8, on Kotlin Gradle plugin 2.4.21 (second reproduction):

```text
There were 1 compiler errors found during analysis. This affects accuracy of reporting.
Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages.
```

The message says the errors affect the accuracy of reporting, and the green build gives no other sign of it.

With `detekt { debug = true }` in `build.gradle.kts`, the first reproduction shows the error `this declaration needs opt-in. Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' or '@OptIn(kotlin.uuid.ExperimentalUuidApi::class)'`, for `Uuid.generateV7()`, which needs no opt-in at API version 2.5. The command line that the task hands to the CLI has neither `--language-version` nor `--api-version`, so detekt analyses the code at the language version of the Kotlin that detekt is built on, which is 2.4 for 2.0.0-alpha.7.

When the compile task sets both versions, with `kotlin { compilerOptions { languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5); apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5) } }`, the plugin passes `--language-version 2.5 --api-version 2.5` and the message is gone.

So the message can appear whenever the Kotlin Gradle plugin's default language version differs from the Kotlin that detekt is built on, in either direction. 2.0.0-alpha.8 prints no message for the first project only because it is built on Kotlin 2.5.0, and the problem will come back with the next Kotlin language release, until a detekt release is built on it.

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

This compiles with Kotlin 2.4. Kotlin 2.5 no longer smart-casts `a` to a non-null type after `a == b` here, and detekt analyses at 2.5, so `detektMain` prints the message above and the error `unsafe call on receiver of nullable type`. Setting the language and API version to 2.4 in `compilerOptions` makes the message go away.

## Context

#9293 asked for a way to switch the message off; the answer there was that it should not appear for tasks that the Gradle plugin configures and that the cause should be fixed. This looks like such a cause: the plugin sets the language and API version of the `detektMain` task only from the compile task, so a build that sets none gets none ([`registerJvmCompilationDetektTask`](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt#L44-L49)). I have a fix ready: when the compile task sets none, the plugin passes the Kotlin Gradle plugin's default, but only if the CLI of the same release accepts that version; otherwise it passes nothing, as today. I can open a pull request if you want it.

## Your Environment

- Version of detekt used: 2.0.0-alpha.7 for the first reproduction, 2.0.0-alpha.8 for the second
- Version of Gradle used (if applicable): 9.9.3, with the Kotlin Gradle plugin 2.5.0 and 2.4.21 respectively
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

A build that sets no Kotlin language or API version is now analysed at the Kotlin Gradle plugin's default version, so `detektMain` no longer reports `compiler errors found during analysis` for valid code when that default differs from the Kotlin that detekt is built on. When the build sets only one of the two versions, the other one is passed as well. A default is passed only where the CLI accepts it, so no task starts to fail that did not fail before.

Fixes #<issue number>

## Problem

The detekt task and the create baseline task of a compilation take their language and API version from the Kotlin compile task of that compilation, and from nothing else. A compile task that sets none, which is the usual build, leaves them unset, so the tasks pass neither `--language-version` nor `--api-version`, and the CLI analyses at the language version of the Kotlin it is built on.

That goes wrong when the Kotlin Gradle plugin's default version differs from it, in either direction. detekt 2.0.0-alpha.8 is built on Kotlin 2.5.0, and with Kotlin Gradle plugin 2.4.21 this function compiles:

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

Kotlin 2.5 no longer smart-casts `a` to non-null after `a == b` when `b` has a type parameter with a nullable bound, so detekt, which analyses at 2.5, reports `unsafe call on receiver of nullable type` for it, and `detektMain` prints `There were 1 compiler errors found during analysis`. The other direction is detekt 2.0.0-alpha.7, built on Kotlin 2.4.10, with Kotlin Gradle plugin 2.5.0: a call of `Uuid.generateV7()` compiles, because it needs no opt-in at API version 2.5, but detekt analyses it at 2.4, where it does. In both projects, setting the language and API version in `compilerOptions` to the Kotlin Gradle plugin's own version makes the message go away.

## Solution

When the compile task sets no language version, both tasks get the Kotlin Gradle plugin's default (`KotlinVersion.DEFAULT`), and when it sets no API version, the API version follows the language version, as it does in the Kotlin compiler. A default is passed only if all of these hold:

- The CLI of the same release accepts it. The CLI rejects versions that its Kotlin compiler does not support (#9410), so the plugin needs the same range: from `LanguageVersion.FIRST_SUPPORTED` to the last entry of `LanguageVersion`, which is 2.2 to 2.7 for the CLI of this branch. The plugin's build reads both ends from `kotlin-analysis-api-surface` at the `kotlin-analysisApi` version, the artifact that the CLI takes `LanguageVersion` from, and keeps them in `BuildConfig` next to `KOTLIN_IMPLEMENTATION_VERSION`. An API version that follows the language version is checked against the range as well.
- The `toolVersion` of the `detekt` extension is the version of the plugin, which is its default. Only then does the plugin know which CLI receives the versions, so a build that selects another CLI gets no default.
- The compile task's `freeCompilerArgs` carry neither `-language-version` nor `-api-version`, also in the form `-language-version=2.3`. A version there is the build's own choice, and a default beside it could contradict it.

Otherwise the tasks get no version, as before. A version that the compile task sets passes unchanged, and a value set on the detekt task still wins. The core of it:

```kotlin
internal fun Provider<KotlinJvmCompile>.effectiveLanguageVersion(
    toolVersion: Provider<String>,
    supported: ClosedRange<StdlibKotlinVersion> = cliLanguageVersions,
): Provider<String> =
    flatMap { it.compilerOptions.languageVersion }
        .orElse(passableDefault(KotlinVersion.DEFAULT, toolVersion, supported))
        .map { it.version }

private fun Provider<KotlinJvmCompile>.passableDefault(
    version: KotlinVersion,
    toolVersion: Provider<String>,
    supported: ClosedRange<StdlibKotlinVersion>,
): Provider<KotlinVersion?> =
    flatMap { it.compilerOptions.freeCompilerArgs }.map<KotlinVersion?> { freeCompilerArgs ->
        if (
            toolVersion.get() == BuildConfig.DETEKT_VERSION &&
            version.version.toStdlibKotlinVersion() in supported &&
            freeCompilerArgs.none { it.isVersionOption() }
        ) {
            version
        } else {
            null
        }
    }
```

`effectiveApiVersion` has the same shape. Its fallback is the language version that applies, the one the compile task sets or else the default, and `passableDefault` checks that fallback too.

The assertions in `DetektJvmSpec` that the main compilation passes no `--language-version` and no `--api-version` were not meant as a decision about the default, so I replaced them with the expected default. #4801 (2022) added the first one as the contrast of a test that a language version set on the `detektTest` task reaches the command line, when the plugin set no version itself, and the one for the API version followed in the same way. #7400 later added the conventions from the compile task without touching the spec, so the assertions kept passing only because the test build's compile task sets nothing.

Was leaving the version out on purpose for a build that sets none? If so, please tell me and I will rework the change.

## Behavior change

Three cases change, each only when the three conditions above hold:

- The compile task sets neither version: both tasks now get `--language-version X.Y --api-version X.Y`, with X.Y the Kotlin Gradle plugin's default.
- It sets only the language version: the tasks keep it and now also get `--api-version` with the same value.
- It sets only the API version: the tasks keep it and now also get `--language-version` with the default. (An API version above that default does not compile, `-api-version (2.5) cannot be greater than -language-version (2.4)`, so detekt does not run there before or after.)

None of them fails that did not fail before, because every added value is one that the CLI of the same release accepts. Where a condition does not hold, the tasks get what they got before. A Kotlin Gradle plugin 2.1 is one such case: its default 2.1 is below the 2.2 that this CLI accepts, so it still gets no version flags. The tasks without type resolution and the `jvmTarget` and `optIn` conventions do not change. The JVM, Android and Kotlin multiplatform tasks are all registered by the same two functions, so they change alike; the new tests run the JVM ones, and the Android tests were skipped here because no Android SDK was available.

## Alternative

The range could be a constant in the plugin that someone updates with each Kotlin bump, but it would fall behind silently when `kotlin-analysisApi` changes, so I read it from the artifact that the CLI takes it from. That artifact is already in the version catalog, so the price is a short block in the plugin's build script.

## Verification

- `DetektJvmSpec` grows from 2 to 28 cases. 17 of them check the arguments that the tasks pass, and 5 of those fail without the change: the default versions of the main, baseline and test compilation, a free argument that only looks like a version option, and the plugin's own `toolVersion` set explicitly. The other 12 pass either way and pin what does not change: explicit versions, values set on the detekt task, `freeCompilerArgs`, and another `toolVersion`.
- The other 11 call the functions directly with a given range of versions, so that they do not depend on the Kotlin Gradle plugin version that the test applies: 4 for a build that sets only the language version or only the API version, 1 for another `toolVersion`, and 6 for the range itself (both edges, one version outside on each side, a language version of the compile task outside the range, and that the real range holds the Kotlin that detekt is built on). The expected default is the version of the Kotlin Gradle plugin that the test applies, not `KotlinVersion.DEFAULT`, so the test does not compare the constant with itself.
- Whether the range equals the set that the CLI accepts is not tested, because the plugin's test classpath does not hold the CLI. I checked it once by hand: the CLI's own error for `--language-version 2.1` lists `[2.2, 2.3, 2.4, 2.5, 2.6, 2.7]`, which are the two ends in `BuildConfig`.
- `./gradlew -pdetekt-gradle-plugin build -x detekt` (with `-PwarningsAsErrors=true`) and `./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures` pass on JDK 17, run with `--rerun-tasks` so that no result comes from the build cache.
- End to end, with the plugin built from this branch and published to the local Maven repository, and the CLI of the same build (built on Kotlin 2.5.0): Kotlin Gradle plugin 2.4.21 passes `--language-version 2.4 --api-version 2.4`, and the example above prints no message, where the released 2.0.0-alpha.8 prints it. Kotlin Gradle plugin 2.5.0 passes `2.5` for both. 2.1.21, whose default is below the range, passes neither flag and `detektMain` stays green. With the 2.0.0-alpha.7 CLI selected through `toolVersion`, the plugin passes no default, as before, so the `Uuid` example still prints its message there.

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
   plugin's own gets no default, (c) whether detekt's `AGENTS.md` rule that a pull request is not
   reviewed by the model that wrote it is met by the reviews of this stage, (d) any item that widens the contract, each
   on its own and marked `widens the contract` (none so far).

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
