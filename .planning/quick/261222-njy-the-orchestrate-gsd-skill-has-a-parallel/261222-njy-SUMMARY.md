---
phase: quick-261222-njy
plan: 01
subsystem: tooling
tags: [agent-skills, orchestrate-gsd, quick-batch, parallel-lanes, git-worktree]

requires: []
provides:
  - "orchestrate-gsd section Parallel work: quick batches, parallel lanes with the STATE.md conflict route, a second session for upstream work, GSD workstreams"
  - "Parallel-work trigger in the skill description and in the regenerated Project Skills row"
affects: [quick-batch, parallel-lanes, state-md-merge]

actuals:
  tokens: 3977
  tasks: 2
  commits: 2
plan_head_before: abf12bee62e078cbcbf35ac4549fe51e09e54fc7
commits: 2
plan_head_after: 5dc8a1953113bca382702e461c33326689ca4983

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .claude/CLAUDE.md

key-decisions:
  - "The lane executor rule cites Executor worktrees for the parent-as-alternate base instead of repeating it (ADR-0029, question 2)"
  - "The fork base of a lane executor follows the Claude Code setting worktree.baseRef; with head the orchestrator moves into the lane's worktree before a dispatch (settled by the orchestrator after execution, see Orchestrator changes)"
  - "The base-check fact G2 did not reproduce and is left out of the section"

requirements-completed: [AIDEV-02, GH-07]

coverage:
  - id: D1
    description: "Description and Project Skills row carry the parallel-work trigger, and nothing else in either file changed outside the new section"
    requirement: "AIDEV-02"
    verification:
      - kind: other
        ref: "PLAN.md Task 2 verify line 1: description gate, both hash guards, claude-md lint step"
        status: pass
    human_judgment: false
  - id: D2
    description: "Quick batches rules in orchestrate-gsd"
    requirement: "GH-07"
    verification:
      - kind: other
        ref: "PLAN.md verify line 1: traceability probes and citation anchors"
        status: pass
    human_judgment: true
    rationale: "Whether the procedure is right and clear for the orchestrating session is confirmed by the author"
  - id: D3
    description: "Parallel lanes, the STATE.md conflict route, a second session and GSD workstreams"
    requirement: "AIDEV-02"
    verification:
      - kind: other
        ref: "PLAN.md verify line 1: subsection order, route and lane anchors"
        status: pass
    human_judgment: true
    rationale: "The lane and conflict procedures have not been run end to end; the author confirms them"

duration: 34min
completed: 2026-12-22
status: complete
---

# Quick task 261222-njy: Parallel work section of orchestrate-gsd

**`orchestrate-gsd` now tells the orchestrating session how to run quick batches, parallel lanes and a second session, with the `STATE.md` conflict route for the branch that merges second.**

## Performance

- **Duration:** 34 min (about 25 of them lint runs)
- **Started:** 2026-12-22T10:26:48Z
- **Completed:** 2026-12-22T11:00:41Z
- **Tasks:** 2
- **Files modified:** 2

## Task Commits

1. **Task 1: description trigger, hot files, Quick batches, regenerated CLAUDE.md** - `0654f344` (docs)
2. **Task 2: Parallel lanes, second session, GSD workstreams** - `5dc8a195` (docs)

Task 2 also rewraps two lines of a Task 1 bullet that were 121 columns wide.

The tracer feedback gate after Task 1 re-ran the verify line on the committed tree (8 of 8 lint steps) and passed, so
Task 2 started without a checkpoint.

## Deviations from Plan

1. **[Rule 3 - Blocking] The verify line does not parse under macOS `bash` 3.2.** Its `case` inside `$(...)` is a
   syntax error there, so nothing ran. The line was run unmodified under zsh, the shell of the Bash tool.
2. **[Rule 1 - Bug, own] My first zsh wrapper broke `shell-tests`.** `zsh <script>` reads the startup files, which put
   `/opt/homebrew/bin/bash` (5.3.20) first on `PATH`. Two full lint runs failed in `shell-tests` with
   `Segmentation fault: 11` in subshells of `scripts/lint.sh` (crash reports of Homebrew `bash`, top frames
   `_os_log_preferences_refresh`). `zsh -f` resolves `/bin/bash`, and the same line then passed 17 of 17 steps. No
   repository file was changed for this.
3. **The parent-as-alternate base is cited, not repeated.** The lanes bullet says to dispatch "as Executor worktrees
   says", which already holds that rule.
4. **The lanes reason carries a condition the plan left out.** Lines 74-76 of the work plan offer lanes "if the author
   wants speed over a single queue", so the reason says that.
5. **Dropped fact G2.** The base check in this worktree printed `"reason": "fork-from-head-observed"`,
   `"forkRef": null`, `"baseRefLayer": null`, not `forkRef: origin/HEAD`. It confirmed from the executor's own clean
   worktree, so it says nothing about the harness. The section does not name it.
6. **D-04 wording narrowed.** "The harness creates executor worktrees from the session's checkout" is not written as a
   fact. The section states what this run showed (the fork at the parent of the plan commit) and keeps the rest open.
7. **Line reference corrected.** The hot-file bullet of the work plan is lines 27-31, not 28-32.
8. **`spotlessCheck` added** as `verify-before-commit` asks. It did not run before the Task 1 commit; it passed on the
   final HEAD, which holds both commits.

## Issues Encountered

Deviations 1 and 2. No other.

## Evidence ledger

| ID | Fact in the section | Source | Checked by |
| --- | --- | --- | --- |
| E9 | Hot files; no two lanes regenerate `.claude/CLAUDE.md` at once | `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` lines 27-31, 74-76 | Read; verify probe `missing hot files: []` |
| E3 | 261219-gtj ran six items in six waves; the six items of 261221-htk shared no file and ran in one | `wave` and `planned_files` of both `BATCH.json` (waves `012534` and `000000`); `computeWaves` in `gsd-core/bin/lib/quick-batch.cjs` from line 324 | `node` script over all `BATCH.json` |
| E4 | Items of 261219-gtj regenerated the skills table in turn | `261219-gtk-*/261219-gtk-SUMMARY.md` lines 199-202; `261219-gtl-*/261219-gtl-SUMMARY.md` line 157; `.claude/CLAUDE.md` in the `planned_files` of five items | `sed`, `node` script |
| E5 | 261216-ann recorded an empty list for each of its five items (#181) | `.planning/quick-batches/261216-ann/BATCH.json` | `node` script (`nfiles=0,0,0,0,0`) |
| E2 | The batch workflow has no branching step | `gsd-core/workflows/quick-batch.md` and `quick-batch/steps/`; `quick.md` Step 2.5 at line 191 | `grep -i branch` (no hit in the batch files) |
| E1 | Thirteen batches, 261212-hgf (#157) to 261221-htk (#244), shipped as one pull request each from a `gsd/phase-4-<slug>` branch | #157, #170, #178, #181, #184, #185, #190, #202, #206, #210, #212, #215, #244 | `gh pr view <N> --json headRefName,commits`; every item commit found (`missing=[]` for all) |
| E7 | Items of 261219-gtj changed `scripts/doctor.sh`; #212 carried the label | 261219-gtk SUMMARY lines 189-190; #212 labels and files | `gh pr view 212 --json labels`, `--json files` |
| E8 | Each item of 261221-htk got its own verifier report | six `*-VERIFICATION.md`; #244 body line 18 | `node` script, `gh pr view 244 --json body` |
| E6 | The items of 261216-ann left copies and listed them (#181) | #181 body; e.g. `261216-ano-*/261216-ano-SUMMARY.md` line 81 | `gh pr view 181 --json body`, `grep` |
| E6 | 261216-gi1 and 261216-l5e repointed those of the next two batches inside #184 and #185 | commits `1a4465c5` (#184) and `91f77b3a` (#185); `.planning/STATE.md` lines 517, 524 | `gh pr view <N> --json commits` |
| E6 | The copies that 261218-ts0 left (#206) needed #209 | #209 commits `b389b2ce` to `3b5a0b2b`; `.planning/STATE.md` line 559 | `gh pr view 209 --json commits` |
| Lane | A second lane needs its own worktree; no GSD installation there | `git worktree list`; `ls` of the lane worktree's `.claude` | see Worktree facts |
| Lane | The executor's worktree started at the parent of the plan commit, on which the main checkout and `origin/main` were | `git rev-parse HEAD` at the branch check, `git worktree list`, `git merge-base HEAD origin/main` | all print `abf12bee` |
| G1 | GSD only infers the fork base; the guard halts with exit 42 | `gsd-core/bin/lib/worktree-base-ref.cjs` lines 1-12, 40-72, 718-765; `gsd-core/references/worktree-branch-check.md` lines 1-45 | `sed` |
| R1 | The record step changed only its own parts of `STATE.md` in #262 | `git show abf12bee -- .planning/STATE.md`: `last_updated`, `state_head`, the Last activity line, one Pending Todos line removed, one Quick Tasks row | that command |
| P1 | A row comes only from `quick-tasks-append` (commit and date computed) or `quick-batch complete`; Pending Todos replaced from `init.todos` | `quick.md` lines 628-702; `quick-batch/steps/completion.md` lines 1-35; `add-todo.md` lines 150-156 | `sed`; `init.todos` printed `pending_read_ok` true and a string `pending_todos_markdown` |
| S1 | A session started inside a worktree runs without the GSD hooks | `.planning/ROADMAP.md` line 434 (open); `.planning/STATE.md` line 262 | `grep`; `.claude/hooks` is absent in the lane worktree |
| S2 | Upstream code lives in a fork | `.claude/skills/upstream-contribution/SKILL.md` line 97 | `sed` |
| W1 | `/gsd-workstreams` is for concurrent milestone work; one milestone today | `.claude/commands/gsd-workstreams.md` lines 13 and 45; no `.planning/workstreams/` | `sed`, `ls .planning` |

GSD paths without a leading `.claude/` are under `.claude/` of the main checkout.

## Worktree facts (D-04)

- Branch check: passed. `git rev-parse HEAD` printed `abf12bee62e078cbcbf35ac4549fe51e09e54fc7`, the alternate base
  (parent of the plan commit), **not** the plan commit `81d08e9f`. The PLAN was therefore absent and was materialized
  from the object store.
- `git worktree list` at the start of Task 2:
  - `.claude/worktrees/agent-a2175ddf34105fbd4  0654f344 [worktree-agent-a2175ddf34105fbd4] locked`
  - `.claude/worktrees/lane-parallel-work  81d08e9f [gsd/phase-4-parallel-work]`
  - main checkout `abf12bee [gsd/phase-4-lint-launcher]`
- `git ls-files .claude`: `CLAUDE.md`, `settings.json` and `skills/` only (20 skill directories). No `gsd-core`,
  `commands` or `hooks` in either worktree.
- `gsd-tools query worktree.base-check --mode harness-worktree` in this worktree: `shouldDegrade: false`,
  `reason: fork-from-head-observed`, `forkRef: null`, `baseRefLayer: null`. The run left the ignored cache
  `.gsd/harness-fork-probe.json` in this worktree.
- The main checkout's `.claude/settings.local.json` line 227 sets `worktree.baseRef: "head"`.

## ADR-0029 answers (whole artifacts)

`.claude/skills/orchestrate-gsd/SKILL.md`

1. One purpose: yes. It holds how the orchestrating session runs GSD workflows where the project refines them.
2. Every rule written only here: **no, predates this task, unfixed.** "Starting a quick task or batch" steps 1 and 3
   state what the Working Rule "Starting quick tasks" of `.claude/CLAUDE.md` states, and "`/gsd-ship` is for phases
   only" repeats the Working Rule "Shipping". The new section cites owners; the STATE.md route names the row writer of
   Step 7 and the fail-safe of add-todo beside their owners because its steps depend on them (D-05). The hot-file list
   takes over from the work plan of 2026-12-20, a dated record.
3. Every link points to an owner: yes (`link-cycles` passes).
4. Name states the purpose: yes.

`.claude/CLAUDE.md`

1. One purpose: yes, the project instructions every session loads.
2. Every rule written only here: **no, predates this task, unfixed**, the two pairs above. This task changed only a
   generated row.
3. Links: yes. The Project Skills table is generated.
4. Name: yes.

## Verification

All on HEAD `5dc8a1953113bca382702e461c33326689ca4983` unless noted.

| Command | Result |
| --- | --- |
| PLAN.md Task 2 verify line 1, run with `zsh -f` (includes `mise x -- scripts/lint.sh`) | exit 0; the four probes print `[]`; `17 steps, 17 passed, 0 failed, 0 skipped` |
| `git merge-base HEAD origin/main` | exit 0, `abf12bee` |
| PLAN.md verify line 3 (allowlist diff from the merge base) | exit 0 |
| `mise x -- ./gradlew spotlessCheck --console=plain` | `BUILD SUCCESSFUL` |
| PLAN.md Task 1 verify lines, on `0654f344` | exit 0; lint subset 8 of 8 |

Two earlier full runs failed in `shell-tests` only (deviation 2): one before the Task 2 commit, one on `5dc8a195`.
Qodana does not apply: no Kotlin or Gradle file changed.

## Known Stubs

None.

## Next Phase Readiness

- No governed path in the diff (of `.claude/`, only `settings.json` is governed), so no `governance-approved` label.
- Settled after execution: a lane executor forks from the session's working directory with `worktree.baseRef: "head"`,
  so a second task on the same lane branch works once the orchestrator is in that lane's worktree. Line 11 of the work
  plan is updated (Orchestrator changes).
- `scripts/test-lint.sh` crashes intermittently when `PATH` resolves Homebrew `bash` 5.3 first on this machine
  (Darwin 27). `scripts/lint.sh` belongs to another lane, so nothing was changed; the todo "Make the shell tests pass
  under Homebrew bash" tracks it.

---
*Quick task: 261222-njy*
*Completed: 2026-12-22*

## Self-Check: PASSED

Both commits are ancestors of HEAD, both modified files and this summary exist, and nothing outside the task directory is
uncommitted.

## Orchestrator changes after execution

- The open point of Parallel lanes on the fork base is settled. The harness reads the Claude Code setting
  `worktree.baseRef`; this checkout sets it to `"head"` in its local settings, so the harness forks from the commit of
  the session's working directory. On 2026-12-22 an executor of the flaky-tests lane, dispatched after the session moved
  into that lane's worktree, started at the lane's plan commit: `git reflog show worktree-agent-a3b00d50495546173`
  printed `branch: Created from aa7848221cd88bf33e01701dd33b9bb901d0ab76`, the plan commit of quick task 261222-nt3
  on branch `gsd/phase-4-flaky-functional-tests`. The executor of this task started at abf12bee, which was both the
  main checkout's commit and `origin/main`, so it does not tell the two settings apart. The bullet now names the
  setting, says to move into the lane's worktree (or back to the main checkout for the first lane) before a dispatch,
  and keeps the recovery after exit 42.
- New bullet: a move of the session's working directory also moves every running agent that has no worktree of its
  own. The verifier of this task saw its working directory move into the flaky-tests lane on 2026-12-22.
- The work plan of 2026-12-20, line 11, now records that stages run as parallel lanes from 2026-12-22.
- The branch also carries the todo "Make the shell tests pass under Homebrew bash" and its Pending Todos line in
  `.planning/STATE.md`, captured through the add-todo workflow on the author's approval of 2026-12-22.

## Evidence ledger additions

| Claim | Evidence |
| --- | --- |
| A lane executor forks from the session's working directory with `worktree.baseRef: "head"` | reflog line above; `grep baseRef` of the main checkout's `.claude/settings.local.json` prints `"baseRef": "head"` |
| A move of the working directory moves an agent without its own worktree | the verifier's `pwd` printed `.claude/worktrees/lane-flaky-tests` during its run |
