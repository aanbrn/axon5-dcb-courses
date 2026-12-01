# Quick Task 261129-gpj: Upstream reports for the defects found closing T-03-10 - Research

**Researched:** 2026-11-29
**Domain:** Upstream reporting (ADR-0013 records, markers, publishable drafts) for Axon Framework 5.4.2 and Axoniq Framework 5.4.2
**Confidence:** HIGH (sources read, standalone probes run, GitHub searched read-only with `gh`)

## Summary

Both claims are true in the 5.4.2 sources and in a probe I ran this session. No existing issue or open PR covers either
one. Nothing was posted, reacted to or opened.

1. **UP-0018 (nullable cause).** Verified at tag `axon-5.4.2` and on `main` (HEAD `7020a1a6`, 2026-11-29): all four
   `CommandExecutionException` constructors take a non-null `Throwable cause`. A Kotlin call with `null` fails to compile
   with Kotlin 2.4.21 even without any flag. No issue, no open or draft PR. A tiny upstream PR is appropriate, but file
   the issue first (the #5328 pattern: maintainer assigns and sets the milestone) and make the PR annotation-only.
2. **Connector leak and classification.** Both claims verified in source and by running the connector classes.
   `main` of `AxonIQ/axoniq-framework` is byte-identical to 5.4.2 for `ExceptionConverter`, `ErrorCode` and
   `ExceptionFactory`. No issue or PR covers it. #811 is about the dispatcher side of conflict classification only.
   **Recommendation: a new record UP-0019 and a new issue in `AxonIQ/axoniq-framework`, not an extension of UP-0003 and no
   comment on #811.** GitHub shows the cross-reference in #811 by itself, and ADR-0013 forbids a comment that restates
   what a cross-reference shows.

**Primary recommendation:** draft two publishable blocks: (a) `AxonIQ/AxonFramework` enhancement request for UP-0018 with a
PR offer, (b) `AxonIQ/axoniq-framework` enhancement request as new UP-0019, with the honest caveat that the text-matching
workaround the maintainer proposed in #811 depends on the very behaviour reported.

## Verified facts: UP-0018

All read this session from the `axon-messaging-5.4.2-sources.jar` (extracted to a scratch dir) and `gh api` at tags/main.

| Fact | Evidence |
|------|----------|
| Four `CommandExecutionException` constructors declare `Throwable cause` without `@Nullable` | `CommandExecutionException.java` lines 42, 55, 70, 96: `Throwable cause,`; `details` and `converter` params are `@Nullable`. Identical on `axon-5.4.x`, `axon-5.3.x` and `main` (the file's last change on main: 2026-08-04, #4867) [VERIFIED: sources + gh api] |
| Package is `@NullMarked` | `commandhandling/package-info.java:20` `@NullMarked` [VERIFIED] |
| Base class accepts null | `HandlerExecutionException.java` lines 70, 75, 93, 108, 135: `@Nullable Throwable cause` [VERIFIED] |
| Sibling is inconsistent | `QueryExecutionException.java:41` `@Nullable Throwable cause` (2-arg), but lines 53, 68, 94 `Throwable cause` (3 constructors). Same on main [VERIFIED] |
| Framework passes a possibly-null cause itself | `CommandResult.java:179` (`axon-5.4.2` and `main`): `throw new CommandExecutionException("Checked exception while handling command.", executionException.getCause());` [VERIFIED] |
| Origin of the annotations | Introduced by "[#3816] Adopt JSpecify nullability annotations - Nullmarked (#4251)", merged 2026-03-05 (jangalinski). Issue #3816 is silent on causes [VERIFIED: gh] |
| Kotlin compile error | Probe (`kotlinc 2.4.21`, classpath axon-messaging/common/conversion 5.4.2 + jspecify): `class Overloaded : CommandExecutionException("Too busy", null, mapOf("attempts" to 2))` gives `error: null cannot be a value of a non-null type 'Throwable'.` with no flag and with `-Xjspecify-annotations=strict`. So UP-0018 should say strict is the Kotlin 2.4.21 default, not only "this repository uses it" [VERIFIED: probe output] |

**Searches (gh, read-only, 2026-11-29), `AxonIQ/AxonFramework`:** issue and PR queries `CommandExecutionException`,
`CommandExecutionException nullable|Nullable cause|null cause`, `HandlerExecutionException nullable cause`,
`QueryExecutionException cause|nullable`, `Nullable cause exception`, `jspecify nullability exception cause`,
`NullMarked exception constructors` returned nothing on nullability. Open PRs (30) filtered by changed file names
`CommandExecutionException|QueryExecutionException|HandlerExecutionException`: only **#5208**.
- **#5208** (open, not draft, Ishaan453, 2026-10-27, fixes #4949, milestone of #4949 is 5.5.0): adds a `VersionedType detailsType` to
  `HandlerExecutionException` and **new constructors in `CommandExecutionException` and `QueryExecutionException`**. Review
  required; smcvb wrote on it that the team "cannot justify diving into it just right now". It is not a competing fix, so
  ADR-0013 step 2 ("join an existing draft") does not apply, but it edits the same two files: expect a trivial textual
  conflict. Keep the PR to the annotation lines only.
- Related but different: #4949 (open, same feature), #1199/PR #1743 (2021, non-transient transport), PR #4867 (details conversion, merged).
- Branches: `axon-5.4.x` and older 5.x have the same signatures; milestones open: 5.4.3, 5.5.0 (due 2027-01-14).

**PR assessment:** appropriate. The change is 4 (+3 for `QueryExecutionException`) `@Nullable` annotations, source and
binary compatible, no behaviour change (the base class already handles null). Follow the ADR-0013 amendment of
2026-11-27 (fork outside the repo, search again, IntelliJ dry-run with `axon_code_style.xml`, Qodana diff mode, independent
review rounds, final review, publication only after the author approves diff and text). CLA signing is required
(CONTRIBUTING.md). Upstream issue templates exist: `2_enhancement_request.md` (and bug, feature, docs) [VERIFIED: gh api].
Whether to include `QueryExecutionException` is a scope choice; recommend including it in the issue as a one-line
consistency note and in the PR, since it is the same inconsistency and a reviewer would ask.

## Verified facts: connector (claims 2a and 2b)

Sources: `axon-server-connector-5.4.2-sources.jar` and `axon-common-5.4.2-sources.jar`. Paths below are under
`connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/` in `AxonIQ/axoniq-framework`,
tag `axoniq-5.4.2` (line numbers re-checked on the tag via `gh api`).

| Claim | Evidence |
|-------|----------|
| 2a: message of every cause is copied into `ErrorMessage.details` | `shared/ExceptionConverter.java` lines 84-100: `builder.addDetails(t.getMessage() == null ? t.getClass().getName() : t.getMessage());` (line 94), then `while (t.getCause() != null) { t = t.getCause(); builder.addDetails(...)` (lines 95-98) [VERIFIED] |
| Command path uses it | `command/CommandConverter.java:277` `ErrorCode errorCode = ErrorCode.getCommandExecutionErrorCode(cause);` and `:283` `.setErrorMessage(ExceptionConverter.convertToErrorMessage(clientId, errorCode, cause));` (method `convertErrorResponse`, lines 273-289) [VERIFIED] |
| The dispatcher exposes the list | `api/command/AxonServerRemoteCommandHandlingException.java:48` `super(new RemoteExceptionDescription(errorMessage.getDetailsList()), writableStackTrace);` and `AxonServerNonTransientRemoteCommandHandlingException.java:34` `... getDetailsList(), PERSISTENT)`. `ExceptionFactory.java` 162-168 builds `CommandExecutionException(errorMessage.getMessage(), new AxonServerNonTransientRemoteCommandHandlingException(...), safeDetails.get(), converter, SUPPRESS_LOCAL_STACK_TRACE)` [VERIFIED] |
| 2b: classification walks the whole chain | `shared/ErrorCode.java:117-121` `getCommandExecutionErrorCode`: `if (ExceptionUtils.isExplicitlyNonTransient(throwable)) { return ErrorCode.COMMAND_EXECUTION_NON_TRANSIENT_ERROR; } else { return ErrorCode.COMMAND_EXECUTION_ERROR; }`. `COMMAND_EXECUTION_NON_TRANSIENT_ERROR("AXONIQ-4005")` (line 46), `COMMAND_EXECUTION_ERROR("AXONIQ-4002")` (line 43). `AxonIQ/AxonFramework` `common/.../ExceptionUtils.java:78-81`: `return failure instanceof AxonNonTransientException \|\| (failure.getCause() != null && isExplicitlyNonTransient(failure.getCause()));` [VERIFIED] |
| The store conflict is non-transient | `AppendEventsTransactionRejectedException.java:36` `extends AxonNonTransientException` [VERIFIED] |
| Queries are symmetric | `ErrorCode.java:103-109` `getQueryExecutionErrorCode`; `query/QueryConverter.java:230-231`, `:364`; `AxonServerQueryBusConnector.java:361` [VERIFIED] |
| Upstream main unchanged | `ExceptionConverter`, `ErrorCode`, `ExceptionFactory` on `axoniq-framework` `main` (HEAD `6d28fd25`, 2026-11-24) are `diff`-identical to 5.4.2 [VERIFIED: gh api + diff]. Last change to `ExceptionConverter`: `fba0ff2d` 2026-10-19 (copyright) |

**Probe run this session** (JDK 25, 5.4.2 jars, no server; the classes are `@Internal` but public). A typed
`HandlerExecutionException` subclass with details `"CommandOverloaded"` and a store-like `AxonNonTransientException` cause:

```java
var store = new StoreConflict("CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met."); // extends AxonNonTransientException
var typed = new Typed("Too busy", store);          // Typed extends HandlerExecutionException, details "CommandOverloaded"
var code  = ErrorCode.getCommandExecutionErrorCode(typed);
var msg   = ExceptionConverter.convertToErrorMessage("handler", code, typed);
var remote = ExceptionConverter.convertToAxonException(code.errorCode(), msg, SerializedObject.getDefaultInstance(), null);
```

Output [VERIFIED: run]:
```
code=AXONIQ-4005
message=Too busy
details=[Too busy, CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.]
causeless code=AXONIQ-4002 details=[Too busy]
dispatcher sees: CommandExecutionException cause=AxonServerNonTransientRemoteCommandHandlingException causeMessage=An exception was thrown by the remote message handling component: Too busy
Caused by CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.
```
End-to-end on a real Axon Server 2026.1.8 the same was observed by `OverloadIntegrationTest` before the fix (ADR-0024
update of 2026-11-29: description ended with `ConsistencyConditionException: Consistency condition is not met.`, error
AXONIQ-4005). I did not rerun that end to end this session; the draft should rest on the standalone output and name the
Axon Server observation only as made with 2026.1.8 [CITED: ADR-0024 update note]. If the author wants a fully end-to-end
public repro, that needs Docker (Testcontainers) and is an extra step.

**Searches, `AxonIQ/axoniq-framework`:** queries `ExceptionConverter`, `ErrorMessage details`, `AXONIQ-4005`, `non-transient`,
`NonTransient cause`, `error details message cause`, `convertToErrorMessage`, `exception message leak`,
`CommandExecutionException`; all open PRs listed (24); recent 40 issues listed. Hits: **#811** (open, milestone "Release 5.8.0",
label "Priority 3: Could"), #323 / PR #326 (details of `HandlerExecutionException` carried over, closed/merged 2026-08-05,
the origin of `convertToDetails`), PR #637 (Void results). No issue or PR on the cause-chain text or on the transient
classification. PR #753 (remove Spring from `axon-server-connector`) touches no `shared/` or `command/` files (empty filter).

**#811 and its maintainer comments (read in full):** smcvb 2026-11-23 says a type check is impossible on the dispatcher,
"you can definitely check if `AppendEventsTransactionRejectedException` exists in the `message` from the exception you're
receiving", explains that the class may be absent on the other instance, that the append rejection is deliberately
non-transient, and that an Axon Framework enum in `details` "has merit". The author replied 2026-11-28 (unanswered
since). Nothing there discusses the sender side or the leak.

**Interaction to state honestly in the draft (important):** the maintainer's recommended workaround for #811 works
*because* cause messages cross the wire (the matched text is the dispatcher-visible message). A change that stops cause
text from crossing would remove it. So the new issue must not read as "this is obviously a bug"; it asks what a handler
author may rely on, notes the dependency, and ties any change to the retry classification in `details` discussed in #811.
Whether the copying is intended is unknown (the docs page "Exception handling in distributed scenarios" says only that
"Exception class names, stack traces, and detailed error information may not be meaningful to the receiving end"
[CITED: docs.axoniq.io/axon-framework-reference/5.4/messaging-concepts/exception-handling/]; it does not say whether
cause messages are sent). Do not claim it is an oversight, and do not claim AF4 behaviour (not verified).

## Recommendation per defect

| Defect | Where | Form | Record |
|--------|-------|------|--------|
| Nullable cause | `AxonIQ/AxonFramework` | Enhancement request now (template `2_enhancement_request.md`), offering the PR; open the PR after the maintainer reacts or together if the author prefers, under the 2026-11-27 amendment steps | existing UP-0018, stays `open` until published, then `reported` |
| Connector cause chain (leak + transience) | `AxonIQ/axoniq-framework` | One new enhancement request covering both observations (one code path, one proposed remedy), plus queries mention | **new UP-0019** (next free number; highest existing is UP-0018, no reference to UP-0019 anywhere in docs, backend, scripts or .planning) |

Why not extend UP-0003 / comment on #811: different component side (sender vs dispatcher), different removal criteria
(UP-0003: classification of a DCB conflict at the dispatcher; UP-0019: what the connector builds the error from), and a
comment would state what GitHub's backlink already shows. A short "Related" sentence in each record (UP-0003 and
UP-0019) is enough, and UP-0003's Workaround text that says the overload "carries no cause" already points to UP-0018;
add UP-0019 beside it.

## Record and marker changes (ADR-0013, `checkUpstreamRecords`)

Record format [VERIFIED: ADR-0013 "Records and markers", `docs/templates/upstream-record.md`]: `docs/upstream/NNNN-<slug>.md`,
front matter keys `id`, `product`, `product-version`, `status`, `workaround`, `upstream`, `reported`, `updated`; heading
`# UP-NNNN: <title>`; sections Symptom, Minimal reproduction, Root cause, Workaround, Removal criteria, How to verify removal,
optional `## Upstream issue draft`. `reported` needs a non-empty `upstream` list **and** the date, so until the author
publishes, both records stay `status: "open"`, `upstream: []`, `reported: null`. Drafts follow the UP-0003/UP-0001/UP-0010
layout: `## Upstream issue draft`, a `Target:` line, then the draft (UP-0010 wraps it in a four-backtick `markdown` fence;
UP-0003 inlines it as `###` title plus `####` sections). Use the four-backtick fence for the verbatim publishable block so the
inner code fences and the footer line survive. The footer is not present in any existing record draft (grep found none),
so the new blocks are the first to show it, as the memory rule requires.

- **UP-0018 edit:** add `## Upstream issue draft` (Target `AxonIQ/AxonFramework`); update `updated: "2026-11-29"`. Correct the
  Symptom: JSpecify strict is the Kotlin 2.4.21 default (error with no flag). Add to Root cause the facts above
  (`QueryExecutionException` inconsistency, `CommandResult.java:179`, #4251). Keep `workaround: true`; marker stays at
  `CommandOverloadedException.kt:29`.
- **UP-0019 (new)** `docs/upstream/0019-remote-error-copies-cause-chain.md` (slug lowercase; front matter
  `id: "UP-0019"`, `product: "axon"`, `product-version: "5.4.2"`, `status: "open"`, `workaround: true`, `upstream: []`,
  `reported: null`, `updated: "2026-11-29"`). Title suggestion: "The connector sends the messages and the non-transient
  classification of a handler exception's whole cause chain". Workaround: the overload has no cause and the store failure is
  logged locally. Removal criteria: a release where the connector builds the error from the thrown exception's own message
  and transience (or offers control, or documents the behaviour), shown by release notes or by `ExceptionConverter` /
  `ErrorCode`. Verify removal: give `CommandOverloadedException` the store failure as cause again, remove the markers, run
  `mise x -- ./gradlew :command-service:integrationTest --tests '*OverloadIntegrationTest'`, which must still find no
  store text on the dispatcher-side chain and code AXONIQ-4002.
- **Markers (own line, `UPSTREAM: UP-0019`):** (1) `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`,
  directly under the existing line 29 `// UPSTREAM: UP-0018 ...`, before `class CommandOverloadedException(attempts: Int) :`
  (line 30); the file's KDoc lines 14-22 already describe the reason. (2) `.../retry/ConflictRetry.kt` on the
  `OverloadTranslatingRetryScheduler` class (declaration at line 83, KDoc 68-82 says the overload "has no cause on purpose: the
  connector would copy the store's text ... and would classify the overload as non-transient"); the existing line 31 marker
  `UP-0003` belongs to `CONFLICT_RETRY_DECORATION_ORDER` and stays. Two markers in one file are accepted (see
  `RegisterStudentSlice.kt` lines 33 and 35: UP-0005 and UP-0014). The checker fails on a `workaround: true` record without a
  marker and on a marker naming no record, so record and markers must land in the same commit.
- Update the generated index and `docs/upstream` consumers only via `./gradlew checkUpstreamRecords`; the advisory matches
  `product: axon`, nothing to change. UP-0003's Workaround paragraph can gain "see also UP-0019" (optional).
- ADR-0013 itself needs no change (its Publication paragraph lists the first batch only; later records are not enumerated).

## Draft texts (starting points; English, self-contained, end with the footer)

Tone from #5328 and the #811 comments: factual, a one-sentence first line of intent, no emphasis, explicit offer to contribute,
exact quoted output, source permalinks at tag `axon-5.4.2` / `axoniq-5.4.2`. No links to this repository.

### Draft A: `AxonIQ/AxonFramework`

Title: `CommandExecutionException` requires a cause, although `HandlerExecutionException` accepts none

````markdown
#### Environment and versions

- Product and version: Axon Framework 5.4.2
- JDK, operating system and build tool: Temurin 25, Linux and macOS, Gradle 9.9.2; Kotlin 2.4.21 for the reproduction

#### Steps to reproduce

1. Extend `CommandExecutionException` from Kotlin and pass `null` as the cause.
2. Compile.

#### Expected behavior

The constructors accept a missing cause, as the constructors of the base class `HandlerExecutionException` do. A handler
that wants to fail with application-specific `details` and no cause chain can then throw a `CommandExecutionException`.

#### Actual behavior

```
error: null cannot be a value of a non-null type 'Throwable'.
```

#### Minimal reproduction

```kotlin
class Overloaded : CommandExecutionException("Too busy", null, mapOf("attempts" to 2))
```

Kotlin 2.4.21 reports the error above without any compiler flag. From Java the call compiles.

#### Analysis

The package `org.axonframework.messaging.commandhandling` is `@NullMarked`, and all four constructors of
`CommandExecutionException` declare `Throwable cause` without `@Nullable`
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/CommandExecutionException.java#L34-L101)).
`HandlerExecutionException` declares `@Nullable Throwable cause` on every constructor that takes one
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/core/HandlerExecutionException.java#L70)),
and `QueryExecutionException` has `@Nullable Throwable cause` on its two-argument constructor but not on the other
three ([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java#L41)).
`CommandResult` passes `executionException.getCause()` to the constructor
([source](https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/messaging/src/main/java/org/axonframework/messaging/commandhandling/gateway/CommandResult.java#L179)).

#### Proposed fix

Annotate the `cause` parameter of the four `CommandExecutionException` constructors, and of the three
`QueryExecutionException` constructors that lack it, with `@Nullable`. The change is source and binary compatible.
I am happy to contribute it as a pull request.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
Check before publishing: `QueryExecutionException` line 41 permalink and "two-argument ... other three" re-read at tag (done:
41 nullable; 53, 68, 94 not). "From Java the call compiles" is true for javac (nullness is not enforced), but was not run;
either drop the sentence or probe it. Rebase the `#L34-L101` range if main moved.

### Draft B: `AxonIQ/axoniq-framework`

Title: A `HandlerExecutionException` that wraps a failure sends the messages and the non-transient classification of its whole cause chain

````markdown
#### Environment and versions

- Product and version: Axoniq Framework 5.4.2 (`axon-server-connector`), Axon Framework 5.4.2
- Related products and versions: Axon Server 2026.1.8 (DCB context)
- JDK, operating system and build tool: Temurin 25, Linux and macOS, Gradle 9.9.2

#### Steps to reproduce

1. Throw a typed `HandlerExecutionException` with application-specific `details` and a cause from a command handler, where
   the cause or a cause below it is an `AxonNonTransientException` (for example the
   `AppendEventsTransactionRejectedException` of a failed conditional append).
2. Dispatch the command through the Axon Server connector and inspect the failure on the dispatching side.

#### Expected behavior

What the dispatcher sees is what the handler author chose: the exception's own message and details, and a transient
error code when the exception itself is transient. Or, when the whole chain is meant to cross the wire, the reference
guide says so.

#### Actual behavior

The dispatcher receives code AXONIQ-4005 (non-transient) and the message of every cause, including the text of the store failure.

#### Minimal reproduction

(standalone output of the probe, as above: code `AXONIQ-4005`, `details=[Too busy, CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.]`, and `AXONIQ-4002` with `details=[Too busy]` when the cause is null; include the ~12 probe lines)

#### Analysis

`ExceptionConverter.convertToErrorMessage` adds the message of the exception and then of every cause to
`ErrorMessage.details` (lines 94-98), and `ErrorCode.getCommandExecutionErrorCode` selects AXONIQ-4005 when
`ExceptionUtils.isExplicitlyNonTransient` finds an `AxonNonTransientException` anywhere in the chain (`ErrorCode` lines
117-121; `ExceptionUtils` in Axon Framework lines 78-81). `CommandConverter.convertErrorResponse` (lines 277 and 283) uses both,
and the queries do the same (`QueryConverter` lines 230-231). On the dispatching side the details become the description of
`AxonServerNonTransientRemoteCommandHandlingException`. The maintainer's suggestion in #811, to match the message on the
dispatching side, depends on this text, so a change here should go together with the retry-oriented classification in
`details` discussed there.

#### Proposed fix

Open question for the maintainers: should the error be built from the thrown `HandlerExecutionException` alone when it
carries details (message and transience of the exception itself), or is the whole chain intended? Either answer would
help; the second deserves a note in the exception-handling section of the reference guide. I can look into a pull request.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
Draft B is a skeleton: the planner must replace the parenthetical with the real probe code and add permalinks (tag
`axoniq-5.4.2`, paths above) before it counts as verbatim publishable. Decide with the author whether to ask the question
(as drafted) or to propose one fix; the sources do not show which behaviour is intended, so asking is the honest framing.
Do not assert that the leak affects "remote callers" beyond the dispatching application: what the dispatcher does with the
text (for example relay it to an HTTP client) is application code.

## Pitfalls and gotchas

- **Footer and self-containment:** every block ends with `_Prepared with an AI coding agent; I reviewed and approved the text before posting._`;
  no ADR, record, `UP-` id, quick-task or planning link; no Cyrillic, no word "translated" (memory rules).
- **Do not publish anything**: both records stay `open`; moving to `reported` needs URL and date (checker enforces).
- **#811 dependence** (above): do not claim the leak is a defect without the caveat; the workaround recommended there uses it.
- **#5208 overlap** for the UP-0018 PR; keep the diff to annotations, sync the fork before each run.
- **`@Internal` classes** in the Draft B probe (`ExceptionConverter`, `ErrorCode`): say so, or build the repro on a real
  Axon Server round trip.
- **`updated` key** must be bumped on every record edit; `checkUpstreamRecords` TestKit rules reject malformed markers
  (`UP-00019`, `UP-0019x`).
- Existing UP-0018 text "looks like an oversight rather than a design choice" is an opinion; keep it out of the upstream
  draft (use the verified inconsistency with `HandlerExecutionException` and `QueryExecutionException` instead).
- Run the lint steps locally before pushing (memory: `editorconfig-checker` is not covered by lefthook): Prettier on the
  Markdown, `./gradlew checkUpstreamRecords`.

## Assumptions Log

| # | Claim | Section | Risk if wrong |
|---|-------|---------|---------------|
| A1 | Draft A: "From Java the call compiles" (javac does not enforce JSpecify) | Draft A | Low; drop the sentence or run a one-line javac probe |
| A2 | Real-server end-to-end behaviour equals the standalone probe | Draft B | Medium; supported by ADR-0024's recorded `OverloadIntegrationTest` run, not rerun here |
| A3 | Whether the cause-chain copying is intended upstream | Draft B | Draft asks the question instead of asserting |
| A4 | AF4 behaved the same | not used | none; excluded from drafts |

## Sources

### Primary (HIGH)
- `axon-messaging-5.4.2-sources.jar`, `axon-common-5.4.2-sources.jar`, `axon-eventsourcing-5.4.2-sources.jar`,
  `axon-server-connector-5.4.2-sources.jar` (Gradle cache), read and probed this session.
- `gh api` read-only: `AxonIQ/AxonFramework` (tags `axon-5.4.2`, `main`, branches, milestones, PR #5208, issues #4949, #3816, PR #4251,
  CONTRIBUTING.md), `AxonIQ/axoniq-framework` (tag `axoniq-5.4.2`, `main`, issue #811 with comments, #323, PR list, issue list).
- https://docs.axoniq.io/axon-framework-reference/5.4/messaging-concepts/exception-handling/ (WebFetch).
- Repository: ADR-0013, ADR-0024 (update note), `docs/upstream/0003`, `0004`, `0010`, `0018`, `docs/templates/upstream-*.md`,
  the two `retry/` sources, `UpstreamRecordCheck.kt`, memory notes `upstream-post-checklist` and `feedback-drafts-in-english`.

## Metadata

**Confidence:** claims and line numbers HIGH; recommendations MEDIUM-HIGH (maintainer intent for the connector behaviour unknown).
**Research date:** 2026-11-29. **Valid until:** about 2026-12-13 (issue state of #5208 and #811 moves quickly; re-run the searches
immediately before publishing, as ADR-0013 step 2 requires).
