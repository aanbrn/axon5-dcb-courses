---
phase: quick-261231-dwo
plan: 01
subsystem: docs
tags: [tooling-page, adr-0029, adr-0048, detekt, skills]
requires: []
provides:
  - docs/tooling.md as the tool reference and the how-tos for people
  - ADR-0014 with the review criteria and the records of both skill surveys
  - ADR-0035 with the decision and the known causes of the compiler-error gate
affects: [skill re-selection, dependency updates, F11]
actuals:
  tokens: 49193
  tasks: 3
  commits: 3
plan_head_before: 501fd6b75ba373bdb793ce49d5eddf0712ad03cf
plan_head_after: 1dabdaf398f1d0dbb8ef200d538c1f449c346249
tech-stack:
  added: []
  patterns: []
key-files:
  created:
    - .planning/todos/completed/2026-12-20-trim-docs-tooling-md-to-tool-reference-and-person-how-tos.md
  modified:
    - docs/tooling.md
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md
    - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt
    - build-logic/build.gradle.kts
    - renovate.json5
    - .github/CONTRIBUTING.md
    - .github/SECURITY.md
    - scripts/lint/claude-md.sh
key-decisions:
  - "The decisions of the plan were applied as written; none was added during execution"
requirements-completed: [TOOL-01, AIDEV-01, AIDEV-03, DOC-03]
coverage:
  - id: D1
    description: "The page holds only the tool reference and the how-tos for people, in 380 lines"
    requirement: DOC-03
    verification: []
    human_judgment: true
    rationale: "Only the author confirms that a page is clear and holds what a person needs (ADR-0044)"
  - id: D2
    description: "Every text taken off the page stands at its owner, and no table row is lost"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "python3 -I build/dwo/proof <PLAN.md> 1f7fc56b (132 quotes, 69 + 29 rows)"
        status: pass
    human_judgment: false
  - id: D3
    description: "Every link to a heading resolves and the links form no cycle"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh --skip shell-tests-and-isolation (link-anchors, link-cycles)"
        status: pass
    human_judgment: false
  - id: D4
    description: "The compiler-error gate names ADR-0035 and behaves as before"
    requirement: TOOL-01
    verification:
      - kind: integration
        ref: "mise x -- ./gradlew :build-logic:check (QualityGatesFunctionalTest)"
        status: pass
    human_judgment: false
  - id: D5
    description: "The todo is closed with its outcome and unit F10 is marked done"
    verification:
      - kind: other
        ref: "test ! -e pending/<todo> && grep of the Outcome heading and of the F10 done line"
        status: pass
    human_judgment: false
duration: 40min
completed: 2026-12-31
status: complete
---

# Quick task 261231-dwo: Trim docs/tooling.md Summary

**`docs/tooling.md` went from 1001 to 380 lines and holds only the tool reference and the how-tos for people; every
moved text stands at its owner.**

## Performance

- **Duration:** about 40 min, gates included
- **Completed:** 2026-12-31
- **Tasks:** 3 of 3
- **Files:** 33 paths changed besides the plan and this summary

## Task Commits

1. **Task 1 (tracer): the causes of detekt's compiler errors** - `f093d695` (docs)
2. **Task 2: every other text to its owner, the new page** - `9577aafe` (docs)
3. **Task 3: close the todo, mark F10 done** - `1dabdaf3` (docs)

The tracer gate passed: its verify command ran again on the committed content of `f093d695` before task 2 started.

## Accomplishments

- A person installs, runs and updates the tools from one page, with a new section Dependency updates.
- ADR-0014 owns the review criteria (1 to 16) and keeps both survey tables as records.
- ADR-0035 owns the compiler-error gate, and the message of the gate names it.

## Verification

| Command | Result | Ran on |
|---|---|---|
| `git apply --reverse --check build/dwo/gate build/dwo/causes` | exit 0 | `f093d695` |
| `mise x -- ./gradlew :build-logic:check checkAdrs checkUpstreamRecords architectureTest spotlessCheck --console=plain --no-watch-fs` | BUILD SUCCESSFUL in 6m 16s; again BUILD SUCCESSFUL after the commit | content of `f093d695` |
| `python3 -I build/dwo/proof <PLAN.md> 1f7fc56b` | `132 quotes, 69 + 29 rows`, exit 0 | content of `9577aafe` |
| `git apply --reverse --check build/dwo/governed` | exit 0 | content of `9577aafe` |
| `mise x -- ./gradlew checkToolingInventory checkAdrs checkUpstreamRecords architectureTest spotlessCheck --console=plain --no-watch-fs` | BUILD SUCCESSFUL (inputs found in the build cache) | content of `9577aafe` |
| `mise x -- scripts/lint.sh link-anchors link-cycles typos vale renovate claude-md claude-md-citations` | `7 steps, 7 passed` | content of `9577aafe` |
| `mise x -- scripts/lint/test-claude-md.sh` | `124 passed, 0 failed` | content of `9577aafe` |
| The closed-todo test of task 3 | exit 0 | content of `1dabdaf3` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | `19 steps, 19 passed, 0 failed, 0 skipped, 0 partial` | `1dabdaf3` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | `1 step, 1 passed, 0 failed` | `1dabdaf3` |
| `mise x -- ./gradlew build --console=plain --no-watch-fs`, first run | BUILD FAILED: `AxonServerSerializationIntegrationTest > initializationError` | `1dabdaf3` |
| The same command, second run | BUILD SUCCESSFUL in 1m 17s; the ten integration test classes ran, 31 tests, 0 failures | `1dabdaf3` |
| `mise x -- scripts/qodana.sh` | exit 0, `0 problem detected`, `analysing the committed HEAD 1dabdaf3` | `1dabdaf3` |

`git diff --stat --no-renames 1f7fc56b` listed the paths of `files_modified` and the plan only, and `.claude/CLAUDE.md`
and `.planning/STATE.md` are unchanged.

No dry run of Renovate was made. `renovate.json5` gained two comment lines, the proof script fails when anything else
in the file changed, so Renovate reads the same configuration (decision of the plan). The `renovate` lint step passed; it
warned that RE2 is not usable on this machine.

## Review questions of ADR-0029

1. **One purpose:** yes. The page is the reference and the how-tos of the tools. ADR-0014 is about how third-party skills
   and servers are chosen; the criteria and the verdicts are its input. ADR-0035 holds three gates of one analysis.
2. **Written only here:** yes for the moved texts, with two exceptions that the plan keeps. The section on Docker stays
   byte for byte, because the todo of 2026-12-30 on the colima settings owns its copies. What doctor shows in a linked
   worktree stands on the page for a person and in `orchestrate-gsd` for the agent.
3. **Links one way:** yes. `link-cycles` found no cycle, and the page names neither file of `.github`.
4. **Name states the purpose:** yes. The title of ADR-0035 now names the compiler-error gate; no file is renamed.
5. **Right place:** yes. People read `docs/tooling.md`, agents load the skills that took the procedures, records hold the
   reasons and verdicts, and a note about a file stands in that file. The places compared for each text are in the mapping
   table of the plan.

## Deviations from Plan

The texts of the plan were applied as they stand. Two points of execution differ:

- The first full build failed in one integration test class, because the Axon Server container did not answer its
  readiness probe in time. The machine was under load (load average 13 to 23), and the change touches no file of
  `:command-service`. The same build passed on the same commit, with no change.
- The per-plan ledger file of the executor was not written into the shared `.git`. `plan_head_before` is the plan commit,
  and `commits` is `git rev-list --count 501fd6b7..HEAD` before this summary.

## Issues Encountered

- ADR-0004 cites the page for the install flags `--claude --local`, which neither the old page nor the new one holds. The
  defect is older than this task and was not changed.

## Known Stubs

None.

## User Setup Required

None.

## Next Phase Readiness

The pull request needs the label `governance-approved`: `renovate.json5`, both files of `.github`,
`build-logic/build.gradle.kts`, `DetektCompilerErrorGate.kt` and `scripts/lint/claude-md.sh` are governed.

## Self-Check: PASSED

- The completed todo exists and the pending one is gone.
- `f093d695`, `9577aafe` and `1dabdaf3` are ancestors of HEAD.

---
*Quick task: 261231-dwo*
*Completed: 2026-12-31*
