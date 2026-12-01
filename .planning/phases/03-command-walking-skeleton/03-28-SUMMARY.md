---
phase: 03-command-walking-skeleton
plan: 28
subsystem: command-service
tags: [axon, identifierfactory, uuidv7, serviceloader, architecture-test, gap-closure]

requires:
  - phase: 03-command-walking-skeleton
    provides: "UuidGenerator kernel extension point with its UUIDv7 default (plan 03-27)"
provides:
  - "UuidGeneratorIdentifierFactory: Axon's IdentifierFactory as an adapter over UuidGenerator.timeOrdered()"
  - "META-INF/services registration of the factory in the command service"
  - "Proofs on Axon Server, in the Spring service and in unit tests that Axon message identifiers are UUIDv7"
  - "IdentifierArchitectureTest: build guard for the one generator and the one factory"
  - "IDEM-04 Axon clause and regenerated business-rules catalogue"
affects: [03-29 (ADR-0025), phase 4 query service, phase 5 BFF]

plan_head_before: 8c27832e5b4935931fe965108a6add35a27d2d68
plan_head_after: 1710f0c69f97b92b4dfa397adf8aaf4de8247891

actuals:
  tokens: 14000
  tasks: 3
  commits: 4

tech-stack:
  added: []
  patterns:
    - "Axon extension point registered through META-INF/services, adapter over a kernel interface that imports no Axon"
    - "Architecture rule over masked source text with named in-scope files and probe tests"

key-files:
  created:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactory.kt
    - backend/command-service/src/main/resources/META-INF/services/org.axonframework.common.IdentifierFactory
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
    - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
  modified:
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt
    - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
    - .planning/REQUIREMENTS.md
    - docs/catalogues/business-rules.md

key-decisions:
  - "The factory and its services file live in the command service, not in a new shared module (plan placement decision); moving them is mechanical and is recorded for the phase that adds a second service JVM"
  - "Rule c of IdentifierArchitectureTest matches a constructor call of a type named *IdentifierFactory in supertype position (after a colon or comma) over masked code, so anonymous objects and DefaultIdentifierFactory subclasses are caught as well as named classes"

patterns-established:
  - "Message identifiers are drawn from the kernel's UuidGenerator through the project's IdentifierFactory; no backend production source calls the JDK random UUID factory or imports JUG outside Version7UuidGenerator.kt"

requirements-completed: [IDEM-04]

coverage:
  - id: D1
    description: "Every identifier Axon generated for a command flow on a real Axon Server (stored events, command ids, DecisionRecorded events) is a UUIDv7 in canonical text"
    requirement: IDEM-04
    verification:
      - kind: integration
        ref: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt#every identifier that Axon generated for the flow is a UUIDv7, stored events, command ids and decision records"
        status: pass
    human_judgment: false
  - id: D2
    description: "The service registers exactly one IdentifierFactory (the project factory), no UuidGenerator variant, and inside the Spring service Axon resolves to it with UUIDv7 identifiers"
    requirement: IDEM-04
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt (5 tests)"
        status: pass
      - kind: integration
        ref: "backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt#the identifier factory of the service is the project factory, and a registration's identifiers are UUIDv7"
        status: pass
    human_judgment: false
  - id: D3
    description: "The build fails on a JDK random UUID call, a JUG import outside the default generator, or a second IdentifierFactory subclass"
    requirement: IDEM-04
    verification:
      - kind: unit
        ref: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt (7 tests)"
        status: pass
    human_judgment: false
  - id: D4
    description: "IDEM-04 states the Axon clause and the regenerated catalogue equals the committed page; ./gradlew build passes"
    requirement: IDEM-04
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew build --console=plain (exit 0) and generateCatalogues followed by git diff --exit-code -- docs/catalogues/ (exit 0)"
        status: pass
    human_judgment: false
  - id: D5
    description: "KDoc of the factory explains the adapter design, why timeOrdered(), how Axon finds it, its requirements and the out-of-scope third-party identifiers"
    verification: []
    human_judgment: true
    rationale: "Whether the prose reads as a reference-quality explanation is an editorial judgment no test asserts"

duration: 25min
completed: 2026-11-30
status: complete
---

# Phase 3 Plan 28: Axon IdentifierFactory over the kernel generator Summary

**Axon's message identifiers (events, command ids, decision records) now come from the kernel's `UuidGenerator` as UUIDv7 through a ServiceLoader-registered `UuidGeneratorIdentifierFactory`, proven on a real Axon Server, in the Spring service and in unit tests, and guarded by an architecture rule.**

## Performance

- **Duration:** about 25 min, of which the first full build took 12m 24s
- **Tasks:** 3
- **Files modified:** 8 (4 created, 4 modified)

## Accomplishments

- `UuidGeneratorIdentifierFactory` returns `UuidGenerator.instance.timeOrdered().toString()`; registered by one line in `META-INF/services/org.axonframework.common.IdentifierFactory` of the command service, so the closing half of UAT gap G-03-114 holds: Axon and project code share one generator.
- Integration test reads every event of the flow back from Axon Server by its idempotency tag and every `DecisionRecorded` event by its `decision=<commandId>` tag, and asserts that event identifiers, the `commandId` metadata and the decision-record identifiers are canonical UUIDv7 with the IETF variant.
- `UuidGeneratorIdentifierFactoryTest` (tagged `IDEM-04`) pins the single registration, the absence of a `UuidGenerator` variant, the UUIDv7 text, strict time order and distinctness across eight threads; the component test proves the same inside the running Spring context.
- `IdentifierArchitectureTest` fails the build on a `randomUUID` call in backend production, on a JUG import outside `Version7UuidGenerator.kt`, and on a second `IdentifierFactory` subclass; named in-scope files and probe tests prevent vacuous passes.
- IDEM-04 carries the Axon clause; the business-rules catalogue is regenerated and equals the committed page.

## Task Commits

1. **Task 1: factory, registration, end-to-end proof on Axon Server** - `2d64af0` (feat)
2. **Task 2: Spring proof and unit specification** - `242f3e2` (test)
3. **Task 3: architecture rule, IDEM-04 clause, catalogue** - `38b338b` (feat)
4. **Fix of detekt MagicNumber in Task 3** - `1710f0c` (fix)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactory.kt` - the adapter, with the design KDoc
- `backend/command-service/src/main/resources/META-INF/services/org.axonframework.common.IdentifierFactory` - ServiceLoader registration
- `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt` - unit specification
- `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt` - Axon Server proof
- `backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt` - Spring proof
- `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt` - build guard
- `.planning/REQUIREMENTS.md` - IDEM-04 Axon clause
- `docs/catalogues/business-rules.md` - regenerated

## Decisions Made

- Factory placement in the command service, as the plan decided; the move to a shared module is deferred to the phase that adds a second service JVM (ADR-0025, plan 03-29).
- Rule c matches a supertype-position constructor call over masked code instead of resolving Konsist parents, so anonymous objects and subclasses of `DefaultIdentifierFactory` are covered too.
- Test names that the plan proposed with a colon were written with commas, because a colon is not allowed in a JVM method name.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] detekt MagicNumber in the new architecture test**
- **Found during:** Task 3, full `./gradlew build`
- **Issue:** the probe assertion used the literal `4`, which `detektArchitectureTest` rejects
- **Fix:** named constant `PROBED_SUBCLASSES`
- **Files modified:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`
- **Verification:** `detektArchitectureTest`, `architectureTest` and the full build pass
- **Committed in:** `1710f0c`

---

**Total deviations:** 1 auto-fixed (1 bug)
**Impact on plan:** none; a style fix inside the new file.

## Issues Encountered

- The first full build failed on the detekt finding above; the second full build (51s, mostly cached) passed.
- The worktree sandbox refuses compound git commands, so the plan-head ledger was written from the known base commit instead of a command substitution.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- Plan 03-29 records ADR-0025 and the standing obligation to register the factory in every JVM that builds Axon messages (query service, BFF).
- Blind spot carried forward: neither ServiceLoader lookup has run under the Spring Boot launcher of a built image (Phase 6). `scripts/qodana.sh` runs in the post-merge gate.

## Self-Check: PASSED

- Created files exist on disk and in git; commits `2d64af0`, `242f3e2`, `38b338b`, `1710f0c` are ancestors of HEAD.
- Acceptance criteria re-run: integration report `tests="4"` with no failures and the new test present; component report `tests="13"`; unit report `tests="5"`; `@Tag("IDEM-04")` count 1; services file and `timeOrdered()` greps print 1; REQUIREMENTS.md and catalogue greps print 1; catalogue regeneration leaves no diff; `./gradlew build` exits 0.
- `git grep randomUUID` over backend main prints nothing; `com.fasterxml.uuid` appears only in `Version7UuidGenerator.kt`.

---
*Phase: 03-command-walking-skeleton*
*Completed: 2026-11-30*
