#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for wait-for-wrapper-validation.sh. A fake `gh` placed first on PATH logs its arguments and
# replays scripted answers, so every case runs the real script through the real jq filter and shows what it decides
# for each state of the runs of the Gradle wrapper validation workflow. The guard cases read the real workflow files
# and prove the wiring that the wait depends on: the Scorecard analysis needs the wait job, the analysis keeps the
# shape that the Scorecard publication verifier accepts, and only the validation workflow uses the validation action.
# The last cases run the script in the environment of the Build Rules of .claude/CLAUDE.md, with a fake sleep.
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

# run_wait [VAR=value | !VAR ...]: runs the real wait script in an environment built from nothing: `env -i` followed by
# the assignments is the whole environment, so no variable of the caller (a runner's GITHUB_REPOSITORY, a GH_TOKEN, a
# tunable) reaches the script, on a workstation or in CI. The defaults describe a valid call that does not sleep, with
# a PATH that has the fake gh first, and a HOME and a TMPDIR inside the test's own temporary directory, because the
# script keeps the standard error of gh in a temporary file. A case overrides a variable by naming it again and removes
# one with a leading "!". Sets OUT (both streams, interleaved as a log would show them) and CODE.
run_wait() {
  local -a assignments=(
    "GITHUB_REPOSITORY=octo/repo"
    "GITHUB_SHA=$SHA"
    "GH_TOKEN=fake-token"
    "WRAPPER_VALIDATION_POLL_SECONDS=0"
    "FAKE_DIR=$FAKE_DIR"
    "PATH=$TMP/bin:$PATH"
    "HOME=$TMP"
    "TMPDIR=$TMP"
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
  OUT=$(env -i "${assignments[@]}" "$WAIT" 2>&1) || CODE=$?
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

# 5. Every run completed and none succeeded: the wait ends at once with exit 0 and a warning that names the recovery.
# Outside a workflow the output has no annotation, inside it the same text is also an annotation.
new_case
script_call 1 0 "$(runs_json 101:completed:failure 102:completed:cancelled)"
run_wait
expect "completed without success: exits 0" exit_code_is 0
expect "completed without success: calls gh once" calls_is 1
expect "completed without success: says that no run succeeded on the commit" \
  contains "$WAIT_PREFIX no run of $VALIDATION_FILE succeeded on $SHA, so Scorecard reports the jar"
expect "completed without success: names the recovery" \
  contains 're-run the validation and then dispatch the Scorecard workflow'
expect "completed without success: prints no annotation outside a workflow" line_count_is '::' 0
new_case
script_call 1 0 "$(runs_json 101:completed:failure 102:completed:cancelled)"
run_wait GITHUB_ACTIONS=true
expect "completed without success: prints the warning annotation inside a workflow" \
  contains "::warning title=Gradle wrapper validation not successful::$WAIT_PREFIX no run of $VALIDATION_FILE succeeded"

# 6. A failed run next to a run in progress keeps waiting; a later success ends the wait.
new_case
script_call 1 0 "$(runs_json 101:completed:failure 102:in_progress:)"
script_call 2 0 "$(runs_json 101:completed:failure 102:completed:success)"
run_wait
expect "failure and in progress: waits, then exits 0" exit_code_is 0
expect "failure and in progress: calls gh twice" calls_is 2
expect "failure and in progress: names the successful run" contains "run 102 of $VALIDATION_FILE succeeded"
expect "failure and in progress: gives no warning" absent 'so Scorecard reports the jar'

# 7. Any success is enough, as for Scorecard, even next to a run that is still queued.
new_case
script_call 1 0 "$(runs_json 101:completed:success 102:queued:)"
run_wait
expect "success next to a queued run: exits 0" exit_code_is 0
expect "success next to a queued run: calls gh once" calls_is 1

# 8. A failing gh call is one failed attempt, shown as fixed text with the exit status and the HTTP status.
new_case
script_call 1 1 '' 'gh: Server Error (HTTP 502)'
script_call 2 0 "$(runs_json 101:completed:success)"
run_wait
expect "gh failure: recovers on the next attempt" exit_code_is 0
expect "gh failure: calls gh twice" calls_is 2
expect "gh failure: the attempt line has gh's exit status and the HTTP status" \
  contains "$WAIT_PREFIX attempt 1 of 60: gh exited with status 1 (HTTP 502)"
expect "gh failure: the message of gh is not echoed" absent 'Server Error'

# 9. An answer that is not JSON, and an answer without a workflow_runs array, are failed attempts.
new_case
script_call 1 0 'this is not json'
run_wait WRAPPER_VALIDATION_ATTEMPTS=2
expect "not JSON: exits 1 after the attempts" exit_code_is 1
expect "not JSON: calls gh twice" calls_is 2
expect "not JSON: calls the answer unusable" contains "$WAIT_PREFIX attempt 2 of 2: unusable answer"
expect "not JSON: does not echo the answer" absent 'this is not json'
new_case
script_call 1 0 '{"message":"x"}'
run_wait WRAPPER_VALIDATION_ATTEMPTS=2
expect "no workflow_runs array: exits 1 after the attempts" exit_code_is 1
expect "no workflow_runs array: calls gh twice" calls_is 2
expect "no workflow_runs array: calls the answer unusable" contains "$WAIT_PREFIX attempt 2 of 2: unusable answer"

# 10. Invalid input exits 2 before any gh call and names only the variable, never its value.
# Each row is <variable>|<assignment for run_wait>|<value that must not be printed, empty when none>.
for row in \
  'GITHUB_REPOSITORY|!GITHUB_REPOSITORY|' \
  'GITHUB_REPOSITORY|GITHUB_REPOSITORY=octo|octo' \
  'GITHUB_REPOSITORY|GITHUB_REPOSITORY=octo/..|octo/..' \
  'GITHUB_REPOSITORY|GITHUB_REPOSITORY=octo/re po|re po' \
  'GITHUB_SHA|!GITHUB_SHA|' \
  "GITHUB_SHA|GITHUB_SHA=${SHA:0:39}|${SHA:0:39}" \
  'GITHUB_SHA|GITHUB_SHA=ABCDEF0123456789ABCDEF0123456789ABCDEF01|ABCDEF0123456789ABCDEF0123456789ABCDEF01' \
  "GITHUB_SHA|GITHUB_SHA=${SHA:0:39}&|${SHA:0:39}&" \
  'GH_TOKEN|GH_TOKEN=|' \
  'WRAPPER_VALIDATION_ATTEMPTS|WRAPPER_VALIDATION_ATTEMPTS=0|' \
  'WRAPPER_VALIDATION_ATTEMPTS|WRAPPER_VALIDATION_ATTEMPTS=-1|' \
  'WRAPPER_VALIDATION_ATTEMPTS|WRAPPER_VALIDATION_ATTEMPTS=x|' \
  'WRAPPER_VALIDATION_POLL_SECONDS|WRAPPER_VALIDATION_POLL_SECONDS=x|'; do
  IFS='|' read -r variable assignment secret <<<"$row"
  new_case
  script_call 1 0 "$(runs_json 101:completed:success)"
  run_wait "$assignment"
  expect "invalid input ($assignment): exits 2" exit_code_is 2
  expect "invalid input ($assignment): never calls gh" calls_is 0
  expect "invalid input ($assignment): names $variable" contains "$variable"
  if [[ -n $secret ]]; then
    expect "invalid input ($assignment): never prints the value" absent "$secret"
  fi
done

# 11. Inside a workflow the timeout is also an error annotation.
new_case
script_call 1 0 "$(runs_json 101:in_progress:)"
run_wait GITHUB_ACTIONS=true WRAPPER_VALIDATION_ATTEMPTS=2
expect "timeout in a workflow: exits 1" exit_code_is 1
expect "timeout in a workflow: prints the error annotation" \
  contains "::error title=Gradle wrapper validation not finished::$WAIT_PREFIX no conclusive state for $SHA after 2 attempts"
new_case
script_call 1 0 "$(runs_json 101:in_progress:)"
run_wait WRAPPER_VALIDATION_ATTEMPTS=2
expect "timeout outside a workflow: prints no annotation" line_count_is '::' 0

# 12. Text from the API or from gh never reaches the output.
new_case
script_call 1 0 '{"workflow_runs":[
  {"id":"::error::x","status":"completed","conclusion":"success","html_url":"https://example.invalid/runs/1"},
  {"id":7,"status":"completed","conclusion":"::warning::injected","html_url":"https://example.invalid/runs/7"}]}'
run_wait GITHUB_ACTIONS=true
expect "API text: a success with a non-numeric id still exits 0" exit_code_is 0
expect "API text: the non-numeric id is printed as no id at all" \
  contains "$WAIT_PREFIX a run of $VALIDATION_FILE succeeded on $SHA"
expect "API text: the id text is not printed" absent '::error::x'
expect "API text: the conclusion text is not printed" absent 'injected'
expect "API text: the url is not printed" absent 'example.invalid'
new_case
script_call 1 0 '{"workflow_runs":[{"id":7,"status":"completed","conclusion":"::warning::injected","html_url":"https://example.invalid/runs/7"}]}'
run_wait GITHUB_ACTIONS=true
expect "API text: a conclusion that is not success ends the wait with the warning" exit_code_is 0
expect "API text: the injected conclusion is not printed" absent 'injected'
expect "API text: only the warning of the script is an annotation" line_count_is '::' 1
new_case
script_call 1 1 '' '::error::from-gh (HTTP 500)'
script_call 2 0 "$(runs_json 101:completed:success)"
run_wait GITHUB_ACTIONS=true
expect "gh stderr: recovers on the next attempt" exit_code_is 0
expect "gh stderr: calls gh twice" calls_is 2
expect "gh stderr: only the HTTP status of gh reaches the output" contains 'gh exited with status 1 (HTTP 500)'
expect "gh stderr: the text of gh is not printed" absent '::error::from-gh'
expect "gh stderr: no annotation is injected" line_count_is '::' 0

# 13. Trigger guard over the real validation workflow. Scorecard reads one page of successful runs of this file with no
# branch filter, so pull-request runs must not count there: the workflow runs on a push to main and on dispatch only.
VALIDATION="$WORKFLOWS/$VALIDATION_FILE"
new_case
expect "validation workflow: triggers on a push to main" on_matches "$VALIDATION" '^[[:space:]]+push:'
expect "validation workflow: the push trigger is limited to main" on_matches "$VALIDATION" '^[[:space:]]+branches: \[main\]$'
expect "validation workflow: can be dispatched" on_matches "$VALIDATION" '^[[:space:]]+workflow_dispatch:'
expect "validation workflow: has no pull-request trigger, so no pull-request run pushes the run of main out of the one page of 30 successful runs that Scorecard reads without a branch filter" \
  not on_matches "$VALIDATION" 'pull_request'

# The tools that the script, its helper and the fakes run, as links in a directory of their own, so the cases below
# start the script with a PATH that holds nothing else. There are two sources: a system tool comes from /usr/bin and
# /bin only, because a shell can put a stand-in first on PATH (an rm guard that runs the next rm on PATH), which must
# never become a link, and jq comes from the caller's PATH, where mise puts the pinned version.
TOOLS="$TMP/tools"
mkdir -p "$TOOLS"
for tool in awk bash cat dirname env jq mktemp rm; do
  search=/usr/bin:/bin
  if [[ $tool == jq ]]; then
    search=$PATH
  fi
  found=$(PATH=$search && command -v "$tool") || found=''
  if [[ $found != /* ]]; then
    echo "test-wait-for-wrapper-validation: $tool not found" >&2
    exit 1
  fi
  ln -s "$found" "$TOOLS/$tool"
done

# A fake sleep, in a directory of its own, so the cases above keep the real one. Every call appends one line to
# $FAKE_DIR/sleep.log: the number of gh calls so far and the arguments of the sleep.
mkdir -p "$TMP/fake-sleep"
cat >"$TMP/fake-sleep/sleep" <<'FAKE'
#!/usr/bin/env bash
set -u
count=0
if [[ -f $FAKE_DIR/count ]]; then
  count=$(<"$FAKE_DIR/count")
fi
echo "$count $*" >>"$FAKE_DIR/sleep.log"
FAKE
chmod +x "$TMP/fake-sleep/sleep"

# run_wait_isolated [VAR=value ...]: runs the real wait script as run_wait does, but in the environment of the Build
# Rules: the PATH holds the fake sleep, the fake gh and the linked tools and nothing after them. It sets no interval, so
# a case sees the script's own default. A case's assignment wins over a default of the same name. Sets OUT (standard
# error alone) and CODE, and keeps standard output in $FAKE_DIR/stdout.
run_wait_isolated() {
  local -a assignments=(
    "GITHUB_REPOSITORY=octo/repo"
    "GITHUB_SHA=$SHA"
    "GH_TOKEN=fake-token"
    "FAKE_DIR=$FAKE_DIR"
    "PATH=$TMP/fake-sleep:$TMP/bin:$TOOLS"
    "HOME=$TMP"
    "TMPDIR=$TMP"
  )
  CODE=0
  OUT=$(env -i "${assignments[@]}" "$@" "$WAIT" 2>&1 >"$FAKE_DIR/stdout") || CODE=$?
}

stderr_is() { [[ $OUT == "$1" ]]; }
stdout_is_empty() { [[ ! -s $FAKE_DIR/stdout ]]; }
# sleeps_are <text>: the log of the fake sleep is exactly the text.
sleeps_are() { [[ $(cat "$FAKE_DIR/sleep.log" 2>/dev/null) == "$1" ]]; }

# 14. The wait between attempts: the default interval, or the one of the script's own variable, after every attempt but
# the last.
new_case
script_call 1 0 "$(runs_json 101:in_progress:)"
run_wait_isolated WRAPPER_VALIDATION_ATTEMPTS=3
expect "default interval: exits 1 after the attempts" exit_code_is 1
expect "default interval: calls gh once per attempt" calls_is 3
expect "default interval: waits 10 seconds between attempts and not after the last" sleeps_are $'1 10\n2 10'
new_case
script_call 1 0 "$(runs_json 101:in_progress:)"
run_wait_isolated WRAPPER_VALIDATION_ATTEMPTS=3 WRAPPER_VALIDATION_POLL_SECONDS=7
expect "given interval: waits that long between attempts and not after the last" sleeps_are $'1 7\n2 7'

# 15. Every input check gives its whole message on standard error and nothing on standard output.
# Each row is <assignment for run_wait_isolated>|<message>.
for row in \
  'GITHUB_REPOSITORY=octo|GITHUB_REPOSITORY must be owner/name' \
  'GITHUB_REPOSITORY=octo/..|GITHUB_REPOSITORY must be owner/name' \
  "GITHUB_SHA=${SHA:0:39}|GITHUB_SHA must be a full lowercase 40-character commit id" \
  'GH_TOKEN=|GH_TOKEN must be set' \
  'WRAPPER_VALIDATION_ATTEMPTS=0|WRAPPER_VALIDATION_ATTEMPTS must be a positive integer' \
  'WRAPPER_VALIDATION_POLL_SECONDS=x|WRAPPER_VALIDATION_POLL_SECONDS must be a non-negative integer'; do
  IFS='|' read -r assignment message <<<"$row"
  new_case
  script_call 1 0 "$(runs_json 101:completed:success)"
  run_wait_isolated "$assignment"
  expect "input message ($assignment): exits 2" exit_code_is 2
  expect "input message ($assignment): standard error is exactly the message" stderr_is "$WAIT_PREFIX $message"
  expect "input message ($assignment): standard output is empty" stdout_is_empty
done

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
