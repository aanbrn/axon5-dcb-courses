---
phase: quick-261221-tz3
plan: 01
subsystem: tooling
tags: [lint, agent_skills, governance, skills, adr-0004]

requires:
  - phase: quick-261221-q5e
    provides: the add-project-skill skill that now carries the mapping step
provides:
  - "governance/unmapped-skills.txt: the one list of tracked skills that no GSD agent loads, each with its reason"
  - "the skill-mapping step of scripts/lint.sh with fixture cases under env -i"
  - "verify-before-commit mapped to gsd-debugger in both configuration files"
affects: [add-project-skill, ADR-0004, ADR-0014, ADR-0043, docs/tooling.md]

actuals:
  tokens: 7600
  tasks: 3
  commits: 3

tech-stack:
  added: []
  patterns:
    - "a lint step that reads the git index and a JSON configuration, with every listing written to a file first"
    - "an exemption list on a governed path, each entry under its reason in comment lines"

key-files:
  created:
    - governance/unmapped-skills.txt
  modified:
    - scripts/lint.sh
    - scripts/test-lint.sh
    - .planning/config.json
    - governance/gsd-config-policy.json
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0014-claude-code-skills-and-mcp-servers.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - docs/tooling.md
    - .claude/skills/add-project-skill/SKILL.md
    - .planning/todos/completed/2026-12-12-check-that-every-project-skill-is-assigned-to-agents-or-kept.md

key-decisions:
  - "The list is governance/unmapped-skills.txt, named for what it holds (skills that agent_skills maps to no agent)"
  - "ADR-0004 owns the rule that every tracked skill is mapped or listed; ADR-0014, ADR-0043 and docs/tooling.md cite it"
  - "The one mapping change: gsd-debugger loads verify-before-commit"

requirements-completed: [AIDEV-02, AIDEV-05]

duration: 14 min
completed: 2026-12-21
status: complete
plan_head_before: 98c30039d5055a4636a4ab3592d1da18f16eb45f
plan_head_after: 943822c26b7d87bb5e36aa17d218c001104f0909
commits: 3
---

# Phase quick-261221-tz3 Plan 01: Skill assignment check Summary

**A `skill-mapping` lint step that fails when a tracked skill is neither mapped in `agent_skills` nor listed with a reason in
`governance/unmapped-skills.txt`, plus one mapping change (`verify-before-commit` for `gsd-debugger`).**

## Performance

- **Duration:** about 14 min of agent time, plus 5 min for the full lint run
- **Tasks:** 3 (1 tracer, 2 auto)
- **Files modified:** 11 (10 in task commits, one new)

## Accomplishments

- A skill added to `.claude/skills/` can no longer go unnoticed by the GSD agents. The new `skill-mapping` step fails
  on a tracked skill that no `agent_skills` list names and the list does not name, on an entry that names no tracked
  skill, on an entry that names a mapped skill, on an entry without a reason, and on a configuration, list or git
  listing that cannot be read. It passes on the tree: 15 tracked skills, 5 mapped, 10 listed.
- `governance/unmapped-skills.txt` holds the ten unmapped skills, each under its reason.
- The mapping was reviewed once (table below). One change: `gsd-debugger` now loads `verify-before-commit`, in
  `.planning/config.json` and `governance/gsd-config-policy.json`, with its row and reason in ADR-0004.
- ADR-0004 owns the rule. ADR-0014, ADR-0043 and `docs/tooling.md` cite it and the list. `add-project-skill` has the
  new step that makes the choice. The todo of 2026-12-12 is closed with an Outcome.

## Task Commits

1. **Task 1: the skill-mapping step, the list and the fixture cases** - `5eb37d63` (feat)
2. **Task 2: the debugger mapping in both files, ADR-0004 as owner, ADR-0014 citing the list** - `078f33e3` (feat)
3. **Task 3: the add-project-skill step, ADR-0043 and the tooling page citing the owner, the closed todo** -
   `943822c2` (docs)

## The mapping review (planning decision 5)

| Subject                                                                                                     | Verdict    | Reason                                                                                                                                                                                                  |
| ----------------------------------------------------------------------------------------------------------- | ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `gsd-debugger`                                                                                              | **change** | Gets `verify-before-commit`. It is a code-changing agent that commits its fix (`archive_session` runs `git commit`), and its Fix-Acceptance Guardrail checks the signals of the bug, not the module `check`, the architecture suite or Qodana. That is the failure behind the skill (2026-11-30, ADR-0004). |
| `gsd-planner` (spike findings, DCB, `axoniq-app-dev`)                                                       | keep       | It writes plans for agents, so `writing-for-readers` adds nothing. It commits no code, so `verify-before-commit` belongs to the agents that run its verify commands. It finds `upstream-contribution` through the manifest when an upstream plan comes. |
| `gsd-executor`, `gsd-phase-researcher`, `gsd-pattern-mapper`, `gsd-code-reviewer`, `gsd-verifier`, `gsd-doc-writer`, `gsd-codebase-mapper` | keep       | Each set still matches the reason in the agent table of ADR-0004, and no failure of a missing skill has been seen.                                                                                       |
| `gsd-code-fixer` (`verify-before-commit` only)                                                              | keep       | It fixes one review finding at a time, mostly in code. No fixer text has failed for lack of `writing-for-readers`, and `upstream-contribution` is not its work.                                          |
| `add-project-skill`                                                                                         | keep unmapped | The author's admission starts the procedure, which the main session takes, and it is rare, so a mapping costs context in every spawn (note of 261221-q5e).                                            |
| `complete-hand-made-pull-request`                                                                           | keep unmapped | The orchestrating session runs it and hands the planner and executors the pinned hash through the task description (D-04 of 261219-gtp).                                                           |
| `dependency-conflict-resolver`, `spring-context-di-reasoning`                                               | keep unmapped | Vendored, found by every agent through the manifest. Forcing them into every spawn costs context for rare failures (author decision of 2026-12-10).                                                  |
| `independent-reviews`                                                                                       | keep unmapped | The main session runs the reviews and starts the fresh agent and Codex itself.                                                                                                                          |
| `orchestrate-gsd`                                                                                           | keep unmapped | It is how the orchestrating session works. A dispatched agent runs no workflow.                                                                                                                         |
| `reconcile-knowledge`                                                                                       | keep unmapped | Runs at `ship:pre` in the main session, and the author approves each route (ADR-0032).                                                                                                                  |
| `select-agent-skills`                                                                                       | keep unmapped | The orchestrating session runs it and the author confirms each verdict.                                                                                                                                 |
| `update-dependencies`                                                                                       | keep unmapped | The main session takes in updates and merges only with approval. An agent of an update task finds it by description.                                                                                    |
| `upstream-contribution`                                                                                     | keep unmapped | The main session runs the reviews and approvals of ADR-0030. A mapping would load it into every plan and execution, most of which have no upstream text.                                              |

## Planning decisions and outcomes

1. **List location.** `governance/unmapped-skills.txt`, on the governed `governance/**`. Reasons live in comment lines
   directly above the entries and nowhere else. `governed-paths.txt`, the ask rules and `checkClaudeAskRules` needed no
   change (`checkClaudeAskRules` passes).
2. **Owner.** ADR-0004's `agent_skills` decision states the rule. ADR-0014, ADR-0043 and `docs/tooling.md` cite it and the
   list. The sentence of ADR-0004 that gave the reason for the vendored Kotlin skills moved into the list.
3. **Check.** A new shell step `skill-mapping` right after `claude-tracking`, with git and jq, no build-logic task.
4. **What it decides.** As planned, plus a fixed message for a tracked path with a newline. Duplicates and paths of
   `agent_skills` that name no skill are not checked.
5. **Review.** The table above.
6. **Name.** `unmapped-skills.txt` and `skill-mapping`.
7. **Skill step.** Step 5 of `add-project-skill`, ADR-0004 cited in plain text, no skill named in a code span, no quote
   of a CLAUDE.md section name. `link-cycles` and `claude-md-citations` pass.

## Files Created/Modified

- `governance/unmapped-skills.txt` - the ten unmapped skills, each under its reason
- `scripts/lint.sh` - `skill-mapping` in `STEP_IDS`, header, `binary_of`; `step_skill_mapping` and its helpers
- `scripts/test-lint.sh` - steps list, counts (17), `make_repo` inputs, eleven `skill-mapping` fixture repositories
- `.planning/config.json`, `governance/gsd-config-policy.json` - `gsd-debugger` entry
- `docs/adr/0004-gsd-configuration.md` - dated addition, debugger row, the rule paragraph, a consequence, update note
- `docs/adr/0014-claude-code-skills-and-mcp-servers.md`, `docs/adr/0043-...md`, `docs/tooling.md` - citations and notes
- `.claude/skills/add-project-skill/SKILL.md` - the choice step (front matter unchanged, so `.claude/CLAUDE.md` is unchanged)
- the todo of 2026-12-12 - moved to `completed/` with its Outcome

## ADR-0029 questions (Confirmation), per artifact as a whole

| Artifact                                       | 1. One purpose and reason | 2. Rules written once | 3. Links point to owners | 4. Name states the purpose |
| ---------------------------------------------- | ------------------------- | --------------------- | ------------------------ | -------------------------- |
| `governance/unmapped-skills.txt`               | yes                       | yes                   | yes                      | yes                        |
| `scripts/lint.sh` (the new step)               | yes                       | yes                   | yes                      | yes                        |
| `scripts/test-lint.sh`                         | yes                       | yes                   | yes                      | yes                        |
| `.planning/config.json` and the policy copy    | yes                       | yes                   | yes                      | yes                        |
| `docs/adr/0004-gsd-configuration.md`           | yes                       | yes                   | yes                      | yes                        |
| `docs/adr/0014-...md`, `docs/adr/0043-...md`   | yes                       | yes                   | yes                      | yes                        |
| `docs/tooling.md`                              | yes                       | yes                   | yes                      | yes                        |
| `.claude/skills/add-project-skill/SKILL.md`    | yes                       | yes                   | yes                      | yes                        |

Answers rest on these facts: the list owns the reasons and ADR-0004 owns the rule, so no other artifact restates either;
the new links all point from a page or a record to the owner (`link-cycles` reports no cycle); and each name states its
purpose (`skill-mapping`, `unmapped-skills.txt`). ADR-0004 is a long multi-decision record that was already so, and this
task adds to its `agent_skills` decision only.

## Verification

| Command                                                                                                                   | Result                                                                          | Commit     |
| ------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------- | ---------- |
| `mise x -- bash scripts/test-lint.sh`                                                                                     | `530 passed, 0 failed` (527 before the three counts of 16 became 17)             | `943822c2` |
| `mise x -- scripts/lint.sh`                                                                                               | `lint summary: 17 steps, 17 passed, 0 failed, 0 skipped, 0 partial`, docker up   | `943822c2` |
| `mise x -- scripts/lint.sh skill-mapping claude-tracking shellcheck`                                                      | 3 of 3 passed                                                                   | `5eb37d63` |
| `mise x -- ./gradlew spotlessCheck checkGsdConfigPolicy checkAdrs checkToolingInventory checkClaudeAskRules --console=plain` | `BUILD SUCCESSFUL`                                                          | `943822c2` |
| `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`                    | `BUILD SUCCESSFUL` (docs/adr changed, so verify-before-commit asks for them)      | `943822c2` |
| `jq -e '.agent_skills["gsd-debugger"] == [".claude/skills/verify-before-commit"]'` on config and policy                  | both `true`, exit 0                                                             | `078f33e3` |
| `mise x -- scripts/lint.sh --list`                                                                                        | 17 ids in CI order with `skill-mapping` after `claude-tracking` (16 before)      | `943822c2` |

The tracer gate: after the tracer commit its `<verify>` ran again and passed, so the expansion went on. No Kotlin or
Gradle file changed, so no Qodana run.

## Decisions Made

- The mapping change for `gsd-debugger` is in the files and in ADR-0004 as the plan says ("the author added"). It takes
  effect only with the author's confirmation of the governed change, as in the line for the orchestrator below.

## Deviations from Plan

None - plan executed exactly as written.

Notes on how it ran, none of them a deviation:

- Edits of `scripts/test-lint.sh`, the ADRs and `docs/tooling.md`, which are not governed paths, used small Python
  replacement scripts. The governed `governance/unmapped-skills.txt`, `scripts/lint.sh`, `.planning/config.json` and
  `governance/gsd-config-policy.json` were written with the Write and Edit tools only, and no prompt was declined.
- Prettier made no change to the ADR-0004 table after `spotlessApply`; the new row fits the existing padding.
- The worktree has no GSD installation of its own, so `gsd-tools todo complete` ran from the main checkout's installation
  with the worktree as the working directory, and moved the file inside the worktree.

## Issues Encountered

None. Vale reports three pre-existing first-person warnings in `docs/agent-skills-survey.md`; the step passes with them.

## Known Stubs

None.

## Threat Flags

None. The new files add no network endpoint, auth path or file access outside the planned threat register
(T-261221-tz3-01 to -04 are mitigated as planned: both config files agree under `checkGsdConfigPolicy`, the list is
under `governance/**`, every read goes to a file first, and names are printed without control characters).

## For the orchestrator

The `gsd-debugger` mapping and the ten reasons of `governance/unmapped-skills.txt` take effect only with the author's
confirmation of the governed change (the merge out of this worktree and the `governance-approved` label). The branch
name `gsd/phase-4-skill-assignment-check` of the plan is the orchestrator's to set; the worktree branch is
`worktree-agent-ab7099f45eaf8a10e`. Nothing was pushed.

## Self-Check: PASSED

- Created and present: `governance/unmapped-skills.txt`, the todo under `.planning/todos/completed/`.
- Commits present: `5eb37d63`, `078f33e3`, `943822c2`.
