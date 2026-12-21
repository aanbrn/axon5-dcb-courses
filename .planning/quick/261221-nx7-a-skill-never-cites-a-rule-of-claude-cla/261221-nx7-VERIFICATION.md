---
phase: quick-261221-nx7
verified: 2026-12-21T12:00:00Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .claude/skills/reconcile-knowledge/SKILL.md
  - .claude/skills/spring-context-di-reasoning/SKILL.md
  - .planning/quick/261221-nx7-a-skill-never-cites-a-rule-of-claude-cla/261221-nx7-PLAN.md
  - .planning/quick/261221-nx7-a-skill-never-cites-a-rule-of-claude-cla/261221-nx7-SUMMARY.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - docs/tooling.md
  - scripts/lint.sh
  - scripts/test-lint.sh
covered_digest: "v4:sha256:f21a4883d1c81e2c75f153e6ee02f41dd50b2c0270174a1446ac71ca98f6df5a"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261221-nx7: A skill never cites a rule of .claude/CLAUDE.md - Verification Report

**Goal:** A skill never cites a rule of `.claude/CLAUDE.md`, and a lint step enforces it: ADR-0029 states the rule and the
check contract, every citation under `.claude/skills/` is reworded, the step fails on a planted citation and passes on
the tree, the todo is closed with an Outcome.
**Verified:** 2026-12-21
**Status:** passed
**Re-verification:** No, initial verification

## Observable Truths

| #   | Truth                                                                                                                                  | Status     | Evidence |
| --- | -------------------------------------------------------------------------------------------------------------------------------------- | ---------- | -------- |
| 1   | A skill quoting a name of the hand-written part of `.claude/CLAUDE.md` makes the step fail with file, line and name; wrapped names found | VERIFIED   | `scripts/test-lint.sh` cmc-planted, cmc-wrapped, cmc-bold all pass (494 passed, 0 failed). Independent plant in a clone of HEAD: a wrapped `"No\nhalf measures"`, `"Governed paths"` and a `"Working Rules"` in the vendored spring skill gave `citations: 3` with file:line:name, exit 1. |
| 2   | The step passes a skill that only names the file or writes a heading as a code span; it fails when the file is missing or yields no names | VERIFIED   | cmc-allowed (names: 2, files: 1, exit 0) and cmc-no-claude-md (exit 1, file named) pass. Independent plant of `` `.claude/CLAUDE.md` `` and `` `## Working Rules` `` in a skill: step passes. |
| 3   | The real tree passes; the nine citations are reworded                                                                                   | VERIFIED   | `lint.sh claude-md-citations` prints `no citation ... (names: 22, files: 23)`, exit 0. `git diff d75feaad HEAD -- .claude/skills` shows every one of the nine removed (orchestrate-gsd 14, 24 twice, 31, 123, 240, 250, 298; reconcile-knowledge 99). |
| 4   | ADR-0029 states the rule and the contract; ADR-0048 unchanged                                                                           | VERIFIED   | ADR-0029 has the amendment paragraph in "Choosing the direction of a link", the section "What the citation check reads", the fourth Confirmation check, the update note. `git diff d75feaad HEAD -- docs/adr/0048*` is empty. `checkAdrs` passes. |
| 5   | Remaining CLAUDE.md mentions are files a skill works on; vendored spring bytes unchanged                                                | VERIFIED   | `git grep -n CLAUDE -- .claude/skills` prints 8 lines (codebase-map-citations 16, 48; independent-reviews 113; orchestrate-gsd 228; reconcile-knowledge 24, 72, 141; update-dependencies 215), each a regenerate, edit, route or search use. Stripping the project-note block of the spring skill hashes to `35c1f55c72ca404342f81a2d736708f81a05a949`, the pinned blob. |
| 6   | The claude-md step behaves as before                                                                                                    | VERIFIED   | `lint.sh claude-md` passes (7 sections equal the generator output); the existing claude-md fixture cases are all ok in the 494-case run. |
| 7   | Todo closed with an Outcome; two pending todos noted; full gates pass                                                                   | VERIFIED   | The completed todo exists with `## Outcome`, the pending copy is gone, both pending todos carry the note (`git diff --stat` shows +5 lines each). Gates below. |

**Score:** 7/7 truths verified (0 behavior-unverified; the step behavior is covered by running shell tests and an independent plant).

## Content preserved in the reworded skill passages

| Passage | Before | After | Verdict |
| ------- | ------ | ----- | ------- |
| orchestrate-gsd ground rule | "The No deviation from GSD rule of CLAUDE.md holds. The refinements below are the approved exceptions. For anything else ... stop and ask the author." | States that the refinements are the approved exceptions to running a GSD workflow as written and that anything else that does not fit means stop and ask the author; the MVP-guard paragraph below keeps "going past the guard is a deviation". | Preserved. The ground rule's operative content (exceptions list, stop and ask) is in the skill. |
| Quick-task start | Procedure behind the CLAUDE.md rule; item 1 "the rule holds" | Item 1 states the `--validate` start for `/gsd-quick` and `/gsd-quick-batch`, also when a Next Up block omits it, and the batch `--full` rejection; items 2 and 3 and the Reason unchanged. | Preserved (see info note 1). |
| External waits ("no half measures" exception) | "File a todo that names the condition ... This is the one exception of No half measures in CLAUDE.md" | "File a todo that names the condition that brings it back." under the bullet that scopes it to a plan waiting on someone outside the repository, with the resume bullet. | Preserved in substance (see info note 2). |
| Shipping a phase | "/gsd-ship is for phases only (CLAUDE.md, Working Rules)" | "/gsd-ship is for phases only." | Preserved. |
| Shipping a quick-task or docs branch | Opening sentence "procedure behind the shipping rule" | Sentence removed; the six steps including `gh pr merge --squash --auto` remain. | Preserved. |
| Leaving a worktree | "git in the main checkout is refused (CLAUDE.md, Working Rules)" | "the sandbox refuses git aimed at the main checkout"; the six steps and the keep/remove note unchanged. | Preserved. |
| reconcile-knowledge section 8 step 3 | "verify and lint as the section Working Rules of CLAUDE.md asks" | "verify and lint as the `verify-before-commit` skill says" | Preserved, now names the real owner. |
| spring-context-di-reasoning project note | "read `.claude/CLAUDE.md` and the ADRs instead" | "read the ADRs instead" (inside the project-note block only) | Preserved; upstream bytes pinned blob equal. |

## Required Artifacts

| Artifact | Status | Details |
| -------- | ------ | ------- |
| `scripts/lint.sh` (`step_claude_md_citations`, optional fourth arg of `claude_md_sections`) | VERIFIED | Runs, wired in `STEP_IDS`, reuses the claude-md splitter; fails closed on a missing file. |
| `scripts/test-lint.sh` (cmc-* cases, 16-step expectations) | VERIFIED | 494 passed, 0 failed; every case starts lint.sh under `env -i` through `run_lint`. |
| `docs/tooling.md` entry | VERIFIED | Lists the step, links to the ADR-0029 anchor, no contract restated. `checkToolingInventory` is outside the requested gates; the step list and test counts are consistent. |
| ADR-0029 | VERIFIED | See truth 4. |
| Closed todo with Outcome | VERIFIED | Outcome names owner, step, nine rewordings, remaining mentions, noted todos. |

## Gate Results (run by the verifier)

| Command | Result |
| ------- | ------ |
| `mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles typos vale` | 5 steps, 5 passed (Vale: 3 pre-existing warnings in `docs/agent-skills-survey.md`) |
| `mise x -- bash scripts/test-lint.sh` | 494 passed, 0 failed |
| `mise x -- scripts/lint.sh editorconfig shell-tests` | 2 steps passed (70 shell tests passed) |
| `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain` | BUILD SUCCESSFUL |
| Independent plant in a clone of HEAD (scratchpad) | Fails with 3 findings on planted quotes, passes on file mentions |

## Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| AIDEV-02 (project skills encode the conventions) | SATISFIED | Skills restate their own steps; the rule and check are in ADR-0029 and the lint step. |

## Anti-Patterns Found

None blocking. No TBD, FIXME or XXX markers added.

### Info notes (no gap)

1. `orchestrate-gsd` "Starting a quick task or batch", item 3 begins "The description ... also names the owner of each
   rule it touches". "Also" had its antecedent in the removed pointer to the CLAUDE.md rule (write the description as the
   end state); the skill still gives the end-state reason in its Reason paragraph, and the rule itself is in every
   session through `.claude/CLAUDE.md`. A reader of the skill alone may wonder what "also" adds to. Optional polish.
2. The External waits bullet no longer says that this is the only permitted deferral and that unfinished own work never
   qualifies. The scoping bullet above it (a plan waiting on someone outside the repository) carries the case, and the
   general rule stays in `.claude/CLAUDE.md`. The author decision of 2026-12-21 asks exactly for this direction.
3. Three lines added by the task exceed 120 columns: `docs/tooling.md` (the `link-cycles`/`eol` line, 212 characters),
   `docs/adr/0029...md` front matter (128) and the Revisit bullet (123). No tool enforces it (`proseWrap: preserve`,
   editorconfig line-length check off, `spotlessCheck` passes), but the stated 120-column style is not met on those
   lines. Optional polish.

## Human Verification Required

None. Whether the ADR text reads clearly is confirmed by the author alone (project rule), and is not a verification item.

---

_Verified: 2026-12-21_
_Verifier: Claude (gsd-verifier)_
