#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests of what the launcher qodana.sh does before the analysis. Every case runs it on a project
# directory that holds only the files the launcher reads, with a fake `docker` first on the PATH, so no case starts a
# container or touches the network.
# The image stage: the project passes every earlier check, and the case reads what the launcher asked the fake to do.
# The fake pulls, stalls or fails as the case scripts it. The `timeout` is the real one.
# The refusals: the same project is damaged in one place, and the launcher names the damage and ends before it calls
# docker.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
ROOT=$(cd "$SCRIPT_DIR/.." && pwd)
LAUNCHER="$SCRIPT_DIR/qodana.sh"
SCHEMA=config/json-schemas/claude-code-settings.json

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
# fresh: a project directory in $PROJECT with qodana.yaml, the Claude Code settings, their schema and its pin, copied
# from the repository.
fresh() {
  n=$((n + 1))
  PROJECT="$TMP/project$n"
  mkdir -p "$PROJECT/.claude" "$PROJECT/config/json-schemas"
  cp "$ROOT/qodana.yaml" "$PROJECT/qodana.yaml"
  cp "$ROOT/.claude/settings.json" "$PROJECT/.claude/settings.json"
  cp "$ROOT/$SCHEMA" "$PROJECT/$SCHEMA"
  cp "$ROOT/${SCHEMA%.json}.properties" "$PROJECT/${SCHEMA%.json}.properties"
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

# --- the image stage ---------------------------------------------------------------------------------

# A fixture reference of the accepted form. It is made up, so a bump of the real pin never touches this test.
IMAGE="jetbrains/qodana-jvm-community:2000.1@sha256:$(printf 'abcdef0123456789%.0s' 1 2 3 4)"
PLUGIN_ID=io.axoniq.ide.intellij
PLUGIN_VERSION=9.9.9
PLUGIN_PIN=.qodana/axon-plugin.properties
ELAPSED=0

# replace_line <file> <key> <new line>: replaces the line of the key in a file of $PROJECT.
replace_line() {
  sed -i.bak -E "s|^$2[=:].*|$3|" "$PROJECT/$1"
  rm "$PROJECT/$1.bak"
}

# pin_plugin: packs what lies in the zip-source directory of the case as the plugin zip in the work directory, and pins
# it in the project.
pin_plugin() {
  local zip="$TMP/work$n/plugins/$PLUGIN_ID-$PLUGIN_VERSION.zip"
  mkdir -p "$PROJECT/.qodana" "$(dirname "$zip")"
  rm -f "$zip"
  (cd "$CASE/zip-source" && zip -q -r "$zip" .)
  printf 'id=%s\nversion=%s\nsha256=%s\n' "$PLUGIN_ID" "$PLUGIN_VERSION" \
    "$(shasum -a 256 "$zip" | cut -d' ' -f1)" >"$PROJECT/$PLUGIN_PIN"
}

# image_case <present|absent> <scripted pull behaviour: ok, fail or stall, one word per attempt>: a project that passes
# every check before the image stage, a work directory that already holds the verified plugin zip (so the launcher never
# calls curl) and a fake docker. $CASE collects what the fake records.
image_case() {
  local present="$1"
  shift
  fresh
  replace_line qodana.yaml linter "linter: $IMAGE"
  CASE="$TMP/case$n"
  BIN="$CASE/bin"
  mkdir -p "$BIN" "$CASE/zip-source/IdeaPlugin/lib"
  pin_plugin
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

# --- the refusals ------------------------------------------------------------------------------------

# refused <damage> <text of the refusal> [VAR=value ...]: the launcher refuses the damaged project of image_case with
# this text, before it calls docker. It ends there, so it prints no second line of its own.
refused() {
  local name="$1" text="$2"
  shift 2
  run_launcher PATH="$BIN:$PATH" "$@"
  assert_code "$name" 1
  assert_out "$name" "$text"
  grep '^qodana: ' <<<"$OUT" >"$CASE/lines" || true
  assert_count "$name" "lines of the launcher" "$CASE/lines" 1
  assert_count "$name" "docker calls" "$CASE/calls" 0
}

# refused_line <file> <key> <new line> <text of the refusal>: a project whose one damage is this line.
refused_line() {
  image_case present
  replace_line "$1" "$2" "$3"
  refused "$1 with '$3'" "$4"
}

CODE=0
OUT=$(env -i PATH="$PATH" HOME="$TMP" bash "$LAUNCHER" one two 2>&1) || CODE=$?
assert_code "two arguments" 2
assert_out "two arguments" "usage: scripts/qodana.sh [project-dir]"

image_case present
mkdir "$PROJECT/.idea"
refused "an .idea directory" "already contains .idea/"

image_case present
rm "$PROJECT/qodana.yaml"
refused "no qodana.yaml" "qodana.yaml is missing"

image_case present
printf ' ' >>"$PROJECT/$SCHEMA"
refused "a changed settings schema" "$SCHEMA has SHA-256"

image_case present
ln -s "$PROJECT/qodana.yaml" "$PROJECT/.qodana/entry-points.xml"
refused "entry points as a symbolic link" ".qodana/entry-points.xml must be a regular file"

image_case present
echo '<project/>' >"$PROJECT/.qodana/entry-points.xml"
cat >"$BIN/git" <<'FAKE'
#!/usr/bin/env bash
echo "no hash"
FAKE
chmod +x "$BIN/git"
refused "entry points without a hash" "could not hash .qodana/entry-points.xml"

refused_line qodana.yaml linter "linter: jetbrains/qodana-jvm-community:2000.1" "qodana.yaml must pin linter"

# The tools that the launcher checks for one after the other, on a PATH that holds only links to the real tools it runs
# before the first of these checks.
image_case present
mkdir "$TMP/tools"
for tool in bash cut dirname grep head sed; do
  ln -s "$(command -v "$tool")" "$TMP/tools/$tool"
done
refused "no SHA-256 command" "neither sha256sum nor shasum is on PATH" PATH="$TMP/tools"
ln -s "$(command -v shasum)" "$TMP/tools/shasum"
for tool in docker timeout curl unzip; do
  refused "no $tool" "qodana: $tool is not on PATH" PATH="$TMP/tools"
  ln -s "$BIN/docker" "$TMP/tools/$tool"
done

image_case present
rm "$PROJECT/$PLUGIN_PIN"
refused "no plugin pin" "$PLUGIN_PIN must be a regular file"

image_case present
mv "$PROJECT/$PLUGIN_PIN" "$CASE/pin"
ln -s "$CASE/pin" "$PROJECT/$PLUGIN_PIN"
refused "the plugin pin as a symbolic link" "$PLUGIN_PIN must be a regular file"

image_case present
replace_line "$PLUGIN_PIN" version ""
refused "no plugin version" "$PLUGIN_PIN must contain version= exactly once"

image_case present
echo "version=$PLUGIN_VERSION" >>"$PROJECT/$PLUGIN_PIN"
refused "a repeated plugin version" "$PLUGIN_PIN must contain version= exactly once"

refused_line "$PLUGIN_PIN" id "id=another.plugin" "the plugin id must be $PLUGIN_ID"
refused_line "$PLUGIN_PIN" version "version=latest" "the plugin version must be dotted numbers"
refused_line "$PLUGIN_PIN" sha256 "sha256=NOT-A-CHECKSUM" "the plugin sha256 must be 64 lower-case hexadecimal"

image_case present
rm "$TMP/work$n/plugins/"*.zip
cat >"$BIN/curl" <<'FAKE'
#!/usr/bin/env bash
while [[ "$1" != --output ]]; do shift; done
echo "not the pinned zip" >"$2"
FAKE
chmod +x "$BIN/curl"
refused "a download with another checksum" "$PLUGIN_ID $PLUGIN_VERSION zip has SHA-256"
if [[ -z "$(ls "$TMP/work$n/plugins")" ]]; then
  pass "a download with another checksum: neither kept nor unpacked"
else
  fail "a download with another checksum: something is left in the plugins directory"
fi

image_case present
mkdir "$CASE/zip-source/Another"
pin_plugin
refused "a plugin zip with a second directory" "exactly one top-level directory IdeaPlugin"

image_case present
rmdir "$CASE/zip-source/IdeaPlugin/lib"
pin_plugin
refused "a plugin zip without lib/" "exactly one top-level directory IdeaPlugin with a lib/ directory"

echo "summary: $passed passed, $failed failed"
if [[ $failed -ne 0 ]]; then exit 1; fi
