---
status: "accepted"
date: "2026-12-30"
decision-makers: ["repository author (decisions of 2026-12-18, first recorded in ADR-0045)"]
---

# ADR-0057: Pull requests pass a required dependency review that waits for their dependency graphs

## Context and Problem Statement

A maintainer wants a pull request to fail when it brings a dependency version that a published advisory covers. A
Dependabot alert ([ADR-0045](0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)) comes too late for
that, because it appears after the merge. While the dependency graph was submitted to GitHub from `main` only, a pull
request that added a vulnerable version, or moved a dependency into the range of an advisory, passed every check, an
update that Renovate merged by itself included.

GitHub can compare the dependency graphs of two commits, and `actions/dependency-review-action` fails a pull request
when the comparison of its base and its head commit shows an added version that an advisory covers. The comparison holds
the Gradle dependencies of a commit only when a workflow submitted their graph for that commit, as a _snapshot_. A
submission needs a write token, which a pull request from a fork does not get.

The question is how a pull request is kept from bringing a version that an advisory covers.

## Decision Drivers

- A pull request that brings a version that an advisory covers fails before the merge, an automerged update included.
- A pull request from a fork gets no write token, and no job that holds one processes what the code of a fork produced.
- A check never passes on a graph it did not see.

## Considered Options

- Where the review runs: a job of `ci.yml` that `ci-success` needs (chosen), versus an advisory workflow.
- Where the graph of a pull request comes from: a submission in the existing workflow for pull requests from branches of
  the repository (chosen), versus a `workflow_run` workflow that submits for forks too, versus moving the submission of
  `main` into `ci.yml`.
- What happens while the graph is missing: a bounded wait written for this repository before the review (chosen), versus
  the retry of the review action.
- What fails the review: every advisory in every scope (chosen), versus high severity and above.
- Whether the action also checks licences: off (chosen), versus on.

## Decision Outcome

Chosen options: a submission of the graph for every pull request from a branch of this repository, and a required review
job in `ci.yml` that waits until GitHub holds the snapshots of both compared commits. Then a pull request cannot bring a
version that an advisory covers, and a pull request from a fork gets no write token.

- **The graph of a pull request.** `.github/workflows/dependency-submission.yml`, the workflow that submits the graph of
  `main`, also runs on every pull request from a branch of this repository. The snapshot of a pull request carries the
  ref and the head commit of the pull request, and the same job key, which names the job that generated the graph, as
  the snapshots of `main`. The graph of `main` and its alerts therefore read only the snapshots of `main`, and the
  review compares one snapshot per commit. The review in `ci.yml` waits for this workflow instead of needing its jobs.
  ADR-0045 decides what the workflow submits, why it has two jobs and stays outside `ci.yml`, and what makes up the job
  key.
- **The review of a pull request.** The graph that alerts read now also guards the merge. A pull request from a branch
  of this repository fails the required job `Dependency review` of `ci.yml` when it adds a version that an advisory
  covers. The job runs `actions/dependency-review-action`, pinned by commit SHA as
  [ADR-0040](0040-workflow-hardening-rules.md) requires, with `contents: read` only and no comment on the pull request.
  - What fails it: every added version that an advisory covers, at every severity (`fail-on-severity: low`) and in the
    scopes runtime, development and unknown. That is what would raise a Dependabot alert after the merge, and ADR-0045
    fixes every alert whatever its severity. The Gradle version is submitted in the scope development, so the default
    scope runtime alone would let a vulnerable Gradle through. An advisory with no patched version blocks the pull
    request until the author decides. Only that decision adds an `allow-ghsas` entry, as ADR-0045 asks for a dismissed
    alert, with a comment that names the advisory and the removal condition. No entry exists.
  - Why it is required: it is a need of `ci-success` ([ADR-0001](0001-workflow-permissions-and-required-checks.md)).
    Platform automerge waits only for required checks, so an advisory check would let an update that merges without a
    person ([ADR-0050](0050-routine-renovate-updates-cost-little-review-and-ci-time.md)) bring a vulnerable version. The
    steps carry the conditions and the job does not, because a skipped job fails `ci-success`: on a push or a dispatch
    there is nothing to compare and the job ends with `success`.
  - The wait: the action passes on whatever graph GitHub has once its own retry ends. A head commit with no snapshot
    lists no Maven change, and a base commit with no snapshot lists every Maven package as added. So
    `scripts/ci/wait-for-dependency-snapshots.sh` runs first. It asks the compare endpoint for the pair of commits that
    the action compares, waits until the answer carries no snapshot warning and fails after its bound. The decision per
    poll is written in the script and in its shell test, which also guards the wiring in both workflows. The retry
    input of the action is not used, because after its timeout the action logs that it proceeds and passes. The bound is
    180 polls 10 seconds apart, 30 minutes, which is at least the 20 + 10 minutes of the timeouts of the job that
    generates the graph and the job that submits it, so a submission that GitHub still lets run is never cut off. The
    runs of that workflow on `main` took 70 to 160 seconds on 2026-12-17 and 2026-12-18. The job times out at 40
    minutes.
  - A pull request from a fork: it gets no submission and no write token, and nothing here uses `pull_request_target`
    or `workflow_run`. The wait would never end for it, so the job skips the wait and the action reviews what GitHub
    reads from the tree, the pins of the workflows. The Gradle dependencies of a fork pull request are covered by the
    alert after the merge.
  - The pins of a local action: GitHub reads action pins from `.github/workflows` only
    ([documentation](https://docs.github.com/en/code-security/reference/supply-chain-security/dependency-graph-supported-package-ecosystems)),
    so the pins in `.github/actions`, `jdx/mise-action` and `gradle/actions/setup-gradle`, are neither in the graph nor
    in the comparison that the review reads. That is accepted. It costs no alert, because Dependabot raises alerts only
    for actions that a workflow names by semantic version, and ADR-0040 pins every action by commit SHA. Whether the
    review would report an advisory on such a pin is not measured. Renovate updates the pins of local actions like those
    of the workflows.
  - What stays off: `license-check`, because [ADR-0012](0012-dependency-licence-policy.md) owns the licence policy
    through `checkDependencyLicences`, and a second check would read other data; and `show-openssf-scorecard`, because
    it looks up a third-party service on every run and raises warnings that no rule acts on.

### Consequences

- Good, because a pull request can no longer bring a version that an advisory covers, an automerged update included.
- Good, because a missing graph of a pull request now fails the review instead of passing it.
- Good, because a version bump shows the Maven packages it changes in the summary of the review.
- Bad, because every pull request from a branch of this repository runs the Gradle build that generates the
  graph once more.
- Bad, because a pull request from a fork gets no submission, so its Gradle dependencies are reviewed only by the alert
  after the merge.
- Bad, because the code of a pull request generates the graph that its own review reads, and the submitted file names
  its own `sha` and `ref`. The review stops an honest mistake and not a forged graph, and a forged file could replace
  the snapshot of `main` until the next push to `main`. Only writers of the repository and their bots open such pull
  requests, and a dependency that runs in the build can do the same on `main` after the merge, which ADR-0045 already
  accepts.
- Bad, because a pull request whose base commit has no snapshot, which happens when a newer push replaced a pending run
  on `main`, fails the wait until its branch is updated from `main`.
- Bad, because a failed submission keeps the review waiting up to its bound.

### Confirmation

- The shell test `scripts/ci/test-wait-for-dependency-snapshots.sh` runs every decision of the wait script against a
  fake `gh`, and guards the wiring: `ci-success` needs `dependency-review`, the wait runs before the review action, and
  the submission workflow has a `pull_request` trigger. The `shell-tests-and-isolation` step of `scripts/lint.sh` runs
  it in the Lint job.
- The default zizmor persona of the Lint job fails on a `workflow_run` or `pull_request_target` trigger, so a workflow
  that would hand a fork a privileged run does not merge.
- The pull request that brings a change of the review or of the submission shows it working: its Dependency submission
  run generates and submits the graph, and its Dependency review job prints that both commits have a snapshot and has no
  snapshot warning in its job summary.

## More Information

- This decision was first recorded in ADR-0045, on 2026-12-18 (quick task 261218-ts2). Quick task 261229-x4u moved it
  here on 2026-12-30, because it changes with the review action and with pull requests from forks, and the alerts do not
  (ADR-0029, rule 1). This record supersedes that part of ADR-0045. No decision changed.
- The first version of ADR-0045 rejected a submission from pull requests, because a pull request from a fork cannot
  get the write permission and Renovate's pull requests, merged by a human, seemed the only way versions change. That
  premise does not hold: automerge rules and pull requests from branches of the repository change versions too. The
  submission now runs for pull requests from branches of this repository only, as the documentation of `gradle/actions`
  gives it for the review (a `pull_request` trigger on the submission workflow).
- Measurements of 2026-12-18, read with `gh api --include` from the compare endpoint of this repository:
  - Both commits submitted (`794760f5d1f7...3a0d1428df79`): the snapshot-warnings header is present with a blank value,
    and the answer lists `org.gradle:gradle-core` 9.9.3 as removed and 9.9.4 as added, ecosystem `maven`, scope
    `development`.
  - A head commit that was never submitted (`48384e789edd...07c8bb7cfc8c`, pull request 205): the answer is an empty
    list and the header says that no snapshots were found for the head commit. A review of it lists no Maven change and
    passes.
  - A pull request whose head was never submitted but that changes an action pin (`6a8e2603d35a...28348f090b86`, pull
    request 193): the answer still lists the changed pin, ecosystem `actions`, scope `runtime`, beside the head
    warning. So a fork pull request is reviewed for what GitHub reads from the tree.
  - A base commit from before the first submission (`34356f480fce...3a0d1428df79`): the header says that the numbers of
    snapshots of the two commits, 0 and 1, do not match, and all 144 Maven packages are listed as added.
- The action `actions/dependency-review-action` v5.0.1 (`bbc44d14a204704ccc493733616cd1e93a0321ec`, node24) compares
  `pull_request.base.sha...pull_request.head.sha` through the same endpoint and reads the same header. With its
  `retry-on-snapshot-warnings` input it retries every 10 seconds and, once its timeout passes, logs that it proceeds and
  reviews what came back. It fails only on changes of type `added`. The tag v5.0.1 is a lightweight tag on that commit,
  released on 2026-11-17, past the cooldown of [ADR-0046](0046-seven-day-renovate-cooldown-and-its-exceptions.md).
- `gradle/actions` v6.4.1, `dependency-graph.ts`: on a `pull_request` event the snapshot's `sha` is the head commit of
  the pull request and its `ref` is `refs/pull/<n>/merge`. The `download-and-submit` mode posts the fields `sha`, `ref`
  and `job` as they stand in the downloaded file. That is why a `workflow_run` workflow that submits for forks is
  rejected: it would post a file that fork code produced, and code of a fork could replace the snapshot of `main`. The
  default persona of zizmor 1.33.1 also reports such a trigger as a high `dangerous-triggers` finding on a scratch
  workflow, and a `pull_request` workflow whose job holds `contents: write` gets no finding in either persona.
- The repository has no forks, and all 204 pull requests so far came from branches of the repository.
- Revisit when the review action fails on snapshot warnings by itself (then the wait script goes), when GitHub lets a
  pull request from a fork submit without a privileged workflow, when pull requests from forks arrive regularly, or when
  the compare endpoint changes how it reports a missing snapshot.
- Updated on 2026-12-30 (quick task 261230-oqs): the two pins moved into the local actions `setup-mise` and
  `setup-gradle-ci`, and the bullet on the pins of a local action says what that costs. On that day the SBOM of the
  repository still listed both, each with its full path. Renovate 45.44.5 found both in the `action.yml` files with
  `--platform=local --dry-run=extract`.
- Updates from the time when this text stood in ADR-0045:
  - Updated on 2026-12-23 (quick task 261222-x36): no decision changed. The step of `scripts/lint.sh` that runs the
    shell tests is named `shell-tests-and-isolation`, for both of its jobs.
  - Updated on 2026-12-26 (quick task 261226-14i): no decision changed. The bullet "Why it is required" cites ADR-0050
    for the updates that merge without a person and lists them no more.
