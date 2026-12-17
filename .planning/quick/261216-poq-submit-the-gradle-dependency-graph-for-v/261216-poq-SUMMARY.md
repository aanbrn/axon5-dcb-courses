---
phase: quick-261216-poq
plan: 01
subsystem: ci
tags: [dependency-graph, dependabot, renovate, gradle, github-actions, supply-chain]

requires:
  - phase: quick-261216-poq
    provides: the plan and the revised scope decision of 2026-12-17 (the graph reports what ships)
provides:
  - ".github/workflows/dependency-submission.yml: a read-only generate job and a write-only submit job on every push to main"
  - "ADR-0045, the owner of dependency vulnerability monitoring"
  - "renovate.json5, docs/tooling.md and .github/SECURITY.md cite ADR-0045 instead of restating it"
  - "the closed todo 2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts"
affects: [phase-6-supply-chain, axon-5.4.3-upgrade, keep-axoniq-testcontainer-off-the-runtime-classpath]

plan_head_before: f98f18d0a279223356f006c3cbc42710177af845
plan_head_after: a3b5291e492362704e9a52f45b9e218265a6902f

actuals:
  tokens: 4500
  tasks: 3
  commits: 3

tech-stack:
  added: [gradle/actions/dependency-submission v6.4.1 (8da46b5), github-dependency-graph-gradle-plugin 1.5.1 (downloaded by the action)]
  patterns: [two-job split so that the job that runs build code holds no write token, exclude-list scope so new modules are covered with no edit]

key-files:
  created:
    - .github/workflows/dependency-submission.yml
    - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
    - .planning/todos/completed/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md
  modified:
    - renovate.json5
    - docs/tooling.md
    - .github/SECURITY.md

key-decisions:
  - "The graph reports what ships: runtimeClasspath of every root-build project except :test-support, :architecture-rules, :code-rules and :doctor, nothing of :build-logic"
  - "Test libraries on the runtime classpath of :command-service (through axoniq-testcontainer) are reported and their alerts are real until the follow-up todo removes them"
  - "Two jobs: generate holds contents: read, submit holds contents: write and runs no Gradle"
  - "A workflow of its own, not a need of ci-success"
  - "osvVulnerabilityAlerts stays off"

requirements-completed: [GH-06, CICD-04]

coverage:
  - id: D1
    description: "A push to main generates the Gradle dependency graph in a read-only job and submits it from a second job that holds contents: write, checks nothing out and runs no Gradle"
    requirement: GH-06
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh actionlint zizmor; zizmor --persona=pedantic; zizmor --persona=auditor (only the six accepted secrets-outside-env findings, none in the new file)"
        status: pass
      - kind: other
        ref: "the grep gates of Task 1 (two pinned uses lines, one non-comment contents: write with a reason, one checkout, no secret, no pull_request, ci.yml, wrapper validation and gradle.properties unchanged)"
        status: pass
    human_judgment: true
    rationale: "The workflow has never run on GitHub. The first submission runs on the merge push and the orchestrator confirms the Maven packages in the dependency graph after the merge (section For the orchestrator after merge)."
  - id: D2
    description: "The submitted scope is the product runtime classpaths, proven by a local generation with the action's own Gradle flags and filters"
    requirement: CICD-04
    verification:
      - kind: other
        ref: "local probe, 2026-12-17: exit 0, configuration cache entry stored, six runtimeClasspath including lines, 144 pkg:maven packages, checks (a), (b), (c1), (c2), (c3) passed"
        status: pass
    human_judgment: false
  - id: D3
    description: "ADR-0045 owns dependency vulnerability monitoring, and renovate.json5, docs/tooling.md and .github/SECURITY.md cite it"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs checkToolingInventory checkImageReferences checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest; mise x -- scripts/lint.sh vale typos latin-script link-cycles renovate; the Task 2 grep gates"
        status: pass
    human_judgment: true
    rationale: "Whether the ADR reads clearly for its reader is confirmed by the author alone (ADR-0044)."
  - id: D4
    description: "The todo is closed with an Outcome and the full lint passes on the final commit"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh (14 steps, 0 failed) on a3b5291e; the Task 3 todo gates"
        status: pass
    human_judgment: false

duration: 70min
completed: 2026-12-17
status: complete
---

# Phase quick-261216-poq Plan 01: Submit the Gradle dependency graph Summary

**A main-only workflow that generates the runtime-classpath graph of the product projects in a read-only job and submits it from a second job that holds `contents: write`, with ADR-0045 owning the monitoring decision.**

## Performance

- **Duration:** about 70 min
- **Started:** 2026-12-17T00:55Z (first command of the second dispatch)
- **Completed:** 2026-12-17T02:10Z
- **Tasks:** 3
- **Files modified:** 7 (the workflow, the ADR and the todo created or moved; renovate.json5, docs/tooling.md and .github/SECURITY.md changed)

## Accomplishments

- `.github/workflows/dependency-submission.yml` runs on every push to `main`. The `generate` job (`contents: read`, no secret, no encryption key, basic cache read-only) uploads the graph and the `submit` job (`contents: write`, no checkout, no Gradle) posts it. Both uses of `gradle/actions/dependency-submission` are pinned to `8da46b539cd8fe6ab27ca75128919a18d757604c # v6.4.1`.
- The submitted scope was proven locally before the workflow was written (probe numbers below).
- ADR-0045 owns the monitoring decision: Dependabot alerts from the graph, Renovate's `vulnerabilityAlerts`, the submission, the two jobs, the workflow of its own, what the alerts leave out, why `osvVulnerabilityAlerts` stays off, and the test libraries that ship through `axoniq-testcontainer`.
- The comment above `vulnerabilityAlerts` in `renovate.json5` (comment lines only), the GSD-pin bullet of `docs/tooling.md` (now: no alert reaches the pin) and the out-of-scope bullet of `.github/SECURITY.md` cite ADR-0045.
- The todo moved to `.planning/todos/completed/` with an Outcome.

## Probe numbers (Task 1, Step 1, 2026-12-17, HEAD f98f18d0)

The init script applied `org.gradle:github-dependency-graph-gradle-plugin:1.5.1` from `https://plugins.gradle.org/m2`; the Gradle run used the four `-D` flags of the action, `:ForceDependencyResolutionPlugin_resolveAllDependencies`, `--info` and the filters `runtimeClasspath` and `:(build-logic|test-support|architecture-rules|code-rules|doctor)`.

- (a) Exit status 0 and `Configuration cache entry stored` once, with `gradle.properties` untouched (configuration cache on, problems set to fail). No `--no-configuration-cache` was needed, so the workflow passes no `additional-arguments`.
- (b) Six `Including resolved configuration in dependency graph:` lines, all `runtimeClasspath`, for `:command-service`, `:contracts-commands`, `:contracts-events`, `:contracts-kernel`, `:contracts-queries` and `:serialization-jackson`. No including line names `:build-logic`, `:test-support`, `:architecture-rules`, `:code-rules` or `:doctor`.
- (c1) Present: `spring-boot`, `axon-messaging@5.4.1`, `jackson-databind`, 8 `io.grpc` and 21 `io.netty` packages.
- (c2) Absent: no `com.lemonappdev`, `dev.detekt`, `com.diffplug`, `org.jetbrains.dokka`, `org.jetbrains.kotlinx/kover` or `org.cyclonedx` package, no `.gradle.plugin` or `gradle-plugin` artifact, and no `io.kotest` package other than `kotest-bom`.
- (c3) `pkg:maven/io.axoniq.framework/axoniq-testcontainer@5.4.1` is present and indirect. 14 test-library packages (`org.testcontainers`, `org.rnorth.duct-tape`, `com.github.docker-java` x3, `org.junit.jupiter` x4, `org.junit.platform` x2, `org.opentest4j`, `org.awaitility`, `org.hamcrest`) are all reachable from it and none is direct.
- 144 `pkg:maven/` packages in the snapshot, all of them Maven. One manifest, keyed by the correlator. The Gradle build tool entry is `org.gradle:gradle-core:9.9.3`, direct, scope `development`. The platform nodes include `kotest-bom`, `junit-bom` and `testcontainers-bom`.
- The temporary directory was removed afterwards. The probe left nothing in the repository.

## Task Commits

1. **Task 1: Submission workflow, proven by a local generation of the same graph** - `4a4c0344` (ci)
2. **Task 2: ADR-0045 and the three citations** - `aee24e8d` (docs)
3. **Task 3: Close the todo** - `a3b5291e` (docs)

**Plan metadata:** not committed by the executor (SUMMARY.md, STATE.md and PLAN.md stay with the orchestrator).

## Files Created/Modified

- `.github/workflows/dependency-submission.yml` - the two-job submission workflow
- `docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md` - the owner of the monitoring decision
- `renovate.json5` - the comment above `vulnerabilityAlerts` cites ADR-0045 (comment lines only, setting line byte-identical)
- `docs/tooling.md` - the GSD-pin security bullet is corrected and links ADR-0045
- `.github/SECURITY.md` - the published-advisory bullet says what the alerts track and links ADR-0045
- `.planning/todos/completed/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md` - moved with `git mv`, Outcome appended, nothing else changed

## Decisions Made

As taken in the plan, none changed during execution:

- P1: a workflow of its own, not a need of `ci-success`.
- P2: two jobs, so that no job that runs build code holds `contents: write`.
- P3: `runtimeClasspath` of every project of the root build except the four tooling and test projects and nothing of `:build-logic`, an exclude list. The graph reports what ships, so the test libraries that arrive through `axoniq-testcontainer` are reported.
- P4: `osvVulnerabilityAlerts` stays off.
- P5: the action stays at v6.4.1 (8da46b5).
- P6: the generate job restores the basic cache read-only and passes no secret and no encryption key.
- P7: the GSD-pin bullet of `docs/tooling.md` is corrected.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Two Vale spelling errors in the ADR, found by the pre-commit hook**
- **Found during:** Task 2
- **Issue:** `scripts/lint.sh vale` passed on the untracked ADR (it reads tracked files only), and the pre-commit hook then rejected the first commit on `Hamcrest` and `pinnable` (`Vale.Spelling`).
- **Fix:** Dropped `Hamcrest` from the list of test libraries (it is a dependency of Awaitility, which the sentence names) and wrote "an action that can be pinned". No vocabulary entry or Vale config was edited.
- **Files modified:** `docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md`
- **Verification:** `vale` over the three staged files: 0 errors; the whole Task 2 verify chain re-ran on the final content.
- **Committed in:** `aee24e8d`

**2. [Rule 3 - Blocking] Dates of the ADR and of the todo Outcome are 2026-12-17, not 2026-12-16**
- **Found during:** Task 2 and Task 3
- **Issue:** The plan names 2026-12-16, written before the author's scope decision of 2026-12-17 (the graph reports what ships). The ADR front matter says the day the decision was last updated, and the Outcome describes work done on 2026-12-17.
- **Fix:** ADR `date: "2026-12-17"` with `decisions of 2026-12-16 and 2026-12-17` in `decision-makers`; the Outcome is dated 2026-12-17. Prose that dates the measurement keeps 2026-12-16 where the measurement was taken then.
- **Committed in:** `aee24e8d`, `a3b5291e`

---

**Total deviations:** 2 auto-fixed (1 bug, 1 blocking)
**Impact on plan:** Wording and dates only. No scope change.

## Verification

Every command ran from the repository root through `mise x --`. Spotless reformatted the ADR front matter once (`spotlessApply`) before the final run.

| # | Command | Result | Commit |
|---|---------|--------|--------|
| 1 | Probe of Task 1 Step 1 (init script, `mise x -- ./gradlew -I ... :ForceDependencyResolutionPlugin_resolveAllDependencies --info --console=plain`, checks a to c3) | exit 0, all checks passed, numbers above | f98f18d0 (run before the workflow existed) |
| 2 | `mise x -- scripts/lint.sh actionlint zizmor` | passed, 2 of 2 steps | 4a4c0344 content |
| 3 | `mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions` | no findings | 4a4c0344 |
| 4 | `mise x -- zizmor --offline --no-progress --persona=auditor .github/workflows .github/actions` | 6 `secrets-outside-env` findings (five in `ci.yml`, one in `settings-drift.yml`), none in the new file | 4a4c0344 |
| 5 | `mise x -- ./gradlew spotlessCheck --console=plain` | BUILD SUCCESSFUL | 4a4c0344 |
| 6 | The grep and `git diff --quiet 0324c9c8 -- ci.yml gradle-wrapper-validation.yml gradle.properties` gates of Task 1 | all pass | 4a4c0344 |
| 7 | `mise x -- ./gradlew checkAdrs checkToolingInventory checkImageReferences checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | aee24e8d content |
| 8 | `mise x -- scripts/lint.sh vale typos latin-script link-cycles renovate` | 5 of 5 passed, link-cycles: no cycle (the Renovate validator prints its usual RE2 fallback warning) | aee24e8d content |
| 9 | The grep and `git diff 0324c9c8 -- renovate.json5` gates of Task 2 (only comment lines of `renovate.json5` changed, the setting line is byte-identical) | all pass | aee24e8d |
| 10 | The todo gates of Task 3 (pending file gone, one `## Outcome`, `261216-poq` present, no removed line in the todo diff) | all pass | a3b5291e |
| 11 | `mise x -- scripts/lint.sh` (all steps) | 14 steps, 14 passed, 0 failed; clean tree afterwards | a3b5291e |
| 12 | `git diff -M --name-status 0324c9c8 HEAD` | exactly the files of `files_modified` plus the orchestrator's planning files (PLAN.md, COVERAGE.md, STATE.md, the follow-up todo) | a3b5291e |

No Kotlin or Gradle file changed, so Qodana and the regression-gate build are not required (verify-touched-modules sections 1 and 3).

## ADR-0029 answers (purpose, one owner, link direction)

| Artifact | Purpose in one sentence, one reason to change | Rules written only here, none copied | Every link points to an owner |
|----------|-----------------------------------------------|--------------------------------------|-------------------------------|
| ADR-0045 | Decides how the resolved JVM dependencies reach the dependency graph and which alerts follow. Yes. | Yes. The job grants stay with ADR-0001 and the hardening rules with ADR-0040, which it cites. It copies neither. | Yes. ADR-0001, ADR-0002 and ADR-0040 are used. It links neither the tooling page nor the security policy, which link to it, so no cycle (`link-cycles`: no cycle). |
| The GSD-pin bullet of `docs/tooling.md` | States how a fixed GSD release reaches the pin. Yes. | Yes. It states the pin fact and links ADR-0045 for what the alerts cover. | Yes. One link to ADR-0045. |
| The out-of-scope bullet of `.github/SECURITY.md` | Tells a reporter that a published advisory is out of scope. Yes. | Yes. It says what the alerts track and links ADR-0045 for what they leave out. | Yes. One absolute link to ADR-0045. |

The comment above `vulnerabilityAlerts` in `renovate.json5` keeps only the facts about that line and cites ADR-0045 by path.

## Issues Encountered

None beyond the deviations. The environment prints a Renovate RE2 fallback warning during the `renovate` lint step; it existed before this task and the step passes.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required. The repository settings already have the dependency graph and Dependabot alerts on.

## For the orchestrator after merge

The first submission runs on the merge push. These are read-only GET calls.

1. The `Dependency submission` run of the merge commit succeeded in both jobs:
   `gh run list --workflow dependency-submission.yml --branch main --limit 1 --json conclusion,headSha,databaseId`.
2. The dependency graph lists Maven packages:
   `gh api --method GET repos/aanbrn/axon5-dcb-courses/dependency-graph/sbom --jq '[.sbom.packages[].externalRefs[]?.referenceLocator | select(startswith("pkg:maven/"))] | length'`
   is greater than 0 (expect about 144), the list holds `pkg:maven/org.springframework.boot/spring-boot@` and `pkg:maven/org.axonframework/axon-messaging@5.4.1`, holds no `com.lemonappdev`, `dev.detekt` or `com.diffplug` package and no `io.kotest` package other than `kotest-bom`. `org.testcontainers` and `org.junit` packages are expected next to `pkg:maven/io.axoniq.framework/axoniq-testcontainer@5.4.1` until the todo "Keep axoniq-testcontainer off the runtime classpath" lands.
3. Alerts are computed for them: `gh api --method GET repos/aanbrn/axon5-dcb-courses/dependabot/alerts -f ecosystem=maven -f state=open` answers, and for the submitted Maven versions the global advisory database (`gh api --method GET /advisories -f ecosystem=maven -f affects=<package@version,...>`, in batches) returns no advisory without a matching open alert. No vulnerable dependency is planted.
4. The repository's `main` CI run of the merge commit is green.

If the `submit` job fails on a permission (the action's artifact listing of the current run uses the runtime token, so `contents: write` alone is expected to suffice, checked in the action's source at 8da46b5), re-run it from the Actions tab after reading the log.

## Next Phase Readiness

- Ready for the merge. The Axon 5.4.3 upgrade can land with the monitoring in place once the first submission is confirmed.
- The follow-up todo "Keep axoniq-testcontainer off the runtime classpath" removes the 14 test-library packages from the graph with no change to the workflow.
- CICD-05 (scanning that fails a build) stays with Phase 6.

## Self-Check: PASSED

- FOUND: .github/workflows/dependency-submission.yml
- FOUND: docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
- FOUND: .planning/todos/completed/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md
- FOUND: commits 4a4c0344, aee24e8d, a3b5291e, all ancestors of HEAD; `git rev-list --count f98f18d0..HEAD` is 3

---
*Phase: quick-261216-poq*
*Completed: 2026-12-17*
