---
phase: quick-261206-d7h
plan: 01
subsystem: governance
tags: [upstream-records, adr-0013, checkUpstreamRecords, build-logic, search-first]
requires: []
provides:
  - "Prior reports section in the 18 upstream records past open"
  - "checkUpstreamRecords rule: Prior reports required for every status but open, empty section rejected"
  - "ADR-0013 amendment of 2026-12-06: search first for every upstream publication, with the publication checklist"
affects: [docs/upstream, docs/adr/0013-upstream-records-and-workaround-markers.md, docs/templates, build-logic]
tech-stack:
  added: []
  patterns: ["a section rule keyed on the record status inside RecordBody.check"]
key-files:
  created: []
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheckFunctionalTest.kt
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/templates/upstream-record.md
    - docs/templates/upstream-issue.md
    - docs/upstream/0001-decision-capture-extension-point.md
    - docs/upstream/0002-conflict-diagnosis-completion-exception.md
    - docs/upstream/0003-remote-conflict-classification.md
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/upstream/0005-target-entity-id-value-classes.md
    - docs/upstream/0006-empty-platform-token.md
    - docs/upstream/0007-shared-testcontainer-latest-image.md
    - docs/upstream/0008-precompiled-plugin-typed-accessors.md
    - docs/upstream/0009-libzip-missing-provenance.md
    - docs/upstream/0012-docker-containerd-platform-export.md
    - docs/upstream/0013-axon-server-dcb-context-flag.md
    - docs/upstream/0014-entity-creator-without-events.md
    - docs/upstream/0016-detekt-compiler-plugins.md
    - docs/upstream/0017-detekt-precompiled-script-plugins.md
    - docs/upstream/0018-command-execution-exception-nullable-cause.md
    - docs/upstream/0019-mise-http-618-checksum-mismatch.md
    - docs/upstream/0020-record-component-tag-resolved-twice.md
    - docs/upstream/0021-stacked-message-stream-lost-callback.md
    - .planning/todos/completed/2026-12-06-amend-adr-0013-with-search-first-for-every-upstream-publicat.md (moved from pending)
decisions:
  - "AD-1 to AD-4 (author) and PD-1 to PD-8 (planner) applied as planned; see Decisions"
metrics:
  duration: "about 45 minutes"
  completed: "2026-12-06"
status: complete
actuals:
  tokens: 14400
  tasks: 3
  commits: 3
plan_head_before: 98a137d1c75e83e2c99d071cfa6996917e152ebe
plan_head_after: 1236d36808f398edf66e818aa8dc061575177a47
---

# Phase quick-261206-d7h Plan 01: Search first for every upstream publication, with a checked Prior reports section Summary

"Search first" is now the ADR-0013 rule for every upstream publication, and its trace is a section that `checkUpstreamRecords` requires in every record past `open`, backed by 18 evidence-only backfilled sections and a TestKit probe that failed before the rule.

## What was built

- **Task 1, commit `aaa9bae`.** One `## Prior reports` section in each of the 18 records past `open` (14 `reported`, 3 `fixed-upstream`, 1 `workaround-removed`), placed directly before `## Upstream issue draft` (at the end of UP-0005, which has no draft). `updated` is `"2026-12-06"` in each; no status, other front matter value or existing body line changed; UP-0010, UP-0011 and UP-0015 are untouched.
- **Task 2, commit `cb9685e`.** `RecordBody.check` takes the status that requires the section (`null` for `open` or an invalid status) and a private `checkPriorReports` reports a missing section at `front.bodyStartLine` (naming the status) and an empty one at its heading, whatever the status. `STATUS_OPEN` constant added; class KDoc lists the section. The functional test has the new case and `record()` now defaults to `SECTIONS + PRIOR_REPORTS`.
- **Task 3, commit `1236d36`.** ADR-0013 dated 2026-12-06 with the `Amendment of 2026-12-06 (author decision)` block (search rule, record requirement, link and add instead of a duplicate, checklist, case in point #4995, backfill note); step 2 refers to it; Records, Lifecycle, Confirmation and More Information updated. `docs/templates/upstream-record.md` has the section and its guidance; `docs/templates/upstream-issue.md` the search first and the checklist; the todo is in `.planning/todos/completed/`.

## Red run of Task 2

With the new test and the `record()` helper change but the unchanged check:

```
UpstreamRecordCheckFunctionalTest > a record past open needs a non-empty Prior reports section while an open record may omit it() FAILED
    org.gradle.testkit.runner.UnexpectedBuildSuccess at UpstreamRecordCheckFunctionalTest.kt:39

29 tests completed, 1 failed
```

The 28 other tests passed. After the rule: `BUILD SUCCESSFUL`, all 29 tests green.

## Task 1 evidence log

Sources are the three that AD-3 allows: the record (`R`), its git history (`H`: `git log -p -- docs/upstream/`, grepped for search terms over every revision of every record) and its linked upstream threads (`T`, read only: `gh issue view`, `gh pr view`, `gh api` GET, public Discourse JSON). `H` found no search text in any record that is not also in the current text, except for the Phase 2 wording changes of UP-0006 and UP-0011 (same sentences), so it added nothing beyond `R`. Line numbers are those of the records at HEAD before the backfill.

| Record | Status | Evidence | Verdict |
|---|---|---|---|
| UP-0001 | reported | R: no search terms anywhere (grep hits only status lines at 111, 135 and "Related products" at 144); H: none; T: #5326 body and comments, PR #5338 body and comments contain no search statement | none recorded; fixed sentence |
| UP-0002 | reported | R:71-73 names closed related AxonIQ/axoniq-framework#299 and says it is not a duplicate (H first revision, same text); T: #5327 has one maintainer comment, no search statement; #299 opened by another user 2026-07-29, closed | partly recorded: outcome of a related-report check, where/queries/day not recorded |
| UP-0003 | reported | R:331-333 queries of 2026-11-29 (listed as the ones to re-run; results of that run not recorded) and R:357-370 searches of 2026-11-30 with hits per term; R:330-331 the separate issue withdrawn unpublished, findings go to #811 as a comment; H: first appears in Phase 03 commit d1cfa67; T: #811 body has no search statement | issue: none recorded; 2026-11-29 queries and 2026-11-30 full results recorded |
| UP-0004 | reported | R:101-104 maintainer note on possible duplicate of #3761 (T: comment 2026-11-23 by the maintainer); R:134-146 #4995 "came to light" during review 2026-11-27, comment posted; R:210-222 step-2 search 2026-12-02 with queries and hits; PR #5374 body states the overlap (T); H: 93bdc63 and d1cfa67 | issue: none recorded; PR: search of 2026-12-02 recorded |
| UP-0005 | reported | R:25-26 existing #3761 (opened 2025-10-08 by the maintainer, T), comment not published (T: no comment by the author on #3761); H: none | none recorded; fixed sentence plus facts |
| UP-0006 | reported | R:100-103 forum search 2026-11-23, no report found, one different topic; queries not recorded; T: topic 6851 first post has no search statement, one staff reply | search stated (date, place, result), queries not recorded |
| UP-0007 | reported | R:41-43 related open #221 (T: opened 2026-07-07 by another user) not a duplicate; H first revision (9ae2d94) same text; T: #812 body and maintainer comment, no search statement | partly recorded: outcome of a related-report check, where/queries/day not recorded |
| UP-0008 | reported | R:47 and R:72-74 existing gradle/gradle#15383 (T: opened 2020-12-01 by another user); H: none | none recorded; fixed sentence plus facts |
| UP-0009 | reported | R:70-72 existing yarnpkg/berry#7182 (T: opened 2026-06-08 by another user); H: none | none recorded; fixed sentence plus facts |
| UP-0012 | workaround-removed | R:30-31 and R:104-106 moby/moby#52193 (T: opened 2026-03-19, closed) and docker/cli#6457 (T: opened 2025-09-18, closed); H: none | none recorded; fixed sentence plus facts |
| UP-0013 | reported | R:69-72 forum search 2026-11-25 for `dcbContext`, one earlier mention (topic 6177, 2025-10-21), linked from the new topic; T: topic 6853 first post and one staff reply; H: 9ae2d94 and 5d73cf9 same text | search stated (date, place, query, result) |
| UP-0014 | reported | R:60, R:91 and R:107 existing PR #5124 (T: opened 2026-10-07 by another user), supporting comment drafted, not published; H: none | none recorded; fixed sentence plus facts |
| UP-0016 | reported | R:55 and R:103-105 existing detekt/detekt#7531 (T: opened 2024-08-10 by another user); H: none | none recorded; fixed sentence plus facts |
| UP-0017 | reported | R:43 and R:66-68 existing detekt/detekt#5501 (T: opened 2022-11-03 by another user); H: none | none recorded; fixed sentence plus facts |
| UP-0018 | fixed-upstream | R:155-159 step 2 states the 2026-11-29 hit #5208 (queries not recorded, whether before the issue not recorded) and R:282-289 the search of 2026-12-01 with queries and hits; R:60-72 research of 2026-11-29; T: PR #5359 body names #5208; H: 667e052 and d1cfa67 | issue: partly recorded; PR: search of 2026-12-01 recorded |
| UP-0019 | fixed-upstream | R:104-105 and R:68-70 existing jdx/mise#16284 (T: opened 2026-11-30 by another user, closed) and PR #16283; H: cde1590 commit message names both without a search; none recorded | none recorded; fixed sentence plus facts |
| UP-0020 | reported | R:241-250 duplicate search of 2026-12-04, queries and hits; T: #5372 body has no search statement of its own; H: 93bdc63 | search stated in full |
| UP-0021 | fixed-upstream | R:236-239 upstream PRs #5322 (T: by a maintainer, opened 2026-11-21, merged 2026-11-23) and #5330; R:the draft section: nothing published (author decision 2026-12-05); H: none | none recorded; fixed sentence plus facts |

No search, query or date was added that the three sources do not show; no search was run (PD-5). The only reads were the upstream GET requests of the log above.

## Decisions

Author decisions applied as locked: AD-1 (amendment of 2026-12-06 in Publication, ADR date 2026-12-06, step 2 refers to it), AD-2 (the check and its failing-first probe), AD-3 (18 honest sections, template, KDoc; no README lists the sections, so none changed), AD-4 (todo moved with `git mv`; STATE.md not edited).

Planner decisions followed: PD-1 (records, then check, then ADR and templates, so each commit passes `check`), PD-2 (placement before `## Upstream issue draft`), PD-3 (an existing empty section fails in any status), PD-4 (fixed sentence "No search for an existing report was recorded at the time." when no source shows a search; partial evidence names the missing parts as "not recorded"), PD-5 (no new searches), PD-6 (`updated` set to 2026-12-06 in each backfilled record), PD-7 (open records untouched), PD-8 (issue template header comment extended).

Execution choices inside the plan: the records that report through someone else's existing issue start with the fixed sentence and then state which report the record links, because the sources show the link but not the search; UP-0002 and UP-0007, whose text shows the outcome of a related-report check, use the "not recorded" form instead.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] detekt `LongMethod` on the new test**
- **Found during:** Task 2, `:build-logic:check` (`detektFunctionalTest`)
- **Issue:** the test body was 67 lines against the limit of 60.
- **Fix:** extracted the private helper `GradleFixture.withoutPriorReports` (and the `NUMBER_DIGITS` constant) in the test class; behaviour unchanged, the test still failed on the unchanged check and passes with the rule.
- **Files modified:** `UpstreamRecordCheckFunctionalTest.kt`
- **Commit:** `cb9685e`

**2. [Rule 1 - Bug] Vale `Google.Ranges` warning in UP-0006**
- **Found during:** Task 1, vale run
- **Issue:** "between 2026-11-23 and the posting" in the new section.
- **Fix:** reworded to "no further search of the forum before the posting".
- **Commit:** `aaa9bae`

Otherwise none: the plan was executed as written.

## Governed file

`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt` is a governed path (ADR-0015, `governance/governed-paths.txt`). It was edited with the file tools only. The pull request needs the `governance-approved` label, and the orchestrator shows its diff (`git diff HEAD...<branch>`) before the merge prompt. No suppression, baseline or exclusion was added to either build-logic file.

## Verification

Commands run from the worktree through `mise x --` with `--console=plain`; "on `aaa9bae`" means the content of Task 1, "on `cb9685e`" Task 2, "on `1236d36`" the final HEAD.

- `bash <scratch>/check-prior-reports.sh <worktree>` (the first automated check of Task 1 as a script): `bad=0`, exit 0, on `aaa9bae`.
- The three Task 1 guard diffs (`status:` lines changed: 0; removed lines other than `updated:`: 0; open records edited: none): all 0, before the commit.
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`: BUILD SUCCESSFUL, on `aaa9bae`.
- `mise x -- editorconfig-checker`, `typos --isolated --config _typos.toml --force-exclude docs/upstream/*.md`, `vale --no-global --config .vale.ini docs/upstream/*.md`: exit 0, 0 errors 0 warnings 0 suggestions in 21 files, on `aaa9bae`.
- `mise x -- ./gradlew :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.governance.UpstreamRecordCheckFunctionalTest'`: red before the rule (1 of 29 failed, `UnexpectedBuildSuccess`), BUILD SUCCESSFUL after, on `cb9685e`.
- `mise x -- ./gradlew checkUpstreamRecords` and again with `--rerun`: BUILD SUCCESSFUL, the real records pass the rule, on `cb9685e`.
- `grep -c 'Prior reports' UpstreamRecordCheck.kt` is 4 (needed 2 or more); suppression count over both build-logic files is 0, on `cb9685e`.
- `mise x -- ./gradlew :build-logic:check`: first run failed on `:build-logic:detektFunctionalTest` (LongMethod, fixed, see Deviations); after the fix BUILD SUCCESSFUL in 2m 29s with `functionalTestLane1` to `functionalTestLane4` executed, on `cb9685e`.
- `mise x -- ./gradlew build`: BUILD SUCCESSFUL in 2m (305 tasks), on `cb9685e`; again BUILD SUCCESSFUL on `1236d36` (the Kotlin inputs are unchanged since `cb9685e`, so only the root governance tasks re-ran).
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest`: BUILD SUCCESSFUL, on `cb9685e`.
- `mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest`: BUILD SUCCESSFUL, on `1236d36` content (before the commit).
- `mise x -- editorconfig-checker` and `mise x -- reuse lint` (1054 of 1054 files with licence information): exit 0, on `1236d36`.
- `typos --isolated --config _typos.toml --force-exclude` over `git ls-files` and `vale --no-global --config .vale.ini` over the 67 tracked Markdown files: exit 0, 0 errors 0 warnings 0 suggestions, on `1236d36`.
- Task 3 greps: `^Amendment of 2026-12-06` 1, ADR date line 1, step 2 refers to the amendment (1) and no longer holds `4995` (0), `4995` in the ADR 2, Confirmation names Prior reports (2), More Information names `261206-d7h` (1), `scripts/adr/shape-check.sh` ends `shape: FAIL (4)` as before, template heading count 1, issue template comment mentions search (2), todo in `completed/` and gone from `pending/`: all as expected, on `1236d36`.
- CI Lint steps: `mise x -- actionlint` exit 0; `zizmor --no-progress .github/workflows .github/actions` with a read-only token: no findings (5 ignored, 6 suppressed); `shellcheck` over `git ls-files '*.sh'` exit 0; renormalisation check (copied index, `git add --renormalize .`, `git diff --cached --exit-code --stat`) exit 0, on `1236d36`.
- `QODANA_WORK_DIR=$HOME/.cache/axon5-dcb-courses/qodana-agent-d7h scripts/qodana.sh`: exit 0, "Analysis results: 0 problem detected", no baseline, analysed the committed HEAD `1236d36`.

## Known Stubs

None.

## Threat Flags

None. The change reads public upstream threads (GET only), edits Markdown, an ADR, two templates and a build-logic check, and adds no endpoint, auth path or file access at a trust boundary.

## Self-Check: PASSED

- Commits `aaa9bae`, `cb9685e` and `1236d36` are ancestors of HEAD; `git rev-list --count 98a137d..HEAD` is 3.
- The two build-logic files, both templates, the amended ADR, the 18 records and the moved todo exist; the only untracked file is this SUMMARY, which the orchestrator commits.
