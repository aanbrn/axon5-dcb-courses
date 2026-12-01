---
status: resolved
trigger: "detekt type resolution in build-logic is degraded: `:build-logic:detektMain` prints \"There were 596 compiler errors found during analysis. This affects accuracy of reporting.\""
created: 2026-11-28
updated: 2026-11-28
---

# Debug: detekt type resolution errors in build-logic

## Trigger (verbatim, data only)

DATA_START
detekt type resolution in build-logic is degraded: `:build-logic:detektMain` prints "There were 596 compiler errors found during analysis. This affects accuracy of reporting. Run detekt CLI with --debug or set `detekt { debug = true }` in Gradle to see the error messages." The message is pre-existing (seen on HEAD 5fd7334 in a scratch copy; evidence ~/.cache/axon5-dcb-courses/ol9-evidence/before-detekt.log) and is not visible in the normal gate logs because detektMain usually comes from the build cache. Expected: detekt's type-resolved analysis of build-logic sees no compiler errors, so type-resolved rules report accurately. Hypothesis (unverified): the type-resolved detekt task lacks the generated kotlin-dsl accessors / plugin classpath of the precompiled script plugins (build-logic/build.gradle.kts configures detektMain to analyse hand-written sources only while the compiled output stays on detekt's classpath). Also check whether the type-resolved detekt tasks of the modules (courses.kotlin-library: detektMain, detektTest, detektTestFixtures, detektComponentTest, detektIntegrationTest, detektArchitectureTest, and the new detektStaleSuppression<Name> variant tasks from quick 261128-j6u) and build-logic's detektTest/detektFunctionalTest report compiler errors too. Find the root cause and fix it so type-resolved rules work, without suppressions and without slowing the build noticeably; prove it with a debug run showing 0 compiler errors (or a documented, justified residual) and a probe finding of a type-resolved rule that was missed before, if one exists. Keep all gates green.
DATA_END

## Symptoms (confirmed by the author)

- **Expected:** the type-resolved detekt analysis of build-logic reports no compiler errors, so type-resolved rules are accurate.
- **Actual:** `:build-logic:detektMain` prints "There were 596 compiler errors found during analysis. This affects accuracy of reporting."
- **Errors:** that message; details only with `detekt { debug = true }` (or detekt CLI `--debug`).
- **Timeline:** long-standing; seen on HEAD 5fd7334; hidden in the normal gates because the task usually comes from the build cache.
- **Reproduction:** `./gradlew :build-logic:detektMain --rerun` (with debug enabled to list the errors).

## Current Focus

- bug_class: Bohrbug (deterministic, 596 every run)
- hypothesis H1 (32 `.kt` errors): detekt 2.0.0-alpha.6 does not apply the SAM-with-receiver compiler plugin that
  `kotlin-dsl` configures, so `Action` lambda bodies in build-logic `.kt` files are unresolved
- hypothesis H2 (564 script errors): detekt analyses the precompiled `.gradle.kts` script plugins without any Gradle
  script definition, so `Project` members, default imports and accessors are unresolved
- status: H1 and H2 confirmed (see Evidence); fix landed in the agent worktree, verified there, confirmed by the author and merged

reasoning_checkpoint:
  hypothesis: "build-logic detektMain reports 596 compiler errors because detekt 2.0.0-alpha.6 analyses with a bare
    Analysis API source module: (H1, 32 errors) it never registers compiler plugins, so the SAM-with-receiver plugin
    that kotlin-dsl applies is missing and the receiver of every Gradle `Action` lambda in build-logic `.kt` code is
    unknown; (H2, 564 errors) it has no Gradle script definition, so the precompiled `*.gradle.kts` plugins lose their
    implicit `Project` receiver, default imports and accessors"
  confirming_evidence:
    - "all 32 `.kt` errors are members of `ExecSpec` / `FileVisitDetails` inside `exec { }` / `visit { }`; all 564
      script errors are receiver members, default imports or accessors; every named type is on the 55-entry classpath"
    - "detekt-core sources: no `PluginCliParser`, no `registerCompilerPluginServices`, no script module; `-Xplugin` via
      freeCompilerArgs leaves the 32 errors unchanged; upstream detekt#7531 and detekt#5501 open"
    - "probe: `isDirectory!!` in `visit { }` missed, same construct in `visit(fun FileVisitDetails.() { })` reported"
  falsification_test: "after rewriting the 9 `Action` lambdas as anonymous functions with receiver, a debug run must
    list 0 errors in `.kt` files and only the 564 script errors; any `.kt` error left refutes H1 as the sole `.kt`
    cause"
  fix_rationale: "an anonymous function with an explicit receiver type gives detekt the receiver that the SAM-with-
    receiver plugin gives the compiler, so the lambda bodies become type-resolved without any plugin; the script part
    has no in-repo fix (no script definition in detekt), and moving scripts to untyped analysis loses findings, so it
    stays a documented residual tied to an upstream record"
  blind_spots: "Qodana's reaction to anonymous functions (no default inspection known to flag them; to be verified by
    a Qodana run if Docker is available); future build-logic code that adds new `Action` lambdas re-introduces errors
    silently because detekt does not fail on compiler errors"
  candidate_causes:
    - "tool (environment): detekt 2.0.0-alpha.6 Analysis API session lacks compiler plugins and script definitions"
    - "config: detektMain classpath / compiler args wiring in build-logic/build.gradle.kts (eliminated: classpath
      complete, args reach the CLI and are ignored)"
    - "code: build-logic `.kt` relies on SAM-with-receiver lambdas, scripts rely on the implicit receiver"
  and_gate: "yes: the `.kt` errors need both the detekt limitation and code that relies on SAM-with-receiver; removing
    either clears them; only the code side is in this repository"

- author decisions 2026-11-28: 1A (564 script errors stay a documented residual, UP-0017), 2A (`action-lambda` guard in
  BuildScriptLintCheck, failure message links UP-0016, two functional tests, UP-0016 Workaround/Removal sentences),
  3A (ADR-0018 paragraph); landing approved
- landed in agent worktree .claude/worktrees/agent-a1d2f0223e8565dcc (branch worktree-agent-a1d2f0223e8565dcc, base
  d71f03750e5f0ad65a284f914d9ac13181bea0d0): 401b360 (rewrites, UP-0016, UP-0017, docs/tooling.md; byte-identical to
  scratch 2fb0031), d558703 (guard), 2284cc0 (ADR-0018, identical to scratch 16ff2fb); all gates green (Evidence
  20:16-20:47)
- human verify: the author confirmed on 2026-11-28; merged into gsd/phase-03-command-walking-skeleton as f560004 via
  `gsd-tools query worktree.cleanup-wave`; follow-up 8b838a4 names the rule in the checkBuildScripts description
- next_action: none (resolved)

## Evidence

- timestamp: 2026-11-28 (Phase 0)
  checked: `.planning/debug/knowledge-base.md` for detekt / type resolution / compiler error / classpath keywords
  found: no match
  implication: no known-pattern candidate; investigate from scratch

- timestamp: 2026-11-28 (Phase 1)
  checked: scratch clone of HEAD d71f037 at ~/.cache/axon5-dcb-courses/detekt-debug/repo with `debug.set(true)` in the
    build-logic detekt extension; `./gradlew -p build-logic detektMain --rerun-tasks --no-build-cache`
    (log ~/.cache/axon5-dcb-courses/detekt-debug/logs/before-main-debug.log, errors in logs/errors.txt)
  found: 596 compiler errors, reproduced exactly. 564 sit in the 8 precompiled script plugins
    (`courses.kotlin-library` 131, `courses.root` 130, `courses.governance` 127, `courses.test-suites` 69,
    `courses.coverage` 45, `courses.architecture-tests` 32, `courses.licences` 23, `courses.settings.settings` 7),
    32 in 9 plain `.kt` files. 577 of 596 are "unresolved reference". Script errors are the `Project` members
    (`tasks` 51, `layout` 46, `description`, `group`, `dependsOn`, `providers`, `dependencies`), the Gradle default
    imports (`Test`, `Provider`, `PathSensitivity`, `Directory`, `JvmTestSuite`) and the generated accessors
    (`testing`, `kotlin`, `kover`, `ktfmt`, `implementation`). The `.kt` errors are all members of the receiver of a
    Gradle `Action` lambda: `executable`, `args`, `standardOutput`, `errorOutput`, `isIgnoreExitValue`, `commandLine`
    inside `ExecOperations.exec { }` (GitIgnoredPaths, VerifyFormatterBinary, VerifyNodeVersion, RenderDiagrams) and
    `isDirectory`, `relativePath`, `file` inside `FileTree.visit { }` (AdrCheck, BuildScriptLintCheck,
    ImageReferenceCheck, UpstreamRecordCheck x2).
  implication: two distinct mechanisms, neither is a missing classpath entry

- timestamp: 2026-11-28 (Phase 1)
  checked: the detekt CLI arguments of detektMain (debug "To replicate" line): `--classpath` has 55 entries incl.
    `build-logic/build/classes/kotlin/main`, `gradle-api-9.9.2.jar`, `gradle-kotlin-dsl-9.9.2.jar`, the
    `dependencies-accessors/.../classes` of the typed `libs` accessor and every plugin jar; `--analysis-mode full`,
    `--api-version 2.2 --language-version 2.2 --jvm-target 25`
  found: every type the errors name (`Project`, `ExecSpec`, `FileVisitDetails`, `Test`, `JvmTestSuite`) is on the
    classpath
  implication: the trigger hypothesis "the task lacks the plugin classpath" is wrong for the classpath part; the
    symbols exist but nothing tells the analyser that a script's receiver is `Project`, that the Gradle default imports
    apply, or that an `Action` lambda has its argument as receiver

- timestamp: 2026-11-28 (Phase 1)
  checked: detekt-core 2.0.0-alpha.6 sources (`EnvironmentAware.kt`, `KotlinEnvironmentUtils.kt`, `Lifecycle.kt`) and
    the bytecode of the bundled Analysis API standalone (`StandaloneAnalysisAPISessionBuilder`,
    `KotlinStandaloneFirCompilerPluginsProvider`)
  found: `createCompilerConfiguration` only parses `freeCompilerArgs` into `K2JVMCompilerArguments` (no
    `PluginCliParser.loadPluginsSafe`, so `-Xplugin` / `-P plugin:` never become `COMPILER_PLUGIN_REGISTRARS`), and
    `EnvironmentFacade` builds the session with a single `KaSourceModule` and never calls the builder's public
    `registerCompilerPluginServices(CompilerConfiguration)`. `.kts` files are added as plain source roots of that
    module; there is no script module and no script definition (no Gradle `KotlinBuildScript` / precompiled-script
    templates, no implicit receivers, no default imports). `validateClasspath` runs `collectDiagnostics` per file and
    prints the count.
  implication: (a) the `kotlin-dsl` plugin's SAM-with-receiver compiler plugin (`HasImplicitReceiver`) cannot reach
    detekt's analysis, whatever the Gradle side passes; (b) precompiled `.gradle.kts` script plugins are analysed with
    no Gradle script definition, so their implicit `Project` receiver, default imports and accessors cannot resolve

- timestamp: 2026-11-28 (Phase 1)
  checked: upstream detekt tracker (gh)
  found: detekt/detekt#7531 (open, last activity 2026-11-20) "Code generated by Kotlin compiler plugins is not
    available when detekt compiles code for analysis": maintainer marks it blocked on detekt/detekt#9676 (open, "Switch
    to official Kotlin Analysis API dependencies"); PR #9331 "Register compiler plugin services in Analysis API
    session" closed unmerged 2026-08-31; a 2026-11-20 comment confirms `-Xplugin=` via `freeCompilerArgs` "reaches the
    CLI but changes nothing" on 2.0.0-alpha.6. detekt/detekt#5501 (open since 1.22, last activity 2026-05-14) "Running
    detektMain in a project with Gradle precompiled script plugins fails"; no fix in any release. v2.0.0-alpha.6
    (2026-08-04) is the newest release.
  implication: both mechanisms are upstream limitations of detekt 2.0.0-alpha.6; nothing in this repository's Gradle
    wiring (classpath, compiler args) can make detekt resolve them

- timestamp: 2026-11-28 (Phase 1)
  checked: the other type-resolved detekt tasks with debug on: build-logic `detektFunctionalTest`/`detektTest`
    (logs/before-bl-functest-debug.log) and all 74 module tasks `detektMain|Test|TestFixtures|ComponentTest|
    IntegrationTest|ArchitectureTest|StaleSuppression*` (logs/before-modules-debug.log, 22 executed with sources, 52
    NO-SOURCE, 91 tasks executed with `--no-build-cache`)
  found: 0 compiler errors everywhere ("To replicate" debug lines present, so debug was on); build-logic
    `detektTest` is NO-SOURCE
  implication: the defect is confined to build-logic `detektMain`; modules and build-logic functionalTest are accurate

- timestamp: 2026-11-28 (Phase 3, H1 falsification)
  checked: scratch detektMain with `freeCompilerArgs` `-Xplugin=<kotlin-sam-with-receiver-compiler-plugin-embeddable-
    2.4.21.jar>`, `-P plugin:org.jetbrains.kotlin.samWithReceiver:annotation=org.gradle.api.HasImplicitReceiver`
    (logs/h1-xplugin.log); the args reach the CLI line
  found: the 32 `.kt` errors are byte-identical; total 597 (the +1 is the scratch-only `debug.set(true)` line that was
    also added to `courses.kotlin-library` for the module run)
  implication: H1 confirmed; no Gradle-side configuration can make detekt 2.0.0-alpha.6 apply SAM-with-receiver

- timestamp: 2026-11-28 (Phase 3, probe before any fix)
  checked: scratch probe files `courses.probe.gradle.kts` and `Probe.kt` (logs/probe-before.log): the same `!!` /
    `?.` constructs on a typed value, inside `tasks.register { }`, inside `FileTree.visit { }` and `ExecOperations.exec
    { }`
  found: reported in the script: `probeText!!` (UnnecessaryNotNullOperator), `probeText?.length` and `inner?.trim()`
    (UnnecessarySafeCall, the latter inside the `tasks.register` lambda because `inner` has an explicit type); missed
    in the script: `enabled!!` (receiver member, unresolved). Reported in `.kt`: `flag!!` outside a lambda; missed in
    `.kt`: `isDirectory!!` inside `visit { }` and `isIgnoreExitValue!!` inside `exec { }` (unresolved)
  implication: type-resolved rules work today on script code whose types resolve without the implicit receiver, so
    moving the scripts to light (untyped) analysis would lose real findings; the `.kt` misses are confined to the
    bodies of `Action` lambdas

- timestamp: 2026-11-28 (Phase 3, fix-form probes)
  checked: which call forms compile under kotlin-dsl (SAM-with-receiver on, `allWarningsAsErrors`) and resolve in
    detekt (logs/probe2-compile.log, probe2-detekt.log, probe3-detekt.log)
  found: explicit-parameter lambda `visit { details -> }` does not compile under kotlin-dsl; SAM constructor
    `Action<T> { }` compiles but stays unresolved in detekt; a function-typed value (`val spec: ExecSpec.() -> Unit`),
    helpers with a Kotlin-declared receiver, an `EmptyFileVisitor` object and an anonymous function with receiver
    (`exec.exec(fun ExecSpec.() { })`, `tree.visit(fun FileVisitDetails.() { })`) all compile and resolve, and the
    probe `!!` inside them is reported
  implication: the anonymous function with receiver is the smallest change per site: same call, explicit receiver
    type, no new API, no new file

- timestamp: 2026-11-28 (governance boundary)
  checked: governance/governed-paths.txt and imports of governed build-logic code
  found: 5 of the 9 sites are in governed files (`governance/**` x4 files, `GitIgnoredPaths.kt`); governed code imports
    nothing from non-governed build-logic packages, so a shared helper used by them would have to be governed (a new
    governed path also needs a `.claude/settings.json` ask rule)
  implication: per-site anonymous functions keep every file self-contained and need no governed-paths change

- timestamp: 2026-11-28 (fix applied in the scratch copy only)
  checked: the 9 sites rewritten as `exec(fun ExecSpec.() { ... })` / `visit(fun FileVisitDetails.() { ... })` with an
    upstream marker line per site; detektMain with debug (logs/after-main-debug.log, logs/after-errors.txt)
  found: 564 compiler errors, every one in a `*.gradle.kts` file, byte-identical to the 564 script errors before;
    0 in `.kt` (was 32)
  implication: falsification test passed; H1 was the sole `.kt` cause, the script residual is untouched (H2)

- timestamp: 2026-11-28 (probe on a real site, before vs after)
  checked: `if (!isDirectory!!)` in `AdrCheck.adrFiles` on HEAD form (logs/probe-before-fix.log) and on the fixed form
    (logs/probe-after-fix.log)
  found: before: detekt exit 0, no finding, 4 unresolved references on that line; after:
    `AdrCheck.kt:70:22 isDirectory!! contains an unnecessary not-null (!!) operators [UnnecessaryNotNullOperator]`,
    detekt fails
  implication: a type-resolved rule that was blind in `Action` lambda bodies now gates them (mutation detected)

- timestamp: 2026-11-28 (timing)
  checked: `./gradlew -p build-logic detektMain --rerun -q`, warm daemon, before the fix
  found: 2.87 s / 3.02 s (first run 6.93 s cold)
  implication: baseline for the after-fix measurement

- timestamp: 2026-11-28 (gates in the scratch copy)
  checked: spotlessApply (idempotent second run), the CI build command `build checkDependencyLicences
    checkStaleSuppressions -x integrationTest -x :build-logic:functionalTest -x :koverVerify -x :checkCoverageTiers`
    (logs/ci-build.log), editorconfig-checker, typos, Vale, reuse lint
  found: BUILD SUCCESSFUL in 1m 17s (incl. checkUpstreamRecords with the two new records and 9 markers,
    checkBuildScripts, detekt, Dokka); editorconfig-checker 0, typos 0, reuse compliant; Vale first flagged
    `parcelize` and a bare `detektMain` in the records, fixed, then 0 errors
  implication: gates green so far; functionalTest and Qodana pending

- timestamp: 2026-11-28 (resume, scratch state verified)
  checked: scratch `git status`, `git show 2fb0031`, logs/after-errors.txt, logs/functional-test.log
  found: commit 2fb0031 holds the 9 rewrites (8 files, one UP-0016 marker each, two in UpstreamRecordCheck),
    docs/tooling.md paragraph, UP-0016 (`workaround: true`) and UP-0017 (`workaround: false`); tree clean, no
    `debug.set(true)` left; after-errors.txt 564 lines, none outside `*.gradle.kts`; the earlier functional-test.log
    stops at `> Task :build-logic:functionalTest` with no result (run was cut off)
  implication: only functionalTest, Qodana and the after-fix timing are missing

- timestamp: 2026-11-28 (guard feasibility for the blind spot)
  checked: detekt-core 2.0.0-alpha.6 sources `DetektMessageCollector.kt`, `Lifecycle.validateClasspath`; repo for a
    custom detekt rule module (`detektPlugins`)
  found: the collector only counts and prints the line at info level; no option fails the run on compiler errors; the
    repository has no custom detekt rule set
  implication: a guard against new `Action` lambdas needs either a new custom detekt rule module (feeds the governed
    detekt gate) or parsing of detekt debug output; neither is small, so it is put to the author instead of built here

- timestamp: 2026-11-28 (ADR-0018 note drafted in scratch)
  checked: ADR-0018 "Compiler warnings in build-logic" states detekt is the only gate in build-logic for three rules
  found: drafted one paragraph after the per-rule outcome naming the two limits with links to UP-0016/UP-0017 and
    docs/tooling.md; Vale 0, typos 0, editorconfig-checker 0 on the four changed docs
  implication: optional part of the proposal; the author decides whether the ADR carries it

- timestamp: 2026-11-28 (functionalTest, first attempt)
  checked: `./gradlew :build-logic:functionalTest` from the plain agent shell (logs/functional-test.log)
  found: ExecutableOnPathFunctionalTest and FormattingFunctionalTest fail; the plain shell has nvm node 24 while
    `.nvmrc` is 26, and `taplo` / `shfmt` are not on PATH (both come from mise: `mise exec -- which` finds node
    26.13.1, taplo 0.10.0, shfmt 3.14.1)
  implication: environment, not the fix; rerun under `mise exec --` as the CI job's mise-action provides the tools

- timestamp: 2026-11-28 (functionalTest, concurrency found)
  checked: process list
  found: two `mise x -- ./gradlew :build-logic:functionalTest` runs left by the previous session were still running
    in the same scratch copy and writing the same log, next to the plain-shell run; all three were cancelled
  implication: the first-attempt failures are doubly confounded (wrong PATH and three concurrent test tasks on one
    build dir); one clean run under `mise x --` to logs/functional-test-mise.log started

- timestamp: 2026-11-28 (overlap note from the original debugger instance)
  checked: process list after the original debugger agent was re-invoked by a background-task notification
  found: that agent, unaware of the continuation, started `mise x -- ./gradlew :build-logic:functionalTest --rerun`
    (logs/functional-test-2.log) about 23 s after the clean run to logs/functional-test-mise.log began (wrapper PID
    40312); it noticed the duplicate and cancelled its own run (PID 40758) after about 26 s. The clean run kept going.
    The original agent's earlier first run (logs/functional-test.log) was also hit by its own spotlessApply and CI build
    against the same build-logic directory, so it is no evidence either way
  implication: if functional-test-mise.log shows fixture failures, rerun once with nothing else touching the scratch
    copy before treating them as evidence; the original agent has stopped all work and does not touch the scratch copy

- timestamp: 2026-11-28 (functionalTest, second attempt)
  checked: logs/functional-test-mise.log (7m 36s)
  found: no test reported FAILED; the task failed at the end with `NoSuchFileException
    .../test-results/functionalTest/binary/in-progress-results-generic.bin`, consistent with the original agent's
    cancelled `--rerun` run cleaning the shared results directory mid-run
  implication: not a clean signal; third run (logs/functional-test-mise2.log) started with no other scratch Gradle
    build alive (process list checked)

- timestamp: 2026-11-28 19:37 (resume by the continuation debugger, functionalTest attempts 2 and 3 judged)
  checked: logs/functional-test-mise.log, logs/functional-test-mise2.log, the scratch
    `build-logic/build/test-results/functionalTest/` directory, process list
  found: functional-test-mise.log ends `BUILD FAILED in 7m 36s` at 19:35 with `NoSuchFileException
    .../functionalTest/binary/in-progress-results-generic.bin`; functional-test-mise2.log starts at 19:35 (configuration
    cache reused) and stops right after `functionalTestClasses UP-TO-DATE`, so its `functionalTest` start cleaned the
    shared results directory while the attempt-2 run was finishing; the mise2 run itself was then stopped (binary dir
    last touched 19:36, no XML reports, no Gradle client or test worker alive, the three Gradle 9.9.2 daemons idle at
    0 % CPU); scratch HEAD is 16ff2fb (ADR-0018 note) on top of 2fb0031, tree clean
  implication: both attempts are INCONCLUSIVE (overlapping runs on one build directory), not fixture failures; one
    clean `mise x --` run with nothing else touching the scratch copy is still required

- timestamp: 2026-11-28 19:45 (functionalTest, clean run)
  checked: exactly one `mise x -- ./gradlew :build-logic:functionalTest --rerun --console=plain` on scratch HEAD 16ff2fb
    (fix 2fb0031 plus the ADR note), started 19:37:57, wrapper PID 46476, no other Gradle client or test worker alive
    (logs/functional-test-clean.log, JUnit XML in `build-logic/build/test-results/functionalTest/`)
  found: `BUILD SUCCESSFUL in 7m 26s`; 28 classes, 305 tests, 0 failures, 0 errors, 0 skipped. The changed code is
    exercised by AdrCheckFunctionalTest (25), BuildScriptLintCheckFunctionalTest (8), ImageReferenceCheckFunctionalTest
    (19), UpstreamRecordCheckFunctionalTest (28), DiagramsFunctionalTest (17, RenderDiagrams), FormattingFunctionalTest
    (13, VerifyFormatterBinary and the `courses.root` value source GitIgnoredPaths) and ExecutableOnPathFunctionalTest
    (5, VerifyNodeVersion); ExecutableOnPath and Formatting, which failed under the plain agent shell, pass under mise
  implication: the anonymous-function rewrite preserves behaviour; the first-attempt failures were environment (PATH
    without mise's node 26, taplo, shfmt) plus overlap, as recorded

- timestamp: 2026-11-28 19:48 (Qodana on the scratch commit)
  checked: `QODANA_WORK_DIR=~/.cache/axon5-dcb-courses/detekt-debug/qodana scripts/qodana.sh` from the scratch repo
    (exports committed HEAD 16ff2fb; image pinned in qodana.yaml, profile `.qodana/profiles/courses.xml`,
    `failThreshold: 0`, no baseline; Gradle home and the pinned Axon plugin zip seeded by APFS clone from the default
    work dir, analysis cache emptied by the script) (logs/qodana.log, qodana/results/qodana.sarif.json)
  found: Gradle import succeeded (44 s) with modules `build-logic.main`, `build-logic.functionalTest`, `build-logic.test`
    in projectStructure/Modules.json; "Analysis results: 0 problem detected"; SARIF `results` 0,
    `executionSuccessful: true`, exit code 0
  implication: no IntelliJ inspection of the committed profile flags the anonymous functions with receiver or anything
    else in the 8 changed files; the Qodana gate stays green (blind spot "Qodana's reaction" closed)

- timestamp: 2026-11-28 19:52 (after-fix timing and revert-and-reconfirm)
  checked: `./gradlew -p build-logic detektMain --rerun -q`, warm daemon, scratch copy: first on 16ff2fb (warm-up 4.94 s,
    then 3.51 s, 3.09 s; logs/timing-after-*.log), then interleaved A/B: the 8 `.kt` files checked out from d71f037
    (warm-up 4.14 s, then 3.54 s, 3.35 s; 596 compiler errors), then back to 16ff2fb (warm-up 3.94 s, then 2.72 s,
    2.78 s, 2.82 s; 564 compiler errors) (logs/timing-ab-*.log); scratch tree clean afterwards
  found: after-fix runs 2.72 to 3.51 s versus 3.35 to 3.54 s before in the same session and the earlier 2.87 s /
    3.02 s baseline; the "compiler errors" line prints even with `-q`; reverting the 8 files brings back exactly the 32
    `.kt` errors (596), reapplying removes them (564)
  implication: no measurable slowdown (differences are within run-to-run noise); revert-and-reconfirm passes

- timestamp: 2026-11-28 19:53 (regression-guard candidate checked against history)
  checked: `git grep -nP '\b(exec|javaexec|visit)\s*\{'` over `build-logic/src/main/kotlin/**/*.kt` (comment lines
    dropped) on d71f037 and 16ff2fb, and over the `*.gradle.kts` scripts on 16ff2fb
  found: d71f037: exactly the 9 sites (GitIgnoredPaths:76, VerifyFormatterBinary:61, VerifyNodeVersion:65,
    RenderDiagrams:115, AdrCheck:66, BuildScriptLintCheck:40, ImageReferenceCheck:64, UpstreamRecordCheck:90 and :99);
    16ff2fb: 0; scripts: 0
  implication: a line rule with this pattern in BuildScriptLintCheck, limited to build-logic `.kt` files, would have
    caught every historical site and passes on the fix; it does not cover other `Action` APIs (`register`, `named`,
    `configureEach`, `copy`) that build-logic `.kt` does not use today

- timestamp: 2026-11-28 20:16-20:21 (landing in the agent worktree)
  checked: re-applied scratch 2fb0031 + 16ff2fb, compared with the scratch files, spotlessApply; added the decision-2A
    guard; `checkBuildScripts checkUpstreamRecords --rerun`; BuildScriptLintCheckFunctionalTest; three commits through
    the lefthook pre-commit hook (no --no-verify)
  found: the 8 rewritten `.kt` files, docs/tooling.md, ADR-0018 and UP-0017 byte-identical to scratch;
    BuildScriptLintCheck.kt and UP-0016 differ only by the decision-2A additions; both checks pass; 10/10 tests; commits
    401b360, d558703, 2284cc0
  implication: the landed scope is the approved candidate plus the guard, nothing more

- timestamp: 2026-11-28 20:22-20:47 (gates on the landed code)
  checked: `mise x -- ./gradlew assemble`; `mise x -- ./gradlew build -x :build-logic:functionalTest
    :command-service:integrationTest --rerun`; `scripts/qodana.sh` with its own QODANA_WORK_DIR on 2284cc0; exactly one
    `:build-logic:functionalTest --rerun`; editorconfig-checker, reuse lint, typos, Vale, spotless idempotence; detekt
    debug recount with a temporary `debug.set(true)` (reverted); guard mutation and guard-test RED check (both reverted)
  found: assemble and build green (266 tasks, command-service integrationTest 28/28); Qodana 0 problems;
    functionalTest 307/307; lint clean; 564 errors, all in `*.gradle.kts`, 0 in `.kt` (was 596); a reintroduced
    `execOperations.exec {` fails checkBuildScripts with `[action-lambda]` and the UP-0016 link; the failing-case test is
    RED (UnexpectedBuildSuccess) without the rule
  implication: fix and guard verified in the repository code (logs under ~/.cache/axon5-dcb-courses/detekt-debug/logs/,
    land-*.log)


## Eliminated

- hypothesis: detektMain lacks the plugin classpath / generated accessor classes (the trigger's classpath part)
  evidence: the classpath carries build-logic's compiled output, gradle-api, gradle-kotlin-dsl, the `libs` accessor
    classes and all plugin jars; the unresolved names are members of types that are on it (`ExecSpec.executable`,
    `FileVisitDetails.relativePath`, `Project.tasks`)
  timestamp: 2026-11-28

- hypothesis: the module type-resolved detekt tasks (and stale-suppression variants) are degraded too
  evidence: 0 compiler errors in all 22 executed module tasks and in build-logic detektFunctionalTest with debug on
  timestamp: 2026-11-28

- hypothesis: passing the SAM-with-receiver plugin through detekt's `freeCompilerArgs` fixes the `.kt` errors
  evidence: identical 32 errors with `-Xplugin`/`-P` on the CLI line; detekt never calls
    `registerCompilerPluginServices` (detekt/detekt#7531)
  timestamp: 2026-11-28

- hypothesis (fix option): analyse the precompiled scripts in light mode to drop their 564 errors
  evidence: the probe shows UnnecessaryNotNullOperator / UnnecessarySafeCall reporting script code today; light mode
    would silently lose them, a coverage regression
  timestamp: 2026-11-28

## Resolution

root_cause: "detekt 2.0.0-alpha.6 builds its standalone Analysis API session with one bare source module: (1) it
  registers no compiler plugins, so the SAM-with-receiver plugin that `kotlin-dsl` applies for `@HasImplicitReceiver`
  is missing and the bodies of the 9 Gradle `Action` lambdas in 8 build-logic `.kt` files lose their receiver
  (32 errors; detekt/detekt#7531, blocked on #9676); (2) it has no Gradle script definition, so the 8 precompiled
  `*.gradle.kts` plugins lose the implicit `Project` receiver, default imports and generated accessors (564 errors;
  detekt/detekt#5501). AND-gate for (1): the detekt limitation plus code relying on SAM-with-receiver."
fix: "merged as f560004 (agent worktree commits on d71f037): 401b360 rewrites the 9 `Action` lambdas in 8 build-logic
  `.kt` files as anonymous functions with an explicit receiver (`fun ExecSpec.() { }`, `fun FileVisitDetails.() { }`),
  one UP-0016 marker per site, adds UP-0016 (`workaround: true`, detekt#7531), UP-0017 (`workaround: false`,
  detekt#5501) and the docs/tooling.md paragraph; d558703 adds the `action-lambda` rule to BuildScriptLintCheck (paths
  under `build-logic/src/main/kotlin/` ending `.kt`, `\b(exec|javaexec|visit)\s*\{` on lines that are not comments,
  failure message links UP-0016, own UP-0016 marker) and two functional tests; 2284cc0 adds the ADR-0018 paragraph.
  The 564 script errors stay a documented residual (UP-0017, decision 1A)."
verification:
  target_test: { result: pass, detail: "worktree detektMain debug run: 564 errors, all in `*.gradle.kts`, 0 in `.kt`
    (was 596 with 32 in `.kt`); list identical to the scratch after-fix list" }
  mutation_check: { result: pass, mutant_killed: true, detail: "detekt probe `!isDirectory!!` killed after the rewrite;
    guard: reintroduced `execOperations.exec {` fails checkBuildScripts with the UP-0016 link; guard test RED without
    the rule" }
  no_op_deletion: { result: pass, deletion_justified_by_rca: n/a, detail: "same calls, explicit receiver type; only
    deletion is the GitIgnoredPaths comment about kotlin-dsl receivers, replaced by the UP-0016 marker" }
  adjacent_tests: { result: pass, suites_run: ["assemble", "build -x :build-logic:functionalTest
    :command-service:integrationTest --rerun (266 tasks, integrationTest 28/28)", "Qodana 0 problems on 2284cc0",
    ":build-logic:functionalTest --rerun 307/307", "checkBuildScripts/checkUpstreamRecords --rerun", "spotless
    idempotent", "editorconfig-checker", "reuse lint", "typos", "Vale"] }
  revert_and_reconfirm: { result: pass, bug_returned_on_revert: true, fixed_on_reapply: true, detail: "scratch: 8 files
    from d71f037 -> 596 errors, back -> 564; worktree recount 564" }
  timing: "detektMain warm 2.72-3.51 s after vs 3.35-3.54 s before: no change"
  human_verify: "confirmed by the author on 2026-11-28"
  guardrail_verdict: accepted
files_changed:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/GitIgnoredPaths.kt (governed)
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/VerifyFormatterBinary.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/VerifyNodeVersion.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheck.kt (governed)
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/BuildScriptLintCheck.kt (governed)
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ImageReferenceCheck.kt (governed)
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt (governed)
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/BuildScriptLintCheckFunctionalTest.kt
  - build-logic/src/main/kotlin/courses.governance.gradle.kts (governed; description only, 8b838a4)
  - docs/upstream/0016-detekt-compiler-plugins.md
  - docs/upstream/0017-detekt-precompiled-script-plugins.md
  - docs/tooling.md
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
