---
created: 2026-12-17T09:00:00.000Z
title: Keep axoniq-testcontainer off the runtime classpath
area: backend
severity: major
files:
  - backend/command-service/build.gradle.kts
  - docs/upstream/
completed: 2026-12-30
status: completed
---

## Problem

Quick task 261216-poq found that `io.axoniq.framework:axoniq-spring-boot-autoconfigure:5.4.1`, which
`axoniq-spring-boot-starter` brings in, declares `io.axoniq.framework:axoniq-testcontainer:5.4.1` with scope `compile`
and no `optional` flag in its POM. Through it, Testcontainers 2.0.5 (with docker-java, JNA, commons-compress and
duct-tape), JUnit Jupiter 6.1.3 with the JUnit platform modules, and gson sit on the `runtimeClasspath` of
`:command-service`, so test libraries would ship in the service image, and the submitted dependency graph reports them.
Spring Boot marks the equivalent dependencies of its own auto-configuration as optional.

## Solution

1. Check whether the Axoniq auto-configuration references classes of `axoniq-testcontainer` only behind class
   conditions, so that the service starts without the module at runtime.
2. If it does, exclude `axoniq-testcontainer` from the runtime classpath of `:command-service` (not from the test
   suites, which use it through `:test-support`), with an `UPSTREAM: UP-NNNN` marker and a test that proves the
   service context starts and that the runtime classpath holds no Testcontainers or JUnit jar.
3. Write the UP record, search the Axon Framework and Axoniq trackers for an existing report, and prepare the upstream
   issue under ADR-0030 for the author's approval.
4. Update ADR-0045's note on Testcontainers and JUnit alerts once the exclusion lands.

## Recorded (2026-12-22)

Step 3 is done: UP-0037 (`docs/upstream/0037-axoniq-testcontainer-compile-scope.md`) records the defect and the issue
AxonIQ/axoniq-framework#889, and owns their facts. One correction to the Problem above: `gson` stays on the runtime
classpath without `axoniq-testcontainer`, because `grpc-core` of `axon-server-connector` brings it too (UP-0037, Root
cause). Steps 1, 2 and 4 are unit G7 of `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`.

## Outcome

Closed in quick task 261230-cte on 2026-12-30.

- Step 1: the auto-configuration 5.4.3 names classes of the module in one factory for Spring Boot's Testcontainers
  support, which the service does not have. The service started without the module, against a real Axon Server too.
- Step 2: the exclusion stands at the dependency on the starter in `backend/command-service/build.gradle.kts`, so the
  compile classpath of the service lost the module as well. The unit and component suites run without it, and
  `CommandServiceComponentTest` proves that the context starts. The integration tests get it through `:test-support`.
- `RuntimeClasspathArchitectureTest` reads the jars on the runtime classpath of every backend module that ships and
  fails when one holds one of these test libraries, whichever dependency brings it.
- Step 4: ADR-0045 says that test libraries stay out, and UP-0037 has `workaround: true` with the way back.
