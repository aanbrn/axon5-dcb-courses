---
phase: quick-270102-f2l
verified: 2027-01-02T05:40:21Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/settings.json"
  - ".claude/skills/orchestrate-gsd/SKILL.md"
  - ".planning/quick/270102-f2l-a-quick-task-never-starts-without-the-pl/270102-f2l-PLAN.md"
  - ".planning/quick/270102-f2l-a-quick-task-never-starts-without-the-pl/270102-f2l-SUMMARY.md"
  - "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
  - "docs/adr/0060-quick-tasks-run-with-plan-check-and-verification.md"
  - "docs/tooling.md"
  - "docs/upstream/0036-gsd-quick-validate-default.md"
  - "scripts/governance/deny-unvalidated-quick-task.sh"
  - "scripts/governance/hook-protocol.sh"
  - "scripts/governance/test-deny-unvalidated-quick-task.sh"
  - "scripts/governance/test-hook-protocol.sh"
covered_digest: "v4:sha256:18b149246352e38770d914abb3cbbba69f95faa7e6e8e7dd0a164f0f1c5aa7b2"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 6/6
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 270102-f2l: Verification Report

**Goal:** a quick task or quick batch without the plan check and the verification is refused, whether an agent starts it
or the author types it.
**Verified:** 2027-01-02T05:40:21Z, at `8ce41bc1`
**Status:** passed
**Re-verification:** Yes, after `8ce41bc1` answered the three warnings and the advisory of the first pass on `a63b369a`

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | A start without the flag is refused for the Skill tool and for a typed command, a resumed batch included, and the refusal names ADR-0060 and the command | VERIFIED | 90 test cases; 26 plan probes on Claude Code 2.1.358; own probes with slash, space and newline in the Skill name, and newline and tab after the typed command |
| 2 | `list`, `status <slug>`, `resume <slug>`, other skills, commands and messages go on as before; only a broken hook asks before other skills | VERIFIED | plan probes (`gsd-other`, plain message, project without the shared script); test cases |
| 3 | A call that the hook cannot read, or a missing shared script, asks or blocks; a call without its event is blocked | VERIFIED | test cases for both events; `broken` project of the probes; direct runs |
| 4 | Claude Code acts on the registration for both events, registered exactly once each | VERIFIED | probes built their settings from `.claude/settings.json`; the two `registered` cases fail on a removed, doubled or narrowed entry |
| 5 | The three older hooks answer as before | VERIFIED | 67, 64 and 170 cases, 0 failed; the new branch runs only when a hook sets `HOOK_EVENT`, which only the new hook does |
| 6 | ADR-0060 holds the decision, the Working Rule and the skill cite it and the hook, UP-0036 says what goes | VERIFIED | read in full; key links verified |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

### What `8ce41bc1` changed

The diff `5aea81b9..8ce41bc1` changes comments and texts only: four files, 9 lines added, 12 removed.

| Finding of the first pass | Now |
|---------------------------|-----|
| ADR-0015 said every answer of the protocol blocks a typed command | closed: it names an ask, a deny and an unexpected failure |
| The header of `hook-protocol.sh` was false for exit 2 | closed: line 6 speaks of a `PreToolUse` call, lines 12-14 name exit 2 |
| UP-0036 retold the reason that ADR-0060 owns | closed: it cites ADR-0060; the dropped commit `e28d2bea` stays in the row of 261220-ovo in `.planning/STATE.md` |
| The guard relied on Claude Code trimming the Skill name, and nothing said so | closed: the comment at line 84 of the hook declares it, and the live probes of the first pass showed it on 2.1.358 |

### Required Artifacts and Key Links

`verify.artifacts`: 5/5 passed. `verify.key-links`: 4/4 verified. Run on `a63b369a`; the fix removes no artifact or link.

Data-flow trace: not applicable, nothing renders data.

### Behavioral Spot-Checks

The five shell tests and `shellcheck` on the two changed scripts ran again on `8ce41bc1`. The live probes and the direct
runs ran on `a63b369a`; the code of the hook and of the protocol is the same, only comments differ.

| Check | Result |
|-------|--------|
| `test-deny-unvalidated-quick-task.sh` | 90 passed, 0 failed |
| `test-hook-protocol.sh` | 53 passed, 0 failed |
| `test-deny-claude-md-managed-edit.sh` | 67 passed, 0 failed |
| `test-ask-governed-edit.sh` | 64 passed, 0 failed |
| `test-ask-governed-merge.sh` | 170 passed, 0 failed |
| `shellcheck` on the hook and the protocol | exit 0 |
| Plan `probe.sh`, once (hook and test blocks of the plan were byte-equal to the files of `a63b369a`) | 26 probes, 0 failed, 2.1.358 |
| Own live probes: Skill names `/gsd-quick`, `/gsd-quick-batch`, ` gsd-quick`, `gsd-quick ` and `gsd-quick\n` | the hook received the trimmed name and refused |
| Own live probes: typed command followed by newline or tab, batch list on new lines, `"--validate"` in quotes | refused |
| Own live probes: space or newline before a typed command | no expansion; the model's Skill call was refused |
| Direct runs: subcommand word followed by more lines, CR, VT and FF around the flag, U+2028, `=`, quotes, missing and null keys, NUL, truncated JSON, 1 MB of arguments (1 s) | each refused, asked or blocked where GSD would skip the checks; no start passed that GSD runs without them |
| Direct run: two JSON documents in one input | passes; Claude Code sends one object, and `read_hook_input` is shared and older than this task |

The installed GSD 1.25.0 was read for how it takes the flags: `quick.md` matches the whole word by
`(^|[[:space:]])--validate([[:space:]]|$)`, and `quick-batch parse-args` splits on `\s+`, which covers every character
that the hook's `[[:space:]]` covers under `LC_ALL=C`.

### The new test can fail

Faults planted in scratch copies of `a63b369a`. Every one made a test fail; the unchanged copy passed 90 of 90.

| Fault | Failed cases |
|-------|--------------|
| A batch passes with `--full` | 2 |
| A typed refusal exits 0 | 25, and 4 of the protocol test |
| `UserPromptExpansion` registration removed | 1 |
| `PreToolUse` Skill registration removed | 1 |
| Registered twice | 1 |
| Matcher misses the batch | 1 |
| `export LC_ALL=C` removed | 1 |
| A resumed batch passes | 2 |
| Other commands refused | 8 |
| A missing shared script passes in silence | 1, and 2 of the protocol test |
| The event not handed to the protocol | 41 |
| The subcommand pattern loses its end | 8 |

### Evidence of others, not repeated

- Executor, on `5aea81b9`, whose tree equals that of `a63b369a` (`652a999a612ecddfcd7fdd4e473b18a2d6018957`): the lint
  without the shell tests (19 steps), the shell-test step (485 s), and `checkAdrs`, `checkUpstreamRecords`,
  `checkClaudeGovernanceSettings`, `architectureTest` and `spotlessCheck`.
- Orchestrator, on the staged content of `8ce41bc1`, as it reported: the five hook tests, the lint steps `shellcheck`,
  `editorconfig`, `typos`, `vale`, `latin-script`, `link-anchors` and `link-cycles`, and `checkAdrs`,
  `checkUpstreamRecords` and `spotlessCheck`.

### Probe Execution

No `scripts/*/tests/probe-*.sh` exists for this task. The plan's `probe.sh` block is the probe, see above.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| AIDEV-08 | SATISFIED | the ask rules and the two governed-path hooks are unchanged, and their tests pass |
| CICD-08 | SATISFIED | the new scripts are in the lint and shell-test steps (evidence above) |

### Anti-Patterns Found

No `TBD`, `FIXME`, `XXX`, `TODO`, `HACK` or `PLACEHOLDER` in the changed files outside `.planning`. No open warning.

One note: the trimming of the Skill name was not probed on 2.1.324, the minimum release of `scripts/doctor.sh`.

### The executor's two remarks

1. **Header of `hook-protocol.sh`.** Upheld as a warning in the first pass, closed by `8ce41bc1`.
2. **Header of the new hook.** Not a finding. It says what the script does, as the neighbouring hook headers do and as
   the owner clean-up of #432 kept for `retry-on-rate-limit.sh`. The reason stays with ADR-0060, which the header cites.

### ADR-0029 review questions

Each question about each whole changed artifact. Questions: 1 purpose, 2 one owner, 3 links, 4 name, 5 place.

| Artifact | 1 | 2 | 3 | 4 | 5 |
|----------|---|---|---|---|---|
| `deny-unvalidated-quick-task.sh` | yes | yes (remark 2) | yes | yes | yes, beside the other hooks |
| `test-deny-unvalidated-quick-task.sh` | yes | yes | yes | yes | yes, beside its script |
| `hook-protocol.sh` | yes | yes | yes | yes | yes |
| `test-hook-protocol.sh` | yes | yes | yes | yes | yes |
| `.claude/settings.json` | yes | yes | yes | yes | yes, beside the other hooks |
| ADR-0060 | yes | yes | yes | yes | yes, an own ADR as ADR-0028 is for its hook |
| ADR-0015 | yes | yes | yes | yes | yes |
| UP-0036 | yes | yes | yes | yes | yes |
| `.claude/CLAUDE.md` (Working Rule) | yes | yes | yes | yes | yes |
| `orchestrate-gsd` | yes | yes | yes | yes | yes |
| `docs/tooling.md` | yes | yes | yes | yes | yes |
| work plan note and completed todo | yes | yes | yes | yes | yes |

Question 5 for new code:

- `HOOK_EVENT` (state): `HOOK_DECIDED` and `HOOK_WORK` hold other facts; `hook_answer` and `hook_on_exit` need it.
- `fixed_block`: `hook_fixed_ask` only asks; only this hook must block without the shared script.
- The copy of `hook_fixed_ask`: each hook holds one, and `test-hook-protocol.sh` keeps it equal.
- `has_word`: `shell-lexer.sh` reads shell commands, not the arguments of a slash command.
- `block_case`: `protocol_case` requires exit 0, this one exit 2 and standard error.
- `report`, `run_hook`, `expect`: the neighbouring tests have their own `check` for one event; these judge two forms.
- `skill_input`, `typed_input`: no other test builds these two inputs; `load_input` builds one fixed Skill call.
- `passes`, `refused`, `unusable`: they state the same verdict for both events, which only this hook has.
- `registered`: `checkClaudeGovernanceSettings` covers the governed-path hooks only, as it does not cover the CLAUDE.md
  hook either, whose test proves its own registration.

### Texts against the behaviour, and places made wrong

ADR-0060, ADR-0015, UP-0036, the header of `hook-protocol.sh`, the Working Rule, `orchestrate-gsd` and `docs/tooling.md`
say what the hook does. No place outside `.planning/quick` and the completed todo was made wrong. `CONTRIBUTING.md`
already names `--validate`. `handle-incoming-pull-request` names `/gsd-quick` without a flag and dispatches "as
`orchestrate-gsd` says", and the refusal gives the command.

### Human Verification Required

None.

### Gaps Summary

No gaps and no open warning.

---

_Verified: 2027-01-02T05:40:21Z_
_Verifier: Claude (gsd-verifier)_
