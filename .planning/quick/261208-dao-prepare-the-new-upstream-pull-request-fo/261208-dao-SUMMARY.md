---
phase: quick-261208-dao
plan: 01
subsystem: upstream-records
tags: [upstream, axon, kotlin, tag-resolver, coderabbit]
status: complete
requires:
  - phase: quick-261208-dao Task 1
    provides: handoff bundle (handoff.md, pr-title.txt, pr-body.md, close-5374.md) at 0ab8ac8
provides:
  - UP-0004 records the maintainer reply of 2026-12-07, the author decision of 2026-12-08, the opt-in removal criteria, the searches, a Local CodeRabbit review section with all eleven runs, the preparation log and both drafts verbatim
affects: [quick-261208-dao Task 3 (author approval and publication)]
actuals:
  tokens: 9000
  tasks: 1
  commits: 1
plan_head_before: 0ab8ac887992b890bfee5aea4f004be7479d6704
plan_head_after: 0b3714e62ec108f0260093e031bd2bf2fced133c
tech-stack:
  added: []
  patterns: []
key-files:
  created: []
  modified: [docs/upstream/0004-tag-resolver-value-classes.md]
key-decisions:
  - "Removal criteria point at an axon-kotlin release with the opt-in resolver; only the payload tagging of KotlinTagResolver is removable, the D-10 idempotency tag stays as a decorator"
  - "The test 'Axon's own resolver tags the raw UUID...' is documented as no longer a removal signal, because the opt-in resolver leaves AnnotationBasedTagResolver unchanged"
  - "The tracer red/green step is not mentioned in the record, because handoff.md records no tracer run"
requirements-completed: [UPS-01, UPS-03]
duration: ~45min
completed: 2026-12-08
---

# Quick 261208-dao Task 2: UP-0004 record of the Kotlin tag resolver pull request preparation

UP-0004 now carries the maintainer reply of 2026-12-07 with links, the option A/B author decision, opt-in removal
criteria, the 2026-12-08 searches in Prior reports, a `Local CodeRabbit review` section with runs 1 to 11, a dated
preparation log (shared code, probe, final design with the author's narrowing decisions, verification, Qodana, every
review round, sync), and the pull request draft and #5374 note verbatim.

## Task commits

- `0b3714e` docs(upstream): record the Kotlin tag resolver pull request preparation in UP-0004

## What changed

- Front matter `updated: "2026-12-08"`; `status`, `workaround` and `upstream` unchanged.
- Removal criteria and How to verify removal rewritten for an opt-in resolver this repository registers itself;
  milestone sentence from the live issue (`Release 5.5.0`, due 2027-01-14, read with `gh issue view ... --json milestone`).
- Prior reports: a paragraph for the step A search (every hit grouped with how it differs) and the step O re-search.
- New `## Local CodeRabbit review` between Prior reports and Upstream issue draft.
- New subsections `### Maintainer reply of 2026-12-07 and the Kotlin tag resolver` and
  `### Pull request draft for AxonIQ/AxonFramework#5328 (2026-12-08)` at the end of the record.

## Gates

All pass on `0b3714e`: `checkUpstreamRecords checkAdrs spotlessCheck` (also with `--rerun-tasks`),
`editorconfig-checker`, `typos`, `vale`, `reuse lint`, the eight grep gates, both verbatim diff gates (exit 0) and
`ci-lint.sh` (`rc=0`).

## Deviations from Plan

- **Tracer not recorded.** Item 5 lists "the tracer red and green", but `handoff.md` records no tracer run, and the
  task forbids stating anything the handoff does not say; the record omits it.
- **ci-lint renormalise step before commit.** The first run of `ci-lint.sh` failed only at `renormalise`, because that
  step stages the working tree into a temporary index and so diffs any uncommitted edit; after the commit the script
  ended with `rc=0`. No content change was needed.
- Vale findings during drafting (lower-case `kotlin` in a quotation and bare tool names, `supertypes`) were fixed by
  rewording and code spans, without suppression.

## Deferred / follow-up

- The marker on `KotlinTagResolver` says "drop this class when it does", while the record now says only the payload
  tagging is removable and the idempotency tag stays. The marker text is out of this task's scope (record only); the
  removal work should reword it.

## Task 3: approval and publication (orchestrator)

- The author approved the upstream diff, the title, the body, the #5374 note and the UP-0004 diff on 2026-12-08, with
  one addition: the tracer red and green run (evidence logs existed; the handoff had omitted it), added to the record.
- Pull request #5387 opened, ready for review, at head `b678de6c51`; title and body read back equal to the drafts.
- #5374 closed after the approved note with `#5387` filled in.
- Publication recorded in UP-0004 in `0366820` (upstream list, tracer sentence, publication paragraph).

## Self-Check: PASSED

- FOUND: docs/upstream/0004-tag-resolver-value-classes.md
- FOUND: 0b3714e (ancestor of HEAD)
