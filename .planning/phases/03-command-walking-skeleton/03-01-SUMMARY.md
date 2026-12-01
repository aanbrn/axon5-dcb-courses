---
phase: 03-command-walking-skeleton
plan: 01
subsystem: command-service
tags: [axon-framework-5, dcb, event-sourced-entity, kotlin, axon-server, tracer]

requires:
  - phase: 02-contracts-and-infrastructure
    provides: TypeID value-class IDs, KotlinTagResolver, DecisionCaptureEngine, conflict retry, CommandServiceTestApplication, Axon Server test environment
provides:
  - RegisterStudent command, sealed RegisterStudentResult and the student-already-registered rejection code
  - StudentRegistered event tagged student=<TypeID>
  - StudentName valid-by-construction value type and the StateChangingCommand marker
  - The reference decision model (@EventSourced, @EventCriteriaBuilder, forced no-payload creator) every later slice copies
  - registerCommandSlices() and CommandServiceTestApplication.send() for all plain-Java tests
  - Catalog aliases axon-modelling, axon-test, axon-kotlin, axon-kotlin-test, axoniq-spring-boot-starter, spring-context
affects: [03-02, 03-03, 03-07, 03-10, 03-13, 03-18]

plan_head_before: 085ee91ac0d33af8a0cdf975c762a5aedbe12e4b
plan_head_after: ea336548fd5338d80fe7a6d4beae2d9fb7d0377d

actuals:
  tokens: 30000
  tasks: 1
  commits: 1

tech-stack:
  added: [axon-modelling, axon-test, axon-kotlin, axon-kotlin-test, axoniq-spring-boot-starter, spring-context]
  patterns:
    - "One decision model per slice, sourced through a ForcedEntityCreator so the append always carries a condition"
    - "Entity registered with the underlying UUID as id type (UP-0005 workaround), criteria builder takes the value class"
    - "Slice registrations in one fixture function shared by every plain-Java test"

key-files:
  created:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StateChangingCommand.kt
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/RegisterStudent.kt
    - backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/StudentEvents.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/EventNames.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentSlice.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/RegisterStudentIntegrationTest.kt
  modified:
    - gradle/libs.versions.toml
    - backend/command-service/build.gradle.kts
    - backend/contracts/commands/build.gradle.kts
    - backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt
    - docs/upstream/0005-target-entity-id-value-classes.md
    - governance/dependency-licences.json
    - NOTICE

key-decisions:
  - "The decision model uses @ForcedEntityCreator, not @EntityCreator: in Axon Framework 5.4.2 a plain no-payload creator yields no entity when no event exists, and the handler fails with EntityNotFoundException"
  - "The Axoniq Spring Boot starter and its auto-configure artifact are licence exceptions under the Axoniq Terms of Service, mirrored in NOTICE like the other Axoniq modules"
  - "spring-context is a compile dependency of command-service, because the Axon starter exposes Spring at runtime only and the handlers are @Component"
  - "StudentEvents.kt keeps the plan's file name and suppresses detekt MatchingDeclarationName, because later student events join it"

patterns-established:
  - "Slice: contract (command + sealed result + rejection object) in contracts-commands, event in contracts-events, decision model and handler in command.slice.<name>"
  - "Rejection is a value: handler returns Rejected(code) and appends nothing, the decision record shows NothingAppended"
  - "Criteria use eventName<T>() read from @Event, never a type string literal"

requirements-completed: [STUD-01, IDEM-02, TEST-01]

coverage:
  - id: D1
    description: "A RegisterStudent command through the command service's Axon wiring on a real Axon Server returns Registered and appends one StudentRegistered event tagged student=<TypeID>, with an append condition carrying a non-null consistency marker"
    requirement: STUD-01
    verification:
      - kind: integration
        ref: "RegisterStudentIntegrationTest#a new student is registered and the event carries the student tag and a consistency condition"
        status: pass
    human_judgment: false
  - id: D2
    description: "Registering an already registered student ID returns Rejected(student-already-registered) as a value and appends nothing"
    requirement: STUD-01
    verification:
      - kind: integration
        ref: "RegisterStudentIntegrationTest#registering the same student again is rejected as a value and appends nothing"
        status: pass
    human_judgment: false
  - id: D3
    description: "A second student registers while another exists and the decision of the second sources none of the first student's events"
    requirement: STUD-01
    verification:
      - kind: integration
        ref: "RegisterStudentIntegrationTest#a second student registers while another exists and neither decision sees the other event"
        status: pass
    human_judgment: false
  - id: D4
    description: "The student ID is generated by the caller and carried in the command; the handler never generates an ID"
    requirement: IDEM-02
    verification:
      - kind: integration
        ref: "RegisterStudentIntegrationTest (every test sends a caller-generated StudentId.random())"
        status: pass
    human_judgment: false
  - id: D5
    description: "Plain-Java tests share one slice registration list and a send helper on the test application"
    requirement: TEST-01
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew build"
        status: pass
    human_judgment: false

duration: 35min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 1: Register-student tracer Summary

**One decision end to end: a client-generated student ID registers through the production Axon wiring on a real Axon Server, a duplicate is a typed rejection, and the append carries a DCB consistency condition even for a first registration.**

## Performance

- **Duration:** 35 min
- **Started:** 2026-11-26T06:40:00Z
- **Completed:** 2026-11-26T07:16:00Z
- **Tasks:** 1 (tracer)
- **Files modified:** 16

## Accomplishments

- The register-student slice runs through every layer Phase 3 needs: kernel value type, command contract with sealed result and rejection code, event with tag, the idiomatic AF5 decision model, the Phase 2 enhancer (tag resolver, capture, retry), and Axon Server.
- The tracer verified end to end (`RegisterStudentIntegrationTest`, 3 tests, 0 failed, 0 skipped) before any expansion plan starts, and `mise x -- ./gradlew build` is green.
- The integration test asserts the exact `student=<TypeID>` tag set on the appended event (T-03-03), a non-null consistency marker on a first registration (RESEARCH Pitfall 3), and `NothingAppended` for the rejection.
- UP-0005 now has its workaround recorded: `workaround: true`, two `UPSTREAM: UP-0005` markers, and both locations listed in the record.

## Task Commits

1. **Task 1: End-to-end register-student** - `ea33654` (feat)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `backend/contracts/kernel/.../StudentName.kt` - valid-by-construction student name (trimmed, 1..100 code points, no control characters)
- `backend/contracts/kernel/.../StateChangingCommand.kt` - marker interface naming the sealed result type of a command
- `backend/contracts/commands/.../RegisterStudent.kt` - command, sealed result, `RegisterStudentRejection.STUDENT_ALREADY_REGISTERED`
- `backend/contracts/events/.../StudentEvents.kt` - `StudentRegistered`, tagged `student`
- `backend/serialization-jackson/.../CoursesJsonModule.kt` - serializer and validating deserializer for `StudentName`
- `backend/command-service/.../slice/EventNames.kt` - `eventName<T>()` reading the `@Event` annotation
- `backend/command-service/.../slice/registerstudent/RegisterStudentSlice.kt` - decision model and command handler
- `backend/command-service/src/testFixtures/.../SliceRegistrations.kt` - `registerCommandSlices()`
- `backend/command-service/src/testFixtures/.../CommandServiceTestApplication.kt` - calls the registrations, adds `send`
- `backend/command-service/src/integrationTest/.../RegisterStudentIntegrationTest.kt` - tracer proof on Axon Server
- `gradle/libs.versions.toml`, the two build scripts - aliases and dependencies
- `docs/upstream/0005-target-entity-id-value-classes.md` - workaround recorded
- `governance/dependency-licences.json`, `NOTICE` - licence exceptions for the Axoniq Spring Boot starter

## Decisions Made

- `@ForcedEntityCreator` replaces the plan's `@EntityCreator` (see deviation 1).
- The licence exceptions follow the existing per-artifact pattern for Axoniq modules (see deviation 2).
- `StudentEvents.kt` keeps the planned file name; detekt's `MatchingDeclarationName` is suppressed in the file, with the reason beside the suppression.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] A no-payload `@EntityCreator` does not create the entity in AF 5.4.2**
- **Found during:** Task 1 (first integration run)
- **Issue:** The plan and RESEARCH Pattern 2 (D-26) specify a no-payload `@EntityCreator constructor()` that "always initialises" the model. In 5.4.2 `AnnotationBasedEventSourcedEntityFactory` returns `null` for a no-arg creator when no first event exists, unless the creator is `@ForcedEntityCreator`. All three tests failed with `EntityNotFoundException: No entity found for identifier [...]` on the first registration.
- **Fix:** `class StudentRegistrationDecision @ForcedEntityCreator constructor()`, KDoc explains why. The test then confirms the append carries a non-null consistency marker (Pitfall 3 holds with forced creation).
- **Files modified:** `RegisterStudentSlice.kt`
- **Verification:** `RegisterStudentIntegrationTest` 3 tests, 0 failures
- **Committed in:** `ea33654`

**2. [Rule 3 - Blocking] Licence policy and NOTICE reject the Axoniq Spring Boot starter**
- **Found during:** Task 1 (full build)
- **Issue:** `checkDependencyLicences` failed for `io.axoniq.framework:axoniq-spring-boot-starter` and `axoniq-spring-boot-autoconfigure` ("Axoniq Terms of Service" is not in the policy); after that `checkNotice` required both in NOTICE. The plan's files list does not name either file.
- **Fix:** Two per-artifact exceptions in `governance/dependency-licences.json`, worded like the existing Axoniq entries, and two lines under "Axoniq Framework terms" in `NOTICE`.
- **Files modified:** `governance/dependency-licences.json`, `NOTICE`
- **Verification:** `checkDependencyLicences`, `checkNotice`, then `./gradlew build --continue` green
- **Committed in:** `ea33654`
- **Review flag:** `governance/dependency-licences.json` is a governed path (D-31, ADR-0012); the orchestrator and the author should read this diff before the merge.

**3. [Rule 3 - Blocking] `@Component` does not compile against the Axon starter**
- **Found during:** Task 1 (first compile)
- **Issue:** `org.springframework.stereotype.Component` is unresolved: the starter exposes Spring at runtime only.
- **Fix:** Catalog alias `spring-context` (Spring Boot BOM, version-less) and `implementation(libs.spring.context)` in `command-service`.
- **Files modified:** `gradle/libs.versions.toml`, `backend/command-service/build.gradle.kts`
- **Verification:** compile and full build green
- **Committed in:** `ea33654`

**4. [Rule 3 - Blocking] detekt `MatchingDeclarationName` on `StudentEvents.kt`**
- **Found during:** Task 1 (`:contracts-events:check`)
- **Issue:** A file with the single declaration `StudentRegistered` must match its name; the plan fixes the file name `StudentEvents.kt` (like `CourseEvents.kt`).
- **Fix:** `@file:Suppress("MatchingDeclarationName")` with a trailing reason.
- **Files modified:** `StudentEvents.kt`
- **Committed in:** `ea33654`

**5. [Rule 3 - Blocking] Spotless format**
- **Found during:** Task 1 (`spotlessKotlinCheck`)
- **Issue:** ktfmt reflowed one KDoc paragraph and a trailing comma.
- **Fix:** `./gradlew spotlessApply`.
- **Committed in:** `ea33654`

---

**Total deviations:** 5 auto-fixed (1 bug, 4 blocking)
**Impact on plan:** The `@ForcedEntityCreator` finding is load-bearing for every later slice: all of them must use it, because the plan assumed `@EntityCreator` (RESEARCH Pattern 2 and its "Use it for every slice" note need correcting). The other four are mechanical consequences of adding the planned dependencies and files under the repository's gates. No scope creep.

## Issues Encountered

- `:build-logic:functionalTest` failed once in the first full build (`GeneratedFileCheckFunctionalTest`, `UnexpectedBuildSuccess` at line 72) and passed on a rerun of that class alone and in two later full builds. The build-logic module is untouched by this plan, so the failure is a timing flake of that test under parallel load. Not fixed (out of scope); worth a look when build-logic is next touched.
- Git commands in the sandbox must be plain and separate, so the `gsd-plan-head-before` ledger file under the git directory was not written. The base `085ee91` is the worktree base asserted at start, and `commits: 1` is measured with `git rev-list --count 085ee91..HEAD`.

## Known Stubs

None. `RegisterStudentHandler` and the decision model are complete; the Spring Boot application class and the decision-record publisher are later plans (03-10, 03-07) by design.

## Threat Flags

None. The only new trust boundary is the command payload (`StudentName`, `StudentId`), covered by T-03-01 and T-03-03 in the plan's threat model; the `StudentName` rules and the exact-tag-set assertion are in place. No npm, pip or cargo install happened; all new Maven artifacts are BOM members.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 03-02 can add the `AxonTestFixture` given-when-then specification on `StudentRegistrationDecision`, the `StudentName` property tests and the kernel registry entries; `axon-test` and `axon-kotlin-test` are already on the classpath.
- Every later slice must declare `@ForcedEntityCreator` on its no-payload creator and add its registration to `registerCommandSlices()`.
- The Spring shell (03-10) discovers `StudentRegistrationDecision` and `RegisterStudentHandler` by stereotype; the component test must prove it agrees with `registerCommandSlices()`.

## Self-Check: PASSED

- Created files exist: StudentName.kt, StateChangingCommand.kt, RegisterStudent.kt, StudentEvents.kt, EventNames.kt, RegisterStudentSlice.kt, SliceRegistrations.kt, RegisterStudentIntegrationTest.kt (all in the commit `ea33654`).
- Commit `ea33654` is on the branch (`git rev-list --count 085ee91..HEAD` = 1).
- Acceptance criteria: catalog aliases 5, `axon.modelling` in commands build 1, UP-0005 markers in 2 files, `workaround: true` 1, `registerCommandSlices` in the test application 2, `StudentName` in the JSON module 5, integration XML `tests="3" skipped="0" failures="0"`, `./gradlew build --continue` BUILD SUCCESSFUL.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-26*
