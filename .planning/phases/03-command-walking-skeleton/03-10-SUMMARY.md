---
phase: 03-command-walking-skeleton
plan: 10
subsystem: command-service
tags: [spring-boot, axoniq-starter, actuator, webflux, converter, tdd, component-test, kotlin]

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-05: DecisionRecordPublisher; plan 03-07: ConflictRetryProperties and the retrying command bus; plan 03-08: the create-course slice"
provides:
  - "CommandServiceApplication: the Spring Boot entry point of the command service (D-28)"
  - "CommandServiceConfiguration: the enhancer bean with bound retry properties, the decision-recorder enhancer and the CoursesJsonModule bean"
  - "application.yml: actuator exposure (health only), converter choice, Axon Server address, retry defaults"
  - "CommandServiceConfigurationEnhancer registers the GeneralConverter only when none is registered (RESEARCH Pitfall 1)"
  - "CommandServiceComponentTest: nine Spring wiring tests without Axon Server or PostgreSQL"
  - "Catalog aliases spring-boot-starter-actuator, spring-boot-starter-webflux, spring-boot-starter-test"
affects: [03-11, 03-12, 03-13, 03-18]

plan_head_before: edcc3c0336219e9fb5f4ca770799b85aed1ff586
plan_head_after: fa441abe4a08e6830cd9a35fe3db3f0cc4f642fb

actuals:
  tokens: 7100
  tasks: 2
  commits: 3

tech-stack:
  added: [spring-boot-starter-actuator, spring-boot-starter-webflux, spring-boot-starter-test]
  patterns:
    - "The enhancer bean and the decision-recorder enhancer are Spring beans of a proxyBeanMethods=false configuration; Axon's SpringComponentRegistry discovers ConfigurationEnhancer beans"
    - "registerIfNotPresent for the GeneralConverter: Spring's bean factory counts as present, so Boot's converter wins in the application and the project mapper serves plain-Java wiring"
    - "A component test replaces Axon Server with a nested @TestConfiguration that registers InMemoryEventStorageEngine through a ConfigurationEnhancer bean"

key-files:
  created:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt
    - backend/command-service/src/main/resources/application.yml
    - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
    - backend/command-service/src/componentTest/resources/logback-test.xml
  modified:
    - gradle/libs.versions.toml
    - backend/command-service/build.gradle.kts
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt

key-decisions:
  - "The Spring application keeps Boot's GeneralConverter (built from Boot's Jackson mapper with the CoursesJsonModule bean); the enhancer's registerIfNotPresent covers both worlds, so the explicit enhancer split of the plan's fallback was not needed"
  - "The decision recorder closes in Phase.OUTBOUND_EVENT_CONNECTORS, the phase the test application already uses, not Phase.EXTERNAL_CONNECTIONS as the plan text says: the publisher must flush its queue before the event store connection stops"
  - "@SpringBootApplication(proxyBeanMethods = false) works with final classes: the Kotlin Spring plugin and kotlin-allopen were not needed (A1 holds)"
  - "The retry-property test uses ApplicationContextRunner over CommandServiceConfiguration instead of a second full Spring Boot context: it proves binding and bean creation at a fraction of the cost"

patterns-established:
  - "Component tests read the store the way a projection does: a unit of work, EventStore.transaction(context).source(SourcingCondition), reduce"
  - "Wiring is asserted by type and description (class name plus ComponentDescriptor output), never by internals"

requirements-completed: []

coverage:
  - id: D1
    description: "The command service is a Spring Boot application; health, with liveness and readiness, is the only exposed HTTP endpoint"
    requirement: STUD-01
    verification:
      - kind: component
        ref: "backend/command-service CommandServiceComponentTest#the health endpoints answer and no other actuator endpoint is exposed"
        status: pass
    human_judgment: false
  - id: D2
    description: "RegisterStudent through the Spring CommandGateway yields Registered, then Rejected(student-already-registered); CreateCourse yields Created, and the same normalised name yields Rejected(course-name-taken)"
    requirement: COURSE-01
    verification:
      - kind: component
        ref: "backend/command-service CommandServiceComponentTest (three tests tagged STUD-01, COURSE-01, COURSE-02)"
        status: pass
    human_judgment: false
  - id: D3
    description: "A command through the gateway leaves a committed DecisionRecorded event under its decision tag; the recorder is DecisionRecordPublisher"
    requirement: DEMO-01
    verification:
      - kind: component
        ref: "backend/command-service CommandServiceComponentTest#a command leaves a committed decision record in the store under its decision tag; #the Axon configuration holds the production tag resolver, capture engine and retrying command bus"
        status: pass
    human_judgment: false
  - id: D4
    description: "One GeneralConverter serves Axon and a stored StudentRegistered payload holds the TypeID, never the raw UUID (T-03-12)"
    requirement: STUD-01
    verification:
      - kind: component
        ref: "backend/command-service CommandServiceComponentTest#the stored registration holds the TypeID of the student and no raw UUID; #exactly one general converter serves Axon"
        status: pass
    human_judgment: false
  - id: D5
    description: "courses.command.retry.* binds to ConflictRetryProperties and reaches the enhancer bean"
    requirement: SUBS-07
    verification:
      - kind: component
        ref: "backend/command-service CommandServiceComponentTest#the retry properties bind from courses command retry and reach the enhancer bean"
        status: pass
    human_judgment: false
  - id: D6
    description: "The Spring path against a real Axon Server and the 40-way retry proof"
    requirement: SUBS-07
    verification: []
    human_judgment: true
    rationale: "Plan 03-18 runs the Spring application on Axon Server; this plan proves the wiring without it (D-30)"

duration: 45min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 10: Command service as a Spring Boot application Summary

**The command service is a Spring Boot application on the Axoniq starter whose Spring wiring (enhancer bean with bound retry properties, `DecisionRecordPublisher` as recorder, `CoursesJsonModule` as a Jackson module bean) is proven by nine component tests without Axon Server or PostgreSQL, with actuator health as its only HTTP surface.**

## Performance

- **Duration:** 45 min
- **Completed:** 2026-11-26
- **Tasks:** 2 (both TDD: task 1 as RED, GREEN; task 2 as verification tests over the finished wiring)
- **Files modified:** 8 (5 created, 3 modified)

## Accomplishments

- `CommandServiceApplication` with `@SpringBootApplication(proxyBeanMethods = false)` and `main`; the starter discovers the `@EventSourced` decision models and the `@Component` handlers of both slices.
- `CommandServiceConfiguration` exposes the three beans of the plan. `courses.command.retry.*` binds to `ConflictRetryProperties` and feeds the enhancer, `decisionRecorderEnhancer` registers `DecisionRecordPublisher.forConfiguration` as the `DecisionRecorder` and closes it on shutdown, and `coursesJsonModule` puts the TypeID serialisation into Boot's Jackson mapper.
- RESEARCH Pitfall 1 is closed: the enhancer registers its `GeneralConverter` with `registerIfNotPresent`. `SpringComponentRegistry.hasComponent` also looks into the bean factory, so in the Spring application Boot's converter (built from Boot's mapper) is the only one, and plain-Java wiring and every existing test keep the project mapper.
- `application.yml`: `health` only is exposed, probes enabled, `axon.converter.general: jackson`, Axon Server at `localhost:8124`, the retry defaults written out.
- `CommandServiceComponentTest`: nine tests. Three prove the rules through the gateway (`STUD-01`, `COURSE-01`, `COURSE-02`); six prove the infrastructure: the decision record in the store, the TypeID payload, the production tag resolver, capture engine and retrying bus, one converter, health-only HTTP and the property binding.
- A mutation check confirmed the TypeID test is not vacuous: removing `@Bean` from `coursesJsonModule` makes it fail, and restoring it makes it pass.
- `./gradlew build` is green, including detekt, Dokka and the integration suite.

## TDD Gate Compliance

- **RED** `c598ee3` (`test(03-10)`): the component test with a bare `@SpringBootApplication` class and no wiring. The target `registering a student succeeds once and then rejects the same student as already registered` failed on the planned assertion (`expected:<Rejected(code=student-already-registered)> but was:<Registered>`): without the tag resolver the events of the student are untagged, so the second decision sees nothing. The two course tests passed against the bare application because the annotation-tagged course events work with Axon's default tag resolver, so they are not RED evidence; they describe behaviour the bare application already has. `gsd_run check tdd-red-evidence` was not run: the JUnit XML of the RED run was captured by hand and overwritten by the GREEN run, so the classifier verdict is not recorded here. The semantic assessment above rests on the failure message of that run.
- **GREEN** `e0e1552` (`feat(03-10)`): configuration, `application.yml` and the converter guard; 3 of 3 pass.
- **Task 2** `fa441ab` (`test(03-10)`): the six infrastructure tests were written against the finished wiring and passed except one, which exposed that `describeTo` of the capture engine names the delegate and the recorder but not its own class; the test now asserts on the type name plus the description. This commit is a `test` commit with no production change, as the plan requires.
- **REFACTOR:** none needed.

## Task Commits

1. **Task 1 RED:** `c598ee3` (test)
2. **Task 1 GREEN:** `e0e1552` (feat)
3. **Task 2:** `fa441ab` (test)

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] The recorder closes in `Phase.OUTBOUND_EVENT_CONNECTORS`, not `Phase.EXTERNAL_CONNECTIONS`**
- **Found during:** Task 1
- **Issue:** The plan text names `Phase.EXTERNAL_CONNECTIONS` for the shutdown of the recorder. That is the phase in which the event store connection itself stops, so a recorder closed there could lose the last batch it is still flushing. `CommandServiceTestApplication` already closes the same recorder in `OUTBOUND_EVENT_CONNECTORS` for exactly this reason.
- **Fix:** The Spring enhancer uses the same phase as the test application, so production and tests shut down the recorder identically.
- **Files modified:** `CommandServiceConfiguration.kt`
- **Commit:** `e0e1552`

**2. [Rule 3 - Blocking] The RED commit carries the bare application class and the build changes**
- **Found during:** Task 1
- **Issue:** A component test that names `CommandServiceApplication` does not compile without it, and a compile failure is not valid RED evidence.
- **Fix:** The RED commit holds the dependencies, the logback file, the bare `@SpringBootApplication` class and the test; the configuration and `application.yml` are the GREEN change.
- **Commit:** `c598ee3`

**3. [Rule 1 - Bug] detekt `MagicNumber` in the property-binding test**
- **Found during:** Task 2 (`./gradlew build`)
- **Issue:** The literal `3` in the retry-property test.
- **Fix:** Named constant `BOUND_MAX_RETRIES`.
- **Commit:** `fa441ab`

### Plan choices that differ in form only

- The plan's "nested test context" for `max-retries=3` is an `ApplicationContextRunner` over `CommandServiceConfiguration`, not a second `@SpringBootTest` context.
- The plan names the enhancer-split fallback for the converter; it was not needed because `registerIfNotPresent` sees Boot's bean. The Boot converter is registered before the enhancer runs, as the single-converter assertion shows.
- The plan did not list `CommandServiceConfigurationEnhancer.kt` KDoc: its sentence "Phase 3 exposes it as a Spring bean" now says where the bean lives.

## Issues Encountered

- A first `./gradlew build` failed on detekt (Deviation 3). A shared scratch log name collided with a parallel executor's output and showed that executor's results for a while; the build was rerun with a unique log name and is green.
- The first full build took about 15 minutes because the integration suite starts Axon Server in a container; later builds reuse the up-to-date results.

## Known Stubs

None.

## Threat Flags

None. The service's HTTP surface is the one the threat model covers (T-03-11), and the test asserts `/actuator/env` returns 404. T-03-12 is covered by the single-converter and TypeID tests.

## Self-Check: PASSED

- Created files exist: `CommandServiceApplication.kt`, `CommandServiceConfiguration.kt`, `application.yml`, `CommandServiceComponentTest.kt`, `componentTest/resources/logback-test.xml`.
- Commits `c598ee3`, `e0e1552` and `fa441ab` are ancestors of HEAD.
- `CommandServiceComponentTest` reports `tests="9" skipped="0" failures="0"`; `./gradlew build` exits 0.
