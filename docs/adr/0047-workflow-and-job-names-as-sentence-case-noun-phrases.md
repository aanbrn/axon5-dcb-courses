---
status: "accepted"
date: "2026-12-18"
decision-makers:
  ["repository author (todo of 2026-12-17 on the style of CI job names, recorded by quick task 261218-ts1)"]
---

# ADR-0047: Workflow and job names as sentence-case noun phrases

## Context and Problem Statement

A contributor who adds or renames a workflow or a job wants to know how to name it. A reader of a pull request meets the
answer in the list of checks, where every check shows as a workflow name and a job name, for example `CodeQL / Analyze
(actions)`.

The eight workflow names are short noun phrases in sentence case: `CI`, `CodeQL`, `Dependency submission`, `Governance`,
`Gradle wrapper validation`, `Labels`, `Scorecard` and `Settings drift`. The 22 job names were not in one style. Six were
imperative phrases, such as `Validate labels` and `Wait for the Gradle wrapper validation`, and 14 were noun phrases,
such as `Secret scan` and `Compose smoke test`. The other two are the aggregator jobs `ci-success` and
`governance-success`, whose names the `main` ruleset requires. No document stated a style, so each new job picked one.

The question is which style workflow and job names follow, and what happens to the two names that the ruleset requires.

## Considered Options

- No stated style.
- Imperative phrases for every job, like the step names.
- Sentence-case noun phrases for workflows and jobs, with the two aggregator jobs as the exception (chosen).

## Decision Outcome

Chosen option: "sentence-case noun phrases, with the two aggregators as the exception", because the workflow names
already are noun phrases, so a check reads as one pair in one style, and because it renames only the six jobs that no
other artifact names by their display name. The imperative option would rename the 14 noun-phrase jobs, among them the
four that ADRs, an upstream record and a skill cite by name (`Compose smoke test`, `Functional tests (build-logic)`,
`Upstream records advisory` and `Secret scan`).

The rule:

- The `name:` of every workflow and of every job is a short noun phrase in sentence case: the first word starts with a
  capital letter, and the other words are lower case unless they are a proper name or an identifier (`CI`, `CodeQL`,
  `Gradle`, `build-logic`).
- A single word that is both a noun and a verb, such as `Build` or `Lint`, names the job by what it is and complies.
- Every job sets a `name:`, because a job without one shows its ID in the list of checks.
- Step names, job IDs and workflow file names are outside the rule.

The exception: the aggregator jobs keep the names `ci-success` and `governance-success`, because the `main` ruleset
requires the checks by these names ([ADR-0001](0001-workflow-permissions-and-required-checks.md) decides the two
contexts).

### Consequences

- Good, because the list of checks of a pull request reads in one style.
- Good, because a later rename of a job other than the two aggregators changes no ruleset (ADR-0001), so it needs only
  the search that the Confirmation names.
- Bad, because the style is a review duty and not a gate.
- Bad, because runs from before a rename keep the old check name, so the history of a workflow shows both names, and
  the table under More Information maps them.

### Confirmation

A review duty of every workflow change that adds or renames a job or a workflow. Before a rename, search the repository
and the live rulesets for the old display name, because a ruleset or a document can name a check by it.

No automated check exists. A word list cannot tell the noun `Build` from the verb, so a check would flag a compliant
name or miss an imperative one.

## More Information

The six imperative job names, renamed on 2026-12-18 (only the `name:` line changed; job IDs, steps and workflow names
stay):

| Workflow file               | Job ID               | Old name                                 | New name                            |
| --------------------------- | -------------------- | ---------------------------------------- | ----------------------------------- |
| `labels.yml`                | `validate`           | `Validate labels`                        | `Label validation`                  |
| `labels.yml`                | `sync`               | `Sync labels`                            | `Label sync`                        |
| `dependency-submission.yml` | `generate`           | `Generate the dependency graph`          | `Dependency graph generation`       |
| `dependency-submission.yml` | `submit`             | `Submit the dependency graph`            | `Dependency graph submission`       |
| `scorecard.yml`             | `wrapper-validation` | `Wait for the Gradle wrapper validation` | `Gradle wrapper validation wait`    |
| `codeql.yml`                | `analyze`            | `Analyze (${{ matrix.language }})`       | `Analysis (${{ matrix.language }})` |

The job `wrapper-validation` of `scorecard.yml` only orders the two workflows and gates nothing, so "wait" is the
accurate noun. The job `dependency-review` of `ci.yml`, added by quick task 261218-ts2, is named `Dependency review` and
already complies.

Before the renames, a search found no ruleset, script, document or workflow that refers to a renamed job by its old
name: the only hits were the `name:` lines and the planning records, which keep their text. The `main` ruleset requires
only `ci-success` and `governance-success`, and `main` has no classic branch protection.

The display name enters no identifier that the workflows rely on. The key that `gradle/actions` gives a dependency graph
and its cache key use the workflow name and the job ID, code scanning keys an analysis by workflow file and job ID
(`.github/workflows/codeql.yml:analyze`), the concurrency groups use the workflow name, and the wiring test of the
Scorecard workflow reads its jobs by ID.

The todo of 2026-12-17 proposed to state the rule in ADR-0001. This record is separate because ADR-0001 keeps one reason
to change, the token permissions and the required contexts (ADR-0029, Rule 1).

Revisit when another workflow gets a required context of its own, because the exception then names that job too.
