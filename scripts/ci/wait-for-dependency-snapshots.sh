#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Waits, for a bounded time, until GitHub's dependency graph holds a snapshot of both commits that a pull request
# compares, the base commit and the head commit.
#
# Why. The dependency review action compares the graphs of the two commits, and it passes on whatever graph GitHub has
# once its own retry ends: a head commit without a snapshot lists no Maven change at all, so the review passes, and a
# base commit without a snapshot lists every Maven package as added. Its input `retry-on-snapshot-warnings` waits as
# well, but after its timeout the action logs that it proceeds and reviews what came back. This script waits first and
# fails when the snapshots do not come, so the review never passes on a graph it did not see. The Dependency submission
# workflow posts the snapshot of the head commit of a pull request from a branch of this repository, and the push to
# main posts the one of the base commit. docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
# decides the review.
#
# What it never does: treat a missing snapshot as success, or run, dispatch or re-run any workflow. It only reads.
#
# The question, asked once per poll: GET repos/<repository>/dependency-graph/compare/<base>...<head>, the pair that the
# review action compares. When a snapshot of either commit is missing, or the two commits hold different numbers of
# snapshots, GitHub sends a base64 text in the response header x-github-dependency-graph-snapshot-warnings, and when
# both are fine it sends the header with a blank value or leaves it out.
#
# The decision per poll, in this order:
#   1. the answer is not usable: a failing `gh` call (the API can fail transiently), an answer without a 2xx status
#      line or without the blank line that ends the headers, or a body that is not a JSON array: keep waiting, because
#      a failed read must never read as "no warning";
#   2. the snapshot-warnings header has a value that is not blank: keep waiting;
#   3. otherwise both commits have a snapshot: done, exit 0.
# The name of the header is compared without regard to case, and a value of only spaces and tabs counts as blank, as the
# `trim() !== ''` test of the review action does.
#
# Usage: wait-for-dependency-snapshots.sh (no arguments)
#
# Output discipline: a line carries only fixed text, the two validated commit ids, counts and a three-digit HTTP
# status. Nothing from the API answer reaches the log, the warning text included, and neither does anything gh writes to
# its standard error beyond that status: gh's standard error goes to a temporary file, which is reduced to the three
# digits that follow the text "(HTTP ". So no text of the API can inject a workflow command.
#
# Environment:
#   GITHUB_REPOSITORY                 owner/name of the repository (set by the runner)
#   BASE_SHA                          the full lowercase commit id of the base of the pull request
#   HEAD_SHA                          the full lowercase commit id of the head of the pull request
#   GH_TOKEN                          token read by `gh`, never printed; needs `contents: read`
#   DEPENDENCY_SNAPSHOT_ATTEMPTS      number of polls, a positive integer, default 180
#   DEPENDENCY_SNAPSHOT_POLL_SECONDS  seconds between two polls, a non-negative integer, default 10 (the tests use 0)
#   GITHUB_ACTIONS                    when `true`, the timeout is also printed as an error annotation
#
# The default bound is 180 polls 10 seconds apart, 30 minutes, which is at least the 20 + 10 minutes of the timeouts of
# the two jobs of the submission workflow, so a submission that GitHub still lets run is never cut off. The runs of that
# workflow on main took 70 to 160 seconds on 2026-12-17 and 2026-12-18.
#
# Exit codes: 0 both commits have a snapshot; 1 no complete graph within the attempts; 2 invalid input, reported by
# naming the variable and never its value.
set -euo pipefail

# Byte-wise comparison: look-alike Unicode characters never match an ASCII pattern.
export LC_ALL=C

readonly REPO_PATTERN='^[A-Za-z0-9-]+/[A-Za-z0-9._-]+$'
readonly SHA_PATTERN='^[0-9a-f]{40}$'
readonly POSITIVE_PATTERN='^[1-9][0-9]*$'
readonly NUMBER_PATTERN='^[0-9]+$'

readonly ERROR_TITLE='Dependency snapshots missing'

# Whether the body is a JSON array, which is what the compare endpoint answers with.
readonly SHAPE_FILTER='type == "array"'

attempts=${DEPENDENCY_SNAPSHOT_ATTEMPTS:-180}
poll_seconds=${DEPENDENCY_SNAPSHOT_POLL_SECONDS:-10}

# The paths are globals, so the EXIT trap still sees them.
raw=''
body=''
err=''

cleanup() {
  [[ -z $raw ]] || rm -f -- "$raw"
  [[ -z $body ]] || rm -f -- "$body"
  [[ -z $err ]] || rm -f -- "$err"
}

die_input() {
  echo "wait-for-dependency-snapshots: $*" >&2
  exit 2
}

# The values reach the API path or the loop bounds, so they are checked before any `gh` call. A rejected value is not
# printed back: only the variable name is.
validate_inputs() {
  [[ ${GITHUB_REPOSITORY:-} =~ $REPO_PATTERN ]] || die_input "GITHUB_REPOSITORY must be owner/name"
  local repo_name=${GITHUB_REPOSITORY#*/}
  [[ $repo_name != . && $repo_name != .. ]] || die_input "GITHUB_REPOSITORY must be owner/name"
  [[ ${BASE_SHA:-} =~ $SHA_PATTERN ]] ||
    die_input "BASE_SHA must be a full lowercase 40-character commit id"
  [[ ${HEAD_SHA:-} =~ $SHA_PATTERN ]] ||
    die_input "HEAD_SHA must be a full lowercase 40-character commit id"
  [[ -n ${GH_TOKEN:-} ]] || die_input "GH_TOKEN must be set"
  [[ $attempts =~ $POSITIVE_PATTERN ]] ||
    die_input "DEPENDENCY_SNAPSHOT_ATTEMPTS must be a positive integer"
  [[ $poll_seconds =~ $NUMBER_PATTERN ]] ||
    die_input "DEPENDENCY_SNAPSHOT_POLL_SECONDS must be a non-negative integer"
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

# split_answer <file> <body-file>: reads what `gh api --include` printed (a status line, header lines ending with CR LF,
# a line that is empty once its CR is removed, then the body), writes the body to <body-file> and prints one word:
# `unusable` when the first line is no HTTP status line with a 2xx code or the blank line is missing, `warning` when a
# snapshot-warnings header has a value that is not blank, and `clear` otherwise.
split_answer() {
  awk -v body="$2" '
    { sub(/\r$/, "") }
    NR == 1 { status_ok = ($0 ~ /^HTTP\/[0-9.]+ 2[0-9][0-9]( |$)/); next }
    in_body { print > body; next }
    $0 == "" { in_body = 1; next }
    {
      name = $0
      sub(/:.*/, "", name)
      if (index($0, ":") > 0 && tolower(name) == "x-github-dependency-graph-snapshot-warnings") {
        value = $0
        sub(/^[^:]*:/, "", value)
        gsub(/[ \t]/, "", value)
        if (value != "") {
          warning = 1
        }
      }
    }
    END {
      if (!status_ok || !in_body) {
        print "unusable"
      } else if (warning) {
        print "warning"
      } else {
        print "clear"
      }
    }' "$1"
}

# poll_once: asks for the compare answer of the two commits. Returns 0 when it is usable and holds no snapshot warning.
# Otherwise returns 1, with state describing why the attempt did not settle the wait.
poll_once() {
  local gh_status=0 http verdict
  : >"$body"

  gh api --include "repos/${GITHUB_REPOSITORY}/dependency-graph/compare/${BASE_SHA}...${HEAD_SHA}" \
    >"$raw" 2>"$err" || gh_status=$?
  if [[ $gh_status -ne 0 ]]; then
    http=$(http_status "$err")
    state="gh exited with status ${gh_status}${http:+ (HTTP ${http})}"
    return 1
  fi

  if ! verdict=$(split_answer "$raw" "$body"); then
    state="unusable answer"
    return 1
  fi
  case "$verdict" in
  warning)
    state="GitHub reports a snapshot warning"
    return 1
    ;;
  clear) ;;
  *)
    state="unusable answer"
    return 1
    ;;
  esac
  if ! jq -e "$SHAPE_FILTER" "$body" >/dev/null 2>&1; then
    state="unusable answer"
    return 1
  fi
  return 0
}

main() {
  validate_inputs

  raw=$(mktemp)
  body=$(mktemp)
  err=$(mktemp)
  trap cleanup EXIT

  local attempt message
  state='no answer yet'
  for ((attempt = 1; attempt <= attempts; attempt++)); do
    if poll_once; then
      echo "wait-for-dependency-snapshots: both commits have a snapshot: base ${BASE_SHA}, head ${HEAD_SHA}"
      return 0
    fi
    echo "wait-for-dependency-snapshots: attempt ${attempt} of ${attempts}: ${state}"
    if ((attempt < attempts)); then
      sleep "$poll_seconds"
    fi
  done

  message="wait-for-dependency-snapshots: no complete dependency graph for base ${BASE_SHA} and head ${HEAD_SHA} after ${attempts} attempts (last: ${state}); the Dependency submission run of this pull request must succeed, and a branch whose base commit has no snapshot needs an update from main"
  echo "$message"
  annotate error "$ERROR_TITLE" "$message"
  return 1
}

main "$@"
