---
status: "accepted"
date: "2026-12-22"
decision-makers:
  ["repository author (decision of 2026-12-10, recorded by quick task 261210-jq8, moved by quick task 261216-doa)"]
---

# ADR-0036: One lint script for local and CI runs

## Context and Problem Statement

A contributor who is about to push wants to know whether the CI `lint` job passes, and wants one command that tells
them. Until 2026-12-10 there was none: the job held each check as a workflow step of its own, so what a developer ran
by hand and what the job ran were two lists kept apart by habit. On 2026-11-24 a push failed the job on
editorconfig-checker, a check that no local step ran.

One more rule shapes the answer. The job token reaches the zizmor step of the `lint` job alone, so that no other tool
of the job, not even an npm package or a shell test, can read it
([ADR-0001](0001-workflow-permissions-and-required-checks.md)). The question is how the local run and the job stay the
same checks while the token stays in one step.

## Decision Drivers

- The local run and the job run the same checks.
- A check added to the script runs in the job with no separate workflow edit, so the two cannot drift again.
- The job token reaches the zizmor step alone
  ([ADR-0001](0001-workflow-permissions-and-required-checks.md)).

## Considered Options

- One workflow step per check, with no shared local entry point.
- One workflow step per check, each running the shared script for that one check.
- The shared script in one workflow step that holds the job token and hands it to zizmor only.
- The shared script in two workflow steps, the zizmor check with the token and every other check without it (chosen).

## Decision Outcome

Chosen option: "the shared script in two workflow steps", because it is the only option that gives one command for both
runs, leaves a new check in the job without a workflow edit and keeps the token out of the process environment of every
other tool.

`scripts/lint.sh` runs every check of the CI `lint` job, and a check of the repository's own is a script under
`scripts/lint/` that it runs:

- The job runs it in its CI mode, in which no check is skipped, and a developer runs the same script before a push.
- A local run may skip a check that needs something a workstation can lack. It says so, and it is then not equivalent
  to the job. That is why the job, and not the local run, is the gate.
- The job runs the script in two workflow steps. The zizmor check runs in the only step that holds the job token, for
  the token rule of ADR-0001. Every other check runs in a second step without the token. The second step names the one
  check it leaves out and not the checks it runs, so a check added to the script runs in the job with no workflow
  edit.
- The script itself keeps a token away from every tool but zizmor, in the job and in a local run, where a developer's
  shell may export one. It reads a GitHub token only when the zizmor check is selected and never prints it. It removes
  `GH_TOKEN` and `GITHUB_TOKEN` from its environment on every run, whatever the selection, and passes the value to
  zizmor alone, so no other tool, not even an npm package or a shell test, gets a token.
- The job installs exactly the tools that the script needs.

The header of `scripts/lint.sh`, which `scripts/lint.sh --help` prints, lists the checks that can fall back locally, with
their conditions, and the options of both runs.

### Consequences

- Good, because the local run and the job run the same checks.
- Good, because adding a lint check means a step in the script, a check script under `scripts/lint/` when the check is
  the repository's own, and its tool in the script's tool list, which the job installs, with no workflow edit.
- Bad, because two workflow steps replace eleven, so the time of each check is read from the log groups and the step
  summary and not from a step of its own.
- Bad, because a local run that fell back is not equivalent to the job.
- Bad, because an edit of the script or of a check alone could drop a check while the job stays green. The script and
  the checks under `scripts/lint/` are therefore governed paths
  ([ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md)).

### Confirmation

`scripts/test-lint.sh`, which the job runs among the shell tests, fails when the job installs anything but the tools
that the script prints, or when its two invocations drift from the script. It also fails when the job token appears
anywhere in the Lint job but the environment of the zizmor step, when a token reaches a tool other than zizmor or a
shell test, when a token is read while zizmor is not selected, and when a token is printed. No other check enforces the
decision.

## Pros and Cons of the Options

### One workflow step per check, with no shared local entry point

- Good, because each check has its own timing in the job.
- Bad, because no one command ran what the job ran, and the push of 2026-11-24 failed on a check that no local step ran.

### One workflow step per check, each running the shared script for that one check

- Good, because the checks still have their own timings and one local command exists.
- Bad, because a check added to the script but not to the workflow would be silently left out of CI, which is the
  drift this decision removes.

### The shared script in one workflow step that holds the job token and hands it to zizmor only

- Good, because the job has one step and the script is the only list of checks.
- Bad, because the token stays readable in the process environment of that step for every tool that runs after zizmor,
  so it would not reach the zizmor step alone.

### The shared script in two workflow steps (chosen)

- Good, because the token is in the environment of the zizmor step only.
- Good, because the second step runs everything but zizmor, so it needs no edit when a check is added.
- Bad, because the job reports two timings and not one per check.

## More Information

- The author decided this on 2026-12-10, and quick task 261210-jq8 recorded it. Its review finding WR-01 replaced the
  first form, one workflow step that handed the token to zizmor, by the two steps above.
- This record supersedes the amendment of 2026-12-10 of ADR-0001 except the token rule, which ADR-0001 keeps. Quick
  task 261216-doa moved the decision here, so that each ADR has one reason to change (ADR-0029).
- Revisit when another lint check needs the job token or a secret, because the two steps assume that zizmor is the only
  one.
- Updated on 2026-12-18 (quick task 261218-ts7): no decision changed. The Decision Outcome now states how the script
  keeps the token from every other tool, which the section Lint of the tooling page and the header of `scripts/lint.sh`
  stated without an owner. They now point here, and the comment of the Lint job in `ci.yml` already did (ADR-0029,
  Rule 2).
- Updated on 2026-12-22 (quick task 261222-n01): no decision changed. Each check of the repository's own moved from
  `scripts/lint.sh` into a script of its own under `scripts/lint/`, with its cases beside it, and the Lint job installs
  the tools that `scripts/lint.sh --print-tools` prints instead of holding its own copy of the list. The Decision
  Outcome, the Consequences and the Confirmation say so.
- Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The record cites the header of `scripts/lint.sh`
  for the options and the local fallbacks, because the section Lint of the tooling page no longer copies them.
