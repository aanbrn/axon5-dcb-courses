---
phase: quick-261206-mwp
plan: 01
subsystem: docs
tags: [upstream, axon, retry, review, up-0026]
requires:
  - phase: quick-261206-l4k
    provides: the UP-0026 record, its draft and the pending todo
provides:
  - UP-0026 with the revised issue draft (review items S1 to S3, N1 to N4, O1, O2 applied)
  - the record's analysis updated (N3 to N6, S1 facts, fix options, catch-type precedents, Prior reports, status)
  - the pending todo with the review and the author decisions of 2026-12-06
affects: [UP-0026 publication, UP-0021 removal step 3]
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified:
    - docs/upstream/0026-retry-dispatcher-throw-never-completes.md
    - .planning/todos/pending/2026-12-05-investigate-the-second-axon-5-4-2-retry-defect-for-a-up-reco.md
key-decisions:
  - "The issue will be published (author, 2026-12-06); the draft ends with the fix-PR line before the footer"
  - "The record says: drafted, revised after one independent fresh-agent review, author decided to report, not yet published"
requirements-completed: [UPS-01, UPS-03]
duration: 40min
completed: 2026-12-06
status: complete
commits: 3
plan_head_before: 0166d36b881bc340c2647b987111436c6352d160
plan_head_after: d9319ac3a960e04e7e129c048bbb89811a5ab30d
actuals:
  tokens: 14000
  tasks: 3
  commits: 3
---

# Phase quick-261206-mwp Plan 01: Apply the independent review to the UP-0026 issue draft Summary

**The UP-0026 draft now answers "a dispatcher should not throw" with the `CommandBus.dispatch` contract, the dispatch
interceptor chain and #4697, carries a verified fix, and ends with the fix-PR offer; the record and the pending todo
match. Nothing was published, commented on or opened upstream, and no scratch code is committed.**

## Commits

| Task | Commit    | Message                                                                       |
| ---- | --------- | ----------------------------------------------------------------------------- |
| 1    | `87595da` | docs(upstream): apply the independent review to the UP-0026 issue draft       |
| 2    | `b71c480` | docs(upstream): bring the UP-0026 analysis and status up to date with the review |
| 3    | `d9319ac` | docs: record the UP-0026 review and the decision to report in the todo        |

`commits: 3` is measured with `git rev-list --count 0166d36..HEAD`.

## Evidence log (all read-only, 2026-12-06)

Sources, on tag `axon-5.4.2` (read with `gh api repos/AxonIQ/AxonFramework/contents/<path>?ref=<ref>`):

- `CommandBus.java` L55-L56: `@throws NoHandlerForCommandException when no ... command handler is registered ...`.
- `DefaultMessageDispatchInterceptorChain.java` L101 `apply`, L107-L108 `catch (RuntimeException e) { return MessageStream.failed(e); }`, block ends L110.
- `FutureUtils.java` L142 `runFailing`, L145 `catch (Exception e)`, ends L148.
- `UnitOfWork.java` L165-L169 `executeWithResult` wraps the action in `safe`; L171-L182 Javadoc of `safe`; L183-L199
  `safe` with `catch (Throwable t)` at L191 that logs an `Error`.
- `RetryingCommandBus.java` L85-L86 `dispatchToDelegate(...).exceptionallyCompose(...)`, L89-L93 `dispatchToDelegate`
  calls `delegate.dispatch` unguarded, L103-L105 `redispatch`.
- `AsyncRetryScheduler.java` L117-L146 `run`, L138-L140 `executor.schedule(newTask, ...)`.
- `CommandBus`, `DefaultMessageDispatchInterceptorChain`, `FutureUtils` and `UnitOfWork` have one blob SHA each on
  `axon-5.4.2`, the `axon-5.4.x` head and `main` (same code, same line numbers).
- Blob SHAs of the retry files, identical on `axon-5.4.2`, `axon-5.4.1`, `93f5304...`, `a43b1e8...` and the live heads:
  `AsyncRetryScheduler.java` `8656a981...`, `RetryScheduler.java` `249f8f0b...`, `RetryingCommandBus.java` `fd36de9f...`.
  Branch heads unchanged: `axon-5.4.x` `93f5304a5f45e5640c94c19a0dbf80e09e70cb66`, `main`
  `a43b1e85c1fc4683f4e9bf6423160c5e3d231847`.
- `gh pr view 4697`: "Surface `Errors` from `UnitOfWork` actions instead of hanging silently", `MERGED` 2026-07-01T10:06:30Z
  into `main`, milestone "Release 5.2.0", files `UnitOfWork.java` and `UnitOfWorkTest.java` only. `gh pr diff 4697`
  shows `catch (Exception e)` changed to `catch (Throwable t)` with the `Error` logging.
- Live `3_bug_report.md` headings: Basic information, Steps to reproduce, Expected behaviour, Actual behaviour (unchanged).

Behaviour, copies of the reviewer's scratch projects in a fresh directory outside the checkout, 5.4.2 only, sources read
before running (no process, file or network access beyond the test):

1. `rv-fx3`: `3 tests completed, 2 failed`; the FAILED, STANDARD_OUT and PASSED lines are the ones now pasted in the
   draft. The draft's Java block is byte-identical to the copy's test class.
2. `rv-fx5`: case 1 fails (`dispatches: 1`), case 4 fails (`dispatches: 2`), case 5 prints
   `CASE 5 dispatch threw synchronously: dispatch 1 threw`, controls pass.
3. `rv-fix` (scheduler catches `Exception`): case 1 completes exceptionally with `dispatch threw (dispatches: 3)`,
   case 4 with `dispatch 4 threw (dispatches: 4)`, controls unchanged, `case6ThrowThenSuccess` completes after 2
   dispatches, case 5 still throws synchronously.
4. `rv-alt` (bus wraps with `FutureUtils.runFailing`): case 4 completes exceptionally with `dispatch 4 threw`
   (4 dispatches), case 5 returns a future, case 1 still fails, `case7FailedStreamThenThrowUnpatchedScheduler` fails
   with `dispatches: 2`.
5. `Silent.java` on Temurin 25.0.5.1: no handler line, `isDone=true`, `get threw java.lang.IllegalStateException: boom`.

All five agree with every claim written, so no item was skipped.

Prior reports queries, `gh search issues --include-prs --limit 100` (every state) and GraphQL `search` of type
`DISCUSSION`: `never completes` 11, `exception swallowed` 3, `retry dispatcher throws` 0, `retry hangs` 0,
`dispatch throws synchronously` 0, `CommandBus dispatch throws` 0, `finalResult` 0, discussions `RetryScheduler` 0.
The `files` of #4173, #4396, #5318 and #5322 list no retry file. No report or fix of this defect.

## What changed

- Draft (commit 1): O1 title, N1 verbatim Gradle output, N2 sentence, N3 JDK qualifier, N4 later attempts, S1 contract
  paragraph, S3 observation paragraph, fix paragraph (scheduler fix with the O2 catch-type clause, S1 addition, verified
  sentence, S2 `dispatchToDelegate` alternative, Javadoc sentence), fix-PR line before the footer.
- Record (commit 2): Symptom and Root cause carry N3 to N6, the S1 facts with new permalinks (`CommandBus`,
  `DefaultMessageDispatchInterceptorChain`, `FutureUtils`, `UnitOfWork` L171-L182), `UnitOfWork` link L165-L199, a fix
  options paragraph with the catch-type table, Prior reports gets the added queries and #4697 as related, the preamble
  has the new status and the author decisions instead of the open questions.
- Todo (commit 3): review, author decisions and the new closing line; front matter, Problem and Solution byte-identical.

## Gates (final HEAD `d9319ac`)

- `mise x -- ./gradlew checkUpstreamRecords checkAdrs spotlessCheck --console=plain`: BUILD SUCCESSFUL.
- Draft gate (Task 1), record gate (Task 2), todo gate (Task 3): each prints `0`. Draft block unchanged by Task 2.
- CI Lint steps on the tracked tree (actionlint, zizmor, shellcheck, editorconfig-checker, REUSE, typos, Vale over 72
  Markdown files) pass; the renormalisation check on a copy of the index reports no difference.
- `git diff --name-only 384d321..HEAD` lists only the record, the todo and the planning files of this quick task, so no
  module check, architecture suite, coverage rule or Qodana run is due (AD-6).
- Pre-commit hooks (format, gitleaks, reuse, typos, vale) passed on all three commits.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Prettier realigned the new table** - found during Task 2. `spotlessPrettierCheck` failed on the
catch-type table; `spotlessApply` realigned it (PD-11 allows this). Only the record changed.

**2. [Rule 3 - Blocking] Vale flagged "JDK's" (three places) and one prose line was 121 columns** - fixed by rewording
("the `ScheduledThreadPoolExecutor` of the JDK", "the executors of the JDK") and rewrapping, with no vocabulary or
configuration change (PD-11).

**3. [Rule 3 - Blocking] The sandbox refuses compound git commands** - the long verify one-liners and `gh` helper loops
were run as script files in the session scratchpad instead (verbatim command bodies); nothing from them is committed.

### Planner decisions, flagged for the author

- PD-2: the S1 addition ("This is the same conversion ...") sits right after the sentence that proposes the conversion,
  not at the very end of the fix paragraph, so "This" refers to the conversion.
- PD-3: the S3 paragraph is the review's first sentence only (`Related observation: ...`); the second sentence is not
  added.
- PD-4: the sentence "A patched copy of `AsyncRetryScheduler` that catches `Exception` there passes all three tests
  (the first now completes exceptionally after three dispatches), and a dispatcher that throws once and then succeeds
  completes normally" replaces the untried-fix clause. It was written only after the `rv-fix` re-run showed exactly
  that. Note that the re-run used the reviewer's 6-case class, not the draft's 3-test class: the draft tests 1 and 3
  correspond to cases 1 and 4 and test 2 to case 2, all with the patched scheduler.
- Extra, unplanned wording: the record's Root cause says a throw of `executor.schedule` itself is a different matter and
  not examined, to settle the ambiguity of "a throw there" that review item N4 raised. The author may drop the sentence.
- The draft's lead-in for the output block says the SLF4J notice is left out as well as the stack traces, because the
  verbatim block starts at the first test line, as the review's N1 block does.
- The Prior reports paragraph names #4173, #4396, #5318 and #5322 as hits whose `files` were checked (their titles do not
  settle relevance); this is an addition to the plan's text.

## Auth gates

None. `gh` was already authenticated; every call was a read.

## Known Stubs

None.

## Threat Flags

None. No new endpoint, auth path, file access or schema surface. Every upstream call was a read-only `gh search`,
`gh pr view|diff` or `gh api` GET (including a GraphQL `search` query). Nothing was published, commented on, reacted to,
labelled or opened upstream, and no scratch code or path is in any commit.

## Self-Check: PASSED

- Files: the record, the todo and this SUMMARY exist in the worktree.
- Commits `87595da`, `b71c480` and `d9319ac` are ancestors of HEAD.
