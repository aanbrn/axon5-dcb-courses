---
phase: quick-261227-peh
plan: 01
subsystem: docs
tags: [detekt, upstream-record, adr, skills]

requires:
  - phase: quick-261227-peh (Task 1 and checkpoint, main session)
    provides: the published head d3b8221c8e of detekt/detekt#9993, the reply 8123879295 and the text of the reviews
provides:
  - UP-0035 tells the state of the published pull request
  - ADR-0035, the pending todo and the work plan follow the record
  - contribute-to-detekt covers the checks of core and the CLI and the update of a pull request after a review
affects: [UP-0035, Kotlin 2.5.20 update, detekt contributions]

actuals:
  tokens: 23600
  tasks: 3
  commits: 3

commits: 3
plan_head_before: 65b7ce6536675a121202fe14b8b29d53d9f6cfe9
plan_head_after: 7924a680853ffed9c0d2443901ec0d098405acb5

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - docs/upstream/0035-detekt-plugin-default-language-version.md
    - config/vale/styles/config/vocabularies/Courses/accept.txt
    - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
    - .planning/todos/pending/2026-12-15-offer-detekt-a-fix-for-the-hidden-cli-argument-error.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .claude/skills/contribute-to-detekt/SKILL.md

key-decisions:
  - "The commit messages keep the Co-Authored-By trailer as the blocks of the plan write it"

patterns-established: []

requirements-completed: [UPS-01, UPS-03]

coverage:
  - id: D1
    description: "With type resolution and no language version set, detekt reports the versions it uses (published head of detekt/detekt#9993)"
    requirement: "UPS-01"
    verification:
      - kind: other
        ref: "gh pr checks 9993 -R detekt/detekt (21 checks on d3b8221c8e)"
        status: pass
    human_judgment: true
    rationale: "Task 1 and its local runs belong to the main session; this executor checked only the published diff and the CI result"
  - id: D2
    description: "UP-0035 holds the published title, body and reply, the contract, the reviews and what the pull request waits for"
    requirement: "UPS-03"
    verification:
      - kind: other
        ref: "compare.py of the plan (exit 1 before, 0 after)"
        status: pass
      - kind: other
        ref: "./gradlew spotlessCheck checkUpstreamRecords"
        status: pass
      - kind: other
        ref: "vale on docs/upstream/0035-detekt-plugin-default-language-version.md"
        status: pass
    human_judgment: true
    rationale: "compare.py proves the recorded texts and quotes, not the narrative around them"
  - id: D3
    description: "ADR-0035, the pending todo and the work plan agree with the record"
    requirement: "UPS-03"
    verification:
      - kind: other
        ref: "patch -R --dry-run of others.patch"
        status: pass
      - kind: other
        ref: "./gradlew checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest"
        status: pass
    human_judgment: true
    rationale: "The checks prove that the edits are in place and well formed, not that they agree in meaning"
  - id: D4
    description: "contribute-to-detekt says how to check a change in core and the CLI and how a reworked pull request updates its branch"
    verification:
      - kind: other
        ref: "patch -R --dry-run of skill.patch"
        status: pass
    human_judgment: true
    rationale: "The commands were not run again here, and the pull request counts in the new section were not recounted"
  - id: D5
    description: "The removal criteria name Kotlin 2.5.20 alone, and a pull request that bumps kotlin shows the record in its advisory"
    requirement: "UPS-03"
    verification:
      - kind: other
        ref: "./gradlew checkUpstreamRecords"
        status: pass
    human_judgment: true
    rationale: "The advisory was not run against a Kotlin bump here; the plan reports that probe from a scratch clone (planning fact 11)"

duration: 13min
completed: 2026-12-27
status: complete
---

# Quick task 261227-peh: Bring UP-0035 up to date with the published detekt change Summary

**UP-0035, ADR-0035, the pending todo, the work plan and contribute-to-detekt now describe detekt/detekt#9993 as
published: detekt reports the versions it uses instead of the Gradle plugin passing a default.**

## Performance

- **Duration:** about 13 min (Tasks 2 and 3)
- **Started:** 2026-12-27T16:08:22Z
- **Completed:** 2026-12-27T16:21:02Z
- **Tasks:** 3 of 3 (Task 1 and the checkpoint in the main session, Tasks 2 and 3 here)
- **Files modified:** 6

## Accomplishments

- `record.py` wrote UP-0035 for `d3b8221c8e`, published on 2026-12-27. `compare.py` exited with 1 before (six
  differences) and with 0 after ("the record agrees with GitHub").
- The section "The review of 2026-12-27 and the current version" holds against the published commit: two changed files,
  the place of the message, the two new tests, the older test without type resolution, and the 21 checks.
- ADR-0035, the todo and the work plan wait for the same events as the record.
- The skill has both additions that the author accepted.

## Task Commits

1. **Task 1** - in the detekt clone, by the main session (published head `d3b8221c8e`)
2. **Task 2: Write UP-0035 from what was published** - `d2955f58` (docs)
3. **Task 3: ADR-0035, todo and work plan** - `bb0dbbd2` (docs)
4. **Task 3: contribute-to-detekt** - `7924a680` (docs)

`actuals.tokens` is chars/4 over the diff of the three commits above, most of it lines removed from the record. The
change in the detekt clone is not counted.

## Verification

All on `7924a680` unless a line says otherwise.

| Command | Result | Commit |
| --- | --- | --- |
| `python3 -I compare.py`, before any change | exit 1, six differences | `65b7ce65` |
| `python3 -I compare.py`, extracted as in the verify of Task 2 | exit 0 | content of `d2955f58` |
| `mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain` | BUILD SUCCESSFUL | content of `d2955f58` |
| `mise x -- vale --no-global --config .vale.ini docs/upstream/0035-detekt-plugin-default-language-version.md` | 0 errors, 0 warnings | content of `d2955f58` |
| `mise x -- ./gradlew spotlessCheck checkAdrs checkUpstreamRecords :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | content of `bb0dbbd2` |
| `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | content of `7924a680` |
| `patch -R -p1 -f -s -F0 --dry-run` of `others.patch` | exit 0 | `7924a680` |
| `patch -R -p1 -f -s -F0 --dry-run` of `skill.patch` | exit 0 | `7924a680` |
| `mise x -- ./gradlew spotlessApply checkUpstreamRecords checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | `7924a680` |
| `git diff --exit-code -- docs .claude/skills` | exit 0 | `7924a680` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | exit 0, 17 of 17 steps passed | `7924a680` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | exit 0, 116 passed, 0 failed | `7924a680` |

No Kotlin or Gradle file changed, so no Qodana run was due. `git diff --name-only 312d6b83` names the six files and the
PLAN.md of this task.

## Decisions Made

- The trailer of the commits is `Co-Authored-By: Claude Opus 5.6`, as the blocks write it and the task asked. The
  attribution reminder of the executor session names Claude Sonnet 5.6.

## Deviations from Plan

None - Tasks 2 and 3 ran as written.

## Issues Encountered

None.

## Left as found

No document outside the six was found to be made wrong by the change. The plan of this task and three smaller places
were seen and not changed:

- **PLAN.md, checkpoint outcome:** it says that the blocks were corrected to the outcome, but `detekt.patch`, `pr-body`
  and `reply` still hold earlier forms. The published test names and the string of the message differ from
  `detekt.patch`, so the first verify of Task 1 would fail on `d3b8221c8e`. The record takes the texts from GitHub.
- **UP-0035, Root cause:** "so one change covers the JVM, Android and shared-project cases" still argues for the change
  of the plugin that the pull request dropped. The sentence about the plugin stays true.
- **UP-0035, Checks:** the first line under the heading is 206 characters wide, as the block `rec-fix` writes it.
- **contribute-to-detekt:** the new section says that detekt merges a pull request as one commit under its title, which
  the section "What a patch writes into the files" already says.

## After the execution

- The main session fixed the root cause sentence, the wide lines of UP-0035 and the repeated merge rule of the skill in
  `c91164a3` and `428d0c92`, so "Left as found" above no longer describes them.
- The first verification found a sentence wrongly quoted as the author's words, a count without its scope and a test
  command that left out `detekt-core`. All three are corrected.
- On 2026-12-28 the author asked whether the change of the pull request stands in the right places. The message does,
  the tests did not. With the author's approval `6847b70bca` moved them from `RunnerSpec` of `detekt-cli` into the new
  `LifecycleSpec` of `detekt-core`, as three tests. This replaces the must-have that names `RunnerSpec.kt`: the pull
  request now changes `Lifecycle.kt` and `LifecycleSpec.kt` only.
- The second verification found that `6847b70bca` went out without the reviews of ADR-0030. They ran afterwards and found
  two lost checks, which `03063185d7` brings back with the author's approval. The record lists the findings.
- The third verification found that `03063185d7` had no review of its own either. It got both, `fa2317aa55` fixes two findings,
  and the skill now names three more wishes of 3flex, from a reading of 173 pull requests.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- The pull request waits for the review of `3flex`.
- STATE.md, ROADMAP.md and REQUIREMENTS.md were not touched, and this SUMMARY is not committed.

## Self-Check: PASSED

The six changed files and this SUMMARY exist, and `d2955f58`, `bb0dbbd2` and `7924a680` are ancestors of HEAD.

---
*Quick task: 261227-peh*
*Completed: 2026-12-27*
