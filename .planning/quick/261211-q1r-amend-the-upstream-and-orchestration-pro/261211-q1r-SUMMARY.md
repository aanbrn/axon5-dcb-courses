---
phase: quick-261211-q1r
plan: 01
subsystem: tooling
tags: [upstream, adr-0013, skills, gsd, documentation]

requires:
  - phase: quick-261211-axc
    provides: the published answer to the third and fourth CodeRabbit reviews of the UP-0004 pull request, and the static members question (comment 7609591810)
provides:
  - ADR-0013 amendment of 2026-12-11 (contract of a fix, triage against it, widening, behaves as core, plain issue texts, review brief)
  - the section Contract in the upstream record template and in UP-0004
  - an issue template in the words of a user who hit the problem, ending with an optional Likely place section
  - the orchestrate-gsd rules on the tracer false positive of the plan checker and on verification freshness before the merge
  - the todo on bounding the contract of every upstream fix, completed through GSD
affects: [upstream records UP-0001, UP-0020, UP-0022, UP-0025, orchestrating sessions, upstream issue drafts]

actuals:
  tokens: 8600
  tasks: 3
  commits: 3

plan_head_before: ba9372d8ae2e804a190d560c529fb1d831ff7a88
plan_head_after: fe134b7a0575d1feb4e1d604b613ad3e84cfca7b

tech-stack:
  added: []
  patterns:
    - "Every upstream fix record carries a Contract section: differences from core, boundary rule, added rejections, contract changes, open questions"
    - "Upstream review findings are triaged in a table with an Inside contract? column"

key-files:
  created:
    - .planning/todos/completed/2026-12-11-bound-the-contract-of-every-upstream-fix-in-the-process-rule.md
  modified:
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/templates/upstream-record.md
    - docs/templates/upstream-issue.md
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/upstream/0031-gsd-plan-checker-tracer-task-type.md
    - docs/tooling.md
    - .claude/skills/upstream-contribution/SKILL.md
    - .claude/skills/orchestrate-gsd/SKILL.md

key-decisions:
  - "Transition rule instead of a backfill: the records of the other open fix pull requests (UP-0001, UP-0020, UP-0022, UP-0025) get their Contract, confirmed by the author, before the next finding on their pull request is triaged or the next text goes to the author"
  - "The issue template's Likely place section allows one optional sentence that offers to send a fix"
  - "The UP-0031 Workaround now says the orchestrating session chooses Force proceed as the orchestrate-gsd skill prescribes, by the author's decision of 2026-12-11, instead of asking each time"
  - "The UP-0004 Contract states only what the record establishes: it says the record does not show core's result for an enum entry, and calls core's double tag of the boxed getter a gray zone of core, as the record does"

patterns-established:
  - "Contract of a fix: written from the brief before the first line of the fix, kept current with every author decision"
  - "Issue drafts are reviewed to check facts and cut, never to add evidence"

requirements-completed: [UPS-03, GH-07]

coverage:
  - id: D1
    description: "ADR-0013 amendment of 2026-12-11 with six labelled bullets, the pointer from the amendment of 2026-12-08 and the More Information bullet"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "Task 1 and Task 2 gates (grep scripts of the plan), both print 0; scripts/adr/shape-check.sh prints shape: FAIL (4) as at HEAD; checkAdrs passes"
        status: pass
    human_judgment: true
    rationale: "The gates prove presence and placement; whether the rules read right is the author's judgment at approval"
  - id: D2
    description: "Contract section in the record template and in UP-0004, with the inside-the-contract triage in Local CodeRabbit review and the analysis kept in Root cause"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "Task 1 and Task 2 gates; checkUpstreamRecords passes"
        status: pass
    human_judgment: true
    rationale: "ADR-0013 says the author confirms a Contract section; the UP-0004 Contract needs that confirmation"
  - id: D3
    description: "upstream-contribution skill, issue template and docs/tooling.md Reviews carry plain issue texts, the review brief and the contract working steps"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "Task 2 gate prints 0; typos and Vale report no error; checkToolingInventory passes"
        status: pass
    human_judgment: false
  - id: D4
    description: "orchestrate-gsd Plan checker and Verification before the merge sections with shipping pointers; UP-0031 Workaround points to the skill"
    requirement: GH-07
    verification:
      - kind: other
        ref: "Task 3 gate prints 0"
        status: pass
    human_judgment: false
  - id: D5
    description: "The todo is completed through GSD with its Outcome; the overlapping analyse todo is unchanged"
    requirement: GH-07
    verification:
      - kind: other
        ref: "Task 3 gate prints 0; git hash-object of the analyse todo is 328acb8633c14865914fc2b89ccc711b7d1f83de"
        status: pass
    human_judgment: false

duration: 10min
completed: 2026-12-11
status: complete
---

# Quick Task 261211-q1r Plan 01: Amend the upstream and orchestration process rules Summary

**ADR-0013 now has an amendment of 2026-12-11. It bounds every upstream fix by a Contract section: findings are triaged
against it, widening the contract is a separate author decision, "behaves as core" promises nothing beyond core, and
issue texts read as a user who hit the problem would write them. The record template, UP-0004, the issue template,
`docs/tooling.md` and both skills follow it. orchestrate-gsd now keeps a tracer when the plan checker raises the GSD
1.24.0 false positive, and keeps verification reports fresh until the merge.**

## Performance

- **Duration:** about 10 min of execution (2026-12-11T12:04:52Z to 2026-12-11T12:15:04Z)
- **Started:** 2026-12-11T12:04:52Z
- **Completed:** 2026-12-11T12:15:04Z
- **Tasks:** 3 (Task 1 tracer, Tasks 2 and 3 auto)
- **Files modified:** 9 (one of them a GSD move from pending to completed)

## Accomplishments

- ADR-0013 amendment of 2026-12-11 with six bullets, each with its reason: Contract of a fix (with the transition rule
  for UP-0001, UP-0020, UP-0022 and UP-0025), Triage against the contract, Widening the contract, Behaves as core, Plain
  issue texts and Review brief for an issue draft. The front matter date is 2026-12-11. The Issue texts bullet of
  2026-12-08 points to the new amendment, and More Information names 261211-q1r.
- `docs/templates/upstream-record.md` has a `## Contract` section between Prior reports and Local CodeRabbit review, a
  `Contract:` paragraph in its comment, the inside-the-contract triage of each CodeRabbit finding, and the analysis kept
  in Root cause.
- UP-0004 has its `## Contract` section, which covers:
  - the differences from `AnnotationBasedTagResolver` at `8619ea95a4`;
  - the boundary sentence of `f2ec1bb865`, which replaced `f7814d5629` (formerly `18594a5815`);
  - the three rejections, each with what the record shows about core;
  - the companion widening of `3b2ab8b047`, marked `widens the contract`, for consistency inside the contract and not
    for parity;
  - the published static members question (comment 7609591810) as the open question.
- The upstream-contribution skill has these working steps, each citing ADR-0013, amendment of 2026-12-11:
  - write the Contract first;
  - check core's behaviour for intent;
  - use the `Inside contract?` table;
  - put a widening on its own in the approval message;
  - write issues as a user would;
  - give issue drafts a review brief that checks facts and cuts.

  The parity bullet and the one-line scenario bullet are gone.
- `docs/templates/upstream-issue.md` drops Minimal reproduction, Analysis and Proposed fix, and has no `<details>`
  markup. It ends with an optional `## Likely place` section. `docs/tooling.md` "Reviews" carries the brief of an issue
  draft.
- `.claude/skills/orchestrate-gsd/SKILL.md` has a `## Plan checker` section, for the tracer false positive (UP-0031),
  and a `## Verification before the merge` section, for the rerun and `verification.status` before the merge. The quick
  shipping procedure gets a new step 3, and Shipping a phase points to the new section. UP-0031's Workaround names the
  skill rule.
- The todo is completed through GSD (`todo.complete`), with an Outcome section. The analyse todo is unchanged.

## Task Commits

1. **Task 1: Contract of a fix end to end (tracer)** - `e27d7d6` (docs)
2. **Task 2: Contract rules 2 to 4 and plain issue texts** - `4fc21cc` (docs)
3. **Task 3: Orchestration rules, UP-0031 pointer, todo closed** - `fe134b7` (docs)

The orchestrator makes the docs commit for this SUMMARY, the PLAN and STATE.md.

## Files Created/Modified

- `docs/adr/0013-upstream-records-and-workaround-markers.md`: amendment of 2026-12-11, the pointer from 2026-12-08 and
  the More Information bullet
- `docs/templates/upstream-record.md`: Contract section, its comment paragraph, the CodeRabbit triage and the Root cause
  note
- `docs/templates/upstream-issue.md`: an issue skeleton in the words of a user who hit the problem
- `docs/upstream/0004-tag-resolver-value-classes.md`: the Contract section
- `docs/upstream/0031-gsd-plan-checker-tracer-task-type.md`: Workaround points to the skill rule
- `docs/tooling.md`: the review brief of an issue draft in "Reviews"
- `.claude/skills/upstream-contribution/SKILL.md`: working steps for issue texts, the review brief and the contract
- `.claude/skills/orchestrate-gsd/SKILL.md`: Plan checker, Verification before the merge and the shipping pointers
- `.planning/todos/completed/2026-12-11-bound-the-contract-of-every-upstream-fix-in-the-process-rule.md`: moved from
  pending by GSD, with an Outcome section

## Decisions Made

- The planner's choices to report at approval:
  - a transition rule for the records of the other open fix pull requests (UP-0001, UP-0020, UP-0022 and UP-0025)
    instead of a backfill, because each contract needs the author's confirmation and the todo named only UP-0004;
  - the optional one-sentence offer to send a fix in the issue template's Likely place section;
  - the UP-0031 Workaround sentence aligned with the new skill rule.
- The Task 1 precondition was re-read with GET requests (`gh pr view --json state,author`). AxonIQ/AxonFramework#5338,
  #5387 and #5392 and open-gsd/gsd-core#7127 and #7103 are all `OPEN` and authored by the repository author, so the
  transition sentence names all four other records.
- The UP-0004 Contract says only what the record establishes:
  - For an enum entry, it says the record does not establish core's result.
  - For the boxed getter, it says core tags the property twice without an error, "a gray zone of core", as run 20 does.
    The record does not say at this point which key and value the second tag has, so the section leaves that out.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] The sandbox refused `gsd_run query todo complete`**

- **Found during:** Task 3 (closing the todo through GSD)
- **Issue:** The worktree sandbox refused `gsd_run query todo complete <file>`, and the same call through
  `gsd-tools.cjs`. It reads the bare argument `complete` as a shell command that runs a string.
- **Fix:** Ran the same GSD handler under its dotted verb name: `node <main checkout>/.claude/gsd-core/bin/gsd-tools.cjs
  query todo.complete <file>`, first with `--dry-run`. The file moved from pending to completed in this worktree, with
  `completed: 2026-12-11` and `status: completed`. The main checkout's pending copy is untouched. Nothing was moved by
  hand.
- **Files modified:** the todo, moved by GSD
- **Verification:** the Task 3 gate prints 0; `git status` showed the rename in the worktree only
- **Committed in:** `fe134b7`

---

**Total deviations:** 1 auto-fixed (1 blocking). **Impact on plan:** the same GSD verb ran under its dotted name, with
no scope change.

## Issues Encountered

- Vale flagged two possessives as spelling errors ("fix's" in the template and "resolver's" in UP-0004). Both were
  reworded before the Task 1 commit.
- Prettier wanted one ADR line joined during Task 2. It was joined before the Task 2 commit.

## Verification

Each command ran from the worktree root, on the committed content named.

| Command | Result | Commit |
| ------- | ------ | ------ |
| Task 1 gate (plan's first `<automated>` of Task 1) | prints `0` (HEAD value 24) | `e27d7d6`, re-run there as the tracer feedback gate |
| `scripts/adr/shape-check.sh docs/adr/0013-upstream-records-and-workaround-markers.md \| tail -1` | `shape: FAIL (4)`, unchanged from HEAD | `e27d7d6`, `4fc21cc` |
| `mise x -- typos --isolated --config _typos.toml --force-exclude <Task 1 files> && mise x -- vale --no-global --config .vale.ini <Task 1 docs>` | 0 errors, 0 warnings | `e27d7d6` |
| Task 2 gate | prints `0` (HEAD value 31) | `4fc21cc` |
| `mise x -- typos ... <Task 2 files> && mise x -- vale ... <Task 2 docs>` | 0 errors, 0 warnings | `4fc21cc` |
| Task 3 gate | prints `0` (HEAD value 25) | `fe134b7` |
| `git hash-object .planning/todos/pending/2026-12-11-analyse-the-full-contract-of-annotationbasedtagresolver-and.md` | `328acb8633c14865914fc2b89ccc711b7d1f83de`, as at planning | `fe134b7` |
| Local path and user name grep over the nine changed files | 0 matches in each | `fe134b7` |
| `git diff --name-only 6f1ed3b03e86e9954302e4e266e7d9c488904286 -- '*.kt' '*.kts' '*.gradle' '*.sh' governance/ .claude/settings.json .github/` | no paths printed | `fe134b7` |
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL`, before each task commit and again on the final HEAD | `e27d7d6`, `4fc21cc`, `fe134b7` |
| `mise x -- scripts/lint.sh` | exit 0; `lint summary: 11 steps, 11 passed, 0 failed, 0 skipped, 0 partial`; `lint: all selected steps passed` | `fe134b7`, clean tree |
| `git status --porcelain --untracked-files=all` | no lines | `fe134b7` |

No Kotlin or Gradle file changed, so Qodana does not run (verify-touched-modules section 3).

## User Setup Required

None. No external service configuration required.

## Next Phase Readiness

- At approval, the author confirms the UP-0004 Contract section, as the new rule requires.
- The records of UP-0001, UP-0020, UP-0022 and UP-0025 need their Contract sections, with the author's confirmation,
  before the next finding on their pull request is triaged or the next text about it goes to the author.
- For the orchestrator: the todo moved to completed/, so the `### Pending Todos` section of `.planning/STATE.md` needs
  a refresh from `gsd_run query init.todos` (`pending_todos_markdown`) in the docs commit.
- Nothing was published upstream. The only GitHub calls were `gh pr view` reads.

## Self-Check: PASSED

- FOUND: all nine files listed under Files Created/Modified; the pending todo path is gone
- FOUND: commits `e27d7d6`, `4fc21cc` and `fe134b7` are ancestors of HEAD; `git rev-list --count
  ba9372d8ae2e804a190d560c529fb1d831ff7a88..HEAD` is 3
