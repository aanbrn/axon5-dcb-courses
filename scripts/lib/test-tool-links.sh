#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests of link_tools in tool-links.sh. The function runs in a subshell of this test, so no case starts a
# script.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
# shellcheck source=/dev/null
source "$SCRIPT_DIR/tool-links.sh"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

passed=0
failed=0

# expect_equal <name> <actual> <expected>
expect_equal() {
  if [[ $2 == "$3" ]]; then
    passed=$((passed + 1))
    echo "ok   - $1"
  else
    failed=$((failed + 1))
    echo "FAIL - $1"
    printf '       got: %s\n       expected: %s\n' "$2" "$3"
  fi
}

# printf is a builtin of bash too: the link leads to the program.
status=0
output=$(link_tools "$TMP/new/tools" printf cat 2>&1) || status=$?
expect_equal "two tools: succeeds without a word" "$status $output" "0 "
expect_equal "two tools: the directory holds these tools and nothing else" \
  "$(cd "$TMP/new/tools" && printf '%s ' *)" "cat printf "
expect_equal "a builtin: the link runs the program of that name" "$("$TMP/new/tools/printf" '%s' text)" "text"

status=0
output=$(link_tools "$TMP/some" cat no-such-tool 2>&1) || status=$?
expect_equal "a missing tool: fails and names the tool" "$status $output" \
  "1 link_tools: no-such-tool is not on PATH; run the test as mise x -- bash <test script>"

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
