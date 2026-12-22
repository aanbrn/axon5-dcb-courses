---
phase: quick-261222-nt3
verified: 2026-12-22T15:05:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - .planning/codebase/CONCERNS.md
  - .planning/quick/261222-nt3-generatedfilecheckfunctionaltest-and-ask/261222-nt3-PLAN.md
  - .planning/quick/261222-nt3-generatedfilecheckfunctionaltest-and-ask/261222-nt3-SUMMARY.md
  - .planning/todos/completed/2026-12-15-fix-the-flaky-generatedfilecheck-and-askrulescheckhooks-func.md
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixtureFileWatchingFunctionalTest.kt
covered_digest: "v4:sha256:e4b3ec92fb9449043f0af4bc779b580b87655cdc6dab3246e47a9e4b58f96cce"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261222-nt3 Verification Report

**Goal:** the three flaky failures of `GeneratedFileCheckFunctionalTest` and `AskRulesCheckHooksFunctionalTest` are
handled as the author decided on 2026-12-22: H1 (file-system watching) is unconfirmed, `--no-watch-fs` ships in
`GradleFixture` as an unproven mitigation with a guard test, the todo closes, and the timings are compared.
**Verified:** 2026-12-22, HEAD `8bc4db32`
**Status:** passed, with one warning left for the record step
**Re-verification:** Yes, after the notes of the first pass (at `6a878770`, also passed) were applied in `8bc4db32`

The raw evidence of the runs (logs, XML results, probe, ledger, heap dump) is in
`build-logic/build/tmp/nt3-evidence/` of the main checkout. The numbers below were checked against it, not against the
SUMMARY.

## Observable Truths

| #   | Truth                                                                                             | Status   | Evidence |
| --- | ------------------------------------------------------------------------------------------------- | -------- | -------- |
| 1   | H1 counts as confirmed only on evidence; without it the executor stopped, and every run is kept    | VERIFIED | `pre-1` to `pre-3` logs: probe `W stale=0 watched=40 of 40; N stale=0 watched=0 of 40`. Ledger holds `checkpoint H1 unconfirmed after 3 runs` and the unconfirmed verdict. Committed ledger and probe are byte-identical to the raw files |
| 2   | Every fixture build runs without watching; the guard test is red without the flag, green with it   | VERIFIED | The only `GradleRunner.create()` of the suite is in `GradleFixture`, and `fixedArguments` holds `--no-watch-fs`. `guard-red.log`: assertion failure at line 22. A scratch build printed `configured to be enabled if available` without the flag and `configured to be disabled` with it. Guard test passed in this verification's lane run |
| 3   | Five counted post-fix runs pass both classes, the guard test and the probe                         | VERIFIED | XML of `post-2` to `post-6`: 0 failures, 0 errors. Probe 0 stale and 0 watched in both arms. `post-1` failed only in `TestSuitesFunctionalTest` |
| 4   | Studied classes unchanged; nothing disabled, repeated, retried or suppressed; probe never in source | VERIFIED | `git diff main...HEAD` over `build-logic` touches only `GradleFixture.kt` and the new guard test. No added `@Disabled`, `@RepeatedTest`, retry or `@Suppress`. `git log --all` over the probe path is empty |
| 5   | Known Bugs entries carry the check; flaky entry kept with "no regression only"; todo closed        | VERIFIED | `CONCERNS.md` has the check in all three entries, claims no cause, and links the completed todo, which exists with an Outcome. The pending file is gone. See the warning |
| 6   | No upstream record under an unconfirmed verdict; the SUMMARY asks about a report                   | VERIFIED | Ledger `upstream: no record: H1 unconfirmed`; no new file under `docs/upstream/`; question present in the SUMMARY |
| 7   | Gates pass on the final tree                                                                       | VERIFIED | `:build-logic:check` run here on `6a878770` and full `scripts/lint.sh` on `8bc4db32`. Executor logs: build successful, Qodana 0 problems on `4aeb28ca`; `4aeb28ca..8bc4db32` changes only planning documents |

**Score:** 7/7 (0 present, behavior-unverified). The behaviour "a change between two builds is read anew" is exercised
by the unchanged tests that edit or delete a fixture file between builds, which passed in this run.

## Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `GradleFixture.kt` | VERIFIED | Flag, comment and KDoc paragraph; the KDoc states that the race was not reproduced |
| `GradleFixtureFileWatchingFunctionalTest.kt` | VERIFIED | One test, run by lane 4 (XML: 1 test, 0 failures) |
| `.planning/codebase/CONCERNS.md` | VERIFIED | Updated; the dump location matches the file on disk |
| `261222-nt3-LEDGER.txt`, `261222-nt3-probe.kt.txt` | VERIFIED | Identical to the raw files |
| Completed todo | VERIFIED | `status: completed`, `## Outcome` |

## Key Link Verification

| From | To | Via | Status |
| ---- | -- | --- | ------ |
| `GradleFixture` | every fixture build | `args + fixedArguments` in `runner()` | WIRED |
| Guard test | `GradleFixture` | `governance(dir).run("help", "--info")` | WIRED |
| `functionalTestLanes` | guard test | lane 4 runs unlisted classes | WIRED |

## Timing and ledger consistency

- The BUILD seconds, per-lane suite times, medians (+27% BUILD, +18% suite sum) and the alternating lane-2 medians
  (123.8 s with the flag, 135.8 s without) recompute from the XML and logs. Suite sums differ by at most 1 s of
  rounding.
- The raw comparison ran under higher load after the fix; the SUMMARY says so and shows both tables.
- The Metaspace failure of `post-1` is in the SUMMARY, the ledger and `CONCERNS.md`, and the XML of `post-1` confirms
  `java.lang.OutOfMemoryError: Metaspace`.
- Ledger verdict, `todo: close`, cause lines, guard lines and windows (129 and 258) agree with the SUMMARY.

## Behavioral Spot-Checks and Gates

| Command | Result | Status |
| ------- | ------ | ------ |
| `mise x -- ./gradlew :build-logic:check --console=plain` (at `6a878770`, no code changed since) | BUILD SUCCESSFUL in 3m 38s; 12 executed, 12 from cache; four lanes executed, 325 tests, 0 failures, 0 skipped | PASS |
| `mise x -- scripts/lint.sh` (at `8bc4db32`) | exit 0; 17 steps, 17 passed | PASS |
| `help --info` with and without `--no-watch-fs` in a scratch project | the two watch-mode sentences differ | PASS |

No probe scripts apply. The working tree was clean after the runs.

## Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| CICD-01 | SATISFIED | The gate passes; the workflow is unchanged |
| INFRA-12 | SATISFIED | The TestKit suite has the flag and its guard, under the same gates |
| UPS-01 | SATISFIED | No upstream case was shown, so no record is due |

## Anti-Patterns and Warnings

| # | File | Finding | Severity |
| - | ---- | ------- | -------- |
| 1 | `.planning/STATE.md:153` | The pending-todo list still links the moved file. By the orchestrator's plan, STATE.md is rebuilt from `init.todos` at the record step after a merge of `main`; check the line there | WARNING |

Closed by `8bc4db32`:

- The Known Bugs entry names the main checkout for the heap dump, and `java_pid11159.hprof` is there. Its title is
  "Rare out-of-memory errors", the first case is dated, and its Workaround names Metaspace.
- The Outcome of the completed todo mentions the failure of `post-1`.
- The SUMMARY names the new dump location and records the orchestrator's changes.

No debt markers, stubs or suppressions in the changed code.

## Notes

- `main` moved three commits past the merge base, among them a restructured `scripts/lint.sh` (#266). The trial merge
  is clean; the lint run above used the branch's version of the script.
- The effect of the flag on the Linux CI runner's timing is not measured; the pull request's CI run shows it.

### Human Verification Required

None.

---

_Verifier: Claude (gsd-verifier)_
