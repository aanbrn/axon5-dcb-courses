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
- Verify every claim against the code and the record. The record of this problem is `docs/upstream/0035-detekt-plugin-default-language-version.md` in the repository that is your working directory; it holds the search, the reproduction, the logs it cites and the root cause. The detekt sources are a clone in `<S>/detekt`, with the base commit 243ae073170b456a5e27a39311986c1e88386d25 as `upstream/main`; read them there, never edit them. The reproduction projects are in `<S>` (`repro-alpha7`, `repro-alpha8`, `repro-reverse`) and the logs in `<S>/logs`.
- Run a reproduction if in doubt, only in a copy of a project made under a new directory of your own, never in the repository or in the clone.
- Cite `path:line` for each finding and rate it HIGH, MEDIUM or LOW. A claim that is right but unsupported is a LOW; a wrong or misleading claim is a HIGH.
- Work read-only. Do not post, push or comment anywhere, and do not call any network service other than the dependency downloads that a reproduction needs.

The issue title:

`detektMain` reports "compiler errors found during analysis" for valid code when the build sets no language version

The issue body:

## Expected Behavior

My project uses the Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7 and sets no language or API version, so Kotlin compiles it at its default, 2.5. `./gradlew detektMain` then reports compiler errors for code that compiles. I expect detekt to analyse the code at the same language and API version that the compile task uses, as it does when the compile task sets them explicitly.

## Observed Behavior

`compileKotlin` is green, and `detektMain` prints, with the build still green:

```text
There were 2 compiler errors found during analysis. This affects accuracy of reporting.
Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages.
```

With `detekt { debug = true }` the two errors read `this declaration needs opt-in. Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' ...`, for `Uuid.generateV7()` and `Uuid.generateV4()`, which need no opt-in at API version 2.5. The command line that the task hands to the CLI carries `--analysis-mode full` and `--jvm-target 25` but neither `--language-version` nor `--api-version`, so the code is analysed at the language version of the Kotlin that detekt is built on, which is 2.4 for 2.0.0-alpha.7.

When the compile task sets both versions, with `kotlin { compilerOptions { languageVersion.set(KotlinVersion.KOTLIN_2_5); apiVersion.set(KotlinVersion.KOTLIN_2_5) } }`, the plugin passes `--language-version 2.5 --api-version 2.5` and the message is gone.

2.0.0-alpha.8 prints no message for this project, but only because it is built on Kotlin 2.5.0. Its plugin still passes no version, and the same gap shows in the other direction on that release (see the last step below). It shows whenever the Kotlin Gradle plugin's default is newer than the Kotlin that detekt is built on, so a user of 2.0.0-alpha.7 could see it from the Kotlin 2.5.0-Beta1 release (2026-09-23) until 2.0.0-alpha.8 (2026-12-11), and it will show again after the next Kotlin language release until a detekt release catches up.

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

fun randomId(): String = Uuid.generateV4().toString()
```

Run `./gradlew detektMain`.

On 2.0.0-alpha.8 the same gap shows the other way round: change the plugin versions to `kotlin("jvm") version "2.4.21"` and `id("dev.detekt") version "2.0.0-alpha.8"`, and replace `Demo.kt` with

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

This compiles at Kotlin 2.4, but `detektMain` prints `There were 1 compiler errors found during analysis` (`unsafe call on receiver of nullable type`), because detekt analyses it at 2.5, where Kotlin disables that smart cast. Setting the language and API version to 2.4 in `compilerOptions` makes the message go away.

## Context

I met this when I moved a multi-module project to Kotlin 2.5.0 and 12 of its detekt tasks printed the message. It says the reporting may be inaccurate, and I cannot tell which findings are missing. #9293 asked for a way to switch the message off; the answer there was that it should not appear for tasks that the Gradle plugin configures and that the cause should be fixed. This looks like that cause: the plugin sets the language and API version of the type resolution task only from the compile task, so a build that sets none gets none ([`registerJvmCompilationDetektTask`](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt#L44-L49)). I have a fix ready that falls back to the version the Kotlin compiler uses by default, and I can open a pull request if you want it.

## Your Environment

- Version of detekt used: 2.0.0-alpha.7 (2.0.0-alpha.8 has the same plugin code)
- Version of Gradle used (if applicable): 9.9.3, with the Kotlin Gradle plugin 2.5.0
- Gradle scan link (add `--scan` option when running the gradle task): none
- Operating System and version: macOS 27.2.1, Temurin JDK 25
- Link to your project (if it's a public repository): none, the three files above reproduce it

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

<!-- brief:fact-patch -->

````text
You review a change to the open-source project detekt/detekt before it is proposed as a pull request. Your working directory is a clone of detekt. The change is the one commit on top of the base commit 243ae073170b456a5e27a39311986c1e88386d25 on the branch `fix/type-resolution-default-language-version`: read it with `git diff 243ae073170b456a5e27a39311986c1e88386d25...HEAD`. The issue that it answers and the pull request text are below; you have nothing else, so judge the change by the code and the texts.

Work read-only. Never edit, stage or commit in this clone. If you probe by running code, do it only in a throwaway `git worktree add --detach <new directory outside the clone> HEAD` of the clone, remove it with `git worktree remove --force` afterwards, run Gradle with `--no-daemon` on JDK 17, and never pass `--scan`. Show each probe with its command and output.

Check:
- whether the change does what the pull request text says, line by line, and whether any outcome changes beyond it (other compilations, the Android and multiplatform callers of the two registration functions, explicit values, the create baseline task, the command line that detekt receives);
- the quality of the tests: determinism, whether the expected value is an oracle that does not mirror the implementation, whether each new case fails without the change for the right reason, and what is missing;
- every claim of the pull request text and of the issue against the code and the tests, including the numbers, the versions and the behaviour change.
Cite `path:line` for each finding, and rate it HIGH, MEDIUM or LOW. A wrong or misleading claim, or a defect in the change, is a HIGH.

The issue title:

`detektMain` reports "compiler errors found during analysis" for valid code when the build sets no language version

The issue body:

## Expected Behavior

My project uses the Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7 and sets no language or API version, so Kotlin compiles it at its default, 2.5. `./gradlew detektMain` then reports compiler errors for code that compiles. I expect detekt to analyse the code at the same language and API version that the compile task uses, as it does when the compile task sets them explicitly.

## Observed Behavior

`compileKotlin` is green, and `detektMain` prints, with the build still green:

```text
There were 2 compiler errors found during analysis. This affects accuracy of reporting.
Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages.
```

With `detekt { debug = true }` the two errors read `this declaration needs opt-in. Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' ...`, for `Uuid.generateV7()` and `Uuid.generateV4()`, which need no opt-in at API version 2.5. The command line that the task hands to the CLI carries `--analysis-mode full` and `--jvm-target 25` but neither `--language-version` nor `--api-version`, so the code is analysed at the language version of the Kotlin that detekt is built on, which is 2.4 for 2.0.0-alpha.7.

When the compile task sets both versions, with `kotlin { compilerOptions { languageVersion.set(KotlinVersion.KOTLIN_2_5); apiVersion.set(KotlinVersion.KOTLIN_2_5) } }`, the plugin passes `--language-version 2.5 --api-version 2.5` and the message is gone.

2.0.0-alpha.8 prints no message for this project, but only because it is built on Kotlin 2.5.0. Its plugin still passes no version, and the same gap shows in the other direction on that release (see the last step below). It shows whenever the Kotlin Gradle plugin's default is newer than the Kotlin that detekt is built on, so a user of 2.0.0-alpha.7 could see it from the Kotlin 2.5.0-Beta1 release (2026-09-23) until 2.0.0-alpha.8 (2026-12-11), and it will show again after the next Kotlin language release until a detekt release catches up.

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

fun randomId(): String = Uuid.generateV4().toString()
```

Run `./gradlew detektMain`.

On 2.0.0-alpha.8 the same gap shows the other way round: change the plugin versions to `kotlin("jvm") version "2.4.21"` and `id("dev.detekt") version "2.0.0-alpha.8"`, and replace `Demo.kt` with

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

This compiles at Kotlin 2.4, but `detektMain` prints `There were 1 compiler errors found during analysis` (`unsafe call on receiver of nullable type`), because detekt analyses it at 2.5, where Kotlin disables that smart cast. Setting the language and API version to 2.4 in `compilerOptions` makes the message go away.

## Context

I met this when I moved a multi-module project to Kotlin 2.5.0 and 12 of its detekt tasks printed the message. It says the reporting may be inaccurate, and I cannot tell which findings are missing. #9293 asked for a way to switch the message off; the answer there was that it should not appear for tasks that the Gradle plugin configures and that the cause should be fixed. This looks like that cause: the plugin sets the language and API version of the type resolution task only from the compile task, so a build that sets none gets none ([`registerJvmCompilationDetektTask`](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt#L44-L49)). I have a fix ready that falls back to the version the Kotlin compiler uses by default, and I can open a pull request if you want it.

## Your Environment

- Version of detekt used: 2.0.0-alpha.7 (2.0.0-alpha.8 has the same plugin code)
- Version of Gradle used (if applicable): 9.9.3, with the Kotlin Gradle plugin 2.5.0
- Gradle scan link (add `--scan` option when running the gradle task): none
- Operating System and version: macOS 27.2.1, Temurin JDK 25
- Link to your project (if it's a public repository): none, the three files above reproduce it

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

The pull request title:

Fall back to the compiler's default language and API version in type resolution tasks

The pull request body:

Projects that set no Kotlin language or API version are now analysed at the version their Kotlin compiler uses, so `detektMain` no longer reports `compiler errors found during analysis` for valid code when the Kotlin Gradle plugin and the Kotlin that detekt is built on differ.

Fixes #<issue number>

## Problem

The plugin sets the language and API version of the type resolution task and of the create baseline task of a compilation from the compile task only. A compile task that sets none, which is the usual build, gives the task no value, so `--language-version` and `--api-version` are left out and the CLI analyses at the language version of its own compiler.

With Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7, which is built on Kotlin 2.4.10, a file that calls `Uuid.generateV7()` and `Uuid.generateV4()` compiles, because they need no opt-in at API version 2.5, and `detektMain` prints `There were 2 compiler errors found during analysis`. Setting both versions in `compilerOptions` makes the message go away. With 2.0.0-alpha.8 and Kotlin Gradle plugin 2.4.21 it is the other way round: a smart cast after an equality check that Kotlin 2.5 disables comes back as a compiler error for code that compiles at 2.4.

## Solution

In `registerJvmCompilationDetektTask` and `registerJvmCompilationCreateBaselineTask` the language version convention falls back to `KotlinVersion.DEFAULT` when the compile task sets none, and the API version convention falls back to the effective language version, as the compiler defaults it. Three small private helpers hold the chain, so both functions share it (their KDoc is left out here):

```kotlin
private fun Provider<KotlinJvmCompile>.effectiveLanguageVersion(): Provider<String> =
    languageVersionOrDefault().map { it.version }

private fun Provider<KotlinJvmCompile>.effectiveApiVersion(): Provider<String> =
    flatMap { it.compilerOptions.apiVersion }.orElse(languageVersionOrDefault()).map { it.version }

private fun Provider<KotlinJvmCompile>.languageVersionOrDefault(): Provider<KotlinVersion> =
    flatMap { it.compilerOptions.languageVersion }.orElse(KotlinVersion.DEFAULT)
```

Nothing else changes: a version that the compile task sets passes unchanged, a value set on the detekt task still wins, and the tasks without type resolution, `jvmTarget`, `freeCompilerArgs` and `optIn` are untouched.

`DetektJvmSpec` pinned the old behaviour with `doesNotContain("--api-version")` and `doesNotContain("--language-version")` for the main compilation. Those assertions come from the test that added the explicit values for the test compilation, before the conventions of #7400 existed, so I read them as the control of that test and not as a decision, and replaced them.

## Behavior change

A project that sets no version now gets `--language-version X.Y --api-version X.Y` on its type resolution and baseline tasks, with X.Y the default of its Kotlin Gradle plugin. The CLI accepts only versions its compiler knows (#9410). Before this change a plugin ahead of the CLI was analysed silently at the CLI's own version; now a plugin that is further ahead than the CLI's compiler knows makes the task fail. Checked with 2.0.0-alpha.8, which is built on Kotlin 2.5.0: an explicit `2.6` and `2.7` are accepted, `3.0` and `9.9` are rejected.

## Alternative

The CLI could clamp a version it does not know to the newest one it knows, so that the task would not fail. I left it out because it changes what the CLI promises in #9410. It can be a separate change if you want it.

## Verification

- `DetektJvmSpec` has new cases for the default versions, for an API version that follows an explicit language version, and for both versions set, each for the detekt task and the create baseline task. The expected version is read from the version of the Kotlin Gradle plugin that the test applies, not from `KotlinVersion.DEFAULT`. The four cases that cover the default fail without the change and pass with it.
- `./gradlew -pdetekt-gradle-plugin build -x detekt` and `./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures` pass on JDK 17. The Android tests were skipped, as there is no Android SDK here.
- A project with the plugin built from this branch passes `--language-version 2.5 --api-version 2.5` with Kotlin Gradle plugin 2.5.0 and `--language-version 2.4 --api-version 2.4` with 2.4.21, and the second example of the problem no longer prints the message.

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

My project uses the Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7 and sets no language or API version, so Kotlin compiles it at its default, 2.5. `./gradlew detektMain` then reports compiler errors for code that compiles. I expect detekt to analyse the code at the same language and API version that the compile task uses, as it does when the compile task sets them explicitly.

## Observed Behavior

`compileKotlin` is green, and `detektMain` prints, with the build still green:

```text
There were 2 compiler errors found during analysis. This affects accuracy of reporting.
Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages.
```

With `detekt { debug = true }` the two errors read `this declaration needs opt-in. Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' ...`, for `Uuid.generateV7()` and `Uuid.generateV4()`, which need no opt-in at API version 2.5. The command line that the task hands to the CLI carries `--analysis-mode full` and `--jvm-target 25` but neither `--language-version` nor `--api-version`, so the code is analysed at the language version of the Kotlin that detekt is built on, which is 2.4 for 2.0.0-alpha.7.

When the compile task sets both versions, with `kotlin { compilerOptions { languageVersion.set(KotlinVersion.KOTLIN_2_5); apiVersion.set(KotlinVersion.KOTLIN_2_5) } }`, the plugin passes `--language-version 2.5 --api-version 2.5` and the message is gone.

2.0.0-alpha.8 prints no message for this project, but only because it is built on Kotlin 2.5.0. Its plugin still passes no version, and the same gap shows in the other direction on that release (see the last step below). It shows whenever the Kotlin Gradle plugin's default is newer than the Kotlin that detekt is built on, so a user of 2.0.0-alpha.7 could see it from the Kotlin 2.5.0-Beta1 release (2026-09-23) until 2.0.0-alpha.8 (2026-12-11), and it will show again after the next Kotlin language release until a detekt release catches up.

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

fun randomId(): String = Uuid.generateV4().toString()
```

Run `./gradlew detektMain`.

On 2.0.0-alpha.8 the same gap shows the other way round: change the plugin versions to `kotlin("jvm") version "2.4.21"` and `id("dev.detekt") version "2.0.0-alpha.8"`, and replace `Demo.kt` with

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

This compiles at Kotlin 2.4, but `detektMain` prints `There were 1 compiler errors found during analysis` (`unsafe call on receiver of nullable type`), because detekt analyses it at 2.5, where Kotlin disables that smart cast. Setting the language and API version to 2.4 in `compilerOptions` makes the message go away.

## Context

I met this when I moved a multi-module project to Kotlin 2.5.0 and 12 of its detekt tasks printed the message. It says the reporting may be inaccurate, and I cannot tell which findings are missing. #9293 asked for a way to switch the message off; the answer there was that it should not appear for tasks that the Gradle plugin configures and that the cause should be fixed. This looks like that cause: the plugin sets the language and API version of the type resolution task only from the compile task, so a build that sets none gets none ([`registerJvmCompilationDetektTask`](https://github.com/detekt/detekt/blob/243ae073170b456a5e27a39311986c1e88386d25/detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt#L44-L49)). I have a fix ready that falls back to the version the Kotlin compiler uses by default, and I can open a pull request if you want it.

## Your Environment

- Version of detekt used: 2.0.0-alpha.7 (2.0.0-alpha.8 has the same plugin code)
- Version of Gradle used (if applicable): 9.9.3, with the Kotlin Gradle plugin 2.5.0
- Gradle scan link (add `--scan` option when running the gradle task): none
- Operating System and version: macOS 27.2.1, Temurin JDK 25
- Link to your project (if it's a public repository): none, the three files above reproduce it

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

Projects that set no Kotlin language or API version are now analysed at the version their Kotlin compiler uses, so `detektMain` no longer reports `compiler errors found during analysis` for valid code when the Kotlin Gradle plugin and the Kotlin that detekt is built on differ.

Fixes #<issue number>

## Problem

The plugin sets the language and API version of the type resolution task and of the create baseline task of a compilation from the compile task only. A compile task that sets none, which is the usual build, gives the task no value, so `--language-version` and `--api-version` are left out and the CLI analyses at the language version of its own compiler.

With Kotlin Gradle plugin 2.5.0 and detekt 2.0.0-alpha.7, which is built on Kotlin 2.4.10, a file that calls `Uuid.generateV7()` and `Uuid.generateV4()` compiles, because they need no opt-in at API version 2.5, and `detektMain` prints `There were 2 compiler errors found during analysis`. Setting both versions in `compilerOptions` makes the message go away. With 2.0.0-alpha.8 and Kotlin Gradle plugin 2.4.21 it is the other way round: a smart cast after an equality check that Kotlin 2.5 disables comes back as a compiler error for code that compiles at 2.4.

## Solution

In `registerJvmCompilationDetektTask` and `registerJvmCompilationCreateBaselineTask` the language version convention falls back to `KotlinVersion.DEFAULT` when the compile task sets none, and the API version convention falls back to the effective language version, as the compiler defaults it. Three small private helpers hold the chain, so both functions share it (their KDoc is left out here):

```kotlin
private fun Provider<KotlinJvmCompile>.effectiveLanguageVersion(): Provider<String> =
    languageVersionOrDefault().map { it.version }

private fun Provider<KotlinJvmCompile>.effectiveApiVersion(): Provider<String> =
    flatMap { it.compilerOptions.apiVersion }.orElse(languageVersionOrDefault()).map { it.version }

private fun Provider<KotlinJvmCompile>.languageVersionOrDefault(): Provider<KotlinVersion> =
    flatMap { it.compilerOptions.languageVersion }.orElse(KotlinVersion.DEFAULT)
```

Nothing else changes: a version that the compile task sets passes unchanged, a value set on the detekt task still wins, and the tasks without type resolution, `jvmTarget`, `freeCompilerArgs` and `optIn` are untouched.

`DetektJvmSpec` pinned the old behaviour with `doesNotContain("--api-version")` and `doesNotContain("--language-version")` for the main compilation. Those assertions come from the test that added the explicit values for the test compilation, before the conventions of #7400 existed, so I read them as the control of that test and not as a decision, and replaced them.

## Behavior change

A project that sets no version now gets `--language-version X.Y --api-version X.Y` on its type resolution and baseline tasks, with X.Y the default of its Kotlin Gradle plugin. The CLI accepts only versions its compiler knows (#9410). Before this change a plugin ahead of the CLI was analysed silently at the CLI's own version; now a plugin that is further ahead than the CLI's compiler knows makes the task fail. Checked with 2.0.0-alpha.8, which is built on Kotlin 2.5.0: an explicit `2.6` and `2.7` are accepted, `3.0` and `9.9` are rejected.

## Alternative

The CLI could clamp a version it does not know to the newest one it knows, so that the task would not fail. I left it out because it changes what the CLI promises in #9410. It can be a separate change if you want it.

## Verification

- `DetektJvmSpec` has new cases for the default versions, for an API version that follows an explicit language version, and for both versions set, each for the detekt task and the create baseline task. The expected version is read from the version of the Kotlin Gradle plugin that the test applies, not from `KotlinVersion.DEFAULT`. The four cases that cover the default fail without the change and pass with it.
- `./gradlew -pdetekt-gradle-plugin build -x detekt` and `./gradlew -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures` pass on JDK 17. The Android tests were skipped, as there is no Android SDK here.
- A project with the plugin built from this branch passes `--language-version 2.5 --api-version 2.5` with Kotlin Gradle plugin 2.5.0 and `--language-version 2.4 --api-version 2.4` with 2.4.21, and the second example of the problem no longer prints the message.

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
   the record's pull request plan, (b) the rejection that the fix adds when the plugin is more than the CLI knows
   ahead (the Contract), with the alternative of a cap, (c) whether detekt's `AGENTS.md` rule that a pull request is not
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
