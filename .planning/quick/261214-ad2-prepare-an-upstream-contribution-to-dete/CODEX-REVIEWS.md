# Codex reviews of UP-0035 (quick task 261214-ad2)

The four Codex passes (`gpt-6.2-sol`, effort `high`, read-only sandbox) ran on 2026-12-14 after three fresh-agent rounds on Fable and the text round, on the clone commit `1c1e3eb846`. Their outputs follow verbatim, then the triage of every finding and of the fresh-agent rounds. The last code round, the removal of the `PeerRead` guard and the final check of the pull request text against the code (fresh agent on Opus) came after them; the record `docs/upstream/0035-detekt-plugin-default-language-version.md` holds their results.

## Codex output: fact-patch

````text
## Review of `1c1e3eb846`

**Request changes.** The fallback addresses the `2.0.0-alpha.8` / Kotlin Gradle plugin `2.4.21` case at the argument level. It also introduces incompatible version pairs for existing builds that override just one version on a detekt task. The range check validates each inferred value independently, which is insufficient for the PR’s compatibility guarantee.

### Findings

1. **HIGH — A single task-level override can produce an invalid version pair.** Set `compileKotlin.languageVersion` to `2.3`, leave its API version unset, and set only `detektMain.languageVersion` to `2.2`. The old arguments contained `--language-version 2.2`, so Kotlin could infer API `2.2`. The new arguments contain `--api-version 2.3 --language-version 2.2`. Both values pass the CLI’s individual checks, but the API version exceeds the language version when they reach Kotlin. The same defect affects baseline creation. The reverse case also exists: with KGP `2.4.21`, setting only the detekt task’s API version to `2.5` previously let the CLI use its default language `2.5`. The patch adds language `2.4`. The override tests set **both** properties and miss both cases. Add single-property override tests for analysis and baseline creation and derive the fallback from the versions effective on the task.  
   `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:47`, `:102`, `:151`, `:163`; `detekt-cli/src/main/kotlin/dev/detekt/cli/CliArgs.kt:230`; `detekt-core/src/main/kotlin/dev/detekt/core/parser/KotlinEnvironmentUtils.kt:56`, `:83`; `detekt-gradle-plugin/src/test/kotlin/dev/detekt/gradle/DetektJvmSpec.kt:234`

2. **HIGH — The free-argument guard can miss a version the task actually forwards.** The guard reads `compileKotlin.compilerOptions.freeCompilerArgs`. Both detekt tasks expose their own configurable `freeCompilerArgs` and forward that list to the CLI. For example, with KGP `2.4.21` and a task-level `-language-version 2.3`, the patch can infer API `2.4`. Core appends the raw language option after the generated options, leaving the inferred API alongside the user’s lower language choice. The current tests exercise raw options on the compile task only. Check the arguments the receiving task will use when deciding whether to infer a version.  
   `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:54`, `:109`, `:188`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/Detekt.kt:174`, `:211`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/DetektCreateBaselineTask.kt:145`, `:171`; `detekt-core/src/main/kotlin/dev/detekt/core/parser/KotlinEnvironmentUtils.kt:56`

3. **HIGH — Narrow the promise that no previously green task can fail.** Acceptance by the CLI parser establishes that each generated option is supported in isolation. Findings can still change with the language settings, and findings can fail `detektMain`. For example, a rule that reports an error under language `2.4` and yields no finding under `2.5` can fail when this patch changes the analysis from `2.5` to `2.4`, using the default CLI throughout. Baseline creation can record a different set of findings and skips the findings-based failure policy. The opening claim about eliminating compiler errors also needs to be limited to errors caused by the version mismatch in eligible builds. The excluded `toolVersion` case and defaults outside the accepted range deliberately retain the old behavior.  
   `detekt-cli/src/main/kotlin/dev/detekt/cli/CliArgs.kt:230`; `detekt-core/src/main/kotlin/dev/detekt/core/Analyzer.kt:78`; `detekt-core/src/main/kotlin/dev/detekt/core/config/FailurePolicies.kt:19`; `detekt-core/src/main/kotlin/dev/detekt/core/tooling/AnalysisFacade.kt:42`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:188`

4. **HIGH — Correct the history of the two assertions.** #4801 added the negative `--language-version` assertion in 2022 alongside the positive `detektTest` assertion. #7399 added the corresponding `--api-version` assertions in 2024. #7400 then added the compile-task conventions to both registration functions. That history supports describing the assertions as controls for explicit flag forwarding. It leaves the policy question about omitting defaults open.  
   `243ae073170b456a5e27a39311986c1e88386d25:detekt-gradle-plugin/src/test/kotlin/dev/detekt/gradle/DetektJvmSpec.kt:50` and `:51` (`git blame` attributes them to `a4a4bf7d38` and `ca29f288dc` respectively); `97c9dfaa49:detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:31`

5. **HIGH — The helper tests still depend on the applied KGP.** The injected range isolates the fallback logic from changes to the CLI range. The API-only test still expects the applied KGP’s major/minor, and the boundary tests position their ranges around that same value. The test suite pins KGP `2.4.21`. Its artifact version is an independent expected value for this fixture because production reads `KotlinVersion.DEFAULT`. It remains a proxy for the compiler’s actual default and assumes that default tracks the release’s major/minor. Revise the verification text accordingly.  
   `detekt-gradle-plugin/src/test/kotlin/dev/detekt/gradle/DetektJvmSpec.kt:130`, `:321`, `:411`; `detekt-gradle-plugin/build.gradle.kts:89`; `gradle/libs.versions.toml:19`

### Task behavior and CLI range

- **LOW — The three compilation-level cases match the implementation under the stated gates.** With both compiler options absent, eligible tasks emit both KGP defaults. With only a typed language version, they preserve it and emit the same API version if eligible. Under ordinary Kotlin version inference, this spells out the API value the compiler already derives. With only a typed API version, they preserve it and add the eligible KGP language default. An API above the compile task’s own effective language is a compiler configuration error. The PR’s exact `compileKotlin` diagnostic is a reproduction claim, and the task-level API override in finding 1 bypasses that explanation. Explicit compile-task versions bypass the range check, including values the CLI will reject. If a fallback gate fails, only the inferred flag is omitted. Both task types serialize API first and language second, then append raw compiler arguments later.  
  `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:147`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/Detekt.kt:185`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/DetektCreateBaselineTask.kt:152`; `detekt-core/src/main/kotlin/dev/detekt/core/parser/KotlinEnvironmentUtils.kt:56`

- **LOW — The coverage is per JVM compilation.** JVM `main`, `test`, and other compilations use both registrations. Android variants and nested components with a matching Kotlin compilation do too, including the built-in Kotlin path. Android aggregate tasks delegate to those tasks. The multiplatform caller covers `jvm` and `androidJvm` targets. Plain `detekt` and `detektBaseline` use separate registrations. The `jvmTarget` and `optIn` conventions are preserved.  
  `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/DetektJvmCompilations.kt:9`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/DetektAndroidCompilations.kt:19`, `:36`, `:95`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/DetektPlugin.kt:85`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/DetektKmpJvmCompilations.kt:13`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/internal/DetektPlain.kt:19`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:51`, `:106`

- **MEDIUM — Build-time reflection avoids a manually maintained range, but parity with the runtime CLI is untested.** The plugin resolves `kotlin-analysis-api-surface` from `kotlin-analysisApi` (`2.5.0`) in a separate configuration. A parentless `URLClassLoader` reads `FIRST_SUPPORTED` and the final enum entry and writes both strings to `BuildConfig` alongside `KOTLIN_IMPLEMENTATION_VERSION`. The CLI declares the same catalog artifact. Its validator, introduced in #9410, parses an actual enum entry and checks `isUnsupported` for **each** flag. The plugin instead assumes that the accepted entries form a contiguous range through the final entry. A change to that predicate, a gap in the supported entries, or a different resolved runtime compiler can make the checks diverge. `CliArgsSpec` verifies acceptance of `2.5` and the error-list prefix from `2.2` through `2.6`. The claimed upper endpoint `2.7` and the full list printed for `2.1` come from the reported manual check. Add a test comparing the generated range with what the CLI accepts for both options.  
  `detekt-gradle-plugin/build.gradle.kts:41`, `:57`, `:180`; `gradle/libs.versions.toml:6`, `:69`; `detekt-cli/build.gradle.kts:29`; `detekt-cli/src/main/kotlin/dev/detekt/cli/CliArgs.kt:230`, `:325`; `detekt-cli/src/test/kotlin/dev/detekt/cli/CliArgsSpec.kt:359`, `:379`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:137`

- **LOW — `toolVersion` is a string gate for fallback, and CLI resolution is separate.** The default is `BuildConfig.DETEKT_VERSION`. The default dependency uses that property to select `dev.detekt:detekt-cli`. An explicit equal value enables fallback, and another value suppresses both defaults while preserving explicit compiler options. Resolving a replacement through `detekt` or setting `detektClasspath` can leave the string equal, so defaults may still be sent to a different CLI. `kotlin.compilerVersion` is likewise outside the detection performed here. The PR’s exclusions accurately describe those limits. A `2.1` default, including the stated KGP `2.1.21` example, lies below the current `2.2` floor.  
  `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/DetektBasePlugin.kt:35`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/DetektPlugin.kt:127`, `:159`, `:186`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:147`, `:179`; `detekt-cli/src/test/kotlin/dev/detekt/cli/CliArgsSpec.kt:385`

### Tests and verification claims

- **MEDIUM — The positive regression cases exercise the intended branches.** By static comparison with the old conventions, the updated `detektMain` assertion and the new baseline-main, test-compilation, look-alike option, and explicitly matching `toolVersion` cases fail because the old implementation emits no inferred flags. At helper level, the missing companion flag in each one-version case and both inclusive-edge cases distinguish the new logic from the old behavior. The companion tests for the explicit value, the two outside-edge cases, the explicit language outside the injected range, and the foreign-tool cases pin preserved behavior. The real-range membership test checks a new invariant and would also accept incorrect endpoints that enclose `2.5`. This is a comparison of behavior. The helper tests reference symbols that do not exist on the base commit.  
  `detekt-gradle-plugin/src/test/kotlin/dev/detekt/gradle/DetektJvmSpec.kt:51`, `:88`, `:113`, `:209`, `:270`, `:304`, `:321`

- **MEDIUM — The command tests are deterministic for the pinned fixture and leave execution gaps.** `ProjectBuilder` applies plugins in process and the tests inspect task arguments. The fixture’s random source contents have no bearing on the version assertions. The split and equals-form tests check absence of generated long flags. They would also pass if the original raw tokens disappeared. Assert on the argument list, including exact raw tokens and the number of generated flags. Add task-level cases for exactly one typed compiler option, an explicit API outside the range, and the overrides in findings 1 and 2. A functional regression should run the smart-cast example through the actual CLI and check both the resulting arguments and diagnostic, with a configuration-cache repeat. The existing cache spec exercises the plain tasks, and the diff adds no Android or multiplatform tests. The Android SDK skip condition exists. Whether those tests actually skipped is a run result.  
  `detekt-gradle-plugin/src/testFixtures/kotlin/dev/detekt/gradle/testkit/DslGradleRunner.kt:31`, `:128`; `detekt-gradle-plugin/src/test/kotlin/dev/detekt/gradle/DetektJvmSpec.kt:175`, `:234`, `:401`; `detekt-gradle-plugin/src/functionalTest/kotlin/dev/detekt/gradle/ConfigurationCacheSpec.kt:8`; `detekt-gradle-plugin/src/functionalTest/kotlin/dev/detekt/gradle/DetektAndroidSpec.kt:18`, `:718`

- **LOW — The release sources support the issue’s version and wiring claims.** The `alpha.7` tag pins Kotlin `2.4.10`, the `alpha.8` tag pins `2.5.0`, and `alpha.8` is the latest release tag in this clone. Both released plugins source the dedicated flags from the compile-task properties. The issue’s base permalink points to that wiring. The `alpha.7` CLI tests explicitly accept `2.5` for both flags, so the first workaround is compatible with the older CLI’s argument validation. Core delegates unset versions to Kotlin’s compiler settings. The collector matches the quoted warning and debug hint, and the Gradle task prints its arguments in debug mode. Gradle `9.9.3` is the wrapper in `alpha.7`. The `alpha.8` and branch wrappers use `9.9.4`, which is compatible with the issue describing an explicitly chosen `9.9.3`. The exact opt-in and smart-cast diagnostics, their count, the successful explicit-version runs, the reported macOS/JDK environment, and the #9293 discussion remain reporter observations.  
  `v2.0.0-alpha.7:gradle/libs.versions.toml:6`; `v2.0.0-alpha.8:gradle/libs.versions.toml:6`; `v2.0.0-alpha.7:detekt-cli/src/test/kotlin/dev/detekt/cli/CliArgsSpec.kt:359`, `:379`; `243ae073170b456a5e27a39311986c1e88386d25:detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:44`; `detekt-core/src/main/kotlin/dev/detekt/core/parser/DetektMessageCollector.kt:23`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/Detekt.kt:256`; `v2.0.0-alpha.7:gradle/wrapper/gradle-wrapper.properties:4`; `gradle/wrapper/gradle-wrapper.properties:4`

- **LOW — The reported end-to-end outcomes agree with the static argument paths.** With the branch plugin and its default CLI, KGP `2.4.21` gets `2.4` twice, KGP `2.5.0` gets `2.5` twice, and KGP `2.1.21` gets neither inferred flag. Selecting `alpha.7` through `toolVersion` retains the omission, so the branch leaves the first reproduction’s fallback behavior in place with that older CLI. The `Uuid` result with the branch’s default CLI also has the compiler upgrade as an explanation, as the PR says. The branch and released plugin both use version `2.0.0-alpha.8` by default, so the local-Maven comparison should identify which plugin artifact resolved. The claimed cache reuse, green builds, and exact diagnostics remain manual results. The self-analysis commands use the published `alpha.7` plugin. `--rerun-tasks` applies to the outer invocation, while nested TestKit builds request their own build cache.  
  `build-logic/src/main/kotlin/Versions.kt:3`; `gradle/libs.versions.toml:6`; `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:147`, `:188`; `detekt-gradle-plugin/build.gradle.kts:23`; `detekt-gradle-plugin/src/testFixtures/kotlin/dev/detekt/gradle/testkit/DslGradleRunner.kt:134`

### Probe

The sandbox approval request failed before Git could create the worktree. No Gradle probe ran, and the clone was left read-only.

```text
$ git worktree add --detach /private/tmp/detekt-review-1c1e3eb846-zxpg8ej HEAD
exec_command failed: CreateProcess { message: "Rejected(\"approval request failed\")" }
```
````

## Codex output: fact-issue

````text
## Review

- **HIGH** The draft quotes the two-line warning for both reproductions, but the alpha.8 steps enable debug mode. In that run, detekt prints the nullable-receiver diagnostic and the error count. The hint to enable debug appears only in the non-debug run. Quote the shared first line. [repro-r3-base.log:12](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/r2/repro-r3-base.log:12), [e2e-reverse-base.log:29](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/r3/e2e-reverse-base.log:29), `detekt-core/src/main/kotlin/dev/detekt/core/parser/DetektMessageCollector.kt:23`
- **HIGH** The proposed fix is described as an unconditional fallback. The patch uses the Kotlin Gradle plugin default for the language version and the effective language version for the API version. It applies those defaults only when the CLI version, supported range, and free compiler arguments permit them. Keep the offer to open a PR and drop the implementation summary. [UP-0035:321](/Users/afanasyev/Development/axon5-dcb-courses/docs/upstream/0035-detekt-plugin-default-language-version.md:321), `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:147` at `1c1e3eb8`
- **MEDIUM** Lead with alpha.8 and Kotlin Gradle plugin 2.4.21. The exact smart-cast snippet compiles, then `detektMain` reports an error at `a.length` and the build succeeds. The released alpha.8 control clears the error with both versions set to 2.4. The alpha.7 UUID case and its exact 2.5 control are also verified. Keep both cases and state the workaround once. [e2e-reverse-base.log:9](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/r3/e2e-reverse-base.log:9), [e2e-reverse-base.log:193](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/r3/e2e-reverse-base.log:193), [repro-reverse-c1-control.log:14](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/repro-reverse-c1-control.log:14), [e2e-control-debug.log:14](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/r3/e2e-control-debug.log:14)
- **MEDIUM** Describe the flags as missing from the CLI command printed in debug output. That command is a reproduction aid built from the task arguments. The source confirms that the JVM task takes its version conventions from `compilerOptions`, and both failing runs omit both flags. The flag observation is enough for the issue. `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/Detekt.kt:231`, `detekt-gradle-plugin/src/main/kotlin/dev/detekt/gradle/plugin/internal/SharedTasks.kt:44` at `243ae073`, [repro-r3-base-debug.log:14](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/r2/repro-r3-base-debug.log:14), [e2e-reverse-base.log:14](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/r3/e2e-reverse-base.log:14)
- **LOW** Drop the alpha.8 aside about the UUID project. The saved alpha.8 run used an earlier fixture with both `generateV7()` and `generateV4()`. The release catalogs support the change from Kotlin analysis 2.4.10 to 2.5.0, and the run shows that the flags were still absent. The aside adds a causal claim about the exact single-call fixture that the recorded comparison does not directly test. [UP-0035:127](/Users/afanasyev/Development/axon5-dcb-courses/docs/upstream/0035-detekt-plugin-default-language-version.md:127), [repro-alpha8/Demo.kt:3](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/repro-alpha8/src/main/kotlin/Demo.kt:3), `gradle/libs.versions.toml:6` at `v2.0.0-alpha.7` and `v2.0.0-alpha.8`
- **LOW** Replace “nothing else in the green build shows it” with what the runs establish. `compileKotlin` succeeds, detekt prints the warning, and Gradle reports `BUILD SUCCESSFUL`. The record supports a brief reference to #9293 and an offer to share the tested patch. Human approval of the revised text remains pending, so the footer should disclose AI assistance without claiming approval. [repro-r3-base.log:9](/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/r2/repro-r3-base.log:9), [UP-0035:279](/Users/afanasyev/Development/axon5-dcb-courses/docs/upstream/0035-detekt-plugin-default-language-version.md:279), [UP-0035:379](/Users/afanasyev/Development/axon5-dcb-courses/docs/upstream/0035-detekt-plugin-default-language-version.md:379), [UP-0035:617](/Users/afanasyev/Development/axon5-dcb-courses/docs/upstream/0035-detekt-plugin-default-language-version.md:617)

Verification used the pinned detekt sources, cached Kotlin sources, and saved runs.

## Revised issue

**Title** — `detektMain` reports compiler errors for code that compiles with Kotlin’s default language and API versions

### Expected Behavior

When I leave Kotlin’s language and API versions unset, I expect `detektMain` to use the same versions as `compileKotlin`.

### Observed Behavior

`compileKotlin` succeeds, but `detektMain` prints this warning. The build still succeeds.

```text
There were 1 compiler errors found during analysis. This affects accuracy of reporting.
```

With debug enabled, I see an `unsafe call on receiver of nullable type` error at `a.length` in the alpha.8 example below. In the alpha.7 example, detekt says `Uuid.generateV7()` requires `ExperimentalUuidApi` opt-in, although the project compiles without it. The CLI command printed in debug output omits `--language-version` and `--api-version` in both cases.

### Steps to Reproduce

Create a Gradle project with the following `settings.gradle.kts`.

```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "repro"
```

Use this `build.gradle.kts`.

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

Save this as `src/main/kotlin/Demo.kt`.

```kotlin
fun <T : CharSequence?> firstLength(a: String?, b: T): Int {
    if (a == b) {
        return a.length
    }
    return 0
}
```

Run `gradle compileKotlin detektMain`.

I also reproduced this with Kotlin Gradle plugin `2.5.0` and detekt `2.0.0-alpha.7`. Change the two plugin versions and replace `Demo.kt` with the following, then run the same command.

```kotlin
import kotlin.uuid.Uuid

fun newId(): String = Uuid.generateV7().toString()
```

Explicitly setting both versions in `build.gradle.kts` clears the warning. Use `KOTLIN_2_4` for the alpha.8 example and `KOTLIN_2_5` for the alpha.7 example.

```kotlin
kotlin {
    compilerOptions {
        languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_4)
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_4)
    }
}
```

### Context

The same warning is discussed in #9293. I have a patch with regression tests and can open a pull request.

### Your Environment

- detekt `2.0.0-alpha.8` with Kotlin Gradle plugin `2.4.21`
- detekt `2.0.0-alpha.7` with Kotlin Gradle plugin `2.5.0`
- Gradle `9.9.3`, macOS `27.2.1`, Temurin JDK `25.0.5.1`

_Prepared with assistance from an AI coding agent._
````

## Codex output: reader-issue

````text
1. **After the first paragraph.** “I expect `detektMain` to analyse the code at that same language and API version, as it does when the compile task sets them explicitly.” I read this as a Gradle plugin issue about getting `detektMain` to use the same Kotlin defaults as compilation. It concerns me because users who leave the versions unset should still get analysis that matches their build. At this point I understand the expected behavior, but I don’t yet know what happens when the versions differ.

2. **Had to guess what “green build” includes.** “`detektMain` reports compiler errors for code that compiles, and nothing else in the green build shows it.” I took this to mean the build still passes even when it runs `detektMain`. It could also mean that an otherwise passing build only shows the error when you run `detektMain` separately.

3. **Lost the thread at the API-version step.** “The command line that the task hands to the CLI has neither `--language-version` nor `--api-version`, so detekt analyses the code at the language version of the Kotlin that detekt is built on; 2.0.0-alpha.7 is built on Kotlin 2.4.10.” The preceding sentence explains the opt-in error in terms of **API** version. Here I had to supply the missing step myself. I assumed the omitted API version follows detekt’s effective language version.

4. **Could cut the repeated command-line observation.** “(it shows that the command line has no `--language-version`)” could go from the second reproduction’s setup. The result immediately below gives the same observation. I’d keep the instruction to enable debug output.

5. **Had to guess which message #9293 referred to.** “#9293 asked for a way to switch the message off; the answer there was that it should not appear for tasks that the Gradle plugin configures and that the cause should be fixed.” I assumed “the message” meant the one-line compiler-error summary, since the text also shows individual compiler errors.

6. **Could cut repeated setup details and empty fields.** “Version of detekt used: 2.0.0-alpha.7 for the first reproduction, 2.0.0-alpha.8 for the second” and “Version of Gradle used (if applicable): 9.9.3, with the Kotlin Gradle plugin 2.5.0 and 2.4.21 respectively” repeat the reproduction setup. “Gradle scan link (add `--scan` option when running the gradle task): none” and “Link to your project (if it's a public repository): none, the files above reproduce it” could also go without losing a step.

7. **Could cut the preparation note.** “Prepared with an AI coding agent; I reviewed and approved the text before posting.” I could lose that sentence without missing anything about the behavior, reproductions, or proposed fix.
````

## Codex output: reader-pr

````text
1. **After the first paragraph** — “A build that sets no Kotlin language or API version is now analysed at the Kotlin Gradle plugin's default version” and “When the build sets only one of the two versions, the other one is passed as well.” My read is that the detekt Gradle plugin will fill in missing version settings so analysis uses the same Kotlin rules as compilation. This concerns me as a plugin maintainer because a build using ordinary defaults can compile successfully and still get compiler errors from `detektMain`. It matters most to builds where the Kotlin Gradle plugin and detekt default to different versions.

2. **Reference I had to guess** — “whose `kotlin.compilerVersion` makes the compiler differ from the default of the Kotlin Gradle plugin”. I took this to mean that `kotlin.compilerVersion` changes the compiler used to build the project while the Kotlin Gradle plugin still supplies its own `KotlinVersion.DEFAULT`. I had to infer which compiler the sentence meant.

3. **Could go** — “I have one question for you, at the end of the Solution section.” I would reach the question in context without the advance pointer.

4. **Lost the thread on a step** — “The `toolVersion` of the `detekt` extension is the version of the plugin, which is its default, so the CLI is the one that the plugin brings and whose range it knows.” I had just read that a build can replace the CLI through `detekt` or `detektClasspath`. I had to work out that the check uses the configured `toolVersion` as a proxy for the CLI and that a replacement can still have the default `toolVersion`.

5. **Lost the thread on a step** — “Otherwise the tasks get no version, as before.” I initially read this as dropping an explicit version when a condition fails. The next sentence, “A version that the compile task sets passes unchanged, even one that the CLI does not accept, as today, and a value set on the detekt task still wins,” tells me that only the inferred value is withheld.

6. **Could go** — “`effectiveApiVersion` has the same shape.” The next two sentences already tell me which value it falls back to and how that fallback is checked.

7. **Could go** — “A build that replaces that CLI through the `detekt` configuration or `detektClasspath`, or whose `kotlin.compilerVersion` makes the compiler differ from the default of the Kotlin Gradle plugin, chose its own tool and is outside that promise.” The opening paragraph already gives this same exception.

8. **Reference I had to guess** — “a free argument that only looks like a version option”. I took this to mean an argument that resembles `-language-version` or `-api-version` but should leave the fallback enabled. I could not tell what form the test actually uses.

9. **Lost the thread on why I should care** — “With the CLI that this plugin brings, the `Uuid` example prints no message either, because that CLI is built on Kotlin 2.5.0.” I remembered the `Uuid` example as the case where detekt’s compiler was older than the project’s. Here the bundled CLI already uses 2.5, so I had to work out what this run showed about the fallback. The next sentence brings me back to the older CLI case and says that its behavior stays the same when selected through `toolVersion`.
````

## Triage

### triage-round1


Author decision of 2026-12-14 on the design (patch HIGH 1 and HIGH 2): the plugin passes the default language/API version
ONLY when (a) the default lies inside the window of versions that the detekt CLI of the same release accepts, and (b) the
compile task's `freeCompilerArgs` carry neither `-language-version` nor `-api-version`. Otherwise it passes nothing, as
before the change. Goal: the fix clears the main case and adds no new failure; "Nothing else changes" becomes true.

## Patch (fact-patch, fresh)

| # | Finding | Severity | Inside contract? | Disposition |
| - | ------- | -------- | ---------------- | ----------- |
| P1 | KGP default below the CLI's lowest accepted version (KGP 2.1 is supported by the plugin; CLI at HEAD accepts 2.2–2.7) now makes `detektMain`/`detektBaseline*` fail; same each time detekt drops a version | HIGH | yes | fix: pass the default only inside the CLI window (author decision); test both window edges |
| P2 | Above-window default (KGP far ahead) also fails | HIGH (was in Contract) | yes | fix: same window rule; Behavior change section rewritten: no new failure |
| P3 | `freeCompilerArgs` `-language-version X` plus the new default API flag gives API > language silently; "Nothing else changes" false | HIGH | yes | fix: no default when free args carry either flag; test |
| P4 | Missing tests: only API version set; test compilation default; explicit-value-wins for the baseline task; freeCompilerArgs; anything that proves the CLI accepts what is passed | MEDIUM | yes | fix: add the cases (window edge cases cover the last point at argument level) |
| P5 | Explicit-value cases use 2.0/2.1, which the CLI rejects | LOW | text | fix: use 2.2/2.3 |
| P6 | Nested classes rebuild the outer fixture | LOW | no | fix if it fits the plugin's spec conventions, else keep and say why in the SUMMARY |
| P7 | `KotlinVersion.DEFAULT` is the KGP default, not necessarily the compiler's | LOW | no | keep KDoc wording "default of the Kotlin Gradle plugin"; PR text says the same |
| P8 | Issue window wrong (alpha.7 released 2026-11-29) | HIGH | text | fix: see I2 |

## Issue (fact-issue and reader-issue, fresh)

| # | Finding | Severity | Disposition |
| - | ------- | -------- | ----------- |
| I1 | "12 of its detekt tasks printed the message" misleads: 178 of 181 errors there were name-based destructuring that the version does not clear | HIGH | fix: drop the count; say honestly that the `Uuid` calls are the part an explicit version clears (or drop the anecdote) |
| I2 | Dated window wrong (alpha.7 did not exist on 2026-09-23) | HIGH | fix: cut the dates; one sentence that it comes back with the next Kotlin language release until detekt catches up |
| I3 | "newer than" contradicts the reverse case | MEDIUM | fix: "differs from" |
| I4 | "2.0.0-alpha.8 has the same plugin code" overstates | MEDIUM | fix: "sets the versions the same way" or drop the parenthesis |
| I5 | Lead reproduction is on a superseded release; the alpha.8 case reads as an aside | MEDIUM | fix: say near the top, in one sentence, that the current 2.0.0-alpha.8 shows it with KGP 2.4.21 and point to that reproduction |
| I6 | #9293 paraphrase not verifiable from the logs | MEDIUM | to the author: re-read the two 3flex comments before posting (in the approval message); orchestrator re-reads them now |
| I7 | First paragraph does not say how much it matters; "reports compiler errors" reads as a failure; Expected Behavior holds an observed fact | reader | fix: Expected Behavior keeps setup + expectation; make clear it is a warning with a green build and that findings may be missed |
| I8 | Undefined "the gap", "the other direction", "that smart cast", "the last step below", "the type resolution task" | reader | fix: name things the first time; explain the smart cast in a few words (Kotlin 2.5 no longer smart-casts `a` after `a == b`) |
| I9 | Flag order `--api-version 2.5 --language-version 2.5`; `./gradlew` without wrapper; reverse step lacks "with `debug = true`" | LOW | fix all three |
| I10 | Cut: second `Uuid` call duplicate? environment lines that repeat | reader | keep generateV4 only if both errors are quoted; otherwise cut to one call; keep template bullets (template requires them) |

## Pull request (reader-pr, fresh)

| # | Finding | Disposition |
| - | ------- | ----------- |
| R1 | First paragraph hides the behaviour change; "Nothing else changes" vs "Behavior change" | rewrite after the new design: first paragraph states the gain and that nothing fails that did not fail before |
| R2 | "only" from the compile task — only as opposed to what; "the task" ambiguous | fix wording |
| R3 | `Uuid` sentence: say the calls need opt-in at API 2.4 | fix |
| R4 | Which Kotlin alpha.8 is built on; "comes back"; what "Kotlin 2.5 disables" attaches to | fix |
| R5 | "as the compiler defaults it" unparseable | fix |
| R6 | List "the tasks without type resolution, jvmTarget, ..." misreads | fix |
| R7 | The sentence about the replaced assertions (#7400, "the control of that test") — make it a clear, explicit statement that the old assertions were not a design decision, with the history in plain words | fix |
| R8 | "plugin" ambiguity (detekt vs Kotlin Gradle plugin); "silently" | fix |
| R9 | "four cases" count does not add up; first example's outcome not stated | fix after the new tests |
| R10 | Cuts: "(their KDoc is left out here)", "Three small private helpers hold the chain", third restatement, command lines, "It can be a separate change if you want it." | apply where the reader would miss nothing; keep verification commands short |

## Record and repo

| # | Finding | Disposition |
| - | ------- | ----------- |
| D1 | Record repeats I1 and I2 (`:26`, `:35-38`, `:63`) | fix |
| D2 | Workaround section line numbers stale after the marker (verifier) | fix: 107-108 effectiveLanguageVersion, 116 marker, 117 languageVersion.convention, 118-120 apiVersion.convention (re-check) |
| D3 | Contract, Behavior change and the alternatives section follow the new design | fix |

### triage-round2


Author design decision (round 1) stands: pass the default only where no task starts to fail that did not fail before.
Round 2 found no code defect; the HIGH findings are text errors. This is patch round 2 of at most 3.

## Patch (fact-patch r2)

| # | Finding | Severity | Disposition |
| - | ------- | -------- | ----------- |
| P2-H1 | "DetektJvmSpec grows from 7 to 22" is wrong: base has 2 `@Test` methods | HIGH | fix: "from 2 to 22"; recount every number in the PR text against the spec |
| P2-H2 | Behavior change omits two changed cases: only `languageVersion` set now also gets `--api-version` of it; only `apiVersion` set now gets the default `--language-version` | HIGH | fix: list all three changed cases (nothing set; only language; only API) in Behavior change and the first paragraph, plainly, with why none fails |
| P2-M1 | "No task starts to fail" is absolute, but a `toolVersion` that selects another CLI may reject the default | MEDIUM | fix in code (orchestrator decision, follows the author's no-new-failure rule): pass the default only when the selected `toolVersion` equals the plugin's own version (the CLI whose range the plugin knows); otherwise nothing, as before. Test it. The claim then holds without a caveat |
| P2-M2 | Range read from `kotlin-compiler-embeddable`, but the CLI's `LanguageVersion` comes from `kotlin-analysis-api-surface` | MEDIUM | fix: read the range from `libs.kotlin.analysisApiSurface` (the exact artifact the CLI loads), if it loads in an isolated class loader; otherwise keep embeddable and say why in one sentence. Drop "one more dependency" from the Alternative if it no longer applies |
| P2-M3 | Four argument cases hard-code 2.2 and the test KGP default, coupled to the real range | MEDIUM | fix: use the injected-range overloads for the "follows the language version" and "keeps the API version" cases |
| P2-M4 | Missing tests: ranges equal (upper edge = last entry), `-api-version=X` form; Android/KMP and end-to-end | MEDIUM | fix: add a test that the BuildConfig range equals the CLI's accepted set if the plugin's test classpath can reach it cheaply, else state the manual check; add `-api-version=` case. Android/KMP: same two functions, say so in the PR; no new Android test (SDK absent). End to end stays the manual run, stated |
| P2-L1 | `defaultVersionPlusMinors` throws for X.0–X.2 | LOW | fix: derive the test versions without negative minors (or from the injected range) |
| P2-L2 | #4801 set the version on the `detektTest` task, not the compile task | LOW | fix wording |
| P2-L3 | `isVersionOption` prefix match is looser than named | LOW | fix: match exactly `-language-version`, `-api-version` and their `=` forms |
| P2-L4 | `kotlinCompiler` configuration consumable and resolvable | LOW | fix: resolvable-only (`resolvable(...)` / `isCanBeConsumed = false`) per the plugin build's conventions |
| P2-D | Probe D took tests from the build cache | process | rerun gates with `--rerun-tasks` or `-PenablePTS=false --rerun` for test tasks so results are not cached |

## Issue (fact-issue r2, reader-issue r2)

| # | Finding | Disposition |
| - | ------- | ----------- |
| I2-1 | Control snippet does not compile: `KotlinVersion` resolves to `kotlin.KotlinVersion` without the import | fix: full name `org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_5` or the import; re-run the snippet as written |
| I2-2 | "appears whenever ... differs" overstated; prediction clashes with the reverse case | fix: "So it can appear whenever the Kotlin Gradle plugin's default language version differs from the Kotlin that detekt is built on, in either direction." |
| I2-3 | First paragraph has no symptom; "current release" never named | fix: Expected Behavior stays setup+expectation (template), but Observed Behavior's first sentence gives the symptom and names 2.0.0-alpha.8 as the current release that shows it with KGP 2.4.21 |
| I2-4 | Destructuring aside confuses; "at any language version" overstated | fix: cut the destructuring sentences and the "I met this ..." anecdote |
| I2-5 | Message paraphrase says more than the message | fix: "The message says the errors affect the accuracy of reporting, and the green build gives no other sign of it." |
| I2-6 | "it" ambiguous (alpha.8); `debug = true` repeated; `--analysis-mode full`/`--jvm-target 25` incidental | fix all three |
| I2-7 | Three names for the same thing ("the Kotlin it is built on", "inside") | fix: one phrase, "the Kotlin that detekt is built on", throughout |
| I2-8 | What the fix does when the CLI does not accept the version | fix: half a sentence: "otherwise it passes nothing, as today" |

## Pull request (reader-pr r2)

| # | Finding | Disposition |
| - | ------- | ----------- |
| R2-1 | "of ... of ... from ... from" sentence | fix |
| R2-2 | Smart-cast example has no code and no message | fix: show the four-line function and the quoted error prefix |
| R2-3 | "clears both messages" ambiguous | fix |
| R2-4 | "same release" — of what; how 2.2 and 2.7 come out of `LanguageVersion` | fix: "the CLI published with this plugin"; say first supported to last entry |
| R2-5 | `effectiveApiVersion` "that applies" unclear; whether derived API version is range-checked | fix wording; state the rule |
| R2-6 | #4801 history sentence unparseable; the question to the maintainer buried | fix: history in two plain sentences; move the question into its own short paragraph ("Was leaving the version out on purpose? ...") |
| R2-7 | `toolVersion` caveat collides with "none fails" | resolved by P2-M1; remove the caveat |
| R2-8 | Test counts do not map | fix after P2-H1 and P2-M3: list groups so counts add up |
| R2-9 | Why the oracle sentence matters | fix: "so the test does not compare the constant with itself" |
| R2-10 | First example with this branch's CLI (built on 2.5) proves nothing; only the alpha.7 half does | fix: state which CLI each end-to-end run used |
| R2-11 | Cuts: third restatement in Behavior change, #7399 sentence, repeated "pass as before" | apply |
| R2-12 | "Fixes #<issue number>" placeholder | keep (filled at publication); note in the plan |

### triage-round3


Author decision of 2026-12-14: no further code rounds. Narrow the promise to the CLI that the plugin itself brings and
name the cases outside it. Text and comments only; the logic of the clone commit stays as in ac3491355e.

## Patch (control fact-patch)

| # | Finding | Disposition |
| - | ------- | ----------- |
| C-H1 | `toolVersion` does not prove which CLI runs: a dependency added to the `detekt` configuration or a set `detektClasspath` replaces the CLI while `toolVersion` keeps the plugin version | text: the promise holds "for the CLI that the plugin itself brings"; one short sentence names replacing the CLI through the `detekt` configuration or `detektClasspath` as outside it (such a build chose its tool). The `toolVersion` check stays as the guard for the common route. Same wording in the KDoc (`SharedTasks.kt`), the record Contract and the first paragraph/Behavior change |
| C-M1 | `kotlin.compilerVersion` may make the KGP default differ from the compiler's | text: name it in the same sentence as outside the promise; KDoc "the default of the Kotlin Gradle plugin" (no "which the compiler would use") |
| C-M2 | build script comment "cannot differ from the CLI's" too strong | comment: "reads the same artifact the CLI checks against; the CLI's own spec pins its list"; PR text the same |
| C-M3 | missing tests: config cache, end to end, Android/KMP, replaced CLI | no new tests (author decision). PR Verification states: configuration cache stored and reused for `detektMain` (manual), JvmSpec runs with the defaulted flags, Android/KMP share the two functions |
| C-L1 | explicit own `toolVersion` case duplicates the default test | keep; count stays honest in the text (drop the sums per reader) |
| C-L2 | only-language case changes the command line only | text: say it does not change the analysis |
| C-L3 | provider resolves twice; `toStdlibKotlinVersion` duplicated | keep (no code round); not mentioned |

## Issue (control fact-issue, reader-issue r3)

| # | Finding | Disposition |
| - | ------- | ----------- |
| CI-1 | "So the message can appear whenever..." is analysis and forecast | replace with the observed fact: alpha.8 prints no message for the first project only because it is built on Kotlin 2.5.0; its command line still has no `--language-version` |
| CI-2 | fix description incomplete (1 of 3 conditions) | replace with the offer: "I have a fix with tests ready (the plugin falls back to the Kotlin Gradle plugin's default when the compile task sets none) and can open a pull request." |
| CI-3 | "current release" ambiguous (pre-release) | "the latest release, 2.0.0-alpha.8" |
| CI-4 | second reproduction "prints the message above" inexact; say why `debug = true` (shows the command line has no `--language-version`) | fix |
| CI-5 | message-accuracy sentence repeats | fold into "and nothing else in the green build shows it" |
| CI-6 | "which is 2.4" | "built on Kotlin 2.4.10" |
| CI-7 | first reproduction relies on debug output without the step | add `detekt { debug = true }` as an optional step or say the opt-in error is shown with it |
| CI-8 | Environment repeats versions; settings block | keep template items (required by the template); keep settings block (reproduction must be complete) |

## Pull request (reader-pr r3)

| # | Finding | Disposition |
| - | ------- | ----------- |
| CR-1 | "no new failure" said three times | say it once in the first paragraph (with the narrowed scope) and once in Behavior change |
| CR-2 | No hint that a decision is asked | first paragraph ends with one sentence pointing at the question at the end |
| CR-3 | how the build "reads" the ends | half a sentence: by reflection on `LanguageVersion` (first supported, last entry) in an isolated class loader |
| CR-4 | #4801 history sentence | two plain sentences |
| CR-5 | "the API version above that default does not compile" step | say the compile task fails first, so detekt is never reached |
| CR-6 | which tests the oracle sentence describes | attach it to the default-version tests |
| CR-7 | `Uuid` with alpha.7 CLI still prints — reads as unfixed | say plainly: with the CLI of this plugin the message is gone; a build that pins an older CLI keeps today's behaviour by design |
| CR-8 | outside-range compile version expected outcome | state it ("passes unchanged, as today") |
| CR-9 | cut: code block restating bullets? sums | keep the code block (core of the change), drop the sums, keep which cases fail without the change |
| CR-10 | terms: "default version" vs "own version"; "same release/branch/build"; "baseline compilation"; "the same two functions" | one phrase each: "the Kotlin Gradle plugin's default", "the CLI of the same detekt release", "the baseline task of the main compilation", name the two functions |

### triage-codex


Author decision of 2026-12-14: one last code round. The plugin decides the versions from the values of the receiving
detekt task itself, not from the compile task. After it, no new review rounds; only the final fresh-agent check of the
PR text against the code (REVIEW-BRIEF "Steps before approval").

## Patch (Codex fact-patch, outputs in fact-patch.out.md)

| # | Finding | Severity | Disposition |
| - | ------- | -------- | ----------- |
| X-1 | Only one version set on the detekt task gives an invalid pair: task language 2.2 + convention API 2.3 from the compile task; task API 2.5 + default language 2.4 | HIGH | code: the API convention of each task follows that task's own effective language version (its `languageVersion` property, which includes a user override), with the compile task's explicit API first; the default language is not passed when the task's own `apiVersion` is set by the user. Tests for both directions, for the detekt task and the baseline task |
| X-2 | Free-argument guard reads the compile task's `freeCompilerArgs`, but the detekt task has its own list that is forwarded | HIGH | code: check the receiving task's own `freeCompilerArgs` (its convention already holds the compile task's). Tests: version in the task's own free args, for both tasks |
| X-3 | "No task starts to fail" too broad: findings can differ at the right version | HIGH (text) | text: "no task fails because the CLI rejects a version that the plugin adds"; say that analysis at the right version can change findings, which is the point |
| X-4 | History: #4801 added the `--language-version` assertion, #7399 the `--api-version` one, #7400 the conventions | HIGH (text) | text: correct it |
| X-5 | Helper tests still depend on the applied KGP; oracle is a proxy | HIGH (text) | text: verification says the expected default comes from the applied KGP version, which the fixture pins |
| X-6 | Range parity with the CLI untested (contiguity assumption) | MEDIUM | text: state the assumption (accepted entries are FIRST_SUPPORTED to the last entry, as today) and the manual check; no test (CLI not on the plugin test classpath) |
| X-7 | Command tests: assert exact raw tokens and generated flag count | MEDIUM | code (tests only): where the free-argument tests assert absence, also assert the raw tokens are present |
| X-8 | End-to-end and config-cache are manual | MEDIUM | keep manual; rerun the end-to-end set and the config-cache check after the change and state them |

## Issue (Codex fact-issue)

| # | Finding | Disposition |
| - | ------- | ----------- |
| XI-1 | Second reproduction with `debug = true` prints a different output; quote only the shared first line | fix |
| XI-2 | Fix offer still summarises the implementation | fix: only the offer, no parenthesis |
| XI-3 | Lead with alpha.8 + KGP 2.4.21 (the latest release) | fix: reorder; alpha.7 case second; state the explicit-version workaround once |
| XI-4 | Describe the flags as missing from the CLI command printed in debug output | fix |
| XI-5 | Drop the alpha.8 aside about the Uuid project | fix |
| XI-6 | Footer change | declined: the footer is fixed by ADR-0013 |

## Readers (Codex)

| # | Finding | Disposition |
| - | ------- | ----------- |
| XR-1 | "green build" ambiguous | fix: "the build still succeeds" |
| XR-2 | Opt-in error explained by API version, then language version | fix: say the API version follows the language version when none is passed |
| XR-3 | Repeated observation in second reproduction | fix |
| XR-4 | "the message" in #9293 | fix: name the one-line summary |
| XR-5 | Env repeats; footer | keep template items; keep footer |
| XR-6 | PR: `compilerVersion` sentence, `toolVersion` proxy, "Otherwise no version" misread, `effectiveApiVersion` same shape, repeated exception, look-alike argument form, Uuid run purpose | fix each; name the look-alike token used in the test |

### Final check of the pull request text (fresh agent on Opus)

| # | Finding | Severity | Disposition |
| - | ------- | -------- | ----------- |
| F-1 | Behavior change: the API version follows a language version set on the detekt task only when the compile task sets no API version | HIGH | fixed in the pull request text |
| F-2 | The same overstatement in the Solution, the KDoc and the commit message | MEDIUM | fixed in all three |
| F-3 | Flag order in the text is the reverse of the command line | LOW | fixed: `--api-version` first |
| F-4 | One of the 11 cases that cannot run on the base uses `cliLanguageVersions`, not `setKotlinVersionConventions` | LOW | fixed |
| F-5 | KDoc of `cliLanguageVersions` says more than the text (no-gap assumption) | LOW | fixed in the KDoc |
| F-6 | Behavior change item about an API version set on the detekt task hard to parse | LOW | fixed |
| F-7 | Commit message speaks of one assertion; the base had two | LOW | fixed |
