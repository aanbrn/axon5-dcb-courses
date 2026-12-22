---
phase: quick-261222-gpi
plan: 01
subsystem: tooling
tags: [claude-md, codebase-map, adr-0029, documentation]

requires: []
provides:
  - "Hand-written part of .claude/CLAUDE.md without the routing bullet and the restated decisions"
  - "Codebase map that names catalog keys, pin files and value owners instead of copies"
  - "Section 5 of the write-codebase-map skill, which keeps that at the next map refresh"
affects: [map-codebase, generate-claude-md, orchestrate-gsd]

actuals:
  tokens: 16234
  tasks: 2
  commits: 3
commits: 3
plan_head_before: 530fdf40ae3ce1e2034faa9663f02f58dad02b80
plan_head_after: 26fd56ef8ea7349e3e59bc879ca12fe3f66801a3

tech-stack:
  added: []
  patterns:
    - "A map document names the owner of a version or any other value"

key-files:
  created:
    - .planning/todos/completed/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md
    - .planning/todos/completed/2026-12-20-name-catalog-keys-and-pin-files-instead-of-versions-in-map-d.md
  modified:
    - .claude/CLAUDE.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .claude/skills/write-codebase-map/SKILL.md
    - .planning/codebase/ARCHITECTURE.md
    - .planning/codebase/CONCERNS.md
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/INTEGRATIONS.md
    - .planning/codebase/STACK.md
    - .planning/codebase/STRUCTURE.md
    - .planning/codebase/TESTING.md

key-decisions:
  - "The two triggers of the Worktree procedures bullet live in the skill descriptions, not in a routing line (D-01)"
  - "A map document names the owner of a version or any other value instead of copying it (D-06, D-08)"

requirements-completed: [AIDEV-02, AIDEV-03, INFRA-09]

coverage:
  - id: D1
    description: "CLAUDE.md hand-written part names its owners: no routing bullet, Decision Precedence by ID, one test fixtures rule"
    verification:
      - kind: other
        ref: "Task 1 verify block of 261222-gpi-PLAN.md on 51d04803"
        status: pass
    human_judgment: false
  - id: D2
    description: "No map document copies a version, a record range, a coverage percentage or a policy licence identifier"
    requirement: INFRA-09
    verification:
      - kind: other
        ref: "Task 2 verify block of 261222-gpi-PLAN.md on 26fd56ef (Gates A, B, C and the D-08 gates)"
        status: pass
    human_judgment: false
  - id: D3
    description: "Wording of section 5 of write-codebase-map and of the replaced map lines"
    verification: []
    human_judgment: true
    rationale: "Whether a text is clear is decided by the author alone (ADR-0029 Confirmation)"

duration: 15min
completed: 2026-12-22
status: complete
---

# Quick task 261222-gpi: CLAUDE.md and the codebase map name their owners Summary

**The hand-written part of `.claude/CLAUDE.md` and the codebase map name the owner of each rule, version and listed
value instead of restating it, and both todos are completed.**

## Performance

- **Duration:** about 15 min
- **Started:** 2026-12-22T05:53:04Z
- **Completed:** 2026-12-22T06:08:27Z
- **Tasks:** 2
- **Files changed:** 12 (10 modified, 2 todos moved)

## Task commits

1. **Task 1** (tracer): `51d04803` docs(quick-261222-gpi): drop the routing bullet and restated decisions from CLAUDE.md
2. **Task 2**: `a9162e3a` docs(quick-261222-gpi): name the owner of each version and copied value in the codebase map
3. **Task 2 fix**: `26fd56ef` docs(quick-261222-gpi): drop three more copied values from the codebase map

This SUMMARY, `STATE.md` and the PLAN are left uncommitted for the orchestrator. `STATE.md`, `ROADMAP.md` and
`REQUIREMENTS.md` were not edited.

The tracer feedback gate (interactive, `end-of-phase`, automated verify only) passed, so no checkpoint was raised.

## Deviations from Plan

**1. [Plan D-07] Three more copied values fixed in touched documents** (`26fd56ef`)

- **Found during:** the ADR-0029 review of Task 2.
- **Issue:** `CONCERNS.md` held a stale ADR count ("27 ADRs", `docs/adr/` holds 48), and `STACK.md` copied the retry
  settings of `application.yml` and the daemon JVM arguments of `gradle.properties`. No pending todo covers them.
- **Fix:** each line names the owner instead. No generated line of `.claude/CLAUDE.md` changed.
- **Verification:** `spotlessCheck` and the Task 2 verify block again, on `26fd56ef`.

**2. Commit trailer**

- The task asked for `Claude Sonnet 5.5`. The three commits carry `Co-Authored-By: Claude Sonnet 5.6`, the model that
  ran the task and the line the session's attribution instruction gives.

**3. E1-03 sent with a wider `old_string`**

- The harness refused an Edit of part of the protected skill frontmatter and asked for the whole frontmatter from the
  first line. The Edit was sent that way. The resulting change is exactly the planned clause.

**Total:** 1 change beyond the edit table, 2 differences of execution. No scope change.

## ADR-0029 review

Out of scope by D-07:

- The 120-column limit copied in `CONVENTIONS.md` and `STACK.md`: the pending todo "Make maxLineWidth the one owner of
  the line width" covers it.
- The text of the test fixtures rule in the governed sources of `checkTestFixtures`: the check's own message and
  description, not a restated rule.

Pending todos that name touched files and stay open: "Give the shell-test isolation rule one owner and a named step",
"Move the two amendments of ADR-0010 to their owners", "Make ADR-0029 Confirmation the only text of the review
trigger", "Write the CLAUDE.md section map and marker grammar in one sourced file", "Refuse a quick task started
without validation", "Move STATE_CHANGING_COMMANDS into its own file", "Rename docs/performance.md to
docs/build-performance.md" and the two renames of the subscribe and unsubscribe packages and results.

**Left unfixed and not covered by a pending todo** (for the orchestrator to decide; D-07 allows an open "no" only with a
todo, and a new todo path is outside the plan's allowlist):

- `CONCERNS.md`: line counts of the code and of the largest scripts, `max-retries: 25` with "26 attempts" in the
  conflict diagnosis entry, and the CI timeouts quoted in two incident entries. They read as measurements and incident
  facts of a dated analysis, so they were not rewritten.
- `ARCHITECTURE.md` and `INTEGRATIONS.md`: code constants in descriptions, such as the 4 daemon threads of the retry
  executor.
- The review did not check every sentence of the seven map documents for restated rules.

## Verification

All commands ran from the worktree root.

| Command                                                                 | Result                                                    | Commit     |
| ----------------------------------------------------------------------- | --------------------------------------------------------- | ---------- |
| `mise x -- ./gradlew spotlessCheck --console=plain` (before the commit) | `BUILD SUCCESSFUL`                                        | each of 3  |
| Task 1 verify block, run as one script                                  | exit 0, lint 7 of 7 steps passed                          | `51d04803` |
| Task 2 verify block, run as one script                                  | exit 0, Gates A, B, C empty, lint 17 of 17, spotless pass | `a9162e3a` |
| Task 2 verify block, run again                                          | exit 0, Gates A, B, C empty, lint 17 of 17, spotless pass | `26fd56ef` |

Both verify blocks end with the allowlist check against `origin/main` (merge base `067ab21d`), which passed: the branch
changes no path outside the plan's list, so no governed path and not `STATE.md`. Qodana did not run, because no Kotlin
or Gradle file changed.

## Known Stubs

None.

## User Setup Required

None.

## Self-Check: PASSED

## Orchestrator changes after execution

- The commit after the merge of the executor worktree resolved the items this summary left for a decision. The thread
  count and the shutdown wait of the conflict retry pool, copied in `ARCHITECTURE.md` and `INTEGRATIONS.md` and through
  them in the generated `.claude/CLAUDE.md`, now name `THREADS` and `SHUTDOWN_WAIT_SECONDS` of
  `CommandServiceConfigurationEnhancer.kt`. The `write-codebase-map` skill (section 5) now says that a concern of
  `CONCERNS.md` may state the value that it analyses, with its owner, and that a measurement stays as measured, so the
  remaining numbers of `CONCERNS.md` (line counts, `max-retries` with `application.yml:31`, CI timeouts of incidents)
  follow a stated rule.
