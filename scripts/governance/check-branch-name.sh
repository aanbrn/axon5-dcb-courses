#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Branch-name rule of the pull request governance gate: a pull request from a branch of this repository must come from
# a GSD phase branch (`gsd/phase-<number>-<slug>`, GH-07) or a bot branch (`renovate/*`, `release-please--*`). A pull
# request from a fork is not subject to the rule, and an empty head ref of a same-repository pull request fails closed.
# All inputs arrive through environment variables, never arguments:
#   PR_HEAD_REF   head branch name
#   PR_HEAD_REPO  full name of the repository the head branch lives in
#   PR_BASE_REPO  full name of the repository the pull request targets
# The values are compared and printed, never evaluated by the shell.
set -euo pipefail

# Byte-wise comparison: look-alike Unicode characters never match an ASCII pattern.
export LC_ALL=C

readonly PHASE_BRANCH_PATTERN='^gsd/phase-[0-9]+(\.[0-9]+)?-[a-z0-9][a-z0-9-]*$'
readonly RENOVATE_BRANCH_PATTERN='^renovate/.+$'
readonly RELEASE_BRANCH_PATTERN='^release-please--.+$'

validate_inputs() {
  if [[ -z ${PR_BASE_REPO:-} ]]; then
    echo "governance: PR_BASE_REPO is not set" >&2
    exit 1
  fi
}

check_branch_name() {
  if [[ ${PR_HEAD_REPO:-} != "$PR_BASE_REPO" ]]; then
    echo "governance: fork pull request, the branch naming rule does not apply"
    return 0
  fi
  local ref=${PR_HEAD_REF:-}
  if [[ -z $ref ]]; then
    echo "governance: the head ref of a same-repository pull request is empty" >&2
    return 1
  fi
  if [[ $ref =~ $PHASE_BRANCH_PATTERN || $ref =~ $RENOVATE_BRANCH_PATTERN ||
    $ref =~ $RELEASE_BRANCH_PATTERN ]]; then
    echo "governance: head branch name '$ref' is allowed"
    return 0
  fi
  {
    echo "governance: head branch name '$ref' is not allowed for a pull request from this repository."
    echo "governance: use gsd/phase-<number>-<slug>, renovate/* or release-please--*."
  } >&2
  return 1
}

main() {
  validate_inputs
  check_branch_name
}

main "$@"
