---
phase: quick-261224-k17
verified: 2026-12-24T08:35:54Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261224-k17-record-the-gsd-upstream-events-of-2026-1/261224-k17-PLAN.md"
  - ".planning/quick/261224-k17-record-the-gsd-upstream-events-of-2026-1/261224-k17-SUMMARY.md"
  - ".planning/todos/completed/2026-12-16-send-the-gsd-fix-pr-for-7107-map-codebase-claude-md-refresh.md"
  - ".planning/todos/completed/2026-12-16-send-the-gsd-fix-pr-for-7119-fenced-block-blank-lines.md"
  - ".planning/todos/pending/2026-12-24-check-the-gsd-records-whose-fixes-wait-for-a-gsd-release.md"
  - "docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md"
  - "docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md"
  - "docs/upstream/0028-gsd-markdown-write-changes-fenced-blocks.md"
  - "docs/upstream/0029-gsd-claude-md-special-output-target.md"
  - "docs/upstream/0031-gsd-plan-checker-tracer-task-type.md"
  - "docs/upstream/0033-gsd-commit-drops-file-deletion.md"
  - "docs/upstream/0034-gsd-claude-md-section-fingerprint.md"
covered_digest: "v4:sha256:87bf068352c34c143b1d8d7c645499ddcd6f19c9330ad9908129895c7c1c8ea0"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 9/9
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261224-k17: Verification Report

**Goal:** record the GSD upstream events of 2026-12-23 and 2026-12-24 in the upstream records and the work plan, close
the 7119 and 7107 todos, and hold the wait for a GSD release as a pending todo named by a Waits row.
**Verified:** 2026-12-24T08:35Z at `034826ab`
**Status:** passed
**Re-verification:** Yes, after commit `034826ab`; the previous report ran at `dc4a0aea` with no gaps

## Change since the previous verification

`034826ab` changes one bullet of `docs/upstream/0028-gsd-markdown-write-changes-fenced-blocks.md` (2 lines added, 2
removed; nothing else differs from `dc4a0aea`). The option name `preserveFencedMarkdownStructure` is now attributed to
the diff of open-gsd/gsd-core#7367, not to its body.

The change is accurate, read with GET requests:

- The body of #7367 says "The option that gave this protection only to the bracket roadmap writers is removed, because
  it now always applies." and does not name the option.
- The patches of `src/shell-command-projection.cts`, `src/phase.cts` and
  `tests/shell-command-projection-md-normalize.test.cjs` remove lines that name it, and add none.
- At merge commit `f9ddd2f69` neither of the two source files names it, so the sentence in UP-0034 that the option is
  gone also holds.

## Observable truths

The plan's three gates were run on HEAD from 08:27Z and passed. They read the upstream facts again with GET requests and
check the records, the work plan and the todos.

| #   | Truth                                                                     | Status   | Evidence |
| --- | ------------------------------------------------------------------------- | -------- | -------- |
| 1   | UP-0028 records #7367, its merge and the release wait                     | VERIFIED | Gate 1 passed: author, times, branches, size, merge commit, close of #7119, live compare status, state line, next step, section last, record stays `reported`, at most 1 line deleted from the base. The changed bullet: see above |
| 2   | UP-0034 and UG2 note that the shared write changed ahead of the fingerprint | VERIFIED | Gate 1 passed; the files did not change since `dc4a0aea` |
| 3   | UP-0027 and UP-0031 record #7379 and #7359                                | VERIFIED | Gate 2 passed; live at this run: both open, no review, no comment |
| 4   | UP-0029 records the merge of #7353; UP-0033 records #7369 and its merge   | VERIFIED | Gate 3 passed: merge times and commits, closes of #7129 and #7182, compare still `ahead` of the latest release |
| 5   | UP-0023 records the ruling of option (ii) and its consequences            | VERIFIED | Gate 3 passed: comment 7997856053 quoted and still the newest on the open #7038; the ADR-0030 and #7127 links present |
| 6   | The 7119 and 7107 todos are completed with an Outcome                     | VERIFIED | Gates 1 and 2: no original line lost, completion fields and Outcome present; gate 3: `init.todos` lists neither |
| 7   | Work plan: UG3 and UG5 done by the maintainer, UG2, UG4 and UG6 updated   | VERIFIED | Gates 1 to 3; the UG6 Waits row and its dependency on #7127 are unchanged |
| 8   | The release wait is held by a pending todo named by one Waits row         | VERIFIED | Gate 3: the todo names the six records and the condition; one Waits row has its title; `init.todos` lists it |
| 9   | Scope and gates: only the listed paths, nothing upstream or pushed, checks green | VERIFIED | `787aa36c..HEAD` holds the 13 paths plus PLAN and COVERAGE; the remote has no such branch; `checkUpstreamRecords` and `spotlessCheck` passed inside each gate; `mise x -- /bin/bash scripts/lint.sh` 18 of 18 passed |

**Score:** 9/9 truths verified (0 present, behavior-unverified)

## Artifacts and links

All artifacts of the plan exist, hold the required heading or line, and are substantive. The links from the work plan to
UP-0028, UP-0027 and the new todo, from UP-0023 to UP-0028 and UP-0022, from UP-0034 to UP-0028, and from the closed
todos to their records are present. The `link-anchors` lint step passed.

## Completeness of the events

A GitHub search for the issues and pull requests of `open-gsd/gsd-core` that involve the author and changed since
2026-12-23, run again at this verification, returns the same seven items: #7038, #7107, #7119, #7129, #7162, #7182 and
#7127. The first six are recorded by this task; #7127 has no event after the review of 2026-12-23 that UG1 already
schedules.

The six records of the release-check todo are the right set: UP-0025, whose merge commit `ab3c89e34` also reads `ahead`
of v1.25.0, and the five of this task. UP-0025 names that commit, so the todo's compare step works for it.

## Requirements coverage

| Requirement | Status    | Evidence |
| ----------- | --------- | -------- |
| UPS-01      | SATISFIED | Each of the seven records states the current state of its case and its next step |
| UPS-03      | SATISFIED | Only GET reads; the answer to the ruling is scheduled behind the author's approval (UG6, ADR-0030) |

## Advisory (new scope, unevidenced)

None.

## Observations (informational, no action required)

- The observation of the previous report on the option name in UP-0028 is resolved by `034826ab`.
- The bullets of the done units UG3, UG4 and UG5 still carry their old "Todo" and "Depends on" lines. The plan kept them.
- The Pending Todos of `STATE.md` are the orchestrator's to replace in Step 7; this is not a gap.
- #7379 and #7359 were still open at this run. A merge, a new GSD release or a new comment on #7038 before the branch
  ships would make the records stale.

## Human verification

None.

---

_Verifier: Claude (gsd-verifier)_
