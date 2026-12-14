---
phase: quick-261213-wqa
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt
  - build-logic/build.gradle.kts
  - docs/tooling.md
  - docs/upstream/0017-detekt-precompiled-script-plugins.md
  - .planning/todos/pending/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md
  - .planning/todos/completed/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md
autonomous: true
requirements: [TEST-13, INFRA-12, UPS-01, UPS-02]

estimate:
  # estimate-calibration: factor 1, 0 samples, confidence low. Three build-logic commits, each followed by the
  # verify-touched-modules checks for a build-logic change (:build-logic:check with the TestKit lanes, then the
  # regression-gate build); the executor reads their results by grep, not whole logs. Task 3 is the heaviest: the
  # build-logic split, the verbatim gate copy with its equality test, UP-0017, docs and the todo.
  tokens: 110000
  raw_tokens: 110000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "A `--rerun` of every type-resolved detekt task of every module and of `:command-service:detektStaleSuppressionMain` prints no `compiler errors found during analysis` line (12 such lines at HEAD e5679ce4), with no new detekt finding"
    - "Each module compilation is analysed by detekt at the Kotlin language and API version its compiler uses, derived from the compile task and the Kotlin Gradle plugin default, with no version literal"
    - "A detekt task whose analysis reports compiler errors fails with a message that names the task and the count, in the modules (proven by a TestKit test) and in build-logic's gated tasks (proven end to end once by a probe)"
    - "build-logic's own gate is the convention's gate code verbatim: a functional test that runs in every `:build-logic:check` fails when the region `DetektCompilerErrorGate` of `build-logic/build.gradle.kts` differs from the one in `DetektCompilerErrorGate.kt` or when the script stops attaching it, and `build.gradle.kts` is an input of the functional-test tasks so a script-only change reruns the test"
    - "The gate counts only the output of its own task: a detekt task with no compiler error stays green while another detekt task prints the header at the same time"
    - "The eight precompiled script plugins of build-logic keep type-resolved analysis in `detektPrecompiledScripts`, the only detekt task the gate leaves out; UP-0017 records it as its workaround with an `UPSTREAM: UP-0017` marker, and `checkUpstreamRecords` passes"
    - "docs/tooling.md explains the language alignment, the destructuring bridge flag with its removal trigger, the gate and the build-logic split; the todo sits under `.planning/todos/completed/` with an outcome"
    - "The regression-gate build, both architecture suites, spotlessCheck, `scripts/lint.sh` and `scripts/qodana.sh` pass on the final commit without a suppression, baseline or skipped step"
  artifacts:
    - path: "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
      provides: "Language and API version alignment, the destructuring bridge flag and the gate wiring on every Detekt task of a module"
      contains: "KotlinVersion.DEFAULT"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt"
      provides: "The gate: a thread-filtered output listener per task that fails the task on detekt's compiler-error header"
      contains: "VerificationException"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt"
      provides: "The TestKit proof that a compiler error in detekt's analysis fails the task, and the check that build-logic's copy of the gate equals the convention's"
      contains: "region DetektCompilerErrorGate"
    - path: "build-logic/build.gradle.kts"
      provides: "detektMain on the .kt sources, detektPrecompiledScripts for the scripts, the verbatim gate copy attached to the compilation tasks, build.gradle.kts as a functional-test input"
      contains: "detektPrecompiledScripts"
    - path: "docs/upstream/0017-detekt-precompiled-script-plugins.md"
      provides: "UP-0017 with workaround true and the new task as its workaround"
      contains: "workaround: true"
    - path: ".planning/todos/completed/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md"
      provides: "The closed todo with its outcome"
      contains: "status: completed"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt"
      via: "tasks.withType<Detekt>().configureEach calls DetektCompilerErrorGate.attachTo: one gate per task, its start action in doFirst and its verify action in doLast"
    - from: "build-logic/build.gradle.kts"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt"
      via: "the region DetektCompilerErrorGate copied verbatim; QualityGatesFunctionalTest compares the two regions and requires the script to call attachTo, on every :build-logic:check"
    - from: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt"
      to: "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
      via: "standard fixture :lib applies courses.kotlin-library; :lib:detektMain analyses a detekt-only source with an unresolved type"
    - from: "build-logic/build.gradle.kts"
      to: "docs/upstream/0017-detekt-precompiled-script-plugins.md"
      via: "UPSTREAM: UP-0017 marker above detektPrecompiledScripts, checked by checkUpstreamRecords"
---

<objective>
Do the todo `.planning/todos/pending/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md`: fix
the cause of the compiler errors that detekt reports while it analyses this repository, in build-logic and without
suppressions, make the build fail when detekt reports compiler errors during analysis, and close the todo with an
outcome. Nothing is published upstream.

The six errors of `:contracts-kernel:detektTest` are not a classpath gap, as the todo guessed. detekt 2.0.0-alpha.7
analyses with its own Kotlin 2.4.10 compiler, and because the modules set no language version, it analyses at language
and API version 2.4 while the compiler uses 2.5. Since #121 (Kotlin 2.5.0) the code uses the destructuring syntax that
Kotlin 2.5 made stable, and two Uuid factories that need an opt-in below API version 2.5. The same cause hits 11 module
tasks and one stale-suppression task (181 errors: 178 destructuring, 3 opt-in). A second, known cause hits `:build-logic:detektMain` (597 errors, all
in the precompiled script plugins): detekt has no Gradle script definition (UP-0017).

Purpose: detekt's type-resolved rules see the code as the compiler sees it again, and a new gap of this kind fails the
build instead of passing with one printed line.

Output: the alignment and a bridge flag in `courses.kotlin-library`; the gate `DetektCompilerErrorGate` with its TestKit
proof; build-logic's detekt split into gated `.kt` analysis and an ungated `detektPrecompiledScripts` task recorded in
UP-0017; docs/tooling.md; the closed todo.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md
@.claude/skills/verify-touched-modules/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md

## Measured at planning time (HEAD e5679ce4, 2026-12-13)

Versions: detekt 2.0.0-alpha.7 and Kotlin 2.5.0 in `gradle/libs.versions.toml`, Gradle 9.9.3. The detekt Gradle plugin
2.0.0-alpha.7 states Kotlin 2.4.10 as its implementation version, and `detekt-cli` 2.0.0-alpha.7 depends on
`kotlin-compiler` 2.4.10. The plugin passes `--language-version` and `--api-version` only when the compile task sets
them (`DetektJvmCompilations.kt` maps `compilerOptions.languageVersion` and `apiVersion` as conventions). The modules set
none, so the command lines of their tasks carry neither flag; build-logic gets `2.2` from `kotlin-dsl`.

The six errors of `:contracts-kernel:detektTest` (detekt `debug` through an init script; all are `the feature "name
based destructuring" is experimental and should be enabled explicitly`): `CourseNameTest.kt` 277:24 and 292:24
(`[capital, lower]`, `[text, normalized]` lambda parameters), `TypeIdVectorsTest.kt` 35:14 and 35:26
(`(val prefix, val uuid) = ...`), `Version7UuidGeneratorTest.kt` 26:13 and 77:13 (`val [uuid, window] = ...`). The task's
classpath holds main, testFixtures, kotest and the rest, so no classpath entry is missing.

Every type-resolved detekt task (`detekt<Compilation>` of every project and of build-logic, plus the 42
`detektStaleSuppression*` tasks), each run with `--rerun`: 27 have sources, 14 are clean, 13 print the message.

| Task | Errors | Kind |
|------|--------|------|
| `:build-logic:detektMain` | 597 | unresolved references in the eight `courses.*.gradle.kts` plugins (UP-0017) |
| `:command-service:detektTest` | 48 | name-based destructuring |
| `:code-rules:detektArchitectureTest` | 35 | name-based destructuring |
| `:command-service:detektIntegrationTest` | 31 | name-based destructuring |
| `:architecture-rules:detektMain` | 26 | name-based destructuring |
| `:architecture-rules:detektArchitectureTest` | 20 | 17 destructuring; 3 opt-in (`Uuid.generateV4`, `Uuid.generateV7` in `identifierprobes`) |
| `:contracts-kernel:detektTest` | 6 | name-based destructuring |
| `:code-rules:detektTest` | 4 | name-based destructuring |
| `:command-service:detektTestFixtures` | 3 | name-based destructuring |
| `:command-service:detektComponentTest`, `:command-service:detektMain`, `:contracts-kernel:detektMain` | 2 each | name-based destructuring |
| `:command-service:detektStaleSuppressionMain` | 2 | name-based destructuring in a variant copy of `DecisionRecordPublisher.kt` |

Clean: `:architecture-rules:detektTest`, `:build-logic:detektFunctionalTest`, `:code-rules:detektMain`,
`:contracts-commands:detektMain`, `:contracts-events:detektMain`, `:contracts-kernel:detektTestFixtures`,
`:doctor:detektMain`, `:serialization-jackson:detektMain`, `:serialization-jackson:detektTest`,
`:test-support:detektMain`, `:test-support:detektComponentTest`, `:test-support:detektIntegrationTest`,
`:contracts-events:detektStaleSuppressionMain`, `:doctor:detektStaleSuppressionMain`. Every other task is NO-SOURCE,
`:build-logic:detektTest` included.

Experiments, each over all module tasks and the stale task, through init scripts:
- Language and API version 2.5 alone: the three opt-in errors go, the 178 destructuring errors stay.
- Language and API version 2.5 plus `-Xname-based-destructuring=only-syntax` in detekt's compiler arguments: no error
  in any task, build successful, no new finding. Kotlin 2.5 made the `only-syntax` mode stable and its default.
- detekt 2.0.0-alpha.8 (Maven Central, published 2026-12-11, built on Kotlin 2.5.0 and the official Analysis API
  artifacts) in a scratch worktree: every module message gone, no new finding, and `:build-logic:detektMain` still
  prints 597. It is not adopted here: it sits inside Renovate's seven-day cooldown until 2026-12-18, and docs/tooling.md
  allows a release inside the cooldown only as an exception that the author approves; a detekt version change also
  carries the ADR-0018 amendment with its corpus re-run.
- build-logic's `detektMain` limited to the `.kt` files of `src/main/kotlin`: no error. An init script that, from
  `gradle.lifecycle.afterProject`, sets that task's source back to the whole `src/main/kotlin` of the project whose
  directory is named `build-logic` brings the 597 back, so a probe can reach the included build.

Failing on compiler errors:
- detekt has no option for it in 2.0.0-alpha.7, 2.0.0-alpha.8 or main. `DetektMessageCollector.printIssuesCountIfAny`
  only prints the header `There were <N> compiler errors found during analysis. This affects accuracy of reporting.`
  through `settings.info`, and `Lifecycle.validateClasspath` does not change the result. No CLI option (`CliArgs.kt`)
  and no Gradle task property touches it, and the reports do not contain the errors.
- The Gradle task runs detekt in process (`DefaultCliInvoker` passes `System.out`), unless the Gradle property
  `detekt.use.worker.api` is `true`; this repository does not set it.
- A listener added with `task.logging.addStandardOutputListener` receives the output of every task that runs at the
  same time: in a parallel probe a task without errors captured the headers of two other tasks. Filtered to calls on
  the thread that runs the task's actions, each of nine parallel detekt tasks captured exactly its own header, in two
  runs. The API shows no deprecation warning on Gradle 9.9.3.
- Configuration cache: a `java.lang.StringBuffer` captured at configuration time fails serialization ("ObjectOutputStream.putFields
  is not supported"). The Gradle documentation (configuration cache requirements, "Sharing mutable objects") states that
  a user-defined object referenced from two places of one task keeps its identity after deserialization.

The validated rerun command (task selectors reach every project of the main build, not the included build-logic):
`mise x -- ./gradlew detektMain --rerun detektTest --rerun detektTestFixtures --rerun detektComponentTest --rerun detektIntegrationTest --rerun detektArchitectureTest --rerun detektStaleSuppressionMain --rerun --console=plain`
ran 25 detekt tasks at HEAD in 13 s and printed the header 12 times. Once, a daemon that had served several of these
builds with changing init scripts stopped with "the JVM garbage collector is thrashing"; the same command in a fresh
daemon passed.
</context>

<tasks>

<task type="auto">
  <name>Task 1: Analyse every module compilation at the Kotlin language and API version its compiler uses</name>
  <files>build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts, docs/tooling.md</files>
  <read_first>
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts (whole file; the compilations block at lines 83 to 151 and the stale-suppression registration at lines 114 to 139, which takes its options from the type-resolved task)
    - docs/tooling.md lines 118 to 149 (the detekt paragraphs)
    - .claude/skills/verify-touched-modules/SKILL.md
  </read_first>
  <action>
The cause (see the measurements in the context): the detekt plugin passes a language and API version only when the
compile task sets one, so detekt's own Kotlin 2.4.10 analyses the modules at 2.4 while the compiler uses 2.5.

In `courses.kotlin-library.gradle.kts`, inside `kotlin.target.compilations.configureEach`, configure `typeResolvedDetekt`
right after it is looked up (lazily, through providers; nothing resolved at configuration time):

1. `languageVersion`: the compile task's language version (`compilation.compileTaskProvider`, its
   `compilerOptions.languageVersion`), or `KotlinVersion.DEFAULT` of the Kotlin Gradle plugin when the build sets none,
   mapped to its `version` text. Import `org.jetbrains.kotlin.gradle.dsl.KotlinVersion`; `DEFAULT` is a public
   `@JvmStatic` companion property in KGP 2.5.0 (checked with javap).
2. `apiVersion`: the compile task's API version, or else the effective language version of step 1, as the compiler
   defaults it. Falling back to `DEFAULT` here would hand detekt an API version above an explicit lower language
   version, which the compiler rejects.
3. `freeCompilerArgs`: the compile task's `compilerOptions.freeCompilerArgs` followed by
   `-Xname-based-destructuring=only-syntax`. Set it by name with `setProperty`, as the file already does for the
   stale-suppression task, because detekt marks the property `@Incubating` and Qodana's UnstableApiUsage gate allows no
   suppression. The flag reaches detekt only; the compiler stays free of experimental flags (#121). It is a bridge:
   detekt 2.0.0-alpha.7 analyses with Kotlin 2.4.10, where name-based destructuring is experimental, and Kotlin 2.5
   made the `only-syntax` mode stable and its default, which is the mode the code relies on.

Write no version literal: `checkBuildScripts` fails on one, and the version must follow the Kotlin Gradle plugin. Leave
the stale-suppression registration as it is: it already takes `languageVersion`, `apiVersion` and `freeCompilerArgs`
from `typeResolvedDetekt`, so the variant analysis gets the same settings. Above the new configuration, a short comment
says why (the plugin leaves an unset version to detekt's own compiler) and when the flag goes: in the pull request that
moves detekt to a release whose analysis runs on Kotlin 2.5 or later. 2.0.0-alpha.8 is the first such release, and
Kotlin 2.5 accepts the flag without a word, so nothing else forces its removal. Do not change
`build-logic/build.gradle.kts` here: `kotlin-dsl` sets 2.2 explicitly, the plugin passes it, and build-logic's
compilations reported no version error.

In `docs/tooling.md`, after the paragraph that starts "detekt runs from `check` with type resolution", add a paragraph
for a reader who maintains the build (follow writing-for-readers): detekt analyses each module compilation at the
language and API version its compiler uses; why the convention sets it (the plugin forwards only explicit values, and
detekt's own compiler may be older than the project's Kotlin); what that means for upgrades (a Kotlin minor upgrade
waits for a detekt release that analyses with that Kotlin); and the bridge flag, why it exists and its removal trigger.

Commit after the checks of the done criteria pass, with a conventional message, for example
`fix(build): analyse module compilations at the compiler's Kotlin version in detekt`, ending with
`Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew detektMain --rerun detektTest --rerun detektTestFixtures --rerun detektComponentTest --rerun detektIntegrationTest --rerun detektArchitectureTest --rerun detektStaleSuppressionMain --rerun --console=plain > build/detekt-compiler-errors.log 2>&1 && ! grep -q 'compiler errors found during analysis' build/detekt-compiler-errors.log # [HEAD=12 EXPECT==0 @e5679ce4]</automated>
    [VALIDATED: at HEAD e5679ce4 the Gradle run succeeds and the log holds the header 12 times, so the gate fails there (HEAD=12 EXPECT==0); with language and API version 2.5 and the flag applied through an init script, the same tasks printed it 0 times and the build succeeded]
    <automated>test "$(grep -v '^ *//' build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts | grep -c 'KotlinVersion.DEFAULT')" -ge 1 && test "$(grep -v '^ *//' build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts | grep -c -- '-Xname-based-destructuring=only-syntax')" -ge 1 # [HEAD=0 EXPECT>=1 @e5679ce4] for each count</automated>
    [VALIDATED: HEAD=0 EXPECT>=1 for each literal (both absent from the file at HEAD; `//` comment lines are filtered out, so a comment alone does not pass)]
  </verify>
  <done>
    - The rerun log of every module detekt task and of the stale-suppression task has no compiler-errors header, the
      build succeeds and reports no detekt finding.
    - Before the commit, on exactly the committed content, the verify-touched-modules checks for a build-logic change
      passed: `mise x -- ./gradlew :build-logic:check --console=plain`, then the regression-gate build
      `mise x -- ./gradlew build --console=plain` (needs Docker), `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck checkBuildScripts checkToolingInventory --console=plain`.
    - docs/tooling.md has the alignment paragraph with the bridge flag's removal trigger; the commit is made.
  </done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: Fail a detekt task whose analysis reports compiler errors</name>
  <files>build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt, build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt, docs/tooling.md</files>
  <read_first>
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt (whole file, 142 lines)
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt lines 40 to 160 and 200 to 260 (file, run, runAndFail, standard)
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionCheck.kt (the KDoc and style of a governance class)
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts as Task 1 left it
    - docs/upstream/0016-detekt-compiler-plugins.md, section Workaround (why build-logic `.kt` code passes no lambda to a Gradle `Action` parameter)
  </read_first>
  <behavior>
    - New test in QualityGatesFunctionalTest, `a compiler error in detekt's analysis fails detekt`: the standard
      fixture; `lib/build.gradle.kts` rewritten to the header, the `courses.kotlin-library` plugin and a configuration of
      `detektMain` that adds the directory `src/detektOnly/kotlin` to its sources through the Gradle type `SourceTask`
      (the fixture script names no detekt type); `lib/src/detektOnly/kotlin/fixture/Unresolved.kt` with the header,
      package `fixture` and one KDoc-documented internal value whose declared type `MissingType?` exists nowhere,
      initialised to null. The Kotlin compile never sees that directory; detekt analyses it with type resolution and
      reports one unresolved reference. `fixture.runAndFail(":lib:detektMain")`: the task outcome is FAILED and the
      output contains `detekt reported 1 compiler error in the analysis of :lib:detektMain`. If detekt reports a rule
      finding on the file, the failure would be detekt's and not the gate's; change the file until only the compiler
      error remains.
    - RED first: before the gate exists, the new test fails because `:lib:detektMain` succeeds and only prints
      detekt's header.
    - Existing tests stay green: `an undocumented public class fails detekt` (detekt's own failure comes first, so the
      verify action never runs), every test whose standard fixture analyses clean code, and the rerun in
      StaleSuppressionCheckFunctionalTest that expects `:lib:detektStaleSuppressionMain` to be UP_TO_DATE (it proves
      that Gradle tracks the implementation of the gate's actions, so up-to-date checks and the build cache still work).
  </behavior>
  <action>
Mechanism. detekt has no option to fail on compiler errors and puts them in no report (see the context), so the gate
reads the task's own output for detekt's header. A task-level output listener receives the output of every task that
runs at the same time, so the gate keeps only what is written on the thread that runs its task's actions; the planning
probe measured that this attributes each header to its own task.

Create `DetektCompilerErrorGate` in the package `io.github.aanbrn.courses.buildlogic.governance` (governed; write it with
the Write tool), with KDoc on every public element:
- It implements `org.gradle.api.logging.StandardOutputListener`. Its state exists only during execution: the thread
  that runs the task's actions and a text buffer, both null at configuration time and created when the task starts,
  because the configuration cache serializes the object with its task and a JDK buffer captured at configuration
  time failed serialization in the planning probe.
- `start(task: Task)`: records the current thread, creates the buffer and registers the gate with both
  `task.logging.addStandardOutputListener` and `task.logging.addStandardErrorListener`.
- The listener callback appends only when it runs on the recorded thread, and synchronizes the append.
- `verify(task: Task)`: removes both listeners and looks in the buffer for detekt's header, quoted verbatim in the
  context under "Failing on compiler errors" (match its first sentence, with the count as a decimal number, and keep
  the pattern in one constant). When it is present, throw
  `org.gradle.api.tasks.VerificationException` with the message
  `detekt reported N compiler errors in the analysis of PATH, so rules that need type resolution can miss findings.`,
  where N is the number from the header and PATH the task path (the singular `compiler error` when N is 1), followed
  by one sentence on how to list them (set `debug` to true on the task and run it with `--rerun`) and that
  docs/tooling.md names the known causes.
- One entry point, a companion function `attachTo(task: Task)`: it creates one gate and adds two private nested
  classes that implement Gradle's `Action` interface for a task, one calling `start` through `doFirst` and one calling
  `verify` through `doLast`. The file passes no lambda to a Gradle `Action` parameter and uses no implicit-receiver
  lambda (UP-0016: detekt cannot resolve such bodies, and Task 3 puts build-logic's `.kt` sources under the gate).
- The class is the file's only top-level declaration and sits between the two comment lines
  `// region DetektCompilerErrorGate` and `// endregion`. Task 3 copies that region verbatim into
  `build-logic/build.gradle.kts`, which cannot load classes of its own build, and a functional test keeps the two
  regions equal; so the region uses only names that a Gradle Kotlin script resolves too (imports stay outside it), and
  the class KDoc says that the region has a verbatim copy there.
- The KDoc states the limits: the gate works while detekt runs in process (the Gradle property
  `detekt.use.worker.api` unset; with the worker API the output would arrive on another thread and the gate would
  stay silent), and it depends on detekt's header text. The new TestKit test pins both, and the suite reruns on every
  change of the catalog or the Gradle version.

In `courses.kotlin-library.gradle.kts`, attach the gate to every task of type `Detekt`
(`tasks.withType<Detekt>().configureEach`, calling `DetektCompilerErrorGate.attachTo` for the task). One instance
referenced by both actions of one task keeps its identity under the
configuration cache (Gradle documentation, "Sharing mutable objects"). This covers `detekt<Compilation>`,
`detektStaleSuppression<Compilation>` (a compiler error fails it although it ignores findings, because compiler errors
are not findings) and the plain `detekt` task (light mode, which never prints the header). Update the comment above
the `detekt` block (lines 50 to 54) to name the gate.

In `docs/tooling.md`, next to the paragraphs of Task 1, add the gate: what fails and why (a compiler error in detekt's
analysis means its type-resolved rules can miss findings), how it works and why it reads the output (detekt has no
option; the thread filter), how to list the errors, and the known causes: detekt's Kotlin older than the project's, a
classpath gap, code detekt cannot type-check (UP-0016, UP-0017).

Work test first: write the test, run it and see it fail (RED), implement, run it and see it pass (GREEN). Commit the
test and the gate as the TDD commits of this task, for example
`test(build): prove that a compiler error in detekt's analysis fails detekt` and
`feat(build): fail a detekt task whose analysis reports compiler errors`, each ending with
`Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`; the RED commit may stay uncommitted if the executor rules
require every commit to pass the checks, then one commit carries both.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.QualityGatesFunctionalTest' --tests 'io.github.aanbrn.courses.buildlogic.governance.StaleSuppressionCheckFunctionalTest' --console=plain</automated>
    [UNVALIDATABLE: the new test does not exist at planning time; its RED run is the first step of the task. Both classes exist at HEAD (QualityGatesFunctionalTest with 6 tests, StaleSuppressionCheckFunctionalTest in the governance package)]
    <automated>mise x -- ./gradlew detektMain --rerun detektTest --rerun detektTestFixtures --rerun detektComponentTest --rerun detektIntegrationTest --rerun detektArchitectureTest --rerun detektStaleSuppressionMain --rerun --console=plain > build/detekt-compiler-errors.log 2>&1 && ! grep -q 'compiler errors found during analysis' build/detekt-compiler-errors.log # [HEAD=12 EXPECT==0 @e5679ce4]</automated>
    [VALIDATED: the Task 1 command; with the gate in place it must still exit 0, which proves that the gate stays quiet on every module task after Task 1 (at HEAD the same run would fail 12 tasks)]
  </verify>
  <done>
    - The new test passed GREEN after a RED run, and the whole QualityGatesFunctionalTest and
      StaleSuppressionCheckFunctionalTest pass.
    - The module rerun passes with the gate active.
    - Before the commit, on exactly the committed content: `mise x -- ./gradlew :build-logic:check --console=plain`,
      then `mise x -- ./gradlew build --console=plain`, then
      `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck checkBuildScripts checkToolingInventory --console=plain`
      pass.
    - docs/tooling.md describes the gate; the commits are made.
  </done>
</task>

<task type="auto" tdd="true">
  <name>Task 3: Gate build-logic's own detekt with the precompiled scripts in their own task (UP-0017), then close the todo</name>
  <files>build-logic/build.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt, docs/upstream/0017-detekt-precompiled-script-plugins.md, docs/tooling.md, .planning/todos/pending/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md (removed), .planning/todos/completed/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md</files>
  <read_first>
    - build-logic/build.gradle.kts lines 1 to 100 (imports, the detekt block at about lines 25 to 56, the script-local classes `PluginClasspath` and `TestKitHome` at lines 66 to 86) and lines 133 to 175 (the inputs and system properties of the functional-test tasks)
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt as Task 2 committed it (the region to copy)
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts lines 114 to 139 (which options a registered `Detekt` task copies from the type-resolved one)
    - docs/upstream/0017-detekt-precompiled-script-plugins.md lines 1 to 69 (front matter to How to verify removal; the upstream draft below stays untouched)
    - docs/adr/0013-upstream-records-and-workaround-markers.md lines 42 to 60 (records and markers)
    - docs/tooling.md lines 138 to 149 (the build-logic paragraph)
    - .planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md lines 1 to 12 and 41 to 50 (front matter and the start of the outcome)
  </read_first>
  <behavior>
    - New test in QualityGatesFunctionalTest, `build-logic's own detekt gate is the convention's gate`, with no
      GradleRunner: it reads `src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt`
      and `build.gradle.kts` under the directory of the system property `buildLogic` (the functional-test tasks
      already set it). In each file it takes the lines between `// region DetektCompilerErrorGate` and `// endregion`,
      and fails with a message naming the file when that region is missing or appears more than once. It drops blank
      lines and comment lines (trimmed text starting with `//`, `/*`, `*`), trims the rest and requires both lists to
      be equal, with a message that names both files. It also requires the text of `build.gradle.kts` outside the
      region to contain the call `DetektCompilerErrorGate.attachTo(`.
    - RED first: before Part A copies the region, the test fails because `build.gradle.kts` has no region.
    - The test reruns whenever the script changes: Part A declares `build.gradle.kts` as an input of the
      functional-test tasks (`src/main/kotlin`, which holds the `.kt` copy, is one already as `conventionSources`).
  </behavior>
  <action>
Part A, `build-logic/build.gradle.kts` (governed; edit it with the Edit tool). UP-0017 decided that the scripts keep
type-resolved analysis, because the rules that need type information still report the script code that resolves. The
gate cannot cover them, because their 597 compiler errors are that upstream defect. So the scripts get their own task
and everything else in build-logic gets the gate:
1. `detektMain` analyses only the `.kt` files of `src/main/kotlin` (a file tree of that directory matching `**/*.kt`).
   Update its comment.
2. Register `detektPrecompiledScripts` of type `dev.detekt.gradle.Detekt`, with the `*.gradle.kts` files directly
   under `src/main/kotlin` as sources (the eight `courses.*.gradle.kts` plugins), and the type resolution of
   `detektMain`: `libraries`, `friendPaths`, `apiVersion`, `languageVersion`, `jvmTarget`, `jdkHome`, `optIn`, `noJdk`,
   `multiPlatformEnabled` and `freeCompilerArgs` (by name, `@Incubating`) taken from `detektMain`, the way the
   stale-suppression registration takes them from its type-resolved task. Give it the extension's config and
   `buildUponDefaultConfig` if the plugin does not set them on a registered task, a description, and make `check`
   depend on it. Put exactly one marker line `// UPSTREAM: UP-0017` with a short reason directly above the
   registration (ADR-0013).
3. The gate for build-logic's compilation tasks, test first (see the behaviour block): write the new test, run it
   and see it fail, then make it pass. A build script cannot load classes of the build it configures, so copy the
   region `DetektCompilerErrorGate` of `governance/DetektCompilerErrorGate.kt`, marker lines included, verbatim into
   this file next to `PluginClasspath` and `TestKitHome`; add the imports it needs at the top of the script. A KDoc
   above the region names the `.kt` file as the original, says why the copy exists and that the functional test keeps
   the two equal, so a change goes into both. In the existing `kotlin.target.compilations.configureEach` block, call
   `DetektCompilerErrorGate.attachTo` for the type-resolved task of each compilation (`detektMain`, `detektTest`,
   `detektFunctionalTest`); `detektPrecompiledScripts` stays out. In the shared configuration of the functional-test
   tasks, declare `build.gradle.kts` as an input file with its own property name and relative path sensitivity, next
   to `conventionSources`, so a change of the copy alone reruns the test instead of taking an up-to-date or cached
   result.
   Why a verified copy and not one shared class: a shared class would need a third build (a buildSrc of build-logic
   or a nested included build) with its own repositories, dependency locks and verification metadata to host one
   class, a build-structure change beyond this todo; a TestKit run of the copy would need a fixture that applies
   detekt without the convention (whose own gate fails the task first and hides the copy) and would prove nothing
   that the equality check and the TestKit test of Task 2 do not prove together.
4. Confirm that the new task analyses with full type resolution: run it once with an init script under `build/tmp/`
   that sets `debug` to true on every task whose name starts with `detekt` (from `gradle.lifecycle.beforeProject`);
   its command line carries `--analysis-mode full`, the classpath, `--language-version 2.2`, the shared config and
   `--build-upon-default-config`, and only the eight scripts as input.

Part B, `docs/upstream/0017-detekt-precompiled-script-plugins.md`: set `workaround: true` and `updated:` to the
execution date. In Symptom, add the observation of 2026-12-13: detekt 2.0.0-alpha.7, Gradle 9.9.3 and Kotlin 2.5.0
report 597 errors with the same per-file counts, and a scratch copy with detekt 2.0.0-alpha.8 reports the same 597.
Rewrite Workaround: the scripts are analysed by `detektPrecompiledScripts`, a type-resolved task with the classpath of
`detektMain`; the compiler-error gate covers `detektMain` (the `.kt` sources), `detektTest` and `detektFunctionalTest`
and leaves this task out, because its compiler errors are this defect. In Removal criteria, add: move the scripts back
into `detektMain` and delete `detektPrecompiledScripts` with its marker, so the gate covers them. In How to verify
removal, name `detektPrecompiledScripts` as the task to run with `debug`. Keep the other sections; nothing goes
upstream.

Part C, `docs/tooling.md`: rewrite the paragraph that starts "Type resolution in build-logic is complete" for the new
layout: the gate covers the `.kt` sources and the test compilations of build-logic, through a verbatim copy in
`build-logic/build.gradle.kts` that a functional test keeps equal to the convention's class (why a copy: a build
script cannot load classes of the build it configures), and `detektPrecompiledScripts` is
the one detekt task outside the gate (UP-0017), with how to list its errors.

Part D, the end-to-end probe of build-logic's gate (nothing of it is committed; the equality test of step 3 is what
keeps the copy covered on every `:build-logic:check`, and this probe proves once that the copy is wired and fires).
Write `build/tmp/detekt-gate-probe.init.gradle`: from `gradle.lifecycle.afterProject`, for the project whose
directory is named `build-logic`, `tasks.named("detektMain")` sets the source back to the whole `src/main/kotlin`
directory. Run the probe command of the verify block: the build fails with the gate's message for
`:build-logic:detektMain`. Then delete the init script.

Part E, close the todo. From the worktree root, run `gsd_run query todo complete
2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md` (resolve `gsd_run` as
`.claude/gsd-core/references/gsd-run-resolver.md` describes; a linked worktree has no `.claude/gsd-core`, so it falls
back to the main checkout's). It writes `completed:` and `status: completed` and moves the file; it does not touch git.
Add an `## Outcome (<date>)` section whose first sentence answers the todo: the errors came from detekt 2.0.0-alpha.7
analysing Kotlin 2.5 code at its own Kotlin 2.4 language level, not from a classpath gap. Then list: the measured table
in short (12 tasks of the main build with 181 version errors, and UP-0017's 597 in `:build-logic:detektMain`); the fix (alignment and bridge flag); the gate and its TestKit
proof; the build-logic split; that detekt 2.0.0-alpha.8 removes the version errors but was not adopted inside the
cooldown, and that its pull request removes the bridge flag; and that this was done by quick task 261213-wqa. Stage the
completed file and the removed pending path with plain `git add` (UP-0033: the shipped commit verb leaves a deletion
out).

Part F, the final checks (verify-touched-modules, sections 1 to 3), after the last code commit: the commands of the
done criteria, `mise x -- scripts/lint.sh`, and `scripts/qodana.sh` once with no argument (exit 0, zero problems).

Commit Part A to Part C (the equality test may come first as its own RED commit when the executor rules allow a
failing commit; otherwise one commit carries both), for example as
`fix(build): gate build-logic's detekt and analyse the precompiled scripts in their own task (UP-0017)`, and the todo
as `docs(quick-261213-wqa): close the detekt compiler-errors todo`, each ending with
`Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.QualityGatesFunctionalTest' --console=plain</automated>
    [UNVALIDATABLE: the equality test does not exist at planning time; its RED run (no region in `build-logic/build.gradle.kts`) is the first step of Part A step 3. The class and the `buildLogic` system property exist at HEAD (build-logic/build.gradle.kts line 164)]
    <automated>test "$(grep -c '^// region DetektCompilerErrorGate$' build-logic/build.gradle.kts)" -eq 1 && test "$(grep -c '^// region DetektCompilerErrorGate$' build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt)" -eq 1 # [HEAD=0 EXPECT==1 @e5679ce4] in each file (the .kt file does not exist at HEAD)</automated>
    [VALIDATED: HEAD=0 for the script and the `.kt` file is absent at HEAD; EXPECT exactly one region line in each]
    <automated>mise x -- ./gradlew :build-logic:detektMain --rerun :build-logic:detektFunctionalTest --rerun :build-logic:detektPrecompiledScripts --rerun --console=plain > build/build-logic-detekt.log 2>&1 && test "$(awk '/^> Task /{t=$3} /compiler errors found during analysis/{print t}' build/build-logic-detekt.log)" = ":build-logic:detektPrecompiledScripts" # [HEAD=0 EXPECT==1 @e5679ce4] headers attributed to detektPrecompiledScripts (HEAD: the task does not exist; the one header comes from detektMain)</automated>
    [VALIDATED in part: at HEAD the only header comes from `:build-logic:detektMain` (597) and `detektPrecompiledScripts` does not exist; in a scratch worktree, `detektMain` limited to the `.kt` files printed none and `detektFunctionalTest` none. EXPECT: exactly one header, from `:build-logic:detektPrecompiledScripts`, and a successful build]
    <automated>mise x -- ./gradlew -I build/tmp/detekt-gate-probe.init.gradle :build-logic:detektMain --rerun --console=plain > build/detekt-gate-probe.log 2>&1; test $? -ne 0 && grep -q 'compiler errors in the analysis of :build-logic:detektMain' build/detekt-gate-probe.log</automated>
    [VALIDATED in part: the init-script mechanism reaches `:build-logic:detektMain` of the included build after its build script, and brought back the 597 errors in a scratch worktree (0 without it); the failure itself needs the gate of this task]
    <automated>mise x -- ./gradlew checkUpstreamRecords checkBuildScripts checkToolingInventory --console=plain && test "$(grep -c 'UPSTREAM: UP-0017' build-logic/build.gradle.kts)" -ge 1 && test "$(grep -c '^workaround: true' docs/upstream/0017-detekt-precompiled-script-plugins.md)" -eq 1 # [HEAD=0 EXPECT>=1 @e5679ce4] marker; [HEAD=0 EXPECT==1 @e5679ce4] front matter line
    [VALIDATED: the three tasks are registered in courses.governance.gradle.kts (lines 59, 98 and 159); HEAD=0 EXPECT>=1 for the marker, HEAD=0 EXPECT==1 for the front matter line]
    <automated>test ! -e .planning/todos/pending/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md && grep -q '^status: completed' .planning/todos/completed/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md && grep -q '^## Outcome' .planning/todos/completed/2026-12-12-fix-the-compiler-errors-in-detekt-s-analysis-of-contracts-ke.md</automated>
    [VALIDATED: HEAD has the pending file and no completed file of this name; EXPECT the reverse with both lines present]
  </verify>
  <done>
    - build-logic's `detektMain`, `detektTest` and `detektFunctionalTest` are gated and clean; `detektPrecompiledScripts`
      analyses the eight scripts with type resolution and is the only task that prints the header; the probe proves
      the build-logic gate fails.
    - The equality test passed GREEN after a RED run; the gate code in `build-logic/build.gradle.kts` is the region of
      `DetektCompilerErrorGate.kt` verbatim, attached through `DetektCompilerErrorGate.attachTo`, and
      `build.gradle.kts` is an input of the functional-test tasks.
    - UP-0017, docs/tooling.md and the closed todo are committed; `checkUpstreamRecords` passes.
    - On the final commit: `mise x -- ./gradlew :build-logic:check --console=plain`, then
      `mise x -- ./gradlew build --console=plain`, then
      `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck checkBuildScripts checkToolingInventory checkUpstreamRecords --console=plain`,
      `mise x -- scripts/lint.sh` and `scripts/qodana.sh` (exit 0) pass.
  </done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| detekt output to the gate | The gate decides pass or fail from text that detekt writes to the task's standard output |
| parallel tasks to the gate's listener | Gradle hands a task-level listener the output of every task that runs at the same time |
| executor worktree to the main checkout | Governed build files changed by the executor reach the main checkout at the merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-wqa-01 | Tampering | `DetektCompilerErrorGate` reading detekt's header | medium | mitigate | A detekt release that rewords the header, or a Gradle release that dispatches the listener on another thread, would make the gate silent. The TestKit test of Task 2 fails then, and the suite reruns on every change of the catalog or the Gradle version, so the Renovate pull request of such a release fails (Task 2) |
| T-wqa-02 | Denial of service | the gate under parallel execution | medium | mitigate | A header of another task must not fail a clean task: the listener keeps only text written on its own task's thread (measured exact for nine parallel tasks in two runs) and is removed in the verify action (Task 2) |
| T-wqa-03 | Tampering | the bridge flag `-Xname-based-destructuring=only-syntax` | low | accept | The flag reaches detekt only and matches the stable default of Kotlin 2.5; its removal trigger is written next to it and in docs/tooling.md. If it were missing where needed, the gate would fail (Task 1) |
| T-wqa-04 | Elevation of privilege | governed files `courses.kotlin-library.gradle.kts`, `governance/**`, `build-logic/build.gradle.kts` | medium | mitigate | Edited only with the Edit and Write tools; the merge hook lists them; the orchestrator reads the governed diff and the author confirms the merge; the pull request needs the `governance-approved` label |
| T-wqa-05 | Repudiation | `detektPrecompiledScripts` outside the gate | low | mitigate | The exception is recorded as UP-0017's workaround with an `UPSTREAM` marker; `checkUpstreamRecords` ties record and marker in both directions (Task 3) |
| T-wqa-06 | Tampering | the verbatim gate copy in `build-logic/build.gradle.kts` | medium | mitigate | A change to one copy only would leave build-logic gated by different code, or not at all. The equality test in QualityGatesFunctionalTest compares the two regions and requires the `attachTo` call on every `:build-logic:check`, and `build.gradle.kts` becomes an input of the functional-test tasks so a script-only change cannot reuse an up-to-date or cached test result (Task 3) |
| T-wqa-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed and no dependency version changes; detekt 2.0.0-alpha.8 was only measured in a deleted scratch worktree |
</threat_model>

<verification>
- Every `<automated>` command of the three tasks passes on the final commit with its recorded expectation.
- The regression-gate build `mise x -- ./gradlew build --console=plain` (Docker needed), `:build-logic:check`, both
  architecture suites, `spotlessCheck`, `checkBuildScripts`, `checkToolingInventory`, `checkUpstreamRecords`,
  `mise x -- scripts/lint.sh` (after committing) and `scripts/qodana.sh` (exit 0, zero problems, on the committed
  HEAD) pass, without any suppression, baseline, exclude entry or skipped task.
- The governed files of the plan's commits are exactly `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt` and
  `build-logic/build.gradle.kts`; the SUMMARY lists them for the orchestrator's governed-diff review.
- `gradle/libs.versions.toml` is unchanged (detekt stays at 2.0.0-alpha.7), nothing is published upstream, and
  `.planning/STATE.md` is unchanged by the executor's commits.
</verification>

<success_criteria>
- detekt analyses every compilation of every module without a compiler error, at the language and API version its
  compiler uses.
- A compiler error in detekt's analysis fails the build in the modules and in build-logic, with a message that names
  the task, the count and how to list the errors; the only exception is the recorded UP-0017 task.
- docs/tooling.md, UP-0017 and the closed todo explain the cause, the fix, the gate and the bridge flag's removal.
</success_criteria>

<output>
Create `.planning/quick/261213-wqa-fix-the-compiler-errors-in-detekt-s-anal/261213-wqa-SUMMARY.md` when done. Note in
it for the orchestrator: the governed files listed under verification; that the pull request needs the
`governance-approved` label; that detekt 2.0.0-alpha.8 removes the version errors but was not adopted because it is
inside the Renovate cooldown until 2026-12-18, so its Renovate pull request must remove the bridge flag (and carries
the ADR-0018 amendment of every detekt version change); and, for the orchestrator's docs commit, a STATE.md decision
line: "2026-12-13: detekt analyses each module compilation at its compiler's Kotlin language and API version; a detekt
task whose analysis reports compiler errors fails the build; build-logic's precompiled scripts are analysed in
`detektPrecompiledScripts`, the one task outside that gate (UP-0017)."
</output>
