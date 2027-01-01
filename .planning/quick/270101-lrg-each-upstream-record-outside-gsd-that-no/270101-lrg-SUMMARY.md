---
phase: quick-270101-lrg
plan: 01
subsystem: docs
tags: [upstream-records, axon, detekt, codeql, mise]
requires: []
provides:
  - Nine upstream records brought to their state of 2027-01-01, with UP-0019 closed as workaround-removed
  - A pending todo that holds the decision on the EntityCreator Javadoc
affects: [UP-0014, UP-0018, UP-0021, UP-0026]
actuals:
  tokens: 5467
  tasks: 1
  commits: 1
plan_head_before: 9c9c8ccf42d95a7e6fd49f5f0a6da18d427f7afc
plan_head_after: 6db2caf90d31aa0d7b125ea98b2f46cf6de86f65
tech-stack:
  added: []
  patterns: []
key-files:
  created:
    - .planning/todos/pending/2027-01-01-decide-whether-the-entitycreator-javadoc-is-reported.md
  modified:
    - docs/upstream/0007-shared-testcontainer-latest-image.md
    - docs/upstream/0009-libzip-missing-provenance.md
    - docs/upstream/0010-codeql-kotlin-extractor.md
    - docs/upstream/0014-entity-creator-without-events.md
    - docs/upstream/0016-detekt-compiler-plugins.md
    - docs/upstream/0018-command-execution-exception-nullable-cause.md
    - docs/upstream/0019-mise-http-618-checksum-mismatch.md
    - docs/upstream/0021-stacked-message-stream-lost-callback.md
    - docs/upstream/0026-retry-dispatcher-throw-never-completes.md
key-decisions:
  - "Open, for the author: whether the wrong EntityCreator Javadoc is reported to AxonFramework, and how. The todo recommends a short comment on AxonFramework#5422 while it is in review."
requirements-completed: [UPS-01, UPS-03]
coverage:
  - id: D1
    description: "The nine records hold the text of the plan, and the record check accepts them"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "git apply -R --check lrg-records.diff"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkUpstreamRecords spotlessCheck --no-watch-fs --console=plain"
        status: pass
    human_judgment: false
  - id: D2
    description: "The five records that stay as they are have no diff"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "git diff --exit-code 1fd75301 -- the records UP-0003, UP-0005, UP-0008, UP-0015 and UP-0017"
        status: pass
    human_judgment: false
  - id: D3
    description: "The states and milestones that the records name are the ones upstream shows on the day of the commit"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "live check of the plan with gh api: five issues and the latest Axon Framework release"
        status: pass
    human_judgment: false
  - id: D4
    description: "The pending todo keeps the Javadoc finding, and the author decides whether it is reported"
    requirement: UPS-03
    verification: []
    human_judgment: true
    rationale: "The decision on a report to AxonFramework is the author's."
duration: 4min
completed: 2027-01-01
status: complete
---

# Quick task 270101-lrg: upstream records outside GSD Summary

**Nine upstream records say what their upstreams say on 2027-01-01, UP-0019 is closed, five records stay as they are,
and a new todo holds the open decision on the `EntityCreator` Javadoc.**

## Performance

- **Duration:** about 4 min, until the SUMMARY
- **Started:** 2027-01-01T09:36:56Z
- **Completed:** 2027-01-01T09:40:00Z
- **Tasks:** 1 of 1
- **Files changed in the commit:** 10

## The 14 records

| Record | Upstream on 2027-01-01, with its last event | Verdict |
| --- | --- | --- |
| UP-0003 | axoniq-framework#811 open, Release 5.8.0; our comment of 2026-11-30 | Unchanged. The classes it cites are the same in 5.4.2, 5.4.3 and 5.4.4; `RetryingCommandBus` differs in 5.5.0-RC1 and on `main`, which changes nothing in the record |
| UP-0005 | AxonFramework#3761 open, Release 5.7.0; last comment 2025-10-13, no pull request | Unchanged. `AnnotationBasedEntityIdResolver` is the same from 5.4.2 to 5.5.0-RC1 |
| UP-0007 | axoniq-framework#812 open; moved from Release 5.5.0 to 5.7.0 on 2026-12-31 | Corrected: the planned release |
| UP-0008 | gradle#15383 open, no milestone; last comment 2026-06-22 | Unchanged |
| UP-0009 | berry#7182 open; comment of 2026-12-28. 3.2.2 is still the newest `libzip`, and Renovate 45.51.1 still depends on it | Corrected: the root cause |
| UP-0010 | codeql#23167 (Kotlin 2.5.0) open; comment of 2026-12-23. Newest bundle 2.27.7 of 2026-12-14 | Corrected: a check against Kotlin 2.5.0. Stays `open` |
| UP-0014 | AxonFramework#5124 closed unmerged on 2026-12-17; #5422 open, Release 5.6.0, last event 2026-12-30 | Corrected: root cause, criteria, steps, link, search and draft. A todo takes the Javadoc |
| UP-0015 | Forum topic 6872; our answer of 2026-12-26 is the last post. 2026.2.0 is the newest Axon Server | Corrected after the verification: the catalog pins 2026.2.0, not the 2026.1.9 of the steps |
| UP-0016 | detekt#7531 open, 2.1.0 since 2026-12-24; its blocker #9676 closed on 2026-12-10 | Corrected: the plan of upstream, and why #9981 is not the fix |
| UP-0017 | detekt#5501 open; last event 2026-05-14. The record already has a run with the pinned 2.0.0-alpha.8 | Unchanged |
| UP-0018 | AxonFramework#5359 merged 2026-12-02; in 5.5.0-RC1, not in 5.4.4 | Corrected: the first release with the fix |
| UP-0019 | mise#16283 in 2026.12.0; 2026.12.17 is pinned | Closed |
| UP-0021 | AxonFramework#5330 in 5.4.3, which is pinned. The decorator waits for the fix of UP-0026 | Corrected: it said that this fix is on `main` only, and now points to UP-0026 |
| UP-0026 | AxonFramework#5380 merged 2026-12-08; in 5.5.0-RC1, not in 5.4.4 | Corrected: the first release with the fix |

No maintainer and no user asks us anything in these threads that we have not answered. No workaround of the 14 could go
now.

The table and the sentence on answers and workarounds come from the plan, whose planner read the sources. The executor
read again only what the live check covers (five issue states with their milestones, and the latest final Axon Framework
release) and `min_version` in `mise.toml`.

## Open decision

Whether the `EntityCreator` Javadoc is reported to AxonFramework, and how. The Javadoc says that a creator without a
payload always initializes the entity, which is wrong since Axon Framework 5.3.0. The author decides. The todo
`.planning/todos/pending/2027-01-01-decide-whether-the-entitycreator-javadoc-is-reported.md` recommends a short comment
on AxonFramework#5422 while it is in review, and a documentation issue once #5422 is merged or closed.

## Task Commits

1. **Task 1: Bring the nine records to 2027-01-01 and add the todo** - `6db2caf9` (docs)

This SUMMARY is not committed; the orchestrator commits the planning documents.

## Decisions Made

None beyond the plan.

## Deviations from Plan

1. The SUMMARY is not committed, although the plan asks for a commit of its own. The dispatch prompt asks for one commit,
   and the quick workflow leaves the planning documents to the orchestrator.
2. `scripts/lint.sh shell-tests-and-isolation` was not run, as the dispatch prompt says, because no script changes. The
   plan's statement that every step of the lint passes therefore holds for the 19 steps that ran, not for that one.
3. The Gradle calls carry `--no-watch-fs`, as the dispatch prompt says.
4. No plan ledger and no `gsd-spawn-toplevel` sentinel were written into the shared `.git`. `plan_head_before` is the
   base of the worktree branch check, and the worktree root was checked before the commit.

No auto-fixes under the deviation rules.

## Issues Encountered

None. The lint output holds warnings of two kinds that this change does not cause: 5 Vale warnings (0 errors) in
`docs/adr/0030`, `docs/adr/0050` and `docs/agent-skills-survey.md`, and "RE2 not usable" from the Renovate validator.

## Review questions of ADR-0029

Asked about the ten changed files before the commit: no finding. No program code changed, so question 5 needs no lines
on classes, fields or helpers.

## Verification

Commit `6db2caf9` holds exactly the staged content on which the first runs ran (`git status --short` was empty after
the commit).

| Command | Result | Ran on |
| --- | --- | --- |
| first verify line of the plan (`sed` of the patch into the scratch file) | exit 0 | base `9c9c8ccf` |
| `git apply --index lrg-records.diff` | applied | base `9c9c8ccf` |
| live check of the plan (`gh api`) | exit 0 | before the commit, and again on `6db2caf9` |
| `git apply -R --check lrg-records.diff` | exit 0 | staged tree, and again on `6db2caf9` |
| `git diff --exit-code 1fd75301 --` the five unchanged records | exit 0 | staged tree, and again on `6db2caf9` |
| `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --no-watch-fs --console=plain` | `BUILD SUCCESSFUL` | staged tree, and again on `6db2caf9` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles` | 6 passed, all selected steps passed | staged tree |
| pre-commit hook (lefthook) | 5 passed, 3 skipped for no matching files | `6db2caf9` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 passed, 0 failed, all selected steps passed | `6db2caf9` |
| `git diff --name-status 1fd75301 HEAD` | nine records `M`, the todo `A`, the PLAN `A` | `6db2caf9` |
| `scripts/lint.sh shell-tests-and-isolation` | not run | none |

Qodana is not needed, because no code changes.

## After the verification

Two commits after `6db2caf9` correct what the reviews of the result found. So ten records change in the end, four of the
five named above have no diff, and the plan's check of the five unchanged records no longer holds for UP-0015.

- UP-0018 and UP-0026 no longer call the wait for the final 5.5.0 the author's decision. It was our recommendation, which
  the author accepted on 2026-12-25.
- UP-0015: the steps said that the catalog pins Axon Server 2026.1.9. It pins 2026.2.0 since 2026-12-29.
- UP-0010: the new paragraph stands after the sources of the older check.
- The work plan names 5.5.0-RC1, and the todo on the workarounds of UP-0018, UP-0021 and UP-0026 no longer calls the
  status `fixed-upstream` wrong while the catalog pins an older release.

UP-0002, UP-0020, UP-0032 and UP-0039, which the verifier also found behind the releases of 2026-12-30 and 2026-12-31,
belong to quick task 270101-mvx.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

For the orchestrator, from the plan: add the row of this task and the new todo to `.planning/STATE.md`, and put the
decision of that todo to the author while #5422 is still in review.

## Self-Check: PASSED

- The todo and the nine records are in commit `6db2caf9`, which is an ancestor of `HEAD`.
