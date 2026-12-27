---
phase: quick-261227-tjk
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
  - .planning/todos/completed/2026-12-25-record-the-type-of-the-original-failure-instead-of-completio.md
files_deleted:
  - .planning/todos/pending/2026-12-25-record-the-type-of-the-original-failure-instead-of-completio.md
autonomous: true
requirements: [DEMO-01]

must_haves:
  truths:
    - "When a command fails with something other than a DCB conflict and the failure arrives through a composed CompletableFuture stage, the decision record names the type and the message of the original failure"
    - "A CompletionException without a cause still gives a record, which names that exception and its message"
    - "The unit of work raises the same failure instance as before, and a conflict is recorded as before"
    - "DecisionRecorded stays version 1: its class, its golden file and ADR-0023 are unchanged, and the summary gives the reason"
    - "The todo lies in .planning/todos/completed with its outcome"
  artifacts:
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt"
      provides: "outcomeOf, which names the original failure"
      contains: "firstOrNull { it !is CompletionException } ?: error"
    - path: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt"
      provides: "The test that fails before the change and the test of a wrapper without a cause"
      contains: "a failure that arrives through a composed stage is recorded as the original failure and re-raised"
    - path: ".planning/todos/completed/2026-12-25-record-the-type-of-the-original-failure-instead-of-completio.md"
      provides: "The closed todo"
      contains: "status: completed"
  key_links:
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt"
      via: "outcomeOf builds Failed from the original failure"
      pattern: "Outcome\\.Failed\\(original\\.javaClass\\.simpleName, original\\.message\\)"
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt"
      to: "backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt"
      via: "toEvent copies failureType of the failed outcome into the event, unchanged"
      pattern: "Outcome\\.Failed\\)\\?\\.failureType"
---

<objective>
When a command fails for a technical reason, the diagnostics event `DecisionRecorded` should say what failed. Today it
says `CompletionException` for every failure of the event store, because Java wraps a failure in that exception as soon
as another `CompletableFuture` stage follows it. The name of the wrapper tells a reader nothing.

This plan lets the capture look through the wrapper before it reads the type and the message.

Purpose: the record keeps the promise of its KDoc, "the simple class name of the failure" (DEMO-01, ADR-0020).
Output: three changed lines in `outcomeOf`, two new tests, the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-25-record-the-type-of-the-original-failure-instead-of-completio.md
@backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
@backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
@docs/adr/0023-event-catalogue-and-versioning.md
@.claude/skills/verify-before-commit/SKILL.md
</context>

<planning_facts>
Everything here was measured at planning on a scratch copy of commit 312d6b83 with Axon Framework 5.4.3.

1. **What reaches `outcomeOf`.** The unit of work hands its error handler the failure as the last stage saw it:

   | How the attempt fails                                          | What `outcomeOf` receives                                   |
   | -------------------------------------------------------------- | ----------------------------------------------------------- |
   | The handler throws, or returns a failed future directly        | the failure itself                                          |
   | Sourcing, `appendEvents` or `commit()` of the store fails      | `CompletionException`, whose cause is the failure           |
   | One or several composed stages follow the failure              | the same, one wrapper: Java does not wrap a wrapper again   |
   | A `CompletionException` without a cause, composed or not       | that exception                                              |
   | A handler blocks with `get()` inside a stage                   | `CompletionException`, then `ExecutionException`, then the failure |

   So every failure of the event store is recorded as `CompletionException` today. The last row happens nowhere: no
   handler and no slice blocks on a future.
2. **Why not `FutureUtils.unwrap`.** It returns `null` for a wrapper without a cause, although Axon declares its result
   as never null. Used as it is, it makes `outcomeOf` throw, the unit of work only logs that, and the attempt has no
   record at all (the second new test then fails with `NoSuchElementException`). With an elvis operator behind it the
   build fails, because Kotlin trusts Axon's declaration and `-Werror` rejects the operator as useless.
3. **What is used instead.** The file already has `causeChain()`. The first entry of the chain that is no
   `CompletionException` is the original failure, and when there is none the error itself is recorded. The original
   failure keeps its own cause, which is not looked at: a failed commit on Axon Server stays an `EventStoreException`.
4. **The change was tried.** Before it exactly one of the eight tests of `DecisionCaptureEngineTest` fails, the one with
   the composed stage: `expected:<IllegalStateException> but was:<CompletionException>`. After it the command of Task 1,
   step 5, passes in about two minutes.
</planning_facts>

<event_version_decision>
**`DecisionRecorded` stays version 1** (ADR-0023, versioning policy).

The policy asks for a new version when a field is removed, renamed or retyped, becomes required, or changes its meaning.
None of that happens. `failureType` is documented as "the simple class name of the failure" since version 1, and the
wrapper's name was a wrong value under that meaning. The fix makes new events match the meaning; it does not change it.

A version 2 would not help a reader either. It needs an upcaster for the old events, and an old event holds nothing from
which the lost type could be restored. An old event with `CompletionException` stays readable and means that the type of
the failure was not recorded. Nothing reads the field yet: the projection comes in Phase 4.

So the event class, `DecisionRecorded-v1.json` and both ADRs stay as they are.
</event_version_decision>

<ownership>
The review questions of ADR-0029, for each artifact:

- `DecisionCaptureEngine.kt` turns the end of an attempt into its outcome, so finding the original failure belongs here.
  It reuses `causeChain()` of the same file. The conflict branch and the conflict test are out of scope: their todo
  waits for Axon Framework 5.5.0.
- `DecisionRecord.kt` and `DecisionRecorded.kt` own what `failureType` means. Their KDoc is right and stays.
- `DecisionCaptureEngineTest.kt` specifies how the engine classifies a failure, so both tests belong here.
- ADR-0020 owns the decision record and ADR-0023 the event versions. This plan applies both and changes neither.
</ownership>

<detector_outcomes>
- API coverage: ran on the description of the item, `detected: false`. No external API is integrated, so no COVERAGE.md.
- Assumption delta: ran, `skipped` with the reason `phase_unresolved`, because a quick item has no roadmap section.
- Schema gate: no file of a listed ORM is in `files_modified`, so no push task.
</detector_outcomes>

<blocks>
**Block A**, the branch of `outcomeOf` without a conflict:

```kotlin
        return if (conflict == null) {
            // A composed stage wraps the failure in a CompletionException; one without a cause is itself the failure.
            val original = error.causeChain().firstOrNull { it !is CompletionException } ?: error
            DecisionRecord.Outcome.Failed(original.javaClass.simpleName, original.message)
        } else {
```

**Block B**, in the place of the test `a failure that is no conflict is recorded with its type and its message, each in
its own field`:

```kotlin
    @Test
    fun `a failure that is no conflict is recorded with its type and its message, each in its own field`() {
        failAfterSourcing(CompletableFuture.failedFuture(IllegalStateException("store: unreachable")))

        (val failureType, val message) =
            recorder.records.single().outcome.shouldBeInstanceOf<DecisionRecord.Outcome.Failed>()
        failureType shouldBe "IllegalStateException"
        message shouldBe "store: unreachable"
    }

    @Test
    fun `a failure that arrives through a composed stage is recorded as the original failure and re-raised`() {
        val failure = IllegalStateException("store: unreachable")

        val raised = failAfterSourcing(CompletableFuture.failedFuture<Unit>(failure).thenApply {})

        recorder.records.single().outcome shouldBe
            DecisionRecord.Outcome.Failed("IllegalStateException", "store: unreachable")
        raised.cause shouldBeSameInstanceAs failure
    }

    @Test
    fun `a wrapper without a cause is recorded with its own type and message`() {
        failAfterSourcing(CompletableFuture.failedFuture(CompletionException("store: unreachable", null)))

        recorder.records.single().outcome shouldBe
            DecisionRecord.Outcome.Failed("CompletionException", "store: unreachable")
    }

    /**
     * Sources through [engine] in a unit of work that then ends with [failed], and returns the failure of the unit of
     * work.
     */
    private fun failAfterSourcing(failed: CompletableFuture<Unit>): Throwable {
        val condition = SourcingCondition.conditionFor(EventCriteria.havingTags(Tag.of(Tags.COURSE, course.toString())))
        return shouldThrow<ExecutionException> {
            application.unitOfWorkFactory
                .create()
                .executeWithResult { context ->
                    engine.source(condition, context)
                    failed
                }
                .get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        }
    }
```
</blocks>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: Record the original failure of a command instead of the wrapper of a composed stage</name>
  <files>backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt</files>
  <precondition>Docker runs (`docker info` exits 0), because `:command-service:check` starts Axon Server through Testcontainers.</precondition>
  <read_first>
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt, the imports and lines 258 to 370
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt, whole
    - .claude/skills/verify-before-commit/SKILL.md, sections 2, 4, 5 and 6
    - the planning facts and the blocks above
  </read_first>
  <behavior>
    - A failure that arrives through a composed stage is recorded with its own type and message, and the unit of work
      raises that same instance. Fails before the change.
    - A `CompletionException` without a cause is recorded with its own type and message. Passes before and after the
      change; it fails when `FutureUtils.unwrap` is used as it is.
    - A failure that arrives directly is recorded as before.
  </behavior>
  <action>
1. Test first. In `DecisionCaptureEngineTest.kt` put Block B in the place of the last test. The body of that test moves
   into the helper; its assertions stay. Add the imports of `shouldBeSameInstanceAs` (Kotest matchers, types) and
   `CompletionException`. In the class KDoc replace the last sentence of the second paragraph, `A failure that is no
   conflict is recorded by its type and message.`, by `A failure that is no conflict is recorded by its type and message,
   without the wrapper that a composed stage adds.`
2. Run `mise x -- ./gradlew :command-service:test --tests '*DecisionCaptureEngineTest*' --console=plain`. Exactly one of
   eight tests must fail, the one with the composed stage, because the record names `CompletionException`. Keep the
   test name and the message for the SUMMARY. If it passes, or another test fails, stop and report.
3. In `DecisionCaptureEngine.kt` change the branch without a conflict as in Block A and import `CompletionException`.
   Change nothing else: not the conflict branch, not `diagnose`, not what is rethrown. Do not use `FutureUtils.unwrap`
   here (planning fact 2). Add no `UPSTREAM` marker, because the code walks its own cause chain and works around nothing.
4. Run the command of step 2 again. All eight tests pass.
5. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the checks of `verify-before-commit`, section 2:
   `mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain`.
   Fix a finding at its cause, without a suppression or a baseline.
6. Commit both files together as `fix(command-service): record the original failure instead of its wrapper`. The failing
   test gets no commit of its own, because every commit has to pass the checks.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:test --tests '*DecisionCaptureEngineTest.a failure that arrives through a composed stage*' --console=plain</automated>
    <fails_when>non-zero exit, with "No tests found for given includes" when the test is missing or "FAILED" after its name</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew :command-service:test --tests '*DecisionCaptureEngineTest.a wrapper without a cause*' --console=plain</automated>
    <fails_when>non-zero exit, with "No tests found for given includes" when the test is missing or "FAILED" after its name</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>git diff --exit-code 312d6b83 -- backend/contracts backend/serialization-jackson docs/adr</automated>
    <fails_when>non-zero exit, which prints a changed event class, golden file or ADR</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The test with the composed stage failed before the change for the stated reason and passes after it, a wrapper without a cause has a record, every check of step 5 passes, the event class, the golden files and the ADRs are unchanged, and both files are committed.</done>
</task>

<task type="auto">
  <name>Task 2: Close the todo and lint the committed tree</name>
  <files>.planning/todos/completed/2026-12-25-record-the-type-of-the-original-failure-instead-of-completio.md</files>
  <read_first>
    - .planning/todos/completed/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md, its front matter and Outcome
    - .claude/skills/verify-before-commit/SKILL.md, sections 3, 4 and 7
  </read_first>
  <action>
1. Move the todo `2026-12-25-record-the-type-of-the-original-failure-instead-of-completio.md` from
   `.planning/todos/pending/` to `.planning/todos/completed/` with `git mv`. Add `completed: 2026-12-27` and
   `status: completed` at the end of its front matter, and a section `Outcome` in the form of the read example. It says
   which failures were recorded wrongly (every failure of the store), what is recorded now, that a wrapper without a
   cause is recorded as itself and why `FutureUtils.unwrap` does not cover it, and that the event stays version 1 with
   the reason from the event version decision above.
2. Commit it as `docs(todo): close the todo on the type of the original failure`. Leave `.planning/STATE.md` alone: the
   orchestrator updates it.
3. Run `mise x -- scripts/lint.sh`. Do not run Qodana: the orchestrator runs it on the merged branch of the batch.
4. In the SUMMARY give: the event version decision with its reason; the failing test of Task 1, step 2, with its
   message; the Verification list of `verify-before-commit`, section 7; and two observations for the orchestrator.
   First, `ConflictRetry.kt` calls `FutureUtils.unwrap` in `attempt` and in `relay`. Planning dispatched through
   `ConflictRetryingCommandBus` a failure that is a `CompletionException` without a cause, and the caller got a
   `NullPointerException` instead of it. That is a defect of its own and not part of this item. Second, the line numbers
   of `DecisionCaptureEngine.kt` in `.planning/codebase/ARCHITECTURE.md`, `CONCERNS.md` and the pending todo on the DCB
   conflict test are off by one to three lines, and `CONVENTIONS.md` recommends `FutureUtils.unwrap` without the case of
   a missing cause. All of them are out of scope here.
  </action>
  <verify>
    <automated>test ! -e .planning/todos/pending/2026-12-25-record-the-type-of-the-original-failure-instead-of-completio.md && grep -qx 'status: completed' .planning/todos/completed/2026-12-25-record-the-type-of-the-original-failure-instead-of-completio.md # [HEAD=error:1 EXPECT==present @312d6b83]</automated>
    <fails_when>non-zero exit: the todo is still pending or is not marked completed</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- scripts/lint.sh</automated>
    <fails_when>non-zero exit, with the failed steps in the result lines</fails_when>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>The todo is in `completed/` with its outcome, `scripts/lint.sh` passes, and the SUMMARY holds the event version decision with its reason and the two observations.</done>
</task>

</tasks>

<threat_model>
ASVS level 1, block on high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| command service to the event store | The published decision record leaves the service, and later projections and the explorer read it |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-quick-tjk-01 | Information disclosure | `Outcome.Failed.message` | medium | mitigate | The message of a failure may echo a payload (ADR-0020). It stays in the in-process record as before: `toEvent` copies `failureType` only, and `DecisionRecordPublisherTest` asserts that no published event holds the text of a message |
| T-quick-tjk-02 | Repudiation | `outcomeOf`, a failed attempt without a record or with a misleading one | medium | mitigate | An exception in `outcomeOf` would be swallowed by the unit of work and the record lost. Both new tests cover it: the wrapped failure and the wrapper without a cause |
| T-quick-tjk-03 | Information disclosure | `failureType`, the class name of the original failure | low | accept | ADR-0020 decided to store the simple class name of a failure; a class name holds no payload |
| T-quick-tjk-SC | Tampering | npm/pip/cargo installs | high | mitigate | The plan installs no package and changes no dependency, so nothing reaches the gate |
</threat_model>

<verification>
- The test with the composed stage fails on the old `outcomeOf` and passes on the new one.
- `:command-service:check` passes, with the unit, component and integration suites, detekt, Dokka and the coverage rule.
- Both architecture suites, `:koverVerify`, `:checkCoverageTiers`, `spotlessCheck` and `scripts/lint.sh` pass. The orchestrator runs Qodana.
- `backend/contracts`, `backend/serialization-jackson` and `docs/adr` equal commit 312d6b83.
</verification>

<success_criteria>
- `DecisionRecorded` names the original failure for every failure that a composed stage wraps.
- A wrapper without a cause has a record, and no command gets another outcome or another error than before.
- The event stays version 1, and the summary says why.
- The todo is completed.
</success_criteria>

<output>
Create `.planning/quick/261227-tjk-the-diagnostics-event-decisionrecorded-names-the-failure-tha/261227-tjk-SUMMARY.md` when done
</output>
