---
phase: quick-270101-eyx
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/CONVENTIONS.md
  - .claude/CLAUDE.md
  - .planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md
  - .planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md
autonomous: true
requirements: [DEMO-01]

estimate:
  tokens: 8000
  raw_tokens: 16000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "The command service with its real slices and without a DecisionRecorder does not start, and the test reads the cause: a ComponentNotFoundException that names DecisionRecorder"
    - "The Spring application without its recorder fails at start as before the change: the chain of causes ends with EventStore, EventStorageEngine and the missing DecisionRecorder. The SUMMARY holds the chain from a trial with the finished code"
    - "No class of the command service exists only to require a DecisionRecorder at start, and no other mechanism takes its place"
    - "An application that builds no storage engine at start now starts, and its first look-up of the command gateway, the event gateway or the event store fails with the same exception, so no command can be sent. The SUMMARY says so, from a trial with the finished code"
    - "Every other test of the command service passes unchanged"
    - "No live text names the removed class, and every rule that used it as an example has a true example in the code of today"
  artifacts:
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt"
      provides: "The wiring without the class, and the KDoc that says why a missing recorder still stops the start"
      contains: "the engine cannot be built without one"
    - path: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt"
      provides: "The proof that the command service does not start without a recorder"
      contains: "the command service does not start without a decision recorder"
    - path: ".planning/codebase/ARCHITECTURE.md"
      provides: "The constraint that a recorder is mandatory, with the code that enforces it now"
      contains: "is mandatory (ADR-0006)"
  key_links:
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorder.kt"
      via: "the capture decorator looks the recorder up when the storage engine is built"
      pattern: "config\\.getComponent\\(DecisionRecorder::class\\.java\\)"
    - from: ".planning/codebase/ARCHITECTURE.md"
      to: ".claude/CLAUDE.md"
      via: "generate-claude-md"
      pattern: "is mandatory \\(ADR-0006\\)"
---

<objective>
`RecorderGuard` is an empty class with a start handler that asks for a `DecisionRecorder`. The decision capture asks for
the same recorder when Axon builds the storage engine, and the command service builds its engine at start. So the class
goes, and the command service still does not start without a recorder.

Purpose: the class changes the outcome only for an application that builds no storage engine at start, and such an
application has no decision to record. Every reader of the wiring has to understand it all the same.

Output: the class and its registration are gone, the test starts the service with its real slices, and the KDoc, the
codebase map and the generated `.claude/CLAUDE.md` say what stops the start now.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/write-codebase-map/SKILL.md
@backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
@backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt
</context>

<planning_decisions>

**The premise holds.** Measured on 2027-01-01 in a scratch clone of `6ef05722`, without a recorder in every row. Only
the last row with the class is not a trial of its own: it is what the test of today proves.

| Application                                                     | With the class | Without the class |
| --------------------------------------------------------------- | -------------- | ----------------- |
| Spring application, events in memory                            | fails at start | fails at start, same causes |
| Spring application, Axon Server wiring                          | fails at start | fails at start, same causes |
| Spring Boot with `CommandServiceConfiguration` and no slices    | fails at start | fails at start, same causes |
| Plain Axon configuration with the four slices                   | fails at start | fails at start    |
| Plain Axon configuration with nothing registered                | fails at start | starts            |

- **In Spring the class never did anything.** Axon registers every component as a bean, so the start creates the storage
  engine before any start handler runs. The chain of causes ends with the same four in every run:
  `BeanCreationException` for `EventStore`, `BeanCreationException` for `EventStorageEngine`,
  `ComponentNotFoundException` ("No component found for type [interface
  io.github.aanbrn.courses.command.capture.DecisionRecorder]") and `NoSuchBeanDefinitionException` for the recorder.
  One more bean can stand before them, such as `EventGateway` or `CommandBus`, because the order in which the start
  creates the beans differs from run to run, with the class and without it (five runs each). The trial removed the bean
  `decisionRecorderEnhancer` in an initializer of the real `SpringApplication`.
- **In the plain configuration** the slices make the start build the engine: `LifecycleHandlerInvocationException` for
  phase 0, caused by the same `ComponentNotFoundException`.
- **The one case that changes** is the last row. It now starts. The first look-up of its `CommandGateway`, its
  `EventGateway` or its `EventStore` fails with the same `ComponentNotFoundException`. So no command can be sent and no
  event is ever stored without a recorder.

**No ADR asks for the class.** ADR-0006 says that the application must register a recorder, and D-13 names two
safeguards, the capture test and the upstream record. ADR-0020 does not speak about the start. Both stay true, so
neither changes. The class came from plan 02-09, whose test started an application with nothing registered.

**That test has to change.** It starts exactly the one application that changes, so without the class it fails with "no
exception was thrown" (measured). With the real slices it starts the service. It passes with the class and without it,
and it fails when the capture decorator takes a silent default instead of the missing recorder (measured). It also
switches the Axon Server wiring off, as its neighbours do, because the start now gets further than the first phase and
would look for a server on `localhost:8124`.

**No extra Spring test.** `CommandServiceComponentTest` starts the real application for all of its tests, and one of
them reads that the engine reports to the `DecisionRecordPublisher`. So a real application without its recorder fails
that suite already.

**Examples in CONVENTIONS.md**, each checked in the code:

- own type instead of a JDK type: `ConflictRetryExecutor` alone. It was the only one of the two that stands for a JDK
  type.
- fail fast at startup: the `DecisionRecorder` that the capture decorator looks up. The text says why this happens at
  start: the command service builds its storage engine there. `DecisionCaptureTest` proves it.
- a KDoc that says why the class exists: `ConflictRetryExecutor`. Its KDoc says what its own type prevents.

**Line references.** `ARCHITECTURE.md` and `CONCERNS.md` point to lines of the enhancer file, and the removal moves
them. Four of the six were off already. The table below corrects all six, as `write-codebase-map` asks. It also corrects
the numbers in two pending todos on the retry code: the registration and the class of `ConflictRetryExecutor`, and the
marker of UP-0021. They were last right at `da4b18b1`, which corrected them in the same way.

**Owners.** ADR-0006: capture and the mandatory recorder. ADR-0020: where records are stored. ADR-0029: one purpose for
each artifact. ADR-0028: the generated sections. CONVENTIONS.md: the three rules whose examples change. None of these
rules changes.

**Not touched.** Records of finished work in `.planning/quick/` and `.planning/phases/`. `ConflictRetryExecutor`
stays in the wiring file, because a pending todo of its own moves it. The work plan has no row for this task. No file of
the plan is governed, and no file is deleted or renamed.

**Run in the scratch clone with the final texts:** the 199 unit tests and 13 component tests of `:command-service`, its
detekt tasks for main and test, its Dokka task, `checkStaleSuppressions`, `architectureTest`, `checkUpstreamRecords` and
`spotlessCheck` pass, and `generate-claude-md` changes two lines. Not run: the integration tests, the coverage rules,
the lint and Qodana.

**GSD detectors of plan:pre.** API coverage: `detected: false` on this plan. Assumption delta: skipped,
`phase_unresolved`, because a quick task has no section in the roadmap. Schema gate: no schema file. Security: the
threat model below.
</planning_decisions>

<tasks>

<task type="tracer">
  <name>Task 1: Remove the class and prove that the service still does not start without a recorder</name>
  <files>backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt, .planning/codebase/ARCHITECTURE.md, .planning/codebase/CONCERNS.md, .planning/codebase/CONVENTIONS.md, .claude/CLAUDE.md, .planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md, .planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md</files>
  <read_first>
    - CommandServiceConfigurationEnhancer.kt, the capture decorator and the registration after it
    - DecisionCaptureTest.kt, the test of a missing recorder
    - the section planning_decisions above, for the cases that the SUMMARY names
  </read_first>
  <action>
1. Apply the section patch below to its three files. Change nothing else in them.
2. Make the 12 replacements of the table in the section replacements below, from top to bottom. Each old text stands
   exactly once in its file.
3. Run `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` from
   the root of the lane, without `--auto`. It changes two lines of `.claude/CLAUDE.md`: the row of
   `CommandServiceConfigurationEnhancer` and the constraint on the recorder. When it changes anything else, stop and
   report.
4. Run the checks of verify-before-commit for a Kotlin change on this content: the commands of the verify block below
   and `mise x -- ./gradlew architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain`.
5. Commit the eight files as one commit, with the message
   `refactor(command-service): drop the class that only required a decision recorder at start (quick task 270101-eyx)`.
6. Repeat two trials once with the committed code. Each is a temporary test class of the command service that prints
   the class and the message of every cause. Gradle keeps the printed text in `build/test-results` of the module.
   - Under `src/componentTest`, start a `SpringApplication` of `CommandServiceApplication` and
     `CommandServiceComponentTest.InMemoryStore` with `--axon.axonserver.enabled=false` and `--server.port=0`. An
     initializer adds a `BeanFactoryPostProcessor` that removes the bean definition `decisionRecorderEnhancer`. The
     start fails, and the chain ends with the four causes that planning_decisions names.
   - Under `src/test`, start the configurer of the changed test without its slices. It starts, and its first look-up of
     `CommandGateway` fails with the `ComponentNotFoundException` that names the recorder.

   Delete both classes and never commit them. `git status --porcelain` then lists nothing outside `.planning/quick`.
   When a trial ends in another way, stop and report.
7. Write the SUMMARY. It holds the chain of causes of each trial. It names the one case that changes, an application
   that builds no storage engine at start, and what happens to it now. It also holds the answer to question 5 of
   ADR-0029: the change adds no class, no field that holds state and no helper.

Leave `.planning/STATE.md` to the orchestrator.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:check --console=plain # needs Docker; fails when the service starts without a recorder (DecisionCaptureTest), or when any other test, detekt, Dokka or the coverage rule of the module breaks</automated>
    [VALIDATED: bash -n exit 0]
    <automated>git grep -lF RecorderGuard -- . ':!.planning/quick' ':!.planning/phases' # passes with exit status 1 and no output; status 0 lists each live text that still names the class; any other status means that it did not search [HEAD=0 EXPECT==1 @6ef05722]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- scripts/lint.sh claude-md claude-md-citations # fails when the generated file differs from what the generator writes</automated>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The class is gone, the test starts the service with its real slices and finds the missing recorder as the cause
  of the failure, and the map and `.claude/CLAUDE.md` say so. On the commit the `git grep` ends with 1 and no output,
  and the other commands end with 0. The SUMMARY holds the chains of both trials, and no trial class is left.</done>
</task>

</tasks>

<replacements>

| File | Old text | New text |
| ---- | -------- | -------- |
| `.planning/codebase/ARCHITECTURE.md` | ``the capture decorator, `RecorderGuard`, `ConflictRetryExecutor` `` | ``the capture decorator, `ConflictRetryExecutor` `` |
| `.planning/codebase/ARCHITECTURE.md` | ``- **A `DecisionRecorder` is mandatory:** `RecorderGuard` resolves it at `Phase.EXTERNAL_CONNECTIONS`, so a missing recorder stops startup.`` | ``- **A `DecisionRecorder` is mandatory (ADR-0006):** The capture decorator resolves it when the storage engine is built, which the command service does at start, so a missing recorder stops startup.`` |
| `.planning/codebase/ARCHITECTURE.md` | `CommandServiceConfigurationEnhancer.kt:151` | `CommandServiceConfigurationEnhancer.kt:137` |
| `.planning/codebase/ARCHITECTURE.md` | `CommandServiceConfigurationEnhancer.kt:109` | `CommandServiceConfigurationEnhancer.kt:108` |
| `.planning/codebase/CONCERNS.md` | `CommandServiceConfigurationEnhancer.kt:94,119,147-150` | `CommandServiceConfigurationEnhancer.kt:93,118,133-136` |
| `.planning/codebase/CONCERNS.md` | `CommandServiceConfigurationEnhancer.kt:91-93` | `CommandServiceConfigurationEnhancer.kt:90-92` |
| `.planning/codebase/CONCERNS.md` | `CommandServiceConfigurationEnhancer.kt:177-220` | `CommandServiceConfigurationEnhancer.kt:158-201` |
| `.planning/codebase/CONCERNS.md` | `CommandServiceConfigurationEnhancer.kt:195-210` | `CommandServiceConfigurationEnhancer.kt:176-191` |
| `.planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md` | `CommandServiceConfigurationEnhancer.kt:142-145` | `CommandServiceConfigurationEnhancer.kt:128-131` |
| `.planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md` | `CommandServiceConfigurationEnhancer.kt:177` | `CommandServiceConfigurationEnhancer.kt:158` |
| `.planning/todos/pending/2026-12-20-move-conflictretryexecutor-into-the-command-retry-package.md` | ``(`:177`, registered at `:142-145`)`` | ``(`:158`, registered at `:128-131`)`` |
| `.planning/todos/pending/2026-12-20-remove-the-workarounds-of-up-0018-up-0021-and-up-0026.md` | `CommandServiceConfigurationEnhancer.kt:149` | `CommandServiceConfigurationEnhancer.kt:135` |

</replacements>

<patch>

```diff
--- a/.planning/codebase/CONVENTIONS.md
+++ b/.planning/codebase/CONVENTIONS.md
@@ -97,8 +97,7 @@ the checks that enforce a rule are named where they exist.
 - Use a `fun interface` for a single-method extension point (`DecisionRecorder` in
   `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorder.kt`).
 - Give an infrastructure component its own type instead of registering a JDK type, so no component lookup finds it by
-  accident (`internal class ConflictRetryExecutor : AutoCloseable` and `internal class RecorderGuard` in
-  `CommandServiceConfigurationEnhancer.kt`).
+  accident (`internal class ConflictRetryExecutor : AutoCloseable` in `CommandServiceConfigurationEnhancer.kt`).

 ## Code Style

@@ -301,8 +300,9 @@ the checks that enforce a rule are named where they exist.
   the file is empty or not numeric). `reportProblems` does both (`ProblemReport.kt` in the root package of build-logic),
   and `requiredFile` and `parseJson` name an input file that is missing or is not valid JSON (`InputFiles.kt` beside it).
 - Catch broad exceptions only where a worker must survive, and say why in the `@Suppress` reason
-  (`DecisionRecordPublisher.kt`). Fail fast at startup when a required component is missing (the `RecorderGuard` in
-  `CommandServiceConfigurationEnhancer.kt`).
+  (`DecisionRecordPublisher.kt`). Fail fast at startup when a required component is missing (the `DecisionRecorder`: the
+  capture decorator in `CommandServiceConfigurationEnhancer.kt` looks it up when the storage engine is built, which the
+  command service does at start).

 ## Logging

@@ -353,9 +353,9 @@ the root level (`backend/command-service/src/componentTest/resources/logback-tes
   sentences (detekt `UndocumentedPublic*`, `EndOfSentenceFormat`, `OutdatedDocumentation`). Test sources are exempt,
   but every test class still begins with KDoc that states the behaviour it specifies and the requirements it covers.
 - Say in the KDoc of a class why it exists when its name does not tell: what would go wrong or be missing without it.
-  This concerns above all a workaround, a precaution, an adapter, a wrapper and a test fixture, such as `RecorderGuard`
-  and `AppendBarrier`. A simple class, such as `Created` ("The course was created."), needs no such sentence: it would
-  add only empty words.
+  This concerns above all a workaround, a precaution, an adapter, a wrapper and a test fixture, such as
+  `ConflictRetryExecutor` and `AppendBarrier`. A simple class, such as `Created` ("The course was created."), needs no
+  such sentence: it would add only empty words.
 - Document a decision model's consistency boundary in its class KDoc: which tags, restricted to which event types, and
   what stays outside (`SubscriptionDecision`, `CourseCreationDecision`, `StudentRegistrationDecision`).
 - Never write a slash-star sequence inside a comment, such as a glob of Markdown files in a path, because Kotlin
--- a/backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
+++ b/backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
@@ -19,10 +19,8 @@ import java.util.concurrent.Executors
 import java.util.concurrent.ScheduledExecutorService
 import java.util.concurrent.TimeUnit
 import java.util.concurrent.atomic.AtomicInteger
-import java.util.function.BiConsumer
 import org.axonframework.common.configuration.ComponentDefinition
 import org.axonframework.common.configuration.ComponentRegistry
-import org.axonframework.common.configuration.Configuration
 import org.axonframework.common.configuration.ConfigurationEnhancer
 import org.axonframework.common.lifecycle.Phase
 import org.axonframework.conversion.DelegatingGeneralConverter
@@ -55,7 +53,8 @@ import org.axonframework.messaging.core.interception.HandlerInterceptorRegistry
  *   code (D-26).
  * - [DecisionCaptureEngine] decorates the [EventStorageEngine], so that every command attempt produces a decision
  *   record without any code in a slice (D-13). It reports to the [DecisionRecorder] component, which the application
- *   must register: a missing recorder fails the configuration, so that capture is never silently off.
+ *   must register: the engine cannot be built without one, so the command service does not start and capture is never
+ *   silently off.
  * - [AttemptCounter] is one component that numbers the attempts of a command: the capture advances it when an attempt
  *   ends, and [DecisionReferenceProvider], registered with the [CorrelationDataProviderRegistry], reads it, so that
  *   every event a command appends carries the `commandId` and the `attempt` of the record of the attempt that committed
@@ -79,8 +78,8 @@ class CommandServiceConfigurationEnhancer(private val retry: ConflictRetryProper

     /**
      * Registers the converter, the tag resolver, the idempotency tag decorator, metadata provider and interceptor, the
-     * attempt counter, the decision reference provider and rejection code interceptor, the capture decorator, the guard
-     * that requires a decision recorder at start, the retry executor and the retry decorator.
+     * attempt counter, the decision reference provider and rejection code interceptor, the capture decorator, the retry
+     * executor and the retry decorator.
      *
      * @param registry the registry of the Axon configuration being built
      */
@@ -125,16 +124,6 @@ class CommandServiceConfigurationEnhancer(private val retry: ConflictRetryProper
                 config.getComponent(AttemptCounter::class.java),
             )
         }
-        registry.registerComponent(
-            ComponentDefinition.ofType(RecorderGuard::class.java)
-                .withBuilder { RecorderGuard() }
-                .onStart(
-                    Phase.EXTERNAL_CONNECTIONS,
-                    BiConsumer<Configuration, RecorderGuard> { config, _ ->
-                        config.getComponent(DecisionRecorder::class.java)
-                    },
-                ),
-        )
         registry.registerComponent(
             ComponentDefinition.ofType(ConflictRetryExecutor::class.java)
                 .withBuilder { ConflictRetryExecutor() }
@@ -160,13 +149,6 @@ class CommandServiceConfigurationEnhancer(private val retry: ConflictRetryProper
     }
 }

-/**
- * Exists only to carry the start handler that requires a [DecisionRecorder]. Without it an application that builds no
- * storage engine at start would start without a recorder, because the decision capture asks for the recorder only when
- * the engine is first built.
- */
-internal class RecorderGuard
-
 /**
  * The threads that run delayed retries of conflicting commands, owned by the Axon configuration and closed with it.
  *
--- a/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt
+++ b/backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt
@@ -1,11 +1,13 @@
 // SPDX-License-Identifier: MIT
 package io.github.aanbrn.courses.command

+import io.axoniq.framework.axonserver.connector.configuration.AxonServerConfigurationEnhancer
 import io.github.aanbrn.courses.command.capture.DecisionRecord
 import io.github.aanbrn.courses.command.capture.DecisionRecorder
 import io.github.aanbrn.courses.command.fixtures.ArrivalBarrier
 import io.github.aanbrn.courses.command.fixtures.CollectingDecisionRecorder
 import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
+import io.github.aanbrn.courses.command.fixtures.registerCommandSlices
 import io.github.aanbrn.courses.command.fixtures.shouldHaveAppended
 import io.github.aanbrn.courses.contracts.commands.CreateCourse
 import io.github.aanbrn.courses.contracts.commands.CreateCourseRejection
@@ -141,12 +143,15 @@ class DecisionCaptureTest {
     }

     @Test
-    fun `an application without a decision recorder does not start, so capture is never silently off`() {
+    fun `the command service does not start without a decision recorder, so capture is never silently off`() {
         val configurer =
             EventSourcingConfigurer.create().componentRegistry { registry ->
+                registry.disableEnhancer(AxonServerConfigurationEnhancer::class.java)
                 registry.registerEnhancer(CommandServiceConfigurationEnhancer())
                 registry.registerComponent(EventStorageEngine::class.java) { InMemoryEventStorageEngine() }
             }
+        // The slices make the start build the storage engine, as the start of the Spring application does.
+        configurer.registerCommandSlices()

         val failure = shouldThrow<LifecycleHandlerInvocationException> { configurer.start() }

```

</patch>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Command -> decision record | The record is the only trace of a rejected or conflicting command |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-270101-eyx-01 | Repudiation | The capture decorator: a service that handles commands without recording them | medium | mitigate | The decorator looks the recorder up with `getComponent`, which throws, so no storage engine exists without one. `DecisionCaptureTest` starts the service with its real slices and fails when the lookup gets a silent default |
| T-270101-eyx-02 | Tampering | Another instruction in `.claude/CLAUDE.md` changes unseen when the file is generated | low | mitigate | Step 3 of Task 1 stops when the generator changes more than the two lines, and the `claude-md` lint step compares the file with the generator |
| T-270101-eyx-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
After the commit of Task 1, in this order:

1. `scripts/qodana.sh` once, because Kotlin sources changed. It needs Docker and analyses the committed HEAD.
2. `git diff --name-only origin/main... -- . ':!.planning/quick' ':!.planning/STATE.md'` lists exactly the eight files
   of `files_modified`.
3. The whole `mise x -- scripts/lint.sh` after the last commit and before the push, as verify-before-commit says.

Every command ends with 0. Run one Gradle build at a time, with `--no-watch-fs`. Never restart or reconfigure colima or
Docker: when a check cannot reach it, stop and report.
</verification>

<success_criteria>
- Whoever reads the wiring of the command service meets no class that only asks for a recorder.
- Whoever starts the command service without a recorder gets a failure at start that names the missing recorder.
- Whoever reads the SUMMARY knows the one kind of application that now starts, and how it fails later.
</success_criteria>

<output>
Create `.planning/quick/270101-eyx-recorderguard-is-gone-from-the-command-s/270101-eyx-SUMMARY.md` when done.
</output>
