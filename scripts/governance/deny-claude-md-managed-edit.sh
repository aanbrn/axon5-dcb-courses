#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Claude Code PreToolUse hook for Edit, Write and MultiEdit that guards the generated sections of a CLAUDE.md (ADR-0028).
#
# The text between the GSD markers of a CLAUDE.md (a line `<!-- GSD:<name>-start ... -->` up to the line
# `<!-- GSD:<name>-end -->`) is written only by `generate-claude-md`, and the `claude-md` step of scripts/lint.sh fails on
# any other text there. That step runs at the next lint, after the edit. This hook acts at the edit: it computes the text
# of the file as the call would leave it, compares the managed sections before and after, and
#   - denies the call when a section changes, appears or disappears, or when the result has broken markers, and says
#     where the text belongs, so the agent learns the right place instead of retrying;
#   - asks the author when it cannot tell what the call does: the current file has malformed markers, an `old_string` is
#     empty, missing, not found or found more than once without `replace_all` on a file that holds a marker line, the
#     tool input has a missing or mistyped field, or anything else goes wrong (an undecided exit asks as well);
#   - says nothing for any other call, so an edit outside the markers, an edit of a file that is not named CLAUDE.md and
#     an edit of a CLAUDE.md without markers go through the normal permission flow.
# It never answers allow, and it exits 0 in every case; the registration in .claude/settings.json sets onFailure to
# block, so a hook that cannot start stops the edit instead of letting it through.
#
# A file counts as a CLAUDE.md when the base name of the path as written, or of the path after its final symbolic links
# are followed, is claude.md in any ASCII case. The hook acts in every worktree. It does not see a write made from a
# shell; the `claude-md` lint step catches that one.
#
# It does not source hook-common.sh, whose answers speak of governed paths. It has its own small protocol of the same
# shape: a decided flag, a fixed JSON ask for when jq is missing, and an EXIT trap that turns an undecided exit into an
# ask. It does source scripts/lib/claude-md-sections.sh, which holds the section table that scripts/lint.sh reads too,
# only for a file named CLAUDE.md, and asks when it cannot load or use that file. Everything runs under bash 3.2, the
# bash macOS ships, and jq 1.7, the jq that macOS ships.
set -uo pipefail
export LC_ALL=C
unset CDPATH

# Set by answer and no_decision, read by the EXIT trap.
DECIDED=0

# The answer when jq, which writes the JSON, is unavailable or fails. It is a fixed string, so it needs no escaping.
STATIC_ASK='{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"ask",'
STATIC_ASK+='"permissionDecisionReason":"CLAUDE.md guard (ADR-0028): the hook could not finish its check, so it asks. '
STATIC_ASK+='Confirm that this call does not change the text between the GSD markers of a CLAUDE.md."}}'
readonly STATIC_ASK
readonly REASON_PREFIX='CLAUDE.md guard (ADR-0028): '
# The most symbolic links followed for one path before the hook gives up and asks.
readonly MAX_LINK_HOPS=40

# answer <ask|deny> <reason>: prints one JSON object with the decision and the reason, and exits 0.
answer() {
  DECIDED=1
  if command -v jq >/dev/null 2>&1 &&
    jq -cn --arg decision "$1" --arg reason "$REASON_PREFIX$2" \
      '{hookSpecificOutput: {hookEventName: "PreToolUse", permissionDecision: $decision,
        permissionDecisionReason: $reason}}' 2>/dev/null; then
    exit 0
  fi
  printf '%s\n' "$STATIC_ASK"
  exit 0
}

ask() {
  answer ask "$1"
}

deny() {
  answer deny "$1"
}

# no_decision: leaves the call to the normal permission flow and exits 0.
no_decision() {
  DECIDED=1
  exit 0
}

# Every exit that did not go through answer or no_decision, such as an unset variable or a failing command, becomes an
# ask. The handler is a trap string, because shellcheck reads a trap function that a script's final exit follows as unused.
trap 'EXIT_STATUS=$?
  if [[ $DECIDED -eq 0 ]]; then
    ask "the hook stopped before it decided (exit status $EXIT_STATUS), so it asks. Confirm that this call does not change \
the text between the GSD markers of a CLAUDE.md."
  fi' EXIT

# The jq filter behind input_string: an absent or null value reads as the empty string, any other non-string value and
# a string with a NUL byte fail, and a sentinel protects trailing newlines from the command substitution.
readonly STRING_FILTER='// "" | if type == "string" and ((explode | any(. == 0)) | not) then . + "x"
  else error("unusable") end'

# input_string <variable> <jq path>: stores the string at the path of HOOK_INPUT, or the empty string when the path is
# absent or null. Any other value, and a string that holds a NUL byte, fails.
input_string() {
  local __value
  __value=$(jq -r "($2) $STRING_FILTER" 2>/dev/null <<<"$HOOK_INPUT") || return 1
  printf -v "$1" '%s' "${__value%x}"
}

# resolve_links <absolute path>: stores in TARGET the path with its final symbolic links followed, relative targets
# against the directory of the link. Fails when the links do not settle within MAX_LINK_HOPS.
resolve_links() {
  local path=$1 hops=0 target
  while [[ -L $path ]]; do
    hops=$((hops + 1))
    [[ $hops -le $MAX_LINK_HOPS ]] || return 1
    target=$(readlink -- "$path") || return 1
    case $target in
    /*) path=$target ;;
    *) path=${path%/*}/$target ;;
    esac
  done
  TARGET=$path
}

# fold <text>: the text in ASCII lower case. Fails when tr does.
fold() {
  printf '%s' "$1" | tr '[:upper:]' '[:lower:]'
}

# jq_program: the jq program that computes the verdict. Its input is the hook input; $cur is the current text of the
# file and $exists tells whether the file exists. The result is one of
#   {result: "none"}                          nothing to say
#   {result: "ask", kind, detail?}            kind malformed (the current markers are), unknown (the result is not
#                                             computable) or input (a missing or mistyped field)
#   {result: "deny", kind: "broken", detail}  the result has malformed markers
#   {result: "deny", kind: "changed", changed: [section names]}
# The sections follow the grammar of the claude-md step of scripts/lint.sh: a marker is a whole line, a section runs from
# its start line through its end line, and the same five faults are malformed.
jq_program() {
  cat <<'JQ'
def parse:
  split("\n") as $lines
  | reduce ($lines | to_entries[]) as $entry (
      {current: null, opened: 0, seen: {}, parts: {}, error: null, marks: 0};
      if .error != null then .
      else
        ($entry.key + 1) as $line
        | $entry.value as $text
        | if ($text | test("^<!-- GSD:[a-z]+-start( .*)? -->$")) then
            ($text | capture("^<!-- GSD:(?<name>[a-z]+)-start").name) as $name
            | .marks += 1
            | if .current != null then
                .error = "line \($line): section \($name) starts inside section \(.current), which started on line \(.opened) and has no end marker"
              elif (.seen | has($name)) then
                .error = "line \($line): section \($name) appears twice, first on line \(.seen[$name])"
              else
                .current = $name | .opened = $line | .seen[$name] = $line | .parts[$name] = [$text]
              end
          elif ($text | test("^<!-- GSD:[a-z]+-end -->$")) then
            ($text | capture("^<!-- GSD:(?<name>[a-z]+)-end").name) as $name
            | .marks += 1
            | if .current == null then
                .error = "line \($line): end marker of section \($name) has no start marker"
              elif .current != $name then
                .error = "line \($line): end marker of section \($name) inside section \(.current)"
              else
                .parts[$name] += [$text] | .current = null
              end
          elif .current != null then
            .parts[.current] += [$text]
          else .
          end
      end)
  | if .error == null and .current != null then
      .error = "line \(.opened): section \(.current) has no end marker"
    else .
    end
  | {error, marks, sections: (.parts | map_values(join("\n")))};

def edits_of($tool; $input):
  if $tool == "Edit" then [$input]
  elif $tool == "MultiEdit" then ($input.edits | if type == "array" then . else error("edits") end)
  else error("tool")
  end;

# One edit on the text so far. A text that is null (not computable) stays null. An empty, missing or non-string
# old_string, one that is not found, and one found more than once without replace_all leave the result unknown, except
# that an empty old_string on a missing file creates the file from new_string.
def apply_edit($edit; $exists):
  . as $text
  | if $text == null then null
    else
      ($edit | if type == "object" then . else error("edit") end) as $e
      | ($e.new_string | if type == "string" then . else error("new_string") end) as $new
      | (($e.replace_all // false) | if type == "boolean" then . else error("replace_all") end) as $all
      | $e.old_string as $old
      | if ($old | type) != "string" then null
        elif $old == "" then (if $exists == false and $text == "" then $new else null end)
        else
          ($text | split($old)) as $pieces
          | if ($pieces | length) <= 1 then null
            elif $all or ($pieces | length) == 2 then ($pieces | join($new))
            else null
            end
        end
    end;

def after_text($tool; $input; $cur; $exists):
  if $tool == "Write" then ($input.content | if type == "string" then . else error("content") end)
  else reduce edits_of($tool; $input)[] as $e ($cur; apply_edit($e; $exists))
  end;

. as $in
| $in.tool_name as $tool
| $in.tool_input as $input
| try (
    ($cur | parse) as $before
    | if $before.error != null then
        {result: "ask", kind: "malformed", detail: $before.error}
      else
        after_text($tool; $input; $cur; $exists) as $after
        | if $after == null then
            (if $before.marks > 0 then {result: "ask", kind: "unknown"} else {result: "none"} end)
          else
            ($after | parse) as $next
            | if $next.error != null then
                {result: "deny", kind: "broken", detail: $next.error}
              else
                ([($before.sections | keys[]), ($next.sections | keys[])] | unique) as $names
                | [$names[] | select($before.sections[.] != $next.sections[.])] as $changed
                | if ($changed | length) == 0 then {result: "none"}
                  else {result: "deny", kind: "changed", changed: $changed}
                  end
              end
          end
      end
  ) catch {result: "ask", kind: "input", detail: tostring}
JQ
}

command -v jq >/dev/null 2>&1 || ask "jq is not on PATH, so the hook cannot read the call."
HOOK_INPUT=$(cat) || ask "the hook could not read its input."
jq -e 'type == "object"' >/dev/null 2>&1 <<<"$HOOK_INPUT" || ask "the hook input is not a JSON object."
input_string TOOL '.tool_name' || ask "the tool name in the hook input is not a usable string."
case $TOOL in
Edit | Write | MultiEdit) ;;
*) no_decision ;;
esac

input_string FILE_PATH '.tool_input.file_path' || ask "the file path in the tool input is not a usable string."
input_string CWD '.cwd' || ask "the cwd in the hook input is not a usable string."
[[ -n $FILE_PATH ]] || ask "the tool input names no file path."
if [[ $FILE_PATH != /* ]]; then
  [[ $CWD == /* ]] || ask "the file path $FILE_PATH is relative and the hook input has no absolute cwd."
  FILE_PATH=$CWD/$FILE_PATH
fi

resolve_links "$FILE_PATH" || ask "the symbolic links of $FILE_PATH cannot be resolved (a loop, or more than \
$MAX_LINK_HOPS links)."
WRITTEN_NAME=$(fold "${FILE_PATH##*/}") || ask "the hook could not fold the file name of $FILE_PATH to lower case."
TARGET_NAME=$(fold "${TARGET##*/}") || ask "the hook could not fold the file name of $TARGET to lower case."
[[ $WRITTEN_NAME == claude.md || $TARGET_NAME == claude.md ]] || no_decision

# The section table is shared with scripts/lint.sh. It is loaded only here, so every other edit leaves above after
# reading the file name.
readonly LIBRARY=scripts/lib/claude-md-sections.sh
SCRIPT_DIR=$(cd -P -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P) || SCRIPT_DIR=''
# shellcheck source=/dev/null
if [[ -z $SCRIPT_DIR ]] || ! source "$SCRIPT_DIR/../lib/claude-md-sections.sh"; then
  ask "the hook could not load $LIBRARY, so it asks. Confirm that this $TOOL does not change the text between the GSD \
markers of $FILE_PATH."
fi

if [[ -e $TARGET ]]; then
  [[ -f $TARGET && -r $TARGET ]] || ask "$TARGET is not a regular readable file, so the hook cannot read its text."
  READ_PATH=$TARGET
  EXISTS=true
else
  READ_PATH=/dev/null
  EXISTS=false
fi

RESULT=$(jq -c --rawfile cur "$READ_PATH" --argjson exists "$EXISTS" "$(jq_program)" <<<"$HOOK_INPUT") ||
  ask "the hook could not compute the text this $TOOL would produce in $FILE_PATH."
VERDICT=$(jq -r '.result' <<<"$RESULT") || ask "the hook could not read its own verdict."
KIND=$(jq -r '.kind // ""' <<<"$RESULT") || ask "the hook could not read its own verdict."
DETAIL=$(jq -r '.detail // ""' <<<"$RESULT") || ask "the hook could not read its own verdict."

case $VERDICT in
none) no_decision ;;
ask)
  case $KIND in
  malformed)
    ask "the GSD markers of $FILE_PATH are malformed ($DETAIL), so the hook cannot tell what this $TOOL changes. \
\`mise x -- scripts/lint.sh claude-md\` shows the problem."
    ;;
  unknown)
    ask "the hook cannot compute the text this $TOOL would produce (an old_string that is empty, missing, not found or \
found more than once without replace_all), and $FILE_PATH holds GSD markers, so it asks."
    ;;
  input)
    ask "the tool input of this $TOOL has a missing or mistyped field ($DETAIL), so the hook cannot tell what it \
changes in $FILE_PATH."
    ;;
  *) ask "the hook reached an unexpected verdict ($VERDICT $KIND), so it asks." ;;
  esac
  ;;
deny)
  case $KIND in
  broken)
    deny "this $TOOL would break the markers of $FILE_PATH ($DETAIL). The text between the GSD markers is written \
only by generate-claude-md, and the claude-md lint step fails on a file whose markers are broken. Keep every marker \
line as it is. A project skill needs no routing line: the Project Skills table lists it from the description of its \
SKILL.md."
    ;;
  changed)
    SECTIONS=$(jq -r '.changed | join(", ")' <<<"$RESULT") || ask "the hook could not read its own verdict."
    COUNT=$(jq -r '.changed | length' <<<"$RESULT") || ask "the hook could not read its own verdict."
    NOUN=section
    [[ $COUNT -eq 1 ]] || NOUN=sections
    WHERE=''
    while IFS= read -r NAME; do
      PLACE=$(claude_md_where "$NAME") || ask "the hook could not use $LIBRARY, so it asks. This $TOOL changes the text \
between the GSD markers of $NOUN $SECTIONS in $FILE_PATH."
      WHERE+="${WHERE:+; }$NAME: $PLACE"
    done <<<"$(jq -r '.changed[]' <<<"$RESULT")"
    deny "this $TOOL would change the text between the GSD markers of $NOUN $SECTIONS in $FILE_PATH. That text is \
written only by generate-claude-md, and the claude-md lint step fails on any other text there. Where the text of each \
section belongs: $WHERE. To add a rule, put it outside the markers (for example in Working Rules) or change the \
source of the section, then run node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md. A project skill needs no \
routing line: the Project Skills table lists it from the description of its SKILL.md."
    ;;
  *) ask "the hook reached an unexpected verdict ($VERDICT $KIND), so it asks." ;;
  esac
  ;;
*) ask "the hook reached an unexpected verdict ($VERDICT), so it asks." ;;
esac
