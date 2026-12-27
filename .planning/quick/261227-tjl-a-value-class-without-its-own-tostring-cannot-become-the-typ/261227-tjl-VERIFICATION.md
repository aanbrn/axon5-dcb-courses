---
phase: quick-261227-tjl
verified: 2026-12-27T15:11:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/quick/261227-tjl-a-value-class-without-its-own-tostring-cannot-become-the-typ/261227-tjl-PLAN.md"
  - ".planning/quick/261227-tjl-a-value-class-without-its-own-tostring-cannot-become-the-typ/261227-tjl-SUMMARY.md"
  - ".planning/todos/completed/2026-12-23-guard-every-value-class-used-as-an-eventtag-type-with-its-ow.md"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventTagValueArchitectureTest.kt"
covered_digest: "v4:sha256:6049448ef986f93bd2f3965572d2458ca130e99dccac6ed9869fb2c8e3a45c06"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261227-tjl Verification Report

**Goal:** a value class without its own `toString()` cannot become the type of an `@EventTag` property unnoticed: a
rule of the `architectureTest` suite of `:architecture-rules` fails the build, directly and for the element of a tagged
collection; the todo is completed.

**Verified:** 2026-12-27T15:11:00Z on `ab9a8403` (base `312d6b83`)
**Status:** passed
**Re-verification:** Renewed for `ab9a8403`, a docs commit after `4f0446da` that closes the findings W1 and I1 of the
first pass. It adds three KDoc lines to the rule and records `head_revision` in the batch's `BATCH.json`; no code line
of the rule changed.

## Goal Achievement

The "rule" below is `EventTagValueArchitectureTest.kt`. "Copy" is a throwaway `git archive HEAD` copy, removed after
the runs.

### Observable Truths

1. VERIFIED: `check` fails on such a value class in any backend source set and names file, line and property. See
   "Proof that the rule can fail". `check` depends on `architectureTest`, whose inputs include every `**/src/**/*.kt`.
   Limits: the forms that the KDoc names, and I2.
2. VERIFIED: the same holds for a nullable type and a collection element at any depth. Planted cases `nullable`, `list`
   and `nested` pass; an own probe also reported a `Map` value and a `vararg`.
3. VERIFIED: a companion `toString()`, an overload with a parameter and the text of a wrapped value do not count.
   Planted cases `lookalike` and `wrapper`; dropping the parameter or nesting condition in the copy fails that test.
4. VERIFIED: a tagged property without a written type is reported. Planted case `inferred`; an own probe also reported
   an initialised and a delegated property; dropping the condition fails the planted test.
5. VERIFIED: the rule passes on the current contracts and fails when it finds no tagged property. 3 tests, 0 failures,
   0 skipped in L; with the annotation name broken in the copy all 3 tests fail.
6. VERIFIED: a permanent test plants both outcomes. Two `@TempDir` tests call the same `violations` reader as the
   backend test, with exact name lists.
7. VERIFIED: the KDoc of the class names IDEM-04, ADR-0026, ADR-0007 and UP-0004 (lines 21-22).
8. VERIFIED: the todo lies in `.planning/todos/completed` with `status: completed` and `## Outcome`, and nothing of it
   is left in `pending/`.

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Proof that the rule can fail on the real contracts

- Copy with `override fun toString()` of `CourseId` removed from `Ids.kt`: `BUILD FAILED`, "List should be empty but has
  8 elements", first `contracts/events/.../CourseEvents.kt:23:5: @EventTag(key = Tags.COURSE) val courseId: CourseId`.
- Plan's planted-file command, run in the copy (`./gradlew` under the environment of `mise x`): exit 0, the report
  holds `PlantedTag.kt:3:`, and the planted file was removed by its trap. It was not run in L, to edit nothing there.

### Required Artifacts and Key Links

- `EventTagValueArchitectureTest.kt`: VERIFIED. 160 lines, three tests, run by `check`; `verify.artifacts` 2/2.
- Completed todo: VERIFIED. It holds `## Outcome`.
- Rule to `ArchitectureScopes.backend()`: WIRED. The backend test calls it; `verify.key-links` 2/2.
- Rule KDoc to UP-0004: WIRED. The KDoc and the clue of the assertion name it.

### Behavioral Spot-Checks and Narrow Checks (in L)

Run again on `ab9a8403`. The Gradle tasks of the first command were up to date there, so the architecture rules of
`:architecture-rules` were also run with `--rerun`: passed, 3 tests of this rule, 0 failures.

- `./gradlew :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck`:
  `BUILD SUCCESSFUL`.
- `scripts/lint.sh editorconfig typos vale latin-script link-cycles link-anchors`: 6 passed; Vale 0 errors, 4 warnings.
- `./gradlew checkUpstreamRecords`: `BUILD SUCCESSFUL`.

All ran through `mise x --`, Gradle with `--console=plain`. Probe scripts: none declared.

### Scope Constraints

`git diff 312d6b83..HEAD` is empty for `docs/`, `.planning/codebase/`, `.claude/CLAUDE.md` and
`RuleTagArchitectureTest.kt`. The two item commits add only the rule and move the todo;
`ab9a8403` adds the KDoc lines. No debt marker, suppression or dependency change.

The passages the summary names exist at the lines it gives (`ARCHITECTURE.md:262`, `.claude/CLAUDE.md:389`,
`CONVENTIONS.md:85-87` and `194-195`, ADR-0007 `101-109`, `STATE.md:213`, ADR-0009 `113-118`,
`docs/tooling.md:115-117`).
A search of the same files found no further passage that the rule makes incomplete. `RuleTagArchitectureTest.kt` is
about requirement tags and is not affected.

### Requirements Coverage

- IDEM-04: SATISFIED for the clause this task guards, that a tagged value class declares its own text.

### ADR-0029 Review Questions

The questions are 1 one purpose, 2 one owner, 3 one-way links, 4 a name that states the purpose.

- `EventTagValueArchitectureTest.kt`: yes to all four (see I3 on question 3).
- Completed todo (a record): yes to all four.

### Findings (none blocks the goal)

- W1 (Warning): closed by `ab9a8403`. The KDoc now says that a tag written on an accessor is not seen.
- I1 (Info): closed by `ab9a8403`. The KDoc now names the import alias and `@EventTags`.
- The two new sentences are true. In a copy of `ab9a8403`, the rule reported a tag written without a use site, with
  `@field:`, `@get:`, `@param:`, `@delegate:`, `@set:`, grouped as `@get:[...]` and fully qualified. It did not report
  a tag written on the accessor, through an import alias, or inside `@EventTags` or `@field:EventTags`.
- I2 (Info): a `typealias` as the property type is not reported. The plan relies on `EventsPackageArchitectureTest` for
  this, which reads only the production sources of the events module, while the rule scans every backend source set.
- I3 (Info): the KDoc link to `[EventsPackageArchitectureTest]` reads as a mention. It is a use only because the
  name-based reading relies on D-20 for aliases and interfaces, which the sentence does not say.
- I4 (Info): with several violations the message prints only the first one and the count (`shouldBeEmpty`, as the
  neighbouring rules do).

### Follow-ups for the Orchestrator

- Gates still to run on this branch: `scripts/qodana.sh` and the full `scripts/lint.sh`.
- `.planning/STATE.md:213` still links the todo at its `pending/` path.
- The summary's finding on tagged collections (`KotlinTagResolver` writes one tag for a whole list) is outside this
  item; it needs the decision of the author, and no event tags a collection today.
- Both item commits end with `Co-Authored-By: Claude Opus 5.6`; the summary asks whether that trailer is right.

### Human Verification Required

None.

### Gaps Summary

No gaps.

---

_Verified: 2026-12-27T15:07:14Z_
_Verifier: Claude (gsd-verifier)_
