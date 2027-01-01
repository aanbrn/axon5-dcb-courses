# Tooling

This page lists the tools the repository uses, where each one is pinned and what its check does, and says how you
install, run and update it. The decisions behind the tools are in the records that the page cites.

## Getting started

Steps 1 to 4 set up a clone and build the project, and step 7 helps when one of them fails. The other steps are for
preparing a change.

1. Install [mise](https://mise.jdx.dev/) and activate it in your shell, so that Node.js, shfmt and
   taplo are on `PATH` when Spotless runs. Without activation, prefix commands with `mise x --`
   (for example `mise x -- ./gradlew build`).
2. Run `mise install` in the repository root. It installs every tool pinned in `mise.toml` and
   verifies the downloads against the checksums committed in `mise.lock`. The JDK and Node.js come
   from `.java-version` and `.nvmrc`.
3. Run `lefthook install` once per clone to enable the git hooks.
4. Run `./gradlew build` to build and check the whole multi-project build. It runs the integration tests too, so it
   needs a running Docker engine (see [Docker engine and Testcontainers](#docker-engine-and-testcontainers)).
5. Sign in to GitHub once with `gh auth login`, because the online audits of zizmor in the next step and pull requests
   need it.
6. Before every push, commit your work and run `mise x -- scripts/lint.sh`. It runs every check of the CI Lint job over
   the whole repository (see [Lint](#lint)).
7. Run `scripts/doctor.sh` whenever something fails for no obvious reason. It checks the environment and
   prints the command that fixes each problem (see [Environment check](#environment-check-doctor)).
8. Install Claude Code with `brew install --cask claude-code@latest` (the reason is in
   [ADR-0048](adr/0048-documentation-for-people-and-skills-for-agents.md)), then install the project's plugins once per
   clone. The repository enables them but does not install them (see
   [How skills are installed](#how-skills-are-installed)).
9. If you run GSD plan reviews, install the Codex CLI and sign in to it once (see [Reviews](#reviews)).
10. Install the GSD release that `governance/gsd-version` pins, with the command that the `gsd` step of
    `scripts/doctor.sh` prints. Then install the project capability once per clone and once per worktree with the
    install command of [Knowledge reconciliation](#knowledge-reconciliation).

Versions are never written in this document. Each row of the tables below points to the single
place where its version is declared, so there is exactly one thing to update when a tool moves.

## Tools

The `Version source` column holds `mise` for every tool pinned in the `[tools]` table of `mise.toml`.
For those rows the `Tool` column also carries the exact `mise.toml` key in backticks. The tools of the opt-in `upstream`
environment carry `mise.upstream.toml` as their `Version source` and are installed only with `MISE_ENV=upstream`;
`checkToolingInventory` compares only the `mise` rows with `mise.toml`.

| Tool                                                          | Purpose                                                                                                                               | Version source                             | Installation                                                                                                                                                           | Used in             |
| ------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------- |
| mise                                                          | Installs and runs the pinned CLI tools                                                                                                | `mise.toml (min_version)`                  | Homebrew or the mise installer (host prerequisite); CI installs the version named by `min_version`                                                                     | local, CI           |
| JDK                                                           | Compiles and runs the Kotlin code                                                                                                     | `.java-version`                            | mise, through `idiomatic_version_file_enable_tools`; CI uses `setup-java` on the same file                                                                             | local, CI           |
| Node.js                                                       | Runs Prettier for Spotless; later the frontend toolchain                                                                              | `.nvmrc`                                   | mise, through `idiomatic_version_file_enable_tools`; CI uses `setup-node` on the same file                                                                             | local, CI           |
| Gradle                                                        | Build tool                                                                                                                            | `gradle/wrapper/gradle-wrapper.properties` | The Gradle wrapper (`./gradlew`)                                                                                                                                       | local, CI, hook     |
| Spotless                                                      | Formatting and licence-header checks                                                                                                  | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                    | local, CI, hook     |
| ktfmt                                                         | Kotlin formatter run by Spotless                                                                                                      | `gradle/libs.versions.toml`                | Resolved by Spotless                                                                                                                                                   | local, CI, hook     |
| Prettier                                                      | Formatter for Markdown, YAML and JSON run by Spotless                                                                                 | `gradle/libs.versions.toml`                | Installed by Spotless through Node.js                                                                                                                                  | local, CI, hook     |
| detekt                                                        | Static analysis for Kotlin                                                                                                            | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                    | local, CI           |
| Dokka                                                         | KDoc documentation generation and checks                                                                                              | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                    | local, CI           |
| Kotlin                                                        | Language and compiler                                                                                                                 | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                    | local, CI           |
| JUnit                                                         | Test platform                                                                                                                         | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                          | local, CI           |
| Kotest                                                        | Assertion library                                                                                                                     | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                          | local, CI           |
| Konsist                                                       | Architecture rules over the Kotlin sources of the repository                                                                          | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                          | local, CI           |
| ArchUnit                                                      | Identifier rules of [ADR-0025](adr/0025-uuidv7-identifiers-from-one-generator.md) over the compiled backend production classes        | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                          | local, CI           |
| Testcontainers                                                | Starts the containers of component and integration tests                                                                              | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                          | local, CI           |
| Test container images (`image-*`)                             | Axon Server, PostgreSQL and the Ryuk reaper that the test suites start                                                                | `gradle/libs.versions.toml (image-*)`      | Pulled by Testcontainers by tag and digest                                                                                                                             | local, CI           |
| CycloneDX                                                     | Per-module SBOM of the runtime classpaths, read by the licence check; Phase 6 reuses it for image SBOMs                               | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                    | local, CI           |
| Kover                                                         | Coverage of every JVM test suite of a module (aggregation and thresholds: Phase 3)                                                    | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                    | local, CI           |
| GitHub Actions                                                | CI workflows and the actions they call                                                                                                | `SHA pins in .github`                      | Resolved by GitHub when a workflow runs                                                                                                                                | CI                  |
| git                                                           | Version control                                                                                                                       | `host (not pinned)`                        | Host package manager (host prerequisite); the minimum release the governance hooks need is enforced by `scripts/doctor.sh`                                             | local, CI, hook     |
| Docker-compatible engine (colima, OrbStack or Docker Desktop) | Runs containers for tests, the local Qodana run and the local stack (from Phase 2)                                                    | `host (not pinned)`                        | Host installation (host prerequisite)                                                                                                                                  | local               |
| Docker Compose                                                | Runs the whole system locally from `compose.yaml`                                                                                     | `host (not pinned)`                        | Bundled with the Docker-compatible engine (host prerequisite)                                                                                                          | local, CI           |
| Compose container images (`image-*`)                          | Axon Server and PostgreSQL of the local stack                                                                                         | `gradle/libs.versions.toml (image-*)`      | Pulled by Docker Compose by tag and digest, generated into `compose/versions.env`                                                                                      | local, CI           |
| GSD                                                           | Agent workflow commands, agents and hooks for Claude Code                                                                             | `governance/gsd-version`                   | The command that the `gsd` step of `scripts/doctor.sh` prints; Renovate proposes new releases, adopted only after the review in [GSD updates](#gsd-updates) (AIDEV-07) | local (Claude Code) |
| Claude Code                                                   | Agent command-line client                                                                                                             | `host (not pinned)`                        | Homebrew cask `claude-code@latest`; the minimum release is enforced by `scripts/doctor.sh`                                                                             | local               |
| Codex CLI                                                     | Cross-AI reviewer of the GSD plan reviews and the second opinion on texts that GSD does not review ([Reviews](#reviews))              | `host (not pinned)`                        | Homebrew cask `codex`, signed in with `codex login`; `scripts/doctor.sh` checks it while `review.default_reviewers` names it                                           | local               |
| Qodana JVM Community                                          | Runs the committed inspection profile, the Spring entry points and the pinned Axon plugin (ADR-0018) as the required `qodana` CI gate | `qodana.yaml (linter)`                     | Container image by tag and digest, run by `scripts/qodana.sh` on the Docker-compatible engine                                                                          | local, CI           |
| Axon Framework IntelliJ plugin (`io.axoniq.ide.intellij`)     | Marks the members that only Axon Framework calls as used in the Qodana gate                                                           | `.qodana/axon-plugin.properties`           | Downloaded by version from the JetBrains Marketplace and checked against the pinned SHA-256 by `scripts/qodana.sh`; Renovate proposes new versions                     | local, CI           |
| IntelliJ IDEA                                                 | IDE, at the year.minor of the Qodana image (ADR-0018)                                                                                 | `qodana.yaml (linter year.minor)`          | Host installation (host prerequisite)                                                                                                                                  | local               |
| gitleaks (`gitleaks`)                                         | Secret scanning                                                                                                                       | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| actionlint (`aqua:rhysd/actionlint`)                          | Lints GitHub Actions workflows                                                                                                        | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| shellcheck (`shellcheck`)                                     | Lints shell scripts                                                                                                                   | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| lefthook (`lefthook`)                                         | Git hook runner                                                                                                                       | `mise`                                     | `mise install`, then `lefthook install` once per clone                                                                                                                 | local, hook         |
| zizmor (`zizmor`)                                             | Security linter for GitHub Actions workflows                                                                                          | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| editorconfig-checker (`editorconfig-checker`)                 | Checks files against `.editorconfig`                                                                                                  | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| Vale (`vale`)                                                 | Prose style and terminology linter for the human-facing documentation ([ADR-0019](adr/0019-prose-linting-and-spell-checking.md))      | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| typos (`typos`)                                               | Spell checker for code, comments and documentation ([ADR-0019](adr/0019-prose-linting-and-spell-checking.md))                         | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| ripgrep (`aqua:BurntSushi/ripgrep`)                           | Decides the latin-script step of scripts/lint.sh with the Unicode tables built into the pinned binary                                 | `mise`                                     | `mise install`                                                                                                                                                         | local, CI           |
| Google Vale style (`config/vale/styles/Google`)               | The style rules that Vale applies to the documentation                                                                                | `config/vale/README.md`                    | Vendored byte for byte from the vale-cli/Google release archive and tracked in git; nothing to install                                                                 | local, CI, hook     |
| Claude Code settings schema (`config/json-schemas`)           | The JSON schema that Qodana and IntelliJ IDEA validate `.claude/settings.json` against                                                | `claude-code-settings.properties`          | Vendored byte for byte from SchemaStore at a pinned commit and checked against its pin by the `settings-schema` step of `scripts/lint.sh`; nothing to install          | local, CI           |
| Python (`python`)                                             | Interpreter for the pipx tools, installed from their dependency locks                                                                 | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| uv (`uv`)                                                     | Installs the pipx tools against their committed dependency locks                                                                      | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| reuse (`pipx:reuse`)                                          | REUSE licence-compliance linter                                                                                                       | `mise`                                     | `mise install` (installed with its `charset-normalizer` extra)                                                                                                         | local, CI, hook     |
| Gradle Profiler (`github:gradle/gradle-profiler`)             | Build performance profiling                                                                                                           | `mise`                                     | `mise install`                                                                                                                                                         | local, CI           |
| shfmt (`aqua:mvdan/sh`)                                       | Shell script formatter run by Spotless                                                                                                | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| taplo (`aqua:tamasfe/taplo`)                                  | TOML formatter run by Spotless                                                                                                        | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| Renovate (`npm:renovate`)                                     | Validates the Renovate configuration with `renovate-config-validator`                                                                 | `mise`                                     | `mise install`                                                                                                                                                         | local, CI, hook     |
| jq (`jq`)                                                     | JSON processing in scripts, including the report of the latin-script step                                                             | `mise`                                     | `mise install`                                                                                                                                                         | local, CI           |
| GitHub CLI (`gh`)                                             | GitHub command-line client                                                                                                            | `mise`                                     | `mise install`                                                                                                                                                         | local, CI           |
| CodeRabbit CLI (`http:coderabbit`)                            | Local review of an upstream patch before every push (ADR-0030)                                                                        | `mise.upstream.toml`                       | `MISE_ENV=upstream mise install` (opt-in)                                                                                                                              | local               |
| Context7 MCP server (`npm:@upstash/context7-mcp`)             | Current library documentation for Claude Code (Axon 5, Gradle 9, Spring Boot 4)                                                       | `mise`                                     | `mise install`                                                                                                                                                         | local (Claude Code) |
| Playwright MCP server (`npm:@playwright/mcp`)                 | Browser-driven UI verification for Claude Code                                                                                        | `mise`                                     | `mise install`                                                                                                                                                         | local (Claude Code) |
| Axoniq agent skills (`axoniq-app-development@axoniq`)         | Axon 5 entity, DCB, event store and testing guidance for Claude Code                                                                  | `.claude/settings.json (ref)`              | Claude Code marketplace plugin, installed once per clone with `claude plugin install axoniq-app-development@axoniq --scope project`                                    | local (Claude Code) |
| Axoniq contribution (`axoniq-framework-contribution@axoniq`)  | Axon Framework contributor guidance (code, documentation, review, review comments)                                                    | `.claude/settings.json (ref)`              | Claude Code marketplace plugin, installed once per clone with `claude plugin install axoniq-framework-contribution@axoniq --scope project`                             | local (Claude Code) |
| Gradle skills (`gradle-skills@gradle-skills`)                 | Gradle build best practices and wrapper-upgrade guidance for Claude Code                                                              | `.claude/settings.json (ref)`              | Claude Code marketplace plugin, installed once per clone with `claude plugin install gradle-skills@gradle-skills --scope project`                                      | local (Claude Code) |
| DCB skill (`dynamic-consistency-boundaries`)                  | DCB concepts and their mapping onto Axon Framework 5 and the Axon Server DCB API, for Claude Code                                     | `dynamic-consistency-boundaries/README.md` | Vendored byte for byte in `.claude/skills/dynamic-consistency-boundaries/` and tracked in git; nothing to install                                                      | local (Claude Code) |
| Kotlin backend skills (`kotlin-backend-agent-skills`)         | Spring context and dependency diagnostics, for Claude Code                                                                            | `kotlin-backend-agent-skills.properties`   | Vendored in `.claude/skills/<name>/` with a marked project note and tracked in git; nothing to install                                                                 | local (Claude Code) |

When you add a tool to `mise.toml` or change its version there, run `mise lock` before `mise install`, which refuses a
tool that `mise.lock` does not hold and says "is not in the lockfile".

### Tests and static analysis

- `./gradlew test` and `./gradlew componentTest` are the fast loop while you develop.
- `./gradlew build` runs every test suite and every check of the build. So does `./gradlew check`. CI runs the slow
  suites in jobs of their own, and
  [ADR-0033](adr/0033-execution-of-the-build-logic-testkit-suite.md#which-runs-execute-the-suite) says when it skips
  the functional tests of `build-logic`. To run a part of those tests, use
  `./gradlew :build-logic:functionalTest --tests ...`.
- `./gradlew architectureTest` runs the architecture rules of three modules: `:backend-rules` for the backend and its
  DCB rules, `:catalogues` for the generated pages below `docs/catalogues/`, and `:code-rules` for the whole repository.
  The KDoc of each rule class says what it enforces.
- `./gradlew detektMain detektTest` runs detekt alone. Name the task of each compilation that you want analysed, because
  the plain `detekt` task has no sources of its own. The rules are in `config/detekt/detekt.yml`, and
  [ADR-0035](adr/0035-detekt-rule-set-and-stale-suppression-gate.md) gives their reasons. When a task fails because
  detekt reported compiler errors, look at
  [the known causes](adr/0035-detekt-rule-set-and-stale-suppression-gate.md#the-compiler-error-gate).
- `./gradlew checkStaleSuppressions` finds each suppression of a detekt rule that no longer silences a finding.

## Planned tools

These tools are named by the tooling requirement but are introduced by later phases. Their
`Version source` is `not yet pinned (Phase N)`, and the `Installation` column names the intended
route. When a phase pins a tool, it moves the row into the main table and corrects the route if
it chose a different one.

| Tool        | Purpose                                     | Version source                          | Installation                                                   | Used in         |
| ----------- | ------------------------------------------- | --------------------------------------- | -------------------------------------------------------------- | --------------- |
| pnpm        | Frontend package manager                    | `not yet pinned (Phase 5)`              | Corepack, from `packageManager` in `package.json` (Phase 5)    | local, CI, hook |
| pack        | Cloud Native Buildpacks command-line tool   | `not yet pinned (Phase 6)`              | `mise.toml` (Phase 6)                                          | local, CI       |
| trivy       | Filesystem and image vulnerability scanning | `not yet pinned (Phase 6)`              | `mise.toml` (Phase 6)                                          | local, CI       |
| grype       | Second-opinion vulnerability scan on SBOMs  | `not yet pinned (Phase 6)`              | `mise.toml` (Phase 6)                                          | local, CI       |
| syft        | Image SBOM generation                       | `not yet pinned (Phase 12)`             | `mise.toml` (Phase 12)                                         | CI              |
| cosign      | Keyless image signing and attestation       | `not yet pinned (Phase 12)`             | `mise.toml` (Phase 12)                                         | CI              |
| Structurizr | C4 model as code, exported to diagrams      | `not yet pinned (Phase 13)`             | Container image by tag and digest, from the catalog (Phase 13) | local, CI       |
| act         | Runs GitHub Actions workflows locally       | `not yet pinned (phase that adopts it)` | `mise.toml` when adopted                                       | local           |

## Qodana

`scripts/qodana.sh` runs the IntelliJ IDEA inspections of the profile `.qodana/profiles/courses.xml` over the whole
repository, and any problem fails the run. CI runs the same script as the required `qodana` gate.
[ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md) decides the profile, the entry points and what is
excluded.

- **Local run.** Commit first, because `scripts/qodana.sh` analyses the committed HEAD. The first run takes about half
  an hour, because it downloads a multi-GB image, Gradle and a JDK. Later runs take a few minutes. When the first
  download needs longer than its limit on a slow connection, set `QODANA_PULL_TIMEOUT_SECONDS` to the seconds one
  attempt may take. On colima the work directory `QODANA_WORK_DIR` must be under `$HOME`.
- **A problem.** Fix the code instead of suppressing the finding.
  [ADR-0035](adr/0035-detekt-rule-set-and-stale-suppression-gate.md#overlap-with-qodana) decides that, and says which
  id a suppression needs where there is no other way.
- **The profile in IntelliJ IDEA.** To see the same findings in the IDE without committing `.idea/`: Settings | Editor |
  Inspections, the gear next to Profile, Import Profile..., choose `.qodana/profiles/courses.xml`. The import always
  stores `courses` in the IDE, so select it, then the gear, Copy to Project, select the copy under Stored in Project,
  and delete the IDE copy. IDEA keeps the project copy under the git-ignored `.idea/inspectionProfiles/`, so repeat
  these steps after the committed file changes.

## Lint

`scripts/lint.sh` runs every check of the CI Lint job, and the job and your local run share it
([ADR-0036](adr/0036-one-lint-script-for-local-and-ci-runs.md#decision-outcome)). It lints every tracked file, whatever
your change touched. The pre-commit hook screens only the staged files, so it does not replace the script. Commit first
and then run:

```shell
mise x -- scripts/lint.sh
```

Name steps to run only those, for example `mise x -- scripts/lint.sh typos vale`. `scripts/lint.sh --help` explains the
other options. A run that ends with `PARTIAL` left out something that your machine lacks, such as a GitHub token or
Docker, so the job can still find a problem.

The steps `actionlint`, `zizmor`, `shellcheck`, `editorconfig`, `reuse`, `typos`, `vale` and `renovate` run the tool of
that name from the table above, and `shellcheck` and `renovate` then add a check of this repository. The other steps
check only what is particular to this repository:

| Step                        | What it checks                                                                              | Where the rule is                                                                                          |
| --------------------------- | ------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| `latin-script`              | No file holds a letter outside the Latin script                                             | The header of `scripts/lint/latin-script.sh`                                                               |
| `claude-tracking`           | The tracked files under `.claude/` are the ones that `.gitignore` admits                    | [ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md#tracked-files-d-39-amending-aidev-03)            |
| `skill-mapping`             | Every skill is mapped to a GSD agent or listed in `governance/unmapped-skills.txt`          | [ADR-0004](adr/0004-gsd-configuration.md#decision-gsd-agents-load-skills-through-agent_skills)             |
| `claude-md`                 | The generated sections of `.claude/CLAUDE.md` equal their sources                           | [ADR-0028](adr/0028-generated-claude-md-sections.md)                                                       |
| `claude-md-citations`       | No project skill quotes the name of a rule in the hand-written part of `.claude/CLAUDE.md`  | [ADR-0029](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md#what-the-citation-check-reads)    |
| `settings-schema`           | The schema of `.claude/settings.json` is the vendored copy and matches its pin              | [ADR-0051](adr/0051-vendored-claude-code-settings-schema.md)                                               |
| `link-cycles`               | The links between the Markdown files form no cycle                                          | [ADR-0029](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md#choosing-the-direction-of-a-link) |
| `link-anchors`              | Every link to a heading finds that heading                                                  | The header of `scripts/lint/link-anchors.sh`                                                               |
| `eol`                       | Line endings follow `.gitattributes`                                                        | `.gitattributes`                                                                                           |
| `cooldown`                  | `mise.toml` and `renovate.json5` hold the same cooldown                                     | [ADR-0046](adr/0046-seven-day-renovate-cooldown-and-its-exceptions.md)                                     |
| `compose`                   | The Compose files are valid                                                                 | Docker Compose                                                                                             |
| `shell-tests-and-isolation` | The tests of the shell scripts pass, and none hands its environment to the script it starts | The Build Rules of `.claude/CLAUDE.md`                                                                     |

When `claude-md` fails, never edit the section. Run the command that the step prints, which generates the sections
again, and commit the result.

## Prose and spelling

Vale checks the prose of the documentation for people, and typos checks the spelling of every tracked file, code and
comments included. [ADR-0019](adr/0019-prose-linting-and-spell-checking.md#decision-outcome) decides what they cover and
which English the repository uses. The pre-commit hook runs both on the staged files. An error fails the commit, and a
warning is only shown.

- **Run them.** `mise x -- scripts/lint.sh typos vale` checks every tracked file.
- **A finding.** Ask Claude Code to resolve it. The verify-before-commit skill holds the order of the fixes.
- **Line width.** No check holds prose to the line width, because Prettier keeps the line breaks of Markdown. Wrap new
  prose by hand like the text around it, or reflow a whole file once with the Prettier option `--prose-wrap always`,
  whose result Spotless keeps.

## Docker engine and Testcontainers

Any Docker-compatible engine works, because the tests, the compose stack, the buildpack builds and the local Qodana run
need only a reachable Docker API. colima is the engine this repository was verified on. Docker Desktop is documented here
but not verified, because no Docker Desktop is available on the author's machine.

- **Testcontainers** finds Docker Desktop by itself. On colima it needs environment variables. Start colima and run
  `./gradlew doctor`: when Testcontainers does not reach the engine, the output holds the command that sets them. Put
  its `export` part into your shell profile, so that every new terminal has them.
- **Image store.** Either image store of the engine works. The containerd store needs Docker Engine 29.9.0 or newer
  ([UP-0012](upstream/0012-docker-containerd-platform-export.md)).
- **Ryuk**, the reaper that removes the containers of a crashed test run, stays enabled.

## Environment check (doctor)

`scripts/doctor.sh` diagnoses the environment and prints every check as `ok`, `warn`, `fail` or `skip`, with the exact
command that fixes it. It changes nothing, and it exits with a non-zero status when a check fails
([ADR-0034](adr/0034-doctor-diagnoses-the-environment.md#decision-outcome)).

- It checks mise and its tools, Java, the Docker engine and its image store, the Testcontainers settings, the GSD
  installation with its global defaults and the project capabilities, the MCP servers, the Platform token, Claude Code
  and the project's plugins, the Codex CLI and git.
- At the end it runs `./gradlew doctor`, which checks Node.js, the formatter binaries, the JVM of the Gradle daemon and
  the connection of Testcontainers to Docker. You can also run that task alone.
- CI runs `scripts/doctor.sh --ci`, which skips the checks that only make sense on a developer machine.

## MCP servers

- Project-scope MCP servers live in `.mcp.json`. Approve them in Claude Code the first time it asks; `claude mcp list`
  shows them as pending until then
  ([ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md#mcp-servers-d-42-aidev-04)).
- Context7 works without a key. To lift its rate limit, export `CONTEXT7_API_KEY` in your own environment.
- Playwright MCP needs a browser. Install it once, through the server's `browser_install` tool or the Playwright install
  command for the bundled version.
- Add a server of your own, such as the IntelliJ or the GitHub MCP server, in local scope:
  `claude mcp add --scope local <name> ...`.

## Reviews

The reviews of this repository cover different kinds of work, and none replaces another.

- **Phase plans.** Run `/gsd-review --phase N` after `/gsd-plan-phase N`. Codex reviews as the default reviewer, GSD
  writes `NN-REVIEWS.md`, and `/gsd-plan-phase N --reviews` applies it. When the review raises many findings,
  `/gsd-plan-review-convergence N` alternates review and planning rounds until no HIGH concern is left.
  [ADR-0055](adr/0055-codex-as-the-default-cross-ai-reviewer.md) gives the reasons for Codex and the limits of a review.
- **Quick tasks.** `/gsd-quick --validate` adds the plan checker and a verification after the execution. `--full` adds
  discussion and research on top.
- **Texts and patches that GSD does not review**, such as the draft of an upstream issue or a decision document. Ask
  Claude Code to review the draft. It follows its skill for independent reviews, and you get the findings of every
  reviewer side by side, each one fixed or answered with a reason. The author alone confirms that the text is
  clear ([ADR-0044](adr/0044-findings-by-meaning-and-clarity-by-the-author.md)).
  [ADR-0030](adr/0030-upstream-publication-after-reviews-and-approval.md#reviews) decides which reviews a text needs.

**Set up Codex.** Install the CLI with `brew install --cask codex`, sign in with `codex login` (a ChatGPT sign-in in the
browser), and check the state with `codex login status`. Keep `sandbox_mode` in `~/.codex/config.toml` unset or
`read-only`. The project pins the model and the reasoning effort, so that file does not decide them.

**What leaves your machine.** The prompt and every file that Codex reads go to OpenAI, under the ChatGPT account you
signed in with. [ADR-0055](adr/0055-codex-as-the-default-cross-ai-reviewer.md#what-codex-reads-and-sends) records the
approval and the remaining risk. CI never runs Codex.

## Knowledge reconciliation

Before each phase ships, a reconciliation step moves project knowledge out of Claude Code memory into the repository.
[ADR-0032](adr/0032-knowledge-reconciliation-before-a-phase-ships.md) decides what runs and when. The step comes from a
GSD capability of this project, which you install:

- Install it once per clone and once per worktree, from the repository root:
  `node .claude/gsd-core/bin/gsd-tools.cjs capability install ./governance/gsd-capabilities/reconcile-knowledge --scope project --yes`.
- After its source changes, update the installed copy:
  `node .claude/gsd-core/bin/gsd-tools.cjs capability update reconcile-knowledge --scope project --yes`.
- A linked worktree has no `.claude/gsd-core`. There, give both commands the absolute path of the main checkout's
  `.claude/gsd-core/bin/gsd-tools.cjs`, still from the worktree root, so that the install lands in the worktree.
- Claude Code asks before it runs either command. To check an install, run `scripts/doctor.sh` and read the
  `gsd-capabilities` step. In a linked worktree doctor skips that step and its `gsd` step fails, both by design, so do not
  run the install command that `gsd` prints there. Run `loop render-hooks ship:pre --raw` with the main checkout's
  `gsd-tools.cjs` instead and look for the capability in the output.

The step runs by itself in `/gsd-ship`. To run it at another time, ask Claude Code to reconcile knowledge. You approve
one table of memories and their targets before anything changes.

## Claude Code skills

[ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md) decides how a third-party skill is judged, approved and
pinned, and its section [Survey](adr/0014-claude-code-skills-and-mcp-servers.md#survey) leads to every verdict. To add a
skill of the project's own, ask Claude Code, which follows the add-project-skill skill, and approve the new skill in the
pull request ([ADR-0043](adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md)).

### How skills are installed

The skills under `.claude/skills/` come with the clone. The skills of a plugin do not: `.claude/settings.json` only
enables the plugin, and Claude Code never installs a plugin on that alone when it comes from a remote marketplace. So
install each plugin once per clone, in the main checkout:

```shell
claude plugin install axoniq-app-development@axoniq --scope project
claude plugin install axoniq-framework-contribution@axoniq --scope project
claude plugin install gradle-skills@gradle-skills --scope project
```

Then run `/reload-plugins` in Claude Code, or restart it. The install changes no tracked file, and the git worktrees of
the clone use it too (observed on 2026-11-25).

- Without the install, `/plugin` shows the plugin as on in the project settings but not installed, an update fails with
  `Plugin "<id>" is not installed`, and the skills do not load. `scripts/doctor.sh` warns about each missing install and
  prints its command.
- The plugins need a minimum version of Claude Code, which `scripts/doctor.sh` checks. The stable release channel, for
  example the Homebrew cask `claude-code`, can lag behind it. If so, use the `latest` channel (the cask
  `claude-code@latest`).

## Upstream pull request review

Before a patch goes to an upstream repository that runs CodeRabbit, Claude Code reviews it locally with the CodeRabbit
CLI ([ADR-0030](adr/0030-upstream-publication-after-reviews-and-approval.md#reviews)), and you see every finding, fixed or
with its trade-off, before anything is published. Only the diff goes to CodeRabbit, and the Free plan is enough. Only
maintainers who publish upstream pull requests need the CLI, so it lives in the opt-in mise environment `upstream`.

**Install.** From the repository root, run `MISE_ENV=upstream mise install`. If mise asks, trust the file with
`mise trust mise.upstream.toml`. `MISE_ENV=upstream scripts/doctor.sh` checks the installation, and
`MISE_ENV=upstream mise x -- coderabbit doctor` checks the CLI itself. The CLI prints a prompt to install its skills and
an update banner (`Run: coderabbit update`). Ignore both, because an update replaces the pinned binary.

**Login.** Run `MISE_ENV=upstream mise x -- coderabbit auth login` and sign in through the browser. The CLI keeps the
login on your machine. `MISE_ENV=upstream mise x -- coderabbit auth status` shows whether you are signed in, and
`MISE_ENV=upstream mise x -- coderabbit auth logout` removes the login. Never pass `--api-key` on a command line or
write a key into any file of a repository.

## Dependency updates

Renovate proposes the updates as pull requests, and
[ADR-0050](adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md) decides which of them merge themselves.
To take in another one, name the pull request and ask Claude Code to merge it. The update-dependencies skill holds the
steps. Claude Code shows you what changed and merges after your approval, and it asks you for the
`governance-approved` label where the update needs one.

Some updates need more from you:

- **The Qodana image.** When the pull request changes the year.minor, update IntelliJ IDEA to the same release and keep
  its Axon Framework plugin at the pinned version
  ([ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md#the-guard-and-the-ide)).
- **The Axon Framework IntelliJ plugin.** Update the plugin of your IntelliJ IDEA to the same version.
- **The vendored copies.** Renovate does not see them, so ask Claude Code to update them. They are the skills copied from
  Axoniq and Kotlin, the schema of `.claude/settings.json` and the Google style of Vale. When Qodana reports a
  `JsonSchemaCompliance` problem on a field that Claude Code accepts, the schema is behind. You approve each update in
  its pull request, and add the label `governance-approved` when Claude Code asks for it.

### GSD updates

Only the pin `governance/gsd-version` is committed. The installation under `.claude/` is ignored by git, so every
checkout installs GSD for itself. Before you approve a new release, Claude Code shows you its release notes and what
changed in its hooks. After the pull request has merged, `scripts/doctor.sh` fails in every other checkout with
"installed GSD <old> differs from `governance/gsd-version` <new>" and prints the reinstall command. Run it, then run
`scripts/doctor.sh` again.

## CI secrets

You need this section when the Settings drift workflow fails with `Bad credentials (HTTP 401)` or skips its check
because its secret is missing, or when you want to replace a secret. The workflows read two secrets, which the
maintainer sets. Every other token in the workflows comes from GitHub itself.

Run the commands in your own terminal, in your clone. Paste a value only at the prompt of `gh`, never into a chat or a
file. `gh secret set` confirms that it has stored the secret, and `gh workflow run` prints a link to the run that it has
started.

**`SETTINGS_READ_TOKEN`** is a fine-grained personal access token. With it, `settings-drift.yml` reads the settings of
the repository on GitHub every week and compares them with the ones declared in `.github/`. Without the secret the
workflow succeeds, but it compares nothing and says so in a notice. When the token has expired, the workflow fails. No
pull request waits for this workflow.

1. On the GitHub page [Fine-grained tokens](https://github.com/settings/personal-access-tokens), generate a new token,
   or regenerate the old one when its page offers that.
2. Give a new token access to this repository only, and the permissions Administration and Metadata, both read-only. Its
   name and its expiration date are up to you. Check that a regenerated token has the same access and no more.
3. Copy the token, run `gh secret set SETTINGS_READ_TOKEN` and paste it at the prompt.
4. Run `gh workflow run settings-drift.yml`, open the link and wait for the run to end. The log of its job, not the
   green check mark, tells you whether the token works:
   - `no drift`: the token works. Warnings that a setting is not visible to the token are normal.
   - `drift:`: the token works, but the settings differ from the declared ones.
   - `HTTP 401`: GitHub refused the token.
   - Any other error: check the repository and the permissions of the token first.

**`GRADLE_ENCRYPTION_KEY`** is a random key. Jobs of `ci.yml` pass it to Gradle, which encrypts its configuration cache
with it. The key never expires. Without the secret Gradle makes a key of its own, and the jobs run as before. You can
replace the key at any time, because Gradle then only builds its configuration cache again.

1. Run `openssl rand -base64 16 | gh secret set GRADLE_ENCRYPTION_KEY`, which makes the key as the
   [Gradle action](https://github.com/gradle/actions/blob/main/docs/setup-gradle.md#cache-encryption-key) recommends.
   The value goes straight into the secret, and you never see it.
2. Run `gh workflow run ci.yml`, open the link and wait for the run to end. When Gradle cannot use the stored key, the
   run fails with `Error loading encryption key`. When the run succeeds, Gradle has accepted the key.
