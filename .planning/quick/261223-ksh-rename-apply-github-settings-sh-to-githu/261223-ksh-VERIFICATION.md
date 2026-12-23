---
phase: quick-261223-ksh
verified: 2026-12-23T09:12:37Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/settings.json"
  - ".github/workflows/settings-drift.yml"
  - ".planning/quick/261223-ksh-rename-apply-github-settings-sh-to-githu/261223-ksh-PLAN.md"
  - ".planning/quick/261223-ksh-rename-apply-github-settings-sh-to-githu/261223-ksh-SUMMARY.md"
  - "docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md"
  - "docs/tooling.md"
  - "governance/governed-paths.txt"
  - "scripts/github-settings.sh"
  - "scripts/governance/test-check-pr.sh"
  - "scripts/test-github-settings.sh"
covered_digest: "v4:sha256:99c70079bf06aac594f7c7a15c949d6e2e72ce7e05b2c5f630b9fac4a5fa6132"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261223-ksh Verification Report

**Task goal:** `scripts/github-settings.sh` and its test replace `apply-github-settings.sh` and its test. The script
prints its header as its usage text and holds one section array, the drift workflow holds no section list, every current
citation names the new script, the three modes behave as before and the todo is closed with an Outcome.
**Verified:** 2026-12-23T09:12:37Z, worktree at `7e4a96f2`
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | The three modes read, write, print and exit as before; only the usage text, the error prefix and the unknown-section tail differ | VERIFIED | The script of `main` and the new script ran over the same 42 invocations against the fake `gh`, with arguments, exit code, output, call log and request bodies recorded. The only differing lines are the prefix, the usage text and the unknown-section message |
| 2   | `--help` and a usage error print the header plus `Sections:`, and there is no second usage text | VERIFIED | `scripts/github-settings.sh` `usage()` prints its own header; the heredoc is gone; the help, usage-error and one-usage gates pass |
| 3   | The section names are written once, and neither the header nor the workflow lists them | VERIFIED | `readonly SECTIONS=(ruleset repository security)` is read by `add_only`, `sections_label` and `compute_deltas`; no other line of the script or the workflow lists the three |
| 4   | The drift job passes one `--only` per recorded name, none for an empty or blank variable, calls nothing without the token and triggers on the new path | VERIFIED | Dry run of the step's `run:` body against a stub (unset, blank, set, no token); push path is `scripts/github-settings.sh` |
| 5   | The script is governed and its test is not | VERIFIED | Gate test 165 passed, both boundary lines present; `checkClaudeAskRules` passed with `--rerun-tasks` |
| 6   | The renamed test passes 147 cases, starts the script with `env -i` and an allowlist `PATH`, and covers the usage text and every mode | VERIFIED | Run under `env -i` with `/bin/bash`: 147 passed, 0 failed. The script of the test has one start site, `run_script` |
| 7   | No current tracked file names the old script, ADR-0037 has its dated note, the doctor todo names the third user, the todo is completed with an Outcome, STATE.md is untouched, lint and Gradle pass | VERIFIED | `git grep` outside the planning history finds nothing; full lint 18 steps passed; Gradle list `BUILD SUCCESSFUL` |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

Truth 6 note: 132 of the 133 old cases are kept verbatim (with the renamed script name). The old `--help` assertion is
replaced by a stricter one, as block T5 of the plan says, and 15 cases are new in total.

### Required Artifacts and Key Links

`verify.artifacts`: 7/7 passed. `verify.key-links`: 5/5 verified. The four task commits exist.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Renamed shell test | `env -i ... /bin/bash scripts/test-github-settings.sh` | 147 passed, 0 failed | PASS |
| Old test against old script (baseline) | same, on the two files of `main` | 133 passed, 0 failed | PASS |
| Governance gate test | `env -i ... /bin/bash scripts/governance/test-check-pr.sh` | 165 passed, 0 failed | PASS |
| All lint steps, actionlint and zizmor included | `mise x -- scripts/lint.sh` | 18 steps, 18 passed | PASS |
| Ask rules and ADR shape | `./gradlew checkClaudeAskRules checkAdrs --rerun-tasks` | BUILD SUCCESSFUL | PASS |
| Plan's Gradle list | `checkClaudeAskRules checkAdrs checkToolingInventory spotlessCheck` and both architecture suites | BUILD SUCCESSFUL | PASS |

No command ran against live GitHub.

### Verify Gates of the Plan

The three `<automated>` blocks were run in a scratch clone at their own commits (`7e09f214`, `d970b323`, `3353d5a8`).
Each baseline exits 0. One mutation at a time was then applied: 18 for Task 1, 17 for Task 2 and 23 for Task 3, baselines
included. Every mutation made its block exit non-zero with a `FAIL` line, so the gates fail closed. The `lint.sh` and
Gradle gates were exercised with a stub `mise`; the real runs are in the table above.

One gate is weak on its own but covered: "one usage" compares two strings that would both be empty if the script were
missing (by reading, not mutated). The help-text checksum gate of the same block fails in that case.

### Requirements Coverage

| Requirement | Description | Status | Evidence |
| ----------- | ----------- | ------ | -------- |
| GH-06 | Repository security settings and `main` ruleset | SATISFIED (unchanged) | The same script declares, applies and checks them, with identical calls |
| GH-07 | Repository merge settings for the GSD workflow | SATISFIED (unchanged) | Same as above |

### Anti-Patterns Found

None. No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` or placeholder in the added lines or the changed scripts.

### Human Verification Required

None.

### Notes for the Orchestrator (not gaps)

- `.planning/STATE.md:210` still lists the todo as pending and links its removed pending path. The plan leaves this
  entry to the orchestrator.
- The pull request changes governed paths, so it needs the `governance-approved` label.
- `261223-ksh-SUMMARY.md` is still untracked.

---

_Verified: 2026-12-23T09:12:37Z_
_Verifier: Claude (gsd-verifier)_
