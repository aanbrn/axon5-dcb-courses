---
id: "UP-0004"
product: "axon"
product-version: "5.4.2"
status: "reported"
workaround: true
upstream: ["https://github.com/AxonIQ/AxonFramework/issues/5328", "https://github.com/AxonIQ/AxonFramework/pull/5374"]
reported: "2026-11-23"
updated: "2026-12-06"
---

# UP-0004: AnnotationBasedTagResolver tags the raw UUID of a Kotlin value-class property

## Symptom

Entity IDs of this repository are Kotlin value classes over a `UUID` whose `toString()` is the canonical TypeID, for
example `course_01h...`. Events carry them in `@EventTag` properties, and every criterion is built from the same IDs
with `Tag.of(key, id.toString())`. Axon's default `AnnotationBasedTagResolver` tags the event with the raw `UUID`
instead, so the stored tag is `course=0190...` while the criterion asks for `course=course_01h...`.

The failure is silent. Nothing throws: the criteria simply select nothing, so every decision runs without seeing its
own earlier events and the DCB invariants are not enforced. Against Axon Server 2026.1.8, sourcing by the TypeID tag
returned both events of a course and sourcing by the raw `UUID` tag returned none, with the events tagged by the
custom resolver. Observed with Axon Framework 5.4.2, with and without the `axon-kotlin` extension, which has no tag
resolver.

## Minimal reproduction

```kotlin
@JvmInline
value class CourseId(val uuid: UUID) {
    override fun toString() = "course_$uuid"
}

data class StudentSubscribed(@field:EventTag(key = "course") val courseId: CourseId)

val event = StudentSubscribed(CourseId(UUID.randomUUID()))
val tags = AnnotationBasedTagResolver().resolve(GenericEventMessage(MessageType(StudentSubscribed::class.java), event))

println(tags) // one tag with key course and the raw uuid as its value, not course_<the uuid>
```

The other two placements of the annotation, `@get:EventTag` and `@EventTag` on the constructor property (which lands
on the field), give the same result. The permanent unit test `KotlinTagResolverTest` in the command service pins the
behavior with the test `Axon's own resolver tags the raw UUID, which is why the custom resolver exists`.

## Root cause

`AnnotationBasedTagResolver` reads the annotated JVM field or method reflectively and builds the tag from
`value.toString()` ([`tagsFrom`, lines 91-109][resolver]). A Kotlin value-class property compiles to a `UUID` field and to a
getter with a mangled name that returns the `UUID`, so reflection never sees the value class, and `toString()` is the
one of the underlying `UUID`. A resolver based on `kotlin-reflect` boxes the property first and gets the TypeID.

The same unboxing defeats `@TargetEntityId`, see [UP-0005](0005-target-entity-id-value-classes.md). The discussion
in [AxonIQ/AxonFramework#3761][entity-id-issue] points to a Kotlin-aware property access as the direction. The
maintainer confirmed that this defect is separate from #3761, which concerns `AnnotationBasedEntityIdResolver` (the
`@TargetEntityId` side recorded in UP-0005), while this one concerns `AnnotationBasedTagResolver`.

[resolver]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L91-L109
[entity-id-issue]: https://github.com/AxonIQ/AxonFramework/issues/3761

## Workaround

`KotlinTagResolver` reads `@EventTag` through `kotlin-reflect`, from the Kotlin property, its backing field and its
getter, boxes the value and uses its `toString()`. `CommandServiceConfigurationEnhancer` registers it as the
`TagResolver` component.

A tagged property whose value is null yields no tag. This covers a nullable value-class property too:
`kotlin-reflect` boxes the null JVM value of a `CourseId?` that holds null into a `CourseId` that wraps null, so the
resolver checks the JVM value of a nullable property before it boxes the value. The two `KotlinTagResolverTest` tests
`a tagged property whose value is null yields no tag` and
`a nullable value-class property that holds null yields no tag` pin both cases.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt`: the resolver, marked
  on the class.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`: the
  registration of the resolver.

## Removal criteria

An Axon Framework or `axon-kotlin` release whose default tag resolution yields `value.toString()` of the Kotlin value
class for an annotated value-class property, for example through a Kotlin-aware resolver that the Spring Boot starter
or the Kotlin extension registers. The release notes or the changed resolver show it. Upstream plans it for Axon
Framework 5.5.0 (milestone moved on 2026-11-26, the author is assigned), earlier if a pull request lands first.

## How to verify removal

Run the `KotlinTagResolverTest` against the new release: the test `Axon's own resolver tags the raw UUID...` fails as
soon as Axon's resolver returns the TypeID, which is the signal. Axon's own resolver must also yield no tag for both
null cases that the two null tests pin, and a release that throws or emits a tag for either case does not meet the
removal criteria yet. This is how the pin survives the deletion of the test: AxonFramework#4995 and the fork branch of
#5328 both change how `KotlinReflectPropertyAccessStrategy` reads null values. Then delete `KotlinTagResolver`, its
registration, its test and both markers, and run `mise x -- ./gradlew :command-service:integrationTest`: the capture and
conflict tests still see their events through criteria built from the TypeIDs.

## Prior reports

The issue [AxonIQ/AxonFramework#5328](https://github.com/AxonIQ/AxonFramework/issues/5328) was published on 2026-11-23.
No search for an existing report was recorded at the time: where it ran, with which queries and with which result are
not recorded. The maintainer reported on the same day that the issue first looked like a duplicate of
[AxonIQ/AxonFramework#3761](https://github.com/AxonIQ/AxonFramework/issues/3761), but that #3761 concerns
`AnnotationBasedEntityIdResolver` and this one `AnnotationBasedTagResolver`, so it is an enhancement of its own.

The overlapping maintainer draft
[AxonIQ/AxonFramework#4995](https://github.com/AxonIQ/AxonFramework/pull/4995) came to light on 2026-11-27 during an
independent review of the local branch, not through a recorded search, and the author then commented on it (section
Upstream issue draft, "Coordination on 2026-11-27").

The search of step 2 of the pull request gate ran again on 2026-12-02, live and before the branch work, as the same
section logs under "Progress on 2026-12-02". It listed the 29 open pull requests of `AxonIQ/AxonFramework`, drafts
included, with their changed files, and used `gh search` for `AnnotationBasedTagResolver`,
`KotlinReflectPropertyAccessStrategy`, `PropertyAccessStrategy`, `EventTag`, `TagResolver` and "value class" in open
pull requests and issues, and in those updated since 2026-11-27. Only #4995 touches any of the 17 files of the branch. The
other hits were the unrelated open pull request #4334 and the issues #5328, #3761, #4177, #5313 and #4735, none of which
proposes the same change. The pull request
[AxonIQ/AxonFramework#5374](https://github.com/AxonIQ/AxonFramework/pull/5374) was opened on 2026-12-04, and its
description states the overlap with #4995. The later review rounds read #4995 again live with GET requests only; the
record gives no separate date or query for those reads.

## Upstream issue draft

Target: `AxonIQ/AxonFramework` (the Kotlin extension lives in the same ecosystem), as a bug report. Published as https://github.com/AxonIQ/AxonFramework/issues/5328 on 2026-11-23.

Maintainer response on 2026-11-23 ([comment](https://github.com/AxonIQ/AxonFramework/issues/5328#issuecomment-7106068823)):
the report was filed as a bug and is accepted as a fair enhancement. It first looked like a duplicate of
AxonIQ/AxonFramework#3761, but that issue concerns `AnnotationBasedEntityIdResolver`, this one
`AnnotationBasedTagResolver`. A pull request would be much welcome; otherwise the issue is placed on 5.7.0, for the
Axoniq team to tackle at their earliest convenience.

Status on 2026-11-24: open, milestone "Release 5.7.0", label "Priority 3: Could".

Decision of the author on 2026-11-24: contribute the Kotlin-aware tag resolver that the published issue offers, after this
repository's Phase 2 pull request merges and after the UP-0001 pull request (#5326), starting with where the code
belongs (core or the Kotlin extension). This record is updated when the pull request merges, and the workaround is
removed only after a release.

Follow-up on 2026-11-25: the author accepted the invitation to contribute and asked where the fix belongs
([comment](https://github.com/AxonIQ/AxonFramework/issues/5328#issuecomment-7163918508)). Option 1, preferred: core
keeps finding the `@EventTag` members but reads a tagged field through `PropertyAccessStrategy.getProperty(..)`, with
today's reflective field read as the fallback, so the `KotlinReflectPropertyAccessStrategy` that the Kotlin extension
already registers yields the boxed value class with no Kotlin-specific code in core; for Java payloads, a matching
getter or `property()` accessor would then win over the raw field value. Option 2: a Kotlin-aware tag resolver in the
Kotlin extension, leaving core untouched. Status on 2026-11-26: the issue is assigned to the author and is open on
milestone "Release 5.7.0" with label "Priority 3: Could"; no maintainer answer on where the fix belongs yet, so work on
the pull request waits for it.

Maintainer answer on 2026-11-26 ([comment](https://github.com/AxonIQ/AxonFramework/issues/5328#issuecomment-7197075967)):
option 1, the fix in core through the property access strategy, with the explicit condition that no pure Java module of
Axon Framework gets a Kotlin dependency. Option 1 meets it: the Kotlin-specific reading stays in the extension's
`KotlinReflectPropertyAccessStrategy`, which core only finds through `META-INF/services`. The author's comment had asked
explicitly whether the accessor-over-field change for Java payloads in option 1 is acceptable, so choosing option 1
accepts it implicitly (corrected on 2026-12-05; this paragraph first said the answer does not comment on it); the pull
request description states the change explicitly. The issue stays
assigned to the author and moved to milestone "Release 5.5.0" (due 2027-01-14), the same milestone as the UP-0001 pull
request (AxonFramework#5338). Next step: the pull request, prepared in a fork cloned outside this repository; the
author reviews the diff and the description before it is opened.

Progress on 2026-11-27: the implementation follows option 1 in a local branch of the author's fork that is not yet
published. Independent review rounds and a Qodana run found no remaining correctness defect. During that review the
overlapping maintainer draft [AxonIQ/AxonFramework#4995](https://github.com/AxonIQ/AxonFramework/pull/4995) came to
light: it changes `KotlinReflectPropertyAccessStrategy` to return `null` instead of throwing a `NullPointerException`,
has been a draft since 2026-09-01 and sits on milestone "Release 5.5.0".

Coordination on 2026-11-27: the author commented on that draft
([comment](https://github.com/AxonIQ/AxonFramework/pull/4995#issuecomment-7207641226)), offering the related fixes from
the branch (property values that are `null`, `null` in a nullable value-class property, `@Nullable` on
`AbstractMethodPropertyAccessStrategy#propertyFor`, and a `PropertySequencingPolicy` regression test) and asking how to
proceed. The pull request for #5328 builds on #4995 or on a separate base fix, as the answer decides, and is opened only
after that answer; the author waits about two days for it. Its description calls out first that the tag values of new
events can change for some payloads, while stored events keep the tags they were appended with.

### AnnotationBasedTagResolver tags the unboxed value of a Kotlin value-class property

#### Environment and versions

- Product and version: Axon Framework 5.4.2, `axon-kotlin` 5.4.2
- Related products and versions: Kotlin 2.4.21
- JDK, operating system and build tool: Temurin 25, Linux and macOS, Gradle 9.9.2

#### Steps to reproduce

1. Declare `@JvmInline value class CourseId(val uuid: UUID)` with a `toString()` that returns a prefixed string.
2. Annotate a property of an event with `@EventTag` that has the value class as its type.
3. Resolve the tags of the event with `AnnotationBasedTagResolver`.

#### Expected behavior

The tag value is `courseId.toString()`, the same text that application code uses to build `EventCriteria` from the
same ID.

#### Actual behavior

The tag value is the `toString()` of the underlying `UUID`, so criteria built from the value class match no event.
There is no error: the criteria select nothing and the decision is taken without its own history.

#### Minimal reproduction

```kotlin
@JvmInline
value class CourseId(val uuid: UUID) {
    override fun toString() = "course_$uuid"
}

data class StudentSubscribed(@field:EventTag(key = "course") val courseId: CourseId)

val id = CourseId(UUID.randomUUID())
val event = GenericEventMessage(MessageType(StudentSubscribed::class.java), StudentSubscribed(id))

check(AnnotationBasedTagResolver().resolve(event) == setOf(Tag.of("course", id.toString()))) // fails
```

#### Analysis

`AnnotationBasedTagResolver` reads the annotated JVM member reflectively
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/AnnotationBasedTagResolver.java#L91-L109)).
For a value-class property that member holds the underlying `UUID`. A `TagResolver` that reads the property through
`kotlin-reflect` and calls `toString()` on the boxed value returns the expected tag.

#### Proposed fix

Provide a Kotlin-aware `TagResolver` in the Kotlin extension and register it when the extension is on the classpath,
in the way `KotlinReflectPropertyAccessStrategy` is registered, or make the default resolver read properties through
the configured property access strategy. We can contribute the resolver (about 25 lines) as a pull request.

### Pull request draft for AxonIQ/AxonFramework#5328 (2026-12-02)

Target: a pull request to `AxonIQ/AxonFramework` `main` (the milestone of #5328 is "Release 5.5.0") from the branch
`enhancement/5328/event-tag-property-access` of the author's fork, which is not pushed yet and has no upstream tracking.
The branch holds seven commits, the reworded first commit `686086abee` and the head `c3ecd4a9cb`, on upstream `main` at
`1f080bdd91`, the state of the final sync on 2026-12-04. The reviewed pre-rebase branch
`enhancement/5328/tag-resolver-property-access-strategy` at `02a61bbd5f` stays unchanged in the clone, also under the
backup ref `refs/backup/enhancement/5328/tag-resolver-property-access-strategy`.

Progress on 2026-12-02: the author decided on 2026-12-02 (option A) to open a self-contained pull request now, including
the base fix that overlaps #4995 and stating the overlap, because #4995 had no answer in the five days since the comment
of 2026-11-27. The search of step 2 ran again live before the branch work. The 29 open pull requests of
`AxonIQ/AxonFramework`, drafts included, were listed with their changed files: only #4995 touches any of the 17 files of
the branch. `gh search` for `AnnotationBasedTagResolver`, `KotlinReflectPropertyAccessStrategy`,
`PropertyAccessStrategy`, `EventTag`, `TagResolver` and "value class" in open pull requests and issues, and in those
updated since 2026-11-27, found #4995, the unrelated open pull request #4334 (test isolation based on event tags, none
of the 17 files) and the issues #5328, #3761, #4177, #5313 and #4735, none of which proposes the same change. #4995 is
still an open draft at head `fcd62f6b81` with two comments and one review, last updated on 2026-11-27; its diff changes
`propertyFor` of `KotlinReflectPropertyAccessStrategy` to return `null`, declares the nullable return of
`PropertyAccessStrategy#propertyFor` and adds two tests. #5328 is open, assigned to the author, on milestone "Release
5.5.0" with three comments. No upstream commit since the old base `dabd5dccad` touched the 17 files. The author created
the backup ref at `02a61bbd5f` by hand, because the sandbox refused the agent's `update-ref`. The seven commits were
replayed on upstream `main` with identical combined and per-commit patch IDs. The `[#TBD]` commit became `205a3a39b9`
"[#5328] Let KotlinReflectPropertyAccessStrategy defer to other strategies", with a new paragraph that explains why
#5328 needs it and references #4995; the other six messages are unchanged. The reproduction of this record, extended by
the placement of `@EventTag` on the constructor property, compiled with `kotlinc` 2.4.21 and run on Temurin 21 against
classpaths of the same Maven reactor build (no Axon Framework artifact from the local Maven repository), tagged both
events with the raw `UUID` on the base, with `course_<uuid>` on the branch with the Kotlin extension, and with the raw
`UUID` on the branch without the extension. Each of the seven commits passed
`./mvnw -pl common,eventsourcing,test,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test -am verify -DskipTests`,
with the `checkstyle` check, on its own. On the head, the same `verify` with tests passed on Temurin 21.0.13.1, with
8,087 tests run in the reactor modules without failure (682 skipped), and the five changed test classes passed on
Temurin 25.0.5.1 (104 tests). The IntelliJ IDEA 2026.3 command-line formatter with `axon_code_style.xml` and a separate
IDE configuration directory reformats no added Kotlin line; a Kotlin count would not gate anyway, because the scheme
defines no Kotlin settings. It reformats 10 added Java lines, 2 in `DirectlyAccessedProperty.java` and 8 in
`DirectPropertyAccessStrategyTest.java`, which differ from its output only in tab versus space indentation: both files
are tab-indented throughout at the base, and the formatter would re-indent the whole files with spaces. Author decision
of 2026-12-02: keep the tabs, an exception to the zero-line gate of the formatter step, and say so in the body with an
offer to switch the lines to spaces or to reformat the files in a separate change. Qodana for JVM 2026.3 (Community, the
image of this repository's `qodana.yaml`) in diff mode against the base, with the `qodana.recommended` profile, on a
separate worktree of the fork reported 0 problems. The author's CLA with Axoniq is signed (author statement of
2026-12-01). Steps 5 and 6 of ADR-0013 (independent review rounds, a control review, and a final review after the last
sync that also checks the text against the code) follow before the author sees the draft, and step 7 only after the
author approves the final diff and text.

Review round 1 on 2026-12-02: a fresh agent reviewed the branch and the draft in full with the review brief and reported
one major finding, two minor findings, one nit and a fifth finding. Major: the affected-cases list of the body and the
IMPORTANT admonition of the event publishing page claimed that throwing getters, like uninitialized `lateinit`
properties, used to produce no tag, while the base read the field without calling the getter and tagged its value.
Minor: the list missed the changes that happen without `axon-kotlin`, a value class property overriding a property of a
generic interface, tagged through its public bridge getter with the `toString()` of the value class, and a private
Kotlin property next to a public `getId()` function, tagged with the value of the function. Minor: the Javadoc and the
page did not say that `getX()` takes precedence over `x()`. Nit: the supporting commits lacked a bullet for `507568a031`
"Read private and value class properties in the Kotlin strategy". The fifth finding, that the long message of that
commit describes what it does more than how and why, stays as it is by the author's decision of 2026-12-02, which also
chose to fix the other four. A probe compiled with `kotlinc` 2.4.21 and run on Temurin 21 against the same-reactor
classpaths confirmed each premise before the text changed: on the base a Java field and a Kotlin property with a
throwing getter were tagged with the field value and a `null` field produced no tag, while on the branch both fail tag
resolution with or without the extension; on the branch without the extension the generic interface override was tagged
`course_<uuid>` (the bytecode shows a public `getId()` bridge next to the mangled getter) and the private property with
the value of `getId()`; a Java class with both `getId()` and `id()` was tagged with `getId()`; an uninitialized public
`lateinit` property fails on the branch with or without the extension, a private one still produces no tag. The
precedence sentence went into the Javadoc of `AnnotationBasedTagResolver` and `@EventTag` and onto the page, the
admonition now has six items, with the throwing-getter and `lateinit` cases split and the accessor and value class items
generalised, and the body got the same fixes plus the fifth bullet. The Java and page changes were folded into `[#5328]
Read tagged fields through the PropertyAccessStrategy` and `[#5328] Document how tagged fields and properties are read`
by `fixup` commits and a non-interactive `rebase -i --autosquash` on the same base `24867d5533`: seven commits with
unchanged messages, the first four unchanged, the Java changes limited to Javadoc lines, and the head moved from
`664a668830` to `faeffdf437`. The evidence of the pull request preparation was re-run on the new head: each commit
passed `verify -DskipTests` with the `checkstyle` check on its own; the `verify` with tests passed on Temurin 21.0.13.1
with 8,087 tests run without failure (682 skipped); the five changed test classes passed on Temurin 25.0.5.1 (104
tests); the formatter still reformats only the 10 tab-indented Java lines of the author-approved exception and no Kotlin
line, and reformats none of the new Javadoc lines; Qodana in diff mode reported 0 problems; the reproduction again
tagged both events with the raw `UUID` on the base, with `course_<uuid>` on the branch and with the raw `UUID` on the
branch without the extension. `upstream/main` was still at `24867d5533` at both fetches. Review round 2 by a fresh agent
with the same brief follows, because round 1 found a major finding.

Review round 2 on 2026-12-02: a fresh agent reviewed the branch and the draft in full with the review brief and reported
one major finding, three minor findings and two nits. Major: the body said that the Kotlin strategy now also reads
private and internal properties and boxes value class properties the way `kotlin-reflect` does, while on the base it
already read public and internal properties as value class instances, and the reasons for reading private properties
and boxing them itself stood only in the message of the commit. Minor: the #4995 paragraph tied the failure of a tagged
Kotlin property holding `null` to the `propertyFor` fix, while it comes from the unchecked cast in `getValue`. Minor:
the body did not say that the property access changes also reach the other users of `PropertyAccessStrategy`. Minor:
the body did not say that the Kotlin strategy commit can be split out, nor what the tagging commits need from it. Nit:
the formatting note said only that the scheme would re-indent both files. Nit: the new tests use JUnit assertions where
upstream prefers AssertJ. The author decided on 2026-12-02 to fix the first five and to add a `Co-authored-by` trailer
for the author of #4995 to the first commit, with the name and email address of his commit there; the sixth stays,
because the new tests follow the assertion style of each file. A probe compiled with `kotlinc` 2.4.21 and run on
Temurin 21 against the same-reactor classpaths of the base and the old head, with and without the extension, confirmed
each premise before the text changed: public and internal value class properties read the same on the base and on the
branch; private properties fail with an `IllegalCallableAccessException` on the base and are read on the branch; a
nullable value class property holding `null` reads as `CourseId(null)` on the base and as `null` on the branch, and a
`null` Kotlin property value throws a `NullPointerException` on the base; through `PropertyBasedEntityIdResolver` that
`null` case now fails resolution, private Kotlin properties become readable with the extension, and without it a static
`id()` is no longer used as the accessor of a public field and a public field of a package-private class becomes
readable. Beyond those premises, plain `kotlin-reflect` with the property made accessible fails with an
`IllegalCallableAccessException` for properties typed as a private nested or file-private value class, and with an
`IllegalArgumentException` for a property inherited from a generic superclass with a value class as its type argument,
where the base strategy fails the same way and the branch reads the value; the body names all three cases. The probe
reads with plain `kotlin-reflect` last for each payload, because making a cached property accessible would otherwise
let the strategy read private properties in the later reads. #4995, read live with GET requests only, is still an open
draft at `fcd62f6b81` with one commit, nothing was posted there after the comment of 2026-11-27, and its diff does not
change `getValue`. The Kotlin strategy commit, placed alone on top of the first commit, built with the `checkstyle`
check and passed all tests of the Kotlin module; the head without it built, but 12 tests of `EventTagValueClassTest`
failed, and the probe there failed tag resolution for a private property and tagged a nullable value class property
holding `null` as `course_null`, where the base tags the first and leaves the second untagged. The trailer went into
`[#5328] Let KotlinReflectPropertyAccessStrategy defer to other strategies` through an empty `amend!` commit and a
non-interactive `rebase --autosquash` on the same base `24867d5533`: seven commits with unchanged subjects and trees,
the messages of commits 2-7 unchanged, and the head moved from `faeffdf437` to `50bae3c231`. The evidence was re-run on
the new head: each commit passed `verify -DskipTests` with the `checkstyle` check on its own; the `verify` with tests
passed on Temurin 21.0.13.1 with 8,087 tests run without failure (682 skipped); the five changed test classes passed on
Temurin 25.0.5.1 (104 tests); the formatter still reformats only the 10 tab-indented Java lines of the author-approved
exception and no Kotlin line; Qodana in diff mode reported 0 problems; the reproduction again tagged both events with
the raw `UUID` on the base, with `course_<uuid>` on the branch and with the raw `UUID` on the branch without the
extension. `upstream/main` was still at `24867d5533` at both fetches. Review round 3 by a fresh agent with the same
brief follows, because round 2 found a major finding.

Review round 3 on 2026-12-02: a fresh agent reviewed the branch and the draft in full with the review brief and reported
one major finding, two minor findings and three nits. Major: the resolver resolves the property of a tagged field on its
declaring class, and `DirectPropertyAccessStrategy` takes the first match of that name in `Class.getFields()`, which
holds only public fields, inherited ones and interface constants included, so a private tagged field that hides a public
superclass field or an interface constant was tagged with the hidden value. Minor: the body did not say why the simpler
route, making the property accessible and checking for `null`, does not cover the cases the Kotlin strategy commit
handles. Minor: the #4995 paragraph did not say that the first commit credits the author of #4995 as a co-author. Nit:
the accessor item of the affected-cases list lacked inherited accessors such as `Enum.name()`. Nit: the formatting note
cited the spaces of the scheme rather than the 4-space indentation of the project code style in `CONTRIBUTING.md`. Nit:
the Kotlin property access page said that private properties are readable for each use, without the condition of the
strategy's KDoc for a named module. The author approved a code fix for the major finding on 2026-12-02. The resolver now
also reads a tagged field directly when the strategies resolve it to a `DirectlyAccessedProperty` and the tagged field
is not public, without a change to the `Property` API. This is narrower than the reviewer's suggestion to read the field
directly for every `DirectlyAccessedProperty`: a public tagged field resolves to itself, because the own public fields
of a class come first, so public fields keep the read that `[#5328] Make public fields of non-public types readable`
makes accessible, and a guard test pins it. Six new tests in `AnnotationBasedTagResolverTest`, the two hiding cases and
guards for a public field without an accessor, a public field hiding a public field, a private field under an inherited
public getter and an enum field named `name`, ran on the old head with the 50 tests of the class and exactly the two
hiding tests failing (tagged `baseValue` and `CONSTANT`), and all 50 passed with the fix. A probe compiled with
`kotlinc` 2.4.21 and run on Temurin 21 against the same-reactor classpaths, with and without the extension, tagged the
field values on the base, the hidden superclass field and the interface constant on the old head, and the field values
again on the new head; a Kotlin class whose private property hides a public field of its Java superclass behaved the
same, tagged with the hidden field on the old head and with its own value on the base and the new head. The guards were
the same on the old and new head: the public field hiding a public field tagged its own value, the private field under
an inherited getter the value of the getter, and the enum field named `name` the constant name through `Enum.name()`,
where the base tags the field value. Through `PropertyBasedEntityIdResolver`, the probe read the hidden public field and
the interface constant on the base without the extension, on the old head and on the new head alike;
`PropertySequencingPolicy` and `AnnotatedEntityModelRoutingKeyMatcher` look the property up by name the same way, so
this is pre-existing on upstream `main` and not changed here. The statements that the property is resolved on the class
that declares the field and the accessor rules of the Javadoc, the page and the body were checked and kept; the class
Javadoc and the `fieldReader` Javadoc of the resolver now name the new case. The admonition of the event publishing page
got the same `Enum.name()` clause as the body, and the Kotlin property access page the condition for a class in a named
module: its package must be opened, unconditionally or to both the Kotlin extension and `kotlin.reflect`. The fix and
its tests went into `[#5328] Read tagged fields through the PropertyAccessStrategy` and the page fixes into `[#5328]
Document how tagged fields and properties are read`, each with insertions to its message, and the word "only" left the
sentence of the first commit on when a field is read directly, by three `amend!` commits and a non-interactive `rebase
--autosquash` on the same base `24867d5533`: seven commits with unchanged subjects, commits 1-4 with unchanged trees,
the messages of commits 2, 3, 4 and 6 unchanged, and the head moved from `50bae3c231` to `57de7086a5`. #4995, read live
with GET requests only, is still an open draft at `fcd62f6b81`, with nothing posted after the comment of 2026-11-27. The
evidence was re-run on the new head: each commit passed `verify -DskipTests` with the `checkstyle` check on its own; the
`verify` with tests passed on Temurin 21.0.13.1 with 8,093 tests run without failure (682 skipped); the five changed
test classes passed on Temurin 25.0.5.1 (110 tests); the formatter still reformats only the 10 tab-indented Java lines
of the author-approved exception and no Kotlin line, and none of the lines of this round; Qodana in diff mode reported 0
problems; the reproduction again tagged both events with the raw `UUID` on the base, with `course_<uuid>` on the branch
and with the raw `UUID` on the branch without the extension. `upstream/main` was still at `24867d5533` at both fetches.
Review round 4 by a fresh agent with the same brief follows, because round 3 found a major finding.

Review round 4 on 2026-12-02: a fresh agent reviewed the branch and the draft in full with the review brief and reported
one minor finding and three nits, no major finding. Minor: the users paragraph of the body and the supporting commits
did not say that, with the Kotlin extension, an exception thrown by a getter now reaches the caller as is instead of
wrapped in an `InvocationTargetException`. Nit: the formatting note cited only `CONTRIBUTING.md` for the 4-space
indentation, not `axon_code_style.xml`, and did not say what the scheme would produce. Nit: the fourth paragraph of the
first commit's message opened with "The following commits for #5328", which no longer fits once that commit is split out
or the branch is rebased onto #4995. Nit: the body did not say that, with `axon-kotlin`, a tagged Kotlin property that
is not a value class is now read per event through `kotlin-reflect` instead of `Field.get`. By the author's standard of
full quality, all four were fixed. A probe compiled with `kotlinc` 2.4.21 and run on Temurin 21 against the same-reactor
classpaths, reading a `String` property and a value class property with throwing getters through `Property.getValue` and
`PropertyBasedEntityIdResolver`, confirmed the minor finding first: with the extension both reads failed with an
`InvocationTargetException` wrapping the `IllegalStateException` of the getter on the base, and with the
`IllegalStateException` itself on the old head; without the extension the results were equal on both sides, a
`PropertyAccessException` for the `String` property and no resolved property, so a
`TargetEntityIdMemberMismatchException` from the resolver, for the value class property, whose getter name is mangled.
In the same probe, tag resolution tagged the field values on the base and failed on the old head wherever the getter is
called, as the affected-cases list already says. The clause went into the users paragraph and one sentence into the
Kotlin strategy item of the supporting commits. The read path was checked in the code: on the base the resolver reads
each tagged field per resolution through `ReflectionUtils.getFieldValue`, that is `ensureAccessible` and `Field.get` on
the cached `Field`; on the branch it caches a `Property` per payload type and calls its `getValue` per resolution, which
for a Kotlin property that is not a value class runs `kProperty.call` of `kotlin-reflect` with the extension (line 103
of `KotlinReflectPropertyAccessStrategy.kt`) and `Method.invoke` of the getter without it. A benchmark without JMH, on a
data class with one tagged `String` property, ran on Temurin 21 with a 512 MB heap against the four classpaths of the
base and the old head with and without the extension, in three interleaved forks per classpath of 5 warm-up and 10
measured iterations of 1,000,000 calls. The median of the fork medians of a full tag resolution, in nanoseconds, was
115.5 on the base and 202.9 on the old head with the extension, and 135.5 and 124.9 without it; the fork medians with
the extension overlapped, 94.0 to 131.5 on the base and 129.9 to 242.2 on the old head. The isolated reads took 6.6
nanoseconds for `Field.get` through `ReflectionUtils` in every configuration, 20.3 on the base and 13.0 on the old head
for the property read with the extension, and 7.2 and 8.6 without it. Because the forks overlapped, the new sentence of
the "What changes" paragraph names the read through `kotlin-reflect` and says that the difference stayed within the
noise of that rough measurement, without a number. The indentation sources were checked: `CONTRIBUTING.md` asks for
"indenting using 4 spaces", and the Java section of `axon_code_style.xml` sets no indentation option and the scheme has
no `OTHER_INDENT_OPTIONS`, so IntelliJ's Java default of 4 spaces without tabs applies; the formatter output on the new
head adds no line indented with a tab. The formatting note now names both sources and says that reformatting the added
lines with the scheme would produce spaces. The first sentence of the fourth paragraph of the first commit's message now
starts "Fixing #5328 means letting AnnotationBasedTagResolver read tagged fields", with the rest of the message
unchanged, through one empty `amend!` commit and a non-interactive `rebase --autosquash` on the same base `24867d5533`:
seven commits with unchanged subjects and trees, the messages of commits 2-7 unchanged, and the head moved from
`57de7086a5` to `c810d847a2`. #4995, read live with GET requests only, is still an open draft at `fcd62f6b81`, with
nothing posted after the comment of 2026-11-27. The evidence was re-run on the new head: the hiding probe of round 3 and
the getter probe gave the same results as on the old head; each commit passed `verify -DskipTests` with the `checkstyle`
check on its own; the `verify` with tests passed on Temurin 21.0.13.1 with 8,093 tests run without failure (682
skipped); the five changed test classes passed on Temurin 25.0.5.1 (110 tests); the formatter still reformats only the
10 tab-indented Java lines of the author-approved exception and no Kotlin line; Qodana in diff mode reported 0 problems;
the reproduction again tagged both events with the raw `UUID` on the base, with `course_<uuid>` on the branch and with
the raw `UUID` on the branch without the extension. `upstream/main` was at `24867d5533` at the first fetch and at
`38ec72fd61` at the second, which changes only `CommandExecutionException` and `QueryExecutionException`, none of the 17
files of the branch; the branch stays on `24867d5533` until the final sync. With no major finding in round 4, step 6 of
ADR-0013 follows: the control review, the final sync and the final review, and step 7 only after the author approves the
final diff and text.

Cost measurement on 2026-12-02: round 4 had measured the cost of the new read path without JMH and found fork medians of
94.0 to 131.5 nanoseconds on the base against 129.9 to 242.2 on the old head for a Kotlin payload with `axon-kotlin`, so
its sentence that the difference stayed within the noise was not supported well enough to publish. A standalone JMH 1.37
harness outside every repository, built from the `jmh-core`, `jmh-generator-annprocess`, `jopt-simple` and
`commons-math3` jars of the local Maven repository, each equal to the SHA-1 published on Maven Central, and compiled
once with `kotlinc` 2.4.21 and `javac` annotation processing, measured `AnnotationBasedTagResolver.resolve` against
same-reactor `clean package` builds of the base `24867d5533` and the head `c810d847a2`, with no Maven install. Five
payload kinds each carried one tagged member `courseId` holding `c-1`: a Kotlin property that is not a value class, a
Kotlin value class property, a Java field without an accessor, a Java field with a getter and a Java record. Every
configuration, with and without the classes of the Kotlin extension, first resolved the expected tags, `course_c-1` for
the value class property only on the branch with the extension. Each run measured the average time per resolution in a
single fork of 5 warm-up and 10 measured one-second iterations with `-prof gc` and a fixed 512 MB heap: six rounds of
the four configurations on Temurin 21.0.13.1+2-LTS and four rounds of the two configurations with the extension on
Temurin 25.0.5.1+2-LTS, alternating base first and head first, while other agents loaded the machine (one-minute load
average 1.83 to 7.83 on Temurin 21 and 1.85 to 3.30 on Temurin 25). A run is the unit: the summary gives the mean of the
run means with a 99% Student t interval and the allocation per resolution, and the head-minus-base difference with a 99%
unequal-variance t interval, slower or faster when that interval excludes 0. The first measurement found the head slower
with the extension for the Kotlin property (21.7 +/- 9.7 nanoseconds on Temurin 21, 10.1 +/- 3.9 on Temurin 25), the
value class property (34.3 +/- 6.5 and 23.4 +/- 5.8), the Java getter on Temurin 21 (6.5 +/- 3.8) and the record on
Temurin 25 (44.5 +/- 6.0), and no significant difference elsewhere. Profiles with `-prof gc`, `-prof stack`,
`async-profiler` 4.6 and `PrintInlining` showed that the Kotlin property was read through `KProperty1.call` of
`kotlin-reflect`, about 34 nanoseconds per read against about 7 for `Field.get` on Temurin 21, an avoidable cost. The
value class property pays by design for the getter call, `box-impl` and a longer tag value, and the Java getter for the
getter call; the record, whose accessor is tagged as well, calls that accessor twice, and the rest of its Temurin 25
difference came from a JIT compilation of the unchanged stream pipeline of `resolve` that did not reproduce in single
profiled runs. The fix went into the fourth commit through an `amend!` commit and a non-interactive `rebase
--autosquash` on `24867d5533`: `KotlinReflectPropertyAccessStrategy` now reads a property that is not typed as a value
class through the JVM member that `kotlin-reflect` calls, its getter or else its backing field, with the result
`kotlin-reflect` returns, including an `IllegalCallableAccessException` for a member that is not accessible, and keeps
`kotlin-reflect` for static members and for members of value classes and of classes in named modules. The internal
reader types were renamed to match, the KDoc and the commit message describe the new read, and five focused tests in
`KotlinReflectPropertyAccessStrategyTest` compare such properties with `kotlin-reflect` and passed before and after the
change. Commits 1 to 3 keep their SHAs, all subjects and the other six messages are unchanged, and the head moved from
`c810d847a2` to `29ac5ccabd`. The re-measurement with the same protocol found the Kotlin property at 126.1 +/- 1.8
nanoseconds on Temurin 21, down from 137.3 +/- 9.7, still 14.1 +/- 7.9 above the base for the getter call, and no longer
slower on Temurin 25; the value class property and the Java getter on Temurin 21 stayed slower for the reasons above,
and the record and every Temurin 25 case showed no significant difference, with the load reaching 12.70 during two
Temurin 25 rounds. On the new head the hiding and getter probes printed the same results as on `c810d847a2`, the
reproduction again tagged the raw `UUID` on the base, `course_<uuid>` on the branch and the raw `UUID` on the branch
without the extension, each commit passed `verify -DskipTests` with the `checkstyle` check on its own, `verify` with
tests passed on Temurin 21 with 8,098 tests run without failure (682 skipped, the five new tests included), the five
changed test classes passed on Temurin 25 (115 tests), the formatter still reformats only the 10 lines of the
author-approved exception and no Kotlin line, and Qodana in diff mode reported 0 problems. The cost sentence of the body
now names the read through the getter or backing field and states the JMH result for JDK 21 and 25 with the 99%
intervals. `upstream/main` moved from `38ec72fd61` to `0aaf78b8e3`, which adds changes to
`SnapshottingEntityLifecycleHandler` and its test, none of the 17 files of the branch; the branch stays on `24867d5533`
until the final sync. The control review of step 6 of ADR-0013 follows.

The first measurement compared the base `24867d5533` with the old head `c810d847a2`, in nanoseconds per resolution with
99% intervals and bytes allocated per resolution:

| JDK | Payload                     | Kotlin extension | Base           | Head           | Difference    | Allocation base / head (bytes) | Verdict |
| --- | --------------------------- | ---------------- | -------------- | -------------- | ------------- | ------------------------------ | ------- |
| 21  | Kotlin property             | with             | 115.5 +/- 6.5  | 137.3 +/- 9.7  | 21.7 +/- 9.7  | 720 / 703                      | slower  |
| 21  | Kotlin value class property | with             | 115.9 +/- 6.5  | 150.3 +/- 4.4  | 34.3 +/- 6.5  | 693 / 752                      | slower  |
| 21  | Java field without accessor | with             | 113.2 +/- 2.7  | 113.8 +/- 3.1  | 0.5 +/- 3.3   | 680 / 680                      | same    |
| 21  | Java field with getter      | with             | 114.1 +/- 3.6  | 120.6 +/- 3.0  | 6.5 +/- 3.8   | 680 / 683                      | slower  |
| 21  | Java record                 | with             | 167.0 +/- 31.3 | 176.5 +/- 31.7 | 9.5 +/- 35.9  | 1011 / 992                     | same    |
| 21  | Kotlin property             | without          | 114.0 +/- 6.0  | 121.0 +/- 12.9 | 7.1 +/- 12.3  | 691 / 704                      | same    |
| 21  | Kotlin value class property | without          | 114.2 +/- 4.5  | 115.5 +/- 7.1  | 1.3 +/- 7.0   | 680 / 683                      | same    |
| 21  | Java field without accessor | without          | 111.5 +/- 9.5  | 109.8 +/- 19.5 | -1.8 +/- 18.8 | 697 / 680                      | same    |
| 21  | Java field with getter      | without          | 115.1 +/- 7.6  | 118.6 +/- 2.8  | 3.5 +/- 7.4   | 680 / 685                      | same    |
| 21  | Java record                 | without          | 181.0 +/- 6.7  | 179.8 +/- 14.7 | -1.2 +/- 14.8 | 1013 / 1003                    | same    |
| 25  | Kotlin property             | with             | 85.8 +/- 3.8   | 95.9 +/- 4.2   | 10.1 +/- 3.9  | 704 / 736                      | slower  |
| 25  | Kotlin value class property | with             | 86.6 +/- 5.3   | 110.1 +/- 6.5  | 23.4 +/- 5.8  | 720 / 800                      | slower  |
| 25  | Java field without accessor | with             | 88.0 +/- 6.2   | 85.0 +/- 4.4   | -3.0 +/- 5.3  | 728 / 704                      | same    |
| 25  | Java field with getter      | with             | 86.8 +/- 5.9   | 89.5 +/- 1.4   | 2.7 +/- 6.1   | 720 / 752                      | same    |
| 25  | Java record                 | with             | 126.1 +/- 6.7  | 170.6 +/- 3.5  | 44.5 +/- 6.0  | 968 / 992                      | slower  |

The re-measurement compared the base `24867d5533` with the new head `29ac5ccabd`, in the same units:

| JDK | Payload                     | Kotlin extension | Base           | Head           | Difference    | Allocation base / head (bytes) | Verdict |
| --- | --------------------------- | ---------------- | -------------- | -------------- | ------------- | ------------------------------ | ------- |
| 21  | Kotlin property             | with             | 112.0 +/- 7.7  | 126.1 +/- 1.8  | 14.1 +/- 7.9  | 699 / 680                      | slower  |
| 21  | Kotlin value class property | with             | 114.9 +/- 7.8  | 145.9 +/- 8.7  | 31.1 +/- 9.4  | 701 / 763                      | slower  |
| 21  | Java field without accessor | with             | 117.7 +/- 15.3 | 115.2 +/- 5.1  | -2.5 +/- 14.8 | 699 / 704                      | same    |
| 21  | Java field with getter      | with             | 113.3 +/- 5.3  | 122.5 +/- 4.8  | 9.2 +/- 5.8   | 691 / 707                      | slower  |
| 21  | Java record                 | with             | 163.3 +/- 31.0 | 178.0 +/- 12.6 | 14.8 +/- 30.8 | 1003 / 992                     | same    |
| 21  | Kotlin property             | without          | 114.1 +/- 4.9  | 116.0 +/- 5.5  | 1.9 +/- 5.9   | 691 / 685                      | same    |
| 21  | Kotlin value class property | without          | 113.1 +/- 2.4  | 116.7 +/- 8.1  | 3.6 +/- 8.5   | 688 / 704                      | same    |
| 21  | Java field without accessor | without          | 116.0 +/- 9.3  | 115.8 +/- 4.3  | -0.2 +/- 8.9  | 691 / 701                      | same    |
| 21  | Java field with getter      | without          | 115.0 +/- 6.6  | 118.3 +/- 7.9  | 3.3 +/- 8.3   | 717 / 691                      | same    |
| 21  | Java record                 | without          | 162.5 +/- 33.5 | 179.8 +/- 6.1  | 17.3 +/- 34.1 | 1008 / 1003                    | same    |
| 25  | Kotlin property             | with             | 89.3 +/- 9.2   | 93.5 +/- 15.9  | 4.2 +/- 14.5  | 736 / 740                      | same    |
| 25  | Kotlin value class property | with             | 96.5 +/- 34.5  | 112.0 +/- 15.2 | 15.5 +/- 29.7 | 736 / 808                      | same    |
| 25  | Java field without accessor | with             | 89.4 +/- 7.4   | 88.1 +/- 9.9   | -1.2 +/- 8.6  | 720 / 736                      | same    |
| 25  | Java field with getter      | with             | 94.9 +/- 22.1  | 85.8 +/- 2.0   | -9.0 +/- 22.1 | 736 / 688                      | same    |
| 25  | Java record                 | with             | 141.0 +/- 77.5 | 172.0 +/- 4.9  | 31.0 +/- 77.7 | 968 / 992                      | same    |

Control review on 2026-12-04: a fresh agent reviewed the whole branch and the draft with the unchanged review brief, as
the control review of step 6 of ADR-0013, and reported no major finding, one minor finding and four nits. Minor:
`memberReaderOf` read a getter as `callableAccess { unwrapInvocationTarget { getter.invoke(target) } }`, so an
`IllegalAccessException` that the getter throws itself became an `IllegalCallableAccessException`, unlike
`kotlin-reflect`, the KDoc and the message of the Kotlin strategy commit. Nit: the value class reader of `readingOf`
called `getter.invoke` and `field.get` without `callableAccess`, so a value class property created through the public
constructor of `KotlinReflectProperty`, whose getter or backing field is not accessible, failed with an
`IllegalAccessException` where `kotlin-reflect` fails with an `IllegalCallableAccessException`. Nit: no test proved that
properties that are not value classes are read without `kotlin-reflect`. Nit: the body said that a Kotlin property is
read "through its getter, or through its backing field when it has none, instead of `Field.get`", which misleads, and
the Kotlin strategy item of the supporting commits did not say that other properties are read through their getter or
backing field instead of the `call` of `kotlin-reflect`. Nit: maintainers cannot reproduce the JMH numbers. The fix and
its evidence were produced on 2026-12-02. `Method.invoke` throws an `IllegalAccessException` only for its own access
check and wraps every exception of the getter, such an exception included, in an `InvocationTargetException`, while
`kotlin-reflect` converts only its own access failure and the unwrapping around `kProperty.call` throws the exception of
the getter as is, so the conversion has to run innermost. Every reflective getter read is now `unwrapInvocationTarget {
callableAccess { getter.invoke(target) } }`, in `memberReaderOf` and in the value class reader of `readingOf`, and the
field reads are `callableAccess { field.get(target) }`: only the failed access check becomes an
`IllegalCallableAccessException`, and the exception of a getter, an `IllegalAccessException` included, reaches the
caller as is. The call of `box-impl` keeps no `callableAccess`, because the strategy only uses a `box-impl` method that
it has made accessible, so its access check cannot fail and the wrapper would be dead code. The KDoc of
`callableAccess`, `readingOf` and `memberReaderOf` states the order and the guarantee in words. Four tests were written
first in `KotlinReflectPropertyAccessStrategyTest`: a getter that throws an `IllegalAccessException`, on a `String`
property and on a value class property, reaches the caller as is, while `kProperty.call` wraps it in an
`InvocationTargetException`; an inaccessible value class property, with only a backing field and with a private getter,
read through the public constructor fails with an `IllegalCallableAccessException`, like `kProperty.call`; and public,
private, internal, protected and inherited properties that are not value classes are read with no
`kotlin.reflect.jvm.internal` frame on the stack, while `kProperty.call` shows such frames as the control. The run on
`29ac5ccabd` failed exactly the test for the `String` property getter and the test for the inaccessible value class
properties, both with the wrong exception type, and the other two tests, which carry their controls, passed as guards.
The fix and the tests went into the fourth commit through one `fixup!` commit of the two Kotlin files and a
non-interactive `rebase --autosquash` on `24867d5533`, without a change of its message, because its statements that the
reader returns what `kotlin-reflect` returns and that the exception of a getter reaches the caller as is are now true on
both read paths: commits 1 to 3 keep their SHAs, all subjects and the messages of the other six commits are unchanged,
and the head moved from `29ac5ccabd` to `8892ceeb99`. On that head the focused test class passed with the four new
tests, and the probes of the control reviewer, run unchanged, printed the behaviour of `kotlin-reflect`: the
`IllegalAccessException` of the getter as is, an `IllegalCallableAccessException` for the inaccessible value class
property, and no `kotlin.reflect.jvm.internal` frame for the five properties of the fast path. The body now says that
the Kotlin property is read through its getter, when it has one, instead of its backing field, the Kotlin strategy item
says that other properties are read through their getter or backing field instead of the `call` of `kotlin-reflect`, and
the paragraph with the numbers ends by offering the JMH benchmark on request. The benchmark is not included: the
repository has no JMH module, dependency or benchmark source, so including it would add build infrastructure that the
maintainers did not ask for in a fix of #5328, and posting it elsewhere would be a publication that needs the author's
approval.

Final sync on 2026-12-04: `upstream/main` was fetched again and had moved from `0aaf78b8e3` to `1f080bdd91`, so the sync
of 2026-12-02 on `0aaf78b8e3` and its evidence were replaced by the ones below. Since `24867d5533`, upstream changed
among others the handler annotations of `messaging` and `eventsourcing` (repeated handler annotations and the check of a
`@MetadataValue` parameter), the snapshot documentation, `SnapshottingEntityLifecycleHandler`,
`CommandExecutionException` and `QueryExecutionException`, and none of the 17 files of the branch. #4995, read with GET
requests only, is unchanged: an open draft at `fcd62f6b81` with two comments and one review. The non-interactive
`rebase` of the branch onto `1f080bdd91` finished without a conflict, and `range-diff` against the head before the sync
showed all seven commits as patch-identical: the branch has seven commits with unchanged messages, the first
`686086abee` and the head `c3ecd4a9cb`, on `1f080bdd91`. On the synced head the hiding and getter probes printed the
same results as before, and the tag checks printed the same tags as before on Temurin 21 and 25, `course_c-1` for the
value class property only on the branch with the Kotlin extension. The reproduction again tagged both events with the
raw `UUID` on the base, with `course_<uuid>` on the branch and with the raw `UUID` on the branch without the extension.
Each commit passed `verify -DskipTests` with the `checkstyle` check on its own, and `verify` with tests passed on
Temurin 21.0.13.1 with 8,177 tests run without failure (682 skipped, the four new tests included). The five changed test
classes passed on Temurin 25.0.5.1 (119 tests). The formatter still reformats only the 10 tab-indented Java lines of the
author-approved exception and no Kotlin line, with no new tab-indented line in the branch, and Qodana 2026.3 in diff
mode against `1f080bdd91` reported 0 problems. The JMH re-check ran four interleaved single-fork rounds on Temurin 21
with the Kotlin extension, base first in the odd rounds and head first in the even ones, with the settings of the cost
measurement above, for the Kotlin property and the Kotlin value class property only, on `1f080bdd91` and on the synced
head, with the one-minute load average between 1.45 and 2.49. The mean times per resolution, with 99% intervals, were
113.8 +/- 12.8 nanoseconds on the base and 125.1 +/- 24.5 on the head for the Kotlin property, and 116.8 +/- 8.3 and
147.8 +/- 3.8 for the value class property, which differ from the six-run means of the body by 1.9 +/- 10.7, -1.0 +/-
24.6, 2.0 +/- 8.4 and 1.9 +/- 9.1 nanoseconds, so every interval contains 0, the numbers of the body hold and its
measurement sentences stay as they are. The final review by a fresh agent (step 6 of ADR-0013) follows, and step 7 only
after the author approves the final diff and text.

Final review on 2026-12-04: a fresh agent reviewed the whole branch and the draft with the unchanged review brief, as
the final review of step 6 of ADR-0013, and reported no major finding, one minor finding and one nit. Minor: the
no-difference sentence of the body left out Temurin 25 without `axon-kotlin`, a configuration that the cost measurement
never ran, because Temurin 25 ran only the two configurations with the extension. Nit: the "Measured with JMH" sentences
continued the "What changes" paragraph instead of standing in their own paragraph. The reviewer also suggested,
optionally, offering the benchmark as a gist. That was not adopted: the body already offers the benchmark on request,
and a gist would be a publication that needs the author's approval. The author decided on 2026-12-04 to measure the
missing configuration rather than say that it was not measured, and to put the measurement sentences in their own
paragraph. `upstream/main`, read with `ls-remote` and without a fetch, was `1f080bdd91` before and after the measurement,
and the branch head was `c3ecd4a9cb` with the same seven commits and 17 files. The measurement used the harness of the
cost measurement, compiled again with Kotlin 2.4.21 from the local Maven repository into class files byte-identical to
those of 2026-12-02, and same-reactor `clean package` builds of `1f080bdd91` and `c3ecd4a9cb` with no Maven install. The
two configurations without the Kotlin extension first resolved on Temurin 25 the same tags as on Temurin 21, and then ran
four interleaved single-fork rounds per side on Temurin 25.0.5.1+2-LTS, base first in the odd rounds and head first in
the even ones, over all five payloads, with the settings and the 99% intervals of the cost measurement and a one-minute
load average between 2.46 and 4.98. No payload was slower or faster, so the body now counts every payload on JDK 25
without `axon-kotlin` among the cases that showed no significant difference. The interval of the Java record, 33.2 +/-
74.1 nanoseconds, is wide and contains 0, so the measurement does not rule out a difference of that size for it. The
other numbers of the body come from the measurement of 2026-12-02 on `24867d5533` and `29ac5ccabd`, whose Temurin 21
numbers with the extension the re-check of the final sync confirmed on the synced state. That re-check compiled its
harness with Kotlin 2.5.0, which had replaced 2.4.21 as the `kotlinc` of the machine on 2026-12-03, so its four Kotlin
classes differ from those of the cost measurement in their metadata (`mv=[2,5,0]` against `[2,4,0]`) while their method
code is equal and its Java classes are byte-identical, so it timed the same code. A fresh final review of the changed
text follows, and step 7 only after the author approves the final diff and text.

The measurement without the Kotlin extension on Temurin 25 compared the base `1f080bdd91` with the synced head
`c3ecd4a9cb`, in nanoseconds per resolution with 99% intervals and bytes allocated per resolution:

| JDK | Payload                     | Kotlin extension | Base           | Head          | Difference    | Allocation base / head (bytes) | Verdict |
| --- | --------------------------- | ---------------- | -------------- | ------------- | ------------- | ------------------------------ | ------- |
| 25  | Kotlin property             | without          | 87.5 +/- 4.2   | 89.7 +/- 4.7  | 2.2 +/- 4.4   | 720 / 752                      | same    |
| 25  | Kotlin value class property | without          | 88.1 +/- 1.8   | 86.7 +/- 5.0  | -1.4 +/- 5.3  | 744 / 736                      | same    |
| 25  | Java field without accessor | without          | 88.7 +/- 8.3   | 88.0 +/- 10.0 | -0.6 +/- 9.0  | 720 / 736                      | same    |
| 25  | Java field with getter      | without          | 86.8 +/- 6.4   | 86.9 +/- 5.2  | 0.1 +/- 5.7   | 704 / 696                      | same    |
| 25  | Java record                 | without          | 138.6 +/- 73.8 | 171.8 +/- 6.2 | 33.2 +/- 74.1 | 968 / 992                      | same    |

Java record cost on 2026-12-04: after the final review, the Java record numbers were checked again, because the body
counted the record on Temurin 25 among the cases with no significant difference while its runs there fell into two
speed levels. No new measurement ran: the check read the 72 single-fork runs with the Java record of the cost
measurement of 2026-12-02 (`24867d5533` against `c810d847a2` and against `29ac5ccabd`, Temurin 21 with and without the
Kotlin extension and Temurin 25 with it) and of the final review (`1f080bdd91` against `c3ecd4a9cb`, Temurin 25 without
it). No run lies between 145.1 and 164.9 nanoseconds, which separates a faster and a slower level: on Temurin 25,
`main` was at the faster level in 10 of 12 runs and the branch in none of 12, and on Temurin 21 `main` in 6 of 24 and
the branch in 1 of 24. The three branch states differ in the 17 files of the branch only in
`KotlinReflectPropertyAccessStrategy.kt` and its test. Diagnostic runs on Temurin 25.0.5.1 with the Kotlin extension and
their compile logs showed one C2 decision in the stream pipeline of `resolve` that separates the levels:
`java.util.AbstractList$RandomAccessSpliterator::forEachRemaining` is inlined in the faster runs and fails with "already
compiled into a big method" in the slower ones. With that inlining forced by `-XX:CompileCommand=inline`, four runs per
side took 125.2 to 125.9 nanoseconds on `main` and 128.2 to 129.2 on the branch, so the branch's own cost for the record
is about 3 nanoseconds where the pipeline is inlined. Why the branch never reached the faster level on its own was not
established, and the decision was examined on Temurin 25 only. This identifies the JIT compilation that the cost
measurement of 2026-12-02 named as the rest of the record's Temurin 25 difference. The record payload has two tagged
members, not one: `javac` copies the `@EventTag` of a record component to the private field and to the implicitly
declared accessor, which the measurement paragraph of 2026-12-02 and the former body did not say, and on the branch both
members are read through the accessor. That double evaluation exists on `main` and was reported on 2026-12-04 as
AxonIQ/AxonFramework#5372, see [UP-0020](0020-record-component-tag-resolved-twice.md), which also records a trial that
read the record component once. The author decided on 2026-12-04 to change no code on the branch for it, to leave the
double evaluation to #5372 and to change only the text of the body, without a new measurement.

Figure-free body on 2026-12-04: the author then decided that the body carries no measurement figures at all, because
exact figures depend on the local environment; the figures stay in this record, in the tables above and in the paragraph
before this one. The "Measured with JMH" paragraph of the body is replaced by a qualitative one that names the measured
payloads and configurations. Because the re-measurement of 2026-12-02 found the Kotlin property, the Kotlin value class
property and the Java field with a getter slower on Temurin 21 with `axon-kotlin`, at 99%, the paragraph names those
three cases with the reason, the getter call and the boxing, and says that every other case except the Java record
showed no significant difference; it still offers the benchmark on request. A new paragraph after it states the Java
record case without figures: the record component is evaluated as two members, which pre-dates this change and is
reported as #5372, so the approach of the pull request cannot be as efficient for records as it could be, and the pull
request adds only a small cost of its own. The basis of that last clause is the forced-inline comparison above on
Temurin 25, about 3 nanoseconds; on Temurin 21 the branch's own cost for the record was not isolated. The body no longer
says that each measured payload has one tagged member. The relation paragraph of
[UP-0020](0020-record-component-tag-resolved-twice.md) now records that the code of the branch stays unchanged and that
the body references #5372. Every other paragraph of the body, the title, the review brief and the branch are unchanged,
and the clone and the evidence were only read. The final review by a fresh agent with the unchanged review brief (step
6 of ADR-0013) follows, and step 7 only after the author approves the final diff and text.

Final review on 2026-12-04 after the figure-free body: 0 major, 2 minor, 1 nit; the reviewer built the branch on JDK 21
with tests and found the claims about #5328, #4995 and #5372 accurate. The author approved closing all three in the
text. First, a record that also declares a public `getX()` for a tagged component gets the value of `getX()` as an
additional tag at the branch (probe: `get-c-1` and `c-1`, where `main` gives one tag), so the affected-cases bullet and
the record paragraph now say so. Second, the getter call does not explain why the three slower Temurin 21 cases are
slower only with `axon-kotlin`, because the read path of a Java payload is the same with and without the extension, so
the body no longer states a cause and says the Java record took longer in some runs on Temurin 25. Third, the record
paragraph opens with the existing inefficiency. No new review round runs, by the author's cap of 2026-12-04.

Shorter body on 2026-12-04: the author found the body long and hard to read and approved a seven-part structure: what
the pull request does, the behaviour change as a short list with the admonition and the upgrade advice, the
access-strategy commits one line each, the performance in a few sentences without figures, the overlap with #4995, the
formatting in one sentence and the verification. The body went from 1861 to 968 words, counted with `wc -w` inside the
fence. Statements that the commit messages of the branch, the Javadoc of `AnnotationBasedTagResolver` and `@EventTag`
or the reference guide pages of the branch already make, or that the remaining text implies, left the body, among them
the `kotlin-reflect` cases of the strategy (`box-impl`, private nested and file-private value classes, generic
superclasses), the field read fallbacks of the resolver, the accessor rules and the full wording of the affected cases;
the other statements stayed, some shortened. One statement is new, approved by the author: a verification item says,
without figures, that most of the diff is tests and test fixtures and that the small production change is nearly all in
two classes. Its source is `git diff --numstat 1f080bdd91..c3ecd4a9cb`: the 9 test and fixture files add 1796 lines,
the 6 production files add 465 and remove 31, of which `KotlinReflectPropertyAccessStrategy.kt` and
`AnnotationBasedTagResolver.java` add 451 and remove 29, and the 2 reference guide pages add 40 and remove 2. No other
claim was added. The claim map of quick task 261204-q3x lists where each statement of the former body lives now. The
branch, the title and the review brief are unchanged, the clone was only read and nothing was posted. A check by a
fresh agent that no claim was lost follows, and step 7 of ADR-0013 only after the author approves the text.

Claim check on 2026-12-04 after the shorter body: a fresh agent compared the shorter body with the former one and the
branch and found every statement supported and no claim lost that a reviewer needs. By the author's decision, its
wording notes were applied: the verification item no longer calls the production change small, the record sentence of
the performance paragraph names the read through `getX()` again, the long performance sentence is split, the subject of
the #4995 overlap sentence is the first commit and the co-author credit is its own sentence, and three clauses with an
unclear reference (the `kotlin-reflect` commit details, the nullable value class case and the first verification item)
are reworded. No claim was added or removed.

Step 7 on 2026-12-04: after the author approved the shorter body with the claim check wording fixes, the branch
`enhancement/5328/event-tag-property-access` was pushed to the author's fork and pull request #5374
(<https://github.com/AxonIQ/AxonFramework/pull/5374>) was opened against `main` from commit `c3ecd4a9cb`, with each
prose paragraph and list item joined into one line; the posted body was read back and has the same words as the
approved text. GitHub reports the pull request as mergeable. The record stays `reported`, because the lifecycle has no
state for an open fix pull request.

Publication note: the draft is hand-wrapped like the rest of the record. GitHub renders every single newline in a pull
request description as a line break (`<br>`), so each prose paragraph and each list item is joined into one line when
the pull request is opened, code blocks keep their lines, and the footer stays its own paragraph. Per the author's
decision of 2026-12-01, the body ends with the ADR-0013 footer alone, without a line that names the coding tool. The
review rounds check the formatting note of the body, the author-approved exception of 2026-12-02 for the tab-indented
lines.

Title: Read `@EventTag` fields through the `PropertyAccessStrategy`

<!-- prettier-ignore -->
````markdown
Resolves #5328

`AnnotationBasedTagResolver` now reads a tagged field through `PropertyAccessStrategy.getProperty`, following option 1
of the issue, so with `axon-kotlin` on the classpath a Kotlin `value class` property is tagged with the `toString()` of
the value class instead of its underlying value. As requested in the issue, no pure Java module gets a Kotlin
dependency: there are no POM changes, `common` and `eventsourcing` gain no Kotlin import, and the Kotlin-specific
reading stays in `KotlinReflectPropertyAccessStrategy` of the Kotlin extension.

Behaviour change: for some payloads, new events get other tag values, while stored events keep their tags, so
`EventCriteria` built from the old values stop matching part of the history, without any error:

- Kotlin `value class` properties, with `axon-kotlin`, or without it when a public getter returns the value class
  instance: now tagged with the `toString()` of the value class.
- Java fields, and Kotlin properties without `axon-kotlin`, with a public `getX()` or `x()` method: now tagged with the
  value of that method.
- Kotlin properties with a custom getter, and overridden `open val` properties: now tagged with the value of the getter.
- Java records with an explicitly declared accessor: now tagged with its value. A record that also declares a public
  `getX()` for a tagged component gets the value of `getX()` as an additional tag, because the implicitly declared
  accessor stays a tagged member too.
- Java fields and Kotlin properties whose getter throws an exception: tag resolution now fails, where before the field
  value was tagged, or no tag was produced for a `null` field.
- Uninitialized `lateinit` properties read through a getter: tag resolution now fails instead of producing no tag.

A new IMPORTANT admonition on the event publishing page lists these cases and advises checking the tags events produce
before upgrading, and adjusting criteria, or upcasting or re-tagging stored events, where needed.

Supporting commits, each detailed in its commit message; the access-strategy changes also apply to the other users of
`PropertyAccessStrategy` (`PropertyBasedEntityIdResolver`, `PropertySequencingPolicy` and
`AnnotatedEntityModelRoutingKeyMatcher`):

- `KotlinReflectPropertyAccessStrategy` returns `null` instead of throwing a `NullPointerException` for non-Kotlin
  classes and unknown property names, and reads `null` property values.
- `DirectlyAccessedProperty` makes its field accessible with `Field.trySetAccessible`, so a public field of a non-public
  type stays readable from another package.
- `AbstractMethodPropertyAccessStrategy` no longer treats static methods, such as a factory method `empty()`, as
  accessors.
- `KotlinReflectPropertyAccessStrategy` reads private properties and boxes value class properties itself, so a nullable
  value class property holding `null` resolves to `null` instead of an instance wrapping `null`, and
  `PropertyBasedEntityIdResolver` then rejects it; it reads other properties through their getter or backing field and
  rethrows the exception of a getter as is. The commit message details where `kotlin-reflect` fails or is wrong; making
  the property accessible and checking for `null` does not cover those cases. Tagging needs this commit, which stands on its own on top of the
  first commit and, if you prefer, can be a separate pull request, merged before or together with this change.
- The reference guide pages on event publishing and Kotlin property access describe how tagged fields and properties are
  read.

Performance: JMH runs on JDK 21 and JDK 25, with and without `axon-kotlin`, over a Kotlin property, a Kotlin value class
property, a Java field with and without a getter and a Java record showed no significant difference, with two
exceptions. On JDK 21 with `axon-kotlin`, the first two and the Java field with a getter took longer, for a reason I have
not isolated; on JDK 25, the Java record took longer in some runs. For Java records, the cost is bounded by an existing
inefficiency on `main`, reported in #5372, which proposes evaluating each component once: `javac` copies the `@EventTag`
of a record component to the private field and the implicitly declared accessor, so each tagged component is evaluated
twice, now through the accessor both times, or for the field through `getX()` when the record also declares one. This pull request does not change that and adds only a small cost of its
own. The benchmark is not included, because the repository has no JMH setup; it is available on request.

Overlap with #4995: the first commit shares with that draft pull request the change that lets
`KotlinReflectPropertyAccessStrategy.propertyFor` return `null` instead of throwing a `NullPointerException`, and the
nullable return of `PropertyAccessStrategy.propertyFor`, which this change needs. Beyond #4995, the first commit reads
property values that are `null`, declares the nullable return of `AbstractMethodPropertyAccessStrategy.propertyFor` and
adds a regression test for `PropertySequencingPolicy` on a Java class. It credits the author of #4995 as a co-author. I
asked on #4995 on
2026-11-27 how its author would like to combine the changes, without an answer so far. If #4995 is merged first, I will
rebase onto it and drop the overlap; alternatively, this pull request can supersede #4995. Either is fine with me.

Formatting: the added lines in `DirectlyAccessedProperty` and `DirectPropertyAccessStrategyTest` use tabs, following the
existing indentation of those two files rather than the 4-space indentation of `axon_code_style.xml` and
`CONTRIBUTING.md`, so neither file mixes indentation; I can switch them to spaces, or reformat both files separately, if
you prefer.

Verification:

- The reproduction from the issue, plus the same event with `@EventTag` on the constructor property, tags both events
  with the underlying UUID on the base commit. On this branch, it tags them with the `toString()` of the value class
  when `axon-kotlin` is on the classpath, and with the UUID otherwise.
- Each commit builds on its own, with its tests compiled and checkstyle checked.
- `./mvnw -pl common,eventsourcing,test,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test -am verify` passes on JDK
  21, and the five changed test classes pass on JDK 25.
- Most of the diff is tests and test fixtures; the production change is nearly all in
  `KotlinReflectPropertyAccessStrategy` and `AnnotationBasedTagResolver`, which reviewers may want to read first.

`AnnotationBasedEntityIdResolver` is unchanged, so the `@TargetEntityId` side discussed in #3761 is not covered here.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Change of approach on 2026-12-05

The behaviour changes that #5374 introduces and the automated CodeRabbit review of it (verified in quick task
261204-t8e) showed problems that come from reading a tagged field through the `PropertyAccessStrategy`, not from the
implementation: the accessor-over-field change reaches every Java payload with a tagged field, a tagged field and its
tagged accessor run the accessor twice, a hidden public field is found through the unspecified order of
`Class.getFields()`, and the supporting commits change the strategies for their other users, with one regression for a
value-class-typed property declared in the body of another value class. By the author's decision, the record proposes a
narrower approach to the maintainer: a field tag takes the field value and a method tag the method value, as on `main`,
and Kotlin converts a field value to its property's value class through a small `MemberValueResolver` extension point in
`common`, built like `NullabilityResolver`. If the maintainer agrees, a new pull request replaces #5374; the defects of
the property access strategies become separate issues, except the `NullPointerException` that #4995 addresses.

On 2026-12-05, after a fresh-agent review of the drafts and the author's approval, #5374 was converted to a draft, the
proposal was posted on #5328 ([comment](https://github.com/AxonIQ/AxonFramework/issues/5328#issuecomment-7418463041))
and a note on #5374 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5374#issuecomment-7418469026)). Both texts
were posted with each prose paragraph and list item joined into one line, read back, and have the same words as the
approved texts below. The record stays `reported`.

Comment on #5328:

````markdown
Following your choice of option 1, I implemented it in #5374. The behaviour changes it introduces and an automated
review of it showed problems that come from reading a tagged field through the `PropertyAccessStrategy`, rather than
from the implementation:

- The accessor-over-field change I asked about turned out to reach further than I expected. For any Java payload with a
  tagged field, a public `getX()` or `x()` method now supplies the tag value, a getter that throws now breaks tag
  resolution, and #5374 lists further cases. None of them is needed to fix #5328, which is about Kotlin value classes.
- When a field and its accessor are both tagged, the accessor runs twice per resolution, once for each tagged member
  ([review](https://github.com/AxonIQ/AxonFramework/pull/5374#pullrequestreview-6189344499)).
- A tagged public field that hides a public field of the same name is looked up by name in `Class.getFields()`, whose
  order the JDK does not specify, so reading the right value rests on an implementation detail: HotSpot happens to list
  the declared field first ([review comment](https://github.com/AxonIQ/AxonFramework/pull/5374#discussion_r4800086103)).
- The strategies are shared with `PropertyBasedEntityIdResolver`, `PropertySequencingPolicy` and
  `AnnotatedEntityModelRoutingKeyMatcher`. To serve tags, four supporting commits of #5374 change the strategies, which
  changes their behaviour for those users as well, and one of these changes broke reading a property of a value class
  type that is declared in the body of another value class, which works on `main` ([review
  comment](https://github.com/AxonIQ/AxonFramework/pull/5374#discussion_r4800086128)).

I would therefore like to propose a narrower approach, under the same condition that no pure Java module gets a Kotlin
dependency. It leaves the property access strategies untouched for their other users and keeps the Kotlin specifics in
the extension, while all languages keep sharing one tag resolver:

- A tag on a field takes the value of the field, and a tag on a method the value of the method, as on `main`.
- For Kotlin, the value of a field is converted to the type its property declares, so a value class property is tagged
  with the `toString()` of the value class instead of its underlying value. This goes through a small extension point in
  `common`, built like `NullabilityResolver`: implementations are discovered through `ServiceLoader` and ordered by
  `@Priority`, the discovered resolvers are cached per inspected class, and the Kotlin extension provides one. A sketch:

```java
@Internal
public interface MemberValueResolver {

    // Asked once per member while a payload type is inspected; null when it does not handle the member.
    @Nullable MemberValueReader readerFor(Member member);

    // Consults the resolvers on the class path and falls back to ReflectionUtils.getMemberValue.
    static MemberValueReader resolveReader(Member member) { ... }
}

@Internal
@FunctionalInterface
public interface MemberValueReader {

    @Nullable Object read(Object target);
}
```

`AnnotationBasedTagResolver` asks for a reader of each tagged member when it inspects the payload type, instead of
calling `ReflectionUtils.getMemberValue` directly. The Kotlin implementation handles a field of a Kotlin class whose
property has a value class type that the field does not hold as such, and boxes a non-null field value into the value
class, while a `null` stays `null`; for any other member it returns `null`. Deciding once per member keeps
kotlin-reflect off the per-event path.

With this, the only behaviour change is for Kotlin value class properties when the Kotlin extension is on the classpath:
new events of such payloads get a different tag value than the stored ones, which the documentation would point out, as
#5374 does. A value class that implements `Iterable` or `Map` is expanded like any other such value. Records stay as
they are, which #5372 covers, and `@get:EventTag` on a value class property stays out of scope; the new pull request
would document that the property itself should be tagged. `AnnotationBasedEntityIdResolver` reads `@TargetEntityId`
members with `ReflectionUtils.getMemberValue` as well, so the same extension point could later address #3761.

If you agree, I will open a new pull request with this approach and close #5374. I will report the defects of the
property access strategies that #5374 worked around as separate issues, apart from the `NullPointerException` for
non-Kotlin classes, which #4995 already addresses. The new pull request would not touch the property access strategies,
so it would not overlap with #4995. In the meantime, I have converted #5374 to a draft.

Do you agree with this approach, and do you have a preference for the names or the package? I would use
`org.axonframework.common.member`.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Note on #5374:

```markdown
I am converting this pull request to a draft. The behaviour changes it introduces and its automated review showed
problems with reading tagged fields through the `PropertyAccessStrategy` that come from the approach itself, so I
proposed a narrower approach in #5328 (https://github.com/AxonIQ/AxonFramework/issues/5328#issuecomment-7418463041). If
the maintainers agree, a new pull request will replace this one.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```
