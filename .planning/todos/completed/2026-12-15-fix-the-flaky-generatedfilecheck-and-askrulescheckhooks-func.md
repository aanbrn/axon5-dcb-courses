---
created: 2026-12-15T06:44:00.000Z
title: Fix the flaky GeneratedFileCheck and AskRulesCheckHooks functional tests
area: testing
severity: minor
files:
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/GeneratedFileCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/AskRulesCheckHooksFunctionalTest.kt
  - .planning/phases/03-command-walking-skeleton/03-01-SUMMARY.md
  - .planning/phases/03-command-walking-skeleton/03-15-SUMMARY.md
  - .planning/phases/03-command-walking-skeleton/03-22-SUMMARY.md
completed: 2026-12-22
status: completed
---

## Problem

Two TestKit classes of `:build-logic:functionalTest` failed once each in a first full build of a phase 3 plan and
passed on a rerun, with no change under `build-logic` in those plans. `GeneratedFileCheckFunctionalTest` failed with
`UnexpectedBuildSuccess` (plan 03-01). `AskRulesCheckHooksFunctionalTest` failed in two different tests: one with
`UnexpectedBuildSuccess` (plan 03-22) and one with a task outcome that missed `UP_TO_DATE` (plan 03-15). The cause is
unknown. The authors of those plans suspected timing under the four parallel lanes and the state of the shared build
cache. A flaky gate either hides a real failure behind a rerun habit or blocks unrelated work.

## Solution

Reproduce each class by running it many times under the four-lane load of `functionalTestLanes`, keep the failure
output of every failing run, and find and fix the cause in the test or in the fixture. Do not add a retry, a disabled
test or a relaxed assertion. The two Known Bugs entries of the codebase concerns page on the lane-2 out-of-memory error
and the unexplained CI TestKit hang are possible common causes, so check them first.

## Outcome

Done in quick task 261222-nt3 (2026-12-22) on the branch `gsd/phase-4-flaky-functional-tests`. The failures were not
reproduced: three runs of the four lanes with a probe that changes an input between two builds of a fixture saw no stale
verdict in 120 watched rebuilds, and in as many control rebuilds without watching. On the author's decision,
`GradleFixture` now runs every fixture build with `--no-watch-fs` as an unproven mitigation, and
`GradleFixtureFileWatchingFunctionalTest` fails when a fixture build watches the file system. The six runs after the fix
show no regression only, not that a cause was removed; the first of them failed outside the study with an
out-of-memory error of a fixture daemon, now in the Known Bugs entry on lane 2. Neither Known Bugs entry explains the failures. No upstream
record was written, because no Gradle defect was shown. The raw times of the four lanes rose over a busier machine,
while the longest lane, run with and without the flag in turns, was not slower with it. The ledger and the probe are in
`.planning/quick/261222-nt3-generatedfilecheckfunctionaltest-and-ask/`.
