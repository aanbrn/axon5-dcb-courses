# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The bounded poll of one GitHub API endpoint that a CI wait script sources, written once (ADR-0029). Source this file
# after `set -euo pipefail`, by the absolute path of the sourcing script's own directory and never by a bare name,
# which bash would look up on PATH. It sets no shell options.
#
# A caller may call poll_configure, poll_until and poll_report, may read POLL_NAME, POLL_ATTEMPTS, POLL_STATE,
# POLL_WORK and the patterns POLL_REPO_PATTERN, POLL_SHA_PATTERN, POLL_POSITIVE_PATTERN and POLL_NUMBER_PATTERN, and
# sets POLL_STATE in its decide function. Every global and function of this file starts with POLL_ or poll_.
#
# Input. poll_configure checks GITHUB_REPOSITORY (owner/name), the commit ids, GH_TOKEN (read by `gh`, never printed)
# and the two bounds before any `gh` call, because the values reach the API path or the loop bounds. A bad value ends
# the script with exit 2 and a message that names the variable and never its value.
#
# An attempt. poll_until calls `gh api` once per attempt and gives the answer to the decide function of the caller. A
# failing `gh` call is one failed attempt, because the API can fail transiently. gh's standard error goes to a
# temporary file, which is reduced to the three digits that follow the text "(HTTP ", so no text of the API or of gh
# reaches the log, and none can inject a workflow command. Every unfinished attempt prints
# "<name>: attempt <n> of <attempts>: <state>", and every unfinished attempt but the last is followed by a wait of the
# poll seconds.
#
# The decide function. It receives the path of the answer, may keep scratch files in POLL_WORK and never prints text of
# the answer. It prints its own success or warning line and returns 0 to end the wait, or sets POLL_STATE and returns 1
# to keep waiting. It is called in a condition, where errexit is off, so it checks every status itself.
#
# Temporary files. Every temporary file of a run lies in POLL_WORK, a private directory under TMPDIR, which an EXIT
# trap removes.
#
# Report. poll_report prints a final line and, only when GITHUB_ACTIONS is `true`, the same text as an annotation.

# Byte-wise comparison: look-alike Unicode characters never match an ASCII pattern.
export LC_ALL=C

readonly POLL_REPO_PATTERN='^[A-Za-z0-9-]+/[A-Za-z0-9._-]+$'
readonly POLL_SHA_PATTERN='^[0-9a-f]{40}$'
readonly POLL_POSITIVE_PATTERN='^[1-9][0-9]*$'
readonly POLL_NUMBER_PATTERN='^[0-9]+$'

POLL_NAME=''
POLL_ATTEMPTS=''
POLL_SECONDS=''
POLL_WORK=''
POLL_STATE=''

# poll_die_input <message>: reports a bad input and ends the script.
poll_die_input() {
  echo "$POLL_NAME: $*" >&2
  exit 2
}

# poll_configure <name> <attempts-variable>=<default> <poll-seconds-variable>=<default> <commit-variable>...: names the
# caller, reads the two bounds (an unset or empty variable takes its default) and checks every input, in this order:
# GITHUB_REPOSITORY, each commit variable, GH_TOKEN, the attempts and the poll seconds.
poll_configure() {
  POLL_NAME=$1
  local attempts_variable=${2%%=*} attempts_default=${2#*=}
  local seconds_variable=${3%%=*} seconds_default=${3#*=}
  shift 3
  POLL_ATTEMPTS=${!attempts_variable:-$attempts_default}
  POLL_SECONDS=${!seconds_variable:-$seconds_default}

  [[ ${GITHUB_REPOSITORY:-} =~ $POLL_REPO_PATTERN ]] || poll_die_input "GITHUB_REPOSITORY must be owner/name"
  local repo_name=${GITHUB_REPOSITORY#*/}
  [[ $repo_name != . && $repo_name != .. ]] || poll_die_input "GITHUB_REPOSITORY must be owner/name"
  local variable
  for variable in "$@"; do
    [[ ${!variable:-} =~ $POLL_SHA_PATTERN ]] ||
      poll_die_input "$variable must be a full lowercase 40-character commit id"
  done
  [[ -n ${GH_TOKEN:-} ]] || poll_die_input "GH_TOKEN must be set"
  [[ $POLL_ATTEMPTS =~ $POLL_POSITIVE_PATTERN ]] ||
    poll_die_input "$attempts_variable must be a positive integer"
  [[ $POLL_SECONDS =~ $POLL_NUMBER_PATTERN ]] ||
    poll_die_input "$seconds_variable must be a non-negative integer"
}

# poll_http_status <file>: the three digits that follow the text "(HTTP " in the file, or nothing.
poll_http_status() {
  awk 'match($0, /\(HTTP [0-9][0-9][0-9]\)/) { print substr($0, RSTART + 6, 3); exit }' "$1"
}

# poll_cleanup: removes the temporary directory of the run.
poll_cleanup() {
  [[ -z $POLL_WORK ]] || rm -rf -- "$POLL_WORK"
}

# poll_until <decide-function> <gh-api-argument>...: polls `gh api` with the arguments until the decide function ends
# the wait. Returns 0 then, and 1 when the attempts run out, with the last state in POLL_STATE.
poll_until() {
  local decide=$1
  shift
  trap poll_cleanup EXIT
  # The template names TMPDIR, which a mktemp without a template ignores on macOS.
  POLL_WORK=$(mktemp -d "${TMPDIR:-/tmp}/github-api-poll.XXXXXX") || exit 1
  POLL_STATE='no answer yet'

  local attempt gh_status http
  for ((attempt = 1; attempt <= POLL_ATTEMPTS; attempt++)); do
    gh_status=0
    gh api "$@" >"$POLL_WORK/answer" 2>"$POLL_WORK/stderr" || gh_status=$?
    if [[ $gh_status -ne 0 ]]; then
      http=$(poll_http_status "$POLL_WORK/stderr") || http=''
      POLL_STATE="gh exited with status ${gh_status}${http:+ (HTTP ${http})}"
    elif "$decide" "$POLL_WORK/answer"; then
      return 0
    fi
    echo "$POLL_NAME: attempt $attempt of $POLL_ATTEMPTS: $POLL_STATE"
    if ((attempt < POLL_ATTEMPTS)); then
      sleep "$POLL_SECONDS" || exit 1
    fi
  done
  return 1
}

# poll_report <level> <title> <message>: prints the message and, when run as a step, also as a workflow command.
poll_report() {
  echo "$3"
  if [[ ${GITHUB_ACTIONS:-} == true ]]; then
    echo "::$1 title=$2::$3"
  fi
}
