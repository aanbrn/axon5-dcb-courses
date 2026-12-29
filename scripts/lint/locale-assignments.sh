#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The shellcheck step runs shellcheck and then this check, because shellcheck has no such rule: no tracked shell script
# makes bash go back to the default locale. Four forms do that:
#   LC_ALL=C sort file   LC_ALL or LANG directly before a command
#   local LC_ALL=C       declare and typeset too, because the variable ends with its function
#   unset LC_ALL
#   export LC_ALL=       an empty value, without export too
# UPSTREAM: UP-0038 in a subshell, bash 5 on macOS can crash when it goes back to the default locale.
# Write `env LC_ALL=C sort file` or `env -u LC_ALL sort file` instead, or export the variable near the top of the
# script, which a builtin such as read needs. The check reads the text of the scripts, because the crash is rare and
# happens on macOS only. It knows neither quotes nor subshells, so it errs in both directions:
#   It misses a form at the start of a string, as in bash -c 'LC_ALL=C sort file', a form after another variable whose
#   value holds a blank or a parenthesis, a value that is empty only at run time, and unusual spellings, such as a form
#   behind a redirection, behind command, builtin or time -p, or with += in place of the equals sign.
#   It reports a form that cannot crash, such as one outside a subshell, because the caller of a script or a function
#   can add the subshell. It also reports text that is no such form, in a string or in a comment behind code, and an
#   assignment with a redirection, as in LC_ALL=C >file.
#
# Usage: locale-assignments.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 no script has a form, 1 a finding or the check cannot run, 2 usage error.
set -euo pipefail

# locale_assignments_awk_program: the awk program of the check. It joins continued lines, skips comment lines and prints
# `<file>:<line>: <text>` for a form that stands where a command starts. A word list in parentheses after an equals sign
# is an array and no command.
locale_assignments_awk_program() {
  cat <<'AWK'
BEGIN {
  start = "(^|[;&|{!)]|(^|[^=])[(]|(^|[^A-Za-z0-9_-])(if|then|else|elif|do|while|until|time)[ \t])[ \t]*"
  others = "([A-Za-z_][A-Za-z0-9_]*=[^ \t(]*[ \t]+)*"
  before_command = "(LC_ALL|LANG)=[^ \t;|&)]*[ \t]+[^ \t#;|&)]"
  scoped_or_unset = "(local|declare|typeset|unset)[ \t]([^;|&(]*[ \t])?(LC_ALL|LANG)([= \t;|&)]|$)"
  empty = "(export[ \t]([^;|&(]*[ \t])?)?(LC_ALL|LANG)=(\"\"|'')?([ \t;|&)]|$)"
  form = start others "(" before_command "|" scoped_or_unset "|" empty ")"
}
FNR == 1 { text = "" }
text == "" && /^[ \t]*#/ { next }
{
  if (text == "") { line = FNR }
  text = text $0
  if (sub(/\\$/, " ", text)) { next }
  if (text ~ form) { printf "%s:%d: %s\n", FILENAME, line, text }
  text = ""
}
AWK
}

# locale_assignments_check <work directory>: prints the findings, returns 1 when there is one or a file cannot be read.
locale_assignments_check() {
  local work=$1
  locale_assignments_awk_program >"$work/program.awk" || return 1
  git ls-files -z -- '*.sh' >"$work/files" || return 1
  xargs -0 -r awk -f "$work/program.awk" <"$work/files" >"$work/findings" || return 1
  if [[ ! -s $work/findings ]]; then return 0; fi
  cat "$work/findings"
  echo "locale-assignments: write env LC_ALL=C <command>, or export the variable near the top of the script (UP-0038)"
  return 1
}

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: locale-assignments.sh <work-dir>" >&2
    exit 2
  fi
  locale_assignments_check "$1"
}

main "$@" || exit
