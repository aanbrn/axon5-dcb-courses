---
phase: quick-261226-ea0
verified: 2026-12-26T04:51:07Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/skills/merge-pull-request/SKILL.md"
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".github/workflows/governance.yml"
  - ".planning/quick/261226-ea0-never-cancel-a-governance-run-of-a-pull-/261226-ea0-PLAN.md"
  - ".planning/quick/261226-ea0-never-cancel-a-governance-run-of-a-pull-/261226-ea0-SUMMARY.md"
  - "governance/unmapped-skills.txt"
covered_digest: "v4:sha256:833775ea9d76436b1369da2f1ab16f8279eb4764461491e5509250e087064602"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 5/7
  gaps_closed:
    - "No governance run of a pull request is cancelled because another one started (shown on pull request #328)"
    - "The newest governance run of the head commit decides the merge, in both directions (shown on pull request #328)"
  gaps_remaining: []
  regressions: []
---

# Quick Task 261226-ea0: No Governance Run Cancels Another - Verification Report

**Task goal:** A pull request whose governance runs start at the same moment always ends with a `governance-success`
result that the `main` ruleset accepts, without a rerun by hand. `governance.yml` cancels no run of a pull request
because another one started, the newest run decides and a red newest run still blocks. `merge-pull-request` is true for
the new behaviour and repairs the old state. No other document, comment or test describes the old behaviour. The
behaviour on real runs is confirmed on this task's own pull request.

**Verified:** 2026-12-26T04:51:07Z, pull request #328 at head `ce0fd0ee`
**Status:** passed
**Re-verification:** Yes, after the confirmation on real runs

The behaviour on GitHub is now shown on real runs. The pull request has not merged yet.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | No governance run is cancelled by another one, running or waiting | VERIFIED | Six runs, 1433 to 1438: none `cancelled`, each at attempt 1. 1435 and 1436 ran at the same time (04:46:49-04:47:13 and 04:46:50-04:47:16, their policy jobs overlap) and both passed. The group is unique per run, so none can wait either |
| 2   | The newest run of the head commit decides, a red one blocks, an older one changes nothing | VERIFIED | Real runs, see below. Read now: `CLEAN` although the head carries the failed `governance-success` of 1433 and 1437 |
| 3   | `merge-pull-request` says which run counts, how to find and read it, when to rerun it, how to recognise and repair the old state | VERIFIED | As in the first pass; tree unchanged |
| 4   | No document names a governance rerun after the label as a routine step | VERIFIED | As in the first pass |
| 5   | The comment gives the reason, and no other document, comment or test describes the old behaviour | VERIFIED | As in the first pass |
| 6   | actionlint, both zizmor personas, `scripts/lint.sh` and `spotlessCheck` pass | VERIFIED | Run in the first pass at this tree (lint without the shell tests, which were reported 70 passed on `449803dc`, the same tree). `ci-success` of CI run 971 passed on this head |
| 7   | The SUMMARY hands over the confirmation on real runs | VERIFIED | Section "Confirmation on real runs", now filled in |

**Score:** 7/7 truths verified

### Confirmation on real runs

Read from GitHub with GET only. The `mergeStateStatus` values of the past cannot be read again: they are the
orchestrator's observation, and each fits the recorded times.

| Time (UTC) | Event | Run | Result (checked here) | Merge state (observed) |
| ---------- | ----- | --- | --------------------- | ---------------------- |
| 04:39:26   | Opened without the label | 1433 | failure | `BLOCKED`, after `ci-success` passed at 04:45:27 and before the label |
| 04:46:03   | `governance-approved` added | 1434 | success | `CLEAN` |
| 04:46:47   | `type:ci` and `area:ci` added | 1435, 1436 | both success, overlapping | `CLEAN` |
| 04:47:31   | Title without a type | 1437 | failure, over the green 1434 to 1436 | `BLOCKED` |
| 04:48:14   | Title restored | 1438 | success | `CLEAN` (read again here at 04:51) |

- The newest run judged the present labels: `PR_LABELS_JSON` of 1435, 1436 and 1438 lists all three.
- Run `number` and check suite id rise together over the six runs.
- One case was not produced here: an older run that ends after a newer one. It rests on the documented rule (latest
  check suite only) and on #326, checked in the first pass.

### Findings of the first pass

| # | State |
| - | ----- |
| W1 | Closed: `BLOCKED` read with `ci-success` green and before the label |
| W2 | Closed: run 1437 made the newest run red over older green ones |
| W3 | Closed: `CLEAN` required at each green step |
| I6 | Closed: the SUMMARY is final and the digest covers it |

I1 to I4 stay as they are. None is a gap: no must-have and no part of the goal fails on them. They remain "no" answers
to review questions of ADR-0029, listed here so that leaving them is a visible choice.

| # | Severity | Finding |
| - | -------- | ------- |
| I1 | INFO | `merge-pull-request` restates, partly with a citation, title consequences that ADR-0049 owns and `check-pr-title.sh` prints |
| I2 | INFO | "The newest run decides" and the story of #326 are in both the workflow comment and the skill (borderline) |
| I3 | INFO | `unmapped-skills.txt` line 1, "(docs/tooling.md, section Lint)", is a mere mention, and that page points back. Older than this task |
| I4 | INFO | The reason above `merge-pull-request` in `unmapped-skills.txt` restates the skill's approval rule. Older wording |
| I5 | INFO | Residual risk accepted as T-ea0-03: GitHub promises no order for events of one second. The burst showed full label lists, which is one sample |

The answers to the four review questions per artifact are unchanged: `governance.yml` and `update-dependencies` (changed
line) yes to all; `merge-pull-request` no on question 2; `unmapped-skills.txt` no on questions 2 and 3, older wording;
the `.claude/CLAUDE.md` row is generated from the skill description.

### Artifacts, links, requirements

`verify.artifacts` 3/3 and `verify.key-links` 3/3 passed in the first pass, and no tracked file changed since. AIDEV-06,
CICD-08 and GH-06 are satisfied. No debt markers, no probes declared, no tests added, because the behaviour belongs to
GitHub.

## Still open for the orchestrator

Not a verification item: step 5 of the plan. Committing and pushing the planning files gives the pull request a new
head, which gets its own governance and CI runs before auto-merge can act. The merge has not been observed.

## Decision Coverage

Not applicable: the task directory has no CONTEXT.md.

## Gaps Summary

No gaps and nothing left for a person to test.

---

_Verified: 2026-12-26T04:51:07Z_
_Verifier: Claude (gsd-verifier)_
