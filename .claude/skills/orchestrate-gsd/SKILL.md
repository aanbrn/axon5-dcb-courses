---
name: orchestrate-gsd
description: How the orchestrating session runs GSD workflows where this project refines them. Use it when starting or proposing a quick task or batch, when running work in parallel, in a batch or in parallel lanes, when dispatching an executor or an agent that checks or reviews work, such as the plan checker, verifier or code reviewer, when merging the branch of an executor's worktree back, when an executor returns at a checkpoint, when a plan waits on someone outside the repository, when .planning/config.json changes, when the post-merge gate fails, when recording code review dispositions, when running /gsd-review or /gsd-verify-work, before the pull request of a phase or quick task merges, when shipping a phase, or when a workflow suggests the next step.
---

# Orchestrate GSD

This skill is for the orchestrating session, the one that runs a GSD workflow and dispatches its agents. It holds the
places where this project refines a workflow. Each refinement was approved by the author, and each rule carries the
record that prompted it.

## Ground rule

The refinements below are the approved exceptions to running a GSD workflow as written. For anything else that does not
fit a workflow, stop and ask the author.

When the verifier's MVP mode guard refuses a phase, because its `**Mode:** mvp` line stands over a goal that is not a
user story, stop and ask the author. Going past the guard is a deviation. The fix is that Mode line, changed through
`/gsd-phase` and never by hand. Reason: the verifications of phases 1 and 2 went past that guard; author decision of
2026-12-14.

## Starting a quick task or batch

1. Start `/gsd-quick` and `/gsd-quick-batch` with `--validate`, also when the Next Up block of a workflow, a todo or a
   plan names the command without the flag. `/gsd-quick-batch` rejects `--full`, so a batch always takes `--validate`.
2. When the author starts one of these commands without the flag, say so before the workflow goes on and ask whether to
   start it again with `--validate`. The workflow reads its flags only from the command line, and turning the mode on
   inside a run would be a deviation.
3. The description, and each item of a batch, names the owner of each rule it touches. The planner derives the
   `must_haves` from this text, and the plan checker and the verifier check against them, so a list of places lets work
   outside the list pass unseen.

Reason: neither command reads a default from `.planning/config.json` (`workflow.plan_check` and `workflow.verifier`
apply to phases), so only the flag turns the checks on. Batch 261219-gtj named the sections to move instead of its end
state, and its executors found agent procedures that no item covered, which took batch 261219-p70 to finish; author
decision of 2026-12-19.

## Parallel work

This section covers the ways GSD work runs side by side in this repository: the items of a quick batch, the lanes of one
orchestrating session, a second session for upstream work, and GSD workstreams, which the project does not use.

Some files are hot, so no two items of one batch, and no two lanes at once, edit them. They are `docs/tooling.md`,
`.claude/CLAUDE.md`, the map documents (`.planning/codebase/*.md`), `governance/governed-paths.txt`, `scripts/lint.sh`,
`scripts/doctor.sh`, `.planning/config.json`, `renovate.json5`, `.github/workflows/ci.yml`,
`CommandServiceConfigurationEnhancer.kt`, `RuleTagArchitectureTest.kt` and any ADR file. A new ADR number is hot too,
so an item that creates an ADR runs as its own quick task. A task that changes a map document or the `description` of a
project skill regenerates `.claude/CLAUDE.md` (ADR-0028), so it counts as one that edits that file.

Reason: the work plan of 2026-12-20 (`.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`). Batch 261219-gtj ran
its six items in six waves one after another, and its items regenerated the skills table in turn, while the six items of
261221-htk shared no file and ran in one wave.

### Quick batches

- Run independent quick tasks as one `/gsd-quick-batch`, started as "Starting a quick task or batch" says.
- Choose items whose files are disjoint and that share no hot file. After the planning wave, read the `planned_files`
  and the `wave` of each item in `.planning/quick-batches/<batch id>/BATCH.json`. Items that share a file run in later
  waves one after another, and an empty `planned_files` hides every overlap from that partition. Reason: batch
  261216-ann recorded an empty list for each of its five items (#181).
- Make one `gsd/phase-<N>-<slug>` branch (GH-07) from `origin/main` before the batch starts, because the batch workflow
  has no branching step. The whole batch ships as one pull request from that branch, as `ship-pull-request` says.
  Reason: each of the thirteen batches from 261212-hgf (#157) to 261221-htk (#244) shipped that way.
- An item that touches a governed path makes its merge back ask the author. Read the governed diff as "Executor
  worktrees" says before the author confirms. The one pull request of the batch then needs the label, handled as
  `merge-pull-request` says. Reason: items of 261219-gtj changed `scripts/doctor.sh`, and #212 carried the label.
- Before the pull request merges, run the check of "Verification before the merge" for every item directory of the
  batch. Reason: under `--validate` each item gets its own verifier report, six in 261221-htk (#244).
- When items move or split rules, have each item list in its SUMMARY the places outside its files that still copy or
  cite a moved rule. Run one follow-up quick task for them on the batch's branch before its pull request merges. Reason:
  the items of 261216-ann left such places and listed them (#181). 261216-gi1 and 261216-l5e repointed those of the next
  two batches inside their pull requests (#184, #185), while the copies that batch 261218-ts0 left (#206) needed a later
  pull request (#209).

### Parallel lanes

- One orchestrating session runs two queues of quick tasks, the lanes, side by side. Each task of a lane runs after the
  previous one, and the files of the two lanes stay apart. Reason: the work plan of 2026-12-20 offers lanes for stages
  that touch separate areas, when the author wants speed over one queue.
- Give each lane its own `gsd/phase-<N>-<slug>` branch from `origin/main` and its own executor worktrees. The second
  lane also needs a git worktree of its own for the orchestrator's records, because the main checkout holds the first
  lane's branch. That worktree has no GSD installation, only the tracked files of `.claude/`, so run `gsd-tools` from
  the installation of the main checkout. There the `gsd` check of `scripts/doctor.sh` fails and names an install command,
  which is not the fix. The agents of the second lane read and write only under the path of that worktree, except its
  executor, which works in its own. Reason: quick task 261222-njy, the first second lane.
- Dispatch a lane's executor as "Executor worktrees" says, with the lane's plan commit as `EXPECTED_BASE` in the
  embedded `worktree_branch_check` block, and merge its branch back with `gsd-tools query worktree.cleanup-wave` run
  from the lane's worktree.
- With the Claude Code setting `worktree.baseRef` set to `"head"`, the harness forks an executor's worktree from the
  commit that the session's working directory is on; with its default, `"fresh"`, it forks from `origin/<default>`. So
  before the orchestrator dispatches a lane's executor, it checks that setting, and stops and asks the author when it is
  not `"head"`. It then changes its working directory to that lane's worktree, the main checkout for the first lane,
  which is on the lane's plan commit. On a base mismatch the `worktree_branch_check` block halts the executor with exit
  42 before any commit, and the orchestrator recovers. Reason: quick task 261222-njy, where on 2026-12-22, with `"head"`
  set, an executor dispatched after the session moved into its lane's worktree started at that lane's plan commit (`git
  reflog` of its branch: created from the plan commit).
- Move between lanes only with `cd` into the lane's worktree, never with `EnterWorktree`. Reason: on 2026-12-24, with
  the lanes of quick tasks 261224-uyu and 261224-uh3, `EnterWorktree` pinned the session and every agent it dispatched
  to one worktree, so writes in the other lane's worktree were refused and the lanes stopped running side by side.
- A change of the session's working directory also moves every running agent that has no worktree of its own, such as a
  planner, plan checker or verifier of the other lane. Give each such agent the absolute path of its lane's worktree and
  tell it to run every command with that path, never in its current directory. Reason: quick task 261222-njy, where on
  2026-12-22 a verifier of one lane found its working directory in the other lane after the orchestrator moved.
- A lane starts its next task only when that task's files share no hot file with the task running in the other lane. A
  task that regenerates `.claude/CLAUDE.md` waits until the other lane's pull request that regenerates it has merged,
  and the two lanes never refresh the codebase map at once. Reason: the work plan of 2026-12-20.
- Each lane's pull request gets its own approval and label, and its own main CI check after the merge, as "Until the
  pull request merges" and "After the merge" of `merge-pull-request` say.

Two branches that each record a quick task or a batch both write `.planning/STATE.md`, so the pull request that merges
second conflicts with `main` on that file. Resolve the conflict and record nothing again. This route holds for a
quick-task branch and a batch branch, never for a phase branch.

1. Before the merge, read `git diff --merge-base origin/main -- .planning/STATE.md`. It may hold only record items:
   added Quick Tasks rows, the Last activity line with its front matter keys (`last_updated`, `state_head`,
   `last_activity`, `last_activity_desc`) and Pending Todos lines. With anything else, stop and ask the author.
2. Save each added Quick Tasks row of that diff, as the line stands in `git show HEAD:.planning/STATE.md`.
3. Merge `origin/main` into the branch.
4. Keep the side of `main` for `.planning/STATE.md`, then add every saved row after the last row that `main` has under
   Quick Tasks Completed, byte for byte.
5. Take the Last activity line and its front matter keys from the side with the newer `last_updated`.
6. Replace the body of Pending Todos with the `pending_todos_markdown` that `gsd-tools query init.todos` prints on the
   merged tree, as the `update_state` step of the add-todo workflow does. Leave the body alone when `pending_read_ok` is
   not `true`.
7. Check each saved row with `grep -Fx` on the merged file, then commit the merge.
8. Lint as `verify-before-commit` says, run the check of "Verification before the merge" (`verification.status`) again
   for the task, or for every item directory of the batch, and push as "A further push while auto-merge is on" of
   `ship-pull-request` says.

No row is authored here, so the rule of Step 7 of `.claude/gsd-core/workflows/quick.md` holds: a row is written only
through `quick-tasks-append`, and each saved row is the one that this command or `quick-batch complete` wrote. Running
the record step again instead would put the merge commit and the date of that day into the row, and the rows of a batch
come from `quick-batch complete`, not from that step.

Reason: in pull request #262 the record step changed only those parts of the file, and Step 7 of the quick workflow
takes the commit and the date itself. Quick task 261222-njy checked both.

### A second session for upstream work

- Run long upstream work next to a phase, such as a reproduction or an upstream pull request with its reviews, in a
  second Claude Code session. The upstream code lives in a fork, as `upstream-contribution` says.
- Start that session in the main checkout, and before any change give it a git worktree of its own on a new
  `gsd/phase-<N>-<slug>` branch from `origin/main`, set up as for a second lane. Keep every change of the session under
  that path, so the phase session keeps the main checkout and its branch to itself and the two never share a branch.
  Reason: a session started inside a worktree runs without the GSD hooks (`.planning/ROADMAP.md`, the follow-up of
  test 3 of the phase 1 UAT).
- It keeps apart from the phase as the lanes do, and resolves its `.planning/STATE.md` conflict with the route of
  Parallel lanes.

### GSD workstreams

Do not use `/gsd-workstreams` while the project has one milestone. It is for concurrent milestone work, each workstream
with its own milestone, so lanes and a second session cover the parallel work inside one milestone. Use it when a second
milestone is to run at the same time as the current one.

## Plan checker

- Before a phase installs one of the planned tools that `docs/tooling.md` lists, a blocking checkpoint of its plan asks
  the author to vet the tool and every package that it brings, and nothing is installed before the answer. Send a plan
  without that checkpoint back to the planner. Reason: the tool installs of phases 1 and 2 (plans 01-03 and 02-02).
- A plan-checker warning that `type="tracer"` is not a valid task type is a known false positive of GSD 1.24.0
  (UP-0031, open-gsd/gsd-core#7162). Keep the tracer and do not revise the plan for it.
- A revision prompt for other issues leaves this warning out and tells the planner to keep `type="tracer"`.
- When this warning is the only reason left after the last check, choose Force proceed. Every other issue still goes to
  the revision, as the workflow says.
- Drop this rule once UP-0031 is `fixed-upstream` and the project runs the fixed release.
- Reason: quick task 261211-k1a, where the revision changed the tracer to `auto` and the executor ran it without the
  tracer feedback gate, and quick task 261211-mho, where it was one of the two warnings left after the second check.

## Cross-AI plan review

- Run the review lane of `/gsd-review` in one Bash call whose timeout parameter is 1800000 ms. ADR-0055 says how long
  the lane runs and which cap the project settings set for a Bash call.
- When the lane refuses a prompt as too large, the limits are in ADR-0055.
- Reason: quick task 261210-fuf, which made Codex the default reviewer on 2026-12-10.

## Briefs of checking agents

- The brief that you write for every GSD agent that checks or reviews work, such as `gsd-plan-checker`, `gsd-verifier`
  and `gsd-code-reviewer`, cites the Confirmation section of
  `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md`. It asks the agent to answer the review
  questions of that section about each whole artifact that the checked plan or change creates or changes.
- The brief names the section and copies none of the questions, so it never carries an outdated set.
- The Codex lane of `/gsd-review` needs nothing here, because Codex reads `AGENTS.md` in this repository.
- Reason: quick task 261219-syb on 2026-12-19, where the plan checker did not apply the questions and the verifier
  applied them only because its brief was extended by hand; author decision of 2026-12-19.

## Executor dispatch context

- In every `gsd-executor` dispatch, the `<execution_context>` block lists these GSD files by absolute path of the main
  checkout, and tells the executor to read each one in full with the Read tool right after the worktree branch check,
  and to stop and report when one cannot be read:
  - `.claude/gsd-core/workflows/execute-plan.md`
  - `.claude/gsd-core/templates/summary.md`
  - `.claude/gsd-core/references/checkpoints.md`
  - `.claude/gsd-core/references/tdd.md`, when the plan is TDD-applicable
  - `.claude/gsd-core/references/worktree-path-safety.md`
  - `.claude/gsd-core/references/executor-examples.md`
- The small `<worktree_branch_check>` fragment stays embedded in the prompt, with the base SHA.
- Reason: `execute-phase` asks to inline these files verbatim, which is about 150 KB per prompt. That contradicts rule 2
  of its own required reading `context-budget.md`. The author chose the by-path form on 2026-11-29.
- Quick planner contributions (`loop render-hooks plan:pre`, entries with `kind == "contribution"` and
  `into == "planner"`) go to the planner as a short summary of each fragment plus the path of a file that holds the
  verbatim JSON. After the planner returns, check the plan for the `<threat_model>` block and for the detector outcomes
  before dispatching. Reason: evaluated in quick task 261204-i2i and approved on 2026-12-04.
- When a plan changes the git hook (`lefthook.yml` or a script it runs), the prompt tells the executor to prove the hook
  with `lefthook run pre-commit --no-auto-install` and never to install it, with `--colors off` for plain output. The
  author installs it once per clone. Reason: plan 01-08, because the hook lives in the shared `.git/hooks`, which every
  worktree sees.
- When the sandbox refuses the plan ledger in the shared `.git`, the executor measures `plan_head_before` and the
  commit count from the base SHA of the worktree branch check. Reason: plans 03-11 and 03-19.
- The prompt reminds the executor that each `verification[].kind` of the SUMMARY `coverage:` block holds one value of
  the enum in `.claude/gsd-core/templates/summary.md`, one value per entry: a `componentTest` run is `integration`, a
  grep or any other command is `other`. Reason: the phase 3 UAT, where the kinds `command`, `component` and
  `integration, command` sent tests 4 to 16 to a human pass despite passing evidence.
- When a plan creates or changes program code, the prompt tells the executor to read the Confirmation section of
  `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` before its first edit and to give the written
  answers of question 5 in the SUMMARY. Reason: quick task 261231-qfl, where most executors of 2026-12-28 to 2026-12-31
  never opened that ADR, while every verifier, whose brief names the section, did.

## Executor worktrees

- Dispatch every `gsd-executor` with `isolation: "worktree"`, which the GSD agent isolation guard requires.
- For a quick task, commit its PLAN first, and pass the plan commit and its parent as the allowed bases in the embedded
  worktree branch check.
- Merge the executor's branch back with `gsd-tools query worktree.cleanup-wave --manifest <file>`. Pass the manifest and
  the refs as literal values, so the merge hook of ADR-0015 can resolve them.
- When the merge brings governed files, read the governed diff of the branch (`git diff HEAD...<branch>`) before the
  author confirms the merge prompt.
- Reason: the agent git workflow of 2026-11-22 (pull request #15), and the governance hooks of ADR-0015 (phase 2, pull
  request #21).

## Checkpoint returns

After an executor returns at a checkpoint, run `git worktree list`.

- When its worktree is gone (it had no commit, and the harness removed it), dispatch a fresh continuation agent with the
  same base SHA and the checkpoint answer embedded.
- Send a message to the old agent only while its worktree still exists.
- Reason: plans 02-02 and 02-21 on 2026-11-23.

## External waits

- A plan that waits on someone outside the repository (forum moderation, a maintainer) halts at a checkpoint and does
  not hold the phase.
- File a todo that names the condition that brings it back.
- When the condition holds, resume the plan from the halted task with a continuation agent, as Checkpoint returns says.
  The resumed run replaces the halted SUMMARY.
- A UAT gap that waits on such an event is recorded the same way.
- Reason: plans 02-28 and 02-29 and the phase 2 UAT; author decision of 2026-12-14.

## Changing the GSD configuration

These steps carry out the policy decision of ADR-0004 for every change of `.planning/config.json`, whether
`/gsd-settings`, `/gsd-config`, a `config-set` call or the Edit tool makes it.

1. Change `.planning/config.json` and make the same change to `governance/gsd-config-policy.json`.
   `checkGsdConfigPolicy` passes only when the two agree. The author confirms the change when the ask rules of AIDEV-08
   or the hooks of ADR-0015 ask: at the edit, at the `config-set` call, or at the merge out of an agent worktree.
2. For a key whose reason is not obvious, record the decision in the same pull request, in the ADR that ADR-0004 names
   for the key (decision "the policy pins the whole file"). When that is ADR-0004 itself, add a `### Decision:` section
   under Decision Outcome. Give the decision and its reason, a revisit trigger under When to revisit, and the update
   note and date that `docs/templates/adr.md` asks for.
3. Before each commit, read `git diff -- .planning/config.json` and reset to its committed value every key that a GSD
   run wrote at runtime, for example `workflow._auto_chain_active` set to `true` by a run with `--auto`, as ADR-0004
   decides for such keys.
4. Ship the change in the pull request of its phase or quick task. Both files are governed paths (ADR-0001), so the
   label rule of `merge-pull-request` applies to that pull request.
5. When the change touches `effort`, run `node .claude/gsd-core/bin/gsd-tools.cjs effort sync --apply` in the main
   checkout once the change is there, and check the `effort:` line of the changed agent's file under `.claude/agents/`.
   The codebase mapper decision of ADR-0004 says why.

Reason: decision D-14 and ADR-0004. The steps moved here from ADR-0004 on 2026-12-19 (quick task 261219-gtm), because an
ADR holds the decision and a skill the procedure (ADR-0048).

## Post-merge gate

When the findings have an obvious in-place fix (no design choice and no conflict between plans), take the workflow's
"Fix now" path directly: fix it, commit it as `fix: resolve post-merge conflicts from wave {N}` and re-run the gate.
Ask the author only for a suppression, a change of a plan's must-have, a governed path, or conflicting plan intents.
Reason: Phase 3, wave 9, on 2026-11-29.

## Code review dispositions

- A later code review of the same phase reuses the finding IDs of an earlier one (WR-01, IN-01, ...), and the GSD
  disposition step keeps one row per ID, dropping the earlier row of a reused ID.
- Keep the rows of the earlier review. Record the findings of the new review in a section of the
  `<NN>-REVIEW-DISPOSITION.md` file of their own, headed with the review date and the diff base, that names the reused
  IDs.
- Reason: the phase 2 review of 2026-11-25.

## UAT in /gsd-verify-work

Batching the checkpoints deviates from the one-at-a-time rule of the workflow, so propose it at the start of the session
and get the author's yes first.

- Run the tests that sit behind the machine-provable checkpoints, and record each as a pass with the evidence.
- Mark the items that only CI can prove as blocked.
- Present the remaining checkpoints at once, each with a `file:line` pointer and what exactly to confirm.
- Reason: in the phase 3 UAT on 2026-11-30, 20 of 25 checkpoints were already proven by tests.
- Confirm a gap whose fix lives outside the repository (GitHub settings, a published post) against that live state,
  read-only, as a code gap is confirmed against HEAD. A claim of a SUMMARY never closes a gap. Reason: the phase 2
  re-verification of G-02-1, G-02-2 and G-02-5.

## Verification before the merge

- Earlier evidence still describes HEAD when `git diff --stat <commit of that run> HEAD -- <the paths it tested>` prints
  nothing. A re-verification then re-runs only what changed since (after documentation-only gap plans, only the new
  tooling), and a green CI job at a commit with that empty diff stands in for a local run while the local Docker engine
  is down. Reason: the re-verifications of phases 2 and 3.
- When a file that the verifier covered changes after the verification, a fix for a CI failure included, the verifier
  runs again before the merge: for a quick task through `.claude/gsd-core/workflows/quick/steps/quick-verification.md`,
  for a phase through `/gsd-execute-phase N`, which resumes at the verification gates. Push the fix together with the new
  report, so that auto-merge cannot merge the fix alone.
- Before the pull request merges, this command must not report `stale` for the quick or phase directory:
  `node .claude/gsd-core/bin/gsd-tools.cjs query verification.status <dir>`. For a quick task its `next_command` names
  `/gsd-execute-phase`, which does not apply. A quick task ships as `ship-pull-request` says, and this check runs before
  its step that turns auto-merge on. Its branch gets no ship-note commit to `STATE.md`, because the quick workflow's
  docs commit records the task.
- The check holds until the task's own pull request merges. A later task that changes a covered file makes the merged
  report stale again, and that report stays as it is: 261211-k1a reports `stale` again since pull request #144.
- Reason: quick task 261211-k1a, where the wait-test fix `f088a0eb` landed after the verification and the report went
  stale (repaired in pull request #143).

## Next-step suggestions

Before naming `/gsd-audit-milestone`, check `ROADMAP.md` for unfinished phases of the milestone. While any remain, suggest
the per-phase next step instead, even when a workflow's Next Up block offers the audit. When the author runs the audit
in the middle of a milestone, stop and ask instead of improvising a scope or a file name. Reason: 2026-11-23. The rename
of that interim audit is a pending todo.

After a phase merges, the next step is a full `/gsd-map-codebase` run (the Refresh choice), committed on the branch of the
next phase, before `/gsd-discuss-phase`, even when a workflow's Next Up block names the discussion. Then regenerate
`.claude/CLAUDE.md` (ADR-0028), read the diff of the map against its committed version, and fix, in a follow-up commit
on that branch, any line that lost a citation or a line routed by hand, or that restates a rule another artifact owns.
Reason: ADR-0004, author decision of 2026-12-17.

At the same phase start, re-select the agent skills with the `select-agent-skills` skill. Reason: author decision of
2026-12-20 (quick tasks 261220-rqq and 261221-9zi).

## Shipping a phase

- `/gsd-ship` is for phases only.
- The merge waits for the check of "Verification before the merge" above.
- At `ship:pre`, the `reconcile-knowledge` capability injects the reconciliation. When the doctor step
  `gsd-capabilities` warns for this checkout, install the capability first (`docs/tooling.md`, "Knowledge
  reconciliation"), or run the skill by hand before the push. In a linked worktree without GSD that step skips, so look
  for the capability in the output of `loop render-hooks ship:pre --raw` there. The worktree of an executor never ships
  and needs neither GSD nor the capability.
- After the merge, follow step 9 of the `reconcile-knowledge` skill ("After the merge"), then the section "After the
  merge" of `merge-pull-request` and the section "Cleaning up after the merge" of `ship-pull-request`.
