---
phase: quick-261229-ass
verified: 2026-12-29T06:25:00Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/codebase/CONVENTIONS.md"
  - ".planning/quick/261229-ass-make-the-shell-tests-pass-under-homebrew/261229-ass-PLAN.md"
  - ".planning/quick/261229-ass-make-the-shell-tests-pass-under-homebrew/261229-ass-SUMMARY.md"
  - ".planning/todos/completed/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md"
  - "config/vale/styles/config/vocabularies/Courses/accept.txt"
  - "docs/tooling.md"
  - "docs/upstream/0038-libintl-setlocale-crash-after-fork.md"
  - "scripts/ci/retry-on-rate-limit.sh"
  - "scripts/governance/test-deny-claude-md-managed-edit.sh"
  - "scripts/lib/claude-md-sections.sh"
  - "scripts/lint.sh"
  - "scripts/lint/locale-assignments.sh"
  - "scripts/lint/renovate-notes.sh"
  - "scripts/lint/skill-mapping.sh"
  - "scripts/lint/test-latin-script.sh"
  - "scripts/lint/test-link-cycles.sh"
  - "scripts/lint/test-locale-assignments.sh"
covered_digest: "v4:sha256:c3a24243aa9f6a86d2802fd30f873b981655acaef6e7c64a47adc94c060fc2a7"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 5/6
  gaps_closed:
    - "A script that brings one of these forms back fails the shellcheck step, which names the file and the line and says what to write instead"
  gaps_remaining: []
  regressions: []
---

# Quick Task 261229-ass Verification Report

**Task goal:** the shell tests pass whichever bash comes first on `PATH`, without a locale variable, with no case
skipped or removed; the cause is recorded as UP-0038; the ten places use `env`; a check in the shellcheck step fails
when a form comes back; the conventions, the generated `.claude/CLAUDE.md` and `docs/tooling.md` say what a script
author needs; the todo of 2026-12-22 is completed.

**Verified:** 2026-12-29 at HEAD `c468f6c6`, base `4939409a`
**Status:** passed
**Re-verification:** Yes, after the fix of the gap found at `5ce02e64`

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | `shell-tests-and-isolation` passes under bash 3.2 and bash 5.3 without a locale variable, no case removed or skipped | VERIFIED | Both whole-step logs of the orchestrator's runs on `c468f6c6` end with `lint: all selected steps passed`: 30 files, 2558 passed, 0 failed under each bash, plus 76 passed, 0 failed of `scripts/test-qodana.sh`; no `FAIL` line and no segmentation fault. |
| 2 | No tracked shell script holds a form that makes bash go back to the default locale | VERIFIED | The new check exits 0 on the repository; the word search of the first pass still holds, because no script outside the check and its test changed. |
| 3 | A form that comes back fails the shellcheck step, which names file and line and says what to write | VERIFIED | Gap closed: the advised `env` forms pass inside a command substitution. See the section below. |
| 4 | UP-0038 says what crashes, the smallest input, the forms, why it is a defect of `libintl`, who reported it, when the check can go; nothing published | VERIFIED | Unchanged but for one sentence on the answer of the bash maintainer; rates and C program were reproduced in the first pass. |
| 5 | A script author reads in the conventions that either bash can be first and that `env` sets the locale of one command | VERIFIED | `CONVENTIONS.md` and the generated line in `.claude/CLAUDE.md`, now with `(UP-0038)`. |
| 6 | The todo of 2026-12-22 is in `.planning/todos/completed` with its outcome | VERIFIED | Unchanged; see W3. |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

### The Closed Gap

- `x=$(env LC_ALL=C sort f)`, `x="$(env LC_ALL=C sort f)"`, `count=$(env LC_ALL=C grep -c a f) || return 1`,
  `if ! x=$(env LC_ALL=C sort f); then`, `local x; x=$(...)`, `local x=$(env -u LC_ALL sort f)` and two such
  substitutions on one line pass now.
- The new test under `/bin/bash` 3.2 and under Homebrew bash 5.3: 6 passed, 0 failed each.
- The same test against the check of `5ce02e64`: 4 passed, 2 failed. The three new allowed lines are reported there and
  `export a=1 LC_ALL=` is missed.

### Attack on the Changed Patterns

- Forms found in the first fixtures: none lost, two gained (`export a=1 LC_ALL=`, `export LANG LC_ALL=`). `export a
  LC_ALL=`, `export -x LANG=` and `export a="$b" LANG=""` are found too.
- Found before and missed now, each behind a value with a parenthesis, which the header names:
  `x="(" LC_ALL=C sort f`, `local x=$(pwd) LC_ALL=C`, `local x=$(pwd) LC_ALL`, `declare -a a=() LC_ALL`. shellcheck
  rejects the two `local x=$(pwd)` lines itself (SC2155), so the step still fails on them.
- New false report: only a string such as `export msg="set LANG= first"`, a kind that the header names.
- macOS awk and mawk (local Debian image, no network) give the same answers on every fixture set.

### Other Checks

| Check | Result |
| ----- | ------ |
| `mise x -- ./gradlew spotlessCheck checkUpstreamRecords checkToolingInventory --console=plain` | BUILD SUCCESSFUL, the three tasks up to date |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 17 of 17 passed on `c468f6c6`, as the orchestrator reports; not repeated here |

The first pass also reproduced the cause (the prefix form in a Homebrew bash subshell failed 20 of 300 runs, the `env`
form, `/bin/bash` and `LANG=C.UTF-8` none), proved the wiring by mutation, and ran the eight touched tests under both
bashes.

## Findings

### Closed

- **B1** the advised replacement was rejected: fixed.
- **W1** unlisted misses: `export a=1 LC_ALL=` is found and tested; the header names the unusual spellings.
- **W2** the conventions copied the rule: the bullet cites UP-0038 on its first line and points to the header of the
  check.
- **I3** the `reported` date: it is the date of the report to gettext, the product of the record. No change needed.

### Open

- **W3 (warning, orchestrator step):** `.planning/STATE.md` line 204 still links the todo in `pending/`. The
  orchestrator updates it in its record commit after this report.
- **I1:** `LANG=C LC_ALL=C`, `declare -p LC_ALL` and `declare -gx LC_ALL=C` are reported and cannot crash.
- **I2:** the name `locale-assignments` states the subject rather than the purpose.
- **I4:** the Savannah link to `setlocale.c` answered 502 in the first pass. Line 1543 at `v1.0` was confirmed in the
  GitHub mirror `autotools-mirror/gettext`.
- **I5:** the sum of 30 files leaves out `scripts/test-qodana.sh`, whose total line starts with `summary:`.
- **I6:** the record names no user name, home path, or language and region setting of the machine. The PLAN holds
  absolute home paths, as many committed GSD plans do.
- **I7:** the `renovate` step prints the known `MODULE_NOT_FOUND` trace of the local RE2 module and passes (seen in the
  first pass).
- **I8:** `x=$(env TMPDIR=$(pwd) LC_ALL=C sort f)` is still reported: an `env` assignment behind an unquoted substitution
  in the same `env` call. Writing `LC_ALL=C` first avoids it. Unusual, and not new.
- **I9:** the new sentence "Other forms can crash" in the conventions reads wider than it is: a plain assignment or
  `LC_CTYPE` before a command does no harm. The header it points to is exact.

## Review Questions of ADR-0029

Asked about each artifact as a whole. For the seven scripts that changed by one word each, the answers rest on their
header and the diff, not on a full review of their code.

| Artifact | 1 one purpose | 2 one owner | 3 links | 4 name | 5 place |
| -------- | ------------- | ----------- | ------- | ------ | ------- |
| `scripts/lint/locale-assignments.sh` | yes | yes | yes | partly (I2) | yes |
| `scripts/lint/test-locale-assignments.sh` | yes | yes | yes | yes | yes |
| `scripts/lint.sh` | yes | yes | yes | yes | yes |
| `docs/upstream/0038-...md` | yes | yes, its Workaround names the forms to describe itself | yes | yes | yes |
| `.planning/codebase/CONVENTIONS.md`, section Shell scripts | yes | yes | yes | yes | yes |
| `.claude/CLAUDE.md` (generated; judged at its source) | - | - | - | - | yes |
| `docs/tooling.md`, section Lint | yes | yes | yes | yes | yes |
| `accept.txt` | yes | yes | yes | yes | yes |
| the completed todo | yes | yes | yes | yes | yes |
| the seven scripts with `env` | yes | none found | yes | yes | yes |

Facts for question 5: the repository's checks are scripts under `scripts/lint/` with their tests beside them;
`renovate-notes.sh` is the precedent of a check that follows a tool inside one step; `step_shellcheck` is its only
caller, so it runs on every local lint run and in the CI Lint job; the test is picked up by
`shell-tests-and-isolation`; no other local or remote-tracking ref held a record 0038 at the first pass.

## Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| CICD-08 | SATISFIED | scripts are linted locally and in the Lint job with the new check |
| UPS-01 | SATISFIED | UP-0038 passes `checkUpstreamRecords` |
| UPS-02 | SATISFIED | the marker in the check and the record point to each other |

## Human Verification Required

None.

## Gaps Summary

No gap remains. The crash is real, the ten edits remove it, both whole-step runs pass with the same counts, and the
guard now accepts the remedy it asks for. Before the pull request, the orchestrator still updates `.planning/STATE.md`.

---

_Verified: 2026-12-29T06:25:00Z_
_Verifier: Claude (gsd-verifier)_
