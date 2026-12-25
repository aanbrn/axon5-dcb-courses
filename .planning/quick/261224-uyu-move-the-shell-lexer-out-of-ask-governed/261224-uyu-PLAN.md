---
phase: quick-261224-uyu
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/governance/shell-lexer.sh
  - scripts/governance/test-shell-lexer.sh
  - scripts/governance/ask-governed-merge.sh
  - scripts/governance/test-ask-governed-merge.sh
  - scripts/governance/test-hook-protocol.sh
  - scripts/governance/ask-governed-edit.sh
  - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
  - .planning/todos/completed/2026-12-20-move-the-shell-lexer-out-of-ask-governed-merge-sh.md
  - .planning/todos/completed/2026-12-20-wrap-the-worktree-discovery-of-ask-governed-edit-sh-in-a-fun.md
files_deleted:
  - .planning/todos/pending/2026-12-20-move-the-shell-lexer-out-of-ask-governed-merge-sh.md
  - .planning/todos/pending/2026-12-20-wrap-the-worktree-discovery-of-ask-governed-edit-sh-in-a-fun.md
autonomous: true
requirements: [AIDEV-08, CICD-08, DOC-03]

estimate:
  # 1.10x the 100000-token smart-zone budget (advisory). The orchestrator accepts the overrun instead of a split:
  # Task 3 records the facts of Tasks 1 and 2 in ADR-0015 and the todo Outcomes and runs the final gates over the
  # files of all three, so a slice of its own would reload that context.
  tokens: 110000
  raw_tokens: 220000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "scripts/governance/shell-lexer.sh holds the whole shell lexer (lex_command, its ten lex_* helpers, is_shell_name and the four lexer patterns), holds no merge wording, calls nothing of a hook and names no user, and ask-governed-merge.sh defines no lex_* function (ADR-0029 questions 1 and 3)"
    - "ask-governed-merge.sh loads shell-lexer.sh in its one load guard and checks lex_command and is_shell_name with declare -F, so a missing or empty shell-lexer.sh gives the fixed ask, which two new load-matrix rows of test-hook-protocol.sh prove"
    - "One owner each (ADR-0029 question 2): the shell names live only in is_shell_name, which the lexer and both sites of the merge hook use; the two merge words live in one case pattern, holds_merge_word; the deletion filter lives only in mentions_merge, which the early probe uses; the capped list of a reason is built only by join_capped"
    - "ask-governed-edit.sh runs its worktree discovery in one function, discover_agent_roots, called once at top level, whose working state is local and whose helper takes its inputs as arguments and gives its result through its exit status and a variable the caller names (ADR-0029 question 1)"
    - "Behaviour is unchanged: test-ask-governed-edit.sh is byte-unchanged and passes 64 of 64; test-ask-governed-merge.sh passes 170 of 170 with only the copy list of its undecided fixture changed; test-hook-protocol.sh passes 45 of 45 (43 plus the two rows); the eight unchanged lex_* helpers are byte-equal to their text at bf529329; a plain Bash command still leaves the merge hook without starting any program"
    - "scripts/governance/test-shell-lexer.sh tests the lexer directly, each case in env -i bash with an empty tool directory as PATH and the merge hook's shell options, and the shell-tests-and-isolation step of mise x -- scripts/lint.sh runs it without an inherited-environment line"
    - "ADR-0015 names shell-lexer.sh and test-shell-lexer.sh with a dated update, both todos sit in .planning/todos/completed/ with an Outcome, and mise x -- scripts/lint.sh, checkAdrs, checkClaudeAskRules, spotlessCheck and both architecture suites pass"
  artifacts:
    - path: "scripts/governance/shell-lexer.sh"
      provides: "The shell lexer as a sourced library: lex_command, its helpers, is_shell_name and the lexer patterns"
      contains: "lex_command() {"
    - path: "scripts/governance/test-shell-lexer.sh"
      provides: "The lexer's own shell test, every case in env -i bash"
      contains: "env -i"
    - path: "scripts/governance/ask-governed-merge.sh"
      provides: "The merge policy only: trigger probe, analysis of simple commands, reason"
      contains: "join_capped() {"
    - path: "scripts/governance/ask-governed-edit.sh"
      provides: "The edit hook with its worktree discovery in one function"
      contains: "discover_agent_roots() {"
    - path: "scripts/governance/test-hook-protocol.sh"
      provides: "The load matrix with the two rows of shell-lexer.sh"
      contains: "ask-governed-merge.sh scripts/governance/shell-lexer.sh empty guarded"
    - path: "docs/adr/0015-governance-hooks-for-worktrees-and-merges.md"
      provides: "The owner of the governed hooks, naming the lexer file and its test"
      contains: "test-shell-lexer.sh"
    - path: ".planning/todos/completed/2026-12-20-move-the-shell-lexer-out-of-ask-governed-merge-sh.md"
      provides: "The closed lexer todo"
      contains: "## Outcome"
    - path: ".planning/todos/completed/2026-12-20-wrap-the-worktree-discovery-of-ask-governed-edit-sh-in-a-fun.md"
      provides: "The closed discovery todo"
      contains: "## Outcome"
  key_links:
    - from: "scripts/governance/ask-governed-merge.sh"
      to: "scripts/governance/shell-lexer.sh"
      via: "source \"$SCRIPT_DIR/shell-lexer.sh\" in the load guard, declare -F lex_command is_shell_name"
      pattern: "source \"\\$SCRIPT_DIR/shell-lexer.sh\""
    - from: "scripts/governance/test-hook-protocol.sh"
      to: "scripts/governance/shell-lexer.sh"
      via: "load-matrix rows missing and empty"
      pattern: "shell-lexer.sh (missing|empty) guarded"
    - from: "scripts/governance/test-shell-lexer.sh"
      to: "scripts/governance/shell-lexer.sh"
      via: "source inside env -i bash, then lex_command and is_shell_name"
      pattern: "shell-lexer.sh"
    - from: "scripts/lint/shell-tests-and-isolation.sh"
      to: "scripts/governance/test-shell-lexer.sh"
      via: "git ls-files 'scripts/*/test-*.sh' (the file must be tracked)"
      pattern: "scripts/\\*/test-\\*.sh"
    - from: "scripts/governance/ask-governed-edit.sh"
      to: "scripts/governance/ask-governed-edit.sh"
      via: "discover_agent_roots sets AGENT_ROOTS, read by is_agent_root and below_agent_root"
      pattern: "discover_agent_roots "
---

<objective>
Work plan unit D6: the two governed hooks answer questions 1 and 2 of ADR-0029. The shell lexer leaves
`ask-governed-merge.sh` for its own sourced file `scripts/governance/shell-lexer.sh` with its own shell test, the merge
hook keeps only its merge policy with one `is_shell_name`, one trigger probe (`mentions_merge`, used by the early probe
too) and one `join_capped`, and `ask-governed-edit.sh` runs its worktree discovery in a function `discover_agent_roots`
that returns its result explicitly. Both hooks answer every call exactly as before.

Purpose: the merge hook is a security boundary (AIDEV-08). Its 1402 lines mix a lexer with the policy, and knowledge is
written several times, so a change to one copy can miss another. One owner per piece of knowledge, and a lexer that is
tested on its own, make the next change to either safe.

Output: `shell-lexer.sh` and `test-shell-lexer.sh`; the slimmer merge hook; the edit hook with `discover_agent_roots`;
two load-matrix rows; one fixture line; the dated update of ADR-0015; both todos completed with an Outcome.

Owners of the rules this plan touches (ADR-0029, "A plan names the owner of each rule it touches"):
- ADR-0015 owns the governed hooks: what each checks, the load guard, the confirmation tests. Task 3 records the change.
- ADR-0029 owns the four review questions; every task answers them for its artifacts before its commit.
- `scripts/governance/hook-protocol.sh` (from D5) owns the hook protocol: `hook_fixed_ask` (each hook keeps a byte-equal
  copy above its first `source`), `ask_author`, `no_decision`, `install_fail_closed`. Not changed.
- The Build Rules of `.claude/CLAUDE.md` own shell-test isolation (`env -i` with an explicit allowlist), enforced by
  `scripts/lint/shell-tests-and-isolation.sh`. Not changed; the new test follows them.
- The Module Design conventions of `.claude/CLAUDE.md` own the shell style: bash 3.2, shellcheck-clean without any
  `disable` directive, SPDX line; a sourced library carries `# shellcheck shell=bash` and no shebang or `set` line, as
  `hook-protocol.sh` and `hook-paths.sh` do.
- Discovery needs no edit: `scripts/lint/shell-tests-and-isolation.sh` runs every tracked `scripts/*/test-*.sh`, and the
  shellcheck step of `scripts/lint.sh` checks every tracked `*.sh`, both through `git ls-files`, so both new files must be
  committed (or staged) before `mise x -- scripts/lint.sh` sees them.
- `governance/governed-paths.txt` already covers the new files through `scripts/governance/**`; `.claude/settings.json`
  registers the hook scripts, whose paths do not change (`checkClaudeAskRules`). `docs/tooling.md` lists no hook library.
  The codebase map (`.planning/codebase/CONCERNS.md` quotes the size of the merge hook) belongs to the map refresh
  before Phase 4 and is not edited here.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.claude/skills/verify-before-commit/SKILL.md
@.planning/todos/pending/2026-12-20-move-the-shell-lexer-out-of-ask-governed-merge-sh.md
@.planning/todos/pending/2026-12-20-wrap-the-worktree-discovery-of-ask-governed-edit-sh-in-a-fun.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
@scripts/governance/ask-governed-merge.sh
@scripts/governance/ask-governed-edit.sh
@scripts/governance/hook-protocol.sh
@scripts/governance/hook-paths.sh
@scripts/governance/test-hook-protocol.sh
@scripts/lint/shell-tests-and-isolation.sh

Facts the plan rests on, read at bf529329 (the lane's base; the todos' line numbers predate D4 and D5):
- The lexer is lines 124-599 of `ask-governed-merge.sh`: the comment that documents its outputs, then eleven functions
  (`lex_end_word`, `lex_end_segment`, `lex_open_substitution`, `lex_close_substitution`, `lex_open_dollar_paren`,
  `lex_close_arithmetic`, `lex_quoted`, `lex_heredoc_delimiter`, `lex_redirect`, `lex_heredoc_bodies`, `lex_command`).
  Its patterns are lines 100-105 (`ASSIGNMENT_PATTERN`, which `analyze_words` also uses, `DIGITS_PATTERN`,
  `ARITHMETIC_COMMAND_PATTERN`, `BRACE_EXPANSION_PATTERN`).
- The lexer calls back into the policy once: `lex_heredoc_bodies` calls `mentions_merge` (line 384) to set the
  heredoc-substitution flag that `analyze_command` reads (line 1283). Moving it unchanged would make the library depend
  on its user (ADR-0029 question 3).
- The shell names `bash`, `sh`, `zsh`, `dash`, `ksh` are written three times (lines 338, 1034, 1241). The merge words
  are written in four case patterns (lines 68, 76, 646, 650) with two deletion filters (the `sed | tr` of line 74 and the
  `tr` of line 648). The capped join is written twice (lines 1380-1385 and 1393-1398).
- Shellcheck 0.12 reports a scalar that a file only writes (SC2034); the incompleteness flag is such a scalar once the
  lexer is alone in its file, while appended arrays (`TOKENS+=(...)`) are not reported (probed in a scratch file).
- The edit hook's discovery is top-level code, lines 167-212: the record variables and the global list of agent names
  are shared with two helpers (the record-finishing helper and the agent check) through global scope.
- `test-ask-governed-merge.sh` copies the four libraries next to an "undecided" copy of the hook (lines 498-499); once the
  hook loads `shell-lexer.sh`, that copy needs it too, or the case gets the load-failure ask instead of `exit status 3`.
  The work plan lists "hook tests" among D6's files.
- Baselines at bf529329 under `mise x -- bash`: edit test 64 passed, merge test 170 passed, protocol test 43 passed.
- The session's hooks run from `${CLAUDE_PROJECT_DIR}`, not from this lane worktree, so a broken intermediate hook here
  cannot block the session. This lane worktree is not an agent worktree, so every Edit or Write of
  `scripts/governance/**` asks the author: edit those paths only with the file tools, never with a shell write, and when
  the author declines a prompt, stop and report. A `spotlessCheck` finding in one of them (Spotless runs shfmt on
  `*.sh`) is therefore fixed with the Edit tool after the diff that Spotless prints, never with `spotlessApply`, which
  writes from a shell.
</context>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: The merge hook runs on the lexer of shell-lexer.sh, end to end</name>
  <files>scripts/governance/shell-lexer.sh, scripts/governance/test-shell-lexer.sh, scripts/governance/ask-governed-merge.sh, scripts/governance/test-hook-protocol.sh, scripts/governance/test-ask-governed-merge.sh</files>
  <precondition>The lane holds the scripts of bf529329: `git diff --quiet bf529329 HEAD -- scripts/governance docs/adr/0015-governance-hooks-for-worktrees-and-merges.md` succeeds.</precondition>
  <read_first>
    - scripts/governance/ask-governed-merge.sh (whole file; the lexer section, analyze_command, analyze_words, analyze_embedded, the load guard)
    - scripts/governance/hook-protocol.sh and scripts/governance/hook-paths.sh (the form of a sourced library)
    - scripts/governance/test-hook-protocol.sh (the load matrix, lines 209-307)
    - scripts/governance/test-ask-governed-merge.sh (lines 1-140 for the case style, 484-503 for the fixtures)
    - .claude/CLAUDE.md (Build Rules, Module Design)
  </read_first>
  <behavior>
    test-shell-lexer.sh runs each case in `env -i PATH=<empty directory> <bash> -c` with the merge hook's preamble
    (`set -uo pipefail`, `export LC_ALL=C`, then `source shell-lexer.sh`; no `-e`, because the hook runs without it) and
    compares a dump of every output of one `lex_command` call: its exit status, each word with its simple command, depth,
    dynamic mark and redirect mark, the shell heredoc segments, the nested scripts and the substitution heredoc bodies.
    The dump shows which words share a simple command (for example by renumbering commands in first-seen order), not the
    raw counter values. Cases:
    - Words and quotes: `git 'a b' "c"d e\ f` gives the words git, a b, cd, e f in one command, none dynamic.
    - Command boundaries: `;`, `|`, `&&`, `||`, `&`, a newline and a subshell `( )` each end a simple command; words in
      between share one.
    - Dynamic words: `$NAME`, `${NAME}`, `"$NAME"`, `$(x)`, a backtick substitution, `$'x'`, `{a,b}` and `{1..3}` are
      dynamic; `'{a,b}'`, `"{a,b}"`, the words of a group `{ a; }` and `x{y}` are not.
    - Substitutions: in `echo $(git x) y` the words git and x form their own command at depth 1, and the word that held
      the substitution is dynamic at depth 0; `$(a $(b))` puts b at depth 2.
    - Redirections: in `a 2>&1 >out <in b` the targets are marked as targets, the descriptor 2 is no word, and b is a
      plain argument; `&>file` marks file; the text of a here-string `bash <<<'x y'` is marked as a here-string.
    - Heredocs: a heredoc fed to a shell (`bash <<'EOF'`, also `X=1 /bin/bash <<EOF`) lands in the nested scripts with
      that command's segment among the shell heredoc segments, and the line after its delimiter is lexed again; a body
      with `$(x)` behind an unquoted delimiter of another program (`cat <<EOF`) lands in the substitution bodies, behind a
      quoted delimiter it does not; `<<-` strips leading tabs before the delimiter line is compared.
    - Arithmetic: `echo $((1<<2))`, `((x<<2))` and `if ((x<<2)); then y; fi` register no heredoc and lex completely;
      `$((1 + $(x)))` lexes x as a command.
    - Comments: `a # b c` gives the word a only.
    - Completeness: lex_command fails for an unterminated single quote, double quote, `$(` and backtick, for `$((1)`
      closed by one parenthesis, for a heredoc whose delimiter line never comes and for a heredoc on the last line; it
      succeeds for every other case above.
    - Reset: a second lex_command call in the same shell shows none of the first call's words, bodies or segments.
    - is_shell_name succeeds for bash, sh, zsh, dash and ksh, and fails for fish, bash5, the empty string and /bin/bash.
  </behavior>
  <action>
1. Create `scripts/governance/shell-lexer.sh` with the Write tool, mode 100644, in the form of `hook-protocol.sh`: first
   line `# SPDX-License-Identifier: MIT`, second line `# shellcheck shell=bash`, no shebang and no `set` line, because the
   caller's shell options must stay the caller's. Its header comment states its one purpose in one sentence (split a
   shell command text into the words of its simple commands without running anything, close enough to bash to find the
   simple commands it runs), then the interface moved from the lexer comment of the hook (lines 125-147), updated for the
   two changes of step 3: the outputs `TOKENS`, `TOKEN_SEGMENT`, `TOKEN_DYNAMIC`, `TOKEN_REDIRECT`, `TOKEN_DEPTH`,
   `NESTED_SCRIPTS`, `HEREDOC_SHELL_SEGMENTS` and the new `HEREDOC_SUBSTITUTION_BODIES`; the exit status of
   `lex_command`, which succeeds when the lexing is complete and fails on exactly the conditions that the old flag's
   comment lists; `is_shell_name`; the four patterns; the note that the `lex_*` helpers share the state of `lex_command`
   through bash's dynamic scoping; "Callers export LC_ALL=C first", bash 3.2 as in the siblings; and that it runs no
   program and reads no environment variable. Per ADR-0029 question 3 the file names none of its users and holds no
   merge wording, so its header says nothing about a hook or a merge.
2. Move into it, verbatim with their comments, the four patterns `ASSIGNMENT_PATTERN`, `DIGITS_PATTERN`,
   `ARITHMETIC_COMMAND_PATTERN` and `BRACE_EXPANSION_PATTERN`, and the eleven `lex_*` functions in their order. Add
   `is_shell_name <name>` with a one-line comment: it succeeds for the base names bash, sh, zsh, dash and ksh, the caller
   strips the directory. This is the only place in both files that lists the shell names.
3. Change exactly three functions; leave the other eight byte-equal (the gate below compares them):
   - `lex_redirect`: the case over `$segment_command` that lists the shell names becomes an `if is_shell_name` with the
     same two branches.
   - `lex_heredoc_bodies`: the `elif` keeps its condition (unquoted delimiter, and `$(` or a backtick in the body) but
     drops the call into the hook and appends the body to `HEREDOC_SUBSTITUTION_BODIES` instead of setting the old
     heredoc-substitution flag. The lexer then decides syntax only, and the hook decides whether such a body mentions a
     merge, so the dependency points one way, from the hook to the lexer.
   - `lex_command`: resets `HEREDOC_SUBSTITUTION_BODIES` where it reset the old flag; declares `LEX_INCOMPLETE` as a
     `local` set to 0 instead of resetting a global, so the helpers keep setting it through dynamic scope with unchanged
     bodies (the hook has the same pattern in `local cwd=$2 DEPTH=$3` and `local ARGUMENTS_FROM_STDIN=0`); and ends with
     `return "$LEX_INCOMPLETE"` after its last incompleteness test. Why: alone in its file the flag would be a write-only
     global that shellcheck reports (SC2034), the repository fixes a finding instead of disabling it, and an exit status
     makes completeness an explicit result.
4. Edit `scripts/governance/ask-governed-merge.sh` with the Edit tool: remove the lexer section and the four patterns
   (keep `GIT_REPOSITORY_VARIABLE_PATTERN`, the limits and `MAX_DEPTH`); add `! source "$SCRIPT_DIR/shell-lexer.sh"` to the
   chain of the load guard after `hook-paths.sh` and `lex_command is_shell_name` to its `declare -F` list, so a missing or
   empty lexer gives the fixed ask like every other library (ADR-0015, Protocol). In `analyze_command`, the incompleteness
   test becomes `if ! lex_command "$1" && mentions_merge "$1"; then` with the problem text unchanged, and the heredoc test
   becomes: when `HEREDOC_SUBSTITUTION_BODIES` is not empty and `mentions_merge` on its bodies succeeds, add the unchanged
   problem "a heredoc expands a command substitution that mentions a merge"; expand a possibly empty array with the
   `${X[@]+"${X[@]}"}` form of the file (bash 3.2 with `set -u`). In `analyze_words` the shell-name branch of the program
   case moves into the default branch as `if is_shell_name "${WORDS[index]##*/}"; then analyze_shell ...; else
   analyze_embedded ...; fi` (no other pattern of that case names a shell, so the order does not matter); in
   `analyze_embedded` the shell-name branch becomes the same `is_shell_name` test. Reword the comments that pointed at the
   moved section. Leave the early probe and the reason for Task 2.
5. Edit `scripts/governance/test-ask-governed-merge.sh` in one place only: the `cp` list of the undecided copy (lines
   498-499) gains `"$SCRIPT_DIR/shell-lexer.sh"` on its second line, because that copy loads every library of the hook.
   No case changes its name, input or expectation.
6. Edit `scripts/governance/test-hook-protocol.sh`: after the two `hook-paths.sh` rows of `ask-governed-merge.sh` in the
   load matrix, add `ask-governed-merge.sh scripts/governance/shell-lexer.sh missing guarded` and the same row with
   `empty`. The empty row proves that the `declare -F` check covers the lexer.
7. Create `scripts/governance/test-shell-lexer.sh` with the Write tool, mode 100755 (`chmod +x`), in the style of
   `test-hook-protocol.sh`: shebang, SPDX line, a header comment that says what it tests and that every case starts
   through `env -i` with an explicit allowlist (the Build Rules of `.claude/CLAUDE.md`), `set -euo pipefail` for the test
   itself, a temporary directory removed by an EXIT trap, `ok   -` and `FAIL -` lines, a closing `N passed, M failed`
   line and a failing exit status when any case fails. Each case runs `env -i PATH="<empty directory>" "$BASH_BIN" -c`
   with the preamble of the behavior block; the allowlist is PATH alone (the lexer runs no program, so the empty
   directory also proves that), and `LC_ALL=C` is exported inside the script as the hook does, not passed through the
   environment. Pass the lexer path and the text as positional arguments, never spliced into the script text. Write the
   cases of the behavior block; derive each expectation from the documented contract, and when the moved lexer disagrees,
   stop and report instead of changing the lexer.
8. Answer the four questions of ADR-0029 for `shell-lexer.sh`, the merge hook and the new test before the commit, run the
   verify block, then commit the five files in one commit, each git command on its own:
   `refactor(governance): move the shell lexer of the merge hook into shell-lexer.sh (quick task 261224-uyu)`.
  </action>
  <!-- planner-discipline-allow: merge -->
  <verify>
    <automated>mise x -- bash scripts/governance/test-shell-lexer.sh && mise x -- bash scripts/governance/test-ask-governed-merge.sh && mise x -- bash scripts/governance/test-hook-protocol.sh && mise x -- shellcheck scripts/governance/shell-lexer.sh scripts/governance/test-shell-lexer.sh scripts/governance/ask-governed-merge.sh scripts/governance/test-hook-protocol.sh scripts/governance/test-ask-governed-merge.sh</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
    <automated>B=$(mktemp) && git show bf529329:scripts/governance/ask-governed-merge.sh >"$B" && C=$(for f in lex_end_word lex_end_segment lex_open_substitution lex_close_substitution lex_open_dollar_paren lex_close_arithmetic lex_quoted lex_heredoc_delimiter; do diff <(awk -v f="$f" 'index($0, f "() {") == 1 {p = 1} p {print} p && $0 == "}" {p = 0}' "$B") <(awk -v f="$f" 'index($0, f "() {") == 1 {p = 1} p {print} p && $0 == "}" {p = 0}' scripts/governance/shell-lexer.sh 2>/dev/null) >/dev/null || echo "changed: $f"; done) && rm -f "$B" && test -z "$C"  # [HEAD=8 EXPECT==0 @bf529329]</automated>
    <automated>test "$(grep -c -E '^lex_[a-z_]+\(\) \{' scripts/governance/ask-governed-merge.sh)" = 0  # [HEAD=11 EXPECT==0 @bf529329]</automated>
    <automated>M=0; for f in lex_end_word lex_end_segment lex_open_substitution lex_close_substitution lex_open_dollar_paren lex_close_arithmetic lex_quoted lex_heredoc_delimiter lex_redirect lex_heredoc_bodies lex_command is_shell_name; do grep -q "^$f() {" scripts/governance/shell-lexer.sh 2>/dev/null || M=$((M + 1)); done; test "$M" = 0  # [HEAD=12 EXPECT==0 @bf529329]</automated>
    <automated>test -f scripts/governance/shell-lexer.sh && test "$(grep -c -i 'merge' scripts/governance/shell-lexer.sh)" = 0  # [HEAD=absent EXPECT==0 @bf529329]</automated>
    <automated>test "$(grep -v '^ *#' scripts/governance/ask-governed-merge.sh | grep -c -F 'sh | zsh')" = 0  # [HEAD=3 EXPECT==0 @bf529329]</automated>
    <automated>test -f scripts/governance/shell-lexer.sh && test "$(awk '/^is_shell_name\(\) \{/,/^}/ {next} {print}' scripts/governance/shell-lexer.sh | grep -v '^ *#' | grep -c -F 'sh | zsh')" = 0  # [HEAD=absent EXPECT==0 @bf529329]</automated>
    <automated>N=$(git diff --numstat bf529329 -- scripts/governance/test-ask-governed-merge.sh) && test "$(printf '%s\n' "$N" | cut -f1)" = 1 && test "$(printf '%s\n' "$N" | cut -f2)" = 1  # [HEAD=0 EXPECT==1 @bf529329]</automated>
  </verify>
  <done>The merge hook loads the lexer from `shell-lexer.sh` in its guard; `shell-lexer.sh` holds the eleven `lex_*`
  functions, `is_shell_name` and the four patterns, no merge wording and no call into a hook; the eight unchanged helpers
  are byte-equal to bf529329 and the diffs of `lex_redirect`, `lex_heredoc_bodies` and `lex_command` are only the three
  changes of step 3 (paste them into the SUMMARY); test-shell-lexer.sh passes every case with 0 failed;
  test-ask-governed-merge.sh passes 170 of 170 with one changed fixture line; test-hook-protocol.sh passes 45 of 45;
  the SUMMARY names that `cp` line and the two load-matrix rows, each with its reason, as the only changes to the
  existing hook tests; shellcheck reports nothing and spotlessCheck passes; one commit.</done>
</task>

<task type="auto">
  <name>Task 2: One trigger probe and one capped join in the merge hook</name>
  <files>scripts/governance/ask-governed-merge.sh</files>
  <read_first>
    - scripts/governance/ask-governed-merge.sh (lines 1-125 of the base: the header, the early probe; mentions_merge; the main section with unique_messages and the reason)
    - scripts/governance/test-ask-governed-merge.sh (the probe cases: lines 228-240, 426-474)
  </read_first>
  <action>
1. Trigger probe. Above `INPUT=$(cat)` (after `EARLY_FAILURE`), define `holds_merge_word <text>`, which succeeds when the
   text holds `merge` or `cleanup-wave` as written; it is the only case pattern in the file that names the two words.
   Move `mentions_merge` there with its comment and write it on top of `holds_merge_word`: each text is tested as written,
   and, when it holds a quote, backslash, `$` or newline, again after its one `tr` filter, which stays the only deletion
   filter in the file; a failing `tr` still counts as a mention. Both are defined before the probe because the probe uses
   them and needs no shared file.
2. Early probe. Rewrite the probe on the raw JSON input as three branches of one `case`: input that holds a `\u` escape
   takes the full check; input that holds a single quote, a backslash or `$` runs the one `sed` that drops the JSON form
   of a line continuation and then leaves (`exit 0`) unless `mentions_merge` finds a word in its output, and a failing
   `sed` takes the full check; any other input leaves unless `holds_merge_word "$INPUT"` succeeds, without starting any
   program. Rewrite the probe's comment to give the reasons: in JSON text every double quote and newline of the command
   carries a backslash, so input without a single quote, backslash or `$` has no shell quoting and the words decide as
   written, which keeps the commonest Bash calls free of any extra process; a line continuation reads `\\\n` in the input,
   whose `n` the `tr` of `mentions_merge` would keep, hence the `sed` first; and the probe can only add full checks, never
   remove one, because deleting characters only joins text, the words hold none of the deleted characters, and the `sed`
   cannot cut into a word (a deleted run starts with a backslash, which no word holds and which no word's letter
   follows). Keep the note on linear time (no pattern substitution on the input, bash 3.2). The text of the header
   comment and of ADR-0015 about the probe stays true and stays as it is.
3. Capped join. Add `join_capped <limit> <separator> <item>...` in the main section, next to `unique_messages`, with a
   comment: it sets `JOINED` to the first `<limit>` items joined by the separator, followed by the separator, `and N more`
   when N items are left (its callers pass at least one item). Replace both loops: the governed files go through
   `unique_messages` and `join_capped "$MAX_LISTED" ', '`, the problems through `unique_messages` and
   `join_capped "$MAX_PROBLEMS" '; '`; both reasons stay byte-identical (`..., and 5 more` and `...; and N more`).
4. Answer the four questions of ADR-0029 for the merge hook, run the verify block, then commit the file:
   `refactor(governance): give the merge words and the capped reason list one owner each (quick task 261224-uyu)`.
  </action>
  <verify>
    <automated>mise x -- bash scripts/governance/test-ask-governed-merge.sh && mise x -- bash scripts/governance/test-hook-protocol.sh && mise x -- shellcheck scripts/governance/ask-governed-merge.sh</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
    <automated>test "$(awk '/^holds_merge_word\(\) \{/,/^}/ {next} {print}' scripts/governance/ask-governed-merge.sh | grep -v '^ *#' | grep -c -F '*cleanup-wave*')" = 0  # [HEAD=4 EXPECT==0 @bf529329]</automated>
    <automated>test "$(awk '/^holds_merge_word\(\) \{/,/^}/' scripts/governance/ask-governed-merge.sh | grep -c -F '*cleanup-wave*')" -ge 1  # [HEAD=0 EXPECT>=1 @bf529329]</automated>
    <automated>test "$(awk '/^mentions_merge\(\) \{/,/^}/ {next} {print}' scripts/governance/ask-governed-merge.sh | grep -v '^ *#' | grep -c -F "tr -d '")" = 0  # [HEAD=1 EXPECT==0 @bf529329]</automated>
    <automated>test "$(awk '/^join_capped\(\) \{/,/^}/ {next} {print}' scripts/governance/ask-governed-merge.sh | grep -v '^ *#' | grep -c -F ' more"')" = 0  # [HEAD=2 EXPECT==0 @bf529329]</automated>
    <automated>test "$(grep -c '^join_capped() {' scripts/governance/ask-governed-merge.sh)" -ge 1  # [HEAD=0 EXPECT>=1 @bf529329]</automated>
    <automated>T=$(mktemp -d) && ln -s "$(command -v cat)" "$T/cat" && OUT=$(env -i PATH="$T" /bin/bash scripts/governance/ask-governed-merge.sh <<<'{"tool_input":{"command":"ls -la"},"cwd":"/"}'); RC=$?; rm -rf "$T"; test "$RC" = 0 && test -z "$OUT"  # [HEAD=absent EXPECT==absent @bf529329 GUARD MUTATION: a tr or sed started on the branch of the early probe for input without shell quoting]</automated>
  </verify>
  <done>`holds_merge_word` is the only pattern of the two words and `mentions_merge` the only deletion filter, and the early
  probe uses both; `join_capped` builds both capped lists; test-ask-governed-merge.sh passes 170 of 170, including the
  probe cases (quotes, backslashes, double quotes and a line continuation inside the word, the split cleanup-wave words,
  the `\u` escape and the 150 KB command under 10 s); test-hook-protocol.sh passes 45 of 45; the run with only `cat` on PATH is silent (a `tr` started
  there would fail, count as a mention and end in an ask, so silence proves that a plain command starts no program, as at
  bf529329); shellcheck reports nothing and spotlessCheck passes; one commit.</done>
</task>

<task type="auto">
  <name>Task 3: discover_agent_roots in the edit hook, ADR-0015 and the closed todos</name>
  <files>scripts/governance/ask-governed-edit.sh, docs/adr/0015-governance-hooks-for-worktrees-and-merges.md, .planning/todos/completed/2026-12-20-move-the-shell-lexer-out-of-ask-governed-merge-sh.md, .planning/todos/completed/2026-12-20-wrap-the-worktree-discovery-of-ask-governed-edit-sh-in-a-fun.md</files>
  <read_first>
    - scripts/governance/ask-governed-edit.sh (whole file)
    - scripts/governance/hook-paths.sh (the convention "store their result in the variable the caller names", `__` locals, `printf -v`)
    - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md (front matter, the merge hook bullet, Confirmation, More Information with the update of 2026-12-23)
    - .planning/todos/completed/2026-12-20-split-hook-common-sh-into-a-hook-protocol-and-the-governed-p.md (the form of an Outcome)
    - .claude/skills/writing-for-readers/SKILL.md (before the ADR text and the Outcomes)
  </read_first>
  <action>
1. Edit `scripts/governance/ask-governed-edit.sh` with the Edit tool. The top level keeps building `ROOTS` from the
   session root and the main root and fixing `BASES`, and then calls `discover_agent_roots "$WORKTREE_LIST"` once, in place
   of the parsing loop and the agent-root loop. `discover_agent_roots <worktree list>` takes the output of
   `git worktree list --porcelain -z` with every NUL turned into \001; its comment states that it adds every listed
   worktree to `ROOTS` through `add_root`, in list order, and sets `AGENT_ROOTS` to `<base>/.claude/worktrees/<name>` for
   every agent worktree `<name>` and every base of `BASES` that is not itself a base, the name taken from the todo and the
   work plan. Everything it works with is local: the rest of the list, the field, the current record (path, branch,
   usable mark) and the list of agent names. The record-finishing step is written once inside the function: a record
   ends at the next `worktree` field, at an empty field and at the end of the list, and text after the last \001 is
   ignored as now; the old record-finishing helper and the global list of agent names are gone, and no helper reads a
   local of `discover_agent_roots`.
2. Replace the agent check by `agent_worktree_name <variable> <path> <branch>`: it stores the name `agent-<id>` in the
   variable the caller names and succeeds when the worktree is an agent worktree, and fails otherwise, with its locals
   prefixed `__` and the result written with `printf -v`, as `hook-paths.sh` does. Its conditions stay exactly the ones of
   the old check (the name rule, the branch rule, not a base, the lexical and the physical path both at
   `<base>/.claude/worktrees/<name>`); it reads `BASES`, which the top level fixes before the call, as `match_governed`
   reads `GLOBS`. The order of `ROOTS` and of `AGENT_ROOTS` stays as before, because the reason names the first root that
   matches.
3. Edit ADR-0015 with the Edit tool, keeping every decision: set the front matter `date` to "2026-12-24"; in the bullet of
   `scripts/governance/ask-governed-merge.sh` name the file of the lexer, `shell-lexer.sh`, where the bullet says "a small
   lexer"; in Confirmation add a bullet for `scripts/governance/test-shell-lexer.sh`, which runs the lexer alone on words
   and quotes, command boundaries, expansions, substitutions, redirections, here-strings, heredocs, arithmetic and
   incomplete text, plus the shell names; and in More Information add, after the update of 2026-12-23, an "Update of
   2026-12-24 (quick task 261224-uyu): no decision changed." entry that says the lexer moved into `shell-lexer.sh` with its
   own test, the merge hook keeps one owner for the shell names, the merge words and the capped list of a reason, and
   the edit hook finds the agent worktrees in one function, with a link to ADR-0029 (questions 1 and 2).
4. Move each todo with one `git mv` from `.planning/todos/pending/` to `.planning/todos/completed/` (the executor does it,
   as in D5) and append `## Outcome` with the Edit tool in the form of the completed D5 todo: "Done in quick task
   261224-uyu (2026-12-24) on the branch `gsd/phase-4-d6-governed-hooks`.", then bullets with the final facts (the new
   file and what it holds, the three changed lexer functions and why, the single owners, the fixture line and the two
   load rows, the case counts of every hook test and of the new test; for the discovery todo the function, its helper
   and the unchanged 64 cases). Leave `.planning/STATE.md` alone; the orchestrator's docs commit records the task.
5. Answer the four questions of ADR-0029 for the edit hook and the ADR text, run the verify block (commit or stage the
   new files first, because the lint steps read `git ls-files`), then commit:
   `refactor(governance): run the worktree discovery of the edit hook in one function (quick task 261224-uyu)`.
  </action>
  <verify>
    <automated>mise x -- bash scripts/governance/test-ask-governed-edit.sh && git diff --quiet bf529329 -- scripts/governance/test-ask-governed-edit.sh && mise x -- shellcheck scripts/governance/ask-governed-edit.sh  # [HEAD: 64 passed, test unchanged; EXPECT the same @bf529329]</automated>
    <automated>test "$(grep -c '^discover_agent_roots() {' scripts/governance/ask-governed-edit.sh)" -ge 1  # [HEAD=0 EXPECT>=1 @bf529329]</automated>
    <automated>test "$(grep -c -E '^discover_agent_roots ' scripts/governance/ask-governed-edit.sh)" -ge 1  # [HEAD=0 EXPECT>=1 @bf529329]</automated>
    <automated>test "$(grep -c '^agent_worktree_name() {' scripts/governance/ask-governed-edit.sh)" -ge 1  # [HEAD=0 EXPECT>=1 @bf529329]</automated>
    <automated>test "$(grep -c -E '^(record_|rest=)' scripts/governance/ask-governed-edit.sh)" = 0  # [HEAD=4 EXPECT==0 @bf529329]</automated>
    <automated>test "$(grep -c 'finish_worktree_record' scripts/governance/ask-governed-edit.sh)" = 0  # [HEAD=5 EXPECT==0 @bf529329]</automated>
    <automated>test "$(grep -c 'AGENT_NAMES' scripts/governance/ask-governed-edit.sh)" = 0  # [HEAD=4 EXPECT==0 @bf529329]</automated>
    <automated>M=0; for t in move-the-shell-lexer-out-of-ask-governed-merge-sh wrap-the-worktree-discovery-of-ask-governed-edit-sh-in-a-fun; do { test ! -e ".planning/todos/pending/2026-12-20-$t.md" && grep -q '^## Outcome' ".planning/todos/completed/2026-12-20-$t.md"; } 2>/dev/null || M=$((M + 1)); done; test "$M" = 0  # [HEAD=2 EXPECT==0 @bf529329]</automated>
    <automated>test "$(grep -c 'test-shell-lexer.sh' docs/adr/0015-governance-hooks-for-worktrees-and-merges.md)" -ge 1  # [HEAD=0 EXPECT>=1 @bf529329]</automated>
    <automated>test "$(grep -c '261224-uyu' docs/adr/0015-governance-hooks-for-worktrees-and-merges.md)" -ge 1  # [HEAD=0 EXPECT>=1 @bf529329]</automated>
    <automated>mise x -- ./gradlew checkAdrs checkClaudeAskRules spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>`discover_agent_roots` is the one place of the discovery, with local state and an explicit result;
  test-ask-governed-edit.sh, byte-unchanged, passes 64 of 64; ADR-0015 names `shell-lexer.sh` and
  `test-shell-lexer.sh` with the dated update; both todos are completed with an Outcome; the Gradle tasks and every step
  of `mise x -- scripts/lint.sh` pass, `shellcheck` and `shell-tests-and-isolation` included, the latter with no
  inherited-environment line; one commit. The SUMMARY lists every verification command with its result and commit, as
  verify-before-commit section 7 says. Qodana does not apply: no Kotlin or Gradle file changes.</done>
</task>

</tasks>

<threat_model>
Security enforcement is on (ASVS level 1, block on high). The two hooks are the author's confirmation point for governed
paths (AIDEV-08): a change that lets a merge or an edit of a governed path pass without an ask is the failure that
matters.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| agent Bash command → merge hook | The command text is untrusted: an agent, or text injected into its context, controls quoting, heredocs and expansions |
| agent file path → edit hook | The path of an Edit or Write is untrusted, including `..`, symbolic links and case spellings |
| git worktree list → edit hook | An agent can create worktrees and branches, so the list can imitate an agent worktree |
| hook libraries → hooks | Loaded from the hook's own directory in `${CLAUDE_PROJECT_DIR}`, under the governed `scripts/governance/**` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261224-uyu-01 | Elevation of privilege | `lex_command` and its helpers moved into `shell-lexer.sh` | high | mitigate | The eight unchanged helpers are byte-equal to bf529329 (Task 1 gate); the diffs of the three changed functions are only the shell-name test, the recorded heredoc bodies and the completeness status, pasted into the SUMMARY for review; the 170 merge cases, with every quoting, heredoc, arithmetic and substitution case, pass unchanged; test-shell-lexer.sh pins the lexer's output on those shapes. |
| T-261224-uyu-02 | Elevation of privilege | Early probe of `ask-governed-merge.sh` | high | mitigate | The probe keeps the `\u` full check and the JSON line-continuation `sed`; `mentions_merge` on the `sed` output can only add full checks (deletion only joins text, the words hold no deleted character, the `sed` cannot cut into a word); a failing `sed` or `tr` takes the full check; the probe cases (split words, line continuation, cleanup-wave, `\u`, 150 KB) pass unchanged. |
| T-261224-uyu-03 | Tampering | Loading of `shell-lexer.sh` | high | mitigate | The load guard sources it and checks `lex_command` and `is_shell_name` with `declare -F`, so a missing, empty or truncated file gives the fixed ask; the two new load-matrix rows prove it; the file lies under the governed `scripts/governance/**`, so changing it needs the author's ask and the `governance-approved` label. |
| T-261224-uyu-04 | Elevation of privilege | `discover_agent_roots` and `agent_worktree_name` of the edit hook | high | mitigate | The conditions of the agent-worktree rule move unchanged, the order of `ROOTS` and `AGENT_ROOTS` is kept, and test-ask-governed-edit.sh, byte-unchanged, passes 64 of 64, including every attempt to pass as an agent worktree (unregistered directory, other branch, detached HEAD, outside `.claude/worktrees/`, `..`, links, case spelling). |
| T-261224-uyu-05 | Denial of service | Cost of the early probe on every Bash call | medium | mitigate | Only linear operations, no pattern substitution on the input; a plain command still leaves without starting a program (cat-only gate of Task 2); the 150 KB case stays under 10 s. A timeout would block the call, since the hooks register with `onFailure: block`. |
| T-261224-uyu-06 | Information disclosure | Reason text of the merge hook | low | accept | The reasons are byte-identical to before; they show refs and paths of the session's own repository to the author only. |
| T-261224-uyu-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package, so the package-legitimacy gate has nothing to check. |
</threat_model>

<verification>
- Task 1, 2 and 3 verify blocks pass, in order, on the committed content of each task.
- Final state: `mise x -- bash scripts/governance/test-shell-lexer.sh` (all passed, 0 failed),
  `test-ask-governed-merge.sh` 170 of 170, `test-ask-governed-edit.sh` 64 of 64, `test-hook-protocol.sh` 45 of 45.
- `mise x -- scripts/lint.sh` passes every step after the last commit, and the Gradle tasks of Task 3 pass.
- Planner contributions recorded: security fired (this threat model); the API coverage checkpoint, the assumption-delta
  checkpoint and the schema push gate do not apply (no external API, no singular-to-plural, optional or chosen
  transition, no schema file).
</verification>

<success_criteria>
- `ask-governed-merge.sh` holds only its merge policy and loads the lexer from `shell-lexer.sh`, which holds the lexer
  and no merge policy (ADR-0029 questions 1 and 3).
- The shell names, the merge words with their deletion filter, and the capped join each have one owner (question 2).
- The edit hook's discovery is one named function with local state and an explicit result (question 1).
- Every existing case of both hook tests keeps its name, input and result; the lexer has its own passing test that the
  CI Lint job runs under `env -i`.
- ADR-0015 records the change, both todos are completed with an Outcome, and the branch needs the author's
  `governance-approved` label before it merges (the orchestrator's step).
</success_criteria>

<output>
Create `.planning/quick/261224-uyu-move-the-shell-lexer-out-of-ask-governed/261224-uyu-SUMMARY.md` when done
</output>
