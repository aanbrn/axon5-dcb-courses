---
phase: quick-261230-l38
verified: 2026-12-30T08:49:00Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".claude/skills/contribute-to-axoniq/SKILL.md"
  - ".claude/skills/contribute-to-detekt/SKILL.md"
  - ".claude/skills/orchestrate-gsd/SKILL.md"
  - ".claude/skills/ship-pull-request/SKILL.md"
  - ".claude/skills/upstream-contribution/SKILL.md"
  - ".planning/quick/261230-l38-say-what-is-cleaned-up-when-a-task-or-an/261230-l38-PLAN.md"
  - ".planning/quick/261230-l38-say-what-is-cleaned-up-when-a-task-or-an/261230-l38-SUMMARY.md"
covered_digest: "v4:sha256:9cc45537e1a81d88292c6136dcae59cc39306a0391d45a84fd08f3306b12c033"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261230-l38: verification

**Goal:** when a task of this repository or an upstream pull request ends, the session removes what it left on the disk,
at once and without a reminder, and cannot delete work that is still needed. The common checks stand in one place, and
each skill names only its own leftovers.

**Status:** passed, with the remarks below. No gap. Verified on 3bb4ea35, then the difference to b0cc4801 alone, which fixes remarks 1, 2
and 7.

The rules under check are instructions, so they were judged from their words. Nothing was deleted, and no step was
carried out.

## Observable truths

| # | Truth | Status | Evidence |
|---|---|---|---|
| 1 | An agent knows that it cleans up now, unasked, and what to look for | VERIFIED | Working Rule "Clean up after the work"; `ship-pull-request` step 7; last point of "After publication" |
| 2 | The fifteen cases of the dry read end as the table says | VERIFIED | Read against the files at HEAD, the clone phrases of 3bb4ea35 included |
| 3 | No worktree or local branch of a merged task stays, for the three ways to work | VERIFIED | `ship-pull-request` step 5 and steps 1, 2 and 4 of "Cleaning up after the merge" |
| 4 | The checks before a deletion stand in one place that every session loads | VERIFIED | `.claude/CLAUDE.md` lines 541 to 544; no skill states one of them as its own rule (see remark 3) |
| 5 | Each of the two general skills names only its leftovers, and neither names the other | VERIFIED | Neither skill name occurs in the other's new text |
| 6 | Project leftovers stand beside the command in the project skill | VERIFIED | `contribute-to-detekt` lines 83 to 85, `contribute-to-axoniq` lines 284 to 286, none for gsd-core |

`verify.artifacts` 6 of 6, `verify.key-links` 2 of 2. No debt marker in the five files.

## Cold read

| Case | Result |
|---|---|
| Finished lane | Goes, worktree then branch |
| Task in the main checkout | Right through step 5 and the description |
| Halted executor's worktree with an unmerged commit | Commit and branch stay: second check |
| Open upstream pull request | Worktree and inspection cache stay |
| Merged pull request with a clone of its own | Clone goes: "clones ... made for it alone" |
| Clone shared by two | Stays |
| Review output that no record holds | Written down first, then goes |
| Directory of unknown origin | Shown to the author |

No case leads to the deletion of work that is needed.

## ADR-0029 and other live texts

- The five questions hold for `.claude/CLAUDE.md` and the two project skills. Remarks 3 and 4 touch questions 2 and 5 for `ship-pull-request` and `upstream-contribution`.
- No other tracked live text repeats or contradicts the new sentences. `verify-before-commit` (Qodana work directory),
  `orchestrate-gsd` (worktree merge, pointer to "Cleaning up after the merge") and `independent-reviews` agree with them. The one
  clash is of form, remark 6.

## Remarks

Closed by b0cc4801:

- 1. The section is "Cleaning up after the merge", its description covers every branch of the session, the generated
  table of `.claude/CLAUDE.md` matches, and `orchestrate-gsd` cites the new name. No live text outside `.planning/`
  cites the old one.
- 2. Step 4 says "every worktree that the task still has".
- 7. The SUMMARY has the section "Changed after the merge back".

Open and accepted as they are by the orchestrator, each harmless or erring on the safe side:

3. Info, `upstream-contribution`, last point (line 467): "A clone or a cache that another pull request shares stays"
   restates part of the third check for the upstream case.
4. Info, same point: "the author gives up its patch before that" stands under "After publication", where an agent with an
   unpublished patch may not look. For a given-up, never pushed patch the skill deletes the clone, while the second check
   keeps it because the commits exist only there. The result is safe (it stays), but the two texts pull apart.
5. Info, `upstream-contribution` line 147: "What a command leaves outside the worktree stands beside it" has no limit.
   The `$WORK` directories and the `node:24` image of `contribute-to-gsd-core` are not named as leftovers beside their
   commands, so the general point covers them.
6. Info, `.claude/CLAUDE.md` lines 541 to 544: four lines, while `reconcile-knowledge` section 5 (route b, line 69) says
   two at most. The plan states the reason, and other rules there are longer.
## Lint on HEAD (b0cc4801)

`mise x -- scripts/lint.sh typos vale editorconfig claude-md claude-md-citations link-cycles link-anchors`: 7 steps,
7 passed (Vale: 0 errors, 5 warnings in other files). The whole lint and `spotlessCheck` were not run again.

---

_Verified: 2026-12-30T08:49:00Z_
_Verifier: Claude (gsd-verifier)_
