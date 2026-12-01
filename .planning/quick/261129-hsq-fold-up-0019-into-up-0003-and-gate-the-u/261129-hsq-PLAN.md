---
phase: quick-261129-hsq
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0003-remote-conflict-classification.md
  - docs/upstream/0019-remote-error-copies-cause-chain.md
  - docs/upstream/0018-command-execution-exception-nullable-cause.md
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
autonomous: true
requirements: [UPS-01, UPS-02, UPS-03]

estimate:
  tokens: 80000
  raw_tokens: 80000
  tasks: 2
  confidence: low

must_haves:
  truths:
    - "docs/upstream/0019-remote-error-copies-cause-chain.md is deleted together with its never-published axoniq-framework issue draft, and no tracked file outside .planning names that record id or links its file"
    - "UP-0003 has a new section `## The handler side: the connector sends the whole cause chain` with the facts (every cause's message copied into `ErrorMessage.details`, AXONIQ-4005 when any cause is an `AxonNonTransientException`, AXONIQ-4002 otherwise, queries alike, the OverloadIntegrationTest observation against Axon Server 2026.1.8), the 5.4.2 probe code and output byte-identical to the deleted record, the source links at the `axoniq-5.4.2` and `axon-5.4.2` tags, the dependency of the maintainer's message match on the copied cause text, and the workaround description"
    - "Both cause-chain markers name UP-0003 with a reason that names the cause chain: one directly above `class CommandOverloadedException` (the UP-0018 marker stays directly above it) and one directly above `class OverloadTranslatingRetryScheduler`; ConflictRetry.kt then holds two UP-0003 markers on two different declarations, one per site"
    - "The deletion, the new UP-0003 section, the UP-0018 link change and the two re-pointed markers land in one commit, and `checkUpstreamRecords` passes on it"
    - "UP-0003's Workaround section lists all four of its marker sites, and its Removal criteria and How to verify removal cover the two cause-chain markers separately from the two handling-side retry markers; its front matter and the published #811 text are unchanged"
    - "UP-0003 records (status of 2026-11-29) that the handler-side findings are raised in the planned Axon Framework issue on the retry-oriented classification, or on #811, only after the maintainer answers the pending question of 2026-11-28, and that nothing is drafted for posting until then"
    - "UP-0018's pull request plan is explicitly gated: no fork, no branch and no pull request before a maintainer has answered the issue, because the non-null cause may be deliberate (it came with the blanket `@NullMarked` of JSpecify pull request #4251); the clause that allowed the issue and the pull request at once is gone"
    - "UP-0018's issue draft is question-framed (title ends with a question mark, Expected behavior says the intent is unknown, Analysis names #4251, Proposed fix asks whether the non-null cause is intended), is self-contained, and ends with `_Prepared with an AI coding agent; I reviewed and approved the text before posting._`"
    - "Nothing is published: no GitHub write of any kind; UP-0018 stays `status: \"open\"`, `upstream: []`, `reported: null`"
    - "checkUpstreamRecords, Vale (0 errors, 0 warnings), typos, editorconfig-checker, spotlessCheck and :command-service:detektMain pass"
  artifacts:
    - path: "docs/upstream/0003-remote-conflict-classification.md"
      provides: "Single record for the remote conflict classification and the connector's cause-chain conversion"
      contains: "## The handler side: the connector sends the whole cause chain"
    - path: "docs/upstream/0018-command-execution-exception-nullable-cause.md"
      provides: "Gated pull request plan and question-framed Axon Framework issue draft"
      contains: "Gate (author decision of 2026-11-29):"
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt"
      provides: "Cause-chain marker of the causeless overload, re-pointed to UP-0003"
      contains: "UPSTREAM: UP-0003"
    - path: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
      provides: "Cause-chain marker of the overload translation, re-pointed to UP-0003"
      contains: "UPSTREAM: UP-0003"
  key_links:
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt"
      to: "docs/upstream/0003-remote-conflict-classification.md"
      via: "marker `UPSTREAM: UP-0003` above `class CommandOverloadedException`, resolved by checkUpstreamRecords"
    - from: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
      to: "docs/upstream/0003-remote-conflict-classification.md"
      via: "marker `UPSTREAM: UP-0003` above `class OverloadTranslatingRetryScheduler`, resolved by checkUpstreamRecords"
    - from: "docs/upstream/0018-command-execution-exception-nullable-cause.md"
      to: "docs/upstream/0003-remote-conflict-classification.md"
      via: "Symptom impact paragraph links the connector behaviour that forces the causeless overload"
---

<!-- planner-discipline-allow: UP-0019 -->
<!-- planner-discipline-allow: 0019-remote -->

<objective>
Carry out the author decisions of 2026-11-29 on the upstream records written by quick task 261129-gpj. Nothing is
published.

1. Fold UP-0019 into UP-0003. The connector findings (every cause's message copied into `ErrorMessage.details`; the
   transient versus non-transient code chosen over the whole cause chain; the verified 5.4.2 probe) belong to the topic
   of AxonIQ/axoniq-framework#811: #811 shows the same AXONIQ-4005 with the original message text, the maintainer's
   message-matching workaround depends on the copied cause text, and the retry-oriented classification in the details of
   `HandlerExecutionException` that both sides support would also cover the classification half. The facts, the probe
   (code and output) and the workaround description move into a new UP-0003 section; both cause-chain markers are
   re-pointed to UP-0003; the UP-0019 record and its separate axoniq-framework draft are deleted; every UP-0019 link goes;
   UP-0003 records that these findings are raised in the planned Axon Framework issue (or on #811) only after the
   maintainer answers. One commit, so that `checkUpstreamRecords` sees records and markers agree at every commit.
2. Gate the UP-0018 pull request on a maintainer reply: no fork and no pull request until a maintainer has answered the
   issue, because the non-null cause may be deliberate (blanket `@NullMarked` of JSpecify pull request #4251); the
   issue draft becomes question-framed and stays self-contained with the AI-assistance footer last.

Purpose: one record per upstream topic, markers that point at it, and no upstream work started before the maintainers
have answered the open questions (UPS-01, UPS-02, UPS-03; ADR-0013).
Output: updated `docs/upstream/0003-remote-conflict-classification.md` and
`docs/upstream/0018-command-execution-exception-nullable-cause.md`, deleted
`docs/upstream/0019-remote-error-copies-cause-chain.md`, two re-pointed marker lines.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0013-upstream-records-and-workaround-markers.md
@docs/templates/upstream-record.md
@docs/templates/upstream-issue.md
@docs/upstream/0003-remote-conflict-classification.md
@docs/upstream/0018-command-execution-exception-nullable-cause.md
@docs/upstream/0019-remote-error-copies-cause-chain.md
@backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
@backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt

Planning base: `c4c2f7e` on `gsd/phase-03-command-walking-skeleton`. The gates compare against blobs at that commit, so
the worktree branch must contain it.

Hard limits for the whole plan (task description, ADR-0013 Publication):

- No GitHub write of any kind: no `gh issue create`, `gh issue comment`, `gh pr`, `gh repo fork`, `gh api` with a method
  other than GET, no reaction, no push. Read-only `gh pr view` / `gh issue view` / `gh api` GET calls are allowed only to
  re-confirm a fact already in the records; list every `gh` call in the SUMMARY.
- Draft nothing new for posting about the cause-chain findings. The only upstream draft that changes is the UP-0018 one.
- The UP-0018 draft names no record id, ADR, quick task, threat id, planning file or path or link into this repository,
  contains no token, e-mail address or home-directory path, is plain ASCII English, and ends with this exact line:
  `_Prepared with an AI coding agent; I reviewed and approved the text before posting._`
- Markdown records are hand-wrapped at 120 columns (Prettier runs with `proseWrap: preserve`, so it does not rewrap).
  Run `mise x -- ./gradlew spotlessApply` before each commit; the pre-commit hook also formats staged files.

Facts verified at planning time on `c4c2f7e`:

- `checkUpstreamRecords` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt`)
  groups markers by record id with no per-file or per-record limit, requires only the six `##` sections by name (any
  order, extra `##` sections allowed), scans `**/*.kt` and `**/*.md` but excludes `docs/upstream/**`, `docs/templates/**`
  and `**/.planning/**`, and writes its index to `build/reports/.../upstream-index.md` (generated, not committed). So no
  committed index needs editing, and the `.planning` mentions of UP-0019 from quick task 261129-gpj stay as history.
- Tracked mentions of UP-0019 outside `.planning` (8 lines): the record itself, line 70 of UP-0003, line 25 of UP-0018,
  line 30 of `CommandOverloadedException.kt`, line 83 of `ConflictRetry.kt`. No ADR, template or other doc names it.
- UP-0003 already has the markers on line 31 of `ConflictRetry.kt` (above `CONFLICT_RETRY_DECORATION_ORDER`) and on
  line 143 of `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`.
  After this plan it has four marker sites.
- UP-0003 defines the reference-style link labels `[factory]` (ExceptionFactory L162-L168) and `[retrying]`; UP-0019
  defines its own `[factory]` (L154-L168) plus `[converter]`, `[error-code]`, `[error-code-query]`, `[utils]`,
  `[command-converter]`, `[remote]`, `[query-converter]` and `[query-converter-update]`. Moved labels must be renamed so
  no label is defined twice (Markdown silently uses the first definition).
- UP-0003 has no Java or text code block today (only one Kotlin block, inside the published #811 text under
  `### A dispatch-side retry cannot recognise a DCB conflict that arrives from Axon Server`).
- Vale and typos are clean on UP-0003, UP-0018 and UP-0019 at `c4c2f7e`.
- Marker decision (task description allows merging only if the checker or readability requires it): no merge. The two
  UP-0003 markers in `ConflictRetry.kt` sit on different declarations with different reasons (retry placement versus
  cause chain), the checker accepts several markers of one record, and merging would leave the overload translation
  site unmarked.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Fold the cause-chain record into UP-0003 and re-point its markers, in one commit</name>
  <files>docs/upstream/0003-remote-conflict-classification.md, docs/upstream/0019-remote-error-copies-cause-chain.md, docs/upstream/0018-command-execution-exception-nullable-cause.md, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt</files>
  <precondition>`git merge-base --is-ancestor c4c2f7e HEAD` succeeds and `docs/upstream/0019-remote-error-copies-cause-chain.md` exists in the worktree.</precondition>
  <action>
Thin end-to-end path: record text, markers and the checker move together, so `checkUpstreamRecords` passes at this
commit. Read UP-0019 once in full before editing; every moved fact comes from it, nothing is re-derived or re-probed (the
probe ran on 2026-11-29 and nothing it depends on has changed).

A. New section in `docs/upstream/0003-remote-conflict-classification.md`, inserted after the link definitions that close
`## Root cause` and before `## Workaround`, with the exact heading `## The handler side: the connector sends the whole cause chain`
and no subheadings. Content, in this order, adapted from UP-0019 so that it reads as part of UP-0003:

1. The behaviour (from the UP-0019 Symptom, first paragraph): the connector builds the error sent to the dispatcher from
   the whole cause chain, copies the message of the exception and of every cause into `ErrorMessage.details`, which
   become the description of the remote exception on the dispatching side, and picks AXONIQ-4005 when any cause is an
   `AxonNonTransientException`, AXONIQ-4002 otherwise; a typed wrapper therefore sends the wrapped text and, for a
   non-transient cause, a non-transient code; queries take the same path. Then one sentence tying it to this record:
   this is the handling side of the same hop, #811 shows the same AXONIQ-4005 with the original message text, and the
   message match described under Workaround works only because the copied cause text crosses.
2. The impact (from the UP-0019 Symptom, second paragraph): the typed overload of ADR-0024 must be transient and carry no
   store text (T-03-10); before quick task 261129-ezd it kept the store exception as its cause, and
   `OverloadIntegrationTest` observed against Axon Server 2026.1.8 the `AxonServerNonTransientRemoteCommandHandlingException`
   with AXONIQ-4005 whose description ended with the consistency-condition text; the overload now has no cause, so the
   probe below shows both outcomes. Keep the ADR-0024 relative link as `../adr/0024-bounded-conflict-retry-and-typed-overload.md`.
   Name the versions: Axoniq Framework 5.4.2 (`axon-server-connector`) and Axon Framework 5.4.2; drop the product-key
   sentence (UP-0003 already has `product: "axon"`).
3. The probe introduction (UP-0019 Minimal reproduction, first paragraph), then the Java code block, the run paragraph
   (2026-11-29, Temurin 25.0.5.1 on macOS arm64, JDK source launcher, the ten jar coordinates, the SLF4J note) and the
   text output block, the two code blocks copied byte for byte from the UP-0019 record body (not from its draft).
4. The source analysis (all three UP-0019 Root cause paragraphs): `ExceptionConverter.convertToErrorMessage`,
   `ErrorCode.getCommandExecutionErrorCode` with `ExceptionUtils.isExplicitlyNonTransient`, `CommandConverter`,
   `ExceptionFactory`, `AxonServerRemoteCommandHandlingException`, the query counterparts, the reference-guide paragraph
   (intent unknown), and the sentence that the connector files are unchanged on `main` as of 2026-11-24 (research of
   2026-11-29). Replace its self-link to UP-0003 with a reference to the Workaround section of this record.
5. The workaround description (UP-0019 Workaround, first paragraph): `CommandOverloadedException` has no cause, so the
   connector sends only its own message and a transient code; it extends `HandlerExecutionException` because of
   UP-0018 (keep the relative link `0018-command-execution-exception-nullable-cause.md`); `OverloadTranslatingRetryScheduler`
   logs the store failure locally and builds the overload from the attempt count alone; the marker sites are listed
   under Workaround.
6. One closing sentence: publication of these findings is gated, see the status of 2026-11-29 under Upstream issue draft.
7. The moved link reference definitions, every label prefixed with `chain-` (for example `[chain-factory]`,
   `[chain-converter]`), targets unchanged (tags `axoniq-5.4.2` and `axon-5.4.2`), and the in-text references renamed to
   match.

B. `## Workaround` of UP-0003: replace the sentence that links the deleted record with one that points to the new
section by its heading text ("The section ... above records why a cause would carry the store's text and the
non-transient code."). In the bullet list, change the `ConflictRetry.kt` bullet to name both of its markers (the decoration
order on `CONFLICT_RETRY_DECORATION_ORDER`, and the overload translation in `OverloadTranslatingRetryScheduler` for the
cause chain), and add a bullet for
`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`: the
causeless overload, marked for the cause chain, with the UP-0018 marker on the same class covering its base class. Keep
the other bullets and the dispatch-side experiment paragraphs unchanged.

C. `## Removal criteria` of UP-0003: add a closing paragraph. The criterion above covers the handling-side retry and its
two markers. The two cause-chain markers have their own criterion, carried over from UP-0019: an Axoniq Framework release
in which the connector builds the remote error from the thrown exception's own message and transience, or lets the
handler control it, shown by the release notes or by `ExceptionConverter` and `ErrorCode` in the source. The
retry-oriented classification named above would also cover the classification half (the dispatcher could judge a retry
from the classification instead of the error code), but not the message half, because the store's text would still
cross the hop (T-03-10). If the reference guide documents instead that the whole chain crosses, the causeless overload
becomes permanent, those two markers stay (ADR-0013, D-45), and the record cannot reach `workaround-removed` while they
remain.

D. `## How to verify removal` of UP-0003: in the first sentence, replace the wording that deletes "both markers" with the
decorator's two markers by name (on `CONFLICT_RETRY_DECORATION_ORDER` in `ConflictRetry.kt` and in
`CommandServiceConfigurationEnhancer.kt`). Add a paragraph for the two cause-chain markers, carried over from UP-0019:
give `CommandOverloadedException` the store failure as its cause again, remove those two markers, and run
`mise x -- ./gradlew :command-service:integrationTest --tests '*OverloadIntegrationTest' --rerun --console=plain`; the
test must still find no store text on the dispatcher-side chain and a transient classification (AXONIQ-4002).

E. `## Upstream issue draft` of UP-0003: directly after the line that starts `Status on 2026-11-28:` and before the
`### A dispatch-side retry cannot recognise ...` heading, add an entry starting `Status on 2026-11-29:` that says: still
open and waiting for the maintainer's answer on the Axon Framework issue; by author decision of 2026-11-29 the
handler-side findings of the new section belong to this topic (same AXONIQ-4005 with the original message text in #811;
the maintainer's message match depends on the copied cause text; the retry-oriented classification that the maintainer
sees merit in and the author supports would also cover the classification half); they are to be raised in the planned
Axon Framework issue on the retry-oriented classification, or on #811, only after the maintainer has answered the
question of 2026-11-28, and no text is drafted for posting until then; a separate `AxonIQ/axoniq-framework` issue drafted
for them on 2026-11-29 was withdrawn unpublished; before they are raised, re-run the searches of 2026-11-29 on
`AxonIQ/axoniq-framework` (the nine search terms and the open pull request list that UP-0019 names), re-read #811 with
its comments and re-check the line anchors against the tags. Do not touch anything from the `### A dispatch-side retry`
heading to the end of the file: that is the published #811 text. Leave the front matter unchanged (`status: "reported"`,
the #811 link, `reported: "2026-11-23"`, `updated: "2026-11-29"`).

F. `docs/upstream/0018-command-execution-exception-nullable-cause.md`, Symptom, second paragraph: replace the link to the
deleted record with `[UP-0003](0003-remote-conflict-classification.md)`, which now holds those facts. Nothing else in
UP-0018 changes in this task.

G. Markers. In `CommandOverloadedException.kt`, replace line 30 (the cause-chain marker directly above the class, below
the UP-0018 marker, which stays as is) with exactly:
`// UPSTREAM: UP-0003 The connector sends the cause chain's messages and transience; keep the overload causeless.`
In `ConflictRetry.kt`, replace line 83 (the marker directly above `class OverloadTranslatingRetryScheduler`) with exactly:
`// UPSTREAM: UP-0003 The connector sends the cause chain's text and transience; build the overload without a cause.`
Leave the UP-0003 marker on line 31 as is. Each marker stays on its own line; both lines are at most 120 columns.

H. Delete `docs/upstream/0019-remote-error-copies-cause-chain.md` with `git rm`. Its axoniq-framework draft was never
published and is not kept anywhere.

I. Run `mise x -- ./gradlew spotlessApply`, then the verify command, then commit all five paths in one commit:
`docs(quick-261129-hsq): fold UP-0019 into UP-0003 and re-point its markers`, ending with the attribution trailer from
the session's system reminder.
  </action>
  <verify>
    <automated>U=docs/upstream/0003-remote-conflict-classification.md && E=docs/upstream/0018-command-execution-exception-nullable-cause.md && R=docs/upstream/0019-remote-error-copies-cause-chain.md && D=backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry && K=$D/CommandOverloadedException.kt && C=$D/ConflictRetry.kt && OR=$(git show c4c2f7e:$R) && OU=$(git show c4c2f7e:$U) && test ! -e $R && ! git grep -q -e 'UP-0019' -e '0019-remote' -- . ':!.planning' && test "$(grep -c -x -F '## The handler side: the connector sends the whole cause chain' $U)" -ge 1 && test "$(grep -c '^```java$' $U)" -ge 1 && test "$(grep -c -F 'CauseChainProbe' $U)" -ge 2 && test "$(grep -c -F 'isExplicitlyNonTransient=true' $U)" -ge 1 && test "$(grep -c -F 'AXONIQ-4002' $U)" -ge 2 && test "$(grep -c -F 'retry/CommandOverloadedException.kt' $U)" -ge 1 && test "$(grep -c -F 'Status on 2026-11-29' $U)" -ge 1 && test -z "$(grep -E '^\[[^]]+\]: ' $U | cut -d: -f1 | sort | uniq -d)" && test "$(grep -c -F 'upstream: ["https://github.com/AxonIQ/axoniq-framework/issues/811"]' $U)" -ge 1 && test "$(grep -c -F 'status: "reported"' $U)" -ge 1 && test "$(grep -c -F 'updated: "2026-11-29"' $U)" -ge 1 && test -n "$(awk '/^```java$/{f=1;next} /^```$/{if(f){exit}} f' $U)" && diff <(printf '%s\n' "$OR" | awk '/^```java$/{f=1;next} /^```$/{if(f){exit}} f') <(awk '/^```java$/{f=1;next} /^```$/{if(f){exit}} f' $U) && diff <(printf '%s\n' "$OR" | awk '/^```text$/{f=1;next} /^```$/{if(f){exit}} f') <(awk '/^```text$/{f=1;next} /^```$/{if(f){exit}} f' $U) && diff <(printf '%s\n' "$OU" | sed -n '/^### A dispatch-side retry cannot recognise/,$p') <(sed -n '/^### A dispatch-side retry cannot recognise/,$p' $U) && test "$(grep -c -F '0003-remote-conflict-classification.md' $E)" -ge 1 && test "$(grep -c -F 'UPSTREAM: UP-0003' $K)" -ge 1 && test "$(grep -c -F 'UPSTREAM: UP-0018' $K)" -ge 1 && test "$(grep -c -F 'UPSTREAM: UP-0003' $C)" -ge 2 && grep -B1 '^class CommandOverloadedException' $K | head -1 | grep -q -F 'UPSTREAM: UP-0003' && grep -B1 '^class CommandOverloadedException' $K | head -1 | grep -q -F 'cause chain' && grep -B2 '^class CommandOverloadedException' $K | head -1 | grep -q -F 'UPSTREAM: UP-0018' && grep -B1 '^class OverloadTranslatingRetryScheduler' $C | head -1 | grep -q -F 'UPSTREAM: UP-0003' && grep -B1 '^class OverloadTranslatingRetryScheduler' $C | head -1 | grep -q -F 'cause chain' && grep -B1 '^const val CONFLICT_RETRY_DECORATION_ORDER' $C | head -1 | grep -q -F 'UPSTREAM: UP-0003' && test -z "$(awk 'length > 120' $K $C)" && mise x -- vale --no-global --config .vale.ini $U $E | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude $U $E $K $C && mise x -- editorconfig-checker $U $E $K $C && mise x -- ./gradlew checkUpstreamRecords spotlessCheck :command-service:detektMain --console=plain  # baselines @c4c2f7e: record file count [HEAD=1 EXPECT==0]; tracked lines naming the old id outside .planning [HEAD=8 EXPECT==0]; new heading [HEAD=0 EXPECT>=1]; java fence in U [HEAD=0 EXPECT>=1]; CauseChainProbe [HEAD=0 EXPECT>=2]; isExplicitlyNonTransient=true [HEAD=0 EXPECT>=1]; AXONIQ-4002 [HEAD=0 EXPECT>=2]; CommandOverloadedException.kt bullet [HEAD=0 EXPECT>=1]; Status on 2026-11-29 [HEAD=0 EXPECT>=1]; duplicate link labels [HEAD=0 EXPECT==0 GUARD MUTATION: moving [factory] without the chain- prefix]; front matter upstream/status/updated [HEAD=1 EXPECT>=1 GUARD MUTATION: editing UP-0003 front matter]; diff lines of the moved java block against the record at c4c2f7e [HEAD=41 EXPECT==0]; diff lines of the moved text block [HEAD=11 EXPECT==0]; diff lines of the published #811 region [HEAD=0 EXPECT==0 GUARD MUTATION: editing the published draft]; UP-0018 link to UP-0003 [HEAD=0 EXPECT>=1]; UP-0003 marker in K [HEAD=0 EXPECT>=1]; UP-0018 marker in K [HEAD=1 EXPECT>=1 GUARD MUTATION: deleting the UP-0018 line]; UP-0003 markers in C [HEAD=1 EXPECT>=2]; UP-0003 marker with a cause-chain reason directly above each class [HEAD=0 EXPECT>=1]; UP-0003 marker above the decoration order [HEAD=1 EXPECT>=1 GUARD MUTATION: merging the two C markers]; lines over 120 in K/C [HEAD=0 EXPECT==0 GUARD MUTATION: a longer marker reason]; Vale/typos clean on U and E at HEAD</automated>
  </verify>
  <done>The cause-chain record and its draft are gone and nothing tracked outside `.planning` names it; UP-0003 carries the
facts, the byte-identical probe code and output, the source links, the workaround description, separate removal criteria
and verification for the two cause-chain markers, and the 2026-11-29 status that gates raising the findings on the
maintainer's answer; both cause-chain markers name UP-0003 with a cause-chain reason; UP-0018 links UP-0003; all of it is
one commit, and `checkUpstreamRecords`, Vale, typos, editorconfig-checker, `spotlessCheck` and
`:command-service:detektMain` pass.</done>
</task>

<task type="auto">
  <name>Task 2: Gate the UP-0018 pull request on a maintainer reply and question-frame its issue draft</name>
  <files>docs/upstream/0018-command-execution-exception-nullable-cause.md</files>
  <action>
Edit only `docs/upstream/0018-command-execution-exception-nullable-cause.md`, section `## Upstream issue draft` and the
draft inside it. Front matter, Symptom, Minimal reproduction, Root cause, Workaround, Removal criteria and How to verify
removal stay as Task 1 left them.

A. Target line: keep the target and the upstream template name, and replace "that offers the pull request" with wording
that the request asks whether the non-null cause is intended and offers a pull request if a change is wanted.

B. Status paragraph: keep "Status on 2026-11-29: not published. The draft waits for the author's approval (ADR-0013,
Publication)." Replace the sentence about the order of issue and pull request, including its closing clause that let the
author publish both at once, with a paragraph that begins exactly `Gate (author decision of 2026-11-29):` and says: no
fork, no branch and no pull request before a maintainer has answered the issue; the non-null cause may be deliberate,
because it came with the blanket `@NullMarked` of the JSpecify pull request #4251 (for #3816, which says nothing about
causes), not with a decision about causes; the answer decides whether a pull request is wanted at all and what it
changes; the steps below start only after that answer.

C. The sentence that introduces the recorded pull request plan: add that the plan applies only once the gate above has
opened. Keep the seven numbered steps; in step 1 (**Fork.**) add that it starts only after the maintainer's answer asks
for or accepts a pull request. Do not reword the other steps.

D. Title line: replace its text after "Title: " with the question "Should the constructors of CommandExecutionException
accept a missing cause, as those of HandlerExecutionException do?", on one line, with the two class names in single
backticks as in the current title, and the line ending with the question mark.

E. Inside the draft (the four-backtick markdown block), keep the seven template headings and the Environment, Steps,
Actual behavior and Minimal reproduction subsections unchanged, and rewrite three parts in a question-framed, neutral
voice that does not call the non-null cause a defect, a mistake or an accident:
- Expected behavior: say that the author is not sure what is intended; if a missing cause is meant to be allowed, as on
  the constructors of the base class `HandlerExecutionException`, a handler could throw a `CommandExecutionException`
  with application-specific `details` and no cause chain; if a cause is required on purpose, a note in the Javadoc would
  make that visible. The word "intended" appears in this subsection.
- Analysis: keep the four existing paragraphs and add one: the package-level `@NullMarked` came with #4251, which adopted
  JSpecify for #3816; #3816 does not mention causes, so the author cannot tell whether a required cause is intended.
  These facts are in the record's Root cause (research of 2026-11-29); optionally re-confirm the title and merge date with
  a read-only `gh pr view 4251 --repo AxonIQ/AxonFramework --json title,mergedAt` and record the call in the SUMMARY.
- Proposed fix: open with the question whether the non-null `cause` is intended; then, if it is not, the seven `@Nullable`
  annotations (four `CommandExecutionException` constructors, three `QueryExecutionException` constructors) with the
  existing source and binary compatibility argument (`TYPE_USE`, unchanged descriptors); if it is, a Javadoc note on the
  constructors; then the offer to contribute a pull request if a change is wanted.
The draft must stay self-contained: no record id, ADR, quick task, threat id, repository path or link, planning file,
home-directory path, e-mail or token, plain ASCII only. Its last non-empty line stays exactly
`_Prepared with an AI coding agent; I reviewed and approved the text before posting._`

F. Run `mise x -- ./gradlew spotlessApply`, then the verify command, then commit:
`docs(quick-261129-hsq): gate the UP-0018 pull request on a maintainer reply`, ending with the attribution trailer from
the session's system reminder.
  </action>
  <verify>
    <automated>E=docs/upstream/0018-command-execution-exception-nullable-cause.md && DR() { awk '/^````markdown$/{f=1;next} /^````$/{f=0} f' $E; } && test "$(grep -c -F 'Gate (author decision of 2026-11-29):' $E)" -ge 1 && test "$(grep -c -F 'open both together' $E)" -eq 0 && test "$(grep '^Title: ' $E | grep -c '?$')" -ge 1 && test "$(DR | grep -c -F '#4251')" -ge 1 && test "$(sed -n '/^#### Proposed fix/,/^````$/p' $E | grep -c '?')" -ge 1 && test "$(sed -n '/^#### Expected behavior/,/^#### Actual behavior/p' $E | grep -c 'intended')" -ge 1 && test "$(DR | grep -c -E 'UP-[0-9]|ADR|docs/|\.planning|T-03|quick task|/Users/|aanbrn')" -eq 0 && test "$(DR | grep -c -i -w -E 'oversight|bugs?')" -eq 0 && test "$(DR | LC_ALL=C grep -c '[^ -~]')" -eq 0 && test "$(DR | grep -v '^$' | tail -1)" = '_Prepared with an AI coding agent; I reviewed and approved the text before posting._' && test "$(DR | grep -c -x -E '#### (Environment and versions|Steps to reproduce|Expected behavior|Actual behavior|Minimal reproduction|Analysis|Proposed fix)')" -ge 7 && test "$(grep -c '^````' $E)" -ge 2 && test "$(grep -c -F 'status: "open"' $E)" -ge 1 && test "$(grep -c -F 'upstream: []' $E)" -ge 1 && test "$(grep -c -F 'reported: null' $E)" -ge 1 && ! grep -q -e 'UP-0019' -e '0019-remote' $E && mise x -- vale --no-global --config .vale.ini $E | grep -Eq '(^|[^0-9])0 errors, 0 warnings' && mise x -- typos --isolated --config _typos.toml --force-exclude $E && mise x -- editorconfig-checker $E && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain  # baselines @c4c2f7e: gate sentence [HEAD=0 EXPECT>=1]; simultaneous-publication clause [HEAD=1 EXPECT==0]; title ends with ? [HEAD=0 EXPECT>=1]; #4251 in draft [HEAD=0 EXPECT>=1]; ? in Proposed fix [HEAD=0 EXPECT>=1]; intended in Expected behavior [HEAD=0 EXPECT>=1]; internal references in draft [HEAD=0 EXPECT==0 GUARD MUTATION: citing a record, ADR or path in the new paragraphs]; defect wording in draft [HEAD=0 EXPECT==0 GUARD MUTATION: calling the non-null cause a mistake]; non-ASCII in draft [HEAD=0 EXPECT==0 GUARD MUTATION: typographic quotes or dashes in the new paragraphs]; footer as last non-empty line [HEAD=1 EXPECT==1 GUARD MUTATION: appending text after the footer]; seven template headings [HEAD=7 EXPECT>=7 GUARD MUTATION: dropping a template heading while rewriting]; four-backtick fences [HEAD=2 EXPECT>=2 GUARD MUTATION: breaking the draft fence]; front matter open/[]/null [HEAD=1 EXPECT>=1 GUARD MUTATION: moving the record to reported]; old record link in E, HEAD is c4c2f7e and Task 1 already removes it [HEAD=1 EXPECT==0]; Vale/typos clean at HEAD</automated>
  </verify>
  <done>UP-0018 states the gate (no fork, branch or pull request before a maintainer answers, because the non-null cause
may be deliberate and came with #4251), no longer allows the issue and pull request at once, keeps its seven pull request
steps behind that gate, and holds a question-framed, self-contained, ASCII-only issue draft that ends with the
AI-assistance footer; the record stays `open` with no upstream link; Vale, typos, editorconfig-checker,
`checkUpstreamRecords` and `spotlessCheck` pass.</done>
</task>

</tasks>

<coverage_audit>
| Source | Item | Covered by |
|--------|------|------------|
| GOAL (1) | Move facts, probe (code and output) and workaround description into a new UP-0003 section | Task 1 A, B |
| GOAL (1) | Re-point both cause-chain markers to UP-0003, one per site, reason names the cause chain; merge only if needed | Task 1 G (no merge, reason in context) |
| GOAL (1) | Delete the UP-0019 record and its separate axoniq-framework draft | Task 1 H |
| GOAL (1) | Remove UP-0019 links everywhere (UP-0003, UP-0018, generated index) | Task 1 B, F; the index is generated under `build/`, nothing committed |
| GOAL (1) | Record in UP-0003 that the findings are raised only after the maintainer answers; draft nothing | Task 1 A6, E |
| GOAL (1) | One commit so records and markers agree | Task 1 I, plan verification |
| GOAL (2) | Pull request plan gated: no fork, no PR until a maintainer answers; reason #4251 | Task 2 A, B, C |
| GOAL (2) | Draft question-framed, no defect wording, self-contained, no UP-0019, footer last | Task 2 D, E |
| GOAL | Checks green; nothing published | Task 1 and 2 verify; context hard limits |
| REQ UPS-01 | Full record body for every marker | Task 1 C, D (removal criteria and verification for the moved markers) |
| REQ UPS-02 | Markers consistent with records | Task 1 G, H, `checkUpstreamRecords` |
| REQ UPS-03 | Publication only after approval | Task 1 E, Task 2 B; threat T-hsq-01 |
</coverage_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Repository to public upstream trackers | Record text that may later be posted to AxonIQ GitHub repositories; crossing needs the author's approval (UPS-03) |
| Records to the build gate | `checkUpstreamRecords` trusts that records and markers change together |

## STRIDE Threat Register

ASVS level 1, block on high. Quick-task IDs use the `T-hsq-NN` namespace.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-hsq-01 | Elevation of Privilege | Publication without approval (issue, comment, reaction, fork, branch, push, pull request) | high | mitigate | Context hard limits forbid every GitHub write and allow only read-only `gh` reads, listed in the SUMMARY; UP-0018 keeps `open`, `upstream: []`, `reported: null` and UP-0003 keeps its upstream list (Task 1 and 2 gates); UP-0003 says nothing is drafted for the cause-chain findings and UP-0018 gates the fork and pull request on a maintainer answer |
| T-hsq-02 | Information Disclosure | UP-0018 draft block | medium | mitigate | Task 2 region gates reject record ids, ADR ids, repository paths, planning files, threat ids, the owner name, home-directory paths and non-ASCII text, and require the footer as the last line |
| T-hsq-03 | Tampering | Record and marker consistency during the fold | medium | mitigate | Deletion, new section and both re-pointed markers land in one commit (Task 1 I, plan verification); `checkUpstreamRecords` fails on a marker without a record; a repository-wide grep proves no tracked file outside `.planning` still names the deleted id |
| T-hsq-04 | Repudiation | Loss of verified evidence when the record is deleted | medium | mitigate | The probe code and output are diffed byte for byte against the record at `c4c2f7e`; the run date, JDK and jar list move with them; the withdrawal of the unpublished draft and the searches to re-run are logged in the UP-0003 status of 2026-11-29 |
| T-hsq-05 | Tampering | Already-published #811 text inside UP-0003 | medium | mitigate | Task 1 diffs the region from the published heading to the end of the file against `c4c2f7e` and requires it identical |
| T-hsq-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install and no new dependency; tools come from the pinned `mise.toml` and the existing Gradle cache |
</threat_model>

<verification>
After both commits, from the checkout root:

- `S=$(git log --diff-filter=D --format=%H -1 -- docs/upstream/0019-remote-error-copies-cause-chain.md) && test -n "$S" && L=$(git show --name-only --format= $S) && test "$(printf '%s\n' "$L" | grep -c -x -E 'docs/upstream/(0003-remote-conflict-classification|0018-command-execution-exception-nullable-cause|0019-remote-error-copies-cause-chain)\.md|backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/(CommandOverloadedException|ConflictRetry)\.kt')" -ge 5`
  (the fold is one commit with all five paths) [HEAD=0 EXPECT>=5].
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck :command-service:detektMain --console=plain` passes on the
  final tree, and `git grep -n 'UPSTREAM: UP-0003'` lists four sites: two in `ConflictRetry.kt`, one in
  `CommandOverloadedException.kt`, one in `CommandServiceConfigurationEnhancer.kt`.
- No `gh` command other than read-only views or GET calls was run; the SUMMARY lists every call, or states none.
</verification>

<success_criteria>
- One upstream record (UP-0003) covers the remote conflict classification and the connector's cause-chain conversion,
  with the verified probe, and the cause-chain markers point at it.
- No tracked file outside `.planning` names the deleted record.
- UP-0003 states that the cause-chain findings wait for the maintainer's answer and that nothing is drafted.
- UP-0018 gates the fork and pull request on a maintainer answer and carries a question-framed, self-contained draft.
- All named checks pass; nothing is published.
</success_criteria>

<output>
Create `.planning/quick/261129-hsq-fold-up-0019-into-up-0003-and-gate-the-u/261129-hsq-SUMMARY.md` when done
</output>
