#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for wait-for-dependency-snapshots.sh. A fake `gh` placed first on PATH logs its arguments and
# replays scripted answers (a full `gh api --include` output: status line, header lines, a blank line, the body), so
# every case runs the real script through the real answer parser and shows what it decides for each state of the
# compare endpoint of the dependency graph. The guard cases read the real workflow files and prove the wiring that the
# wait depends on: `ci-success` needs the review job, the review job waits before it reviews, the submission workflow
# runs for pull requests, and only its `submit` job holds a write token and runs no code of the repository.
# github-api-poll-harness.sh starts the script and holds the fakes.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
WAIT="$SCRIPT_DIR/wait-for-dependency-snapshots.sh"
WORKFLOWS="$SCRIPT_DIR/../../.github/workflows"

# shellcheck source=/dev/null
source "$SCRIPT_DIR/github-api-poll-harness.sh"

readonly BASE=0123456789abcdef0123456789abcdef01234567
readonly HEAD=89abcdef0123456789abcdef0123456789abcdef
readonly API_PATH="repos/octo/repo/dependency-graph/compare/$BASE...$HEAD"

readonly WAIT_PREFIX='wait-for-dependency-snapshots:'
readonly WARNING_HEADER=X-Github-Dependency-Graph-Snapshot-Warnings

# --- scenario helpers ----------------------------------------------------------------------------

# answer <n> <warning> <body> [crlf|lf] [header-name]: scripts a successful answer as `gh api --include` prints it: the
# status line ends with LF, every header line with CR LF (or LF), then a blank line and the body. The warning is the
# value of the snapshot-warnings header: `!` leaves the header out and the empty string sends it blank, which is what
# GitHub sends when both commits have a snapshot.
answer() {
  local n=$1 warning=$2 body=$3 eol=${4:-crlf} name=${5:-$WARNING_HEADER}
  local cr=$'\r' text
  if [[ $eol == lf ]]; then
    cr=''
  fi
  printf -v text 'HTTP/2.0 200 OK\nContent-Type: application/json; charset=utf-8%s\n' "$cr"
  if [[ $warning != '!' ]]; then
    printf -v text '%s%s: %s%s\n' "$text" "$name" "$warning" "$cr"
  fi
  printf -v text '%s%s\n%s' "$text" "$cr" "$body"
  script_call "$n" 0 "$text"
}

# run_wait [VAR=value | !VAR ...]: runs the real wait script as run_isolated does, with the variables of a valid call
# unless the case overrides or removes one.
run_wait() {
  run_isolated "$WAIT" GITHUB_REPOSITORY=octo/repo "BASE_SHA=$BASE" "HEAD_SHA=$HEAD" GH_TOKEN=fake-token "$@"
}

# --- guard helpers -------------------------------------------------------------------------------

# job_key_block <file> <job> <key>: the lines of one four-space-indented key of a job, from `<key>:` to the next key,
# whatever way a formatter lays a list out over lines.
job_key_block() {
  job_block "$1" "$2" | awk -v key="$3" '
    $0 ~ "^    " key ":" { inkey = 1; print; next }
    /^    [^[:space:]]/ { inkey = 0 }
    inkey { print }'
}

# job_needs <file> <job> <need>: the `needs:` of the job lists the need as a whole word.
job_needs() {
  local block
  block=$(job_key_block "$1" "$2" needs)
  grep -Eq -- "(^|[^A-Za-z0-9-])$3([^A-Za-z0-9-]|\$)" <<<"$block"
}
# line_of <block> <ere>: the number of the first line of the block that matches the pattern, or nothing.
line_of() { awk -v re="$2" '$0 ~ re { print NR; exit }' <<<"$1"; }

# step_before <file> <job> <first-ere> <second-ere>: both patterns match in the job, the first one on an earlier line.
step_before() {
  local block first second
  block=$(job_block "$1" "$2")
  first=$(line_of "$block" "$3")
  second=$(line_of "$block" "$4")
  [[ -n $first && -n $second && $first -lt $second ]]
}

# --- cases ---------------------------------------------------------------------------------------

# 1. No warnings header and an empty list: both commits have snapshots. One call, exit 0, both commits named.
new_case
answer 1 '!' '[]'
run_wait
expect "no warning: exits 0" exit_code_is 0
expect "no warning: calls gh once" calls_is 1
expect "no warning: asks for the compare answer of the two commits" logged_call_is 1 "api --include $API_PATH"
expect "no warning: names both commits" contains "$WAIT_PREFIX both commits have a snapshot: base $BASE, head $HEAD"

# 2. The header with a blank value is what GitHub sends when both commits have snapshots, here with CR LF line ends
# as gh prints them.
new_case
answer 1 '' '[{"change_type":"added","name":"guava"}]' crlf
run_wait
expect "blank warning: exits 0" exit_code_is 0
expect "blank warning: calls gh once" calls_is 1
expect "blank warning: names both commits" contains "base $BASE, head $HEAD"
new_case
answer 1 '  ' '[]' crlf
run_wait
expect "blank of spaces: exits 0" exit_code_is 0

# 3. A warning on the first two answers, none on the third: three calls, one waiting line per unfinished attempt.
new_case
answer 1 'Tm8gc25hcHNob3Rz' '[]'
answer 2 'Tm8gc25hcHNob3Rz' '[]'
answer 3 '' '[]'
run_wait
expect "waits for the snapshot: exits 0" exit_code_is 0
expect "waits for the snapshot: calls gh three times" calls_is 3
expect "waits for the snapshot: one waiting line per warning" line_count_is "$WAIT_PREFIX attempt " 2
expect "waits for the snapshot: says what it waits for" \
  contains "$WAIT_PREFIX attempt 1 of 180: GitHub reports a snapshot warning"
expect "waits for the snapshot: ends with the success line" contains "$WAIT_PREFIX both commits have a snapshot"

# 4. A warning on every answer: the attempts run out, exit 1, the message names both commits and the attempt count,
# and the plain line is the only output outside a workflow.
new_case
answer 1 'Tm8gc25hcHNob3Rz' '[]'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=3
expect "never clears: exits 1" exit_code_is 1
expect "never clears: calls gh once per attempt" calls_is 3
expect "never clears: names the base commit" contains "base $BASE"
expect "never clears: names the head commit" contains "head $HEAD"
expect "never clears: names the attempt count" contains "after 3 attempts"
expect "never clears: names the last state" contains "(last: GitHub reports a snapshot warning)"
expect "never clears: says what to do" contains 'the Dependency submission run of this pull request must succeed'
expect "never clears: prints no annotation outside a workflow" line_count_is '::' 0
new_case
answer 1 'Tm8gc25hcHNob3Rz' '[]'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=2 GITHUB_ACTIONS=true
expect "never clears in a workflow: exits 1" exit_code_is 1
expect "never clears in a workflow: prints exactly one error annotation" line_count_is '::error title=' 1
expect "never clears in a workflow: prints no other annotation" line_count_is '::' 1

# 5. The header name in lower case and LF-only line ends still read as a warning, so the wait keeps waiting.
new_case
answer 1 'Tm8gc25hcHNob3Rz' '[]' lf x-github-dependency-graph-snapshot-warnings
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=2
expect "lower-case name and LF: reads the warning" exit_code_is 1
expect "lower-case name and LF: calls gh twice" calls_is 2
new_case
answer 1 '' '[]' lf x-github-dependency-graph-snapshot-warnings
run_wait
expect "lower-case name, LF and a blank value: exits 0" exit_code_is 0

# 6. A failing gh call is one failed attempt, shown as fixed text with the exit status and the HTTP status.
new_case
script_call 1 1 '' $'gh: Server Error (HTTP 502)\nsome other text of gh'
answer 2 '' '[]'
run_wait
expect "gh failure: recovers on the next attempt" exit_code_is 0
expect "gh failure: calls gh twice" calls_is 2
expect "gh failure: the attempt line has gh's exit status and the HTTP status" \
  contains "$WAIT_PREFIX attempt 1 of 180: gh exited with status 1 (HTTP 502)"
expect "gh failure: the message of gh is not echoed" absent 'Server Error'
expect "gh failure: no other text of gh is echoed" absent 'some other text'

# 7. An answer that cannot be read is never read as "no warning": a body that is a JSON object, a body that is not
# JSON, and an answer without the blank line after the headers all end 1 and are called unusable.
new_case
answer 1 '' '{"message":"x"}'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=2
expect "object body: exits 1 after the attempts" exit_code_is 1
expect "object body: calls gh twice" calls_is 2
expect "object body: calls the answer unusable" contains "$WAIT_PREFIX attempt 2 of 2: unusable answer"
expect "object body: does not echo the body" absent '"message"'
new_case
answer 1 '!' 'this is not json'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=2
expect "text body: exits 1 after the attempts" exit_code_is 1
expect "text body: calls the answer unusable" contains "$WAIT_PREFIX attempt 2 of 2: unusable answer"
expect "text body: does not echo the body" absent 'this is not json'
new_case
script_call 1 0 $'HTTP/2.0 200 OK\r\nContent-Type: application/json\r\n[]'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=2
expect "no blank line: exits 1 after the attempts" exit_code_is 1
expect "no blank line: calls the answer unusable" contains "$WAIT_PREFIX attempt 2 of 2: unusable answer"
new_case
script_call 1 0 $'Content-Type: application/json\r\n\r\n[]'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=2
expect "no status line: exits 1 after the attempts" exit_code_is 1
expect "no status line: calls the answer unusable" contains "$WAIT_PREFIX attempt 2 of 2: unusable answer"
new_case
script_call 1 0 ''
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=2
expect "empty answer: exits 1 after the attempts" exit_code_is 1
expect "empty answer: calls the answer unusable" contains "$WAIT_PREFIX attempt 2 of 2: unusable answer"

# 8. Text from the API never reaches the output: a warnings value that looks like a workflow command is a warning and
# nothing more, inside a workflow as well as outside it.
new_case
answer 1 '::error::injected' '[]'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=2
expect "injected warning: still a warning, exits 1" exit_code_is 1
expect "injected warning: the value is not printed" absent 'injected'
expect "injected warning: no line starts with a workflow command" line_count_is '::' 0
new_case
answer 1 '%0A::set-output name=x::y' '[]'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=2 GITHUB_ACTIONS=true
expect "injected escape: still a warning, exits 1" exit_code_is 1
expect "injected escape: the value is not printed" absent 'set-output'
expect "injected escape: only the annotation of the script appears" line_count_is '::' 1

# 9. Invalid input exits 2 before any gh call and names only the variable, never its value.
# Each row is <variable>|<assignment for run_wait>|<value that must not be printed, empty when none>.
UPPER=0123456789ABCDEF0123456789ABCDEF01234567
for row in \
  'GITHUB_REPOSITORY|!GITHUB_REPOSITORY|' \
  'GITHUB_REPOSITORY|GITHUB_REPOSITORY=octo|octo' \
  'GITHUB_REPOSITORY|GITHUB_REPOSITORY=octo/..|octo/..' \
  'GITHUB_REPOSITORY|GITHUB_REPOSITORY=octo/re po|re po' \
  'BASE_SHA|!BASE_SHA|' \
  "BASE_SHA|BASE_SHA=${BASE:0:39}|${BASE:0:39}" \
  "BASE_SHA|BASE_SHA=$UPPER|$UPPER" \
  "BASE_SHA|BASE_SHA=${BASE:0:37}...|${BASE:0:37}..." \
  "BASE_SHA|BASE_SHA=$BASE...$HEAD|$BASE...$HEAD" \
  'HEAD_SHA|!HEAD_SHA|' \
  "HEAD_SHA|HEAD_SHA=${HEAD:0:39}|${HEAD:0:39}" \
  "HEAD_SHA|HEAD_SHA=$UPPER|$UPPER" \
  "HEAD_SHA|HEAD_SHA=${HEAD:0:37}...|${HEAD:0:37}..." \
  "HEAD_SHA|HEAD_SHA=$BASE...$HEAD|$BASE...$HEAD" \
  'GH_TOKEN|!GH_TOKEN|' \
  'GH_TOKEN|GH_TOKEN=|' \
  'DEPENDENCY_SNAPSHOT_ATTEMPTS|DEPENDENCY_SNAPSHOT_ATTEMPTS=0|' \
  'DEPENDENCY_SNAPSHOT_ATTEMPTS|DEPENDENCY_SNAPSHOT_ATTEMPTS=-1|' \
  'DEPENDENCY_SNAPSHOT_ATTEMPTS|DEPENDENCY_SNAPSHOT_ATTEMPTS=x|' \
  'DEPENDENCY_SNAPSHOT_POLL_SECONDS|DEPENDENCY_SNAPSHOT_POLL_SECONDS=x|' \
  'DEPENDENCY_SNAPSHOT_POLL_SECONDS|DEPENDENCY_SNAPSHOT_POLL_SECONDS=-1|'; do
  IFS='|' read -r variable assignment secret <<<"$row"
  new_case
  answer 1 '' '[]'
  run_wait "$assignment"
  expect "invalid input ($assignment): exits 2" exit_code_is 2
  expect "invalid input ($assignment): never calls gh" calls_is 0
  expect "invalid input ($assignment): names $variable" contains "$variable"
  if [[ -n $secret ]]; then
    expect "invalid input ($assignment): never prints the value" absent "$secret"
  fi
done

# 10. Wiring guard over the real CI workflow: the review is a required job, and the wait runs before the review.
CI="$WORKFLOWS/ci.yml"
new_case
expect "ci: ci-success needs dependency-review" job_needs "$CI" ci-success dependency-review
expect "ci: dependency-review runs the wait script" \
  job_has_line "$CI" dependency-review '        run: scripts/ci/wait-for-dependency-snapshots.sh'
expect "ci: dependency-review uses the pinned review action" \
  job_matches "$CI" dependency-review '^[[:space:]-]*uses: actions/dependency-review-action@[0-9a-f]{40} # v[0-9]+\.[0-9]+\.[0-9]+$'
expect "ci: the wait runs before the review action" \
  step_before "$CI" dependency-review 'run: scripts/ci/wait-for-dependency-snapshots.sh' 'uses: actions/dependency-review-action@'
expect "ci: the wait step reads the base commit of the pull request from the event" \
  job_has_line "$CI" dependency-review '          BASE_SHA: $'"{{ github.event.pull_request.base.sha }}"
expect "ci: the wait step reads the head commit of the pull request from the event" \
  job_has_line "$CI" dependency-review '          HEAD_SHA: $'"{{ github.event.pull_request.head.sha }}"
expect "ci: dependency-review holds contents read" job_has_line "$CI" dependency-review '      contents: read'
expect "ci: dependency-review holds no write permission" not job_matches "$CI" dependency-review ': write'
expect "ci: dependency-review has no job-level condition, because a skipped job fails ci-success" \
  not job_matches "$CI" dependency-review '^    if:'

# 11. Wiring guard over the real submission workflow: it runs for pull requests, and only the `submit` job holds the
# write token, checks nothing out and runs no step of its own.
SUBMISSION="$WORKFLOWS/dependency-submission.yml"
new_case
expect "submission: triggers on a push" on_matches "$SUBMISSION" '^[[:space:]]+push:'
expect "submission: triggers on a pull request" on_matches "$SUBMISSION" '^[[:space:]]+pull_request:'
expect "submission: has no privileged trigger" \
  not on_matches "$SUBMISSION" 'pull_request_target|workflow_run'
expect "submission: contents write appears only in the submit job" text_only_in "$SUBMISSION" submit 'contents: write'
expect "submission: submit checks nothing out" not job_matches "$SUBMISSION" submit 'actions/checkout'
expect "submission: submit has no run step" not job_matches "$SUBMISSION" submit '^[[:space:]-]*run:'
expect "submission: generate holds contents read only" \
  not job_matches "$SUBMISSION" generate ': write'
expect "submission: a fork pull request is skipped by a condition on the head repository" \
  job_matches "$SUBMISSION" generate '^    if: .*github\.event\.pull_request\.head\.repo\.full_name == github\.repository'

# 12. The wait between attempts: the default interval, or the one of the script's own variable, after every attempt but
# the last.
new_case
answer 1 'Tm8gc25hcHNob3Rz' '[]'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=3
expect "default interval: exits 1 after the attempts" exit_code_is 1
expect "default interval: calls gh once per attempt" calls_is 3
expect "default interval: waits 10 seconds between attempts and not after the last" sleeps_are $'1 10\n2 10'
new_case
answer 1 'Tm8gc25hcHNob3Rz' '[]'
run_wait DEPENDENCY_SNAPSHOT_ATTEMPTS=3 DEPENDENCY_SNAPSHOT_POLL_SECONDS=7
expect "given interval: waits that long between attempts and not after the last" sleeps_are $'1 7\n2 7'

# 13. Every input check gives its whole message on standard error and nothing on standard output.
# Each row is <assignment for run_wait>|<message>.
for row in \
  'GITHUB_REPOSITORY=octo|GITHUB_REPOSITORY must be owner/name' \
  'GITHUB_REPOSITORY=octo/..|GITHUB_REPOSITORY must be owner/name' \
  "BASE_SHA=${BASE:0:39}|BASE_SHA must be a full lowercase 40-character commit id" \
  "HEAD_SHA=${HEAD:0:39}|HEAD_SHA must be a full lowercase 40-character commit id" \
  'GH_TOKEN=|GH_TOKEN must be set' \
  'DEPENDENCY_SNAPSHOT_ATTEMPTS=0|DEPENDENCY_SNAPSHOT_ATTEMPTS must be a positive integer' \
  'DEPENDENCY_SNAPSHOT_POLL_SECONDS=x|DEPENDENCY_SNAPSHOT_POLL_SECONDS must be a non-negative integer'; do
  IFS='|' read -r assignment message <<<"$row"
  new_case
  answer 1 '' '[]'
  run_wait "$assignment"
  expect "input message ($assignment): exits 2" exit_code_is 2
  expect "input message ($assignment): standard error is exactly the message" stderr_is "$WAIT_PREFIX $message"
  expect "input message ($assignment): standard output is empty" stdout_is_empty
done

finish
