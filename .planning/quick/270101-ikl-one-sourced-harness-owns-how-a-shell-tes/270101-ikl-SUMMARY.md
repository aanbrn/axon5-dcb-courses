---
phase: quick-270101-ikl
plan: 01
subsystem: testing
tags: [shell-tests, lint, isolation, bash]

requires: []
provides:
  - link_tools in scripts/lib/tool-links.sh, the one way a shell test builds its directory of links
  - scripts/ci/github-api-poll-harness.sh, the shared setup of the two wait tests
  - the "inherited PATH" report of the shell-tests-and-isolation lint step
affects: [shell tests, scripts/lint, Build Rules]

actuals:
  tokens: 23950
  tasks: 3
  commits: 3
commits: 3
plan_head_before: f72fdf0b8b67c734a5d4e36f34201ed6ce600566
plan_head_after: 44a14582e9cf0c23591a1ea2439efb18c4576cc9

tech-stack:
  added: []
  patterns:
    - A shell test names the real tools it needs; link_tools fails on a missing one
    - The lint step checks the PATH a script gets through an env of its own, not through the test source

key-files:
  created:
    - scripts/lib/tool-links.sh
    - scripts/lib/test-tool-links.sh
    - scripts/ci/github-api-poll-harness.sh
  modified:
    - scripts/lint/shell-tests-and-isolation.sh
    - scripts/lint/test-shell-tests-and-isolation.sh
    - scripts/lint/harness.sh
    - .claude/CLAUDE.md
    - governance/governed-paths.txt

key-decisions:
  - "link_tools is the only shared part of the isolated start; each test keeps its own env -i line"
  - "The step puts its own env first on the PATH of every test and reports a script that gets that PATH back"

requirements-completed: [CICD-08, AIDEV-08]

coverage:
  - id: D1
    description: link_tools links the named tools and fails on a missing one
    requirement: CICD-08
    verification:
      - kind: other
        ref: "mise x -- bash scripts/lib/test-tool-links.sh (4 passed, 0 failed)"
        status: pass
    human_judgment: false
  - id: D2
    description: No shell test hands the PATH of its caller to a repository script
    requirement: CICD-08
    verification:
      - kind: other
        ref: "scripts/lint.sh on 44a14582, bash 3.2, step shell-tests-and-isolation"
        status: pass
    human_judgment: false
  - id: D3
    description: The two wait tests share one harness and keep the names of all their cases
    requirement: CICD-08
    verification:
      - kind: other
        ref: "Task 2 verify commands of the plan (167 and 131 passed, same case names, only run_wait in both)"
        status: pass
    human_judgment: false
  - id: D4
    description: The lint step fails a test that hands the PATH of its caller on, and names it
    requirement: CICD-08
    verification:
      - kind: other
        ref: "mise x -- bash scripts/lint/test-shell-tests-and-isolation.sh (27 passed, 0 failed)"
        status: pass
    human_judgment: false
  - id: D5
    description: The Build Rules name link_tools and the PATH of the caller, and the todo is closed
    requirement: AIDEV-08
    verification:
      - kind: other
        ref: "scripts/lint.sh claude-md and the Task 3 todo verify command"
        status: pass
    human_judgment: false

duration: 34min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-ikl: Shell tests hand no PATH of their caller on

**Every shell test now starts repository scripts with a PATH of fakes and named tool links, and the
shell-tests-and-isolation step fails a test that hands the caller's PATH back.**

## Performance

- **Duration:** 34 min
- **Started:** 2027-01-01T08:31:20Z
- **Completed:** 2027-01-01T09:05:40Z
- **Tasks:** 3
- **Files:** 28 changed (3 new, the todo moved)

## Task Commits

1. **Task 1: library of tool links, every test converted** - `519a88a1` (test)
2. **Task 2: one harness for the two wait tests** - `11b35fe2` (test)
3. **Task 3: the step reports an inherited PATH, Build Rules, todo** - `44a14582` (feat)

Task 3 is test-first: the changed test ran against the old step and failed on "inherited PATH: one report line per
negative fixture" (26 passed, 1 failed), then passed with the new step (27 passed). Test and step are in one commit,
as the plan asks for one commit for each task.

## New helpers, programs and fields that hold state (ADR-0029, question 5)

- `link_tools` (`scripts/lib/tool-links.sh`): it was a function of `test-hook-protocol.sh` and thirteen other files made
  the links by hand. Only the message for a missing tool is new; it replaces the one of `scripts/lint/harness.sh`.
- `run_isolated` (`github-api-poll-harness.sh`): both wait tests had it twice, as `run_wait` and `run_wait_isolated`.
  No library does it, because the variables behind `env -i` differ in every test.
- `finish` (same file): the last three lines of both wait tests. `scripts/lint/harness.sh` has one, but loading that
  file builds the fixtures of the lint tests.
- `text_only_in` (same file): `id_token_only_in` and `write_only_in` were one function with two literals.
- `CASE`, `FAKE_DIR`, `OUT`, `CODE`, `passed`, `failed` and `TMP` of the harness: moved from both wait tests, not new.
- `expect_equal` (`test-tool-links.sh`): `assert_eq` of `scripts/lint/harness.sh` does the same, but that file loads
  `tool-links.sh`, so the test of the library would depend on a user of it.
- `callers_path` and the `env` program in it (the step): they belong beside the hook file of the step. The hook cannot do
  this work, because `env -i` drops it. The program holds `callers_path` and `real_env`, which the step writes into it.

## Verification

| Check | Result | Ran on |
| ----- | ------ | ------ |
| Task 1 verify 1: every test with a "1" line of the plan | pass, every count as the plan says | the tree committed as `519a88a1` |
| Task 1 verify 2 and 3 (greps) | pass: 3 files still name the caller's PATH, no hand-made link loop | the tree committed as `519a88a1` |
| `scripts/lint.sh shellcheck editorconfig reuse typos vale latin-script` | 6 passed, 0 skipped, 0 partial | the trees of `519a88a1` and `11b35fe2` |
| Task 2 verify 1, 2, 3 | pass: 167 and 131, same case names, only `run_wait` in both | the tree committed as `11b35fe2` |
| Task 3 verify 1 (test of the step) | pass, 27 passed | the tree committed as `44a14582` |
| Task 3 verify 2: `scripts/lint.sh` in bash 3.2.57 | 20 steps, 20 passed, 0 failed, 0 skipped, 0 partial | `44a14582` |
| Task 3 verify 2: `scripts/lint.sh shell-tests-and-isolation` in bash 5.3.20 | 1 step passed, 0 skipped, 0 partial | `44a14582` |
| Task 3 verify 3 (todo moved, Outcome present) | pass | the tree committed as `44a14582` |
| Files touched by the three commits against `files_modified` | identical | `f72fdf0b..44a14582` |

Vale printed 5 warnings and 0 errors in `docs/`, which these commits do not touch. No Qodana and no Gradle check of a
module: no Kotlin or Gradle file changed. CI was not observed, because nothing was pushed.

## Deviations from Plan

**1. The cleanup of the Task 3 verify command did not run.** A built-in safety check of Claude Code refused the command
as written, because its `bash -c` script ends with `rm -rf "$pin"`. Nothing of it ran. The same two lint runs then ran
with no removal at all, with one pinned `bash` link for each version. Two directories of one symlink each remain:

- `/private/tmp/claude-501/s/981678287455/scratchpad/ikl-pin3`
- `/private/tmp/claude-501/s/981678287455/scratchpad/ikl-pin5`

Auto-fixed issues: none. Every tool list of the plan was enough; none was extended.

## Issues Encountered

- The first pass over the two wait tests left them one line short of the plan (310 and 290). A blank line between
  `WORKFLOWS=` and the `source` lines was restored before verification, which gives 311 and 291.
- Task 1 is the tracer. Its verify ran on the exact tree that was committed and was not repeated before Task 2; the
  whole lint on `44a14582` ran all these tests again.

## After the verification

The verifier passed the task with three warnings. Two commits answer them:

- `7994f0c9`: the step reports a start without any PATH too, because bash then falls back to the system directories; its
  header says that a test that links `env` links the one of the step; the comment in `governance/governed-paths.txt` says
  what `tool-links.sh` does.
- `fce5a453`: a missing PATH counts only after `env -i`, so a command such as `env LC_ALL=C grep <script>` is no start.

Between them `origin/main` with #418 and #419 was merged (`cb51a73c`).

| Check | Result | Ran on |
| ----- | ------ | ------ |
| `scripts/lint.sh`, the shell tests as a run of their own | 19 and 1 steps, all passed | `cb51a73c` |
| `test-shell-tests-and-isolation.sh` in bash 3.2.57 and 5.3.20 | 27 passed, 0 failed in both | the tree of `fce5a453` |
| The same test with each of three lines of the step removed or changed | fails 3, 4 and 1 cases | copies of `fce5a453` |

The whole shell test step did not run again on `fce5a453`, because that commit only takes reports away; CI runs it.

## Known Stubs

None.

## Self-Check: PASSED

The three new files exist, and `519a88a1`, `11b35fe2` and `44a14582` are ancestors of HEAD.
