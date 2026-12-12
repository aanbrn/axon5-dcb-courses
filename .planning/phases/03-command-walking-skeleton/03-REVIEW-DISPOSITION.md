---
phase: 03
review: 03-REVIEW.md
titles: json
findings:
  - id: WR-24
    severity: warning
    disposition: fixed
    title: "Base comparison false-FAILs `rest-of-context-unchanged` when the base is already in the new shape"
  - id: IN-38
    severity: info
    disposition: deferred
    title: "`date:` exemption is unconditional, and nothing ties the new date to the update note"
  - id: IN-39
    severity: info
    disposition: deferred
    title: "IN-37 wording \"turned away with nothing stored\" still reads as a rejection"
  - id: IN-40
    severity: info
    disposition: skipped
    title: "The two self-test scripts are not run by CI or by the Gradle build"
  - id: IN-41
    severity: info
    disposition: deferred
    title: "Comment lines overrun the column limit that surrounding lines keep"
  - id: WR-20
    severity: warning
    disposition: fixed
    title: "`decision-sections-unchanged` passes when the last line of the ADR is altered by appended text"
  - id: WR-21
    severity: warning
    disposition: fixed
    title: "A valid ADR without a `## Decision Drivers` section always fails the base comparison"
  - id: WR-22
    severity: warning
    disposition: fixed
    title: "A structured answer with the wrong shape exits 5 and leaves an empty verdict file"
  - id: WR-23
    severity: warning
    disposition: fixed
    title: "The front matter `date` is defined as the day of the last update, and the gate pins it to the old value"
  - id: IN-34
    severity: info
    disposition: deferred
    title: "A failed run leaves the verdict of an earlier run in the output directory"
  - id: IN-35
    severity: info
    disposition: deferred
    title: "The pointer patterns have no word boundary and cover only some identifier families"
  - id: IN-36
    severity: info
    disposition: deferred
    title: "`shape-check.sh` is not run on the committed ADRs by any standing check"
  - id: IN-37
    severity: info
    disposition: fixed
    title: "ADR-0020 says \"rejected\" for the outcome that is really \"nothing appended\""
  - id: IN-31
    severity: info
    disposition: deferred
    title: "New SKILL.md line exceeds the 120-column wrap used by the rest of the file"
  - id: IN-32
    severity: info
    disposition: deferred
    title: "SKILL.md still describes the work directory only through the unset variable"
  - id: IN-33
    severity: info
    disposition: deferred
    title: "KDoc names TimeoutException by its fully qualified name although it is imported"
  - id: WR-18
    severity: warning
    disposition: fixed
    title: "An interrupt during the pool wait is reported as \"A task ignored the shutdown of the pool\""
  - id: WR-19
    severity: warning
    disposition: fixed
    title: "SKILL.md names `$QODANA_WORK_DIR/results` but the variable is normally unset"
  - id: IN-28
    severity: info
    disposition: deferred
    title: "The `inParallel` KDoc omits the interrupt contract that the new test pins"
  - id: IN-29
    severity: info
    disposition: deferred
    title: "The test covers only the interrupt path, and the other KDoc promises are untested"
  - id: IN-30
    severity: info
    disposition: deferred
    title: "The \"regression-gate build\" in SKILL.md is not the command of `workflow.test_command`"
  - id: WR-15
    severity: warning
    disposition: fixed
    title: "`inParallel` re-sets the interrupt flag before `awaitTermination`, so an interrupted call skips the wait and reports a false suppressed exception"
  - id: WR-16
    severity: warning
    disposition: fixed
    title: "The skill tells agents that every non-zero Qodana exit means findings, but `scripts/qodana.sh` also exits 1 and 2 for launcher errors"
  - id: WR-17
    severity: warning
    disposition: fixed
    title: "The skill contradicts itself on what a `build-logic` change requires"
  - id: IN-22
    severity: info
    disposition: deferred
    title: "`inParallel` ignores a stuck pool silently when an unexpected `Throwable` ends the call"
  - id: IN-23
    severity: info
    disposition: deferred
    title: "`checkNotNull(failure)` in `inParallel` guards a state that cannot occur"
  - id: IN-24
    severity: info
    disposition: deferred
    title: "The skill says every command runs through `mise x --`, then lists commands that do not"
  - id: IN-25
    severity: info
    disposition: deferred
    title: "ADR-0014 overwrites its acceptance date, and `REQUIREMENTS.md` still states the narrow `.claude/` rule"
  - id: IN-26
    severity: info
    disposition: deferred
    title: "The skill, which every executor and fixer obeys, is not a governed path"
  - id: IN-27
    severity: info
    disposition: deferred
    title: "A timeout in one race test leaves its commands blocked at the barrier and starves the next test"
  - id: WR-12
    severity: warning
    disposition: fixed
    title: "An anonymous `IdentifierFactory` subclass inside an argument list is invisible to the rule"
  - id: WR-13
    severity: warning
    disposition: fixed
    title: "An import of `Uuid.Companion` without a member name bypasses the UUID factory rule"
  - id: WR-14
    severity: warning
    disposition: fixed
    title: "`inParallel` loses the root cause when an earlier task hangs or fails after a later one"
  - id: IN-20
    severity: info
    disposition: fixed
    title: "The probe tests assert a count of matches, not which sources matched"
  - id: IN-21
    severity: info
    disposition: fixed
    title: "`inParallel` validates nothing and its timeout is not a per-task deadline"
  - id: WR-08
    severity: warning
    disposition: fixed
    title: "`withoutArguments` does not empty nested parenthesised groups, so a second `IdentifierFactory` with a call in a default parameter is missed"
  - id: WR-09
    severity: warning
    disposition: fixed
    title: "`inParallel` returns without error when a worker survives the shutdown of a failed call, contradicting its KDoc"
  - id: WR-10
    severity: warning
    disposition: deferred
    title: "Impossible-state guard — the success-path `check(terminated)` of `inParallel` cannot fire"
  - id: WR-11
    severity: warning
    disposition: fixed
    title: "`inParallel` waits for the results without a bound, so a deadlock turns a regression into a hanging build"
  - id: IN-16
    severity: info
    disposition: deferred
    title: "ADR-0025 says \"the JUG types stay inside this one class\", but two classes use them"
  - id: IN-17
    severity: info
    disposition: deferred
    title: "ADR-0025 has ragged wrapping with lines of 136 and 137 characters"
  - id: IN-18
    severity: info
    disposition: deferred
    title: "UP-0003 records the maintainer's reply and the number of reviews inconsistently"
  - id: IN-19
    severity: info
    disposition: deferred
    title: "register-student.md leaves a name that breaks the rules without a stated outcome"
  - id: WR-06
    severity: warning
    disposition: fixed
    title: "Identifier architecture rule misses `Uuid.generateV7NonMonotonicAt` and a `Uuid.Companion` alias"
  - id: WR-07
    severity: warning
    disposition: fixed
    title: "`inParallel` overstates its failure contract, and a failed run leaves workers drawing"
  - id: IN-13
    severity: info
    disposition: fixed
    title: "`register-student.md` lists `idempotency-key-reused` but never mentions the idempotency criterion of the boundary"
  - id: IN-14
    severity: info
    disposition: fixed
    title: "ADR-0025 does not record that an idempotency key now has 74 random bits and carries its creation time"
  - id: IN-15
    severity: info
    disposition: fixed
    title: "UP-0003 does not name the marker in `CommandServiceConfigurationEnhancer.kt` where it lists the marker sites"
  - id: WR-04
    severity: warning
    disposition: fixed
    title: "`IDENTIFIER_FACTORY_SUPERTYPE` misses a second `IdentifierFactory` whose header contains `=`"
  - id: WR-05
    severity: warning
    disposition: fixed
    title: "Upstream records state that the comments are \"not posted\" while the same records say they are published"
  - id: IN-10
    severity: info
    disposition: fixed
    title: "`register-student.md` omits the `idempotency-key-reused` row that every other slice page lists"
  - id: IN-11
    severity: info
    disposition: fixed
    title: "The UUIDv7 checks and the thread helper are repeated across tests"
  - id: IN-12
    severity: info
    disposition: fixed
    title: "The identifier rules block version 4 and 3 factories only, so the \"one source\" claim has unguarded routes"
  - id: WR-01
    severity: warning
    disposition: fixed
    title: "`RANDOM_UUID_CALL` can be bypassed through the `Uuid.Companion` spelling"
  - id: WR-02
    severity: warning
    disposition: fixed
    title: "`IDENTIFIER_FACTORY_SUPERTYPE` matches any constructor call after a comma, and its KDoc claims otherwise"
  - id: WR-03
    severity: warning
    disposition: fixed
    title: "ADR states that `unguessable()` is lock-free; JUG's generator takes a lock"
  - id: IN-01
    severity: info
    disposition: fixed
    title: "\"74 random bits\" is 73 for `timeOrdered()`"
  - id: IN-02
    severity: info
    disposition: fixed
    title: "The generator exemption is by file name only"
  - id: IN-03
    severity: info
    disposition: fixed
    title: "\"whatever the wall clock does\" overpromises; a forward clock jump persists"
  - id: IN-04
    severity: info
    disposition: fixed
    title: "ADR describes the pre-lock design in two places"
  - id: IN-05
    severity: info
    disposition: open
    title: "Generality without instantiation — `UuidGenerator` substitution through `ServiceLoader` has one implementation"
  - id: IN-06
    severity: info
    disposition: fixed
    title: "ADR-0025 says `unguessable()` is lock-free, but JUG takes a lock on every call"
  - id: IN-07
    severity: info
    disposition: fixed
    title: "`Both` KDoc states the opposite call order from the code"
  - id: IN-08
    severity: info
    disposition: fixed
    title: "The UUIDv7 assertion helper and its constants are duplicated in four places"
  - id: IN-09
    severity: info
    disposition: fixed
    title: "Small reliability gaps in `CommandServiceComponentTest`"
open: 1
total: 65
recorded: 2026-12-01T04:12:29.559Z
---

# Phase 03: Code Review Disposition

| Finding | Severity | Disposition | Source |
|---------|----------|-------------|--------|
| WR-24 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-38 | info | deferred | info finding of the tenth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) and folded into the todo "Generalize the reader gate beyond ADRs" (2026-12-01) (not in the current review) |
| IN-39 | info | deferred | info finding of the tenth review round; deferred under the author's rule of 2026-11-30; the ADR-0020 reader test was rerun after IN-37 and passed in round 1, and the wording stays for the author's reading at UAT test 116 (not in the current review) |
| IN-40 | info | skipped | not a defect: the required lint job's step "Run shell tests" in .github/workflows/ci.yml runs every scripts/*/test-*.sh, including both scripts/adr tests (not in the current review) |
| IN-41 | info | deferred | info finding of the tenth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) and folded into the todo "Generalize the reader gate beyond ADRs" (2026-12-01) (not in the current review) |
| WR-20 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-21 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-22 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-23 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-34 | info | deferred | info finding of the ninth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) and folded into the todo "Generalize the reader gate beyond ADRs" (2026-12-01) (not in the current review) |
| IN-35 | info | deferred | info finding of the ninth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) and folded into the todo "Generalize the reader gate beyond ADRs" (2026-12-01) (not in the current review) |
| IN-36 | info | deferred | info finding of the ninth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) and folded into the todo "Generalize the reader gate beyond ADRs" (2026-12-01) (not in the current review) |
| IN-37 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-31 | info | deferred | info finding of the eighth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| IN-32 | info | deferred | info finding of the eighth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| IN-33 | info | deferred | info finding of the eighth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| WR-18 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-19 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-28 | info | deferred | info finding of the seventh review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| IN-29 | info | deferred | info finding of the seventh review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| IN-30 | info | deferred | info finding of the seventh review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| WR-15 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-16 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-17 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-22 | info | deferred | info finding of the sixth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| IN-23 | info | deferred | info finding of the sixth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| IN-24 | info | deferred | info finding of the sixth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| IN-25 | info | deferred | info finding of the sixth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| IN-26 | info | deferred | info finding of the sixth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| IN-27 | info | deferred | info finding of the sixth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) (not in the current review) |
| WR-12 | warning | fixed | limit of the regular-expression identifier rule; each fix of this rule opened new bypasses in five review rounds, so the author stopped the loop on 2026-11-30 and a todo replaces the rule's regular expressions with Konsist or PSI analysis of types and imports (not in the current review) — fixed by quick task 261212-hgg in db6f51d6 (compiled probes for an anonymous subclass passed as an argument, as the default value of a constructor property and built inside a lambda, each reported by the rule; `IdentifierFactory.setInstance` is absent from Axon 5.4.1, so that input has no probe and the call-argument probe stands for it, because an anonymous class compiles to the same class file whichever function receives it; finding text in 03-REVIEW.md at 89c37c7b) |
| WR-13 | warning | fixed | limit of the regular-expression identifier rule; each fix of this rule opened new bypasses in five review rounds, so the author stopped the loop on 2026-11-30 and a todo replaces the rule's regular expressions with Konsist or PSI analysis of types and imports (not in the current review) — fixed by quick task 261212-hgg in 95e77e42 (probes for `import kotlin.uuid.Uuid.Companion` followed by `Companion.random()` and for `with(Uuid) { random() }`, each reported by the rule; route 1, `import kotlin.uuid.Uuid.Companion.*`, has no probe because the Kotlin compiler rejects an import on demand from an object, `importedMember` probes the nearest spelling that compiles; finding text in 03-REVIEW.md at 89c37c7b) |
| WR-14 | warning | fixed | test-helper refinement of inParallel; the author stopped the phase 03 review and fix loop on 2026-11-30 after five rounds, production code is unaffected (not in the current review) — fixed by quick task 261212-hgg in ad3035f3 (InParallelTest proves that a failing task is reported while an earlier task waits, that the first of two failures in time is reported with the other suppressed, and that a missed deadline fails with a TimeoutException that names how many tasks and which did not finish; finding text in 03-REVIEW.md at 89c37c7b) |
| IN-20 | info | fixed | limit of the regular-expression identifier rule; each fix of this rule opened new bypasses in five review rounds, so the author stopped the loop on 2026-11-30 and a todo replaces the rule's regular expressions with Konsist or PSI analysis of types and imports (not in the current review) — fixed by quick task 261212-hgg in db6f51d6 and 95e77e42 (the probe tests of the subclass, UUID factory and JUG rules assert the exact list of reported declarations, built from Kotlin references to the probes, with the negative probes referenced too; finding text in 03-REVIEW.md at 89c37c7b) |
| IN-21 | info | fixed | test-helper refinement of inParallel; the author stopped the phase 03 review and fix loop on 2026-11-30 after five rounds, production code is unaffected (not in the current review) — fixed by quick task 261212-hgg in ad3035f3 (InParallelTest proves that a non-positive threads or timeout is refused with a message that names the value, and that one deadline from the release of the tasks fails a second task that ends after the timeout but before twice the timeout; finding text in 03-REVIEW.md at 89c37c7b) |
| WR-08 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-09 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-10 | warning | deferred | necessity finding: the success-path check(terminated) in inParallel cannot fire but costs nothing as a guard; GSD keeps necessity findings out of the default fix scope, and the author's rule of 2026-11-30 ends the phase 03 review and fix loop (not in the current review) |
| WR-11 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-16 | info | deferred | info finding of the fourth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) that ends the review and fix loop of phase 03 (not in the current review) |
| IN-17 | info | deferred | info finding of the fourth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) that ends the review and fix loop of phase 03 (not in the current review) |
| IN-18 | info | deferred | info finding of the fourth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) that ends the review and fix loop of phase 03 (not in the current review) |
| IN-19 | info | deferred | info finding of the fourth review round; deferred under the author's rule of 2026-11-30 (fix warnings, defer info) that ends the review and fix loop of phase 03 (not in the current review) |
| WR-06 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-07 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-13 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-14 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-15 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-04 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-05 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-10 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-11 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-12 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-01 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-02 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-03 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-01 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-02 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-03 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-04 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-05 | info | open | - (not in the current review) |
| IN-06 | info | fixed | old IN-01 of review 7904197; fixed as WR-03 in 5df682e (not in the current review) |
| IN-07 | info | fixed | old IN-02 of review 7904197; fixed in fb437e3 (quick task 261130-pzs) (not in the current review) |
| IN-08 | info | fixed | old IN-03 of review 7904197; fixed in 237c8bc (quick task 261130-pzs) (not in the current review) |
| IN-09 | info | fixed | old IN-04 of review 7904197; fixed in 11abf1d (quick task 261130-pzs) (not in the current review) |

Dispositions: `open` (recorded, not yet triaged), `fixed`, `skipped`, `deferred`.
Set `deferred` by hand and put the reason in the Source cell; both are preserved. A `|` in the reason is kept as prose and escaped on the next run.
Re-running the gate keeps every row it can. A row the current review no longer reports is kept and its Source cell flagged, so a finding does not leave this record silently. ONE exception: when a finding id is REUSED by a different finding, the earlier decision cannot keep a row — the id is taken — and it is dropped. A RECORDED decision (anything but `open`) is named on the console when that happens; a row still at `open` is replaced silently, because `open` records no decision to lose.
