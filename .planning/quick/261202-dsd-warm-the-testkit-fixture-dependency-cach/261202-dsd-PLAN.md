---
phase: quick-261202-dsd
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/build.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt
  - .github/workflows/ci.yml
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - docs/tooling.md
  - .planning/todos/completed/2026-11-30-parallelise-build-logic-testkit-suite.md
autonomous: true
requirements: [CICD-01, INFRA-12, TEST-11]

estimate:
  tokens: 110000
  raw_tokens: 110000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "Decision 1: on CI the `functional-test` job gives the TestKit fixtures a stable TestKit home (`COURSES_TESTKIT_DIR: ${{ runner.temp }}/gradle-test-kit` on the `Functional tests` step), restores its `caches/modules-2` (without `*.lock` and `gc.properties`) with the SHA-pinned `actions/cache/restore` before the suite, and saves it with `actions/cache/save` only when `github.ref == 'refs/heads/main'`, the suite passed and the key was not an exact hit; pull-request runs only read it"
    - "Decision 1: the cache key covers what decides the fixtures' dependencies (gradle/libs.versions.toml, gradle/wrapper/gradle-wrapper.properties, platform/build.gradle.kts, build-logic/*.gradle.kts, build-logic/src/**) under a prefix of its own with a prefix restore key; the restore and save steps use identical path lists; the mirror init script is never installed into the TestKit home, so the fixtures keep resolving from `mavenCentral()`, the repository the cached entries were written under, and CiMavenMirrorFunctionalTest keeps testing what it tests"
    - "Decision 1: when the test JVM has no `testKitDir` system property (every local run, because `COURSES_TESTKIT_DIR` is unset), the fixtures use TestKit's default home under build-logic/build/tmp/functionalTest/work exactly as before, and the location never enters the functionalTest task's cache key"
    - "Decision 2: `different majors fail and name the regeneration command` runs in the default (injected) fixture mode with the daemon JVM properties at 25 and `.java-version` at 21 and asserts `updateDaemonJvm`, `toolchainVersion=25` and `JDK 21`; no fixture daemon runs on JDK 21; exactly five tests keep the included mode (the four of CiMavenMirrorFunctionalTest and `check depends on checkDiagrams` of DiagramsFunctionalTest); the last test of DaemonJvmCheckFunctionalTest keeps its own purpose (up to date, then drift after an edit)"
    - "The suite still counts exactly 308 tests and 0 skipped in 28 XML result files, `GradleFixture.runAndFail` still rejects plugin-load failures, and the canary test is unchanged"
    - "Decision 4: every run of the job that executes the suite uploads `build-logic/build/test-results/functionalTest/*.xml` as the artifact `functional-test-results`, while the HTML reports keep their failure-or-cancel upload; every step after `suite-inputs` keeps the skip condition"
    - "scripts/ci/functional-test-inputs.sh is unchanged, `bash scripts/ci/test-functional-test-inputs.sh` reports `131 passed, 0 failed`, and build-logic/build.gradle.kts gains no `\"../X\"` literal for the drift guard"
    - "The ADR-0010 amendment of 2026-12-02, docs/tooling.md and the completed parallelisation todo describe the TestKit dependency cache, the five included-mode tests, the XML upload and the measured local effect (CI-like cold outer Gradle home: baseline, after with a cold TestKit home, after with a restored dependency cache); no CI number is claimed before a CI run measured it"
    - "On the committed HEAD every gate of the verify-touched-modules skill and every CI lint step passes and `scripts/qodana.sh` exits 0; nothing is pushed"
  artifacts:
    - path: "build-logic/build.gradle.kts"
      provides: "A CommandLineArgumentProvider that forwards `COURSES_TESTKIT_DIR` to the functionalTest JVM as `-DtestKitDir=...` only when set, its location `@Internal`"
      contains: "COURSES_TESTKIT_DIR"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
      provides: "`withTestKitDir` from the optional `testKitDir` system property; KDoc for the TestKit home and the reasons for the included mode"
      contains: "withTestKitDir"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt"
      provides: "The mismatch test in default mode with the full-message assertions"
      contains: "toolchainVersion=25"
    - path: ".github/workflows/ci.yml"
      provides: "Restore and main-only save of the TestKit dependency cache, the step env, the always-on XML upload"
      contains: "functional-test-results"
    - path: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      provides: "The amendment of 2026-12-02 extended with the cache, the five included-mode tests and the measured effect"
      contains: "COURSES_TESTKIT_DIR"
  key_links:
    - from: ".github/workflows/ci.yml"
      to: "build-logic/build.gradle.kts"
      via: "the `COURSES_TESTKIT_DIR` environment variable of the `Functional tests` step, read lazily through `providers.environmentVariable`"
      pattern: "COURSES_TESTKIT_DIR"
    - from: "build-logic/build.gradle.kts"
      to: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt"
      via: "the test-JVM system property `testKitDir`, which GradleFixture passes to `GradleRunner.withTestKitDir`"
      pattern: "testKitDir"
    - from: ".github/workflows/ci.yml"
      to: ".github/workflows/ci.yml"
      via: "the cache `path` lists `${{ runner.temp }}/gradle-test-kit/caches/modules-2`, the directory below the `COURSES_TESTKIT_DIR` value, identically in the restore and the save step"
      pattern: "gradle-test-kit/caches/modules-2"
---

<objective>
Make the four-fork build-logic TestKit suite gain on the CI runner what it gains locally, by applying the author's
decisions of 2026-12-02 on the diagnose-only debug session `testkit-ci-speedup-gap`:

- Decision 1 (fix 1 of the session): warm the fixtures' dependency cache on CI. The session proved that the outer
  Gradle home serves the fixtures nothing on CI (it holds only the outer build's artifacts, written under the CI-only
  mirror repository, and Gradle keys its cache per repository), so every CI run downloads about 420 MB of fixture
  dependencies into a fresh TestKit home (cold 474 s against warm 258 s in a 4-CPU emulation). The fixtures get a
  stable TestKit home through a system property, absent locally, and the `functional-test` job restores and saves that
  home's `caches/modules-2` with `actions/cache`, written from main only. The mirror init script stays out of the
  TestKit home, because it would change what CiMavenMirrorFunctionalTest tests and the cache key matches the fixtures'
  own repository only without it.
- Decision 2 (replaces fix 2 of the session; the private build-logic copy is NOT built): rewrite
  `different majors fail and name the regeneration command` of DaemonJvmCheckFunctionalTest so that no fixture daemon
  runs on JDK 21: daemon JVM properties at the build JDK (25), the injected default-mode fixture, the major mismatch
  through `.java-version`, and the full failure message asserted. The test leaves the included mode, so five tests keep
  it, the JDK 21 compile of the real build-logic under the cross-fork lock disappears, and the fork that runs
  CiMavenMirrorFunctionalTest no longer recompiles build-logic on JDK 25 after it.
- Decision 4 (fix 4 of the session): upload the functional-test XML results on every run that executes the suite, so
  CI test windows can be compared over runs.

The suite count stays exact (308 tests, 0 skipped), the guard against vacuous passes stays, and the inputs script of
the job and its drift guard stay consistent. The ADR-0010 amendment of 2026-12-02 and docs/tooling.md record what
changed and the measured local effect; the real CI effect is read later from the pull request's own run (cold, no cache
saved yet) and the main runs after the merge (the first saves the cache, the next is the first warm one).

Governed files: build-logic/build.gradle.kts and .github/workflows/ci.yml (scripts/ci/** is governed too and stays
untouched). Change them only with the Edit tool, never with shell writes; the merge hook asks the author when the branch
comes back into the main checkout. The executor never pushes.

Output: the CI dependency cache with its build-logic and fixture wiring, the rewritten mismatch test, the XML upload,
local measurements before and after, and the updated records.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.claude/skills/verify-touched-modules/SKILL.md
@.planning/debug/testkit-ci-speedup-gap.md
@.planning/quick/261201-x4k-parallelise-the-build-logic-testkit-suit/261201-x4k-SUMMARY.md
@build-logic/build.gradle.kts
@build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
@build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt

Facts observed at planning time (HEAD 90e6a1b on gsd/phase-4-testkit-ci-cache):
- TestKit's default home is `build-logic/build/tmp/functionalTest/work/.gradle-test-kit` (the Test task's temporary
  work directory). After a full local suite its `caches/modules-2` held 428 MB (`files-2.1`, `metadata-2.107`), and the
  only lock and cleanup files in it were `modules-2.lock` and `gc.properties`, both at its top level. Gradle's
  dependency-caching guide allows copying `caches/modules-<version>` between machines and says not to copy the
  `*.lock` and `gc.properties` files; creator and consumer must use compatible Gradle versions (hence the wrapper
  properties in the key).
- GradleFixture `runner()` never calls `withTestKitDir`; it passes `GRADLE_RO_DEP_CACHE` (system property
  `outerGradleCaches`) and an optional `PATH` through `withEnvironment`. The companion has a private
  `requiredProperty`. detekt checks GradleFixture fully, and in quick task 261201-x4k TooManyFunctions (threshold 11)
  forced helpers out of the class into file-level private declarations; add no new class or companion member.
- build-logic/build.gradle.kts already uses the pattern this plan needs: the `PluginClasspath`
  `CommandLineArgumentProvider` registered through `jvmArgumentProviders +=`. It holds 15 `"../X"` literals, which
  the drift guard of scripts/ci/test-functional-test-inputs.sh reads; that script reports `131 passed, 0 failed` at HEAD.
- gradle.properties enables the build cache and the configuration cache, so the functionalTest task is cacheable and
  every timing run uses `--rerun`; a value that only exists on CI must not change the task's cache key.
- .github/workflows/ci.yml, job `functional-test` (lines 187-272): checkout (depth 2), `suite-inputs`, then eight
  steps that each carry `if: steps.suite-inputs.outputs.skip != 'true'` (setup-java, setup-node, mise version,
  mise-action, setup-gradle with `cache-read-only: ${{ github.ref != 'refs/heads/main' }}`, the mirror action,
  `Functional tests`, the failure-or-cancel HTML report upload). The `qodana` job (lines 531-548) is the in-repo
  pattern for a main-only cache: `actions/cache/restore@55cc8345863c7cc4c66a329aec7e433d2d1c52a9 # v6.1.0` with
  `id`, `key`, `restore-keys`, then `actions/cache/save@55cc8345863c7cc4c66a329aec7e433d2d1c52a9 # v6.1.0` with
  `if: github.ref == 'refs/heads/main' && steps.<id>.outputs.cache-hit != 'true'` and
  `key: ${{ steps.<id>.outputs.cache-primary-key }}`. Uploads use
  `actions/upload-artifact@cf430e030ddbb5b0abf93d22962f4752f3646cd9 # v7.0.2`. The `runner` context is not available in
  job-level `env`, only in step `env` and `with`.
- .github/actions/maven-central-mirror installs scripts/ci/maven-central-mirror.init.gradle.kts into
  `${GRADLE_USER_HOME:-$HOME/.gradle}/init.d/maven-central-mirror.init.gradle.kts`. CiMavenMirrorFunctionalTest passes
  the script with `--init-script`, so no TestKit home ever needs an `init.d`.
- DaemonJvmConsistencyCheck fails with: `.java-version requires JDK <java-version major>, but
  gradle/gradle-daemon-jvm.properties has toolchainVersion=<properties value>. Run ./gradlew updateDaemonJvm ...`
  (backticks around the command in the source). DaemonJvmCheckFunctionalTest has nine tests; all but the mismatch test
  use the class's lazy default-mode governance fixture with properties at 25; its last test,
  `a second run with unchanged inputs is up to date and drift is still caught`, ends by setting `.java-version` to 21
  against properties at 25 and asserts only `updateDaemonJvm`.
- Included mode at HEAD: CiMavenMirrorFunctionalTest (all four tests), DiagramsFunctionalTest
  (`check depends on checkDiagrams`) and the DaemonJvm mismatch test, one opt-in each in those three files. Living text
  that counts or lists them: the class KDoc of GradleFixture (lines 13-34), the ADR-0010 amendment of 2026-12-02
  (lines 149-156 and the More Information bullet near line 276) and the Resolution of the completed todo
  .planning/todos/completed/2026-11-30-parallelise-build-logic-testkit-suite.md. Quick-task and debug artifacts are
  historical records and stay as they are.
- No functional test forwards fixture build output to the test JVM's stdout, so the XML results hold test names,
  timings and assertion messages only.
- Governed: `.github/**`, `scripts/ci/**`, `build-logic/build.gradle.kts`. Not governed: build-logic/src/functionalTest,
  docs/, .planning/todos/.
- Always run Gradle as `mise x -- ./gradlew ...` (the suite needs node, shfmt and taplo from mise). Never run
  `./gradlew --stop` against the default Gradle user home; it is only allowed with `GRADLE_USER_HOME` set to a
  measurement home of this plan.

Measurement protocol (Task 1 run R0, Task 2 runs R1 and R2; "where feasible": if a run cannot complete, record why and
go on):
- `M="$HOME/.cache/axon5-dcb-courses/quick-261202-dsd"`. For run `<r>`, a fresh outer Gradle home `OUTER="$M/outer-<r>"`
  that emulates the CI runner: `mkdir -p "$OUTER/init.d"`, copy scripts/ci/maven-central-mirror.init.gradle.kts into
  `$OUTER/init.d/maven-central-mirror.init.gradle.kts` (what the mirror action does on CI, so the outer cache is keyed
  to the mirror and serves the fixtures nothing, as on the runner), and `ln -s "$HOME/.gradle/wrapper" "$OUTER/wrapper"`
  (reuses the Gradle distribution only, no dependency cache).
- Command: `GRADLE_USER_HOME="$OUTER" mise x -- ./gradlew :build-logic:functionalTest --rerun --console=plain`, plus
  `COURSES_TESTKIT_DIR=...` where the run names one. A run outlasts the foreground timeout: start it with
  `run_in_background`, log to `$M/<r>.log` with the exit status as the last line, wait for the completion notification
  and do no other Gradle or TestKit work meanwhile (skill section 4).
- Record per run in `$M/measurements.md`: exit status, Gradle's `BUILD ... in` duration, the XML window (latest
  `timestamp` + `time` minus earliest `timestamp` over build-logic/build/test-results/functionalTest/TEST-*.xml), the sum
  of class times, the file count and the sums of `tests` and `skipped`, the class that ends last, and `du -sh` of the
  TestKit home's `caches/modules-2`. Compute them with one small script under `$M`, run with `python3 -I`. Copy the XML
  directory to `$M/<r>-xml/` before the next run overwrites it. Record the machine once (`sysctl -n hw.ncpu hw.memsize`,
  `sw_vers -productVersion`, `mise x -- java -version`) and `uptime` before each run.
- After each run: `GRADLE_USER_HOME="$OUTER" mise x -- ./gradlew --stop`.
- R0 (Task 1, before any edit): the untouched tree, `build-logic/build/tmp/functionalTest` deleted, no
  `COURSES_TESTKIT_DIR`. R1 (Task 2, all code changes in): `COURSES_TESTKIT_DIR="$M/tk-cold"`, fresh. R2 (Task 2):
  a fresh `$M/tk-warm` seeded with only `caches/modules-2` of tk-cold, without `*.lock` and `gc.properties` (an `rsync -a`
  with those two excludes), which is exactly what the CI restore step gives the fixtures.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Baseline, then the TestKit dependency cache end to end (CI step env, testKitDir system property, GradleFixture home, restore and main-only save) and the always-on XML upload</name>
  <files>build-logic/build.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt, .github/workflows/ci.yml</files>
  <precondition>The worktree is clean at 90e6a1b or at the plan commit on top of it, `mise x -- node --version`, `mise x -- shfmt --version` and `mise x -- taplo --version` succeed, and `docker info` succeeds (the regression-gate build of the skill starts Axon Server).</precondition>
  <read_first>
    - .planning/debug/testkit-ci-speedup-gap.md (Resolution: root cause (1), evidence 02:05 on repository keying)
    - build-logic/build.gradle.kts (the `PluginClasspath` class and the whole `testing { }` block)
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt (class KDoc, `runner()`, companion)
    - .github/workflows/ci.yml (lines 1-35 header, 187-272 functional-test job, 516-558 qodana job)
    - .claude/skills/verify-touched-modules/SKILL.md (sections 2 to 4)
  </read_first>
  <action>
Step 0, baseline R0, before any edit: run R0 of the measurement protocol in the context on the untouched tree and record
it. Edit nothing until R0 has ended, because the included-mode fixtures compile the real build-logic directory while
they run.

Step 1, build-logic/build.gradle.kts (governed, Edit tool only), Decision 1: next to `PluginClasspath`, add a second
top-level `CommandLineArgumentProvider` class (for example `TestKitHome`) holding a `Provider<String>` annotated
`@get:Internal`, because where the fixtures keep their dependency cache does not change what the tests prove and must not
enter the cache key (Gradle best practice: only what affects the outputs is an input). `asArguments()` returns
`-DtestKitDir=<value>` when the provider has a value and an empty list otherwise. Register it on the functionalTest
`testTask` with `jvmArgumentProviders +=`, built from `providers.environmentVariable("COURSES_TESTKIT_DIR")`, never
resolved at configuration time. KDoc the class like `PluginClasspath`, and comment the registration: CI only (the
`functional-test` job sets the variable and caches that home's `caches/modules-2`), why (on CI the outer read-only
cache serves the fixtures nothing, ADR-0010 amendment of 2026-12-02), and that local runs leave it unset and keep
TestKit's default home. Add no `"../X"` literal. Keep `outerGradleCaches`, `maxParallelForks = 4` and every input as
they are.

Step 2, GradleFixture.kt, Decision 1: in `runner()`, when the system property `testKitDir` is set, call
`withTestKitDir` with that directory; otherwise call nothing, so TestKit's default home stays as before. Fail fast with
`check` and a clear message when the value is not an absolute path. Read the optional property through a file-level
private declaration or inline in `runner()`, not through a new class or companion member (TooManyFunctions). Extend the
class KDoc paragraph about `GRADLE_RO_DEP_CACHE` with one or two sentences: a `testKitDir` system property (set by the
functionalTest task from `COURSES_TESTKIT_DIR`, which only the CI job sets) makes every fixture build use that TestKit
home, whose dependency cache the CI job restores; without it TestKit keeps its default home under the Test task's
temporary directory.

Step 3, .github/workflows/ci.yml (governed, Edit tool only), Decisions 1 and 4, in the `functional-test` job; every new
step carries `steps.suite-inputs.outputs.skip != 'true'` in its `if:`:
- Before `Functional tests`, a restore step with `id: testkit-deps` using the same pinned
  `actions/cache/restore@55cc8345863c7cc4c66a329aec7e433d2d1c52a9 # v6.1.0` as the qodana job. `path` is a three-line
  list: `${{ runner.temp }}/gradle-test-kit/caches/modules-2`, then the exclusions
  `!${{ runner.temp }}/gradle-test-kit/caches/modules-2/*.lock` and
  `!${{ runner.temp }}/gradle-test-kit/caches/modules-2/gc.properties`. `key` is
  `testkit-deps-${{ runner.os }}-` followed by `hashFiles('gradle/libs.versions.toml', 'gradle/wrapper/gradle-wrapper.properties', 'platform/build.gradle.kts', 'build-logic/*.gradle.kts', 'build-logic/src/**')`
  and `restore-keys` is `testkit-deps-${{ runner.os }}-`. The wrapper properties are a planner addition to "the catalog,
  the platform and build-logic", because Gradle's guide requires compatible Gradle versions for a copied cache.
  Comment the step: what it holds (the fixtures' own dependency cache, about 430 MB), why it must be the fixtures' own
  (they resolve from `mavenCentral()`, Gradle keys its cache per repository, the outer home is keyed to the mirror), why
  the mirror init script is not installed into the TestKit home (CiMavenMirrorFunctionalTest proves the declared
  repositories without it), and why lock and `gc.properties` files are excluded (Gradle's guidance for copying the
  dependency cache).
- On `Functional tests`, a step-level `env:` with `COURSES_TESTKIT_DIR: ${{ runner.temp }}/gradle-test-kit` (step level,
  because job-level `env` cannot read `runner`). The command line stays as it is.
- After `Functional tests`, a save step with the pinned
  `actions/cache/save@55cc8345863c7cc4c66a329aec7e433d2d1c52a9 # v6.1.0`, the identical three-line `path` (a different
  list is a different cache version), `key: ${{ steps.testkit-deps.outputs.cache-primary-key }}` and
  `if: steps.suite-inputs.outputs.skip != 'true' && github.ref == 'refs/heads/main' && steps.testkit-deps.outputs.cache-hit != 'true'`
  (the implicit success guard means only a passing suite saves). Comment it with the existing policy sentence: the cache
  is written from main only, so a pull request can never poison what main restores; an exact hit saves nothing.
- A new step `Upload functional test results` with the pinned upload-artifact action,
  `if: always() && steps.suite-inputs.outputs.skip != 'true'`, `name: functional-test-results`,
  `path: build-logic/build/test-results/functionalTest/*.xml`, `retention-days: 30` and `if-no-files-found: warn`.
  Comment why: every run that executes the suite keeps its per-class XML so the CI test windows can be compared over
  runs (debug session `testkit-ci-speedup-gap` had only job logs); 30 days because a comparison spans weeks, unlike the
  7-day failure reports. Keep the HTML report step on failure or cancel as it is.
- Update the job's header comment (lines 187-197) with one or two sentences on the TestKit dependency cache and the XML
  results artifact, pointing at the ADR-0010 amendment of 2026-12-02.

Step 4, the end-to-end probe (the verify below), then before the commit the skill's checks for this content:
`mise x -- ./gradlew :build-logic:check --console=plain` (the full suite runs; background with notification), then
`mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain`,
`mise x -- ./gradlew :tooling:architecture:architectureTest spotlessCheck --console=plain`, `mise x -- actionlint`,
`mise x -- zizmor --no-progress .github/workflows .github/actions` and
`bash scripts/ci/test-functional-test-inputs.sh`. Fix every finding at its cause (skill section 5). Commit as
`ci(quick-261202-dsd): cache the TestKit fixtures' dependencies in the functional-test job`.
  </action>
  <verify>
    <automated>M="$HOME/.cache/axon5-dcb-courses/quick-261202-dsd"; rm -rf "$M/tk-probe" build-logic/build/tmp/functionalTest/work/.gradle-test-kit && COURSES_TESTKIT_DIR="$M/tk-probe" mise x -- ./gradlew :build-logic:functionalTest --tests '*NoticeCheckFunctionalTest' --rerun --console=plain && test -d "$M/tk-probe/caches" && test ! -e build-logic/build/tmp/functionalTest/work/.gradle-test-kit && mise x -- ./gradlew :build-logic:functionalTest --tests '*NoticeCheckFunctionalTest' --rerun --console=plain && test -d build-logic/build/tmp/functionalTest/work/.gradle-test-kit/caches && rm -rf "$M/tk-probe"
grep -c 'withTestKitDir' build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt # [HEAD=0 EXPECT==1]
grep -c 'requireConventionsLoaded(result.output)' build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt # [HEAD=1 EXPECT==1 @90e6a1b GUARD MUTATION: dropping the plugin-load guard call from runAndFail]
grep -c 'COURSES_TESTKIT_DIR' build-logic/build.gradle.kts # [HEAD=0 EXPECT>=1]
grep -o '"\.\./[^"$]*"' build-logic/build.gradle.kts | wc -l # [HEAD=15 EXPECT==15 @90e6a1b GUARD MUTATION: a new repository-path literal in the build script that the inputs list lacks]
grep -c 'actions/cache/restore@55cc8345863c7cc4c66a329aec7e433d2d1c52a9 # v6.1.0' .github/workflows/ci.yml # [HEAD=1 EXPECT==2]
grep -c 'actions/cache/save@55cc8345863c7cc4c66a329aec7e433d2d1c52a9 # v6.1.0' .github/workflows/ci.yml # [HEAD=1 EXPECT==2]
grep -v '^ *#' .github/workflows/ci.yml | grep -c 'gradle-test-kit/caches/modules-2' # [HEAD=0 EXPECT==6]
grep -c 'steps.testkit-deps.outputs.cache-hit' .github/workflows/ci.yml # [HEAD=0 EXPECT==1]
grep -c 'name: functional-test-results' .github/workflows/ci.yml # [HEAD=0 EXPECT==1]
grep -c "if: always() && steps.suite-inputs.outputs.skip != 'true'" .github/workflows/ci.yml # [HEAD=0 EXPECT==1]
sed -n '/^  functional-test:/,/^  compose-smoke:/p' .github/workflows/ci.yml | grep -v '^ *#' | grep -c "steps.suite-inputs.outputs.skip != 'true'" # [HEAD=8 EXPECT==11]
mise x -- actionlint && mise x -- zizmor --no-progress .github/workflows .github/actions
mkdir -p build; bash scripts/ci/test-functional-test-inputs.sh > build/dsd-inputs-test.log; echo "exit $?"; grep -c '^131 passed, 0 failed$' build/dsd-inputs-test.log # exit 0 and [HEAD=1 EXPECT==1 @90e6a1b GUARD MUTATION: removing an entry from INPUTS of scripts/ci/functional-test-inputs.sh]</automated>
  </verify>
  <done>R0 is recorded (or its infeasibility with the reason). With `COURSES_TESTKIT_DIR` set, a fixture run creates its
TestKit home there and not under build-logic/build/tmp/functionalTest/work; without it, the default home is used as
before. The workflow restores the fixtures' `caches/modules-2` before the suite, saves it only from a passing main run
without an exact hit, sets the variable on the `Functional tests` step only, uploads the XML results on every executed
run, and actionlint, zizmor and the inputs test script are clean. `:build-logic:check`, the regression-gate build, the
architecture suite and spotlessCheck passed on exactly the committed content, and the commit exists.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The daemon JVM mismatch test in default mode (no JDK 21 fixture daemon, five included-mode tests), then the after measurements R1 and R2 with the exact count</name>
  <files>build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt</files>
  <read_first>
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmConsistencyCheck.kt (read only, governed: the failure message in `check()`)
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt (class KDoc and the KDoc of `exclusively`)
  </read_first>
  <behavior>
    - `different majors fail and name the regeneration command`: `.java-version` 21 against daemon JVM properties 25 in the default-mode governance fixture fails `checkDaemonJvm` with output containing `updateDaemonJvm`, `toolchainVersion=25` and `JDK 21`.
    - Mutation: with the test's `.java-version` temporarily at 25, the same test fails because the build succeeds (UnexpectedBuildSuccess), so the assertions depend on the mismatch.
    - The other eight tests of the class are unchanged and pass; the last one keeps its up-to-date-then-drift purpose and its single `updateDaemonJvm` assertion.
  </behavior>
  <action>
Decision 2 (author, 2026-12-02; it replaces the debug session's private build-logic copy, which is not built):
- In DaemonJvmCheckFunctionalTest, rewrite `different majors fail and name the regeneration command` (keep the name) to
  use the class's lazy default-mode `fixture` instead of a second fixture in the included mode: write `.java-version`
  as `21\n` and the daemon JVM properties through the `properties` helper at the build JDK `25` (as every other test of
  the class), run `runAndFail("checkDaemonJvm")`, and assert that the output contains `updateDaemonJvm`,
  `toolchainVersion=25` and `JDK 21`. Replace the JDK 21 comment by one sentence: the mismatch comes from
  `.java-version`, so the fixture daemon stays on the build JDK and loads the injected classes, and the test needs no
  included build, no cross-fork lock and no second JDK. The only included-mode opt-ins left in build-logic/src/functionalTest
  are those of CiMavenMirrorFunctionalTest and DiagramsFunctionalTest.
- It does not duplicate the last test: that one proves an up-to-date second run and that drift after an edit is caught,
  asserting only `updateDaemonJvm`; the rewritten test is the one that asserts the full message from a fresh mismatch.
  Leave the last test unchanged.
- GradleFixture class KDoc: drop the reason "needs its fixture daemon on a JDK older than the one build-logic is
  compiled for" from the list of reasons to opt into the included mode, and say instead that a test about a JDK
  mismatch keeps the fixture daemon on the build JDK and creates the mismatch in the files it checks. Reword why the
  included-mode runs hold the lock so it stays true: two included builds in different forks would write the same
  build-logic build directory at the same time. Check the KDoc of `exclusively` stays true. Keep the plugin-load failure
  list (with `UnsupportedClassVersionError`) and `requireConventionsLoaded` unchanged; the guard stays for any future
  fixture.
- RED/GREEN: run the class (verify line 1) and see the nine tests pass; then the mutation above, run the class and see
  exactly that test fail with an unexpected build success; revert the mutation with the Edit tool and confirm with
  `git diff` that only the intended changes remain.
- Measurements: run R1 and R2 of the measurement protocol (both now include Decisions 1 and 2), record them next to R0
  in `$M/measurements.md`, and after each run check the exact count (verify line 4). Keep `$M/measurements.md` for
  Task 3; delete `$M/outer-*` and `$M/tk-*` after R2, once `pgrep -fl '[q]uick-261202-dsd'` lists no process.
- Before the commit: `mise x -- ./gradlew :build-logic:check --console=plain` (functionalTest ran on this exact content
  in R2, so it may report UP-TO-DATE; everything else of the check runs), then
  `mise x -- ./gradlew build -x :build-logic:functionalTest --console=plain` and
  `mise x -- ./gradlew :tooling:architecture:architectureTest spotlessCheck --console=plain`. Commit as
  `test(quick-261202-dsd): check the daemon JVM mismatch without a JDK 21 fixture daemon`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests '*DaemonJvmCheckFunctionalTest' --rerun --console=plain
grep -cE 'properties\("21"\)|includeBuildLogic' build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt # [HEAD=2 EXPECT==0]
grep -c 'shouldContain "toolchainVersion=25"' build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt # [HEAD=0 EXPECT==1]
cat build-logic/build/test-results/functionalTest/TEST-*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)" skipped="([0-9]+)".*/\1 \2/' | awk '{t+=$1; s+=$2; n++} END {print n, t, s}' # after R1 and after R2 [EXPECT=="28 308 0"]
grep -c 'shouldContain "JDK 21"' build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt # [HEAD=0 EXPECT==1]
grep -rho 'includeBuildLogic = true' build-logic/src/functionalTest | wc -l # [HEAD=3 EXPECT==2]</automated>
  </verify>
  <done>The mismatch test runs in the default mode, asserts the full message and fails under the mutation; five tests keep
the included mode; R1 and R2 ran with 28 result files, 308 tests and 0 skipped each, and their numbers sit next to R0 in
`$M/measurements.md`; `:build-logic:check`, the regression-gate build, the architecture suite and spotlessCheck passed on
the committed content, and the commit exists.</done>
</task>

<task type="auto">
  <name>Task 3: Record the change and the measured effect (ADR-0010 amendment of 2026-12-02, docs/tooling.md, the completed todo), then every gate and Qodana on the committed HEAD</name>
  <files>docs/adr/0010-test-levels-as-jvm-test-suites.md, docs/tooling.md, .planning/todos/completed/2026-11-30-parallelise-build-logic-testkit-suite.md</files>
  <precondition>`docker info` succeeds (scripts/qodana.sh and the regression-gate build need Docker) and `$HOME/.cache/axon5-dcb-courses/quick-261202-dsd/measurements.md` holds R0, R1 and R2 or the reason one of them was not feasible.</precondition>
  <read_first>
    - docs/adr/0010-test-levels-as-jvm-test-suites.md (lines 140-200, the amendment of 2026-12-02 and Confirmation; lines 270-278, More Information)
    - docs/tooling.md (lines 78-90)
    - .planning/todos/completed/2026-11-30-parallelise-build-logic-testkit-suite.md (Resolution)
    - $HOME/.cache/axon5-dcb-courses/quick-261202-dsd/measurements.md
  </read_first>
  <action>
ADR-0010, amendment of 2026-12-02 (extend it; no new amendment heading), in the plain, reader-first style of the
surrounding text:
- Rewrite the sentences that count and list the included-mode tests: five tests keep the included mode, the four of
  CiMavenMirrorFunctionalTest and `check depends on checkDiagrams` of DiagramsFunctionalTest.
  `different majors fail and name the regeneration command` now creates the mismatch through `.java-version` with the
  daemon JVM properties at the build JDK, in the default mode (author decision of 2026-12-02, chosen over the debug
  session's private build-logic copy), so no fixture daemon runs on JDK 21 and the real build-logic is compiled only on
  the build JDK. Restate why the lock stays (two included builds in different forks would write the same build
  directory at the same time; the configuration cache test holds it across both of its runs).
- After the paragraph on the debug session's findings, add the remedy: the `functional-test` job sets
  `COURSES_TESTKIT_DIR` on its Gradle step, the functionalTest task forwards it as the `testKitDir` system property
  (absent locally, so local runs keep TestKit's default home), and `GradleFixture` uses it as the TestKit home; the job
  restores that home's `caches/modules-2` without lock and `gc.properties` files (Gradle's guidance for copying the
  dependency cache), keyed on the catalog, the wrapper properties, the platform and build-logic with a prefix restore
  key, saves it only from a passing main run without an exact hit, and pull requests only read it; the size (the
  `du -sh` value of R1), the repository cache budget it shares with the setup-gradle and Qodana entries, and that the
  mirror init script stays out of the TestKit home so the fixtures resolve from `mavenCentral()` as the cache was
  written and CiMavenMirrorFunctionalTest keeps testing the declared repositories. Add the XML results artifact
  (`functional-test-results`, every executed run, 30 days).
- The measured effect from `$M/measurements.md`: machine, the CI-like outer home (fresh, mirror init script installed),
  and R0 (old code, cold TestKit home), R1 (new code, cold TestKit home) and R2 (new code, restored `caches/modules-2`)
  with Gradle duration, XML window, sum of class times and the class that ends last, each for 308 tests (307 plus the
  canary at R0 is still 308; state the count each run reported). State that the CI effect is to be read from the pull
  request's own run (no cache saved yet, so it shows Decision 2 only) and from the main runs after the merge (the first
  saves the cache, the next is the first warm run), and claim no CI number. Note that the round-robin fork imbalance
  the session found is not addressed here.
- More Information, bullet of the 2026-12-02 amendment: add when to drop the TestKit dependency cache (a restored cache
  fails a fixture build, or its entries evict the setup-gradle or Qodana caches) and when to revisit the fork
  assignment (the CI windows show the fork with CiMavenMirrorFunctionalTest still ending far after the others).
- Keep "The inputs in `scripts/ci/functional-test-inputs.sh`, the skip rule, D-19 and the job's `timeout-minutes: 30`
  do not change" true; it still is.

docs/tooling.md, after "The TestKit suite of `build-logic` runs in four forks, locally and in CI (ADR-0010).": one to
three sentences that in CI the `functional-test` job gives the fixtures their own TestKit home (`COURSES_TESTKIT_DIR`)
and restores its dependency cache, written from main only, that locally the variable stays unset and nothing changes,
and that every run that executes the suite uploads its XML results as the `functional-test-results` artifact.

The completed todo: append one dated sentence to its Resolution (2026-12-02, quick task 261202-dsd: five included-mode
tests, the CI TestKit dependency cache, the XML artifact); do not rewrite the historical text.

Then the gates for the docs commit: `mise x -- ./gradlew checkAdrs checkToolingInventory :tooling:architecture:architectureTest spotlessCheck --console=plain`,
and every CI lint step: `mise x -- actionlint`, `mise x -- zizmor --no-progress .github/workflows .github/actions`,
`git ls-files -z '*.sh' | xargs -0 -r mise x -- shellcheck`, `mise x -- editorconfig-checker`, `mise x -- reuse lint`,
`git ls-files -z | xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude`,
`git ls-files -z -- '*.md' | xargs -0 -r mise x -- vale --no-global --config .vale.ini`, the line-ending
renormalisation check of the lint job (a temporary index copy, `git add --renormalize .`,
`git diff --cached --exit-code --stat`, run exactly as the lint job runs it), `mise x -- renovate-config-validator --strict renovate.json5`,
`docker compose config --quiet` and the shell tests
`git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' | xargs -0 -r -n1 bash`. Commit as
`docs(quick-261202-dsd): record the TestKit dependency cache and the five included-mode tests`. Then run
`scripts/qodana.sh` once on the committed HEAD with `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-dsd` (skill
section 3; exit 0 required, fix findings at their cause and rerun). Finally delete `$HOME/.cache/axon5-dcb-courses/quick-261202-dsd`
after the numbers are in the SUMMARY.
  </action>
  <verify>
    <automated>grep -c 'Six tests keep' docs/adr/0010-test-levels-as-jvm-test-suites.md # [HEAD=1 EXPECT==0]
grep -c 'COURSES_TESTKIT_DIR' docs/adr/0010-test-levels-as-jvm-test-suites.md # [HEAD=0 EXPECT>=1]
grep -c 'COURSES_TESTKIT_DIR' docs/tooling.md # [HEAD=0 EXPECT>=1]
grep -c 'functional-test-results' docs/adr/0010-test-levels-as-jvm-test-suites.md # [HEAD=0 EXPECT>=1]
grep -c '261202-dsd' .planning/todos/completed/2026-11-30-parallelise-build-logic-testkit-suite.md # [HEAD=0 EXPECT==1]
mise x -- ./gradlew checkAdrs checkToolingInventory :tooling:architecture:architectureTest spotlessCheck --console=plain
git ls-files -z -- '*.md' | xargs -0 -r mise x -- vale --no-global --config .vale.ini
git ls-files -z | xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude
mise x -- editorconfig-checker && mise x -- reuse lint
QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-dsd" scripts/qodana.sh # exit 0, 0 problems, on the committed HEAD</automated>
  </verify>
  <done>The ADR-0010 amendment, docs/tooling.md and the todo describe the cache, the five included-mode tests, the XML
artifact and the measured local effect, with the CI effect left to the PR and post-merge main runs; every gate and CI
lint step passed on the committed content; Qodana exited 0 on the committed HEAD; the measurement directory is deleted;
nothing is pushed.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request run -> Actions cache | A pull request's workflow run could try to write a cache entry that a main run later restores into the fixtures' Gradle home |
| Actions cache -> fixture builds | A restored `caches/modules-2` is code and metadata the fixture builds load without re-verifying checksums (dependency verification is deferred to Phase 6) |
| test run -> public artifact | XML results of every run become downloadable artifacts of a public repository |
| third-party actions -> runner | `actions/cache/*` and `actions/upload-artifact` run with the job's read-only token |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-dsd-01 | Tampering | `testkit-deps` cache entry (ci.yml functional-test job) | high | mitigate | Only `actions/cache/save` writes, under `if: ... github.ref == 'refs/heads/main' && ...cache-hit != 'true'` after a passing suite; pull-request runs use the restore action only; GitHub scopes any pull-request cache to its merge ref anyway; the `testkit-deps-` prefix is distinct from the setup-gradle and Qodana keys (Task 1 gates on the save condition and the step counts) |
| T-dsd-02 | Tampering | restored lock and cleanup state in `caches/modules-2` | low | mitigate | `*.lock` and `gc.properties` excluded in identical restore and save path lists, per Gradle's guidance for copying the dependency cache (gate: six non-comment path lines) |
| T-dsd-03 | Information disclosure | `functional-test-results` artifact | medium | mitigate | XML results hold test names, timings and assertion messages; no fixture forwards build output to stdout (planning-time check: 0 matches) and no test prints the environment; the same content was already uploaded on failure; the executor opens one produced XML file and confirms it carries no environment dump |
| T-dsd-04 | Denial of service | repository Actions cache budget (10 GB) | medium | mitigate | Key only on the files that decide the fixtures' dependencies, exact hits save nothing, prefix restore keys make a key change cheap; ADR-0010 names when to drop the cache (evicted setup-gradle or Qodana entries) |
| T-dsd-05 | Spoofing | `COURSES_TESTKIT_DIR` on a developer machine | low | accept | Unset locally; when set, it only moves the TestKit home; a relative value fails fast in GradleFixture |
| T-dsd-06 | Repudiation | rewritten mismatch test passing vacuously | medium | mitigate | `runAndFail` keeps the plugin-load guard, three message assertions, the mutation check (`.java-version` 25 makes it fail), the exact count 28/308/0 after R1 and R2 |
| T-dsd-SC | Tampering | GitHub Actions supply chain | high | mitigate | No new action and no package install: the restore, save and upload steps reuse the SHAs already pinned in ci.yml (`actions/cache/*@55cc8345863c7cc4c66a329aec7e433d2d1c52a9` v6.1.0, `actions/upload-artifact@cf430e030ddbb5b0abf93d22962f4752f3646cd9` v7.0.2); zizmor and actionlint clean |
</threat_model>

<verification>
- R0 (before), R1 and R2 (after) are measured with a CI-like cold outer Gradle home, or the reason one was not feasible
  is recorded; R1 and R2 report 28 files, 308 tests, 0 skipped.
- With `COURSES_TESTKIT_DIR` set the fixtures use that TestKit home; without it, the default home, as before.
- The functional-test job restores the fixtures' `caches/modules-2`, saves it from a passing main run only, sets the
  variable on its Gradle step and uploads the XML results on every executed run; actionlint and zizmor are clean.
- The mismatch test runs without a JDK 21 fixture daemon and asserts the full message; five included-mode tests remain.
- `bash scripts/ci/test-functional-test-inputs.sh` reports `131 passed, 0 failed`; scripts/ci/** is unchanged.
- Every verify-touched-modules gate and every CI lint step passed on the committed content; `scripts/qodana.sh` exited
  0 on the committed HEAD.
</verification>

<success_criteria>
- Three commits on gsd/phase-4-testkit-ci-cache (ci, test, docs) plus the SUMMARY commit; nothing pushed.
- The SUMMARY holds the measurement table (R0, R1, R2: machine, Gradle duration, XML window, sum of class times, the
  class that ends last, counts, `caches/modules-2` size), the Verification list of skill section 7 with the commit each
  command ran on, the Qodana exit, problem count and HEAD, and the open points: read the CI effect from the pull
  request's run and the next two main runs and record it in the ADR-0010 amendment then; the debug session
  `testkit-ci-speedup-gap` can record fixes 1, 2 (as replaced) and 4 as applied.
</success_criteria>

<output>
Create `.planning/quick/261202-dsd-warm-the-testkit-fixture-dependency-cach/261202-dsd-SUMMARY.md` when done
</output>
