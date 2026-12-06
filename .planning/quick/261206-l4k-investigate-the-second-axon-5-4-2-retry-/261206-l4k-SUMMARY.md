---
phase: quick-261206-l4k
plan: 01
subsystem: upstream
tags: [axon, retry, upstream-record, ADR-0013]
requires:
  - phase: quick-261205
    provides: UP-0021 and the ConflictRetryingCommandBus decorator whose debugging surfaced this defect
provides:
  - UP-0026, an open upstream record with search log, reproduction on four versions, root cause and an unpublished bug draft
  - One UPSTREAM: UP-0026 marker above ConflictRetryingCommandBus.attempt
  - Two-way links between UP-0021 and UP-0026
affects: [upstream-records, UP-0021 removal]
status: complete
actuals:
  tokens: 11100
  tasks: 3
  commits: 3
plan_head_before: cf868d65cbe0b9e16fbeee013dcdd99b3e10d17b
plan_head_after: 6ea0828cd3df90062911f14dcc50abcec5a0b2ec
key-files:
  created:
    - docs/upstream/0026-retry-dispatcher-throw-never-completes.md
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
    - docs/upstream/0021-stacked-message-stream-lost-callback.md
    - .planning/todos/pending/2026-12-05-investigate-the-second-axon-5-4-2-retry-defect-for-a-up-reco.md
key-decisions:
  - "The defect reproduced on 5.4.2, 5.4.1, 5.4.3-SNAPSHOT and 5.5.0-SNAPSHOT, so the defect branch ran, not the stop branch"
  - "One marker on attempt, not on the class; the UP-0021 markers are untouched (PD-2)"
  - "UP-0021 removal step 3 now waits for UP-0026 before deleting the decorator (PD-3, flagged for the author)"
requirements-completed: [UPS-01, UPS-02, UPS-03]
duration: 70min
completed: 2026-12-06
---

# Quick Task 261206-l4k: second Axon 5.4.2 retry defect recorded as UP-0026

**`AsyncRetryScheduler` never completes the result of a retry whose dispatcher throws; reproduced on four Axon versions,
recorded as `open` UP-0026 with one workaround marker and an unpublished bug-report draft. Nothing was done upstream.**

Branch taken: the defect branch (case 1 hung on 5.4.2), so Tasks 1 to 3 ran in full and the stop branch did not.

## Search (AD-1), 2026-12-06, before any drafting

Read-only calls only. No existing report or fix was found. The full log is in the Prior reports section of UP-0026.

- Issues and pull requests of every state (`gh search issues --include-prs`): `AsyncRetryScheduler` 0, `RetryTask` 0,
  `retry never completes` 0, `retry hang` 0, `retry dispatcher exception` 0, `retry exception swallowed` 0,
  `RetryingCommandBus hang` 0, `retry ScheduledFuture` 0, `retry never` 0, `scheduleRetry` 2, `RetryingCommandBus` 3,
  `DelayedMessageStream` 9, `retry scheduler` 7, `RetryPolicy` 7, `RetryScheduler` 15. Bodies read for #4652, #4662,
  #4123, #1692, #4411 and the files of #4863. None is about a throwing dispatcher.
- Discussions (GraphQL `search`, `DISCUSSION`): 0 for `AsyncRetryScheduler`, `RetryingCommandBus`, `retry hang`.
- Axoniq forum: 0 topics for `AsyncRetryScheduler`, 1 for `RetryingCommandBus` (the 5.2.0 release announcement), 50
  unrelated Axon 4 era topics for `retry scheduler`.
- Release notes of every 5.x release: retry is mentioned only for #4662 (5.2.0). Milestones "Release 5.4.3" (24 items)
  and "Release 5.5.0" (168 items): no retry item. The 5.4 release-notes page of the reference guide has no retry entry.
- Source: `AsyncRetryScheduler.java` and `RetryingCommandBus.java` have no relevant change on `axon-5.4.x` or `main`
  after 2026-03-05 and 2026-06-19. Open pull requests touching the retry packages: only #5305 (deprecates a constant).
  #5330 is contained in the `axon-5.4.x` head (`compare`: ahead 15, behind 0). The `run()` body is lines 117 to 146 on
  tag 5.4.2, tag 5.4.1 and both heads.

## Reproduction (AD-2), throwaway fixture, never committed

Scratch fixture: `/private/tmp/claude-501/s/393441276428/scratchpad/fx.AJRwu7` (Gradle build, one JUnit class, XML results
per version under `results/`). JDK: Temurin `openjdk version "25.0.5.1" 2026-11-17 LTS`; JUnit 6.1.3.

| Version | Case 1 (dispatcher throws) | Case 2 (control, failed stream) | Case 4 (`RetryingCommandBus`) |
| ------- | -------------------------- | ------------------------------- | ----------------------------- |
| 5.4.2 | hangs, 1 dispatch | completes after 3 dispatches | hangs after 2 delegate dispatches |
| 5.4.1 | hangs, 1 dispatch | completes after 3 dispatches | hangs after 2 delegate dispatches |
| 5.4.3-SNAPSHOT (`5.4.3-20261204.131655-16`, head of `axon-5.4.x` with #5330) | hangs | completes | hangs |
| 5.5.0-SNAPSHOT (`5.5.0-20261204.151205-63`, `main`) | hangs | completes | hangs |

Case 3 (success control) completed and case 5 (observation: a delegate that throws on the first dispatch makes
`RetryingCommandBus.dispatch` throw synchronously) held on every version. All four results are "reproduced", none "by
source". A separate check with a plain `ScheduledExecutorService` showed that a throwing task reaches neither the
uncaught-exception handler nor anything else: only `get()` on the discarded future throws it.

## Impact on this repository (PD-8)

None while `ConflictRetryingCommandBus` stands. The service registers no `RetryScheduler`. Below the project's retry
(order `Int.MIN_VALUE + 10`) sits only the local `SimpleCommandBus`, which reports handler failures as failed futures
(the unit of work catches `Throwable`). Whether the interceptor chain or the Axon Server connector bus can throw
synchronously was not determined (not read, nothing run in the service). The project runs 5.4.1, which is affected.

## Commits

| Task | Commit | What |
| ---- | ------ | ---- |
| 1 | `875068c` | UP-0026 record (everything but the draft) and the one `UPSTREAM: UP-0026` marker above `attempt` |
| 2 | `2b437c0` | Unpublished bug-report draft in the live `3_bug_report.md` headings; UP-0021 step 3 and removal criteria link UP-0026 |
| 3 | `6ea0828` | Findings in the pending todo |

## Verification

Qodana ran once after the last commit that changes code and records; the Kotlin change is a comment in Task 1.

- `mise x -- ./gradlew checkUpstreamRecords checkAdrs spotlessCheck :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers --console=plain`:
  BUILD SUCCESSFUL (1m 25s), on the content of `875068c` (the working tree was identical to the commit).
- `mise x -- ./gradlew checkUpstreamRecords checkAdrs spotlessCheck --console=plain`: BUILD SUCCESSFUL on the content of
  `2b437c0` and again on the content of `6ea0828` (after `spotlessApply`, which only re-aligned the table of the record).
- Structural gates of Tasks 1, 2 and 3 (scripts with the plan's checks, front matter, sections, per-version results,
  permalink, one marker directly above `attempt`, UP-0021 marker count 1, no Kotlin line over 120, every template heading
  of the live `3_bug_report.md`, footer last, no internal reference in the draft block, UP-0021 step 3 link, todo
  findings and width): all passed, 0 failures.
- `git status --porcelain --untracked-files=all` before each commit: exactly the planned paths, so no fixture file is
  in the checkout.
- CI Lint steps over the tracked tree on `6ea0828`: `actionlint` exit 0, `zizmor` no findings, `shellcheck` over
  tracked `*.sh` clean, `editorconfig-checker` exit 0, `reuse lint` compliant, `typos` clean, `vale` 0 errors, 0 warnings
  in 72 files, and the renormalisation check on a copy of the index showed no difference.
- Pre-commit hooks of each commit (format, gitleaks, reuse, typos, vale): passed.
- `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-agent-a5b9d" scripts/qodana.sh`: exit 0, "Analysis results: 0 problem detected",
  analysed the committed HEAD `6ea0828` (it printed "qodana: analysing the committed HEAD 6ea0828").

## Deviations from Plan

None in behaviour. Notes:

- The wording of the draft and the record had to avoid `JSpecify` (Vale spelling): reworded as "nullability
  annotations" (PD-10), no vocabulary change.
- The fixture class was compacted and re-run twice (final form: cases 1, 2, 4 for the draft; cases 1 to 5 for the
  record), so the record's table and the draft's output come from runs of the code that each shows. The first, longer
  class gave the same results on all four versions.
- `git add --renormalize` on the index copy lists uncommitted changes as differences, so that check was run on the
  committed tree.

## Decisions for the author

- PD-3 (flagged): UP-0021 removal step 3 and its removal criteria now say the retry decorator goes only when the new Axon
  release also meets the removal criteria of UP-0026. This keeps the project unexposed by default. The author may change
  it.
- Open questions in the draft: whether to report UP-0026 upstream at all, whether the line before the footer offers a fix
  pull request (it does not), and whether to mention case 5 (it does not). The independent fresh-agent review that
  ADR-0013 prescribes has not run; the orchestrator runs it next, before the author sees the draft.
- The todo stays pending until the author decides on reporting.

## Upstream actions

Nothing was published, commented, reacted to, labelled or opened upstream. Calls that ran: `gh search issues`,
`gh issue view`, `gh pr view`, `gh pr list`, `gh release list|view`, `gh api` GET (contents, commits, compare,
milestones, issues, trees, one `repos/.../pulls/5305/files`), `gh api graphql` with `query` documents (`search` of type
`DISCUSSION`), and `curl` GET (forum search, snapshot `maven-metadata.xml`, reference guide, JDK Javadoc). No `-f`, `-F`,
`--field`, `--input`, `-X` or `--method` on any REST call; the GraphQL queries passed the query document with `-f query=`
and contained no mutation.

## Known Stubs

None.

## Threat Flags

None.
## Self-Check: PASSED
