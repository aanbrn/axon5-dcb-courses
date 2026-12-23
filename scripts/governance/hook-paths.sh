# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# How a Claude Code hook reads a path: as written, made absolute, and with its symbolic links followed. Sourced by
# ask-governed-edit.sh and ask-governed-merge.sh (ADR-0015) and by deny-claude-md-managed-edit.sh (ADR-0028). It defines
# the limit of followed links and functions, and keeps no other state.
#
# Callers export LC_ALL=C first. Everything runs under bash 3.2, the bash macOS ships, because Claude Code starts the
# hooks with the first bash on PATH.

# The most symbolic links followed for one path before the hook gives up and asks.
readonly MAX_LINK_HOPS=40

# The functions below store their result in the variable the caller names. Their own locals start with `__`, so they
# never shadow that variable through bash's dynamic scoping.

# lexical_path <variable> <absolute path>: stores the path with empty and `.` components removed and each `..` applied
# to the component before it, without looking at the file system. `..` at the root stays at the root.
lexical_path() {
  local __rest=$2 __component __result=''
  local -a __stack=()
  while [[ -n $__rest ]]; do
    __component=${__rest%%/*}
    if [[ $__rest == */* ]]; then
      __rest=${__rest#*/}
    else
      __rest=''
    fi
    case $__component in
    '' | .) ;;
    ..)
      if [[ ${#__stack[@]} -gt 0 ]]; then
        unset '__stack[${#__stack[@]}-1]'
      fi
      ;;
    *) __stack+=("$__component") ;;
    esac
  done
  for __component in ${__stack[@]+"${__stack[@]}"}; do
    __result+=/$__component
  done
  printf -v "$1" '%s' "${__result:-/}"
}

# join_path <variable> <base> <path>: stores the path, made absolute against the base when it is relative, through
# lexical_path. A leading `~` stands for HOME. An empty base means "unknown" and gives an empty result for a relative
# path.
join_path() {
  local __base=$2 __path=$3
  if [[ $__path == \~ || $__path == \~/* ]]; then
    __path=${HOME:-}${__path#\~}
  fi
  if [[ $__path != /* ]]; then
    if [[ -z $__base ]]; then
      printf -v "$1" '%s' ''
      return 0
    fi
    __path=$__base/$__path
  fi
  lexical_path "$1" "$__path"
}

# physical_path <variable> <absolute path>: stores the path with the symbolic links of its final component and of its
# longest existing directory prefix resolved, as the operating system would follow them, and the rest of the path
# appended through lexical_path. Fails when the links do not settle or the prefix cannot be entered.
physical_path() {
  local __path=$2 __target __directory __tail='' __hops=0
  while [[ -L $__path ]]; do
    __hops=$((__hops + 1))
    [[ $__hops -le $MAX_LINK_HOPS ]] || return 1
    __target=$(readlink -- "$__path") || return 1
    if [[ $__target == /* ]]; then
      __path=$__target
    else
      __path=${__path%/*}/$__target
    fi
  done
  __directory=$__path
  while [[ ! -d $__directory ]]; do
    __tail=/${__directory##*/}$__tail
    __directory=${__directory%/*}
    [[ -n $__directory ]] || __directory=/
  done
  __directory=$(cd -P -- "$__directory" 2>/dev/null && pwd -P) || return 1
  lexical_path "$1" "$__directory$__tail"
}
