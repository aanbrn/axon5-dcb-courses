#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Runs the checks of the CI Lint job over every tracked file (ADR-0001, amendment of 2026-12-10). The Lint job runs it
# with `--ci`; developers run `mise x -- scripts/lint.sh` before a push, so the two cannot drift apart. Every step runs
# even when an earlier one failed, and the run ends with one summary. Nothing is installed or changed: the script calls
# the tools by their bare names, as `scripts/format-staged.sh` does, and never calls mise.
#
# Usage: lint.sh [--ci] [--list] [--print-tools] [--help] [--skip step]... [step...]
#   --ci           the Lint job's mode: no step is ever skipped by a fallback, and a missing GitHub token fails the
#                  zizmor step
#   --skip step    run every step except this one (repeatable; not combined with step arguments). The Lint job runs
#                  zizmor in a workflow step of its own, with the job token, and everything else with --skip zizmor, so
#                  no other check has the token. The excluded step is named in the output and in the summary, also
#                  under --ci.
#   --list         print the step ids, one per line, in the order they run
#   --print-tools  print the mise tool ids the Lint job installs (a test keeps them equal to its `install_args`)
#   --help         print this text
#   step...        run only these steps, always in the order below (default: all of them)
# Steps, in CI order: actionlint zizmor shellcheck editorconfig reuse typos vale eol renovate compose shell-tests.
# Local fallbacks (never under --ci; each one is named in the summary, and a run with one is marked partial or skipped):
#   - zizmor runs with --offline when no GitHub token is found in GH_TOKEN, GITHUB_TOKEN or `gh auth token`; the online
#     audits (impostor commits, ref confusion) are skipped.
#   - compose is skipped when docker or its compose plugin is missing.
#   - eol is skipped while tracked files differ from HEAD, because the check re-adds the working tree: commit first.
# The token: it is read only when the zizmor step is selected, and GH_TOKEN and GITHUB_TOKEN are unset on every run, so
# no tool inherits them; the zizmor step alone passes the value to zizmor. In CI the token is in the environment of the
# zizmor workflow step only, and the step that runs the other checks has none.
# Output: one result line per step, then the summary. Under GITHUB_ACTIONS every step is a log group, a failed step is an
# error annotation, and a table of the steps goes to GITHUB_STEP_SUMMARY.
# Environment (for the shell tests): LINT_ROOT is the repository root (default: the parent of this script's directory).
# Exit codes: 0 no step failed (a skipped or partial step is not a failure), 1 a step or a tool check failed, 2 usage
# error.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
readonly SCRIPT_DIR
ROOT=${LINT_ROOT:-$(cd "$SCRIPT_DIR/.." && pwd)}
readonly ROOT

# The steps in CI order, and the binaries each one needs from mise. The docker and gh binaries are optional and handled
# in their steps.
readonly STEP_IDS=(actionlint zizmor shellcheck editorconfig reuse typos vale eol renovate compose shell-tests)
# The mise tool ids of the Lint job's `install_args`, in its order (scripts/test-lint.sh compares them).
readonly MISE_TOOLS=(aqua:rhysd/actionlint zizmor shellcheck editorconfig-checker python uv pipx:reuse npm:renovate typos vale)

CI_MODE=false
SELECTED=()
EXCLUDED=()
TOKEN=''
# Set by a step function that did not run in full: the state is skipped or partial, the reason goes to the summary.
STEP_STATE=''
STEP_REASON=''
COUNT_PASSED=0
COUNT_FAILED=0
COUNT_SKIPPED=0
COUNT_PARTIAL=0
FAILED_STEPS=()
NOTES=()

usage() {
  sed -n '2,/^set -euo/p' "${BASH_SOURCE[0]}" | sed -e '$d' -e '1d' -e 's/^# \{0,1\}//'
}

die_usage() {
  echo "lint.sh: $1" >&2
  echo "Run lint.sh --help for the usage." >&2
  exit 2
}

# notice <text>: a line the reader should not miss, outside the tools' own output.
notice() {
  printf 'notice: %s\n' "$1"
}

# binary_of <step>: the mise-provided binary a step calls, or nothing when it needs none.
binary_of() {
  case $1 in
  actionlint) echo actionlint ;;
  zizmor) echo zizmor ;;
  shellcheck) echo shellcheck ;;
  editorconfig) echo editorconfig-checker ;;
  reuse) echo reuse ;;
  typos) echo typos ;;
  vale) echo vale ;;
  renovate) echo renovate-config-validator ;;
  *) echo '' ;;
  esac
}

is_step() {
  local id
  for id in "${STEP_IDS[@]}"; do
    if [[ $id == "$1" ]]; then return 0; fi
  done
  return 1
}

is_excluded() {
  local id
  for id in "${EXCLUDED[@]}"; do
    if [[ $id == "$1" ]]; then return 0; fi
  done
  return 1
}

is_selected() {
  local id
  for id in "${SELECTED[@]}"; do
    if [[ $id == "$1" ]]; then return 0; fi
  done
  return 1
}

# Every step below holds the command that the Lint job ran as a separate workflow step before 2026-12-10, adapted only
# where the script needs it (the local fallbacks, the token handling and the cleanup of the eol step). A function that
# an `if` condition calls runs without errexit, so each multi-command step chains with && or returns its status
# explicitly.

step_actionlint() {
  actionlint
}

step_zizmor() {
  if [[ -n $TOKEN ]]; then
    # The token is for zizmor's online audits; main unset it from the environment, so no other tool has it.
    GH_TOKEN=$TOKEN zizmor --no-progress .github/workflows .github/actions
    return
  fi
  if $CI_MODE; then
    echo "zizmor needs a GitHub token under --ci: the Lint job passes GH_TOKEN."
    return 1
  fi
  notice "no GitHub token (GH_TOKEN, GITHUB_TOKEN or gh auth token): zizmor runs offline and skips its online audits"
  STEP_STATE=partial
  STEP_REASON="online audits skipped, no GitHub token; set GH_TOKEN or run gh auth login for the full audit"
  zizmor --offline --no-progress .github/workflows .github/actions
}

step_shellcheck() {
  git ls-files -z '*.sh' | xargs -0 -r shellcheck
}

step_editorconfig() {
  editorconfig-checker
}

step_reuse() {
  reuse lint
}

# typos reads only _typos.toml and applies its exclusions to the files git lists. Vale reads only .vale.ini, whose
# section header selects the human-facing documents among the Markdown files; the Google style is vendored, so nothing
# is downloaded at lint time (ADR-0019).
step_typos() {
  git ls-files -z | xargs -0 -r typos --isolated --config _typos.toml --force-exclude
}

step_vale() {
  git ls-files -z -- '*.md' | xargs -0 -r vale --no-global --config .vale.ini
}

# Renormalise a copy of the index, never the real one, and fail when that would change anything.
step_eol() {
  if ! $CI_MODE && ! git diff --quiet HEAD --; then
    notice "eol: tracked files differ from HEAD, and the check re-adds the working tree; commit first, then run it"
    STEP_STATE=skipped
    STEP_REASON="tracked files differ from HEAD; commit first"
    return 0
  fi
  # The subshell owns the temporary index, so an interrupt (Ctrl-C, a runner cancellation) removes it as well.
  (
    temp_index=$(mktemp) || exit 1
    trap 'rm -f "$temp_index"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    cp "$(git rev-parse --git-path index)" "$temp_index" || exit 1
    export GIT_INDEX_FILE=$temp_index
    git add --renormalize . && git diff --cached --exit-code --stat
  )
}

step_renovate() {
  renovate-config-validator --strict renovate.json5
}

# No .env exists on the runner and no secret is involved: compose/versions.env supplies the image references and every
# other variable has a default. Fails on an unresolvable include, a missing variable or a schema error.
step_compose() {
  if ! command -v docker >/dev/null 2>&1 || ! docker compose version >/dev/null 2>&1; then
    if $CI_MODE; then
      echo "docker compose is not available, and --ci never skips a step."
      return 1
    fi
    notice "compose: docker or its compose plugin is missing, so the compose files are not validated"
    STEP_STATE=skipped
    STEP_REASON="docker or its compose plugin is missing"
    return 0
  fi
  docker compose config --quiet
}

# Every tracked shell test runs, so a new scripts/**/test-*.sh joins the job without editing the workflow.
step_shell_tests() {
  git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' | xargs -0 -r -n1 bash
}

# resolve_token: GH_TOKEN, then GITHUB_TOKEN, then `gh auth token`, into TOKEN. Only the zizmor step passes it on.
resolve_token() {
  TOKEN=${GH_TOKEN:-${GITHUB_TOKEN:-}}
  if [[ -z $TOKEN ]] && command -v gh >/dev/null 2>&1; then
    TOKEN=$(gh auth token 2>/dev/null || true)
  fi
}

# preflight: the selected steps need their binaries; fail before any step runs, and say how to get them.
preflight() {
  local id bin missing=()
  for id in "${SELECTED[@]}"; do
    bin=$(binary_of "$id")
    if [[ -n $bin ]] && ! command -v "$bin" >/dev/null 2>&1; then missing+=("$bin"); fi
  done
  if [[ ${#missing[@]} -eq 0 ]]; then return 0; fi
  echo "lint.sh: missing tool(s) for the selected steps: ${missing[*]}" >&2
  echo "  fix: mise install" >&2
  echo "  then run the script through mise, so the pinned tools are on PATH: mise x -- scripts/lint.sh" >&2
  return 1
}

# run_step <id>: runs one step, prints its result line and records it.
run_step() {
  local id=$1 start=$SECONDS status=0 result seconds
  STEP_STATE=''
  STEP_REASON=''
  if [[ ${GITHUB_ACTIONS:-} == true ]]; then echo "::group::$id"; fi
  echo "==> $id"
  "step_${id//-/_}" || status=$?
  seconds=$((SECONDS - start))
  if [[ $status -ne 0 ]]; then
    result=failed
    COUNT_FAILED=$((COUNT_FAILED + 1))
    FAILED_STEPS+=("$id")
  elif [[ $STEP_STATE == skipped ]]; then
    result=skipped
    COUNT_SKIPPED=$((COUNT_SKIPPED + 1))
    NOTES+=("skipped $id: $STEP_REASON")
  elif [[ $STEP_STATE == partial ]]; then
    result=partial
    COUNT_PARTIAL=$((COUNT_PARTIAL + 1))
    NOTES+=("partial $id: $STEP_REASON")
  else
    result=passed
    COUNT_PASSED=$((COUNT_PASSED + 1))
  fi
  case $result in
  passed) printf 'ok    %s (%ss)\n' "$id" "$seconds" ;;
  failed) printf 'fail  %s (%ss)\n' "$id" "$seconds" ;;
  *) printf '%s %s (%ss)\n' "$result" "$id" "$seconds" ;;
  esac
  if [[ ${GITHUB_ACTIONS:-} == true ]]; then
    echo "::endgroup::"
    if [[ $result == failed ]]; then echo "::error title=lint::$id failed"; fi
    if [[ -n ${GITHUB_STEP_SUMMARY:-} ]]; then printf '| %s | %s | %s |\n' "$id" "$result" "$seconds" >>"$GITHUB_STEP_SUMMARY"; fi
  fi
}

summarise() {
  local total=${#SELECTED[@]} noun=steps i
  if [[ $total -eq 1 ]]; then noun=step; fi
  echo
  echo "lint summary: $total $noun, $COUNT_PASSED passed, $COUNT_FAILED failed, $COUNT_SKIPPED skipped, $COUNT_PARTIAL partial"
  for ((i = 0; i < ${#NOTES[@]}; i++)); do
    echo "  ${NOTES[$i]}"
  done
  if [[ ${#EXCLUDED[@]} -gt 0 ]]; then
    echo "  excluded by --skip: ${EXCLUDED[*]}"
  fi
  if [[ $COUNT_FAILED -gt 0 ]]; then
    echo "lint: failed steps: ${FAILED_STEPS[*]}"
  elif [[ $((COUNT_SKIPPED + COUNT_PARTIAL)) -gt 0 ]]; then
    echo "lint: PARTIAL run, not equivalent to the CI Lint job; run it with a token, docker and a clean tree for the full check"
  else
    echo "lint: all selected steps passed"
  fi
}

main() {
  local arg id list=false print_tools=false
  while [[ $# -gt 0 ]]; do
    arg=$1
    shift
    case $arg in
    --ci) CI_MODE=true ;;
    --list) list=true ;;
    --print-tools) print_tools=true ;;
    --skip)
      if [[ $# -eq 0 ]]; then die_usage "--skip needs a step id"; fi
      if ! is_step "$1"; then die_usage "unknown step to skip: $1"; fi
      EXCLUDED+=("$1")
      shift
      ;;
    --help | -h)
      usage
      return 0
      ;;
    -*) die_usage "unknown step or option: $arg" ;;
    *)
      if ! is_step "$arg"; then die_usage "unknown step or option: $arg"; fi
      SELECTED+=("$arg")
      ;;
    esac
  done
  if $list; then
    printf '%s\n' "${STEP_IDS[@]}"
    return 0
  fi
  if $print_tools; then
    echo "${MISE_TOOLS[*]}"
    return 0
  fi

  if [[ ${#EXCLUDED[@]} -gt 0 && ${#SELECTED[@]} -gt 0 ]]; then
    die_usage "--skip runs every step but the named ones and cannot be combined with step arguments"
  fi

  # The steps run in CI order, whatever the order of the arguments.
  if [[ ${#EXCLUDED[@]} -gt 0 ]]; then
    for id in "${STEP_IDS[@]}"; do
      if ! is_excluded "$id"; then SELECTED+=("$id"); fi
    done
    if [[ ${#SELECTED[@]} -eq 0 ]]; then die_usage "--skip excludes every step"; fi
  elif [[ ${#SELECTED[@]} -eq 0 ]]; then
    SELECTED=("${STEP_IDS[@]}")
  else
    local ordered=()
    for id in "${STEP_IDS[@]}"; do
      if is_selected "$id"; then ordered+=("$id"); fi
    done
    SELECTED=("${ordered[@]}")
  fi

  cd "$ROOT"
  preflight || return 1
  # Read the token only for zizmor, then drop it from the environment whatever the selection, so that no tool inherits it.
  if is_selected zizmor; then resolve_token; fi
  unset GH_TOKEN GITHUB_TOKEN
  if [[ ${#EXCLUDED[@]} -gt 0 ]]; then
    notice "excluded by --skip: ${EXCLUDED[*]}; this run does not cover them"
  fi
  if [[ ${GITHUB_ACTIONS:-} == true && -n ${GITHUB_STEP_SUMMARY:-} ]]; then
    printf '| Step | Result | Seconds |\n| --- | --- | --- |\n' >>"$GITHUB_STEP_SUMMARY"
  fi
  for id in "${SELECTED[@]}"; do
    run_step "$id"
  done
  summarise
  if [[ $COUNT_FAILED -gt 0 ]]; then return 1; fi
  return 0
}

main "$@"
