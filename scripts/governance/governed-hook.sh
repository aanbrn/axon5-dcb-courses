# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The governed-path part of the Claude Code hooks ask-governed-edit.sh and ask-governed-merge.sh (ADR-0015): it reads
# the governed list of the session's tree and matches a path against it, ignoring ASCII case.
#
# Callers export LC_ALL=C and source hook-protocol.sh, whose ask_author these functions call, and governed-paths.sh,
# whose grammar and matcher they use, first. Everything runs under bash 3.2, the bash macOS ships, because Claude Code
# starts the hooks with the first bash on PATH.

# load_governed_globs <hook directory>: sets SESSION_ROOT to CLAUDE_PROJECT_DIR, the directory the session started in,
# or without it to the repository that contains the hook, and reads SESSION_ROOT/governance/governed-paths.txt into
# GLOBS and, folded to lower case, FOLDED_GLOBS. The list comes from the session's tree, where the project settings
# and their ask rules come from, never from a worktree an agent edits.
load_governed_globs() {
  local text glob folded=''
  SESSION_ROOT=${CLAUDE_PROJECT_DIR:-}
  if [[ -z $SESSION_ROOT ]]; then
    SESSION_ROOT=$(cd -P -- "$1/../.." && pwd -P) || ask_author "cannot find the repository of the hook."
  fi
  [[ $SESSION_ROOT == /* ]] || ask_author "CLAUDE_PROJECT_DIR is not an absolute path: $SESSION_ROOT"
  text=$(governed_globs "$SESSION_ROOT/governance/governed-paths.txt" 2>&1) ||
    ask_author "the governed paths list cannot be used: $text"
  GLOBS=()
  FOLDED_GLOBS=()
  while IFS= read -r glob; do
    GLOBS+=("$glob")
    fold_case folded "$glob"
    FOLDED_GLOBS+=("$folded")
  done <<<"$text"
}

# The functions below store their result in the variable the caller names. Their own locals start with `__`, so they
# never shadow that variable through bash's dynamic scoping.

# match_governed <variable> <relative path>: stores the governed entry the path matches, compared in folded ASCII case,
# in the variable unless its name is empty, or fails when the path matches no entry.
match_governed() {
  local __folded='' __index
  fold_case __folded "$2"
  for ((__index = 0; __index < ${#FOLDED_GLOBS[@]}; __index++)); do
    if glob_match "$__folded" "${FOLDED_GLOBS[__index]}"; then
      if [[ -n $1 ]]; then
        printf -v "$1" '%s' "${GLOBS[__index]}"
      fi
      return 0
    fi
  done
  return 1
}

# fold_case <variable> <text>: stores the text with ASCII upper case letters folded to lower case. Only the comparison
# folds, so a reason still shows the path as written.
fold_case() {
  local __text=$2 __upper=ABCDEFGHIJKLMNOPQRSTUVWXYZ __lower=abcdefghijklmnopqrstuvwxyz __index
  for ((__index = 0; __index < 26; __index++)); do
    __text=${__text//${__upper:__index:1}/${__lower:__index:1}}
  done
  printf -v "$1" '%s' "$__text"
}
