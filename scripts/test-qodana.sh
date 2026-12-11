#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for the schema stage of qodana.sh. Every case builds a project directory that holds only
# qodana.yaml, .claude/settings.json and the vendored Claude Code settings schema with its pin, damages one of them, and
# runs the launcher on that directory. The launcher refuses before it looks for Docker, so no case starts a container or
# touches the network. The intact case gets past the schema stage and stops at the linter check, because its qodana.yaml
# pins no linter on purpose.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
ROOT=$(cd "$SCRIPT_DIR/.." && pwd)
LAUNCHER="$SCRIPT_DIR/qodana.sh"
SCHEMA=config/json-schemas/claude-code-settings.json
PIN=config/json-schemas/claude-code-settings.properties
# The JSON key of the reference, which the launcher's refusal names.
KEY="\$schema"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

passed=0
failed=0
OUT=''
CODE=0

pass() {
  passed=$((passed + 1))
  echo "ok   - $1"
}

fail() {
  failed=$((failed + 1))
  echo "FAIL - $1"
  local line
  while IFS= read -r line; do
    echo "       | $line"
  done <<<"$OUT"
}

# assert_code <name> <expected exit code>
assert_code() {
  if [[ $CODE -eq $2 ]]; then pass "$1: exit $2"; else fail "$1: exit $CODE, expected $2"; fi
}

# assert_out <name> <fixed text that the output must contain>
assert_out() {
  if grep -Fq -- "$2" <<<"$OUT"; then pass "$1: output names $2"; else fail "$1: output lacks $2"; fi
}

# assert_no_out <name> <fixed text that the output must not contain>
assert_no_out() {
  if grep -Fq -- "$2" <<<"$OUT"; then fail "$1: output unexpectedly names $2"; else pass "$1: output lacks $2"; fi
}

n=0
# fresh: a project directory in $PROJECT with the four files copied from the repository.
fresh() {
  n=$((n + 1))
  PROJECT="$TMP/project$n"
  mkdir -p "$PROJECT/.claude" "$PROJECT/config/json-schemas"
  cp "$ROOT/qodana.yaml" "$PROJECT/qodana.yaml"
  cp "$ROOT/.claude/settings.json" "$PROJECT/.claude/settings.json"
  cp "$ROOT/$SCHEMA" "$PROJECT/$SCHEMA"
  cp "$ROOT/$PIN" "$PROJECT/$PIN"
  # No linter is pinned, so a project that passes the schema stage is refused by the linter check that follows it.
  sed -i.bak -E 's/^linter:.*/linter: not-a-linter/' "$PROJECT/qodana.yaml"
  rm "$PROJECT/qodana.yaml.bak"
}

# run_launcher: runs the launcher on $PROJECT and records its output and exit status. The launcher starts in an
# environment built from nothing: `env -i` with the PATH, a HOME and a TMPDIR inside the test's temporary directory and
# the work directory is the whole environment, so no XDG_CACHE_HOME or other variable of the caller reaches it.
run_launcher() {
  CODE=0
  OUT=$(env -i PATH="$PATH" HOME="$TMP" TMPDIR="$TMP" QODANA_WORK_DIR="$TMP/work$n" \
    bash "$LAUNCHER" "$PROJECT" 2>&1) || CODE=$?
}

# replace_in_pin <key> <new line>: replaces the line of the key in the pin of $PROJECT.
replace_in_pin() {
  sed -i.bak -E "s|^$1=.*|$2|" "$PROJECT/$PIN"
  rm "$PROJECT/$PIN.bak"
}

# --- the intact project ------------------------------------------------------------------------------

fresh
run_launcher
assert_code "intact project" 1
assert_out "intact project" "qodana.yaml must pin linter"
assert_no_out "intact project" "claude-code-settings"

# --- the copy ----------------------------------------------------------------------------------------

fresh
pinned=$(sed -n 's/^sha256=//p' "$PROJECT/$PIN")
printf ' ' >>"$PROJECT/$SCHEMA"
actual=$(shasum -a 256 "$PROJECT/$SCHEMA" | cut -d' ' -f1)
run_launcher
assert_code "one byte appended to the copy" 1
assert_out "one byte appended to the copy" "$pinned"
assert_out "one byte appended to the copy" "$actual"

fresh
rm "$PROJECT/$SCHEMA"
run_launcher
assert_code "missing copy" 1
assert_out "missing copy" "claude-code-settings.json must be a regular file"

fresh
mv "$PROJECT/$SCHEMA" "$TMP/target$n.json"
ln -s "$TMP/target$n.json" "$PROJECT/$SCHEMA"
run_launcher
assert_code "copy as a symbolic link" 1
assert_out "copy as a symbolic link" "claude-code-settings.json must be a regular file"

# --- the pin -----------------------------------------------------------------------------------------

fresh
replace_in_pin source "source=https://raw.githubusercontent.com/SchemaStore/schemastore/master/src/schemas/json/claude-code-settings.json"
run_launcher
assert_code "source names a branch" 1
assert_out "source names a branch" "source"

fresh
replace_in_pin source "source=https://example.com/SchemaStore/schemastore/5e3e9063eb6dc7aec2bbe2cbbf851533610af7b7/src/schemas/json/claude-code-settings.json"
run_launcher
assert_code "source names another host" 1
assert_out "source names another host" "source"

fresh
replace_in_pin sha256 "sha256=NOT-A-CHECKSUM"
run_launcher
assert_code "malformed sha256" 1
assert_out "malformed sha256" "sha256"

fresh
sed -i.bak '/^sha256=/d' "$PROJECT/$PIN"
rm "$PROJECT/$PIN.bak"
run_launcher
assert_code "missing sha256" 1
assert_out "missing sha256" "sha256= exactly once"

fresh
source_line=$(grep '^source=' "$PROJECT/$PIN")
printf '%s\n' "$source_line" >>"$PROJECT/$PIN"
run_launcher
assert_code "repeated source" 1
assert_out "repeated source" "source= exactly once"

fresh
rm "$PROJECT/$PIN"
run_launcher
assert_code "missing pin" 1
assert_out "missing pin" "claude-code-settings.properties must be a regular file"

fresh
mv "$PROJECT/$PIN" "$TMP/target$n.properties"
ln -s "$TMP/target$n.properties" "$PROJECT/$PIN"
run_launcher
assert_code "pin as a symbolic link" 1
assert_out "pin as a symbolic link" "claude-code-settings.properties must be a regular file"

# --- the reference -----------------------------------------------------------------------------------

fresh
sed -i.bak -E 's|^( *"[$]schema": *)"[^"]*"|\1"https://json.schemastore.org/claude-code-settings.json"|' "$PROJECT/.claude/settings.json"
rm "$PROJECT/.claude/settings.json.bak"
run_launcher
assert_code "remote schema reference" 1
assert_out "remote schema reference" "$KEY"

fresh
sed -i.bak -E '/^ *"[$]schema":/d' "$PROJECT/.claude/settings.json"
rm "$PROJECT/.claude/settings.json.bak"
run_launcher
assert_code "missing schema reference" 1
assert_out "missing schema reference" "$KEY"

fresh
rm "$PROJECT/.claude/settings.json"
run_launcher
assert_code "missing settings" 1
assert_out "missing settings" ".claude/settings.json must be a regular file"

echo "summary: $passed passed, $failed failed"
if [[ $failed -ne 0 ]]; then exit 1; fi
