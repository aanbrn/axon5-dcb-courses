---
status: "accepted"
date: "2026-12-29"
decision-makers: ["repository author (decision D-14 and the planner web-search setting)"]
---

# ADR-0004: One pinned configuration file wires the GSD agents

## Context and Problem Statement

GSD reads `.planning/config.json` in every workflow, so a changed key changes how later phases are planned,
executed and verified. GSD also writes keys at runtime through `config-set`, for example
`workflow._auto_chain_active` while it chains phases automatically (Phase 1 research, finding 8), and a GSD
update can add keys. Since GSD 1.23.0, a key the file leaves unset can also come from the machine-wide
`~/.gsd/defaults.json`.

Requirement AIDEV-05 asks for the project settings to be enforced as policy: a check must fail on any deviation
until the policy itself is changed deliberately.

The file also gives the agents that GSD starts their runtime, their skills and tools, and some of them a model and an
effort. This ADR decides that the file is pinned as a whole and what it gives the agents. The pin also covers two groups
of keys that change for other reasons and have records of their own: the gates of `/gsd-execute-phase`
([ADR-0054](0054-gsd-execute-phase-gates-run-gradle-and-qodana.md)) and the cross-AI reviewer
([ADR-0055](0055-codex-as-the-default-cross-ai-reviewer.md)).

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
5. Leaving both keys unset and relying on a clean `~/.gsd/defaults.json` on every machine, guarded only by doctor's
   `gsd-defaults` warning. The warning is local and advisory, and `checkGsdConfigPolicy` reads the project file alone,
   so an inherited value never shows up in a diff.
6. `resolve_model_ids: "omit"`, the value GSD's installer writes into the shared file for runtimes without native
   model aliases. On Claude Code it also yields the tier alias, but elsewhere it yields another runtime's tier map or
   an empty string, so the agent model would depend on where GSD runs instead of on this file.
7. `resolve_model_ids: true`. It maps the tier aliases to the full Claude model IDs in GSD's own catalogue, so the
   model an agent gets would follow the GSD release instead of Claude Code's mapping of the aliases.
8. Leaving `runtime` to GSD's inference from the per-install marker. It resolves to Claude Code today, but only as a
   property of the installation; the 1.23.0 loader leaves `runtime` out of its per-key merge, yet the install-time
   model resolver of the OpenCode and Kilo agent converters still falls back to the shared file.
9. Refreshing the codebase map rarely, the cadence stated with the mapper decision until 2026-12-17. Discuss-phase and
   the planner then read a map that misses recent code, and the hand edits made between remaps became copies of rules
   that other artifacts own.
10. A step of the orchestrating session that converts restated rules after each remap. It cleans up after the
    generation instead of preventing the copies, and it depends on the session remembering the step.
11. Accepting the codebase map as a generated summary that names its owners. The copies stay and drift whenever an owner
    changes.
12. Leaving the plan checker to the `adaptive` profile, which resolves it to `haiku` at effort `low`. Its findings
    there were often wrong ([UP-0031](../upstream/0031-gsd-plan-checker-tracer-task-type.md) records one that recurs),
    and every quick task and every batch item now pays for its checks.
13. `opus`, the tier of the planner, for the plan checker. It compares a plan with its sources up to twice per quick
    task, so `opus` would multiply the cost of every quick task without a measured need.

## Decision Outcome

### Decision: the policy pins the whole file

This implements decision D-14.

- `governance/gsd-config-policy.json` is an exact copy of the accepted `.planning/config.json`.
- `checkGsdConfigPolicy` (`ConfigPolicyCheck`, plan 01-07, part of `check`) compares the two parsed documents.
  It ignores key order and whitespace. It fails on any added, removed or changed key, and it reports key paths
  only, never values, because a configuration file can hold credentials.
- The whole file is pinned rather than a list of keys. Keys added by a GSD update and keys written at runtime
  then become visible, reviewable diffs instead of silent drift.
- The reason for every non-obvious key is recorded in this ADR, or in ADR-0054 for a gate key and in ADR-0055 for a
  reviewer key. `model_profile`, `git.branching_strategy` and `workflow.security_enforcement` are examples of keys that
  may need one; none has a recorded reason now.
- A key that GSD writes at runtime is reset before committing and is never copied into the policy to make the check
  pass, and the failure message of the check names the offending key path. `workflow._auto_chain_active` is the one
  exception: it is committed at `false` for the reason given in
  [ADR-0054](0054-gsd-execute-phase-gates-run-gradle-and-qodana.md#the-pinned-auto-chain-flag), and a `true` value is
  never committed.
- Both files are governed paths. The author confirms a change of either through the ask rules of AIDEV-08 in
  `.claude/settings.json` and the hooks of [ADR-0015](0015-governance-hooks-for-worktrees-and-merges.md), and the pull
  request needs the `governance-approved` label for `governance-success` to pass
  ([ADR-0001](0001-workflow-permissions-and-required-checks.md)). The gate runs from the pull request's own tree, so
  the label guards against accidental change and the maintainer's reading of the diff remains the control
  ([ADR-0003](0003-governance-gate-trust-boundary.md)).

To change the configuration, ask Claude Code for the change. The session follows the steps in the orchestrate GSD
skill, asks the author to confirm the change and ships it in a pull request that waits for the author's
`governance-approved` label.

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
author added the project's `verify-before-commit` skill for the executor and the code fixer. On 2026-12-10 the
author removed `gradle-best-practices` from the planner. On 2026-12-12 the author added the project's
`writing-for-readers` skill for the executor and the doc writer. On 2026-12-17 the author added the project's
`write-codebase-map` skill for the codebase mapper. On 2026-12-21 the author added the project's
`verify-before-commit` skill for the debugger, after the mapping review of quick task 261221-tz3. On 2026-12-22 the
author added the project's `triage-ci-failures` skill for the debugger, through quick task 261222-d53, which split it
out of `orchestrate-gsd`. A project skill is referenced by its directory path. A plugin skill is referenced as `global:<plugin>:<skill>`, and GSD emits it on the
Claude runtime only.

| Agent                  | Skills                                                                                                    | Reason                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| ---------------------- | --------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `gsd-planner`          | spike findings, DCB, `axoniq-app-dev` (Axon)                                                              | Plans must reflect the proven Axon, DCB and build facts and conventions, and follow the DCB concepts and the Axon 5 and Axon Server DCB API map.                                                                                                                                                                                                                                                                                                            |
| `gsd-executor`         | spike findings, DCB, verify before commit, writing for readers, `axoniq-app-dev`, `gradle-best-practices` | It writes the Kotlin and Axon code and the Gradle changes, and follows the DCB concepts and the Axon 5 and Axon Server DCB API map. It verifies every module it touched before each commit. It also writes the ADRs, documentation pages and other texts that people read.                                                                                                                                                                                  |
| `gsd-phase-researcher` | spike findings, DCB, `axoniq-app-dev`                                                                     | Research starts from verified facts, DCB theory and Axon 5 guidance.                                                                                                                                                                                                                                                                                                                                                                                        |
| `gsd-pattern-mapper`   | spike findings                                                                                            | It maps new work to the patterns the spikes proved.                                                                                                                                                                                                                                                                                                                                                                                                         |
| `gsd-code-reviewer`    | spike findings, `gradle-best-practices`                                                                   | It reviews code and build files against the proven constraints and build practices.                                                                                                                                                                                                                                                                                                                                                                         |
| `gsd-code-fixer`       | verify before commit                                                                                      | It fixes review findings in Kotlin and Gradle files, and its own syntax check has no Kotlin row, so the skill supplies its evidence: the module `check`, the architecture suite and Qodana.                                                                                                                                                                                                                                                                 |
| `gsd-debugger`         | verify before commit, triage CI failures                                                                  | It commits the fix of the bug it diagnosed, like the code fixer, and its own fix check runs the signals of that bug, so the skill supplies the module `check`, the architecture suite and Qodana before the commit. Three debug sessions of this repository started from a failed CI run, and the first gave a flake verdict that only a re-run of the job on the same commit later confirmed (plan 02-30), so it also loads the triage of a failed CI run. |
| `gsd-verifier`         | spike findings, DCB                                                                                       | It checks the result against verified requirements and constraints, and checks DCB semantics, for example that a consistency boundary is as narrow as the invariant allows.                                                                                                                                                                                                                                                                                 |
| `gsd-doc-writer`       | writing for readers                                                                                       | It writes and updates the documentation pages that people read.                                                                                                                                                                                                                                                                                                                                                                                             |
| `gsd-codebase-mapper`  | write codebase map                                                                                        | It regenerates the codebase map at the start of every phase, and a regeneration without the skill brought back copies of rules that other artifacts own and dropped the lines that were routed by hand.                                                                                                                                                                                                                                                     |

The spike findings skill is the project's own `spike-findings-axon5-dcb-courses`. The two plugin skills come from the
plugins approved in plan 02-05: `axoniq-app-dev` from `AxonIQ/agent-skills` and `gradle-best-practices` from
`gradle/gradle-skills`, at the commits that `extraKnownMarketplaces` of `.claude/settings.json` pins. The
`gradle-wrapper-upgrade` skill of the Gradle plugin is deliberately not mapped: no agent needs it, because wrapper
upgrades are not agent work.

The DCB skill is `dynamic-consistency-boundaries`, which Axoniq keeps in the Axon Framework repository but publishes
in no marketplace, so it is vendored under `.claude/skills/`, at the commit that the skill's README names
([ADR-0014](0014-claude-code-skills-and-mcp-servers.md)). The pattern mapper
and the code reviewer do not get it: they work from the patterns and constraints the project has proven, which the
spike findings skill carries, while the DCB skill explains and designs consistency boundaries (its own scope
statement).

The verification skill is the project's own `verify-before-commit` in `.claude/skills/`. On 2026-11-30 the phase 03
regression gate failed twice on a test fixture of `:contracts-kernel`, first in detekt on the `testFixtures` source
set and then in Qodana, because the code fixers had verified only targeted tests and Spotless. GSD has no
configuration key for the code fixer's verification command, so the skill gives the executor and the code fixer the
gate commands scoped to the modules they touch, and forbids marking work fixed or done on narrower evidence. It is
tracked as a narrow exception until the repository-local plugin of AIDEV-02 exists
([ADR-0043](0043-project-skills-in-claude-skills-until-the-plugin-exists.md)).

The Kotlin backend skills of `Kotlin/kotlin-backend-agent-skills` are vendored with project notes, at the commit that
their pin file names ([ADR-0014](0014-claude-code-skills-and-mcp-servers.md)). The two vendored skills,
`spring-context-di-reasoning` and `dependency-conflict-resolver`, are mapped to no agent, and
`governance/unmapped-skills.txt` gives the reason. `gradle-best-practices` left the planner because it is an audit
workflow that a planner does not run, while the executor and the code reviewer keep it. The planner takes the build
conventions it needs from the spike findings skill and `.claude/CLAUDE.md`.

Every skill that git tracks under `.claude/skills/` is mapped in this table or listed in
`governance/unmapped-skills.txt`, which gives the reason that no agent loads each skill it lists. The `skill-mapping`
step of `scripts/lint.sh` fails when a tracked skill is neither, and when a list entry names no tracked skill, names a
mapped one or has no reason, so adding a skill forces the choice. Before 2026-12-21 nothing asked the question, and
`writing-for-readers` reached no agent until the author asked (the todo of 2026-12-12). The `global:` plugin skills
are outside the list.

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
  descriptor declares `dispatch.isolation: harness-worktree`, which the isolated executor dispatches of the
  `orchestrate-gsd` skill ("Executor worktrees") rely on. The project key comes before the per-install marker wherever
  GSD resolves the runtime.

This reports the measurement of 2026-11-30. With a clean `~/.gsd/defaults.json` GSD already resolved both values, and
`resolve-model` returned `opus` for `gsd-planner`, `sonnet` for `gsd-executor` and `haiku` for `gsd-plan-checker` before
and after. [The plan checker decision](#decision-the-plan-checker-runs-on-sonnet) changed the last value later.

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
GSD bakes effort into the `effort:` key of `.claude/agents/gsd-*.md` at install time, so a change to `effort` reaches
the agent only when the agent files are synced again. A GSD update or reinstall must keep the override.

Cost: a full map runs four mapper agents on `opus`, a few minutes and a few hundred thousand tokens per run. The author
decided on 2026-12-17 that the map is regenerated with `/gsd-map-codebase` at the start of every phase, after the
previous phase merges and before `/gsd-discuss-phase`, so this cost recurs once per phase, and the author accepted it.
The reasons: the readers named under Why take the map as their picture of the code, a phase adds code that the map does
not know yet (Phase 4 adds services), and hand edits of the map between remaps produced copies of rules that other
artifacts own. A regenerated document keeps its citations and the lines routed by hand through the
`write-codebase-map` skill of the `agent_skills` table above.

### Decision: the plan checker runs on sonnet

One key names the agent `gsd-plan-checker`: `model_overrides` sets it to `"sonnet"`. Claude Code proposed it on
2026-12-19, when the author made `--validate` the rule for every quick task and batch, and the author approved it the
same day.

Why: the plan checker compares a plan with its sources before anything runs. It used to check phase plans only. Since
the `--validate` rule it also checks every quick task and every batch item, up to twice per task, when a revision
follows its findings. Under the `adaptive` profile it ran on `haiku` at effort `low`, and its findings there were often
wrong: each wrong finding cost a revision round or a Force proceed. `sonnet` is the tier that the `adaptive` profile
already gives the executor and the verifier. Options 12 and 13 record the alternatives.

How it reaches the agent: `model_overrides` is read per spawn, as
[the codebase mapper decision](#decision-the-codebase-mapper-runs-on-opus-at-high-effort) says, so the override covers
every spawn of the checker, the plans of a phase included. Its effort stays as GSD ships it in the agent file, so no
`effort` key is set and no sync is needed.

The measurement of 2026-12-20: `resolve-model` for `gsd-plan-checker` returned `haiku` before the change and `sonnet`
after it, and the mapper still resolved to `opus`.

Cost: a check costs more than on `haiku`. The author accepted this with the `--validate` rule.

### Consequences

- Every configuration change is a reviewed two-file pull request that carries the `governance-approved` label.
- Adding a tracked skill always changes a governed file, the mapping or `governance/unmapped-skills.txt`, so its pull
  request needs the `governance-approved` label.
- A GSD update that adds keys fails `check` until the policy is updated deliberately.
- Planning runs cost more.
- Plans may cite web sources, and the executors' runs remain the proof.
- A codebase map costs several times more than with the shipped defaults, it is regenerated at the start of every phase,
  so the cost recurs once per phase, and the mapper's effort override has to survive every GSD update. Every mapper
  spawn loads the `write-codebase-map` skill.
- Plan checks cost more per run, in every phase plan and every quick task, because the checker runs on `sonnet`.
- `runtime` and `resolve_model_ids` no longer depend on the machine that runs GSD. The other keys GSD merges from
  `~/.gsd/defaults.json` still do, and only doctor's warning shows them.

## More Information

- Updated on 2026-12-16 (recorded by quick task 261216-anp): the decision that knowledge is reconciled before a phase
  ships moved, with its rejected options, consequences and revisit trigger, to
  [ADR-0032](0032-knowledge-reconciliation-before-a-phase-ships.md), because it pins no key of `.planning/config.json`
  (ADR-0029, rule 1). No decision that stays here changed.
- Updated on 2026-12-17 (recorded by quick task 261217-kf6): the `agent_skills` decision now names the addition of
  `writing-for-readers` for the executor and the doc writer, which the author made on 2026-12-12 and which
  `.planning/config.json` and `governance/gsd-config-policy.json` have held since quick batch 261212-hgf. The list stays
  here because each row gives the reason an agent gets its skills, which the configuration cannot hold. No other
  decision changed.
- Updated on 2026-12-18 (recorded by quick task 261217-key): the author decided on 2026-12-17 that the codebase map is
  regenerated at the start of every phase, which replaced the earlier cadence statement of the mapper decision. The
  mapper loads the project's `codebase-map-citations` skill through `agent_skills`, so a regenerated document keeps its
  citations and the lines routed by hand, and options 9 to 11 record what the author weighed. No other decision
  changed.
- Updated on 2026-12-19 (recorded by quick task 261219-gtm): the steps of a configuration change moved to the
  orchestrate GSD skill, because an ADR holds the decision and a skill the procedure that carries it out (ADR-0048).
  They were the numbered steps of a deliberate change, the rule for keys recorded later and the sync step of the agent
  files in the codebase mapper decision. The decisions those texts held now stand in the policy decision: the reason
  for every non-obvious key is recorded here, a key that GSD writes at runtime is never committed or copied into the
  policy, and both files are governed paths. No decision changed.
- Updated on 2026-12-20 (recorded by quick task 261220-ovo): Claude Code proposed on 2026-12-19, and the author approved
  the same day, that the plan checker runs on `sonnet` through `model_overrides`, which the new decision "the plan
  checker runs on sonnet" records with options 12 and 13, the consequence about the cost of the checks and the revisit
  trigger "The plan checker". On 2026-12-20 `resolve-model` for `gsd-plan-checker` returned `haiku` before the change
  and `sonnet` after it, and the decision about the runtime and the model-ID mode now says that its own `resolve-model`
  results are those of 2026-11-30. No other decision changed.
- Updated on 2026-12-21 (recorded by quick task 261221-f3l): the verification skill of the executor and the code fixer
  is named `verify-before-commit`, after the author renamed it from `verify-touched-modules` on 2026-12-20 (ADR-0043).
  `.planning/config.json` and `governance/gsd-config-policy.json` name its new directory. No decision changed.
- Updated on 2026-12-21 (recorded by quick task 261221-tz3): the `agent_skills` decision now owns the rule that every
  tracked skill is mapped in its table or listed in `governance/unmapped-skills.txt`, and the `skill-mapping` step of
  `scripts/lint.sh` checks it. The author's mapping review of the same day added the `gsd-debugger` row, and the reason
  why the two vendored Kotlin backend skills are mapped to no agent moved into the list (ADR-0029, rule 2). No other
  decision changed.
- Updated on 2026-12-21 (recorded by quick task 261221-vds): the skill of the codebase mapper is named
  `write-codebase-map`, after the author renamed it from `codebase-map-citations` on 2026-12-20 (ADR-0043).
  `.planning/config.json` and `governance/gsd-config-policy.json` name its new directory. No decision changed.
- Updated on 2026-12-22 (recorded by quick task 261222-d53): the debugger also loads the project's
  `triage-ci-failures` skill, which took the triage of a failed CI run out of the `orchestrate-gsd` skill (ADR-0043).
  `.planning/config.json` and `governance/gsd-config-policy.json` name it. No other decision changed.
- Updated on 2026-12-29 (quick task 261229-o5l): no decision changed. Two decisions that this ADR also held moved to
  records of their own, with their rejected options, consequences, notes and revisit triggers, because they do not
  change with the wiring of the agents (ADR-0029, rule 1). Each new record supersedes its part of this ADR:
  - the execute-phase gates, to [ADR-0054](0054-gsd-execute-phase-gates-run-gradle-and-qodana.md);
  - the cross-AI reviewer, to [ADR-0055](0055-codex-as-the-default-cross-ai-reviewer.md).

  The pin of the whole file stays, because it is what makes every change of the wiring a reviewed one. The title names
  the decisions that stay, and the options are numbered anew. The commits of the vendored and plugin skills are named by
  the file that pins them (ADR-0029, rule 2), and the steps of the GSD update review left the text, because the project
  skill `update-dependencies` holds them (ADR-0048).

### When to revisit

- Web search: revisit when a plan proves to have been steered by wrong web content that no gate caught, when the
  plan checker or source grounding is switched off, when planning cost becomes a problem, or when a second
  maintainer or external contributors arrive (as in [ADR-0003](0003-governance-gate-trust-boundary.md)).
- The whole-file pin: revisit when transient keys keep failing the check. Decide then, as a policy change,
  whether to ignore them.
- The verification skill: revisit when a GSD release adds a verification-command key or a Kotlin check for the code
  fixer, and when the repository-local plugin of AIDEV-02 lands in Phase 8, which takes the skill over (ADR-0043).
- Explicit runtime and model-ID keys: revisit when the project runs GSD on a second runtime, when a GSD release changes
  the default of `resolve_model_ids` or the keys it merges from `~/.gsd/defaults.json`, or when a key this file leaves
  unset turns out to be inherited from a machine's defaults. Decide then, as a policy change, whether to set it too.
- The codebase mapper: revisit when a GSD release changes the mapper's default model or effort, when `effort sync`
  stops reaching the agent file, when a map at `high` still infers instead of reading, when the cost of a full map per
  phase becomes a problem, when a remap still brings back copies of owned rules although the mappers load the skill, or
  when GSD offers its own way to instruct the mappers or to regenerate a document from its committed version.
- The plan checker: revisit when a GSD release changes the checker's default model or effort under `adaptive`, when its
  findings on `sonnet` are still mostly wrong (then weigh option 13), or when the cost of the checks becomes a problem.
