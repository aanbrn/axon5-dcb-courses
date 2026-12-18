---
phase: quick-261218-ts6
plan: 01
subsystem: docs
tags: [adr-0029, adr-0036, contributing-guide, lint]
requires: []
provides:
  - The contributing guide cites ADR-0036 for what scripts/lint.sh runs instead of describing it
affects: []
key-files:
  created: []
  modified:
    - .github/CONTRIBUTING.md
    - .planning/todos/completed/2026-12-18-cite-adr-0036-for-what-lint-sh-runs-in-the-contributing-guid.md
key-decisions:
  - "D-01 to D-04 of the plan applied as written"
requirements-completed: []
completed: 2026-12-18
status: complete
---

# Quick 261218-ts6: Cite ADR-0036 for what lint.sh runs in the contributing guide Summary

**The lint bullet of the contributing guide keeps "run `mise x -- scripts/lint.sh` before a push" and cites ADR-0036
next to the Lint link, where it used to describe what the script runs; the todo is closed with an Outcome note in the
same commit.**

## Decisions

- D-01 (the sentence), applied word for word with the Edit tool. Before (lines 108-109):

  ```markdown
  run `mise x -- scripts/lint.sh`: it runs every check of the CI lint job over the whole repository (see
  [Lint](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#lint)).
  ```

  After (lines 108-110):

  ```markdown
  run `mise x -- scripts/lint.sh` (see
  [ADR-0036](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0036-one-lint-script-for-local-and-ci-runs.md)
  and [Lint](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#lint)).
  ```

  Before editing I read the Decision Outcome of ADR-0036: it states that the script holds every check of the CI `lint`
  job and that a developer runs the same script before a push, so the removed clause has an owner that carries it.

- D-02 (the link form): absolute `blob/main` URL, link text `ADR-0036`, no anchor; the Lint link is unchanged byte for
  byte.
- D-03 (scope): only the last sentence of the bullet changed (`git diff --stat`: 3 insertions, 2 deletions in the
  guide). The ADR-0036 link line is the only line over 120 columns; Prettier (`spotlessCheck`) accepts it.
- D-04 (closing): `git mv` of the todo from `pending/` to `completed/`, Outcome note appended with the Edit tool,
  guide edit and todo move in one plain commit.

## ADR-0029 review

Purpose of the guide, in one sentence: it tells an outside contributor how to report a problem, how to propose a
change and what a change needs before it is merged. The questions apply to the changed bullet only.

1. One purpose and one reason to change: yes.
2. Every rule written only here: yes. What the script runs stays with ADR-0036 and its steps and local fallbacks with
   the Lint section; the bullet keeps only the instruction to run the script before a push.
3. Every link points to the owner of something the bullet uses: yes. ADR-0036 owns the lint-script rule, the Lint
   section owns the steps, and ADR-0036 links nowhere back to the guide.

Findings: none.

## Task Commits

1. **Task 1: cite ADR-0036 and close the todo** - `7d9f6f18` (docs)
2. **Task 2: SUMMARY and full verification** - no commit; the SUMMARY is left uncommitted for the batch orchestrator.

## Deviations from Plan

**1. [Instruction conflict] Commit trailer names the model that runs**
- **Found during:** Task 1
- **Issue:** The plan says the trailer is `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`, exactly. The
  dispatch instructions (project rules and the attribution reminder) say the trailer names the model that runs, which
  is Claude Sonnet 5.5.
- **Fix:** Used `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`. The plan's verify gates do not read the
  trailer.
- **Commit:** 7d9f6f18

**Total deviations:** 1 (trailer only). **Impact:** none on content or gates.

## Notes for the orchestrator

- `.planning/STATE.md:173` lists this todo at its pending path; the batch completion updates STATE.md (not touched
  here).
- `.github/CONTRIBUTING.md` is governed. The merge of this item's branch asks the author; read the governed diff
  (`git diff HEAD...<branch>`) before the author confirms. The pull request needs the `governance-approved` label,
  which only the author adds.
- The author confirms that the new sentence reads clearly (ADR-0044); this review gives findings only.
- Sibling 261218-ts7 edits ADR-0036 and must keep its file name
  `docs/adr/0036-one-lint-script-for-local-and-ci-runs.md`, which the new link names.
- The Edit tool on the governed guide raised no prompt in this agent worktree.
- The commit used the trailer of the running model, not the plan's (see Deviations).

## Verification

All commands ran from the worktree root through `mise x --`. Logs are under the scratchpad directory `ts6/`.

- Task 1 gate (the plan's automated verify, including `mise x -- ./gradlew spotlessCheck --console=plain` and
  `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles eol`): exit 0, `BUILD SUCCESSFUL`,
  `lint summary: 7 steps, 7 passed, 0 failed, 0 skipped, 0 partial`. Ran on `7d9f6f18`.
- Task 2 gate (SUMMARY sections and `status: complete`, the item's commits touch only the guide and the two todo
  paths, no uncommitted change under `.github`, `docs`, `scripts` or `.planning/todos`, then
  `mise x -- ./gradlew spotlessCheck --console=plain` and the full `mise x -- scripts/lint.sh`): exit 0,
  `BUILD SUCCESSFUL`, `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`. Ran on `7d9f6f18`, with the
  SUMMARY as the only untracked file. Every step ran, none through a local fallback; the one notice printed was the
  `claude-md` step using the GSD of the main checkout, because the worktree has no GSD installation.
- Qodana, `checkAdrs` and the architecture suites do not apply: no Kotlin, Gradle, ADR, event-model or tooling file
  changed.

## Self-Check: PASSED

- The guide and the completed todo exist; the pending todo is gone.
- Commit `7d9f6f18` is on HEAD.
