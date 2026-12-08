# Handoff: quick task 261208-dao, the #5328 Kotlin tag resolver pull request

## Search (2026-12-08)

Step A, right before the work, GET requests and read-only GraphQL queries only.

- `gh pr list -R AxonIQ/AxonFramework --state open --limit 200` with changed files: 32 open pull requests. Two touch
  `AnnotationBasedTagResolver`, `TagResolver`, `EventTag` or `extensions/kotlin/`: #5374 (the author's own draft, to be
  replaced) and #4995 (maintainer draft, fixes a `NullPointerException` in `KotlinReflectPropertyAccessStrategy`; this
  pull request does not touch that file). Neither adds a Kotlin tag resolver.
- `gh search prs` and `gh search issues` in all states for `AnnotationBasedTagResolver`, `TagResolver`, `EventTag`,
  `"value class"`, `"Kotlin tag"` and `AnnotationBasedKotlinTagResolver`. Hits:
  == prs AnnotationBasedTagResolver
  5374 open 2026-12-07 Read `@EventTag` fields through the `PropertyAccessStrategy`
  5172 merged 2026-10-16 [#3297] Resolve event tags from meta-annotated annotations
  4770 merged 2026-07-23 [#4766] fix(eventsourcing): Active entities should only receive tag-matching events during command handling phase
  3910 closed 2026-03-17 Allow meta-annotations for @EventTag
  3806 merged 2025-11-17 [#722] Introduce class level @Command, @Event, @Query @QueryResponse
  3314 merged 2025-03-19 Injection of entities into message handlers
  == issues AnnotationBasedTagResolver
  5328 open 2026-12-07 `AnnotationBasedTagResolver` tags the unboxed value of a Kotlin `value`-class property
  5372 open 2026-12-07 `AnnotationBasedTagResolver` evaluates a tagged Java record component twice, as field and as accessor
  3297 closed 2026-10-23 `AnnotationBasedTagResolver` - support for meta-annotations
  4308 closed 2026-10-23 Support meta-annotations for the `@EventTag` annotation
  == prs TagResolver
  4334 open 2026-11-16 Introduce a test isolation strategy based on event tags
  4770 merged 2026-07-23 [#4766] fix(eventsourcing): Active entities should only receive tag-matching events during command handling phase
  4773 merged 2026-07-23 [Port] [#4766] fix(eventsourcing): Active entities should only receive tag-matching events during command handling phase (#4770)
  4709 merged 2026-07-17 Externalize reference-guide documentation code samples into compilable files
  3634 merged 2025-08-28 [#3253] Move `TagResolver` from `DefaultEventStoreTransaction` to `SimpleEventStore`
  3974 merged 2025-12-31 Migrated event handling documentation
  3497 merged 2025-07-09 [#3483] Minor `SimpleEventStore` change - use `EventStorageEngine` i.o. `UnitOfWorkFactory` on `EventStore#publish` without `ProcessingContext`.
  3525 merged 2025-07-14 [#3098] refactor(event-processing): revise `EventProcessors` - replace `EventHandlerInvoker` with `EventHandlingComponent`
  3277 merged 2025-04-07 [#3276] Annotation based `TagResolver` for events` Tags
  3249 merged 2025-01-23 `TagResolver` - use in `DefaultEventStoreTransaction`
  3228 merged 2025-01-15 Introduce a `TagResolver`
  3216 merged 2025-04-16 Add `LegacyAxonServerEventStorageEngine`
  == issues TagResolver
  5328 open 2026-12-07 `AnnotationBasedTagResolver` tags the unboxed value of a Kotlin `value`-class property
  4308 closed 2026-10-23 Support meta-annotations for the `@EventTag` annotation
  3297 closed 2026-10-23 `AnnotationBasedTagResolver` - support for meta-annotations
  3276 closed 2026-04-15 Annotation based TagResolver for events` Tags
  4059 closed 2026-04-15 Explain use of `@EventTag` annotation in `event-dispatchers.adoc`
  3253 closed 2026-04-15 Move tag resolution responsibility from `EventStoreTransaction` to `EventStore`
  == prs EventTag
  5374 open 2026-12-07 Read `@EventTag` fields through the `PropertyAccessStrategy`
  5172 merged 2026-10-16 [#3297] Resolve event tags from meta-annotated annotations
  4998 merged 2026-09-04 Multi-Member entity event routing: docs, tests, and @EventTag recipe
  5021 merged 2026-09-04 [Backport axon-5.3.x] Multi-Member entity event routing: docs, tests, and @EventTag recipe
  5316 merged 2026-11-20 Let `@EventSourcingHandler` name the event it evolves from
  5315 merged 2026-11-20 Route entity events by the `eventName` of their `@EventHandler`
  5032 merged 2026-09-08 Support Entity-specific (annotated) command handler interceptors
  5057 merged 2026-10-21 Migration Path enhancements, OpenRewrite Script expansion, and default PSEP-wide `SequencingPolicy`
  4538 merged 2026-05-19 chore(migration): document `@EventTag` migration for Axon 5 compatibiity
  3910 closed 2026-03-17 Allow meta-annotations for @EventTag
  4131 merged 2026-03-06 [#4082] Migration path documentation for messages
  4549 merged 2026-05-19 [#3195] feat(migration): OpenRewrite script to help with migration from Axon Framework 4.x to Axon(iq) Framework 5.x
  4064 merged 2026-01-07 [#4059] Reference DCB/EventTag in for event dispatchers
  3974 merged 2025-12-31 Migrated event handling documentation
  3526 merged 2025-07-14 [#3098] feat(event-processing): add `EventCriteria` support to `PooledStreamingEventProcessor`
  3277 merged 2025-04-07 [#3276] Annotation based `TagResolver` for events` Tags
  3369 merged 2025-04-16 [#3332] docs: Axon Framework 5 - Getting Started Guide
  == issues EventTag
  5372 open 2026-12-07 `AnnotationBasedTagResolver` evaluates a tagged Java record component twice, as field and as accessor
  5328 open 2026-12-07 `AnnotationBasedTagResolver` tags the unboxed value of a Kotlin `value`-class property
  4177 open 2026-10-01 Allow handling events that are part of a sealed event hierarchy
  4735 open 2026-07-28 Fine-tune `Tag` restrictions
  5313 closed 2026-12-04 AnnotatedHandlerInspector resolves a MessageType for non-message return values, failing under a no-fallback MessageTypeResolver
  4308 closed 2026-10-23 Support meta-annotations for the `@EventTag` annotation
  3297 closed 2026-10-23 `AnnotationBasedTagResolver` - support for meta-annotations
  4766 closed 2026-07-23 Active entities should only receive tag-matching events during command handling phase
  4815 closed 2026-08-11 `AggregateBasedConsistencyMarker#doLowerBound` throws `UnsupportedOperationException` blocking two or more source calls
  5048 closed 2026-10-12 Migration tooling for `@DeadlineHandler` on aggregates: OpenRewrite recipe + migration-path doc
  4495 closed 2026-04-29 `PostgresqlEventStorageEngine` generates invalid SQL: subquery in JOIN missing alias causes `PSQLException` on all tagged aggregate loads
  4059 closed 2026-04-15 Explain use of `@EventTag` annotation in `event-dispatchers.adoc`
  3276 closed 2026-04-15 Annotation based TagResolver for events` Tags
  4109 closed 2026-04-15 Event polymorphism issue?
  4437 closed 2026-04-24 AggregateBasedAxonServerEventStorageEngine returns invalid AggregateSequence
  3907 closed 2026-04-15 [Blocking][JPA] Can't emit 2 events for the same tag
  4050 closed 2026-04-15 Duplicate events with same event identifier in Axon Server
  == prs "value class"
  5374 open 2026-12-07 Read `@EventTag` fields through the `PropertyAccessStrategy`
  5378 merged 2026-12-07 Bump the maven-dependencies group with 11 updates
  5293 merged 2026-11-16 Bump the maven-dependencies group across 1 directory with 23 updates
  4523 merged 2026-05-04 chore(deps): bump the maven-dependencies group across 1 directory with 4 updates
  4056 merged 2026-01-04 build(deps): bump the maven-dependencies group with 3 updates
  4641 merged 2026-06-07 chore(deps): bump the maven-dependencies group across 1 directory with 13 updates
  4651 merged 2026-06-19 chore(deps): bump the maven-dependencies group across 1 directory with 21 updates
  3976 closed 2025-12-01 build(deps): bump the maven-dependencies group with 7 updates
  4428 merged 2026-04-20 chore(deps): bump the maven-dependencies group with 7 updates
  3977 merged 2025-12-01 build(deps): bump the maven-dependencies group across 1 directory with 7 updates
  3770 merged 2025-10-23 Bump the maven-dependencies group with 6 updates
  3368 merged 2025-07-18 Bump the maven-dependencies group with 7 updates
  3133 merged 2024-09-22 Bump the maven-dependencies group with 5 updates
  == issues "value class"
  5328 open 2026-12-07 `AnnotationBasedTagResolver` tags the unboxed value of a Kotlin `value`-class property
  3761 open 2026-11-16 Support Kotlin `value` class for `@TargetEntityId`
  3879 closed 2026-04-28 Provide kotlin extension for 5.0
  4111 closed 2026-04-15 Enable decorator pattern for EventProcessors (register as interface type)
  2017 closed 2021-12-02 Subsequent command fails with `OUT_OF_RANGE: [AXONIQ-2000]` after duplicate Aggregate creation
  306 closed 2019-02-28 "Unexpected sequence number on stored event." exception when dispatching an event from an @EventHandler method
  == prs "Kotlin tag"
  == issues "Kotlin tag"
  == prs AnnotationBasedKotlinTagResolver
  == issues AnnotationBasedKotlinTagResolver
  5328 open 2026-12-07 `AnnotationBasedTagResolver` tags the unboxed value of a Kotlin `value`-class property

  None proposes a Kotlin tag resolver; the only Kotlin value-class issues are #5328 itself and #3761
  (`@TargetEntityId`, a different resolver).
- GitHub Discussions: enabled, but the repository has 0 discussions (GraphQL `discussions.totalCount` = 0; searches for
  `TagResolver`, `EventTag`, `"value class"` return 0). The signed-out web search page also showed no results. A
  read-only GraphQL query was used because the REST API has no discussion search.
- Axoniq forum (`https://discuss.axoniq.io/search.json?q=`): `TagResolver` no hit; `EventTag value class` and
  `value class tag` only release announcements and unrelated old topics (5.1.0 and 5.4.0 release posts, "Serialization
  issue" 2022, "Closing the books" 2026-01, two topics from 2011 and 2016). None about Kotlin value-class tags.
- #5374: open, draft, head `c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec`, last update 2026-12-07T08:58:18Z.
- #4995: open, draft, last update 2026-11-27.
- #5372 (UP-0020): open. smcvb commented on 2026-12-07T09:21:12Z
  (https://github.com/AxonIQ/AxonFramework/issues/5372#issuecomment-7477478252) that
  `ReflectionUtils#collectMatchingMethodsAndFields` would resolve it; the author replied at 12:13:58Z with the case
  where that drops a tag and offered a small pull request. No pull request is linked to #5372. Consequence for this
  work: core's member discovery may change soon, which is a drift risk for a resolver that copies core's discovery
  (argument for option B).
- No comment on #5328 after 2026-12-07T10:44:37Z.

Result: nothing stops the work.

## Maintainer reply of 2026-12-07

--- smcvb 2026-12-07T08:57:42Z https://github.com/AxonIQ/AxonFramework/issues/5328#issuecomment-7476920251
> Do you agree with this approach, and do you have a preference for the names or the package? I would use org.axonframework.common.member.

You can give it a try, @aanbrn, but my first gut feel is "I don't like it." However, if you're okay to spend tokens on drafting a PR, that would make validation from our side easier. So, choice is up to you. But again, I am not going to promise that what your LLM outputs will be what we'll sign off on entirely.
--- smcvb 2026-12-07T10:44:37Z https://github.com/AxonIQ/AxonFramework/issues/5328#issuecomment-7479518975
Alright, I had a quick look. Frankly, I am leaning towards a kotlin-specific `TagResolver` now instead. The concern isn't with the `AnnotationBasedTagResolver` necessarily, right. It's just that as a Kotlin users you want a `TagResolver` that can take a `value` class into account.

Although some other hierarchy might be nice, the Pr you've added provides too many breaking behavior changes. I wouldn't dare releasing something like that, as it would become an unclear shit-show for people using the `AnnotationBasedTagResolver`.

So, a `AnnotationBasedKotlinTagResolver`, or something akin, which also does `value` classes seems safest to me, looking at what you've provided, @aanbrn. That keeps the concern nicely contained in the Kotlin module as well (which it of course is, a Kotlin concern), instead of spreading it about.

## Base and branch

- BASE: `a43b1e85c1fc4683f4e9bf6423160c5e3d231847` (upstream/main after `git fetch upstream main`, 2026-12-08).
- Branch `enhancement/5328/kotlin-tag-resolver` in a new worktree of the clone, created from BASE; a detached base
  worktree at BASE for the probe and base runs. The fork remote is `origin` (aanbrn/AxonFramework).
- Untouched refs before the work: the main working tree on `enhancement/5328/tag-resolver-property-access-strategy` at
  `02a61bbd5f`, `enhancement/5328/event-tag-property-access` (the #5374 branch) at `c3ecd4a9cb`, and the six existing
  worktrees with their HEADs.

## Shared code findings

Read at BASE before the design.

- `AnnotationBasedTagResolver`: public, non-final, every helper private. The constructors of the public nested
  `TagResolutionException` are private, so no other class can throw it. Consequence: the Kotlin resolver cannot raise
  core's exception itself; to keep the same failure type and message it lets a default resolver resolve the failing
  event (rule F6).
- Discovery: `ReflectionUtils.fieldsOf` (declared fields of the class and its superclasses, static and synthetic
  included) and then `ReflectionUtils.methodsOf` (declared methods, methods of declared interfaces, superclasses;
  bridge methods included); a member is tagged when `AnnotationUtils.findAllAnnotationAttributes(member, EventTag)` is
  not empty; keys are the distinct `key` attributes. Methods are validated (`assertValidTagMethod`: no parameters, not
  void) inside `ClassValue.computeValue`, so an invalid payload type throws on every resolution and is never cached.
- Reading: `ReflectionUtils.getMemberValue` (`ensureAccessible`, then `Field.get` or `Method.invoke`; access and
  invocation failures become `IllegalStateException`). `tagsFrom` wraps any exception into `TagResolutionException`
  "Failed to resolve tag from field: <name>" or "method: <name>".
- Building: a null value gives no tag; an `Iterable` gives one tag per non-null item with the annotation key or the
  member name; a `Map` gives one tag per non-null value with the annotation key, or, without a key, one tag per entry
  with non-null key and value, keyed by the entry key; anything else one tag with `value.toString()`. Names: the field
  name, or the method name with a `get` prefix stripped when the fourth character is upper case.
- `Tag` requires a non-null key and value.
- Registration: `EventSourcingConfigurationDefaults` registers `AnnotationBasedTagResolver` with
  `registerIfNotPresent`; `EventSourcingConfigurer.registerTagResolver(ComponentBuilder<TagResolver>)` replaces it. In
  Spring Boot a `TagResolver` bean replaces it
  (`EventSourcingConfigurationDefaultsAutoconfigTest`, test with `customTagResolver`), as the event publishing page shows
  with `AxonConfig`.
- `EventCriteria.either(...)` exists, so criteria can match either of two tag values during a migration.
- The Kotlin module already has `kotlin-reflect` (from the extension parent) and `isKotlinClass()` in
  `common/reflect.kt`; `KotlinReflectPropertyAccessStrategy` boxes value classes through the primary constructor.
- `EventTestUtils` (the test rule of the repository: "Always create sample events using EventTestUtils") lives in the
  `axon-messaging` test jar, which the Kotlin module does not depend on yet; other modules (for example
  `metrics-micrometer`) add it with `<type>test-jar</type>` and `<scope>test</scope>`.
- #5372 may change core's member discovery soon (`collectMatchingMethodsAndFields`), a drift risk for a resolver that
  repeats core's discovery.

## Probe

A throwaway test in the base worktree (deleted afterwards, the worktree status is clean), run on JDK 21 against BASE.
Value class `PCourseId(val uuid: UUID)` with `toString()` `course_<uuid>`.

| Payload | Tagged JVM member | Core tags |
|---|---|---|
| `@field:EventTag(key = "course")` | field `courseId: UUID` | `course=<uuid>` |
| `@get:EventTag(key = "course")` | method `getCourseId-NifrUCI(): UUID` | `course=<uuid>` |
| `@get:EventTag` (blank key) | method `getCourseId-NifrUCI(): UUID` | `courseId-NifrUCI=<uuid>` |
| `@EventTag(key = "course")` on the constructor property | field `courseId: UUID` | `course=<uuid>` |
| `PCourseId?` holding a value / null | field `courseId: UUID` | `course=<uuid>` / none |
| `List<PCourseId>`, `Map<String, PCourseId>` | field `List` / `Map` | `course_<uuid>` values (already boxed) |
| `Seats(val n: Int)` non-null / nullable | field `int` / field `Seats` | `seats=3` / `ns=seats_4` (nullable is boxed on the JVM) |
| value class wrapping a value class | field `UUID` | `outer=<uuid>` |
| value class over `String?` holding null, non-null property | field `String` holding null | none |
| value-class payload with a tagged value-class property | field `UUID` | `id=<uuid>` |
| `@get:EventTag override val id: PCourseId` of a generic interface `PHasId<T>` | mangled `getId-NifrUCI(): UUID` and the synthetic bridge `getId(): Object`, both annotated | `id-NifrUCI=<uuid>` and `id=course_<uuid>` |

- kotlin-reflect maps every non-synthetic tagged member to its property by identity (`javaField == field`,
  `javaGetter == method`), the mangled getter included; the bridge maps to no property.
- `box-impl` of every value class takes the innermost JVM type: `POuter.box-impl(UUID)`, `PSeats.box-impl(int)`; so
  boxing a nested value class needs no composition.
- Confirmed: `@get:EventTag` on a value-class property lands on a mangled getter; core derives the default key
  `courseId-NifrUCI` and tags the raw value. The Kotlin resolver therefore names such a getter by its Kotlin property and
  boxes its value (rule F5). For the generic override both members then give `id=course_<uuid>`, one tag.

## Design decisions

Each decision with its reason; the author approves them with the final diff in Task 3.

1. **Own discovery, same helpers as core.** The resolver finds tagged members with `ReflectionUtils.fieldsOf`,
   `ReflectionUtils.methodsOf` and `AnnotationUtils.findAllAnnotationAttributes`, fields first, distinct keys, like
   core. Reason: core's helpers are private, and the maintainer asked for no change in core (option B in the body
   describes the alternative).
2. **Per-type plan in a `ClassValue`, kotlin-reflect only while inspecting.** Each tagged member is mapped once to its
   Kotlin property by identity (`javaField`, `javaGetter`); the per-event read uses `Field`/`Method` and the
   `box-impl` method resolved at inspection. Reason: keeps kotlin-reflect off the per-event path, as in core's cache.
3. **Boxing through `box-impl`, not the primary constructor.** The probe showed that `box-impl` takes the innermost JVM
   type, also for a value class over another value class, so no composition is needed; `box-impl` also skips `init`
   blocks, as Kotlin's own boxing does, so tagging never re-runs validation.
4. **Whole-payload delegation.** A payload type with no value-class member, or with an invalid tagged method, is
   resolved by an internal `AnnotationBasedTagResolver`. Reason: identical behaviour by construction, including core's
   per-resolution validation failure.
5. **Failure path through the delegate.** `TagResolutionException` has private constructors, so on a failure the
   resolver lets the delegate resolve the same event, which throws core's exception with core's message; if the
   delegate succeeds, the original exception is rethrown. The members are read a second time on that path; the KDoc
   and the body say so.
6. **Names.** Core's naming, except a value-class getter with a mangled JVM name (it contains `-`), which gets the
   Kotlin property name. Reason: the probe confirmed core derives `courseId-<hash>` for `@get:EventTag` without a key.
   A bridge method (generic override) is read as core reads it: it already returns the boxed value under the plain
   name, so both members give the same tag.
7. **Nulls.** A raw `null` of a nullable value-class property gives no tag; a raw `null` of a non-null property whose
   value class wraps a nullable type is boxed (Kotlin sees `Comment(null)`), so it is tagged with the value class's
   `toString()`. Documented in the body's details.
8. **Java semantics in the copied rules.** The blank check uses `Character.isWhitespace` (Java `String.isBlank`), the
   getter-name lowercasing uses the default locale like core's `toLowerCase()`, so keys match core exactly.
9. **Test dependency on the `axon-messaging` test jar.** The repository rule asks for sample events through
   `EventTestUtils`; other modules depend on the test jar the same way. This adds 7 lines to
   `extensions/kotlin/kotlin/pom.xml`, so the diff gate also allows that file.
10. **Documentation home.** The section lives on the Kotlin Event Sourcing page (the class's package is
    `org.axonframework.extension.kotlin.eventsourcing`), not on the Property Access page whose intro says its
    components need no configuration; that page and the event publishing page get a NOTE pointing to it. The migration
    advice uses `EventCriteria.either`, which step C confirmed; re-tagging or upcasting stored events is not claimed,
    because it was not verified.
11. **Characterization through the Kotlin path.** Each characterization payload also declares a nullable value-class
    property holding `null`, so the payload goes through the resolver's own reading code rather than the delegate,
    while adding no tag.
12. **A compile warning in the tests.** `KotlinChildOfJavaClass.shadowed` hides the Java field of the same name on
    purpose (the hidden-field case); the compiler warns "This property hides Java field". The build does not treat
    warnings as errors; no suppression was added.

## Review rounds

### Round 1 (fresh agent, brief only)

Findings: 2 major, 6 minor, 6 nits. Dispositions:

| ID | Finding | Disposition |
|----|---------|-------------|
| M1 | A nullable value class property tagged through `@get:EventTag` without a key kept the mangled key | Fixed: the key comes from the Kotlin property whenever the getter is mangled and the property has a value class type, also when the JVM member already holds the value class. A payload whose only differing member is such a getter is no longer handed to the delegate (`differsFromDefault`). Tests `NullableGetters`, `AllPlacements` |
| M2 | The per-event test did not catch kotlin-reflect use per event | Fixed: `ReadRecorder` records the stack of each getter call; after two resolutions there are four stacks and none has a `kotlin.reflect.jvm.internal` frame. The claim in KDoc and PR body is narrowed to "tagged members are read without kotlin-reflect" |
| m1 | A delegated value class property threw a raw `IllegalArgumentException` | Fixed: `box-impl` is used only when its parameter accepts the JVM type; otherwise the member is read as core reads it (key `lazyCourse$delegate`, test added) |
| m2 | "Same exception, same message" held only for non-value-class failures | Fixed: KDoc, commit message and PR body say that a failure the default resolver also hits surfaces as its exception, and a value-class-only failure is rethrown as it is |
| m3 | A `null` event fails with a different message | Kept: `TagResolver` is `@NullMarked`, so the Kotlin override takes a non-null event and Kotlin's own parameter check throws a `NullPointerException` before any resolver code runs; a `null` event is outside the contract |
| m4 | The tests did not follow the given/when/then rule | Fixed: every test has given, when and then sections |
| m5 | The migration note did not name the standard library value classes | Fixed: tests for `UInt` (`count=4294967295`, core gives `count=-1`) and `Duration` (`timeout=5s`); KDoc, docs page, IMPORTANT block and PR body name them |
| m6 | Gaps in the value class tests | Fixed: tests for a nullable getter without a key, a delegated property, `Box<String>`, a private value class, an `internal` property and the standard library value classes; added as well: a value class over a nullable type holding `null`, a value-class payload, a generic override with a bridge and a Java child of a Kotlin holder |
| n1 | The docs page said a value class property "is stored" as the underlying value | Fixed: "is usually stored" |
| n2 | The Spring bean link text pointed at "custom tag resolver" but lands on "Event tagging" | Fixed: link text "Event tagging" |
| n3 | Option B wording on who throws the exception | Fixed: "the failure would be wrapped once, by `AnnotationBasedTagResolver` itself"; the cost list adds that the Kotlin resolver would subclass a core class instead of composing one |
| n4 | `close-5374.md` holds the placeholder `#<new PR>` | Kept on purpose: filled in with the real number after the pull request is created |
| n5 | `ValueClassReader.of` read kotlin-reflect outside the try/catch | Fixed: all kotlin-reflect calls run inside the guarded `valueClassPropertyOf` |
| n6 | The null-payload test builds a `GenericEventMessage` directly | Fixed with a comment: `EventTestUtils` builds no message with a `null` payload |

Qodana on the old head (`eba86df76a`) reported 6 problems in new code (two unused sample functions, `IntroduceWhenSubject`, `RedundantNullableReturnType` and two `KotlinConstantConditions` caused by `ReflectionUtils.getMemberValue` declaring a non-null result). Fixed: the samples declare `val`s, the `when` is gone, and `ValueClassReader.read` passes the read value to a function that takes `Any?`, with a comment that `getMemberValue` returns `null` for a member holding `null`.

The fixes were folded into the two commits with `--fixup` and `rebase --autosquash`; the new commits are `20c44c4068` and `3dcf20622b`.

Qodana on `3dcf20622b` (`E/qodana.log`): the resolver and tests have no problems. Two `UnusedSymbol` problems remain in `TagResolverExamples.kt`, for `val courseCriteria` and `val courseCriteriaDuringMigration`, and the sanity summary lists two unresolved references (`JvmInline` and `AnnotationBasedKotlinTagResolver`) in the same file. All four are reported for the module `axon-docs-samples`: the Java samples module also adds `docs/reference-guide/modules/extensions/examples` as a source root, so the Kotlin samples are analysed in a module without Kotlin and without `axon-kotlin`. The snippets are included in the documentation page and follow the existing samples of that directory (`val gameModule`, `val cardModule`, `val gameMetadata`, `fun isFromGame` are top-level declarations that nothing uses either; diff mode does not report them because they are not new). Author decision, 2026-12-08: accept these with this explanation instead of the plan's "0 problems" criterion; no samples are rewritten and no test is added outside the planned paths.

Step G rerun on `3dcf20622b`: `verify` on Temurin 21 passed (8139 tests, 0 failures, 682 skipped, 0 checkstyle violations), the test class passed on Temurin 25 (29 tests), and each commit builds on its own (`commit-1.log` at `20c44c4068`, `commit-2.log` at `3dcf20622b`). The formatter changes no added line (`format.log`; `pom.xml` is reported for its unchanged line 18).

### Round 2 (fresh agent, brief only)

Findings: 0 major, 5 minor, 9 nits, so the review loop ends here. Dispositions:

| ID | Finding | Disposition |
|----|---------|-------------|
| m1 | A delegated property of a generic or `Any`-backed value class was boxed around its delegate | Fixed: `ValueClassReader.of` skips a field that is not named after its property (a delegate field); the generic `box-impl` parameter check is gone. Test extended with `Box<String>` |
| m2 | The kotlin-reflect test does not catch kotlin-reflect use per event | Narrowed: the test is named "tagged members are read through Java reflection, not kotlin-reflect", and the PR body says the same; the per-type `ClassValue` cache is a code claim in "How it works". No test seam is added to production code for an inspection counter |
| m3 | The PR body gave `box-impl` as an example of a value-class-only failure | Fixed: "a `toString()` of the value class that throws" |
| m4 | The "rethrown as it is" path had no test | Fixed: `ValueClassFailures` tests a throwing `toString()` next to a plain property, and checks that the default resolver resolves the same event |
| m5 | Option B costs were incomplete | Fixed: the section shows the shape of the hook, lists what the Kotlin resolver would no longer repeat, names the new non-private type, and mentions the smaller core change (a non-private constructor or factory of `TagResolutionException`) that would remove the double read alone |
| n1 | `Box<Box<…>>` lost the outer value class | Fixed: the reader always boxes; the `isInstance` shortcut is gone (it could not hold for any other member). Test `nestedBox=box_box_n` |
| n2 | Functions and delegates are not converted, while the docs said "every value class" | Fixed: KDoc and docs say it applies to properties only; tests for a tagged function returning a value class and for delegates |
| n3 | A `null` event fails with a different message | Kept, as m3 of round 1 |
| n4 | The original exception was dropped when the re-read failed on another member | Fixed: added as suppressed; test `a value class failure is kept as suppressed when the default resolver fails as well` |
| n5 | The page intro was outdated | Fixed |
| n6 | "Without such a member" was imprecise | Fixed: "whose tagged members are all read and named as by `AnnotationBasedTagResolver`" |
| n7 | Placeholder `#<new PR>` in `close-5374.md` | Kept on purpose, as n4 of round 1 |
| n8 | The commit message named only `EventTestUtils` | Fixed: "EventTestUtils and UnitOfWorkTestUtils" |
| n9 | `sameTagsAsDefault` asserted in the `when` section | Fixed: `resolveWithBoth` returns both results and every test asserts their equality under `then` |

Mutation checks of the new tests (each mutation reverted afterwards): removing the delegate-field check fails the delegated test, restoring the `isInstance` shortcut fails the nested `Box` test, and removing `addSuppressed` fails the suppressed test.

## Coverage (own check; AxonFramework CI runs with `-Djacoco.skip=true` and its aggregate report excludes `axon-kotlin`)

`./mvnw -pl extensions/kotlin/kotlin -am test -Dcoverage -Dtest=AnnotationBasedKotlinTagResolverTest`, then `jacoco:report` in the module. First measurement on `3dcf20622b` plus the round 2 fixes: 96 of 102 lines, 97 of 114 branches. Closed:

- property getters of `TaggedMember` used only inside the class: made `private`;
- an unmangled getter of a value class property (local class): test added;
- the `getX` rule for `get` and `getaway`: test added;
- the `else` branch and the `box-impl` parameter check in `ValueClassReader.of`, unreachable once delegate fields are skipped by name: replaced by `ReflectionUtils.getMemberValueType` and a lookup of `box-impl` inside the guarded kotlin-reflect inspection.

Final measurement on `fe62f7fbf8` (`E/coverage.log`): 97 of 101 lines, 93 of 95 branches, 24 of 24 methods. What is left is the two `catch` blocks of `valueClassPropertyOf`. A probe found no payload on which kotlin-reflect throws: an anonymous object, a lambda, a SAM-converted lambda and a SAM object all inspect fine (lambdas compile to `invokedynamic` and are not Kotlin classes). The blocks stay as a guard for classes kotlin-reflect cannot describe, such as metadata from a newer compiler or a missing class on the classpath; such a member falls back to the plain read of `AnnotationBasedTagResolver`. No unit test reproduces these, so they stay untested.

Step G rerun on `fe62f7fbf8`: `verify` on Temurin 21 passed (8145 tests, 0 failures, 682 skipped, 0 checkstyle violations), the test class passed on Temurin 25 (34 tests), and each commit builds on its own (`commit-1.log` at `284bafa4d8`, `commit-2.log` at `fe62f7fbf8`). The formatter changes no added line. Qodana on `fe62f7fbf8` reports only the two accepted `UnusedSymbol` problems and the two sanity entries of `TagResolverExamples.kt` described above.

## Control review (fresh agent, brief only)

Findings on `fe62f7fbf8`: 1 major, 6 minor, 7 nits. Author decision, 2026-12-08: fix the major and every minor with mutation-checked tests, strengthen the Qodana gate (next section), then run a new control review with a fresh agent; if it finds another major of the same root, stop and ask whether to consult the maintainers first. Dispositions:

| ID | Finding | Disposition |
|----|---------|-------------|
| M1 | A class implementing an interface with a tagged default getter got an extra tag with the mangled key and the underlying value | Fixed: kotlinc adds a non-synthetic bridge carrying the getter's annotations to the implementing class; it is now mapped to the same property through `memberProperties`, so the event gets one tag. Test `an inherited default getter of an interface gives one tag` (`HasDefaultCourse`) |
| m1 | A failure both resolvers hit carried an extra suppressed copy of its cause | Fixed: failures are classified; a failure the default resolver hits as well surfaces as its exception with no suppressed exceptions, and a boxing or `toString()` failure of a value class is thrown as it is without a second read. `assertSameFailure` checks type, message, cause type and no suppressed exceptions |
| m2 | A member failing only on its first read surfaced as a raw exception | Fixed: an `IllegalStateException` that names the member (`Failed to resolve tag from method: getFlaky`) with the original failure as cause |
| m3 | A non-null value class property whose field holds `null` was tagged `CourseId(null)` | Fixed: the boxer boxes `null` only for a non-null property of a value class over a nullable type; test added |
| m4 | Broken anchor in the Spring Boot sentence | Rejected: `[#event_tagging]` exists in `events/pages/event-publishing.adoc` (line 211) |
| m5 | The per-event kotlin-reflect test covered only getter reads | Fixed: `ReadRecorder` has a tagged field property with a recording getter as well (four stacks) |
| m6 | PR body and KDoc overstated the failure behaviour | Fixed: both describe the classified failures and the `IllegalStateException` case |
| n1 | A `null` event from Java fails with another message | Kept, as m3 of round 1 |
| n2 | Any renamed field was treated as a delegate | Fixed: only a field ending in `$delegate`; test `a backing field renamed for a companion constant of the same name` (`id$1`) |
| n3 | The docs example of a mangled key did not match the sample | Fixed: `courseId-<hash>` |
| n4 | Missing blank line in `pom.xml` | Fixed |
| n5 | Test structure and gaps | Fixed: given/when/then in the same-failure tests; test for a key that Kotlin, but not Java, counts as blank (NBSP) |
| n6 | `catch (e: Error)` swallowed `LinkageError` and `KotlinReflectionNotSupportedError` | Fixed: `VirtualMachineError`, `LinkageError` and `KotlinReflectionNotSupportedError` are rethrown |
| n7 | Placeholder `#<new PR>` in `close-5374.md` | Kept on purpose, as n4 of round 1 |

Mutation checks (each reverted afterwards): without the bridge mapping, the `memberProperties` lookup, the `underlyingNullable` check, the direct rethrow of value class failures, the `$delegate` suffix check or the Kotlin blank check, the corresponding new test fails. The positional destructuring of `resolveWithBoth` results, which IntelliJ on Kotlin 2.5 flags, was replaced by a `Resolved` holder.

## Qodana with the IntelliJ project profile

The earlier runs used `qodana.recommended`, which disables its inspections for test sources; a planted unused function in a test file was not reported (`E/qodana-test-scope-probe.log`). Plan deviation, author decision of 2026-12-08: the gate now runs with the profile AxonFramework commits for IntelliJ (`--profile-path /data/project/.idea/inspectionProfiles/Project_Default.xml`), which covers tests; the same planted function in a Kotlin test file and in a Java test fixture is reported with it (`E/qodana-ide-scope-probe.log`).

Fixed from its findings: escaped dollars use multi-dollar strings (`$$"$delegate"`), and test payloads whose constructor parameters always received the same value declare them as defaults.

Remaining new findings, all in fixtures that are read only through reflection: 54 `UnusedSymbol`/`unused` (tagged properties nothing reads in code, and the two sample `val`s accepted above), 4 `SameReturnValue` (tagged functions returning a constant), 1 `EmptyMethod` (the deliberately invalid tagged `Unit` function), 1 `ConstPropertyName` (`const val id`, needed for the compiler to rename the backing field to `id$1`), 1 `FieldCanBeLocal` (a tagged Java field). AxonFramework's own `AnnotationBasedTagResolverTest` has the same kinds (unread tagged private fields, `getTaggedMethod()` returning a constant), and its `.idea/misc.xml` has no entry point for `@EventTag`. Author decision, 2026-12-08: accept these with this explanation; no artificial reads are added to tests and no IDE configuration of AxonFramework is changed.

The fixes were folded into the two commits; the new commits are `e036725828` and `4b5d96d4f7`. Qodana on `4b5d96d4f7` reports 63 new problems, all of the accepted kinds (52 `UnusedSymbol`, 4 `unused`, 4 `SameReturnValue`, 1 `FieldCanBeLocal`, 1 `EmptyMethod`, 1 `ConstPropertyName`); the two above the 61 counted earlier are the tagged properties of the fixture of the field test below.

### Coverage and gates after the control review fixes

Coverage on `4b5d96d4f7` (`E/coverage.log`): 112 of 116 lines, 118 of 121 branches, 36 of 37 methods. JaCoCo records a line only when a later probe runs, so code followed by an exception that always propagates reads as missed: the failure lambda of `resolve` (line 91, the one "missed" method) and the `failAsDefault` calls in `tagsFrom` (lines 159 and 167) run in the same-failure, flaky-member and field tests, as the mutation checks show. The measurement found one real gap, the `field` branch of the failure message; test added (`a field whose value fails only on its first expansion is named in the failure`), and replacing `"field"` in the message makes it fail. What is left: the two `catch` blocks of `valueClassPropertyOf` (as before), and the null branch of `javaGetter?.name` in the bridge lookup (a private property without a getter in a class that inherits a tagged default getter); neither is tested.

Step G rerun on `4b5d96d4f7`: `verify` on Temurin 21 passed (8152 tests, 0 failures, 682 skipped, 0 checkstyle violations), the test class passed on Temurin 25 (41 tests), and each commit builds on its own (`commit-1.log` at `e036725828`, `commit-2.log` at `4b5d96d4f7`). The formatter changes no added line (`pom.xml` is reported for its unchanged line 18).

## Second control review (fresh agent, brief only)

Findings on `4b5d96d4f7` (`REVIEW-CONTROL-2.md` in the scratch folder): 1 major, 3 minor, 6 nits. The major has the same root as the previous control major: option A repeats the member handling of core outside core, and each round finds another difference. Per the earlier rule, work stopped and the author was asked. Author decision, 2026-12-08: fix the findings and propose option A as planned, with option B offered in the pull request; the maintainers decide in the review of the pull request. Dispositions:

| ID | Finding | Disposition |
|----|---------|-------------|
| M1 | In a module that does not open its package, `ensureAccessible` failed during inspection with a raw `InaccessibleObjectException`, also for Java payloads; core wraps it as `TagResolutionException` | Fixed: as in core, a member is made accessible in the read, so the failure takes the read path. Tests load a Java and a Kotlin payload into a module layer whose module exports but does not open the package (`SameFailuresAsTheAnnotationBasedTagResolver`); with `ensureAccessible` back in the inspection both fail |
| m1 | A generic or nested value class that `null` can represent gave no tag when it held `null` | Fixed: `representationCanBeNull` follows nullable types, type parameters (bounds and type arguments) and nested value classes. Test with `Box<String?>`, a value class over `Comment` and `Box<String>`; the parity test for a field that holds `null` covers `Box<String>`. Two mutations (no recursion; no type argument substitution) each fail a test |
| m2 | Nothing pins the per-type cache | Kept, as m2 of round 2: the PR body and the test name claim only that members are read through Java reflection; no test seam is added to production code. The misleading recording getter of the field property in `ReadRecorder` is removed and its KDoc says the field is read from its field |
| m3 | The migration note did not say that a getter tagged without a key changes its key | Fixed: docs IMPORTANT block and PR body say so and advise an explicit key before the switch |
| n1 | A `null` event fails with another message | Kept, as m3 of round 1 |
| n2 | Misplaced KDoc in the test file | Fixed |
| n3 | The member named in the error can differ from the first failure | Kept: matches core |
| n4 | "If the member does not fail when read again" | Fixed in PR body and KDoc: if the internal resolver does not fail at all |
| n5 | Shorten option B | Kept: the author asked for option B to be described with what it improves and where |
| n6 | Placeholder `#<new PR>` | Kept on purpose |

The commit message of the implementation commit says that members are made accessible when read, as in core.

The coverage run after these fixes found untested branches of the new `representationCanBeNull` and `underlyingTypeOf`; a test now covers a type parameter of the payload (nullable and non-null bound), a star projection, a value class over `T?` holding `null` and holding a value. Removing the type parameter branch or the `T?` check each fails it. Qodana flagged the package of the new Kotlin fixture file (moved to `fixture/closed/`) and a fixture parameter that always got `null` (the test passes a value as well).

### Gates on `a9031a8e3d`

New commits: `3689ae5cdf` (implementation) and `a9031a8e3d` (documentation).

- Step G: `verify` on Temurin 21 passed (8156 tests, 0 failures, 682 skipped, 0 checkstyle violations), the test class passed on Temurin 25 (45 tests), and each commit builds on its own (`commit-1.log`, `commit-2.log`). The formatter changes no added line (`pom.xml` for its unchanged line 18).
- Qodana with the IntelliJ project profile: 71 new problems, all of the accepted kinds (58 `UnusedSymbol`, 5 `unused`, 4 `SameReturnValue`, 2 `FieldCanBeLocal`, 1 `EmptyMethod`, 1 `ConstPropertyName`), all in reflection-only fixtures and the two sample `val`s.
- Coverage (`E/coverage.log`): 118 of 124 lines, 132 of 136 branches. Left: the lines that JaCoCo cannot mark before an always-propagating exception (91-region failure lambda, the two `failAsDefault` calls), the two `catch` blocks of `valueClassPropertyOf`, the `else` of the classifier `when` (a classifier that is neither a class nor a type parameter), the empty-collection check that the inlined `any` adds over upper bounds (a type parameter always has one), and the `javaGetter` null branch of the bridge lookup.

## Sync

After the second control review (2026-12-08): `git fetch upstream main` gives `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, equal to BASE; no rebase and no rerun needed.

## Local CodeRabbit runs

### Run 1 (2026-12-08)

Version before the run: 0.9.7 (pin of `mise.upstream.toml`). Repository: the AxonFramework clone, worktree `W`. Base `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, head `a9031a8e3d`, `review --committed --base-commit <BASE> --plain --fresh`. Mode line: public open-source repository, free OSS limits. Raw output `E/coderabbit-run-1.txt`. After the run the binary reported 0.9.8: the CLI announced an update during the run and replaced itself afterwards, without `coderabbit update` being run; the pin was restored with `MISE_ENV=upstream mise install --force http:coderabbit` and `--version` printed 0.9.7 again. Findings: 1 major, 3 minor.

| Finding | Resolution |
|---------|------------|
| major, `eventsourcing.adoc:86`: an explicit key does not keep the stored events selectable; they keep the mangled key | Fixed: the docs and the PR body say that criteria for the events stored before the switch need the old key with the old value; the advice to add an explicit key is gone |
| minor, `AnnotationBasedKotlinTagResolver.kt:164`: a value class that implements `Iterable` is expanded into its items rather than tagged with its `toString()` | Kept: Kotlin sees the boxed value as an `Iterable`, and the default resolver expands every `Iterable` value; the resolver builds tags from the object Kotlin sees, so the rule stays the same as in core. The test `CourseIds` pins the expansion |
| minor, `:209`: a getter marked `@JvmSynthetic` was skipped as synthetic and tagged with the underlying value | Fixed: only synthetic bridges are skipped; test `a getter marked JvmSynthetic`; restoring the old guard fails it |
| minor, `:342`: `filterNotNull()` copied the items before building tags, so an iterator that reuses its item object gave other tags than core | Fixed: sequences build each tag while iterating, as core's streams do; test `an iterable that reuses its item object`; restoring `filterNotNull()` on the `Iterable` fails it |

### Run 2 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `6e849a69ab`, `review --committed --base-commit <BASE> --plain`. Mode: free OSS. Raw output `E/coderabbit-run-2.txt`. The binary again replaced itself with 0.9.8 after the run; the pin was restored (0.9.7). Findings: 1 major.

| Finding | Resolution |
|---------|------------|
| major, `AnnotationBasedKotlinTagResolver.kt:164`: a value class that implements `Iterable` (here a `List` by delegation) is expanded, while the texts promise its `toString()` | The expansion is kept, as in run 1, because it is the rule of core for the value Kotlin sees; the texts were imprecise. Fixed: KDoc, docs page and PR body say that a value class that is an `Iterable` or a `Map` is expanded into its items, as `AnnotationBasedTagResolver` expands any such value |

### Run 3 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `35ffed9782`. Mode: free OSS. Raw output `E/coderabbit-run-3.txt`. The binary replaced itself with 0.9.8 after the run again; the pin was restored (0.9.7). Findings: 1 major, 2 minor.

| Finding | Resolution |
|---------|------------|
| major, test file line 35: `EventTestUtils` and `UnitOfWorkTestUtils` are not on the test classpath | Rejected: `extensions/kotlin/kotlin/pom.xml` declares `axon-messaging` with `<type>test-jar</type>` and `<scope>test</scope>`; the module compiles and its tests pass in `verify` |
| minor, `AnnotationBasedKotlinTagResolver.kt:274`: the static backing field of a companion object property was not matched to its property | Fixed: the lookup also searches the properties of the companion object; test `a value class property of a companion object`; without the companion lookup it fails |
| minor, test line 339: the delegate test did not show that resolving leaves the `Lazy` uninitialized | Fixed: the test counts initializations and asserts none, resolving with the resolver under test before comparing with the default resolver |

Gates on `a8b31a5e74` (commits `1830824f49` and `a8b31a5e74`) after runs 1 to 3: `verify` on Temurin 21 passed (8159 tests, 0 failures, 682 skipped, 0 checkstyle violations), the test class passed on Temurin 25 (48 tests), each commit builds on its own, the formatter changes no added line, Qodana reports 74 new problems of the accepted kinds only (61 `UnusedSymbol`, 5 `unused`, 4 `SameReturnValue`, 2 `FieldCanBeLocal`, 1 `EmptyMethod`, 1 `ConstPropertyName`), and coverage is 122 of 124 lines and 138 of 142 branches, with the same uncovered places as listed above.

### Run 4 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `a8b31a5e74`. Mode: free OSS. Raw output `E/coderabbit-run-4.txt`. Result: "No new findings", with the three findings of run 3 listed as previous ones (resolved above). The binary replaced itself with 0.9.8 after the run again; the pin was restored (0.9.7). No finding is left unresolved.

## Final review

Fresh agent with the brief, on `a8b31a5e74` (`REVIEW-FINAL.md` in the scratch folder), 2026-12-08: 0 major, 3 minor, 5 nits; it reproduced the verification list of the PR body (the Maven command on JDK 21, the test class on JDK 25) and found the texts self-contained and their claims backed by the code, except as below. Dispositions:

| ID | Finding | Disposition |
|----|---------|-------------|
| m1 | A value class that is an `Iterable` or a `Map` fails raw when its iteration or an item's `toString()` throws, while the texts named only boxing and `toString()` | Fixed in KDoc, PR body and the commit message: a failure in boxing a value class or in building its tags (its `toString()`, or its items) is thrown as it is |
| m2 | Type arguments were bound one level deep only: `Outer<String>` of `value class Outer<T>(val inner: Box<T>)` with a `null` field was tagged `outer_box_null` | Fixed: `TypeInScope` carries the bindings of each enclosing value class; tests for `Outer<String?>` holding `Box(null)` (tagged) and `Outer<String>` whose field holds `null` (no tag, as the default resolver); ignoring the bindings fails the latter |
| m3 | The per-event test does not catch kotlin-reflect calls added in `resolve` or `box` | Kept, as m2 of round 2 and of the second control review: the PR body claims only what the test shows (members read through Java reflection), and the per-type cache is a code claim; no test seam is added |
| n1 | A `null` event fails with another message | Kept, as m3 of round 1 |
| n2 | `event-publishing.adoc:246` should say "usually holds" | Fixed |
| n3 | No Kotlin-path test for a key made of spaces or a meta-annotation with its own key | Test added for a key of spaces; the meta-annotation case is the core discovery through `AnnotationUtils.findAllAnnotationAttributes`, reused unchanged and covered by the meta-annotated test |
| n4 | A failing `ensureAccessible(boxMethod)` silently turns boxing off | Kept: the guarded inspection falls back to the plain read of `AnnotationBasedTagResolver` for any member the resolver cannot inspect, as documented in the coverage section |
| n5 | Placeholder `#<new PR>` | Kept on purpose |

New commits after the fixes: `7e02dc65b7` (implementation) and `cb47646f26` (documentation).

After the final review fixes, Qodana on `cb47646f26` flagged a positional destructuring in the new `TypeInScope` (replaced by `zip` with a transform), and coverage showed its two property getters unused (made `private`). Gates on `d4de76b7a3`: `verify` 8160 tests, 0 failures, 0 checkstyle violations; the test class on Temurin 25, 49 tests; each commit builds; the formatter changes no added line; Qodana 77 problems of the accepted kinds only; coverage 127 of 131 lines, 136 of 140 branches, with the uncovered places listed above.

### Run 5 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `d4de76b7a3`. Mode: free OSS. Raw output `E/coderabbit-run-5.txt`. The binary replaced itself with 0.9.8 after the run; the pin was restored (0.9.7). Findings: 1 minor.

| Finding | Resolution |
|---------|------------|
| minor, test file lines 57-59: the class KDoc names only the changed value, not the changed key of a getter tagged without a key | Fixed: the KDoc says that such a getter gets the property name as its key instead of its mangled JVM name |

Gates on `5f5a7e1855` (KDoc fix of run 5): `verify` 8160 tests, 0 failures, 0 checkstyle violations; the test class on Temurin 25, 49 tests; each commit builds; the formatter changes no added line; Qodana 77 problems of the accepted kinds only.

### Run 6 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `5f5a7e1855`. Mode: free OSS. Raw output `E/coderabbit-run-6.txt`. The binary replaced itself with 0.9.8 after the run; the pin was restored (0.9.7). Findings: 1 minor.

| Finding | Resolution |
|---------|------------|
| minor, test file line 788: `allMatch` on the keys of the default resolver passes when it gives no tag | Fixed: `hasSize(2)` before `allMatch` |

Gates on `ffe4dde551` (commits `679ac6a28b` and `ffe4dde551`): `verify` 8160 tests, 0 failures, 0 checkstyle violations; the test class on Temurin 25, 49 tests; each commit builds; the formatter changes no added line; Qodana 77 problems of the accepted kinds only.

### Run 7 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `ffe4dde551`. Mode: free OSS. Raw output `E/coderabbit-run-7.txt`. Result: "No new findings", with the finding of run 6 listed as previous (resolved). The binary replaced itself with 0.9.8 after the run; the pin was restored (0.9.7). No finding is left unresolved.

## Recheck of the changes after the final review

Fresh agent on `ffe4dde551`, limited to `a8b31a5e74..ffe4dde551` and the reworded texts (`REVIEW-RECHECK.md` in the scratch folder), 2026-12-08: 2 major, 1 minor, 1 nit.

- M1 and m1 were the fourth layer of one root: deciding from Kotlin types whether a `null` in the JVM member of a non-null value class property is a value of the value class (use-site `in` projections, `T & Any`, a value class as a type argument). That rule was not asked for by the brief; it was added in round 1 as an extension (`Comment(null)` tagged `comment_null`), and every later review found another edge of it. Author decision, 2026-12-08: drop it. A `null` that the JVM member holds now gives no tag, as with the default resolver, also where it stands for a value of a value class over a nullable type; `TypeInScope` and the `boxesNull` flag are gone. The three tests of the dropped rule are replaced by one parity test (`a value class that wraps null gives no tag, as with the AnnotationBasedTagResolver`, covering `Comment(null)`, `Box<String?>`, a type parameter, a star projection, `OptionalBox`, a nested value class and `Outer<String?>`); boxing `null` again fails 17 tests. KDoc, docs page, PR body and the commit message say so.
- M2: the sentence on raw failures was wrong for a value class that the JVM member already holds boxed (a nullable value class over a primitive or a nullable type), which takes the `failAsDefault` path. Fixed in KDoc, PR body and the commit message: only a failure in boxing the underlying value, or in building the tags of the boxed value, is thrown as it is; a value class held boxed fails as any other value.
- n1 (the `Outer<String?>` case passed on the old code): moot, the rule is gone.

New commits: `6d28c8b803` (implementation) and `b7a19c354d` (documentation).

## Size of the pull request (2026-12-08)

The author asked to keep the pull request within what a human maintainer can take in (memory rule `upstream-pr-human-reviewable-size`), and chose to start with compaction that keeps every case and the coverage ("point 1"); narrowing the code scope ("point 2") is not decided and was not done.

- Test class rewritten table-driven: 1076 to 744 lines, still 47 tests. Three `@ParameterizedTest` tables with `argumentSet` names: same tags as `AnnotationBasedTagResolver` (16 cases; a base class `KotlinPath` with a tagged `CourseId?` holding `null` replaces the per-payload `absentCourse` property and makes the resolver under test resolve each Kotlin payload itself), same failures (6 cases, root cause class compared as well, so the explicit `InaccessibleObjectException` assertions are subsumed), and value class properties (16 cases, each also asserting that the default resolver gives other tags). The side-effect checks (getter calls, delegate initialization), the mangled-key contrast, the four value class failure tests, the reflection-stack test and the two configurer tests stay separate. Precondition dropped: the assertion that `CompanionNamesake` has a field `id$1` (kept as KDoc).
- Coverage of `AnnotationBasedKotlinTagResolver.kt` measured with the old and the new test file on the same resolver: identical (116 of 120 lines, 130 of 134 branches, the same 11 lines with missed instructions or branches). Mutation check: dropping the lowercasing of `getX` keys fails 2 parity cases and 2 value class cases.
- Class KDoc of the resolver shortened (about 45 to 27 lines), commit message of the implementation commit shortened to three paragraphs, PR body shortened from about 1140 to about 440 words: problem, four bullets, the replaced draft, option B as one paragraph, verification.

New commits: `b780edfbdf` (implementation) and `f4b8fbd5f7` (documentation).

Gates on `9e0e6c210b` (after the Qodana fix below): `verify` 8158 tests (the 2 fewer than before are the tests of the dropped null rule), 0 failures, 0 checkstyle violations; the test class on Temurin 25, 47 tests; each commit builds; the formatter changes no added line; Qodana 83 problems of the accepted kinds only.

- Qodana on `f4b8fbd5f7` flagged 19 `SameParameterValue` problems: the tables passed the one companion constant `COURSE_ID` everywhere. Fixed without suppression: a factory function `courseId()` returns an equal instance at each call. New commits: `f58e3ddd87` (implementation) and `9e0e6c210b` (documentation).

### Run 8 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `f4b8fbd5f7` (the consolidated tests and shortened texts; the later Qodana fix only replaces a test constant by a function). Mode: free OSS. Raw output `E/coderabbit-run-8.txt`. Result: "No new findings", with the finding of run 6 listed as previous (resolved). The binary replaced itself with 0.9.8 after the run; the pin was restored (0.9.7).

## Recheck of the consolidation (2026-12-08)

Fresh agent on `9e0e6c210b` (`REVIEW-CONSOLIDATION.md` in the scratch folder): no major, 4 minor, several nits. It confirmed case by case that every old test maps to a new test or case (9 + 16 + 6 + 16 = 47).

- Minor, KDoc and PR body: "delegated properties are tagged as core" was too broad (an `@get:EventTag` getter of a delegated value class property is boxed). Fixed: "tags on the delegate of a delegated property (`@delegate:EventTag`)".
- Minor, tests: the non-breaking-space key had become a literal U+00A0 character. Fixed: the ` ` escape again.
- Minor, first commit message: "failures included" overstated. Fixed: a failure in reading a member surfaces as the TagResolutionException of core.
- Minor, value class cases check only that core's tags differ, no longer core's exact `count=-1` and `course=<uuid>`. Kept: the uuid is pinned by the end-to-end default-configuration test, and the contrast is asserted for every case.
- Nits fixed: core's key written as `courseId-<hash>` (KDoc, commit message); `KotlinPath` renamed `ResolvedByTestSubject`; `courseId()` KDoc; extra blank line before `package`; the test-scope `axon-messaging` test jar mentioned in the PR body. Nits kept: the dropped `id$1` precondition and `InaccessibleObjectException` assertion (parity of root-cause classes covers them), keys-only check of the `name` field, implicit `@MethodSource` names (the style of `ReflectKtTest`), "thrown as it is" for a `box-impl` failure.

New commits: `1074244585` (implementation) and `070277b118` (documentation).

Gates on `070277b118` (recheck fixes): `verify` 8158 tests, 0 failures, 0 checkstyle violations; the test class on Temurin 25, 47 tests; each commit builds; the formatter changes no added line; Qodana 83 problems of the accepted kinds only.

## Narrowed contract (2026-12-08)

Author decision, 2026-12-08: remove the exotic cases from the main code; fix the supported typical cases in the contract and throw on anything else ("point 2").

- Removed: resolving a failing event again through core to obtain its `TagResolutionException` (no production code catches that type) and the `IllegalStateException` for a value that changes between reads; the catch-all around kotlin-reflect with its fallback to a plain read; the lookup of companion object properties; the mapping of the interface default getter bridge; the `ValueClassProperty` and `ValueClassBoxer` classes and the `$delegate` name check.
- New rules: a tagged field or getter of a Kotlin class must be a property declared in that class, and any other tagged method a function declared in it; otherwise the resolver throws an `IllegalArgumentException` that names the member (a companion object property, a getter implemented in an interface). Synthetic bridges (generic overrides) are still read as core reads them. A member is boxed only when its JVM type is the parameter type of `box-impl`, which covers a nullable value class over a primitive and the delegate field. Any failure of a member is thrown as an `IllegalStateException` "Failed to resolve tag from field|method: <name>" with the original cause. A payload type without a value class property, or with an invalid tagged method, is still resolved by core as a whole.
- Tests: 40 (was 47). Removed: the closed-module harness and its two fixtures, the first-read and first-expansion tests, the no-second-read test, the companion, interface default getter, JvmSynthetic, renamed-backing-field and reused-item cases. Added: rejection of a companion property and an interface default getter, three failure cases with the member name, and an abstract property of an event interface (a typical case that goes through the normal path). Coverage of the resolver after a clean build: 83 of 83 lines, 100 of 101 branches (the synthetic non-bridge branch).
- Main code 329 to 254 lines; test class 744 to about 615 lines; the PR diff 16 to 14 files, about 1530 to 1290 added lines.
- KDoc, the Kotlin event sourcing docs page, the implementation commit message and the PR body describe the supported cases and the rejection; option B now names `TagResolutionException` as what core would give, without the second read.

New commits: `be879d9132` (implementation) and `d8f2e34638` (documentation).

Gates on `d8f2e34638`: `verify` 8150 tests, 0 failures, 0 checkstyle violations; the test class on Temurin 25, 40 tests; each commit builds; the formatter changes no added line; Qodana 72 problems, one of a new kind: `SameParameterValue` on the `Unprintable` fixture (always `"u"`), fixed by passing a UUID from `courseId()`.

### Run 9 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `d8f2e34638`. Mode: free OSS. Raw output `E/coderabbit-run-9.txt`. The binary replaced itself with 0.9.8 after the run; the pin was restored (0.9.7). Findings: 1 minor.

| Finding | Resolution |
|---------|------------|
| minor, resolver line 165: a `@delegate:EventTag` field of a delegated property whose value class wraps `Lazy` itself (`value class LazyId(val raw: Lazy<String>)`) has the JVM type of the `box-impl` parameter, so the delegate is boxed into the value class | Declined: a value class over `Lazy` as the type of a delegated property is outside the supported typical cases that the author chose on 2026-12-08; adding a name check for delegate fields back would reintroduce the special handling just removed |

Rejection message, author decision 2026-12-08: state the supported contract instead of listing exotic cases: "AnnotationBasedKotlinTagResolver supports tags on properties and functions declared in a Kotlin class only; the tagged member <name> of <class> is neither". The examples stay in the KDoc and the docs page. New commits: `fabbe35116` (implementation) and `49e969e14f` (documentation).

Gates on `49e969e14f` (rejection message): `verify` 8150 tests, 0 failures, 0 checkstyle violations; 40 tests on Temurin 25; each commit builds; the formatter changes no added line; Qodana 71 problems of the accepted kinds only.

## Review of the narrowed resolver and one exception type (2026-12-08)

Fresh agent on `49e969e14f` with compiled probes (`REVIEW-NARROWED.md` and `kc/P.kt` in the scratch folder): 1 major, 4 minor, 3 nits.

- M1: kotlinc adds a non-synthetic bridge to each implementing class for every interface member with a default body and copies its annotations; the narrowed rule rejected it, so turning the resolver on broke payloads that core tags correctly, even without value classes (`interface StudentEvent { @get:EventTag val studentTag: String get() = ... }`). Fixed as suggested, a simplification: every bridge is skipped in `taggedMembersOf`, because it forwards to a method that is found as well with the same annotations (the override, or the interface default method); the synthetic-bridge clause is gone. A value class getter implemented in an interface is now supported; only the companion object property stays rejected. New cases: a plain getter implemented in an interface (same tags as core) and a value class one, and an abstract property of a base class (m4).
- Exception type, author decision 2026-12-08 (asked why the resolver throws `IllegalArgumentException` and `IllegalStateException` while core throws only `TagResolutionException`): one new public `KotlinTagResolutionException` for both the rejected member and member failures; the PR body names a non-private `TagResolutionException` constructor in core as an alternative that would make it unnecessary.
- m1 (contract statements contradicted each other) and m2 (the exception type depends on the payload): KDoc, docs page, commit message and PR body now say "supported", list what is supported, and that a payload without value class properties fails with core's exception.
- m3 (tests large for the narrowed scope): dropped the null-by-reflection case, most of the null-wrapper case, the hidden-field case with `KotlinChildOfJavaClass` and `JavaTaggedBase`, the private value class case, and the fixtures `Remark`, `Outer`, `OptionalBox`, `Secret`. Kept the key cases (they pin `isJavaBlank`) and the reflection-stack test (it pins the documented claim that events are read through Java reflection only).
- n2: message reworded to "... supports tags on properties and functions declared in a Kotlin class only, but the tagged member <name> of <class> is not one". n3: the option B paragraph is shorter ("Alternatives in core").
- Kotlin `object` payload (m4): not added; it goes through the normal path.

Tests 39; coverage after a clean build 83 of 83 lines, 94 of 95 branches (an unmapped method that is not a function). Main code 255 lines plus the 31-line exception file; PR diff 14 files, 1235 added lines. New commits: `0c69f8f451` (implementation) and `c016c96528` (documentation).

Gates on `c016c96528`: `verify` 8149 tests, 0 failures, 0 checkstyle violations; 39 tests on Temurin 25; each commit builds; the formatter changes no added line; Qodana 62 problems of the accepted kinds only.

### Run 10 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `c016c96528`. Mode: free OSS. Raw output `E/coderabbit-run-10.txt`. The binary replaced itself with 0.9.8 after the run; the pin was restored (0.9.7). Findings: 1 major, the finding of run 9 again (a delegate field boxed when the value class wraps `Lazy`). Declined again, for the reason given under run 9.

## Recheck of the bridge and exception changes (2026-12-08)

Fresh agent on `c016c96528` with probes in both `-jvm-default` modes (`REVIEW-NARROWED-2.md` and `kc2/P2.kt` in the scratch folder): no major; skipping every bridge loses or changes no tag compared with core, the delegation to core is unaffected, no typical payload is rejected. 4 minor, 5 nits.

- m1: the rejection message said "declared in a Kotlin class only", but Java members are supported and the companion property is declared in Kotlin. Fixed: "... supports tags on the properties and functions of a payload class and its supertypes only, but the tagged member <name> of <class> is not one of them".
- m2: PR body and commit message: the exception reports read failures only of payloads the resolver resolves itself; "Every other supported member". Fixed.
- m3: the constructor of `KotlinTagResolutionException` is now `internal`, as core keeps its constructor private.
- m4: stale comment on the bridge removed.
- n1: "bridge methods aside" added (KDoc of `taggedMembersOf`, commit message, PR body). n2: the docs sentence on core's exception covers every payload handed to core. n5: `isBridge` checked before the annotation scan.
- n3: dropped the reflection-stack test with `ReadRecorder`, `JavaTaggedRecord`, `JavaChildOfKotlinClass` and `KotlinTaggedBase`. Kept the `Unprintable` case (dropping it left the field-failure and non-reflection-failure branches uncovered) and the key cases (they pin `isJavaBlank`). n4 (generic interface tagged on the interface): not added, both resolvers agree.

Tests 36; coverage after a clean build 84 of 84 lines, 94 of 95 branches. PR diff 12 files, 1142 added lines; PR body 497 words. New commits: `df90274298` (implementation) and `b678de6c51` (documentation).

Gates on `b678de6c51`: `verify` 8146 tests, 0 failures, 0 checkstyle violations; 36 tests on Temurin 25; each commit builds; the formatter changes no added line; Qodana 58 problems of the accepted kinds only.

### Run 11 (2026-12-08)

Version before the run: 0.9.7. Base BASE, head `b678de6c51`. Mode: free OSS. Raw output `E/coderabbit-run-11.txt`. The binary replaced itself with 0.9.8 after the run; the pin was restored (0.9.7). Findings: 1 minor, the finding of runs 9 and 10 again (a delegate field boxed when the value class wraps `Lazy`). Declined again, for the reason given under run 9. No other finding is open.

## Search after the work (step O, 2026-12-08)

GitHub API on AxonIQ/AxonFramework: #5328 open, last update 2026-12-07T10:44:37Z (the maintainer reply, no comment after it); #5374 open, last update 2026-12-07T08:58:18Z; #5372 open, last update 2026-12-07T12:13:58Z. `gh search prs "value class"` (open) finds only #5374; `gh search issues "TagResolver kotlin"` finds nothing. Nothing new since step A, nothing that stops the work.

Untouched refs: `E/untouched-after.txt` records the same refs as `E/untouched-before.txt` (the main working tree on `enhancement/5328/tag-resolver-property-access-strategy` at `02a61bbd5f`, the #5374 branch at `c3ecd4a9cb`, the six other worktrees); `diff` reports them equal. `E/diff-files-final.txt` lists the 12 changed files; none is outside `extensions/kotlin/` and `docs/`.

## Final state (2026-12-08)

### Base and branch

- BASE `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`, equal to upstream/main at step O.
- Branch `enhancement/5328/kotlin-tag-resolver`, head `b678de6c515144acc40bf28b640c2e4ce155c6b5`:
  - `df90274298354bb2fbbde4cc96971f6dc9186fb3` [#5328] Add AnnotationBasedKotlinTagResolver for Kotlin value class tags
  - `b678de6c515144acc40bf28b640c2e4ce155c6b5` [#5328] Document the AnnotationBasedKotlinTagResolver
- 12 files, 1142 added lines, 2 removed: resolver 255 lines, `KotlinTagResolutionException` 32 lines, test class 36 tests, two Java fixtures, docs pages and a compiled docs sample.

### Design decisions

The decisions recorded in `## Design decisions` above were revised on 2026-12-08 by the author's decisions recorded in the sections after `## Size of the pull request`. The final design:

- Opt-in `AnnotationBasedKotlinTagResolver` in `extensions/kotlin`, no change to core, never registered automatically (stored tags), docs explain registration and migration. Reason: the maintainer reply of 2026-12-07.
- A value class property is boxed through `box-impl` when the JVM type of its member equals the parameter type of `box-impl`; a mangled getter is keyed by the property name. Reason: the issue; the type check replaces separate checks for a value class held boxed and for delegate fields.
- Typical cases only (author decision): tags on the properties and functions that a payload class and its supertypes declare; bridges are skipped because they forward to a method that is found as well; any other tagged member of a Kotlin class (a companion object property) is rejected. Reason: keep the code and the review small; reject instead of silently tagging the underlying value.
- One exception type, `KotlinTagResolutionException` with an `internal` constructor, for the rejected member and member failures (author decision). Reason: core's `TagResolutionException` cannot be created outside core; one type as in core. The PR body offers a non-private core constructor and option B as alternatives.
- Payload types without a value class property, or with an invalid tagged method, are resolved by core as a whole. Reason: identical tags and failures for them without repeating core.
- The rejection message states the contract, not examples (author decision).

### Verification evidence

Final head `b678de6c51`, upstream `a43b1e85c1`:
- `./mvnw -B -V -pl common,eventsourcing,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test,docs/_samples-kotlin -am verify` on Temurin 21 (`E/verify-j21.log`): exit 0, 8146 tests, 0 failures, 0 errors, 682 skipped, 0 checkstyle violations in 13 modules.
- The test class on Temurin 25 (`E/test-j25.log`): 36 tests, 0 failures.
- Each commit builds with `-DskipTests` (`E/commit-1.log`, `E/commit-2.log`).
- Coverage of the resolver after a clean build (own check): 84 of 84 lines, 94 of 95 branches; the missed branch is a tagged method of a Kotlin class that is neither a getter nor a declared function.

### Code style and Qodana

- IntelliJ formatter with `axon_code_style.xml` on the added Java and XML files (`E/format.log`): no added line changes; `pom.xml` is reported for its unchanged line 18, as on BASE.
- Qodana JVM Community 2026.3 with the IntelliJ project profile and `--diff-start=BASE` (`E/qodana.log`): 58 problems, all of the accepted kinds (UnusedSymbol, unused, SameReturnValue, FieldCanBeLocal, EmptyMethod) on reflection fixtures; no suppression, no baseline.
