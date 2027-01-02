#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for what the Claude Code hooks share: the protocol of hook-protocol.sh (ADR-0015) and the loading
# of the shared files by every hook. A protocol case runs a script in a clean environment that loads the library as a
# hook does, with the parameters of this test. A copy case keeps the fixed answer that each hook holds above the first
# file it loads equal to the protocol's. The load matrix runs each hook in a copied tree with one library removed or
# emptied, and requires an "ask". Every script starts through env -i with an explicit allowlist (the Build Rules of
# .claude/CLAUDE.md).
set -euo pipefail

SCRIPT_DIR=$(cd -P -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)
ROOT=$(cd -P -- "$SCRIPT_DIR/../.." && pwd -P)
BASH_BIN=$(command -v bash)
# shellcheck source=/dev/null
source "$SCRIPT_DIR/../lib/tool-links.sh"

TMP_CREATED=$(mktemp -d)
trap 'rm -rf "$TMP_CREATED"' EXIT
TMP=$(cd -P -- "$TMP_CREATED" && pwd -P)
mkdir -p "$TMP/home" "$TMP/tmp"

passed=0
failed=0

# The tools of the protocol cases, a PATH without jq, and the tools of the hooks in the load matrix.
TOOLS="$TMP/tools"
NO_JQ="$TMP/no-jq"
LOAD_TOOLS="$TMP/load-tools"
link_tools "$TOOLS" jq mktemp rm
link_tools "$NO_JQ"
link_tools "$LOAD_TOOLS" cat dirname jq readlink sed tr

pass() {
  passed=$((passed + 1))
  echo "ok   - $1"
}

# fail <name> <what was wrong> [output of the script]
fail() {
  local line
  failed=$((failed + 1))
  echo "FAIL - $1 ($2)"
  [[ $# -lt 3 ]] || while IFS= read -r line; do
    echo "       | $line"
  done <<<"$3"
}

# check <name> <deny|ask|none> <reason regex> <exit code> <output>: records one result. A decision is exactly one JSON
# object, and no answer ever allows the call.
check() {
  local name=$1 expectation=$2 reason=$3 code=$4 output=$5 ok=0
  if [[ $code -eq 0 && $output != *allow* ]]; then
    case $expectation in
    deny | ask)
      if jq -es --arg decision "$expectation" --arg pattern "$reason" '
          length == 1 and (.[0].hookSpecificOutput
            | .hookEventName == "PreToolUse" and .permissionDecision == $decision
              and (.permissionDecisionReason | test($pattern)))' >/dev/null 2>&1 <<<"$output"; then
        ok=1
      fi
      ;;
    none) [[ -z $output ]] && ok=1 ;;
    esac
  fi
  if [[ $ok -eq 1 ]]; then
    pass "$name"
  else
    fail "$name" "exit $code, expected exit 0 and $expectation; reason pattern: $reason" "$output"
  fi
}

# --- the protocol ---------------------------------------------------------------------------------------------------

# What a hook does before its own work: it sets the two parameters, loads the protocol and installs the trap.
PROTOCOL_SETUP="HOOK_REASON_PREFIX='Test hook: '; HOOK_CONFIRMATION='Confirm the test call.'; export LC_ALL=C
source \"$SCRIPT_DIR/hook-protocol.sh\"; install_fail_closed
"

# protocol_case <name> <deny|ask|none> <reason regex> <script> [PATH]: runs the script after the setup above.
protocol_case() {
  local name=$1 expectation=$2 reason=$3 script=$4 path=${5:-$TOOLS} output code=0
  output=$(env -i PATH="$path" "$BASH_BIN" -uc "$PROTOCOL_SETUP$script" 2>/dev/null) || code=$?
  check "$name" "$expectation" "$reason" "$code" "$output"
}

# fail_closed_case <name> <reason regex> <script>: a protocol case that ends in an "ask".
fail_closed_case() {
  protocol_case "$1" ask "$2" "$3"
}

# work_case <name> <ask|none> <reason regex> <script>: a protocol case with a temporary directory of the hook in
# HOOK_WORK, which also requires that the directory existed and is gone afterwards.
work_case() {
  local name=$1 expectation=$2 reason=$3 script=$4 output code=0 directory=''
  rm -f "$TMP/tmp/recorded"
  output=$(env -i PATH="$TOOLS" TMPDIR="$TMP/tmp" "$BASH_BIN" -uc "$PROTOCOL_SETUP
HOOK_WORK=\$(mktemp -d \"\$TMPDIR/work.XXXXXX\") && [[ -d \$HOOK_WORK ]] &&
  printf '%s' \"\$HOOK_WORK\" >\"\$TMPDIR/recorded\"
$script" 2>/dev/null) || code=$?
  [[ ! -f $TMP/tmp/recorded ]] || directory=$(<"$TMP/tmp/recorded")
  if [[ -z $directory || -e $directory ]]; then
    fail "$name" "the directory of the hook was not made or not removed: ${directory:-none recorded}" "$output"
  else
    check "$name" "$expectation" "$reason" "$code" "$output"
  fi
}

ASKS_AFTER='so it asks\. Confirm the test call\.$'
UNFINISHED="^Test hook: the hook could not finish its check, $ASKS_AFTER"

protocol_case "ask_author answers ask with the prefix of the hook" ask '^Test hook: the reason$' \
  'ask_author "the reason"'
protocol_case "deny_call answers deny with the prefix of the hook" deny '^Test hook: the reason$' \
  'deny_call "the reason"'
protocol_case "no_decision prints nothing and exits 0" none '' 'no_decision'
fail_closed_case "an unexpected exit becomes an ask that names the status" 'exit status 3' 'exit 3'
fail_closed_case "an unset variable becomes an ask" 'stopped before it decided' "echo \"\$UNSET_VARIABLE\""
fail_closed_case "a reason with quotes and backslashes stays valid JSON" 'say "hi" \\ there' \
  'ask_author "say \"hi\" \\ there"'
fail_closed_case "an undecided exit ends with the confirmation of the hook" \
  "^Test hook: the hook stopped before it decided \\(exit status 3\\), $ASKS_AFTER" 'exit 3'
protocol_case "without jq ask_author gives the fixed answer" ask "$UNFINISHED" 'ask_author "the reason"' "$NO_JQ"
protocol_case "without jq deny_call gives the fixed ask, never a deny" ask "$UNFINISHED" 'deny_call "the reason"' \
  "$NO_JQ"
# A hook calls its copy before it installs the trap.
protocol_case "hook_fixed_ask prints the prefix, the text and the confirmation of the hook" ask \
  "^Test hook: the hook tried, $ASKS_AFTER" "trap - EXIT; hook_fixed_ask 'the hook tried'"

# block_case <name> <whole reason> <script> [PATH]: a protocol case of a hook that answers UserPromptExpansion. It
# requires exit 2, the reason on standard error and nothing else.
block_case() {
  local name=$1 reason=$2 script=$3 path=${4:-$TOOLS} output code=0
  output=$(env -i PATH="$path" "$BASH_BIN" -uc "${PROTOCOL_SETUP}HOOK_EVENT=UserPromptExpansion; $script" \
    2>"$TMP/stderr") || code=$?
  if [[ $code -eq 2 && -z $output && $(<"$TMP/stderr") == "$reason" ]]; then
    pass "$name"
  else
    fail "$name" "exit $code, expected exit 2 and the reason: $reason" "$output$(<"$TMP/stderr")"
  fi
}

block_case "ask_author blocks a typed command" 'Test hook: the reason' 'ask_author "the reason"'
block_case "deny_call blocks a typed command" 'Test hook: the reason' 'deny_call "the reason"'
block_case "without jq a typed command is blocked with the same reason" 'Test hook: the reason' \
  'deny_call "the reason"' "$NO_JQ"
block_case "an undecided exit blocks a typed command" \
  'Test hook: the hook stopped before it decided (exit status 3), so it blocks the command.' 'exit 3'
protocol_case "no_decision lets a typed command go on" none '' 'HOOK_EVENT=UserPromptExpansion; no_decision'

work_case "the EXIT trap removes HOOK_WORK after a decision" none '' 'no_decision'
work_case "the EXIT trap removes HOOK_WORK after an undecided exit" ask 'exit status 3' 'exit 3'

# --- the copies of the fixed answer ---------------------------------------------------------------------------------

# fixed_answer_of <file>: prints the definition of hook_fixed_ask in the file, from its first line through the next line
# `}`, and fails unless the file holds exactly one.
fixed_answer_of() {
  awk 'index($0, "hook_fixed_ask() {") == 1 { count++; copying = 1 }
    copying { print }
    copying && $0 == "}" { copying = 0; closed++ }
    END { exit !(count == 1 && closed == 1) }' "$1"
}

# copy_problem <hook>: prints what is wrong with the copy of the fixed answer in the file, and nothing when it stands
# above the first file that the hook loads and equals the protocol's definition byte for byte.
copy_problem() {
  if ! fixed_answer_of "$1" >"$TMP/copy"; then
    echo "not exactly one definition"
  elif ! awk 'index($0, "hook_fixed_ask() {") == 1 && !copy { copy = NR }
      index($0, "source \"$SCRIPT_DIR/") && !load { load = NR }
      END { exit !(copy && load && copy < load) }' "$1"; then
    echo "not above the first source"
  elif ! fixed_answer_of "$SCRIPT_DIR/hook-protocol.sh" >"$TMP/canonical" || ! cmp -s "$TMP/canonical" "$TMP/copy"; then
    echo "differs from the protocol"
  fi
}

# answer_case <name> <hook> <expected problem, empty for none>
answer_case() {
  local name=$1 expected=$3 problem
  problem=$(copy_problem "$2")
  if [[ $problem == "$expected" ]]; then
    pass "$name"
  else
    fail "$name" "expected '${expected:-no problem}', found '${problem:-no problem}'"
  fi
}

HOOKS='ask-governed-edit.sh ask-governed-merge.sh deny-claude-md-managed-edit.sh deny-unvalidated-quick-task.sh'

loading=()
for script in "$SCRIPT_DIR"/*.sh; do
  case ${script##*/} in
  test-*) ;;
  *) ! grep -q -F "source \"\$SCRIPT_DIR/hook-protocol.sh\"" "$script" || loading+=("${script##*/}") ;;
  esac
done
name="the hooks that source the protocol are the four hooks of the repository"
if [[ ${loading[*]+"${loading[*]}"} == "$HOOKS" ]]; then
  pass "$name"
else
  fail "$name" "found: ${loading[*]+"${loading[*]}"}"
fi

for hook in $HOOKS; do
  answer_case "$hook holds the fixed answer of the protocol unchanged above its first source" "$SCRIPT_DIR/$hook" ''
done

# Three planted copies of the real CLAUDE.md hook, each of which the checks must find: a trailing space that no answer
# shows, no definition, and the definition moved to the end of the file.
planted=$SCRIPT_DIR/deny-claude-md-managed-edit.sh
awk 'index($0, "hook_fixed_ask() {") == 1 { $0 = $0 " " } { print }' "$planted" >"$TMP/changed.sh"
awk 'index($0, "hook_fixed_ask() {") == 1 { skipping = 1 } !skipping { print } skipping && $0 == "}" { skipping = 0 }' \
  "$planted" >"$TMP/without.sh"
{
  cat "$TMP/without.sh"
  fixed_answer_of "$planted"
} >"$TMP/below.sh"
answer_case "a copy with one changed byte in its fixed answer is found" "$TMP/changed.sh" 'differs from the protocol'
answer_case "a copy without the fixed answer is found" "$TMP/without.sh" 'not exactly one definition'
answer_case "a copy below the first source is found" "$TMP/below.sh" 'not above the first source'

# --- the load matrix ------------------------------------------------------------------------------------------------

# fixed_reason <hook>: the regular expression of the whole reason of the fixed answer that the hook gives when it cannot
# load its shared files.
fixed_reason() {
  case $1 in
  ask-governed-edit.sh)
    printf '%s' '^Governance hook: the hook could not load its shared scripts, so it asks\. ' \
      'Confirm that this call changes no governed path \(governance/governed-paths\.txt\)\.$'
    ;;
  ask-governed-merge.sh)
    printf '%s' '^Governance hook: the hook could not read its input or load its shared scripts, so it asks\. ' \
      'Confirm that this command merges no governed path \(governance/governed-paths\.txt\)\.$'
    ;;
  deny-claude-md-managed-edit.sh)
    printf '%s' '^CLAUDE\.md guard \(ADR-0028\): the hook could not load its shared scripts, so it asks\. ' \
      'Confirm that this call does not change the text between the GSD markers of a CLAUDE\.md\.$'
    ;;
  deny-unvalidated-quick-task.sh)
    printf '%s' '^Quick task guard \(ADR-0060\): the hook could not load its shared script, so it asks\. ' \
      'Confirm that this call starts no quick task or batch without --validate or --full\.$'
    ;;
  esac
}

# load_input <hook> <tree>: a PreToolUse input that the hook would act on in the tree.
load_input() {
  local hook=$1 tree=$2 file=$2/CLAUDE.md
  case $hook in
  ask-governed-merge.sh)
    jq -cn --arg c "$tree" \
      '{session_id: "s", hook_event_name: "PreToolUse", tool_name: "Bash",
        tool_input: {command: "git merge feature"}, cwd: $c}'
    return
    ;;
  deny-unvalidated-quick-task.sh)
    jq -cn --arg c "$tree" \
      '{session_id: "s", hook_event_name: "PreToolUse", tool_name: "Skill",
        tool_input: {skill: "gsd-quick", args: "fix it"}, cwd: $c}'
    return
    ;;
  ask-governed-edit.sh) file=$tree/governance/governed-paths.txt ;;
  esac
  jq -cn --arg p "$file" --arg c "$tree" \
    '{session_id: "s", hook_event_name: "PreToolUse", tool_name: "Edit",
      tool_input: {file_path: $p, old_string: "a", new_string: "b"}, cwd: $c}'
}

# load_row <hook> <library> <missing|empty> <guarded|lazy>: runs the hook in a fresh copy of the tree in which the
# library is missing or empty. A library of the load guard needs the whole fixed answer, so a later failure that asks
# too does not pass; a lazy library of the CLAUDE.md hook needs the reason that names it.
load_row() {
  local hook=$1 library=$2 variant=$3 kind=$4 name tree reason input output code=0
  name="$hook with an empty $library asks"
  [[ $variant != missing ]] || name="$hook without $library asks"
  tree=$(mktemp -d "$TMP/tree.XXXXXX")
  mkdir -p "$tree/scripts/governance" "$tree/scripts/lib" "$tree/governance"
  cp "$SCRIPT_DIR"/*.sh "$tree/scripts/governance/"
  cp "$ROOT"/scripts/lib/*.sh "$tree/scripts/lib/"
  cp "$ROOT/governance/governed-paths.txt" "$tree/governance/"
  echo '# Notes' >"$tree/CLAUDE.md"
  if [[ ! -s $tree/$library ]]; then
    fail "$name" "the repository has no $library"
    return
  fi
  case $variant in
  missing) rm "$tree/$library" ;;
  empty) : >"$tree/$library" ;;
  esac
  case $kind in
  guarded) reason=$(fixed_reason "$hook") ;;
  lazy) reason="^CLAUDE\\.md guard \\(ADR-0028\\): the hook could not load ${library//./[.]}, so it asks\\." ;;
  esac
  input=$(load_input "$hook" "$tree")
  output=$(env -i PATH="$LOAD_TOOLS" HOME="$TMP/home" TMPDIR="$TMP/tmp" GIT_CONFIG_NOSYSTEM=1 \
    GIT_CONFIG_GLOBAL=/dev/null CLAUDE_PROJECT_DIR="$tree" "$BASH_BIN" "$tree/scripts/governance/$hook" \
    <<<"$input" 2>/dev/null) || code=$?
  check "$name" ask "$reason" "$code" "$output"
}

# One row per hook, library and variant.
while read -r hook library variant kind; do
  load_row "$hook" "$library" "$variant" "$kind"
done <<'ROWS'
ask-governed-edit.sh scripts/governance/hook-protocol.sh missing guarded
ask-governed-edit.sh scripts/governance/hook-protocol.sh empty guarded
ask-governed-edit.sh scripts/governance/governed-paths.sh missing guarded
ask-governed-edit.sh scripts/governance/governed-paths.sh empty guarded
ask-governed-edit.sh scripts/governance/governed-hook.sh missing guarded
ask-governed-edit.sh scripts/governance/governed-hook.sh empty guarded
ask-governed-edit.sh scripts/governance/hook-paths.sh missing guarded
ask-governed-edit.sh scripts/governance/hook-paths.sh empty guarded
ask-governed-edit.sh scripts/lib/main-checkout.sh missing guarded
ask-governed-edit.sh scripts/lib/main-checkout.sh empty guarded
ask-governed-merge.sh scripts/governance/hook-protocol.sh missing guarded
ask-governed-merge.sh scripts/governance/hook-protocol.sh empty guarded
ask-governed-merge.sh scripts/governance/governed-paths.sh missing guarded
ask-governed-merge.sh scripts/governance/governed-paths.sh empty guarded
ask-governed-merge.sh scripts/governance/governed-hook.sh missing guarded
ask-governed-merge.sh scripts/governance/governed-hook.sh empty guarded
ask-governed-merge.sh scripts/governance/hook-paths.sh missing guarded
ask-governed-merge.sh scripts/governance/hook-paths.sh empty guarded
ask-governed-merge.sh scripts/governance/shell-lexer.sh missing guarded
ask-governed-merge.sh scripts/governance/shell-lexer.sh empty guarded
deny-claude-md-managed-edit.sh scripts/governance/hook-protocol.sh missing guarded
deny-claude-md-managed-edit.sh scripts/governance/hook-protocol.sh empty guarded
deny-claude-md-managed-edit.sh scripts/governance/hook-paths.sh missing guarded
deny-claude-md-managed-edit.sh scripts/governance/hook-paths.sh empty guarded
deny-claude-md-managed-edit.sh scripts/lib/claude-md-sections.sh missing lazy
deny-claude-md-managed-edit.sh scripts/lib/gsd.sh missing lazy
deny-unvalidated-quick-task.sh scripts/governance/hook-protocol.sh missing guarded
deny-unvalidated-quick-task.sh scripts/governance/hook-protocol.sh empty guarded
ROWS

echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
