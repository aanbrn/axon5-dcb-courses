---
phase: quick-261226-v8e
plan: 01
subsystem: tooling
tags: [bash, shellcheck, jq, sed, doctor]

requires:
  - phase: quick-261226-q85
    provides: the doctor without its reminder about upstream records
provides:
  - "scripts/lib/sha256.sh, the one choice between sha256sum and shasum"
  - "scripts/lib/usage.sed, the one program that prints a script header as its usage text"
  - "no shellcheck disable directive outside gradlew"
affects: [work-plan unit F1, work-plan unit F2]

actuals:
  tokens: 9505
  tasks: 3
  commits: 3

plan_head_before: 7d4e3122204c58fe06671ba86fae6c2de8711548
plan_head_after: b5dd4865eab6467de3f44ee5b8d4b6c8fa19e7a8

tech-stack:
  added: []
  patterns:
    - "A program file under scripts/lib for what a script needs only on a side path (usage.sed)"

key-files:
  created:
    - scripts/lib/sha256.sh
    - scripts/lib/usage.sed
  modified:
    - scripts/doctor.sh
    - scripts/qodana.sh
    - scripts/lint.sh
    - scripts/github-settings.sh
    - scripts/lint/harness.sh
    - scripts/test-doctor.sh
    - scripts/test-qodana.sh
    - governance/governed-paths.txt
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "The doctor's header drops both lists of checks, so main is the only list and --help no longer names single checks"
  - "Each script keeps its own message for a machine without sha256sum and shasum; only the choice is shared"

patterns-established:
  - "A shared library is loaded from the script's own directory, never from the analysed or linted tree"

requirements-completed: [TOOL-03, CICD-08]

coverage:
  - id: D1
    description: "doctor and the Qodana launcher share one choice of the hash tool and keep their messages"
    requirement: "TOOL-03"
    verification:
      - kind: other
        ref: "mise x -- /bin/bash scripts/test-doctor.sh (442 passed) and scripts/test-qodana.sh (76 passed)"
        status: pass
    human_judgment: false
  - id: D2
    description: "doctor.sh holds the version comparison, the image-store fix lines and the list of checks once, with the same run output"
    requirement: "TOOL-03"
    verification:
      - kind: other
        ref: "diff of doctor.sh output, with and without --ci, against commit 53ccc6fe: no difference"
        status: pass
    human_judgment: false
  - id: D3
    description: "doctor, lint and github-settings print their usage text through scripts/lib/usage.sed"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "diff of --help and usage errors of lint.sh and github-settings.sh against 53ccc6fe: no difference"
        status: pass
    human_judgment: false
  - id: D4
    description: "No shellcheck disable directive remains outside gradlew, and every finding is fixed in the code"
    requirement: "CICD-08"
    verification:
      - kind: other
        ref: "git grep -n 'shellcheck disable' -- ':!.planning' ':!gradlew' (exit 1) and shellcheck over every tracked script"
        status: pass
    human_judgment: false
  - id: D5
    description: "Both todos are completed and work plan unit E13 is marked as done"
    verification:
      - kind: other
        ref: "test ! -e pending file, grep '^status: completed$' completed file, grep of the E13 heading"
        status: pass
    human_judgment: false

duration: 23min
completed: 2026-12-26
status: complete
---

# Quick task 261226-v8e: Reduce doctor.sh and remove the shellcheck directives

**Each rule of `scripts/doctor.sh` is written once, the hash-tool choice and the usage printer are shared under
`scripts/lib`, and no script outside `gradlew` switches a shellcheck finding off.**

## Performance

- **Duration:** 23 min
- **Started:** 2026-12-26T15:55:07Z
- **Completed:** 2026-12-26T16:19:00Z
- **Tasks:** 3
- **Files modified:** 13

## Accomplishments

- `version_at_least` serves the four version checks, one array holds the three image-store fix lines, and `main` is the
  only list of checks.
- `scripts/lib/sha256.sh` serves the doctor and the Qodana launcher, and `scripts/lib/usage.sed` serves `doctor.sh`,
  `lint.sh` and `github-settings.sh`.
- Six directives are gone: five findings are fixed in the code, and the one in `check_codex` was stale.
- Both todos are completed, and unit E13 of the work plan is marked as done.

## Task Commits

1. **Task 1: pin today's behaviour, share the choice of the hash tool** - `1ce224b9` (refactor)
2. **Task 2: write every other rule once, fix the findings behind the directives** - `d5a92e3e` (refactor)
3. **Task 3: close both todos** - `b5dd4865` (docs)

## Tests on the old scripts

The new cases ran first on the unchanged scripts of commit `7d4e3122` and passed:

| Test | Old scripts, with the new cases | After the change |
|---|---|---|
| `scripts/test-doctor.sh` | 440 passed, 0 failed | 442 passed, 0 failed |
| `scripts/test-qodana.sh` | 76 passed, 0 failed | 76 passed, 0 failed |

The two extra doctor cases are those of the copy without `sha256.sh`.

## Comparison with commit 53ccc6fe

- `lint.sh --help` (26 lines) and `github-settings.sh --help` (16 lines): no difference, with the new script started
  from `/`.
- A usage error (`--frobnicate`) of both scripts: same text and exit status.
- `doctor.sh` and `doctor.sh --ci` with `DOCTOR_SKIP_GRADLE=1`: same lines and exit status.
- `doctor.sh` on a usage error: the only difference is the shorter header text.

The comparison of the doctor ran in a worktree without a GSD installation, so its real run reports the missing manifest.
The success paths of the `gsd` check are covered by the fixtures of `scripts/test-doctor.sh`.

## Verification

| Command | Result | Commit |
|---|---|---|
| `mise x -- /bin/bash scripts/test-doctor.sh` | 442 passed, 0 failed | content of `1ce224b9`, again of `d5a92e3e` |
| `mise x -- /bin/bash scripts/test-qodana.sh` | 76 passed, 0 failed | content of `1ce224b9` (unchanged since) |
| `mise x -- /bin/bash scripts/test-lint.sh` | 166 passed, 0 failed | content of `d5a92e3e` |
| `mise x -- /bin/bash scripts/test-github-settings.sh` | 147 passed, 0 failed | content of `d5a92e3e` |
| `mise x -- /bin/bash scripts/lint/test-*.sh` (9 scripts) | all passed, 0 failed | content of `d5a92e3e` |
| `mise x -- shellcheck $(git ls-files '*.sh')` | exit 0 | content of `1ce224b9` and `d5a92e3e` |
| `mise x -- ./gradlew spotlessCheck checkClaudeGovernanceSettings --console=plain` | BUILD SUCCESSFUL | content of `d5a92e3e` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | content of `b5dd4865` |
| `mise x -- scripts/lint.sh` | exit 0, 18 steps passed, 0 failed, 0 skipped | `b5dd4865` |

The orchestrator ran `mise x -- scripts/qodana.sh` on the merged branch at `253f34ae`, the merge of `b5dd4865` with the same content: 0 problems.

## Decisions Made

None beyond the plan. See `key-decisions`.

## Deviations from Plan

1. **Shorter `doctor.sh --help` (point 4 of the end state).** The end state keeps the output of the four scripts except
   where a check leaves `doctor.sh`. No check left, but the help text of the doctor is shorter, because the header no
   longer lists the checks. The todo allows this: it offers to drop the header lists. The plan chose it in advance.
2. **Commit trailer.** The executor brief asked for `Co-Authored-By: Claude Opus 5.6`. The commits name
   `Claude Sonnet 5.6`, the model that wrote them.
3. **Log directories.** The verify commands of the plan use `mktemp -d`; the logs went to the session scratchpad.

No auto-fix under rules 1 to 3 was needed.

**Impact on plan:** none on the delivered code.

## Issues Encountered

None.

## Open question for the author

Should a lint check reject a new `shellcheck disable` directive outside `gradlew`? Nothing stops one today. The plan left
it out because the author has not been asked.

## Follow-up places

- `.planning/STATE.md` lines 153 and 188 still link the two todos under `pending/`. The orchestrator owns that file.
- The pull request needs the label `governance-approved`: it changes `scripts/doctor.sh`, `scripts/qodana.sh`,
  `scripts/lint.sh`, `scripts/github-settings.sh`, `scripts/lint/harness.sh`, `scripts/lib/sha256.sh`,
  `scripts/lib/usage.sed` and `governance/governed-paths.txt`.

## User Setup Required

None - no external service configuration required.

## Self-Check: PASSED

The SUMMARY, the two new libraries and the two completed todos exist, and commits `1ce224b9`, `d5a92e3e` and `b5dd4865`
are on the branch.
