---
phase: quick-261230-oqs
plan: 01
subsystem: infra
tags: [github-actions, composite-action, gradle-cache, testkit, mise, ci]

requires: []
provides:
  - "The local composite actions setup-mise and setup-gradle-ci, the one setup of mise and Gradle in ci.yml"
  - "A TestKit cache on main that starts empty when its key changed"
  - "An upstream records advisory that reads the action pins of local actions"
affects: [ci, upstream-records, dependency-review]

actuals:
  tokens: 15465
  tasks: 3
  commits: 3
commits: 3
plan_head_before: 2939794e6030ef7f6e0c41a6a991c1bc1913b3f4
plan_head_after: 4093e5d4983320f900158e7b3b56bc3262dc080d

tech-stack:
  added: []
  patterns:
    - "A repeated CI setup lives in a local composite action; a job passes only what differs, secrets included"

key-files:
  created:
    - .github/actions/setup-mise/action.yml
    - .github/actions/setup-gradle-ci/action.yml
  modified:
    - .github/workflows/ci.yml
    - scripts/ci/functional-test-inputs.sh
    - scripts/ci/test-functional-test-inputs.sh
    - scripts/test-lint.sh
    - scripts/upstream/changed-dependencies.sh
    - scripts/upstream/test-changed-dependencies.sh
    - docs/adr/0016-ci-dependency-downloads.md
    - docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md
    - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
    - docs/adr/0040-workflow-hardening-rules.md
    - docs/adr/0057-required-dependency-review-of-pull-requests.md
    - docs/tooling.md
    - .claude/skills/update-dependencies/SKILL.md
    - .planning/codebase/CONCERNS.md
    - .planning/codebase/STRUCTURE.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "The decisions of the plan were applied as written; no new decision was made during execution"

patterns-established: []

requirements-completed: [INFRA-09, INFRA-10, CICD-03, UPS-04]

coverage:
  - id: D1
    description: "The version of setup-gradle and of mise-action, the cache settings, the min_version reading and the JDK and Node.js switch stand in one action each, and ci.yml repeats none of them"
    requirement: "INFRA-09"
    verification:
      - kind: unit
        ref: "bash scripts/test-lint.sh (177 passed)"
        status: pass
      - kind: other
        ref: "awk gate over ci.yml for the two pins, MISE_DISABLE_TOOLS and min_version (0)"
        status: pass
      - kind: other
        ref: "actionlint and zizmor, pedantic persona (no finding)"
        status: pass
    human_judgment: false
  - id: D2
    description: "Through the two actions every job installs, restores, saves and receives what it did before"
    requirement: "CICD-03"
    verification:
      - kind: other
        ref: "zizmor auditor persona (six secrets-outside-env findings, as before)"
        status: pass
    human_judgment: true
    rationale: "Which run saves, which key reaches a job and what mise restores show only in the logs of the pull request run and of the main run"
  - id: D3
    description: "A change of a local action runs the TestKit suite, and a new pin inside a local action shows in the upstream records advisory"
    requirement: "UPS-04"
    verification:
      - kind: unit
        ref: "bash scripts/ci/test-functional-test-inputs.sh (184 passed)"
        status: pass
      - kind: unit
        ref: "bash scripts/upstream/test-changed-dependencies.sh (117 passed)"
        status: pass
    human_judgment: false
  - id: D4
    description: "Main restores no older TestKit entry and saves one that holds only what its run resolved"
    requirement: "INFRA-10"
    verification: []
    human_judgment: true
    rationale: "A cache key and its restore exist only on GitHub; only the main run after the merge and the next pull request with another key prove it"
  - id: D5
    description: "The ADRs, docs/tooling.md, the skill, the map documents, the work plan and the two todos say where the rules stand now"
    verification:
      - kind: other
        ref: "git apply --check -R of the blocks records and closing"
        status: pass
      - kind: other
        ref: "gradlew spotlessCheck checkAdrs checkUpstreamRecords checkToolingInventory"
        status: pass
    human_judgment: false

duration: 20min
completed: 2026-12-30
status: complete
---

# Quick task 261230-oqs: one owner for the cache setup of CI

**ci.yml sets up mise and Gradle through one local composite action each, and main no longer carries old module versions into the next TestKit cache entry.**

## Performance

- **Duration:** about 20 min
- **Started:** 2026-12-30T12:13:31Z
- **Completed:** 2026-12-30T12:31:45Z
- **Tasks:** 3 of 3
- **Files:** 20

## Accomplishments

- `.github/actions/setup-mise` and `.github/actions/setup-gradle-ci` hold the two setups; each job names only its tools,
  the cache encryption key and, in `upstream-records`, the read-only cache.
- The TestKit suite counts every local action as an input, and the upstream records advisory reads their pins.
- On main the TestKit cache restores by exact key only, under the new prefix `testkit-modules-`.

## Task Commits

1. **Task 1: one action each for mise and Gradle** - `55927ff8` (refactor)
2. **Task 2: the advisory and the records know that actions hold pins** - `10673d4b` (fix)
3. **Task 3: an entry of the TestKit cache holds only what its run resolved** - `4093e5d4` (fix)

## Failing runs before the change

Each ran with only the test changed.

| Test | On | Result |
|---|---|---|
| `scripts/test-lint.sh` | 2939794e, test edited | exit 1 after the print-tools cases, at the lint job that still called mise-action |
| `scripts/ci/test-functional-test-inputs.sh` | 2939794e, test edited | 182 passed, 2 failed: the inputs `setup-gradle-ci/action.yml` and `setup-mise/action.yml` |
| `scripts/upstream/test-changed-dependencies.sh` | 55927ff8, test patch applied | 116 passed, 1 failed: "an action of a local action is reported" |

## Verification

Every command ran through `mise x --`.

| Command | Result | Ran on |
|---|---|---|
| `git apply --check -R` of the blocks `jobs`, `suite-inputs`, `lint-test` | exit 0 | content of 55927ff8, and on 55927ff8 |
| `diff` of the blocks `setup-mise`, `setup-gradle-ci` with the two actions | exit 0 | 55927ff8 |
| `bash scripts/test-lint.sh` | 177 passed, 0 failed | 55927ff8 and 4093e5d4 |
| `bash scripts/ci/test-functional-test-inputs.sh` | 184 passed, 0 failed | 55927ff8 (again within the shell tests of the lint on 4093e5d4) |
| `actionlint`; `zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions` | exit 0, no finding | 55927ff8 and 4093e5d4 |
| `zizmor ... --persona=auditor`, count of `secrets-outside-env` | exit 13, 6 | 55927ff8 and 4093e5d4 |
| `awk` gate over `ci.yml` for the two pins, `MISE_DISABLE_TOOLS`, `min_version` | 0 | 55927ff8 |
| `git apply --check -R` of the blocks `advisory`, `records` | exit 0 | content of 10673d4b |
| `bash scripts/upstream/test-changed-dependencies.sh` | 117 passed, 0 failed | content of 10673d4b |
| `scripts/upstream/changed-dependencies.sh 4d94a7d1` | "No dependency version changed." | 10673d4b |
| `./gradlew spotlessCheck checkAdrs checkToolingInventory --no-watch-fs` | BUILD SUCCESSFUL | content of 10673d4b |
| `git apply --check -R` of the blocks `restore-key`, `closing`, and of all blocks but the two actions | exit 0 | 4093e5d4 |
| `./gradlew spotlessCheck checkAdrs checkUpstreamRecords checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs` | BUILD SUCCESSFUL, both architecture suites FROM-CACHE | 4093e5d4 |
| `scripts/lint.sh --skip shell-tests-and-isolation` | 18 steps, 18 passed; 5 Vale warnings, all in files this task did not change | 4093e5d4 |
| `scripts/lint.sh shell-tests-and-isolation` | 1 step, 1 passed (499 s) | 4093e5d4 |

Not run: Qodana and the whole `build`, as the plan and the orchestrator say. No Kotlin or Gradle file changed.

The measurements that the ADR texts cite come from planning time and were not repeated, except two: the zizmor counts
above, and the 33 commits with a changed key (33 of 265 first-parent commits since 2026-12-10, up to 4d94a7d1). The
SBOM and the Renovate extract of ADR-0057 were not measured again.

## Decisions Made

None - followed the plan as specified.

## Deviations from Plan

No auto-fixed issue. The edited texts equal the blocks of the plan.

Process points that differ from a literal reading:

- **One commit for the `tdd="true"` task.** Task 2 has no separate `test(...)` commit; the red run is in the table above,
  as the plan's action asks. `gsd-tools check tdd-red-evidence` was not run: the shell test prints none of the report
  formats it reads.
- **The architecture suites ran only on 4093e5d4.** Task 2 changed `docs/adr/`, for which `verify-before-commit` asks
  for them before that commit too; the plan and the orchestrator place them in Task 3.
- **The whole lint ran on 4093e5d4**, the last task commit. The commit of this SUMMARY passed only the pre-commit hook.
- **This SUMMARY is committed by the executor.** The plan's output section leaves that to the orchestrator; the batch
  brief asks the executor for it.

**Impact on plan:** none on the delivered files.

## Issues Encountered

None.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

The pull request needs the `governance-approved` label, because it changes governed files.

## What only CI can prove (for the orchestrator)

Compare with main run 52732372595 (82eff7eb). `gh api` needs `--allow-escape-sequences` to print a job log.

**On the pull request, before the merge.** All jobs are green, `functional-test` without a skip, because `ci.yml` is one of
its inputs.

- `build`, `integration-test`, `functional-test`, `compose-smoke`, `doctor`: the log group of `gradle/actions/setup-gradle`
  shows `cache-provider: basic`, `cache-read-only: true` and `cache-encryption-key: ***`. The job summary shows the entry
  `setup-java-Linux-x64-gradle-...` as not saved because the cache is read-only. This also proves the nested post step.
- `upstream-records`: `cache-read-only: true` and an empty `cache-encryption-key`. The advisory says "No dependency
  version changed."
- `build`, `functional-test`, `lint`, `doctor`, `secrets`: the log of `jdx/mise-action` shows `version: 2026.12.15`, the
  `install_args` of the job and `MISE_DISABLE_TOOLS: java,node` in its environment. The mise cache is restored under the
  key that main uses, in `functional-test`
  `mise-v1-linux-x64-ubuntu26-2026.12.15-de3da5c2953f2f35d6fffed0ad825d5b8fcb68aa0526dd4152a1430ca63ee1ae-...`.
- `functional-test`: "Cache not found for input keys: testkit-modules-Linux-...", then a green suite inside its 22 minutes,
  and no save step. This is the start from an empty cache that main will have.

**On the run of the merge commit.**

- The five jobs show `cache-read-only: false`, and `upstream-records` shows `true`.
- `functional-test` shows an empty `restore-keys`, finds no entry and ends with "Cache saved with key:
  testkit-modules-Linux-...".
- `gh cache list --key testkit-modules-` shows one entry of about 500 MB, against 685.5 MB of each `testkit-deps-` entry.
  Below 560 MB is right. The outer Gradle home of the runner decides how much of it the entry repeats.
- The total falls below 12.54 GB when GitHub has removed the old entries, which no run reads any more. It does not have
  to fall below 10 GB, because the Qodana and mise entries are larger and are not part of this task.

- The SBOM of the dependency graph lists `jdx/mise-action` and `gradle/actions/setup-gradle` no more, as ADR-0057 says.
  One call shows it: `gh api --method GET repos/aanbrn/axon5-dcb-courses/dependency-graph/sbom --jq
  '.sbom.packages[].externalRefs[]?.referenceLocator'`. The entries `gradle/actions/dependency-submission` and
  `gradle/actions/wrapper-validation` stay.

**On the first pull request after that whose key differs:** "Cache hit for restore-key: testkit-modules-Linux-...".

## Next Phase Readiness

The branch is ready for the pull request. D2 and D4 stay open until the CI runs above are read.

## Self-Check: PASSED

The two actions and the two completed todos exist, neither todo remains in `pending`, and `55927ff8`, `10673d4b` and
`4093e5d4` are ancestors of HEAD.
