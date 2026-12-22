---
phase: quick-261222-nt3
plan: 01
subsystem: testing
tags: [gradle, testkit, file-system-watching, functional-tests, flaky-tests, build-logic]
requires: []
provides:
  - every GradleFixture build of :build-logic runs with --no-watch-fs, guarded by one functional test
  - a ledger and a probe source that record an unreproduced file-watching hypothesis
affects: [build-logic functional tests, Known Bugs map entries]
key-files:
  created:
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureFileWatchingFunctionalTest.kt
    - .planning/quick/261222-nt3-generatedfilecheckfunctionaltest-and-ask/261222-nt3-LEDGER.txt
    - .planning/quick/261222-nt3-generatedfilecheckfunctionaltest-and-ask/261222-nt3-probe.kt.txt
    - .planning/todos/completed/2026-12-15-fix-the-flaky-generatedfilecheck-and-askrulescheckhooks-func.md
  modified:
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
    - .planning/codebase/CONCERNS.md
key-decisions:
  - "H1 (a change missed by file-system watching) was not reproduced; verdict H1 unconfirmed"
  - "Author, 2026-12-22: ship --no-watch-fs in GradleFixture as an unproven mitigation and close the todo"
  - "Author, 2026-12-22: keep the flag after the timing comparison and close the todo"
  - "No upstream record: no Gradle defect was shown"
requirements-completed: [CICD-01, INFRA-12, UPS-01]
actuals:
  tokens: 6840
  tasks: 3
  commits: 5
commits: 5
plan_head_before: aa7848221cd88bf33e01701dd33b9bb901d0ab76
plan_head_after: 4aeb28ca20a8523f770d53cd0b1aa9e9101d5984
duration: 4h 45min wall clock, including two checkpoint waits
completed: 2026-12-22
status: complete
---

# Quick task 261222-nt3 Plan 01: the flaky GeneratedFileCheck and AskRulesCheckHooks functional tests

The three recorded failures were not reproduced; on the author's decision every TestKit fixture build of `:build-logic`
now runs with `--no-watch-fs` as an unproven mitigation, and a functional test fails when a fixture build watches the
file system. The post-fix runs show no regression only, not that a cause was removed.

## Performance

- Started: 2026-12-22T09:33Z; completed: 2026-12-22T14:19Z
- Tasks: 3 of 3; files changed: 6 (196 insertions, 5 deletions)

## Task commits

| Commit     | Subject                                                                               |
| ---------- | ------------------------------------------------------------------------------------- |
| `b9c24d67` | docs(quick-261222-nt3): keep the evidence of the stopped investigation (checkpoint 1) |
| `1758991c` | fix(quick-261222-nt3): run TestKit fixture builds without file-system watching        |
| `e674635e` | docs(quick-261222-nt3): record the file-watching verdict and the Known Bugs checks    |
| `4c9b2ae1` | chore(quick-261222-nt3): complete the flaky functional tests todo                     |
| `4aeb28ca` | docs(quick-261222-nt3): identify the fixture daemon in the out-of-memory entry        |

SUMMARY, STATE.md and PLAN are not committed. Nothing was pushed.

## Decisions of the plan and their outcome

| Decision                | Outcome                                                                                                  |
| ----------------------- | -------------------------------------------------------------------------------------------------------- |
| D-01 leading hypothesis | Not reproduced.                                                                                          |
| D-02 probe with control | Ran in every pre and post run; 0 stale in both arms. Removed from the source set; text copy kept.        |
| D-03 runs and ledger    | 3 pre-fix and 6 post-fix four-lane runs (9 of at most 10); ledger kept.                                  |
| D-04 fix and guard      | `--no-watch-fs` in `GradleFixture.fixedArguments`, KDoc states the reason, guard test added.             |
| D-05 upstream record    | `upstream: no record: H1 unconfirmed`.                                                                   |
| D-06 Known Bugs first   | Checked before any run; neither entry explains the failures.                                             |
| D-07 rules and wording  | Checkpoint "H1 unconfirmed" returned and answered; "no regression only" wording used.                    |
| D-08 process            | One commit per task plus the evidence commit and one extra docs commit; no stash, push or STATE.md edit. |

The two studied test classes are unchanged. Nothing was disabled, retried, relaxed or suppressed.

## Verdict and cause of each failure

Verdict: `H1 unconfirmed, mitigation approved on 2026-12-22`; `todo: close`.

| Failure | Cause          | What was run                                                                                  |
| ------- | -------------- | --------------------------------------------------------------------------------------------- |
| 03-01   | not reproduced | A line appended to `compose/versions.env` between two builds; the class passed in all 9 runs. |
| 03-15   | not reproduced | `settings.json` and `governed-paths.txt` rewritten between two builds; passed in all 9 runs.  |
| 03-22   | not reproduced | A hook script deleted between two builds; passed in all 9 runs.                               |

Evidence before the fix: the probe saw 0 stale verdicts in 120 watched rebuilds and in as many control rebuilds without
watching. The TestKit daemon logs show that the daemons did watch the fixture directories (121 of 124 "Received ... since
last build" lines watch 1 or 2 locations with at least 16 events, 3 watch 0), so the absence of stale verdicts is not
because nothing was watched. The logs do not tie a line to the first or second build of an iteration.

Windows (probe arm W iterations plus the runs of the three D-01 tests): pre 129, stale 0; post 258, stale 0. After the
fix the probe's watched count is 0 of 40 in both arms, as intended.

## Ledger (every four-lane run)

Durations are indicative only (D-03): other lanes loaded the machine and every run carried the probe.

| Run    | Load before (1, 5, 15 min) | Load after          | BUILD                 | Tests, failures | Failure classes                                  |
| ------ | -------------------------- | ------------------- | --------------------- | --------------- | ------------------------------------------------ |
| pre-1  | 9.44 9.73 7.53             | 15.74 15.90 11.26   | successful, 4m 3s     | 325, 0          | none                                             |
| pre-2  | 13.30 15.32 11.16          | 10.92 14.36 11.71   | successful, 3m 8s     | 325, 0          | none                                             |
| pre-3  | 10.12 14.14 11.64          | 9.35 12.01 11.22    | successful, 3m 7s     | 325, 0          | none                                             |
| post-1 | 13.28 31.59 21.27          | 46.56 33.03 23.89   | **failed**, 3m 51s    | 326, 1          | `TestSuitesFunctionalTest` (Metaspace, below)    |
| post-2 | 13.85 25.75 22.00          | 15.62 27.73 24.57   | successful, 4m 8s     | 326, 0          | none                                             |
| post-3 | 13.84 26.95 24.33          | 33.78 27.27 24.75   | successful, 3m 59s    | 326, 0          | none                                             |
| post-4 | 13.73 22.55 23.19          | 34.88 32.70 27.61   | successful, 4m 29s    | 326, 0          | none                                             |
| post-5 | 13.75 26.28 25.63          | 13.19 20.07 23.15   | successful, 3m 20s    | 326, 0          | none                                             |
| post-6 | 5.48 15.98 21.31           | 7.85 12.73 18.75    | successful, 3m 35s    | 326, 0          | none                                             |

`GeneratedFileCheckFunctionalTest` (5 tests) and `AskRulesCheckHooksFunctionalTest` (16 tests) passed in all nine runs,
the guard test in all six post runs, and the probe never saw a stale verdict.

### The post-1 failure

`java.lang.OutOfMemoryError: Metaspace` in TestKit fixture daemon pid 11159 (`-XX:MaxMetaspaceSize=384m -Xmx512m`,
started during post-1, about 70 finished builds), in `TestSuitesFunctionalTest > a test in every suite can call a
testFixtures class and check passes()` of lane 2, a class outside the study. No cause is established and no link to
`--no-watch-fs` is shown. The heap dump (264 MB) was
written to the executor worktree; before that worktree was removed, the orchestrator moved the evidence directory to
the git-ignored `build-logic/build/tmp/nt3-evidence/` of the main checkout (`java_pid11159.hprof`). post-6 was added so that five counted runs (post-2 to
post-6) exist even without post-1. The Known Bugs entry on the lane-2 out-of-memory error now records this.

## Timing before and after

Seconds. Suite time is the sum of the XML suite times per lane without the probe and the guard test.

| Run    | 5-min load before | BUILD | Lane 1 | Lane 2 | Lane 3 | Lane 4 | Sum |
| ------ | ----------------- | ----- | ------ | ------ | ------ | ------ | --- |
| pre-1  | 9.7               | 243   | 242    | 223    | 146    | 100    | 711 |
| pre-2  | 15.3              | 188   | 115    | 186    | 119    | 60     | 480 |
| pre-3  | 14.1              | 187   | 137    | 185    | 117    | 54     | 494 |
| post-1 | 31.6              | 231   | 155    | 229    | 104    | 64     | 552 |
| post-2 | 25.8              | 248   | 188    | 247    | 177    | 103    | 716 |
| post-3 | 27.0              | 239   | 149    | 237    | 140    | 59     | 585 |
| post-4 | 22.6              | 269   | 188    | 267    | 170    | 75     | 701 |
| post-5 | 26.3              | 200   | 149    | 199    | 128    | 53     | 530 |
| post-6 | 16.0              | 215   | 136    | 213    | 117    | 62     | 529 |

| Median                  | pre-1..3 | post-2..6 | Change |
| ----------------------- | -------- | --------- | ------ |
| BUILD                   | 188      | 239       | +27%   |
| Suite sum of four lanes | 494      | 585       | +18%   |
| Lane 1                  | 137      | 149       | +9%    |
| Lane 2 (longest)        | 186      | 237       | +27%   |
| Lane 3                  | 119      | 140       | +18%   |
| Lane 4                  | 60       | 62        | +3%    |

The raw difference is over the 10% limit, but the two series did not run under comparable load. post-6, the least loaded
post run, is still +14% BUILD and +7% suite sum over the pre-fix median.

### Alternating lane-2 test

`functionalTestLane2` alone, the same tree, with and without the flag in turns, 102 tests and 0 failures each time.

| Run  | Arm     | 1, 5, 15-min load before | BUILD  | Suite seconds |
| ---- | ------- | ------------------------ | ------ | ------------- |
| ab-1 | with    | 7.85 12.73 18.75         | 2m 3s  | 121.0         |
| ab-2 | without | 10.00 11.88 17.55        | 2m 14s | 129.7         |
| ab-3 | without | 11.14 11.37 16.46        | 2m 18s | 137.5         |
| ab-4 | with    | 13.02 12.28 15.96        | 2m 5s  | 123.8         |
| ab-5 | with    | 12.47 12.04 15.31        | 2m 9s  | 127.8         |
| ab-6 | without | 11.32 11.77 14.73        | 2m 17s | 135.8         |

Median with the flag 123.8 s, without 135.8 s: the flag did not slow this lane (about 9% faster in this small sample).
The timing on the Linux CI runner was not measured.

## Guard test

- Red on the unfixed fixture: exit 1, on the assertion (the output says `enabled if available`).
- Green after the fix: exit 0.

It asserts the Gradle sentence `Watching the file system is configured to be disabled`, so a reworded Gradle message
fails it; the class KDoc says so.

## Known Bugs results

- Lane-2 out-of-memory: not the cause of 03-01, 03-15 or 03-22 (each returned a full build result). Entry updated with
  the check and the post-1 occurrence, without a claimed cause.
- CI TestKit hang: not the cause; none of the nine runs hung.
- The entry of the two flaky classes is kept, with the not-reproduced result and the mitigation.

## Gates on the final HEAD `4aeb28ca`

| Gate                                                    | Result                                                                                                     |
| ------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| `mise x -- ./gradlew :build-logic:check`                | exit 0; 24 tasks: 2 executed, 5 from cache, 17 up-to-date (the four functional lanes came from the cache)  |
| `mise x -- ./gradlew build`                             | exit 0; 311 tasks: 25 executed, 286 up-to-date                                                             |
| `scripts/qodana.sh` with the own `QODANA_WORK_DIR`      | exit 0; committed HEAD `4aeb28ca`, 0 problems, no baseline                                                 |
| `mise x -- scripts/lint.sh`                             | exit 0; 17 steps, 17 passed, 0 failed, 0 skipped, 0 partial                                                |

The cached lane results belong to the same build inputs: the commits after the fix change only `.planning/` files.
Earlier gates: Task 1 `:build-logic:check` with both architecture suites and `spotlessCheck` (3m 27s) and a full build
(1m 58s) before `1758991c`; `checkUpstreamRecords`, `spotlessCheck`, six lint steps and the Task 2 verify block before
`e674635e`.

## Upstream record

None: D-05 expects a record only for a shown Gradle defect, and none was shown.

**Question for the author:** should an upstream report of the Gradle case be prepared anyway (the Gradle documentation
asks for file-watching problems on the Gradle community Slack), under ADR-0030? With no reproduction, the
recommendation is no.

## Planner contributions

- API coverage detector: `detected: false`; `COVERAGE.md` stays as the reasoned declaration.
- Assumption-delta checkpoint: skipped (`phase_unresolved`).
- Schema push gate: skipped, no ORM schema file in scope.
- Security (ASVS level 1): no high threat left unmitigated; no new security surface.

## Deviations from plan

1. The probe was made stricter: a failing second build must also report the stale message.
2. Functional tests were compiled once before pre-1 as a safeguard.
3. TestKit daemon logs were read after pre-3 (read-only) and extra `note` and `time-*` lines went into the ledger.
4. Post runs waited for a 1-minute load of at most 14, and post-6 was added after the post-1 failure.
5. The timing comparison was added on the coordinator's relay of the author's request, and the alternating lane-2 test
   goes beyond it: the flag was removed from `GradleFixture` for the `without` runs and restored with
   `git checkout -- <that file>`; the tree was clean afterwards.
6. A full build also ran before the Task 1 commit.
7. In `CONCERNS.md` the words "and it happened only once" of the out-of-memory entry were removed, and the post-1 detail
   took an extra commit, `4aeb28ca`. The file is in the plan's allowlist.
8. `CONCERNS.md` linked the completed todo one commit before that file existed (`e674635e`, then `4c9b2ae1`).
9. The second checkpoint did not paste the ledger verbatim; the committed copy holds it.

`[Rule n]` auto-fixes: none. Authentication gates: none.

## Issues encountered

- post-1 failed outside the study (above).
- Both checkpoints ("H1 unconfirmed" and the timing difference) were answered by the author through the coordinator.

## Worktree base check

The executor started at `aa7848221cd88bf33e01701dd33b9bb901d0ab76` (branch `worktree-agent-a3b00d50495546173`), the
expected plan commit of `gsd/phase-4-flaky-functional-tests`.

## Known stubs

None.

## Threat flags

None.

## Self-Check: PASSED

The created files exist, the five commits are on HEAD, and the Task 3 verify block exited 0 after this SUMMARY was
written (`:build-logic:check`, `build`, the full lint with 17 of 17 steps and the branch path allowlist).

## Orchestrator changes after execution

- Before the executor worktree was removed, the orchestrator moved `build-logic/build/tmp/nt3-evidence/` (the heap
  dump and the run logs) to the git-ignored same path of the main checkout, and the SUMMARY and the Known Bugs entry now
  name that place.
- From the verifier's notes: the Known Bugs entry is titled "Rare out-of-memory errors" and dates its first case, since
  it now records two; its Workaround says that the 2026-12-22 dump came from a fixture daemon that ran out of Metaspace,
  not heap; the Outcome of the completed todo mentions the out-of-memory failure of `post-1`.
