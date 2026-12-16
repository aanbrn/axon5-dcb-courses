---
phase: quick-261216-anq
plan: 01
subsystem: docs
tags: [adr, adr-0029, build-logic, testkit, ci]
requires: []
provides:
  - "ADR-0033: the one owner of how CI runs the build-logic TestKit suite"
  - "ADR-0010 without the three amendments that held those decisions, citing ADR-0033 from D-20"
affects: [ADR-0010, ADR-0033, ci.yml comments, docs/tooling.md, scripts/ci headers]
actuals:
  tasks: 3
  commits: 3
plan_head_before: 4cfa74a83a0752f078d637a60b10ce1e176dfaab
plan_head_after: 4097e35e141f11e2f70e32fe02f5fdb51b8f5bde
key-files:
  created:
    - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
  modified:
    - docs/adr/0010-test-levels-as-jvm-test-suites.md
    - .planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md
key-decisions:
  - "ADR-0033 is accepted and ADR-0010 stays accepted: checkAdrs knows only whole-ADR supersession, so the partial supersession is prose in ADR-0033's More Information and in ADR-0010's update note"
  - "The memory-pressure revisit criterion is kept for the four round-robin forks of functionalTest, because no source restates it for the lanes"
requirements-completed: []
duration: 40min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-anq Plan 01: ADR-0010 follows Rule 1 of ADR-0029 Summary

**The CI execution of the build-logic TestKit suite (input skip, fixture modes, lanes, dependency caches, hang diagnostics) now lives once in ADR-0033, and ADR-0010 keeps the test levels and cites it from D-20.**

## Performance

- **Duration:** about 40 min
- **Completed:** 2026-12-16
- **Tasks:** 3 (the third produced two uncommitted files, see Deviations)
- **Files modified:** 4 (ADR-0033 created, ADR-0010 and the todo changed, this SUMMARY)

## Accomplishments

- ADR-0033 states the five parts in their current form, with the options each weighed, the Consequences, the five
  moved Confirmation bullets, the evidence, each revisit criterion once and the
  supersession of the amendment of 2026-12-01 and both amendments of 2026-12-02.
- ADR-0010 lost three amendments, five Confirmation bullets and two More Information bullets. Its D-20 bullet
  links ADR-0033, and a dated update note is its last More Information bullet.
- The todo stays pending with a dated Status note: only the Rule 2 item on `.claude/CLAUDE.md` remains.
  `.claude/CLAUDE.md` is untouched (D-01).

## Task Commits

1. **Task 1 (tracer): move the input skip, create ADR-0033 with every section** - `878a026e`
2. **Task 2: move the fixture modes, caches, lanes and hang diagnostics, finish both ADRs** - `9648f5e8`
3. **Fix inside Task 2: the lane decision claimed no CI number** - `4097e35e` (a reworded sentence of ADR-0033)

Task 3 changed `.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md` and wrote this SUMMARY. Both are
left uncommitted for the orchestrator, as the dispatch said.

## Moved rules

Base lines are those of ADR-0010 at `39501581`.

- Lines 59-67, the D-20 bullet: functional-test command, skip clause, forks, lanes: Replaced in ADR-0010 by the link; the rules are in parts 1 and 3.
- Lines 109-142, 2026-12-01 amendment: skip, three input groups, fail safe, cost: Part 1, "Which runs execute the suite".
- Lines 144-166, first 2026-12-02 amendment: why serial, two fixture modes, lock: Part 2, "How a fixture loads `build-logic`".
- Lines 168-174, read-only dependency cache with its accepted risk, fixed four: Part 4 (cache); part 3 (the fixed four of `functionalTest`).
- Lines 176-182, plugin-load guard and canary test: Part 2; evidence (308 tests, mutation) in More Information.
- Lines 184-201, local and CI measurements, `testkit-ci-speedup-gap`: More Information, "Parallel fixtures" bullets.
- Lines 203-218, TestKit home, CI dependency cache, results artifact: Part 4 (home, cache) and part 3 (artifact).
- Lines 220-232, effect of the cache, `testkit-warm-cache-no-gain`, local numbers: Part 4 (why kept); More Information (numbers).
- Lines 234-235, "Nothing else changed": Dropped: history.
- Lines 237-239, opener of the second 2026-12-02 amendment: Dropped: the five parts replace it.
- Lines 241-262, the lanes: Part 3.
- Lines 264-276, lane measurements: More Information, "The lanes" bullet.
- Lines 278-286, how the CI effect is read, reference JSON, median 393 s: More Information, "How the CI effect of the lanes is read".
- Lines 288-295, the cache correction: Part 4, current form only (single path, lock files deleted).
- Lines 297-324, four hang-diagnostics layers, probes, daemon memory limits: Part 5.
- Lines 326-339, the mise inputs: Part 1 (inputs, third group).
- Line 341, D-19 and the 30-minute timeout unchanged: Part 5 (30-minute job in the budget); D-19 by citation.
- Lines 388-401, five Confirmation bullets (inputs script, canary and guard, lane check, dump script, mise cases): ADR-0033 Confirmation, five bullets.
- Lines 464-472, two More Information bullets with revisit criteria: ADR-0033 More Information, each criterion once.

Kept in ADR-0010 unchanged: D-15 to D-22 outside the D-20 clauses, the 2026-11-28 and 2026-12-05 amendments, the
remaining Confirmation bullets, the Pros and Cons and the other More Information bullets. The two awk guards of the
plan (lines added outside D-20, the date and the update note; base lines lost outside the moved regions) print nothing.

## Places that cite ADR-0010 for a moved rule

Both `git grep` commands of the plan were rerun on the final tree. The ADR-0033 part to cite instead follows each place.
No code comment or other document was edited (D-04).

Ordinary artifacts:

- `.github/workflows/ci.yml:9` (skip) and `:205` (skip, "records the decision"): part 1.
- `.github/workflows/ci.yml:192` ("the two amendments of 2026-12-02": fixture loading and lanes): parts 2 and 3.
- `.github/workflows/ci.yml:196-198` ("same amendment of ADR-0010" for the cache and the results artifact, "second
  amendment of 2026-12-02" for the diagnostics): parts 4, 3 and 5.
- `.github/workflows/ci.yml:275` ("the two ADR-0010 amendments of 2026-12-02", lock-file deletion): part 4.
- `build-logic/build.gradle.kts:254` (measured numbers and memory): part 3 and More Information.
- `build-logic/build.gradle.kts:320` (read-only cache trade-off): part 4.
- `build-logic/build.gradle.kts:325` (TestKit home, why the read-only cache serves nothing on CI): part 4.
- `build-logic/build.gradle.kts:346` (rebalance the lanes): part 3 and the revisit criterion in More Information.
- `build-logic/src/functionalTest/resources/junit-platform.properties:2-3` (the JUnit timeout settings): part 5.
- `scripts/ci/dump-java-processes.sh:12`: part 5.
- `scripts/ci/functional-test-inputs.sh:11-12` (skip, the parallel suite, the mise comparison): parts 1 and 2.
- `docs/tooling.md:98-102` cite ADR-0010 for the skip and the lanes (part 1, part 3). Lines 102-106 restate the
  TestKit home, the dependency cache and both artifacts without a citation (parts 3, 4 and 5). Its own todo is
  `2026-12-14-make-docs-tooling-md-follow-adr-0029.md`.
- `.planning/PROJECT.md:148` (Key Decisions row of the input skip): part 1.
- `.planning/STATE.md:127` (decision log of quick task 261201-u51): part 1. Lines 295-296 are task-log rows that say
  where an earlier record went; they are history.
- `.planning/codebase/CONCERNS.md:69` (rebalance the lanes): part 3.

ADRs (records, never repointed under ADR-0029 Rule 4):

- `docs/adr/0004-gsd-configuration.md:285` (the lanes), `:287` (four forks, local times) and `:308` (the CI job, its
  skip rule and its forks "as ADR-0010 records them"): parts 3 and 1. Lines 280 and 582 cite the rules that stay.

Planning-history records: 57 files under `.planning/quick/`, `.planning/phases/`, `.planning/debug/` and
`.planning/todos/` cite ADR-0010 or its amendments of 2026-12-01 and 2026-12-02 at `39501581` (58 now, with this
item's own PLAN). Among them, `.planning/todos/completed/2026-11-30-parallelise-build-logic-testkit-suite.md` cites a
moved rule at lines 23 and 27. Records keep their citations (ADR-0029 Rule 4), and git history keeps the text they cite.

Not listed above because the cited rule stays: `.claude/CLAUDE.md:400` and `:492`, `.github/CONTRIBUTING.md:91`,
`.github/workflows/ci.yml:95` and `:126`, the test-fixtures citations in `build-logic` and the codebase map. The hits of
`amendment of 2026-12-02` in `.qodana/profiles/courses.xml`, `courses.governance.gradle.kts`, ADR-0003 and ADR-0018 cite
other ADRs.

## Current-form differences

Every value ADR-0033 states for a running mechanism was checked against `ci.yml`, `build-logic/build.gradle.kts`,
`GradleFixture.kt`, the JUnit settings file, `functional-test-inputs.sh` and `dump-java-processes.sh`. The 30-minute job,
the 22-minute step, the 18-minute watchdog (`--after 1080`), the 8-minute JUnit timeout in a separate thread with a
thread dump, the retention of 30 and 7 days, the cache path and key inputs, `install_args`, four lanes of one fork each,
`maxParallelForks = 4` for `functionalTest`, the five included-mode tests, the five plugin-load signatures and the
`aqua:mvdan/sh` and `aqua:tamasfe/taplo` job tools equal the moved text. The differences:

1. **Cache entry size.** The moved text said about 420 MB (422 MB left by one cold run). The job comment in `ci.yml`
   says about 430 MB. ADR-0033 states about 430 MB with the comment as its source and the cold local run of 422 MB.
2. **Runner Python.** The moved text said "the ubuntu-26.04 image ships Python 3.14.4". The job runs on
   `ubuntu-latest` and no file records the Python version, so ADR-0033 says only that the runner image ships Python 3
   with `tomllib`.
3. **The rate-limit wrapper.** The moved text did not name how the job starts Gradle. ADR-0033 states
   `scripts/ci/retry-on-rate-limit.sh ./gradlew :build-logic:functionalTestLanes --console=plain` as the code holds it,
   citing ADR-0016.
4. **Test counts.** The moved text counted 308 and 311 tests. ADR-0033 keeps them as dated measurements in More
   Information and states no current count.
5. **No CI number for the lanes.** The moved text said "this amendment claims no CI number for the lanes". ADR-0033
   says that the decision to run the lanes claimed none, and does not say that none exists, because this task did not
   search the planning records for one.

Revisit criteria: all six are stated once. The cache-drop criterion, which the base had twice, is stated once. "Lower
the forks to 3 or 2 when a CI run shows memory pressure" named the superseded four forks. No source restates it for the
lanes, so it is kept for the four round-robin forks of `functionalTest` (the choice the plan allows). The rebalance
criterion and the per-test timeout criterion are unchanged.

## ADR-0029 review

The three questions of the Confirmation section of ADR-0029, answered for the two ADRs. None is a verdict on clarity,
which the author alone gives.

ADR-0033:

1. Purpose in one sentence with one reason to change: yes. "How CI runs the build-logic TestKit suite"; it changes when
   the job, the lanes, the caches or the diagnostics change.
2. Every rule written only here, copied from no owner and copied by no other artifact: no, one finding. It copies no
   rule from an owner (D-19, D-20, ADR-0001 and ADR-0016 are cited), but `docs/tooling.md:102-106`, `.planning/PROJECT.md`
   and the comments listed above still restate its rules. They are the places to repoint (the section above), and the
   tooling page has its own todo.
3. Every link points to the owner of something it uses, none back to a user: yes. It links ADR-0010 (owner of D-19 and
   D-20), ADR-0001 (required checks) and ADR-0016 (mirror and rate-limit wrapper). ADR-0010 links back as a reason
   citation of a record (Rule 4), and `link-cycles` found no cycle.

ADR-0010:

1. Purpose in one sentence with one reason to change: yes, the test levels and that `check` runs every one of them. The
   amendment of 2026-11-28 (integration suite re-run in two CI jobs) and the test-fixtures rule of 2026-12-05 remain.
   The todo names neither as a second decision, so this is an observation and not a finding.
2. Every rule written only here: no, one known finding that this item does not fix: the Build Rules of
   `.claude/CLAUDE.md` copy the test-fixtures rule (the Rule 2 item, still open in the todo).
3. Every link points to the owner of something it uses: yes. It links ADR-0004 (the gate side), ADR-0001, ADR-0033
   (owner of how the functional-test job runs the suite, cited from D-20) and the upstream record UP-0007.

## Notes for the orchestrator

- **`checkAdrs` and the batch.** In this worktree `checkAdrs` exits 1 with exactly three lines: ADR-0030, ADR-0031 and
  ADR-0032 are missing. The plan's gate (the report equals those three lines) passes. On the merged batch,
  `checkAdrs` passes only when item 261216-ano creates both ADR-0030 and ADR-0031, as the batch note says, and another
  item creates ADR-0032.
- **Uncommitted artifacts.** The todo edit and this SUMMARY are not committed (dispatch constraint). Three
  commits touch only the two ADR files.
- **Out of scope, reported (D-04).** The inventory above is the list for a later task that repoints the code comments,
  `docs/tooling.md`, `.planning/PROJECT.md`, `.planning/STATE.md` and `.planning/codebase/CONCERNS.md`.
- `.github/workflows/ci.yml` and `scripts/ci/functional-test-inputs.sh` still say that ADR-0010 "records the decision".
  They are true of the history only until a later task repoints them.

## Deviations from Plan

**1. [Dispatch override] Task 3 files left uncommitted.**

- **Found during:** Task 3.
- **Issue:** the plan says to commit the todo and the SUMMARY in one commit, and the dispatch forbids committing docs
  artifacts.
- **Fix:** left both uncommitted. The commit-scope gate of Task 3 therefore sees only the two ADR files.
- **Files modified:** `.planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md`, this SUMMARY.

**2. [Rule 1 - Bug] A sentence of ADR-0033 claimed more than its source.**

- **Found during:** Task 3, while writing the differences.
- **Issue:** "No CI number for the lanes is recorded yet" asserted a fact about the whole repository.
- **Fix:** reworded to what the source says, in an extra commit.
- **Files modified:** `docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md`.
- **Commit:** `4097e35e`.

**Total deviations:** 2 (1 dispatch override, 1 auto-fixed). **Impact:** none on the decisions.

## Issues Encountered

None.

## Known Stubs

None. No code, no stubs.

## Threat Flags

None. Markdown only; ADR-0033 names environment variables and file names and no value or token.

## Verification

Gates of Tasks 1 and 2 ran on the content of the commit named; the full lint ran on `4097e35e`.

- `bash guards` (the moved-terms loops, the date, the headings, the two awk guards of Tasks 1 and 2): every count as
  expected on `4097e35e`, both awk guards print nothing. Ran on `4097e35e`.
- `mise x -- ./gradlew checkAdrs --console=plain`: exit 1, the report holds exactly the three lines for ADR-0030,
  ADR-0031 and ADR-0032 and diffs empty against them. Ran on `878a026e`, `9648f5e8` and `4097e35e`.
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  BUILD SUCCESSFUL. Ran on `878a026e`, `9648f5e8` and `4097e35e`.
- `mise x -- scripts/lint.sh editorconfig typos vale latin-script link-cycles`: 5 steps passed, link-cycles found no
  cycle (115 dependencies from 194 links between 70 artifacts). Ran on the same three commits.
- `mise x -- npx --yes prettier@3.10.2 --check .planning/todos/pending/2026-12-14-make-adr-0010-follow-adr-0029.md`:
  all matched files use Prettier code style. Ran on the working tree (the todo is uncommitted).
- `mise x -- scripts/lint.sh` (all steps): 14 steps, 13 passed, 0 failed, 1 skipped. The `eol` step skipped itself
  because the uncommitted todo edit made tracked files differ from HEAD, and the run was marked partial. With the todo
  edit set aside for one run (restored byte for byte afterwards), `mise x -- scripts/lint.sh eol` passed. Ran on
  `4097e35e`.
- The same Prettier check (`--check` only) of this SUMMARY: all matched files use Prettier code style. Ran on the working tree.
- No Kotlin or Gradle file changed, so Qodana did not run. `.claude/CLAUDE.md` is untouched.

## Self-Check: PASSED
