---
status: "accepted"
date: "2026-12-30"
decision-makers: ["repository author (decisions of 2026-11-26, 2026-11-28 and 2026-12-02, first recorded in ADR-0004)"]
---

# ADR-0054: The execute-phase gates of GSD run the Gradle build and Qodana

## Context and Problem Statement

`/gsd-execute-phase` runs a build gate and a test gate after it merges each wave, and a regression gate before the
verifier. A wave is a set of plans that run at the same time, each in a worktree of its own. GSD takes the commands of
the gates from the `workflow` object of `.planning/config.json`, and guesses them from the files of the project when the
keys are missing.

GSD 1.22.0 (`governance/gsd-version`) detects Xcode, Makefile, Justfile, Cargo, Go, Python and `package.json` projects,
and never Gradle. Without the keys, the post-merge gate skipped its build step and ran `true` as its test command, and
the regression gate ran `true` too. A wave whose plans each passed in their own worktree could therefore merge into a
tree that does not build.

The question is what the gates run, so that a merged wave that breaks the build, a test or the Qodana gate shows before
the push and not after it.

## Considered Options

The chosen option is the Gradle build with every suite, a forced re-run of the command service's integration suite, and
Qodana. The rejected alternatives, by the part of the decision they concern:

What the gates run:

1. Leaving the gate keys unset. GSD detects no Gradle build, so the post-merge gate skips its build step, and both
   the post-merge gate and the regression gate run `true`.
2. Leaving Qodana to CI only. A wave that adds a finding then merges and is caught only after the push, by a required
   job that nobody runs locally before it.

The integration suites:

3. Leaving the integration suites to the build cache in the gates. In waves 7 and 8 of Phase 3 the gate replayed
   `:command-service:integrationTest` as FROM-CACHE while `DecisionCaptureIntegrationTest` failed in four of five runs,
   until the fix in `7941ef2`.
4. `--rerun-tasks`. It re-executes every task, compilation and every other suite included.
5. `--no-build-cache` for the gate. It stops every cache load, which goes against Gradle's "Use the Build Cache" best
   practice, and it does not re-run a suite that is already UP-TO-DATE in the checkout.
6. A property in `courses.test-suites` that switches off caching or the up-to-date check of the suites
   (`outputs.cacheIf`, `outputs.upToDateWhen`). That is build logic for what a built-in task option does, it goes
   against the cacheability-annotation best practice, and a permanent switch would drop the cache that local `check`
   relies on.
7. The unqualified `integrationTest --rerun`. It also forces the `:test-support` smoke suite, which has no
   race, and starts a second Axon Server container in every gate. The planning measurement was 44 seconds against
   48 seconds for the qualified form, because the suites run in parallel, so the cost is CPU and a container rather
   than wall time. The author asked for the narrowest selector.
8. Re-running the component suites too. They run Axon in memory, so the timing of a real Axon Server does not reach
   them.
9. Re-running tasks in `workflow.build_command`. `assemble` runs no test task, so a cache hit is correct there.
10. A `--tests` filter for the race-prone classes only. The filter limits the whole execution to those classes, so the
    rest of the suite would not run in the gate.
11. Re-running only in the end-of-phase regression gate. Both gates read the one `workflow.test_command` key.

The TestKit suite of the build logic:

12. Keeping `:build-logic:functionalTest` out of the test command, which was the decision until 2026-12-02, taken
    while the serial TestKit suite took about nine minutes (quick task 261125-bha). The gate excluded the suite with
    `-x :build-logic:functionalTest` and left it to CI's `functional-test` job, so a wave that breaks a convention
    plugin end to end merged and showed only after the push.
13. `:build-logic:functionalTest --rerun` in the test command. Every gate would pay a real run of the suite (255
    instead of 79 seconds for the Gradle part in the measurement of 2026-12-02), although its fixtures race no server
    and its cache entries belong to one checkout.
14. A path filter in the gate, such as CI's `scripts/ci/functional-test-inputs.sh`. Gradle's up-to-date check and build
    cache already skip an unchanged suite, from the inputs the task declares, and GSD runs one command string per gate.

The policy check inside the test command:

15. Leaving the auto-chain flag out of the configuration, and declining or reverting execute-phase's `config-set`
    write before every gate. That is a manual step on every run, and forgetting it fails the gate.
16. Excluding `checkGsdConfigPolicy` from the test command. The gate would then miss real configuration drift.

## Decision Outcome

Chosen option: the Gradle build with every suite, a forced re-run of the command service's integration suite, and
Qodana, because a wave that breaks the merged tree then shows in a gate, before the push, and not in CI after it.

Three keys in the `workflow` object tell GSD how to build and test this repository:

- `workflow.build_command` runs the Gradle task `assemble`.
- `workflow.test_command` runs the Gradle `build` with a forced re-run of the command service's integration suite, and
  then `scripts/qodana.sh`.
- `workflow.test_gate_timeout` is `2700`, a number of seconds.

`.planning/config.json` holds the two commands, and the policy of
[ADR-0004](0004-gsd-configuration.md#decision-the-policy-pins-the-whole-file) pins all three keys. In both commands,
`mise x --` runs the tools pinned in `mise.toml`, as the pre-commit hook does, and `--console=plain` keeps the gate log
readable.

### What the test gate covers

`build` runs `check`, and the `courses.test-suites` convention wires every JVM test suite into `check`, including
`integrationTest`. The root `check` also reaches the `check` of the included `build-logic` with its TestKit suite, and
`scripts/qodana.sh` then runs the `qodana` job. The test gate therefore covers CI's `build`, `integration-test`,
`functional-test` and `qodana` jobs together.

The gate needs a running Docker-compatible engine, because the integration suites use Testcontainers and Qodana runs in
a container.

### Qodana

Qodana joins the gate (quick task 261126-pf1, [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md)). The
`qodana` CI job is required through `ci-success`, so without it a wave that adds a finding is caught only after the
push. `scripts/qodana.sh` analyses the committed HEAD, which after a wave merge is the merge commit, and it downloads
and verifies the pinned Axon Framework plugin before it starts the container. `&&` joins the two parts of
`workflow.test_command`, so Qodana starts only after a successful Gradle build. It works because GSD runs the command
with `bash -c` and `normalize-test-command` returns it unchanged.

### The integration suite of the command service

The command service's integration suite re-runs on every gate (quick task 261128-fk7). In waves 7 and 8 of Phase 3 the
gate log showed `:command-service:integrationTest FROM-CACHE`, so `DecisionCaptureIntegrationTest`, which failed in four
of five runs until `7941ef2`, never ran in the gate. A cache hit proves little here. Gradle stores only successful task
results, and every checkout on this machine shares one local build cache through the Gradle user home, so FROM-CACHE
means that an earlier run with the same inputs passed once, possibly in an executor worktree. The suite races against a
real Axon Server, and that timing is no task input
([UP-0015](../upstream/0015-conflict-read-before-visibility.md)), so a replayed pass says nothing about the merged tree.

`:command-service:integrationTest --rerun` is Gradle's built-in task option. It must follow its task selector directly.
The qualified selector applies it to that task only, while `build` still selects every suite. The option skips the
up-to-date check and the build-cache load: on Gradle 9.9.2, after `cleanIntegrationTest`, the suite came FROM-CACHE
without the option and executed with it. Everything else stays cacheable: the `:test-support` smoke suite, whose
Axon Server singleton the command service's suite exercises through its `:test-support` dependency, the unit and
component suites, compilation and Qodana. Local `check` and `build` are unchanged. One execution per gate is one more
sample, not a proof that no test is flaky. `workflow.build_command` is unchanged, because `assemble` runs no test task.

CI makes the same change, as [ADR-0059](0059-ci-re-runs-the-command-service-integration-suite.md) decides.

Cost: measured on Gradle 9.9.2 with unchanged inputs, the Gradle part of the gate took 6 seconds with every task cached
and 41 seconds with the re-run, so each gate costs about 35 seconds more. That is the price of one real execution of the
suite, plus a second pass of `koverXmlReport`, which depends on its results. The variants that cost less lose the
guarantee, as options 7 to 11 show.

### The TestKit suite of the build logic

The build-logic TestKit suite joins the test gate (quick task 261202-eop, author decision of 2026-12-02). The command
drops only the exclusion of the suite. `build` reaches the suite because the root `build.gradle.kts` makes the root
`check` depend on the `check` of the included `build-logic`, whose `check` depends on `functionalTestLanes`, which runs
the suite in four lanes ([ADR-0033, The lanes](0033-execution-of-the-build-logic-testkit-suite.md#the-lanes)).
`--rerun` stays on `:command-service:integrationTest` alone. Why now: the revisit trigger about the suite's speed fired.
Since the parallel fixtures of 2026-12-02
([ADR-0033](0033-execution-of-the-build-logic-testkit-suite.md#more-information)) the suite runs in four forks,
locally 3 minutes 41 seconds with a cold TestKit home and 3 minutes 51 seconds with a warm one, and a wave that breaks a
convention plugin end to end now fails the gate after the merge instead of CI's `functional-test` job after the push.

Measured on 2026-12-02 with unchanged inputs, the Gradle part of the gate took 51 seconds without the suite, 79 seconds
with it up to date, 49 seconds with it loaded from the build cache and 255 seconds with it executed. Other agents ran
Gradle and Qodana on the same machine at the time, and a second sample took 52, 43 and 55 seconds for the first three
cases, so a replay of the suite costs no measurable time and only the real run counts. A gate pays the real run only
after a wave that changes an input of the suite: the `build-logic` sources, the version catalog, the Gradle version, or
a repository file that the functional-test tasks declare as an input. Every other gate replays it.

The replay is the checkout's own. The Test task passes absolute paths of the checkout as the system properties
`buildLogic`, `repoRoot` and `catalog`, and Gradle's guide
[Caching Java projects](https://docs.gradle.org/current/userguide/caching_java_projects.html) states that an absolute
path in a system property keeps a test task from reusing cache entries across checkout locations. The suite's cache
entries therefore belong to one checkout path, and the gate in the main checkout replays only its own earlier pass for
the same inputs, never a pass from an executor worktree.

`--rerun` is not extended to the suite (option 13): unlike the command service's suite, the fixtures race no server
whose timing lies outside the task inputs, and a forced run would add about 176 seconds to every gate. CI is unchanged:
the `functional-test` job, its four forks, its skip rule in `scripts/ci/functional-test-inputs.sh` and the `build` job's
exclusion of the suite stay as ADR-0033 and ADR-0010 record them. The gate checks the merged tree locally and the CI job
checks the pull request.

### Timeouts

- The post-merge build step has a fixed 300-second limit in GSD that no key changes, and a timeout there is a warning.
- `workflow.test_gate_timeout` replaces GSD's 600-second default.
- 2700 seconds is 45 minutes. It covers the Gradle build plus a Qodana run whose analysis cache is empty, which is every
  run, because the launcher empties it (ADR-0018), and a first run that also pulls the image and fills the Gradle home,
  which takes about half an hour. A post-merge timeout stays a warning and a regression-gate timeout halts the phase.
- Measured on 2026-11-26, the configured command ran through `run-with-timeout` exactly as the gates run it and exited 0
  in 143 seconds with a warm Gradle build cache; the Qodana step alone takes about 100 to 140 seconds with an empty
  analysis cache. The earlier measurement of the build alone (64 seconds with the build cache off and every task re-run,
  144 tasks, integration suites included) still applies, so a gate that reaches the limit points to a hung step.
  The regression gate: the end-of-phase regression gate consumes the same keys. It takes its command from
  `workflow.test_command` first and bounds it with `workflow.test_gate_timeout`. With the key set, it runs the whole
  command rather than only the test files of earlier phases, which GSD uses only in its pytest fallback. A timeout there
  halts the phase before verification, while in the post-merge gate it is only a warning. `/gsd-audit-fix` reads the same
  two keys.
- Measured on 2026-11-28, the configured command ran through `run-with-timeout` as the gates run it, with the Gradle
  part finishing in 42 seconds and the command service's suite executed. The Qodana step then stopped on a finding in
  committed test code that quick task 261128-fk7 did not touch, and the command ended after 161 seconds in total, so the
  2700-second limit still fits with a wide margin.
- Measured on 2026-12-02, the configured command ran through `run-with-timeout` as the gates run it and exited 0 in 242
  seconds, with `:build-logic:functionalTest` up to date and Qodana included, so the 2700-second limit still fits. An
  earlier run that day, in a fresh executor worktree, executed the suite and finished the Gradle part in 6 minutes 3
  seconds. Its Qodana step then ran out of memory (exit 137) while two other agents' Qodana containers shared the Docker
  engine's memory, and the command ended after 1739 seconds, so concurrent Qodana runs, not the suite, bring a gate
  closest to the limit.

### The pinned auto-chain flag

The gated `check` includes `checkGsdConfigPolicy`, and `/gsd-execute-phase` started without `--auto` always runs
`config-set` to set `workflow._auto_chain_active` to `false` before it reads the configuration. Without the key in the
file, that write appends it, the policy check then sees an added key, and the gate fails on a change the author never
made. The configuration and the policy therefore carry the key at `false`, at the position where `config-set` appends
it. The write then changes no byte, so the policy check in the gated build stays green.

Known limit: a run started with `--auto`, or a plan or discuss run with `--chain`, sets the key to `true`, and the
policy check then fails until the key is reset to `false`. The author does not use those modes.

### Consequences

- Every post-merge gate (after each wave) and the regression gate run the full Gradle build locally, which lengthens
  phase execution and needs a running Docker engine.
- Each gate also runs Qodana, which takes a few minutes more, needs the Qodana image and downloads the pinned plugin
  when it is not cached.
- Every gate executes the command service's integration suite, even when nothing it tests changed, which costs about
  35 seconds per gate.
- A gate after a wave that changes an input of the build-logic TestKit suite runs the suite, about 204 seconds more for
  the Gradle part. Every other gate replays it, up to date or from the build cache, at no measurable cost: over two
  samples the replay added between no measurable time and 28 seconds, within the noise of a machine shared with other
  agents. The gate now also covers CI's `functional-test` job.

### Confirmation

`checkGsdConfigPolicy` fails when one of the keys changes without the policy
([ADR-0004](0004-gsd-configuration.md#decision-the-policy-pins-the-whole-file)). No check proves that GSD runs the
commands as configured, and none is planned, because the output of each test and regression gate shows the Gradle
tasks that ran and the result of Qodana. The evidence so far is the runs measured under Timeouts.

## More Information

- This decision was first recorded in ADR-0004, on 2026-11-26 (quick tasks 261126-jzf and 261126-pf1), and extended
  there on 2026-11-28 (quick task 261128-fk7) and 2026-12-02 (quick task 261202-eop). Quick task 261229-o5l moved it
  here on 2026-12-29, because it changes with the build, its suites and Qodana and not with the agents (ADR-0029, rule
  1). This ADR supersedes that part of ADR-0004. No decision changed. The options are numbered anew. The two gate
  commands are described and no longer quoted, because `.planning/config.json` holds them (ADR-0029, rule 2). What
  ADR-0010 recorded about the lanes, the forks and the skip rule of the TestKit suite is cited from ADR-0033, which
  holds it since 2026-12-16.
- Updated on 2026-12-30 (quick task 261230-ctg): no decision changed. The re-run in CI is cited from ADR-0059, which
  holds it since that day. The text said that `check` does not include `checkDependencyLicences`. It does, in every
  Kotlin module, so the test gate covers CI's `build` job without an exception.

### When to revisit

- When a gate run approaches the 2700-second limit, or when a gate times out.
- When CI's `build` or `integration-test` job changes the tasks it runs.
- When another module gets its own Axon Server integration suite (add its path to the gate command, the policy and both
  CI jobs of [ADR-0059](0059-ci-re-runs-the-command-service-integration-suite.md)).
- When the build-logic TestKit suite proves flaky in a gate or slows waves noticeably (it joined the gate on
  2026-12-02, quick task 261202-eop), when a component or unit test proves flaky, or when a gate replays a cached pass
  of a test that is later found flaky.
- When GSD gains a separate gate key for Qodana, when a GSD release offers its own way to bypass the cache in gates, or
  when a GSD update changes how the gates or `config-set` handle these keys.
- When the author starts using `--auto` or `--chain`, which flips the pinned `workflow._auto_chain_active` flag.
