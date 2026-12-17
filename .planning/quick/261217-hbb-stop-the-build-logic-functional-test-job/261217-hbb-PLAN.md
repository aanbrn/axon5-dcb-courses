---
phase: quick-261217-hbb
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CiMavenMirrorFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureRateLimitFunctionalTest.kt
  - build-logic/build.gradle.kts
  - .github/workflows/ci.yml
  - scripts/ci/maven-central-mirror.init.gradle.kts
  - docs/adr/0016-ci-dependency-downloads.md
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
  - .planning/quick/261217-hbb-stop-the-build-logic-functional-test-job/261217-hbb-SUMMARY.md
autonomous: true
requirements: [CICD-01, INFRA-12]

estimate:
  tokens: 90000
  raw_tokens: 180000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Direction A: on CI every fixture build that GradleFixture runs puts the Maven Central mirror first in its plugin and dependency repositories, exactly once, because GradleFixture adds `--init-script scripts/ci/maven-central-mirror.init.gradle.kts` to the run when the switch is on; the switch is the environment variable COURSES_TESTKIT_MAVEN_MIRROR, which only the `Functional tests` step of ci.yml sets, handed to the test JVM as the system property `mavenCentralMirror`; nothing is copied into the TestKit home's init.d"
    - "Locally (variable unset) every fixture build resolves from exactly the repositories the settings declare, as before"
    - "CiMavenMirrorFunctionalTest opts out of the fixture's mirror, keeps its four tests with unchanged assertions, and they pass with the switch on and with it off"
    - "Two new tests pin the switch: a fixture with the switch on gets the mirror first exactly once, and a default fixture follows the COURSES_TESTKIT_MAVEN_MIRROR value of the run (mirror on CI, declared repositories locally), so a broken chain from ci.yml to GradleFixture fails on CI"
    - "Direction B (narrow): when the output of any fixture build carries Gradle's line `Received status code 429 from server`, whether the build failed, was expected to fail (runAndFail) or passed, the test fails with that line in its failure message, and GradleFixture writes the line to the test's standard error, which the functional-test tasks print on the console, so the unchanged scripts/ci/retry-on-rate-limit.sh sees it and reruns once"
    - "A passing run of the suite prints neither that line nor a STANDARD_ERROR block on the console, so a failure that is not a 429 is never retried; the wrapper and its shell test are unchanged and scan no result file"
    - "The testkit-deps cache key hashes the mirror script too; the ci.yml comments, the mirror script's header, ADR-0016 (dated amendment, the TestKit residual in Consequences) and ADR-0033 (dated amendment, The dependency caches) say how the fixtures resolve now and why"
    - "On the final commit `:build-logic:check`, the lanes with the switch on, the full `./gradlew build`, both architecture suites, spotlessCheck, the full scripts/lint.sh and scripts/qodana.sh (0 problems) pass"
  artifacts:
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
      provides: "The CI mirror switch of every fixture run and the HTTP 429 check that fails the test where the retry wrapper sees it"
      contains: "mavenCentralMirror"
    - path: "build-logic/build.gradle.kts"
      provides: "The argument provider that hands COURSES_TESTKIT_MAVEN_MIRROR to the test JVM as an @Input, and the test logging that prints the tests' standard error"
      contains: "COURSES_TESTKIT_MAVEN_MIRROR"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureRateLimitFunctionalTest.kt"
      provides: "The three 429 cases against a loopback server that answers every request with HTTP 429"
      contains: "class GradleFixtureRateLimitFunctionalTest"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CiMavenMirrorFunctionalTest.kt"
      provides: "The opt-out and the two switch tests"
      contains: "mavenCentralMirror = false"
    - path: ".github/workflows/ci.yml"
      provides: "The switch on the Functional tests step and the mirror script in the testkit-deps key"
      contains: "COURSES_TESTKIT_MAVEN_MIRROR: \"true\""
    - path: "docs/adr/0016-ci-dependency-downloads.md"
      provides: "The amendment that brings the mirror and the one retry to the TestKit fixture builds"
      contains: "Amendment of 2026-12-17"
    - path: "docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md"
      provides: "The amendment of the TestKit dependency cache (key, rationale, mirror)"
      contains: "Amendment of 2026-12-17"
  key_links:
    - from: ".github/workflows/ci.yml"
      to: "build-logic/build.gradle.kts"
      via: "COURSES_TESTKIT_MAVEN_MIRROR in the env of the Functional tests step, read with providers.environmentVariable"
    - from: "build-logic/build.gradle.kts"
      to: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
      via: "the system property mavenCentralMirror from an argument provider whose switch is an @Input"
    - from: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
      to: "scripts/ci/maven-central-mirror.init.gradle.kts"
      via: "--init-script added to every run of a fixture whose switch is on, resolved from the repoRoot property"
    - from: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
      to: "scripts/ci/retry-on-rate-limit.sh"
      via: "Gradle's 429 line written to the test's standard error, printed by the STANDARD_ERROR test logging event, matched by the wrapper's fixed text"
    - from: ".github/workflows/ci.yml"
      to: "scripts/ci/maven-central-mirror.init.gradle.kts"
      via: "hashFiles of the testkit-deps key"
---

<objective>
Stop the `Functional tests (build-logic)` job from failing for good when Maven Central answers HTTP 429, as diagnosed in
.planning/debug/testkit-429-after-dep-update.md. After #197 bumped Axon to 5.4.3, run 49977514630 failed 28 TestKit
tests: the bump changed the testkit-deps key, the prefix-restored cache lacked the two new BOM POMs, the fixture builds
(which have no mirror) fetched them from repo.maven.apache.org, the runner's IP got 429 for minutes, and
scripts/ci/retry-on-rate-limit.sh never retried because the fixture output never reached the job log.

The author chose direction A plus the narrow part of B and rejected C (warming the TestKit cache through the mirror):

- A. On CI the fixture builds use the Maven Central mirror. GradleFixture adds the mirror init script per run behind a
  CI-only switch that the functional-test job sets, never a copy into the shared TestKit home's init.d.
  CiMavenMirrorFunctionalTest opts out, because its subject is the repository order with and without the script. Locally
  the fixtures still resolve from the declared repositories.
- B (narrow). A 429 in any fixture build fails its test with Gradle's own line in the message, in a form that reaches
  the job console, so the existing wrapper does its one delayed retry. The wrapper's scan is not widened to result
  files, and no other failure is retried.

Purpose: a dependency update no longer fails main or a pull request because one runner IP is rate-limited, and a
fixture that still meets a 429 gets the second chance ADR-0016 designed, instead of failing invisibly.
Output: the switch (ci.yml, build-logic/build.gradle.kts, GradleFixture), the opt-out and switch tests, the 429 check
with its test logging and tests, the mirror script in the cache key, rewritten ci.yml and mirror-script comments, dated
amendments of ADR-0016 and ADR-0033, and the evidence in the SUMMARY.

Planner decisions (from the live code on 2026-12-17):

- P1. One switch, handed in like `testKitDir`. The `Functional tests` step sets `COURSES_TESTKIT_MAVEN_MIRROR: "true"`.
  The shared `configureEach` of the functional-test tasks in build-logic/build.gradle.kts adds an argument provider
  that passes `-DmavenCentralMirror=true|false`, read strictly from that variable (unset means false, any other text
  than true or false fails). The switch is an `@Input`, unlike the TestKit home: it decides which repositories the
  fixtures resolve from, so a result proven with it off must never stand in for a run with it on. The provider names no
  repository path, so the `"../X"` literal guard of scripts/ci/test-functional-test-inputs.sh sees nothing new; the
  script is already a declared input.
- P2. GradleFixture takes a constructor parameter `mavenCentralMirror: Boolean` whose default is the run's switch (the
  system property, absent means false, so an IDE run outside Gradle keeps the declared repositories). When it is true,
  `runner()` adds `--init-script` with the absolute path `repoRoot` + `scripts/ci/maven-central-mirror.init.gradle.kts`
  to every run. The opt-out is `mavenCentralMirror = false`.
- P3. The 429 line reaches the console through the test's standard error. Gradle's default console format for a test
  failure prints only the exception class and its location, never the message, and the full format would print 47 to
  138 KB of fixture output per real failure. So GradleFixture writes the distinct matched lines to `System.err` before it
  fails the test, and the functional-test tasks log the `STANDARD_ERROR` event next to `FAILED` (Gradle indents each
  printed line). Today no functional test writes to standard error (every result XML has an empty `system-err`), so a
  passing run stays quiet. The 429 tests capture their own standard error, so their expected echo never reaches the
  console and can never make the wrapper retry an unrelated failure.
- P4. The 429 check runs on every fixture build: on a result, on an `UnexpectedBuildFailure` and on an
  `UnexpectedBuildSuccess` (both are TestKit's `UnexpectedBuildResultException`, which carries the build result), and in
  `runAndFail` before `requireConventionsLoaded`, because a 429 during plugin resolution can also produce a "not found"
  text and must stay retryable. This covers the 21 failed `run` builds, the 7 `runAndFail` tests that failed with
  "Expected FAILED but actual was null" and the CycloneDX build that passed with a 429 in its output.
- P5. One 429 test uses a real loopback server, so Gradle 9.9.3 itself proves that its message carries the text the
  wrapper and GradleFixture look for; a Gradle upgrade that changes the wording then fails this test in its Renovate
  pull request instead of silently ending the retry. The passing-build case prints a copy of that line from the fixture
  build, because a build that tolerates a failed resolution would need more machinery for the same check.
- P6. Everything touched here is a functional-test input or under build-logic/src, so the key of the testkit-deps cache
  changes once anyway. Adding the mirror script to hashFiles keeps it changing with the repository identity the cached
  metadata is keyed under. The first main run after the merge restores the old entry by prefix and fetches the fixture
  metadata from the mirror once (experiment E1). The cache's growth is the separate todo "Keep the TestKit dependency
  cache from growing" and is out of scope.

Stop and report instead of working around it if: the mirror cannot be put in front of the fixture builds without
changing the repository assertions of a test other than CiMavenMirrorFunctionalTest (the full lanes run with the
switch on in Task 3 is that check); a change of governance/dependency-licences.json or of a required check name is
needed; or a suppression, a baseline, a disabled or skipped test or a relaxed threshold would be needed.

Planner checkpoints (2026-12-17): the assumption-delta scan returned `skipped: phase_unresolved` (a quick task has no
roadmap section; advisory, not raised). The schema push gate does not apply: no ORM or schema file is in scope. The API
coverage detector over the task description and over this plan returned `detected: false` (no signal), so no
`COVERAGE.md` is written: the task routes existing dependency downloads and integrates no external API. Security
enforcement is on (ASVS level 1, block on high): see the threat model.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/debug/testkit-429-after-dep-update.md
@build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
@build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CiMavenMirrorFunctionalTest.kt
@scripts/ci/retry-on-rate-limit.sh

Read only the named parts of these:
- `build-logic/build.gradle.kts`: the classes `PluginClasspath` and `TestKitHome` and the shared `configureEach` of the
  functional-test tasks (from `tasks.withType<Test>()` to the `TestKitHome` provider).
- `.github/workflows/ci.yml`: the `functional-test` job, from the `testkit-deps` comment to the `Functional tests` step.
- `scripts/ci/maven-central-mirror.init.gradle.kts`: the header comment.
- `docs/adr/0016-ci-dependency-downloads.md`: front matter, Decision Outcome, Consequences, Confirmation, More
  Information.
- `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md`: front matter, the section The dependency caches,
  the options "A dependency cache of the fixtures' own on CI, kept" and More Information.
- `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` and `docs/adr/0024-bounded-conflict-retry-and-typed-overload.md`:
  one "Amendment of ..." paragraph and the matching More Information bullet each, as the model of a dated amendment.

Skills: follow `.claude/skills/verify-touched-modules/SKILL.md` for every check, and
`.claude/skills/writing-for-readers/SKILL.md` for the ADR text and the rewritten comments.

Governed paths: `.github/workflows/ci.yml`, `build-logic/build.gradle.kts` and `scripts/ci/**` are governed. Change
them, and the ADRs, with the Edit or Write tool only, never with a shell write. The pull request needs the
`governance-approved` label; the orchestrator handles that at shipping time.

Commits end with the trailer `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`, exactly.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Resolve the TestKit fixtures through the mirror on CI, from the ci.yml switch to the fixture build</name>
  <files>.github/workflows/ci.yml, build-logic/build.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CiMavenMirrorFunctionalTest.kt, scripts/ci/maven-central-mirror.init.gradle.kts</files>
  <precondition>`git rev-parse HEAD` is the plan commit on top of 2a33be63, and `curl -sfI https://maven-central.storage-download.googleapis.com/maven2/org/axonframework/axon-framework-bom/5.4.3/axon-framework-bom-5.4.3.pom` succeeds (the run with the switch on resolves through the mirror).</precondition>
  <read_first>build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CiMavenMirrorFunctionalTest.kt, build-logic/build.gradle.kts (PluginClasspath, TestKitHome, the shared configureEach), .github/workflows/ci.yml (functional-test job), scripts/ci/maven-central-mirror.init.gradle.kts (header comment)</read_first>
  <action>
Wire the one path of direction A end to end (P1, P2). Keep every existing behaviour of GradleFixture and of the four
existing CiMavenMirrorFunctionalTest tests.

1. build-logic/build.gradle.kts: next to `TestKitHome`, add a small `CommandLineArgumentProvider` class (for example
   `MavenCentralMirrorSwitch`) with one `@get:Input` property of type `Provider<Boolean>` and `asArguments()` returning
   `-DmavenCentralMirror=` plus its value. KDoc it like `TestKitHome`, and say why the switch is an input while the home
   is internal (P1). In the shared `configureEach`, add it to `jvmArgumentProviders` with the value
   `providers.environmentVariable("COURSES_TESTKIT_MAVEN_MIRROR")` mapped through `toBooleanStrict()` and defaulting to
   false. Put a leading `//` comment above it: what it hands in, that only the CI `Functional tests` step sets the
   variable, and that ADR-0016 (amendment of 2026-12-17) owns the decision. Add no new `"../X"` string literal.
2. GradleFixture.kt: add the constructor parameter `mavenCentralMirror: Boolean` after `includeBuildLogic`, defaulting
   to the system property `mavenCentralMirror` parsed with `toBooleanStrict()` when present and false when absent. Hold
   the relative script path in one companion constant (for example `MAVEN_CENTRAL_MIRROR_SCRIPT`), and in `runner()`
   add `--init-script` with `repoRoot.resolve(...)` of it to the arguments of every run when the parameter is true. Add
   `@param mavenCentralMirror` to the class KDoc (the KDoc already has an `@param`, so every parameter needs one) and a
   paragraph that says: on CI the functional-test job turns the switch on, so every fixture build puts the Maven Central
   mirror in front of the declared repositories (ADR-0016); locally and in an IDE the switch is off; a test whose
   subject is the declared repositories passes false.
3. CiMavenMirrorFunctionalTest.kt: construct the class fixture with `mavenCentralMirror = false` and a comment that
   says why (its subject is the repository order with and without the script, so the fixture must never add the script
   itself). Do not change the assertions of the four existing tests. Let `mirrorScript` use the new constant. Add two
   tests that each build their own default-mode fixture (no included build, so no lock) in the test's `projectDir`, write
   only the root `build.gradle.kts` with the header, and run `help` with the probe init script:
   - `with the mirror switch on a fixture build puts the mirror first once`: `mavenCentralMirror = true`; assert the
     fixture build's plugins are exactly MIRROR then PLUGIN_PORTAL and its dependencies exactly MIRROR then
     MAVEN_CENTRAL.
   - `a fixture build follows the mirror switch of the run`: the default constructor; the expected lists are those of
     the test above when the test JVM's environment variable COURSES_TESTKIT_MAVEN_MIRROR is `true`, and otherwise the
     declared lists (plugins empty, dependencies MAVEN_CENTRAL only). This is the test that fails on CI if the chain from
     ci.yml through the build script to GradleFixture breaks.
   Refactor `runHelp` so the new tests reuse the probe (for example a parameter for the fixture). Update the class KDoc:
   it now also proves GradleFixture's switch, and its own fixture opts out.
4. .github/workflows/ci.yml, functional-test job (Edit tool, governed): in the env of the `Functional tests` step, add
   `COURSES_TESTKIT_MAVEN_MIRROR: "true"` with a comment that build-logic/build.gradle.kts hands it to GradleFixture,
   which then adds the mirror init script to every fixture build except CiMavenMirrorFunctionalTest's (ADR-0016). Add
   `'scripts/ci/maven-central-mirror.init.gradle.kts'` to the hashFiles list of the testkit-deps key. Rewrite the comment
   above the testkit-deps step so every sentence is true after this change: the fixtures keep a dependency cache of their
   own; on CI they now resolve through the mirror per build (switched on by the step below), not through a file in the
   TestKit home's init.d, which would reach CiMavenMirrorFunctionalTest's runs too; the mirror script is in the key
   because Gradle keys cached metadata per repository; drop the claims that the fixtures resolve from `mavenCentral()` on
   CI and that the outer read-only cache serves them nothing; say what the cache spares now (downloads from the mirror,
   and Maven Central for CiMavenMirrorFunctionalTest's declared-repository runs between dependency updates); cite
   ADR-0033 instead of restating sizes and timings. Keep the lock-file sentence.
5. scripts/ci/maven-central-mirror.init.gradle.kts (Edit tool, governed): in the header comment only, say that besides
   the `init.d` install of every Gradle job, GradleFixture passes the script with `--init-script` to the TestKit fixture
   builds of the `functional-test` job when COURSES_TESTKIT_MAVEN_MIRROR is set, and that local builds, local fixture
   builds and Renovate still read exactly the declared repositories. No code change.

Then run the checks of the verify block, fix what fails at its cause, and commit as
`ci: resolve the TestKit fixtures through the Maven Central mirror on CI`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.CiMavenMirrorFunctionalTest' --console=plain && grep -c 'tests="6" skipped="0" failures="0" errors="0"' build-logic/build/test-results/functionalTest/TEST-io.github.aanbrn.courses.buildlogic.CiMavenMirrorFunctionalTest.xml && COURSES_TESTKIT_MAVEN_MIRROR=true mise x -- ./gradlew :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.CiMavenMirrorFunctionalTest' --console=plain && grep -c 'tests="6" skipped="0" failures="0" errors="0"' build-logic/build/test-results/functionalTest/TEST-io.github.aanbrn.courses.buildlogic.CiMavenMirrorFunctionalTest.xml && grep -c 'COURSES_TESTKIT_MAVEN_MIRROR: "true"' .github/workflows/ci.yml && grep -E "key: testkit-deps-.*'scripts/ci/maven-central-mirror\.init\.gradle\.kts'" .github/workflows/ci.yml | wc -l && mise x -- scripts/lint.sh actionlint zizmor shell-tests</automated>
    Baselines on the plan's base 2a33be63: the result XML holds `tests="4"`, so each `tests="6"` count is [HEAD=0 EXPECT==1]
    after each run; `COURSES_TESTKIT_MAVEN_MIRROR: "true"` in ci.yml [HEAD=0 EXPECT==1]; the testkit-deps key line with
    the mirror script [HEAD=0 EXPECT==1]. Guard: `grep -c 'gradle-test-kit/init.d' .github/workflows/ci.yml`
    [HEAD=0 EXPECT==0 GUARD MUTATION: a step that installs the script into the TestKit home].
  </verify>
  <done>Both runs of CiMavenMirrorFunctionalTest pass with 6 tests, 0 skipped, once with the switch off and once with COURSES_TESTKIT_MAVEN_MIRROR=true, so the opt-out holds under the switch, a fixture with the switch on gets the mirror first exactly once, and the default fixture follows the run's variable; ci.yml sets the switch on the Functional tests step only and hashes the mirror script into the testkit-deps key; actionlint, zizmor and the shell tests pass; the change is committed.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: Fail a fixture test on HTTP 429 with Gradle's line where the retry wrapper sees it</name>
  <files>build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureRateLimitFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt, build-logic/build.gradle.kts</files>
  <read_first>build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt (run, runAndFail, requireConventionsLoaded), scripts/ci/retry-on-rate-limit.sh (RATE_LIMIT_MESSAGE and the usage), build-logic/build.gradle.kts (the shared configureEach)</read_first>
  <behavior>
    - Case 1: `run` of a fixture build that resolves a dependency from a loopback server answering 429 throws an IllegalStateException whose message contains `Received status code 429 from server`, and standard error, captured by the test, contains that text.
    - Case 2: `runAndFail` of the same build throws the same way instead of returning the failed result (before `requireConventionsLoaded` and before any assertion of the caller).
    - Case 3: `run` of a fixture build that succeeds but prints a copy of Gradle's 429 line throws the same way.
    - No test name, class name or KDoc of the class contains the 429 text, and every case keeps its echo off the real standard error, so a passing run prints neither the text nor a STANDARD_ERROR block.
  </behavior>
  <action>
Direction B, narrow (P3, P4, P5). Work test first.

RED. Create GradleFixtureRateLimitFunctionalTest.kt (`// SPDX-License-Identifier: MIT`, package
`io.github.aanbrn.courses.buildlogic`, a one-line class KDoc, backticked prose test names with block bodies, as the other
functional tests). Per test, start a JDK `com.sun.net.httpserver.HttpServer` bound to the loopback address on an ephemeral
port that answers every request with status 429 and no body, and stop it in a `finally` (or `@AfterEach`). Build the
fixture with `GradleFixture(projectDir, mavenCentralMirror = false)` and a comment that it resolves only from the
loopback server, so the run needs no network. Write into the fixture: an init script whose `gradle.beforeSettings` adds
that server as the first dependency repository (`maven`, `url` of the server, `isAllowInsecureProtocol = true`, because
it is plain HTTP on loopback), passed to each run with `--init-script`; a root `build.gradle.kts` with the header that
declares a configuration, one dependency on a coordinate that exists nowhere (a fixture-only group), a task that resolves
that configuration's files when it runs, and a task that only prints a copy of Gradle's 429 line (the form Gradle
prints, starting with `Could not GET` and naming a URL of the loopback server) and succeeds. Both tasks must run under
the configuration cache and isolated projects, which every fixture run enables. Capture standard error around each
fixture call by swapping `System.err` for a stream into a buffer and restoring the original in `finally` (tests of a
lane run one at a time in one JVM). Cases 1 to 3 as in the behaviour block, each asserting `shouldThrow` of
IllegalStateException with the 429 text in its message and the 429 text in the captured buffer. Keep the 429 text out of
every test name, the class name and the KDoc, because the console prints the names of failing tests. Run the class
(focused `--tests`); all three cases must fail. Commit as
`test(261217-hbb): add failing tests for HTTP 429 in fixture builds`.

GREEN.
1. GradleFixture.kt: hold the text `Received status code 429 from server` in one private constant, with a comment that
   it is the start of the line Gradle prints for a request answered with HTTP 429 and the same text
   scripts/ci/retry-on-rate-limit.sh matches on the console. Route `run` and `runAndFail` through one check: take the
   output of the returned result, or of the build result carried by a caught `UnexpectedBuildResultException`; when a
   line contains the text, write each distinct such line to `System.err`, then throw an IllegalStateException whose
   message names the cause (the build got HTTP 429 from a repository, so it proves nothing and CI retries the run once),
   lists those lines and ends with the full output, as `requireConventionsLoaded` does; keep a caught TestKit exception
   as the cause. Without such a line, return the result or rethrow the caught exception unchanged. In `runAndFail`, the
   check comes before `requireConventionsLoaded`. Update the KDoc of `run`, `runAndFail` and the class: a fixture build
   that met a 429 always fails its test, and why its line goes to standard error.
2. build-logic/build.gradle.kts (Edit tool, governed): in the shared `configureEach` of the functional-test tasks, set
   the test logging events to `FAILED` and `STANDARD_ERROR` (Gradle's lifecycle default is `FAILED` alone), with a
   leading comment: the console shows a test's standard error so that the 429 line GradleFixture writes there reaches
   scripts/ci/retry-on-rate-limit.sh; no functional test writes to standard error otherwise; standard output (the JUnit
   timeout thread dumps) stays off the console; ADR-0016, amendment of 2026-12-17.
3. Run the class again: all three cases pass, and the console of that run shows neither the 429 text nor a
   STANDARD_ERROR block (the verify block checks both). Commit as
   `ci: fail a fixture test on HTTP 429 where the rate-limit retry sees it`.

Console probe (evidence, never committed): temporarily change case 1 so the fixture call runs outside `shouldThrow`
and outside the capture, run
`RATE_LIMIT_RETRY_DELAY_SECONDS=0 scripts/ci/retry-on-rate-limit.sh mise x -- ./gradlew :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.GradleFixtureRateLimitFunctionalTest' --console=plain`
in the foreground with its output in a log under a `mktemp -d` directory and the exit status appended, and confirm: a
STANDARD_ERROR block of case 1 carries the 429 line, the wrapper prints its `retry-on-rate-limit: a server answered HTTP
429` announcement, Gradle runs a second time, and the exit status is not 0. Restore the file with `git checkout --` and
confirm `git status --porcelain` lists nothing for it. Put the matching log lines (the STANDARD_ERROR block, the
announcement, both `BUILD FAILED` lines and the exit status) in the SUMMARY.
  </action>
  <verify>
    <automated>d=$(mktemp -d) && mise x -- ./gradlew :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.GradleFixtureRateLimitFunctionalTest' --console=plain >"$d/rate-limit.log" 2>&1 && grep -c 'tests="3" skipped="0" failures="0" errors="0"' build-logic/build/test-results/functionalTest/TEST-io.github.aanbrn.courses.buildlogic.GradleFixtureRateLimitFunctionalTest.xml && test "$(grep -c -F 'Received status code 429 from server' "$d/rate-limit.log")" = 0 && test "$(grep -c -F 'STANDARD_ERROR' "$d/rate-limit.log")" = 0 && test -z "$(git status --porcelain -- build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureRateLimitFunctionalTest.kt)"</automated>
    <!-- planner-discipline-allow: Received status code 429 from server -->
    <!-- planner-discipline-allow: STANDARD_ERROR -->
    Baselines: the result XML does not exist on 2a33be63 [HEAD=error:2 EXPECT==1]; the 429 text on the console of the
    passing run [HEAD=0 EXPECT==0 GUARD MUTATION: drop the capture in one case, which prints the text]; STANDARD_ERROR on
    that console [HEAD=0 EXPECT==0 GUARD MUTATION: a test that writes to standard error]; the final `git status` check
    proves the console probe was reverted.
  </verify>
  <done>The three cases fail before GREEN and pass after it; a fixture build that met a 429 fails its test in run, in runAndFail and on a passing build, with Gradle's line in the message and on standard error; the functional-test tasks print the tests' standard error; a passing run prints neither the 429 text nor a STANDARD_ERROR block; the reverted console probe showed the wrapper's retry on the line; scripts/ci/retry-on-rate-limit.sh and its test are untouched; both commits are made.</done>
</task>

<task type="auto">
  <name>Task 3: Amend ADR-0016 and ADR-0033, then run every gate on the final commit</name>
  <files>docs/adr/0016-ci-dependency-downloads.md, docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md</files>
  <read_first>docs/adr/0016-ci-dependency-downloads.md, docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md (The dependency caches, the kept-cache option, More Information), one "Amendment of ..." paragraph each in docs/adr/0018-qodana-profile-and-axon-framework-plugin.md and docs/adr/0024-bounded-conflict-retry-and-typed-overload.md, .claude/skills/writing-for-readers/SKILL.md</read_first>
  <action>
Write both amendments as the repository writes dated amendments: a paragraph that starts `Amendment of 2026-12-17
(author decision, recorded by quick task 261217-hbb; debug session testkit-429-after-dep-update):`, in-place edits of
every sentence the change makes false, each marked `(amendment of 2026-12-17)`, a More Information bullet that starts
`The amendment of 2026-12-17`, and the front matter `date: "2026-12-17"`. Tell it as a story from the failure the reader
knows to what changes (writing-for-readers). Each rule lives in one ADR (ADR-0029): ADR-0016 owns how fixtures download
and how a 429 is retried; ADR-0033 owns the TestKit cache and cites ADR-0016 for the mirror.

1. ADR-0016 (Edit tool):
   - Decision Outcome: the amendment paragraph after the bullet list. What happened: after #197 the testkit-deps key
     changed, the restored entry lacked the two new BOM POMs, the fixtures fetched them from Maven Central, the runner's
     IP got 429 for minutes, 28 tests failed and the wrapper never retried, because the fixture output reached only the
     reports. What changes: on CI GradleFixture adds this script to every fixture build with `--init-script`, switched by
     COURSES_TESTKIT_MAVEN_MIRROR, which only the `Functional tests` step sets; not as a file in the TestKit home's
     init.d, because that reaches every build of the shared home, CiMavenMirrorFunctionalTest's declared-repository runs
     included, which opt out; local fixture builds are unchanged. And: a 429 in any fixture build fails its test with
     Gradle's line in the message and on the test's standard error, which the functional-test tasks print, so the
     unchanged wrapper reruns the step once. Rejected, one reason each: the copy into the TestKit init.d (above); warming
     the TestKit cache through the mirror (Gradle keeps metadata per repository, so a mirror-warmed cache cannot serve
     builds that declare `mavenCentral()`, experiment E1); widening the wrapper's scan to the result files (the 7
     runAndFail failures carry no 429 there, and it would change a governed script's contract); the full exception
     format (47 to 138 KB of fixture output per real failure).
   - Consequences: rewrite the TestKit half of the "two residuals" bullet (the qodana half stays): what remains is the run
     of CiMavenMirrorFunctionalTest without the script, which resolves build-logic's classpath from the Plugin Portal and
     Maven Central, so an update of a build-logic dependency still exposes that one test, and its 429 now gets the retry.
     Add a Bad bullet: the retry runs on the same runner IP after 60 seconds, and Sonatype publishes no block duration,
     so the retry can meet the 429 again. Add a Good bullet: a fixture build that tolerates a 429 (the CycloneDX case) no
     longer passes with degraded output.
   - Confirmation: name the two new CiMavenMirrorFunctionalTest tests and GradleFixtureRateLimitFunctionalTest, including
     the loopback case that pins Gradle's wording, which the wrapper relies on too.
   - More Information: the bullet with the quick task, the debug session path and run 49977514630.
2. ADR-0033 (Edit tool), section The dependency caches and its neighbours:
   - The summary bullets: the lock files and `gc.properties` stay out; the mirror script is now part of the key; the
     reason to keep the cache becomes what it spares now (most fixture downloads from the mirror, and Maven Central for
     the declared-repository runs of CiMavenMirrorFunctionalTest between dependency updates).
   - The paragraph that says the read-only outer cache serves the fixtures nothing on the runner: keep it as the
     situation before the amendment and add that the fixtures now put the same mirror first, so that cache is expected
     to serve them; say that this follows from Gradle's per-repository keying and is not measured.
   - The Restore bullet: add the mirror script to the hashed files and say why (the cached metadata is keyed by
     repository, so the script that defines one is part of what the entry holds).
   - The `The mirror.` bullet: the TestKit home's init.d stays empty; on CI each fixture build gets the mirror from
     GradleFixture (ADR-0016, amendment of 2026-12-17) and CiMavenMirrorFunctionalTest opts out; the first run after the
     change fetches the fixture metadata from the mirror once and reuses the cached artifacts after a checksum fetch
     (E1).
   - The paragraph and the option "A dependency cache of the fixtures' own on CI, kept" that say it spares Maven Central
     about 400 MB: the new reason, marked.
   - The amendment paragraph at the end of The dependency caches, and the More Information bullet.
   Leave the stated size of the entry as it is: its growth is the separate todo.

Run the verify block, fix findings at their cause, and commit as
`docs(adr): amend ADR-0016 and ADR-0033 for the mirror and the 429 retry of the TestKit fixtures`. Then run the plan's
`<verification>` gates on that commit and write the SUMMARY with the Verification list of the verify-touched-modules
skill.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain && grep -c '^date: "2026-12-17"$' docs/adr/0016-ci-dependency-downloads.md && grep -c '^date: "2026-12-17"$' docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md && grep -c '^Amendment of 2026-12-17' docs/adr/0016-ci-dependency-downloads.md && grep -c '^Amendment of 2026-12-17' docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md && grep -c -F '261217-hbb' docs/adr/0016-ci-dependency-downloads.md && grep -c -F '261217-hbb' docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md && mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles && git diff --exit-code 2a33be63 -- scripts/ci/retry-on-rate-limit.sh scripts/ci/test-retry-on-rate-limit.sh .github/actions/maven-central-mirror</automated>
    The last command is a guard: its exit status [HEAD=0 EXPECT==0 GUARD MUTATION: any edit of the wrapper, its test or the init.d action].
    Baselines on 2a33be63: each `date` line [HEAD=0 EXPECT==1]; each amendment paragraph [HEAD=0 EXPECT>=1];
    each `261217-hbb` reference [HEAD=0 EXPECT>=1]. Review aid, not a count gate: `grep -n -F -e 'mavenCentral()' -e 'serves the fixtures nothing' -e '400 MB' docs/adr/0016-ci-dependency-downloads.md docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md .github/workflows/ci.yml`
    (HEAD: 0 hits in ADR-0016, 2, 1 and 3 in ADR-0033, 1, 1 and 1 in ci.yml); every hit left must be true after the
    change or marked as the situation before the amendment.
  </verify>
  <done>Both ADRs carry a dated amendment of 2026-12-17 with in-place corrections, a More Information bullet and the new date; no sentence in either ADR or in ci.yml still states as current that the CI fixtures resolve from Maven Central, that the outer cache serves them nothing or that the cache spares Maven Central 400 MB; checkAdrs, both architecture suites, spotlessCheck and the prose lint steps pass; the commit is made; the verification gates below pass on it and the SUMMARY lists them.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| CI runner -> Maven Central mirror (Google) | The fixture builds of the functional-test job now download through the mirror first |
| Fixture build output -> job console | Lines of a fixture build's output now reach the public job log through the test's standard error |
| Job console -> retry wrapper | The wrapper decides a rerun from text on the console |
| Test JVM -> loopback HTTP server | A test-only server on 127.0.0.1 answers 429 |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-hbb-01 | Tampering | Fixture dependencies from the unverified mirror | medium | accept | The same source, script and trust position as the outer builds, accepted by the author on 2026-11-25 (ADR-0016); integrity rests on HTTPS and the operator until dependency verification lands with CICD-05 in Phase 6; locally nothing changes |
| T-hbb-02 | Denial of service | A mirror 5xx or outage fails fixture builds on CI | medium | accept | ADR-0016 accepted the mirror's availability for every Gradle job; a 5xx fails loudly and is not retried, a 404 falls through to the declared repository |
| T-hbb-03 | Tampering | A retry that turns a real failure green | medium | mitigate | GradleFixture writes only lines that carry Gradle's fixed 429 text and only from a build that met a 429, and always fails that test; the 429 tests capture their echo and no test name carries the text, so a passing run's console holds none (Task 2 and the verification gates); the wrapper is unchanged: one retry, the second result final, and its shell test still proves that a failure without the text is not retried |
| T-hbb-04 | Spoofing | A workflow command smuggled into the job log through an echoed line | low | mitigate | Only lines containing the fixed text are echoed; Gradle's test logging indents every standard-error line, and a workflow command must start its line; the wrapper's announcement stays fixed text |
| T-hbb-05 | Information disclosure | Fixture output in the public job log | low | mitigate | Only the matched request-failure lines (a public repository URL and the status) are echoed, never the full output or the environment; the full output stays in the reports and artifacts as before |
| T-hbb-06 | Tampering | Governed files ci.yml, build-logic/build.gradle.kts and scripts/ci/maven-central-mirror.init.gradle.kts | medium | mitigate | Edit or Write tool only, the `governance-approved` label and the orchestrator's reading of the governed diff before the merge; the wrapper stays byte-identical (verification guard) |
| T-hbb-07 | Denial of service | A switch that silently stays off on CI, which brings the 429 failure back | medium | mitigate | `a fixture build follows the mirror switch of the run` fails on CI when the chain from ci.yml to GradleFixture breaks; the switch is an `@Input`, so a result proven without it never stands in for a CI run |
| T-hbb-08 | Elevation of privilege | The loopback HTTP server of the 429 tests | low | accept | Bound to the loopback address on an ephemeral port for one test, answers only 429 with no body, stopped in `finally` |
| T-hbb-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is planned; every tool runs from the `mise.lock` pins and no new Gradle dependency is added (the HTTP server is part of the JDK) |
</threat_model>

<verification>
Run on the final commit, in the foreground, each with its output in a log under a `mktemp -d` directory and the exit
status appended (verify-touched-modules, section 4):

1. `mise x -- ./gradlew :build-logic:check --console=plain` (switch off, as every local run): exit 0, and the log holds
   0 lines with `Received status code 429 from server` and 0 lines with `STANDARD_ERROR`.
2. `COURSES_TESTKIT_MAVEN_MIRROR=true mise x -- ./gradlew :build-logic:functionalTestLanes --console=plain` (as the CI
   job runs it): exit 0, the same two counts are 0, and the lane XML results count the whole suite with 0 failures and
   0 skipped. This is the check that no test other than CiMavenMirrorFunctionalTest depends on the declared repository
   order; a failure there is a stop-and-report condition, not something to work around.
3. `mise x -- ./gradlew build --console=plain` (the regression gate; needs Docker).
4. `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain`.
5. `mise x -- scripts/lint.sh` (every step, including shell-tests, actionlint and zizmor).
6. `scripts/qodana.sh`: exit 0 with 0 problems on the committed HEAD.
7. The guard of Task 3 still exits 0: the wrapper, its shell test and the init.d action are byte-identical to 2a33be63.

<!-- planner-discipline-allow: Received status code 429 from server -->
<!-- planner-discipline-allow: STANDARD_ERROR -->

After the push (orchestrator): the pull request's `Functional tests (build-logic)` job runs the suite (ci.yml, scripts/ci
and build-logic are inputs) with the switch on and passes, which runs `a fixture build follows the mirror switch of the
run` on CI; after the merge, the first main run restores the old testkit-deps entry by prefix and saves one under the
new key.
</verification>

<success_criteria>
- On CI the fixture builds resolve through the Maven Central mirror first, switched by the Functional tests step, with
  CiMavenMirrorFunctionalTest opted out and its assertions unchanged; locally nothing changes.
- A 429 in any fixture build fails its test with Gradle's line in the message and on the console, so the unchanged
  wrapper retries once, and a passing run's console never carries that line.
- The testkit-deps key hashes the mirror script; the ci.yml and mirror-script comments, ADR-0016 and ADR-0033 are true
  after the change and carry the dated amendments.
- Every gate of the verification list passes on the final commit, and the SUMMARY lists them with their results.
</success_criteria>

<output>
Create `.planning/quick/261217-hbb-stop-the-build-logic-functional-test-job/261217-hbb-SUMMARY.md` when done
</output>
