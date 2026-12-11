# Handoff: answer to the third CodeRabbit review of AxonIQ/AxonFramework#5387 (261211-axc)

## Live state (Task 1)

Read with GET requests and read-only API calls only, on 2026-12-11 between 01:23:51Z and 01:25:00Z (UTC). Login of the
authenticated account, the author who owns the fork: `aanbrn`.

- AxonIQ/AxonFramework#5387: open, not a draft, head `4555efa250d4dfee8f9ffee1d29a5684ca350c5e` (the published head
  `PUB`), review decision `REVIEW_REQUIRED`, `updatedAt` 2026-12-11T00:41:55Z. Review requests pending from `schananas`,
  `hatzlj` and `MateuszNaKodach`.
- Comments of #5387: the CodeRabbit walkthrough 7514419646 (created 2026-12-08T10:44:35Z, last updated
  2026-12-11T00:41:55Z, by the review of `PUB`), the author's comment 7518240648 (2026-12-08T13:19:59Z, edited
  2026-12-08T14:30:59Z) and the author's comment 7605449155 (2026-12-11T00:34:29Z, the short text posted on 2026-12-11).
- Reviews of #5387: seven, all `COMMENTED`, by `coderabbitai[bot]` (2026-12-08T10:56:43Z, 13:30:14Z, 14:37:41Z and
  2026-12-11T00:41:48Z) and by the author (2026-12-08T13:19:57Z, 14:31:08Z, 14:31:11Z). The newest is review
  6290923839 of CodeRabbit, state `COMMENTED`, submitted 2026-12-11T00:41:48Z on commit `PUB`, body of 7958 characters.
- Review 6290923839 holds two inline comments, both in `docs/reference-guide/modules/extensions/pages/kotlin/eventsourcing.adoc`
  at `PUB`, and one architecture row in its body:
  - 4881477583, "Separate delegation from failure.", Minor, Functional Correctness, line 68.
  - 4881477590, "Describe old keys for value classes wrapping maps.", Minor, Data Integrity & Integration, line 93.
  - the architecture row, minor, on `AggregateBasedJpaEventStorageEngine` and the either-form sourcing criteria.
- Review comments of #5387 after the recorded ones (the thread replies of 2026-12-08): only 4881477583 and 4881477590,
  both by `coderabbitai[bot]` at 2026-12-11T00:41:48Z. No review comment, comment or review by a maintainer, and no reply
  to any thread, after 2026-12-11T00:41:48Z.
- Check runs of `PUB`: `CodeRabbit` success, `Test and Build on JDK 21` success (two runs), `Test and Build on JDK 25`
  success (two runs), `build` success, `Dependabot PR Automation` skipped, `dependabot-auto-merge` skipped. The commit
  status `license/cla` is `success`, so the combined state is `success`.
- Fork branch `enhancement/5328/kotlin-tag-resolver` of `aanbrn/AxonFramework`: `4555efa250d4dfee8f9ffee1d29a5684ca350c5e`.
- Compare `96d45932073b1af27d1d5b7207a0b668d72dbc24...4555efa250d4dfee8f9ffee1d29a5684ca350c5e` on AxonIQ/AxonFramework:
  `["ahead",7,0]`, a fast-forward of seven commits.
- head_ref_force_pushed events: <none> (the timeline of #5387 holds no such event).
- Upstream `main`: `292888621193010cf31637c2290113b4bc53f31b`, committed 2026-12-10T13:15:10Z, unchanged since the
  record.
- AxonIQ/AxonFramework#5392: open, not a draft, head `a4367c291d3230d981533c5a9b4c45c73e09ebce`, review decision
  `REVIEW_REQUIRED`, `updatedAt` 2026-12-11T00:34:17Z, review requests pending from `schananas`, `hatzlj` and
  `MateuszNaKodach`. Its comments are the CodeRabbit walkthrough 7568239276 (last updated 2026-12-10T00:20:08Z) and the
  author's comments 7570203047, 7570590187 and 7605444880 (2026-12-11T00:34:17Z). Its reviews are the three of
  CodeRabbit and the author, the last at 2026-12-10T00:20:04Z. Its review comments are 4864862199 (CodeRabbit) and
  4865620202 (the author). Nothing came after comment 7605444880, and no maintainer commented or reviewed.
- Posted comments: 7605444880 on #5392 (user `aanbrn`, created and last updated 2026-12-11T00:34:17Z) and 7605449155 on
  #5387 (user `aanbrn`, created and last updated 2026-12-11T00:34:29Z).
- Comparison of each posted comment body with its text in UP-0004 (`Comment on AxonIQ/AxonFramework#5392 ...` and
  `Comment on AxonIQ/AxonFramework#5387 ...`), the lines of each paragraph joined with one space: equal for both, apart
  from the trailing newline of the posted body.
- Comparison of the live body of #5387 with the body edit: each of the six `After:` blocks of `Proposed edit of the pull
  request body ...`, its lines joined with one space, occurs in the live body as a fixed string; the six changes are
  present.
- Maintainer check: every comment, review and review comment after the recorded ones was written by the author or by
  `coderabbitai[bot]`. No other login wrote on #5387 or #5392.

Path: continue

## Sync

UP_MAIN=292888621193010cf31637c2290113b4bc53f31b

Live upstream `main` read through the API on 2026-12-11, committed 2026-12-10T13:15:10Z, unchanged since 261210-sdr.
`<R>/scripts/sync-axc.sh` compared the blobs at `BASE` with those at `UP_MAIN` for every file of `BASE..PUB` and
the core files `AnnotationBasedTagResolver`, `TagResolver`, `ReflectionUtils`, `AnnotationUtils`,
`AggregateBasedEventStorageEngineUtils` and `AggregateBasedJpaEventStorageEngine`: 18 paths, all `same`,
`result=0` (`<E>/sync-axc.log`). No rebase is needed.

## Start

2026-12-11, main session. `<E>/refs-before-axc.txt` written (277 lines) before any write in the clone. #5387 open at
`PUB`. Scripts copied with `-axc` names and `PUB` = `4555efa250` as the start of every commit loop: `g-axc.sh`,
`t-axc.sh`, `fmt-axc.sh`, `qodana-axc.sh`, `qodana-gates-axc.sh` (comparison base `<E>/qodana-sdr.sarif.json`,
the SARIF of the tree of `PUB`, not overwritten) and `cr-run18-axc.sh`; new: `sync-axc.sh` and `probe-f2-axc.sh`.
Docker was running.

## Verification of the findings

Inline 4881477583 (routing and failure sentence, `ADOC:68`, and the class KDoc at `KT:73-75`, which repeats it).
`KT:90` hands the whole payload to the delegate `AnnotationBasedTagResolver` when `taggedMembersOf` returns
`null`, which it does in two cases:

- `KT:116-118`: a tagged method with parameters or a `void` return is met. Core then throws
  `TagResolutionException` from `assertValidTagMethod` (`AnnotationBasedTagResolver.java:195-209` at `BASE`).
  Covered by `same failures as the AnnotationBasedTagResolver for invalid tagged functions` (KTT 147-158, 310-320).
- `KT:122`: no tagged member `differsFromDefault` (`KT:192`: `holdsUnderlyingValue || name != defaultName`). This
  covers a payload without value class members, a `@delegate:` field (`KT:177`), a nullable value class over a
  primitive, whose field holds the boxed value (`KT:178-179`), and a value class member whose name and value need no
  change. Core then resolves the payload; a failure in reading a member is its `TagResolutionException`
  (`AnnotationBasedTagResolver.java:154-160`). Covered by `same tags as the AnnotationBasedTagResolver` (the
  `Seats?` rows at KTT 183 and 189) and the `@delegate:` test at KTT 111-140. A failing read in a delegated payload
  has no Kotlin test: it is core's behaviour and core's tests cover it.

The sentence "A payload without value class members, or with an invalid tagged function, is handed to
`AnnotationBasedTagResolver` as a whole and fails with an `AnnotationBasedTagResolver.TagResolutionException`
instead" joins the routing and the failure, so it reads as if every delegated payload fails, and its condition names
only one of the cases of `KT:122`. The finding holds.

Inline 4881477590 (value classes that wrap a collection): the probe below shows that the default resolver expands the
wrapped `Map` or `List` and the Kotlin resolver gives one tag with the `toString()` of the value class. The finding
holds, and it goes further than its text: the key sentence of the migration note at `ADOC:93` says a getter tagged
without a key keeps its entry keys when "its value is a `Map`", which is true only for a value class that implements
`Map` itself. For a value class that wraps a `Map` the entry tags `region=EU` become one tag `labels=...`. No KTT
row covers a value class that wraps a collection without being one.

Architecture row (aggregate-based storage). `git grep` at `PUB` finds one aggregate-based engine:
`eventsourcing/.../jpa/AggregateBasedJpaEventStorageEngine.java:101`. On append it calls `assertValidTags` (one tag
per event, `:199`) and maps each event with `resolveAggregateType` (the tag key) and `resolveAggregateIdentifier`
(the tag value, `AggregateBasedEventStorageEngineUtils.java:64-72`), sequenced per identifier by the
`AggregateSequencer` (`:247-262`); the entry table has a unique index on `aggregateIdentifier,aggregateSequenceNumber`
(`AggregateEventEntry.java:47`), which is the conflict check. On sourcing, each criterion is read as one aggregate
stream by its identifier (`:268-300`, `queryEventsBy`), and the streams of several criteria are concatenated
(`MessageStream::concatWith`). So after a switch the same entity is stored under a new identifier, starting again at
sequence 0, and criteria that match both values read two streams one after the other; the unique index does not relate
them. No jar of an Axon Server connector with an aggregate-based engine is in the local Maven repository, so the guide
names the verified JPA engine only. The finding holds; the guide states no conflict guarantee for criteria matching
both values on any store (thread 4841494153).

## Probe of finding 2

`<R>/scripts/probe-f2-axc.sh`, log `<E>/probe-f2-axc.log` (`HEAD=PUB`, `exit 0`): a copy of `PUB` with the test
class `ProbeWrappedCollectionsTest` (value classes `ProbeLabels(val data: Map<String, String>)` and
`ProbeItems(val data: List<String>)`, each tagged through `@field:EventTag` and `@get:EventTag`, without and with a
key), run on JDK 21 offline with `-pl extensions/kotlin/kotlin -am test`; the copy was deleted. Output:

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

The default resolver expands the wrapped collection (entry keys for a `Map` without a key, one tag per value or item
otherwise, and the mangled key `items-5NH899c` for a `List` getter without a key); the Kotlin resolver gives one tag
with the `toString()` of the value class under the property name or the given key. The probe agrees with the finding.

## Fixes

Three new commits on `PUB`, one per finding, none rewriting `PUB` or below:

- `0e0d44253a` `[#5328] Separate delegation from failure in the tag resolver docs` (inline 4881477583). `ADOC:68`
  before: "A payload without value class members, or with an invalid tagged function, is handed to
  `AnnotationBasedTagResolver` as a whole and fails with an `AnnotationBasedTagResolver.TagResolutionException`
  instead." After, three sentences: "A payload whose tagged members all get the same tags as with
  `AnnotationBasedTagResolver` is handed to it as a whole." "So is a payload with a tagged function that has parameters
  or returns nothing, which it rejects." "A failure in resolving such a payload is an
  `AnnotationBasedTagResolver.TagResolutionException`." The class KDoc (`KT:72-76`) says the same: a supported payload
  type whose tagged members all get the same tags as with the `AnnotationBasedTagResolver`, or that has an invalid
  tagged method, is resolved as a whole by it, so a failure there is its `TagResolutionException`. Decision: "all get
  the same tags" names the condition of `KT:122` exactly (`differsFromDefault` false for every member) without listing
  internal cases, so it stays true for the delegated property and the nullable value class over a primitive.
- `5cf506f236` `[#5328] Describe the old tags of value classes wrapping collections` (inline 4881477590). The key
  sentence of the migration note ("... to `courseId`, unless its value is a `Map`, which keeps its entry keys.", 282
  columns) is split into one sentence per line; "its value is a `Map`" becomes "whose value class is itself a `Map`",
  and two sentences are added: "A value class that wraps a `Map` or an `Iterable` without being one was tagged once
  per wrapped entry or item." "Now it gets one tag with the `toString()` of the value class." The behaviour stays. A row
  "value classes wrapping a Map and a List, tagged as one value instead of expanded" in the `ValueClasses` table
  (fixture `WrappedCollections` over the existing `Box<T>`) asserts `labels=box_{region=eu}` and `item=box_[a, b]` and
  that core's tags differ; it passed on the working tree on `PUB` (`<E>/test-f2-axc.log`, 40 tests, 0 failures), a
  characterization, not a defect fix.
- `b8165a0241` `[#5328] Restrict the migration options on aggregate-based storage` (architecture row). Three sentences
  before the two options of the IMPORTANT block: "With the `AggregateBasedJpaEventStorageEngine`, the value of an
  event's single tag is the identifier of its aggregate." "After a switch, the new events of an entity are stored under
  a new identifier, with a sequence that starts again." "Its old and new events are not checked for conflicts with each
  other, so with this engine only the first option applies." Decision: the engine is named because it is the only
  aggregate-based engine verified; no conflict guarantee is stated for criteria matching both values on any store.

- `f7814d5629` `[#5328] State that other cases behave as AnnotationBasedTagResolver` (from local CodeRabbit run 18,
  author decision of 2026-12-11). The guide gains, after the list of differences: "Otherwise the resolver behaves as
  `AnnotationBasedTagResolver`, also in what it rejects, apart from the rejection below." and, after the supported
  companion members: "A payload that is itself a value class can be tagged on its underlying property only." "Kotlin
  compiles its other members to static methods that take the underlying value, so tags on them are rejected." The class
  KDoc says the same. A row "a computed property of a value class payload" (`ComputedLabel`) in `same failures as the
  AnnotationBasedTagResolver for invalid tagged functions` pins that both resolvers throw the same
  `TagResolutionException`; it passed on the working tree (`<E>/test-f4-axc.log`, 41 tests, 0 failures). The fixture first took a constant `Int`,
  which Qodana reported as `SameParameterValue`, a kind outside the accepted set; it now wraps `courseId()`, folded into
  the commit above `PUB` (`<E>/test-f4b-axc.log`, 41 tests, 0 failures). Decision: the
  author decided on 2026-12-11 to answer the finding by closing the contract (the narrowed contract of 2026-12-08)
  instead of supporting such members, and to keep the support of companion members added by `3b2ab8b047`.

Sentence per line: read, 15 added lines, each one whole sentence

NEW_COMMITS=4
GATES=green

## Gates

On head `f7814d5629` against `UP_MAIN`:

- `verify` of the module and its dependencies on JDK 21: exit 0, 0 failures, 0 Checkstyle violations
  (`<E>/verify-j21-axc.log`). The first run on `b8165a0241` failed once in
  `PooledStreamingEventProcessorTest.resumesOnceTheSourceStopsFailingEveryStream`, a core test outside the change
  (`<E>/verify-j21-axc-run1-flaky.log`); the rerun and every later run passed.
- `AnnotationBasedKotlinTagResolverTest` on JDK 25: 41 tests, 0 failures (`<E>/test-j25-axc.log`).
- Each of the four new commits alone with `-DskipTests` in `X`: exit 0 (`<E>/commit-axc-1.log` to `-4.log`); `X` back
  at `BASE`.
- Formatter dry run: only the known line 18 of the module's `pom.xml`; both Java fixtures formatted well.
- Qodana: the planted probe reported first (2 problems); the head has 70 problems against 69 at `PUB`, all of accepted
  kinds and none in main code. Beyond `<E>/qodana-sdr.sarif.json`, one problem is new and listed for the author:
  `UnusedSymbol` at `AnnotationBasedKotlinTagResolverTest.kt:676`, "Property "label" is never used", on the
  `ComputedLabel` fixture that only reflection reads.

## Local CodeRabbit review

- Run 18, 2026-12-11: CLI 0.9.7 before the run (0.9.9 after its self-update, pin restored to 0.9.7), head
  `b8165a0241`, base `BASE`, `review --committed --plain`, output `<E>/coderabbit-run-18.txt`. No verified finding; one
  unverified finding at `KT:117-118`: does the guard for a tagged method with parameters reject a computed tagged
  property of a payload that is itself a value class? Probe `<R>/scripts/probe-cr18-axc.sh`, log
  `<E>/probe-cr18-axc.log`:

```text
PROBE ProbeEnrollment annotated: getSeats-IlK9sGE(int) static=true ann=[EventTag]
PROBE ProbeEnrollment default=THROWS TagResolutionException: The @EventTag annotated method [public static final int org.axonframework.extension.kotlin.eventsourcing.ProbeEnrollment.getSeats-IlK9sGE(int)] should not contain any parameters as none are allowed on event Tag providers
PROBE ProbeEnrollment kotlin=THROWS TagResolutionException: The @EventTag annotated method [public static final int org.axonframework.extension.kotlin.eventsourcing.ProbeEnrollment.getSeats-IlK9sGE(int)] should not contain any parameters as none are allowed on event Tag providers
PROBE ProbeEnrollmentPlain annotated: getLabel-impl(int) static=true ann=[EventTag]
PROBE ProbeEnrollmentPlain default=THROWS TagResolutionException: The @EventTag annotated method [public static final java.lang.String org.axonframework.extension.kotlin.eventsourcing.ProbeEnrollmentPlain.getLabel-impl(int)] should not contain any parameters as none are allowed on event Tag providers
PROBE ProbeEnrollmentPlain kotlin=THROWS TagResolutionException: The @EventTag annotated method [public static final java.lang.String org.axonframework.extension.kotlin.eventsourcing.ProbeEnrollmentPlain.getLabel-impl(int)] should not contain any parameters as none are allowed on event Tag providers
```

  Confirmed, and core behaves the same, so it is no regression; the guide and the KDoc claimed support for the
  properties and functions of any Kotlin class. Resolved by `f7814d5629` (see `## Fixes`), not by new behaviour.
- Run 19, 2026-12-11: CLI 0.9.7 before the run (0.9.9 after its self-update, pin restored to 0.9.7), head
  `f7814d5629`, base `BASE`, `review --committed --plain`, output `<E>/coderabbit-run-19.txt`. No verified finding; one
  unverified finding at `JavaChildOfKotlinValueClassHolder.java:19-29`: do the Kotlin test sources and the Java
  fixtures, which reference each other, compile in this module? Refuted by the build: `kotlin:test-compile` runs before
  `compiler:testCompile`, which compiles the 2 Java fixtures (`<E>/verify-j21-axc.log`), and the 41 tests that use them
  pass on JDK 21 and 25. No change.

CR_LAST_HEAD=f7814d562923109a861d9cbcd6bd7bf97764698a
