---
created: 2026-12-15T06:44:00.000Z
title: Remove the shellcheck disable comments from the repository scripts
area: tooling
severity: minor
files:
  - scripts/doctor.sh
  - scripts/test-doctor.sh
  - scripts/test-lint.sh
---

## Problem

The repository bans suppressions, and on 2026-12-14 the author decided that only a fix of a shellcheck finding without a
suppression is a convention. Seven `shellcheck disable` directives still remain in the repository scripts (the line
numbers of 2026-12-15, `git grep -n "shellcheck disable" -- ':!.planning'`):

- `scripts/doctor.sh` lines 157, 631, 830 and 873: SC2016 on a jq program that holds `$` on purpose.
- `scripts/test-doctor.sh` line 254: SC2086 on `EXTRA_ENV`, a word list of `NAME=value` pairs. Line 1114: SC2016 on text
  of a settings file that must never be expanded.
- `scripts/test-lint.sh` line 239: SC2086 on `EXTRA_ENV`, the same word list.

The three directives in `gradlew` are out of scope, because the Gradle wrapper task rewrites that script on every
wrapper upgrade.

## Solution

Fix each finding in the code, then run shellcheck and the shell tests of the script again. For SC2016 in a jq program,
pass the program so that no shell expansion is implied, or write it in double quotes with the dollar sign escaped. For
SC2086 on a word list of `NAME=value` pairs, use an array, and remember that bash 3.2 cannot expand an empty array under
`set -u`. Consider with the author a lint check that rejects a new `shellcheck disable` directive outside `gradlew`.
