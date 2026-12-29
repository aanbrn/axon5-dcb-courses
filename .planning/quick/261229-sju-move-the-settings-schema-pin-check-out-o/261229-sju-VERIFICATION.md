---
phase: quick-261229-sju
verified: 2026-12-29T16:05:30Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".planning/quick/261229-sju-move-the-settings-schema-pin-check-out-o/261229-sju-PLAN.md"
  - ".planning/quick/261229-sju-move-the-settings-schema-pin-check-out-o/261229-sju-SUMMARY.md"
  - "config/json-schemas/claude-code-settings.properties"
  - "docs/adr/0051-vendored-claude-code-settings-schema.md"
  - "docs/tooling.md"
  - "scripts/lint.sh"
  - "scripts/lint/harness.sh"
  - "scripts/lint/settings-schema.sh"
  - "scripts/lint/test-settings-schema.sh"
  - "scripts/qodana.sh"
  - "scripts/test-lint.sh"
  - "scripts/test-qodana.sh"
covered_digest: "v4:sha256:1128e6bf24e543a931cbdc98f8c17b6b3251be6305b821ebfb74a9bb1c089e66"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 7/7
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261229-sju Verification Report

**Goal:** the check that the vendored Claude Code settings schema matches its pin lives in a step of `scripts/lint.sh`,
the Qodana launcher runs the same check and is divided into functions, and the pin names no skill.
**Verified:** 2026-12-29T16:05:30Z, HEAD `a2832731`, base `adc9082c`.
**Status:** passed.
**Re-verification:** Yes, after the fix of the one ADR-0029 finding (commit `a2832731`, which changes only
`scripts/test-qodana.sh`). The results below are from `56d1b5c7` unless they name `a2832731`.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | `lint.sh settings-schema` passes on the tree; the Lint job runs the step without a workflow change | VERIFIED | `lint.sh --skip shell-tests-and-isolation`: 18 of 18 passed. `ci.yml:499` runs `lint.sh --ci --skip zizmor`, which includes the step. No CI run was observed |
| 2 | The step fails with one finding on each damage the launcher refused | VERIFIED | `test-settings-schema.sh`: 57 passed. 39 own damage cases in a scratch copy: the new check and the schema block of `adc9082c` agree on every one. 12 of 12 mutants of the check make its test fail |
| 3 | The launcher still refuses each of these before Docker starts, through the same check | VERIFIED | `test-qodana.sh`: 130 passed, also on `a2832731`. A check and a hasher library planted in the analysed tree were not run; the launcher's own check refused, with no docker call and no `.idea` |
| 4 | Settings, two helpers, then one function per job, called in the old order; other refusals keep message and exit code | VERIFIED | 34 scenarios, old against new launcher on identical projects (output, exit code, docker calls, files), under bash 3.2: no difference outside the schema refusals. The launcher and check tests also pass under bash 5.3. The old body differs from the functions in `main` order only by the replaced schema block and two `local` declarations plus the moved hasher lookup. 16 of 16 mutants make `test-qodana.sh` fail. The test of `56d1b5c7`, which the mutants ran against, also passes 130 on the old launcher |
| 5 | `scripts/qodana.sh` reports zero problems on the final commit | VERIFIED on `3fa92456` (executor's run, not repeated) | The executor's raw Qodana log in the session scratch directory: "analysing the committed HEAD 3fa92456", "0 problem detected", "exit 0". HEAD `a2832731` differs from that commit in `scripts/test-qodana.sh` only; Qodana has not run on it |
| 6 | The pin names no skill; ADR-0051, the tooling page and the skill say the step checks the copy | VERIFIED | Read against the code. `git grep` finds no current text that gives `scripts/qodana.sh` the ownership of the check |
| 7 | Both todos lie in `.planning/todos/completed` with their outcome | VERIFIED | Both read whole; both gone from `pending/`; outcomes match the code |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `scripts/lint/settings-schema.sh` | VERIFIED | mode 100755, run by `lint.sh` and `qodana.sh` |
| `scripts/lint/test-settings-schema.sh` | VERIFIED | mode 100755, 57 cases pass |
| `scripts/qodana.sh` | VERIFIED | functions called by `main` |
| `scripts/test-qodana.sh` | VERIFIED | 130 cases pass |

### Key Link Verification

| From | To | Status |
| ---- | -- | ------ |
| `scripts/lint.sh` (`step_settings_schema`) | `scripts/lint/settings-schema.sh` | WIRED; dropping the step from `STEP_IDS` fails 7 cases of `test-lint.sh` |
| `scripts/qodana.sh` (`check_settings_schema`) | `scripts/lint/settings-schema.sh` | WIRED |
| `scripts/lint/settings-schema.sh` | the pin | WIRED |

Data-flow trace: not applicable, nothing renders data.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Check test | `mise x -- scripts/lint/test-settings-schema.sh` | 57 passed, 0 failed | PASS |
| Launcher test | `mise x -- bash scripts/test-qodana.sh` | 130 passed, 0 failed, on `56d1b5c7` and `a2832731` | PASS |
| Changed test | `mise x -- shellcheck scripts/test-qodana.sh`, on `a2832731` | exit 0 | PASS |
| Lint test | `mise x -- scripts/test-lint.sh` | 177 passed, 0 failed | PASS |
| Lint | `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 18 passed, 0 failed | PASS |

Not rerun: Qodana (see truth 5), Gradle (no Kotlin changed), and the `shell-tests-and-isolation` step, for which the
evidence is the SUMMARY's only (19 steps passed, 32 test files, 2757 cases on `3fa92456`).

Probe execution: none declared.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| CICD-08 | SATISFIED | The pin check is now a lint step that runs locally and in the Lint job |

### ADR-0029 Review Questions

| Artifact | Purpose | One owner | Links | Name | Place |
| -------- | ------- | --------- | ----- | ---- | ----- |
| `settings-schema.sh` and its test | yes | yes | yes | yes | yes: beside the other repository checks under `scripts/lint/`, run by the Lint job and the launcher |
| `qodana.sh` | yes | yes | yes | yes | yes |
| `test-qodana.sh` | yes | yes, one runner since `a2832731` | yes | yes | yes |
| `harness.sh`, `lint.sh`, `test-lint.sh` | yes | yes | yes | yes | yes: `write_settings_schema` beside `write_claude_md` |
| ADR-0051, `docs/tooling.md`, skill, pin, todos, work plan | yes | yes, see remark 1 | yes | yes | yes |

### Anti-Patterns Found

None open. The first verification found two runners in `scripts/test-qodana.sh` with the same `env -i` command
(ADR-0029, question 2). Commit `a2832731` keeps one, `run_launcher`, with the `env -i` sentence in its comment. Its
diff removes the second helper, renames its calls and drops the `PATH` argument that `refused()` passed, so every
case starts the launcher with the same environment as before. No `run_image_stage` is left in the repository's
scripts, docs or skills.

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` or `shellcheck disable` in the changed scripts.

### Remarks, no action needed

1. `claude-code-settings.properties:7-8` says it is "the only place that records the commit and the checksum", while
   `docs/adr/0051-...:41-42` records the first copy's commit, today the same one. The sentence predates the task and
   was only rewrapped.
2. `scripts/qodana.sh:205-208`, the launcher's own "neither sha256sum nor shasum" refusal, is unreachable after the
   schema check and no case reaches it. The plan states this.
3. A schema refusal no longer prints the pinned checksum, only the actual one, followed by one `qodana:` line. Planned.
4. `scripts/test-qodana.sh` is mode 100644 (already so at the base), so it runs as `bash scripts/test-qodana.sh`.
5. `scripts/test-lint.sh:162` now allows any files between `.claude/CLAUDE.md` and `.gitattributes`, because the
   fixture gained `.claude/settings.json`.
6. `.planning/STATE.md:164` and `:180` still link the two closed todos under `pending/`. Many older entries of that list
   dangle the same way at the base.

### Human Verification Required

None.

### Gaps Summary

No gaps. The goal is achieved in the codebase.

---

_Verified: 2026-12-29T16:05:30Z_
_Verifier: Claude (gsd-verifier)_
