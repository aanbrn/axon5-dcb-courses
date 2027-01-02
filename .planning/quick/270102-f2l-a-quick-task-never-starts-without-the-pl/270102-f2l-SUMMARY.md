---
phase: quick-270102-f2l
plan: 01
subsystem: tooling
tags: [claude-code-hooks, governance, gsd, bash, upstream-workaround]

requires: []
provides:
  - A Claude Code hook that refuses a quick task or batch without the plan check and the verification, for both events
  - The answer to UserPromptExpansion in the shared hook protocol
  - ADR-0060 and UP-0036 as the workaround record
affects: [quick-tasks, governance-hooks, gsd-upgrades]

actuals:
  tokens: 12039
  tasks: 2
  commits: 2
plan_head_before: 8b4252c75c416e7bd3a9f449ed0a7f106f6617ca
plan_head_after: 5aea81b92dfd7edce4e5ead57e1d6e74110c0925

tech-stack:
  added: []
  patterns:
    - A hook that serves UserPromptExpansion sets HOOK_EVENT after it loads hook-protocol.sh, and every answer then blocks

key-files:
  created:
    - scripts/governance/deny-unvalidated-quick-task.sh
    - scripts/governance/test-deny-unvalidated-quick-task.sh
    - docs/adr/0060-quick-tasks-run-with-plan-check-and-verification.md
    - .planning/todos/completed/2026-12-20-refuse-a-quick-task-started-without-validation.md
  modified:
    - scripts/governance/hook-protocol.sh
    - scripts/governance/test-hook-protocol.sh
    - .claude/settings.json
    - .claude/CLAUDE.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
    - docs/upstream/0036-gsd-quick-validate-default.md
    - docs/tooling.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "The texts of the plan were applied as they stand; no decision was taken during execution"

requirements-completed: [AIDEV-08, CICD-08]

coverage:
  - id: D1
    description: A start of /gsd-quick without --validate or --full, and of /gsd-quick-batch without --validate, is refused for the Skill tool and for a typed command, with ADR-0060 and the command to use
    verification:
      - kind: unit
        ref: "scripts/governance/test-deny-unvalidated-quick-task.sh (90 passed, 0 failed)"
        status: pass
      - kind: e2e
        ref: "probe.sh block of the plan, Claude Code 2.1.358 (26 probes, 0 failed)"
        status: pass
    human_judgment: false
  - id: D2
    description: list, status <slug>, resume <slug>, other skills and commands and ordinary messages go on as before
    verification:
      - kind: e2e
        ref: "probe.sh block of the plan (26 probes, 0 failed)"
        status: pass
    human_judgment: false
  - id: D3
    description: A call that the hook cannot read, or a missing shared script, asks or blocks, so no start passes in silence
    verification:
      - kind: unit
        ref: "scripts/governance/test-deny-unvalidated-quick-task.sh and test-hook-protocol.sh (53 passed, 0 failed)"
        status: pass
    human_judgment: false
  - id: D4
    description: Claude Code acts on the registration for both events, and the settings register the hook exactly once for each
    verification:
      - kind: unit
        ref: "scripts/governance/test-deny-unvalidated-quick-task.sh#registered PreToolUse and UserPromptExpansion"
        status: pass
      - kind: e2e
        ref: "probe.sh block of the plan, which takes the registration from .claude/settings.json (26 probes, 0 failed)"
        status: pass
    human_judgment: false
  - id: D5
    description: The three hooks that used the protocol before answer every call as they did
    verification:
      - kind: unit
        ref: "test-deny-claude-md-managed-edit.sh (67), test-ask-governed-edit.sh (64), test-ask-governed-merge.sh (170), all with 0 failed"
        status: pass
    human_judgment: false
  - id: D6
    description: ADR-0060 holds the decision and its reason, the Working Rule, the orchestrate-gsd skill and the tooling page cite it, and UP-0036 says what goes
    verification:
      - kind: other
        ref: "checkAdrs, checkUpstreamRecords, lint steps claude-md-citations, link-cycles, link-anchors and vale"
        status: pass
    human_judgment: true
    rationale: "The checks cover form and links; only the author confirms that the wording is clear and right"
  - id: D7
    description: The todo is completed and holds its Outcome
    verification:
      - kind: other
        ref: "the todo check of Task 2 (exit 0)"
        status: pass
    human_judgment: false

duration: 34min
completed: 2027-01-02
status: complete
---

# Quick task 270102-f2l: A quick task never starts without the plan check and the verification

**A Claude Code hook now refuses `/gsd-quick` and `/gsd-quick-batch` without their validation flag, for the agent's
Skill call and for a typed command, and gives the command to use instead.**

## Performance

- **Duration:** about 34 min, of which the shell-test lint step took 485 s
- **Started:** 2027-01-02T04:47:17Z
- **Completed:** 2027-01-02T05:21Z
- **Tasks:** 2 of 2
- **Files changed:** 13 entries in the diff, the move of the todo counted once

## Accomplishments

- `deny-unvalidated-quick-task.sh` serves `PreToolUse` (matcher `Skill`) and `UserPromptExpansion` (matcher
  `gsd-quick|gsd-quick-batch`). Both are registered with `onFailure: "block"`.
- `hook-protocol.sh` has one new parameter, `HOOK_EVENT`. For `UserPromptExpansion` every answer prints the reason on
  standard error and exits 2. The three older hooks pass their tests unchanged.
- ADR-0060 records the decision. ADR-0015 names the new hook, and UP-0036 carries `workaround: true` with the marker in
  the script.
- The Working Rule, the `orchestrate-gsd` skill and `docs/tooling.md` cite ADR-0060, and the todo is closed.

## Task Commits

1. **Task 1: refuse a start without the checks, with its decision and record** - `7ef1a9d7` (feat)
2. **Task 2: cite the decision and close the todo** - `5aea81b9` (docs)

This SUMMARY is left uncommitted for the orchestrator.

## Corrections of the todo

- The typed command is caught by `UserPromptExpansion`, not `UserPromptSubmit`.
- The decision has its own ADR-0060 instead of a place in ADR-0015.
- The author decided the rule on 2026-12-19, not 2026-12-20.

## Live probes

26 probes, 0 failed, Claude Code 2.1.358, model Haiku, in new projects under the scratchpad. They ran three times with
the same result: before the commit of Task 1, on `7ef1a9d7` (tracer gate) and on `5aea81b9`. They cover refused and
passing starts of both events, another skill, another command, a plain message, and a project without the shared script.

## TDD order

The tests came first. Before the implementation, the new test failed because there was no hook, and
`test-hook-protocol.sh` reported `45 passed, 8 failed`, as the plan expects. Task 1 is one commit, as the plan says, so
no separate RED commit exists.

## Placement of the new code (ADR-0029, question 5)

- `HOOK_EVENT` (state, `hook-protocol.sh`): `HOOK_DECIDED` and `HOOK_WORK` hold other facts, and `hook_answer` and
  `hook_on_exit` need this one to choose the form of the answer.
- `fixed_block` (the hook): `hook_fixed_ask` can only ask, in the JSON of `PreToolUse`. Only this hook needs a block
  that works without the shared script.
- `has_word` (the hook): `shell-lexer.sh` lexes shell commands for the merge hook, and the arguments of a slash command
  are not a shell command.
- `block_case` (`test-hook-protocol.sh`): `protocol_case` and `check` require exit 0, and this case requires exit 2 and
  standard error.
- `report`, `run_hook`, `expect`, `skill_input`, `typed_input`, `passes`, `refused`, `unusable`, `registered` (the new
  test): the neighbouring hook tests keep their own `check` helpers, and `scripts/lib/tool-links.sh` is reused. The
  two-event verdicts are specific to this hook.

## Observations for review (texts applied as the plan gives them)

- The header of `hook-protocol.sh` still says "A hook answers a call in one of three ways and exits 0 in each", and that
  an undecided exit is an "ask". The new paragraph below it states the exception for `UserPromptExpansion` (exit 2).
- The header comment of `deny-unvalidated-quick-task.sh` lists what passes and what is refused, which ADR-0060 also
  states. ADR-0029, question 2, may ask for one of them to cite the other.

## Deviations from Plan

No deviation in content: every text is the one of the plan, and `git apply -R --check` and `cmp` proved the typed
governed files.

One departure in procedure: the plan says to run each git command alone, and several shell calls chained git commands
with others (`cd` into the worktree, then `git status`, `rev-parse`, `diff`, once `git add` with `git diff`). None was
refused. Both commits ran `git commit` as the only command after the `cd`.

**Total deviations:** 0 auto-fixed.

## Issues Encountered

None. The Vale step reports 5 warnings and 0 errors in the selected run, in `docs/adr/0030-*.md`, `docs/adr/0050-*.md`
and `docs/agent-skills-survey.md`, which this task does not touch.

## Verification

On the final commit `5aea81b9`:

| Command | Result |
| --- | --- |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 steps passed, 0 failed |
| `env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation` | passed, 485 s, no `FAIL` line |
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords checkClaudeGovernanceSettings architectureTest spotlessCheck --console=plain --no-watch-fs` | `BUILD SUCCESSFUL` |
| `bash "$D/probe.sh" . "$D/live-<time>"` | 26 probes, 0 failed |
| the todo check of Task 2 (`bash -c '...'`) | exit 0 |

On the staged content of `5aea81b9`, before its commit:

| Command | Result |
| --- | --- |
| `env -u GH_TOKEN mise x -- scripts/lint.sh editorconfig typos vale latin-script claude-tracking skill-mapping claude-md claude-md-citations link-cycles link-anchors` | 10 steps passed |
| `mise x -- ./gradlew checkUpstreamRecords architectureTest spotlessCheck --console=plain --no-watch-fs` | `BUILD SUCCESSFUL` |

For Task 1, on the staged content of `7ef1a9d7` and again on the commit:

| Command | Result |
| --- | --- |
| `mise x -- bash scripts/governance/test-deny-unvalidated-quick-task.sh` | 90 passed, 0 failed |
| `mise x -- bash scripts/governance/test-hook-protocol.sh` | 53 passed, 0 failed |
| `mise x -- bash scripts/governance/test-deny-claude-md-managed-edit.sh` | 67 passed, 0 failed |
| `mise x -- bash scripts/governance/test-ask-governed-edit.sh` | 64 passed, 0 failed |
| `mise x -- bash scripts/governance/test-ask-governed-merge.sh` | 170 passed, 0 failed |
| `env -u GH_TOKEN mise x -- scripts/lint.sh shellcheck editorconfig reuse typos vale latin-script settings-schema link-cycles link-anchors` | 9 steps passed |

Qodana did not run: no Kotlin or Gradle file changed.

## User Setup Required

None. The pull request changes five governed files and needs the label `governance-approved` from the author.

## Next Phase Readiness

The hook is active only in sessions that start in a checkout with this change. For the orchestrator, see the
`<after_the_merge>` block of the plan.

## Self-Check: PASSED

The five created files exist, the commits `7ef1a9d7` and `5aea81b9` are ancestors of `HEAD`, and the pending todo is
gone.
