# Contributing to Axon 5 DCB Courses

Bug reports, enhancement requests, questions, documentation fixes and code are welcome in this learning reference
implementation of Dynamic Consistency Boundaries on Axon Framework 5. One maintainer works on it in spare time, so
answers are best effort.

To report or ask something, you open an issue, and a GitHub account is all you need for it. To change something, you
open a pull request: you prepare it with Claude Code, or you make it by hand and the maintainer completes it with Claude
Code.

## Report a bug or request an enhancement

Use the issue tracker at <https://github.com/aanbrn/axon5-dcb-courses/issues>. Search the open and closed issues first,
and add to an existing issue rather than opening a duplicate. Questions and the discussion of a report belong there too.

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
[security policy] describes, through GitHub private vulnerability reporting. The policy also says what a report should
contain and what to expect.

## Set up your environment

To change something, you work in a fork, which is your own copy of the repository. Fork the repository on GitHub, clone
your fork and follow [Getting started] in the clone. It installs the tools, builds the project and helps when something
fails. Its last steps, from the installation of Claude Code on, can wait until step 3 of [Propose a change].

The integration tests and the Qodana analysis run in containers, so you also need a Docker-compatible engine. While you
develop, `./gradlew test` runs the fast unit tests, and the [local runtime page] starts Axon Server and PostgreSQL.

## Propose a change

You prepare the change in your fork and open a pull request, and the maintainer reviews and merges it.

### Prepare the change

1. A small fix, such as a typo, a broken link or an obvious bug with an obvious fix, can go straight to a pull request.
   For anything larger, open an issue first and agree on the approach before you write the code. A new dependency or
   tool, and any change to the build, the CI workflows or the checks, always starts with an issue.
2. Create a branch from `main` in the clone of your fork.
3. Install Claude Code, the plugins of this project and GSD, once per clone. GSD is a set of commands that lead Claude
   Code through planning, making and checking a change. [Getting started] says how to install all three. Afterwards run
   `scripts/doctor.sh`: it names what is still missing and prints the command that installs it.
4. Start Claude Code in the clone and describe the change. Type `/gsd-quick --validate` and say what is true when the
   change is done, or type `/gsd-debug` and describe the bug. Claude Code plans the change, makes it, runs the project's
   checks and commits it together with its planning files under `.planning/`. It stops to ask when a step needs your
   decision. Read the result, and run the checks that [Requirements for a contribution] lists.

### Open the pull request

5. Let Claude Code open the pull request. It uses `gh`, the command line of GitHub, which Getting started installs with
   the other tools. Sign in once with `gh auth login`, then type into Claude Code:

   ```text
   Push this branch to my fork and open a pull request against main of aanbrn/axon5-dcb-courses, as
   .github/CONTRIBUTING.md asks. Show me the title and the description first. Leave the merge to
   the maintainer and do not turn on auto-merge.
   ```

   Read the title and the description before you agree, because they appear under your name. Do they say what the change
   does and why, and did the checks that they list really run?

   To open it yourself instead, push the branch to your fork and create the pull request on GitHub, against `main` of
   this repository.

6. Whoever opens it, the pull request has:

   - **a title** of the form `type: description`, for example `docs: explain the course capacity rule`. The types are
     the labels in [`.github/labels.yml`] that start with `type:`, and each label says what it is for. The label
     `type:docs` stands for `docs:` in a title. Your commit messages have the same form, which is called
     [Conventional Commits].
   - **a description** that fills in every section of the [pull request template], with `n/a` where a section does not
     apply, and links the issue if there is one.

### Get it merged

7. Two checks must be green before the merge, `ci-success` and `governance-success`. Each of them only sums up other
   jobs. When one is red, open the other job that failed, for example `Lint` or `Governance policy`. Its log says what
   to correct, in the change or in the title. The checks of your first contribution may wait until the maintainer lets
   them run, and you have nothing to do for that.
8. When your change touches a path that [`governance/governed-paths.txt`] lists, name the files in the description and
   say why you changed them. The maintainer reviews that part and then adds the label `governance-approved`. Until then
   `governance-success` stays red, which is expected.
9. The maintainer reviews the change, may ask for changes and squash-merges it. For the merge your branch must be up to
   date with `main`, and the Update branch button of the pull request does that. Every push after the maintainer has
   read the change starts the review again, and pressing that button counts as a push.

### Without Claude Code

A pull request made by hand is welcome too. Follow steps 1 to 6 with three differences:

- In step 3, install only GSD. You do not work with it yourself, but `scripts/lint.sh` fails without it.
- In step 4, make the change yourself, then run the checks that [Requirements for a contribution] lists.
- In step 5, open the pull request yourself.

Your pull request is a proposal and is not merged itself. Steps 7 to 9 therefore do not concern you, and you can leave a
red check as it is. The maintainer reads your pull request and has Claude Code complete it in a second one, which adds
what the requirements below still ask for, links yours and credits you as a co-author. When the second one is merged,
yours is closed with a link to it. If you push again after the maintainer has read your change, the reading starts
again.

## Requirements for a contribution

Every change meets three requirements: the checks pass, tests and documentation come with it, and what it adds fits the
repository.

### The checks pass

Commit your work and run these commands before you push. CI runs the same checks again on the pull request.

- `./gradlew build` builds the project and runs its tests and checks. `./gradlew spotlessApply` fixes the formatting.
- `mise x -- scripts/lint.sh` runs the linters (see [Lint]).

CI also runs the Qodana analysis, which must report no problem. You can run it yourself with `scripts/qodana.sh` (see
[Qodana]). The first run takes a while.

Fix what a check reports at its cause. A suppression, a baseline, a disabled test or any other way to silence a check is
not accepted.

### Tests and documentation come with the change

- A change in behaviour comes with tests at the level that proves it: unit, component or integration.
- A bug fix comes with a test that fails without the fix.
- Public Kotlin declarations carry KDoc.
- The README and the pages under `docs/` that the change affects are updated with it.
- A significant decision is recorded as an architecture decision record under [`docs/adr/`].

### What you add fits the repository

- **Your own files** carry the MIT licence of the project. `./gradlew spotlessApply` adds the header that a Kotlin or
  shell file needs, and [`REUSE.toml`] covers every other file.
- **Content copied from elsewhere** keeps its own licence, which has to be recorded, so raise it in the issue first.
- **A new dependency** is declared in the version catalog [`gradle/libs.versions.toml`], and its licence is one that the
  [dependency licence policy] allows.
- **Credentials and tokens** never go into a commit. CI scans the full history for them.
- **Everything is in English**: code, identifiers, comments, documentation, commit messages and the text of the pull
  request. Prose uses British spelling.

## Licence of contributions

The project is licensed under the [MIT licence]. By opening a pull request you agree that your contribution is licensed
under the same MIT licence (inbound = outbound) and that you have the right to submit it under that licence. No
contributor licence agreement and no sign-off line is required.

## The reasons behind these rules

You do not need these records to contribute. They hold the reasons and the details of the rules above.

How a change is made and merged:

- Claude Code, and pull requests made by hand: [ADR-0048]
- The form of a title and its types: [ADR-0049]
- The two required checks: [ADR-0001]
- The label `governance-approved`: [ADR-0003] for the check behind it and [ADR-0041] for the files that need it
- The rules of the `main` branch: [ADR-0037]

What a change must meet:

- Findings that are fixed and not suppressed, and KDoc: [ADR-0035]
- The test levels: [ADR-0010]
- The licences of dependencies: [ADR-0012]
- English and British spelling: [ADR-0019]

[Propose a change]: #propose-a-change
[Requirements for a contribution]: #requirements-for-a-contribution
[Getting started]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#getting-started
[Lint]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#lint
[Qodana]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/tooling.md#qodana
[local runtime page]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/local-runtime.md
[security policy]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/SECURITY.md
[pull request template]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/PULL_REQUEST_TEMPLATE.md
[Conventional Commits]: https://www.conventionalcommits.org/en/v1.0.0/
[`.github/labels.yml`]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/.github/labels.yml
[`governance/governed-paths.txt`]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/governance/governed-paths.txt
[`docs/adr/`]: https://github.com/aanbrn/axon5-dcb-courses/tree/main/docs/adr
[`REUSE.toml`]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/REUSE.toml
[`gradle/libs.versions.toml`]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/gradle/libs.versions.toml
[dependency licence policy]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/governance/dependency-licences.json
[MIT licence]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/LICENSE
[ADR-0001]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0001-workflow-permissions-and-required-checks.md
[ADR-0003]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0003-governance-gate-trust-boundary.md
[ADR-0010]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0010-test-levels-as-jvm-test-suites.md
[ADR-0012]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0012-dependency-licence-policy.md
[ADR-0019]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0019-prose-linting-and-spell-checking.md
[ADR-0035]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
[ADR-0037]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md
[ADR-0041]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
[ADR-0048]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0048-documentation-for-people-and-skills-for-agents.md
[ADR-0049]: https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0049-pull-request-titles-in-the-conventional-commits-form.md
