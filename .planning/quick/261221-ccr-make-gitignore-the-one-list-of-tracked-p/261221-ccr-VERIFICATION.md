---
phase: quick-261221-ccr
verified: 2026-12-21T00:00:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - .gitignore
  - .planning/quick/261221-ccr-make-gitignore-the-one-list-of-tracked-p/261221-ccr-PLAN.md
  - .planning/quick/261221-ccr-make-gitignore-the-one-list-of-tracked-p/261221-ccr-SUMMARY.md
  - scripts/doctor.sh
  - scripts/lint.sh
  - scripts/test-doctor.sh
  - scripts/test-lint.sh
covered_digest: "v4:sha256:ab90651e872a01bd2542e08cc99ded76fdcf3afa2648d0d62555e3fb763a5eea"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261221-ccr: Make .gitignore the one list of tracked project skills - Verification Report

**Goal:** the set of tracked project skills is written once (the exceptions of `.gitignore`); a `scripts/lint.sh` step fails on untracked files under `.claude/skills/` and on a tracked skill directory without `SKILL.md`, naming the directory and the fix; doctor loses the check and its tests; the citing documents point to the new owner; the todo is closed.
**Verified:** 2026-12-21
**Status:** passed
**Re-verification:** No, initial verification

## Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | `claude-tracking` passes on the clean tree and fails, naming path and fix, on an untracked file under `.claude/skills/` (gsd- aside), a tracked skill dir without `SKILL.md`, and a force-added file ignored by `.gitignore` | VERIFIED | `step_claude_tracking` / `claude_tracking_check` in `scripts/lint.sh:358-457`. I planted `.claude/skills/planted-probe/SKILL.md`, `.claude/skills/gsd-probe/SKILL.md` and `.claude/skills/reconcile-knowledge/extra.md` on the real tree. The step exited 1 and named `.claude/skills/planted-probe` and `.claude/skills/reconcile-knowledge` (file `extra.md`), each with a "commit them ... or delete them" fix line. The `gsd-probe` directory was not named. After removal the step passed again. The 12 fixture cases in `scripts/test-lint.sh:1212-1355` cover all three checks, and `shell-tests` ran them green inside the full lint. |
| 2   | The verdict depends only on the index and the repository's own `.gitignore` files | VERIFIED | The step uses `--exclude-per-directory=.gitignore` and never `--exclude-standard` (`lint.sh:394-397`). On the real tree I added the planted path to `.git/info/exclude`, and the step still failed naming it (I removed the line afterwards). Test case `claude-tracking-machine` sets both `.git/info/exclude` and `core.excludesFile` and asserts the same verdict. |
| 3   | CI Lint job runs the step with no workflow change, and `--list` places `claude-tracking` directly before `claude-md` | VERIFIED | `STEP_IDS` in `lint.sh:57-58` has `claude-tracking` right before `claude-md`. The CI job runs `lint.sh --ci --skip zizmor`, which runs every step but zizmor. `test-lint.sh` counts (15 steps, 14 under `--skip zizmor`) were updated and pass. `.github/workflows` is unchanged in the diff. |
| 4   | `doctor.sh` has no claude-tracking check and `test-doctor.sh` has no case for it; both run green | VERIFIED | `git diff c910c1f1 HEAD -- scripts/doctor.sh` removes the function, its comment and its call in `main`, and the header mention. `grep` finds no `claude-tracking` in either script. `bash scripts/test-doctor.sh`: 435 passed, 0 failed. `bash scripts/doctor.sh --ci` (Docker running): `summary: 7 ok, 3 warn, 0 fail, 10 skip`. |
| 5   | The set of tracked project skills is written once; no `.gitignore` comment and no other check names a project skill list | VERIFIED (minor note below) | `grep -n -i "skill\|verify-touched\|spike-findings\|dynamic-consistency" scripts/doctor.sh scripts/lint.sh` shows no skill name list. The skill-name list comment in `.gitignore` was replaced by "the other project skills that it admits". The `ADR-0043` and AIDEV-02 lines still record the admission. Note: one single-name comment remains above the `dynamic-consistency-boundaries` exception ("the vendored dynamic-consistency-boundaries skill of AxonIQ/AxonFramework"). It is one name next to its own exception line (vendored, not a project skill) and it pre-dates this task. It is not a list, so I did not fail the truth. |
| 6   | Every place that stated the doctor check as current now cites the `claude-tracking` step of `scripts/lint.sh`, and the edited ADRs carry 2026-12-21 and an update note | VERIFIED | Diffs checked: `docs/tooling.md` (steps bullet "Fifteen", vendored-skill bullet, Tracked Claude Code files section, doctor bullets), ADR-0014 (tracked files, two Controls, Confirmation; date 2026-12-21; dated note), ADR-0034 (list of checks, dated note, date), ADR-0043 (Controls, Confirmation, dated note, date), reconcile-knowledge step 4, AIDEV-03 line. The remaining `allow-list of scripts/doctor.sh` hit (ADR-0014 line 253) sits in an older dated update note, which is history and is followed by the new note at line 265. |
| 7   | The todo is in `todos/completed/` with an Outcome section and STATE.md Pending Todos no longer lists it | VERIFIED | The renamed file is tracked with `completed:`/`status:` front matter and an `## Outcome` section. `STATE.md` lost exactly its line. The pending count (132 files) matches the 132 listed lines. |

**Score:** 7/7 truths verified, 0 behavior-unverified.

## Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `scripts/lint.sh` | VERIFIED | step, helpers, `GSD_SKILL_PREFIX` and `CLAUDE_SKILLS_DIR` constants; the `claude-md` skill loop reads `GSD_SKILL_PREFIX` too, so the prefix is written once (`lint.sh:81`, `:409`, `:627`). |
| `scripts/test-lint.sh` | VERIFIED | 12 fixture cases with the real git; `run_lint` starts the script under `env -i` with an explicit allowlist (`HOME`, `PATH`, `TMPDIR`, `LINT_ROOT`, `GIT_CONFIG_GLOBAL`, `GIT_CONFIG_NOSYSTEM`). The `shell-tests` step enforces the Build Rule and passed. |
| `.gitignore` | VERIFIED | exceptions kept, comments point to ADR-0014/ADR-0043 and the step. |
| `docs/tooling.md` | VERIFIED | contains "Fifteen, in this order". |

## Key Link Verification

| From | To | Status | Details |
| ---- | -- | ------ | ------- |
| `.gitignore` | `scripts/lint.sh` | WIRED | `--exclude-per-directory=.gitignore` at `lint.sh:394`. |
| `scripts/lint.sh` | CI workflow | WIRED | `STEP_IDS` includes the step; `--ci --skip zizmor` runs it. |
| `scripts/test-lint.sh` | `scripts/lint.sh` | WIRED | `run_lint ... claude-tracking` under `env -i`. |
| reconcile-knowledge step 4 | `.gitignore` / step | WIRED | step 4 names the `.gitignore` exception as the one list and the `claude-tracking` step as its check. |

## Behavioral Spot-Checks and Commands Run

| Check | Command | Result |
| ----- | ------- | ------ |
| Whole lint | `mise x -- scripts/lint.sh` | `lint summary: 15 steps, 15 passed, 0 failed` |
| Doctor tests | `bash scripts/test-doctor.sh` | 435 passed, 0 failed |
| Doctor CI | `bash scripts/doctor.sh --ci` | 7 ok, 3 warn, 0 fail, 10 skip |
| Gradle | `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory --console=plain` | BUILD SUCCESSFUL |
| Planted probe (real tree) | plant untracked skill dir, extra file in a tracked skill, a gsd- dir, and a machine-level exclude | step fails naming the two non-gsd paths with fix lines; clean again after removal (`git status` shows only the untracked SUMMARY.md) |

## ADR-0029 review of the touched files as a whole

- Single owner per rule: list of tracked paths = `.gitignore`; check = `claude-tracking` step; what doctor checks = ADR-0034; admission = ADR-0043. Each document cites the owner instead of restating the list. Verified in the diffs above.
- Cohesion: the step sits next to `claude-md`, the other step that reads git's view of `.claude/skills/`. The two overlap on an untracked `SKILL.md` (accepted in the plan, decision 5) and share the `GSD_SKILL_PREFIX` constant. `scripts/lint.sh` stays one large file, owned by the D2 split todo, as the plan says.
- Coupling: the step needs only git (no JVM, no mise tool, no GSD install), and no skill name appears in code.

## Anti-Patterns Found

None blocking. No TBD/FIXME/XXX markers in the touched scripts' new code. No suppressions or `shellcheck disable` added in the new step (shellcheck step passed).

## Findings (non-blocking)

| Severity | Finding |
| -------- | ------- |
| Info | `.gitignore` still has one comment naming `dynamic-consistency-boundaries` above its own exception line. It is a single vendored skill, not a list, and pre-dates the task. Drop the name for full strictness if you want the comments to name no skill at all. |
| Info | `.planning/todos/pending/2026-12-20-rename-the-verify-touched-modules-skill-to-verify-before-com.md` still says "the doctor allow-list and its test (or the one list that ... leaves)" and names `scripts/test-doctor.sh` in its verification line. The plan said not to edit it and told the orchestrator in the SUMMARY; the unit C2 planner should read it with the new owner in mind (edit `.gitignore`, `ADR-0043`, AIDEV-02, and run `scripts/test-lint.sh`). |
| Info | ADR-0014 now has a few short wrapped lines (for example before "`REUSE.toml` resolves ...") from the edit. Prettier accepts them (`spotlessCheck` passed), so this is cosmetic only. |

## Gaps Summary

No gaps. Every claim of the plan was checked against the code and the commands, and the planted probe on the real tree behaved as required.

---

_Verified: 2026-12-21_
_Verifier: Claude (gsd-verifier)_
