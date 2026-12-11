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
# What it never does: treat a failed validation as success, or re-run or dispatch any workflow.
#
# Usage: wait-for-wrapper-validation.sh (no arguments)
#
# Environment:
#   GITHUB_REPOSITORY                owner/name of the repository (set by the runner)
#   GITHUB_SHA                       the commit whose validation is awaited (set by the runner)
#   GH_TOKEN                         token read by `gh`; needs `actions: read`
#   WRAPPER_VALIDATION_ATTEMPTS      number of polls, a positive integer, default 60
#   WRAPPER_VALIDATION_POLL_SECONDS  seconds between two polls, default 10 (set to 0 only by the tests)
#
# Exit codes: 0 when a run succeeded; 1 when the attempts ran out; see the tests for the cases.
set -euo pipefail

# Byte-wise comparison: look-alike Unicode characters never match an ASCII pattern.
export LC_ALL=C

# Scorecard queries the runs of the base name of the first workflow file that uses the validation action, so a rename
# of that file must change this constant. The test guards it.
readonly WORKFLOW_FILE=gradle-wrapper-validation.yml

attempts=${WRAPPER_VALIDATION_ATTEMPTS:-60}
poll_seconds=${WRAPPER_VALIDATION_POLL_SECONDS:-10}

raw=$(mktemp)
trap 'rm -f -- "$raw"' EXIT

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

state='no run yet'
for ((attempt = 1; attempt <= attempts; attempt++)); do
  gh api "repos/${GITHUB_REPOSITORY}/actions/workflows/${WORKFLOW_FILE}/runs?head_sha=${GITHUB_SHA}&per_page=100" >"$raw"
  summary=$(jq -r "$SUMMARY_FILTER" "$raw")
  read -r successes pending total run_id <<<"$summary"

  if ((successes > 0)); then
    echo "wait-for-wrapper-validation: run ${run_id} of ${WORKFLOW_FILE} succeeded on ${GITHUB_SHA}"
    exit 0
  fi

  if ((total == 0)); then
    state="no run of ${WORKFLOW_FILE} yet"
  else
    state="${pending} of ${total} run(s) not completed"
  fi
  echo "wait-for-wrapper-validation: attempt ${attempt} of ${attempts}: ${state}"
  if ((attempt < attempts)); then
    sleep "$poll_seconds"
  fi
done

echo "wait-for-wrapper-validation: no conclusive state for ${GITHUB_SHA} after ${attempts} attempts (last: ${state})"
exit 1
