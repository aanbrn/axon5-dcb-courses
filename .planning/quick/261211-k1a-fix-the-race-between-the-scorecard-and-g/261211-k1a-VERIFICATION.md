---
phase: quick-261211-k1a
verified: 2026-12-11T09:30:00Z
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
covered_digest: "v4:sha256:0f8f7a5becbc57b181399383440907937fcf08158f587de39ec113584e16f176"
behavior_unverified: 0
re_verification:
  previous_status: passed
  previous_score: 7/7
  reason: "Commit f088a0eb changed scripts/ci/test-wait-for-wrapper-validation.sh after the first verification (CI had failed on 6 cases because the runner exports GITHUB_REPOSITORY and GITHUB_SHA)"
  gaps_closed: []
  gaps_remaining: []
  regressions: []
human_verification:
  - test: "Post-merge: on the first push to main after the squash merge, open the Scorecard run, the Gradle wrapper validation run of the same head SHA, the newest code scanning analyses of main and code scanning alert 2"
    expected: "The wrapper-validation job log ends with 'run <id> of gradle-wrapper-validation.yml succeeded on <sha>'. The analysis job started after the validation run's updated_at. The newest supply-chain/local analysis of main has results_count 1. Alert 2 has state fixed."
    why_human: "The race exists only on GitHub-hosted runs after the merge; no pre-merge or local run can show the alert closing."
    result: "passed on 2026-12-11, Scorecard run 48747095422 on 0aa5b5ef, re-confirmed with GET calls during this re-verification (details in Human Verification below)"
---

# Quick task 261211-k1a: Scorecard and wrapper validation race, Verification Report

**Goal:** the Scorecard analysis on pushes to main no longer races the Gradle wrapper validation.
**Verified:** 2026-12-11, branch gsd/phase-4-k1a-state-complete (HEAD a514e407, based on main 0aa5b5ef, the squash merge of the task)
**Status:** passed
**Re-verification:** Yes, after f088a0eb ("keep inherited runner variables out of the wait test"). The first verification had been written before that commit.

Note on f088a0eb: it is not an ancestor of this branch (the task was squash-merged as 0aa5b5ef). Its content is in the tree: the blob of
`scripts/ci/test-wait-for-wrapper-validation.sh` in `HEAD` is `d4971f2e`, the same blob that f088a0eb produced.

## Re-verification of f088a0eb

The change: `run_wait` now removes every variable the wait script reads
(`env -u GITHUB_ACTIONS -u GITHUB_REPOSITORY -u GITHUB_SHA -u GH_TOKEN -u WRAPPER_VALIDATION_ATTEMPTS -u WRAPPER_VALIDATION_POLL_SECONDS`),
and the test exports decoys of them at the top (`GITHUB_REPOSITORY=decoy/inherited`, `GITHUB_SHA=fedcba98...`, `GH_TOKEN=inherited-token`,
`GITHUB_ACTIONS=true`, `WRAPPER_VALIDATION_ATTEMPTS=1`, `WRAPPER_VALIDATION_POLL_SECONDS=7`). Only the test file changed (9 insertions, 3 deletions).

| Check (scratch tree under the session scratchpad, repository files untouched) | Result |
|-------|--------|
| Repository test, `bash scripts/ci/test-wait-for-wrapper-validation.sh` | 109 passed, 0 failed, exit 0 |
| Same test copy with runner-like variables exported (GITHUB_REPOSITORY, GITHUB_SHA, GITHUB_ACTIONS) | 109 passed, 0 failed |
| Mutation A: copy with the old line `env -u GITHUB_ACTIONS -u WRAPPER_VALIDATION_ATTEMPTS ...`, decoy exports kept, no runner variables in the shell | 103 passed, 6 failed: `invalid input (!GITHUB_REPOSITORY)` and `(!GITHUB_SHA)`, each "exits 2", "never calls gh", "names ..."; the script log shows it ran with the decoy value (`succeeded on fedcba98...`), so the decoys catch inheritance even on a workstation |
| Mutation B: the pre-fix test file (`f088a0eb^`) with runner-like variables exported | 103 passed, 6 failed, the same six cases: this reproduces the CI failure |

The fix holds, and the test now fails on inheritance everywhere, not only on a runner.

## Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | Scorecard `analysis` starts only after a `wrapper-validation` job that waits for a successful validation run of GITHUB_SHA, all runs completed, or the bounded wait (60 x 10 s, job timeout 15 min) | VERIFIED | `scorecard.yml` (comments stripped): job `wrapper-validation` with `timeout-minutes: 15`, `GH_TOKEN: ${{ github.token }}`, `run: scripts/ci/wait-for-wrapper-validation.sh`; `analysis` has `needs: wrapper-validation` and `if: ${{ !cancelled() }}`. Tests of the wait script's decision logic pass. Live proof in Human Verification |
| 2 | The intermediate-run limitation is stated in both workflow headers and `docs/tooling.md` | VERIFIED | `wait-for-wrapper-validation` is referenced in the validation workflow (2), `docs/tooling.md` (1) and `scorecard.yml` (3); `finished first` count 0 in the workflow and the docs (unchanged since the first verification; the files are byte-identical to the merged commit) |
| 3 | `gradle-wrapper-validation.yml` has only push to main and workflow_dispatch triggers; concurrency and jobs unchanged | VERIFIED | Comment-filtered `grep -c pull_request` 0. Diff `a2dd8e67..0aa5b5ef` of the file: the only changed key line is `-  pull_request:`. Test 13 passes (also in the f088a0eb copy) |
| 4 | The wait never fakes the exemption; a completed-without-success validation ends the wait with exit 0 plus a warning; analysis runs even when the wait failed | VERIFIED | `if: ${{ !cancelled() }}` on analysis; tests for these outcomes pass in all 109 assertions; the script was not changed by f088a0eb |
| 5 | Scorecard publication rules kept: no top-level env/defaults, analysis has only `uses` steps, no job env/defaults, one `ubuntu-latest`, `id-token: write` only in analysis | VERIFIED | `scorecard.yml` read again: top-level only `name/on/permissions/concurrency/jobs`; analysis steps are checkout, ossf/scorecard-action, upload-sarif; `id-token: write` only in analysis; wait job has `actions: read`, `contents: read`. Test 4 guard passes |
| 6 | The validation workflow stays the only user of the validation action; actions SHA-pinned; minimal permissions; no `workflow_run` trigger | VERIFIED | All `uses` in `scorecard.yml` are full-SHA pins with version comments (checkout 3d3c42e5 # v7.0.1, scorecard-action 23f22cd4 # v2.6.0, upload-sarif 915412ff # v4.39.5); zizmor with online audits is part of the full lint run, clean |
| 7 | Headers and docs describe wait, limitation and no-PR-trigger reason; accepted-race wording gone; recovery procedure given; v5.7.0 / v2.6.0 / verifier permalinks cited; ADR-0001 unchanged | VERIFIED | `finished first` 0/0; `on every pull request, every push to` 0; `clients/githubrepo/workflows.go` linked in the workflow (1) and docs (1); `git diff --quiet origin/main -- docs/adr/0001-...` exits 0 |

**Score:** 7/7 truths verified, 0 behavior-unverified (the script's decision logic is exercised by 109 assertions with a fake `gh` through the real jq filter; the live ordering is shown by the post-merge run below).

## Required Artifacts

| Artifact | Status | Details |
|----------|--------|---------|
| `scripts/ci/wait-for-wrapper-validation.sh` | VERIFIED | Mode 100755 in the git index, wired from `scorecard.yml`, ran on a real runner (log below) |
| `scripts/ci/test-wait-for-wrapper-validation.sh` | VERIFIED | Mode 100755, 109 passed / 0 failed, inheritance-proof after f088a0eb (mutations A and B above) |
| `.github/workflows/scorecard.yml` | VERIFIED | New job and `needs`/`if` wiring; other `analysis` keys unchanged |
| `.github/workflows/gradle-wrapper-validation.yml` | VERIFIED | Triggers reduced, header updated |
| `docs/tooling.md` | VERIFIED | Note rewritten as planned |

## Key Links

| From | To | Via | Status |
|------|----|-----|--------|
| scorecard.yml | wait script | `run: scripts/ci/wait-for-wrapper-validation.sh` (1 code line) | WIRED |
| scorecard.yml analysis | wrapper-validation job | `needs: wrapper-validation` + `if: ${{ !cancelled() }}` (1 code line each) | WIRED |
| wait script | gradle-wrapper-validation.yml | workflow file name constant in the runs API path; Test 4 guards the single user of the validation action | WIRED |

## Plan Gates Run (from repository root, clean tree)

| Gate | Result |
|------|--------|
| `bash scripts/ci/test-wait-for-wrapper-validation.sh` | 109 passed, 0 failed, exit 0 |
| `GH_TOKEN=$(gh auth token) mise x -- scripts/lint.sh` (full, online zizmor) | 11 steps, 11 passed, 0 failed (shell-tests included: wait test and the 70-assertion governance tests) |
| `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain` | BUILD SUCCESSFUL |
| Task 1 acceptance: `needs: wrapper-validation`, `run: scripts/ci/wait-for-wrapper-validation.sh`, `!cancelled()` in code lines | 1 / 1 / 1 |
| Task 1 acceptance: `git ls-files -s` modes | both 100755 |
| Task 3 acceptance: `finished first` (workflow, docs) | 0 / 0 |
| Task 3 acceptance: `wait-for-wrapper-validation` (validation workflow, docs, scorecard) | 2 / 1 / 3 |
| Task 3 acceptance: ADR-0001 diff against origin/main (0aa5b5ef) | none |
| Task 3 acceptance: `pull_request` in code lines of the validation workflow | 0 |
| Task 3 acceptance: changed key lines of the validation workflow (`a2dd8e67..0aa5b5ef`) | exactly `-  pull_request:` |
| Task 3 acceptance: `on every pull request, every push to` in docs | 0 |
| Task 3 acceptance: `clients/githubrepo/workflows.go` in workflow and docs | 1 / 1 |
| Debt markers (TBD/FIXME/XXX) in the touched files | none found by the lint steps (typos) and the reads; no suppressions |

## Anti-Patterns

None. No stubs, no suppressions (`zizmor: ignore`, baselines), no debt markers.

## Requirements Coverage

GH-06 and CICD-08 are supported by the verified truths above.

## Human Verification (passed on 2026-12-11, re-confirmed with GET calls)

### 1. First Scorecard run on main after the merge

**Test:** After the squash merge, open the Scorecard run on the head SHA, its wait log, the validation run of the same SHA, the newest code scanning analyses and code scanning alert 2.
**Expected:** The `wrapper-validation` job log ends with "run <id> of gradle-wrapper-validation.yml succeeded on <sha>"; `analysis` started after the validation run's `updated_at`; the newest supply-chain/local analysis of `main` has `results_count` 1; alert 2 is `fixed`.
**Result:** passed. Evidence read through `gh api` GET calls and `gh run view --log`:

- Scorecard run 48747095422: event push, branch main, head_sha `0aa5b5efdfba9035c16e936568bcdf2c329fe6f9`, conclusion success. Jobs: "Wait for the Gradle wrapper validation" (wrapper-validation) started 08:41:30Z, completed 08:41:46Z, success; then "Scorecard analysis" (analysis) started 08:41:49Z, completed 08:42:22Z, success.
- Wait log (`gh run view 48747095422 --log | grep wait-for-wrapper-validation:`): `attempt 1 of 60: 1 of 1 run(s) not completed` (08:41:34Z), then `run 48747095451 of gradle-wrapper-validation.yml succeeded on 0aa5b5efdfba9035c16e936568bcdf2c329fe6f9` (08:41:44Z). So the race was live (validation still running at the first poll) and the wait resolved it.
- Validation run 48747095451: head_sha 0aa5b5ef, success, `updated_at` 08:41:37Z. The analysis job started at 08:41:49Z, 12 s after it.
- Newest code scanning analyses of 0aa5b5ef (created 08:42:15Z): `supply-chain/local` id 2373491325 `results_count` 1; `supply-chain/branch-protection` 1; `supply-chain/online-scm` 3. Same SHA as the run, ref refs/heads/main.
- Alert 2 (`BinaryArtifactsID`): `state` fixed, `fixed_at` 2026-12-11T07:24:21Z, not dismissed. Caveat recorded for accuracy: `fixed_at` is earlier than this run, because the analysis of the previous main commit e872b808 (07:24Z) also ended with `results_count` 1 (that race resolved the lucky way). The alert therefore stayed fixed through the 0aa5b5ef run, whose result and ordering are now deterministic by construction rather than by timing.

## Gaps Summary

No gaps. The plan truths hold in the committed code, every automated gate and acceptance check passes again, the inheritance fix of f088a0eb is proven both ways (the fixed test passes, mutants that reintroduce the old behavior fail on the six CI cases), and the post-merge human check passed with evidence.

---

_Verified: 2026-12-11 (re-verification)_
_Verifier: Claude (gsd-verifier)_
