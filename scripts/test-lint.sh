#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for lint.sh. Every case runs the script against a temporary git repository, with fake
# `actionlint`, `zizmor`, `typos` and the other lint tools first on a PATH that holds nothing else but symlinks to the
# few real tools the script needs. The fakes stand in for every tool but ripgrep and jq, which the latin-script cases run
# for real because the verdict of that step is theirs, and the link-cycles cases run the real awk and sort on fixture
# repositories, because the verdict of that step is theirs too. The claude-md-citations cases run the real git, awk and
# sort on fixture repositories for the same reason. The renovate cases run the real awk of the note check on
# fixture `renovate.json5` files, while the config validator of that step stays a fake. The claude-tracking cases run the
# real git, because the verdict of that step is git's view of the tree, and the skill-mapping cases run the real git and
# jq on fixture repositories for the same reason. The fake `node` plays the GSD
# generator of the claude-md step: it answers `runtime-identity` and `generate-claude-md` from case files. The PATH of a
# case holds no perl. Each fake logs its name, its arguments and whether GH_TOKEN is set, and fails when a marker file
# says so. So the tests prove which command every step runs, that GH_TOKEN and GITHUB_TOKEN reach zizmor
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
  cksum mkdir ls rg jq diff; do
  if command -v "$tool" >/dev/null 2>&1; then ln -s "$(command -v "$tool")" "$SYSBIN/$tool"; fi
done
# The loop skips a missing tool silently, and the latin-script cases need the real rg and jq.
if [[ ! -e $SYSBIN/rg || ! -e $SYSBIN/jq ]]; then
  echo "test-lint.sh: rg and jq must be on PATH; run it as mise x -- bash scripts/test-lint.sh" >&2
  exit 1
fi

# The ids of the steps in CI order, and the tools that fake_tools installs under their own names.
STEPS='actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-tracking skill-mapping'
STEPS+=' claude-md claude-md-citations link-cycles eol renovate compose shell-tests'
FAKE_NAMES='actionlint zizmor shellcheck editorconfig-checker reuse typos vale renovate-config-validator docker gh mise node'

passed=0
failed=0
OUT=''
CODE=0

# write_fake_tool <file>: the one script behind every fake tool. It logs `<name> <arguments> [token=yes|]` to calls.log in
# the case directory; `yes` is printed once per token variable the tool sees (GH_TOKEN, GITHUB_TOKEN). `fail-<name>` makes the tool exit 1, `docker-compose-fails` makes `docker compose version` exit 1,
# and `gh auth token` prints the file `gh-token` (and exits 1 when the file is absent).
# The fake `node` stands in for the GSD generator. The claude-md step starts it under `env -i`, so FAKE_DIR is not in its
# environment and the fake finds the case directory from its own path. `node <tools> runtime-identity` prints the identity
# JSON (the files `node-package` and `node-version` replace the package name and the version, `fail-identity` makes it
# exit 1). `node <tools> generate-claude-md --output <file>` exits 1 with a line on standard error when `fail-node`
# exists; otherwise it replaces the file with `generated-claude-md` when that exists, appends the profile placeholder of
# the case (`profile-placeholder`) when the file has no profile section, as GSD does, and prints `generate-json` (by
# default: action updated, no fallback section). Every run of the fake `node` also writes the variables that GSD reads to
# node-env.log.
write_fake_tool() {
  cat >"$1" <<'FAKE'
#!/usr/bin/env bash
name=${0##*/}
FAKE_DIR=${FAKE_DIR:-$(cd "${0%/*}/.." && pwd)}
printf "%s %s [token=%s]\n" "$name" "$*" "${GH_TOKEN:+yes}${GITHUB_TOKEN:+yes}" >>"$FAKE_DIR/calls.log"
case $name in
node)
  printf 'GSD_RUNTIME=%s GSD_WORKSTREAM=%s GSD_HOME=%s HOME=%s LINT_ROOT=%s\n' "${GSD_RUNTIME:-unset}" \
    "${GSD_WORKSTREAM:-unset}" "${GSD_HOME:-unset}" "${HOME:-unset}" "${LINT_ROOT:-unset}" >>"$FAKE_DIR/node-env.log"
  case ${2:-} in
  runtime-identity)
    [[ -e $FAKE_DIR/fail-identity ]] && { echo "fake node: identity failed" >&2; exit 1; }
    package=@opengsd/gsd-core
    [[ -f $FAKE_DIR/node-package ]] && package=$(cat "$FAKE_DIR/node-package")
    version=1.0.0
    [[ -f $FAKE_DIR/node-version ]] && version=$(cat "$FAKE_DIR/node-version")
    printf '{"packageName":"%s","version":"%s"}\n' "$package" "$version"
    exit 0
    ;;
  generate-claude-md)
    output=''
    previous=''
    for argument in "$@"; do
      [[ $previous == --output ]] && output=$argument
      previous=$argument
    done
    [[ -e $FAKE_DIR/fail-node ]] && { echo "fake node: cannot read .planning/codebase/STACK.md" >&2; exit 1; }
    [[ -f $FAKE_DIR/generated-claude-md ]] && cat "$FAKE_DIR/generated-claude-md" >"$output"
    if ! grep -q '^<!-- GSD:profile-start' "$output"; then
      printf '\n' >>"$output"
      cat "$FAKE_DIR/profile-placeholder" >>"$output"
    fi
    if [[ -f $FAKE_DIR/generate-json ]]; then
      cat "$FAKE_DIR/generate-json"
    else
      printf '{"action":"updated","sections_generated":["project","skills"],"sections_fallback":[],"sections_skipped":[]}\n'
    fi
    exit 0
    ;;
  esac
  ;;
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

# profile_section: the Developer Profile section that `generate-claude-md` appends when a file has none. The fixture's
# .claude/CLAUDE.md holds it, and the fake `node` appends it from the case's profile-placeholder file.
profile_section() {
  cat <<'PROFILE'
<!-- GSD:profile-start -->

## Developer Profile

> Profile not yet configured. Run `/gsd-profile-user` to generate your developer profile.
> This section is managed by `generate-claude-profile` -- do not edit manually.
<!-- GSD:profile-end -->
PROFILE
}

# write_claude_md <file>: the fixture's .claude/CLAUDE.md. Hand text sits outside the markers, a hand line mentions a
# marker inside a sentence (it is no marker), and the generated sections are project, skills and the profile.
write_claude_md() {
  cat >"$1" <<'CLAUDE'
# Fixture instructions

Hand text before the sections.

<!-- GSD:project-start source:PROJECT.md -->

## Project

Fixture project text.
<!-- GSD:project-end -->

A hand line that mentions <!-- GSD:project-start --> and <!-- GSD:project-end --> inside a sentence.

<!-- GSD:skills-start source:skills/ -->

## Project Skills

| Skill   | Description      | Path                              |
| ------- | ---------------- | --------------------------------- |
| fixture | A fixture skill. | `.claude/skills/fixture/SKILL.md` |
<!-- GSD:skills-end -->

Hand text between the sections.

CLAUDE
  profile_section >>"$1"
  cat >>"$1" <<'CLAUDE'

## Hand section

Hand text after the sections.
CLAUDE
}

# make_repo <repo>: a clean repository with LF line endings, a .gitattributes file, Markdown files, shell scripts
# (two of them tests), the GSD pin and a .claude/CLAUDE.md with generated sections, one untracked test script that must
# never run, and the untracked GSD installation that the claude-md step runs (an empty file, the fake `node` answers).
make_repo() {
  local repo=$1
  mkdir -p "$repo/docs" "$repo/scripts/sub" "$repo/.github/workflows" "$repo/governance" "$repo/.claude" "$repo/.planning"
  git -C "$repo" init -q -b main
  printf '* text=auto eol=lf\n' >"$repo/.gitattributes"
  printf '# Readme\n' >"$repo/README.md"
  printf '# Page\n' >"$repo/docs/a.md"
  printf '{}\n' >"$repo/renovate.json5"
  printf 'name: ci\n' >"$repo/.github/workflows/ci.yml"
  printf '1.0.0\n' >"$repo/governance/gsd-version"
  # The inputs of the skill-mapping step: nothing is mapped and nothing is listed.
  printf '{"agent_skills": {}}\n' >"$repo/.planning/config.json"
  printf '# The skills that no agent loads, each under its reason.\n' >"$repo/governance/unmapped-skills.txt"
  write_claude_md "$repo/.claude/CLAUDE.md"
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
  mkdir -p "$repo/.claude/gsd-core/bin"
  : >"$repo/.claude/gsd-core/bin/gsd-tools.cjs"
}

# make_env <dir>: a case directory with the repository `repo`, an empty fake HOME and one fake of every lint tool.
make_env() {
  local dir=$1 name
  mkdir -p "$dir/home" "$dir/bin" "$dir/tmp"
  : >"$dir/calls.log"
  : >"$dir/node-env.log"
  profile_section >"$dir/profile-placeholder"
  for name in $FAKE_NAMES; do
    write_fake_tool "$dir/bin/$name"
  done
  make_repo "$dir/repo"
}

# run_lint <dir> args...: runs lint.sh against dir/repo; sets OUT and CODE. The environment is empty but for what the
# script is told, so nothing of the machine's setup (a GH_TOKEN, a GITHUB_ACTIONS flag) leaks in. Set EXTRA_ENV to a
# space-separated list of NAME=value pairs to add to it, and ROOT_OVERRIDE to run against another root than dir/repo.
run_lint() {
  local dir=$1
  shift
  CODE=0
  : >"$dir/calls.log"
  : >"$dir/node-env.log"
  # shellcheck disable=SC2086 # EXTRA_ENV is a word list of NAME=value pairs on purpose
  OUT=$(env -i HOME="$dir/home" PATH="$dir/bin:$SYSBIN" TMPDIR="$dir/tmp" FAKE_DIR="$dir" \
    LINT_ROOT="${ROOT_OVERRIDE:-$dir/repo}" GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1 ${EXTRA_ENV:-} \
    "$BASH_BIN" "$LINT" "$@" 2>&1) || CODE=$?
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

# The claude-md step needs the GSD of governance/gsd-version, which is not committed: the Lint job fetches that release
# in a workflow step of its own, between the mise action and the lint runs.
FETCH_NAME='Fetch the pinned GSD for the claude-md check'
fetch_step=$(workflow_step "$FETCH_NAME")
fetch_line=$(lint_job | grep -n -- "- name: $FETCH_NAME" | cut -d: -f1)
mise_line=$(lint_job | grep -n -- 'uses: jdx/mise-action' | cut -d: -f1)
other_line=$(lint_job | grep -n -- '- name: Run the other lint checks' | cut -d: -f1)
assert_eq "the Lint job has the GSD fetch step" "$([[ -n $fetch_step ]] && echo yes)" "yes"
assert_eq "the GSD fetch step comes after the mise action and before the lint checks" \
  "$([[ $mise_line -lt $fetch_line && $fetch_line -lt $other_line ]] && echo yes)" "yes"
assert_eq "the GSD fetch step reads the pin" "$(grep -c 'cat governance/gsd-version' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step accepts only a plain version" \
  "$(grep -c '\^\[0-9\]+\\\.\[0-9\]+\\\.\[0-9\]+\$' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step packs the pinned release without lifecycle scripts" \
  "$(grep -c 'npm pack --ignore-scripts .*@opengsd/gsd-core@' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step installs nothing and runs no package" \
  "$(grep -c 'npm install\|npm ci\|npx\|pnpm\|yarn' <<<"$fetch_step")" "0"
assert_eq "the GSD fetch step unpacks gsd-core into .claude" \
  "$(grep -c 'tar .* -C \.claude .*package/gsd-core' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step writes the version file from the tarball" \
  "$(grep -c 'package/package\.json | jq -j \.version > \.claude/gsd-core/VERSION' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step stops on the first error" "$(grep -c 'set -euo pipefail' <<<"$fetch_step")" "1"
assert_eq "the GSD fetch step has no env, token, secret or expression" \
  "$(grep -c 'env:\|TOKEN\|secrets\.\|github\.token\|[$]{{' <<<"$fetch_step")" "0"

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
  "actionlint zizmor shellcheck editorconfig-checker reuse typos vale node node renovate-config-validator docker"
assert_calls "$D" "all pass: actionlint" '^actionlint  \[token=\]$'
assert_calls "$D" "all pass: zizmor" '^zizmor --no-progress \.github/workflows \.github/actions \[token=yes\]$'
assert_calls "$D" "all pass: shellcheck" '^shellcheck scripts/sub/test-nested\.sh scripts/test-ok\.sh \[token=\]$'
assert_calls "$D" "all pass: editorconfig-checker" '^editorconfig-checker  \[token=\]$'
assert_calls "$D" "all pass: reuse" '^reuse lint \[token=\]$'
assert_calls "$D" "all pass: typos" \
  '^typos --isolated --config _typos\.toml --force-exclude \.claude/CLAUDE\.md \.gitattributes .*README\.md .*docs/a\.md .*\[token=\]$'
assert_calls "$D" "all pass: vale" \
  '^vale --no-global --config \.vale\.ini \.claude/CLAUDE\.md README\.md docs/a\.md \[token=\]$'
assert_calls "$D" "all pass: node asks the identity of GSD" \
  '^node .*/\.claude/gsd-core/bin/gsd-tools\.cjs runtime-identity --raw \[token=\]$'
assert_calls "$D" "all pass: node regenerates into a temporary copy" \
  '^node .*/\.claude/gsd-core/bin/gsd-tools\.cjs generate-claude-md --output .*/copy\.md \[token=\]$'
assert_calls "$D" \
  "all pass: renovate-config-validator" '^renovate-config-validator --strict renovate\.json5 \[token=\]$'
assert_calls "$D" "all pass: docker" '^docker compose config --quiet \[token=\]$'
assert_eq "all pass: both tracked shell tests ran, the untracked one did not" \
  "$(sort "$D/shell-tests.log" | tr '\n' ' ')" "nested ok "
assert_out "all pass: summary" '17 steps, 17 passed, 0 failed, 0 skipped, 0 partial'
assert_out "all pass: latin-script" '^ok +latin-script'
assert_out "all pass: claude-md-citations" '^ok +claude-md-citations'
assert_out "all pass: link-cycles" '^ok +link-cycles'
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
    assert_out "CI invocation '$ci_line': claude-md-citations ran" '^ok +claude-md-citations'
    assert_out "CI invocation '$ci_line': link-cycles ran" '^ok +link-cycles'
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
  "actionlint shellcheck editorconfig-checker reuse typos vale node node renovate-config-validator docker"
assert_out "--skip zizmor: a notice names the excluded step" '^notice: excluded by --skip: zizmor'
assert_out "--skip zizmor: the summary names the excluded step" '^  excluded by --skip: zizmor$'
assert_out "--skip zizmor: the summary counts sixteen steps" '16 steps, 16 passed, 0 failed, 0 skipped, 0 partial'
run_lint "$D" --ci --skip zizmor --skip typos
assert_code "--ci --skip zizmor --skip typos" 0
assert_eq "--skip twice: both are left out" "$(called_tools "$D")" \
  "actionlint shellcheck editorconfig-checker reuse vale node node renovate-config-validator docker"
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
  --skip latin-script --skip claude-tracking --skip skill-mapping --skip claude-md --skip claude-md-citations \
  --skip link-cycles --skip eol --skip renovate --skip compose --skip shell-tests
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
  "actionlint zizmor shellcheck editorconfig-checker reuse typos vale node node renovate-config-validator docker"
assert_out "typos fails: the step result names typos" '^fail +typos'
assert_out "typos fails: the summary names typos" 'failed steps: typos'
assert_out "typos fails: summary counts" '17 steps, 16 passed, 1 failed'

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
assert_calls "$D" \
  "GH_TOKEN: zizmor is online with the token" '^zizmor --no-progress \.github/workflows \.github/actions \[token=yes\]$'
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
assert_eq "shell tests: tracked tests ran, the untracked one did not" \
  "$(sort "$D/shell-tests.log" | tr '\n' ' ')" "nested ok "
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
assert_no_out "inherited environment: the isolated fixture is not reported" \
  '^inherited environment: scripts/test-isolated\.sh'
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
assert_eq "latin-script under --ci: the same three findings" \
  "$(grep -c '^docs/mixed\.md:[0-9]*:[0-9]*: U+' <<<"$OUT")" "3"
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
# claude-md: the sections between the GSD markers of .claude/CLAUDE.md must equal what generate-claude-md writes. The fake
# `node` plays the generator: by default it leaves the copy of the file as it is (and appends the profile placeholder), so
# the committed file passes; a case file `generated-claude-md` is the text that the generator writes instead.

# edit_claude_md <sed expression>...: rewrites .claude/CLAUDE.md of the repository in $D with sed and commits it.
edit_claude_md() {
  sed "$@" "$D/repo/.claude/CLAUDE.md" >"$D/claude-md.new"
  cat "$D/claude-md.new" >"$D/repo/.claude/CLAUDE.md"
  commit_all "$D/repo" "edit CLAUDE.md"
}

# claude_md_snapshot: remembers .claude/CLAUDE.md of $D, for assert_claude_md_untouched.
claude_md_snapshot() {
  claude_before=$(cksum <"$D/repo/.claude/CLAUDE.md")
}

# assert_claude_md_untouched <name>: the step never writes the file, and it leaves no temporary file behind.
assert_claude_md_untouched() {
  assert_eq "$1: .claude/CLAUDE.md is not written" "$(cksum <"$D/repo/.claude/CLAUDE.md")" "$claude_before"
  assert_eq "$1: no temporary file is left" "$(find "$D/tmp" -mindepth 1 | wc -l | tr -d ' ')" "0"
}

D=$TMP/claude-pass
make_env "$D"
claude_md_snapshot
run_lint "$D" claude-md
assert_code "claude-md: the committed file equals the generated one" 0
assert_out "claude-md: the step passes" '^ok +claude-md'
assert_out "claude-md: the success line names the section count and the GSD version" \
  '^claude-md: 3 sections equal what generate-claude-md writes \(GSD 1\.0\.0\)$'
assert_calls "$D" \
  "claude-md: node asks the identity first" '^node .*/\.claude/gsd-core/bin/gsd-tools\.cjs runtime-identity --raw '
assert_calls "$D" "claude-md: node writes into a copy, never into the file" \
  '^node .*/gsd-tools\.cjs generate-claude-md --output .*/copy\.md '
assert_no_calls "$D" "claude-md: the real file is never the output" 'output \.claude/CLAUDE\.md'
assert_claude_md_untouched "claude-md"
run_lint "$D" --ci claude-md
assert_code "claude-md under --ci" 0
sed 's/^Hand text before the sections\.$/Hand text that the generator keeps.\nOne more hand line./' \
  "$D/repo/.claude/CLAUDE.md" >"$D/generated-claude-md"
run_lint "$D" claude-md
assert_code "claude-md: text outside the markers is not compared" 0
assert_out "claude-md: a marker inside a sentence is no marker" '3 sections equal'
assert_claude_md_untouched "claude-md hand text"

D=$TMP/claude-body
make_env "$D"
claude_md_snapshot
sed 's/^Fixture project text\.$/Changed by the generator./' "$D/repo/.claude/CLAUDE.md" >"$D/generated-claude-md"
run_lint "$D" claude-md
assert_code "claude-md: a changed section body" 1
assert_out "claude-md: a changed section body: the step fails" '^fail +claude-md'
assert_out "claude-md: a changed section body: the summary names the step" 'failed steps: claude-md'
assert_out "claude-md: the section is named" '^claude-md: section project differs from what generate-claude-md writes$'
assert_out "claude-md: the diff has the committed header" '^--- \.claude/CLAUDE\.md'
assert_out "claude-md: the diff has the generated header" '^\+\+\+ generate-claude-md'
assert_out "claude-md: the diff shows the committed line" '^-Fixture project text\.$'
assert_out "claude-md: the diff shows the generated line" '^\+Changed by the generator\.$'
assert_out "claude-md: the output says where the text belongs" \
  '^where it belongs: .*\.planning/PROJECT\.md.*What This Is, Core Value and Constraints'
assert_out "claude-md: the hint says who writes the sections and where the docs are" \
  '^hint: text between the GSD markers is written only by generate-claude-md; .*docs/tooling\.md#lint'
assert_out "claude-md: the hint names the regeneration command" \
  'node \.claude/gsd-core/bin/gsd-tools\.cjs generate-claude-md'
assert_no_out "claude-md: a section that is equal is not named" 'section skills'
assert_claude_md_untouched "claude-md body"
run_lint "$D" --ci claude-md
assert_code "claude-md: a changed section body under --ci" 1

D=$TMP/claude-marker
make_env "$D"
sed 's|source:PROJECT\.md|source:codebase/OTHER.md|' "$D/repo/.claude/CLAUDE.md" >"$D/generated-claude-md"
run_lint "$D" claude-md
assert_code "claude-md: a changed start marker" 1
assert_out "claude-md: a changed start marker: the section is named" '^claude-md: section project differs from '
assert_out "claude-md: a changed start marker: the diff shows the committed marker" \
  '^-<!-- GSD:project-start source:PROJECT\.md -->$'
assert_out "claude-md: a changed start marker: the diff shows the generated marker" \
  '^\+<!-- GSD:project-start source:codebase/OTHER\.md -->$'

D=$TMP/claude-missing-section
make_env "$D"
write_claude_md "$D/generated-claude-md"
edit_claude_md '/^<!-- GSD:skills-start/,/^<!-- GSD:skills-end -->$/d'
run_lint "$D" claude-md
assert_code "claude-md: a section missing from the committed file" 1
assert_out "claude-md: a missing section is named" '^claude-md: section skills is missing from \.claude/CLAUDE\.md$'
assert_out "claude-md: a missing section: the diff shows the text that is missing" '^\+## Project Skills$'
assert_out "claude-md: a missing section: the output says where it belongs" \
  '^where it belongs: the description in the front matter of each skill.s SKILL\.md'

D=$TMP/claude-extra-section
make_env "$D"
printf '\n<!-- GSD:extra-start -->\n\n## Extra\n\nHand text inside markers.\n<!-- GSD:extra-end -->\n' \
  >>"$D/repo/.claude/CLAUDE.md"
commit_all "$D/repo" "a hand-written section between GSD markers"
run_lint "$D" claude-md
assert_code "claude-md: a section that generate-claude-md does not write" 1
assert_out "claude-md: an unknown section is named" '^claude-md: section extra is not generated by generate-claude-md$'
assert_out "claude-md: an unknown section: the output says it is no section of the generator" \
  '^where it belongs: not a section of generate-claude-md'

D=$TMP/claude-profile
make_env "$D"
edit_claude_md 's/^> Profile not yet configured\..*$/> A generated profile of a person./'
run_lint "$D" claude-md
assert_code "claude-md: a profile that is not the placeholder" 1
assert_out "claude-md: the profile section is named" '^claude-md: section profile differs from '
assert_out "claude-md: the profile belongs to GSD's placeholder" \
  '^where it belongs: GSD.s placeholder, because a generated profile describes a person'

# Malformed markers in the committed file fail with the line number, and the generator never runs.
claude_md_bad() { # <case name> <expected message regex> <sed expression>...
  local case_name=$1 expected=$2
  shift 2
  D=$TMP/claude-bad-$case_name
  make_env "$D"
  edit_claude_md "$@"
  run_lint "$D" claude-md
  assert_code "claude-md: $case_name" 1
  assert_out "claude-md: $case_name: names the file, the line and the problem" "$expected"
  assert_no_calls "$D" "claude-md: $case_name: the generator does not run" 'generate-claude-md'
}
claude_md_bad "nested" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: section skills starts inside section project, which started on line 5 and has no end marker$' \
  '/^<!-- GSD:project-end -->$/d'
claude_md_bad "unterminated" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: section extra has no end marker$' \
  '/^Hand text after the sections\.$/a\
<!-- GSD:extra-start -->'
claude_md_bad "duplicate" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: section project appears twice, first on line 5$' \
  '/^## Hand section$/i\
<!-- GSD:project-start source:PROJECT.md -->\
Again.\
<!-- GSD:project-end -->'
claude_md_bad "stray-end" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: end marker of section extra has no start marker$' \
  '/^## Hand section$/i\
<!-- GSD:extra-end -->'
claude_md_bad "wrong-end" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: end marker of section skills inside section project$' \
  's/^<!-- GSD:project-end -->$/<!-- GSD:skills-end -->/'

# A shared library whose splitter program is empty fails the step instead of finding no section on either side. The case
# runs a copy of lint.sh, which loads the library beside its own directory.
mkdir -p "$TMP/empty-program/scripts/lib"
cp "$LINT" "$TMP/empty-program/scripts/lint.sh"
{
  cat "$SCRIPT_DIR/lib/claude-md-sections.sh"
  echo 'claude_md_split_program() { :; }'
} >"$TMP/empty-program/scripts/lib/claude-md-sections.sh"
D=$TMP/claude-empty-program
make_env "$D"
real_lint=$LINT
LINT=$TMP/empty-program/scripts/lint.sh
run_lint "$D" claude-md
LINT=$real_lint
assert_code "claude-md: a splitter program that is empty fails the step" 1
assert_out "claude-md: a splitter program that is empty names the shared file" 'cannot build the splitter program'

# A copy of lint.sh without the shared library stops before any step and names the library.
mkdir -p "$TMP/no-library/scripts"
cp "$LINT" "$TMP/no-library/scripts/lint.sh"
D=$TMP/claude-no-library
make_env "$D"
real_lint=$LINT
LINT=$TMP/no-library/scripts/lint.sh
run_lint "$D" claude-md
LINT=$real_lint
assert_code "lint: a missing shared library fails the run" 1
assert_out "lint: a missing shared library is named" '^lint: cannot load scripts/lib/claude-md-sections\.sh$'

D=$TMP/claude-fallback
make_env "$D"
printf '{"action":"updated","sections_generated":["project"],"sections_fallback":["stack","conventions"],"sections_skipped":[]}\n' \
  >"$D/generate-json"
run_lint "$D" claude-md
assert_code "claude-md: sections that fell back to GSD's placeholder text" 1
assert_out "claude-md: a fallback names the section and its source" \
  "^claude-md: section stack fell back to GSD's placeholder text because its source is missing: \\.planning/codebase/STACK\\.md\$"
assert_out "claude-md: every fallback is named" \
  "^claude-md: section conventions fell back to GSD's placeholder text because its source is missing: \\.planning/codebase/CONVENTIONS\\.md\$"
printf '{"action":"skipped","reason":"no GSD markers","sections_fallback":[]}\n' >"$D/generate-json"
run_lint "$D" claude-md
assert_code "claude-md: an action that is not updated" 1
assert_out "claude-md: the action is named" 'generate-claude-md reported action skipped instead of updated'
printf 'not json at all\n' >"$D/generate-json"
run_lint "$D" claude-md
assert_code "claude-md: a report that is not JSON" 1
assert_out "claude-md: the missing report is named" 'generate-claude-md printed no JSON report'

D=$TMP/claude-generator-fails
make_env "$D"
claude_md_snapshot
touch "$D/fail-node"
run_lint "$D" claude-md
assert_code "claude-md: a failing generator" 1
assert_out "claude-md: a failing generator is named" '^claude-md: generate-claude-md failed \(exit 1\):$'
assert_out "claude-md: its standard error is printed" 'fake node: cannot read \.planning/codebase/STACK\.md'
assert_claude_md_untouched "claude-md generator failure"

D=$TMP/claude-no-generator
make_env "$D"
rm "$D/repo/.claude/gsd-core/bin/gsd-tools.cjs"
run_lint "$D" claude-md
assert_code "claude-md: no GSD installation" 1
assert_out "claude-md: the missing installation is named" '^claude-md: no GSD installation found'
assert_out "claude-md: the install command of the pin is printed" \
  'npx -y @opengsd/gsd-core@1\.0\.0 --claude --local'
assert_out "claude-md: the CI step that provides GSD is named" 'Fetch the pinned GSD for the claude-md check'
assert_no_calls "$D" "claude-md: no installation, no node" '^node '
run_lint "$D" --ci claude-md
assert_code "claude-md: no GSD installation under --ci" 1
assert_out "claude-md: no GSD installation under --ci: the step fails and never skips" '^fail +claude-md'

D=$TMP/claude-identity
make_env "$D"
printf '1.2.3\n' >"$D/node-version"
run_lint "$D" claude-md
assert_code "claude-md: GSD of another version than the pin" 1
assert_out "claude-md: the version and the pin are named" \
  '@opengsd/gsd-core 1\.2\.3, but governance/gsd-version pins 1\.0\.0'
assert_out "claude-md: the reinstall command is printed" 'npx -y @opengsd/gsd-core@1\.0\.0 --claude --local'
assert_no_calls "$D" "claude-md: another version never generates" 'generate-claude-md'
rm "$D/node-version"
printf 'some-other-package\n' >"$D/node-package"
run_lint "$D" claude-md
assert_code "claude-md: another package than @opengsd/gsd-core" 1
assert_out "claude-md: the package is named" 'some-other-package 1\.0\.0, but governance/gsd-version pins 1\.0\.0'
rm "$D/node-package"
touch "$D/fail-identity"
run_lint "$D" claude-md
assert_code "claude-md: runtime-identity fails" 1
assert_out "claude-md: a failing runtime-identity is named with its standard error" 'fake node: identity failed'
assert_no_calls "$D" "claude-md: no identity, no generation" 'generate-claude-md'

D=$TMP/claude-pin
make_env "$D"
printf 'latest\n' >"$D/repo/governance/gsd-version"
commit_all "$D/repo" "a pin that is no version"
run_lint "$D" claude-md
assert_code "claude-md: a malformed pin" 1
assert_out "claude-md: a malformed pin is named" '^claude-md: governance/gsd-version must hold one plain version'
assert_no_calls "$D" "claude-md: a malformed pin: no node" '^node '
printf '1.0.0\n2.0.0\n' >"$D/repo/governance/gsd-version"
commit_all "$D/repo" "two lines in the pin"
run_lint "$D" claude-md
assert_code "claude-md: a pin of two lines" 1
git -C "$D/repo" rm -q governance/gsd-version
commit_all "$D/repo" "no pin"
run_lint "$D" claude-md
assert_code "claude-md: a missing pin" 1
assert_out "claude-md: a missing pin is named" '^claude-md: governance/gsd-version is missing'

D=$TMP/claude-no-file
make_env "$D"
git -C "$D/repo" rm -q .claude/CLAUDE.md
commit_all "$D/repo" "no CLAUDE.md"
run_lint "$D" claude-md
assert_code "claude-md: a missing .claude/CLAUDE.md" 1
assert_out "claude-md: a missing file is named" '^claude-md: \.claude/CLAUDE\.md is missing'

# Skills: the generator lists every skill directory that holds a SKILL.md, tracked or not, except gsd-*. A skill that git
# does not track would change the table here and not in CI, so the step fails on it.
D=$TMP/claude-skills
make_env "$D"
mkdir -p "$D/repo/.claude/skills/fixture" "$D/repo/.claude/skills/gsd-installed" "$D/repo/.claude/skills/no-skill-md"
printf -- '---\nname: fixture\n---\n' >"$D/repo/.claude/skills/fixture/SKILL.md"
commit_all "$D/repo" "a tracked skill"
printf -- '---\nname: gsd-installed\n---\n' >"$D/repo/.claude/skills/gsd-installed/SKILL.md"
printf 'notes\n' >"$D/repo/.claude/skills/no-skill-md/notes.txt"
run_lint "$D" claude-md
assert_code "claude-md: a tracked skill, an untracked gsd-* skill and a directory without SKILL.md" 0
mkdir -p "$D/repo/.claude/skills/new-skill" "$D/repo/.agents/skills/other"
printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
printf -- '---\nname: other\n---\n' >"$D/repo/.agents/skills/other/SKILL.md"
run_lint "$D" claude-md
assert_code "claude-md: untracked skills" 1
assert_out "claude-md: an untracked skill of .claude/skills is named" \
  '^claude-md: the skill \.claude/skills/new-skill/SKILL\.md is not tracked by git'
assert_out "claude-md: an untracked skill of .agents/skills is named" \
  '^claude-md: the skill \.agents/skills/other/SKILL\.md is not tracked by git'
assert_no_out "claude-md: a tracked skill is not named" 'skills/fixture/SKILL'
assert_no_out "claude-md: a gsd-* skill is not named" 'gsd-installed'

# ---------------------------------------------------------------------------------------------------------------------
# Claude tracking: the exceptions of .gitignore are the one list of tracked .claude/ files, and the step judges the index
# against them with the real git. The fixture .gitignore has the shape of the real one: a skill admitted as a whole
# directory (whole), and a skill that admits only its SKILL.md (only).

# claude_tracking_commit <repo> <message> [<path>...]: stages the paths, if any, and commits what is staged.
claude_tracking_commit() {
  local repo=$1 message=$2
  shift 2
  if [[ $# -gt 0 ]]; then git -C "$repo" add -- "$@"; fi
  git -C "$repo" -c user.name=lint-test -c user.email=lint-test@example.invalid -c commit.gpgsign=false \
    commit -q -m "$message"
}

# claude_tracking_env <name>: a fresh case directory in D whose repository tracks the fixture .gitignore and the skills
# whole (SKILL.md and references/a.md) and only (SKILL.md).
claude_tracking_env() {
  D=$TMP/$1
  make_env "$D"
  mkdir -p "$D/repo/.claude/skills/whole/references" "$D/repo/.claude/skills/only"
  cat >"$D/repo/.gitignore" <<'IGNORE'
/.claude/*
!/.claude/CLAUDE.md
!/.claude/skills/
/.claude/skills/*
!/.claude/skills/whole/
!/.claude/skills/only/
/.claude/skills/only/*
!/.claude/skills/only/SKILL.md
IGNORE
  printf -- '---\nname: whole\n---\n' >"$D/repo/.claude/skills/whole/SKILL.md"
  printf 'reference\n' >"$D/repo/.claude/skills/whole/references/a.md"
  printf -- '---\nname: only\n---\n' >"$D/repo/.claude/skills/only/SKILL.md"
  claude_tracking_commit "$D/repo" "the fixture skills" .gitignore .claude/skills
}

claude_tracking_env claude-tracking-clean
mkdir -p "$D/repo/.claude/skills/gsd-installed"
printf -- '---\nname: gsd-installed\n---\n' >"$D/repo/.claude/skills/gsd-installed/SKILL.md"
run_lint "$D" claude-tracking
assert_code "claude-tracking: the clean fixture, an untracked gsd-* skill and the untracked GSD installation" 0
assert_out "claude-tracking: the clean fixture passes" '^ok +claude-tracking'
assert_no_out "claude-tracking: the clean fixture has no finding" '^claude-tracking:'
assert_eq "claude-tracking: no tool is called" "$(called_tools "$D")" ""

claude_tracking_env claude-tracking-new
mkdir -p "$D/repo/.claude/skills/new-skill"
printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a skill that no exception admits" 1
assert_out "claude-tracking: the unadmitted skill directory is named" \
  '^claude-tracking: \.claude/skills/new-skill holds files that git does not track: SKILL\.md$'
assert_out "claude-tracking: the fix names .gitignore" '^  commit them, .* exception to \.gitignore '
assert_out "claude-tracking: the step is reported as failed" '^fail +claude-tracking'
run_lint "$D" --ci claude-tracking
assert_code "claude-tracking: the same finding under --ci" 1

claude_tracking_env claude-tracking-only
mkdir -p "$D/repo/.claude/skills/only/agents"
printf 'interface: {}\n' >"$D/repo/.claude/skills/only/agents/openai.yaml"
run_lint "$D" claude-tracking
assert_code "claude-tracking: an ignored file beside the SKILL.md of a SKILL.md-only skill" 1
assert_out "claude-tracking: the skill and the file are named" \
  '^claude-tracking: \.claude/skills/only holds files that git does not track: agents/openai\.yaml$'

claude_tracking_env claude-tracking-whole
printf 'notes\n' >"$D/repo/.claude/skills/whole/notes.md"
run_lint "$D" claude-tracking
assert_code "claude-tracking: an unadded file in a skill that is admitted as a whole" 1
assert_out "claude-tracking: the directory and the file are named" \
  '^claude-tracking: \.claude/skills/whole holds files that git does not track: notes\.md$'

claude_tracking_env claude-tracking-lookalike
mkdir -p "$D/repo/.claude/skills/whole-copy"
printf -- '---\nname: whole-copy\n---\n' >"$D/repo/.claude/skills/whole-copy/SKILL.md"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a directory that only looks like an admitted one" 1
assert_out "claude-tracking: the lookalike is named" '^claude-tracking: \.claude/skills/whole-copy holds files'
assert_no_out "claude-tracking: the admitted directory is not named" 'skills/whole holds'

claude_tracking_env claude-tracking-no-skill-md
mkdir -p "$D/repo/.claude/skills/half"
printf '!/.claude/skills/half/\n' >>"$D/repo/.gitignore"
printf 'notes\n' >"$D/repo/.claude/skills/half/notes.md"
claude_tracking_commit "$D/repo" "a skill directory without SKILL.md" .gitignore .claude/skills/half
run_lint "$D" claude-tracking
assert_code "claude-tracking: an admitted directory committed with no SKILL.md" 1
assert_out "claude-tracking: the directory and SKILL.md are named" \
  '^claude-tracking: \.claude/skills/half has tracked files but no tracked SKILL\.md$'

claude_tracking_env claude-tracking-forced-agent
mkdir -p "$D/repo/.claude/agents"
printf 'agent\n' >"$D/repo/.claude/agents/x.md"
git -C "$D/repo" add -f -- .claude/agents/x.md
claude_tracking_commit "$D/repo" "a forced agent"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a .claude file added with git add -f" 1
assert_out "claude-tracking: the forced file is named" \
  '^claude-tracking: \.claude/agents/x\.md is tracked, but \.gitignore ignores it'
assert_out "claude-tracking: the fix names git rm --cached" 'git rm --cached -- \.claude/agents/x\.md'

claude_tracking_env claude-tracking-forced-skill
mkdir -p "$D/repo/.claude/skills/forced"
printf -- '---\nname: forced\n---\n' >"$D/repo/.claude/skills/forced/SKILL.md"
git -C "$D/repo" add -f -- .claude/skills/forced/SKILL.md
claude_tracking_commit "$D/repo" "a forced skill"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a skill added with git add -f and no exception" 1
assert_out "claude-tracking: the forced skill file is named" \
  '^claude-tracking: \.claude/skills/forced/SKILL\.md is tracked, but \.gitignore ignores it'

# The verdict depends on the index and the .gitignore files of the repository, not on the machine's ignore settings.
claude_tracking_env claude-tracking-machine
mkdir -p "$D/repo/.claude/skills/new-skill"
printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
printf '/.claude/skills/new-skill/\n/.claude/CLAUDE.md\n' >"$D/repo/.git/info/exclude"
printf '/.claude/skills/new-skill/\n/.claude/CLAUDE.md\n' >"$D/machine-ignore"
git -C "$D/repo" config core.excludesFile "$D/machine-ignore"
run_lint "$D" claude-tracking
assert_code "claude-tracking: an untracked skill that .git/info/exclude and core.excludesFile list" 1
assert_out "claude-tracking: the skill is still named" '^claude-tracking: \.claude/skills/new-skill holds files'
assert_no_out "claude-tracking: a tracked file that those lists ignore is no finding" 'CLAUDE\.md'

claude_tracking_env claude-tracking-hostile
mkdir -p "$D/repo/.claude/skills/new-skill"
printf 'x\n' >"$D/repo/.claude/skills/new-skill/$(printf 'a\nclaude-tracking: forged line')"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a file name with a newline" 1
assert_no_out "claude-tracking: the name cannot start a line of its own" '^claude-tracking: forged line'

claude_tracking_env claude-tracking-all
mkdir -p "$D/repo/.claude/skills/new-skill" "$D/repo/.claude/skills/only/agents" "$D/repo/.claude/agents"
printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
printf 'interface: {}\n' >"$D/repo/.claude/skills/only/agents/openai.yaml"
printf 'agent\n' >"$D/repo/.claude/agents/x.md"
git -C "$D/repo" add -f -- .claude/agents/x.md
claude_tracking_commit "$D/repo" "a forced agent"
run_lint "$D" claude-tracking
assert_code "claude-tracking: three kinds of finding in one fixture" 1
assert_out "claude-tracking: the unadmitted skill is named" '^claude-tracking: \.claude/skills/new-skill holds files'
assert_out "claude-tracking: the ignored file of a SKILL.md-only skill is named" \
  '^claude-tracking: \.claude/skills/only holds files .*agents/openai\.yaml'
assert_out "claude-tracking: the forced file is named too" '^claude-tracking: \.claude/agents/x\.md is tracked'

# ---------------------------------------------------------------------------------------------------------------------
# Skill mapping: every tracked skill is mapped in agent_skills or listed with a reason, judged with the real git and jq on
# the fixture repositories of the claude-tracking cases. The fixture tracks the skills whole and only.

# skill_mapping_env <name>: a fresh case directory in D. The configuration maps whole for one agent (with a trailing
# slash) and holds one global: entry, and the list names only under a reason, so the clean fixture passes.
skill_mapping_env() {
  claude_tracking_env "$1"
  printf '{"agent_skills": {"gsd-executor": [".claude/skills/whole/", "global:plugin:skill"]}}\n' \
    >"$D/repo/.planning/config.json"
  printf '# The list.\n\n# Only the main session uses it.\nonly\n' >"$D/repo/governance/unmapped-skills.txt"
  claude_tracking_commit "$D/repo" "the skill mapping inputs" .planning/config.json governance/unmapped-skills.txt
}

skill_mapping_env skill-mapping-clean
mkdir -p "$D/repo/.claude/skills/untracked"
printf -- '---\nname: untracked\n---\n' >"$D/repo/.claude/skills/untracked/SKILL.md"
run_lint "$D" skill-mapping
assert_code "skill-mapping: the clean fixture, a mapped skill, a listed skill and an untracked skill directory" 0
assert_out "skill-mapping: the clean fixture passes" '^ok +skill-mapping'
assert_no_out "skill-mapping: the clean fixture has no finding" '^skill-mapping:'
assert_eq "skill-mapping: the step calls no fake tool" "$(called_tools "$D")" ""

skill_mapping_env skill-mapping-added
mkdir -p "$D/repo/.claude/skills/added"
printf -- '---\nname: added\n---\n' >"$D/repo/.claude/skills/added/SKILL.md"
git -C "$D/repo" add -f -- .claude/skills/added/SKILL.md
run_lint "$D" skill-mapping
assert_code "skill-mapping: a staged skill that is neither mapped nor listed" 1
assert_out "skill-mapping: the skill is named" \
  '^skill-mapping: \.claude/skills/added is mapped to no agent and not listed in governance/unmapped-skills\.txt$'
assert_out "skill-mapping: the fix names both files and the list" \
  '^  map it in agent_skills of \.planning/config\.json and of governance/gsd-config-policy\.json, or list it in governance/unmapped-skills\.txt '
assert_no_out "skill-mapping: the mapped and the listed skill are not named" 'skills/(whole|only) '
assert_out "skill-mapping: the step is reported as failed" '^fail +skill-mapping'
run_lint "$D" --ci skill-mapping
assert_code "skill-mapping: the same finding under --ci" 1
assert_out "skill-mapping: the skill is named under --ci" '^skill-mapping: \.claude/skills/added is mapped to no agent'

skill_mapping_env skill-mapping-gone
printf '\n# A skill that was removed.\ngone\n' >>"$D/repo/governance/unmapped-skills.txt"
run_lint "$D" skill-mapping
assert_code "skill-mapping: an entry that names no tracked skill" 1
assert_out "skill-mapping: the entry is named with its file and line" \
  '^skill-mapping: governance/unmapped-skills\.txt:7: gone is not a tracked skill$'
assert_out "skill-mapping: the fix is to remove the entry" '^  remove the entry$'

skill_mapping_env skill-mapping-mapped
printf '\n# A skill that agent_skills maps.\nwhole\n' >>"$D/repo/governance/unmapped-skills.txt"
run_lint "$D" skill-mapping
assert_code "skill-mapping: an entry that names a mapped skill" 1
assert_out "skill-mapping: the mapped entry is named with its file and line" \
  '^skill-mapping: governance/unmapped-skills\.txt:7: whole is mapped in agent_skills of \.planning/config\.json$'
assert_out "skill-mapping: the fix names both configuration files" \
  '^  remove the entry, or the mapping from both configuration files$'

skill_mapping_env skill-mapping-no-reason
printf '# The list.\n\n# Only the main session uses it.\nonly\n\nwhole-copy\n' >"$D/repo/governance/unmapped-skills.txt"
mkdir -p "$D/repo/.claude/skills/whole-copy"
printf -- '---\nname: whole-copy\n---\n' >"$D/repo/.claude/skills/whole-copy/SKILL.md"
git -C "$D/repo" add -f -- .claude/skills/whole-copy/SKILL.md
run_lint "$D" skill-mapping
assert_code "skill-mapping: an entry after a blank line with no comment above it" 1
assert_out "skill-mapping: the entry without a reason is named with its line" \
  '^skill-mapping: governance/unmapped-skills\.txt:6: whole-copy has no reason$'
assert_out "skill-mapping: the fix says where the reason goes" '^  write the reason in comment lines directly above the entry$'
assert_no_out "skill-mapping: an entry without a reason is not reported as unmapped" 'is mapped to no agent'
assert_no_out "skill-mapping: the entry with a reason is not named" 'unmapped-skills\.txt:4:'

skill_mapping_env skill-mapping-run
printf '# The list.\n\n# One reason for the run.\nonly\nwhole-copy\n' >"$D/repo/governance/unmapped-skills.txt"
mkdir -p "$D/repo/.claude/skills/whole-copy"
printf -- '---\nname: whole-copy\n---\n' >"$D/repo/.claude/skills/whole-copy/SKILL.md"
git -C "$D/repo" add -f -- .claude/skills/whole-copy/SKILL.md
run_lint "$D" skill-mapping
assert_code "skill-mapping: two entries that share one reason" 0
assert_no_out "skill-mapping: a run of entries under one comment has no finding" '^skill-mapping:'

skill_mapping_env skill-mapping-no-key
printf '{}\n' >"$D/repo/.planning/config.json"
run_lint "$D" skill-mapping
assert_code "skill-mapping: a configuration without agent_skills maps nothing" 1
assert_out "skill-mapping: the skill that the configuration mapped is now named" \
  '^skill-mapping: \.claude/skills/whole is mapped to no agent'

skill_mapping_env skill-mapping-not-json
printf 'not json at all\n' >"$D/repo/.planning/config.json"
run_lint "$D" skill-mapping
assert_code "skill-mapping: a configuration that is not JSON" 1
assert_out "skill-mapping: the unreadable configuration is named" \
  '^skill-mapping: cannot read agent_skills of \.planning/config\.json$'
assert_no_out "skill-mapping: an unreadable configuration is no pass" '^ok +skill-mapping'

skill_mapping_env skill-mapping-wrong-shape
printf '{"agent_skills": {"gsd-executor": ".claude/skills/whole"}}\n' >"$D/repo/.planning/config.json"
run_lint "$D" skill-mapping
assert_code "skill-mapping: an agent whose skills are no array" 1
assert_out "skill-mapping: the wrong shape is reported as unreadable" '^skill-mapping: cannot read agent_skills'

skill_mapping_env skill-mapping-no-list
rm "$D/repo/governance/unmapped-skills.txt"
run_lint "$D" skill-mapping
assert_code "skill-mapping: a missing list" 1
assert_out "skill-mapping: the missing list is named" '^skill-mapping: governance/unmapped-skills\.txt is missing$'

skill_mapping_env skill-mapping-hostile
hostile_dir=$(printf 'a\nskill-mapping: forged line')
mkdir -p "$D/repo/.claude/skills/$hostile_dir"
printf -- '---\nname: hostile\n---\n' >"$D/repo/.claude/skills/$hostile_dir/SKILL.md"
git -C "$D/repo" add -f -- ".claude/skills/$hostile_dir/SKILL.md"
run_lint "$D" skill-mapping
assert_code "skill-mapping: a tracked skill whose directory name holds a newline" 1
assert_out "skill-mapping: one fixed message names the problem" '^skill-mapping: a tracked path under \.claude/skills/ holds a newline'
assert_no_out "skill-mapping: the name cannot start a line of its own" '^skill-mapping: forged line'

# Isolation: node runs with PATH, HOME and a GSD_HOME of its own, so no user-level GSD state changes the text.
D=$TMP/claude-isolation
make_env "$D"
EXTRA_ENV='GSD_RUNTIME=codex GSD_WORKSTREAM=other GSD_HOME=/nonexistent/gsd-home GH_TOKEN=job-token' run_lint "$D" claude-md
assert_code "claude-md: GSD variables in the environment" 0
assert_eq "claude-md: node was started twice, the identity and the generation" "$(grep -c . "$D/node-env.log")" "2"
assert_eq "claude-md: GSD_RUNTIME and GSD_WORKSTREAM do not reach node, GSD_HOME is the step's own directory" \
  "$(grep -c "^GSD_RUNTIME=unset GSD_WORKSTREAM=unset GSD_HOME=$D/tmp/[^ ]*/gsd-home HOME=$D/home LINT_ROOT=unset\$" \
    "$D/node-env.log")" "2"
assert_no_calls "$D" "claude-md: no tool sees the token" 'token=yes'

# A linked worktree has no GSD installation of its own: the step uses the main checkout's and says so.
D=$TMP/claude-worktree
make_env "$D"
git -C "$D/repo" worktree add -q -b linked "$D/wt"
ROOT_OVERRIDE="$D/wt" run_lint "$D" claude-md
assert_code "claude-md: a linked worktree without GSD" 0
assert_out "claude-md: a linked worktree: a notice names the main checkout" \
  '^notice: claude-md: .* the GSD of the main checkout'
assert_calls "$D" "claude-md: a linked worktree: node is the main checkout's" \
  '^node .*/repo/\.claude/gsd-core/bin/gsd-tools\.cjs runtime-identity '
assert_no_calls "$D" "claude-md: a linked worktree: the tools of the worktree are not used" '/wt/\.claude/gsd-core'
rm "$D/repo/.claude/gsd-core/bin/gsd-tools.cjs"
ROOT_OVERRIDE="$D/wt" run_lint "$D" claude-md
assert_code "claude-md: a linked worktree and a main checkout without GSD" 1
assert_out "claude-md: a linked worktree without any GSD names the install command" 'npx -y @opengsd/gsd-core@1\.0\.0'

# Without node the preflight fails before any step runs.
D=$TMP/claude-no-node
make_env "$D"
rm "$D/bin/node"
run_lint "$D" claude-md
assert_code "claude-md without node" 1
assert_out "claude-md without node: names the tool" 'missing tool\(s\) for the selected steps: node'
assert_out "claude-md without node: names the fix" 'mise install'
assert_no_out "claude-md without node: no step ran" '==> claude-md'

# ---------------------------------------------------------------------------------------------------------------------
# link-cycles: the links between the Markdown artifacts of a fixture repository must form no cycle (ADR-0029). The cases
# run the real awk and sort, and run lint.sh only through run_lint, which starts it under `env -i`.
# `write_md <repo> <path> <text>...` writes one file with one line per argument after the heading line and a blank line,
# so the first text line is line 3.
# BT is a backtick, so that the fixture texts below stay free of backticks inside single quotes.
BT=$(printf '\140')
write_md() {
  local file=$1/$2
  shift 2
  mkdir -p "$(dirname "$file")"
  {
    printf '# Fixture\n\n'
    printf '%s\n' "$@"
  } >"$file"
}

D=$TMP/lc-inline
make_env "$D"
write_md "$D/repo" docs/a.md 'See [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md#top).'
commit_all "$D/repo" "two artifacts"
run_lint "$D" link-cycles
assert_code "link-cycles: two artifacts through inline links" 1
assert_out "link-cycles: the step fails" '^fail +link-cycles'
assert_out "link-cycles: a cycle of two" '^cycle of 2 artifacts:$'
assert_out "link-cycles: the first link is named with file and line" '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'
assert_out "link-cycles: the second link is named with file and line" '^  docs/b\.md -> docs/a\.md: docs/b\.md:3$'
assert_out "link-cycles: the closing line counts the cycles and names the rule" \
  '^link-cycles: 1 cycle\(s\); keep the link that uses what the other artifact owns and drop the one that only ''mentions it \(ADR-0029\)$'
FIRST_REPORT=$(sed -n '/^cycle of/,/^link-cycles:/p' <<<"$OUT")
run_lint "$D" link-cycles
assert_eq "link-cycles: the same failing fixture gives the same report" \
  "$(sed -n '/^cycle of/,/^link-cycles:/p' <<<"$OUT")" \
  "$FIRST_REPORT"
assert_eq "link-cycles: the report holds only printable ASCII" \
  "$(LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"

D=$TMP/lc-forms
make_env "$D"
write_md "$D/repo" docs/a.md "Uses ${BT}docs/b.md${BT}."
write_md "$D/repo" docs/b.md "Uses the skill ${BT}alpha${BT}."
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'The skill.'
write_md "$D/repo" .claude/skills/alpha/references/r.md 'Back to [a](../../../../docs/a.md).'
commit_all "$D/repo" "three artifacts across three forms, a skill as one artifact"
run_lint "$D" link-cycles
assert_code "link-cycles: three artifacts across the three forms" 1
assert_out "link-cycles: a cycle of three" '^cycle of 3 artifacts:$'
assert_out "link-cycles: a skill directory is one artifact" \
  '^  \.claude/skills/alpha/ -> docs/a\.md: \.claude/skills/alpha/references/r\.md:3$'
assert_out "link-cycles: a code span with a path is a link" '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'
assert_out "link-cycles: a code span with a skill name is a link" \
  '^  docs/b\.md -> \.claude/skills/alpha/: docs/b\.md:3$'

D=$TMP/lc-skill-path
make_env "$D"
write_md "$D/repo" docs/a.md 'The text names .claude/skills/alpha/SKILL.md without a code span.'
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Back to [a](/docs/a.md).'
commit_all "$D/repo" "a skill path in plain text"
run_lint "$D" link-cycles
assert_code "link-cycles: an occurrence of a skill path in a line is a link" 1
assert_out "link-cycles: the occurrence is named" '^  docs/a\.md -> \.claude/skills/alpha/: docs/a\.md:3$'

D=$TMP/lc-reference
make_env "$D"
write_md "$D/repo" docs/a.md '[ref]: b.md'
write_md "$D/repo" docs/b.md 'See [a](a.md).'
commit_all "$D/repo" "a reference definition"
run_lint "$D" link-cycles
assert_code "link-cycles: a reference definition closes a cycle" 1
assert_out "link-cycles: the reference definition is named" '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'

# Fenced code is not read: the fence rules are those of CommonMark (ADR-0029).
D=$TMP/lc-fence
make_env "$D"
write_md "$D/repo" docs/a.md \
  'A backtick fence with a tilde line and a reference definition inside it:' \
  "${BT}${BT}${BT}markdown" \
  "See [b](b.md) and ${BT}docs/b.md${BT}." \
  '~~~' \
  '[ref]: b.md' \
  "   ${BT}${BT}${BT}" \
  'A tilde fence closed by a longer run, with a shorter run inside it:' \
  '~~~~' \
  'See [b](b.md).' \
  '~~~' \
  'See [b](b.md).' \
  '~~~~~~ ' \
  'No link is left in this file.'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "links inside fenced code blocks"
run_lint "$D" link-cycles
assert_code "link-cycles: a link inside a fenced code block is no link" 0
assert_out "link-cycles: the fenced links are not counted" \
  '^link-cycles: 1 dependency from 1 link between 2 artifacts, no cycle$'

D=$TMP/lc-fence-edges
make_env "$D"
write_md "$D/repo" docs/a.md \
  'The fence below is closed, so the link after it counts:' \
  "${BT}${BT}${BT}" \
  'See [b](b.md).' \
  "${BT}${BT}${BT}" \
  'After the fence: [b](b.md).' \
  "${BT}${BT}${BT}x${BT}${BT}${BT} is a code span, not a fence, so this link counts: [b](b.md)." \
  "    ${BT}${BT}${BT}" \
  'An indent of four spaces is no fence, so this link counts too: [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "the lines around a fence"
run_lint "$D" link-cycles
assert_code "link-cycles: the lines around a fenced code block are read" 1
assert_no_out "link-cycles: the link inside the fence is not named" 'docs/a\.md:5'
assert_out "link-cycles: the links after the fence, after a code span and after an indented fence line are named" \
  '^  docs/a\.md -> docs/b\.md: docs/a\.md:7 docs/a\.md:8 docs/a\.md:10$'

D=$TMP/lc-fence-open
make_env "$D"
write_md "$D/repo" docs/a.md \
  'A fence that never closes runs to the end of the file:' \
  "${BT}${BT}${BT}" \
  'See [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "a fence that never closes"
run_lint "$D" link-cycles
assert_code "link-cycles: an unclosed fence hides the rest of the file" 0

# Link targets are read as in CommonMark: percent escapes, the <...> form, parentheses and titles.
D=$TMP/lc-percent
make_env "$D"
write_md "$D/repo" docs/c.md 'See [d](d%20e.md).'
write_md "$D/repo" "docs/d e.md" 'Back to [c](c.md).'
commit_all "$D/repo" "a cycle through a name with a space, written with a percent escape"
run_lint "$D" link-cycles
assert_code "link-cycles: a percent escape resolves to a name with a space" 1
assert_out "link-cycles: the escaped target is named by its path" '^  docs/c\.md -> docs/d e\.md: docs/c\.md:3$'
assert_out "link-cycles: the link back is named" '^  docs/d e\.md -> docs/c\.md: docs/d e\.md:3$'

D=$TMP/lc-angle
make_env "$D"
write_md "$D/repo" docs/c.md 'See [d](<d e.md> "a title") and [x](<missing file.md>).'
write_md "$D/repo" "docs/d e.md" 'Back to [c](c.md).'
commit_all "$D/repo" "a cycle through a name with a space, written in angle brackets"
run_lint "$D" link-cycles
assert_code "link-cycles: an angle-bracket target may hold spaces" 1
assert_out "link-cycles: the angle-bracket target is named by its path" '^  docs/c\.md -> docs/d e\.md: docs/c\.md:3$'

D=$TMP/lc-parens
make_env "$D"
write_md "$D/repo" docs/c.md 'See [f](f(1).md), then [g](g\(2\).md "t (x)") and [h](h.md (a title)).'
write_md "$D/repo" "docs/f(1).md" 'Back to [c](c.md).'
write_md "$D/repo" "docs/g(2).md" 'Back to [c](c.md).'
write_md "$D/repo" docs/h.md 'Back to [c](c.md).'
commit_all "$D/repo" "targets with parentheses and titles"
run_lint "$D" link-cycles
assert_code "link-cycles: parentheses and titles in a target" 1
assert_out "link-cycles: a balanced pair of parentheses is part of the target" \
  '^  docs/c\.md -> docs/f\(1\)\.md: docs/c\.md:3$'
assert_out "link-cycles: an escaped pair of parentheses is part of the target" \
  '^  docs/c\.md -> docs/g\(2\)\.md: docs/c\.md:3$'
assert_out "link-cycles: a title in parentheses ends the target" '^  docs/c\.md -> docs/h\.md: docs/c\.md:3$'

D=$TMP/lc-utf8
make_env "$D"
write_md "$D/repo" docs/c.md 'See [d](note%C3%A9.md).'
write_md "$D/repo" $'docs/note\xc3\xa9.md' 'Back to [c](c.md).'
commit_all "$D/repo" "a cycle through a name with a non-ASCII letter, written with percent escapes"
run_lint "$D" link-cycles
assert_code "link-cycles: percent escapes of a UTF-8 name resolve" 1
assert_out "link-cycles: the escaped UTF-8 target is named" '^  docs/c\.md -> docs/note.*\.md: docs/c\.md:3$'

D=$TMP/lc-malformed
make_env "$D"
write_md "$D/repo" docs/a.md \
  'An unclosed [b](b.md and a space in a bare target [b](b c.md) are no links.' \
  'A broken angle form [b](<b.md) and a stray percent [b](100%.md) are none either.' \
  'A title that never ends [b](b.md "title) is none.'
write_md "$D/repo" docs/b.md 'See [a](a.md).'
write_md "$D/repo" "docs/b c.md" 'See [a](a.md).'
commit_all "$D/repo" "link-like text that is no link"
run_lint "$D" link-cycles
assert_code "link-cycles: link-like text that CommonMark does not read as a link" 0

D=$TMP/lc-not-links
make_env "$D"
write_md "$D/repo" docs/a.md \
  'Citations: ADR-0001, UP-0001, D-16, 261214-ssv and 2026-12-14.' \
  "A bare name ${BT}README.md${BT} is no link, and a name without a slash never is." \
  'A URL https://example.invalid/docs/b.md and [a site](https://example.invalid/docs/b.md) are no links.' \
  'An anchor [here](#top), a self link [a](a.md) and a missing file [m](missing.md) are none either.' \
  "Neither are ${BT}docs/missing.md${BT} and ${BT}docs/untracked.md${BT}, nor a glob like ${BT}docs/**/*.md${BT}."
write_md "$D/repo" docs/b.md 'See [a](a.md).'
write_md "$D/repo" README.md 'See [a](docs/a.md).'
write_md "$D/repo" .claude/skills/beta/SKILL.md 'See [r](references/r.md).'
write_md "$D/repo" .claude/skills/beta/references/r.md 'Back to [the skill](../SKILL.md).'
commit_all "$D/repo" "text that is no link"
write_md "$D/repo" docs/untracked.md 'See [a](a.md).'
run_lint "$D" link-cycles
assert_code "link-cycles: nothing counts that is no link" 0
assert_out "link-cycles: the step passes" '^ok +link-cycles'
assert_out "link-cycles: only the two real links are counted" \
  '^link-cycles: 2 dependencies from 2 links between 3 artifacts, no cycle$'

# The summary line counts links and dependencies apart: two links on two lines to one artifact are one dependency, and
# two forms to one artifact on one line are one link.
D=$TMP/lc-counts
make_env "$D"
write_md "$D/repo" docs/a.md "See [b](b.md) and ${BT}docs/b.md${BT} on one line." 'And [b](b.md) again on another.'
write_md "$D/repo" docs/b.md 'No link here.'
commit_all "$D/repo" "two links to one artifact"
run_lint "$D" link-cycles
assert_code "link-cycles: two links to one artifact" 0
assert_out "link-cycles: the line counts links and dependencies apart, and the singular is right" \
  '^link-cycles: 1 dependency from 2 links between 2 artifacts, no cycle$'

D=$TMP/lc-records
make_env "$D"
RECORDS='docs/adr/0001-x.md docs/upstream/0001-x.md docs/event-model/x.md .planning/phases/01-x/01-01-PLAN.md
.planning/quick/q/q-PLAN.md .planning/todos/pending/t.md .planning/debug/d.md .planning/spikes/s.md .planning/seeds/s.md
.planning/research/r.md .planning/notes/n.md .planning/RETROSPECTIVE.md .planning/knowledge-reconciliation.md
.planning/v9-MILESTONE-AUDIT.md .planning/REQUIREMENTS.md'
RECORD_LINES=()
for record in $RECORDS; do
  write_md "$D/repo" "$record" 'The reason of a rule is cited here: [a](/docs/a.md).'
  RECORD_LINES+=("A record: \`$record\`.")
done
write_md "$D/repo" docs/a.md "${RECORD_LINES[@]}"
commit_all "$D/repo" "one fixture file per entry of the record class"
run_lint "$D" link-cycles
assert_code "link-cycles: a link out of a record is a citation, for every entry of the record class" 0
assert_out "link-cycles: the records are in the graph as link targets" \
  '^link-cycles: 15 dependencies from 15 links between 16 artifacts, no cycle$'

D=$TMP/lc-ordinary
make_env "$D"
write_md "$D/repo" docs/a.md "Uses ${BT}.planning/PROJECT.md${BT} and ${BT}.planning/codebase/STACK.md${BT}."
write_md "$D/repo" .planning/PROJECT.md 'See [a](/docs/a.md).'
write_md "$D/repo" .planning/codebase/STACK.md 'See [a](/docs/a.md).'
commit_all "$D/repo" "ordinary planning artifacts"
run_lint "$D" link-cycles
assert_code "link-cycles: PROJECT.md and the codebase map are ordinary artifacts" 1
assert_out "link-cycles: a cycle of three" '^cycle of 3 artifacts:$'
assert_out "link-cycles: the link out of PROJECT.md counts" \
  '^  \.planning/PROJECT\.md -> docs/a\.md: \.planning/PROJECT\.md:3$'
assert_out "link-cycles: the link out of the codebase map counts" \
  '^  \.planning/codebase/STACK\.md -> docs/a\.md: \.planning/codebase/STACK\.md:3$'
assert_out "link-cycles: the link into PROJECT.md counts" '^  docs/a\.md -> \.planning/PROJECT\.md: docs/a\.md:3$'
assert_out "link-cycles: the link into the codebase map counts" \
  '^  docs/a\.md -> \.planning/codebase/STACK\.md: docs/a\.md:3$'

D=$TMP/lc-ordinary-more
make_env "$D"
write_md "$D/repo" docs/a.md \
  "Uses ${BT}.planning/ROADMAP.md${BT}, ${BT}.planning/STATE.md${BT} and ${BT}.planning/sub/v1-MILESTONE-AUDIT.md${BT}."
write_md "$D/repo" .planning/ROADMAP.md 'See [a](/docs/a.md).'
write_md "$D/repo" .planning/STATE.md 'See [a](/docs/a.md).'
write_md "$D/repo" .planning/sub/v1-MILESTONE-AUDIT.md 'See [a](/docs/a.md).'
commit_all "$D/repo" "ordinary planning artifacts, a milestone audit only counts directly under .planning"
run_lint "$D" link-cycles
assert_code "link-cycles: ROADMAP.md, STATE.md and a nested milestone audit are ordinary artifacts" 1
assert_out "link-cycles: a cycle of four" '^cycle of 4 artifacts:$'

D=$TMP/lc-generated
make_env "$D"
write_md "$D/repo" docs/a.md 'See [the rules](../.claude/CLAUDE.md).'
sed "s|^Fixture project text\\.\$|Fixture project text, see ${BT}docs/a.md${BT}.|" "$D/repo/.claude/CLAUDE.md" \
  >"$D/claude-md.new"
cat "$D/claude-md.new" >"$D/repo/.claude/CLAUDE.md"
commit_all "$D/repo" "a reference to docs/a.md inside a generated section"
run_lint "$D" link-cycles
assert_code "link-cycles: a reference inside a generated section is no link" 0
assert_out "link-cycles: only the link into CLAUDE.md is counted" \
  '^link-cycles: 1 dependency from 1 link between 2 artifacts, no cycle$'

D=$TMP/lc-hand
make_env "$D"
write_md "$D/repo" docs/a.md 'See [the rules](../.claude/CLAUDE.md).'
printf '\nA hand line with %s.\n' "${BT}docs/a.md${BT}" >>"$D/repo/.claude/CLAUDE.md"
HAND_LINE=$(awk '/^A hand line with/ { print NR }' "$D/repo/.claude/CLAUDE.md")
commit_all "$D/repo" "a reference to docs/a.md on a hand-written line"
run_lint "$D" link-cycles
assert_code "link-cycles: the same reference on a hand-written line is a link" 1
assert_out "link-cycles: the line of CLAUDE.md is named" \
  "^  \\.claude/CLAUDE\\.md -> docs/a\\.md: \\.claude/CLAUDE\\.md:$HAND_LINE\$"

D=$TMP/lc-newline
make_env "$D"
write_md "$D/repo" "docs/x"$'\n'"y.md" 'A file name with a newline.'
commit_all "$D/repo" "a Markdown path with a newline"
run_lint "$D" link-cycles
assert_code "link-cycles: a Markdown path with a newline" 1
assert_out "link-cycles: the step says that it cannot read the path" \
  '^link-cycles: a tracked Markdown path holds a newline'

D=$TMP/lc-reference-title
make_env "$D"
write_md "$D/repo" docs/a.md '[ref]: <b.md> "A title"' "[other]: c.md 'Another title'"
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
write_md "$D/repo" docs/c.md 'Back to [a](a.md).'
commit_all "$D/repo" "reference definitions with a title"
run_lint "$D" link-cycles
assert_code "link-cycles: a reference definition with a title" 1
assert_out "link-cycles: a definition in angle brackets with a title is a link" \
  '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'
assert_out "link-cycles: a bare definition with a title is a link" '^  docs/a\.md -> docs/c\.md: docs/a\.md:4$'

D=$TMP/lc-skill-dot
make_env "$D"
write_md "$D/repo" docs/a.md 'The skill is at .claude/skills/alpha.'
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Back to [a](/docs/a.md).'
commit_all "$D/repo" "a skill path at the end of a sentence"
run_lint "$D" link-cycles
assert_code "link-cycles: a skill path followed by the full stop of its sentence" 1
assert_out "link-cycles: the trailing dot is not part of the skill name" \
  '^  docs/a\.md -> \.claude/skills/alpha/: docs/a\.md:3$'

D=$TMP/lc-symlink
make_env "$D"
write_md "$D/repo" docs/a.md 'See [b](b.md).'
ln -s a.md "$D/repo/docs/b.md"
commit_all "$D/repo" "a symlink named like a Markdown file"
run_lint "$D" link-cycles
assert_code "link-cycles: a symlinked Markdown file is no artifact" 0
assert_out "link-cycles: nothing is read through the symlink" \
  '^link-cycles: 0 dependencies from 0 links between 0 artifacts, no cycle$'

D=$TMP/lc-deleted
make_env "$D"
write_md "$D/repo" docs/a.md 'See [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "two artifacts, one deleted from the working tree"
rm "$D/repo/docs/b.md"
run_lint "$D" link-cycles
assert_code "link-cycles: a tracked file that is deleted from the working tree is no artifact" 0

D=$TMP/lc-open-marker
make_env "$D"
write_md "$D/repo" docs/a.md 'See [the rules](../.claude/CLAUDE.md).'
printf '\n<!-- GSD:extra-start source:fixture -->\nA generated line.\n\nA hand line with %s.\n' "${BT}docs/a.md${BT}" \
  >>"$D/repo/.claude/CLAUDE.md"
OPEN_LINE=$(awk '/^<!-- GSD:extra-start/ { print NR }' "$D/repo/.claude/CLAUDE.md")
commit_all "$D/repo" "a GSD start marker with no end marker"
run_lint "$D" link-cycles
assert_code "link-cycles: a start marker with no end marker" 1
assert_out "link-cycles: the file and line of the open marker are named" \
  "^link-cycles: \\.claude/CLAUDE\\.md:$OPEN_LINE opens a GSD marker that no end marker closes"

# ---------------------------------------------------------------------------------------------------------------------
# claude-md-citations: a project skill never quotes the name of a section or rule of the hand-written part of
# .claude/CLAUDE.md (ADR-0029). The fixture file has the hand names "Fixture instructions" and "Hand section"; the
# headings "Project", "Project Skills" and "Developer Profile" sit between GSD markers and are no names. The cases run the
# real git, awk and sort and use write_md of the link-cycles cases (its text starts on line 3).
# citations_closing <count>: the pattern of the line that ends a failing step.
citations_closing() {
  echo "^claude-md-citations: citations: $1; every session loads \\.claude/CLAUDE\\.md, so a skill states its own step or" \
    "cites the ADR that owns the rule \\(ADR-0029\\)\$"
}

D=$TMP/cmc-allowed
make_env "$D"
write_md "$D/repo" .claude/skills/alpha/SKILL.md \
  "Regenerate ${BT}.claude/CLAUDE.md${BT} after the map refresh." \
  "Route a rule into the ${BT}## Hand section${BT} heading." \
  'The generated heading "Project Skills" is quoted, and so is "Project".' \
  'The words "Hand" and "section" stand apart.'
commit_all "$D/repo" "a skill that names the file, a code-span heading and apart words"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: a skill that only names the file or a heading in a code span" 0
assert_out "claude-md-citations: the step passes" '^ok +claude-md-citations'
assert_out "claude-md-citations: the passing line counts the names and the files read" \
  '^claude-md-citations: no citation of \.claude/CLAUDE\.md in \.claude/skills/ \(names: 2, files: 1\)$'

D=$TMP/cmc-planted
make_env "$D"
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Follow the rule "Hand section" of the file.'
commit_all "$D/repo" "a skill that quotes a section of .claude/CLAUDE.md"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: a skill that quotes a section name" 1
assert_out "claude-md-citations: the step fails" '^fail +claude-md-citations'
assert_out "claude-md-citations: the file, the line and the name are printed" \
  '^claude-md-citations: \.claude/skills/alpha/SKILL\.md:3: "Hand section" names a section or rule of \.claude/CLAUDE\.md$'
assert_out "claude-md-citations: the closing line counts the citations and names the owner" \
  "$(citations_closing 1)"

D=$TMP/cmc-wrapped
make_env "$D"
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'The rule "Hand' '  section" wraps onto the next line.'
write_md "$D/repo" .claude/skills/alpha/references/guide.md 'Intro.' '' 'It cites "Fixture instructions" here.'
commit_all "$D/repo" "a wrapped name and a name after a blank line"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: a name that wraps onto the next line" 1
assert_out "claude-md-citations: a wrapped name is reported on the line where its quote opens" \
  '^claude-md-citations: \.claude/skills/alpha/SKILL\.md:3: "Hand section" names a section or rule of \.claude/CLAUDE\.md$'
assert_out "claude-md-citations: a file below the skill directory is read, and the blank line does not move the line" \
  '^claude-md-citations: \.claude/skills/alpha/references/guide\.md:5: "Fixture instructions" names a section'
assert_out "claude-md-citations: two citations are counted" "$(citations_closing 2)"

D=$TMP/cmc-bold
make_env "$D"
printf '\n- **Fixture rule.** A hand rule.\n\n**Bold paragraph:** A hand paragraph.\n' >>"$D/repo/.claude/CLAUDE.md"
awk '{ print } $0 == "Fixture project text." { print ""; print "- **Generated rule.** A generated rule." }' \
  "$D/repo/.claude/CLAUDE.md" >"$D/claude-md.new"
cat "$D/claude-md.new" >"$D/repo/.claude/CLAUDE.md"
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Quote "Fixture rule" here.' 'Quote "Bold paragraph" here.' \
  'Quote "Generated rule" here.'
commit_all "$D/repo" "bold names of the hand-written part and a bold line of a generated section"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: the bold names of the hand-written part" 1
assert_out "claude-md-citations: a bold line that opens a list item is a name" \
  '^claude-md-citations: \.claude/skills/alpha/SKILL\.md:3: "Fixture rule" names a section'
assert_out "claude-md-citations: a bold paragraph opening loses its colon" \
  '^claude-md-citations: \.claude/skills/alpha/SKILL\.md:4: "Bold paragraph" names a section'
assert_no_out "claude-md-citations: a bold line between GSD markers is no name" '"Generated rule"'
assert_out "claude-md-citations: exactly two citations" "$(citations_closing 2)"

D=$TMP/cmc-no-claude-md
make_env "$D"
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Nothing quoted here.'
commit_all "$D/repo" "a skill and a missing .claude/CLAUDE.md"
rm "$D/repo/.claude/CLAUDE.md"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: .claude/CLAUDE.md is missing" 1
assert_out "claude-md-citations: the missing file is named" \
  '^claude-md-citations: \.claude/CLAUDE\.md is missing, so the step has no names to look for$'

# ---------------------------------------------------------------------------------------------------------------------
# The renovate step: the validator (a fake) and the note check (the real awk) over a fixture renovate.json5

# write_renovate_notes <repo> <line>...: a renovate.json5 with one rule whose prBodyNotes array holds the given lines.
write_renovate_notes() {
  local repo=$1
  shift
  {
    printf '{\n  packageRules: [\n    {\n      description: "fixture",\n      prBodyNotes: [\n'
    printf '        %s\n' "$@"
    printf '      ],\n    },\n  ],\n}\n'
  } >"$repo/renovate.json5"
}

# line_of <file> <text>: the number of the first line that holds the text.
line_of() {
  grep -n -F -m 1 -- "$2" "$1" | sed 's/:.*//'
}

D=$TMP/rn-empty
make_env "$D"
run_lint "$D" renovate
assert_code "renovate: a file without notes" 0
assert_out "renovate: a file without notes counts none" '^renovate: 0 pull request notes checked'
assert_calls "$D" "renovate: the validator runs" '^renovate-config-validator --strict renovate\.json5 \[token=\]$'

D=$TMP/rn-pass
make_env "$D"
cat >"$D/repo/renovate.json5" <<'JSON5'
{
  // A comment that mentions prBodyNotes is no note.
  packageRules: [
    {
      description: "block form",
      prBodyNotes: [
        "The pin is `mise.lock` with `locked = true`. Ask Claude Code to merge it.",
        "A note with an escaped \"quote\" and a \\ backslash. Ask Claude Code to merge it.",
      ],
    },
    {
      description: "inline form",
      prBodyNotes: ["Ask Claude Code to merge it."],
    },
  ],
}
JSON5
run_lint "$D" renovate
assert_code "renovate: good notes in both forms" 0
assert_out "renovate: good notes in both forms are counted" '^renovate: 3 pull request notes checked; '
assert_calls "$D" "renovate: the validator runs before good notes" \
  '^renovate-config-validator --strict renovate\.json5 \[token=\]$'

D=$TMP/rn-phrase
make_env "$D"
write_renovate_notes "$D/repo" '"Ask Claude Code to merge it.",' '"Merge it yourself.",'
NOTE_LINE=$(line_of "$D/repo/renovate.json5" 'Merge it yourself')
run_lint "$D" renovate
assert_code "renovate: a note without the phrase" 1
assert_out "renovate: the file and line of the note are named" \
  "^renovate\\.json5:$NOTE_LINE: the pull request note does not say \"Ask Claude Code\""
assert_eq "renovate: only the note without the phrase is named" "$(grep -c '^renovate\.json5:' <<<"$OUT")" "1"
assert_out "renovate: the failed step is listed" '^lint: failed steps: renovate$'
assert_calls "$D" "renovate: the validator ran although the notes fail" \
  '^renovate-config-validator --strict renovate\.json5 \[token=\]$'

D=$TMP/rn-command
make_env "$D"
write_renovate_notes "$D/repo" \
  "\"Ask Claude Code to run ${BT}./gradlew build${BT} first.\"," \
  "\"Ask Claude Code to run ${BT}mise lock${BT} first.\"," \
  "\"Ask Claude Code to run ${BT}scripts/qodana.sh${BT} first.\"," \
  "\"Ask Claude Code to run ${BT}/gsd-quick${BT} first.\","
run_lint "$D" renovate
assert_code "renovate: notes that name commands" 1
assert_eq "renovate: every command note is a finding" \
  "$(grep -c '^renovate\.json5:[0-9]*: the pull request note names the command' <<<"$OUT")" "4"
assert_out "renovate: a gradle command is named" "names the command ${BT}\\./gradlew build${BT}"
assert_out "renovate: a command with a blank is named" "names the command ${BT}mise lock${BT}"
assert_out "renovate: a script is named" "names the command ${BT}scripts/qodana\\.sh${BT}"
assert_out "renovate: a slash command is named" "names the command ${BT}/gsd-quick${BT}"

D=$TMP/rn-single-quote
make_env "$D"
write_renovate_notes "$D/repo" "'Ask Claude Code to merge it.',"
NOTE_LINE=$(line_of "$D/repo/renovate.json5" "'Ask Claude Code")
run_lint "$D" renovate
assert_code "renovate: a single-quoted note is not read" 1
assert_out "renovate: the line of the single-quoted note is named" "^renovate\\.json5:$NOTE_LINE: cannot read prBodyNotes"

D=$TMP/rn-quoted-key
make_env "$D"
cat >"$D/repo/renovate.json5" <<'JSON5'
{
  packageRules: [
    {
      "prBodyNotes": ["Ask Claude Code to merge it."],
    },
  ],
}
JSON5
NOTE_LINE=$(line_of "$D/repo/renovate.json5" '"prBodyNotes"')
run_lint "$D" renovate
assert_code "renovate: the key in quotes is not read" 1
assert_out "renovate: the line of the quoted key is named" "^renovate\\.json5:$NOTE_LINE: cannot read prBodyNotes"

D=$TMP/rn-unclosed
make_env "$D"
cat >"$D/repo/renovate.json5" <<'JSON5'
{
  packageRules: [
    {
      prBodyNotes: [
        "Ask Claude Code to merge it.",
JSON5
NOTE_LINE=$(line_of "$D/repo/renovate.json5" 'prBodyNotes')
run_lint "$D" renovate
assert_code "renovate: an array that is never closed" 1
assert_out "renovate: the line where the array opens is named" "^renovate\\.json5:$NOTE_LINE: cannot read prBodyNotes"

D=$TMP/rn-backtick
make_env "$D"
write_renovate_notes "$D/repo" "\"Ask Claude Code about the ${BT}mise.lock file.\","
NOTE_LINE=$(line_of "$D/repo/renovate.json5" 'Ask Claude Code about')
run_lint "$D" renovate
assert_code "renovate: a note with an odd number of backticks" 1
assert_out "renovate: the line of the unbalanced note is named" "^renovate\\.json5:$NOTE_LINE: cannot read the pull request note"

D=$TMP/rn-comment
make_env "$D"
write_renovate_notes "$D/repo" '"Ask Claude Code to merge it.", // a reason'
NOTE_LINE=$(line_of "$D/repo/renovate.json5" 'a reason')
run_lint "$D" renovate
assert_code "renovate: a comment after a note is not read" 1
assert_out "renovate: the line of the commented note is named" "^renovate\\.json5:$NOTE_LINE: cannot read prBodyNotes"

D=$TMP/rn-validator
make_env "$D"
write_renovate_notes "$D/repo" '"Ask Claude Code to merge it.",'
touch "$D/fail-renovate-config-validator"
run_lint "$D" renovate
assert_code "renovate: a failing validator" 1
assert_out "renovate: the notes are still checked when the validator fails" '^renovate: 1 pull request note checked'
assert_out "renovate: the failed step is listed after a failing validator" '^lint: failed steps: renovate$'

D=$TMP/rn-missing
make_env "$D"
rm "$D/repo/renovate.json5"
run_lint "$D" renovate
assert_code "renovate: a missing renovate.json5" 1
assert_out "renovate: the missing file is named" '^renovate: renovate\.json5 is missing or unreadable'

# ---------------------------------------------------------------------------------------------------------------------
# GitHub Actions: log groups, annotations and the step summary

D=$TMP/gha
make_env "$D"
touch "$D/fail-typos"
EXTRA_ENV="GITHUB_ACTIONS=true GITHUB_STEP_SUMMARY=$D/summary.md GH_TOKEN=job-token" run_lint "$D" --ci
assert_code "GitHub Actions" 1
assert_eq "GitHub Actions: one group per step" "$(grep -c '^::group::' <<<"$OUT")" "17"
assert_eq "GitHub Actions: every group is closed" "$(grep -c '^::endgroup::' <<<"$OUT")" "17"
assert_out "GitHub Actions: a failed step prints an error" '^::error title=lint::typos failed'
assert_eq "GitHub Actions: only the failed step prints an error" "$(grep -c '^::error' <<<"$OUT")" "1"
assert_eq "GitHub Actions: one summary row per step" "$(grep -c '^| [a-z-]* | [a-z]* | [0-9]* |$' "$D/summary.md")" "17"
assert_eq "GitHub Actions: the summary row of the failed step" \
  "$(grep -c '^| typos | failed | [0-9]* |$' "$D/summary.md")" "1"

D=$TMP/plain
make_env "$D"
EXTRA_ENV='GH_TOKEN=job-token' run_lint "$D" --ci
assert_no_out "outside GitHub Actions: no log groups" '^::group::'

echo
echo "$passed passed, $failed failed"
if [[ $failed -ne 0 ]]; then exit 1; fi
