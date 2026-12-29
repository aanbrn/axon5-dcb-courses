---
phase: quick-261229-o5h
verified: 2026-12-29T13:09:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/codebase/ARCHITECTURE.md"
  - ".planning/codebase/CONVENTIONS.md"
  - ".planning/codebase/STRUCTURE.md"
  - ".planning/quick/261229-o5h-rename-subscriptionid-to-subscriptionkey/261229-o5h-PLAN.md"
  - ".planning/quick/261229-o5h-rename-subscriptionid-to-subscriptionkey/261229-o5h-SUMMARY.md"
  - "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/ResolvePayload.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentTest.kt"
  - "backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt"
  - "docs/adr/0026-one-narrow-decision-model-per-slice.md"
  - "docs/catalogues/business-rules.md"
  - "docs/upstream/0014-entity-creator-without-events.md"
covered_digest: "v4:sha256:9f5be87e542fbaf4a6e4e75e2216ddcd4462d1c922a91b9f3503146d2e4953e7"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 261229-o5h Verification Report

**Task goal:** The composite key of the subscribe slice is named `SubscriptionKey`, like the two other composite keys,
and the cases of each entity ID resolver stand in the test class of its slice, so nobody touches a test of another slice
to change one. No stored or sent name changed.

**Verified:** 2026-12-29T13:09:00Z on HEAD `e40061ff`, merge base with `origin/main` `5b96f29a`.

**Status:** passed

**Re-verification:** No gap closure. The first pass on `6c2390f6` passed with the findings W-01, N-01 to N-04, I-01 and
I-02, the second covered `a7c69f22`, and the third covers `e40061ff`, which changes only the SUMMARY.

## Second pass: what `a7c69f22` changes

`git diff 6c2390f6 HEAD` touches four files, 15 lines for 15:

- `SubscribeStudentSlice.kt`: the property of the decision model and the parameter of `criteria` are `key` instead of
  `id`, with the `@param` tag. No bare `id` is left in the file, and no document quotes the old spelling.
- The three slice test classes: the last KDoc paragraph starts "Two cases call the key resolver of the slice directly
  instead".

## Third pass

`git diff a7c69f22 HEAD` touches only the SUMMARY, which now records the correction of `a7c69f22` and its departure from
the plan's "the parameter name `id` stays".

The Gradle command of Task 3 passed on `a7c69f22`. The orchestrator ran it; its log ends in `BUILD SUCCESSFUL`, and the
result files are newer than the commit: unit 199, component 13, integration 31, architecture suites 88 and 48, no
failure or skip. No Gradle run was started here. Qodana and the shell tests were still running, as gates of the
orchestrator, and their results are not part of this report.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | The key is `SubscriptionKey` with `SubscriptionKeyResolver`, and the old names are gone from code, tests and living documents | VERIFIED | `SubscribeStudentSlice.kt:48,71,72,141,164,205`, `SliceRegistrations.kt:49`. `git grep` for `SubscriptionId` and `EntityIdResolversTest` finds only the vendored DCB skill references, `docs/agent-skills-survey.md:447`, `.planning/notes`, `.planning/research`, the two closed todos and the open-todo list of `STATE.md:179,190`, all listed by the plan |
| 2 | Each of the three test classes holds the two cases of its resolver, all six pass under their old names, and `EntityIdResolversTest` is gone | VERIFIED | Rerun on `6c2390f6` of `:command-service:test` for the `slice` packages: 48 tests, no failure or skip, the six names in the result files of their classes. Planted defects in a scratch clone (unnormalised name, wrong course, wrong student, message without the payload type, foreign payload accepted) turned all six red |
| 3 | `RuleTagArchitectureTest` counts the resolver cases as slice tests | VERIFIED | With the tags removed in the scratch clone the tag rule failed and named exactly the six cases; with them it passes |
| 4 | The business rules catalogue gains exactly the seven entries, and the rejection code catalogue does not change | VERIFIED | `:architecture-rules:architectureTest` rerun: 88 tests, no failure, `CatalogueArchitectureTest` included (it failed when the tags were removed). The rejection code page has no difference from the merge base |
| 5 | No stored or sent name changes | VERIFIED | `git diff --exit-code 5b96f29a HEAD -- backend/contracts backend/serialization-jackson docs/catalogues/rejection-codes.md` exits 0; the golden files are under `backend/serialization-jackson` |
| 6 | ADR-0026, UP-0014, the map and the generated CLAUDE.md name the new key, line numbers hold, records are unchanged | VERIFIED | `generate-claude-md` in the scratch clone left no difference, so CLAUDE.md agrees with the map. `SubscribeStudentSlice.kt:131,141,155,203,217` (unchanged by `a7c69f22`) and `SliceRegistrations.kt:30` are what the map and CONCERNS.md say. The lines of `RuleTagArchitectureTest.kt` (74, 145) that two open todos cite still hold |
| 7 | Both todos lie in `completed` with their outcome, and unit G9 is marked as done | VERIFIED | Both files carry `status: completed` and an Outcome section; the pending files are gone; the G9 entry of the work plan has the form of G8 |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### No case lost or weakened

The six cases of the deleted class against the moved ones, assertion by assertion:

| Old case | New home | Comparison |
| -------- | -------- | ---------- |
| key of a course creation | `CreateCourseTest` | Stronger: the expected name is the literal "event modeling", no longer the value that the resolver reads itself |
| key of a subscription | `SubscribeStudentTest` | Equal: data class equality over both parts |
| key of an unsubscription | `UnsubscribeStudentTest` | Equal: data class equality over both parts |
| three refusals | the class of each slice | Identical assertions, command names and `java.lang.String` |

The helper is the old private function, now an extension with the same timeout and unwrapping.

### Required Artifacts and Key Links

`verify.artifacts`: 6 of 6 passed. `verify.key-links`: 4 of 4 verified.

### Evidence of the executor and of the orchestrator

The executor's Gradle checks, Qodana and lint ran on `e65f6e35`. For the code of the HEAD, the Gradle command passed on
`a7c69f22` (see Third pass), and Qodana and the shell tests are open gates of the orchestrator.

### Behavioral Spot-Checks

The runs of the verifier, all on `6c2390f6`.

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| The slice unit tests pass | `./gradlew :command-service:test --tests '...command.slice.*' --rerun` | 48 tests, 0 failures | PASS |
| The architecture suite passes | `./gradlew :architecture-rules:architectureTest --rerun` | 88 tests, 0 failures | PASS |
| The moved cases catch a broken resolver | the same slice tests in a scratch clone with planted defects | all six red | PASS |
| The tag rule covers the moved cases | `RuleTagArchitectureTest` in the scratch clone without the tags | red, six names | PASS |

### Placement of `ResolvePayload.kt`

It belongs where it stands. Three places were compared:

- `testFixtures`: rejected, no other module or suite consumes it (ADR-0010).
- A copy in each slice test: rejected, three owners of one helper.
- The root `slice` package of `src/test`: its callers are exactly the three slice test classes, its neighbour is
  `EventNamesTest.kt`, the main root package already holds the shared helper `EventNames.kt`, and `TESTING.md` puts a
  helper of one module's tests into its `src/test`. It imports no slice, so no ring of packages arises.

### Rule tags of the moved cases

COURSE-01 on both create-course cases, COURSE-02 also on the key case, SUBS-01 on the subscribe cases, SUBS-06 on the
unsubscribe cases. They match the plan and the todo ("tagged like the other cases of that class"). The planted
unnormalised name turned the key case of COURSE-02 red together with the name-uniqueness cases, so that tag is earned.
See W-01 for what the refusal cases prove.

### Review questions of ADR-0029

| Artifact | 1 | 2 | 3 | 4 | 5 |
| -------- | - | - | - | - | - |
| `SubscribeStudentSlice.kt` | yes | yes, apart from the key rationale that the three slices repeat since before this task | yes | yes | yes |
| `SliceRegistrations.kt` | yes | yes | yes | yes | yes |
| Three slice test classes | yes | no, N-04 | yes | yes | yes |
| `ResolvePayload.kt` | yes | yes | yes | yes | yes, facts above |
| `RuleTagArchitectureTest.kt` | yes | the duplicate suite set is filed as an open todo | yes | yes | yes |
| `business-rules.md` | yes | yes, generated | yes | yes, apart from W-01 | yes |
| ADR-0026, UP-0014, the map, CLAUDE.md, the work plan, the todos | yes | yes | yes | yes | yes |

## Findings

None blocks the goal.

### Open

| ID | File and line | Severity | Finding |
| -- | ------------- | -------- | ------- |
| N-06 | `261229-o5h-SUMMARY.md:189` | nit | It says that Qodana and the shell tests "ran again on `a7c69f22`" while they were still running, and it leaves their results to the pull request, although the plan's output asks for each result with its commit |

### Dispositions of the first and second pass

| ID | File and line | Severity | Disposition |
| -- | ------------- | -------- | ----------- |
| W-01 | `docs/catalogues/business-rules.md:13,36,40`; `RuleTagArchitectureTest.kt:25-26`; `SubscribeStudentTest.kt:39` | warning | Stays. The catalogue lists the resolver cases, which prove a routing safeguard under technical names, as proofs of business rules. The author decided on 2026-12-20 that they carry the tags of their slice, and the plan reported the effect on the catalogue |
| N-01 | the last KDoc paragraph of the three slice test classes | nit | Fixed: "Two cases" no longer points by position |
| N-02 | the same paragraph | nit | Fixed: "instead" sets the two resolver cases apart from the given-when-then ones |
| N-03 | `SubscribeStudentSlice.kt:72,136,141` | nit | Fixed: the key is `key`, as in the two other slices, and as `CONVENTIONS.md:210-211` writes the creator. `CONVENTIONS.md:61` still says `criteria(id)`; that line is older and outside this task |
| N-04 | the last KDoc paragraph of the three slice test classes | nit | Stays: slices are independent (ADR-0026) |
| I-01 | the three slice test classes | info | Stays: the fixture is cheap and belongs to the class |
| I-02 | `.planning/STATE.md:179,190` | info | With the orchestrator, which records the task |
| N-05 | `261229-o5h-SUMMARY.md:182-193` | nit | Fixed: the SUMMARY records `a7c69f22` and the departure from the plan |

No `TBD`, `FIXME`, `XXX`, `TODO`, `@Suppress` or `!!` is added by the change.

## Human Verification Required

None.

---

_Verified: 2026-12-29T13:09:00Z_
_Verifier: Claude (gsd-verifier)_
