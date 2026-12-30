---
phase: quick-261230-ctg
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
  - docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md
  - docs/adr/0058-test-fixtures-hold-only-test-helpers.md
  - docs/adr/0059-ci-re-runs-the-command-service-integration-suite.md
  - docs/tooling.md
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
  - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt
  - build-logic/src/functionalTest/resources/junit-platform.properties
  - build-logic/build.gradle.kts
  - .github/workflows/ci.yml
  - scripts/ci/functional-test-inputs.sh
  - scripts/ci/dump-java-processes.sh
  - .planning/PROJECT.md
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/STRUCTURE.md
  - .planning/codebase/TESTING.md
  - .claude/CLAUDE.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
  - .planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
  - .planning/todos/completed/2026-12-20-move-the-two-amendments-of-adr-0010-to-their-owners.md
  - .planning/todos/completed/2026-12-20-retitle-or-split-adr-0033-to-the-scope-it-decides.md
files_deleted:
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
  - .planning/todos/pending/2026-12-20-move-the-two-amendments-of-adr-0010-to-their-owners.md
  - .planning/todos/pending/2026-12-20-retitle-or-split-adr-0033-to-the-scope-it-decides.md
autonomous: true
requirements: [DOC-03]

estimate:
  tokens: 45000
  raw_tokens: 90000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "A reader who wants to know how the TestKit suite of build-logic runs, locally or on CI, finds ADR-0033 by title and file name, and its first section says which parts hold for every run and which on CI only"
    - "A reader of ADR-0010 finds the test levels and nothing on the content of test fixtures or on the re-run in CI: ADR-0058 and ADR-0059 decide these"
    - "A module that breaks the rule on test fixtures fails its check with a message that names ADR-0058, and a test proves it"
    - "Every sentence of the old ADR-0010 and ADR-0033 stands word for word in exactly one of the four records, except the 27 that the plan lists with their new wording"
    - "No record in docs/adr holds a Gradle command of ci.yml or the argument of its watchdog script"
    - "Every live citation names the record that now holds the cited rule, and every path of an ADR in a live file exists"
    - "The workflow, the scripts and the build script behave as before: only comment lines differ, and their tests pass"
    - "Both todos lie in .planning/todos/completed with their outcome, and unit F6 of the work plan is marked done"
  artifacts:
    - path: "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
      provides: "The decisions on how the TestKit suite runs, under a title that says so"
      contains: "# ADR-0033: Execution of the build-logic TestKit suite, locally and on CI"
    - path: "docs/adr/0058-test-fixtures-hold-only-test-helpers.md"
      provides: "The rule on the content of test fixtures, its check, the rejected option and the revisit criterion"
      contains: "# ADR-0058: Test fixtures hold only test helpers that tests of other modules consume"
    - path: "docs/adr/0059-ci-re-runs-the-command-service-integration-suite.md"
      provides: "The re-run in CI with its reason, its cost and its revisit criteria"
      contains: "# ADR-0059: CI re-runs the command service's integration suite and never replays a cached pass"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt"
      provides: "The proof that the failure message leads to the record"
      contains: "See docs/adr/0058-test-fixtures-hold-only-test-helpers.md."
    - path: ".planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-SUMMARY.md"
      provides: "The lasting map from each old passage to its new place, and the table of the citations"
      contains: "Old passage to new place"
  key_links:
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt"
      to: "docs/adr/0058-test-fixtures-hold-only-test-helpers.md"
      via: "ADR_PATH, the end of the failure message"
      pattern: "0058-test-fixtures-hold-only-test-helpers\\.md"
    - from: "docs/adr/0010-test-levels-as-jvm-test-suites.md"
      to: "docs/adr/0059-ci-re-runs-the-command-service-integration-suite.md"
      via: "the exception in the bullet on check and build (D-19)"
      pattern: "0059-ci-re-runs-the-command-service-integration-suite\\.md"
    - from: ".github/workflows/ci.yml"
      to: "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
      via: "the comment above the job functional-test"
      pattern: "0033-execution-of-the-build-logic-testkit-suite\\.md records these decisions"
    - from: "docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md"
      to: "docs/adr/0059-ci-re-runs-the-command-service-integration-suite.md"
      via: "the section on the integration suite and the revisit criterion on a new suite"
      pattern: "0059-ci-re-runs-the-command-service-integration-suite\\.md"
    - from: ".claude/CLAUDE.md"
      to: "docs/adr/0058-test-fixtures-hold-only-test-helpers.md"
      via: "the first rule of Build Rules"
      pattern: "ADR-0058\\]\\(\\.\\./docs/adr/0058-test-fixtures-hold-only-test-helpers\\.md\\)"
---

<objective>
Two decision records say one thing in their title and decide more. ADR-0033 is called "CI execution", but half of it
holds for a local run too. ADR-0010 decides the test levels, and two amendments in it decide other things: what test
fixtures may hold, and that CI re-runs one integration suite. Give ADR-0033 the title and the file name of what it
decides, move each amendment into a record of its own, point every live citation at the record that holds the cited
rule, and close the two todos of 2026-12-20.

Purpose: a reader finds each decision in the list of the ADRs, and a change of one decision touches one record.
Output: a retitled ADR-0033, a shorter ADR-0010, ADR-0058, ADR-0059, the moved citations and the closed todos. No
decision, no workflow step, no script line and no rule of the build changes.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@docs/adr/0010-test-levels-as-jvm-test-suites.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/write-codebase-map/SKILL.md

Every path is relative to the root of the checkout, and every command runs from there. Line numbers of ADR-0010 and
ADR-0033 mean commit a22f1b52. PLAN in a command is the path of this file,
`.planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-PLAN.md`.

The plan was carried out in a scratch clone of `main` at a22f1b52, which holds the three pull requests that this task
waited for (#382, #383, #384). The section Proof at planning time says what ran there.

## Decisions of this plan

| Decision | Reason | Strongest counter-argument, and why it does not win |
|---|---|---|
| ADR-0033 becomes "Execution of the build-logic TestKit suite, locally and on CI" in `0033-execution-of-the-build-logic-testkit-suite.md` | It says what the record decides. The loading, the lanes, the read-only cache, the time limit of a test and the arguments of the fixture daemons hold for every run | The words "locally and on CI" could go. They are the correction, because a reader of the old title looked for the local run elsewhere |
| The fixture loading stays in ADR-0033 | It was decided so that the fixtures can run at the same time. The lanes and their lock rest on it, and the revisit criteria name no reason that concerns the loading alone | One driver is about correctness: no test may pass because the plugin is loaded differently. That risk exists only because the fixtures stopped including the real build, so it changes with the same decision |
| The rule on test fixtures is ADR-0058 | It changes when production code finds a new way to reach test fixtures. No test level changes with it | ADR-0010 introduces the fixtures. It keeps where helpers live and links to the rule |
| The re-run in CI is ADR-0059 and not a part of ADR-0033, as the todo proposed | ADR-0033 decides the TestKit suite of `build-logic`. This rule is about another suite, and its reason is a race that the cache hides. In ADR-0033 it would bring back the second purpose that this task removes | One record more. A record that a reader finds by its title is worth it |
| It is not a part of ADR-0054 either, which holds the same rule for the gates of GSD | ADR-0054 answers what the execute-phase gates run. A rule on CI jobs in it would stand where nobody looks for it | The two re-runs share the option and the race. ADR-0059 links to ADR-0054 for how the option works and for the ways that were weighed, so nothing stands twice |
| ADR-0054 keeps its half | Its options 3 to 11 and its measurements are about the gates. It was split out one day ago | One record for both re-runs would be a little more cohesive. It would take a third of ADR-0054 along, which no goal of this task needs |
| ADR-0010 describes the CI jobs by what they run and leave out, and ADR-0033 names the wrapper and the watchdog script without arguments | `ci.yml` owns the commands (ADR-0029, rule 2) | A copied command is precise. Every change of the workflow then has to change the record too, and no check notices when it does not |
| ADR-0054 loses its exception for `checkDependencyLicences` | The text says that `check` does not include this task. A dry run of `:contracts-kernel:check` lists it, and `courses.licences` wires it in every Kotlin module | This task moves text. The sentence stands in a file that changes anyway, and it tells a reader that the gate misses a check that it runs |
| ADR-0010, ADR-0033 and ADR-0054 stay accepted with their decision makers, and the new records name the decision of the author with its date and where it was first recorded | ADR-0056 and ADR-0057 were split out this way | None |

ADR-0058 credits the author with the rule only. The choice of a build-logic check over a Konsist rule was made by the
planner of quick task 261205-k9d, and the record says nothing else.

## How a renamed ADR is handled

`checkAdrs` reads the front matter, the form of the file name, the number in the title, the numbering without gaps and
the required sections. It compares no title with a file name, so a rename needs only the same number. No ADR was renamed
before. This plan renames with `git mv` semantics, which the patch block carries, so git follows the history.

Live files get the new path: code, comments, workflows, scripts, the map, pending todos, `docs/` and the skills. Texts
that tell what was done at a time keep the old name: completed todos, `.planning/quick`, `.planning/quick-batches`,
`.planning/debug`, `.planning/phases`, the audit note and the retrospective. `.planning/STATE.md` belongs to the
orchestrator. The update note of ADR-0033 names the old file, so a search for the old name leads to the record.

## Old passage to new place

| Old lines | Content | New place |
|---|---|---|
| ADR-0010, 38-39 | The option of a Konsist rule | ADR-0058, Considered Options |
| ADR-0010, 55-59 | `check` runs every suite (D-19) | Stays. The exception of the two CI jobs links to ADR-0059 |
| ADR-0010, 60-67 | The CI jobs (D-20) | Stays without the two commands |
| ADR-0010, 68-75 | Where helpers live (D-18) | Stays, links to ADR-0058 and names only test fixtures that exist |
| ADR-0010, 94-109 | Amendment of 2026-11-28 | ADR-0059 |
| ADR-0010, 111-131 | Amendment of 2026-12-05 | ADR-0058 |
| ADR-0010, 156-159 | The test of `checkTestFixtures` | ADR-0058, Confirmation |
| ADR-0010, 205-209 | For and against the Konsist rule | ADR-0058 |
| ADR-0010, 215-217 | When to revisit the re-run | ADR-0059, More Information |
| ADR-0010, 218-220 | When to revisit the check | ADR-0058, More Information |
| ADR-0010, 229-232 | The update of 2026-12-29 | ADR-0058, More Information |
| ADR-0033, 8-17 | Title and first section | Stays, rewritten for the reader of both runs |
| ADR-0033, 88, 152-154, 324, 333 | "how does CI run this suite", the start command, `--after 1080` twice | Stays, reworded |

### The rule on test fixtures, side by side

| ADR-0010, old | ADR-0058, new |
|---|---|
| "Amendment of 2026-12-05 (author decision of 2026-12-05, quick task 261205-k9d): a `testFixtures` source set holds only test helpers that tests of other modules consume." | "**The rule.** A `testFixtures` source set holds only test helpers that tests of other modules consume." The date and the task stand in the front matter and in More Information |
| "Code that any `main` source set needs lives in `main` and is consumed with a plain project dependency. A module whose only code is test fixtures is a design error." | Word for word |
| "The cause was the first plan of quick task 261205-dbi, which put shared helpers into the test fixtures of one module, consumed them from `main` of another through `implementation(testFixtures(...))` and needed a Dokka workaround because the first module's `main` would have been empty." | "The first plan of quick task 261205-dbi put shared helpers into the test fixtures of one module, consumed them from `main` of another through `implementation(testFixtures(...))` and needed a Dokka workaround because the first module's `main` would have been empty." |
| "Review caught it; the build did not. The build now does." | "Review caught it; the build did not." The check that follows says the rest |
| "`checkTestFixtures`, registered by `courses.test-suites` in every Kotlin module and run by `check`, resolves the compile and runtime classpaths of `main` and fails when either reaches a variant with a test-fixtures capability." | Word for word, after two new sentences that say what a variant and a capability are |
| "The failure names the classpath, the edge and the capability. It also fails a module whose `testFixtures` source set holds code while `main` holds none." | Word for word |
| "The test configurations (`testImplementation`, the configurations of the JVM test suites, `testFixturesApi` and `testFixturesImplementation`) never reach those classpaths, so they consume test fixtures freely." | Word for word |
| "CI's Build step names the task for the same reason as the licence and stale-suppression checks: a build that lost the gate fails instead of skipping it." | Word for word |
| The paragraph "The choice of a build-logic check over a Konsist rule rests on what each one sees. …" | Word for word |
| "`TestFixturesCheckFunctionalTest` proves … and CI's Build step names it (amendment of 2026-12-05)." | The first part word for word; `check` and CI's Build step stand in "The check" and "CI" |
| "The amendment of 2026-12-05 (quick task 261205-k9d) adds `checkTestFixtures`. When a module gets a second production source set, …" | The first sentence is the note on where the decision was first recorded. The second stands word for word |

### The re-run in CI, side by side

| ADR-0010, old | ADR-0059, new |
|---|---|
| "The `integration-test` and `compose-smoke` jobs now name `:command-service:integrationTest --rerun`." | "**The jobs.** Two jobs of `ci.yml` use the suite, and both run its task with Gradle's option `--rerun`, which executes the task whatever the cache holds." Then one sentence on each job: `integration-test` runs the whole suite, `compose-smoke` one test class of it |
| "CI's Gradle jobs restore a Gradle user home that `setup-gradle` wrote from main …", up to "… a suite that races a real Axon Server proves nothing." | Word for word |
| "In `compose-smoke` a replay would also skip the host scenario against the stack the job starts, because the running stack is no task input." | Word for word |
| "The `:test-support` smoke suite, the unit and component suites and compilation stay cacheable." | Word for word |
| The paragraph on the cost, up to "So `timeout-minutes` stays 30 for `integration-test` and 20 for `compose-smoke`." | Word for word, with one new sentence that says which job "the job command" means |
| "The gate side of the change is in ADR-0054." | "**The gates of GSD.** They re-run the suite too, as ADR-0054 decides." |
| "The amendment of 2026-11-28 (author decision, recorded by quick task 261128-fk7) changes the `integration-test` and `compose-smoke` jobs. Revisit it when another module gets an Axon Server integration suite (add its path to both jobs and to the gate command that ADR-0054 describes) and when a job approaches its timeout." | The first sentence is the note on where the decision was first recorded. The second stands word for word |

### What stays and reads differently

| Old | New |
|---|---|
| ADR-0010, D-18: "Helpers for a module's own types live in that module's `testFixtures`: ID fixtures and `Arb` generators in the kernel, builders in events, the capture fixtures in the command service." | "Helpers for a module's own types live in that module's `testFixtures`, under the rule of ADR-0058: ID fixtures in the kernel and the capture fixtures in the command service." `:contracts-events` has no test fixtures, and no test fixtures hold an `Arb` generator |
| ADR-0010, D-19: "… re-runs in the GSD gates (ADR-0054) and in the two CI jobs below." | "… re-runs in the GSD gates (ADR-0054) and in two CI jobs (ADR-0059)." |
| ADR-0010, D-20: "`build` runs [command] (amendment of 2026-12-05), `integration-test` runs [command] with the Kover tasks, and `functional-test` runs the TestKit suite of `build-logic` as ADR-0033 decides; `ci-success` aggregates all three, so together they are `check`." | "Three jobs of `ci.yml`, which holds their commands, share the work. `build` runs the Gradle `build` without the integration tests, the TestKit suite of `build-logic` and the coverage verification over all modules. `integration-test` runs the integration tests and that verification. `functional-test` runs the TestKit suite as ADR-0033 decides. `ci-success` aggregates all three, so together they are `check`." |
| ADR-0033: "This ADR decides how the job runs it. Those decisions change for CI-runtime and runner reasons and not for test-level reasons, …" | "This ADR decides how the suite runs in both places. Those decisions change with the running time and the reliability of this one suite and not for test-level reasons, …" |
| ADR-0033: "Together they are the one answer to "how does CI run this suite": …" | "Together they are the one answer to "how does this suite run": …" |
| ADR-0033: "When the suite runs, the job starts it through the rate-limit wrapper of ADR-0016: [command]." | "When the suite runs, the job starts its lanes through the rate-limit wrapper of ADR-0016." |
| ADR-0033: "The watchdog fires at 18 minutes (`--after 1080`), …"; "The watchdog is `scripts/ci/dump-java-processes.sh --after 1080`, …" | The same two sentences without the argument |

The list `CHANGED` in the block check-fidelity holds the beginnings of the 27 old sentences that stand word for word in
none of the four records. Beside those above they are the title, three sentences of the first section and the heading
and the option of the Konsist rule, which lost the words "for the test-fixtures rule", and the note of 2026-12-16 with
the new link.

## Citations

Every live citation was read next to the section it means. The left column has the citation as it is before this plan.

| Place | What it means | Record |
|---|---|---|
| `ci.yml`, header, ADR-0010 | The skip of the TestKit suite | **ADR-0033** |
| `ci.yml`, job `build`, ADR-0010 | The gate `checkTestFixtures` | **ADR-0058** |
| `ci.yml`, job `integration-test`, ADR-0010 | The re-run, and what stays cacheable | **ADR-0059** |
| `ci.yml`, job `functional-test`, ADR-0010 three times and "second amendment of 2026-12-02" once | Lanes, loading, cache, diagnostics, skip | **ADR-0033**, once for all |
| `ci.yml`, step on the cache, ADR-0033 | The dependency cache | ADR-0033 |
| `scripts/ci/functional-test-inputs.sh`, ADR-0033 | The skip | ADR-0033, new path |
| `scripts/ci/dump-java-processes.sh`, ADR-0010 | The hang diagnostics | **ADR-0033** |
| `build-logic/build.gradle.kts`, ADR-0010 four times | Forks and memory, read-only cache, TestKit home, lanes | **ADR-0033** |
| `junit-platform.properties`, ADR-0010 | The time limit of a test | **ADR-0033** |
| `courses.test-suites.gradle.kts` twice, `TestFixturesCheck.kt` twice with the failure message, its functional test, ADR-0010 | The rule on test fixtures | **ADR-0058** |
| ADR-0054, ADR-0010 twice | The re-run in CI; the CI jobs that a new suite joins | **ADR-0059** |
| ADR-0054, ADR-0010 at "exclusion of the suite" and in More Information | The jobs; what ADR-0010 once recorded | ADR-0010 |
| ADR-0054, `docs/tooling.md`, links to ADR-0033 | The lanes, the measurements, the skip | ADR-0033, new path |
| `.claude/CLAUDE.md`, Build Rules, ADR-0010 | The rule on test fixtures | **ADR-0058** |
| `ARCHITECTURE.md` three times and with it `.claude/CLAUDE.md`, `CONVENTIONS.md`, `STRUCTURE.md` four times, `TESTING.md` at the test fixtures, `CONCERNS.md` at the empty module, ADR-0010 | The rule on test fixtures | **ADR-0058** |
| `CONCERNS.md` at the lanes, ADR-0010 | When to rebalance | **ADR-0033** |
| `TESTING.md`, "CI runs … with `--rerun`", no citation | The re-run in CI | **ADR-0059**, new |
| `.planning/PROJECT.md`, Gradle JVM Test Suites, ADR-0010 | The suites; the guard `checkTestFixtures` | ADR-0010; **ADR-0058**, new |
| Two pending todos on the TestKit cache and on the appendices, path of ADR-0033 | The file | ADR-0033, new path |
| `CONTRIBUTING.md`; `PROJECT.md`, suffix rule; `ROADMAP.md`, TEST-12; `STACK.md`; `TESTING.md`, suites, source sets, H2; `AxonServerEnvironment.kt`; `courses.coverage.gradle.kts`; `docs/tooling.md`, rejected skill | Levels, isolation, naming, H2, where helpers live | ADR-0010 |
| `PROJECT.md`, skip; `TESTING.md`, daemon arguments; `GradleFixture.kt`; `GradleFixtureDaemonJvmFunctionalTest.kt`; ADR-0040 | Skip, arguments of the fixture daemons, file listing | ADR-0033 |

No skill cites one of the two records. The comments in `ci.yml` and `build.gradle.kts` cited ADR-0010 for decisions that
ADR-0033 holds since 2026-12-16, because the split of that day left them out.

One comment in `build.gradle.kts` also claimed that the read-only cache "serves the fixtures nothing" on the runner.
ADR-0033 says since 2026-12-17 that this no longer holds, so the comment cites the section instead of repeating it.

Other scripts and options that an ADR names were read as well: `scripts/doctor.sh --ci` in ADR-0034, `docker compose up
-d --wait` in ADR-0005 and ADR-0011, `npm pack --ignore-scripts` in ADR-0028 and the script names in ADR-0016, ADR-0031,
ADR-0036 and ADR-0057. Each is what that record itself decides, so it stays.

## What the todos say, and what is true today

- Their findings hold. Their line numbers moved by a few lines.
- One todo retitles ADR-0033 to the TestKit suite, and the other puts the re-run of another suite into it. Both cannot
  be, so the re-run gets ADR-0059. The work plan repeats the second one, and unit F6 is corrected.
- The todo on ADR-0010 names two citations of the rule on test fixtures. There are 16 more places, the failure message
  of the check among them, which no test covered.
- It names one copied command. ADR-0010 holds two, and ADR-0033 one and twice the argument of the watchdog script.
- Neither names the eleven mentions of ADR-0010 that mean decisions of ADR-0033.

## Governed files

`.github/workflows/ci.yml`, `scripts/ci/functional-test-inputs.sh`, `scripts/ci/dump-java-processes.sh`,
`build-logic/build.gradle.kts`, `build-logic/src/main/kotlin/courses.test-suites.gradle.kts` and
`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`. Edit them with the
Edit tool only, never with `git apply` or another shell write. When the author declines a prompt, stop and report. The
pull request needs the `governance-approved` label.

## Review questions of ADR-0029

- One reason to change: the test levels (ADR-0010), the running time and reliability of the TestKit suite (ADR-0033),
  the ways to reach test fixtures (ADR-0058), the cache of the CI jobs and the suites that race a server (ADR-0059).
- One owner: `ci.yml` owns the commands, the argument of the watchdog script and the time limits. ADR-0033 owns why the
  watchdog waits 18 minutes. ADR-0054 owns how the option works, ADR-0010 the split into three jobs, and ADR-0058 the
  rule on test fixtures.
- What repeats an owner and stays, each for a reader who does not have the owner at hand:
  - The first sentence of the comment above `checkTestFixtures` in `courses.test-suites.gradle.kts` says what the block
    is for. The rest of the rule left it, and the KDoc of `TestFixturesCheck` lost its copy.
  - The failure message of the check names the remedy to a developer whose build has just failed.
  - Build Rules of `.claude/CLAUDE.md` hold the rule in one sentence, because every agent reads them before it plans.
  - ADR-0033 says 18 minutes twice, beside the times from which they follow, and ADR-0059 says why 30 and 20 minutes are
    enough. Without the number neither reason can be read.
  - ADR-0054 and ADR-0059 both say what to do when another module gets such a suite. Who revisits one of them has to
    change the gate and the jobs together.
- Links: code, workflows, the map and `.claude/CLAUDE.md` point to the records, and no link leads back. The records cite
  each other for reasons, which the rule allows.
- Name: each title and each file name says the subject of its record.
- Place: all are decision records in `docs/adr/`.

## Proof at planning time

- All patches apply to a22f1b52, and with the two new records they give the tree on which the checks ran.
- The new assertion failed while the message named ADR-0010 and passed after the change.
- These passed: `:build-logic:check`, `checkAdrs`, `checkUpstreamRecords`, `checkToolingInventory`,
  `checkTestFixtures`, `spotlessCheck` and both architecture suites.
- The whole `scripts/lint.sh` passed.
- After the first check of the plan the four records and two comments of the check on test fixtures were reworded.
  `:build-logic:check`, `checkAdrs`, `checkUpstreamRecords`, `checkTestFixtures`, `spotlessCheck` and the text and link
  steps of the lint passed again on the result.
- The shell tests of both scripts passed, 182 and 37 cases.
- The comparison with the old records named a sentence of ADR-0059 when a number in it was altered. The search for
  copied commands found four at the base.
- Not run: the whole `build` and Qodana. The executor runs both.

## Capability checks at planning time

- security: enforcement is on (ASVS level 1, block on high), so the plan has a threat model.
- api-coverage: the detector ran on this plan and answered `detected: false`. No external API is integrated.
- ai-integration and schema-gate: the change builds no AI system and touches no database schema or ORM file.
- assumption-delta: skipped by the tool (`phase_unresolved`), because a quick task has no phase section.
</context>

<texts>

Each block between its fences is the exact text or the exact patch. Take it out of this plan instead of typing it:
`awk '/^````$/{p=0} p; /^````[a-z]+ NAME$/{p=1}' "$PLAN"` prints the block NAME.

### ADR-0058: docs/adr/0058-test-fixtures-hold-only-test-helpers.md

````markdown adr-0058
---
status: "accepted"
date: "2026-12-30"
decision-makers: ["repository author (decision of 2026-12-05, first recorded in ADR-0010)"]
---

# ADR-0058: Test fixtures hold only test helpers that tests of other modules consume

## Context and Problem Statement

A test of one module often needs a helper that another module already has, for example readable course IDs that are the
same in every run. Gradle has a place for such helpers, the source set `testFixtures`: a module keeps them there, and
another module takes them into its tests with `testFixtures(project(...))`. Two modules of this repository have test
fixtures, `:contracts-kernel` and `:command-service` ([ADR-0010](0010-test-levels-as-jvm-test-suites.md)).

Gradle does not ask who takes them. A build script can add the test fixtures of a module to production code as well, and
the build stays green. That nearly happened here on 2026-12-05. The first plan of quick task 261205-dbi put shared
helpers into the test fixtures of one module, consumed them from `main` of another through
`implementation(testFixtures(...))` and needed a Dokka workaround because the first module's `main` would have been
empty. Review caught it; the build did not. The incident had two signs: production code that depended on test fixtures,
and a module with nothing else in it.

The question is what a `testFixtures` source set may hold, and what fails the build when a module breaks that.

## Considered Options

- A check in build-logic that reads the resolved classpaths of `main` (chosen).
- A Konsist rule over the `*.gradle.kts` scripts.

## Decision Outcome

Chosen option: "a check in build-logic that reads the resolved classpaths of `main`", because it finds test fixtures in
production code however they got there.

- **The rule.** A `testFixtures` source set holds only test helpers that tests of other modules consume. Code that any
  `main` source set needs lives in `main` and is consumed with a plain project dependency. A module whose only code is
  test fixtures is a design error.
- **The check.** Gradle offers a module in several forms, its _variants_, and labels each with what it provides, its
  _capability_. The test fixtures of a module are such a variant, with a capability of their own. `checkTestFixtures`,
  registered by `courses.test-suites` in every Kotlin module and run by `check`, resolves the compile and runtime
  classpaths of `main` and fails when either reaches a variant with a test-fixtures capability. The failure names the
  classpath, the edge and the capability. It also fails a module whose `testFixtures` source set holds code while `main`
  holds none. That second condition is the empty-`main` flag.
- **What stays free.** The test configurations (`testImplementation`, the configurations of the JVM test suites,
  `testFixturesApi` and `testFixturesImplementation`) never reach those classpaths, so they consume test fixtures
  freely.
- **CI.** CI's Build step names the task for the same reason as the licence and stale-suppression checks: a build that
  lost the gate fails instead of skipping it. Gradle stops when a task that the command names exists in no module, while
  `check` alone would pass without it.
- **Why not the scripts.** The choice of a build-logic check over a Konsist rule rests on what each one sees. Every
  production configuration (`api`, `implementation`, `compileOnly`, `compileOnlyApi`, `runtimeOnly`) feeds the compile
  or the runtime classpath of `main`, so the resolved graph covers every spelling of the dependency and fixtures that
  reach `main` through another module's `api`. A rule over the scripts sees only the text `testFixtures(` on a
  production line. A script can also ask for a capability by its name, with `requireCapability`, and never write that
  text. The check runs per module, reads the graph through lazy providers, is cacheable, and is safe under the
  configuration cache and isolated projects. In plain words, registering the check resolves nothing, so a build that
  does not run it pays nothing for it, and it works when Gradle reuses the configuration of an earlier build or
  configures each module on its own. The empty-`main` flag is included because it is cheap and catches the second sign
  of the incident.

### Consequences

- Good, because a module that breaks the rule fails its own `check`, and the message says which dependency to change.
- Bad, because a second production source set stays unchecked until someone adds it to the check.

### Confirmation

- `TestFixturesCheckFunctionalTest` proves that `implementation`, `api`, `compileOnly`, `runtimeOnly`, a
  `requireCapability` declaration and a transitive `api` exposure each fail `checkTestFixtures`, that the test
  configurations pass and an unchanged rerun is up to date, and that test fixtures without `main` code fail.

## Pros and Cons of the Options

### A check in build-logic over the resolved classpaths

- Good, because it sees the dependency that Gradle resolved, whatever way a script spells it.
- Bad, because it reads only the source sets that it is given, which is `main`.

### A Konsist rule over the Gradle scripts

- Good, because it runs without TestKit and reads like the configuration rule of `ContractsArchitectureTest`.
- Bad, because it sees only one spelling. It misses `requireCapability`, variables, bundles, conventions and transitive
  exposure through another module's `api`, and it reports from the suite of another module.

## More Information

- This decision was first recorded in ADR-0010, on 2026-12-05 (quick task 261205-k9d). Quick task 261230-ctg moved it
  here on 2026-12-30, because it changes with the ways in which production code can take test fixtures, and the test
  levels do not (ADR-0029, Rule 1). This record supersedes that part of ADR-0010. No decision changed.
- When a module gets a second production source set, for example the `aot` source set of Spring Boot's AOT plugin, add
  its classpaths to the check, which reads only `main` today.
- The update of 2026-12-29 (quick task 261229-knc) changed no decision. It was made in ADR-0010. `checkTestFixtures`
  moved from `courses.kotlin-library`, now `courses.kotlin-jvm`, to `courses.test-suites`, which declares the suites
  that consume the fixtures. `:doctor` was the one module that applied only the first plugin. It applies the second one
  now, so every Kotlin module still has the check.
````

### ADR-0059: docs/adr/0059-ci-re-runs-the-command-service-integration-suite.md

````markdown adr-0059
---
status: "accepted"
date: "2026-12-30"
decision-makers: ["repository author (decision of 2026-11-28, first recorded in ADR-0010)"]
---

# ADR-0059: CI re-runs the command service's integration suite and never replays a cached pass

## Context and Problem Statement

The job `Integration tests and coverage` of a pull request is green, and its reader takes from it that the integration
tests passed on this change. Gradle does not promise that. It keeps the result of a task together with its inputs, and
when the same inputs come again, it takes the kept result instead of running the task. For a test suite that is a
replay: the job is green, its log marks the task with `FROM-CACHE`, and no test ran.

For most suites a replay is as good as a run, because their result follows from their inputs. The integration suite of
the command service is different. Its tests let commands compete on a real Axon Server, and the timing of that race is
no input that Gradle knows.

Gradle keeps results and downloads in one directory, `~/.gradle`, the _Gradle user home_. A job of CI starts on a fresh
machine without it, so the action `setup-gradle` saves its caches in one job and restores them in later ones. `basic` is
the open-source way of the action to do that, through the cache of GitHub Actions.

That is how CI could replay this suite. CI's Gradle jobs restore a Gradle user home that `setup-gradle` wrote from main
with `cache-provider: basic`. Its `~/.gradle/caches` includes the local build cache and cannot be narrowed (the
integration job of main push run 45839542899 loaded build-logic tasks FROM-CACHE). A pull request that leaves the
command service unchanged could therefore replay main's result, and a replayed pass of a suite that races a real Axon
Server proves nothing.

The question is whether CI may take the result of this suite from the cache.

## Considered Options

- Every job that uses the suite runs its tests again each time (chosen).
- A job may replay them from the restored cache, as it did before.

## Decision Outcome

Chosen option: "every job that uses the suite runs its tests again each time", because the race takes place only when
the tests run.

- **The jobs.** Two jobs of `ci.yml` use the suite, and both run its task with Gradle's option `--rerun`, which executes
  the task whatever the cache holds. `integration-test`, shown as `Integration tests and coverage`, runs the whole
  suite against an Axon Server that the tests start. `compose-smoke`, shown as `Compose smoke test`, starts the Docker
  Compose stack that a contributor uses and runs one test class of the suite from the host against it. That is the host
  scenario. In `compose-smoke` a replay would also skip the host scenario against the stack the job starts, because the
  running stack is no task input.
- **What stays cacheable.** The `:test-support` smoke suite, the unit and component suites and compilation stay
  cacheable.
- **The gates of GSD.** They re-run the suite too, as
  [ADR-0054](0054-gsd-execute-phase-gates-run-gradle-and-qodana.md#the-integration-suite-of-the-command-service)
  decides. It also says how the option works and which other ways to force a run were weighed.

### Consequences

- Good, because a green job says that the tests it names ran in that job and passed.
- Bad, because a pull request pays for the suite even when it leaves the command service unchanged. The cost is none for
  a pull request that changes the command service, because the suite executes anyway. Otherwise it is about one minute
  in `integration-test` (the Phase 2 suite took about 57 seconds in CI run 46099471930) and a JVM and Spring start in
  `compose-smoke`. In the measurements that follow, the job command is the one of `integration-test`. Locally, the job
  command took 40 seconds warm with the re-run.
- The time limits of the jobs stay. The re-run cannot make a job slower than a run in which every task executes. The
  cold local run of the job command took 71 seconds, and cold CI runs of the Phase 2 job took 2 minutes 31 seconds to 3
  minutes 8 seconds. So `timeout-minutes` stays 30 for `integration-test` and 20 for `compose-smoke`.

### Confirmation

No check proves that the two commands hold the option. The log of each job shows it: the command with the option, and
`Task :command-service:integrationTest` without `FROM-CACHE` behind it, for example in CI run 52651333904.

## More Information

- This decision was first recorded in ADR-0010, on 2026-11-28 (quick task 261128-fk7). Quick task 261230-ctg moved it
  here on 2026-12-30, because it changes with the cache of the CI jobs and with the suites that race a server, and the
  test levels do not (ADR-0029, Rule 1). This record supersedes that part of ADR-0010. No decision changed.
- Revisit it when another module gets an Axon Server integration suite (add its path to both jobs and to the gate
  command that ADR-0054 describes) and when a job approaches its timeout.
````

### Patch of ADR-0010, ADR-0033 with its rename, ADR-0054 and docs/tooling.md

````diff records
diff --git a/docs/adr/0010-test-levels-as-jvm-test-suites.md b/docs/adr/0010-test-levels-as-jvm-test-suites.md
index 7b22fbfc..9c3ff67b 100644
--- a/docs/adr/0010-test-levels-as-jvm-test-suites.md
+++ b/docs/adr/0010-test-levels-as-jvm-test-suites.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-29"
+date: "2026-12-30"
 decision-makers: ["repository author"]
 ---
 
@@ -35,8 +35,6 @@ fast and complete.
 - The shared Axon Server container holder of `axoniq-testcontainer` (`SharedAxonServerContainer`) as the singleton.
 - Purging the shared Axon Server between tests.
 - Adding Kover (coverage) in Phase 3, as RESEARCH first proposed.
-- A Konsist rule over the `*.gradle.kts` scripts instead of a build-logic check, for the test-fixtures rule (amendment of
-  2026-12-05).
 
 ## Decision Outcome
 
@@ -56,21 +54,22 @@ settle the details:
   with `mustRunAfter`. There is no `quickCheck` and no `fullCheck`. A human who wants a fast loop runs `./gradlew test` or
   `componentTest`. The Gradle build cache keeps unchanged integration tests from re-running, with one exception: the
   command service's suite re-runs in the GSD gates
-  ([ADR-0054](0054-gsd-execute-phase-gates-run-gradle-and-qodana.md)) and in the two CI jobs below.
-- **Parallel CI jobs (D-20).** `build` runs
-  `./gradlew build checkDependencyLicences checkStaleSuppressions checkTestFixtures -x integrationTest -x :build-logic:functionalTestLanes -x :koverVerify -x :checkCoverageTiers`
-  (amendment of 2026-12-05), `integration-test` runs
-  `./gradlew integrationTest :command-service:integrationTest --rerun` with the Kover tasks, and `functional-test`
-  runs the TestKit suite of `build-logic` as [ADR-0033](0033-ci-execution-of-the-build-logic-testkit-suite.md)
-  decides; `ci-success` aggregates all three, so together they are `check`. The
-  TestKit suite of `build-logic` got its own job on 2026-11-25: it ran its fixtures one at a time then and took about 9
-  of the 13.5 minutes of the `build` job (CI run 45507745588). Locally, `check` still runs it (D-19).
-- **Shared infrastructure.** Testcontainers singletons live in a small `:test-support` module (D-18), because
-  they belong to no module's types. Helpers for a module's own types live in that module's `testFixtures`: ID fixtures and
-  `Arb` generators in the kernel, builders in events, the capture fixtures in the command service. The module owns its
-  Axon Server singleton, started from the digest-pinned catalog image, instead of the `SharedAxonServerContainer` holder
-  of `axoniq-testcontainer`, whose image is a hard-coded floating `latest` that bypasses the pin (UP-0007). Reuse across
-  JVMs is opt-in and local only (`testcontainers.reuse.enable`), and CI never enables it.
+  ([ADR-0054](0054-gsd-execute-phase-gates-run-gradle-and-qodana.md)) and in two CI jobs
+  ([ADR-0059](0059-ci-re-runs-the-command-service-integration-suite.md)).
+- **Parallel CI jobs (D-20).** Three jobs of `ci.yml`, which holds their commands, share the work. `build` runs the
+  Gradle `build` without the integration tests, the TestKit suite of `build-logic` and the coverage verification over all
+  modules. `integration-test` runs the integration tests and that verification. `functional-test` runs the TestKit suite
+  as [ADR-0033](0033-execution-of-the-build-logic-testkit-suite.md) decides. `ci-success` aggregates all three, so
+  together they are `check`. The TestKit suite of `build-logic` got its own job on 2026-11-25: it ran its fixtures one at
+  a time then and took about 9 of the 13.5 minutes of the `build` job (CI run 45507745588). Locally, `check` still runs
+  it (D-19).
+- **Shared infrastructure.** Testcontainers singletons live in a small `:test-support` module (D-18), because they
+  belong to no module's types. Helpers for a module's own types live in that module's `testFixtures`, under the rule of
+  [ADR-0058](0058-test-fixtures-hold-only-test-helpers.md): ID fixtures in the kernel and the capture fixtures in the
+  command service. The module owns its Axon Server singleton, started from the digest-pinned catalog image, instead of
+  the `SharedAxonServerContainer` holder of `axoniq-testcontainer`, whose image is a hard-coded floating `latest` that
+  bypasses the pin (UP-0007). Reuse across JVMs is opt-in and local only (`testcontainers.reuse.enable`), and CI never
+  enables it.
 - **Isolation by fresh data (D-16).** Tests on the shared Axon Server create their own entities from fresh TypeIDs and
   never purge the store. That is parallel-safe because DCB criteria select events by tag, and a global check such as
   name uniqueness uses unique data. A test whose subject is one fixed value, such as the longest course name key, cannot
@@ -91,45 +90,6 @@ settle the details:
   thresholds and the CI reporting are left to TEST-08 in Phase 3. Leaving Kover itself to Phase 3, as RESEARCH first
   proposed, was rejected because TEST-11 is a Phase 2 requirement.
 
-Amendment of 2026-11-28 (author decision): CI's Gradle jobs restore a Gradle user home that `setup-gradle` wrote from
-main with `cache-provider: basic`. Its `~/.gradle/caches` includes the local build cache and cannot be narrowed (the
-integration job of main push run 45839542899 loaded build-logic tasks FROM-CACHE). A pull request that leaves the
-command service unchanged could therefore replay main's result, and a replayed pass of a suite that races a real
-Axon Server proves nothing. The `integration-test` and `compose-smoke` jobs now name
-`:command-service:integrationTest --rerun`. In `compose-smoke` a replay would also skip the host scenario against the
-stack the job starts, because the running stack is no task input. The `:test-support` smoke suite, the unit and
-component suites and compilation stay cacheable.
-
-The cost is none for a pull request that changes the command service, because the suite executes anyway. Otherwise it
-is about one minute in `integration-test` (the Phase 2 suite took about 57 seconds in CI run 46099471930) and a JVM
-and Spring start in `compose-smoke`. Locally, the job command took 40 seconds warm with the re-run. The re-run cannot
-make a job slower than a run in which every task executes. The cold local run of the job command took 71 seconds, and
-cold CI runs of the Phase 2 job took 2 minutes 31 seconds to 3 minutes 8 seconds. So `timeout-minutes` stays 30 for
-`integration-test` and 20 for `compose-smoke`. The gate side of the change is in
-[ADR-0054](0054-gsd-execute-phase-gates-run-gradle-and-qodana.md).
-
-Amendment of 2026-12-05 (author decision of 2026-12-05, quick task 261205-k9d): a `testFixtures` source set holds only
-test helpers that tests of other modules consume. Code that any `main` source set needs lives in `main` and is consumed
-with a plain project dependency. A module whose only code is test fixtures is a design error. The cause was the first
-plan of quick task 261205-dbi, which put shared helpers into the test fixtures of one module, consumed them from `main`
-of another through `implementation(testFixtures(...))` and needed a Dokka workaround because the first module's `main`
-would have been empty. Review caught it; the build did not.
-
-The build now does. `checkTestFixtures`, registered by `courses.test-suites` in every Kotlin module and run by
-`check`, resolves the compile and runtime classpaths of `main` and fails when either reaches a variant with a
-test-fixtures capability. The failure names the classpath, the edge and the capability. It also fails a module whose
-`testFixtures` source set holds code while `main` holds none. The test configurations (`testImplementation`, the
-configurations of the JVM test suites, `testFixturesApi` and `testFixturesImplementation`) never reach those classpaths,
-so they consume test fixtures freely. CI's Build step names the task for the same reason as the licence and
-stale-suppression checks: a build that lost the gate fails instead of skipping it.
-
-The choice of a build-logic check over a Konsist rule rests on what each one sees. Every production configuration
-(`api`, `implementation`, `compileOnly`, `compileOnlyApi`, `runtimeOnly`) feeds the compile or the runtime classpath of
-`main`, so the resolved graph covers every spelling of the dependency and fixtures that reach `main` through another
-module's `api`. A rule over the scripts sees only the text `testFixtures(` on a production line. The check runs per
-module, reads the graph through lazy providers, is cacheable, and is safe under the configuration cache and isolated
-projects. The empty-`main` flag is included because it is cheap and catches the second sign of the incident.
-
 ### Consequences
 
 - Good, because there is one command, `./gradlew check`, that runs every level, and an executor cannot report green
@@ -153,10 +113,6 @@ projects. The empty-`main` flag is included because it is cheap and catches the
 - `koverXmlReport` of any module that applies the convention lists the code reached by every suite; no module needs
   coverage configuration of its own.
 - `ci.yml` has the three jobs and the `ci-success` aggregate, which makes all three required through ADR-0001.
-- `TestFixturesCheckFunctionalTest` proves that `implementation`, `api`, `compileOnly`, `runtimeOnly`, a
-  `requireCapability` declaration and a transitive `api` exposure each fail `checkTestFixtures`, that the test
-  configurations pass and an unchanged rerun is up to date, and that test fixtures without `main` code fail;
-  `checkTestFixtures` runs from `check` in every Kotlin module, and CI's Build step names it (amendment of 2026-12-05).
 
 ## Pros and Cons of the Options
 
@@ -202,31 +158,22 @@ projects. The empty-`main` flag is included because it is cheap and catches the
 - Bad, because TEST-11 asks for coverage per level in this phase, and adding the plugin later would leave the first suites
   without numbers.
 
-### A Konsist rule over the Gradle scripts for the test-fixtures rule
-
-- Good, because it runs without TestKit and reads like the configuration rule of `ContractsArchitectureTest`.
-- Bad, because it sees only one spelling. It misses `requireCapability`, variables, bundles, conventions and transitive
-  exposure through another module's `api`, and it reports from the suite of another module.
-
 ## More Information
 
 - Decisions: D-15 to D-22, D-11 (test ID sources) and TEST-11, TEST-12, TEST-14.
 - Upstream record: [UP-0007](../upstream/0007-shared-testcontainer-latest-image.md), reported as AxonIQ/axoniq-framework#812.
-- The amendment of 2026-11-28 (author decision, recorded by quick task 261128-fk7) changes the `integration-test` and
-  `compose-smoke` jobs. Revisit it when another module gets an Axon Server integration suite (add its path to both jobs
-  and to the gate command that ADR-0054 describes) and when a job approaches its timeout.
-- The amendment of 2026-12-05 (quick task 261205-k9d) adds `checkTestFixtures`. When a module gets a second production
-  source set, for example the `aot` source set of Spring Boot's AOT plugin, add its classpaths to the check, which reads
-  only `main` today.
 - Revisit the fork settings when measurements justify in-fork parallelism, the level boundaries when the Axon Server
   boundary stops being the cost driver, and the convention when the JVM Test Suite API leaves incubation.
 - The update of 2026-12-16 (quick task 261216-anq) changed no decision. The decisions of the amendment of 2026-12-01
   and of both amendments of 2026-12-02 on how CI runs the TestKit suite of `build-logic` moved to
-  [ADR-0033](0033-ci-execution-of-the-build-logic-testkit-suite.md), which supersedes them, because they change for
+  [ADR-0033](0033-execution-of-the-build-logic-testkit-suite.md), which supersedes them, because they change for
   CI-runtime reasons and not for test-level reasons (ADR-0029, Rule 1).
 - The update of 2026-12-25 (quick task 261225-mhx) adds the case of a fixed value to the isolation rule, for the test of
   the longest course name key.
-- The update of 2026-12-29 (quick task 261229-knc) changed no decision. `checkTestFixtures` moved from
-  `courses.kotlin-library`, now `courses.kotlin-jvm`, to `courses.test-suites`, which declares the suites that consume
-  the fixtures. `:doctor` was the one module that applied only the first plugin. It applies the second one now, so every
-  Kotlin module still has the check.
+- The update of 2026-12-30 (quick task 261230-ctg) changed no decision. Two amendments moved to records of their own,
+  which supersede them, because they change for other reasons than the test levels (ADR-0029, Rule 1): the amendment of
+  2026-11-28, on the re-run of the command service's integration suite in CI, to
+  [ADR-0059](0059-ci-re-runs-the-command-service-integration-suite.md), and the amendment of 2026-12-05, on what test
+  fixtures may hold, to [ADR-0058](0058-test-fixtures-hold-only-test-helpers.md). The bullet on the parallel CI jobs no
+  longer copies their commands, which `ci.yml` owns, and the one on the shared infrastructure names only test fixtures
+  that exist.
diff --git a/docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
similarity index 92%
rename from docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
rename to docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
index e4c5806e..a6bb4ecd 100644
--- a/docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
+++ b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
@@ -1,20 +1,31 @@
 ---
 status: "accepted"
-date: "2026-12-29"
+date: "2026-12-30"
 decision-makers:
   ["repository author (decisions of 2026-12-01, 2026-12-02, 2026-12-17 and 2026-12-24, restated by 261216-anq)"]
 ---
 
-# ADR-0033: CI execution of the build-logic TestKit suite
+# ADR-0033: Execution of the build-logic TestKit suite, locally and on CI
 
 ## Context and Problem Statement
 
-A contributor who opens a pull request sees the `Functional tests (build-logic)` job of the CI workflow either finish
-within seconds or run for minutes, and wants to know why. The job runs the TestKit suite of `build-logic`: throwaway
-Gradle builds that apply the convention plugins of this repository and prove what they do.
-[ADR-0010](0010-test-levels-as-jvm-test-suites.md) decides that the suite has its own CI job (D-20) and that the local
-`check` still runs it (D-19). This ADR decides how the job runs it. Those decisions change for CI-runtime and
-runner reasons and not for test-level reasons, so they sit here and not in ADR-0010 (ADR-0029, Rule 1).
+A contributor who changes a convention plugin runs `./gradlew check`, waits for minutes and wants to know what takes so
+long. Another one opens a pull request, sees the `Functional tests (build-logic)` job of the CI workflow either finish
+within seconds or run for minutes, and wants to know why. Both have met the TestKit suite of `build-logic`, the build
+that holds the convention plugins of this repository. TestKit is Gradle's library for testing plugins: the tests start
+throwaway Gradle builds, the _fixtures_, that apply the plugins and prove what they do.
+
+[ADR-0010](0010-test-levels-as-jvm-test-suites.md) decides that the local `check` runs the suite (its decision D-19) and
+that the suite has its own CI job (D-20). This ADR decides how the suite runs in both places. Those decisions change
+with the running time and the reliability of this one suite and not for test-level reasons, so they sit here and not in
+ADR-0010 (ADR-0029, Rule 1). Some of them hold for every run, the others on CI only:
+
+- **Every run.** How a fixture loads `build-logic`, how the test classes are spread over four test JVMs, the read-only
+  dependency cache, the time limit of a test and the memory of the Gradle processes that run the fixtures. `check` and
+  CI spread the classes in four groups of about the same length, the _lanes_. The read-only cache gives a fixture what
+  the build that runs the tests has already downloaded.
+- **CI only.** Which runs execute the suite, the dependency cache that the job restores, the time limit of the step, the
+  watchdog and the artifacts. The _watchdog_ writes down what every JVM is doing when a run takes too long.
 
 The problems, in the order of the parts of the decision that answer them:
 
@@ -85,7 +96,7 @@ Which dependency caches the fixture builds read:
 
 Chosen option, one per part: a repository script over plain git for the skip, a frozen plugin jar with an included mode
 for the loading, four explicit lanes, two dependency caches, and four layers of hang diagnostics. Together they are the
-one answer to "how does CI run this suite": the skip saves the run, the loading and the lanes shorten it, the caches
+one answer to "how does this suite run": the skip saves the run, the loading and the lanes shorten it, the caches
 lessen its downloads, and the diagnostics make it observable when it hangs. The decision has five parts:
 
 1. Which runs execute the suite.
@@ -149,9 +160,8 @@ rule of the `main` ruleset makes the tip of main the base, and every push to mai
 the repository, such as the runner image or a remote repository, shows on the next push to main, and a
 `workflow_dispatch` run on a branch forces a full run. The local `check` still runs the suite (D-19 of ADR-0010).
 
-When the suite runs, the job starts it through the rate-limit wrapper of
-[ADR-0016](0016-ci-dependency-downloads.md): `scripts/ci/retry-on-rate-limit.sh ./gradlew
-:build-logic:functionalTestLanes --console=plain`.
+When the suite runs, the job starts its lanes through the rate-limit wrapper of
+[ADR-0016](0016-ci-dependency-downloads.md).
 
 ### How a fixture loads `build-logic`
 
@@ -321,8 +331,8 @@ The first three layers derive from one measurement. The largest single test took
 slowest runner and 161 seconds locally with a cold TestKit home. The default timeout of 8 minutes is about three times
 that, so one hung test plus the slowest normal step, about 12.5 minutes, still ends inside the 22-minute step timeout.
 The 22 minutes leave the job's 30 minutes (`timeout-minutes: 30`) room for the dumps and the uploads. The watchdog fires
-at 18 minutes (`--after 1080`), beyond any normal run, and before the step timeout ends the Gradle client, whose
-cancellation stops the test workers.
+at 18 minutes, beyond any normal run, and before the step timeout ends the Gradle client, whose cancellation stops the
+test workers.
 
 The test timeout is set in `build-logic/src/functionalTest/resources/junit-platform.properties`. The test runs in a
 separate thread, so it fails at the timeout even when the TestKit call ignores the interrupt, and JUnit prints a dump of
@@ -330,14 +340,13 @@ every thread to the test's standard output before it interrupts the test. A prob
 tests of `CiMavenMirrorFunctionalTest` with timeout failures that name each test in 22 seconds, and the class XML held
 the stack of the blocked `GradleRunner` call in the failures and in the dump.
 
-The watchdog is `scripts/ci/dump-java-processes.sh --after 1080`, started in the background of the step, and a step
-after the suite runs the same script on a failure or a cancellation. The script writes, for every JVM, the thread dump
-with locks, the command line, the class-metadata summary (`VM.metaspace`) and the heap summary, and writes the process
-table and the TestKit daemon logs. It never asks for system properties or the environment, never copies a heap dump, and
-prints only fixed progress lines. The `functional-test-diagnostics` artifact holds the dumps of both steps and the
-binary test results of the lanes. While a lane runs, its results so far sit in `binary/in-progress-results-generic.bin`,
-and a finished lane has `binary/results-generic.bin`, so a hung run still shows which lanes ended and what the hung one
-ran.
+The watchdog is `scripts/ci/dump-java-processes.sh`, started in the background of the step, and a step after the suite
+runs the same script on a failure or a cancellation. The script writes, for every JVM, the thread dump with locks, the
+command line, the class-metadata summary (`VM.metaspace`) and the heap summary, and writes the process table and the
+TestKit daemon logs. It never asks for system properties or the environment, never copies a heap dump, and prints only
+fixed progress lines. The `functional-test-diagnostics` artifact holds the dumps of both steps and the binary test
+results of the lanes. While a lane runs, its results so far sit in `binary/in-progress-results-generic.bin`, and a
+finished lane has `binary/results-generic.bin`, so a hung run still shows which lanes ended and what the hung one ran.
 
 Two probes on the real suite, with a random value in the environment of every fixture build, dumped the live test
 workers with their `Test worker` thread inside `GradleRunner` and the fixture daemons of the TestKit home. The random
@@ -600,3 +609,8 @@ logs only then.
   from `governance/governed-paths.txt`, their one list, instead of a copy (ADR-0029). `.mise/` therefore counts through
   its configuration files and no longer as a whole: lock files, environment files and tasks below it, and a symbolic
   link of that name, are no inputs.
+- Updated on 2026-12-30 (quick task 261230-ctg): no decision changed. The title, the file name and the Context said that
+  this record decides how CI runs the suite, while the loading of the fixtures, their spread over test JVMs, the
+  read-only cache, the time limit of a test and the arguments of the fixture daemons hold for every run. They now say
+  how the suite runs. The file was named `0033-ci-execution-of-the-build-logic-testkit-suite.md` before, and the records
+  of finished work still call it that. The commands of the job stand in `ci.yml` only.
diff --git a/docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md b/docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md
index ba42e1f3..e729a862 100644
--- a/docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md
+++ b/docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-29"
+date: "2026-12-30"
 decision-makers: ["repository author (decisions of 2026-11-26, 2026-11-28 and 2026-12-02, first recorded in ADR-0004)"]
 ---
 
@@ -96,8 +96,7 @@ readable.
 `build` runs `check`, and the `courses.test-suites` convention wires every JVM test suite into `check`, including
 `integrationTest`. The root `check` also reaches the `check` of the included `build-logic` with its TestKit suite, and
 `scripts/qodana.sh` then runs the `qodana` job. The test gate therefore covers CI's `build`, `integration-test`,
-`functional-test` and `qodana` jobs together, except `checkDependencyLicences`, which CI's `build` job names explicitly
-and `check` does not include.
+`functional-test` and `qodana` jobs together.
 
 The gate needs a running Docker-compatible engine, because the integration suites use Testcontainers and Qodana runs in
 a container.
@@ -129,8 +128,7 @@ Axon Server singleton the command service's suite exercises through its `:test-s
 component suites, compilation and Qodana. Local `check` and `build` are unchanged. One execution per gate is one more
 sample, not a proof that no test is flaky. `workflow.build_command` is unchanged, because `assemble` runs no test task.
 
-CI makes the same change in its `integration-test` and `compose-smoke` jobs, recorded in
-[ADR-0010](0010-test-levels-as-jvm-test-suites.md).
+CI makes the same change, as [ADR-0059](0059-ci-re-runs-the-command-service-integration-suite.md) decides.
 
 Cost: measured on Gradle 9.9.2 with unchanged inputs, the Gradle part of the gate took 6 seconds with every task cached
 and 41 seconds with the re-run, so each gate costs about 35 seconds more. That is the price of one real execution of the
@@ -142,10 +140,10 @@ guarantee, as options 7 to 11 show.
 The build-logic TestKit suite joins the test gate (quick task 261202-eop, author decision of 2026-12-02). The command
 drops only the exclusion of the suite. `build` reaches the suite because the root `build.gradle.kts` makes the root
 `check` depend on the `check` of the included `build-logic`, whose `check` depends on `functionalTestLanes`, which runs
-the suite in four lanes ([ADR-0033, The lanes](0033-ci-execution-of-the-build-logic-testkit-suite.md#the-lanes)).
+the suite in four lanes ([ADR-0033, The lanes](0033-execution-of-the-build-logic-testkit-suite.md#the-lanes)).
 `--rerun` stays on `:command-service:integrationTest` alone. Why now: the revisit trigger about the suite's speed fired.
 Since the parallel fixtures of 2026-12-02
-([ADR-0033](0033-ci-execution-of-the-build-logic-testkit-suite.md#more-information)) the suite runs in four forks,
+([ADR-0033](0033-execution-of-the-build-logic-testkit-suite.md#more-information)) the suite runs in four forks,
 locally 3 minutes 41 seconds with a cold TestKit home and 3 minutes 51 seconds with a warm one, and a wave that breaks a
 convention plugin end to end now fails the gate after the merge instead of CI's `functional-test` job after the push.
 
@@ -236,13 +234,16 @@ tasks that ran and the result of Qodana. The evidence so far is the runs measure
   commands are described and no longer quoted, because `.planning/config.json` holds them (ADR-0029, rule 2). What
   ADR-0010 recorded about the lanes, the forks and the skip rule of the TestKit suite is cited from ADR-0033, which
   holds it since 2026-12-16.
+- Updated on 2026-12-30 (quick task 261230-ctg): no decision changed. The re-run in CI is cited from ADR-0059, which
+  holds it since that day. The text said that `check` does not include `checkDependencyLicences`. It does, in every
+  Kotlin module, so the test gate covers CI's `build` job without an exception.
 
 ### When to revisit
 
 - When a gate run approaches the 2700-second limit, or when a gate times out.
 - When CI's `build` or `integration-test` job changes the tasks it runs.
 - When another module gets its own Axon Server integration suite (add its path to the gate command, the policy and both
-  CI jobs of [ADR-0010](0010-test-levels-as-jvm-test-suites.md)).
+  CI jobs of [ADR-0059](0059-ci-re-runs-the-command-service-integration-suite.md)).
 - When the build-logic TestKit suite proves flaky in a gate or slows waves noticeably (it joined the gate on
   2026-12-02, quick task 261202-eop), when a component or unit test proves flaky, or when a gate replays a cached pass
   of a test that is later found flaky.
diff --git a/docs/tooling.md b/docs/tooling.md
index 68acfd9a..b4a315e1 100644
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -106,7 +106,7 @@ For a fast loop while developing, run `./gradlew test` or `./gradlew componentTe
 `./gradlew build` run every suite, including the integration tests and the TestKit functional tests of `build-logic` (CI
 runs each of these in a parallel job of its own, and skips the TestKit suite on a pull request that changes none of its
 inputs, as `scripts/ci/functional-test-inputs.sh` decides; see
-[ADR-0033](adr/0033-ci-execution-of-the-build-logic-testkit-suite.md#which-runs-execute-the-suite)). `check` and CI run
+[ADR-0033](adr/0033-execution-of-the-build-logic-testkit-suite.md#which-runs-execute-the-suite)). `check` and CI run
 the TestKit suite of `build-logic` through `functionalTestLanes`, in four balanced single-fork lanes;
 `./gradlew :build-logic:functionalTest --tests ...` runs a focused part of it in four round-robin forks (ADR-0033). In CI
 the `functional-test` job gives the fixtures a TestKit home of their own through `COURSES_TESTKIT_DIR` and restores its
````

### Patch of the functional test

````diff rule-test
diff --git a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt
index 175cae39..26d27419 100644
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt
@@ -11,7 +11,7 @@ import org.gradle.testkit.runner.TaskOutcome
 import org.junit.jupiter.api.Test
 import org.junit.jupiter.api.io.TempDir
 
-/** Proves the rule of ADR-0010 that test fixtures are consumed only by tests, through `checkTestFixtures`. */
+/** Proves the rule of ADR-0058 that test fixtures are consumed only by tests, through `checkTestFixtures`. */
 class TestFixturesCheckFunctionalTest {
     @TempDir lateinit var projectDir: Path
 
@@ -100,7 +100,10 @@ class TestFixturesCheckFunctionalTest {
 
         val result = fixture.runAndFail(":lib:checkTestFixtures")
 
-        withClue(result.output) { result.output shouldContain ":lib: testFixtures holds code but main holds none" }
+        withClue(result.output) {
+            result.output shouldContain ":lib: testFixtures holds code but main holds none"
+            result.output shouldContain "See docs/adr/0058-test-fixtures-hold-only-test-helpers.md."
+        }
     }
 
     private fun consumerScript(declaration: String): String =
````

### Replacements in the check and its convention plugin (governed)

````diff rule
diff --git a/build-logic/src/main/kotlin/courses.test-suites.gradle.kts b/build-logic/src/main/kotlin/courses.test-suites.gradle.kts
index 00f35236..f5755be0 100644
--- a/build-logic/src/main/kotlin/courses.test-suites.gradle.kts
+++ b/build-logic/src/main/kotlin/courses.test-suites.gradle.kts
@@ -127,20 +127,19 @@ tasks.named("check") {
     dependsOn(testing.suites.withType<JvmTestSuite>().map { suite -> suite.targets.map { target -> target.testTask } })
 }
 
-// Test fixtures hold only test helpers that tests of other modules consume (ADR-0010). Code that any `main` needs lives
-// in `main` and is consumed with a plain project dependency, and a module whose only code is test fixtures is a design
-// error. Every production configuration (`api`, `implementation`, `compileOnly`, `compileOnlyApi`, `runtimeOnly`) feeds
-// the compile or the runtime classpath of `main`, so reading the resolved graph of those two classpaths catches a
-// test-fixtures variant whatever spelling declared it: the `testFixtures(...)` helper, `requireCapability`, a variable,
-// a bundle, a convention, or fixtures that reach `main` through the `api` of another module. The task takes the graph
-// as sorted strings from lazy providers, so nothing resolves at configuration time, and it runs per module, so it is
-// safe under the configuration cache and isolated projects. It is part of `check` and named on the CI command. It reads
-// only `main`: a second production source set must be added here when one appears.
+// Test fixtures hold only test helpers that tests of other modules consume (ADR-0058). Every production configuration
+// (`api`, `implementation`, `compileOnly`, `compileOnlyApi`, `runtimeOnly`) feeds the compile or the runtime classpath
+// of `main`, so reading the resolved graph of those two classpaths catches a test-fixtures variant whatever spelling
+// declared it: the `testFixtures(...)` helper, `requireCapability`, a variable, a bundle, a convention, or fixtures
+// that reach `main` through the `api` of another module. The task takes the graph as sorted strings from lazy
+// providers, so registering the check resolves nothing, and it runs per module, so it is safe under the configuration
+// cache and isolated projects. It is part of `check` and named on the CI command. It reads only `main`: a second
+// production source set must be added here when one appears.
 val checkTestFixtures =
     tasks.register<TestFixturesCheck>("checkTestFixtures") {
         group = LifecycleBasePlugin.VERIFICATION_GROUP
         description =
-            "Fails when main consumes test fixtures or a module has test fixtures and no main code (ADR-0010)."
+            "Fails when main consumes test fixtures or a module has test fixtures and no main code (ADR-0058)."
         val classpathNames =
             listOf(JavaPlugin.COMPILE_CLASSPATH_CONFIGURATION_NAME, JavaPlugin.RUNTIME_CLASSPATH_CONFIGURATION_NAME)
         for (classpathName in classpathNames) {
diff --git a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
index fc86e78e..bbd0677b 100644
--- a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
+++ b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
@@ -64,11 +64,7 @@ fun testFixturesConsumers(classpath: String, root: ResolvedComponentResult): Lis
 
 /**
  * Fails the build when a module consumes test fixtures from production code, or has test fixtures and no production
- * code (ADR-0010).
- *
- * The rule: a `testFixtures` source set holds only test helpers that tests of other modules consume. Code that any
- * `main` source set needs lives in `main` and is consumed with a plain project dependency. A module whose only code is
- * test fixtures is a design error.
+ * code (ADR-0058).
  *
  * Two things trip it. The first is a finding in [productionConsumers]: the compile or runtime classpath of `main`
  * reaches a variant with a test-fixtures capability, whichever way the dependency was declared (the `testFixtures(...)`
@@ -127,6 +123,6 @@ abstract class TestFixturesCheck : DefaultTask() {
     }
 
     private companion object {
-        const val ADR_PATH = "docs/adr/0010-test-levels-as-jvm-test-suites.md"
+        const val ADR_PATH = "docs/adr/0058-test-fixtures-hold-only-test-helpers.md"
     }
 }
````

### Replacements in the workflow, the two scripts and the build script (governed)

````diff citations
diff --git a/.github/workflows/ci.yml b/.github/workflows/ci.yml
index bad32ced..8fd5dc61 100644
--- a/.github/workflows/ci.yml
+++ b/.github/workflows/ci.yml
@@ -6,7 +6,7 @@ name: CI
 # `paths` filter on purpose, so every job runs on every change and reports a result to `ci-success`. A job that can
 # prove its work is not needed decides that inside itself: `functional-test` skips its setup and Gradle steps on a pull
 # request that changes none of the inputs of the build-logic TestKit suite and still ends with `success`
-# (scripts/ci/functional-test-inputs.sh, docs/adr/0010-test-levels-as-jvm-test-suites.md).
+# (scripts/ci/functional-test-inputs.sh, docs/adr/0033-execution-of-the-build-logic-testkit-suite.md).
 #
 # Dependency downloads of the Gradle jobs (docs/adr/0016-ci-dependency-downloads.md). Pull-request runs of the
 # jobs that main does not run yet start with an empty cache (the `cache-read-only` comment below explains why a pull
@@ -93,7 +93,7 @@ jobs:
       # the licence gate fails instead of skipping it. The check does not run a second time.
       # `checkStaleSuppressions` is named for the same reason: no module registering it fails the build with
       # task-not-found instead of skipping the gate, and it runs once, because `check` already depends on it.
-      # `checkTestFixtures` is named for the same reason, so a build that lost the test-fixtures gate of ADR-0010
+      # `checkTestFixtures` is named for the same reason, so a build that lost the test-fixtures gate of ADR-0058
       # fails instead of skipping it, and it runs once.
       # The aggregated coverage verification (`:koverVerify` and `:checkCoverageTiers`, TEST-08) is excluded: it merges
       # every suite of every module and this job skips the integration suite, so it would measure an incomplete report.
@@ -124,7 +124,7 @@ jobs:
   # table and the HTML report behind. No external coverage service is involved: the table goes to the job summary and
   # the HTML report is kept as an artifact. The command service's suite re-runs on every job run, because the job
   # restores a build cache written from main, and a replayed pass of a suite that races a real Axon Server proves
-  # nothing. Every other task stays cacheable (ADR-0010).
+  # nothing. Every other task stays cacheable (ADR-0059).
   integration-test:
     name: Integration tests and coverage
     runs-on: ubuntu-latest
@@ -190,20 +190,19 @@ jobs:
 
   # The TestKit tests of build-logic, in their own job so that they run in parallel with `build` (D-20). The suite
   # runs in four balanced single-fork lanes through `functionalTestLanes`, its default fixtures loading build-logic from
-  # its jar (the reasons are in the two amendments of 2026-12-02 of docs/adr/0010-test-levels-as-jvm-test-suites.md);
+  # its jar (docs/adr/0033-execution-of-the-build-logic-testkit-suite.md records these decisions and those below);
   # while it ran serially it took about 14 minutes and was the longest job. Locally, `check` still runs it (D-19). The
   # job restores the fixtures' own dependency cache into a TestKit home of its own before the suite, saves it from main
-  # only, and keeps the XML results of every run that executes the suite as the `functional-test-results` artifact (the
-  # same amendment of ADR-0010). A run that fails, is cancelled or hangs past the step timeout leaves thread dumps of
-  # every JVM, the TestKit daemon logs and the binary test results as the `functional-test-diagnostics` artifact (the
-  # second amendment of 2026-12-02).
+  # only, and keeps the XML results of every run that executes the suite as the `functional-test-results` artifact. A
+  # run that fails, is cancelled or hangs past the step timeout leaves thread dumps of every JVM, the TestKit daemon logs
+  # and the binary test results as the `functional-test-diagnostics` artifact.
   # A pull request runs the suite only when its merge commit changes an input of it. The first step after the checkout
   # runs scripts/ci/functional-test-inputs.sh, and every step after that one carries
   # `if: steps.suite-inputs.outputs.skip != 'true'`, so the job still runs and ends with `success`. A job-level `if:`
   # would end the job as `skipped`, which `ci-success` counts as a failure (docs/adr/0001-workflow-permissions-and-
   # required-checks.md). Every push to main and every other event run the suite in full, and so does any step output
   # that is missing, because only a proven skip writes `skip=true`. The inputs and the reason for each are in the
-  # header of the script; docs/adr/0010-test-levels-as-jvm-test-suites.md records the decision.
+  # header of the script.
   functional-test:
     name: Functional tests (build-logic)
     runs-on: ubuntu-latest
diff --git a/build-logic/build.gradle.kts b/build-logic/build.gradle.kts
index 849a0980..33b89bd5 100644
--- a/build-logic/build.gradle.kts
+++ b/build-logic/build.gradle.kts
@@ -282,7 +282,7 @@ val pluginDependencies: FileCollection = sourceSets["main"].runtimeClasspath - s
 // snapshot jar, which only syncPluginUnderTest writes and before any functional-test task starts; the few fixtures that
 // include this directory as a build hold an exclusive lock across test JVMs; and the shared TestKit home is safe for
 // several processes. Four because a test JVM mostly waits on its fixture daemon; the measured numbers and memory are in
-// the ADR-0010 amendments of 2026-12-02. Gradle still marks the JVM Test Suite API @Incubating; it is the documented
+// ADR-0033, More Information. Gradle still marks the JVM Test Suite API @Incubating; it is the documented
 // way to declare test levels (TEST-11), and a Gradle upgrade that changes it fails this build in its Renovate pull
 // request.
 @Suppress("UnstableApiUsage")
@@ -350,13 +350,13 @@ tasks
         // so Gradle infers that the sync runs before these tasks.
         jvmArgumentProviders += PluginClasspath(files(files(syncPluginUnderTest).asFileTree, pluginDependencies))
         // Every fixture build reads the outer Gradle home's dependency cache read-only through GRADLE_RO_DEP_CACHE, so
-        // a fresh TestKit home does not download what the outer build already has. ADR-0010 records the trade-off
+        // a fresh TestKit home does not download what the outer build already has. ADR-0033 records the trade-off
         // against Gradle's guidance on live caches.
         systemProperty("outerGradleCaches", gradle.gradleUserHomeDir.resolve("caches").absolutePath)
         // One TestKit home for every fixture of all these tasks. CI sets COURSES_TESTKIT_DIR and restores the
-        // `caches/modules-2` of that home, because on the runner the read-only cache above serves the fixtures nothing
-        // (the ADR-0010 amendments of 2026-12-02 say why). Elsewhere the lanes and `functionalTest` share the default
-        // home below, the directory in which TestKit kept its default home for the forks of the one task before.
+        // `caches/modules-2` of that home; ADR-0033, The dependency caches, says why it does so next to the read-only
+        // cache above. Elsewhere the lanes and `functionalTest` share the default home below, the directory in which
+        // TestKit kept its default home for the forks of the one task before.
         jvmArgumentProviders +=
             TestKitHome(
                 providers
@@ -393,7 +393,7 @@ tasks
 // runner; four single-fork lanes therefore run together there, each with the classes listed for it. The lists come
 // from the normalised per-class times of those CI runs, assigned longest first. Lane 4 runs every class the lists do
 // not name, so a new or renamed class still runs. Rebalance the lists when the `functional-test-results` windows show
-// one lane ending far after the others (ADR-0010).
+// one lane ending far after the others (ADR-0033).
 val functionalTestLaneClasses: List<List<String>> =
     listOf(
         listOf(
diff --git a/scripts/ci/dump-java-processes.sh b/scripts/ci/dump-java-processes.sh
index fbbfe1b2..5531cd2f 100755
--- a/scripts/ci/dump-java-processes.sh
+++ b/scripts/ci/dump-java-processes.sh
@@ -9,7 +9,7 @@
 # Why. CI run 282 hung for more than 29 minutes until the job timeout ended it, and left nothing that showed where:
 # Gradle writes the XML results only when a Test task ends, and the post-job cleanup killed the test workers and the
 # fixture daemons without a trace. A thread dump of every live JVM while the hang lasts shows which test waits on what;
-# docs/adr/0010-test-levels-as-jvm-test-suites.md (second amendment of 2026-12-02) records the decision.
+# docs/adr/0033-execution-of-the-build-logic-testkit-suite.md (The hang diagnostics) records the decision.
 #
 # What it never does: print the content of a dump or a log (standard output gets only fixed progress lines), ask a JVM
 # for its system properties or environment, copy a heap dump (`*.hprof`), let a failing or hanging jcmd call end the
diff --git a/scripts/ci/functional-test-inputs.sh b/scripts/ci/functional-test-inputs.sh
index 9ad54690..8501e00d 100755
--- a/scripts/ci/functional-test-inputs.sh
+++ b/scripts/ci/functional-test-inputs.sh
@@ -8,7 +8,7 @@
 # minutes in four lanes, while most pull requests (documentation, upstream records, domain code) change nothing it
 # reads. The job still has to end with `success`: the required `ci-success` context counts a job that was skipped as a
 # whole as a failure (docs/adr/0001-workflow-permissions-and-required-checks.md), so the skip happens step by step
-# inside a job that always runs. docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md records the decision,
+# inside a job that always runs. docs/adr/0033-execution-of-the-build-logic-testkit-suite.md records the decision,
 # the parallel suite and the mise comparison.
 #
 # The base. For a `pull_request` event actions/checkout checks out a merge commit of the pull request into its base
````

### Patch of the settings of the TestKit suite

````diff settings
diff --git a/build-logic/src/functionalTest/resources/junit-platform.properties b/build-logic/src/functionalTest/resources/junit-platform.properties
index 0e02fd40..ca6ee2eb 100644
--- a/build-logic/src/functionalTest/resources/junit-platform.properties
+++ b/build-logic/src/functionalTest/resources/junit-platform.properties
@@ -1,6 +1,6 @@
 # SPDX-License-Identifier: MIT
-# JUnit Platform settings of the build-logic TestKit suite (docs/adr/0010-test-levels-as-jvm-test-suites.md, second
-# amendment of 2026-12-02).
+# JUnit Platform settings of the build-logic TestKit suite
+# (docs/adr/0033-execution-of-the-build-logic-testkit-suite.md, The hang diagnostics).
 
 # A test that runs longer than this fails with a timeout that names it, so a hung fixture build ends the run instead of
 # the CI step timeout. The largest single test seen took 152.6 s in six CI runs on the slowest runner and 161 s locally
````

### Patch of the map and of PROJECT.md

````diff map
diff --git a/.planning/PROJECT.md b/.planning/PROJECT.md
index cd588910..db279250 100644
--- a/.planning/PROJECT.md
+++ b/.planning/PROJECT.md
@@ -130,7 +130,7 @@ Show convincingly — in working, tested, documented code — how DCB enforces b
 | Frontend and docs site as Gradle subprojects (INFRA-08) | Explicit build graph and one `./gradlew build` for the whole system | — Pending |
 | Cloud Native Buildpacks (Paketo) for all images (CICD-02, ADR-0008) | One consistent image approach; built-in SBOM, base-image rebase, JVM memory tuning | — Pending (pnpm support in the Paketo Node.js buildpack moved to the Phase 2 spikes) |
 | JUnit 6 runner + Kotest Assertions/Property (TEST-14) | Native Spring Boot 4, Testcontainers and Gradle Test Suites support; suspend tests in JUnit 6; idiomatic Kotlin assertions and property testing | ✓ Phase 1: JUnit 6.0.3 with Kotest assertions 6.2.7 runs on Kotlin 2.4.21 in the convention sample |
-| Gradle JVM Test Suites + Java Test Fixtures | Clean separation of test levels; shared fixtures without duplication | ✓ Phase 2 (TEST-11, TEST-12, ADR-0010): the `test`, `componentTest` and `integrationTest` suites of `courses.test-suites`, shared helpers in `testFixtures` guarded by `checkTestFixtures` |
+| Gradle JVM Test Suites + Java Test Fixtures | Clean separation of test levels; shared fixtures without duplication | ✓ Phase 2 (TEST-11, TEST-12, ADR-0010): the `test`, `componentTest` and `integrationTest` suites of `courses.test-suites`, shared helpers in `testFixtures` guarded by `checkTestFixtures` (ADR-0058) |
 | FSD for frontend, enforced by Steiger | Explicit frontend architecture, symmetric to backend architecture tests | — Pending |
 | Auto-format and style-check all produced artifacts | Consistent reference-quality code regardless of author (human or AI) | ✓ Phase 1 for every current artifact type (Kotlin, KTS, JSON, YAML, Markdown, TOML, shell, text); TS/TSX join with the frontend |
 | ktfmt instead of ktlint, with KDoc checked by detekt and Dokka (TEST-10) | ktlint does not format KDoc; KDoc quality is part of reference quality | ✓ Phase 1: ktfmt via Spotless, strict detekt with no baseline, Dokka `failOnWarning`, all proven by TestKit tests |
diff --git a/.planning/codebase/ARCHITECTURE.md b/.planning/codebase/ARCHITECTURE.md
index d3904aba..e3a709b9 100644
--- a/.planning/codebase/ARCHITECTURE.md
+++ b/.planning/codebase/ARCHITECTURE.md
@@ -258,7 +258,7 @@ class CourseCreationDecision @ForcedEntityCreator constructor(@InjectEntityId pr
 - **No `RetryScheduler` component (ADR-0024):** The enhancer registers none (`retry/ConflictRetry.kt:32`).
 - **A `DecisionRecorder` is mandatory:** `RecorderGuard` resolves it at `Phase.EXTERNAL_CONNECTIONS`, so a missing recorder stops startup.
 - **New state-changing commands must be added to `STATE_CHANGING_COMMANDS`** (`idempotency/StateChangingCommands.kt`). `StateChangingCommandsTest` fails when one is missing.
-- **Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0010), checked by `checkTestFixtures` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`).
+- **Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0058), checked by `checkTestFixtures` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`).
 - **Architecture rules fail the build:** Konsist suites in `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/` (`SliceArchitectureTest`, `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`, `EventTagValueArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `IdentifierArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `CatalogueArchitectureTest`, `EventModelPageArchitectureTest`, `BackendScopeSanityArchitectureTest`) and repository rules in `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/` (no compiler or detekt suppressions, `@Suppress` reasons, no container image literals, test naming, no backticked production function names, scope sanity, `PackageCycleArchitectureTest` for package rings).
 
 ## Anti-Patterns
@@ -296,8 +296,8 @@ class CourseCreationDecision @ForcedEntityCreator constructor(@InjectEntityId pr
 ### Production code in testFixtures
 
 **What happens:** A class in `src/testFixtures` is used from a `main` source set or another production configuration.
-**Why it's wrong:** It breaks the test-fixtures rule of ADR-0010, and `checkTestFixtures` fails the build.
-**Do this instead:** Follow ADR-0010; `checkTestFixtures` names the offending classpath and edge.
+**Why it's wrong:** It breaks the test-fixtures rule of ADR-0058, and `checkTestFixtures` fails the build.
+**Do this instead:** Follow ADR-0058; `checkTestFixtures` names the offending classpath and edge.
 
 ## Error Handling
 
diff --git a/.planning/codebase/CONCERNS.md b/.planning/codebase/CONCERNS.md
index 420660ab..70f1fc2f 100644
--- a/.planning/codebase/CONCERNS.md
+++ b/.planning/codebase/CONCERNS.md
@@ -50,12 +50,12 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
 - Issue: The TestKit lanes are balanced by a hard-coded list of class names, which was derived from CI runs 271 to 281.
 - Files: `build-logic/build.gradle.kts:396-458` (`functionalTestLaneClasses`, `functionalTestLaneTasks`)
 - Impact: Lane 4 runs every unlisted class, so no test is skipped. The balance still drifts silently, because every new class lands in lane 4. A renamed or deleted class leaves a dead entry: the `check(...)` at line 429 rejects only duplicates, and nothing flags a listed name that matches no class.
-- Fix approach: Add a check that every listed name resolves to a compiled class in the `functionalTest` output. Rebalance when the windows in the `functional-test-results` artifact diverge (ADR-0010).
+- Fix approach: Add a check that every listed name resolves to a compiled class in the `functionalTest` output. Rebalance when the windows in the `functional-test-results` artifact diverge (ADR-0033).
 
 **Empty `contracts-queries` module:**
 - Issue: `backend/contracts/queries` holds only `build.gradle.kts` and has no `src/`. `settings.gradle.kts:23,38` still includes it.
 - Files: `backend/contracts/queries/build.gradle.kts`, `settings.gradle.kts`
-- Impact: Every Kotlin-module task runs for a module with no code. That covers detekt, Dokka, `checkTestFixtures` and `checkStaleSuppressions*`. `checkTestFixtures` fails the module if it gains `testFixtures` before `main` (ADR-0010).
+- Impact: Every Kotlin-module task runs for a module with no code. That covers detekt, Dokka, `checkTestFixtures` and `checkStaleSuppressions*`. `checkTestFixtures` fails the module if it gains `testFixtures` before `main` (ADR-0058).
 - Fix approach: Put the first query contract into it in Phase 4. That code goes in `src/main`.
 
 **Formatter artefacts in showcase code:**
diff --git a/.planning/codebase/CONVENTIONS.md b/.planning/codebase/CONVENTIONS.md
index 22449df5..2e28f968 100644
--- a/.planning/codebase/CONVENTIONS.md
+++ b/.planning/codebase/CONVENTIONS.md
@@ -387,7 +387,7 @@ registries. Services expose nothing to other modules. Mark helpers that other fi
 (`FullJitterRetryPolicy.kt`, `IgnorableCodePoints.kt`, `ConflictRetryExecutor`), and keep everything else `private`.
 `:contracts-queries` exists in `settings.gradle.kts` but holds no sources yet.
 
-**Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0010, `checkTestFixtures` in
+**Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0058, `checkTestFixtures` in
 `courses.test-suites.gradle.kts`). Shared container environments therefore live in `main` of `:test-support`
 (`backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/`).
 
diff --git a/.planning/codebase/STRUCTURE.md b/.planning/codebase/STRUCTURE.md
index 2483a0a1..dcf375fa 100644
--- a/.planning/codebase/STRUCTURE.md
+++ b/.planning/codebase/STRUCTURE.md
@@ -110,7 +110,7 @@ Planned top-level and backend directories that do not exist yet (ADR-0009, `sett
 
 **`build-logic`:**
 - Purpose: Convention plugins and the task classes of every repository check.
-- Contains: Precompiled script plugins in `build-logic/src/main/kotlin/` (`courses.kotlin-jvm`, `courses.detekt`, `courses.test-suites`, `courses.architecture-tests`, `courses.coverage`, `courses.governance`, `courses.licences`, `courses.formatting`, `courses.diagrams`, `courses.compose-versions`, `courses.settings`); task classes in `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/`, one package per concern: `architecturetests/` (the Kotlin scripts that the test JVM of the architecture rules gets), `buildscripts/` (the lint of the Gradle build scripts), `coverage/` (the coverage policy, the reader and the measurement of the Kover report, and their two tasks), `daemonjvm/` (the daemon JVM criteria against `.java-version`), `detekt/` (the detekt gates), `diagrams/` (the Mermaid diagrams), `documents/` (the checks of the repository's Markdown documents, their readers and the generator of the upstream index), `formatting/` (the guards of the formatter toolchain that Spotless runs), `generatedfiles/` (the check that a committed generated file is fresh), `governance/` (agent change control: governed paths, ask rules, hooks, GSD config policy), `images/` (the container images of the version catalog), `licences/` (the dependency licence policy and the `NOTICE` file), `qodana/` (the Qodana profile policy) and `testfixtures/` (the content rule of test fixtures, ADR-0010); the root package holds only the shared helpers `ExcludedDirectories.kt`, `ExecutableOnPath.kt`, `InputFiles.kt`, `JavaVersionFile.kt`, `MajorVersion.kt`, `ProblemReport.kt` and `SecureXml.kt`; TestKit suite in `build-logic/src/functionalTest/` (shared `GradleFixture.kt`).
+- Contains: Precompiled script plugins in `build-logic/src/main/kotlin/` (`courses.kotlin-jvm`, `courses.detekt`, `courses.test-suites`, `courses.architecture-tests`, `courses.coverage`, `courses.governance`, `courses.licences`, `courses.formatting`, `courses.diagrams`, `courses.compose-versions`, `courses.settings`); task classes in `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/`, one package per concern: `architecturetests/` (the Kotlin scripts that the test JVM of the architecture rules gets), `buildscripts/` (the lint of the Gradle build scripts), `coverage/` (the coverage policy, the reader and the measurement of the Kover report, and their two tasks), `daemonjvm/` (the daemon JVM criteria against `.java-version`), `detekt/` (the detekt gates), `diagrams/` (the Mermaid diagrams), `documents/` (the checks of the repository's Markdown documents, their readers and the generator of the upstream index), `formatting/` (the guards of the formatter toolchain that Spotless runs), `generatedfiles/` (the check that a committed generated file is fresh), `governance/` (agent change control: governed paths, ask rules, hooks, GSD config policy), `images/` (the container images of the version catalog), `licences/` (the dependency licence policy and the `NOTICE` file), `qodana/` (the Qodana profile policy) and `testfixtures/` (the content rule of test fixtures, ADR-0058); the root package holds only the shared helpers `ExcludedDirectories.kt`, `ExecutableOnPath.kt`, `InputFiles.kt`, `JavaVersionFile.kt`, `MajorVersion.kt`, `ProblemReport.kt` and `SecureXml.kt`; TestKit suite in `build-logic/src/functionalTest/` (shared `GradleFixture.kt`).
 - Key files: `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`, `build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts`, `build-logic/src/main/kotlin/courses.detekt.gradle.kts`, `build-logic/src/main/kotlin/courses.governance.gradle.kts`, `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`, `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt`
 
 **`docs/`:**
@@ -204,7 +204,7 @@ Planned top-level and backend directories that do not exist yet (ADR-0009, `sett
 **New service (query, automation, BFF):**
 - Directory: `backend/<service-name>/` (`query-service`, `automation-service`, `bff`), named like its compose service and image.
 - Registration: add `":<service-name>"` to `include(...)` and `project(":<service-name>").projectDir = file("backend/<service-name>")` in `settings.gradle.kts`. Add `kover(project(":<service-name>"))` in the root `build.gradle.kts`.
-- Build script: `plugins { id("courses.test-suites") }`, plus `java-test-fixtures` only if other modules' tests need its helpers (ADR-0010).
+- Build script: `plugins { id("courses.test-suites") }`, plus `java-test-fixtures` only if other modules' tests need its helpers (ADR-0058).
 - Contracts: the query service depends on `:contracts-events` and `:contracts-queries`; the BFF on `:contracts-commands` and `:contracts-queries`, never on events (ADR-0009 D-02).
 - Queries: `backend/contracts/queries/src/main/kotlin/io/github/aanbrn/courses/contracts/queries/`
 - Database: `compose/postgres/init/01-service-databases.sh` already creates `query_service` and `automation_service`; `PostgresEnvironment` in `backend/test-support` serves component tests.
@@ -226,8 +226,8 @@ Planned top-level and backend directories that do not exist yet (ADR-0009, `sett
 - `docs/adr/NNNN-kebab-title.md` from `docs/templates/adr.md` (`checkAdrs`)
 
 **Utilities:**
-- Code that any `main` source set needs: `main` of the owning module (ADR-0010; shared message types in `:contracts-kernel`).
-- Test helpers that other modules' tests consume: `src/testFixtures/kotlin/.../fixtures/` of the owning module (`checkTestFixtures`, ADR-0010).
+- Code that any `main` source set needs: `main` of the owning module (ADR-0058; shared message types in `:contracts-kernel`).
+- Test helpers that other modules' tests consume: `src/testFixtures/kotlin/.../fixtures/` of the owning module (`checkTestFixtures`, ADR-0058).
 - Infrastructure test environments (containers): `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/`
 - Build checks and conventions: `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/` with a FunctionalTest in `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/`.
 
diff --git a/.planning/codebase/TESTING.md b/.planning/codebase/TESTING.md
index db59170a..c90dd5ed 100644
--- a/.planning/codebase/TESTING.md
+++ b/.planning/codebase/TESTING.md
@@ -465,7 +465,7 @@ val ids = inParallel(THREADS) { List(ROUNDS / THREADS) { CourseId.random() } }.f
 - Declare another module's types that the public signatures of a fixture use with `testFixturesApi`, otherwise the
   consuming suites do not compile (`backend/command-service/build.gradle.kts` exposes `axon-eventsourcing`,
   `:contracts-events` and `axon-test` this way).
-- What test fixtures may hold: the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0010,
+- What test fixtures may hold: the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0058,
   `checkTestFixtures`). Document fixtures with full KDoc: detekt does not exempt `testFixtures`.
 - Shared container environments live in `main` of `:test-support`, one lazy container per JVM:
   `AxonServerEnvironment.address` (DCB context, dev mode, reuse opt-in locally) and `PostgresEnvironment`
@@ -531,7 +531,8 @@ mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain
   through the Spring application. Covers conditional appends, registration, the capacity and per-student races, narrow
   boundaries, overload, idempotency, decision capture and records, and Axon Server serialization
   (`backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/`). CI runs
-  `:command-service:integrationTest` with `--rerun`, so a cached pass never stands in for a race.
+  `:command-service:integrationTest` with `--rerun`, so a cached pass never stands in for a race
+  (ADR-0059).
 
 **Architecture Tests:**
 - Konsist rules over the whole repository's Kotlin sources, scripts, golden files, Event Modeling pages, catalogues and
````

### Patch of the two pending todos

````diff todos
diff --git a/.planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md b/.planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
index 696625da..ed67de6d 100644
--- a/.planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
+++ b/.planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
@@ -5,7 +5,7 @@ area: ci
 severity: minor
 files:
   - .github/workflows/ci.yml (functional-test job, steps testkit-deps, "Delete the lock files of the TestKit dependency cache", "Save the TestKit dependency cache")
-  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
+  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
   - .planning/debug/testkit-429-after-dep-update.md
 ---
 
diff --git a/.planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md b/.planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
index 62190add..e7b0d97e 100644
--- a/.planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
+++ b/.planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
@@ -5,7 +5,7 @@ area: docs
 severity: minor
 files:
   - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
-  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
+  - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
   - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
   - docs/adr/0053-bounded-pull-of-the-qodana-image.md
 ---
````

### Patch of the work plan

````diff unit-f6
diff --git a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
index d0f31645..80ad5526 100644
--- a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
+++ b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
@@ -445,11 +445,13 @@ New ADR tied to UP-0004/UP-0005. Depends on F3 (ADR numbers). Size M. ~0.6M.
 New ADR, citations in `ci.yml`, `scripts/ci/wait-for-dependency-snapshots.sh` header, map documents **[map]**. Depends
 on D4 (poll helper), F4. Size M. Label (ci.yml, scripts/ci). ~0.6M.
 
-**F6. Quick (2 todos, both write ADR-0033): ADR-0010 amendments and ADR-0033 scope**
+**F6. Quick (2 todos, both write ADR-0033): ADR-0010 amendments and ADR-0033 scope** — done on 2026-12-30: quick task
+261230-ctg
 
 - Todos: "Retitle or split ADR-0033 to the scope it decides", "Move the two amendments of ADR-0010 to their owners".
-- Files: ADR-0033 (retitle, file rename, gains the `--rerun` amendment), ADR-0010, a new ADR for the test-fixtures
-  content rule, `.claude/CLAUDE.md` Build Rules citation, the KDoc of `TestFixturesCheck`, citations of ADR-0033.
+- Files: ADR-0033 (retitle, file rename), ADR-0010, a new ADR for the test-fixtures content rule (ADR-0058) and one for
+  the `--rerun` amendment (ADR-0059, because ADR-0033 decides another suite), `.claude/CLAUDE.md` Build Rules citation,
+  the KDoc of `TestFixturesCheck`, citations of ADR-0033.
 - Depends on E9 (where `checkTestFixtures` now lives), F5. Size 2×M. Label (buildlogic/testfixtures). Qodana. ~0.8M.
 
 **F7. Quick (4 todos, all edit README or the same docs/tooling.md sections)** — done on 2026-12-30: quick task
````

### Outcome of the todo on ADR-0010

````markdown outcome-0010
## Outcome

Closed in quick task 261230-ctg on 2026-12-30.

- The content rule of test fixtures is ADR-0058, and the failure message of `checkTestFixtures` names it.
- The re-run of the command service's integration suite in CI is ADR-0059 and not a part of ADR-0033, which this todo
  proposed. ADR-0033 decides the TestKit suite of `build-logic` alone, and this rule concerns another suite for another
  reason.
- ADR-0010 describes the three CI jobs by what they run and leave out, and `ci.yml` holds the commands.
- Eleven mentions of ADR-0010 in `ci.yml`, a script, the build script of `build-logic`, its test settings and the map
  meant decisions that ADR-0033 holds since 2026-12-16. They cite ADR-0033 now.
- No decision changed.
````

### Outcome of the todo on ADR-0033

````markdown outcome-0033
## Outcome

Closed in quick task 261230-ctg on 2026-12-30.

- ADR-0033 is "Execution of the build-logic TestKit suite, locally and on CI", and its first section says which parts
  hold for every run and which on CI only. The file is `0033-execution-of-the-build-logic-testkit-suite.md`. Records of
  finished work keep the old name.
- The fixture loading stays in ADR-0033. It was decided so that the fixtures can run at the same time, and the lanes
  rest on it, so it has no reason to change of its own.
- The `--rerun` amendment of ADR-0010 did not move here. It is ADR-0059.
- No decision changed.
````

### Comparison of the old records with the new ones

````python check-fidelity
# fidelity: start
import re, subprocess, sys

ADR = "docs/adr/"
OLD = ["0010-test-levels-as-jvm-test-suites.md", "0033-ci-execution-of-the-build-logic-testkit-suite.md"]
NEW = {
    "0010": "0010-test-levels-as-jvm-test-suites.md",
    "0033": "0033-execution-of-the-build-logic-testkit-suite.md",
    "0058": "0058-test-fixtures-hold-only-test-helpers.md",
    "0059": "0059-ci-re-runs-the-command-service-integration-suite.md",
}
CHANGED = [
    "A Konsist rule over the `*.gradle.kts` scripts instead of",
    "The Gradle build cache keeps unchanged integration tests from re-running,",
    "**Parallel CI jobs (D-20).** `build` runs",
    "Helpers for a module's own types live in that module's",
    "ID fixtures and `Arb` generators in the kernel,",
    "Amendment of 2026-11-28 (author decision):",
    "The `integration-test` and `compose-smoke` jobs now name",
    "The gate side of the change is in",
    "Amendment of 2026-12-05 (author decision of 2026-12-05,",
    "The cause was the first plan of quick task 261205-dbi,",
    "The build now does.",
    "`TestFixturesCheckFunctionalTest` proves that",
    "### A Konsist rule over the Gradle scripts for",
    "The amendment of 2026-11-28 (author decision, recorded by",
    "The amendment of 2026-12-05 (quick task 261205-k9d) adds",
    "The decisions of the amendment of 2026-12-01 and of both",
    "CI execution of the build-logic TestKit suite",
    "A contributor who opens a pull request sees the",
    "The job runs the TestKit suite of `build-logic`: throwaway",
    "[ADR-0010](0010-test-levels-as-jvm-test-suites.md) decides that the suite has its own CI job",
    "This ADR decides how the job runs it.",
    "Those decisions change for CI-runtime and runner reasons",
    "Together they are the one answer to",
    "When the suite runs, the job starts it through",
    "`scripts/ci/retry-on-rate-limit.sh ./gradlew",
    "The watchdog fires at 18 minutes (`--after 1080`),",
    "The watchdog is `scripts/ci/dump-java-processes.sh --after 1080`,",
]

def git(*args):
    return subprocess.run(["git", *args], capture_output=True, text=True, check=True).stdout

def body(text):
    return text.split("---\n", 2)[2]

def flat(text):
    return re.sub(r"\s+", " ", text).strip()

def sentences(text):
    found = []
    for block in re.split(r"\n\s*\n|\n(?=\s*(?:- |\d+\. |\|))", text):
        found += re.split(r"(?<=[.:?]) (?=[A-Z`\[*])", re.sub(r"^(?:- |\d+\. )", "", flat(block)))
    return [s for s in dict.fromkeys(found) if s]

base = git("merge-base", "HEAD", sys.argv[1] if len(sys.argv) > 1 else "origin/main").strip()
old = [body(git("show", f"{base}:{ADR}{name}")) for name in OLD]
new = {number: flat(body(open(ADR + name, encoding="utf-8").read())) for number, name in NEW.items()}
rest, wrong = list(CHANGED), []
for text in old:
    for sentence in sentences(text):
        copies = sum(record.count(sentence) for record in new.values())
        listed = next((start for start in rest if sentence.startswith(start)), None)
        if listed:
            rest.remove(listed)
            if copies:
                wrong.append("listed as changed, but the old wording still stands: " + sentence)
        elif not copies:
            wrong.append("lost or changed: " + sentence)
        elif copies > sum(flat(each).count(sentence) for each in old) and not sentence.startswith("#"):
            wrong.append("stands twice: " + sentence)
wrong += ["listed as changed, but not in the old text: " + start for start in rest]
for problem in wrong:
    print(problem, file=sys.stderr)
print("fidelity: failed" if wrong else "fidelity: ok")
sys.exit(1 if wrong else 0)
# fidelity: end
````

### Search for copied commands

````python check-copies
# copies: start
import glob, re, sys

def flat(text):
    return re.sub(r"\s+", " ", text)

lines = open(".github/workflows/ci.yml", encoding="utf-8").read().splitlines()
workflow = flat("\n".join(line for line in lines if not line.lstrip().startswith("#")))
starts = sorted(set(re.findall(r"\./gradlew \S+ \S+", workflow)) | set(re.findall(r"dump-java-processes\.sh --after \d+", workflow)))
found = [f"{path}: {start}" for path in sorted(glob.glob("docs/adr/*.md")) for start in starts if start in flat(open(path, encoding="utf-8").read())]
print("\n".join(found) or f"copies: none of {len(starts)} commands")
sys.exit(1 if found or not starts else 0)
# copies: end
````

</texts>

<tasks>

<task type="tracer">
  <name>Task 1: Each decision has its record, and the check on test fixtures leads to its own</name>
  <files>docs/adr/0010-test-levels-as-jvm-test-suites.md, docs/adr/0033-execution-of-the-build-logic-testkit-suite.md, docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md, docs/adr/0058-test-fixtures-hold-only-test-helpers.md, docs/adr/0059-ci-re-runs-the-command-service-integration-suite.md, docs/tooling.md, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt, build-logic/src/main/kotlin/courses.test-suites.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt</files>
  <read_first>docs/adr/0010-test-levels-as-jvm-test-suites.md in full; docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md, the lines 1 to 160 and 314 to 345; docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md, the sections What the test gate covers and The integration suite of the command service; TestFixturesCheck.kt</read_first>
  <precondition>The branch contains a22f1b52, no record numbered 0058 or higher exists in docs/adr, and the blocks records and rule-test pass `git apply --check`.</precondition>
  <action>
    This slice takes the rule on test fixtures from its old place through its new record to the message that a developer
    reads when a build fails, and moves the texts that stand in the same records along with it.

    Start with the test. Apply the block rule-test with `git apply -` and run the functional test of the check:
    `mise x -- ./gradlew :build-logic:functionalTest --tests '*TestFixturesCheckFunctionalTest' --console=plain`. It
    must fail in the test on fixtures without main code, because the message still names ADR-0010. Then make the four
    replacements of the block rule with the Edit tool, because both files are governed. When a prompt is declined, stop
    and report.

    Create ADR-0058 and ADR-0059 from their blocks, and apply the block records with `git apply -`. It renames the file
    of ADR-0033. Stage the old and the new path together, so that git records a rename. When a patch is refused, stop
    and report instead of editing by hand.

    Read the four records once from start to end. Every "that", "both", "above" and "the change" must have its referent
    in the same record.

    Run the verify commands on the content you commit, then commit as
    `docs(adr): give the test fixtures rule and the CI re-run records of their own and retitle ADR-0033`, with the
    trailer that the attribution reminder of your own session gives.
  </action>
  <verify>
    <automated>PLAN=.planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-PLAN.md; check=$(sed -n '/^# fidelity: start$/,/^# fidelity: end$/p' "$PLAN") && test -n "$check" && python3 -I -c "$check"</automated>
    <automated>PLAN=.planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-PLAN.md; check=$(sed -n '/^# copies: start$/,/^# copies: end$/p' "$PLAN") && test -n "$check" && python3 -I -c "$check" # copied commands in the records [HEAD=4 EXPECT==0]</automated>
    <automated>PLAN=.planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-PLAN.md; block() { awk -v name="$1" '/^````$/{p=0} p; /^````/ && $2==name{p=1}' "$PLAN"; }; block adr-0058 | diff - docs/adr/0058-test-fixtures-hold-only-test-helpers.md && block adr-0059 | diff - docs/adr/0059-ci-re-runs-the-command-service-integration-suite.md && for name in records rule-test rule; do block "$name" | git apply -R --check - || exit 1; done # the texts are as the plan writes them</automated>
    <automated>record=$(sed -n 's/.*ADR_PATH = "\(.*\)"$/\1/p' build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt) && test -f "$record" && grep -q '^# ADR-0058: Test fixtures' "$record" # the message leads to the record of the rule</automated>
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests '*TestFixturesCheckFunctionalTest' checkAdrs checkUpstreamRecords checkTestFixtures spotlessCheck --console=plain</automated>
    <automated>mise x -- scripts/lint.sh editorconfig typos vale link-cycles link-anchors</automated>
  </verify>
  <done>ADR-0033 has the title and the file name of what it decides. ADR-0010 holds no rule on test fixtures and none on
  the re-run. The comparison finds no lost and no doubled sentence, and no record copies a command. A build that breaks
  the rule on test fixtures names ADR-0058.</done>
</task>

<task type="auto">
  <name>Task 2: The workflow, the scripts and the build script cite the record that holds the decision</name>
  <files>.github/workflows/ci.yml, scripts/ci/functional-test-inputs.sh, scripts/ci/dump-java-processes.sh, build-logic/build.gradle.kts, build-logic/src/functionalTest/resources/junit-platform.properties</files>
  <read_first>The section Citations of this plan; .github/workflows/ci.yml, the header and the comments above the jobs integration-test and functional-test; build-logic/build.gradle.kts, the lines 279 to 287 and 349 to 396</read_first>
  <action>
    Make the replacements of the block citations with the Edit tool, because the four files are governed. Each changes a
    comment and nothing else. When a prompt is declined, stop and report. Apply the block settings with `git apply -`.

    Read each changed comment next to the section of the record it names.

    Run the verify commands on the content you commit, the check of `build-logic` with a timeout of 1800000 ms, then
    commit as `docs(ci): cite ADR-0033 and ADR-0059 for the decisions they hold`, with the same trailer.
  </action>
  <verify>
    <automated>bash -c 'base=$(git merge-base HEAD origin/main) || exit 1; for f in .github/workflows/ci.yml scripts/ci/functional-test-inputs.sh scripts/ci/dump-java-processes.sh build-logic/build.gradle.kts build-logic/src/functionalTest/resources/junit-platform.properties; do old=$(git show "$base:$f") || exit 1; diff <(grep -vE "^ *(#|//)" <<<"$old") <(grep -vE "^ *(#|//)" "$f") || exit 1; done' # a guard that holds at HEAD too: only comment lines change, so everything runs as before</automated>
    <automated>PLAN=.planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-PLAN.md; for block in citations settings; do awk -v name="$block" '/^````$/{p=0} p; /^````/ && $2==name{p=1}' "$PLAN" | git apply -R --check - || exit 1; done</automated>
    <automated>mise x -- bash scripts/ci/test-functional-test-inputs.sh</automated>
    <automated>mise x -- bash scripts/ci/test-dump-java-processes.sh</automated>
    <automated>mise x -- scripts/lint.sh actionlint zizmor shellcheck editorconfig typos vale</automated>
    <automated>mise x -- ./gradlew :build-logic:check spotlessCheck --console=plain</automated>
  </verify>
  <done>Who opens the job, a script or the build script and asks who decided it reaches the record that holds the
  decision. No line that is no comment changed, and the tests of both scripts and of `build-logic` pass.</done>
</task>

<task type="auto">
  <name>Task 3: The map and CLAUDE.md name the right record, the todos are closed, and every gate passes</name>
  <files>.planning/codebase/ARCHITECTURE.md, .planning/codebase/CONCERNS.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/STRUCTURE.md, .planning/codebase/TESTING.md, .planning/PROJECT.md, .claude/CLAUDE.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md, .planning/todos/pending/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md, .planning/todos/completed/2026-12-20-move-the-two-amendments-of-adr-0010-to-their-owners.md, .planning/todos/completed/2026-12-20-retitle-or-split-adr-0033-to-the-scope-it-decides.md</files>
  <read_first>Both pending todos of 2026-12-20 that this plan closes; unit F6 of the work plan note; .claude/CLAUDE.md, the section Build Rules</read_first>
  <action>
    Apply the blocks map, todos and unit-f6 with `git apply -`. When one is refused because another lane changed the
    file, make the same replacements with the Edit tool.

    In `.claude/CLAUDE.md`, section Build Rules, replace the end of the first rule with the Edit tool. The words
    "([ADR-0010](../docs/adr/0010-test-levels-as-jvm-test-suites.md), amendment of 2026-12-05)" become
    "([ADR-0058](../docs/adr/0058-test-fixtures-hold-only-test-helpers.md))". This section is written by hand. Then
    generate the other sections with
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`, run in
    the root of your checkout. In planning one more line changed, "Test fixtures" under the architectural constraints.
    When another line changes, find out why before you commit. Never edit a generated section by hand.

    Look for citations that arrived with main since a22f1b52: search the tracked files with `git grep -nE
    'ADR-00(10|33)|/00(10|33)-|\(00(10|33)-'` and compare the hits outside the planning history with the section
    Citations. Read every hit that the table does not list next to the part it means, and point it at the record that
    holds that part.

    Close both todos with the GSD verb from the root of the checkout: `node
    /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete` with the file
    name of the todo, once for each. The verb moves the file and writes `completed` and `status`; do neither by hand.
    Append the block outcome-0010 or outcome-0033 to the moved file after an empty line. When the verb wrote another date
    than 2026-12-30, use that date in the outcomes and in unit F6. The verb stages nothing, so stage the deleted and the
    new paths. Leave `.planning/STATE.md` alone.

    Commit as `docs(planning): name the new records in the map and close their todos`, with the same trailer.

    Run the verify commands on the clean committed tree, each with a timeout of 1800000 ms. The `build` needs a running
    Docker engine. Fix a finding at its cause, commit and repeat the command. Run Qodana last and once, because Kotlin
    and Gradle files changed. Push nothing: the orchestrator ships the branch.
  </action>
  <verify>
    <automated>bash -c 'paths=$(git grep -hoE "docs/adr/00[135][0-9]-[a-z0-9-]+\.md" -- . ":!.planning/quick" ":!.planning/quick-batches" ":!.planning/debug" ":!.planning/phases" ":!.planning/todos/completed") || exit 1; while read -r path; do test -f "$path" || { echo "no such record: $path"; exit 1; }; done <<<"$paths"' # every path of a record from 0010, 0030 and 0050 on in a live file exists; the lower and higher numbers are left out because tests use invented ones</automated>
    <automated>PLAN=.planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-PLAN.md; for block in map todos; do awk -v name="$block" '/^````$/{p=0} p; /^````/ && $2==name{p=1}' "$PLAN" | git apply -R --check - || exit 1; done</automated>
    <automated>bash -c 'for t in 2026-12-20-move-the-two-amendments-of-adr-0010-to-their-owners.md 2026-12-20-retitle-or-split-adr-0033-to-the-scope-it-decides.md; do grep -q "^status: completed$" ".planning/todos/completed/$t" && grep -q "^## Outcome$" ".planning/todos/completed/$t" && test ! -e ".planning/todos/pending/$t" || exit 1; done'</automated>
    <automated>grep -c '^\*\*F6\. .*— done on ' .planning/notes/2026-12-20-full-work-plan-to-phase-4.md # unit F6 marked done [HEAD=0 EXPECT==1]</automated>
    <automated>PLAN=.planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-PLAN.md; for name in fidelity copies; do check=$(sed -n "/^# $name: start\$/,/^# $name: end\$/p" "$PLAN") && test -n "$check" && python3 -I -c "$check" || exit 1; done</automated>
    <automated>mise x -- ./gradlew build :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh</automated>
    <automated>scripts/qodana.sh</automated>
  </verify>
  <done>Every live citation names the record that holds the cited part, those that came with main included. Both todos lie
  in completed with their outcome, unit F6 has the done mark in the form of the other units, and the build, the whole
  lint and Qodana pass on the committed tree.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request -> CI | The jobs of `ci.yml` and the two scripts work on what a pull request brings. This change edits their comments only, so the boundary stays as it is |
| repository -> agents | Agents follow the records, the map and `.claude/CLAUDE.md` as instructions |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261230-ctg-01 | Elevation of Privilege | An edit of the workflow, a script or the build script changes a permission, a condition or an input beside the comment | medium | mitigate | Task 2 compares every line of the five files that is no comment with the base and runs both shell tests, actionlint and zizmor. The Edit prompts and the `governance-approved` label add the review of the author |
| T-261230-ctg-02 | Repudiation | A reason, a cost or a revisit criterion of ADR-0010 or ADR-0033 gets lost, altered or doubled in the move | medium | mitigate | The comparison of Tasks 1 and 3 reads the old texts from git and names every such sentence that is not on the list of 27 |
| T-261230-ctg-03 | Tampering | The edit of the check weakens the gate on test fixtures | medium | mitigate | Only a comment, the KDoc, the task description and the path in the message change. The functional test proves all six forbidden dependencies, the empty `main` and the allowed configurations |
| T-261230-ctg-04 | Tampering | A generated section of `.claude/CLAUDE.md` differs from its source, so agents follow a text that nobody reviewed | low | mitigate | Only the generator writes the sections, and the lint step claude-md compares them in Task 3 |
| T-261230-ctg-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- The comparison finds every sentence of the two old records in exactly one of the four, or on the list of 27 (Tasks 1
  and 3).
- No record holds a command of `ci.yml` (Tasks 1 and 3).
- The functional test proves that the failure message names ADR-0058, and that the check works as before (Task 1).
- The workflow, the scripts and the build script differ from the base in comments only, and their tests pass (Task 2).
- Every path of the moved and the new records in a live file exists, and each citation was read next to its section (Tasks 2 and 3).
- The build, both architecture suites, the whole lint and Qodana pass on the committed tree (Task 3).
</verification>

<success_criteria>
- From the list of the ADRs a reader finds the test levels, the execution of the TestKit suite, the rule on test
  fixtures and the re-run in CI, each in one record.
- No decision, option, consequence, measurement or revisit criterion is lost, doubled or means something else.
- Every live citation leads to the record that holds the cited rule, and both todos are completed.
</success_criteria>

<output>
Create `.planning/quick/261230-ctg-give-adr-0033-and-the-amendments-of-adr-/261230-ctg-SUMMARY.md` when done. It has a
section "Old passage to new place" with all tables of that section of this plan, corrected where the work differed from
them, so that the record of the move does not depend on the plan. It also holds the table of the citations with the
result of reading each next to its section, the result of each verify command with the commit it ran on, the failing run
of the new assertion, and every deviation from this plan. The orchestrator commits it.
</output>
