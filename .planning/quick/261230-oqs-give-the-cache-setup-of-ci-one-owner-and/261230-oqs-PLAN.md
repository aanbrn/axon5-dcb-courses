---
phase: quick-261230-oqs
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .github/actions/setup-gradle-ci/action.yml
  - .github/actions/setup-mise/action.yml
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
  - .planning/todos/completed/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
  - .planning/todos/completed/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md
files_deleted:
  - .planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
  - .planning/todos/pending/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md
autonomous: true
requirements: [INFRA-09, INFRA-10, CICD-03, UPS-04]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The version of setup-gradle, its cache settings and their reason stand in one file, and so do the version of mise-action, the reading of min_version and the switch that leaves the JDK and Node.js to their own actions. ci.yml calls both files and repeats none of it"
    - "Through the two actions every job gets what it had: main saves the Gradle home, a pull request and a fork only read it, upstream-records never saves it and gets no key, and each job names its own tools in ci.yml. The logs of the pull request and of the main run after the merge show it"
    - "A pull request that changes a local action runs the TestKit suite, and a new pin inside a local action shows in the upstream records advisory"
    - "The next entry that main saves holds only what the fixtures of that run resolved, because a run on main without an exact hit starts empty, and a pull request still restores the latest entry by prefix. No check of the plan proves this: only the main run after the merge does, and the first pull request after it whose key differs"
    - "ADR-0057 says that the dependency graph does not see the pins of local actions, and what that costs"
  artifacts:
    - path: ".github/actions/setup-gradle-ci/action.yml"
      provides: "The one call of setup-gradle in ci.yml's jobs, with who may write the cache"
      contains: "cache-read-only: ${{ inputs.cache-read-only == 'true' || github.ref != 'refs/heads/main' }}"
    - path: ".github/actions/setup-mise/action.yml"
      provides: "The one mise setup of the jobs"
      contains: "MISE_DISABLE_TOOLS=java,node"
    - path: ".github/workflows/ci.yml"
      provides: "The jobs, each with only its own differences, and the restore key without a prefix on main"
      contains: "github.ref != 'refs/heads/main' && format('testkit-modules-{0}-', runner.os) || ''"
    - path: "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
      provides: "What an entry holds, the measurement, the price and the rejected cleanup"
      contains: "Amendment of 2026-12-30 (quick task 261230-oqs)"
    - path: "docs/adr/0057-required-dependency-review-of-pull-requests.md"
      provides: "What the dependency review does not see of a local action"
      contains: "The pins of a local action"
  key_links:
    - from: ".github/workflows/ci.yml"
      to: ".github/actions/setup-gradle-ci/action.yml"
      via: "a uses line in each of the six Gradle jobs, five of them with the key"
      pattern: "uses: \\./\\.github/actions/setup-gradle-ci"
    - from: ".github/workflows/ci.yml"
      to: ".github/actions/setup-mise/action.yml"
      via: "a uses line in the five jobs that need mise tools"
      pattern: "uses: \\./\\.github/actions/setup-mise"
    - from: "scripts/ci/functional-test-inputs.sh"
      to: ".github/actions"
      via: "INPUTS, the directory of all local actions"
      pattern: "^  \\.github/actions$"
    - from: "scripts/upstream/changed-dependencies.sh"
      to: ".github/actions"
      via: "workflow_uses reads the uses lines of both directories"
      pattern: "-- \\.github/workflows \\.github/actions"
---

<objective>
Five jobs of `ci.yml` repeat the setup of mise, and six repeat the call of `setup-gradle` with its cache settings. Give
each of the two one owner, a local composite action, and leave in a job only what is special about it.

The TestKit dependency cache of the job `functional-test` grows with every dependency update, because main restores the
older entry and saves it again with the new versions on top. Let main start from an empty cache when the key changed, so
that an entry holds what the fixtures resolve and nothing else.

Purpose: a change of the cache policy or of a version touches one file, and an entry stops carrying about 190 MB that no
build reads.
Output: two composite actions, a shorter `ci.yml`, three scripts that read the new places, an amended ADR-0033, four
updated ADRs, a corrected row in docs/tooling.md and two closed todos.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.github/workflows/ci.yml
@.github/actions/maven-central-mirror/action.yml
@docs/adr/0016-ci-dependency-downloads.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/verify-before-commit/SKILL.md

Every path without a leading slash is relative to the root of the checkout, and every command runs from there. The patches
belong to commit 4d94a7d1. The orchestrator merges origin/main into the lane before the execution.

## Decisions of this plan

| Decision | Reason | Strongest counter-argument, and why it does not win |
|---|---|---|
| Both setups become composite actions | The post steps are the usual objection, and they work: the runner registers the post step of an action nested in a composite action and evaluates its inputs again with the inputs of the outer step, so `setup-gradle` still saves the Gradle home at the end of the job. Renovate reads `action.yml` files, zizmor audits them, and actionlint checks that a job passes only inputs that the action has | GitHub's dependency graph does not read them, see the next row. A reader of `ci.yml` also has to open a second file. The file has 23 lines and holds the reason that stood five times |
| The pins `jdx/mise-action` and `gradle/actions/setup-gradle` leave the dependency graph, which is accepted and recorded in ADR-0057 | GitHub reads action pins from `.github/workflows/` only. It costs no alert: GitHub raises alerts for actions "that use semantic versioning, not SHA versioning", and ADR-0040 pins each action by commit SHA, so none comes for them today either. Renovate still proposes their updates (see Proof at planning time) | What is lost is their entry in the graph and their line in the comparison that Dependency review reads. Whether that review would ever report an advisory on a SHA pin is not measured. Keeping one `uses:` in a workflow only for the graph would bring back the second place of the version |
| `upstream-records` uses the action too, with the input `cache-read-only: true` | Otherwise the version and the provider stand twice | An input for one job. The difference is a rule of ADR-0040 and ADR-0016, so it stays visible in the job that has it |
| Each job passes the key | A composite action cannot read `secrets`. So `ci.yml` still shows which jobs hold the key, zizmor still reports the same five findings of the auditor persona there, and a fork still passes an empty value | None |
| `MISE_DISABLE_TOOLS` moves into `setup-mise`, written to `GITHUB_ENV` | Five jobs set it with the same reason. Later steps run mise shims, so it has to reach them. No step before the action uses mise. zizmor accepts the write in all three personas, because the text is fixed | A job-level `env` is plainer. It is the repetition that this task removes |
| The two shell steps of `setup-mise` lose the shellcheck pass of actionlint | actionlint reads workflows only, and `maven-central-mirror` has the same gap. The version script moved unchanged, the write to `GITHUB_ENV` is one fixed line, and shellcheck passed on both once at planning time | A lint step for `run:` in actions would close the gap for five lines of shell |
| The mirror stays a step of its own | It is one line and changes for another reason (ADR-0016), and `dependency-submission.yml` uses it without `setup-gradle` | One composite action for both would save six steps. It would tie the mirror to the cache |
| `setup-java` and `setup-node` stay in the jobs | They hold no reason and no policy, only the file that names the version | None |
| `dependency-submission.yml` keeps its call | It calls another action, `gradle/actions/dependency-submission`, with other inputs | None |
| The functional-test job counts the whole directory `.github/actions` as an input | It uses all three local actions. A list of three paths would miss a fourth without a message | A change of an action that the job does not use would run the suite once too often. There is none |
| Main restores no older TestKit entry | One line. The entry is then right by construction, whatever Gradle does inside its cache | Main downloads the dependencies again when the key changed, 33 times in the last 20 days, about 300 MB from the mirror each time. Pull requests, which are most runs, stay warm |
| No cleanup by Gradle before the save | The public setting `setRemoveUnusedEntriesAfterDays` counts whole days, and a home on a runner is minutes old. `setRemoveUnusedEntriesOlderThan` takes a point in time but exists only in `CacheResourceConfigurationInternal`. The times of the last use lie in `caches/journal-1`, which the entry does not hold | It would save main the downloads. It needs an extra Gradle call, an init script and an internal setting |
| The key gets the prefix `testkit-modules-` | With the old prefix main would get an exact hit on the old entry, because nothing else in the key changes here, and would keep its 685.5 MB | A rename for an effect that happens once |

## What was measured

On GitHub, read on 2026-12-30: 22 entries take 12.54 GB, above the limit of 10 GB. Four `testkit-deps-Linux-` entries of
main take 685.5 MB each, two Qodana entries 1.97 GB each, two setup-java entries 566.7 MB each, and the mise entries
about 2.9 GB together. The logs of main show how the TestKit entry grew:

| Run on main | Entry saved |
|---|---|
| 2026-12-10, 0ac97a22 | 510.8 MB |
| 2026-12-17, 3cd4b470 | 599.5 MB |
| 2026-12-18, 3a0d1428 | 679.8 MB |
| 2026-12-27, 801ceb5b | 685.5 MB |
| 2026-12-30, 82eff7eb | 685.5 MB |

Three local runs of `:build-logic:functionalTestLanes` in a scratch clone of 82eff7eb, with the mirror switched on
and four workers, as on CI, and with an outer Gradle home that held only the mirror script and the Gradle distribution
before the first run. A proxy counted what the fixture builds of the first two runs downloaded. "Packed" is `tar` with `zstd`, as `actions/cache` packs.

| Start of the TestKit home | Tests | Module versions left | Files | Packed | Downloaded |
|---|---|---|---|---|---|
| Empty, as main will start | 344 passed | 433 | 559.1 MB | 497.8 MB | 222.7 MB from the mirror, 1.2 MB from Maven Central and the Plugin Portal |
| The packed entry of the first run, without lock files | 344 passed | 433, the same | 559.1 MB | not packed | 0.4 MB, all from the mirror |
| An older home of this machine (432 versions, 478.6 MB), as main starts today | 344 passed | 581, of which no fixture uses 148 (204.1 MB) | 763.5 MB | 676.5 MB | not counted |

- The third row shows the defect: Gradle removes nothing, and the result is as large as the entry on GitHub.
- The second row shows that the entry of an empty start is complete.
- Several versions of one module are no waste by themselves: the clean home holds the Kotlin compiler in 2.4.10, 2.4.21
  and 2.5.0, because detekt, Dokka and the build each bring their own. So a rule "keep the newest version" would be wrong.
- On this machine Gradle also found files in the local Maven repository. 246.5 MB of the clean home are files that the
  outer home holds too, so a runner downloads about 310 MB from the mirror.

## What the todos say, and what is true today

- Every line number of the first todo is old. The counts hold: five mise blocks, five equal `setup-gradle` blocks and the
  read-only sixth in `upstream-records`.
- It misses what reads those blocks: `functional-test-inputs.sh` and its test, `test-lint.sh`, which looks for
  `uses: jdx/mise-action` in the lint job, and `changed-dependencies.sh`, which reads the pins of the workflows only and
  would lose `jdx/mise-action`. It misses the five copies of `MISE_DISABLE_TOOLS` too.
- The second todo names 389 MB and 600 MB. The entry holds 685.5 MB now, and four of them exist at a time.
- It expects the growth to come from "every older version". The measurement confirms it.
- It asks how the change works with the mirror. The mirror script is part of the key, and both runs from an empty and from
  a saved home resolved through it.

## Governed files

`.github/workflows/ci.yml`, `.github/actions/setup-gradle-ci/action.yml`, `.github/actions/setup-mise/action.yml`,
`scripts/ci/functional-test-inputs.sh` and `scripts/ci/test-functional-test-inputs.sh`. Create and edit them with the
Write and Edit tools only, never with `git apply` or another shell write. When the author declines a prompt, stop and
report. The pull request needs the `governance-approved` label.

A version bump by Renovate inside a local action stays free of the label: the exemption of `check-pr.sh` compares the
changed lines and not the path.

## Review questions of ADR-0029

- One reason to change: `setup-gradle-ci` changes with the cache policy of the Gradle jobs, `setup-mise` with the way CI
  installs mise. `ci.yml` changes with what the jobs do.
- One owner: `setup-gradle-ci` owns the settings of `setup-gradle`, and ADR-0016 the decision that only main writes.
  `mise.toml` owns the mise version, and `setup-mise` reads it. `ci.yml` owns the tools of each job, and `scripts/lint.sh`
  those of the lint job. The TestKit cache steps own their key, and ADR-0033 what an entry holds. ADR-0057
  owns what the dependency review does not see.
- What repeats an owner and stays: the comment at the save step of the TestKit cache says that only main writes. It is
  the reason of a second cache with its own condition. `scripts/doctor.sh` reads `min_version` with the same expression
  for another purpose, a check on the machine of a developer.
- Links: the jobs point to the actions, the actions to ADR-0016 and to the files that name versions, and nothing points
  back. The two input lists of the scripts point to the directory of the actions.
- Name and place: both actions are named after what they set up and lie next to `maven-central-mirror`.

## Tests that prove the kept behaviour

| Behaviour | Proof |
|---|---|
| The tools of `functional-test` are those that its input script counts | `test-functional-test-inputs.sh`, the drift guard. It reads `install_args` from the job, so the input of `setup-mise` keeps that name |
| Every local action counts as an input of the suite | The same script, one case for each action. The two new cases fail on the old list |
| The lint job installs the list of `scripts/lint.sh`, reads it before the setup and fetches GSD after it | `test-lint.sh`. It fails on the old workflow after its change |
| A pin inside a local action shows in the advisory | `test-changed-dependencies.sh`, a new case. It fails with the old script |
| Every action is pinned by commit with the right comment | The zizmor step of the lint, which reads `.github/actions` already |
| A job passes only inputs that the action has | actionlint. A misspelled `cache-encryption-key` failed it in the scratch clone |
| `setup-mise` finds the version and stops without one | Its two shell steps ran in an empty environment: `version=2026.12.15`, and exit 1 for a `mise.toml` without `min_version`. No test keeps this, as before |
| Which run saves, which key reaches the job, what mise restores | Only a CI run, see below |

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

## Proof at planning time

- The first version of the patches was proven on 82eff7eb, with the whole lint (19 of 19 steps, shell tests included) and
  both architecture suites. The revision of the plan changed only comments, docs/tooling.md and ADR-0057, and these
  patches were applied to 4d94a7d1 in a new scratch clone, one commit for each task.
- There the checks of each task passed at its commit: `test-lint.sh` 177, `test-functional-test-inputs.sh` 184,
  `test-wait-for-dependency-snapshots.sh` 167 and `test-changed-dependencies.sh` 117 cases, actionlint and zizmor in the
  pedantic persona. The auditor persona reports six findings, as before.
- On the last commit `spotlessCheck`, `checkAdrs`, `checkUpstreamRecords`, `checkToolingInventory` and `scripts/lint.sh`
  without its shell tests passed. The architecture suites and the shell tests that read none of these files did not run
  again; Task 3 runs them.
- Without the change the tests fail: `test-functional-test-inputs.sh` with 182 passed and 2 failed,
  `test-changed-dependencies.sh` with 116 passed and 1 failed, `test-lint.sh` with exit 1 at the lint job.
- shellcheck with its default checks reports nothing on the shell of the two `run:` steps of `setup-mise`.
- No local run used the key prefix `testkit-modules-`, because a key exists only on GitHub.
- The dependency graph: the documentation of GitHub says that workflows "must be located in the `.github/workflows/`
  directory" for their `uses:` to count (Dependency graph supported package ecosystems). The SBOM of 2026-12-30 lists
  `jdx/mise-action`, `gradle/actions/setup-gradle`, `gradle/actions/dependency-submission` and
  `gradle/actions/wrapper-validation` as four entries, so the first two leave the graph and the other two stay.
- Renovate 45.44.5, `--platform=local --dry-run=extract`, found `gradle/actions` v6.5.0 and `jdx/mise-action` v5.6.2 with
  their digests in the two new files, through the manager and the datasource of the workflow pins. Its documentation names
  `action.yml` among the files that this manager reads. An extract looks up no newer version, so no update was proposed.
- The advisory with its change reports "No dependency version changed" for this very change. The old script reports
  `action:jdx/mise-action`.
- Not run: Qodana and the whole `build`. No Kotlin and no Gradle file changes, so the executor does not need them either.

## Capability checks at planning time

- security: enforcement is on (ASVS level 1, block on high), so the plan has a threat model.
- api-coverage: the detector ran on this plan and answered `detected: false`. No external API is integrated.
- ai-integration and schema-gate: the change builds no AI system and touches no database schema or ORM file.
- assumption-delta: skipped by the tool (`phase_unresolved`), because a quick task has no phase section.
</context>

<texts>

Each block between its fences is the exact text or the exact patch. Take the blocks out of this plan instead of typing
them, once, into the empty directory `/private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks`:

```bash
mkdir /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks
for b in setup-mise setup-gradle-ci jobs suite-inputs lint-test advisory records restore-key closing; do
  awk -v b="$b" '/^````$/{p=0} p; $0 ~ "^````[a-z]+ " b "$"{p=1}' \
    .planning/quick/261230-oqs-give-the-cache-setup-of-ci-one-owner-and/261230-oqs-PLAN.md \
    > "/private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/$b"
done
```

For a governed file, read the block and make the same edits with the Edit tool. `git apply --check -R` then proves that
nothing differs. Run each git command on its own. Remove the directory at the end.

### Task 1, new file .github/actions/setup-mise/action.yml (governed)

````yaml setup-mise
name: Set up mise
description: Install mise in the version that mise.toml asks for and the command-line tools that a job names.

inputs:
  install_args:
    description: The tools to install, separated by spaces. Without a value every tool of mise.toml is installed.
    required: false
    default: ""

runs:
  using: composite
  steps:
    # mise only provides the CLI tools (INFRA-09): a job that needs a JDK or Node.js sets it up with its own action. The
    # variable goes to GITHUB_ENV, because the mise shims that later steps of the job run read it too.
    - name: Leave the JDK and Node.js to their own setup actions
      shell: bash
      run: echo "MISE_DISABLE_TOOLS=java,node" >> "${GITHUB_ENV}"

    # Without a version mise-action installs the newest release, so the version comes from the one place that names it.
    - name: Read the mise version
      id: mise-version
      shell: bash
      run: |
        version="$(sed -nE 's/^min_version[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' mise.toml)"
        test -n "${version}"
        echo "version=${version}" >> "${GITHUB_OUTPUT}"

    - uses: jdx/mise-action@409a78585f16b1cb5a75497118d8054c35839b01 # v5.6.2
      with:
        version: ${{ steps.mise-version.outputs.version }}
        install_args: ${{ inputs.install_args }}
````

### Task 1, new file .github/actions/setup-gradle-ci/action.yml (governed)

````yaml setup-gradle-ci
name: Set up Gradle
description: Validate the Gradle wrapper and restore the Gradle home, which only a run of main may save.

# See docs/adr/0016-ci-dependency-downloads.md.
inputs:
  cache-encryption-key:
    description: The key that encrypts the configuration cache. An action cannot read a secret, so the job passes it.
    required: false
    default: ""
  cache-read-only:
    description: Set to true for a job that must not save the Gradle home on main either.
    required: false
    default: "false"

runs:
  using: composite
  steps:
    # The cache is written from main only, so a pull request can never poison what main restores.
    - uses: gradle/actions/setup-gradle@e8fca55a592a1b6a1217db26eec54c8faaf5aceb # v6.5.0
      with:
        cache-provider: basic
        cache-read-only: ${{ inputs.cache-read-only == 'true' || github.ref != 'refs/heads/main' }}
        cache-encryption-key: ${{ inputs.cache-encryption-key }}
````

### Task 1, the jobs of ci.yml (governed)

````diff jobs
diff --git a/.github/workflows/ci.yml b/.github/workflows/ci.yml
index 8fd5dc61..16c7f40a 100644
--- a/.github/workflows/ci.yml
+++ b/.github/workflows/ci.yml
@@ -9,19 +9,19 @@ name: CI
 # (scripts/ci/functional-test-inputs.sh, docs/adr/0033-execution-of-the-build-logic-testkit-suite.md).
 #
 # Dependency downloads of the Gradle jobs (docs/adr/0016-ci-dependency-downloads.md). Pull-request runs of the
-# jobs that main does not run yet start with an empty cache (the `cache-read-only` comment below explains why a pull
-# request never writes the cache) and download the whole classpath, which is when Maven Central rate-limits a runner.
+# jobs that main does not run yet start with an empty cache (.github/actions/setup-gradle-ci says why a pull request
+# never writes the cache) and download the whole classpath, which is when Maven Central rate-limits a runner.
 # Gradle does not move on to the next repository after an HTTP 429 or 5xx, so two mechanisms cover it. First, the local
 # composite action .github/actions/maven-central-mirror, called after setup-gradle in each of these jobs, installs
 # scripts/ci/maven-central-mirror.init.gradle.kts into the runner's Gradle user home, which puts Google's Maven Central
 # mirror first in every build's plugin and dependency repositories with the declared ones behind it; local builds never
-# see it, and Renovate reaches the same mirror through a package rule of `renovate.json5`. The action is referenced as
-# `./.github/actions/...`, with a zizmor ignore for its self-repository audit, because actionlint does not parse the
-# `$/...` form that audit asks for yet. Second, every Gradle step runs through scripts/ci/retry-on-rate-limit.sh, which
-# runs the step once more after a delay, and only then, when Gradle reports HTTP 429; any other failure fails at once.
-# The cache is written from main only. The `qodana` job is the exception to both: it runs Gradle inside its own
-# container through scripts/qodana.sh, a retry would repeat an analysis of up to 60 minutes, and its cache is restored
-# from main, where the job already runs.
+# see it, and Renovate reaches the same mirror through a package rule of `renovate.json5`. The local actions are
+# referenced as `./.github/actions/...`, with a zizmor ignore for its self-repository audit, because actionlint does not
+# parse the `$/...` form that audit asks for yet. Second, every Gradle step runs through
+# scripts/ci/retry-on-rate-limit.sh, which runs the step once more after a delay, and only then, when Gradle reports
+# HTTP 429; any other failure fails at once.
+# The `qodana` job is the exception to both: it runs Gradle inside its own container through scripts/qodana.sh, a retry
+# would repeat an analysis of up to 60 minutes, and its cache is restored from main, where the job already runs.
 on:
   push:
     branches: [main]
@@ -41,10 +41,6 @@ jobs:
     timeout-minutes: 30
     permissions:
       contents: read
-    env:
-      # The JDK comes from .java-version and Node.js from .nvmrc through setup-java and setup-node;
-      # mise only provides the CLI tools (INFRA-09).
-      MISE_DISABLE_TOOLS: java,node
     steps:
       - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
         with:
@@ -59,25 +55,14 @@ jobs:
         with:
           node-version-file: .nvmrc
 
-      - name: Read the mise version
-        id: mise-version
-        run: |
-          version="$(sed -nE 's/^min_version[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' mise.toml)"
-          test -n "${version}"
-          echo "version=${version}" >> "${GITHUB_OUTPUT}"
-
       # Spotless runs shfmt and taplo from PATH, so `./gradlew build` format-checks shell and TOML
       # files here exactly as it does locally. mise.lock pins both binaries with checksums.
-      - uses: jdx/mise-action@409a78585f16b1cb5a75497118d8054c35839b01 # v5.6.2
+      - uses: ./.github/actions/setup-mise # zizmor: ignore[self-repository]
         with:
-          version: ${{ steps.mise-version.outputs.version }}
           install_args: aqua:mvdan/sh aqua:tamasfe/taplo
 
-      # The cache is written from main only, so a pull request can never poison what main restores.
-      - uses: gradle/actions/setup-gradle@e8fca55a592a1b6a1217db26eec54c8faaf5aceb # v6.5.0
+      - uses: ./.github/actions/setup-gradle-ci # zizmor: ignore[self-repository]
         with:
-          cache-provider: basic
-          cache-read-only: ${{ github.ref != 'refs/heads/main' }}
           cache-encryption-key: ${{ secrets.GRADLE_ENCRYPTION_KEY }}
 
       # See docs/adr/0016-ci-dependency-downloads.md.
@@ -142,11 +127,8 @@ jobs:
           distribution: temurin
           java-version-file: .java-version
 
-      # The cache is written from main only, so a pull request can never poison what main restores.
-      - uses: gradle/actions/setup-gradle@e8fca55a592a1b6a1217db26eec54c8faaf5aceb # v6.5.0
+      - uses: ./.github/actions/setup-gradle-ci # zizmor: ignore[self-repository]
         with:
-          cache-provider: basic
-          cache-read-only: ${{ github.ref != 'refs/heads/main' }}
           cache-encryption-key: ${{ secrets.GRADLE_ENCRYPTION_KEY }}
 
       # See docs/adr/0016-ci-dependency-downloads.md.
@@ -209,10 +191,6 @@ jobs:
     timeout-minutes: 30
     permissions:
       contents: read
-    env:
-      # The JDK comes from .java-version and Node.js from .nvmrc through setup-java and setup-node;
-      # mise only provides the CLI tools (INFRA-09).
-      MISE_DISABLE_TOOLS: java,node
     steps:
       # Depth 2 brings both parents of a pull request's merge commit, which the next step compares.
       - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
@@ -236,27 +214,15 @@ jobs:
         with:
           node-version-file: .nvmrc
 
-      - name: Read the mise version
-        if: steps.suite-inputs.outputs.skip != 'true'
-        id: mise-version
-        run: |
-          version="$(sed -nE 's/^min_version[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' mise.toml)"
-          test -n "${version}"
-          echo "version=${version}" >> "${GITHUB_OUTPUT}"
-
       # The fixtures run Spotless with Prettier, taplo and shfmt and resolve node, taplo and shfmt from PATH.
       - if: steps.suite-inputs.outputs.skip != 'true'
-        uses: jdx/mise-action@409a78585f16b1cb5a75497118d8054c35839b01 # v5.6.2
+        uses: ./.github/actions/setup-mise # zizmor: ignore[self-repository]
         with:
-          version: ${{ steps.mise-version.outputs.version }}
           install_args: aqua:mvdan/sh aqua:tamasfe/taplo
 
-      # The cache is written from main only, so a pull request can never poison what main restores.
       - if: steps.suite-inputs.outputs.skip != 'true'
-        uses: gradle/actions/setup-gradle@e8fca55a592a1b6a1217db26eec54c8faaf5aceb # v6.5.0
+        uses: ./.github/actions/setup-gradle-ci # zizmor: ignore[self-repository]
         with:
-          cache-provider: basic
-          cache-read-only: ${{ github.ref != 'refs/heads/main' }}
           cache-encryption-key: ${{ secrets.GRADLE_ENCRYPTION_KEY }}
 
       # See docs/adr/0016-ci-dependency-downloads.md.
@@ -392,11 +358,8 @@ jobs:
           distribution: temurin
           java-version-file: .java-version
 
-      # The cache is written from main only, so a pull request can never poison what main restores.
-      - uses: gradle/actions/setup-gradle@e8fca55a592a1b6a1217db26eec54c8faaf5aceb # v6.5.0
+      - uses: ./.github/actions/setup-gradle-ci # zizmor: ignore[self-repository]
         with:
-          cache-provider: basic
-          cache-read-only: ${{ github.ref != 'refs/heads/main' }}
           cache-encryption-key: ${{ secrets.GRADLE_ENCRYPTION_KEY }}
 
       # See docs/adr/0016-ci-dependency-downloads.md.
@@ -430,26 +393,16 @@ jobs:
     timeout-minutes: 15
     permissions:
       contents: read
-    env:
-      # Node.js comes from .nvmrc through setup-node (the npm:renovate tool needs it); mise only
-      # provides the CLI tools.
-      MISE_DISABLE_TOOLS: java,node
     steps:
       - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
         with:
           persist-credentials: false
 
+      # The npm:renovate tool needs Node.js.
       - uses: actions/setup-node@8fccf151e3ba8038c300f83b40c8fd1e94f9c5ce # v7.2.0
         with:
           node-version-file: .nvmrc
 
-      - name: Read the mise version
-        id: mise-version
-        run: |
-          version="$(sed -nE 's/^min_version[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' mise.toml)"
-          test -n "${version}"
-          echo "version=${version}" >> "${GITHUB_OUTPUT}"
-
       # MISE_TOOLS in scripts/lint.sh is the one list of the tools of this job. `--print-tools` runs before mise because it
       # needs nothing but bash. An empty list fails the step, because mise-action would install every tool of mise.toml
       # when `install_args` is empty.
@@ -460,9 +413,8 @@ jobs:
           test -n "${tools}"
           echo "tools=${tools}" >> "${GITHUB_OUTPUT}"
 
-      - uses: jdx/mise-action@409a78585f16b1cb5a75497118d8054c35839b01 # v5.6.2
+      - uses: ./.github/actions/setup-mise # zizmor: ignore[self-repository]
         with:
-          version: ${{ steps.mise-version.outputs.version }}
           install_args: ${{ steps.lint-tools.outputs.tools }}
 
       # The claude-md check regenerates .claude/CLAUDE.md with the pinned GSD release, and the GSD installation is not
@@ -507,10 +459,6 @@ jobs:
     timeout-minutes: 15
     permissions:
       contents: read
-    env:
-      # The JDK comes from .java-version and Node.js from .nvmrc through setup-java and setup-node;
-      # mise provides every other pinned tool (INFRA-09).
-      MISE_DISABLE_TOOLS: java,node
     steps:
       - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
         with:
@@ -525,23 +473,11 @@ jobs:
         with:
           node-version-file: .nvmrc
 
-      - name: Read the mise version
-        id: mise-version
-        run: |
-          version="$(sed -nE 's/^min_version[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' mise.toml)"
-          test -n "${version}"
-          echo "version=${version}" >> "${GITHUB_OUTPUT}"
-
       # No install_args: every tool of mise.toml is installed, so the tools check of doctor has all of them to verify.
-      - uses: jdx/mise-action@409a78585f16b1cb5a75497118d8054c35839b01 # v5.6.2
-        with:
-          version: ${{ steps.mise-version.outputs.version }}
+      - uses: ./.github/actions/setup-mise # zizmor: ignore[self-repository]
 
-      # The cache is written from main only, so a pull request can never poison what main restores.
-      - uses: gradle/actions/setup-gradle@e8fca55a592a1b6a1217db26eec54c8faaf5aceb # v6.5.0
+      - uses: ./.github/actions/setup-gradle-ci # zizmor: ignore[self-repository]
         with:
-          cache-provider: basic
-          cache-read-only: ${{ github.ref != 'refs/heads/main' }}
           cache-encryption-key: ${{ secrets.GRADLE_ENCRYPTION_KEY }}
 
       # See docs/adr/0016-ci-dependency-downloads.md.
@@ -576,9 +512,8 @@ jobs:
           distribution: temurin
           java-version-file: .java-version
 
-      - uses: gradle/actions/setup-gradle@e8fca55a592a1b6a1217db26eec54c8faaf5aceb # v6.5.0
+      - uses: ./.github/actions/setup-gradle-ci # zizmor: ignore[self-repository]
         with:
-          cache-provider: basic
           cache-read-only: true
 
       # See docs/adr/0016-ci-dependency-downloads.md.
@@ -596,24 +531,14 @@ jobs:
     timeout-minutes: 10
     permissions:
       contents: read
-    env:
-      MISE_DISABLE_TOOLS: java,node
     steps:
       - uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1
         with:
           fetch-depth: 0
           persist-credentials: false
 
-      - name: Read the mise version
-        id: mise-version
-        run: |
-          version="$(sed -nE 's/^min_version[[:space:]]*=[[:space:]]*"([^"]+)".*/\1/p' mise.toml)"
-          test -n "${version}"
-          echo "version=${version}" >> "${GITHUB_OUTPUT}"
-
-      - uses: jdx/mise-action@409a78585f16b1cb5a75497118d8054c35839b01 # v5.6.2
+      - uses: ./.github/actions/setup-mise # zizmor: ignore[self-repository]
         with:
-          version: ${{ steps.mise-version.outputs.version }}
           install_args: gitleaks
 
       # The full history is scanned on every run; a leak already in history is reported, not purged.
````

### Task 1, the inputs of the TestKit suite and their test (governed)

````diff suite-inputs
diff --git a/scripts/ci/functional-test-inputs.sh b/scripts/ci/functional-test-inputs.sh
index 8501e00d..7783cef5 100755
--- a/scripts/ci/functional-test-inputs.sh
+++ b/scripts/ci/functional-test-inputs.sh
@@ -25,8 +25,8 @@
 #   2. The repository files the functional-test tasks of build-logic/build.gradle.kts declare as inputs, which are the
 #      files the fixtures copy (GradleFixture.copyFromRepo) or read. scripts/ci is a directory input because the mirror
 #      init script lives there and the job runs the other scripts of that directory.
-#   3. The environment of the job itself: the workflow, the local maven-central-mirror action, and the mise locations
-#      that governance/governed-paths.txt names, which decide the shfmt and taplo the job installs. Node.js and the JDK
+#   3. The environment of the job itself: the workflow, the local actions, and the mise locations that
+#      governance/governed-paths.txt names, which decide the shfmt and taplo the job installs. Node.js and the JDK
 #      come from .nvmrc and .java-version (groups 2 and 1). Of mise.toml and mise.lock the job reads only `min_version`,
 #      `[settings]`, `[env]` and the entries of the two tools it installs, so a change of either file counts only when it
 #      changes more than the `[tools]` entries of other tools (below). .mise/locks holds the sidecar lock files of npm
@@ -96,12 +96,12 @@ INPUTS=(
   scripts/ci
   scripts/governance/governed-paths.sh
 
-  # 3. The environment of the job: the workflow, its local action and, added below, the mise locations.
+  # 3. The environment of the job: the workflow, its local actions and, added below, the mise locations.
   .github/workflows/ci.yml
-  .github/actions/maven-central-mirror
+  .github/actions
 )
 
-# The tools the job installs: equal to the `install_args` of the mise-action step of the functional-test job in
+# The tools the job installs: equal to the `install_args` of the setup-mise step of the functional-test job in
 # .github/workflows/ci.yml (scripts/ci/test-functional-test-inputs.sh guards that), and the only `[tools]` entries of
 # mise.toml and mise.lock that count.
 readonly JOB_TOOLS=(aqua:mvdan/sh aqua:tamasfe/taplo)
diff --git a/scripts/ci/test-functional-test-inputs.sh b/scripts/ci/test-functional-test-inputs.sh
index bc40666e..0244b968 100755
--- a/scripts/ci/test-functional-test-inputs.sh
+++ b/scripts/ci/test-functional-test-inputs.sh
@@ -260,6 +260,8 @@ SPEC_PATHS=(
   scripts/governance/governed-paths.sh
   .github/workflows/ci.yml
   .github/actions/maven-central-mirror/action.yml
+  .github/actions/setup-gradle-ci/action.yml
+  .github/actions/setup-mise/action.yml
   mise.toml
   mise.lock
   .mise.toml
@@ -594,7 +596,7 @@ expect "mise, npm:renovate bump with a build-logic change: counts only that path
 not_listed() { ! has_line "$1"; }
 expect "mise, npm:renovate bump with a build-logic change: does not name mise.toml" not_listed '  mise.toml'
 
-# Drift guard: the script's job-tool list equals the mise-action `install_args` of the functional-test job.
+# Drift guard: the script's job-tool list equals the setup-mise `install_args` of the functional-test job.
 script_tools=$(sed -n 's/^readonly JOB_TOOLS=(\(.*\))$/\1/p' "$SCRIPT")
 workflow_tools=$(
   sed -n '/^  functional-test:/,/^  [a-z][a-z-]*:$/p' "$REPO_ROOT/.github/workflows/ci.yml" |
````

### Task 1, the test of the lint launcher

````diff lint-test
diff --git a/scripts/test-lint.sh b/scripts/test-lint.sh
index 6cb0e628..c209e5fc 100755
--- a/scripts/test-lint.sh
+++ b/scripts/test-lint.sh
@@ -32,8 +32,8 @@ workflow_step() {
     found { print }'
 }
 
-# install_args: the `install_args` value of the lint job's mise-action, on one line, whether the workflow writes it on
-# one line or folds it.
+# install_args: the `install_args` value of the lint job's setup-mise step, on one line, whether the workflow writes it
+# on one line or folds it.
 install_args() {
   lint_job | awk '
     /install_args: >-/ { match($0, /^ */); base = RLENGTH; collecting = 1; next }
@@ -63,7 +63,7 @@ print_tools=$OUT
 # The Lint job installs what --print-tools prints: a step reads the list into its output, and the mise action takes it.
 tools_step=$(workflow_step 'Read the lint tools')
 tools_line=$(lint_job | grep -n -- '- name: Read the lint tools' | cut -d: -f1)
-action_line=$(lint_job | grep -n -- 'uses: jdx/mise-action' | cut -d: -f1)
+action_line=$(lint_job | grep -nF -- 'uses: ./.github/actions/setup-mise' | cut -d: -f1)
 assert_eq "the Lint job has an install_args value" "$([[ -n $(install_args) ]] && echo yes)" "yes"
 assert_eq "the lint tools step comes before the mise action" \
   "$([[ -n $tools_line && $tools_line -lt $action_line ]] && echo yes)" "yes"
@@ -112,7 +112,7 @@ assert_eq "the Lint job has no token in its job-level env" \
 FETCH_NAME='Fetch the pinned GSD for the claude-md check'
 fetch_step=$(workflow_step "$FETCH_NAME")
 fetch_line=$(lint_job | grep -n -- "- name: $FETCH_NAME" | cut -d: -f1)
-mise_line=$(lint_job | grep -n -- 'uses: jdx/mise-action' | cut -d: -f1)
+mise_line=$(lint_job | grep -nF -- 'uses: ./.github/actions/setup-mise' | cut -d: -f1)
 other_line=$(lint_job | grep -n -- '- name: Run the other lint checks' | cut -d: -f1)
 assert_eq "the Lint job has the GSD fetch step" "$([[ -n $fetch_step ]] && echo yes)" "yes"
 assert_eq "the GSD fetch step comes after the mise action and before the lint checks" \
````

### Task 2, the advisory and its test

````diff advisory
diff --git a/scripts/upstream/changed-dependencies.sh b/scripts/upstream/changed-dependencies.sh
index 2f8963f9..0c88544a 100755
--- a/scripts/upstream/changed-dependencies.sh
+++ b/scripts/upstream/changed-dependencies.sh
@@ -14,7 +14,8 @@
 #   gradle            gradle/wrapper/gradle-wrapper.properties differs
 #   java              .java-version differs
 #   node              .nvmrc differs
-#   action:<o>/<r>    the set of `uses: <o>/<r>@<ref>` lines under .github/workflows/ differs for <o>/<r>
+#   action:<o>/<r>    the set of `uses: <o>/<r>@<ref>` lines under .github/workflows/ and .github/actions/ differs for
+#                     <o>/<r>
 #
 # The records come from the Gradle task `exportUpstreamRecords`, which checks the records of the working
 # tree and exports those that are not settled. It runs only when a key changed and needs a Java runtime.
@@ -193,10 +194,10 @@ single_value_changed() {
     sed -e 's|^gradle/.*|gradle|' -e 's|^\.java-version$|java|' -e 's|^\.nvmrc$|node|'
 }
 
-# workflow_uses <rev>: every remote `uses:` reference of the workflows at the revision.
+# workflow_uses <rev>: every remote `uses:` reference of the workflows and the local actions at the revision.
 workflow_uses() {
   local path
-  git ls-tree -r --name-only "$1" -- .github/workflows | while IFS= read -r path; do
+  git ls-tree -r --name-only "$1" -- .github/workflows .github/actions | while IFS= read -r path; do
     case "$path" in
     *.yml | *.yaml) git show "$1:$path" | awk "${AWK_USES}" ;;
     *) ;;
diff --git a/scripts/upstream/test-changed-dependencies.sh b/scripts/upstream/test-changed-dependencies.sh
index c5bd730c..7393262f 100755
--- a/scripts/upstream/test-changed-dependencies.sh
+++ b/scripts/upstream/test-changed-dependencies.sh
@@ -106,7 +106,7 @@ replace_in() {
 
 build_baseline() {
   local dir=$BASELINE
-  mkdir -p "$dir/gradle/wrapper" "$dir/.github/workflows"
+  mkdir -p "$dir/gradle/wrapper" "$dir/.github/workflows" "$dir/.github/actions/local"
   git_in "$dir" init -q -b main
   git_in "$dir" config user.name test
   git_in "$dir" config user.email test@example.com
@@ -156,6 +156,14 @@ jobs:
       - run: echo "uses: example/not-an-action@$SHA_A"
 YAML
 
+  cat >"$dir/.github/actions/local/action.yml" <<YAML
+name: Local
+runs:
+  using: composite
+  steps:
+    - uses: jdx/mise-action@$SHA_A # v5.6.1
+YAML
+
   # The fake wrapper serves records.json as the export, and fails when that file is missing.
   cat >"$dir/gradlew" <<'FAKE'
 #!/usr/bin/env bash
@@ -317,6 +325,12 @@ run_advisory "$BASE_SHA"
 expect "an action without a record matches nothing" contains "$SUMMARY" "No upstream records affected."
 expect "the sub-path action is keyed by owner and repository" contains "$SUMMARY" "Changed keys: ${BT}action:gradle/actions${BT}"
 
+new_case
+replace_in "$CASE_DIR/.github/actions/local/action.yml" "jdx/mise-action@$SHA_A" "jdx/mise-action@$SHA_B"
+commit_all "$CASE_DIR" "bump the action of a local action"
+run_advisory "$BASE_SHA"
+expect "an action of a local action is reported" contains "$SUMMARY" "Changed keys: ${BT}action:jdx/mise-action${BT}"
+
 new_case
 replace_in "$CASE_DIR/.github/workflows/ci.yml" "example/not-an-action@$SHA_A" "example/not-an-action@$SHA_B"
 replace_in "$CASE_DIR/.github/workflows/ci.yml" "./.github/actions/local" "./.github/actions/other"
````

### Task 2, the records, the skill and the map

````diff records
diff --git a/.claude/skills/update-dependencies/SKILL.md b/.claude/skills/update-dependencies/SKILL.md
index db459040..2f7b3fcf 100644
--- a/.claude/skills/update-dependencies/SKILL.md
+++ b/.claude/skills/update-dependencies/SKILL.md
@@ -72,7 +72,7 @@ Recognise it by the nvm manager of Renovate changing `.nvmrc`, with the label `d
 
 Why: mise reads Node.js from `.nvmrc` and installs only what `mise.lock` pins (`locked = true`), so a local
 `mise install` refuses the new version until the lock follows. The required checks do not notice, because CI takes
-Node.js from `setup-node` and switches mise's Node.js off (`MISE_DISABLE_TOOLS: java,node` in `.github/workflows/ci.yml`).
+Node.js from `setup-node` and switches mise's Node.js off (`MISE_DISABLE_TOOLS` in `.github/actions/setup-mise`).
 
 1. On the branch, run `mise lock node --platform linux-x64,linux-arm64,macos-arm64,macos-x64`.
 2. Check that the diff of `mise.lock` changes only the `node` entry and that its version lies in the major of `.nvmrc`.
diff --git a/.planning/codebase/CONCERNS.md b/.planning/codebase/CONCERNS.md
index 70f1fc2f..d75515b1 100644
--- a/.planning/codebase/CONCERNS.md
+++ b/.planning/codebase/CONCERNS.md
@@ -38,7 +38,7 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
   - `SubscribeRaceIntegrationTest`
   - `AxonServerSerializationIntegrationTest`
 
-  The CI job `upstream-records` (`.github/workflows/ci.yml:565`) flags workarounds that a dependency bump may have made removable.
+  The CI job `upstream-records` (`.github/workflows/ci.yml`) flags workarounds that a dependency bump may have made removable.
 
 **Axon's retry chain still hangs on a retry whose dispatch throws (UP-0026):**
 - Issue: `AsyncRetryScheduler` never completes the result when the dispatcher *throws* instead of returning a failed stream. UP-0026 records it and the release that brings its fix #5380. The project's decorator treats a thrown failure like a returned one through `FutureUtils.runFailing` (`ConflictRetry.kt`). Axon's chain does not.
@@ -87,7 +87,7 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
 
 **Unexplained TestKit hang on CI:**
 - Symptoms: CI run 282 (PR #60) spent more than 29 minutes in `:build-logic:functionalTest`, logged no failure, and was cancelled by `timeout-minutes: 30`. The cause is unknown (`.planning/debug/testkit-warm-cache-no-gain.md`, side finding b).
-- Files: `.github/workflows/ci.yml:206-360` (`functional-test` job; the lane step has `timeout-minutes: 22` at line 291)
+- Files: `.github/workflows/ci.yml` (`functional-test` job; the lane step has `timeout-minutes: 22`)
 - Evidence: Checked on 2026-12-22 in quick task 261222-nt3 as a common cause of the stale verdicts of the two classes below: not their cause, because this hang never ends on the Linux runner, while those builds ended with a wrong verdict on macOS. None of the nine runs of the four lanes hung.
 - Workaround: On failure or cancellation, the job uploads the lanes' binary in-progress results, the daemon logs and process dumps. Use them to diagnose the next occurrence.
 
@@ -190,7 +190,7 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
 - Safe modification: Add every new command to `STATE_CHANGING_COMMANDS` and keep its result shape. `StateChangingCommandsTest` fails when a contracts command is missing from the list. `CommandContractArchitectureTest` fails when a `*Result` type is not a sealed interface of one `data object` and one `data class Rejected` that implements `Rejection`, but it does not count the parameters of `Rejected`, so keep the code as the only one yourself.
 
 **CI guards gates by task name:**
-- Files: `.github/workflows/ci.yml:90-105`, `build-logic/src/main/kotlin/courses.detekt.gradle.kts:79-85,171`, `build-logic/src/main/kotlin/courses.test-suites.gradle.kts:139-171`, `build-logic/src/main/kotlin/courses.licences.gradle.kts:25-34`
+- Files: `.github/workflows/ci.yml` (step `Build`), `build-logic/src/main/kotlin/courses.detekt.gradle.kts:79-85,171`, `build-logic/src/main/kotlin/courses.test-suites.gradle.kts:139-171`, `build-logic/src/main/kotlin/courses.licences.gradle.kts:25-34`
 - Why fragile: CI names `checkDependencyLicences checkStaleSuppressions checkTestFixtures` on the command line, so that a lost gate fails with task-not-found. When no project has a task by the exact name, Gradle falls back to camel-case abbreviation matching. `checkStaleSuppressions` is a prefix of the per-source-set tasks `checkStaleSuppressions$suffix`. If the aggregate task disappeared, the name would be ambiguous, not missing. If exactly one per-source-set task remained, Gradle would silently run it alone. The guard also catches only a gate that is gone from every module. A gate removed from a single module goes unnoticed.
 - Safe modification: Add a root task that fails when any Kotlin module lacks one of the three gates. Alternatively, rename the per-source-set tasks so that their names do not extend the aggregate's name. Then correct the `ci.yml` comment, which promises task-not-found.
 - Test coverage: No test asserts that every Kotlin module registers the three gates.
@@ -286,7 +286,7 @@ Items already tracked elsewhere appear here only as cross-references. The tracke
 
 **Gates present in every module:**
 - What's not tested: That every Kotlin module registers `checkTestFixtures`, `checkStaleSuppressions` and `checkDependencyLicences`.
-- Files: `build-logic/src/main/kotlin/courses.detekt.gradle.kts`, `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`, `build-logic/src/main/kotlin/courses.licences.gradle.kts`, `.github/workflows/ci.yml:90-105`
+- Files: `build-logic/src/main/kotlin/courses.detekt.gradle.kts`, `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`, `build-logic/src/main/kotlin/courses.licences.gradle.kts`, `.github/workflows/ci.yml` (step `Build`)
 - Risk: A module that stops applying the conventions silently loses all three gates, and one that applies `courses.kotlin-jvm` without `courses.test-suites` silently lacks `checkTestFixtures`.
 - Priority: Medium
 
diff --git a/.planning/codebase/STRUCTURE.md b/.planning/codebase/STRUCTURE.md
index c05ffef8..5266a1ee 100644
--- a/.planning/codebase/STRUCTURE.md
+++ b/.planning/codebase/STRUCTURE.md
@@ -39,7 +39,7 @@ axon5-dcb-courses/
 ├── governance/                      # governed-paths.txt, gsd-config-policy.json, dependency-licences.json, gsd-version
 ├── scripts/                         # doctor.sh, qodana.sh, format-staged.sh, github-settings.sh,
 │                                    # ci/, governance/, adr/, upstream/ (each script has a test-*.sh sibling)
-├── .github/                         # workflows, rulesets, composite action, labels, settings, PR template
+├── .github/                         # workflows, rulesets, composite actions, labels, settings, PR template
 ├── .qodana/                         # Qodana profile, entry points, Axon plugin properties
 ├── .planning/                       # GSD planning artifacts (phases, quick, research, spikes, codebase)
 ├── .claude/                         # tracked: settings.json, CLAUDE.md, skills (ADR-0014, ADR-0043)
diff --git a/docs/adr/0016-ci-dependency-downloads.md b/docs/adr/0016-ci-dependency-downloads.md
index 65af7cf4..6a93afd2 100644
--- a/docs/adr/0016-ci-dependency-downloads.md
+++ b/docs/adr/0016-ci-dependency-downloads.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-26"
+date: "2026-12-30"
 decision-makers: ["repository author (gap G-02-1 decision, 2026-11-25; amendment decisions, 2026-12-17 and 2026-12-24)"]
 ---
 
@@ -61,7 +61,8 @@ what local builds read or weakening the cache policy (amendment of 2026-12-24).
   script's contribution to the configuration-cache fingerprint is the same everywhere, on `main` and on pull requests.
 - `scripts/ci/retry-on-rate-limit.sh` (plan 02-24) stays as the second line: it reruns a Gradle step once, after a delay,
   when Gradle reports HTTP 429 from whichever host answered.
-- `cache-provider: basic` and `cache-read-only` on pull requests stay as they are.
+- `cache-provider: basic` and `cache-read-only` on pull requests stay as they are. Both stand once, in the local
+  composite action `.github/actions/setup-gradle-ci`, through which every Gradle job of `ci.yml` calls `setup-gradle`.
 
 Amendment of 2026-12-17 (author decision, recorded by quick task 261217-hbb; debug session
 testkit-429-after-dep-update): the TestKit fixture builds of the `functional-test` job resolve through the mirror too,
@@ -256,8 +257,8 @@ rebased.
   `governance-approved` label (ADR-0003, ADR-0015).
 - The amendment of 2026-12-17 (author decision, recorded by quick task 261217-hbb) brought the mirror and the one retry
   to the TestKit fixture builds. The evidence is run 49977514630 (attempt 1 failed 28 tests, the rerun passed) and the
-  debug session `.planning/debug/testkit-429-after-dep-update.md`. The growth of the TestKit cache is a separate todo
-  and not part of it.
+  debug session `.planning/debug/testkit-429-after-dep-update.md`. The growth of the TestKit cache is not part of it
+  ([ADR-0033](0033-execution-of-the-build-logic-testkit-suite.md), amendment of 2026-12-30).
 - The amendment of 2026-12-24 (author decision, recorded by quick task 261224-uh3) extended the mirror to Renovate's
   lookups. The evidence is the Mend job log of 2026-12-24 (read by the author), pull request 276, the dry runs of that
   quick task, the todo `2026-12-24-point-the-renovate-maven-lookups-at-a-maven-central-mirror` and these Renovate source
@@ -268,3 +269,6 @@ rebased.
 - Update of 2026-12-26 (quick task 261226-q85): the advisory job of ADR-0031 runs Gradle too, so it uses the mirror and
   the one retry like the five Gradle jobs above. It never writes the cache, because what one task resolves must not be
   the entry that the build jobs restore.
+- Updated on 2026-12-30 (quick task 261230-oqs): no decision changed. The jobs repeated the `setup-gradle` step with its
+  cache settings; the step now stands once in `.github/actions/setup-gradle-ci`. An action cannot read a secret, so each
+  job still passes the cache encryption key, and the advisory job passes none and asks for a read-only cache.
diff --git a/docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md b/docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md
index 15d8bfb9..29d5d1ad 100644
--- a/docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md
+++ b/docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-26"
+date: "2026-12-30"
 decision-makers:
   [
     "repository author (decision D-32 and the section on the dependency-update advisory of ADR-0013, moved by quick task 261216-ano, 2026-12-16)",
@@ -41,9 +41,9 @@ The check reads the records of [ADR-0013](0013-upstream-records-and-workaround-m
 `scripts/upstream/changed-dependencies.sh`, run by the `Upstream records advisory` job of `ci.yml`, compares the pinned
 versions between the base and the head revision: the keys of the catalog and of the `[tools]` table of `mise.toml`, the
 mise version (`min_version` of `mise.toml`, reported as the key `mise`), the Gradle wrapper, `.java-version`,
-`.nvmrc` and the `uses:` lines of the workflows. For each record that is not settled (ADR-0013) and whose `product`
-equals a changed key, it prints the removal criteria in the job summary and as a warning annotation. It has read-only
-permissions, never fails on a match and posts no comment.
+`.nvmrc` and the `uses:` lines of the workflows and of the local actions they call. For each record that is not settled
+(ADR-0013) and whose `product` equals a changed key, it prints the removal criteria in the job summary and as a warning
+annotation. It has read-only permissions, never fails on a match and posts no comment.
 
 When a key changed, it reads the records from the export of the Gradle task `exportUpstreamRecords` (ADR-0013), so a
 record added in the same change is judged as merged. A record that fails the check, an export without a value that the
@@ -97,4 +97,6 @@ request that bumps mise changed no key, so a record about mise itself, such as U
 - Update of 2026-12-26 (quick task 261226-q85): the script read the front matter of the records by rules of its own. It
   now reads the export of the check that owns those rules (ADR-0029), always compares with `HEAD`, and fails when a read
   fails. Which statuses settle a record now stands in ADR-0013 alone. What it reports did not change.
+- Updated on 2026-12-30 (quick task 261230-oqs): no decision changed. The pins of `setup-gradle` and `mise-action` moved
+  from the workflows into local actions, so the script reads the `uses:` lines below `.github/actions/` too.
 - Revisit the advisory when records matching a product without a pinned key become common (then a key for it is needed).
diff --git a/docs/adr/0040-workflow-hardening-rules.md b/docs/adr/0040-workflow-hardening-rules.md
index 506998a3..a99335a0 100644
--- a/docs/adr/0040-workflow-hardening-rules.md
+++ b/docs/adr/0040-workflow-hardening-rules.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-26"
+date: "2026-12-30"
 decision-makers:
   [
     "repository author (interim retrospective of phases 1-3 of 2026-12-14, recorded by quick task 261215-i6k, moved by quick task 261216-k8z)",
@@ -51,8 +51,8 @@ Six rules apply to every workflow:
   job runs the default persona, so the pedantic run,
   `mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions`, is a review duty of
   every workflow change. Findings that only the auditor persona reports are accepted, today `secrets-outside-env` for
-  the optional cache encryption key that a job passes to `setup-gradle` through `with:` and for the token of the
-  settings drift check.
+  the optional cache encryption key that a job passes to the local action `setup-gradle-ci` through `with:` and for the
+  token of the settings drift check.
 - **Permissions and runs.** Each permission other than `contents: read` carries a one-line comment that says why, and
   each workflow sets a `concurrency` group.
 - **Reporting jobs.** A read-only reporting job that runs pull-request code, such as the advisory job of the upstream
@@ -144,3 +144,7 @@ No check runs the pedantic or the auditor persona.
   The last two results need the online run with a token, which the `lint` job has.
 - The update of 2026-12-26 (quick task 261226-q85) says how the advisory job keeps the rule on secrets now that it runs
   Gradle (ADR-0031); the rule did not change.
+- Updated on 2026-12-30 (quick task 261230-oqs): no decision changed. `setup-gradle` moved into the local action
+  `setup-gradle-ci`. An action cannot read a secret, so each job that uses the key still names it, and `ci.yml` still
+  shows which jobs hold it. Measured on that day with zizmor 1.33.1: no finding in the pedantic persona, and the same
+  six findings in the auditor persona.
diff --git a/docs/adr/0057-required-dependency-review-of-pull-requests.md b/docs/adr/0057-required-dependency-review-of-pull-requests.md
index bd2b565e..8116d52c 100644
--- a/docs/adr/0057-required-dependency-review-of-pull-requests.md
+++ b/docs/adr/0057-required-dependency-review-of-pull-requests.md
@@ -80,6 +80,13 @@ version that an advisory covers, and a pull request from a fork gets no write to
     or `workflow_run`. The wait would never end for it, so the job skips the wait and the action reviews what GitHub
     reads from the tree, the pins of the workflows. The Gradle dependencies of a fork pull request are covered by the
     alert after the merge.
+  - The pins of a local action: GitHub reads action pins from `.github/workflows` only
+    ([documentation](https://docs.github.com/en/code-security/reference/supply-chain-security/dependency-graph-supported-package-ecosystems)),
+    so the pins in `.github/actions`, `jdx/mise-action` and `gradle/actions/setup-gradle`, are neither in the graph nor
+    in the comparison that the review reads. That is accepted. It costs no alert, because Dependabot raises alerts only
+    for actions that a workflow names by semantic version, and ADR-0040 pins every action by commit SHA. Whether the
+    review would report an advisory on such a pin is not measured. Renovate updates the pins of local actions like those
+    of the workflows.
   - What stays off: `license-check`, because [ADR-0012](0012-dependency-licence-policy.md) owns the licence policy
     through `checkDependencyLicences`, and a second check would read other data; and `show-openssf-scorecard`, because
     it looks up a third-party service on every run and raises warnings that no rule acts on.
@@ -151,6 +158,10 @@ version that an advisory covers, and a pull request from a fork gets no write to
 - Revisit when the review action fails on snapshot warnings by itself (then the wait script goes), when GitHub lets a
   pull request from a fork submit without a privileged workflow, when pull requests from forks arrive regularly, or when
   the compare endpoint changes how it reports a missing snapshot.
+- Updated on 2026-12-30 (quick task 261230-oqs): the two pins moved into the local actions `setup-mise` and
+  `setup-gradle-ci`, and the bullet on the pins of a local action says what that costs. On that day the SBOM of the
+  repository still listed both, each with its full path. Renovate 45.44.5 found both in the `action.yml` files with
+  `--platform=local --dry-run=extract`.
 - Updates from the time when this text stood in ADR-0045:
   - Updated on 2026-12-23 (quick task 261222-x36): no decision changed. The step of `scripts/lint.sh` that runs the
     shell tests is named `shell-tests-and-isolation`, for both of its jobs.
diff --git a/docs/tooling.md b/docs/tooling.md
index aa0f424a..a1b93935 100644
--- a/docs/tooling.md
+++ b/docs/tooling.md
@@ -62,7 +62,7 @@ environment carry `mise.upstream.toml` as their `Version source` and are install
 | Test container images (`image-*`)                             | Axon Server, PostgreSQL and the Ryuk reaper that the test suites start                                                                | `gradle/libs.versions.toml (image-*)`      | Pulled by Testcontainers by tag and digest                                                                                                                             | local, CI           |
 | CycloneDX                                                     | Per-module SBOM of the runtime classpaths, read by the licence check; Phase 6 reuses it for image SBOMs                               | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                    | local, CI           |
 | Kover                                                         | Coverage of every JVM test suite of a module (aggregation and thresholds: Phase 3)                                                    | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                    | local, CI           |
-| GitHub Actions                                                | CI workflows and the actions they call                                                                                                | `SHA pins in .github/workflows`            | Resolved by GitHub when a workflow runs                                                                                                                                | CI                  |
+| GitHub Actions                                                | CI workflows and the actions they call                                                                                                | `SHA pins in .github`                      | Resolved by GitHub when a workflow runs                                                                                                                                | CI                  |
 | git                                                           | Version control                                                                                                                       | `host (not pinned)`                        | Host package manager (host prerequisite); the minimum release the governance hooks need is enforced by `scripts/doctor.sh`                                             | local, CI, hook     |
 | Docker-compatible engine (colima, OrbStack or Docker Desktop) | Runs containers for tests, the local Qodana run and the local stack (from Phase 2)                                                    | `host (not pinned)`                        | Host installation (host prerequisite)                                                                                                                                  | local               |
 | Docker Compose                                                | Runs the whole system locally from `compose.yaml`                                                                                     | `host (not pinned)`                        | Bundled with the Docker-compatible engine (host prerequisite)                                                                                                          | local, CI           |
````

### Task 3, the restore key of ci.yml (governed)

````diff restore-key
diff --git a/.github/workflows/ci.yml b/.github/workflows/ci.yml
index 16c7f40a..586b85f7 100644
--- a/.github/workflows/ci.yml
+++ b/.github/workflows/ci.yml
@@ -239,14 +239,17 @@ jobs:
       # downloads of CiMavenMirrorFunctionalTest's declared-repository runs from Maven Central. The lock and cleanup
       # files are deleted before the save. Sizes, timings and the reasons for keeping the cache are in ADR-0033; the
       # mirror and its retry are in ADR-0016.
+      # Only main saves an entry, so only main goes without the prefix restore key. After an input of the key changed,
+      # it starts empty and saves what its own fixtures resolved. With the prefix it would save the older entry too,
+      # with every version that the fixtures no longer resolve.
       - id: testkit-deps
         if: steps.suite-inputs.outputs.skip != 'true'
         uses: actions/cache/restore@55cc8345863c7cc4c66a329aec7e433d2d1c52a9 # v6.1.0
         with:
           path: |
             ${{ runner.temp }}/gradle-test-kit/caches/modules-2
-          key: testkit-deps-${{ runner.os }}-${{ hashFiles('gradle/libs.versions.toml', 'gradle/wrapper/gradle-wrapper.properties', 'platform/build.gradle.kts', 'build-logic/*.gradle.kts', 'build-logic/src/**', 'scripts/ci/maven-central-mirror.init.gradle.kts') }}
-          restore-keys: testkit-deps-${{ runner.os }}-
+          key: testkit-modules-${{ runner.os }}-${{ hashFiles('gradle/libs.versions.toml', 'gradle/wrapper/gradle-wrapper.properties', 'platform/build.gradle.kts', 'build-logic/*.gradle.kts', 'build-logic/src/**', 'scripts/ci/maven-central-mirror.init.gradle.kts') }}
+          restore-keys: ${{ github.ref != 'refs/heads/main' && format('testkit-modules-{0}-', runner.os) || '' }}
 
       # A watchdog dumps every live JVM, the test workers included, once 18 minutes into the step, beyond any normal run
       # (about 12.5 minutes at most), and before the step timeout ends the Gradle client, whose cancellation stops the
````

### Task 3, ADR-0033, the work plan and the todos

````diff closing
diff --git a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
index dfdc5fdb..cd4329b0 100644
--- a/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
+++ b/.planning/notes/2026-12-20-full-work-plan-to-phase-4.md
@@ -580,10 +580,13 @@ scripts, `qodana.yaml`, coverage rules, CI commands, ADRs, map documents **[map]
 
 ### Stage H. CI cache and investigations
 
-**H1. Quick (2 todos, ci.yml cache setup):** "Move the mise and Gradle cache setup of ci.yml into composite actions",
-"Keep the TestKit dependency cache from growing" (measure first). Files: `.github/workflows/ci.yml`, new
-`.github/actions/setup-mise`, `setup-gradle-ci`, ADR-0033 (renamed in F6) note. Depends on D2, F5, F6. Size 2×M.
-Label. A green CI run on the branch is part of verification. ~0.7M.
+**H1. Quick (2 todos, ci.yml cache setup)** — done on 2026-12-30: quick task 261230-oqs
+
+- Todos: "Move the mise and Gradle cache setup of ci.yml into composite actions", "Keep the TestKit dependency cache
+  from growing" (measure first).
+- Files: `.github/workflows/ci.yml`, new `.github/actions/setup-mise` and `setup-gradle-ci`, three scripts that read the
+  workflow, ADR-0033 (amendment), notes in ADR-0016, ADR-0031 and ADR-0040. Depends on D2, F5, F6. Size 2×M. Label. A
+  green CI run on the branch is part of verification. ~0.7M.
 
 **H2. `/gsd-debug` session: Find a minimal reproduction for UP-0015** — done on 2026-12-22: the debug session
 `.planning/debug/resolved/up0015-standalone-repro.md` found it, and quick task 261222-qan recorded it in UP-0015
diff --git a/.planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md b/.planning/todos/completed/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
similarity index 67%
rename from .planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
rename to .planning/todos/completed/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
index ed67de6d..64389c0a 100644
--- a/.planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
+++ b/.planning/todos/completed/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md
@@ -7,6 +7,8 @@ files:
   - .github/workflows/ci.yml (functional-test job, steps testkit-deps, "Delete the lock files of the TestKit dependency cache", "Save the TestKit dependency cache")
   - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
   - .planning/debug/testkit-429-after-dep-update.md
+completed: 2026-12-30
+status: completed
 ---
 
 ## Problem
@@ -27,3 +29,17 @@ save (for example by access time or Gradle's own cache cleanup in the TestKit ho
 the download savings ADR-0033 keeps the cache for, and keep the lock and `gc.properties` cleanup before the save. Check
 how the change interacts with the mirror for fixture builds (quick task after the debug session above), because that
 changes which repository the cached entries are keyed under.
+
+## Outcome
+
+Closed in quick task 261230-oqs on 2026-12-30.
+
+- An entry on GitHub took 686 MB. A local run of the four lanes from an empty home left 498 MB, packed the same way. A
+  local run that started from an older home, as main did, left 676 MB, and 148 module versions in it were used by no
+  fixture.
+- A run on main no longer restores an older entry by prefix. It starts empty when the key changed and saves what its own
+  fixtures resolved. Pull requests keep the prefix, because they never save.
+- A second local run from the entry of the first passed the same tests, downloaded 0.4 MB and left the same versions, so
+  the entry still spares the mirror the downloads.
+- Pruning before the save was rejected: ADR-0033 says why (amendment of 2026-12-30).
+- The keys got a new prefix, `testkit-modules-`, so no run restores one of the old entries.
diff --git a/.planning/todos/pending/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md b/.planning/todos/completed/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md
similarity index 63%
rename from .planning/todos/pending/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md
rename to .planning/todos/completed/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md
index c7a94157..58958ee0 100644
--- a/.planning/todos/pending/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md
+++ b/.planning/todos/completed/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md
@@ -14,6 +14,8 @@ files:
   - .github/workflows/ci.yml:518-523
   - .github/workflows/ci.yml:530-535
   - .github/workflows/ci.yml:580-585
+completed: 2026-12-30
+status: completed
 ---
 
 ## Problem
@@ -31,3 +33,16 @@ reason of its policy once; the jobs use them.
 
 Verification: `mise x -- scripts/lint.sh` (actionlint, zizmor, pinned actions); a CI run on the branch with every job
 green. Governed paths: the label. Size M.
+
+## Outcome
+
+Closed in quick task 261230-oqs on 2026-12-30.
+
+- `.github/actions/setup-mise` and `.github/actions/setup-gradle-ci` hold the two setups, each with the reason of its
+  policy once. A job names only what differs: its tools, the cache encryption key and, in `upstream-records`, the
+  read-only cache.
+- The variable `MISE_DISABLE_TOOLS` moved along. Five jobs set it with the same reason, which the list above misses.
+- Three scripts read the old places and changed with them: `functional-test-inputs.sh` counts every local action as an
+  input of the TestKit suite, `changed-dependencies.sh` reads the pins of the local actions too, and `test-lint.sh`
+  looks for the new step.
+- What a job installs, restores and saves did not change.
diff --git a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
index a6bb4ecd..1e26b588 100644
--- a/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
+++ b/docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
@@ -129,10 +129,10 @@ The inputs come from what the suite reads, in the three groups of the script:
   catalog, the wrapper, the daemon JVM criteria and `.java-version`.
 - **The repository files the fixtures copy or read.** They are the files that the `functionalTest` tasks declare as
   inputs, plus `scripts/ci`.
-- **The environment of the job.** The workflow, the `maven-central-mirror` action and the mise locations that
+- **The environment of the job.** The workflow, the local actions and the mise locations that
   `governance/governed-paths.txt` names. The job reads from `mise.toml` and `mise.lock` only `min_version`,
   `[settings]`, `[env]` and the entries of the two tools it installs, `aqua:mvdan/sh` and `aqua:tamasfe/taplo` (the
-  `install_args` of its mise-action step). So a change of either file counts only through that. The script compares the
+  `install_args` of its setup-mise step). So a change of either file counts only through that. The script compares the
   base and head versions of each file with the standard library's `tomllib` under `python3 -I`, after dropping from the
   top-level `tools` table every entry of a tool the job does not install, and counts the file only when the rest
   differs. A change of `min_version`, of any other table, or of the shfmt and taplo entries and their lock entries
@@ -256,6 +256,7 @@ The fixture builds read two dependency caches, and one of them is kept although
 - **The CI cache.** The job restores and saves the dependencies of that home.
 - **What stays out of it.** Lock files and `gc.properties`.
 - **The key.** The hash covers the mirror init script too (amendment of 2026-12-17).
+- **What an entry holds.** What the fixtures of one run resolved, and no version from before (amendment of 2026-12-30).
 - **Why it is kept.** It spares the mirror most of the fixture downloads, and Maven Central those of the
   declared-repository runs of `CiMavenMirrorFunctionalTest` between dependency updates (amendment of 2026-12-17). Until
   that amendment the reason was that it spared Maven Central about 400 MB per run.
@@ -281,19 +282,21 @@ tests` step sets to `${{ runner.temp }}/gradle-test-kit`. Elsewhere the variable
 The CI cache of that home works like this:
 
 - **Restore.** Before the suite, the job restores the one path `${{ runner.temp }}/gradle-test-kit/caches/modules-2`
-  with `actions/cache/restore`. The key is `testkit-deps-`, the runner OS and a hash of the version catalog, the wrapper
-  properties (a copied cache needs a compatible Gradle version), `platform/build.gradle.kts`, the `*.gradle.kts` files
-  of `build-logic`, its sources and, since the amendment of 2026-12-17, the mirror init script. Gradle keys the cached
-  metadata by repository, so the script that defines the mirror repository is part of what the entry holds. A prefix
-  restore key reuses the latest entry when one of them changes.
+  with `actions/cache/restore`. The key is `testkit-modules-`, the runner OS and a hash of the version catalog, the
+  wrapper properties (a copied cache needs a compatible Gradle version), `platform/build.gradle.kts`, the
+  `*.gradle.kts` files of `build-logic`, its sources and, since the amendment of 2026-12-17, the mirror init script.
+  Gradle keys the cached metadata by repository, so the script that defines the mirror repository is part of what the
+  entry holds. When one of them changes, a prefix restore key gives a pull request the latest entry, and a run on main
+  starts empty (amendment of 2026-12-30).
 - **Save.** Only a passing run on main without an exact hit saves the cache, so pull requests only read it. The save
   step lists the same path as the restore step, because a different path list is a different cache version.
 - **Lock files.** Gradle's guidance for a copied dependency cache leaves out the lock files and `gc.properties`. A
   negated entry in the cache steps' `path` cannot do that, because `actions/cache` resolves its paths without implicit
   descendants and archives a listed directory whole (actions/toolkit#713, actions/cache#494). A step with the save
   step's condition deletes every `*.lock` file and `gc.properties` below the path before the save.
-- **Size.** An entry holds about 430 MB (the comment of the job; the cold local run left 422 MB) and shares the
-  repository's 10 GB cache budget with the setup-gradle and Qodana entries.
+- **Size.** An entry takes about 500 MB (the local run of 2026-12-30 from an empty home left 498 MB, packed as
+  `actions/cache` packs it) and shares the repository's 10 GB cache budget with the setup-gradle, Qodana and mise
+  entries.
 - **The mirror.** The `init.d` of the TestKit home stays empty. On CI each fixture build gets the mirror from
   `GradleFixture` (ADR-0016, amendment of 2026-12-17), and `CiMavenMirrorFunctionalTest` opts out and keeps testing the
   declared repositories. The first run after that amendment fetches the fixture metadata from the mirror once, and
@@ -314,8 +317,22 @@ Axon Framework to 5.4.3. The first run on `main` restored an older cache entry b
 POMs, and the fixtures, which resolved from `mavenCentral()` with no mirror, fetched them from Maven Central while it
 rate-limited the runner's IP address (run 49977514630). So the fixture builds of CI now resolve through the mirror, which
 `GradleFixture` adds to each build when the `Functional tests` step switches it on, and the key hashes the mirror
-script. ADR-0016 owns the mirror, the switch and the retry of a 429; this ADR owns what the cache holds. The growth of
-the cache, which a key change carries along, is the separate todo "Keep the TestKit dependency cache from growing".
+script. ADR-0016 owns the mirror, the switch and the retry of a 429; this ADR owns what the cache holds.
+
+Amendment of 2026-12-30 (quick task 261230-oqs): a run on main no longer restores an older entry by prefix. Until then
+the first run on main after a change of the key restored the latest older entry, the fixtures added the versions that
+were new, and the run saved both. Nothing removed a version that no fixture resolved any more, so the entry grew from
+511 MB on 2026-12-10 to 686 MB on 2026-12-30, while a local run from an empty home left 498 MB. Only main saves, so only
+main goes without the prefix. Its run then starts empty and saves what its own fixtures resolved. The keys start with
+`testkit-modules-` instead of `testkit-deps-` since then, so no run restores one of the old entries.
+
+A pull request keeps the prefix, because it never saves and the latest entry spares it the downloads. The price is that
+the run on main downloads the dependencies again when the key changed, which 33 of the about 260 commits since
+2026-12-10 did. In the local run from an empty home the mirror served all but 1.2 MB of these downloads. A second run
+that started from what the first one left downloaded 0.4 MB, all of it from the mirror.
+
+Gradle's own cleanup before the save was rejected. Its public setting counts whole days since the last use, which says
+nothing about a home that is some minutes old, and the setting that takes a point in time is internal to Gradle.
 
 ### The hang diagnostics
 
@@ -413,7 +430,7 @@ logs only then.
   new input entry, and the shell test fails until it is there. The lane lists need rebalancing when one lane ends far
   after the others.
 - Bad, because the read-only cache reads a cache that a Gradle installation may be writing, a risk the author accepted.
-- Bad, because the CI dependency cache saves the runner little and uses about 430 MB of the 10 GB cache budget.
+- Bad, because the CI dependency cache saves the runner little and takes part of the 10 GB cache budget.
 - Bad, because every included-mode run holds a lock across forks, so those runs are serial.
 
 ### Confirmation
@@ -528,7 +545,7 @@ logs only then.
 
 ### A dependency cache of the fixtures' own on CI, dropped
 
-- Good, because it removes a cache entry of about 430 MB and three steps of the job.
+- Good, because it removes the cache entries and three steps of the job.
 - Bad, because every run then downloads the fixture dependencies from the mirror again, and the declared-repository
   runs of `CiMavenMirrorFunctionalTest` from Maven Central (amendment of 2026-12-17).
 
````

</texts>

<tasks>

<task type="tracer">
  <name>Task 1: Every job of ci.yml sets up mise and Gradle through one action each</name>
  <files>.github/actions/setup-mise/action.yml, .github/actions/setup-gradle-ci/action.yml, .github/workflows/ci.yml, scripts/ci/functional-test-inputs.sh, scripts/ci/test-functional-test-inputs.sh, scripts/test-lint.sh</files>
  <read_first>.github/workflows/ci.yml in full; .github/actions/maven-central-mirror/action.yml; the sections Decisions of this plan and Governed files</read_first>
  <precondition>The branch contains 4d94a7d1, the blocks setup-mise and setup-gradle-ci have no file yet, and the blocks jobs, suite-inputs and lint-test pass `git apply --check`.</precondition>
  <action>
Start with the tests. Apply the block lint-test with `git apply`, and make the edits of the block suite-inputs that belong
to scripts/ci/test-functional-test-inputs.sh with the Edit tool. Run both test scripts: the first ends with exit 1 after its
print-tools cases, because the lint job still calls mise-action itself, and the second reports 182 passed and 2 failed,
one for each new action. Record this in the SUMMARY.

Create the two actions with the Write tool from the blocks setup-mise and setup-gradle-ci. Make the edits of the block
jobs in ci.yml and the rest of the block suite-inputs with the Edit tool.

Keep the name `install_args` for the input of setup-mise and keep its value on one line in the job functional-test,
because the drift guard of the test reads it there. Keep the `if` of functional-test on both calls. Pass the key by name
in each of the five jobs, and pass none in upstream-records. Leave the mirror step, setup-java, setup-node and the other
workflows as they are.
  </action>
  <verify>
    <automated>git apply --check -R /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/jobs /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/suite-inputs /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/lint-test  # [HEAD=error:1 EXPECT==0 @4d94a7d1]</automated>
    <automated>diff /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/setup-mise .github/actions/setup-mise/action.yml && diff /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/setup-gradle-ci .github/actions/setup-gradle-ci/action.yml  # [HEAD=error:2 EXPECT==0 @4d94a7d1]</automated>
    <automated>mise x -- bash scripts/test-lint.sh && mise x -- bash scripts/ci/test-functional-test-inputs.sh  # 177 and 184 passed, 0 failed</automated>
    <automated>mise x -- actionlint && mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions</automated>
    <automated>out=$(mise x -- zizmor --offline --no-progress --persona=auditor .github/workflows .github/actions 2>/dev/null); test $? -eq 13 && grep -c '^warning\[secrets-outside-env\]' <<<"$out"  # [HEAD=6 EXPECT==6 @4d94a7d1 GUARD MUTATION: pass the key in upstream-records, then it prints 7]</automated>
    <automated>awk '!/^ *#/ && /uses: jdx\/mise-action@|uses: gradle\/actions\/setup-gradle@|MISE_DISABLE_TOOLS|min_version/ {n++} END {print n+0}' .github/workflows/ci.yml  # [HEAD=21 EXPECT==0 @4d94a7d1]</automated>
  </verify>
  <done>A new version of mise-action or setup-gradle and a new cache setting change one file. The tests that failed on the
old workflow and on the old input list pass.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The advisory and the records know that actions hold pins too</name>
  <files>scripts/upstream/changed-dependencies.sh, scripts/upstream/test-changed-dependencies.sh, docs/adr/0016-ci-dependency-downloads.md, docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md, docs/adr/0040-workflow-hardening-rules.md, docs/adr/0057-required-dependency-review-of-pull-requests.md, docs/tooling.md, .claude/skills/update-dependencies/SKILL.md, .planning/codebase/CONCERNS.md, .planning/codebase/STRUCTURE.md</files>
  <read_first>scripts/upstream/changed-dependencies.sh, the header and workflow_uses; the bullet on zizmor personas in ADR-0040; the last bullet of the Decision Outcome list in ADR-0016; the bullet The review of a pull request in ADR-0057</read_first>
  <behavior>
    - A pull request that raises only the pin inside a local action: the advisory names `action:jdx/mise-action`.
    - A pin that moves unchanged from a workflow into a local action: no dependency version changed.
    - Every case of today: the same result.
  </behavior>
  <action>
Apply the test first with `git apply --include=scripts/upstream/test-changed-dependencies.sh`, run it and record the one
failed case. Then apply the rest of the block advisory with `--include=scripts/upstream/changed-dependencies.sh`.
`git ls-tree` takes both directories, and a revision without `.github/actions` gives nothing for it, so
no case for that is needed.

Apply the block records. ADR-0016, ADR-0031 and ADR-0040 get the date and an update note that says that no decision
changed. The skill names the file that now holds the switch for Node.js. CONCERNS.md names the jobs of ci.yml instead of
line numbers, which this change moves. ADR-0057 gets a bullet on the pins of a local action: what GitHub does not read, why
that costs no alert, and what is not measured. Keep that last part as it stands and claim nothing more. In docs/tooling.md
only the cell of the row GitHub Actions changes; another task edits the Lint section of that file. Keep the dates of the
patch, the day of the measurements.
  </action>
  <verify>
    <automated>git apply --check -R /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/advisory /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/records  # [HEAD=error:1 EXPECT==0 @4d94a7d1]</automated>
    <automated>mise x -- bash scripts/upstream/test-changed-dependencies.sh  # 117 passed, 0 failed</automated>
    <automated>mise x -- scripts/upstream/changed-dependencies.sh 4d94a7d1  # after the commit: "No dependency version changed."</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory --console=plain</automated>
  </verify>
  <done>Who raises the pin in an action sees the upstream records of that product, and each record names the place where its
rule stands now.</done>
</task>

<task type="auto">
  <name>Task 3: An entry of the TestKit cache holds only what its run resolved</name>
  <files>.github/workflows/ci.yml, docs/adr/0033-execution-of-the-build-logic-testkit-suite.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/completed/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md, .planning/todos/completed/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md, .planning/todos/pending/2026-12-17-keep-the-testkit-dependency-cache-from-growing.md, .planning/todos/pending/2026-12-20-move-the-mise-and-gradle-cache-setup-of-ci-yml-into-composit.md</files>
  <read_first>The section What was measured; ADR-0033, the section The dependency caches; the five TestKit cache steps of ci.yml</read_first>
  <action>
Make the three edits of the block restore-key with the Edit tool: the comment, the prefix of the key and the restore key,
which is empty on main. Leave the path, the hashed files, the step that deletes the lock files and the save step.

Apply the block closing with `git apply --index`. It moves both pending todos to completed with their outcomes, so the two
pending files are deleted, and it gives unit H1 its done line. Do not touch `.planning/STATE.md`.

Run the checks below on the final commit. Then write the SUMMARY with the block for the orchestrator, What only CI can prove,
copied from this plan.
  </action>
  <verify>
    <automated>git apply --check -R /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/restore-key /private/tmp/claude-501/s/981678287455/scratchpad/oqs-blocks/closing  # [HEAD=error:1 EXPECT==0 @4d94a7d1]</automated>
    <automated>mise x -- actionlint && mise x -- zizmor --offline --no-progress --persona=pedantic .github/workflows .github/actions</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs checkUpstreamRecords checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh  # every step, on the final commit; about 20 minutes, most of it the shell tests</automated>
  </verify>
  <done>Main saves an entry that its own fixtures filled, a pull request still starts from the latest one, ADR-0033 says why,
both todos are completed, and every local gate passes on the final commit.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request -> caches of main | Code of a pull request runs in the Gradle jobs and must not be able to write what main restores |
| secrets -> jobs | The jobs that run Gradle get the cache encryption key; the advisory job must not |
| third-party actions -> runner | `setup-gradle` and `mise-action` run with the token of the job |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261230-oqs-01 | Tampering | A pull request writes the Gradle home that main restores, because the read-only setting got lost in the move | high | mitigate | `setup-gradle-ci` computes the setting from `github.ref`, and a job can only make it stricter: no value of the input allows a write outside main. The log of the pull request shows `true` in all six jobs before the merge |
| T-261230-oqs-02 | Information Disclosure | The key reaches the advisory job, or an action takes it without a trace in the workflow | medium | mitigate | An action cannot read `secrets`, so only `with:` in `ci.yml` can pass the key. `upstream-records` passes none, and the auditor persona still reports exactly five findings for the key |
| T-261230-oqs-03 | Tampering | A pin in a local action escapes the check of the pins or the review | medium | mitigate | zizmor reads `.github/actions` in the lint step, `.github/**` is governed, Renovate extracts both pins, and the upstream records advisory reads them after Task 2. Dependency review does not read them, see T-261230-oqs-06 |
| T-261230-oqs-04 | Elevation of Privilege | The write to `GITHUB_ENV` lets a later step run with a value from outside | low | mitigate | The line is fixed text without an expression. zizmor audits writes to this file and reports nothing |
| T-261230-oqs-05 | Denial of Service | Main starts the TestKit suite empty, and a rate limit or a missing file of the mirror fails the run | low | accept | The downloads go to the mirror, a 429 gets one retry (ADR-0016), and the pull request proves an empty start on a runner. A failed run on main can be repeated and blocks no merge |
| T-261230-oqs-06 | Information Disclosure | An advisory on `jdx/mise-action` or `gradle/actions/setup-gradle` stays unseen, because both pins leave the dependency graph | low | accept | No alert is lost, because GitHub raises none for an action pinned by commit SHA. The line in the comparison that Dependency review reads is lost, and whether it would ever report such a pin is not measured. Renovate still proposes each new version. ADR-0057 records this |
| T-261230-oqs-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing. Both actions keep the commits that they have today |
</threat_model>

<verification>
- The edited files equal the patches of this plan, which passed every check in the scratch clone (all tasks).
- The three test scripts fail without the change and pass with it (Tasks 1 and 2).
- actionlint, both zizmor personas, the record checks, both architecture suites and the whole lint pass (Tasks 1 to 3).
- The pull request run and the run of the merge commit show what the section What only CI can prove lists (orchestrator).
</verification>

<success_criteria>
- `ci.yml` holds no version of `setup-gradle` or `mise-action`, no cache setting of Gradle and no switch for mise.
- No job installs, restores, saves or receives anything else than before, except the TestKit cache on main.
- The next entry of main holds about 500 MB instead of 685.5 MB, and a run that restores it downloads next to nothing.
- Both todos are completed, and unit H1 has its done line.
</success_criteria>

<output>
Create `.planning/quick/261230-oqs-give-the-cache-setup-of-ci-one-owner-and/261230-oqs-SUMMARY.md` when done. It holds the
failing runs of the three tests, the result of each verify command with the commit it ran on, the block for the
orchestrator and every deviation from this plan. The orchestrator commits it.
</output>
