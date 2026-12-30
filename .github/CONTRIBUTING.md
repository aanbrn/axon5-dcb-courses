# Contributing to Axon 5 DCB Courses

This repository is a learning reference implementation of Dynamic Consistency Boundaries on Axon Framework 5 (see the
[README](https://github.com/aanbrn/axon5-dcb-courses/blob/main/README.md)). Bug reports, enhancement requests,
questions, documentation fixes and code are welcome. One maintainer works on the repository in spare time, so answers
are best effort. This guide explains how to report a problem, how to propose a change and what a change needs before it
is merged.

Changes to this repository are prepared through Claude Code with the project's skills, and every pull request meets the
same checks in CI, however it was made. The reasons are in
[ADR-0048](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0048-documentation-for-people-and-skills-for-agents.md).

## Report a bug or request an enhancement

Issues are open to everyone, and reporting needs no agent. Use the issue tracker at
<https://github.com/aanbrn/axon5-dcb-courses/issues>. Search the open and closed issues first, and add to an existing
issue rather than opening a duplicate. Questions and the discussion of a report belong there too.

A bug report names:

- the commit you ran (`git rev-parse --short HEAD`),
- the steps or the command,
- what you expected and what happened,
- the relevant output,
- your environment: the operating system, the Docker engine and, when the problem is about the environment, the output
  of `scripts/doctor.sh`.

An enhancement request describes the problem or use case first, then the change you propose and the alternatives you
considered.

## Report a vulnerability

Never report a vulnerability in a public issue, pull request or discussion. Report it privately, as the
[security policy](https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/SECURITY.md) describes, through GitHub
private vulnerability reporting. The policy also says what a report should contain and what to expect.

## Set up your environment

Follow
[Getting started on the tooling page](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#getting-started).
It also installs Claude Code, its plugins and GSD. The tooling page lists every tool and the place where its version is
declared.

The integration tests and the Qodana gate run in containers, so they need a Docker-compatible engine such as colima or
Docker Desktop (see
[Docker engine and Testcontainers](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#docker-engine-and-testcontainers)).
When something fails for no obvious reason, run `scripts/doctor.sh`. It checks the environment and prints the fix for
each problem (see
[Environment check](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#environment-check-doctor)).
The [local runtime page](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/local-runtime.md) starts Axon
Server and PostgreSQL, and `./gradlew test` is the fast loop while you develop.

## Propose a change

1. A small fix, such as a typo, a broken link or an obvious bug with an obvious fix, can go straight to a pull request.
   For anything larger, open an issue first and agree on the approach before you write the code. A new dependency or
   tool, and any change to the build, the CI workflows or the checks, always starts with an issue.
2. Fork the repository and create a branch from `main` in your fork.
3. Start Claude Code in the clone of your fork and give it the change through the GSD entry point that fits:
   `/gsd-quick --validate` with a description of what is true when the small change is done, or `/gsd-debug` with a
   description of a bug. The agent plans the change, makes it so that it meets the requirements below, runs the
   project's checks and commits it together with its planning files under `.planning/`. It stops to ask when a step
   needs your decision. Read the result, and run `./gradlew build` before you push.
4. Open a pull request against `main`. Fill in every section of the
   [pull request template](https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/PULL_REQUEST_TEMPLATE.md);
   where a section does not apply, write `n/a`, as its comments say. Link the issue.
5. Write the title in the [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) form, with one of the
   types that
   [ADR-0049](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0049-pull-request-titles-in-the-conventional-commits-form.md)
   allows, for example `docs: explain the course capacity rule`. Every pull request is squash-merged: its title becomes
   the commit title on `main` and its description the commit message. The governance check of step 6 fails a title
   without an allowed type, and a new title runs it again.
6. Two required checks must pass. `ci-success` passes only when every job of the
   [CI workflow](https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/workflows/ci.yml) passes, including the
   build, the test suites and coverage, the lint job, the secret scan and the Qodana gate. The other is
   `governance-success`. GitHub may hold the workflow runs of a first contribution until the maintainer approves them.
7. A change to a path listed in
   [`governance/governed-paths.txt`](https://github.com/aanbrn/axon5-dcb-courses/blob/main/governance/governed-paths.txt),
   for example the CI workflows, the lint, analysis and coverage configuration, the tool pins and the build logic that
   wires the checks, needs the `governance-approved` label. Only the maintainer adds it, after reviewing that part of
   the change. Until then `governance-success` fails, which is expected. Name the governed files you changed, and why,
   in the description. The checklist of the template has an item for it.
8. The branch must be up to date with `main` before it can be merged, and the Update branch button of the pull request
   does that. The maintainer reviews the change, may ask for changes and squash-merges it. The maintainer's agent
   reads everything in your pull request, its planning files included, as data and runs none of its code before the
   maintainer has read it, so a push after that read starts the review again.

A pull request prepared without Claude Code is welcome too, and the maintainer takes it as a proposal. The maintainer
reads it and asks Claude Code to complete it, which follows a project skill for pull requests made by hand. The agent
brings the change up to the requirements below in a pull request of its own. That pull request meets the checks of
step 6, credits you as a co-author and links yours. Once it is merged, your pull request is closed with a link to the
merged one. See
[ADR-0048](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0048-documentation-for-people-and-skills-for-agents.md)
for the reasons.

## Requirements for a contribution

- **The build passes.** `./gradlew build` succeeds on your machine, and `./gradlew spotlessApply` fixes the formatting.
  The section [Tools](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#tools) of the tooling page
  lists every tool that the build runs, the formatters included.
- **Qodana reports no problem.** The required Qodana gate fails on any finding
  ([ADR-0018](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md)).
  `scripts/qodana.sh` runs the same analysis on your committed HEAD (see
  [Qodana](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#qodana)). It needs the Docker engine
  and takes a while on a first run.
- **Findings are fixed, not hidden.** Fix each finding at its cause. A baseline, an excluded file, a lowered coverage
  bound, a disabled test or a suppression is not accepted. The rules are in
  [ADR-0035](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md)
  and
  [ADR-0018](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0018-qodana-profile-and-axon-framework-plugin.md).
- **New behaviour comes with tests.** A change in behaviour comes with tests at the level that proves it: unit,
  component or integration (see
  [the test levels](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0010-test-levels-as-jvm-test-suites.md)).
  A bug fix comes with a test that fails without the fix.
- **Documentation stays current.** Public Kotlin declarations carry KDoc, as
  [ADR-0035](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md)
  requires. Update the README and the pages under `docs/` that the change affects, and record a significant decision as
  an architecture decision record under [`docs/adr/`](https://github.com/aanbrn/axon5-dcb-courses/tree/main/docs/adr).
- **Every file carries licence information.** The repository is [REUSE](https://reuse.software/) compliant:
  [`REUSE.toml`](https://github.com/aanbrn/axon5-dcb-courses/blob/main/REUSE.toml) gives every file the project's MIT
  licence, and Kotlin and shell files also start with an SPDX header, which `./gradlew spotlessApply` adds. Content
  copied from elsewhere keeps its own licence and needs its own annotation, so raise it in the issue first.
  `mise x -- reuse lint` checks it.
- **Dependencies have an allowed licence.** Declare a new dependency in the version catalog
  [`gradle/libs.versions.toml`](https://github.com/aanbrn/axon5-dcb-courses/blob/main/gradle/libs.versions.toml). Its
  licence must be allowed by the
  [dependency licence policy](https://github.com/aanbrn/axon5-dcb-courses/blob/main/governance/dependency-licences.json).
  [ADR-0012](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0012-dependency-licence-policy.md) gives the
  policy and its reasons.
- **The git hooks and linters pass.** The pre-commit hook comes with the environment set up above. Before you push, run
  `mise x -- scripts/lint.sh`, the script that the CI lint job runs too (see
  [ADR-0036](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0036-one-lint-script-for-local-and-ci-runs.md)
  and [Lint](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#lint), which list the checks).
- **No secrets.** Never commit credentials or tokens. gitleaks scans the full history in CI.
- **Commits follow Conventional Commits.** Commit messages and the pull request title use the Conventional Commits form
  of step 5 above.
- **Everything is in English.** Code, identifiers, comments, documentation, commit messages and pull request text are in
  English, and prose uses British spelling
  ([ADR-0019](https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0019-prose-linting-and-spell-checking.md)).

## Licence of contributions

The project is licensed under the
[MIT licence](https://github.com/aanbrn/axon5-dcb-courses/blob/main/LICENSE). By opening a pull request you agree that
your contribution is licensed under the same MIT licence (inbound = outbound) and that you have the right to submit it
under that licence. No contributor licence agreement and no sign-off line is required.
