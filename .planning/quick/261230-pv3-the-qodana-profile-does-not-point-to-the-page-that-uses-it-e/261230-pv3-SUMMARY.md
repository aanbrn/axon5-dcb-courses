---
phase: quick-261230-pv3
plan: 01
subsystem: ci
tags: [qodana, inspection-profile, coupling]

requires: []
provides:
  - "A header of the Qodana profile that cites ADR-0018 and names no artifact that uses the profile"
affects: [ci]

actuals:
  tokens: 546
  tasks: 1
  commits: 1
plan_head_before: 72303aea176ffe83b5d25a104de2c0e70f9e0b2b
plan_head_after: 62c2d76b8257fcb110c5377c863d3ad40c2119b6

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .qodana/profiles/courses.xml
    - .planning/todos/completed/2026-12-20-drop-the-pointer-to-docs-tooling-md-from-the-qodana-profile.md

key-decisions:
  - "None - followed the plan"

requirements-completed: [CICD-01]

coverage:
  - id: D1
    description: "The header of the profile names neither docs/tooling.md nor checkQodanaConfiguration, and no element of the profile changed"
    requirement: CICD-01
    verification:
      - kind: other
        ref: 'test "$(git hash-object .qodana/profiles/courses.xml)" = e552a7eac9dd1bdb0b6fa3db4d06e2c27c09376e'
        status: pass
    human_judgment: false
  - id: D2
    description: "checkQodanaConfiguration accepts the profile"
    requirement: CICD-01
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkQodanaConfiguration spotlessCheck --console=plain --no-watch-fs"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo about the pointer to docs/tooling.md is closed with its outcome"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles link-anchors"
        status: pass
    human_judgment: false

duration: 2min
completed: 2026-12-30
status: complete
---

# Quick 261230-pv3: The Qodana profile does not point to the page that uses it

**The header of the Qodana profile no longer names the build check or the page that use the profile; ADR-0018 is the
only document it cites.**

## Performance

- **Duration:** 2 min
- **Started:** 2026-12-30T12:15:12Z
- **Completed:** 2026-12-30T12:17:04Z
- **Tasks:** 1
- **Files modified:** 2

## Accomplishments

- The sentence that named `checkQodanaConfiguration` and `docs/tooling.md` is gone from the header. No element of the
  profile changed.
- `docs/tooling.md` is unchanged and still names `.qodana/profiles/courses.xml` in its import steps.
- The todo is in `.planning/todos/completed/` with an `## Outcome` section.

## Task Commits

1. **Task 1: Drop the sentence that points to the users of the Qodana profile** - `62c2d76b` (docs)

## Files Created/Modified

- `.qodana/profiles/courses.xml` - header of the profile, one sentence shorter (governed path)
- `.planning/todos/completed/2026-12-20-drop-the-pointer-to-docs-tooling-md-from-the-qodana-profile.md` - closed todo,
  moved from `.planning/todos/pending/`

## Governed path

- `.qodana/profiles/courses.xml` was changed with the Edit tool only. No prompt was declined and no command was refused.
- The pull request needs the label `governance-approved`.

## Verification

All commands ran on commit `62c2d76b`, and first on the staged content of the same tree before the commit.

| Command | Result |
|---------|--------|
| `mise x -- ./gradlew checkQodanaConfiguration spotlessCheck --console=plain --no-watch-fs` | `BUILD SUCCESSFUL` |
| `test "$(git hash-object .qodana/profiles/courses.xml)" = e552a7eac9dd1bdb0b6fa3db4d06e2c27c09376e` | exit 0 |
| `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles link-anchors` | exit 0, 7 steps passed |

- The report of the check reads `profile courses: 3 tools (1 switched off), 2 entry points, 2 excludes`.
- `checkQodanaConfiguration` was `FROM-CACHE` in the run before the commit (the build cache held a result for identical
  inputs) and `UP-TO-DATE` in the run on the commit.
- `vale` reported 0 errors and 5 warnings, all in `docs/adr/0030`, `docs/adr/0050` and `docs/agent-skills-survey.md`,
  which this task does not change.

**Not run here, on purpose:**

- Of the lint, only the steps that the plan names ran. The orchestrator runs the whole lint once on the merged branch of
  the batch.
- No Qodana (`scripts/qodana.sh`): only a comment changed and no Kotlin or Gradle file did. The CI job Qodana runs with
  the changed profile.

## Outside this item

These places name `checkQodanaConfiguration` in the same way and are left as they are:

- `.qodana/entry-points.xml:8`
- `qodana.yaml:14`
- `qodana.yaml:24`

## Decisions Made

None - followed the plan as specified.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None.

## Left to the orchestrator

- `.planning/STATE.md`: its Pending Todos list still links the todo at its old `pending/` path.
- The done line of unit F8 in the work plan.

## Next Phase Readiness

Ready to merge into the branch of the batch. No blockers.

## Self-Check: PASSED

The three files exist, the pending todo is gone and commit `62c2d76b` is on the branch.
