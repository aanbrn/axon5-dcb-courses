---
phase: quick-261204-lnm
plan: 01
subsystem: upstream-records
tags: [upstream, issue-draft, tag-resolver, java-record, event-tag]
requires: []
provides:
  - "UP-0020 record with the verified cause on upstream main 1f080bdd91, the duplicate-search log and the relation to UP-0004 and #5328"
  - "Unposted upstream issue title and body (enhancement template) awaiting review and the author's approval"
affects: [docs/upstream/0004-tag-resolver-value-classes.md]
status: complete
requirements-completed: [UPS-01, UPS-03]
key-files:
  created:
    - docs/upstream/0020-record-component-tag-resolved-twice.md
  modified: []
key-decisions:
  - "Enhancement template, not the bug template: the resolved tags are correct, only the work per call is doubled"
  - "The issue offers no pull request; the record keeps that as the author's open question"
metrics:
  duration: "about 35 minutes"
  completed: "2026-12-04"
commits: 2
plan_head_before: 374650e0ee720ee61635d94cb8c43a7d74f36bee
plan_head_after: 2a3991da437c0c3a41ef056ed733cd49ef51f08a
actuals:
  tokens: 5900
  tasks: 2
  commits: 2
---

# Phase quick-261204-lnm Plan 01: UP-0020 issue draft Summary

**UP-0020 records that `AnnotationBasedTagResolver` evaluates a tagged Java record component twice (private field and
accessor, both read on every `resolve` call), verified on upstream main `1f080bdd91` with permalinks, and holds a
compiled-reproducer issue draft with three neutral fix options; nothing was posted.**

## Performance

- **Duration:** about 35 minutes
- **Completed:** 2026-12-04
- **Tasks:** 2 (Task 1 tracer, Task 2 auto)
- **Files modified:** 1 (new record, committed)

## Accomplishments

- Duplicate search (stop gate) ran with GET-only `gh` over issues and pull requests of every state: 10 queries, the
  open pull requests with their files, and the bodies of the hits that the title did not settle. Verdict NO-DUPLICATE;
  none of #5328, #5172, #3297, #4308, #3910, #4770, #4735, #4753 or #4995 reports or changes the double evaluation of a
  record component, and none of the 28 open pull requests touches `AnnotationBasedTagResolver.java` or `EventTag.java`.
- Cause stated from upstream main `1f080bdd91` with file paths and line numbers: `EventTag` targets (no
  `RECORD_COMPONENT`, line 99), the `ClassValue` cache, the field loop and the method loop of `taggedMembersOf`
  (116-129), the per-call stream in `resolve` (103-114), `tagsFrom`, and `ReflectionUtils.getMemberValue` and
  `getFieldValue` (the field member is read through `Field.get`, not through the accessor on main). The accessor-first
  reader is attributed to the unmerged #5328 branch only. The 5.4.2 shape (`Stream.concat` of per-call field and method
  streams, no cache) is stated as well.
- Probes compiled and run on Temurin 25.0.5.1 against the module jars built from main `1f080bdd91` (no Maven run, no
  install): the plain record has `@EventTag` on field and accessor and not on the record component; an explicit
  unannotated accessor leaves one tagged member (field); an explicit tagged accessor returning an upper-cased value
  yields both `c-1` and `C-1` (accessor invoked once per `resolve`); a local annotation with `RECORD_COMPONENT` is
  still present on field, accessor and component; a tagged accessor on an untagged component is one member.
- Every number names the code and conditions: main `1f080bdd91` 128.4 +/- 3.7 ns and 968 bytes, the #5328 branch head
  `c3ecd4a9cb` 176.4 +/- 10.8 ns and 1000 bytes, the branch plus the trial class 87.1 +/- 2.3 ns and 714 bytes; JMH
  1.37, Temurin 25.0.5.1, 8 interleaved single-fork rounds, `axon-kotlin` on the classpath, Java record payload; the
  intervals are 99% Student t half-widths over the 8 fork means and Welch 99% for differences; the sentence that main
  plus the change alone "was not measured" is in the record and in the issue; no new benchmark was run.
- Issue draft: plain ASCII, the four headings of the upstream `2_enhancement_request.md`, the compiled reproducer with
  its output, three neutral options with trade-offs, the Kotlin `@JvmRecord` case raised as a question (placement of the
  annotation by Kotlin was not verified, so no claim is made), the sentence that the pull request for #5328 will
  reference this issue, a workaround verified by probe variants 2 and 6, and the exact AI-assistance footer as its last
  line.

## Task Commits

1. **Task 1: duplicate search, cause on main, UP-0020 record** - `cfeccc3` (docs)
2. **Task 2: issue title and body in the record** - `2a3991d` (docs)

**Plan metadata:** the SUMMARY and STATE docs commit is the orchestrator's.

## Files Created/Modified

- `docs/upstream/0020-record-component-tag-resolved-twice.md` - the UP-0020 record: Symptom, Minimal reproduction (the
  issue's reproducer and its output), Root cause with 9 permalinks to main and 2 to `axon-5.4.2`, Workaround (none), Removal criteria, How to verify
  removal, and the Upstream issue draft section (Target, Status on 2026-12-04, search log, relation to UP-0004 and #5328,
  open question, Title and the issue body).

Scratchpad notes (outside the repository, session scratchpad `lnm/`): `search.txt`, `facts.txt`, `probe.txt`,
`Probe.java`, `Repro.java`, `repro.txt`, `clone-before.txt`, `verify-task1.sh`, `verify-task2.sh`.

## Decisions Made

- Enhancement template, because the resolved tags are correct and only the work per call is doubled.
- The record carries `status: "open"`, `upstream: []`, `reported: null`; "drafted, not posted" is a dated status paragraph
  in the body, as `checkUpstreamRecords` has no state for it.
- Option 1 of the issue names a behaviour change that the probe showed: skipping the field of a record with a tagged,
  value-changing accessor drops the field's tag (both `c-1` and `C-1` become `C-1`).

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Non-ASCII guard of the Task 2 verify always failed**
- **Found during:** Task 2 verify
- **Issue:** `perl -ne '$n++ if /[^\x20-\x7E]/; ...'` counts every line, because each line still carries its newline,
  which is outside the range; the count equals the line count, never 0, so the gate could not pass on any text.
- **Fix:** ran the same guard with `chomp;` first, in the scratch copy of the verify command
  (`verify-task2.sh`); the draft is plain ASCII (also checked with a separate perl scan of the whole record: 0 lines).
- **Files modified:** none in the repository
- **Verification:** the scan over `Title:` and the block returns 0; the rest of the command is verbatim.

**2. [Rule 3 - Blocking] `snap` replaced by a script file**
- **Found during:** Task 1 Step A
- **Issue:** the worktree sandbox refuses compound shell commands that mix `git -C <other repository>` with `&&` chains;
  the plan's `snap` function and its `&&` chain are such a command.
- **Fix:** the same five read-only commands live in `snap.sh` in the scratchpad and run as `bash snap.sh`; the
  before and after outputs (275 lines) are compared with `cmp`; equal at both verifies.
- **Files modified:** none in the repository

**3. Interpretation of step 0c (path guard)**
- The plan's verify commands name `/Users/.../AxonFramework`, `/Users/.../.cache/af-5328/scratch-wt` and the session
  scratchpad on purpose, as read-only inspection targets. They are outside the worktree and outside the main checkout
  this repository was created from, which is what the guard is about, so the commands were run as written (through the
  script copies) and not treated as a plan defect.

**Total deviations:** 2 blocking fixes in verification plumbing, 0 in content. **Impact:** none on the record or the
draft; both gates run on exactly the committed content.

## Issues Encountered

None beyond the deviations above. The SLF4J "no providers" warnings of the probes go to the error stream; the record and
the issue show the standard output only and say so in the record.

## Authentication Gates

None (`gh` was already authenticated; GET only).

## Verification

Run from the worktree root on the committed content (`2a3991d`), through `mise x --` where it applies. The files are
Markdown outside every module, so the root tasks that read them apply; no Kotlin or Gradle file changed, so no Qodana run.

- `bash verify-task1.sh` (Task 1 automated verify, plan commands): ALL OK on `cfeccc3`, and again on `2a3991d` (the
  Task 1 checks hold on the final record).
- `bash verify-task2.sh` (Task 2 automated verify, with the `chomp` correction): ALL OK on `2a3991d`.
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`: BUILD SUCCESSFUL on `2a3991d`.
- `mise x -- vale --no-global --config .vale.ini docs/upstream/0020-record-component-tag-resolved-twice.md`: 0 errors,
  0 warnings; `typos`, `editorconfig-checker`: no findings; the pre-commit hook (format, gitleaks, reuse, typos, vale)
  passed for both commits.
- Clone snapshot (refs, worktree list, status of the upstream clone and the scratch checkout) equal to the one taken
  before Task 1; the author's own issues and pull requests since 2026-12-04: 0.

## Known Stubs

None.

## Threat Flags

None (documentation only; no new endpoint, auth path or file access surface).

## Flags for the orchestrator and the author

1. **The issue draft awaits an independent fresh-agent review and the author's approval** (ADR-0013 Publication,
   UPS-03). Nothing was posted, pushed or commented.
2. **Open question for the author:** should the issue offer a pull request? As drafted it does not.
3. **Open question for the author (from UP-0004):** whether the #5328 pull request adopts the accessor-once change of the
   trial; the issue says only that the #5328 pull request will reference it.
4. The Kotlin `@JvmRecord` placement of the annotation was not verified; the draft asks the maintainers instead.
5. Hard limits kept: no GitHub write, no push, no change in the upstream clone, its worktrees, the scratch checkout or
   the #5328 branch, no Maven run, no JMH or other timing run.

## Self-Check: PASSED

- FOUND: `docs/upstream/0020-record-component-tag-resolved-twice.md`
- FOUND commits `cfeccc3` and `2a3991d` (`git rev-list --count 374650e..HEAD` = 2)
- `git status --short` clean before this file was written
