#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Claude Code hook that refuses to start a quick task or quick batch without the plan check and the verification
# (ADR-0060). It serves two events: PreToolUse for the Skill tool, with which an agent starts a command, and
# UserPromptExpansion, which a command that the author types fires.
#   - /gsd-quick passes with --validate or --full. So do `list`, `status <slug>` and `resume <slug>`, where GSD takes no
#     flag.
#   - /gsd-quick-batch passes with --validate only, also when it resumes a batch. A batch has no --full.
#   - Any other start of the two is refused, and the reason gives the command to use instead.
#   - Every other skill and command gets no answer.
# When the hook cannot read the call, whatever its name is, it asks the author on PreToolUse and blocks the command on
# UserPromptExpansion, which has no "ask".
#
# A flag is a word between whitespace, by the pattern of GSD's own workflow. The hook is stricter than GSD in two
# places, and neither lets a start through: only ASCII whitespace ends a word, and a text that begins with the word
# list, status or resume and goes on is a start, because an agent may run it as one.
#
# The hook answers through the protocol of hook-protocol.sh (ADR-0015). It runs under bash 3.2, the bash macOS ships.
# UPSTREAM: UP-0036 GSD has no setting that turns the plan check and the verification on for every quick task.
set -uo pipefail
export LC_ALL=C
unset CDPATH

# The two parameters of the protocol: how every reason of this hook starts and what a fixed reason asks to confirm.
readonly HOOK_REASON_PREFIX='Quick task guard (ADR-0060): '
readonly HOOK_CONFIRMATION='Confirm that this call starts no quick task or batch without --validate or --full.'

# The copy of hook_fixed_ask of hook-protocol.sh that test-hook-protocol.sh keeps equal.
hook_fixed_ask() {
  printf '{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"ask",'
  printf '"permissionDecisionReason":"%s%s, so it asks. %s"}}\n' "$HOOK_REASON_PREFIX" "$1" "$HOOK_CONFIRMATION"
  exit 0
}

# fixed_block <text>: the one answer that stops a call of either event. It needs no program and no shared script.
fixed_block() {
  printf '%s%s, so it blocks the command.\n' "$HOOK_REASON_PREFIX" "$1" >&2
  exit 2
}

# The event decides the form of every later answer, so only builtins run until it is known: a missing program must not
# give a typed command the answer of the other event. A quote inside a JSON string is escaped, so the pattern matches
# the key of the input and never a text in the arguments.
IFS= read -rd '' INPUT || true
readonly EVENT_KEY='"hook_event_name"[[:space:]]*:[[:space:]]*"(PreToolUse|UserPromptExpansion)"'
[[ $INPUT =~ $EVENT_KEY ]] || fixed_block 'the hook input names no event that the hook serves'
EVENT=${BASH_REMATCH[1]}

# The directory of the hook, found with builtins only, because the hook must still answer on a PATH without dirname.
SCRIPT_DIR=${BASH_SOURCE[0]%/*}
[[ $SCRIPT_DIR != "${BASH_SOURCE[0]}" ]] || SCRIPT_DIR=.
SCRIPT_DIR=$(cd -P -- "${SCRIPT_DIR:-/}" && pwd -P) || SCRIPT_DIR=''
# The check of the functions catches a file that loads but defines nothing, which would leave the hook silent.
# shellcheck source=/dev/null
if [[ -z $SCRIPT_DIR ]] || ! source "$SCRIPT_DIR/hook-protocol.sh" ||
  ! declare -F install_fail_closed ask_author deny_call no_decision read_hook_input input_string >/dev/null; then
  [[ $EVENT != UserPromptExpansion ]] || fixed_block 'the hook could not load its shared script'
  hook_fixed_ask 'the hook could not load its shared script'
fi
HOOK_EVENT=$EVENT
install_fail_closed

# has_word <word>: succeeds when the arguments hold the word between whitespace.
has_word() {
  local pattern="(^|[[:space:]])$1([[:space:]]|\$)"
  [[ $ARGUMENTS =~ $pattern ]]
}

command -v jq >/dev/null 2>&1 || ask_author "jq is not on PATH, so the hook cannot read the call."
read_hook_input "$INPUT"
NAME_PATH=.tool_input.skill
ARGUMENTS_PATH=.tool_input.args
if [[ $HOOK_EVENT == UserPromptExpansion ]]; then
  NAME_PATH=.command_name
  ARGUMENTS_PATH=.command_args
fi
input_string NAME "$NAME_PATH" || ask_author "the name of the command in the hook input is not a usable string."
[[ -n $NAME ]] || ask_author "the hook input names no command."
input_string ARGUMENTS "$ARGUMENTS_PATH" ||
  ask_author "the arguments of the command in the hook input are not a usable string."

readonly SKIPPED='so GSD would skip the plan check and the verification'
readonly SUBCOMMAND='^(list|(status|resume) +[^[:space:]]+)[[:space:]]*$'
# Claude Code gives the name without the leading slash and the spaces that an agent may have written.
case $NAME in
gsd-quick)
  if has_word --validate || has_word --full || [[ $ARGUMENTS =~ $SUBCOMMAND ]]; then no_decision; fi
  deny_call "/gsd-quick was started without --validate or --full, $SKIPPED. Start it again as \
/gsd-quick --validate <the same arguments>, or with --full for the discussion and the research too."
  ;;
gsd-quick-batch)
  if has_word --validate; then no_decision; fi
  deny_call "/gsd-quick-batch was started without --validate, $SKIPPED. Start it again as \
/gsd-quick-batch --validate <the same arguments>. A batch has no --full."
  ;;
*) no_decision ;;
esac
