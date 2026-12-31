---
status: "accepted"
date: "2026-12-25"
decision-makers: ["repository author"]
---

# ADR-0014: Claude Code skills and MCP servers are pinned, individually approved and never auto-updated

## Context and Problem Statement

The project is developed with Claude Code and GSD, and the agents benefit from vetted skills (Axon, Gradle) and from MCP
servers for library documentation (Context7) and browser checks (Playwright). A skill is an instruction that an agent
follows, and an MCP server is a program that an agent can call, so both are an input to code changes and a supply chain
surface (AIDEV-01, AIDEV-03, AIDEV-04).

Four questions came up in Phase 2:

- Which files under `.claude/` are tracked, given that GSD generates a spike-findings skill at a fixed path?
- How are third-party skills admitted, pinned and updated?
- How are the MCP servers installed, started and kept free of secrets?
- Who may change which version, and how does an update arrive?

## Decision Drivers

- Third-party skills and servers are untrusted input until a human has reviewed that exact content.
- A version must have one source and an update must be a reviewable pull request, never a silent change.
- No secret in a tracked file, and no pre-approved server.
- The project's own skills stay in a repository-local plugin outside `.claude/` (AIDEV-02, Phase 8).

## Considered Options

- Track `.claude/skills/spike-findings-*/` as a narrow exception (chosen), versus moving the findings into the plugin, versus
  tracking all own skills in `.claude/skills`.
- Survey every stack area and install only what Phases 2 to 4 need (chosen), versus install every candidate now.
- Skills only as marketplace plugins pinned by full commit SHA (chosen), versus copying skills into `.claude/`.
- Vendoring a skill that no marketplace publishes as a byte-identical copy in `.claude/skills/` at a pinned commit (chosen
  on 2026-11-25 for `dynamic-consistency-boundaries`), versus waiting until Axoniq publishes it, versus moving it into the
  repository-local plugin of Phase 8 (AIDEV-02).
- Vendoring the two skills of `Kotlin/kotlin-backend-agent-skills` that passed the review, each with one marked project
  note in its `SKILL.md` (chosen on 2026-12-10), versus byte-identical copies with the cautions only in
  `docs/tooling.md`, versus not adopting them.
- MCP servers as exact-version mise `npm:` tools (chosen), versus `npx` with an exact version and a Renovate regex manager.
- GSD `agent_skills` filled in Phase 2 after the survey (chosen), versus deferred.

## Decision Outcome

Chosen option: "pinned marketplace plugins and mise-installed MCP servers, each approved by the author", because it keeps
every version in one reviewed place and every admission a human decision.

### Tracked files (D-39, amending AIDEV-03)

`.gitignore` ignores everything under `.claude/` except `settings.json`, `CLAUDE.md` and narrow exceptions under
`.claude/skills/`: the spike-findings skill (`.claude/skills/spike-findings-*/`), the vendored skills below and the
project skills that ADR-0043 admits until the repository-local plugin of AIDEV-02 exists. These exceptions are the one
list of the tracked `.claude/` files, and the `claude-tracking` step of `scripts/lint.sh` checks the tree against them.
The spike-findings skill is one of the narrow exceptions, because it is a GSD-generated artifact at the path the GSD wrap-up
expects and appends to. The GSD installation and `settings.local.json` stay ignored. Claude Code documents only
`.claude/skills/` for project skills, and the GSD wrap-up path is hard-coded, so neither moving the findings nor `.agents/skills`
was an option.

### Skills (D-40, AIDEV-01)

- **Survey, then install what is needed.** The survey covers Axon, Kotlin, Gradle, Spring Boot, Playwright, React and shadcn,
  Feature-Sliced Design, GitHub Actions and Paketo, and the section Survey holds its verdict on every candidate, judged
  on the Review criteria below. Only the plugins needed in Phases 2 to 4 are installed: `axoniq-app-development` (Axon) and
  `gradle-skills` (Gradle). `axoniq-framework-contribution` joined them on 2026-12-25, because the project contributes to
  Axon Framework. The survey rejected the Kotlin skills as not applicable (JPA and Android, and a bundled unpinned remote
  MCP server), deferred the Spring Boot plugin until it can be pinned by commit (it installs from a CDN URL, downloads and
  runs a language server and ships hooks), and deferred the Playwright, React and FSD skills to their phases.
- **Only as marketplace plugins, pinned by SHA.** A marketplace is registered under `extraKnownMarketplaces` in
  `.claude/settings.json` with `ref` set to a full 40-character commit SHA, and the plugin is enabled under `enabledPlugins`.
  A branch, a tag or `latest` is never a `ref`, no plugin is copied into `.claude/`, and no `autoUpdate` key is written: an
  update is a pull request that changes the SHA after the new content was reviewed. The author approved the first two plugins
  individually on 2026-11-23 at the commits `59e7beb` (`axoniq-app-development`) and `00b7790` (`gradle-skills`, the commit of
  its tag 1.1.0, kept although the default branch is four commits ahead), and `axoniq-framework-contribution` on 2026-12-25
  at the same commit `59e7beb` of the Axoniq marketplace. The SHAs live only in `.claude/settings.json`.
- **Claude Code itself.** Pinning a marketplace by commit needs Claude Code 2.1.324 or newer. The stable release channel lagged
  at 2.1.323, so the installation moved to the `claude-code@latest` Homebrew cask, and `scripts/doctor.sh` enforces the minimum.
- **`agent_skills` (D-41).** The GSD mapping of skills to agents was proposed after the survey and approved by the author as
  the option `project-and-plugins`. It is pinned in `.planning/config.json` and `governance/gsd-config-policy.json` together
  and is recorded in ADR-0004, which is not repeated here.

### Review criteria

Every candidate is judged on the same points:

1. Owner and licence.
2. Markdown-only content: no hooks, scripts, MCP or LSP configuration, and no downloads at run time.
3. Pinned by full commit SHA.
4. No auto-update.
5. What it can read or run, once enabled.
6. Explicit author approval, recorded in the pull request.

A candidate that passes those six points is then selected by these criteria:

7. Search catalogues, official vendor repositories, GitHub and marketplaces thoroughly, and read a candidate at its
   source, not from a listing.
8. State for each candidate what it adds beyond the model's own knowledge.
9. Default to reject.
10. Prefer one strong skill over several that overlap.
11. Propose replacing an installed skill when a better one exists.
12. Re-select the skill set at the start of every phase.

Four more criteria cover cases that the points above leave open:

13. Reject a skill that needs a project note overriding most of it. The `transaction-consistency-designer` verdict
    under [Kotlin backend skills](#kotlin-backend-skills) is the precedent.
14. Count every skill that a plugin loads, because a plugin cannot be enabled for one skill alone.
15. A candidate that forbids a term the project uses, such as "boundary" in the DCB consistency boundary, needs a
    project note or is rejected.
16. Judge a candidate by whether it changes what the agent proposes. An A/B trial measures that against a checklist,
    and the author confirms the result ([ADR-0044](0044-findings-by-meaning-and-clarity-by-the-author.md)).

The output of a third-party skill can be wrong and still has to pass every quality gate.

### Vendored skill (author decision of 2026-11-25, amending AIDEV-01 and AIDEV-03)

- **What.** The `dynamic-consistency-boundaries` skill of `AxonIQ/AxonFramework`, added upstream on 2026-06-16, is copied
  byte for byte at commit `f521585` (the full SHA is in the README beside the copy). The author approved it on 2026-11-25
  against the review criteria: official Axoniq repository, Apache-2.0, Markdown only.
- **Why.** No marketplace publishes it, so the plugin rule of D-40 cannot admit it. Phase 3 designs DCB decisions now.
  Claude Code loads project skills only from `.claude/skills/`, and the repository-local plugin of AIDEV-02 is for the
  project's own skills and arrives in Phase 8.
- **Amendment.** AIDEV-01 says that third-party skills are installed as marketplace plugins with nothing copied into
  `.claude/`, and AIDEV-03 limits the tracked `.claude/` files. Both now allow this one vendored skill.
- **Controls.** The copy is never edited and sits outside the formatters. Its README is the one place of the pin and holds
  the verify steps, and the update-dependencies skill holds the update steps. The `.gitignore` exception names exactly
  this directory, and the `claude-tracking` step of `scripts/lint.sh` fails on any file there that git does not track.
  `REUSE.toml` resolves the copies to
  Apache-2.0 with the Axoniq copyright, and `NOTICE` names them. The `agent_skills` mapping is pinned by the whole-file
  policy of ADR-0004.
- **Updates.** No Renovate manager tracks the vendored skill. A custom manager could change only the commit in the
  README, because copying the new files needs post-upgrade commands, which Renovate runs only where its operator allows
  them, so its pull request would leave the pin and the content disagreeing. A tracker of the framework's main branch
  would also propose nearly every framework commit, although the skill has changed in one commit so far. The marketplace
  plugin pins are updated by hand for the same reason of review. The update is by hand, with the steps and the cadence
  of the update-dependencies skill.
- **Caveat.** The skill targets the framework's main branch (5.5.0-SNAPSHOT at the pinned commit), while the project
  pins a 5.4 release (the `axon` key of `gradle/libs.versions.toml`). The spike findings skill and the ADRs win where
  they disagree.
- **Exit.** Once a marketplace publishes the skill, a pinned plugin replaces the copy and both exceptions go.

### Vendored Kotlin backend skills (author decision of 2026-12-10, amending AIDEV-01 and AIDEV-03)

- **What.** Two skills of `Kotlin/kotlin-backend-agent-skills` (MIT), `spring-context-di-reasoning` and
  `dependency-conflict-resolver`, at commit `fd0ed52`. The full SHA and the blob id of each skill are in the pin file
  `config/agent-skills/kotlin-backend-agent-skills.properties`. This is a different repository from the
  `Kotlin/kotlin-agent-skills` that the survey rejected.
- **Why.** No marketplace publishes them: the repository has no `.claude-plugin/` directory, so the plugin rule of D-40
  cannot admit them. Phase 4 adds a second Spring Boot service and puts JDBC, the PostgreSQL driver and Flyway on the
  classpath. `spring-context-di-reasoning` diagnoses startup failures of the Spring context, including the
  `proxyBeanMethods = false` trap that the project's configuration classes use, and `dependency-conflict-resolver`
  diagnoses Gradle and Spring classpath conflicts and resolves them at the `:platform` version authority.
- **Difference from the DCB precedent.** Each copy carries one marked project note, the only edit. Agents read only
  `SKILL.md`, and a byte-identical copy would leave the generic advice unqualified where the project decides otherwise,
  for example the Kotlin Spring plugin and versions set outside the `:platform` module. The strip-and-hash command of
  the pin file proves that the rest of each file equals the pinned upstream blob.
- **Controls.** The `.gitignore` exception admits only `SKILL.md` in the two directories, and the `claude-tracking`
  step of `scripts/lint.sh` fails on any other file there. The Codex file `agents/openai.yaml` is not vendored.
  `REUSE.toml` resolves the
  files to MIT with the upstream and the project copyright, and `NOTICE` names them. `governance/unmapped-skills.txt`
  lists them as mapped to no agent, with the reason (ADR-0004).
- **Updates.** No Renovate manager tracks the pin, for three reasons: the `git-refs` data source of Renovate has no
  release timestamps, so the seven-day cooldown cannot apply; it would follow the head of a repository of 25 skills
  although two are vendored; and it could change only the pin file, not the copies. The update is by hand, with a
  seven-day cooldown, as the `update-dependencies` skill describes.
- **Deferred and rejected.** Three skills of the batch are deferred with triggers and four are rejected. Among them,
  `spring-kotlin-code-review` repeats what `gsd-code-reviewer` already applies, and
  `transaction-consistency-designer` gives advice that applies to neither the command side nor the read side. The
  section [Kotlin backend skills](#kotlin-backend-skills) gives every reason.
- **Exit.** If a marketplace ever publishes them, re-evaluate, because a plugin cannot carry the project notes.

### MCP servers (D-42, AIDEV-04)

- **Installed through mise.** Context7 and Playwright MCP are `npm:` tools in `mise.toml` with an exact version, checksums in
  `mise.lock` and one version source (INFRA-09), updated by Renovate. The author approved Context7 4.7.0 and Playwright MCP 0.0.85
  on 2026-11-23, chose those pinned versions over the newest release that was at least seven days old, and accepted the exactly
  pinned alpha Playwright dependency `1.66.0-alpha-2026-11-09` of the server.
- **Started by `.mcp.json`, without secrets.** `.mcp.json` runs `mise x -- context7-mcp` and `mise x -- playwright-mcp --isolated
--output-dir .playwright-mcp`, carries no `env` block and references no secret. Context7 works without a key; a user who wants a
  higher rate limit exports `CONTEXT7_API_KEY` in their own environment. Both servers were started over stdio from a
  subdirectory to confirm that mise finds `mise.toml` from any working directory, so no `-C` form is needed. `.playwright-mcp/`
  is git-ignored.
- **Never pre-approved.** The repository sets no `enabledMcpjsonServers` and no `enableAllProjectMcpServers`: each user approves
  the servers the first time Claude Code asks. Edits to `.mcp.json` and to `.claude/settings.json` are `ask` rules and governed
  paths.
- **No automerge for agent tooling.** A Renovate rule keeps the two servers out of every automerge rule. It sits after all of
  them, because later rules win and every Playwright MCP release is a `0.0.N` patch bump that the patch automerge rule for mise
  tools would otherwise merge unreviewed. Claude Code reviews such a pull request through the update-dependencies skill,
  which reads the changelog and runs `claude mcp list`, and merges it only with the author's approval by name.
- **Personal servers stay local.** The IntelliJ MCP server and, optionally, the GitHub MCP server are added in local scope and
  documented, never committed.

### Consequences

- Good, because a skill or server changes only through a pull request that shows the new SHA or version, and no admission
  happens without the author.
- Good, because there is one place per version: `.claude/settings.json` for the plugins, `mise.toml` for the servers.
- Good, because the servers need no secret in a tracked file.
- Bad, because each update costs a manual review, which is the intended price of the control.
- Good, because the DCB concepts and the API map reach every agent and session with no install step.
- Good, because the diagnosis of Spring context failures and of classpath conflicts gets guidance that yields to the
  ADRs inside the file the agent reads.
- Bad, because the tracked exceptions are a rule with four kinds of hole that a reader must remember, the spike-findings
  skill, the vendored skill, the project skills of ADR-0043 and the vendored Kotlin backend skills, and the
  spike-findings skill is generated content in the repository.
- Bad, because the vendored copy can fall behind upstream unnoticed between manual checks.
- Bad, because the Kotlin backend copies differ from upstream by their notes, so every re-pin must re-insert them.
- Bad, because the pinned MCP servers depend on an alpha Playwright build until a release replaces it.
- Bad, because the `global:` skills of the `agent_skills` mapping have no effect on a machine where the plugins are not yet
  installed (ADR-0004).

### Confirmation

- `checkToolingInventory` keeps `docs/tooling.md` in step with `mise.toml`, and `checkClaudeGovernanceSettings` keeps
  the ask rules for the governed files.
- `scripts/doctor.sh` checks the MCP servers and the Claude Code release against the minimum. The `claude-tracking` step
  of `scripts/lint.sh` checks the files under `.claude/` against the `.gitignore` exceptions in every run and in the CI
  Lint job, and `reuse lint` checks the licence of the vendored files. The
  strip-and-hash command of the pin file `config/agent-skills/kotlin-backend-agent-skills.properties` proves that each
  Kotlin backend copy equals its pinned upstream blob apart from the note.
- Renovate's configuration check (`renovate-config-validator`) runs in CI, and the agent-tooling rule is the last of the
  automerge-related rules.

## Pros and Cons of the Options

### Narrow exception for the spike-findings skill

- Good, because the GSD wrap-up writes to the path it expects, and the findings stay a reviewable artifact.
- Bad, because it is an exception to a rule that otherwise tracks two files.
- Moving the findings into the plugin would have conflicted with AIDEV-02, which places the project's own skills in a
  repository-local plugin outside `.claude/`, and tracking all own skills in `.claude/skills` would have widened the
  exception.

### Survey everything and install what is needed

- Good, because every candidate has a recorded verdict and the later phases start from it.
- Bad, because the survey costs time for areas that are installed later. Installing every candidate now would admit
  unreviewed instructions for areas with no work yet.

### Marketplace plugins pinned by SHA

- Good, because the SHA pins the whole plugin and an update is a reviewed change.
- Bad, because it needs a recent Claude Code.
- Copying skills into `.claude/` would put third-party instructions into a tracked directory and lose the provenance.
  The vendored skills are the exception for skills that no marketplace publishes, and they keep their provenance in a
  README beside them or in a pin file.

### Vendoring a skill that no marketplace publishes

- Good, because the skill is available now, pinned and reviewable, with its provenance beside it.
- Bad, because an update is manual, the tracked `.claude/` files get a second exception, and the upstream skill is
  written for an unreleased framework version.

### Vendoring with a marked project note

- Good, because the cautions bind the agent: they stand inside the `SKILL.md` that it reads, and they say where the
  ADRs win.
- Bad, because the copy is no longer byte-identical as a whole, so each re-pin must re-insert the notes.
- Byte-identical copies with the cautions only in `docs/tooling.md` are weaker, because the agent never sees the
  cautions. Not adopting the skills would leave Phase 4 without guidance for Spring context and classpath diagnosis.

### MCP servers through mise `npm:` tools

- Good, because one version source holds the version and the checksums, and Renovate manages it.
- Bad, because the mise npm backend adds sidecar lockfiles that Renovate must treat specially.
- `npx` with an exact version needs a Renovate regex manager and downloads at start, so the fallback was not needed.

### `agent_skills` in Phase 2

- Good, because the survey result reaches the agents right away.
- Bad, because the mapping is a governed change to two files in one pull request.

## More Information

- Decisions: D-39 to D-42, and AIDEV-01, AIDEV-03 and AIDEV-04, and the author decision of 2026-11-25 that vendors the
  DCB skill, the author decision of 2026-12-10 that vendors two Kotlin backend skills with project notes and the author
  decision of 2026-12-25 that approves the Axon Framework contribution plugin.
  `docs/tooling.md` holds the inventory of the tools.
- Related: ADR-0004 (the `agent_skills` mapping and the GSD configuration policy) and ADR-0012 (the npm developer tools
  are outside the licence check and pass through the AIDEV-04 gate instead).
- Revisit a deferred verdict when its phase starts or when its blocker is lifted, for example when the Spring Boot
  plugin can be pinned by commit, and revisit a deferred Kotlin backend skill when its trigger in the table below
  fires. Revisit the exception for the spike-findings skill if GSD changes its wrap-up path. When Axoniq publishes the
  DCB skill in a marketplace, replace the vendored copy with a pinned plugin.
- Update of 2026-12-16 (quick task 261216-k8y): the interim placement of the project's own skills, with its three dated
  decisions, their options, the consequence for the executor and the code fixer and their revisit criterion, moved to
  ADR-0043, which supersedes that part of this record, so that each ADR has one reason to change (ADR-0029). The
  tracked-files rule and its Confirmation cite the `claude-tracking` allow-list of `scripts/doctor.sh` instead of listing
  the skills, the update of the vendored DCB skill cites the Update section of its README, and the survey cites the
  review criteria of `docs/tooling.md`, their one owner. No decision changed.
- Update of 2026-12-19 (quick task 261219-p71): the decision that a person approves every MCP server update did not
  change. Who carries out the review steps follows ADR-0048: Claude Code does, through the update-dependencies skill.
- Update of 2026-12-19 (quick task 261219-p72): no decision changed. The update steps and the cadence of the vendored
  DCB skill moved from its README into the update-dependencies skill (ADR-0048). The README keeps the pin, the verify
  steps and a start line for people, and cites the bullet Updates of the section Vendored skill for the reasons.
- Update of 2026-12-20 (quick task 261220-rqq): no decision changed. The Review criteria of `docs/tooling.md` gained the
  selection criteria of the todo of 2026-12-10 and the findings of the agent skills survey. The verdicts of that survey,
  with its architecture track and its A/B trials, are on the page
  [agent-skills-survey.md](../agent-skills-survey.md).
- Update of 2026-12-21 (quick task 261221-ccr): no decision changed. The check of the tracked files moved from
  `scripts/doctor.sh` to the `claude-tracking` step of `scripts/lint.sh`, because it judges repository content and not
  the environment (ADR-0034), and `.gitignore` became the one list of the tracked paths (ADR-0029, rule 2).
- Update of 2026-12-21 (quick task 261221-tz3): no decision changed. The reason why the two vendored Kotlin backend
  skills are mapped to no agent now has one place, `governance/unmapped-skills.txt`, which ADR-0004 owns and which the
  `skill-mapping` step of `scripts/lint.sh` checks (ADR-0029, rule 2).
- Update of 2026-12-25 (quick task 261225-umz): the author approved the `axoniq-framework-contribution` plugin, which the
  survey of Phase 2 had rejected before this project contributed to Axon Framework. The plugin would have caught three of
  the four misses found on 2026-12-25 in AxonIQ/AxonFramework#5338 (a section on the wrong page, the tone of the guide and
  a mock in a test), but not the limit of 120 columns. The `contribute-to-axoniq` skill (ADR-0043) covers what it lacks.
- Update of 2026-12-31 (quick task 261231-dwo): no decision changed. The Review criteria and the tables of the two
  surveys moved here from `docs/tooling.md`, which now holds only the tool reference and the how-tos for people
  (ADR-0029, ADR-0048).

### Survey

This table and the next one are records. They stand as they were on 2026-12-31 and are not updated. A later verdict goes
to [agent-skills-survey.md](../agent-skills-survey.md).

The areas follow the order of the tooling requirement. A verdict is one of approve, defer to its phase, reject, or none
found. An approved plugin is pinned in `.claude/settings.json` and enabled there. A skill whose verdict reads "approved
(vendored ...)" is copied at a pinned commit, as the two vendored sections above say.

| Area           | Candidate                                                                                 | Evidence                                                                                                                                                                                                                                                                                                                    | Verdict                                                                     | Phase  |
| -------------- | ----------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------- | ------ |
| Axon           | `AxonIQ/agent-skills`, plugin `axoniq-app-development`                                    | Official Axoniq organisation, Apache-2.0. The plugin directory holds Markdown and `plugin.json` only; the hooks and settings at the repository root are the maintainers' own development files, outside the plugin. Covers entities, DCB decision models, the event store and testing. Its README warns about wrong output. | Approved (pinned commit in `.claude/settings.json`; install once per clone) | 2 to 4 |
| Axon           | `AxonIQ/agent-skills`, plugin `axoniq-framework-contribution`                             | Official Axoniq organisation, Apache-2.0. Four Markdown-only skills, aimed at contributors to the framework. Once enabled, they can read, search and edit files, three of them may also use a shell, and the one for review comments reads and checks out a pull request with `gh`.                                         | Approved (pinned commit in `.claude/settings.json`; install once per clone) | 4      |
| Axon           | `AxonIQ/agent-skills`, plugin `axoniq-migration`                                          | Same repository. Aimed at Axon 4 to 5 migration; the plugin ships scripts.                                                                                                                                                                                                                                                  | Reject (not applicable)                                                     | none   |
| Axon           | `AxonIQ/AxonFramework`, skill `dynamic-consistency-boundaries`                            | Official Axoniq repository, Apache-2.0, added by an Axoniq engineer. `SKILL.md` and four reference files, Markdown only: no hooks, scripts, MCP or LSP configuration. Explains DCB and maps it onto Axon Framework 5 and the Axon Server DCB API. Written for the framework's main branch; no marketplace publishes it.     | Approved (vendored at a pinned commit; tracked, nothing to install)         | 3 to 4 |
| Kotlin         | `Kotlin/kotlin-agent-skills`                                                              | Official organisation, Apache-2.0. Skills cover JPA entity mapping and Android Gradle plugin migration, neither of which is used here. The plugin bundles an `.mcp.json` that points at an unpinned remote server.                                                                                                          | Reject (not applicable, unpinned remote MCP)                                | none   |
| Kotlin         | `Kotlin/kotlin-backend-agent-skills`, nine backend skills                                 | Kotlin organisation, MIT, copyright held by one contributor (see `NOTICE`); two commits, none since 2026-03-06; one Markdown `SKILL.md` per skill plus Codex metadata, no hooks, scripts, MCP or LSP configuration and no downloads; no marketplace publishes it; generic Spring, JPA and MVC guidance.                     | Approved 2 of 9 (vendored with a project note; see Kotlin backend skills)   | 4      |
| Kotlin         | Kotlin idioms                                                                             | No official skill found; the search returned only aggregator listings of community skills.                                                                                                                                                                                                                                  | None found (Context7 supplies Kotlin docs)                                  | none   |
| Gradle         | `gradle/gradle-skills`, plugin `gradle-skills`                                            | Official Gradle organisation, Apache-2.0. Two Markdown skills (build best practices, wrapper upgrade) with reference files. The plugin source is the repository root, so CI-only scripts and evaluation notes come along but are never run. No hooks, MCP or LSP configuration.                                             | Approved (pinned commit in `.claude/settings.json`; install once per clone) | 2 to 4 |
| Spring Boot    | `spring-projects/spring-tools` Claude plugin                                              | Official, EPL-1.0. Installs from a CDN marketplace URL, so it cannot be pinned by commit; it downloads and runs a language server and ships hooks and MCP tools.                                                                                                                                                            | Defer until it can be pinned by commit                                      | later  |
| Spring Boot    | Community Spring skills                                                                   | Several listings, none vetted.                                                                                                                                                                                                                                                                                              | Reject (unvetted)                                                           | none   |
| Playwright     | `microsoft/playwright-cli` skills                                                         | Official, Apache-2.0. The Playwright MCP server already covers browser checks.                                                                                                                                                                                                                                              | Defer to the UI phases                                                      | 6 to 7 |
| React/shadcn   | `shadcn-ui/ui` skill                                                                      | MIT. Reviewed by metadata only.                                                                                                                                                                                                                                                                                             | Defer to the frontend phase                                                 | 5      |
| FSD            | `feature-sliced/skills`                                                                   | Official Feature-Sliced Design organisation, MIT since 2026-12-27. Not read in full yet.                                                                                                                                                                                                                                    | Defer to the frontend phase                                                 | 5      |
| GitHub Actions | `trailofbits/skills`, skill `agentic-actions-auditor`                                     | CC-BY-SA-4.0. Targets workflows that invoke AI agents, and this repository has none. zizmor and actionlint already gate CI.                                                                                                                                                                                                 | Reject (no benefit)                                                         | none   |
| GitHub Actions | zizmor wrappers (`Seldaek/zizmorify`, the harden-github-actions skill of `alexop-skills`) | They duplicate zizmor, which CI already runs.                                                                                                                                                                                                                                                                               | Reject (duplicate)                                                          | none   |
| Paketo         | none                                                                                      | No skill found for Cloud Native Buildpacks or Paketo.                                                                                                                                                                                                                                                                       | None found                                                                  | none   |

### Kotlin backend skills

The `Kotlin/kotlin-backend-agent-skills` repository is a catalogue of 25 skills under the MIT licence. Nine of them are
the backend batch, and all nine were read in full. The author approved the source and every verdict below in the pull
request that vendors the two adopted skills.

| Skill                                     | Verdict                     | Reason                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    | Mapping, trigger or phase                                                                                                                                                                                                    |
| ----------------------------------------- | --------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `spring-context-di-reasoning`             | Adopted with a project note | Startup diagnosis for the second Spring Boot service (data source, Flyway, token store, processors). The note keeps the services free of the Kotlin Spring plugin and keeps `proxyBeanMethods = false`.                                                                                                                                                                                                                                                                                                                                                                                   | Not mapped: agents find it by its description                                                                                                                                                                                |
| `dependency-conflict-resolver`            | Adopted with a project note | Classpath conflicts when Phase 4 adds JDBC, the PostgreSQL driver and Flyway to the Spring Boot 4.1, Jackson 3 and Axoniq classpath. It matches the `:platform` alignment decision, which the note names as the only version authority.                                                                                                                                                                                                                                                                                                                                                   | Not mapped: agents find it by its description                                                                                                                                                                                |
| `kotlin-spring-proxy-compatibility`       | Deferred                    | Its first fix is the Kotlin Spring compiler plugin, which the services avoid on purpose, and main code has no proxied annotation yet.                                                                                                                                                                                                                                                                                                                                                                                                                                                     | Trigger: the first `@Transactional`, `@Async`, `@Retryable`, `@Cacheable` or method-security annotation in main code, or a diagnosed proxy failure. Adopt then with a note that the project's plugin choice decides the fix. |
| `jackson-kotlin-serialization-specialist` | Deferred                    | Written for Jackson 2 (`JavaTimeModule`, `ObjectMapper` configuration beans) while the project uses Jackson 3 (`tools.jackson`). Event and tag serialization is settled by ADR-0007 and ADR-0023.                                                                                                                                                                                                                                                                                                                                                                                         | Phase 5 (BFF REST and SSE contracts). Adopt then with a Jackson 3 note.                                                                                                                                                      |
| `upgrade-breaking-change-navigator`       | Deferred                    | Upgrades already flow through Renovate with a seven-day cooldown and ADRs (ADR-0027). Its `javax.*` to `jakarta.*`, Hibernate and deployment advice does not apply.                                                                                                                                                                                                                                                                                                                                                                                                                       | Trigger: the first deliberate major upgrade (Spring Boot 4.2 after 4.2.1, Kotlin 2.5).                                                                                                                                       |
| `spring-kotlin-code-review`               | Rejected                    | Its body is generic review practice that `gsd-code-reviewer` already applies (findings by severity, evidence, no style nits), and its Spring checklist is knowledge the model already has. It needed a note to override its JPA items and its output contract, and force-loading it would add about 5 KB to every review for little new signal. The project-specific review rules belong in the project's own skills and ADRs.                                                                                                                                                            | None                                                                                                                                                                                                                         |
| `transaction-consistency-designer`        | Rejected                    | On the command side consistency is a DCB append condition (ADR-0026, ADR-0021, ADR-0024). On the read side, as Phase 4 plans it, the transaction is the unit of work of the event processor, where the token and the projection writes commit together through Axon's Spring transaction manager, and the service classes are final without the Kotlin Spring plugin. So the `@Transactional`, propagation, isolation and locking advice that makes up the body of the skill applies to neither side, the note had to neutralize most of the skill, and the project is better without it. | None                                                                                                                                                                                                                         |
| `test-suite-builder`                      | Rejected                    | Prefers JUnit 5, `@DataJpaTest`, `@WebMvcTest` and `@MockBean`, knows nothing of `AxonTestFixture`, Kotest assertions or the JVM test suites, and would trigger on every test task. It contradicts ADR-0010 and TEST-14.                                                                                                                                                                                                                                                                                                                                                                  | None                                                                                                                                                                                                                         |
| `gradle-kotlin-dsl-doctor`                | Rejected                    | Duplicates the approved `gradle-best-practices` skill. It assumes `kapt` and JPA plugins, module-local fixes instead of the convention plugins in `build-logic`, and `./gradlew build` as a quick check.                                                                                                                                                                                                                                                                                                                                                                                  | None                                                                                                                                                                                                                         |

Candidates for other phases, one line each:

- `schema-migration-planner`: a candidate for Phase 4 planning itself (Flyway migrations for the projection tables and
  the Axon token table with its `mask` column). Adopt it through its own task if wanted.
- `postgres-best-practices` (not in this catalogue): Phase 4 projection indexes and upsert design, then Phase 6.
- `spring-mvc-webflux-api-builder`: Phase 5, the BFF. Check that it does not default to Spring MVC, because the BFF is
  WebFlux.
- `jackson-kotlin-serialization-specialist`: Phase 5 (deferred above).
- `observability-integrator`: Phase 12. It must not recommend the OpenTelemetry Java agent next to Micrometer spans.
- `spring-security-configurator-auditor`: the project has no authentication in v1 (`.planning/PROJECT.md`), so v2 at the
  earliest.
- Frontend skills: tracked by the todo of 2026-12-09 (Feature-Sliced Design and the frontend agent skills).
