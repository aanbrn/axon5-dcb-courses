#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for deny-claude-md-managed-edit.sh (ADR-0028). Every case runs the real hook through env -i with an
# explicit allowlist against throwaway CLAUDE.md files, and asserts that the hook denies an edit of the text between the
# GSD markers with a reason that says where the text belongs, asks when it cannot tell, or stays silent. Copies of the
# hook run beside a missing or broken scripts/lib/claude-md-sections.sh, without scripts/lib/gsd.sh or without the hook
# protocol. A further check proves that .claude/settings.json registers the hook exactly once.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
ROOT=$(cd "$SCRIPT_DIR/../.." && pwd)
HOOK="$SCRIPT_DIR/deny-claude-md-managed-edit.sh"
SETTINGS="$ROOT/.claude/settings.json"
# shellcheck source=/dev/null
source "$SCRIPT_DIR/../lib/tool-links.sh"
BASH_BIN=$(command -v bash)

# The temp root is resolved physically, so the paths of the cases are the same on macOS and on Linux.
TMP_CREATED=$(mktemp -d)
trap 'rm -rf "$TMP_CREATED"' EXIT
TMP=$(cd -P -- "$TMP_CREATED" && pwd -P)
mkdir -p "$TMP/home" "$TMP/tmp"

passed=0
failed=0

# --- the fixture files ----------------------------------------------------------------------------------------------
# One CLAUDE.md with hand text around three sections, and the files that reach it in other ways. The cases never write
# to them; the hashes at the end prove it.
FX="$TMP/fx"
mkdir -p "$FX/.claude" "$FX/docs" "$FX/sub" "$FX/broken" "$FX/dir/CLAUDE.md" "$FX/loop" "$FX/new"
mkdir -p "$FX/.claude/worktrees/agent-x/.claude" "$FX/q\"uote"
cat >"$FX/.claude/CLAUDE.md" <<'EOF'
# Project notes

Hand text first.

<!-- GSD:project-start source:PROJECT.md -->
## Project

Generated project text.
<!-- GSD:project-end -->

The marker form `<!-- GSD:<name>-start -->` is mentioned inside a sentence here.

<!-- GSD:skills-start source:skills/ -->
## Project Skills

| Skill | Description |
| alpha | Does alpha things. |
<!-- GSD:skills-end -->

<!-- GSD:profile-start -->
## Developer Profile

> Profile not yet configured.
<!-- GSD:profile-end -->

## Working Rules

Hand text last.
EOF
cat >"$FX/docs/CLAUDE.md" <<'EOF'
# Docs notes

Plain text without markers.
EOF
cat >"$FX/docs/readme.md" <<'EOF'
# Readme

<!-- GSD:project-start source:PROJECT.md -->
Looks generated, but this file is not named CLAUDE.md.
<!-- GSD:project-end -->
EOF
cat >"$FX/broken/CLAUDE.md" <<'EOF'
# Broken

<!-- GSD:skills-start source:skills/ -->
## Project Skills
Text without an end marker.
EOF
cp "$FX/.claude/CLAUDE.md" "$FX/sub/Claude.md"
cp "$FX/.claude/CLAUDE.md" "$FX/.claude/worktrees/agent-x/.claude/CLAUDE.md"
cp "$FX/.claude/CLAUDE.md" "$FX/q\"uote/CLAUDE.md"
# A managed section that holds a NUL byte, which awk on macOS cuts a line at.
mkdir -p "$FX/nul"
printf '# Nul\n\n<!-- GSD:project-start -->\nGenerated\0text.\n<!-- GSD:project-end -->\n\nHand text.\n' \
  >"$FX/nul/CLAUDE.md"
ln -s .claude/CLAUDE.md "$FX/AGENTS.md"
ln -s CLAUDE.md "$FX/loop/CLAUDE.md"

MAIN="$FX/.claude/CLAUDE.md"
# The text of the main fixture, with its final newline kept (the sentinel x protects it from the command substitution).
MAIN_TEXT=$(
  cat "$MAIN"
  printf x
)
MAIN_TEXT=${MAIN_TEXT%x}

# fixture_hashes: a checksum line for every regular file of the fixture, in a fixed order.
fixture_hashes() {
  find "$FX" -type f -exec cksum {} + | env LC_ALL=C sort -k3
}
HASHES_BEFORE=$(fixture_hashes)

# --- inputs ---------------------------------------------------------------------------------------------------------

# edit_input <path> <old> <new> [replace_all as JSON] [cwd]: the PreToolUse input of an Edit call.
edit_input() {
  local path=$1 old=$2 new=$3 all=${4:-false} cwd=${5:-$FX}
  jq -cn --arg p "$path" --arg o "$old" --arg n "$new" --argjson a "$all" --arg c "$cwd" \
    '{session_id: "s", hook_event_name: "PreToolUse", tool_name: "Edit",
      tool_input: {file_path: $p, old_string: $o, new_string: $n, replace_all: $a}, cwd: $c}'
}

# write_input <path> <content> [cwd]: the input of a Write call.
write_input() {
  local path=$1 content=$2 cwd=${3:-$FX}
  jq -cn --arg p "$path" --arg t "$content" --arg c "$cwd" \
    '{session_id: "s", hook_event_name: "PreToolUse", tool_name: "Write",
      tool_input: {file_path: $p, content: $t}, cwd: $c}'
}

# multi_input <path> <edits as JSON> [cwd]: the input of a MultiEdit call.
multi_input() {
  local path=$1 edits=$2 cwd=${3:-$FX}
  jq -cn --arg p "$path" --argjson e "$edits" --arg c "$cwd" \
    '{session_id: "s", hook_event_name: "PreToolUse", tool_name: "MultiEdit",
      tool_input: {file_path: $p, edits: $e}, cwd: $c}'
}

# one_edit <old> <new>: a MultiEdit element.
one_edit() {
  jq -cn --arg o "$1" --arg n "$2" '{old_string: $o, new_string: $n}'
}

# check <name> <deny|ask|none> <reason regex> <exit code> <output>: records one result.
check() {
  local name=$1 expectation=$2 reason=$3 code=$4 output=$5 ok=0
  if [[ $code -eq 0 && $output != *allow* ]]; then
    case $expectation in
    deny | ask)
      if jq -e --arg decision "$expectation" --arg pattern "$reason" '
          .hookSpecificOutput.hookEventName == "PreToolUse"
          and .hookSpecificOutput.permissionDecision == $decision
          and (.hookSpecificOutput.permissionDecisionReason | test($pattern))' >/dev/null 2>&1 <<<"$output"; then
        ok=1
      fi
      ;;
    none) [[ -z $output ]] && ok=1 ;;
    esac
  fi
  if [[ $ok -eq 1 ]]; then
    passed=$((passed + 1))
    echo "ok   - $name"
  else
    failed=$((failed + 1))
    echo "FAIL - $name (exit $code, expected exit 0 and $expectation; reason pattern: $reason)"
    while IFS= read -r line; do
      echo "       | $line"
    done <<<"$output"
  fi
}

# The tools that the hook runs, and the same without jq or without tr.
TOOLS="$TMP/tools"
NO_JQ="$TMP/no-jq"
NO_TR="$TMP/no-tr"
link_tools "$TOOLS" awk cat cmp env jq mkdir mktemp readlink rm sort tr
link_tools "$NO_JQ" cat readlink tr
link_tools "$NO_TR" cat jq readlink

# run_case <name> <deny|ask|none> <reason regex> <input JSON> [VAR=value ...]: starts the hook with an explicit allowlist
# of variables (the Build Rules of .claude/CLAUDE.md), and the variables of the case after them.
run_case() {
  local name=$1 expectation=$2 reason=$3 input=$4
  shift 4
  local output code=0
  output=$(env -i PATH="$TOOLS" HOME="$TMP/home" TMPDIR="$TMP/tmp" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
    "$@" "$BASH_BIN" "$HOOK" <<<"$input" 2>/dev/null) || code=$?
  check "$name" "$expectation" "$reason" "$code" "$output"
}

WHERE_PROJECT='project: \.planning/PROJECT\.md'
WHERE_SKILLS='skills: the description .* SKILL\.md'
TEACHING='generate-claude-md.*routing line'

# --- edits inside and outside the managed sections --------------------------------------------------------------------

run_case "an edit of hand text before the sections gives no decision" none '' \
  "$(edit_input "$MAIN" "Hand text first." "Hand text edited.")"
run_case "an edit of hand text after the sections gives no decision" none '' \
  "$(edit_input "$MAIN" "Hand text last." "Hand text edited.")"
run_case "an edit inside a section body is denied and names the section, its place and the way to regenerate" deny \
  "section project in .*$WHERE_PROJECT.*$TEACHING" \
  "$(edit_input "$MAIN" "Generated project text." "Generated project text. Plus a rule.")"
run_case "an edit inside the skills section points to the description of the skill" deny \
  "section skills in .*$WHERE_SKILLS.*$TEACHING" \
  "$(edit_input "$MAIN" "| alpha | Does alpha things. |" $'| alpha | Does alpha things. |\n| beta | Routing line. |')"
run_case "the reason names the regeneration command and the claude-md lint step" deny \
  'claude-md lint step.*node \.claude/gsd-core/bin/gsd-tools\.cjs generate-claude-md' \
  "$(edit_input "$MAIN" "Generated project text." "Changed.")"
run_case "an edit of the source value of a start marker is denied" deny "section project in " \
  "$(edit_input "$MAIN" "source:PROJECT.md" "source:OTHER.md")"
run_case "an edit that removes an end marker is denied because the markers break, naming the line" deny \
  'break the markers.*line 12: section skills starts inside section project, which started on line 5' \
  "$(edit_input "$MAIN" $'<!-- GSD:project-end -->\n' "")"
run_case "an edit that adds a marker pair of a new name is denied as not a section of generate-claude-md" deny \
  "section newthing in .*newthing: not a section of generate-claude-md" \
  "$(edit_input "$MAIN" "Hand text last." $'Hand text last.\n<!-- GSD:newthing-start -->\nx\n<!-- GSD:newthing-end -->')"
run_case "an edit of the prose line that mentions a marker inside a sentence gives no decision" none '' \
  "$(edit_input "$MAIN" "is mentioned inside a sentence here" "is mentioned in a sentence")"
run_case "an edit that changes two sections names both" deny "sections profile, project in |sections project, profile in " \
  "$(multi_input "$MAIN" "[$(one_edit "Generated project text." "A."), $(one_edit "Profile not yet configured." "B.")]")"

# --- Write ----------------------------------------------------------------------------------------------------------

run_case "a Write that keeps every section and changes hand text gives no decision" none '' \
  "$(write_input "$MAIN" "${MAIN_TEXT/Hand text first./Hand text edited.}")"
run_case "a Write that changes a section is denied" deny "section skills in .*$WHERE_SKILLS" \
  "$(write_input "$MAIN" "${MAIN_TEXT/alpha/beta}")"
run_case "a Write that creates a missing CLAUDE.md with a marker pair is denied" deny "section profile in " \
  "$(write_input "$FX/new/CLAUDE.md" $'<!-- GSD:profile-start -->\nx\n<!-- GSD:profile-end -->\n')"
run_case "a Write that creates a missing CLAUDE.md without markers gives no decision" none '' \
  "$(write_input "$FX/new/CLAUDE.md" $'# New\n\nHand text.\n')"
run_case "a Write that drops every section is denied and names all of them" deny \
  "sections profile, project, skills in " \
  "$(write_input "$MAIN" "# Project notes
")"

# --- MultiEdit ------------------------------------------------------------------------------------------------------

run_case "MultiEdit applies its edits in order: the second matches only after the first and nothing changes" none '' \
  "$(multi_input "$MAIN" "[$(one_edit "Hand text first." "Hand text FIRST."), $(one_edit "text FIRST." "text first.")]")"
run_case "MultiEdit with two edits outside the sections gives no decision" none '' \
  "$(multi_input "$MAIN" "[$(one_edit "Hand text first." "A."), $(one_edit "Hand text last." "B.")]")"
run_case "MultiEdit with an outside edit and an inside edit is denied" deny "section skills in .*$WHERE_SKILLS" \
  "$(multi_input "$MAIN" "[$(one_edit "Hand text first." "A."), $(one_edit "Does alpha things." "Does more.")]")"
run_case "MultiEdit whose later edit is not found asks" ask 'cannot compute' \
  "$(multi_input "$MAIN" "[$(one_edit "Hand text first." "A."), $(one_edit "does not occur anywhere" "B.")]")"

# --- replace_all ----------------------------------------------------------------------------------------------------

run_case "replace_all of a word that occurs inside and outside a section is denied" deny "section project in " \
  "$(edit_input "$MAIN" "text" "words" true)"
run_case "replace_all of a word only in hand text gives no decision" none '' \
  "$(edit_input "$MAIN" "Hand" "Manual" true)"

# --- an edit whose result the hook cannot compute --------------------------------------------------------------------

run_case "an old_string that is not found asks on a file with markers" ask 'cannot compute' \
  "$(edit_input "$MAIN" "does not occur anywhere" "x")"
run_case "an old_string found twice without replace_all asks on a file with markers" ask 'cannot compute' \
  "$(edit_input "$MAIN" "text" "words")"
run_case "an empty old_string asks on a file with markers" ask 'cannot compute' "$(edit_input "$MAIN" "" "x")"
run_case "an old_string that is not found gives no decision on a CLAUDE.md without markers" none '' \
  "$(edit_input "$FX/docs/CLAUDE.md" "does not occur anywhere" "x")"
run_case "an empty old_string gives no decision on a CLAUDE.md without markers" none '' \
  "$(edit_input "$FX/docs/CLAUDE.md" "" "x")"
run_case "an empty old_string creates a missing file from new_string, without markers" none '' \
  "$(edit_input "$FX/new/CLAUDE.md" "" $'# New\n')"
run_case "an empty old_string creates a missing file from new_string, with a marker pair" deny "section profile in " \
  "$(edit_input "$FX/new/CLAUDE.md" "" $'<!-- GSD:profile-start -->\nx\n<!-- GSD:profile-end -->\n')"
run_case "a missing new_string asks" ask 'missing or mistyped' \
  "$(jq -cn --arg p "$MAIN" '{tool_name: "Edit", tool_input: {file_path: $p, old_string: "Hand text first."}, cwd: "/"}')"
run_case "a replace_all that is not a boolean asks" ask 'missing or mistyped' \
  "$(jq -cn --arg p "$MAIN" \
    '{tool_name: "Edit", tool_input: {file_path: $p, old_string: "a", new_string: "b", replace_all: "yes"}, cwd: "/"}')"
run_case "a Write whose content is not a string asks" ask 'missing or mistyped' \
  "$(jq -cn --arg p "$MAIN" '{tool_name: "Write", tool_input: {file_path: $p, content: 7}, cwd: "/"}')"
run_case "a MultiEdit whose edits are not a list asks" ask 'missing or mistyped' \
  "$(jq -cn --arg p "$MAIN" '{tool_name: "MultiEdit", tool_input: {file_path: $p, edits: "x"}, cwd: "/"}')"
run_case "a file whose markers are malformed asks and names the line" ask 'malformed.*line 3: section skills has no end marker' \
  "$(edit_input "$FX/broken/CLAUDE.md" "# Broken" "# Fixed")"

# --- which files the hook looks at ----------------------------------------------------------------------------------

run_case "a file that is not named CLAUDE.md gives no decision even when the edit changes marker text" none '' \
  "$(edit_input "$FX/docs/readme.md" "Looks generated" "Changed")"
run_case "another tool gives no decision" none '' \
  "$(jq -cn --arg p "$MAIN" '{tool_name: "NotebookEdit", tool_input: {notebook_path: $p, new_source: "x"}, cwd: "/"}')"
run_case "a relative path is resolved against the cwd" deny "section project in " \
  "$(edit_input ".claude/CLAUDE.md" "Generated project text." "Changed." false "$FX")"
run_case "a bare file name is resolved against the cwd" deny "section project in " \
  "$(edit_input "CLAUDE.md" "Generated project text." "Changed." false "$FX/.claude")"
run_case "a different case spelling of the name is denied" deny "section project in " \
  "$(edit_input "$FX/sub/Claude.md" "Generated project text." "Changed.")"
run_case "a symbolic link with another name that points to CLAUDE.md is denied" deny "section project in " \
  "$(edit_input "$FX/AGENTS.md" "Generated project text." "Changed.")"
run_case "a CLAUDE.md inside an agent worktree is denied" deny "section project in " \
  "$(edit_input "$FX/.claude/worktrees/agent-x/.claude/CLAUDE.md" "Generated project text." "Changed.")"
run_case "a path that holds a double quote still gives valid JSON" deny 'q"uote/CLAUDE\.md' \
  "$(edit_input "$FX/q\"uote/CLAUDE.md" "Generated project text." "Changed.")"

# --- input the hook cannot use -----------------------------------------------------------------------------------------

run_case "a directory named CLAUDE.md asks" ask 'not a regular readable file' \
  "$(edit_input "$FX/dir/CLAUDE.md" "x" "y")"
run_case "a symbolic link loop asks" ask 'cannot be resolved' "$(edit_input "$FX/loop/CLAUDE.md" "x" "y")"
run_case "input that is not JSON asks" ask 'not a JSON object' '{"tool_name": "Edit", '
run_case "a JSON array instead of an object asks" ask 'not a JSON object' '[1, 2]'
run_case "a tool name that is not a string asks" ask 'not a usable string' '{"tool_name": 7}'
run_case "a missing file path asks" ask 'names no file path' \
  '{"tool_name": "Write", "tool_input": {"content": "x"}, "cwd": "/"}'
run_case "a file path that is not a string asks" ask 'not a usable string' \
  '{"tool_name": "Write", "tool_input": {"file_path": 7}, "cwd": "/"}'
run_case "a file path with a NUL byte asks" ask 'not a usable string' \
  '{"tool_name": "Write", "tool_input": {"file_path": "/a\u0000b"}, "cwd": "/"}'
run_case "a relative file path without a cwd asks" ask 'no absolute cwd' \
  '{"tool_name": "Write", "tool_input": {"file_path": "CLAUDE.md", "content": "x"}}'
run_case "a relative file path with a relative cwd asks" ask 'no absolute cwd' \
  '{"tool_name": "Write", "tool_input": {"file_path": "CLAUDE.md", "content": "x"}, "cwd": "sub"}'

# A PATH without jq: the hook still answers, with the fixed text. A PATH without tr: the hook cannot fold the file name.
run_case "without jq the hook asks with the fixed reason" ask 'could not finish its check' \
  "$(edit_input "$MAIN" "Hand text first." "x")" PATH="$NO_JQ"
run_case "without tr the hook asks because it cannot fold the file name" ask 'file name' \
  "$(edit_input "$MAIN" "Hand text first." "x")" PATH="$NO_TR"

# A copy of the hook that exits right after it installs its fail-closed trap: an undecided exit becomes an ask.
UNDECIDED="$TMP/undecided/deny-claude-md-managed-edit.sh"
mkdir -p "$TMP/undecided"
cp "$SCRIPT_DIR/hook-protocol.sh" "$SCRIPT_DIR/hook-paths.sh" "$TMP/undecided/"
awk '{ print } /^install_fail_closed$/ { print "exit 3" }' "$HOOK" >"$UNDECIDED" 2>/dev/null || : >"$UNDECIDED"
undecided_output=$(env -i PATH="$TOOLS" HOME="$TMP/home" TMPDIR="$TMP/tmp" "$BASH_BIN" "$UNDECIDED" \
  <<<"$(edit_input "$MAIN" "Hand text first." "x")" 2>/dev/null) && undecided_code=0 || undecided_code=$?
check "a copy that exits early asks and names the status" ask 'exit status 3' "$undecided_code" "$undecided_output"

# --- the shared library -------------------------------------------------------------------------------------------------

# copy_case <name> <deny|ask|none> <reason regex> <copy of the hook> <input JSON>: run_case for a copy of the hook, which
# finds its library beside its own directory.
copy_case() {
  local name=$1 expectation=$2 reason=$3 copy=$4 input=$5 output code=0
  output=$(env -i PATH="$TOOLS" HOME="$TMP/home" TMPDIR="$TMP/tmp" "$BASH_BIN" "$copy" <<<"$input" 2>/dev/null) ||
    code=$?
  check "$name" "$expectation" "$reason" "$code" "$output"
}

LONELY="$TMP/lonely/governance/deny-claude-md-managed-edit.sh"
EMPTY_LIB="$TMP/empty-lib/governance/deny-claude-md-managed-edit.sh"
mkdir -p "${LONELY%/*}" "${EMPTY_LIB%/*}" "$TMP/empty-lib/lib"
cp "$HOOK" "$LONELY"
cp "$HOOK" "$EMPTY_LIB"
cp "$SCRIPT_DIR/hook-protocol.sh" "$SCRIPT_DIR/hook-paths.sh" "${LONELY%/*}/"
cp "$SCRIPT_DIR/hook-protocol.sh" "$SCRIPT_DIR/hook-paths.sh" "${EMPTY_LIB%/*}/"
: >"$TMP/empty-lib/lib/claude-md-sections.sh"
cp "$ROOT/scripts/lib/gsd.sh" "$TMP/empty-lib/lib/"
INSIDE=$(edit_input "$MAIN" "Generated project text." "Changed.")

copy_case "a copy without the shared library asks for an edit inside a section" ask \
  'scripts/lib/claude-md-sections\.sh' "$LONELY" "$INSIDE"
copy_case "a copy without the shared library gives no decision for a file not named CLAUDE.md" none '' \
  "$LONELY" "$(edit_input "$FX/docs/readme.md" "Looks generated" "Changed")"
copy_case "a copy with an empty shared library asks for an edit inside a section" ask \
  'scripts/lib/claude-md-sections\.sh' "$EMPTY_LIB" "$INSIDE"

# awk exits 0 on an empty program, which would read as a file without managed text on both sides.
EMPTY_PROGRAM="$TMP/empty-program/governance/deny-claude-md-managed-edit.sh"
mkdir -p "${EMPTY_PROGRAM%/*}" "$TMP/empty-program/lib"
cp "$HOOK" "$EMPTY_PROGRAM"
cp "$SCRIPT_DIR/hook-protocol.sh" "$SCRIPT_DIR/hook-paths.sh" "${EMPTY_PROGRAM%/*}/"
{
  cat "$ROOT/scripts/lib/claude-md-sections.sh"
  echo 'claude_md_split_program() { :; }'
} >"$TMP/empty-program/lib/claude-md-sections.sh"
cp "$ROOT/scripts/lib/gsd.sh" "$TMP/empty-program/lib/"
copy_case "a copy whose shared library has an empty splitter program asks for an edit inside a section" ask \
  'scripts/lib/claude-md-sections\.sh' "$EMPTY_PROGRAM" "$INSIDE"

NO_GSD="$TMP/no-gsd/governance/deny-claude-md-managed-edit.sh"
mkdir -p "${NO_GSD%/*}" "$TMP/no-gsd/lib"
cp "$HOOK" "$NO_GSD"
cp "$SCRIPT_DIR/hook-protocol.sh" "$SCRIPT_DIR/hook-paths.sh" "${NO_GSD%/*}/"
cp "$ROOT/scripts/lib/claude-md-sections.sh" "$TMP/no-gsd/lib/"
copy_case "a copy without scripts/lib/gsd.sh asks for an edit inside a section" ask 'scripts/lib/gsd\.sh' \
  "$NO_GSD" "$INSIDE"
copy_case "a copy without scripts/lib/gsd.sh gives no decision for a file not named CLAUDE.md" none '' \
  "$NO_GSD" "$(edit_input "$FX/docs/readme.md" "Looks generated" "Changed")"

# The hook alone, without the shared files beside it: the whole fixed answer of its copy.
NO_PROTOCOL="$TMP/no-protocol/governance/deny-claude-md-managed-edit.sh"
mkdir -p "${NO_PROTOCOL%/*}"
cp "$HOOK" "$NO_PROTOCOL"
FIXED_ASK='^CLAUDE\.md guard \(ADR-0028\): the hook could not load its shared scripts, so it asks\. '
FIXED_ASK+='Confirm that this call does not change the text between the GSD markers of a CLAUDE\.md\.$'
copy_case "a copy without the hook protocol asks with the fixed answer" ask "$FIXED_ASK" "$NO_PROTOCOL" "$INSIDE"

# --- a NUL byte ---------------------------------------------------------------------------------------------------------

run_case "a Write that changes a section only after a NUL byte asks" ask 'NUL byte' \
  "$(write_input "$MAIN" "$MAIN_TEXT" |
    jq -c '.tool_input.content |= sub("Generated project text[.]"; "Generated project text.\u0000x")')"
run_case "a current file with a NUL byte asks" ask 'NUL byte' \
  "$(edit_input "$FX/nul/CLAUDE.md" "Hand text." "Hand text edited.")"
run_case "a Write that drops the text after a NUL byte of a current section asks" ask 'NUL byte' \
  "$(write_input "$FX/nul/CLAUDE.md" \
    $'# Nul\n\n<!-- GSD:project-start -->\nGenerated\n<!-- GSD:project-end -->\n\nHand text.\n')"

# --- the hook's temporary directory -------------------------------------------------------------------------------------

leftovers=("$TMP/tmp"/claude-md-guard.*)
if [[ ! -e ${leftovers[0]} ]]; then
  passed=$((passed + 1))
  echo "ok   - no case leaves a temporary directory of the hook behind"
else
  failed=$((failed + 1))
  echo "FAIL - a case left a temporary directory of the hook behind: ${leftovers[*]}"
fi

# --- the registration in .claude/settings.json -------------------------------------------------------------------------

script_arg="\${CLAUDE_PROJECT_DIR}/scripts/governance/deny-claude-md-managed-edit.sh"
registration=$(jq -r --arg script "$script_arg" '
  [.hooks.PreToolUse[] | select(any(.hooks[]?; ((.args // []) | index($script)) != null))] as $groups
  | ($groups | length) == 1
    and $groups[0].matcher == "Edit|Write|MultiEdit"
    and ($groups[0].hooks | length) == 1
    and $groups[0].hooks[0] == {type: "command", command: "bash", args: [$script], timeout: 30, onFailure: "block"}
    and ((.disableAllHooks // false) != true)' "$SETTINGS" 2>/dev/null) || registration=error
if [[ $registration == true ]]; then
  passed=$((passed + 1))
  echo "ok   - .claude/settings.json registers the hook once, for Edit|Write|MultiEdit, with the usual handler fields"
else
  failed=$((failed + 1))
  echo "FAIL - .claude/settings.json does not register the hook exactly once as required (got: $registration)"
fi

# --- the fixture is untouched ------------------------------------------------------------------------------------------

if [[ $(fixture_hashes) == "$HASHES_BEFORE" ]]; then
  passed=$((passed + 1))
  echo "ok   - no case changed a fixture file"
else
  failed=$((failed + 1))
  echo "FAIL - a case changed a fixture file"
fi

echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
