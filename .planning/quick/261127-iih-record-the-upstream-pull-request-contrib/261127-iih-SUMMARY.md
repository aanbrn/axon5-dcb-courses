---
phase: quick-261127-iih
plan: 01
subsystem: docs
tags: [upstream, adr, documentation]
requires: []
provides:
  - UP-0004 narrative of the AxonIQ/AxonFramework#4995 coordination
  - ADR-0013 amendment of 2026-11-27 with the seven-step upstream pull request process
affects: [docs/upstream/0004-tag-resolver-value-classes.md, docs/adr/0013-upstream-records-and-workaround-markers.md]
key-files:
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/adr/0013-upstream-records-and-workaround-markers.md
decisions:
  - "Upstream pull requests follow seven ordered steps and the same approval gate as issues (ADR-0013 amendment)"
status: complete
actuals:
  tokens: 4000
  tasks: 2
  commits: 2
plan_head_before: 2a630dbd5aba23fd894ed0787d88e4e5b1763a56
plan_head_after: 30a3f6e96419429e1a269f1532349be96f5a2c8f
completed: 2026-11-27
---

# Phase quick-261127-iih Plan 01: Upstream pull request process and #4995 coordination Summary

UP-0004 now records the unpublished option 1 branch, the overlapping maintainer draft AxonIQ/AxonFramework#4995 and the
author's 2026-11-27 coordination comment; ADR-0013 documents the seven-step upstream pull request process.

## Commits

- `99810c2` docs(quick-261127-iih): record the AxonFramework#4995 coordination in UP-0004
- `30a3f6e` docs(quick-261127-iih): record the upstream pull request process in ADR-0013

## Read-only `gh` re-check (Task 1 step 1)

`gh pr view 4995` returned: title "Fix KotlinReflectPropertyAccessStrategy to yield instead of throwing NPE", state
OPEN, draft, created 2026-09-01T09:39:07Z, milestone "Release 5.5.0" (due 2027-01-14). `gh api` on comment 7207641226
returned created 2026-11-27T01:52:09Z and URL `https://github.com/AxonIQ/AxonFramework/pull/4995#issuecomment-7207641226`.
No difference from the planner-verified facts. Only GET queries were made; nothing was pushed or published.

## Gate outputs

Both tasks: typos exit 0; Vale `0 errors, 0 warnings and 0 suggestions` (1 file for Task 1, 2 files for Task 2);
`spotlessPrettierCheck checkUpstreamRecords` (Task 1) and `... checkAdrs` (Task 2) BUILD SUCCESSFUL; `reuse lint
--quiet` and `editorconfig-checker` exit 0; lefthook pre-commit passed on both commits (no `--no-verify`).
Grep guards: all EXPECT values met (UP-0004: front-matter count 3, comment anchor 1, `pull/4995)` 1,
`PropertySequencingPolicy` 1, `propertyFor` 1, ordering 1; ADR-0013: Discourse key 1, decision-makers 1, amendment 1,
date 1, `#4995` 2, qodana.recommended 1, `--diff-start=` 1, `axon_code_style.xml` 1, worktree mention 1,
AI-assistance 1, 261127-iih 1, seven list items).

`git diff --numstat c3caabb` on UP-0004 shows 15 added and 1 deleted line; the one deletion is the Removal criteria
sentence changed by the orchestrator amendment (the "insertion-only" gate was relaxed for exactly that edit).

## Deviations from Plan

None beyond the orchestrator amendment, which was applied as written:

- UP-0004 Removal criteria now says upstream plans the fix for Axon Framework 5.5.0 (milestone moved on 2026-11-26, the
  author is assigned); the historical 5.7.0 status paragraphs are unchanged.
- ADR-0013's first Publication paragraph now says UP-0006 and UP-0013 are `reported` through forum topics posted on
  2026-11-25 (UP-0006 after moderation released the account, UP-0013 afterwards). Verified against both records'
  publication status paragraphs. The rest of the paragraph is unchanged.

No Vale or typos finding forced any rewording.

## Known Stubs

None.

## Self-Check: PASSED

Both commits are ancestors of HEAD (`git rev-list --count` from the plan base is 2); both files exist; STATE.md,
ROADMAP.md and PLAN.md are untouched.
