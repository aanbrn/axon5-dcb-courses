#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the cooldown step. Every case writes its own mise.toml and renovate.json5 into the fixture repository.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

D=$TMP/cooldown
make_env "$D"

# run_cooldown <mise value> <top-level value> <npm value>: runs the step with these three values. The rest of the
# fixture has the forms of the real renovate.json5 that are no cooldown.
run_cooldown() {
  printf '[settings]\nminimum_release_age = "%s"\n' "$1" >"$D/repo/mise.toml"
  cat >"$D/repo/renovate.json5" <<JSON5
{
  // The preset lowers npm packages to minimumReleaseAge: "3 days".
  minimumReleaseAge: "$2",
  packageRules: [
    { matchDatasources: ["npm"], minimumReleaseAge: "$3" },
    { matchManagers: ["mise"], minimumReleaseAge: null },
    { matchDatasources: ["docker"], statusCheckWhen: { minimumReleaseAge: "never" } },
  ],
}
JSON5
  run_lint "$D" cooldown
}

run_cooldown 7d "7 days" "7 days"
assert_code "cooldown: one number in both files" 0

run_cooldown 3d "7 days" "7 days"
assert_code "cooldown: another number in mise.toml" 1
assert_out "cooldown: another number in mise.toml" \
  '^cooldown: "3 days" in mise\.toml and "7 days" in renovate\.json5 must be the same number of days'

run_cooldown 7d "3 days" "7 days"
assert_code "cooldown: another number at the top level of renovate.json5" 1

run_cooldown 7d "7 days" "3 days"
assert_code "cooldown: another number in one package rule" 1
assert_out "cooldown: another number in one package rule" \
  '"7 days" in mise\.toml and "3 days, 7 days" in renovate\.json5'

# The other number stands between two right ones, so a check that reads only the first or the last of a line misses it.
run_cooldown 7d "7 days" \
  '7 days", major: { minimumReleaseAge: "3 days" }, minor: { minimumReleaseAge: "7 days" }, note: "'
assert_code "cooldown: another number among the right ones on a line" 1
assert_out "cooldown: another number among the right ones on a line" '"3 days, 7 days" in renovate\.json5'

run_cooldown "" "" ""
assert_code "cooldown: no number of days in either file" 1

for file in mise.toml renovate.json5; do
  run_cooldown 7d "7 days" "7 days"
  rm "$D/repo/$file"
  run_lint "$D" cooldown
  assert_code "cooldown: no $file" 1
  assert_out "cooldown: no $file" "$file: No such file"
done

finish
