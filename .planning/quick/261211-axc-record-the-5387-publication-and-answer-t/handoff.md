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

- `66c516d0cf` `[#5328] Separate delegation from failure in the tag resolver docs` (inline 4881477583). `ADOC:68`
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
- `1798969d62` `[#5328] Describe the old tags of value classes wrapping collections` (inline 4881477590). The key
  sentence of the migration note ("... to `courseId`, unless its value is a `Map`, which keeps its entry keys.", 282
  columns) is split into one sentence per line; "its value is a `Map`" becomes "whose value class is itself a `Map`",
  and two sentences are added: "A value class that wraps a `Map` or an `Iterable` without being one was tagged once
  per wrapped entry or item." "Now it gets one tag with the `toString()` of the value class." The behaviour stays. A row
  "value classes wrapping a Map and a List, tagged as one value instead of expanded" in the `ValueClasses` table
  (fixture `WrappedCollections` over the existing `Box<T>`) asserts `labels=box_{region=eu}` and `item=box_[a, b]` and
  that core's tags differ; it passed on the working tree on `PUB` (`<E>/test-f2-axc.log`, 40 tests, 0 failures), a
  characterization, not a defect fix.
- `8b12b4b139` `[#5328] Restrict the migration options on aggregate-based storage` (architecture row). Three sentences
  before the two options of the IMPORTANT block: "With the `AggregateBasedJpaEventStorageEngine`, the value of an
  event's single tag is the identifier of its aggregate." "After a switch, the new events of an entity are stored under
  a new identifier, with a sequence that starts again." "Its old and new events are not checked for conflicts with each
  other, so with this engine only the first option applies." Decision: the engine is named because it is the only
  aggregate-based engine verified; no conflict guarantee is stated for criteria matching both values on any store.

- `f2ec1bb865` `[#5328] State what the tag resolver supports beyond the default one` (subject reworded in round 2) (from local CodeRabbit run 18,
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


The review rounds changed the wording of all four commits, folded into each above `PUB`; each change is recorded
under `## Fresh-agent rounds` and `## Codex review`, and the final sentences are those of `HEAD`.

Sentence per line: read, 19 added lines, each one whole sentence

NEW_COMMITS=4
GATES=green

## Gates

On the final head `f2ec1bb865` against `UP_MAIN` (and on every earlier head of this task, with the same results):

- `verify` of the module and its dependencies on JDK 21: exit 0, 0 failures, 0 Checkstyle violations
  (`<E>/verify-j21-axc.log`). The first run, on `b8165a0241`, failed once in
  `PooledStreamingEventProcessorTest.resumesOnceTheSourceStopsFailingEveryStream`, a core test outside the change
  (`<E>/verify-j21-axc-run1-flaky.log`); the rerun and every later run passed.
- `AnnotationBasedKotlinTagResolverTest` on JDK 25: 41 tests, 0 failures (`<E>/test-j25-axc.log`).
- Each of the four new commits alone with `-DskipTests` in `X`: exit 0 (`<E>/commit-axc-1.log` to `-4.log`); `X` back
  at `BASE`.
- Formatter dry run: only the known line 18 of the module's `pom.xml`; both Java fixtures formatted well.
- Qodana: the planted probe reported first (2 problems); the head has 70 problems against 69 at `PUB`, all of accepted
  kinds and none in main code. Beyond `<E>/qodana-sdr.sarif.json`, one problem is new and listed for the author:
  `UnusedSymbol` at `AnnotationBasedKotlinTagResolverTest.kt:676`, "Property "label" is never used", on the
  `ComputedLabel` fixture that only reflection reads. On `18594a5815` the fixture took a constant, reported as
  `SameParameterValue` outside the accepted kinds; fixed before `f7814d5629`.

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
  properties and functions of any Kotlin class. Resolved by `f2ec1bb865` (see `## Fixes`), not by new behaviour.
- Run 19, 2026-12-11: CLI 0.9.7 before the run (0.9.9 after its self-update, pin restored to 0.9.7), head
  `f7814d5629`, base `BASE`, `review --committed --plain`, output `<E>/coderabbit-run-19.txt`. No verified finding; one
  unverified finding at `JavaChildOfKotlinValueClassHolder.java:19-29`: do the Kotlin test sources and the Java
  fixtures, which reference each other, compile in this module? Refuted by the build: `kotlin:test-compile` runs before
  `compiler:testCompile`, which compiles the 2 Java fixtures (`<E>/verify-j21-axc.log`), and the 41 tests that use them
  pass on JDK 21 and 25. No change.

- Run 20, 2026-12-11: CLI 0.9.7 before the run (0.9.9 after its self-update, pin restored to 0.9.7), head
  `5af9324214`, base `BASE`, `review --committed --plain`, output `<E>/coderabbit-run-20.txt`. A first attempt on
  `d986dc1b40` ended with "Connection failed: WebSocket closed" and reviewed nothing. No verified finding; one
  unverified finding at `KT:233-234`: does the boxed getter that `-Xjvm-expose-boxed` adds to a tagged value class
  property make the resolver throw? Probe `<R>/scripts/probe-cr20-axc.sh` (through `@JvmExposeBoxed`), log
  `<E>/probe-cr20-axc.log`:

```text
PROBE ProbeExposed annotated: getProbeId-fElevKw():String bridge=false synthetic=false, getProbeId():ProbeId bridge=false synthetic=false
PROBE ProbeExposed default=[probeId-fElevKw=a, probeId=id-a]
PROBE ProbeExposed kotlin=THROWS KotlinTagResolutionException: AnnotationBasedKotlinTagResolver supports tags in a Kotlin class on its properties and functions and on those of its companion object only, but the tagged member getProbeId of org.axonframework.extension.kotlin.eventsourcing.ProbeExposed is none of them
PROBE ProbeExposedKeyed annotated: getProbeId-fElevKw():String bridge=false synthetic=false, getProbeId():ProbeId bridge=false synthetic=false
PROBE ProbeExposedKeyed default=[f=p, id=b, id=id-b]
PROBE ProbeExposedKeyed kotlin=THROWS KotlinTagResolutionException: AnnotationBasedKotlinTagResolver supports tags in a Kotlin class on its properties and functions and on those of its companion object only, but the tagged member getProbeId of org.axonframework.extension.kotlin.eventsourcing.ProbeExposedKeyed is none of them
```

  Confirmed: the resolver rejects the boxed getter as another member, with no silent wrong tag, while core tags the
  property twice (a gray zone of core, for the todo on its contract). Outside the contract; the author chose on
  2026-12-11 to document it instead of supporting it: `f2ec1bb865` names the boxed getter in the guide, the KDoc and
  the commit message, and the body names it.

- Run 21, 2026-12-11: CLI 0.9.7 before the run (0.9.9 after its self-update, pin restored to 0.9.7), head
  `f2ec1bb865`, base `BASE`, `review --committed --plain`, output `<E>/coderabbit-run-21.txt`. "No new findings", one
  previous finding (the boxed getter of run 20, now documented).

CR_LAST_HEAD=f2ec1bb865033a791b2fac3f10dc7cbc38153a2c

## Drafts

- `draft-reply-4881477583.md`, reply in the thread of inline comment 4881477583, names `66c516d0cf` and `f2ec1bb865`.
- `draft-reply-4881477590.md`, reply in the thread of inline comment 4881477590, names `1798969d62`; the old tags come
  from `## Probe of finding 2`.
- `draft-comment-static-members.md`, a pull request comment with the question to `@smcvb` whether tags on static members
  are intended (added on the author's decision of 2026-12-11; split from the architecture comment after round 2, so
  that each comment keeps one topic and the question opens with the mention).
- `draft-comment-architecture.md`, a pull request comment, names `8b12b4b139` and the earlier `96d4593207`. A comment and
  not a thread reply, because the row sits in the review body outside any line thread, the architecture findings of the
  first review were answered the same way on 2026-12-08, and each thread then keeps one topic.

## Body edit

`pr-body-edit.md` is the live body (read 2026-12-11) with these changes; the CodeRabbit summary is unchanged.

- Second bullet: "and so are Java payloads" becomes "and so are members declared in Java classes". This was already
  imprecise at `PUB` (a Java subclass inherits the Kotlin tag of a value class property, Codex C-F05); it is a
  deliberate extra correction, shown to the author. "A payload type without a tagged value class member is resolved by
  core as a whole." becomes "A payload type of supported members, none of which needs boxing or a different default
  key, or with an invalid tagged function, is resolved by core as a whole. Beyond these differences and what is
  described below, it supports nothing that `AnnotationBasedTagResolver` does not support."
- Third bullet: "such as an enum entry" becomes "such as an enum entry or the boxed getter that `@JvmExposeBoxed`
  adds to a value class property" (local CodeRabbit run 20); after "and `@JvmStatic` functions and getters." the
  sentence "A value class payload cannot be tagged on
  the properties and functions it declares, other than its underlying property, because Kotlin compiles them to static
  methods that take the underlying value, as in core." is added.
- Migration bullet: "(and keys, for a mangled getter or function)" becomes "(and keys, for a mangled getter or
  function, and the expanded entries or items of a value class that wraps a `Map` or an `Iterable`)"; "... do not help
  a creation command handled without loading." becomes "... do not help a creation command handled without loading,
  and with the aggregate-based `AggregateBasedJpaEventStorageEngine`, where the tag value is the aggregate identifier,
  the resolver has to be registered before the first event."
- Verification: "(39 tests in four nested groups" becomes "(41 tests in four nested groups".

## Fresh-agent rounds

- Round 1: major 1, minor 2, nit 4 (`review-fresh-1.md`).
  - F-01 (major): the boundary for a value class payload was too wide; companion members and interface members of such
    a payload are tagged by both resolvers. Fixed in `f2ec1bb865`: only the properties and functions the value class
    declares, other than its underlying property, are named as rejected, in the guide, the KDoc and the commit message.
  - F-02 (minor): the body named key changes only for a mangled getter or function. Fixed in `pr-body-edit.md`, with
    the grammar of the aggregate clause.
  - F-03 (minor): "the last review" in the comment would point at a later review. Fixed: "the CodeRabbit review of
    4555efa250".
  - F-04 (nit): a payload with an unsupported member and an invalid function is not handed over. Fixed: "a payload of
    supported members" in the guide and the reply.
  - F-05 (nit): the reading failure is a second difference. Fixed: "except as described below".
  - F-06 (nit): the aggregate-based sentences referred forward to the options. Fixed: moved after the options, ending
    with the registration advice.
  - F-07 (nit): the row pins only the new tags. Answered: the old tags are the expansion of `AnnotationBasedTagResolver`,
    covered by its own tests, and the commit and the reply promise only the new tags.


- Round 2 (confirming, Codex C-F01 to C-F05): major 1, minor 4, nit 3 (`review-fresh-2.md`).
  - F-01 (major): a value class payload that overrides an interface property is rejected by both resolvers, but with
    a `KotlinTagResolutionException` here and a `TagResolutionException` in core, depending on the order of
    `getDeclaredMethods`, so "behaves as `AnnotationBasedTagResolver`, also in what it rejects" was false. Fixed in
    `f2ec1bb865` without a code change (author decision, below): the boundary now promises nothing beyond core, and a
    tag that core rejects is rejected here too, possibly with a `KotlinTagResolutionException`.
  - F-02 (minor): "it" had no antecedent. Fixed in `66c516d0cf`: "goes to the default resolver".
  - F-03 (minor): the body did not name the value class payload exception. Fixed in `pr-body-edit.md`.
  - F-04 (minor): the "members declared in Java classes" correction is outside the new commits. Kept as a deliberate
    extra correction, shown to the author.
  - F-05 (minor): the question to `@smcvb` came before the answer to the architecture finding. Fixed: a separate
    comment, `draft-comment-static-members.md`.
  - F-06 (nit): "old and new events are not checked" was loose. Fixed in `8b12b4b139` and the comment: "an append under
    one identifier is then not checked against the events appended under the other"; "does not keep one aggregate
    history".
  - F-07 (nit): the body said "aggregate-based storage". Fixed: "the aggregate-based `AggregateBasedJpaEventStorageEngine`".
  - F-08 (nit): "a function returning a value class that is tagged". Fixed in `1798969d62`: "a tagged function without
    a key that returns a value class".

- Round 3: major 0, minor 3, nit 4 (`review-fresh-3.md`). The rounds end here.
  - F-01 (minor): the two identifiers are read in no defined order (`OrEventCriteria.flatten()` collects into a set).
    Fixed in `8b12b4b139` (guide and message) and the comment.
  - F-02 (minor): the Axon Server aggregate-based engine is not named. Answered: its code is not in the upstream
    repository, so its use of the tag value cannot be verified; the texts name only the verified JPA engine.
  - F-03 (minor): the "members declared in Java classes" correction. Kept as a deliberate extra correction, shown to the
    author.
  - F-04 (nit): `region=EU` was already in a code span in the reply; no change.
  - F-05 (nit): the KDoc boundary sentence was nested. Fixed in `f2ec1bb865` with the proposed two sentences.
  - F-06 (nit): the row of a computed property sits in the source for invalid tagged functions. Answered: the comment
    on the row says why it belongs there.
  - F-07 (nit): the verification line of the body. Answered: `verify` on JDK 21 and the test class on JDK 25 run on
    every head (`## Gates`).

FRESH_AUTHOR_ASKED=2026-12-11: rounds 1 and 2 each found a major finding; the author chose to narrow the boundary to
"supports nothing beyond `AnnotationBasedTagResolver`" without a code change, to split the question to `@smcvb` into its
own comment, and to go on with a third round.

FRESH_ROUNDS=3

## Codex review

`review-codex-axc.md`, model and effort from the config, read-only sandbox without network (so the live GitHub texts
were not compared). Dispositions:

- C-F01 (HIGH): "all get the same tags" did not match `differsFromDefault`. Fixed in `66c516d0cf`: "none of which needs
  boxing or a different default key", in the guide, the KDoc, the commit message, the reply, the comment and the body.
- C-F02 (HIGH): same as fresh F-01, fixed in `f2ec1bb865`.
- C-F03 (HIGH): the old expansion holds only when the JVM member holds the wrapped value. Fixed in `1798969d62` and the
  reply; the other parts (a value class that is itself a `Map`, unmangled getters) are already stated by the note.
- C-F04 (HIGH): a key-only change keeps the identifier. Fixed in `8b12b4b139` and the comment: "when a switch changes
  that value".
- C-F05 (HIGH): Java payloads can inherit the Kotlin tag. Fixed in the body: "members declared in Java classes".
- C-F06 (HIGH): the creation warning predates these commits and describes the default criteria, which the published
  reply in thread 4841494182 states; no change.
- C-F07 (MEDIUM): same as fresh F-07, answered there.
- C-F08 (MEDIUM): the CodeRabbit summary follows the footer in the live body because CodeRabbit appends it; the body
  keeps the live layout, and `kotlin-reflect` is a sentence the commits do not touch; no change.

The HIGH findings that changed statements got the confirming round 2 under `## Fresh-agent rounds` (step D).

## Deviation from the plan

`draft-comment-static-members.md` opens with an `@smcvb` mention, which the drafts verify line of Task 3 (no line
starting with `@`) forbids: the plan assumed that no text asks a maintainer to decide. The author decided on 2026-12-11
to ask whether tags on static members are intended, and the upstream-contribution skill requires such a comment to open
with the mention. That line is run with this file excluded; every other draft passes it unchanged.


## Refs after

`<E>/refs-after-axc.txt`, 277 lines, equal to `<E>/refs-before-axc.txt` apart from the branch
`enhancement/5328/kotlin-tag-resolver` and the worktrees `W`, `X` and `Q`: the branch and `W` at `f2ec1bb865`, `Q` at
`f2ec1bb865`, `X` at `BASE`, and the fork branch still at `PUB`. Final commits:

```text
66c516d0cf [#5328] Separate delegation from failure in the tag resolver docs
1798969d62 [#5328] Describe the old tags of value classes wrapping collections
8b12b4b139 [#5328] Restrict the migration options on aggregate-based storage
f2ec1bb865 [#5328] State what the tag resolver supports beyond the default one
```
