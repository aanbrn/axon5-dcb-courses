---
id: "UP-0004"
product: "axon"
product-version: "5.4.2"
status: "reported"
workaround: true
upstream:
  [
    "https://github.com/AxonIQ/AxonFramework/issues/5328",
    "https://github.com/AxonIQ/AxonFramework/pull/5374",
    "https://github.com/AxonIQ/AxonFramework/pull/5387",
    "https://github.com/AxonIQ/AxonFramework/pull/4995",
    "https://github.com/AxonIQ/AxonFramework/issues/5421",
  ]
reported: "2026-11-23"
updated: "2027-01-02"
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

A tagged collection yields one tag for each element that is not null, with the element's `toString()`, as Axon's
resolver does. The defect of this record does not reach these elements, because the JVM holds the IDs of a
`List<CourseId>` boxed, so both resolvers tag their TypeIDs. The KDoc of `KotlinTagResolver` names the values that the
two expand differently.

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

An `axon-kotlin` release that contains the Kotlin-aware tag resolver of the merged pull request for #5328, which tags an
annotated value-class property with the `toString()` of the value class. Since the maintainer reply of 2026-12-07 the
upstream direction is an opt-in resolver in the Kotlin extension, prepared as `AnnotationBasedKotlinTagResolver`, that
neither the Kotlin extension nor the Spring Boot starter registers, because tags are stored with the events; this
repository registers it itself, in place of `KotlinTagResolver`, which then goes as a whole. The idempotency tag (D-10)
is not part of the workaround: `IdempotencyTagResolver` decorates whichever resolver is registered and stays as it is.
The release notes or the resolver in the release show it. The issue and the pull request are in the milestone Release
5.6.0 (due 2027-04-15).

## How to verify removal

With the new release, let `KotlinTagResolverTest` and `EventTagsTest` create the upstream resolver instead of
`KotlinTagResolver`, and run them. The tests of the TypeID tags pass with the upstream resolver, and both null tests
must pass as well: the upstream resolver yields no tag for a tagged property whose value is null and for a nullable
value-class property that holds null. A release whose resolver throws or emits a tag for either null case does not meet
the removal criteria yet. The tests of a tagged collection must pass too. The test
`Axon's own resolver tags the raw UUID...` is no signal, because `AnnotationBasedTagResolver` itself keeps its tags
(section Contract); it keeps passing and then shows why the upstream resolver is registered. Then register the upstream
resolver in `CommandServiceConfigurationEnhancer`, delete `KotlinTagResolver`, both markers and the class pattern in
`CoverageTiers`, and run `mise x -- ./gradlew :command-service:integrationTest`: the capture and conflict tests still
see their events through criteria built from the TypeIDs.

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

The search ran again on 2026-12-08, right before the work on the pull request that replaces #5374, with GET requests
and read-only GraphQL queries only. `gh pr list` listed the 32 open pull requests of `AxonIQ/AxonFramework`, drafts
included, with their changed files: only #5374 and the maintainer draft #4995 touch `AnnotationBasedTagResolver`,
`TagResolver`, `EventTag` or `extensions/kotlin/`. #4995 fixes a `NullPointerException` in
`KotlinReflectPropertyAccessStrategy`, a file the new pull request does not touch, and neither adds a Kotlin tag
resolver. `gh search prs` and `gh search issues` in all states for `AnnotationBasedTagResolver`, `TagResolver`,
`EventTag`, "value class", "Kotlin tag" and `AnnotationBasedKotlinTagResolver` found, besides #5328 and #5374:

- merged or closed pull requests that built or changed the annotation-based tag resolver, none of them for Kotlin:
  #3228, #3249, #3277, #3634, #3910, #4770 and its port #4773, and #5172 (meta-annotations);
- merged pull requests on event handling, entities, migration and documentation that mention `EventTag` or
  `TagResolver`: #3216, #3314, #3369, #3497, #3525, #3526, #3806, #3974, #4064, #4131, #4538, #4549, #4709, #4998,
  #5021, #5032, #5057, #5315 and #5316;
- dependency bump pull requests: #3133, #3368, #3770, #3976, #3977, #4056, #4428, #4523, #4641, #4651, #5293 and #5378;
- the open pull request #4334, test isolation based on event tags;
- closed issues on the tag resolver, meta-annotations, documentation and event storage, and older unrelated ones: #306,
  #2017, #3253, #3276, #3297, #3879, #3907, #4050, #4059, #4109, #4111, #4308, #4437, #4495, #4766, #4815, #5048 and
  #5313;
- the open issues #5372 (a tagged Java record component evaluated twice, UP-0020), #4177 (sealed event hierarchies),
  #4735 (`Tag` restrictions) and #3761 (`@TargetEntityId`, a different resolver).

None proposes a Kotlin tag resolver. GitHub Discussions are enabled, but the repository has no discussion, and the
read-only GraphQL search for `TagResolver`, `EventTag` and "value class" returned nothing. The Axoniq forum search for
`TagResolver`, `EventTag value class` and `value class tag` found only release announcements and unrelated older topics.
#5374 was an open draft at head `c3ecd4a9cb`, #4995 an open draft last updated on 2026-11-27, and #5372 open with no
linked pull request; a maintainer comment of 2026-12-07 on #5372 suggests a change of core's member discovery, which a
resolver that repeats that discovery could drift from. #5328 had no comment after the maintainer reply of 2026-12-07
10:44:37Z. Nothing stopped the work. After the work, on the same day, the GitHub API showed no update of #5328, #5374
and #5372 since the first search, `gh search prs "value class"` among open pull requests found only #5374, and
`gh search issues "TagResolver kotlin"` found nothing.

The search ran again on 2026-12-11, right before the comments on #5387 and #5392, with GET requests and read-only
GraphQL queries only (from 19:22Z on 2026-12-10 in UTC). #5387 was open and not a draft at the published head
`96d45932073b1af27d1d5b7207a0b668d72dbc24`, with the review decision `REVIEW_REQUIRED` and the last update at 14:37:42Z
on 2026-12-08; its comments, reviews and three resolved review threads were the ones recorded below, by the author and
the CodeRabbit bot only. [AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392), the author's
pull request for #5372 (UP-0020), was open and not a draft at its head `a4367c291d3230d981533c5a9b4c45c73e09ebce`, last
updated by the maintainer's triage at 08:07:57Z on 2026-12-10; its comments, reviews and one resolved review thread were
the author's and the bot's, as UP-0020 records. Reviews of both are requested from the same three maintainers. #5328 had
no comment after the maintainer reply of 10:44:37Z on 2026-12-07, and #5372 none after the maintainer comment of
11:47:11Z on 2026-12-09. `gh search prs` and `gh search issues` in all states, for items updated on or after 2026-12-09,
found #5392 and #5372 for `AnnotationBasedTagResolver` and nothing for `AnnotationBasedKotlinTagResolver`, `TagResolver`
and "value class". `gh pr list` in all states listed eleven pull requests updated since 2026-12-09, and only #5392
touches `AnnotationBasedTagResolver`, `TagResolver`, `EventTag` or `extensions/kotlin/`. GitHub Discussions are enabled,
the repository still has no discussion, and the read-only GraphQL search for `TagResolver`, `EventTag` and "value class"
returned nothing. The Axoniq forum search (`search.json`) found nothing for `TagResolver` and only release announcements
and unrelated older topics for `EventTag value class` and `value class tag`. Live upstream `main` was still
`292888621193010cf31637c2290113b4bc53f31b`, the commit of the merge check in the last subsection. Neither pull request
changed state or head, no maintainer commented, and no competing pull request appeared, so nothing changed the texts.

The search ran again on 2026-12-11, right before the answers to the third CodeRabbit review of #5387, with GET requests
and read-only GraphQL queries only (at 03:43Z in UTC). #5387 was open and not a draft at the published head
`4555efa250d4dfee8f9ffee1d29a5684ca350c5e`, with the review decision `REVIEW_REQUIRED` and the last update at 00:41:55Z.
Its comments were the CodeRabbit walkthrough 7514419646 (last updated at 00:41:55Z, by the review of the published
head) and the author's comments 7518240648 and 7605449155. Its seven reviews were the author's and the bot's, the
newest being review 6290923839 of the bot at 00:41:48Z. Its review comments were the ones recorded above, the newest
being the two inline comments of that review, 4881477583 and 4881477590, with no reply. The fork branch was still at
`4555efa250`, and the timeline of #5387 held no force-push event.
[AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392) was open and not a draft at its head
`a4367c291d3230d981533c5a9b4c45c73e09ebce`, last updated at 00:34:17Z by the author's comment 7605444880, with no
comment, review or reply after it. Only the author and the CodeRabbit bot wrote on either pull request since the
earlier searches. #5328 had no comment after the maintainer reply of 10:44:37Z on 2026-12-07, and #5372 none after the
maintainer comment of 11:47:11Z on 2026-12-09. `gh search prs` and `gh search issues` in all states, for items updated
on or after 2026-12-11, for `AnnotationBasedKotlinTagResolver`, `AnnotationBasedTagResolver`, `TagResolver`,
`AggregateBasedJpaEventStorageEngine` and "value class", found only #5387 for `AnnotationBasedKotlinTagResolver`,
`AggregateBasedJpaEventStorageEngine` and "value class", #5387 and #5392 for `AnnotationBasedTagResolver`, nothing for
`TagResolver`, and no issue for any of them. `gh pr list` in all states listed two pull requests updated since then,
#5387 and #5392, which are the only ones that touch `AnnotationBasedTagResolver`, `TagResolver`, `EventTag` or
`extensions/kotlin/`. GitHub Discussions are enabled, the repository still has no discussion, and the read-only GraphQL search for `TagResolver`, `EventTag` and
"value class" returned nothing. The Axoniq forum search (`search.json`) found nothing for `TagResolver` and only release
announcements and unrelated older topics for `EventTag value class` and `value class tag`. Live upstream `main` was
still `292888621193010cf31637c2290113b4bc53f31b`, committed at 13:15:10Z on 2026-12-10. Neither pull request changed
state or head, no maintainer commented or reviewed, the only new review is the third review of the bot, which this
answer addresses, and no competing pull request appeared, so nothing changed the texts.

The search ran again on 2026-12-11, right before the answer to the fourth CodeRabbit review of #5387, with GET requests
only (at 06:37Z in UTC). #5387 was open and not a draft at the published head
`f2ec1bb865033a791b2fac3f10dc7cbc38153a2c`, with the review decision `REVIEW_REQUIRED` and the last update at 04:26:40Z.
Since the author's two thread replies and two comments of 04:13:45Z to 04:13:50Z, only the CodeRabbit bot wrote: review
6292889598 with inline comment 4883082462 at 04:23:02Z, comment 7609757821 at 04:23:09Z, and review 6292918860 with
reply 4883107110 in thread 4881477590 at 04:26:40Z. #5392 was open and not a draft at its head
`a4367c291d3230d981533c5a9b4c45c73e09ebce`, last updated at 00:34:17Z by the author's comment 7605444880, with no
comment, review or review comment after it. #5328 had no comment after the maintainer reply of 10:44:37Z on 2026-12-07.
`gh search prs` and `gh search issues` in all states, for items updated on or after 2026-12-11, for
`AnnotationBasedKotlinTagResolver`, `AnnotationBasedTagResolver` and "value class", found only #5387 for
`AnnotationBasedKotlinTagResolver` and "value class", #5387 and #5392 for `AnnotationBasedTagResolver`, and no issue for
any of them, and `gh pr list` in all states listed only #5387 and #5392 as updated since then. Live upstream `main` was
still `292888621193010cf31637c2290113b4bc53f31b`, committed at 13:15:10Z on 2026-12-10. Neither pull request changed
state or head, no maintainer commented or reviewed, the only new reviews are the fourth review of the bot and its reply
in thread 4881477590, which this answer addresses, and no competing pull request appeared, so nothing changed the texts.
The orchestrating session had run the same search of #5387, #5392 and #5328 and the same `gh search` queries once
before, at 06:18Z, before the confirming fresh round of the subsection on the fourth review, with the same result.

On 2026-12-22, before the opt-in issue #5421 was published, the Opus fact pass searched the issues and pull requests of
AxonIQ/AxonFramework with GET requests only, for `value class` tag, `value class underlying value tag`,
`unwrap value class entity id`, `value class toString tag`, `value class criteria`, `kotlin value class`,
`inline class`, `value class id` and `RawBothSidesProbe5387Test`. It found only #5387, #5374 (closed), #5328, #4995 and
[#3761](https://github.com/AxonIQ/AxonFramework/issues/3761), an open issue since 2025-10-08 that asks for
`@TargetEntityId` to work with a Kotlin value class. That is a related but different request: #5421 asks for an opt-in
that tags such a value class by its underlying value and loads entities by it. The reply on #5387 answers in the existing
review thread, so no search ran for it.

On 2026-12-23 at 11:28Z, before the reply to the question on #5421 was drafted, the search ran again with GET requests
only. The REST issue search of AxonIQ/AxonFramework for items updated since 2026-12-22, once for issues and once for pull
requests, with `AnnotationBasedKotlinTagResolver`, `"value class" tag`, `"value class" underlying`,
`unwrap value class id` and `AnnotationBasedEventCriteriaResolver`, found #5421, #5387, #5392 and #5411 (closed, an
`@CreateIfMissing` annotation of MateuszNaKodach that touches no tagging). The files of the six pull requests updated
since 2026-12-22 change no tag or criteria resolver beyond #5387 and #5392. The Axoniq forum search for `value class tag`
found only topic 6865 of UP-0032 among recent topics, with `DCB tags` as a control that returned results. The search
page of the repository's discussions returned no discussion links for `value class tag` nor for the control `event tag`,
so it shows nothing either way. No competing report or change was found.

Before the rework was published, the search ran on 2026-12-28 at 17:00Z and on 2026-12-29 at 00:36Z, with
`gh search issues --include-prs` in AxonIQ/AxonFramework for `value class tag`, `AnnotationBasedTagResolver`,
`inline class EventTag`, `KotlinTagResolver`, `EventTag Kotlin` and `TagResolver protected`, and over the files of the
open pull requests. The only other open pull request that touched a tag resolver was #5437 of
[UP-0032](0032-tag-resolver-contract.md). No competing report or change was found.

No search was recorded before the reply of 2026-12-29 on `box-impl`. It answers in the existing review thread. Nor was
one recorded before the push of 23:50Z on that day, which takes in #5439 and changes one sentence of the body.

Before the answers of 2026-12-31 the search ran at 12:27Z on that day, with the GitHub search API over the items of
AxonIQ/AxonFramework created after 2026-12-20, for `kotlin value class tag`, `KotlinTagResolver`,
`AnnotationBasedTagResolver` and `readValue tag`, and over the files of the open pull requests. The open
[#5422](https://github.com/AxonIQ/AxonFramework/pull/5422) of MateuszNaKodach also touches the Kotlin extension, but
only its tests for `@InjectEntity`. No competing report or change was found.

## Contract

The contract of the fix in AxonIQ/AxonFramework#5387 at the published head `b87991de24`. Core is
`AnnotationBasedTagResolver`, which the opt-in `AnnotationBasedKotlinTagResolver` of the Kotlin extension extends.
Below, a value class is one with `@JvmInline`. Kotlin 2.5 also has experimental full value classes without it. Kotlin
does not inline them, so core already tags them right.

- Core itself gets two `protected` methods: `valueReaderOf` returns the function that reads the value of a tagged
  member, and `defaultKeyOf` returns its default key. They do what core did before, so its tags stay the same.
- Differences from core, which come from overriding these two methods:
  - the value: a property of a value class type, or a function that returns one, is tagged with the `toString()` of the
    value class instead of its unboxed value. A value class that only wraps an `Iterable`, a `Map`, an array or an
    `Optional` gives one tag;
  - the default key: a getter or function whose name Kotlin mangles gets the key without the `-<hash>`. The `$<module>`
    part of an `internal` member stays, as core keeps it for other getters.
- Boundary rule, from the guide at `b87991de24`: "Everything else is tagged as `AnnotationBasedTagResolver` tags it."
- Rejections, where core would tag the unboxed value without an error:
  - a value class without the method `box-impl` that the compiler generates, with a message that names the member and
    the value class;
  - the `@JvmStatic` getter of a value class type in an event that is an `object`. The function `javaGetter` of
    kotlin-reflect 2.5.0 throws an `ArrayIndexOutOfBoundsException` for it, the open defect
    [KT-92977](https://youtrack.jetbrains.com/issue/KT-92977). The case is rare and fails loudly, while skipping it
    would store the event with a wrong tag, so it is left.
- Known limit outside the fix: an event that is itself a value class with a tagged computed property still fails in
  core, which rejects the method with a parameter that Kotlin makes of it.
- Known limits outside the contract: an inlined class that Kotlin 1.4.10 compiled, and one whose `@JvmInline` was
  stripped from the binary. Without the annotation the resolver leaves both to core, which tags the unboxed value.
- Changes of the contract:
  - `widens the contract`: `3b2ab8b047` supports members of a companion object, which the author confirmed on
    2026-12-11. The maintainers decided on 2026-12-17 and 2026-12-21 that static and companion members stay
    ([UP-0032](0032-tag-resolver-contract.md)).
  - `widens the contract`: with the move to the hook, which the author decided on 2026-12-18, core alone decides which
    members are tagged. An enum entry and the getter that `@JvmExposeBoxed` adds, which the resolver rejected before,
    are tagged now. The getter gives the same tag as the getter of the property.
  - `widens the contract`: `c74a511d22`, which the author approved on 2026-12-29, leaves a full value class to core. The
    resolver rejected one before, because it has no `box-impl`.
  - `b87991de24`, which the author approved on 2026-12-31, replaces the hook `readValue` with `valueReaderOf`. It widens
    nothing, and the tags stay the same except for a wrong one that it fixes (run 32 below).
- Open questions to the maintainers: none on the intent of a core behaviour. MateuszNaKodach is asked whether the new
  hook still looks good (section on the review of 2026-12-31).

## Local CodeRabbit review

`AxonIQ/AxonFramework` runs the CodeRabbit bot on every pull request and has no `.coderabbit.yaml`, so ADR-0013 asks for
a local review of the pull request for #5328 that replaces #5374. Every run used the binary that
`MISE_ENV=upstream mise which coderabbit` resolved, inside the worktree of the branch
`enhancement/5328/kotlin-tag-resolver` in the upstream clone, with `review --committed --base-commit <sha> --plain`,
and `--fresh` on run 1; the raw output is kept outside the repository with the other evidence of the preparation. The
mode line of every run reported a public open-source repository with the free OSS limits, so the mode was OSS.

CLI version: `coderabbit --version` printed 0.9.7, the pin of `mise.upstream.toml`, right before each of the first 24
runs. After each of them the binary had replaced itself with a newer release (0.9.8, and 0.9.9 after runs 16 to 21),
without `coderabbit update` being run; the pin was restored with
`MISE_ENV=upstream mise install --force http:coderabbit` and `--version` printed 0.9.7 again before the next run. Runs 1
to 25 reviewed `AxonIQ/AxonFramework` from the base `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, which stayed upstream
`main` until the work was handed off; runs 16 to 21 kept it, as their entries say. Accepted fixes were folded into the
commit that introduced the code.

- Run 1, 2026-12-08: CLI 0.9.7, head `a9031a8e3d`, mode OSS. 1 major and 3 minor findings.
  - Major, the documentation page of the resolver: an explicit key does not keep the stored events selectable, because
    they keep the mangled key. Fixed: the page and the pull request body say that criteria for the events stored before
    the switch need the old key with the old value, and the advice to add an explicit key is gone.
  - Minor, the resolver: a value class that implements `Iterable` is expanded into its items rather than tagged with
    its `toString()`. Answered: Kotlin sees the boxed value as an `Iterable`, and `AnnotationBasedTagResolver` expands
    every `Iterable` value, so the rule stays the same as in core; a test pins the expansion.
  - Minor, the resolver: a getter marked `@JvmSynthetic` was skipped as synthetic and tagged with the underlying value.
    Fixed: only synthetic bridges are skipped, with a test that fails on the old guard.
  - Minor, the resolver: `filterNotNull()` copied the items before building tags, so an iterator that reuses its item
    object gave other tags than core. Fixed: tags are built while iterating, as core's streams do, with a test that
    fails on the old code.
- Run 2, 2026-12-08: CLI 0.9.7, head `6e849a69ab`, mode OSS. 1 major finding: a value class that implements `Iterable`
  is expanded, while the texts promise its `toString()`. Fixed in the texts: the expansion stays, as answered in run 1,
  and the KDoc, the documentation page and the pull request body say that a value class that is an `Iterable` or a
  `Map` is expanded into its items, as `AnnotationBasedTagResolver` expands any such value.
- Run 3, 2026-12-08: CLI 0.9.7, head `35ffed9782`, mode OSS. 1 major and 2 minor findings.
  - Major, the test class: `EventTestUtils` and `UnitOfWorkTestUtils` are not on the test classpath. Answered: the
    module's `pom.xml` declares the `axon-messaging` test jar in test scope, and the module compiles and its tests pass
    in `verify`.
  - Minor, the resolver: the static backing field of a companion object property was not matched to its property.
    Fixed with a test at the time; the narrowed contract of 2026-12-08 later rejects such a member instead.
  - Minor, the test class: the delegate test did not show that resolving leaves the `Lazy` uninitialised. Fixed: the
    test counts initialisations and asserts none.
- Run 4, 2026-12-08: CLI 0.9.7, head `a8b31a5e74`, mode OSS. "No new findings", with the three findings of run 3
  listed as previous ones.
- Run 5, 2026-12-08: CLI 0.9.7, head `d4de76b7a3`, mode OSS. 1 minor finding: the class KDoc of the test named only the
  changed value, not the changed key of a getter tagged without a key. Fixed: the KDoc says that such a getter gets the
  property name as its key instead of its mangled JVM name.
- Run 6, 2026-12-08: CLI 0.9.7, head `5f5a7e1855`, mode OSS. 1 minor finding: an `allMatch` on the keys of the default
  resolver passed when it gave no tag. Fixed: the test asserts the size first.
- Run 7, 2026-12-08: CLI 0.9.7, head `ffe4dde551`, mode OSS. "No new findings", with the finding of run 6 listed as
  previous.
- Run 8, 2026-12-08: CLI 0.9.7, head `f4b8fbd5f7`, the consolidated tests and shortened texts, mode OSS. "No new
  findings", with the finding of run 6 listed as previous.
- Run 9, 2026-12-08: CLI 0.9.7, head `d8f2e34638`, the narrowed contract, mode OSS. 1 minor finding: a
  `@delegate:EventTag` field of a delegated property whose value class wraps `Lazy` itself, such as
  `value class LazyId(val raw: Lazy<String>)`, has the JVM type of the `box-impl` parameter, so the delegate is boxed
  into the value class. Declined: a value class over `Lazy` as the type of a delegated property is outside the typical
  cases that the author chose to support on 2026-12-08, and a name check for delegate fields would bring back the
  special handling just removed. The decline was reversed on 2026-12-08 by an author decision after the public review
  of #5387 raised the same finding: it was a mistake, and the fix is `60e101aafd`, see the subsection
  `CodeRabbit review of AxonIQ/AxonFramework#5387 (2026-12-08)` at the end of the record.
- Run 10, 2026-12-08: CLI 0.9.7, head `c016c96528`, mode OSS. 1 major finding, the finding of run 9 again. Declined
  for the reason given under run 9.
- Run 11, 2026-12-08: CLI 0.9.7, head `b678de6c515144acc40bf28b640c2e4ce155c6b5`, the final head, mode OSS. 1 minor
  finding, the finding of runs 9 and 10 again. Declined for the reason given under run 9. No other finding is open.
- Run 12, 2026-12-08: CLI 0.9.7, head `09927fcc4d`, the delegate fix and the first wording of the documentation
  sentence of the response to the public review of #5387, base `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, mode OSS.
  "No new findings", with 1 previous finding.
- Run 13, 2026-12-08: CLI 0.9.7, head `5fa2ed7dfd`, after the `$$` fold of the new constant, the same base, mode OSS.
  "No new findings", with 1 previous finding.
- Run 14, 2026-12-08: CLI 0.9.7, head `473907d870`, the documentation sentence reworded after independent review round
  1, the same base, mode OSS. "No new findings", with 1 previous finding. The final head
  `71c3dacef6473058c8f99447c386c992033e748c` differs from it only by one word in the documentation sentence and the
  commit message ("first tagged event"); no further run was made, because the change touches no code.
- Run 15, 2026-12-08: CLI 0.9.7, head `96d4593207`, the removal of the conflict-guard sentence of the response to the
  second public review of #5387, base `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, mode OSS. "No new findings", with 1
  previous finding. The head did not change after the run, so the final head is a reviewed head.
- Run 16, 2026-12-10: CLI 0.9.7, head `53f80627afca8ccf15df3ca6e5302af2050e3426`, the six fixes of the independent
  review of #5387 on its own merits (the last subsection of the record), base
  `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, mode OSS. "No new findings", with 1 previous finding, the delegate finding
  of runs 9 to 11, fixed by `60e101aafd`. Upstream `main` had moved to `292888621193010cf31637c2290113b4bc53f31b`, which
  changes no file of the pull request and none of the core files it builds on, so the base stayed. After the run the
  binary had replaced itself with 0.9.9; the forced install restored 0.9.7.
- Run 17, 2026-12-10: CLI 0.9.7, head `1cde80d10b90a918291d4d022682945bac49dd52`, after the fixes of the Codex review of
  the patch and the traversal fix of F-01, the same base, mode OSS. "No new findings", with the same previous finding.
  The binary again replaced itself with 0.9.9, and the forced install restored 0.9.7. Rewording two commit messages
  later gave the final head `4555efa250d4dfee8f9ffee1d29a5684ca350c5e` with the same tree, so the final head is a
  reviewed tree.
- Run 18, 2026-12-11: CLI 0.9.7, head `b8165a0241`, the three fixes for the third public review of #5387 (the
  subsection of the same name at the end of the record), base `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, mode OSS. No
  verified finding; one unverified finding about the guard for a tagged method with parameters: does it reject a
  computed tagged property of a payload that is itself a value class? A probe of both resolvers confirmed it, and core
  behaves the same (both throw a `TagResolutionException` for the static method that Kotlin compiles the property to),
  so it is no regression, but the guide and the class KDoc had claimed support for the properties and functions of any
  Kotlin class. Resolved in the fourth commit of the third-review subsection, by narrowing the contract on the author's
  decision of 2026-12-11, not by new behavior.
- Run 19, 2026-12-11: CLI 0.9.7, head `f7814d5629`, the same base, mode OSS. No verified finding; one unverified
  finding: do the Kotlin test sources and the two Java fixtures, which reference each other, compile in the module?
  Refuted by the build, in which `kotlin:test-compile` runs before `compiler:testCompile`, and by the 41 tests that use
  the fixtures and pass on JDK 21 and 25. No change.
- Run 20, 2026-12-11: CLI 0.9.7, head `5af9324214`, the same base, mode OSS. A first attempt on `d986dc1b40` ended with
  "Connection failed: WebSocket closed" and reviewed nothing. No verified finding; one unverified finding about the
  boxed getter that `-Xjvm-expose-boxed` adds to a tagged value class property: does it make the resolver throw? A
  probe through `@JvmExposeBoxed` confirmed that the resolver rejects it as another member, with no silent wrong tag,
  while core tags the property twice, a gray zone of core. The author chose on 2026-12-11 to document it instead of
  supporting it; the guide, the class KDoc and the commit message name the boxed getter, and so does the pull
  request body.
- Run 21, 2026-12-11: CLI 0.9.7, head `f2ec1bb865`, the final head, the same base, mode OSS. "No new findings", with
  the boxed getter of run 20 listed as a previous finding, now documented. After runs 18 to 21 the binary had again
  replaced itself with 0.9.9, and the forced install restored 0.9.7. The head did not change after the run, so the
  final head is a reviewed head.
- Run 22, 2026-12-11: CLI 0.9.7, head `dbaee55391`, the first version of the commit for the fourth public review of
  #5387 (the subsection of the same name at the end of the record), base `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`,
  mode OSS. "No new findings", with 1 previous finding listed, from the earlier runs. After the run the binary had
  replaced itself with 0.9.9, and the forced install restored 0.9.7.
- Run 23, 2026-12-11: CLI 0.9.7, head `b3623817ba6a4030516fd44d39cd169d182ebafd`, after the fold of the first fresh
  round and the Codex review, the same base, mode OSS. "No new findings", with the same previous finding. The pin was
  restored to 0.9.7 after the run.
- Run 24, 2026-12-11: CLI 0.9.7, head `8619ea95a4d31f8050b4f95d6c32d281b8a5bc23`, the final head, after the fold of
  the confirming fresh round, the same base, mode OSS. "No new findings", with the same previous finding. The pin was
  restored to 0.9.7 after the run. The head did not change after the run, so the final head is a reviewed head.
- Run 25, 2026-12-18: CLI 0.9.9, head `d532230b8c`, the answer to the review of 2026-12-17, base `a43b1e85c1`, mode OSS.
  No verified findings and two unverified ones, both refuted: the `$$"$delegate"` literal needs Kotlin 2.2 (the module
  builds with Kotlin 2.5.0), and the top-level names of `TagResolverExamples.kt` might clash with other examples of the
  package (the samples module compiled after the change). The CLI replaced itself with 1.0.0 during the run and was
  restored to 0.9.9.
- Run 26, 2026-12-28: CLI 1.20261221.1, head `c1e53c3fac`, a local version of the rework, base
  `cb1a4df1a13322c344cf83d85ef50cc1c6feae0f`, mode OSS. One finding, inside the contract: the default key was wrong for
  a property whose name repeats the text of the hash. Fixed in `50420a8bbf`, with a test.
- Run 27, 2026-12-28: the same CLI, base and mode, head `50420a8bbf`. No verified finding and one unverified one, inside
  the contract: the `@JvmStatic` getter in an `object`. It is true and stays, as a rejection that the section Contract
  names. The author accepted it on 2026-12-29, with the approval of the push. No text of the pull request names the
  case.
- Run 28, 2026-12-29: the same CLI, base and mode, head `77ced6d40f`, a local version of `c74a511d22`. No verified
  finding and one unverified one, which is not about the contract: the tests might not compile without
  `-Xfull-value-classes`. Refuted: the `pom.xml` of the module sets the option, and the tests compile.
- Run 29, 2026-12-29: the same CLI and mode, base `04b3deade845da077c82f90db3c02c6f1216dd80`, head `1d8dcdf798`, a local
  version of the merge `bd0fd6774c`. No verified finding and one unverified one, the one of run 27.
- Run 30, 2026-12-29: the same CLI, base and mode, head `a1cde6a799`, a local version of `88e376f211`. One major
  finding, inside the contract: the one of run 27 again, now with the defect of kotlin-reflect as its cause. It stays,
  as the section Contract says.
- Run 31, 2026-12-31: the same CLI and mode, base `d94d8f7273165025eae84f7ac308baa6ec1f74b7`, head `5516a7cbc6`, a local
  version of `b87991de24`. No verified finding and two unverified ones, both inside the contract: the one of run 27,
  which stays, and whether a test with a type parameter bounded by a value class passes. It passes.
- Run 32, 2026-12-31: the same CLI, base and mode, head `51d60b9ef9`, a local version of `b87991de24`. Two
  findings, both inside the contract. The minor one: the resolver could take the getter of a property for that of a
  companion object property with the same JVM name, and then gave the event a wrong tag. The published `88e376f211` had
  the defect too. Fixed in `b87991de24`, with a test. The unverified one is that of run 27 again, which stays.
- Run 33, 2026-12-31: the same CLI, base and mode, head `3bb81863ae`, a local version of `b87991de24`. "No new
  findings", with 2 previous findings listed.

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

### Maintainer reply of 2026-12-07 and the Kotlin tag resolver

The maintainer answered the proposal of 2026-12-05 twice on 2026-12-07. At 08:57:42Z
([comment](https://github.com/AxonIQ/AxonFramework/issues/5328#issuecomment-7476920251)) the maintainer wrote that the
author could give it a try, but "my first gut feel is 'I don't like it.'"; a drafted pull request "would make validation
from our side easier", with no promise that it would be signed off entirely. At 10:44:37Z
([comment](https://github.com/AxonIQ/AxonFramework/issues/5328#issuecomment-7479518975)), after a quick look, the
maintainer was leaning towards a Kotlin-specific `TagResolver` instead: #5374 "provides too many breaking behavior
changes" for the users of `AnnotationBasedTagResolver`, and "a `AnnotationBasedKotlinTagResolver`, or something akin,
which also does `value` classes seems safest to me", because it "keeps the concern nicely contained in the Kotlin module
as well".

Per the ADR-0013 amendment of 2026-12-08 ("Answer to an approach suggestion"), the answer is the prepared pull request,
opened only after the author's approval, and no interim comment was posted on #5328. Author decision of 2026-12-08:
implement option A, an opt-in `AnnotationBasedKotlinTagResolver` in the Kotlin extension with no change in core, and
describe option B, a protected value-reading hook in `AnnotationBasedTagResolver`, in the pull request body as an
alternative the maintainers may prefer.

Preparation on 2026-12-08, base and branch: the branch `enhancement/5328/kotlin-tag-resolver` was created in a new
worktree of the clone of the author's fork, on upstream `main` at `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, next to a
detached worktree at the same commit for the probe and the base runs.

Shared code, read at the base before the design: `AnnotationBasedTagResolver` is public and not final, but every helper
is private, and so are the constructors of its nested `TagResolutionException`, so no other class can throw it. It
finds tagged members through `ReflectionUtils.fieldsOf`, then `ReflectionUtils.methodsOf` (bridge methods included) and
`AnnotationUtils.findAllAnnotationAttributes`, validates tagged methods on every resolution without caching an invalid
type, reads values through `ReflectionUtils.getMemberValue`, gives no tag for `null`, one tag per non-null item of an
`Iterable` or value of a `Map`, and otherwise one tag with `toString()`; a method name loses a `get` prefix followed by
an upper-case letter. `EventSourcingConfigurationDefaults` registers it with `registerIfNotPresent`, and
`EventSourcingConfigurer.registerTagResolver` or, in Spring Boot, a `TagResolver` bean replaces it, as
`EventSourcingConfigurationDefaultsAutoconfigTest` shows. `EventCriteria.either` exists, so criteria can match the old
and the new tag value during a migration. The Kotlin module already has `kotlin-reflect` and `isKotlinClass()`. The
maintainer's comment on #5372 means core's member discovery may change soon, a drift risk for a resolver that repeats
it.

Probe, a throwaway test on JDK 21 against the base, deleted afterwards: `@get:EventTag` on a value-class property lands
on a getter with a mangled name, such as `getCourseId-NifrUCI()` returning the `UUID`, so without a key core derives the
key `courseId-NifrUCI` and tags the raw value. `kotlin-reflect` maps every non-synthetic tagged member to its property
by identity, the mangled getter included. A value-class property that overrides a property of a generic interface gives
a mangled getter and a synthetic bridge `getId(): Object`, both annotated, and the bridge already returns the boxed
value. The `box-impl` method of every value class takes the innermost JVM type, also for a value class over another
value class, and a nullable value class over a primitive is held boxed on the JVM. So the resolver keys such a getter by
its property name and boxes its value.

Tracer, red then green: the first test of the new test class registers the resolver through
`EventSourcingConfigurer.registerTagResolver` and sources an event by the `toString()` of its value-class identifier.
Against a resolver that only delegated to `AnnotationBasedTagResolver` it failed, sourcing no event where one was
expected; after the value-class reader of a field was implemented it passed.

Final design: the resolver finds tagged members with core's helpers in core's order and maps each once per
payload type, in a `ClassValue`, to its Kotlin property through `kotlin-reflect`; per event it reads members through
Java reflection. A value-class property is boxed through `box-impl` when the JVM type of its member equals the parameter
type of `box-impl`, which covers a value class held boxed and the delegate field without separate checks, and a mangled
getter is keyed by the property name. It supports tags on the properties and functions that a payload class, its
superclasses and its interfaces declare; bridge methods are skipped, because each forwards to a method that is found as
well; any other tagged member of a Kotlin class, such as a companion object property, is rejected. One new exception
type, `KotlinTagResolutionException` with an `internal` constructor, reports the rejected member and member failures,
because core's `TagResolutionException` cannot be created outside core. A payload type without a value-class property,
or with an invalid tagged method, is resolved by core as a whole, so its tags and failures stay identical. The resolver
is never registered automatically, because tags are stored with the events, and the documentation explains
registration and migration. The design started wider and was narrowed by author decisions of 2026-12-08, recorded with
the reviews below: consolidated table-driven tests and shorter texts to keep the pull request reviewable, a contract of
typical cases that rejects unsupported members instead of handling exotic ones, every bridge skipped, one
`KotlinTagResolutionException` instead of two JDK exception types, a rejection message that states the contract, and a
`null` in the JVM member giving no tag, as with the default resolver.

Verification on the final head `b678de6c51`, upstream `main` at the base:
`./mvnw -B -V -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify`
passed on Temurin 21 with 8146 tests, 0 failures, 0 errors, 682 skipped and no `checkstyle` violation in 13 modules; the
new test class passed on Temurin 25 with 36 tests; each of the two commits builds on its own with `-DskipTests`. A
coverage run of the test class, which upstream CI does not measure for `axon-kotlin`, covers 84 of 84 lines and 94 of 95
branches of the resolver; the missed branch is a tagged method of a Kotlin class that is neither a getter nor a declared
function.

Code style and Qodana: the IntelliJ formatter with `axon_code_style.xml` reformats no added Java or XML line; it
reports the unchanged line 18 of the module's `pom.xml`, as on the base. Qodana JVM Community 2026.3 ran in diff mode
from the base. The `qodana.recommended` profile disables its inspections for test sources, as a planted unused function
showed, so by author decision of 2026-12-08 the gate ran with the IntelliJ project profile that AxonFramework commits,
which reported the same planted function in a Kotlin test and a Java fixture. Its findings in new code were fixed
without suppression, except the kinds that come from fixtures read only through reflection (`UnusedSymbol`, `unused`,
`SameReturnValue`, `FieldCanBeLocal`, `EmptyMethod`) and two unused sample values of the documentation, which a module
without Kotlin analyses; AxonFramework's own `AnnotationBasedTagResolverTest` has the same kinds. Author decision of
2026-12-08: accept these with this explanation instead of the planned zero; on the final head they are the only 58
problems, with no suppression and no baseline.

Review round 1, a fresh agent given only the review brief: 2 major, 6 minor and 6 nit findings. A nullable value-class
property tagged through `@get:EventTag` without a key kept the mangled key, and the test of the per-event read did not
catch `kotlin-reflect` use; both were fixed, and the claim was narrowed to what the test shows. The minor findings were
fixed, among them a raw exception for a delegated value-class property, overstated failure texts, the given, when and
then structure of the tests, the standard library value classes `UInt` and `Duration` in the migration note, and gaps in
the value-class tests. A `null` event failing with another message was kept, because `TagResolver` is `@NullMarked` and
Kotlin's own parameter check throws first; later reviews raised it again and got the same answer.

Review round 2, a fresh agent: no major, 5 minor and 9 nit findings, so the rounds ended. Fixed: a delegated property of
a generic value class boxed around its delegate, a nested value class losing its outer class, a value-class failure
dropped when the read through core failed as well, and imprecise texts; option B gained the shape of the hook and its
costs. Kept: no test seam in production code for the per-type cache. Mutation checks showed that the tests of the
delegate, the nested value class and the dropped failure each fail without their fix.

Control review, a fresh agent on `fe62f7fbf8`: 1 major, 6 minor and 7 nit findings. The major: a class implementing an
interface with a tagged default getter got an extra tag with the mangled key, from the bridge that `kotlinc` adds.
Author decision of 2026-12-08: fix the major and every minor with mutation-checked tests, strengthen the Qodana gate as
above, and run a new control review, stopping to ask whether to consult the maintainers if it found another major of
the same root. The second control review, on `4b5d96d4f7`, found 1 major, 3 minor and 6 nits: in a module that does
not open its package, a raw `InaccessibleObjectException` escaped where core wraps it. It had the same root as the
first: option A repeats the member handling of core outside core, and each round finds another difference. The work
stopped and the author decided on 2026-12-08 to fix the findings and propose option A as planned, with option B in the
pull request, so that the maintainers decide in its review.

Sync after the second control review: `git fetch upstream main` returned the base again, so no rebase and no rerun were
needed.

Local CodeRabbit review: eleven runs on 2026-12-08, from `a9031a8e3d` to the final head, each preceded by a version
check against the pin; every finding was fixed or answered, see the section `Local CodeRabbit review` above.

Final review, a fresh agent with the brief on `a8b31a5e74`: no major, 3 minor and 5 nit findings; it reproduced the
verification list of the body and found the texts self-contained and their claims backed by the code. Fixed: the
description of failures in boxing or expanding a value class, and type arguments bound only one level deep. A recheck by
a fresh agent of the changes after the final review found 2 major findings. The first was the fourth layer of one rule
added in round 1, that a `null` in the JVM member of a non-null value-class property stands for a value of a value class
over a nullable type. Author decision of 2026-12-08: drop that rule, so such a `null` gives no tag, as with the default
resolver. The second, a wrong sentence about which failures are thrown as they are, was fixed in the texts.

Size of the pull request, author decision of 2026-12-08: keep it within what a maintainer can review. The test class
became table-driven, from 1076 to 744 lines with every case and the same coverage, and the KDoc, the commit message and
the body became shorter, the body from about 1140 to about 440 words. A recheck of the consolidation found no major
finding and confirmed that every former test maps to a new one or a case of a table.

Narrowed contract, author decision of 2026-12-08: remove the exotic cases from the main code, fix the supported typical
cases in the contract and reject the rest. Gone are the second read through core to obtain its exception on a failure,
the fallback around `kotlin-reflect`, the lookup of companion object properties, the mapping of the interface default
getter bridge and the name check of delegate fields; the main code went from 329 to 254 lines. A further author decision
made the rejection message state the contract instead of listing cases. A review of the narrowed resolver by a fresh
agent found 1 major: `kotlinc` adds a bridge carrying the annotations of an interface member with a default body to
every implementing class, and the narrowed rule rejected it, so payloads that core tags correctly failed. Fixed by
skipping every bridge, which also removed the clause for synthetic bridges. Asked why the resolver throws
`IllegalArgumentException` and `IllegalStateException` while core throws one type, the author decided on one public
`KotlinTagResolutionException` for both, with a non-private constructor of `TagResolutionException` named in the body
as an alternative in core. A recheck of these changes by a fresh agent found no major; its minor findings on the
message wording, the `internal` constructor and the texts were fixed, and tests that pinned dropped behaviour were
removed, leaving 36.

After the work the search ran again (Prior reports) and found nothing new. The main working tree of the clone, the
#5374 branch `enhancement/5328/event-tag-property-access` at `c3ecd4a9cb` and the six other worktrees of the clone kept
the refs recorded before the work, and the branch changes 12 files, none outside `extensions/kotlin/` and `docs/`.

### Pull request draft for AxonIQ/AxonFramework#5328 (2026-12-08)

Target: a pull request to `main` of `AxonIQ/AxonFramework` from the branch `enhancement/5328/kotlin-tag-resolver` of the
author's fork, which is not pushed yet. The branch holds two commits on upstream `main` at
`a43b1e85c1fc4683f4e9bf6423160c5e3d231847`: `df90274298354bb2fbbde4cc96971f6dc9186fb3` "[#5328] Add
AnnotationBasedKotlinTagResolver for Kotlin value class tags" and the head `b678de6c515144acc40bf28b640c2e4ce155c6b5`
"[#5328] Document the AnnotationBasedKotlinTagResolver". It replaces #5374, which is closed with the note below only
after the new pull request exists.

Publication note: GitHub renders every single newline in a pull request description as a line break, so each prose
paragraph and each list item is posted as one line. The draft below already holds each of them on one line and is
posted as it stands; the footer stays its own paragraph. In the note that closes #5374, the placeholder `#<new PR>` is
replaced by the number of the new pull request when it is posted.

Title: Add an opt-in AnnotationBasedKotlinTagResolver for Kotlin value class tags

<!-- prettier-ignore -->
````markdown
Resolves #5328

Kotlin applications often tag events with value class identifiers, such as `@JvmInline value class CourseId(val uuid: UUID)` with a `toString()` of `course-<uuid>`. `AnnotationBasedTagResolver` reads the JVM member, which holds the underlying `UUID`, so the event is tagged `course=<uuid>`, and criteria built from the identifier, `Tag.of("course", courseId.toString())`, silently select nothing.

As suggested in #5328, this pull request adds an opt-in `AnnotationBasedKotlinTagResolver` to the Kotlin extension and changes nothing in core:

- A value class property is tagged with the `toString()` of the value class. A getter tagged through `@get:EventTag` without a key, whose JVM name is mangled (`getCourseId-<hash>`), is keyed by the property name.
- Every other supported member is tagged as by `AnnotationBasedTagResolver`, tagged functions and `@delegate:` tags included, and so are Java payloads, `null` values and the expansion of `Iterable` and `Map` values. A payload type without a value class property is resolved by core as a whole.
- It supports tags on the properties and functions that a payload class and its supertypes declare. Any other tagged member of a Kotlin class, such as a property of a companion object, is rejected with a new `KotlinTagResolutionException`, which also reports a failure in reading a member of a payload that it resolves itself. `TagResolutionException` cannot be used, because its constructors are private.
- Tagged members are found as core finds them, bridge methods aside, and mapped to Kotlin properties through kotlin-reflect once per payload type. Per event, they are read through Java reflection, and a value is boxed through the `box-impl` method of its value class.
- It is never registered automatically, because tags are stored with the events. The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys, for a mangled getter), so register it before the first event is stored, or build criteria that match both, for example with `EventCriteria.either`.

This replaces the draft #5374, which changed `AnnotationBasedTagResolver` itself.

**Alternatives in core.** A small `protected` hook in `AnnotationBasedTagResolver`, asking how the value of a tagged member is read and what its default key is, would let the Kotlin resolver override only that hook instead of repeating the discovery of tagged members, the key defaults and the expansion, so the two resolvers could not drift apart. Independently, a non-private constructor of `TagResolutionException` would let the Kotlin resolver throw it, making `KotlinTagResolutionException` unnecessary. I kept this pull request to the Kotlin module, as suggested in #5328, and can switch to either if you prefer.

Verification:

- `AnnotationBasedKotlinTagResolverTest` (36 tests, mostly table-driven): the same tags as `AnnotationBasedTagResolver` for everything but value class properties, the value class cases, the rejected member, the failures, and an end-to-end run through `EventSourcingConfigurer.registerTagResolver`.
- The Kotlin module gets the `axon-messaging` test jar, in test scope, for `EventTestUtils` and `UnitOfWorkTestUtils`.
- `./mvnw -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify` on JDK 21, and the new test class on JDK 25.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Note closing #5374 (posted only after the new pull request exists):

```markdown
Closing in favour of #<new PR>, which follows the direction from #5328: a Kotlin-specific tag resolver in the Kotlin extension, with no change to `AnnotationBasedTagResolver`.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Publication on 2026-12-08, after the author approved the diff, the title, the body and the note: right before the push,
upstream `main` was still at `a43b1e85c1fc4683f4e9bf6423160c5e3d231847` and #5328 had no comment after 10:44:37Z on
2026-12-07. The branch `enhancement/5328/kotlin-tag-resolver` was pushed to the author's fork, and pull request #5387
(<https://github.com/AxonIQ/AxonFramework/pull/5387>) was opened against `main`, ready for review, at the head
`b678de6c515144acc40bf28b640c2e4ce155c6b5`; its title and body read back equal to the draft above. Then the note above,
with `#<new PR>` replaced by `#5387`, was posted on #5374
([comment](https://github.com/AxonIQ/AxonFramework/pull/5374#issuecomment-7514418050)), and #5374 was closed.

### CodeRabbit review of AxonIQ/AxonFramework#5387 (2026-12-08)

The CodeRabbit bot reviewed #5387 at 10:56:43Z on 2026-12-08, review 6239005658, state `COMMENTED`
([review](https://github.com/AxonIQ/AxonFramework/pull/5387#pullrequestreview-6239005658)). It holds one inline comment
and two architecture findings; the walkthrough comment of 10:44:35Z repeats the architecture findings and rates the
merge risk "Low".

- Inline comment 4839679181 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4839679181)),
  minor, "Functional Correctness", on lines 165 to 200 of `AnnotationBasedKotlinTagResolver.kt`, titled "A delegate
  field can be boxed as its value class". For a `@delegate:EventTag` property the resolver reads the `$delegate` field;
  when the JVM type of that field equals the underlying JVM type of the value class, the delegate is passed to
  `box-impl` and the tag is built from the wrong object. A `toString()` that reads the value can fail, and core does not
  box delegate fields. The bot suggested excluding delegate fields by the name `<property>$delegate`.
- Architecture finding 1, minor, reliability, inferred. On the create-without-load path, `DefaultEventStoreTransaction`
  builds an ORIGIN conflict check from the tags of the first tagged event. After the switch, a create for the same ID
  can pass that check when the earlier event carries only the old representation, and switching back gives the reverse
  gap. The documented `EventCriteria.either` read migration does not change this check, and an
  `AppendCriteriaInterceptor` can cover both representations.
- Architecture finding 2, minor, reliability, inferred. The rejection of unsupported Kotlin members is not confined to
  new appends. A historical event with a tagged companion-object field, which the default resolver accepted, can fail
  after the switch before its regular event handler runs, because `TracingEventTagsHandlerEnhancerDefinition` resolves
  the tags of the converted payload again. This needs an active span and event-tag enrichment on.

Author decisions of 2026-12-08: fix the inline finding with a test case that fails on the old code; add a sentence on
the conflict check to the migration part of the documentation; make no code change for the tracing finding and answer
that it follows from the narrowed contract. The response comes as new commits on the published branch, with no history
rewrite and no force-push, and nothing is pushed or posted before the author approves the diff and the replies.

Reversal of the run 9 to 11 decline: local runs 9, 10 and 11 had raised the same delegate finding, and each time it was
declined as outside the supported typical cases. That decline was a mistake. The class KDoc and the documentation page
had promised core's tags for `@delegate:` tags, and the old code broke that promise for a value class over the
delegate's own type: it silently gave a wrong tag instead of rejecting the member, which the narrowed contract does not
allow. The bot posted the same finding publicly on #5387.

Search right before the code and the texts, GET requests only: #5387 was open and ready for review at the head
`b678de6c515144acc40bf28b640c2e4ce155c6b5`, its upstream CI was green (Test and Build on JDK 21 and 25, build, CLA, the
CodeRabbit check), its only comment was the walkthrough and its only review the one above. No maintainer had commented
on #5387, and #5328 had no comment after 10:44:37Z on 2026-12-07. `gh search prs` for `TagResolver` among open pull
requests found only #4334, which is unrelated and known, and `gh search issues "value class"` updated on 2026-12-08 or
later found nothing. `git fetch upstream main` returned the base `a43b1e85c1fc4683f4e9bf6423160c5e3d231847` again, so
no rebase or merge was needed or done. Nothing stopped the work.

The fix, `60e101aafd4b16e5a1c0e13e744ab7a70212471b` "[#5328] Keep the delegate of a delegated value class property
unboxed", changes the resolver, the fixture and the delegate test. The delegate field is excluded from boxing by its
name, the property name followed by the constant `DELEGATE_FIELD_SUFFIX`, written `$$"$delegate"` next to `BOX_METHOD`,
as the bot suggested. A backing field can never have that name, and a property named `` `x$delegate` `` is compared with
`x$delegate$delegate`. Backing fields and getters keep the type comparison, so a nullable value class over a primitive
still is not boxed, and the comment above `holdsUnderlyingValue` now names the delegate field first. The case went into
the existing delegate parity test, `tagged fields are read without calling their getters or initializing their
delegates`, which compares the tags with `AnnotationBasedTagResolver` and checks that no delegate is initialized, rather
than into a new table row: a third delegated property `lazyId: LazyId by lazy { ... }`, where the fixture
`@JvmInline value class LazyId(val raw: Lazy<String>)` has a `toString()` that reads `raw.value`. The test class keeps
its 36 tests.

- Red, on the resolver of `b678de6c51`: the test failed on its parity assertion only, 36 tests with 1 failure. The
  resolver tagged `lazyId$delegate=lazy_lazy_l`: the delegate was boxed into `LazyId` and its lazy value was
  initialized.
- Green: with the fix, all 36 tests passed.
- Mutation check: with the old resolver copied over the fixed one, the new case failed again; with the fixed resolver
  restored, all 36 tests passed.

The documentation, `71c3dacef6473058c8f99447c386c992033e748c` "[#5328] Note the conflict check of a creation without
loading", attaches three short sentences by a list continuation to the second bullet of the IMPORTANT block of the
Kotlin event sourcing page, after the migration example: such criteria also guard the conflict check of a command that
sources with them; a creation command that an entity handles without loading first is checked only against the tags of
the first tagged event it appends, which have the values of the active resolver, so it misses a conflicting event
stored with the old values; and if the application has such commands, register the resolver before the first event is
stored. The `AppendCriteriaInterceptor` alternative that the bot named is left out to keep the note short. Before the
push, the two new commits were reworded and amended several times; the history up to `b678de6c51` was never rewritten.

Gates on the final head `71c3dacef6`, upstream `main` at the base:
`./mvnw -B -V -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify`
passed on Temurin 21 with 8146 tests, 0 failures, 0 errors, 682 skipped and 0 `checkstyle` violations in 13 modules;
the test class passed on Temurin 25 with 36 tests; each of the two new commits builds on its own with `-DskipTests`; the
diff from `b678de6c51` lists exactly the resolver, the test class, `tagResolverFixtures.kt` and `eventsourcing.adoc`.
The same gates had passed on every intermediate head. The IntelliJ formatter with `axon_code_style.xml` reports only the
unchanged line 18 of the module's `pom.xml`, as before. Qodana in diff mode from the base with the committed project
profile first reported one new problem in main code, `CanConvertToMultiDollarString` on the new constant; it was fixed
by writing the constant as `$$"$delegate"` and folded into the fix commit. The final Qodana run reported 59 problems,
all of the accepted kinds: `UnusedSymbol` 34, `unused` 18, `SameReturnValue` 5, `FieldCanBeLocal` 1 and `EmptyMethod` 1.
Compared with the 58 at `b678de6c51`, the only new one is `UnusedSymbol` `Property "lazyId" is never used` in the test
fixture, of the same kind as its neighbours `lazyCourse` and `lazyBox`, which are read only through reflection. No
suppression and no baseline.

Local CodeRabbit review: runs 12 to 14, each preceded by the version check against the pin, found no new finding; see
the section `Local CodeRabbit review` above.

Independent review, each round by a fresh agent given only the review brief:

- Round 1, on the predecessors `4abe73eb6d` and `5fa2ed7dfd` of the two commits: 1 major, 2 minor and 4 nit findings.
  The major: the documentation sentence, the docs commit message and the pull request reply said that any command
  appending without sourcing is checked against the tags of its event, while in core only a creation command that an
  entity handles without loading (`CREATE_WITHOUT_LOAD`, set in `EntityCommandHandlingComponent`) gets that ORIGIN
  condition, and any other command that does not source has no append condition; fixed in all three places. Minor,
  fixed: "cover reads only" was misleading, because criteria used for sourcing also become the append condition of
  that command. Minor, fixed: the tracing paragraph did not acknowledge event types that are only handled anymore; the
  reply now names the traced handler with event-tag enrichment on. The nits were applied: the run-on sentence was
  split, the "has to" wording softened and the first commit body reworded. The reviewer confirmed in its own scratch
  copy that the new case fails on the resolver of `b678de6c51`, and that the fix is correct and minimal.
- Round 2, on `60e101aafd` and `473907d870`: no major, 1 minor and 4 nit findings, nothing blocking publication. Minor:
  the `EventCriteria.either` sentence of the pull request body now overstates what such criteria cover; answered with
  the proposed body edit below, for the author's approval. Nits applied: "first tagged event" in the documentation, the
  commit message and the reply, and the inline reply now says that backing fields and getters are boxed "when they hold
  the underlying value". Nits declined: the `AppendCriteriaInterceptor` alternative and the reverse switch are not
  mentioned, because the note stays short and "stored with the old values" covers both directions. The reviewer
  reconfirmed the red run on the resolver of `b678de6c51` and checked the claims against `DefaultEventStoreTransaction`
  and `TracingEventTagsHandlerEnhancerDefinition`.

After the work, the refs of the clone differ from those recorded before it only in the branch worktree and the Qodana
worktree, both at the final head, as intended; the main working tree, the #5374 branch at `c3ecd4a9cb` and every other
worktree kept their refs. The two new commits are not pushed yet; the replies name them by short SHAs, which resolve
only after the push, so the branch is pushed before the replies are posted.

Reply in the thread of the inline comment (posted only after the author's approval):

```markdown
Right, thanks: the type comparison could not tell the delegate field from a backing field that holds the underlying value. Fixed in 60e101aafd: the `<property>$delegate` field is excluded from boxing by its name, so `@delegate:EventTag` tags stay as `AnnotationBasedTagResolver` gives them, while backing fields and getters of value class properties are still boxed when they hold the underlying value. The delegate test now has a property of a value class over `Lazy`, which fails without the fix.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Comment on the pull request (posted only after the author's approval):

```markdown
On the two architecture findings:

Conflict check of a creation without loading: correct. Criteria that match both tag values guard the conflict check of a command that sources with them, but a creation command that an entity handles without loading first is checked only against the tags of the first tagged event it appends, which have the values of the active resolver. 71c3dacef6 adds this to the migration note, with the advice to register the resolver before the first event is stored when an application has such commands.

Tracing of historical events: no code change. The resolver deliberately rejects tagged members it does not support, such as a property of a companion object, wherever tags are resolved, as the documentation states, so switching to it assumes that the tagged members of the payload types are supported ones. For an event type that is still appended, this shows on its first append after the switch; for one that is only handled anymore, it shows in a traced event handler with event-tag enrichment on. The remedy is the same in both cases: move the tag to a supported member.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Proposed edit of the pull request body (applied only after the author's approval): the migration bullet named criteria
built with `EventCriteria.either` as an equal alternative to registering the resolver early, so the edit qualifies only
that sentence and keeps the rest of the live body, including the summary that CodeRabbit appended to it, unchanged.

Sentence before:

```markdown
The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys, for a mangled getter), so register it before the first event is stored, or build criteria that match both, for example with `EventCriteria.either`.
```

Sentence after:

```markdown
The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys, for a mangled getter), so register it before the first event is stored, or build criteria that match both, for example with `EventCriteria.either`, which do not cover the conflict check of a creation command handled without loading.
```

Publication on 2026-12-08, after the author approved the diff, both replies and the body edit: right before the push,
#5387 was still at the head `b678de6c515144acc40bf28b640c2e4ce155c6b5` with no new comment or review. The branch was
pushed to the author's fork as a fast-forward to `71c3dacef6473058c8f99447c386c992033e748c`, without a force-push. The
inline reply was posted in the thread of comment 4839679181
([reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4841360482)), the comment on the two
architecture findings was posted on the pull request
([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7518240648)), and the body was edited with
the sentence above. All three read back equal to the drafts.

### Second CodeRabbit review of AxonIQ/AxonFramework#5387 (2026-12-08)

The CodeRabbit bot reviewed #5387 a second time at 13:30:14Z on 2026-12-08, review 6241550399, state `COMMENTED`, on the
published head `71c3dacef6473058c8f99447c386c992033e748c`
([review](https://github.com/AxonIQ/AxonFramework/pull/5387#pullrequestreview-6241550399)). It holds two minor inline
comments, both on the Kotlin event sourcing page, category "Data Integrity & Integration". The walkthrough comment,
updated with the review, says the update kept the two architecture findings of the first review open, restated as
observed rather than inferred, and rates the merge risk "Low".

- Inline comment 4841494153 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4841494153)),
  minor, "Matching both tag values does not guard conflicts on aggregate-based JPA storage." On aggregate-based JPA
  storage the conflict check covers only the aggregate identifiers a command appends to, so a command that sources both
  the old and the new tag value and appends under the new one does not detect a concurrent append under the old one.
  The bot suggested appending ", except on aggregate-based JPA storage" to the sentence "Such criteria also guard the
  conflict check of a command that sources with them." and adding a sentence that states the limit.
- Inline comment 4841494182 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4841494182)),
  minor, "Note that append criteria overrides replace the migration guards." An `AppendCriteriaBuilder` or a registered
  `AppendCriteriaInterceptor` replaces the sourcing criteria before the append, and also the first-event criteria of a
  creation command. The bot suggested a caveat sentence that the guards hold only when no override applies.

Author decisions of 2026-12-08:

1. Inline comment 4841494153: first verify the claim against the code, then remove the sentence "Such criteria also
   guard the conflict check of a command that sources with them." instead of adding an exception; keep the
   create-without-load warning and the advice to register the resolver early.
2. Inline comment 4841494182: no docs change; a short reply that an override replaces the default criteria by design and
   that the note describes the default.
3. No further reply on the two architecture findings of the first review that the walkthrough keeps open.

The response comes as one new commit on the published branch, with no history rewrite and no force-push, and nothing is
pushed or posted before the author approves the diff, the texts and this record.

Search right before the code and the texts, GET requests only: #5387 was open and not a draft at the head
`71c3dacef6473058c8f99447c386c992033e748c`; its reviews were the two of the bot and the author's thread reply, its
comments the walkthrough and the author's comment on the two architecture findings. No maintainer had commented on
#5387, the two new inline comments had no replies, and #5328 had no comment after 10:44:37Z on 2026-12-07. The searches
for pull requests and issues about `AnnotationBasedKotlinTagResolver`, `TagResolver`, "value class" and
`AppendCriteria`, updated on 2026-12-08 or later, found only #5387 itself and the closed #5374. Nothing stopped the
work. Fetching upstream `main` showed that it had moved from the base `a43b1e85c1fc4683f4e9bf6423160c5e3d231847` to
`723ad2c2fbdcc707890ac079e73e76a2cca4ed49` with seven files (retry and in-memory event stream fixes and a documentation
include). None of them is a file of the branch diff or a class named below, so there was no rebase or merge, and the
base stayed the base of every gate.

Verification of the claim of 4841494153, before the documentation was touched: confirmed, at the published head.
`AggregateBasedJpaEventStorageEngine.appendEvents` turns the append condition into a marker with
`AggregateBasedConsistencyMarker.from`, which reads the criteria only to reject an infinite marker; the append never
reads the criteria otherwise. `mapToEntry` gives each event the next sequence number of the aggregate named by its
single tag value (`AggregateBasedEventStorageEngineUtils.resolveAggregateIdentifier`,
`AggregateSequencer.incrementAndGetSequenceOf`), and a conflict surfaces only as a violation of the unique index on
aggregate identifier and sequence number, translated by
`AggregateBasedEventStorageEngineUtils.translateConflictException`.
`source` flattens the criteria into one aggregate source per criterion and combines their markers, so a command that
sourced both tag values holds both aggregates in its marker, but its append under the new value checks only that
aggregate, and a concurrent append under the old value, another aggregate, is not detected. The Javadoc of
`AppendCriteriaInterceptor` says the same about aggregate-based event stores. On a tag-based store,
`DefaultEventStoreTransaction` makes the sourcing criteria the append condition, so the removed sentence was true
there; it was not true on every event store. No probe was needed.

For the second comment, the Javadoc of `AppendCriteriaBuilder` says it replaces "the criteria accumulated through
sourcing", and the Javadoc of `AppendCriteriaInterceptor` says its result "replaces them as the command's consistency
boundary". `DefaultEventStoreTransaction` applies the override to the resolved condition, including the ORIGIN condition
of a creation without loading. So the replacement is by design, and the note describes the default criteria.

The removal, `96d45932073b1af27d1d5b7207a0b668d72dbc24` "[#5328] Drop the conflict claim for criteria matching both tag
values", on top of the published head and not pushed yet, deletes exactly the one line with the sentence. Its message
says what the sentence claimed, why that does not hold on aggregate-based storage, that the sentence is removed rather
than given per-store exceptions, and that the warning and the advice stay. The diff from the published head lists only
the Kotlin event sourcing page. The continuation of the second bullet of the IMPORTANT block now reads:

```markdown
A creation command that an entity handles without loading first, however, is checked for conflicts only with the tags of the first tagged event it appends, which have the values of the active resolver, so it misses a conflicting event stored with the old values.
If the application has such commands, register the resolver before the first event is stored.
```

"However" now contrasts with the advice of the bullet itself to build criteria that match both values, which still
reads right. No exception for aggregate-based storage and no override caveat were added, as decided; grep gates on the
page confirm that the removed sentence occurs 0 times, the warning and the advice once each, and `AppendCriteria` and
"aggregate-based" 0 times.

Pull request body: its migration bullet ended "..., which do not cover the conflict check of a creation command handled
without loading", which implies that such criteria cover the conflict check of other commands. Independent review
rated that minor, so the edit below replaces the clause. It keeps the rest of the live body, including the summary that
CodeRabbit appended, unchanged. The author's earlier comment on the pull request stated the removed claim too; a
correction that lived only in the inline thread would not reach its readers, so the second edit below removes the claim
from the comment and adds an "Edited:" note, and the first reply links the comment and says that it and the description
were corrected.

Gates on the head `96d4593207`, upstream `main` at `723ad2c2fb`:
`./mvnw -B -V -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify`
passed on Temurin 21 with 8146 tests, 0 failures, 0 errors, 682 skipped and 0 `checkstyle` violations in 13 modules,
the same totals as at the published head; the test class passed on Temurin 25 with 36 tests; the new commit builds on
its own with `-DskipTests`. The IntelliJ formatter with `axon_code_style.xml` reports only the unchanged line 18 of the
module's `pom.xml`, as before. Qodana in diff mode from the base with the committed project profile reported 59
problems, all of the accepted kinds, `UnusedSymbol` 34, `unused` 18, `SameReturnValue` 5, `FieldCanBeLocal` 1 and
`EmptyMethod` 1, identical to the published head. No suppression and no baseline.

Local CodeRabbit review: run 15, preceded by the version check against the pin, found no new finding; see the section
`Local CodeRabbit review` above.

Independent review, each round by a fresh agent given only the review brief:

- Round 1, on `96d4593207` and the two reply drafts: no major, 2 minor and 2 nit findings. The reviewer confirmed the
  claim against the code, the rendering of the note, that no other conflict-guard claim is left in the branch diff, and
  the commit message. Minor: the pull request body still implied the removed claim; answered with the body edit. Minor:
  the correction of the earlier comment sat only in the inline thread; answered with the comment edit and a link in the
  first reply. Nit applied: the second reply now names the first-event criteria of a creation without loading too. Nit
  declined: "however" in the note and the approximate "only with the tags of the first tagged event" on aggregate-based
  storage, because the text predates this change and its conclusion holds on both kinds of store.
- Round 2, on the same head, the replies and the two edits: no major, no minor and 4 nit findings, nothing blocking
  publication. The reviewer confirmed the claim again, and the "by design" wording against the Javadoc of both override
  types and against `DefaultEventStoreTransaction`. Nit applied: the new clause of the body could suggest that other
  commands are fully covered, so it now reads "but such criteria do not help a creation command handled without
  loading". Nit applied as procedure: push and apply both edits before posting the first reply, because it names the
  commit and says that the comment and the description are corrected. Nits declined: "however" and the approximate
  wording for aggregate-based storage, for the same reasons as in round 1.

After the work, the refs of the clone differ from those recorded before it only in the branch worktree and the Qodana
worktree, both at the new head, as intended; the main working tree, the #5374 branch at `c3ecd4a9cb` and every other
worktree kept their refs. The new commit is not pushed yet; the first reply names it by its short SHA, which resolves
only after the push, so the branch is pushed before the replies are posted.

Reply in the thread of inline comment 4841494153 (posted only after the author's approval):

```markdown
Right, thanks: on aggregate-based storage an append is checked only against the aggregates the command appends to, so a concurrent append under the other tag value is not detected. Rather than add per-store exceptions, 96d4593207 removes the sentence. The note keeps the warning about a creation command handled without loading and the advice to register the resolver before the first event is stored. I have also corrected the same statement in my [earlier comment](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7518240648) and in the pull request description.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Reply in the thread of inline comment 4841494182 (posted only after the author's approval):

```markdown
No change here: an `AppendCriteriaBuilder` or `AppendCriteriaInterceptor` replaces the default criteria by design, both those collected during sourcing and those taken from the first tagged event of a creation without loading, so whoever registers one decides what may conflict with the decision. The note describes the default criteria.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Proposed edit of the pull request body (applied only after the author's approval): the migration bullet qualified the
`EventCriteria.either` alternative with a clause that implied the criteria cover other commands, so the edit changes
only that clause and keeps the rest of the live body, including the summary that CodeRabbit appended, unchanged.

Sentence before:

```markdown
The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys, for a mangled getter), so register it before the first event is stored, or build criteria that match both, for example with `EventCriteria.either`, which do not cover the conflict check of a creation command handled without loading.
```

Sentence after:

```markdown
The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys, for a mangled getter), so register it before the first event is stored, or build criteria that match both, for example with `EventCriteria.either`, but such criteria do not help a creation command handled without loading.
```

Proposed edit of the earlier pull request comment 7518240648 (applied only after the author's approval): the paragraph on
the conflict check loses the removed claim, and an "Edited:" line is added before the footer; the rest of the comment
stays as posted.

Paragraph before:

```markdown
Conflict check of a creation without loading: correct. Criteria that match both tag values guard the conflict check of a command that sources with them, but a creation command that an entity handles without loading first is checked only against the tags of the first tagged event it appends, which have the values of the active resolver. 71c3dacef6 adds this to the migration note, with the advice to register the resolver before the first event is stored when an application has such commands.
```

Paragraph after:

```markdown
Conflict check of a creation without loading: correct. A creation command that an entity handles without loading first is checked only against the tags of the first tagged event it appends, which have the values of the active resolver. 71c3dacef6 adds this to the migration note, with the advice to register the resolver before the first event is stored when an application has such commands.
```

Added line, before the footer:

```markdown
_Edited: removed the claim that criteria matching both tag values guard the conflict check of a command that sources with them; it does not hold on aggregate-based storage, see the review thread on the migration note._
```

Publication on 2026-12-08, after the author approved the diff, both replies, both edits and this record: right before
the push, #5387 was still at the head `71c3dacef6473058c8f99447c386c992033e748c` with no new comment or review, and
the live body and comment 7518240648 still equalled the texts the edits were built from. The branch was pushed to the
author's fork as a fast-forward to `96d45932073b1af27d1d5b7207a0b668d72dbc24`, without a force-push, and the pull request
showed that head. The body was edited with the sentence above, and comment 7518240648
([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7518240648)) was edited as shown above, both
before the replies, because the first reply refers to them. The first reply was posted in the thread of comment
4841494153 ([reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4842316877)) and the second in the
thread of comment 4841494182 ([reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4842317542)).
All four read back equal to the drafts. Nothing was posted on the two architecture findings. Reading the pull request
again after the push showed no new review and no maintainer comment.

### CodeRabbit reply and review state of AxonIQ/AxonFramework#5387 (2026-12-09)

Read on 2026-12-09 with GET requests and read-only GraphQL queries only; nothing was posted, edited or reacted to.

The CodeRabbit bot answered the author's reply in the thread of inline comment 4841494182 (the override caveat) at
14:37:41Z on 2026-12-08: comment 4842407917, part of review 6242722539, state `COMMENTED`
([reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4842407917)). Its reasoning agrees with the
author's reply: the note describes the default criteria, custom append criteria are an intentional override, and the
append criteria guide documents those overrides. It closes with "I withdraw the request for an extra caveat.", and the
body carries a marker that the review comment is withdrawn and the line "Review thread resolved."

- The bot did not reply in the thread of inline comment 4841494153 (the conflict claim on aggregate-based storage),
  where the author's removal of the sentence stands as the answer. The GraphQL query reads all three review threads of
  #5387 as resolved, and the two threads of the second review, 4841494153 and 4841494182, as outdated, because the new
  head changed the lines they were on.
- The reply asks no question, makes no request and states no decision, so under ADR-0013 it needs no answer, and nothing
  was posted.
- The walkthrough comment 7514419646 was last updated at 14:34:54Z. Its body names the head `96d4593207` as the
  commit it reviewed and states no other change.

#5387 still awaits maintainer review. The `reviewDecision` as read on 2026-12-09 is `REVIEW_REQUIRED`. The pull request
is open and not a draft, and its head is `96d45932073b1af27d1d5b7207a0b668d72dbc24`. Every check of that head
succeeded (the builds on JDK 21 and JDK 25, `build`, CodeRabbit and the contributor license check); the two
Dependabot jobs were skipped. Reviews are requested from three maintainers, who were requested at 10:44:20Z on
2026-12-08. The list holds those three and no team, and the event log shows the requests and one removal of a review
request at that same time. No maintainer has reviewed or commented on #5387. The comments are the walkthrough and the
author's comment 7518240648, and the reviews are the bot's and the author's own.

[#5328](https://github.com/AxonIQ/AxonFramework/issues/5328) has no comment after the maintainer reply of 10:44:37Z on
2026-12-07 and is still on the milestone "Release 5.5.0".

Next step: wait for the maintainers' review. Any maintainer response is answered under ADR-0013 with the author's
approval.

### Independent review of AxonIQ/AxonFramework#5387 on its own merits (2026-12-11)

On 2026-12-09 the author opened [AxonIQ/AxonFramework#5392](https://github.com/AxonIQ/AxonFramework/pull/5392) for
#5372, which changes how `AnnotationBasedTagResolver` reads tagged members
([UP-0020](0020-record-component-tag-resolved-twice.md)). The Kotlin resolver of #5387 repeats core's member handling
for the payload types it resolves itself, so it was first reviewed on its own merits by reviewers who did not know about
#5392, and its relation to #5392 then goes to the maintainer before either pull request moves on.

How the merit review ran, on 2026-12-10 and with GET requests only: a fresh agent got a brief that listed eight areas to
examine (size and ease of review, the new exception type, the payload types the resolver resolves itself, failure
behaviour, the value class handling and every claim of the texts, caching and cost, public API and conventions, anything
else) and named neither #5392 nor an adaptation plan. It also got the title, body, comments and reviews of #5387 and of
#5328, fetched once and redacted of the one sentence that named #5372 (in the author's comment of 2026-12-04 on #5328),
and it could not use GitHub or the web. Codex gave a second opinion on the same brief and texts
(`codex exec --sandbox read-only --ephemeral`, model `gpt-6.2-sol`, reasoning effort `high`). With the author's approval
both reviewers worked in a single-branch review clone of the published head instead of the author's clone, so that no
other branch was in reach. The fresh review reported 0 major, 4 minor and 4 nit findings, Codex 1 HIGH, 7 MEDIUM and 2
LOW. Every finding was checked against the code at the published head and at the base, most with a probe, and the
duplicates merged into twelve findings:

- F-01: `Iterable` and `Map` values were traversed through `asSequence()` instead of core's `spliterator()` and
  `stream()`, so an `Iterable` whose two entry points disagree got other tags (Codex HIGH, triage nit).
- F-02: every bridge method is skipped, which core scans, so a Java covariant bridge of a getter that returns another
  value on each call is read twice by core and once here (nit).
- F-03: a read failure lost core's cause chain (nit).
- F-04: a second public exception type next to core's `TagResolutionException`, whose constructors are private
  (judgement).
- F-05: a tagged companion object member was rejected even in a payload without a value class property, which core tags,
  and with event tag tracing the rejection also surfaces when a stored event is handled (minor).
- F-06: a tagged function that returns a value class got the mangled key and the raw value, as with core, the bug of
  #5328 for functions (minor).
- F-07: the resolver repeats about 40 lines of core's discovery, key defaults and expansion, and a payload type takes
  one of two paths (judgement).
- F-08: the KDoc said "inspected once", but a rejected payload type is inspected again on every resolution (nit).
- F-09: a payload with both a rejected member and an invalid tagged method fails with the rejection instead of core's
  message, and the `box-impl` lookup runs outside the `try` that names the member (nit).
- F-10: a key test repeated exact keys of the value class table, and the test class KDoc repeated the production KDoc
  (nit).
- F-11: the reference guide overstated the key change, did not name the tracing path of a rejection and was denser than
  a reference page needs (minor).
- F-12: the tests lacked the `@Nested` grouping that the upstream `CLAUDE.md` asks for, and a KDoc tag description was a
  sentence (nit).

Author decision of 2026-12-10, on the recommendation of the session that ran the review: fix F-03, F-05 with option (b),
support for companion object members instead of the rejection, F-06, F-10, F-11 with the wording of F-08, and F-12; the
other rows stay as they are. After the Codex review of the patch the author also chose to fix F-01, because F-06 widened
the payload types that take the Kotlin path, and the KDoc wording "cached per payload type" instead of "inspected once".
F-02, F-04, F-07 and F-09 stay: the body says "bridge methods aside" and core's own
`ReflectionUtils.uniqueByDispatchTarget` skips bridges of message handlers the same way; the body names a non-private
constructor of `TagResolutionException` as the alternative to the new type; the hook in core is the maintainers'
decision and the question of the comment on #5387; and F-09 needs two defects in one payload, or a module path for the
`box-impl` part.

The fixes are seven local commits above the published head, one per finding, each with a body that says how and why;
nothing is pushed:

- `f3550b4b62` "[#5328] Read tagged members through ReflectionUtils" (F-03): values and their JVM types are read through
  `ReflectionUtils.getMemberValue` and `getMemberValueType`, so a read failure has core's cause chain.
- `3b2ab8b047` "[#5328] Support tags on companion object members" (F-05): a member is looked up in its class and then in
  its companion object; a field matches a property by its backing field, and a method matches a getter or function by
  JVM name, parameter types and return type, because the static method that `@JvmStatic` creates is not the companion's
  method. Only a tagged member that is none of them, such as an enum entry, is still rejected.
- `97c3e538a8` "[#5328] Box tagged functions that return a value class" (F-06): such a function is boxed like a property
  and, without a key, keyed as if its name were not mangled (`getMainCourse-<hash>` becomes `mainCourse`).
- `27f99fabe0` "[#5328] Drop the test that repeats the value class keys" (F-10).
- `802ebd34c2` "[#5328] Tighten the documentation of the Kotlin tag resolver" (F-11 with F-08).
- `21dc123b88` "[#5328] Group the tag resolver tests and use fragment tag descriptions" (F-12): four `@Nested` groups.
- `4555efa250` "[#5328] Traverse Iterable and Map values like AnnotationBasedTagResolver" (F-01).

Each fix of a behaviour has a failing-first test. The new rows failed with the resolver of the commit below the fix
(F-03: the two getter rows of the failure test; F-05: the enum entry test and the two companion rows; F-06: the function
row; F-01: the row of an `Iterable` traversed through `spliterator()`, `via-iterator` instead of `via-spliterator`; the
return type check of F-05: the row `SharedJvmName`, `count=seats_7` instead of `count=7`), passed with it, and for F-03,
F-05 and F-06 failed again with only the main source file of the fix reverted. The final test class against the resolver
of the published head gives 5 failures and 2 errors, exactly the defect tests of F-01, F-03, F-05 and F-06. F-10, F-11
and F-12 change no behaviour. Test mapping of F-10: each assertion of the dropped test is asserted by a remaining row of
the value class table (the exact keys `onGetterWithoutKey`, `seats` and `comment`, and `isNotEqualTo` for the difference
from core's keys); only the explicit shape of core's mangled keys is no longer asserted. The test class has 39 tests in
four nested groups, 36 at the published head. Coverage of the resolver: 93 of 93 lines, 102 of 103 branches and 751 of
751 instructions (85 of 85 lines and 102 of 103 branches at the published head); the missed branch is a method of the
same name with other parameter types found before the tagged method, which only an untagged overload reaches. The
exception file has 2 of 2 lines covered.

Gates on the head `1cde80d10b`, whose tree the final head keeps, against the base `a43b1e85c1` and live upstream `main`
`2928886211`, which changes none of the compared files: `./mvnw -am verify` of `common`, `eventsourcing`,
`extensions/kotlin/kotlin`, `extensions/kotlin/kotlin-test` and `docs/_samples-kotlin` passed on Temurin 21 with 0
`checkstyle` violations in 13 modules; the test class passed on Temurin 25 with 39 tests; each of the seven commits
builds on its own with `-DskipTests`; no Kotlin line of a new commit exceeds 120 columns; the IntelliJ formatter with
`axon_code_style.xml` reports only the unchanged line 18 of the module's `pom.xml`. Qodana in diff mode from the base
with the committed project profile reported the planted probe first, then 69 problems against 59 at the published head,
all of the kinds accepted before and none in main code; the new ones are test fixtures that only reflection reads
(`SharedJvmName`, the traversal and companion fixtures) and line shifts. No suppression and no baseline. On the author's
request the head was also merged with live upstream `main` `2928886211` in a throwaway clone: no conflict (23 files of
`main` changed, none of the 12 of the pull request), and `verify` of the same modules passed on the merge on Temurin 21.

Local CodeRabbit review: runs 16 and 17, each preceded by the version check against the pin, found no new finding; see
the section `Local CodeRabbit review` above.

Codex review of the patch, on 2026-12-10 with the same command in the branch worktree, given the six fix commits, the
findings, the decision, the test mapping and the live body: 7 findings and the verdict "The callable-matching regression
blocks the push".

- HIGH, the signature match of F-05 ignored the return type, so a tagged function could take the metadata of a value
  class getter with the same JVM name and parameters, reachable through `@get:JvmName`. Fixed in the F-05 commit, with
  the failing-first row `SharedJvmName`.
- MEDIUM, since F-06 more payload types take the Kotlin path, so F-01 reaches more payloads. Fixed as F-01 by the
  author's decision.
- LOW, the `InvocationTargetException` of `box-impl` stays in the cause chain since F-03. Not changed: `box-impl` only
  stores the value and does not run the `init` block (probe), so it cannot throw for a value that a member holds, and an
  unwrap would be an unreachable branch.
- MEDIUM, the guide and the KDoc overstated the companion support and the key change, the rejection message ignored Java
  members, and "inspected once" does not hold for a `ClassValue` under contention. Fixed in the texts and the message,
  and "cached per payload type" by the author's decision.
- LOW, guide lines over 120 columns and an implicit tracing condition. The width follows upstream's
  one-sentence-per-line rule for AsciiDoc; the two long sentences were split into one claim each and the tracing
  condition is stated.
- LOW, two commit bodies overstated. Reworded.
- LOW, the body needed an edit. The proposed edit is below.

Final review, by a fresh agent on 2026-12-11 with a brief of six checks that holds none of our conclusions (inputs: the
clone, the new commits, the head of #5392, the four GitHub items and the three texts; read-only `gh` GET allowed): 0
major, 4 minor and 3 nit findings. The stopping rule, set before the rounds, ends them at the first round without a
major finding, so round 1 was the last:

- Minor, the body of the companion commit said that the `SharedJvmName` test fails without the change, which it does
  not. Reworded: the test guards the comparison of return types.
- Minor, the first point of the comment on #5387 named one outcome of a single-pass `Iterable`; the reviewer's probe
  showed both. Fixed: "yields tags for the first key only, or fails to resolve".
- Minor, the third point holds only for a package that is neither exported nor opened, as core's own Javadoc says.
  Fixed.
- Minor, a Java record can inherit a tagged value class member from a Kotlin interface and is then resolved by the
  Kotlin resolver, which reads a tagged component's field and its explicit tagged accessor separately (probe:
  `courseId=c-1` and `courseId=C-1` against core's `courseId=C-1`). Added as a fourth point.
- Nit, "depends on" claimed too much, because #5387 works without #5392. Fixed: #5392 "affects this pull request".
- Nit, the subject of the traversal commit was over 72 columns. Reworded.
- Nit, `member as Method` is cast twice in one branch of the resolver. Not changed: a style nit with no effect on
  behaviour, which a change now would cost the gates and a new round; it goes in with the adaptation to #5392 if a
  reviewer raises it.

Codex review of the texts, on 2026-12-11 with the same command, given the two comments and the body edit inlined, the
heads and the paths of both resolvers: 10 findings, 3 HIGH, 6 MEDIUM and 1 LOW, and the verdict "Hold publication until
the delegation rule, #5392 comparison, hook question, and migration wording are corrected."

- MEDIUM, the delegation rule: an untagged value class member does not keep a payload type with the Kotlin resolver, and
  a rejected member throws instead of delegating. Fixed in all three texts: "without a tagged value class member" and
  "unless this resolver rejects one of its members".
- MEDIUM, the first point and `toString()` per key. Not changed: the point says that the tags are created once per key,
  and the tags are equal.
- HIGH, the second point: a method of an interface that is reached twice is also found twice. Fixed: "once for every
  declaration of it that it finds". Bridges and coalesced keys give the same tags.
- MEDIUM, the third point: core prefers a declaration that is public, non-final and in a public class of an exported
  package, not merely one without `setAccessible`. Fixed: "a declaration that Axon can read without `setAccessible`".
- MEDIUM, the fourth point: core groups the field under the accessor only when the accessor is tagged, which an implicit
  accessor can be too. Fixed: the point now names a tagged accessor and the case of an explicit accessor that returns
  another value.
- HIGH, "four points" left out the value class handling and the exception type. Fixed: "besides the value class handling
  and the exception type that this resolver adds".
- HIGH, the hook question. The signatures stay: `defaultKeyOf(Member)` is asked per declaration, as core computes the
  key, and `readValue(Member, Object)` gets the member core reads, from which the boxing follows, because the
  declarations of one group all return the same value class. The promise "so the two could not drift apart" was cut from
  the comment.
- MEDIUM, the example and the value rule of the body. Not changed: the example is live text that the commits did not
  change, and the reference guide states the precise rules.
- MEDIUM, the migration warning. Not changed: Codex's own evidence, the first-event criteria of a creation command
  handled without loading, agrees with it.
- LOW, the test count and the runs. Not changed: confirmed by the source and the runs.

Open points for the author's approval, besides the texts below:

- An item for the adaptation of #5387 to #5392, not a question for #5392: `ReflectionUtils.dispatchTarget`, which #5392
  uses to group tagged methods and which upstream `main` already has, matches an override by name and parameter types
  only (`isOverrideOrSame`), and the first match among `getDeclaredMethods()` wins. A probe on 2026-12-11 (the test
  class of the Kotlin extension in a copy of each tree, JDK 21) with a Kotlin payload that tags both
  `@get:JvmName("count") val seats: ProbeSeats?` and `fun count(): Int` gave `count=7, seats=seats_4` on `BASE` and
  `count=7, seats=7` at `H5392`, in either declaration order; with only the function tagged both gave `count=7`. Java
  source cannot declare two methods that differ only in the return type, and the pairs that the Java compiler generates,
  a bridge and its covariant override, are one method, which `dispatchTarget` groups on purpose; only Kotlin with an
  explicit `@JvmName` produces such a pair. The author decided on 2026-12-11 not to raise it on #5392: it is
  Kotlin-specific, so it belongs to the Kotlin resolver. At the head of #5387 the Kotlin resolver does not group members
  and compares the return type in `hasSignatureOf`, but such a payload needs no boxing or renaming, so it is handed to
  core as a whole and would get the grouping of #5392 once it is merged. The adaptation covers it on either path: with
  the hook, a one-line fix of `isOverrideOrSame` in core (the return type of the candidate assignable to that of the
  method, which keeps covariant overrides) with a test on a Kotlin fixture; without the hook, the Kotlin resolver
  resolves a payload type with clashing JVM names itself.
- Not fixed in code: F-02, F-04, F-07 and F-09 of the merit review, the `box-impl` cause chain of the Codex review of
  the patch and the double cast of the final review, each with the reason given above.
- Qodana: the new problems of the head are test fixtures that only reflection reads (`Traversal.items`,
  `TaggedFunctions.getMainCourse`, the members of `CompanionMembers` and `CompanionCourse`, and `SharedJvmName`), all of
  the kinds already reported at `PUB`. The author accepted them on 2026-12-11.
- Local CodeRabbit: runs 16 and 17 had no new finding, and no finding of an earlier run is open.

The search right before the texts is the last paragraph of `Prior reports`: nothing changed them.

After the work, the refs of the upstream clone differ from those recorded before it only in the branch, now at
`4555efa250`, the branch worktree at that head, and the Qodana worktree at `1cde80d10b`, which has the same tree. The
main working tree, the base worktree and every other branch, tag, remote-tracking ref and worktree kept their refs; the
fork branch is still the published head, and nothing was fetched into the clone, pushed, posted, edited or reacted to.

Comment on AxonIQ/AxonFramework#5392 (posted only after the author's approval):

```markdown
@smcvb, a note on the order of this pull request and #5387.

#5387 adds an opt-in `AnnotationBasedKotlinTagResolver` to the Kotlin extension. It builds on core's tagging: unless it
rejects a member, it hands a payload type without a tagged value class member to `AnnotationBasedTagResolver` as a
whole, and for the payload types it resolves itself it repeats the member handling of `AnnotationBasedTagResolver`. So
it should follow the semantics that this pull request introduces.

I suggest deciding this pull request first. Once it is decided, I will adapt #5387 to the outcome, as described in a
comment there.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Comment on AxonIQ/AxonFramework#5387 (posted only after the author's approval). The author found the first draft, 352
words with the four points as a list, too long for a comment that only states the dependency and asks one question, so
it was shortened on 2026-12-11 to name the differences in one sentence; their scenarios stay in this record. Two
fresh-agent rounds and a Codex review checked the short text. Round 1 found no major finding; Codex rated the routing
sentence major, because the Kotlin resolver hands over every payload type whose members need no boxing or other
default key, not only those without a tagged value class member, and both said that the hook's method names are not in
the description. The routing sentence now states only what follows for the payload types handed over, the record
component case falls under the separate reads, and the method names are examples. Round 2 found no major finding; its
minor findings, the bridge methods that the Kotlin resolver skips and the visible effect of the single-pass `Iterable`,
and its nits on the word "group" and on the hook changing no behavior of core, were applied; naming the resolver in
its own pull request was declined. The rounds end there.

```markdown
@smcvb, #5392 changes how `AnnotationBasedTagResolver` reads tagged members, which affects this pull request.

A payload type that this resolver hands to `AnnotationBasedTagResolver` as a whole follows #5392 unchanged. For the
payload types it resolves itself, it repeats the member handling of `main`, bridge methods aside, so after #5392 it
would still traverse an `Iterable` once per key (a single-pass `Iterable` would again tag only its first key), read
every tagged declaration separately where #5392 reads the declarations of one member once, and not prefer a
declaration that Axon can read without `setAccessible`.

I will adapt this pull request once #5392 is decided. Would you prefer the alternative from the description for that:
a `protected` hook in `AnnotationBasedTagResolver`, which changes nothing in its own behavior, for how the value of a
tagged member is read and what its default key is, such as `readValue(Member, Object)` and `defaultKeyOf(Member)`, so
that this resolver reuses its discovery and grouping instead of repeating them?

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Proposed edit of the pull request body (applied only after the author's approval): six places change, for F-01, F-03,
F-05 and F-06, the KDoc wording and the test count; every other line of the live body, including the summary that
CodeRabbit appended, stays as it is. The sentences are hand-wrapped here; in the body each list item stays one line.

First bullet, before:

```markdown
A value class property is tagged with the `toString()` of the value class. A getter tagged through `@get:EventTag`
without a key, whose JVM name is mangled (`getCourseId-<hash>`), is keyed by the property name.
```

After:

```markdown
A value class property, or a function that returns a value class, is tagged with the `toString()` of the value class. A
getter tagged through `@get:EventTag` without a key, whose JVM name is mangled (`getCourseId-<hash>`), is keyed by the
property name, and such a function is keyed as if its name were not mangled.
```

Second bullet, before:

```markdown
Every other supported member is tagged as by `AnnotationBasedTagResolver`, tagged functions and `@delegate:` tags
included, and so are Java payloads, `null` values and the expansion of `Iterable` and `Map` values. A payload type
without a value class property is resolved by core as a whole.
```

After:

```markdown
Every other supported member is tagged as by `AnnotationBasedTagResolver`, `@delegate:` tags included, and so are Java
payloads, `null` values and the expansion of `Iterable` and `Map` values, which are traversed through the same
`spliterator()` and `stream()` calls. A payload type without a tagged value class member is resolved by core as a whole.
```

Third bullet, the first two sentences, before:

```markdown
It supports tags on the properties and functions that a payload class and its supertypes declare. Any other tagged
member of a Kotlin class, such as a property of a companion object, is rejected with a new
`KotlinTagResolutionException`, which also reports a failure in reading a member of a payload that it resolves itself.
```

After:

```markdown
It supports tags on the properties and functions that a payload class and its supertypes declare, and on the members of
their companion objects that the JVM places in the class: `@JvmField` and `const val` properties, the backing fields of
other properties, and `@JvmStatic` functions and getters. Any other tagged member of a Kotlin class, such as an enum
entry, is rejected with a new `KotlinTagResolutionException`, which also reports a failure in reading a member of a
payload that it resolves itself.
```

Fourth bullet, before:

```markdown
Tagged members are found as core finds them, bridge methods aside, and mapped to Kotlin properties through
kotlin-reflect once per payload type. Per event, they are read through Java reflection, and a value is boxed through the
`box-impl` method of its value class.
```

After:

```markdown
Tagged members are found as core finds them, bridge methods aside, mapped to Kotlin properties and functions through
kotlin-reflect, and cached per payload type. Per event, they are read through `ReflectionUtils.getMemberValue`, as in
core, and a value is boxed through the `box-impl` method of its value class.
```

Fifth bullet, the second sentence, before:

```markdown
The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys,
for a mangled getter), so register it before the first event is stored, or build criteria that match both, for example
with `EventCriteria.either`, but such criteria do not help a creation command handled without loading.
```

After:

```markdown
The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys,
for a mangled getter or function), so register it before the first event is stored, or build criteria that match both,
for example with `EventCriteria.either`, but such criteria do not help a creation command handled without loading.
```

Test line of the verification list, before:

```markdown
`AnnotationBasedKotlinTagResolverTest` (36 tests, mostly table-driven): the same tags as `AnnotationBasedTagResolver`
for everything but value class properties, the value class cases, the rejected member, the failures, and an end-to-end
run through `EventSourcingConfigurer.registerTagResolver`.
```

After:

```markdown
`AnnotationBasedKotlinTagResolverTest` (39 tests in four nested groups, mostly table-driven): the same tags as
`AnnotationBasedTagResolver` for everything but value class members, the value class cases, the rejected member, the
failures, and an end-to-end run through `EventSourcingConfigurer.registerTagResolver`.
```

Publication plan, after the author approves the commits, the three texts and this record: read #5387 and #5392 again
right before, and stop if either changed state or head, got a maintainer comment or review, or if the live body no
longer equals the text the edit was built from; push the seven commits to the fork branch as a fast-forward from
`96d4593207` to `4555efa250`, without a force-push, and check that the pull request shows that head; edit the body with
the sentences above; post the comment on #5392, then the comment on #5387; post each comment with the lines of every
paragraph and list item joined into one line, because GitHub renders every newline as a line break, and check that the
words are unchanged; read back the body and both comments against the texts above. Nothing is pushed or posted before
the author approves. The publication is then recorded here.

### Publication of the fixes and the dependency comments (2026-12-11)

As the publishing session read them right before and during the publication, not re-read afterwards: after the author's
approval, #5387 was still at the head `96d45932073b1af27d1d5b7207a0b668d72dbc24` and #5392 at
`a4367c291d3230d981533c5a9b4c45c73e09ebce`, upstream `main` was at `292888621193010cf31637c2290113b4bc53f31b`, no new
comment or review had come since this record, and the live body of #5387 equalled the base of the body edit, which
differs from the edited body in six lines. The body was edited with the six changes of the previous subsection and read
back equal, apart from the trailing newline that `gh` adds. Both comments were posted with the lines of each paragraph
joined into one line, and the words were checked unchanged. The comment on #5387 is the short version recorded above,
which names the differences in one sentence and has no more process history, and it was compared byte for byte with the
reviewed version before posting.

Read again with GET requests only on 2026-12-11 at 01:24Z (UTC), which confirms these facts:

- The fork branch `enhancement/5328/kotlin-tag-resolver` is at `4555efa250d4dfee8f9ffee1d29a5684ca350c5e`, and the
  compare of `96d4593207...4555efa250` on AxonIQ/AxonFramework is a fast-forward (`ahead` by 7, `behind_by` 0). The
  timeline of #5387 holds no force-push event, so the branch went from `96d4593207` to `4555efa250` without a
  force-push. #5387 shows the head `4555efa250`.
- The six changes of the body edit are present in the live body, each as a fixed string.
- The comment on #5392 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5392#issuecomment-7605444880), created
  at 00:34:17Z) and the comment on #5387
  ([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7605449155), created at 00:34:29Z) equal
  their texts above once the lines of each paragraph are joined; only a trailing newline differs.
- The checks of `4555efa250` succeeded: `Test and Build` on JDK 21 and on JDK 25, `build`, CodeRabbit and the commit
  status `license/cla`; the two Dependabot jobs were skipped.
- #5387 and #5392 are open and not drafts. Their review decision is still `REVIEW_REQUIRED`, with reviews requested from
  three maintainers, and no maintainer has reviewed or commented on either. #5392 is at the head `a4367c291d` and has
  no reply to the comment of 2026-12-11. Upstream `main` is at `292888621193010cf31637c2290113b4bc53f31b`, unchanged
  since 2026-12-10T13:15:10Z.
- Since the publication, the only activity on #5387 that does not come from the author is the third CodeRabbit review
  below, and the walkthrough comment 7514419646 was last updated at 00:41:55Z.

### Third CodeRabbit review of AxonIQ/AxonFramework#5387 (2026-12-11)

The CodeRabbit bot reviewed #5387 a third time at 00:41:48Z on 2026-12-11, review 6290923839, state `COMMENTED`, on the
published head `4555efa250d4dfee8f9ffee1d29a5684ca350c5e`
([review](https://github.com/AxonIQ/AxonFramework/pull/5387#pullrequestreview-6290923839)). It holds two minor inline
comments on the Kotlin event sourcing page and one minor architecture finding in the review body:

- Inline comment 4881477583 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4881477583)),
  minor, "Functional Correctness", "Separate delegation from failure.", on line 68 of the page. Claim: a valid payload
  with only tagged `String` properties is delegated to the core resolver and returns tags, while the sentence says that
  it fails; the page should state that the delegation fails when core meets an invalid tagged function.
- Inline comment 4881477590 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4881477590)),
  minor, "Data Integrity & Integration", "Describe old keys for value classes wrapping maps.", on line 93 of the page.
  Claim: for `value class Labels(val data: Map<String, String>)` the old resolver expanded the wrapped map and stored
  tags such as `region=EU`, while the new resolver boxes `Labels` and tags it with the property name and its
  `toString()`; the migration note should say so, so that the criteria for old events can select them.
- Architecture finding, minor, in the review body only. Claim: the documented either-form sourcing criteria do not
  preserve one aggregate history on `AggregateBasedJpaEventStorageEngine`, even for commands that load first. The base
  writes and sequences an example UUID under its original tag value. After the opt-in, sourcing both forms reads two
  aggregate identifiers whose streams the engine concatenates instead of merging them; new events are sequenced under
  the new identifier independently of the old stream; the unique constraint is per identifier and sequence, so appends
  to the old and to the new identifier do not protect one another; switching back writes under the old identifier but
  leaves committed events on the new one. The migration guidance should distinguish read compatibility from aggregate
  identity and sequence continuity.

Verification at `4555efa250`, from the source, before any wording:

- Inline comment 4881477583: the page (line 68) says that a payload without value class members, or with an invalid
  tagged function, is handed to `AnnotationBasedTagResolver` as a whole and fails with an
  `AnnotationBasedTagResolver.TagResolutionException` instead, and the class KDoc (`AnnotationBasedKotlinTagResolver`,
  lines 73-75) repeats it. The code hands a payload type over whenever `taggedMembersOf` returns `null` (line 90): when
  a tagged method has parameters or a `void` return (lines 116-118), and when no tagged member differs from core's
  default, which is `holdsUnderlyingValue || name != defaultName` (line 122, set at line 192). A tagged `@delegate:`
  field and a nullable value class over a primitive stay unboxed (lines 177-179). So the sentence ties the hand-over to
  the failure, while a payload that is handed over resolves normally unless core itself fails on it; the claim is
  valid. The exact list of conditions with what core throws in each, and the tests that cover them, come in the
  verification of the next step.
- Inline comment 4881477590: core's `AnnotationBasedTagResolver` expands the value of an `Iterable` or a `Map`, and the
  Kotlin resolver repeats this for what it resolves itself (`tagsForValue`, lines 257-271). A tagged value class
  property holds the underlying value in its field and returns it from its getter, so for a value class that wraps a
  `Map` core sees the map and expands it, while the Kotlin resolver boxes the value into the value class at line 150,
  before `tagsForValue` at line 151, so that it is neither a `Map` nor an `Iterable` and gets one tag with the
  `toString()` of the value class. The claim holds in this reading, and it extends to a value class that wraps a
  `List`, but a probe of both resolvers decides the exact old and new tags before any wording: a value class that wraps
  a `Map` and one that wraps a `List`, tagged on the field and on the getter, with and without an explicit key.
- Architecture finding: `AggregateBasedEventStorageEngineUtils.resolveAggregateIdentifier` (lines 64-72) returns the
  value of the single tag of an event as its aggregate identifier and rejects an event with more than one tag, and
  `AggregateBasedJpaEventStorageEngine` is the only main class besides the utility that uses it. As verified for thread
  4841494153 (see the second review above), each event gets the next sequence number of the aggregate named by that
  value, `source` makes one aggregate source per criterion, and a conflict surfaces only as a violation of the unique
  index on identifier and sequence. A resolver switch changes the tag value of a value class property, so on this
  storage it changes the aggregate identifier and the sequence of the same entity; the finding is valid as far as the
  guide describes only the criteria. It goes beyond thread 4841494153, where the sentence that promised a conflict check
  was removed instead of being qualified per store: the guide still has no sentence that on aggregate-based storage the
  tag value is the identifier of the aggregate. The engines that exist in the upstream code and how they treat criteria
  with two tag values are listed in the verification of the next step, and the guide will state only what holds for
  them, without bringing back a conflict claim for criteria that match both values.

Planned response, this session's recommendation and no decision of the author: one new commit per finding on the
published branch, above `4555efa250`, with no history rewrite and no force-push. The first commit makes the routing and
failure sentence of the page and the class KDoc precise, as the routing condition and, separately, the failure. The
second extends the migration note for a value class that wraps a `Map` or an `Iterable`, with the exact old and new tags
that the probe shows, and keeps the behavior. The third adds a sentence that on aggregate-based storage the tag value is
the aggregate identifier, so the resolver can be registered there only before the first event is stored. Replies in both
threads and a pull request comment on the architecture finding are drafted, and nothing is pushed, posted, edited or
reacted to before the author approves. The evidence, the reviews and the drafts follow in this subsection.

Verification of the findings at `4555efa250`, before any wording of the page, the replies or the commits. The logs are
kept outside the repository with the other evidence of the preparation.

Inline comment 4881477583: `AnnotationBasedKotlinTagResolver` hands a payload type to `AnnotationBasedTagResolver` as
a whole when `taggedMembersOf` returns `null` (line 90), and it does in two cases. The first (lines 116-118) is a tagged
method with parameters or a `void` return. Core then throws a `TagResolutionException` from `assertValidTagMethod`
(`AnnotationBasedTagResolver.java:195-209` at the base), and the test `same failures as the AnnotationBasedTagResolver
for invalid tagged functions` covers it. The second (line 122) is that no tagged member differs from core's default
(`differsFromDefault`, set at line 192 as `holdsUnderlyingValue || name != defaultName`): a payload without value class
members, a `@delegate:` field (line 177), a nullable value class over a primitive, whose field holds the boxed value
(lines 178-179), and a value class member whose name and value need no change. Core then resolves the payload, and a
failure in reading a member is its `TagResolutionException` (`AnnotationBasedTagResolver.java:154-160`). The rows of
`same tags as the AnnotationBasedTagResolver` (including the `Seats?` rows) and the `@delegate:` test cover this; a
failing read in a delegated payload has no test of the Kotlin module, because it is core's behavior and core's tests
cover it. So the published sentence joined the routing and the failure, as the finding says, and its condition named
only one of the cases of line 122.

Inline comment 4881477590, a probe of both resolvers on a copy of `4555efa250` (a test class added to the copy, run on
JDK 21 offline, the copy deleted afterwards): the value classes `ProbeLabels(val data: Map<String, String>)` and
`ProbeItems(val data: List<String>)`, each tagged through `@field:EventTag` and through `@get:EventTag`, without a key
and with the key `label` or `item`, with the sorted tags of `AnnotationBasedTagResolver` (the lines marked `default=`)
and of `AnnotationBasedKotlinTagResolver` (the lines marked `kotlin=`) printed for each. The output:

```text
PROBE LabelsFieldNoKey default=[region=EU, tier=gold]
PROBE LabelsFieldNoKey kotlin=[labels=labels{region=EU, tier=gold}]
PROBE LabelsFieldKey default=[label=EU]
PROBE LabelsFieldKey kotlin=[label=labels{region=EU}]
PROBE LabelsGetterNoKey default=[region=EU, tier=gold]
PROBE LabelsGetterNoKey kotlin=[labels=labels{region=EU, tier=gold}]
PROBE LabelsGetterKey default=[label=EU]
PROBE LabelsGetterKey kotlin=[label=labels{region=EU}]
PROBE ItemsFieldNoKey default=[items=a, items=b]
PROBE ItemsFieldNoKey kotlin=[items=items[a, b]]
PROBE ItemsFieldKey default=[item=a, item=b]
PROBE ItemsFieldKey kotlin=[item=items[a, b]]
PROBE ItemsGetterNoKey default=[items-5NH899c=a, items-5NH899c=b]
PROBE ItemsGetterNoKey kotlin=[items=items[a, b]]
PROBE ItemsGetterKey default=[item=a, item=b]
PROBE ItemsGetterKey kotlin=[item=items[a, b]]
```

The default resolver expands the wrapped collection: the entry keys for a `Map` without a key, otherwise one tag per
value or item, and the mangled key `items-5NH899c` for a `List` getter without a key. The Kotlin resolver gives one tag
with the `toString()` of the value class under the property name or the given key. The probe agrees with the finding,
and it goes further: the key sentence of the migration note said that a getter tagged without a key keeps its entry keys
when "its value is a `Map`", which holds only for a value class that is itself a `Map`. No test of the Kotlin module
asserted the tag of a value class that wraps a collection without being one.

Architecture finding: `git grep` at `4555efa250` finds one aggregate-based storage engine in the upstream code,
`AggregateBasedJpaEventStorageEngine` (`eventsourcing/.../jpa/AggregateBasedJpaEventStorageEngine.java:101`). On append
it calls `assertValidTags` (one tag per event, line 199) and maps each event with `resolveAggregateType` (the tag key)
and `resolveAggregateIdentifier` (the tag value, `AggregateBasedEventStorageEngineUtils.java:64-72`), sequenced per
identifier by the `AggregateSequencer` (lines 247-262). The conflict check is the unique index on
`aggregateIdentifier, aggregateSequenceNumber` (`AggregateEventEntry.java:47`). On sourcing, each criterion is read as
one aggregate stream by its identifier (lines 268-300, `queryEventsBy`), and the streams of several criteria are
concatenated (`MessageStream::concatWith`). So after a switch the same entity is stored under a new identifier, starting
again at sequence 0, and criteria that match both values read two streams one after the other, which the unique index
does not relate. No jar of an Axon Server connector with an aggregate-based engine is in the local Maven repository, so
the guide names the verified JPA engine only, and it states no conflict guarantee for criteria that match both values
on any store, as decided for thread 4841494153.

Planned response, narrowed by the review rounds below: one commit per finding, as planned, and a fourth commit from a
local CodeRabbit finding. Each commit answers its finding in the guide, and the first and the fourth also in the class
KDoc. The final commits, by their 10-character SHAs, are these four (the review rounds folded their wording changes into
each of them, above `4555efa250`, so that the final sentences below are those of the head):

- `66c516d0cf` `[#5328] Separate delegation from failure in the tag resolver docs`, for inline comment 4881477583.
- `1798969d62` `[#5328] Describe the old tags of value classes wrapping collections`, for inline comment 4881477590.
- `8b12b4b139` `[#5328] Restrict the migration options on aggregate-based storage`, for the architecture finding.
- `f2ec1bb865` `[#5328] State what the tag resolver supports beyond the default one`, from local CodeRabbit run 18.

Each message ends with `Refers to #5328.` and the `Co-Authored-By` trailer of `4555efa250`, and the four commits touch
only the guide, the class KDoc and the test class. The fourth commit comes from local CodeRabbit run 18, which asked
whether the guard for a tagged method with parameters rejects a computed tagged property of a payload that is itself a
value class. A probe confirmed that both resolvers throw a `TagResolutionException` for the static method that Kotlin
compiles such a property to, so it is no regression, but the guide and the KDoc had claimed support for the properties
and functions of any Kotlin class. On 2026-12-11 the author decided to answer the finding by closing the contract (the
narrowed contract of 2026-12-08) instead of supporting such members, and to keep the support of companion members.
Local run 20 found the boxed getter that `-Xjvm-expose-boxed` adds to a tagged value class property, which the resolver
rejects as another member while core tags the property twice; the author chose on 2026-12-11 to document it instead of
supporting it.

The sentences of the guide that the commits add or change, as they read at the head (each line is one sentence). The
first commit, in the part that describes what the resolver hands to `AnnotationBasedTagResolver`:

```markdown
A payload of supported members, none of which needs boxing or a different default key, goes to the default resolver.
So does a payload of supported members with a tagged function that has parameters or returns nothing.
A failure in resolving such a payload is an `AnnotationBasedTagResolver.TagResolutionException`.
```

The class KDoc of `AnnotationBasedKotlinTagResolver` says the same:

```markdown
A supported payload type none of whose tagged members needs boxing or a different default key, or that has an invalid
tagged method, is resolved as a whole by an [AnnotationBasedTagResolver], so a failure in resolving it is an
[AnnotationBasedTagResolver.TagResolutionException].
```

The second commit splits the key sentence of the migration note (282 columns, "... unless its value is a `Map`, which
keeps its entry keys.") into one sentence per line and adds the two sentences on value classes that wrap a collection:

```markdown
A value class property tagged through `@get:EventTag` without a key also changes its key.
So does a tagged function without a key that returns a value class.
Their key changes from the mangled JVM name, such as `courseId-<hash>`, to `courseId`.
Such a getter or function whose value class is itself a `Map` keeps its entry keys.
A value class may wrap a `Map` or an `Iterable` without being one, and its JVM member may hold the wrapped value.
Such a member was tagged once per entry or item, and now gets one tag with the `toString()` of the value class.
```

The third commit adds, after the two options of the IMPORTANT block:

```markdown
With the `AggregateBasedJpaEventStorageEngine`, the value of an event's single tag is the identifier of its aggregate.
When a switch changes that value, the new events of an entity get a new identifier and a sequence that starts again.
Criteria that match both values read the events of each identifier in turn, in no defined order.
An append under one identifier is not checked against the events appended under the other.
With this engine, register the resolver before the first event is stored.
```

The fourth commit adds to the list of differences and the supported members of the guide:

```markdown
Beyond that, it supports nothing that `AnnotationBasedTagResolver` does not support.
A tag that `AnnotationBasedTagResolver` rejects is rejected here too, possibly with a `KotlinTagResolutionException`.
A value class payload cannot be tagged on the properties and functions it declares, other than its underlying property.
Kotlin compiles them to static methods that take the underlying value, so tags on them are rejected.
So does the boxed getter that `@JvmExposeBoxed` or `-Xjvm-expose-boxed` adds to a tagged value class property.
```

and to the class KDoc:

```markdown
Beyond these differences and what is described below, this resolver supports nothing that the
[AnnotationBasedTagResolver] does not support, and a tag that the [AnnotationBasedTagResolver] rejects is rejected
here too, possibly with a [KotlinTagResolutionException]. For example, Kotlin compiles a property or function that a
value class payload declares, other than its underlying property, to a static method that takes the underlying value,
so a tag on it is rejected.
```

The KDoc sentence on the unsupported members also names the boxed getter that `@JvmExposeBoxed` adds to a value class
property, next to the enum entry, and the commit message names it too. The guide has 19 added lines, each one whole
sentence, read in the diff of the head against `4555efa250`.

Test rows. The second commit adds one row, "value classes wrapping a Map and a List, tagged as one value instead of
expanded", to the value class table of the `ValueClasses` group, with a fixture over the existing `Box<T>`. It asserts
the exact tags of this resolver and that the tags of `AnnotationBasedTagResolver` differ. It passed on the working tree
on `4555efa250` before the guide changed (40 tests, 0 failures), so it is a characterization and not a defect fix; the
old tags are the expansion of `AnnotationBasedTagResolver`, which its own tests cover, and the commit and the reply
promise only the new tags:

```kotlin
data class WrappedCollections(
    @field:EventTag val labels: Box<Map<String, String>> = Box(mapOf("region" to "eu")),
    @field:EventTag(key = "item") val items: Box<List<String>> = Box(listOf("a", "b")),
)

case(
    "value classes wrapping a Map and a List, tagged as one value instead of expanded",
    WrappedCollections(),
    Tag.of("labels", "box_{region=eu}"),
    Tag.of("item", "box_[a, b]"),
),
```

The fourth commit adds one row, "a computed property of a value class payload", to `same failures as the
AnnotationBasedTagResolver for invalid tagged functions`, which asserts that both resolvers throw the same
`TagResolutionException`. It passed on the working tree (41 tests, 0 failures). The fixture first took a constant `Int`,
which Qodana reported as `SameParameterValue`, a kind outside the accepted set, so it now wraps `courseId()`, folded
into the commit:

```kotlin
@JvmInline
value class ComputedLabel(val courseId: CourseId) {
    @get:EventTag(key = "label")
    val label: String
        get() = "label-$courseId"
}
```

Gates on the head `f2ec1bb865` against upstream `main` at `292888621193010cf31637c2290113b4bc53f31b` (live, committed
at 13:15:10Z on 2026-12-10; its blobs of every file of the branch diff and of `AnnotationBasedTagResolver`,
`TagResolver`, `ReflectionUtils`, `AnnotationUtils`, `AggregateBasedEventStorageEngineUtils` and
`AggregateBasedJpaEventStorageEngine` equal those at the base, 18 paths, so no rebase or merge was needed), and on every
earlier head of the task with the same results:

- `./mvnw -B -V -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify`
  on JDK 21 passed, with 0 failures and 0 `checkstyle` violations. The first run, on an earlier head, failed once in
  `PooledStreamingEventProcessorTest.resumesOnceTheSourceStopsFailingEveryStream`, a core test outside the change; the
  rerun and every later run passed.
- `AnnotationBasedKotlinTagResolverTest` on JDK 25: 41 tests, 0 failures.
- Each of the four new commits builds alone with `-DskipTests` in a worktree at the base, which went back to the base.
- The IntelliJ formatter with `axon_code_style.xml` reports only the unchanged line 18 of the module's `pom.xml`; both
  Java fixtures are formatted.
- Qodana in diff mode from the base with the committed project profile: a planted unused symbol was reported first (2
  problems), and the head has 70 problems against 69 at `4555efa250`, all of the accepted kinds and none in main code.
  One problem is new beyond the earlier SARIF: `UnusedSymbol`, "Property "label" is never used", on the `ComputedLabel`
  fixture, which only reflection reads. No suppression and no baseline.
- The guide: every added line is at most 120 columns, and no prose line holds two sentences.

Local CodeRabbit review: runs 18 to 21, each preceded by the version check against the pin; see the section `Local
CodeRabbit review` above. None found a verified defect of the new texts; run 18 led to the fourth commit and run 20 to
the documented boxed getter, and run 21 on the head found no new finding.

Independent review, each round by a fresh agent given only the review brief (no conclusion of this session), with the
Codex second opinion in between:

- Round 1, on the new commits and the drafts: 1 major, 2 minor and 4 nit findings.
  - Major: the boundary written for a value class payload was too wide, because companion members and interface members
    of such a payload are tagged by both resolvers. Fixed in `f2ec1bb865`: only the properties and functions that the
    value class declares, other than its underlying property, are named as rejected, in the guide, the KDoc and the
    message.
  - Minor: the body named key changes only for a mangled getter or function. Fixed in the body edit, with the grammar of
    the aggregate clause.
  - Minor: "the last review" in the comment would point at a later review. Fixed: "the CodeRabbit review of
    4555efa250".
  - Nit: a payload with an unsupported member and an invalid function is not handed over. Fixed: "a payload of supported
    members" in the guide and the reply.
  - Nit: the reading failure is a second difference. Fixed: "except as described below".
  - Nit: the aggregate-based sentences referred forward to the options. Fixed: moved after the options, ending with the
    registration advice.
  - Nit: the row pins only the new tags. Answered: the old tags are the expansion of `AnnotationBasedTagResolver`,
    covered by its own tests, and the commit and the reply promise only the new tags.
- Codex, read-only sandbox without network, so the live GitHub texts were not compared: 6 HIGH and 2 MEDIUM findings.
  - HIGH: "all get the same tags" did not match `differsFromDefault`. Fixed in `66c516d0cf`: "none of which needs boxing
    or a different default key", in the guide, the KDoc, the commit message, the reply, the comment and the body.
  - HIGH: the boundary for a value class payload, the same as the major finding of round 1. Fixed in `f2ec1bb865`.
  - HIGH: the old expansion holds only when the JVM member holds the wrapped value. Fixed in `1798969d62` and the reply;
    the other parts (a value class that is itself a `Map`, getters whose name is not mangled) are already stated by the
    note.
  - HIGH: a key-only change keeps the identifier. Fixed in `8b12b4b139` and the comment: "when a switch changes that
    value".
  - HIGH: Java payloads can inherit the Kotlin tag of a value class property. Fixed in the body: "members declared in
    Java classes".
  - HIGH: the warning about a creation command without loading predates these commits and describes the default
    criteria, which the published reply in thread 4841494182 states. No change.
  - MEDIUM: the same as the round 1 nit on the row. Answered there.
  - MEDIUM: the CodeRabbit summary follows the footer in the live body because CodeRabbit appends it, and the body edit
    keeps the live layout. No change.
- Round 2 (confirming, after the Codex findings that changed statements): 1 major, 4 minor and 3 nit findings.
  - Major: a value class payload that overrides an interface property is rejected by both resolvers, but with a
    `KotlinTagResolutionException` here and a `TagResolutionException` in core, depending on the order of
    `getDeclaredMethods`, so "behaves as `AnnotationBasedTagResolver`, also in what it rejects" was false. Fixed in
    `f2ec1bb865` without a code change: the boundary now promises nothing beyond core, and a tag that core rejects is
    rejected here too, possibly with a `KotlinTagResolutionException`.
  - Minor: "it" had no antecedent. Fixed in `66c516d0cf`: "goes to the default resolver".
  - Minor: the body did not name the value class payload exception. Fixed in the body edit.
  - Minor: the correction "members declared in Java classes" is outside the new commits. Kept as a deliberate extra
    correction, shown to the author.
  - Minor: the question about static members came before the answer to the architecture finding. Fixed: a separate
    comment.
  - Nit: "old and new events are not checked" was loose. Fixed in `8b12b4b139` and the comment: "an append under one
    identifier is then not checked against the events appended under the other", and "does not keep one aggregate
    history".
  - Nit: the body said "aggregate-based storage". Fixed: "the aggregate-based `AggregateBasedJpaEventStorageEngine`".
  - Nit: "a function returning a value class that is tagged". Fixed in `1798969d62`: "a tagged function without a key
    that returns a value class".
- The author was asked after rounds 1 and 2, which each found a major finding, and chose on 2026-12-11 to narrow the
  boundary to "supports nothing beyond `AnnotationBasedTagResolver`" without a code change, to split the question about
  static members into its own comment, and to go on with a third round.
- Round 3: no major, 3 minor and 4 nit findings, nothing blocking publication. The rounds end here.
  - Minor: the two identifiers are read in no defined order (`OrEventCriteria.flatten()` collects into a set). Fixed in
    `8b12b4b139` (guide and message) and the comment.
  - Minor: the aggregate-based engine of Axon Server is not named. Answered: its code is not in the upstream
    repository, so its use of the tag value cannot be verified, and the texts name only the verified JPA engine.
  - Minor: the correction "members declared in Java classes". Kept as a deliberate extra correction, shown to the
    author.
  - Nit: `region=EU` should be in a code span in the reply. It already was; no change.
  - Nit: the KDoc boundary sentence was nested. Fixed in `f2ec1bb865` with the proposed two sentences.
  - Nit: the row of a computed property sits in the source for invalid tagged functions. Answered: the comment on the
    row says why it belongs there.
  - Nit: the verification line of the body. Answered: `verify` on JDK 21 and the test class on JDK 25 run on every head.

After the work, the refs of the upstream clone differ from those recorded before it only in the branch, now at
`f2ec1bb865`, the branch worktree at that head, and the Qodana worktree at `f2ec1bb865`, which has the same tree. The
main working tree, the base worktree (at the base) and every other branch, tag, remote-tracking ref and worktree kept
their refs; the fork branch is still the published head `4555efa250`, and nothing was fetched into the clone, pushed,
posted, edited or reacted to.

The answer comes as drafts for two thread replies and two pull request comments, on the final commits. The architecture
finding is answered in a comment and not in a thread reply, because its row sits in the review body, outside any line
thread, the architecture findings of the first review were answered the same way on 2026-12-08, and each thread then
keeps one topic. The question about static members is a comment of its own, because it asks a maintainer to decide and
so opens with the mention, and the answer to the architecture finding does not. The author decided on 2026-12-11 to ask
whether tags on static members are intended; the question was first part of the architecture comment and was split off
after the second fresh round. This departs from the plan, which assumed that no text asks a maintainer to decide, so
the check that no draft line starts with `@` ran with this one draft excluded; the other drafts pass it unchanged.

Reply in the thread of inline comment 4881477583 (posted only after the author's approval):

```markdown
Right, thanks: the sentence tied handing a payload to `AnnotationBasedTagResolver` to a failure. 66c516d0cf separates
the two. A payload of supported members, none of which needs boxing or a different default key, is handed to it as a
whole, and so is one with a tagged function that has parameters or returns nothing; a failure in resolving such a
payload is an `AnnotationBasedTagResolver.TagResolutionException`. The class documentation says the same.

f2ec1bb865 also states the boundary: beyond the listed differences and what the documentation describes after them, the
resolver supports nothing that `AnnotationBasedTagResolver` does not support.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Reply in the thread of inline comment 4881477590 (posted only after the author's approval):

```markdown
Right, thanks: when the JVM member of such a value class holds the wrapped value, `AnnotationBasedTagResolver` reads
that value, so a value class such as `Labels(val data: Map<String, String>)` was tagged once per entry, as `region=EU`,
and one that wraps a `List` once per item, keyed by the member name, the mangled getter name or the explicit key. This
resolver boxes the value first, so either now gets one tag with the `toString()` of the value class.

I kept that behavior: the value class is what the application builds its criteria from, and expanding only some value
classes would make the tag depend on what a value class wraps. 1798969d62 adds both cases to the migration note, so that
criteria for the stored events can use the old keys and values, and a test row pins the new tags.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Comment on AxonIQ/AxonFramework#5387 on the architecture finding (posted only after the author's approval):

```markdown
On the architecture finding of the CodeRabbit review of 4555efa250: with the `AggregateBasedJpaEventStorageEngine`, the
value of an event's single tag is the identifier of its aggregate. When a switch changes that value, the new events of
an entity are stored under a new identifier with a sequence that starts again. Criteria that match both values read the
two streams one after the other, in no defined order, and an append under one identifier is not checked against the
events appended under the other. 8b12b4b139 says so in the migration note, with the consequence that with this engine
the resolver has to be registered before the first event is stored.

Unlike the conflict statement that 96d4593207 removed, here the migration option does not keep one aggregate history, so
the note names this storage instead of leaving it out.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Comment on AxonIQ/AxonFramework#5387 asking about static members (posted only after the author's approval):

```markdown
@smcvb, a question that decides part of this resolver's contract: `AnnotationBasedTagResolver` also reads static
members, because `ReflectionUtils.fieldsOf` and `methodsOf` do not filter them out, and its tests cover none. In Kotlin
these are the companion object members that the JVM places in the class, such as `const val` properties. A payload type
whose tagged members need neither boxing nor a different default key is handed to `AnnotationBasedTagResolver`, so such
a member is tagged there, and this resolver supports these members only so that the member keeps its tag when the
payload also has a value class property. If tags on static members, which have one value for every event of the type,
are not intended, I would rather reject them here and can propose filtering them out in core.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Proposed edit of the pull request body (applied only after the author's approval): four places change, for the new
contract sentence, the value class payload and the boxed getter, the old tags and the aggregate-based engine, and the
test count; every other line of the live body, read on 2026-12-11, including the summary that CodeRabbit appended, stays
as it is. The sentences are hand-wrapped here; in the body each list item stays one line. The change of "Java payloads"
to "members declared in Java classes" corrects a statement that was already imprecise at `4555efa250`, because a Java
subclass inherits the Kotlin tag of a value class property (a Codex finding); it is a deliberate extra correction, shown
to the author.

Second bullet, before:

```markdown
Every other supported member is tagged as by `AnnotationBasedTagResolver`, `@delegate:` tags included, and so are Java
payloads, `null` values and the expansion of `Iterable` and `Map` values, which are traversed through the same
`spliterator()` and `stream()` calls. A payload type without a tagged value class member is resolved by core as a whole.
```

After:

```markdown
Every other supported member is tagged as by `AnnotationBasedTagResolver`, `@delegate:` tags included, and so are
members declared in Java classes, `null` values and the expansion of `Iterable` and `Map` values, which are traversed
through the same `spliterator()` and `stream()` calls. A payload type of supported members, none of which needs boxing
or a different default key, or with an invalid tagged function, is resolved by core as a whole. Beyond these differences
and what is described below, it supports nothing that `AnnotationBasedTagResolver` does not support.
```

Third bullet, the first two sentences, before:

```markdown
It supports tags on the properties and functions that a payload class and its supertypes declare, and on the members of
their companion objects that the JVM places in the class: `@JvmField` and `const val` properties, the backing fields of
other properties, and `@JvmStatic` functions and getters. Any other tagged member of a Kotlin class, such as an enum
entry, is rejected with a new `KotlinTagResolutionException`, which also reports a failure in reading a member of a
payload that it resolves itself.
```

After:

```markdown
It supports tags on the properties and functions that a payload class and its supertypes declare, and on the members of
their companion objects that the JVM places in the class: `@JvmField` and `const val` properties, the backing fields of
other properties, and `@JvmStatic` functions and getters. A value class payload cannot be tagged on the properties and
functions it declares, other than its underlying property, because Kotlin compiles them to static methods that take the
underlying value, as in core. Any other tagged member of a Kotlin class, such as an enum entry or the boxed getter that
`@JvmExposeBoxed` adds to a value class property, is rejected with a new `KotlinTagResolutionException`, which also
reports a failure in reading a member of a payload that it resolves itself.
```

Fifth bullet, the second sentence, before:

```markdown
The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys,
for a mangled getter or function), so register it before the first event is stored, or build criteria that match both,
for example with `EventCriteria.either`, but such criteria do not help a creation command handled without loading.
```

After:

```markdown
The documentation shows how to register it and what the switch means: stored events keep their old tag values (and keys,
for a mangled getter or function, and the expanded entries or items of a value class that wraps a `Map` or an
`Iterable`), so register it before the first event is stored, or build criteria that match both, for example with
`EventCriteria.either`, but such criteria do not help a creation command handled without loading, and with the
aggregate-based `AggregateBasedJpaEventStorageEngine`, where the tag value is the aggregate identifier, the resolver has
to be registered before the first event.
```

Test line of the verification list, before:

```markdown
`AnnotationBasedKotlinTagResolverTest` (39 tests in four nested groups, mostly table-driven): the same tags as
`AnnotationBasedTagResolver` for everything but value class members, the value class cases, the rejected member, the
failures, and an end-to-end run through `EventSourcingConfigurer.registerTagResolver`.
```

After:

```markdown
`AnnotationBasedKotlinTagResolverTest` (41 tests in four nested groups, mostly table-driven): the same tags as
`AnnotationBasedTagResolver` for everything but value class members, the value class cases, the rejected member, the
failures, and an end-to-end run through `EventSourcingConfigurer.registerTagResolver`.
```

Publication plan, after the author approves the four commits, the four texts, the body edit and this record: read #5387
again right before, and stop on a new head, a maintainer response, a new CodeRabbit review or a live body that differs
from the base of the edit; push the four new commits to the fork branch as a fast-forward from `4555efa250` to
`f2ec1bb865`, without a force-push, and check that the pull request shows that head, because the texts name commits that
resolve only after the push; edit the body with the sentences above; post the two thread replies, then the comment on
the architecture finding, then the comment on static members, each with the lines of every paragraph joined into one
line, because GitHub renders every newline as a line break, and check that the words are unchanged; read back the body,
the replies and both comments against the texts above. Nothing is pushed or posted before the author approves. The
publication is then recorded through `/gsd-fast`.

### Publication of the answer to the third CodeRabbit review (2026-12-11)

After the author's approval, #5387 was read again with GET requests at 04:13Z (UTC): open and not a draft at the head
`4555efa250d4dfee8f9ffee1d29a5684ca350c5e`, `REVIEW_REQUIRED`, still three comments, seven reviews and nine review
comments, the newest of them CodeRabbit's of 00:41:48Z, and the live body equal to the base of the body edit. The four
new commits were pushed to the fork branch `enhancement/5328/kotlin-tag-resolver` as a fast-forward from `4555efa250` to
`f2ec1bb865033a791b2fac3f10dc7cbc38153a2c`, without a force-push, and #5387 shows that head. The body was edited with
the four changes of the previous subsection and read back equal to the edit. Every paragraph of the four texts was
joined into one line, with the words checked unchanged, and each was read back equal to its approved text:

- [reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4883012440) 4883012440 in the thread of inline
  comment 4881477583;
- [reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4883012673) 4883012673 in the thread of inline
  comment 4881477590;
- [comment](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591282) on the architecture finding;
- [comment](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7609591810) that asks `@smcvb` whether tags
  on static members are intended.

#5387 now awaits the maintainers and that answer; a CodeRabbit review of the new head may follow the push.

### Fourth CodeRabbit review of AxonIQ/AxonFramework#5387 (2026-12-11)

The CodeRabbit bot reviewed #5387 a fourth time at 04:23:02Z on 2026-12-11, review 6292889598, state `COMMENTED`, on the
published head `f2ec1bb865033a791b2fac3f10dc7cbc38153a2c`
([review](https://github.com/AxonIQ/AxonFramework/pull/5387#pullrequestreview-6292889598)), with one actionable
comment:

- Inline comment 4883082462 ([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4883082462)),
  minor, "Data Integrity & Integration", "State the old keys for wrapped maps.", on lines 104-105 of the Kotlin event
  sourcing page. Claim: for a keyless `labels` property wrapping `{"region": "eu"}`, the old resolver stores
  `region=eu` and the new one stores one tag under `labels`; the note describes the change in tag count but does not
  name the old entry key, which migration criteria need to select the old events.

At 04:26:40Z the bot also replied in the thread of inline comment 4881477590 of the third review, after the author's
published reply 4883012673, as review 6292918860
([reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4883107110), 4883107110). Line 105 describes the
expansion per entry but does not say that the old tag key is the map entry key, and line 102 still says that the old key
is the mangled getter name; the reply asks to make clear that the old tag can be `region=EU` and not a tag under the
getter name, and does not yet mark the finding as addressed. Comment 7609757821 at 04:23:09Z says that CodeRabbit paused
automatic reviews of the pull request after reaching its limit of reviewed commits. They were not resumed, and this
answer requests no bot review.

Verification, before any wording, against `AnnotationBasedTagResolver.java` at the base
`a43b1e85c1fc4683f4e9bf6423160c5e3d231847` and the probe of both resolvers recorded under the third review above (the
`PROBE` lines of that subsection):

- A wrapped `Iterable` gave one tag per non-null item under the key a single value would get: the explicit key, else
  the member name (`AnnotationBasedTagResolver.java:164-170`, `:191-193`). For a getter the member name is its name with
  `get` stripped (`:122`, `:218-233`), so a value class getter keeps its mangled suffix:
  `ItemsGetterNoKey default=[items-5NH899c=a, items-5NH899c=b]`.
- A wrapped `Map` without a key gave one tag per entry under the entry key, "regardless of property name"
  (`:180-184`), also through a getter: `LabelsGetterNoKey default=[region=EU, tier=gold]`.
- A wrapped `Map` with an explicit key gave one tag per entry value under that key (`:171-179`): `LabelsFieldKey` and
  `LabelsGetterKey` gave `default=[label=EU]`.
- `AnnotationBasedKotlinTagResolver` gives the `toString()` of the value class as the tag value: the `kotlin=` lines of
  the probe, and the `WrappedCollections` row of the test class, which asserts `labels=box_{region=eu}`.
- Between `4555efa250`, where the probe ran, and `f2ec1bb865`, `AnnotationBasedKotlinTagResolver.kt` changed only KDoc
  lines, so the probe holds at the published head.

So the finding is valid and within the contract of the resolver: the behavior stays, and only the note changes. Line
102 of the page, which the follow-up names, stays as it is. It gives the key change of lines 100-101 for a value class
getter or function tagged without a key: `AnnotationBasedTagResolver.java:187-193` keyed a single value by the explicit
key, else the member name, which for a getter keeps its mangled suffix (`:122`), and the items of a wrapped `Iterable`
used the same key. A wrapped `Map` tagged without a key never used the member name, because `:180-184` keyed each tag
by its entry key, so the new lines name that exception after line 102, as line 103 names another one, and line 102
stays within 120 columns. This is this session's decision, made from the evidence above; no review below overturned it.

The commit is one new commit on the published head, with no history rewrite and no force-push: `8619ea95a4`
`[#5328] Name the old tag keys of value classes wrapping collections`. Its message says what the note said, that the
criteria for the events stored before the switch need the old key, which the note did not name, and what the note says
now; it ends with `Refers to #5328.` and the `Co-Authored-By` trailer of `f2ec1bb865`. The first version was
`dbaee55391`; the review rounds below folded their wording changes into it, first as
`b3623817ba6a4030516fd44d39cd169d182ebafd` and then as `8619ea95a4`, each time with an `amend!` commit and a
`rebase --autosquash` onto `f2ec1bb865`, so one new commit remains. It changes only the guide, where line 105,

```markdown
Such a member was tagged once per entry or item, and now gets one tag with the `toString()` of the value class.
```

becomes three lines, each one whole sentence of at most 120 columns (the `Map` line is exactly 120), read in the diff of
the head against `f2ec1bb865`:

```markdown
Such a member was tagged once per entry or item of the wrapped value, under the key it had for a single value.
A wrapped `Map` tagged without a key used its entry keys instead, also through a getter or function, never the JVM name.
Now such a member gets the `toString()` of the value class as its tag value, under the key given above.
```

These lines refine the wording that the author had accepted for the note, which as one line is 176 columns, leaves out a
wrapped `Map` with an explicit key and does not answer the follow-up on the getter. The refinement is this session's
and goes to the author with the approval. "The key it had for a single value" covers the explicit key, the field name
and the mangled getter name of line 102. The last line names no tag count, because `@EventTag` is `@Repeatable`, so a
member with several keys gets one tag per key, and "the key given above" is the new key of lines 100-102.

Tests: the resolver and the test class stay unchanged. The old tags are the behavior of `AnnotationBasedTagResolver`,
covered by `MapTests` and the iterable tests of `AnnotationBasedTagResolverTest` at the base, and the
`WrappedCollections` row added for the third review already asserts the new tags and that core's tags differ.

Gates on the head `8619ea95a4` against upstream `main` at `292888621193010cf31637c2290113b4bc53f31b` (live, committed
at 13:15:10Z on 2026-12-10; the 18 paths of the branch diff and of the core files the resolver depends on are equal
there and at the base, so no rebase or merge was needed), and on the two earlier versions of the commit before each
fold with the same results:

- `./mvnw -B -V -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify`
  on JDK 21 passed, with 0 failures and 0 `checkstyle` violations.
- `AnnotationBasedKotlinTagResolverTest` on JDK 25: 41 tests, 0 failures, 0 errors.
- The IntelliJ formatter with `axon_code_style.xml` reports only the unchanged line 18 of the module's `pom.xml`.
- Qodana in diff mode from the base with the committed project profile: a planted unused symbol was reported first
  (`UnusedSymbol` and `SameReturnValue`), and the head has 70 problems against 70 at `f2ec1bb865`, all of the accepted
  kinds, none in main code and none only at the head. No suppression and no baseline.
- The guide: each of the 3 added lines is at most 120 columns and one whole sentence.

Local CodeRabbit review: runs 22 to 24, each preceded by the version check against the pin; see the section `Local
CodeRabbit review` above. None found a new finding, and run 24 reviewed the final head.

Independent review, by a fresh agent given only the review brief (no conclusion of this session), and the Codex second
opinion:

- Round 1, on `dbaee55391` and the first drafts: no major, 3 minor and 1 nit finding.
  - Minor: "Now it gets one tag" after the `Map` line read as about that line only and did not give the new key. Fixed
    in the fold: the last line says "such a member" and names the key.
  - Nit: "the member's own key" was defined nowhere. Fixed with the proposed wording, "under the key it had for a
    single value".
  - Minor: the reply in thread 4883082462 said "the member's own key" also for an explicit key. Fixed: the reply names
    the explicit key, else the member name, which for a getter or a function is the mangled name.
  - Minor: the reply in thread 4881477590 scoped line 102 to a member that holds one value, which leaves out the items
    of a wrapped `Iterable`. Fixed with the proposed first sentence.
- Codex, on `dbaee55391`, read-only sandbox without network, so the live GitHub texts were not compared: 4 HIGH
  findings, and the verdict to hold publication until the verified wording errors were fixed.
  - HIGH: "the member's own key" was ambiguous; null and duplicate items; "never the JVM name". The key is fixed by the
    fold, as the nit of round 1. No change for the rest: "once per entry or item" describes core's expansion, whose
    skipping of null items and set semantics are core's own behavior outside this note, and "never the JVM name" says
    how the key was chosen, which an entry key that happens to equal the name does not contradict.
  - HIGH: one member can have several keys, so "one tag" was wrong. Verified (`EventTag` is `@Repeatable` at the base)
    and fixed by the fold: the last line names no tag count.
  - HIGH: lines 100-102 overstate the key change, because a getter of a local class is not mangled. No change: lines
    100-102 are published text outside both CodeRabbit comments, and line 102 states the change from "the mangled JVM
    name", so a getter without one has no change to describe; this is an exotic case outside the contract of the fix.
  - HIGH: line 99 says that criteria built from the value class no longer match, while a value class whose `toString()`
    returns the wrapped string keeps matching. No change: line 99 is published text outside both comments, the default
    `toString()` of a value class names the class, and an overriding one is the user's own choice, an exotic case
    outside the contract of the fix.
- Because Codex rated the findings behind the fold HIGH, the author was asked whether a confirming fresh round should
  run, and decided at 06:20Z on 2026-12-11 to run one on the first fold with the revised replies.
- Round 2 (confirming, on the first fold, `b3623817ba6a4030516fd44d39cd169d182ebafd`): no major, no minor and 3 nit
  findings, nothing blocking publication. The rounds end here.
  - Nit: the `Map` line named the getter but not the function. Fixed in `8619ea95a4`: "also through a getter or
    function".
  - Nit: "the key of a single value" in the last line could read as the old key of line 105. Fixed in `8619ea95a4`:
    "under the key given above".
  - Nit: the reply in thread 4883082462 named the mangled name for a getter only. Fixed: "for a getter or a function";
    the reply in thread 4881477590 got the same "or function".
  - Its remark that both replies open with "Right, thanks:" does not hold, because the reply in thread 4881477590 opens
    with "Line 102", so nothing changed there.

After the work, the refs of the upstream clone differ from those recorded before it only in the branch, now at
`8619ea95a4`, the branch worktree at that head, and the Qodana worktree. The main working tree, the base worktree (at
the base) and every other branch, tag, remote-tracking ref and worktree kept their refs; the fork branch is still the
published head `f2ec1bb865`, and nothing was fetched into the clone, pushed, posted, edited or reacted to.

The answer comes as drafts for two thread replies on the new commit. The second reply exists because CodeRabbit's
follow-up 4883107110 asks for a clarification of line 102 and keeps the thread of inline comment 4881477590 open; the
author can drop it at approval.

Reply in the thread of inline comment 4883082462 (posted only after the author's approval):

```markdown
Right, thanks: the note did not say under which key the expanded tags were stored. 8619ea95a4 adds it. A wrapped
`Iterable`, and a wrapped `Map` with an explicit key, were tagged once per item or entry value under the key a single
value would get: the explicit key, else the member name, which for a getter or a function is the mangled name. A
wrapped `Map` tagged without a key used its entry keys instead, so `labels` wrapping `{"region": "eu"}` was tagged
`region=eu`. Now it gets one tag under `labels` with the `toString()` of the value class. The behavior stays as it is,
and only the note changes.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

Reply in the thread of inline comment 4881477590 (posted only after the author's approval):

```markdown
Line 102 stays as it is: it states the key change for a value class getter or function tagged without a key, whose old
key was the mangled JVM name, also for the items of a wrapped `Iterable`. 8619ea95a4 adds a line for the exception you
describe: a wrapped `Map` tagged without a key, also through a getter or function, was tagged by its entry keys, such
as `region=EU`, never under the JVM name.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

No edit of the pull request body: its migration bullet lists the old keys "for a mangled getter or function, and the
expanded entries or items of a value class that wraps a `Map` or an `Iterable`" without stating their keys, so it stays
true after the commit, and both fresh rounds confirmed that it holds.

Publication plan, after the author approves the commit, the two replies and this record: read #5387 again right before,
and stop on a new head, a maintainer response or a new CodeRabbit review; push the one new commit to the fork branch as
a fast-forward from `f2ec1bb865` to `8619ea95a4`, without a force-push, and check that the pull request shows that head,
because the replies name a commit that resolves only after the push; post the reply in the thread of inline comment
4883082462, then the one in the thread of inline comment 4881477590, each with the lines of every paragraph joined into
one line, because GitHub renders every newline as a line break, and check that the words are unchanged; read both
replies back against the texts above. No command goes to CodeRabbit and no review is requested. Nothing is pushed or
posted before the author approves. The publication is then recorded through `/gsd-fast`.

### Publication of the answer to the fourth CodeRabbit review (2026-12-11)

After the author's approval, #5387 was read again with GET requests at 07:07Z (UTC): open and not a draft at the head
`f2ec1bb865033a791b2fac3f10dc7cbc38153a2c`, with no comment, review or review comment after CodeRabbit's reply of
04:26:40Z. The one new commit was pushed to the fork branch `enhancement/5328/kotlin-tag-resolver` as a fast-forward
from `f2ec1bb865` to `8619ea95a4d31f8050b4f95d6c32d281b8a5bc23`, without a force-push, and #5387 shows that head. Every
paragraph of the two replies was joined into one line, with the words checked unchanged, and each was read back equal
to its approved text:

- [reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4884349224) 4884349224 in the thread of inline
  comment 4883082462, at 07:07:38Z;
- [reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4884349640) 4884349640 in the thread of inline
  comment 4881477590, at 07:07:41Z.

No command went to CodeRabbit and no review was requested; its automatic reviews stay paused on #5387. The pull request
now awaits the maintainers.

### Maintainer reply on the order of the reviews (2026-12-11)

At 16:41:47Z on 2026-12-11 the maintainer `smcvb` answered the comment on AxonIQ/AxonFramework#5392 about the order
([comment](https://github.com/AxonIQ/AxonFramework/pull/5392#issuecomment-7627549075)): he will review #5392 first and
then #5387, after the team's priority 1 work, and the team aims to resolve the outstanding pull requests before the
release candidate of 5.5.0 at the end of the year. The reply asks nothing, so nothing is answered. #5387 has no new
maintainer comment or review, and it is adapted to the outcome of #5392 once that is decided.

### Review of AxonIQ/AxonFramework#5387 by MateuszNaKodach (2026-12-17)

MateuszNaKodach reviewed the pull request at `8619ea95a4` (review 6382967177, 23:34:10Z) with six inline notes and two
pull request comments, and built probes on the branch `probe/5387-review-probes` of the upstream repository. He hit the
problem in his own application, finds the opt-in right, and prefers a `protected` hook in core over the member handling
of this resolver, which he asked `smcvb` to decide. The live re-read of 2026-12-18 found no answer by `smcvb`.

| Note                   | Ask                                                                      | Answer                                                   |
| ---------------------- | ------------------------------------------------------------------------ | -------------------------------------------------------- |
| 4955430429, 7824671768 | the `protected` hook in core instead of the member handling (to `smcvb`) | agreed; the pull request comment asks `smcvb` for his OK |
| 4955430630, 7824672203 | static and companion members as core; enum entry and boxed getter        | static members already as core; the rest with the hook   |
| 4955430837             | key a mangled getter as core does, minus the `-<hash>`                   | `b58282f64e`                                             |
| 4955431046             | a shorter guide section with three missing facts                         | `d532230b8c`                                             |
| 4965049366             | the entity id recipes                                                    | `d532230b8c`, both recipes                               |
| 4966347274             | tag a value class with its underlying value                              | a separate issue, offered in the reply                   |

- `b58282f64e` keys a getter or function whose JVM name the compiler mangles by core's key with only the `-<hash>`
  removed. `javap` on the test fixtures shows `getURL-27f304c`, `getCourse-id-27f304c` and
  `getInternalCourse-27f304c$axon_kotlin`. A new table-driven test compares the key with core's key of the same getter
  of a `String`: at `8619ea95a4` the acronym (`URL` against `uRL`) and the internal property (`internalCourse` against
  `internalCourse$axon_kotlin`) fail, and at the new head all three cases pass. An internal property now keeps its
  `$<module>` part, as core keeps it; the existing case of `AllPlacements` was updated to it.
- `d532230b8c` rewrites the guide section from the proposal of the review (about 350 words against 879) and drops the
  now unused `value-class-tag` region of `TagResolverExamples.kt`. It keeps both entity id recipes. The probes seemed to
  disagree on the value class as the entity id type: `EntityIdProbe5387Test` `C idProperty, kotlin resolver` stores two
  events, but the probe branch changes `AnnotationBasedEventCriteriaResolver` to unbox a value class id unless
  `-Dprobe5387.unwrap=false`, and that test leaves it on; `SwitchProbe5387Test` sets it off, as on `main`, and its case 2
  rejects the second `BuildDwelling`, and its case 3 covers the `toString()` recipe. Two review rounds made the section
  exact on the `Iterable` or `Map` value class, the two rejected kinds of member, the conditions of the entity lines,
  the key in the migration criteria and when the aggregate-based JPA engine starts a new aggregate.
- The idea of tagging with the underlying value changes what a tag holds and needs the matching unwrap when an entity
  loads, so it is answered by the bounded contract of this pull request: the reply proposes a separate opt-in issue and
  asks whether to open it, and the guide gives the recipes meanwhile.
- The direction (author, 2026-12-18): the reflection behaviour of `AnnotationBasedTagResolver`, whose intent nobody
  from the team has stated, is a problem of core. With the hook it stays there and the Kotlin resolver follows core;
  a copy of the member handling would make two problems out of one. The hook goes ahead once `smcvb` agrees, and the
  forum topic, where the review's cases about intent belong, gets its own reply inviting the team. An earlier draft
  that asked to wait for the forum answer before choosing was dropped: it read the hook as deciding nothing about
  behaviour, which a fact review showed to be wrong, since with the hook the Kotlin resolver takes core's behaviour.

Draft pull request comment:

> @smcvb @MateuszNaKodach I'd go with the hook from the alternatives in the description, now that the review has built and measured it: +30/-6 lines in core, and every test of this pull request but the enum entry one passes on it.
> Core finds tagged members through reflection, so its tags follow whatever the compiler puts into a class, and for several of those results nobody from the Axon Framework team has said yet whether they are intended.
> With the hook, that question stays in core and the Kotlin resolver simply follows core, while the copy of the member handling in this pull request carries the same question into a second resolver.
> As the review showed, the hook doesn't have to wait for #5392.
>
> @smcvb in #5328 you leaned towards a Kotlin-specific resolver because the draft #5374 changed the behaviour of `AnnotationBasedTagResolver`, so I'd like your OK first: the hook adds two `protected` methods, `readValue` and `defaultKeyOf`, that do what core does today, so its behaviour stays the same and the value class handling stays in the Kotlin module.
> If you agree, I'll switch this pull request to it.
>
> The cases raised in the review, such as tagged enum entries and the `@JvmExposeBoxed` getters, are among those open questions, and the forum topic [Which `@EventTag` behaviours are intended?](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865) lists them with the rest.
> Your views there would be very welcome.
>
> Meanwhile I pushed the fix of the default key of a mangled getter and the shorter guide section from the review, with details in the inline replies.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Draft reply to 4955430429:

> Thanks for building the hook from the description and measuring it. I agree with going that way and asked for the maintainers' OK in the pull request comment, since it touches core.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Draft reply to 4955430630:

> On enum entries and `@JvmExposeBoxed` getters you're right: rejecting them breaks payloads that core tags today, and for an enum entry even one without a value class.
> For now this pull request still rejects both.
> With the hook, an enum entry is tagged as core tags it, and the boxed getter gives the same tag as the property's own getter, so the property gets one tag instead of core's two.
> Whether core should tag these at all is one of the cases in the [forum topic](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865).
>
> Agreed on the static and companion members of a payload class: in this pull request, and with the hook, they are tagged as core tags them, except that a member whose type is a value class is tagged with the `toString()` of the value class, and the default key of a mangled getter loses the `-<hash>`.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Draft reply to 4955430837:

> Fixed in b58282f64e: a mangled getter or function is now keyed as core keys it, with only the `-<hash>` removed, so `@get:EventTag val URL: CourseId` gives `uRL`, as `val URL: String` does.
> An internal property now keeps the `$<module>` part of the key, as core keeps it for a getter of any other type.
> A new test compares the key with core's key of the same getter of another type, for an acronym, a name with a dash and an internal property.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Draft reply to 4955431046:

> Thanks for the shorter version. I took it in d532230b8c, with these changes to your text:
>
> - The heading keeps the class name, as the other sections of the page do.
> - A value class that implements `Iterable` or `Map` is expanded, as core expands any `Iterable` or `Map`.
> - After "Everything else is tagged as `AnnotationBasedTagResolver` tags it", the guide names the members that are rejected for now, such as enum entries and `@JvmExposeBoxed` getters.
> - The entity lines give both of your recipes, say what `@TargetEntityId` needs and what happens without it.
> - The migration box says to match both the old and the new tag, key and value: a getter tagged without a key also gets a new key, without the `-<hash>` that Kotlin adds to its name. This also covers the item tags of a value class that wraps an `Iterable` or a `Map`, so the separate lines for that case are gone.
> - The box also says that with `AggregateBasedJpaEventStorageEngine`, registering this resolver starts a new aggregate only when it changes the tag value.
> - The Spring Boot line links to the Event tagging section of the core guide.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Draft reply to 4965049366:

> Added to the same section in d532230b8c, with both of your recipes: read the id with `@InjectEntity(idProperty = ...)` and register the entity with the value class as its id type, or override `toString()` to return the underlying value.
> It also says that `@TargetEntityId` reads the underlying value, so it needs the `toString()` recipe.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Draft reply to 4966347274:

> I'd keep this pull request to tagging the value class with its `toString()`.
> Tagging with the underlying value changes what a tag holds and needs the matching unwrap when an entity is loaded, so it touches entity loading too.
> That fits better in its own issue, opt-in as you say, and your `RawBothSidesProbe5387Test` is a good start for it.
> Until then, the guide shows how to make the tag and the entity id the same text.
> Shall I open that issue?
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

### The fixes of #5328 in AxonIQ/AxonFramework#4995 (2026-12-17)

MateuszNaKodach took the two null fixes offered on 2026-11-27 into his pull request #4995, with the author as co-author
(`2a317e18c0` "Return null for a Kotlin property that holds null" and `efc24427c8` "Return null for a nullable value
class property that holds null"), each with a test that fails without it, together with the `PropertySequencingPolicy`
test for a Java payload and the `@Nullable` on `AbstractMethodPropertyAccessStrategy#propertyFor` (review 6396867460).
He then fixed a CodeRabbit finding in his own `dd4b4d961f`; the later CodeRabbit finding on `canAccess` with a static
getter is on that commit, not on the co-authored ones. He asks whether anything is missing.

For #5328 this means that everything the closed #5374 carried besides the resolver now lives in #4995, and #5387 does
not depend on it: its resolver does not use `KotlinReflectPropertyAccessStrategy`, and none of its files changed on
`upstream/main` since its merge base.

Draft reply to review 6396867460:

> Thanks, nothing is missing from my side: both fixes with their tests, the `PropertySequencingPolicy` test for a Java payload and the `@Nullable` cover what I had.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Posted on 2026-12-18 at 10:55:00Z as [comment 7838267282](https://github.com/AxonIQ/AxonFramework/pull/4995#issuecomment-7838267282), read back equal.

The body of #5387 says that a mangled getter "is keyed by the property name, and such a function is keyed as if its name
were not mangled", which `b58282f64e` makes false, and counts 41 tests where there are 44. The body edit replaces the
first by "is keyed as `AnnotationBasedTagResolver` keys it with only the `-<hash>` removed (`courseId`), and so is such a
function" and the count by 44; nothing else in the body changes.

Gates on 2026-12-18 at `8d39287662`, which `d532230b8c` changes in guide text only: `./mvnw -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify`
on Temurin 21 succeeded, `AnnotationBasedKotlinTagResolverTest` passes on Temurin 25 (44 tests), `b58282f64e` builds on
its own with `verify -DskipTests`, and Vale with the upstream configuration reports nothing on the section. Qodana in diff mode from `a43b1e85c1` with the committed project profile at `d532230b8c`
reported the planted unused function first (81 problems in all); the others are kinds accepted before on reflection fixtures
(`UnusedSymbol`, `unused`, `SameReturnValue`, `FieldCanBeLocal`, `EmptyMethod`), more of them for the new fixtures of the
key test, the unused top-level value `courseCriteriaDuringMigration` of the documentation sample, as before, and four
`PropertyName` on the fixtures `URL` and `` `course-id` `` of the key test, whose names are the input under test; no
suppression was added, and the author decides on them. Reviews of
the texts: three fact rounds (fresh agent on Opus and Codex) and three reader rounds, with the stopping rule that the
third round is the last and its remaining minor findings become caveats for the author. After the author changed the
direction to the hook, the rewritten forum reply, comment and replies to 4955430429 and 4955430630 had two more rounds
of the same four passes on 2026-12-18, the second one the last; its findings were applied, among them the exact tags of
a `@JvmExposeBoxed` getter with the hook and the narrower exception for value class members.

### CodeRabbit reviews of the guide section (2026-12-18)

CodeRabbit had paused its reviews of AxonIQ/AxonFramework#5387; the author chose to post `@coderabbitai resume`
([7838665359](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7838665359)), and five cloud reviews
followed, one per pushed commit. Each finding was checked against the code, and a local CodeRabbit run (0.9.9,
`--fresh`, whole branch) preceded every push; all of them reported no new findings except the last but one, whose two
unverified findings were checked and refuted: the parameterized test "same tags as the AnnotationBasedTagResolver"
already covers Java payloads, private, companion and inherited members, and the four example files of the guide compile
together with `kotlinc -jvm-target 21` on the classpath of the module.

| Review of    | Finding                                                                                     | Disposition                                                                  |
| ------------ | ------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------- |
| `d532230b8c` | Major: on `AggregateBasedJpaEventStorageEngine` both-tag criteria join no history           | fixed in `2082b31d72`, completed in `f7192466cb`                             |
| `d532230b8c` | Major, review body: an old tag value of one id can equal a new value of another             | fixed in `2082b31d72`; CodeRabbit confirmed                                  |
| `d532230b8c` | Minor: the `-<hash>` is also stripped from a `@JvmName` set by hand                         | no code change: `@JvmName` is invisible to reflection; an explicit key helps |
| `2082b31d72` | Major: the item tags of a wrapped collection can select another id                          | fixed in `f7192466cb`                                                        |
| `f7192466cb` | Major: the criteria never reach the entity; Major: no remedy for a creation without loading | note recast in `c4fb723055`                                                  |
| `c4fb723055` | Major: a builder that takes a value class is unreachable for a value class id               | confirmed by a compiled probe, fixed in `6203d2622b`                         |
| `6203d2622b` | Minor: name when the `Any` parameter gets a boxed id                                        | fixed in `241723f188`                                                        |
| `6203d2622b` | Major, review body: a creation without loading while both formats remain                    | repeat; answered without change (7841311183)                                 |

After the third round the agent proposed to accept only factual errors from then on; the author called that categorical
rather than reasonable. Each finding was instead judged by whether it helps the reader of the guide, and `c4fb723055`
recast the migration note: register the resolver before the first event or migrate the stored events first, and use
criteria that match both tags only as a stopgap that the entity's `@EventCriteriaBuilder` returns, with its limits in
one paragraph. `6203d2622b` adds that Kotlin compiles a builder taking a value class to a method taking the underlying
value, which core skips for an id of the value class type (a compiled probe showed `criteria-<hash>(UUID)` failing
`isInstance` for a boxed `CourseId`), so such a builder declares its parameter as `Any`.

Every push was a fast-forward approved by the author, and every reply was posted after the author approved its text:
inline replies 4976830185, 4976830467, 4977016363, 4977016624, 4977455615, 4977455859, 4977611690 and 4977795705, and
pull request comments 7839198238 and 7841311183. The branch head is now `241723f188`.

Decision (2026-12-18): the author asked whether CodeRabbit would stop raising findings; it may not, as each push starts
a new review of the new lines. Later CodeRabbit findings on #5387 are therefore triaged in one pass, when a maintainer
reviews or when a substantive push is made anyway, such as the switch to the hook, and no longer one push per review.
CodeRabbit paused its automatic reviews again at 13:09Z after reviewing `6203d2622b`, at its limit of reviewed commits,
so `241723f188` is not reviewed yet; the pause stays until that pass, which starts with `@coderabbitai resume`.

### Next steps (2026-12-18)

1. Done on 2026-12-18 after the author's approval: `8619ea95a4..d532230b8c` pushed as a fast-forward, the forum reply
   posted first (UP-0032), then the [comment](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7838256723) at 10:54:33Z, the six
   inline replies (4976402132, 4976402522, 4976402939, 4976403369, 4976403752, 4976404063) and the body edit; every
   text read back equal to the approved one. The review request through the API returned 404 for a contributor from a
   fork, so the author's agent pressed "Re-request review from MateuszNaKodach" in the author's signed-in browser
   session; the pull request now awaits MateuszNaKodach, `hatzlj` and `schananas`.
2. Done on 2026-12-29, after the review of `smcvb`: switch this pull request to the hook, with an enum entry and a
   `@JvmExposeBoxed` getter tagged through core, and update the guide section and the body.
3. Done on 2026-12-29: follow the answer of the team in topic 6865 in the guide and the tests. #5437 and #5439 do so in
   core ([UP-0032](0032-tag-resolver-contract.md)), and this pull request has taken in both.

### Merge of AxonIQ/AxonFramework#4995 (2026-12-21)

`smcvb` approved [#4995](https://github.com/AxonIQ/AxonFramework/pull/4995) at 10:40:28Z on 2026-12-21 (review
6438649839). CodeRabbit finding 4970600634 on `dd4b4d961f` said that a `@JvmStatic` getter of a nullable value class
property in an `object` threw when it was read with an instance receiver. MateuszNaKodach confirmed it at 12:04:17Z
(reply 5000851049) and fixed it in `976274051d`, with a test that fails without the fix. He merged the pull request at
12:22:03Z at head `976274051d` (merge commit `652735362f`, milestone Release 5.5.0). So the two null fixes of #5328,
`2a317e18c0` and `efc24427c8`, are in `main` with their tests.

The CodeRabbit review of `976274051d` (6439877099, 12:11:32Z) raised two Minor findings on the single getter call that
`dd4b4d961f` added. That is his own commit, not one of the two co-authored ones, and the pull request merged without a
change for them. Nothing in the merge asks the author anything, so nothing is answered (ADR-0030). The Workaround and
Removal criteria of this record do not change: they depend on the resolver of #5387.

### Replies of MateuszNaKodach on AxonIQ/AxonFramework#5387 (2026-12-18 and 2026-12-21)

2026-12-18, 14:35:42Z: inline reply 4978804602 in the thread of 4966347274, to the question "Shall I open that issue?"
of the reply 4976404063 of the author. He wrote: "Yes please, open it, as an opt-in. `RawBothSidesProbe5387Test` can be
its starting point." This is a request. It was missing from this record until now and no issue is open as of
2026-12-21. Its answer is the opened issue, with a reply in that thread that links it (ADR-0030, Answers to maintainer
responses).

2026-12-18, 14:35:44Z: comment 7843568358 said that he would focus on the forum topic next and get back there. It needs
no answer.

2026-12-21, 15:18:16Z:
[comment 7916946431](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-7916946431), in full:

> I answered on [the forum](https://discuss.axoniq.io/t/af5-which-eventtag-behaviours-are-intended/6865/4). For this PR it means the Kotlin resolver should tag what core tags, enum entries and `@JvmExposeBoxed` getters included, so I'd go with the hook. The fixes from the forum then reach this resolver through core.

The reviewer chose the hook. `smcvb`, whose OK the comment of 2026-12-18 asked for, has no comment or review on #5387,
and #5387 moves to the hook. The answer is post 5 of topic 6865, which the comment links
([UP-0032](0032-tag-resolver-contract.md) records it), and then the switched pull request itself (ADR-0030, Answer to an
approach suggestion). No separate comment goes to #5387.

Open point, found by the reviews of 2026-12-21 that UP-0032 records: this comment expects enum entries and
`@JvmExposeBoxed` getters to be tagged as core tags them, while post 4 expects a `@JvmExposeBoxed` property to give one
tag, `id`, with the `toString()` of the value class, where core gives such a property one tag per getter today. The
rework of 2026-12-28 settled it: the getter gives the same tag as the getter of the property, so there is one.

State, read at 17:18Z on 2026-12-21: open and not a draft, head `241723f188`, mergeable state `blocked`, reviews
requested from `schananas`, `hatzlj` and MateuszNaKodach.

### Next steps (2026-12-21)

1. Done on 2026-12-28: after #5392 merged ([UP-0020](0020-record-component-tag-resolved-twice.md)), the pull request
   with docs and tests and the five issues that post 5 of topic 6865 promised
   ([UP-0032](0032-tag-resolver-contract.md)).
2. Done on 2026-12-29, after the review of `smcvb`: switch #5387 to the hook. Core keeps deciding which members are
   tagged, and the Kotlin resolver only decides how the value of a member is read and what its default key is, through
   the two `protected` methods of the comment of 2026-12-18. This settled the open point above.
3. Done on 2026-12-22 after the author's approval: the opt-in issue that MateuszNaKodach asked for on 2026-12-18,
   [AxonIQ/AxonFramework#5421](https://github.com/AxonIQ/AxonFramework/issues/5421), and the
   [reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5010200101) that links it in the thread of his
   review comment. Both texts, their reviews and the next step are in the section below.

### Opt-in issue AxonIQ/AxonFramework#5421 and the reply on #5387 (2026-12-22)

The issue and the reply answer the request of MateuszNaKodach of 2026-12-18 (inline reply 4978804602, section "Replies
of MateuszNaKodach on AxonIQ/AxonFramework#5387" above). It came from his review comment 4966347274 and named
`RawBothSidesProbe5387Test` as the starting point.

Before publication the issue draft went through a fact pass of a fresh Claude agent on Opus, a fact pass of Codex and a
cold reader pass of a fresh Claude agent and of Codex, and the reply went through the same four passes.

| Text  | Finding                                                                                                                                                                                                                                                  | Raised by                               | Disposition                                                                                                                                                                 |
| ----- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Issue | The draft put the opt-in into a setting of `AnnotationBasedKotlinTagResolver`, but an entity loads its events through `AnnotationBasedEventCriteriaResolver` of core, which such a setting does not reach                                                | Opus fact                               | Fixed: the opt-in is stated by its two effects, without a place, and the probe sentence says that the test tries the loading side in `AnnotationBasedEventCriteriaResolver` |
| Issue | An entity id reaches loading in two ways: read through `@InjectEntity(idProperty = ...)` with the value class as id type it is `DwellingId(raw=xyz)` and matches the default tag, read through `@TargetEntityId` it is the underlying `xyz` and does not | Opus fact                               | Fixed: Current Behaviour names both, and Wanted Behaviour asks for the same text whichever way the id is read                                                               |
| Issue | It could not reach GitHub from its sandbox, so it checked no upstream fact and gave editorial findings                                                                                                                                                   | Codex fact                              | Recorded: the Opus fact pass checked the facts                                                                                                                              |
| Issue | The promise that tags already stored keep matching was more than the draft shows (HIGH)                                                                                                                                                                  | Codex fact                              | Fixed: the text says that switching the opt-in on changes the tags of new events, as registering the resolver of #5387 does                                                 |
| Issue | Name the opt-in by its effect, not by a resolver setting (MEDIUM), and both readers lost the thread at the resolver setting, missing how a setting of the tag resolver reaches entity loading                                                            | Codex fact, Claude reader, Codex reader | Fixed with the first row                                                                                                                                                    |
| Issue | Cut the sentence that the key already names the type, so the value repeats it (MEDIUM)                                                                                                                                                                   | Codex fact, Codex reader                | Declined: it is the maintainer's own reason, from comment 4966347274                                                                                                        |
| Issue | Keep one pointer to the discussion and cut the probe branch and the test unless the maintainer asked for them (LOW)                                                                                                                                      | Codex fact                              | Kept: the maintainer named the test as the starting point in reply 4978804602                                                                                               |
| Issue | Check the headings and the disclosure against the upstream feature template (LOW)                                                                                                                                                                        | Codex fact                              | Checked: the four headings are those of the feature request template of AxonIQ/AxonFramework, and the disclosure is required (ADR-0030, Disclosure)                         |
| Issue | The probe sentence gave no reason to care, what the test shows                                                                                                                                                                                           | Claude reader                           | Fixed: it says that the test tries the loading side                                                                                                                         |
| Issue | The second paragraph restated the first and Wanted Behaviour, and the clause on how the guide of #5387 arranges matching repeated Possible Workarounds                                                                                                   | Claude reader                           | Fixed: both cut                                                                                                                                                             |
| Issue | The AI disclosure carries nothing about the issue                                                                                                                                                                                                        | Claude reader                           | Declined: the disclosure is required (ADR-0030, Disclosure)                                                                                                                 |
| Issue | Terms that had to be guessed: the criteria, the probe test and its branch, the guide in #5387, a value class without its own `toString()`                                                                                                                | Claude reader, Codex reader             | Not changed: they are the terms of the review thread of #5387 that the issue answers                                                                                        |
| Reply | It did not say that #5421 is the opt-in issue that was asked for, and whether #5421 is an issue or a pull request had to be guessed                                                                                                                      | Claude reader, Codex reader             | Fixed: the reply says that it opened the opt-in issue as #5421                                                                                                              |
| Reply | The apology for the few days could go                                                                                                                                                                                                                    | Claude reader, Codex reader             | Fixed: cut                                                                                                                                                                  |
| Reply | The disclosure says nothing about #5421                                                                                                                                                                                                                  | Claude reader, Codex reader             | Declined: the disclosure is required (ADR-0030, Disclosure)                                                                                                                 |
| Reply | No factual error: the number, the starting point and the timing match. Codex left the disclosure to the author (MEDIUM) and noted the disclosure and the mention under the questions of ADR-0029 (LOW)                                                   | Codex fact, Opus fact                   | No change: the disclosure is required, and the author confirmed it with the approval                                                                                        |

The author approved both texts on 2026-12-22.

The issue was published at 01:01:27Z as [AxonIQ/AxonFramework#5421](https://github.com/AxonIQ/AxonFramework/issues/5421)
under the four headings of the feature request template, and read back equal to the text below.

Title: Kotlin: opt-in to tag a value class by its underlying value and load entities by it

<!-- prettier-ignore -->
````markdown
### Feature Description

A Kotlin application that identifies its entities by a value class, such as `@JvmInline value class DwellingId(val raw: String)`, would like its events tagged `dwellingId=xyz`, and an entity with that id to find them, without writing its own `toString()` or criteria.

This is the opt-in that came up in the [review of #5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4966347274). `RawBothSidesProbe5387Test` on the [probe/5387-review-probes](https://github.com/AxonIQ/AxonFramework/tree/probe/5387-review-probes) branch tries the loading side in `AnnotationBasedEventCriteriaResolver` and is a starting point.

### Current Behaviour

With the `AnnotationBasedKotlinTagResolver` of #5387, a value class without its own `toString()` is tagged with its default `toString()`, `dwellingId=DwellingId(raw=xyz)`. The key already names the type, so the value repeats it.

An entity loads its events by the `toString()` of its id. Read through `@InjectEntity(idProperty = ...)` with the value class as id type, that is `DwellingId(raw=xyz)` and matches. Read through `@TargetEntityId`, it is the underlying `xyz` and does not.

### Wanted Behaviour

An opt-in under which:

- `AnnotationBasedKotlinTagResolver` tags a value class without its own `toString()` with its underlying value, `dwellingId=xyz`;
- an entity whose id is such a value class loads its events by the same text, `xyz`, whichever way its id is read.

Without the opt-in nothing changes. Switching it on changes the tags of new events, as registering the resolver of #5387 does.

### Possible Workarounds

Override `toString()` of the value class to return the underlying value, as the guide in #5387 describes, or build the criteria of the entity with `@EventCriteriaBuilder`.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

The reply was posted at 01:04:08Z as
[review comment 5010200101](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5010200101) in the thread of
4966347274, and read back equal to the text below.

<!-- prettier-ignore -->
````markdown
@MateuszNaKodach Opened the opt-in issue as #5421, with `RawBothSidesProbe5387Test` as its starting point.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

The request of 2026-12-18 is answered (ADR-0030, Answers to maintainer responses), so step 3 of the Next steps of
2026-12-21 is done, and when to open the issue is no longer an open question.

State, read at 01:48Z on 2026-12-22: #5421 is open, with no label and no comment. The next step is the maintainers'
answer on #5421, which is answered as ADR-0030 says.

### Question of `smcvb` on AxonIQ/AxonFramework#5421 (2026-12-23)

At 09:01:51Z `smcvb` asked on #5421 in
[comment 7986459974](https://github.com/AxonIQ/AxonFramework/issues/5421#issuecomment-7986459974), quoted as data:

> Frankly, I am not sure what you're looking for, @aanbrn. Could you provide a Kotlin code sample of what you need to do
> today to make this work, and what you'd want it to do?

The issue now carries the label `Status: Information Required` and is assigned to the author.

Why the question arose: #5421 was opened at the request of MateuszNaKodach in the review of #5387, and its text leans on
context that `smcvb` does not have. It names `AnnotationBasedKotlinTagResolver` "of #5387" as if it existed, while #5387
is open and unmerged; it gives the review discussion as one link; and its only code is the declaration of the value
class.

The answer is two Kotlin samples that ran. A local probe in the clone of Axon Framework holds them: the local branch
`local/5421-reply-samples`, commit `2fc8151f90`, on top of the published head `241723f188` of #5387, never pushed. It
takes `AnnotationBasedEventCriteriaResolver` from the probe branch of MateuszNaKodach (`50db4a25e3`), whose unboxing of a
value class id is switched by a system property. Three sample files declare `DwellingId`, the event `DwellingBuilt` with
`@EventTag`, the command `BuildDwelling` with `@TargetEntityId`, the entity `Dwelling` and one command handler for each
way of reading the id: as plain value class, with `override fun toString() = raw`, and with one `@EventCriteriaBuilder`
that takes `Any` and maps both a `DwellingId` and its underlying `String` to the tag text. Ten cases each send the
command for `xyz` twice on a fresh in-memory store and count the events under both tag texts. The "wanted" cases
emulate the opt-in without changing any resolver: core's tag resolver stores the underlying value, and the unboxing
criteria load by it. The "core" cases register no Kotlin resolver.

The `@TargetEntityId` way cannot load an entity registered with `DwellingId` as its id type: the id arrives as the
underlying `String`, and the command fails with `MissingRepositoryException`. So the cases that read the id through
`@TargetEntityId` register the entity with `String`, and the `idProperty` cases with `DwellingId`.

Results of the run of record (all ten cases passed; "Second build" is the outcome of the second command for `xyz`):

| Case                        | Id read through   | Entity id type | Stored tag                          | Second build of the same id |
| --------------------------- | ----------------- | -------------- | ----------------------------------- | --------------------------- |
| `today-plain-target`        | `@TargetEntityId` | `String`       | `dwellingId=DwellingId(raw=xyz)`, 2 | accepted                    |
| `today-plain-idproperty`    | `idProperty`      | `DwellingId`   | `dwellingId=DwellingId(raw=xyz)`, 1 | rejected                    |
| `today-tostring-target`     | `@TargetEntityId` | `String`       | `dwellingId=xyz`, 1                 | rejected                    |
| `today-tostring-idproperty` | `idProperty`      | `DwellingId`   | `dwellingId=xyz`, 1                 | rejected                    |
| `today-criteria-target`     | `@TargetEntityId` | `String`       | `dwellingId=DwellingId(raw=xyz)`, 1 | rejected                    |
| `today-criteria-idproperty` | `idProperty`      | `DwellingId`   | `dwellingId=DwellingId(raw=xyz)`, 1 | rejected                    |
| `wanted-plain-target`       | `@TargetEntityId` | `String`       | `dwellingId=xyz`, 1                 | rejected                    |
| `wanted-plain-idproperty`   | `idProperty`      | `DwellingId`   | `dwellingId=xyz`, 1                 | rejected                    |
| `core-plain-target`         | `@TargetEntityId` | `String`       | `dwellingId=xyz`, 1                 | rejected                    |
| `core-plain-idproperty`     | `idProperty`      | `DwellingId`   | `dwellingId=xyz`, 2                 | accepted                    |

Every case matched the hypothesis of the plan. The two failures that the samples show today are `today-plain-target`,
where the entity does not see its own event and a second creation is accepted, and `core-plain-idproperty`, where core's
resolver stores `xyz` while the entity loads by `DwellingId(raw=xyz)`. The opt-in would make the plain declaration
behave as `wanted-plain-*` does. Both agree with the Current Behaviour of #5421 as published.

Draft reply:

<!-- prettier-ignore -->
````markdown
@smcvb, this comes from the [review of #5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4966347274), where @MateuszNaKodach suggested it and agreed to track it as an opt-in in its own issue.

`AnnotationBasedKotlinTagResolver` from #5387 tags an event property of a value class type with the `toString()` of the value class.

**Today** a value class id needs a `toString()` override, so that the tag holds the plain id:

```kotlin
@JvmInline
value class DwellingId(val raw: String) {
    override fun toString() = raw
}

data class DwellingBuilt(@EventTag val dwellingId: DwellingId)
```

`DwellingBuilt(DwellingId("xyz"))` is then tagged `dwellingId=xyz`. Without the override it is tagged `dwellingId=DwellingId(raw=xyz)`, so an entity whose command names the id with `@TargetEntityId` loads by `xyz` and never sees the event.

**What we would like** is an opt-in under which the plain value class is enough:

```kotlin
@JvmInline
value class DwellingId(val raw: String)

data class DwellingBuilt(@EventTag val dwellingId: DwellingId)
```

and `DwellingBuilt(DwellingId("xyz"))` is tagged `dwellingId=xyz`, as core's `AnnotationBasedTagResolver` already tags it.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Review findings of the first round and their dispositions:

| Finding                                                                                                       | Raised by                   | Disposition                                                                                                                                                                                                     |
| ------------------------------------------------------------------------------------------------------------- | --------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| The reply never says where the change lives, nor that core alone already makes the `@TargetEntityId` way work | Opus fact                   | Fixed: the pair of core and the Kotlin resolver comes right after the failure, and the wanted part names the tagging of the resolver and the default criteria                                                   |
| The opt-in was agreed by MateuszNaKodach, not suggested by him; he suggested tagging by the underlying value  | Opus fact                   | Fixed: the first sentence says so                                                                                                                                                                               |
| "Has to be registered with `String`" is too strong; repository selection uses assignability                   | Opus fact, Codex fact       | Fixed: "I register the entity with `String`"                                                                                                                                                                    |
| The criteria snippet does not say where it sits                                                               | Opus fact                   | Fixed: "in the companion object of `Dwelling`"                                                                                                                                                                  |
| The heading "What one writes today" sits over code that fails                                                 | Opus fact                   | Fixed: "What it takes today", over the working sample                                                                                                                                                           |
| Lead with the working sample, and give the wanted part its own Kotlin block and the registrations             | Codex fact (HIGH)           | Fixed: the first block is the working `toString()` sample, the registrations are named, the wanted part shows the plain value class                                                                             |
| Describe the opt-in as requested behaviour, for tagging and loading                                           | Codex fact                  | Fixed in the wanted paragraph                                                                                                                                                                                   |
| Cut the criteria workaround and the core aside                                                                | Codex fact, Claude reader   | Declined for the criteria: it is the other way the maintainer asked about ("what you need to do today"); the core aside is kept and moved, because Opus found it answers why the Kotlin resolver is used at all |
| Cut the review history and the approval line                                                                  | Codex fact                  | Declined: the origin answers why the issue exists, and the disclosure line is required                                                                                                                          |
| After the first paragraph the reader does not know what the opt-in does                                       | Claude reader, Codex reader | Fixed: the first sentence names tagging by the underlying value, the second paragraph says what the issue asks                                                                                                  |
| "#5421 builds on it" is unclear                                                                               | Claude reader, Codex reader | Fixed: "This issue asks for an opt-in for value classes without their own `toString()`"                                                                                                                         |
| Why `@TargetEntityId` yields a `String`, and the registrations, are missing                                   | Claude reader, Codex reader | Fixed: the field holds the underlying `String`; both `autodetected` registrations are named                                                                                                                     |
| What one would write to switch the opt-in on                                                                  | Claude reader, Codex reader | Answered: no API exists yet, so the reply describes the behaviour and names none                                                                                                                                |
| "So he may want to add to it" could go                                                                        | Claude reader               | Declined: the mention is intentional, so that MateuszNaKodach can confirm or add                                                                                                                                |
| The disclosure line could go                                                                                  | Codex reader                | Declined: required on every upstream text                                                                                                                                                                       |

Review findings of the second round (Opus and Codex fact passes on the revised draft, under the stopping rule: no third
round, minor findings are fixed in place or answered):

| Finding                                                                      | Raised by             | Disposition                                                                                                          |
| ---------------------------------------------------------------------------- | --------------------- | -------------------------------------------------------------------------------------------------------------------- |
| Say which part of the request is new in core                                 | Opus fact             | Fixed: the last sentence of the wanted part names the unwrapping in `AnnotationBasedEventCriteriaResolver`           |
| The criteria workaround keeps the tag the issue objects to                   | Opus fact, Codex fact | Fixed: the sentence says the tag stays `dwellingId=DwellingId(raw=xyz)`                                              |
| The first sentence assumes a pronoun                                         | Opus fact             | Fixed: the clause is cut; the mention already notifies MateuszNaKodach                                               |
| Present the opt-in as requested behaviour: both setups look for the same tag | Codex fact (HIGH)     | Fixed in wording: "so both setups look for `dwellingId=xyz`"; the samples and order are unchanged, so no third round |
| Show the registration in a code block                                        | Opus fact, Codex fact | Declined: both registrations are named in the prose, and a block would not be an excerpt of the code that ran        |
| Cut the criteria sample, the review history and the approval line            | Codex fact            | Declined as in the first round                                                                                       |
| Every fact matches the probe and the code                                    | Opus fact             | No change                                                                                                            |

The author found the reviewed draft hard to follow on 2026-12-23: its full sample, the registrations, the
`idProperty` way, the table of resolvers and the criteria workaround buried the point. At the author's decision the
reply shrank to the comparison of today and the wanted state; every remaining claim is one of the probe cases
`today-tostring-target`, `today-plain-target` and `core-plain-target`, so no third review round ran (stopping rule).
The rest stays in this record for a follow-up question.

Publication plan, for the author's decision (`change-outside-services`): one
`gh issue comment 5421 --repo AxonIQ/AxonFramework --body-file <file>`, whose file holds the text of the fence above byte
for byte, then a GET read-back of the new comment compared with that file, and nothing else. No label, edit of the issue
body, reaction or change of #5387.

State, read at 13:23Z on 2026-12-23: #5421 is open with the label `Status: Information Required` and one comment, the
question of `smcvb`; the only pull request updated since the search of 11:28Z, #5302, changes no tagging. The next step
is the author's decision on the reply; after publication, the maintainers' answer on #5421.

### Rewrite of AxonIQ/AxonFramework#5421 and the reply to `smcvb` (2026-12-24)

The short reply above was never posted. Working out the samples with the author showed that the problem behind #5421
had not been stated: value-class ids come in two kinds, one with its own `toString()` (a TypeID such as `CourseId`) and
one that only wraps its value (`DwellingId`), and the opt-in asks for one rule that serves both. It also showed where
`@TargetEntityId` fits. `AnnotationBasedEntityIdResolver` reads the annotated member with
`ReflectionUtils.getMemberValue`, not through the `PropertyAccessStrategy` that the Kotlin extension registers, so the
entity gets the underlying value. That is [UP-0005](0005-target-entity-id-value-classes.md) and
[AxonIQ/AxonFramework#3761](https://github.com/AxonIQ/AxonFramework/issues/3761), opened by `smcvb` himself. The
earlier drafts of this answer had missed that link.

Facts checked for the rewrite (local probes in the clone of Axon Framework at the head `241723f188` of #5387, never
pushed; GitHub read with GET requests only):

- The example of the Property access page of the Kotlin extension, `data class IssueCard(@get:TargetEntityId val
cardId: CardId)`, gives the entity `String x` through `@TargetEntityId` and `CardId(value=x)` through
  `@InjectEntity(idProperty = "cardId")` (probe `TargetEntityIdProbeTest`); the annotation on the property gives the
  same.
- A `CourseId` with its own `toString()` read through `idProperty`, with the entity registered with `CourseId` and the
  Kotlin resolver registered, is tagged and loaded as `course=course-<uuid>`, and a second creation is rejected; read
  through `@TargetEntityId` with the entity registered with `UUID`, it is loaded as `course=<uuid>` and a second
  creation is accepted (probes of the Opus fact pass, `CourseIdReviewProbeTest`).
- Under the opt-in, a plain wrapper through `@TargetEntityId` already matches (`wanted-plain-target` above), so the
  opt-in does not depend on #3761 as a whole; only an id with its own `toString()` through `@TargetEntityId` does, as it
  does under #5387 today.
- The rule is implementable: read with `kotlin-metadata-jvm` 2.5.0, an own `toString()` of a value class or data class
  has the kind `DECLARATION` and the generated one `SYNTHESIZED`, while Java reflection and the public `kotlin-reflect`
  API show both alike. The Kotlin extension depends on `kotlin-reflect` only, so an implementation would add
  `kotlin-metadata-jvm`.
- Fixing #3761 changes the id type an entity is registered with for `@TargetEntityId`, and with core's tag resolver the
  underlying value is what matches today's tags. Both belong to #3761 and are not part of these texts.

At the author's decision, the title and the body of #5421 are replaced and one comment answers `smcvb`. The texts do not
propose closing #5421 and do not fold it into #3761 or #5387: #5387 fixes a defect now, #3761 is a defect of its own,
and the opt-in can follow either.

New title:

<!-- prettier-ignore -->
```text
Kotlin: opt-in to tag a value class without its own `toString()` by its underlying value, and load entities by the same rule
```

New body:

<!-- prettier-ignore -->
````markdown
### Feature Description

With `AnnotationBasedKotlinTagResolver` from #5387, an event property whose type is a Kotlin value class is tagged with the `toString()` of that value class. Value-class ids come in two kinds:

```kotlin
// An id with its own text form
@JvmInline
value class CourseId(val uuid: UUID) {
    override fun toString() = "course-$uuid"
}

// An id that only wraps its value
@JvmInline
value class DwellingId(val raw: String)

data class CourseCreated(@EventTag(key = "course") val courseId: CourseId)

data class DwellingBuilt(@EventTag val dwellingId: DwellingId)

@EventSourcedEntity(tagKey = "course")
class Course

@EventSourcedEntity(tagKey = "dwellingId")
class Dwelling
```

This issue asks for one rule that serves both kinds without a `toString()` override in each id class that only wraps its value: a value class with its own `toString()` is written as that text, and a value class without it as its underlying value, both when an event is tagged and when an entity loads its events by its id. It is the opt-in that came up in the [review of #5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4966347274).

### Current Behaviour

| Event | Tag |
| --- | --- |
| `CourseCreated(CourseId(uuid))` | `course=course-<uuid>` |
| `DwellingBuilt(DwellingId("xyz"))` | `dwellingId=DwellingId(raw=xyz)` |

The second tag is the `toString()` that Kotlin generates, which repeats the type that the key already names.

### Wanted Behaviour

An opt-in under which:

| Event | Tag |
| --- | --- |
| `CourseCreated(CourseId(uuid))` | `course=course-<uuid>` |
| `DwellingBuilt(DwellingId("xyz"))` | `dwellingId=xyz` |

and an entity loads its events by the same rule: a `Course` looks for `course=course-<uuid>`, a `Dwelling` for `dwellingId=xyz`. Without the opt-in nothing changes. Switching it on changes the tags of new events, as registering the resolver of #5387 does; events stored before keep their tags.

### Possible Workarounds

Add `override fun toString() = raw` to every value class that only wraps its value, as the guide in #5387 describes.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Reply to `smcvb`:

<!-- prettier-ignore -->
````markdown
@smcvb, thanks for asking. I rewrote the description around a Kotlin sample of both kinds of ids, today and with the opt-in.

Writing it also showed how this relates to your #3761. By default, an entity loads its events by the `toString()` of the id it gets from the command, and with `@TargetEntityId` it gets the underlying value, not the value class:

```kotlin
data class CreateCourse(@TargetEntityId val courseId: CourseId)
```

With `Course` registered with `UUID` as its id type, the entity gets the bare `UUID` and looks for `course=<uuid>`, while the resolver of #5387 tags `course=course-<uuid>`, so the entity misses its events. That is #3761: `AnnotationBasedEntityIdResolver` reads the annotated member directly, not through the `PropertyAccessStrategy` that the Kotlin extension registers.

Through `@InjectEntity(idProperty = ...)` the opt-in serves both kinds of ids. Through `@TargetEntityId` it serves a `DwellingId`, whose `xyz` is the tag it would write, while a `CourseId` needs #3761 first, as it does with #5387 today.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Three review rounds ran on 2026-12-23 and 2026-12-24, each with the Opus and Codex fact passes and the Opus and Codex
reader passes. Their findings and dispositions:

| Round          | Finding                                                                                             | Raised by                           | Disposition                                                                               |
| -------------- | --------------------------------------------------------------------------------------------------- | ----------------------------------- | ----------------------------------------------------------------------------------------- |
| 1 (reply only) | The proposal to close #5421 drops the shorter tag that MateuszNaKodach asked for                    | Opus fact, Codex fact               | Fixed: the body states the opt-in as one rule, and the texts no longer propose closing    |
| 1              | Fixing #3761 changes the registered id type and breaks users of core's tag resolver                 | Opus fact, Codex fact               | Recorded above; left to #3761                                                             |
| 1              | The opt-in's unwrapping on the loading side is already part of the request                          | Opus fact                           | Fixed: the body asks for both sides                                                       |
| 2              | "The opt-in can only follow #3761" is not accurate: a plain wrapper works through `@TargetEntityId` | Opus fact, Codex fact, both readers | Fixed: the comment names the one case that needs #3761                                    |
| 2              | `@EventCriteriaBuilder` does not give `dwellingId=xyz`                                              | Opus fact, Codex fact               | Fixed: removed from the workarounds                                                       |
| 2              | The sample has no entity and no `tagKey`                                                            | Opus fact, Codex fact               | Fixed: both entities with their `tagKey`                                                  |
| 2              | The renaming consequence of the generated tag                                                       | Author                              | Cut at the author's decision                                                              |
| 2              | Telling an own `toString()` from the generated one may not be possible                              | Opus fact                           | Probed: possible through Kotlin metadata, see above                                       |
| 3              | The body's paragraph on the two id paths is broader than the facts and repeats the comment          | Opus fact, Codex fact, Opus reader  | Fixed: the paragraph is cut, the comment keeps the precise form                           |
| 3              | The metadata sentence is an implementation detail                                                   | Opus fact, Codex fact, Opus reader  | Fixed: cut from the body, kept here                                                       |
| 3              | The workaround appears twice                                                                        | Opus fact, Codex fact, both readers | Fixed: once, as code                                                                      |
| 3              | The `CreateCourse` miss holds only with `Course` registered with `UUID`                             | Codex fact, Opus fact               | Fixed: the comment says so                                                                |
| 3              | What happens to a `DwellingId` through `@TargetEntityId`                                            | Opus fact, both readers             | Fixed: the last paragraph of the comment                                                  |
| 3              | The loading rule holds only for the default criteria                                                | Opus fact, Codex fact               | Fixed: "By default"                                                                       |
| 3              | What happens to events stored before the switch                                                     | Codex fact, Codex reader            | Fixed: "events stored before keep their tags"                                             |
| 3              | The second table repeats the `CourseId` row                                                         | Opus reader                         | Declined: the row shows that this kind keeps its text                                     |
| 3              | Cut the cause sentence and the review link                                                          | Codex fact, Opus reader             | Declined: the cause ties the sample to #3761, the link answers where the opt-in came from |

Publication plan, approved by the author on 2026-12-24 (`change-outside-services`): replace the title and the body of
#5421 with `gh issue edit 5421 --repo AxonIQ/AxonFramework --title <title> --body-file <file>`, post the reply with
`gh issue comment 5421 --repo AxonIQ/AxonFramework --body-file <file>`, each file holding the fence above byte for
byte, then read both back with GET requests and compare them with the files. No label, reaction or change of #5387 or
#3761.

State, read at the start of 2026-12-24: #5421 is open with the label `Status: Information Required` and one comment,
the question of `smcvb`; #3761 is open in the milestone Release 5.7.0; #5387 is open at the head `241723f188`.

Published on 2026-12-23 at 17:31Z (UTC): the title and the body of #5421 were replaced, and the reply is
[comment 8002265251](https://github.com/AxonIQ/AxonFramework/issues/5421#issuecomment-8002265251). A GET read-back
matched the approved texts. The next step is the maintainers' answer on #5421. It came on 2026-12-24 (section "Answer to
`smcvb` on AxonIQ/AxonFramework#5421").

### Probes of the two faces of a value-class id and the course agreed (2026-12-24)

After the publication the author asked where the misses come from at all. Local probes in the clone of Axon Framework
answered it, on the head `241723f188` of #5387 with core's own criteria (the unboxing of the probe branch switched off),
never pushed. The samples are `CourseId` over a `UUID` with an own `toString()` (`course-<uuid>`) and `DwellingId` over a
`String` with the generated one.

The root cause is inlining. On the JVM a value class has two faces: the unboxed value where the type is known
statically (fields, parameters, getters) and the boxed object where it is not (collections, generic and nullable
positions, `Any`). Java reflection reads the unboxed face: core's `AnnotationBasedTagResolver` and the
`@TargetEntityId` resolver (#3761). The boxed face comes from `idProperty`, whose `KotlinReflectPropertyAccessStrategy`
boxes again, from user code and criteria builders, and from a `List<CourseId>`. Default criteria take
`id.toString()`, so whenever the two faces print differently, writing and loading use different tag texts and the
lookup misses without an error. A `List<CourseId>` property is tagged `course_<uuid>` by core while a scalar one is
tagged `<uuid>`.

"Seen" means that the second command for the same id finds the first event and is rejected:

| Setup                                                  | `CourseId`, `@TargetEntityId` | `CourseId`, `idProperty` | `DwellingId`, `@TargetEntityId` | `DwellingId`, `idProperty` |
| ------------------------------------------------------ | ----------------------------- | ------------------------ | ------------------------------- | -------------------------- |
| Core today                                             | seen                          | missed                   | seen                            | missed                     |
| #5387 as published                                     | missed (#3761)                | seen                     | missed                          | seen                       |
| The rule of #5421 on both sides                        | missed (#3761)                | seen                     | seen                            | seen                       |
| Java records instead of value classes, core unchanged  | seen                          | seen                     | seen                            | seen                       |
| #5387 plus a boxing `@TargetEntityId` (emulated #3761) | seen                          | seen                     | seen                            | seen                       |

So correctness needs only what a Java id has for free: the same object everywhere. #5387 (or the hook of forum topic 6865) boxes on the writing side and #3761 on the loading side; no rule and no extension point of the criteria is
needed. The probe found that a criteria extension point in core works too, but the parity makes it unnecessary.

Upgrade compatibility, with events stored by core today through `@TargetEntityId` and the same command sent again after
the upgrade on the same store:

| Upgrade                     | `DwellingId`, stored `xyz` | `CourseId`, stored `<uuid>` |
| --------------------------- | -------------------------- | --------------------------- |
| #3761 only                  | missed                     | missed                      |
| #5387 and #3761             | missed                     | missed                      |
| #3761 and the rule of #5421 | seen                       | missed                      |

The convention that the maintainers already use settles the wrappers. The Axoniq Kotlin demo
(`university-demo-kotlin`, `shared/ids/CourseId.kt`) declares its ids as `@JvmInline value class CourseId(val value:
String)` with `override fun toString() = value`, and the comment of `jangalinski` on #3761 names that override as the
known limitation. With it both faces print the same text. A probe of such a `DemoId` saw the event stored by core under
every upgrade (#5387, #3761, both) and on both paths, and the tag stayed `xyz`. Only a wrapper without an own
`toString()` breaks under #3761, and it already misses through `idProperty` today; an id with an own text, as the
TypeIDs of this repository, changes its tag by design and needs a migration note.

So #5421 is an optional convenience: it takes the demo convention into the framework so that a wrapper needs no
override. It is no condition of correctness, nor of compatibility for users who follow the convention.

The course agreed with the author on 2026-12-24:

- #5387 moves to the hook of forum topic 6865 after #5392 merges, as promised there, and its guide names the
  convention of the demo: the text of an id is its `toString()`, and a wrapper overrides it with its value.
- #5421 waits for the answer of `smcvb`. Then a short reply frames it as the demo convention taken into the framework
  and proposes closing it if the maintainers prefer to keep the convention. Superseded on 2026-12-26: the reply does
  neither and puts the decision off (section "Answer to `smcvb` on AxonIQ/AxonFramework#5421").
- #3761 stays with `smcvb`.
- The forum promises stand: the documentation and test pull request and the five issues after #5392.

The answer to `smcvb` on #5421 was planned to carry two findings that the published texts of 2026-12-23 lack. The answer
of 2026-12-26 carries neither:

- #3761 alone silently breaks applications that work today. A wrapper without its own `toString()` that is read through
  `@TargetEntityId` is stored and looked up as `xyz` by core; once #3761 boxes the id, the entity looks for
  `DwellingId(raw=xyz)`, misses its stored events and lets duplicates through (the compatibility table above). The
  override of the demo or the rule of #5421 prevents it. The plan to send this to `smcvb` as a separate warning is
  superseded (section "Comment on AxonIQ/AxonFramework#3761 that was not posted").
- #5421 is the convention of the Axoniq Kotlin demo, `override fun toString() = value`, taken into the framework. Naming
  the demo answers the question of `smcvb` on what the issue is after, in the maintainers' own example.

A side finding is a todo of its own: `KotlinReflectPropertyAccessStrategy` throws `NullPointerException` for a Java
class instead of returning `null`, so `idProperty` on Java commands may fail when the Kotlin extension is on the
classpath; it is checked end to end before any report. Settled on 2026-12-26: #4995 had fixed it on `main` on
2026-12-21, so nothing is reported. The completed todo
`.planning/todos/completed/2026-12-24-check-and-report-the-kotlin-property-access-strategy-failure.md` holds the
evidence.

### Comment on AxonIQ/AxonFramework#3761 that was not posted (2026-12-24)

The first of the two findings was also drafted as a comment on
[AxonIQ/AxonFramework#3761](https://github.com/AxonIQ/AxonFramework/issues/3761). At 09:07Z on 2026-12-24 the author
objected to posting it now: `smcvb` opened the issue, knows the problem and has not started on it, so a comment that
speculates about one possible solution would be noise. It was not posted.

The session agreed and proposed a condition: once #3761 has a pull request or a started design, the probe runs on it, and
a comment follows only when entities miss their stored events. The author did not object, so the condition is a proposal
of the session and not a decision of the author. The todo
`2026-12-26-check-a-pull-request-for-axonframework-3761-against-stored-t.md` holds it since 2026-12-26.
On that day #3761 is open in the milestone Release 5.7.0, with no assignee, no pull request and no comment since
2025-10-13.

The last draft, version 8, unpublished. The fact passes of Opus and Codex ran on versions 2, 4 and 7, and none on this
one:

<!-- prettier-ignore -->
````markdown
I emulated the change this issue asks for, and with the default tag resolver an entity no longer finds its own events, so a duplicate command goes through.

What I ran: an id resolver that reads the `@TargetEntityId` member through the `PropertyAccessStrategy`, and `Dwelling` registered with `DwellingId` as its id type, so the entity gets the value class itself:

```kotlin
@JvmInline
value class DwellingId(val raw: String)

data class BuildDwelling(@TargetEntityId val dwellingId: DwellingId)

data class DwellingBuilt(@EventTag val dwellingId: DwellingId)

@EventSourcedEntity(tagKey = "dwellingId")
class Dwelling
```

The handler of `BuildDwelling` rejects the command when the dwelling already exists. I made two runs, each on an empty event store, and sent `BuildDwelling(DwellingId("xyz"))` twice in each:

- Today's resolver, with `String` as the id type: accepted, then rejected, as expected. The event is tagged `dwellingId=xyz`, and the entity gets `"xyz"` and looks for the same tag.
- The emulated change: accepted twice, so the dwelling is built twice. The event is still tagged `dwellingId=xyz`, because the tag resolver still reads the unwrapped value, but the entity now gets `DwellingId("xyz")` and the default criteria look for its `toString()`, `dwellingId=DwellingId(raw=xyz)`.

With the Kotlin tag resolver proposed in pull request #5387 as well, the event is tagged `dwellingId=DwellingId(raw=xyz)`, so the second command is rejected again. Events stored before switching to it keep the tag `dwellingId=xyz`, though, and the entity misses them.

So the change alone breaks an application whose value-class id does not return the raw value from `toString()` (an id with `override fun toString() = raw` keeps working), and even together with #5387 such an application needs a way to still find the events it has already stored.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

The probes behind it ran on the head `241723f188` of #5387 with the default criteria of core, on an in-memory store,
with the same command sent twice. The table shows the runs with the tag resolver of core. What the draft says about
#5387 comes from runs with the resolver of #5387. The emulation of #3761 is an `EntityIdResolver` that finds the field
with `@TargetEntityId` and reads it through `PropertyAccessStrategy`, with the entity registered with the value class as
its id type:

| `toString()` of the id | Core today         | #3761 emulated     | Events stored with the emulation |
| ---------------------- | ------------------ | ------------------ | -------------------------------- |
| Generated by Kotlin    | accepted, rejected | accepted, accepted | two, tagged `dwellingId=xyz`     |
| `raw`                  | accepted, rejected | accepted, rejected | one, tagged `dwellingId=xyz`     |
| `"dwelling-$raw"`      | accepted, rejected | accepted, accepted | two, tagged `dwellingId=xyz`     |

Three more facts for a later comment:

- An entity that stays registered with `String` and is loaded through `@InjectEntity` fails with
  `MissingRepositoryException` on every command once the id arrives as the value class. So even an id whose `toString()`
  returns `raw` needs a new registration.
- An event that core stored today for an id whose `toString()` returns `raw` is found after the change, with and without
  #5387.
- The last paragraph of the draft claims too much, because it holds for the default criteria only. An entity whose
  `@EventCriteriaBuilder` matches the stored tag as well still finds its events (next section).

### Two ideas of 2026-12-24 that were probed and not proposed

Both came up in the work on #3761 and #5421.

**The opt-in of #5387 could cover `@TargetEntityId` too.** An id resolver in the Kotlin extension that returns the value
class, together with the tag resolver of #5387, makes all nine probed cases work: three kinds of ids (with the
`toString()` that Kotlin generates, with one that returns the value and with one that adds a prefix), each through a
plain `@InjectEntity`, through `idProperty` and through a handler inside the entity. Its price:

- **Wiring.** A default id resolver for the whole configuration, `EntityIdResolverDefinition`, exists only for handlers
  inside the entity. A plain `@InjectEntity` takes its resolver from the annotation, so the probe wraps the parameter
  resolver factory of core. It would be cleaner when `InjectEntityParameterResolverFactory` asked the configuration for a
  default too; that was not probed.
- **Registration.** The entity has to be registered with the value class. Otherwise the application starts, and a handler
  that loads the entity through `@InjectEntity` fails on its first command with `MissingRepositoryException`.
- **Stored events.** They are found only when `toString()` returns the underlying value, or through an
  `@EventCriteriaBuilder` that takes `Any` and matches the old and the new tag. A builder that takes the value class is
  skipped without an error.
- **Size.** The candidate code has 84 lines. The estimate for an upstream change is 200 to 260 lines and 15 to 25 tests.
  Spring and Spring Boot were not probed.

**A value class without its own `toString()` could fail early.** Neither place for such a check is exact:

- When the entity is registered, the check finds an id read through `idProperty` that misses its events with core. It
  also blocks the same setup with #5387, which works, and does not see an id read through `@TargetEntityId`, which misses
  its events with #5387.
- Inside the resolver of #5387 the check finds that last case, but it also blocks the setup that works and rejects a tag
  that no entity reads.

Not probed: when the check would run under Spring Boot, a custom `criteriaResolverDefinition`, a declarative module, and
an entity registered with the value class whose id still arrives through `@TargetEntityId` as the underlying value.

### Review of AxonIQ/AxonFramework#5387 before its rework (2026-12-26)

The pull request was reviewed at `241723f188` by the rules of the skill `contribute-to-axoniq`. Nothing was changed or
published, because the move to the `protected` hook in core, planned for the time after the merge of #5392, was to
replace most of the code. The rework of 2026-12-28 took these findings in:

- **It drifts from core once #5392 merges.** A probe with both branches merged showed two differences: the Kotlin
  resolver reads a tagged property twice, so a property that changes its value gives two tags, and an `Iterable` that can
  be traversed only once fails with a `KotlinTagResolutionException` when it has two keys. The hook removes both.
- **It rejects what core tags:** enum entries and `@JvmExposeBoxed` getters.
- **It is large.** About 158 lines of code, where the hook needs about 40.
- **Its texts are long.** The guide section has about 540 words with 20 AsciiDoc lines over 120 characters, and the
  description about 680 words. The description was replaced on the same day (next section). The guide section was
  rewritten with the code.

Its 44 tests pass, and the build of the guide reports no error on the pages of the pull request.

### New description of AxonIQ/AxonFramework#5387 (2026-12-26)

The description was replaced at 06:27Z on 2026-12-26, after the author approved the text. The code stayed at
`241723f188`. It described the resolver before the hook, so the body of 2026-12-31 replaces it here too (last section of
this record).

Two gaps were found while it was written, and the rework closed both. The guide did not say that a command handler
inside the entity has no `@InjectEntity` parameter and needs another way to read the id, and no test covered the getter
that `@JvmExposeBoxed` adds.

### Answer to `smcvb` on AxonIQ/AxonFramework#5421 (2026-12-26)

At 08:08:18Z on 2026-12-24 `smcvb` answered the rewritten issue in
[comment 8026038696](https://github.com/AxonIQ/AxonFramework/issues/5421#issuecomment-8026038696): it gets priority 4,
because the workaround is easy and the scope slim, the team has no time for it soon, and a contribution is welcome. The
issue carries the label `Priority 4: Would`, is in the milestone Release 5.8.0 and stays assigned to the author.

The answer was posted at 07:02:06Z on 2026-12-26, after the approval of the author, as
[comment 8087164645](https://github.com/AxonIQ/AxonFramework/issues/5421#issuecomment-8087164645), and read back equal:

<!-- prettier-ignore -->
````markdown
@smcvb, thanks, that priority makes sense to me. I won't open a PR for this now.

I'd first like to finish #5387 and see how #3761 turns out. After that it's easier to judge whether this is still worth a PR. If the `toString()` override is good enough in practice, I'll suggest closing the issue instead.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Four rounds of the fact and reader passes ran on earlier versions. After them the text was shortened, and the clause that
repeated our comment of 2026-12-23 went. The final text had no independent pass, which the author knew when approving it.

Next: once #5387 is merged and #3761 is settled, decide whether #5421 gets a pull request or a proposal to close it.
MateuszNaKodach asked for the issue, so a proposal to close it concerns MateuszNaKodach as well.

### Rework of AxonIQ/AxonFramework#5387 after the review of `smcvb` (2026-12-28 and 2026-12-29)

On 2026-12-28 `smcvb` [requested
changes](https://github.com/AxonIQ/AxonFramework/pull/5387#pullrequestreview-6241476619), gave the pull request its
current title and moved it with the issue to the milestone Release 5.6.0, because the development of 5.5.0 stops soon
([comment](https://github.com/AxonIQ/AxonFramework/pull/5387#issuecomment-8157232944)).

The rework is `50420a8bbf`, on the merge `f6479aa948` of upstream `main` at `cb1a4df1a1`. It was pushed on 2026-12-29
with the answers and a new body. The resolver now extends `AnnotationBasedTagResolver` and overrides two methods of it.
The section Contract says what that means for the tags.

| Comment                                                                                                                                                                                                                                                    | Answer                                                                                                                                                                                                                                                                                         |
| ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `smcvb`, [4841440457](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4841440457) and [5076250029](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5076250029): reuse `AnnotationBasedTagResolver` through `protected` methods | [Done](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080442841) with `readValue` and `defaultKeyOf`                                                                                                                                                                           |
| `smcvb`, [5075561327](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5075561327): it is dangerous to build on the mangling if it is no public contract                                                                                      | [Changed](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080442995): Kotlin documents only [the form `<name>-<hashcode>`](https://kotlinlang.org/docs/inline-classes.html#mangling), so the resolver finds the hash through the Kotlin name of the member, whatever its length |
| `smcvb`, [4841440483](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4841440483): `box-impl` is no documented contract                                                                                                                      | [Kept](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080443238), for the reasons below the table. When it is missing, the message names the member and the value class                                                                                                        |
| `smcvb`, [5076174556](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5076174556): reuse `TagResolutionException`                                                                                                                            | [Done](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080443417): `KotlinTagResolutionException` is gone                                                                                                                                                                       |
| `smcvb`, [5075561199](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5075561199): shorten the documentation of the class                                                                                                                    | [Done](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080443575)                                                                                                                                                                                                               |
| `smcvb`, [4841440512](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4841440512): the guide starts with edge cases                                                                                                                          | [Rewritten](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080443788): first what the resolver does, then the registration and what to know before switching                                                                                                                   |
| MateuszNaKodach, [4955430429](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4955430429): the hook in core                                                                                                                                  | [Done](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080444010) as sketched there, except for the key of an `internal` member and the class that the cache hangs on                                                                                                           |
| MateuszNaKodach, [4955430630](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r4955430630): tag what core tags                                                                                                                                | [Done](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080444227) for an enum entry, which #5432 is about, and for the getter of `@JvmExposeBoxed`                                                                                                                              |

The first answer on `box-impl` called the method undocumented and kept it because compiled code of other libraries calls
it too. The [reply of 2026-12-29](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5084410954) corrects the
first point: the KEEP document on inline classes lists it, and `kotlin-reflect` looks it up by the same name. The reply
also reports that the resolver failed on full value classes, which `c74a511d22` of the same day fixes.

Checks of `50420a8bbf`:

- The full build with the integration tests passes. One unstable test of the messaging module,
  `AxonTimeLimitedTaskTest`, passed when it ran again. The CI passes on JDK 21 and 25.
- The 894 tests of the two modules pass. They leave the message for a missing `box-impl` uncovered, and two branches for
  `null` that the compiler rules out.
- The Javadoc check and the build of the guide report only what they reported before. Qodana reports only test fixtures,
  which the author accepted.
- Codex and Opus reviewed a local version, `dba82b406a`, and the author waived a repeat. Besides the defect of run 26 of
  the local CodeRabbit review, two defects in rare cases were fixed with a test: a `@JvmName` that lost a part although
  it holds no hash, and an event `object` with a `@JvmStatic` getter that failed even for a `String`.

Checks of `c74a511d22`: Opus reviewed the patch before its first commit, and Codex reviewed `77ced6d40f`, a local
version whose files differ only in a comment. The author approved the commit and the reply, and the CI passes on
JDK 21 and 25.

At 23:50Z on 2026-12-29 the pull request took in [#5439](https://github.com/AxonIQ/AxonFramework/pull/5439), which
fixes the five issues of [UP-0032](0032-tag-resolver-contract.md), with the merge `bd0fd6774c` of upstream `main` at
`04b3deade8`. The fixes reach the Kotlin resolver through core. `88e376f211` adds arrays and `Optional`s to what the
documentation says about a value class that only wraps its value, and a test with an `Optional`. One sentence of the
body changed, because the fix for arrays is no longer a later one.

Checks of the push:

- The tests of the core resolver and of the Kotlin extension pass on `a1cde6a799`, a local version of `88e376f211` with
  the same files, and the samples compile. The CI passes on JDK 21 and 25.
- The Javadoc check and the build of the guide report nothing new. Qodana ran on the merge and reports what it reported
  before it.
- Opus and Codex reviewed the merge, before `88e376f211`. The author waived a repeat of these reviews and of Qodana for
  that commit.

MateuszNaKodach [approved `88e376f211`](https://github.com/AxonIQ/AxonFramework/pull/5387#pullrequestreview-6567656522)
at 23:07:07Z on 2026-12-30, after a test in a Kotlin sample application with the resolver registered as a `TagResolver`
bean. The stored tags of its value class events stay the same.

### Review of AxonIQ/AxonFramework#5387 by `smcvb` (2026-12-31)

`smcvb` [requested changes](https://github.com/AxonIQ/AxonFramework/pull/5387#pullrequestreview-6572244689) at
09:24:25Z, on `88e376f211`, with "some, I assume, final concerns". `b87991de24`, on the merge `c5f03d03eb` of upstream
`main` at `d94d8f7273`, answers them. It was pushed with the replies and a new body at 12:28Z on the same day.

- **[The cache](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5107596327).** The resolver kept its
  own cache in a `ClassValue`. `smcvb` passed on the worry that it keeps the payload classes loaded, and had expected
  the base class to own the cache. [Done](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5109119685):
  the base class asks `valueReaderOf` once for each tagged member and keeps the answer in the cache it has. The reply
  also says that a small program on JDK 21 and 25 unloaded the class with the `ClassValue`, but not with a plain map.
- **[The guide](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5107720664).** The remark that the
  criteria for a migration do not help with an aggregate-based engine was too short.
  [Explained](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5109119919), with a link to the engines.
- **[Spring in the KDoc](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5107770535).**
  [Removed](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5109120160).
- **[A place for the reflection methods](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5107817050).**
  [Moved](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5109120378) to `common/reflect.kt`, as the
  `internal` functions `boxMethod` and `mangledPart`.

The hook is one method that returns a function, and not `readValue` with a second method for the lookup, because the
base class would then hold a result that it does not understand. A [second
reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5109265153) on the cache, at 12:50:45Z, says why
the base class could not cache with `readValue`. The first one asks MateuszNaKodach, who sketched `readValue`, whether
the new hook still looks good.

The checks:

- On `3bb81863ae`, a local version, the full build with the integration tests passes, the tests cover all new code, and
  the samples compile. The Javadoc check and the build of the guide report nothing new. Qodana reports only test code,
  with one new kind of finding: `@JvmInline` has no effect in the Java class `WithoutBoxMethod`. The author accepted it
  for this pull request.
- `b87991de24` differs from it only in tests, comments and the commit message, so only the tests and the checks that
  these touch ran again. The author agreed to leave out the rest.
- The CI passes on JDK 21 and 25. The public CodeRabbit review was skipped.

Opus and Codex reviewed the change and the texts on local versions, last on `3bb81863ae`. Fixed:

- The body said that the entity loads empty without an error. A required entity that is not found rejects the command.
- The description of the lookup promised more than it did, and the guide did not say what goes wrong in a migration.
- The commit message did not name the wrong tag of run 32.

Declined: a rewrite of the section Verification of the body, and a doubt about the order in which an engine returns the
events of two tags, because every Axon engine with several tags per event keeps the stored order.

The author asked `smcvb` and MateuszNaKodach for a new review at 12:52Z on 2026-12-31. The next section holds what
followed.

The published title and body, last edited at 12:28:40Z on 2026-12-31 and read back on 2027-01-01, without the notes that
CodeRabbit keeps at its end:

Title: [#5328] Add `AnnotationBasedKotlinTagResolver` for Kotlin `value` class tag resolution

<!-- prettier-ignore -->
````markdown
Resolves #5328

When a Kotlin application uses a value class as the id of an entity and tags its events with it, criteria built from that value class may not find these events: the entity is then loaded without them, and its commands are decided on the wrong state or rejected because the entity is not found. This PR adds an opt-in tag resolver to the Kotlin extension that tags the value class itself, so the criteria match. For that, `AnnotationBasedTagResolver` in core gets two `protected` methods, and its own tags stay the same.

## Problem

```kotlin
@JvmInline
value class CourseId(val uuid: UUID) {
    override fun toString() = "course-$uuid"
}

data class CourseCreated(@EventTag(key = "course") val courseId: CourseId)
```

Kotlin usually compiles a value class away, so the JVM field of `courseId` holds the plain `UUID`. `AnnotationBasedTagResolver` reads that field, while criteria built from the value class use its `toString()`. When the two texts differ, as here, the event and the criteria disagree:

| | Tag |
|---|---|
| Stored with the event | `course=<uuid>` |
| Criteria with `Tag.of("course", courseId.toString())` | `course=course-<uuid>` |

Whether an entity with `tagKey = "course"` uses such criteria depends on how its id is read. One way matches the tag today, the other does not:

- With `@TargetEntityId` on a property of the command, Axon reads the plain `UUID`, which is then also the id type of the entity. The default criteria hold `course=<uuid>` and match today.
- With `@InjectEntity(idProperty = "courseId")` on a parameter of the command handler, Axon reads the property through Kotlin reflection and gets the value class, with `CourseId` as the id type. The default criteria hold `course=course-<uuid>` and do not match. The same goes for criteria that the application builds from the value class itself.

## Solution

With `AnnotationBasedKotlinTagResolver` both sides are `course=course-<uuid>`:

```kotlin
EventSourcingConfigurer.create()
    .registerTagResolver { AnnotationBasedKotlinTagResolver() }
```

The resolver extends `AnnotationBasedTagResolver` and changes two things:

- **Value:** a property of a value class type, or a function that returns one, is tagged with the `toString()` of the value class. A value class that only wraps a list gives one tag for the whole list, where core gives one tag per item. A value class that is an `Iterable` or a `Map` itself still gives one tag per item.
- **Default key:** Kotlin usually adds a hash to the JVM name of a getter or function that returns a value class. When such a getter is tagged without a key (`@get:EventTag val courseId: CourseId`), the key is `courseId` instead of `courseId-<hash>`.

Everything else comes from core, so a fix there, such as a tag for each element of an array (#5433), reaches the Kotlin resolver too.

The two new methods in core are the hook for this: `valueReaderOf` returns the function that reads the value of a tagged member, and `defaultKeyOf` returns its default key. By default they do what core does today. Core calls both when it first sees an event type, and caches the results.

## What to know before switching

- **Stored events keep their tags.** Only new events get the new tags, so the resolver is never registered automatically. Register it before the first event is stored, or migrate the stored events when you switch.
- **`@TargetEntityId` can stop matching.** It still reads the plain `UUID`, while new events are tagged with the value class. An entity with the default criteria then no longer finds its new events, and a second creation command for the same id can be accepted. There are two ways to prevent this:
  - **Read the id as the value class.** Register the entity with `CourseId` as its id type, and read the id with `@InjectEntity(idProperty = "courseId")`, or with a `PropertyBasedEntityIdResolver` for a command handler inside the entity.
  - **Tag the plain value.** Let `CourseId.toString()` return only the `UUID`, without the `course-` prefix.

  #3761 asks for `@TargetEntityId` to support value classes, which would remove this limitation.
- **An event that is itself a value class can still fail.** Kotlin compiles a computed property of such an event to a method with a parameter, and core rejects a tagged method with parameters, as it does today.

## Verification

The tests cover the value class cases, compare the resolver with `AnnotationBasedTagResolver` on other members, and store and source an event through `EventSourcingConfigurer`. A test in core covers a subclass that overrides both methods.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Approval of AxonIQ/AxonFramework#5387 by MateuszNaKodach (2027-01-01)

MateuszNaKodach [approved](https://github.com/AxonIQ/AxonFramework/pull/5387#pullrequestreview-6583265748) the head
`b87991de24` at 12:19:58Z. The new hook [still looks
good](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5116492543): the Kotlin sample application of
MateuszNaKodach stores the same tags as before on Axon Server and on PostgreSQL.

One optional [remark](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5116492646) concerned the Javadoc of
`valueReaderOf`. Threads that meet a new payload type at the same time can each call the method, and the returned
function stays in memory as long as the type is loaded, with everything that it refers to. Commit
`ae5f35cc61de447c636a56ada1b5bbfee3ff42dc` says both, and corrects "once per payload type" in the Javadoc of the class.
The [reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5116711672) was published at 13:14:51Z after
the author's approval:

```markdown
Thanks, you're right about both. In ae5f35cc61 I took most of your text and kept the part about several declarations of one member. The class Javadoc also said "once per payload type", so I corrected that too. The function of the Kotlin resolver doesn't refer to the resolver, so I left it as it is.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

The checks on that commit:

- Without comments the code equals that of `b87991de24`. Formatter and line length are clean, and the Javadoc check
  reports only the accepted kind, a default constructor without a comment.
- Of the 431 tests of the package none fails, and 52 are skipped. The CI passes on JDK 21 and 25.
- CodeRabbit reports nothing new, and Qodana only the planted probe. Opus found nothing. Two LOW findings of Codex were
  declined: the sentences on the reuse of a function and on wrapped exceptions stay as they were.
- The full build, the coverage, the guide and the samples did not run locally, because only comments changed.

The pull request waits for `smcvb`, whose review still asks for changes, and for `schananas` and `hatzlj`. The author
asked for the reviews again on 2027-01-01. It is in the milestone Release 5.6.0 (due 2027-04-15).
