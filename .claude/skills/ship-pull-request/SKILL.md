---
name: ship-pull-request
description: How the session ships its own branch of this repository through a pull request, with the push, the pull request body, squash auto-merge, a further push while auto-merge is on, and leaving the worktree after the merge. Use it when a quick-task or docs branch is ready to ship, before a further push to a pull request whose auto-merge is on, and when the pull request of a branch that the session worked on in a worktree has merged.
---

# Ship a pull request

This skill takes a branch of the session's own from the push to the cleanup after its pull request merges, a phase
pull request that `/gsd-ship` opened included for its last two sections. The rules that every pull request of the
repository follows until it merges and right after are the `merge-pull-request` skill.

## Shipping a quick-task or docs branch

1. Push the `gsd/phase-<N>-<slug>` branch.
2. Run `gh pr create` with a title in the form that ADR-0049 decides and a body with a Summary section, a Verification
   section and the Claude Code footer. Keep `owner/repo#N` references and upstream URLs out of the body, because
   GitHub would cross-reference the upstream thread.
3. Run `gh pr merge --squash --auto`.
4. Until it merges and right after, follow `merge-pull-request`.
5. Clean up as "Leaving a worktree" says, also when the task had no worktree.

## A further push while auto-merge is on

A further commit is to be pushed to a pull request whose auto-merge is enabled. Turn auto-merge off first.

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

## Leaving a worktree

While the session sits in a worktree, the sandbox refuses git aimed at the main checkout, so take these steps yourself
once the pull request has merged.

1. When the session entered the worktree with `EnterWorktree`, leave it with `ExitWorktree` (`action: remove`). Pass
   `discard_changes: true` only when its branch is already squash-merged.
2. In the main checkout, check `git status --short`, and switch to `main` when the branch of the task is checked out
   there.
3. Run `git pull --ff-only`.
4. Remove every other worktree of the task with `git worktree remove`, then delete the local branches of the task.
5. Run `git fetch --prune`.
6. When `mise.toml` or `mise.lock` changed, run `mise install`.
7. Delete what else the task left on the disk: scratch clones, logs, the manifests of worktree merges, Docker volumes,
   and a Qodana work directory other than the default one of `scripts/qodana.sh`.

When the human deleted the session's worktree, run `ExitWorktree` (`action: keep`) before `EnterWorktree` creates a new
one.

Reason: the agent git workflow of 2026-11-22 (pull request #15), and for step 7 the disk on 2026-12-28, when 17 of
460 GB were free and Qodana work directories of closed tasks and temporary clones held about 34 GB.
