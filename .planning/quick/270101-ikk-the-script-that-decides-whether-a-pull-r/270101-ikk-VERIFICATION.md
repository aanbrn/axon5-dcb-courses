---
phase: quick-270101-ikk
verified: 2027-01-01T07:18:22Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/skills/update-dependencies/SKILL.md"
  - ".github/workflows/governance.yml"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/CONVENTIONS.md"
  - ".planning/codebase/INTEGRATIONS.md"
  - ".planning/codebase/STRUCTURE.md"
  - ".planning/codebase/TESTING.md"
  - ".planning/quick/270101-ikk-the-script-that-decides-whether-a-pull-r/270101-ikk-PLAN.md"
  - ".planning/quick/270101-ikk-the-script-that-decides-whether-a-pull-r/270101-ikk-SUMMARY.md"
  - ".planning/todos/completed/2026-12-23-rename-check-pr-sh-after-the-governed-file-rule-it-holds.md"
  - "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
  - "docs/adr/0018-qodana-profile-and-axon-framework-plugin.md"
  - "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
  - "renovate.json5"
  - "scripts/governance/check-governed-files.sh"
  - "scripts/governance/test-check-governed-files.sh"
  - "scripts/governance/test-governed-paths.sh"
  - "scripts/governance/test-list-pr-files.sh"
covered_digest: "v4:sha256:98138145a1565e6a5c9457cb5bb3f17e3e74cfce425dc139013683a2e86c0927"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 270101-ikk: Verification Report

**Goal:** the script that applies the label rule for governed files is renamed from `scripts/governance/check-pr.sh` to
`scripts/governance/check-governed-files.sh`, with its test, and every live text follows.

**Verified:** 2027-01-01T07:18:22Z
**Status:** passed
**Re-verification:** No, initial verification

**Checked on:** HEAD `609ab698` (the merge of executor commit `bd60a623` into plan commit `7b47cb7b`).
`git diff bd60a623 HEAD` is empty. The only uncommitted file was the SUMMARY.

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | A governed file still fails without the `governance-approved` label and passes with it; the test passes the same 172 cases; the script text is the old one except for the name of its temporary file | VERIFIED | Test run: `172 passed, 0 failed`. `diff` of `git show 7b47cb7b:` of both old files, names substituted, against the new files: no output. Modes stay 100755. The new script on the file list of `origin/main...HEAD` exits 1 without the label and names the eight governed paths, and exits 0 with it |
| 2   | The governance workflow runs the new script, and every script it names exists and is executable | VERIFIED | `governance.yml:56`. The four `run: scripts/...` lines (49, 56, 65, 72) name tracked files of mode 100755 |
| 3   | Every live text has the new name | VERIFIED | Full diff read. New name in the scripts, the workflow, `renovate.json5`, the skill, five map documents, `.claude/CLAUDE.md:124` and the text of ADR-0015, ADR-0018, ADR-0041 |
| 4   | The old name is left only in records | VERIFIED | Case-insensitive `git grep` for `check-pr`, `check_pr`, `checkpr`: outside records only `check-pr-title.sh`, its test, ADR-0049 and `checkPrTemplate` (other things), `STATE.md:120,122,530` (history lines), `STATE.md:163` (Pending Todos, orchestrator's step), the pending todo on the isolation harness (quick task 270101-ikl) and ADR notes. No ADR has the old name above `## More Information` |
| 5   | ADR-0015, ADR-0018, ADR-0041 have a dated note and a new date; ADR-0003 is unchanged | VERIFIED | Notes at `0015:289`, `0018:269`, `0041:118`, each with the day of its `date` field. ADR-0003 has no diff against `7b47cb7b` or `12855039` |
| 6   | `renovate.json5` differs in comment lines only, and Renovate extracts and proposes the same | VERIFIED | Changed lines are `//` lines only. Own extract dry run: 63 files, 185 dependencies, stats equal to the run before the change. Lookup: compared the executor's `lookup.log` with its `before.log`, no difference; the lookup was not run again |
| 7   | The todo is closed with its Outcome, and no pending copy is left | VERIFIED | Completed copy has `status: completed`, `completed: 2027-01-01`, `## Outcome`; no pending copy. Its claim on the four places and the one new place holds at `7b47cb7b` |

**Score:** 7/7 truths verified (0 present, behavior-unverified)

### The test can fail

Run on a copy of `scripts/` and `governance/` from HEAD, in a scratch directory of the verifier.

| Planted fault | Result |
| ------------- | ------ |
| None (control) | `172 passed, 0 failed` |
| The approval label the script looks for is another one | exit 1, `165 passed, 7 failed` |
| The temporary file keeps the old name `check-pr-records` | exit 1, `170 passed, 2 failed` (R10, R11) |
| Only `check-pr.sh` exists | exit 1, `0 passed, 172 failed`; `test-list-pr-files.sh` `23 passed, 2 failed` |

The scratch directory and the two output files of the verifier are removed. The executor's
`ikk.Xnh8Un` is untouched; its three copies equal the files at `7b47cb7b`.

### Required Artifacts and Key Links

| Item | Status | Details |
| ---- | ------ | ------- |
| `scripts/governance/check-governed-files.sh` | VERIFIED | Holds `check_governed_files() {`, called by `main` |
| `scripts/governance/test-check-governed-files.sh` | VERIFIED | Holds `check-governed-files-records`, runs the new script |
| `.github/workflows/governance.yml` | VERIFIED | `run: scripts/governance/check-governed-files.sh` |
| Completed todo | VERIFIED | Holds `## Outcome` |
| `governance.yml` to the script | WIRED | Line 56 |
| `test-list-pr-files.sh` to the script | WIRED | `CHECK=` at line 11; `25 passed, 0 failed` |
| `CONVENTIONS.md` to `.claude/CLAUDE.md` | WIRED | First line of the bullet on shell tests is copied |

Data-flow trace: not applicable, no rendered data.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Gate rule | `bash scripts/governance/test-check-governed-files.sh` | `172 passed, 0 failed` | PASS |
| Listing and gate together | `bash scripts/governance/test-list-pr-files.sh` | `25 passed, 0 failed` | PASS |
| Reading of the governed list | `bash scripts/governance/test-governed-paths.sh` | `2 passed, 0 failed` | PASS |

Probe execution: no `scripts/*/tests/probe-*.sh` exists.

### Test Quality

No skipped case and no expected value generated by the script under test. The cases assert the exit code and an output
line. No debt marker on a changed line; the one `XXXXXX` is the `mktemp` template.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| AIDEV-06 | SATISFIED | The gate decides as before (truths 1 and 2) |

No `CONTEXT.md`, so the decision coverage gate was skipped.

### Review Questions of ADR-0029

Each whole artifact that the task changed or created. Q1 one purpose, Q2 one owner of each rule, Q3 one-way links,
Q4 name states the purpose, Q5 right place.

| Artifact | Q1 | Q2 | Q3 | Q4 | Q5 | Note |
| -------- | -- | -- | -- | -- | -- | ---- |
| `check-governed-files.sh` | yes | yes | yes | yes | yes | |
| `test-check-governed-files.sh` | yes | yes | yes | yes | yes | Holds the grammar cases G1-G9, run through the gate |
| `test-governed-paths.sh` | yes | yes | yes | yes | yes | I4 |
| `test-list-pr-files.sh` | yes | yes | yes | yes | yes | |
| `governance.yml` | yes | yes | yes | yes | yes | |
| `renovate.json5` | yes | yes | yes | yes | yes | |
| update-dependencies `SKILL.md` | yes | yes | yes | yes | yes | |
| `.claude/CLAUDE.md` | yes | yes | yes | yes | yes | I5; the generated sections are owned by their sources |
| `CONCERNS.md` | yes | yes | yes | yes | yes | I1 |
| `CONVENTIONS.md` | yes | yes | yes | yes | yes | |
| `INTEGRATIONS.md` | yes | yes | yes | yes | yes | I2 |
| `STRUCTURE.md` | yes | yes | yes | yes | yes | I3 |
| `TESTING.md` | yes | yes | yes | yes | yes | |
| ADR-0015 | yes | yes | yes | yes | yes | |
| ADR-0018 | yes | yes | yes | yes | yes | |
| ADR-0041 | yes | yes | yes | yes | yes | |
| Completed todo | yes | yes | yes | yes | yes | A record; its file name keeps the old name |

Facts for Q5, what the change adds or moves:

- The two renamed files stay in `scripts/governance/`, beside the other step scripts of `governance.yml`
  (`list-pr-files.sh`, `check-branch-name.sh`, `check-pr-title.sh`) and their tests. The name follows the step
  `Check the governed files`.
- The three notes stand in `More Information` of each ADR, where the earlier dated notes stand.
- The closed todo stands in `.planning/todos/completed/`, with the other closed todos.
- No new class, state field or helper.

### Anti-Patterns and Infos

No blocker and no warning. The infos I1 to I4 are older than this task, and I5 comes from the generator. None changes the
status.

| #  | File and line | Finding |
| -- | ------------- | ------- |
| I1 | `.planning/codebase/CONCERNS.md:77` | Only the count of the renamed test is current (1029). The sentence still gives 1394, 1147, 956 and 667 for files that now have 940, 1355, 929 and 661 lines, and omits `scripts/ci/test-functional-test-inputs.sh` (667) |
| I2 | `.planning/codebase/INTEGRATIONS.md:139-142` | Names two of the four scripts that the workflow runs; the branch-name rule it states has no script named, and the title rule is missing |
| I3 | `.planning/codebase/STRUCTURE.md:131` | "Each script `x.sh` has a `test-x.sh` beside it" is not true for `governed-hook.sh` and `hook-paths.sh` |
| I4 | `scripts/governance/test-governed-paths.sh:5-6` | The name reads as all tests of `governed-paths.sh`, but the grammar cases are in the gate's test, as the header says |
| I5 | `.claude/CLAUDE.md:124` | The generated bullet ends mid-sentence ("CI runs"), because the generator copies the first line only |

### For the Orchestrator

- `origin/main` is two commits ahead of the merge base (`785b3c33`, pull requests #412 and #413). They add no old name.
  Both sides changed `.claude/skills/update-dependencies/SKILL.md`; a trial `git merge-file` has no conflict.
- `.planning/STATE.md:163` still links the pending todo that moved.
- Not run here, and the orchestrator's to run: the whole `scripts/lint.sh`, and
  `./gradlew checkAdrs checkUpstreamRecords checkImageReferences checkClaudeGovernanceSettings architectureTest spotlessCheck`.
- The governance run on GitHub can only happen on the pull request, after the `governance-approved` label.
- The author's approval of the two `git mv` of governed files is relayed by the orchestrator through the task and the
  executor's SUMMARY. The verifier did not confirm it.

### Human Verification Required

None.

### Gaps Summary

No gaps. The rename is complete, the gate decides as before and every live text follows.

---

_Verified: 2027-01-01T07:18:22Z_
_Verifier: Claude (gsd-verifier)_
