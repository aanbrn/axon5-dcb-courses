---
name: orchestrate-gsd
description: How the orchestrating session of this repository runs GSD workflows where the project refines them. Use it when dispatching gsd-executor agents in /gsd-execute-phase or /gsd-quick, when an executor returns at a checkpoint, when the post-merge gate fails, when running /gsd-verify-work, when shipping a phase or a quick-task or docs branch, or when a workflow suggests the next step.
---

# Orchestrate GSD

This skill is for the orchestrating session, the one that runs a GSD workflow and dispatches its agents. It holds the
places where this project refines a workflow. Each refinement was approved by the author, and each rule carries the
record that prompted it.

## Ground rule

The "No deviation from GSD" rule of `.claude/CLAUDE.md` holds. The refinements below are the approved exceptions. For
anything else that does not fit a workflow, stop and ask the author.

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

## Next-step suggestions

Before naming `/gsd-audit-milestone`, check `ROADMAP.md` for unfinished phases of the milestone. While any remain, suggest
the per-phase next step instead, even when a workflow's Next Up block offers the audit. When the author runs the audit
in the middle of a milestone, stop and ask instead of improvising a scope or a file name. Reason: 2026-11-23. The rename
of that interim audit is a pending todo.

## Shipping a phase

- `/gsd-ship` is for phases only (`.claude/CLAUDE.md`, "Working Rules").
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
3. Run `gh pr merge --squash --auto`.
4. Add no ship-note commit to `STATE.md`. The quick workflow's docs commit records the task.
5. Do the cleanup of `.claude/CLAUDE.md`, "Agent Git Workflow", after the merge.

The author's merge approval covers only the pull requests that it names. "Merge without waiting" means no further
confirmation: auto-merge once `ci-success` and `governance-success` are green, and never bypass the `main` ruleset.
