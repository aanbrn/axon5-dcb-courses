---
status: "accepted"
date: "2026-12-25"
decision-makers:
  ["repository author (todo of 2026-12-23 on the pull request title rule, recorded by quick task 261225-9th)"]
---

# ADR-0049: Pull request titles in the Conventional Commits form, checked on every pull request

## Context and Problem Statement

Every pull request of this repository is squash-merged, and the squash makes the title of the pull request the subject
of its commit on `main` (GH-07). Whoever titles a pull request therefore writes a line of the history of `main`.

The history uses the Conventional Commits form, `type(scope): description`, for example `chore(deps): update dev
tools`. The type in front tells a reader of the log at a glance whether a commit adds, fixes or only maintains
something, and the release tooling that GH-05 plans for Phase 12 builds its changelog from the types.

The contributing guide stated the form for contributors, but no rule bound the maintainer's agent and no check read
the title. From #271 to #279 seven pull requests of quick tasks were titled without a type, for example "Split the
build-logic packages by concern (quick task 261223-axb)", and their subjects on `main` have none. `/gsd-ship` gives a
phase pull request the title `Phase <N>: <name>`, which has no type either (#2 and #36).

The question is which titles the repository allows, where that rule is written, and what stops a title outside it
before the squash merge.

## Considered Options

- The form stated in the contributing guide, with no check (the state before this record).
- A check in `scripts/lint.sh`.
- A third-party action in the governance workflow that lints the title.
- A script in the governance job that checks the title (chosen).

## Decision Outcome

Chosen option: "a script in the governance job", because the title exists only in the event of the pull request,
which the governance job already hands to tested scripts, and because a failed required check stops a title outside
the form whoever wrote it.

The rule:

- A pull request title has the form `type(scope): description`.
- The type is one of `feat`, `fix`, `docs`, `chore`, `refactor`, `test`, `ci`, `build` and `perf`, in lower case.
- The scope is optional. It names the part of the repository that the change touches, in lower-case letters, digits
  and hyphens, such as `governance`, `build-logic`, `upstream` or `deps`. An `!` after the type or the scope marks a
  breaking change.
- A colon and a space follow, then the description of the change.
- A pull request that the maintainer's agent opens for GSD work ends its title with the reference of that work in
  parentheses, such as `(quick task 261225-9th)`, `(quick batch 261223-cbb)` or `(phase 4)`, so that the subject on
  `main` leads back to its plan. The titles of Renovate and of contributors have no such reference.

Renovate titles have the form already, because `renovate.json5` turns on its semantic commits: they read
`chore(deps): ...`, `fix(deps): ...` or `build(deps): ...`.

The nine types are those of the contributing guide and of the `type:` labels in `.github/labels.yml` (GH-11), and every
typed subject on `main` uses one of them. The Angular convention adds `style` and `revert`, and both are left out.
The formatters of the build keep every source in one style, so a change of style alone is a change of their
configuration, which `build` covers. A revert reaches `main` through a GSD branch like any other change, because the
branch-name rule refuses the branch that the Revert button of GitHub creates, so its title says what it does to the
code, such as `fix: restore the course capacity check`.

`scripts/governance/check-pr-title.sh`, a step of the governance job, fails a title that does not start with an
allowed type, the optional scope and `!`, a colon, a space and a description. It does not check the reference suffix or
the wording of the description: the titles of Renovate and of contributors have no suffix, and the wording needs
judgment. The job runs on every event of the pull request, `edited` included, so a new title runs the check again.

### Consequences

- Good, because every new subject on `main` has a type, whoever opened the pull request.
- Good, because the check adds one step and one tested script to a job that already receives the event, and no
  permission, token or third-party code.
- Bad, because `/gsd-ship` titles a phase pull request `Phase <N>: <name>`, so its title check fails until the
  pull request is retitled.
- Bad, because a rerun of a failed governance run replays the title of its event, so only a new title, whose `edited`
  event starts a new run, clears a failed title check.
- Bad, because the reference suffix stays a review duty.
- Bad, because the seven subjects without a type stay on `main`, whose history is never rewritten.

### Confirmation

- Automated: the governance job runs `scripts/governance/check-pr-title.sh`, and `governance-success`, a required
  context ([ADR-0001](0001-workflow-permissions-and-required-checks.md)), fails with it. Its test
  `scripts/governance/test-check-pr-title.sh` covers every allowed type, the three Renovate forms, the title that
  `/gsd-ship` gives, the title of a GitHub revert and titles that carry workflow commands, which never reach the log
  ([ADR-0040](0040-workflow-hardening-rules.md), log text).
- Review duty: the reference suffix of the agent's titles. A change of the type list changes this record, the script,
  its test and the `type:` labels together.

## Pros and Cons of the Options

### The form stated in the contributing guide, with no check

- Good, because it needs no code.
- Bad, because it bound contributors only, and seven titles without a type reached `main` in two days before anybody
  noticed.

### A check in `scripts/lint.sh`

- Good, because the same script runs locally and in CI ([ADR-0036](0036-one-lint-script-for-local-and-ci-runs.md)).
- Bad, because the title is not in the repository: it exists only in the pull request, so the lint script cannot read
  it, and a title changed after the push would never be checked.

### A third-party action in the governance workflow that lints the title

- Good, because such actions already parse the Conventional Commits form.
- Bad, because it brings third-party code into a required check, with a pin to keep current, for a rule that one
  pattern expresses.

### A script in the governance job that checks the title (chosen)

- Good, because the job already reads the pull request event and passes its values to scripts through the
  environment, and the script and its test follow the pattern of the other governance scripts.
- Bad, because the check runs only in CI: a title is checked when the pull request is opened or retitled, not before.

## More Information

- Measurement on `main` at commit 58b5f183 (2026-12-25): every subject has the form of this record except ten, the
  seven subjects of #271 to #279, the phase subjects of #2 and #36 and the initial commit. No subject uses `perf`,
  `style` or `revert`.
- GH-05 asks for commits and pull request titles in the Conventional Commits form, checked locally and in CI, with
  release-please owning releases. This record brings the check of pull request titles forward; Phase 12 adds the rest.
- Revisit when `/gsd-ship` lets a project set the title of a phase pull request, when release-please needs another
  type, or when a type outside the list keeps coming up in contributions.
