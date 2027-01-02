#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for deny-unvalidated-quick-task.sh (ADR-0060). Every case runs the real hook through env -i with
# an explicit allowlist. The cases of the rule run it twice, as the PreToolUse call of the Skill tool and as the
# UserPromptExpansion of a typed command, and require the same verdict in the form of each event. Further cases give the
# hook an input it cannot use, an empty PATH and a copy without the hook protocol. The last checks prove that
# .claude/settings.json registers the hook exactly once for each event.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
ROOT=$(cd "$SCRIPT_DIR/../.." && pwd)
HOOK="$SCRIPT_DIR/deny-unvalidated-quick-task.sh"
SETTINGS="$ROOT/.claude/settings.json"
# shellcheck source=/dev/null
source "$SCRIPT_DIR/../lib/tool-links.sh"
BASH_BIN=$(command -v bash)

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

# The one tool that the hook runs, and no tool at all. So no case depends on cat or dirname.
TOOLS="$TMP/tools"
NO_TOOLS="$TMP/no-tools"
link_tools "$TOOLS" jq
mkdir "$NO_TOOLS"

passed=0
failed=0

# report <name> <0 when it holds> <what was wrong>: prints one line, also for a name with a newline.
report() {
  if [[ $2 -eq 0 ]]; then
    passed=$((passed + 1))
    echo "ok   - ${1//$'\n'/ }"
  else
    failed=$((failed + 1))
    echo "FAIL - ${1//$'\n'/ } ($3)"
  fi
}

# run_hook <hook> <input JSON> [VAR=value ...]: starts the hook with the variables of the case and stores its exit code,
# standard output and standard error in CODE, OUT and ERR.
run_hook() {
  CODE=0
  OUT=$(env -i PATH="$TOOLS" "${@:3}" "$BASH_BIN" "$1" <<<"$2" 2>"$TMP/err") || CODE=$?
  ERR=$(<"$TMP/err")
}

# expect <name> <passes|denies|asks|blocks> <reason regex>: records one result of run_hook. A call passes with no output
# at all, denies and asks with one JSON object of PreToolUse, and a typed command is blocked with the reason on standard
# error and exit 2.
expect() {
  local name=$1 answer=$2 reason=$3 wrong=1
  case $answer in
  passes) [[ $CODE -ne 0 || -n $OUT$ERR ]] || wrong=0 ;;
  denies | asks)
    [[ $CODE -ne 0 ]] || ! jq -es --arg decision "$([[ $answer == asks ]] && echo ask || echo deny)" \
      --arg pattern "$reason" 'length == 1 and (.[0].hookSpecificOutput
        | .hookEventName == "PreToolUse" and .permissionDecision == $decision
          and (.permissionDecisionReason | test($pattern)))' <<<"$OUT" >/dev/null 2>&1 || wrong=0
    ;;
  blocks) [[ $CODE -ne 2 || -n $OUT || ! $ERR =~ $reason ]] || wrong=0 ;;
  esac
  report "$name" "$wrong" "expected: $answer, $reason; exit $CODE; output: $OUT; standard error: $ERR"
}

# skill_input <skill> [args]: the PreToolUse input of a Skill call, which has no key args when there are none.
skill_input() {
  jq -cn --arg name "$1" --arg args "${2-}" --argjson count $# '{session_id: "s", hook_event_name: "PreToolUse",
    tool_name: "Skill", tool_input: ({skill: $name} + if $count > 1 then {args: $args} else {} end), cwd: "/"}'
}

# typed_input <command> [args]: the UserPromptExpansion input of a typed command.
typed_input() {
  jq -cn --arg name "$1" --arg args "${2-}" '{session_id: "s", hook_event_name: "UserPromptExpansion",
    expansion_type: "slash_command", command_name: $name, command_args: $args, command_source: "projectSettings",
    prompt: "/\($name) \($args)", cwd: "/"}'
}

# passes <command> [args]: the call passes for both events.
passes() {
  run_hook "$HOOK" "$(skill_input "$@")"
  expect "the Skill call passes: $*" passes ''
  run_hook "$HOOK" "$(typed_input "$@")"
  expect "the typed command passes: $*" passes ''
}

# refused <command> [args]: the call is refused for both events, with the rule and the command to start again.
refused() {
  local reason="^Quick task guard \\(ADR-0060\\): /$1 was started without --validate.*Start it again as /$1 --validate <the same arguments>"
  run_hook "$HOOK" "$(skill_input "$@")"
  expect "the Skill call is refused: $*" denies "$reason"
  run_hook "$HOOK" "$(typed_input "$@")"
  expect "the typed command is refused: $*" blocks "$reason"
}

# --- starts of a quick task -----------------------------------------------------------------------------------------

passes gsd-quick '--validate fix the typo'
passes gsd-quick 'fix the typo --validate'
passes gsd-quick '--full fix the typo'
passes gsd-quick '--discuss --research --validate fix the typo'
passes gsd-quick $'fix the typo\n--validate'
refused gsd-quick
refused gsd-quick 'fix the typo'
refused gsd-quick '--discuss fix the typo'
refused gsd-quick '--research fix the typo'
refused gsd-quick '--validated fix the typo'
refused gsd-quick 'say what --validate=true and "--full" do'
# This case depends on the locale: with a UTF-8 one, bash on macOS takes a no-break space for whitespace.
run_hook "$HOOK" "$(skill_input gsd-quick $'--validate\xc2\xa0fix the typo')" LC_ALL=en_US.UTF-8
expect "a no-break space ends no flag, whatever the locale is" denies 'started without --validate'

# --- the other subcommands of /gsd-quick, and tasks that only begin like one ------------------------------------------

passes gsd-quick list
passes gsd-quick 'status 270102-f2l'
passes gsd-quick 'resume 270102-f2l-a-quick-task'
passes gsd-quick $'resume  270102-f2l\n'
refused gsd-quick 'list the unused keys of the catalog'
refused gsd-quick 'listing'
refused gsd-quick 'status'
refused gsd-quick 'status page shows the wrong total'
refused gsd-quick $'status\t270102-f2l'
refused gsd-quick 'resume the upload after a lost connection'

# --- a quick batch --------------------------------------------------------------------------------------------------

passes gsd-quick-batch $'--validate\n- fix the typo\n- rename the key'
passes gsd-quick-batch '--jobs 2 --validate fix the typo'
passes gsd-quick-batch '--resume 270102-batch --validate'
refused gsd-quick-batch '--resume 270102-batch'
refused gsd-quick-batch
refused gsd-quick-batch $'- fix the typo\n- rename the key'
refused gsd-quick-batch '--full fix the typo'
refused gsd-quick-batch '--research fix the typo'
refused gsd-quick-batch 'resume 270102-batch'
refused gsd-quick-batch list

# --- every other command --------------------------------------------------------------------------------------------

passes gsd-fast 'fix the typo'
passes gsd-quickly 'fix the typo'
passes writing-for-readers
passes gsd-capture '/gsd-quick fix the typo'

# --- an input that the hook cannot use ------------------------------------------------------------------------------

# unusable <name> <reason regex> <jq filter> [VAR=value ...]: the filter changes a call that would pass. The Skill call
# asks, and the typed command is blocked.
unusable() {
  run_hook "$HOOK" "$(skill_input gsd-quick --validate | jq -c "$3")" "${@:4}"
  expect "the Skill call asks: $1" asks "$2"
  run_hook "$HOOK" "$(typed_input gsd-quick --validate | jq -c "$3")" "${@:4}"
  expect "the typed command is blocked: $1" blocks "$2"
}

unusable "no name" 'names no command' 'del(.tool_input.skill, .command_name)'
unusable "a name that is no string" 'name of the command .* not a usable string' \
  'if .tool_input then .tool_input.skill = 7 else .command_name = 7 end'
unusable "arguments that are no string" 'arguments of the command .* not a usable string' \
  'if .tool_input then .tool_input.args = ["--validate"] else .command_args = ["--validate"] end'
unusable "an input that is no JSON object" 'not a JSON object' '[.]'
unusable "an empty PATH, without jq and cat" 'the hook could not finish its check|jq is not on PATH' . PATH="$NO_TOOLS"

# Without a known event the hook gives the one answer that stops both.
for input in '' '{"hook_event_name":"PostToolUse"}'; do
  run_hook "$HOOK" "$input" PATH="$NO_TOOLS"
  expect "an input without an event of the hook is blocked: ${input:-empty}" blocks 'names no event that the hook'
done
# The name of the other event in the arguments does not change the form of the answer.
run_hook "$HOOK" "$(skill_input gsd-quick '"hook_event_name":"UserPromptExpansion"')"
expect "a Skill call whose text names the other event is still denied" denies 'started without --validate'

# A copy that exits right after it installs its fail-closed trap, and one without the hook protocol beside it.
mkdir "$TMP/undecided" "$TMP/alone"
cp "$SCRIPT_DIR/hook-protocol.sh" "$TMP/undecided/"
awk '{ print } /^install_fail_closed$/ { print "exit 3" }' "$HOOK" >"$TMP/undecided/hook.sh"
cp "$HOOK" "$TMP/alone/hook.sh"
for input in asks:skill_input blocks:typed_input; do
  run_hook "$TMP/undecided/hook.sh" "$("${input#*:}" gsd-quick --validate)"
  expect "a copy that exits early ${input%:*}" "${input%:*}" "exit status 3\\), so it ${input%:*}"
  run_hook "$TMP/alone/hook.sh" "$("${input#*:}" gsd-quick --validate)"
  expect "a copy without the hook protocol ${input%:*}" "${input%:*}" "could not load its shared script, so it ${input%:*}"
done

# --- the registration in .claude/settings.json ------------------------------------------------------------------------

# registered <event> <matcher>: the settings register the hook for the event in one group with this matcher and no other
# handler.
registered() {
  local wrong=0
  jq -e --arg event "$1" --arg matcher "$2" \
    --arg script "\${CLAUDE_PROJECT_DIR}/scripts/governance/deny-unvalidated-quick-task.sh" '
    [.hooks[$event][]? | select(any(.hooks[]?; (.args // []) | index($script)))] as $groups
    | $groups == [{matcher: $matcher,
        hooks: [{type: "command", command: "bash", args: [$script], timeout: 30, onFailure: "block"}]}]
      and .disableAllHooks != true' "$SETTINGS" >/dev/null 2>&1 || wrong=1
  report "the settings register the hook exactly once for $1" "$wrong" "see .hooks.$1 of .claude/settings.json"
}

registered PreToolUse Skill
registered UserPromptExpansion 'gsd-quick|gsd-quick-batch'

echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
