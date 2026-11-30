---
phase: 03-command-walking-skeleton
reviewed: 2026-11-30T16:00:00Z
depth: standard
files_reviewed: 2
files_reviewed_list:
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
findings:
  critical: 0
  warning: 3
  info: 2
  total: 5
  necessity: 0
status: issues_found
---

# Phase 03: Code Review Report

**Reviewed:** 2026-11-30T16:00:00Z
**Depth:** standard
**Files Reviewed:** 2
**Status:** issues_found

## Summary

Two files were reviewed: the `inParallel` test fixture and the identifier architecture test. Both were reviewed in the
context of `KotlinCodeView` and `ArchitectureScopes`, which the architecture test depends on. The gradle-best-practices
skill has no bearing on these two Kotlin sources (no build script is in scope), so it produced no findings.

The earlier review findings that these files address (WR-01 to WR-11, IN-01 to IN-19) were not re-reported. WR-10 (the
success-path `check(terminated)`) stays deferred as recorded.

The architecture test has two remaining false-negative routes, found by tracing the regexes: an anonymous
`IdentifierFactory` subclass inside an argument list is invisible since the `withoutArguments` fix (confirmed by running
the same regex and masking over four sample inputs), and an import of `kotlin.uuid.Uuid.Companion` without a member
name bypasses the UUID factory rule. `inParallel` can lose the root cause of a failed run when an earlier task hangs
or fails first.

## Warnings

### WR-12: An anonymous `IdentifierFactory` subclass inside an argument list is invisible to the rule

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:203-220`
(`withoutArguments`), used at `192-195`
**Issue:** `withoutArguments` empties every outermost parenthesised group and drops everything nested in it, so a
subclass declared inside an argument is never seen by `IDENTIFIER_FACTORY_SUPERTYPE`. I ran the same masking and regex
over four inputs:

- `IdentifierFactory.setInstance(object : IdentifierFactory() {})` is not found.
- `register(object : IdentifierFactory() { override fun generate() = "x" })` is not found.
- `class H(val f: IdentifierFactory = object : IdentifierFactory() {})` is not found.
- `val x = listOf(1).map { object : IdentifierFactory() {} }` is found, because braces are not stripped.

The first form is the most natural way to install a second factory, since `IdentifierFactory.setInstance(...)` is its
registration point. The KDoc says the rule finds "an anonymous one too", and the class-level contract is "exactly one
production class extends Axon's `IdentifierFactory`", so the claim is false for this shape. The probe test only
covers `val anonymous = object : IdentifierFactory() {}` at top level. This blind spot was introduced by the WR-08
fix, which made the stripping total.

**Fix:** Run the supertype scan on the content of every group as well, recursively, and add a probe:
```kotlin
private fun identifierFactorySubclassesIn(source: String): List<String> =
    subclassesIn(KotlinCodeView.of(source))

private fun subclassesIn(code: String): List<String> =
    IDENTIFIER_FACTORY_SUPERTYPE.findAll(withoutArguments(code)).map { it.value.trim() }.toList() +
        outermostGroups(code).flatMap(::subclassesIn)

/** The text between each outermost pair of parentheses of [code]. */
private fun outermostGroups(code: String): List<String> {
    val groups = mutableListOf<String>()
    var depth = 0
    var start = 0
    code.forEachIndexed { index, char ->
        when {
            char == '(' -> if (depth++ == 0) start = index + 1
            char == ')' && depth > 0 -> if (--depth == 0) groups += code.substring(start, index)
        }
    }
    return groups
}
```
Add `val installed = IdentifierFactory.setInstance(object : IdentifierFactory() {})` and
`class Defaulted2(val f: IdentifierFactory = object : IdentifierFactory() {})` to the probe source and raise
`PROBED_SUBCLASSES` to 9.

### WR-13: An import of `Uuid.Companion` without a member name bypasses the UUID factory rule

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:240-246`
**Issue:** `RANDOM_UUID_CALL` catches `Uuid.random()`, `Uuid.Companion.random()`, the import of a named factory, and an
import of `Uuid` or `Uuid.Companion` under `as`. Three routes to the same factories stay unmatched:

- `import kotlin.uuid.Uuid.Companion.*` followed by `random()` or `generateV4()`. The alternation needs a member name
  after `Companion.`, and `*` is not one.
- `import kotlin.uuid.Uuid.Companion` followed by `Companion.random()`. The call has no `Uuid.` prefix, and the import
  has no `as`.
- `with(Uuid) { random() }`, which uses the companion as a receiver.

The rule's contract is "no production source uses a UUID factory other than the default generator". The
earlier warnings WR-01 and WR-06 were the same class of gap and were fixed, so this one should be closed the same way.
The third route is implausible enough to leave to review, but the first two are plain imports.

**Fix:** Add one alternative that flags an import of the companion when no member name follows, and add probes for both
imports:
```kotlin
"|\\bkotlin\\s*\\.\\s*uuid\\s*\\.\\s*Uuid\\s*\\.\\s*Companion\\b(?!\\s*\\.\\s*\\w)" +
```
A named member after `Companion.` keeps being decided by the existing alternative, and `.*` (`\w` does not match `*`) is
flagged. Raise `PROBED_UUID_FACTORIES` by the number of probe lines added, and update the KDoc of `RANDOM_UUID_CALL`.

### WR-14: `inParallel` loses the root cause when an earlier task hangs or fails after a later one

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:43-49`
**Issue:** The results are collected with `results.map { it.get(...) }` in thread order, so the call reports the
first failure by thread index, not by time. Two consequences:

- If task 3 fails and task 0 is blocked because of that failure (for example, it waits for a result that never comes),
  the call waits 60 seconds for task 0 and then throws a bare `TimeoutException`. The real exception of task 3 is
  dropped without a trace: it is not rethrown and not suppressed. The test fails with a message that points at the
  symptom, not the cause.
- If several tasks fail, only the lowest-indexed exception is reported and the others are lost.

The KDoc advertises the timeout as the way a deadlock "fails the test", so this is the path it is meant to serve.
`TimeoutException` also has no message, so it does not say which thread or how many results were missing.

**Fix:** When the call fails, attach the failures of the other tasks that have already finished. For example, in the
`catch (e: Throwable)` and `ExecutionException` branches, before the `finally` runs `shutdownNow()`:
```kotlin
private fun <T> List<Future<T>>.otherFailures(): List<Throwable> =
    filter { it.isDone && !it.isCancelled }
        .mapNotNull { runCatching { it.get() }.exceptionOrNull()?.let { t -> (t as? ExecutionException)?.cause ?: t } }
```
and `addSuppressed` each one that is not `failure` itself. For the timeout, give the exception a message:
`throw TimeoutException("$done of $threads results after ${TASK_TIMEOUT_SECONDS}s")`. Keep `results` visible outside the
`try` block so the `catch` branches can reach it.

## Info

### IN-20: The probe tests assert a count of matches, not which sources matched

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:124, 146, 183`
**Issue:** `shouldHaveSize PROBED_...` passes whenever the number of matches equals the constant. A regex change that
stops matching one shape (such as `generateV7NonMonotonicAt`) and starts matching another (such as `Uuid.parse`) leaves
the count unchanged, so the probe stays green while the rule has a hole. The probes are the only guard of these regexes
and each WR fix in this file has added a line plus a bump of the constant.
**Fix:** Assert the matched texts, for example
`randomUuidCallsIn(source) shouldContainExactlyInAnyOrder listOf("Uuid.Companion.generateV4", ...)`, and drop the
`PROBED_*` constants.

### IN-21: `inParallel` validates nothing and its timeout is not a per-task deadline

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:28-29, 43`
**Issue:** Two small gaps.

- `threads <= 0` fails inside `Executors.newFixedThreadPool` with an `IllegalArgumentException` that does not name
  the parameter, and the KDoc does not say so.
- The 60 seconds restart at every `get`: a task that runs 100 seconds passes if the task before it ran 60 seconds
  (task i may take up to 60 * (i + 1) seconds), so "a task has to finish within that time" holds for the first task
  only. A hung task is still caught, so this is about the accuracy of the contract, not about hangs.

**Fix:** `require(threads > 0) { "threads must be positive, was $threads" }` first. Take one deadline, such as
`val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TASK_TIMEOUT_SECONDS)`, and pass
`(deadline - System.nanoTime()).coerceAtLeast(0)` in nanoseconds to each `get`, or reword the KDoc to say that the
60 seconds apply to each wait.

---

_Reviewed: 2026-11-30T16:00:00Z_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
