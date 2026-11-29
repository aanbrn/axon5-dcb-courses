---
phase: quick-261129-gpj
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0019-remote-error-copies-cause-chain.md
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
  - docs/upstream/0003-remote-conflict-classification.md
  - docs/upstream/0018-command-execution-exception-nullable-cause.md
autonomous: true
requirements: [UPS-01, UPS-02, UPS-03]

estimate:
  tokens: 100000
  raw_tokens: 100000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "UP-0019 exists as a full record (Symptom, Minimal reproduction, Root cause, Workaround, Removal criteria, How to verify removal) for the Axon Server connector 5.4.2 building the remote command error from the whole cause chain of the handler's exception (every cause's message in `ErrorMessage.details`, AXONIQ-4005 when any cause is an `AxonNonTransientException`), with `status: \"open\"`, `workaround: true`, `upstream: []`, `reported: null`"
    - "The two `UPSTREAM: UP-0019` markers sit on their own lines directly above `class CommandOverloadedException` and `class OverloadTranslatingRetryScheduler`, land in the same commit as the UP-0019 record, and `checkUpstreamRecords` passes"
    - "The UP-0019 Minimal reproduction is a probe that ran during execution against the cached 5.4.2 jars, with its code and output pasted verbatim: AXONIQ-4005 plus the store text in the details when the store exception is the cause, AXONIQ-4002 and only the exception's own message when there is no cause"
    - "UP-0019 holds a verbatim publishable, question-style enhancement request for `AxonIQ/axoniq-framework`: permalinks at tag `axoniq-5.4.2` (and `axon-5.4.2` for `ExceptionUtils`), the probe code and output, the caveat that the message-matching workaround suggested in #811 depends on the reported behaviour, no internal reference, plain ASCII, and the AI-assistance footer as its last line"
    - "UP-0018 states that Kotlin 2.4.21 rejects the `null` cause without any compiler flag, adds the `QueryExecutionException` inconsistency, `CommandResult.java:179` and JSpecify PR #4251 to Root cause, and holds a verbatim publishable `AxonIQ/AxonFramework` issue draft (no claim about javac, footer last) plus a recorded pull request plan that follows the ADR-0013 steps (annotation-only, four `CommandExecutionException` and three `QueryExecutionException` constructors)"
    - "UP-0003 and UP-0019 point at each other with one sentence each; UP-0003's published draft text is unchanged"
    - "Nothing is published: no fork, no push, no GitHub write of any kind; both drafts wait for the author's approval (UPS-03, ADR-0013 Publication)"
    - "Vale (0 errors, 0 warnings), typos, editorconfig-checker, Prettier through `spotlessCheck`, `checkUpstreamRecords` and `:command-service:detektMain` pass"
  artifacts:
    - path: "docs/upstream/0019-remote-error-copies-cause-chain.md"
      provides: "Upstream record and enhancement-request draft for the connector's cause-chain conversion"
      contains: "id: \"UP-0019\""
    - path: "docs/upstream/0018-command-execution-exception-nullable-cause.md"
      provides: "Corrected record, Axon Framework issue draft and pull request plan for the non-null cause parameter"
      contains: "Target: `AxonIQ/AxonFramework`"
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt"
      provides: "Marker of the causeless overload"
      contains: "UPSTREAM: UP-0019"
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
      provides: "Marker of the overload translation that builds the overload without the store failure"
      contains: "UPSTREAM: UP-0019"
    - path: "docs/upstream/0003-remote-conflict-classification.md"
      provides: "See-also link to UP-0019 in the Workaround section"
      contains: "0019-remote-error-copies-cause-chain.md"
  key_links:
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt"
      to: "docs/upstream/0019-remote-error-copies-cause-chain.md"
      via: "marker `UPSTREAM: UP-0019`, resolved by checkUpstreamRecords"
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
      to: "docs/upstream/0019-remote-error-copies-cause-chain.md"
      via: "marker `UPSTREAM: UP-0019` above OverloadTranslatingRetryScheduler, resolved by checkUpstreamRecords"
    - from: "docs/upstream/0003-remote-conflict-classification.md"
      to: "docs/upstream/0019-remote-error-copies-cause-chain.md"
      via: "see-also sentence in the Workaround section (and the reverse sentence in UP-0019)"
    - from: "docs/upstream/0018-command-execution-exception-nullable-cause.md"
      to: "docs/upstream/0019-remote-error-copies-cause-chain.md"
      via: "Symptom impact paragraph links the connector behaviour that forces the causeless overload"
---

<objective>
Prepare the upstream reports for the two Axon defects found while closing T-03-10 (quick task 261129-ezd), as ADR-0013
prescribes under "Publication (UPS-03)" and in its amendments of 2026-11-27 (pull request steps) and 2026-11-28
(self-contained, verified texts with the AI-assistance disclosure). Nothing is published.

1. New record UP-0019 for the Axon Server connector (Axoniq Framework 5.4.2): it copies the message of every cause into
   `ErrorMessage.details` and classifies the error as non-transient when any cause is an `AxonNonTransientException`.
   The record carries a completed probe and a question-style enhancement request for `AxonIQ/axoniq-framework`; the two
   `UPSTREAM: UP-0019` markers land in the same commit; UP-0003 and UP-0019 point at each other.
2. UP-0018 update: Symptom correction (strict JSpecify is the Kotlin 2.4.21 default), new Root cause facts, an
   `AxonIQ/AxonFramework` issue draft and a recorded pull request plan (annotation-only, including
   `QueryExecutionException`).

Purpose: the author gets two verbatim publishable drafts to approve, each self-contained and verified against the 5.4.2
sources, and the repository keeps record and markers consistent (UPS-01, UPS-02, UPS-03).
Output: `docs/upstream/0019-remote-error-copies-cause-chain.md` (new), updated UP-0018 and UP-0003, two marker lines.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/quick/261129-gpj-prepare-upstream-reports-for-the-axon-de/261129-gpj-RESEARCH.md
@docs/adr/0013-upstream-records-and-workaround-markers.md
@docs/templates/upstream-record.md
@docs/templates/upstream-issue.md
@docs/upstream/0018-command-execution-exception-nullable-cause.md
@docs/upstream/0003-remote-conflict-classification.md

If RESEARCH.md is missing from the worktree, read it from
/Users/afanasyev/Development/axon5-dcb-courses/.planning/quick/261129-gpj-prepare-upstream-reports-for-the-axon-de/261129-gpj-RESEARCH.md
(read only). Its "Draft A" and "Draft B" are starting texts, not final ones; the tasks below list what must change.

Planning base: `919e2b9` on `gsd/phase-03-command-walking-skeleton`.

Hard limits for the whole plan (ADR-0013, task description):

- No GitHub write of any kind: no `gh issue create`, `gh pr`, `gh repo fork`, `gh api` with a method other than GET,
  no reaction, no comment, no push. Read-only `gh api` GET calls are allowed only to double-check a permalink.
- The drafts name no record id, ADR, quick task, planning file or link into this repository, and contain no token,
  e-mail address or absolute home-directory path. They are plain ASCII English and end with this exact line:
  `_Prepared with an AI coding agent; I reviewed and approved the text before posting._`
- Every statement in a draft is verified against the 5.4.2 sources jars, a probe run during execution, or a fact the
  repository already records (ADR-0024 update of 2026-11-29, UP-0003). The maintainers' intent is asked, never asserted.
- Probes run in a scratch directory created with `mktemp -d` outside the repository; nothing from it is committed and
  nothing is downloaded. Jars come from `~/.gradle/caches/modules-2/files-2.1`.

Facts verified at planning time in the cached 5.4.2 sources jars (`axon-messaging`, `axon-common`,
`axon-eventsourcing`, `io.axoniq.framework:axon-server-connector`) and, for the paths, with read-only `gh api` at tags
`axon-5.4.2` (AxonIQ/AxonFramework) and `axoniq-5.4.2` (AxonIQ/axoniq-framework). Re-read a line in the jar before
citing it; do not download anything.

| Fact | File (repository path at the tag) | Lines |
|------|-----------------------------------|-------|
| `cause` parameter without `@Nullable` in all four constructors; constructors with Javadoc span 36-101; `org.jspecify.annotations.Nullable` imported (line 22) | AF `messaging/src/main/java/org/axonframework/messaging/commandhandling/CommandExecutionException.java` | 42, 55, 70, 96 |
| Package is `@NullMarked` | AF `messaging/src/main/java/org/axonframework/messaging/commandhandling/package-info.java` | 20 |
| `@Nullable Throwable cause` on every constructor that takes a cause (75 is private) | AF `messaging/src/main/java/org/axonframework/messaging/core/HandlerExecutionException.java` | 70, 75, 93, 108, 135 |
| Two-argument constructor `@Nullable Throwable cause`; the other three plain `Throwable cause`; `Nullable` imported (line 21) | AF `messaging/src/main/java/org/axonframework/messaging/queryhandling/QueryExecutionException.java` | 41; 53, 68, 94 |
| `throw new CommandExecutionException("Checked exception while handling command.", executionException.getCause());` | AF `messaging/src/main/java/org/axonframework/messaging/commandhandling/gateway/CommandResult.java` | 179 |
| `isExplicitlyNonTransient` walks the cause chain for `AxonNonTransientException` | AF `common/src/main/java/org/axonframework/common/ExceptionUtils.java` | 78-81 |
| `AppendEventsTransactionRejectedException extends AxonNonTransientException`; constructor `(String message)` | AF eventsourcing, `org/axonframework/eventsourcing/eventstore/AppendEventsTransactionRejectedException.java` | 36; 46 |
| JSpecify `@Nullable` is `@Target(TYPE_USE)` | `org.jspecify:jspecify:1.0.0` sources, `org/jspecify/annotations/Nullable.java` | 137 |
| `convertToErrorMessage` adds the message (or class name) of the exception and then of every cause to the details | AxF `connector/axon-server-connector/src/main/java/io/axoniq/framework/axonserver/connector/shared/ExceptionConverter.java` | 84-100 (94-98) |
| `AXONIQ-4002` and `AXONIQ-4005`; `getQueryExecutionErrorCode`; `getCommandExecutionErrorCode` | AxF `.../connector/shared/ErrorCode.java` | 43, 46; 103-109; 117-123 |
| `convertErrorResponse` uses both (code at 277, message at 283); class is `@Internal public final` | AxF `.../connector/command/CommandConverter.java` | 273-289 |
| Queries do the same | AxF `.../connector/query/QueryConverter.java` | 230-231, 364 |
| Dispatcher side rebuilds `CommandExecutionException` around `AxonServer(NonTransient)RemoteCommandHandlingException` | AxF `.../connector/shared/ExceptionFactory.java` | 154-168 |
| The remote exception's description is the details list; `ExceptionConverter` is `@Internal public final` | AxF `.../connector/api/command/AxonServerRemoteCommandHandlingException.java` | 48 |

AF = `https://github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/`, AxF = `https://github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/`.
Facts from RESEARCH.md (gh searches of 2026-11-29, not re-run here): no issue or pull request on either topic;
AxonFramework PR #5208 (open, for #4949) adds constructors to `CommandExecutionException` and `QueryExecutionException`
but is not a competing fix; the annotations came with PR #4251 ("[#3816] Adopt JSpecify nullability annotations -
Nullmarked", merged 2026-03-05); the constructors are unchanged on `main` and `axon-5.4.x`; the connector files are
unchanged on `axoniq-framework` `main` (2026-11-24); #811 covers only the dispatcher side.
The store text observed against Axon Server 2026.1.8: the store exception's message is
`CANCELLED: io.axoniq.axonserver.eventstore.api.ConsistencyConditionException: Consistency condition is not met.`
(UP-0003 quotes the full dispatcher-side message; ADR-0024's update of 2026-11-29 records AXONIQ-4005 and the
description ending with that text).
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Probe the connector conversion and record UP-0019 with both markers and the UP-0003 see-also</name>
  <files>docs/upstream/0019-remote-error-copies-cause-chain.md, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt, docs/upstream/0003-remote-conflict-classification.md</files>
  <precondition>The binary jars `axon-server-connector`, `axon-messaging`, `axon-common`, `axon-conversion`, `axon-eventsourcing` 5.4.2, `axonserver-connector-java` 2026.1.1, `protobuf-java` 4.36.2 and `jspecify` 1.0.0 are in `~/.gradle/caches/modules-2/files-2.1`, and `java -version` reports 25 (all observed at planning time).</precondition>
  <action>
Step 1, probe (scratch directory from `mktemp -d`, outside the repository). Write one Java source file, `CauseChainProbe.java`,
and run it with the JDK 25 source launcher (`java -cp CLASSPATH CauseChainProbe.java`), CLASSPATH being the cached
binary jars named in the precondition; add any further jar the launcher reports missing, taken from the
`:command-service` runtime classpath (`mise x -- ./gradlew :command-service:dependencies --configuration runtimeClasspath --console=plain`
shows the versions). The probe:
- declares a nested `Typed` class extending `org.axonframework.messaging.core.HandlerExecutionException`, whose
  constructor takes a message and a nullable cause and passes the details string `"CommandOverloaded"` (the public
  three-argument constructor of the base, line 93);
- builds the real `AppendEventsTransactionRejectedException` with the store message quoted in the context section;
- for `new Typed("Too busy", store)` and for `new Typed("Too busy", null)`, calls
  `CommandConverter.convertErrorResponse("handler", "request-1", typed, null)` and prints the response's error code,
  the error message's `getMessage()` and `getDetailsList()`;
- for the case with the store cause, feeds the response's error code, error message and payload into
  `ExceptionConverter.convertToAxonException(..., null)` and prints the simple class name of the result and of its
  cause, the cause's message, and `ExceptionUtils.isExplicitlyNonTransient(result)`.
Print short labelled lines only, never a stack trace or a path. Expected (RESEARCH.md, standalone run of the same
calls): AXONIQ-4005 and details `[Too busy, CANCELLED: ...Consistency condition is not met.]` with the store cause;
AXONIQ-4002 and details `[Too busy]` without it; on the dispatching side a `CommandExecutionException` whose cause is an
`AxonServerNonTransientRemoteCommandHandlingException` whose message carries the store text. If the real output differs
in substance, stop and report it in the SUMMARY instead of writing the record, because the record's claims rest on it.
Keep the probe source and its exact output for the record and for Task 2.

Step 2, record. Create `docs/upstream/0019-remote-error-copies-cause-chain.md` from `docs/templates/upstream-record.md`
(delete the template comment). Front matter: `id: "UP-0019"`, `product: "axon"` (the catalog key that versions both the
Axon Framework and the Axoniq Framework BOM, as UP-0003 uses), `product-version: "5.4.2"`, `status: "open"`,
`workaround: true`, `upstream: []`, `reported: null`, `updated: "2026-11-29"`. Title:
`# UP-0019: The Axon Server connector builds a remote command error from every cause of the handler's exception`.
Sections, all written from the facts table in the context section:
- Symptom: what the dispatcher receives (every cause's message in the details and, through them, in the remote
  exception's description; AXONIQ-4005 when any cause is an `AxonNonTransientException`); the impact here (the typed
  overload of ADR-0024 must carry no cause, T-03-10; before 261129-ezd a caller received Axon Server's conflict text and
  the non-transient code, observed by `OverloadIntegrationTest` against Axon Server 2026.1.8 as the ADR-0024 update
  records); observed with Axoniq Framework 5.4.2 (`axon-server-connector`) and Axon Framework 5.4.2. Queries take the same
  path. Say that the product key matches the dependency-update advisory through `axon`.
- Minimal reproduction: the probe source in a `java` fence, the artifact coordinates and versions on its classpath, the
  command shape, and the output in a `text` fence, verbatim. One sentence that `CommandConverter` and
  `ExceptionConverter` are `@Internal` and are called directly only to show the conversion without a server.
- Root cause: `ExceptionConverter.convertToErrorMessage` (lines 94-98), `ErrorCode.getCommandExecutionErrorCode`
  (117-123) over `ExceptionUtils.isExplicitlyNonTransient` (Axon Framework, 78-81), both used by
  `CommandConverter.convertErrorResponse` (277, 283); the dispatching side (`ExceptionFactory` 154-168,
  `AxonServerRemoteCommandHandlingException` 48); queries (`ErrorCode` 103-109, `QueryConverter` 230-231 and 364); link
  each at tag `axoniq-5.4.2` or `axon-5.4.2`. State that the reference guide's exception-handling page does not say
  whether cause messages are sent, so whether the behaviour is intended is unknown, and that the message match the
  maintainer suggested on #811 depends on this text crossing the wire. Note that the files are unchanged on `main` as of
  2026-11-24 (research).
- Workaround: `CommandOverloadedException` has no cause and extends `HandlerExecutionException` because of
  [UP-0018](0018-command-execution-exception-nullable-cause.md); `OverloadTranslatingRetryScheduler` logs the store failure
  locally. One bullet per marker location (both files below). One sentence linking
  [UP-0003](0003-remote-conflict-classification.md) as the dispatcher-side record of the same hop.
- Removal criteria: an Axoniq Framework release in which the connector builds the remote error from the thrown
  exception's own message and transience, or lets the handler control it, or the reference guide documents that the
  whole chain crosses; the release notes or `ExceptionConverter` and `ErrorCode` show it. A documented whole-chain
  behaviour keeps the workaround (it becomes permanent: status `wont-fix`, markers stay).
- How to verify removal: give `CommandOverloadedException` the store failure as its cause again, remove both markers, run
  `mise x -- ./gradlew :command-service:integrationTest --tests '*OverloadIntegrationTest' --rerun --console=plain`;
  the test must still find no store text on the dispatcher-side chain and a transient classification (AXONIQ-4002).
Leave out the optional `## Upstream issue draft` section; Task 2 adds it.

Step 3, markers (UPS-02; the checker fails on a `workaround: true` record without a marker, so they go into the same
commit). Each is a `//` comment on its own line, at most 120 characters, never inside the KDoc:
- `CommandOverloadedException.kt`: directly below the existing `// UPSTREAM: UP-0018 ...` line and directly above
  `class CommandOverloadedException(attempts: Int) :`, for example
  `// UPSTREAM: UP-0019 The connector forwards every cause's message and transience; keep the overload causeless.`
- `ConflictRetry.kt`: directly above `class OverloadTranslatingRetryScheduler(`, after its KDoc, for example
  `// UPSTREAM: UP-0019 A cause would carry the store's text and a non-transient code; build the overload without one.`
The existing `UPSTREAM: UP-0003` marker above `CONFLICT_RETRY_DECORATION_ORDER` stays.

Step 4, UP-0003. In its Workaround section only (not in the published draft below `## Upstream issue draft`), add one
sentence after the sentence that links UP-0018, naming [UP-0019](0019-remote-error-copies-cause-chain.md) as the record of
why a cause would carry the store's text and the non-transient code. Keep `updated: "2026-11-29"`.

Step 5. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify command. Commit the four files together
in one commit (record and markers in the same commit), with the attribution lines the session prescribes.
  </action>
  <verify>
    <automated>R=docs/upstream/0019-remote-error-copies-cause-chain.md && U=docs/upstream/0003-remote-conflict-classification.md && D=backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry && K=$D/CommandOverloadedException.kt && C=$D/ConflictRetry.kt && test -f $R && test "$(grep -c -F 'id: "UP-0019"' $R)" -eq 1 && test "$(grep -c -F 'status: "open"' $R)" -eq 1 && test "$(grep -c -F 'workaround: true' $R)" -eq 1 && test "$(grep -c -F 'upstream: []' $R)" -eq 1 && test "$(grep -c -F 'reported: null' $R)" -eq 1 && test "$(grep -c -F 'AXONIQ-4005' $R)" -ge 1 && test "$(grep -c -F 'AXONIQ-4002' $R)" -ge 1 && test "$(grep -c -F 'Consistency condition is not met.' $R)" -ge 1 && test "$(grep -c '^```java$' $R)" -ge 1 && test "$(grep -c -F '0003-remote-conflict-classification.md' $R)" -ge 1 && test "$(grep -c -F '/Users/' $R)" -eq 0 && test "$(grep -c -F 'UPSTREAM: UP-0019' $K)" -eq 1 && test "$(grep -c -F 'UPSTREAM: UP-0018' $K)" -eq 1 && test "$(grep -c -F 'UPSTREAM: UP-0019' $C)" -eq 1 && test "$(grep -c -F 'UPSTREAM: UP-0003' $C)" -eq 1 && grep -B1 '^class CommandOverloadedException' $K | head -1 | grep -q -F 'UPSTREAM: UP-0019' && grep -B1 '^class OverloadTranslatingRetryScheduler' $C | head -1 | grep -q -F 'UPSTREAM: UP-0019' && test "$(grep -c -F '0019-remote-error-copies-cause-chain.md' $U)" -eq 1 && test "$(grep -c '^updated: "2026-11-29"' $U)" -eq 1 && mise x -- vale --no-global --config .vale.ini $R $U | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude $R $U $K $C && mise x -- editorconfig-checker $R $U $K $C && mise x -- ./gradlew checkUpstreamRecords spotlessCheck :command-service:detektMain --console=plain  # chain exit status; at 919e2b9 the UP-0019 file is absent, so every count on it is 0: record file [HEAD=0 EXPECT==1]; id, status, workaround, upstream, reported lines [HEAD=0 EXPECT==1]; AXONIQ-4005, AXONIQ-4002, store text, java fence, UP-0003 link in it [HEAD=0 EXPECT>=1]; UP-0019 marker in CommandOverloadedException.kt [HEAD=0 EXPECT==1]; UP-0018 marker there [HEAD=1 EXPECT==1 @919e2b9 GUARD MUTATION: deleting or rewording the UP-0018 marker line while inserting the new one]; UP-0019 marker in ConflictRetry.kt [HEAD=0 EXPECT==1]; UP-0003 marker there [HEAD=1 EXPECT==1 @919e2b9 GUARD MUTATION: moving the new marker onto the CONFLICT_RETRY_DECORATION_ORDER line instead of adding its own line]; UP-0019 marker directly above each class [HEAD=0 EXPECT==1]; UP-0003 link to UP-0019 [HEAD=0 EXPECT==1]; UP-0003 updated date [HEAD=1 EXPECT==1 @919e2b9 GUARD MUTATION: changing the updated key of UP-0003 to another date]; Vale, typos and editorconfig-checker on UP-0003 are clean at HEAD</automated>
  </verify>
  <done>The probe ran and its code and output are in UP-0019 verbatim; UP-0019 is a complete open record; both markers sit directly above their classes in the same commit as the record; UP-0003 and UP-0019 link each other; checkUpstreamRecords, spotlessCheck, detektMain, Vale, typos and editorconfig-checker pass.</done>
</task>

<task type="auto">
  <name>Task 2: Add the AxonIQ/axoniq-framework enhancement-request draft to UP-0019</name>
  <files>docs/upstream/0019-remote-error-copies-cause-chain.md</files>
  <action>
Append `## Upstream issue draft` to UP-0019, laid out like UP-0003 and UP-0010.

Before the block (record-internal text, outside the fence): a line starting exactly with
``Target: `AxonIQ/axoniq-framework` `` naming it an enhancement request in the repository where the connector builds the
remote error; a status sentence that the draft is not published and waits for the author's approval (ADR-0013,
Publication); one sentence on why it is a new issue rather than a comment on #811 (different side of the hop, different
removal criteria, and GitHub shows the cross-reference in #811 by itself, so a comment would restate it); the reminder
to re-run the searches of 2026-11-29 (queries listed in RESEARCH.md) and to re-read #811 immediately before publishing;
then the title line
`Title: Should a remote command error carry the messages and the transience of the handler exception's whole cause chain?`

Then the verbatim publishable block in a four-backtick fence opened by a line that is exactly four backticks followed by
`markdown` and closed by a line of exactly four backticks, with `####` section headings as the published UP-0003 draft
uses. Start from RESEARCH.md "Draft B" and make these changes:
- Environment and versions: Axoniq Framework 5.4.2 (`axon-server-connector`) and Axon Framework 5.4.2; Axon Server
  2026.1.8 with a DCB context for the end-to-end observation; for the probe, the JDK exactly as `java -version` of the
  Task 1 run reports it, the operating system it ran on, and no build tool (JDK source launcher). Name no build tool or
  operating system that was not used.
- Steps to reproduce, Expected behavior: as in Draft B, question-style: either the dispatcher sees only what the
  thrown exception itself says (its message, its details, a transient code unless it is itself non-transient), or the
  reference guide documents that the whole chain crosses.
- Actual behavior: AXONIQ-4005 and the message of every cause in the details; end-to-end against Axon Server 2026.1.8 the
  dispatcher-side failure was an `AxonServerNonTransientRemoteCommandHandlingException` whose description ended with
  `ConsistencyConditionException: Consistency condition is not met.`; without a cause, AXONIQ-4002 and only the
  exception's own message. Do not claim anything about what reaches clients of the dispatching application; that is
  application code.
- Minimal reproduction: replace the Draft B placeholder with the Task 1 probe source (`java` fence), the coordinates and
  versions on its classpath, the command shape, and the output (`text` fence), all verbatim from the record; one sentence
  that `CommandConverter` and `ExceptionConverter` are `@Internal` and are called only to show the conversion without a
  server; one sentence that the store message is the one the store exception carried against Axon Server 2026.1.8.
- Analysis: permalinks at tag `axoniq-5.4.2` with line anchors from the facts table (at least `ExceptionConverter`
  `#L94-L98`, `ErrorCode` `#L117-L123`, `CommandConverter` `#L277-L283`, `QueryConverter` `#L230-L231`, `ExceptionFactory`
  `#L154-L168`) and `ExceptionUtils` at tag `axon-5.4.2` `#L78-L81`; re-read every anchored line in the cached sources jar
  first. Keep the caveat that the maintainer's suggestion in #811, to match the message on the dispatching side, depends
  on this text, so a change here belongs together with the retry-oriented classification in `details` discussed there.
  Do not judge the behaviour as unintended or as a bug, and do not mention Axon Framework 4.
- Proposed fix: the open question of Draft B, the note that the whole-chain answer deserves a sentence in the
  exception-handling section of the reference guide, and the offer to look into a pull request.
- The last non-empty line inside the fence is the footer from the context section, nothing after it.
No record id, ADR, quick-task id, planning path, repository link or absolute home-directory path inside the fence;
plain ASCII only (no typographic quotes or dashes).

Run `mise x -- ./gradlew spotlessApply --console=plain`, re-read the block after Prettier, then the verify command.
Commit the record alone.
  </action>
  <verify>
    <automated>R=docs/upstream/0019-remote-error-copies-cause-chain.md && B="$(awk '/^````markdown$/{f=1;next} /^````$/{f=0} f' $R)" && test "$(grep -c '^## Upstream issue draft$' $R)" -eq 1 && test "$(grep -c '^````markdown$' $R)" -eq 1 && test "$(grep -c -F 'Target: `AxonIQ/axoniq-framework`' $R)" -eq 1 && test "$(printf '%s\n' "$B" | grep -v '^[[:space:]]*$' | tail -1)" = '_Prepared with an AI coding agent; I reviewed and approved the text before posting._' && test "$(printf '%s\n' "$B" | grep -c -E 'UP-[0-9]{4}|ADR-[0-9]|docs/|[.]planning|aanbrn|axon5-dcb|261129|/Users/')" -eq 0 && test "$(printf '%s\n' "$B" | perl -ne '$n++ if /[^\x20-\x7E]/; END { print $n+0, "\n" }')" -eq 0 && test "$(printf '%s\n' "$B" | grep -c -F 'github.com/AxonIQ/axoniq-framework/blob/axoniq-5.4.2/')" -ge 5 && test "$(printf '%s\n' "$B" | grep -c -F 'github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/')" -ge 1 && test "$(printf '%s\n' "$B" | grep -c '^```java$')" -ge 1 && test "$(printf '%s\n' "$B" | grep -c -F 'AXONIQ-4005')" -ge 1 && test "$(printf '%s\n' "$B" | grep -c -F 'AXONIQ-4002')" -ge 1 && test "$(printf '%s\n' "$B" | grep -c -F '#811')" -ge 1 && test "$(printf '%s\n' "$B" | grep -c -F '@Internal')" -ge 1 && test "$(grep -c -F 'status: "open"' $R)" -eq 1 && test "$(grep -c -F 'upstream: []' $R)" -eq 1 && mise x -- vale --no-global --config .vale.ini $R | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude $R && mise x -- editorconfig-checker $R && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain  # chain exit status; at 919e2b9 the record is absent, so every count on it is 0 (after Task 1 the draft counts are still 0): draft heading [HEAD=0 EXPECT==1]; markdown fence [HEAD=0 EXPECT==1]; Target line [HEAD=0 EXPECT==1]; footer as last block line [HEAD=0 EXPECT==1]; internal references and non-ASCII lines in block [HEAD=0 EXPECT==0 @919e2b9 GUARD MUTATION: pasting a record id, repository path or typographic quote into the draft]; axoniq-5.4.2 permalinks in block [HEAD=0 EXPECT>=5]; axon-5.4.2 permalink in block [HEAD=0 EXPECT>=1]; java fence, AXONIQ-4005, AXONIQ-4002, #811, @Internal in block [HEAD=0 EXPECT>=1]; status open and empty upstream [HEAD=0 EXPECT==1]</automated>
    <human-check>End of the quick task: the author reads the UP-0019 draft and approves or edits it before anything is published (UPS-03); publication itself is a separate, later step.</human-check>
  </verify>
  <done>UP-0019 ends with a self-contained, question-style, verbatim publishable block for AxonIQ/axoniq-framework that holds the real probe code and output, verified permalinks and the #811 caveat, and ends with the footer; the record stays open and every lint passes.</done>
</task>

<task type="auto">
  <name>Task 3: Correct UP-0018 and add the AxonIQ/AxonFramework issue draft and the pull request plan</name>
  <files>docs/upstream/0018-command-execution-exception-nullable-cause.md</files>
  <precondition>`kotlinc -version` reports kotlinc-jvm 2.4.21 (observed at planning time), and UP-0019 from Task 1 exists.</precondition>
  <action>
Step 1, probe (scratch directory from `mktemp -d`). A Kotlin file holding the import of
`org.axonframework.messaging.commandhandling.CommandExecutionException` and the one-line class from the record's
Minimal reproduction. Compile it with `kotlinc` against the cached `axon-messaging`, `axon-common`, `axon-conversion`
5.4.2 and `jspecify` 1.0.0 jars, once with no compiler flag and once with `-Xjspecify-annotations=strict`. Expected: both
fail with `error: null cannot be a value of a non-null type 'Throwable'.` Quote the error from the `error:` token on,
without the file path in front of it. If the run without a flag compiles, keep the strict-mode wording, drop the
default claim, and say so in the SUMMARY.

Step 2, record edits (keep front matter as it is: `status: "open"`, `upstream: []`, `reported: null`,
`updated: "2026-11-29"`):
- Symptom: rewrite the first paragraph so that it no longer attributes the compile error to this repository's compiler
  flags: Kotlin 2.4.21 treats JSpecify annotations strictly by default, so passing `null` fails to compile without any
  flag (this repository also sets the strict flag and `allWarningsAsErrors`). In the impact paragraph, link
  [UP-0019](0019-remote-error-copies-cause-chain.md) where it explains why the overload must carry no cause.
- Minimal reproduction: replace the compile-condition sentence with the Step 1 result (Kotlin 2.4.21, no flag, the
  quoted error; the same with the strict flag).
- Root cause: keep the existing facts and add, with links at tag `axon-5.4.2`: `QueryExecutionException` declares
  `@Nullable Throwable cause` on its two-argument constructor (line 41) but not on the other three (53, 68, 94);
  `CommandResult` line 179 passes `executionException.getCause()`, which `Throwable.getCause()` documents may be null;
  the annotations came with PR #4251 ("[#3816] Adopt JSpecify nullability annotations - Nullmarked", merged
  2026-03-05), and #3816 says nothing about causes; unchanged on `main` and `axon-5.4.x` on 2026-11-29 (research).
  Replace the closing judgement that the stricter annotation is unintended with the verified inconsistency.
- New `## Upstream issue draft` section at the end, in this order:
  1. A line starting exactly with ``Target: `AxonIQ/AxonFramework` `` naming an enhancement request (upstream template
     `2_enhancement_request.md`) that offers the pull request; a status sentence that it is not published and waits for
     the author's approval; the order: the issue first, the pull request after the maintainer's reaction (assignment and
     milestone, as on #5328), unless the author decides to open both together.
  2. The recorded pull request plan, one item per ADR-0013 step of the 2026-11-27 amendment: fork cloned outside this
     repository, branch freshly based on upstream `main` and synced before every verification run and before
     publication; search again for issues and open or draft pull requests that touch `CommandExecutionException`,
     `QueryExecutionException` or `HandlerExecutionException` (on 2026-11-29 only #5208, which adds constructors to both
     classes for #4949 and is not a competing fix, so expect a textual conflict and keep the diff to the annotation
     lines); the diff: `@Nullable` on the `cause` parameter of the four `CommandExecutionException` constructors and of
     the three `QueryExecutionException` constructors that lack it, with the existing `org.jspecify.annotations.Nullable`
     imports, no behaviour change (the base class already handles a null cause); IntelliJ command-line formatter in
     dry-run mode with `axon_code_style.xml` and a separate IDE configuration directory, judging only added lines;
     Qodana JVM Community with `qodana.recommended` in diff mode on a separate `git worktree` of the fork; independent
     review rounds until none finds a major defect, then a control review; a final review after the last rebase that also
     checks the pull request text against the code; push, pull request and comments only after the author approves the
     final diff and text, ending with the footer; the CLA that the upstream CONTRIBUTING.md requires; after a release
     that contains the change, the record's How to verify removal.
  3. The title line `Title: CommandExecutionException requires a cause, although HandlerExecutionException accepts none`
     (class names in backticks).
  4. The verbatim publishable block in a four-backtick `markdown` fence, as in Task 2, with `####` sections. Start from
     RESEARCH.md "Draft A" and change it: Environment and versions names Axon Framework 5.4.2, the Kotlin 2.4.21
     compiler, the JDK as `java -version` reports it and the operating system of the Step 1 run, and nothing that was not
     used; Actual behavior quotes the Step 1 error; Minimal reproduction keeps the Kotlin line and says that Kotlin
     2.4.21 reports the error without any compiler flag (and with the strict flag); delete Draft A's sentence that claims
     javac accepts the same call (assumption A1, never probed, and obvious to maintainers who adopted JSpecify);
     Analysis cites with permalinks at tag `axon-5.4.2` the `@NullMarked` package (`package-info.java#L20`), the four
     constructors (`#L36-L101`), `HandlerExecutionException`, the `QueryExecutionException` lines and `CommandResult`
     `#L179` with the `getCause()` remark, re-reading every anchor in the cached sources jar first; Proposed fix names the
     seven annotations, says the change is source and binary compatible because JSpecify's `@Nullable` is a `TYPE_USE`
     annotation that leaves the constructor descriptors unchanged, and offers the pull request; the last non-empty line
     inside the fence is the footer. Same content limits as Task 2: no internal reference, no absolute home-directory
     path, plain ASCII, no opinion about the maintainers' intent.

Run `mise x -- ./gradlew spotlessApply --console=plain`, re-read the block after Prettier, then the verify command.
Commit the record alone.
  </action>
  <verify>
    <automated>N=docs/upstream/0018-command-execution-exception-nullable-cause.md && B="$(awk '/^````markdown$/{f=1;next} /^````$/{f=0} f' $N)" && test "$(grep -c -F 'which this repository uses together with' $N)" -eq 0 && test "$(grep -c -F 'Kotlin 2.4.21' $N)" -ge 2 && test "$(grep -c -F 'QueryExecutionException' $N)" -ge 2 && test "$(grep -c -F 'CommandResult' $N)" -ge 2 && test "$(grep -c -F '4251' $N)" -ge 1 && test "$(grep -c -F '0019-remote-error-copies-cause-chain.md' $N)" -ge 1 && test "$(grep -c '^## Upstream issue draft$' $N)" -eq 1 && test "$(grep -c -F 'Target: `AxonIQ/AxonFramework`' $N)" -eq 1 && test "$(grep -c -F 'axon_code_style.xml' $N)" -ge 1 && test "$(grep -c -F 'qodana.recommended' $N)" -ge 1 && test "$(grep -c -F '5208' $N)" -ge 1 && test "$(grep -c '^````markdown$' $N)" -eq 1 && test "$(printf '%s\n' "$B" | grep -v '^[[:space:]]*$' | tail -1)" = '_Prepared with an AI coding agent; I reviewed and approved the text before posting._' && test "$(printf '%s\n' "$B" | grep -c -E 'UP-[0-9]{4}|ADR-[0-9]|docs/|[.]planning|aanbrn|axon5-dcb|261129|/Users/')" -eq 0 && test "$(printf '%s\n' "$B" | perl -ne '$n++ if /[^\x20-\x7E]/; END { print $n+0, "\n" }')" -eq 0 && test "$(printf '%s\n' "$B" | grep -c -i -F 'from java')" -eq 0 && test "$(printf '%s\n' "$B" | grep -c -i -F 'call compiles')" -eq 0 && test "$(printf '%s\n' "$B" | grep -c -i -F 'oversight')" -eq 0 && test "$(printf '%s\n' "$B" | grep -c -F 'github.com/AxonIQ/AxonFramework/blob/axon-5.4.2/')" -ge 4 && test "$(printf '%s\n' "$B" | grep -c -F 'null cannot be a value of a non-null type')" -ge 1 && test "$(grep -c -F 'status: "open"' $N)" -eq 1 && test "$(grep -c -F 'upstream: []' $N)" -eq 1 && test "$(grep -c -F 'reported: null' $N)" -eq 1 && test "$(grep -c '^updated: "2026-11-29"' $N)" -eq 1 && test "$(grep -c -F '/Users/' $N)" -eq 0 && mise x -- vale --no-global --config .vale.ini $N | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude $N && mise x -- editorconfig-checker $N && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain  # chain exit status; at 919e2b9: repository-flag clause [HEAD=1 EXPECT==0]; Kotlin 2.4.21 [HEAD=0 EXPECT>=2]; QueryExecutionException [HEAD=0 EXPECT>=2]; CommandResult [HEAD=0 EXPECT>=2]; 4251 [HEAD=0 EXPECT>=1]; UP-0019 link [HEAD=0 EXPECT>=1]; draft heading [HEAD=0 EXPECT==1]; Target line [HEAD=0 EXPECT==1]; axon_code_style.xml, qodana.recommended, 5208 [HEAD=0 EXPECT>=1]; markdown fence [HEAD=0 EXPECT==1]; footer as last block line [HEAD=0 EXPECT==1]; internal references, non-ASCII lines, javac claim, intent judgement in block [HEAD=0 EXPECT==0 @919e2b9 GUARD MUTATION: copying the RESEARCH Draft A text unchanged into the block]; axon-5.4.2 permalinks in block [HEAD=0 EXPECT>=4]; quoted compiler error in block [HEAD=0 EXPECT>=1]; front matter open, empty upstream, null reported, updated date [HEAD=1 EXPECT==1 @919e2b9 GUARD MUTATION: moving the record to reported or changing its updated date]; home-directory paths [HEAD=0 EXPECT==0 @919e2b9 GUARD MUTATION: pasting a compiler error with its absolute file path]; Vale, typos and editorconfig-checker clean at HEAD</automated>
    <human-check>End of the quick task: the author reads the UP-0018 draft and the pull request plan and approves or edits them before anything is published (UPS-03, ADR-0013 amendment of 2026-11-27).</human-check>
  </verify>
  <done>UP-0018 states the Kotlin 2.4.21 default, carries the new Root cause facts and the UP-0019 link, and ends with the recorded pull request plan and a self-contained, verified AxonIQ/AxonFramework issue draft that ends with the footer; the record stays open and every lint passes.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Repository -> public upstream trackers (AxonIQ/AxonFramework, AxonIQ/axoniq-framework) | The draft blocks become public text once the author approves and posts them |
| Executor session -> GitHub | Only read-only GET calls may cross; any write is outside this task |
| Local Gradle cache -> probe JVM and compiler | The probes execute code from the cached dependency jars |

## STRIDE Threat Register

ASVS level 1, block on high. Quick-task IDs use the `T-gpj-NN` namespace.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-gpj-01 | Elevation of Privilege | Publication without approval (issue, comment, reaction, fork, push) | high | mitigate | The context section forbids every GitHub write and allows only GET; both records keep `status: "open"`, `upstream: []`, `reported: null`, which the Task 1-3 gates assert; publication stays behind the author's approval (UPS-03, ADR-0013); the SUMMARY lists every `gh` call made |
| T-gpj-02 | Information Disclosure | Draft blocks in UP-0018 and UP-0019 | medium | mitigate | Region gates on the fenced blocks reject record ids, ADR ids, repository paths, quick-task ids, the repository owner and home-directory paths, and non-ASCII text; probes print labelled values only, no stack trace or path; the compiler error is quoted from the `error:` token on |
| T-gpj-03 | Repudiation | Public claims that are wrong or unverified (line anchors, behaviour, intent) | medium | mitigate | Every anchor is re-read in the cached 5.4.2 sources jars; probe code and output are pasted verbatim from runs made during execution; the unprobed javac claim is deleted (gate); maintainer intent is posed as a question and the #811 dependency is stated; environment lines name only what was used |
| T-gpj-04 | Tampering | Record and marker consistency | low | mitigate | Record and both markers are committed together; `checkUpstreamRecords` fails on a marker without a record and on a `workaround: true` record without a marker; marker placement is gated by `grep -B1` on each class |
| T-gpj-05 | Tampering | Probe execution from the Gradle cache | low | accept | The jars are the project's resolved dependencies that every build already runs; the probes run in a `mktemp -d` directory outside the repository, download nothing and are not committed |
| T-gpj-06 | Information Disclosure | Public description of the cause-chain conversion | low | accept | The behaviour is visible in the open connector source; the dispatcher is a trusted component of the same application, and whether text reaches end users is application code, which the draft says it does not claim; no exploit or credential is involved |
| T-gpj-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install and no new dependency; tools come from the pinned `mise.toml` and the existing Gradle cache |
</threat_model>

<verification>
- The three task verify commands pass in order on the final tree.
- Record and markers share one commit:
  `S=$(git log --diff-filter=A --format=%H -- docs/upstream/0019-remote-error-copies-cause-chain.md) && test "$(git show --name-only --format= $S | grep -c -E 'CommandOverloadedException.kt|ConflictRetry.kt|0003-remote-conflict-classification.md')" -eq 3`
- `mise x -- ./gradlew checkUpstreamRecords --console=plain` passes and the generated index lists UP-0019 as open:
  `test "$(grep -c -E '^\| UP-0019 \|.*\| open \|' build/reports/governance/upstream-index.md)" -eq 1`.
- No GitHub write happened: the SUMMARY lists every `gh` call (GET only, or none).
</verification>

<success_criteria>
- UP-0019 is a complete open record with a probe run during execution, a question-style axoniq-framework draft and two
  markers committed with it; UP-0003 and UP-0019 link each other.
- UP-0018 carries the corrected Symptom, the added Root cause facts, the AxonFramework draft without the javac claim and
  the pull request plan per the ADR-0013 steps.
- Both drafts are self-contained, plain ASCII, verified, and end with the AI-assistance footer; nothing is published.
- checkUpstreamRecords, Vale, typos, editorconfig-checker, Prettier (spotlessCheck) and detektMain are green.
</success_criteria>

<output>
Create `.planning/quick/261129-gpj-prepare-upstream-reports-for-the-axon-de/261129-gpj-SUMMARY.md` when done. Include
the probe outputs (without paths), the `java -version` and `kotlinc -version` lines, the list of `gh` calls (GET only),
and any deviation from the expected probe results.
</output>
