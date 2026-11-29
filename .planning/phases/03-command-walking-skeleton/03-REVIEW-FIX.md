---
phase: 03-command-walking-skeleton
fixed_at: 2026-11-29T00:00:00Z
review_path: /Users/afanasyev/Development/axon5-dcb-courses/.planning/phases/03-command-walking-skeleton/03-REVIEW.md
iteration: 1
findings_in_scope: 3
fixed: 3
skipped: 0
status: all_fixed
---

# Phase 3: Code Review Fix Report

**Fixed at:** 2026-11-29
**Source review:** /Users/afanasyev/Development/axon5-dcb-courses/.planning/phases/03-command-walking-skeleton/03-REVIEW.md
**Iteration:** 1

**Summary:**
- Findings in scope: 3 (fix_scope `critical_warning`: no critical finding, three warnings)
- Fixed: 3
- Skipped: 0

The five info findings (IN-01 to IN-05, one of them a necessity finding) are out of scope and remain in REVIEW.md.

## Fixed Issues

### WR-01: Invisible format characters pass the name rules and defeat course-name uniqueness

**Files modified:** `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt`,
`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt`,
`backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt`,
`backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt`,
`backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt`,
`docs/adr/0022-valid-by-construction-command-values.md`
**Commit:** e70bf65
**Status:** fixed: requires human verification (a rule change)
**Applied fix:** `CourseName` and `StudentName` now refuse Unicode format characters (category `Cf`) like control
characters, through one `internal` helper `isInvisibleCharacter`. `normalizeCourseName` drops format characters before the
NFKC step (not after it: a combining mark could otherwise compose with the letter before it and break idempotence), so the
validity rule and the uniqueness key agree. Tests: format characters rejected in both types (zero-width space, BOM, bidi
controls, word joiner, soft hyphen, ZWJ), a name of one invisible character rejected, the function drops them, the
NFKC-composition edge case, and a property over generated names. The ADR-0022 bounds, the normalisation, the
confirmation and the consequences are updated. Two tests that matched the old message `control characters` now match
`control or format characters`.
**Decision for the author:** rejecting every `Cf` character also rejects the zero-width joiner of emoji sequences and the
zero-width non-joiner that Persian and some Indic scripts need, for student names too. The ADR records this as a
consequence; narrow the rule for `StudentName` if such names matter. The change to `normalizeCourseName` is made before
any value is persisted, so the one-way caveat of ADR-0022 does not bite.

### WR-02: Shutting down the retry executor with `shutdownNow()` strands in-flight conflict retries

**Files modified:** `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`,
`backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/ConflictRetryExecutorTest.kt` (new),
`docs/adr/0024-bounded-conflict-retry-and-typed-overload.md`
**Commit:** 6111f1b
**Status:** fixed: requires human verification (a shutdown-ordering change)
**Applied fix:** `ConflictRetryExecutor.close()` calls `shutdown()` and waits up to 10 seconds for the scheduled retries
(the pool's default policy runs delayed tasks after `shutdown`), then falls back to `shutdownNow()`; an interrupt during
the wait forces `shutdownNow()` and restores the interrupt flag. I checked the Axon 5.4.2 `AsyncRetryScheduler` source: a
retry that conflicts again during the wait cannot schedule another one, so its stream fails with the pool's rejection
instead of hanging. The new `ConflictRetryExecutorTest` fails with `shutdownNow()` (verified) and passes now. ADR-0024
has a new "Shutdown lets scheduled retries run" decision bullet and a confirmation entry.

### WR-03: String-typed value deserializers accept any JSON scalar and misreport structured tokens

**Files modified:** `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt`,
`backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt`
**Commit:** 7cf4ccb
**Status:** fixed
**Applied fix:** `FromStringDeserializer` reads only a `VALUE_STRING` token and sends every other token to
`ctxt.handleUnexpectedToken`, as `CapacityDeserializer` does (`target.cast(...)` instead of an unchecked cast, because
warnings are errors). The module KDoc states the rule. Two new tests cover a number, a fraction, a boolean, an object and
an array for each of the five string-typed values (course name, student name, rejection code, course ID, student ID), and
a number, boolean or object in the name of a `RegisterStudent` and a `CourseDraft`. Both fail on the old code (verified).
No ADR described the lenient behaviour, so none changed.

## Verification

Gates ran in the isolated review-fix worktree (`.claude/worktrees/rf-03-21029-1795926717`, branch
`gsd-reviewfix/03-21029`), not in the main checkout, so rerun them there after the fast-forward if reproducibility
matters.

- `mise x -- ./gradlew build -x :build-logic:functionalTest :command-service:integrationTest --rerun --console=plain`:
  BUILD SUCCESSFUL in 1m 19s, with no failed task. Detekt ran on every source set with zero findings, and
  `:tooling:architecture:architectureTest` (including `RuleTagArchitectureTest`), the Kover verification and
  `checkCoverageTiers` passed. In that command line the bare `:command-service:integrationTest` is a task to run, so the
  integration suite ran against Axon Server and passed. `--rerun` applies only to that last task, so the unit tests of
  the touched modules were taken as up to date or from cache from direct runs earlier in the session
  (`:contracts-kernel:test`, `:serialization-jackson:test`, `:command-service:test`: all passed).
- `mise x -- editorconfig-checker`: exit 0.
- Each commit also passed the pre-commit hooks (format, gitleaks, reuse, typos, vale).
- Qodana was not run.

---

_Fixed: 2026-11-29_
_Fixer: Claude (gsd-code-fixer)_
_Iteration: 1_
