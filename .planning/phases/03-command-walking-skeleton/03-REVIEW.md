---
phase: 03-command-walking-skeleton
reviewed: 2026-11-30T16:00:00Z
depth: standard
files_reviewed: 5
files_reviewed_list:
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
  - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  - docs/event-model/register-student.md
  - docs/upstream/0003-remote-conflict-classification.md
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
findings:
  critical: 0
  warning: 4
  info: 4
  total: 8
  necessity: 1
status: issues_found
---

# Phase 03: Code Review Report

**Reviewed:** 2026-11-30T16:00:00Z
**Depth:** standard
**Files Reviewed:** 5
**Status:** issues_found

## Summary

Five files were reviewed: the `inParallel` test fixture, ADR-0025, the register-student event-model page, the UP-0003
upstream record and the identifier architecture test. Claims in the documents were cross-checked against the source:
test names, rejection codes, `StudentName` limits, the UP-0003 marker sites and decoration order, the
`Version7UuidGenerator.kt` layout and the integration-test names. The necessity rubric
(`.claude/gsd-core/references/necessity-review.md`) was read and applied. No structural findings (fallow) were
supplied.

The document claims checked out except for the points below. The substantive defects are in code: the
`withoutArguments` helper of the architecture test does not do what its KDoc says, so the fix of WR-04 is incomplete
and a second `IdentifierFactory` subclass with a call in a default parameter still passes the guard (verified by
running the exact regexes). `inParallel` makes two promises its code cannot keep, and its one stuck-pool check is
unreachable.

## Warnings

### WR-08: `withoutArguments` does not empty nested parenthesised groups, so a second `IdentifierFactory` with a call in a default parameter is missed

**File:** `tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt:200-207`
**Issue:** The loop replaces every innermost group `\([^()]*\)` with `()` and stops when a pass changes nothing. The
replacement contains parentheses itself, so it can never be consumed by an enclosing group: for `((a))` the first pass
gives `(())`, the second pass matches the inner `()` and replaces it with the identical `()`, the loop stops, and the
outer group still holds its content. Any parameter default that contains a call therefore keeps its `=` in the
header, and `IDENTIFIER_FACTORY_SUPERTYPE` (`[^{=]*?`) stops scanning at that `=` before it reaches the supertype
list. I ran the two exact regexes on `class Second(val clock: Clock = Clock.systemUTC()) : IdentifierFactory()`: after
the loop the header is `class Second(val clock: Clock = Clock.systemUTC()) : IdentifierFactory()` unchanged, and the
supertype regex does not match. The same holds for `= compute(1)`. A class with a plain default (`= 1`) is caught,
which is the only form the probe covers (`Seeded`). The KDoc ("Empties every parenthesised group ... innermost first")
and the ADR confirmation ("on a second `IdentifierFactory` subclass") promise more than the code delivers. This is the
same hole that WR-04 closed for plain defaults, and the probe `Defaulted` cannot expose it because it is not a
subclass. Real code such as `class Foo(private val clock: Clock = Clock.systemUTC()) : IdentifierFactory()` would
slip past the rule that exists to stop it.
**Fix:** Blank the content of every group by depth instead of by repeated regex passes, keep the outermost
parentheses, and add the failing case to the probe (`PROBED_SUBCLASSES` becomes 7):

```kotlin
private fun withoutArguments(code: String): String {
    val result = StringBuilder(code.length)
    var depth = 0
    for (char in code) {
        when {
            char == '(' -> {
                if (depth == 0) result.append(char)
                depth++
            }
            char == ')' && depth > 0 -> {
                depth--
                if (depth == 0) result.append(char)
            }
            depth == 0 -> result.append(char)
        }
    }
    return result.toString()
}
```

```kotlin
class Clocked(val clock: Clock = Clock.systemUTC()) : IdentifierFactory()
```

Then remove `INNERMOST_PARENTHESES`.

### WR-09: `inParallel` returns without error when a worker survives the shutdown of a failed call, contradicting its KDoc

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:15-17, 46-50`
**Issue:** The KDoc says "The pool has terminated before the call returns, so no thread of an earlier call is still
working when the next test starts" and "A task has to finish, or react to the interrupt ..., or the call fails". Both
statements are false for the only path on which a task can still be running, a failed call. There `failure != null`,
so `check(terminated)` is skipped: `awaitTermination` times out after 30 seconds, the original exception is thrown,
and a worker that ignores the interrupt keeps drawing into the next test, which is the situation WR-07 set out to
exclude. Nothing reports it. The call also stalls 30 seconds before it throws. In addition, `awaitTermination` itself
can throw `InterruptedException` inside the `finally` block (the test thread is interrupted by a test timeout), which
replaces the real failure and drops the interrupt flag.
**Fix:** Report the stuck pool on the failure path as a suppressed exception, keep the interrupt flag, and make the
KDoc say what is true:

```kotlin
} finally {
    pool.shutdownNow()
    val terminated =
        try {
            pool.awaitTermination(TERMINATION_SECONDS, TimeUnit.SECONDS)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            false
        }
    if (!terminated) failure?.addSuppressed(IllegalStateException("A task ignored the shutdown of the pool"))
}
```

### WR-10: Impossible-state guard — the success-path `check(terminated)` of `inParallel` cannot fire

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:50`
**Category:** necessity
**Issue:** The guarded state, a pool that does not terminate although the call has not failed, cannot occur. The call
reaches `finally` without a failure only after `results.map { it.get() }` returned, which means every `FutureTask`
has completed. Every worker is then idle, so `shutdownNow()` terminates the pool at once and `awaitTermination`
returns `true`. The failing branch is therefore unreachable on that path, and the KDoc sentence "A task has to
finish ... within 30 seconds of the end of the call, or the call fails" describes a situation in which no task is
left running. The only case in which a task can outlive the call is a failed call, where the check is deliberately
skipped (WR-09).
**Fix:** Drop the success-path branch together with the 30-second sentence of the KDoc, and keep the termination wait
only as the bounded drain of the failure path (see WR-09).

### WR-11: `inParallel` waits for the results without a bound, so a deadlock turns a regression into a hanging build

**File:** `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt:39`
**Issue:** `it.get()` has no timeout. The helper exists to expose contention in the `timeOrdered()` lock and the
shared generators, and a bug that deadlocks them (or a task that never returns) hangs the test thread until the CI job
timeout instead of failing the test. The helper also reads the results in thread order, so a failure of the last
thread is seen only after the first threads have finished, and the other threads run on to completion in the
meantime.
**Fix:** Bound the wait with a deadline and let the timeout surface as a failure:

```kotlin
return results.map { it.get(TASK_TIMEOUT_SECONDS, TimeUnit.SECONDS) }
```

and document the bound next to the other constant. Catching `TimeoutException` falls through to the generic
`Throwable` branch, so the pool is still shut down.

## Info

### IN-16: ADR-0025 says "the JUG types stay inside this one class", but two classes use them

**File:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:122`
**Issue:** The same paragraph names `Version7UuidGenerator` and `MonotonicVersion7Source`, and both use JUG
(`Generators.timeBasedEpochRandomGenerator()` and `Generators.timeBasedEpochGenerator()` in
`Version7UuidGenerator.kt` lines 33 and 51-54). The two classes share one file, and `IdentifierArchitectureTest`
exempts that file by path (`DEFAULT_GENERATOR_PATH`), which is the rule that actually holds. "This one class" is wrong,
and it misstates the guard: the exemption is per file, so a third JUG-using class added to this file would also pass.
**Fix:** Write "The JUG types stay inside this one file, which the architecture rule exempts by its path".

### IN-17: ADR-0025 has ragged wrapping with lines of 136 and 137 characters

**File:** `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:26-28, 112-113, 211-212`
**Issue:** The 2026-11-30 edits left lines 27 (136 characters), 113 (137) and 212 (121 or more) far past the 120-column
width that every other line keeps, and cut the paragraph unevenly (line 26 ends after "the UUIDv7 rule had been written
for entity IDs only. The command identifier is generated by the JVM that sends the" in a single 136-character line,
then wraps at 119). Prettier runs with `proseWrap: preserve` and `.editorconfig` sets no Markdown line length, so
nothing flags it, but it breaks the "small diffs" convention that the other records follow (UP-0003 says so itself).
**Fix:** Re-wrap the three paragraphs at 120 columns.

### IN-18: UP-0003 records the maintainer's reply and the number of reviews inconsistently

**File:** `docs/upstream/0003-remote-conflict-classification.md:336-337, 349-351, 436-437, 202`
**Issue:** (a) The quoted reply of 2026-11-30 says the team "is hoped to have time to pick it up" by 5.8.0 (line 334-335),
but the next sentence of the record says "the reply indicates that the Framework team will pick the issue up"
(line 336-337), a stronger statement than the reply makes. (b) Lines 349-351 say the draft "went through an independent
review and the author's approval" before posting, while line 436 says it was posted "after two independent reviews";
line 440 describes one review before the revision. The record cannot say both. (c) Line 202 says "the heading of the
draft names the comment", but the heading at line 433 names only the target issue and the date; the comment URL is in
the Target line below it.
**Fix:** Word (a) as "hopes to have time", settle on the real number of reviews in (b) and use it in both places, and
in (c) point to the Target line of the draft instead of its heading.

### IN-19: register-student.md leaves a name that breaks the rules without a stated outcome

**File:** `docs/event-model/register-student.md:11-13`
**Issue:** The page says the result is `Registered` or a rejection with a stable code, and that the name is "trimmed and
limited to 100 characters before the command exists". `StudentName` counts Unicode code points (not characters, which
matters for emoji), also refuses control and format characters, and signals a violation by an
`IllegalArgumentException` at construction (`StudentName.kt` lines 15-21), not by a rejection code. A reader of the
rejection table finds no code for an invalid name and no pointer to where it surfaces.
**Fix:** Say "limited to 100 Unicode code points, with no control or format characters, and refused at construction (so
no rejection code exists for it, ADR-0022)".

---

_Reviewed: 2026-11-30T16:00:00Z_
_Reviewer: Claude (gsd-code-reviewer)_
_Depth: standard_
