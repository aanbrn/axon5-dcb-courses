---
phase: quick-261219-gto
plan: 01
subsystem: docs
tags: [claude-md, orchestrate-gsd, adr-0048, adr-0032, worktrees]
requires:
  - phase: quick-261219-gtm
    provides: the Changing the GSD configuration section of orchestrate-gsd and the reworded ADR-0004
provides:
  - the executor worktree and leaving-a-worktree procedures, owned by the orchestrate-gsd skill
  - six short git rules in Working Rules of .claude/CLAUDE.md, with a plain-words pointer to the skill
affects: [orchestrate-gsd, claude-md, adr-0004]
actuals:
  tokens: 4200
  tasks: 2
  commits: 2
plan_head_before: 1b7328cee9f9085bf6f20148eab8c363d3942d4f
plan_head_after: 79dcacdccf8a447082214da4472f5afb9b3733d9
tech-stack:
  added: []
  patterns: [procedure in a skill, short rule in Working Rules, pointer in plain words so link-cycles sees no edge]
key-files:
  created: []
  modified:
    - .claude/CLAUDE.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - docs/adr/0004-gsd-configuration.md
key-decisions:
  - "PD-1 the target is orchestrate-gsd, not a new skill; its description is unchanged"
  - "PD-2 six short rules stay in Working Rules, the procedure moves"
  - "PD-3 the pointer names the skill in plain words, not as a link"
  - "PD-4 two new sections, Executor worktrees and Leaving a worktree, each with a Reason line"
requirements-completed: []
duration: 25min
completed: 2026-12-19
status: complete
---

# Phase quick-261219-gto Plan 01: Move the agent git workflow into the orchestrate-gsd skill Summary

**The Agent Git Workflow section of `.claude/CLAUDE.md` is gone: its executor-dispatch, merge-back and worktree-cleanup procedures now live in the `orchestrate-gsd` skill, and six two-line git rules plus a plain-words pointer stay in Working Rules.**

## Performance

- **Tasks:** 2
- **Files modified:** 3 (plus this SUMMARY)

## Accomplishments

- `orchestrate-gsd` gained "Executor worktrees" (isolated dispatch, committed PLAN and its parent as allowed bases, `worktree.cleanup-wave` with literal manifest and refs, governed diff read before the merge prompt) and "Leaving a worktree" (six steps after the merge and the deleted-worktree case), each with a Reason line.
- Both shipping sections of the skill now point to "Leaving a worktree" instead of `.claude/CLAUDE.md`.
- `.claude/CLAUDE.md` lost the whole section. Working Rules gained Branches, No force-push, No `git stash`, Git in a worktree, Governed paths and Worktree procedures, each at most two lines.
- ADR-0004 cites the `orchestrate-gsd` skill ("Executor worktrees") for the isolated executor dispatches.

## Task Commits

1. **Task 1: move the git workflow into the skill, keep the short rules** - `6e28ade7` (docs)
2. **Task 2: repoint ADR-0004** - `79dcacdc` (docs)

The SUMMARY is not committed by the executor; the coordinator of the batch owns that commit.

## Decisions for the author

- **PD-1 Target.** `orchestrate-gsd`, not a new skill. Its description (which gained a trigger in 261219-gtk to 261219-gtm) is unchanged, so the generated skills table needed no regeneration.
- **PD-2 What stays.** Branches (GH-06, GH-07), no force-push, no `git stash`, git in a worktree, governed paths (with the declined-prompt rule). The bot prefixes `renovate/*` and `release-please--*` were dropped, because `scripts/governance/check-pr.sh` holds the pattern. The hook description was dropped, because ADR-0015 owns it and is cited.
- **PD-3 Pointer.** The Worktree procedures rule names "the Orchestrate GSD skill" in plain words, by the form of ADR-0048. It is not a link, because the skill links to `.claude/CLAUDE.md` and a link back would close a cycle. It is a placement statement of ADR-0048, not a routing line of the generated skills table. The author may want to confirm this reading.
- **PD-4 What moves.** Executor isolation, merge back, literal manifest and refs, the governed diff read go to Executor worktrees. The cleanup steps and the deleted-worktree case go to Leaving a worktree.

## Where each rule went

| Old bullet | New place | Dropped (owner) |
| --- | --- | --- |
| Intro paragraph | the Branches rule (every change through a pull request, GH-06) | "How a session takes a change..." framing |
| Branch names | Working Rule Branches | bot prefixes (`scripts/governance/check-pr.sh`) |
| No force-push | Working Rule No force-push | nothing |
| Finish the job yourself | Working Rule Git in a worktree (no hand-off, sandbox refusal) and skill section Leaving a worktree (the six steps, deleted worktree) | nothing |
| Plain git commands in a worktree | Working Rule Git in a worktree | nothing |
| No `git stash` | Working Rule No `git stash` | nothing |
| GSD executors run isolated | skill section Executor worktrees | nothing |
| Governed paths ask in the main checkout and at merge | Working Rule Governed paths and skill section Executor worktrees (literal manifest and refs, governed diff) | hook description (ADR-0015) |

## ADR-0029 review

- `.claude/CLAUDE.md` (hand-written part). Cohesion: it now holds only rules a session needs before any skill loads, each in at most two lines. Coupling: it names the skill in plain words and makes no link edge. Owner: every moved step has one owner, the skill; the Working Rules own the short rules.
- `orchestrate-gsd` skill. Cohesion: the two new sections refine the dispatch and ship flows the skill already owns. Coupling: it cites the Working Rules for the sandbox refusal and ADR-0015 for the hooks instead of restating them. Owner: sole owner of the executor worktree and cleanup procedures.
- ADR-0004. Cohesion: the paragraph still states the runtime decision. Coupling: one citation repointed from a removed section to the skill section. Owner: the runtime decision stays with the ADR. Citation-only edit, so `date` and More Information are unchanged.

## Reference sweep

`git grep` for `Agent Git Workflow` and the old bullet labels returns records only: ADR-0048 (names the section as the example of its decision) and the planning history under `.planning/` (notes, todos, quick tasks, phases, the batch directory, `RETROSPECTIVE.md`, `STATE.md`). No live artifact is left: `reconcile-knowledge`, `AGENTS.md`, `docs/tooling.md` and `.github/CONTRIBUTING.md` hold none. All records stay untouched.

## Deviations from Plan

**1. [Adaptation] ADR-0004 text.** The sibling item 261219-gtm removed two sections from ADR-0004, but the `claude` runtime bullet was unchanged at lines 381-385, so the planned three-line replacement applied as written. No deviation of intent.

**2. [Constraint of the batch] The SUMMARY is not committed.** The plan asks Task 2 to commit the SUMMARY. The batch instructions give that commit to the coordinator, so the file is written and left untracked in the worktree.

Total deviations: 0 auto-fixed, 2 recorded adaptations. Impact: none on the result.

## Verification

All on commit `79dcacdc` unless noted.

- Task 1 verify block (13 count and diff gates): every gate printed its expected value, on the working tree before commit `6e28ade7`.
- `mise x -- scripts/lint.sh claude-md link-cycles typos latin-script`: 4 of 4 passed; `link-cycles`: 123 dependencies from 217 links between 84 artifacts, no cycle.
- `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`: BUILD SUCCESSFUL (the two architecture suites came from the build cache).
- `mise x -- scripts/lint.sh` (full): 14 steps, 14 passed, 0 failed, 0 skipped.
- Qodana did not run: no Kotlin or Gradle file changed.

## Known Stubs

None.

## Self-Check: PASSED

- `.claude/skills/orchestrate-gsd/SKILL.md` holds `## Executor worktrees` and `## Leaving a worktree`.
- Commits `6e28ade7` and `79dcacdc` are on the branch.
