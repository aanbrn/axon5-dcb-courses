# Quick task 261210-aq6: adopt a vetted backend batch of agent skills - Research

**Researched:** 2026-12-10
**Domain:** Claude Code / GSD agent skills, vendoring policy (ADR-0014), REUSE, Renovate
**Confidence:** HIGH on repository mechanics and skill content (read in full), MEDIUM on Claude Code skill-listing behaviour

## User Constraints

No CONTEXT.md exists for this quick task. The task brief is authoritative: nine candidates, decide per skill, vendor only
what is adopted (pinned, REUSE-annotated, unmodified except for a clearly marked project note), record decisions and the
update procedure in `docs/tooling.md`, wire `agent_skills` with GSD config commands, check Renovate, keep later-phase and
frontend skills out of scope.

## Project Constraints (from CLAUDE.md)

- "Decision Precedence": PROJECT.md Key Decisions and REQUIREMENTS.md beat the generated stack table. Overrides that matter
  here: ktfmt (not ktlint), no MapStruct, no kapt, TypeID IDs, Cloud Native Buildpacks, JDK from `.java-version`, versions
  from the catalog via `:platform`.
- "Build Rules": test fixtures only for test helpers (ADR-0010).
- "Agent Git Workflow": branch `gsd/phase-<N>-<slug>`; governed paths ask before edit; GSD executors run isolated.
- `verify-touched-modules` skill: every Gradle command runs as `mise x -- ./gradlew ... --console=plain`, no suppressions, no baselines.
- ADR-0014 / `docs/tooling.md` review criteria: owner and licence, Markdown only, full commit SHA, no auto-update, what it can
  run, author approval; "When third-party guidance conflicts with the project's `spike-findings-axon5-dcb-courses` skill or
  with an ADR, the skill and the ADR win."

## Summary

Source verified this session: `Kotlin/kotlin-backend-agent-skills` has exactly two commits, newest `fd0ed521d22efd28221d532c9abab97af0b9bf0e`
of 2026-03-06T11:08:41Z, and nothing since [VERIFIED: `gh api repos/Kotlin/kotlin-backend-agent-skills/commits?sha=main`]. The
local files are byte-exact: `git hash-object` of the four adopted `SKILL.md` files and of `LICENSE` equals the blob ids of the
pinned tree on GitHub [VERIFIED: `gh api .../git/trees/fd0ed521...?recursive=1`, ids in the pin table below]. All nine skills
are a single `SKILL.md` (frontmatter `name` + `description` only, no `allowed-tools`, hooks or `disable-model-invocation`)
plus an `agents/openai.yaml`. None runs or downloads anything: the only commands named are `./gradlew help|build|dependencies|
dependencyInsight|test`, `bootRun` and `:module:compileKotlin`. "References no other files" holds, with one nuance: two
skills point at another skill of the same catalogue, `project-context-ingestion`, which is not adopted
(`spring-kotlin-code-review/SKILL.md:21`, `spring-context-di-reasoning/SKILL.md:20`, both "if available" wording).

Strict reading against the decisions gives **4 adopt (each with a project note), 3 defer, 2 reject**. The catalogue is
generic Spring/JPA/MVC guidance; the project is DCB on Axon Server, Spring Data JDBC, WebFlux, JUnit 6 + Kotest assertions,
convention plugins and a heavy gate. A skill that does not add something the ADRs and spike findings lack only costs context.

Two mechanics change the wiring answer. First, GSD already shows every skill in `.claude/skills/` to every GSD agent by
manifest (name + description) and lets the agent read the body "only when its `description` fits the task"
[VERIFIED: `.claude/gsd-core/references/project-skills-discovery.md` steps 2-3], so a vendored skill is available everywhere
at the cost of one description line and `agent_skills` is only for forcing a full read. Second, upstream `.agents/skills/`
is Codex's directory; Claude Code needs the skills under `.claude/skills/<name>/` and that is the only layout this
project's tracking rules allow.

**Primary recommendation:** vendor `spring-kotlin-code-review`, `transaction-consistency-designer`,
`spring-context-di-reasoning` and `dependency-conflict-resolver` at `fd0ed521` with a marked project note in each
`SKILL.md`; force-read only two of them (planner and code reviewer); do not vendor `agents/openai.yaml`; re-pin by hand.

## Per-skill decisions

Sizes are `SKILL.md` bytes [VERIFIED: `wc -c`]; "desc" is the length of the frontmatter description, which is what every
session and every GSD agent pays for an unforced skill. Quoted lines are verbatim from the skill.

| Skill (size, desc) | Purpose and trigger | Conflicts / duplicates (quoted) | Decision |
|---|---|---|---|
| `spring-kotlin-code-review` (4797, 360) | Spring-specific PR review: transactions, proxies, idempotency, deploy-order, indexes, removed validation. Triggers on reviewing a PR or diff. | "JPA or repository correctness and performance" (project: Spring Data JDBC, no JPA). "Do not praise or summarize before surfacing findings." and the `Findings` / `Summary` contract collide with the REVIEW.md schema, whose `## Summary` comes first and whose ids are CR-/WR-/IN- [VERIFIED: `.claude/agents/gsd-code-reviewer.md:304-383`]. "Project conventions from `project-context-ingestion` if available." (skill absent). No MVC assumption beyond the word "controllers". | **Adopt with project note.** Map to `gsd-code-reviewer`. Phase 4 value: the checklist items "idempotency", "indexes / N+1", "deploy-order safety of migrations" and "what was removed" are exactly the projection and Flyway risks. |
| `transaction-consistency-designer` (5974, 398) | Transaction boundaries, rollback, idempotency, locking, outbox for Spring workflows. | "Prefer idempotency keys plus unique constraints for duplicate-request safety." and "optimistic locking ... pessimistic locking" contradict the command side: consistency is a DCB append condition (ADR-0026), idempotency keys live inside the decision (ADR-0021), conflicts retry in a bounded way (ADR-0024). "Prefer database-enforced invariants for uniqueness and impossible states" is wrong for a command, right for a projection. `@Transactional` / JPA vocabulary throughout. Output Contract (`Consistency goal` ...) is a standalone answer format. | **Adopt with project note** that limits scope to the relational read side (projection upsert, token store and projection in one transaction, Flyway) and forbids applying its locking and unique-constraint rules to command handling. Map to `gsd-planner` and `gsd-code-reviewer`. This is the one skill that speaks to Phase 4 success criteria 3 and 5 (redelivery, replay, retry). |
| `spring-context-di-reasoning` (6726, 424) | Diagnose bean graph, condition, property-binding and cycle failures; minimal fix. | No decision conflict. Notes needed only for: "`./gradlew test`" (project: `mise x -- ./gradlew :m:check --console=plain`), the void `project-context-ingestion` reference, and the project's deliberate `proxyBeanMethods = false` style (`CommandServiceApplication.kt:14-17`: "`proxyBeanMethods = false` keeps the application class final without the Kotlin Spring plugin"), which the skill's own "Advanced Container Traps" already explains. | **Adopt with project note** (short). No forced mapping: rely on manifest discovery. Phase 4 adds the second Boot service (DataSource, Flyway, JdbcTokenStore, processors) so startup failures are likely. |
| `dependency-conflict-resolver` (5226, 391) | Find which artifact version wins and fix at the version-authority layer; `dependencyInsight`. | Aligned with PROJECT.md ("Any dependency whose version a BOM manages ... explicit `:platform` alignment") and with the stack notes (protobuf pin, Jackson 3). Needs a note: commands run through `mise x --`; the authority is `gradle/libs.versions.toml` consumed through `:platform`, never a local pin; `force` and exclusions need an ADR-level reason; dependency locking and `verification-metadata.xml` arrive in Phase 6 (CICD-05). Hibernate mentions are noise. | **Adopt with project note.** No forced mapping (manifest discovery). Phase 4 adds Spring Data JDBC, PostgreSQL driver and Flyway to a Boot 4.1 / Jackson 3 / Axoniq classpath. |
| `kotlin-spring-proxy-compatibility` (6205, 416) | Why `@Transactional`, `@Cacheable`, `@Async`, method security do nothing on Kotlin classes. | "1. Enable the correct Kotlin compiler plugin in Gradle." and "Prefer compiler plugins over manually marking entire class hierarchies as `open`." push toward `kotlin("plugin.spring")`, which the project avoids on purpose (see above); the JPA, `data class` entity and `kotlin("plugin.jpa")` parts do not apply. No AOP-proxied annotation exists in main code today [VERIFIED: `grep -rn "@Transactional\|@Async\|@Retryable\|@Cacheable" backend` returned no match]. | **Defer.** Trigger: the first `@Transactional`/`@Async`/`@Retryable`/method-security use in main code, or a diagnosed proxy failure. Then adopt with a note that the project's plugin policy decides fix 1. |
| `jackson-kotlin-serialization-specialist` (6368, 411) | Kotlin + Jackson DTO, null-vs-absent, date-time, polymorphism, `ObjectMapper` changes. | Written for Jackson 2: "`JavaTimeModule`", "`ObjectMapper` customizers". The project is on Jackson 3 (`tools.jackson`) [VERIFIED: `gradle/libs.versions.toml:74-75`: `jackson-databind = { module = "tools.jackson.core:jackson-databind" }`, `jackson-module-kotlin = { module = "tools.jackson.module:jackson-module-kotlin" }`]; java.time support being built into Jackson 3 databind is `[ASSUMED]` (A3). Event and tag serialization is already settled (ADR-0007, ADR-0023, spike `kotlin-ids-tags-serialization.md`). | **Defer to Phase 5** (BFF REST and SSE contracts, PATCH semantics, OpenAPI nullability). Adopt then with a Jackson 3 note. |
| `upgrade-breaking-change-navigator` (5875, 413) | Staged major upgrades of Boot, Kotlin, Gradle, JDK. | "`javax.*` to `jakarta.*`", Hibernate and Security hotspots, "Prefer canary or staged deployment", "Preserve a rollback path for deployable upgrades" (no production deploy here). Upgrades already flow through Renovate with a 7-day cooldown, ADRs (ADR-0027) and Context7 release notes. | **Defer** until the first deliberate major jump (Boot 4.2 after 4.2.1, Kotlin 2.5). Re-evaluate then; do not pay a description line now. |
| `test-suite-builder` (5245, 409) | Layered test generation. | "Prefer JUnit 5." (project: JUnit 6.1.3). "`@DataJpaTest` for repositories", "`@WebMvcTest` or `WebTestClient`", "`@MockBean`" (project: Spring Data JDBC, WebFlux, MockK). Silent on `AxonTestFixture`, Kotest assertions, JVM Test Suites and the `*Test` / `*ComponentTest` / `*IntegrationTest` suffix rule, all fixed by ADR-0010 and PROJECT.md ("JUnit 6 runner + Kotest Assertions/Property (no Kotest runner)"). It auto-triggers on every test-writing task, which is where wrong advice costs most. | **Reject.** Contradicts ADR-0010 and the testing decisions; the "lightest test" rule is already the three-suite design. |
| `gradle-kotlin-dsl-doctor` (5989, 361) | Repair Kotlin DSL builds. | Duplicates the approved `gradle-best-practices` plugin skill. "Verify `kotlin("plugin.jpa")` when JPA entities are present.", "Verify whether annotation processing should use KAPT or KSP" (no kapt, no JPA), "- `./gradlew build`" (a 45-minute gate here, `.planning/config.json` `test_gate_timeout: 2700`), "Prefer module-local fixes" vs convention plugins in `build-logic` (governed). | **Reject.** Contradicts the build model and duplicates an approved skill. |

Security review of all nine: no scripts, no network, no MCP/LSP/hooks, no settings writes, no instruction to install or to
disable a check [VERIFIED: full read of each `SKILL.md` and of the nine `openai.yaml`]. The review criteria points 2, 4 and 5
pass. The residual risk is behavioural (generic advice contradicting a decision), which is what the project notes address.

Provenance caution for the author (criterion 1): the repository sits under the Kotlin organisation but the copyright line
is an individual's ("Copyright (c) 2026 Anton Yalyshev"), its README clone path is `kotlin-spring-agent-skills-test`, it has
2 commits and no activity since 2026-03-06. The existing survey rejected a different repository, `Kotlin/kotlin-agent-skills`
(JPA and Android, unpinned remote MCP server); add this one as its own survey row.

## `agents/openai.yaml`

Each file is three keys under `interface:` (`display_name`, `short_description`, `default_prompt`) [VERIFIED: all nine,
`grep -o` key census]. They are interface metadata for OpenAI Codex; Claude Code and GSD never read them. **Do not vendor
them**: no function, extra files to annotate and keep byte-identical, and `default_prompt` is a prompt string the project does
not use. State this in `docs/tooling.md` so a re-pin does not bring them back.

## Licensing mechanics

- Upstream licence is plain MIT, unmodified template text with "Copyright (c) 2026 Anton Yalyshev" [VERIFIED: `kbas2/LICENSE`,
  blob `e530be9fdd5bc0ed13745b80de9685ad244b44e8`].
- `LICENSES/MIT.txt` already exists (SPDX template, used by the aggregate annotation) [VERIFIED: `ls LICENSES` shows `Apache-2.0.txt`, `MIT.txt`].
  **No new licence file.** The copyright line is carried by `REUSE.toml` and `NOTICE`, as for the Vale style (also MIT).
- `REUSE.toml` addition, next to the DCB annotation (existing pattern: `precedence = "override"`, comment naming the source):

  ```toml
  # Four agent skills of Kotlin/kotlin-backend-agent-skills (.agents/skills/<name>/SKILL.md at commit
  # fd0ed521d22efd28221d532c9abab97af0b9bf0e) are copied byte for byte, apart from the marked project note after the
  # front matter. They stay under the upstream licence; config/agent-skills/kotlin-backend-agent-skills.properties
  # names the pin, the blob ids and the update procedure.
  [[annotations]]
  path = [
    ".claude/skills/spring-kotlin-code-review/SKILL.md",
    ".claude/skills/transaction-consistency-designer/SKILL.md",
    ".claude/skills/spring-context-di-reasoning/SKILL.md",
    ".claude/skills/dependency-conflict-resolver/SKILL.md",
  ]
  precedence = "override"
  SPDX-FileCopyrightText = ["2026 Anton Yalyshev", "2026 Alexey Afanasyev"]
  SPDX-License-Identifier = "MIT"
  ```

  The second copyright holder covers the project note. A list value for `SPDX-FileCopyrightText` is allowed by the REUSE
  specification, but `reuse lint` must confirm it with the pinned `pipx:reuse` (A6).
- `NOTICE`: add an "Agent skills" entry (extend the existing "Agent skill" block) naming the repository, the four paths, "stay
  under the MIT licence of that project" and reproducing "Copyright (c) 2026 Anton Yalyshev". `checkNotice` only checks the
  dependency-licence exceptions, so this is by convention (precedent: DCB skill, SchemaStore schema).
- **Where the pin lives.** Precedent for one pin file per vendored source is `config/json-schemas/claude-code-settings.properties`
  (header `# SPDX-License-Identifier: MIT`, `source=`, `sha256=`). Use `config/agent-skills/kotlin-backend-agent-skills.properties`:
  `repository`, `commit`, `committed` (date), `licence`, one `blob.<name>=<git blob id>` per skill (the ids below), the project-note
  markers, and the verify and update steps referenced from `docs/tooling.md`. The alternative is a README beside each skill (DCB
  precedent); four READMEs for four skills is noisier and the commit would be written four times.

Pinned blob ids at `fd0ed521d22efd28221d532c9abab97af0b9bf0e` (path `.agents/skills/<name>/SKILL.md`) [VERIFIED: GitHub tree API and `git hash-object` agree]:

| Skill | Blob id |
|---|---|
| `spring-kotlin-code-review` | `8780f986835cb68927d67ee2f81ead77f88506dc` |
| `transaction-consistency-designer` | `41e5f8ab8d990f1465a0bf99d4d727a0ba2a555b` |
| `spring-context-di-reasoning` | `35c1f55c72ca404342f81a2d736708f81a05a949` |
| `dependency-conflict-resolver` | `cfc8de88273ebce4fd9f0a2455edba71fb559c3f` |

### The project note (how to keep "unmodified")

Skills are read as `SKILL.md` only (GSD `@`-includes it, Claude Code loads it); a sibling file is never read, so a note in a
README would not bind the agent. Therefore insert one contiguous block directly after the closing `---` of the front matter,
delimited by marker lines, and nothing else changes:

```markdown
<!-- project-note:begin -->
> **Project note (not part of the upstream skill).** ... text ...
<!-- project-note:end -->
```

Keep the block free of blank lines inside the markers, so deleting the range restores the upstream bytes (the original blank
line after `---` stays after the block). The verify step in the pin file then is:
`sed '/^<!-- project-note:begin -->$/,/^<!-- project-note:end -->$/d' .claude/skills/<name>/SKILL.md | git hash-object --stdin`
equals the pinned blob id. `.claude/` is outside Spotless and editorconfig-checker (`docs/tooling.md`, Vendored skills), so no
formatter rewrites the text. Note text, common part (all four): "In this repository the ADRs and the spike findings win over
this skill. Run every Gradle command as `mise x -- ./gradlew ... --console=plain` and verify with the scoped checks of
`verify-touched-modules`; add no suppression or baseline. The output format of the calling GSD agent (PLAN.md, REVIEW.md)
replaces this skill's Output Contract. `project-context-ingestion` is not installed: read CLAUDE.md and the ADRs instead."
Per-skill additions: code review (persistence is Spring Data JDBC with `JdbcClient`, no JPA; the service shape is WebFlux and
Axon handlers, no MVC; cross-entity consistency is a DCB decision, not a database lock); transaction designer (scope and
the ADR-0021/0024/0026 prohibition above; projection rule: token and projection written in one transaction with upsert
semantics); dependency resolver (catalog via `:platform` is the only authority, explicit alignment follows the PROJECT.md
decision, no `force`); DI reasoning (no Kotlin Spring plugin by design, `proxyBeanMethods = false`; do not "fix" by adding it
without an ADR).

Fallback if the author wants strictly byte-identical files (DCB precedent): drop the note, rely on the already-binding
precedence rule of `docs/tooling.md` and ADR-0014 and put the cautions in the pin file; weaker, because the agent never sees them.

## GSD wiring

Mechanism [VERIFIED: `.claude/gsd-core/workflows/settings-integrations.md:290` and `bin/lib/init.cjs` `buildAgentSkillsBlock`]:
`gsd_run query config-set agent_skills.<agent-type> '<json array>'`; each array element is one path (never comma-joined); a
project skill is the directory path `.claude/skills/<name>` (resolved against the project root, must contain `SKILL.md`),
a plugin skill is `global:<plugin>:<skill>`. The launcher on this machine is `node .claude/gsd-core/bin/gsd-tools.cjs`; the
read-only check `query agent-skills <type> --skills-only` works and printed the current planner block this session.
`config-set` writes `.planning/config.json`; the same array must then be mirrored by hand in
`governance/gsd-config-policy.json` (whole-file policy, ADR-0004), compared semantically and in order by
`checkGsdConfigPolicy` [VERIFIED: `ConfigPolicyCheck.kt` compares parsed maps and lists by index]. Both files are governed paths, so
the pull request needs the `governance-approved` label and ADR-0004's table is updated in the same PR.

Current map (`.planning/config.json`): planner = spike, DCB, `axoniq-app-dev`, `gradle-best-practices`; executor = spike, DCB,
verify-touched-modules, `axoniq-app-dev`, `gradle-best-practices`; phase-researcher = spike, DCB, `axoniq-app-dev`;
pattern-mapper = spike; code-reviewer = spike, `gradle-best-practices`; code-fixer = verify-touched-modules; verifier = spike, DCB.

Proposed changes:

```bash
gsd_run query config-set agent_skills.gsd-planner '[".claude/skills/spike-findings-axon5-dcb-courses",".claude/skills/dynamic-consistency-boundaries","global:axoniq-app-development:axoniq-app-dev",".claude/skills/transaction-consistency-designer"]'
gsd_run query config-set agent_skills.gsd-code-reviewer '[".claude/skills/spike-findings-axon5-dcb-courses","global:gradle-skills:gradle-best-practices",".claude/skills/spring-kotlin-code-review",".claude/skills/transaction-consistency-designer"]'
```

Rationale: forced reads only where the body changes the output. Planner: transaction boundaries are a design decision of Phase 4
plans. Code reviewer: both review skills. `spring-context-di-reasoning` and `dependency-conflict-resolver` are on-demand
diagnostics that every agent (executor, debugger) already discovers through the manifest, and forcing 12 KB into every
debugger or executor spawn would cost context for a failure that usually does not occur. The executor gets none: it follows the
plan, and `verify-touched-modules` is its gate.

Removal (author decision, it changes the mapping approved in ADR-0004): drop `global:gradle-skills:gradle-best-practices` from
`gsd-planner`. Its description is an audit workflow ("Audit a Gradle project against the official Gradle best practices, report
findings, and propose code changes"), which a planner does not run; the executor and the code reviewer keep it. No other
existing entry is removable without losing something Phase 4 needs: DCB stays for planner, executor, researcher and verifier
because Phases 8-10 are command-side and the processors of Phase 4 still source by tag criteria. Per-phase tuning is not
worth it because every mapping change is a governed pull request.

Do not edit the files by hand for the `.planning/config.json` part: the brief and CLAUDE.md require the GSD command.

## Renovate and updates

- A tracker is possible in form: a regex custom manager over the pin file with `datasourceTemplate: "git-refs"`,
  `packageNameTemplate: "https://github.com/Kotlin/kotlin-backend-agent-skills"`, `currentValueTemplate: "main"` and the commit
  in `currentDigest` [CITED: docs.renovatebot.com/modules/datasource/git-refs, "put the named reference in `currentValue` and match
  on the `currentDigest`"]. **Recommend not adding it**: (1) the `git-refs` datasource has "Release timestamp support: No"
  [CITED: same page], so the 7-day `minimumReleaseAge` of `renovate.json5:16` cannot apply, and the repository already works
  around this class of problem only with explicit waivers (`minimumReleaseAgeBehaviour: "timestamp-optional"`, JDK rule); (2) it
  would track the head of the whole repository (25 skills) although the project vendors four, and the upstream has not moved in
  nine months, so a bot adds a rule and no signal; (3) it could change only the pin file, not the four files (post-upgrade
  commands are operator-dependent), so the PR would leave pin and content disagreeing, the same reason ADR-0014 gives for the
  DCB skill and `docs/tooling.md` gives for the SchemaStore copy. Editing `renovate.json5` is also a governed change.
- **Manual re-pin with a cooldown** (document in `docs/tooling.md`, Vendored skills, and the pin file):
  1. Find the newest upstream commit that touched a vendored skill and is at least 7 days old (the same cooldown as
     `renovate.json5`):
     `gh api 'repos/Kotlin/kotlin-backend-agent-skills/commits?sha=main&per_page=1&path=.agents/skills/<name>' --jq '.[0] | [.sha, .commit.committer.date] | @tsv'`
     per skill. If every result is the pinned commit or younger than 7 days, stop.
  2. Read `https://github.com/Kotlin/kotlin-backend-agent-skills/compare/<pin>...<new>` against the review criteria (Markdown
     only, no scripts, hooks, MCP, no download) and against the ADRs; get the author's approval in the pull request.
  3. Fetch each `SKILL.md` by the full commit (`gh api repos/.../contents/.agents/skills/<name>/SKILL.md?ref=<sha>` into an empty
     directory), check its blob id against `gh api 'repos/.../git/trees/<sha>?recursive=1'`, copy it byte for byte, re-insert the
     project note, never re-serialise.
  4. Update `commit`, `committed` and the blob ids in the pin file; run the strip-and-hash verify, `reuse lint`, `bash
     scripts/test-doctor.sh`, `checkNotice` and the `checkGsdConfigPolicy` if the mapping changed; label the pull request
     `governance-approved` if a governed file changed.
  5. Cadence: at each milestone start, when a skill is mapped to a further agent, and when Spring Boot or Kotlin pins move by a
     minor. With 2 commits and no tags there is no release to follow, so "newest commit touching the path, 7 days old" is the
     only available notion of a release.
- Optional hardening, not required: have `scripts/doctor.sh` hash-check the vendored files against the pin file (offline). Skip
  unless the author wants a gate; it adds a governed-script edit for a drift risk that review already covers.

## Repository changes the adoption needs (the precedent: quick task 261125-pep)

New: four `.claude/skills/<name>/SKILL.md`; `config/agent-skills/kotlin-backend-agent-skills.properties`. Modified:
`.gitignore` (one `!/.claude/skills/<name>/` line each, ADR-0014 "narrow exception" style); `scripts/doctor.sh` `claude-tracking`
regex and message (governed) and `scripts/test-doctor.sh` fixture; `REUSE.toml` (governed); `NOTICE`; `.claude/CLAUDE.md` project
skills table (between the `GSD:skills-start` and `GSD:skills-end` markers; regenerate with `gsd_run query generate-claude-md` if it
preserves the other sections, else edit the table); `.planning/config.json` (via `config-set`) and
`governance/gsd-config-policy.json` (governed); `docs/adr/0004-gsd-configuration.md` (mapping table, one paragraph) and
`docs/adr/0014-claude-code-skills-and-mcp-servers.md` ("Vendored skill" section now covers five skills; amendment dated, the
"Tracked files" list and the "Bad, because ... three holes" consequence grow by four directories); `docs/tooling.md` (survey
rows, inventory row, "Today there is one such skill", "Tracked Claude Code files", update procedure above, per-skill verdict
table). The sentence "Only as marketplace plugins" of ADR-0014 needs the reason the exception applies: the repository
publishes no marketplace (tree has no `.claude-plugin/`, only `.agents/skills`, `README.md`, `LICENSE`, `.gitignore`) [VERIFIED: `tree.txt`].

## Out-of-scope candidates (one line each, for their phases)

- `schema-migration-planner`: **Phase 4 itself** (Flyway migrations for projection tables and the AF5 token table with its `mask` column), contrary to the brief's "later-phase" list; flag to the orchestrator, adopt through its own task if wanted.
- `postgres-best-practices` (not in this catalogue): Phase 4 projection indexes and upsert design, then Phase 6.
- `spring-mvc-webflux-api-builder`: Phase 5 BFF (check it does not default to MVC; the BFF is WebFlux).
- `jackson-kotlin-serialization-specialist`: Phase 5 (deferred above).
- `observability-integrator`: Phase 12 (Micrometer, OTLP; must not recommend the Java agent next to Micrometer spans).
- `spring-security-configurator-auditor`: no auth in v1 (PROJECT.md), v2 at the earliest.
- `kotlin-spring-proxy-compatibility`, `upgrade-breaking-change-navigator`: deferred above with triggers.
- Frontend skills (shadcn MIT, FSD licence unclear per the survey, Playwright CLI covered by MCP, React): Phase 5 / Phase 7 under their UI-SPEC.

## Assumptions Log

| # | Claim | Section | Risk if wrong |
|---|-------|---------|---------------|
| A1 | GSD agents run the manifest discovery of `project-skills-discovery.md` for `.claude/skills/` (the reference is shared by all agents per its own text; not tested per agent) | Summary, wiring | A diagnostic skill would not be found by an executor; fall back to mapping it to `gsd-executor`/`gsd-debugger` |
| A2 | Claude Code `skillOverrides` (`name-only`) in `.claude/settings.json` could cut the description cost of unforced skills in the main session [CITED: `config/json-schemas/claude-code-settings.json:3411-3419`]; behaviour not tested and the file is a governed ask-rule path | context cost | Only a missed optimisation; do not do it in this task |
| A3 | Jackson 3 ships java.time support in databind, so `JavaTimeModule` advice is stale | Jackson row | Deferred skill; recheck when adopting in Phase 5 |
| A4 | `config-set` accepts the JSON array form exactly as written at `settings-integrations.md:290`; not executed here (read-only task) | GSD wiring | Executor sees an error and corrects the quoting |
| A5 | Token estimates (about 1.5k tokens per 6 KB skill) | Summary | None for the decision |
| A6 | `reuse lint` accepts a list value for `SPDX-FileCopyrightText` in `REUSE.toml` | Licensing | Use two annotations or one holder; the lint run decides |

## Open Questions

1. **Remove `gradle-best-practices` from `gsd-planner`?** Recommended yes, but it amends an author-approved mapping (ADR-0004); ask in the approval step, not mid-task.
2. **Inline project note or byte-identical files?** Recommended inline marked note (binds the agent); the byte-identical fallback is described above.
3. **Provenance comfort:** individual copyright holder under the Kotlin organisation, 2 commits, dormant. The four adopted skills are Markdown and low risk, but the author approves the source explicitly (criterion 6).

## Validation Architecture

No unit-test surface: the deliverables are Markdown, TOML, JSON and shell allow-lists. Commands for the plan (all run from the repository root, Gradle ones through mise and not by this research):

| Check | Command | Proves |
|---|---|---|
| Licence of the vendored files and the list value | `mise x -- reuse lint` | REUSE.toml annotation resolves, `LICENSES/MIT.txt` is used |
| Byte fidelity | `sed '/^<!-- project-note:begin -->$/,/^<!-- project-note:end -->$/d' .claude/skills/<name>/SKILL.md \| git hash-object --stdin` against the blob table | unmodified apart from the marked note |
| Tracking allow-list | `bash scripts/test-doctor.sh` and `scripts/doctor.sh` (check `claude-tracking`) | exactly the four directories are tracked |
| GSD map and policy | `gsd_run query agent-skills gsd-planner --skills-only`, `gsd_run query agent-skills gsd-code-reviewer --skills-only`, then `mise x -- ./gradlew checkGsdConfigPolicy checkAdrs checkNotice checkToolingInventory --console=plain` | every path resolves (no `[agent-skills] WARNING`), policy equals config, ADR structure, NOTICE |
| Prose and format of docs | `lefthook` pre-commit set (Prettier, Vale, typos) on `docs/**` | the new documentation passes the same gates as the rest |

Wave 0 gaps: none. Run `scripts/qodana.sh` only if Kotlin or Gradle files change (they do not here).

## Environment Availability

`git`, `gh` (authenticated), `node` (GSD tools), `mise` (reuse, lefthook) are present; this research ran `gh api` and `node .claude/gsd-core/bin/gsd-tools.cjs query agent-skills` successfully. No Docker or Gradle needed for this task.

## Security Domain

ASVS V5 input validation does not apply to code, but the supply-chain controls of AIDEV-01/03/04 do: pin by full commit, byte-exact
verification by blob id, no auto-update (no Renovate tracker, no `autoUpdate`), Markdown only, no hooks or scripts, author
approval recorded in the pull request. Skills are prompts the agent obeys; the note makes the ADR precedence explicit in the
file the agent reads. Untrusted-input stance held: the downloaded files were read, never executed.

## Sources

### Primary (HIGH)
- Local repository files read this session: `.planning/config.json`, `governance/gsd-config-policy.json`, `REUSE.toml`, `renovate.json5`, `docs/tooling.md`, `docs/adr/0004`, `0014`, `.claude/CLAUDE.md`, `.gitignore`, `scripts/doctor.sh` (claude-tracking), `NOTICE`, `config/json-schemas/claude-code-settings.properties`, `.claude/gsd-core` (`init.cjs`, `settings-integrations.md`, `project-skills-discovery.md`, `agent-skills-bootstrap.md`), `gsd-code-reviewer.md`, `CommandServiceApplication.kt`.
- `gh api` (30 s timeouts) on `Kotlin/kotlin-backend-agent-skills`: commit list and tree at `fd0ed521...`.
- The nine `SKILL.md`, nine `openai.yaml`, `LICENSE`, `README.md` in the scratchpad copy.

### Secondary (MEDIUM)
- Context7 `/websites/renovatebot`: git-refs datasource page and `minimumReleaseAge` page (docs.renovatebot.com).

## Metadata

**Confidence breakdown:** decisions and conflicts HIGH (skills read in full, quotes verbatim); repository mechanics HIGH; Claude Code subagent skill discovery MEDIUM (A1); Renovate HIGH (documented, matches repo precedent).
**Research date:** 2026-12-10. **Valid until:** the pinned commit changes upstream (the repository has not moved since 2026-03-06).
