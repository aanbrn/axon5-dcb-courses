---
phase: quick-261212-sq7
plan: 01
subsystem: contracts-kernel test fixtures
tags: [flaky-test, concurrency, InParallel, deterministic-test]
requires: []
provides:
  - "InParallelTest first-failure test ordered by latch rendezvous and an interrupt-proof join"
  - "InParallelTest deadline test with 1 s margins on every boundary"
affects: [contracts-kernel]
tech-stack:
  added: []
  patterns: ["order concurrent failures by synchronization edges (latch rendezvous, JLS 17.4.4 join), never by time or thread state"]
key-files:
  created: []
  modified:
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt
key-decisions:
  - "The inParallel fixture stays unchanged: its contract (the interrupt of the shutdown is not reported) is right; the test adapts to it"
  - "Deadline test uses a 3 s timeout, a 2 s first task and a 4 s second task so each of its three margins is 1 s"
requirements-completed: [TEST-14]
duration: 43 min
completed: 2026-12-12
status: complete
commits: 2
plan_head_before: 6e9652bb0e5d4d10e726f39c33273fdecff0e263
plan_head_after: e869a6ba82075e072849201fd0dee421ad59975f
actuals:
  tokens: 2600
  tasks: 3
  commits: 2
---

# Phase quick-261212-sq7 Plan 01: Fix the flaky InParallelTest Summary

The first-failure test of `InParallelTest` is now ordered by construction (a two-latch rendezvous inside both task bodies plus an interrupt-proof join on thread 1), and the deadline test has 1 s margins on all three boundaries.

## What was wrong

Task 1 could fail before task 0 had entered its body. The call took that failure, ran `shutdownNow`, and the shutdown interrupted task 0 (in the release latch of the fixture, or in whatever it waited on). The fixture drops that interrupt by contract, so the suppressed list was empty and the assertion `listOf("failed second")` failed (CI run 48970452243, commit aaa1287b). The earlier fixes only narrowed a time window; this one removes it.

## Commits

| Task | Commit | Subject |
|------|--------|---------|
| 1 | 5637a8e5 | test: order the two failures of the InParallel test by construction |
| 2 | e869a6ba | test: widen the margins of the InParallel deadline test to 1 s |
| 3 | none | stress and audit only, nothing to commit (no other test was in the class) |

Only `InParallelTest.kt` changed. The fixture, the gate configuration and the other tests are unchanged.

## RED control (Task 1, never committed)

The aaa1287b body of the first-failure test with `Thread.sleep(50)` as the first statement of task 0's branch, `@RepeatedTest(200)`: **200 tests, 200 failures, 0 errors**. Every failure is the suppressed-list assertion: `Missing elements from index 0 expected:<["failed second"]> but was:<[]>` (the CI failure, reproduced on demand). The root cause in the plan is confirmed. (The sleep is interrupted by the shutdown instead of the release latch; the mechanism is the same.)

## Stress record (never committed)

Run on the committed code at 5637a8e5 (first-failure variants) and e869a6ba (deadline variants); the test bodies are identical between those two commits.

| Variant | Repetitions | Failures | Errors | Test time | Gradle wall time |
|---------|-------------|----------|--------|-----------|------------------|
| control (old body + 50 ms delay in task 0) | 200 | 200 (expected RED) | 0 | 0.5 s | 9 s |
| plain (new body) | 1000 | 0 | 0 | 0.7 s | 2 s |
| delayed (50 ms before task 0 awaits) | 200 | 0 | 0 | 12.2 s | 13 s |
| jittered (0-20 ms busy-wait at every step boundary of both tasks) | 500 | 0 | 0 | 31.3 s | 32 s |
| deadlinePlain | 100 | 0 | 0 | 301.1 s | 5 m 2 s |
| deadlineShifted (first task up to 0.6 s later, second up to 0.6 s earlier) | 200 | 0 | 0 | 602.4 s | 10 m 3 s |
| restartMutantControl (fixture restarts the clock, second task up to 0.6 s late) | 20 | 20 (expected) | 0 | 87.0 s | 1 m 29 s |

The mutant failures are all `Expected exception java.util.concurrent.TimeoutException but no exception was thrown.`, so the deadline test still catches a restarted clock. The mutant was restored with `git checkout --` right after the run; `git status --porcelain`, `git ls-files -- '*Stress*'` and the testFixtures diff against aaa1287b all print nothing.

## Deadline test margins

| | Before | After |
|---|--------|-------|
| timeout T | 2 s | 3 s |
| first task f | 0.6 s | 2 s |
| second task s | 2.3 s | 4 s |
| m1 = T - f (first ends before the deadline) | 1.4 s | 1 s |
| m2 = s - T (second still running at the deadline) | 0.3 s | 1 s |
| m3 = f + T - s (second ends before a restarted wait would) | 0.3 s | 1 s |

The deadline test takes 3.017 s in the Task 2 run (the call ends at the deadline, the shutdown ends the sleeping task).

## Audit of the other six tests

| Test | Verdict | Reason |
|------|---------|--------|
| `a task that fails while an earlier task waits for ever ...` | not in the class | Task 0 can end only by the shutdown's interrupt (unreported) or after 60 s, past the 30 s deadline; task 1's failure is the only completed future in every interleaving; only its message is asserted |
| `a call whose tasks miss the deadline ...` | not in the class | The message is built from `isDone` before the shutdown; the 2 s margin of task 0 (which returns at once) is the wall-clock margin a deadline test needs by nature |
| `no wait restarts the clock ...` | not in the class; margins widened | Message built before the shutdown; thin wall-clock margins fixed by Task 2 (commit e869a6ba) |
| `results arrive in thread order ...` | not in the class | No task fails, so no shutdown happens before every result is in |
| `a number of threads or a timeout that is not positive ...` | not in the class | No task runs |
| `a call that is interrupted waits for its threads ...` | not in the class | The caller is interrupted only after `started` shows all four tasks in their bodies; each task ends with `InterruptedException` inside its `try`, so `ended` counts it; already ordered by construction |

No test was found in the class, so no further code commit, KDoc or stress method was added.

## Why this closes the class where three earlier fixes narrowed a window

The old test (a timed gap, then wider margins, then a thread-state wait) always left a window in which task 1's failure could reach the call, and its shutdown could reach task 0, before task 0 was in its body. Now every step that orders the two failures is a synchronization edge: the latches stop task 1 from failing early, and the join (`isAlive` false, JLS 17.4.4) stops task 0 from failing before thread 1's failure is in the queue. The only wait that can overlap the shutdown ignores its interrupt. No step depends on how long a thread runs; a stalled run ends in a `TimeoutException` at the 30 s deadline, never in a wrong order.

## Verification

Every command ran from the worktree root through `mise x --`, with `--console=plain` where Gradle.

| Command | Result | Commit |
|---------|--------|--------|
| `./gradlew :contracts-kernel:test --tests 'io.github.aanbrn.courses.contracts.kernel.InParallelTest' --rerun` | BUILD SUCCESSFUL, 7 tests, 0 failures | 5637a8e5 content |
| `./gradlew :contracts-kernel:check :koverVerify :checkCoverageTiers :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck` | BUILD SUCCESSFUL in 31 s | 5637a8e5 content |
| same `InParallelTest` test run | BUILD SUCCESSFUL, 7 tests; deadline test 3.017 s (awk bound 2.9 to 4.0 passes) | e869a6ba content |
| same full check command | BUILD SUCCESSFUL in 31 s | e869a6ba content |
| same full check command, final run | BUILD SUCCESSFUL (1 s, from the up-to-date state of identical inputs) | e869a6ba (HEAD) |
| `scripts/qodana.sh` (no argument, no baseline, own `QODANA_WORK_DIR`) | exit 0, 0 problems detected, ran on HEAD e869a6ba | e869a6ba |
| `scripts/lint.sh` | 12 steps, 12 passed, 0 failed, 0 skipped | e869a6ba (clean tree) |

Task 1 and Task 2 grep guards: `Thread.State` in code 0, `.join()` 1, `isAlive` 2, `countDown()` 3, `17.4.4` 2, both assertions verbatim 1 each, `@Test` 7, `DEADLINE = 3.seconds` 1, `DEADLINE_FIRST_MILLIS = 2_000L` 1, `DEADLINE_SECOND_MILLIS = 4_000L` 1, `within 3s` 1, `within 2s` 1, `git diff --name-only aaa1287b -- backend/` prints only `InParallelTest.kt`. Closing guards: governed-path diff against aaa1287b prints nothing.

The tracer gate: after commit 5637a8e5 the tracer `<verify>` re-ran green end to end before the expansion task.

## Deviations from Plan

None - plan executed exactly as written. One detail: the control's injected delay is interrupted in `Thread.sleep(50)` rather than in the release latch; the plan's stated outcome (200 repetitions, suppressed-list assertion fails) held in 200 of 200.

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- `InParallelTest.kt` exists with the two commits 5637a8e5 and e869a6ba as ancestors of HEAD.
- No stress file, fixture mutant or other change remains in the worktree (`git status --porcelain` is empty).
