---
phase: quick-270101-ikk
plan: 01
subsystem: infra
tags: [governance, shell, ci, adr]

requires: []
provides:
  - scripts/governance/check-governed-files.sh and its test, named after the governed-file rule
affects: [quick task 270101-ikl, which searches for the old name again after this merge]

actuals:
  tokens: 8562
  tasks: 1
  commits: 1
commits: 1
plan_head_before: 7b47cb7b4fe6d4a2ae06cd43bb7cdfe10a42318e
plan_head_after: bd60a623db11eb07ceb1d6bd1798190a91378c85

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/todos/completed/2026-12-23-rename-check-pr-sh-after-the-governed-file-rule-it-holds.md
  modified:
    - scripts/governance/check-governed-files.sh
    - scripts/governance/test-check-governed-files.sh
    - scripts/governance/test-governed-paths.sh
    - scripts/governance/test-list-pr-files.sh
    - .github/workflows/governance.yml
    - renovate.json5
    - .claude/skills/update-dependencies/SKILL.md
    - .planning/codebase/CONCERNS.md
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/INTEGRATIONS.md
    - .planning/codebase/STRUCTURE.md
    - .planning/codebase/TESTING.md
    - .claude/CLAUDE.md
    - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md

key-decisions: []
patterns-established: []

requirements-completed: [AIDEV-06]

coverage:
  - id: D1
    description: "The governed-file rule behaves as before under its new name; only names differ in the script and its test"
    verification:
      - kind: unit
        ref: "bash scripts/governance/test-check-governed-files.sh (172 passed, 0 failed)"
        status: pass
      - kind: other
        ref: "diff of both renamed files against the copies of the old ones, with the names substituted"
        status: pass
      - kind: integration
        ref: "bash scripts/governance/test-list-pr-files.sh (25 passed, 0 failed)"
        status: pass
    human_judgment: false
  - id: D2
    description: "The governance workflow names the renamed script, and every script it names exists and is executable"
    verification:
      - kind: other
        ref: "grep of the run line in .github/workflows/governance.yml and test -x of each named script"
        status: pass
    human_judgment: false
  - id: D3
    description: "No live text has the old name; the records and dated ADR notes keep it"
    verification:
      - kind: other
        ref: "git grep of the old name outside the record paths (no hit, status 1) and awk over each ADR above More Information"
        status: pass
    human_judgment: false
  - id: D4
    description: "ADR-0015, ADR-0018 and ADR-0041 have a dated note and a new date, and ADR-0003 is unchanged"
    verification:
      - kind: other
        ref: "note-date loop over the three ADRs and git diff --quiet 12855039 on ADR-0003"
        status: pass
    human_judgment: false
  - id: D5
    description: "renovate.json5 differs in comments only, with the same extracted dependencies and proposed updates"
    verification:
      - kind: other
        ref: "comment-stripped diff, then renovate --platform=local extract and lookup dry runs compared with the run before the change"
        status: pass
    human_judgment: false
  - id: D6
    description: "The todo on the name of the script is closed with its Outcome"
    verification:
      - kind: other
        ref: "file checks on the completed todo"
        status: pass
    human_judgment: false
  - id: D7
    description: "governance-success runs the renamed script on the pull request"
    verification: []
    human_judgment: true
    rationale: "Only the governance run of the pull request, after the governance-approved label, shows it"

duration: 14min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-ikk: Name the check of the governed files after its rule

**`scripts/governance/check-pr.sh` is now `check-governed-files.sh` and its test `test-check-governed-files.sh`, with
every live text, three ADR notes and the closed todo in one commit.**

## Performance

- **Duration:** about 14 min
- **Started:** 2027-01-01T06:57:29Z
- **Completed:** 2027-01-01T07:11Z
- **Tasks:** 1
- **Files changed:** 17 (three of them renames)

## Task Commits

1. **Task 1: Name the script after the rule it holds** - `bd60a623` (refactor)

This SUMMARY is not committed; the orchestrator commits the planning documents.

## The two approved renames

Each ran as its own `git mv` call, and no permission check refused either one:

- `git mv scripts/governance/check-pr.sh scripts/governance/check-governed-files.sh`
- `git mv scripts/governance/test-check-pr.sh scripts/governance/test-check-governed-files.sh`

The executor did not receive the approval from the author directly. It relied on the dispatch prompt, which reports
that the author allowed exactly these two commands on 2027-01-01.

## Governed files touched

Eight paths, old and new names counted:

- `.github/workflows/governance.yml`
- `renovate.json5`
- `scripts/governance/check-pr.sh` and `scripts/governance/check-governed-files.sh`
- `scripts/governance/test-check-pr.sh` and `scripts/governance/test-check-governed-files.sh`
- `scripts/governance/test-governed-paths.sh`
- `scripts/governance/test-list-pr-files.sh`

Apart from the two renames, every change of a governed file went through the Edit tool. No prompt was declined and no
edit was refused. The patch of the plan held no governed file.

## Decisions Made

None beyond the plan.

## Deviations from Plan

The texts of the plan applied as written, and every count matched. Differences in how the run went:

- The lint ran in two halves, as the dispatch asked. The `eol` step skips an uncommitted tree, so it ran again on the
  commit.
- The copy directory was made with `mktemp -d` under the session scratchpad.
- The executor read the position, todo and blocker sections of STATE.md after the commit, not before the task.

## Verification

The content checked before the commit was the staged tree. The commit holds exactly that tree (`git status` was empty
after the hooks). Checks marked "staged" ran on base `7b47cb7b` plus that tree.

| Command | Result | Ran on |
| ------- | ------ | ------ |
| `bash scripts/governance/test-check-governed-files.sh` | 172 passed, 0 failed | staged |
| `diff` of both renamed files against the old copies, names substituted | no output | staged, again on `bd60a623` |
| `bash scripts/governance/test-list-pr-files.sh` | 25 passed, 0 failed | staged |
| `bash scripts/governance/test-governed-paths.sh` | 2 passed, 0 failed | staged |
| workflow run line and `test -x` of each script | pass | staged, again on `bd60a623` |
| dated note of the three ADRs | pass | staged, again on `bd60a623` |
| closed todo checks | pass | staged, again on `bd60a623` |
| line count in CONCERNS.md (1029) | pass | staged, again on `bd60a623` |
| `git grep` of the old name in live text | no hit, status 1 | staged, again on `bd60a623` |
| `awk` over the ADR texts above their notes | no hit | staged, again on `bd60a623` |
| `git diff --quiet 12855039 -- docs/adr/0003-governance-gate-trust-boundary.md` | unchanged | staged, again on `bd60a623` |
| comment-stripped `diff` of `renovate.json5` | no output | staged, again on `bd60a623` |
| Renovate extract dry run, stats compared | same (63 files, 185 dependencies) | staged |
| Renovate lookup dry run, proposals compared | same | staged |
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords checkImageReferences checkClaudeGovernanceSettings architectureTest spotlessCheck --console=plain --no-watch-fs` | BUILD SUCCESSFUL; the three `architectureTest` tasks, `checkImageReferences` and `checkClaudeGovernanceSettings` came from the build cache | staged |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0, 18 passed, `eol` skipped (uncommitted tree) | staged |
| `env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation` | exit 0, 1 passed (502s) | staged |
| `env -u GH_TOKEN mise x -- scripts/lint.sh eol` | exit 0, 1 passed | `bd60a623` |

Qodana, Kover and module `check` tasks were not needed, because no Kotlin or Gradle file changed.

## Issues Encountered

None.

## Next Steps

- STATE.md still lists the pending todo, whose file has moved. The orchestrator drops that line.
- Run the whole lint after the last commit and before the push.
- The pull request needs the `governance-approved` label; its governance run then proves the renamed script.
- The copies are in `/private/tmp/claude-501/s/981678287455/scratchpad/ikk.Xnh8Un`.

## Self-Check: PASSED

The renamed script, its test, the closed todo and this file exist, and `bd60a623` is on the branch.
