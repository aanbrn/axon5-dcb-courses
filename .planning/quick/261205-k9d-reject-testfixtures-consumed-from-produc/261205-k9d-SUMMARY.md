---
phase: quick-261205-k9d
plan: 01
subsystem: build-logic
tags: [gradle, test-fixtures, governance, adr-0010, build-logic]
requires: []
provides:
  - "checkTestFixtures task in every Kotlin module (wired into check, named by CI)"
  - "TestFixturesCheckFunctionalTest TestKit probe"
  - "ADR-0010 amendment of 2026-12-05 and one line in the hand-written Build Rules section of .claude/CLAUDE.md"
affects: [build-logic, ci, docs/adr/0010, .claude/CLAUDE.md]
tech-stack:
  added: []
  patterns:
    - "per-module governance task fed by lazy ResolutionResult.rootComponent providers mapped to sorted strings"
key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheck.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheckFunctionalTest.kt
  modified:
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
    - .github/workflows/ci.yml
    - docs/adr/0010-test-levels-as-jvm-test-suites.md
    - .claude/CLAUDE.md
  moved:
    - .planning/todos/pending/2026-12-05-reject-testfixtures-consumed-from-production-configurations.md (to completed/)
key-decisions:
  - "Build-logic check over a Konsist rule: the resolved graph sees every spelling and transitive api exposure (PD-1)"
  - "Empty-main flag included in the same task (PD-2)"
  - "Task inputs are sorted strings plus file collections, never a ResolvedComponentResult (PD-5)"
requirements-completed: [TEST-12, INFRA-12, DOC-03]
status: complete
duration: about 2 hours
completed: 2026-12-05
commits: 3
plan_head_before: 451df1a4c3d4abb3419e00f1de5cf1cfcf61dc65
plan_head_after: 6b393b94c54fc3330320146e3da8aa9c5e1ef8c8
actuals:
  tokens: 7000
  tasks: 2
  commits: 3
---

# Phase quick-261205-k9d Plan 01: Reject test fixtures consumed from production configurations Summary

`checkTestFixtures` resolves the compile and runtime classpaths of `main` in every Kotlin module and fails `check` when either reaches a variant with a `-test-fixtures` capability, or when a module has test fixtures and no `main` code; ADR-0010, `.claude/CLAUDE.md` and CI state and enforce the rule.

## Tasks

| Task | Name | Commit | Files |
| ---- | ---- | ------ | ----- |
| 1 (tracer) | checkTestFixtures end to end: failing probe, then the check in every Kotlin module | 3683cb5 | TestFixturesCheck.kt, courses.kotlin-library.gradle.kts, TestFixturesCheckFunctionalTest.kt |
| 2 | Name the gate in CI, amend ADR-0010, add the CLAUDE.md rule line, close the todo | 8bd43f9 | ci.yml, ADR-0010, .claude/CLAUDE.md, todo move |
| fix | Qodana finding: constant parameter of the probe's class helper | 6b393b9 | TestFixturesCheckFunctionalTest.kt |

The tracer gate: the probe was red first (no task of that name ran), green after the check; the end-to-end `<verify>` passed before Task 2 started.

## What was built

- `TestFixturesCheck` (`@CacheableTask`) and the pure function `testFixturesConsumers`, a breadth-first walk over a `ResolvedComponentResult` that skips unresolved results and constraints and reports `<classpath>: <from> -> <selected> (<group>:<name>)`.
- Registration in `courses.kotlin-library`: lazy `rootComponent` providers of `compileClasspath` and `runtimeClasspath` mapped to strings, `main` Java and Kotlin source sets as file collections, `testFixtures` sources added inside `withPlugin("java-test-fixtures")`, wired with `dependsOn(checkTestFixtures)` into `check`.
- `TestFixturesCheckFunctionalTest`: a passing build over the test configurations with an UP-TO-DATE rerun, a failing build over six production spellings (`implementation`, `api`, `compileOnly`, `runtimeOnly`, `requireCapability`, transitive `api`), and the empty-`main` build.
- CI Build step names `checkTestFixtures` (command wrapped to 120 columns); ADR-0010 carries the dated amendment, the Konsist option, the Confirmation bullet, the D-20 command and the revisit line; the hand-written Build Rules section of `.claude/CLAUDE.md` carries the one-line rule with the ADR link (moved there after the merge, see the last observation); the todo is in `.planning/todos/completed/`.

## Planner decisions (PD-1 to PD-6)

- PD-1 (build-logic check, not Konsist): as planned.
- PD-2 (empty-`main` flag included): as planned.
- PD-3 (homes): task class in `buildlogic/governance/`, registration in `courses.kotlin-library.gradle.kts`.
- PD-4 (CI names the task): as planned. See the observation on task-name abbreviation below.
- PD-5 (task inputs are strings): as planned.
- PD-6 (no other doc changes): `docs/tooling.md` untouched.

## Deviations from Plan

### Auto-fixed issues

**1. [Rule 1 - Bug] Gradle's `Task.path` shadowed the project path in the convention**
- **Found during:** Task 1 (probe output read `in :transitive:checkTestFixtures`)
- **Issue:** `projectPath.set(path)` inside the `register` block read the task path.
- **Fix:** `projectPath.set(project.path)`.
- **Files modified:** `courses.kotlin-library.gradle.kts`
- **Commit:** 3683cb5

**2. [Rule 1 - Bug] `sourceDirectories` made the empty-`main` flag blind**
- **Found during:** Task 1 (the empty-main probe built successfully)
- **Issue:** `FileCollection.isEmpty` is false for an existing directory, so the directory sets never read as empty.
- **Fix:** the file collections take the `SourceDirectorySet` of each source set (a file tree), so `isEmpty` looks at files. Cost: the task's input hash covers the contents of the Java and Kotlin sources of `main` and `testFixtures` (cheap, the task takes milliseconds); the plan's "exact inputs" claim holds for the pass/fail result but not for hash minimality.
- **Files modified:** `courses.kotlin-library.gradle.kts`
- **Commit:** 3683cb5

**3. [Rule 1 - Bug] Probe expectations used the wrong display-name format**
- **Found during:** Task 1
- **Issue:** Gradle prints `project ':lib'` with quotes, not `project :lib` as the plan wrote.
- **Fix:** the assertions in the probe use the quoted form.
- **Commit:** 3683cb5

**4. [Rule 1 - Bug] Qodana "Method parameter always has the same value"**
- **Found during:** Qodana run on 8bd43f9 (exit 255, one problem)
- **Fix:** removed the constant `packageName` parameter of `documentedClass` in the probe. Second Qodana run exited 0.
- **Commit:** 6b393b9

### Observations (not deviations)

- **Task-name abbreviation weakens PD-4 for every named gate.** Before `checkTestFixtures` existed, `gradlew checkTestFixtures` in a fixture build succeeded by matching `:lib:checkStaleSuppressionsTestFixtures` through Gradle's camel-case name abbreviation. So the claim "a build in which no module registers the gate fails with task-not-found" holds only when nothing else matches the abbreviation. The same holds for `checkStaleSuppressions` (matches `checkStaleSuppressionsMain`) and probably for `checkDependencyLicences`. No change made; worth a follow-up if the CI naming is meant as a hard guarantee.
- **One failed `:build-logic:check` run, passed on rerun.** `functionalTestLane2` failed once in `TestSuitesFunctionalTest > a failing integration test fails check` with `StreamCorruptedException` on a daemon connection, and a 331 MB heap dump `build-logic/java_pid31748.hprof` appeared (a JVM of that run hit an out-of-memory; I deleted the untracked dump). The next run of the same command was BUILD SUCCESSFUL, as was the full `build`. The new test class runs in lane 4, not lane 2, so I have no proof the failure is related to this change; I did not find its cause. The author may want to watch lane 2 memory.
- The rule line first went into GSD's managed Conventions section, between `<!-- GSD:conventions-start -->` and `<!-- GSD:conventions-end -->`. `generate-claude-md` builds that section from `.planning/codebase/CONVENTIONS.md`, so the line would be lost on a regeneration or after `/gsd-map-codebase`, and `--auto` keeps it only by freezing the section as manually edited. After the merge the orchestrator restored the managed section to its generated placeholder and moved the line to a new hand-written Build Rules section after Decision Precedence, outside the GSD markers (author decision of 2026-12-05).
- `zizmor` ran without `GH_TOKEN` because the sandbox refuses the nested `gh auth token` call, so online audits are skipped (result: no findings, with the repository's own ignores and suppressions). `renovate-config-validator --strict` prints an RE2 native-module warning (environment) and then "Config validated successfully".

## Threat flags

None. No new endpoints, auth paths or trust-boundary surface; no dependency added.

## Governed files changed (ADR-0015)

- `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheck.kt` (new)
- `.github/workflows/ci.yml`

All written with Edit/Write only.

## Files deleted by the branch

- `.planning/todos/pending/2026-12-05-reject-testfixtures-consumed-from-production-configurations.md` (moved to `.planning/todos/completed/`, git sees a rename)

## Known Stubs

None.

## Verification

Task 1 content, commit 3683cb5 (the verify commands then ran on the working tree that this commit holds):

- `mise x -- ./gradlew :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.governance.TestFixturesCheckFunctionalTest' --console=plain`: red before (builds succeeded without the task), BUILD SUCCESSFUL after, 3 tests.
- `mise x -- ./gradlew checkTestFixtures --console=plain`: BUILD SUCCESSFUL; with `--rerun-tasks` all ten Kotlin modules ran the task.
- `mise x -- ./gradlew spotlessCheck checkTestFixtures --console=plain`: BUILD SUCCESSFUL.
- `mise x -- ./gradlew :build-logic:check --console=plain`: BUILD SUCCESSFUL (3m 9s).
- `mise x -- ./gradlew build --console=plain`: BUILD SUCCESSFUL (1m 53s).
- grep guards: `register<TestFixturesCheck>` 1, `dependsOn(checkTestFixtures)` 1, `@Suppress` in the convention 1 (the pre-existing line), `@Suppress` in the two new files 0.

Task 2 content, commit 8bd43f9:

- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`: BUILD SUCCESSFUL.
- `mise x -- actionlint`, `mise x -- editorconfig-checker`, `mise x -- reuse lint`: exit 0 each; `mise x -- zizmor --no-progress .github/workflows .github/actions`: no findings (no GH_TOKEN).
- typos and Vale on ADR-0010, CLAUDE.md and ci.yml: clean (Vale 0 errors, 0 warnings, 0 suggestions).
- Content guards: CI command count 1, `^Amendment of 2026-12-05` 1, `date: "2026-12-05"` 1, `TestFixturesCheckFunctionalTest` in ADR-0010 1, `shape-check.sh` verdict `shape: FAIL (5)` (unchanged), Conventions link 1, `not yet established` 0, todo in `completed/`.

Final HEAD 6b393b9:

- `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-k9d scripts/qodana.sh`: first run on 8bd43f9 exit 255, 1 problem (fixed in 6b393b9); run on 6b393b9: exit 0, 0 problems, "analysing the committed HEAD 6b393b9".
- `mise x -- ./gradlew spotlessCheck :build-logic:check --console=plain` on the working tree equal to 6b393b9: first run failed (the lane-2 failure above), second run BUILD SUCCESSFUL.
- `mise x -- ./gradlew build --console=plain`: BUILD SUCCESSFUL.
- `mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain`: BUILD SUCCESSFUL.
- `mise x -- ./gradlew build checkDependencyLicences checkStaleSuppressions checkTestFixtures -x integrationTest -x :build-logic:functionalTestLanes -x :koverVerify -x :checkCoverageTiers --console=plain`: BUILD SUCCESSFUL.
- Lint steps: actionlint 0; zizmor no findings; shellcheck over all tracked `*.sh` 0; editorconfig-checker 0; reuse lint compliant; typos over all tracked files 0; Vale over all tracked Markdown (65 files) 0 errors, 0 warnings, 0 suggestions; renormalisation check `git diff --cached --exit-code --stat` rc 0; `renovate-config-validator --strict renovate.json5` "Config validated successfully"; `docker compose config --quiet` 0; every `scripts/test-*.sh` and `scripts/*/test-*.sh` exit 0.

## Self-Check: PASSED

- TestFixturesCheck.kt, TestFixturesCheckFunctionalTest.kt: present.
- Commits 3683cb5, 8bd43f9, 6b393b9: ancestors of HEAD (`git rev-list --count 451df1a..HEAD` = 3).
