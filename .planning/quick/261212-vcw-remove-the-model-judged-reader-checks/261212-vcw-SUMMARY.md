---
phase: quick
plan: 261212-vcw
subsystem: docs-tooling
tags: [reader-test, doc-03, reviews, adr-0013]
status: complete
requires: []
provides:
  - no check, script or gate lets a model decide whether a text is clear
  - ADR-0013 second amendment of 2026-12-12 and the section "Findings, not verdicts" in docs/tooling.md
affects: [docs/tooling.md, ADR-0013, writing-for-readers, upstream-contribution, DOC-03, UPS-03]
key-files:
  deleted:
    - scripts/adr/reader-test.sh
    - scripts/adr/test-reader-test.sh
  created:
    - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json
  modified:
    - docs/templates/adr.md
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/tooling.md
    - .claude/skills/writing-for-readers/SKILL.md
    - .claude/skills/upstream-contribution/SKILL.md
    - .planning/ROADMAP.md
    - .planning/PROJECT.md
    - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md
    - .planning/notes/explain-from-simple-to-complex.md
    - .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md
  moved:
    - .planning/todos/pending/2026-12-01-generalize-the-reader-gate-beyond-adrs.md -> .planning/todos/completed/
requirements-completed: [DOC-03, UPS-03]
actuals:
  tokens: 28800
  tasks: 3
  commits: 3
plan_head_before: 49c780a9b12ff4a2d41199746b5345f65c5d9176
plan_head_after: 5114d741965e06bbedaf177a078623622ce4882c
---

# Quick task 261212-vcw: remove the model-judged reader checks

The ADR reader test is gone, and ADR-0013, `docs/tooling.md` and both skills now say that the reader-role reviews give
findings only, never a verdict, and that the author alone confirms that a text is clear.

## What changed

- **Task 1** (`9ba89990`): `scripts/adr/reader-test.sh` and its shell test are deleted. The ADR template and the ROADMAP
  DOC-03 row ask for `scripts/adr/shape-check.sh` and the author's reading. The PROJECT.md row records the removal with
  the quick id. The Phase 3 plan list of the ROADMAP keeps its two `reader-test` lines (PD-4).
- **Task 2** (`3c81c1a9`): ADR-0013 got the second amendment of 2026-12-12 with the calibration facts and a More
  Information bullet. `docs/tooling.md` "Reviews" got the paragraph "Findings, not verdicts" and describes the fresh
  agent's isolation without the removed script. `writing-for-readers` states the rule in Start here, in the reader pass
  and in Not this skill, and its brief now says "Give no overall verdict on whether the text is clear or ready."
  `upstream-contribution` carries the rule in the reader-pass bullet.
- **Task 3** (`5114d741`): `calibration/result.json` was copied from commit `0a4d452e` with `git checkout` (blob
  `3a5e9cc32d57ea87306c41f0cfc851e5a0a3aace`, byte-identical). The 261212-qvx SUMMARY is `status: halted` with an Outcome
  (dropped, why, the calibration table, the costs, what replaced it). The todo of 2026-12-01 is closed with
  `gsd-tools query todo complete` and an Outcome. The note got an "Update of 2026-12-12", and the seed relies on the
  author's reading.

The Outcome table of 261212-qvx was checked against `calibration/result.json` with jq before writing; every value
matched the plan's expectation, and the costs match the Totals paragraph.

## Verification

| Command | Result | Commit |
| --- | --- | --- |
| `mise x -- scripts/lint.sh shellcheck reuse vale shell-tests` | 4 steps passed | `9ba89990` content |
| `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain` | BUILD SUCCESSFUL | `9ba89990` content |
| `mise x -- ./gradlew checkAdrs checkToolingInventory checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL (run again on the final commit, 772 ms, tasks up to date) | `5114d741` |
| `mise x -- scripts/lint.sh vale typos latin-script editorconfig` | 4 steps passed (after the fix of one Vale finding, "triages" became "judges") | `3c81c1a9` content |
| `mise x -- scripts/lint.sh` | 11 of 12 steps passed on the tree before the Task 3 commit; `eol` skipped because the tree was dirty | Task 3 content |
| `mise x -- scripts/lint.sh eol` | passed on the clean final tree | `5114d741` |
| `mise x -- ./gradlew build --console=plain` | BUILD SUCCESSFUL in 3m 8s, including `:build-logic:functionalTestLanes` | `5114d741` |

Qodana did not run: no Kotlin or Gradle file changed (`verify-touched-modules`, section 3). `git diff --name-only
49c780a9..HEAD` lists no path that matches `governance/governed-paths.txt`, and `.planning/STATE.md` is unchanged.
`test ! -e scripts/docs/reader-gate.sh` exits 0.

## Deviations from Plan

**1. [Notation] The Task 3 sweep gate matches the Sources list of `writing-for-readers`.** The sweep
`grep -r -l -i -E 'reader-test|reader test|reader gate' ...` still lists `.claude/skills/writing-for-readers/SKILL.md`,
line 147: "The Reader Testing stage of the `doc-coauthoring` skill of anthropics/skills ...". The plan tells Task 2 to keep the
Sources list unchanged, and that line names an external source, not the removed test, so the gate's pattern is imprecise
here (case-insensitive `reader test` matches `Reader Testing`). Judged as the orchestrator said: the expectation of the gate
(no live reference to the removed check outside the records) holds, and the gate's exit status does not. Every other file
the sweep covers is clean.

**2. [Tool] The todo was closed with the main checkout's `gsd-tools.cjs`.** The worktree has no `.claude/gsd-core` (it is
untracked), so the command ran as `node /Users/.../axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete
...` from the worktree directory; it moved the file inside the worktree.

**3. [Tool] Skill edits.** The five replacements of `writing-for-readers` were made with a short Python script through
Bash, not with the Edit tool (the path is not governed); each replacement asserted that its old text occurred once.

**Total deviations:** 3, all notation or tooling, none in content.

## Notes for the orchestrator's docs commit (PD-3)

Remove the pending-todo line of `2026-12-01-generalize-the-reader-gate-beyond-adrs.md` from `.planning/STATE.md`, and
record the decision of 2026-12-12 there next to the Phase 03 decision line that names the removed script.

## Known Stubs

None.

## Self-Check: PASSED

Deleted and created files checked on disk: `scripts/adr/reader-test.sh` and `scripts/adr/test-reader-test.sh` are absent,
`calibration/result.json` and the completed todo exist. Commits `9ba89990`, `3c81c1a9` and `5114d741` are ancestors of HEAD.
