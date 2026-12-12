---
phase: quick-261212-hgg
verified: 2026-12-12T12:30:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/quick/261212-hgg-do-the-todo-planning-todos-pending-2026-11-30-replace-identi/261212-hgg-PLAN.md"
  - ".planning/quick/261212-hgg-do-the-todo-planning-todos-pending-2026-11-30-replace-identi/261212-hgg-SUMMARY.md"
  - "backend/architecture-rules/build.gradle.kts"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt"
  - "backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt"
  - "docs/adr/0025-uuidv7-identifiers-from-one-generator.md"
  - "gradle/libs.versions.toml"
covered_digest: "v4:sha256:c01da7c85aab62fd73dc5bd2d11efadecb57daf8bb14ae2ee9e5f648bf933cf8"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261212-hgg: Verification Report

**Goal:** Do the todo "Replace the identifier rule's regular expressions with type-resolved checks": replace the regular
expressions of `IdentifierArchitectureTest` with type-resolved checks, fix the `inParallel` refinements it names, and
close the todo with an outcome.
**Verified:** 2026-12-12
**Status:** passed
**Re-verification:** Yes, after commit `a254f684` ("fix: resolve post-merge findings from the tooling batch"), which
changed `InParallelTest.kt` (wider timing margins) and `backend/architecture-rules/build.gradle.kts` (a comment line
rewrapped). The first report passed 8/8 and became stale because those two files changed. Truths 5 and 1 (the ones the
two files touch) were checked in full against the current tree; the others were given a quick regression check.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | The rules read compiled `main` classes of every backend module with ArchUnit (core library only), not source text | VERIFIED | The only change since the first report is a comment in `backend/architecture-rules/build.gradle.kts`: the lone `no` line is joined into "no third-party artifact and no test-fixtures variant" (the diff of `a254f684` shows no code line touched, and the cosmetic note of the first report is resolved). `IdentifierArchitectureTest.kt` is unchanged since the first report; `ClassFileImporter`, the `courses.backendProductionClasses` wiring and the exact-list assertions are intact. A grep for `Regex(`, `KotlinCodeView`, `shouldHaveSize` and `@Suppress` in `IdentifierArchitectureTest.kt` finds nothing. Re-ran `:architecture-rules:architectureTest --rerun`: `IdentifierArchitectureTest` 8 tests, 0 failures, 0 skipped, so the build script still hands the class directories to the tests. |
| 2 | The factory rule reports every assignable subclass and requires exactly `UuidGeneratorIdentifierFactory`; the WR-12 compiled equivalents are found | VERIFIED (regression check) | No file of this rule changed in `a254f684`; the probe test and the production test pass in the re-run above. |
| 3 | The UUID factory rule is an allowlist over `java.util.UUID` and `Uuid.Companion`; the JUG rule exempts only `Version7UuidGenerator.kt` in the kernel package | VERIFIED (regression check) | Unchanged files; the probe test and the scope test pass in the re-run. |
| 4 | Each rule has compiled probes whose tests assert the exact list of reported declarations; rules green on production; scope test guards modules and key classes | VERIFIED (regression check) | `IdentifierArchitectureTest` 8 tests, 0 failures, 0 skipped in `build/test-results/architectureTest` after the `--rerun`. |
| 5 | `inParallel` validates arguments, adds `timeout` (default 60 s), waits in completion order against one deadline from release, fails with the first failure in time plus suppressed others, `TimeoutException` with count and indexes, no restarted clock, interrupt contract kept | VERIFIED | `InParallel.kt` is unchanged and still has: `require` with the named value for `threads` and `timeout`; one `deadline = System.nanoTime() + timeout` computed right after `start.countDown()`; `completion.poll((deadline - now).coerceAtLeast(0))` per result, so the wait never restarts; `missedDeadline` message "N of M tasks did not finish within `<timeout>` (task indexes [...])"; `failuresLeftIn` attaching the other failures as suppressed; the interrupt branch that waits for the pool, rethrows and restores the flag. The seven tests of `InParallelTest.kt` after the margin change, each against the requirement, are in the table below. Re-ran `:contracts-kernel:test --rerun` (the first run of the requested command did not rerun this task, because `--rerun` applies only to the task before it, so I reran it alone): `InParallelTest` 7 tests, 0 failures, 0 skipped. |
| 6 | ADR-0025 carries the amendment and the rewritten Confirmation bullet; `docs/tooling.md` lists ArchUnit | VERIFIED (regression check) | Neither file changed since the first report (`git log` shows the ADR last changed by `244ce5e0`; `git status` shows no uncommitted change in `docs/`). |
| 7 | Disposition marks WR-12, WR-13, WR-14, IN-20, IN-21 `fixed`, WR-10 unchanged; todo closed with an Outcome | VERIFIED (regression check) | Not touched by `a254f684`; the first report's evidence stands. |
| 8 | Commit structure, no suppressions or governed-path changes by this item | VERIFIED | `a254f684` touches two files, neither a governed path (a test source and a build script comment). No `@Suppress` in `InParallelTest.kt`, `InParallel.kt` or `IdentifierArchitectureTest.kt`. The unused `kotlin.time.Duration.Companion.milliseconds` import was removed, and nothing else in the test references it (the test compiles, `-Werror` build is green). |

**Score:** 8/8 truths verified (0 behavior-unverified).

### `InParallelTest` after the margin change: what each test still proves

| Required behavior | Test | Still proves it? | Reasoning |
|-------------------|------|------------------|-----------|
| First failure in time wins while an earlier task waits (call fails at once, not at the deadline) | `a task that fails while an earlier task waits for ever fails the call with its own exception` | Yes | Now `timeout = LONG_TIMEOUT` (30 s). Task 0 sleeps 60 s, task 1 fails at once. The test expects `IllegalStateException` with the message "task 1 failed". A call that waited for the deadline would throw `TimeoutException` after 30 s, which `shouldThrow<IllegalStateException>` rejects. A call that reported the failure only after the sleeping task would hang 30 s and then time out, with the same result. So the "at once" property is still observable. The longer timeout removes a path on which a late thread start could turn the failure into a timeout. |
| Two failures: first in time reported, other suppressed | `when two tasks fail the call fails with the first failure in time and carries the other as suppressed` | Yes | Unchanged. The lower index fails 200 ms later, so an order by index would report "failed second" first. Message and `suppressed` list asserted exactly. |
| Timeout message with count and indexes | `a call whose tasks miss the deadline fails and says how many tasks and which did not finish` | Yes | `SHORT_TIMEOUT` is now 2 s. Task 0 returns at once (2 s of margin), tasks 1 and 2 sleep 60 s. Asserts "2 of 3 tasks did not finish within 2s" and "task indexes [1, 2]". `Duration.toString()` of `2.seconds` is `2s`, which matches the production message. Both count and indexes are asserted. |
| One deadline from release, no restart of the clock on each result | `no wait restarts the clock, so a second task that ends after the timeout fails the call` | Yes | Deadline 2 s, first task ends at 0.6 s, second at 2.3 s. With one deadline the call fails at 2.0 s with "1 of 2 ... task indexes [1]". If the clock restarted when the first result arrived, the second task would have until 2.6 s and finish at 2.3 s, so the call would return normally and `shouldThrow<TimeoutException>` would fail. So the test still separates the two implementations, with 0.3 s between the end of the second task and the restarted deadline (the same 0.3 s as before: 1.3 s against 1.7 s). The first task now ends 1.4 s before the deadline (it was 0.3 s), which was the fragile side. The corrected comment ("0.3 of the timeout", "1.15 of it", "until 1.3") matches the constants (600/2000, 2300/2000). |
| Results in thread order | `results arrive in thread order when every task ends within the timeout` | Yes | Unchanged (30 s timeout). |
| Argument validation with named values | `a number of threads or a timeout that is not positive is refused ...` | Yes | Unchanged. Four exact message assertions: `threads must be positive but was 0` and `-2`, `timeout must be positive but was 0s` and `-1s`. |
| Interrupt contract | `a call that is interrupted waits for its threads, rethrows the interrupt and keeps the interrupt flag` | Yes | Unchanged. Asserts the `InterruptedException`, no suppressed exception, all four threads ended before the call returned, and the flag restored. |

One remaining sensitivity, accepted: the "no restart" test needs the second task to end after the deadline, so a stall of
the calling thread of more than 0.3 s between `start.countDown()` and the deadline read would fail it. That is inherent
in a test that has to tell one deadline from a restarted one, and it is no worse than before.

### Required Artifacts

| Artifact | Status | Details |
|----------|--------|---------|
| `IdentifierArchitectureTest.kt` | VERIFIED | Unchanged; contains `ClassFileImporter`; 8 tests pass. |
| `backend/architecture-rules/build.gradle.kts` | VERIFIED | `CommandLineArgumentProvider` and the `courses.backendProductionClasses` property intact; only a comment rewrapped. |
| `identifierprobes/*.kt` (5 files) | VERIFIED | Unchanged; exercised by the passing probe tests. |
| `InParallel.kt` / `InParallelTest.kt` | VERIFIED | `timeout` parameter present; 7 passing tests with the wider margins. |
| ADR-0025, `docs/tooling.md` | VERIFIED | Unchanged. |
| Completed todo | VERIFIED | Unchanged. |

### Key Link Verification

| From | To | Via | Status |
|------|----|-----|--------|
| `build.gradle.kts` | `IdentifierArchitectureTest.kt` | system property `courses.backendProductionClasses` | WIRED (production tests pass after the re-run) |
| test | `UuidGeneratorIdentifierFactory` | `FACTORY_CLASS` constant, asserted exact | WIRED |
| test | `Version7UuidGenerator.kt` | `DEFAULT_GENERATOR_FILE` + package exemption | WIRED |
| ADR-0025 | test | Confirmation bullet and amendment name `IdentifierArchitectureTest` | WIRED |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Identifier rules and probes | `mise x -- ./gradlew :contracts-kernel:test :architecture-rules:architectureTest --rerun --console=plain` | BUILD SUCCESSFUL; `IdentifierArchitectureTest` 8 tests, 0 failures, 0 skipped | PASS |
| `inParallel` behavior | `mise x -- ./gradlew :contracts-kernel:test --rerun --console=plain` (alone, because `--rerun` in the combined command applied only to `architectureTest` and left `:contracts-kernel:test` UP-TO-DATE) | BUILD SUCCESSFUL; `InParallelTest` 7 tests, 0 failures, 0 skipped | PASS |

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| IDEM-04 (one guarded identifier source) | SATISFIED | The three rules guard the one generator and one factory over compiled classes. |
| TEST-14 (JUnit the only JVM runner) | SATISFIED | ArchUnit core library only; no JUnit engine added. |

### Anti-Patterns Found

None. No TBD, FIXME or XXX markers in the changed code. The cosmetic note of the first report about the lone `no` on a
comment line of `backend/architecture-rules/build.gradle.kts` is resolved by `a254f684`.

### Human Verification Required

None.

### Notes

- I did not re-run Qodana, `scripts/lint.sh`, Kover or the full build; this check covered the two requested Gradle tasks
  and the review of the two changed files.
- The change of `a254f684` is test-only and comment-only, so no production code changed.

## Gaps Summary

No gaps. The wider timing margins keep every `InParallelTest` case proving the behavior the plan requires, and both
requested Gradle tasks are green on the current tree.

---

_Verified: 2026-12-12 (re-verification)_
_Verifier: Claude (gsd-verifier)_
