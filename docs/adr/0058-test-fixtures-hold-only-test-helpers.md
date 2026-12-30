---
status: "accepted"
date: "2026-12-30"
decision-makers: ["repository author (decision of 2026-12-05, first recorded in ADR-0010; wording of 2026-12-30)"]
---

# ADR-0058: Test fixtures hold only test helpers that several test suites share

## Context and Problem Statement

A test of one module often needs a helper that another module already has, for example readable course IDs that are the
same in every run. The test suites of one module need common helpers too, because each suite is a source set of its own.
Gradle has a place for such helpers, the source set `testFixtures`: a module keeps them there, its own suites take them
from there, and another module takes them into its tests with `testFixtures(project(...))`. Two modules of this
repository have test fixtures, `:contracts-kernel` and `:command-service`
([ADR-0010](0010-test-levels-as-jvm-test-suites.md)).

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

- **The rule.** A `testFixtures` source set holds only test helpers that several test suites share, those of its own
  module or of others. Code that any `main` source set needs lives in `main` and is consumed with a plain project
  dependency. A module whose only code is test fixtures is a design error.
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

- Good, because a module fails its own `check` when its production code takes test fixtures or when it holds nothing
  else, and the message names the dependency to change or the empty `main`.
- Bad, because no check sees whether several suites really share a helper. The review of a change judges that.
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
  levels do not (ADR-0029, Rule 1). This record supersedes that part of ADR-0010. One wording changed with the move:
  ADR-0010 spoke only of helpers that tests of other modules consume, while the fixtures of `:command-service` have
  served its own three suites. What the check enforces did not change.
- When a module gets a second production source set, for example the `aot` source set of Spring Boot's AOT plugin, add
  its classpaths to the check, which reads only `main` today.
- The update of 2026-12-29 (quick task 261229-knc) changed no decision. It was made in ADR-0010. `checkTestFixtures`
  moved from `courses.kotlin-library`, now `courses.kotlin-jvm`, to `courses.test-suites`, which declares the suites
  that consume the fixtures. `:doctor` was the one module that applied only the first plugin. It applies the second one
  now, so every Kotlin module still has the check.
