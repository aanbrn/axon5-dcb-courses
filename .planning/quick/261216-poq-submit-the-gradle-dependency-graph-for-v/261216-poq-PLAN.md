---
phase: quick-261216-poq
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .github/workflows/dependency-submission.yml
  - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
  - renovate.json5
  - docs/tooling.md
  - .github/SECURITY.md
  - .planning/todos/completed/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md
  - .planning/todos/pending/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md
  - .planning/quick/261216-poq-submit-the-gradle-dependency-graph-for-v/261216-poq-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md
autonomous: true
requirements: [GH-06, CICD-04]

estimate:
  tokens: 60000
  raw_tokens: 120000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "On every push to main, .github/workflows/dependency-submission.yml generates the Gradle dependency graph in a job that holds only `contents: read` and submits it in a second job that holds `contents: write` (with a one-line reason), checks nothing out and runs no Gradle; the workflow has no pull-request trigger, uses no secret, and is not a need of `ci-success`"
    - "The generated graph reports what ships: the `runtimeClasspath` of every project of the root build except :test-support, :architecture-rules, :code-rules and :doctor, and nothing of :build-logic. A local generation with the action's own Gradle flags and the same filters lists Spring Boot, Axon Framework 5.4.1, Jackson 3, gRPC and Netty packages; lists no Konsist, detekt, Spotless or Gradle plugin package and no Kotest package other than the kotest-bom platform node; lists the test libraries that are on the runtime classpath today (Testcontainers, JUnit, Awaitility, Hamcrest and their dependencies) only as packages reachable from io.axoniq.framework:axoniq-testcontainer:5.4.1, which Axoniq's auto-configuration declares in compile scope (F13), none of them a direct dependency; and its --info log includes only `runtimeClasspath` of the six product projects"
    - "Both uses of gradle/actions/dependency-submission are pinned to 8da46b539cd8fe6ab27ca75128919a18d757604c with `# v6.4.1`, the commit the setup-gradle and wrapper-validation pins already use; actionlint, zizmor (online, default persona) and the zizmor pedantic persona report nothing, and the auditor persona reports no finding in the new file"
    - "ADR-0045 owns the vulnerability monitoring of dependencies: Dependabot alerts from the dependency graph (Dependabot security updates off), Renovate's vulnerabilityAlerts (cooldown waived, never automerged), the Gradle submission (scope, two jobs, own workflow), what the alerts leave out, why osvVulnerabilityAlerts stays off, and the known consequence that Testcontainers and JUnit alerts are real while axoniq-testcontainer puts them on the runtime classpath, with the planned exclusion named by description and no UP number; checkAdrs passes"
    - "renovate.json5 cites ADR-0045 in the comment above `vulnerabilityAlerts`, whose setting line is unchanged and no other non-comment line changes; the security bullet of docs/tooling.md GSD updates cites ADR-0045 and no longer promises a security pull request for the GSD pin; .github/SECURITY.md says which dependencies the alerts track and cites ADR-0045"
    - "gradle.properties, .github/workflows/ci.yml and .github/workflows/gradle-wrapper-validation.yml are unchanged; spotlessCheck, both architecture suites and the full scripts/lint.sh pass on the final commit"
    - "The todo is in .planning/todos/completed/ with its front matter, Problem and Solution unchanged and an Outcome note naming 261216-poq and ADR-0045"
  artifacts:
    - path: ".github/workflows/dependency-submission.yml"
      provides: "The submission workflow: a read-only generate job and a write-only submit job"
      contains: "dependency-graph: download-and-submit"
    - path: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
      provides: "The owner of dependency vulnerability monitoring"
      contains: "# ADR-0045:"
    - path: "renovate.json5"
      provides: "The vulnerabilityAlerts comment that cites its owner"
      contains: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
    - path: "docs/tooling.md"
      provides: "The GSD-pin security bullet that cites its owner"
      contains: "adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
    - path: ".github/SECURITY.md"
      provides: "The out-of-scope bullet on published advisories, with the covered dependencies and the owner"
      contains: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
    - path: ".planning/todos/completed/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: ".github/workflows/dependency-submission.yml"
      to: ".github/actions/maven-central-mirror/action.yml"
      via: "`uses: ./.github/actions/maven-central-mirror` in the generate job, before the dependency-submission step (ADR-0016)"
    - from: ".github/workflows/dependency-submission.yml"
      to: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
      via: "the header comment of the workflow names the ADR that decides its scope and shape"
    - from: "renovate.json5"
      to: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
      via: "the repository path in the comment above `vulnerabilityAlerts`, the citation form the other comments of the file use"
    - from: "docs/tooling.md"
      to: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
      via: "a relative Markdown link `adr/0045-...md#decision-outcome` in the security bullet of GSD updates"
    - from: ".github/SECURITY.md"
      to: "docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md"
      via: "an absolute `blob/main` URL, the link form the security policy uses"
---

<objective>
Make Dependabot alerts, and through them Renovate's security pull requests, cover the JVM dependencies that the
services run with. On 2026-12-16 the dependency graph of the repository held 30 packages (14 GitHub Actions, 12 PyPI,
3 npm, 1 `github`) and no Maven package, so no alert can fire for Spring Boot, Axon Framework, Jackson, gRPC, Netty or
their transitive dependencies. A new workflow submits the resolved runtime classpaths with
`gradle/actions/dependency-submission` on every push to `main`, and a new ADR-0045 owns the whole monitoring decision.

Purpose: the Axon 5.4.3 upgrade and every later dependency change land with vulnerability monitoring in place.
Output: `.github/workflows/dependency-submission.yml`, ADR-0045, three repointed citations (renovate.json5,
docs/tooling.md, .github/SECURITY.md), the closed todo and the SUMMARY. The repository settings need no change: the
dependency graph and Dependabot alerts are already on. CICD-05 (scanning that fails a build) stays with Phase 6; this
task gives it nothing to tick.

Decisions taken in planning (the planner's discretion, reported to the author at final approval):

- P1, a workflow of its own, not a job in ci.yml. A pull request cannot submit, so the job would run on `main` only. In
  ci.yml it would end `skipped` on every pull request, and `ci-success` counts `skipped` as failure, so it would have to
  stay out of `ci-success`, which breaks the stated rule of ci.yml that every job reports to it. ci.yml is also an input
  of the TestKit skip decision (`scripts/ci/functional-test-inputs.sh`). `gradle-wrapper-validation.yml` is the same
  kind of main-only workflow outside the required contexts (ADR-0001 Consequences). Not added to `ci-success`.
- P2, two jobs. `execution/gradle.ts` of the action runs Gradle through `exec.exec` with no `env` option, so the Gradle
  process inherits the action's environment, which holds the `github-token` input. One job with `contents: write` would
  hand a write token to every plugin, build script and dependency that the build configures. The generate job holds
  `contents: read` and uploads the graph; the submit job holds `contents: write`, checks nothing out and runs no
  Gradle. The action supports this split (`generate-and-upload`, `download-and-submit`), and outside a `workflow_run`
  event `download-and-submit` reads the artifacts of its own run.
- P3, scope: `runtimeClasspath` of every project of the root build, without `:test-support`, `:architecture-rules`,
  `:code-rules`, `:doctor` and the included build `:build-logic`. An exclude list, not an include list, so a new
  service or library (Phase 4 adds the query service) is covered with no edit, and a forgotten new tooling module only
  adds alerts. The plugin reports the Gradle version that ran the build regardless of the filters. The graph reports
  what ships (the author's decision of 2026-12-17, after the executor's first probe): the runtime classpath of
  `:command-service` holds test libraries today because Axoniq's auto-configuration declares `axoniq-testcontainer`
  in compile scope (F13), so they are reported and their alerts are real while they ship. The pending todo "Keep
  axoniq-testcontainer off the runtime classpath" (2026-12-17) removes them in a separate quick task; this task does
  not exclude them from the graph.
- P4, `osvVulnerabilityAlerts` stays off. With the graph submitted, Dependabot alerts cover every dependency the
  services ship, transitive ones included, from the GitHub Advisory Database. Renovate's OSV alerts cover direct
  dependencies only, so they would add only direct test, tooling and build-plugin dependencies, and every alert PR
  skips the seven-day cooldown, which is itself the defence against a compromised fresh release of code that runs in CI
  and on workstations. Renovate's malicious-package detection, which only `osvVulnerabilityAlerts` turns on, is marked
  experimental.
- P5, the action stays at v6.4.1 (8da46b5), the commit `setup-gradle` and `wrapper-validation` already use. v6.5.0 was
  published on 2026-12-11 and is inside the cooldown until 2026-12-18; Renovate moves all three pins together.
- P6, the generate job restores the shared basic cache read-only and holds no secret: it does not pass the
  configuration-cache encryption key, so no configuration-cache entry is restored and the plugin always sees a fresh
  configuration (it generates nothing from a reused entry).
- P7, the GSD pin bullet of docs/tooling.md is corrected while it is repointed: the dependency graph does not read
  `governance/gsd-version`, so no vulnerability alert and no security pull request can reach the pin.

Planner checkpoints (2026-12-16): the API coverage detector over this plan returned `detected: false` (exit 1, a
real negative), but `check api-coverage.verify-pre` cannot resolve a quick-task directory and blocks without a
COVERAGE.md, so `COVERAGE.md` beside this plan records the GitHub dependency graph surface (submission, SBOM export
and alert reads INTEGRATE, dependency review OPT-OUT with its reason), validated by `validateCoverageMatrix` (4
capabilities, no errors). The assumption-delta scan returned `skipped: phase_unresolved` (a quick task has no roadmap
section; advisory, not raised). The schema push gate does not apply: no ORM or schema file is in scope.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.planning/todos/pending/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md
@.github/workflows/ci.yml
@.github/workflows/gradle-wrapper-validation.yml
@.github/actions/maven-central-mirror/action.yml
@.github/repository-settings.json
@.github/SECURITY.md
@renovate.json5
@gradle.properties
@settings.gradle.kts
@docs/templates/adr.md
@docs/adr/0001-workflow-permissions-and-required-checks.md
@docs/adr/0016-ci-dependency-downloads.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0040-workflow-hardening-rules.md
@docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
@.claude/skills/verify-touched-modules/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md

docs/tooling.md is large: read lines 598-633 (GSD updates) and grep the Notes section, do not read it whole.

<facts>
Researched by the planner on 2026-12-16; the executor relies on them and re-checks only where a step says so.

- F1. `gradle/actions` releases: v6.5.0 (2026-12-11), v6.4.1 (2026-10-28). Tag v6.4.1 points to commit
  8da46b539cd8fe6ab27ca75128919a18d757604c, the commit of the `setup-gradle` pins in ci.yml and of the
  `wrapper-validation` pin.
- F2. Inputs of `dependency-submission/action.yml` at that commit: `dependency-graph` (`generate-and-upload`,
  `download-and-submit`, default `generate-submit-and-upload`), `dependency-graph-include-configurations`,
  `dependency-graph-exclude-projects`, `cache-provider` (default `enhanced`), `cache-read-only`, `cache-disabled`,
  `validate-wrappers` (default false), `additional-arguments`, `github-token` (default the job token). The filters are
  Kotlin regular expressions matched against the whole name (`ResolvedConfigurationFilter.kt` of
  github-dependency-graph-gradle-plugin 1.5.1 uses `Regex.matches`), and project names are identity paths, so the
  included build is `:build-logic`.
- F3. `sources/src/actions/dependency-submission/main.ts` runs the wrapper with `-Dorg.gradle.configureondemand=false
  -Dorg.gradle.dependency.verification=off -Dorg.gradle.unsafe.isolated-projects=false
  -Dorg.gradle.isolated-projects=false`, the task `:ForceDependencyResolutionPlugin_resolveAllDependencies` (which also
  depends on the same task of every included build) and the `additional-arguments`.
- F4. `sources/src/execution/gradle.ts` calls `exec.exec(toExecute, args, {cwd, ignoreReturnCode})`, so Gradle
  inherits the action's environment, including the `github-token` input.
- F5. `sources/src/dependency-graph.ts`: `download-and-submit` lists the artifacts of the current run when the event is
  not `workflow_run`, downloads those named `dependency-graph_*` and posts each snapshot; `generate-and-upload` with no
  graph file logs "No dependency graph files found to upload." and does not fail.
- F6. The action's init script applies `org.gradle:github-dependency-graph-gradle-plugin:1.5.1` from
  `https://plugins.gradle.org/m2` through `GitHubDependencyGraphPlugin`. The plugin README: compatible with the
  configuration cache from Gradle 8.1 (its table stops at 9.4.1; this build uses 9.9.3), "no dependency graph will be
  generated when configuration state is loaded from the configuration-cache", and the Gradle version that ran the build
  is always reported as a development dependency. With `--info` the extractor logs `Including resolved configuration in
  dependency graph: <project> - <configuration>` and the matching `Excluding` line.
- F7. The `basic` cache provider keys its entry `<prefix>-<os>-<arch>-gradle-<hash of the build files>`, one key shared
  by every job of `main`, exact match only, restores `caches` and `notifications` into the Gradle user home whether it
  exists or not, and saves only when no entry with that key exists yet.
- F8. Live state on 2026-12-16 (GET only): the repository is public; `dependency-graph/sbom` answers with 30 packages,
  none `pkg:maven`; `vulnerability-alerts` answers 204 (Dependabot alerts on); `automated-security-fixes` answers
  `{"enabled":false}`. `.github/repository-settings.json` declares `vulnerability_alerts: true` and
  `automated_security_fixes: false`, and the Settings drift workflow compares both.
- F9. Renovate docs (configuration-options): `vulnerabilityAlerts` needs the dependency graph, Dependabot alerts and
  read access of the app to Dependabot alerts, which the hosted app has
  (<https://docs.renovatebot.com/security-and-permissions/>); `osvVulnerabilityAlerts` gives "OSV-based vulnerability
  alerts for _direct_ dependencies" (maven and gradle-version among the datasources) and its malicious package detection
  "is currently experimental".
- F10. GitHub's automatic dependency submission supports Gradle since 2025-05
  (<https://github.blog/changelog/2025-05-21-dependency-auto-submission-now-supports-gradle/>). It runs a workflow that
  GitHub manages, a fork of gradle/actions (`actions/gradle-build-tools-actions`), which takes no `env:` block and no
  filter (<https://docs.github.com/en/code-security/reference/supply-chain-security/automatic-dependency-submission>).
- F11. Scorecard's Binary-Artifacts check recognises only `gradle/wrapper-validation-action@` and
  `gradle/actions/wrapper-validation@` (`checks/raw/binary_artifact.go` at d7552fb), so a workflow that uses
  `gradle/actions/dependency-submission` does not change which workflow Scorecard reads for the wrapper.
- F12. Not in the graph and not reached by the submission: `governance/gsd-version`, the container images, the aqua and
  GitHub-release tools of mise, the Gradle plugins and build-logic, the test and tooling libraries that only the test
  suites and tooling modules use. The npm and PyPI packages of the graph come from the mise sidecar lockfiles under
  `.mise/locks`.
- F13. Verified by the orchestrator on 2026-12-17: the POM of `io.axoniq.framework:axoniq-spring-boot-autoconfigure:5.4.1`,
  which `axoniq-spring-boot-starter` brings in, declares `io.axoniq.framework:axoniq-testcontainer:5.4.1` with scope
  `compile` and no `optional` flag. Through it the `runtimeClasspath` of `:command-service` holds
  `org.testcontainers:testcontainers` 2.0.5 (with docker-java, JNA, commons-compress and duct-tape),
  `org.junit.jupiter:junit-jupiter` 6.1.3 with engine, api, params, the `org.junit.platform` modules and opentest4j,
  `org.awaitility:awaitility` with `org.hamcrest:hamcrest`, and gson. The kotest-bom, junit-bom and testcontainers-bom
  appear as platform nodes from `:platform`. The executor's first probe passed (a) and (b) and failed only the former
  absence check for JUnit and Testcontainers.
- F14. Snapshot format (`GitHubDependency.kt` and `GitHubRepositorySnapshotBuilder.kt` of the plugin at v1.5.1): each
  manifest's `resolved` map is keyed by component ID, and each entry carries `package_url`, `relationship` (`direct` or
  `indirect`), `scope` and `dependencies`, a list of keys of the same map. Project components are left out, their
  dependencies are reported with the project.
</facts>
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Submission workflow, proven by a local generation of the same graph</name>
  <files>.github/workflows/dependency-submission.yml</files>
  <read_first>
    - .github/workflows/ci.yml (the pins, the checkout and setup-java steps, the mirror step and its zizmor comment)
    - .github/workflows/gradle-wrapper-validation.yml (a main-only workflow outside the required contexts)
    - .github/actions/maven-central-mirror/action.yml
    - docs/adr/0040-workflow-hardening-rules.md (permission comments, concurrency, personas)
    - settings.gradle.kts (the project list behind the exclusion)
  </read_first>
  <action>
Step 1, the probe, before any workflow file exists (red until it passes). Prove locally that the action's Gradle run
works on this build with its configuration cache settings and that the filters of P3 select exactly the product
runtime classpaths. Work in a fresh `mktemp -d` directory outside the repository. Write there an init script
`dependency-graph.init.gradle` that does what the action's
`gradle-actions.github-dependency-graph-gradle-plugin-apply.groovy` does at 8da46b5: an `initscript` block with the
Maven repository `https://plugins.gradle.org/m2` and the classpath `org.gradle:github-dependency-graph-gradle-plugin:1.5.1`,
then `apply plugin: org.gradle.github.GitHubDependencyGraphPlugin` (F6). Export only for that command:
GITHUB_DEPENDENCY_GRAPH_JOB_CORRELATOR=dependency-submission-probe, GITHUB_DEPENDENCY_GRAPH_JOB_ID set to the current
epoch seconds (a new value per run, so a repeat run cannot reuse a configuration-cache entry),
GITHUB_DEPENDENCY_GRAPH_REF=refs/heads/main, GITHUB_DEPENDENCY_GRAPH_SHA set to `git rev-parse HEAD`,
GITHUB_DEPENDENCY_GRAPH_WORKSPACE set to the absolute repository root, DEPENDENCY_GRAPH_REPORT_DIR set to a `reports`
directory inside the temporary directory, DEPENDENCY_GRAPH_INCLUDE_CONFIGURATIONS=runtimeClasspath and
DEPENDENCY_GRAPH_EXCLUDE_PROJECTS set to the literal `:(build-logic|test-support|architecture-rules|code-rules|doctor)`.
From the repository root run `mise x -- ./gradlew` with `-I` pointing at that init script, the four `-D` flags of F3
exactly, the task `:ForceDependencyResolutionPlugin_resolveAllDependencies`, `--info` and `--console=plain`, with all
output sent to a `probe.log` in the temporary directory (the info log is large: read it only with grep). Pass these
checks, and record the numbers for the SUMMARY and the ADR:
(a) the exit status is 0 and the log contains `Configuration cache entry stored`, which proves that the run kept the
configuration cache of gradle.properties with problems set to fail and that no entry was reused;
(b) every `Including resolved configuration in dependency graph:` line names `runtimeClasspath` and one of
`:contracts-kernel`, `:contracts-events`, `:contracts-commands`, `:contracts-queries`, `:serialization-jackson`,
`:command-service`, and no including line names `:build-logic`, `:test-support`, `:architecture-rules`, `:code-rules`
or `:doctor`;
(c) the snapshot JSON in the report directory, read with jq over `.manifests[].resolved` (F14), passes three groups
of checks.
(c1) Presence: `pkg:maven/` URLs for `org.springframework.boot/spring-boot`, `org.axonframework/axon-messaging@5.4.1`,
`tools.jackson.core/jackson-databind`, at least one `io.grpc/` and at least one `io.netty/` package.
(c2) Absence of build and tooling libraries, which are on no runtime classpath: no URL whose group starts with
`com.lemonappdev`, `dev.detekt`, `com.diffplug`, `org.jetbrains.dokka`, `org.jetbrains.kotlinx/kover` or
`org.cyclonedx`, no URL whose artifact name ends in `.gradle.plugin` or contains `gradle-plugin`, and no `io.kotest/`
URL other than `io.kotest/kotest-bom@`.
(c3) The test libraries that are on the runtime classpath are explained by the Axoniq path of F13: the entry
`pkg:maven/io.axoniq.framework/axoniq-testcontainer@5.4.1` exists; the set of keys reachable from it by following
`dependencies` to a fixed point contains every key whose URL group starts with `org.junit`, `org.testcontainers`,
`org.opentest4j`, `org.awaitility`, `org.hamcrest`, `com.github.docker-java` or `org.rnorth.duct-tape`, except
artifacts whose name ends in `-bom` (the platform nodes of `:platform`); and none of those keys has `relationship`
`direct`, so no product project declares a test library itself.
Record the count of `pkg:maven/` URLs, the count of test-library packages reached through `axoniq-testcontainer`, and
the Gradle build tool entry the plugin added.
If (a) fails on a configuration-cache problem that the third-party init script or plugin causes, do not touch
gradle.properties: rerun the probe with `--no-configuration-cache` added, and if it then passes, the workflow passes the
same flag through `additional-arguments` with a comment that quotes the problem, and Task 2 records it in the ADR. If the
probe fails for any other reason, or (b) or (c) fail, stop and report the log excerpt: the scope decision P3 would need
the author. Remove the temporary directory afterwards; the probe leaves nothing in the repository (only git-ignored
`build/` output).

Step 2, write `.github/workflows/dependency-submission.yml` with the Write tool (a governed path; never a shell write).
Shape, following ci.yml and ADR-0040:
- A short header comment: what the workflow does (submits the resolved runtime classpaths of the services and libraries
  to the dependency graph, so Dependabot alerts and Renovate's security pull requests cover them) and that
  `docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md` decides what is submitted, why there
  are two jobs and why this is a workflow of its own and no required context. Facts about a single block go next to
  that block, the reasons stay in the ADR (ADR-0029).
- `name: Dependency submission`; trigger: push to `main` only (no pull-request trigger, no dispatch: the merge push is
  the first run, and a failed run is re-run from the Actions tab).
- Workflow-level `permissions: {}`. No `defaults` block, because no step has a `run:` script.
- `concurrency` with group `dependency-submission-${{ github.ref }}` and `cancel-in-progress: false`, commented: runs of
  `main` queue, so the newest commit's graph is the last one submitted.
- Job `generate`, name "Generate the dependency graph", `runs-on: ubuntu-latest`, `timeout-minutes: 20`, permissions
  `contents: read` only. Steps: `actions/checkout` with the exact pin and `persist-credentials: false` of ci.yml;
  `actions/setup-java` with the exact pin of ci.yml, `distribution: temurin`, `java-version-file: .java-version`; the
  mirror step exactly as ci.yml writes it (`name: Use the Maven Central mirror (CI only)`,
  `uses: ./.github/actions/maven-central-mirror # zizmor: ignore[self-repository]`), placed before the submission step
  with a comment that the next step both sets up Gradle and runs it, and that the basic provider restores the cache into
  the Gradle user home that already holds the init script (F7, ADR-0016); then
  `uses: gradle/actions/dependency-submission@8da46b539cd8fe6ab27ca75128919a18d757604c # v6.4.1` with
  `dependency-graph: generate-and-upload`, `cache-provider: basic` (as in ci.yml, ADR-0016),
  `cache-read-only: true` (commented: the basic key is shared by every job of `main`, and a home that holds only resolved
  dependencies must not be the entry the build jobs restore), `validate-wrappers: true` (commented: like every
  setup-gradle step of ci.yml), `dependency-graph-include-configurations: runtimeClasspath` and
  `dependency-graph-exclude-projects: ":(build-logic|test-support|architecture-rules|code-rules|doctor)"`, commented
  that ADR-0045 names the excluded projects and that a new service or library is covered with no edit. Pass no secret
  and not the configuration-cache encryption key input (P6). Add `additional-arguments` only in the case Step 1 allows.
- Job `submit`, name "Submit the dependency graph", `needs: generate`, `runs-on: ubuntu-latest`,
  `timeout-minutes: 10`, permissions `contents: write` with the one-line comment
  `# submit the snapshot through the dependency submission API`. One step only, no checkout: the same
  `gradle/actions/dependency-submission@8da46b539cd8fe6ab27ca75128919a18d757604c # v6.4.1` with
  `dependency-graph: download-and-submit` and `cache-disabled: true`, commented that the write token reaches only this
  step, which downloads the graph of this run and posts it, and that no repository code runs in this job (P2, F4, F5).

Step 3, lint the workflow: actionlint and the online zizmor step through `mise x -- scripts/lint.sh actionlint zizmor`,
then the pedantic persona (`mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`,
an ADR-0040 review duty) and the auditor persona (same command with `--persona=auditor`): the auditor run must still
report exactly the accepted findings ADR-0040 lists (six `secrets-outside-env`) and none in the new file. Fix every
finding in the workflow; never add an ignore comment beyond the `self-repository` one that ci.yml already carries for
the mirror step. Run `mise x -- ./gradlew spotlessCheck --console=plain` (Prettier formats YAML) and fix with
`spotlessApply`. Commit with a `ci(261216-poq): ...` subject.
  </action>
  <verify>
    <automated>mise x -- scripts/lint.sh actionlint zizmor && mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions && mise x -- ./gradlew spotlessCheck --console=plain && test "$(grep -v '^ *#' .github/workflows/dependency-submission.yml | grep -c 'gradle/actions/dependency-submission@8da46b539cd8fe6ab27ca75128919a18d757604c # v6.4.1')" -ge 2 && test "$(grep -v '^ *#' .github/workflows/dependency-submission.yml | grep 'gradle/actions/dependency-submission@' | grep -vc '@8da46b539cd8fe6ab27ca75128919a18d757604c # v6.4.1$')" -eq 0 && test "$(grep -v '^ *#' .github/workflows/dependency-submission.yml | grep -c 'contents: write')" -eq 1 && test "$(grep -cE '^ +contents: write # .+' .github/workflows/dependency-submission.yml)" -eq 1 && test "$(grep -v '^ *#' .github/workflows/dependency-submission.yml | grep -cE 'secrets\.|pull_request|cache-encryption-key')" -eq 0 && test "$(grep -v '^ *#' .github/workflows/dependency-submission.yml | grep -c 'actions/checkout@')" -eq 1 && git diff --quiet 0324c9c8 -- .github/workflows/ci.yml .github/workflows/gradle-wrapper-validation.yml gradle.properties</automated>
    Gate baselines, measured on HEAD 0324c9c8 (the workflow file is absent there, so every count over it prints 0):
    - the workflow file [HEAD=absent EXPECT==present @0324c9c8]
    - pinned dependency-submission uses lines, one per job [HEAD=0 EXPECT>=2 @0324c9c8]
    - dependency-submission uses lines with another ref [HEAD=0 EXPECT==0 @0324c9c8 GUARD MUTATION: a uses line of gradle/actions/dependency-submission at a tag or another SHA]
    - non-comment `contents: write` lines [HEAD=0 EXPECT==1 @0324c9c8]
    - `contents: write` lines with a trailing reason comment [HEAD=0 EXPECT==1 @0324c9c8]
    - non-comment lines with a secret, a pull-request trigger or the encryption key input [HEAD=0 EXPECT==0 @0324c9c8 GUARD MUTATION: a secrets reference, a pull_request trigger or the cache encryption key input added to the workflow]
    - checkout steps, in the generate job only [HEAD=0 EXPECT==1 @0324c9c8]
    - exit status of git diff --quiet over ci.yml, gradle-wrapper-validation.yml and gradle.properties [HEAD=0 EXPECT==0 @0324c9c8 GUARD MUTATION: any edit of ci.yml, gradle-wrapper-validation.yml or gradle.properties]
  </verify>
  <done>
The probe of Step 1 passed checks (a), (b), (c1), (c2) and (c3), and its numbers (Maven package count, test-library
packages reached through `axoniq-testcontainer`, included projects, the Gradle build tool entry, whether the
configuration cache stayed on) are noted for the SUMMARY. The workflow exists in the shape
of Step 2, both jobs named, the generate job read-only with no secret, the submit job the only one with
`contents: write`, without checkout and Gradle. actionlint, zizmor online, pedantic and auditor (no new finding) and
spotlessCheck pass on the committed file.
  </done>
  <reversibility rating="reversible">Deleting the workflow stops further submissions; a snapshot already submitted is replaced by the next submission of the same correlator or ages out with the commit it belongs to.</reversibility>
</task>

<task type="auto">
  <name>Task 2: ADR-0045 owns dependency vulnerability monitoring; repoint renovate.json5, docs/tooling.md and SECURITY.md</name>
  <files>docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md, renovate.json5, docs/tooling.md, .github/SECURITY.md</files>
  <read_first>
    - docs/templates/adr.md (front matter, required sections, Confirmation guidance; no Coming from aggregates subsection here, because an aggregate design would decide the same way)
    - docs/adr/0040-workflow-hardening-rules.md and docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md (house style: grouped options, bold-led rules, dated evidence)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (one owner per rule; the review question in its Confirmation)
    - .claude/skills/writing-for-readers/SKILL.md (load it before drafting the ADR and the SECURITY.md sentence)
    - renovate.json5 lines 31-45, docs/tooling.md lines 598-633, .github/SECURITY.md lines 55-70
  </read_first>
  <action>
Load the writing-for-readers skill, then write `docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md`
with the Write tool. Front matter: `status: "accepted"`, `date: "2026-12-16"`,
`decision-makers: ["repository author (quick task 261216-poq, 2026-12-16)"]`. Title
`# ADR-0045: Dependency vulnerability alerts from the GitHub dependency graph and a submitted Gradle graph`. No Coming
from aggregates subsection. Content, told from what a maintainer knows to what is new:

- Context and Problem Statement: the maintainer wants an alert, and a fix pull request, when a published advisory
  affects a dependency the services run with. The chain is the dependency graph, Dependabot alerts on it (on, F8) and
  Renovate's `vulnerabilityAlerts`, which reads those alerts and opens a security pull request (F9). The measurement of
  2026-12-16 (F8): 30 packages and none from Maven, because GitHub does not resolve this Gradle build on its own, so no
  alert can fire for Spring Boot, Axon Framework, Jackson, gRPC, Netty and their transitive dependencies. CodeQL analyses
  only the workflow language here (ADR-0002) and secret scanning reads the repository's own text, so neither covers
  dependencies. The question.
- Decision Drivers: alerts cover every dependency the services run with, transitive ones included; no job that runs
  build code holds a write token (the job grants of ADR-0001); pull requests are neither blocked nor asked to submit;
  no secret in the submission; the seven-day cooldown stays the defence against a compromised fresh release of code
  that runs in CI and on workstations; one alert source per dependency.
- Considered Options, grouped as ADR-0041 does ("X versus Y (chosen)"), only those weighed: GitHub's automatic
  dependency submission versus `gradle/actions/dependency-submission` in a repository workflow (F10); every
  configuration of every project and the included build (the action's default) versus the runtime classpaths of the
  product projects (P3); one job that generates and submits versus two jobs (P2); a main-only job in ci.yml versus a
  workflow of its own (P1), and a submission from pull requests for the dependency review action, rejected because a
  pull request from a fork cannot get the write permission and Renovate, whose pull requests a human merges, is the only
  way versions change; `osvVulnerabilityAlerts` on versus off (P4).
- Decision Outcome: "Chosen options: ..." with the reason, then bold-led rules, each with its why and evidence:
  **Alerts and security pull requests** (Dependabot alerts stay on and Dependabot security updates stay off, as
  `.github/repository-settings.json` declares, because Renovate is the one bot that opens update pull requests;
  Renovate waives the cooldown for a security pull request, which carries the `security` label and is never
  automerged, so a human reviews it); **The submission** (the workflow, every push to `main`, `runtimeClasspath` of
  every project of the root build except the four named tooling and test projects and nothing of `:build-logic`, the
  Gradle version reported too, and why an exclude list; the graph reports what ships, so it is not filtered further
  by group or artifact); **Test libraries that ship today** (F13 and the probe's (c3) count: Testcontainers, JUnit,
  Awaitility, Hamcrest and their dependencies are on the runtime classpath of `:command-service` only through
  `io.axoniq.framework:axoniq-testcontainer:5.4.1`, which Axoniq's auto-configuration declares in compile scope, so
  their alerts are real while they ship and are handled like any other; a planned separate change keeps
  `axoniq-testcontainer` off the runtime classpath of the service, marked as an upstream workaround with its own
  upstream record, and then these packages leave the graph with no change to the workflow. Name that change by
  description only: no upstream record number exists yet, so write none and no upstream marker); **Two jobs** (F4 with a link to `sources/src/execution/gradle.ts`
  at 8da46b5); **A workflow of its own** (P1, not a need of `ci-success`, a failed run shows on the `main` commit);
  **What the alerts leave out** (F12: the Gradle plugins and build-logic, the test and tooling libraries that only the
  test suites and tooling modules use, container images,
  mise tools outside npm and PyPI and the GSD pin, all of which reach new versions only through Renovate's normal
  updates after the cooldown; container image scanning is a planned tool of Phase 6 on the tooling page);
  **Renovate's OSV alerts stay off** (P4 with F9); **The Gradle run** (gradle.properties unchanged; the action runs this
  one build without isolated projects through its own flags, F3; whether the configuration cache stays on, as the
  Task 1 probe found; no configuration-cache entry is restored, P6).
- Consequences: Good and Bad, the Bad ones including that a run which resolves no graph uploads nothing and still ends
  green (F5), that the excluded dependencies get no alert, that the test libraries of F13 raise alerts for code that
  should not ship until the planned exclusion lands, that the generate job runs Gradle without isolated projects,
  and that the graph plugin is downloaded without checksum verification until Gradle dependency verification lands
  (Phase 6), with a read-only token in that job.
- Confirmation: the Lint job's actionlint and zizmor steps and the ADR-0040 persona duty for the workflow; the
  post-merge check that the SBOM lists `pkg:maven/` packages (command in the plan's verification section), repeated
  after a change of the workflow, its filters or the major version of the action; the Settings drift workflow compares
  `vulnerability_alerts` and `automated_security_fixes`. State that no vulnerable dependency is planted to prove an
  alert: the proof is that the submitted packages appear in the graph that Dependabot reads, cross-checked against the
  advisory database.
- More Information: the measurement and the probe numbers from Task 1; the facts with their sources (F1 to F14, links
  at the pinned commits; for F13 the POM of `axoniq-spring-boot-autoconfigure` 5.4.1 on Maven Central); revisit when
  the planned exclusion of `axoniq-testcontainer` lands, when CICD-05 lands (a scan that fails a build), when the build holds release secrets
  (signed releases, Phase 12) and its classpaths then matter, when the action stops passing its environment to Gradle,
  when GitHub's automatic submission gains filters and a pinnable action, or when Renovate's malicious-package
  detection leaves experimental or works without `osvVulnerabilityAlerts`.

Then the three citations, each a governed path edited with the Edit tool:
- renovate.json5, the four comment lines above `vulnerabilityAlerts` (lines 41-44): keep only facts about this line and
  cite the owner by its repository path, the form the file's other comments use. Say that
  `docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md` decides how security pull requests
  are treated (cooldown waived by Renovate, never automerged, a human reviews them), and keep the sentence that, like the
  other manual pull requests, they are rebased only when they conflict (see the last package rule). The setting line
  itself and every other non-comment line stay byte-identical.
- docs/tooling.md, the bullet "Security pull requests: ..." at line 631 of GSD updates: replace it with the corrected
  statement of P7: no vulnerability alert reaches the pin, because the dependency graph does not read
  `governance/gsd-version`, so a fixed release arrives as the normal update described above, with a link
  `[ADR-0045](adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md#decision-outcome)`.
- .github/SECURITY.md, the out-of-scope bullet "An advisory that is already published ..." (lines 63-65): keep that a
  published advisory is out of scope because it is public, say that Dependabot alerts and Renovate security pull
  requests track it for the dependencies the dependency graph covers, which ADR-0045 lists, linked with the absolute URL
  `https://github.com/aanbrn/axon5-dcb-courses/blob/main/docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md`,
  and keep that a normal issue or a pull request that bumps the version is welcome.

Run the checks below, fix every finding at its cause (Vale errors, typos, Prettier formatting through `spotlessApply`),
answer the three questions of ADR-0029's Confirmation for the ADR, the tooling bullet and the SECURITY.md bullet (for the
SUMMARY), and commit with a `docs(261216-poq): ...` subject.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkAdrs checkToolingInventory checkImageReferences checkUpstreamRecords spotlessCheck --console=plain && mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh vale typos latin-script link-cycles renovate && test -f docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md && test "$(grep -c '^# ADR-0045: ' docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)" -eq 1 && test "$(grep -c 'osvVulnerabilityAlerts' docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)" -ge 1 && test "$(grep -c 'axoniq-testcontainer' docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md)" -ge 1 && test "$(grep -c 'docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md' renovate.json5)" -eq 1 && test "$(grep -c '^  vulnerabilityAlerts: { addLabels: \["security"\], automerge: false, rebaseWhen: "conflicted" },$' renovate.json5)" -eq 1 && renovate_diff="$(git diff 0324c9c8 -- renovate.json5)" && test -z "$(printf '%s\n' "$renovate_diff" | grep -E '^[-+]' | grep -vE '^(\+\+\+|---) ' | grep -vE '^[-+] *//')" && test "$(grep -c 'adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md' docs/tooling.md)" -ge 1 && test "$(grep -c 'docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md' .github/SECURITY.md)" -eq 1</automated>
    Gate baselines, measured on HEAD 0324c9c8 (git diff runs first and its status is checked before the filter reads it):
    - the ADR file [HEAD=absent EXPECT==present @0324c9c8]
    - its `# ADR-0045: ` title line [HEAD=error:2 EXPECT==1 @0324c9c8]
    - `osvVulnerabilityAlerts` in the ADR [HEAD=error:2 EXPECT>=1 @0324c9c8]
    - `axoniq-testcontainer` in the ADR, the known consequence of F13 [HEAD=error:2 EXPECT>=1 @0324c9c8]
    - ADR-0045 path in renovate.json5 [HEAD=0 EXPECT==1 @0324c9c8]
    - ADR-0045 path in docs/tooling.md [HEAD=0 EXPECT>=1 @0324c9c8]
    - ADR-0045 path in .github/SECURITY.md [HEAD=0 EXPECT==1 @0324c9c8]
    - the unchanged `vulnerabilityAlerts` setting line [HEAD=1 EXPECT==1 @0324c9c8 GUARD MUTATION: any edit of the vulnerabilityAlerts setting line in renovate.json5]
    - non-comment changed lines of renovate.json5 against 0324c9c8 [HEAD=0 EXPECT==0 @0324c9c8 GUARD MUTATION: any change of a non-comment line in renovate.json5]
  </verify>
  <done>
ADR-0045 exists with the sections and rules above, passes checkAdrs and both architecture suites, and its More
Information holds the probe numbers. renovate.json5 changed only in comment lines and cites ADR-0045 by path;
docs/tooling.md states that no alert reaches the GSD pin and links ADR-0045; SECURITY.md names what the alerts track and
links ADR-0045 by absolute URL. Vale, typos, latin-script, link-cycles, the Renovate validator, checkImageReferences,
checkUpstreamRecords, checkToolingInventory and spotlessCheck pass on the committed content.
  </done>
</task>

<task type="auto">
  <name>Task 3: Close the todo, run the full gate and write the SUMMARY</name>
  <files>.planning/todos/completed/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md, .planning/todos/pending/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md, .planning/quick/261216-poq-submit-the-gradle-dependency-graph-for-v/261216-poq-SUMMARY.md</files>
  <read_first>
    - .planning/todos/pending/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md
    - .planning/todos/completed/2026-12-16-remove-the-copies-of-adr-0037-and-adr-0039-rules.md (the Outcome form)
  </read_first>
  <action>
Move the todo with plain `git mv` from `.planning/todos/pending/` to `.planning/todos/completed/`, keep its front matter,
Problem and Solution unchanged, and append a `## Outcome` section dated 2026-12-16 that names quick task 261216-poq and
ADR-0045 and says what landed: the workflow and its two jobs, the submitted scope, the local probe result, the test
libraries that ship through `axoniq-testcontainer` and the follow-up todo "Keep axoniq-testcontainer off the runtime
classpath", that `osvVulnerabilityAlerts` stays off and why in one clause, the corrected GSD-pin bullet, and that the orchestrator
confirms the Maven packages in the dependency graph after the merge (the check in this plan's verification section),
because the first submission runs on the merge push. Commit with a `docs(261216-poq): ...` subject.

Then run the full gate on the final commit: `mise x -- scripts/lint.sh` (all steps; its eol step needs a clean tree, so
run it after the commit) and confirm that only the planned files changed:
`git diff --name-status 0324c9c8 HEAD` lists exactly the files of this plan's `files_modified` (the todo as a rename)
plus the files of the orchestrator's planning commits (this PLAN.md, COVERAGE.md, `.planning/STATE.md` and the
follow-up todo `.planning/todos/pending/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md`). No Kotlin or Gradle file changed, so Qodana and the regression-gate
build are not required (verify-touched-modules sections 1 and 3); say so in the SUMMARY.

Write the SUMMARY with: the Verification list in the form of verify-touched-modules section 7 (every command of Tasks 1
to 3 verbatim, its result and the commit); the probe numbers; the three ADR-0029 answers for each changed Markdown
artifact; the decisions P1 to P7 as taken; and a section "For the orchestrator after merge" that repeats the post-merge
checks of this plan's verification section.
  </action>
  <verify>
    <automated>test ! -e .planning/todos/pending/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md && test "$(grep -c '^## Outcome' .planning/todos/completed/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md)" -eq 1 && test "$(grep -c '261216-poq' .planning/todos/completed/2026-12-16-submit-the-gradle-dependency-graph-for-vulnerability-alerts.md)" -ge 1 && todo_diff="$(git diff -M 0324c9c8 HEAD -- .planning/todos)" && test -n "$todo_diff" && test -z "$(printf '%s\n' "$todo_diff" | grep -E '^-' | grep -vE '^--- (a/|/dev/null)')" && mise x -- scripts/lint.sh</automated>
    Gate baselines, measured on HEAD 0324c9c8 (git diff runs first and its status is checked; `-M` reports the move as a
    rename, so the diff holds only the added Outcome lines):
    - the pending todo [HEAD=present EXPECT==absent @0324c9c8]
    - `## Outcome` in the completed todo [HEAD=error:2 EXPECT==1 @0324c9c8]
    - `261216-poq` in the completed todo [HEAD=error:2 EXPECT>=1 @0324c9c8]
    - removed lines in the todo diff, so front matter, Problem and Solution stay as they were [HEAD=0 EXPECT==0 @0324c9c8 GUARD MUTATION: an edit or removal of a front matter, Problem or Solution line of the todo]
  </verify>
  <done>
The todo is closed with its Outcome, the full scripts/lint.sh passes on the final commit, only the planned files changed,
and the SUMMARY holds the verification list, the probe numbers, the ADR-0029 answers and the post-merge checks.
  </done>
</task>

</tasks>

<threat_model>
ASVS level 1. Block on: high (workflow.security_asvs_level = 1, workflow.security_block_on = high).

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Gradle build code to the job token | The generate job runs every plugin, build script and resolved dependency of the build inside the action's process environment (F4) |
| Generate job to submit job | The graph crosses as a workflow artifact of the same run; the submit job posts what it downloads with a write token |
| Third-party action and plugin to the runner | `gradle/actions` and the dependency graph plugin it downloads run with the job's permissions |
| Dependency graph to Renovate | Alerts decide which pull requests skip the seven-day cooldown |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-poq-01 | Elevation of privilege | Gradle run in the submission workflow | high | mitigate | Two jobs (P2): the generate job holds `contents: read` only, the submit job holds `contents: write`, checks nothing out and runs no Gradle. Task 1 gates: one non-comment `contents: write` line, one checkout, workflow-level `permissions: {}` |
| T-poq-02 | Tampering | `gradle/actions/dependency-submission` | medium | mitigate | Pinned by full commit SHA 8da46b5 with `# v6.4.1`, the commit of the existing setup-gradle and wrapper-validation pins; zizmor online checks for impostor commits; Renovate updates the pin after the cooldown |
| T-poq-03 | Information disclosure | Secrets in the submission workflow | medium | mitigate | No secret is referenced and the encryption key input is not passed (P6); checkout keeps `persist-credentials: false`; Task 1 gate counts zero non-comment secret references; the auditor persona must report no new `secrets-outside-env` |
| T-poq-04 | Tampering | Graph artifact between the jobs | low | accept | Only jobs of the same run can upload artifacts to it, the generate job is the only producer, and the action copies only the snapshot fields into the request (`toSnapshotRequest` in `dependency-graph.ts`) |
| T-poq-05 | Denial of service | Monitoring coverage (empty or partial graph) | medium | mitigate | The local probe proves the scope before merge; the post-merge SBOM check proves the first submission; ADR-0045 names the residual that a run resolving no graph ends green (F5) and requires the SBOM check after any change of the workflow or its filters |
| T-poq-06 | Tampering | Dependency graph plugin download | medium | accept | Fetched by the action from the Gradle Plugin Portal over HTTPS at the version the pinned action names, without checksum verification until Gradle dependency verification lands (Phase 6); it runs with a read-only token and can at worst falsify the graph of one run; recorded in ADR-0045 |
| T-poq-07 | Tampering | Shared Gradle cache of `main` | low | mitigate | `cache-read-only: true` in the generate job, so its dependency-only home never becomes the entry the build jobs restore (F7); the job runs only on reviewed `main` code |
| T-poq-08 | Elevation of privilege | Renovate security pull requests that skip the cooldown | medium | mitigate | `vulnerabilityAlerts` keeps `automerge: false`, so a human reviews every one; governed paths still need the `governance-approved` label (ADR-0041); OSV alerts stay off, so tooling code keeps the cooldown (P4) |
| T-poq-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is planned; the only new `uses` is the existing gradle/actions commit; every local tool runs from the `mise.lock` pins |
</threat_model>

<verification>
Before merge (executor): the probe of Task 1, the verify commands of Tasks 1 to 3, all on the final commit.

After merge (orchestrator, read-only GET calls; the merge push runs the first submission):
1. The `Dependency submission` run of the merge commit succeeded in both jobs:
   `gh run list --workflow dependency-submission.yml --branch main --limit 1 --json conclusion,headSha,databaseId`.
2. The dependency graph lists Maven packages:
   `gh api --method GET repos/aanbrn/axon5-dcb-courses/dependency-graph/sbom --jq '[.sbom.packages[].externalRefs[]?.referenceLocator | select(startswith("pkg:maven/"))] | length'`
   is greater than 0, the list holds `pkg:maven/org.springframework.boot/spring-boot@` and
   `pkg:maven/org.axonframework/axon-messaging@5.4.1`, holds no `com.lemonappdev`, `dev.detekt` or `com.diffplug`
   package and no `io.kotest` package other than `kotest-bom`. `org.testcontainers` and `org.junit` packages are
   expected next to `pkg:maven/io.axoniq.framework/axoniq-testcontainer@5.4.1` until the follow-up todo "Keep
   axoniq-testcontainer off the runtime classpath" lands (F13).
3. Alerts are computed for them: `gh api --method GET repos/aanbrn/axon5-dcb-courses/dependabot/alerts -f ecosystem=maven -f state=open`
   answers, and for the submitted Maven versions the global advisory database
   (`gh api --method GET /advisories -f ecosystem=maven -f affects=<package@version,...>`, in batches) returns no
   advisory without a matching open alert. No vulnerable dependency is planted for this check.
4. The repository's `main` CI run of the merge commit is green, as after every merge.
</verification>

<success_criteria>
- A push to `main` generates the graph read-only and submits it from a job that runs no repository code.
- The submitted scope is the product runtime classpaths, proven locally before merge and in the dependency graph after.
- ADR-0045 is the single owner of dependency vulnerability monitoring, and renovate.json5, docs/tooling.md and
  .github/SECURITY.md cite it instead of restating it.
- No change to gradle.properties, ci.yml, the wrapper validation workflow or the repository settings.
- The todo is closed with its Outcome; every gate of verify-touched-modules that the touched files require passed.
</success_criteria>

<output>
Create `.planning/quick/261216-poq-submit-the-gradle-dependency-graph-for-v/261216-poq-SUMMARY.md` when done.
</output>
