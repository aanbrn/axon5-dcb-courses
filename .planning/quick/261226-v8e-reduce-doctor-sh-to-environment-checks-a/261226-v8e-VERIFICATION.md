---
phase: quick-261226-v8e
verified: 2026-12-26T16:49:02Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - .planning/quick/261226-v8e-reduce-doctor-sh-to-environment-checks-a/261226-v8e-PLAN.md
  - .planning/quick/261226-v8e-reduce-doctor-sh-to-environment-checks-a/261226-v8e-SUMMARY.md
  - governance/governed-paths.txt
  - scripts/doctor.sh
  - scripts/github-settings.sh
  - scripts/lib/sha256.sh
  - scripts/lib/usage.sed
  - scripts/lint.sh
  - scripts/lint/harness.sh
  - scripts/qodana.sh
  - scripts/test-doctor.sh
  - scripts/test-qodana.sh
covered_digest: "v4:sha256:18a7bdd84dd73da56cd9efb8ec8ac2f08f2636ad9643fa1cab75f1efc0e9435a"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261226-v8e: Verification Report

**Goal:** `scripts/doctor.sh` checks the developer environment only, each piece of logic in it is written once, and no
repository script outside `gradlew` holds a shellcheck disable directive.
**Verified:** 2026-12-26, on `253f34ae` (branch `gsd/phase-4-doctor-cleanup`), compared with the parent `53ccc6fe`
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | `doctor.sh` prints the same lines and exits with the same status as before, with and without `--ci`; only the help text is shorter | VERIFIED | Old and new script run side by side (`DOCTOR_SKIP_GRADLE=1`) with the main checkout and with this worktree as `DOCTOR_ROOT`, with and without `--ci`: identical output and status in all four runs, the `gsd` success path (884 files) included. `--help`, `-h` and a usage error differ only in the header lines. Both jq programs, old and new: 0 differences on 6000 random inputs under jq 1.7.1-apple and 1.8.2. |
| 2   | `lint.sh`, `github-settings.sh` and `qodana.sh` print the same text and exit with the same status, from another directory too | VERIFIED | `--help`, `-h`, `--frobnicate` of `lint.sh` and `github-settings.sh` started from `/`, and the argument error of `qodana.sh`: no difference from `53ccc6fe`. Their tests pass. |
| 3   | The doctor and the Qodana launcher share one choice of the hash tool and each still refuses with its own message | VERIFIED | `scripts/lib/sha256.sh` is the only choice in the scripts (`git grep`). The one-tool and no-tool cases of both tests pass. |
| 4   | The version comparison and the image-store fix lines stand once, and `main` is the only list of checks in `doctor.sh` | VERIFIED | `version_at_least` (one `sort -V`) has four callers, `fixes` is one array used twice, the header holds no list. |
| 5   | The hasher choice and the usage idiom have one owner under `scripts/lib` | VERIFIED | `sha256.sh` and `usage.sed`; no other copy of the `sed -n '2,/^set -euo/p'` idiom is left in the repository. |
| 6   | `shellcheck` passes on every tracked script and no script outside `gradlew` holds a disable directive | VERIFIED | `mise x -- shellcheck $(git ls-files '*.sh')` exits 0. The only `disable` directives are three in `gradlew`; there is no `.shellcheckrc` and no exclude option. |
| 7   | `doctor.sh` judges no repository content | VERIFIED | No check of the upstream records or of the tracked skills is left. `checkUpstreamRecords` and `scripts/lint/claude-tracking.sh` exist as their owners. |
| 8   | Documents that name a moved place follow, and both todos are completed | VERIFIED | Both todos are under `completed/` with `status: completed` and an outcome, unit E13 is marked done, and the comment on `scripts/lib/**` names both new files. No page, workflow or comment names the removed header lists or the old place of `sha256_of`. |

**Score:** 8/8 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts`: 7/7 passed. `verify.key-links`: 5/5 verified.

### Data-Flow Trace (Level 4)

Not applicable: no rendered data. `SHA256_COMMAND` reaches both users (`xargs` in `check_gsd`, `sha256_of` in
`qodana.sh`), and `find_sha256_command` runs before every use.

### Behavioral Spot-Checks

Run on `253f34ae` with `mise x -- /bin/bash <script>` (bash 3.2, macOS).

| Test | Result | Status |
| ---- | ------ | ------ |
| `scripts/test-doctor.sh` | 442 passed, 0 failed | PASS |
| `scripts/test-qodana.sh` | 76 passed, 0 failed | PASS |
| `scripts/test-lint.sh` | 166 passed, 0 failed | PASS |
| `scripts/test-github-settings.sh` | 147 passed, 0 failed | PASS |
| the nine `scripts/lint/test-*.sh` | all passed, 0 failed | PASS |
| `shellcheck` over every tracked `*.sh` | exit 0 | PASS |

The new cases also hold on the old scripts: in a scratch clone of `53ccc6fe` with the two new test scripts,
`test-doctor.sh` reported 440 passed and `test-qodana.sh` 76 passed, 0 failed. The only edit took `sha256.sh`, which
did not exist then, out of the loop over missing libraries. So the cases describe the behaviour of the parent, not of
the new code.

Not run here, by the task's limits: `scripts/lint.sh` and Qodana (the orchestrator runs them). The tests ran on macOS
only; the Linux run of the new cases happens in the Lint job of the pull request.

### Probe Execution

None declared.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| TOOL-03 | SATISFIED | The doctor still verifies the environment and prints the same diagnoses and fixes. |
| CICD-08 | SATISFIED | `shellcheck` passes over every script with no directive outside `gradlew`. |

### Review Questions of ADR-0029, Confirmation

Asked about each whole artifact that the change created or changed (1 one purpose, 2 one owner, 3 links to owners only,
4 name). Records (plan, summary, todos, the work plan note) are not listed.

| Artifact | 1 | 2 | 3 | 4 |
| -------- | - | - | - | - |
| `scripts/lib/sha256.sh` | yes | yes | yes | yes |
| `scripts/lib/usage.sed` | yes | yes | yes | yes |
| `scripts/doctor.sh` | yes | no (W1) | yes | yes |
| `scripts/lint.sh` | yes | no (known, todo) | yes | yes |
| `scripts/github-settings.sh` | yes | yes | yes | yes |
| `scripts/qodana.sh` | no (known, todo) | yes | yes | yes |
| `scripts/lint/harness.sh` | yes | no (W2) | no (known, todo) | yes |
| `scripts/test-doctor.sh` | yes | no (W2) | yes | yes |
| `scripts/test-qodana.sh` | yes | yes | yes | yes |
| `governance/governed-paths.txt` | yes | yes | no (W3) | yes |

The known findings have pending todos: the typos and Vale invocations of `lint.sh`, the schema pin check in
`qodana.sh`, and the header of `harness.sh` that names its users.

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO` or `HACK` in the changed files. None of the findings below blocks the goal.

| Id | File | Finding | Severity | Age |
| -- | ---- | ------- | -------- | --- |
| W1 | `scripts/doctor.sh` | The header restates the split that ADR-0034 owns (Entry point) and its "Diagnose only" rule; the comment above `check_image_store` repeats the value `29.9.0` of `CONTAINERD_STORE_MIN_DOCKER`; the message "mise.toml cannot be read from the repository root, ..." is written in two branches. None is one of the copies that the task names. | Warning | before this task; the header sentence was reworded by it |
| W2 | `scripts/lint/harness.sh`, `scripts/test-doctor.sh` | The split of `EXTRA_ENV` into an array is the same code in two test harnesses. The pending todo about one isolation harness covers the harness, not this line by name. | Info | the duplication is older than the task |
| W3 | `governance/governed-paths.txt` | The reworded comment on `scripts/lib/**` still names the users of `claude-md-sections.sh` and `markdown-links.awk`, although the plan says it no longer lists the scripts that load them. The pending todo about such headers does not list this file. | Info | before this task |
| I1 | `.planning/STATE.md` lines 153 and 188 | Still link both todos under `pending/`. The orchestrator owns the file and updates it after this report. | Info | this task |
| I2 | pending todo "Move the settings-schema pin check out of scripts/qodana.sh" | Its line numbers of `qodana.sh` shifted. A todo cites lines as of its date. | Info | this task |

### Human Verification Required

None.

The question whether a lint check should reject a new `shellcheck disable` directive is the author's and is no gap.

### Gaps Summary

No gaps. The goal holds in the code.

---

_Verifier: Claude (gsd-verifier)_
