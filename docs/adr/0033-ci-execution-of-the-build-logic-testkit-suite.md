---
status: "accepted"
date: "2026-12-16"
decision-makers: ["repository author (decisions of 2026-12-01 and 2026-12-02, restated by quick task 261216-anq)"]
---

# ADR-0033: CI execution of the build-logic TestKit suite

## Context and Problem Statement

A contributor who opens a pull request sees the `Functional tests (build-logic)` job of the CI workflow either finish
within seconds or run for minutes, and wants to know why. The job runs the TestKit suite of `build-logic`: throwaway
Gradle builds that apply the convention plugins of this repository and prove what they do.
[ADR-0010](0010-test-levels-as-jvm-test-suites.md) decides that the suite has its own CI job (D-20) and that the local
`check` still runs it (D-19). This ADR decides how the job runs it. Those decisions change for CI-runtime and
runner reasons and not for test-level reasons, so they sit here and not in ADR-0010 (ADR-0029, Rule 1).

The problems came one after the other, and each part of the decision answers one of them:

1. The suite took about 14 minutes while it ran serially, the longest job of the workflow, and most pull requests, such
   as documentation, upstream records and domain code, cannot change its result. The decision is which runs execute
   the suite.

## Decision Drivers

- The required `ci-success` context counts a job that is skipped as a whole as a failure
  ([ADR-0001](0001-workflow-permissions-and-required-checks.md)), so the job must always run and always end.
- Fail safe: only a proven skip skips, and anything the decision cannot read runs the suite.
- No third-party action joins the supply chain, and the decision is testable locally.
- A changed file name is text that the pull request author controls, so it never reaches the workflow command channel.

## Considered Options

Which runs execute the suite:

- A third-party paths-filter action.
- A job-level `if:`.
- A repository script over plain git, with every later step conditional (chosen).

Which changes of the mise files count as an input:

- Every change of `mise.toml`, `mise.lock` and `.mise`.
- A comparison of the two files with taplo.
- A comparison with the standard library's TOML parser under `python3 -I` (chosen).

## Decision Outcome

Chosen option for the first problem: "a repository script over plain git, with every later step conditional", because
it is the only option that keeps the job running to a `success`, needs no new action and can be tested on real merge
commits.

### Which runs execute the suite

A pull request runs the suite only when its merge commit changes an input of it. The decision has six points:

- **Where it runs.** The first step of `functional-test` after the checkout runs `scripts/ci/functional-test-inputs.sh`.
  The checkout uses `fetch-depth: 2`, which brings both parents of the merge commit.
- **What it compares.** The script compares the merge commit that `actions/checkout` checks out with its first parent,
  which is the base the pull request merges into.
- **What a skip is.** Every later step of the job carries `if: steps.suite-inputs.outputs.skip != 'true'`, so the job
  still runs and ends with `success`. The job itself never carries an `if:`.
- **What the inputs are.** Three groups, below, with the mise files counted only through what the job installs.
- **What fails safe.** Everything else runs the suite.
- **What it costs.** A skipped pull request relies on the last push run of main for the same inputs.

The script prints why it decided and every changed file, and raises a notice annotation on a skip. Under GitHub Actions
it puts the file listing between `::stop-commands::` and a random token that resumes commands, because a changed file
name could look like a workflow command.

The inputs come from what the suite reads, in the three groups of the script:

- **The suite and the build that compiles and runs it.** `build-logic`, the settings, the properties, the version
  catalog, the wrapper, the daemon JVM criteria and `.java-version`.
- **The repository files the fixtures copy or read.** They are the files that the `functionalTest` tasks declare as
  inputs, plus `scripts/ci`.
- **The environment of the job.** The workflow, the `maven-central-mirror` action and the mise configuration, lock and
  run-control files. The job reads from `mise.toml` and `mise.lock` only `min_version`, `[settings]`, `[env]` and the
  entries of the two tools it installs, `aqua:mvdan/sh` and `aqua:tamasfe/taplo` (the `install_args` of its mise-action
  step). So a change of either file counts only through that. The script compares the base and head versions of each
  file with the standard library's `tomllib` under `python3 -I`, after dropping from the top-level `tools` table every
  entry of a tool the job does not install, and counts the file only when the rest differs. A change of `min_version`,
  of any other table, or of the shfmt and taplo entries and their lock entries counts. The sidecar lock files under
  `.mise/locks` belong to npm and pipx tools that the job never installs and are no input.

The root build script, the module build scripts, the documentation and the other workflows are deliberately not inputs,
because the fixtures never read them. The rule for a fixture that reads a new repository file is to declare the file as
a `functionalTest` input, which Gradle needs anyway for the task to stay cacheable. After that,
`scripts/ci/test-functional-test-inputs.sh` fails until the script lists the file.

The decision fails safe in these cases:

- Every push to main, every `workflow_dispatch` run and every other event except `pull_request` runs the suite.
- A pull-request checkout whose HEAD lacks the two parents of a merge commit runs it.
- A missing step output runs it, because only a proven skip writes `skip=true` and the later steps run on
  `skip != 'true'`.
- A missing file on either side of the mise comparison, TOML that does not parse, a missing `python3` and any other
  failure of the comparison count the file as a changed input.
- A failing git command fails the step, which fails the job and never skips the suite.

The cost is that a skipped pull request relies on the last push run of main for the same inputs. The up-to-date branch
rule of the `main` ruleset makes the tip of main the base, and every push to main runs the suite in full. Drift outside
the repository, such as the runner image or a remote repository, shows on the next push to main, and a
`workflow_dispatch` run on a branch forces a full run. The local `check` still runs the suite (D-19 of ADR-0010).

When the suite runs, the job starts it through the rate-limit wrapper of
[ADR-0016](0016-ci-dependency-downloads.md): `scripts/ci/retry-on-rate-limit.sh ./gradlew
:build-logic:functionalTestLanes --console=plain`.

### Consequences

- Good, because a pull request that changes no input spends no suite minutes, and the required context still gets its
  `success`.
- Bad, because a skipped pull request trusts the last run of main for the same inputs, and drift outside the repository
  shows only on the next push to main.
- Bad, because the list of inputs is kept by hand. A fixture that reads a new repository file needs a new entry, and
  the shell test fails until it is there.

### Confirmation

- `scripts/ci/test-functional-test-inputs.sh`, run by the `lint` job, proves the decision on real merge commits and
  shallow clones, and fails when the list misses a declared `functionalTest` input or a file a fixture copies.
- The `mise` cases of the same script prove that the pull request #60 shape and a comment-only change skip the suite,
  that a change of `min_version`, `[settings]`, `[env]` or the shfmt and taplo entries runs it, that malformed TOML on
  either side, a failing `python3` and a deleted file run it, and that the script's job-tool list equals the
  `install_args` of the `functional-test` job.

## Pros and Cons of the Options

### A third-party paths-filter action

- Good, because it is a ready-made filter.
- Bad, because it joins the supply chain of a required job, and its decision cannot be run locally.

### A job-level `if:`

- Good, because it is the simplest way to skip a job.
- Bad, because a job skipped as a whole counts as a failure of `ci-success` (ADR-0001).

### A repository script over plain git

- Good, because it is plain git, testable on real merge commits, and the job still ends with `success`.
- Bad, because the list of inputs is a list to keep.

### Every change of the mise files counts

- Good, because it is the simplest rule.
- Bad, because a Renovate pull request that bumps a tool the job never installs ran the whole suite. Pull request #60
  bumped `npm:renovate` in `mise.toml`, in `mise.lock` and in the sidecar lock files under `.mise/locks`.

### A comparison with taplo

- Good, because taplo is the project's TOML tool.
- Bad, because the runner image does not ship taplo, and mise-action installs it only after the decision.

### A comparison with the standard library's TOML parser

- Good, because the runner image ships Python 3 with `tomllib`, and `-I` keeps a module planted in the checkout off the
  import path.
- Bad, because the decision step now parses two files, so every failure of the parse has to fall back to running the
  suite.

## More Information

- Quick tasks: 261201-u51 (the skip, as an amendment of ADR-0010 on 2026-12-01) and 261202-ov2 (the mise comparison,
  the second amendment of 2026-12-02).
- This ADR supersedes the amendment of 2026-12-01 of ADR-0010, which held the first part until ADR-0010 moved it here
  on 2026-12-16.
