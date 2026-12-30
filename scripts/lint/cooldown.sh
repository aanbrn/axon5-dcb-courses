#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The cooldown step: mise and Renovate hold a release back for the same number of days, the one that ADR-0046 decides.
# Each tool reads the number from its own file, so the check compares the `minimum_release_age` of mise.toml with every
# `minimumReleaseAge` of renovate.json5 that starts with a digit. Neither `null`, which leaves lock file maintenance to
# mise, nor the word that `statusCheckWhen` takes is a number of days.
#
# Usage: cooldown.sh, in the root of the tree to check. It needs no temporary file, so it ignores the work directory
# that lint.sh passes to every check.
# Exit codes: 0 the numbers agree, any other code when they differ or a file cannot be read.
set -euo pipefail

in_mise=$(sed -nE 's/^minimum_release_age = "([0-9]+)d"$/\1 days/p' mise.toml)
in_renovate=$(
  awk '!/^ *\/\// {
    while (match($0, /minimumReleaseAge: "[0-9][^"]*"/)) {
      split(substr($0, RSTART, RLENGTH), parts, "\"")
      print parts[2]
      $0 = substr($0, RSTART + RLENGTH)
    }
  }' <renovate.json5 | sort -u
)
if [[ -z $in_mise || $in_renovate != "$in_mise" ]]; then
  echo "cooldown: \"$in_mise\" in mise.toml and \"${in_renovate//$'\n'/, }\" in renovate.json5 must be the same" \
    "number of days, the one that ADR-0046 decides"
  exit 1
fi
