#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for two stages of qodana.sh.
# The schema stage: every case builds a project directory that holds only qodana.yaml, .claude/settings.json and the
# vendored Claude Code settings schema with its pin, damages one of them, and runs the launcher on that directory. The
# launcher refuses before it looks for Docker. The intact case gets past the schema stage and stops at the linter check,
# because its qodana.yaml pins no linter on purpose.
# The image stage: every case runs the launcher on a project that passes every earlier check, with a fake `docker` first
# on the PATH and the real `timeout`, and reads what the launcher asked the fake to do. The fake pulls, stalls or fails
# as the case scripts it. Still no case starts a container or touches the network.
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

# run_launcher [VAR=value ...]: runs the launcher on $PROJECT and records its output and exit status. The launcher starts
# in an environment built from nothing: `env -i` with the PATH, a HOME and a TMPDIR inside the test's temporary directory,
# the work directory and the variables of the case is the whole environment, so no XDG_CACHE_HOME or other variable of
# the caller reaches it.
run_launcher() {
  CODE=0
  OUT=$(env -i PATH="$PATH" HOME="$TMP" TMPDIR="$TMP" QODANA_WORK_DIR="$TMP/work$n" "$@" \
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

# Without sha256sum the launcher takes shasum, and without both it refuses. The PATH of these cases holds only links to
# the real tools that the launcher runs up to the linter check.
mkdir "$TMP/tools"
for tool in bash cut dirname grep head sed shasum; do
  ln -s "$(command -v "$tool")" "$TMP/tools/$tool"
done
fresh
run_launcher PATH="$TMP/tools"
assert_out "only shasum" "qodana.yaml must pin linter"
fresh
rm "$TMP/tools/shasum"
run_launcher PATH="$TMP/tools"
assert_code "no hasher" 1
assert_out "no hasher" "qodana: neither sha256sum nor shasum is on PATH"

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

# --- the image stage ---------------------------------------------------------------------------------

# A fixture reference of the accepted form. It is made up, so a bump of the real pin never touches this test.
IMAGE="jetbrains/qodana-jvm-community:2000.1@sha256:$(printf 'abcdef0123456789%.0s' 1 2 3 4)"
PLUGIN_ID=io.axoniq.ide.intellij
PLUGIN_VERSION=9.9.9
ELAPSED=0

# image_case <present|absent> <scripted pull behaviour: ok, fail or stall, one word per attempt>: a project that passes
# every check before the image stage, a work directory that already holds the verified plugin zip (so the launcher never
# calls curl) and a fake docker. $CASE collects what the fake records.
image_case() {
  local present="$1" zip_source zip
  shift
  fresh
  sed -i.bak -E "s|^linter:.*|linter: ${IMAGE}|" "$PROJECT/qodana.yaml"
  rm "$PROJECT/qodana.yaml.bak"
  CASE="$TMP/case$n"
  BIN="$CASE/bin"
  zip_source="$CASE/zip-source"
  zip="$TMP/work$n/plugins/$PLUGIN_ID-$PLUGIN_VERSION.zip"
  mkdir -p "$BIN" "$zip_source/IdeaPlugin/lib" "$PROJECT/.qodana" "$(dirname "$zip")"
  (cd "$zip_source" && zip -q -r "$zip" IdeaPlugin)
  printf 'id=%s\nversion=%s\nsha256=%s\n' "$PLUGIN_ID" "$PLUGIN_VERSION" \
    "$(shasum -a 256 "$zip" | cut -d' ' -f1)" >"$PROJECT/.qodana/axon-plugin.properties"
  if [[ "$present" == present ]]; then : >"$CASE/image-present"; fi
  printf '%s\n' "$@" >"$CASE/pull-plan"
  {
    printf '#!/usr/bin/env bash\nCASE=%q\n' "$CASE"
    cat <<'FAKE'
echo "$*" >>"$CASE/calls"
case "$1" in
  image)
    [[ -f "$CASE/image-present" ]]
    exit
    ;;
  pull)
    echo "$2" >>"$CASE/pull-args"
    attempt=$(wc -l <"$CASE/pull-args" | tr -d ' ')
    case "$(sed -n "${attempt}p" "$CASE/pull-plan")" in
      ok) exit 0 ;;
      stall) exec sleep 30 ;;
      *) exit 1 ;;
    esac
    ;;
  run)
    echo run >>"$CASE/run-calls"
    printf '%s\n' "$@" >>"$CASE/run-args"
    exit 0
    ;;
  *) exit 1 ;;
esac
FAKE
  } >"$BIN/docker"
  chmod +x "$BIN/docker"
}

# run_image_stage [VAR=value ...]: runs the launcher under `env -i` with the PATH that puts the fake docker first, a
# HOME and a TMPDIR inside the test's temporary directory, the work directory and the variables of the case.
run_image_stage() {
  local started="$SECONDS"
  CODE=0
  OUT=$(env -i PATH="$BIN:$PATH" HOME="$TMP" TMPDIR="$TMP" QODANA_WORK_DIR="$TMP/work$n" "$@" \
    bash "$LAUNCHER" "$PROJECT" 2>&1) || CODE=$?
  ELAPSED=$((SECONDS - started))
}

# count_lines <file>: the number of lines of a file the fake may not have written.
count_lines() {
  if [[ -f "$1" ]]; then wc -l <"$1" | tr -d ' '; else echo 0; fi
}

# assert_count <name> <what> <file> <expected>
assert_count() {
  local actual
  actual=$(count_lines "$3")
  if [[ "$actual" == "$4" ]]; then pass "$1: $2 $4"; else fail "$1: $2 $actual, expected $4"; fi
}

# assert_pulled_fixture <name>: every pull asked for exactly the fixture reference.
assert_pulled_fixture() {
  local others=x
  if [[ -f "$CASE/pull-args" ]]; then others=$(grep -v -x -F -- "$IMAGE" "$CASE/pull-args" || true); fi
  if [[ -z "$others" ]]; then
    pass "$1: pulled the reference of qodana.yaml"
  else
    fail "$1: pulled something else than the reference of qodana.yaml"
  fi
}

# assert_analysis <name>: one analysis started, for the fixture reference, with `--pull never`.
assert_analysis() {
  assert_count "$1" "analyses started" "$CASE/run-calls" 1
  local after_pull=''
  if [[ -f "$CASE/run-args" ]]; then after_pull=$(grep -x -F -A1 -- '--pull' "$CASE/run-args" | sed -n '2p' || true); fi
  if [[ "$after_pull" == never ]] && grep -q -x -F -- "$IMAGE" "$CASE/run-args"; then
    pass "$1: analysis runs the reference with --pull never"
  else
    fail "$1: analysis lacks --pull never or the reference"
  fi
}

# assert_fast <name>: the case ended long before the 30 seconds that a stalled fake pull would take.
assert_fast() {
  if [[ $ELAPSED -lt 20 ]]; then pass "$1: ended in $ELAPSED s"; else fail "$1: took $ELAPSED s"; fi
}

image_case present
run_image_stage
assert_code "image present" 0
assert_count "image present" "pulls" "$CASE/pull-args" 0
assert_analysis "image present"
assert_no_out "image present" "pulling"

image_case absent ok
run_image_stage
assert_code "first pull succeeds" 0
assert_count "first pull succeeds" "pulls" "$CASE/pull-args" 1
assert_pulled_fixture "first pull succeeds"
if grep -Eq "pulled ${IMAGE} in [0-9]+ seconds" <<<"$OUT"; then
  pass "first pull succeeds: output reports the elapsed seconds"
else
  fail "first pull succeeds: output lacks the elapsed seconds"
fi
assert_analysis "first pull succeeds"

image_case absent stall ok
run_image_stage QODANA_PULL_TIMEOUT_SECONDS=1
assert_code "first pull stalls" 0
assert_count "first pull stalls" "pulls" "$CASE/pull-args" 2
assert_pulled_fixture "first pull stalls"
assert_out "first pull stalls" "time limit of 1 s"
assert_out "first pull stalls" "trying once more"
assert_analysis "first pull stalls"
assert_fast "first pull stalls"

image_case absent fail ok
run_image_stage
assert_code "first pull fails" 0
assert_count "first pull fails" "pulls" "$CASE/pull-args" 2
assert_pulled_fixture "first pull fails"
assert_out "first pull fails" "failed with status 1"
assert_analysis "first pull fails"

image_case absent fail fail
run_image_stage
assert_code "both pulls fail" 1
assert_count "both pulls fail" "pulls" "$CASE/pull-args" 2
assert_count "both pulls fail" "analyses started" "$CASE/run-calls" 0
assert_out "both pulls fail" "$IMAGE"
assert_out "both pulls fail" "two attempts"
assert_out "both pulls fail" "QODANA_PULL_TIMEOUT_SECONDS"

image_case absent stall stall
run_image_stage QODANA_PULL_TIMEOUT_SECONDS=1
assert_code "both pulls stall" 1
assert_count "both pulls stall" "pulls" "$CASE/pull-args" 2
assert_count "both pulls stall" "analyses started" "$CASE/run-calls" 0
assert_out "both pulls stall" "two attempts"
assert_fast "both pulls stall"

image_case absent ok
run_image_stage QODANA_PULL_TIMEOUT_SECONDS=abc
assert_code "malformed pull timeout" 2
assert_out "malformed pull timeout" "QODANA_PULL_TIMEOUT_SECONDS"
assert_no_out "malformed pull timeout" "abc"
assert_count "malformed pull timeout" "docker calls" "$CASE/calls" 0

image_case absent ok
run_image_stage QODANA_PULL_TIMEOUT_SECONDS=0
assert_code "zero pull timeout" 2
assert_out "zero pull timeout" "QODANA_PULL_TIMEOUT_SECONDS"
assert_count "zero pull timeout" "docker calls" "$CASE/calls" 0

echo "summary: $passed passed, $failed failed"
if [[ $failed -ne 0 ]]; then exit 1; fi
