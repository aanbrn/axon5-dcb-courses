#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for functional-test-inputs.sh, which decides whether the `functional-test` job of ci.yml runs the
# build-logic TestKit suite. Every case builds a throwaway git repository with a real `git merge --no-ff` merge commit
# (the commit actions/checkout checks out for a pull request), runs the real script inside it and proves five things:
# a pull request that changes none of the suite's inputs is skipped, with the changed files listed and a notice shown;
# a pull request that changes any one input runs the suite and names that input; every other event, a checkout that
# lacks the two merge parents and a missing GITHUB_OUTPUT never skip the suite by accident; changed file names cannot
# inject workflow commands, because every listing sits inside a stop-commands block with a random token; and the
# input list still covers every repository path that build-logic declares as an input of its `functionalTest` task
# or that a functional test copies out of the repository (the drift guard, which reads the real checkout).
# The spec list and the negative list below are the executable specification of the input list, kept apart from the
# script's own array on purpose.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
SCRIPT="$SCRIPT_DIR/functional-test-inputs.sh"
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

# run_script <dir> [VAR=value...]: runs the script inside the repository with none of the Actions variables except the
# given ones, so a run behaves the same on a runner. Sets OUT (both streams) and CODE.
run_script() {
  local dir=$1
  shift
  CODE=0
  OUT=$(cd "$dir" && env -u GITHUB_ACTIONS -u GITHUB_EVENT_NAME -u GITHUB_OUTPUT "$@" bash "$SCRIPT" 2>&1) || CODE=$?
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
pr_merge build-logic/src/main/kotlin/courses.root.gradle.kts
shallow_clone 2
run_pr "$CLONE"
expect "build-logic change, depth 2: exits 0" exit_code_is 0
expect "build-logic change, depth 2: runs the suite" runs_suite
expect "build-logic change, depth 2: lists the path" has_line '  build-logic/src/main/kotlin/courses.root.gradle.kts'
expect "build-logic change, depth 2: counts the inputs" contains '1 of the 1 changed files are inputs of it'

run_pr "$CLONE" GITHUB_ACTIONS=true
expect "build-logic change under Actions: runs the suite" runs_suite
expect "build-logic change under Actions: raises no skip notice" absent "$NOTICE_PREFIX"
expect "build-logic change under Actions: wraps the listing in a stop-commands block" wrapped_in_stop_block '  build-logic/src/main/kotlin/courses.root.gradle.kts'

# --- 3. one case per input path: each changed alone, each must run the suite and name the path --------

SPEC_PATHS=(
  build-logic/src/main/kotlin/courses.root.gradle.kts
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
  .github/workflows/ci.yml
  .github/actions/maven-central-mirror/action.yml
  mise.toml
  mise.lock
  .mise/locks/npm-renovate/probe/package.json
  .mise.toml
  mise.local.toml
  .mise.local.toml
  mise/config.toml
  .mise/config.toml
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
  tooling/architecture/build.gradle.kts
  .github/workflows/codeql.yml
  scripts/upstream/changed-dependencies.sh
  compose.yaml
  gradle/README.md
  gradlew.bat
  build-logic-notes.md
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
OUT=$(cd "$CLONE" && env -u GITHUB_ACTIONS -u GITHUB_EVENT_NAME -u GITHUB_OUTPUT bash "$SCRIPT" unexpected 2>&1) || CODE=$?
expect "an argument: exits 2" exit_code_is 2
expect "an argument: prints the usage line" contains 'usage: functional-test-inputs.sh'

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
