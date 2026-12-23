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
# An answer that is not a JSON object with a `workflow_runs` array counts as one failed attempt, as a failing `gh` call
# does.
#
# The input checks, the handling of a failing `gh` call, the attempt loop, the temporary directory and the annotation
# follow the shared contract in the header of scripts/ci/github-api-poll.sh.
#
# Usage: wait-for-wrapper-validation.sh (no arguments)
#
# Output discipline: a line of this script carries only fixed text, the validated commit id, counts that jq computed and
# a run id that matched POLL_NUMBER_PATTERN. Nothing from the API answer reaches the log.
#
# Environment:
#   GITHUB_SHA                       the full lowercase commit id whose validation is awaited (set by the runner)
#   GH_TOKEN                         needs `actions: read`
#   WRAPPER_VALIDATION_ATTEMPTS      number of polls, a positive integer, default 60
#   WRAPPER_VALIDATION_POLL_SECONDS  seconds between two polls, a non-negative integer, default 10 (the tests use 0)
#
# Exit codes: 0 a run succeeded, or every run completed without success; 1 no conclusive state within the attempts, or
# bash cannot load the helper; 2 invalid input.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
# shellcheck source=/dev/null
source "$SCRIPT_DIR/github-api-poll.sh"

# Scorecard queries the runs of the base name of the first workflow file that uses the validation action, so a rename
# of that file must change this constant. The test guards it.
readonly WORKFLOW_FILE=gradle-wrapper-validation.yml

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

# decide_runs <answer-file>: the decide function of poll_until for the runs of this commit.
decide_runs() {
  local answer=$1 summary successes pending total run_id who message
  if ! jq -e "$SHAPE_FILTER" "$answer" >/dev/null 2>&1 ||
    ! summary=$(jq -r "$SUMMARY_FILTER" "$answer" 2>/dev/null); then
    POLL_STATE="unusable answer"
    return 1
  fi
  read -r successes pending total run_id <<<"$summary"
  if ! [[ $successes =~ $POLL_NUMBER_PATTERN && $pending =~ $POLL_NUMBER_PATTERN &&
    $total =~ $POLL_NUMBER_PATTERN ]]; then
    POLL_STATE="unusable answer"
    return 1
  fi
  [[ $run_id =~ $POLL_NUMBER_PATTERN ]] || run_id=''

  if ((successes > 0)); then
    who="a run of ${WORKFLOW_FILE}"
    if [[ -n $run_id ]]; then
      who="run ${run_id} of ${WORKFLOW_FILE}"
    fi
    echo "${POLL_NAME}: ${who} succeeded on ${GITHUB_SHA}"
    return 0
  fi
  if ((total > 0 && pending == 0)); then
    message="${POLL_NAME}: no run of ${WORKFLOW_FILE} succeeded on ${GITHUB_SHA}, so Scorecard reports the jar; re-run the validation and then dispatch the Scorecard workflow"
    poll_report warning "$WARNING_TITLE" "$message"
    return 0
  fi
  if ((total == 0)); then
    POLL_STATE="no run of ${WORKFLOW_FILE} yet"
  else
    POLL_STATE="${pending} of ${total} run(s) not completed"
  fi
  return 1
}

main() {
  poll_configure wait-for-wrapper-validation WRAPPER_VALIDATION_ATTEMPTS=60 WRAPPER_VALIDATION_POLL_SECONDS=10 \
    GITHUB_SHA

  if poll_until decide_runs \
    "repos/${GITHUB_REPOSITORY}/actions/workflows/${WORKFLOW_FILE}/runs?head_sha=${GITHUB_SHA}&per_page=100"; then
    return 0
  fi

  poll_report error "$ERROR_TITLE" \
    "${POLL_NAME}: no conclusive state for ${GITHUB_SHA} after ${POLL_ATTEMPTS} attempts (last: ${POLL_STATE})"
  return 1
}

main "$@"
