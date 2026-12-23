---
phase: quick-261223-ksx
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/governance/hook-protocol.sh
  - scripts/governance/hook-paths.sh
  - scripts/governance/governed-hook.sh
  - scripts/governance/test-hook-protocol.sh
  - scripts/governance/deny-claude-md-managed-edit.sh
  - scripts/governance/test-deny-claude-md-managed-edit.sh
  - scripts/governance/ask-governed-edit.sh
  - scripts/governance/ask-governed-merge.sh
  - scripts/governance/test-ask-governed-edit.sh
  - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
  - .planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md
files_deleted:
  - scripts/governance/hook-common.sh
  - .planning/todos/pending/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md
autonomous: true
requirements: [AIDEV-08, CICD-08, DOC-03]

estimate:
  tokens: 100000
  raw_tokens: 200000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "scripts/governance/hook-common.sh no longer exists; the generic hook protocol (answers, fixed answer, fail-closed EXIT trap, input reading, the reason prefix and the confirmation sentence as parameters of each hook) lives in scripts/governance/hook-protocol.sh and holds no governed-path wording; the governed-path part lives in scripts/governance/governed-hook.sh and the reading of paths in scripts/governance/hook-paths.sh (D-01, D-02)"
    - "ask-governed-edit.sh, ask-governed-merge.sh and deny-claude-md-managed-edit.sh all source hook-protocol.sh, and none of them keeps its own answer functions, EXIT trap, string filter or input reader (D-05, D-06)"
    - "Each of the three hooks loads its shared files in one guard that also checks with declare -F that the library functions it depends on are defined, and answers its fixed ask from a copy of hook_fixed_ask above its first source when any of them fails; test-hook-protocol.sh proves it for every hook and every library the hook sources, with the library missing and, for the libraries the guard loads, empty (D-10)"
    - "test-hook-protocol.sh fails when a pre-load copy differs from the protocol's text by one byte or stands below the hook's first source, which scratch runs prove, and a scratch run with the function check of the merge hook disabled fails the row of an empty governed-hook.sh (D-03, D-10)"
    - "One link-following helper, physical_path in hook-paths.sh with the only MAX_LINK_HOPS, serves the edit hook and the CLAUDE.md hook; resolve_links is gone (D-04)"
    - "Hook behaviour is unchanged: under /bin/bash every case of the three hook tests keeps its name and result (edit 63 after its three protocol cases moved verbatim into test-hook-protocol.sh, merge 169, deny 66 plus one new case), and test-hook-protocol.sh passes 43 cases. The one intended difference no case pins: the CLAUDE.md hook now asks, instead of giving no decision, for a file of any name below a directory that cannot be entered, a call the tool itself cannot carry out (D-04, D-07)"
    - "No hook answers allow, and every failure before or after the shared files load still asks (threat model T-261223-ksx-01 to -05)"
    - "No tracked file outside .planning cites the old shared file; ADR-0015 names the three shared files and the copy test with a dated note; the todo is completed with an Outcome; mise x -- scripts/lint.sh and ./gradlew checkClaudeAskRules checkAdrs spotlessCheck pass (D-08)"
  artifacts:
    - path: "scripts/governance/hook-protocol.sh"
      provides: "The protocol of a Claude Code PreToolUse hook, with the canonical fixed answer"
      contains: "hook_fixed_ask() {"
    - path: "scripts/governance/hook-paths.sh"
      provides: "lexical_path, join_path and the one link-following helper physical_path"
      contains: "readonly MAX_LINK_HOPS=40"
    - path: "scripts/governance/governed-hook.sh"
      provides: "The governed-path part of the two governance hooks"
      contains: "load_governed_globs() {"
    - path: "scripts/governance/test-hook-protocol.sh"
      provides: "The protocol cases, the three moved fail-closed cases, the byte and position comparison of every pre-load copy and the load matrix of every hook and library"
      contains: "a copy with one changed byte in its fixed answer is found"
    - path: "scripts/governance/deny-claude-md-managed-edit.sh"
      provides: "The CLAUDE.md hook on the shared protocol and the shared link helper"
      contains: "source \"$SCRIPT_DIR/hook-protocol.sh\""
    - path: "scripts/governance/ask-governed-edit.sh"
      provides: "The edit hook on the shared protocol, the governed-path part and the path helpers"
      contains: "source \"$SCRIPT_DIR/governed-hook.sh\""
    - path: "scripts/governance/ask-governed-merge.sh"
      provides: "The merge hook on the shared protocol, the governed-path part and the path helpers"
      contains: "source \"$SCRIPT_DIR/hook-paths.sh\""
    - path: "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
      provides: "The record of the shared hook files and the copy test"
      contains: "quick task 261223-ksx"
    - path: ".planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md"
      provides: "The completed todo"
      contains: "## Outcome"
  key_links:
    - from: "scripts/governance/deny-claude-md-managed-edit.sh"
      to: "scripts/governance/hook-protocol.sh"
      via: "sourced right after the pre-load copy of hook_fixed_ask; a failed load answers the fixed ask"
      pattern: "hook-protocol\\.sh"
    - from: "scripts/governance/deny-claude-md-managed-edit.sh"
      to: "scripts/governance/hook-paths.sh"
      via: "physical_path TARGET resolves the file the call names"
      pattern: "physical_path TARGET"
    - from: "scripts/governance/ask-governed-edit.sh"
      to: "scripts/governance/governed-hook.sh"
      via: "load_governed_globs and match_governed, after hook-protocol.sh and governed-paths.sh"
      pattern: "governed-hook\\.sh"
    - from: "scripts/governance/ask-governed-merge.sh"
      to: "scripts/governance/hook-paths.sh"
      via: "join_path for git -C, --cwd and manifest paths"
      pattern: "hook-paths\\.sh"
    - from: "scripts/governance/test-hook-protocol.sh"
      to: "scripts/governance/hook-protocol.sh"
      via: "the byte comparison of hook_fixed_ask in every hook that sources the protocol with the protocol's own text"
      pattern: "hook_fixed_ask"
    - from: "scripts/governance/test-hook-protocol.sh"
      to: "scripts/governance/ask-governed-merge.sh"
      via: "the load matrix runs each hook in a copied tree with one library removed or emptied and requires the fixed ask"
      pattern: "with an empty"
    - from: "scripts/governance/ask-governed-merge.sh"
      to: "scripts/governance/governed-hook.sh"
      via: "the load guard sources it and checks load_governed_globs and match_governed with declare -F"
      pattern: "declare -F"
---

<objective>
Split `scripts/governance/hook-common.sh` by purpose (work plan unit D5; todo "Split hook-common.sh into a hook protocol
and the governed-path part"; ADR-0029 audit T-40, questions 1, 2 and 4). The decision IDs D-01 to D-10 below are the
planning decisions of this plan; a quick task has no CONTEXT.md.

<!-- planner-discipline-allow: hook-common -->
<!-- planner-discipline-allow: resolve_links -->

The end state:

- `scripts/governance/hook-protocol.sh` holds the generic protocol of a Claude Code PreToolUse hook: the answers, the
  fixed answer, the fail-closed EXIT trap, the input readers, and the reason prefix and confirmation sentence as
  parameters that each hook sets (D-01, D-02).
- `scripts/governance/governed-hook.sh` holds the governed-path part of the two governance hooks, and
  `scripts/governance/hook-paths.sh` the reading of paths with one link-following helper and one `MAX_LINK_HOPS`
  (D-01, D-04). The old file is gone, renamed by `git mv` into `governed-hook.sh`.
- All three hooks source the protocol. The copy of the fixed answer that must run before anything is sourced stays in
  each hook above its first `source`, and `scripts/governance/test-hook-protocol.sh` keeps every copy byte-equal to the
  protocol's text and in that place (D-03).
- Each hook loads its shared files in one guard that also checks that the library functions it depends on are
  defined, so a missing or empty library makes it ask; the protocol test proves this for every hook and every library
  it sources (D-10).
- Every case of the three hook tests keeps its name and result; the new protocol test and one new deny case cover the
  shared pieces (D-07).
- ADR-0015, the owner of the hook protocol, records the files; the todo is completed with an Outcome (D-08).

Owners of the rules this plan touches (ADR-0029, Working Rule "Coupling and cohesion"):

- The hook protocol (ask or silence, never allow, fail closed, `onFailure: "block"`): ADR-0015; after this plan its
  code owner is `scripts/governance/hook-protocol.sh`. The deny answer and the managed-section rule: ADR-0028.
- The grammar of the governed list and the glob matcher: `scripts/governance/governed-paths.sh` (unchanged, also the
  gate's file under ADR-0003); loading and matching the list in a hook: `scripts/governance/governed-hook.sh`.
- The registration of the hooks: `.claude/settings.json`, checked by `checkClaudeAskRules` (unchanged).
- The shell rules: the Module Design rules of the conventions and the Build Rule on `env -i` in `.claude/CLAUDE.md`;
  checked by the `shellcheck` and `shell-tests-and-isolation` steps of `scripts/lint.sh` and by Spotless (shfmt).

Purpose: a change of the hook protocol is made once and all three hooks follow it, instead of a third copy kept equal
only by comments, and each shared file has one purpose that its name states.
Output: three commits on `gsd/phase-4-hook-protocol`, one per task.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md
@scripts/governance/hook-common.sh
@scripts/governance/deny-claude-md-managed-edit.sh
@scripts/governance/ask-governed-edit.sh
@scripts/governance/governed-paths.sh
@docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
@.claude/skills/verify-before-commit/SKILL.md

Line numbers re-checked at b4303b58 (D1, D3 and D4 moved them since the todo was written; the hooks now also source
`scripts/lib/main-checkout.sh`, and the deny hook `scripts/lib/claude-md-sections.sh` and `scripts/lib/gsd.sh`):

- `scripts/governance/hook-common.sh` (177 lines): header naming two hooks `:3`; `HOOK_DECIDED` `:18`;
  `HOOK_STATIC_ASK` `:21-24`; `HOOK_STRING_FILTER` `:28-29`; `ask_author` `:32-42`; `no_decision` `:45-48`;
  `hook_on_exit` `:50-56` (governed text `:53-54`); `install_fail_closed` `:59-61`; `read_hook_input` `:65-72`;
  `input_string` `:76-80`; `load_governed_globs` `:86-102`; the note on `__` locals `:104-105`; `match_governed`
  `:109-121`; `fold_case` `:125-131`; `lexical_path` `:135-159`; `join_path` `:164-177`.
- `scripts/governance/deny-claude-md-managed-edit.sh` (284 lines): the paragraph on its own protocol `:24-28`; its own
  protocol `:33-95` (`DECIDED` `:34`, `STATIC_ASK` `:37-40`, `REASON_PREFIX` `:41`, `MAX_LINK_HOPS` `:43`, `answer`,
  `ask`, `deny`, `no_decision` `:46-70`, `WORK` `:73`, the EXIT trap `:77-82`, `STRING_FILTER` `:86-87`,
  `input_string` `:91-95`); `resolve_links` `:97-111`; `fold` `:114-116`; input reading `:176-191`; link and name
  checks `:193-197`; lazy library load `:202-210`; `WORK` use `:229-231`.
- `scripts/governance/ask-governed-edit.sh` (279 lines): `LOAD_FAILURE_ASK` `:44-48`; load and trap `:50-57`;
  `MAX_LINK_HOPS` `:59-60`; `physical_path` `:64-87`; input reading `:173-182`.
- `scripts/governance/ask-governed-merge.sh` (1394 lines): `EARLY_FAILURE_ASK` `:41-46`; input read `:48-51`; load
  and trap `:78-84`; input reading `:1343-1348`.
- `scripts/governance/test-ask-governed-edit.sh`: the hook copy without `scripts/lib/main-checkout.sh` `:293-301`; the
  section "the fail-closed protocol" `:303-315`.
- `scripts/governance/test-deny-claude-md-managed-edit.sh`: header `:3-7`; `check` `:136-162`; the PATH cases
  `:304-317`; the early-exit copy `:319-325`; `copy_case` `:331-336`; the copies `LONELY`, `EMPTY_LIB` `:338-345`,
  `EMPTY_PROGRAM` `:355-358`, `NO_GSD` `:366-369`.

Baselines at b4303b58, run with `/bin/bash`: `test-ask-governed-edit.sh` 66 passed, sorted case names `cksum`
`456351013 3731`; `test-ask-governed-merge.sh` 169 passed, `3085971332 7429`; `test-deny-claude-md-managed-edit.sh`
66 passed, `2497882161 3906`. The edit names without its three fail-closed cases give `391222192 3588`.
</context>

<planning_decisions>
**D-01. Three shared files, each with one purpose (ADR-0029 question 1).**

- `scripts/governance/hook-protocol.sh`: the protocol of a Claude Code PreToolUse hook, shared by the two governance
  hooks of ADR-0015 and the CLAUDE.md hook of ADR-0028. Functions exactly: `hook_fixed_ask`, `hook_answer`,
  `ask_author`, `deny_call`, `no_decision`, `hook_on_exit`, `install_fail_closed`, `read_hook_input`, `input_string`,
  `input_file_path`. Variables: `HOOK_DECIDED`, `HOOK_WORK`, `readonly HOOK_STRING_FILTER`. No governed-path wording.
- `scripts/governance/hook-paths.sh`: how a hook reads a path. `readonly MAX_LINK_HOPS=40` with its comment and the
  functions exactly `lexical_path`, `join_path` (both verbatim from the old file) and `physical_path` (verbatim from the
  edit hook). It keeps no other state.
- `scripts/governance/governed-hook.sh`: the governed-path part of the two governance hooks. Functions exactly
  `load_governed_globs`, `match_governed` and `fold_case`, verbatim. It is the old file renamed with `git mv`, its
  protocol and path parts removed and its header rewritten.
- Not `governed-paths.sh`: `check-pr.sh`, the gate of ADR-0003, sources it, and functions that call `ask_author` would
  tie the gate's file to the hook protocol. Not paths inside the protocol: its name would no longer state its purpose.
- The deny hook keeps its own `fold` (a `tr` call). The existing case "without tr the hook asks because it cannot fold
  the file name" pins that dependency, so moving it onto `fold_case` would change a case; the todo does not list it.
- Every library file has mode 100644, starts with the SPDX line and `# shellcheck shell=bash`, keeps every line within
  120 columns, runs under bash 3.2, and states in its header who sources it and what callers set first
  (`export LC_ALL=C`; for the protocol, the two parameters of D-02; for `governed-hook.sh`, `hook-protocol.sh` and
  `governed-paths.sh` sourced first). Functions that store into a named variable keep their `__` locals and the note
  that says why.

**D-02. The parameters and every fixed text.** Each hook sets, right after `unset CDPATH`, two readonly variables:

| Hook | `HOOK_REASON_PREFIX` | `HOOK_CONFIRMATION` |
|------|----------------------|---------------------|
| `ask-governed-edit.sh` | `Governance hook: ` | `Confirm that this call changes no governed path (governance/governed-paths.txt).` |
| `ask-governed-merge.sh` | `Governance hook: ` | `Confirm that this command merges no governed path (governance/governed-paths.txt).` |
| `deny-claude-md-managed-edit.sh` | `CLAUDE.md guard (ADR-0028): ` | `Confirm that this call does not change the text between the GSD markers of a CLAUDE.md.` |

The protocol composes every fixed text as `<prefix><what happened>, so it asks. <confirmation>`:

- the pre-load answer: `the hook could not load its shared scripts` (edit and deny hooks), `the hook could not read
  its input or load its shared scripts` (merge hook, for both of its early failures), the texts their tests pin;
- `hook_answer` when jq is missing or fails: `the hook could not finish its check`;
- the EXIT trap: `ask_author` with `the hook stopped before it decided (exit status N), so it asks. ` followed by
  `HOOK_CONFIRMATION`.

Every reason that a case pins keeps its words. Two texts change on purpose and no case pins them: the merge hook's
later fixed answers now say "this command merges", as its pre-load answer already did, and the governance hooks' trap
text ends with the list path. Both values are written into JSON without escaping, so they hold no double quote,
backslash or control character; the protocol header says so, and every hook's copy-without-shared-files case parses
its answer with jq.

**D-03. The pre-load copy.** `hook_fixed_ask <what happened>` needs no program, no other function and no protocol
variable: it prints one line, the JSON object
`{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"ask","permissionDecisionReason":"<text>"}}`
with the text of D-02, through `printf`, and exits 0. A hook calls it before `install_fail_closed`; after that only
`hook_answer` calls it, which has set `HOOK_DECIDED=1` first, so the EXIT trap never adds a second answer. It assigns no
variable, because a hook that assigned one only the protocol reads would get a shellcheck finding (SC2034), and no
finding may be silenced. Its canonical definition is in `hook-protocol.sh`. Each hook
holds a byte-equal copy of the definition, from the line `hook_fixed_ask() {` through the next line `}`, right after
its two parameters and above its first `source`, under a one-line comment saying that it is the protocol's copy that
`test-hook-protocol.sh` keeps equal. Sourcing the protocol redefines it with the same text. `test-hook-protocol.sh`
finds the hooks by the text `source "$SCRIPT_DIR/hook-protocol.sh"` in the non-test scripts of its own directory,
requires them to be exactly the three hooks, compares each copy with the canonical text byte for byte, requires the
copy's line `hook_fixed_ask() {` to come before the first line of the hook that holds `source "$SCRIPT_DIR/`, and
proves both checks on three copies of the real CLAUDE.md hook that it builds in its temporary directory: one with a
trailing space added after the copy's line `hook_fixed_ask() {` (a change that no answer shows), one without the
definition, and one with the definition moved to the end of the file.

**D-04. One link-following helper.** `physical_path` moves verbatim from the edit hook to `hook-paths.sh`, with the
only `MAX_LINK_HOPS`. The deny hook deletes `resolve_links` and its own `MAX_LINK_HOPS` and calls `physical_path
TARGET "$FILE_PATH"`, keeping its reason text `the symbolic links of $FILE_PATH cannot be resolved (a loop, or more
than $MAX_LINK_HOPS links).` For the deny hook `TARGET` now has its directory prefix resolved as well: the same file is
read and the base name is the same. Every existing deny case keeps its result, because the test's temp root is
physical. One answer changes on purpose, and the plan states it beside the "behaviour unchanged" truth instead of
hiding it: `physical_path` fails when the longest existing directory prefix cannot be entered, so for a file of any
name below such a directory the CLAUDE.md hook now asks where it gave no decision. The link has to be followed before
the name check, because a link of another name can point to a CLAUDE.md, so the call cannot leave before
`physical_path`. Keeping one helper is the choice: the change only fails closed, and only for a call that the tool
itself cannot carry out, since reading or creating a file needs every directory above it to be entered; the edit hook
already asks in that case. No existing case covers it, and no case is added for it.

**D-05. The deny hook.** In order: shebang, header, `set -uo pipefail`, `export LC_ALL=C`, `unset CDPATH`; the two
parameters; the copy of `hook_fixed_ask`; `SCRIPT_DIR` found with shell builtins only, because the cases "without jq"
and "without tr" run the hook with a PATH of `cat`, `readlink` and `tr` or `jq` and no `dirname`, and the hook now
loads its shared files before those checks (the directory part of `BASH_SOURCE[0]` by parameter expansion, `.` when it
holds no slash and `/` when it is empty, resolved with `cd -P` and `pwd -P` in a command substitution, empty on
failure); the load guard of D-10 over `hook-protocol.sh` and `hook-paths.sh` from `SCRIPT_DIR`, answering
`hook_fixed_ask 'the hook could not load its shared scripts'`; `install_fail_closed`. Then as today: the jq check, `read_hook_input`, the tool check,
`input_file_path FILE_PATH '.tool_input.file_path'`, `physical_path`, `fold`, the lazy library load from the same
`SCRIPT_DIR`, `HOOK_WORK` in place of `WORK`, `ask_author` in place of `ask`, `deny_call` in place of `deny`. Every
reason text stays as it is. The header paragraph at `:24-28` says that the hook answers through the protocol of
`hook-protocol.sh` (ADR-0015) with its own prefix and confirmation, follows links with `physical_path` of
`hook-paths.sh`, keeps the copy of the fixed answer above its first `source`, and sources the two libraries only for a
file named CLAUDE.md.

**D-06. The governance hooks.** Edit hook: the two parameters and the copy above the existing `SCRIPT_DIR` line;
the load guard of D-10 over `hook-protocol.sh`, `governed-paths.sh`, `governed-hook.sh`, `hook-paths.sh` and
`../lib/main-checkout.sh` in that order, answering `hook_fixed_ask 'the hook could not load its shared scripts'`;
`install_fail_closed`; no `MAX_LINK_HOPS` and no `physical_path` of its own; the input reading of `:173-182` becomes
the jq check, `read_hook_input` and `input_file_path FILE_PATH '.tool_input.file_path // .tool_input.notebook_path'`.
Merge hook: the two parameters and the copy before `INPUT=$(cat)`; that read failing and the load failing both call
`hook_fixed_ask 'the hook could not read its input or load its shared scripts'`; the load guard of D-10 over
`hook-protocol.sh`, `governed-paths.sh`, `governed-hook.sh` and `hook-paths.sh` in that order; nothing else changes, and the early probe
still leaves before anything is loaded. The comments that said the old file defines the same text now say that the
copy is the protocol's and is kept equal by `test-hook-protocol.sh`.

**D-07. Tests.** No `run_case`, `copy_case`, `run_raw`, `check` or `fail_closed_case` line of the three hook tests
changes, nor any of their continuation lines. Only lines that build hook copies change: each copy gets the shared
files it now needs beside it, and the deny test's early-exit copy inserts its `exit 3` after the line
`install_fail_closed`. The three cases of the edit test's section "the fail-closed protocol" test the protocol, so they
move verbatim (names, scripts, regexes) into `test-hook-protocol.sh` (ADR-0029 question 1). New cases:

- deny test: `a copy without the hook protocol asks with the fixed answer` (only the hook in its directory; anchored
  regex of the whole deny pre-load text of D-02).
- `test-hook-protocol.sh`: Task 1 adds 12 protocol cases and the 6 load rows of the CLAUDE.md hook (18); Task 2 adds
  7 copy cases and the 18 load rows of the governance hooks (43 in total). The names are in the tasks.

`test-hook-protocol.sh` follows the Build Rule: every case starts bash with `env -i` and an explicit allowlist, PATH
set to a directory of links to the real tools that case needs (a second directory without jq for the jq cases),
`TMPDIR` in the test's own temporary directory only for the cases that create `HOOK_WORK`, no locale in the allowlist
(the case script exports `LC_ALL=C` itself, as a hook does). Each protocol case runs `"$BASH_BIN" -uc` with a script
that sets `HOOK_REASON_PREFIX='Test hook: '` and `HOOK_CONFIRMATION='Confirm the test call.'`, exports `LC_ALL=C`,
sources the protocol, runs `install_fail_closed` and then the case's commands, as the edit test's helper of the moved
cases did. The load rows of D-10 run a hook copy instead, with the allowlist that D-10 names. The test checks answers
like the `check` helper of the deny test (one JSON object, event, decision, reason regex, exit 0, no `allow`), prints
`ok   - <name>` or `FAIL - <name> ...` and `<n> passed, <m> failed`, and exits non-zero when a case fails. Mode
100755, shebang, SPDX line, `set -euo pipefail`, an EXIT trap that removes its temporary directory. It finds the
repository from its own directory (`scripts/governance/`, two levels below the root), so a copy of the tree works the
same.

**D-08. Governed paths, lanes and records.** Every shell file of this plan is under `scripts/governance/**`, which is
governed (ADR-0015): create a file with the Write tool, change one with the Edit tool, rename with exactly one
`git mv scripts/governance/hook-common.sh scripts/governance/governed-hook.sh`, set the new test's mode with `chmod +x`.
The edit hook asks the author before each such edit in this worktree, which is expected; when the author declines a
prompt, stop and report. Never run `spotlessApply` or `shfmt -w` on them (a shell write): apply the diff that
`spotlessCheck` prints with the Edit tool. Not edited, so the lane of D4 item 4 stays line-disjoint:
`governance/governed-paths.txt` (the entry `scripts/governance/**` already governs the new files) and
`.claude/settings.json` (it registers the hook scripts, whose names do not change). Checked at planning: no build-logic
source, skill, codebase map document or other pending todo cites the old file (`GovernanceHooks.kt` checks only that
the two registered scripts exist and are governed, so `:build-logic:check` is not needed); the lexer, worktree
discovery, ask-rules rename and grammar todos cite hook line numbers and re-check them when executed, as this one did.
Do not edit `.planning/STATE.md`: the orchestrator owns it. Run each git command on its own, never in a loop, an `&&`
chain or a redirect; stage with plain `git add` on named paths and commit with plain `git commit` (the GSD commit
helper drops a staged deletion, UP-0033). Every commit subject carries the scope `(quick-261223-ksx)` and the commit
ends with the attribution trailer of the session. No Kotlin or Gradle file changes, so Qodana does not run.

**D-09. Verify blocks.** Each verify block is one subshell that exits 1 at the first failed gate with
`verify FAILED gate: <name>` and prints `verify: every gate passed` otherwise. Shell tests run with `/bin/bash` (3.2).
A gate never reads a status through a pipe into `tail` or `grep`: a test's output goes to a file first. Every value a
gate compares comes from a command substitution assigned on its own line with `|| gate_failed`, under `pipefail`, so a
failing producer fails the gate; no gate compares `"$(...)"` inline. `cmp` is read by its exit status, where 2 (an
error) fails the gate. A text is searched with `case`, never with `printf | grep -q`, whose early exit can end the
`printf` with SIGPIPE under `pipefail`.

**D-10. The load guard and the load matrix.**

- Each hook loads the libraries it needs before `install_fail_closed` in one `if`. Its condition is: `SCRIPT_DIR`
  empty, or `! source` of any of these libraries, or `! declare -F <functions> >/dev/null`. Its body calls
  `hook_fixed_ask` with the hook's pre-load text of D-02. Every `source` of these libraries is inside that condition,
  and `install_fail_closed` comes right after the `if`.
- `<functions>` names every function of a guarded library that the hook calls, or that another guarded library calls:
  the protocol functions the hook calls (`install_fail_closed`, `ask_author`, `no_decision`, `read_hook_input`,
  `input_file_path`, and `deny_call` in the CLAUDE.md hook); `governed_globs` and `glob_match` of `governed-paths.sh`,
  which `governed-hook.sh` calls; `load_governed_globs` and `match_governed`; the path functions the hook calls
  (`physical_path` in both file hooks, `join_path` in the merge hook, `lexical_path` where the hook calls it); and
  `main_checkout_root` in the edit hook.
- Why the check: a library that loads but is empty or cut short defines nothing, and bash 3.2 runs no handler for an
  unknown command (`command_not_found_handle` came with bash 4.0). Without the check, `match_governed` in an `if`
  returns 127, which reads as "not governed", and the merge hook reaches `no_decision`. `declare -F` is a builtin, so
  the check needs no program on PATH, as the cases "without jq" and "without tr" require. A planning prototype under
  `/bin/bash` 3.2.57 confirmed both points: `declare -F` returns 1 when any named function is missing, and a guard of
  this form answers the fixed ask for a missing library, an empty library and an empty protocol.
- The CLAUDE.md hook loads `scripts/lib/claude-md-sections.sh` and `scripts/lib/gsd.sh` lazily as today: a failed
  `source` asks and names the library. They stay outside the guard.
- The load matrix of `test-hook-protocol.sh` is a table with one row per hook, library and variant:

| Hook | Libraries | Variants |
|------|-----------|----------|
| `ask-governed-edit.sh` | `scripts/governance/hook-protocol.sh`, `scripts/governance/governed-paths.sh`, `scripts/governance/governed-hook.sh`, `scripts/governance/hook-paths.sh`, `scripts/lib/main-checkout.sh` | missing, empty |
| `ask-governed-merge.sh` | `scripts/governance/hook-protocol.sh`, `scripts/governance/governed-paths.sh`, `scripts/governance/governed-hook.sh`, `scripts/governance/hook-paths.sh` | missing, empty |
| `deny-claude-md-managed-edit.sh` | `scripts/governance/hook-protocol.sh`, `scripts/governance/hook-paths.sh` | missing, empty |
| `deny-claude-md-managed-edit.sh` | `scripts/lib/claude-md-sections.sh`, `scripts/lib/gsd.sh` | missing |

  The deny test already covers an empty `claude-md-sections.sh`. An empty `gsd.sh` only leaves the command out of a
  deny reason, which is never silence.
- Each row copies the repository's `scripts/governance/*.sh`, `scripts/lib/*.sh` and `governance/governed-paths.txt`
  into a fresh tree in the test's temporary directory, then deletes or empties the one library. It runs the copied hook
  with `env -i` and this allowlist: PATH set to a directory of links to `cat`, `dirname`, `jq`, `readlink`, `sed` and
  `tr`; `HOME` and `TMPDIR` in the test's temporary directory; the git isolation pair, because the edit hook runs git
  past its guard; `CLAUDE_PROJECT_DIR` set to the tree.
- The inputs: for the edit hook, an Edit of the tree's `governance/governed-paths.txt`; for the merge hook, a Bash
  `git merge feature` with the tree as cwd; for the CLAUDE.md hook, an Edit of the tree's `CLAUDE.md`.
- Each row requires one ask object. For a guarded library, its reason must match the whole pre-load text of D-02,
  anchored. For a lazy library of the CLAUDE.md hook, its reason must match
  `^CLAUDE\.md guard \(ADR-0028\): the hook could not load scripts/lib/<name>, so it asks\.`. The exact text proves
  that the guard answered, and not a later failure that also asks.
- Row names: `<hook file> without <library path> asks` and `<hook file> with an empty <library path> asks`.
- What the gates catch, simulated on the planning prototype:
  - a `source` moved after the guard, with its functions still in the check: the hook answers the fixed ask on every
    input, so every functional case of that hook's test fails (gate "the merge hook test passes");
  - moved after the guard and dropped from the check, which is the fail-open of the plan checker's finding: a missing
    library leaves the hook silent, so its load row fails (gate "test-hook-protocol.sh passes");
  - moved before the guard and still checked: the output equals the guarded form's, and the hook still fails closed.
- Task 2 proves on the real merge hook that disabling its function check in a scratch copy fails the row
  `ask-governed-merge.sh with an empty scripts/governance/governed-hook.sh asks`.
</planning_decisions>

<target_text>
Block A, the "Shared code." bullet of ADR-0015 (replaces the bullet that starts at line 142; keep the link forms):

    - **Shared code.** `governed-paths.sh` holds the grammar and the glob matcher and is also sourced by `check-pr.sh`.
      Three files hold what the hooks share, each with one purpose: `hook-protocol.sh` the protocol below, which the
      CLAUDE.md hook of [ADR-0028](0028-generated-claude-md-sections.md) uses too, with its own reason prefix and
      confirmation sentence; `governed-hook.sh` the governed-path part of the two hooks of this decision, which reads
      the governed list from the session's tree and matches a path in folded ASCII case; and `hook-paths.sh` the
      reading of a path as written and with its symbolic links followed, by one helper.
      [ADR-0003](0003-governance-gate-trust-boundary.md) does not require the gate to be self-contained: the library
      lies under the same governed `scripts/governance/**` and comes from the same tree. `GovernedPaths` in
      build-logic mirrors both the grammar and the matcher.

Block B, appended to the "Protocol." bullet of ADR-0015:

    Each hook keeps a copy of the fixed answer of `hook-protocol.sh` above its first `source`, so it asks even when the
    shared files cannot be loaded. It loads them in one guard that also checks that the functions it uses are
    defined, so a missing or empty file makes it ask too. `test-hook-protocol.sh` keeps every copy equal to the
    protocol's text. The deny answer of the protocol serves only the CLAUDE.md hook.

Block C, a new bullet of the Confirmation of ADR-0015, after the bullet on the two hook tests:

    - `scripts/governance/test-hook-protocol.sh` runs the answers, the EXIT trap and the fixed answer of the protocol.
      It compares the copy of the fixed answer in each hook with the protocol's text byte for byte and checks that the
      copy stands above the hook's first `source`, on planted changes too. It also runs each hook with every library
      that the hook loads missing, and with each guarded library empty, and requires the fixed answer.

Block D, the last bullet of More Information of ADR-0015, with the front matter `date` set to the same day:

    - Update of <commit day> (quick task 261223-ksx): no decision changed. The hook protocol moved into
      `hook-protocol.sh`, which all three hooks source, the CLAUDE.md hook included; the governed-path part into
      `governed-hook.sh`; and the reading of paths, with one helper that follows symbolic links, into `hook-paths.sh`
      ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), rules 1 and 2).

Block E, the Outcome of the todo (adapt the counts to the final run):

    Done in quick task 261223-ksx (<commit day>) on the branch `gsd/phase-4-hook-protocol`. Name the three shared
    files and what each holds; that the old file became `governed-hook.sh` by `git mv`; `physical_path` with the only
    `MAX_LINK_HOPS` serving both file hooks, and the one stricter answer of the CLAUDE.md hook below a directory that
    cannot be entered; the load guard with its `declare -F` check and the load matrix of 24 rows; the pre-load copies
    and `test-hook-protocol.sh` with its planted-drift and disabled-check proofs; the counts 63, 169, 67 and 43; that
    the deny hook keeps `fold` and why; that the line numbers were re-checked after D1, D3 and D4; ADR-0015 as the
    record; and that the plan and summary are in `.planning/quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco/`.
</target_text>

<detector_outcomes>
- API coverage (`workflow.api_coverage_gate`): the detector `.claude/gsd-core/bin/lib/api-coverage.cjs`, run over
  this plan, returned `detected: false`. The item integrates no external API, so no `COVERAGE.md` is written.
- Assumption delta: `assumption-delta scan 261223-ksx --json` returned `skipped: true, reason: phase_unresolved`,
  because a quick item has no ROADMAP section, so the checkpoint does not fire. The detector run directly over this
  plan's text returned `detected: true` on the words "also" (the gate's file) and "second" (a second JSON answer),
  neither a second identity. The one real generalisation is D-02, a constant reason prefix becoming a parameter, and
  it is recorded as "promote": the generic protocol is the primary, and the governed-path wording becomes the value of
  two hooks instead of a default beside it.
- Schema push gate: no Payload, Prisma, Drizzle, Supabase or TypeORM file is in scope; skipped.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on `high`): the `<threat_model>` below; its three
  high threats are mitigated by the gates of Tasks 1 and 2.
</detector_outcomes>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: End-to-end "the CLAUDE.md hook answers through the shared protocol and resolves links with the shared helper"</name>
  <files>scripts/governance/hook-protocol.sh, scripts/governance/hook-paths.sh, scripts/governance/test-hook-protocol.sh, scripts/governance/deny-claude-md-managed-edit.sh, scripts/governance/test-deny-claude-md-managed-edit.sh</files>
  <precondition>HEAD is b4303b58 or a descendant that changes only `.planning/`, and under `/bin/bash` the three hook tests end with `66 passed, 0 failed`, `169 passed, 0 failed` and `66 passed, 0 failed` with the sorted case-name checksums of the context block.</precondition>
  <read_first>
    - scripts/governance/hook-common.sh (whole, 177 lines)
    - scripts/governance/deny-claude-md-managed-edit.sh (whole, 284 lines)
    - scripts/governance/ask-governed-edit.sh lines 40-100 and 173-182 (load pattern, `physical_path`, input reading)
    - scripts/governance/test-deny-claude-md-managed-edit.sh lines 1-30, 130-175 and 300-380
    - scripts/governance/test-ask-governed-edit.sh lines 280-319 (the three fail-closed cases that move)
    - scripts/lint/shell-tests-and-isolation.sh lines 1-30 and the Build Rules of .claude/CLAUDE.md
    - scripts/lib/claude-md-sections.sh and scripts/lib/gsd.sh (function names only, for the lazy load rows)
    - the planning decisions D-01 to D-10 of this plan
  </read_first>
  <behavior>
    - test-hook-protocol.sh, written first and failing while the protocol is missing, passes exactly these 12 cases: "ask_author answers ask with the prefix of the hook" (regex `^Test hook: the reason$`); "deny_call answers deny with the prefix of the hook" (same regex, decision deny); "no_decision prints nothing and exits 0"; the three moved cases "an unexpected exit becomes an ask that names the status", "an unset variable becomes an ask" and "a reason with quotes and backslashes stays valid JSON", unchanged; "an undecided exit ends with the confirmation of the hook" (`exit 3`, regex `^Test hook: the hook stopped before it decided \(exit status 3\), so it asks\. Confirm the test call\.$`); "without jq ask_author gives the fixed answer" and "without jq deny_call gives the fixed ask, never a deny" (both ask, regex `^Test hook: the hook could not finish its check, so it asks\. Confirm the test call\.$`); "hook_fixed_ask prints the prefix, the text and the confirmation of the hook" (`trap - EXIT; hook_fixed_ask 'the hook tried'`, because a hook calls the copy before it installs the trap; regex `^Test hook: the hook tried, so it asks\. Confirm the test call\.$`); "the EXIT trap removes HOOK_WORK after a decision" and "the EXIT trap removes HOOK_WORK after an undecided exit" (the script creates the directory with mktemp under TMPDIR, records its path in a file beside it, then calls no_decision or exits 3; the case passes only when the answer is right, the recorded directory existed and it is gone).
    - test-hook-protocol.sh also passes the 6 load rows of the CLAUDE.md hook (D-10), 18 cases in total: "deny-claude-md-managed-edit.sh without scripts/governance/hook-protocol.sh asks", "deny-claude-md-managed-edit.sh with an empty scripts/governance/hook-protocol.sh asks", "deny-claude-md-managed-edit.sh without scripts/governance/hook-paths.sh asks" and "deny-claude-md-managed-edit.sh with an empty scripts/governance/hook-paths.sh asks" (the whole deny pre-load text of D-02, anchored); "deny-claude-md-managed-edit.sh without scripts/lib/claude-md-sections.sh asks" and "deny-claude-md-managed-edit.sh without scripts/lib/gsd.sh asks" (the lazy-load reason of D-10).
    - The deny test passes its 66 base cases with unchanged names plus "a copy without the hook protocol asks with the fixed answer", whose regex is the whole deny pre-load text of D-02, anchored.
  </behavior>
  <action>
Wire the protocol and the link helper through the CLAUDE.md hook end to end (D-01 to D-05, D-07, D-10). The edit and
merge hooks, the edit test and the old shared file stay untouched in this task; Task 2 removes their duplicates.

1. Create `scripts/governance/test-hook-protocol.sh` with the Write tool as D-07, D-10 and the behavior block say: the
   protocol cases, and the load matrix as a table, one line per row, run by one helper that builds the copied tree of
   D-10, so Task 2 adds rows without new code. Run it with `/bin/bash` and see it fail because the protocol file is
   missing (RED).
2. Create `scripts/governance/hook-protocol.sh` with the Write tool (D-01, D-02, D-03): the header of D-01 that also
   names the answers, the two parameters and their JSON restriction, the fixed answer and its copies, the fail-closed
   rule with `onFailure: "block"`, `HOOK_WORK` and the input readers; then `HOOK_DECIDED=0`, `HOOK_WORK=''`, the string
   filter verbatim from the old file under the name `HOOK_STRING_FILTER`, and the functions. `hook_answer <ask|deny>
   <reason>` sets `HOOK_DECIDED=1`, prints the object through `jq -cn` with the reason `$HOOK_REASON_PREFIX$2`, and
   falls back to `hook_fixed_ask 'the hook could not finish its check'` when jq is missing or fails. `ask_author` and
   `deny_call` call it with the literal decisions ask and deny; nothing in the protocol prints any other decision.
   `no_decision`, `read_hook_input` and `input_string` keep the code of the old file. `hook_on_exit` keeps the exit
   status, removes `HOOK_WORK` when it is set, and asks as D-02 says when nothing was decided; `install_fail_closed`
   installs it as the EXIT trap. `input_file_path <variable> <jq path>` reads the path and `.cwd` with `input_string`,
   asks with the four reasons of the edit hook's `:175-182` in the same order, and stores the absolute path.
3. Create `scripts/governance/hook-paths.sh` with the Write tool (D-01, D-04): the header, `readonly MAX_LINK_HOPS=40`
   with its comment from the edit hook, the `__` note, `lexical_path` and `join_path` verbatim from the old file and
   `physical_path` verbatim from the edit hook.
4. Change `scripts/governance/deny-claude-md-managed-edit.sh` with the Edit tool as D-05 says: the header paragraph,
   the pre-load section with the load guard of D-10 (its `declare -F` names the protocol and path functions the hook
   calls), deletion of its own protocol, `resolve_links` and `MAX_LINK_HOPS`, the input reading through
   the protocol, `physical_path TARGET "$FILE_PATH"`, the lazy load from the top `SCRIPT_DIR`, `HOOK_WORK`, and the
   renamed calls. Copy `hook_fixed_ask` byte for byte from the protocol.
5. Change `scripts/governance/test-deny-claude-md-managed-edit.sh` with the Edit tool as D-07 says: copy
   `hook-protocol.sh` and `hook-paths.sh` beside the hook in the directories of `UNDECIDED`, `LONELY`, `EMPTY_LIB`,
   `EMPTY_PROGRAM` and `NO_GSD`; anchor the early-exit `awk` on the line `install_fail_closed`; add the new case with
   its own copy directory, using `copy_case` and the input `$INSIDE`; add "or without the hook protocol" to the header
   sentence on the copies. No other line changes.
6. Run `chmod +x scripts/governance/test-hook-protocol.sh`, then stage the five files with plain `git add` on their
   paths (one git command), so the lint steps and `git grep` see the new files. Run the verify block, fix every finding
   at its cause, and commit with the subject `refactor(quick-261223-ksx): answer the CLAUDE.md hook through a shared
   hook protocol`.
  </action>
  <verify>
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
W=$(mktemp -d) || gate_failed "create a temporary directory"
P=scripts/governance/hook-protocol.sh
H=scripts/governance/hook-paths.sh
D=scripts/governance/deny-claude-md-managed-edit.sh
T=scripts/governance/test-hook-protocol.sh
NEW='a copy without the hook protocol asks with the fixed answer'
test -x "$T" || gate_failed "test-hook-protocol.sh is executable"
/bin/bash "$T" >"$W/p.out" 2>&1 || gate_failed "test-hook-protocol.sh passes"
last=$(tail -n 1 "$W/p.out") || gate_failed "read the summary line of test-hook-protocol.sh"
test "$last" = '18 passed, 0 failed' || gate_failed "test-hook-protocol.sh runs its 18 cases ($last)"
for name in 'an unexpected exit becomes an ask that names the status' 'hook_fixed_ask prints the prefix, the text and the confirmation of the hook' 'the EXIT trap removes HOOK_WORK after an undecided exit' 'deny-claude-md-managed-edit.sh without scripts/governance/hook-protocol.sh asks' 'deny-claude-md-managed-edit.sh with an empty scripts/governance/hook-protocol.sh asks' 'deny-claude-md-managed-edit.sh without scripts/governance/hook-paths.sh asks' 'deny-claude-md-managed-edit.sh with an empty scripts/governance/hook-paths.sh asks' 'deny-claude-md-managed-edit.sh without scripts/lib/claude-md-sections.sh asks' 'deny-claude-md-managed-edit.sh without scripts/lib/gsd.sh asks'; do grep -q -x -F "ok   - $name" "$W/p.out" || gate_failed "protocol case: $name"; done
/bin/bash scripts/governance/test-deny-claude-md-managed-edit.sh >"$W/d.out" 2>&1 || gate_failed "the deny hook test passes"
last=$(tail -n 1 "$W/d.out") || gate_failed "read the summary line of the deny hook test"
test "$last" = '67 passed, 0 failed' || gate_failed "the deny hook test runs its 66 base cases and the new one ($last)"
grep -q -x -F "ok   - $NEW" "$W/d.out" || gate_failed "the new deny case passes"
sum=$(sed -n 's/^ok   - //p' "$W/d.out" | grep -v -x -F "$NEW" | LC_ALL=C sort | cksum) || gate_failed "checksum the deny case names"
test "$sum" = '2497882161 3906' || gate_failed "the 66 base cases of the deny hook keep their names ($sum)"
fns() { grep -E '^[a-z_]+\(\) \{$' "$1" | sed 's/() {$//' | LC_ALL=C sort | tr '\n' ' '; }
list=$(fns "$D") || gate_failed "list the functions of the deny hook"
test "$list" = 'fold hook_fixed_ask jq_program split_text ' || gate_failed "the deny hook defines only fold, jq_program, split_text and the copy ($list)"
list=$(fns "$P") || gate_failed "list the functions of hook-protocol.sh"
test "$list" = 'ask_author deny_call hook_answer hook_fixed_ask hook_on_exit input_file_path input_string install_fail_closed no_decision read_hook_input ' || gate_failed "hook-protocol.sh defines exactly the protocol functions ($list)"
list=$(fns "$H") || gate_failed "list the functions of hook-paths.sh"
test "$list" = 'join_path lexical_path physical_path ' || gate_failed "hook-paths.sh defines exactly the path functions ($list)"
fix() { awk 'index($0, "hook_fixed_ask() {") == 1 { f = 1 } f { print } f && $0 == "}" { exit }' "$1"; }
fix "$P" >"$W/p.fix" || gate_failed "extract the protocol's fixed answer"
fix "$D" >"$W/d.fix" || gate_failed "extract the deny hook's copy"
test -s "$W/p.fix" || gate_failed "the protocol defines hook_fixed_ask"
cmp -s "$W/p.fix" "$W/d.fix"
rc=$?
test "$rc" = 0 || gate_failed "the deny hook's copy of hook_fixed_ask equals the protocol's text (cmp exit $rc)"
pos=$(awk 'index($0, "hook_fixed_ask() {") == 1 && !c { c = NR } index($0, "source \"$SCRIPT_DIR/") && !s { s = NR } END { if (c && s && c < s) print "above"; else print "not above" }' "$D") || gate_failed "find the copy and the first source of the deny hook"
test "$pos" = above || gate_failed "the deny hook's copy of hook_fixed_ask stands above its first source"
hops=$(git grep -l 'MAX_LINK_HOPS=' -- scripts) || gate_failed "git grep of MAX_LINK_HOPS runs"
test "$hops" = "$(printf '%s\n' scripts/governance/ask-governed-edit.sh scripts/governance/hook-paths.sh)" || gate_failed "the deny hook keeps no MAX_LINK_HOPS of its own ($hops)"
mise x -- scripts/lint.sh shellcheck editorconfig reuse typos latin-script || gate_failed "lint steps shellcheck, editorconfig, reuse, typos, latin-script"
mise x -- ./gradlew spotlessCheck --console=plain || gate_failed "spotlessCheck"
echo "verify: every gate passed" )</automated>
    <!-- test-hook-protocol.sh cases passed: [HEAD=absent EXPECT==18 @b4303b58] -->
    <!-- load rows of the CLAUDE.md hook passed: [HEAD=absent EXPECT==6 @b4303b58 GUARD MUTATION: a guarded source or the declare -F check removed from the deny hook] -->
    <!-- deny copy of hook_fixed_ask above the first source line: [HEAD=absent EXPECT==present @b4303b58 GUARD MUTATION: the copy moved below the load guard] -->
    <!-- deny test cases passed: [HEAD=66 EXPECT==67 @b4303b58] -->
    <!-- deny base case names with cksum 2497882161 3906 once the new case is left out: [HEAD=present EXPECT==present @b4303b58 GUARD MUTATION: a base case renamed, dropped or failing] -->
    <!-- deny hook functions besides fold, jq_program, split_text and the copy (answer, ask, deny, input_string, no_decision, resolve_links): [HEAD=6 EXPECT==0 @b4303b58] -->
    <!-- function lists of hook-protocol.sh and hook-paths.sh as D-01 names them: [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- deny copy of hook_fixed_ask byte-equal to the protocol's: [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- MAX_LINK_HOPS definitions in the deny hook: [HEAD=1 EXPECT==0 @b4303b58] -->
    <!-- MAX_LINK_HOPS definitions in hook-paths.sh: [HEAD=absent EXPECT==1 @b4303b58] -->
  </verify>
  <done>The CLAUDE.md hook loads `hook-protocol.sh` and `hook-paths.sh` in the guard of D-10, keeps a byte-equal copy of `hook_fixed_ask` above its first source, and has no protocol, string filter or link loop of its own; the deny test passes 67 with its 66 base names unchanged; `test-hook-protocol.sh` passes 18, the 6 load rows of the CLAUDE.md hook included; the lint steps and `spotlessCheck` pass; one commit.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The governance hooks source the protocol, the governed-path part and the path helpers, and the copies stay equal</name>
  <files>scripts/governance/governed-hook.sh, scripts/governance/ask-governed-edit.sh, scripts/governance/ask-governed-merge.sh, scripts/governance/test-ask-governed-edit.sh, scripts/governance/test-hook-protocol.sh</files>
  <read_first>
    - scripts/governance/hook-common.sh (whole) and scripts/governance/hook-protocol.sh (whole, from Task 1)
    - scripts/governance/ask-governed-edit.sh lines 1-100 and 170-190
    - scripts/governance/ask-governed-merge.sh lines 1-90 and 1335-1350
    - scripts/governance/test-ask-governed-edit.sh lines 280-319
    - scripts/governance/test-hook-protocol.sh (whole, from Task 1)
    - the planning decisions D-01, D-02, D-03, D-06, D-07, D-08 and D-10
  </read_first>
  <behavior>
    - test-hook-protocol.sh passes 43 cases: the 18 of Task 1; the 7 copy cases "the hooks that source the protocol are the three hooks of the repository", "ask-governed-edit.sh holds the fixed answer of the protocol unchanged above its first source", "ask-governed-merge.sh holds the fixed answer of the protocol unchanged above its first source", "deny-claude-md-managed-edit.sh holds the fixed answer of the protocol unchanged above its first source", "a copy with one changed byte in its fixed answer is found", "a copy without the fixed answer is found" and "a copy below the first source is found" (the last three build their copies from the real deny hook in the test's temporary directory, as D-03 says); and the 18 load rows of D-10 for the governance hooks, named "<hook file> without <library path> asks" and "<hook file> with an empty <library path> asks" for ask-governed-edit.sh with the five libraries of its row and ask-governed-merge.sh with the four of its row.
    - A copied tree whose deny hook has a trailing space after its line `hook_fixed_ask() {` makes test-hook-protocol.sh exit non-zero with exactly one FAIL line, the one of the deny hook's copy case.
    - A copied tree whose merge hook has its `declare -F` check replaced by `true` makes test-hook-protocol.sh exit non-zero with the FAIL line of "ask-governed-merge.sh with an empty scripts/governance/governed-hook.sh asks".
    - The edit test passes 63 cases whose sorted names give 391222192 3588; the merge test passes 169 with 3085971332 7429; the deny test still passes 67.
  </behavior>
  <action>
Move the two governance hooks onto the shared files and make the copy test and the load matrix complete (D-01, D-03,
D-06, D-07, D-08, D-10).

1. Add the seven copy cases and the 18 load rows of the behavior block to `scripts/governance/test-hook-protocol.sh`
   with the Edit tool (D-03, D-07, D-10): one function that prints a file's definition from the line starting
   `hook_fixed_ask() {` through the next line `}` and fails when the file holds no such line or more than one; one that
   compares it with the protocol's and requires the definition line above the first line holding
   `source "$SCRIPT_DIR/`; the discovery of D-03 over the non-test scripts of the test's own directory; the 18 rows in
   the table of Task 1. Run it and see the edit and merge cases fail (RED).
2. Rename with exactly one git command: `git mv scripts/governance/hook-common.sh scripts/governance/governed-hook.sh`.
   Then, with the Edit tool, remove from it everything but `load_governed_globs`, the `__` note, `match_governed` and
   `fold_case`, and write its header as D-01 says (its purpose; sourced by the two governance hooks after
   `hook-protocol.sh` and `governed-paths.sh`; `LC_ALL=C`; bash 3.2).
3. Change `scripts/governance/ask-governed-edit.sh` with the Edit tool as D-06 says, with the copy of `hook_fixed_ask`
   byte for byte from the protocol and the load guard of D-10, whose `declare -F` names the functions D-10 lists for
   the edit hook.
4. Change `scripts/governance/ask-governed-merge.sh` with the Edit tool as D-06 says, with the same copy and the load
   guard of D-10 for the merge hook, with one `declare -F` in the file. Touch no line below the load section.
5. Change `scripts/governance/test-ask-governed-edit.sh` with the Edit tool (D-07): the copy line of the
   `main-checkout.sh` case copies the hook with `hook-protocol.sh`, `governed-paths.sh`, `governed-hook.sh` and
   `hook-paths.sh`; delete the section "the fail-closed protocol" with its helper and its three cases, which
   `test-hook-protocol.sh` holds since Task 1. No other line changes.
6. Stage the five paths and the deleted path with plain `git add` (one git command; `git mv` staged the rename already),
   run the verify block, fix every finding at its cause, and commit with the subject
   `refactor(quick-261223-ksx): move the governance hooks onto the shared hook protocol`.
  </action>
  <verify>
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
W=$(mktemp -d) || gate_failed "create a temporary directory"
E=scripts/governance/ask-governed-edit.sh
M=scripts/governance/ask-governed-merge.sh
G=scripts/governance/governed-hook.sh
T=scripts/governance/test-hook-protocol.sh
test ! -e scripts/governance/hook-common.sh || gate_failed "the old shared file is gone"
/bin/bash scripts/governance/test-ask-governed-edit.sh >"$W/e.out" 2>&1 || gate_failed "the edit hook test passes"
last=$(tail -n 1 "$W/e.out") || gate_failed "read the summary line of the edit hook test"
test "$last" = '63 passed, 0 failed' || gate_failed "the edit hook test runs its 63 remaining cases ($last)"
sum=$(sed -n 's/^ok   - //p' "$W/e.out" | LC_ALL=C sort | cksum) || gate_failed "checksum the edit case names"
test "$sum" = '391222192 3588' || gate_failed "the edit cases keep their names, without the three moved ones ($sum)"
/bin/bash scripts/governance/test-ask-governed-merge.sh >"$W/m.out" 2>&1 || gate_failed "the merge hook test passes"
last=$(tail -n 1 "$W/m.out") || gate_failed "read the summary line of the merge hook test"
test "$last" = '169 passed, 0 failed' || gate_failed "the merge hook test runs 169 cases ($last)"
sum=$(sed -n 's/^ok   - //p' "$W/m.out" | LC_ALL=C sort | cksum) || gate_failed "checksum the merge case names"
test "$sum" = '3085971332 7429' || gate_failed "the merge cases keep their names ($sum)"
/bin/bash scripts/governance/test-deny-claude-md-managed-edit.sh >"$W/d.out" 2>&1 || gate_failed "the deny hook test passes"
last=$(tail -n 1 "$W/d.out") || gate_failed "read the summary line of the deny hook test"
test "$last" = '67 passed, 0 failed' || gate_failed "the deny hook test runs 67 cases ($last)"
/bin/bash "$T" >"$W/p.out" 2>&1 || gate_failed "test-hook-protocol.sh passes"
last=$(tail -n 1 "$W/p.out") || gate_failed "read the summary line of test-hook-protocol.sh"
test "$last" = '43 passed, 0 failed' || gate_failed "test-hook-protocol.sh runs its 43 cases ($last)"
for name in 'an unexpected exit becomes an ask that names the status' 'an unset variable becomes an ask' 'a reason with quotes and backslashes stays valid JSON' 'the hooks that source the protocol are the three hooks of the repository' 'ask-governed-edit.sh holds the fixed answer of the protocol unchanged above its first source' 'ask-governed-merge.sh holds the fixed answer of the protocol unchanged above its first source' 'deny-claude-md-managed-edit.sh holds the fixed answer of the protocol unchanged above its first source' 'a copy with one changed byte in its fixed answer is found' 'a copy without the fixed answer is found' 'a copy below the first source is found'; do grep -q -x -F "ok   - $name" "$W/p.out" || gate_failed "protocol case: $name"; done
for hook in ask-governed-edit.sh ask-governed-merge.sh; do for lib in hook-protocol.sh governed-paths.sh governed-hook.sh hook-paths.sh; do for form in without 'with an empty'; do grep -q -x -F "ok   - $hook $form scripts/governance/$lib asks" "$W/p.out" || gate_failed "load row: $hook $form scripts/governance/$lib"; done; done; done
for form in without 'with an empty'; do grep -q -x -F "ok   - ask-governed-edit.sh $form scripts/lib/main-checkout.sh asks" "$W/p.out" || gate_failed "load row: ask-governed-edit.sh $form scripts/lib/main-checkout.sh"; done
rows=$(grep -c -E '^ok   - [a-z-]+\.sh (without|with an empty) scripts/(governance|lib)/[a-z-]+\.sh asks$' "$W/p.out") || gate_failed "count the load rows"
test "$rows" = 24 || gate_failed "the load matrix runs 24 rows ($rows)"
copy_tree() { mkdir -p "$1/scripts/governance" "$1/scripts/lib" "$1/governance" && cp scripts/governance/*.sh "$1/scripts/governance/" && cp scripts/lib/*.sh "$1/scripts/lib/" && cp governance/governed-paths.txt "$1/governance/"; }
copy_tree "$W/drift" || gate_failed "copy the tree for the drift run"
awk 'index($0, "hook_fixed_ask() {") == 1 && !d { print $0 " "; d = 1; next } { print }' scripts/governance/deny-claude-md-managed-edit.sh >"$W/drift/scripts/governance/deny-claude-md-managed-edit.sh" || gate_failed "plant a trailing space in the scratch deny hook's copy"
cmp -s scripts/governance/deny-claude-md-managed-edit.sh "$W/drift/scripts/governance/deny-claude-md-managed-edit.sh"
rc=$?
test "$rc" = 1 || gate_failed "the planted copy differs from the real deny hook (cmp exit $rc)"
/bin/bash "$W/drift/scripts/governance/test-hook-protocol.sh" >"$W/drift.out" 2>&1
rc=$?
test "$rc" != 0 || gate_failed "test-hook-protocol.sh fails on a planted drift"
fails=$(grep -c '^FAIL - ' "$W/drift.out") || gate_failed "count the failures of the drift run"
test "$fails" = 1 || gate_failed "the planted drift is the only failure of the drift run ($fails)"
grep -q -F 'FAIL - deny-claude-md-managed-edit.sh holds the fixed answer of the protocol unchanged above its first source' "$W/drift.out" || gate_failed "the planted drift is reported for the deny hook"
copy_tree "$W/guard" || gate_failed "copy the tree for the guard run"
sed 's/declare -F /true /' "$M" >"$W/guard/scripts/governance/ask-governed-merge.sh" || gate_failed "disable the function check in the scratch merge hook"
cmp -s "$M" "$W/guard/scripts/governance/ask-governed-merge.sh"
rc=$?
test "$rc" = 1 || gate_failed "the scratch merge hook has its function check disabled (cmp exit $rc)"
/bin/bash "$W/guard/scripts/governance/test-hook-protocol.sh" >"$W/guard.out" 2>&1
rc=$?
test "$rc" != 0 || gate_failed "test-hook-protocol.sh fails when the merge hook checks no function"
grep -q -F 'FAIL - ask-governed-merge.sh with an empty scripts/governance/governed-hook.sh asks' "$W/guard.out" || gate_failed "the missing function check is reported for an empty governed-hook.sh"
fns() { grep -E '^[a-z_]+\(\) \{$' "$1" | sed 's/() {$//' | LC_ALL=C sort | tr '\n' ' '; }
list=$(fns "$E") || gate_failed "list the functions of the edit hook"
test "$list" = 'add_root agent_worktree_record below_agent_root check_candidate finish_worktree_record hook_fixed_ask is_agent_root match_relative ' || gate_failed "the edit hook keeps its own functions and the copy, without physical_path ($list)"
sum=$(grep -E '^[a-z_]+\(\) \{$' "$M" | sed 's/() {$//' | LC_ALL=C sort | cksum) || gate_failed "checksum the merge hook functions"
test "$sum" = '1430233496 482' || gate_failed "the merge hook keeps its functions and gains only the copy ($sum)"
list=$(fns "$G") || gate_failed "list the functions of governed-hook.sh"
test "$list" = 'fold_case load_governed_globs match_governed ' || gate_failed "governed-hook.sh holds only the governed-path functions ($list)"
hits=$(git grep -l 'MAX_LINK_HOPS=' -- scripts) || gate_failed "git grep of MAX_LINK_HOPS runs"
test "$hits" = scripts/governance/hook-paths.sh || gate_failed "only hook-paths.sh defines MAX_LINK_HOPS ($hits)"
hits=$(git grep -l 'readlink' -- 'scripts/governance/*.sh' ':!scripts/governance/test-*') || gate_failed "git grep of readlink runs"
test "$hits" = scripts/governance/hook-paths.sh || gate_failed "only hook-paths.sh follows links ($hits)"
hits=$(git grep -l 'STRING_FILTER=' -- scripts) || gate_failed "git grep of the string filter runs"
test "$hits" = scripts/governance/hook-protocol.sh || gate_failed "only hook-protocol.sh holds the string filter ($hits)"
mise x -- scripts/lint.sh shellcheck editorconfig reuse typos latin-script || gate_failed "lint steps shellcheck, editorconfig, reuse, typos, latin-script"
mise x -- ./gradlew spotlessCheck --console=plain || gate_failed "spotlessCheck"
echo "verify: every gate passed" )</automated>
    <!-- old shared file: [HEAD=present EXPECT==absent @b4303b58] -->
    <!-- edit test cases passed: [HEAD=66 EXPECT==63 @b4303b58] -->
    <!-- edit case names with cksum 391222192 3588: [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- merge test cases passed: [HEAD=169 EXPECT==169 @b4303b58 GUARD MUTATION: a merge case dropped or failing after the load change] -->
    <!-- merge case names with cksum 3085971332 7429: [HEAD=present EXPECT==present @b4303b58 GUARD MUTATION: a merge case renamed] -->
    <!-- test-hook-protocol.sh cases passed: [HEAD=absent EXPECT==43 @b4303b58] -->
    <!-- load rows passed: [HEAD=absent EXPECT==24 @b4303b58 GUARD MUTATION: a source outside the guard with its functions unchecked, or a library a hook needs left out of declare -F] -->
    <!-- exit of the scratch run with a trailing space planted in the deny copy, one FAIL line: [HEAD=absent EXPECT==error:1 @b4303b58] -->
    <!-- exit of the scratch run with the merge hook's declare -F replaced by true, its empty governed-hook.sh row failing: [HEAD=absent EXPECT==error:1 @b4303b58] -->
    <!-- merge hook functions, cksum of the list 225228258 467 at HEAD and 1430233496 482 after: [HEAD=28 EXPECT==29 @b4303b58] -->
    <!-- physical_path definitions in the edit hook: [HEAD=1 EXPECT==0 @b4303b58] -->
    <!-- files defining MAX_LINK_HOPS: [HEAD=2 EXPECT==1 @b4303b58] -->
    <!-- non-test governance scripts naming readlink: [HEAD=2 EXPECT==1 @b4303b58] -->
    <!-- files defining the string filter: [HEAD=2 EXPECT==1 @b4303b58] -->
  </verify>
  <done>The old shared file is gone; the edit and merge hooks load `hook-protocol.sh`, `governed-paths.sh`, `governed-hook.sh` and `hook-paths.sh` (and the edit hook `scripts/lib/main-checkout.sh`) in the guard of D-10 and keep a byte-equal copy of `hook_fixed_ask` above their first source; `physical_path`, `MAX_LINK_HOPS` and the string filter each live in one file; the hook tests pass 63, 169 and 67 with unchanged names; `test-hook-protocol.sh` passes 43, its 24 load rows included, fails on a planted drift with that one failure, and fails the empty governed-hook.sh row of the merge hook when its function check is disabled; the lint steps and `spotlessCheck` pass; one commit.</done>
</task>

<task type="auto">
  <name>Task 3: Record the shared hook files in ADR-0015, close the todo and run every gate</name>
  <files>docs/adr/0015-governance-hooks-for-worktrees-and-merges.md, .planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md</files>
  <read_first>
    - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md lines 1-5, 138-150 and 229-262
    - docs/adr/0003-governance-gate-trust-boundary.md lines 96-104 (the form of a dated update note)
    - .planning/todos/completed/2026-12-22-correct-what-up-0006-and-up-0013-say-about-an-axon-server-tr.md (the form of an Outcome)
    - the target_text blocks A to E and the planning decision D-08
  </read_first>
  <action>
Make the records follow and prove the whole item (D-08).

1. Change ADR-0015 with the Edit tool: the front matter `date` becomes the local date of the commit, the "Shared
   code." bullet becomes block A, the "Protocol." bullet gains block B, the Confirmation gains block C after the bullet
   on the two hook tests, and More Information ends with block D dated like the front matter. Keep every line within
   120 columns; Prettier formats Markdown, so apply the diff that `spotlessCheck` prints with the Edit tool. ADR-0028
   stays as it is: its text describes what the CLAUDE.md hook decides, which does not change, and ADR-0015 owns the
   protocol.
2. Search the tracked tree outside `.planning/` for the old file name and for `resolve_links` with `git grep`, and fix
   every hit; at the end of Task 2 only ADR-0015 is expected. The records under `.planning/` (the resolved debug
   session, the notes, older plans and the title of this todo in the lexer todo) stay as history.
3. Move the todo with one git command, `git mv` from `.planning/todos/pending/` to `.planning/todos/completed/`, and
   append `## Outcome` as block E says, with the Edit tool. Leave `.planning/STATE.md` alone.
4. Stage the two changed paths with plain `git add` (one git command) and commit with the subject
   `docs(quick-261223-ksx): record the shared hook files in ADR-0015 and close the todo`.
5. With every change committed except the quick task's own directory, whose plan and summary the orchestrator commits,
   run the verify block. The full `mise x -- scripts/lint.sh` is its last lint: exit 0 is
   the verdict; locally zizmor may run partial without a token and compose may be skipped without docker, which its
   summary names and which are not failures. Fix any finding at its cause in a further scoped commit and run the block
   again.
  </action>
  <verify>
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
A=docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
TODO=2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md
C=.planning/todos/completed/$TODO
D=$(sed -n 's/^date: "\([0-9-]*\)"$/\1/p' "$A") || gate_failed "read the date of ADR-0015"
test -n "$D" && test "$D" != 2026-11-24 || gate_failed "ADR-0015 carries the commit day as its date"
notes=$(grep -c -F -- "- Update of $D (quick task 261223-ksx): no decision changed." "$A") || gate_failed "find the note of 261223-ksx with the date of ADR-0015"
test "$notes" = 1 || gate_failed "ADR-0015 has one note of 261223-ksx with the same date ($notes)"
for word in '`hook-protocol.sh`' '`governed-hook.sh`' '`hook-paths.sh`' '`scripts/governance/test-hook-protocol.sh`'; do grep -q -F -- "$word" "$A" || gate_failed "ADR-0015 names $word"; done
long=$(awk 'length > 120' "$A") || gate_failed "scan ADR-0015 for lines over 120 columns"
test -z "$long" || gate_failed "no line of ADR-0015 over 120 columns"
git grep -q -e 'hook-common' -e 'resolve_links' -- . ':!.planning'
rc=$?
test "$rc" = 1 || gate_failed "no tracked file outside .planning names the old shared file or resolve_links (git grep exit $rc)"
test -f "$C" && test ! -e ".planning/todos/pending/$TODO" || gate_failed "the todo moved to completed"
outcome=$(awk '/^## Outcome$/{p=1;next} /^## /{p=0} p' "$C") || gate_failed "read the Outcome of the todo"
for word in 261223-ksx hook-protocol.sh governed-hook.sh hook-paths.sh physical_path test-hook-protocol.sh 'declare -F' ADR-0015; do case $outcome in *"$word"*) ;; *) gate_failed "the Outcome names $word" ;; esac; done
state=$(git log --fixed-strings --grep='(quick-261223-ksx)' --format=%h -- .planning/STATE.md) || gate_failed "git log of STATE.md runs"
test -z "$state" || gate_failed "no commit of this item touches .planning/STATE.md"
dirty=$(git status --porcelain -- . ':!.planning/quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco') || gate_failed "git status runs"
test -z "$dirty" || gate_failed "every change outside the quick task's own directory is committed"
log=$(git log --fixed-strings --grep='(quick-261223-ksx)' --no-renames --name-only --format=) || gate_failed "git log of this item's commits runs"
files=$(printf '%s\n' "$log" | sed -e '/^$/d' -e '/^\.planning\/quick\//d' | LC_ALL=C sort -u) || gate_failed "list the files of this item's commits"
expected=$(printf '%s\n' ".planning/todos/completed/$TODO" ".planning/todos/pending/$TODO" "$A" scripts/governance/ask-governed-edit.sh scripts/governance/ask-governed-merge.sh scripts/governance/deny-claude-md-managed-edit.sh scripts/governance/governed-hook.sh scripts/governance/hook-common.sh scripts/governance/hook-paths.sh scripts/governance/hook-protocol.sh scripts/governance/test-ask-governed-edit.sh scripts/governance/test-deny-claude-md-managed-edit.sh scripts/governance/test-hook-protocol.sh | LC_ALL=C sort) || gate_failed "build the planned file list"
test "$files" = "$expected" || gate_failed "the commits of this item touch exactly the planned files"
mise x -- scripts/lint.sh || gate_failed "the full lint"
mise x -- ./gradlew checkClaudeAskRules checkAdrs spotlessCheck --console=plain || gate_failed "checkClaudeAskRules, checkAdrs and spotlessCheck"
echo "verify: every gate passed" )</automated>
    <!-- ADR-0015 notes of 261223-ksx dated like the front matter, whose date is no longer 2026-11-24: [HEAD=0 EXPECT==1 @b4303b58] -->
    <!-- ADR-0015 naming the three shared files and the copy test: [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- ADR-0015 lines over 120 columns: [HEAD=0 EXPECT==0 @b4303b58 GUARD MUTATION: an edited line over 120 columns] -->
    <!-- tracked lines outside .planning naming the old file (10) or resolve_links (3); git grep then exits 1: [HEAD=13 EXPECT==0 @b4303b58] -->
    <!-- completed todo whose Outcome names the item, the files, the helper, the test and the ADR: [HEAD=absent EXPECT==present @b4303b58] -->
    <!-- commits of this item touching .planning/STATE.md: [HEAD=0 EXPECT==0 @b4303b58 GUARD MUTATION: a scoped commit of STATE.md] -->
    <!-- git status porcelain lines outside the quick task's directory: [HEAD=0 EXPECT==0 @b4303b58 GUARD MUTATION: an uncommitted or untracked file] -->
    <!-- files of the scoped commits outside .planning/quick, equal to the planned list: [HEAD=0 EXPECT==13 @b4303b58 GUARD MUTATION: governed-paths.txt, settings.json or STATE.md touched] -->
  </verify>
  <done>ADR-0015 names `hook-protocol.sh`, `governed-hook.sh`, `hook-paths.sh` and `test-hook-protocol.sh` with a dated note; no tracked file outside `.planning/` names the old file or `resolve_links`; the todo is completed with an Outcome; the item's commits touch exactly the planned files and none touches `.planning/STATE.md`; the full lint, `checkClaudeAskRules`, `checkAdrs` and `spotlessCheck` pass on the clean tree.</done>
</task>

</tasks>

<source_audit>
| Source item (description of 261223-ksx, its todo, the lane constraints, REQUIREMENTS) | Plan coverage |
|---|---|
| The old shared file no longer exists as a "common" file | D-01; Task 2 step 2 (`git mv`) and its gate; Task 3 citation gate |
| A generic hook protocol in its own sourced file: answers, fail-closed trap, input reading, reason prefix as a parameter | D-01, D-02; Task 1 steps 1-2 and its 12 protocol cases with anchored texts of a test prefix |
| The governed-path part lives apart | D-01; Task 2 step 2 (`governed-hook.sh`) and its function-list gate |
| All three hooks source the protocol instead of copying it | D-05, D-06; Task 1 step 4, Task 2 steps 3-4; the function-list gates and the load rows that remove each library |
| The pre-load fail-closed copies stay, guarded by a test that keeps them equal to the shared text | D-03; Task 1 copy and position gates; Task 2 copy cases and the drift scratch run |
| Every hook still fails closed without any one of its libraries (plan check iteration 1) | D-10; the load guard with `declare -F` in Tasks 1-2; the 24 load rows; the disabled-check scratch run of Task 2 |
| One link-following helper replaces resolve_links and physical_path, with one MAX_LINK_HOPS | D-04; Task 1 step 3-4; Task 2 gates on `MAX_LINK_HOPS` and `readlink` |
| Hook behaviour unchanged for every case of the existing hook tests | D-07; counts and case-name checksums in Tasks 1 and 2; the one stricter answer that no case pins is stated in D-04 and the must-haves |
| Every citation follows (governed-paths.txt, settings.json, codebase map, ADRs, skills, pending todos, build-logic) | D-08 (checked at planning: only ADR-0015 cites it outside `.planning/`); Task 3 steps 1-2 and the citation gate |
| The todo is closed with an Outcome | Task 3 step 3; block E; the Outcome gate |
| Proof: every hook shell test passes under env -i, unchanged plus new cases | Tasks 1-2 verify under /bin/bash; D-07 allowlist rule; `shell-tests-and-isolation` in the full lint |
| Proof: the pre-load equality test fails on a planted drift | Task 2 copy cases and the drift scratch run, which must fail on that one case |
| Proof: `mise x -- scripts/lint.sh` passes all steps | Task 3 verify |
| Proof: `./gradlew checkClaudeAskRules` (and `:build-logic:check` if build-logic reads the hook files) | Task 3 verify; D-08 says why `:build-logic:check` is not needed |
| Re-check every line number of the todo | The context block, re-checked at b4303b58 |
| Lane constraint: keep off governed-paths.txt and settings.json, or only hook-common lines | D-08: neither file is edited; Task 3 planned-files gate |
| Lane constraint: the orchestrator updates STATE.md | D-08; Task 3 STATE.md gate |
| Anchor links in planning text go in code spans | The plan quotes no anchor link |
| Governed files only with Edit and Write, or an approved git mv | D-08; every governed step of Tasks 1-3 |
| Todo: verification includes the hooks' shell tests, `checkClaudeAskRules` and the lint | Tasks 1-3 verify |
| Todo: the pull request needs the label | D-08; the orchestrator handles the label |
| REQ AIDEV-08 (governed edits ask the author) | The governance hooks keep every case (Task 2) and still fail closed (T-261223-ksx-01) |
| REQ CICD-08 (shellcheck for all shell scripts) | The `shellcheck` step in Tasks 1-2 and the full lint |
| REQ DOC-03 (ADRs record every significant decision) | Task 3 step 1 (ADR-0015) |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Claude Code to a PreToolUse hook | The tool input and cwd come from the agent's call and are untrusted; the hook's JSON answer decides whether the author is asked |
| a hook to its shared files | The hook trusts every file it sources; they load from the directory of the registered script under `${CLAUDE_PROJECT_DIR}`, never from a worktree an agent edits |
| a hook's exit to Claude Code | Exit 0 with no output means no decision, and exit 0 with output that is not the expected JSON is not a decision either, so a broken answer lets the call through |

## STRIDE Threat Register

Security level: ASVS 1, block on `high`. The three high threats are mitigated.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261223-ksx-01 | Elevation of privilege | a hook that cannot load one of its shared files, or loads one that is empty, stays silent (in the merge hook an undefined `match_governed` reads as "not governed"), so a governed edit, a governed merge or a managed-section edit passes without the author | high | mitigate | D-10: each hook loads its libraries in one guard whose `declare -F` checks the functions it depends on, and answers its copy of `hook_fixed_ask`; the 24 load rows remove each library of each hook, and empty each guarded one, and require the exact pre-load text; Task 2 shows the empty `governed-hook.sh` row fail when the merge hook's check is disabled; `onFailure: "block"` stays registered, checked by `checkClaudeAskRules` and the deny test |
| T-261223-ksx-02 | Tampering | a pre-load copy drifts from the protocol (a key or decision changed) or moves below the load guard, so Claude Code ignores the answer or the copy is undefined when a load fails | high | mitigate | `test-hook-protocol.sh` compares every copy byte for byte with the canonical text and requires it above the hook's first `source`, requires exactly the three hooks, and finds a planted byte, a missing copy and a copy at the end of the file; Task 2 proves the failure on a scratch tree |
| T-261223-ksx-03 | Elevation of privilege | a moved function changes a decision, so a governed edit or merge no longer asks or a managed-section edit is no longer denied | high | mitigate | Functions move verbatim (D-01, D-04); every case of the three hook tests keeps its name and result (counts and case-name checksums in Tasks 1 and 2), among them the agent-worktree, symbolic-link, case-spelling, merge-parsing and section cases |
| T-261223-ksx-04 | Tampering | a reason prefix or confirmation with a quote or backslash makes the fixed answer invalid JSON | medium | mitigate | D-02 values hold none, as the protocol header says; every hook's copy-without-shared-files case and the protocol case of `hook_fixed_ask` parse the output with jq |
| T-261223-ksx-05 | Spoofing | a symbolic link into a governed path or to a CLAUDE.md escapes the shared link helper | medium | mitigate | `physical_path` moves verbatim with the one `MAX_LINK_HOPS` (D-04); the link cases of the edit and deny tests pass unchanged; a prefix that cannot be entered asks, in the CLAUDE.md hook too (the stated stricter answer of D-04) |
| T-261223-ksx-06 | Tampering | a function or variable of a shared file shadows one of a hook in bash's single namespace | medium | mitigate | Protocol variables carry the `HOOK_` prefix and stored results use `__` locals; the function-list gates of Tasks 1 and 2 give each hook and shared file an exact list, so a duplicate definition fails; checked at planning that no hook defines a name of the shared files beyond the ones removed |
| T-261223-ksx-07 | Elevation of privilege | a governance hook answers allow or deny, which ADR-0015 rules out | low | mitigate | The protocol answers only through `ask_author` and `deny_call` with literal decisions and has no allow answer; the governance hooks call `ask_author` and `no_decision` only; every test's `check` fails on any output that holds `allow` |
| T-261223-ksx-08 | Tampering | an agent weakens the live hooks by editing the new shared files in its worktree | medium | mitigate | The hooks and their shared files load from `${CLAUDE_PROJECT_DIR}` (ADR-0015); the new files fall under the governed entry `scripts/governance/**`, so the edit hook asks in a non-agent worktree, the merge hook asks at merge time and the pull request needs the `governance-approved` label |
| T-261223-ksx-09 | Denial of service | the CLAUDE.md hook now loads two files on every Edit, Write and MultiEdit, and a missing one makes every edit ask | low | accept | Fail closed by design; the files ship beside the hook under the same governed directory; the cost is two `source` builtins before the early exit |
| T-261223-ksx-SC | Tampering | npm, pip or cargo installs | low | accept | No package is installed; the checks run the tools pinned by `mise.toml` and `gradle/libs.versions.toml` |
</threat_model>

<verification>
Each verify block is one subshell that exits 1 at the first failed gate and prints `verify FAILED gate: <name>`, and
prints `verify: every gate passed` otherwise (D-09).

- Task 1: `test-hook-protocol.sh` 18/0 with the 6 load rows of the CLAUDE.md hook; the deny test 67/0 with its 66 base
  names unchanged and the new case; the function lists of the deny hook, the protocol and `hook-paths.sh`; the deny
  copy equal to the protocol's and above the first `source`; `MAX_LINK_HOPS` gone from the deny hook; the lint steps
  shellcheck, editorconfig, reuse, typos and latin-script; `spotlessCheck`.
- Task 2: the old file gone; the edit test 63/0, the merge test 169/0 and the deny test 67/0 with their names; the
  protocol test 43/0 with the moved cases, the copy cases and 24 load rows; a scratch tree with a trailing space in the
  deny copy fails on that one case; a scratch tree with the merge hook's function check disabled fails the empty
  `governed-hook.sh` row; the function lists of the edit hook, the merge hook and `governed-hook.sh`; one file each for
  `MAX_LINK_HOPS`, link following and the string filter; the lint steps; `spotlessCheck`.
- Task 3: ADR-0015 date, note, file names and widths; no citation of the old file or `resolve_links` outside
  `.planning/`; the todo move and its Outcome; no item commit touching `.planning/STATE.md`; a clean tree; the item's
  commits limited to the planned files; the full `mise x -- scripts/lint.sh`; `checkClaudeAskRules`, `checkAdrs` and
  `spotlessCheck`.
</verification>

<success_criteria>
- `scripts/governance/hook-protocol.sh`, `scripts/governance/governed-hook.sh` and `scripts/governance/hook-paths.sh`
  each hold one purpose; the old shared file is gone.
- All three hooks source the protocol and answer exactly as before in every case of their tests; each still asks when
  any library it loads is missing or empty, from a copy above its first `source` that the protocol test keeps
  byte-equal.
- One `physical_path` with one `MAX_LINK_HOPS` serves both file hooks.
- The shell tests, the full lint and the Gradle checks pass; ADR-0015 records the change and the todo is completed with
  an Outcome.
</success_criteria>

<output>
Create `.planning/quick/261223-ksx-split-hook-common-sh-into-a-hook-protoco/261223-ksx-SUMMARY.md` when done
</output>
