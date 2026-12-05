---
phase: quick-261204-t8e
plan: 01
subsystem: upstream-pr-review
tags: [upstream, coderabbit, event-tag, tag-resolver, kotlin-reflect, verification]
requires: []
provides:
  - "Evidence-based verdict, regression class and PR-scope class for the twelve items of the CodeRabbit review of AxonIQ/AxonFramework#5374"
  - "Head-versus-base probe output for findings 1, 5, 7 and 8 from one byte-identical probe on Temurin 25"
affects: [docs/upstream/0004-tag-resolver-value-classes.md]
status: complete
key-files:
  created:
    - /private/tmp/claude-501/s/966244388832/scratchpad/t8e/verdicts.md
    - /private/tmp/claude-501/s/966244388832/scratchpad/t8e/reading.md
    - /private/tmp/claude-501/s/966244388832/scratchpad/t8e/cases-head.txt
    - /private/tmp/claude-501/s/966244388832/scratchpad/t8e/cases-base.txt
  modified: []
decisions:
  - "D-01 to D-04 of the plan followed; no fix designed or applied, no record in docs/upstream edited"
requirements-completed: [UPS-01, UPS-03]
metrics:
  duration: "about 25 minutes (second run)"
  completed: "2026-12-04"
commits: 0
plan_head_before: 4dd7efe746b75c4345fb61d2685438d1d928b7ef
plan_head_after: 4dd7efe746b75c4345fb61d2685438d1d928b7ef
actuals:
  tokens: 30000
  tasks: 3
  commits: 0
---

# Phase quick-261204-t8e Plan 01: Verify the CodeRabbit review findings on #5374 Summary

**Of the twelve CodeRabbit items, eight are confirmed (1, 2, 3, 4, 7, 8, A1, A2) and four are partially right (5, 6, 9, 10); none is wrong. Findings 1, 7 and 8 are behaviour the PR introduces and a probe reproduces on head and not on base; finding 5 rests on an unspecified `getFields()` order that HotSpot does not violate; findings 6, 9 and 10 are right in substance but overstate the remedy.**

The deliverable is this verdict table, a copy in `/private/tmp/claude-501/s/966244388832/scratchpad/t8e/verdicts.md`.
Head is `c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec`, base `1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0`, probe run on
Temurin 25.0.5.1 (case files first line `JDK 25.0.5.1`). The executor made no commit; the orchestrator commits this
SUMMARY.

## Verdict table

| ID | Finding | Verdict | Regression vs base | In PR scope | Evidence | Fix direction |
|----|---------|---------|--------------------|-------------|----------|---------------|
| 1 | KotlinReflectPropertyAccessStrategy.kt:273 reads a computed value-class property of a value class with getter.invoke(target), which fails where base kProperty.call worked | CONFIRMED | introduced by the PR | yes | CASE 1-computed-vc: cases-head.txt `EXC java.lang.IllegalArgumentException: wrong number of arguments: 0 expected: 1`, cases-base.txt `value=T8eId(raw=5)`; controls 1-computed-plain (10 on both sides) and 1-underlying-vc (T8eId(raw=7) on both) are unchanged; readingOf line 273 lacks the static and parameter check of memberReaderOf lines 301-309; the tag resolver cannot reach it (no backing field to tag), other getProperty callers can | Give the value-class branch of readingOf the same static-getter and getter.parameterCount check as memberReaderOf, or read such properties through kotlin-reflect |
| 2 | Null-value assertions at KotlinReflectPropertyAccessStrategyTest.kt 463, 663, 789 pass when the lookup returns null | CONFIRMED | introduced by the PR | yes | reading.md section 2: line 789 asserts only isNull on `property?.getValue`; lines 463 and 663 pass on a null lookup for their null-expected entries; the tests are absent at base | Assert the property with requireNotNull (or isNotNull) before reading it in those places |
| 3 | EventTag.java Javadoc omits the registered property access strategy before the direct field fallback | CONFIRMED | introduced by the PR | yes | reading.md section 3: EventTag.java:46-52 names the public accessor, the direct field and the Kotlin extension only; the resolver Javadoc line 91 and test AnnotationBasedTagResolverTest.java:842 show a registered strategy supplies the value | Reword EventTag.java:46-52 to say the value is read through the registered PropertyAccessStrategy and directly only when none resolves it |
| 4 | reflection.adoc:20 mangled-name warning holds only for the default key | CONFIRMED | introduced by the PR | yes | reading.md section 4: annotationKeyOrMemberName (AnnotationBasedTagResolver.java:279) returns an explicit key, so a mangled getter name only becomes the key when no key is set; event-publishing.adoc:255 has the same wording | Say the mangled name is the tag key only without an explicit key, here and in event-publishing.adoc:255 |
| 5 | A public tagged field hiding a public superclass field: the direct strategy takes the first getFields() match, whose order is unspecified | PARTIALLY | introduced by the PR | yes | CASE 5-fields-order and CASE 5-super-sub and CASE 5-iface-impl in cases-head.txt and cases-base.txt: getFields order is declared field first on both sides, head tags=[id=sub] and [id=impl] through DirectlyAccessedProperty, base tags=[id=sub] and [id=impl] by direct read; the mechanism holds (Class.getFields Javadoc: no particular order, DirectPropertyAccessStrategy takes the first name match) but no wrong value occurs on HotSpot, and the PR test shouldReadPublicFieldHidingPublicFieldOfSuperclass pins it | Compare the resolved property's field with the tagged field, or look it up with the specified Class.getField, so the result does not depend on getFields order |
| 6 | reflection.adoc:17 overstates the opening requirement; a public member needs only an exported package | PARTIALLY | introduced by the PR | yes | reading.md section 6: line 17 speaks of opening for reading whatever the visibility and omits the public-member rule that the KDoc (KotlinReflectPropertyAccessStrategy.kt:41-48) states, but the proposed replacement is not exact either, since named-module members are read through kotlin-reflect, so the export must be unconditional or to both this module and kotlin.reflect; no named-module test exists | State the public and non-public rules separately, with the export or opening required unconditionally or to both this module and kotlin.reflect |
| 7 | A field and its getter both tagged make resolve call the getter twice, where base called it once | CONFIRMED | introduced by the PR | yes | CASE 7-getter: cases-head.txt `calls=2 tags=[id=x]`, cases-base.txt `calls=1 tags=[id=x]`; CASE 7-record (explicit tagged accessor) the same 2 versus 1; control CASE 7-fieldonly head 1, base 0 (the intended accessor read); the tag set is equal on both sides | Read a tagged field through its accessor only when that accessor is not itself a tagged member of the payload type, as in the jph accessor-once proposal |
| 8 | A value class implementing Iterable or Map takes the collection branch, so no toString() tag | CONFIRMED | introduced by the PR | yes | CASE 8-csv: cases-head.txt `tags=[csv=a,csv=b]`, cases-base.txt `tags=[csv=a,b]`; CASE 8-csv-empty head `[]`, base `[csv=]`; control CASE 8-code (not Iterable) head `[code=T8eCode(raw=x)]`, base `[code=x]`; createTagsForValue tests Iterable at line 252 and Map at line 259 before the scalar branch; same for Map by the same order, not probed | Test for a value class before the collection branches so its toString() is tagged, or document that Iterable and Map value classes are tagged element-wise |
| 9 | EventTagValueClassTest.kt:277 should create messages with EventTestUtils | PARTIALLY | introduced by the PR | yes | reading.md section 9: the repository rule (CLAUDE.md lines 92 and 94) exists and the file is new, but EventTestUtils is in the axon-messaging test-jar, which the Kotlin module's pom does not depend on, so the change also needs a pom dependency; no Kotlin test of the module uses it | Add the axon-messaging test-jar as a test dependency of extensions/kotlin/kotlin and use EventTestUtils.asEventMessage, or keep the local helper and say why |
| 10 | AnnotationBasedTagResolverTest.java:547 FieldAccessTests should use EventTestUtils and AssertJ | PARTIALLY | pre-existing | partly | reading.md section 10: EventTestUtils is available on the eventsourcing test classpath and the rule exists, but the file already used its own anEventMessage helper and JUnit Assertions at base (lines 42 and 83) and the PR continues it, so only the nested class would change style | Convert FieldAccessTests, or the whole file, to AssertJ and EventTestUtils if the reviewers want the rule applied to the added tests |
| A1 | The tag change also affects append conditions, because DefaultEventStoreTransaction uses the new event's tags as condition when appending without sourcing | CONFIRMED | introduced by the PR | partly | reading.md section A1: DefaultEventStoreTransaction.java:178-186 builds an ORIGIN condition from the new event's tags and is unchanged by the PR; an earlier event with the old tag value no longer matches; the PR's [IMPORTANT] admonition names EventCriteria in general, not these derived conditions | Name the append condition derived from the new event's tags in the [IMPORTANT] admonition of event-publishing.adoc |
| A2 | The direct-field fallback is cached per payload type and goes stale when strategies change later | CONFIRMED | introduced by the PR | yes | reading.md section A2: taggedMembersCache (AnnotationBasedTagResolver.java:144) keeps the reader chosen at the first resolution; the class Javadoc lines 128-130 and PropertyAccessStrategy.register Javadoc already state the limit; base cached members too but read fields directly, so the dependency is new; it needs a runtime register or unregister after the first resolution | None needed beyond the existing Javadoc, or skip caching a reader chosen after a failed lookup |

## Evidence per item

**1.** At head the strategy returns a `KotlinReflectProperty` for the computed property `T8eEnvelope.id` of type `T8eId`
and reading it throws `IllegalArgumentException: wrong number of arguments: 0 expected: 1`, because the getter of a
property declared in a value class is static and takes the receiver as its argument. At base the same lookup returned
the value `T8eId(raw=5)` through `kProperty.call`. The controls, a computed `Long` property of the same value class and
the underlying property of a wrapper value class, read the same value on both sides. `readingOf` (line 263-286) builds
`getter.invoke(target)` at line 273 for a value-class-typed property without the check `memberReaderOf` (301-309)
applies.

**2.** Line 789 is the only assertion of its test and is `isNull`, so a null lookup passes. At 463 and 663 only the
entries that expect null (`nullable`, `privateUninitialized`; `nullPersonId`, `nullWrapper`, `nullOptId`) pass on a null
lookup. The tests do not exist at base.

**3.** EventTag.java lines 46-52 say a field is read through its public accessor, else directly, plus the Kotlin
extension. A strategy added with `PropertyAccessStrategy.register` also supplies the value (test at
AnnotationBasedTagResolverTest.java:842, resolver Javadoc line 91-103), so the shorter text is incomplete. The paragraph
is new with the PR.

**4.** The tag key is the annotation `key` when it is not blank (line 279-281) and the member name otherwise; the getter
name, mangled or not, only reaches the key in the second case. The same sentence appears in event-publishing.adoc:255.

**5.** `Class.getFields` documents no order, and `DirectPropertyAccessStrategy` returns the first match. On Temurin 25
the order is own declared fields, then superinterfaces, then the superclass, so the tagged field comes first for both a
superclass field and an interface constant; the tags are `[id=sub]` and `[id=impl]`. A different JVM order is the only
way to a wrong value, which was not observed. At base the resolver read the tagged `Field` itself, so no lookup was
involved (the base probe line `property=EXC NullPointerException` comes from the base Kotlin strategy not deferring for
Java classes, which the base resolver never called).

**6.** Line 17 does not mention the public-member rule that the strategy's KDoc (41-48) gives, but its context is
reading a property whatever its visibility. The review's replacement drops the second condition for named modules:
members of named modules are read through kotlin-reflect, so an export only to the Kotlin extension is not enough. No
test uses a named module.

**7.** The getter counted 2 calls at head and 1 at base for a field and getter both tagged, and the same for a record
with a tagged explicit accessor; tags are equal because the set removes the duplicate. The field-only control shows the
other change: the untagged getter is now called once where base never called it, which is the PR's design.

**8.** For `T8eCsv("a,b")` implementing `Iterable<String>` head yields one tag per element, base one tag with the raw
string; for `T8eCsv("")` head yields no tag, base `csv=`. A value class that is not `Iterable` gets the value class
`toString()` at head, as designed. The documented rule for Iterable values applies to the value class at head; the
review's point is that the value class `toString()` is not used. Map follows from the same instance-of order and was not
probed.

**9.** `eventOf` builds a `GenericEventMessage` by hand. `EventTestUtils` sits in the axon-messaging test-jar; the
eventsourcing pom depends on it, the Kotlin module's pom does not. The review is right about the repository rule and
wrong that the change is trivial: it adds a test dependency. The file is new in the PR.

**10.** The nested class uses `anEventMessage` and JUnit `assertEquals`, the style of the whole file at base (lines 42,
83, 1017); 135 assertion calls, none AssertJ. `EventTestUtils` is available on the module's test classpath. Only the
added nested class is the PR's, and converting it alone would mix styles in the file.

**A1.** `DefaultEventStoreTransaction.appendEvent` (178-186) derives an ORIGIN append condition from the tags of the new
event when nothing was sourced. After the PR the tag value of an affected event differs from the value stored on earlier
events, so the condition no longer matches them and a conflict with them is not detected. The file is not in the PR; the
admonition covers `EventCriteria` built from old values but does not name this derived condition.

**A2.** The resolver keeps one reader per payload type and resolver instance, chosen at first resolution from the
strategies then registered. A strategy registered later is not used for that type; this is stated in the class Javadoc
and in `register`. Strategies come from `ServiceLoader` at class initialization, so only runtime `register` or
`unregister` calls cause it.

## Relations

Finding 7 and the jph accessor-once proposal (`/Users/afanasyev/.cache/af-5328/evidence/jph/proposal.txt`, records
only): the proposal drops a record component field when the tagged accessor of the same name has equal keys, which
removes the second accessor call for records (head CASE 7-record 2 calls); it does not cover a non-record class with a
tagged field and a tagged getter (CASE 7-getter), where the field member is the one that invokes the getter.
AxonFramework#5372 (UP-0020) is the base's pre-existing double processing of a record component (field member and
accessor member, both tagged by javac); at base the accessor ran once because the field was read directly, and at head
the field member invokes the accessor too, so the duplicate member now doubles the accessor call. Finding 1: the tag
resolver asks the strategy only by the name of a tagged field and a computed property has no backing field, so it cannot
trigger the failure; the callers that look a property up by a configured name (`PropertyBasedEntityIdResolver`,
`PropertySequencingPolicy`, `AnnotatedEntityModelRoutingKeyMatcher`) can, for a value-class target. No fix was designed
or applied.

## Deviations from Plan

### Author-approved deviation (2026-12-04, recorded in the plan, Task 1 D and Task 2 A)

The GSD worktree path guard refuses the Write tool into the probe worktrees, which are separate git worktrees of the
clone. The probe sources were written with the Write tool to `/private/tmp/claude-501/s/966244388832/scratchpad/t8e/probe/`
(`T8ePayloads.java`, `T8eProbeTest.kt`) and copied with plain `cp`, one Bash call per file (`mkdir -p` first), into
`extensions/kotlin/kotlin/src/test/java/org/axonframework/extension/kotlin/t8e/` and
`extensions/kotlin/kotlin/src/test/kotlin/t8e/` of `/Users/afanasyev/.cache/af-5328/probe-t8e` and
`/Users/afanasyev/.cache/af-5328/probe-t8e-base`. These `cp` calls (eight in total: four per stage, Task 1 and Task 2)
are the only shell writes into the clone; nothing was written into the PR worktree or the base worktree.

### Auto-fixed issues

None. This was the second run: the first run stopped at the path guard before the probe worktrees existed; the evidence
directory kept the before-captures and `mvnlog.sh`, and the before-captures were re-taken (identical) at the start of
this run.

### Run notes

- Task 1 ran the probe for finding 7 only (head then base, Temurin 25, `-pl extensions/kotlin/kotlin -am test
  -Dtest=T8eProbeTest`), Task 2 extended the same source to twelve cases and reran both sides; the finding-7 lines are
  identical between the two runs on each side.
- The base-side `property=EXC java.lang.NullPointerException` in CASE 5-super-sub and 5-iface-impl is the base Kotlin
  strategy (`kProperty(...)!!`, base line 69) failing for a Java class; the base resolver never calls a strategy for a
  field, so the line is recorded as observed and does not enter a verdict.
- The Maven runs used `test` only: no `install`, no `deploy`, no fetch, no push, no GitHub call.

## State observations

- PR worktree `/Users/afanasyev/.cache/af-5328/wt`: HEAD and branch `enhancement/5328/event-tag-property-access` at
  `c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec`, status empty, before and after.
- Base worktree `/Users/afanasyev/.cache/af-5328/scratch-wt`: detached at `1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0`,
  status empty, before and after.
- The clone's worktree list (seven worktrees) is byte-identical before and after; `probe-t8e` and `probe-t8e-base` were
  removed with `git worktree remove --force` and no longer exist.
- Status of this repository's working tree before the SUMMARY was empty; the executor made no commit
  (`commits: 0`, `plan_head_before` equals `plan_head_after`), and the orchestrator commits this SUMMARY.

## Evidence paths

All under `/private/tmp/claude-501/s/966244388832/scratchpad/t8e/`: `verdicts.md` (table and paragraphs),
`reading.md` (reading evidence and probe notes), `cases-head.txt` and `cases-base.txt` (twelve observations per side),
`cases-head-1.txt` and `cases-base-1.txt` (Task 1 runs), `mvn-head-1.log`, `mvn-base-1.log`, `mvn-head-2.log`,
`mvn-base-2.log` (Maven logs, each with `HEAD=<sha>` and `exit 0`), `surefire-head.xml`, `surefire-base.xml`,
`probe/T8ePayloads.java` and `probe/T8eProbeTest.kt` (the probe sources), `state/` (before and after captures),
`verify-1.sh`, `verify-2.sh`, `verify-3.sh` (all three pass).

## Known Stubs

None.

## Self-Check: PASSED

- `verify-1.sh`, `verify-2.sh` and `verify-3.sh` exit 0.
- The twelve-row table in this SUMMARY is the table of `verdicts.md`.
- `git status --porcelain` of this repository was empty before this file was written; no repository file other than
  this SUMMARY changes.
