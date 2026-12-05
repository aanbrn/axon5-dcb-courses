---
phase: quick-261204-njn
plan: 01
subsystem: upstream-records
tags: [upstream, UP-0020, issue-draft, axon-framework, event-tag]
requires: []
provides:
  - "UP-0020 issue draft whose Wanted Behaviour proposes one approach: resolve a tagged record component as one unit"
affects: [UP-0020, UPS-03 publication decision]
actuals:
  tokens: 2000
  tasks: 1
  commits: 1
plan_head_before: 18ae2b1e7b65fa929064d1d9acfc3aaaf84d39a8
plan_head_after: c856538fc269a36ae9096c9d2f18aa24d7e12bc2
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified:
    - docs/upstream/0020-record-component-tag-resolved-twice.md
key-decisions:
  - "Wanted Behaviour proposes one approach (AD-1..AD-5) and asks the maintainers whether they agree; no pull request is offered and no figure or build claim is made"
requirements-completed: [UPS-01, UPS-03]
duration: 12min
completed: 2026-12-04
status: complete
---

# Phase quick-261204-njn Plan 01: Rewrite Wanted Behaviour of the UP-0020 issue draft Summary

**The UP-0020 issue draft now proposes one coherent approach, resolving a tagged record component as one unit (add `RECORD_COMPONENT`, walk `getRecordComponents()` once, read through the accessor), instead of three alternatives, and names the `UpperCased` behaviour change for the maintainers to judge.**

## Performance

- **Duration:** about 12 min
- **Started:** 2026-12-04T10:02:00Z
- **Completed:** 2026-12-04T10:14:00Z
- **Tasks:** 1
- **Files modified:** 1

## Accomplishments

- Replaced the Wanted Behaviour section of the four-backtick issue block with the lead-in "Resolve a tagged record component as one unit:", a four-item list, a paragraph on the target alone, a paragraph on the behaviour change, the question, the Kotlin `@JvmRecord` line and the #5328 line.
- Aligned the two record places that referred to the alternatives: the lead-in of the longer-probe paragraph, and a new "Revised again on 2026-12-04" paragraph after the review paragraph that records the author's decision.
- Everything else (Title, the other three issue sections, reproducer and output, Symptom, Root cause, Workaround, Removal criteria, How to verify removal, front matter) is byte-identical to commit 4fdda96, as the verify proves.

## Mapping of AD-1..AD-5 to the section

- AD-1: list item 1 (`RECORD_COMPONENT` added to the targets of `@EventTag` and `@EventTags`, annotation present where written, visible to reflection over record components).
- AD-2: list item 2 (walk `Class.getRecordComponents()` once, cached per payload type; tag keys from the component, its field and its accessor; no separate field and accessor members; custom meta-annotated annotations without the target keep working through field and accessor; other tagged methods and non-records as today).
- AD-3: list item 3 (value read once through the accessor, the public contract of a record component).
- AD-4: list item 4 (failing read reported as `record component: courseId` instead of `field: courseId` or `method: courseId`).
- AD-5: the paragraph "Adding `RECORD_COMPONENT` alone does not remove the duplicate..." (FIELD and METHOD must stay; probe fact on the local annotation), the paragraph "This changes the result for one kind of record..." (`UpperCased`: `c-1` and `C-1` today, only `C-1` under the proposal; argued as a correction; named as a behaviour change), and the question "Do you agree with this approach, including that change?". The section has no figure, no build or timing claim and no code-contribution offer.

## Task Commits

1. **Task 1: Rewrite Wanted Behaviour of the UP-0020 issue draft as one coherent proposal and align the record** - `c856538` (docs)

**Plan metadata:** not committed here (SUMMARY, STATE and PLAN are committed by the orchestrator).

## Files Created/Modified

- `docs/upstream/0020-record-component-tag-resolved-twice.md` - new Wanted Behaviour section, rewritten longer-probe lead-in, new dated paragraph (36 insertions, 20 deletions).

## Decisions Made

None beyond the author's locked decision of 2026-12-04; the section text follows Step B of the plan word for word, with only the line breaks chosen (hand-wrapped at 120 columns). No Vale vocabulary entry was needed.

## Deviations from Plan

None - plan executed exactly as written.

## Verification

Run from the worktree root on commit `c856538` as `bash /private/tmp/claude-501/s/966244388832/scratchpad/njn/verify.sh` (the verify command copied verbatim from the plan; output in `verify-out.txt` in the same directory):

- Content gates: `CONTENT OK` (clone snapshot unchanged, no file newer than the Step A marker under the scratch checkout and the local Maven axonframework group, peeled tag and upstream source lines as expected, count of the author's upstream issues and pull requests since 2026-12-04 equals the Step A count of 0, reproducer and output blocks equal the mdx files, all pinned phrases of AD-1..AD-5, all keep-list gates).
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`: `BUILD SUCCESSFUL`.
- Vale: 0 errors, 0 warnings; typos and editorconfig-checker: pass.
- Commit subject gate and clean `git status --short`: pass.
- Final line: `ALL OK`.
- The pre-commit hook (format, gitleaks, reuse, typos, vale) passed on the commit and was not bypassed.
- No Kotlin or Gradle file changed, so no Qodana run (`verify-touched-modules`: a file outside every module is verified by `checkUpstreamRecords`, `spotlessCheck` and the CI lint steps).

Nothing was posted to GitHub (only the read-only search ran), nothing was pushed, the upstream clone and the scratch checkout are unchanged, nothing was written to the local Maven repository, and no probe, benchmark or Maven run took place. The author reads the final text next and decides on posting (ADR-0013 Publication).

## Known Stubs

None.

## Issues Encountered

None. The worktree sandbox refused compound commands that mix git with chains, so the verify ran as a script file and the plan extraction used a small Perl script in the scratchpad (the 261204-lnm and 261204-mdx precedent).

## Self-Check: PASSED

- `docs/upstream/0020-record-component-tag-resolved-twice.md` exists and carries `Revised again on 2026-12-04`.
- Commit `c856538` is an ancestor of HEAD; `git rev-list --count 18ae2b1..HEAD` is 1.
