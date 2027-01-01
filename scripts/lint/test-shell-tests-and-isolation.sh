#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the shell-tests-and-isolation step. The cases run the step on fixture repositories whose tests are fixtures,
# so the step never runs the tests of this repository from here. A case aimed at one check asserts that check's own
# message, because a skip or failure notice of another step can match a looser pattern.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# ---------------------------------------------------------------------------------------------------------------------
# Shell tests

D=$TMP/shell
make_env "$D"
run_lint "$D" shell-tests-and-isolation
assert_code "shell tests pass" 0
assert_eq "shell tests: tracked tests ran, the untracked one did not" \
  "$(sort "$D/shell-tests.log" | tr '\n' ' ')" "nested ok "
touch "$D/fail-shell-test"
run_lint "$D" shell-tests-and-isolation
assert_code "a failing shell test" 1
assert_out "a failing shell test: the step fails" '^fail +shell-tests-and-isolation'

# ---------------------------------------------------------------------------------------------------------------------
# Shell tests: the environment of every repository script a test starts. The step runs each test with the variables of
# a GitHub Actions runner set to decoys, with a bash startup hook that reports every `*.sh` script (not a `test-*` one)
# that a test starts with its inherited environment, and with an `env` that reports every such script that a test starts
# with the PATH of the caller.

# write_target_fixture <repo>: scripts/target.sh, the script that the fixture tests start. It prints one fixed line and
# exits 7, so a fixture test can prove that the hook changes neither its output nor its exit status.
write_target_fixture() {
  cat >"$1/scripts/target.sh" <<'TARGET'
#!/usr/bin/env bash
echo target-ran
exit 7
TARGET
  chmod +x "$1/scripts/target.sh"
}

# write_fixture_test <repo> <name>, with the start commands on standard input: a fixture test that runs them (they set
# `out` and `status` from the start of target.sh), checks the line and the exit status of target.sh, and prints
# `fixture-pass <name>` (it exits 1 and prints `fixture-fail <name>` otherwise).
write_fixture_test() {
  local start
  start=$(cat)
  mkdir -p "$(dirname "$1/$2")"
  cat >"$1/$2" <<TEST
#!/usr/bin/env bash
$start
if [[ \$out == target-ran && \$status -eq 7 ]]; then
  echo "fixture-pass $2"
else
  echo "fixture-fail $2: out=\$out status=\$status"
  exit 1
fi
TEST
}

# The positive fixture: the test starts its script through `env -i` with a PATH of its own, and runs a `bash -c` command
# and an executable without a `.sh` name with its inherited environment, which the step must not report. It records the
# decoys it sees.
D=$TMP/hostile-ok
make_env "$D"
rm "$D/repo/scripts/test-untracked.sh"
write_target_fixture "$D/repo"
cat >"$D/repo/scripts/test-isolated.sh" <<'TEST'
#!/usr/bin/env bash
out=$(env -i PATH=/nowhere "$(command -v bash)" scripts/target.sh) && status=0 || status=$?
if [[ $out == target-ran && $status -eq 7 ]]; then
  echo "fixture-pass scripts/test-isolated.sh"
else
  echo "fixture-fail scripts/test-isolated.sh: out=$out status=$status"
  exit 1
fi
bash -c 'echo inline-command >/dev/null'
env LC_ALL=C cat scripts/target.sh >/dev/null
env -i "$(command -v cat)" scripts/test-isolated.sh >/dev/null
cp scripts/target.sh "$FAKE_DIR/tool"
"$FAKE_DIR/tool" >/dev/null || true
{
  for name in GITHUB_ACTIONS CI GITHUB_REPOSITORY GITHUB_SHA GITHUB_BASE_REF GITHUB_HEAD_REF GITHUB_EVENT_NAME; do
    echo "$name=${!name:-unset}"
  done
  for name in GITHUB_OUTPUT GITHUB_STEP_SUMMARY GITHUB_ENV GITHUB_PATH GITHUB_STATE; do
    if [[ -f ${!name:-} && ! -s ${!name:-} ]]; then echo "$name=empty file"; else echo "$name=wrong"; fi
  done
  if [[ -d ${RUNNER_TEMP:-} ]]; then echo "RUNNER_TEMP=directory"; else echo "RUNNER_TEMP=wrong"; fi
  if [[ -n ${JAVA_HOME:-} && ! -e ${JAVA_HOME:-} ]]; then echo "JAVA_HOME=missing path"; else echo "JAVA_HOME=wrong"; fi
  echo "GH_TOKEN=${GH_TOKEN:-unset}"
  echo "GITHUB_TOKEN=${GITHUB_TOKEN:-unset}"
} >"$FAKE_DIR/decoys.log"
echo "token=${GH_TOKEN:+yes}${GITHUB_TOKEN:+yes}" >>"$FAKE_DIR/shell-tests-token.log"
TEST
chmod +x "$D/repo/scripts/test-isolated.sh"
commit_all "$D/repo" "positive fixture"
EXTRA_ENV='GH_TOKEN=secret-one GITHUB_TOKEN=secret-two' run_lint "$D" shell-tests-and-isolation
assert_code "isolated shell test" 0
assert_out "isolated shell test: the step passes" '^ok +shell-tests-and-isolation'
assert_no_out "isolated shell test: nothing is reported" '^inherited '
assert_out "isolated shell test: the fixture test passed on its own" '^fixture-pass scripts/test-isolated\.sh$'
assert_eq "isolated shell test: the test saw the decoys of a runner, and no token" "$(cat "$D/decoys.log")" \
  "GITHUB_ACTIONS=true
CI=true
GITHUB_REPOSITORY=decoy/inherited
GITHUB_SHA=fedcba9876543210fedcba9876543210fedcba98
GITHUB_BASE_REF=decoy-base
GITHUB_HEAD_REF=decoy-head
GITHUB_EVENT_NAME=decoy-event
GITHUB_OUTPUT=empty file
GITHUB_STEP_SUMMARY=empty file
GITHUB_ENV=empty file
GITHUB_PATH=empty file
GITHUB_STATE=empty file
RUNNER_TEMP=directory
JAVA_HOME=missing path
GH_TOKEN=unset
GITHUB_TOKEN=unset"
assert_no_out "isolated shell test: lint.sh itself never saw GITHUB_ACTIONS" '^::group::'
assert_eq "isolated shell test: no shell test sees a token" "$(sort -u "$D/shell-tests-token.log")" "token="
assert_no_out "isolated shell test: the tokens are never printed" 'secret-'

# The negative fixtures: four ways to start a script with the inherited environment, three ways to hand the PATH of the
# caller on, and a start without any PATH. Each fixture test passes on its own.
D=$TMP/hostile-bad
make_env "$D"
rm "$D/repo/scripts/test-untracked.sh"
write_target_fixture "$D/repo"
write_fixture_test "$D/repo" scripts/test-isolated.sh <<'START'
out=$(env -i PATH="$PATH" PATH=/nowhere "$(command -v bash)" scripts/target.sh) && status=0 || status=$?
START
write_fixture_test "$D/repo" scripts/test-path.sh <<'START'
out=$(env -i PATH="$PATH" bash scripts/target.sh) && status=0 || status=$?
START
write_fixture_test "$D/repo" scripts/test-path-after-fakes.sh <<'START'
base_env=(FILE=/nowhere/file.sh "PATH=/nowhere:$PATH")
out=$(env -i "${base_env[@]}" scripts/target.sh one.sh) && status=0 || status=$?
START
write_fixture_test "$D/repo" scripts/test-no-path.sh <<'START'
out=$(env -i HOME=/nowhere "$(command -v bash)" scripts/target.sh) && status=0 || status=$?
START
write_fixture_test "$D/repo" scripts/test-path-renamed.sh <<'START'
callers=$PATH
out=$(exec env -i PATH="$callers" "$(command -v bash)" scripts/target.sh) && status=0 || status=$?
START
write_fixture_test "$D/repo" scripts/test-inherits.sh <<'START'
out=$(bash scripts/target.sh) && status=0 || status=$?
START
write_fixture_test "$D/repo" scripts/test-denylist.sh <<'START'
out=$(env -u GITHUB_ACTIONS -u GITHUB_REPOSITORY bash scripts/target.sh) && status=0 || status=$?
START
write_fixture_test "$D/repo" scripts/sub/test-prefix.sh <<'START'
root=$(cd "$(dirname "$0")/../.." && pwd)
out=$(FIXTURE_VARIABLE=1 "$root/scripts/target.sh") && status=0 || status=$?
START
write_fixture_test "$D/repo" scripts/test-copy.sh <<'START'
copy=$(mktemp -d)
cp scripts/target.sh "$copy/target.sh"
out=$(bash "$copy/target.sh") && status=0 || status=$?
rm -rf "$copy"
START
commit_all "$D/repo" "negative fixtures"
run_lint "$D" shell-tests-and-isolation
assert_code "inherited environment" 1
assert_out "inherited environment: the step fails" '^fail +shell-tests-and-isolation'
assert_out "inherited environment: the summary names the step" 'failed steps: shell-tests-and-isolation'
assert_out "inherited environment: the message names the owner of the rule" '\(\.claude/CLAUDE\.md, Build Rules\)'
assert_eq "inherited environment: one report line per negative fixture" \
  "$(grep -c '^inherited environment: ' <<<"$OUT")" "4"
assert_out "inherited environment: a plain start is reported" \
  '^inherited environment: scripts/test-inherits\.sh started scripts/target\.sh$'
assert_out "inherited environment: an env that only unsets names is reported" \
  '^inherited environment: scripts/test-denylist\.sh started scripts/target\.sh$'
assert_out "inherited environment: an assignment prefix and the shebang are reported" \
  '^inherited environment: scripts/sub/test-prefix\.sh started scripts/target\.sh$'
assert_out "inherited environment: a copy in a temporary directory is reported" \
  '^inherited environment: scripts/test-copy\.sh started .*/target\.sh$'
assert_no_out "the isolated fixture is not reported" '^inherited [A-Za-z]+: scripts/test-isolated\.sh'
assert_eq "inherited PATH: one report line per negative fixture" "$(grep '^inherited PATH: ' <<<"$OUT")" \
  "inherited PATH: scripts/test-no-path.sh started scripts/target.sh
inherited PATH: scripts/test-path-after-fakes.sh started scripts/target.sh
inherited PATH: scripts/test-path-renamed.sh started scripts/target.sh
inherited PATH: scripts/test-path.sh started scripts/target.sh"
assert_eq "inherited environment: every fixture test passed on its own" "$(grep -c '^fixture-pass ' <<<"$OUT")" "9"
assert_no_out "inherited environment: no fixture test failed on its own" '^fixture-fail '

D=$TMP/shell-tests-usage
run_check_script "$D" "$SCRIPT_DIR/lint/shell-tests-and-isolation.sh"
assert_code "shell-tests-and-isolation.sh: no work directory is a usage error" 2
assert_out "shell-tests-and-isolation.sh: no work directory is a usage error" \
  '^usage: shell-tests-and-isolation\.sh <work-dir>$'

finish
