---
phase: quick-261213-v8a
plan: 01
subsystem: tooling
tags: [claude-code-hooks, claude-md, gsd, adr, upstream-records, shell-tests]

requires:
  - phase: quick-261213-sp9
    provides: the claude-md lint step and the regenerated .claude/CLAUDE.md (part A)
provides:
  - a PreToolUse hook that denies an Edit, Write or MultiEdit changing text between GSD markers of a CLAUDE.md
  - its env -i shell test and its registration in .claude/settings.json
  - the Generated sections bullet in Working Rules, ADR-0028 and the hook in docs/tooling.md
  - UP-0034 record of the comment of 2026-12-13 and six upstream records moved to the decision of 2026-12-13
affects: [claude-md-gate, governance-hooks, upstream-records]

actuals:
  tokens: 18000
  tasks: 3
  commits: 3
plan_head_before: cd192c99941b0eb0b3eb3958b5eee92cf2280b00
plan_head_after: 004a4cdd28e7243af69b131a8dc5bc9153f46e59

tech-stack:
  added: []
  patterns:
    - "A PreToolUse hook that computes the text of a file after the call with jq and compares sections before and after"
    - "One where-it-belongs map shared by a lint step and a hook, kept equal by a test that compares the two copies"

key-files:
  created:
    - scripts/governance/deny-claude-md-managed-edit.sh
    - scripts/governance/test-deny-claude-md-managed-edit.sh
    - docs/adr/0028-generated-claude-md-sections.md
  modified:
    - .claude/settings.json
    - .claude/CLAUDE.md
    - .claude/skills/reconcile-knowledge/SKILL.md
    - docs/tooling.md
    - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
    - docs/upstream/0023-gsd-claude-md-embed-mode-drops-content.md
    - docs/upstream/0024-gsd-skill-description-folded-scalar.md
    - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md
    - docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
    - docs/upstream/0034-gsd-claude-md-section-fingerprint.md

key-decisions:
  - "The hook denies, never asks, for a computed change of a managed section; it asks only when it cannot tell (PB-1)"
  - "claude_md_where is a byte-identical copy of the function in scripts/lint.sh, and the shell test compares the two (PB-2)"
  - "The hook installs its EXIT trap as a trap string, because shellcheck reads a trap function that a final exit follows as unused"

requirements-completed: [AIDEV-03, CICD-08, DOC-03, UPS-01]

duration: 17min
completed: 2026-12-13
status: complete
---

# Phase quick-261213-v8a Plan 01: CLAUDE.md managed-section gate, part B Summary

**A PreToolUse hook that denies agent edits inside the generated sections of CLAUDE.md and says where the text belongs, with its env -i shell test, the Working Rules bullet, ADR-0028 and six upstream records moved to the decision of 2026-12-13**

## Performance

- **Duration:** 17 min
- **Started:** 2026-12-13T15:48:34Z
- **Completed:** 2026-12-13T16:06:00Z
- **Tasks:** 3
- **Files modified:** 13

## Accomplishments

- The hook `scripts/governance/deny-claude-md-managed-edit.sh` computes the text of a file named `CLAUDE.md` as an Edit,
  Write or MultiEdit would leave it, compares the managed sections before and after, and denies a change with a reason
  that names each section, where its text belongs, the regeneration command and that a project skill needs no routing
  line. It asks when it cannot tell (malformed markers, an `old_string` it cannot apply on a file with markers, a missing
  or mistyped field, a directory, a link loop, a missing jq) and never answers allow. The 57 cases of its shell test
  passed under jq 1.7.1 (the macOS jq) and jq 1.8.2, and failed in full (RED) before the hook existed.
- `.claude/settings.json` registers the hook once as a third `hooks.PreToolUse` group; the two ADR-0015 groups are
  byte for byte unchanged.
- Working Rules ends with the bullet "Generated sections."; the first 522 lines of `.claude/CLAUDE.md` are unchanged
  and the `claude-md` step stays green. ADR-0028 records the strict gate of part A and the hook; `docs/tooling.md`
  names the hook and links the ADR in the Lint bullet and in Tracked Claude Code files.
- UP-0034 records the comment posted on 2026-12-13 at 13:39:26Z with the four commits and its body verbatim (equal to
  the live body read with a GET request). UP-0022, 0023, 0024, 0025, 0027 and 0034 cite the decision of 2026-12-13.

## Task Commits

1. **Task 1: the hook, its test and its registration** - `810cd54c` (feat)
2. **Task 2: Working Rules bullet, ADR-0028, tooling.md and the reconcile-knowledge phrase** - `ca1f31da` (docs)
3. **Task 3: UP-0034 comment record and six records moved to the decision of 2026-12-13** - `004a4cdd` (docs)

## Governed files for the orchestrator's review

The governed files in this plan's commits are exactly `.claude/settings.json`,
`scripts/governance/deny-claude-md-managed-edit.sh` and `scripts/governance/test-deny-claude-md-managed-edit.sh`
(`git diff cd192c99...004a4cdd -- .claude/settings.json scripts/governance/`). `.claude/skills/reconcile-knowledge/SKILL.md`
and `.claude/CLAUDE.md` are under `.claude/` too, but are not governed paths.

## Notes for the orchestrator

- Claude Code reads hooks when a session starts, so the hook applies to sessions started after the merge.
- The pull request of part A and part B needs the `governance-approved` label.
- Re-measured differences from the deferred design: UP-0025's Impact paragraph also changed, UP-0022's Impact dropped its
  pointer to the todo of 2026-12-05 (completed on 2026-12-11), and the reconcile-knowledge step 8.2 phrase
  "marker-only regeneration" became the whole-file regeneration.
- STATE.md decision line for the docs commit, next to the one of part A: "2026-12-13: a PreToolUse hook denies an
  agent's Edit, Write or MultiEdit that changes text between the GSD markers of a CLAUDE.md and says where the text
  belongs; Working Rules states the rule; ADR-0028 records the strict gate and the hook; the upstream records cite the
  decision of 2026-12-13."
- Nothing was published upstream; every `gh` call was `gh api --method GET`.

## Decisions Made

- Deny, not ask, for a computed change; ask only when the result cannot be computed and the file holds a marker line.
- The EXIT trap of the hook is a trap string, not a function: shellcheck (the pinned 0.11.0) reports a trap function as
  unused (SC2329) when the script ends in an unconditional exit, and the project allows no suppression.
- The vale step found `tarball's` in ADR-0028 only at commit time, because the lint step does not read untracked files;
  the sentence was reworded.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] The trap function of the hook is flagged by shellcheck**
- **Found during:** Task 1
- **Issue:** `on_exit` as a function and `trap on_exit EXIT` gave SC2329 (never invoked) once the script ended in an
  unconditional exit path; `tr 'A-Z' 'a-z'` gave SC2018/SC2019.
- **Fix:** the handler is a trap string with `EXIT_STATUS` as its variable, and the fold uses `[:upper:]` and
  `[:lower:]` (the hook runs under `LC_ALL=C`, so the result is ASCII lower case). The shell test inserts its early exit
  after the line `  fi' EXIT` for the undecided-exit case.
- **Files modified:** scripts/governance/deny-claude-md-managed-edit.sh, scripts/governance/test-deny-claude-md-managed-edit.sh
- **Verification:** `mise x -- scripts/lint.sh shellcheck`, the shell test (57 passed)
- **Committed in:** 810cd54c

**2. [Rule 3 - Blocking] `git add --chmod=+x` also set the mode of .claude/settings.json**
- **Found during:** Task 1
- **Issue:** the staging command named the settings file by mistake and put it at 100755 in the index.
- **Fix:** `git add --chmod=-x` restored 100644 before the commit; the commit carries no mode change for it.
- **Verification:** `git ls-files -s .claude/settings.json` printed 100644.
- **Committed in:** 810cd54c

**Total deviations:** 2 auto-fixed (2 blocking). **Impact on plan:** none on the result.

## Issues Encountered

None open. A `sed -i` on the hook was refused by the permission classifier and redone with the Edit tool, as the plan
requires for governed paths.

## Known Stubs

None.

## Threat Flags

None. The hook is registered with `onFailure: block` and answers ask on any undecided exit, as T-v8a-01 required.

## Verification

- `mise x -- bash scripts/governance/test-deny-claude-md-managed-edit.sh`: 57 passed, 0 failed (jq 1.7.1 and 1.8.2).
- `mise x -- bash scripts/governance/test-ask-governed-edit.sh`: 65 passed, 0 failed.
- `mise x -- scripts/lint.sh` (all steps, run after the last commit): 13 steps, 13 passed, 0 failed, 0 skipped
  (shell-tests 330 s, which includes the new hook test).
- `mise x -- ./gradlew spotlessCheck checkClaudeAskRules checkAdrs checkUpstreamRecords checkToolingInventory
  :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`: BUILD SUCCESSFUL.

## Self-Check: PASSED

- Created files exist: the hook, its test and ADR-0028.
- Commits `810cd54c`, `ca1f31da` and `004a4cdd` are ancestors of HEAD.
