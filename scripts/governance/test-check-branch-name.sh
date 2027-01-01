#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for check-branch-name.sh: every case runs the real script in an environment built from nothing
# and asserts the exit code and a key output line.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
CHECK="$SCRIPT_DIR/check-branch-name.sh"
# shellcheck source=/dev/null
source "$SCRIPT_DIR/../lib/tool-links.sh"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

passed=0
failed=0

# The environment that the script starts with, and nothing else (the allowlist of the Build Rules in .claude/CLAUDE.md):
# `env -i` drops every inherited variable, such as the Actions variables of a runner. The script runs only bash
# builtins and reads no HOME or TMPDIR, so PATH is a directory that links bash alone.
TOOLS="$TMP/tools"
link_tools "$TOOLS" bash
BASE_ENV=(PATH="$TOOLS")

# Defaults for a same-repository pull request on a GSD phase branch; a case overrides any of them by naming the variable
# again.
DEFAULT_ENV=(
  PR_HEAD_REF=gsd/phase-01-repository-build-ci-foundation
  PR_HEAD_REPO=owner/repo
  PR_BASE_REPO=owner/repo
)

# run_case <name> <expected exit code> <expected output regex> [VAR=value ...]
# Runs check-branch-name.sh with only the default and the given variables set and checks exit code and
# combined output.
run_case() {
  local name=$1 expected_code=$2 expected_output=$3
  shift 3
  local output code=0
  output=$(env -i "${BASE_ENV[@]}" "${DEFAULT_ENV[@]}" "$@" bash "$CHECK" 2>&1) || code=$?
  if [[ $code -eq $expected_code ]] && grep -Eq -- "$expected_output" <<<"$output"; then
    passed=$((passed + 1))
    echo "ok   - $name"
  else
    failed=$((failed + 1))
    echo "FAIL - $name (exit $code, expected $expected_code; output pattern: $expected_output)"
    while IFS= read -r line; do
      echo "       | $line"
    done <<<"$output"
  fi
}

run_case "a same-repository branch outside the allowed names fails" 1 "feature/x" \
  PR_HEAD_REF=feature/x
run_case "a GSD phase branch with a long slug passes" 0 "branch name" \
  PR_HEAD_REF=gsd/phase-01-repository-build-ci-foundation
run_case "a GSD decimal phase branch passes" 0 "branch name" \
  PR_HEAD_REF=gsd/phase-2.1-x
run_case "gsd/phase without number and slug fails" 1 "gsd/phase" \
  PR_HEAD_REF=gsd/phase
run_case "gsd/phase-x without a number fails" 1 "gsd/phase-x" \
  PR_HEAD_REF=gsd/phase-x
run_case "gsd/quick-x fails" 1 "gsd/quick-x" \
  PR_HEAD_REF=gsd/quick-x
run_case "a renovate branch passes" 0 "branch name" \
  PR_HEAD_REF=renovate/gradle
run_case "a release-please branch passes" 0 "branch name" \
  PR_HEAD_REF=release-please--branches--main
run_case "an empty head ref on a same-repository pull request fails closed" 1 "head ref" \
  PR_HEAD_REF=
run_case "a look-alike Unicode branch name never matches" 1 "gsd/phase-01-ünï" \
  PR_HEAD_REF='gsd/phase-01-ünï'
run_case "a fork pull request is not subject to the naming rule" 0 "fork" \
  PR_HEAD_REF=patch-1 PR_HEAD_REPO=contributor/repo
run_case "a missing PR_BASE_REPO fails closed" 1 "PR_BASE_REPO" \
  PR_BASE_REPO=

echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
