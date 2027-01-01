#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Runs the checks of the CI Lint job over every tracked file (ADR-0036), or with `--staged` two of them over the staged
# files. The Lint job runs it with `--ci`; developers run `mise x -- scripts/lint.sh` before a push. Every step runs
# even when an earlier one failed, and the run ends with one summary. Nothing is installed or changed: the script calls
# the tools by their bare names, as `scripts/format-staged.sh` does, and never calls mise.
#
# Usage: lint.sh [--ci] [--staged] [--list] [--print-tools] [--help] [--skip step]... [step...]
#   --ci           the Lint job's mode: no step is ever skipped by a fallback, and a missing GitHub token fails the
#                  zizmor step
#   --staged       check the staged files instead of every tracked file, with their content in the working tree; only the
#                  steps typos and vale take it
#   --skip step    run every step except this one (repeatable; not combined with step arguments). The second workflow
#                  step of the Lint job uses it to leave zizmor out (ADR-0036). The excluded step is named in the
#                  output and in the summary, also under --ci.
#   --list         print the step ids, one per line, in the order they run
#   --print-tools  print the mise tool ids; the Lint job installs exactly these tools
#   --help         print this text
#   step...        run only these steps (default: all of them); steps run in the order that `--list` prints
# The renovate step runs renovate-config-validator and then scripts/lint/renovate-notes.sh, and fails when either fails.
# The shellcheck step runs shellcheck and, when it passes, scripts/lint/locale-assignments.sh.
# Every other repository check is a script under scripts/lint/ named after its step. The header of each of these scripts
# says what it checks.
# Local fallbacks: on a developer machine three steps fall back instead of failing, and the summary names each one.
# zizmor runs offline without a GitHub token, compose is skipped without docker, and eol is skipped while tracked files
# differ from HEAD. `--ci` never falls back.
# The token: zizmor alone receives a GitHub token, locally and in CI. ADR-0036 decides how no other tool gets one.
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
readonly STEP_IDS=(actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-tracking skill-mapping
  claude-md claude-md-citations settings-schema link-cycles link-anchors eol renovate cooldown compose
  shell-tests-and-isolation)
# The mise tool ids of the tools the Lint job installs, read by its step "Read the lint tools" through `--print-tools`.
readonly MISE_TOOLS=(aqua:rhysd/actionlint zizmor shellcheck editorconfig-checker python uv pipx:reuse npm:renovate typos vale
  aqua:BurntSushi/ripgrep jq)

CI_MODE=false
STAGED=false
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
  sed -n -f "$SCRIPT_DIR/lib/usage.sed" "${BASH_SOURCE[0]}"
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

# with_work_dir <name> <command> [argument]...: runs the command in a subshell with a new temporary directory as its
# last argument. The subshell owns the directory, so it is removed on exit and on an interrupt (Ctrl-C, a runner
# cancellation). This is the one place of the script that makes a temporary path.
with_work_dir() {
  local name=$1
  shift
  (
    # The template names TMPDIR, which a mktemp without a template ignores on macOS.
    work=$(mktemp -d "${TMPDIR:-/tmp}/$name.XXXXXX") || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    "$@" "$work"
  )
}

# run_check <name>: runs scripts/lint/<name>.sh with a work directory. The bash that runs this script runs the check
# from the directory of this script, never from LINT_ROOT, so neither a linted tree nor a fixture repository can supply
# a check, and a copy that lost its executable bit still runs.
run_check() {
  with_work_dir "$1" "$BASH" "$SCRIPT_DIR/lint/$1.sh"
}

# binary_of <step>: the mise-provided binaries a step calls, or nothing when it needs none.
binary_of() {
  case $1 in
  actionlint) echo actionlint ;;
  zizmor) echo zizmor ;;
  shellcheck) echo shellcheck ;;
  editorconfig) echo editorconfig-checker ;;
  reuse) echo reuse ;;
  typos) echo typos ;;
  vale) echo vale ;;
  latin-script) echo rg jq ;;
  skill-mapping) echo jq ;;
  claude-md) echo node jq ;;
  link-anchors) echo jq ;;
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

# Every tool step below that existed on 2026-12-10 holds the command that the Lint job ran as a separate workflow step
# then, adapted only where the script needs it (the local fallbacks, the token handling and the cleanup of the eol step).
# A repository check is a script under scripts/lint/. The renovate and shellcheck steps run one after their tool, and
# every other such step only runs its check. A function that an `if` condition calls runs without errexit, so each
# multi-command step chains with && or returns its status explicitly.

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
  git ls-files -z '*.sh' | xargs -0 -r shellcheck && run_check locale-assignments
}

step_editorconfig() {
  editorconfig-checker
}

step_reuse() {
  reuse lint
}

# files_to_check [pathspec]...: the tracked files, or with --staged the staged ones without the deleted, that match a
# pathspec (without one, all of them), separated by NUL.
files_to_check() {
  if $STAGED; then
    git diff --cached --name-only --diff-filter=d -z -- "$@"
  else
    git ls-files -z -- "$@"
  fi
}

# typos reads only _typos.toml and applies its exclusions to the files git lists. Vale reads only .vale.ini, whose
# section header selects the human-facing documents among the Markdown files; the Google style is vendored, so nothing
# is downloaded at lint time (ADR-0019). --no-skip fails the step when a rule or a setting cannot run. Without it Vale
# may only warn, so the step could pass without having checked.
step_typos() {
  files_to_check | xargs -0 -r typos --isolated --config _typos.toml --force-exclude
}

step_vale() {
  files_to_check '*.md' | xargs -0 -r vale --no-global --no-skip --config .vale.ini
}

step_latin_script() {
  run_check latin-script
}

step_claude_tracking() {
  run_check claude-tracking
}

step_skill_mapping() {
  run_check skill-mapping
}

step_claude_md() {
  run_check claude-md
}

step_claude_md_citations() {
  run_check claude-md-citations
}

step_settings_schema() {
  run_check settings-schema
}

step_link_cycles() {
  run_check link-cycles
}

step_link_anchors() {
  run_check link-anchors
}

# eol_renormalise <work directory>: renormalises a copy of the index, never the real one, and fails when that would
# change anything. It runs in the subshell of with_work_dir, so GIT_INDEX_FILE leaks nowhere.
eol_renormalise() {
  local temp_index=$1/index
  cp "$(git rev-parse --git-path index)" "$temp_index" || return 1
  export GIT_INDEX_FILE=$temp_index
  git add --renormalize . && git diff --cached --exit-code --stat
}

step_eol() {
  if ! $CI_MODE && ! git diff --quiet HEAD --; then
    notice "eol: tracked files differ from HEAD, and the check re-adds the working tree; commit first, then run it"
    STEP_STATE=skipped
    STEP_REASON="tracked files differ from HEAD; commit first"
    return 0
  fi
  with_work_dir eol eol_renormalise
}

# renovate_validate <work directory>: validates renovate.json5 as a repository config, so an option of a global config
# is an error. The validator also loads the global config of the machine, which can turn its verdict either way:
# config.js in the current directory or the file in RENOVATE_CONFIG_FILE, and the RENOVATE_* variables or those with the
# prefix in ENV_PREFIX. With CODESPACES=true it asks for a repository name and can end without a verdict, and a log level
# or a log file of another program in LOG_* can stop it or hide the option it complains about. So it gets an empty config
# file and none of these variables. The others stay, because the mise shim that starts it in CI reads them. The subshell
# of with_work_dir keeps the change from the later steps.
renovate_validate() {
  printf '{}\n' >"$1/global.json" || return 1
  unset ENV_PREFIX CODESPACES LOG_LEVEL LOG_FILE LOG_FILE_LEVEL "${!RENOVATE_@}"
  RENOVATE_CONFIG_FILE=$1/global.json renovate-config-validator --strict --no-global renovate.json5
}

# Both checks run on every call, and each exit status is kept, because run_step calls the step with errexit off and a
# later success must not hide an earlier failure.
step_renovate() {
  local validator_status=0 notes_status=0
  with_work_dir renovate renovate_validate || validator_status=$?
  run_check renovate-notes || notes_status=$?
  if [[ $validator_status -ne 0 || $notes_status -ne 0 ]]; then return 1; fi
  return 0
}

step_cooldown() {
  run_check cooldown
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

step_shell_tests_and_isolation() {
  run_check shell-tests-and-isolation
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
  local id bins bin missing=()
  for id in "${SELECTED[@]}"; do
    bins=$(binary_of "$id")
    for bin in $bins; do
      if ! command -v "$bin" >/dev/null 2>&1; then missing+=("$bin"); fi
    done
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
    --staged) STAGED=true ;;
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
  if $STAGED; then
    for id in "${SELECTED[@]}"; do
      if [[ $id != typos && $id != vale ]]; then die_usage "--staged takes only the steps typos and vale, not $id"; fi
    done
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
