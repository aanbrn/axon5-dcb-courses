---
phase: quick-261225-usm
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherEdgesTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt
  - docs/adr/0020-decision-records-as-diagnostic-events.md
  - docs/catalogues/rejection-codes.md
  - .planning/todos/completed/2026-12-20-move-attemptcounter-out-of-decisioncaptureengine-kt-and-type.md
  - .planning/todos/completed/2026-12-20-specify-in-one-test-class-that-a-rejection-code-reaches-the.md
  - .planning/todos/pending/2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md
files_deleted:
  - .planning/todos/pending/2026-12-20-move-attemptcounter-out-of-decisioncaptureengine-kt-and-type.md
  - .planning/todos/pending/2026-12-20-specify-in-one-test-class-that-a-rejection-code-reaches-the.md
autonomous: true
requirements: [DEMO-01, TEST-08]

estimate:
  tokens: 45000
  raw_tokens: 90000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "AttemptCounter is declared in capture/AttemptCounter.kt with the KDoc and body it had, and DecisionCaptureEngine.kt declares only the engine, its draft and their private helpers"
    - "A failed attempt that is no conflict is recorded as Outcome.Failed with the simple class name of the failure in failureType and its message in message, and a test of the engine reads both"
    - "DecisionRecordPublisher copies failureType into the event and takes no text apart; no message of a failure reaches the event or a log line"
    - "The DecisionRecorded event, its version and its golden file are unchanged"
    - "How a returned rejection code reaches the decision record is specified, among the unit tests, in DecisionRecordCoreTest only: a business rejection, a reused idempotency key, and a retry after a conflict whose own record has no code"
    - "DecisionReferenceTest specifies only the reference from an event to its decision record and reads no rejection code"
    - "No tested behaviour is lost: the three mutations of planning fact 4 fail in DecisionRecordCoreTest as they failed in DecisionReferenceTest, and the capture package misses no more lines and branches in Kover than before (7 and 14)"
  artifacts:
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt"
      provides: "The component that numbers the attempts of a command"
      contains: "class AttemptCounter(private val capacity: Int = DEFAULT_CAPACITY)"
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt"
      provides: "The typed failed outcome"
      contains: "data class Failed(val failureType: String, val message: String?) : Outcome"
    - path: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt"
      provides: "The one unit specification of the rejection code on a record"
      contains: "a key reused for another payload reaches the record as idempotency-key-reused"
    - path: "docs/catalogues/rejection-codes.md"
      provides: "The generated catalogue, which names the moved tests under their new class"
      contains: "DecisionRecordCoreTest: a rejected registration records the code of its rejection"
  key_links:
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt"
      via: "outcomeOf builds Failed from the class name and the message of the error"
      pattern: "Outcome\\.Failed\\(error\\.javaClass\\.simpleName, error\\.message\\)"
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt"
      via: "toEvent reads the field failureType of Failed"
      pattern: "Outcome\\.Failed\\)\\?\\.failureType"
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt"
      via: "the unchanged import, because the package stays the same"
      pattern: "import io\\.github\\.aanbrn\\.courses\\.command\\.capture\\.AttemptCounter"
---

<objective>
Give each piece of the decision capture one place: the attempt counter its own file, the failure of an attempt a typed
outcome instead of a text that is built on one side and parsed on the other, and the rejection code of a record one test
class.

Purpose: items T-83 and T-100 of the ADR-0029 audit. A file name that states one of two components, a text format known
on both sides, and a behaviour specified twice each break a review question of ADR-0029.

Output: `AttemptCounter.kt`, `Outcome.Failed(failureType, message)`, a `DecisionRecordCoreTest` that owns the rejection
code, and the two closed todos. This is a refactoring: no command, event, log line or stored value changes.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-move-attemptcounter-out-of-decisioncaptureengine-kt-and-type.md
@.planning/todos/pending/2026-12-20-specify-in-one-test-class-that-a-rejection-code-reaches-the.md
@.claude/skills/verify-before-commit/SKILL.md

No CONTEXT.md exists for a quick item, so the plan cites no decision of its own phase. The line numbers below are those
of HEAD b016fc60, and they agree with the two todos. Every fact below was measured at planning on a scratch clone of
that commit.
</context>

<planning_facts>
1. **The whole change was tried at planning.** The code of the three tasks, the ADR edit and the regenerated catalogue
   passed `:command-service:check` (with the component and integration suites on Testcontainers), both architecture
   suites, `:koverVerify`, `:checkCoverageTiers`, `checkAdrs` and `spotlessCheck` in one run of 3.5 minutes. Qodana was
   not run; the orchestrator runs it once on the merged branch.
2. **No test pins the engine's failed outcome today.** Line 321 of `DecisionCaptureEngine.kt`, which builds it, is not
   covered by any suite. The publisher tests build the outcome themselves. Task 1 therefore adds one test of the engine.
3. **The shape of `Failed`.** `failureType: String` has the name of the event field it feeds. `message: String?` is
   nullable, because `Throwable.message` is. The old text wrote the word `null` instead. Nobody parses the message.
4. **What the tests of the rejection code protect.** Each mutation was applied alone to the code before and after the
   change, and `:command-service:test` ran on it:

   | Mutation                                                                        | Fails before, in `DecisionReferenceTest`                   | Fails after, in `DecisionRecordCoreTest`          |
   | ------------------------------------------------------------------------------- | ---------------------------------------------------------- | ------------------------------------------------- |
   | A: `RejectionCodeInterceptor` is not registered                                 | the rejected command, the reused key, the retried loser    | the rejected registration, the reused key, the retry |
   | B: `RejectionCodeInterceptor` is registered after the idempotency interceptor   | the reused key                                             | the reused key                                    |
   | C: `finish` records no code when `attempts.peek(commandId)` is greater than 1 before it calls `next` | the retried loser                     | the retry                                         |

   The retried loser is why two of the assertions in the test of the interleaved creations (`:84`, `:88`) must move too,
   and not only the tests at `:92` and `:103`.
5. **The retry needs no thread pool.** `AppendBarrier` holds an append with a composed future, so two commands sent one
   after the other from the test thread both decide before either appends. `ArrivalBarrier(parties = 2)`, two
   registrations of one student and `commandGateway.send` give exactly one conflict and one retry. Nothing of
   `createConcurrently` is copied.
6. **The catalogue changes.** `docs/catalogues/rejection-codes.md` lists every test that references a rejection
   constant, so the moved tests appear under their new class, and `CatalogueArchitectureTest` fails until the page is
   regenerated.
7. **Coverage.** The Kover report counted 231 of 238 lines and 104 of 118 branches of the capture package before, and
   232 of 238 lines and 104 of 116 branches after.
</planning_facts>

<ownership>
The answers to the review questions of ADR-0029, for each whole artifact:

- `AttemptCounter.kt` (new): one component, the numbering of the attempts of a command. Its KDoc moves with it
  unchanged.
- `DecisionCaptureEngine.kt`: the capture around the conditional append. `DecisionDraft`, the facts of one attempt, and
  the private helpers have no other user and the same reason to change, so they stay. The conflict test at `:203`,
  `:319` and `:409` belongs to another todo, which waits for Axon Framework 5.5.0, and is not touched.
- `DecisionRecord.kt`: the owner of the outcome. `failureType` and `message` are named and documented there only.
- `DecisionRecordPublisher.kt`: the publication. It maps fields and knows no text format any more. ADR-0020 owns that a
  message, which may echo a payload, never reaches an event, and ADR-0023 owns the event version, which does not change.
- `DecisionCaptureEngineTest.kt`: the tests of the engine itself. How the engine classifies a failure, a conflict or
  any other, belongs here and not in `DecisionRecordCoreTest`, whose KDoc says that it pins exactly the values the
  publisher stores; the message is not stored.
- `DecisionRecordCoreTest.kt`: the values of the record core, the rejection code included.
- `DecisionReferenceTest.kt`: the reference from an event to its record. Its KDoc stops naming a second link.
- `DecisionRecordPublisherTest.kt` and the two integration tests that read a rejection code
  (`DecisionRecordIntegrationTest`, `CommandServiceIntegrationTest`) stay as they are: they specify the published event
  and the store, not how the code reaches the record.
- `docs/adr/0020-decision-records-as-diagnostic-events.md`: its Confirmation names which test pins what, so it follows.
- `docs/catalogues/rejection-codes.md`: generated, never edited by hand.

`CommandServiceConfigurationEnhancer.kt` needs no edit, because the package of `AttemptCounter` stays the same.
</ownership>

<detector_outcomes>
- API coverage: considered, `detected: false` for the description of this item; no external API is integrated, so no
  COVERAGE.md.
- Assumption delta: considered, does not fire: a quick item has no roadmap section, and nothing changes from one case to
  several.
- Schema push: considered, does not fire: no schema file of a listed ORM is in scope.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: A failed attempt carries its type and its message from the engine to the published event</name>
  <files>backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherEdgesTest.kt</files>
  <precondition>Docker runs (`docker info` exits 0), because `:command-service:check` starts Axon Server through Testcontainers.</precondition>
  <read_first>
    - the three main files and the three test files above, each whole
    - docs/adr/0020-decision-records-as-diagnostic-events.md, the bullet "The event" of Decision Outcome
    - .claude/skills/verify-before-commit/SKILL.md, sections 2, 4, 5 and 6
    - planning facts 2 and 3 above
  </read_first>
  <action>
1. In `DecisionRecord.kt` give `Outcome.Failed` two properties in place of `reason`: `failureType` of type `String` and
   `message` of type nullable `String`. Document `failureType` as the simple class name of the failure, and `message` as
   the message of the failure, which may echo a payload (ADR-0020), `null` when the failure has none. Do not name the
   publisher or the event there, because the record does not depend on them.
2. In `outcomeOf` of `DecisionCaptureEngine.kt` build the outcome from the simple class name of the error and its
   message as two arguments. Keep the statement on one line, so that no line above the counter moves. Change nothing
   else in the function, the conflict branch included.
3. In `toEvent` of `DecisionRecordPublisher.kt` fill the event field `failureType` from the property of the same name of
   the failed outcome, with the safe cast that is there and without any operation on text. Change nothing else in the
   file: the log lines keep the size of the batch and the type of the failure.
4. In `DecisionCaptureEngineTest.kt`, after the test of the conflict that is still not readable after the last read, add
   the test `a failure that is no conflict is recorded with its type and its message, each in its own field`. In a unit
   of work of `application.unitOfWorkFactory` source through `engine` with the context, for any criteria on the `course`
   tag, and return a failed future with an `IllegalStateException` whose message is `store: unreachable`; the colon
   shows that the message is stored whole. The failed future must be the one the unit of work gets, not a stage composed
   on the stream, because Java wraps the failure of a composed stage in a `CompletionException`. Expect the
   `ExecutionException` with `shouldThrow`, take the single record, and assert with `shouldBeInstanceOf` that its
   outcome is a `Failed`. Read both properties by name, in the destructuring form that the neighbouring tests use, and
   compare them with `IllegalStateException` and the message. Reading them by name also gives `message` a user, which
   Qodana needs, since no production code reads it. Add to the second paragraph of the class KDoc the sentence
   `A failure that is no conflict is recorded by its type and message.`
5. Adapt the two places that build the outcome in the publisher tests, with the same type and the same message as two
   arguments. Every assertion stays as it is, above all that the event carries `IllegalStateException` and that no
   published event holds the typed name.
6. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the checks of `verify-before-commit`, section 2:
   `mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain`.
   Commit the six files as
   `refactor(command-service): carry the type and the message of a failed attempt as fields`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:test --tests '*DecisionCaptureEngineTest.a failure that is no conflict*' --console=plain # HEAD: fails, no test matches the filter</automated>
    <automated>mise x -- ./gradlew :command-service:test --tests '*DecisionRecordPublisher*Test' --console=plain</automated>
    <automated>test "$(grep -c 'substringBefore' backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt)" -eq 0 # [HEAD=1 EXPECT==0 @b016fc60]</automated>
    <automated>git diff --exit-code b016fc60 -- backend/contracts/events backend/serialization-jackson</automated>
  </verify>
  <done>The new engine test and both publisher test classes pass, the publisher holds no text operation on the outcome, the contracts and the golden files are byte-identical to HEAD, every check of step 6 passes, and the six files are committed.</done>
</task>

<task type="auto">
  <name>Task 2: Move AttemptCounter into its own file and close its todo</name>
  <files>backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt, .planning/todos/completed/2026-12-20-move-attemptcounter-out-of-decisioncaptureengine-kt-and-type.md, .planning/todos/pending/2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md</files>
  <read_first>
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt:355-422
    - .planning/todos/completed/2026-12-20-share-one-validity-rule-between-coursename-and-studentname.md, its front
      matter
    - .planning/todos/pending/2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md
  </read_first>
  <action>
1. Create `AttemptCounter.kt` in the same package with the SPDX line and the package line, and move the class with its
   KDoc there, lines 360 to 407 of the engine file, without changing a character. It needs no import. In the engine file
   leave one blank line between `DecisionDraft` and `causeChain`. No import changes, neither there nor in the enhancer
   or the tests. Every line of the engine file above the cut keeps its number, which other documents cite.
2. Move the todo `2026-12-20-move-attemptcounter-out-of-decisioncaptureengine-kt-and-type.md` from
   `.planning/todos/pending/` to `.planning/todos/completed/` with `git mv`, and add the lines `completed: 2026-12-25`
   and `status: completed` at the end of its front matter, as the completed todos have them.
3. The pending todo on the DCB conflict test cites two lines that this change moved. In its front matter and in its
   Problem section replace `DecisionCaptureEngine.kt:409` and the `:409` of the text with the new line of `causeChain`
   (360), and `DecisionCaptureEngineTest.kt:192` with the new line of the private `causeChain` of that test (Task 1
   moved it by the length of the new test; read it with `grep -n`). Change nothing else in it: its work is out of scope.
4. Run the command of Task 1, step 6, again, then commit as
   `refactor(command-service): move AttemptCounter into its own file`. Leave `.planning/STATE.md` alone: its list of
   pending todos belongs to the orchestrator.
  </action>
  <verify>
    <automated>old="$(git show b016fc60:backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt)" && diff <(sed -n '360,407p' <<<"$old") <(sed -n '4,51p' backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt) # HEAD: the new file is missing, so diff fails</automated>
    <automated>test "$(grep -cE '^(internal |private )?(data )?(class|object|interface) AttemptCounter' backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt)" -eq 0 # [HEAD=1 EXPECT==0 @b016fc60]</automated>
    <automated>mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
  </verify>
  <done>`AttemptCounter.kt` holds the class exactly as it was, the engine file declares it no more, the todo is in `completed/`, the two moved line numbers in the pending conflict todo point at `causeChain` again, every check passes, and the change is committed.</done>
</task>

<task type="auto">
  <name>Task 3: Specify the rejection code of a record in DecisionRecordCoreTest only and close the todo</name>
  <files>backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt, docs/catalogues/rejection-codes.md, docs/adr/0020-decision-records-as-diagnostic-events.md, .planning/todos/completed/2026-12-20-specify-in-one-test-class-that-a-rejection-code-reaches-the.md</files>
  <read_first>
    - both test files, whole
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt (`send`, `commandGateway`, `inMemory`)
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/ArrivalBarrier.kt
    - docs/adr/0020-decision-records-as-diagnostic-events.md, the front matter, Confirmation and the end of More
      Information
    - planning facts 4 to 7 above
  </read_first>
  <action>
1. In `DecisionRecordCoreTest`, after the test that a committed registration records no rejection code, add three tests:
   - `a rejected registration records the code of its rejection`: register a student twice, expect
     `RegisterStudentRejection.STUDENT_ALREADY_REGISTERED`, and compare the code of the last record with the constant
     `REJECTION_CODE` of the companion. It replaces the first half of the test at `DecisionReferenceTest.kt:92`; the
     other half, a committed command without a code, is already the test before it.
   - `a key reused for another payload reaches the record as idempotency-key-reused`: the test at
     `DecisionReferenceTest.kt:103`, moved as it is.
   - `a rejection after a conflict is on the record of the retry and not on the record of the conflict`, as
     planning fact 5 says. Close the application of the setup and start one in memory with the same recorder and an `appendBarrier` of two
     parties, as `DecisionCaptureTest` replaces its application for one test. Send the same registration twice through
     `commandGateway` with `CommandServiceFixture.keyed` and a fresh key each, without waiting between them, then wait
     for both results. Expect one `Registered`, one conflict record without a code, and `REJECTION_CODE` on attempt 2 of
     the command that conflicted.
2. Give the private `register` of that class the optional parameters `name` and `key` that the one of
   `DecisionReferenceTest` has. In the class KDoc say that the rejection code is the one a command returns and that it
   reaches the record of the attempt that rejected it.
3. In `DecisionReferenceTest` remove the two moved tests. In the test of the interleaved creations keep that the retried
   loser has an attempt 2 whose outcome is `NothingAppended`, and drop the two assertions on the code. Reduce `register`
   to the student and an optional key, because the name was varied only by a moved test. Remove the imports without a
   user. Rewrite the first paragraph of the class KDoc as the one link that is left: every event a command appends names
   the record of the attempt that committed it through the metadata `commandId` and `attempt`, without carrying the
   record, and the event that publishes a record names none. Cite D-04 only. Nothing in the file reads or names the code
   of a record any more.
4. In the Confirmation of ADR-0020 change the sentence on the two test classes: `DecisionRecordCoreTest` pins the
   knowledge marker and the rejection code, the codes of a reused key and of a retried attempt included, and
   `DecisionReferenceTest` pins the metadata reference. Set the front matter `date` to `2026-12-25` and add, as the last
   bullet of More Information in the form of the others, that the update of 2026-12-25 (quick task 261225-usm) changed
   no decision and that the Confirmation follows the cases of the rejection code, which moved from
   `DecisionReferenceTest` to `DecisionRecordCoreTest`. Keep every line within 120 characters.
5. Regenerate the catalogue with `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain`. Only
   `docs/catalogues/rejection-codes.md` changes, in the rows `student-already-registered` and `idempotency-key-reused`.
6. Move the todo `2026-12-20-specify-in-one-test-class-that-a-rejection-code-reaches-the.md` to
   `.planning/todos/completed/` as in Task 2, step 2.
7. Run the command of Task 1, step 6, together with the root task `checkAdrs`, and commit as
   `test(command-service): specify the rejection code of a decision record in one test class`.
8. Prove on the committed content that nothing was lost. Apply the mutations A, B and C of planning fact 4 one at a time
   with the file tools, run
   `mise x -- ./gradlew :command-service:test --tests '*DecisionRecordCoreTest*' --console=plain` after each, note the
   failing tests, and undo the mutation with the file tools before the next. Each must fail exactly the tests that the
   last column of the table names. Commit no mutation. If one passes, a tested behaviour was lost: add the missing case
   and start again at step 7.
9. After the last commit run `mise x -- scripts/lint.sh`. Do not run Qodana: the orchestrator runs it once on the merged
   branch. Add no suppression and no baseline for any finding.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:test --tests '*DecisionRecordCoreTest.a rejection after a conflict*' --console=plain # HEAD: fails, no test matches the filter</automated>
    <automated>mise x -- ./gradlew :command-service:test --tests '*DecisionRecordCoreTest*' --tests '*DecisionReferenceTest*' :architecture-rules:architectureTest --console=plain</automated>
    <automated>test "$(grep -c 'rejectionCode' backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt)" -eq 0 # [HEAD=6 EXPECT==0 @b016fc60]</automated>
    <automated>git diff --exit-code HEAD -- backend/command-service/src/main # no mutation is left</automated>
    <automated>mise x -- ./gradlew :command-service:check koverXmlReport :checkCoverageTiers --console=plain</automated>
    <automated>python3 -c "import xml.etree.ElementTree as E; p=[p for p in E.parse('build/reports/kover/report.xml').getroot().iter('package') if p.get('name').endswith('/command/capture')][0]; m={c.get('type'): int(c.get('missed')) for c in p.findall('counter')}; print(m); assert m['LINE'] <= 6 and m['BRANCH'] <= 12" # missed lines [HEAD=7 EXPECT<=6 @b016fc60], missed branches [HEAD=14 EXPECT<=12 @b016fc60]</automated>
  </verify>
  <done>The three cases of the rejection code pass in `DecisionRecordCoreTest`, `DecisionReferenceTest` reads no code of a record and still proves the reference, each mutation fails exactly the named tests, the capture package misses no more than the 7 lines and 14 branches of HEAD (6 and 12 are expected), ADR-0020 and the catalogue name the tests where they are, the todo is in `completed/`, `scripts/lint.sh` passes, and the change is committed.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| command service to the event store | The published decision record leaves the service and is read by later projections and by the explorer |
| command service to its log | What the publisher logs is read by operators |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-quick-usm-01 | Information disclosure | `Outcome.Failed.message` | medium | mitigate | The message of a failure may echo a payload. It stays in the in-process record as before: `toEvent` maps `failureType` only, the publisher logs no record, and `DecisionRecordPublisherTest` asserts that no published event holds the name inside the message. The KDoc of the field cites ADR-0020 |
| T-quick-usm-02 | Repudiation | the rejection code on a record | medium | mitigate | A lost test would let a later change drop the code that explains a rejection. The three mutations of planning fact 4 prove that each case still fails when its wiring breaks |
| T-quick-usm-SC | Tampering | npm/pip/cargo installs | high | mitigate | The plan installs no package and changes no dependency, so nothing reaches the gate |
</threat_model>

<follow_up_places>
Hot files that this change makes stale. Do not edit them. Copy the final list, with the line numbers checked against the
last commit, into the SUMMARY; one follow-up task after both lanes merge applies them.

- `.planning/codebase/ARCHITECTURE.md:64`: the row of `DecisionCaptureEngine`, `AttemptCounter` names one file; the
  counter lives in `capture/AttemptCounter.kt` now. Its copy `.claude/CLAUDE.md:270` follows by `generate-claude-md`.
- `.planning/codebase/CONCERNS.md:146`: `DecisionCaptureEngine.kt:81-96,312-316,411-422` becomes
  `DecisionCaptureEngine.kt:81-96,312-316,362-373`.
- `.planning/codebase/CONCERNS.md:232`: `DecisionCaptureEngine.kt:373-407` becomes `AttemptCounter.kt:17-51`.
- `.planning/codebase/CONCERNS.md:300`: `causeChain()` (`DecisionCaptureEngine.kt:409`) becomes `:360`.

Every other citation of the engine or the publisher in the map and in `.claude/CLAUDE.md` names a line above the cut and
stays right. For the orchestrator: the two lines of the closed todos under the pending todos of `.planning/STATE.md`,
and item G3 of `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`.
</follow_up_places>

<found_out_of_scope>
Found while planning, true before this change and left as it is, because the end state keeps the event unchanged: a
failure that reaches the unit of work through a composed `CompletableFuture` stage is recorded with the `failureType`
`CompletionException`, not with the type of its cause. The probe recorded
`Failed(failureType=CompletionException, message=java.lang.IllegalStateException: store: unreachable)`. The KDoc of
`DecisionRecorded.failureType` promises the class name of the failure. Copy this paragraph into the SUMMARY, so that the
orchestrator can put it to the author as a todo. Do not fix it here.
</found_out_of_scope>

<verification>
- Every command of step 6 of Task 1, step 4 of Task 2 and steps 7 to 9 of Task 3 passed on the committed content. The
  SUMMARY.md lists each one verbatim with its result and commit, as section 7 of `verify-before-commit` says, and the
  failing tests of each mutation.
- `git diff --name-only b016fc60` names only the files of `files_modified` and `files_deleted` and the files of this
  quick task's directory.
- `mise x -- ./gradlew` runs one build at a time in this worktree.
</verification>

<success_criteria>
- `AttemptCounter.kt` and `DecisionCaptureEngine.kt` each declare what their name says.
- A failed attempt has a typed outcome with two fields, and no code builds or parses a text for it.
- One unit test class specifies how a rejection code reaches a record, and it protects as much as before.
- No event, golden file, log line, dependency or decision changed, and both todos are closed.
</success_criteria>

<output>
Create `.planning/quick/261225-usm-move-attemptcounter-to-its-own-file-type/261225-usm-SUMMARY.md` when done
</output>
