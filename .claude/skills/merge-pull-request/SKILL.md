---
name: merge-pull-request
description: How a pull request of this repository reaches its merge and what follows it, with the maintainer's approval of each pull request, the wait for the required checks, the governance run that counts for the merge, the governance-approved label, and the main CI run of the merge commit. Use it while any pull request of the repository waits to merge, whoever opened it, the session's own branch, a phase, Renovate or a contributor, and right after one merges.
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
- The governance run that counts is the newest one of the head commit. It alone decides: an older run changes nothing,
  whatever its result, however late it ends, and even when it is rerun. The comment on the concurrency group of
  `.github/workflows/governance.yml` says why.
  - Find it with
    `gh run list --workflow governance.yml --commit <head commit> --json number,databaseId,createdAt,status,conclusion`.
    It is the run with the highest `number`. Runs that start together can share their `createdAt`, and neither their
    `databaseId` nor their place in the list shows their order.
  - Read its result from that list. `gh pr checks` shows the run whose job started last, which can be an older one.
  - A run judges the labels and the title that its event carried, and a rerun judges the same ones again (ADR-0049 says
    so for the title). A changed label or title is judged by the runs whose events came after the change.
  - When it was cancelled, or `triage-ci-failures` asks for a rerun of its failure, run `gh run rerun <databaseId>` on
    it, never on an older run.
  - A cancelled one is easy to miss: `gh pr checks <N> --required` can pass while
    `gh pr view <N> --json mergeStateStatus` says `BLOCKED`. Governance runs that started before the fix of quick task
    261226-ea0 could cancel each other, and a rerun keeps the workflow of the original run.
  - Reason: pull request #326 on 2026-12-26. Renovate opened it with two labels, three runs started in the same second,
    and the newest was cancelled before its first job. The pull request merged only after that run was rerun.
- The governance job fails a pull request whose title is outside the form of ADR-0049, among them the title
  `Phase <N>: <name>` that `/gsd-ship` gives a phase pull request. Give a pull request of the session's own, a phase
  pull request included, a title in that form with `gh pr edit <N> --title '<title>'` as soon as it is open. Its
  `edited` event starts a new run, which judges the new title.
- The maintainer adds the `governance-approved` label after `governance-success` already failed for the missing label.
  Before waiting on auto-merge, confirm that the run that counts started after the label and passed.
  - The label time is the `labeled` event of `gh api 'repos/{owner}/{repo}/issues/<N>/timeline'`.
  - When no run started after the label, ask the maintainer. Never rerun a run created before the label, and never add
    the label yourself, because the label is the maintainer's approval.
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
