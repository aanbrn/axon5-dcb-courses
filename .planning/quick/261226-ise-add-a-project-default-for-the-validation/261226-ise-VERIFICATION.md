---
phase: quick-261226-ise
verified: 2026-12-26T22:47:24Z
status: passed
score: 11/11 must-haves verified
covered_files:
  - ".claude/skills/contribute-to-gsd-core/SKILL.md"
  - ".planning/quick/261226-ise-add-a-project-default-for-the-validation/261226-ise-PLAN.md"
  - ".planning/quick/261226-ise-add-a-project-default-for-the-validation/261226-ise-SUMMARY.md"
  - "docs/upstream/0036-gsd-quick-validate-default.md"
covered_digest: "v4:sha256:fe692d9134b64828b615ada81260717ed8ef1dbe385bb97e55e4ade54bdf582c"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 11/11
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261226-ise: Verification Report

**Task goal:** a GSD project can switch the validation of its quick tasks on by default, as the maintainer approved on
open-gsd/gsd-core#7297; the change has passed its reviews and checks and is published as open-gsd/gsd-core#7675 with the
author's approval; UP-0036, the skill `contribute-to-gsd-core` and unit UG7 of the work plan describe the final state.

**Verified:** 2026-12-26T22:47:24Z
**Status:** passed, no warning open
**Re-verification:** Yes, after the rebase of the pull request: lane `24f74980`, pull request head `c611b76804`.
Commit `24f74980` changed one sentence of UP-0036 and closes warning W5; nothing else was run again for it.

The goal holds on the rebased branch. The rebase changed only a generated table, the full suite ran on the new head, and
the record names the new commits and numbers. CI of the new head was still running.

## Goal Achievement

### Must-haves overtaken after planning

The author approved the push after planning, so the truth "Nothing was pushed, commented or edited on GitHub" and the
"draft" of the pull request body are judged by the final state: published, with the approved text. The session record
holds the author's approvals before the publication (2026-12-26T14:41:30Z), before the commit with the test (16:05:45Z)
and before the push of the rebased branch with the new numbers in the body (22:29:29Z). The RED count is 47 cases in
seven files, where the plan says 32 in four. The changeset artifact's `pr: 0` is now `pr: 7675`, which the publication
requires.

### Observable Truths

Truths 6, 7, 9 and 11 were checked again. For the others, the patch of the branch is the same as before the rebase
outside `docs/reference/coverage-matrix.md` (equal patch IDs), and the full suite passes on the new head.

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1   | With the key, both init commands answer without flags as with `--validate`; without it as on `next` | VERIFIED | Own probes of the first pass; full suite on `c611b76804` without failure |
| 2   | Flags add to the key; `--skip-validate` removes only what the key adds; a resume ignores the key | VERIFIED | Same: probes of the first pass, unchanged patch, full suite |
| 3   | `quickRunModes` alone decides the modes, and both workflows take them from `modes` | VERIFIED | Unchanged patch; real runs with the workflow text, which the rebase did not touch; `tests/quick-validate-modes.test.cjs` passes 2/2 |
| 4   | The RED commit fails and the code commit fails none; tests go through the CLI and the shipped bash lines | VERIFIED | Measured on `f965ef27b5` and `d5c1366e07`; `e13b826848` carries the same patch. Not run again on the new base |
| 5   | `config-get` answers `false` without the key; `config-set` refuses all but `true` and `false` | VERIFIED | Probes of the first pass, unchanged patch, full suite |
| 6   | Documentation, help, changeset, CONTEXT.md and generated files; lint, changeset and documentation lint pass | VERIFIED | `rebase-lint.log` runs the whole `lint:ci` chain to its last step; `gen-coverage-matrix --check` passes; `lint-tests`, `docs-lint`, `changeset-lint` pass on the pull request |
| 7   | The full suite passed in the container on the last commit, with `GSD_EMITTED_BASE` at the merge base | VERIFIED | `rebase-1.result` and `rebase-2.result` name `c611b76804`, exit 0: 43,795 + 40,099 = 83,894 tests, 43,606 + 39,934 = 83,540 passed, 0 failed, 189 + 164 = 353 skipped. `rebase-shard.sh` sets the base. The first run of half 1 failed one `stall-leftovers` test |
| 8   | The skill names the newest `next` in its refresh note and holds what the reviews up to 2026-12-26 add | VERIFIED | Unchanged since the first pass (info I2) |
| 9   | UP-0036 holds the contract, the overlap, the reviews and the body, and describes the final state | VERIFIED | Commit table, base, suite numbers and body match the sources; both review sections are in order |
| 10  | Unit UG7 says what was done and what comes next | VERIFIED | Unchanged |
| 11  | Published as #7675 with the author's approval (replaces "nothing was pushed") | VERIFIED | PR open, head `c611b76804`, five commits, closes #7297, `MERGEABLE`; title and body as recorded |

**Score:** 11/11 truths verified (0 present, behaviour-unverified)

### The rebase

| Check | Result |
| ----- | ------ |
| `git range-diff` of the two branches | Commits 1, 4 and 5 equal; 2 and 3 differ only in `coverage-matrix.md` |
| Patch IDs without that table | equal |
| Cause of the conflict | #7676 changed the table |
| Commit table of UP-0036 | the five hashes are those of the branch, in order |
| Live body against the body before the edit | one line: 83,318 and 352 became 83,540 and 353 |
| Live body against the record | equal except the padding of one table |

### Advisory (New Scope, Unevidenced)

None.

### Required Artifacts

`verify.artifacts` reports 2/5 because it does not expand `~`; the upstream paths were checked by hand.

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `src/init.cts` (upstream branch) | `quickRunModes`, `modes` | VERIFIED | Unchanged patch |
| `tests/section-manifest-init-facts.test.cjs` | behaviour of key, flags, resume, workstream | VERIFIED | In the full suite |
| `.changeset/7297-quick-validate-default.md` | changeset | VERIFIED | `changeset-lint` passes |
| `.claude/skills/contribute-to-gsd-core/SKILL.md` | refreshed skill | VERIFIED | Unchanged |
| `docs/upstream/0036-gsd-quick-validate-default.md` | contract, overlap, checks, reviews, body | VERIFIED | Present and matching the sources |

### Key Link Verification

| From | To | Via | Status |
| ---- | -- | --- | ------ |
| `quick.md` | `src/init.cts` | init line passes `$SKIP_VALIDATE_PARAM`, next step reads `modes` | WIRED |
| `quick-batch.md` | `src/init.cts` | init line passes `--resume <id>` and `$SKIP_VALIDATE_PARAM`, next step reads `modes` | WIRED |
| `src/init-command-router.cts` | `src/init.cts` | hands `skip-validate` and `resume` over | WIRED |

### Data-Flow Trace (Level 4)

`workflow.quick_validate` in `.planning/config.json` is read by `readConfigJsonBoolean` in `quickRunModes`, reaches
`modes` and `section_manifest`, and the workflows read both. Observed end to end in the probes and the real runs:
FLOWING.

### Behavioral Spot-Checks

| Test | Result |
| ---- | ------ |
| `tests/quick-validate-modes.test.cjs` in the rebased worktree | 2/2 |
| Full suite on `c611b76804` (result files, not run again) | 0 failed |

### Probe Execution

Not applicable: no `probe-*.sh` is declared.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| UPS-01 | SATISFIED | The record exists, links #7297 and #7675 and matches the sources |
| UPS-03 | SATISFIED | Reviews, then the author's approval, then publication, for each push |

### Pull request

At 22:46Z: 37 checks pass, 4 skipped, 8 pending (Windows and Ubuntu shards), and `Reviewed or maintainer` fails, as
expected before a maintainer review. No review and no comment. `next` has moved to `fa6d574f48`; GitHub reports the
branch `MERGEABLE` and behind.

### ADR-0029 Confirmation, whole artifacts

| Artifact | 1 purpose | 2 one owner | 3 links | 4 name |
| -------- | --------- | ----------- | ------- | ------ |
| UP-0036 | yes | yes | yes | yes |
| `contribute-to-gsd-core` | yes | yes | yes | yes |
| Work plan | yes | no, older text (I3) | yes | yes |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX` or `TODO` added.

| ID | Where | Severity | Finding |
| -- | ----- | -------- | ------- |
| I2 | skill, refresh note | Info | Names `215c72acd5`, an older `next` than the base of the branch. Kept: the note says what was read |
| I3 | work plan | Info | Its Conventions restate rules owned elsewhere, and UG7 Scope restates the decision that UP-0036 owns. Both predate this change |
| I6 | UP-0036, Contract | Info | Still names `37980e4569` as core and the commit `98f6617014`, both from before the rebase. The paragraph under the pull request lets a reader translate them |
| I7 | UP-0036, checks | Info | The line that names `stall-leftovers` is 150 characters in a paragraph wrapped at 120; no check covers Markdown width |
| I8 | UP-0036, round on the test | Info | "the sentence of the same paragraph" means the paragraph of `quick.md` that reads `modes`, named one bullet above; next to "the new sentence of the body" it can be read as a paragraph of the body. The wording was proposed by the previous version of this report |

W5 of the previous version, the loose sentence about the declined test gap, is closed: `24f74980` names the sentence
of the paragraph and gives the agent's rating and caution as its report has them.

### Human Verification Required

None.

### Gaps Summary

No gaps.

---

_Verified: 2026-12-26T22:47:24Z_
_Verifier: Claude (gsd-verifier)_
