---
phase: quick-261229-asq
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt
  - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EntityIdResolversTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTest.kt
  - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt
  - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt
  - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt
  - docs/catalogues/business-rules.md
  - docs/event-model/subscribe-student.md
  - docs/event-model/unsubscribe-student.md
  - docs/adr/0007-kotlin-ids-tags-and-serialization.md
  - docs/adr/0026-one-narrow-decision-model-per-slice.md
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/STRUCTURE.md
  - .planning/codebase/TESTING.md
  - .claude/CLAUDE.md
  - .planning/todos/pending/2026-12-20-move-each-entity-id-resolver-test-into-its-slice.md
  - .planning/todos/pending/2026-12-20-rename-subscriptionid-to-subscriptionkey.md
  - .planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md
  - .planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md
files_deleted:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentSlice.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentTest.kt
  - .planning/todos/pending/2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md
  - .planning/todos/pending/2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md
autonomous: true
requirements: [SUBS-01, SUBS-06, SUBS-07, IDEM-01]

estimate:
  tokens: 50000
  raw_tokens: 100000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "`SubscribeStudent` returns `SubscribeStudentResult` with the codes of `SubscribeStudentRejection`, and `UnsubscribeStudent` returns `UnsubscribeStudentResult` with the codes of `UnsubscribeStudentRejection`; the four short names are gone from code, tests and living documents"
    - "The two slices and their tests live in `slice.subscribestudent` and `slice.unsubscribestudent`, and the two short packages are gone"
    - "Over a real Axon Server the result of either command, decided or restored for a resent key, comes back with the same message type and the same JSON as before the rename"
    - "Golden files, events, the kernel contracts and the rejection code catalogue are byte for byte as before"
    - "The JSON of both cases of the unsubscribe result is pinned by a permanent test, as that of the subscribe result already was"
    - "ADR-0026, ADR-0007, the event model pages, the business rules catalogue, the codebase map and the generated CLAUDE.md name the new types and paths, and historical records are unchanged"
    - "The two todos of 2026-12-20 on these renames lie in `completed` with their outcome, and the two open todos on the resolvers name files that exist"
  artifacts:
    - path: "backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt"
      provides: "The command with its result and rejection table under the full command name"
      contains: "sealed interface SubscribeStudentResult"
    - path: "backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt"
      provides: "The command with its result and rejection table under the full command name"
      contains: "sealed interface UnsubscribeStudentResult"
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt"
      provides: "The subscribe slice in the package of its command"
      contains: "package io.github.aanbrn.courses.command.slice.subscribestudent"
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt"
      provides: "The unsubscribe slice in the package of its command"
      contains: "package io.github.aanbrn.courses.command.slice.unsubscribestudent"
    - path: "backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt"
      provides: "The pinned JSON of the unsubscribe result"
      contains: "the unsubscribed result is written as its type name alone"
    - path: "docs/adr/0026-one-narrow-decision-model-per-slice.md"
      provides: "The table of the slices with the new package names and a dated note"
      contains: "`unsubscribestudent`"
  key_links:
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt"
      to: "backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt"
      via: "the handler returns the result of the command and rejects with its codes"
      pattern: "SubscribeStudentRejection\\."
    - from: "backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt"
      via: "the imports of the test wiring"
      pattern: "slice\\.unsubscribestudent\\."
    - from: "docs/catalogues/business-rules.md"
      to: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentTest.kt"
      via: "the generated links to the tests of a rule"
      pattern: "slice/subscribestudent/SubscribeStudentTest\\.kt"
    - from: ".claude/CLAUDE.md"
      to: ".planning/codebase/ARCHITECTURE.md"
      via: "generate-claude-md copies the sections of the map"
      pattern: "SubscribeStudentResult\\.Subscribed"
---

<objective>
The results, the rejection tables and the slice packages of the subscribe and unsubscribe commands carry the full name
of their command, as those of `CreateCourse` and `RegisterStudent` do, and nothing that is stored or sent changes.

Purpose: the convention names a result, a rejection table and a slice package after the command. Two of the four slices
used a short form, so a reader could not get from the command to its result or its package by the name alone (question 4
of ADR-0029, audit items T-92 and T-93). The author decided the names on 2026-12-20.
Output: the renamed contracts and slices with their tests, a permanent test of the unsubscribe JSON, the documents that
name them, and the two closed todos.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.planning/todos/pending/2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md
@.planning/todos/pending/2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md
@backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt
@backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt
@docs/adr/0026-one-narrow-decision-model-per-slice.md
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/write-codebase-map/SKILL.md
</context>

<planning_decisions>

**Nothing stored or sent changes, so the work does not have to stop.** Each place where a name could reach the store or
the wire was read in the code and in the sources of the pinned Axon Framework:

| Place | What it holds | Holds a name that changes? |
|---|---|---|
| JSON of a result | `@type` is the simple name of the case (`Subscribed`, `Unsubscribed`, `Rejected`), from `JsonTypeInfo.Id.SIMPLE_NAME` | no, the interface never appears |
| Message type of a result, sent by the connector | The package `io.github.aanbrn.courses.contracts.commands` and the simple name of the case | no, the package of the contracts stays |
| Metadata of an event | The idempotency key and the fingerprint, which starts with the command name `courses.SubscribeStudent` | no, the command keeps its name |
| Restore of an outcome | `CommandOutcomes` finds the sealed result by reflection from the type argument of the command | no, nothing about the result type is stored |
| Decision record | The command name, criteria, tags, the rejection code, the class name of a failure | no result and no slice name |
| Events, tags, rejection codes | Declared strings | no |

Planning also measured it. The probe of Block B passed on a real Axon Server at 47344b45 and passed unchanged after both
renames. The two new tests of Block A pass with the old names and with the new ones.

**The probe is temporary, the two tests stay.** The probe reads the raw bytes and the message type of a result. No
caller depends on that type: a caller asks for a class and gets the JSON. A permanent test would pin a detail that
nobody promised. The JSON is promised, and that of the unsubscribe result was pinned nowhere, so Block A closes the gap.

**These tests have no red phase.** A rename must keep behaviour, so they are green before and after. What makes them
red is a renamed case or a changed code.

**`RejectionCode("not-subscribed")` in Block A is written out on purpose.** The catalogue generator lists every test
that names a constant of a rejection table. A test of the JSON is no test of the rule and would add itself to the page.

**The commits.** Each one compiles and passes its checks: the pinned JSON, the results, the packages with every page
that links to the moved files, and the documents of the planning tree. Task 1 touches more than five files, because a
type and its users cannot be renamed apart.

**Texts that stay as they are**

| Text | Why |
|---|---|
| `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md`, line 18 | It lists what Qodana reported at commit `6a9b2e6`. The finding named the type of that commit, so the old name is right there. This is the one old name left in a living document, and the gate of Task 3 leaves this file out by name |
| `.planning/quick`, `.planning/phases`, `.planning/spikes`, `.planning/research`, closed todos, `.planning/notes/2026-12-20-adr-0029-audit-decisions.md` | Records of their time |
| "The subscribe slice" in the prose of ADRs and event model pages | Plain words for the slice, no package name |
| `SubscriptionId`, `SubscriptionIdResolver`, the decision models, `EntityIdResolversTest` as a class | Unit G9 of the work plan. Here `EntityIdResolversTest` only gets two new imports |
| Coverage tiers, detekt, Qodana, the project skills | None names one of the two packages (`CoverageTiers.kt` matches `command.slice.*`) |

**Changes that another lane has to make.** This plan does not touch the two files below, because another lane edits
them. No check fails meanwhile. Copy this list into the SUMMARY.

- `docs/upstream/0014-entity-creator-without-events.md`, lines 81 and 84: the paths of the two slice files get the new
  package directories.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`, unit G8: mark it as done in the form of G5 and G6, with the
  date and quick task 261229-asq.

**Governed paths: none is touched**, so the pull request needs no `governance-approved` label. `.claude/CLAUDE.md` is
generated and not governed.

**Owners.** `.planning/codebase/CONVENTIONS.md` owns the names of a slice package, a result and a rejection table;
ADR-0026 the slice; ADR-0007 the JSON of a result; ADR-0021 the restore of an outcome; ADR-0028 the generated sections;
ADR-0029 the review questions. No rule changes, two exceptions to one disappear.

**Review questions of ADR-0029** (1 one purpose, 2 each rule at one owner, 3 links to owners and no cycle, 4 the name
states the purpose, 5 the right place)

| Artifact | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|
| `SubscribeStudent.kt`, `UnsubscribeStudent.kt` | A command with its result and codes | The convention stays in CONVENTIONS.md | Unchanged | Now yes, the result says whose it is | Unchanged, one file per command |
| The two slice packages with their tests | One slice each | ADR-0026 | Unchanged, no slice imports another | Now yes, as `createcourse` and `registerstudent` | Beside the other two slices |
| The two tests in `JsonRoundTripTest.kt` | The JSON of the unsubscribe result | ADR-0007 owns the form, the test pins it | Uses the shared mapper | yes | Beside the same tests of the subscribe and register results, in the module that owns the mapper; every reader of the wire form passes there |
| `RejectionCatalogue.kt` | Unchanged, two examples in the KDoc | Unchanged | Unchanged | yes | Unchanged |
| ADR-0007, ADR-0026 | One decision each | No rule is copied | Each cites only its own subject | yes | The note stands under More Information, as the template says |
| Map documents, CLAUDE.md | The current state | STRUCTURE.md loses the sentence that allowed the short forms | Generated from the map | yes | Unchanged |

**GSD detectors.** Schema: no ORM file, does not fire. API coverage: no external API is integrated. Assumption delta: no
phase section for a quick task; judged by hand, no identity and no data model changes. Security: fires, see
`<threat_model>`.

</planning_decisions>

<reference_code>

Planning ran every block below in a throwaway clone of 47344b45.

### Block A. Two permanent tests, in `JsonRoundTripTest` before the helper `invalidFormat`

They are written with the old type names and get the new ones with the rename. The import of the unsubscribe result
goes in lexicographic order after the other imports of `contracts.commands`; `spotlessApply` sorts it.

```kotlin
    @Test
    fun `the unsubscribed result is written as its type name alone and reads back as the same singleton`() {
        val json = mapper.writeValueAsString(UnsubscribeResult.Unsubscribed)

        json shouldBe """{"@type":"Unsubscribed"}"""
        val result = mapper.readValue(json, UnsubscribeResult::class.java)
        (result === UnsubscribeResult.Unsubscribed) shouldBe true
    }

    @Test
    fun `a not-subscribed rejection carries its type name and code and round trips unchanged`() {
        val rejected = UnsubscribeResult.Rejected(RejectionCode("not-subscribed"))

        val json = mapper.writeValueAsString(rejected)

        json shouldBe """{"@type":"Rejected","code":"not-subscribed"}"""
        mapper.readValue(json, UnsubscribeResult::class.java) shouldBe rejected
    }
```

### Block B. The temporary probe

File `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/ResultWireProbeIntegrationTest.kt`.
It names no result type, so the same text compiles before and after the rename.

```kotlin
// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.command

import io.github.aanbrn.courses.command.fixtures.CommandServiceFixture
import io.github.aanbrn.courses.command.fixtures.CommandServiceTestApplication
import io.github.aanbrn.courses.contracts.commands.CreateCourse
import io.github.aanbrn.courses.contracts.commands.RegisterStudent
import io.github.aanbrn.courses.contracts.commands.SubscribeStudent
import io.github.aanbrn.courses.contracts.commands.UnsubscribeStudent
import io.github.aanbrn.courses.contracts.kernel.Capacity
import io.github.aanbrn.courses.contracts.kernel.CourseId
import io.github.aanbrn.courses.contracts.kernel.CourseName
import io.github.aanbrn.courses.contracts.kernel.IdempotencyKey
import io.github.aanbrn.courses.contracts.kernel.StudentId
import io.github.aanbrn.courses.contracts.kernel.StudentName
import io.github.aanbrn.courses.testsupport.AxonServerEnvironment
import io.kotest.matchers.shouldBe
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Test

/** Temporary: what the results of the two commands look like when they come back from Axon Server. */
class ResultWireProbeIntegrationTest {
    @Test
    fun `the results of both commands keep their wire form, decided and restored`() {
        CommandServiceTestApplication.onAxonServer(AxonServerEnvironment.address).use { application ->
            val course = CourseId.random()
            val student = StudentId.random()
            fun answer(command: Any, key: IdempotencyKey = IdempotencyKey.random()): String {
                val result =
                    application.commandGateway
                        .send(command, CommandServiceFixture.keyed(key))
                        .resultMessage
                        .get(60, TimeUnit.SECONDS)
                return "${result.type()} ${String(result.payload() as ByteArray)}"
            }
            answer(CreateCourse(course, CourseName.of("Probe $course"), Capacity(1)))
            answer(RegisterStudent(student, StudentName.of("Ada Lovelace")))
            val subscribeKey = IdempotencyKey.random()
            val unsubscribeKey = IdempotencyKey.random()

            listOf(
                answer(SubscribeStudent(course, student), subscribeKey),
                answer(SubscribeStudent(course, student), subscribeKey),
                answer(SubscribeStudent(course, student)),
                answer(SubscribeStudent(CourseId.random(), student), subscribeKey),
                answer(UnsubscribeStudent(course, student), unsubscribeKey),
                answer(UnsubscribeStudent(course, student), unsubscribeKey),
                answer(UnsubscribeStudent(course, student)),
                answer(UnsubscribeStudent(CourseId.random(), student), unsubscribeKey),
            ) shouldBe
                listOf(
                    """$CONTRACTS.Subscribed#0.0.1 {"@type":"Subscribed"}""",
                    """$CONTRACTS.Subscribed#0.0.1 {"@type":"Subscribed"}""",
                    """$CONTRACTS.Rejected#0.0.1 {"@type":"Rejected","code":"already-subscribed"}""",
                    """$CONTRACTS.Rejected#0.0.1 {"@type":"Rejected","code":"idempotency-key-reused"}""",
                    """$CONTRACTS.Unsubscribed#0.0.1 {"@type":"Unsubscribed"}""",
                    """$CONTRACTS.Unsubscribed#0.0.1 {"@type":"Unsubscribed"}""",
                    """$CONTRACTS.Rejected#0.0.1 {"@type":"Rejected","code":"not-subscribed"}""",
                    """$CONTRACTS.Rejected#0.0.1 {"@type":"Rejected","code":"idempotency-key-reused"}""",
                )
        }
    }

    private companion object {
        const val CONTRACTS = "io.github.aanbrn.courses.contracts.commands"
    }
}
```

Its command:

```bash
mise x -- ./gradlew :command-service:integrationTest --tests '*ResultWireProbeIntegrationTest' --console=plain
```

### Block C. The two substitutions

Name the files on the command line. `git grep` on macOS finds nothing for a pattern with `\b`, so search with `-w`.

```bash
# Task 1, on the 17 files that the first command lists
git grep -lwE -e '(Un)?[Ss]ubscribeResult' -e '(Un)?[Ss]ubscribeRejection' -- backend tooling build-logic
perl -pi -e 's/\b(Uns|S)ubscribe(Result|Rejection)\b/$1ubscribeStudent$2/g' <the files>

# Task 2, after the four directories have moved, on the 6 files that the first command lists
git grep -lwE 'slice[./](un)?subscribe' -- backend tooling build-logic
perl -pi -e 's/\bslice\.(un)?subscribe\b/"slice.".($1\/\/"")."subscribestudent"/ge' <the files>
```

### Block D. The notes in the two ADRs

Last bullet under More Information of ADR-0026:

```markdown
- The update of 2026-12-29 (quick task 261229-asq) changed no decision. The slices of `SubscribeStudent` and
  `UnsubscribeStudent` moved to packages that carry the full name of their command, `subscribestudent` and
  `unsubscribestudent`, as the other two slices do, and the table and the link above follow.
```

Last bullet under More Information of ADR-0007:

```markdown
- The update of 2026-12-29 (quick task 261229-asq) changed no decision. The result of `SubscribeStudent`, the example of
  the bullet on sealed results, now carries the full name of its command. The JSON of a result names its case and not
  the interface, so it is as before.
```

### Block E. The lines of the map

The line numbers are those of the finished tree in planning. Follow each citation by its text.

| Document | Place | Change |
|---|---|---|
| ARCHITECTURE.md | Component table, row Slices | the two directories in the braces |
| ARCHITECTURE.md | Pattern Overview | the path of `SubscriptionDecision.criteria` (line 141 stays); the result named in "Business failures are values" |
| ARCHITECTURE.md | Primary Command Path, step 1 | `CommandServiceIntegrationTest.kt:252` becomes `:254` |
| ARCHITECTURE.md | Primary Command Path, step 5 | the path; line 141 stays |
| ARCHITECTURE.md | Primary Command Path, step 6 | the paths; `:202` becomes `:203`, `:215` becomes `:217` |
| ARCHITECTURE.md | Key Abstractions, decision model and handler examples; Anti-Patterns, shared models | the paths |
| CONCERNS.md | "Decision models replay their full history" | the path; lines 131-155 stay |
| CONCERNS.md | "The persisted decision-record format" | `MARKER_POSITION` line 351 becomes 358, and "(lines 141-144)" of `shouldContain` becomes "(line 145)"; both were out of date already |
| CONVENTIONS.md | Naming Patterns, the slice files | the two paths |
| STRUCTURE.md | Key files of the command service; the file pattern of a slice | the paths |
| STRUCTURE.md | The rule of the slice packages | drop its last sentence, which allowed the two short forms |
| TESTING.md | Where a test stands; the example of a slice test and its source; the two examples with a rejection | the paths and the type names |

</reference_code>

<tasks>

<task type="tracer">
  <name>Task 1: Prove that nothing on the wire depends on the names, then rename the results</name>
  <files>backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt, backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentSlice.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTest.kt, backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt, backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt, backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt</files>
  <precondition>Docker runs (`docker info` succeeds), because the integration tests start Axon Server.</precondition>
  <read_first>
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt (whole file)
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt (whole file)
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/RegisterStudent.kt (the names to follow)
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt (whole file)
    - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt (the tests of the results, and the helper at the end)
  </read_first>
  <behavior>
    - A decided and a restored outcome of both commands come back from Axon Server with the message type and the JSON
      that the probe lists. The probe passes before the first edit and, unchanged, after the rename.
    - The unsubscribed result is written as its type name alone and reads back as the same singleton.
    - The rejection of an unsubscribe is written with its type name and its code and reads back equal.
  </behavior>
  <action>
    First the proof. Before any other edit create the probe from Block B and run its command. It must pass. When it
    fails, a name reaches the wire in a way that planning did not see: stop, change nothing, and report the output.

    Then pin the JSON. Add the two tests of Block A to `JsonRoundTripTest` with the type names as they are today. Move
    the probe out of the source tree into a directory of your own (`mktemp -d`), because detekt would read it. Run
    spotlessApply, then
    `mise x -- ./gradlew :serialization-jackson:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain`,
    and commit the one file: `test(serialization): pin the JSON of the unsubscribe results`.

    Now rename the four types, the result and the rejection table of each command, to the full command name. Use the
    first substitution of Block C. It finds 17 files, the ones of this task; stop and look when it finds another set.
    The cases `Subscribed`, `Unsubscribed` and `Rejected`, every rejection code and every constant keep their names. Read
    the KDoc of the two contracts files and of `RejectionCatalogue` once more and reflow a line that has become too long.

    Run spotlessApply, which sorts the imports and wraps the code, and then spotlessCheck. In planning Gradle once
    missed two files that had been written a moment before, and a second spotlessApply formatted them.

    Bring the probe back unchanged and run it again. When it fails, stop and report both outputs, and do not adapt the
    probe. When it passes, delete it from the source tree.

    Run `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain`. It must change nothing in this
    task. Run the verify commands, then commit:
    `refactor(contracts): name the subscribe and unsubscribe results after their commands`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :contracts-commands:check :serialization-jackson:check :command-service:check :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain</automated>
    <automated>git diff --exit-code 47344b45 -- backend/serialization-jackson/src/test/resources backend/contracts/events backend/contracts/kernel docs/catalogues</automated>
    <automated>git grep -nwE -e '(Un)?[Ss]ubscribeResult' -e '(Un)?[Ss]ubscribeRejection' -- backend tooling build-logic; test $? -eq 1 # matching lines [HEAD=148 EXPECT==0]</automated>
    <automated>test ! -e backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/ResultWireProbeIntegrationTest.kt</automated>
  </verify>
  <done>The probe passed before the first edit and after the rename with the same text, and the SUMMARY says so with both
  results. The checks of the four modules pass on a real Axon Server. No golden file, event, kernel contract or
  catalogue page changed. Two commits hold the pinned JSON and the rename, and the probe is in neither.</done>
</task>

<task type="auto">
  <name>Task 2: Move the two slices into the packages of their commands, with every page that links to them</name>
  <files>backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EntityIdResolversTest.kt, backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt, docs/catalogues/business-rules.md, docs/event-model/subscribe-student.md, docs/event-model/unsubscribe-student.md, docs/adr/0026-one-narrow-decision-model-per-slice.md</files>
  <read_first>
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt (whole file)
    - docs/adr/0026-one-narrow-decision-model-per-slice.md (the front matter, the table of the slices, the bullet No shared model, More Information)
    - docs/event-model/subscribe-student.md and docs/event-model/unsubscribe-student.md (the bullet Tests at the end)
  </read_first>
  <action>
    Move the four directories with `git mv`, one command each: the slice packages of the subscribe and the unsubscribe
    command below `src/main` and below `src/test` of the command service. The new directories are `subscribestudent` and
    `unsubscribestudent`. The file names stay.

    Change the package lines and the imports with the second substitution of Block C. It finds six files: the four moved
    ones, `EntityIdResolversTest` and `SliceRegistrations`. In `EntityIdResolversTest` only two imports change; moving
    its tests is unit G9 of the work plan. Rename nothing else, not `SubscriptionId`, its resolver or a decision model.

    Run spotlessApply and spotlessCheck, then
    `mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain`. In `docs/catalogues/business-rules.md`
    the rows COURSE-07, STUD-02, SUBS-01, SUBS-02, SUBS-03, SUBS-05 and SUBS-06 get the new paths, and the rest of the
    diff is padding of the table. `rejection-codes.md` does not change. Never edit a catalogue by hand.

    Update the pages that link to the moved files, in the same commit, because a broken link fails the link check:
    the bullet Tests of the two event model pages, and in ADR-0026 the two package names in the table and the link in
    the bullet No shared model. Set the date in the front matter of ADR-0026 to the day of the change, add the note of
    Block D with that day, and run spotlessApply again, which pads the table.

    Bring the probe back once more, run it on the finished code, and delete it for good, the copy outside the tree too.

    Run the verify commands, then commit everything in one commit:
    `refactor(command-service): name the subscribe and unsubscribe slice packages after their commands`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:check :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers checkAdrs spotlessCheck --console=plain</automated>
    <automated>mise x -- scripts/lint.sh typos vale latin-script link-cycles link-anchors editorconfig</automated>
    <automated>before="$(git show 47344b45:docs/catalogues/business-rules.md)" && after="$(perl -pe 's{slice/(un)?subscribe/}{"slice/".($1//"")."subscribestudent/"}ge' <<<"$before")" && test "$(tr -s ' -' <<<"$after")" = "$(tr -s ' -' < docs/catalogues/business-rules.md)"</automated>
    <automated>git diff --exit-code 47344b45 -- backend/serialization-jackson/src/test/resources backend/contracts/events backend/contracts/kernel docs/catalogues/rejection-codes.md</automated>
    <automated>git grep -nwE 'slice[./](un)?subscribe' -- backend tooling build-logic docs/adr docs/event-model docs/catalogues; test $? -eq 1 # matching lines [HEAD=22 EXPECT==0]</automated>
    <automated>test ! -e backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/ResultWireProbeIntegrationTest.kt</automated>
  </verify>
  <done>Both slices and their tests compile and pass in the new packages, the old directories are gone, and git shows four
  renames. The probe passed on the finished code. The catalogue differs from before only in the new paths and in padding.
  Every link of ADR-0026 and of the two event model pages opens a file. One commit holds the change.</done>
</task>

<task type="auto">
  <name>Task 3: Bring in main, update ADR-0007, the map and CLAUDE.md, close the todos and run the last gates</name>
  <files>docs/adr/0007-kotlin-ids-tags-and-serialization.md, .planning/codebase/ARCHITECTURE.md, .planning/codebase/CONCERNS.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/STRUCTURE.md, .planning/codebase/TESTING.md, .claude/CLAUDE.md, .planning/todos/pending/2026-12-20-move-each-entity-id-resolver-test-into-its-slice.md, .planning/todos/pending/2026-12-20-rename-subscriptionid-to-subscriptionkey.md, .planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md, .planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md</files>
  <precondition>Tasks 1 and 2 are committed and `git status --short` shows nothing but planning files of the orchestrator.</precondition>
  <read_first>
    - .claude/skills/write-codebase-map/SKILL.md
    - docs/adr/0007-kotlin-ids-tags-and-serialization.md (the front matter, the bullet on sealed results, More Information)
    - .planning/todos/completed/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md (the form of a closed todo)
    - the two pending todos of this task that stay open (whole files)
  </read_first>
  <action>
    First bring in main. The branch starts at 47344b45, and other lanes may have merged since. Run
    `git fetch origin main`, then `git log --oneline HEAD..origin/main`. When it lists commits, run
    `git merge --no-edit origin/main`. In a conflict in `.claude/CLAUDE.md` take the version of main; the file is
    generated again below. Stop and report any other conflict. Code that main brought in may use an old name, so run the
    two searches of Block C again after a merge.

    ADR-0007: the bullet on sealed results names the result of the subscribe command twice, as an example and in the
    quoted message of Axon Server. Both get the new name, and the paragraph is wrapped again at 120 characters. Set the
    date in the front matter to the day of the change and add the note of Block D with that day.

    The map: make the changes of Block E and nothing else. Find every place by its text. After a merge follow each
    citation with a line number to the line it means. Wrap a line of CONVENTIONS.md that has become longer than 120
    characters; the other four documents hold long lines already.

    Generate CLAUDE.md with
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`, run in
    the root of your checkout. In planning five lines changed: the row Slices, two bullets of the Pattern Overview and
    the examples of a decision model and of a handler. Never edit a generated section by hand.

    Two todos stay open for unit G9 and name the moved files. In "Move each entity ID resolver test into its slice" the
    two paths in the front matter get the new directories, and the sentence that begins "If the renames of the subscribe
    and unsubscribe slices" says that the slice packages carry the new names since quick task 261229-asq and that only
    the rename of the key can still land first. In "Rename SubscriptionId to SubscriptionKey" the four paths get the new
    directories, and the sentence "Depends on" says that the rename it waited for is done. The line numbers in both stay
    right.

    Close the two todos of this work with the GSD verb, from the root of your checkout, one call for each file name:
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete 2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md`
    and the same with `2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md`. The verb moves the
    file from `pending` to `completed` and writes `completed` and `status` into the front matter; do neither by hand.
    Then add a section Outcome at the end of each moved file. It starts "Closed in quick task 261229-asq on" with the
    date that the verb wrote. For the results it says that no stored or wire name changed and how that was shown: the
    probe before and after on a real Axon Server, the golden files, the JSON tests. For the packages it says where the
    slices are now and that ADR-0026, the map and the catalogue follow. The verb stages nothing, so stage the deleted
    and the new path of each with `git add`.

    Run spotlessApply. Commit as `docs(planning): record the names of the two slices and close their todos`, then run the
    verify commands on the committed tree, the first one also when nothing was merged.

    Qodana and the full lint take several minutes each. Give them a timeout of 1800000 ms, or run them as section 4 of
    `verify-before-commit` says, so that the exit status survives. Qodana analyses the committed HEAD; exit 0 means zero
    problems. The lint step `claude-md` uses the GSD of the main checkout, which only a linked worktree finds. Fix a
    finding at its cause, commit, and repeat the command. When Qodana has passed, delete the work directory that the
    command names.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:check :contracts-commands:check :serialization-jackson:check :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers checkAdrs checkUpstreamRecords spotlessCheck --console=plain</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-asq" scripts/qodana.sh</automated>
    <automated>mise x -- scripts/lint.sh</automated>
    <automated>git grep -nwE -e '(Un)?[Ss]ubscribeResult' -e '(Un)?[Ss]ubscribeRejection' -e 'slice[./](un)?subscribe' -- . ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/spikes' ':!.planning/research' ':!.planning/debug' ':!.planning/notes' ':!.planning/todos/completed' ':!docs/upstream' ':!docs/adr/0018-qodana-profile-and-axon-framework-plugin.md'; test $? -eq 1 # matching lines [HEAD=205 EXPECT==0]</automated>
    <automated>git grep -n -e 'registerstudent,subscribe,' -e 'are the short forms in use' -- .planning/codebase .claude/CLAUDE.md; test $? -eq 1 # matching lines [HEAD=3 EXPECT==0]</automated>
    <automated>grep -q '^status: completed$' .planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md && grep -q '^status: completed$' .planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md && test ! -e .planning/todos/pending/2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md && test ! -e .planning/todos/pending/2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md</automated>
  </verify>
  <done>The branch contains origin/main. ADR-0007, the map and the generated CLAUDE.md name the new types and paths, and
  each line citation of a changed file points to the line it means. The two todos lie in `completed` with their outcome,
  and the two open ones name files that exist. The Gradle checks, Qodana with zero problems and the whole lint pass on
  the committed tree. The only old names left are in the records, in ADR-0018 and in the two files of the other
  lane.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| command service -> Axon Server -> dispatcher | The outcome of a command crosses as JSON with a message type; a dispatcher of another version must still read it |
| event store -> command service | The stored events and their metadata decide whether a resent command gets its first outcome back |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-asq-01 | Tampering | The JSON or the message type of a result changes with the type name, so a dispatcher of another version cannot read an outcome | high | mitigate | The probe of Block B on a real Axon Server before the first edit and after each rename; the JSON tests of `JsonRoundTripTest`, two of them new |
| T-asq-02 | Repudiation | `CommandOutcomes` no longer restores the outcome of a resent key, so a command that succeeded is answered as a failure or decided again | high | mitigate | The probe resends both commands with their key; `CommandOutcomesTest`, `IdempotencyTest` and `IdempotencyIntegrationTest` run in `:command-service:check` |
| T-asq-03 | Tampering | A stored name changes by accident: an event type, a tag, a rejection code, a golden file | high | mitigate | `git diff --exit-code` against 47344b45 over the golden files, the events, the kernel and the catalogues in Tasks 1 and 2; the substitutions match whole words of four type names and two package names only |
| T-asq-04 | Denial of Service | A moved slice is not found by the component scan, so its command has no handler | medium | mitigate | `CommandServiceComponentTest` starts the Spring context, and the integration tests send both commands |
| T-asq-05 | Information Disclosure | The temporary probe reaches the branch | low | mitigate | It holds made-up names only, and a gate in Tasks 1 and 2 fails while the file exists |
| T-asq-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- The probe passes on a real Axon Server before the first edit, after the rename of the results and after the move of the
  packages, always with the same text (Tasks 1 and 2).
- The full checks of `:command-service`, `:contracts-commands`, `:serialization-jackson` and `:architecture-rules`, both
  architecture suites and the coverage rules pass (every task).
- The golden files, events, kernel contracts and rejection codes do not differ from 47344b45, and the business rules
  catalogue differs only in the new paths (Tasks 1 and 2).
- `scripts/qodana.sh` reports zero problems and `scripts/lint.sh` passes every step on the committed tree, with the
  `claude-md` step that compares CLAUDE.md with its sources (Task 3).
- The searches for the old names find nothing outside the records and the three files that this plan names (Task 3).
</verification>

<success_criteria>
- From the name of any command a reader gets the name of its result, its rejection table and its slice package.
- A dispatcher and an event store of the version before the rename work with the service after it, and the reverse.
- The living documents name the new types and paths, the records keep theirs, and ADR-0018 is the one named exception.
- Both todos are completed, and unit G9 can start from todos whose paths are right.
</success_criteria>

<output>
Create `.planning/quick/261229-asq-name-the-subscribe-and-unsubscribe-resul/261229-asq-SUMMARY.md` when done. It holds the
result of each probe run, the result of each verify command with the commit it ran on, whether origin/main was merged,
the changes that another lane has to make, and every deviation from this plan. The orchestrator commits it.
</output>
