# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The protocol of a Claude Code PreToolUse hook, written once for the hooks of this repository (ADR-0015). Source this
# file. A hook that serves UserPromptExpansion too says so in HOOK_EVENT, described below.
#
# A hook answers a PreToolUse call in one of three ways and exits 0 in each:
#   - ask_author <reason>: prints one JSON object with permissionDecision "ask", which sends the call to the author's
#     permission prompt in every permission mode, auto mode included;
#   - deny_call <reason>: the same with permissionDecision "deny";
#   - no_decision: prints nothing, so the normal permission flow decides.
# It never returns "allow". It fails closed: install_fail_closed makes any exit that did not go through one of these
# functions, such as an unset variable or a failing command, an "ask" as well. Claude Code blocks the call on exit 2. It
# treats any other exit code, or a hook that cannot start or times out, as a non-blocking error unless the registration
# sets onFailure to "block", which .claude/settings.json does (checked by checkClaudeGovernanceSettings).
#
# Each hook sets two parameters before it calls anything here:
#   - HOOK_REASON_PREFIX: the start of every reason, which names the hook;
#   - HOOK_CONFIRMATION: the sentence that ends a fixed reason and says what to confirm.
# The fixed answer writes both into JSON without escaping, so they hold no double quote, backslash or control character.
#
# hook_fixed_ask is the answer that needs no program: a hook gives it when it cannot load its shared files, and the
# protocol gives it when jq, which writes the JSON, is unavailable or fails. Each hook therefore keeps a copy of its
# definition above the first file it loads, and the test of this file keeps each copy byte-equal to the text below.
#
# A hook may set HOOK_WORK to a temporary directory of its own, which the EXIT trap removes. read_hook_input,
# input_string and input_file_path read the JSON of the call.
#
# A hook sets HOOK_EVENT to UserPromptExpansion, after it has loaded this file, when it answers that event, which a
# typed command fires. That event has no "ask", so ask_author, deny_call and an undecided exit all block the command:
# they print the reason on standard error, where Claude Code takes it from, and exit 2. This answer needs no program.
#
# Callers export LC_ALL=C first. Everything runs under bash 3.2, the bash macOS ships, because Claude Code starts the
# hooks with the first bash on PATH.

# Set by hook_answer and no_decision, read by the EXIT trap.
HOOK_DECIDED=0
# The temporary directory of a hook, removed by the EXIT trap.
HOOK_WORK=''
# The event that the hook answers.
HOOK_EVENT=PreToolUse

# The jq filter behind input_string: an absent or null value reads as the empty string, any other non-string value and
# a string with a NUL byte fail, and a sentinel protects trailing newlines from the command substitution.
readonly HOOK_STRING_FILTER='// "" | if type == "string" and ((explode | any(. == 0)) | not) then . + "x"
  else error("unusable") end'

# hook_fixed_ask <what happened>: prints the fixed "ask" of the hook as one line and exits 0.
hook_fixed_ask() {
  printf '{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"ask",'
  printf '"permissionDecisionReason":"%s%s, so it asks. %s"}}\n' "$HOOK_REASON_PREFIX" "$1" "$HOOK_CONFIRMATION"
  exit 0
}

# hook_answer <ask|deny> <reason>: prints one JSON object with the decision and the reason behind the prefix of the
# hook, and exits 0. Without a working jq it gives the fixed "ask", whatever the decision was. For UserPromptExpansion
# it prints the reason on standard error and exits 2, whatever the decision was.
hook_answer() {
  HOOK_DECIDED=1
  if [[ $HOOK_EVENT == UserPromptExpansion ]]; then
    printf '%s\n' "$HOOK_REASON_PREFIX$2" >&2
    exit 2
  fi
  if command -v jq >/dev/null 2>&1 &&
    jq -cn --arg decision "$1" --arg reason "$HOOK_REASON_PREFIX$2" \
      '{hookSpecificOutput: {hookEventName: "PreToolUse", permissionDecision: $decision,
        permissionDecisionReason: $reason}}' 2>/dev/null; then
    exit 0
  fi
  hook_fixed_ask 'the hook could not finish its check'
}

# ask_author <reason>: answers "ask" with the reason, which the permission prompt shows, and exits 0.
ask_author() {
  hook_answer ask "$1"
}

# deny_call <reason>: answers "deny" with the reason, which the agent reads, and exits 0.
deny_call() {
  hook_answer deny "$1"
}

# no_decision: leaves the call to the normal permission flow and exits 0.
no_decision() {
  HOOK_DECIDED=1
  exit 0
}

# hook_on_exit: the EXIT trap. It removes HOOK_WORK and asks, or blocks a typed command, when no answer was given.
hook_on_exit() {
  local status=$? outcome="asks. $HOOK_CONFIRMATION"
  [[ -z $HOOK_WORK ]] || rm -rf "$HOOK_WORK"
  if [[ $HOOK_DECIDED -eq 0 ]]; then
    [[ $HOOK_EVENT != UserPromptExpansion ]] || outcome='blocks the command.'
    ask_author "the hook stopped before it decided (exit status $status), so it $outcome"
  fi
}

# install_fail_closed: turns every undecided exit into an "ask", or blocks a typed command.
install_fail_closed() {
  trap hook_on_exit EXIT
}

# read_hook_input [text]: stores the JSON of the call in HOOK_INPUT, the given text or else standard input, and checks
# that it is a JSON object.
read_hook_input() {
  if [[ $# -gt 0 ]]; then
    HOOK_INPUT=$1
  else
    HOOK_INPUT=$(cat) || ask_author "the hook could not read its input."
  fi
  jq -e 'type == "object"' >/dev/null 2>&1 <<<"$HOOK_INPUT" || ask_author "the hook input is not a JSON object."
}

# input_string <variable> <jq path>: stores the string at the path of HOOK_INPUT, or the empty string when the path is
# absent or null. Any other value, and a string that holds a NUL byte, fails.
input_string() {
  local __value
  __value=$(jq -r "($2) $HOOK_STRING_FILTER" 2>/dev/null <<<"$HOOK_INPUT") || return 1
  printf -v "$1" '%s' "${__value%x}"
}

# input_file_path <variable> <jq path>: stores the path of the file that the call names, made absolute against the cwd of
# the input when it is relative, and asks when there is no usable one. Its locals start with `__`, so they never shadow
# the variable through bash's dynamic scoping.
input_file_path() {
  local __file __cwd
  input_string __file "$2" || ask_author "the file path in the tool input is not a usable string."
  input_string __cwd '.cwd' || ask_author "the cwd in the hook input is not a usable string."
  [[ -n $__file ]] || ask_author "the tool input names no file path."
  if [[ $__file != /* ]]; then
    [[ $__cwd == /* ]] || ask_author "the file path $__file is relative and the hook input has no absolute cwd."
    __file=$__cwd/$__file
  fi
  printf -v "$1" '%s' "$__file"
}
