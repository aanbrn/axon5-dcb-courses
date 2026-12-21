---
phase: quick-261221-htn
plan: 01
subsystem: tooling
tags: [agent-skills, spike-findings, renovate, typos, konsist, adr-0029]

requires: []
provides:
  - "Spike sources have one home, .planning/spikes/; the spike-findings skill holds only SKILL.md and references/"
  - "No live file outside the planning records names the removed sources/ copy"
affects: [spike-findings skill, renovate docker-compose scope, code-rules KDoc]

actuals:
  tokens: 4000
  tasks: 3
  commits: 3

plan_head_before: f3886c02dcd2f7d87f45ba271ab88696efb99b17
plan_head_after: c4b6a2a8278d04bf1460e7c105ace13c8d311a6f

tech-stack:
  added: []
  patterns: ["one home per fact (ADR-0029 question 2)"]

key-files:
  created: []
  modified:
    - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/container-images.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/decision-capture-and-retries.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md
    - renovate.json5
    - _typos.toml
    - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt
    - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
    - docs/agent-skills-survey.md
    - .planning/todos/completed/2026-12-20-drop-the-copied-spike-sources-from-the-spike-findings-skill.md

key-decisions:
  - "Keep the Processed Spikes list and .gitignore unchanged (planning decisions 1 and 3)"

requirements-completed: [AIDEV-03]

duration: 27min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-htn Plan 01: Drop the copied spike sources Summary

**The 47 copied spike source files are gone from the spike-findings skill; its Source Files section and four reference files now point at the tracked record in `.planning/spikes/`, and the Renovate glob, typos pattern, KDoc and survey note that named the copy are removed.**

## Performance

- **Duration:** 27 min (Qodana 14 min, shell-tests 5 min of it)
- **Started:** 2026-12-21T06:25:00Z
- **Completed:** 2026-12-21T06:52:00Z
- **Tasks:** 3
- **Files modified:** 11 edited or moved, 47 deleted

## Accomplishments

- Re-checked the stop condition, found it clear, and deleted the copy directory (47 files, each equal to its tracked original).
- Repointed the Source Files section and the eight pointers of the reference files at existing paths under `.planning/spikes/`; the section also tells a later wrap-up to copy nothing into the skill.
- Removed the leftovers: the `.claude/skills/spike-findings-*/sources/**` element of the docker-compose `ignorePaths`, the `mis-set` typos pattern, two KDoc passages and the future tense of the survey note.
- Closed the todo of 2026-12-20 with an Outcome section.

## Task Commits

1. **Task 1: re-check the stop condition, delete the copy, repoint the skill** - `a11bd305` (docs)
2. **Task 2: remove the leftovers that named the copy** - `03f983f6` (chore)
3. **Task 3: close the todo** - `c4b6a2a8` (docs)

## Stop-condition check (Task 1 step 2)

GSD version found: 1.25.0 (`.claude/gsd-core/VERSION`, equal to `governance/gsd-version`). `G` was `/Users/afanasyev/Development/axon5-dcb-courses/.claude`, because the worktree has no `.claude/gsd-core`.

- (a) `grep -n 'processed_spikes' $W` printed `32:   - If yes: read its `processed_spikes` list from the metadata section and filter those out`.
- (b) `grep -n '^For each included spike:' $W` printed `89:For each included spike:`.
- (c) `grep -n 'No unprocessed spikes found' $W` printed `37:No unprocessed spikes found in `.planning/spikes/`.`.
- (d) `grep -rn 'sources/' $G/gsd-core $G/commands $G/agents | grep -i spike` printed lines 95, 130, 176 and 312 of `workflows/spike-wrap-up.md` only.
- (e) The Processed Spikes list equals the spike directories (001-005): the comparison printed `EQUAL`.
- (f) `find sources -type f | wc -l` printed 47, and the `cmp` loop printed no `DIFF` line.

The condition does not fire; the deletion went ahead.

## Deviations from Plan

### Open finding (not auto-fixed): the Renovate extract gate counts 12 package files under `.planning/spikes/`

**[Rule 4 - config scope, reported not changed]** Task 2's extract gate
`grep -cE '"packageFile": ?"(\.planning/spikes|\.claude/)' renovate.log` printed **12**, not 0. The plan's baseline
(HEAD=0) did not hold. The 12 lines are the Gradle files of the spike build (`.planning/spikes/build.gradle.kts`,
`settings.gradle.kts`, `gradle.properties` and the `build.gradle.kts` of spikes 001, 002, 003, 005), which the
**gradle** manager extracts: its manager-scope `ignorePaths` is `["scripts/ci/**"]` and never skipped `.planning/`.
This change touched only the docker-compose manager, and that manager now extracts exactly one file (`compose.yaml`,
`Matched 1 file(s) for manager docker-compose`), so the goal of this task holds. No `.claude/` file is extracted. The
12 lines predate this change (no gradle manager setting changed); I did not run a base-commit dry run to measure them
at `f3886c02`. Closing the gap means adding `".planning/spikes/**"` to the gradle `ignorePaths` of the governed
`renovate.json5`, which changes which files Renovate updates; that is the author's call and was not in the plan, so I
left it. The truth of the plan "a Renovate extract dry run extracts no package file under `.planning/spikes/`" is
therefore **not met** for the gradle manager. Exit status of the run was 0 and 110 package files were extracted.

### Auto-fixed issues

None.

**Total deviations:** 0 auto-fixed, 1 open finding for the orchestrator.

## Issues Encountered

- The worktree has no untracked `.claude/gsd-core`, so the workflow and `gsd-tools` were read from the main checkout (planning decision 8).
- The Bash tool moved Qodana and the full lint to the background after 180 s; both were awaited on their logs and ended with exit 0.

## ADR-0029 review (the whole of each touched artifact)

Answers to the four questions (purpose in one sentence; every rule written only at its owner; links point at owners; the name states the purpose):

| Artifact | Q1 | Q2 | Q3 | Q4 | Note |
| --- | --- | --- | --- | --- | --- |
| spike-findings `SKILL.md` | yes | yes | yes | yes | Q2 was the "no" this change fixes: one home for the sources. |
| the four reference files | yes | yes | yes | yes | Their Origin lines now point at the record. |
| `renovate.json5` | yes | yes | yes | yes | The docker-compose scope names only the spike record. The gradle manager gap above is a scope question, not a duplicated rule. |
| `_typos.toml` | yes | yes | yes | yes | Each pattern silences one finding; the removed one silenced none. |
| `ArchitectureScopes.kt` KDoc | yes | yes | yes | yes | It owns the scope fact. |
| `CompilerSuppressionArchitectureTest.kt` KDoc | yes | yes | yes | yes | The restated scope fact was the second "no" and is removed. |
| `docs/agent-skills-survey.md` | yes | yes | yes | yes | States the current state. |

No "no" remains that a pending todo covers or that needs reporting. The pending todo "Check the spike-wrap-up output path when adopting the skills plugin" stays as it is.

## Owners of the rules the change touched

- One home per fact: ADR-0029, question 2 of Confirmation; the decision to keep `.planning/spikes/` is the author's of 2026-12-20.
- Tracked `.claude/` files: ADR-0014 (section Tracked files), the exceptions of `.gitignore` and the claude-tracking step of `scripts/lint.sh`; none changed.
- What a spike wrap-up writes: `.claude/gsd-core/workflows/spike-wrap-up.md` (upstream, not edited).
- Which files the Konsist scopes read: the KDoc of `ArchitectureScopes`.
- Which typos findings a pattern silences: `_typos.toml`.
- Which files the docker-compose manager reads: the manager-scope `ignorePaths` of `renovate.json5`.

## Governance note

The pull request touches the governed `renovate.json5` and `_typos.toml` and needs the author's `governance-approved` label.

## Known Stubs

None.

## Threat Flags

None. No new endpoint, auth path or file access pattern.

## Verification

All commands ran from the worktree root, through `mise x --` where it applies.

| Command | Result | Commit |
| --- | --- | --- |
| Task 1 verify (`test ! -e sources`, no `sources/` text, Source Files section names `.planning/spikes/`, Processed Spikes equal spike directories, every named path exists, at least 8 spike paths) | `GATES_OK`; 9 distinct paths, all present | working tree before `a11bd305` |
| `git ls-files -- .claude/skills/spike-findings-axon5-dcb-courses` | 5 files (`SKILL.md` and 4 references) | `a11bd305` |
| `mise x -- scripts/lint.sh claude-tracking reuse latin-script link-cycles typos` | 5 steps, 5 passed | before `a11bd305` |
| Task 2 grep gates (spike-only `ignorePaths` = 1, `mis-set` = 0, `vendored spike` = 0, `claude/skills` in ArchitectureScopes = 0, survey note before 0 and after 1) | `GREP_GATES_OK` | before `03f983f6` |
| `mise x -- ./gradlew spotlessApply --console=plain` | `BUILD SUCCESSFUL`; ktfmt rewrapped the KDoc, Prettier realigned the survey table | before `03f983f6` |
| `mise x -- scripts/lint.sh renovate typos vale` | 3 steps, 3 passed (renovate config validated) | before `03f983f6` |
| `mise x -- ./gradlew :code-rules:check :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain` | `BUILD SUCCESSFUL in 37s` | before `03f983f6` |
| `LOG_LEVEL=debug mise x -- renovate --platform=local --dry-run=extract` | exit 0; 110 package files; docker-compose manager matched 1 file; 12 package files under `.planning/spikes/` from the gradle manager (see the open finding); 0 under `.claude/` | `03f983f6` |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261221-htn" scripts/qodana.sh` | exit 0, "0 problem detected" | `03f983f6` |
| `mise x -- scripts/lint.sh` (all steps, shell-tests included) | 15 steps, 15 passed | `c4b6a2a8` |
| `mise x -- reuse lint` | compliant with REUSE 3.3 | `c4b6a2a8` |
| `git diff --name-status f3886c02..HEAD` | the 47 deletions, the 10 modified files of `files_modified` and the moved todo; nothing else | `c4b6a2a8` |

Not run: a Renovate lookup dry run (planning decision 5: the change touches no update rule or group).

## Self-Check: PASSED

- The five skill files exist and the `sources/` directory does not.
- Commits `a11bd305`, `03f983f6` and `c4b6a2a8` are ancestors of HEAD; `git rev-list --count f3886c02..HEAD` printed 3.
- The completed todo exists and the pending one does not.
- Caveat recorded above: the gradle-manager extract count is not 0.
