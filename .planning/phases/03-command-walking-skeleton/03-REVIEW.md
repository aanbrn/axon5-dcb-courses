---
phase: 03-command-walking-skeleton
reviewed: 2026-12-01T00:00:00Z
depth: standard
files_reviewed: 3
files_reviewed_list:
  - .claude/skills/verify-touched-modules/SKILL.md
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
findings:
  critical: 0
  warning: 2
  info: 3
  total: 5
  necessity: 0
status: issues_found
---

# Phase 03: Code Review Report

**Reviewed:** 2026-12-01
**Depth:** standard
**Files Reviewed:** 3
**Status:** issues_found

## Summary

This is an incremental review of the diff since `f795172`: the WR-15 fix (`InParallel.kt` restores the interrupt flag after the pool wait, and `InParallelTest.kt` is new), the WR-16 fix (Qodana exit codes in SKILL.md) and the WR-17 fix (the build-logic rule in SKILL.md).

The WR-15 fix does what it claims. I traced the interrupted-caller path and found it correct. `Future.get` clears the flag when it throws, so `awaitTermination` runs with a clear flag, and `shutdownNow` has already interrupted the workers. The flag is re-set after the wait, and the original `InterruptedException` is rethrown. The new test pins this path. It would fail on the old code, because the old code set the flag before `awaitTermination`, which then threw at once and added a suppressed exception. `:contracts-kernel:check` passes (BUILD SUCCESSFUL, detekt and Kover included; most tasks were up to date).

No Critical issues. The remaining problems are one residual correctness defect in the same function, one gap in the Qodana instructions, and three smaller items.

## Warnings

### WR-18: An interrupt during the pool wait is reported as "A task ignored the shutdown of the pool"

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:62-74`
**Issue:** When `awaitTermination` is cut short by an interrupt, the `catch` sets `interrupted = true` and returns `false`. The code then treats `terminated == false` as a task that survived the shutdown. Two wrong outcomes follow:
- On the success path, all results are present (`succeeded == true`) and the caller is interrupted during the wait. The call then throws `IllegalStateException("A task ignored the shutdown of the pool")`. No task ignored anything, and the real cause, an interrupt, is lost (the flag is restored, but the exception names the wrong problem).
- On a failed call, a bogus suppressed `IllegalStateException` is attached to the real failure.

This is the path the WR-15 change reworked, and the new `interrupted` bookkeeping already distinguishes the case. The KDoc promises that the call fails "when a thread survives", and that is not what happened here.
**Fix:** Tell the two causes apart and report only a real survivor as a stuck pool. For example:
```kotlin
val terminated =
    try {
        pool.awaitTermination(TERMINATION_SECONDS, TimeUnit.SECONDS)
    } catch (_: InterruptedException) {
        interrupted = true
        null // the wait was cut short; survivors are unknown
    }
if (interrupted) Thread.currentThread().interrupt()
if (terminated == false) {
    failure?.addSuppressed(IllegalStateException("A task ignored the shutdown of the pool"))
    check(!succeeded) { "A task ignored the shutdown of the pool" }
}
```
On the success path with `terminated == null`, throw `InterruptedException` (the flag is already restored) or return the values, and say which in the KDoc.

### WR-19: SKILL.md names `$QODANA_WORK_DIR/results` but the variable is normally unset

**File:** `.claude/skills/verify-touched-modules/SKILL.md:79-81`
**Issue:** The new text tells the agent to "read `$QODANA_WORK_DIR/results`" on exit 255. `scripts/qodana.sh` defaults the work dir to `${XDG_CACHE_HOME:-$HOME/.cache}/axon5-dcb-courses/qodana` and exports nothing. The skill sets the variable only for the parallel-wave case. An agent that ran the script with no override expands `$QODANA_WORK_DIR` to an empty string and looks in `/results`, which does not exist. The script prints the problems (`--print-problems`), but the instruction as written points at the wrong place.
**Fix:** Name the default: "read `results/` under the work dir (`${QODANA_WORK_DIR:-${XDG_CACHE_HOME:-$HOME/.cache}/axon5-dcb-courses/qodana}/results`), or the problems the run printed".

## Info

### IN-28: The `inParallel` KDoc omits the interrupt contract that the new test pins

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:11-29`
**Issue:** The KDoc describes timeouts, shutdown and the suppressed exception. It does not say that an interrupt of the calling thread makes the call wait for its threads, rethrow `InterruptedException` and leave the flag set. That behaviour is what WR-15 fixed and what `InParallelTest` specifies, so the documentation and the test disagree on what the contract is.
**Fix:** Add one sentence, for example: "If the calling thread is interrupted, the call still waits for its threads, then rethrows the `InterruptedException` with the interrupt flag set again."

### IN-29: The test covers only the interrupt path, and the other KDoc promises are untested

**File:** `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt:24-58`
**Issue:** Four behaviours the KDoc promises have no test:
- the exception unwrapping, where a task's exception is rethrown directly and not as an `ExecutionException`;
- the result order;
- the 60 s timeout;
- the survivor path, with its suppressed exception.

The last two are untestable as written, because `TASK_TIMEOUT_SECONDS` and `TERMINATION_SECONDS` are file-private constants of 60 s and 30 s. The class KDoc scopes the test to the interrupt path on purpose, so this is a coverage observation and not a defect. Two cheap tests, unwrapping and order, would pin the common path. Separately, if an assertion fails before `caller.join` completes, the caller thread and its 60 s sleeping tasks are left running into later tests.
**Fix:** Add tests for exception unwrapping and result order. Optionally make the two timeouts defaulted parameters of an internal overload so that the survivor and timeout paths can run in milliseconds. Interrupt `caller` in a `finally` or `@AfterEach` so a failed run does not leak threads.

### IN-30: The "regression-gate build" in SKILL.md is not the command of `workflow.test_command`

**File:** `.claude/skills/verify-touched-modules/SKILL.md:20-21,34-39`
**Issue:** The Why section says the regression gate is `workflow.test_command`. The skill's regression-gate command is `./gradlew build -x :build-logic:functionalTest --console=plain`. `.planning/config.json:55` runs `build -x :build-logic:functionalTest :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`. The difference is the extra `integrationTest` target and `--rerun`. Without `--rerun`, an up-to-date `:command-service:integrationTest` can pass the skill's command without having run. The new WR-17 text strengthens the impression that the two are the same build.
**Fix:** Either copy the config command into the skill, or state that the skill's build is the cacheable approximation of the gate and that the final proof is the gate itself.

---

_Reviewed: 2026-12-01_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
