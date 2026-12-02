---
phase: quick-261202-egt
plan: 01
subsystem: upstream
tags: [upstream, axon-framework, kotlin, value-class, event-tag, pull-request-draft]
status: complete
requires: [UP-0004 record, maintainer answer of 2026-11-26 on AxonIQ/AxonFramework#5328 (option 1), author decision of 2026-12-02 (option A)]
provides:
  - local unpushed branch enhancement/5328/event-tag-property-access (seven [#5328] commits) in the fork clone
  - evidence logs under /Users/afanasyev/.cache/af-5328/evidence/
  - UP-0004 pull request draft section
  - REVIEW-BRIEF.md for ADR-0013 steps 5 and 6
affects: [docs/upstream/0004-tag-resolver-value-classes.md]
tech-stack:
  added: []
  patterns: [evidence logs headed by HEAD and UPSTREAM SHAs and ending in the exit status]
key-files:
  created:
    - .planning/quick/261202-egt-prepare-the-upstream-pull-request-for-up/REVIEW-BRIEF.md
    - /Users/afanasyev/.cache/af-5328/repro/Repro.kt
    - /Users/afanasyev/.cache/af-5328/commit-1-message.txt
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
    - /Users/afanasyev/.cache/af-5328/evidence/format.log
decisions:
  - "Keep the tab indentation of the 10 added Java lines in DirectlyAccessedProperty.java (34-35) and DirectPropertyAccessStrategyTest.java (48-55): both files are tab-indented throughout at the upstream base and the formatter would re-indent the whole files; author-approved exception (2026-12-02) to the plan's ADDED_LINES_REFORMATTED_JAVA=0 gate, stated in the pull request body with an offer to switch to spaces or reformat separately; the review rounds check that note"
  - "UP-0004 pull request body ends with the ADR-0013 footer alone, without a line that names the coding tool (author decision of 2026-12-01)"
metrics:
  duration: 25min
  completed: 2026-12-02
actuals:
  tokens: 4400
  tasks: 3
  commits: 1
plan_head_before: 07e89676d23207e54bf19e2fcb7768a2a432dc15
plan_head_after: 4f63a0706a8e5455c23cd826f844731953da73b7
---

# Phase quick-261202-egt Plan 01: Prepare the upstream pull request for UP-0004 Summary

The seven reviewed #5328 commits replayed with identical patches on upstream `main` `24867d5533` as the local, unpushed
branch `enhancement/5328/event-tag-property-access` (head `664a668830`), the `[#TBD]` commit reworded to `[#5328]` with
a #4995 paragraph, proven by the UP-0004 reproduction (raw UUID at the base, value class `toString()` on the branch with
`axon-kotlin`, raw UUID without it), each commit building alone, the JDK 21 verify, the JDK 25 tests and Qodana with 0
problems; plus the pull request draft appended to UP-0004 and a results-free review brief for steps 5 and 6.

`commits: 1` counts this repository only (`4f63a07`); the AxonFramework branch holds its own seven commits. Tasks 1 and
2 ran in an earlier executor run that stopped at the formatter gate; this continuation recorded the author's decision,
re-ran the clone guard and the upstream fetch check, and ran Task 3.

## Clone state (2026-12-02, after Task 3)

- Main working tree of `/Users/afanasyev/Development/AxonFramework`: on
  `enhancement/5328/tag-resolver-property-access-strategy` at `02a61bbd5f5f742b6885d33d85fa000256b25927`, clean, stash
  empty.
- Refs checksum without the new branch: `c1f88f373afaeceabdeffc2227d3a083da09df5d` (equal to the planning snapshot).
  Local branches: `bug/kotlin-property-access-strategy-npe` 671155838d, `enhancement/5326/...` 865664e406,
  `enhancement/5328/tag-resolver-property-access-strategy` 02a61bbd5f, `enhancement/5350/...` ca8f376338, `main`
  b454038200, and the new `enhancement/5328/event-tag-property-access` 664a668830.
- `refs/backup/enhancement/5328/tag-resolver-property-access-strategy` -> `02a61bbd5f` (created by the author).
- Foreign worktrees unchanged and clean: `/Users/afanasyev/.cache/af-5350/wt` (on the 5350 branch at ca8f376338),
  `/Users/afanasyev/.cache/af-5350/qodana-wt` (detached at ca8f376338), `/Users/afanasyev/.cache/af-qodana/wt`
  (detached at 02a61bbd5f). `/Users/afanasyev/.cache/af-5328/review6-todo.md` untouched (Nov 27 13:02, 3106 bytes).
- Own worktrees: `W` `/Users/afanasyev/.cache/af-5328/wt` (on the new branch, clean), `Q`
  `/Users/afanasyev/.cache/af-5328/qodana-wt` and `X` `/Users/afanasyev/.cache/af-5328/scratch-wt` (both detached at
  664a668830, `Q` clean).
- `origin` has no `enhancement/5328/*` branch; nothing was pushed.
- `upstream/main` after the fetch of 2026-12-02 and on GitHub (`ls-remote`): `24867d5533d803e8a057ee393a03da2b5269a527`,
  unchanged, so no sync rebase was needed (0 rebases in this plan).

## Branch

Base `U` = `24867d5533d803e8a057ee393a03da2b5269a527`; commits, oldest first:

1. `205a3a39b969c734a5c84e4e5166c5046ef2fce6` [#5328] Let KotlinReflectPropertyAccessStrategy defer to other strategies
   (reworded; new paragraph on why #5328 needs it and on the overlap with #4995; message in
   `/Users/afanasyev/.cache/af-5328/commit-1-message.txt`)
2. `02fe216ebe3a56a913f9be29413bedfd63f51e9e` [#5328] Make public fields of non-public types readable
3. `90304a6778e944dda747480567cb43d95c270c39` [#5328] Ignore static methods as property accessors
4. `507568a03136be58af560ec163cfe38ce12ccc0c` [#5328] Read private and value class properties in the Kotlin strategy
5. `586040f8a9e4c94687b529678ec9026faee06e44` [#5328] Read tagged fields through the PropertyAccessStrategy
6. `a54e996b191c61fa739b0243ddcc90085d7c51aa` [#5328] Verify how tagged Kotlin properties are read
7. `664a668830af35b126c0a2578af985251c6f1ce4` [#5328] Document how tagged fields and properties are read

Re-checked on 2026-12-02: combined patch-id `77488b812149376d29feee62d085b2eedd6413f7` and the checksum of the
per-commit patch-id list `f0da01c9edc57cf9378a1447a66103e41f6ba22c`, both equal to the reviewed branch.

## Step 2 search (live)

- 29 open pull requests (drafts included) listed with their files (`open-prs.json`): only #4995 touches the 17 files.
- `gh search prs` / `gh search issues` (open, and updated since 2026-11-27) for `AnnotationBasedTagResolver`,
  `KotlinReflectPropertyAccessStrategy`, `PropertyAccessStrategy`, `EventTag`, `TagResolver`, "value class": pull
  requests #4995 and #4334 (open, "Introduce a test isolation strategy based on event tags", last updated 2026-11-16,
  none of the 17 files); issues #5328, #3761, #4177, #5313, #4735. No competing change.
- #4995, re-read live on 2026-12-02: OPEN, draft, head `fcd62f6b81`, 2 comments (last 2026-11-27T01:52:09Z), 1 review,
  `updatedAt` 2026-11-27T01:52:09Z, milestone "Release 5.5.0"; diff: `propertyFor` of
  `KotlinReflectPropertyAccessStrategy` returns null, `@Nullable` return of `PropertyAccessStrategy#propertyFor`, two
  tests.
- #5328: OPEN, assigned to the author, milestone "Release 5.5.0", label "Priority 3: Could", 3 comments; `updatedAt`
  2026-11-28T01:52:07Z (no new comment).
- No upstream commit since `dabd5dccad` touches the 17 files.

## Evidence (`/Users/afanasyev/.cache/af-5328/evidence/`)

- Reproduction (`kotlinc-jvm 2.4.21`, run on Temurin 21, same-reactor classpaths):
  - `repro-base.log` (HEAD=U): `MISMATCH StudentSubscribed [Tag[key=course, value=<uuid>]]`,
    `MISMATCH StudentUnsubscribed [...]`, `exit 2`;
  - `repro-head.log`: `MATCH StudentSubscribed`, `MATCH StudentUnsubscribed`, `exit 0`;
  - `repro-head-noext.log`: two `MISMATCH` lines with the raw UUID, `exit 2`.
- `commit-1.log` .. `commit-7.log`: each `-pl common,eventsourcing,test,extensions/kotlin/kotlin,extensions/kotlin/kotlin-test -am verify -DskipTests`
  BUILD SUCCESS with checkstyle checks, `exit 0`.
- `verify-jdk21.log` (Temurin 21.0.13.1): BUILD SUCCESS, 8,087 tests, 0 failures, 0 errors, 682 skipped (Common 607,
  Conversion 191, Update 55, Messaging 5592, Modelling 576, Event Sourcing 778, Kotlin Core 96, Test Fixtures 186, Kotlin
  Test 6), `exit 0`.
- `test-jdk25.log` (Temurin 25.0.5.1): the five changed test classes, 104 tests (Uniform 5, Direct 5,
  AnnotationBasedTagResolver 44, EventTagValueClass 19, KotlinReflectPropertyAccessStrategy 31), `exit 0`.
- `format.log` (IntelliJ IDEA 2026.3, build IU-263.7307.200, `axon_code_style.xml`): `ADDED_LINES_REFORMATTED_JAVA=10`
  (tab versus space indentation only, see Deviations), `ADDED_LINES_REFORMATTED_KOTLIN=0`; two blank-line insertions next
  to added lines in `KotlinReflectPropertyAccessStrategy.kt` (after lines 138 and 280) are review notes only. The author
  decision is appended after the count lines.
- `qodana.log` (Qodana for JVM 2026.3, build QDJVM-263.8362, Community, `scoped` script, `qodana.recommended`, diff
  mode from U): `Analysis results: 0 problem detected`, `exit 0`.

## Task 3 result

- `docs/upstream/0004-tag-resolver-value-classes.md`: lines 1-197 unchanged apart from `updated: "2026-12-02"`; status
  stays `reported`; new section `### Pull request draft for AxonIQ/AxonFramework#5328 (2026-12-02)` with Target,
  Progress and Publication notes, the title line "Read `@EventTag` fields through the `PropertyAccessStrategy`", and the fenced
  body (starts with `Resolves #5328`, behaviour change for new events first, the change, the accessor rule for Java
  payloads, no Kotlin dependency in pure Java modules, the supporting commits, the #4995 overlap with both options, the
  formatting note on the tab-indented lines, verification, #3761 not covered, the ADR-0013 footer alone).
- `REVIEW-BRIEF.md`: inputs, rules, checks (including the formatting note), round types and output format, without any
  result of Tasks 1-2.

## GitHub and network calls (all read-only)

This continuation: `gh pr view 4995 -R AxonIQ/AxonFramework --json ...`, `gh pr diff 4995 -R AxonIQ/AxonFramework`,
`gh issue view 5328 -R AxonIQ/AxonFramework --json ...`, `gh pr view 4334 -R AxonIQ/AxonFramework --json ...`, 12
`gh search prs --repo AxonIQ/AxonFramework` and 12 `gh search issues --repo AxonIQ/AxonFramework` calls (the six terms,
open and updated since 2026-11-27), `git -C /Users/afanasyev/Development/AxonFramework fetch upstream main`,
`git ls-remote upstream refs/heads/main` and `git ls-remote --heads origin 'refs/heads/enhancement/5328/*'`. The calls
of the earlier run of Tasks 1-2 are the ones the plan lists (`gh pr list`, `gh pr view`, `gh pr diff`, `gh issue view`,
`gh search`). No push, no pull request, no comment, no GitHub write.

## Verification

- Task 3 verify (`/private/tmp/.../scratchpad/verify-task3.sh`, the plan's checks with the git calls run separately):
  40 of 40 checks passed (prefix of the old blob, `updated`, status, heading, fences, prettier-ignore, title, first and
  last body line, paragraph 2 words, body terms, no internal references, ASCII, no bare at-sign, notes, brief inputs, no
  leaked results).
- `mise x -- vale --no-global --config .vale.ini docs/upstream/0004-tag-resolver-value-classes.md`: 0 errors, 0
  warnings, 0 suggestions.
- `mise x -- typos --isolated --config _typos.toml --force-exclude <record> <brief>`: exit 0.
- `mise x -- editorconfig-checker <record> <brief>`: exit 0.
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`: BUILD SUCCESSFUL.
- Pre-commit hook (format, gitleaks, reuse, typos, Vale): all passed.
- Commit `4f63a07` touches exactly the record and the brief.
- Clone guard of Tasks 1-2 re-run on 2026-12-02 as separate read-only git calls: all holds (see Clone state);
  combined and per-commit patch-ids unchanged. The Task 2 verify's formatter check (`ADDED_LINES_REFORMATTED_JAVA=0` as
  the second-to-last line) does not hold by design: the count is 10 under the author-approved exception and the decision
  text follows the count lines.
- No Kotlin or Gradle file changed in this repository, so no Qodana run of this repository was needed.

## Deviations from Plan

1. **[Author action] Backup ref created by the author.** The sandbox refused the executor's create-only
   `git update-ref` in the clone; the author created
   `refs/backup/enhancement/5328/tag-resolver-property-access-strategy` at `02a61bbd5f` by hand. Recorded in the
   Progress note of the record.
2. **[Author-approved exception] Formatter gate `ADDED_LINES_REFORMATTED_JAVA=0`.** The formatter reformats 10 added
   Java lines (`DirectlyAccessedProperty.java` 34-35, `DirectPropertyAccessStrategyTest.java` 48-55) whose only
   difference from its output is tab versus four-space indentation (`diff -w` empty); both files are tab-indented
   throughout at the upstream base (18 and 45 tab-indented lines, 0 space-indented), and the formatter would re-indent
   the whole files. Author decision of 2026-12-02: keep the tabs, no code change; the decision is appended to
   `format.log`; the pull request body carries a neutral formatting note offering to switch the lines to spaces or to
   reformat the files in a separate change; `REVIEW-BRIEF.md` asks the reviewers to check that note.
3. **[Rule 3 - Blocking] Plan commit ledger not written.** The sandbox refused writing
   `gsd-plan-head-before-261202-egt-01` under the worktree's git directory; `plan_head_before` is the known dispatch
   base `07e89676d2`, and `commits: 1` was measured with `git rev-list --count`.
4. **Verify commands split.** The plan's verify scripts mix git with pipes and `&&`; the sandbox refuses those, so the
   git calls ran alone and their outputs fed a git-free check script, as the plan's hard limits allow.

## Flags for the orchestrator

- ADR-0013 steps 5 and 6 are still to run: fresh agents with `REVIEW-BRIEF.md`, review rounds until no major finding,
  a control review, then a final sync and a final review that also checks the text against the code.
- The review rounds must check the formatting note (author-approved tab exception).
- The body ends with the ADR-0013 footer alone.
- The branch `enhancement/5328/event-tag-property-access` is a new local name (the author may rename it before the
  push) with no upstream tracking, so step 7 pushes with an explicit target. `enhancement/5328/tag-resolver-property-access-strategy`
  and the backup ref keep the reviewed state; the worktrees `W`, `Q` and `X` stay for steps 5-7.
- Step 7 (push, pull request) only after the author approves the final diff and text.

## Self-Check: PASSED

- FOUND: docs/upstream/0004-tag-resolver-value-classes.md (draft section present)
- FOUND: .planning/quick/261202-egt-prepare-the-upstream-pull-request-for-up/REVIEW-BRIEF.md
- FOUND: /Users/afanasyev/.cache/af-5328/repro/Repro.kt, /Users/afanasyev/.cache/af-5328/commit-1-message.txt
- FOUND: commit 4f63a07 in this repository; branch head 664a668830 in the clone
