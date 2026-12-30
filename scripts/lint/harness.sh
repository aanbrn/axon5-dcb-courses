# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The shared setup of the lint tests, sourced by scripts/test-lint.sh and by every scripts/lint/test-*.sh. A case runs
# lint.sh against a temporary git repository, with fake `actionlint`, `zizmor`, `typos` and the other lint tools first on
# a PATH that holds nothing else but symlinks to the few real tools the script needs. The fakes stand in for every tool
# but ripgrep and jq, which some checks run for real. The PATH of a case holds no perl. The fake `node` plays the GSD
# generator of the claude-md step: it answers `runtime-identity` and `generate-claude-md` from case files. Each fake logs
# its name, its arguments and whether GH_TOKEN is set, and fails when a marker file says so. So the tests prove which
# command every step runs, and a case sees a token in the log of the tool that got it.
# The file sets no shell option: each test sets its own.

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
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
  cksum mkdir ls rg jq diff cut sha256sum shasum; do
  if command -v "$tool" >/dev/null 2>&1; then ln -s "$(command -v "$tool")" "$SYSBIN/$tool"; fi
done
# The loop skips a missing tool silently, and the latin-script cases need the real rg and jq.
if [[ ! -e $SYSBIN/rg || ! -e $SYSBIN/jq ]]; then
  echo "${0##*/}: rg and jq must be on PATH; run it as mise x -- bash <test script>" >&2
  exit 1
fi

# The tools that make_env installs as fakes under their own names.
FAKE_NAMES='actionlint zizmor shellcheck editorconfig-checker reuse typos vale renovate-config-validator docker gh mise node'

# BT is a backtick, so that the fixture texts of the tests stay free of backticks inside single quotes.
BT=$(printf '\140')
export BT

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

# write_settings_schema <repo>: the inputs of the settings-schema step, which are settings that name the schema, an empty
# JSON object as the schema, and its pin.
write_settings_schema() {
  mkdir -p "$1/config/json-schemas"
  cat >"$1/.claude/settings.json" <<'JSON'
{
  "$schema": "../config/json-schemas/claude-code-settings.json"
}
JSON
  printf '{}\n' >"$1/config/json-schemas/claude-code-settings.json"
  cat >"$1/config/json-schemas/claude-code-settings.properties" <<'PIN'
# The pin of the fixture.
source=https://raw.githubusercontent.com/SchemaStore/schemastore/0123456789abcdef0123456789abcdef01234567/src/schemas/json/claude-code-settings.json
sha256=ca3d163bab055381827226140568f3bef7eaac187cebd76878e0b63e9e442356
PIN
}

# make_repo <repo>: a clean repository with LF line endings, a .gitattributes file, Markdown files, shell scripts
# (two of them tests), the GSD pin, a .claude/CLAUDE.md with generated sections and a .claude/settings.json with its
# pinned schema, one untracked test script that must never run, and the untracked GSD installation that the claude-md
# step runs (an empty file, the fake `node` answers).
make_repo() {
  local repo=$1
  mkdir -p "$repo/docs" "$repo/scripts/sub" "$repo/.github/workflows" "$repo/governance" "$repo/.claude" "$repo/.planning"
  git -C "$repo" init -q -b main
  printf '* text=auto eol=lf\n' >"$repo/.gitattributes"
  printf '# Readme\n' >"$repo/README.md"
  printf '# Page\n' >"$repo/docs/a.md"
  # The inputs of the cooldown step.
  printf '{\n  minimumReleaseAge: "7 days",\n}\n' >"$repo/renovate.json5"
  printf '[settings]\nminimum_release_age = "7d"\n' >"$repo/mise.toml"
  printf 'name: ci\n' >"$repo/.github/workflows/ci.yml"
  printf '1.0.0\n' >"$repo/governance/gsd-version"
  # The inputs of the skill-mapping step: nothing is mapped and nothing is listed.
  printf '{"agent_skills": {}}\n' >"$repo/.planning/config.json"
  printf '# The skills that no agent loads, each under its reason.\n' >"$repo/governance/unmapped-skills.txt"
  write_claude_md "$repo/.claude/CLAUDE.md"
  write_settings_schema "$repo"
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
  local dir=$1 extra
  shift
  read -r -a extra <<<"${EXTRA_ENV:-}"
  CODE=0
  : >"$dir/calls.log"
  : >"$dir/node-env.log"
  OUT=$(env -i HOME="$dir/home" PATH="$dir/bin:$SYSBIN" TMPDIR="$dir/tmp" FAKE_DIR="$dir" \
    LINT_ROOT="${ROOT_OVERRIDE:-$dir/repo}" GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1 ${extra[@]+"${extra[@]}"} \
    "$BASH_BIN" "$LINT" "$@" 2>&1) || CODE=$?
}

# run_check_script <dir> <script> args...: runs a check script of scripts/lint/ directly, with the real tools only and a
# HOME and a TMPDIR under dir; sets OUT and CODE.
run_check_script() {
  local dir=$1 script=$2
  shift 2
  mkdir -p "$dir/home" "$dir/tmp"
  CODE=0
  OUT=$(env -i PATH="$SYSBIN" HOME="$dir/home" TMPDIR="$dir/tmp" GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1 \
    "$BASH_BIN" "$script" "$@" 2>&1) || CODE=$?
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
!/.claude/settings.json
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

# `write_md <repo> <path> <text>...` writes one file with one line per argument after the heading line and a blank line,
# so the first text line is line 3.
write_md() {
  local file=$1/$2
  shift 2
  mkdir -p "$(dirname "$file")"
  {
    printf '# Fixture\n\n'
    printf '%s\n' "$@"
  } >"$file"
}

# finish: the totals, and exit 1 when a case failed. It ends every lint test.
finish() {
  echo
  echo "$passed passed, $failed failed"
  if [[ $failed -ne 0 ]]; then exit 1; fi
}
