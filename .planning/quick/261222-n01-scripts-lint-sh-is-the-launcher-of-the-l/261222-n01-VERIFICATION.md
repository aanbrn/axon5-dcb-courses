---
phase: quick-261222-n01
verified: 2026-12-22T13:55:47Z
status: passed
score: 11/11 must-haves verified
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 10/11
  gaps_closed:
    - "No rule is restated beside its owner (ADR-0029, rule 2)"
  gaps_remaining: []
  regressions: []
covered_files:
  - ".claude/settings.json"
  - ".github/workflows/ci.yml"
  - ".planning/quick/261222-n01-scripts-lint-sh-is-the-launcher-of-the-l/261222-n01-01-SUMMARY.md"
  - ".planning/quick/261222-n01-scripts-lint-sh-is-the-launcher-of-the-l/261222-n01-02-PLAN.md"
  - ".planning/quick/261222-n01-scripts-lint-sh-is-the-launcher-of-the-l/261222-n01-PLAN.md"
  - ".planning/quick/261222-n01-scripts-lint-sh-is-the-launcher-of-the-l/261222-n01-SUMMARY.md"
  - "docs/adr/0028-generated-claude-md-sections.md"
  - "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
  - "docs/adr/0036-one-lint-script-for-local-and-ci-runs.md"
  - "docs/tooling.md"
  - "governance/governed-paths.txt"
  - "scripts/governance/deny-claude-md-managed-edit.sh"
  - "scripts/governance/test-check-pr.sh"
  - "scripts/lib/claude-files.sh"
  - "scripts/lib/claude-md-sections.sh"
  - "scripts/lint.sh"
  - "scripts/lint/claude-md-citations.sh"
  - "scripts/lint/claude-md.sh"
  - "scripts/lint/claude-tracking.sh"
  - "scripts/lint/harness.sh"
  - "scripts/lint/latin-script.sh"
  - "scripts/lint/link-cycles.sh"
  - "scripts/lint/renovate-notes.sh"
  - "scripts/lint/shell-tests.sh"
  - "scripts/lint/skill-mapping.sh"
  - "scripts/lint/test-claude-md-citations.sh"
  - "scripts/lint/test-claude-md.sh"
  - "scripts/lint/test-claude-tracking.sh"
  - "scripts/lint/test-latin-script.sh"
  - "scripts/lint/test-link-cycles.sh"
  - "scripts/lint/test-renovate-notes.sh"
  - "scripts/lint/test-shell-tests.sh"
  - "scripts/lint/test-skill-mapping.sh"
  - "scripts/test-lint.sh"
covered_digest: "v4:sha256:617342f2463488e0b55aa2584d0b1abbe21c75994ffe8a74a760e84bbe9791b0"
---

# Quick task 261222-n01 Verification Report

**Goal:** `scripts/lint.sh` is only a launcher (select, resolve tools, run, report), every repository check lives in its
own script under `scripts/lint/` with its own test, the Lint job installs what `scripts/lint.sh --print-tools` prints,
the governance entries, `docs/tooling.md` and the ADRs say where the checks live, no shell test case is lost but the one
replaced case, and no rule is restated beside its owner.

**Verified:** 2026-12-22T13:55:47Z, branch `gsd/phase-4-lint-launcher`, HEAD `05afcf13`, base `abf12bee`
**Status:** passed
**Re-verification:** Yes, after the fix of the one gap found at `12a673bb`

## Goal Achievement

### Observable Truths

Truths 1 to 10 were verified in full at `12a673bb`. The later commits change only comments: `bcc55018` closed the gap in
five shell files, and `3e92db98` and `05afcf13` reflowed the headers of `scripts/test-lint.sh` and
`scripts/lint/shell-tests.sh` with the same words in the same order. So truths 1 to 10 got a regression check: the diffs,
the full lint with its shell tests and the case comparison.

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | The eight checks run from their own executable scripts under `scripts/lint/`, each with its test, and print what the base launcher printed | VERIFIED | At `12a673bb`: identical output of the base and the current `lint.sh` for the eight non-`shell-tests` steps of the plans' comparison. No statement changed since |
| 2 | `lint.sh` is only a launcher | VERIFIED | At `12a673bb`, read in full. Since then only one comment line was removed |
| 3 | No base case is lost but the replaced one | VERIFIED | At `bcc55018`: base 534 cases, current 555. At `05afcf13`, the full lint log again holds every base case name but `print-tools equals the install_args of the Lint job, word for word and in order` |
| 4 | A one-line mutation of each moved check fails its test | VERIFIED | Own mutations at `12a673bb` for all eight checks, the launcher status, the renovate status and the `ci.yml` wiring |
| 5 | The claude-md check is six named functions called in the old order | VERIFIED | Unchanged |
| 6 | The Lint job installs what `--print-tools` prints, read before the mise action, failing on an empty list | VERIFIED | Unchanged; `test-lint.sh` passes |
| 7 | The header of `lint.sh` holds no step list and no pointer to a page for its fallbacks | VERIFIED | Unchanged |
| 8 | An edit under `scripts/lint/` asks first and needs the `governance-approved` label | VERIFIED | Unchanged; `test-check-pr.sh` 178 passed |
| 9 | The tooling page, the ADRs, the governed list and the library headers say where checks and tests live; the todo is completed | VERIFIED | Unchanged |
| 10 | `mise x -- scripts/lint.sh` passes every step | VERIFIED | Rerun at `05afcf13`: 17 steps, 17 passed, 0 failed, 0 skipped, 0 partial (`shell-tests` 334 s) |
| 11 | No rule is restated beside its owner | VERIFIED | The three headers read in full: each condition is now stated once, and the facts of the removed paragraphs are all still there. The standalone renovate comment of `lint.sh` is gone |

**Score:** 11/11 truths verified (0 present, behavior-unverified)

### Advisory (New Scope, Unevidenced)

None.

### Key Link Verification

| From | To | Status | Details |
|------|----|--------|---------|
| `scripts/lint.sh` | the eight scripts under `scripts/lint/` | WIRED | `run_check <name>`; both renovate statuses kept |
| check scripts | `scripts/lib/claude-files.sh`, `claude-md-sections.sh` | WIRED | Sourced from `../lib/` beside the script |
| `ci.yml` | `scripts/lint.sh --print-tools` | WIRED | `steps.lint-tools.outputs.tools` into `install_args` |
| `shell-tests` step | `scripts/lint/test-*.sh` | WIRED | The pattern `scripts/*/test-*.sh` covers them |

### Behavioral Spot-Checks

At `05afcf13` the tests ran inside the `shell-tests` step of the full lint, which passed with no failed case and no
segmentation fault. The counts per test file below are those of the separate runs at `bcc55018`.

| Command | Result | Status |
|---------|--------|--------|
| `bash scripts/test-lint.sh` | 163 passed, 0 failed | PASS |
| `scripts/lint/test-claude-md-citations.sh` | 20 passed | PASS |
| `scripts/lint/test-claude-md.sh` | 119 passed | PASS |
| `scripts/lint/test-claude-tracking.sh` | 36 passed | PASS |
| `scripts/lint/test-latin-script.sh` | 52 passed | PASS |
| `scripts/lint/test-link-cycles.sh` | 68 passed | PASS |
| `scripts/lint/test-renovate-notes.sh` | 34 passed | PASS |
| `scripts/lint/test-shell-tests.sh` | 25 passed | PASS |
| `scripts/lint/test-skill-mapping.sh` | 38 passed | PASS |
| `scripts/governance/test-check-pr.sh` | 178 passed | PASS |

The Gradle checks (`checkClaudeAskRules checkAdrs checkToolingInventory`) passed at `12a673bb`, and none of their inputs
changed. Probe execution: none declared.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| CICD-08 | SATISFIED | Truths 1 to 4, 6, 10 |
| AIDEV-03 | SATISFIED | `claude-tracking` moved, its test passes |
| AIDEV-06 | SATISFIED | Truth 8 |
| AIDEV-08 | SATISFIED | Truth 8 |
| DOC-03 | SATISFIED | Truth 9 |

### Anti-Patterns Found

No `TBD`, `FIXME` or `XXX` marker was added. Observations that do not block:

| Item | Severity | Note |
|------|----------|------|
| `.planning/STATE.md` still links the todo with its `pending/` path | Info | The record step rebuilds the list |
| Pending todos cite line numbers of `lint.sh` for code that moved | Info | Re-point them when each is picked up |
| The Lint job has not run on GitHub, because nothing is pushed | Info | The required check of the pull request covers it |

### Human Verification Required

None.

### Gaps Summary

No gaps. The one gap of the first verification, three script headers that stated their check twice and a repeated
comment in `lint.sh`, is closed by `bcc55018`. The two unwrapped comment lines noted after that fix are wrapped by
`3e92db98` and `05afcf13`.

---

_Verified: 2026-12-22T13:55:47Z_
_Verifier: Claude (gsd-verifier)_
