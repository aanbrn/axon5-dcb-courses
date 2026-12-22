#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The claude-md-citations step. .claude/CLAUDE.md is loaded into every session, so a project skill never cites one of its
# rules or sections. ADR-0029 owns that rule and the contract of the check: what a name is, what counts as a citation and
# when the step fails. The code below reads the names from the lines of .claude/CLAUDE.md outside the GSD markers, as the
# claude-md splitter delimits them, so it keeps no list, and looks for each name in straight double quotes in every
# tracked file under .claude/skills/, paragraph by paragraph. The report prints paths, line numbers and names only, never
# file contents, and every line of it starts with the prefix of the step. The step needs no tool from mise.
#
# Usage: claude-md-citations.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 no citation, 1 a citation or the check cannot run, 2 usage error.
set -euo pipefail
export LC_ALL=C

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
readonly SCRIPT_DIR

# The generated sections of CLAUDE.md, shared with the CLAUDE.md hook. Loaded from beside the directory of this script,
# never from the linted tree. The file is tested first, because bash 3.2 under set -e ends the script inside `source`
# when it cannot open the file, before the message below.
# shellcheck source=/dev/null
if [[ ! -f $SCRIPT_DIR/../lib/claude-md-sections.sh || ! -r $SCRIPT_DIR/../lib/claude-md-sections.sh ]] ||
  ! source "$SCRIPT_DIR/../lib/claude-md-sections.sh"; then
  echo "lint: cannot load scripts/lib/claude-md-sections.sh" >&2
  exit 1
fi

# The facts about .claude/ that several checks read, loaded the same way.
# shellcheck source=/dev/null
if [[ ! -f $SCRIPT_DIR/../lib/claude-files.sh || ! -r $SCRIPT_DIR/../lib/claude-files.sh ]] ||
  ! source "$SCRIPT_DIR/../lib/claude-files.sh"; then
  echo "lint: cannot load scripts/lib/claude-files.sh" >&2
  exit 1
fi

# claude_md_citations_names_awk_program: prints the heading texts and bold openings of a Markdown text, one per line.
claude_md_citations_names_awk_program() {
  cat <<'AWK'
function emit(text) {
  sub(/^[ \t]+/, "", text)
  sub(/[ \t]+$/, "", text)
  if (text != "") print text
}
{
  line = $0
  level = 0
  while (substr(line, level + 1, 1) == "#") level++
  if (level >= 1 && level <= 6 && substr(line, level + 1, 1) ~ /^[ \t]$/) {
    text = substr(line, level + 2)
    sub(/[ \t]+$/, "", text)
    k = length(text)
    while (k > 0 && substr(text, k, 1) == "#") k--
    if (k < length(text) && (k == 0 || substr(text, k, 1) ~ /^[ \t]$/)) text = substr(text, 1, k)
    emit(text)
    next
  }
  if (substr(line, 1, 2) == "- ") line = substr(line, 3)
  if (substr(line, 1, 2) != "**") next
  rest = substr(line, 3)
  stop = index(rest, "**")
  if (stop == 0) next
  text = substr(rest, 1, stop - 1)
  if (text ~ /[.:]$/) text = substr(text, 1, length(text) - 1)
  emit(text)
}
AWK
}

# claude_md_citations_awk_program: reads the names file, then one skill file, and prints `<line>\t<name>` for every
# occurrence of a name enclosed in straight double quotes. The line is the one on which the opening quote stands.
claude_md_citations_awk_program() {
  cat <<'AWK'
function locate(pos,   k) {
  for (k = lines; k >= 1; k--) if (starts[k] <= pos) return numbers[k]
  return numbers[1]
}
function flush(   i, quoted, from, hit) {
  if (lines == 0) return
  for (i = 1; i <= count; i++) {
    quoted = "\"" names[i] "\""
    from = 1
    while ((hit = index(substr(text, from), quoted)) > 0) {
      hit += from - 1
      printf "%d\t%s\n", locate(hit), names[i]
      from = hit + length(quoted)
    }
  }
  text = ""
  lines = 0
}
FNR == NR { if ($0 != "") names[++count] = $0; next }
/^[ \t]*$/ { flush(); next }
{
  line = $0
  sub(/^[ \t]+/, "", line)
  lines++
  starts[lines] = (lines > 1) ? length(text) + 2 : 1
  numbers[lines] = FNR
  text = (lines > 1) ? text " " line : line
}
END { flush() }
AWK
}

# claude_md_citations_check <work directory>: the whole step; prints what is wrong and returns 1, or prints one line and
# returns 0.
claude_md_citations_check() {
  local work=$1 path tab line name count found=0 files=0
  tab=$(printf '\t')
  if [[ ! -f $CLAUDE_MD ]]; then
    echo "claude-md-citations: $CLAUDE_MD is missing, so the step has no names to look for"
    return 1
  fi
  mkdir "$work/sections" || return 1
  : >"$work/hand.md" || return 1
  if ! claude_md_split "$CLAUDE_MD" "$work/sections" "claude-md: $CLAUDE_MD:" "$work/hand.md"; then
    echo "claude-md-citations: cannot split $CLAUDE_MD at its GSD markers"
    return 1
  fi
  claude_md_citations_names_awk_program >"$work/names.awk" || return 1
  awk -f "$work/names.awk" "$work/hand.md" | sort -u >"$work/names" || return 1
  count=$(wc -l <"$work/names" | tr -d ' ') || return 1
  if [[ $count -eq 0 ]]; then
    echo "claude-md-citations: no section or rule name outside the GSD markers of $CLAUDE_MD, so the step would check nothing"
    return 1
  fi

  # The list is written to a file first, so that a failing git fails the step instead of giving an empty list.
  git ls-files -z -- "$CLAUDE_SKILLS_DIR" >"$work/paths" || return 1
  claude_md_citations_awk_program >"$work/citations.awk" || return 1
  while IFS= read -r -d '' path; do
    if [[ $path == *$'\n'* ]]; then
      echo "claude-md-citations: a tracked path under $CLAUDE_SKILLS_DIR holds a newline, which the step cannot report; rename the file"
      return 1
    fi
    if [[ ! -f $path || -L $path ]]; then continue; fi
    files=$((files + 1))
    awk -f "$work/citations.awk" "$work/names" "$path" | sort -t "$tab" -k1,1n -k2,2 >"$work/found" || return 1
    while IFS=$tab read -r line name; do
      echo "claude-md-citations: $path:$line: \"$name\" names a section or rule of $CLAUDE_MD"
      found=$((found + 1))
    done <"$work/found"
  done <"$work/paths"
  if [[ $found -gt 0 ]]; then
    echo "claude-md-citations: citations: $found; every session loads $CLAUDE_MD, so a skill states its own step or cites the ADR that owns the rule (ADR-0029)"
    return 1
  fi
  echo "claude-md-citations: no citation of $CLAUDE_MD in $CLAUDE_SKILLS_DIR (names: $count, files: $files)"
}

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: claude-md-citations.sh <work-dir>" >&2
    exit 2
  fi
  claude_md_citations_check "$1"
}

main "$@" || exit
