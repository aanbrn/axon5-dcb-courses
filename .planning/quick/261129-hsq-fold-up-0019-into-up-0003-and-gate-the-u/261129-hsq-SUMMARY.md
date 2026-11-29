---
phase: quick-261129-hsq
plan: 01
subsystem: upstream-records
tags: [upstream, adr-0013, axon, cause-chain]
requires: []
provides:
  - "UP-0003 as the single record for the remote conflict classification and the connector cause-chain conversion"
  - "UP-0018 pull request plan gated on a maintainer reply, question-framed issue draft"
affects: [docs/upstream, command-service retry markers]
key-files:
  created: []
  modified:
    - docs/upstream/0003-remote-conflict-classification.md
    - docs/upstream/0018-command-execution-exception-nullable-cause.md
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt
  deleted:
    - docs/upstream/0019-remote-error-copies-cause-chain.md
decisions:
  - "No marker merge: the two UP-0003 markers in ConflictRetry.kt sit on different declarations with different reasons, and the checker accepts several markers per record"
  - "Moved link labels carry a chain- prefix so no label is defined twice in UP-0003"
status: complete
commits: 2
plan_head_before: 7dd4ddec69b9d0d66ca99e6c8b66ee7dd855e5fb
plan_head_after: f36822b1f375d78d50038c71a3357624bc903c76
actuals:
  tokens: 14000
  tasks: 2
  commits: 2
metrics:
  completed: 2026-11-29
---

# Quick 261129-hsq: Fold UP-0019 into UP-0003 and gate the UP-0018 pull request Summary

The connector cause-chain findings and the verified 5.4.2 probe now live in a new UP-0003 section; UP-0019 and its
unpublished draft are gone, and the UP-0018 fork and pull request wait for a maintainer's answer.

## Tasks

| Task | Name | Commit |
|------|------|--------|
| 1 | Fold the cause-chain record into UP-0003 and re-point its markers, in one commit | `66cf1d1` |
| 2 | Gate the UP-0018 pull request on a maintainer reply and question-frame its issue draft | `f36822b` |

### Task 1

- New UP-0003 section `## The handler side: the connector sends the whole cause chain`: behaviour, impact (ADR-0024,
  T-03-10, OverloadIntegrationTest observation on Axon Server 2026.1.8), the probe code and output byte-identical to the
  deleted record (diffed against `c4c2f7e`), source analysis with `chain-`-prefixed link labels, workaround description.
- UP-0003 Workaround lists all four marker sites; Removal criteria and How to verify removal cover the two cause-chain
  markers separately from the two handling-side retry markers. Front matter and the published #811 text unchanged (diffed).
- `Status on 2026-11-29` under the Upstream issue draft: findings are raised in the planned Axon Framework issue, or on
  #811, only after the maintainer answers the question of 2026-11-28; nothing is drafted; the withdrawn unpublished
  draft and the searches to re-run are logged.
- Markers: `CommandOverloadedException.kt` (UP-0018 marker unchanged above it) and `ConflictRetry.kt`
  (`OverloadTranslatingRetryScheduler`) now name UP-0003 with a cause-chain reason. `git grep 'UPSTREAM: UP-0003'`
  lists four sites (two in `ConflictRetry.kt`, one in `CommandOverloadedException.kt`, one in
  `CommandServiceConfigurationEnhancer.kt`).
- UP-0018 Symptom now links UP-0003. UP-0019 deleted with `git rm`; no tracked file outside `.planning` names it.

Tracer gate: the automated verify was re-run end to end on the committed slice and passed before Task 2.

### Task 2

- UP-0018 gains `Gate (author decision of 2026-11-29):` (no fork, branch or pull request before a maintainer answers;
  non-null cause may be deliberate, came with the blanket `@NullMarked` of #4251); the clause allowing issue and pull
  request at once is gone; the seven plan steps apply only after the gate opens, and step 1 starts only after the answer
  asks for or accepts a pull request.
- Issue draft: title ends with a question mark; Expected behavior says the intent is unknown and uses "intended";
  Analysis gains the #4251 paragraph; Proposed fix opens with the question and offers either the seven `@Nullable`
  annotations or a Javadoc note, then the offer of a pull request. Self-contained, ASCII, footer last. Record stays
  `status: "open"`, `upstream: []`, `reported: null`.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Vale spelling error on `JSpecify` in the new Gate paragraph**
- **Found during:** Task 2 verify
- **Issue:** `Vale.Spelling` flagged the bare word `JSpecify` on line 100 of UP-0018.
- **Fix:** Wrapped it in backticks, as elsewhere in the record.
- **Files modified:** docs/upstream/0018-command-execution-exception-nullable-cause.md
- **Commit:** `f36822b` (fixed before the commit)

Otherwise the plan executed as written.

## Verification

- Task 1 and Task 2 automated verify scripts: all static gates, Vale (0 errors, 0 warnings), typos, editorconfig-checker.
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck :command-service:detektMain` passed on the Task 1 tree;
  `checkUpstreamRecords spotlessCheck` passed again on the final tree.
- Pre-commit hooks (format, gitleaks, reuse, typos, vale) passed on both commits.

## Publication

Nothing was published. No GitHub write of any kind; no `gh` call of any kind was made (the #4251 facts already in the
record were not re-confirmed).

## Known Stubs

None.

## Threat Flags

None.

## Self-Check: PASSED

- `66cf1d1` and `f36822b` are ancestors of HEAD; the worktree is clean.
- UP-0019 file absent; UP-0003 and UP-0018 present; four UP-0003 marker sites present.
