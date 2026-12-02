# Quick Task 261201-x4k: Parallelise the build-logic TestKit suite - Research

**Researched:** 2026-12-02
**Domain:** Gradle 9.9.3 TestKit (`GradleRunner`), JVM Test Suites, parallel test forks, Gradle daemon/dependency-cache sharing
**Confidence:** HIGH on the recommended design (every variant below was run against the real suite, 307 tests); MEDIUM on CI wall-time (measured on a 10-core Mac, not on a 4-vCPU runner)

## User Constraints (from the task, no CONTEXT.md)

- Set `maxParallelForks > 1` on `functionalTest` in `build-logic/build.gradle.kts` (a governed file).
- Keep every existing test meaningful: no test may pass vacuously because the plugin is now loaded differently.
- Measure the suite time before and after, locally.
- Update ADR-0010 and `docs/tooling.md` where the suite's execution is described; keep `scripts/ci/functional-test-inputs.sh` and its drift guard consistent; close the todo.
- `check` keeps running the suite locally (D-19). Do not touch any repository file during research (done: only this file was written; all experiments ran in `git archive` copies under the scratchpad).

## Summary

The "serial because of `includeBuild`" premise has two separate causes, and they have different fixes. (1) Every fixture build includes the real `build-logic` directory, so nested builds recompile and rewrite `build-logic/build` (observed: the mtime of `build-logic/build/libs/build-logic.jar` and `Courses_rootPlugin.class` moved to 17:02:33Z in the middle of the 16:52Z-17:07Z baseline run). (2) In a fresh TestKit home (always the case on CI) the nested included build resolves and downloads the whole build-logic plugin classpath again, and each fixture re-evaluates the included build.

`GradleRunner.withPluginClasspath(<files>)` works for the typed `libs` accessor on Gradle 9.9.3, contrary to the Phase 1 finding (`01-RESEARCH.md` line 109, "fails at apply time ... because the class identities differ"). 302 of the 307 tests pass with it unchanged. Five tests (3 in `CiMavenMirrorFunctionalTest`, 1 in `DaemonJvmCheckFunctionalTest`, 1 in `DiagramsFunctionalTest`) genuinely need the real build as an included build and must keep `includeBuild`. Those five must never write to the directory the injected-classpath forks read from, and must not run at the same time as one another.

**Primary recommendation:** hybrid fixture. Default mode: `withPluginClasspath` over a frozen snapshot jar of build-logic (plus its runtime dependency jars), built by a `Sync` task before the suite. Included-build mode, for the five tests that need it: `includeBuild` of the real directory, serialised across forks by a `FileChannel` lock. Give every fixture build `GRADLE_RO_DEP_CACHE` pointing at the outer Gradle user home's `caches` directory. Set `maxParallelForks = 4`. Measured on this machine, cold TestKit home: 505 s without the read-only cache and 254 s with it, versus a warm serial baseline of 718 s.

## Measurements (local, macOS, 10 cores, 32 GB, JDK 25.0.5.1, Gradle 9.9.3, all via `mise x -- ./gradlew :build-logic:functionalTest --rerun`)

"Cold" = `build-logic/build/tmp/functionalTest/work` (the TestKit home) deleted first, like a CI runner. `[VERIFIED: runs on this machine, logs in the session scratchpad]`

| Variant | Forks | TestKit home | Result | Wall time |
|---------|-------|--------------|--------|-----------|
| Baseline (current code: `includeBuild` of the real directory) | 1 | warm | 307 pass | 718 s |
| Baseline, first attempt without `mise x --` | 1 | warm | 16 env failures (shfmt, taplo, Node 24 vs `.nvmrc` 26) | 886 s, invalid |
| A: `includeBuild` of a private per-fork copy for every fixture | 4 | warm | 11 fail: `OutOfMemoryError` in the Kotlin compiler (4 forks compile build-logic at once) | 788 s, rejected |
| P: plain `withPluginClasspath()` (metadata) for every fixture | 4 | warm | 21 fail: 16 env + the 5 included-build tests | 301 s, incomplete |
| H: metadata `withPluginClasspath()` + private copy of build-logic for the 5 tests + lock | 4 | cold | 307 pass | 491 s |
| H2: snapshot-jar `withPluginClasspath` + real `includeBuild` under lock for the 5 tests | 4 / 2 / 1 | warm | 307 pass | 289 s / 270 s / 254 s |
| H2 | 4 | cold | 307 pass | 505 s |
| H2 | 1 | cold | 307 pass | 818 s |
| H2 + shared outer build cache for the included-build tests | 4 | cold | 307 pass | 485 s (no gain) |
| **H2 + `GRADLE_RO_DEP_CACHE` = outer Gradle user home `caches`** | **4** | **cold** | **307 pass** | **254 s** |
| H2 + `GRADLE_RO_DEP_CACHE` | 2 | cold | 307 pass | 303 s |

Reading the table:

- The cold cost is dominated by dependency downloads into the TestKit home (sum of class times 1148 s without the read-only cache, 540 s with it). The earlier "first H2 run, 289 s" was warm only because a previous broken run had already populated the TestKit home.
- Parallel forks help mostly when the cold cost is already removed; with the read-only cache, 4 forks beat 2 by 50 s and beat serial by about 2x cold (818 s to 254 s is mostly the cache, not the forks: cold serial with the cache was not measured).
- Peak total `java` RSS rose by about 1.8 GB over the idle machine (6.0 GB vs 4.2 GB, sampled every 20 s) with 4 forks; a fork is one TestKit daemon of about 630 MB plus a test worker of about 170 MB. `[VERIFIED: ps sampling]`. A 16 GB runner is comfortable; an 8 GB private-repo runner is plausible but unmeasured.
- Gradle assigns test classes to forks round-robin up front, so a slow class (`CiMavenMirrorFunctionalTest`, 139 s cold with the cache, because its fixture compiles the included build-logic) delays every class queued behind it in that fork. Balance is not controllable from the build; do not spend effort on it.

## Architectural Responsibility Map

| Capability | Primary Tier | Secondary Tier | Rationale |
|------------|-------------|----------------|-----------|
| Plugin-under-test classpath (snapshot jar, dependency jars, caches path) | Gradle build script (`build-logic/build.gradle.kts`) | - | Only the build knows the task outputs; it hands them to the test JVM as `-D` arguments |
| Fixture mode (injected vs included), env, exclusive lock | Test code (`GradleFixture.kt`) | - | One place builds every `GradleRunner` |
| Which tests need the real included build | Individual test classes | - | A test opts in with one constructor argument |
| Rule that CI skips the suite when no input changed | `scripts/ci/functional-test-inputs.sh` | `scripts/ci/test-functional-test-inputs.sh` drift guard | Unchanged: the inputs are the same files |

## Standard Stack

No new libraries, plugins or tools. Everything below is Gradle core API already on the classpath.

| API | Version | Purpose |
|-----|---------|---------|
| `GradleRunner.withPluginClasspath(Iterable<File>)` | TestKit of Gradle 9.9.3 | Inject a chosen classpath instead of the generated metadata |
| `Sync` task + `Jar` task output | Gradle 9.9.3 | Freeze build-logic's own classes in a jar that no nested build writes to |
| `CommandLineArgumentProvider` with `@Classpath` input | Gradle 9.9.3 | Pass the resolved classpath to the test JVM at execution time, cache-key aware |
| `GRADLE_RO_DEP_CACHE` environment variable | Gradle read-only dependency cache | Let TestKit homes read dependencies the outer build already downloaded |
| `java.nio.channels.FileChannel.lock()` | JDK 25 | Cross-process mutex between forks |

**Package Legitimacy Audit:** no external package is installed by this task. Packages removed (SLOP): none. Flagged (SUS): none.

`[CITED: docs.gradle.org/current/userguide/test_kit.html]`: "Automatic classpath injection only works when the plugin-under-test is applied in the test build using the `plugins {}` DSL" (the fixtures do); it breaks for plugins that use `compileOnly` on another plugin's API (build-logic uses `implementation`, see `build-logic/build.gradle.kts`); TestKit runs get their own daemons and, by default, a TestKit home of their own that does not read `~/.gradle/gradle.properties`.

## Architecture Patterns

### Data flow

```
./gradlew :build-logic:functionalTest
  |- :build-logic:jar -> build/libs/build-logic.jar          (outer build, once)
  |- :build-logic:syncPluginUnderTest -> build/plugin-under-test/build-logic.jar   (frozen copy)
  `- functionalTest (4 forks, one JVM each)
       |- -DpluginClasspath = frozen jar : runtime dependency jars/dirs   (from the outer Gradle home)
       |- -DouterGradleCaches = <outer Gradle user home>/caches
       `- every GradleFixture run -> GradleRunner (shared TestKit home build/tmp/functionalTest/work/.gradle-test-kit)
            |- default mode : withPluginClasspath(frozen jar ...), env GRADLE_RO_DEP_CACHE=<outer caches>
            `- included mode: settings has pluginManagement { includeBuild(<real build-logic>) }, run under a file lock
```

### Pattern 1: frozen plugin classpath (prototype, all 307 tests green)

```kotlin
// build-logic/build.gradle.kts (governed). Tested verbatim in the H2 and R prototypes.
class PluginClasspath(@get:Classpath val classpath: FileCollection) : CommandLineArgumentProvider {
    override fun asArguments() = listOf("-DpluginClasspath=" + classpath.files.joinToString(File.pathSeparator))
}

val snapshotDir = layout.buildDirectory.dir("plugin-under-test")
val snapshotJar = snapshotDir.map { it.file("build-logic.jar") }
val pluginDependencies: FileCollection = sourceSets["main"].runtimeClasspath - sourceSets["main"].output
val syncPluginUnderTest =
    tasks.register<Sync>("syncPluginUnderTest") {
        from(tasks.named("jar"))
        into(snapshotDir)
    }

// inside targets.configureEach { testTask.configure { ... } }, replacing `maxParallelForks = 1`:
maxParallelForks = 4
dependsOn(syncPluginUnderTest)
jvmArgumentProviders += PluginClasspath(files(snapshotJar, pluginDependencies))
systemProperty("outerGradleCaches", gradle.gradleUserHomeDir.resolve("caches").absolutePath)
// keep the existing buildLogic, repoRoot and catalog properties and every existing inputs declaration
```

`pluginDependencies` includes the Gradle-generated typed-accessor classes directory (`.../9.9.3/dependencies-accessors/<hash>/classes`), which is how `the<org.gradle.accessors.dm.LibrariesForLibs>()` in `courses.root` and `courses.test-suites` resolves under injection. `[VERIFIED: x4k-H2/build-logic/build/pluginUnderTestMetadata/plugin-under-test-metadata.properties, quoted: "9.9.3/dependencies-accessors/c22d577361028205651fa2afa8d8b004b0b107c1/classes"]`

### Pattern 2: the fixture (GradleFixture.kt, not governed)

```kotlin
class GradleFixture(val projectDir: Path, private val includeBuildLogic: Boolean = false) {
    fun run(vararg args: String, path: String? = null): BuildResult = exclusively { runner(args, path).build() }

    fun runAndFail(vararg args: String, path: String? = null): BuildResult =
        exclusively { runner(args, path).buildAndFail() }

    private fun <T> exclusively(action: () -> T): T =
        if (includeBuildLogic) {
            FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE).use { channel ->
                channel.lock().use { action() }
            }
        } else action()

    private fun runner(args: Array<out String>, path: String?): GradleRunner =
        GradleRunner.create()
            .withProjectDir(projectDir.toFile())
            .apply {
                if (!includeBuildLogic) {
                    withPluginClasspath(requiredProperty("pluginClasspath").split(File.pathSeparator).map(::File))
                }
            }
            .withArguments(args.toList() + listOf("--configuration-cache", "--isolated-projects", "--stacktrace", "--console=plain"))
            .withEnvironment(
                System.getenv() + ("GRADLE_RO_DEP_CACHE" to requiredProperty("outerGradleCaches")) +
                    (path?.let { mapOf("PATH" to it) } ?: emptyMap()),
            )
    // writeSettings(): emit `pluginManagement { includeBuild("<buildLogic>") }` only when includeBuildLogic
}
```

Requirements for the lock file (a prototype defect to fix): the prototype put it in `java.io.tmpdir`, which in a Gradle test worker is the machine temp directory (observed: `/var/folders/.../T/included-build-logic.lock`), not the worker directory. Put it inside the directory it guards, for example `<buildLogic>/build/tmp/functionalTest/included-build.lock`, creating parent directories first. `governance(projectDir, includeBuildLogic)` needs the same parameter.

The five included-mode tests (each constructs its fixture with `includeBuildLogic = true`):

| Test | Why it cannot use injection | Evidence |
|------|-----------------------------|----------|
| `CiMavenMirrorFunctionalTest` (3 tests that assert the `build-logic` key; the 4th, config-cache reuse, may stay in the same class-level mode) | Asserts the repositories of the real included `build-logic` build (`BUILD_LOGIC = "build-logic"`) | Failure under injection: `Map should contain key build-logic` |
| `DaemonJvmCheckFunctionalTest` `different majors fail and name the regeneration command` | The fixture daemon runs on JDK 21 (`toolchainVersion=21`); injected classes are compiled for 25 | `UnsupportedClassVersionError: Courses_settingsPlugin has been compiled by a more recent version of the Java Runtime (class file version 69.0), this version of the Java Runtime only recognizes class file versions up to 65.0` |
| `DiagramsFunctionalTest` `check depends on checkDiagrams` | `courses.root.gradle.kts` line 279: `tasks.named("check") { dependsOn(gradle.includedBuild("build-logic").task(":check")) }` | Failure under injection: `Included build 'build-logic' not found in build ':'` |

The two JDK-dependent tests are the reason the lock must stay: a JDK 21 nested run recompiles the real build-logic for 21, and the next included-mode run recompiles it back.

### Anti-Patterns to Avoid

- **`includeBuild` of a per-fork copy for every fixture (variant A):** every fork compiles build-logic; with 4 forks the shared Kotlin daemon ran out of heap (`java.lang.OutOfMemoryError: GC overhead limit exceeded` in `:build-logic:compileKotlin` and `:lib:compileIntegrationTestKotlin`) and the suite was no faster (788 s).
- **Plain `withPluginClasspath()` (generated metadata) next to included-mode tests:** the metadata lists the live `build-logic/build/classes/kotlin/main` directories, which the included-mode nested builds rewrite. Race between forks. Use the frozen jar.
- **Per-fork TestKit directories:** each would start cold and download the same artifacts again. The shared TestKit home is multi-process safe and is what makes forks 2..4 cheap.
- **JUnit in-JVM parallel execution instead of forks:** not evaluated; it would put concurrent `GradleRunner` use, `@TempDir` lifecycle and env handling in one JVM for no measured benefit. Rejected without a trial.

## Don't Hand-Roll

| Problem | Don't build | Use instead | Why |
|---------|-------------|-------------|-----|
| Sharing downloaded dependencies between the outer build and TestKit homes | A copied or symlinked `modules-2` | `GRADLE_RO_DEP_CACHE` | Gradle's own read-only cache; never written to; halves the cold suite |
| Cross-fork mutual exclusion | A sentinel file with polling | `FileChannel.lock()` | OS-level, released on crash |
| Getting a lazily resolved classpath into the test JVM | `systemProperty(name, provider)` | `CommandLineArgumentProvider` with `@Classpath` | The Test task does not unwrap a `Provider` property value (see Pitfall 2) |

## Common Pitfalls

### Pitfall 1: nested included builds rewrite the build directory that injected forks read
**What goes wrong:** the plugin classes change under a running fork. **Why:** `includeBuild` fixtures run build-logic tasks in `build-logic/build` (mtime evidence above). **How to avoid:** frozen jar for injected mode; lock for included mode. **Warning signs:** sporadic `NoClassDefFoundError` or `ClassFormatError` in fixture output.

### Pitfall 2: a `Provider` as a test system property is stringified
**What goes wrong:** the prototype passed `systemProperty("pluginClasspath", provider { ... })`; the JVM saw `fixed(class java.lang.String, ...)`, and 299 of 307 tests failed with `Plugin [id: 'courses.settings'] was not found in any of the following sources`. **How to avoid:** `jvmArgumentProviders += PluginClasspath(...)`. Also never read `.files` of `runtimeClasspath` at configuration time: `Resolution of the configuration ':build-logic:runtimeClasspath' was attempted without an exclusive lock. This is unsafe and not allowed.`
**Side finding for the vacuity requirement:** in that broken state the 8 tests that still passed were the 5 included-mode tests and 3 non-Gradle ones; no `runAndFail` test passed vacuously, because they assert specific message text. Still add the guard below.

### Pitfall 3: concurrent cold downloads
Four forks start cold together and ask Maven Central for the same artifacts (HTTP 429 risk, ADR-0016). `GRADLE_RO_DEP_CACHE` removes most requests; `scripts/ci/retry-on-rate-limit.sh` still wraps the Gradle step.

### Pitfall 4: drift guard and lint rules
- `scripts/ci/test-functional-test-inputs.sh` extracts every `"../X"` literal from `build-logic/build.gradle.kts` and `settings.gradle.kts` and every `copyFromRepo("X")` literal from the fixtures; each must be in `INPUTS` of `functional-test-inputs.sh`. The snippets above add neither, so the list does not change. `[VERIFIED: scripts/ci/test-functional-test-inputs.sh lines 298 and 305]`
- `checkBuildScripts` bans, in `*.gradle.kts`, version literals, `tasks.withType<X> {`, `tasks.create/getByName`, `afterEvaluate` and similar (`BuildScriptLintCheck.kt` lines 120-131). The snippets use `tasks.register` and `tasks.named`. `build-logic/src/functionalTest/**` is excluded from that scan.
- Kotlin: `allWarningsAsErrors`, KDoc on every public member, ktfmt width 120, test class names end in `FunctionalTest` (Konsist), block-bodied test functions.

### Pitfall 5: a stale phase-1 acceptance guard
`.planning/phases/01-repository-build-ci-foundation/01-02-PLAN.md` line 184 required `grep -c 'withPluginClasspath' GradleFixture.kt` to print 0. No live check, script or architecture rule greps for it (searched the repo outside `.planning`); it is historical. The new KDoc of `GradleFixture` must replace the "typed `libs` accessor ... fails to resolve with an injected classpath" claim, which is no longer true.

## Keeping every test meaningful (vacuity)

1. Add to `GradleFixture.runAndFail` a check that the output contains none of the plugin-load failure signatures: `was not found in any of the following sources`, `Extension of type 'LibrariesForLibs' does not exist`, `UnsupportedClassVersionError`, `NoClassDefFoundError`. A fixture that cannot load the conventions then fails loudly instead of satisfying a weak `shouldContain`. (No existing test expects any of these.)
2. Add one canary test to `ConventionsFunctionalTest`: a default-mode fixture runs `help --task verifyNodeVersion` (a task registered by `courses.root`) and the output names the task; this proves the injected classpath is the current build-logic, not an empty one.
3. Mutation check by the executor, once, then revert: break one convention in `build-logic/src/main` (for example change the `.java-version must hold a numeric JDK major version` message) and confirm `ConventionsFunctionalTest` fails in default mode; also confirm `syncPluginUnderTest` re-ran (the snapshot must not be stale).
4. Compare the per-test pass list before and after: 307 tests, 0 skipped in every prototype run (`tests=307 skipped=0`); the plan's verification should assert the same count so a silently dropped class is noticed.

## Environment Availability

| Dependency | Required By | Available | Version | Fallback |
|------------|------------|-----------|---------|----------|
| JDK | build and fixtures | yes | Temurin 25.0.5.1 | - |
| `mise` shims (`node`, `shfmt`, `taplo`) | Formatting, QualityGates, LineWidth and ExecutableOnPath fixtures | yes, only through `mise x --` | node 26.13.1, shfmt 3.14.1, taplo 0.10.0 | none: run the suite as `mise x -- ./gradlew ...` locally, otherwise 16 tests fail for environment reasons (`shfmt is not available on PATH`, `Node.js 24 is active, but .nvmrc requires 26`) |
| GitHub `ubuntu-latest` | CI | public repo: 4 vCPU, 16 GB; private: 2 vCPU, 8 GB | - | `[CITED: docs.github.com/en/actions/reference/runners/github-hosted-runners]` |

## Files the plan must touch

| File | Governed? | Change |
|------|-----------|--------|
| `build-logic/build.gradle.kts` | yes (`.claude/settings.json` line 53) | Pattern 1; drop "so they must not run concurrently with one another" from the comment above `testing {` and say why forks are safe now |
| `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt` | no | Pattern 2; rewrite the class KDoc (lines 10-17) |
| `CiMavenMirrorFunctionalTest.kt`, `governance/DaemonJvmCheckFunctionalTest.kt`, `DiagramsFunctionalTest.kt` | no | opt the five tests into included mode |
| `ConventionsFunctionalTest.kt` | no | canary test |
| `docs/adr/0010-test-levels-as-jvm-test-suites.md` | no | line 62 "it runs its fixtures one at a time" and the "serial TestKit suite" sentence near line 188; add a dated amendment (same style as the 2026-12-01 one) with the numbers; `AdrCheck` validates the file |
| `docs/tooling.md` lines 82-84 | no | one sentence that the suite runs in 4 forks |
| `.github/workflows/ci.yml` lines 186-189 | no (not in the governed list) | comment says "runs its fixtures one at a time because each includes the real build-logic" and "about 14 minutes": reword with the new time |
| `scripts/ci/functional-test-inputs.sh` header, group 1 | yes (`scripts/ci/**`, line 91) | wording only: "The fixtures include the real build-logic as an included build" becomes "the fixtures load build-logic from its jar, and five include it". `INPUTS` unchanged: same repository files are read |
| `.planning/todos/pending/2026-11-30-parallelise-build-logic-testkit-suite.md` | no | close through the GSD todo verb |

Do not edit `courses.root.gradle.kts` (governed): the `gradle.includedBuild("build-logic")` coupling is the reason one test keeps included mode, and changing a production convention for a test is the wrong direction.

## Validation Architecture

| Property | Value |
|----------|-------|
| Framework | JUnit 6 via the `functionalTest` JVM test suite, TestKit, Kotest assertions |
| Quick run | `mise x -- ./gradlew :build-logic:functionalTest --tests '*ConventionsFunctionalTest' --tests '*CiMavenMirrorFunctionalTest' --tests '*DaemonJvmCheckFunctionalTest' --tests '*DiagramsFunctionalTest' --console=plain` |
| Full suite | `mise x -- ./gradlew :build-logic:functionalTest --rerun --console=plain` (expect `307 tests`, plus the canary) |
| Cold measurement | delete `build-logic/build/tmp/functionalTest/work` first; do not run `gradlew --stop` (it stops the author's other daemons) |
| Full gate | the `verify-touched-modules` skill: `:build-logic:check` (detekt, Dokka, Spotless, ktfmt), architecture suite, Qodana |

Wave 0 gaps: none (the suite exists). The only new test is the canary.

## Security Domain

ASVS applies lightly: no auth, session, crypto or user input. V14 configuration: the read-only dependency cache only widens what TestKit homes read from the outer Gradle home (never writes); the lock file and the snapshot jar live under `build-logic/build`, which is ignored by git. No new network endpoints, secrets or packages.

## Assumptions Log

| # | Claim | Section | Risk if Wrong |
|---|-------|---------|---------------|
| A1 | Why injected classpath now resolves `LibrariesForLibs` (the accessors directory is on the injected classpath) | Pattern 1 | Low: it is empirically proven by 302+ passing tests; only the explanation is assumed |
| A2 | `maxParallelForks = 4` is safe and fastest on a 4-vCPU runner | Summary | Medium: measured only on 10 cores; fallback is 3 or 2 (cold 2 forks: 303 s vs 254 s here) |
| A3 | On CI the outer `~/.gradle/caches/modules-2` already holds the build-logic plugin dependencies, so `GRADLE_RO_DEP_CACHE` helps there as it does locally | Measurements | Medium: the job runs `:build-logic:functionalTest` only, so fixture-only artifacts (ktfmt, detekt-cli) may still download; measure the first CI run |
| A4 | Removing `gradlePlugin { testSourceSets(...) }` would be safe once nothing uses `pluginUnderTestMetadata` | not recommended | Not tried: leave it |
| A5 | The CI wall time of the old suite is about 14 minutes (ADR-0010 amendment of 2026-12-01) | Summary | Low |

## Open Questions

1. **What is the CI wall time?** Locally 718 s warm serial before and 254 s cold with 4 forks after; the plan can only confirm the 4-vCPU figure on the first pull request that triggers the job. Record it in the ADR amendment as "measured on CI" only after that run; until then state the local numbers and name the machine.
2. **Should `maxParallelForks` follow `availableProcessors()`?** `courses.kotlin-library.gradle.kts` line 45 uses `availableProcessors() / 2`. Recommendation: fixed 4 here, because each fork spends most of its time waiting for a daemon, not computing; lower it to 3 if the first CI run shows memory pressure.

## Sources

### Primary (HIGH)
- Context7 `/websites/gradle_current_userguide`, "TestKit": `withPluginClasspath` limits, TestKit home and daemons.
- Repository files read this session: `build-logic/build.gradle.kts`, `build-logic/settings.gradle.kts`, `GradleFixture.kt`, `courses.root.gradle.kts`, `scripts/ci/functional-test-inputs.sh`, `scripts/ci/test-functional-test-inputs.sh`, `.github/workflows/ci.yml`, ADR-0010, `docs/tooling.md`, `.claude/settings.json`.
- Experiments: baseline and seven prototype variants listed in the table, all on `git archive HEAD` copies.

### Secondary (MEDIUM)
- docs.github.com hosted runner specifications.
- `.planning/phases/01-repository-build-ci-foundation/01-RESEARCH.md` lines 109, 668, 698 (prior finding that is now outdated on Gradle 9.9.3).

## Metadata

**Confidence breakdown:**
- Standard stack: HIGH (core Gradle API only)
- Architecture: HIGH (prototype H2/R passed all 307 tests in 5 runs)
- Pitfalls: HIGH (each reproduced)
- CI timing: MEDIUM

**Research date:** 2026-12-02
**Valid until:** until the Gradle wrapper moves past 9.9.x or TestKit changes
