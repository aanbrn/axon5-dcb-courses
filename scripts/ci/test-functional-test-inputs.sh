#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for functional-test-inputs.sh, which decides whether the `functional-test` job of ci.yml runs the
# build-logic TestKit suite. Every case builds a throwaway git repository with a real `git merge --no-ff` merge commit
# (the commit actions/checkout checks out for a pull request), runs the real script inside it and proves seven things:
# a pull request that changes none of the suite's inputs is skipped, with the changed files listed and a notice shown;
# a pull request that changes any one input runs the suite and names that input; every other event, a checkout that
# lacks the two merge parents and a missing GITHUB_OUTPUT never skip the suite by accident; changed file names cannot
# inject workflow commands, because every listing sits inside a stop-commands block with a random token; the input
# list still covers every repository path that build-logic declares as an input of its functional-test tasks or that a
# functional test copies out of the repository (the drift guard, which reads the real checkout); and a change of
# mise.toml or mise.lock counts only when it changes more than the `[tools]` entries of tools the job does not install,
# with malformed TOML, a failing python3 and a missing file on either side running the suite, and the script's
# job-tool list equal to the functional-test job's `install_args` (section 11, whose drift guard reads ci.yml). The last
# section proves that the script takes the mise locations from the governed list and decides nothing without it.
# The spec list and the negative list below are the executable specification of the input list, kept apart from the
# script's own array on purpose.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
SCRIPT="$SCRIPT_DIR/functional-test-inputs.sh"
# shellcheck source=/dev/null
source "$SCRIPT_DIR/../lib/tool-links.sh"
REPO_ROOT=$(cd "$SCRIPT_DIR/../.." && pwd)

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

# Hermetic git: no user or system configuration, a fixed identity, and nothing inherited from a hook or worktree.
unset GIT_DIR GIT_WORK_TREE GIT_INDEX_FILE
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1
export GIT_AUTHOR_NAME=test GIT_AUTHOR_EMAIL=test@example.invalid
export GIT_COMMITTER_NAME=test GIT_COMMITTER_EMAIL=test@example.invalid

passed=0
failed=0

RUN_MARKER='running the suite'
SKIP_MARKER='skipping the suite'
NOTICE_PREFIX='::notice title=Functional tests skipped::'
WARNING_PREFIX='::warning title=Functional tests not filtered::'

# --- assertion helpers ---------------------------------------------------------------------------

# expect <name> <command...>: passes when the command succeeds; a failure prints the last run's output.
expect() {
  local name=$1
  shift
  if "$@"; then
    passed=$((passed + 1))
    echo "ok   - $name"
  else
    failed=$((failed + 1))
    echo "FAIL - $name (exit $CODE)"
    while IFS= read -r line; do
      echo "       | $line"
    done <<<"$OUT"
  fi
}

contains() { grep -Fq -- "$1" <<<"$OUT"; }
absent() { ! grep -Fq -- "$1" <<<"$OUT"; }
has_line() { grep -Fxq -- "$1" <<<"$OUT"; }
# no_line_starts_with <text>: no output line begins with the text (a literal without regular-expression characters),
# the position at which a runner parses a command.
no_line_starts_with() { ! grep -q -- "^$1" <<<"$OUT"; }
exit_code_is() { [[ $CODE -eq $1 ]]; }
# output_is <line>: GITHUB_OUTPUT holds exactly that one line.
output_is() {
  [[ -f $OUTFILE && "$(cat "$OUTFILE")" == "$1" && $(wc -l <"$OUTFILE") -eq 1 ]]
}
# runs_suite: the decision is "run" and says so in the output and in GITHUB_OUTPUT.
runs_suite() { contains "$RUN_MARKER" && absent "$SKIP_MARKER" && output_is 'skip=false'; }
# skips_suite: the decision is "skip" and says so in the output and in GITHUB_OUTPUT.
skips_suite() { contains "$SKIP_MARKER" && absent "$RUN_MARKER" && output_is 'skip=true'; }

# line_no <exact-line>: the number of the first output line that equals the text, empty when there is none.
line_no() { { grep -nFx -- "$1" <<<"$OUT" || true; } | head -n 1 | cut -d: -f1; }

# stop_token: the token of the first `::stop-commands::` line.
stop_token() { { sed -n 's/^::stop-commands::\([0-9a-f]*\)$/\1/p' <<<"$OUT" || true; } | head -n 1; }

# wrapped_in_stop_block <line...>: a `::stop-commands::<token>` line (token of at least 16 hex characters) comes before
# every given output line and the matching `::<token>::` line after it.
wrapped_in_stop_block() {
  local token stop resume line n
  token=$(stop_token)
  [[ ${#token} -ge 16 ]] || return 1
  stop=$(line_no "::stop-commands::$token")
  resume=$(line_no "::$token::")
  [[ -n $stop && -n $resume && $stop -lt $resume ]] || return 1
  for line in "$@"; do
    n=$(line_no "$line")
    [[ -n $n && $n -gt $stop && $n -lt $resume ]] || return 1
  done
}

# --- repository helpers --------------------------------------------------------------------------

REPO=''
OUTFILE=''
CASE=0

# new_repo: a fresh hermetic repository on `main` with two commits, so HEAD of main has exactly one parent. It holds a
# file below build-logic for the rename case. Sets REPO.
new_repo() {
  CASE=$((CASE + 1))
  REPO="$TMP/repo-$CASE"
  git init -q -b main "$REPO"
  echo base >"$REPO/README.md"
  git -C "$REPO" add README.md
  git -C "$REPO" commit -q -m 'base: readme'
  mkdir -p "$REPO/build-logic" "$REPO/docs"
  echo base >"$REPO/build-logic/x.txt"
  echo base >"$REPO/docs/index.md"
  git -C "$REPO" add build-logic docs
  git -C "$REPO" commit -q -m 'base: build-logic and docs'
}

# branch_change <path...>: a commit on the branch `branch`, made from main, that adds or rewrites each path.
branch_change() {
  local p
  git -C "$REPO" checkout -q -B branch main
  for p in "$@"; do
    mkdir -p "$REPO/$(dirname "$p")"
    printf 'change %s\n' "$RANDOM$RANDOM" >"$REPO/$p"
    git -C "$REPO" --literal-pathspecs add -- "$p"
  done
  git -C "$REPO" commit -q -m 'branch change'
}

# merge_branch: the branch `pr` is the real merge commit of `branch` into main, like a pull request's merge ref.
merge_branch() {
  git -C "$REPO" checkout -q -B pr main
  git -C "$REPO" merge -q --no-ff --no-edit branch
}

# pr_merge <path...>: branch_change then merge_branch, leaving the full repository on the merge commit.
pr_merge() {
  branch_change "$@"
  merge_branch
}

# shallow_clone <depth>: clones `pr` of the current repository to $TMP/clone-N with that depth, as actions/checkout does.
# Sets CLONE.
CLONE=''
shallow_clone() {
  CLONE="$TMP/clone-$CASE-$1"
  rm -rf "$CLONE"
  git clone -q --depth "$1" --branch pr "file://$REPO" "$CLONE" 2>/dev/null
}

# new_out: a fresh GITHUB_OUTPUT file for one run.
new_out() {
  OUTFILE="$TMP/out-$CASE-$RANDOM$RANDOM"
}

# The environment that the script starts with, and nothing else: a PATH of the tools that it runs, a HOME and a TMPDIR
# inside the test's own temporary directory (the script creates a temporary directory and runs git and python3), and the
# hermetic git pair (`env -i` drops the exported copies). No variable of the caller, such as the Actions variables of a
# runner, reaches the script.
link_tools "$TMP/tools" bash dirname git grep mktemp od python3 rm tr
BASE_ENV=(PATH="$TMP/tools" HOME="$TMP" TMPDIR="$TMP" GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1)

# run_script <dir> [VAR=value...]: runs the script inside the repository in an environment built from nothing: `env -i`
# with BASE_ENV and the given variables is the whole environment, so a run behaves the same on a runner and on a
# workstation. Sets OUT (both streams) and CODE.
run_script() {
  local dir=$1
  shift
  CODE=0
  OUT=$(cd "$dir" && env -i "${BASE_ENV[@]}" "$@" bash "$SCRIPT" 2>&1) || CODE=$?
}

# run_pr <dir> [VAR=value...]: run_script as a pull_request event with a fresh GITHUB_OUTPUT file.
run_pr() {
  local dir=$1
  shift
  new_out
  run_script "$dir" GITHUB_EVENT_NAME=pull_request GITHUB_OUTPUT="$OUTFILE" "$@"
}

# one_path_runs <path>: a merge that changes only that path runs the suite and names the path.
one_path_runs() {
  new_repo
  pr_merge "$1"
  run_pr "$REPO"
  runs_suite && has_line "  $1"
}

# one_path_skips <path>: a merge that changes only that path skips the suite.
one_path_skips() {
  new_repo
  pr_merge "$1"
  run_pr "$REPO"
  skips_suite && has_line "  $1"
}

# --- 1. docs only, in the CI shape: a depth-2 clone of a real merge commit ----------------------------

new_repo
pr_merge README.md docs/adr/0099-example.md
shallow_clone 2
run_pr "$CLONE"
expect "docs only, depth 2: exits 0" exit_code_is 0
expect "docs only, depth 2: skips the suite" skips_suite
expect "docs only, depth 2: lists README.md" has_line '  README.md'
expect "docs only, depth 2: lists docs/adr/0099-example.md" has_line '  docs/adr/0099-example.md'
expect "docs only, depth 2: counts the changed files" contains 'none of the 2 changed files is an input of it'
expect "docs only, depth 2: prints no annotation outside Actions" absent '::'

run_pr "$CLONE" GITHUB_ACTIONS=true
expect "docs only under Actions: skips the suite" skips_suite
expect "docs only under Actions: raises the notice" contains "$NOTICE_PREFIX"
expect "docs only under Actions: wraps the listing in a stop-commands block" wrapped_in_stop_block '  README.md' '  docs/adr/0099-example.md'

# --- 2. build-logic change, in the CI shape ----------------------------------------------------------

new_repo
pr_merge build-logic/src/main/kotlin/courses.formatting.gradle.kts
shallow_clone 2
run_pr "$CLONE"
expect "build-logic change, depth 2: exits 0" exit_code_is 0
expect "build-logic change, depth 2: runs the suite" runs_suite
expect "build-logic change, depth 2: lists the path" has_line '  build-logic/src/main/kotlin/courses.formatting.gradle.kts'
expect "build-logic change, depth 2: counts the inputs" contains '1 of the 1 changed files are inputs of it'

run_pr "$CLONE" GITHUB_ACTIONS=true
expect "build-logic change under Actions: runs the suite" runs_suite
expect "build-logic change under Actions: raises no skip notice" absent "$NOTICE_PREFIX"
expect "build-logic change under Actions: wraps the listing in a stop-commands block" wrapped_in_stop_block '  build-logic/src/main/kotlin/courses.formatting.gradle.kts'

# --- 3. one case per input path: each changed alone, each must run the suite and name the path --------

SPEC_PATHS=(
  build-logic/src/main/kotlin/courses.formatting.gradle.kts
  build-logic/src/functionalTest/kotlin/Example.kt
  build-logic/build.gradle.kts
  build-logic/settings.gradle.kts
  settings.gradle.kts
  gradle.properties
  gradle/libs.versions.toml
  gradle/wrapper/gradle-wrapper.properties
  gradle/wrapper/gradle-wrapper.jar
  gradlew
  gradle/gradle-daemon-jvm.properties
  .java-version
  .nvmrc
  platform/build.gradle.kts
  governance/dependency-licences.json
  NOTICE
  .prettierrc.yaml
  .taplo.toml
  .editorconfig
  qodana.yaml
  .qodana/profiles/courses.xml
  renovate.json5
  config/detekt/detekt.yml
  config/spotless/license-header.txt
  scripts/ci/maven-central-mirror.init.gradle.kts
  scripts/ci/retry-on-rate-limit.sh
  scripts/ci/functional-test-inputs.sh
  scripts/governance/governed-paths.sh
  .github/workflows/ci.yml
  .github/actions/maven-central-mirror/action.yml
  .github/actions/setup-gradle-ci/action.yml
  .github/actions/setup-mise/action.yml
  mise.toml
  mise.lock
  .mise.toml
  mise.local.toml
  .mise.local.toml
  mise/config.toml
  .mise/config.toml
  .mise/config.local.toml
  .mise/conf.d/tools.toml
  .config/mise.toml
  .config/mise.local.toml
  .config/mise/config.toml
  .tool-versions
  .miserc.toml
  .miserc.local.toml
  .config/miserc.toml
)
for spec_path in "${SPEC_PATHS[@]}"; do
  expect "input $spec_path: runs the suite and names the path" one_path_runs "$spec_path"
done

# --- 4. paths that are not inputs, each changed alone, each must skip ----------------------------------

NEGATIVE_PATHS=(
  README.md
  docs/adr/0099-example.md
  docs/upstream/0099-example.md
  .planning/STATE.md
  backend/command-service/src/main/kotlin/Example.kt
  backend/command-service/build.gradle.kts
  build.gradle.kts
  tooling/code-rules/build.gradle.kts
  .github/workflows/codeql.yml
  scripts/upstream/changed-dependencies.sh
  compose.yaml
  gradle/README.md
  gradlew.bat
  build-logic-notes.md
  .mise/locks/npm-renovate/probe/package.json
)
for negative_path in "${NEGATIVE_PATHS[@]}"; do
  expect "not an input $negative_path: skips the suite" one_path_skips "$negative_path"
done

# --- 5. drift guard over the real checkout -------------------------------------------------------------

# The `"../X"` literals of build-logic's Gradle scripts: the files and directories the `functionalTest` task declares
# as inputs and the catalog and detekt configuration the build reads. A literal with a `$` is not a path.
declared_inputs=$(
  { grep -ho '"\.\./[^"$]*"' "$REPO_ROOT/build-logic/build.gradle.kts" "$REPO_ROOT/build-logic/settings.gradle.kts" || true; } |
    sed 's|^"\.\./||; s|"$||' | sort -u
)
declared_count=$(grep -c . <<<"$declared_inputs" || true)

# The `copyFromRepo("X")` literals of the functional tests: the repository files the fixtures copy.
copied_files=$(
  { grep -rhoE 'copyFromRepo\("[^"$]*"\)' "$REPO_ROOT/build-logic/src/functionalTest" || true; } |
    sed 's|^copyFromRepo("||; s|")$||' | sort -u
)
copied_count=$(grep -c . <<<"$copied_files" || true)

CODE=0
OUT="declared inputs found: $declared_count, copyFromRepo literals found: $copied_count"
at_least() { [[ $1 -ge $2 ]]; }
expect "drift guard: finds at least 10 declared inputs (14 when written)" at_least "$declared_count" 10
expect "drift guard: finds at least 8 copied files (11 when written)" at_least "$copied_count" 8

# drift_path_runs <path>: a merge that changes the path (a probe file below it when it is a directory) runs the suite.
drift_path_runs() {
  local target=$1
  if [[ -d "$REPO_ROOT/$1" ]]; then
    target="$1/drift-probe.txt"
  fi
  new_repo
  pr_merge "$target"
  run_pr "$REPO"
  runs_suite
}

while IFS= read -r drift_path; do
  [[ -n $drift_path ]] || continue
  expect "drift guard, declared input $drift_path: runs the suite" drift_path_runs "$drift_path"
done <<<"$declared_inputs"

while IFS= read -r drift_path; do
  [[ -n $drift_path ]] || continue
  expect "drift guard, copied file $drift_path: runs the suite" drift_path_runs "$drift_path"
done <<<"$copied_files"

# --- 6. every event but pull_request runs the suite ---------------------------------------------------

new_repo
pr_merge README.md docs/adr/0099-example.md
shallow_clone 2
for event in push workflow_dispatch merge_group; do
  new_out
  run_script "$CLONE" GITHUB_EVENT_NAME="$event" GITHUB_OUTPUT="$OUTFILE"
  expect "$event event, docs only: runs the suite" runs_suite
  expect "$event event, docs only: names the event" contains "the '$event' event always runs it"
done
new_out
run_script "$CLONE" GITHUB_OUTPUT="$OUTFILE"
expect "no event, docs only: runs the suite" runs_suite
expect "no event, docs only: names the missing event" contains "the '<unset>' event always runs it"

# --- 7. a checkout without both merge parents runs the suite -------------------------------------------

new_repo
pr_merge README.md docs/adr/0099-example.md
shallow_clone 1
run_pr "$CLONE"
expect "depth 1: runs the suite" runs_suite
expect "depth 1: says the change cannot be compared" contains 'cannot be compared'
expect "depth 1: counts the parents" contains 'HEAD has 0 parent(s) in this checkout'
expect "depth 1: prints no warning outside Actions" absent '::warning'
run_pr "$CLONE" GITHUB_ACTIONS=true
expect "depth 1 under Actions: runs the suite" runs_suite
expect "depth 1 under Actions: raises the warning" contains "$WARNING_PREFIX"

# The full repository checked out at the single-parent tip of main.
git -C "$REPO" checkout -q main
run_pr "$REPO"
expect "single parent: runs the suite" runs_suite
expect "single parent: says the change cannot be compared" contains 'cannot be compared'
expect "single parent: counts the parents" contains 'HEAD has 1 parent(s) in this checkout'
run_pr "$REPO" GITHUB_ACTIONS=true
expect "single parent under Actions: raises the warning" contains "$WARNING_PREFIX"

# --- 8. a file moved out of the inputs counts as a change of the inputs --------------------------------

new_repo
git -C "$REPO" checkout -q -B branch main
mkdir -p "$REPO/docs"
git -C "$REPO" mv build-logic/x.txt docs/x.txt
git -C "$REPO" commit -q -m 'branch: move out of build-logic'
merge_branch
run_pr "$REPO"
expect "rename out of build-logic: runs the suite" runs_suite
expect "rename out of build-logic: names the deleted path" has_line '  build-logic/x.txt'

# --- 9. changed file names cannot inject workflow commands --------------------------------------------

new_repo
injected_name='::warning::injected.md'
pr_merge "$injected_name" 'docs/a*b.md'
shallow_clone 2
run_pr "$CLONE" GITHUB_ACTIONS=true
expect "name that looks like a command: still skips the suite" skips_suite
expect "name that looks like a command: sits inside the stop-commands block" wrapped_in_stop_block "  $injected_name" '  docs/a*b.md'
expect "name that looks like a command: raises only the fixed notice" contains "$NOTICE_PREFIX"

new_repo
newline_name=$'docs/line\n::error::injected.md'
pr_merge "$newline_name"
shallow_clone 2
run_pr "$CLONE" GITHUB_ACTIONS=true
expect "name with a newline: still skips the suite" skips_suite
expect "name with a newline: starts no line with a command" no_line_starts_with '::error::'
expect "name with a newline: is quoted on one line" contains '"docs/line\n::error::injected.md"'

# --- 10. GITHUB_OUTPUT is optional and arguments are refused --------------------------------------------

new_repo
pr_merge README.md
shallow_clone 2
run_script "$CLONE" GITHUB_EVENT_NAME=pull_request
expect "GITHUB_OUTPUT unset: exits 0" exit_code_is 0
expect "GITHUB_OUTPUT unset: still prints the decision" contains "$SKIP_MARKER"

CODE=0
OUT=$(cd "$CLONE" && env -i "${BASE_ENV[@]}" bash "$SCRIPT" unexpected 2>&1) || CODE=$?
expect "an argument: exits 2" exit_code_is 2
expect "an argument: prints the usage line" contains 'usage: functional-test-inputs.sh'

# --- 11. mise.toml and mise.lock count only through the job's settings and tools --------------------------

# The base of every case: a small mise.toml and mise.lock of the real shape, with the two tools the job installs and one
# npm tool it never installs, whose lock entry points into .mise/locks like the real npm:renovate entry.
MISE_TOML='# Pinned tools.
min_version = "2026.11.14"

[settings]
locked = true

[tools]
"aqua:mvdan/sh" = "3.14.1"
"aqua:tamasfe/taplo" = "0.10.0"
# A tool the job never installs.
"npm:renovate" = { version = "44.261.3", trust_policy_excludes = ["@yarnpkg/libzip@3.2.2"] }
'
MISE_LOCK='# @generated - this file is auto-generated by mise lock

lockfile_version = 4

[[tools."aqua:mvdan/sh"]]
version = "3.14.1"
backend = "aqua:mvdan/sh"

[tools."aqua:mvdan/sh"."platforms.linux-x64"]
checksum = "sha256:76e77641"

[[tools."aqua:tamasfe/taplo"]]
version = "0.10.0"
backend = "aqua:tamasfe/taplo"

[tools."aqua:tamasfe/taplo"."platforms.linux-x64"]
checksum = "sha256:11111111"

[[tools."npm:renovate"]]
version = "44.261.3"
aube = { path = ".mise/locks/npm-renovate/44.261.3~aa673d8d", digest = "sha256:55555555" }
backend = "npm:renovate"
'
# The pull request #60 shape: npm:renovate bumped in both files, with its new sidecar lock files under .mise/locks.
RENOVATE_TOML=${MISE_TOML//44.261.3/44.262.0}
RENOVATE_LOCK=${MISE_LOCK//44.261.3/44.262.0}
RENOVATE_LOCK=${RENOVATE_LOCK//sha256:55555555/sha256:66666666}
RENOVATE_LOCKS_DIR='.mise/locks/npm-renovate/44.262.0~bb12cd34'

# new_mise_repo: new_repo plus a commit on main that adds the base mise.toml and mise.lock.
new_mise_repo() {
  new_repo
  printf '%s' "$MISE_TOML" >"$REPO/mise.toml"
  printf '%s' "$MISE_LOCK" >"$REPO/mise.lock"
  git -C "$REPO" add mise.toml mise.lock
  git -C "$REPO" commit -q -m 'base: mise'
}

# branch_write <path> <content> [<path> <content>...]: a commit on the branch `branch`, made from main, that writes each
# path with exactly its content.
branch_write() {
  git -C "$REPO" checkout -q -B branch main
  while [[ $# -ge 2 ]]; do
    mkdir -p "$REPO/$(dirname "$1")"
    printf '%s' "$2" >"$REPO/$1"
    git -C "$REPO" --literal-pathspecs add -- "$1"
    shift 2
  done
  git -C "$REPO" commit -q -m 'branch change'
}

# mise_pr <path> <content> [...]: new_mise_repo, branch_write and merge_branch, then runs the script on the merge.
mise_pr() {
  new_mise_repo
  branch_write "$@"
  merge_branch
  run_pr "$REPO"
}

# renovate_pr: the pull request #60 shape.
renovate_pr() {
  mise_pr mise.toml "$RENOVATE_TOML" mise.lock "$RENOVATE_LOCK" \
    "$RENOVATE_LOCKS_DIR/package.json" '{}' "$RENOVATE_LOCKS_DIR/aube-lock.yaml" 'lockfileVersion: 1'
}

ONLY_OTHER_TOOLS='mise.toml or mise.lock changed only in entries of tools the job does not install'
# annotation_count_is <n>: exactly n output lines start a notice, warning or error annotation.
annotation_count_is() { [[ $({ grep -cE '^::(notice|warning|error)' <<<"$OUT" || true; }) -eq $1 ]]; }

renovate_pr
expect "mise, pull request #60 shape: skips the suite" skips_suite
expect "mise, pull request #60 shape: lists mise.toml" has_line '  mise.toml'
expect "mise, pull request #60 shape: lists mise.lock" has_line '  mise.lock'
expect "mise, pull request #60 shape: lists the new .mise/locks files" has_line "  $RENOVATE_LOCKS_DIR/package.json"
expect "mise, pull request #60 shape: says only other tools changed" contains "$ONLY_OTHER_TOOLS"
expect "mise, pull request #60 shape: counts the changed files" contains 'none of the 4 changed files is an input of it'

run_pr "$REPO" GITHUB_ACTIONS=true
expect "mise, pull request #60 shape under Actions: skips the suite" skips_suite
expect "mise, pull request #60 shape under Actions: keeps the mise lines in the stop-commands block" \
  wrapped_in_stop_block '  mise.toml' '  mise.lock' "  $RENOVATE_LOCKS_DIR/aube-lock.yaml"
expect "mise, pull request #60 shape under Actions: raises only the skip notice" annotation_count_is 1

mkdir -p "$TMP/failing-python"
printf '#!/bin/sh\nexit 1\n' >"$TMP/failing-python/python3"
chmod +x "$TMP/failing-python/python3"
run_pr "$REPO" PATH="$TMP/failing-python:$TMP/tools"
expect "mise, a python3 that fails: runs the suite" runs_suite
expect "mise, a python3 that fails: names mise.toml" has_line '  mise.toml'

mise_pr mise.toml "${MISE_TOML//3.14.1/3.14.2}" mise.lock "${MISE_LOCK//3.14.1/3.14.2}"
expect "mise, shfmt bump: runs the suite" runs_suite
expect "mise, shfmt bump: names mise.toml" has_line '  mise.toml'
expect "mise, shfmt bump: names mise.lock" has_line '  mise.lock'

mise_pr mise.lock "${MISE_LOCK//sha256:11111111/sha256:22222222}"
expect "mise, taplo checksum change in mise.lock alone: runs the suite" runs_suite
expect "mise, taplo checksum change in mise.lock alone: names mise.lock" has_line '  mise.lock'

mise_pr mise.toml "${MISE_TOML//locked = true/locked = false}"
expect "mise, [settings] change: runs the suite" runs_suite

mise_pr mise.toml "${MISE_TOML//2026.11.14/2026.11.20}"
expect "mise, min_version change: runs the suite" runs_suite

mise_pr mise.toml "$MISE_TOML"$'\n[env]\nPROBE = "1"\n'
expect "mise, an added [env] table: runs the suite" runs_suite

mise_pr mise.toml "${MISE_TOML//# A tool the job never installs./# A tool the job never installs, with a new comment.}"
expect "mise, comment-only mise.toml change: skips the suite" skips_suite
expect "mise, comment-only mise.toml change: lists mise.toml" has_line '  mise.toml'

mise_pr mise.toml "${MISE_TOML//\[tools\]/[tools}"
expect "mise, unparsable TOML at head: runs the suite" runs_suite
expect "mise, unparsable TOML at head: names mise.toml" has_line '  mise.toml'

new_repo
printf '%s' "${MISE_TOML//\[tools\]/[tools}" >"$REPO/mise.toml"
git -C "$REPO" add mise.toml
git -C "$REPO" commit -q -m 'base: broken mise.toml'
branch_write mise.toml "$RENOVATE_TOML"
merge_branch
run_pr "$REPO"
expect "mise, unparsable TOML at base: runs the suite" runs_suite

new_mise_repo
git -C "$REPO" checkout -q -B branch main
git -C "$REPO" rm -q mise.toml
git -C "$REPO" commit -q -m 'branch: delete mise.toml'
merge_branch
run_pr "$REPO"
expect "mise, mise.toml deleted: runs the suite" runs_suite
expect "mise, mise.toml deleted: names mise.toml" has_line '  mise.toml'

mise_pr mise.toml "$RENOVATE_TOML" mise.lock "$RENOVATE_LOCK" "$RENOVATE_LOCKS_DIR/package.json" '{}' \
  build-logic/src/main/kotlin/courses.formatting.gradle.kts '// change'
expect "mise, npm:renovate bump with a build-logic change: runs the suite" runs_suite
expect "mise, npm:renovate bump with a build-logic change: names the build-logic path" \
  has_line '  build-logic/src/main/kotlin/courses.formatting.gradle.kts'
expect "mise, npm:renovate bump with a build-logic change: counts only that path as an input" \
  contains '1 of the 4 changed files are inputs of it'
not_listed() { ! has_line "$1"; }
expect "mise, npm:renovate bump with a build-logic change: does not name mise.toml" not_listed '  mise.toml'

# Drift guard: the script's job-tool list equals the setup-mise `install_args` of the functional-test job.
script_tools=$(sed -n 's/^readonly JOB_TOOLS=(\(.*\))$/\1/p' "$SCRIPT")
workflow_tools=$(
  sed -n '/^  functional-test:/,/^  [a-z][a-z-]*:$/p' "$REPO_ROOT/.github/workflows/ci.yml" |
    sed -n 's/^ *install_args: *//p'
)
CODE=0
OUT="script: '$script_tools', workflow: '$workflow_tools'"
same_tools() { [[ -n $script_tools && $script_tools == "$workflow_tools" ]]; }
expect "mise, drift guard: the job-tool list equals the functional-test job's install_args" same_tools

# --- 12. the mise locations come from the governed list ---------------------------------------------------

# new_tree: copies the script with the library and the list it reads into a tree of its own, which a case then changes,
# and makes run_script run that copy. Sets TREE and SCRIPT.
TREE=''
new_tree() {
  TREE="$TMP/tree-$CASE"
  mkdir -p "$TREE/scripts/ci" "$TREE/scripts/governance" "$TREE/governance"
  cp "$SCRIPT_DIR/functional-test-inputs.sh" "$TREE/scripts/ci/"
  cp "$REPO_ROOT/scripts/governance/governed-paths.sh" "$TREE/scripts/governance/"
  cp "$REPO_ROOT/governance/governed-paths.txt" "$TREE/governance/"
  SCRIPT="$TREE/scripts/ci/functional-test-inputs.sh"
}
# decides_nothing: the step fails and writes no decision.
decides_nothing() { [[ $CODE -ne 0 && ! -s $OUTFILE ]]; }

new_repo
pr_merge .config/mise.new.toml .tool-versions
new_tree
echo '.config/mise.new.toml' >>"$TREE/governance/governed-paths.txt"
run_pr "$REPO"
expect "governed list, an added mise location: runs the suite" runs_suite
expect "governed list, an added mise location: names it" has_line '  .config/mise.new.toml'

for entry in '.config/mise.**.toml' '/mise.toml' '../mise.toml' '.config/mise/..'; do
  cp "$REPO_ROOT/governance/governed-paths.txt" "$TREE/governance/governed-paths.txt"
  echo "$entry" >>"$TREE/governance/governed-paths.txt"
  run_pr "$REPO" GITHUB_ACTIONS=true
  expect "governed list, the mise entry $entry: decides nothing" decides_nothing
  expect "governed list, the mise entry $entry: names it in a stop-commands block" wrapped_in_stop_block "  $entry"
done

grep -vFx '.tool-versions' "$REPO_ROOT/governance/governed-paths.txt" >"$TREE/governance/governed-paths.txt"
run_pr "$REPO"
expect "governed list, a removed mise location: is no input any more" skips_suite

printf 'mise\t.toml\n' >>"$TREE/governance/governed-paths.txt"
run_pr "$REPO"
expect "governed list, malformed: decides nothing" decides_nothing
expect "governed list, malformed: names the reason" contains 'entry contains a character outside printable ASCII'
rm "$TREE/governance/governed-paths.txt"
run_pr "$REPO"
expect "governed list, missing: decides nothing" decides_nothing

new_tree
: >"$TREE/scripts/governance/governed-paths.sh"
run_pr "$REPO"
expect "governed-paths.sh, empty: decides nothing" decides_nothing
echo 'governed_globs() { :; }' >"$TREE/scripts/governance/governed-paths.sh"
run_pr "$REPO"
expect "governed-paths.sh, no answer: decides nothing" decides_nothing
rm "$TREE/scripts/governance/governed-paths.sh"
run_pr "$REPO"
expect "governed-paths.sh, missing: decides nothing" decides_nothing

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
