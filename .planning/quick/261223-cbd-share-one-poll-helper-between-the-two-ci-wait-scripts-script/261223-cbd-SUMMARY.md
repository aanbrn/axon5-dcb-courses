---
phase: quick-261223-cbd
plan: 01
subsystem: ci
tags: [bash, shell-tests, github-actions, dependency-review, scorecard, adr-0029]
status: complete

requires:
  - phase: quick-261222-n01
    provides: the lint launcher and its shell-tests-and-isolation step
provides:
  - "scripts/ci/github-api-poll.sh: the one owner of the bounded poll of a GitHub API endpoint"
  - both CI wait scripts reduced to their endpoint, bound, decision and messages
  - shell test cases that pin the wait between attempts and the whole message of every input check
affects: [261223-cbc, scripts/ci, .github/workflows/ci.yml, .github/workflows/scorecard.yml]

actuals:
  tokens: 9731
  tasks: 3
  commits: 6
commits: 6
plan_head_before: c5f515c5809ee8283798d44e581a464e878f88eb
plan_head_after: 3b5b6b7b9f0c1dc0418d984f36e2106c74478302

tech-stack:
  added: []
  patterns:
    - "A sourced shell helper owns a poll skeleton; the caller passes a decide function and its gh api arguments"

key-files:
  created:
    - scripts/ci/github-api-poll.sh
    - .planning/todos/completed/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md
  modified:
    - scripts/ci/wait-for-wrapper-validation.sh
    - scripts/ci/wait-for-dependency-snapshots.sh
    - scripts/ci/test-wait-for-wrapper-validation.sh
    - scripts/ci/test-wait-for-dependency-snapshots.sh
    - .github/workflows/ci.yml
    - .github/workflows/scorecard.yml

key-decisions:
  - "Every global and function of the helper starts with POLL_ or poll_, so none collides with a read-only global of a caller"
  - "A failing sleep inside poll_until ends the script with exit 1, because errexit is off there"

requirements-completed: [CICD-08]

coverage:
  - id: D1
    description: "The shared poll helper owns the input checks, the gh call, the attempt loop, the temporary directory and the report; neither wait script keeps a copy"
    requirement: CICD-08
    verification:
      - kind: integration
        ref: "scripts/ci/test-wait-for-wrapper-validation.sh and scripts/ci/test-wait-for-dependency-snapshots.sh, 131 and 167 passed"
        status: pass
      - kind: other
        ref: "the negative gate of the plan over both wait scripts (31 at the base, 0 now)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Both shell tests pin the wait between attempts and the whole standard error of every input check"
    requirement: CICD-08
    verification:
      - kind: integration
        ref: "cases 14 and 15 of the wrapper test and 12 and 13 of the dependency test, against the base scripts and the moved code"
        status: pass
    human_judgment: false
  - id: D3
    description: "The workflows run the wait scripts as before, with corrected comments on what each job takes from the tree"
    requirement: CICD-08
    verification:
      - kind: other
        ref: "comment-stripped diff of ci.yml and scorecard.yml against 7428d255, and actionlint"
        status: pass
    human_judgment: true
    rationale: "Only a run on GitHub shows both jobs working with the sourced helper from the checkout"

duration: 12min
completed: 2026-12-23
---

# Quick task 261223-cbd: One poll helper for the two CI wait scripts Summary

**`scripts/ci/github-api-poll.sh` now owns the bounded GitHub API poll, and both CI wait scripts source it and keep only
their endpoint, bound, decision and messages.**

## Performance

- **Duration:** 12 min
- **Started:** 2026-12-23T03:03:04Z
- **Completed:** 2026-12-23T03:15:08Z
- **Tasks:** 3 of 3
- **Files:** 8 changed, 394 lines added, 234 removed

## Accomplishments

- One sourced helper holds the input checks, the `gh` call with its HTTP-status reduction, the attempt loop, the
  temporary directory with its EXIT trap, and the final report with its annotation.
- Each shell test kept every base line and gained cases for the wait between attempts and for every input message.
- On macOS the temporary files of a run now lie in `TMPDIR`, which the base scripts ignored.
- The todo is in `.planning/todos/completed/` with its Outcome.

## Task Commits

1. **Task 1: wrapper wait on the shared helper** - `68d75e2f` (test), `8b414b94` (refactor)
2. **Task 2: dependency snapshot wait on the helper** - `37bacef5` (test), `bf50afae` (refactor)
3. **Task 3: header corrections and the closed todo** - `80ec4c10` (docs), `3b5b6b7b` (docs)

The SUMMARY and the PLAN are not committed; the orchestrator commits them.

## Characterization runs

| Step | Test | Script under test | Committed as | Result |
|------|------|-------------------|--------------|--------|
| Task 1, step 1 | wrapper | unchanged, as at the base | `68d75e2f` | 131 passed, 0 failed |
| Task 2, step 1 | dependency | unchanged, as at the base | `37bacef5` | 167 passed, 0 failed |

## Verification

- `mise x -- /bin/bash scripts/ci/test-wait-for-dependency-snapshots.sh`: 167 passed, 0 failed, on the content of
  `80ec4c10`.
- `mise x -- /bin/bash scripts/ci/test-wait-for-wrapper-validation.sh`: 131 passed, 0 failed, on the content of
  `80ec4c10`.
- The base-run gates (each extended test against its script of `7428d255`): both passed with the same counts, on
  `80ec4c10`.
- The added-lines-only gate over both tests: 0 removed, changed or caller-PATH lines, on `bf50afae`.
- The combined negative gate over both wait scripts: 0 (31 at the base), on `bf50afae`.
- Lone copy of either wait script: fails and names `github-api-poll.sh`, on `bf50afae`.
- Temporary directory in `TMPDIR` while `gh` runs and gone after exit: passed, on `8b414b94`.
- `mise x -- shellcheck` on the three scripts and the two tests: no finding, on `80ec4c10`.
- `mise x -- actionlint .github/workflows/ci.yml .github/workflows/scorecard.yml`: no finding, on `bf50afae`.
- Workflows equal to the base once comments are stripped: passed, on `bf50afae`.
- `mise x -- scripts/lint.sh`: exit 0, 18 steps, 18 passed, 0 failed, 0 skipped, 0 partial, on `3b5b6b7b`.
- `mise x -- ./gradlew spotlessCheck --console=plain`: BUILD SUCCESSFUL, on `3b5b6b7b`.

No Kotlin or Gradle file changed, so no module check and no Qodana run apply. No root check of
`courses.governance.gradle.kts` reads a changed file.

## Decisions Made

- The list of linked tools in the tests (awk, bash, cat, dirname, env, jq, mktemp, rm) was enough for the moved code;
  no tool was added after the characterization.
- The attempt loop checks `sleep` explicitly (`sleep ... || exit 1`): `poll_until` runs in a condition, where errexit is
  off, so a failing wait would otherwise poll without a pause.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Header statements that the change made wrong or incomplete**
- **Found during:** Task 3 (the ADR-0029 questions)
- **Issue:** both wait headers said "the tests use 0" for the interval, which the new cases no longer do; the wrapper's
  output-discipline line omitted the HTTP status that its timeout line can carry; the helper's header did not list
  `POLL_STATE` among the names a caller may read.
- **Fix:** corrected the three headers.
- **Files modified:** `scripts/ci/github-api-poll.sh`, `scripts/ci/wait-for-wrapper-validation.sh`,
  `scripts/ci/wait-for-dependency-snapshots.sh`
- **Verification:** both tests, both base-run gates and shellcheck again
- **Committed in:** `80ec4c10`

---

**Total deviations:** 1 auto-fixed (comment text only).
**Impact on plan:** none on behaviour.

## Behaviour compared with the base

Every line a wait script prints, every exit code and every bound is as before, as the tests show. Three internal
differences:

- The temporary files are in one private directory under `TMPDIR` (or `/tmp`), removed with `rm -rf`.
- A failing `sleep` ends the script with status 1 instead of the status of `sleep`.
- A script whose helper is missing fails with bash's own message and status 1.

## ADR-0029 questions and places outside the plan's files

- The three scripts answer yes to the four questions.
- The two tests answer yes to questions 1, 3 and 4. On question 2, they repeat their harness (the fake `gh`, the
  assertion helpers and now the linked tools, the fake sleep and `run_wait_isolated`) in each other. That follows their
  self-contained form, which the plan asked to keep for the added block ("in the same words"); it is noted here for the
  orchestrator and was not changed.
- No place outside the plan's files restates a rule that moved into the helper. The hits of the search
  (`docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md:150-156` and `:221`,
  `.github/workflows/scorecard.yml:11` and `:40`, `.github/workflows/ci.yml:656`,
  `.github/workflows/gradle-wrapper-validation.yml:21-24`, `docs/tooling.md:970`) point at a wait script or its test for
  the decision, bound or wiring, which all stay there.

## Issues Encountered

None.

## Note for the orchestrator

All five scripts lie under the governed `scripts/ci/**`. `.github/workflows/ci.yml` and
`.github/workflows/scorecard.yml` are governed, and `ci.yml` is also a hot file, so the merge back asks the author and
the batch pull request needs the governance label. Item 261223-cbc builds on `scripts/ci/github-api-poll.sh`.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

The helper is ready for item 261223-cbc.

---
*Quick task: 261223-cbd*
*Completed: 2026-12-23*

## Self-Check: PASSED

The three created files exist, and the six task commits are on HEAD.
