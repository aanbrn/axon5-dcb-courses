#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for wait-for-dependency-snapshots.sh. A fake `gh` placed first on PATH logs its arguments and
# replays scripted answers (a full `gh api --include` output: status line, header lines, a blank line, the body), so
# every case runs the real script through the real answer parser and shows what it decides for each state of the
# compare endpoint of the dependency graph. The guard cases read the real workflow files and prove the wiring that the
# wait depends on: `ci-success` needs the review job, the review job waits before it reviews, the submission workflow
# runs for pull requests, and only its `submit` job holds a write token and runs no code of the repository.
# The last cases run the script in the environment of the Build Rules of .claude/CLAUDE.md, with a fake sleep.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
WAIT="$SCRIPT_DIR/wait-for-dependency-snapshots.sh"
WORKFLOWS="$SCRIPT_DIR/../../.github/workflows"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
mkdir -p "$TMP/bin"

passed=0
failed=0

readonly BASE=0123456789abcdef0123456789abcdef01234567
readonly HEAD=89abcdef0123456789abcdef0123456789abcdef
readonly API_PATH="repos/octo/repo/dependency-graph/compare/$BASE...$HEAD"

readonly WAIT_PREFIX='wait-for-dependency-snapshots:'
readonly WARNING_HEADER=X-Github-Dependency-Graph-Snapshot-Warnings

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

# script_call <n> <status> <raw> [stderr-text]: scripts answer <n> of the fake gh with the raw standard output.
script_call() {
  local n=$1 status=$2 raw=$3 err=${4:-}
  printf '%s' "$raw" >"$FAKE_DIR/call.$n.json"
  echo "$status" >"$FAKE_DIR/call.$n.status"
  if [[ -n $err ]]; then
    printf '%s\n' "$err" >"$FAKE_DIR/call.$n.stderr"
  fi
  echo "$n" >"$FAKE_DIR/scripted"
}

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

# run_wait [VAR=value | !VAR ...]: runs the real wait script in an environment built from nothing: `env -i` followed by
# the assignments is the whole environment, so no variable of the caller (a runner's GITHUB_REPOSITORY, a GH_TOKEN, a
# tunable) reaches the script, on a workstation or in CI. The defaults describe a valid call that does not sleep, with
# a PATH that has the fake gh first, and a HOME and a TMPDIR inside the test's own temporary directory, because the
# script keeps the answer of gh in temporary files. A case overrides a variable by naming it again and removes one with
# a leading "!". Sets OUT (both streams, interleaved as a log would show them) and CODE.
run_wait() {
  local -a assignments=(
    "GITHUB_REPOSITORY=octo/repo"
    "BASE_SHA=$BASE"
    "HEAD_SHA=$HEAD"
    "GH_TOKEN=fake-token"
    "DEPENDENCY_SNAPSHOT_POLL_SECONDS=0"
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

# job_key_block <file> <job> <key>: the lines of one four-space-indented key of a job, from `<key>:` to the next key,
# whatever way a formatter lays a list out over lines.
job_key_block() {
  job_block "$1" "$2" | awk -v key="$3" '
    $0 ~ "^    " key ":" { inkey = 1; print; next }
    /^    [^[:space:]]/ { inkey = 0 }
    inkey { print }'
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
# job_needs <file> <job> <need>: the `needs:` of the job lists the need as a whole word.
job_needs() {
  local block
  block=$(job_key_block "$1" "$2" needs)
  grep -Eq -- "(^|[^A-Za-z0-9-])$3([^A-Za-z0-9-]|\$)" <<<"$block"
}
# on_matches <file> <ere>: some line of the `on:` block matches the pattern.
on_matches() {
  local block
  block=$(on_block "$1")
  grep -Eq -- "$2" <<<"$block"
}
not() { ! "$@"; }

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

# write_only_in <file> <job>: `contents: write` appears exactly once in the code of the file, and inside that job.
write_only_in() {
  local total inside block
  total=$(code_lines "$1" | grep -c 'contents: write' || true)
  block=$(job_block "$1" "$2")
  inside=$(grep -c 'contents: write' <<<"$block" || true)
  [[ $total -eq 1 && $inside -eq 1 ]]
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
expect "submission: contents write appears only in the submit job" write_only_in "$SUBMISSION" submit
expect "submission: submit checks nothing out" not job_matches "$SUBMISSION" submit 'actions/checkout'
expect "submission: submit has no run step" not job_matches "$SUBMISSION" submit '^[[:space:]-]*run:'
expect "submission: generate holds contents read only" \
  not job_matches "$SUBMISSION" generate ': write'
expect "submission: a fork pull request is skipped by a condition on the head repository" \
  job_matches "$SUBMISSION" generate '^    if: .*github\.event\.pull_request\.head\.repo\.full_name == github\.repository'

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
    echo "test-wait-for-dependency-snapshots: $tool not found" >&2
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
    "BASE_SHA=$BASE"
    "HEAD_SHA=$HEAD"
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

# 12. The wait between attempts: the default interval, or the one of the script's own variable, after every attempt but
# the last.
new_case
answer 1 'Tm8gc25hcHNob3Rz' '[]'
run_wait_isolated DEPENDENCY_SNAPSHOT_ATTEMPTS=3
expect "default interval: exits 1 after the attempts" exit_code_is 1
expect "default interval: calls gh once per attempt" calls_is 3
expect "default interval: waits 10 seconds between attempts and not after the last" sleeps_are $'1 10\n2 10'
new_case
answer 1 'Tm8gc25hcHNob3Rz' '[]'
run_wait_isolated DEPENDENCY_SNAPSHOT_ATTEMPTS=3 DEPENDENCY_SNAPSHOT_POLL_SECONDS=7
expect "given interval: waits that long between attempts and not after the last" sleeps_are $'1 7\n2 7'

# 13. Every input check gives its whole message on standard error and nothing on standard output.
# Each row is <assignment for run_wait_isolated>|<message>.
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
  run_wait_isolated "$assignment"
  expect "input message ($assignment): exits 2" exit_code_is 2
  expect "input message ($assignment): standard error is exactly the message" stderr_is "$WAIT_PREFIX $message"
  expect "input message ($assignment): standard output is empty" stdout_is_empty
done

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
