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
#   1. the answer is not usable: a failing `gh` call (the helper below says why it is one failed attempt), an answer
#      without a 2xx status line or without the blank line that ends the headers, or a body that is not a JSON array:
#      keep waiting, because a failed read must never read as "no warning";
#   2. the snapshot-warnings header has a value that is not blank: keep waiting;
#   3. otherwise both commits have a snapshot: done, exit 0.
# The name of the header is compared without regard to case, and a value of only spaces and tabs counts as blank, as the
# `trim() !== ''` test of the review action does.
#
# The input checks, the handling of a failing `gh` call, the attempt loop, the temporary directory and the annotation
# follow the shared contract in the header of scripts/ci/github-api-poll.sh.
#
# Usage: wait-for-dependency-snapshots.sh (no arguments)
#
# Output discipline: a line of this script carries only fixed text, the two validated commit ids, counts and the HTTP
# status that the helper reduces. Nothing from the API answer reaches the log, the warning text included.
#
# Environment:
#   BASE_SHA                          the full lowercase commit id of the base of the pull request
#   HEAD_SHA                          the full lowercase commit id of the head of the pull request
#   GH_TOKEN                          needs `contents: read`
#   DEPENDENCY_SNAPSHOT_ATTEMPTS      number of polls, a positive integer, default 180
#   DEPENDENCY_SNAPSHOT_POLL_SECONDS  seconds between two polls, a non-negative integer, default 10 (the tests use 0)
#
# The default bound is 180 polls 10 seconds apart, 30 minutes, which is at least the 20 + 10 minutes of the timeouts of
# the two jobs of the submission workflow, so a submission that GitHub still lets run is never cut off. The runs of that
# workflow on main took 70 to 160 seconds on 2026-12-17 and 2026-12-18.
#
# Exit codes: 0 both commits have a snapshot; 1 no complete graph within the attempts, or bash cannot load the helper;
# 2 invalid input.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
# shellcheck source=/dev/null
source "$SCRIPT_DIR/github-api-poll.sh"

readonly ERROR_TITLE='Dependency snapshots missing'

# Whether the body is a JSON array, which is what the compare endpoint answers with.
readonly SHAPE_FILTER='type == "array"'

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

# decide_snapshots <answer-file>: the decide function of poll_until for the compare answer of the two commits.
decide_snapshots() {
  local answer=$1 verdict body="$POLL_WORK/body"
  # split_answer writes the body only when the answer has one, so the body of an earlier attempt is emptied first.
  : >"$body" || exit 1

  if ! verdict=$(split_answer "$answer" "$body"); then
    POLL_STATE="unusable answer"
    return 1
  fi
  case "$verdict" in
  warning)
    POLL_STATE="GitHub reports a snapshot warning"
    return 1
    ;;
  clear) ;;
  *)
    POLL_STATE="unusable answer"
    return 1
    ;;
  esac
  if ! jq -e "$SHAPE_FILTER" "$body" >/dev/null 2>&1; then
    POLL_STATE="unusable answer"
    return 1
  fi
  echo "${POLL_NAME}: both commits have a snapshot: base ${BASE_SHA}, head ${HEAD_SHA}"
  return 0
}

main() {
  poll_configure wait-for-dependency-snapshots DEPENDENCY_SNAPSHOT_ATTEMPTS=180 DEPENDENCY_SNAPSHOT_POLL_SECONDS=10 \
    BASE_SHA HEAD_SHA

  if poll_until decide_snapshots --include \
    "repos/${GITHUB_REPOSITORY}/dependency-graph/compare/${BASE_SHA}...${HEAD_SHA}"; then
    return 0
  fi

  poll_report error "$ERROR_TITLE" \
    "${POLL_NAME}: no complete dependency graph for base ${BASE_SHA} and head ${HEAD_SHA} after ${POLL_ATTEMPTS} attempts (last: ${POLL_STATE}); the Dependency submission run of this pull request must succeed, and a branch whose base commit has no snapshot needs an update from main"
  return 1
}

main "$@"
