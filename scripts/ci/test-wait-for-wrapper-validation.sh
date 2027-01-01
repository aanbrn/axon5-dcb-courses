#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for wait-for-wrapper-validation.sh. A fake `gh` placed first on PATH logs its arguments and
# replays scripted answers, so every case runs the real script through the real jq filter and shows what it decides
# for each state of the runs of the Gradle wrapper validation workflow. The guard cases read the real workflow files
# and prove the wiring that the wait depends on: the Scorecard analysis needs the wait job, the analysis keeps the
# shape that the Scorecard publication verifier accepts, and only the validation workflow uses the validation action.
# github-api-poll-harness.sh starts the script and holds the fakes.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
WAIT="$SCRIPT_DIR/wait-for-wrapper-validation.sh"
WORKFLOWS="$SCRIPT_DIR/../../.github/workflows"

# shellcheck source=/dev/null
source "$SCRIPT_DIR/github-api-poll-harness.sh"

readonly SHA=0123456789abcdef0123456789abcdef01234567
readonly VALIDATION_FILE=gradle-wrapper-validation.yml
readonly API_PATH="repos/octo/repo/actions/workflows/$VALIDATION_FILE/runs?head_sha=$SHA&per_page=100"

readonly WAIT_PREFIX='wait-for-wrapper-validation:'

# --- scenario helpers ----------------------------------------------------------------------------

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

# run_wait [VAR=value | !VAR ...]: runs the real wait script as run_isolated does, with the variables of a valid call
# unless the case overrides or removes one.
run_wait() {
  run_isolated "$WAIT" GITHUB_REPOSITORY=octo/repo "GITHUB_SHA=$SHA" GH_TOKEN=fake-token "$@"
}

# --- guard helpers -------------------------------------------------------------------------------

# code_matches <file> <ere>: some code line of the file matches the pattern.
code_matches() {
  local code
  code=$(code_lines "$1")
  grep -Eq -- "$2" <<<"$code"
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
  text_only_in "$SCORECARD" analysis 'id-token: write'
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

# 14. The wait between attempts: the default interval, or the one of the script's own variable, after every attempt but
# the last.
new_case
script_call 1 0 "$(runs_json 101:in_progress:)"
run_wait WRAPPER_VALIDATION_ATTEMPTS=3
expect "default interval: exits 1 after the attempts" exit_code_is 1
expect "default interval: calls gh once per attempt" calls_is 3
expect "default interval: waits 10 seconds between attempts and not after the last" sleeps_are $'1 10\n2 10'
new_case
script_call 1 0 "$(runs_json 101:in_progress:)"
run_wait WRAPPER_VALIDATION_ATTEMPTS=3 WRAPPER_VALIDATION_POLL_SECONDS=7
expect "given interval: waits that long between attempts and not after the last" sleeps_are $'1 7\n2 7'

# 15. Every input check gives its whole message on standard error and nothing on standard output.
# Each row is <assignment for run_wait>|<message>.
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
  run_wait "$assignment"
  expect "input message ($assignment): exits 2" exit_code_is 2
  expect "input message ($assignment): standard error is exactly the message" stderr_is "$WAIT_PREFIX $message"
  expect "input message ($assignment): standard output is empty" stdout_is_empty
done

finish
