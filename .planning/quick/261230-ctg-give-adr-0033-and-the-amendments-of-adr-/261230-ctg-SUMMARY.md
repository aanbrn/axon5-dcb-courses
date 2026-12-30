---
phase: quick-261230-ctg
plan: 01
subsystem: docs
tags: [adr, build-logic, testkit, test-fixtures, ci]

requires:
  - phase: quick-261229-knc
    provides: checkTestFixtures registered by courses.test-suites
provides:
  - ADR-0033 retitled and renamed to the execution of the TestKit suite, locally and on CI
  - ADR-0058 on the content of test fixtures
  - ADR-0059 on the re-run of the command service's integration suite in CI
affects: [F11 review of the reference appendices, F12 and later units that cite ADR-0033]

actuals:
  tokens: 20761
  tasks: 3
  commits: 3
  plan_head_before: 36479b807ce9a871bcd1e82bff50ed2aa77e4d88
  plan_head_after: d768ffde6ba91aad0b74476101e73a83140c766a

commits: 3
plan_head_before: 36479b807ce9a871bcd1e82bff50ed2aa77e4d88
plan_head_after: d768ffde6ba91aad0b74476101e73a83140c766a

tech-stack:
  added: []
  patterns:
    - "A record that decides a second thing for another reason gives it a record of its own, and the old sentences are compared with the new ones by script"

key-files:
  created:
    - docs/adr/0058-test-fixtures-hold-only-test-helpers.md
    - docs/adr/0059-ci-re-runs-the-command-service-integration-suite.md
  modified:
    - docs/adr/0010-test-levels-as-jvm-test-suites.md
    - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
    - docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
    - .github/workflows/ci.yml
    - .claude/CLAUDE.md

key-decisions:
  - "ADR-0033 is renamed to 0033-execution-of-the-build-logic-testkit-suite.md; records of finished work keep the old name"
  - "The rule on test fixtures is ADR-0058 and the re-run in CI is ADR-0059; no decision changed"

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "ADR-0010, ADR-0033, ADR-0058 and ADR-0059 each hold one decision, with no sentence of the old records lost or doubled"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "block check-fidelity of the plan: fidelity: ok"
        status: pass
      - kind: other
        ref: "block check-copies of the plan: copies: none of 5 commands"
        status: pass
      - kind: other
        ref: "./gradlew checkAdrs"
        status: pass
    human_judgment: false
  - id: D2
    description: "A module that breaks the rule on test fixtures fails with a message that names ADR-0058"
    verification:
      - kind: integration
        ref: "TestFixturesCheckFunctionalTest#test fixtures without any main code fail"
        status: pass
    human_judgment: false
  - id: D3
    description: "The workflow, the two scripts, the build script and the test settings cite the record of each decision and differ in comments only"
    verification:
      - kind: other
        ref: "comparison of the non-comment lines of the five files with a22f1b52"
        status: pass
      - kind: other
        ref: "bash scripts/ci/test-functional-test-inputs.sh"
        status: pass
      - kind: other
        ref: "bash scripts/ci/test-dump-java-processes.sh"
        status: pass
    human_judgment: false
  - id: D4
    description: "The map, PROJECT.md, CLAUDE.md and the pending todos name the right record, both todos are completed and unit F6 is done"
    verification:
      - kind: other
        ref: "every docs/adr/00[135]x path in a live file exists"
        status: pass
      - kind: other
        ref: "scripts/lint.sh, both halves"
        status: pass
    human_judgment: false
  - id: D5
    description: "The first sections of ADR-0033, ADR-0058 and ADR-0059 are clear to a reader"
    verification: []
    human_judgment: true
    rationale: "Only the author confirms that a text is clear; no check and no model decides it"

duration: 36min
completed: 2026-12-30
status: complete
---

# Quick task 261230-ctg: one decision per record for ADR-0033 and the amendments of ADR-0010

**ADR-0033 is now titled and named for what it decides (the TestKit suite, locally and on CI), the rule on test fixtures
is ADR-0058, the re-run in CI is ADR-0059, and every live citation names the record that holds the cited part.**

## Performance

- **Duration:** about 36 minutes
- **Started:** 2026-12-30T08:13:29Z
- **Completed:** 2026-12-30T08:49Z
- **Tasks:** 3 of 3
- **Files:** 26 changed (329 insertions, 166 deletions) before this summary

## Task Commits

1. **Task 1: each decision has its record, and the check leads to its own** - `6d5b88e3` (docs)
2. **Task 2: the workflow, the scripts and the build script cite the right record** - `9c255ba4` (docs)
3. **Task 3: the map and CLAUDE.md, the todos** - `d768ffde` (docs)

## Old passage to new place

Line numbers of ADR-0010 and ADR-0033 mean commit `a22f1b52`.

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

| Place | What it means | Record | Read next to its section |
|---|---|---|---|
| `ci.yml`, header, ADR-0010 | The skip of the TestKit suite | **ADR-0033** | Confirmed: Which runs execute the suite |
| `ci.yml`, job `build`, ADR-0010 | The gate `checkTestFixtures` | **ADR-0058** | Confirmed: The check, CI |
| `ci.yml`, job `integration-test`, ADR-0010 | The re-run, and what stays cacheable | **ADR-0059** | Confirmed: The jobs, What stays cacheable |
| `ci.yml`, job `functional-test`, ADR-0010 three times and "second amendment of 2026-12-02" once | Lanes, loading, cache, diagnostics, skip | **ADR-0033**, once for all | Confirmed: the lanes, loading, caches, diagnostics and skip sections |
| `ci.yml`, step on the cache, ADR-0033 | The dependency cache | ADR-0033 | Confirmed: The dependency caches |
| `scripts/ci/functional-test-inputs.sh`, ADR-0033 | The skip | ADR-0033, new path | Confirmed: Which runs execute the suite, new path |
| `scripts/ci/dump-java-processes.sh`, ADR-0010 | The hang diagnostics | **ADR-0033** | Confirmed: The hang diagnostics |
| `build-logic/build.gradle.kts`, ADR-0010 four times | Forks and memory, read-only cache, TestKit home, lanes | **ADR-0033** | Confirmed: More Information, The dependency caches, The lanes |
| `junit-platform.properties`, ADR-0010 | The time limit of a test | **ADR-0033** | Confirmed: The hang diagnostics |
| `courses.test-suites.gradle.kts` twice, `TestFixturesCheck.kt` twice with the failure message, its functional test, ADR-0010 | The rule on test fixtures | **ADR-0058** | Confirmed: The rule and The check; the functional test covers the message |
| ADR-0054, ADR-0010 twice | The re-run in CI; the CI jobs that a new suite joins | **ADR-0059** | Confirmed: The jobs, More Information |
| ADR-0054, ADR-0010 at "exclusion of the suite" and in More Information | The jobs; what ADR-0010 once recorded | ADR-0010 | Confirmed: the CI jobs bullet and More Information |
| ADR-0054, `docs/tooling.md`, links to ADR-0033 | The lanes, the measurements, the skip | ADR-0033, new path | Confirmed: the linked sections exist, anchors pass link-anchors |
| `.claude/CLAUDE.md`, Build Rules, ADR-0010 | The rule on test fixtures | **ADR-0058** | Confirmed: The rule |
| `ARCHITECTURE.md` three times and with it `.claude/CLAUDE.md`, `CONVENTIONS.md`, `STRUCTURE.md` four times, `TESTING.md` at the test fixtures, `CONCERNS.md` at the empty module, ADR-0010 | The rule on test fixtures | **ADR-0058** | Confirmed: The rule, The check |
| `CONCERNS.md` at the lanes, ADR-0010 | When to rebalance | **ADR-0033** | Confirmed: the revisit criteria of More Information |
| `TESTING.md`, "CI runs … with `--rerun`", no citation | The re-run in CI | **ADR-0059**, new | Confirmed: The jobs |
| `.planning/PROJECT.md`, Gradle JVM Test Suites, ADR-0010 | The suites; the guard `checkTestFixtures` | ADR-0010; **ADR-0058**, new | Confirmed: the suites; The check |
| Two pending todos on the TestKit cache and on the appendices, path of ADR-0033 | The file | ADR-0033, new path | Confirmed: both paths exist |
| `CONTRIBUTING.md`; `PROJECT.md`, suffix rule; `ROADMAP.md`, TEST-12; `STACK.md`; `TESTING.md`, suites, source sets, H2; `AxonServerEnvironment.kt`; `courses.coverage.gradle.kts`; `docs/tooling.md`, rejected skill | Levels, isolation, naming, H2, where helpers live | ADR-0010 | Confirmed: levels, isolation, naming, H2 and helpers are still in ADR-0010 |
| `PROJECT.md`, skip; `TESTING.md`, daemon arguments; `GradleFixture.kt`; `GradleFixtureDaemonJvmFunctionalTest.kt`; ADR-0040 | Skip, arguments of the fixture daemons, file listing | ADR-0033 | Confirmed: skip, daemon arguments in The hang diagnostics, file listing |

The left column has each citation as it was before this task. `git grep` after the change showed no hit outside the
planning history that needs another record. The hits that the table does not list are history (`STATE.md`,
`RETROSPECTIVE.md`, the audit note, the work plan), upstream records with the same numbers, a todo that names ADR-0033 among the
owners of rows of `PROJECT.md`, and links between the records themselves.

## Verification

Every Gradle call ran as `mise x -- ./gradlew ... --console=plain --no-watch-fs`, and `scripts/lint.sh` as
`mise x -- scripts/lint.sh ...`.

### The new assertion, seen failing

On `36479b80` with only the block rule-test applied:
`:build-logic:functionalTest --tests '*TestFixturesCheckFunctionalTest'` gave `3 tests completed, 1 failed` and
`BUILD FAILED`. The failing test was `test fixtures without any main code fail()`, an `AssertionFailedError` at
`TestFixturesCheckFunctionalTest.kt:105`, the line of the new assertion, while the message still named ADR-0010.

### Task 1, on the content of `6d5b88e3`

| Command | Result |
|---|---|
| Block check-fidelity of the plan | `fidelity: ok` |
| Block check-copies of the plan | `copies: none of 5 commands` |
| New records compared with their blocks, patches records, rule-test and rule reverse-applied | no difference |
| `ADR_PATH` of the check names an existing record titled ADR-0058 | pass |
| `:build-logic:functionalTest --tests '*TestFixturesCheckFunctionalTest' checkAdrs checkUpstreamRecords checkTestFixtures spotlessCheck` | `BUILD SUCCESSFUL` |
| `scripts/lint.sh editorconfig typos vale link-cycles link-anchors` | 5 steps passed; Vale 0 errors, 5 warnings in files this task does not touch |
| `:build-logic:check` | `BUILD SUCCESSFUL` in 7m 32s |
| `build :architecture-rules:architectureTest :code-rules:architectureTest` | `BUILD SUCCESSFUL` in 1m 49s |

The tracer gate ran the plan's commands again on the committed `6d5b88e3`: all passed.

### Task 2, on the content of `9c255ba4`

| Command | Result |
|---|---|
| Non-comment lines of the five files compared with `a22f1b52` | no difference |
| Patches citations and settings reverse-applied | no difference |
| `bash scripts/ci/test-functional-test-inputs.sh` | 182 passed, 0 failed |
| `bash scripts/ci/test-dump-java-processes.sh` | 37 passed, 0 failed |
| `scripts/lint.sh actionlint zizmor shellcheck editorconfig typos vale` | 6 steps passed |
| `:build-logic:check spotlessCheck` | `BUILD SUCCESSFUL` in 3m 34s |
| `build :architecture-rules:architectureTest :code-rules:architectureTest` | `BUILD SUCCESSFUL` in 28s |

### Task 3, on the committed tree `d768ffde`

| Command | Result |
|---|---|
| Every `docs/adr/00[135]x` path in a live file | exists |
| Patches map and todos reverse-applied | no difference |
| Both todos in `completed` with `status: completed` and an Outcome | pass |
| `grep -c` of the done mark of unit F6 | 1 |
| Blocks check-fidelity and check-copies | `fidelity: ok`, `copies: none of 5 commands` |
| `build :architecture-rules:architectureTest :code-rules:architectureTest` | `BUILD SUCCESSFUL`; 26 tasks executed, 7 from the cache, 281 up to date |
| `scripts/lint.sh --skip shell-tests-and-isolation` | 18 steps passed |
| `scripts/lint.sh shell-tests-and-isolation` | 1 step passed |
| `scripts/qodana.sh` | exit 0, 0 problems, `analysing the committed HEAD d768ffde` |

No backend source changed, so the final build took the backend suites as up to date or from the cache.

The Confirmation section of ADR-0059 names CI run 52651333904. It was read back: the run is a successful `main` run,
both jobs call the task with `--rerun`, and each log has `Task :command-service:integrationTest` without `FROM-CACHE`.

## Decisions Made

None beyond the plan.

## Deviations from Plan

**1. [Rule 2 - Required check] More builds than the plan lists.** `verify-before-commit` asks for `:build-logic:check`
and then the gate build before a commit that changes `build-logic`. Both ran for Task 1 and for Task 2, in addition to
the plan's commands. They found nothing.

**2. The executor commits this summary.** The output section of the plan leaves the commit to the orchestrator, and the
dispatch asks the executor for it.

The texts and patches of the plan applied as they stand, no count differed, and no citation arrived with `main`, which
was still at `a22f1b52`.

## Issues Encountered

None.

## Next Phase Readiness

- The branch is ready to ship. Its pull request needs the `governance-approved` label for the six governed files.
- `.claude/CLAUDE.md` changed in two lines, both citations: the first rule of Build Rules (by hand, as the plan says)
  and the line on test fixtures in the generated architecture section (by `generate-claude-md`). No rule changed.
- `.planning/STATE.md` and `.planning/ROADMAP.md` are left to the orchestrator.

## Self-Check: PASSED

The two new records, the renamed record, both completed todos and the three task commits exist.

## Changed after the merge back

- The rule on test fixtures now reads "test helpers that several test suites share", in ADR-0058 with its title, in
  `.claude/CLAUDE.md`, in the message of `checkTestFixtures` and in the comment beside it. The old wording, "that tests of
  other modules consume", did not fit the fixtures of `:command-service`, which its own three suites share. The author
  approved the new wording on 2026-12-30. What the check enforces did not change.
- ADR-0058 says what the message names in both findings, and ADR-0059 says how to confirm the option and what `basic`
  belongs to.
