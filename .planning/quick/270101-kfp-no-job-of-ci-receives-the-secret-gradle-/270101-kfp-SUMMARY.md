---
phase: quick-270101-kfp
plan: 01
subsystem: infra
tags: [github-actions, gradle, configuration-cache, secrets, zizmor, adr]

requires: []
provides:
  - "The five Gradle jobs of ci.yml receive no secret, and setup-gradle-ci has no input for the cache encryption key"
  - "ADR-0040 rule on secrets: a job that runs pull-request code gets no secret of the repository"
affects: [ci, workflow changes, setup-gradle-ci]

actuals:
  tokens: 5794
  tasks: 1
  commits: 1
plan_head_before: b89eafd7b390d076e7033fb690268a8ca6e2a7f4
plan_head_after: b6b75b86184476ba8caf40bf10ab4a1bd142f05e

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - .github/workflows/ci.yml
    - .github/actions/setup-gradle-ci/action.yml
    - docs/adr/0040-workflow-hardening-rules.md
    - docs/adr/0016-ci-dependency-downloads.md
    - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
    - docs/tooling.md
    - .planning/codebase/INTEGRATIONS.md

key-decisions:
  - "ADR-0040 as written: no job that runs pull-request code gets a secret of the repository; the merge of the pull request is the author's decision on it"

patterns-established: []

requirements-completed: [INFRA-10, DOC-03]

coverage:
  - id: D1
    description: "No job of ci.yml passes the cache encryption key, setup-gradle-ci has the one input cache-read-only, and the auditor persona of zizmor reports one secret, the token of settings-drift.yml"
    requirement: INFRA-10
    verification:
      - kind: other
        ref: "mise x -- actionlint"
        status: pass
      - kind: other
        ref: "mise x -- zizmor --offline --no-progress --persona=auditor --format=json, filtered by the jq expression of the plan"
        status: pass
      - kind: other
        ref: "grep -rnE 'GRADLE_ENCRYPTION_KEY|cache-encryption-key' .github docs .planning/codebase (no match)"
        status: pass
    human_judgment: false
  - id: D2
    description: "ADR-0040 holds the rule on secrets, the former rule with its reason, seven rules and the dated note of 2027-01-01"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "the three grep commands of the plan on docs/adr/0040-workflow-hardening-rules.md"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs checkToolingInventory architectureTest spotlessCheck"
        status: pass
    human_judgment: true
    rationale: "The change of the decision is the author's to make, with the merge of the pull request"
  - id: D3
    description: "ADR-0016, ADR-0045, docs/tooling.md and INTEGRATIONS.md no longer describe the key as read by the workflows"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "grep -rnE 'GRADLE_ENCRYPTION_KEY|cache-encryption-key' .github docs .planning/codebase (no match)"
        status: pass
      - kind: other
        ref: "env -u GH_TOKEN mise x -- scripts/lint.sh, in two halves"
        status: pass
    human_judgment: true
    rationale: "A grep proves that the names are gone; that the prose agrees with the new rule is a reading judgment"
  - id: D4
    description: "build, integration-test, functional-test, compose-smoke and doctor pass without the key, and Gradle stores a configuration-cache entry in each"
    requirement: INFRA-10
    verification:
      - kind: other
        ref: "the RUN_ID command of the plan's verification block, on the ci.yml run of the pull request"
        status: unknown
    human_judgment: true
    rationale: "Open: only the CI run of the pull request can show it, and nothing has been pushed"
  - id: D5
    description: "The secret stays in the GitHub settings until it is removed after the merge"
    verification: []
    human_judgment: true
    rationale: "Open: nothing was written to GitHub and the settings were not read"

duration: 10min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-kfp: No job of CI receives the secret GRADLE_ENCRYPTION_KEY

**The five Gradle jobs of `ci.yml` no longer receive the cache encryption key, `setup-gradle-ci` lost the input, and
ADR-0040 forbids any secret to a job that runs pull-request code. The CI run that proves the jobs pass without the key
is still open.**

## Performance

- **Duration:** about 10 min up to this summary
- **Started:** 2027-01-01T08:11:07Z
- **Completed:** 2027-01-01T08:20:50Z
- **Tasks:** 1
- **Files modified:** 7

## Accomplishments

- `ci.yml` passes no secret to `build`, `integration-test`, `functional-test`, `compose-smoke` and `doctor`.
- `setup-gradle-ci` has one input, `cache-read-only`.
- ADR-0040 decides the wider rule and keeps the former one as a rejected option with its reason.
- ADR-0016, ADR-0045, `docs/tooling.md` and `INTEGRATIONS.md` no longer describe the key as in use.

## Task Commits

1. **Task 1: Give no secret to the jobs that run pull-request code, and decide it in ADR-0040** - `b6b75b86` (ci)

**Plan metadata:** not committed by the executor. The orchestrator commits the summary, as the quick workflow says.

## Governed Files

`.github/workflows/ci.yml` and `.github/actions/setup-gradle-ci/action.yml`, changed with the Edit tool only. No edit
was declined or refused. Their diff is 2 insertions and 18 deletions, as the plan says. The pull request needs the label
`governance-approved`.

## Verification

The checks before the commit ran on the staged tree `450251d55f393bdd99e8c46db798bda8683e427e`, which is the tree of
commit `b6b75b86`.

| Command | Result | Ran on |
| ------- | ------ | ------ |
| `mise x -- actionlint` | exit 0 | tree `450251d5`, again on `b6b75b86` |
| `mise x -- zizmor --offline --no-progress .github/workflows .github/actions` | exit 0, no findings | tree `450251d5`, again on `b6b75b86` |
| `mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions` | exit 0, no findings | tree `450251d5`, again on `b6b75b86` |
| `set -o pipefail; mise x -- zizmor --offline --no-progress --no-exit-codes --persona=auditor --format=json .github/workflows .github/actions \| jq -e '[.[] \| select(.ignored \| not) \| [.ident, .locations[0].symbolic.key.Local.verbatim_path]] == [["secrets-outside-env", ".github/workflows/settings-drift.yml"]]'` | `true`, exit 0 | tree `450251d5`, again on `b6b75b86` |
| `grep -q '^- [*][*]Secrets[.][*][*] A job that runs pull-request code gets no secret of the repository' docs/adr/0040-workflow-hardening-rules.md && grep -q '^Seven rules apply to every workflow:$' docs/adr/0040-workflow-hardening-rules.md && grep -q '^- Updated on 2027-01-01 (quick task 270101-kfp): the rule on secrets changed' docs/adr/0040-workflow-hardening-rules.md` | exit 0 | tree `450251d5` |
| `grep -rnE 'GRADLE_ENCRYPTION_KEY\|cache-encryption-key' .github docs .planning/codebase; test $? -eq 1` | no match, exit 0 | tree `450251d5`, again on `b6b75b86` |
| `mise x -- ./gradlew checkAdrs checkToolingInventory architectureTest spotlessCheck --console=plain --no-watch-fs` | `BUILD SUCCESSFUL`; the three `architectureTest` tasks came `FROM-CACHE` | tree `450251d5` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 steps, 19 passed, 0 failed, 0 skipped, 0 partial | `b6b75b86` |
| `env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step, 1 passed, 0 failed, 0 skipped, 0 partial (32 test scripts, 2663 passed, 0 failed) | `b6b75b86` |

The pre-commit hook of `b6b75b86` also passed: 7 jobs passed, `shellcheck` skipped for lack of matching files. Qodana
did not run, because no Kotlin or Gradle file changed. The CI run of the pull request is open.

## Decisions Made

None beyond the plan. The commit has the subject of the plan, a short body and the co-author line.

## Deviations from Plan

After the verification the orchestrating session corrected three sentences of ADR-0040, so they differ from the patch of
the plan: the consequence on the configuration cache (no run keeps it today, and keeping it would need a secret key),
the consequence on what the code of a pull request can read, and the evidence from the logs, which now rests on 48
successful runs of two days that the verification read, in place of ten runs that nothing named.

None in the content of the execution: the governed texts and the patch apply as they stand. One difference in how a check ran: the lint
of the plan's verify block ran as two halves side by side, which together are the whole lint, as the dispatch asked.

## Issues Encountered

- `scripts/lint.sh` calls `gh auth token` itself when `GH_TOKEN` and `GITHUB_TOKEN` are unset, to give the zizmor step
  a token. So the two lint commands, run with `env -u GH_TOKEN`, read the local token through the script. zizmor ran its
  online audits, and no token was printed by any command of this task.
- The worktree has no GSD installation, so the `claude-md` lint step used the one of the main checkout and said so.

## User Setup Required

None - no external service configuration required.

## Open Steps for the Orchestrator

1. In the record commit of this branch, correct the line of plan 01-14 in `.planning/STATE.md`. The old text is present
   once. Old: `repository and security settings, governance-approved label and GRADLE_ENCRYPTION_KEY are live,`. New:
   `repository and security settings and governance-approved label are live, GRADLE_ENCRYPTION_KEY was set and no job reads it since quick task 270101-kfp,`.
2. On the pull request, check that the required checks pass, that `functional-test` runs its suite, and run the
   `RUN_ID` command of the plan's verification block. The body of the pull request names the change of ADR-0040 as what
   the author decides with the merge and holds the sentence of the plan on INFRA-10.
3. After a green CI run of the merge commit on `main` and with the author's approval, remove the secret
   `GRADLE_ENCRYPTION_KEY` from the GitHub settings, as the skill `change-outside-services` says.

## Next Phase Readiness

The branch is ready for its pull request. The weakest point of the plan stays open until then: no run of
`functional-test` on CI has worked without the key yet.

---
*Quick task: 270101-kfp*
*Completed: 2027-01-01*

## Self-Check: PASSED

The seven modified files and this summary exist, and commit `b6b75b86` is an ancestor of `HEAD`.
