#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for lint.sh. Every case runs the script against a temporary git repository, with fake
# `actionlint`, `zizmor`, `typos` and the other lint tools first on a PATH that holds nothing else but symlinks to the
# few real tools the script needs. The fakes stand in for every tool but ripgrep and jq, which the latin-script cases run
# for real because the verdict of that step is theirs. The PATH of a case holds no perl. Each fake logs its name, its
# arguments and whether GH_TOKEN is set, and fails when a marker file says so. So the tests prove which command every step runs, that GH_TOKEN and GITHUB_TOKEN reach zizmor
# only (and no tool at all when zizmor is not selected), how the script reports a missing tool, what it skips locally
# and never skips under `--ci`, and that the tool list and the workflow wiring match the real
# `.github/workflows/ci.yml`: the Lint job's two invocations together cover every step once, and only the zizmor
# invocation has the job token. They never run a step on the real repository, so the `shell-tests` step of the Lint job
# (which runs this file) cannot recurse into itself.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
REAL_ROOT=$(cd "$SCRIPT_DIR/.." && pwd)
LINT="$SCRIPT_DIR/lint.sh"
BASH_BIN=$(command -v bash)

# No user or system git configuration may change how the fixture repositories behave.
export GIT_CONFIG_GLOBAL=/dev/null
export GIT_CONFIG_NOSYSTEM=1

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

# The real tools lint.sh may call. They are linked into one directory so that PATH can be restricted to it: a `docker`
# or `typos` that the machine has must never leak into a case that expects it to be absent.
SYSBIN="$TMP/sysbin"
mkdir -p "$SYSBIN"
for tool in bash env git xargs mktemp cp rm cat sed awk grep sort tr head tail wc dirname basename touch find printf \
  cksum mkdir ls rg jq; do
  if command -v "$tool" >/dev/null 2>&1; then ln -s "$(command -v "$tool")" "$SYSBIN/$tool"; fi
done
# The loop skips a missing tool silently, and the latin-script cases need the real rg and jq.
if [[ ! -e $SYSBIN/rg || ! -e $SYSBIN/jq ]]; then
  echo "test-lint.sh: rg and jq must be on PATH; run it as mise x -- bash scripts/test-lint.sh" >&2
  exit 1
fi

# The ids of the steps in CI order, and the tools that fake_tools installs under their own names.
STEPS='actionlint zizmor shellcheck editorconfig reuse typos vale latin-script eol renovate compose shell-tests'
FAKE_NAMES='actionlint zizmor shellcheck editorconfig-checker reuse typos vale renovate-config-validator docker gh mise'

passed=0
failed=0
OUT=''
CODE=0

# write_fake_tool <file>: the one script behind every fake tool. It logs `<name> <arguments> [token=yes|]` to calls.log in
# the case directory; `yes` is printed once per token variable the tool sees (GH_TOKEN, GITHUB_TOKEN). `fail-<name>` makes the tool exit 1, `docker-compose-fails` makes `docker compose version` exit 1,
# and `gh auth token` prints the file `gh-token` (and exits 1 when the file is absent).
write_fake_tool() {
  cat >"$1" <<'FAKE'
#!/usr/bin/env bash
name=${0##*/}
printf "%s %s [token=%s]\n" "$name" "$*" "${GH_TOKEN:+yes}${GITHUB_TOKEN:+yes}" >>"$FAKE_DIR/calls.log"
case $name in
docker)
  if [[ ${1:-} == compose && ${2:-} == version ]]; then
    [[ -e $FAKE_DIR/docker-compose-fails ]] && exit 1
    exit 0
  fi
  ;;
gh)
  if [[ ${1:-} == auth && ${2:-} == token ]]; then
    cat "$FAKE_DIR/gh-token" 2>/dev/null || exit 1
    exit 0
  fi
  ;;
esac
[[ -e $FAKE_DIR/fail-$name ]] && exit 1
exit 0
FAKE
  chmod +x "$1"
}

# commit_all <repo> <message>: stages everything and commits with a fixed identity.
commit_all() {
  git -C "$1" add -A
  git -C "$1" -c user.name=lint-test -c user.email=lint-test@example.invalid -c commit.gpgsign=false commit -q -m "$2"
}

# make_repo <repo>: a clean repository with LF line endings, a .gitattributes file, Markdown files, shell scripts
# (two of them tests) and one untracked test script that must never run.
make_repo() {
  local repo=$1
  mkdir -p "$repo/docs" "$repo/scripts/sub" "$repo/.github/workflows"
  git -C "$repo" init -q -b main
  printf '* text=auto eol=lf\n' >"$repo/.gitattributes"
  printf '# Readme\n' >"$repo/README.md"
  printf '# Page\n' >"$repo/docs/a.md"
  printf '{}\n' >"$repo/renovate.json5"
  printf 'name: ci\n' >"$repo/.github/workflows/ci.yml"
  cat >"$repo/scripts/test-ok.sh" <<'TEST'
#!/usr/bin/env bash
echo ok >>"$FAKE_DIR/shell-tests.log"
echo "token=${GH_TOKEN:+yes}${GITHUB_TOKEN:+yes}" >>"$FAKE_DIR/shell-tests-token.log"
[[ ! -e $FAKE_DIR/fail-shell-test ]]
TEST
  cat >"$repo/scripts/sub/test-nested.sh" <<'TEST'
#!/usr/bin/env bash
echo nested >>"$FAKE_DIR/shell-tests.log"
TEST
  commit_all "$repo" fixture
  cat >"$repo/scripts/test-untracked.sh" <<'TEST'
#!/usr/bin/env bash
echo untracked >>"$FAKE_DIR/shell-tests.log"
TEST
}

# make_env <dir>: a case directory with the repository `repo`, an empty fake HOME and one fake of every lint tool.
make_env() {
  local dir=$1 name
  mkdir -p "$dir/home" "$dir/bin" "$dir/tmp"
  : >"$dir/calls.log"
  for name in $FAKE_NAMES; do
    write_fake_tool "$dir/bin/$name"
  done
  make_repo "$dir/repo"
}

# run_lint <dir> args...: runs lint.sh against dir/repo; sets OUT and CODE. The environment is empty but for what the
# script is told, so nothing of the machine's setup (a GH_TOKEN, a GITHUB_ACTIONS flag) leaks in. Set EXTRA_ENV to a
# space-separated list of NAME=value pairs to add to it.
run_lint() {
  local dir=$1
  shift
  CODE=0
  : >"$dir/calls.log"
  # shellcheck disable=SC2086 # EXTRA_ENV is a word list of NAME=value pairs on purpose
  OUT=$(env -i HOME="$dir/home" PATH="$dir/bin:$SYSBIN" TMPDIR="$dir/tmp" FAKE_DIR="$dir" LINT_ROOT="$dir/repo" \
    GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1 ${EXTRA_ENV:-} "$BASH_BIN" "$LINT" "$@" 2>&1) || CODE=$?
}

pass() {
  passed=$((passed + 1))
  echo "ok   - $1"
}

fail() {
  failed=$((failed + 1))
  echo "FAIL - $1"
  if [[ -n ${2:-} ]]; then echo "       $2"; fi
  local line
  while IFS= read -r line; do
    echo "       | $line"
  done <<<"$OUT"
}

# assert_code <name> <expected exit code>
assert_code() {
  if [[ $CODE -eq $2 ]]; then pass "$1: exit $2"; else fail "$1: exit $CODE, expected $2"; fi
}

# assert_out <name> <regex that the output must match>
assert_out() {
  if grep -Eq -- "$2" <<<"$OUT"; then pass "$1: output matches $2"; else fail "$1: output lacks $2"; fi
}

# assert_no_out <name> <regex that the output must not match>
assert_no_out() {
  if grep -Eq -- "$2" <<<"$OUT"; then fail "$1: output unexpectedly matches $2"; else pass "$1: output lacks $2"; fi
}

# assert_eq <name> <actual> <expected>
assert_eq() {
  if [[ $2 == "$3" ]]; then pass "$1"; else fail "$1" "got: $2 / expected: $3"; fi
}

# assert_calls <dir> <name> <regex that one line of calls.log must match>
assert_calls() {
  if grep -Eq -- "$3" "$1/calls.log"; then pass "$2: a call matches $3"; else
    fail "$2: no call matches $3" "calls: $(tr '\n' '|' <"$1/calls.log")"
  fi
}

# assert_no_calls <dir> <name> <regex that no line of calls.log may match>
assert_no_calls() {
  if grep -Eq -- "$3" "$1/calls.log"; then
    fail "$2: a call unexpectedly matches $3" "calls: $(tr '\n' '|' <"$1/calls.log")"
  else pass "$2: no call matches $3"; fi
}

# called_tools <dir>: the tool names of calls.log in order, one line, without the probes docker and gh answer.
called_tools() {
  awk '$0 !~ /^(docker compose version|gh auth token)/ {print $1}' "$1/calls.log" | tr '\n' ' ' | sed 's/ $//'
}

# lint_job: the lint job of the real workflow.
lint_job() {
  awk '/^  lint:/,/^  doctor:/' "$REAL_ROOT/.github/workflows/ci.yml"
}

# workflow_step <name>: the lines of the Lint job's workflow step with that name, up to the next step or the job's end.
workflow_step() {
  lint_job | awk -v name="      - name: $1" '
    $0 == name { found = 1; print; next }
    found && (/^      - / || /^$/) { exit }
    found { print }'
}

# install_args: the `install_args` value of the lint job's mise-action, folded onto one line.
install_args() {
  lint_job | awk '
    /install_args: >-/ { match($0, /^ */); base = RLENGTH; collecting = 1; next }
    collecting {
      match($0, /^ */)
      if (RLENGTH <= base) { exit }
      sub(/^ +/, "")
      line = line (line == "" ? "" : " ") $0
    }
    END { print line }'
}

# ---------------------------------------------------------------------------------------------------------------------
# The script itself, the tool list and the workflow wiring (against the real repository, running nothing)

D=$TMP/meta
make_env "$D"

if [[ -x $LINT ]]; then pass "lint.sh is executable"; else fail "lint.sh is executable" "$LINT"; fi

run_lint "$D" --print-tools
assert_code "print-tools" 0
assert_eq "print-tools equals the install_args of the Lint job, word for word and in order" "$OUT" "$(install_args)"
assert_eq "the Lint job has an install_args value" "$([[ -n $(install_args) ]] && echo yes)" "yes"
assert_out "print-tools ends with ripgrep and jq" ' aqua:BurntSushi/ripgrep jq$'

assert_eq "the Lint job runs scripts/lint.sh in two run steps" \
  "$(lint_job | grep -c '^        run: scripts/lint\.sh --ci')" "2"
assert_eq "the Lint job runs the zizmor step on its own" \
  "$(lint_job | grep -c '^        run: scripts/lint\.sh --ci zizmor$')" "1"
assert_eq "the Lint job runs every other step with --skip zizmor" \
  "$(lint_job | grep -c '^        run: scripts/lint\.sh --ci --skip zizmor$')" "1"
assert_eq "the job token is named once in the Lint job" "$(lint_job | grep -c 'github\.token')" "1"
assert_eq "the zizmor workflow step has the job token" \
  "$(workflow_step 'Run the zizmor check' | grep -c '^          GH_TOKEN: .*github\.token')" "1"
assert_eq "the workflow step of the other checks has no env at all" \
  "$(workflow_step 'Run the other lint checks' | grep -c 'env:\|TOKEN\|secrets\.')" "0"
assert_eq "the Lint job has no token in its job-level env" \
  "$(lint_job | awk '/^    steps:/ {exit} {print}' | grep -c 'TOKEN\|github\.token\|secrets\.')" "0"

run_lint "$D" --list
assert_code "list" 0
assert_eq "list prints the step ids in CI order" "$OUT" "$(tr ' ' '\n' <<<"$STEPS")"
assert_eq "list runs nothing" "$(called_tools "$D")" ""

run_lint "$D" --help
assert_code "help" 0
assert_out "help" 'Usage: lint\.sh'
assert_eq "help runs nothing" "$(called_tools "$D")" ""

# ---------------------------------------------------------------------------------------------------------------------
# All fakes pass: every tool once, in CI order, with the job's exact arguments

D=$TMP/all
make_env "$D"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" --ci
assert_code "all pass" 0
assert_eq "all pass: every tool is called once, in CI order" "$(called_tools "$D")" \
  "actionlint zizmor shellcheck editorconfig-checker reuse typos vale renovate-config-validator docker"
assert_calls "$D" "all pass: actionlint" '^actionlint  \[token=\]$'
assert_calls "$D" "all pass: zizmor" '^zizmor --no-progress \.github/workflows \.github/actions \[token=yes\]$'
assert_calls "$D" "all pass: shellcheck" '^shellcheck scripts/sub/test-nested\.sh scripts/test-ok\.sh \[token=\]$'
assert_calls "$D" "all pass: editorconfig-checker" '^editorconfig-checker  \[token=\]$'
assert_calls "$D" "all pass: reuse" '^reuse lint \[token=\]$'
assert_calls "$D" "all pass: typos" \
  '^typos --isolated --config _typos\.toml --force-exclude \.gitattributes .*README\.md .*docs/a\.md .*\[token=\]$'
assert_calls "$D" "all pass: vale" '^vale --no-global --config \.vale\.ini README\.md docs/a\.md \[token=\]$'
assert_calls "$D" "all pass: renovate-config-validator" '^renovate-config-validator --strict renovate\.json5 \[token=\]$'
assert_calls "$D" "all pass: docker" '^docker compose config --quiet \[token=\]$'
assert_eq "all pass: both tracked shell tests ran, the untracked one did not" \
  "$(sort "$D/shell-tests.log" | tr '\n' ' ')" "nested ok "
assert_out "all pass: summary" '12 steps, 12 passed, 0 failed, 0 skipped, 0 partial'
assert_out "all pass: latin-script" '^ok +latin-script'
assert_no_out "all pass: the token never appears" 'job-token'
ALL_TOOLS=$(called_tools "$D")

# ---------------------------------------------------------------------------------------------------------------------
# The two invocations of the real Lint job together are the full run, and only the zizmor one has the job token

D=$TMP/union
make_env "$D"
union=''
ci_runs=$(lint_job | sed -n 's/^        run: scripts\/lint\.sh //p')
assert_eq "the workflow has two lint.sh invocations to replay" "$(grep -c . <<<"$ci_runs")" "2"
while IFS= read -r ci_line; do
  read -r -a ci_args <<<"$ci_line"
  if [[ $ci_line == *--skip* ]]; then
    # The workflow gives this step no token.
    run_lint "$D" "${ci_args[@]}"
    assert_code "CI invocation '$ci_line' without a token" 0
    assert_no_calls "$D" "CI invocation '$ci_line': no tool sees a token" 'token=yes'
    assert_eq "CI invocation '$ci_line': no shell test sees a token" "$(sort -u "$D/shell-tests-token.log")" "token="
    assert_out "CI invocation '$ci_line': the excluded step is named" 'excluded by --skip: zizmor'
    assert_no_out "CI invocation '$ci_line': the run is not announced as partial" 'PARTIAL'
    assert_out "CI invocation '$ci_line': latin-script ran" '^ok +latin-script'
  else
    EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" "${ci_args[@]}"
    assert_code "CI invocation '$ci_line' with the job token" 0
    assert_calls "$D" "CI invocation '$ci_line': zizmor is online" '^zizmor --no-progress .* \[token=yes\]$'
  fi
  union="$union $(called_tools "$D")"
done <<<"$ci_runs"
assert_eq "the union of the two CI invocations calls every tool of a full run exactly once" \
  "$(tr ' ' '\n' <<<"$union" | grep . | sort | tr '\n' ' ')" "$(tr ' ' '\n' <<<"$ALL_TOOLS" | sort | tr '\n' ' ')"

# ---------------------------------------------------------------------------------------------------------------------
# --skip: every step but the named ones, and always named in the output

D=$TMP/skip
make_env "$D"
run_lint "$D" --skip zizmor
assert_code "--skip zizmor" 0
assert_eq "--skip zizmor: every tool but zizmor, in CI order" "$(called_tools "$D")" \
  "actionlint shellcheck editorconfig-checker reuse typos vale renovate-config-validator docker"
assert_out "--skip zizmor: a notice names the excluded step" '^notice: excluded by --skip: zizmor'
assert_out "--skip zizmor: the summary names the excluded step" '^  excluded by --skip: zizmor$'
assert_out "--skip zizmor: the summary counts eleven steps" '11 steps, 11 passed, 0 failed, 0 skipped, 0 partial'
run_lint "$D" --ci --skip zizmor --skip typos
assert_code "--ci --skip zizmor --skip typos" 0
assert_eq "--skip twice: both are left out" "$(called_tools "$D")" \
  "actionlint shellcheck editorconfig-checker reuse vale renovate-config-validator docker"
assert_out "--skip twice under --ci: both are named" 'excluded by --skip: zizmor typos'
touch "$D/fail-typos"
run_lint "$D" --ci --skip zizmor
assert_code "--ci --skip zizmor with a failing step" 1
assert_out "--ci --skip zizmor with a failing step: the failure is named" 'failed steps: typos'
rm "$D/fail-typos"
run_lint "$D" --skip
assert_code "--skip without a step" 2
run_lint "$D" --skip nonsense
assert_code "--skip of an unknown step" 2
assert_out "--skip of an unknown step: says so" 'unknown step to skip: nonsense'
run_lint "$D" --skip zizmor typos
assert_code "--skip with a step argument" 2
assert_out "--skip with a step argument: says why" 'cannot be combined'
run_lint "$D" --skip actionlint --skip zizmor --skip shellcheck --skip editorconfig --skip reuse --skip typos --skip vale \
  --skip latin-script --skip eol --skip renovate --skip compose --skip shell-tests
assert_code "--skip of every step" 2
assert_eq "usage errors call no tool" "$(called_tools "$D")" ""

# ---------------------------------------------------------------------------------------------------------------------
# One failing tool: every later step still runs, and the run names the failure

D=$TMP/fail
make_env "$D"
touch "$D/fail-typos"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" --ci
assert_code "typos fails" 1
assert_eq "typos fails: every later step still runs" "$(called_tools "$D")" \
  "actionlint zizmor shellcheck editorconfig-checker reuse typos vale renovate-config-validator docker"
assert_out "typos fails: the step result names typos" '^fail +typos'
assert_out "typos fails: the summary names typos" 'failed steps: typos'
assert_out "typos fails: summary counts" '12 steps, 11 passed, 1 failed'

# ---------------------------------------------------------------------------------------------------------------------
# Arguments

D=$TMP/args
make_env "$D"
run_lint "$D" nonsense
assert_code "unknown step" 2
assert_out "unknown step" 'unknown step or option: nonsense'
assert_eq "unknown step: no tool is called" "$(called_tools "$D")" ""
run_lint "$D" typos --nonsense
assert_code "unknown option" 2
assert_eq "unknown option: no tool is called" "$(called_tools "$D")" ""
run_lint "$D" typos vale
assert_code "typos vale" 0
assert_eq "typos vale: only those two, in that order" "$(called_tools "$D")" "typos vale"
run_lint "$D" vale typos
assert_eq "vale typos: CI order wins" "$(called_tools "$D")" "typos vale"

# ---------------------------------------------------------------------------------------------------------------------
# A missing tool

D=$TMP/missing
make_env "$D"
rm "$D/bin/typos"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D"
assert_code "missing tool" 1
assert_out "missing tool: names the tool" 'missing.*typos'
assert_out "missing tool: names the fix" 'mise install'
assert_out "missing tool: names the mise form" 'mise x -- scripts/lint\.sh'
assert_eq "missing tool: no step ran" "$(called_tools "$D")" ""
run_lint "$D" vale
assert_code "missing tool of an unselected step" 0
assert_eq "missing tool of an unselected step: the selected step ran" "$(called_tools "$D")" "vale"
assert_no_calls "$D" "the script never calls mise" '^mise '

# ---------------------------------------------------------------------------------------------------------------------
# The job token

D=$TMP/token
make_env "$D"
EXTRA_ENV='GH_TOKEN=secret-one' run_lint "$D" zizmor actionlint
assert_code "GH_TOKEN" 0
assert_calls "$D" "GH_TOKEN: zizmor is online with the token" '^zizmor --no-progress \.github/workflows \.github/actions \[token=yes\]$'
assert_calls "$D" "GH_TOKEN: every other tool sees none" '^actionlint  \[token=\]$'
assert_no_calls "$D" "GH_TOKEN: gh is not asked" '^gh '
assert_no_out "GH_TOKEN: the token is never printed" 'secret-one'
assert_out "GH_TOKEN: the run is complete" '2 steps, 2 passed, 0 failed, 0 skipped, 0 partial'

# Without zizmor in the selection, a token in the environment reaches no tool and no shell test.
rm -f "$D/shell-tests-token.log"
EXTRA_ENV='GH_TOKEN=secret-one GITHUB_TOKEN=secret-two' run_lint "$D" actionlint shell-tests
assert_code "tokens without zizmor" 0
assert_calls "$D" "tokens without zizmor: actionlint sees none" '^actionlint  \[token=\]$'
assert_eq "tokens without zizmor: a shell test sees none" "$(sort -u "$D/shell-tests-token.log")" "token="
assert_no_calls "$D" "tokens without zizmor: gh is not asked" '^gh '
assert_no_out "tokens without zizmor: the tokens are never printed" 'secret-'
EXTRA_ENV='GH_TOKEN=secret-one GITHUB_TOKEN=secret-two' run_lint "$D" --ci --skip zizmor
assert_code "tokens under --ci --skip zizmor" 0
assert_no_calls "$D" "tokens under --ci --skip zizmor: no tool sees one" 'token=yes'
EXTRA_ENV='GH_TOKEN=secret-one GITHUB_TOKEN=secret-two' run_lint "$D" zizmor shellcheck
assert_calls "$D" "both tokens with zizmor: zizmor gets one" '^zizmor --no-progress .* \[token=yes\]$'
assert_calls "$D" "both tokens with zizmor: shellcheck sees none" '^shellcheck .* \[token=\]$'

EXTRA_ENV='GITHUB_TOKEN=secret-two' run_lint "$D" zizmor
assert_calls "$D" "GITHUB_TOKEN: zizmor is online with the token" '^zizmor --no-progress .* \[token=yes\]$'
assert_no_out "GITHUB_TOKEN: the token is never printed" 'secret-two'

printf 'secret-three\n' >"$D/gh-token"
run_lint "$D" zizmor
assert_code "gh auth token" 0
assert_calls "$D" "gh auth token: zizmor is online with the token" '^zizmor --no-progress .* \[token=yes\]$'
assert_no_out "gh auth token: the token is never printed" 'secret-three'
rm "$D/gh-token"

run_lint "$D" zizmor
assert_code "no token locally" 0
assert_calls "$D" "no token locally: zizmor runs offline" \
  '^zizmor --offline --no-progress \.github/workflows \.github/actions \[token=\]$'
assert_out "no token locally: a notice says the online audits were skipped" 'notice: .*zizmor.*online audits'
assert_out "no token locally: the summary marks the run partial" '1 partial'
assert_out "no token locally: the summary explains the partial step" 'partial zizmor:'
assert_out "no token locally: the run is announced as partial" 'lint: PARTIAL'

run_lint "$D" --ci zizmor
assert_code "no token under --ci" 1
assert_no_calls "$D" "no token under --ci: zizmor is not run offline" '^zizmor '
assert_out "no token under --ci: the step fails" '^fail +zizmor'

rm "$D/bin/gh"
run_lint "$D" zizmor
assert_code "no token and no gh" 0
assert_calls "$D" "no token and no gh: zizmor runs offline" '^zizmor --offline '

# ---------------------------------------------------------------------------------------------------------------------
# Compose

D=$TMP/compose
make_env "$D"
touch "$D/docker-compose-fails"
run_lint "$D" compose
assert_code "compose plugin missing locally" 0
assert_no_calls "$D" "compose plugin missing locally: config is not run" '^docker compose config'
assert_out "compose plugin missing locally: notice" 'notice: .*compose'
assert_out "compose plugin missing locally: skipped" '1 skipped'
run_lint "$D" --ci compose
assert_code "compose plugin missing under --ci" 1
assert_out "compose plugin missing under --ci: the step fails" '^fail +compose'

rm "$D/docker-compose-fails" "$D/bin/docker"
run_lint "$D" compose
assert_code "no docker locally" 0
assert_out "no docker locally: skipped" '1 skipped'
run_lint "$D" --ci compose
assert_code "no docker under --ci" 1

# ---------------------------------------------------------------------------------------------------------------------
# Line endings

D=$TMP/eol
make_env "$D"
run_lint "$D" eol
assert_code "clean repository" 0
assert_out "clean repository: passed" '1 step, 1 passed'

printf 'untracked\n' >"$D/repo/untracked.txt"
run_lint "$D" eol
assert_code "an untracked file does not matter" 0

printf 'edit\n' >>"$D/repo/README.md"
before=$(git -C "$D/repo" ls-files -s | cksum)
run_lint "$D" eol
assert_code "modified tracked file locally" 0
assert_out "modified tracked file locally: commit-first notice" 'notice: .*commit'
assert_out "modified tracked file locally: skipped" '1 skipped'
run_lint "$D" --ci eol
assert_code "modified tracked file under --ci" 1
assert_out "modified tracked file under --ci: the step fails" '^fail +eol'
after=$(git -C "$D/repo" ls-files -s | cksum)
assert_eq "the real index is unchanged" "$after" "$before"
assert_eq "the real index has nothing staged" "$(git -C "$D/repo" diff --cached --name-only | wc -l | tr -d ' ')" "0"

D=$TMP/crlf
make_env "$D"
rm "$D/repo/.gitattributes"
git -C "$D/repo" rm -q --cached .gitattributes
printf 'a\r\nb\r\n' >"$D/repo/crlf.txt"
commit_all "$D/repo" "commit CRLF before the attributes"
printf '* text=auto eol=lf\n' >"$D/repo/.gitattributes"
commit_all "$D/repo" "set the attributes"
before=$(git -C "$D/repo" ls-files -s | cksum)
run_lint "$D" eol
assert_code "CRLF committed before .gitattributes" 1
assert_out "CRLF committed before .gitattributes: the step fails" '^fail +eol'
after=$(git -C "$D/repo" ls-files -s | cksum)
assert_eq "CRLF case: the real index is unchanged" "$after" "$before"
assert_eq "CRLF case: the temporary index is removed" "$(find "$D/tmp" -type f | wc -l | tr -d ' ')" "0"
run_lint "$D" eol
assert_eq "eol: no temporary file is left after a second run" "$(find "$D/tmp" -type f | wc -l | tr -d ' ')" "0"

# ---------------------------------------------------------------------------------------------------------------------
# Shell tests

D=$TMP/shell
make_env "$D"
run_lint "$D" shell-tests
assert_code "shell tests pass" 0
assert_eq "shell tests: tracked tests ran, the untracked one did not" "$(sort "$D/shell-tests.log" | tr '\n' ' ')" "nested ok "
touch "$D/fail-shell-test"
run_lint "$D" shell-tests
assert_code "a failing shell test" 1
assert_out "a failing shell test: the step fails" '^fail +shell-tests'

# ---------------------------------------------------------------------------------------------------------------------
# Shell tests: the environment of every repository script a test starts. The step runs each test with the variables of
# a GitHub Actions runner set to decoys and with a bash startup hook that reports every `*.sh` script (not a `test-*`
# one) that a test starts with its inherited environment.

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

# The positive fixture: the test starts its script through `env -i` and runs a `bash -c` command and an executable
# without a `.sh` name with its inherited environment, which the hook must not report. It records the decoys it sees.
D=$TMP/hostile-ok
make_env "$D"
rm "$D/repo/scripts/test-untracked.sh"
write_target_fixture "$D/repo"
cat >"$D/repo/scripts/test-isolated.sh" <<'TEST'
#!/usr/bin/env bash
out=$(env -i PATH="$PATH" bash scripts/target.sh) && status=0 || status=$?
if [[ $out == target-ran && $status -eq 7 ]]; then
  echo "fixture-pass scripts/test-isolated.sh"
else
  echo "fixture-fail scripts/test-isolated.sh: out=$out status=$status"
  exit 1
fi
bash -c 'echo inline-command >/dev/null'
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
EXTRA_ENV='GH_TOKEN=secret-one GITHUB_TOKEN=secret-two' run_lint "$D" shell-tests
assert_code "isolated shell test" 0
assert_out "isolated shell test: the step passes" '^ok +shell-tests'
assert_no_out "isolated shell test: nothing is reported" '^inherited environment: '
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

# The negative fixtures: four ways to start a script with the inherited environment. Each fixture test passes on its own.
D=$TMP/hostile-bad
make_env "$D"
rm "$D/repo/scripts/test-untracked.sh"
write_target_fixture "$D/repo"
write_fixture_test "$D/repo" scripts/test-isolated.sh <<'START'
out=$(env -i PATH="$PATH" bash scripts/target.sh) && status=0 || status=$?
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
run_lint "$D" shell-tests
assert_code "inherited environment" 1
assert_out "inherited environment: the step fails" '^fail +shell-tests'
assert_out "inherited environment: the summary names the step" 'failed steps: shell-tests'
assert_eq "inherited environment: one report line per negative fixture" "$(grep -c '^inherited environment: ' <<<"$OUT")" "4"
assert_out "inherited environment: a plain start is reported" \
  '^inherited environment: scripts/test-inherits\.sh started scripts/target\.sh$'
assert_out "inherited environment: an env that only unsets names is reported" \
  '^inherited environment: scripts/test-denylist\.sh started scripts/target\.sh$'
assert_out "inherited environment: an assignment prefix and the shebang are reported" \
  '^inherited environment: scripts/sub/test-prefix\.sh started scripts/target\.sh$'
assert_out "inherited environment: a copy in a temporary directory is reported" \
  '^inherited environment: scripts/test-copy\.sh started .*/target\.sh$'
assert_no_out "inherited environment: the isolated fixture is not reported" '^inherited environment: scripts/test-isolated\.sh'
assert_eq "inherited environment: every fixture test passed on its own" "$(grep -c '^fixture-pass ' <<<"$OUT")" "5"
assert_no_out "inherited environment: no fixture test failed on its own" '^fixture-fail '

# ---------------------------------------------------------------------------------------------------------------------
# Latin script: the step runs the real rg and jq. Every letter outside ASCII is written as a printf octal escape, so this
# file holds none and needs no allowlist entry: U+0416 is \320\226, U+03C3 is \317\203, U+65E5 is \346\227\245, U+00E9 is
# \303\251, U+00DF is \303\237, U+00B5 is \302\265, U+2139 is \342\204\271, U+2014 is \342\200\224 and the combining
# acute U+0301 is \314\201.

D=$TMP/latin
make_env "$D"
printf '# Mixed\nName: \320\226a\na \317\203 \346\227\245\n' >"$D/repo/docs/mixed.md"
commit_all "$D/repo" "mixed script fixture"
run_lint "$D" latin-script
assert_code "latin-script: letters outside the Latin script" 1
assert_out "latin-script: the step fails" '^fail +latin-script'
assert_out "latin-script: a Cyrillic letter, column in characters" '^docs/mixed\.md:2:7: U\+0416$'
assert_out "latin-script: a Greek letter" '^docs/mixed\.md:3:3: U\+03C3$'
assert_out "latin-script: a Han character after a Greek letter, column 5 and not the byte offset" \
  '^docs/mixed\.md:3:5: U\+65E5$'
assert_eq "latin-script: three findings and no other line of the file" "$(grep -c '^docs/' <<<"$OUT")" "3"
assert_out "latin-script: the hint names the allowlist" 'governance/latin-script-allowlist\.txt'
assert_eq "latin-script: the output is ASCII only" "$(LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"
run_lint "$D" --ci latin-script
assert_code "latin-script under --ci" 1
assert_eq "latin-script under --ci: the same three findings" "$(grep -c '^docs/mixed\.md:[0-9]*:[0-9]*: U+' <<<"$OUT")" "3"
printf -- '--max-count=1\n' >"$D/rgrc"
EXTRA_ENV="RIPGREP_CONFIG_PATH=$D/rgrc" run_lint "$D" latin-script
assert_code "latin-script with a ripgrep config of the developer" 1
assert_eq "latin-script: a personal ripgrep config changes nothing" \
  "$(grep -c '^docs/mixed\.md:[0-9]*:[0-9]*: U+' <<<"$OUT")" "3"

# write_allowlist: the allowlist of the case in $D, one line per argument.
write_allowlist() {
  mkdir -p "$D/repo/governance"
  printf '%s\n' "$@" >"$D/repo/governance/latin-script-allowlist.txt"
}

write_allowlist "# U+0416 and U+03C3 are test data of the fixture" "" "docs/mixed.md U+0416 U+03C3"
run_lint "$D" latin-script
assert_code "latin-script allowlist: two of three code points listed" 1
assert_out "latin-script allowlist: the unlisted letter is reported" '^docs/mixed\.md:3:5: U\+65E5$'
assert_no_out "latin-script allowlist: the listed letters are not reported" 'U\+(0416|03C3)$'
printf '\320\226\n' >"$D/repo/docs/other.md"
commit_all "$D/repo" "a second file with the same letter"
run_lint "$D" latin-script
assert_out "latin-script allowlist: an entry covers its own file only" '^docs/other\.md:1:1: U\+0416$'
git -C "$D/repo" rm -q docs/other.md
commit_all "$D/repo" "remove the second file"
write_allowlist "docs/mixed.md"$'\t'"U+0416  U+03C3   U+65E5"
run_lint "$D" latin-script
assert_code "latin-script allowlist: every code point listed, tabs and repeated spaces between them" 0
assert_out "latin-script allowlist: the step passes" '^ok +latin-script'

write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5" "docs/gone.md U+0416"
run_lint "$D" latin-script
assert_code "latin-script allowlist: an entry for a file that is not tracked" 1
assert_out "latin-script allowlist: stale entry, the file is gone" \
  '^governance/latin-script-allowlist\.txt:2: .*stale entry: docs/gone\.md is not a tracked text file'
write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5 U+0436"
run_lint "$D" latin-script
assert_code "latin-script allowlist: a code point the file does not hold" 1
assert_out "latin-script allowlist: stale entry, the code point is absent" \
  '^governance/latin-script-allowlist\.txt:1: .*stale entry: docs/mixed\.md no longer holds U\+0436'
write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5 U+0041"
run_lint "$D" latin-script
assert_code "latin-script allowlist: a Latin letter listed" 1
assert_out "latin-script allowlist: U+0041 is not flagged by the step" \
  '^governance/latin-script-allowlist\.txt:1: .*U\+0041 is not a letter the step flags'
write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5 U+00B5"
run_lint "$D" latin-script
assert_code "latin-script allowlist: a Common letter listed" 1
assert_out "latin-script allowlist: U+00B5 is not flagged by the step" \
  '^governance/latin-script-allowlist\.txt:1: .*U\+00B5 is not a letter the step flags'
for malformed in "docs/mixed.md U+41G" "docs/mixed.md" "docs/mixed.md U+D800"; do
  write_allowlist "$malformed"
  run_lint "$D" latin-script
  assert_code "latin-script allowlist: malformed line '$malformed'" 1
  assert_out "latin-script allowlist: malformed line '$malformed' is named" \
    '^governance/latin-script-allowlist\.txt:1: .*malformed line'
done
write_allowlist "docs/mixed.md U+0416 U+03C3 U+65E5" "docs/mixed.md U+0416"
run_lint "$D" latin-script
assert_code "latin-script allowlist: a path listed twice" 1
assert_out "latin-script allowlist: the second line names the first" \
  '^governance/latin-script-allowlist\.txt:2: .*docs/mixed\.md is listed twice \(first on line 1\)'

D=$TMP/latin-ok
make_env "$D"
mkdir -p "$D/repo/assets"
printf '\303\251 \303\237 \302\265 \342\204\271 \342\200\224 e\314\201\n' >"$D/repo/docs/latin.md"
printf '\000\320\226\n' >"$D/repo/assets/blob.bin"
commit_all "$D/repo" "passing fixtures"
printf '\320\226\n' >"$D/repo/docs/untracked.md"
run_lint "$D" latin-script
assert_code "latin-script: Latin letters, Common letters, a binary and an untracked file" 0
assert_out "latin-script: the step passes" '^ok +latin-script'
write_allowlist "assets/blob.bin U+0416"
run_lint "$D" latin-script
assert_code "latin-script allowlist: an entry for a binary file" 1
assert_out "latin-script allowlist: a binary file is not a text file" \
  '^governance/latin-script-allowlist\.txt:1: .*stale entry: assets/blob\.bin is not a tracked text file'

D=$TMP/latin-space
make_env "$D"
printf '\320\226\n' >"$D/repo/docs/with space.md"
commit_all "$D/repo" "a name with a space"
run_lint "$D" latin-script
assert_code "latin-script: a file name with a space" 1
assert_out "latin-script: the path survives the space" '^docs/with space\.md:1:1: U\+0416$'

D=$TMP/latin-utf8
make_env "$D"
printf 'ok \377\n\320\226\n' >"$D/repo/docs/bad.txt"
commit_all "$D/repo" "a file that is not valid UTF-8"
run_lint "$D" latin-script
assert_code "latin-script: a file that is not valid UTF-8" 1
assert_out "latin-script: the first ill-formed line is named" \
  '^docs/bad\.txt:1: not valid UTF-8, so its letters cannot be read$'
assert_no_out "latin-script: the letters of that file are not read" '^docs/bad\.txt:2:'

D=$TMP/latin-path
make_env "$D"
printf 'ascii\n' >"$D/repo/docs/"$'\320\226'".md"
commit_all "$D/repo" "a file name in another script"
run_lint "$D" latin-script
assert_code "latin-script: a file name in another script" 1
assert_out "latin-script: the path is escaped and its letter named" '^docs/<U\+0416>\.md: the path holds U\+0416$'
assert_eq "latin-script: the output is ASCII only" "$(LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"

D=$TMP/latin-tools
make_env "$D"
mkdir "$D/sysbin-without-rg-and-jq"
for tool_path in "$SYSBIN"/*; do
  case ${tool_path##*/} in
  rg | jq) ;;
  *) ln -s "$(readlink "$tool_path")" "$D/sysbin-without-rg-and-jq/${tool_path##*/}" ;;
  esac
done
EXTRA_ENV="PATH=$D/bin:$D/sysbin-without-rg-and-jq" run_lint "$D" latin-script
assert_code "latin-script without rg and jq" 1
assert_out "latin-script without rg and jq: names both tools" 'missing tool\(s\) for the selected steps: rg jq'
assert_out "latin-script without rg and jq: names the fix" 'mise install'
assert_no_out "latin-script without rg and jq: no step ran" '==> latin-script'

# ---------------------------------------------------------------------------------------------------------------------
# GitHub Actions: log groups, annotations and the step summary

D=$TMP/gha
make_env "$D"
touch "$D/fail-typos"
EXTRA_ENV="GITHUB_ACTIONS=true GITHUB_STEP_SUMMARY=$D/summary.md GH_TOKEN=job-token" run_lint "$D" --ci
assert_code "GitHub Actions" 1
assert_eq "GitHub Actions: one group per step" "$(grep -c '^::group::' <<<"$OUT")" "12"
assert_eq "GitHub Actions: every group is closed" "$(grep -c '^::endgroup::' <<<"$OUT")" "12"
assert_out "GitHub Actions: a failed step prints an error" '^::error title=lint::typos failed'
assert_eq "GitHub Actions: only the failed step prints an error" "$(grep -c '^::error' <<<"$OUT")" "1"
assert_eq "GitHub Actions: one summary row per step" "$(grep -c '^| [a-z-]* | [a-z]* | [0-9]* |$' "$D/summary.md")" "12"
assert_eq "GitHub Actions: the summary row of the failed step" "$(grep -c '^| typos | failed | [0-9]* |$' "$D/summary.md")" "1"

D=$TMP/plain
make_env "$D"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" --ci
assert_no_out "outside GitHub Actions: no log groups" '^::group::'

echo
echo "$passed passed, $failed failed"
if [[ $failed -ne 0 ]]; then exit 1; fi
