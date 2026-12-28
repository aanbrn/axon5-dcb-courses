---
phase: quick-261227-w69
verified: 2026-12-28T00:22:12Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/quick/261227-w69-a-command-that-fails-with-a-wrapper-without-a-cause-reaches/261227-w69-PLAN.md"
  - ".planning/quick/261227-w69-a-command-that-fails-with-a-wrapper-without-a-cause-reaches/261227-w69-SUMMARY.md"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt"
covered_digest: "v4:sha256:0c9d22fd06d5467ad133acc90022deda311d05900bab61ae69e1453841002716"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick item 261227-w69: a wrapper without a cause reaches the caller. Verification Report

**Goal:** A command that fails with a wrapper without a cause reaches its caller as that failure and not as a
`NullPointerException`, on the first attempt and after a scheduled retry. A wrapper with a cause is still unwrapped,
and conflicts are still retried and reported as before.
**Verified:** 2026-12-28T00:22:12Z, on the lane at `b2c4bbb2` (item commits `210f3ff1`, merged as `62ddfbd5`, and `a15b95b5`)
**Status:** passed
**Re-verification:** Yes, a renewal after `a15b95b5` closed finding F2; the first run had no gaps

The full build, the lint and Qodana of the lane pass on `b2c4bbb2`. Since the first run this item changed only in
`ConflictRetryTest.kt` (`a15b95b5`) and in the section "After the merge" of its summary. The production code of the
retry is unchanged since `210f3ff1`.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | A causeless `CompletionException` on the first dispatch reaches the caller as that instance, after one dispatch | VERIFIED | Test at `ConflictRetryTest.kt:197` passes in the build report; it fails on the old code with `NullPointerException: unwrap(...) must not be null` (own run) |
| 2 | The same after a scheduled retry, and no caller waits for good | VERIFIED | Test at line 207 passes; it fails on the old code, and with only `attempt` corrected it ends in `TimeoutException` (own run) |
| 3 | The policy gets that exception, finds no conflict and does not retry | VERIFIED | `attempt` hands `failure` to `afterFailure`, which calls `policy.defineFor`; the real `conflictRetryPolicy` gives 1 dispatch |
| 4 | A wrapper with a cause is still unwrapped before the policy judges it | VERIFIED | Test at line 181 passes; with the unwrapping removed only this test fails (own run) |
| 5 | Conflicts are retried and reported as an overload as before | VERIFIED | The 14 earlier tests are unchanged and pass; own old/new comparison shows no difference for any non-causeless shape up to two wrappers |
| 6 | Proven by tests that fail before the change, one for each of the two places | VERIFIED | Reproduced independently: old code 15/17, only `attempt` corrected 16/17, new code 17/17 |
| 7 | The suites of `:command-service` pass | VERIFIED | Lane build `BUILD SUCCESSFUL` (`b3.rc` 0): 199 unit, 13 component, 31 integration tests, 0 failed or skipped; `ConflictRetryTest` 17/17 |
| 8 | No comment or document outside `CONVENTIONS.md` still calls `unwrap` safe for every failure; the summary names the line | VERIFIED | `git grep` for `unwrap`: only `.planning/codebase/CONVENTIONS.md:281` and its generated copy `.claude/CLAUDE.md:197` recommend it without the exception; the summary names both lines |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

The own runs compiled the retry sources of `210f3ff1~1`, `210f3ff1` and two mutants with `kotlinc` 2.5.0 (strict
JSR-305 and JSpecify) into the session scratchpad and ran the built `ConflictRetryTest` class against each through the
JUnit launcher. No Gradle build was started. The four runs were repeated on the test classes of `b2c4bbb2`, with the
same results.

### Required Artifacts

| Artifact | Expected | Status | Details |
|----------|----------|--------|---------|
| `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt` | Guard in `attempt`, outcome of a retry passed on unchanged | VERIFIED | Lines 139 to 143 and 160; `relay` is removed and nothing refers to it |
| `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt` | One test per place and one for the unwrapping that stays | VERIFIED | Lines 180 to 216; `policyOf` (lines 67 to 71) gives the seeded 1 ms policy to `busFor` and to the test of the unwrapping |

### Key Link Verification

| From | To | Via | Status | Details |
|------|----|-----|--------|---------|
| `CommandServiceConfigurationEnhancer.kt` | `ConflictRetry.kt` | decorator registration | WIRED | `verify.key-links` 2/2; the enhancer tests pass |
| `ConflictRetryTest.kt` | `ConflictRetry.kt` | real bus over a scripted bus | WIRED | Mutants of the production code turn the tests red |
| `ConflictRetryingCommandBus` | the callers above it | failure passed up | WIRED | Read in the Axon sources: `InterceptingCommandBus`, the incoming handler of `DistributedCommandBus` and `AxonServerCommandBusConnector` call no `unwrap` on the failure; `ExceptionConverter` walks `getCause` only, so no second `NullPointerException` follows |

### Data-Flow Trace (Level 4)

Not applicable: no rendered data. The failure value is traced in truths 1 to 4.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Old code fails the two causeless tests | JUnit launcher on the old classes | 17 found, 2 failed | PASS |
| Only `attempt` corrected leaves the retry path broken | JUnit launcher on the partial classes | 17 found, 1 failed (`TimeoutException`) | PASS |
| Unwrapping removed is caught | JUnit launcher on the mutant | 17 found, 1 failed | PASS |
| Old and new outcomes over 8 failure shapes, returned, composed and thrown, after 0 to 2 conflicts | probe over both class sets | Every difference is a causeless wrapper: `NullPointerException` or no answer before, the failure now | PASS |
| Three nested wrappers after a conflict | same probe | `get()` reports one layer more than before and the same as the first attempt, as the summary says | PASS |

The probe also shows that a causeless `ExecutionException` is fixed by the same guard, beyond the goal.

### Probe Execution

None declared. Step 7c skipped.

### Gate results of the lane (run by the orchestrator, read from `w68/`)

| Gate | Result |
|------|--------|
| `./gradlew build` on `b2c4bbb2` | PASS (`b3.rc` 0) |
| lint on `b2c4bbb2`, 17 steps | PASS (`l3.rc` 0): 16 passed, 0 failed, `eol` skipped on the dirty tree; `shell-tests-and-isolation` excluded |
| shell tests, on an earlier state | PASS (`lint-b.rc` 0); the later commits change no shell file |
| Qodana on `b2c4bbb2` | PASS (`q3.rc` 0), 0 problems |

### Requirements Coverage

| Requirement | Source Plan | Description | Status | Evidence |
|-------------|-------------|-------------|--------|----------|
| SUBS-07 | 261227-w69-PLAN.md | Bounded transparent retry; business rejections typed, never technical errors | SATISFIED | Truths 1 to 5 |

### Placement of the changed lines and tests

**Production.** The guard could stand in `attempt`, in `afterFailure`, in a private helper next to `causeClasses` and
`isConflict`, or in both `attempt` and the old `relay`. `attempt` is the right place: it is where the raw stage failure
arrives, and `afterFailure`, `finalFailure`, `causeClasses` and `isConflict` below it all expect the original failure.
With `relay` gone there is one unwrapping site, so a helper would add a name and no reuse. `FutureUtils.alsoComplete`
does in the Axon library what `relay` did minus the unwrapping, and its removal is needed: the old `relay` hung on a
wrapper around a causeless wrapper. The comment sits on the line it explains and is correct.

**Tests.** The three tests stand after `a failure that is not a conflict ends the retries and reaches the caller
untranslated` (line 168) and before `a retry that the stopped executor rejects ...` (line 219), inside the group about
which failure reaches the caller. The other places compared were next to the first-attempt test at line 108, which
would split the three, a new test class, which would split the specification of one bus, and
`DecisionCaptureEngineTest`, whose `a wrapper without a cause is recorded with its own type and message` covers the
capture, not the retry. The chosen place is right. The new tests carry no `SUBS-07` tag, like their untagged
neighbours of the same kind.

### Review questions of ADR-0029, whole artifacts

| Artifact | 1 one purpose | 2 one owner | 3 one-way links | 4 name states purpose |
|----------|---------------|-------------|-----------------|-----------------------|
| `ConflictRetry.kt` | Yes: retry conflicts on the handling side and report exhaustion | No, see F3 and F5 | Yes: imports Axon only, KDoc cites records and its own declarations | No for the file name, see F5 (older than this item) |
| `ConflictRetryTest.kt` | Yes: specifies the retry bus without Spring or a store | Yes | Yes | Yes |

### Findings

| # | File | Severity | Finding |
|---|------|----------|---------|
| F1 | `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt:151` | Resolved, outside this item | Qodana on `8b238d11`: `UnusedSymbol` (High) and `Annotator` (Moderate), property `courses` of `TaggedCourses` was never used, on a line of `264d4404` (item 261227-w6a). `8be831ff` reads the collection in its test, and Qodana now reports 0 problems |
| F2 | `ConflictRetryTest.kt:67-71,185-189` | Resolved | The test of the unwrapping took the default delays and an unseeded random, against the class KDoc. `a15b95b5` wraps `policyOf(MAX_RETRIES)`, the seeded 1 ms policy that `busFor` now shares. The test still fails when the unwrapping is removed |
| F3 | `ConflictRetry.kt:140`, `capture/DecisionCaptureEngine.kt:322` | Info | "A wrapper without a cause is itself the failure" is now stated and implemented in both files. They differ in what they unwrap (one layer against every `CompletionException`), so a shared helper would change one of them. The plan decided against it; question 2 is answered "No" here only for the shared sentence |
| F4 | `docs/upstream/0021-*.md`, `0026-*.md` | Info | Read, not run: Axon 5.4.3 `AsyncRetryScheduler` (lines 124 to 143) calls `unwrap` with no guard, so restoring Axon's chain would pass `null` on for a causeless wrapper. The removal of the decorator also removes this guard, and no record says so. The plan's reason for no marker ("nothing to remove") does not cover that removal. The planner was also to report the wrong nullness declaration of `FutureUtils.unwrap` to the author; the orchestrator should make sure this reaches the author |
| F5 | `ConflictRetry.kt` | Info, older than this item | The file is not named after its main declaration, and `isConflict` repeats the conflict test of `DecisionDraft.outcomeOf`. Both have pending todos (`2026-12-20-rename-retry-conflictretry-kt-...`, `2026-12-20-give-the-dcb-conflict-test-of-a-failure-one-owner`) |

No `TBD`, `FIXME`, `XXX`, `TODO` or suppression was added by the change.

### Human Verification Required

None.

### Gaps Summary

No gap in the goal of this item. The guard and the removal of `relay` are the smallest change that closes both paths,
and the tests were reproduced as failing without it. F1 and F2 are resolved. F3 to F5 stay as notes and block nothing;
the orchestrator reports the nullness point of F4 to the author.

---

_Verified: 2026-12-28T00:22:12Z_
_Verifier: Claude (gsd-verifier)_
