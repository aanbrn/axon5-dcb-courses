#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The shell-tests-and-isolation step. It has two jobs. It runs every tracked shell test (scripts/test-*.sh and
# scripts/*/test-*.sh), so a new one joins the job without editing the workflow. And it enforces the isolation rule for
# shell tests, which the Build Rules of .claude/CLAUDE.md own: how a test starts every script of the repository, and with
# which allowlist. This header owns how the step enforces that rule and what it cannot see.
#
# Each test runs in the environment of a GitHub Actions runner: the variables that a runner exports to every step are set
# to decoys (GITHUB_ACTIONS, CI, GITHUB_REPOSITORY, GITHUB_SHA, GITHUB_BASE_REF, GITHUB_HEAD_REF, GITHUB_EVENT_NAME,
# GITHUB_OUTPUT, GITHUB_STEP_SUMMARY, GITHUB_ENV, GITHUB_PATH, GITHUB_STATE, RUNNER_TEMP and JAVA_HOME, where the files
# and directories lie in the step's temporary directory), so a test that inherits one behaves the same on a workstation
# as in CI. GH_TOKEN and GITHUB_TOKEN are never decoyed, because no test sees a token: lint.sh drops both before a step.
#
# The check does not read the test source. The step starts every test with BASH_ENV pointing at a hook file. bash sources
# that file in every process that inherits it, and `env -i` drops it, so only a script started with a cleared environment
# never loads it. The hook installs a one-shot DEBUG trap: at the first command of the started script the trap removes
# itself and, when the base name of `$0` ends in `.sh` and does not start with `test-`, appends the test and the script
# to a log. A trap that fires at the first command sees the script path on macOS bash 3.2 as well, which has not set `$0`
# to the script yet while it reads BASH_ENV.
#
# `env -i` drops the hook, so a test that clears the environment and then hands the caller's PATH back needs a second
# look. The step starts every test with a directory of its own first on PATH, so a PATH that names this directory comes
# from the caller. The directory holds one program, an `env` that appends the test and the script to the same log when
# the PATH it is told to set names the directory, and then becomes the real `env`. It reports an `env -i` without any
# PATH too, because bash then falls back to the system directories. A test that links `env` for its scripts links this
# one.
#
# The step fails when a test fails or the log has a line, even when every test passed, and prints one line per pair:
# `inherited environment: <test> started <script>` or `inherited PATH: <test> started <script>`.
#
# Limits: neither look sees `bash -c` commands, executables without a `.sh` name or the scripts that a script under test
# starts in turn (a grandchild). A test escapes the first when it removes BASH_ENV, and the second when it starts `env`
# by its path or writes the system directories into PATH instead of a directory of links. Nobody does that by accident,
# so a review has to catch it.
#
# To run one test alone: `mise x -- bash scripts/<dir>/test-<name>.sh`. It runs without the runner's variables and
# without the check, so only the whole step reproduces a CI failure.
#
# Usage: shell-tests-and-isolation.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 every test passes and none hands on its environment or its PATH, 1 otherwise, 2 usage error.
set -euo pipefail

# The repository root, which lint.sh has made the current directory; reported paths are shown relative to it.
ROOT=$PWD
readonly ROOT

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: shell-tests-and-isolation.sh <work-dir>" >&2
    exit 2
  fi
  local work=$1
  hook=$work/bash-env-hook
  callers_path=$work/callers-path
  log=$work/inherited.log
  tests=$work/tests.list
  failed=0
  # The hook is written from a quoted heredoc, because the trap text holds the `$0` that bash expands at run time. With
  # extdebug a non-zero status of a DEBUG trap would skip the command, so the trap ends with `:`.
  cat >"$hook" <<'HOOK'
trap 'trap - DEBUG; case ${0##*/} in test-*) ;; *.sh) { printf "environment %s %s\n" "${LINT_HOOK_TEST-}" "$0" >>"${LINT_HOOK_LOG-/dev/null}"; } 2>/dev/null ;; esac; :' DEBUG
HOOK
  # The program is no `env bash` script, because that env would be this one again, and dash starts several times faster
  # than the bash that is sh on macOS. The last PATH before the script is the one that env sets. Without one,
  # `env -i` counts as a start with the PATH of the caller.
  real_env=$(type -P env) || exit 1
  shell=$(type -P dash) || shell=/bin/sh
  mkdir "$callers_path" || exit 1
  {
    printf '#!%s\ncallers_path=%q\nreal_env=%q\n' "$shell" "$callers_path" "$real_env"
    cat <<'ENV'
path=
[ "${1-}" != -i ] || path=$callers_path
for argument in "$@"; do
  case $argument in
  PATH=*) path=${argument#PATH=} ;;
  *=*) ;;
  */test-*.sh | test-*.sh) break ;;
  *.sh)
    case :$path: in
    *":$callers_path:"*) echo "PATH ${LINT_HOOK_TEST-} $argument" >>"${LINT_HOOK_LOG:-/dev/null}" ;;
    esac
    break
    ;;
  esac
done
exec "$real_env" "$@"
ENV
  } >"$callers_path/env" || exit 1
  chmod +x "$callers_path/env" || exit 1
  : >"$log" || exit 1
  mkdir "$work/runner-temp" || exit 1
  for name in output step-summary env path state; do
    : >"$work/github-$name" || exit 1
  done
  git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' >"$tests" || exit 1
  # The list comes in on descriptor 3 and a test reads an empty standard input, so no test can consume the list.
  while IFS= read -r -d '' -u 3 test; do
    env GITHUB_ACTIONS=true CI=true GITHUB_REPOSITORY=decoy/inherited \
      GITHUB_SHA=fedcba9876543210fedcba9876543210fedcba98 GITHUB_BASE_REF=decoy-base GITHUB_HEAD_REF=decoy-head \
      GITHUB_EVENT_NAME=decoy-event GITHUB_OUTPUT="$work/github-output" GITHUB_STEP_SUMMARY="$work/github-step-summary" \
      GITHUB_ENV="$work/github-env" GITHUB_PATH="$work/github-path" GITHUB_STATE="$work/github-state" \
      RUNNER_TEMP="$work/runner-temp" JAVA_HOME="$work/no-java" \
      PATH="$callers_path:$PATH" \
      BASH_ENV="$hook" LINT_HOOK_LOG="$log" LINT_HOOK_TEST="$test" bash "$test" </dev/null || failed=1
  done 3<"$tests"
  if [[ -s $log ]]; then
    failed=1
    echo "shell-tests-and-isolation: a shell test handed its environment or its PATH to a script of the repository."
    echo "A test starts every script it runs with env -i and an explicit allowlist (.claude/CLAUDE.md, Build Rules):"
    while read -r what test script; do
      printf 'inherited %s: %s started %s\n' "$what" "$test" "${script#"$ROOT"/}"
    done <"$log" | sort -u
  fi
  return "$failed"
}

main "$@" || exit
