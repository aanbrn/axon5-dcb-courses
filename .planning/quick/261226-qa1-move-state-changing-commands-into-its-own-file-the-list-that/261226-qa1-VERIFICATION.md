---
phase: quick-261226-qa1
verified: 2026-12-26T13:16:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/quick/261226-qa1-move-state-changing-commands-into-its-own-file-the-list-that/261226-qa1-PLAN.md"
  - ".planning/quick/261226-qa1-move-state-changing-commands-into-its-own-file-the-list-that/261226-qa1-SUMMARY.md"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/StateChangingCommands.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/StateChangingCommandsTest.kt"
covered_digest: "v4:sha256:a676d8b92b2d763051520e4c86774c6f3a583dfb3a3d7f6a65a055c6aa732b01"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick Task 261226-qa1: Move STATE_CHANGING_COMMANDS into its own file. Verification Report

**Goal:** the list that every new state-changing command joins stands in `idempotency/StateChangingCommands.kt`,
`CommandOutcomes.kt` holds only the outcome restoration, every citation of the old place names the new one,
`.claude/CLAUDE.md` is regenerated, and the behaviour is unchanged.

**Judged at:** HEAD `293d5dc8`. The item is commits `09ae1441` and `10a03472`, compared with base `9d7749f1`. The full
checks ran at `66a22666`; the section "Re-verification at 293d5dc8" says what was checked again.
**Status:** passed
**Re-verification:** Yes, the first report became stale because later commits changed `.claude/CLAUDE.md`.

## Re-verification at 293d5dc8

Since `66a22666` came item `261226-qa2` (`fd3aa308`, `3e3f02d5`) and a follow-up of the codebase map (`293d5dc8`).

| Check | Result |
|---|---|
| `git diff --stat 66a22666 HEAD` for `backend/command-service`, `backend/contracts`, `backend/serialization-jackson`, `backend/test-support`, `docs`, `STRUCTURE.md`, this item's todo (both places), `CommandContractArchitectureTest.kt` and this item directory | empty, so the Kotlin, resend and contract evidence below still holds |
| `.claude/CLAUDE.md` changes | the naming convention, the `CommandServiceConfiguration` row and the architecture rules bullet; none is a line of this item |
| `ARCHITECTURE.md` and `CONCERNS.md` changes | the same two rows in the first; two moved line numbers of other concerns in the second (lines 170 and 179) |
| This item's lines at HEAD | `CLAUDE.md:387` and `ARCHITECTURE.md:260` name `StateChangingCommands.kt` and `StateChangingCommandsTest`; `CONCERNS.md:188,190` are unchanged |
| `git grep` for `CommandOutcomesTest` and `CommandOutcomes.kt` in `.claude` and `.planning/codebase` | one line, `CONCERNS.md:188`, the range of the restoration |
| `scripts/lint.sh claude-md claude-md-citations link-cycles link-anchors` in L | 4 passed, 0 failed |

The diff is not empty for the architecture suites: `261226-qa2` moved a naming rule from `:architecture-rules` into
`ProductionFunctionNamingArchitectureTest` of `:code-rules`. The suite results quoted for truth 4 are those of
`66a22666`, which holds this item. No result of these suites at `293d5dc8` existed when this report was written, and no
Gradle was run here; the later change belongs to the verification of `261226-qa2`. This item added no production
function, so the moved rule has nothing of it to judge.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|---|---|---|
| 1 | The list is declared in `StateChangingCommands.kt`, and the file declares nothing else | VERIFIED | The file holds four imports, one KDoc and `val STATE_CHANGING_COMMANDS` (lines 16-22) |
| 2 | `CommandOutcomes.kt` holds only the restoration, its class unchanged | VERIFIED | The base file without its lines 4-7 and 16-30 equals the new file (`diff` exit 0) |
| 3 | A contracts command missing from the list fails `StateChangingCommandsTest` | VERIFIED | Planted in a scratch clone: `UnsubscribeStudent` removed, the test FAILED at `StateChangingCommandsTest.kt:23`, `BUILD FAILED`. It passes on the committed content. Reach: see warning W-1 |
| 4 | Behaviour unchanged, and the module check and both architecture suites pass | VERIFIED | The moved KDoc and list differ from the base only in the name of the test; `IdempotencyInterceptor.kt` has no diff; the idempotency tests and the resend integration test pass; the full gate at `66a22666` is from the `261226-qa0` verifier (below) |
| 5 | Every living text that cited the old place or test names the new one | VERIFIED | `git grep` outside dated records finds no citation of `CommandOutcomes.kt` as the place of the list, and no `CommandOutcomesTest` as its guard. The remaining mentions are about the restoration |
| 6 | The concern in `CONCERNS.md` claims what its two checks enforce and leaves the parameter count to the developer | VERIFIED | `CONCERNS.md:190` read against `CommandContractArchitectureTest.kt:45-69`: it selects `*Result` names, checks the sealed interface, one `data object`, one `data class Rejected` implementing `Rejection`, and does not count parameters. The range `CommandOutcomes.kt:48-81` is `ResultShape` |
| 7 | The generated sections of `.claude/CLAUDE.md` equal their sources | VERIFIED | `claude-md` lint step: 7 sections equal what `generate-claude-md` writes; the diff is the one bullet at line 387, identical to `ARCHITECTURE.md:260` |
| 8 | The todo lies in `.planning/todos/completed` with its outcome | VERIFIED | Renamed from `pending/`, with `status: completed`, `completed: 2026-12-26` and `## Outcome` |

**Score:** 8/8 truths verified (0 present, behavior-unverified).

### Required Artifacts and Key Links

`verify.artifacts`: 5/5 passed. `verify.key-links`: 3/3 verified (interceptor default parameter to the list, test to the
list, `CLAUDE.md` to `ARCHITECTURE.md`). No data-flow trace applies: nothing here renders data.

### Commands run at 66a22666

| Command | Result |
|---|---|
| Scratch clone at `66a22666`: `:command-service:test --rerun --tests '...command.idempotency.*' :command-service:integrationTest --rerun --tests '*IdempotencyIntegrationTest' --no-build-cache` | `BUILD SUCCESSFUL in 1m 36s`; `CommandFingerprintTest` 7, `CommandOutcomesTest` 18, `IdempotencyMetadataProviderTest` 3, `IdempotencyTest` 11, `StateChangingCommandsTest` 1, `IdempotencyIntegrationTest` 5; 0 failures, 0 skipped |
| Same clone, `UnsubscribeStudent` removed from the list: `:command-service:test --rerun --tests '*StateChangingCommandsTest'` | exit 1, 1 test completed, 1 failed; clone removed afterwards |
| In L: `mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles link-anchors` | 4 passed, 0 failed |
| Four `diff` comparisons of the production and test files with `9d7749f1` | Only the planned change: the test name in the moved KDoc |

The focused tests ran in a clone, not in L, so that they would not share build outputs with the other verifier.

The broad gate was not run here. The report of the `261226-qa0` verifier records, on `66a22666`, one run of
`:command-service:check`, the three suites of the service with `--rerun`, `checkTestFixtures`, both architecture suites,
`:koverVerify`, `:checkCoverageTiers` and `spotlessCheck`: `BUILD SUCCESSFUL in 2m 40s`, with 190, 13, 31, 87 and 46
tests and 0 failures. The result files of those suites in L show the same counts. Qodana and the whole
`scripts/lint.sh` belong to the orchestrator on the merged batch.

### Requirements Coverage

| Requirement | Status | Evidence |
|---|---|---|
| IDEM-01 | SATISFIED | Complete since phase 3; the move keeps it (truths 2 to 4, resend integration test) |

### ADR-0029 review questions

| Artifact | 1 purpose | 2 one owner | 3 direction | 4 name |
|---|---|---|---|---|
| `StateChangingCommands.kt` | yes | yes | yes | yes |
| `CommandOutcomes.kt` | yes | yes | yes | yes |
| `StateChangingCommandsTest.kt` | yes | yes | yes | yes |
| `CommandOutcomesTest.kt` | yes | yes | yes | yes |
| `ARCHITECTURE.md`, `STRUCTURE.md`, `.claude/CLAUDE.md` (changed lines) | yes | yes, see I-2 | yes | yes |
| `CONCERNS.md` (changed concern) | yes | see I-1 | yes | yes |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` or `@Suppress` in the four Kotlin files.

| # | Severity | File | Finding |
|---|---|---|---|
| W-1 | Warning, predates this task | `StateChangingCommandsTest.kt:27-35` | The completeness test lists only the top-level classes of the `commands` package (`Files.list` does not recurse, and names with `$` are dropped). A command in a subpackage or nested in another class would not be seen, and no rule found in the architecture suites forbids either. All four commands are top-level in that package today. The code moved unchanged. Read from the code, not planted |
| I-1 | Info | `.planning/codebase/CONCERNS.md:190` | The new sentence spells out the result shape that `CommandContractArchitectureTest.kt:14-16` and `CONVENTIONS.md:77-78` state, where `write-codebase-map` section 2 asks for a citation. The plan chose this text on purpose (planning decision 5), to show what the check leaves open |
| I-2 | Info, predates this task | `.planning/codebase/ARCHITECTURE.md:260` | The bullet names no owner, although ADR-0021 states the rule (`docs/adr/0021-idempotency-keys-inside-the-decision.md:127`) |

### Places outside the task files

- `.planning/STATE.md:186` still links the todo under `pending/`, a path that no longer exists, also in the uncommitted
  edit of that file seen at `293d5dc8`. The SUMMARY reports it, and the orchestrator regenerates the Pending Todos.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md:495` cites `ARCHITECTURE.md:260`. It is a dated record, and
  the SUMMARY reports it.
- `docs/agent-skills-survey.md:388,398` record a trial input at an older commit and correctly stay as they are.

No second copy of the list itself was found.

### Human Verification Required

None. The SUMMARY marks the `CONCERNS.md` sentence for judgement (D4); it was compared with the rule it describes
(truth 6).

### Gaps Summary

None. The goal is achieved.

---

_Verified: 2026-12-26T13:16:00Z_
_Verifier: Claude (gsd-verifier)_
