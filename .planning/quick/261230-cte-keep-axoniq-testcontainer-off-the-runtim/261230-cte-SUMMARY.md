---
phase: quick-261230-cte
plan: 01
subsystem: infra
tags: [gradle, classpath, axoniq, testcontainers, architecture-tests, upstream-workaround]

requires: []
provides:
  - The runtime classpath of :command-service without the test libraries that axoniq-testcontainer brings
  - RuntimeClasspathArchitectureTest, which fails the build when a test library reaches a shipped backend classpath
affects: [phase-4 query service, submitted dependency graph]

actuals:
  tokens: 5309
  tasks: 2
  commits: 2
plan_head_before: e9090d63b66259cc6038d2dff3ab73960089a116
plan_head_after: 9886e7020c7cc47013f9bf20a5b2af6d487892fc

tech-stack:
  added: []
  patterns:
    - A resolvable configuration fed with addAllLater hands the shipped runtime classpath to an architecture test

key-files:
  created:
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuntimeClasspathArchitectureTest.kt
    - .planning/todos/completed/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md
  modified:
    - backend/command-service/build.gradle.kts
    - backend/architecture-rules/build.gradle.kts
    - docs/upstream/0037-axoniq-testcontainer-compile-scope.md
    - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
    - docs/tooling.md
    - .planning/codebase/ARCHITECTURE.md
    - .claude/CLAUDE.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "None beyond the decisions of the plan; its texts were applied as written"

patterns-established:
  - "A check on what ships reads the packages inside the jars and first proves that the classpath was resolved"

requirements-completed: [UPS-01, UPS-02]

coverage:
  - id: D1
    description: "No jar on the runtime classpath of a shipped backend module holds a test library"
    verification:
      - kind: unit
        ref: "RuntimeClasspathArchitectureTest#no jar on the runtime classpath that ships holds a test library"
        status: pass
    human_judgment: false
  - id: D2
    description: "The check finds the jars of JUnit and Awaitility and not the Kotlin standard library"
    verification:
      - kind: unit
        ref: "RuntimeClasspathArchitectureTest#the jars of JUnit and Awaitility are reported, and the jar of the Kotlin standard library is not"
        status: pass
    human_judgment: false
  - id: D3
    description: "The service context starts without the module"
    verification:
      - kind: integration
        ref: "CommandServiceComponentTest (13 component tests)"
        status: pass
    human_judgment: false
  - id: D4
    description: "The integration tests keep Testcontainers through :test-support and pass against Axon Server"
    verification:
      - kind: integration
        ref: ":command-service:integrationTest (31 tests)"
        status: pass
    human_judgment: false
  - id: D5
    description: "The marker and UP-0037 agree, with workaround: true and the way back"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkUpstreamRecords"
        status: pass
    human_judgment: false
  - id: D6
    description: "ADR-0045, the tooling page, the map and CLAUDE.md say what is true; the todo is completed"
    verification:
      - kind: other
        ref: "text checks V1 to V4 of Task 2"
        status: pass
    human_judgment: true
    rationale: "The checks compare the texts with the plan; whether they read well for a person is not tested"

duration: 22min
completed: 2026-12-30
status: complete
---

# Quick task 261230-cte Summary

**The Axoniq starter no longer puts Testcontainers, JUnit or Awaitility on the runtime classpath of `:command-service`, and an architecture test fails the build when a test library comes back by any path.**

## Performance

- **Duration:** 22 min
- **Started:** 2026-12-30T10:48:51Z
- **Completed:** 2026-12-30T11:11:25Z
- **Tasks:** 2
- **Files changed:** 10

## Accomplishments

- `axoniq-testcontainer` is excluded at the dependency on the starter, with the marker `UPSTREAM: UP-0037`.
- `RuntimeClasspathArchitectureTest` reads the jars on the runtime classpath of every shipped backend module.
- UP-0037 has `workaround: true`, ADR-0045 says that test libraries stay out, and the todo is completed.

## Task Commits

1. **Task 1: The service ships no test library, and the build fails when one comes back** - `2b9cd241` (fix)
2. **Task 2: ADR-0045, the pages, the todo** - `9886e702` (docs)

## The two messages of the failing check (Task 1)

Without the exclusion, `no jar on the runtime classpath that ships holds a test library` failed and the other test passed:

```text
a test library would ship with a service: `./gradlew :<module>:dependencyInsight --configuration runtimeClasspath --dependency <name>` shows what brings it, and backend/command-service/build.gradle.kts shows how to exclude it
Unexpected elements from index 14
expected:<[]> but was:<["awaitility-4.3.0.jar", "axoniq-testcontainer-5.4.3.jar", "docker-java-api-3.7.1.jar", "docker-java-transport-3.7.1.jar", "docker-java-transport-zerodep-3.7.1.jar", "duct-tape-1.0.8.jar", "hamcrest-3.0.jar", "jna-5.18.1.jar", "junit-jupiter-api-6.1.3.jar", "junit-jupiter-engine-6.1.3.jar", "junit-jupiter-params-6.1.3.jar", "junit-platform-commons-6.1.3.jar", "junit-platform-engine-6.1.3.jar", "opentest4j-1.3.0.jar", "testcontainers-2.0.5.jar"]>
```

With `isTransitive = false` on `shippedRuntimeClasspath` and still no exclusion:

```text
the runtime classpath that ships lacks the auto-configuration of Spring Boot, which only the starters bring: backend/architecture-rules/build.gradle.kts no longer resolves every library
List should not be empty
```

The line was removed before the exclusion was applied.

## Verification

Every Gradle call ran as `mise x -- ./gradlew --no-watch-fs ... --console=plain`.

| Command | Result | Content |
| --- | --- | --- |
| `:architecture-rules:architectureTest --tests '*RuntimeClasspathArchitectureTest'`, without the exclusion | failed as expected, 15 jars | e9090d63 plus the check, uncommitted |
| the same with `isTransitive = false` | failed as expected, missing auto-configuration | the same plus that line |
| the same with the exclusion | BUILD SUCCESSFUL, 2 tests | content of 2b9cd241 |
| `:command-service:check :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers checkUpstreamRecords spotlessCheck` | BUILD SUCCESSFUL (199 unit, 13 component, 31 integration tests; 100 architecture tests of `:architecture-rules`) | content of 2b9cd241 before the commit, and again on 2b9cd241 (tracer gate, mostly up to date) |
| reverse `git apply --check` of the blocks and `diff` of the test file | exit 0 | content of 2b9cd241 |
| `checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest` | BUILD SUCCESSFUL | content of 9886e702 before the commit, and again on 9886e702 |
| V1: reverse check of the ADR-0045 block | exit 0 | 9886e702 |
| V2: the todo is completed with its outcome | exit 0 | 9886e702 |
| V3: unit G7 marked done | 1 | 9886e702 |
| V4: three files name the check | exit 0 | 9886e702 |
| `scripts/qodana.sh`, default work directory | exit 0, 0 problems, printed HEAD 9886e702 | 9886e702 |
| `scripts/lint.sh --skip shell-tests-and-isolation` | 18 steps passed | 9886e702 |
| `scripts/lint.sh shell-tests-and-isolation` | 1 step passed | 9886e702 |

## Decisions Made

None beyond the decisions of the plan.

## Deviations from Plan

No deviation rule applied: no bug, no missing function and no blocker. Differences in how the commands ran:

- The precondition and the text check of Task 1 run `git apply` inside a `for` loop. Each block was extracted to a
  scratch file and checked with its own `git apply`, because `.claude/CLAUDE.md` forbids git mixed with loops.
- The Gradle line of Task 2 also ran before its commit, because every commit needs passing checks on its content.
- The lint ran in two halves side by side, and each Gradle call carried `--no-watch-fs`.

## Issues Encountered

None.

## User Setup Required

None.

## After the merge, for the orchestrator

Nothing changed against the plan's block:

- `.planning/STATE.md`: the row of the todo and the row of this quick task.
- Once the submission workflow ran on the merge commit, read the Maven packages of the SBOM as the Confirmation of
  ADR-0045 says. `com.github.docker-java`, `net.java.dev.jna`, `org.awaitility`, `org.junit.jupiter`,
  `org.junit.platform`, `org.testcontainers/testcontainers` and `axoniq-testcontainer` are gone. The nodes
  `org.junit/junit-bom` and `org.testcontainers/testcontainers-bom` stay, because `:platform` imports both BOMs.

## Self-Check: PASSED

The created and moved files exist, and commits `2b9cd241` and `9886e702` are ancestors of HEAD.
