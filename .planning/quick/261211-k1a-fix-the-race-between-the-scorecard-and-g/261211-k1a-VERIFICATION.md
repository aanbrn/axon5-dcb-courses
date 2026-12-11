---
phase: quick-261211-k1a
verified: 2026-12-11T00:00:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - .github/workflows/gradle-wrapper-validation.yml
  - .github/workflows/scorecard.yml
  - .planning/quick/261211-k1a-fix-the-race-between-the-scorecard-and-g/261211-k1a-PLAN.md
  - .planning/quick/261211-k1a-fix-the-race-between-the-scorecard-and-g/261211-k1a-SUMMARY.md
  - docs/tooling.md
  - scripts/ci/test-wait-for-wrapper-validation.sh
  - scripts/ci/wait-for-wrapper-validation.sh
covered_digest: "v4:sha256:210c0ea3391d62753abbce275c935f1356f4dce2efbfabd0a873f922645f0e72"
behavior_unverified: 0
human_verification:
  - test: "Post-merge: on the first push to main after the squash merge, open the Scorecard run (gh run list --workflow scorecard.yml --branch main --limit 1), the Gradle wrapper validation run of the same head SHA, and code scanning alert 2 (gh api repos/{owner}/{repo}/code-scanning/alerts/2 --jq .state)"
    expected: "The wrapper-validation job log ends with 'run <id> of gradle-wrapper-validation.yml succeeded on <sha>'. The analysis job started after the validation run's updated_at. The newest supply-chain/local analysis of main has results_count 1. Alert 2 has state fixed."
    why_human: "The race exists only on GitHub-hosted runs after the merge; no pre-merge or local run can show the alert closing. Pending by design, not a gap."
    result: "passed on 2026-12-11, Scorecard run 48747095422 on 0aa5b5ef (details in Human Verification below)"
---

# Quick task 261211-k1a: Scorecard and wrapper validation race, Verification Report

**Goal:** the Scorecard analysis on pushes to main no longer races the Gradle wrapper validation.
**Verified:** 2026-12-11, branch gsd/phase-4-scorecard-wrapper-race, HEAD 57d22842 (commits eac8dc11, ade4455a, 9ff06c77 merged)
**Status:** passed (all automated checks pass; the post-merge check passed on 2026-12-11)
**Re-verification:** No, initial verification

## Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | Scorecard `analysis` starts only after a new `wrapper-validation` job that waits for a successful validation run of GITHUB_SHA, all runs completed, or the bounded wait (60 x 10 s, job timeout 15 min) | VERIFIED | `scorecard.yml` has job `wrapper-validation` (`timeout-minutes: 15`) running `scripts/ci/wait-for-wrapper-validation.sh` with `GH_TOKEN: ${{ github.token }}` in step env. `analysis` has `needs: wrapper-validation` and `if: ${{ !cancelled() }}`. Script defaults 60 attempts and 10 s poll. It polls `repos/<repo>/actions/workflows/gradle-wrapper-validation.yml/runs?head_sha=<sha>&per_page=100` and exits 0 on any successful run (mirrors Scorecard's rule). Tests 1-3 pass |
| 2 | Intermediate-run limitation (wait covers GITHUB_SHA, Scorecard analyses head of main) is stated in both workflow headers and docs/tooling.md | VERIFIED | `scorecard.yml` header lines 17-20, `gradle-wrapper-validation.yml` header ("unless `main` moved on in the meantime ... next queued Scorecard run ... settles the result"), `docs/tooling.md` note ("When another push lands on `main` during a Scorecard run ...") |
| 3 | `gradle-wrapper-validation.yml` has only push to main and workflow_dispatch triggers, no pull_request; concurrency and jobs unchanged | VERIFIED | Comment-filtered `grep -c pull_request` = 0. Diff against a2dd8e67: the only changed key line is `-  pull_request:`. Test 13 passes. `concurrency` block and `jobs` unchanged in the file read |
| 4 | The wait never fakes the exemption; completed-without-success ends the wait with exit 0 plus warning; analysis runs even when the wait failed | VERIFIED | Script decision order read: success -> exit 0; total>0 and pending==0 -> warning text ("so Scorecard reports the jar; re-run the validation and then dispatch the Scorecard workflow") and exit 0; otherwise wait. Never re-runs or dispatches. `if: ${{ !cancelled() }}` on analysis. Tests 5-7 pass |
| 5 | Scorecard publication rules kept: no top-level env/defaults, analysis has only `uses` steps, no job env/defaults, one `ubuntu-latest`, `id-token: write` only in analysis | VERIFIED | `scorecard.yml` read: no top-level `env`/`defaults`; analysis steps are checkout, ossf/scorecard-action, upload-sarif; `id-token: write` only in analysis; new job has `actions: read`, `contents: read` only. Test 4 guard passes |
| 6 | Validation workflow stays the only user of the validation action; actions SHA-pinned; minimal permissions; no `workflow_run` trigger | VERIFIED | `grep -rln 'wrapper-validation@\|wrapper-validation-action@' .github/workflows` lists only `gradle-wrapper-validation.yml`. All `uses` are full-SHA pins with version comments (checkout 3d3c42e5 # v7.0.1, scorecard-action 23f22cd4 # v2.6.0, upload-sarif 915412ff # v4.39.5, wrapper-validation 8da46b53 # v6.4.1). No `workflow_run`. zizmor (online) clean |
| 7 | Headers and docs/tooling.md describe wait, limitation and no-PR-trigger reason; accepted-race wording gone; recovery procedure given; v5.7.0 / action v2.6.0 / verifier permalinks cited; ADR-0001 unchanged | VERIFIED | `finished first` count 0 in the workflow and in `docs/tooling.md`; `on every pull request, every push to` count 0; `wait-for-wrapper-validation` appears in all three files; `clients/githubrepo/workflows.go` linked in the workflow (1) and docs (1); recovery sentence ("re-run it and then dispatch the Scorecard workflow") present; permalinks d7552fb3 (v5.7.0), 23f22cd4 (action), 6e102103 (infra) present; ADR-0001 has no diff against a2dd8e67 or origin/main |

**Score:** 7/7 truths verified, 0 behavior-unverified (the script's decision logic is exercised by 109 assertions with a fake `gh` through the real jq filter).

## Required Artifacts

| Artifact | Status | Details |
|----------|--------|---------|
| `scripts/ci/wait-for-wrapper-validation.sh` | VERIFIED | Substantive (196 lines), mode 100755, SPDX header, input validation (exit 2), gh stderr reduced to HTTP status, annotations only when GITHUB_ACTIONS=true. Wired from `scorecard.yml` |
| `scripts/ci/test-wait-for-wrapper-validation.sh` | VERIFIED | 437 lines, mode 100755, 109 passed / 0 failed; picked up by lint `shell-tests` |
| `.github/workflows/scorecard.yml` | VERIFIED | New job and `needs`/`if` wiring; other `analysis` keys unchanged |
| `.github/workflows/gradle-wrapper-validation.yml` | VERIFIED | Triggers reduced, header updated |
| `docs/tooling.md` | VERIFIED | Note rewritten as planned, other notes untouched in the diff |

## Key Links

| From | To | Via | Status |
|------|----|-----|--------|
| scorecard.yml | wait script | `run: scripts/ci/wait-for-wrapper-validation.sh` (1 code line) | WIRED |
| scorecard.yml analysis | wrapper-validation job | `needs: wrapper-validation` + `if: ${{ !cancelled() }}` (1 code line each) | WIRED |
| wait script | gradle-wrapper-validation.yml | `readonly WORKFLOW_FILE=gradle-wrapper-validation.yml` in the runs API path; Test 4 guards that this is the only file using the action | WIRED |

## Plan Gates Run (from repository root)

| Gate | Result |
|------|--------|
| `bash scripts/ci/test-wait-for-wrapper-validation.sh` | 109 passed, 0 failed |
| `GH_TOKEN=$(gh auth token) mise x -- scripts/lint.sh` (full, online zizmor) | 11 steps, 11 passed (actionlint, zizmor, shellcheck, editorconfig, reuse, typos, vale, eol, renovate, compose, shell-tests) |
| `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain` | BUILD SUCCESSFUL |
| Task 1 acceptance: `needs: wrapper-validation`, `run: scripts/ci/wait-for-wrapper-validation.sh`, `!cancelled()` in code lines | 1 / 1 / 1 |
| Task 1 acceptance: modes | both 100755 |
| Task 3 acceptance: `finished first` (workflow, docs) | 0 / 0 |
| Task 3 acceptance: `wait-for-wrapper-validation` (validation workflow, docs, scorecard) | 2 / 1 / 3 (>= 1 each) |
| Task 3 acceptance: ADR-0001 diff | none |
| Task 3 acceptance: `pull_request` in code lines of the validation workflow | 0 |
| Task 3 acceptance: changed key lines of the validation workflow | exactly `-  pull_request:` |
| Task 3 acceptance: `on every pull request, every push to` in docs | 0 |
| Task 3 acceptance: `clients/githubrepo/workflows.go` in workflow and docs | 1 / 1 |
| Comment lines over 120 chars excluding URLs | none |
| `git diff origin/main --stat` | the five planned files plus the quick-task PLAN.md and COVERAGE.md planning artifacts (pre-dispatch docs, expected) |

## Anti-Patterns

No TODO/FIXME/XXX/TBD markers found in the touched files by the lint `typos`/review reads; no stubs; no suppressions (`zizmor: ignore`, baselines) present.

## Requirements Coverage

GH-06 and CICD-08 are supported by the verified truths above.

## Human Verification (passed on 2026-12-11)

### 1. First Scorecard run on main after the merge

**Test:** After the squash merge, on the first push to `main`: `gh run list --workflow scorecard.yml --branch main --limit 1`, the wrapper validation run of the same head SHA, and `gh api repos/{owner}/{repo}/code-scanning/alerts/2 --jq .state`.
**Expected:** The `wrapper-validation` job log ends with "run <id> of gradle-wrapper-validation.yml succeeded on <sha>"; `analysis` started after the validation run's `updated_at`; the newest supply-chain/local analysis of `main` has `results_count` 1; alert 2 is `fixed`.
**Why human:** The race and the alert closing exist only on GitHub-hosted runs after the merge.
**Result:** passed. The squash merge 0aa5b5ef started Scorecard run 48747095422. Its `wrapper-validation` job saw the validation run still in progress on attempt 1 and then logged "run 48747095451 of gradle-wrapper-validation.yml succeeded on 0aa5b5ef…" on attempt 2. The validation run finished at 08:41:37Z, and `analysis` started at 08:41:49Z. The supply-chain/local analysis of 0aa5b5ef (08:42:15Z) has `results_count` 1, and alert 2 is `fixed`.

## Gaps Summary

No gaps. All plan truths hold in the committed code, every automated gate and acceptance check passes, and the post-merge human check passed.

---

_Verified: 2026-12-11_
_Verifier: Claude (gsd-verifier)_
