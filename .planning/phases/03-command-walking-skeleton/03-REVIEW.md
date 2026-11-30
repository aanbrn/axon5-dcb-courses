---
phase: 03-command-walking-skeleton
reviewed: 2026-11-30T00:00:00Z
depth: standard
files_reviewed: 14
files_reviewed_list:
  - .claude/CLAUDE.md
  - .claude/skills/verify-touched-modules/SKILL.md
  - .gitignore
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0014-claude-code-skills-and-mcp-servers.md
  - docs/catalogues/business-rules.md
  - docs/catalogues/rejection-codes.md
  - docs/event-model/subscribe-student.md
  - docs/tooling.md
  - governance/gsd-config-policy.json
  - scripts/doctor.sh
  - scripts/test-doctor.sh
findings:
  critical: 0
  warning: 3
  info: 6
  total: 9
  necessity: 1
status: issues_found
---

# Phase 3: Code Review Report

**Reviewed:** 2026-11-30
**Depth:** standard
**Files Reviewed:** 14
**Status:** issues_found

## Summary

The review covered the changes since `89c37c7`: the second race test (`one student races for four courses...`), the
restructured `inParallel` fixture, the new `verify-touched-modules` skill with its wiring (`.gitignore`,
`doctor.sh` allow-list and tests, `gsd-config-policy.json`, ADR-0004, ADR-0014, `docs/tooling.md`, `CLAUDE.md`), and the
regenerated catalogue and event-model pages.

Checks run during the review (all passed): `:contracts-kernel:detektTestFixtures`,
`:command-service:detektIntegrationTest`, `spotlessCheck`, Vale on the changed Markdown, `typos`,
`editorconfig-checker`, `reuse lint`, `scripts/test-doctor.sh` (375 passed), and
`:command-service:integrationTest --tests '*SubscribeRaceIntegrationTest' --rerun` three times in a row (green each
time, about 29 s each). The race test is deterministic by construction: the barrier releases the four first appends
together, all four decisions sourced the same head, so exactly one commits and three conflict, and the retry bound
(`maxRetries` 25) exceeds the worst case of four dispatches by a wide margin. The documentation, catalogue rows,
policy file, allow-list regex (including the look-alike directory case) and `doctor` tests agree with each other.

The defects found are in the restructured `inParallel` (a regression on the interrupt path and a silent path for
unexpected throwables) and in the wording of the new skill, which agents will follow literally: it misreads Qodana's
exit codes and contradicts itself on what a `build-logic` change requires.

## Warnings

### WR-15: `inParallel` re-sets the interrupt flag before `awaitTermination`, so an interrupted call skips the wait and reports a false suppressed exception

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:54-66`
**Issue:** The refactor changed the `InterruptedException` path. The old code let the exception propagate and cleared
the flag, so `finally` waited for the pool normally. The new code calls `Thread.currentThread().interrupt()` in the
`catch` block, and the `finally` block runs `pool.awaitTermination(...)` afterwards. `ThreadPoolExecutor.awaitTermination`
throws `InterruptedException` at once when the flag is set and the pool is not yet terminated, which is the usual state
right after `shutdownNow()` with interrupted-but-still-unwinding workers. The inner `catch (_: InterruptedException)`
then sets `terminated = false`, and the call adds `IllegalStateException("A task ignored the shutdown of the pool")` as
a suppressed exception. Two consequences: the diagnostic is false (no task ignored anything), and the call returns
without waiting for its threads, which breaks the KDoc guarantee that no thread of an earlier call is still working
when the next test starts. Nothing tests this path, so it went unnoticed.
**Fix:** Remember the interrupt, wait with the flag clear, and restore the flag after the wait:
```kotlin
var interrupted = false
...
} catch (e: InterruptedException) {
    interrupted = true
    failure = e
    null
} finally {
    pool.shutdownNow()
    val terminated =
        try {
            pool.awaitTermination(TERMINATION_SECONDS, TimeUnit.SECONDS)
        } catch (_: InterruptedException) {
            interrupted = true
            false
        }
    if (interrupted) Thread.currentThread().interrupt()
    if (!terminated) {
        failure?.addSuppressed(IllegalStateException("A task ignored the shutdown of the pool"))
        check(!succeeded) { "A task ignored the shutdown of the pool" }
    }
}
```
(`interrupted` is assigned in the `catch`, which runs before `finally`, so the flag is clear when `awaitTermination`
starts.) Add a test that interrupts the calling thread while the tasks are blocked and asserts that the call throws the
`InterruptedException`, carries no suppressed exception, and leaves no live worker.

### WR-16: The skill tells agents that every non-zero Qodana exit means findings, but `scripts/qodana.sh` also exits 1 and 2 for launcher errors

**File:** `.claude/skills/verify-touched-modules/SKILL.md:76`
**Issue:** "Exit 0 means zero problems. Any other exit means findings: fix them, commit, and run it again until it
exits 0." In `scripts/qodana.sh`, exit 2 is a usage error, exit 1 covers a project directory that contains `.idea/`, a
missing `qodana.yaml`, a failed or mismatching plugin download and a malformed pin, and `docker run` can fail with its
own codes (Docker not running, image pull failure). Only 255 means "problems exceed `failThreshold`". An agent that
follows the sentence literally will go looking for findings to fix after a launcher error, or will edit a file to make
the launcher happy, instead of reporting `blocked` as section 5 requires for a command that cannot run. The skill is the
instruction that agents obey without questioning, so its wording matters more than a normal comment.
**Fix:** State the codes: "Exit 0 means zero problems. Exit 255 means findings: read `$QODANA_WORK_DIR/results`, fix
them at their cause, commit and run again. Any other exit is a launcher or Docker failure and no analysis ran: report
the unit as `blocked` with the output (section 5)."

### WR-17: The skill contradicts itself on what a `build-logic` change requires

**File:** `.claude/skills/verify-touched-modules/SKILL.md:34-38` and `:49-50`
**Issue:** Section 1 says a change to the convention plugins in `build-logic/src/main/kotlin/**` "means the
regression-gate build **instead of** the per-module checks", and gives
`./gradlew build -x :build-logic:functionalTest`. Section 2 says anything under `build-logic/` needs
`./gradlew :build-logic:check`, which "includes the slow TestKit suite `:build-logic:functionalTest`". The only suite
that exercises a convention plugin end to end is the one section 1 excludes, and section 1 says "instead", so an agent
that reads section 1 first (it is the first thing it reads) satisfies the skill with a build that skips the
`build-logic` tests of its own change. That is the "narrower evidence" the skill exists to forbid. The two sections also
disagree on whether `build-logic` work needs Docker (the root `build` does, through `:command-service:check`).
**Fix:** Make the rule additive and explicit: "A change under `build-logic/` or any file in the list above needs both
`:build-logic:check` and the root build `build -x :build-logic:functionalTest`; run the root build second, because it
consumes the plugins the first one just tested." Replace "instead of" in section 1 accordingly.

## Info

### IN-22: `inParallel` ignores a stuck pool silently when an unexpected `Throwable` ends the call

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:47-72`
**Issue:** The old code caught `Throwable`, so every failure of the try block was recorded in `failure`. The new code
catches only `ExecutionException`, `TimeoutException` and `InterruptedException`. Any other throwable (an `Error`
from `submit` such as "unable to create native thread", a `CancellationException` from `get`) skips all three
`catch` blocks with `failure == null` and `succeeded == false`. In `finally`, a pool that does not terminate then
reaches `failure?.addSuppressed(...)` (a no-op on `null`) and `check(!succeeded)` (passes), so the stuck pool is
dropped without a trace. The KDoc promises that a call "that has not failed fails itself when a thread survives" and
that a failed call reports the surviving thread, and this path honours neither. The window is narrow, which is why
this is Info.
**Fix:** Track the unexpected throwable as well, for example `catch (e: Throwable) { failure = e; throw e }` as the
last clause (detekt's `TooGenericExceptionCaught` is what the refactor presumably avoided, so a
`try/finally`-scoped `var thrown: Throwable?` assigned through `runCatching` would do), or make the stuck pool fail the
call whenever `values == null && failure == null`.

### IN-23: `checkNotNull(failure)` in `inParallel` guards a state that cannot occur

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:73`
**Category:** necessity
**Issue:** `values` is `null` only when one of the three `catch` blocks ran, and each of them assigns a non-null
`failure` (`e.cause ?: e`, `e`, `e`). The `checkNotNull` cannot fire; it exists to satisfy the type checker because
`failure` is a `Throwable?` `var`. The shape that needs it (`values: List<T>?`, `failure: Throwable?`,
`succeeded: Boolean`, three mutually dependent variables) is also harder to read than the code it replaced, and
`succeeded` merely duplicates `values != null` because `values` is assigned only after `finally`. Evidence: the three
assignments at lines 49, 52 and 55.
**Fix:** Collapse the three variables into one outcome, for example a `Result<List<T>>` built in the try block
(`runCatching`-style with the `ExecutionException` unwrapped) and `return outcome.getOrThrow()` after the shutdown
handling; `getOrThrow()` removes both the guard and the `succeeded` flag. This also gives IN-22 a natural fix.

### IN-24: The skill says every command runs through `mise x --`, then lists commands that do not

**File:** `.claude/skills/verify-touched-modules/SKILL.md:15-16`
**Issue:** "Every command runs from the repository root through `mise x --` ... with `--console=plain`." Section 3 runs
`scripts/qodana.sh` bare, section 2 names `scripts/test-<name>.sh`, and section 1 uses `git`. An agent following the
first paragraph literally either wraps scripts in `mise x --` (harmless) or doubts the later bullets. Section 6 also
requires the command "verbatim", which makes the exact form matter.
**Fix:** "Every Gradle command and every tool pinned in `mise.toml` runs through `mise x --`; the repository scripts run
as written."

### IN-25: ADR-0014 overwrites its acceptance date, and `REQUIREMENTS.md` still states the narrow `.claude/` rule

**File:** `docs/adr/0014-claude-code-skills-and-mcp-servers.md:3`
**Issue:** The front matter `date` moved from `2026-11-25` to `2026-11-30`, while the body still records the vendored
skill as "chosen on 2026-11-25". The ADR now has one date for two decisions, and the original acceptance date is lost
(ADR-0004, amended the same day, shows the same convention, so this is at least consistent). Separately, the new
section says it amends AIDEV-02 and AIDEV-03, yet `.planning/REQUIREMENTS.md:213-214` is unchanged: AIDEV-03 still says
"only `.claude/settings.json` ... and `.claude/CLAUDE.md` are committed", which three exceptions now contradict (two
already did before this phase).
**Fix:** Keep `date` as the acceptance date and record the amendment in a dated line of the body (the ADR already has
one per decision), or document in `docs/adr/README` that `date` is the last-amended date. Update the AIDEV-03 and
AIDEV-02 text of `REQUIREMENTS.md` to name the exceptions.

### IN-26: The skill, which every executor and fixer obeys, is not a governed path

**File:** `.claude/skills/verify-touched-modules/SKILL.md` (and `governance/governed-paths.txt`)
**Issue:** ADR-0014 lists its controls: the `.gitignore` exception, the `doctor` allow-list and the whole-file pin of
the `agent_skills` mapping. The mapping is pinned, but the text it injects is not: `governance/governed-paths.txt`
has no entry for `.claude/skills/verify-touched-modules/**`, so an agent can weaken the skill (drop the Qodana step,
allow a suppression) with no ask prompt in the main checkout, and only the pull-request review would catch it. The ADR
argues that a weakened skill "cannot make CI pass", which is true for CI, but the stated purpose of the skill is the
evidence that agents give before CI. ADR-0004 calls the mapping "a trust boundary", and the text behind the mapping is
the other half of it. This is judgment, not a proven hole.
**Fix:** Add `.claude/skills/verify-touched-modules/**` to `governance/governed-paths.txt` (and the matching ask rules
that `checkClaudeAskRules` keeps in step), or state in the ADR that the skill text is deliberately ungoverned and why.

### IN-27: A timeout in one race test leaves its commands blocked at the barrier and starves the next test

**File:** `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt:101-109, 228-238`
**Issue:** If a first-round command never reaches its append (for example a decision that ends in a rejection before
any append, which the barrier does not count), the barrier never opens, `subscribeConcurrently` fails with a
`TimeoutException` after 90 s, and `releaseTheBarrier` only sets the reference to `null`. The `CompletableFuture`
that the waiting commands hold is never completed, so their pool threads stay blocked until `@AfterAll`. The pool is
shared by the two tests and has exactly `CONTENDERS` (40) threads: after a failure of the 40-contender test, the other
test cannot start its four commands, times out too, and reports a second, misleading failure. The second test is what
makes this reachable, because before this phase the class had a single test.
**Fix:** Have `ArrivalBarrier` expose a `release()` (or complete `released` exceptionally) and call it in
`releaseTheBarrier` before clearing the reference, or create the pool per test and `shutdownNow()` it in `@AfterEach`.

---

_Reviewed: 2026-11-30_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
