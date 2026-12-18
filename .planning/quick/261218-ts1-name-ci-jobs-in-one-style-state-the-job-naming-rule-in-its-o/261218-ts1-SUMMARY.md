---
phase: quick-261218-ts1
plan: 01
subsystem: ci
tags: [github-actions, naming, adr]
requires:
  - phase: quick-261218-ts2
    provides: the Dependency review job of ci.yml, named by the rule
provides:
  - ADR-0047, the one owner of the naming rule of workflows and jobs
  - six job display names renamed to noun phrases
affects: [ci, workflows, docs/adr]
actuals:
  tokens: 4200
  tasks: 3
  commits: 3
plan_head_before: cdd8eaa0b13125900ee5ba02d3ced8a7c68edbf7
plan_head_after: 5f1806296a0f6c9a1f9f1ae5c31d08efada709a5
tech-stack:
  added: []
  patterns: [sentence-case noun phrases for workflow and job names]
key-files:
  created:
    - docs/adr/0047-workflow-and-job-names-as-sentence-case-noun-phrases.md
  modified:
    - .github/workflows/labels.yml
    - .github/workflows/dependency-submission.yml
    - .github/workflows/scorecard.yml
    - .github/workflows/codeql.yml
    - .planning/todos/completed/2026-12-17-name-ci-jobs-in-one-style.md
key-decisions:
  - "The rule has its own record, ADR-0047, and not ADR-0001 (one reason to change)"
  - "The CodeQL job is renamed too, beyond the five of the todo"
requirements-completed: []
duration: 25min
completed: 2026-12-18
status: complete
---

# Phase quick-261218-ts1 Plan 01: Name CI jobs in one style Summary

**ADR-0047 states that workflow and job names are sentence-case noun phrases (the two aggregators `ci-success` and `governance-success` excepted), and six imperative job names are renamed on a tree where nothing refers to them by display name.**

## Performance

- **Duration:** about 25 min
- **Completed:** 2026-12-18T15:26:27Z
- **Tasks:** 3
- **Files modified:** 7 (one new ADR, four workflows, one moved todo, this SUMMARY)

## Accomplishments

- ADR-0047 owns the rule, with the rename table; ADR-0001 is unchanged.
- Six job names renamed, display name only: no trigger, permission, job ID, step, step name or workflow name changed.
- The todo of 2026-12-17 is closed with an Outcome note.

## Task Commits

1. **Task 1: references, ADR-0047, label jobs (tracer)** - `ed60d981` (ci)
2. **Task 2: remaining imperative job names** - `d5ef45c5` (ci)
3. **Task 3: close the todo** - `5f180629` (docs)

The tracer gate was an automated-only `<verify>`; it was re-run before Task 2 and passed, so the expansion went on.

## Job names

22 jobs in 8 workflows, measured on the base `cdd8eaa0` (which contains 261218-ts2). Every job has a `name:`. Workflow
names (`CI`, `CodeQL`, `Dependency submission`, `Governance`, `Gradle wrapper validation`, `Labels`, `Scorecard`,
`Settings drift`) are all noun phrases and none changed.

| Workflow                      | Job ID               | Name before                              | Name after                          | Verdict               |
| ----------------------------- | -------------------- | ---------------------------------------- | ----------------------------------- | --------------------- |
| `ci.yml`                      | `build`              | `Build`                                  | `Build`                             | noun phrase           |
| `ci.yml`                      | `integration-test`   | `Integration tests and coverage`         | same                                | noun phrase           |
| `ci.yml`                      | `functional-test`    | `Functional tests (build-logic)`         | same                                | noun phrase           |
| `ci.yml`                      | `compose-smoke`      | `Compose smoke test`                     | same                                | noun phrase           |
| `ci.yml`                      | `lint`               | `Lint`                                   | `Lint`                              | noun phrase           |
| `ci.yml`                      | `doctor`             | `Doctor`                                 | `Doctor`                            | noun phrase           |
| `ci.yml`                      | `upstream-records`   | `Upstream records advisory`              | same                                | noun phrase           |
| `ci.yml`                      | `secrets`            | `Secret scan`                            | same                                | noun phrase           |
| `ci.yml`                      | `qodana`             | `Qodana`                                 | `Qodana`                            | noun phrase           |
| `ci.yml`                      | `dependency-review`  | `Dependency review` (added by ts2)       | same                                | noun phrase           |
| `ci.yml`                      | `ci-success`         | `ci-success`                             | same                                | aggregator exception  |
| `codeql.yml`                  | `analyze`            | `Analyze (${{ matrix.language }})`       | `Analysis (${{ matrix.language }})` | imperative, renamed   |
| `dependency-submission.yml`   | `generate`           | `Generate the dependency graph`          | `Dependency graph generation`       | imperative, renamed   |
| `dependency-submission.yml`   | `submit`             | `Submit the dependency graph`            | `Dependency graph submission`       | imperative, renamed   |
| `governance.yml`              | `governance`         | `Governance policy`                      | same                                | noun phrase           |
| `governance.yml`              | `governance-success` | `governance-success`                     | same                                | aggregator exception  |
| `gradle-wrapper-validation.yml` | `validation`       | `Gradle wrapper validation`              | same                                | noun phrase           |
| `labels.yml`                  | `validate`           | `Validate labels`                        | `Label validation`                  | imperative, renamed   |
| `labels.yml`                  | `sync`               | `Sync labels`                            | `Label sync`                        | imperative, renamed   |
| `scorecard.yml`               | `wrapper-validation` | `Wait for the Gradle wrapper validation` | `Gradle wrapper validation wait`    | imperative, renamed   |
| `scorecard.yml`               | `analysis`           | `Scorecard analysis`                     | same                                | noun phrase           |
| `settings-drift.yml`          | `drift`              | `Settings drift`                         | same                                | noun phrase           |

The job of 261218-ts2 (`Dependency review`) already complied, so `ci.yml` is unchanged.

## References to the old names

Searched with `git grep -n -F` over the whole tree before any rename.

- `Validate labels`: `.github/workflows/labels.yml:26` (the `name:` line itself); planning records only otherwise
  (this plan, the todo).
- `Sync labels`: `labels.yml:42` (the `name:` line) and `labels.yml:50` (the step of the same name, which stays); this
  plan.
- `Generate the dependency graph`: `dependency-submission.yml:26`; record `261216-poq-PLAN.md:294`, the plan, the todo.
- `Submit the dependency graph`: `dependency-submission.yml:63`; record `261216-poq-PLAN.md:309`, the plan, the todo.
- `Wait for the Gradle wrapper validation`: `scorecard.yml:42`; records `261211-k1a-PLAN.md:271` and
  `261211-k1a-VERIFICATION.md:122`, the plan.
- `Analyze (`: `codeql.yml:21`; the plan.

Planning records keep their text (ADR-0029, Rule 4). No hit in an ordinary document, script, skill or workflow outside
the `name:` lines, so nothing else was updated. After the renames the search over the tree without the records and
the ADR returns 0 hits.

Live settings, read-only with the author's `gh` login (jq-selected fields only):

- Rulesets: one, `main` (id 27821915, enforcement `active`). Its `required_status_checks` contexts:
  `["ci-success","governance-success"]`, equal to `.github/rulesets/main.json`. No renamed job is required.
- Classic branch protection of `main`: HTTP 404, "Branch not protected".
- Latest six code scanning analyses, `analysis_key`: `.github/workflows/scorecard.yml:analysis` (four times),
  `.github/workflows/codeql.yml:analyze` (twice): workflow file and job ID, so no display name is part of it.

## ADR-0029 review

Purpose of ADR-0047 in one sentence: it states how the `name:` of every workflow and job is written and why the two
required aggregator names are the exception.

1. Purpose in one sentence with one reason to change: yes. The one reason to change is the naming style of workflows
   and jobs.
2. Every rule written only here: yes. `git grep -n -i -E 'sentence[- ]case|noun phrase'` outside `.planning/` finds
   only ADR-0047 and an unrelated sentence in ADR-0019 about headings of ADRs. The facts about the required contexts
   are ADR-0001's and are cited, not restated, beyond the two names.
3. Every link points to the owner of something it uses: yes. The one link goes to ADR-0001 (the two contexts).
   ADR-0029 is cited as a plain-text rule ID (a reason citation). ADR-0001 gains no link back.

No finding. No verdict on clarity: the author alone confirms that (ADR-0044).

## Notes for the orchestrator

- `.planning/STATE.md`: close the todo line "Name CI jobs in one style" and add the quick-task row for 261218-ts1.
  This executor did not touch STATE.md or ROADMAP.md.
- Governed paths changed: `.github/workflows/labels.yml`, `dependency-submission.yml`, `scorecard.yml`, `codeql.yml`.
  The pull request needs the `governance-approved` label, and the merge hook asks the author. The diff of the four
  files changes only job `name:` lines (as many added as deleted, 6 each).
- For the author's approval: (a) ADR-0047 is a new record and not an amendment of ADR-0001 as the todo proposed
  (ADR-0029, Rule 1; quick tasks 261216-k8z, 261216-doa and 261217-kf3 moved three rules out of ADR-0001 for the same
  reason); (b) the CodeQL job is renamed beyond the todo's five, because the rule would be false on the day it is
  written without it.
- What proves the renames end to end: on the pull request the checks list shows `CodeQL / Analysis (actions)` and,
  because `labels.yml` changed, `Labels / Label validation`. After the merge the push to `main` shows `Label sync` (an
  exact sync from the unchanged `.github/labels.yml`), the two dependency graph jobs and `Gradle wrapper validation
  wait` under their new names, and the main runs of Dependency submission and Scorecard still finish green. The
  `main` ruleset needs no change.
- 261218-ts2 added one job, `Dependency review` in `ci.yml`. Its name already follows the rule, so it was not renamed.
- ADR-0047 got the next free number (the highest existing was 0046); no other ADR was added in between.
- One observation: `scripts/lint.sh vale` reads tracked files, so it passed on the uncommitted ADR while the
  pre-commit hook of lefthook flagged the word "correlator" in it. The word was replaced in the ADR before the first
  commit; the full lint ran on the committed content afterwards.
- No finding outside this item.

## Deviations from Plan

None - plan executed exactly as written. The ADR number is 0047 as planned, no ordinary reference needed an update and
no ruleset needed to change. The wording fix for the Vale spelling finding happened before the first commit.

## Verification

All commands run through `mise x --` from the worktree root.

Task 1 and 2 lines, on the committed content (`d5ef45c5`):

- ADR checks (file count 1, highest number, date of the day, `ci-success`, `governance-success`, `ADR-0001`,
  `noun phrase`, `sentence case`, `### Confirmation`, six names in More Information): all as expected.
- Job name checks: imperative-verb count 0; jobs without a name 0; workflow names with a verb 0; six new names
  present; `ci-success` and `governance-success` unchanged; old-name search outside records and the ADR 0; non-`name:`
  diff lines against `cdd8eaa0` 0; added equals deleted lines (6 and 6): yes.
- `git diff --quiet cdd8eaa0 -- docs/adr/0001-workflow-permissions-and-required-checks.md`: exit 0 (unchanged).
- `./gradlew checkAdrs --console=plain`: `BUILD SUCCESSFUL`, report `build/reports/governance/adrs.txt` empty (0 bytes),
  on `5f180629`.
- `./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL`, on `5f180629`.
- `scripts/ci/test-wait-for-wrapper-validation.sh`: exit 0, on `5f180629`.
- `zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`: exit 0, on `5f180629`.
- `scripts/lint.sh actionlint zizmor editorconfig typos` after Task 2: 4 passed, on `d5ef45c5`.

Full lint on the final commit `5f180629`:

- `mise x -- scripts/lint.sh`: exit 0, `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial`, with
  `shell-tests` 70 passed, 0 failed.

No Kotlin or Gradle file changed, so Qodana did not run.

Plan-level SUMMARY check of Task 3 (only planned files under 261218-ts1 subjects, the todo in `completed/` with an
Outcome naming 261218-ts1 and ADR-0047): done; the files of the three commits are the ADR, the four workflows and the
todo.

## Self-Check: PASSED

- `docs/adr/0047-workflow-and-job-names-as-sentence-case-noun-phrases.md`: found.
- `.planning/todos/completed/2026-12-17-name-ci-jobs-in-one-style.md`: found; pending copy gone.
- Commits `ed60d981`, `d5ef45c5` and `5f180629`: found on the branch.
