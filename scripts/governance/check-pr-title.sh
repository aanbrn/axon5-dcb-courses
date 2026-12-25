#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Title rule of the pull request governance gate. ADR-0049 decides the form and the allowed types of a pull request
# title, which the squash merge makes the subject of the commit on `main`; TYPES and TITLE_PATTERN below implement it.
# An empty title fails closed.
# The input arrives through an environment variable, never an argument:
#   PR_TITLE  title of the pull request
# The title is matched, never evaluated by the shell and never printed, so no text of it reaches the log (ADR-0040).
set -euo pipefail

# Byte-wise comparison: look-alike Unicode characters never match an ASCII pattern.
export LC_ALL=C

readonly TYPES='feat|fix|docs|chore|refactor|test|ci|build|perf'
readonly TITLE_PATTERN="^($TYPES)(\([a-z0-9-]+\))?!?: [^[:space:]]"

check_title() {
  local title=${PR_TITLE:-}
  if [[ -z $title ]]; then
    echo "governance: PR_TITLE is empty or not set" >&2
    return 1
  fi
  if [[ $title =~ $TITLE_PATTERN ]]; then
    echo "governance: the pull request title starts with an allowed Conventional Commits type"
    return 0
  fi
  {
    echo "governance: the pull request title does not have the form type(scope): description with an allowed type."
    echo "governance: allowed types: ${TYPES//|/, }; the scope is optional (ADR-0049)."
    echo "governance: change the title; its edited event runs this check again, a rerun does not."
  } >&2
  return 1
}

check_title
