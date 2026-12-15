---
name: orchestrate-gsd
description: How the orchestrating session of this repository runs GSD workflows where the project refines them. Use it when dispatching gsd-executor agents in /gsd-execute-phase or /gsd-quick, when an executor returns at a checkpoint, when a plan waits on someone outside the repository, when a change to GitHub or a third-party service needs the author's approval, when a CI check or the post-merge gate fails, when recording the dispositions of a code review, when running /gsd-verify-work, when shipping a phase or a quick-task or docs branch, or when a workflow suggests the next step.
---

# Orchestrate GSD

This skill is for the orchestrating session, the one that runs a GSD workflow and dispatches its agents. It holds the
places where this project refines a workflow. Each refinement was approved by the author, and each rule carries the
record that prompted it.

## Ground rule

The "No deviation from GSD" rule of `.claude/CLAUDE.md` holds. The refinements below are the approved exceptions. For
anything else that does not fit a workflow, stop and ask the author.

## Plan checker

- A plan-checker warning that `type="tracer"` is not a valid task type is a known false positive of GSD 1.24.0
  (UP-0031, open-gsd/gsd-core#7162). Keep the tracer and do not revise the plan for it.
- A revision prompt for other issues leaves this warning out and tells the planner to keep `type="tracer"`.
- When this warning is the only reason left after the last check, choose Force proceed. Every other issue still goes to
  the revision, as the workflow says.
- Drop this rule once UP-0031 is `fixed-upstream` and the project runs the fixed release.
- Reason: quick task 261211-k1a, where the revision changed the tracer to `auto` and the executor ran it without the
  tracer feedback gate, and quick task 261211-mho, where it was one of the two warnings left after the second check.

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

## Checkpoint returns

After an executor returns at a checkpoint, run `git worktree list`.

- When its worktree is gone (it had no commit, and the harness removed it), dispatch a fresh continuation agent with the
  same base SHA and the checkpoint answer embedded.
- Send a message to the old agent only while its worktree still exists.
- Reason: plans 02-02 and 02-21 on 2026-11-23.

## Post-merge gate

When the findings have an obvious in-place fix (no design choice and no conflict between plans), take the workflow's
"Fix now" path directly: fix it, commit it as `fix: resolve post-merge conflicts from wave {N}` and re-run the gate.
Ask the author only for a suppression, a change of a plan's must-have, a governed path, or conflicting plan intents.
Reason: Phase 3, wave 9, on 2026-11-29.

## UAT in /gsd-verify-work

Batching the checkpoints deviates from the one-at-a-time rule of the workflow, so propose it at the start of the session
and get the author's yes first.

- Run the tests that sit behind the machine-provable checkpoints, and record each as a pass with the evidence.
- Mark the items that only CI can prove as blocked.
- Present the remaining checkpoints at once, each with a `file:line` pointer and what exactly to confirm.
- Reason: in the phase 3 UAT on 2026-11-30, 20 of 25 checkpoints were already proven by tests.

## Verification before the merge

- When a file that the verifier covered changes after the verification, a fix for a CI failure included, the verifier
  runs again before the merge: for a quick task through `.claude/gsd-core/workflows/quick/steps/quick-verification.md`,
  for a phase through `/gsd-execute-phase N`, which resumes at the verification gates. Push the fix together with the new
  report, so that auto-merge cannot merge the fix alone.
- Before the pull request merges, this command must not report `stale` for the quick or phase directory:
  `node .claude/gsd-core/bin/gsd-tools.cjs query verification.status <dir>`. For a quick task its `next_command` names
  `/gsd-execute-phase`, which does not apply.
- The check holds until the task's own pull request merges. A later task that changes a covered file makes the merged
  report stale again, and that report stays as it is: 261211-k1a reports `stale` again since pull request #144.
- Reason: quick task 261211-k1a, where the wait-test fix `f088a0eb` landed after the verification and the report went
  stale (repaired in pull request #143).

## Next-step suggestions

Before naming `/gsd-audit-milestone`, check `ROADMAP.md` for unfinished phases of the milestone. While any remain, suggest
the per-phase next step instead, even when a workflow's Next Up block offers the audit. When the author runs the audit
in the middle of a milestone, stop and ask instead of improvising a scope or a file name. Reason: 2026-11-23. The rename
of that interim audit is a pending todo.

## Shipping a phase

- `/gsd-ship` is for phases only (`.claude/CLAUDE.md`, "Working Rules").
- The merge waits for the check of "Verification before the merge" above.
- At `ship:pre`, the `reconcile-knowledge` capability injects the reconciliation. When the doctor step
  `gsd-capabilities` warns for this checkout, install the capability first (`docs/tooling.md`, "Knowledge
  reconciliation"), or run the skill by hand before the push.
- After the merge, follow step 9 of the `reconcile-knowledge` skill ("After the merge") and the cleanup of
  `.claude/CLAUDE.md`, "Agent Git Workflow".

## Shipping a quick-task or docs branch

This is the procedure behind the shipping rule of `.claude/CLAUDE.md`, "Working Rules".

1. Push the `gsd/phase-<N>-<slug>` branch.
2. Run `gh pr create` with a Summary section, a Verification section and the Claude Code footer. Keep `owner/repo#N`
   references and upstream URLs out of the body, because GitHub would cross-reference the upstream thread.
3. When the task has a `VERIFICATION.md`, check `verification.status` as "Verification before the merge" says, and
   verify again before the merge when it reports `stale`.
4. Run `gh pr merge --squash --auto`. The rules at the end of this section hold until it merges.
5. Add no ship-note commit to `STATE.md`. The quick workflow's docs commit records the task.
6. Do the cleanup of `.claude/CLAUDE.md`, "Agent Git Workflow", after the merge.

The author's merge approval covers only the pull requests that it names. "Merge without waiting" means no further
confirmation: auto-merge once `ci-success` and `governance-success` are green, and never bypass the `main` ruleset.

Until the pull request merges, two rules hold.

- The author adds the `governance-approved` label after `governance-success` already failed for the missing label.
  Before waiting on auto-merge, confirm that a governance run started after the label passed.
  - Run `gh pr checks <N> --required`. It must show `governance-success` passing.
  - When it does not, list the runs with
    `gh run list --workflow governance.yml --branch <head branch> --json databaseId,createdAt,status,conclusion`
    and take the newest one created after the label. The label time is the `labeled` event of
    `gh api 'repos/{owner}/{repo}/issues/<N>/timeline'`. Rerun that run with `gh run rerun <id>` when it failed or was
    cancelled.
  - When no run started after the label, ask the author. Never rerun a run created before the label, and never add
    the label yourself, because the label is the author's approval.
  - Why: the label starts a new run of `.github/workflows/governance.yml`, whose `pull_request` types include
    `labeled`. `scripts/governance/check-pr.sh` reads the labels from the event payload
    (`github.event.pull_request.labels`, passed as `PR_LABELS_JSON`), and a rerun replays the payload of its original
    event, so a rerun of the failed run fails again. A later event of the same pull request cancels a governance run
    still in progress (`cancel-in-progress`), so the run that counts is the newest one created after the label.
  - Reason: pull request #168 on 2026-12-14. The run of its opening failed without the label, the author added the
    label three minutes later, and the run of the `labeled` event turned `governance-success` green.
- A further commit is to be pushed to a pull request whose auto-merge is enabled (step 4). Turn auto-merge off first.
  - Run `gh pr merge <N> --disable-auto`, then `gh pr view <N> --json state,autoMergeRequest`. It must show the state
    `OPEN` and no auto-merge request (`autoMergeRequest` is null).
  - Push, then enable auto-merge again with step 4 once the branch holds everything that should merge. A fix after the
    verification also follows "Verification before the merge".
  - When the state is `MERGED`, the commits go to `main` in a new pull request from a new `gsd/phase-<N>-<slug>` branch,
    as pull request #169 did.
  - Why: with auto-merge on, GitHub squash-merges as soon as `ci-success` and `governance-success` pass and then
    deletes the head branch (`delete_branch_on_merge`). A push after that still succeeds: it recreates the branch with
    no pull request, and its commits never reach `main`.
  - Reason: pull request #168 merged on 2026-12-14 before two further pushes to its branch, whose commits reached `main`
    only through pull request #169.
