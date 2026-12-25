---
phase: quick-261225-ky9
plan: 01
subsystem: tooling
tags: [gradle, build-logic, licences, testkit]

requires:
  - phase: 02-runtime-infrastructure-dcb-spikes
    provides: the dependency licence policy, `checkDependencyLicences` and `checkNotice`
provides:
  - "LicencePolicy.PATH, the one place of the policy path in the main sources of build-logic"
  - "LicencePolicy.exceptionArtifacts, which checkNotice takes its artifacts from"
affects: [quick-batch-261225-ky6 follow-up task]

actuals:
  tokens: 3282
  tasks: 1
  commits: 1
plan_head_before: 2651acfdd1456074c8ac970d576945be68023a4e
plan_head_after: 86224eb146f04f65c47d42800f1bb9a09a5bef03

tech-stack:
  added: []
  patterns:
    - "A convention plugin takes a file path from a const of the build-logic class that reads the file"

key-files:
  created: []
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicencePolicy.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt
    - build-logic/src/main/kotlin/courses.licences.gradle.kts
    - build-logic/src/main/kotlin/courses.governance.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheckFunctionalTest.kt

key-decisions:
  - "checkNotice now rejects an invalid policy, where it used to skip an exception without an artifact in silence"

requirements-completed: [CICD-09]

coverage:
  - id: D1
    description: "LicencePolicy.kt alone of the main sources of build-logic names the policy file, on one line; both tasks and both convention plugins use LicencePolicy.PATH"
    requirement: "CICD-09"
    verification:
      - kind: other
        ref: "test \"$(grep -rF 'dependency-licences.json' build-logic/src/main | cut -d: -f1)\" = .../licences/LicencePolicy.kt"
        status: pass
    human_judgment: false
  - id: D2
    description: "checkNotice reads the policy through LicencePolicy, so a policy that breaks a rule of its format fails it"
    requirement: "CICD-09"
    verification:
      - kind: integration
        ref: "NoticeCheckFunctionalTest#a policy that breaks a rule of its format fails even when NOTICE names the artifact"
        status: pass
    human_judgment: false
  - id: D3
    description: "The earlier cases of both licence checks pass unchanged, and both checks pass on the repository"
    requirement: "CICD-09"
    verification:
      - kind: integration
        ref: "NoticeCheckFunctionalTest (6 tests), DependencyLicenceCheckFunctionalTest (18 tests)"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkNotice --rerun checkDependencyLicences --rerun --console=plain"
        status: pass
    human_judgment: false

duration: 60min
completed: 2026-12-25
status: complete
---

# Quick 261225-ky9: Make LicencePolicy the one reader of the licence policy Summary

**`checkNotice` now reads the licence policy through `LicencePolicy`, which alone holds the policy path, so an invalid
policy fails both licence checks with the same message.**

## Performance

- **Duration:** about 60 min, much of it waiting for a free Qodana slot
- **Started:** 2026-12-25T10:34:32Z
- **Completed:** 2026-12-25T11:34:32Z
- **Tasks:** 1
- **Files modified:** 6

## Accomplishments

- `LicencePolicy.PATH` and `LicencePolicy.exceptionArtifacts` are new; `NoticeCheck` parses no JSON.
- Both tasks and both convention plugins take the path from `LicencePolicy.PATH`.
- The KDoc of `DependencyLicenceCheck` names `LicencePolicy` instead of repeating which components pass.

## Task Commits

1. **Task 1: Read the licence policy and its path through LicencePolicy only** - `86224eb1` (refactor)

## TDD

- **RED:** with only the new test, `NoticeCheckFunctionalTest` ran 6 tests and only the new one failed, with
  `UnexpectedBuildSuccess` at the `runAndFail` call. Semantic assessment: the target ran and failed for the planned
  reason, because `checkNotice` accepted a policy that it must refuse.
- **GREEN:** all 6 pass.
- **One commit, no `test(...)` commit:** planning decision 5. `tdd_mode` is not set in `.planning/config.json`. The
  RED evidence classifier was not run, because `gsd-core` is not present in the worktree.

## Verification

Every Gradle command ran from the repository root as written. Commands 1 to 4 ran on the staged content that became
`86224eb1`; the path check also ran again on the commit.

| Command | Result | Content |
|---|---|---|
| `test "$(grep -rF 'dependency-licences.json' build-logic/src/main \| cut -d: -f1)" = .../LicencePolicy.kt` | pass | staged and `86224eb1` |
| `mise x -- ./gradlew spotlessCheck checkNotice checkDependencyLicences :build-logic:functionalTest --tests '*licences*' --console=plain` | `BUILD SUCCESSFUL`; 24 tests, 0 failures (the first run failed in `spotlessKotlinCheck`, see below) | staged |
| `mise x -- ./gradlew checkNotice --rerun checkDependencyLicences --rerun --console=plain` | `BUILD SUCCESSFUL`; `checkNotice` and all 10 module checks executed | staged |
| `mise x -- ./gradlew :build-logic:check --console=plain` | `BUILD SUCCESSFUL` in 5m 11s; four TestKit lanes, 327 tests, 0 failures, 0 skipped; `detektMain` and Dokka ran | staged |
| `mise x -- ./gradlew build --console=plain` | `BUILD SUCCESSFUL` in 2m 18s; both `architectureTest` suites ran | staged |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-ky9" scripts/qodana.sh` | exit 137 twice (out of memory, no analysis), then exit 0, 0 problems, HEAD `86224eb1` | `86224eb1` |

Not run: `scripts/lint.sh`, which the plan leaves to the orchestrator before the push of the batch branch.

## Decisions Made

None beyond the planning decisions of the plan.

## Deviations from Plan

None in the change itself. One difference from the shared executor brief: the commit ends with
`Co-Authored-By: Claude Sonnet 5.6`, not `Claude Opus 5.6`, because the session that made the commit runs on Sonnet 5.6
and its attribution instruction names that model.

## Issues Encountered

- `spotlessKotlinCheck` asked to re-wrap the last two lines of the new `NoticeCheck` KDoc. Fixed with an edit, not with
  `spotlessApply`, and the command was run again.
- Qodana ran out of memory twice while another agent's Qodana used the same Docker VM. The third run waited for a free
  slot and passed. The work directory of this item is removed.

## Places for the follow-up task

None of these was changed.

Stale after this item:

- `docs/adr/0012-dependency-licence-policy.md` line 100 counts "17 licence and 5 `NOTICE` cases"; they are now 18 and 6.
  A text without numbers cannot go stale again. Line 60 says five Axoniq artifacts are listed; the policy lists seven.
- `.planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md`, front matter and
  text: `DependencyLicenceCheck.kt:46-54` becomes `42-50` and `:66` becomes `:62`; `NoticeCheck.kt:47-55` becomes
  `45-53`, and its `:67` goes, because that JSON read is gone; `LicencePolicy.kt:114` becomes `:120`.
- `.planning/todos/pending/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md`:
  `courses.licences.gradle.kts:14-17` becomes `15-18`.
- `.planning/codebase/CONCERNS.md` line 193: `courses.licences.gradle.kts:29-38` becomes `30-39`.
- Every line of `courses.governance.gradle.kts` below the new import moved down by one. Pending todos that cite them:
  `2026-12-20-split-courses-root-into-one-convention-plugin-per-concern.md` (`106-107`),
  `2026-12-20-give-the-excluded-directory-list-of-the-build-one-owner.md` (`42`),
  `2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md` (`186-193`, `199`, `225-237`) and
  `2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md` (`183`).
- `.planning/todos/pending/2026-12-20-make-licencepolicy-the-one-reader-of-the-licence-policy.md` is done by this item.

Copies of a moved rule that can stay: ADR-0012 states which components pass and what makes a policy invalid as the
record of the decision.

Places that keep the path for a reason of their own:

- `build-logic/build.gradle.kts`, `scripts/ci/functional-test-inputs.sh` and `scripts/ci/test-functional-test-inputs.sh`
  list the file as an input of the TestKit suite, and none of them can see a class of build-logic.
- `GradleFixture.kt` and `NoticeCheckFunctionalTest.kt` put the file where the plugins must find it, so they test the
  constant.
- `docs/tooling.md`, `.github/CONTRIBUTING.md`, `NOTICE`, `.claude/CLAUDE.md`, ADR-0012 and the map documents send a
  reader to the file.

`governance/governed-paths.txt` and `.claude/settings.json` need nothing: no file was added, moved or renamed.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

Ready to merge into the batch branch. The change touches governed files (`build-logic/.../licences/**` and both
convention plugins), so the pull request of the batch needs the `governance-approved` label.

## Self-Check: PASSED

The six modified files exist, `86224eb1` is HEAD, and `git status` shows no change to tracked files.

---
*Phase: quick-261225-ky9*
*Completed: 2026-12-25*
