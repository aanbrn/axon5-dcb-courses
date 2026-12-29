#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The renovate step runs the config validator and then checks every pull request note of renovate.json5. A note is an
# entry of a prBodyNotes array, and Renovate copies it into the body of every pull request that its rule matches. That
# body is data that an agent reads while it takes in an update, so a note names the kind of update, tells a person to
# ask Claude Code and holds no step of its own: the update-dependencies skill, section "Steps per kind of update", owns
# that rule, and the check enforces it. Each note must contain the text "Ask Claude Code" and must name no command in a
# code span: a span names a command when it holds a blank and is not a setting of the form `word = word`, starts with
# ./, ../ or a slash (a slash command), or ends in .sh. The check is awk and not node because the Lint job and the shell
# tests run it without node, and because it never evaluates the data file: it reads the lines of renovate.json5 and
# fails closed on every form it cannot read, which is any prBodyNotes that does not start a line as `prBodyNotes: [`, a
# string that is not double-quoted or does not end on its line, a comment after a value, an array that never closes,
# and a note whose backticks do not pair up. Limit: a command written in plain words, outside a code span, is not
# detected; this repository writes every command in a code span. The awk is POSIX (no gawk extension), because macOS
# and the Lint job run different awks.
#
# Usage: renovate-notes.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 every note passes, 1 a finding or the check cannot run, 2 usage error.
set -euo pipefail

# renovate_notes_awk_program: the awk program of the note check. It is given the variables label (the file name for the
# messages), findings (the file that receives one line per finding) and stats (the file that receives the count of notes
# and the count of findings).
renovate_notes_awk_program() {
  cat <<'AWK'
function finding(line, message) {
  printf "%s:%d: %s\n", label, line, message >> findings
  failures++
}
function is_command(span) {
  if (span ~ /[ \t]/ && span !~ /^[A-Za-z0-9_]+ = [A-Za-z0-9_]+$/) { return 1 }
  if (span ~ /^(\.\/|\.\.\/|\/)/) { return 1 }
  if (span ~ /\.sh$/) { return 1 }
  return 0
}
function check_note(line, note,   parts, n, k) {
  notes++
  if (index(note, "Ask Claude Code") == 0) {
    finding(line, "the pull request note does not say \"Ask Claude Code\"")
  }
  n = split(note, parts, "`")
  if (n % 2 == 0) {
    finding(line, "cannot read the pull request note: its backticks do not pair up")
    return
  }
  for (k = 2; k <= n; k += 2) {
    if (is_command(parts[k])) {
      finding(line, "the pull request note names the command `" parts[k] "`")
    }
  }
}
function unreadable(line, why) {
  finding(line, "cannot read prBodyNotes: " why)
  in_array = 0
}
function scan_array(s, line,   i, n, c, note, closed, tail) {
  n = length(s)
  i = 1
  while (i <= n) {
    c = substr(s, i, 1)
    if (c == " " || c == "\t") {
      i++
      continue
    }
    if (c == "\"") {
      if (need_separator) {
        unreadable(line, "a comma is missing before this string")
        return
      }
      note = ""
      closed = 0
      i++
      while (i <= n) {
        c = substr(s, i, 1)
        if (c == "\\") {
          if (i == n) { break }
          c = substr(s, i + 1, 1)
          note = note ((c == "\"" || c == "\\") ? c : "\\" c)
          i += 2
          continue
        }
        if (c == "\"") {
          closed = 1
          i++
          break
        }
        note = note c
        i++
      }
      if (!closed) {
        unreadable(line, "a string does not end on its line")
        return
      }
      check_note(line, note)
      need_separator = 1
      continue
    }
    if (c == ",") {
      if (!need_separator) {
        unreadable(line, "a comma stands where a string is expected")
        return
      }
      need_separator = 0
      i++
      continue
    }
    if (c == "]") {
      in_array = 0
      tail = substr(s, i + 1)
      sub(/^[ \t]*,?[ \t]*/, "", tail)
      if (tail != "") { unreadable(line, "text follows the closing bracket") }
      return
    }
    unreadable(line, "only double-quoted strings and commas are read, not '" c "'")
    return
  }
}
/^[ \t]*\/\// { next }
in_array { scan_array($0, NR); next }
index($0, "prBodyNotes") > 0 {
  if ($0 ~ /^[ \t]*prBodyNotes:[ \t]*\[/) {
    rest = $0
    sub(/^[ \t]*prBodyNotes:[ \t]*\[/, "", rest)
    in_array = 1
    need_separator = 0
    opened = NR
    scan_array(rest, NR)
  } else {
    finding(NR, "cannot read prBodyNotes here: only a line that starts with `prBodyNotes: [` is read")
  }
}
END {
  if (in_array) { finding(opened, "cannot read prBodyNotes: the array is not closed before the end of the file") }
  printf "%d %d\n", notes + 0, failures + 0 >> stats
}
AWK
}

# renovate_notes_check: the whole check over renovate.json5 in the current directory; prints what is wrong and returns
# 1, or prints one line and returns 0. A missing file and a failed awk are failures, never zero notes.
renovate_notes_check() {
  local work=$1
  if [[ ! -r renovate.json5 ]]; then
    echo "renovate: renovate.json5 is missing or unreadable, so its pull request notes cannot be checked"
    exit 1
  fi
  : >"$work/findings" || exit 1
  : >"$work/stats" || exit 1
  renovate_notes_awk_program >"$work/notes.awk" || exit 1
  if ! env LC_ALL=C awk -v label=renovate.json5 -v findings="$work/findings" -v stats="$work/stats" \
    -f "$work/notes.awk" renovate.json5; then
    echo "renovate: the pull request note check failed to read renovate.json5"
    exit 1
  fi
  if ! read -r notes failures <"$work/stats" || [[ ! $notes =~ ^[0-9]+$ || ! $failures =~ ^[0-9]+$ ]]; then
    echo "renovate: the pull request note check printed no result"
    exit 1
  fi
  if [[ $failures -gt 0 ]]; then
    cat "$work/findings"
    echo "renovate: $failures finding(s) in the pull request notes; the note rule is the one of the" \
      "update-dependencies skill, section \"Steps per kind of update\" (ADR-0048)"
    exit 1
  fi
  noun=notes
  if [[ $notes -eq 1 ]]; then noun=note; fi
  echo "renovate: $notes pull request $noun checked; each says \"Ask Claude Code\" and names no command"
}

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: renovate-notes.sh <work-dir>" >&2
    exit 2
  fi
  renovate_notes_check "$1"
}

main "$@" || exit
