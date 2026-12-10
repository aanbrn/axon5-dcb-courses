---
status: "accepted"
date: "2026-12-10"
decision-makers: ["repository author (decision D-14 and the planner web-search setting)"]
---

# ADR-0004: GSD configuration as a decision

## Context and Problem Statement

GSD reads `.planning/config.json` in every workflow, so a changed key changes how later phases are planned,
executed and verified. GSD also writes keys at runtime through `config-set`, for example
`workflow._auto_chain_active` while it chains phases automatically (Phase 1 research, finding 8), and a GSD
update can add keys. Since GSD 1.23.0, a key the file leaves unset can also come from the machine-wide
`~/.gsd/defaults.json`.

Requirement AIDEV-05 asks for the project settings to be enforced as policy: a check must fail on any deviation
until the policy itself is changed deliberately.

## Considered Options

The chosen options are the decisions under Decision Outcome. The rejected alternatives:

1. Pinning only selected keys, as the examples in AIDEV-05 suggest. Unlisted keys, and keys added by a GSD
   update, could then change silently.
2. Ignoring keys that start with an underscore automatically. That would make the check lenient by convention.
   It is not adopted, and adopting it would itself be a deliberate policy change.
3. No web access for the planner. Plans would rest on training data alone, and the WR-01 and WR-07 facts were
   not in the repository.
4. Web access for every agent. It would widen the channel through which outside content can steer code changes
   without a gain, because executors prove facts by running tools.
5. Leaving the gate keys unset. GSD detects no Gradle build, so the post-merge gate skips its build step, and both
   the post-merge gate and the regression gate run `true`.
6. Keeping `:build-logic:functionalTest` out of the test command, which was the decision until 2026-12-02, taken
   while the serial TestKit suite took about nine minutes (quick task 261125-bha). The gate excluded the suite with
   `-x :build-logic:functionalTest` and left it to CI's `functional-test` job, so a wave that breaks a convention
   plugin end to end merged and showed only after the push.
7. Leaving the auto-chain flag out of the configuration, and declining or reverting execute-phase's `config-set`
   write before every gate. That is a manual step on every run, and forgetting it fails the gate.
8. Excluding `checkGsdConfigPolicy` from the test command. The gate would then miss real configuration drift.
9. Leaving Qodana to CI only. A wave that adds a finding then merges and is caught only after the push, by a required
   job that nobody runs locally before it.
10. Leaving the integration suites to the build cache in the gates. In waves 7 and 8 the gate replayed
    `:command-service:integrationTest` as FROM-CACHE while `DecisionCaptureIntegrationTest` failed in four of five runs,
    until the fix in `7941ef2`.
11. `--rerun-tasks`. It re-executes every task, compilation and every other suite included.
12. `--no-build-cache` for the gate. It stops every cache load, which goes against Gradle's "Use the Build Cache" best
    practice, and it does not re-run a suite that is already UP-TO-DATE in the checkout.
13. A property in `courses.test-suites` that switches off caching or the up-to-date check of the suites
    (`outputs.cacheIf`, `outputs.upToDateWhen`). That is build logic for what a built-in task option does, it goes
    against the cacheability-annotation best practice, and a permanent switch would drop the cache that local `check`
    relies on.
14. The unqualified `integrationTest --rerun`. It also forces the `:test-support` smoke suite, which has no
    race, and starts a second Axon Server container in every gate. The planning measurement was 44 seconds against
    48 seconds for the qualified form, because the suites run in parallel, so the cost is CPU and a container rather
    than wall time. The author asked for the narrowest selector.
15. Re-running the component suites too. They run Axon in memory, so the timing of a real Axon Server does not reach
    them.
16. Re-running tasks in `workflow.build_command`. `assemble` runs no test task, so a cache hit is correct there.
17. A `--tests` filter for the race-prone classes only. The filter limits the whole execution to those classes, so the
    rest of the suite would not run in the gate.
18. Re-running only in the end-of-phase regression gate. Both gates read the one `workflow.test_command` key.
19. Leaving both keys unset and relying on a clean `~/.gsd/defaults.json` on every machine, guarded only by doctor's
    `gsd-defaults` warning. The warning is local and advisory, and `checkGsdConfigPolicy` reads the project file alone,
    so an inherited value never shows up in a diff.
20. `resolve_model_ids: "omit"`, the value GSD's installer writes into the shared file for runtimes without native
    model aliases. On Claude Code it also yields the tier alias, but elsewhere it yields another runtime's tier map or
    an empty string, so the agent model would depend on where GSD runs instead of on this file.
21. `resolve_model_ids: true`. It maps the tier aliases to the full Claude model IDs in GSD's own catalogue, so the
    model an agent gets would follow the GSD release instead of Claude Code's mapping of the aliases.
22. Leaving `runtime` to GSD's inference from the per-install marker. It resolves to Claude Code today, but only as a
    property of the installation; the 1.23.0 loader leaves `runtime` out of its per-key merge, yet the install-time
    model resolver of the OpenCode and Kilo agent converters still falls back to the shared file.
23. `:build-logic:functionalTest --rerun` in the test command. Every gate would pay a real run of the suite (255
    instead of 79 seconds for the Gradle part in the measurement of 2026-12-02), although its fixtures race no server
    and its cache entries belong to one checkout.
24. A path filter in the gate, such as CI's `scripts/ci/functional-test-inputs.sh`. Gradle's up-to-date check and build
    cache already skip an unchanged suite, from the inputs the task declares, and GSD runs one command string per gate.
25. Leaving `review.default_reviewers` unset. GSD then uses every detected reviewer CLI, so the set depends on the
    machine, and inside Claude Code GSD skips the Claude lane, so a host without another CLI reviews nothing.
26. Leaving `review.effort.codex` unset. The lane default `high` then applies silently, and a GSD release that changes
    the default changes the reviews without a diff in this repository.
27. `review.effort.codex = "inherit"` with no model key, so that `~/.codex/config.toml` decides both. The reviews then
    depend on the machine that runs them, and the window in `review.context_window_tokens.codex` belongs to a model that
    this repository does not name.
28. Leaving the context window of the Codex lane at its 272,000 tokens. GSD refuses a prompt above 65% of it, and a
    phase of Phase 3's size (about 221,000 tokens) is above that.
29. Setting the window to `0`. It switches the guard off, so an oversized prompt reaches the model.
30. The Codex CLI in an opt-in mise environment, as for the CodeRabbit CLI. It is then not on `PATH` where GSD looks for
    it, and `/gsd-review` fails with "all configured reviewers unavailable". The CLI in `mise.toml` is rejected too,
    because the CI doctor job installs every tool of that file, and the CLI must not run in CI.
31. Leaving the Bash cap at its default. Claude Code then stops a foreground call after 10 minutes, and the lane runs up
    to 20.
32. No repository `AGENTS.md`. The final message of a review is stored as a file of the repository, and nothing makes it
    English.
33. The English rule only in the GSD prompt. GSD owns that prompt, and a GSD update can change it.
34. A rule in `.claude/CLAUDE.md` and the reconciliation skill run by hand, with no capability. Nothing reminds the
    orchestrator at ship time, so the step would be skipped as soon as it is not on the author's mind.
35. A `step` hook with `ref.skill`. GSD dispatches the skill as `gsd-<stem>`, the stem must be owned by the capability
    itself, and a project skill with a `gsd-` name is pruned by the GSD installer.
36. A global-scope install of the capability. It applies to every project on the machine, not only this repository.
37. A blocking gate that halts the ship until a reconciliation record exists. The author chose an advisory step.
38. Switching `features.global_learnings` on. It copies learnings out of the repository into a store that no pull request
    reviews.
39. Editing the memory at ship time, before the pull request merges. Knowledge would leave memory before `main` holds it.

## Decision Outcome

### Decision: the policy pins the whole file

This implements decision D-14.

- `governance/gsd-config-policy.json` is an exact copy of the accepted `.planning/config.json`.
- `checkGsdConfigPolicy` (`ConfigPolicyCheck`, plan 01-07, part of `check`) compares the two parsed documents.
  It ignores key order and whitespace. It fails on any added, removed or changed key, and it reports key paths
  only, never values, because a configuration file can hold credentials.
- The whole file is pinned rather than a list of keys. Keys added by a GSD update and keys written at runtime
  then become visible, reviewable diffs instead of silent drift.

### Changing the configuration deliberately

1. Change `.planning/config.json`, through GSD or by hand. The ask rules in `.claude/settings.json` (AIDEV-08)
   make the author confirm both routes: the rule for edits to the file and the rule for `config-set` calls. In an
   agent worktree the edit rule does not match and the edit hook of
   [ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md) does not ask at edit time. The `config-set` rule
   (path-independent) still asks, and the merge hook of ADR-0015 asks when the change is merged into the main checkout.
2. Make the same change to `governance/gsd-config-policy.json` in the same pull request.
   `checkGsdConfigPolicy` passes only when the two agree.
3. Both files are governed paths, so the pull request needs the `governance-approved` label for
   `governance-success` to pass ([ADR-0001](0001-workflow-permissions-and-required-checks.md)). Keep in mind the
   point of [ADR-0003](0003-governance-gate-trust-boundary.md): the gate runs from the pull request's own tree,
   so the label guards against accidental change and the maintainer's reading of the diff remains the control.
4. Record the reason for a non-obvious key in this ADR.

`workflow._auto_chain_active` is committed at `false` on purpose, for the reason given in
[the execute-phase gates decision](#decision-the-execute-phase-gates-run-the-gradle-build). A `true` value is still
never committed. Every other transient runtime key is still reset before committing, and is never copied into the
policy to make the check pass. The failure message of the check names the offending key path.

### Decision: the planner may search the web

`agent_tools` gives the `gsd-planner` agent the `WebSearch` tool, and no other agent gets it. The external
search-provider keys in the same file (`brave_search`, `firecrawl`, `exa_search`, `tavily_search`, `ref_search`,
`perplexity` and `jina`) stay `false`.

Why: the toolchain moves fast and a model's training data lags behind it, while the planner writes the facts
that executors act on. Phase 1 supplied the evidence:

- For review finding WR-01 (fixed by plan 01-17), the planner established that Gradle reads a Groovy build or
  settings script before the Kotlin one. That claim rested on a Gradle forum source at MEDIUM confidence, and the
  plan chose the action that is safe either way: governing a file that does not exist costs nothing.
- For review finding WR-07 (fixed by plan 01-19), the planner established Renovate's configuration search order
  and mise's configuration file names. Both sets of names became governed paths.

Risks:

- Web content, whether wrong, outdated or written to steer agents, can shape a plan.
- Query text leaves the machine. Queries therefore carry technical questions only, never secrets, tokens,
  credentials, personal data or private repository content.
- Each planning run costs extra tokens and time.

Mitigations:

- The plan checker (`workflow.plan_check`) reviews every plan before execution.
- Executors prove every result by running the build, the linters and the tests, so a wrong web fact fails a
  gate instead of shipping.
- Source grounding (`plan_review.source_grounding`, authority `grep`) checks the claims of a plan against the
  repository.
- Only the planner has the tool.
- The maintainer reviews the diff of every pull request ([ADR-0003](0003-governance-gate-trust-boundary.md)).

### Decision: GSD agents load skills through `agent_skills`

`agent_skills` maps a GSD agent to the skills GSD injects into that agent's context at every spawn. The author
approved the mapping below on 2026-11-23, after the skills survey of plan 02-05 (decision D-41). On 2026-11-25 the
author added the DCB skill for the planner, the executor, the phase researcher and the verifier. On 2026-11-30 the
author added the project's `verify-touched-modules` skill for the executor and the code fixer. On 2026-12-10 the
author removed `gradle-best-practices` from the planner. A project skill is referenced by its directory path. A plugin
skill is referenced as `global:<plugin>:<skill>`, and GSD emits it on the Claude runtime only.

| Agent                  | Skills                                                                                 | Reason                                                                                                                                                                                      |
| ---------------------- | -------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `gsd-planner`          | spike findings, DCB, `axoniq-app-dev` (Axon)                                           | Plans must reflect the proven Axon, DCB and build facts and conventions, and follow the DCB concepts and the Axon 5 and Axon Server DCB API map.                                            |
| `gsd-executor`         | spike findings, DCB, verify touched modules, `axoniq-app-dev`, `gradle-best-practices` | It writes the Kotlin and Axon code and the Gradle changes, and follows the DCB concepts and the Axon 5 and Axon Server DCB API map. It verifies every module it touched before each commit. |
| `gsd-phase-researcher` | spike findings, DCB, `axoniq-app-dev`                                                  | Research starts from verified facts, DCB theory and Axon 5 guidance.                                                                                                                        |
| `gsd-pattern-mapper`   | spike findings                                                                         | It maps new work to the patterns the spikes proved.                                                                                                                                         |
| `gsd-code-reviewer`    | spike findings, `gradle-best-practices`                                                | It reviews code and build files against the proven constraints and build practices.                                                                                                         |
| `gsd-code-fixer`       | verify touched modules                                                                 | It fixes review findings in Kotlin and Gradle files, and its own syntax check has no Kotlin row, so the skill supplies its evidence: the module `check`, the architecture suite and Qodana. |
| `gsd-verifier`         | spike findings, DCB                                                                    | It checks the result against verified requirements and constraints, and checks DCB semantics, for example that a consistency boundary is as narrow as the invariant allows.                 |

The spike findings skill is the project's own `spike-findings-axon5-dcb-courses`. The two plugin skills come from
the plugins approved in plan 02-05: `axoniq-app-dev` from `AxonIQ/agent-skills` at commit `59e7beb` and
`gradle-best-practices` from `gradle/gradle-skills` at commit `00b7790`. The `gradle-wrapper-upgrade` skill of
the Gradle plugin is deliberately not mapped: no agent needs it, because wrapper upgrades are not agent work.

The DCB skill is `dynamic-consistency-boundaries`, which Axoniq keeps in the Axon Framework repository but publishes
in no marketplace, so it is vendored at commit `f521585` under `.claude/skills/`
([ADR-0014](0014-claude-code-skills-and-mcp-servers.md); the full SHA lives in the skill's README). The pattern mapper
and the code reviewer do not get it: they work from the patterns and constraints the project has proven, which the
spike findings skill carries, while the DCB skill explains and designs consistency boundaries (its own scope
statement).

The verification skill is the project's own `verify-touched-modules` in `.claude/skills/`. On 2026-11-30 the phase 03
regression gate failed twice on a test fixture of `:contracts-kernel`, first in detekt on the `testFixtures` source
set and then in Qodana, because the code fixers had verified only targeted tests and Spotless. GSD has no
configuration key for the code fixer's verification command, so the skill gives the executor and the code fixer the
gate commands scoped to the modules they touch, and forbids marking work fixed or done on narrower evidence. It is
tracked as a narrow exception until the repository-local plugin of AIDEV-02 exists
([ADR-0014](0014-claude-code-skills-and-mcp-servers.md)).

The Kotlin backend skills of `Kotlin/kotlin-backend-agent-skills` are vendored at `fd0ed52` with project notes
([ADR-0014](0014-claude-code-skills-and-mcp-servers.md); the full SHA lives in the pin file). The two vendored skills,
`spring-context-di-reasoning` and `dependency-conflict-resolver`, are mapped to no agent: every agent finds them
through the project-skill manifest, and forcing them into every spawn would cost context for failures that rarely
occur. `gradle-best-practices` left the planner because it is an audit workflow that a planner does not run, while the
executor and the code reviewer keep it. The planner takes the build conventions it needs from the spike findings skill
and `.claude/CLAUDE.md`.

Caveats:

- Plugin skills are machine-specific. They resolve only where the plan 02-05 plugins are installed, which each
  contributor does once per clone at project scope (see "How skills are installed" in `docs/tooling.md`), because
  enabling a plugin in `.claude/settings.json` does not install it. `scripts/doctor.sh` warns while one is missing.
  Where they are not installed, the `global:` entries have no effect: GSD still tells the agent to load them, and the
  load finds no such skill. The project skills and the vendored DCB skill are tracked in the repository and always
  resolve.
- `axoniq-app-dev` targets Axon 5.2.x while the project pins a 5.4 release (the `axon` key of
  `gradle/libs.versions.toml`). Where the plugin guidance and the project disagree, the spike findings skill and the
  ADRs win.
- `dynamic-consistency-boundaries` targets the framework's main branch (5.5.0-SNAPSHOT at the pinned commit) while the
  project pins a 5.4 release. Where it and the project disagree, the spike findings skill and the ADRs win.
- The Kotlin backend skills are generic Spring guidance. Their project notes say where the ADRs win.
- The mapped skills enter every agent spawn, so the mapping is a trust boundary. It is limited to the project skills,
  the vendored skills and the approved plugins, and the whole-file policy pin makes any change a reviewed diff. A
  change of the vendored DCB text is a reviewed diff of a byte-identical copy of a pinned upstream commit, and a change
  of a Kotlin backend copy is a reviewed diff of a copy that differs from the pinned upstream blob only by its note
  ([ADR-0014](0014-claude-code-skills-and-mcp-servers.md)).

### Decision: the execute-phase gates run the Gradle build

Three keys in the `workflow` object tell GSD how to build and test this repository:

- `workflow.build_command` is `mise x -- ./gradlew assemble --console=plain`.
- `workflow.test_command` is
  `mise x -- ./gradlew build :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`.
- `workflow.test_gate_timeout` is `2700`, a number of seconds.

`/gsd-execute-phase` runs a build gate and a test gate after it merges each wave, and a regression gate before the
verifier.

Why: GSD 1.22.0 (`governance/gsd-version`) detects Xcode, Makefile, Justfile, Cargo, Go, Python and `package.json`
projects, and never Gradle. Without the keys, the post-merge gate skipped its build step and ran `true` as its test
command, and the regression gate ran `true` too. A wave whose plans each passed in their own worktree could therefore
merge into a tree that does not build. `mise x --` runs the tools pinned in `mise.toml`, as the pre-commit hook does,
and `--console=plain` keeps the gate log readable.

Qodana joins the gate (quick task 261126-pf1, [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md)). The
`qodana` CI job is required through `ci-success`, so without it a wave that adds a finding is caught only after the
push. `scripts/qodana.sh` analyses the committed HEAD, which after a wave merge is the merge commit, and it downloads
and verifies the pinned Axon Framework plugin before it starts the container. `&&` works because GSD runs the command
with `bash -c` and `normalize-test-command` returns it unchanged.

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

CI makes the same change in its `integration-test` and `compose-smoke` jobs, recorded in
[ADR-0010](0010-test-levels-as-jvm-test-suites.md).

The build-logic TestKit suite joins the test gate (quick task 261202-eop, author decision of 2026-12-02). The command
drops only the exclusion of the suite. `build` reaches the suite because `courses.root` makes the root `check` depend on
the `check` of the included `build-logic`, whose `check` depends on `functionalTestLanes`, which runs the suite in four
lanes ([ADR-0010](0010-test-levels-as-jvm-test-suites.md), second amendment of 2026-12-02). `--rerun` stays on
`:command-service:integrationTest` alone. Why now: the revisit trigger about the suite's speed fired. Since the
[ADR-0010](0010-test-levels-as-jvm-test-suites.md) amendment of 2026-12-02 the suite runs in four forks, locally 3
minutes 41 seconds with a cold TestKit home and 3 minutes 51 seconds with a warm one, and a wave that breaks a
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

`--rerun` is not extended to the suite (option 23): unlike the command service's suite, the fixtures race no server
whose timing lies outside the task inputs, and a forced run would add about 176 seconds to every gate. CI is unchanged:
the `functional-test` job, its four forks, its skip rule in `scripts/ci/functional-test-inputs.sh` and the `build` job's
exclusion of the suite stay as ADR-0010 records them. The gate checks the merged tree locally and the CI job checks the
pull request.

What the test gate covers: `build` runs `check`, and the `courses.test-suites` convention wires every JVM test suite
into `check`, including `integrationTest`. The root `check` also reaches the `check` of the included `build-logic` with
its TestKit suite, and `scripts/qodana.sh` then runs the `qodana` job. The test gate therefore covers CI's `build`,
`integration-test`, `functional-test` and `qodana` jobs together, except `checkDependencyLicences`, which CI's `build`
job names explicitly and `check` does not include.

The gate needs a running Docker-compatible engine, because the integration suites use Testcontainers and Qodana runs in
a container.

Cost: measured on Gradle 9.9.2 with unchanged inputs, the Gradle part of the gate took 6 seconds with every task cached
and 41 seconds with the re-run, so each gate costs about 35 seconds more. That is the price of one real execution of the
suite, plus a second pass of `koverXmlReport`, which depends on its results. The variants that cost less lose the
guarantee, as options 14 to 18 show.

Timeouts:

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
  committed test code that this change does not touch, and the command ended after 161 seconds in total, so the
  2700-second limit still fits with a wide margin.
- Measured on 2026-12-02, the configured command ran through `run-with-timeout` as the gates run it and exited 0 in 242
  seconds, with `:build-logic:functionalTest` up to date and Qodana included, so the 2700-second limit still fits. An
  earlier run that day, in a fresh executor worktree, executed the suite and finished the Gradle part in 6 minutes 3
  seconds. Its Qodana step then ran out of memory (exit 137) while two other agents' Qodana containers shared the Docker
  engine's memory, and the command ended after 1739 seconds, so concurrent Qodana runs, not the suite, bring a gate
  closest to the limit.

The pinned auto-chain flag: the gated `check` includes `checkGsdConfigPolicy`, and `/gsd-execute-phase` started
without `--auto` always runs `config-set` to set `workflow._auto_chain_active` to `false` before it reads the
configuration. Without the key in the file, that write appends it, the policy check then sees an added key, and the gate
fails on a change the author never made. The configuration and the policy therefore carry the key at `false`, at the
position where `config-set` appends it. The write then changes no byte, so the policy check in the gated build stays
green.

Known limit: a run started with `--auto`, or a plan or discuss run with `--chain`, sets the key to `true`, and the
policy check then fails until the key is reset to `false`. The author does not use those modes.

### Decision: the runtime and the model-ID mode are explicit

Two top-level keys are set: `runtime` is `"claude"` and `resolve_model_ids` is `false`. The author decided this on
2026-11-30.

Why: since GSD 1.23.0 (`governance/gsd-version`), the configuration loader fills a fixed list of keys that
`.planning/config.json` leaves unset from `~/.gsd/defaults.json`, one key at a time (`GLOBAL_DEFAULTS_RESOLUTION_KEYS`
in GSD's `config-loader.cjs`, GSD change #4071). `resolve_model_ids` is on the list, and GSD's installer writes `"omit"`
for it into that shared file whenever it installs GSD for a runtime without native model aliases (#1156); the installer
also stamps `runtime` there with the first runtime it installed. The author's machine held `"omit"` and `"opencode"`
from such an install. Doctor's `gsd-defaults` step flagged them and they are now removed, but any contributor machine
that installs GSD for another runtime gets them back.

The measurement of 2026-11-30: with a scratch GSD home (`GSD_HOME`) whose `defaults.json` held
`"resolve_model_ids": "omit"` and `"runtime": "opencode"`, `config-get resolve_model_ids` returned `omit` and
`config-get runtime` found no key before the change, and `false` and `claude` after it. A key the project sets is never
outranked by the global layer.

What the values mean:

- `false` is GSD's documented default. GSD passes Claude Code the tier aliases (`opus`, `sonnet`, `haiku`) that
  `model_profile` selects per agent, and Claude Code maps them to its current models.
- `claude` is the runtime this repository installs GSD for (`--claude --local`, `docs/tooling.md`). Its runtime
  descriptor declares `dispatch.isolation: harness-worktree`, which the isolated executor dispatches of
  `.claude/CLAUDE.md` ("Agent Git Workflow") rely on. The project key comes before the per-install marker wherever GSD
  resolves the runtime.

No behaviour change today: with a clean `~/.gsd/defaults.json` GSD already resolved both values, and `resolve-model`
returns `opus` for `gsd-planner`, `sonnet` for `gsd-executor` and `haiku` for `gsd-plan-checker` before and after.

The residual: the other keys of the merge list that this file leaves unset, for example `context_window` and
`response_language`, can still come from a machine's defaults. Since 2026-12-05 the file sets `model_overrides` and
`effort` (next section), so a machine's defaults for those keys no longer apply. `checkGsdConfigPolicy` compares the
two files only, so it cannot see an inherited value; doctor's `gsd-defaults` step (AIDEV-07) remains the guard and warns
while the shared file sets any key.

### Decision: the codebase mapper runs on opus at high effort

Two keys name the agent `gsd-codebase-mapper`: `model_overrides` sets it to `"opus"`, and `effort.agent_overrides`
sets it to `"high"`. The author decided this on 2026-12-05.

Why: `/gsd-map-codebase` writes the seven documents of `.planning/codebase/`, which `discuss-phase`, the planner and
the executors read as their picture of the code, and a wrong convention or a guessed data flow there misleads every
later plan. GSD ships the mapper with `effort: low` in its agent file and resolves it to `haiku` under the `adaptive`
profile. The first map of 2026-12-05, run with `sonnet` and that effort, stopped after five to nine tool calls per
agent: the architecture agent inferred the command path from package names, and the concerns agent read no backend
source. The map was discarded and run again with `opus` at `high`, and the second map traced the command path
through the actual classes and reported new, evidenced concerns.

How it reaches the agent: `model_overrides` is read per spawn. Claude Code's Agent tool has no per-spawn effort, so
GSD bakes effort into the `effort:` key of `.claude/agents/gsd-*.md` at install time; after a change to `effort`,
`gsd-tools effort sync --apply` rewrites the agent files, and a GSD update or reinstall must keep the override (check
this during the GSD update review in `docs/tooling.md`, section "GSD updates").

Cost: a full map runs four mapper agents on `opus`, a few minutes and a few hundred thousand tokens per run. Maps are
refreshed rarely, and the drift gate can remap only the paths that changed.

### Decision: Codex is the default cross-AI reviewer

Four keys under `review` are set: `default_reviewers` is `["codex"]`, `models.codex` is `"gpt-6.2-sol"`,
`effort.codex` is `"high"` and `context_window_tokens.codex` is `500000`. `review.parallel_lanes` and
`review.timeouts.codex` stay unset. The author decided on 2026-12-10 that Codex is the default reviewer and approved
sending planning artifacts and drafts to OpenAI through it.

Why: an independent model family should review the plans in `/gsd-review --phase N` and in
`/gsd-plan-review-convergence`. GSD skips the Claude lane when the host runtime is Claude (`SELF_CLI`, set from
`CLAUDE_CODE_ENTRYPOINT`), so a setup with Claude alone gives no cross-model review. `docs/tooling.md`, section
"Reviews", lists every review mechanism of the project.

- The model and the effort are pinned (author decision, 2026-12-10), so a review does not depend on the configuration
  of the machine that runs it, and the window below belongs to the model this file names. GSD passes
  `--model gpt-6.2-sol` and `-c model_reasoning_effort=high`. `codex exec --help` of codex-cli 0.175.0 marks `-c` as
  deprecated but has no dedicated effort option, so the lane uses it until Codex offers one. REVIEWS.md records the
  model with a `(reasoning=high)` suffix. A new model is a manual change of `models.codex` and the window together;
  Renovate does not track model names.
- The window. The lane assumes 272,000 tokens and refuses a prompt above 65% of it, never trimming it. The prompt holds
  the first 80 lines of PROJECT.md, the roadmap section of the phase and every PLAN, CONTEXT and RESEARCH file of the
  phase, plus REQUIREMENTS.md. Phase 3 measured 884,383 characters, about 221,000 tokens by GSD's estimate (characters
  divided by 4), which the default cap of 176,800 tokens would refuse. The model cache of the CLI
  (`~/.codex/models_cache.json`, fetched on 2026-12-10) gives gpt-6.2-sol a `context_window` of 500000, so the cap
  becomes 325,000 tokens.
- Parallel lanes and the timeout stay unset. One lane has nothing to run in parallel, and the lane floor of 20 minutes
  matches the workflow's own guidance.
- `.claude/settings.json` sets `env.BASH_MAX_TIMEOUT_MS` to `"1800000"` (30 minutes). Claude Code caps a foreground Bash
  call at 10 minutes by default, the lane runs up to 20, and the workflow says to raise the host cap through this
  variable. The author approved the value on 2026-12-10. The file is a governed path, so the edit and merge hooks of
  [ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md) and the `governance-approved` label cover it, and
  `checkClaudeAskRules` covers its ask rules.
- The root `AGENTS.md` holds two rules. Codex merges personal instructions from `~/.codex/AGENTS.md` into every run, and
  probe runs of GSD-shaped review prompts on 2026-12-10 did not reliably come back in English without a repository file.
  The first rule therefore says that the final message of `codex exec` is a repository file and is written in English; a
  project `AGENTS.md` with only that rule made four of four probe runs English, and a marker probe showed that
  `codex exec` loads a project `AGENTS.md` without project trust. The second rule tells Codex never to open, read,
  print or quote `.env` or any other git-ignored file that can hold secrets.
- What goes to OpenAI: the review prompt, which holds the planning files listed above, and every file that Codex reads
  while it checks claims. The author approved this on 2026-12-10. GSD's destination consent check (`egress_host_changed`)
  runs only for HTTP lanes and installed third-party reviewer capabilities, so it does not cover this first-party lane,
  which runs the local `codex` binary under the signed-in ChatGPT account. This ADR and ADR-0013 record the approval
  instead.
- The sandbox. `codex exec` runs in a read-only sandbox by default and the lane passes no sandbox option, so
  `~/.codex/config.toml` must not set a wider `sandbox_mode`. The read-only sandbox stops writes and network access of
  the commands that Codex runs, not reads.
- Residual risk, accepted by the author on 2026-12-10 after the question was put to them directly: Codex can open the
  git-ignored `.env`. The rule of `AGENTS.md` is honoured by the model, not enforced by the sandbox, and Codex 0.175 has
  no per-file read deny. No review prompt points at such files. The Platform token in `.env` is a development credential
  that can be rotated.
- The Codex CLI is a host tool, like Claude Code: Homebrew cask, `codex login`, not pinned in mise and never in CI.
  `scripts/doctor.sh` checks it on a developer machine while `review.default_reviewers` names codex. `docs/tooling.md`,
  section "Reviews", has the setup and the second-opinion command.

### Decision: knowledge is reconciled before a phase ships, through a project capability

**What.** Before a phase ships, the orchestrator runs the project skill `reconcile-knowledge`
(`.claude/skills/reconcile-knowledge/SKILL.md`). A project GSD capability delivers the call. Its source is
`governance/gsd-capabilities/reconcile-knowledge/capability.json`: one contribution for the `orchestrator` role at
`ship:pre`, an inline fragment that names the skill, no `when`, no configuration key and no gate. Its `engines.gsd` range
is `>=1.24.0 <1.25.0`. The range is capped on purpose: a GSD minor update then turns the hook into a deliberate review
item of the pin pull request, because the loop and contribution contract can change between releases. The skill extracts
the learnings of the phase, reviews the Claude Code memories created or changed since the last reconciliation, routes
each one, and asks the author to approve one table before anything changes.

**Why.** Procedures that live only in the memory of one machine are not reviewed, not shared and lost with the machine.
The author decided on 2026-12-10 to move them into the repository and to keep a recurring step that holds them there.
A short rule that nearly every session needs goes to `.claude/CLAUDE.md`. A long procedure for a rare situation becomes
a project skill. Memory keeps personal working style and facts about the author.

**Install model.** The capability is installed per clone and per worktree with `capability install --scope project`. Only
the source is committed, like the GSD pin. The bundle under `.gsd/capabilities/` and the ledger
`.gsd-capabilities.json` are ignored. GSD records the consent in `~/.gsd/consent.json`, bound to the content hash of the
bundle and to the path of the project, so a cloned repository cannot activate a capability by itself.

**Spike of 2026-12-10.** The decision rests on a run in a scratch project with a temporary `GSD_HOME`, with GSD 1.24.0:

- The install with `--scope project --yes` reported `installed`. It wrote only the ledger
  `.gsd-capabilities.json` and `.gsd/capabilities/reconcile-knowledge/capability.json` into the project, and the consent
  record into the temporary `GSD_HOME`.
- `capability list --scope project --json` showed one row with scope `project` and status `active`.
  `loop render-hooks ship:pre --raw` listed exactly one `contribution` into `orchestrator` from `reconcile-knowledge`,
  next to the first-party `security` gate. Its fragment was equal to the source.
- A second scratch project without an install had no entry. This is the silent miss of a fresh clone or a new
  worktree, which the doctor step and the skill's self-check cover.
- After the consent record was deleted, the row was `inactive` with the reason "no user consent record", and the hook was
  gone. A new install with `--yes` made it `active` again.
- After one character of the installed copy changed, the row was `inactive` again, so the consent is bound to the
  content. `capability update reconcile-knowledge --scope project --yes` replaced the bundle from the source and made it
  `active`. Without `--scope project`, `update` looks in the global scope and fails.
- After the source changed, the row stayed `active` with the old installed copy until `update` ran. The doctor step
  compares the files for that reason.
- The validator required a `runtimeCompat` object, as the first-party manifests have it. That was the only change to the
  draft manifest.
- The install does not make the installed bundle self-ignored: `.gsd/` has no ignore file of its own in a fresh
  checkout, so `.gitignore` names `/.gsd/` and `/.gsd-capabilities.json`.

**Controls.**

- Doctor's `gsd-capabilities` step warns, with the exact install, update or enable command, when a source is not
  installed, not active, different from its installed copy, outside the `engines.gsd` range of the installed GSD (the
  fix is to raise the range in the source and update, because an install is refused by the same range) or listed as
  active while `loop render-hooks` does not list its hook (a configuration toggle can turn the hook off without
  changing the list row). A list that is not an array of objects is a warning too, never an abort.
- The skill checks the install itself at ship time.
- `.claude/settings.json` asks before `capability install` and `capability update`, because both replace the bundle and
  record consent.
- The source lives under `governance/`, a governed path, so a change needs the `governance-approved` label.
- `.planning/config.json` is untouched, so `checkGsdConfigPolicy` is unaffected. `features.global_learnings` stays unset
  and therefore off, and `features.graduation` is unchanged. Graduation promotes recurring clusters across phases with
  its own approval, and this step does not repeat it.

**Record.** Each run appends one section to `.planning/knowledge-reconciliation.md`. The heading time of the last section
is the baseline of the next run. Memory edits follow only after the phase pull request merges.

### Consequences

- Every configuration change is a reviewed two-file pull request that carries the `governance-approved` label.
- A GSD update that adds keys fails `check` until the policy is updated deliberately.
- Planning runs cost more.
- Plans may cite web sources, and the executors' runs remain the proof.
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
- A codebase map costs several times more than with the shipped defaults, and a GSD update review must check that the
  mapper's effort override survives.
- `runtime` and `resolve_model_ids` no longer depend on the machine that runs GSD. The other keys GSD merges from
  `~/.gsd/defaults.json` still do, and only doctor's warning shows them.
- Every `/gsd-review` and convergence run sends planning artifacts to OpenAI and needs the Codex CLI on `PATH` with a
  ChatGPT login. Doctor warns when the CLI is missing.
- REVIEWS.md records the model with its effort suffix.
- A Bash call may run 30 minutes.
- Keeping Codex away from `.env` rests on the model following `AGENTS.md`.
- A clone or a worktree without the capability install skips the reconciliation silently at ship time. Only doctor's
  warning and the skill's self-check say so.
- A GSD minor update needs a bump of the `engines.gsd` range of the capability, or its hook disappears.
- Every phase ship costs an extraction and an approval round.

## More Information

### Recording later keys

Further non-obvious keys get a short section in this ADR, in the same pull request that changes the key. The
section states the decision, the reason and a revisit trigger. `model_profile`, `git.branching_strategy` and
`workflow.security_enforcement` are examples of keys that may need one. No decision is recorded for them now.

### When to revisit

- Web search: revisit when a plan proves to have been steered by wrong web content that no gate caught, when the
  plan checker or source grounding is switched off, when planning cost becomes a problem, or when a second
  maintainer or external contributors arrive (as in [ADR-0003](0003-governance-gate-trust-boundary.md)).
- The whole-file pin: revisit when transient keys keep failing the check. Decide then, as a policy change,
  whether to ignore them.
- Gate commands: revisit when a gate run approaches the 2700-second limit, when GSD gains a separate gate key for
  Qodana, when a gate times out, when CI's `build` or `integration-test` job changes the tasks it runs,
  when the build-logic TestKit suite proves flaky in a gate or slows waves noticeably (it joined the gate on
  2026-12-02, quick task 261202-eop), when another module gets its own Axon Server integration suite (add its path to
  the gate command, the policy and both CI jobs of [ADR-0010](0010-test-levels-as-jvm-test-suites.md)), when a
  component or unit test proves flaky, when a gate replays a cached pass of a test that is later found flaky, when a
  GSD release offers its own way to bypass the cache in gates, when a GSD update changes how the gates or `config-set`
  handle these keys (check this during the GSD update review in `docs/tooling.md`, section "GSD updates"), or when the
  author starts using `--auto` or `--chain`, which flips the pinned `workflow._auto_chain_active` flag.
- The verification skill: revisit when a GSD release adds a verification-command key or a Kotlin check for the code
  fixer, and when the repository-local plugin of AIDEV-02 lands in Phase 8, which takes the skill over.
- Explicit runtime and model-ID keys: revisit when the project runs GSD on a second runtime, when a GSD release changes
  the default of `resolve_model_ids` or the keys it merges from `~/.gsd/defaults.json` (check this during the GSD update
  review in `docs/tooling.md`, section "GSD updates"), or when a key this file leaves unset turns out to be inherited
  from a machine's defaults. Decide then, as a policy change, whether to set it too.
- The codebase mapper: revisit when a GSD release changes the mapper's default model or effort, when `effort sync`
  stops reaching the agent file, when a map at `high` still infers instead of reading, or when the cost of a full map
  becomes a problem.
- The default reviewer: revisit when a newer Codex model is available (change `models.codex` and read its
  `context_window` again), when Codex adds a dedicated effort option or drops `-c`, when a GSD release changes the
  Codex lane (default effort, window, timeout or arguments; check this during the GSD update review in
  `docs/tooling.md`, section "GSD updates"), when GSD gains a project-level language or instruction key for
  reviewer prompts (then the English rule of `AGENTS.md` may go), when a Codex release adds a per-file read deny to its
  sandbox or configuration (then enforce the `.env` rule there), when Claude Code raises its default Bash cap, when a
  second maintainer prefers another reviewer, and when a GSD install for the Codex runtime would write its own
  `AGENTS.md`.
- Knowledge reconciliation: revisit when a GSD release changes the capability or loop contract (check this during the
  GSD update review in `docs/tooling.md`, section "GSD updates"), when the orchestrator skips a reconciliation despite
  the contribution (that would argue for the blocking gate), and when a second maintainer arrives.
