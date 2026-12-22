---
name: ship-pull-request
description: How the session ships a branch of this repository through a pull request, from the push to the cleanup after the merge, with squash auto-merge, the author's approval of each pull request, the governance-approved label, a further push while auto-merge is on, the wait for the checks and the main CI run after the merge, and leaving the worktree. Use it when a quick-task or docs branch is ready to ship, while any pull request of the repository waits to merge, a phase pull request included, and after one merges.
---

# Ship a pull request

This skill takes a branch of this repository from the push to the cleanup after its pull request merges. Its first
section ships a quick-task or docs branch. The other sections hold for every pull request of the repository, a phase
pull request that `/gsd-ship` opened included.

## Shipping a quick-task or docs branch

1. Push the `gsd/phase-<N>-<slug>` branch.
2. Run `gh pr create` with a Summary section, a Verification section and the Claude Code footer. Keep `owner/repo#N`
   references and upstream URLs out of the body, because GitHub would cross-reference the upstream thread.
3. Run `gh pr merge --squash --auto`. The rules of "Until the pull request merges" hold until it merges.
4. Add no ship-note commit to `STATE.md`. The quick workflow's docs commit records the task.
5. After the merge, take the steps of "After the merge".

## Until the pull request merges

These rules hold for every pull request of the repository until it merges.

- The author's merge approval covers only the pull requests that it names. "Merge without waiting" means no further
  confirmation: auto-merge once `ci-success` and `governance-success` are green, and never bypass the `main` ruleset.
- Wait for the required checks with `gh pr checks <N> --required --watch`. Triage a failed check as
  `triage-ci-failures` says before you change anything. With auto-merge on, read
  `gh pr view <N> --json state,mergeCommit` in a loop with an upper bound until the state is `MERGED`, and keep the
  merge commit for "After the merge".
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
- A further commit is to be pushed to a pull request whose auto-merge is enabled. Turn auto-merge off first.
  - Run `gh pr merge <N> --disable-auto`, then `gh pr view <N> --json state,autoMergeRequest`. It must show the state
    `OPEN` and no auto-merge request (`autoMergeRequest` is null).
  - Push, then enable auto-merge again with `gh pr merge <N> --squash --auto` once the branch holds everything that
    should merge.
  - When the state is `MERGED`, the commits go to `main` in a new pull request from a new `gsd/phase-<N>-<slug>` branch,
    as pull request #169 did.
  - Why: with auto-merge on, GitHub squash-merges as soon as `ci-success` and `governance-success` pass and then
    deletes the head branch (`delete_branch_on_merge`). A push after that still succeeds: it recreates the branch with
    no pull request, and its commits never reach `main`.
  - Reason: pull request #168 merged on 2026-12-14 before two further pushes to its branch, whose commits reached `main`
    only through pull request #169.

## After the merge

1. Find the run of `.github/workflows/ci.yml` for the merge commit with
   `gh run list --branch main --workflow ci.yml --commit <merge commit> --json databaseId,status,conclusion`. List it
   again in a loop with an upper bound until it appears, and wait for it with `gh run watch <id> --exit-status`.
2. When it fails, fix `main` first, before other work goes on: triage the failure as `triage-ci-failures` says and ship
   the fix from a new `gsd/phase-<N>-<slug>` branch. Reason: pull request #157 merged green on 2026-12-12, the CI run on
   `main` then failed on a flaky test, and the next quick task started before anyone saw it (the author's feedback of
   2026-12-12).
3. Leave the worktree as "Leaving a worktree" says.

## Leaving a worktree

While the session sits in a worktree, the sandbox refuses git aimed at the main checkout, so take these steps yourself
once the pull request has merged.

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
