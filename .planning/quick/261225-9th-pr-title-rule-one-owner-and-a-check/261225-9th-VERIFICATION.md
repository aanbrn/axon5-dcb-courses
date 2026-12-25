---
phase: quick-261225-9th
verified: 2026-12-25T01:19:52Z
status: human_needed
score: 6/7 must-haves verified
covered_files:
  - ".claude/skills/merge-pull-request/SKILL.md"
  - ".claude/skills/ship-pull-request/SKILL.md"
  - ".github/CONTRIBUTING.md"
  - ".github/workflows/governance.yml"
  - ".planning/quick/261225-9th-pr-title-rule-one-owner-and-a-check/261225-9th-PLAN.md"
  - ".planning/quick/261225-9th-pr-title-rule-one-owner-and-a-check/261225-9th-SUMMARY.md"
  - "docs/adr/0049-pull-request-titles-in-the-conventional-commits-form.md"
  - "renovate.json5"
  - "scripts/governance/check-pr-title.sh"
  - "scripts/governance/test-check-pr-title.sh"
covered_digest: "v4:sha256:ceca3a532905d646f6c455514b9a03f9d4240ff757d7b2321e78d66e6024282a"
behavior_unverified: 1
overrides_applied: 0
behavior_unverified_items:
  - truth: "The governance job runs check-pr-title.sh on every pull request event it takes, also after a failed earlier step, and a new title runs the check again"
    test: "Open the pull request of this branch with the planned title and read the log of its governance run"
    expected: "The step `Check the pull request title` prints `governance: the pull request title starts with an allowed Conventional Commits type`, also on the first run, where `Check the governed files` fails for the missing `governance-approved` label"
    why_human: "The step ordering, `!cancelled()` and the `edited` event are GitHub Actions behaviour that no local test exercises, and no pull request exists yet"
human_verification:
  - test: "Open the pull request with the title `ci(governance): check that every pull request title starts with a Conventional Commits type (quick task 261225-9th)` and read the governance run log. Optionally, retitle it once to a typeless title and back."
    expected: "The title step runs and passes, also when the governed-files step fails before the label is added. With the optional retitle, `governance-success` fails on the typeless title and passes again on the restored one, each through a new run of the `edited` event."
    why_human: "The behaviour exists only on GitHub. The proof line of the todo (the check runs on the pull request that adds it) cannot be met before that pull request exists."
---

# Quick task 261225-9th: pull request title rule, one owner and a check. Verification report

**Goal:** Work plan unit D7. The title rule has one owner (ADR-0049) and a tested check in the governance path, other
places cite the owner, and the todo is completed.
**Verified:** 2026-12-25T01:19:52Z, on branch `gsd/phase-4-d7-pr-title-rule` at 525f31a8, the ADR-0049 wording fix re-checked at 5b54aa5f
**Status:** human_needed
**Re-verification:** No, initial verification

## Goal Achievement

The goal is met in the codebase. The one open point is the run of the new step on GitHub, which needs the pull request.

### Observable Truths

| # | Truth (from the PLAN must_haves, shortened) | Status | Evidence |
| - | ------------------------------------------- | ------ | -------- |
| 1 | The governance job runs the check as its last step, also after a failed step, with the title only in `env`; a new title runs it again | PRESENT_BEHAVIOR_UNVERIFIED | `.github/workflows/governance.yml`: the step is last, `if: ${{ !cancelled() }}`, one env key `PR_TITLE`, `types` holds `edited`, `governance-success` needs `governance`; actionlint and zizmor pass. Runtime behaviour not exercised. |
| 2 | The listed titles pass and fail as stated | VERIFIED | Test run: 29 passed, 0 failed. Own probes: 111 of 112 Renovate pull request titles of this repository pass; the one failure is `Configure Renovate - autoclosed`, the onboarding pull request from before the configuration. |
| 3 | The test starts the script with `env -i` and a PATH that links only bash, and fails on a broken pattern or a printed title | VERIFIED | `test-check-pr-title.sh` under `/bin/bash`. Own mutations: anchor dropped fails the revert case, `perf` dropped fails the perf case, a printed title fails 28 cases, the workflow-command case among them. |
| 4 | ADR-0049 is the one owner; the other places cite it | VERIFIED | `git grep` for the backticked type list outside `.planning/` finds ADR-0049 only. CONTRIBUTING step 5, both skills, the script header, the workflow header and `renovate.json5` cite it. |
| 5 | merge-pull-request tells the session to retitle with `gh pr edit` and why a rerun does not help | VERIFIED | The new bullet in "Until the pull request merges". `/gsd-ship` does title `Phase <N>: <name>` (`.claude/gsd-core/workflows/ship.md`, line 392). |
| 6 | The `renovate.json5` comment is corrected and the settings are unchanged | VERIFIED | The non-comment lines equal those at 58b5f183. |
| 7 | Todo completed; no STATE.md commit; exactly the planned files; full lint, `checkAdrs`, `spotlessCheck` and both architecture suites pass | VERIFIED | The todo is in `completed/` with an Outcome. The item commits, the later wording fix 5b54aa5f included, touch the ten planned paths and not STATE.md. All 18 lint steps passed (two runs, 5 and 13 steps). The Gradle command ended BUILD SUCCESSFUL; the two architecture test tasks came from the build cache. |

**Score:** 6/7 truths verified (1 present, behavior-unverified)

### Required Artifacts and Key Links

`verify.artifacts`: 9 of 9 passed. `verify.key-links`: 6 of 6 verified. Both new scripts are tracked at mode 100755.
The new test is picked up by the `shell-tests-and-isolation` step, which passed. No data-flow trace applies.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| New test | `/bin/bash scripts/governance/test-check-pr-title.sh` | 29 passed, 0 failed | PASS |
| Other governance tests | each `scripts/governance/test-*.sh` | 64, 170, 12, 165, 67, 45, 25, 39 passed, 0 failed | PASS |
| Requested lint steps | `mise x -- scripts/lint.sh shell-tests-and-isolation actionlint zizmor vale typos` | 5 passed | PASS |
| Unset title fails closed | script started without `PR_TITLE` | exit 1, names `PR_TITLE` | PASS |
| Edge titles | leading space, two spaces after the colon, two scopes, a type only on a second line | exit 1 | PASS |

Probe execution: not applicable, the item declares no probe.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| GH-07 | SATISFIED | Squash title is the pull request title (`.github/repository-settings.json`), and it is now checked for a type. |
| GH-05 | Partly, stays Pending | Only the pull request title check is brought forward; Phase 12 owns the commit message check and release-please. |

### Cohesion (ADR-0029)

No file of the branch restates the type list outside ADR-0049, apart from the declaration that implements it
(`TYPES` in the script) and the test cases that pin it, which the Confirmation of the ADR names. Small overlaps, each
next to a citation: the failure message of the script repeats the form for the reader of the log, the Renovate title
types appear in ADR-0049 and in the `renovate.json5` comment, and the rerun fact appears in the ADR, the script message
and the skill. CONTRIBUTING no longer lists the types.

### Judgment on the harness deviation (planning decision 14)

The SUMMARY lists four deviations, not three; the harness one is number 4. **Accepted, not a gap.**

- The new test does add one more copy of the `env -i` setup and the `run_case` shape, so strictly the "no" grows with
  this change. The plan itself ordered that shape (block B, modelled on `test-check-branch-name.sh`).
- The fix is a shared harness across the shell tests. It is already owned by the pending todo "Give the shell tests
  one isolation harness and reject an inherited PATH",
  `.planning/todos/pending/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md` (size L), created
  before this item, whose end state is that every shell test starts its scripts through one harness. Building it here
  would exceed the planned paths and change the sibling tests.
- The new test passes no inherited `PATH`, the fault that todo lists for the older tests.
- The SUMMARY does not name that todo; citing it would show that the "no" is tracked.

### Anti-Patterns Found

None open.

One warning of the first pass is closed by 5b54aa5f. ADR-0049 said that the nine types are those of the contributing
guide and of the `type:` labels, which was false once the guide cited the ADR instead of listing them. The sentence now
reads "The nine types match the `type:` labels in `.github/labels.yml` (GH-11), and every typed subject on `main` uses
one of them." `.github/labels.yml` holds exactly those nine labels. After the fix the lint steps editorconfig, typos,
vale, latin-script, link-cycles, link-anchors and claude-md-citations pass, and so do `checkAdrs`, `spotlessCheck` and
both architecture suites.

No debt markers in the changed files.

### Human Verification Required

#### 1. The new step on the real pull request

**Test:** Open the pull request with the planned title and read the governance run log. Optionally retitle it once to a
typeless title and back.
**Expected:** The title step runs and passes, also on the run where the governed-files step fails for the missing
label. With the retitle, the required context fails and then passes, each through a new run.
**Why human:** GitHub Actions behaviour, and no pull request exists yet.

### Notes for shipping

- `origin/main` has moved to b2931398. No file overlaps with this branch.
- `261225-9th-SUMMARY.md` is still untracked.
- The pull request touches governed paths and needs the `governance-approved` label.

---

_Verified: 2026-12-25T01:19:52Z_
_Verifier: Claude (gsd-verifier)_
