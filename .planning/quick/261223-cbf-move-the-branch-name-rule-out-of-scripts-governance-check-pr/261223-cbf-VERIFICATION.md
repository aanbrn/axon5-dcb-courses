---
phase: quick-261223-cbf
verified: 2026-12-23T05:25:54Z
status: human_needed
score: 6/7 must-haves verified
covered_files: [".claude/skills/update-dependencies/SKILL.md", ".github/workflows/governance.yml", ".planning/quick/261223-cbf-move-the-branch-name-rule-out-of-scripts-governance-check-pr/261223-cbf-PLAN.md", ".planning/quick/261223-cbf-move-the-branch-name-rule-out-of-scripts-governance-check-pr/261223-cbf-SUMMARY.md", "docs/adr/0003-governance-gate-trust-boundary.md", "renovate.json5", "scripts/governance/check-branch-name.sh", "scripts/governance/check-pr.sh", "scripts/governance/test-check-branch-name.sh", "scripts/governance/test-check-pr.sh", "scripts/governance/test-list-pr-files.sh"]
covered_digest: "v4:sha256:84901a700c73cf70bbdbd31578b7518f3fa01016584098cc2e39e84791b688a6"
behavior_unverified: 1
overrides_applied: 0
behavior_unverified_items:
  - truth: "The governance job runs the governed-file step and then the branch-name step, the latter even after a failed earlier step"
    test: "Read the Governance run of the batch pull request"
    expected: "The job `Governance policy` shows `Check the governed files` and then `Check the branch name`; the second step runs also when the first one fails (the run before the `governance-approved` label is set), and `governance-success` turns green only when both pass"
    why_human: "The step condition is evaluated by GitHub Actions only; structure checks, actionlint and zizmor do not execute the workflow"
human_verification:
  - test: "On the batch pull request, open the Governance run before and after the `governance-approved` label is set"
    expected: "Before the label: `Check the governed files` fails, `Check the branch name` still runs and passes, `governance-success` fails. After the label: both steps pass and `governance-success` passes"
    why_human: "The new workflow steps have never run on GitHub"
---

# Quick task 261223-cbf Verification Report

**Item goal:** Move the branch-name rule out of `scripts/governance/check-pr.sh` into its own script that the governance
job runs; `check-pr.sh` keeps only the governed-file rule; every never-exempt reason is written once; governance
behaviour unchanged; tests pass; the todo is closed.

**Verified:** 2026-12-23, on the merge 8d2ab9ad (HEAD of `gsd/phase-4-script-cohesion`)
**Status:** human_needed (no gaps; one live GitHub run remains)
**Re-verification:** No, initial verification

## Observable Truths

| # | Truth (plan must_haves) | Status | Evidence |
|---|-------------------------|--------|----------|
| 1 | The job runs `check-pr.sh` with files, labels and author only, then `check-branch-name.sh` with head ref, head repository and base repository, even after a failed step; `governance-success` needs only that job | PRESENT_BEHAVIOR_UNVERIFIED | `governance.yml` lines 44-58 and `needs: [governance]` are as stated; the six `env` expressions are unchanged from the old single step; actionlint and zizmor report nothing. No test executes the step order or `if: ${{ !cancelled() }}` |
| 2 | `check-branch-name.sh` decides the rule as before; its test uses `env -i` with a PATH that links only bash and passes the twelve cases | VERIFIED | `/bin/bash test-check-branch-name.sh`: 12 passed, 0 failed. `check_branch_name` and the three patterns are moved verbatim. Deleting the release-please pattern in a copy makes the copied test fail |
| 3 | `check-pr.sh` keeps its name, reads no branch input, and its 165 remaining cases pass | VERIFIED | No `PR_HEAD_*`, `PR_BASE_REPO` or branch pattern in the script; `test-check-pr.sh`: 165 passed, 0 failed |
| 4 | `check_governed_files` is a sequence of named steps with one author comparison | VERIFIED | `read_records`, `classify_file` (with `record_never_exempt`, `is_exempt_change`), `report_verdict`; `PR_AUTHOR` is compared with `BOT_AUTHOR` once. `BOT_AUTHOR=maintainer` in a copy fails 10 cases |
| 5 | Each never-exempt reason is written in one place | VERIFIED | The two case arms of `never_exempt_reason`; the rationale in ADR-0041, which forwards the Axon plugin to ADR-0018. A wider search for paraphrases outside `.planning/` and `docs/adr/` found only citations and two test assertions on the printed text |
| 6 | ADR-0003 names the scripts by directory with a dated note; `run_gate` passes the gate's own inputs only | VERIFIED | Diff of ADR-0003 (date 2026-12-23, one note); `run_gate` has no branch variable; `test-list-pr-files.sh`: 25 passed, 0 failed |
| 7 | The todo is closed with an Outcome; no item commit touches STATE.md; the gates pass | VERIFIED | The todo is in `completed/` with `## Outcome`, gone from `pending/`; no commit since 6d011dfd touches STATE.md; lint, `checkAdrs` and `spotlessCheck` pass (below). Both architecture suites were not re-run here |

**Score:** 6/7 truths verified (1 present, behavior-unverified)

## Behaviour unchanged: differential check

The pre-item `check-pr.sh` (6d011dfd) was compared with the new `check-pr.sh` plus `check-branch-name.sh` under
/bin/bash 3.2, on exit status, standard output and standard error (old branch lines first, then the governed lines).

| Inputs | Count | Mismatches |
|--------|-------|------------|
| Random lists of 0-5 entries, three kinds of author, with and without the label, eight head refs, forks | 900 | 0 |
| Every single-entry renovate[bot] combination of seven paths, previous names, three statuses and four patches | 672 | 0 |

The one intended difference is outside these inputs: on a malformed files or label list the old script stopped before the
branch rule, while the branch-name step now reports it anyway. The job fails in both.

## Artifacts and Key Links

`verify.artifacts`: 7/7 passed. `verify.key-links`: 5/5 verified. Both new scripts are tracked at mode 100755. The
`shell-tests-and-isolation` step picks up the new test through `git ls-files`.

## Behavioral Spot-Checks and Gates

| Check | Result |
|-------|--------|
| The six `scripts/governance/test-*.sh` under /bin/bash | 65, 169, 12, 165, 64, 25 passed; 0 failed |
| `actionlint`, `zizmor` on `governance.yml` | no findings |
| `mise x -- /bin/bash scripts/lint.sh` | 17 steps passed, 0 failed; `eol` skipped because of the uncommitted BATCH.json (not a gap) |
| `mise x -- ./gradlew checkAdrs spotlessCheck` | BUILD SUCCESSFUL |

No probes are declared. No debt marker (`TBD`, `FIXME`, `XXX`) in the changed scripts or the workflow.

## Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| AIDEV-06 (governed files need the label) | SATISFIED | Rule unchanged: 165 cases and the differential check |
| GH-07 (phase branch naming) | SATISFIED | Rule moved verbatim: 12 cases and the differential check; live run pending (truth 1) |

## Notes (not gaps)

1. **The name `check-pr.sh`** does not state its one rule (ADR-0029 question 4, also in the todo's Problem). The batch
   coordinator decided to keep it, the todo's Outcome records that, and no pending todo holds the question. The Working
   Rule "No half measures" makes this worth confirming with the author.
2. **Inherited PATH** in `run_case` of `test-check-pr.sh` and `run_gate` of `test-list-pr-files.sh` does not follow the
   PATH clause of the Build Rules. It predates the item, plan decision 10 leaves it to the coordinator, and the lint step
   passes. The new test follows the clause.
3. **`.planning/STATE.md` line 200** still lists the closed todo, with a link to the removed pending file. The plan leaves
   STATE.md to the batch coordinator.
4. **Indirect citation** (info): the Axon plugin comment of `renovate.json5` cites ADR-0041 for the reason, and ADR-0041
   forwards that pin to ADR-0018. The wording is the plan's block J.

## Human Verification Required

### 1. Governance run of the batch pull request

**Test:** Open the Governance run of the batch pull request before and after the `governance-approved` label is set.
**Expected:** Before the label, `Check the governed files` fails, `Check the branch name` still runs and passes, and
`governance-success` fails. After the label, both steps and `governance-success` pass.
**Why human:** The new workflow steps have never run on GitHub.

---

_Verifier: Claude (gsd-verifier)_
