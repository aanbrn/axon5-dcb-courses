---
name: orchestrate-gsd
description: How the orchestrating session runs GSD workflows where this project refines them. Use it when starting or proposing a quick task or batch, when dispatching an executor or an agent that checks or reviews work, such as the plan checker, verifier or code reviewer, when an executor returns at a checkpoint, when a plan waits on someone outside the repository, when a change to GitHub or a third-party service needs the author's approval, when .planning/config.json changes, when a CI check or the post-merge gate fails, when recording code review dispositions, when running /gsd-review or /gsd-verify-work, when shipping a phase, quick task or docs branch, or when a workflow suggests the next step.
---

# Orchestrate GSD

This skill is for the orchestrating session, the one that runs a GSD workflow and dispatches its agents. It holds the
places where this project refines a workflow. Each refinement was approved by the author, and each rule carries the
record that prompted it.

## Ground rule

The "No deviation from GSD" rule of `.claude/CLAUDE.md` holds. The refinements below are the approved exceptions. For
anything else that does not fit a workflow, stop and ask the author.

When the verifier's MVP mode guard refuses a phase, because its `**Mode:** mvp` line stands over a goal that is not a
user story, stop and ask the author. Going past the guard is a deviation. The fix is that Mode line, changed through
`/gsd-phase` and never by hand. Reason: the verifications of phases 1 and 2 went past that guard; author decision of
2026-12-14.

## Starting a quick task or batch

This is the procedure behind the rule "Starting quick tasks" of `.claude/CLAUDE.md`, "Working Rules".

1. Add `--validate` to every `/gsd-quick` and `/gsd-quick-batch` that you start or propose, also when the Next Up block
   of a workflow, a todo or a plan names the command without it. `/gsd-quick --full` includes the flag, and
   `/gsd-quick-batch` rejects `--full`.
2. When the author starts one of these commands without the flag, say so before the workflow goes on and ask whether to
   start it again with `--validate`. The workflow reads its flags only from the command line, and turning the mode on
   inside a run would be a deviation.
3. Write the description, and each item of a batch, as the end state: what is true when the work is done, the owner of
   each rule it touches (the Working Rule "Coupling and cohesion"), and the commands that prove it. Name places to edit
   only as examples. The planner derives the `must_haves` from this text, and the plan checker and the verifier check
   against them, so a list of places lets work outside the list pass unseen.

Reason: neither command reads a default from `.planning/config.json` (`workflow.plan_check` and `workflow.verifier`
apply to phases), so only the flag turns the checks on. Batch 261219-gtj named the sections to move instead of its end
state, and its executors found agent procedures that no item covered, which took batch 261219-p70 to finish; author
decision of 2026-12-19.

## Plan checker

- A plan-checker warning that `type="tracer"` is not a valid task type is a known false positive of GSD 1.24.0
  (UP-0031, open-gsd/gsd-core#7162). Keep the tracer and do not revise the plan for it.
- A revision prompt for other issues leaves this warning out and tells the planner to keep `type="tracer"`.
- When this warning is the only reason left after the last check, choose Force proceed. Every other issue still goes to
  the revision, as the workflow says.
- Drop this rule once UP-0031 is `fixed-upstream` and the project runs the fixed release.
- Reason: quick task 261211-k1a, where the revision changed the tracer to `auto` and the executor ran it without the
  tracer feedback gate, and quick task 261211-mho, where it was one of the two warnings left after the second check.

## Cross-AI plan review

- Run the review lane of `/gsd-review` in one Bash call whose timeout parameter is 1800000 ms. The lane runs up to 20
  minutes, and the project settings let a Bash call run 30 minutes (`BASH_MAX_TIMEOUT_MS`, ADR-0004).
- When the lane refuses a prompt as too large, the limits are in `docs/tooling.md`, section "Reviews".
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
  with `lefthook run pre-commit --no-auto-install` and never to install it. The author installs it once per clone.
  Reason: plan 01-08, because the hook lives in the shared `.git/hooks`, which every worktree sees.
- When the sandbox refuses the plan ledger in the shared `.git`, the executor measures `plan_head_before` and the
  commit count from the base SHA of the worktree branch check. Reason: plans 03-11 and 03-19.
- The prompt reminds the executor that each `verification[].kind` of the SUMMARY `coverage:` block holds one value of
  the enum in `.claude/gsd-core/templates/summary.md`, one value per entry: a `componentTest` run is `integration`, a
  grep or any other command is `other`. Reason: the phase 3 UAT, where the kinds `command`, `component` and
  `integration, command` sent tests 4 to 16 to a human pass despite passing evidence.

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
- File a todo that names the condition that brings it back. This is the one exception of "No half measures" in
  `.claude/CLAUDE.md`, which holds its wording.
- When the condition holds, resume the plan from the halted task with a continuation agent, as Checkpoint returns says.
  The resumed run replaces the halted SUMMARY.
- A UAT gap that waits on such an event is recorded the same way.
- Reason: plans 02-28 and 02-29 and the phase 2 UAT; author decision of 2026-12-14.

## Changes to GitHub or a third-party service

- Present the exact read-only dry-run delta of the change in a blocking decision.
- After the author approves, apply the approved change yourself. The author types only secret values, at a prompt or
  piped from their generator, and you never print or store them.
- Then verify read-only and record each item as done, or as External waits says when it waits on an outside event.
- Reason: plan 01-14; author decision of 2026-12-14.

## Changing the GSD configuration

These steps carry out the policy decision of ADR-0004 for every change of `.planning/config.json`, whether
`/gsd-settings`, `/gsd-config`, a `config-set` call or the Edit tool makes it.

1. Change `.planning/config.json` and make the same change to `governance/gsd-config-policy.json`.
   `checkGsdConfigPolicy` passes only when the two agree. The author confirms the change when the ask rules of AIDEV-08
   or the hooks of ADR-0015 ask: at the edit, at the `config-set` call, or at the merge out of an agent worktree.
2. For a key whose reason is not obvious, record the decision in ADR-0004 in the same pull request: a `### Decision:`
   section under Decision Outcome with the decision and its reason, a revisit trigger under When to revisit, and the
   update note and date that `docs/templates/adr.md` asks for.
3. Before each commit, read `git diff -- .planning/config.json` and reset to its committed value every key that a GSD
   run wrote at runtime, for example `workflow._auto_chain_active` set to `true` by a run with `--auto`, as ADR-0004
   decides for such keys.
4. Ship the change in the pull request of its phase or quick task. Both files are governed paths, so that pull request
   needs the author's `governance-approved` label (ADR-0001).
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

## CI failures

- Read the conclusion of a step from the step list of the jobs API
  (`gh api repos/{owner}/{repo}/actions/jobs/<job id>`), because a raw log shows the command of a step, not its name.
  Read a raw log through `gh api` with `--allow-escape-sequences`.
- Before treating a failure as an infrastructure flake, re-run the failed job on the same SHA. Success confirms the
  flake. A failure with the same signature (for example the HTTP 429 text of a rate limit) is that cause again. A
  failure without it refutes the diagnosis, so handle it as a defect.
- After a failed run of the Gradle wrapper validation workflow on `main`, re-run it (`gh run rerun <id>`), then start
  the Scorecard workflow (`gh workflow run scorecard.yml`), whose wait job finds the successful re-run. The headers of
  `.github/workflows/gradle-wrapper-validation.yml` and `.github/workflows/scorecard.yml` give the design. Reason: quick
  task 261211-k1a.
- Reason: plan 02-30.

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

After a phase merges, the next step is a full `/gsd-map-codebase` run (the Refresh choice), committed on the branch of the
next phase, before `/gsd-discuss-phase`, even when a workflow's Next Up block names the discussion. Then regenerate
`.claude/CLAUDE.md` (ADR-0028), read the diff of the map against its committed version, and fix, in a follow-up commit
on that branch, any line that lost a citation or a line routed by hand, or that restates a rule another artifact owns.
Reason: ADR-0004, author decision of 2026-12-17.

## Shipping a phase

- `/gsd-ship` is for phases only (`.claude/CLAUDE.md`, "Working Rules").
- The merge waits for the check of "Verification before the merge" above.
- At `ship:pre`, the `reconcile-knowledge` capability injects the reconciliation. When the doctor step
  `gsd-capabilities` warns for this checkout, install the capability first (`docs/tooling.md`, "Knowledge
  reconciliation"), or run the skill by hand before the push.
- After the merge, follow step 9 of the `reconcile-knowledge` skill ("After the merge"), then "Leaving a worktree"
  below.

## Shipping a quick-task or docs branch

This is the procedure behind the shipping rule of `.claude/CLAUDE.md`, "Working Rules".

1. Push the `gsd/phase-<N>-<slug>` branch.
2. Run `gh pr create` with a Summary section, a Verification section and the Claude Code footer. Keep `owner/repo#N`
   references and upstream URLs out of the body, because GitHub would cross-reference the upstream thread.
3. When the task has a `VERIFICATION.md`, check `verification.status` as "Verification before the merge" says, and
   verify again before the merge when it reports `stale`.
4. Run `gh pr merge --squash --auto`. The rules at the end of this section hold until it merges.
5. Add no ship-note commit to `STATE.md`. The quick workflow's docs commit records the task.
6. After the merge, leave the worktree as "Leaving a worktree" below says.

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

## Leaving a worktree

While the session sits in a worktree, git in the main checkout is refused (`.claude/CLAUDE.md`, "Working Rules"), so
take these steps yourself once the pull request has merged.

1. Leave the worktree with `ExitWorktree` (`action: remove`). Pass `discard_changes: true` only when its branch is
   already squash-merged.
2. In the main checkout, check `git status --short`.
3. Run `git pull --ff-only`.
4. Delete the local branch.
5. Run `git fetch --prune`.
6. When `mise.toml` or `mise.lock` changed, run `mise install`.

When the human deleted the session's worktree, run `ExitWorktree` (`action: keep`) before `EnterWorktree` creates a new
one.

Reason: the agent git workflow of 2026-11-22 (pull request #15).
