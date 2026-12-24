#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Claude Code PreToolUse hook for Edit, Write, MultiEdit and NotebookEdit (ADR-0015, AIDEV-08).
#
# The project ask rules `Edit(/<entry>)` anchor at the directory the session started in, so they never match a file in
# another worktree of the repository, such as the worktree under .claude/worktrees/<name>/ of a subagent dispatched
# with `isolation: worktree`. This hook asks the author before an edit whose file, taken relative to the main checkout
# or to any worktree that is not an agent worktree, is a governed path. Without a governed match it prints nothing and
# leaves the call to the normal permission flow; it never allows a call.
#
# Inside an agent worktree the hook stays silent: the change reaches the main checkout only through the merge that
# ask-governed-merge.sh asks about, and the session's settings, hooks and governed list come from CLAUDE_PROJECT_DIR,
# not from the worktree (ADR-0015, author decision of 2026-11-24). An agent worktree is a worktree that
# `git worktree list` of the session's repository reports and that
#   - is on a branch, not detached, bare or prunable;
#   - sits at <session root or main worktree root>/.claude/worktrees/agent-<id>, as written and with its symbolic links
#     resolved, <id> made of A-Z, a-z, 0-9, dot, underscore and hyphen, compared byte for byte;
#   - is on the branch agent-<id> or worktree-agent-<id>;
#   - is neither the session root nor the main worktree root.
# The exemption covers only a match relative to such a worktree and only for a path that starts with its root byte for
# byte. Every other match still asks, for the path as written and as resolved, so a `..` path, a symbolic link into
# the main checkout and a different case spelling all ask. These keep asking too: the main checkout, a session
# started inside an agent worktree, EnterWorktree worktrees (`worktree-<name>`, renamed to `gsd/phase-*`), worktrees
# outside .claude/worktrees/, Workflow-tool worktrees (`worktree-wf_*`) and unregistered directories.
# No environment variable and no tool-input field beyond the file path and cwd takes part in that decision.
#
# Input: the PreToolUse JSON on standard input, with the absolute path in tool_input.file_path (tool_input.notebook_path
# for NotebookEdit) and cwd. The governed list is ${CLAUDE_PROJECT_DIR}/governance/governed-paths.txt, the copy in the
# tree the session started in, which is where the project settings and their ask rules come from; without
# CLAUDE_PROJECT_DIR the hook uses the repository that contains it.
#
# The roots a path is taken relative to:
#   - the session root and the main worktree root;
#   - every worktree that `git worktree list` reports;
#   - <session root or main worktree root>/.claude/worktrees/<name>/, registered as a worktree or not.
# The path is checked twice: as written with `.` and `..` applied, and with the symbolic links of its longest existing
# prefix and of its final component resolved. The comparison ignores ASCII case, as the default macOS file system does;
# a reason shows the path and its root as written.
# Any problem, such as missing jq, unreadable input, an unusable governed list or a failing git, is answered with "ask".
set -uo pipefail
export LC_ALL=C
unset CDPATH

# The two parameters of the protocol of hook-protocol.sh: how every reason of this hook starts and what a fixed reason
# asks to confirm.
readonly HOOK_REASON_PREFIX='Governance hook: '
readonly HOOK_CONFIRMATION='Confirm that this call changes no governed path (governance/governed-paths.txt).'

# The copy of hook_fixed_ask of hook-protocol.sh that test-hook-protocol.sh keeps equal.
hook_fixed_ask() {
  printf '{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"ask",'
  printf '"permissionDecisionReason":"%s%s, so it asks. %s"}}\n' "$HOOK_REASON_PREFIX" "$1" "$HOOK_CONFIRMATION"
  exit 0
}

SCRIPT_DIR=$(cd -P -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P) || SCRIPT_DIR=''
# The check of the functions catches a file that loads but defines nothing, which would leave the hook silent.
# shellcheck source=/dev/null
if [[ -z $SCRIPT_DIR ]] || ! source "$SCRIPT_DIR/hook-protocol.sh" || ! source "$SCRIPT_DIR/governed-paths.sh" ||
  ! source "$SCRIPT_DIR/governed-hook.sh" || ! source "$SCRIPT_DIR/hook-paths.sh" ||
  ! source "$SCRIPT_DIR/../lib/main-checkout.sh" ||
  ! declare -F install_fail_closed ask_author no_decision read_hook_input input_file_path governed_globs glob_match \
    load_governed_globs match_governed fold_case lexical_path physical_path main_checkout_root >/dev/null; then
  hook_fixed_ask 'the hook could not load its shared scripts'
fi
install_fail_closed

# Where Claude Code creates the worktrees of subagents and of `claude --worktree`, below a root.
readonly CLAUDE_WORKTREES=/.claude/worktrees/

# add_root <path>: adds the path to ROOTS as written and resolved; an empty path adds nothing.
add_root() {
  local resolved
  [[ -n $1 ]] || return 0
  lexical_path resolved "$1"
  ROOTS+=("$resolved")
  if physical_path resolved "$1"; then
    ROOTS+=("$resolved")
  fi
}

# match_relative <relative path> <root as written in the path>: asks the author when the relative path is governed.
match_relative() {
  local entry=''
  if match_governed entry "$1"; then
    ask_author "$1 in $2 is a governed path (entry \`$entry\` of governance/governed-paths.txt). \
Edits to governed paths need the author's confirmation (AIDEV-08)."
  fi
}

# agent_worktree_name <variable> <path> <branch>: stores the name agent-<id> of a worktree, which git reports on a
# branch, in the variable the caller names and succeeds when it is an agent worktree: its path as written and resolved
# ends in agent-<id> and equals <base>/.claude/worktrees/agent-<id> for a base in BASES, it is not itself a base, and
# the branch is agent-<id> or worktree-agent-<id>. Anything else, such as a link in place of the directory, fails. Its
# locals start with `__`, so they never shadow that variable through bash's dynamic scoping.
agent_worktree_name() {
  local __lexical __physical __name __base __lexical_ok=0 __physical_ok=0
  lexical_path __lexical "$2"
  physical_path __physical "$2" || return 1
  __name=${__lexical##*/}
  [[ $__name == "${__physical##*/}" && $__name == agent-* && ${#__name} -gt 6 ]] || return 1
  [[ $__name != *[!A-Za-z0-9._-]* ]] || return 1
  [[ $3 == "$__name" || $3 == "worktree-$__name" ]] || return 1
  for __base in "${BASES[@]}"; do
    if [[ $__lexical == "$__base" || $__physical == "$__base" ]]; then
      return 1
    fi
    if [[ $__lexical == "$__base$CLAUDE_WORKTREES$__name" ]]; then
      __lexical_ok=1
    fi
    if [[ $__physical == "$__base$CLAUDE_WORKTREES$__name" ]]; then
      __physical_ok=1
    fi
  done
  [[ $__lexical_ok -eq 1 && $__physical_ok -eq 1 ]] || return 1
  printf -v "$1" '%s' "$__name"
}

# discover_agent_roots <worktree list>: reads the output of `git worktree list --porcelain -z` with every NUL turned
# into \001. It adds every listed worktree to ROOTS through add_root, in list order, and sets AGENT_ROOTS to
# <base>/.claude/worktrees/<name> for every agent worktree <name> and every base of BASES that is not itself a base.
discover_agent_roots() {
  local rest=$1 field last=0 path='' branch='' usable=0 name base other agent_root skip
  local -a names=()
  # Each record of the list starts with its `worktree <path>` field and ends with an empty field. The branch name and
  # the marks that make a record unusable for the agent worktree rule are read from the fields in between.
  while [[ $last -eq 0 ]]; do
    if [[ $rest == *$'\001'* ]]; then
      field=${rest%%$'\001'*}
      rest=${rest#*$'\001'}
    else
      # The end of the list ends the last record as an empty field does; text after the last \001 is ignored.
      field=''
      last=1
    fi
    case $field in
    'worktree '* | '')
      if [[ -n $path && $usable -eq 1 && -n $branch ]] && agent_worktree_name name "$path" "$branch"; then
        names+=("$name")
      fi
      path=''
      branch=''
      usable=0
      if [[ -n $field ]]; then
        path=${field#worktree }
        usable=1
        add_root "$path"
      fi
      ;;
    'branch refs/heads/'*) branch=${field#branch refs/heads/} ;;
    detached | bare | prunable | 'prunable '*) usable=0 ;;
    esac
  done
  # The roots of the agent worktrees, below every spelling of the session root and the main worktree root, except a root
  # that is itself one of those.
  AGENT_ROOTS=()
  for name in ${names[@]+"${names[@]}"}; do
    for base in "${BASES[@]}"; do
      agent_root=$base$CLAUDE_WORKTREES$name
      skip=0
      for other in "${BASES[@]}"; do
        if [[ $other == "$agent_root" ]]; then
          skip=1
        fi
      done
      if [[ $skip -eq 0 ]]; then
        AGENT_ROOTS+=("$agent_root")
      fi
    done
  done
}

# is_agent_root <root> <absolute path>: succeeds when the root is the root of an agent worktree and the path starts
# with it followed by a slash, both compared byte for byte, so a different case spelling never qualifies.
is_agent_root() {
  local agent_root
  for agent_root in ${AGENT_ROOTS[@]+"${AGENT_ROOTS[@]}"}; do
    if [[ $1 == "$agent_root" && $2 == "$agent_root"/* ]]; then
      return 0
    fi
  done
  return 1
}

# below_agent_root <root> <absolute path>: succeeds when the root contains the root of an agent worktree (the main or
# session root holds .claude/worktrees/agent-<id>) and the path starts with that agent root followed by a slash, both
# compared byte for byte. A match relative to such a root, such as `**/.editorconfig` against
# .claude/worktrees/agent-<id>/docs/.editorconfig, only restates the match relative to the agent root, which is exempt.
below_agent_root() {
  local agent_root
  for agent_root in ${AGENT_ROOTS[@]+"${AGENT_ROOTS[@]}"}; do
    if [[ $agent_root == "$1"/* && $2 == "$agent_root"/* ]]; then
      return 0
    fi
  done
  return 1
}

command -v jq >/dev/null 2>&1 || ask_author "jq is not on PATH, so the hook cannot read the call."
read_hook_input
input_file_path FILE_PATH '.tool_input.file_path // .tool_input.notebook_path'

load_governed_globs "$SCRIPT_DIR"

MAIN_ROOT=$(main_checkout_root "$SESSION_ROOT" 2>&1) ||
  ask_author "git cannot read the repository at $SESSION_ROOT: $MAIN_ROOT"
# `-z` ends every field with a NUL, which the command substitution would drop, so it becomes \001 first.
WORKTREE_LIST=$(git -C "$SESSION_ROOT" worktree list --porcelain -z 2>&1 | tr '\0' '\001') ||
  ask_author "git cannot list the worktrees of $SESSION_ROOT: $WORKTREE_LIST"

ROOTS=()
add_root "$SESSION_ROOT"
add_root "$MAIN_ROOT"
# The roots that hold the .claude/worktrees/ directory of Claude Code, before the worktrees are added.
BASES=("${ROOTS[@]}")
discover_agent_roots "$WORKTREE_LIST"

CANDIDATES=()
lexical_path candidate "$FILE_PATH"
CANDIDATES+=("$candidate")
if physical_path candidate "$FILE_PATH"; then
  CANDIDATES+=("$candidate")
else
  ask_author "the symbolic links of $FILE_PATH cannot be resolved."
fi

# check_candidate <absolute path>: asks the author when the path, taken relative to a root, is governed, except for a
# path below the root of an agent worktree: the match relative to the agent root and the match relative to any root that
# contains it are both exempt, byte for byte. The prefix test compares folded case; the relative path and the root that
# the reason names both keep the spelling of the candidate, so the reason is the same whichever root matches first and
# on every file system.
check_candidate() {
  local candidate=$1 folded_candidate='' folded='' root base relative
  fold_case folded_candidate "$candidate"
  for root in "${ROOTS[@]}"; do
    fold_case folded "$root"
    if [[ $folded != / && $folded_candidate == "$folded"/* ]] && ! is_agent_root "$root" "$candidate" &&
      ! below_agent_root "$root" "$candidate"; then
      match_relative "${candidate:${#root}+1}" "${candidate:0:${#root}}"
    fi
  done
  for base in "${BASES[@]}"; do
    fold_case folded "$base"
    if [[ $folded != / && $folded_candidate == "$folded$CLAUDE_WORKTREES"*/* ]]; then
      relative=${candidate:${#base}+${#CLAUDE_WORKTREES}}
      root=$base$CLAUDE_WORKTREES${relative%%/*}
      if ! is_agent_root "$root" "$candidate"; then
        match_relative "${relative#*/}" "${candidate:0:${#root}}"
      fi
    fi
  done
}

for candidate in "${CANDIDATES[@]}"; do
  check_candidate "$candidate"
done

no_decision
