#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Waits, for a bounded time, until the Gradle wrapper validation of the current commit has a successful run.
#
# Why. OpenSSF Scorecard exempts gradle/wrapper/gradle-wrapper.jar from its Binary-Artifacts check only when, at the
# moment it reads the runs, some successful run of the workflow file that uses the validation action has the head
# commit as its HEAD SHA (Scorecard v5.7.0, checks/raw/binary_artifact.go, functions gradleWrapperValidated and
# checkWorkflowValidatesGradleWrapper:
# https://github.com/ossf/scorecard/blob/d7552fb3cdc05e9f6426177d3328887304fce554/checks/raw/binary_artifact.go).
# A push to main starts the Scorecard workflow and the validation workflow at the same moment, so Scorecard can read
# the runs a few seconds before the validation finishes and then reports the jar. The first job of the Scorecard
# workflow runs this script, and its analysis job starts after it.
#
# What it never does: treat a failed validation as success, or re-run or dispatch any workflow. The wait only orders
# the two workflows and never gates them. When every run of the validation completed without success, the script
# ends the wait with a warning, because Scorecard then reports the jar, as it should, and the failed validation is
# already a red run of its own.
#
# The decision per poll, in this order:
#   1. some run completed with the conclusion success: done, exit 0 (Scorecard's own rule, other runs do not matter);
#   2. at least one run exists and every run completed, none with success: warn, exit 0;
#   3. otherwise keep waiting: no run yet, or a run that has not completed.
# A failing `gh` call and an answer that is not a JSON object with a `workflow_runs` array count as one failed
# attempt, because the API can fail transiently.
#
# Usage: wait-for-wrapper-validation.sh (no arguments)
#
# Output discipline: a line carries only fixed text, the validated commit id, counts that jq computed, a run id that
# matched ^[0-9]+$ and a three-digit HTTP status. Nothing from the API answer reaches the log, and neither does
# anything gh writes to its standard error beyond that status: gh's standard error goes to a temporary file, which
# is reduced to the three digits that follow the text "(HTTP ". So no text of the API can inject a workflow command.
#
# Environment:
#   GITHUB_REPOSITORY                owner/name of the repository (set by the runner)
#   GITHUB_SHA                       the full lowercase commit id whose validation is awaited (set by the runner)
#   GH_TOKEN                         token read by `gh`, never printed; needs `actions: read`
#   WRAPPER_VALIDATION_ATTEMPTS      number of polls, a positive integer, default 60
#   WRAPPER_VALIDATION_POLL_SECONDS  seconds between two polls, a non-negative integer, default 10 (the tests use 0)
#   GITHUB_ACTIONS                   when `true`, the warning and the timeout error are also printed as annotations
#
# Exit codes: 0 a run succeeded, or every run completed without success; 1 no conclusive state within the attempts;
# 2 invalid input, reported by naming the variable and never its value.
set -euo pipefail

# Byte-wise comparison: look-alike Unicode characters never match an ASCII pattern.
export LC_ALL=C

# Scorecard queries the runs of the base name of the first workflow file that uses the validation action, so a rename
# of that file must change this constant. The test guards it.
readonly WORKFLOW_FILE=gradle-wrapper-validation.yml

readonly REPO_PATTERN='^[A-Za-z0-9-]+/[A-Za-z0-9._-]+$'
readonly SHA_PATTERN='^[0-9a-f]{40}$'
readonly POSITIVE_PATTERN='^[1-9][0-9]*$'
readonly NUMBER_PATTERN='^[0-9]+$'

readonly WARNING_TITLE='Gradle wrapper validation not successful'
readonly ERROR_TITLE='Gradle wrapper validation not finished'

# The three counts and the id of the first successful run (a dash when there is none), separated by spaces.
readonly SUMMARY_FILTER='
  (.workflow_runs // [])
  | [
    (map(select(.status == "completed" and .conclusion == "success")) | length),
    (map(select(.status != "completed")) | length),
    length,
    (map(select(.status == "completed" and .conclusion == "success") | .id)
    | map(select(type == "number" and . >= 0 and . == floor))
    | (.[0] // "-"))
  ]
  | map(tostring)
  | join(" ")'

# Whether the answer is a JSON object with a `workflow_runs` array.
readonly SHAPE_FILTER='type == "object" and (.workflow_runs | type) == "array"'

attempts=${WRAPPER_VALIDATION_ATTEMPTS:-60}
poll_seconds=${WRAPPER_VALIDATION_POLL_SECONDS:-10}

# The paths are globals, so the EXIT trap still sees them.
raw=''
err=''

cleanup() {
  [[ -z $raw ]] || rm -f -- "$raw"
  [[ -z $err ]] || rm -f -- "$err"
}

die_input() {
  echo "wait-for-wrapper-validation: $*" >&2
  exit 2
}

# The values reach the API path or the loop bounds, so they are checked before any `gh` call. A rejected value is not
# printed back: only the variable name is.
validate_inputs() {
  [[ ${GITHUB_REPOSITORY:-} =~ $REPO_PATTERN ]] || die_input "GITHUB_REPOSITORY must be owner/name"
  local repo_name=${GITHUB_REPOSITORY#*/}
  [[ $repo_name != . && $repo_name != .. ]] || die_input "GITHUB_REPOSITORY must be owner/name"
  [[ ${GITHUB_SHA:-} =~ $SHA_PATTERN ]] ||
    die_input "GITHUB_SHA must be a full lowercase 40-character commit id"
  [[ -n ${GH_TOKEN:-} ]] || die_input "GH_TOKEN must be set"
  [[ $attempts =~ $POSITIVE_PATTERN ]] ||
    die_input "WRAPPER_VALIDATION_ATTEMPTS must be a positive integer"
  [[ $poll_seconds =~ $NUMBER_PATTERN ]] ||
    die_input "WRAPPER_VALIDATION_POLL_SECONDS must be a non-negative integer"
}

# annotate <level> <title> <message>: prints a workflow command when run as a step. The plain line is printed by the
# caller either way.
annotate() {
  if [[ ${GITHUB_ACTIONS:-} == true ]]; then
    echo "::$1 title=$2::$3"
  fi
}

# http_status <file>: the three digits that follow the text "(HTTP " in the file, or nothing.
http_status() {
  awk 'match($0, /\(HTTP [0-9][0-9][0-9]\)/) { print substr($0, RSTART + 6, 3); exit }' "$1"
}

# poll_once: asks for the runs of this commit and sets successes, pending, total and run_id. Returns 1, with state
# describing the failure, when the attempt yielded no usable answer.
poll_once() {
  local gh_status=0 http summary
  successes=0
  pending=0
  total=0
  run_id=''

  gh api "repos/${GITHUB_REPOSITORY}/actions/workflows/${WORKFLOW_FILE}/runs?head_sha=${GITHUB_SHA}&per_page=100" \
    >"$raw" 2>"$err" || gh_status=$?
  if [[ $gh_status -ne 0 ]]; then
    http=$(http_status "$err")
    state="gh exited with status ${gh_status}${http:+ (HTTP ${http})}"
    return 1
  fi

  if ! jq -e "$SHAPE_FILTER" "$raw" >/dev/null 2>&1 ||
    ! summary=$(jq -r "$SUMMARY_FILTER" "$raw" 2>/dev/null); then
    state="unusable answer"
    return 1
  fi
  read -r successes pending total run_id <<<"$summary"
  if ! [[ $successes =~ $NUMBER_PATTERN && $pending =~ $NUMBER_PATTERN && $total =~ $NUMBER_PATTERN ]]; then
    state="unusable answer"
    return 1
  fi
  [[ $run_id =~ $NUMBER_PATTERN ]] || run_id=''
  return 0
}

main() {
  validate_inputs

  raw=$(mktemp)
  err=$(mktemp)
  trap cleanup EXIT

  local attempt message who
  state='no run yet'
  for ((attempt = 1; attempt <= attempts; attempt++)); do
    if poll_once; then
      if ((successes > 0)); then
        who="a run of ${WORKFLOW_FILE}"
        if [[ -n $run_id ]]; then
          who="run ${run_id} of ${WORKFLOW_FILE}"
        fi
        echo "wait-for-wrapper-validation: ${who} succeeded on ${GITHUB_SHA}"
        return 0
      fi
      if ((total > 0 && pending == 0)); then
        message="wait-for-wrapper-validation: no run of ${WORKFLOW_FILE} succeeded on ${GITHUB_SHA}, so Scorecard reports the jar; re-run the validation and then dispatch the Scorecard workflow"
        echo "$message"
        annotate warning "$WARNING_TITLE" "$message"
        return 0
      fi
      if ((total == 0)); then
        state="no run of ${WORKFLOW_FILE} yet"
      else
        state="${pending} of ${total} run(s) not completed"
      fi
    fi
    echo "wait-for-wrapper-validation: attempt ${attempt} of ${attempts}: ${state}"
    if ((attempt < attempts)); then
      sleep "$poll_seconds"
    fi
  done

  message="wait-for-wrapper-validation: no conclusive state for ${GITHUB_SHA} after ${attempts} attempts (last: ${state})"
  echo "$message"
  annotate error "$ERROR_TITLE" "$message"
  return 1
}

main "$@"
