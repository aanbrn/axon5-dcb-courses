---
id: "UP-0001"
product: "axon"
product-version: "5.4.2"
status: "reported"
workaround: true
upstream: ["https://github.com/AxonIQ/AxonFramework/issues/5326"]
reported: "2026-11-23"
updated: "2026-12-31"
---

# UP-0001: No public extension point to observe the conditional append of a decision

## Symptom

The command service records one decision record per command attempt: the criteria the decision sourced, the events it
saw, the append condition (criteria and consistency marker) that was sent to the store, the tagged events it appended,
the consistency marker after the commit and the verdict of the store, including the event that caused a conflict.
Axon Framework 5.4.2 has no public type that reports these facts. The public `EventStore` and `EventStoreTransaction`
show only some of them, and only through workarounds (see the reproduction). The one place where all of them meet is
the `@Internal` `EventStorageEngine`.

Impact on this repository: the command service decorates `EventStorageEngine`, which is `@Internal`. According to the
maintainer response, `@Internal` here signals that the type may change, it is not experimental, and the engine stays in
Axon Framework 5 without being removed. A minor release can still change its contract without a deprecation period. The
permanent `DecisionCaptureIntegrationTest` makes such a change fail in the pull request that brings the update.

## Minimal reproduction

Build the record from the public API only, on Axon Framework 5.4.2 with the in-memory or the Axon Server engine:

1. Decorate the public `EventStore`. `StorageEngineBackedEventStore.publish()` opens its own transaction and bypasses the
   decorator, so `publish` has to be overridden as well, or append-only decisions are not seen at all.
2. Read the append condition through `EventStoreTransaction.overrideAppendCondition` with an identity function. The
   decorator sees the condition before any later override by user code, not the condition that is finally sent.
3. Read the appended events through the transaction. They carry no tags at that level.
4. Read the consistency marker after the commit. `runOnAfterCommit` runs before the framework's own update and reads
   `ConsistencyMarker.ORIGIN`; only `appendPosition()` read in `whenComplete` gives the new position.
5. Ask for the event that caused a rejection. The public API offers none; the lookup needs a read of the engine beyond
   the consistency marker.

The same facts are available at one seam, the `EventStorageEngine`, which is `@Internal`:

```kotlin
registry.registerDecorator(EventStorageEngine::class.java, 0) { config, _, engine ->
    CapturingEngine(engine, config.getComponent(Recorder::class.java))
}
```

## Root cause

A design gap, not a defect. `DefaultEventStoreTransaction` collects the criteria of everything a unit of work sourced
and, in the `APPEND_EVENTS` phase, calls `eventStorageEngine.appendEvents(appendCondition, processingContext,
eventQueue)` ([line 231][transaction]). That call is the only place where the exact condition, the tagged events and
the verdict of the store come together, and `EventStorageEngine` carries `@Internal` ([line 51][engine]), which means
that it may change in any release. The decoration mechanism itself is public, because every component registered with
Axon Framework can be decorated through the configurer
([documentation](https://docs.axoniq.io/axon-framework-reference/5.4/configuration/configurer/#decorators)). The gap is
that the one component that sees all the facts is an `@Internal` type, and no public type offers the same view.

[transaction]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/DefaultEventStoreTransaction.java#L231
[engine]: https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/EventStorageEngine.java#L51

## Workaround

`DecisionCaptureEngine` decorates the `EventStorageEngine` and reports one record per unit of work to a
`DecisionRecorder`. The repository accepts the `@Internal` dependency on condition that the safeguards stay in place:
the integration test described above, and the per-slice stamping of records as the fallback if the contract breaks.

- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`: the
  decorator, marked on the class.
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`: the
  registration of the decorator.

## Removal criteria

An Axon Framework release that offers a public API, not annotated `@Internal`, through which an application registers
an observer that receives, for every unit of work: the sourcing criteria, the append condition with its consistency
marker, the tagged events, the marker after the commit and the verdict of the store, including the conflicting event
of a rejection. A release that removes `@Internal` from the engine decorator contract and promises its stability
meets the criterion as well. The release notes or the API documentation of the release name the API.

The maintainer response applies to this criterion as follows. The statement that `EventStorageEngine` stays in Axon
Framework 5 is not a stability promise for the decorator contract, so it does not meet the criterion on its own. A
`debug` log statement in the `EventStorageEngine`, the angle the maintainer suggests for a pull request, does not meet
it either, because the capture needs the facts as data in the application, not as log text. An opt-in decorator
definition shipped by Axon Framework, which the maintainer also accepts, meets the criterion when it hands the listed
facts to application code. The issue and its pull request #5338 are in the milestone Release 5.6.0 (due 2027-04-15)
since 2026-12-30.

## How to verify removal

Replace `DecisionCaptureEngine` with the public API, delete the decorator registration and both markers, then run
`mise x -- ./gradlew :command-service:integrationTest --tests '*DecisionCaptureIntegrationTest*'`. The test passes
unchanged, and `grep -rn "eventstore.EventStorageEngine" backend/command-service/src/main` prints nothing.

## Prior reports

No search for an existing report was recorded at the time. The record shows that the issue
[AxonIQ/AxonFramework#5326](https://github.com/AxonIQ/AxonFramework/issues/5326) was published on 2026-11-23 and that
the pull request [AxonIQ/AxonFramework#5338](https://github.com/AxonIQ/AxonFramework/pull/5338) was opened as a draft
on 2026-11-25. Neither the record nor the two upstream threads state where a search ran, with which queries, on which
day or with which result.

The search ran on 2026-12-09, before the rework of #5338, with GET requests and read-only GraphQL queries only.
`gh pr list` listed the 30 open pull requests of `AxonIQ/AxonFramework` with their changed files; besides #5338, the
ones that touch `eventsourcing/eventstore/`, an `EventStorageEngine` or `infrastructure.adoc` are #5384 (non-blocking
`ContinuousMessageStream`), #5381 (Jakarta Persistence 3 and 4), #5044 (FIRST and LATEST tokens) and #5305. #5305, by a
maintainer, adds a `DecoratorOrder` holder (`DEFAULT` 0, `TRACING` `Integer.MAX_VALUE - 1000`) and deprecates the order
constants of single classes such as `SnapshotCapableEventStorageEngine.DECORATION_ORDER`; the order 100 that #5338 had
then sat between the two, and its body of that day said that it switches to `DecoratorOrder` if #5305 lands first.
`gh search prs` and `gh search issues` in all states for `AppendObserver`, `AppendObservation`, "append outcome",
`AppendEventsTransactionRejectedException`, "observe append" and "EventStorageEngine decorator" found, besides #5326 and
#5338, only merged or closed pull requests on the JPA and Axon Server engines (#3245, #4461, #4830, #5039 and a
dependency bump, #5187), closed issues on append conflicts of those engines (#4123, #4437, #4442, #4474, #4828, #5217)
and the open issue #5327 (UP-0002), the conflict diagnosis that misses a `CompletionException`. None proposes an append
observer. The GraphQL discussion search for `AppendObserver`, "append outcome" and
`AppendEventsTransactionRejectedException` returned nothing. #5326 had no comment after 2026-11-24, and #5338 had no
review and no comment, at head `865664e406`. Nothing stopped the work.

The search ran again before each of the two pushes of the rework, with `gh search` over the issues and pull requests of
AxonIQ/AxonFramework and a look at the files of the open pull requests. On 2026-12-28 at 02:52Z and at 08:58Z the
queries were `AppendObserver`, "append observer", "append conflict metrics", `5326` and "append outcome". On 2026-12-29
at 00:00Z they were `AppendObserver`, "EventStorageEngine decorator append", "append outcome", `DecoratorOrder` and
"conflict metrics append". Besides #5326 and #5338, no issue or pull request is on the subject.

No search was recorded before the two replies of 2026-12-29 to MateuszNaKodach. They answer in the existing review
thread.

## Contract

The contract of AxonIQ/AxonFramework#5338 at the published head `fdb42e7e22`. Core is the `EventStorageEngine` that the
decorator wraps.

- Difference from core: when an `AppendObserver` is registered, the outcome of each append is reported to it at most
  once. Without one, the engine is not decorated.
- Boundary rule: everything else behaves as the wrapped engine. Results and failures pass through unchanged, and an
  `Exception` of the observer is logged. An `Error` of the observer is not caught.
- Rejections that the fix adds: none.
- Changes of the contract:
  - until `b90adfe83a` a user registered the decorator too, and a `LoggingAppendObserver` got the outcomes when no
    observer was registered. `smcvb` asked on 2026-12-28 for the registration of the observer alone.
  - `widens the contract`: `823551291b` added the public class `MultiAppendObserver`, which passes each observation on
    to several observers. The author approved it on 2026-12-28, with the push of that commit.
  - `widens the contract`: `b90adfe83a` added the public constant `DecoratorOrder.MONITORING` for the position of the
    decorator, which `smcvb` asked for in the same review. The author approved it on 2026-12-29, with the push.
  - `823551291b` removed the public constant `DECORATION_ORDER` of the decorator, by the author's decision of
    2026-12-28. Core deprecates such constants in favour of `DecoratorOrder`.
- Open questions to the maintainers: the three questions of the pull request body, on the log level, a transaction that
  is neither committed nor rolled back, and an `Error` of the observer.

## Local CodeRabbit review

`AxonIQ/AxonFramework` runs the CodeRabbit bot on every pull request, so ADR-0013 asks for a local review before the
rework is pushed. Runs 1 to 6 used the binary that `MISE_ENV=upstream mise which coderabbit` resolved, inside the
worktree of the branch `enhancement/5326/append-observing-event-storage-engine` in the upstream clone, with
`review --committed --base-commit 0640e63a643778973e00108e7d91ba65c35de070 --plain`, and `--fresh` on run 1; the raw
output is kept outside the repository with the other evidence. The mode line of every run reported a public open-source
repository with the free OSS limits. `coderabbit --version` printed 0.9.7, the pin of `mise.upstream.toml`, right before
each of them; after a run the binary had replaced itself with 0.9.9 without `coderabbit update` being run, and
`MISE_ENV=upstream mise install --force http:coderabbit` restored 0.9.7 before the next run.

- Run 1, 2026-12-09: head `741d24c6f9`, no findings.
- Run 2, 2026-12-09: head `3998dca835`, 1 major and 4 minor findings.
  - Major, `LoggingAppendObserver`: the message of a rejection and the cause of a failure can carry data from a payload
    or metadata, which the Javadoc promised never to log. Fixed in the text: the promise covers how events are
    rendered, and the Javadoc now says that a rejection message and a failure cause are logged as the engine produced
    them, as other debug logs of Axon Framework log causes.
  - Minor, the decorator: a caller that completes the future of `afterCommit` early, for example through `orTimeout`,
    made `CompletableFuture` skip the dependent stage that reports `Committed`. Fixed: the decorator reports from an
    internal stage and returns a copy of it, with a test that fails without the fix.
  - Minor, the test of a failure after commit: actions of the `COMMIT` phase have no guaranteed order, so the failure
    could run before the append committed. Fixed: the failure runs in a phase after `COMMIT`, and the test asserts that
    the events are stored.
  - Minor, `AppendObserver`: the Javadoc promised the thread that completes the stage, which the decorator cannot
    guarantee. Fixed: it now says not to rely on thread-local state.
  - Minor, the decorator: an `Error` thrown by an observer fails a committed append. Answered: an `Error` propagates by
    design, after the maintainer comment on #5380 ("I do not think we should retry a `Throwable`") and finding M3 of the
    review below; the pull request body says so.
- Run 3, 2026-12-09: head `340b1e1927`, 1 minor finding: a `CompletionException` without a cause unwrapped to
  `null`, so the decorator threw a `NullPointerException` instead of reporting the failure. Fixed: the wrapper itself is
  reported then, with a test that fails without the fix.
- Run 4, 2026-12-09: head `548b1ef503`, 1 minor finding: `Failed` promised a cause with any completion wrapper
  removed, while `FutureUtils.unwrap`, which the review asked to reuse, removes the outer one only. Fixed in the
  Javadoc, which now says that the outer wrapper is removed as `FutureUtils.unwrap` does.
- Run 5, 2026-12-09: head `691f441624`, 1 minor finding, the topic of the major finding of run 2 again: the reference
  guide still promised a log without payloads. Fixed: the guide and the Javadoc say that the rejection message and the
  failure stack trace are logged as the engine produced them, without sanitizing.
- Run 6, 2026-12-09: head `2e106f27a5`, no new findings. The first attempt hit the review limit of the free OSS mode
  and ran again after the reset.
- Run 7, 2026-12-25: head `14ce2bad2a`, CLI 1.0.0 (the pin, checked before the run; the binary replaced itself during
  the run and the pin was restored), base upstream `main` at `8f1497e83b`, `--fresh`: no new findings. The CLI still
  lists the finding of run 5, which the new WARNING of the guide covers.
- Three more runs on 2026-12-25 with the same CLI version and base, mode OSS, as the CLI printed. The first two, on
  local versions before `4cb5d3e673` and `acfdfb5bac` whose heads were not recorded, had no new findings. The third, on
  `acfdfb5bac`, had 1 minor finding, inside the contract: a caller that cancels the future of `afterCommit()` loses the
  observation. The author declined it then, and it was fixed after run 9.
- Runs 8 to 18, 2026-12-28: CLI 1.0.0, base `9f1a6fd38f0707da2f7b0e40e75ead02a391a35a`, mode OSS, as the CLI printed, on
  eleven local versions. Only the last one was pushed. The first versions had a Spring Boot auto-configuration that
  combined several observer beans. It was dropped before the push, so the findings on it are outside the contract.
  - Run 8, `a67a5989b0`: 1 major finding, a second `@Primary` observer stops the start of the application, and 1
    unverified one, observers of a later auto-configuration are not combined. Both went with the auto-configuration.
  - Run 9, `f0e154a4ab`: 1 minor finding, inside the contract: a caller that cancels the future of `afterCommit()` loses
    the observation, as in run 2. Fixed in `823551291b`: the decorator returns a `.copy()` of the future again. 2
    unverified ones: the one of run 8, and, inside the contract, two reports for one append when a later step fails.
    That cannot happen, because only the first outcome is reported.
  - Run 10, `5dc3ccaed7`: 1 major finding, an observer bean with the name of its type, and 2 unverified ones. The major
    one and the unverified one on which of several observers are called went with the auto-configuration. The other
    unverified one repeats run 9.
  - Run 11, `a49498dad4`: 1 unverified finding, `Committed` can be reported inside a transaction of the caller. Run 19
    has the answer.
  - Runs 12 and 13, `a795868825` and `0bdc33bd65`: no new findings.
  - Run 14, `a41b7d6ac8`: 1 unverified finding, inside the contract: an observer that throws after the commit. The
    decorator logs the exception, and the append keeps its result.
  - Runs 15 to 18, `267138eb43`, `c134f14056`, `9c99978cb2` and `823551291b`: no new findings.
- Run 19, 2026-12-29: CLI 1.20261221.1, base `cb1a4df1a13322c344cf83d85ef50cc1c6feae0f`, head `b90adfe83a`, mode OSS. No
  new findings, and an unverified one that was known, outside the contract: `Committed` can be reported before an outer
  transaction commits. It is true, and a known defect of Axon Framework itself,
  [AxonIQ/AxonFramework#5400](https://github.com/AxonIQ/AxonFramework/issues/5400) in the milestone Release 5.7.0. The
  author decided on 2026-12-29 to leave the code and the body as they are and to answer with #5400 if asked.
- Run 20, 2026-12-29: CLI 1.20261221.1, base `2d23b7cd9a7236732b44dcedcc3926332e20561c`, head `c8d1f74e19`, a local
  version of `54954cdf25`, mode OSS. 1 major finding, not about the contract: the new test would fail, because the
  observer always logs `conflicting event [unknown]`. Refuted: the finding compares the test with the old file on
  GitHub, and the test passes.
- Run 21, 2026-12-29: the same CLI, base and mode, head `54954cdf25`. No new findings. The CLI still lists the one of
  run 20.

There was no run on `fdb42e7e22`, which changes only six `@since` tags. The agent recommended to leave it out for this
commit, and the author agreed on 2026-12-31.

## Upstream issue draft

Target: `AxonIQ/AxonFramework`, as a feature request. Published as https://github.com/AxonIQ/AxonFramework/issues/5326 on 2026-11-23.

Maintainer response on 2026-11-23 ([comment](https://github.com/AxonIQ/AxonFramework/issues/5326#issuecomment-7102785005)):
the issue is re-classified as an enhancement, although it was filed like a bug. An observer API is redundant in the
maintainer's view, because every component registered with Axon Framework can be decorated
([documentation](https://docs.axoniq.io/axon-framework-reference/5.4/configuration/configurer/#decorators)). The
suggested angle for a pull request is a `debug` log statement with all the information in the `EventStorageEngine`; an
opt-in decorator definition that users can enable is acceptable as well. `@Internal` on `EventStorageEngine` is not
experimental: the concept stays in Axon Framework 5 and is not going to be removed, and the annotation only signals
that the type may change and calls for care. The issue is placed on 5.5.0, expecting a pull request from the reporter;
the milestone is adjusted otherwise.

Status on 2026-11-24: open, milestone "Release 5.5.0", labels "Priority 4: Would" and "Ideal for Contribution".

Decision of the author on 2026-11-24: contribute a pull request to `AxonIQ/AxonFramework` after this repository's
Phase 2 pull request merges. It comes first for #5326, as an opt-in decorator definition: the public way to observe the
conditional append, which lets the command service drop its decorator of the `@Internal` `EventStorageEngine`
(milestone 5.5.0). The pull request for #5328 (UP-0004) follows. This record is updated when the pull request merges,
and the workaround is removed only after a release that contains the change.

Follow-up on 2026-11-24: the author asked where the decorator belongs and how it hands the observed data to users
([comment](https://github.com/AxonIQ/AxonFramework/issues/5326#issuecomment-7120364420)). Maintainer reply
([comment](https://github.com/AxonIQ/AxonFramework/issues/5326#issuecomment-7126078229)): the decorator belongs in the
`axon-eventsourcing` module, in the `org.axonframework.eventsourcing.eventstore` package next to `EventStorageEngine`
itself; a configurable callback is welcome, with a default callback that logs, and the author may propose otherwise. The
issue is assigned to the author, and the pull request targets `main`, which is the 5.5.0 line.

Pull request on 2026-11-25: the author opened
[AxonIQ/AxonFramework#5338](https://github.com/AxonIQ/AxonFramework/pull/5338) as a draft. It added an opt-in
`AppendObservingEventStorageEngine` decorator in `org.axonframework.eventsourcing.eventstore` that reported each append
at most once to an `AppendObserver` as an `AppendObservation`: the append condition with its criteria and consistency
marker, the tagged events, the `ProcessingContext`, and the outcome (committed with the resulting marker, rejected,
failed, or rolled back). A `LoggingAppendObserver` was the default. It does not observe `source()` or a unit of work
that fails before the append phase, so after a release with the change the command service can replace the append half
of its decorator, and the sourced-events part of a decision record needs another route. The pull request lists the open
design questions for the maintainers. The record stays `reported` until it merges.

Status on 2026-11-26: the maintainer assigned #5338 to the author, labelled it "Priority 4: Would" and "Type:
Enhancement" and put it on milestone "Release 5.5.0". The author then marked the pull request ready for review the same
day; no review yet.

### Review and rework of AxonIQ/AxonFramework#5338 (2026-12-09)

On 2026-12-09 #5338 still had no review: the fork's workflow runs waited for approval by a maintainer, so neither CI nor
the CodeRabbit bot had run. An independent review of the pull request found four major and several minor points, and
the author decided to rework it before the maintainers start. The rework was done in a worktree of the upstream clone
on top of a merge of upstream `main` at `0640e63a64` into the branch, as new commits after the published head
`865664e406`, without a rebase:

- M1: a rollback after a successful `commit()` was not reported, on the claim that the events are stored by then. That
  holds for the in-memory engine only; the aggregate-based JPA engine and the PostgreSQL engine have a no-op `commit()`
  and roll back with the surrounding transaction. Every rollback before another outcome is now `RolledBack`, and the
  Javadoc says that whether the events are stored depends on the engine.
- M2: a hand-written relay of futures became `whenComplete` stages, as in `TracingEventStorageEngine`, reusing
  `FutureUtils.unwrap` and `ExceptionUtils.findException`.
- M3: only an `Exception` thrown by an observer is caught and logged at `WARN`; an `Error` propagates, and the
  `addSuppressed` handling is gone.
- M4: the `decoratorDefinition(AppendObserver)` overload is gone, `LoggingAppendObserver` is `final`, the transaction
  wrapper is a private record, and the reference guide section is shorter. The tests went from 62 to 40; the removed
  ones repeated other checks or covered the dropped `Error` handling. The added lines went from 2,304 to 1,852. The
  plan's budget of 1,600 lines was a rough guide, and the author decided on 2026-12-09 to keep the tests that check
  each promised outcome rather than meet the number: clarity, not the line count, is the measure.
- m1: a 159-character line was wrapped.

The IntelliJ formatter with `axon_code_style.xml` then wrapped Javadoc again to the full line width and fixed parameter
alignments that were one column off, in a commit of its own. It still asks for a blank line between the
`// tag::` comment and the imports of the two samples; that line is kept as is, because 286 of the samples upstream put
the tag comment directly above the imports, and the blank line would show in the rendered snippet. Qodana JVM
Community with the committed IDE profile, run in diff mode on a separate worktree after a planted unused method had
proven that it reports test code, found a Javadoc reference that did not resolve, a class that can be a record and an
unused test helper; all three were fixed. It also reports the two sample classes as never instantiated and lacking
Javadoc, as it would every sample: 723 of the 808 samples upstream have no class Javadoc, and samples are compiled, not
run.

An independent review by a fresh agent, read-only and with probes, then found that the documents promised more than
the code did for an `Error` thrown by an observer, that a synchronous `Error` of the delegate went unreported, that
the test of the report order passed whatever the code did, because the in-memory marker was already complete, and
that four promised behaviours had lost their tests in the trimming. The documents now say that an observer `Error` is
not caught, a synchronous `Error` of the delegate is reported like any other failure, the order test waits on a
pending marker and fails under the mutation the review used, and the four tests are back. A copy of the event list is
still taken before the delegate is called, because the observation promises a snapshot.

The new commits on top of the merge are `59ba3335ecfc188451f47c9a1483ba1d036766cc` (the rework), `741d24c6f9` (the
formatter), `3998dca835` (the Qodana findings), `340b1e1927`, `548b1ef503`, `691f441624` and `aa5866794f` (the local
CodeRabbit findings below) and `2e106f27a5` (the independent review), each with a passing build of the three test classes on JDK 21. On the head
`2e106f27a542479de9a66195568975eecb63290f`, `-pl eventsourcing -am verify` passed on Temurin 21.0.13.1 and 25.0.5.1
(the `eventsourcing` module: 809 tests, 54 skipped, none failed), as did the samples build and the Javadoc build, which
reported no warning for the new classes.

### Pull request body draft for AxonIQ/AxonFramework#5338 (2026-12-09)

The body replaces the published one, which had 775 words and eight questions. After the author's approval on
2026-12-09 the branch was pushed to the fork as a fast-forward from `865664e406` to `2e106f27a5`, the pull request head
read back as `2e106f27a542479de9a66195568975eecb63290f`, the body below was set and read back equal to the draft, and
[a comment](https://github.com/AxonIQ/AxonFramework/pull/5338#issuecomment-7543613376) asked CodeRabbit for a review.
Unlike the first push, this one started the upstream CI checks.

CodeRabbit reviewed the full diff from upstream `main` to `2e106f27a5` the same day. Its inline finding, that the
delegation test checked the calls but not the returned values, was fixed in `5a893cc5bd`, which stubs each delegated
call and asserts the returned value. Its architecture finding was that an `Error` thrown by the observer while
reporting `Committed` fails the `afterCommit` stage after an engine such as the in-memory one has stored the events,
so the context-free `StorageEngineBackedEventStore.publish` skips `EventBus.publish`. The local CodeRabbit had raised
the same point in run 5, and it was marked as by design there without being shown to the author before publication.
The author decided to leave the code as it is and to ask the maintainers: the body gained question 4, which asks
whether the decorator should catch `Throwable` around the observer call. An independent fresh-agent review checked
the replies and the new question against the code before the author approved them. Then `5a893cc5bd` was pushed (the
pull request head read back as `5a893cc5bd108af2cf7c0e2a9cedd5d7b9c1db6a`), the body with question 4 and the
CodeRabbit summary block kept was set and read back equal, a
[comment](https://github.com/AxonIQ/AxonFramework/pull/5338#issuecomment-7544101424) answered the architecture
finding, and a [reply](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r4853171154) answered the inline
one. Both replies read back equal to the drafts. JaCoCo, run through the upstream `coverage` profile on the three test
classes, reported every instruction, line and branch of the new classes covered.

CodeRabbit's review of `5a893cc5bd` raised a second consequence of the same choice: an `Error` thrown by the observer
while reporting `RolledBack`, from the `onError` handler of `DefaultEventStoreTransaction`, passes the `Exception`-only
guards of the `UnitOfWork` (`failSilently` and `interceptError`), so with the default direct work scheduler the error
handlers queued after it do not run. The code and an independent fresh-agent review confirmed it for the direct
scheduler; with a thread-pool scheduler each handler is its own task and the others still run. The author decided to
extend question 4 rather than change the code. The body, rebuilt from the live one so that CodeRabbit's summary
stayed, was set with the extended question and read back equal, and
[a comment](https://github.com/AxonIQ/AxonFramework/pull/5338#issuecomment-7544349901) answered the finding and read
back equal to the draft.

The body of that day is replaced by the one of 2026-12-25 below.

### Rewrite of the texts of AxonIQ/AxonFramework#5338 (2026-12-25)

No maintainer had reviewed the pull request yet. The author asked for a review of its section "Observing appends" in
`infrastructure.adoc`, because the maintainer had criticised the very technical text of AxonIQ/AxonFramework#5379. The
section started from the internals and was much denser than the rest of its page, so it was rewritten from what a user
meets, in the form of its neighbours, and the body was rewritten the same way. The code did not change.

- Commit `2033cec858` holds the section, and `947c9c4c6e` merges upstream `main` at `8f1497e83b`.
- The fact passes (fresh agent and Codex) asked to name the logger again, to say that events can be stored after
  `RolledBack` too, not to promise a log without sensitive data, and to describe a rejection without a time, because a
  uniqueness check also conflicts with an old event. The reader passes asked what the observer receives and whether it
  replaces the default logging. All of this is in the texts. Declined: a remark on `Error` in the guide, which the
  Javadoc holds, and findings on parts of the page that the pull request does not touch.
- The author asked for the exhaustive `switch` in the body as well, as in the samples.
- The three test classes pass (40 tests) and the samples compile on the merge with upstream `main`; the one later change
  is a sentence of the guide. Vale with the Axoniq rules reports nothing for the section.
- The search of 2026-12-25 found no competing open pull request.
- After the author's approval the branch was pushed as a fast-forward from `005202e340`, and the body was set and read
  back equal to the draft.

The page also says that the JPA engine translates a key violation to a `ConcurrencyException`, while the code raises an
`AppendEventsTransactionRejectedException`. That was there before and is not part of this pull request.

The body of that day is replaced by the one below.

### Review by the rules of the target and the causeless wrapper (2026-12-25 and 2026-12-26)

The author reviewed the pull request in IntelliJ IDEA and asked where else it could break a rule of Axon Framework. The
answers became three commits, each pushed after the author's approval:

- `4cb5d3e673` moves "Observing appends" from `infrastructure.adoc` to the new page `monitoring/pages/event-store.adoc`.
- `acfdfb5bac` removes guards for situations that a user cannot reach, shortens the Javadoc, breaks lines at 120
  characters and tests the decorator on the in-memory engine instead of a mock.
- `42c6dfe314` reports a `CompletionException` without a cause as it is. `FutureUtils.unwrap` returns `null` for it, and
  `Outcome.Failed` rejects `null`. A failed future then lost only the observation, but an engine that threw the exception
  had it replaced by a `NullPointerException`. The test of the case fails without the fix.

CodeRabbit left three comments, all answered:

- An `Error` of the observer and the logged append condition
  ([5055453558](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5055453558), [5055453563](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5055453563)): fixed in `acfdfb5bac`.
- The causeless wrapper ([5056372762](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5056372762)): first declined, because the framework never
  creates such an exception. CodeRabbit answered that the decorator also gets failures of its delegate. On 2026-12-26 the
  author decided to fix it, because the fix is one expression and makes the code stricter
  ([reply](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5057978883)).

One finding of the local CodeRabbit runs, on a caller that cancels the future, was declined by the author's decision and
fixed on 2026-12-28 (run 9).

Checks of `42c6dfe314`: 826 tests of the module, no failure, 54 skipped; the IntelliJ formatter changes nothing; Codex
approves; the CI of the pull request passed.

The body of that day is replaced by the one below.

### Rework of AxonIQ/AxonFramework#5338 after the review of `smcvb` (2026-12-28 and 2026-12-29)

Two commits followed, each with a new body:

- **`823551291b`, 2026-12-28,** on the merge `d7e886cd4d` of upstream `main`. It adds the `MultiAppendObserver`, fixes
  the finding of run 9 of the local CodeRabbit review and removes the public constant `DECORATION_ORDER`.
- **`b90adfe83a`, 2026-12-29,** on the merge `3d95ada062` of upstream `main` at `cb1a4df1a1`. It answers the
  [review](https://github.com/AxonIQ/AxonFramework/pull/5338#pullrequestreview-6531334197) of `smcvb` of 2026-12-28,
  which found "nothing seriously blocking". A user now only registers an `AppendObserver`. The new
  `AppendObserverConfigurationEnhancer`, which Axon Framework finds through the `ServiceLoader`, then decorates the
  engine.

| Comment of `smcvb`                                                                                                                                                                     | Answer                                                                                                                                                                               |
| -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| [5075726339](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5075726339): add a service-loaded `ConfigurationEnhancer`, so that a user only provides an `AppendObserver` | [Done](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5080286411). The `LoggingAppendObserver` is no fallback any more, but can be registered as the observer         |
| [5075740462](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5075740462): add a constant `MONITORING` to `DecoratorOrder`, and why `DEFAULT + 100`                       | [Added](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5080286563) as `OUTERMOST - 2000`, outside the snapshot support and just inside tracing. The 100 had no reason |
| [5075788967](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5075788967): no `registerDecorator` call for users, and a package-private decorator                         | [Done](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5080286752)                                                                                                     |
| [5075871551](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5075871551): perhaps merge `ObservingAppendTransaction` and `AppendReporter`                                | [Kept separate](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5080286941), because `appendEvents` can fail before there is a transaction                             |
| [5075899423](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5075899423): the guide steers users to the `AppendObserver` alone                                           | [Done](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5080287096)                                                                                                     |
| [5075930794](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5075930794): move the `NOTE` to a section "Custom `AppendObserver`"                                         | [Done](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5080287277), together with the example                                                                          |

The 100 came from this pull request itself, which had a plain 100 since 2026-11-25. MateuszNaKodach cited it in [the
review of #5305](https://github.com/AxonIQ/AxonFramework/pull/5305#discussion_r4865154835) with `DEFAULT + 100` as an
example, `smcvb` put the example into the Javadoc on 2026-12-10, and this pull request followed it on 2026-12-16.

Checks of `b90adfe83a`:

- The full build with the integration tests and the build of the samples pass. The tests of the module cover every new
  line and branch. The CI passes on JDK 21 and 25.
- The Javadoc check warns about two default constructors, as in the neighbouring classes. The build of the guide reports
  two old Vale errors on other pages.
- Qodana, whose run a planted probe confirmed, reports only samples, the `@param` of a record and a test helper. The
  author accepted these findings.
- Codex and Opus reviewed the version before the constant `MONITORING`, and the author waived a repeat. They corrected
  the Javadoc on how the enhancer is found, a wildcard import and wordings of the body and of a reply. Two findings that
  Codex rated high changed no code: an engine that is declared under a concrete type fails with an observer, as it does
  with the tracing decorator, and an `Error` of the observer during a rollback, which is the third question of the body.

The published title and body, read back on 2026-12-29:

Title: Report append outcomes to an AppendObserver

<!-- prettier-ignore -->
````markdown
Resolves #5326

This PR adds an `AppendObserver`, a callback that tells you how an append to the event store ended: committed, rejected, failed or rolled back. Register one, and Axon Framework decorates the `EventStorageEngine` to call it. Without one, nothing changes.

Without this change, an application that wants to know how often its appends are rejected because of a conflict has to count the `AppendEventsTransactionRejectedException` wherever it ends up, or write its own decorator, although the `EventStorageEngine` is `@Internal`.

## Usage

Register an `AppendObserver`, for example to count the appends per outcome:

```java
import org.axonframework.eventsourcing.eventstore.AppendObservation.Outcome;

configurer.componentRegistry(registry -> registry
        .registerComponent(AppendObserver.class, config -> observation -> {
            switch (observation.outcome()) {
                case Outcome.Committed committed -> committedAppends.increment();
                case Outcome.Rejected rejected -> rejectedAppends.increment();
                case Outcome.Failed failed -> failedAppends.increment();
                case Outcome.RolledBack rolledBack -> rolledBackAppends.increment();
            }
        }));
```

With Spring Boot, declare the observer as a bean.

There are two ready-made observers. The `LoggingAppendObserver` logs every outcome at `DEBUG` level, and the `MultiAppendObserver` combines several observers.

Unlike [suggested in the issue](https://github.com/AxonIQ/AxonFramework/issues/5326#issuecomment-7126078229), outcomes are not logged by default: you choose the `LoggingAppendObserver` by registering it.

The PR also adds `DecoratorOrder.MONITORING`, the position of the new decorator: outside the default decorators and inside tracing.

## Behavior

The observer gets one of four outcomes per append:

- `Committed`: the append succeeded.
- `Rejected`: the append conflicted with another event.
- `Failed`: the append failed for any other reason, such as an unavailable storage.
- `RolledBack`: the append was rolled back, for example because another step of the same transaction failed.

After `Failed` and `RolledBack` the events may still be stored. For example, the storage engine can already have committed them when its own `afterCommit()` step or another step of the transaction fails.

The observer runs as part of the append, so a slow observer slows it down. An `Exception` thrown by the observer is logged and does not change the result of the append.

The tests cover all four outcomes. Commits, rejections and rollbacks are also tested through a real `UnitOfWork`.

## Questions

I have three questions, one about the logging and two about edge cases:

1. **Log level.** Is `DEBUG` right for every outcome in the `LoggingAppendObserver`, or should `Rejected` and `Failed` be logged at a higher level?
2. **Abandoned transactions.** Nothing is reported when a transaction is abandoned without a commit or rollback. `TracingEventStorageEngine` closes its span in that case through `context.doFinally(..)`. Should the observer be told about it too?
3. **Errors of the observer.** Should the decorator catch every `Throwable` of the observer, instead of only an `Exception`? An `Error` can now reach the caller after the events are stored. On a rollback, where the observer runs in an error handler of the `UnitOfWork`, it can also replace the original failure and keep the remaining error handlers from running.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Review of MateuszNaKodach on AxonIQ/AxonFramework#5338 (2026-12-29)

MateuszNaKodach [checked `b90adfe83a`](https://github.com/AxonIQ/AxonFramework/pull/5338#pullrequestreview-6545815200)
with the Configuration API and with Spring Boot, "and it works as the guide says". He had
[one question](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5086570529):

> This logs `conflicting event [unknown]` for every rejection. Nothing fills `conflictingEvent()` unless a user registers `ConflictDiagnosingEventStorageEngine` by hand, inside this decorator (order below `DecoratorOrder.MONITORING`). Should the log leave the field out when it is empty, or should the guide show how to add the diagnosing decorator?

`54954cdf25`, on the merge `4e35f95433` of upstream `main` at `2d23b7cd9a`, leaves the field out. The title and the body
of the pull request stay as they are above. The
[first reply](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5087450360) followed at 15:12:09Z:

> Thanks for checking it again.
>
> I left the empty field out of the log in 54954cdf25, so the `LoggingAppendObserver` names the conflicting event only when the rejection carries one. `unknown` read as if Axon had looked for the event and not found it, while the storage engines simply don't report it.
>
> I'd keep `ConflictDiagnosingEventStorageEngine` out of the guide. It's a temporary aid to find out which event conflicted, and it adds a read for each rejected append.
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

The [second reply](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5087733955) followed at
15:37:46Z:

> I kept thinking about this one, and I gave the extra read too much weight: successful appends don't pay for it. And whoever sees a rejected append in the log will probably ask next which event it conflicted with.
>
> I'd still leave `ConflictDiagnosingEventStorageEngine` out of the guide. Steven mentioned in #5327 that it typically isn't used in production, and a section in the guide would read as a recommendation. But one sentence in the Javadoc of the `LoggingAppendObserver` could say that wrapping the storage engine in it can add the conflicting event to the log, for when you're looking into a specific conflict. What do you think?
>
> _Prepared with an AI coding agent; I reviewed and approved the text before posting._

Checks of `54954cdf25`:

- The full build with the integration tests and the build of the samples pass. The tests cover every line and branch of
  the new classes. The CI passes on JDK 21 and 25.
- The Javadoc check, the build of the guide and Qodana report only the kinds of findings that they reported for
  `b90adfe83a`.
- Opus and Codex reviewed the patch and the first reply and found no defect in the code. They also reviewed the second
  reply in three rounds, and its last wording had no repeat.

### Move of AxonIQ/AxonFramework#5338 to Axon Framework 5.6.0 (2026-12-30)

`smcvb` [wrote](https://github.com/AxonIQ/AxonFramework/pull/5338#issuecomment-8224079496) at 14:30:26Z:

> Moved issue and PR to 5.6.0, as we will stop development of 5.5.0 soon. Giving the time of the year and that this is a contribution, we are not expecting the requested changes to be in on time **and** more importantly reviewed on time.

`fdb42e7e22` sets the `@since` tags of the six new types to 5.6.0. The title and the body stay as they are above, and
the CI passes on JDK 21 and 25. A fresh Opus agent and Codex reviewed the commit and the reply, and Codex had no finding
on them. The [reply](https://github.com/AxonIQ/AxonFramework/pull/5338#issuecomment-8241279874) followed at 02:00:32Z on
2026-12-31:

<!-- prettier-ignore -->
```markdown
@smcvb Makes sense, thanks for moving it! The `@since` tags now say 5.6.0 as well. Have a good start into the new year!

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
```

The pull request waits for the reviews of `smcvb` and `schananas`, for the answers to the three questions of its body,
and for the answer of MateuszNaKodach to the second reply of 2026-12-29.

### Public extension point to observe the conditional append of a decision

#### Environment and versions

- Product and version: Axon Framework 5.4.2
- Related products and versions: Axoniq Framework 5.4.2 with `axon-server-connector`, Axon Server 2026.1.8 (DCB context)
- JDK, operating system and build tool: Temurin 25, Linux and macOS, Gradle 9.9.2

#### Steps to reproduce

1. Build an application on Axon Framework 5.4.2 with an event-sourced entity and a DCB event store.
2. Try to log, for every command attempt, the append condition that was sent to the store, the tags of the appended
   events, the consistency marker after the commit and, on a rejection, the event that caused it, using only types
   that are not annotated `@Internal`.

#### Expected behavior

A public hook, for example a listener on `EventStoreTransaction` or a documented decorator contract, reports these
facts, so that tooling such as an audit trail, a decision log or a debugging aid does not depend on `@Internal` types.

#### Actual behavior

The facts are spread over the public `EventStore` and `EventStoreTransaction`, each with a gap:

- `StorageEngineBackedEventStore.publish()` bypasses a decorator of the event store.
- `overrideAppendCondition` shows the condition before later overrides.
- Appended events carry no tags at that level.
- `runOnAfterCommit` reads `ConsistencyMarker.ORIGIN`, because it runs before the framework updates the marker.
- The event that caused a rejection is not available.

Everything is available in `EventStorageEngine.appendEvents(...)`, which is `@Internal`.

#### Minimal reproduction

```kotlin
class CapturingEngine(private val delegate: EventStorageEngine) : EventStorageEngine by delegate {
    override fun appendEvents(
        condition: AppendCondition,
        context: ProcessingContext?,
        events: List<TaggedEventMessage<*>>,
    ): CompletableFuture<EventStorageEngine.AppendTransaction<*>> {
        println("criteria=${condition.criteria()} marker=${condition.consistencyMarker()} events=${events.size}")
        return delegate.appendEvents(condition, context, events)
    }
}

registry.registerDecorator(EventStorageEngine::class.java, 0) { _, _, engine -> CapturingEngine(engine) }
```

Dispatch one command that appends a tagged event: the line shows everything that the public API cannot.

#### Analysis

`DefaultEventStoreTransaction` calls `eventStorageEngine.appendEvents(appendCondition, processingContext,
eventQueue)` in the `APPEND_EVENTS` phase
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/eventsourcing/src/main/java/org/axonframework/eventsourcing/eventstore/DefaultEventStoreTransaction.java#L231)).
The engine contract is the only seam that sees the final condition, the tags and the verdict.

#### Proposed fix

Either publish a small observer API next to `EventStoreTransaction` that is called with the final `AppendCondition`,
the tagged events, the marker after the commit and the outcome of the append, or promote the engine decorator contract
to public API with a stability promise. We can contribute a pull request once the preferred shape is agreed.
