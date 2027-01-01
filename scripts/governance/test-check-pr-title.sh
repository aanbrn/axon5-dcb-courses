#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for check-pr-title.sh: every case runs the real script in an environment built from nothing and
# asserts the exit code, a key output line, and that the output repeats no text of the title and holds no line that
# could become a workflow command (ADR-0040, log text).
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
CHECK="$SCRIPT_DIR/check-pr-title.sh"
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

PASSES='starts with an allowed Conventional Commits type'
FAILS='does not have the form'

# run_case <name> <expected exit code> <expected output regex> <title>
# Runs check-pr-title.sh with PR_TITLE set to the title and checks the exit code, the combined output, that the output
# does not contain the title, and that no output line starts with `::`.
run_case() {
  local name=$1 expected_code=$2 expected_output=$3 title=$4
  local output code=0
  output=$(env -i "${BASE_ENV[@]}" PR_TITLE="$title" bash "$CHECK" 2>&1) || code=$?
  if [[ $code -eq $expected_code ]] && grep -Eq -- "$expected_output" <<<"$output" &&
    [[ -z $title || $output != *"$title"* ]] && ! grep -q '^::' <<<"$output"; then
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

run_case "the title of the pull request that adds the check passes" 0 "$PASSES" \
  'ci(governance): check that every pull request title starts with a Conventional Commits type (quick task 261225-9th)'
for type in feat fix docs chore refactor test ci build perf; do
  run_case "the type $type passes" 0 "$PASSES" "$type: describe the change"
done
run_case "a Renovate chore(deps) title passes" 0 "$PASSES" 'chore(deps): update dev tools'
run_case "a Renovate fix(deps) title passes" 0 "$PASSES" \
  'fix(deps): update dependency tools.jackson:jackson-bom to v3.3.1'
run_case "a Renovate build(deps) title passes" 0 "$PASSES" 'build(deps): lock file maintenance'
run_case "a breaking change marker after the scope passes" 0 "$PASSES" \
  'refactor(contracts)!: drop version 1 of the course events'
run_case "a quick-task title without a type fails" 1 "$FAILS" \
  'Split the build-logic packages by concern (quick task 261223-axb)'
run_case "the title that /gsd-ship gives a phase pull request fails" 1 "$FAILS" 'Phase 04: Read Side & Live Queries'
run_case "the title of a GitHub revert fails" 1 "$FAILS" 'Revert "chore(deps): update dev tools"'
run_case "a type outside the list fails" 1 "$FAILS" 'style: reformat the governance scripts'
run_case "a misspelt type fails" 1 "$FAILS" 'feature: add the course capacity rule'
run_case "an upper-case type fails" 1 "$FAILS" 'Docs: explain the course capacity rule'
run_case "an accented letter in the scope never matches" 1 "$FAILS" 'docs(gövernance): record the title rule'
run_case "a missing space after the colon fails" 1 "$FAILS" 'docs:explain the course capacity rule'
run_case "an empty description fails" 1 "$FAILS" 'docs: '
run_case "an empty scope fails" 1 "$FAILS" 'docs(): explain the course capacity rule'
run_case "an upper-case scope fails" 1 "$FAILS" 'docs(ADR): record the title rule'
run_case "an empty title fails closed" 1 "PR_TITLE" ''
run_case "a workflow command line in a passing title never reaches the output" 0 "$PASSES" \
  "docs: explain the rule
::error::injected annotation"
run_case "a workflow command title never reaches the output" 1 "$FAILS" '::set-output name=verdict::pass'
run_case "an encoded line break in a title never reaches the output" 1 "$FAILS" 'Fix the title%0A::error::encoded'

echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
