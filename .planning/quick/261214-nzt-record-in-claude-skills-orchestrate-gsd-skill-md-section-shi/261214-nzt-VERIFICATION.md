---
phase: quick-261214-nzt
verified: 2026-12-14T12:00:00Z
status: passed
score: 4/4 must-haves verified
covered_files:
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .planning/quick/261214-nzt-record-in-claude-skills-orchestrate-gsd-skill-md-section-shi/261214-nzt-PLAN.md
  - .planning/quick/261214-nzt-record-in-claude-skills-orchestrate-gsd-skill-md-section-shi/261214-nzt-SUMMARY.md
covered_digest: "v4:sha256:31de90b7b481ec79b5dc56fd328f2d46eef418c956595a98d0bec87faf3ed5ff"
behavior_unverified: 0
overrides_applied: 0
---

# Quick 261214-nzt: Verification Report

**Goal:** Record the governance rerun lesson and the auto-merge late-push lesson in the section "Shipping a quick-task or
docs branch" of `.claude/skills/orchestrate-gsd/SKILL.md`. (The STATE.md "Last activity" correction is the batch
coordinator's write and is out of scope here.)

**Status:** passed. **Re-verification:** No.

## Observable Truths

| #   | Truth                                                                                                                                                                       | Status     | Evidence                                                                                                                                                                                                                                             |
| --- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | Governance rerun rule is in the shipping section: after a late `governance-approved` label, check required checks, rerun the run of the `labeled` event before waiting on auto-merge | VERIFIED   | SKILL.md lines 122-138: `gh pr checks <N> --required`, `gh run list ...`, `gh run rerun <id>`, never rerun a pre-label run, ask the author when none, never add the label. Reason line cites PR #168, 2026-12-14.                                      |
| 2   | Mechanism named in that rule is true                                                                                                                                        | VERIFIED   | `.github/workflows/governance.yml` line 10 types include `labeled`; lines 20-21 `governance-${{ github.event.pull_request.number }}` with `cancel-in-progress: true`; line 47 `PR_LABELS_JSON` from `github.event.pull_request.labels.*.name`; `check-pr.sh` reads `PR_LABELS_JSON`. |
| 3   | Auto-merge late-push rule: disable auto-merge before pushing, confirm `OPEN`; PR #168 merged before two pushes, needed PR #169                                                | VERIFIED   | SKILL.md lines 139-150: `gh pr merge <N> --disable-auto`, `gh pr view <N> --json state,autoMergeRequest`, `MERGED` path to a new PR as #169 did, `delete_branch_on_merge` mechanism (repo setting confirmed `true` via GET), Reason line with 2026-12-14. |
| 4   | Nothing outside the section changed; six numbered steps and closing paragraph kept; step 4 points to the rules                                                              | VERIFIED   | Front matter SHA-256 `5937...7722` and pre-section SHA-256 `7400...c1c5` match the planning-time values; steps 1-6 intact; step 4 ends "The rules at the end of this section hold until it merges."; only commits `3fd75680`, `231392c4` touch the file (+33/-1). |

**Score:** 4/4 truths verified.

## Behavioral Spot-Checks

| Behavior                                   | Command                                                         | Result | Status |
| ------------------------------------------ | --------------------------------------------------------------- | ------ | ------ |
| No section line over 120 columns           | awk length check on the section                                 | 0      | PASS   |
| No local paths or user names in the skill  | grep for `/Users/`, `afanasyev`, scratch paths                  | 0      | PASS   |
| No `owner/repo#N` cross-references         | grep (only the step-2 instruction mentions the form)            | clean  | PASS   |
| Working tree clean for the skill file      | `git status --porcelain` on the file                            | empty  | PASS   |

Spotless and `scripts/lint.sh` were not re-run by the verifier; the SUMMARY reports them passing on `231392c4`, and the
change is a Markdown-only edit with the structural guards above re-confirmed independently.

## Requirements Coverage

| Requirement | Status    | Evidence                                                                            |
| ----------- | --------- | ----------------------------------------------------------------------------------- |
| GH-07       | SATISFIED | The auto-merge rule documents the head-branch deletion and the squash merge hazards |

## Anti-Patterns Found

None (no TBD/FIXME/XXX markers in the edited section).

## Human Verification Required

None.

## Gaps Summary

No gaps. The STATE.md "Last activity" correction is excluded by the scope note (batch coordinator, single-writer rule).

---

_Verified: 2026-12-14_
_Verifier: Claude (gsd-verifier)_
