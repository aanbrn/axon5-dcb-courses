---
phase: quick-261223-cbf
verified: 2026-12-23T05:43:04Z
status: passed
score: 7/7 must-haves verified
covered_files: [".claude/skills/update-dependencies/SKILL.md", ".github/workflows/governance.yml", ".planning/quick/261223-cbf-move-the-branch-name-rule-out-of-scripts-governance-check-pr/261223-cbf-PLAN.md", ".planning/quick/261223-cbf-move-the-branch-name-rule-out-of-scripts-governance-check-pr/261223-cbf-SUMMARY.md", "docs/adr/0003-governance-gate-trust-boundary.md", "renovate.json5", "scripts/governance/check-branch-name.sh", "scripts/governance/check-pr.sh", "scripts/governance/test-check-branch-name.sh", "scripts/governance/test-check-pr.sh", "scripts/governance/test-list-pr-files.sh"]
covered_digest: "v4:sha256:84901a700c73cf70bbdbd31578b7518f3fa01016584098cc2e39e84791b688a6"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 6/7
  gaps_closed:
    - "The branch-name step runs after a failed governed-files step (observed in Governance run 51258426798)"
  gaps_remaining: []
  regressions: []
---

# Quick task 261223-cbf Verification Report

**Item goal:** Move the branch-name rule out of `scripts/governance/check-pr.sh` into its own script that the governance
job runs; `check-pr.sh` keeps only the governed-file rule; every never-exempt reason is written once; governance
behaviour unchanged; tests pass; the todo is closed.

**Verified:** 2026-12-23, first on the merge 8d2ab9ad, then on bd6758a8 (head of pull request 274)
**Status:** passed
**Re-verification:** Yes, after the live GitHub run of the new workflow steps (previous status `human_needed`)

## Observable Truths

| # | Truth (plan must_haves) | Status | Evidence |
|---|-------------------------|--------|----------|
| 1 | The job runs `check-pr.sh` with files, labels and author only, then `check-branch-name.sh` with head ref, head repository and base repository, even after a failed step; `governance-success` needs only that job | VERIFIED | Workflow structure, actionlint and zizmor; live Governance run 51258426798 (below) |
| 2 | `check-branch-name.sh` decides the rule as before; its test uses `env -i` with a PATH that links only bash and passes the twelve cases | VERIFIED | `/bin/bash test-check-branch-name.sh`: 12 passed, 0 failed. `check_branch_name` and the three patterns are moved verbatim. Deleting the release-please pattern in a copy makes the copied test fail |
| 3 | `check-pr.sh` keeps its name, reads no branch input, and its 165 remaining cases pass | VERIFIED | No `PR_HEAD_*`, `PR_BASE_REPO` or branch pattern in the script; `test-check-pr.sh`: 165 passed, 0 failed |
| 4 | `check_governed_files` is a sequence of named steps with one author comparison | VERIFIED | `read_records`, `classify_file` (with `record_never_exempt`, `is_exempt_change`), `report_verdict`; `PR_AUTHOR` is compared with `BOT_AUTHOR` once. `BOT_AUTHOR=maintainer` in a copy fails 10 cases |
| 5 | Each never-exempt reason is written in one place | VERIFIED | The two case arms of `never_exempt_reason`; the rationale in ADR-0041, which forwards the Axon plugin to ADR-0018. A wider search for paraphrases outside `.planning/` and `docs/adr/` found only citations and two test assertions on the printed text |
| 6 | ADR-0003 names the scripts by directory with a dated note; `run_gate` passes the gate's own inputs only | VERIFIED | Diff of ADR-0003 (date 2026-12-23, one note); `run_gate` has no branch variable; `test-list-pr-files.sh`: 25 passed, 0 failed |
| 7 | The todo is closed with an Outcome; no item commit touches STATE.md; the gates pass | VERIFIED | The todo is in `completed/` with `## Outcome`, gone from `pending/`; no item commit touches STATE.md; lint, `checkAdrs`, `spotlessCheck` and both architecture suites pass (below) |

**Score:** 7/7 truths verified

## Live run of the workflow

Governance run 51258426798 (`pull_request`, head bd6758a8, pull request 274, no labels), read with `gh`:

| Step or job | Conclusion | Log |
|-------------|------------|-----|
| `List changed files` | success | 44 changed files |
| `Check the governed files` | failure | `PR_LABELS_JSON: []`; lists the governed files, the five of this item included, and asks for the label |
| `Check the branch name` | success | ran after the failed step; `head branch name 'gsd/phase-4-script-cohesion' is allowed` |
| Job `Governance policy` | failure | |
| `governance-success` | failure | |

**The half with the label is not observed yet.** It expects both steps and `governance-success` to pass. It does not
keep the item at `human_needed`, for three reasons:

- The one thing no local check could execute was the step condition after a failed step, and the run shows it.
- The label path of `check-pr.sh` is covered by its tests and by the differential check, and `!cancelled()` holds after a
  successful step as well as after a failed one.
- `governance-success` is a required check of `main` (read from `rules/branches/main`, next to `ci-success`), and
  `labeled` is a trigger of the workflow. A failing run with the label blocks the merge, so the check needs no human
  judgement and a failure cannot ship unnoticed.

## Behaviour unchanged: differential check

The pre-item `check-pr.sh` (6d011dfd) was compared with the new `check-pr.sh` plus `check-branch-name.sh` under
/bin/bash 3.2, on exit status, standard output and standard error (old branch lines first, then the governed lines).

| Inputs | Count | Mismatches |
|--------|-------|------------|
| Random lists of 0-5 entries, three kinds of author, with and without the label, eight head refs, forks | 900 | 0 |
| Every single-entry renovate[bot] combination of seven paths, previous names, three statuses and four patches | 672 | 0 |

The one intended difference is outside these inputs: on a malformed files or label list the old script stopped before the
branch rule, while the branch-name step now reports it anyway. The job fails in both.

The merge of `origin/main` (f3cb0a32) changed no script, workflow or other covered file of this item. It did change
`governance/governed-paths.txt`, so the shell tests were run again.

## Artifacts and Key Links

`verify.artifacts`: 7/7 passed. `verify.key-links`: 5/5 verified. Both new scripts are tracked at mode 100755. The
`shell-tests-and-isolation` step picks up the new test through `git ls-files`.

## Behavioral Spot-Checks and Gates

| Check | Ran on | Result |
|-------|--------|--------|
| The six `scripts/governance/test-*.sh` under /bin/bash | 8d2ab9ad and bd6758a8 | 65, 169, 12, 165, 64, 25 passed; 0 failed |
| `actionlint`, `zizmor` on `governance.yml` | 8d2ab9ad | no findings |
| `mise x -- /bin/bash scripts/lint.sh` | 8d2ab9ad | 17 steps passed, 0 failed; `eol` skipped because of the then uncommitted BATCH.json (not a gap) |
| `mise x -- ./gradlew checkAdrs spotlessCheck` | 8d2ab9ad and bd6758a8 | BUILD SUCCESSFUL |
| `:architecture-rules:architectureTest :code-rules:architectureTest` | bd6758a8 | BUILD SUCCESSFUL |

No probes are declared. No debt marker (`TBD`, `FIXME`, `XXX`) in the changed scripts or the workflow.

## Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| AIDEV-06 (governed files need the label) | SATISFIED | Rule unchanged: 165 cases, the differential check and the live refusal without the label |
| GH-07 (phase branch naming) | SATISFIED | Rule moved verbatim: 12 cases, the differential check and the live step |

## Notes (not gaps)

1. **The name `check-pr.sh`** does not state its one rule (ADR-0029 question 4, also in the todo's Problem). The batch
   coordinator decided to keep it, the todo's Outcome records that, and no pending todo holds the question. The Working
   Rule "No half measures" makes this worth confirming with the author.
2. **Inherited PATH** in `run_case` of `test-check-pr.sh` and `run_gate` of `test-list-pr-files.sh` does not follow the
   PATH clause of the Build Rules. It predates the item, plan decision 10 leaves it to the coordinator, and the lint step
   passes. The new test follows the clause.
3. **Indirect citation** (info): the Axon plugin comment of `renovate.json5` cites ADR-0041 for the reason, and ADR-0041
   forwards that pin to ADR-0018. The wording is the plan's block J.

The earlier note on a dead todo link in `.planning/STATE.md` no longer applies: the link is gone at bd6758a8.

---

_Verifier: Claude (gsd-verifier)_
