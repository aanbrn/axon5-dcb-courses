---
status: "accepted"
date: "2026-12-15"
decision-makers: ["repository author (decision D-21)"]
---

# ADR-0001: Workflow permissions and required status checks

## Context and Problem Statement

The original plan (D-09) asked for two things: every workflow declares `permissions: read-all` as its
default token permission, and a single required status check (`ci-success`) gates merges.

Two findings from the Phase 1 prototype contradict that wording:

- zizmor 1.32.0 reports `permissions: read-all` as `excessive-permissions` (medium severity, non-zero
  exit). A workflow-level `permissions: {}` together with explicit job-level grants is clean.
- A job can only depend (`needs`) on jobs of its own workflow, so `ci-success` cannot aggregate a separate
  governance workflow. The governance check has to run on the `labeled` and `unlabeled` pull request
  events, so folding it into `ci.yml` would re-run the whole build every time a label changes. Letting a
  skipped job stand in for the check would let a later green run mask a failing one.

## Considered Options

- Workflow-level `permissions: {}` with job-level grants, and an aggregator job in each of `ci.yml` and
  `governance.yml` behind the two required contexts `ci-success` and `governance-success` (chosen).
- The wording of D-09: every workflow declares `permissions: read-all`, and a single required status check
  `ci-success` gates merges.
- Folding the governance check into `ci.yml`, so that `ci-success` aggregates it.
- Letting a skipped job stand in for the governance check.

## Decision Outcome

- Every workflow declares `permissions: {}` at workflow level. Each job grants itself only what it needs,
  typically `contents: read`. Every checkout uses `persist-credentials: false`, and every third-party action
  is pinned by full commit SHA with a version comment.
- `ci.yml` and `governance.yml` each end in an aggregator job that runs with `if: always()` and passes only
  when every needed job finished with the result `success`. Skipped, cancelled and failed jobs all count as
  failure.
- The repository ruleset requires exactly two contexts: `ci-success` and `governance-success`.

Amendment of 2026-12-10 (author decision, recorded by quick task 261210-jq8): the `lint` job, which `ci-success`
aggregates, runs the checks through `scripts/lint.sh --ci` in two steps, and developers run the same script,
`mise x -- scripts/lint.sh`, before a push, so the two cannot drift. On 2026-11-24 a push failed the job on editorconfig-checker,
which no local step ran. `--ci` never skips a step, and a local run skips only three named checks, each with a notice:
the zizmor online audits without a GitHub token, the compose validation without docker, and the line-ending check
while tracked files differ from `HEAD`. The job installs exactly the tools the script needs, and `scripts/test-lint.sh`
fails when the two lists or the wiring drift. The script is a governed path
([ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md)). The job token is in the environment of the zizmor
workflow step only (`scripts/lint.sh --ci zizmor`); a second workflow step runs every other check with
`scripts/lint.sh --ci --skip zizmor` and has no token, so no other tool, not even an npm package or a shell test, can
read it. `scripts/test-lint.sh` proves that the two invocations together cover every step once. Two steps replace the
eleven former check steps, with log groups and a step summary in place of the per-step timings.

Amendment of 2026-12-15 (from the interim retrospective of phases 1-3 of 2026-12-14, recorded by quick task
261215-i6k): every workflow passes the default and the pedantic persona of zizmor with no finding. Each permission
other than `contents: read` carries a one-line comment that says why, and each workflow sets a `concurrency` group. The
`lint` job runs the default persona, so the pedantic run,
`mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`, is a review duty of
every workflow change. Findings that only the auditor persona reports are accepted, today `secrets-outside-env` for the
optional cache encryption key that a job passes to `setup-gradle` through `with:` and for the token of the settings
drift check. A read-only reporting job that runs pull-request code, such as the advisory job of the upstream records,
gets no secret, no permission beyond `contents: read` and posts no comment. In every workflow an event value reaches a
`run:` script only through `env`, never as an expression inside `run:` (T-02-43). A script that writes repository text
or other untrusted text to the log of a workflow writes it behind a fixed prefix or escaped, so no line of it can become
a workflow command. Its test feeds `::error::` and `::set-output` lines and an encoded `%0A` line, and a retry
announcement is fixed text, never command output. The amendment adds rules and weakens none.

### Consequences

- Adding, renaming or removing a job inside `ci.yml` or `governance.yml` never changes the ruleset, because
  only the aggregators are required.
- Both aggregators must keep `if: always()` and the strict `success` comparison. A change that weakens
  either turns the required context into a gate that cannot fail.
- The two contexts are visible deviations from the wording of D-09. This note is the record of that
  deviation; the author accepted it as D-21.
- A workflow added later (for example CodeQL or Scorecard) is not part of the required contexts unless an
  aggregator is added for it and the ruleset is updated deliberately.
- The required `governance-success` context is evaluated by code from the pull request's own tree.
  [ADR-0003](0003-governance-gate-trust-boundary.md) records why that residual is accepted and when to revisit
  it.
- The ruleset declares no bypass actor ([ADR-0003](0003-governance-gate-trust-boundary.md), amendment of
  2026-12-02), so the two contexts bind administrators too: no pull request reaches `main` while either has failed or
  not reported. A context that cannot pass could be worked around only by an administrator editing the ruleset for the
  time being, which the project never does to merge; the repair arrives in a pull request, whose own tree runs the
  repaired workflow.
- Adding a lint check means adding a step function to `scripts/lint.sh`, and its tool to the script's tool list and to
  the `install_args` of the `lint` job together. The workflow needs no other edit, and a step that exists only in the
  script cannot be skipped by the job, because the job's two invocations are `zizmor` and everything but `zizmor`.

## More Information

- Updated on 2026-12-02 (author decision, recorded by quick task 261202-9ls): the consequence that the required
  contexts bind administrators, after the `main` ruleset lost its bypass actor.
- Updated on 2026-12-10 (author decision, recorded by quick task 261210-jq8): the `lint` job runs the shared script
  `scripts/lint.sh --ci` in two steps; the usage is in the Lint section of [docs/tooling.md](../tooling.md#lint).
- Updated on 2026-12-15 (recorded by quick task 261215-i6k): the amendment of the same day added the rules for the
  personas of zizmor, for a job that runs pull-request code and for untrusted text in the log of a workflow. No earlier
  rule changed.
