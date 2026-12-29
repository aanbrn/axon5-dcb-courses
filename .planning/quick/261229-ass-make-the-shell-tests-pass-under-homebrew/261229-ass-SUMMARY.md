---
phase: quick-261229-ass
plan: 01
subsystem: infra
tags: [bash, shell, lint, gettext, libintl, macos, upstream-record]

requires: []
provides:
  - "Shell scripts and their tests that pass under macOS bash 3.2 and Homebrew bash 5.3"
  - "A locale check in the shellcheck step of scripts/lint.sh, with its test"
  - "Upstream record UP-0038 on the libintl crash after fork"
affects: [shell-scripts, lint]

actuals:
  tokens: 7644
  tasks: 3
  commits: 3
plan_head_before: 2f5c03a177e3b3d684c1a76aab021316dd694dac
plan_head_after: 4d13b82014b09e63be3936ec4fa1c7ff42075b5a

tech-stack:
  added: []
  patterns:
    - "Set the locale of one command through env, or export it near the top of the script"

key-files:
  created:
    - scripts/lint/locale-assignments.sh
    - scripts/lint/test-locale-assignments.sh
    - docs/upstream/0038-libintl-setlocale-crash-after-fork.md
  modified:
    - scripts/lint.sh
    - scripts/ci/retry-on-rate-limit.sh
    - scripts/governance/test-deny-claude-md-managed-edit.sh
    - scripts/lib/claude-md-sections.sh
    - scripts/lint/renovate-notes.sh
    - scripts/lint/skill-mapping.sh
    - scripts/lint/test-latin-script.sh
    - scripts/lint/test-link-cycles.sh
    - config/vale/styles/config/vocabularies/Courses/accept.txt
    - .planning/codebase/CONVENTIONS.md
    - .claude/CLAUDE.md
    - docs/tooling.md
    - .planning/todos/completed/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md

key-decisions:
  - "All ten prefix places use env, not only the three that run in a subshell today, so the rule can be read from the text of a script"
  - "The check reports the four crashing forms for LC_ALL and LANG only, and runs in the shellcheck step"
  - "UP-0038 has the status reported through the existing reports; nothing was published"

patterns-established:
  - "A check of the repository's own can follow a tool in its lint step"

requirements-completed: [CICD-08, UPS-01, UPS-02]

coverage:
  - id: D1
    description: "The step shell-tests-and-isolation passes with either bash first on PATH, without a locale variable"
    requirement: "CICD-08"
    verification:
      - kind: integration
        ref: "scripts/lint.sh shell-tests-and-isolation under /bin/bash 3.2.57 and /opt/homebrew/bin/bash 5.3.20"
        status: pass
    human_judgment: false
  - id: D2
    description: "No tracked shell script holds a form that makes bash go back to the default locale"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "scripts/lint.sh shellcheck (scripts/lint/locale-assignments.sh)"
        status: pass
    human_judgment: false
  - id: D3
    description: "A script that brings a form back fails the shellcheck step, which names file and line and what to write"
    requirement: "CICD-08"
    verification:
      - kind: integration
        ref: "scripts/lint/test-locale-assignments.sh#every form is named with its file and line"
        status: pass
    human_judgment: false
  - id: D4
    description: "UP-0038 says what crashes, the smallest input, the forms, the cause in libintl, the earlier reports and when the check can go"
    requirement: "UPS-01"
    verification:
      - kind: other
        ref: "./gradlew checkUpstreamRecords"
        status: pass
    human_judgment: true
    rationale: "The check proves the form of the record and its marker, not that its text is right and clear"
  - id: D5
    description: "The shell conventions and the tooling page say that either bash can be first on PATH and how to set a locale"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "scripts/lint.sh claude-md claude-md-citations link-cycles link-anchors typos vale"
        status: pass
    human_judgment: false
  - id: D6
    description: "The todo of 2026-12-22 lies in .planning/todos/completed with its outcome"
    verification:
      - kind: other
        ref: "grep -q '^status: completed$' on the moved todo, and no file left in pending"
        status: pass
    human_judgment: false

duration: 26min
completed: 2026-12-29
status: complete
---

# Quick Task 261229-ass: Shell Tests under Homebrew Bash Summary

**The shell tests give the same result under macOS bash 3.2 and Homebrew bash 5.3 (30 files, 2558 passed, 0 failed), and
a new check in the `shellcheck` step keeps out the four forms that can crash a subshell of Homebrew bash (UP-0038).**

## Performance

- **Duration:** about 26 min, of which the two whole-step runs took 446 s and 470 s
- **Started:** 2026-12-29T05:22:33Z
- **Completed:** 2026-12-29T05:48:02Z
- **Tasks:** 3 of 3
- **Files:** 16 changed by the three commits (3 new, the todo moved)

## Accomplishments

- Ten places in seven scripts set the locale of one command through `env`.
- `scripts/lint/locale-assignments.sh` finds a crashing form in every tracked `*.sh` file; its test runs it through
  `scripts/lint.sh shellcheck`.
- UP-0038 records the `libintl` defect with its reproduction, earlier reports and removal criteria.
- The conventions no longer claim that bash 3.2 is first on the local `PATH`.

## Task Commits

1. **Task 1: find the crashing forms and write the ten places with env** - `4e36018b` (fix)
2. **Task 2: conventions, CLAUDE.md and tooling page** - `1e9f3be5` (docs)
3. **Task 3: prove the whole step and close the todo** - `4d13b820` (docs)

Task 1 is one commit although it is marked `tdd="true"`: the plan puts the check, its test, the edits and the record
into one commit.

## Red Run of the Check

The new check on the unchanged scripts, before the ten edits, exit 1 (continued lines are shown joined, as the check
prints them):

```text
scripts/ci/retry-on-rate-limit.sh:69: if ! LC_ALL=C grep -aqF -- "$RATE_LIMIT_MESSAGE" "$log"; then
scripts/governance/test-deny-claude-md-managed-edit.sh:100:   find "$FX" -type f -exec cksum {} + | LC_ALL=C sort -k3
scripts/lib/claude-md-sections.sh:147:   LC_ALL=C awk -v dir="$2" -v location="$3" -v outside="${4-}" -v opening="$opening" -v name_class="$class"      -v start="$start" -v end="$end" "$program" "$1" || rc=$?
scripts/lint/renovate-notes.sh:150:   if ! LC_ALL=C awk -v label=renovate.json5 -v findings="$work/findings" -v stats="$work/stats"      -f "$work/notes.awk" renovate.json5; then
scripts/lint/skill-mapping.sh:93:   LC_ALL=C sort -u -o "$work/skills" "$work/skills" || return 1
scripts/lint/skill-mapping.sh:99:     LC_ALL=C tr '\000-\010\013-\037\177' '?' <"$work/jq.err" | sed 's/^/  /'
scripts/lint/skill-mapping.sh:107:     }' "$work/mapped" | LC_ALL=C sort -u >"$work/mapped-names" || return 1
scripts/lint/test-latin-script.sh:31: assert_eq "latin-script: the output is ASCII only" "$(LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"
scripts/lint/test-latin-script.sh:138: assert_eq "latin-script: the output is ASCII only" "$(LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"
scripts/lint/test-link-cycles.sh:32: assert_eq "link-cycles: the report holds only printable ASCII"    "$(LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"
locale-assignments: write env LC_ALL=C <command>, or export the variable near the top of the script (UP-0038)
```

After the edits the check exits 0 with no output.

## Counts of Both Runs

| First bash on `PATH` | Test files | Passed | Failed | Exit |
| -------------------- | ---------- | ------ | ------ | ---- |
| `/bin/bash` 3.2.57   | 30         | 2558   | 0      | 0    |
| Homebrew bash 5.3.20 | 30         | 2558   | 0      | 0    |

Neither log holds a segmentation fault. The new test adds 1 file and 6 cases to the 29 files and 2552 cases of the
plan's baseline.

## Verification

Each command ran from the repository root of the worktree.

1. Task 1, on `4e36018b` (before the commit on the same content, and again after it as the tracer gate): exit 0,
   `BUILD SUCCESSFUL`, 5 lint steps passed.

   ```bash
   bash -c 'set -eu; for first in /bin /opt/homebrew/bin; do for test in scripts/lint/test-locale-assignments.sh scripts/lint/test-latin-script.sh scripts/lint/test-link-cycles.sh scripts/lint/test-skill-mapping.sh scripts/lint/test-renovate-notes.sh scripts/lint/test-claude-md.sh scripts/ci/test-retry-on-rate-limit.sh scripts/governance/test-deny-claude-md-managed-edit.sh; do env -u LANG -u LC_ALL -u LC_CTYPE PATH="$first:$PATH" mise x -- "$first/bash" "$test" >/dev/null || { echo "FAILED under $first/bash: $test"; exit 1; }; done; done; mise x -- scripts/lint.sh shellcheck typos vale editorconfig reuse; mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain'
   ```

2. Task 2, on the content of `1e9f3be5`: exit 0, 7 lint steps passed, `BUILD SUCCESSFUL`.

   ```bash
   bash -c 'set -eu; test "$(grep -cF "Write for macOS bash 3.2 and for bash 5" .claude/CLAUDE.md)" -eq 1; test "$(grep -cF "Set the locale of one command through" .claude/CLAUDE.md)" -eq 1; mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles link-anchors typos vale editorconfig; mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain'
   ```

3. Task 3, whole step, on `1e9f3be5`: exit 0, counts above.

   ```bash
   bash -c 'set -u; logs=$(mktemp -d); result=0; run() { log=$logs/bash$2log; env -u LANG -u LC_ALL -u LC_CTYPE PATH="$1:$PATH" mise x -- bash -c "bash --version | head -1; exec bash scripts/lint.sh shell-tests-and-isolation" >"$log" 2>&1; rc=$?; head -1 "$log" | grep -F "version $2" || { echo "the run of $1 did not use bash $2x"; result=1; }; counts=$(awk "/^[0-9]+ passed, [0-9]+ failed/ { files++; passed += \$1; failed += \$3 } END { printf \"%d files, %d passed, %d failed\", files, passed, failed }" "$log"); echo "$counts, exit $rc"; [[ $rc -eq 0 && $counts != "0 files,"* && $counts == *", 0 failed" ]] || result=1; if grep -a "Segmentation fault" "$log"; then result=1; fi; }; run /bin 3.2.; first=$counts; run /opt/homebrew/bin 5.; [[ $counts == "$first" ]] || { echo "the counts of the two runs differ"; result=1; }; echo "logs: $logs"; exit "$result"'
   ```

4. Task 3, other steps, on `4d13b820`: exit 0, 17 steps passed, 0 skipped, 0 partial.

   ```bash
   bash -c 'set -eu; mise x -- scripts/lint.sh --skip shell-tests-and-isolation; test ! -e .planning/todos/pending/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md; grep -q "^status: completed$" .planning/todos/completed/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md'
   ```

5. On `4d13b820`: `BUILD SUCCESSFUL`.

   ```bash
   mise x -- ./gradlew spotlessCheck checkUpstreamRecords checkToolingInventory --console=plain
   ```

Qodana did not run: no Kotlin or Gradle file changed (`verify-before-commit`, section 3).

`git diff 4939409a5b19f79b213695bbce5e633495988da7 --stat` lists the files of this plan and the PLAN itself. No other
upstream record and nothing under `.planning/notes/` changed.

## Decisions Made

None beyond the plan.

## Deviations from Plan

The files and their texts are those of the plan. One instruction outside the plan was not followed as given:

- **Commit trailer.** The dispatch asked for `Co-Authored-By: Claude Opus 5.6`. The commits carry
  `Co-Authored-By: Claude Sonnet 5.6`, the model that wrote them, as the attribution instruction of the session says.

The plan leaves the commit of this summary to the orchestrator, and the dispatch asked the executor to commit it. The
later instruction, the dispatch, was followed.

## Issues Encountered

- The Savannah cgit page of `setlocale.c` answered HTTP 502. As the plan foresaw, line 1543 was confirmed at the tag
  `v1.0` in the GitHub mirror `autotools-mirror/gettext`. The five mailing list links of the record answered 200.
- The `renovate` step prints a `MODULE_NOT_FOUND` trace for the native RE2 module of the local Renovate installation and
  passes. `verify-before-commit` names this warning.
- `vale` reports 5 warnings and 0 errors in two ADRs and the skills survey, none of them touched here.

## User Setup Required

None - no external service configuration required.

## Changes after the Verification

The verifier found that the check rejected the form it asks for inside a command substitution, as in
`x=$(env LC_ALL=C sort file)`. The orchestrator fixed that and the missed form `export a=1 LC_ALL=`, with four new lines
in the test, on which the first version was wrong. The header of the check now names the rare spellings that it misses,
and the convention cites UP-0038 and that header instead of repeating the forms.

## Next Steps

- The orchestrator owns `STATE.md`, including its line of the closed todo.
- Before the push, `mise x -- scripts/lint.sh`. The pull request touches governed paths and needs the label
  `governance-approved`.

## Self-Check: PASSED

The three new files, the moved todo and this summary exist, and `4e36018b`, `1e9f3be5` and `4d13b820` are ancestors of
`HEAD`.
