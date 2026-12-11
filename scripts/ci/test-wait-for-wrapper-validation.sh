#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for wait-for-wrapper-validation.sh. A fake `gh` placed first on PATH logs its arguments and
# replays scripted answers, so every case runs the real script through the real jq filter and shows what it decides
# for each state of the runs of the Gradle wrapper validation workflow. The guard cases read the real workflow files
# and prove the wiring that the wait depends on: the Scorecard analysis needs the wait job, the analysis keeps the
# shape that the Scorecard publication verifier accepts, and only the validation workflow uses the validation action.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
WAIT="$SCRIPT_DIR/wait-for-wrapper-validation.sh"
WORKFLOWS="$SCRIPT_DIR/../../.github/workflows"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
mkdir -p "$TMP/bin"

passed=0
failed=0

readonly SHA=0123456789abcdef0123456789abcdef01234567
readonly VALIDATION_FILE=gradle-wrapper-validation.yml
readonly API_PATH="repos/octo/repo/actions/workflows/$VALIDATION_FILE/runs?head_sha=$SHA&per_page=100"
readonly WAIT_PREFIX='wait-for-wrapper-validation:'

# --- fake gh -------------------------------------------------------------------------------------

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
chmod +x "$TMP/bin/gh"

# --- assertion helpers ---------------------------------------------------------------------------

CASE=0
FAKE_DIR=''
OUT=''
CODE=0

# expect <name> <command...>: passes when the command succeeds; a failure prints the last run's output.
expect() {
  local name=$1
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

calls() {
  if [[ -f "$FAKE_DIR/count" ]]; then
    cat "$FAKE_DIR/count"
  else
    echo 0
  fi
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

# script_call <n> <status> <json> [stderr-text]: scripts answer <n> of the fake gh.
script_call() {
  local n=$1 status=$2 json=$3 err=${4:-}
  printf '%s' "$json" >"$FAKE_DIR/call.$n.json"
  echo "$status" >"$FAKE_DIR/call.$n.status"
  if [[ -n $err ]]; then
    printf '%s\n' "$err" >"$FAKE_DIR/call.$n.stderr"
  fi
  echo "$n" >"$FAKE_DIR/scripted"
}

# runs_json <id:status:conclusion>...: prints a runs API answer; an empty conclusion is JSON null.
runs_json() {
  local spec id status conclusion body='' separator=''
  for spec in "$@"; do
    IFS=: read -r id status conclusion <<<"$spec"
    if [[ -n $conclusion ]]; then
      conclusion="\"$conclusion\""
    else
      conclusion=null
    fi
    body+="$separator{\"id\":$id,\"status\":\"$status\",\"conclusion\":$conclusion}"
    separator=','
  done
  printf '{"total_count":%d,"workflow_runs":[%s]}' "$#" "$body"
}

# run_wait [VAR=value | !VAR ...]: runs the real wait script in a controlled environment. The defaults describe a
# valid call that does not sleep; a case overrides a variable by naming it again and removes one with a leading "!".
# GITHUB_ACTIONS and WRAPPER_VALIDATION_ATTEMPTS are never inherited. Sets OUT (both streams, interleaved as a log
# would show them) and CODE.
run_wait() {
  local -a assignments=(
    "GITHUB_REPOSITORY=octo/repo"
    "GITHUB_SHA=$SHA"
    "GH_TOKEN=fake-token"
    "WRAPPER_VALIDATION_POLL_SECONDS=0"
    "FAKE_DIR=$FAKE_DIR"
    "PATH=$TMP/bin:$PATH"
  )
  local arg name item
  local -a kept=()
  for arg in "$@"; do
    if [[ $arg == '!'* ]]; then
      name=${arg#!}
      kept=()
      for item in "${assignments[@]}"; do
        [[ $item == "$name="* ]] || kept+=("$item")
      done
      assignments=("${kept[@]}")
    else
      assignments+=("$arg")
    fi
  done
  CODE=0
  OUT=$(env -u GITHUB_ACTIONS -u WRAPPER_VALIDATION_ATTEMPTS "${assignments[@]}" "$WAIT" 2>&1) || CODE=$?
}

# --- guard helpers -------------------------------------------------------------------------------

# code_lines <file>: the file without comment lines. Scorecard and its publication verifier read YAML keys, never
# comments, so every guard matches on code only.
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
# code_matches <file> <ere>: some code line of the file matches the pattern.
code_matches() {
  local code
  code=$(code_lines "$1")
  grep -Eq -- "$2" <<<"$code"
}
# on_matches <file> <ere>: some line of the `on:` block matches the pattern.
on_matches() {
  local block
  block=$(on_block "$1")
  grep -Eq -- "$2" <<<"$block"
}
not() { ! "$@"; }

# id_token_only_in <file> <job>: `id-token: write` appears exactly once in the code, and inside that job.
id_token_only_in() {
  local total inside block
  total=$(code_lines "$1" | grep -c 'id-token: write' || true)
  block=$(job_block "$1" "$2")
  inside=$(grep -c 'id-token: write' <<<"$block" || true)
  [[ $total -eq 1 && $inside -eq 1 ]]
}

# validation_users: the workflow files whose code uses a Gradle wrapper validation action, one name per line.
validation_users() {
  local file
  for file in "$WORKFLOWS"/*.yml "$WORKFLOWS"/*.yaml; do
    [[ -f $file ]] || continue
    if code_matches "$file" 'gradle/(actions/wrapper-validation|wrapper-validation-action)@'; then
      basename -- "$file"
    fi
  done
}

# --- cases ---------------------------------------------------------------------------------------

# 1. A successful run on the first call: one call, exit 0, the run and the commit named.
new_case
script_call 1 0 "$(runs_json 101:completed:success)"
run_wait
expect "success on the first call: exits 0" exit_code_is 0
expect "success on the first call: calls gh once" calls_is 1
expect "success on the first call: asks for the runs of this commit" logged_call_is 1 "api $API_PATH"
expect "success on the first call: names the run and the commit" \
  contains "$WAIT_PREFIX run 101 of $VALIDATION_FILE succeeded on $SHA"

# 2. No run yet, then a run in progress, then a successful run: three calls, one waiting line per unfinished attempt.
new_case
script_call 1 0 "$(runs_json)"
script_call 2 0 "$(runs_json 101:in_progress:)"
script_call 3 0 "$(runs_json 101:completed:success)"
run_wait
expect "waits until success: exits 0" exit_code_is 0
expect "waits until success: calls gh three times" calls_is 3
expect "waits until success: one waiting line per unfinished attempt" line_count_is "$WAIT_PREFIX attempt " 2
expect "waits until success: names the successful run" contains "$WAIT_PREFIX run 101 of $VALIDATION_FILE succeeded"

# 3. A run that never finishes: the attempts run out, exit 1, the message names the commit and the attempt count.
new_case
script_call 1 0 "$(runs_json 101:queued:)"
run_wait WRAPPER_VALIDATION_ATTEMPTS=3
expect "never finishes: exits 1" exit_code_is 1
expect "never finishes: calls gh once per attempt" calls_is 3
expect "never finishes: names the commit" contains "$SHA"
expect "never finishes: names the attempt count" contains "after 3 attempts"

# 4. Wiring guard over the real Scorecard workflow.
SCORECARD="$WORKFLOWS/scorecard.yml"
new_case
expect "scorecard: a job wrapper-validation runs the wait script" \
  job_has_line "$SCORECARD" wrapper-validation '        run: scripts/ci/wait-for-wrapper-validation.sh'
expect "scorecard: the analysis job needs wrapper-validation" \
  job_has_line "$SCORECARD" analysis '    needs: wrapper-validation'
expect "scorecard: the analysis job runs even when the wait fails" \
  job_has_line "$SCORECARD" analysis '    if: $'"{{ !cancelled() }}"
expect "scorecard: the analysis job has no run step" \
  not job_matches "$SCORECARD" analysis '^[[:space:]-]*run:'
expect "scorecard: the analysis job has no env or defaults" \
  not job_matches "$SCORECARD" analysis '^[[:space:]-]*(env|defaults):'
expect "scorecard: the workflow has no top-level env or defaults" \
  not code_matches "$SCORECARD" '^(env|defaults):'
expect "scorecard: id-token write appears only in the analysis job" \
  id_token_only_in "$SCORECARD" analysis
expect "scorecard: only the validation workflow uses the validation action" \
  [ "$(validation_users)" = "$VALIDATION_FILE" ]
expect "scorecard: the wait script queries that workflow file" \
  grep -Fxq "readonly WORKFLOW_FILE=$VALIDATION_FILE" "$WAIT"

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
