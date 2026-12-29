---
phase: quick-261229-asq
verified: 2026-12-29T02:02:03Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/codebase/ARCHITECTURE.md"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/CONVENTIONS.md"
  - ".planning/codebase/STRUCTURE.md"
  - ".planning/codebase/TESTING.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261229-asq-name-the-subscribe-and-unsubscribe-resul/261229-asq-PLAN.md"
  - ".planning/quick/261229-asq-name-the-subscribe-and-unsubscribe-resul/261229-asq-SUMMARY.md"
  - ".planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md"
  - ".planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md"
  - ".planning/todos/pending/2026-12-20-move-each-entity-id-resolver-test-into-its-slice.md"
  - ".planning/todos/pending/2026-12-20-rename-subscriptionid-to-subscriptionkey.md"
  - "backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt"
  - "backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt"
  - "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt"
  - "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt"
  - "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt"
  - "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt"
  - "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt"
  - "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EntityIdResolversTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentTest.kt"
  - "backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt"
  - "backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt"
  - "backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt"
  - "backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt"
  - "docs/adr/0007-kotlin-ids-tags-and-serialization.md"
  - "docs/adr/0026-one-narrow-decision-model-per-slice.md"
  - "docs/catalogues/business-rules.md"
  - "docs/event-model/subscribe-student.md"
  - "docs/event-model/unsubscribe-student.md"
  - "docs/upstream/0014-entity-creator-without-events.md"
covered_digest: "v4:sha256:271d4e30b60921dd7b7653173dd454f532fd045b7c7954194f7a9a23c2aaee59"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 7/7
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261229-asq: verification report

**Goal:** the results and the slice packages of the subscribe and unsubscribe commands carry the full name of their
command, and nothing that is stored or sent changes.
**Verified:** 2026-12-29T02:02:03Z at HEAD `88c4cea1`, base `47344b45`.
**Status:** passed. **Re-verification:** yes, after two commits on top of `e5cd3668` (see "Since the first pass"). The
first pass ran at `e5cd3668` on 2026-12-29T02:00:19Z, and its test, lint and probe runs were not repeated.

## Since the first pass

- `279191e7` indents the three continuation lines of the G8 todos in the work plan. With runs of spaces and line breaks
  collapsed, the file is the same as at `e5cd3668`, so no word changed.
- `88c4cea1` adds this report and updates `.planning/STATE.md`: the quick task row, the last activity, and the two
  completed todos taken off the pending list. The SUMMARY is not in this range; it was committed before `e5cd3668`.
- `git diff --stat e5cd3668 HEAD` lists these three files only, and the same command over `backend`, `tooling`,
  `build-logic`, `docs` and `.claude` prints nothing. The evidence below holds at `88c4cea1`.

## Goal achievement

### Observable truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | Both commands return results and rejection tables under the full command name; the four old names are gone from code, tests and living documents | VERIFIED | Both contracts files read whole. `git grep -nwE` over the whole tree: outside records, one match, ADR-0018 line 18 (finding quoted at commit `6a9b2e6`, kept on purpose). Case-insensitive search without `-w` outside `.planning`: the same single match |
| 2   | Slices and their tests live in `slice.subscribestudent` and `slice.unsubscribestudent`, old packages gone | VERIFIED | Four renames in the diff; directory listing of `main` and `test`; `git grep -nwE 'slice[./](un)?subscribe'` matches records only; no short or brace form left |
| 3   | A decided and a restored result comes back over a real Axon Server with the same message type and JSON | VERIFIED | Observed independently, see "Wire probe": one probe, unchanged, passes at `47344b45` and at `e5cd3668` |
| 4   | Golden files, events, kernel contracts and rejection codes are as before | VERIFIED | `git diff --stat 47344b45 HEAD` over golden resources, contracts events, contracts kernel, `rejection-codes.md`, serialization `main` and command-service resources is empty. No string literal in `backend` was removed or changed; the only added ones are the three of the two new tests. The business rules catalogue differs only in the two paths and padding |
| 5   | The JSON of both cases of the unsubscribe result is pinned by a permanent test | VERIFIED | Both tests in `JsonRoundTripTest` assert the exact JSON and the read-back; both ran and passed |
| 6   | ADR-0026, ADR-0007, event model pages, catalogue, codebase map and `.claude/CLAUDE.md` name the new types and paths; historical records unchanged | VERIFIED | Documentation diff read; the changed line citations point at the lines they mean (`:254`, `:203`, `:217`, `:358`, line 145); the other line citations into changed files still hit the same content; `claude-md` lint step passes; no record of another task or phase is in the diff |
| 7   | The two todos of 2026-12-20 are completed with their outcome, and the two open resolver todos name existing files | VERIFIED | Both files are in `completed` with `status: completed` and an Outcome section, gone from `pending`; the two open todos carry the new paths and their line numbers hit the same declarations |

**Score:** 7/7 truths verified, 0 behavior-unverified.

### Required artifacts and key links

`verify.artifacts`: 6/6 passed. `verify.key-links`: 4/4 verified. The handlers return and reject with the new types, the
test wiring imports the new packages, the catalogue links to the moved tests, and CLAUDE.md matches the map. No value
rendered from a data source is involved, so no data-flow trace applies.

### Commit `e5cd3668` (added by the orchestrator)

- `docs/upstream/0014-entity-creator-without-events.md`: only the two slice paths changed, both files exist, and
  `checkUpstreamRecords` passes.
- Work plan, unit G8: marked done with the date and quick task 261229-asq. The formatting remark F-1 is fixed since.
- `git diff --stat e1516b16 HEAD -- backend tooling build-logic` prints nothing, so the evidence of the executor for the
  integration suites, Qodana and the full lint holds and was not repeated. The Qodana work directory is gone.

### Behavioral checks run

| Check | Result |
| ----- | ------ |
| `mise x -- ./gradlew :command-service:test --rerun :contracts-commands:check :serialization-jackson:check :serialization-jackson:test --rerun :architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun spotlessCheck checkAdrs checkUpstreamRecords --console=plain` | exit 0, `BUILD SUCCESSFUL` |
| Test results of that run | command-service unit 199, serialization 40, architecture-rules 88, code-rules 48; no failure, error or skip |
| `mise x -- scripts/lint.sh typos vale latin-script link-cycles link-anchors editorconfig claude-md` | 7 of 7 passed; Vale: 0 errors, 5 warnings |

### Wire probe

The probe of the plan (Block B) was extracted from the PLAN into a throwaway clone in the session scratchpad, so the
lane was not touched. It asserts the exact message type and JSON of eight results, decided and restored, of both
commands.

| Commit | Command | Result |
| ------ | ------- | ------ |
| `47344b45` | `:command-service:integrationTest --rerun --tests '*ResultWireProbeIntegrationTest'` | 1 test, 0 failures |
| `e5cd3668` | the same | 1 test, 0 failures |

The clone is deleted.

### Requirements coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| SUBS-01 | SATISFIED | Unit suite passes on the renamed slice; integration suites per the executor's evidence |
| SUBS-06 | SATISFIED | Unsubscribe tests pass; JSON of its result now pinned |
| SUBS-07 | SATISFIED | Sealed typed results and rejection codes unchanged in form; race and overload tests per the executor's evidence |
| IDEM-01 | SATISFIED | Restored outcomes observed by the wire probe; `IdempotencyTest` and `CommandOutcomesTest` pass |

### Anti-patterns

No `TBD`, `FIXME`, `XXX`, `TODO` or `HACK` marker in the changed code and documents (the one text match is the sentence
of CONCERNS.md that says none exist). No suppression or stub in the diff.

### Review questions of ADR-0029

Asked about the whole contracts files and slices, and about the class documentation, names and place of the other
created or changed artifacts.

| Artifact | Answer |
| -------- | ------ |
| `SubscribeStudent.kt`, `UnsubscribeStudent.kt` | Yes to all five: one command each with its result and codes, names state the command, place unchanged |
| The two moved slices and their tests | Yes. Place compared with `createcourse` and `registerstudent` beside them. `SubscriptionId` as a key name is already filed (todo, unit G9) |
| Two new tests in `JsonRoundTripTest` | Yes. The mapper's module holds the same tests of the subscribe and register results; `contracts-commands` has no test sources. The literal `not-subscribed` is a deliberate wire pin, as `course-full` in the neighbouring test, not a second owner |
| `EntityIdResolversTest`, `RejectionCatalogue.kt` | No new finding; their known items are filed (resolver tests, catalogue package) |
| ADR-0007, ADR-0026, UP-0014, event model pages | Yes; each note stands under More Information, links point at existing files |
| Map documents, CLAUDE.md, catalogue | Yes for the change; STRUCTURE.md lost the sentence that allowed the short forms |
| Todos and work plan | Yes |

## Findings

No blocker and no warning. Information only:

- **F-1 (work plan formatting), fixed in `279191e7`.** The continuation lines of the `- Todos:` bullet of G8 are
  indented like the neighbouring bullets. G8 keeps the planned steps below the outcome, as several done units of stages B
  and C do, so nothing stays open.
- **F-2 (SUMMARY out of date in one section).** "Changes that another lane has to make" lists the two edits that
  `e5cd3668` has since made. The SUMMARY is a record of its time; no action needed.
- **F-3 (no permanent guard of the message type).** No committed test pins the message type of a result. This is the
  stated decision of the plan (only the JSON is promised), and the value was measured again here.
- **F-4 (accepted exception).** ADR-0018 line 18 keeps `UnsubscribeResult.Rejected(code)` as a finding quoted at commit
  `6a9b2e6`.

## Advisory (new scope, unevidenced)

None.

## Human verification required

None.

---

_Verified: 2026-12-29T02:02:03Z_
_Verifier: Claude (gsd-verifier)_
