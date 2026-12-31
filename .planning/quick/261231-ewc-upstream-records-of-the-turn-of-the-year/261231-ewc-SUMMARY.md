---
phase: quick-261231-ewc
plan: 01
subsystem: docs
tags: [upstream-records, work-plan, gsd-core, axon-framework]
requires: []
provides:
  - Six upstream records and the work plan rows brought to 2026-12-31
  - Three rules in contribute-to-gsd-core (base of the lints, language lint, the two launchers)
affects: [upstream-contribution]
actuals:
  tokens: 10190
  tasks: 2
  commits: 2
commits: 2
plan_head_before: 14a5a5f0dfa1977f7d2ad5664e96ecb01c857710
plan_head_after: e793f0e1fe9e4b4450dbfd7e59770e4ffba1508b
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified:
    - docs/upstream/0001-decision-capture-extension-point.md
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
    - docs/upstream/0034-gsd-claude-md-section-fingerprint.md
    - docs/upstream/0036-gsd-quick-validate-default.md
    - docs/upstream/0039-conflict-diagnosis-lost-rejection.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .claude/skills/contribute-to-gsd-core/SKILL.md
key-decisions: []
requirements-completed: [UPS-01, UPS-03]
coverage:
  - id: D1
    description: "The six upstream records state what was published, reviewed and merged up to 2026-12-31"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "git apply -R --check ewc-records.diff; published-text script of the plan; ./gradlew checkUpstreamRecords checkAdrs spotlessCheck"
        status: pass
    human_judgment: true
    rationale: "The author confirms the changed Contract and Local CodeRabbit review sections (ADR-0030), and one sentence of UP-0022 is overtaken by a later event"
  - id: D2
    description: "The work plan rows state the milestone, the merged fix and the reviews that are awaited"
    verification:
      - kind: other
        ref: "git apply -R --check ewc-records.diff; scripts/lint.sh"
        status: pass
    human_judgment: false
  - id: D3
    description: "contribute-to-gsd-core names the base of the lints, the language lint and the two launchers"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "git apply -R --check ewc-skill.diff; scripts/lint.sh in two halves"
        status: pass
    human_judgment: false
duration: 12min
completed: 2026-12-31
status: complete
---

# Quick task 261231-ewc: Upstream records of the turn of the year Summary

**The upstream records and work plan rows now carry the reviews, merges and replies up to 2026-12-31, and
`contribute-to-gsd-core` holds the language lint with its base and the rule on `gsd_run` and `gsd_exec`.**

## Performance

- **Started:** 2026-12-31T05:20:42Z
- **Completed:** 2026-12-31T05:33:00Z
- **Tasks:** 2
- **Files modified:** 8

## Accomplishments

- UP-0022 has both reviews of open-gsd/gsd-core#7127, the merge, the fix of F1 and the widened contract.
- UP-0036, UP-0001, UP-0004, UP-0034 and UP-0039 end with their state of 2026-12-31, and UP-0039 stays `reported`.
- The skill has the three rules, each with its owner in gsd-core. Its `description` is unchanged.

## Task Commits

1. **Task 1: records and work plan rows** - `4f05e486` (docs)
2. **Task 2: the three rules of the skill** - `e793f0e1` (docs)

Both patches of the plan applied as they stand. The tracer check of Task 1 passed again on `4f05e486` before Task 2.

## Sources compared

The new statements were compared with the snapshot, the diffs in the two gsd-core checkouts and the Axon Framework
worktree, and a few read-only GitHub calls (the closing comment on #6653, `axon-5.4.4...d38c9eaba6` and the release
date of 5.4.4, the checks of #5338, the review requests on #7127).

Not verified here, taken from the plan's sources: the author's approvals and decisions, which agents reviewed what, the
skipped CodeRabbit runs, which tests fail on which commit, the probe with a link from outside the project, and the 1804
violations of the lint with a plain `next`. No gsd-core or Axon Framework test was run.

## Verification

| Command | Result | Commit |
| --- | --- | --- |
| `git apply -R --check ewc-records.diff` | exit 0 | `4f05e486` (staged, then committed) |
| the `python published` block of the plan, `python3 -I -` | `not in the records: []`, exit 0 | `4f05e486` |
| `mise x -- ./gradlew checkUpstreamRecords checkAdrs spotlessCheck --console=plain --no-watch-fs` | BUILD SUCCESSFUL | `4f05e486` |
| `mise x -- scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles` | 6 passed, 0 failed | `4f05e486` |
| `git apply -R --check ewc-skill.diff` | exit 0 | `e793f0e1` |
| `mise x -- ./gradlew spotlessCheck checkUpstreamRecords checkAdrs --console=plain --no-watch-fs` | BUILD SUCCESSFUL | `e793f0e1` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 passed, 0 failed (5 Vale warnings in files not changed here) | `e793f0e1` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 passed, 0 failed | `e793f0e1` |

No Qodana, because no code changed.

## Decisions Made

None - followed the plan.

## Deviations from Plan

No auto-fixes. Two points where the plan and the facts differ, both left as they are:

**1. UP-0022, "Next step", is overtaken.** The record says that the author is to request trek-e's review again. The
timeline of #7127 shows that the author did so at 05:20:56Z on 2026-12-31, as this run started. The text of the plan was
applied unchanged. Suggested replacement for the sentence: "The author requested trek-e's review again at 05:20:56Z on
2026-12-31, and the review is awaited. The record stays `reported`."

**2. The plan's `git diff --name-status 1f7fc56b HEAD` check lists two more files.**
`.github/actions/setup-mise/action.yml` and `gradle/libs.versions.toml` come from #398 and #396, which lie between
`1f7fc56b` and the base of this task. `git diff --name-status 14a5a5f0 e793f0e1` lists exactly the eight files.

The executor's on-disk commit ledger was not written, because it needs a redirect of a git command. The commit count was
measured with `git rev-list --count 14a5a5f0..HEAD`.

## Issues Encountered

None.

## Next Phase Readiness

Before the merge, the author confirms the changed Contract sections of UP-0001 and UP-0022, the second one with its
widening, and the Local CodeRabbit review sections of UP-0001, UP-0022 and UP-0036.

## Self-Check: PASSED

The eight files are in the two commits, and `4f05e486` and `e793f0e1` are ancestors of HEAD.

---
*Quick task: 261231-ewc*
*Completed: 2026-12-31*
