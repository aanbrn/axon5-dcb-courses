---
phase: quick-261227-w6a
verified: 2026-12-28T00:24:32Z
status: passed
score: 12/12 must-haves verified
covered_files:
  - ".planning/quick/261227-w6a-every-element-of-a-tagged-collection-of-an-event-gets-a-tag/261227-w6a-PLAN.md"
  - ".planning/quick/261227-w6a-every-element-of-a-tagged-collection-of-an-event-gets-a-tag/261227-w6a-SUMMARY.md"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt"
  - "docs/upstream/0004-tag-resolver-value-classes.md"
covered_digest: "v4:sha256:042a11b0308401e30abace8148083bdc524a88ada537560e0b5faa613c468635"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 12/12
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261227-w6a: Every element of a tagged collection gets a tag, verification report

**Goal:** `KotlinTagResolver` tags an `@EventTag` property that holds a collection as Axon's
`AnnotationBasedTagResolver` does, one tag for each element with the element's `toString()`.

**Verified:** 2026-12-28, at commit `b2c4bbb2` of the lane branch. **Status:** passed. **Re-verification:** yes, of the
report on `8be831ff`, which had passed with three warnings and five notes.

The goal is achieved. `b2c4bbb2` closes W1, W3 and N3 and most of W2. It changes one word of the KDoc, two of the
tests from a list to a set, and one sentence of UP-0004. No behaviour of the resolver changed.

## Observable truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | A tagged list of two `CourseId`s gets one tag per course with the TypeID text | VERIFIED | One `Iterable` branch: the first test asserts both tags of a set, the null-element test a list; see N6 |
| 2 | A null element gives no tag, an empty collection gives none | VERIFIED | `filterNotNull`; the second and third new tests pass |
| 3 | In these three cases the tags equal those of Axon's resolver of the catalog version | VERIFIED | All three tests compare with `AnnotationBasedTagResolver` 5.4.3; `createTagsForValue` read in its source |
| 4 | Single values and null properties are tagged as before | VERIFIED | The ten earlier tests and `EventTagsTest` pass; `valueOf` and `hasNullJvmValue` are unchanged |
| 5 | The new tests fail on the resolver of `801ceb5b` and pass on the changed one | VERIFIED | Old resolver, set and list payloads: `[id_1, id_3]`, `[id_1, null]` and `[]`, each as one tag |
| 6 | The KDoc names the two kinds of values that Axon's resolver tags differently, and why | VERIFIED | Maps (D-20) and value classes (boxing), now "usually sees" |
| 7 | UP-0004 says what the resolver does with a collection, and Prior reports is unchanged | VERIFIED | The diff adds the date, a Workaround paragraph and a sentence of How to verify removal |
| 8 | Axon's handling of values, null elements, empty collections and maps is matched or named | VERIFIED | Probe of both resolvers against the 5.4.3 jars, see below; notes N1 and N2 |
| 9 | The suites of `:command-service` pass | VERIFIED | `b3.rc` 0; reports: 199 unit, 13 component, 31 integration, no failure |
| 10 | `EventTagValueArchitectureTest` stays as it is | VERIFIED | Not in the diff; `b3.rc` 0 |
| 11 | ADRs, the codebase map and `.claude/CLAUDE.md` are untouched, and the summary names what gets incomplete | VERIFIED | The diff has the three planned files; the cited lines match; see W3 |
| 12 | The committed change passes the Qodana gate | VERIFIED | `q3.log`: HEAD `b2c4bbb2`, 0 problems |

**Score:** 12/12 truths verified (0 present, behavior-unverified).

## Gates on `b2c4bbb2`

- Build: `b3.rc` 0. `KotlinTagResolverTest` ran 13 tests with no failure just before the commit; the build reused it.
- Qodana: `analysing the committed HEAD b2c4bbb2`, 0 problems, `q3.rc` 0.
- Lint: `l3.rc` 0, of 17 steps 16 passed and `eol` was skipped, because tracked files differ from HEAD. The shell tests
  were excluded from this run; they passed earlier in `lint-b.log`.
- The blocker of the first pass, the unused property of `TaggedCourses`, stays closed.

## Claims about Axon's resolver

Checked against `AnnotationBasedTagResolver.java` of `axon-eventsourcing-5.4.3-sources.jar` and by a probe compiled in
the session scratchpad against the 5.4.3 jars, with the resolver of the lane.

| Value | Axon 5.4.3 | This resolver | Named in the KDoc |
| ----- | ---------- | ------------- | ----------------- |
| `List` of IDs, nullable `Set` of one | one tag per element | same | yes, same |
| null element, inner list | none, one element | same | yes, same |
| `Map` with a key | one tag per value | one tag, the map's text | yes, "does not expand a map" |
| `Map` without a key | one tag per entry key | one tag under the property name | yes, same sentence |
| empty `Map` | no tag | one tag `{}` | only as "does not expand a map" |
| value class over a `List` or a `Map` | expanded | one tag, its text | yes |
| value class that is an `Iterable` over a `String` | the raw string | one tag per element | yes |
| `Array` | one tag, the array's identity text | same | no difference |
| single-pass `Iterable` under two keys | only the first key | both keys | no, note N2 |
| `@EventTag` on a function | tagged | ignored | no, older than this change, note N1 |

"No event may hold a map (D-20)" is true: `EventsPackageArchitectureTest` rejects `Map<String, String>`.

The UP-0004 claim holds: for a `List<CourseId>` the JVM holds boxed IDs, and Axon tags the TypeIDs too.

## Required artifacts and key links

| Artifact or link | Status | Details |
| ---------------- | ------ | ------- |
| `KotlinTagResolver.kt` | VERIFIED | `verify.artifacts` passed; registered in `CommandServiceConfigurationEnhancer.kt:96` |
| `KotlinTagResolverTest.kt` | VERIFIED | `verify.artifacts` passed; 13 tests run |
| `0004-tag-resolver-value-classes.md` | VERIFIED | `verify.artifacts` passed |
| Test to both resolvers | WIRED | `verify.key-links` passed, and the comparisons are in the three tests |
| UP-0004 to the KDoc | WIRED | "The KDoc of `KotlinTagResolver` names the values that the two expand differently" |

A data-flow trace does not apply: the change renders no data.

## Requirements coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| IDEM-04 (the canonical TypeID in DCB tags) | SATISFIED | Truths 1 and 3; a tag for each listed course, equal to the criteria text |

## ADR-0029 questions about each whole artifact

| Artifact | 1 one purpose | 2 one owner | 3 direction | 4 name |
| -------- | ------------- | ----------- | ----------- | ------ |
| `KotlinTagResolver.kt`, class and `resolve` | yes | yes, but see N4 | yes, to Axon | yes |
| `KotlinTagResolverTest.kt` | yes | yes | yes, to both resolvers | yes |
| UP-0004 | yes, one defect and its workaround | see N4 | yes | yes |

No debt marker, suppression or `!!` is in the changed lines.

## Placement

| Change | Compared with | Judgment |
| ------ | ------------- | -------- |
| Element expansion in `resolve` | `valueOf`, `hasNullJvmValue`, `eventTags`, a new private function | Right: `valueOf` reads a value, `resolve` makes tags, and three lines need no function |
| KDoc paragraph | the null, visibility and empty-key paragraphs, the KDoc of `resolve` and `valueOf` | Right: class-level behaviour, after the null case |
| Three tests and `TaggedCourses` | `EventTagsTest`, `IdempotencyTagResolverTest`, component and integration suites | Right: resolver behaviour; no catalogued event has a collection |
| `payload.courses.shouldBeEmpty()` | the two null tests, the null-element test, the first test | Acceptable: follows the null tests; here it restates `emptySet()`, note N5 |
| UP-0004 paragraph | Root cause, Removal criteria, How to verify removal, the KDoc alone | Right in Workaround |
| Sentence on the collection tests | Removal criteria, the Workaround paragraph | Right: it names what a release must pass |
| Sets in the first and third test | a fourth test, the null-element test | Right: lists and sets are covered without a new test; note N6 |

## Findings

No blocker is open.

### Closed by `b2c4bbb2`

- **W1.** The KDoc now says what Axon's resolver "usually" sees, which agrees with the `Num?` probe.
- **W3.** The new SUMMARY section names lines 27 and 152 of `.planning/codebase/CONCERNS.md`.
- **N3.** The first test uses a set, so `is List<*>` would fail it, and How to verify removal names the tests of a
  tagged collection.

### Warnings

- **W2, remainder. The SUMMARY contradicts itself.** The section "After the merge" records the Qodana finding and
  `8be831ff`, but "Next Phase Readiness" below it still says that Qodana has not seen the commits and that the property
  of `TaggedCourses` is not checked. The fingerprint of this report covers the SUMMARY, so an edit of it needs a new
  fingerprint.

### Advisory (new scope, unevidenced)

None.

### Notes

- **N1. A tagged function is silently ignored.** Axon tags `@EventTag fun courses(): List<CourseId>`; this resolver
  reads properties only, and no architecture rule reads tagged functions. This is older than the change and outside its
  goal, which speaks of properties.
- **N2. A single-pass `Iterable` under two keys differs from Axon** and the KDoc does not say so. This resolver
  traverses once and tags both keys; D-20 permits only lists and sets, so no event is affected.
- **N4. One sentence is copied.** "A tagged collection yields one tag for each element that is not null, with the
  element's `toString()`, as Axon's resolver does" stands in the KDoc and in UP-0004.
- **N5. Small points.** The precondition of the empty-collection test is true by construction. The body of the message
  of `8be831ff`, and of `b2c4bbb2`, is one unwrapped line.
- **N6, new. No test tags a list of two IDs any more.** The first test changed from a list to a set. A list is still
  tagged by the null-element test, with one ID and a null, through the same branch, so no truth is lost. Adding a list
  case would cover the wording of the item, "a `List<CourseId>` is found by the criteria of each course", literally.

## Not covered here

The clarity of the KDoc and of the UP-0004 paragraph is for the author to judge at review. The upstream resolver was not
run against the tests of a tagged collection; the record says that it expands an `Iterable` as core does.

---

_Verifier: Claude (gsd-verifier)_
