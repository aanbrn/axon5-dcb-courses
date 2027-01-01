---
status: "accepted"
date: "2027-01-01"
decision-makers:
  [
    "repository author (interim retrospective of phases 1-3 of 2026-12-14, recorded by quick task 261215-i6k, moved by quick task 261216-k8z)",
    "repository author (requirement CICD-03, the rule on action pins moved from ADR-0001 by quick task 261217-kf3)",
  ]
---

# ADR-0040: Workflow hardening rules

## Context and Problem Statement

A contributor who changes a workflow wants to know which rules the change must keep beyond the token grants of the job,
and how to check them before review.

The job grants of [ADR-0001](0001-workflow-permissions-and-required-checks.md) (workflow-level `permissions: {}`, each
job granting itself what it needs) limit what the token of a job can do. They do not cover the other ways in which a
workflow is attacked or misused:

- a job that runs pull-request code and holds a secret;
- an event value that is expanded into a `run:` script;
- repository text in the log that the runner reads as a workflow command;
- a permission that nobody can explain;
- runs of one workflow that pile up;
- a third-party action whose tag or branch its owner moves to other code, which every workflow that names the reference
  then runs.

zizmor checks workflows in three personas: default, pedantic and auditor. The CI `lint` job gates on the default one.
Plans 01-09, 01-10, 01-12, 02-18 and 02-24 met the first five of these cases, and requirement CICD-03 names the sixth.
The question is which rules every workflow keeps beyond its grants, and how each is checked.

## Considered Options

- Only the default persona of zizmor clean, as the `lint` job gates it.
- Both the default and the pedantic persona clean, with the pedantic run as a review duty, the auditor-only findings
  accepted, and rules for secrets, read-only reporting jobs, event values and log text (chosen).
- For secrets, no secret for any job that runs pull-request code (chosen), against no secret for read-only reporting
  jobs only, which was the rule until 2027-01-01.

## Decision Outcome

Chosen option: "both personas clean, with the rules for secrets, reporting jobs, event values and log text", because the
pedantic persona reports what the default persona suppresses. The rule on secrets holds for every job that runs
pull-request code, because none of them needs a secret.

Seven rules apply to every workflow:

- **zizmor personas.** Every workflow passes the default and the pedantic persona of zizmor with no finding. The `lint`
  job runs the default persona, so the pedantic run,
  `mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`, is a review duty of
  every workflow change. Findings that only the auditor persona reports are accepted, today one: `secrets-outside-env`
  for the token of the settings drift check.
- **Permissions and runs.** Each permission other than `contents: read` carries a one-line comment that says why, and
  each workflow sets a `concurrency` group.
- **Secrets.** A job that runs pull-request code gets no secret of the repository, because that code could read it. The
  job token is not meant: GitHub issues it for the job, and the grants of ADR-0001 limit it.
- **Reporting jobs.** A read-only reporting job that runs pull-request code, such as the advisory job of the upstream
  records, gets no permission beyond `contents: read` and posts no comment.
- **Event values.** In every workflow an event value reaches a `run:` script only through `env`, never as an expression
  inside `run:` (T-02-43).
- **Log text.** A script that writes repository text or other untrusted text to the log of a workflow writes it behind a
  fixed prefix, escaped, or inside a `::stop-commands::` block whose token is random per run and is repeated in the line
  that resumes commands, so no line of it can become a workflow command. For a prefix or escaping, its test feeds
  `::error::` and `::set-output` lines and an encoded `%0A` line; for a block, its test feeds a line that looks like a
  workflow command and checks that the line stays inside the block. A retry announcement is fixed text, never command
  output.
- **Action pins.** Every third-party action is pinned by full commit SHA with a version comment.

### Consequences

- Good, because a workflow change meets the pedantic findings before merge although CI gates only the default persona.
- Good, because no event value and no repository text in the log can turn into a script or a workflow command.
- Good, because the code of a pull request, such as a new version of a dependency, finds no secret of the repository in
  the job that runs it.
- Good, because an owner who moves a tag or a branch cannot change the code that a workflow runs, and a new version
  arrives only as a pull request that changes the pin.
- Bad, because the pedantic run is a review duty and not a gate, so a review that skips it lets a finding through.
- Bad, because the token of the settings drift check, which the auditor persona names, stays outside a dedicated
  environment.
- Bad, because a configuration cache that is kept for later runs would need a secret key to protect it, which no job
  that runs pull-request code may have. No run keeps that cache today, because the `basic` provider does not save it.

### Confirmation

Three rules have an automated check and the rest are review duties.

- Automated: the zizmor step of the CI `lint` job runs the default persona, and a finding fails the job. The shell
  tests of the scripts that write untrusted text feed the injection lines of the log rule for the form each script uses,
  so a script of that kind without such a test is incomplete.
- Automated, for the action pins: the same step fails on an action that is referenced by a tag or a branch, because the
  `unpinned-uses` audit of the pinned zizmor requires a full commit SHA for every action by default, and on a version
  comment that names another version than the pinned commit (`ref-version-mismatch`, which the step reports because it
  runs online with a token).
- Review duty: the pedantic run, the accepted auditor findings, a secret in a job that runs pull-request code, the shape
  of a reporting job, the injection test of a new script and a missing version comment, which only the pedantic persona
  reports.

No check runs the pedantic or the auditor persona.

## Pros and Cons of the Options

### Only the default persona of zizmor clean, as the `lint` job gates it

- Good, because a check already gates it and a review has nothing to add.
- Bad, because the default persona suppresses what the pedantic one reports: in plan 01-10 it suppressed an
  uncommented `issues: read` permission.
- Bad, because plan 01-12 met undocumented permissions and missing concurrency limits that only the pedantic persona
  reported, a standing requirement from earlier plans.

### Both personas clean, with the rules for secrets, reporting jobs, event values and log text (chosen)

- Good, because each rule names one failure that the phases met: an unexplained permission, piling runs, a token in a
  reporting job, an event value in a script, a log line read as a command.
- Good, because the accepted auditor findings are named, so a new one stands out in review.
- Bad, because the pedantic run depends on the review, as the Consequences say.

### No secret for any job that runs pull-request code (chosen for secrets)

- Good, because it is one short rule with no exception to remember.
- Bad, because work that needs a secret has to run in a job of its own that no pull request starts.

### No secret for read-only reporting jobs only

- Good, because five other jobs of `ci.yml` received the cache encryption key, and the wider rule would have been false
  for them. Quick task 261215-i6k chose this option for that reason.
- Bad, because the key protected nothing (the update of 2027-01-01 below), and the rule left every job open that is not
  a reporting job.

## More Information

- Origin: the learnings of plans 01-09, 01-10, 01-12, 02-18 (threats T-02-42 and T-02-43) and 02-24, routed by the
  interim retrospective of phases 1-3 of 2026-12-14 and recorded as an amendment of ADR-0001 by quick task 261215-i6k.
- Moved by quick task 261216-k8z: this record supersedes that amendment, so that ADR-0001 keeps one reason to change,
  the token permissions and the required contexts (ADR-0029). `checkAdrs` knows only whole-ADR supersession, so ADR-0001
  stays `accepted` and its update note names the move.
- Measured on 2026-12-16: the pedantic persona reports no finding, and the auditor persona reports six
  `secrets-outside-env` findings, five for the cache encryption key in `ci.yml` and one for the token of the settings
  drift check. Every workflow sets a `concurrency` group.
- Revisit when a job that runs pull-request code needs a secret, for example to keep the configuration cache between
  runs, when a read-only reporting job needs a write permission or a comment, when the `lint` job gates on the pedantic
  persona, or when the auditor persona reports a finding beyond the accepted ones.
- The update of 2026-12-16 (quick task 261216-l5e) added a third form to the log rule, a decision of the author of the
  same day: a listing inside a `::stop-commands::` block whose token is random per run.
  `scripts/ci/functional-test-inputs.sh` already wrote its file listing that way (ADR-0033), while the rule named only a
  fixed prefix and escaping.
- The update of 2026-12-18 (quick task 261217-kf3) moved the rule on action pins here from the first Decision Outcome
  bullet of ADR-0001, which stated it since phase 1 for requirement CICD-03, because it changes with supply chain
  practice and not with the token permissions or the required contexts (ADR-0029, Rule 1); the rule did not change.
  Measured on that day with zizmor 1.33.1: an action referenced by a tag fails in the default and the pedantic persona;
  an action pinned by commit SHA passes with a correct version comment; without a version comment it passes the default
  persona and only the pedantic persona reports it; with a comment that names another version it fails in both personas.
  The last two results need the online run with a token, which the `lint` job has.
- The update of 2026-12-26 (quick task 261226-q85) says how the advisory job keeps the rule on secrets now that it runs
  Gradle (ADR-0031); the rule did not change.
- Updated on 2026-12-30 (quick task 261230-oqs): no decision changed. `setup-gradle` moved into the local action
  `setup-gradle-ci`. An action cannot read a secret, so each job that uses the key still names it, and `ci.yml` still
  shows which jobs hold it. Measured on that day with zizmor 1.33.1: no finding in the pedantic persona, and the same
  six findings in the auditor persona.
- Updated on 2027-01-01 (quick task 270101-kfp): the rule on secrets changed. It covered read-only reporting jobs only,
  because `build`, `integration-test`, `functional-test`, `compose-smoke` and `doctor` received the cache encryption
  key. Now it covers every job that runs pull-request code, and no job gets the key. The task recommended the change,
  and the merge of its pull request is the author's approval. The evidence of that day:
  - The key encrypts the configuration cache of Gradle and nothing else. Gradle 9.9.4 keeps that cache in
    `.gradle/configuration-cache` of the project. The `basic` provider of `setup-gradle`, which came in phase 1 together
    with the key, saves only `caches` and `wrapper` of the Gradle user home
    ([`cache-service-basic.ts`](https://github.com/gradle/actions/blob/e8fca55a592a1b6a1217db26eec54c8faaf5aceb/sources/src/cache-service-basic.ts)).
    No other cache and no artifact of the workflows holds the directory.
  - In the logs of the 45 successful runs of `ci.yml` of 2026-12-31 and 2027-01-01, Gradle stored new configuration-cache
    entries in every run and never reused one.
  - Without the key Gradle makes one of its own. `qodana`, `upstream-records` and the `generate` job of the dependency
    submission never had the key and run that way.
  - INFRA-10 asks for an encrypted configuration cache. Gradle encrypts it with its own key too.
  - zizmor 1.33.1 reports nothing in the default and the pedantic persona and one finding in the auditor persona.
