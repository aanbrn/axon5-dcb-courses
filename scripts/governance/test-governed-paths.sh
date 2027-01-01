#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests how governed_globs of governed-paths.sh reads the file through tr. The cases of the grammar are in
# test-check-governed-files.sh. Each case runs the function in a shell of its own with a tr that misbehaves, started
# through env -i with an explicit allowlist (the Build Rules of .claude/CLAUDE.md): PATH with links to the real sleep
# and tr, and TMPDIR, where bash 3.2 keeps a here-string in a temporary file.
set -euo pipefail

SCRIPT_DIR=$(cd -P -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)
LIBRARY="$SCRIPT_DIR/governed-paths.sh"
BASH_BIN=$(command -v bash)

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
TOOLS="$TMP/tools"
mkdir -p "$TOOLS"
for tool in sleep tr; do
  real=$(command -v "$tool")
  ln -s "$real" "$TOOLS/$tool"
done

passed=0
failed=0

# read_case <name> <body of tr> <seconds until the reader starts> <list file> <exit status> <file with the output>
# <standard error>
# tr is a function and no program on PATH: a function runs in the subshell that bash starts for tr, so its body decides
# when this child of the reading shell ends.
read_case() {
  local name=$1 body=$2 delay=$3 list=$4 expected_status=$5 expected_output=$6 expected_errors=$7
  local status=0 output=same errors
  env -i PATH="$TOOLS" TMPDIR="$TMP" "$BASH_BIN" -c "export LC_ALL=C
source \"\$1\" || exit 70
tr() { $body; }
governed_globs \"\$2\"" driver "$LIBRARY" "$list" 2>"$TMP/errors" | {
    sleep "$delay"
    cat >"$TMP/output"
  } || status=$?
  cmp -s "$TMP/output" "$expected_output" || output=differs
  errors=$(<"$TMP/errors")
  if [[ $status -eq $expected_status && $output == same && $errors == "$expected_errors" ]]; then
    passed=$((passed + 1))
    echo "ok   - $name"
  else
    failed=$((failed + 1))
    echo "FAIL - $name (exit $status, output $output, standard error: $errors)"
  fi
}

# About 104 KB against a pipe buffer of 64 KiB, so the write of the function blocks until the reader starts, and the
# child ends in the middle of it. bash 5 repeats an interrupted write, so this case cannot fail there.
for ((number = 1; number <= 500; number++)); do
  printf 'docs/%0200d/**\n' "$number"
done >"$TMP/long.txt"
read_case "a tr that ends late does not cut the list short" \
  "command tr \"\$@\"; exec >&-; sleep 1" 3 "$TMP/long.txt" 0 "$TMP/long.txt" ''

printf '%s\n' 'docs/**' 'scripts/**' >"$TMP/short.txt"
: >"$TMP/nothing"
read_case "a tr that fails after a part of the list makes the file unusable" \
  "printf '%s\n' 'docs/**'; return 1" 0 "$TMP/short.txt" 1 "$TMP/nothing" \
  "governance: governed paths file cannot be read: $TMP/short.txt"

echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
