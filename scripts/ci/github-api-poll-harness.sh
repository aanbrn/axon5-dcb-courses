# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The shared setup of the tests of the scripts that wait for the GitHub API through github-api-poll.sh. Source this file
# after `set -euo pipefail`; it sets no shell option. A case runs the real script with a fake `gh`, which logs its
# arguments and replays scripted answers, and a fake `sleep`, which logs what the script would wait for. The guard
# helpers read one job or the triggers of a real workflow file.

# shellcheck source=/dev/null
source "$(dirname "${BASH_SOURCE[0]}")/../lib/tool-links.sh"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

# The PATH of a case: the fakes in bin, then the tools that the script, its helper and the fakes run.
mkdir -p "$TMP/bin"
link_tools "$TMP/tools" awk bash cat dirname jq mktemp rm

passed=0
failed=0

# --- the fakes -----------------------------------------------------------------------------------

# For call N the fake prints $FAKE_DIR/call.N.json to standard output, writes $FAKE_DIR/call.N.stderr to standard
# error when that file exists and exits with $FAKE_DIR/call.N.status (default 0). When N exceeds the number of
# scripted answers (the file $FAKE_DIR/scripted), the last scripted answer repeats. Every call logs its arguments
# as one line to $FAKE_DIR/gh.log.
cat >"$TMP/bin/gh" <<'FAKE'
#!/usr/bin/env bash
set -u
count=0
if [[ -f $FAKE_DIR/count ]]; then
  count=$(<"$FAKE_DIR/count")
fi
count=$((count + 1))
echo "$count" >"$FAKE_DIR/count"
echo "$*" >>"$FAKE_DIR/gh.log"
scripted=$(<"$FAKE_DIR/scripted")
n=$count
if ((n > scripted)); then
  n=$scripted
fi
if [[ -f $FAKE_DIR/call.$n.json ]]; then
  cat "$FAKE_DIR/call.$n.json"
fi
if [[ -f $FAKE_DIR/call.$n.stderr ]]; then
  cat "$FAKE_DIR/call.$n.stderr" >&2
fi
status=0
if [[ -f $FAKE_DIR/call.$n.status ]]; then
  status=$(<"$FAKE_DIR/call.$n.status")
fi
exit "$status"
FAKE

# Every call of the fake sleep appends one line to $FAKE_DIR/sleep.log: the number of gh calls so far and the arguments
# of the sleep.
cat >"$TMP/bin/sleep" <<'FAKE'
#!/usr/bin/env bash
set -u
count=0
if [[ -f $FAKE_DIR/count ]]; then
  count=$(<"$FAKE_DIR/count")
fi
echo "$count $*" >>"$FAKE_DIR/sleep.log"
FAKE
chmod +x "$TMP/bin/gh" "$TMP/bin/sleep"

# --- assertion helpers ---------------------------------------------------------------------------

CASE=0
FAKE_DIR=''
OUT=''
CODE=0

# expect <name> <command...>: passes when the command succeeds; a failure prints the last run's output.
expect() {
  local name=$1 line
  shift
  if "$@"; then
    passed=$((passed + 1))
    echo "ok   - $name"
  else
    failed=$((failed + 1))
    echo "FAIL - $name (exit $CODE, $(calls) call(s))"
    while IFS= read -r line; do
      echo "       | $line"
    done <<<"$OUT"
  fi
}

contains() { grep -Fq -- "$1" <<<"$OUT"; }
absent() { ! grep -Fq -- "$1" <<<"$OUT"; }
exit_code_is() { [[ $CODE -eq $1 ]]; }
calls_is() { [[ $(calls) -eq $1 ]]; }
# line_count_is <fixed-string-prefix> <count>: exactly <count> lines of the output start with the prefix.
line_count_is() { [[ $(grep -c -- "^$1" <<<"$OUT" || true) -eq $2 ]]; }
# logged_call_is <n> <text>: the n-th logged gh call is exactly the text.
logged_call_is() { [[ $(sed -n "${1}p" "$FAKE_DIR/gh.log" 2>/dev/null) == "$2" ]]; }
stderr_is() { [[ $(<"$FAKE_DIR/stderr") == "$1" ]]; }
stdout_is_empty() { [[ ! -s $FAKE_DIR/stdout ]]; }
# sleeps_are <text>: the log of the fake sleep is exactly the text.
sleeps_are() { [[ $(cat "$FAKE_DIR/sleep.log" 2>/dev/null) == "$1" ]]; }
not() { ! "$@"; }

calls() {
  if [[ -f "$FAKE_DIR/count" ]]; then
    cat "$FAKE_DIR/count"
  else
    echo 0
  fi
}

# finish: the totals, and exit 1 when a case failed. It ends the test.
finish() {
  echo
  echo "$passed passed, $failed failed"
  if [[ $failed -ne 0 ]]; then exit 1; fi
}

# --- scenario helpers ----------------------------------------------------------------------------

# new_case: a fresh scenario directory, so one case never sees another's counter or scripted answers.
new_case() {
  CASE=$((CASE + 1))
  FAKE_DIR="$TMP/case-$CASE"
  mkdir -p "$FAKE_DIR"
  : >"$FAKE_DIR/gh.log"
  OUT=''
  CODE=0
}

# script_call <n> <status> <stdout-text> [stderr-text]: scripts answer <n> of the fake gh.
script_call() {
  local n=$1 status=$2 text=$3 err=${4:-}
  printf '%s' "$text" >"$FAKE_DIR/call.$n.json"
  echo "$status" >"$FAKE_DIR/call.$n.status"
  if [[ -n $err ]]; then
    printf '%s\n' "$err" >"$FAKE_DIR/call.$n.stderr"
  fi
  echo "$n" >"$FAKE_DIR/scripted"
}

# run_isolated <script> [VAR=value | !VAR ...]: runs the script in an environment built from nothing: `env -i` followed
# by the PATH of the case, a HOME and a TMPDIR inside the temporary directory of the test (the script keeps the answer
# and the standard error of gh in temporary files), the directory of the case for the fakes, and the given variables. A
# later assignment of a name wins, and a leading "!" removes the name. It sets CODE and OUT, which is standard output
# and then standard error, and keeps each stream in a file of the case.
run_isolated() {
  local script=$1 arg item
  shift
  local -a assignments=("PATH=$TMP/bin:$TMP/tools" "HOME=$TMP" "TMPDIR=$TMP" "FAKE_DIR=$FAKE_DIR") kept
  for arg in "$@"; do
    if [[ $arg == '!'* ]]; then
      kept=()
      for item in "${assignments[@]}"; do
        [[ $item == "${arg#!}="* ]] || kept+=("$item")
      done
      assignments=("${kept[@]}")
    else
      assignments+=("$arg")
    fi
  done
  CODE=0
  env -i "${assignments[@]}" "$script" >"$FAKE_DIR/stdout" 2>"$FAKE_DIR/stderr" || CODE=$?
  OUT=$(cat "$FAKE_DIR/stdout" "$FAKE_DIR/stderr")
}

# --- guard helpers -------------------------------------------------------------------------------

# code_lines <file>: the file without comment lines, so a guard matches on code only.
code_lines() { grep -v '^[[:space:]]*#' "$1" || true; }

# job_block <file> <job>: the lines of one job, from its two-space-indented key to the next job key or the end.
job_block() {
  code_lines "$1" | awk -v job="$2" '
    $0 ~ "^  " job ":[[:space:]]*$" { inblock = 1; print; next }
    /^[^[:space:]]/ { inblock = 0 }
    /^  [^[:space:]]/ { inblock = 0 }
    inblock { print }'
}

# on_block <file>: the `on:` block, from the `on:` line to the next line that starts with a non-space character.
on_block() {
  code_lines "$1" | awk '
    /^on:/ { inblock = 1; print; next }
    /^[^[:space:]]/ { inblock = 0 }
    inblock { print }'
}

# The matchers read a captured block, never a pipe: with pipefail, `grep -q` closing the pipe early would fail the
# pipeline of a match.
# job_has_line <file> <job> <line>: the job block has exactly this line.
job_has_line() {
  local block
  block=$(job_block "$1" "$2")
  grep -Fxq -- "$3" <<<"$block"
}
# job_matches <file> <job> <ere>: some line of the job block matches the pattern.
job_matches() {
  local block
  block=$(job_block "$1" "$2")
  grep -Eq -- "$3" <<<"$block"
}
# on_matches <file> <ere>: some line of the `on:` block matches the pattern.
on_matches() {
  local block
  block=$(on_block "$1")
  grep -Eq -- "$2" <<<"$block"
}
# text_only_in <file> <job> <text>: the text appears exactly once in the code of the file, and inside that job.
text_only_in() {
  local total inside block
  total=$(code_lines "$1" | grep -c -- "$3" || true)
  block=$(job_block "$1" "$2")
  inside=$(grep -c -- "$3" <<<"$block" || true)
  [[ $total -eq 1 && $inside -eq 1 ]]
}
