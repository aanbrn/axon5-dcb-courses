---
status: "accepted"
date: "2026-12-12"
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
- Tracking the project's `verify-touched-modules` skill in `.claude/skills/` until the repository-local plugin of AIDEV-02
  exists (chosen on 2026-11-30), versus building that plugin now, ahead of Phase 8, versus a directory outside `.claude/`
  that only GSD's `agent_skills` reads.
- Tracking the project skills `upstream-contribution`, `orchestrate-gsd` and `reconcile-knowledge` in `.claude/skills/`
  on the same terms (chosen on 2026-12-10), versus keeping their content in Claude Code memory on one machine, versus
  putting all of it into `.claude/CLAUDE.md`.
- Tracking the project skill `writing-for-readers` in `.claude/skills/` on the same terms (chosen on 2026-12-12), versus
  adopting a community writing skill as a vendored copy or a pinned plugin, versus adding the rules to
  `upstream-contribution` only.
- Vendoring the two skills of `Kotlin/kotlin-backend-agent-skills` that passed the review, each with one marked project
  note in its `SKILL.md` (chosen on 2026-12-10), versus byte-identical copies with the cautions only in
  `docs/tooling.md`, versus not adopting them.
- MCP servers as exact-version mise `npm:` tools (chosen), versus `npx` with an exact version and a Renovate regex manager.
- GSD `agent_skills` filled in Phase 2 after the survey (chosen), versus deferred.

## Decision Outcome

Chosen option: "pinned marketplace plugins and mise-installed MCP servers, each approved by the author", because it keeps
every version in one reviewed place and every admission a human decision.

### Tracked files (D-39, amending AIDEV-03)

`.gitignore` ignores everything under `.claude/` except `settings.json`, `CLAUDE.md`,
`.claude/skills/spike-findings-*/`, `.claude/skills/dynamic-consistency-boundaries/` (see the vendored skill below),
`.claude/skills/verify-touched-modules/` (see the project skill below) and the `SKILL.md` of six directories,
`.claude/skills/dependency-conflict-resolver/` and `.claude/skills/spring-context-di-reasoning/` (see the vendored
Kotlin backend skills below), `.claude/skills/upstream-contribution/`, `.claude/skills/orchestrate-gsd/` and
`.claude/skills/reconcile-knowledge/` (see the project skills from the memory audit below), and
`.claude/skills/writing-for-readers/` (see the project skill for texts people read below).
The spike-findings skill is one of the narrow exceptions, because it is a GSD-generated artifact at the path the GSD wrap-up
expects and appends to. The GSD installation and `settings.local.json` stay ignored. Claude Code documents only
`.claude/skills/` for project skills, and the GSD wrap-up path is hard-coded, so neither moving the findings nor `.agents/skills`
was an option.

### Skills (D-40, AIDEV-01)

- **Survey, then install what is needed.** The survey covers Axon, Kotlin, Gradle, Spring Boot, Playwright, React and shadcn,
  Feature-Sliced Design, GitHub Actions and Paketo, and `docs/tooling.md` records a verdict for every candidate, with the review
  criteria: owner and licence, Markdown-only content, a full commit SHA, no auto-update, what the plugin can read or run, and
  the author's approval. Only the plugins needed in Phases 2 to 4 are installed: `axoniq-app-development` (Axon) and
  `gradle-skills` (Gradle). The survey rejected the Kotlin skills as not applicable (JPA and Android, and a bundled unpinned remote
  MCP server), deferred the Spring Boot plugin until it can be pinned by commit (it installs from a CDN URL, downloads and
  runs a language server and ships hooks), and deferred the Playwright, React and FSD skills to their phases.
- **Only as marketplace plugins, pinned by SHA.** A marketplace is registered under `extraKnownMarketplaces` in
  `.claude/settings.json` with `ref` set to a full 40-character commit SHA, and the plugin is enabled under `enabledPlugins`.
  A branch, a tag or `latest` is never a `ref`, no plugin is copied into `.claude/`, and no `autoUpdate` key is written: an
  update is a pull request that changes the SHA after the new content was reviewed. The author approved both plugins
  individually on 2026-11-23 at the commits `59e7beb` (`axoniq-app-development`) and `00b7790` (`gradle-skills`, the commit of
  its tag 1.1.0, kept although the default branch is four commits ahead). The SHAs live only in `.claude/settings.json`.
- **Claude Code itself.** Pinning a marketplace by commit needs Claude Code 2.1.324 or newer. The stable release channel lagged
  at 2.1.323, so the installation moved to the `claude-code@latest` Homebrew cask, and `scripts/doctor.sh` enforces the minimum.
- **`agent_skills` (D-41).** The GSD mapping of skills to agents was proposed after the survey and approved by the author as
  the option `project-and-plugins`. It is pinned in `.planning/config.json` and `governance/gsd-config-policy.json` together
  and is recorded in ADR-0004, which is not repeated here.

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
  the verify and update steps. The `.gitignore` exception and the `claude-tracking` allow-list of `scripts/doctor.sh` name
  exactly this directory. `REUSE.toml` resolves the copies to Apache-2.0 with the Axoniq copyright, and `NOTICE` names
  them. The `agent_skills` mapping is pinned by the whole-file policy of ADR-0004.
- **Updates.** No Renovate manager tracks the vendored skill. A custom manager could change only the commit in the
  README, because copying the new files needs post-upgrade commands, which Renovate runs only where its operator allows
  them, so its pull request would leave the pin and the content disagreeing. A tracker of the framework's main branch
  would also propose nearly every framework commit, although the skill has changed in one commit so far. The marketplace
  plugin pins are updated by hand for the same reason of review. The update is by hand: check whenever Renovate proposes
  an Axon Framework update and before planning a phase that designs DCB decisions, review the upstream diff against the
  criteria, re-copy the files and record the author's approval in the pull request.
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
- **Controls.** The `.gitignore` exception and the `claude-tracking` allow-list of `scripts/doctor.sh` admit only
  `SKILL.md` in the two directories, and the Codex file `agents/openai.yaml` is not vendored. `REUSE.toml` resolves the
  files to MIT with the upstream and the project copyright, and `NOTICE` names them. No agent maps them in
  `agent_skills` (ADR-0004), so agents find them through the project-skill manifest only.
- **Updates.** No Renovate manager tracks the pin, for three reasons: the `git-refs` data source of Renovate has no
  release timestamps, so the seven-day cooldown cannot apply; it would follow the head of a repository of 25 skills
  although two are vendored; and it could change only the pin file, not the copies. The update is by hand, with a
  seven-day cooldown, as `docs/tooling.md` describes under Vendored skills.
- **Deferred and rejected.** Three skills of the batch are deferred with triggers and four are rejected. Among them,
  `spring-kotlin-code-review` repeats what `gsd-code-reviewer` already applies, and
  `transaction-consistency-designer` gives advice that applies to neither the command side nor the read side. The
  reasons are in `docs/tooling.md`, under Kotlin backend skills.
- **Exit.** If a marketplace ever publishes them, re-evaluate, because a plugin cannot carry the project notes.

### Project skill before the plugin (author decision of 2026-11-30, amending AIDEV-02 and AIDEV-03)

- **What.** `verify-touched-modules`, a single project-owned `SKILL.md` in `.claude/skills/verify-touched-modules/`: the
  Gradle checks, architecture suite, coverage rules and Qodana run an agent makes before it commits, and the rule that
  nothing is marked fixed or done on narrower evidence. `agent_skills` maps it to `gsd-executor` and `gsd-code-fixer`
  (ADR-0004).
- **Why.** On 2026-11-30 the phase 03 regression gate failed twice on a test fixture of `:contracts-kernel`, in detekt on
  the `testFixtures` source set and then in Qodana, because the code fixers had verified only targeted tests and
  Spotless. GSD has no configuration key for the code fixer's verification command, and its syntax check has no Kotlin
  row. The plugin of AIDEV-02 arrives in Phase 8, and Claude Code loads project skills only from `.claude/skills/`.
- **Amendment.** AIDEV-02 places the project's own skills in a repository-local plugin outside `.claude/`, and AIDEV-03
  limits the tracked `.claude/` files. Both now allow this one project skill until the plugin exists. The author named
  the path in the task of 2026-11-30.
- **Controls.** The skill is Markdown only and project-owned, so the aggregate MIT annotation of `REUSE.toml` covers it.
  The `.gitignore` exception and the `claude-tracking` allow-list of `scripts/doctor.sh` name exactly this directory.
  The `agent_skills` mapping is pinned by the whole-file policy of ADR-0004. The skill only tells agents to run the
  gates that CI runs anyway, so a weakened skill cannot make CI pass.
- **Exit.** When the plugin of AIDEV-02 lands, the skill moves into it, the mapping changes to the plugin reference and
  the exception goes.

### Project skills from the memory audit (author decision of 2026-12-10, amending AIDEV-02 and AIDEV-03)

- **What.** Three project-owned skills, each a single `SKILL.md`: `upstream-contribution` (the working details of every
  text or patch that goes upstream, on top of ADR-0013), `orchestrate-gsd` (how the orchestrating session runs GSD
  workflows where the project refines them) and `reconcile-knowledge` (the knowledge reconciliation of ADR-0004).
- **Why.** An audit of the Claude Code memory of this project found procedures that lived on one machine only. The
  frequency rule decides where each one goes: only a short rule that nearly every session needs belongs in
  `.claude/CLAUDE.md`, and a long procedure for a rare situation becomes a skill that is loaded when its description
  matches. The skills are reviewed repository files, so every contributor and every worktree gets them.
- **Amendment.** AIDEV-02 and AIDEV-03 now name these skills as an interim exception, next to
  `verify-touched-modules`, until the plugin of AIDEV-02 exists. `.planning/REQUIREMENTS.md` says so.
- **Controls.** `.gitignore` admits only each `SKILL.md`, and the `claude-tracking` allow-list of `scripts/doctor.sh`
  names the same three paths. The aggregate MIT annotation of `REUSE.toml` covers the files. The skills are not mapped in
  `agent_skills`, because they serve the orchestrating session and not the GSD agents. They are not governed paths,
  because a skill cannot make a CI gate pass, while the GSD capability that names `reconcile-knowledge`
  (`governance/gsd-capabilities/reconcile-knowledge/`) is governed through `governance/**`.
- **Exit.** When the plugin of AIDEV-02 lands (Phase 8), the three skills move into it and the exception goes.

### Project skill for texts people read (author decision of 2026-12-12, amending AIDEV-02 and AIDEV-03)

- **What.** One project-owned `SKILL.md`, `writing-for-readers`: the writing discipline for every text a person reads,
  the check before a draft is shown and the reader pass of the fresh-agent and Codex reviews.
- **Why.** Texts for people came out as walls of correct terms and analysis, and reviews that asked for evidence made
  them longer (UP-0026 and UP-0031). No community skill covers the pattern: the closest cover about two of its five
  points and are single-author or carry no licence file, so the project writes its own and credits the ideas it adapts,
  with no text copied.
- **Amendment.** AIDEV-02 names the skill next to the other interim project skills. AIDEV-03 already covers the project
  skills as a group.
- **Controls.** `.gitignore` admits only its `SKILL.md`, and the `claude-tracking` allow-list of `scripts/doctor.sh` names
  it. The aggregate MIT annotation of `REUSE.toml` covers it, because nothing is copied. It is not mapped in
  `agent_skills`, because any session or agent that writes a text for people loads it by its description. It is not a
  governed path, because a skill cannot make a CI gate pass.
- **Exit.** It moves into the plugin of AIDEV-02 in Phase 8, and the exception goes.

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
  tools would otherwise merge unreviewed. The author reads the changelog, runs `claude mcp list` and merges by hand.
- **Personal servers stay local.** The IntelliJ MCP server and, optionally, the GitHub MCP server are added in local scope and
  documented, never committed.

### Consequences

- Good, because a skill or server changes only through a pull request that shows the new SHA or version, and no admission
  happens without the author.
- Good, because there is one place per version: `.claude/settings.json` for the plugins, `mise.toml` for the servers.
- Good, because the servers need no secret in a tracked file.
- Bad, because each update costs a manual review, which is the intended price of the control.
- Good, because the DCB concepts and the API map reach every agent and session with no install step.
- Good, because the executor and the code fixer run the gate commands, scoped to what they touch, before they commit.
- Good, because the diagnosis of Spring context failures and of classpath conflicts gets guidance that yields to the
  ADRs inside the file the agent reads.
- Bad, because the tracked exceptions are a rule with four kinds of hole that a reader must remember, the spike-findings
  skill, the vendored skill, the project's verification skill and the vendored Kotlin backend skills, and the
  spike-findings skill is generated content in the repository.
- Bad, because the vendored copy can fall behind upstream unnoticed between manual checks.
- Bad, because the Kotlin backend copies differ from upstream by their notes, so every re-pin must re-insert them.
- Bad, because the pinned MCP servers depend on an alpha Playwright build until a release replaces it.
- Bad, because the `global:` skills of the `agent_skills` mapping have no effect on a machine where the plugins are not yet
  installed (ADR-0004).

### Confirmation

- `checkToolingInventory` keeps `docs/tooling.md` in step with `mise.toml`, and `checkClaudeAskRules` keeps the ask rules for the
  governed files.
- `scripts/doctor.sh` checks the MCP servers, the tracked `.claude/` files and the Claude Code release against the minimum.
  Its tracked-file check names the vendored directory, the verification skill's directory and the `SKILL.md` of the two
  Kotlin backend skills, and `reuse lint` checks the licence of the vendored files. The strip-and-hash command of the
  pin file `config/agent-skills/kotlin-backend-agent-skills.properties` proves that each Kotlin backend copy equals its
  pinned upstream blob apart from the note.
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

### Tracking a project skill in `.claude/skills/` before the plugin

- Good, because GSD agents and ordinary sessions get it now with no install step.
- Bad, because it is a third exception and moves again when the plugin arrives. The three project skills of the memory
  audit and `writing-for-readers` make up a fifth narrow exception that moves with it.
- Building the plugin now would pull Phase 8 work (a marketplace file and a per-clone install) forward for one skill, and
  a directory outside `.claude/` would reach the GSD agents only.
- For the three skills of the memory audit, keeping the content in memory leaves it on one machine without review, and
  putting all of it into `.claude/CLAUDE.md` would load long rare procedures into every session.

### MCP servers through mise `npm:` tools

- Good, because one version source holds the version and the checksums, and Renovate manages it.
- Bad, because the mise npm backend adds sidecar lockfiles that Renovate must treat specially.
- `npx` with an exact version needs a Renovate regex manager and downloads at start, so the fallback was not needed.

### `agent_skills` in Phase 2

- Good, because the survey result reaches the agents right away.
- Bad, because the mapping is a governed change to two files in one pull request.

## More Information

- Decisions: D-39 to D-42, and AIDEV-01, AIDEV-03 and AIDEV-04, and the author decision of 2026-11-25 that vendors the
  DCB skill, the author decision of 2026-11-30 that tracks the `verify-touched-modules` project skill and the author
  decision of 2026-12-10 that vendors two Kotlin backend skills with project notes, and the author decision of
  2026-12-10 that tracks the project skills `upstream-contribution`, `orchestrate-gsd` and `reconcile-knowledge`, and the
  author decision of 2026-12-12 that tracks the project skill `writing-for-readers`. `docs/tooling.md` holds the inventory, the review criteria and the survey verdicts.
- Related: ADR-0004 (the `agent_skills` mapping and the GSD configuration policy) and ADR-0012 (the npm developer tools
  are outside the licence check and pass through the AIDEV-04 gate instead).
- Revisit a deferred verdict when its phase starts or when its blocker is lifted, for example when the Spring Boot
  plugin can be pinned by commit, and revisit a deferred Kotlin backend skill when its trigger in `docs/tooling.md`
  fires. Revisit the exception for the spike-findings skill if GSD changes its wrap-up path. When Axoniq publishes the
  DCB skill in a marketplace, replace the vendored copy with a pinned plugin. When the repository-local plugin of
  AIDEV-02 lands, move the `verify-touched-modules`, `upstream-contribution`, `orchestrate-gsd`, `reconcile-knowledge`
  and `writing-for-readers` skills into it.
