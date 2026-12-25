---
name: merge-pull-request
description: How a pull request of this repository reaches its merge and what follows it, with the maintainer's approval of each pull request, the wait for the required checks, the governance-approved label and the governance rerun after it, and the main CI run of the merge commit. Use it while any pull request of the repository waits to merge, whoever opened it, the session's own branch, a phase, Renovate or a contributor, and right after one merges.
---

# Merge a pull request

This skill holds the rules that every pull request of this repository follows from the moment it waits to merge until
`main` is green after the merge, whoever opened it. The maintainer is the maintainer of this repository, the author,
and never the person who opened the pull request: only the maintainer approves a merge and adds the label.

## Until the pull request merges

- The maintainer's merge approval covers only the pull requests that it names. "Merge without waiting" means no further
  confirmation: auto-merge once `ci-success` and `governance-success` are green, and never bypass the `main` ruleset.
- Wait for the required checks with `gh pr checks <N> --required --watch`. Triage a failed check as
  `triage-ci-failures` says before you change anything. With auto-merge on, read
  `gh pr view <N> --json state,mergeCommit` in a loop with an upper bound until the state is `MERGED`, and keep the
  merge commit for "After the merge".
- The governance job fails a pull request whose title is outside the form of ADR-0049, among them the title
  `Phase <N>: <name>` that `/gsd-ship` gives a phase pull request. Give a pull request of the session's own, a phase
  pull request included, a title in that form with `gh pr edit <N> --title '<title>'` as soon as it is open. Its
  `edited` event starts a new governance run, and that run counts: a rerun of the failed run replays the old title
  and fails again.
- The maintainer adds the `governance-approved` label after `governance-success` already failed for the missing label.
  Before waiting on auto-merge, confirm that a governance run started after the label passed.
  - Run `gh pr checks <N> --required`. It must show `governance-success` passing.
  - When it does not, list the runs with
    `gh run list --workflow governance.yml --branch <head branch> --json databaseId,createdAt,status,conclusion`
    and take the newest one created after the label. The label time is the `labeled` event of
    `gh api 'repos/{owner}/{repo}/issues/<N>/timeline'`. Rerun that run with `gh run rerun <id>` when it failed or was
    cancelled.
  - When no run started after the label, ask the maintainer. Never rerun a run created before the label, and never add
    the label yourself, because the label is the maintainer's approval.
  - Why: the label starts a new run of `.github/workflows/governance.yml`, whose `pull_request` types include
    `labeled`. `scripts/governance/check-pr.sh` reads the labels from the event payload
    (`github.event.pull_request.labels`, passed as `PR_LABELS_JSON`), and a rerun replays the payload of its original
    event, so a rerun of the failed run fails again. A later event of the same pull request cancels a governance run
    still in progress (`cancel-in-progress`), so the run that counts is the newest one created after the label.
  - Reason: pull request #168 on 2026-12-14. The run of its opening failed without the label, the maintainer added the
    label three minutes later, and the run of the `labeled` event turned `governance-success` green.

## After the merge

1. Find the run of `.github/workflows/ci.yml` for the merge commit with
   `gh run list --branch main --workflow ci.yml --commit <merge commit> --json databaseId,status,conclusion`. List it
   again in a loop with an upper bound until it appears, and wait for it with `gh run watch <id> --exit-status`.
2. When it fails, fix `main` first, before other work goes on: triage the failure as `triage-ci-failures` says and ship
   the fix from a new `gsd/phase-<N>-<slug>` branch. Reason: pull request #157 merged green on 2026-12-12, the CI run on
   `main` then failed on a flaky test, and the next quick task started before anyone saw it (the author's feedback of
   2026-12-12).
