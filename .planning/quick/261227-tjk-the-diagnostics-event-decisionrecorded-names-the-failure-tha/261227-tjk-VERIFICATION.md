---
phase: quick-261227-tjk
verified: 2026-12-27T15:08:00Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".planning/quick/261227-tjk-the-diagnostics-event-decisionrecorded-names-the-failure-tha/261227-tjk-PLAN.md"
  - ".planning/quick/261227-tjk-the-diagnostics-event-decisionrecorded-names-the-failure-tha/261227-tjk-SUMMARY.md"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt"
covered_digest: "v4:sha256:1b35cb47545826ddf2f919833285c65a43c4cf8ee02a08e4f676b14b9433b7bd"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261227-tjk: Verification Report

**Goal:** `DecisionRecorded` names the failure that really happened, not the `CompletionException` around it.
**Verified:** 2026-12-27T15:08:00Z, at HEAD `4f0446da`, base `312d6b83`
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

All six are VERIFIED. Evidence follows the table.

| # | Truth | Status |
| - | ----- | ------ |
| 1 | A wrapped failure that is no conflict is recorded with the original type and message | VERIFIED |
| 2 | A `CompletionException` without a cause still gives a record, naming itself | VERIFIED |
| 3 | The unit of work raises the same failure as before, and a conflict is recorded as before | VERIFIED |
| 4 | `DecisionRecorded` stays version 1, and the summary gives the reason | VERIFIED |
| 5 | The todo is completed | VERIFIED |
| 6 | A test in `DecisionCaptureEngineTest` fails before the change; the service suites pass | VERIFIED |

1. `outcomeOf` takes the first entry of `causeChain()` that is no `CompletionException`. The named test passes, and so
   does the probe below.
2. The `?: error` fallback does it. The named test passes and fails when `FutureUtils.unwrap` replaces the line.
3. `outcomeOf` feeds an `onError` listener only, and the diff leaves the conflict branch alone. The probe saw the same
   raised classes on old and new code, and the conflict tests pass.
4. `git diff --exit-code 312d6b83 HEAD -- backend/contracts backend/serialization-jackson docs/adr` exits 0. The reason
   is in the SUMMARY section "Event version decision".
5. It lies in `todos/completed/` with `status: completed` and an Outcome, and is absent from `pending/`.
6. Red state reproduced. 193 unit, 13 component and 31 integration tests ran with 0 failures and 0 skipped.

**Score:** 6/6 truths verified (0 present, behaviour unverified)

**Event version (ADR-0023).** The reason holds. The policy asks for a new version when a field changes its meaning.
The KDoc of `failureType` said "the simple class name of the failure" before the change and says it now, so the wrapper
name was a wrong value and not a meaning.

### Red state, reproduced by the verifier

In a `git archive HEAD` copy under a `mktemp -d` directory (removed afterwards), with the old line
`DecisionRecord.Outcome.Failed(error.javaClass.simpleName, error.message)` back in place:

- Exactly one test of `DecisionCaptureEngineTest` failed:
  `a failure that arrives through a composed stage is recorded as the original failure and re-raised()`,
  `AssertionFailedError` at `DecisionCaptureEngineTest.kt:158`.
- With the committed file restored, all tests passed.
- With `FutureUtils.unwrap(error)` in place of the chain walk, exactly
  `a wrapper without a cause is recorded with its own type and message()` failed, with `NoSuchElementException`
  (no record at all). The second test therefore guards the fallback.

### Behavioural probe over the production wiring

A temporary test in the copy ran the real `CommandServiceConfigurationEnhancer`, event store transaction and
`EventAppender` over an in-memory engine that fails at one point.

| Failing point | Recorded type, old code | Recorded type, new code |
| ------------- | ----------------------- | ----------------------- |
| sourcing | `CompletionException` | `IllegalStateException` |
| `appendEvents` | `CompletionException` | `IllegalStateException` |
| `commit()` | `CompletionException` | `IllegalStateException` |
| `afterCommit` | `CompletionException` | `IllegalStateException` |
| handler throws after sourcing | `IllegalStateException` | `IllegalStateException` |
| handler returns a failed future after sourcing | `IllegalStateException` | `IllegalStateException` |

On the old code the message was wrong too (`java.lang.IllegalStateException: probe: commit`). The caller saw an
`ExecutionException` with an `IllegalStateException` cause at every point, on both versions. The probe also confirms
the claim in the todo's Outcome that every failure of the store was recorded wrongly. Axon Server itself was not made
to fail.

### Required Artifacts and Key Links

| Item | Status | Details |
| ---- | ------ | ------- |
| `DecisionCaptureEngine.kt` | VERIFIED | `verify.artifacts` 3/3; wired: `context.onError` calls `outcomeOf` |
| `DecisionCaptureEngineTest.kt` | VERIFIED | Two new tests; the direct-failure test keeps its assertions |
| completed todo | VERIFIED | `status: completed` |
| `outcomeOf` to `DecisionRecord.Outcome.Failed` | WIRED | `verify.key-links` 2/2 |
| `toEvent` to `DecisionRecorded.failureType` | WIRED | Copies `failureType` only; the message is not published |

Data flow: the value starts at the real failure of the unit of work, goes into `DecisionRecord` and from there into the
published event. No static or hard-coded value is on the way.

### Commands run by the verifier

| Command | Result |
| ------- | ------ |
| `:command-service:check`, its three suites with `--rerun` | BUILD SUCCESSFUL (detekt, Dokka from cache) |
| `:architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck` | BUILD SUCCESSFUL, up to date |
| `:koverVerify :checkCoverageTiers` | BUILD SUCCESSFUL |

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| DEMO-01 | SATISFIED for this item | A failed record now names the failure |

### Anti-Patterns

No debt marker, no new suppression, no `!!` and no line over 120 characters in the two changed Kotlin files. The
existing `UPSTREAM` markers and the one `@Suppress` predate the change.

### ADR-0029 review questions, on each whole artifact

| Artifact | 1 one purpose | 2 one owner | 3 links one way | 4 name |
| -------- | ------------- | ----------- | --------------- | ------ |
| `DecisionCaptureEngine.kt` | yes | yes for the change, which reuses `causeChain()` | yes | yes |
| `DecisionCaptureEngineTest.kt` | yes | no, predates the change (see below) | yes | yes |
| completed todo | yes | yes | yes | yes |

The one "no": the test holds its own private `causeChain()`, a copy of the private function of the engine file. It was
there at the base commit and this change does not touch it. The pending todo on the DCB conflict test names the test's
use of that knowledge. It is not a gap of this item.

## Gaps

None.

## Warnings for the orchestrator (not blocking)

1. The pending todo `2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner.md` cites
   `DecisionCaptureEngineTest.kt:212`. This change moved that line to 241; line 212 is now unrelated code. The SUMMARY
   reports the line drift of the engine file only.
2. `.planning/STATE.md` line 220 still lists the closed todo as pending, with a link to the old path. The plan leaves
   that file to the orchestrator.

## Notes

- `raised.cause shouldBeSameInstanceAs failure` cannot tell a wrapped failure from a bare one, because `get()` removes
  the wrapper. Truth 3 rests on the listener wiring and the old and new probe as well, not on that line alone.
- SUMMARY observation 1 (a wrapper without a cause in `ConflictRetryingCommandBus` gives the caller a
  `NullPointerException`) is out of scope and was not reproduced here. The mutation above confirms only that
  `FutureUtils.unwrap` does not return the wrapper in that case.

## Orchestrator gates, not run here

- `scripts/qodana.sh`
- The full lint, `mise x -- scripts/lint.sh`

---

_Verified: 2026-12-27T15:08:00Z_
_Verifier: Claude (gsd-verifier)_
