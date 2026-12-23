---
phase: quick-261223-cbd
verified: 2026-12-23T03:39:41Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".github/workflows/ci.yml"
  - ".github/workflows/scorecard.yml"
  - ".planning/quick/261223-cbd-share-one-poll-helper-between-the-two-ci-wait-scripts-script/261223-cbd-PLAN.md"
  - ".planning/quick/261223-cbd-share-one-poll-helper-between-the-two-ci-wait-scripts-script/261223-cbd-SUMMARY.md"
  - "scripts/ci/github-api-poll.sh"
  - "scripts/ci/test-wait-for-dependency-snapshots.sh"
  - "scripts/ci/test-wait-for-wrapper-validation.sh"
  - "scripts/ci/wait-for-dependency-snapshots.sh"
  - "scripts/ci/wait-for-wrapper-validation.sh"
covered_digest: "v4:sha256:e769e25b55ea7eb82bcbcb86515171acd282a6466b8dd0b093ef26ac46153b47"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261223-cbd: One poll helper for the two CI wait scripts, Verification Report

**Goal:** share one poll helper between the two CI wait scripts (`scripts/ci/github-api-poll.sh` used by both), CI
behaviour unchanged (wait interval, attempts, messages), tests pass, the todo is closed.
**Verified:** 2026-12-23T03:39:41Z, on `b616d9bf` (holds merge `92720f1b`; `scripts/` and `.github/` have no change of
this item after it).
**Status:** passed
**Re-verification:** No, initial verification.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | The helper is the one place for the input checks, the `gh` call with the HTTP-status reduction, the attempt loop and wait, the temporary directory and trap, and the final report; its names start with `POLL_` or `poll_` | VERIFIED | Read of `scripts/ci/github-api-poll.sh`; negative gate over both wait scripts gives 0 |
| 2 | Both wait scripts source the helper from their own directory and keep only what differs; a lone copy fails and names it | VERIFIED | Read of both scripts; both lone copies exit 1 with `.../github-api-poll.sh: No such file or directory` |
| 3 | Each test keeps every base line and pins the wait between attempts and the whole message of every input check | VERIFIED | Diff against `7428d255`: 0 removed lines. Cases 14/15 and 12/13 present, run under `env -i` with linked tools and nothing after the fakes |
| 4 | CI behaviour is unchanged: same counts against base and moved code (167 and 131) | VERIFIED | Both tests pass under `/bin/bash` 3.2 and Homebrew bash 5.3 on the moved code; both pass with the same counts against the base scripts; the base tests pass 142/142 and 109/109 on the moved code. Differential run below: 0 differences |
| 5 | The temporary directory lies in `TMPDIR` and is gone at exit | VERIFIED | Real script run: `TMPDIR` held one `github-api-poll.*` entry while `gh` ran and was empty after. After the differential runs (success, warning, timeout and input-error paths) `TMPDIR` was empty. No permanent test asserts this |
| 6 | Each shared rule is written once, in the helper's header; each wait header keeps its own reason, decision, bound and variables and cites the helper | VERIFIED | Read of the three headers |
| 7 | The workflows run the scripts as before; both comments say the job takes the script and the helper from the tree | VERIFIED | Both workflows equal the base once comments are stripped; no `sparse-checkout` under `.github`, so the helper is on the runner |
| 8 | `scripts/lint.sh` passes on the committed tree and the todo is completed with an Outcome | VERIFIED | The four requested steps: 4 passed. The other steps: 13 passed, `eol` skipped because of the uncommitted files of the batch (`BATCH.json`). Todo is in `.planning/todos/completed/` with `## Outcome`, not in `pending/` |

**Score:** 8/8 (0 present, behavior-unverified)

### Behaviour comparison (independent of the tests)

The base scripts (`7428d255`) and the merged scripts ran side by side against one fake `gh` and one fake `sleep`, under
`/bin/bash` 3.2 and Homebrew bash 5.3, 136 scenarios in total: every decision of both scripts with and without
`GITHUB_ACTIONS`, default and empty bounds (60 and 180 attempts, 10 seconds), failing `gh` with and without an HTTP
status, and every bad input alone and in combination (order of the checks). Standard output, standard error, exit code,
the `gh` argument lines and the `sleep` calls were identical in every scenario.

The added test cases are not vacuous. Faults planted in a copy of the helper turned both tests red:

| Planted fault | Wrapper test | Dependency test |
|---------------|--------------|-----------------|
| wait after the last attempt | 2 failed | 2 failed |
| interval fixed at 10 | 1 failed | 1 failed |
| input message on standard output | 12 failed | 14 failed |
| annotation removed | 3 failed | 3 failed |

### Required Artifacts and Key Links

`verify.artifacts`: 6 of 6 passed. `verify.key-links`: 6 of 6 verified. The helper is mode 100644; both wait scripts
stay executable.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Dependency wait test | `mise x -- /bin/bash scripts/ci/test-wait-for-dependency-snapshots.sh` | 167 passed, 0 failed | PASS |
| Wrapper wait test | `mise x -- /bin/bash scripts/ci/test-wait-for-wrapper-validation.sh` | 131 passed, 0 failed | PASS |
| shellcheck, five scripts | `mise x -- shellcheck ...` | no finding | PASS |
| actionlint, two workflows | `mise x -- actionlint ...` | no finding | PASS |
| Requested lint steps | `mise x -- /bin/bash scripts/lint.sh shellcheck actionlint zizmor shell-tests-and-isolation` | 4 passed, 0 failed, 0 partial | PASS |

### Requirements Coverage

| Requirement | Source Plan | Status | Evidence |
|-------------|-------------|--------|----------|
| CICD-08 | 261223-cbd-PLAN.md | SATISFIED | shellcheck, actionlint and zizmor steps pass on the changed scripts and workflows |

### The executor's deviation (`80ec4c10`)

Accepted. The commit changes comment lines only, in the three scripts. Each correction is true of the code: the two
"(the tests use 0)" remarks were wrong once the new cases run without an interval variable; the wrapper's timeout line
can carry the HTTP status through `POLL_STATE`; both wait scripts read `POLL_STATE`, which the helper's header did not
list as readable. The two further rewordings of the failing-`gh` sentence, not named in the commit message, keep that
rule in the helper's header alone.

### Anti-Patterns Found

No debt marker (`TBD`, `FIXME`, `XXX`, `TODO`) and no `shellcheck disable` in the changed scripts.

| File | Pattern | Severity | Impact |
|------|---------|----------|--------|
| the two wait tests | The added harness (tool links, fake `sleep`, `run_wait_isolated`, three predicates) is the same in both, a "no" to question 2 of ADR-0029 | Warning | No effect on the goal. The SUMMARY states it and left it unchanged, although Task 3 of the plan says to fix a "no" in these five files; its done criterion names only the three scripts, and `.planning/codebase/TESTING.md` asks for self-contained test scripts. It is not listed under the SUMMARY's Deviations; the orchestrator decides its disposition |

### Human Verification Required

None. One observation for the orchestrator, not a gate: the runner itself is exercised by the batch pull request
(`Dependency review`, which runs the dependency wait for a branch of this repository) and, for the wrapper wait, only by
the Scorecard run on `main` after the merge.

### Gaps Summary

No gaps. The goal is achieved in the merged code.

---

_Verified: 2026-12-23T03:39:41Z_
_Verifier: Claude (gsd-verifier)_
