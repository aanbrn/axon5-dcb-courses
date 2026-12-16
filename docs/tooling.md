# Tooling

This repository pins every tool it depends on, and this page is the inventory.

## Getting started

1. Install [mise](https://mise.jdx.dev/) and activate it in your shell, so that Node.js, shfmt and
   taplo are on `PATH` when Spotless runs. Without activation, prefix commands with `mise x --`
   (for example `mise x -- ./gradlew build`).
2. Run `mise install` in the repository root. It installs every tool pinned in `mise.toml` and
   verifies the downloads against the checksums committed in `mise.lock`. The JDK and Node.js come
   from `.java-version` and `.nvmrc`.
3. Run `lefthook install` once per clone to enable the git hooks. `lefthook run` also installs a missing hook, into the
   git directory that every worktree of the clone shares, so run a hook by hand in a worktree with
   `lefthook run pre-commit --no-auto-install`, and add `--colors off` for plain output.
4. Run `./gradlew build` to build and check the whole multi-project build.
5. Before every push, commit your work and run `mise x -- scripts/lint.sh`. It runs every check of the CI Lint job over
   the whole repository (see [Lint](#lint)).
6. Run `scripts/doctor.sh` whenever something fails for no obvious reason. It checks the environment and
   prints the command that fixes each problem (see [Environment check](#environment-check-doctor)).
7. If you use Claude Code, install the project's plugins once per clone. The repository enables them but does not install
   them (see [How skills are installed](#how-skills-are-installed)).
8. If you run GSD plan reviews, install the Codex CLI and sign in to it once (see [Reviews](#reviews)).
9. If you use GSD, install the project capability once per clone and once per worktree with the install command of
   [Knowledge reconciliation](#knowledge-reconciliation).

Versions are never written in this document. Each row of the tables below points to the single
place where its version is declared, so there is exactly one thing to update when a tool moves.

## Tools

The `Version source` column holds `mise` for every tool pinned in the `[tools]` table of `mise.toml`.
For those rows the `Tool` column also carries the exact `mise.toml` key in backticks. The tools of the opt-in `upstream`
environment carry `mise.upstream.toml` as their `Version source` and are installed only with `MISE_ENV=upstream`;
`checkToolingInventory` compares only the `mise` rows with `mise.toml`.

| Tool                                                          | Purpose                                                                                                                               | Version source                             | Installation                                                                                                                                                                               | Used in             |
| ------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------- |
| mise                                                          | Installs and runs the pinned CLI tools                                                                                                | `mise.toml (min_version)`                  | Homebrew or the mise installer (host prerequisite); CI installs the version named by `min_version`                                                                                         | local, CI           |
| JDK                                                           | Compiles and runs the Kotlin code                                                                                                     | `.java-version`                            | mise, through `idiomatic_version_file_enable_tools`; CI uses `setup-java` on the same file                                                                                                 | local, CI           |
| Node.js                                                       | Runs Prettier for Spotless; later the frontend toolchain                                                                              | `.nvmrc`                                   | mise, through `idiomatic_version_file_enable_tools`; CI uses `setup-node` on the same file                                                                                                 | local, CI           |
| Gradle                                                        | Build tool                                                                                                                            | `gradle/wrapper/gradle-wrapper.properties` | The Gradle wrapper (`./gradlew`)                                                                                                                                                           | local, CI, hook     |
| Spotless                                                      | Formatting and licence-header checks                                                                                                  | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                                        | local, CI, hook     |
| ktfmt                                                         | Kotlin formatter run by Spotless                                                                                                      | `gradle/libs.versions.toml`                | Resolved by Spotless                                                                                                                                                                       | local, CI, hook     |
| Prettier                                                      | Formatter for Markdown, YAML and JSON run by Spotless                                                                                 | `gradle/libs.versions.toml`                | Installed by Spotless through Node.js                                                                                                                                                      | local, CI, hook     |
| detekt                                                        | Static analysis for Kotlin                                                                                                            | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                                        | local, CI           |
| Dokka                                                         | KDoc documentation generation and checks                                                                                              | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                                        | local, CI           |
| Kotlin                                                        | Language and compiler                                                                                                                 | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                                        | local, CI           |
| JUnit                                                         | Test platform                                                                                                                         | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                                              | local, CI           |
| Kotest                                                        | Assertion library                                                                                                                     | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                                              | local, CI           |
| Konsist                                                       | Architecture rules over the Kotlin sources of the repository                                                                          | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                                              | local, CI           |
| ArchUnit                                                      | Identifier rules of [ADR-0025](adr/0025-uuidv7-identifiers-from-one-generator.md) over the compiled backend production classes        | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                                              | local, CI           |
| Testcontainers                                                | Starts the containers of component and integration tests                                                                              | `gradle/libs.versions.toml`                | Dependency resolved by Gradle                                                                                                                                                              | local, CI           |
| Test container images (`image-*`)                             | Axon Server, PostgreSQL and the Ryuk reaper that the test suites start                                                                | `gradle/libs.versions.toml (image-*)`      | Pulled by Testcontainers by tag and digest                                                                                                                                                 | local, CI           |
| CycloneDX                                                     | Per-module SBOM of the runtime classpaths, read by the licence check; Phase 6 reuses it for image SBOMs                               | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                                        | local, CI           |
| Kover                                                         | Coverage of every JVM test suite of a module (aggregation and thresholds: Phase 3)                                                    | `gradle/libs.versions.toml`                | Gradle plugin resolved by the build                                                                                                                                                        | local, CI           |
| GitHub Actions                                                | CI workflows and the actions they call                                                                                                | `SHA pins in .github/workflows`            | Resolved by GitHub when a workflow runs                                                                                                                                                    | CI                  |
| git                                                           | Version control                                                                                                                       | `host (not pinned)`                        | Host package manager (host prerequisite); the minimum release the governance hooks need is enforced by `scripts/doctor.sh`                                                                 | local, CI, hook     |
| Docker-compatible engine (colima, OrbStack or Docker Desktop) | Runs containers for tests, the local Qodana run and the local stack (from Phase 2)                                                    | `host (not pinned)`                        | Host installation (host prerequisite)                                                                                                                                                      | local               |
| Docker Compose                                                | Runs the whole system locally from `compose.yaml`                                                                                     | `host (not pinned)`                        | Bundled with the Docker-compatible engine (host prerequisite)                                                                                                                              | local, CI           |
| Compose container images (`image-*`)                          | Axon Server and PostgreSQL of the local stack                                                                                         | `gradle/libs.versions.toml (image-*)`      | Pulled by Docker Compose by tag and digest, generated into `compose/versions.env`                                                                                                          | local, CI           |
| GSD                                                           | Agent workflow commands, agents and hooks for Claude Code                                                                             | `governance/gsd-version`                   | `npx -y @opengsd/gsd-core@<version from governance/gsd-version> --claude --local`; Renovate proposes new releases, adopted only after the review in [GSD updates](#gsd-updates) (AIDEV-07) | local (Claude Code) |
| Claude Code                                                   | Agent command-line client                                                                                                             | `host (not pinned)`                        | Homebrew cask `claude-code@latest`; the minimum release is enforced by `scripts/doctor.sh`                                                                                                 | local               |
| Codex CLI                                                     | Cross-AI reviewer of the GSD plan reviews and the second opinion on texts that GSD does not review ([Reviews](#reviews))              | `host (not pinned)`                        | Homebrew cask `codex`, signed in with `codex login`; `scripts/doctor.sh` checks it while `review.default_reviewers` names it                                                               | local               |
| Qodana JVM Community                                          | Runs the committed inspection profile, the Spring entry points and the pinned Axon plugin (ADR-0018) as the required `qodana` CI gate | `qodana.yaml (linter)`                     | Container image by tag and digest, run by `scripts/qodana.sh` on the Docker-compatible engine                                                                                              | local, CI           |
| Axon Framework IntelliJ plugin (`io.axoniq.ide.intellij`)     | Marks the members that only Axon Framework calls as used in the Qodana gate                                                           | `.qodana/axon-plugin.properties`           | Downloaded by version from the JetBrains Marketplace and checked against the pinned SHA-256 by `scripts/qodana.sh`; Renovate proposes new versions                                         | local, CI           |
| IntelliJ IDEA                                                 | IDE; its year.minor must equal the Qodana image tag                                                                                   | `qodana.yaml (linter year.minor)`          | Host installation (host prerequisite)                                                                                                                                                      | local               |
| gitleaks (`gitleaks`)                                         | Secret scanning                                                                                                                       | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| actionlint (`aqua:rhysd/actionlint`)                          | Lints GitHub Actions workflows                                                                                                        | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| shellcheck (`shellcheck`)                                     | Lints shell scripts                                                                                                                   | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| lefthook (`lefthook`)                                         | Git hook runner                                                                                                                       | `mise`                                     | `mise install`, then `lefthook install` once per clone                                                                                                                                     | local, hook         |
| zizmor (`zizmor`)                                             | Security linter for GitHub Actions workflows                                                                                          | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| editorconfig-checker (`editorconfig-checker`)                 | Checks files against `.editorconfig`                                                                                                  | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| Vale (`vale`)                                                 | Prose style and terminology linter for the human-facing documentation ([ADR-0019](adr/0019-prose-linting-and-spell-checking.md))      | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| typos (`typos`)                                               | Spell checker for code, comments and documentation ([ADR-0019](adr/0019-prose-linting-and-spell-checking.md))                         | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| ripgrep (`aqua:BurntSushi/ripgrep`)                           | Decides the latin-script step of scripts/lint.sh with the Unicode tables built into the pinned binary                                 | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI           |
| Google Vale style (`config/vale/styles/Google`)               | The style rules that Vale applies to the documentation                                                                                | `config/vale/README.md`                    | Vendored byte for byte from the vale-cli/Google release archive and tracked in git; nothing to install                                                                                     | local, CI, hook     |
| Claude Code settings schema (`config/json-schemas`)           | The JSON schema that Qodana and IntelliJ IDEA validate `.claude/settings.json` against                                                | `claude-code-settings.properties`          | Vendored byte for byte from SchemaStore at a pinned commit and checked against the pinned SHA-256 by `scripts/qodana.sh`; nothing to install                                               | local, CI           |
| Python (`python`)                                             | Interpreter for the pipx tools, installed from their dependency locks                                                                 | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| uv (`uv`)                                                     | Installs the pipx tools against their committed dependency locks                                                                      | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| reuse (`pipx:reuse`)                                          | REUSE licence-compliance linter                                                                                                       | `mise`                                     | `mise install` (installed with its `charset-normalizer` extra)                                                                                                                             | local, CI, hook     |
| Gradle Profiler (`github:gradle/gradle-profiler`)             | Build performance profiling                                                                                                           | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI           |
| shfmt (`aqua:mvdan/sh`)                                       | Shell script formatter run by Spotless                                                                                                | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| taplo (`aqua:tamasfe/taplo`)                                  | TOML formatter run by Spotless                                                                                                        | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| Renovate (`npm:renovate`)                                     | Validates the Renovate configuration with `renovate-config-validator`                                                                 | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI, hook     |
| jq (`jq`)                                                     | JSON processing in scripts, including the report of the latin-script step                                                             | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI           |
| GitHub CLI (`gh`)                                             | GitHub command-line client                                                                                                            | `mise`                                     | `mise install`                                                                                                                                                                             | local, CI           |
| CodeRabbit CLI (`http:coderabbit`)                            | Local review of an upstream patch before its pull request (ADR-0013)                                                                  | `mise.upstream.toml`                       | `MISE_ENV=upstream mise install` (opt-in)                                                                                                                                                  | local               |
| Context7 MCP server (`npm:@upstash/context7-mcp`)             | Current library documentation for Claude Code (Axon 5, Gradle 9, Spring Boot 4)                                                       | `mise`                                     | `mise install`                                                                                                                                                                             | local (Claude Code) |
| Playwright MCP server (`npm:@playwright/mcp`)                 | Browser-driven UI verification for Claude Code                                                                                        | `mise`                                     | `mise install`                                                                                                                                                                             | local (Claude Code) |
| Axoniq agent skills (`axoniq-app-development@axoniq`)         | Axon 5 entity, DCB, event store and testing guidance for Claude Code                                                                  | `.claude/settings.json (ref)`              | Claude Code marketplace plugin, installed once per clone with `claude plugin install axoniq-app-development@axoniq --scope project`                                                        | local (Claude Code) |
| Gradle skills (`gradle-skills@gradle-skills`)                 | Gradle build best practices and wrapper-upgrade guidance for Claude Code                                                              | `.claude/settings.json (ref)`              | Claude Code marketplace plugin, installed once per clone with `claude plugin install gradle-skills@gradle-skills --scope project`                                                          | local (Claude Code) |
| DCB skill (`dynamic-consistency-boundaries`)                  | DCB concepts and their mapping onto Axon Framework 5 and the Axon Server DCB API, for Claude Code                                     | `dynamic-consistency-boundaries/README.md` | Vendored byte for byte in `.claude/skills/dynamic-consistency-boundaries/` and tracked in git; nothing to install                                                                          | local (Claude Code) |
| Kotlin backend skills (`kotlin-backend-agent-skills`)         | Spring context and dependency diagnostics, for Claude Code                                                                            | `kotlin-backend-agent-skills.properties`   | Vendored in `.claude/skills/<name>/` with a marked project note and tracked in git; nothing to install                                                                                     | local (Claude Code) |

For a fast loop while developing, run `./gradlew test` or `./gradlew componentTest`; `./gradlew check` and
`./gradlew build` run every suite, including the integration tests and the TestKit functional tests of `build-logic` (CI
runs each of these in a parallel job of its own, and skips the TestKit suite on a pull request that changes none of its
inputs, as `scripts/ci/functional-test-inputs.sh` decides; see
[ADR-0010](adr/0010-test-levels-as-jvm-test-suites.md)). `check` and CI run the TestKit suite of `build-logic` through
`functionalTestLanes`, in four balanced single-fork lanes; `./gradlew :build-logic:functionalTest --tests ...` runs a
focused part of it in four round-robin forks (ADR-0010). In CI the `functional-test` job gives the fixtures a TestKit
home of their own through `COURSES_TESTKIT_DIR` and restores its dependency cache, which only main writes; elsewhere the
lanes share one TestKit home under `build-logic/build`. Every CI run that executes the suite uploads its XML results as
the `functional-test-results` artifact, and a failed, cancelled or hung run also uploads thread dumps of every JVM, the
TestKit daemon logs and the binary test results as `functional-test-diagnostics`.

The `architectureTest` suites of `:architecture-rules` and `:code-rules` run from `check` and scan the Kotlin sources of
the whole repository with Konsist. `:architecture-rules` (`backend/architecture-rules`) holds the DCB rules of the
backend, among them `ContractsArchitectureTest` (no framework logic in the contracts) and `MessageArchitectureTest`
(explicit message names and versions, registry tag keys), plus the catalogue generator. `:code-rules`
(`tooling/code-rules`) holds the repository-wide hygiene rules, among them `TestNamingArchitectureTest` (test suffix per
suite, block-bodied tests), `ContainerImageArchitectureTest` (no image literals) and `ScopeSanityArchitectureTest`
(every rule sees the modules it must); `BackendScopeSanityArchitectureTest` does the same for the backend scopes. The
scanned files are declared task inputs. `IdentifierArchitectureTest` is the exception to the Konsist reading: it reads
the compiled `main` classes of the backend modules with ArchUnit, so the suite of `:architecture-rules` builds those
modules first ([ADR-0025](adr/0025-uuidv7-identifiers-from-one-generator.md)).

detekt runs from `check` with type resolution. Every Kotlin compilation of a module has its own task, `detekt` followed
by the compilation name (for example `detektMain`, `detektTest`, `detektComponentTest`, and `detektFunctionalTest` in
`build-logic`), and `check` depends on each of them, so rules that need type information, such as ForbiddenVoid,
VarCouldBeVal and ImplicitDefaultLocale, fail the build. The plain `detekt` task has no sources of its own and reports
NO-SOURCE. To run detekt alone, name the compilation tasks, for example `./gradlew detektMain detektTest`. The rule set
is `config/detekt/detekt.yml`, with no baseline.

detekt analyses each module compilation at the Kotlin language and API version that its compiler uses. The detekt
Gradle plugin forwards a version to detekt only when the compile task sets one, and the modules set none, so without
help detekt would read the code with the Kotlin version of its own compiler. That compiler can be older than the
project's: detekt 2.0.0-alpha.7 runs on Kotlin 2.4.10 while the modules compile with Kotlin 2.5, and code that is valid
for the compiler, such as name-based destructuring, then comes back as compiler errors in detekt's analysis. So
`courses.kotlin-library` gives the type-resolved task of every compilation the language version of its compile task, or
the default of the Kotlin Gradle plugin when the build sets none, and the API version of the compile task, or else that
language version. No version number is written in the build, so the alignment follows the Kotlin Gradle plugin. A Kotlin
minor upgrade therefore waits for a detekt release that analyses with that Kotlin. One bridge flag remains:
`-Xname-based-destructuring=only-syntax` goes to detekt only, never to the compiler, because Kotlin 2.4.10 still marks
name-based destructuring experimental while Kotlin 2.5 made this mode stable and its default. Remove the flag in the
pull request that moves detekt to a release whose analysis runs on Kotlin 2.5 or later; 2.0.0-alpha.8 is the first.

A detekt task whose analysis reports compiler errors fails the build. When detekt's compiler cannot resolve the code it
analyses, the rules that need type information can miss findings, and detekt only prints the line `There were N compiler
errors found during analysis.` and finishes green, so a gap used to pass unnoticed. detekt has no option to fail on it
and writes the errors to no report, so `DetektCompilerErrorGate` reads that line from the output of its own task and
fails the task with a message that names the task and the count. Gradle hands a task-level output listener the output
of every task that runs at the same time, so the gate keeps only what is written on the thread that runs the actions of
its task, and a clean task stays green while another one prints the line. This holds while detekt runs inside the Gradle
process, which is the default; with the Gradle property `detekt.use.worker.api` set to `true` the output arrives on
another thread and the gate stays silent. The TestKit test `a compiler error in detekt's analysis fails detekt` pins the
header text and the thread behaviour, and the suite runs again on every change of the version catalog or the Gradle
version, so a Renovate pull request for a release that rewords the line fails. The type-resolved task of every module
compilation has the gate. The stale-suppression analysis does not: it analyses one copy of a file per suppression id,
so detekt reports the repeated declarations as errors by design, and every other compiler error would show in the type-resolved task
of the same compilation, which has the same classpath and options. To list the errors of a failing task, set `debug` to
`true` on it in a scratch copy and run it with `--rerun`. The known causes are detekt's Kotlin being older than the
project's (the alignment above), a classpath entry that is missing, and code that detekt cannot type-check without a
compiler plugin or a script definition ([UP-0016](upstream/0016-detekt-compiler-plugins.md),
[UP-0017](upstream/0017-detekt-precompiled-script-plugins.md)).

detekt and Qodana deliberately overlap. detekt is the fast local gate that runs in every build without Docker, and
Qodana is the safety net with wider forms of the same defect and the build scripts that detekt does not analyse. Both
gates keep every defect class that both report, so a fix is needed to satisfy both. The ADR-0018 amendment of
2026-11-28 lists the overlap rule by rule
([ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md#duplicates-the-same-defect-in-both-tools-42-rules)).
The amendment for detekt 2.0.0-alpha.7 re-ran the corpus for the rules that release activates by default and for the
seven rules that the config activates
([ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md#detekt-200-alpha7)).
Four detekt rules repeat Kotlin compiler warnings, which fail every module compilation, and build-logic now compiles
with warnings as errors like every module. The four rules still stay active. The `kotlin-dsl` plugin compiles build-logic
at Kotlin language version 2.2, where the compiler does not report the unnecessary `!!`, the unnecessary `?.` or the
impossible cast, and `UnusedUnaryOperator` also reports a unary operator that starts a continuation line, which no
compilation reports. The reasoning and the probe matrix are in
[ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md#compiler-warnings-in-build-logic).

Type resolution in build-logic is complete in the hand-written `.kt` sources and partial in the precompiled script
plugins, and the two are analysed by different tasks. detekt 2.0.0-alpha.7 has no Gradle script definition (re-verified
on 2026-12-13, as for alpha.6, and alpha.8 behaves the same), so the implicit `Project` receiver, the Gradle default
imports and the generated accessors of a `courses.*.gradle.kts` plugin stay unresolved and every analysis of the
scripts reports compiler errors ([UP-0017](upstream/0017-detekt-precompiled-script-plugins.md)). Rules that need type
information still report the script code whose types resolve without the receiver, which analysis without type
information would lose, so the scripts keep type-resolved analysis, in the task `detektPrecompiledScripts`, which takes
the classpath and the language version of `detektMain` and is part of `check`. It is the one detekt task of the
repository outside the compiler-error gate. `detektMain` analyses only the `.kt` files of `src/main/kotlin`, and with
`detektTest` and `detektFunctionalTest` it has the gate, so a compiler error there fails the build. A build script cannot
load classes of the build it configures, so `build-logic/build.gradle.kts` holds a verbatim copy of the gate class,
between the lines `// region DetektCompilerErrorGate` and `// endregion`, and a functional test in
`QualityGatesFunctionalTest` fails `:build-logic:check` when the copy differs from `DetektCompilerErrorGate.kt`; the
script is an input of the functional-test tasks, so a change of the copy alone reruns that test. detekt also does not
apply the SAM-with-receiver compiler plugin of `kotlin-dsl`, so the `.kt` sources pass an anonymous function with an
explicit receiver, such as `fun ExecSpec.() { ... }`, where a Gradle `Action` parameter takes a lambda
([UP-0016](upstream/0016-detekt-compiler-plugins.md)). To list the compiler errors of the scripts, set `debug.set(true)`
on `detektPrecompiledScripts` in `build-logic/build.gradle.kts` in a scratch copy and run
`./gradlew :build-logic:detektPrecompiledScripts --rerun`: every listed error must sit in a `*.gradle.kts` file. The
modules and the other compilations of build-logic report none.

A suppression of a detekt rule that no longer silences a finding fails the build. detekt drops suppressed findings
before any extension can see them and has no unused-suppression rule, so the gate lets detekt itself decide, by
mutation. Which ids count comes from the catalogue in the `detekt-core` jar of the build's detekt version
(`default-detekt-config.yml`): a rule id, an alias of a rule, the forms `<ruleSet>.<rule>` and `<ruleSet>:<rule>`, any of
these behind a `detekt.` or `detekt:` prefix, and `ALL`. For every Kotlin compilation, `staleSuppressionVariants<Name>`
writes one copy of a file per such id with only that id switched off, `detektStaleSuppression<Name>` runs the stock
detekt task over the copies with the compilation's own classpath, type resolution and the shared config, and
`checkStaleSuppressions<Name>` requires a finding of the named rule in each copy. A suppression without one is reported
as `path:line: @Suppress("id") suppresses nothing`. Because detekt applies its own configuration, a rule that is
inactive or excluded for the path never reports, so its suppression is stale too. The module task
`checkStaleSuppressions` bundles the compilations, `check` depends on it in every module, and the CI build step names
it, so a build in which no module registers it fails instead of skipping the gate. A module without such a suppression
has no copies: the analysis task reports NO-SOURCE and an unchanged rerun comes from the build cache. A forced rerun of
the two copies in the command service takes about 8 seconds, and a warm run over the whole build about 2 seconds. The
analysis task sets `ignoreFailures`, because a copy is meant to produce findings, and layers
`config/detekt/stale-suppression-variants.yml` over the shared config to switch off its console report, so a green
build does not print them; the real detekt tasks never load that file and keep reporting. To run the gate alone, use `./gradlew checkStaleSuppressions`; it runs `detektMain` and its siblings first.
build-logic cannot apply its own task classes, so `BuildLogicDetektSuppressionArchitectureTest` forbids a suppression of
a detekt rule anywhere under `build-logic/` instead.

## Planned tools

These tools are named by the tooling requirement but are introduced by later phases. Their
`Version source` is `not yet pinned (Phase N)`, and the `Installation` column names the intended
route. When a phase pins a tool, it moves the row into the main table and corrects the route if
it chose a different one. Before the phase installs the tool, the author vets it, and every package it brings, at the
package-legitimacy checkpoint of the plan, and nothing is installed before the answer.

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

- The `qodana` CI gate runs the IntelliJ IDEA inspections of the committed profile
  `.qodana/profiles/courses.xml` over the whole tree and fails on any problem (`failThreshold: 0`, no
  baseline). It is required through `ci-success`. The execute-phase post-merge and regression gates run
  `scripts/qodana.sh` after the Gradle build (ADR-0004).
- The profile is IntelliJ's `Default` plus three deviations (ADR-0018): `SameParameterValue` reports only
  private methods (`highestModifier=PRIVATE`; `PACKAGE_LOCAL` and `packageLocal` were dropped from the effective profile), so a public contract is not reported
  because of its in-project call sites, and `Annotator` also reports other highlighting problems
  (`runVisitors=true`), which surfaces compiler-level errors that the IDE shows, such as an inaccessible
  annotation. `LatestMinorVersion` (Gradle best practices) is off, because Renovate keeps the Gradle wrapper
  current with its seven-day cooldown and the inspection failed every pull request on the day a newer Gradle
  appeared (see the [Notes](#notes)). Every other Gradle inspection stays on. `checkQodanaProfile` pins the profile,
  the entry-point list and the exclude list of `qodana.yaml`, and fails on any other tool, option, switched-off
  inspection, entry point or exclusion.
- Framework annotations each have exactly one mechanism. Spring `@Bean` and `@DynamicPropertySource` are entry points: IntelliJ keeps
  entry points per project, so `scripts/qodana.sh` installs the committed `.qodana/entry-points.xml` as
  `.idea/misc.xml` of the analysed copy before Qodana starts (the Community image has no Spring plugin).
  Axon is covered only by the Axon Framework IntelliJ plugin, pinned in `.qodana/axon-plugin.properties`
  with its SHA-256; no Axon annotation is ever an entry point, so a plugin that fails to load brings the
  findings back and fails the gate. A framework entry point is never handled by suppression.
- Updating the plugin: Renovate proposes a new version (7-day cooldown, no automerge). Download the zip
  from `https://plugins.jetbrains.com/plugin/download?pluginId=io.axoniq.ide.intellij&version=<version>`,
  compute `shasum -a 256`, set `version` and `sha256` in the pin, run `scripts/qodana.sh`, and update the
  IDE plugin to the same version. The pin never takes the `renovate[bot]` governance exemption, so the pull
  request needs the `governance-approved` label.
- The settings schema: `JsonSchemaCompliance` validates `.claude/settings.json` against the schema that its `$schema`
  names, and that is the relative path `../config/json-schemas/claude-code-settings.json`, a byte for byte copy of the
  SchemaStore file ([ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md#pinned-claude-code-settings-schema)).
  Neither the gate nor the IDE reads a remote document that changes without notice.
  `config/json-schemas/claude-code-settings.properties` pins the commit and the SHA-256. Before Docker starts,
  `scripts/qodana.sh` refuses a copy that differs from the pin, a pin whose source is not a SchemaStore URL at a full
  commit, a symbolic link in place of a regular file, and any other `$schema`. `scripts/test-qodana.sh` proves each
  refusal. IntelliJ IDEA resolves a relative `$schema` against the file, so the IDE needs no configuration. Claude Code
  declares `$schema` as an optional string, so it accepts the relative value.
- Updating the settings schema: no Renovate manager tracks the copy, because the `git-refs` data source follows the head
  of a branch and no data source follows one file of a repository, and re-copying a file needs post-upgrade commands. Check
  for a newer version when `.claude/settings.json` starts to use a Claude Code field that the copy lacks, and whenever the
  minimum Claude Code release that `scripts/doctor.sh` enforces moves.
  1. Find the newest SchemaStore commit that changed `src/schemas/json/claude-code-settings.json` and is at least seven
     days old. If it is the pinned commit, there is nothing to do.
  2. Read the compare view of the file between the two commits, and get the author's approval in the pull request.
  3. Download the file by the full commit into an empty directory, and check its blob id against the GitHub contents API.
  4. Replace the copy byte for byte with that download. Never re-serialise it.
  5. Update `source` and `sha256` in the pin, run `bash scripts/test-qodana.sh` and `scripts/qodana.sh`, and give the pull
     request the `governance-approved` label.
- IDE parity rule: the year.minor of the image tag in `qodana.yaml` must equal the IntelliJ IDEA
  release used for development, and the IDE runs the same Axon Framework plugin version as the pin and
  the committed profile. An older image lacks inspections the IDE has. When Renovate proposes a new
  year.minor, update the IDE in the same step; a digest-only update needs nothing.
- To use the profile in IntelliJ IDEA without committing `.idea/`: Settings | Editor | Inspections, the
  gear next to Profile, Import Profile..., choose `.qodana/profiles/courses.xml`. The import always stores
  `courses` in the IDE, so select it, then the gear, Copy to Project, select the copy under Stored in
  Project, and delete the IDE copy. IDEA keeps the project copy under the git-ignored
  `.idea/inspectionProfiles/`, so repeat these steps after the committed file changes. The IDE needs no entry-point configuration, because
  its bundled Spring plugin and the Axon Framework plugin already treat these members as used.
- Two exclusions keep the gate quiet without hiding real findings. Build output and generated Kotlin
  DSL accessors are excluded, and `EditorConfigOptionRedundancy` is excluded for `.editorconfig`, because INFRA-14
  requires it to define settings for every file type explicitly. `checkQodanaProfile` pins the exclude list against
  the policy in `courses.governance.gradle.kts`, so a new module adds its build directory in both places in the same
  pull request: to `qodana.yaml` and to the `All` entry of the policy. Only directory prefixes work, because a glob
  excludes nothing in this Qodana CLI and the `inspections:` key aborts the run. The reader accepts one fixed shape
  and reports any other line by number. The overlap with detekt is not excluded on the Qodana side
  ([ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md)).
- The policy is to fix a finding. When the fix reads worse, add `@Suppress("<InspectionId>")` with a
  reason comment. Qodana's `RedundantSuppression` reports a suppression of an IntelliJ inspection id
  (`UnstableApiUsage`, `ConvertCallChainIntoSequence`) once nothing under it is reported any more, in production
  code, tests and build scripts alike, so the gate fails. A suppression of a Kotlin compiler diagnostic
  (`UNCHECKED_CAST`, `UNUSED_PARAMETER`) is not allowed, because no gate reports one that has gone stale:
  Qodana, the Kotlin compiler and detekt all stay silent (quick task 261127-va6). The architecture rule
  `CompilerSuppressionArchitectureTest` fails `check` on any `@Suppress` or `@file:Suppress` whose id names a
  compiler diagnostic, in every Kotlin source and script of the repository, in any spelling the compiler
  matches: any letter case, and the catch-all keys `warnings`, `infos` and `errors`. A real exception goes into
  the allowlist of that rule with a reason. A suppression of a detekt rule id (`TooGenericExceptionCaught`) is verified
  by `checkStaleSuppressions` in every module, and it is forbidden under `build-logic/` by
  `BuildLogicDetektSuppressionArchitectureTest`, because build-logic's own build script cannot apply the gate's task
  classes. An id that IntelliJ and detekt both honour (`unused`, `RedundantVisibilityModifier`, `ALL`) counts as a
  detekt id, so it must silence a detekt finding where it stands, and a finding that only IntelliJ reports under such an
  id is fixed in the code. A suppression uses the id of the tool that reports the finding, so where detekt and Qodana
  both report a site, both ids are needed, each kept honest by its own gate (`checkStaleSuppressions` and
  `RedundantSuppression`); fixing the finding stays the default. detekt does not analyse module build scripts or `scripts/**/*.kts`, so a detekt id there never
  takes effect and no gate reports it: do not write one.
- Local run: `scripts/qodana.sh` analyses the committed HEAD with the same image and flags as CI, in
  `QODANA_WORK_DIR`. The first run takes about half an hour (a multi-GB image, Gradle and JDK
  downloads), later runs a few minutes. The work directory holds `cache/gradle` (the Gradle home, shared
  and kept), `cache/analysis/<key>` (Qodana's own cache, named by the git blob of the entry-point list and
  emptied before every run, because a warm one made Qodana skip the Gradle sync), `plugins/` (the
  checksum-verified plugin zip) and `results/`. On colima the work directory must be under `$HOME`.

## Lint

`scripts/lint.sh` holds every check of the CI Lint job (ADR-0036). The job runs it with `--ci`, and you run it before a
push, so the local run and the job cannot drift apart. It lints every tracked file, whatever your change touched. The
pre-commit hook screens only the staged files, so it does not replace the script. Commit first and then run:

```shell
mise x -- scripts/lint.sh
```

- **Steps.** Fourteen, in this order: `actionlint`, `zizmor`, `shellcheck`, `editorconfig`, `reuse`, `typos`, `vale`,
  `latin-script` (letters outside the Latin script in every tracked file, see **Latin script** below), `claude-md` (the
  generated sections of `.claude/CLAUDE.md` against their sources, see **Generated CLAUDE.md sections** below),
  `link-cycles` (cycles in the links between the Markdown artifacts, see **Link cycles** below), `eol` (line endings and
  attributes, checked on a copy of the index), `renovate`, `compose` (validates the compose files) and `shell-tests`
  (every tracked `scripts/test-*.sh` and `scripts/*/test-*.sh`, each run in the environment of a runner, see **Shell
  tests** below). Each step but `latin-script`, `claude-md` and `link-cycles` holds the command that the job ran as a
  separate workflow step before 2026-12-10. Name steps to run only those, for example
  `mise x -- scripts/lint.sh typos vale`; they still run in the order above. `--skip <step>` runs every step except the
  named one (repeatable, and not combined with step names); the output and the summary name each excluded step.
  `--list` prints the step ids and `--print-tools` prints the mise tools the job installs.
- **Local fallbacks.** Three checks cannot always run on a developer machine, and each one prints a notice and appears in
  the summary. Without a GitHub token (`GH_TOKEN`, `GITHUB_TOKEN` or `gh auth token`), `zizmor` runs with `--offline`
  and skips its online audits. Without docker or its compose plugin, `compose` is skipped. While tracked files differ
  from `HEAD`, `eol` is skipped, because it re-adds the working tree: commit first. A run with a fallback ends with
  `PARTIAL`, and it is not equivalent to the job.
- **`--ci` never skips.** The Lint job passes `--ci`: a missing token or docker fails the step instead of skipping it,
  and `eol` always runs. The job has two workflow steps: `scripts/lint.sh --ci zizmor`, the only step with the job
  token in its environment, and `scripts/lint.sh --ci --skip zizmor`, which runs every other check with no token at all.
  `scripts/test-lint.sh` proves that the two together cover every step once.
- **The token.** The script reads `GH_TOKEN`, `GITHUB_TOKEN` or `gh auth token` only when `zizmor` is selected, never
  prints it, and removes both variables from the environment on every run, so no tool inherits them: `zizmor` alone receives the value.
- **Latin script.** Every artifact of the repository is in English (`.claude/CLAUDE.md`, Constraints), and this step is
  the mechanical check of that rule. It fails on a letter, in Unicode category L, whose Script is none of Latin, Common
  and Inherited. Latin letters with diacritics pass, and so do the Common letters (the micro sign U+00B5 and U+2139 occur
  in the planning files), punctuation, symbols and combining marks. A finding is one line per occurrence, in the form
  `<path>:<line>:<column>: U+XXXX`, with the column counted in characters. It names the code point and not the letter,
  because the code point identifies it exactly and no pinned tool gives names. Every printed path is escaped, a
  character outside printable ASCII being written as `<U+XXXX>`, so the output is ASCII only and a file name cannot
  forge a report line.
  - _Scope._ Every tracked file, the planning artifacts under `.planning/` and the agent files under `.claude/` included,
    unlike typos and Vale. Those two exclude them because of generated noise. This rule has no such noise there, and the
    planning artifacts are where text from chat sessions lands (decisions, quotes, todo titles), so they are the likeliest
    place for a phrase in a language other than English to slip in. Excluding them would leave the gate blind where it
    matters most.
  - _Binaries and encoding._ A tracked file that holds a NUL byte is binary and skipped, which is ripgrep's own test.
    The step applies it explicitly, because ripgrep searches a file named on its command line even when it looks binary.
    A text file that is not valid UTF-8 fails the step with its first ill-formed line, because ripgrep never matches an
    ill-formed byte and the file would pass unread; its letters are not reported until it is fixed. File names go through
    the same two checks, including the names of binaries and symlinks, and a name has no allowlist: rename the file.
  - _The allowlist._ `governance/latin-script-allowlist.txt` lists, per repository path, the exact code points that the
    file may hold, each entry under a comment with its reason. It names code points and not letters, so a reviewer sees
    which letter is allowed and the file stays free of the letters it excuses. An entry covers its own file only. The
    step fails on an entry that is malformed, listed twice, names a code point that the step would not flag, names a path
    that is not a tracked text file or lists a code point that the file no longer holds, so the list cannot outgrow the
    tree. When the step reports a letter, translate the text; keep a code point in the allowlist only for test data, a
    proper name or quoted upstream text.
  - _The tools._ ripgrep decides, with the Unicode tables that are built into the pinned binary, so a local run and the
    Lint job give the same verdict. A Renovate update of ripgrep can change the verdict only on its own pull request,
    where the step runs over the whole tree. jq turns the JSON of ripgrep into the report and consults no Unicode
    property. Both are in the tool list of the script and in the `install_args` of the job, so run the script through
    `mise x --`. A personal ripgrep configuration and a personal `~/.jq` change nothing.
- **Shell tests.** A shell test starts every script of the repository that it runs (any bash script whose name ends in
  `.sh` and does not start with `test-`, and any copy of one) with `env -i` followed by an explicit allowlist: `PATH`
  with the fakes first and then a directory of links to the real tools that the script and the fakes run, `bash` and
  `env` included, because a fake that starts with `#!/usr/bin/env bash` exits 127 without them, a `HOME` and a `TMPDIR`
  inside the test's own temporary directory when the script or a tool it runs reads them, the git isolation pair
  `GIT_CONFIG_NOSYSTEM=1` and `GIT_CONFIG_GLOBAL=/dev/null` when the script runs git (`env -i` drops exported
  variables), a locale only when a case depends on it, with a comment that names the dependency, and the variables of
  the case itself. Nothing else. The reason is that a runner exports the `GITHUB_*`
  variables to every step, so a test that inherits its environment passes on a workstation and fails in CI, as the wait
  test of the Scorecard workflow did when a case removed `GITHUB_REPOSITORY` and `GITHUB_SHA` from a list of names. A
  test that builds the environment from nothing behaves the same on every machine. The `shell-tests` step enforces the
  rule on every run, locally and in the job, and the check does not read the test source. The step runs each test with
  the variables of a runner set to decoys (`GITHUB_ACTIONS`, `CI`, `GITHUB_REPOSITORY`, `GITHUB_SHA`, `GITHUB_BASE_REF`,
  `GITHUB_HEAD_REF`, `GITHUB_EVENT_NAME`, `GITHUB_OUTPUT`, `GITHUB_STEP_SUMMARY`, `GITHUB_ENV`, `GITHUB_PATH`,
  `GITHUB_STATE`, `RUNNER_TEMP` and `JAVA_HOME`, where the files and directories lie in a temporary directory of the
  step), and with `BASH_ENV` pointing at a hook file. bash sources that file in every process that inherits it, and
  `env -i` drops it, so only a script that a test started with a cleared environment never loads it. At the first
  command of a started script the hook records the test and the script when the script's name ends in `.sh` and does
  not start with `test-`. The step prints one line `inherited environment: <test> started <script>` per recorded pair
  and fails, even when every test passed. Neither token variable is a decoy, because `lint.sh` removes `GH_TOKEN` and
  `GITHUB_TOKEN` before any step runs: no test sees a token. The limits of the check: it reports the scripts that a test
  starts with bash, not `bash -c` commands, executables without a `.sh` name or the scripts that a script under test
  starts in turn (a grandchild), and a test that removes `BASH_ENV` escapes it, which a review has to catch. To run one
  test alone, use `mise x -- bash scripts/<dir>/test-<name>.sh`: it has neither the decoys nor the hook, so export
  runner variables yourself to reproduce a CI failure, or run the whole step. `scripts/test-lint.sh` proves the step
  with fixture repositories: a test that starts its script through `env -i` passes, and a test that starts it plainly,
  through an assignment prefix and its shebang, through an `env` that only removes some variables, or as a copy in a
  temporary directory fails the step with one report line each. A case aimed at one check asserts that check's own
  message, because a skip or failure notice of another step can match a looser pattern.
- **Generated CLAUDE.md sections.** Agents read `.claude/CLAUDE.md` at the start of every session, and GSD writes
  seven blocks of it between `<!-- GSD:<name>-start ... -->` and `<!-- GSD:<name>-end -->` markers: Project, Technology
  Stack, Conventions, Architecture, Project Skills, GSD Workflow Enforcement and Developer Profile. Each block copies a
  source (the list below names them), so a block that is stale or edited by hand tells every later session something
  the source does not say. The `claude-md` step catches that. It copies the file without its Developer Profile block,
  runs `generate-claude-md` of the pinned GSD on the copy, and compares every block of the copy with the committed one by
  name, the start marker (its `source:` value) included. It never writes `.claude/CLAUDE.md`, it compares no text outside
  the markers, and no list of expected differences exists: any difference fails the step. A failure names the block,
  prints a `diff -u` of the committed text and the generated text, and says where the text belongs:
  - _Project_: `.planning/PROJECT.md` (its title and the sections What This Is, Core Value and Constraints).
  - _Technology Stack_, _Conventions_ and _Architecture_: `STACK.md`, `CONVENTIONS.md` and `ARCHITECTURE.md` of the
    codebase map in `.planning/codebase/`, which [ADR-0028](adr/0028-generated-claude-md-sections.md) names as their
    source.
  - _Project Skills_: the `description` in the front matter of each skill's `SKILL.md`.
  - _GSD Workflow Enforcement_: GSD's built-in text, which this repository cannot edit.
  - _Developer Profile_: GSD's placeholder. A generated profile describes a person, and the repository holds no personal
    facts, so the block is compared with the placeholder that GSD writes when a file has none.

  Text of your own goes outside the markers, or into the source of the block. The hook
  `scripts/governance/deny-claude-md-managed-edit.sh` denies an Edit, Write or MultiEdit that would change text between
  the markers of a file named `CLAUDE.md` and says where the text belongs, so an agent learns it before the edit
  ([ADR-0028](adr/0028-generated-claude-md-sections.md)); a write made from a shell is caught by this step only. To fix
  a failure, run `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` on the committed file and commit the
  result. GSD changes only the lines whose source changed, so regenerate the file in place and never from a fresh one.
  The step fails and never skips, locally and under `--ci`, when:
  - `.claude/CLAUDE.md` is missing, or `governance/gsd-version` does not hold one plain version;
  - no GSD installation exists, or `runtime-identity` does not report `@opengsd/gsd-core` at the version of the pin. The
    text depends on the GSD release, so the message names `npx -y @opengsd/gsd-core@<pin> --claude --local`;
  - the generator fails (its standard error is printed) or reports an action other than `updated`;
  - a block fell back to GSD's placeholder text because its source is missing (the message names the source);
  - a marker is malformed: a start inside a block, a block twice, an end without a start or of another block, or a block
    without an end (the message names the line). A marker is a whole line, so a marker mentioned inside a sentence is
    none;
  - a block exists on one side only, or has a name that `generate-claude-md` does not write;
  - an untracked skill, not named `gsd-*`, sits in a skill directory of the generator (`.claude/skills`,
    `.agents/skills`, `.cursor/skills`, `.github/skills`, `.codex/skills`): it would enter the Project Skills table
    here and not in CI.

  node runs under `env -i` with `PATH`, `HOME` and a `GSD_HOME` that is an empty directory of the step, so no
  `~/.gsd/defaults.json`, `GSD_RUNTIME` or `GSD_WORKSTREAM` changes the text. The installation is not committed (see
  [GSD updates](#gsd-updates)), so a linked worktree, including an agent worktree, uses the one of its main checkout and
  prints a notice. The Lint job has a workflow step of its own that fetches the pin before the checks: it accepts only a
  plain version in `governance/gsd-version`, runs `npm pack --ignore-scripts` (npm checks the tarball against the
  integrity value of the registry, runs no lifecycle script and installs no dependency), unpacks only `package/gsd-core`
  into the ignored `.claude/gsd-core/` and writes `VERSION` from the `package.json` of the tarball, as the installer
  does. That step has no token. A GSD pin bump and a new or changed project skill therefore regenerate the whole file in
  the same change (see [GSD updates](#gsd-updates) and [Tracked Claude Code files](#tracked-claude-code-files)).

- **Link cycles.** The `link-cycles` step lists the tracked files with `git`, reads every Markdown file with POSIX
  `awk`, `sort`, `sed` and `mktemp`, so it needs no tool from mise, and fails when the links between the artifacts form
  a cycle.
  What counts as a link, which files are artifacts and which are records
  at the bottom of the graph are defined in
  [ADR-0029](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md), and the step restates none of it. A
  failure prints each cycle with one line per link in it, `<from> -> <to>:` and the file and line of every link, and
  never prints file contents. To resolve one, keep the link of the artifact that uses what the other one owns, and drop
  the link that only mentions the other: an inventory entry, a routing line or a pointer to where something is
  described. When the link to drop sits in a file that a GSD workflow regenerates, drop the other side's link instead.
- **Output.** One result line per step, then a summary with the counts, each skip and each partial step with its
  reason, and the failed steps. Every step runs even when an earlier one failed. The exit code is 0 when no step failed,
  1 when a step failed or a tool is missing, and 2 for a usage error. Under GitHub Actions each step is a log group, a
  failed step is an error annotation, and the step summary of the job holds a table of the steps with their seconds.
- **It installs nothing.** The script calls the tools by their bare names and never calls mise. A missing tool fails
  the run before any step starts, with `mise install` as the fix: run the script as `mise x -- scripts/lint.sh`. The
  `claude-md` step needs `node` and the GSD installation of the checkout, or of its main checkout in a linked worktree;
  it installs neither.
- **Governance.** `scripts/lint.sh` is a governed path, because an edit to it alone can drop a check while the job
  stays green, so a change needs the `governance-approved` label. `scripts/test-lint.sh` guards it: it fails when the
  tool list differs from the `install_args` of the Lint job, when the job's two `scripts/lint.sh --ci` invocations stop
  covering every step once, when the token reaches a step other than `zizmor`, or when the workflow step that fetches
  the pinned GSD changes (it checks that step against the real workflow). It checks every step with fake tools, except
  that the `latin-script` cases run the real `rg` and `jq` on fixture repositories, the `link-cycles` cases run the real
  `awk` and `sort` on them, and the `claude-md` cases use a fake `node` as the generator. The allowlist of that step
  lives under the governed `governance/` directory.
- **Not part of it.** Qodana runs separately, through `scripts/qodana.sh` (see [Qodana](#qodana)).

## Prose and spelling

Two gates check the words of the repository (ADR-0019). Vale lints the human-facing documentation, and typos checks the
spelling of every tracked file, code and comments included. Both tools are pinned in `mise.toml`, and the Google style
that Vale applies is vendored under `config/vale/styles/Google`, so a lint run downloads nothing.

- **Where they run.** The pre-commit hook runs both on the staged files (`typos` on every staged file, `vale` on every
  staged Markdown file). The CI Lint job runs both over every tracked file. A finding that is an error fails the hook
  and the job; a warning is shown and does not fail.
- **Run them locally.** `mise x -- scripts/lint.sh typos vale` runs both over every tracked file, as the Lint job does
  (see [Lint](#lint)).
- **Scope of Vale.** `README.md`, `docs/**/*.md` and `.github/**/*.md`, selected by the section header of `.vale.ini`;
  both entry points pass every Markdown file and Vale lints only the matched ones. A new root-level document, such as a
  community file, joins the scope by an edit of that header. The planning artifacts under `.planning/` and the agent
  files under `.claude/` are not linted.
- **Scope of typos.** Every tracked file except the exclusions of `_typos.toml`: the planning artifacts, the vendored
  copies (the DCB skill and the Google style), the TypeID test vectors, the licence texts, generated files and
  lockfiles, rendered diagrams, the changelog and binaries. Each exclusion has its reason in the file.
- **Severity.** `.vale.ini` sets the level of every Google rule, and a comment gives the reason for each rule that is a
  warning or off. The Courses rule `Axoniq` and the vocabulary rules are errors.
- **A finding.** Resolve it in this order: fix the text if it is a real mistake, and reword a coined word form
  (`unsubscriptions`, `tokened`, `unguessability`) or a Google style finding (future tense, first person, the Latin
  abbreviations) instead of adding it to the vocabulary; put a command, path, flag, key or
  identifier in a code span; add a product, tool or person name to `accept.txt` as an exact entry, spelled as the
  product's own documentation spells it; add a generic technical word as a `(?i)` entry; add a form that is always
  wrong to `reject.txt`; for typos, add the narrowest `extend-ignore-re` pattern that silences exactly one finding, with
  a comment. Never switch off a file or a block.
- **Line width.** Prettier keeps the line breaks of Markdown prose (`proseWrap: preserve`), so no gate holds prose to 120
  columns. Wrap new prose by hand like the text around it, or reflow a whole file once with the Prettier option
  `--prose-wrap always`, whose result Spotless keeps.
- **Governance.** `.vale.ini`, the vendored Google style, the project rules in `config/vale/styles/Courses` and
  `_typos.toml` are governed paths, so a change needs the `governance-approved` label. The vocabulary under
  `config/vale/styles/config/vocabularies` is not governed: adding a term needs no label.
- **Language.** The prose is British English, for example licence, behaviour and analyse. Upstream issue drafts follow
  the upstream project's templates. Letters outside the Latin script fail the `latin-script` step ([Lint](#lint)).
- **The vendored style.** `config/vale/README.md` holds the pinned release, the verification and the update procedure.

## Docker engine and Testcontainers

Any Docker-compatible engine works, because the tests, the compose stack, the buildpack builds and the local Qodana run
need only a reachable Docker API. colima is the engine this repository was verified on. Docker Desktop is supported
through the automatic detection of Testcontainers; that half is documented here but not verified, because no Docker
Desktop is available on the author's machine.

- colima, the verified setup:
  - `~/.testcontainers.properties` holds `tc.host=unix:///var/run/docker.sock`. Testcontainers has no docker-context
    discovery, so it gets the colima daemon explicitly. The `/var/run` path is the daemon socket inside the VM, so Ryuk
    can mount it. `scripts/doctor.sh` reports the `tc.host` and `docker.host` keys by name and never their values.
  - `network.dns` in the colima configuration lists at least one resolver (`colima start --dns <address>`), because a
    profile without explicit resolvers once stalled Go DNS lookups in containers for about 10 s each and broke the
    buildpack downloads; a clean profile did not reproduce it ([UP-0011](upstream/0011-colima-aaaa-dns.md)).
  - Either image store works. The classic store (`docker.features.containerd-snapshotter: false`) is the one this
    repository was verified on. The containerd store needs Docker Engine 29.9.0 or newer, because older engines cannot
    export the Paketo noble run image
    ([UP-0012](upstream/0012-docker-containerd-platform-export.md)). `doctor` reports which store is active and warns
    when the containerd store runs on an engine older than 29.9.0 or on a version it cannot compare.
- colima, the documented Testcontainers alternative: start colima with `--network-address`, export `DOCKER_HOST` with the
  colima socket (`unix://$HOME/.colima/default/docker.sock`), `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock`
  and `TESTCONTAINERS_HOST_OVERRIDE` with the address from `colima ls -j`.
- Docker Desktop needs no setting: Testcontainers finds its socket by itself.
- Ryuk, the reaper that removes the containers of a crashed test run, stays enabled. Its image is pinned in the version
  catalog (`image-ryuk`) and reaches Testcontainers through `TESTCONTAINERS_RYUK_CONTAINER_IMAGE`, in the test suites and
  in the `doctor` probe alike. `doctor` warns when Ryuk is disabled.

## Environment check (doctor)

`scripts/doctor.sh` diagnoses the environment and prints every check as `ok`, `warn`, `fail` or `skip`, with the exact
command that fixes it. It exits with a non-zero status when a check fails, and it never changes anything: it installs,
updates, starts and deletes nothing, and it never prints a secret (the Platform token is only classified as set, empty or
absent). It runs as many checks as it can instead of stopping at the first failure.

- The script itself runs the checks that must work before Gradle can start, and the ones Gradle does not own: mise and
  its pinned tools, a Java runtime for the Gradle wrapper, the Docker engine and its image store, the Testcontainers
  settings, the pinned GSD installation against the hashes of its manifest (modified hooks and unexpected files fail),
  the global GSD defaults, the project GSD capabilities (the `gsd-capabilities` step: every source under
  `governance/gsd-capabilities` is installed and active for this checkout, the installed copy equals the source, and
  `loop render-hooks` lists its hook), the
  MCP servers, the Platform token, colima, the Claude Code release, the project's Claude Code
  plugins (every plugin enabled in `.claude/settings.json` has an install for this clone), the Codex CLI while
  `review.default_reviewers` in `.planning/config.json` names it, the git release the governance hooks need, the tracked
  `.claude/` files and the upstream-removal reminder: every `docs/upstream` record
  whose status is `fixed-upstream` while its workaround markers remain in a tracked file is listed with its removal
  criteria, whatever its product (a warning, never a failure).
- `./gradlew doctor` runs the rest, so that every check has one implementation: the Node.js major
  (`verifyNodeVersion`), the formatter binaries (`verifyShfmt`, `verifyTaplo`), the daemon JVM criteria
  (`checkDaemonJvm`) and Testcontainers connectivity through the Testcontainers library itself
  (`testcontainersProbe`). The script calls it last, with `--continue`, so every failure shows its task's own fix hint.
  Without a Java runtime the script reports that as the failure and skips this step.
- `scripts/doctor.sh --ci` is what the `Doctor` CI job runs. It skips the checks that only make sense on a developer
  machine: GSD, the global GSD defaults, the project GSD capabilities, the MCP servers, the Platform token, colima, the Claude Code release, the
  Claude Code plugins, the Codex CLI and the git release the governance hooks need. The tracked-file checks (`.claude/` and upstream-removal) read only repository
  files, so they run in `--ci` too.
- The `gsd-defaults` step warns while `~/.gsd/defaults.json` sets any key. Since GSD 1.23.0, GSD fills several keys that
  `.planning/config.json` leaves unset from that machine-wide file, and installing GSD for another runtime writes keys
  such as `runtime` and `resolve_model_ids` into it. The project sets those two keys explicitly
  ([ADR-0004](adr/0004-gsd-configuration.md)), so they never come from the machine. Review the other keys the step lists
  and delete those this project must not inherit, as the fix hint says.
- The `gsd` check belongs to the main checkout. `.claude/gsd-*` is git-ignored, so a linked worktree has no GSD
  installation of its own: there `gsd` fails with ".claude/gsd-file-manifest.json is missing, so GSD is not installed"
  and `gsd-capabilities` skips. The install command that the failure prints would put GSD into the worktree and is not
  the fix, because GSD commands in a worktree already run the copy of the main checkout. A worktree has its own project
  capabilities, though, and `gsd-capabilities` in the main checkout says nothing about them. In a worktree that ships,
  check the capability with `loop render-hooks ship:pre --raw` (see
  [Knowledge reconciliation](#knowledge-reconciliation)). The worktrees of GSD executors never ship and need neither.

## MCP servers

- Project-scope MCP servers live in `.mcp.json` and start from the mise-installed binaries
  (`mise x -- context7-mcp`, `mise x -- playwright-mcp`), so each one is pinned once, in `mise.toml`.
  Each user approves them in Claude Code the first time it asks; the repository never pre-approves
  them (`claude mcp list` shows them as pending until then).
- Context7 works without a key. To lift its rate limit, export `CONTEXT7_API_KEY` in your own
  environment; `.mcp.json` carries no `env` block and no secret.
- Playwright MCP runs `--isolated` (in-memory browser profile) and writes its output to
  `.playwright-mcp/`, which is git-ignored. Install the browser once, through the server's
  `browser_install` tool or the Playwright install command for the bundled version.
- Personal servers are never committed. Add the IntelliJ MCP server and, if you want it, the GitHub
  MCP server in local scope: `claude mcp add --scope local <name> ...`.
- Updates arrive as Renovate pull requests. They are never automerged: read the changelog, run
  `claude mcp list`, and merge by hand.

## GSD updates

- Only the pin `governance/gsd-version` is committed. The installation under `.claude/` (commands, agents, hooks,
  `gsd-core`) is ignored. Doctor's `gsd` step (local only, skipped by `--ci`) checks that the installed version equals
  the pin and that every file matches the hashes of the release manifest.
- Renovate is the signal. A regex custom manager reads the pin as the npm package `@opengsd/gsd-core`.
  Like every npm update, the pin waits the repository's seven-day minimum release age, which a package rule restores
  because `config:best-practices` lowers npm packages to three days. The pull request comes from a
  `renovate/opengsd-gsd-core-*` branch, carries `deps` and `deps:npm`, is never automerged, changes only the pin, and
  its body repeats the steps below.
- The governance decision, stated plainly: `governance/**` is governed, and the `renovate[bot]` version-only exemption
  of `scripts/governance/check-pr.sh` deliberately does not cover the pin (`NEVER_EXEMPT_PATHS`,
  [ADR-0041](adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md)). A GSD release replaces hooks that
  execute in the maintainer's Claude Code session, so the pull request needs the `governance-approved` label from a
  human.
- Before merging:
  1. Read the release notes, in the pull request body or in the changelog that `/gsd-update` shows.
  2. Review the hook diff with
     `npm diff --ignore-scripts --diff=@opengsd/gsd-core@<old> --diff=@opengsd/gsd-core@<new> hooks`, which runs no
     package scripts.
  3. Check out the pull request branch (`gh pr checkout <number>`) and install the release with
     `npx -y @opengsd/gsd-core@<new> --claude --local`, or with `/gsd-update` only when the release it offers is exactly
     `<new>`.
  4. Run `scripts/doctor.sh` until `gsd` and `gsd-capabilities` report ok.
  5. Regenerate `.claude/CLAUDE.md` with the new release, `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`,
     read the diff and commit it to the branch. The `claude-md` lint step compares the file with the output of the
     pinned release and fails until they match (see [Lint](#lint)).
  6. When the release leaves the `engines.gsd` range of a project capability, check its contribution with
     `loop render-hooks ship:pre --raw` and raise the range in the same pull request, then run
     `capability update <id> --scope project --yes` (doctor prints it): an install is refused by the same range. See
     [Knowledge reconciliation](#knowledge-reconciliation).
  7. Add `governance-approved` and merge by hand.
- After merging, every other checkout's doctor fails with "installed GSD <old> differs from `governance/gsd-version`
  <new>" and prints the reinstall command for `<pin>` as its fix. Run it and re-run doctor. An installation ahead of the
  pin fails the same way, so a new release reaches a checkout only through the pin.
- Security pull requests: Renovate skips the cooldown for a vulnerability fix, but the rule never automerges and the
  label is still required.

## Reviews

The reviews of this repository cover different kinds of work, and none replaces another.

**Which review covers what.**

- Phase plans: run `/gsd-review --phase N` after `/gsd-plan-phase N`. Codex reviews as the default reviewer
  ([ADR-0004](adr/0004-gsd-configuration.md)), GSD writes `NN-REVIEWS.md`, and `/gsd-plan-phase N --reviews` applies it.
  When the review raises many findings, `/gsd-plan-review-convergence N` alternates review and planning rounds until no
  HIGH concern is left.
- Quick tasks: `/gsd-quick --validate` adds the plan checker (up to two revision rounds) and a verification after the
  execution. `--full` adds discussion and research on top. GSD's cross-AI review covers phase plans only.
- Texts that GSD does not review: upstream issue, comment and pull request drafts
  ([ADR-0013](adr/0013-upstream-records-and-workaround-markers.md)), and decision documents that put options to the
  author. An independent fresh agent reviews them, and Codex gives a second opinion. Both reviews run, and neither
  replaces the other. For an upstream issue draft, both briefs ask the reviewers to check the facts, to cut what a user
  who hit the problem would not write, and to add only what makes the meaning fuller or clearer for the reader, never
  analysis or evidence chains, which stay in the record
  ([ADR-0013](adr/0013-upstream-records-and-workaround-markers.md), amendment of 2026-12-12). Each of these texts also
  gets the reader pass of the `writing-for-readers` skill (see "The reader pass" below).
- Every review of a new or changed skill, document, ADR or template also answers the review question in the Confirmation
  section of [ADR-0029](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md).

**Why Codex.** It is a model of another family. GSD skips the Claude lane when it runs inside Claude Code, so a setup
with Claude alone gives the plan reviews no cross-model review.

**Which Claude model.** The fresh agent runs on Claude Opus by default: its fact passes are Agent calls with
`model: "opus"`, and its reader passes run `claude -p` with `--model opus` (the commands are under "The reader pass"
below). It runs on Claude Fable (`fable`) only when the author asks for it. The default comes from the review stage of
UP-0035 (quick task 261214-ad2, 2026-12-14), where the fresh-agent passes ran on Fable: each fact pass took about
130,000 to 180,000 tokens, there were three rounds, and together they hit the usage limits too hard. The independence
of the reviews does not suffer, because the second view comes from Codex, a model of another family (the paragraph
above). On those reviews Fable found the design-level problems and Codex found the task-level cases that Fable missed,
so Opus and Codex stay the independent pair at a lower cost. No review brief in a project skill names a model, so a
change of the model is made here.

**Setup.** Install the CLI with `brew install --cask codex`, sign in with `codex login` (a ChatGPT sign-in in the
browser), and check the state with `codex login status`. `scripts/doctor.sh` checks the installation while
`review.default_reviewers` in `.planning/config.json` names codex. The CLI is a host tool, like Claude Code: mise does not
pin it, because GSD looks for it on `PATH` in the Claude Code session and a pin in `mise.toml` would put it into CI,
which never runs Codex. The project pins the model and the reasoning effort (`review.models.codex` is `gpt-6.2-sol`,
`review.effort.codex` is `high`), so `~/.codex/config.toml` does not decide them. Keep `sandbox_mode` there unset or
`read-only`.

**Running `/gsd-review` in Claude Code.** The lane runs up to 20 minutes. The project settings raise
`BASH_MAX_TIMEOUT_MS` to 1800000, so give the Bash call that runs the lane loop `timeout: 1800000`. GSD refuses, and
never trims, a prompt above 65% of the window in `review.context_window_tokens.codex` (500000, so 325,000 tokens by GSD's
estimate, which is the prompt's length in characters divided by 4). The Codex CLI sets a lower limit: codex-cli 0.177.4
refuses a turn whose input exceeds 1,048,576 characters (`input_too_large`, quick task 261215-fy2), which is 262,144
tokens by the same estimate. A prompt between the two limits passes GSD and fails in the CLI, so 262,144 is the
effective limit of the lane. A phase of Phase 3's size, about 221,000 tokens, fits.

**`AGENTS.md`.** Codex reads it in every run in this repository. The first rule says that the final message of
`codex exec`, which GSD stores as `REVIEWS.md`, is a repository file written in English. The second rule tells Codex
never to open, read, print or quote `.env` or any other git-ignored file that can hold secrets.

**The second opinion.** Run it from any directory. The command is verified against `codex exec --help` of codex-cli
0.175.0 (2026-12-10):

```bash
REVIEW_DIR=$(mktemp -d)
# write the request to "$REVIEW_DIR/prompt.md"
codex exec --sandbox read-only --ephemeral --model gpt-6.2-sol -c model_reasoning_effort=high --cd <directory> \
  --output-last-message "$REVIEW_DIR/review.md" - <"$REVIEW_DIR/prompt.md"
```

`--sandbox read-only` confines the commands that Codex runs, `--ephemeral` keeps no session files on disk, `--cd` sets
the working directory (this repository's root for a draft, the upstream clone for a patch), `--output-last-message`
writes the review to a file, and `-` reads the request from standard input. `--model` and `-c model_reasoning_effort`
match the GSD lane (`review.models.codex`, `review.effort.codex`); change them together with those keys. Pass no option
that widens or bypasses the sandbox, the approvals or the project trust.

The request holds:

- the draft, or for a patch the merge base to diff against and the pull request text;
- the instruction to verify every claim against the code and the record, to cite `path:line` and to rate each finding
  HIGH, MEDIUM or LOW;
- for an upstream issue draft, the instruction to check the facts, to cut what a user who hit the problem would not
  write, and to add only what makes the meaning fuller or clearer for the reader, never analysis or evidence chains,
  which stay in the record;
- the sentence "Write the review in English: it is stored as a file of a repository.";
- the sentence "Never open, read, print or quote `.env` or any other git-ignored file that can hold secrets."

Both sentences are needed, because a run in an upstream clone does not see this repository's `AGENTS.md`. Triage each
finding: fix it or answer it with a reason. Every finding, on an issue draft too, counts when the change makes the
meaning fuller or clearer for the reader, with no length norm; the analysis, the evidence chains and the history of the
work stay in the record ([ADR-0013](adr/0013-upstream-records-and-workaround-markers.md), amendment of 2026-12-12). List
the findings next to the fresh-agent findings in the summary of the task that applies the reviews. The author sees the
draft only after both reviews.

**The reader pass.** Besides the fact check, every text that these reviews cover gets a separate run of the fresh agent
and of Codex that reads it cold as its target reader, with the text and one reader line and nothing else. The request
(the brief and the reader line) and the triage rule are in `.claude/skills/writing-for-readers/SKILL.md`, section
"Reader pass in the reviews". This section holds the commands:

```bash
REVIEW_DIR=$(mktemp -d); EMPTY=$(mktemp -d)
git -C "$EMPTY" init -q
# write the request to "$REVIEW_DIR/reader-prompt.md", and the Codex request (the same text plus the two sentences that
# every Codex request carries) to "$REVIEW_DIR/reader-prompt-codex.md"
(cd "$EMPTY" && claude -p --safe-mode --tools "" --no-session-persistence --model opus \
  "$(cat "$REVIEW_DIR/reader-prompt.md")" </dev/null) >"$REVIEW_DIR/reader-claude.md"
codex exec --sandbox read-only --ephemeral --model gpt-6.2-sol -c model_reasoning_effort=high --cd "$EMPTY" \
  --output-last-message "$REVIEW_DIR/reader-codex.md" - <"$REVIEW_DIR/reader-prompt-codex.md"
```

The fresh agent runs in print mode, with no tools, in safe mode (so no `CLAUDE.md`, skills, plugins, hooks or MCP
servers), without session persistence and in an empty working directory. Codex gets an empty directory that `git init`
makes a repository, so the repository under review is out of its reach and no option that bypasses a check is needed.
Both commands were run with Claude Code 2.1.346 and codex-cli 0.177.1 on 2026-12-12,
and the Claude command again with `--model opus` on Claude Code 2.1.346 on 2026-12-14. The author's agent judges the
findings of both passes by the criterion above and lists the reader-pass findings next to the fact-pass findings.

**Findings, not verdicts.** The reader-role reviews by Claude (the fresh agent) and Codex give findings only, never a
verdict, so neither says that a text is clear, ready or good enough, and no script, check or gate of this repository lets
a model decide that. The clarity of a text is confirmed by the author alone, who reads it before approving it
([ADR-0013](adr/0013-upstream-records-and-workaround-markers.md), second amendment of 2026-12-12). A gate in which model
readers and judges decided clarity failed its calibration in quick task 261212-qvx, because the readers lost the thread
more often in the texts the author holds as good than in the bad ones.

**What leaves the machine.** The prompt and every file that Codex reads go to OpenAI, under the signed-in ChatGPT
account. The author approved this on 2026-12-10. GSD's destination consent check covers only the HTTP lanes, not this
lane ([ADR-0004](adr/0004-gsd-configuration.md)). The read-only sandbox stops the writes and the network access of the
commands that Codex runs, but not their reads, so Codex can open any file the user can read, git-ignored files such as
`.env` included. The `AGENTS.md` rule and the matching sentence of the second-opinion request tell Codex never to open
them, and no review prompt points at them. The model honours that rule, and the sandbox does not enforce it: Codex 0.175
has no per-file read deny. The author accepted this residual risk on 2026-12-10 (recorded in ADR-0004). In the reader
pass Codex reads no repository file, so only the request goes to OpenAI. CI never runs Codex.

## Knowledge reconciliation

Procedures and project knowledge belong in the repository, where they are reviewed and shared. Claude Code memory keeps
only the author's personal working style and facts about the author. Before each phase ships, a reconciliation step
moves everything else out of memory
([ADR-0004](adr/0004-gsd-configuration.md)).

**How it is delivered.**

- The source is `governance/gsd-capabilities/reconcile-knowledge/capability.json`, a project GSD capability. It adds one
  advisory contribution for the orchestrator at `ship:pre` of `/gsd-ship`. The contribution asks the orchestrator to run
  the project skill that holds the procedure.
- Only `/gsd-ship` runs it, so quick-task and docs branches never fire it. It is advisory: it never blocks a ship.
- Install it once per clone and once per worktree, from the repository root:
  `node .claude/gsd-core/bin/gsd-tools.cjs capability install ./governance/gsd-capabilities/reconcile-knowledge --scope project --yes`.
  After the source changes, update the installed copy with
  `node .claude/gsd-core/bin/gsd-tools.cjs capability update reconcile-knowledge --scope project --yes`. A linked
  worktree has no `.claude/gsd-core`, so in a worktree give both commands the absolute path of the main checkout's
  `.claude/gsd-core/bin/gsd-tools.cjs`, still from the worktree root: the install then lands in the worktree.
- The install writes the ignored bundle under `.gsd/capabilities/` and the ignored ledger `.gsd-capabilities.json`.
  GSD records your consent in `~/.gsd/consent.json`, outside the repository. The consent is bound to the content of the
  bundle and to the path of the project, so a cloned repository cannot switch the capability on by itself, and a changed
  bundle is inactive until you install or update it again.
- Claude Code asks before it runs either command (ask rules in `.claude/settings.json`). A new worktree starts without
  the install, and its ship then skips the step silently.
- To check an install, run `scripts/doctor.sh` and read the `gsd-capabilities` step, or run
  `loop render-hooks ship:pre --raw` through `gsd-tools` and look for the contribution of this capability.

**The procedure in brief.**

- The skill checks that the capability is installed, applies the memory edits that earlier runs approved once their
  pull request is merged, and runs `/gsd-extract-learnings` for the phase.
- It lists the memories created or changed since the last reconciliation and routes each one: a script or tooling
  description, a short rule in the `## Working Rules` section of `.claude/CLAUDE.md`, a project skill, the
  `LEARNINGS.md` of the phase, a stay in memory, or a deletion or a todo for stale items.
- The frequency rule decides between `.claude/CLAUDE.md` and a skill: only a short rule that nearly every session needs
  goes to `.claude/CLAUDE.md`, and a long procedure for a rare situation becomes a skill.
- Before it routes anything into the repository, it searches the repository, so it never duplicates a record.
- You approve one table as a whole and name the exceptions. Nothing changes before that. The table stays in the chat.
- The repository changes go to the phase branch with one log section in `.planning/knowledge-reconciliation.md`. The
  heading time of the last section is the baseline of the next run.
- Memory edits wait until the pull request is merged, so knowledge leaves memory only once `main` holds it.

**What it does not do.** It never sets `features.global_learnings`, which stays off. It has no blocking gate. The
promotion of recurring learnings across phases stays with GSD graduation.

## Claude Code skills

Third-party skills are agent instructions, so each one is vetted before it is enabled. Only the
areas of Phases 2 to 4 (Axon, Kotlin, Gradle, Spring Boot, GitHub Actions) get skills now; every
other area records its decision here and waits for its phase.

### How skills are installed

- A third-party skill is installed as a marketplace plugin. The marketplace is registered in
  `.claude/settings.json` under `extraKnownMarketplaces`, with `ref` set to a full 40-character
  commit SHA, and the plugin is enabled under `enabledPlugins`. A branch, a tag or `latest` is never
  used as `ref`. A vetted skill that no marketplace publishes is vendored instead (see
  [Vendored skills](#vendored-skills)).
- Registering and enabling is not installing. Claude Code never installs a plugin that only repository settings enable
  when its marketplace is a remote source, so each contributor installs both plugins once per clone, in the main
  checkout:

  ```shell
  claude plugin install axoniq-app-development@axoniq --scope project
  claude plugin install gradle-skills@gradle-skills --scope project
  ```

  Then run `/reload-plugins` in Claude Code, or restart it. The install records the plugin in Claude Code's own plugin
  state under its configuration directory (`~/.claude` unless `CLAUDE_CONFIG_DIR` is set), keyed by the path of the
  clone, and changes no tracked file.

- Sessions started in a git worktree of the clone (for example `claude -w`, or the agent worktrees of GSD) use the
  install of the main checkout (observed on 2026-11-25), so one install per clone covers them all.
- Without the install, `/plugin` shows the plugin as on in the project settings but not installed, an update fails with
  `Plugin "<id>" is not installed`, and the skills do not load. `scripts/doctor.sh` warns about every enabled plugin
  that has no install for the clone and prints the command above as its fix.
- A plugin is never copied into `.claude/`; it lives in Claude Code's own plugin cache.
- Updates are deliberate pull requests that change the SHA after the new content has been reviewed
  against the criteria below. Nothing updates itself.
- Pinning a marketplace by commit needs a minimum Claude Code version. `scripts/doctor.sh` checks
  it, so this page names no version. The stable release channel of Claude Code (for example the
  Homebrew cask `claude-code`) can lag behind that minimum; if so, use the `latest` channel (the cask
  `claude-code@latest`).
- A plugin is enabled only after the author approved that candidate and that commit. The approval is
  recorded in the pull request.

### Vendored skills

- When: a skill that passed the review criteria and that the author approved, but that no marketplace publishes. Today
  there are two sources: the `dynamic-consistency-boundaries` skill of `AxonIQ/AxonFramework`, and two skills of
  `Kotlin/kotlin-backend-agent-skills` (see [Kotlin backend skills](#kotlin-backend-skills)). Their files are copied
  byte for byte from a full 40-character commit SHA into `.claude/skills/<upstream name>/` and are never edited, except
  for the marked project note of the Kotlin backend skills.
- Provenance: for the DCB skill, a project-owned `README.md` beside the copied files records the source, the pinned
  commit, the licence, the approval and the verify and update steps; it is the only place where that commit is written.
  For the Kotlin backend skills it is the pin file `config/agent-skills/kotlin-backend-agent-skills.properties`, the
  only place of that commit and of the blob id of every skill.
- Project note: each Kotlin backend `SKILL.md` carries one block between the marker comments
  `<!-- project-note:begin -->` and `<!-- project-note:end -->`, directly after the front matter. It says only where the
  skill yields to an ADR and where it does not apply to this project. Agents read only `SKILL.md`, so a note in a file
  beside it would not bind them. Deleting the block restores the upstream bytes, which the strip-and-hash command in
  the pin file proves by comparing the git blob id. The DCB skill has no note.
- Tracking and licence: a narrow `.gitignore` exception tracks the directory, and the `claude-tracking` check of
  `scripts/doctor.sh` mirrors it. `REUSE.toml` annotates the copied files with their upstream licence and `NOTICE`
  names them. `.claude/` is outside Spotless and editorconfig-checker, so no formatter rewrites the upstream text. For
  the Kotlin backend skills only `SKILL.md` is tracked. The `agents/openai.yaml` beside each upstream skill is not
  vendored: it is interface metadata for another tool (`display_name`, `short_description`, `default_prompt`) that
  Claude Code and GSD never read, and a re-pin must not bring it back. `scripts/test-doctor.sh` proves that a tracked
  `agents/openai.yaml` and a lookalike directory fail the check.
- Loading: Claude Code lists every project skill by its description in each session. GSD agents see the names and
  descriptions in the project-skill manifest and read a body when its description fits the task; `agent_skills` forces
  the full read only of the skills it maps to an agent, and the two vendored Kotlin backend skills are mapped to none
  ([ADR-0004](adr/0004-gsd-configuration.md)). There is nothing to install.
- Updates: No Renovate manager tracks a vendored skill. A custom manager could change only the commit in the README or
  the pin file, because copying the new files needs post-upgrade commands, which Renovate runs only where its operator
  allows them, so its pull request would leave the pin and the content disagreeing. A tracker of the framework's main
  branch would also propose nearly every framework commit, although the DCB skill has changed in one commit so far. The
  marketplace plugin pins are updated by hand for the same reason of review. The DCB skill follows the procedure in its
  README: check whenever Renovate proposes an Axon Framework update and before planning a phase that designs DCB
  decisions, review the upstream diff against the review criteria, re-copy the files, and record the author's approval
  in the pull request. The Kotlin backend skills have two more reasons against a manager. The `git-refs` data source of
  Renovate has no release timestamps, so the seven-day `minimumReleaseAge` cannot apply. It would follow the head of the
  whole upstream repository of 25 skills, although two are vendored. They are updated by hand:
  1. For each vendored skill, find the newest upstream commit that changed `.agents/skills/<name>/SKILL.md` and is at
     least seven days old, with

     ```bash
     gh api --jq '.[0] | [.sha, .commit.committer.date] | @tsv' \
       'repos/Kotlin/kotlin-backend-agent-skills/commits?sha=main&path=.agents/skills/<name>/SKILL.md&until=<date seven days ago>&per_page=1'
     ```

     If every result is the pinned commit or older, stop. Otherwise the newest result across all vendored skills is the
     candidate and becomes the new `commit`, and a skill unchanged at it keeps its blob id.

  2. Review the compare view between the pin and the candidate against the review criteria and the ADRs, and recheck
     each project note and the deferred and rejected verdicts.
  3. Fetch each `SKILL.md` at the candidate by its full SHA into an empty temporary directory, check its blob id
     against the git tree of the candidate, copy it byte for byte and re-insert the note unchanged. Never re-serialise
     or format it.
  4. Update `commit`, `committed` and the `blob.` lines of the pin file, run the strip-and-hash check, `reuse lint`,
     `bash scripts/test-doctor.sh` and typos, and record the author's approval in the pull request.

  The cadence is: at each milestone start, when a vendored skill is mapped to a further agent, when the trigger of a
  deferred verdict fires, and when the Spring Boot or Kotlin pin moves by a minor version. The seven days are the
  cooldown of `renovate.json5` (CICD-04). The upstream has no releases or tags, so the commit date is the only release
  date available.

- Precedence and exit: the DCB skill targets the framework's main branch, ahead of the release the project pins, so
  where it disagrees with the `spike-findings-axon5-dcb-courses` skill or an ADR, those win. The same holds for the
  Kotlin backend skills, and each now states it inside the file. Once a marketplace publishes a vendored skill, a plugin
  pinned by commit replaces the copy and the exception is removed
  ([ADR-0014](adr/0014-claude-code-skills-and-mcp-servers.md)); for the Kotlin backend skills that needs a new
  evaluation, because a plugin cannot carry the project notes.

### Review criteria

Every candidate is judged on the same points:

1. Owner and licence.
2. Markdown-only content: no hooks, scripts, MCP or LSP configuration, and no downloads at run time.
3. Pinned by full commit SHA.
4. No auto-update.
5. What it can read or run, once enabled.
6. Explicit author approval, recorded in the pull request.

When third-party guidance conflicts with the project's `spike-findings-axon5-dcb-courses` skill or
with an ADR, the skill and the ADR win. Third-party output can be wrong and still has to pass every
quality gate.

### Survey

Areas follow the order of the tooling requirement. A verdict is one of approve, defer to its phase,
reject, or none found. A plugin whose verdict reads "approved" is pinned in `.claude/settings.json`
under `extraKnownMarketplaces` (`ref`) and enabled there; each contributor installs an approved plugin once per
clone. A skill whose verdict reads "approved (vendored ...)" is copied at a pinned commit as
[Vendored skills](#vendored-skills) describes and needs no install.

| Area           | Candidate                                                                                 | Evidence                                                                                                                                                                                                                                                                                                                    | Verdict                                                                     | Phase  |
| -------------- | ----------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------- | ------ |
| Axon           | `AxonIQ/agent-skills`, plugin `axoniq-app-development`                                    | Official Axoniq organisation, Apache-2.0. The plugin directory holds Markdown and `plugin.json` only; the hooks and settings at the repository root are the maintainers' own development files, outside the plugin. Covers entities, DCB decision models, the event store and testing. Its README warns about wrong output. | Approved (pinned commit in `.claude/settings.json`; install once per clone) | 2 to 4 |
| Axon           | `AxonIQ/agent-skills`, plugins `axoniq-migration` and `axoniq-framework-contribution`     | Same repository. Aimed at Axon 4 to 5 migration and at contributors to the framework; the migration plugin also ships scripts.                                                                                                                                                                                              | Reject (not applicable)                                                     | none   |
| Axon           | `AxonIQ/AxonFramework`, skill `dynamic-consistency-boundaries`                            | Official Axoniq repository, Apache-2.0, added by an Axoniq engineer. `SKILL.md` and four reference files, Markdown only: no hooks, scripts, MCP or LSP configuration. Explains DCB and maps it onto Axon Framework 5 and the Axon Server DCB API. Written for the framework's main branch; no marketplace publishes it.     | Approved (vendored at a pinned commit; tracked, nothing to install)         | 3 to 4 |
| Kotlin         | `Kotlin/kotlin-agent-skills`                                                              | Official organisation, Apache-2.0. Skills cover JPA entity mapping and Android Gradle plugin migration, neither of which is used here. The plugin bundles an `.mcp.json` that points at an unpinned remote server.                                                                                                          | Reject (not applicable, unpinned remote MCP)                                | none   |
| Kotlin         | `Kotlin/kotlin-backend-agent-skills`, nine backend skills                                 | Kotlin organisation, MIT, copyright held by one contributor (see `NOTICE`); two commits, none since 2026-03-06; one Markdown `SKILL.md` per skill plus Codex metadata, no hooks, scripts, MCP or LSP configuration and no downloads; no marketplace publishes it; generic Spring, JPA and MVC guidance.                     | Approved 2 of 9 (vendored with a project note; see Kotlin backend skills)   | 4      |
| Kotlin         | Kotlin idioms                                                                             | No official skill found; the search returned only aggregator listings of community skills.                                                                                                                                                                                                                                  | None found (Context7 supplies Kotlin docs)                                  | none   |
| Gradle         | `gradle/gradle-skills`, plugin `gradle-skills`                                            | Official Gradle organisation, Apache-2.0. Two Markdown skills (build best practices, wrapper upgrade) with reference files. The plugin source is the repository root, so CI-only scripts and evaluation notes come along but are never run. No hooks, MCP or LSP configuration.                                             | Approved (pinned commit in `.claude/settings.json`; install once per clone) | 2 to 4 |
| Spring Boot    | `spring-projects/spring-tools` Claude plugin                                              | Official, EPL-1.0. Installs from a CDN marketplace URL, so it cannot be pinned by commit; it downloads and runs a language server and ships hooks and MCP tools.                                                                                                                                                            | Defer until it can be pinned by commit                                      | later  |
| Spring Boot    | Community Spring skills                                                                   | Several listings, none vetted.                                                                                                                                                                                                                                                                                              | Reject (unvetted)                                                           | none   |
| Playwright     | `microsoft/playwright-cli` skills                                                         | Official, Apache-2.0. The Playwright MCP server already covers browser checks.                                                                                                                                                                                                                                              | Defer to the UI phases                                                      | 6 to 7 |
| React/shadcn   | `shadcn-ui/ui` skill                                                                      | MIT. Reviewed by metadata only.                                                                                                                                                                                                                                                                                             | Defer to the frontend phase                                                 | 5      |
| FSD            | `feature-sliced/skills`                                                                   | The repository declares no licence, so reuse terms are unclear.                                                                                                                                                                                                                                                             | Defer to the frontend phase (licence unclear)                               | 5      |
| GitHub Actions | `trailofbits/skills`, skill `agentic-actions-auditor`                                     | CC-BY-SA-4.0. Targets workflows that invoke AI agents, and this repository has none. zizmor and actionlint already gate CI.                                                                                                                                                                                                 | Reject (no benefit)                                                         | none   |
| GitHub Actions | zizmor wrappers (`Seldaek/zizmorify`, the harden-github-actions skill of `alexop-skills`) | They duplicate zizmor, which CI already runs.                                                                                                                                                                                                                                                                               | Reject (duplicate)                                                          | none   |
| Paketo         | none                                                                                      | No skill found for Cloud Native Buildpacks or Paketo.                                                                                                                                                                                                                                                                       | None found                                                                  | none   |

### Kotlin backend skills

The `Kotlin/kotlin-backend-agent-skills` repository is a catalogue of 25 skills under the MIT licence. Nine of them are
the backend batch, and all nine were read in full. The author approved the source and every verdict below in the pull
request that vendors the two adopted skills. The pin file `config/agent-skills/kotlin-backend-agent-skills.properties`
holds the pinned commit and the blob ids, and [Vendored skills](#vendored-skills) describes the project note, the
tracking and the update procedure.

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

## Tracked Claude Code files

Only these files under `.claude/` are tracked:

- `.claude/settings.json`, the shared project settings: the governance ask rules and hooks
  ([ADR-0015](adr/0015-governance-hooks-for-worktrees-and-merges.md)), the hook that denies an edit inside the generated
  sections of `.claude/CLAUDE.md` ([ADR-0028](adr/0028-generated-claude-md-sections.md)), whose scripts live in
  `scripts/governance/`, and the marketplace pins above. Its `$schema` names the vendored copy of the Claude Code
  settings schema in `config/json-schemas/` (see [Qodana](#qodana)). Its `env` block raises the Bash timeout cap
  (`BASH_MAX_TIMEOUT_MS`) to 30 minutes for the Codex review lane ([Reviews](#reviews)).
- `.claude/CLAUDE.md`, the project instructions. The sections between the GSD markers are generated by
  `generate-claude-md` and checked by the `claude-md` step; the rest is written by hand
  ([ADR-0028](adr/0028-generated-claude-md-sections.md)).
- `.claude/skills/spike-findings-*/`, the spike wrap-up skill that GSD generates (a narrow exception
  from the rule that ignores everything else there).
- `.claude/skills/dynamic-consistency-boundaries/`, the vendored DCB skill of [Vendored skills](#vendored-skills), a
  second narrow exception.
- `.claude/skills/<name>/SKILL.md` of the two vendored Kotlin backend skills (`dependency-conflict-resolver` and
  `spring-context-di-reasoning`), a third narrow exception that admits nothing else in those directories
  ([Vendored skills](#vendored-skills)).
- The project skills
  ([ADR-0043](adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md)), each admitted by name in
  `.gitignore`: the whole directory of one and only the `SKILL.md` of every other, a fourth narrow exception until the
  repository-local plugin exists.

The GSD installation and `settings.local.json` stay ignored. The project's own skills are to live in a
repository-local plugin outside `.claude/`, introduced in Phase 8. Every project skill moves there then.

**Adding a project skill.** Name it without the `gsd-` prefix, because the GSD installer prunes entries with that prefix.
Then change these places together: the exception in `.gitignore`, the allow-list of the `claude-tracking` step in
`scripts/doctor.sh` with a test case in `scripts/test-doctor.sh`, ADR-0043 and the AIDEV-02 and AIDEV-03
lines of `.planning/REQUIREMENTS.md`. Write the description as a plain single line, because the GSD generator mangles a
folded one ([UP-0024](upstream/0024-gsd-skill-description-folded-scalar.md)). Then regenerate the whole
`.claude/CLAUDE.md` with a plain `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` run and commit it. The
`claude-md` lint step ([Lint](#lint)) fails on any difference between the file and the generator's output, so the Project
Skills table and the other generated sections must come from one run. The embed summaries of the generator are lossy
([UP-0023](upstream/0023-gsd-claude-md-embed-mode-drops-content.md)), which the maintainer accepted on 2026-12-13.
Answer the review question of [ADR-0029](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md) for the new
skill before it is committed.

## Upstream pull request review

Before a pull request goes to an upstream repository that runs CodeRabbit, the maintainer reviews the patch locally with
the CodeRabbit CLI, inside the upstream clone, as [ADR-0013](adr/0013-upstream-records-and-workaround-markers.md)
prescribes under Publication. Only maintainers who publish upstream pull requests need the CLI, so it lives in the opt-in
mise environment `upstream` (`mise.upstream.toml`, with its checksums in `mise.upstream.lock`). CI and other contributors
never select that environment, and `mise.lock` does not list the CLI.

**Plan and limits.** The Free plan does not expire: a new organisation gets a 14-day Advanced trial and then reverts to
Free. The Free CLI allows 3 reviews per hour and 150 files per review
([plans](https://docs.coderabbit.ai/management/plans.md)). A Free review is a basic static analysis unless CodeRabbit is
installed on the target public repository, and then the CLI uses the OSS behaviour
([CLI documentation](https://docs.coderabbit.ai/cli/index.md)). AxonFramework/AxonFramework has the CodeRabbit bot on every
pull request.

**Install.** From the repository root, run `MISE_ENV=upstream mise install`. It installs the CLI only from the
checksums in `mise.upstream.lock`, because `locked = true` comes from `mise.toml`. If mise asks, trust the file with
`mise trust mise.upstream.toml`. The `coderabbit` command is not on `PATH` without mise activation in the shell, so each
CLI command outside the Review block below runs through `MISE_ENV=upstream mise x --`.
`MISE_ENV=upstream scripts/doctor.sh` checks the installation, and `MISE_ENV=upstream mise x -- coderabbit doctor`
checks the CLI itself. Never run `coderabbit update`: it replaces the pinned binary with the latest release. The CLI
prints a prompt to install CodeRabbit skills (`coderabbit skills`) and an update banner (`Run: coderabbit update`).
Ignore both: the review uses the CLI alone ([ADR-0013](adr/0013-upstream-records-and-workaround-markers.md)), and
`coderabbit update` is never run. The CLI also replaces itself in place during a run, without that command, so the pin
fixes the install and not the version that runs
([UP-0025](upstream/0025-gsd-claude-md-auto-false-manual-edit.md),
[UP-0024](upstream/0024-gsd-skill-description-folded-scalar.md)). The vendor's CLI reference names no setting that turns
this off (read on 2026-12-08).

**Login.** Run `MISE_ENV=upstream mise x -- coderabbit auth login` and sign in through the browser. The CLI keeps the
login on your machine, not in the repository; the CLI help and documentation do not name the location, so
`MISE_ENV=upstream mise x -- coderabbit auth status` shows whether you are signed in and
`MISE_ENV=upstream mise x -- coderabbit auth logout` removes the login. Never pass `--api-key` on a command line or
write a key into any file of a repository.

**Review.** Resolve the pinned binary in this repository, then run it in the upstream clone, because the CLI has no
option for the working directory and reads the upstream `.coderabbit.yaml` from the clone:

```bash
CODERABBIT=$(MISE_ENV=upstream mise which coderabbit)
"$CODERABBIT" --version
cd <upstream clone>
git fetch <upstream remote>
MERGE_BASE=$(git merge-base HEAD <upstream remote>/<default branch>)
"$CODERABBIT" review --committed --base-commit "$MERGE_BASE" --plain
```

Compare the version that `"$CODERABBIT" --version` prints with the one in `mise.upstream.toml` before each run. On a
mismatch, the review does not run: `MISE_ENV=upstream mise install --force http:coderabbit` reinstalls the pin from the
checksum in `mise.upstream.lock`, and the check repeats. Check again after each run, because the replacement happens
during a run and takes effect on the next one.

Sync the branch with the upstream default branch first, and pass no `--config` from this repository, so that the
upstream configuration applies. Only the diff of that comparison goes to CodeRabbit, and the vendor states that code is
not used for training ([privacy](https://docs.coderabbit.ai/ide/privacy), [terms](https://www.coderabbit.ai/legal/msa)).
The command names the comparison point with `--base-commit`, because `--base` saves its branch as the `coderabbit.baseBranch`
Git preference of the clone. Add `--fresh` to review the whole patch instead of continuing from the previous local
checkpoint of the clone. The `--plain` option makes the output non-interactive, so it can be recorded.

Triage every finding as a comment that CodeRabbit posts publicly. Fix it in the commit that introduced the code, with
a test for a defect. A finding that is not fixed goes to the author with its trade-off before publication, and the author
decides. The pull request then answers it in its body or in a prepared reply (ADR-0013, second amendment of 2026-12-10).
Run the review again after the fixes until no finding is left unresolved. The Free limit of 3 reviews per hour allows a
few rounds. When it is reached, the CLI refuses the review with "Review limit reached", as it did for the fourth review
within an hour on 2026-12-06, and the next review waits for the next hour.

**Record.** Each run goes into the section `Local CodeRabbit review` of the record (`docs/templates/upstream-record.md`):
date, the CLI version that `"$CODERABBIT" --version` printed right before the run, the base revision and the reviewed
head, the mode, and each finding with its resolution. The CLI prints the mode it uses. On 2026-12-06, in a clone whose
`origin` was the fork, it named the fork, not the upstream repository, said that it "is not connected to a CodeRabbit
organization you can access" and used the free CLI allowance
([UP-0024](upstream/0024-gsd-skill-description-folded-scalar.md)). For an upstream repository with CodeRabbit installed,
such as AxonFramework/AxonFramework, read the mode line that the CLI prints and record it; do not assume OSS.

**Updates.** The pin moves only through a pull request: Renovate proposes a new CLI version from the npm package
`coderabbit` (never automerged, after the seven-day cooldown) and the pull request body lists the steps. By hand, run
`MISE_ENV=upstream mise lock http:coderabbit --platform linux-arm64,linux-x64,macos-arm64,macos-x64`, verify `SHA256SUMS` of
`https://cli.coderabbit.ai/releases/<version>/` against `SHA256SUMS.sig` with the release key in the vendor's
`install.sh`, compare the four checksums in `mise.upstream.lock` with it, and run `MISE_ENV=upstream mise install`.

The review covers upstream pull requests only. Issue drafts stay with the fresh-agent review and the Codex second opinion
of [Reviews](#reviews), and CodeRabbit on this repository's own pull requests is a separate decision.

## Upstream test suites

Before an upstream project's full test suite runs in its clone, align the refs that the suite treats as the base with
the upstream default branch that the pull request targets, or pin the base the way upstream CI pins it. Otherwise a
base-relative test fails for a reason that has nothing to do with the change. For gsd-core, set `GSD_EMITTED_BASE` to the
base commit, as its `test.yml` does with the base of the pull request. The emitted-attribution gate
(`differential attribution over the real tree`) measures the commits between that base and `HEAD`. Without the variable
it falls back to the refs `upstream/next`, `origin/next` and `next` of the clone (`baseRefCandidates`, read at the
upstream `next` on 2026-12-08), and when those lag behind upstream it counts commits that are not part of the branch. The
case is [UP-0025](upstream/0025-gsd-claude-md-auto-false-manual-edit.md): the first container run failed that test
because the `next` and `origin/next` of the clone pointed at an older commit, and the rerun with `GSD_EMITTED_BASE` set
to the base commit passed.

## Notes

- The dependency licence policy lives in `governance/dependency-licences.json`. `checkDependencyLicences`
  checks it in every Kotlin module from `check`, CI's `build` job names the task, and every exception is
  mirrored in `NOTICE` (checked by `checkNotice`). The mise-pinned npm developer tools (the Context7 and
  Playwright MCP servers) are outside the licence check, because they are neither shipped with nor linked
  into the system; the approval gate for agent tooling reviews them instead (AIDEV-04). npm project
  dependencies join the same policy in Phase 5, with the `package.json` and `pnpm-lock.yaml` of the frontend,
  as the requirement traceability records.
- actionlint is pinned through the explicit `aqua:rhysd/actionlint` backend, because the short
  registry alias is marked deprecated in favour of an unvetted fork.
- CI installs only the CLI tools through mise. The JDK and Node.js come from `setup-java` and
  `setup-node`, which read the same `.java-version` and `.nvmrc` files.
- CI jobs that run without mise use the `gh` and `jq` preinstalled on the runner image.
- `mise.lock` (with the sidecar lockfiles under `.mise/locks`) is enforced through `locked = true`,
  so mise installs only what is pinned there, verified against the recorded checksums. A tool that is new or bumped in
  `mise.toml` goes into the lockfiles with `mise lock` first, because `mise install` refuses a tool that is not locked
  and says "is not in the lockfile".
- `renovate` (`npm:renovate`) is installed under the npm trust policy of mise, with one narrow,
  exact-version exception for a transitive dependency that was published without provenance. The
  reason and the removal condition are documented next to the entry in `mise.toml`.
- Renovate holds every release back for seven days (CICD-04). A release inside that cooldown is adopted by
  hand only as an exception that the author approves. There have been two such exceptions. The Qodana image 2026.3
  was adopted three days after its push, for IDE parity (see [Qodana](#qodana)). The Gradle wrapper 9.9.3 was
  adopted on 2026-12-01, four days after its release on 2026-11-27. It happened because Qodana's
  `LatestMinorVersion` inspection, then enabled by the committed profile, reported the older wrapper and the gate
  failed on every pull request. Since 2026-12-02 the profile switches that inspection off
  ([ADR-0018](adr/0018-qodana-profile-and-axon-framework-plugin.md)). Keeping the wrapper current is Renovate's job
  alone. A new Gradle release waits out its cooldown like every other dependency and no longer fails unrelated pull
  requests. Renovate's `gradle-wrapper` manager proposes it, and a person merges that pull request.
- The cooldown of lock file maintenance lives in mise, not in Renovate. Renovate's weekly lock file maintenance (for
  mise it runs `mise lock --bump`, which refreshes `mise.lock` and the sidecar lockfiles under `.mise/locks`) carries no
  release timestamp. Under the default `timestamp-required` behaviour, `renovate/stability-days` therefore stayed
  pending on the lock file maintenance pull request since 2026-11-23.
  - **Where it lives.** `minimum_release_age = "7d"` under `[settings]` in `mise.toml`. It applies when mise resolves a
    request (Node.js from `.nvmrc`, `latest`) and when `mise lock --bump` re-resolves. `aube` and `uv` apply it to the
    transitive dependencies of the npm and pipx tools. Exact pins and locked versions are not filtered, so
    `mise install` and CI replay the lock unchanged. The `upstream` environment inherits the setting. Renovate's own
    cooldown still governs every version it proposes in `mise.toml`.
  - **The rule.** A package rule in `renovate.json5` removes Renovate's own check from lock file maintenance of the mise
    manager only. The cooldown moved; this is not an exception like the two listed in the bullet above.
  - **Gradle.** Renovate creates a lock file maintenance update for every Gradle build file, even without a
    `gradle.lockfile`, and all of them share one branch, so the Gradle update kept the stability check of the shared pull
    request pending. Gradle has no release-age cooldown of its own, and the update changes no file today, so a package
    rule switches it off until Phase 6 adds Gradle lockfiles. The pending todo
    `.planning/todos/pending/2026-12-07-re-enable-gradle-lock-file-maintenance-with-a-seven-day-cool.md` tracks
    re-enabling it with a way to wait seven days.
  - **The limit.** mise reads project settings only for a trusted configuration. Renovate's mise documentation defaults
    to mise safe mode, which ignores project `[settings]`. The hosted Renovate runs `mise trust` and `mise lock` for this
    repository: its refreshes keep `node` and `java`, which a safe-mode refresh drops. If that ever changes, the refresh
    falls back to mise's 24-hour default and drops `node` and `java`. The pull request is never automerged, and its body
    asks the reviewer to check for both.
  - **The evidence.** On 2026-12-07 a scratch refresh with the setting held back `jose` 6.3.0 and `undici` 7.30.5, which the
    same refresh without it took.
- Renovate posts no stability check on Docker digest and pin-digest pull requests, and the seven-day cooldown still
  holds for them. Only Renovate's own status check is off, as
  [UP-0030](upstream/0030-renovate-digest-stability-check-pending.md) records.
  - **Where the cooldown lives.** Renovate's lookup stage, under `internalChecksFilter` set to strict, ages a digest or
    pin-digest update against the registry's push time of its tag (Docker Hub `tag_last_pushed`), holds it for seven
    days and restarts the wait on a re-push. A registry that reports no push time, like ghcr.io for the mermaid-cli
    image, holds it for good. Observed: every digest of pull requests 35, 67 and 99 and the Axon Server pin of pull
    request 28 entered its branch seven days and two to ten hours after the push.
  - **Why the check never passed.** The branch stage, which posts `renovate/stability-days`, reads a release timestamp
    that Renovate never sets for a digest, so it reported pending on every run, although the lookup stage had passed the
    update (upstream issue 45236).
  - **The rule.** A package rule in `renovate.json5` turns off only that status check for Docker digest and pin-digest
    updates, and the pull request body says why. The cooldown did not move and was not waived, so this is not an
    exception like the two listed above. `timestamp-optional`, the workaround that the upstream issue suggests, was not
    used, because it would also let the lookup stage pass a digest without a push time: the GHCR images, and any Docker
    Hub image while the Docker Hub tag API fails.
  - **Grouped branches.** A branch takes the setting from its first update after sorting. A local lookup on a copy of
    the repository found no branch that mixes a Docker digest or pin-digest update with another kind of update, so
    today the setting applies to whole branches only. A mixed branch would appear if `pin` updates of another manager
    joined the shared "Pin Dependencies" branch (for example frontend `devDependencies` under `:pinDevDependencies`), or
    if a workflow `container:` or `services:` image joined the GitHub Actions group, which regroups digest updates. In
    such a branch either the false pending stays or the real status of the other update is hidden. The lookup hold
    applies either way.
  - **Older pull requests.** A pending status that Renovate set before the rule stays on its commit until Renovate
    pushes a new one. Ticking the rebase/retry checkbox before a manual merge, as the next bullet asks, replaces it.
  - **Removal.** Delete the rule once the hosted Renovate runs a release with the fix (upstream pull request 46645 or a
    successor). The version the Mend app ran is `updatedInVer` in the base64 `renovate-debug` comment at the end of the
    body of a Renovate pull request. The steps are in the record.
- Renovate rebases a pull request that it does not automerge only when the pull request conflicts with `main`. The
  setting is `rebaseWhen: "conflicted"`, set by the last package rule of `renovate.json5` and in
  `vulnerabilityAlerts`. Renovate's default, `auto`, rebased every open pull request whenever `main` moved, because the
  `main` ruleset requires up-to-date branches. Each rebase reran every CI job, including the build-logic TestKit suite
  of about 14 minutes, and on 2026-12-01 Renovate runs queued ahead of project pull requests. Pull requests that
  automerge (D-12) still rebase whenever they fall behind, because platform automerge merges only an up-to-date
  branch. To merge a manual Renovate pull request, tick its rebase/retry checkbox, wait for CI, then merge. GitHub's
  Update branch button adds a commit by another author, and Renovate then stops updating the branch. A group pull
  request that mixes an automerge update with a manual one is never automerged and rebases like its first update.
  `prHourlyLimit` and `prConcurrentLimit` stay at Renovate's defaults. The first limits only how fast pull requests
  are created, not rebases. The second limits only how many are open, by holding updates back. `commitHourlyLimit`,
  which caps every push including automatic rebases, is the next step if CI still queues.
- Trying a Renovate change locally. `renovate-config-validator --strict` (the `renovate` step of Lint) can print a
  warning that RE2 is not usable, with a stack trace, and still exit 0, so the exit status is the verdict. Without RE2
  the JavaScript engine checks the regular expressions, and it can accept a pattern that the hosted app rejects. A dry
  run with `--platform=local` reads only the files that `git ls-files` lists, so an untracked configuration is ignored
  without a message: add it to git first. Pass a token only as a process environment variable. Extract and lookup dry
  runs prove the managers, the proposed updates and the grouping. Labels, the cooldown status check and automerge after
  the required checks show only on the first hosted run.
- GitHub Actions updates. With `helpers:pinGitHubActionDigestsToSemver`, an action that is pinned by commit SHA with a
  version comment ([ADR-0001](adr/0001-workflow-permissions-and-required-checks.md)) is updated as a minor or patch
  update, not as a digest update. The automerge rule for Actions digests (D-12) therefore fires only for an action that
  is pinned to a branch or not pinned yet, and a person merges the Action updates.
- Gradle wrapper validation. `.github/workflows/gradle-wrapper-validation.yml` checks
  `gradle/wrapper/gradle-wrapper.jar` against the wrapper checksums that Gradle publishes, with
  `gradle/actions/wrapper-validation`, on every push to `main` and on manual dispatch. `setup-gradle` already validates
  the wrapper in every Gradle job of `ci.yml` (its `validate-wrappers` input defaults to true), and that stays the merge
  gate through `ci-success`. The separate workflow is for OpenSSF Scorecard: its Binary-Artifacts check accepts the
  committed jar only when a workflow uses the dedicated action and a run of that workflow file succeeded on the newest
  commit of `main` (see
  [`binary_artifact.go`](https://github.com/ossf/scorecard/blob/d7552fb3cdc05e9f6426177d3328887304fce554/checks/raw/binary_artifact.go),
  Scorecard v5.7.0). Hence it has no path filter, lives apart from `ci.yml` (whose run succeeds only when every job
  does, up to an hour after the push) and is not a required context (ADR-0001). It has no pull-request trigger, because
  Scorecard reads only the first page of 30 successful runs of the file, with no branch filter (see
  [`workflows.go`](https://github.com/ossf/scorecard/blob/d7552fb3cdc05e9f6426177d3328887304fce554/clients/githubrepo/workflows.go#L39-L52)),
  so pull-request runs could push the run of `main` out of that page. Pull requests still validate the wrapper through
  `setup-gradle` in `ci.yml`. A push starts the Scorecard workflow and this workflow at the same time, so the first job
  of the Scorecard workflow runs `scripts/ci/wait-for-wrapper-validation.sh`. It polls the runs of
  `gradle-wrapper-validation.yml` for the pushed commit until one succeeded or all completed, for at most about ten
  minutes. The analysis runs after it, even when the wait fails, so Scorecard still publishes and then reports the jar.
  The wait is a separate job because the Scorecard publication verifier allows only allowlisted `uses` steps in the job
  that calls scorecard-action. The Scorecard workflow has no `workflow_run` trigger on the validation, because zizmor
  reports that trigger as dangerous. Only `gradle-wrapper-validation.yml` may use the validation action, because
  Scorecard takes the first workflow file that uses it. When another push lands on `main` during a Scorecard run, that
  run can report the jar, because it waits for its own commit while Scorecard analyses the head of `main`. The next
  queued Scorecard run waits for its own commit and settles the result. After a failed validation run on `main`, re-run
  it and then dispatch the Scorecard workflow, whose wait job finds the successful re-run.
- Security policy. The policy is `.github/SECURITY.md`. GitHub reads `.github/` before the root and `docs/`, and
  Scorecard's Security-Policy check accepts all three and reads only the first match, so it stays the only policy file.
  Under `.github/` it is in Vale's scope and governed, so a pull request cannot change where reports go without the
  `governance-approved` label. Reports go only through private vulnerability reporting, declared as
  `private_vulnerability_reporting` in `.github/repository-settings.json`, applied by `scripts/apply-github-settings.sh`
  and compared by the Settings drift workflow. Scorecard scores the file on its links, its free text and its words about
  vulnerabilities and disclosure, so the policy keeps its link to the private reporting form.
- Branch protection. The `main` ruleset (`.github/rulesets/main.json`) declares no bypass actor, so its rules, the two
  required contexts included, apply to administrators too, and it dismisses stale approvals when new commits are pushed.
  It requires no approving review, no code-owner review and no approval of the last push, because with one maintainer
  GitHub does not accept an author's approval of their own pull request; the reasoning and the consequence for a
  required check that cannot pass are in
  [ADR-0037](adr/0037-main-ruleset-binds-administrators-and-requires-no-approval.md). OpenSSF Scorecard's
  Branch-Protection check therefore stays at 4 and its alert stays open: Scorecard counts a tier only when every
  earlier tier is fully met, tier 2 asks for a required approval and approval of the last
  push, and administrators and stale review dismissal belong to tier 5 (see
  [Branch-Protection](https://github.com/ossf/scorecard/blob/main/docs/checks.md#branch-protection)). A change to the
  declared ruleset takes effect only when the author runs
  `scripts/apply-github-settings.sh --apply --only ruleset` after the merge; until then the Settings drift run that
  the merge push starts reports `ruleset main: update`.
- Settings as code. Live platform configuration is managed the way `scripts/apply-github-settings.sh` manages the GitHub
  settings, and the header of the script lists its modes. The desired state is committed JSON, the default mode only
  reads, and only the apply mode writes, then re-reads and fails while a difference remains. The test
  `scripts/test-apply-github-settings.sh` puts a fake `gh` first on `PATH` that serves fixture JSON per endpoint and
  logs each call as method and endpoint, and asserts that the read-only modes make no call other than GET. A script for
  another platform follows the same shape.
- Contributing guide. The guide for outside contributors is `.github/CONTRIBUTING.md`, and the README links it from its
  Feedback and contributing section, together with the issue tracker and the security policy. GitHub reads `.github/`
  before the root and `docs/` and links the guide from the new issue and pull request pages, the Contributing tab and
  the sidebar. Under `.github/` it is in Vale's scope with no change to `.vale.ini`, and it is governed, so a pull
  request cannot change the merge requirements it states or where it sends vulnerability reports without the
  `governance-approved` label. Its links are absolute `blob/main` URLs, as in the security policy, because GitHub also
  renders it outside the file view. It restates for contributors what the `main` ruleset, the pull request template,
  `ci-success` and the governance gate enforce, so a change to the required contexts, the template or the label rule
  updates the guide in the same pull request.
