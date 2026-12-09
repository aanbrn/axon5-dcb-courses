---
phase: quick-261209-kz2
plan: 01
subsystem: upstream-records
tags: [upstream, docs, renovate, axon]
requires: []
provides:
  - UP-0026 moved to fixed-upstream (fix merged on main for 5.5.0, absent from 5.4.3)
  - UP-0021 records the 5.4.3 release, the Renovate path and the next steps
  - UP-0004 records the withdrawn CodeRabbit caveat request and the open maintainer review
affects: [docs/upstream]
key-files:
  modified:
    - docs/upstream/0026-retry-dispatcher-throw-never-completes.md
    - docs/upstream/0021-stacked-message-stream-lost-callback.md
    - docs/upstream/0004-tag-resolver-value-classes.md
decisions:
  - UP-0026 follows the UP-0018 precedent (fixed-upstream when the fix merges into main before a release); the template lifecycle line was not changed
metrics:
  tasks: 3
  commits: 3
  completed: "2026-12-09"
plan_head_before: 7f096ecbfffddc93db601cd1ea9a98544cadead7
plan_head_after: 598b7f2a1fd4a6b54fb2b7f1bc57d093537bd59d
actuals:
  tokens: 14000
  tasks: 3
  commits: 3
status: complete
---

# Phase quick-261209-kz2 Plan 01: Upstream records after the changes of 2026-12-08 Summary

Three upstream records now match the upstream state of 2026-12-08: UP-0026 is `fixed-upstream` (another contributor's
#5380 merged into `main` for 5.5.0, not in 5.4.3), UP-0021 records the 5.4.3 release with the Renovate cooldown ending
about 2026-12-15, and UP-0004 records CodeRabbit's withdrawn caveat request with #5387 still awaiting maintainer review.

## Commits

| Task | Commit  | Record  |
| ---- | ------- | ------- |
| 1    | 0e42dc1 | UP-0026 |
| 2    | 18fd641 | UP-0021 |
| 3    | 598b7f2 | UP-0004 |

## Live-verified facts against the plan

All values matched the plan's expectations, except the one flagged below.

| Fact | Plan | Live (2026-12-09) |
| ---- | ---- | ----------------- |
| #5380 state, merge | MERGED 2026-12-08T13:35:45Z, 723ad2c2fb, milestone Release 5.5.0, base main | same |
| #5380 authorship | another contributor, all commits | author and both commit authors differ from the repository author's account |
| #5380 diff | try/catch (Exception) with MessageStream.failed in RetryTask.run | same, plus Javadoc of Dispatcher; four files |
| #5379 | CLOSED/COMPLETED 2026-12-08T13:35:47Z, Release 5.5.0, one assignee | same; the author's account last commented 2026-12-07T12:13:56Z, nothing after |
| Release 5.4.3 | axon-5.4.3, 2026-12-08T13:55:54Z, notes list #5330, not 5379/5380/5322 | same |
| AsyncRetryScheduler.java at tag | fe22bc9995 (2026-03-05) | same |
| PR against axon-5.4.x for 5379 | none | none |
| Milestone Release 5.4.3 | closed 13:53:28Z, 0 open, 25 closed | same |
| Milestone Release 5.5.0 | open, due 2027-01-14 | open, due 2027-01-14 (59 open, 119 closed) |
| #5330 | 1ae0e4dc9d, axon-5.4.x, 2026-11-23T16:51:44Z, Release 5.4.3 | same |
| compare 1ae0e4dc9d...axon-5.4.3 | ahead, behind 0 | ahead, ahead_by 25, behind 0 |
| compare axon-5.4.2...axon-5.4.3 | ahead 61, behind 0 | same |
| Maven Central | release 5.4.3; lastUpdated 20261208134824, ...4830, ...151330 | same |
| Last-Modified of the BOM poms | 13:35:47 GMT, 15:10:27 GMT | same |
| Dependency Dashboard | renovate/axon under Pending Status Checks, updated 07:49:38Z | same, entry present (issue number 5, title "Dependency Dashboard") |
| renovate.json5 UP-0021 rule | allowedVersions excludes only 5.4.2 | `!/^5\.4\.2$/`; 5.4.3 does not match |
| #5387 | OPEN, not draft, REVIEW_REQUIRED, head 96d4593207 | same; all checks succeeded, two Dependabot jobs skipped |
| CodeRabbit reply 4842407917 | 14:37:41Z, review 6242722539, in reply to 4841494182 | same |
| Review threads | all three resolved | all three resolved, the two of the second review also outdated |
| #5328 | no comment after 2026-12-07T10:44:37Z, Release 5.5.0 | same |

Differences flagged:

1. **Review requests on #5387 (minor).** The plan expected a request to the team "Framework developers" plus three
   members. On 2026-12-09 the request list holds only the three members, no team; the event log shows requests and one
   removal of a review request at 10:44:20Z on 2026-12-08. UP-0004 states exactly that, without guessing which request
   was removed.
2. **Walkthrough comment 7514419646.** The plan said to add what changed only if the body states it. The body states
   only that it reviewed head 96d4593207, so only that is recorded.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Vale rejected "BOMs" and "datasource" in the new UP-0021 text**
- **Found during:** Task 2 gate
- **Fix:** reworded to "both BOM updates" and "data source", and rewrapped the paragraph to 120 columns.
- **Commit:** 18fd641

### Notes

- The plan's per-task `<automated>` verify scripts were not run as single scripts: the sandbox refuses compound
  commands that mix git with other constructs. Each of their assertions was run as a separate plain command instead
  (front matter, tokens, third-party login grep, added lines over 120 columns, trailer, owner/repo#N in messages,
  changed files outside `.planning`, live upstream state, `checkUpstreamRecords`, `spotlessCheck`, editorconfig-checker,
  reuse, typos, Vale). All passed.
- The commit trailer is the one the plan and the dispatch require, `Co-Authored-By: Claude Opus 5.5
  <noreply@anthropic.com>`, although the session runs on a different model; the attribution reminder of the session
  names another model.
- The template's lifecycle line says `fixed-upstream` means a released version contains the fix. UP-0026 is set to
  `fixed-upstream` on the precedent of UP-0018, as the plan decided, while the fix is on `main` only; the record says so
  in its Removal criteria. The template was not changed.
- The author's account is the assignee of #5379 and the repository author's GitHub login; no login of a third party
  appears in the records (grep gate 0).

## Authentication Gates

None.

## Known Stubs

None.

## Threat Flags

None. Every GitHub call was read-only (`gh pr view/diff/list`, `gh issue view/list`, `gh release view/list`, `gh api`
GET, one read-only GraphQL query) and the only other network calls were `curl` GET and HEAD requests to Maven Central.
Nothing was posted, edited or ticked, and `renovate.json5`, the catalog, code and ADRs are untouched.

## Self-Check: PASSED

- docs/upstream/0026-retry-dispatcher-throw-never-completes.md, 0021-stacked-message-stream-lost-callback.md and
  0004-tag-resolver-value-classes.md: found, changed.
- Commits 0e42dc1, 18fd641 and 598b7f2: reachable from HEAD.
- `git diff --name-only a4a12c8...HEAD` lists only the three records and `.planning/`.
