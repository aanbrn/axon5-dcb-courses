---
phase: quick-261223-cbc
verified: 2026-12-23T06:38:49Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".github/workflows/ci.yml"
  - ".planning/quick/261223-cbc-share-gsd-installation-facts-and-the-main-checkout-root-in-o/261223-cbc-PLAN.md"
  - ".planning/quick/261223-cbc-share-gsd-installation-facts-and-the-main-checkout-root-in-o/261223-cbc-SUMMARY.md"
  - "docs/tooling.md"
  - "scripts/doctor.sh"
  - "scripts/governance/ask-governed-edit.sh"
  - "scripts/governance/check-pr.sh"
  - "scripts/governance/deny-claude-md-managed-edit.sh"
  - "scripts/governance/test-ask-governed-edit.sh"
  - "scripts/governance/test-deny-claude-md-managed-edit.sh"
  - "scripts/lib/gsd.sh"
  - "scripts/lib/main-checkout.sh"
  - "scripts/lint/claude-md.sh"
  - "scripts/lint/test-claude-md.sh"
  - "scripts/test-doctor.sh"
  - "scripts/test-lint.sh"
covered_digest: "v4:sha256:c82aaecd6c3e0d8c3c8a643da7a50954fe22a8a272377f174e67ca29f78e3c27"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261223-cbc: Share GSD installation facts and the main checkout root, Verification Report

**Goal:** One library under `scripts/lib` (`gsd.sh`, `main-checkout.sh`) holds the GSD installation facts and the main
checkout root for doctor, the claude-md step, the Lint job's GSD fetch step, the governance gate and the two governance
hooks; behaviour unchanged; tests pass; `docs/tooling.md` points at the printed commands; the todo is closed.
**Verified:** 2026-12-23T06:38:49Z, on merge `53e06d40`
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth (PLAN must_haves) | Status | Evidence |
| --- | ----------------------- | ------ | -------- |
| 1 | `gsd.sh` is the one place among scripts and workflows that writes the GSD facts | VERIFIED | `git grep` over `scripts` and `.github` without the tests: the pin file, package, tools path and install command are in `gsd.sh` only. The other hits are `scripts/lint/harness.sh`, the test harness, whose literals are expected values. `claude-md.sh`, `doctor.sh`, the CLAUDE.md hook, `check-pr.sh` and the fetch step source the library. |
| 2 | `main-checkout.sh` is the one place that finds the main checkout root | VERIFIED | `--git-common-dir` and `%/.git` occur only there. `claude-md.sh`, `doctor.sh` and `ask-governed-edit.sh` call `main_checkout_root`. |
| 3 | Existing cases pass unchanged; `test-lint.sh` fetch-step assertions rewritten | VERIFIED | Run with `/bin/bash`: claude-md 124, doctor 443, lint 166, check-pr 165, deny hook 66, edit hook 66, all with 0 failed. The test diffs add cases and fixture copies; only the fetch-step assertions of `test-lint.sh` changed. |
| 4 | A copy that lacks a library never goes on without it | VERIFIED | Cases cover the claude-md step, doctor and both hooks. The gate and the fetch step have no case, so both were run in scratch directories without `gsd.sh`: each printed bash's "No such file or directory" and exited 1. |
| 5 | doctor, the claude-md step and the fetch step accept the same pins | VERIFIED | All three call `gsd_read_pin`; the doctor case "pin of two lines" passes. |
| 6 | Exported `GSD_*` names of the caller reach no child | VERIFIED | `gsd.sh` clears the export of all three; the doctor case that records the `GSD_` variables of the fake `node` passes. |
| 7 | `docs/tooling.md` points at the printed commands, lint and Gradle pass, `lint.sh` and `STATE.md` unchanged, todo closed | VERIFIED | The word diff replaces the copied install command, regeneration command and package. `lint.sh`: 17 passed, 0 failed, `eol` skipped for the uncommitted files of the coordinator. `spotlessCheck checkUpstreamRecords` exit 0. `git diff cbfc78c3 53e06d40` is empty for `scripts/lint.sh`, `.planning/STATE.md` and `governance/`. The todo is in `completed/` with an Outcome that gives a reason for each copy that stays. |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts`: 9/9 passed. `verify.key-links`: 8/8 verified. Both libraries are sourced and their functions and
constants are used, so none is orphaned.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| The new fetch step works | The `run` body of the step, taken from `ci.yml` and run with `bash -e -o pipefail` in a scratch directory, npm 11.19.0 and npm 11.21.3 (Node 26) | exit 0, tarball `opengsd-gsd-core-1.25.0.tgz`, `gsd-tools.cjs` unpacked, `VERSION` 1.25.0 equals the pin | PASS |
| Workflow lint | `actionlint` and `zizmor --offline` on `ci.yml` | exit 0, no findings | PASS |
| The gate fails closed without the library | `check-pr.sh` copied without `../lib` | exit 1 | PASS |

### Observable in CI

The fetch step has not run on a clean runner. The Lint job of the batch pull request is its first run there (Ubuntu,
GNU tar); the replay above ran on macOS. The coordinator reads that run.

### Requirements Coverage

| Requirement | Description | Status | Evidence |
| ----------- | ----------- | ------ | -------- |
| AIDEV-06 | Governance check for governed files | SATISFIED | `check-pr.sh` keeps the pin never exempt; `test-check-pr.sh` 165 passed. |
| AIDEV-07 | GSD installation integrity | SATISFIED | doctor, the step and the fetch step share one pin rule. |
| AIDEV-08 | Ask before governed edits | SATISFIED | Both hooks ask when a library is missing. |
| TOOL-03 | `doctor` verifies the environment | SATISFIED | `test-doctor.sh` 443 passed. |

### The executor's deviation

Accepted. The plan's wording had `main-checkout.sh` name `doctor.sh`, a user of it, and had doctor's comment list the
claude-md step, which doctor does not use. Review question 3 of ADR-0029 asks that no link points back to a user, so
both were right to drop. `GIT_MIN_VERSION` of doctor still names the call and its library, from the user's side. The
rename of `LIBRARY` to `SECTIONS_LIBRARY` is complete (definition and both uses) and fits a hook that loads two
libraries. No must-have depends on either.

### Anti-Patterns Found

| File | Line | Pattern | Severity | Impact |
| ---- | ---- | ------- | -------- | ------ |
| `governance/governed-paths.txt` | 302-307 | The comment above `scripts/lib/**` names the loaders as the lint checks and the hooks and describes neither new library | Warning | Stale since this item. Deferred on purpose (planning decision 13, lane E2 owns the file) to work plan unit D4 item 4, but the pending todo of that rename does not mention it, so only this item's PLAN and SUMMARY record it. |
| `scripts/doctor.sh` | check_gsd | A pin with a second line, leading or trailing spaces or CRLF now fails | Info | The one intended behaviour change (planning decision 4); the claude-md step and CI already rejected such a pin. |
| `scripts/lib/claude-files.sh`, `scripts/lib/claude-md-sections.sh` | headers | Lists of readers | Info | Older than this item and reported by the SUMMARY; not judged here. |

No `TBD`, `FIXME`, `XXX` or `TODO` marker in the changed scripts, workflow or page (the `XXXXXX` hits are `mktemp`
templates).

### Human Verification Required

None. The PLAN holds no `<human-check>` block.

### Gaps Summary

No gaps. The one warning is for the coordinator: fix the `governed-paths.txt` comment once lane E2 releases the file, or
write it into the todo that will edit that file, so it does not depend on a SUMMARY being read.

---

_Verifier: Claude (gsd-verifier)_
