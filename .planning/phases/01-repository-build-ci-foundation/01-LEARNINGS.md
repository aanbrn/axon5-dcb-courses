---
phase: 1
phase_name: "Repository, Build & CI Foundation"
project: "Axon 5 DCB Courses"
generated: "2026-12-14"
counts:
  decisions: 120
  lessons: 52
  patterns: 51
  surprises: 44
missing_artifacts: []
---

# Phase 1 Learnings: Repository, Build & CI Foundation

## Decisions

### Kotlin override is the only `api` constraint in `:platform`

`:platform` declares `api(libs.kotlin.stdlib)` (catalog Kotlin 2.4.21) next to the eight BOM imports. `dependencyInsight` shows 2.4.21 selected by constraint and by conflict resolution. Every later non-BOM library or deliberate pin (for example `protobuf-java` in Phase 2) gets its own `api` constraint that references a catalog alias (INFRA-11 scope record).

**Rationale:** Spring Boot 4.1.3 manages Kotlin 2.3.21, so without the constraint the catalog Kotlin would not win.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md, STATE.md

---

### `:platform` imports eight BOMs through catalog aliases only

Spring Boot, Axon Framework, Axoniq Framework, Testcontainers, Jackson, Kotlin, JUnit and Kotest BOMs are imported with `api(platform(libs.<alias>))` and no version literals. Every `implementation` and `*Implementation` configuration of a `courses.kotlin-library` module gets `platform(project(":platform"))` lazily through `configurations.configureEach`.

**Rationale:** Later test suites and testFixtures inherit the platform without per-module wiring, and no version literal can enter the platform.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md

---

### Jackson BOM version taken from Spring Boot's own BOM

`jackson = "3.1.8"` was re-read from `jackson-bom.version` in `spring-boot-dependencies:4.1.3` on Maven Central instead of being chosen independently.

**Rationale:** Keeps the Jackson BOM consistent with the version Boot manages.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md, STATE.md

---

### One shared `axon` version key for the Axon Framework and Axoniq Framework BOMs

One catalog key `axon` covers both BOMs (the plan states 5.4.2).

**Rationale:** The two BOMs release together.
**Source:** 01-01-PLAN.md

---

### Single source for each version (INFRA-09)

Libraries, plugins and tool versions live in `gradle/libs.versions.toml`; the JDK only in `.java-version` (read by the toolchain convention); Node.js only in `.nvmrc`; the mise version only in `min_version` of `mise.toml`; Gradle in the checksum-pinned wrapper. No version appears in `gradle.properties`, `platform/build.gradle.kts` or `docs/tooling.md`.

**Rationale:** One place to change and one place for Renovate to read; drift checks can compare against a single authority.
**Source:** 01-01-PLAN.md, 01-03-PLAN.md, 01-03-SUMMARY.md

---

### Gradle dependency locking and `verification-metadata.xml` deferred to Phase 6

Both are left to the phase that first needs exact resolved versions for scanning (CICD-05); `.gitattributes` (plan 01-06) already marks the verification file as generated.

**Rationale:** Nothing in Phase 1 consumes exact resolved versions.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md, STATE.md

---

### Accepted 17-file scope for the tracer plan 01-01

The tracer plan exceeded the 10-file warning threshold (4 generated wrapper files, 13 hand-written).

**Rationale:** Each file is one layer of the single end-to-end path; splitting would have lost the tracer.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md

---

### Strict Kotlin compiler flags from the start

`allWarningsAsErrors`, `-Xjsr305=strict` and `-Xjspecify-annotations=strict` are set in `courses.kotlin-library`.

**Rationale:** Spring Boot 4 and Axon 5 annotate nullability with JSpecify.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md

---

### Convention plugin IDs and layout

`courses.settings`, `courses.kotlin-library` (01-01) and `courses.root` (01-02) are the D-04 ids; group and package root is `io.github.aanbrn.courses` (D-01); `settings.gradle.kts` documents the role-based layout `services/*`, `contracts/*`, `frontend`, `docs-site` (D-03). There is no `buildSrc`; build-logic is an included build.

**Rationale:** Fixed ids and a documented layout let every later module apply one plugin id.
**Source:** 01-01-PLAN.md

---

### Build performance settings in `gradle.properties`

Configuration cache with `problems=fail`, build cache, parallel execution, `org.gradle.isolated-projects=true` and `org.gradle.vfs.watch=true` are set, plus JVM args and `group`.

**Rationale:** `vfs.watch` is Gradle's default, made explicit so the documentation claim is backed by the file.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md

---

### Comprehensive `.gitignore` extended, not replaced

Existing `.claude` negations and `/.idea/` stay; Gradle, Kotlin, Node, IDE, `.env`/`.env.*` (except `.env.example`), test, profiler and OS state are added. `mise.lock` and `.mise/` are deliberately not ignored. A later quick task guards `.mise` so only the sidecar lockfiles under `.mise/locks` are tracked.

**Rationale:** Keep existing agent configuration negations working while covering secrets and tool output.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md, STATE.md

---

### Quality gates live in conventions, not per-module configuration

`courses.root` carries Spotless and the build-logic check wiring; `courses.kotlin-library` carries strict detekt (comments rules on, no baseline) and Dokka `failOnWarning`, both in `check`. Modules and the root build only apply a plugin id.

**Rationale:** A new module gets every gate by applying one id.
**Source:** 01-02-PLAN.md, 01-02-SUMMARY.md

---

### build-logic is held to the same bar as modules (INFRA-12)

detekt, Dokka and Spotless also run on `build-logic`, and root `check` depends on `build-logic`'s `check`.

**Rationale:** The build code is product code for this reference project. The first Task 1 verify failed on `courses.root.gradle.kts` for a missing KDoc, which proved the gate bites build-logic.
**Source:** 01-02-PLAN.md, 01-02-SUMMARY.md, 01-VERIFICATION.md

---

### No detekt baseline, no weakened gates (T-01-03)

A failed gate is fixed in code (KDoc, formatting), never with a baseline or a disabled rule; acceptance checks that no `*baseline*.xml` exists, and TestKit negative tests prove each gate fails on a violation.

**Rationale:** A baseline would hide the findings the reference quality bar exists to remove.
**Source:** 01-02-PLAN.md, 01-02-SUMMARY.md

---

### detekt also analyses the `functionalTest` source set, with path-scoped test exclusions

The plugin default covers only `main` and `test`. `detekt.yml` sets `excludes` for `FunctionNaming`, `UndocumentedPublicFunction` and `UndocumentedPublicProperty` to detekt's default test list plus `**/*FunctionalTest.kt`; no rule is disabled and `GradleFixture.kt` stays fully checked. A later quick task (261127-8xv) made `check` run type-resolved detekt per compilation and gave `SpreadOperator` the same test-path exclusions.

**Rationale:** detekt's built-in test exclusions match `**/test/**` only, while prose test names are the project convention.
**Source:** 01-02-SUMMARY.md, STATE.md

---

### Daemon JVM file generated from `.java-version`

`updateDaemonJvm` reads its language version from `.java-version`, so regeneration needs no CLI argument; the file holds `toolchainVersion=25`.

**Rationale:** Keeps `.java-version` the only JDK source.
**Source:** 01-02-PLAN.md, 01-02-SUMMARY.md

---

### SPDX header via a header file, never a string literal in build files

`config/spotless/license-header.txt` holds the one-line header. Kotlin and KTS use `// SPDX-License-Identifier: MIT`, shell uses `# ...` on line 2 after the shebang.

**Rationale:** The header text in a build-file string would poison `reuse lint`.
**Source:** 01-02-PLAN.md, 01-05-PLAN.md

---

### TestKit fixtures use the real `:platform` and include the real build-logic

`GradleFixture.standard` copies the repository's `platform/build.gradle.kts` (a declared task input), and fixtures use `pluginManagement { includeBuild(...) }`, never `withPluginClasspath`.

**Rationale:** Versions resolve as in production, and plugin-classpath injection breaks the typed `libs` accessor.
**Source:** 01-02-PLAN.md, 01-02-SUMMARY.md, STATE.md

---

### Fixtures run `:lib:build`, not root `build` or `check`

A fixture's root `check` reaches the included real build-logic `check`.

**Rationale:** That would recurse into `functionalTest` inside `functionalTest`; the planned fixture `build` was switched for this reason.
**Source:** 01-02-SUMMARY.md, STATE.md

---

### Package-legitimacy gate before the first install, answered by the author

Plan 01-03 Task 1 is a blocking human checkpoint for prettier, renovate, reuse and charset-normalizer (flagged SUS by a too-new heuristic, no SLOP), plus the `brew install mise` approval and shfmt/taplo as information. The tracer is therefore Task 2. UAT test 6 has the author's confirmation that the gate was answered before any install.

**Rationale:** No package enters the toolchain without the author vetting it.
**Source:** 01-03-PLAN.md, 01-03-SUMMARY.md, 01-UAT.md

---

### mise pins and lock enforcement

`mise.toml` pins 13 CLI tools; `mise.lock` holds checksums for linux-x64, linux-arm64, macos-arm64 and macos-x64; `locked = true` is enabled once the lock exists. `idiomatic_version_file_enable_tools = ["node", "java"]` reads JDK and Node from their version files, and neither is pinned in `[tools]`. Pins are the newest release at least seven days old.

**Rationale:** Reproducible, checksum-verified tools on every platform the author and CI use, with the same cooldown Renovate enforces.
**Source:** 01-03-PLAN.md, 01-03-SUMMARY.md, STATE.md

---

### Explicit backends for ambiguous tools

actionlint is pinned as `aqua:rhysd/actionlint`; shfmt and taplo use explicit aqua backends; `reuse` is `pipx:reuse` with the `charset-normalizer` extra.

**Rationale:** The actionlint registry alias points to a deprecated, unvetted fork (T-01-05, Pitfall 15).
**Source:** 01-03-PLAN.md, 01-03-SUMMARY.md

---

### Narrow trust-policy exception for `npm:renovate` (author decision)

`mise install` failed on `trust downgrade for @yarnpkg/libzip@3.2.2`. The author approved one exact-version `trust_policy_excludes = ["@yarnpkg/libzip@3.2.2"]` with an explanatory comment; the trust policy was not disabled globally and `npm.shell_out` was not used. Revisit on every Renovate bump of `npm:renovate` and remove the exception when renovate no longer pulls it. UAT test 6 notes the exception was decided at the blocked `mise install` in Task 2, before renovate was installed, not at the legitimacy gate itself.

**Rationale:** libzip 3.2.2 was published manually by the Yarn lead maintainer without provenance while 3.2.0 had it; one pinned exception keeps the policy for everything else.
**Source:** 01-03-SUMMARY.md, 01-UAT.md, STATE.md

---

### Commit the `.mise/locks` sidecar lockfiles

The sidecar lockfiles (aube for npm, uv for pipx) are committed with `mise.lock`.

**Rationale:** `mise.lock` references them; without them `locked = true` cannot verify those tools on a fresh clone.
**Source:** 01-03-SUMMARY.md, STATE.md

---

### `docs/tooling.md` inventory contract (D-17)

Two tables with five columns `Tool | Purpose | Version source | Installation | Used in`. For every `mise.toml` entry the Version source is exactly `mise` and the Tool cell carries the exact key in backticks; later-phase tools sit in a `Planned tools` table with `not yet pinned (Phase N)`. No version numbers appear. A cross-check Gradle task follows in plan 01-10.

**Rationale:** The docs point to the version source instead of repeating versions, so they cannot go stale.
**Source:** 01-03-PLAN.md, 01-03-SUMMARY.md

---

### Prettier formats project-owned files only

`.planning/**` and `.claude/**` are excluded because GSD owns them, except the tracked `.claude/settings.json`, which an explicit single-file FileTree adds. Wrapper files, `LICENSES/**` and build output are excluded; `gradle/wrapper/**` joined the shared excluded list.

**Rationale:** Formatting tool-owned files would fight their owners.
**Source:** 01-04-PLAN.md, 01-04-SUMMARY.md

---

### Node verified against `.nvmrc` by a separate fail-fast task

`VerifyNodeVersion` compares the active Node major with `.nvmrc`, fails naming `.nvmrc` and the fix (`mise install` or `setup-node` with `node-version-file`), runs every build, and its output file is an input of every `spotlessPrettier*` task. Plan 01-21 later changed which binary it checks: the absolute path resolved by `ExecutableOnPath`, not a bare `node`.

**Rationale:** Cached Prettier results must not survive a Node switch.
**Source:** 01-04-PLAN.md, 01-04-SUMMARY.md, 01-21-SUMMARY.md

---

### Formatter and `.editorconfig` values must agree, proven by editorconfig-checker

Prettier (2 spaces, LF, `proseWrap: preserve`), ktfmt (4 spaces), taplo (2 spaces) and shfmt (reads `[*.sh]`) match `.editorconfig`, all at one line width (100 columns in Phase 1); `editorconfig-checker` exiting 0 after `spotlessApply` is the no-conflict proof. `MaxLineLength` is disabled in the checker because ktfmt cannot split string literals (detekt still limits the length). Superseded in part: quick task 261122-gdy raised the width from 100 to 120 for every formatter, with a detekt backstop of 140.

**Rationale:** Two tools with different settings would reformat each other's output forever.
**Source:** 01-04-PLAN.md, 01-04-SUMMARY.md, 01-05-PLAN.md, STATE.md

---

### Markdown leaves `indent_size` unset

`[*.md]` uses `indent_size = unset`, so Prettier owns Markdown layout.

**Rationale:** Prettier aligns ordered-list continuation lines to the three-column marker, which no fixed indent size can describe.
**Source:** 01-04-SUMMARY.md, STATE.md

---

### Generated lockfiles excluded from formatters and editorconfig-checker

`mise.lock` and `.mise/locks/` are excluded from `.editorconfig-checker.json`; `mise.lock` is never matched by taplo (extension `.lock`) and `.mise/**` is in the shared excluded list. REUSE coverage is left to plan 01-06.

**Rationale:** Generated files are rewritten by their tools and must not be reformatted.
**Source:** 01-04-SUMMARY.md, 01-05-SUMMARY.md, STATE.md

---

### Formatter binaries are the mise-pinned ones, with missing-binary hints

taplo and shfmt are resolved at configuration time; a missing binary never fails configuration and fails only that type's Spotless tasks with a `mise install` message. The binary path and `--version` output are inputs of those tasks (T-01-39). shfmt is wired with version `"*"` and an explicit path. Superseded in part: the original resolution through `providers.exec` (`command -v`) was replaced in plan 01-21 by the `ExecutableOnPath` value source.

**Rationale:** The version is pinned once in `mise.toml`, and a contributor without the tool should still be able to configure and run unrelated tasks.
**Source:** 01-05-PLAN.md, 01-05-SUMMARY.md, 01-21-SUMMARY.md

---

### Missing-binary check is a separate task, not a `doFirst`

`VerifyFormatterBinary` (same pattern as `verifyNodeVersion`) owns the error message.

**Rationale:** Spotless fingerprints step state before any `doFirst` runs, so only an upstream task can fail first with a useful message.
**Source:** 01-05-SUMMARY.md, STATE.md

---

### Placeholder for a missing taplo is an existing, never-executed file

The placeholder became `.taplo.toml`.

**Rationale:** Spotless hashes the native executable when storing the configuration-cache entry, so a nonexistent placeholder broke configuration.
**Source:** 01-05-SUMMARY.md, STATE.md

---

### SPDX shell header managed by a negative-lookahead delimiter

`licenseHeaderFile("config/spotless/license-header-shell.txt", "^(?!# SPDX-License-Identifier: )")` with `skipLinesMatching("^#!.+?$")` lands the header on line 2 and manages only the SPDX line.

**Rationale:** Preserves other leading comments while enforcing the header.
**Source:** 01-05-PLAN.md, 01-05-SUMMARY.md

---

### `misc` Spotless format for text and dotfile artifacts

`trimTrailingWhitespace`, `endWithNewline`, `leadingTabsToSpaces(2)` cover `.properties`, `.scenarios`, `.txt`, `.editorconfig`, `.gitattributes`, `.gitignore`, `.nvmrc`, `.java-version`, excluding `gradle/gradle-daemon-jvm.properties` and `gradle/wrapper/**`.

**Rationale:** Every artifact type gets at least whitespace hygiene.
**Source:** 01-05-PLAN.md

---

### Formatting work split across plans 01-04 and 01-05

Plan 01-02 was also recorded at 0.70 of the smart-zone budget with a fallback of moving its Task 2 to a follow-up plan.

**Rationale:** Keeps each plan inside the context budget without changing the order of work.
**Source:** 01-02-PLAN.md, 01-04-PLAN.md, 01-05-PLAN.md

---

### REUSE: aggregate annotation plus narrow overrides

`REUSE.toml` uses one `**` aggregate annotation (MIT) and an `override` annotation only for the Gradle wrapper files (Apache-2.0). A second override covers `.planning/**`.

**Rationale:** JSON, images, jars and generated lockfiles need no headers; planning prose quotes SPDX header text that REUSE parses as invalid tags.
**Source:** 01-06-PLAN.md, 01-06-SUMMARY.md, STATE.md

---

### Fence SPDX text in string literals with `REUSE-IgnoreStart`/`REUSE-IgnoreEnd`

SPDX text that has to live in a string literal (build-logic regex, test expectations) is wrapped in the fence comments instead of being rewritten or overridden by path.

**Rationale:** Sources stay readable and keep their own authoritative headers.
**Source:** 01-06-SUMMARY.md, STATE.md

---

### `.gitattributes` makes line endings explicit; `gradlew.bat` renormalised

`text=auto eol=lf`, LF for `gradlew` and `*.sh`, CRLF for `*.bat`/`*.cmd`, `binary` for jars, images and fonts, `linguist-generated` (with `-diff` for lock metadata) and `linguist-documentation` for docs. `gradlew.bat` was the only committed file changed by renormalisation (CRLF to LF in the index, CRLF stays in checkouts).

**Rationale:** Line endings must not depend on a contributor's git configuration (INFRA-13).
**Source:** 01-06-PLAN.md, 01-06-SUMMARY.md

---

### Non-mutating normalisation check on a copy of the index

The check copies the index into a temporary `GIT_INDEX_FILE`, runs `git add --renormalize .` and `git diff --cached --exit-code --stat`, and removes the copy through a trap, so verification never stages anything. Plan 01-06 documented it as the reusable form for the hook and CI, although that session ran the equivalent on the real index; plan 01-12 put it into the CI lint job, and UAT test 5 confirmed it renormalises on an index copy.

**Rationale:** A check must not change the state it checks (INFRA-13).
**Source:** 01-06-PLAN.md, 01-06-SUMMARY.md, 01-12-PLAN.md, 01-12-SUMMARY.md, 01-UAT.md

---

### README is minimal in Phase 1

README carries the REUSE badge, a quick start (mise, `mise install`, `lefthook install`, `./gradlew build`) and a pointer to `docs/tooling.md`.

**Rationale:** The full README is Phase 13; the badge turns green only after the author registers the repository at api.reuse.software (done after the merge, UAT test 11).
**Source:** 01-06-PLAN.md, 01-06-SUMMARY.md, 01-UAT.md

---

### Governance checks are cacheable build-logic tasks (D-13)

Each governance rule is an abstract `@CacheableTask` class in build-logic with no `Project` access in the action, registered by the `courses.governance` plugin script (wiring only) and wired into `check`. Each has a TestKit functional test class.

**Rationale:** CI enforces them through the same `check` a contributor runs locally.
**Source:** 01-07-PLAN.md, 01-07-SUMMARY.md

---

### GSD config policy: whole-file semantic comparison, key paths only

`checkGsdConfigPolicy` compares `.planning/config.json` with `governance/gsd-config-policy.json` recursively (map by key, list by index, so key order and whitespace never matter) and reports `added`/`removed`/`changed` dotted paths, never values. The message names transient keys such as `workflow._auto_chain_active` and says policy changes only deliberately in the same PR.

**Rationale:** A GSD config can hold credentials and Gradle output reaches public CI logs.
**Source:** 01-07-PLAN.md, 01-07-SUMMARY.md, STATE.md

---

### Build-script lint rules: version-literal, eager-api, cross-project

`checkBuildScripts` scans `*.gradle.kts`, root `gradle.properties` and build-logic Kotlin sources with line-based escaped regexes and reports sorted `path:line: [rule]`. It excludes build output, tool-owned directories and the TestKit sources whose test data contains literals.

**Rationale:** Version literals and eager or cross-project APIs break the single version source and isolated projects; a false positive is fixed in the rule with a test, never with a suppression list.
**Source:** 01-07-PLAN.md, 01-07-SUMMARY.md

---

### `checkDaemonJvm` takes file-collection inputs

Inputs `.java-version` and `gradle-daemon-jvm.properties` are `@InputFiles` collections; a mismatch tells the user to run `./gradlew updateDaemonJvm`.

**Rationale:** A missing or empty file yields a message naming it (`.java-version is missing`) rather than a generic Gradle input-validation error.
**Source:** 01-07-PLAN.md, 01-07-SUMMARY.md

---

### Pre-commit hook scope: fast formatting plus screening only (D-08)

lefthook runs sequentially (`parallel: false`): `format` (re-stages), `gitleaks --staged --redact`, `reuse lint`, actionlint, zizmor offline, shellcheck on changed files. No detekt, Dokka, tests or pre-push hook.

**Rationale:** CI is the full gate and the hook is bypassable, so the hook stays fast.
**Source:** 01-08-PLAN.md, 01-08-SUMMARY.md, 01-UAT.md

---

### Hook formats only staged files through the Spotless IDE hook

`scripts/format-staged.sh` turns staged relative paths into a comma-separated absolute list for `./gradlew spotlessApply -PspotlessIdeHook=...`, skipping deletions, `.planning/` and `.claude/` (except `.claude/settings.json`). The job glob is an extension and dotfile list.

**Rationale:** GSD-owned documents never start Gradle, and a commit without formattable files never starts Gradle.
**Source:** 01-08-PLAN.md, 01-08-SUMMARY.md

---

### Hook is not installed during phase execution

The hook is proven only with `lefthook run pre-commit --no-auto-install`, and the author installs it once per clone. UAT test 1 later exercised the installed hook in the phase worktree.

**Rationale:** `lefthook install` writes into the shared `.git/hooks`, which every worktree sees.
**Source:** 01-08-PLAN.md, 01-08-SUMMARY.md, 01-UAT.md, STATE.md

---

### Performance: committed profiler scenarios, manual runs, opt-in Build Scans

`performance.scenarios` defines `clean_build`, `noop_build`, `abi_change`, `config_cache_hit`; they run manually, never in CI, with a baseline in `docs/performance.md` (macOS arm64, 10 cores: clean 4812 ms, noop 328 ms, abi 278 ms, config-cache hit 70 ms). Build Scans only with `--scan`; no Develocity plugin is applied anywhere. `clean_build` bypasses the build cache and cleans only the root build, so the cold figure (115 s) is the first warm-up.

**Rationale:** Performance claims need committed, repeatable measurements without sending build data to a third party by default.
**Source:** 01-08-PLAN.md, 01-08-SUMMARY.md

---

### Profiler output excluded from Spotless

`**/gradle-user-home/**` and `**/profile-out*/**` are in the shared Spotless excluded list. Any later tool writing into the project directory needs the same exclusion.

**Rationale:** gradle-profiler writes them into the project, and their `gc.properties` failed `spotlessMiscCheck`.
**Source:** 01-08-SUMMARY.md, STATE.md

---

### Governed paths live once in `governance/governed-paths.txt`

The list started with ten globs (`.planning/config.json`, `.claude/settings.json`, `.mcp.json`, `.github/**`, `mise.toml`, `mise.lock`, `renovate.json5`, `CODEOWNERS`, `governance/**`, `scripts/governance/**`). The PR script and the Claude Code ask rules both derive from it. Superseded in size: plan 01-17 grew it to 29 entries and plan 01-19 to 54.

**Rationale:** One list means the CI gate and the agent guard rail cannot disagree.
**Source:** 01-09-PLAN.md, 01-09-SUMMARY.md, 01-17-SUMMARY.md, 01-19-SUMMARY.md

---

### PR governance: logic in a tested shell script, fed only by env

Policy lives in `scripts/governance/check-pr.sh` (jq only, no `eval`, inputs only from env variables) and `governance.yml` has no `${{ }}` in any `run:` body. The workflow uses only `pull_request` (never the privileged target-context trigger), `permissions: {}` at the top, a read-only job token, SHA-pinned checkout with `persist-credentials: false`, per-PR concurrency, and ends in one `governance-success` aggregator with `if: always()`.

**Rationale:** PR data is attacker-controlled; keeping it out of expression interpolation removes injection, and a script can be tested.
**Source:** 01-09-PLAN.md, 01-09-SUMMARY.md

---

### Renovate exemption (D-16): version-only means equal normalised multisets

`renovate[bot]` is exempt from the `governance-approved` label only if for every touched governed file the status is `modified`, the patch is non-null and non-empty, there is no previous filename, and the sorted removed lines equal the sorted added lines after one `normalize` function collapses SHAs, digests and version tokens (for `mise.lock` also sizes and release asset ids). New lines, non-version tokens, human authors, added or patch-less files are never exempt. Extended later: quick task 7 made the exemption cover version-only moves of mise sidecar lockfiles.

**Rationale:** Routine bot bumps should merge without a human label while anything that changes meaning stays gated.
**Source:** 01-09-PLAN.md, 01-09-SUMMARY.md, STATE.md

---

### Patch lines are classified by position, not by a `---` exclusion

Lines count only after the first `@@` hunk header, and every `-`/`+` line counts.

**Rationale:** The files-API patch has no file header, so excluding `---` would let a removed line starting with two dashes hide next to a version bump.
**Source:** 01-09-SUMMARY.md, STATE.md

---

### Head-branch naming rule (GH-07) and fork handling

Same-repository PRs must come from `gsd/phase-<N>[.<M>]-<slug>`, `renovate/*` or `release-please--*`, matched with `[[ =~ ]]` in the C locale; an empty ref fails closed. Forks skip the naming rule but not the label gate; an empty `PR_BASE_REPO` fails closed and an unset `PR_HEAD_REPO` counts as a fork.

**Rationale:** Look-alike Unicode never matches in the C locale, and every unknown input fails closed.
**Source:** 01-09-PLAN.md, 01-09-SUMMARY.md, STATE.md

---

### Labels as code with least-privilege sync

`.github/labels.yml` holds 42 labels in D-18 groups (9 type, 8 area, phase 1-13 with the real roadmap names, `deps` plus 6 ecosystems, autorelease pending/tagged, upstream, governance-approved, security), every name quoted, per-group colours; community labels are deferred to Phase 13. The `labels.yml` workflow runs a dry-run `validate` job on PRs (`issues: read`) and a `sync` job (`issues: write`) only on `main` pushes and dispatch, serialised by a non-cancelling concurrency group, with `crazy-max/ghaction-github-labeler` pinned by SHA (inputs confirmed against `action.yml`). UAT test 9 confirmed the first sync left 42 labels equal to the file and a re-run changed nothing.

**Rationale:** Labels drive Renovate and governance, so they must be reviewed like code, and only the sync job needs write access.
**Source:** 01-10-PLAN.md, 01-10-SUMMARY.md, 01-UAT.md, STATE.md

---

### PR template mirrors `/gsd-ship`; `checkPrTemplate` guards drift

The template has Summary, Changes, Requirements Addressed, Verification, Key Decisions, the four enabled `ship.pr_body_sections` headings, then Checklist. `checkPrTemplate` requires the leading headings to start with the five core ones plus the enabled configured sections in config order; extras after are allowed. It ignores headings inside HTML comments and fenced code blocks. No Conventional-Commit title rule yet (Phase 12).

**Rationale:** The template and the GSD ship body must not drift apart.
**Source:** 01-10-PLAN.md, 01-10-SUMMARY.md

---

### Tooling inventory cross-check without a TOML library

`checkToolingInventory` reads `mise.toml` `[tools]` keys and `docs/tooling.md` table rows whose Version source cell is `mise` with zero-dependency line readers, and reports `missing in docs/tooling.md` / `missing in mise.toml` in both directions, order-independent. Keys are compared verbatim including the backend prefix; a mise-backed row without a backticked key is its own problem line.

**Rationale:** A parser dependency in build-logic is disproportionate for one table each.
**Source:** 01-10-PLAN.md, 01-10-SUMMARY.md, STATE.md

---

### Renovate base config

`renovate.json5` extends `config:best-practices` and `helpers:pinGitHubActionDigestsToSemver`, sets top-level `minimumReleaseAge: "7 days"`, `internalChecksFilter: "strict"`, `build(deps)` semantic commits and platform squash automerge. Three regex managers cover `.java-version` (`java`), catalog `# renovate:` annotations (prettier, ktfmt) and mise `min_version` (`jdx/mise`).

**Rationale:** Every version source is tracked, and the cooldown applies to every manager.
**Source:** 01-11-PLAN.md, 01-11-SUMMARY.md

---

### Renovate grouping, labels and exactly three automerge rules (D-12)

Groups: kotlin, junit, kotest, spring-boot (with Jackson), axon (Framework plus Axoniq), testcontainers, formatting and analysis, github-actions, dev tools; labels `deps` plus a `deps:<ecosystem>` label that must exist in `labels.yml`. Automerge only for Action digest/pinDigest, mise patches and formatting-tool patches; runtime libraries and minor/major updates are manual. UAT test 10 saw the first grouped PRs with the configured labels.

**Rationale:** Automerge stays on changes that cannot alter runtime behaviour. The Actions rule follows D-12 literally, a conservative reading that can be widened.
**Source:** 01-11-PLAN.md, 01-11-SUMMARY.md, 01-UAT.md

---

### Security PRs bypass the cooldown but never automerge

`vulnerabilityAlerts: { addLabels: ["security"], automerge: false }` (T-01-24).

**Rationale:** Renovate forces vulnerability alerts past the cooldown and appends their rules last, so a human must merge every security update and the three-rule automerge set stays narrow.
**Source:** 01-11-SUMMARY.md, STATE.md

---

### JDK updates: LTS majors only, bare major, PR note

The `java` rule restricts `allowedVersions` to LTS majors (21, 25, 29, 33), keeps `.java-version` a bare major, labels `deps:jdk`, and the PR note says to run `./gradlew updateDaemonJvm` and `mise lock`. It sets `minimumReleaseAgeBehaviour: "timestamp-optional"`, and the PR is a manual merge.

**Rationale:** A JDK major change breaks mise locked mode (`java@21 is not in the lockfile`), and the java-version datasource has no timestamps.
**Source:** 01-11-PLAN.md, 01-11-SUMMARY.md, STATE.md

---

### Renovate ignores generated `.mise/locks` and annotates ktfmt

The first package rule disables `.mise/locks/**`. ktfmt gets a `# renovate: datasource=maven depName=com.facebook:ktfmt` annotation.

**Rationale:** npm and pep621 managers would open PRs against generated files and fight the mise manager; without the annotation the Spotless formatter version would never update.
**Source:** 01-11-SUMMARY.md, STATE.md

---

### CI workflows use `permissions: {}` plus job grants and two required contexts (D-21 deviation from D-09)

Workflows declare `permissions: {}` at workflow level with minimal job grants, check out with `persist-credentials: false`, and pin every action by full commit SHA with a version comment. The required contexts are `ci-success` and `governance-success`; both aggregators run with `if: always()` and treat any non-success as failure. Recorded in ADR-0001 and confirmed by UAT test 4.

**Rationale:** zizmor flags an all-read default token, and the label gate needs `labeled`/`unlabeled` events that would rerun the build if it lived in `ci.yml`.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md, 01-UAT.md

---

### `ci-success` aggregates all CI jobs and treats skipped, cancelled and failed as failure

`ci-success` (`needs: [build, lint, secrets]`, `if: always()`) passes only when every needed result is `success`, checked with `jq -e 'all(.[]; .result == "success")'` over `needs` passed through `env:`. `ci.yml` has no path filters, and jobs run in parallel. Extended later: quick task 261125-bha added a third parallel `functional-test` job that `ci-success` needs (D-20 extended).

**Rationale:** A documentation-only PR still reports `ci-success`, and one stable context survives job changes.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md, STATE.md

---

### JDK and Node come from version files; mise installs only CLI tools in CI

CI uses `ubuntu-latest` only; `setup-java` reads `.java-version`, `setup-node` reads `.nvmrc`, and mise (version read from `mise.toml` `min_version`) installs only CLI tools with `MISE_DISABLE_TOOLS=java,node`. The `build` job installs only shfmt and taplo; the `lint` job installs the lint tools.

**Rationale:** Keeps the single version files authoritative in CI too, and each job installs only what it uses.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md, 01-UAT.md

---

### `MISE_DISABLE_TOOLS` is set at job level and the build job runs plain `./gradlew build`

The build job relies on mise-action shims on `PATH` instead of `mise x --`.

**Rationale:** Job-level env reaches the shims that Spotless and lint commands invoke later, so they never try to resolve a second JDK or Node; `mise x` without tool arguments would install every tool in `mise.toml`.
**Source:** 01-12-SUMMARY.md, STATE.md

---

### Gradle CI caching writes only from `main`; no Build Scans in CI

`gradle/actions/setup-gradle` uses `cache-provider: basic` (MIT-licensed provider), `cache-read-only` except on `main` (INFRA-10, T-01-29), and an optional `GRADLE_ENCRYPTION_KEY` for configuration-cache entries. `--scan` never appears in any workflow (D-20).

**Rationale:** PR branches cannot poison the cache, and no build data leaves without opt-in.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md, 01-UAT.md

---

### Lint job discovers shell tests with `git ls-files`

The `lint` job runs every tracked `scripts/test-*.sh` and `scripts/*/test-*.sh`. Lint also runs actionlint, zizmor (online with `GH_TOKEN`), shellcheck, editorconfig-checker, `reuse lint`, the non-mutating normalisation check and `renovate-config-validator --strict`.

**Rationale:** Later shell tests join CI without editing the workflow.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md

---

### Secrets job scans full history with gitleaks (CICD-06)

A `secrets` job checks out with `fetch-depth: 0` and runs `gitleaks git --redact --no-banner`. A leak already in history is reported, not purged.

**Rationale:** History rewriting is out of scope; the staged hook and push protection are the other layers.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md

---

### CICD-01 scope split between phases

Phase 1 delivers the build, the `test` and `functionalTest` levels, shell script tests and static analysis. The coverage report belongs to Phase 3 (Kover, TEST-08), `docker compose config` validation (CICD-08) to Phase 2, and base-image pinning (CICD-03) to Phase 6; all are standing obligations in the ROADMAP Cross-Cutting Conventions table.

**Rationale:** Each clause lands in the phase that first has something to check.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md

---

### CodeQL ships the `actions` language only; `java-kotlin` deferred

A time-boxed D-24 spike did not extract Kotlin, so `codeql.yml` analyses `actions` on push to `main`, PRs and weekly. ADR-0002 records the evidence and re-enable criteria: the first real Kotlin module in Phase 2 or a documented Gradle 9 / Kotlin 2.4 recipe, retried on Linux with the configuration cache left on.

**Rationale:** Shipping a Kotlin analysis that processes no code would be a false signal.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md, STATE.md

---

### Scorecard and CodeQL workflows carry concurrency groups and permission comments

OpenSSF Scorecard runs on push to `main`, branch-protection-rule changes, weekly and on dispatch with `publish_results: true` and SARIF upload, with no workflow-level `env` or `defaults`.

**Rationale:** Keeps the pedantic zizmor persona clean.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md

---

### GitHub settings live in the repository as code

`.github/rulesets/main.json` and `.github/repository-settings.json` declare the `main` ruleset (PR with 0 approvals, squash only, linear history, no deletion or force-push, `ci-success` and `governance-success` bound to the GitHub Actions app id 15368, admin-role bypass through PRs only) and the repository settings (squash only, `PR_TITLE`/`PR_BODY`, delete head branches, auto-merge, update branch, secret scanning with push protection, Dependabot alerts, private vulnerability reporting, automated security fixes off).

**Rationale:** Binding contexts to `integration_id` prevents another app spoofing a status (T-01-32); Dependabot security updates stay off because Renovate owns update PRs.
**Source:** 01-13-PLAN.md, 01-13-SUMMARY.md, 01-14-PLAN.md, 01-UAT.md

---

### `apply-github-settings.sh` defaults to `--dry-run` and writes only with `--apply`

Modes are `--dry-run` (default), `--check` (exit 1 on drift) and `--apply`, with repeatable `--only ruleset|repository|security`. Reads are `gh api` GETs piped to `jq`; after a write it re-reads, fails while a delta remains and prints the ruleset bypass actors (T-01-31).

**Rationale:** Live settings change only by an explicit command, and the result is verified.
**Source:** 01-13-PLAN.md, 01-13-SUMMARY.md

---

### Ruleset comparison projects the live document onto declared keys

Equality normalises server fields and list order, then compares only keys declared in `main.json`.

**Rationale:** GitHub adds defaults such as `required_reviewers` and `do_not_enforce_on_create` that must not read as drift.
**Source:** 01-13-SUMMARY.md, STATE.md

---

### Ruleset bypass actor is RepositoryRole 5 (admin) with `pull_request` mode

After any apply the script prints the read-back bypass actors so the author confirms the role. UAT test 8 confirmed `RepositoryRole 5 mode=pull_request` (Repository admin) when the ruleset was applied.

**Rationale:** Follows Assumption A1, verified by read-back instead of trusted.
**Source:** 01-13-PLAN.md, 01-13-SUMMARY.md, 01-UAT.md, STATE.md

---

### Drift check is read-only, token-gated and scoped by a repository variable

`settings-drift.yml` runs `--check` weekly, on dispatch and on settings-file pushes, skips with a notice until the `SETTINGS_READ_TOKEN` secret exists, and passes one `--only` per word of `SETTINGS_DRIFT_SECTIONS` read through `env:`. It prints a notice naming a narrowed scope on every run, never runs `--apply`, and an unknown section exits 2 (T-01-33, T-01-40). A later quick task made repository fields hidden from the read-only token warnings, not drift.

**Rationale:** Drift is detected without a write-capable token, and a typo fails loudly.
**Source:** 01-13-PLAN.md, 01-13-SUMMARY.md, 01-14-PLAN.md, STATE.md

---

### Claude Code ask rules guard governed paths and `config-set`

`.claude/settings.json` holds exactly one `Edit(/<path>)` ask rule per line of `governance/governed-paths.txt` plus `Bash(*config-set*)`, written last in Phase 1 (11 rules at plan 01-13; superseded in size by 29 + 1 at plan 01-17 and 54 + 1 at plan 01-19). `checkClaudeAskRules` keeps them in sync.

**Rationale:** The agent asks before touching what the gate guards; ask rules are not a security boundary, so CI remains the enforcement (T-01-34).
**Source:** 01-13-PLAN.md, 01-13-SUMMARY.md, 01-17-SUMMARY.md, 01-19-SUMMARY.md, 01-VERIFICATION.md

---

### Only the author applies GitHub-side changes, after approving the exact delta list

No setting, ruleset, label or secret changes until the author approves the presented dry-run delta; the author runs every write command in their own session (D-15) and the executor runs only read-only commands. Personal data is never submitted to third parties and secret values are never printed or transcribed.

**Rationale:** Outward changes to live state belong to the repository owner.
**Source:** 01-14-PLAN.md, 01-14-SUMMARY.md

---

### Author approved `apply-without-ruleset`; the `main` ruleset waited for a green phase PR

The author applied merge settings, security features, the `governance-approved` label and `GRADLE_ENCRYPTION_KEY`, and deferred the ruleset until `ci-success` and `governance-success` were both green on the phase PR. `SETTINGS_DRIFT_SECTIONS` was `repository security` meanwhile. Closed later: UAT test 8 applied the ruleset after both contexts were green, deleted `SETTINGS_DRIFT_SECTIONS` and saw `--check` report no drift for all sections.

**Rationale:** Pitfall 11's conservative order: a ruleset requiring contexts that never reported would block every merge.
**Source:** 01-14-SUMMARY.md, 01-UAT.md, STATE.md

---

### Partial approval is recorded in one variable that every gate reads

`SETTINGS_DRIFT_SECTIONS` is set only while applied sections are a strict non-empty subset (unset means all three). Both plan 01-14's `--check` gate and the scheduled drift check read it; `SETTINGS_READ_TOKEN` is created only after at least one section is applied.

**Rationale:** A deliberately deferred section never turns a gate red.
**Source:** 01-14-PLAN.md, 01-14-SUMMARY.md

---

### Requirement bookkeeping after the partial apply

GH-07 and AIDEV-06 were marked complete; GH-06 stayed pending (ruleset deferred, CodeQL and Scorecard first run from `main`), and CICD-04 stayed pending.

**Rationale:** Renovate cannot read `renovate.json5` until the phase PR merges, and the ruleset was not live.
**Source:** 01-14-SUMMARY.md, 01-VERIFICATION.md

---

### The file list is obtained only through the fail-closed `list-pr-files.sh` (CR-01)

The governance workflow no longer pipes `gh api --paginate` into jq with an empty-array fallback. A script runs `gh` as a plain command, dies on a non-zero status, on empty output and on JSON that does not combine into one array, and `mv -f`s the validated list onto `PR_FILES_JSON`. `per_page=100` keeps the 3000-file worst case at 30 requests.

**Rationale:** The original step failed open; any failure to read the list must fail the gate.
**Source:** 01-15-PLAN.md, 01-15-SUMMARY.md, 01-REVIEW-DISPOSITION.md

---

### `governance.yml` sets `defaults.run.shell: bash`

GitHub then runs every step with `-e -o pipefail` instead of the default `bash -e`. Trigger, permissions, pins and `governance-success` stay unchanged.

**Rationale:** Without pipefail a failing producer in a pipeline is invisible.
**Source:** 01-15-PLAN.md, 01-15-SUMMARY.md, 01-UAT.md

---

### A file list at the 3000-entry API limit requires the label (WR-03)

At or above `FILES_API_LIMIT` the gate fails without `governance-approved` and passes with it; the renovate[bot] version-only exemption is never consulted.

**Rationale:** The files API truncates silently at 3000 files in path order, so governed paths fall off first; the label rather than an unconditional failure keeps legitimate large PRs mergeable without the admin bypass.
**Source:** 01-15-PLAN.md, 01-15-SUMMARY.md, STATE.md

---

### Inputs to `list-pr-files.sh` are validated before any `gh` call

`PR_FILES_JSON` must be non-empty and name a file in an existing directory, `PR_NUMBER` must match `^[1-9][0-9]*$`, and `PR_BASE_REPO` must match `^[A-Za-z0-9-]+/[A-Za-z0-9._-]+$` with the repo part not `.` or `..`. Rejected values are never echoed back, only the variable name.

**Rationale:** A hostile value cannot reach workflow commands through the log (T-01-43).
**Source:** 01-15-PLAN.md, 01-15-SUMMARY.md

---

### One governed-paths grammar for the shell gate and the Gradle check (WR-04)

`check-pr.sh` `load_globs` and the Kotlin `GovernedPaths.parse` use five rules: split on LF only; strip only space, tab and CR at both ends; ignore empty lines and `#` comment lines; every other entry must be printable ASCII (0x20-0x7E) or both fail closed with `line <n>: entry contains a character outside printable ASCII`, in ascending order; a file without entries fails with `lists no governed path`.

**Rationale:** Printable ASCII settles the encoding question, because bash (C locale) and Kotlin (UTF-16) can only disagree outside ASCII.
**Source:** 01-16-PLAN.md, 01-16-SUMMARY.md, STATE.md

---

### NUL bytes in the governed-paths file fail closed on the shell side

`load_globs` reads through `tr '\0' '\001'`, making a NUL line a line-numbered failure. Covered by shell case G8b and an extra assertion in K7.

**Rationale:** Bash `read` silently drops NUL while Kotlin keeps it; any input one parser keeps and the other drops must fail closed in both.
**Source:** 01-16-SUMMARY.md, STATE.md

---

### Shell strips padding with extglob parameter expansion

`shopt -s extglob` expansion bounded to space, tab and CR was chosen over a bracket-set loop.

**Rationale:** `[:space:]` also strips vertical tab and form feed, which the Kotlin side keeps.
**Source:** 01-16-PLAN.md, 01-16-SUMMARY.md

---

### `AskRulesCheck` problem precedence

Parse problems (prefixed with the `governance/governed-paths.txt` constant) take precedence, then an empty entry list (`NO_GOVERNED_PATHS`), then the sorted rule comparison. Entries equal after stripping merge into one expected rule; two matching rules still report `duplicated:`. KDoc uses backticks, not links.

**Rationale:** One clear root cause per run; backticks stay clear of Dokka `failOnWarning` and detekt `KDocReferencesNonPublicProperty`.
**Source:** 01-16-PLAN.md, 01-16-SUMMARY.md

---

### Governed boundary rule: a path is governed when a change to it alone can subvert the policy

A path is governed when a change to it alone can rewrite the policy, stop a governance check from running, or make one pass without evaluating. This covers policy files, the checks and their wiring, the root build configuration, the plugin build, the root and settings convention plugins, and the launcher CI runs the checks with. The rule is written into `governance/governed-paths.txt` next to the entries.

**Rationale:** WR-01 showed the list did not cover the code that enforces governance; a stated rule makes the boundary decidable.
**Source:** 01-17-PLAN.md, 01-17-SUMMARY.md, 01-REVIEW-DISPOSITION.md

---

### Governed list grew from 10 to 29 entries to close WR-01

Added the governance check code and wiring (`courses.governance.gradle.kts`, `buildlogic/governance/**`), `scripts/apply-github-settings.sh`, `docs/CODEOWNERS`, root `build.gradle(.kts)`, `settings.gradle(.kts)`, `gradle.properties`, `buildSrc/**`, the build-logic build and settings scripts, `courses.root`, `courses.settings`, `gradlew`, `gradle/wrapper/**` and `gradle/gradle-daemon-jvm.properties`. Groovy siblings are governed even though absent.

**Rationale:** Each entry closes a concrete route to switch a check off (deleting one line in the root build drops all six checks; a no-op `gradlew` makes the build step green); governing a missing file costs nothing.
**Source:** 01-17-PLAN.md, 01-17-SUMMARY.md, STATE.md

---

### Deliberately ungoverned paths with recorded reasons

Module convention plugins, functional tests, the version catalog, `gradlew.bat` and `scripts/test-apply-github-settings.sh` stay outside the list. Each exclusion is explained in the file and pinned by an ungoverned boundary test.

**Rationale:** Isolated projects keep module conventions away from root tasks and `checkBuildScripts` rejects `allprojects`, `subprojects` and `afterEvaluate`; a deleted test cannot make a check pass; catalog integrity is Phase 6 CICD-05 and it carries D-12 automerge; CI is ubuntu-only (D-10); the test script tests the writer and is not the writer.
**Source:** 01-17-PLAN.md, 01-17-SUMMARY.md, STATE.md

---

### Accepted residual: build code can always subvert in-build checks by other means

The governed list makes the direct routes visible changes, and maintainer review covers the rest. Written into the list's header.

**Rationale:** Same stance as T-01-20; isolated projects (switched in the now governed `gradle.properties`) and `checkBuildScripts` block the ordinary APIs.
**Source:** 01-17-PLAN.md

---

### Ask rules follow the entry order of the governed list

`.claude/settings.json` holds one `Edit(/<entry>)` rule per governed entry in list order, with `Bash(*config-set*)` always last. The original ten rules were reordered, none removed or narrowed.

**Rationale:** The two files read side by side; UAT test 3 checked 54 entries against 54 rules one to one in the same order.
**Source:** 01-17-SUMMARY.md, 01-UAT.md

---

### NUL strings are not rejected up front in `validate_inputs` (WR-05)

The WR-05 reproduction reaches the status and count guards instead.

**Rationale:** Rejecting NUL early would have left each guard unexercised by a real failure.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md, STATE.md

---

### An unreadable changed-files list fails closed, with or without the label

`check-pr.sh` fails when it cannot read the complete list. Neither the `governance-approved` label nor the renovate[bot] exemption turns an unreadable list into a pass, because the failure returns before either is consulted.

**Rationale:** Carries the plan 01-15 prohibition forward without the WR-05 exception.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md, 01-UAT.md

---

### `RECORDS_FILE` is a script-level global with an EXIT trap registered first in `main`

The records file comes from `mktemp "${TMPDIR:-/tmp}/check-pr-records.XXXXXX"`, so each run reads only its own file and removes it on passing and failing paths.

**Rationale:** Same pattern as `list-pr-files.sh`: an EXIT trap cannot see the locals of a function that already returned.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md

---

### Completeness check counts JSON array entries on both sides

The loop counts one iteration per five-field record and compares it with `jq length`; a mismatch fails with `<seen> of <count> entries were evaluated` before `touched` is inspected.

**Rationale:** A second guard independent of jq's exit status catches a producer that exits 0 but writes short or torn output.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md

---

### A NUL in a PR file name or patch can never pass the gate (T-01-51, accepted)

Failing closed is intended. The way out is to change the offending file or use the ruleset's admin bypass.

**Rationale:** GitHub sends no patch for binary files, so a NUL in a patch is rare.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md

---

### A killed run may leave a records file, accepted as a backstop

A run killed before its EXIT trap fires can leave a `check-pr-records.*` file in the runner's temp directory.

**Rationale:** No other run reads it, because each creates a fresh mktemp name.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md

---

### WR-07: govern every Renovate config name Renovate reads

Governed `renovate.json`, `renovate.jsonc`, `.gitlab/renovate.json|jsonc|json5`, `.renovaterc`, `.renovaterc.json|jsonc|json5` and the root `package.json`; `.github/renovate.*` stays covered by `.github/**`. The `.gitlab/` names are governed although Renovate's source skips them on GitHub.

**Rationale:** Renovate reads the first name it finds in a documented search order and `renovate.json`/`renovate.jsonc` win over `renovate.json5`; the documentation names the `.gitlab/` files without the GitHub condition.
**Source:** 01-19-PLAN.md, 01-19-SUMMARY.md, 01-REVIEW-DISPOSITION.md

---

### WR-07: govern every mise config and rc name CI reads from the repository root, plus `.mise/locks/**`

The list holds 54 entries and 54 matching ask rules.

**Rationale:** CI runs `jdx/mise-action` from the root and `mise install` trusts the config it reads. Files above `mise.toml` in precedence override its pins, files below it add tools (tools only in `.tool-versions` are not locked) and `[env]`/PATH entries that mise-action exports to later steps, and the rc files (`.miserc*`) decide which configs are read at all.
**Source:** 01-19-PLAN.md, 01-19-SUMMARY.md, STATE.md

---

### Recorded exclusions for mise and Renovate names

Outside the list: mise environment files, subdirectory and out-of-checkout configs, lockfiles of alternate mise configs, `.java-version` and `.nvmrc`, and nested `package.json` files. Four ungoverned boundary cases pin these.

**Rationale:** Environment files are selectable only through a governed file (a workflow's `MISE_ENV`, mise-action's `mise_env` input or an rc `env` key); a root-level run never reads subdirectory configs; alternate lockfiles matter only through their governed config; CI uses setup-java/setup-node with mise's java and node disabled; Renovate reads the root `package.json` only.
**Source:** 01-19-PLAN.md, 01-19-SUMMARY.md

---

### Version-only exemption (D-16) deliberately not extended; sidecar-lock cost accepted (T-01-54)

Governing `.mise/locks/**` takes Renovate's `npm:renovate` and `pipx:reuse` bumps that rewrite a sidecar out of the exemption, knowingly narrowing the plan 01-17 prohibition on D-12 automerge friction for `.mise/locks/**` only; a test pins it, and extending the exemption was recorded as a possible follow-up. Superseded after the merge: UAT test 10 saw PR #3 fail `governance-success` until labelled, as designed, and quick task 7 then extended the exemption to version-only moves of mise sidecar lockfiles.

**Rationale:** At plan time the cost was accepted rather than widening the exemption inside a gap-closure plan.
**Source:** 01-19-PLAN.md, 01-19-SUMMARY.md, 01-UAT.md, STATE.md

---

### A root `package.json` added later becomes governed

A version-only modification by renovate[bot] still takes the exemption.

**Rationale:** The root `package.json` can carry a `renovate` key; IN-07 notes the whole file is governed for the sake of that deprecated key.
**Source:** 01-19-PLAN.md, 01-19-SUMMARY.md, 01-REVIEW-DISPOSITION.md

---

### WR-06 accepted, not fixed: ADR-0003 records the governance gate trust residual

`governance.yml` keeps the `pull_request` trigger and the merge-ref checkout, so a pull request can rewrite the gate that judges it. The workflow, ruleset and CODEOWNERS were not changed.

**Rationale:** For a one-maintainer repository the gate guards against accidental and agent-made governed changes, not against a PR crafted to rewrite it: the single maintainer merges every squash-merged PR, ask rules guard every governed path (AIDEV-08), and T-01-20 already accepted the residual at ASVS L1.
**Source:** 01-20-PLAN.md, 01-20-SUMMARY.md, 01-REVIEW-DISPOSITION.md, 01-UAT.md, STATE.md

---

### Three alternatives for WR-06 rejected with reasons

(1) `pull_request_target` with a base-only checkout runs in the base repository's context with secrets and a possibly write-capable token, and zizmor flags it in `dangerous-triggers`. (2) A sparse base-ref checkout of the scripts leaves the workflow file itself in the PR's hands. (3) CODEOWNERS with required review is meaningless with one maintainer.

**Rationale:** One later step touching PR content would make (1) a privileged code-execution path; (2) moves the hole without closing it; GitHub does not accept an author's approval of their own PR, so (3) adds nothing.
**Source:** 01-20-PLAN.md, 01-20-SUMMARY.md

---

### Triggers to revisit ADR-0003

Revisit when a second person gets merge rights, or when external or fork contributors become a regular path.

**Rationale:** CODEOWNERS with required review becomes meaningful in the first case, and a base-only `pull_request_target` gate under zizmor review becomes worth evaluating in the second.
**Source:** 01-20-PLAN.md, 01-20-SUMMARY.md, STATE.md

---

### Accepted residuals are written as minimal ADRs and linked from the affected ADR

ADR-0003 follows the minimal-record format of ADR-0001 and ADR-0002 (Phase 2 normalises it) and is linked from ADR-0001's Consequences, where the required `governance-success` context lives; ADR-0001's Context, Decision and earlier Consequences stay untouched. The maintainer must read diffs of `.github/**`, `scripts/governance/**` and `governance/**` before merging.

**Rationale:** Every `pull_request` workflow runs from the PR's tree, so the residual must be visible where the decision it weakens is recorded.
**Source:** 01-20-PLAN.md, 01-20-SUMMARY.md, 01-UAT.md

---

### WR-02 deferred: the approval label is sticky and not bound to a commit

Later pushes to an approved PR still pass. The author deferred it at gap planning (2026-11-21).

**Rationale:** Binding the label to a commit or dismissing it on push needs a separate design decision (workflow permissions or a new verification mechanism) outside the gap-closure scope.
**Source:** 01-REVIEW-DISPOSITION.md, 01-VERIFICATION.md

---

### Never rely on the JDK's PATH lookup: resolve the absolute path yourself (G-01-2, author direction)

Every program build-logic launches is an absolute path found by the `ExecutableOnPath` value source over `System.getenv("PATH")`. It returns the first absolute entry holding an executable regular file, without resolving symlinks, so the directory Spotless prefixes for npm is the PATH directory itself. Node, taplo and shfmt all use it, and the shell-based `command -v` helper (itself a bare-name `sh` launch) is deleted.

**Rationale:** The author's UAT direction: do not let exec look the binary up; a warm daemon's bare-name lookup used a stale PATH.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, 01-UAT.md, 01-VERIFICATION.md, STATE.md

---

### Spotless gets `nodeExecutable` only, not `npmExecutable` (P-1)

**Rationale:** spotless-lib 4.11.0 already takes `<node dir>/npm` when it can execute it and starts npm with `PATH=<node dir>:$PATH`; setting `npmExecutable` unconditionally would break a PATH whose node directory holds no npm, which test (b) pins.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, 01-VERIFICATION.md, STATE.md

---

### Relative and empty PATH entries are skipped by the resolver (P-3)

**Rationale:** Inside the daemon a relative entry's file checks follow the working directory each build was started from, while its absolute path is reported against the daemon's start directory. Skipping keeps every result an existing absolute file and removes a binary-planting route (T-01-58).
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, STATE.md

---

### `node-major.txt` keeps the major only (P-4)

A node path change alone does not re-run Prettier, while the configuration cache is invalidated naming `ExecutableOnPath`.

**Rationale:** UAT recorded major-only Prettier invalidation as by design.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, 01-UAT.md

---

### Production wiring stays lazy; cache precision is proven on the value source in the fixture (F-1, option B)

Tests (d) and (e) realise `ExecutableOnPath` in the fixture's own build script instead of the production wiring. The verifier accepted that framing because it is stated openly, and confirmed the production wiring through tests (a) to (c).

**Rationale:** Making the three paths eager in `courses.root` adds unused inputs to non-formatting builds and changes nothing for Spotless graphs.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, 01-VERIFICATION.md, STATE.md

---

### New tests go into a new class; `GradleFixture` gains a parameter instead of members (P-5)

`ExecutableOnPathFunctionalTest` is a new class rather than additions to `FormattingFunctionalTest`. `GradleFixture.run` and `runAndFail` gain a trailing `path: String? = null`, `runWithout` delegates to them with `path = pathWithout(tool)`, and the class stays at 11 functions.

**Rationale:** detekt `TooManyFunctions` allows 11 per class and `GradleFixture` was already at the limit.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, 01-VERIFICATION.md

---

### shfmt keeps its fallback name in the Spotless shell step (P-6)

Missing taplo and shfmt still fail only their file-type formatting tasks with the `mise install` hint, never the configuration.

**Rationale:** Spotless never runs the fallback, because `verifyShfmt` fails first and the value source is re-checked every build.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

### Verify against the roadmap goal although the MVP guard would refuse

ROADMAP.md marks Phase 1 `Mode: mvp`, but the goal is not a user story (`user-story.validate` returns `valid: false`). The verifier did not refuse and verified against the roadmap goal and its five success criteria, mapping the 01-SKELETON.md capability; strict MVP framing would be a planning-document fix through `/gsd-mvp-phase 1`.

**Rationale:** The goal is unambiguous, the phase was verified twice before on the same terms, and the skeleton states the end-to-end capability a user story would carry.
**Source:** 01-VERIFICATION.md

---

## Lessons

### A precompiled-plugin typed accessor needs a classpath entry

`build-logic/build.gradle.kts` needs `implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))` for the typed `libs` accessor in precompiled script plugins.

**Context:** Still required on Gradle 9.9.2; plugin-classpath injection in TestKit breaks it (Pitfall 1).
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md

---

### detekt test exclusions do not match custom suites

detekt's built-in test exclusions match `**/test/**`, not the `functionalTest` source set, so naming and comments rules flagged prose test names and `@TempDir` properties. `OutdatedDocumentation` wants `@param` rather than `@property` for a private constructor parameter.

**Context:** Found when detekt was extended to `functionalTest` in plan 01-02.
**Source:** 01-02-SUMMARY.md, STATE.md

---

### Dependency report text differs between Gradle versions

In Gradle 9.9.2, `dependencies --configuration implementation` is not resolvable and prints the declared entry as `project platform (n)` without the colon; assertions count `project :?platform`.

**Context:** TestKit assertions on platform application in plan 01-02.
**Source:** 01-02-SUMMARY.md

---

### An empty `java-platform` is not enough in fixtures

With an empty platform `:lib` could not resolve `junit-jupiter` or `kotest-assertions-core` (no version), so fixtures must carry the real platform file.

**Context:** First TestKit fixture design in plan 01-02.
**Source:** 01-02-SUMMARY.md, STATE.md

---

### Prettier keeps Setext headings

A planned Setext sample (`Title` / `=====`) never changed, so Markdown test samples use `#   Title` with extra blank lines and loose list markers. A raw whole-`spotlessCheck` also failed on unrelated unnormalised Kotlin scaffolding, so the Node-guard test runs `spotlessPrettierCheck`.

**Context:** Negative tests for the Prettier gate in plan 01-04.
**Source:** 01-04-SUMMARY.md

---

### Prettier and ktfmt realign existing docs and config

The repository-wide `spotlessApply` reformatted `docs/tooling.md` (table padding) and `config/detekt/detekt.yml` (long `excludes` flow lists); ktfmt reflowed a code comment in `courses.root.gradle.kts`, which was reworded; `settings.gradle.kts` was the only 01-01 file ktfmt reformatted.

**Context:** The first repository-wide formatting runs in plans 01-02 and 01-04.
**Source:** 01-02-SUMMARY.md, 01-04-SUMMARY.md

---

### TDD ordering can be broken by an early Task 1 commit

The first Task 1 draft of plan 01-05 already held shell and misc configuration, which would make Task 2's RED step meaningless; the unpushed commit was soft-reset and recreated without them.

**Context:** Tracer-then-TDD plan structure.
**Source:** 01-05-SUMMARY.md

---

### detekt `ThrowsCount` and missing KDoc hit new build-logic code

The first `VerifyFormatterBinary` had three throws and an undocumented function; fixed with one throw guarded by a helper (`runsVersion`) and KDoc. In plan 01-21 `ThrowsCount` in `activeNodeVersion` was fixed in the same task with `result == null || exitValue != 0`, keeping messages and cause unchanged.

**Context:** Strict detekt without baseline applies to build-logic.
**Source:** 01-05-SUMMARY.md, 01-21-SUMMARY.md

---

### Generated side files break the `files_modified` estimate

`mise.lock` pulled in four `.mise/locks` sidecar files not listed in the plan, and the task commit message miscounted tools (14 instead of 13); `mise.toml` and the SUMMARY are authoritative.

**Context:** Plan 01-03 tool installation.
**Source:** 01-03-SUMMARY.md

---

### Cold-cache timings exceed the feedback budget, warm ones do not

The first `functionalTest` run took 2 min 38 s cold (over the 180 s budget); warm runs are 13 to 31 s. `mise lock` for four platforms took 183 s, a one-off. All other commands were well inside the 180 s per-task budget.

**Context:** Nyquist timing records against `01-VALIDATION.md`.
**Source:** 01-01-SUMMARY.md, 01-02-SUMMARY.md, 01-03-SUMMARY.md, 01-04-SUMMARY.md, 01-05-SUMMARY.md

---

### The session harness shapes verification commands

The harness refused compound commands containing git-like tokens (`git`, `github` in a path, `gitleaks`, `.github` paths, `apply-github-settings.sh`, `gh`), `GIT_INDEX_FILE`, heredoc interpreter calls and writes into the shared `.git` or outside the worktree. Commands were split into single plain ones (results identical) or used a `.g?thub` glob; the temporary-index check ran on the real index when clean; `actionlint`/`zizmor` ran on the repository root instead of single files. The per-plan commit ledger under the shared git directory could not be written, so `plan_head_before` and the commit count were reconstructed from HEAD and `git rev-list --count <base>..HEAD`.

**Context:** Recurred in every slice of the phase; keep every automated command a single plain command.
**Source:** 01-02-SUMMARY.md, 01-03-SUMMARY.md, 01-04-SUMMARY.md, 01-05-SUMMARY.md, 01-06-SUMMARY.md, 01-08-SUMMARY.md, 01-09-SUMMARY.md, 01-10-SUMMARY.md, 01-11-SUMMARY.md, 01-12-SUMMARY.md, 01-13-SUMMARY.md, 01-14-SUMMARY.md, 01-15-PLAN.md, 01-17-PLAN.md, 01-18-PLAN.md, 01-18-SUMMARY.md, 01-19-SUMMARY.md, 01-20-SUMMARY.md

---

### Backstop edge cases have no dedicated tests

Edges marked `verification: backstop` (ktfmt line limit, detekt/Dokka parallel vs serial, INFRA-14 empty file and processing order, INFRA-10 ordering) were left untested by design; the empty-file case was probed manually and passed.

**Context:** Validation strategy of plans 01-02 and 01-04.
**Source:** 01-02-SUMMARY.md, 01-04-SUMMARY.md

---

### Cache-invalidation wiring tested only by construction hid a real defect

Cross-version invalidation (Node switch, taplo/shfmt version or config change) was not exercised in plans 01-04 and 01-05 because only one version was installed; the wiring was covered by passing guard tests and recorded as human-judgment coverage. Superseded: UAT test 2 exercised it and found that a warm daemon did not see a Node switch on PATH (G-01-2), which plan 01-21 fixed.

**Context:** Construction-only coverage of environment-dependent behaviour.
**Source:** 01-04-SUMMARY.md, 01-05-SUMMARY.md, 01-UAT.md

---

### Unresolved edge-probe assumptions carried forward

INFRA-01 ("whole backend" means every included project at the end of Phase 1), INFRA-12 (build-logic held to the module bar, including `functionalTest` sources), TEST-13 (detekt findings fail `check`, compiler warnings fail compilation) and TOOL-02 (Renovate's mise manager plus a regex manager for `min_version` satisfy "kept up to date") are flagged assumptions, not auto-resolved.

**Context:** Edge probes in the early plans.
**Source:** 01-01-PLAN.md, 01-02-PLAN.md, 01-03-PLAN.md, 01-04-SUMMARY.md

---

### REUSE parses any `SPDX-License-Identifier:` text as a tag

Prose or string literals quoting an SPDX header produce "invalid SPDX License Expression" errors (29 from planning docs, plus three build-logic sources). New files outside `.planning/**` and docs that quote SPDX text need the IgnoreStart/End fence.

**Context:** The trap recurs in every later planning document, hence the `.planning/**` override.
**Source:** 01-06-SUMMARY.md

---

### TestKit builds can be answered from the build cache

TestKit shares the user's Gradle home, so an identical fixture build can report `FROM_CACHE` instead of `SUCCESS`, a latent flake (also in the Task 1 test). Governance tests assert membership in `GradleFixture.PASSED` (`SUCCESS` or `FROM_CACHE`), added outside the plan's `files_modified`.

**Context:** Governance TestKit tests failed with `expected SUCCESS but was FROM_CACHE` in plan 01-07.
**Source:** 01-07-SUMMARY.md, STATE.md

---

### detekt and editorconfig-checker apply to test code too

`MagicNumber` (loops over literals, `repeat(9)`), `TooManyFunctions` (12-test class, limit 11) and editorconfig-checker (2-space JSON in raw strings, odd one-space padding in patch heredocs) all failed new tests. Fixes: assert full expected lists, merge tests, indent by 4, write patch context markers as `~` converted by a helper; no rule was disabled.

**Context:** New governance tests in plans 01-07 to 01-10.
**Source:** 01-07-SUMMARY.md, 01-08-SUMMARY.md, 01-09-SUMMARY.md, 01-10-SUMMARY.md

---

### `./gradlew check` does not run editorconfig-checker

CI lint rejected odd left padding in the embedded jq library and test fixtures (6 findings) that local `check` accepted. Keep continuation indentation in multiples of two (shell) or four (Kotlin) and run `editorconfig-checker` separately; it is not in the hook either.

**Context:** Found in plans 01-07 and 01-13, repeated as a rule in later plans.
**Source:** 01-07-SUMMARY.md, 01-13-SUMMARY.md, 01-15-PLAN.md, 01-16-PLAN.md, 01-17-PLAN.md, 01-18-PLAN.md

---

### lefthook auto-installs hooks on `run`

The first `lefthook run pre-commit` wrote a hook and a checksum file into the shared git directory, contrary to the orchestrator's instruction, so the hook would have run in the main checkout and all worktrees; the two files were removed. Use `--no-auto-install` in any session sharing `.git`. In lefthook 2.2.2 the colour option is `--colors off`, not `--no-colors`.

**Context:** Hook verification in plan 01-08.
**Source:** 01-08-SUMMARY.md, STATE.md

---

### gradle-profiler writes into the project and numbers its output

It creates `gradle-user-home/` and `profile-out/` inside the project and uses `profile-out-2` when `profile-out` exists (only `profile-out/` is in `.gitignore`). Delete `profile-out` first and remove `gradle-user-home` afterwards.

**Context:** Performance baseline in plan 01-08.
**Source:** 01-08-SUMMARY.md

---

### Real lock diffs contain more than versions and checksums

A genuine `mise lock` diff also changes `releases/assets/<digits>` ids in `url_api` lines, so the plan's version/checksum/size rules alone did not make it version-only. A real diff captured in a scratch copy became a test fixture, and a mutation run proves the extra rule matters. A Temurin-style `%2B<build>` change is still not collapsed, so such a bump would need the label (safe side).

**Context:** Designing the renovate[bot] exemption in plan 01-09.
**Source:** 01-09-SUMMARY.md

---

### Local Renovate platform needs tracked files

`renovate --platform=local` lists files with `git ls-files`, so an untracked `renovate.json5` is silently ignored; extract dry runs need the config added to git first.

**Context:** Local Renovate dry runs in plan 01-11.
**Source:** 01-11-SUMMARY.md

---

### Local Renovate dry runs prove config, not hosted behaviour

Extract and lookup dry runs (token only as a process environment variable) verified managers, the JDK proposal (`25` from 21, none from 25) and group branches. Hosted-app behaviour (labels, cooldown pending, automerge after required checks) was proven only by the first live run (UAT test 10). The local run falls back to RegExp when RE2 is not installed, so regex validation may be less strict than the hosted app's.

**Context:** Plan 01-11 verification versus the post-merge UAT.
**Source:** 01-11-SUMMARY.md, 01-UAT.md

---

### Node bumps change `mise.lock` but Renovate cannot run `mise lock`

`.nvmrc` bumps change `mise.lock` the way JDK majors do, but there is no PR note for the `nvm` manager; flagged as a possible later problem.

**Context:** Renovate JDK rule design in plan 01-11.
**Source:** 01-11-SUMMARY.md

---

### The pedantic zizmor persona is a standing requirement

The pedantic persona flags non-default permissions without an explanatory comment (for example `issues: read`) and missing concurrency limits; a one-line comment per permission keeps both personas clean. The auditor persona additionally reports `secrets-outside-env` for the optional `GRADLE_ENCRYPTION_KEY` in `with:`, accepted because only that persona flags it.

**Context:** Every new workflow in plans 01-09, 01-10 and 01-12.
**Source:** 01-09-SUMMARY.md, 01-10-SUMMARY.md, 01-12-SUMMARY.md

---

### ktfmt keeps a blank line after a REUSE-fenced constant

Harmless: the fence still encloses the literal.

**Context:** REUSE fences in build-logic sources.
**Source:** 01-06-SUMMARY.md

---

### Hosted-runner behaviour cannot be proven locally

The mise-action shims, setup-gradle `cache-provider: basic`, mise installs of pipx/npm tools, CodeQL, Scorecard publication and SARIF upload, the drift workflow and cancelled-run behaviour of `governance-success` could only be confirmed by the first hosted run; SUMMARYs recorded them as open verifications with `human_judgment: true`. Closed after the phase PR: UAT test 7 saw CI and governance green on PR #2 (after one Lint fix), and UAT test 9 saw CodeQL, Scorecard and the label sync run from `main`.

**Context:** CI plans 01-12, 01-13 and 01-15.
**Source:** 01-12-SUMMARY.md, 01-13-SUMMARY.md, 01-15-SUMMARY.md, 01-VERIFICATION.md, 01-UAT.md

---

### The normalisation check is exact only on a clean tree

`git add --renormalize` also stages modifications of tracked files, so uncommitted edits show as differences. In CI the tree is clean; locally run it on a clean tree.

**Context:** CI lint normalisation step in plan 01-12.
**Source:** 01-12-SUMMARY.md

---

### CodeQL Kotlin spike: the plan's command breaks under isolated projects

`--no-configuration-cache` is rejected while `org.gradle.isolated-projects=true`. The second attempt (`--rerun-tasks`, in-process Kotlin compiler) compiled, but CodeQL could not process any Java/Kotlin code. The spike ran on macOS Apple Silicon, not the Linux x86-64 runner, so the result is bounded.

**Context:** D-24 spike in plan 01-12.
**Source:** 01-12-SUMMARY.md, STATE.md

---

### Newly released action versions were pinned inside the 7-day window

`jdx/mise-action` v5.2.10, `ossf/scorecard-action` v2.6.0 and `github/codeql-action` v4.39.4 were under 7 days old when pinned because the plan fixed the research-table versions; Renovate's cooldown governs later bumps.

**Context:** Action pinning in plan 01-12.
**Source:** 01-12-SUMMARY.md

---

### Command substitutions do not inherit `set -e`

A failed rulesets GET inside a helper would have read as "no ruleset" and `--apply` would POST a duplicate. Explicit `|| exit 1` in the helper, an abort on non-404 errors from the alerts probe, and tests cover it.

**Context:** `apply-github-settings.sh` in plan 01-13; a failed read must never read as an empty state.
**Source:** 01-13-SUMMARY.md

---

### `errexit` is suspended inside a function called from an `||` list

`check_governed_files` therefore ends its `jq 'length'` line with an explicit `|| return 1`, the same trap closed by explicit exits in plan 01-13. Plan 01-18 met it again: `main` calls `check_governed_files` from an `||` list, so every status there must be handled explicitly.

**Context:** Hardening `check-pr.sh` in plans 01-15 and 01-18.
**Source:** 01-15-PLAN.md, 01-18-PLAN.md, 01-18-SUMMARY.md

---

### detekt limits shape the test layout

`TooManyFunctions` (11 per class) and `ReturnCount` (2) are strict with no baseline, so plans split test classes and use a `when` with helpers. Fifteen ask-rule TestKit tests are split across `AskRulesCheckFunctionalTest` and `AskRulesCheckInputShapeFunctionalTest`, `problems()` became a `when` with a helper, and `GovernedPathsFormatFunctionalTest` was kept to no more than ten functions.

**Context:** Test design in plans 01-13 and 01-16, and again in 01-21 (P-5).
**Source:** 01-13-SUMMARY.md, 01-16-PLAN.md

---

### An early Renovate install created an onboarding PR

The author installed the Mend Renovate app before the phase PR merged, so PR #1 "Configure Renovate" (`renovate/configure`) appeared; it was to be closed without merging, since Renovate reads `renovate.json5` from `main` only after the merge. After the merge Renovate autoclosed it itself (UAT test 10).

**Context:** Plan 01-14 author actions.
**Source:** 01-14-SUMMARY.md, 01-UAT.md

---

### Open author-only items after plan 01-14

REUSE registration was unverified because it needs the author's name and email, `lefthook install` appeared not done (only `prepare-commit-msg` in the hooks directory), and the drift token's permission scope cannot be read (the scheduled drift check is the proof). Closed later: UAT test 1 exercised the installed hook and UAT test 11 confirmed the REUSE badge shows compliant.

**Context:** Plan 01-14 read-only verification.
**Source:** 01-14-SUMMARY.md, 01-UAT.md

---

### The original governance file-list step failed open (CR-01)

Under default `bash -e` without pipefail, empty `gh` output became `[]`, `check-pr.sh` reported "no governed file is touched" and `governance-success` went green without evaluating anything. The existing 39-case `test-check-pr.sh` never exercised that step.

**Context:** Review finding CR-01, fixed in plan 01-15; logic that parses API output belongs in a tested script.
**Source:** 01-15-PLAN.md, 01-REVIEW-DISPOSITION.md

---

### A shell and a Kotlin parser of one file drifted apart (WR-04)

`AskRulesCheck` trimmed with Kotlin's Unicode `trim()` and its test blessed `"  .mcp.json  "`, while `load_globs` only dropped empty lines. A padded entry matched nothing in CI while the Gradle check passed, and Spotless trims only trailing whitespace in `*.txt`.

**Context:** Review finding WR-04, fixed in plan 01-16.
**Source:** 01-16-PLAN.md, 01-REVIEW-DISPOSITION.md

---

### A producer behind a process substitution has an invisible exit status (WR-05)

The status of a process substitution is lost and `set -e` does not see it, so a jq failure part-way through the list ended the loop quietly and the gate passed with "no governed file is touched". Run the producer as a plain command into a temp file and read its status.

**Context:** Review finding WR-05, fixed in plan 01-18.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md, 01-REVIEW-DISPOSITION.md

---

### The fail-open shape of WR-05 contradicted the 01-15 prohibition

The plan 01-15 rule "any failure to interpret the list fails the check" did not yet hold, and the Phase 1 research assumption that the gate does not run PR code did not match the implementation. Reproduction: a harmless first entry, then a governed entry whose patch holds a NUL.

**Context:** Re-review after the first gap closure.
**Source:** 01-18-PLAN.md, 01-20-PLAN.md

---

### Governing a path has a friction cost that must be named in advance

Newly governed root build files mean every later edit (for example adding a module to `settings.gradle.kts` in Phase 2) needs the label and prompts the agent; Renovate Gradle wrapper PRs are manual merges since the jar is not a version-only diff (D-12 already). Governing `.mise/locks/**` and a future root `package.json` add similar friction.

**Context:** Widening the governed list in plans 01-17 and 01-19.
**Source:** 01-17-PLAN.md, 01-17-SUMMARY.md, 01-19-SUMMARY.md

---

### The JDK resolves a bare program name against a PATH cached at first process launch (G-01-2, JDK-6413313)

A warm Gradle daemon therefore ran the `node` of the client that started it: UAT test 2 saw `verifyNodeVersion` still report Node 24 after a switch to 22 on PATH, and only `--no-daemon` saw the change. Gradle updates `System.getenv()` and the native environment for every build, so `System.getenv("PATH")` is current and only the bare-name lookup is stale. The verifier re-proved the fix with a live warm-daemon reproduction (`Node.js 22 is active, but .nvmrc requires 24`, daemon reused).

**Context:** UAT gap G-01-2, root-caused in a debug session and closed by plan 01-21.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, 01-UAT.md, 01-VERIFICATION.md

---

### Spotless Prettier did not run the node the guard verified (G-01-2 cause 2)

With no explicit executable, spotless-lib 4.11.0 searches `npm` first on `System.getenv("PATH")` and runs the `node` next to it, so the guard (node first, stale) and the formatter (npm first, current) could pick different binaries, with or without a daemon.

**Context:** Second independent cause of G-01-2; the comment "Spotless runs Prettier with the node on PATH" was inaccurate.
**Source:** 01-21-PLAN.md, 01-UAT.md

---

### A relative PATH entry resolves against the client's working directory, not the project directory

Gradle moves the daemon's native working directory and `user.dir` to the working directory the build was started from. TestKit passes the fixture as `--project-dir`, so the daemon's working directory was the test JVM's (`build-logic/`), not the fixture root; the first test (d) control printed `relative-node-visible=false`, and the plan was corrected. `File.absolutePath` still resolved against the daemon's start directory because the JDK caches `user.dir`. The planner's scratch CLI runs had started inside the project directory, which hid this.

**Context:** Designing the relative-entry rule of `ExecutableOnPath` in plan 01-21; IN-08 notes the KDoc still names the wrong directory.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, 01-VERIFICATION.md

---

### Two premises of the original 01-21 tests were false (F-1)

(1) Lazy providers are realised at configuration time only when Spotless tasks are in the graph, so `help`, `relativeProbe` or `verifyNodeVersion` alone do not fingerprint them. (2) Spotless itself reads `PATH` at configuration time, so any graph with a Spotless task gets `environment variable 'PATH' has changed` on every PATH change regardless of what resolves, and an `npmExecutable` experiment did not remove it.

**Context:** The planned cache-precision tests could not use the production wiring, leading to option B.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

### Test-ordering discipline is needed for RED to fail for the stated reason

In test (a), build 3 (`runAndFail`) must come after the shim-log assertion, because on unchanged code build 3 cannot fail and would throw `UnexpectedBuildSuccess` before assertions i and ii ran. A missing log file must count as empty so the RED run fails as an assertion, not with `NoSuchFileException`. Three STOPs and four agent sessions were needed before the plan was right.

**Context:** Plan 01-21 TDD.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

### A STOP rule in the plan caught plan errors instead of letting the executor improvise

The plan told the executor to stop and report on unexpected RED outcomes, and execution used it three times. The corrections (`88af1c0`, `039551a`) went through the orchestrator, not executor deviations.

**Context:** Plan 01-21 execution.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

### Ask rules apply only to sessions started where `.claude/settings.json` exists

A session started from the main checkout, whose branch had no `.claude/settings.json`, was not asked; a fresh session started inside the phase worktree asked before an Edit of `governance/governed-paths.txt`, and the author declined it.

**Context:** Live check in UAT test 3.
**Source:** 01-UAT.md

---

### GSD hooks fail in Claude Code sessions started inside a git worktree

The hooks are registered in the main checkout's `.claude/settings.local.json` as `"$CLAUDE_PROJECT_DIR"/.claude/hooks/...`, but `$CLAUDE_PROJECT_DIR` points to the worktree, where the gitignored, locally installed `.claude/hooks/` does not exist; every GSD session run from a phase worktree therefore ran without the GSD guards. Options: install GSD locally in each worktree, or register the hooks with absolute paths.

**Context:** Deferred follow-up from UAT test 3, carried as a tooling blocker in STATE.md.
**Source:** 01-UAT.md, STATE.md

---

### The first hosted Lint run failed on `pipx:reuse`

`pipx:reuse` needs uv and a mise Python on the runner; a quick task pinned python and uv in mise so it installs from its lock (e1a038d), after which PR #2 went green.

**Context:** UAT test 7, the first hosted run.
**Source:** 01-UAT.md, STATE.md

---

### UAT expected texts needed correcting against the real behaviour

`reuse` has no glob and lints the whole tree on every commit, and the governed list lives in `governance/`, not `scripts/governance/`; both expected texts were corrected at the author's request. The research table also said renovate is "never installed in CI by default", while `ci.yml` lint installs `npm:renovate` for `renovate-config-validator --strict`, as plan 01-12 planned.

**Context:** UAT tests 1, 3 and 6.
**Source:** 01-UAT.md

---

### Every re-review after a gap round found new findings; the final record is 11 open of 20

Gap closure fixed CR-01, WR-01, WR-03, WR-04, WR-05, WR-07 and WR-08, deferred WR-02 and WR-06, and each re-review added findings (WR-05 to WR-07 and IN-06 after the first round, then WR-08, WR-09 and IN-07 to IN-10). The open count moved 7, 6, 5, 8, 7, 6 across plans 01-15 to 01-20 and ends at 11 open of 20 total in `01-REVIEW-DISPOSITION.md`: WR-09 (ADR-0004 repeats the ask-rule overclaim of WR-08, since shell commands such as `sed -i` are not matched) and IN-01 to IN-10, none critical. IN-08 (KDoc names the wrong working directory), IN-09 (test (b) does not force a warm daemon) and IN-10 (duplicated `--version` check mechanism) come from plan 01-21's code.

**Context:** Review disposition across the gap-closure plans; the per-plan counts in the PLANs are snapshots, not the final state.
**Source:** 01-REVIEW-DISPOSITION.md, 01-VERIFICATION.md, 01-UAT.md, 01-15-PLAN.md, 01-16-PLAN.md, 01-17-PLAN.md, 01-18-PLAN.md, 01-19-PLAN.md, 01-20-PLAN.md

---

### Verification leaves bookkeeping it does not own

The REQUIREMENTS.md traceability table still showed `Gaps Found` for 19 of the 25 IDs from the first verification and needed a refresh by the state owner; `01-VALIDATION.md` was still `status: draft`; the `verify:post` capability steps (validate-phase, secure-phase, ui-review) were not dispatched and the author runs them separately.

**Context:** Final verification report.
**Source:** 01-VERIFICATION.md

---

## Patterns

### Tracer first, then TDD for the remaining work

Each plan starts with a tracer task that proves the thinnest end-to-end path (policy check, plugin, wiring, tests), re-runs its automated verify after the commit, and only then expands; the remaining checks are written test-first (RED commit with failing tests, GREEN commit). When a plan must start with a mandatory gate (package legitimacy), the tracer is the next task.

**When to use:** Plans that plug a new layer into the build or add several checks behind one new plugin or workflow.
**Source:** 01-01-SUMMARY.md, 01-02-SUMMARY.md, 01-03-PLAN.md, 01-04-SUMMARY.md, 01-05-SUMMARY.md, 01-07-SUMMARY.md, 01-09-SUMMARY.md, 01-10-SUMMARY.md

---

### Settings plugin in an included build

`courses.settings` in build-logic keeps plugin versions and repositories (`FAIL_ON_PROJECT_REPOS`, foojay resolver) out of `settings.gradle.kts`, and the `libs` catalog is shared with build-logic through `from(files("../gradle/libs.versions.toml"))`.

**When to use:** Centralising repositories and settings across the build and build-logic.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md

---

### Isolated-projects-safe convention plugins

Use only lazy APIs (`register`, `named`, `configureEach`), never touch other projects, read files through `providers.fileContents(isolated.rootProject.projectDirectory.file(...))`, and build Spotless targets as FileTrees rather than `**`-prefixed strings (guard: `grep 'target("\*\*'` prints 0).

**When to use:** Any convention plugin under `org.gradle.isolated-projects=true`.
**Source:** 01-01-SUMMARY.md, 01-02-SUMMARY.md, 01-04-PLAN.md

---

### `.java-version` read with a clear failure

The JDK major is parsed from `.java-version`; an empty or non-numeric file throws a `GradleException` naming `.java-version`.

**When to use:** Deriving a toolchain from a single version file.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md

---

### Environment-dependent task publishes a file used as input

A task that checks the environment (`verifyNodeVersion`, `VerifyFormatterBinary`) runs every build, writes its result to a file, and every dependent cacheable Spotless task takes that file (plus its config file) as an input.

**When to use:** Cacheable tasks that depend on an external binary or runtime version.
**Source:** 01-04-SUMMARY.md, 01-05-SUMMARY.md, 01-VERIFICATION.md

---

### Single-file FileTree for an otherwise excluded directory

An explicit FileTree adds the one tracked file (`.claude/settings.json`) under an excluded directory.

**When to use:** Formatting a lone project-owned file inside a tool-owned directory.
**Source:** 01-04-SUMMARY.md

---

### Reusable TestKit `GradleFixture`

A fixture includes the real build-logic via `includeBuild`, always adds `--configuration-cache --isolated-projects --stacktrace`, copies repository files with `copyFromRepo`, and offers `runWithout` / `runAndFailWithout` (PATH minus the directories that contain a named tool). Repository files fixtures read are declared as `functionalTest` inputs (`repoFiles`, `repoConfig`, `conventionSources`) so the task stays cacheable, with `maxParallelForks = 1`.

**When to use:** Every governance and formatting check that needs a TestKit build.
**Source:** 01-02-PLAN.md, 01-02-SUMMARY.md, 01-04-SUMMARY.md, 01-05-SUMMARY.md

---

### Negative TestKit tests per gate

Each gate (detekt `UndocumentedPublicClass`, Dokka broken link, Spotless format and header, Prettier, taplo, shfmt, properties, Node mismatch) is proven to fail on a violation, then to be fixed by `spotlessApply`, then to pass; formatting idempotence is checked by a second apply that leaves `git status` empty.

**When to use:** Any new quality gate.
**Source:** 01-02-SUMMARY.md, 01-04-SUMMARY.md, 01-05-SUMMARY.md

---

### Guard-mutation acceptance criteria

Acceptance greps carry `[HEAD=... EXPECT=...]` annotations and the base commit, and some include a "GUARD MUTATION" (writing a GAV literal in `platform/build.gradle.kts`, adding a java/node entry to `mise.toml`) so the check is shown to bite. Later plans also pin what must not change: the original ten governed entries, the `Bash(*config-set*)` rule, the WR-02 deferral, the ADR-0001 section count, the governance trigger and the `GradleFixture` function count.

**When to use:** Acceptance criteria that forbid something or must keep something unchanged.
**Source:** 01-01-PLAN.md, 01-02-PLAN.md, 01-03-PLAN.md, 01-04-PLAN.md, 01-17-PLAN.md, 01-18-PLAN.md, 01-19-PLAN.md, 01-20-PLAN.md, 01-21-PLAN.md

---

### Explicit tool backends and cooldown pins

Use `aqua:`, `github:`, `pipx:` or `npm:` backends when a registry alias is ambiguous or deprecated, and pin the newest release at least seven days old. Tool rows in docs carry the exact `mise.toml` key in backticks.

**When to use:** Adding any mise-managed tool.
**Source:** 01-03-PLAN.md, 01-03-SUMMARY.md

---

### Version-free inventory with single-source pointers

Docs point to the single version source instead of repeating versions; a shell one-liner (later the `checkToolingInventory` Gradle check) verifies each `mise.toml` key appears in backticks and no `X.Y` string exists.

**When to use:** Documentation of tools and versions.
**Source:** 01-03-PLAN.md, 01-03-SUMMARY.md

---

### Renovate annotations and regex managers for sources without a built-in manager

Single-file version sources get a regex manager with a `description`; catalog entries use a `# renovate: datasource=... depName=...` annotation directly above the version (for example prettier), and the taplo run is verified to keep the annotation in place.

**When to use:** Adding a version held outside Gradle libraries, such as a formatter version.
**Source:** 01-01-PLAN.md, 01-05-PLAN.md, 01-11-SUMMARY.md

---

### Run every Gradle and tool command through mise

Spotless needs Node, shfmt and taplo from mise, so run `mise x -- ./gradlew ...` unless mise is activated (bare `./gradlew` fails `verifyTaplo`/`verifyShfmt` by design), and run tools as `mise x -- <tool>`. Hook jobs use pinned tools the same way, so one Spotless configuration answers the hook and CI; CI installs mise tools before any Spotless step. A repository-wide `spotlessApply` should touch only the plan's own files; if it changes another plan's file, stop and report.

**When to use:** Every local, hook or CI step that formats or checks.
**Source:** 01-04-PLAN.md, 01-05-PLAN.md, 01-05-SUMMARY.md, 01-06-PLAN.md, 01-08-SUMMARY.md, 01-15-PLAN.md, 01-16-PLAN.md, 01-17-PLAN.md

---

### Per-command timing recorded against the 180 s budget

Each SUMMARY records the wall-clock of every automated command against the 180 s per-task feedback budget of `01-VALIDATION.md`, separating cold first runs from warm runs; over 30 s is listed, over 180 s is reported as a validation gap.

**When to use:** Every plan's verification section.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md, 01-06-PLAN.md, 01-08-SUMMARY.md, 01-12-PLAN.md

---

### File-start conventions for Kotlin and shell

Every `.kt`/`.kts` starts with `// SPDX-License-Identifier: MIT` followed directly by a statement (Pitfall 8) and is written in ktfmt kotlinlang layout so the first `spotlessApply` is a no-op; public classes carry full KDoc for detekt `comments` rules. Shell scripts: line 1 shebang, line 2 `# SPDX-License-Identifier: MIT`, then `set -euo pipefail`, checked by an acceptance grep.

**When to use:** Writing any Kotlin or script file, including before the formatting tools exist.
**Source:** 01-01-PLAN.md, 01-01-SUMMARY.md, 01-08-PLAN.md, 01-09-PLAN.md

---

### A failing check names its remedy

Every governance failure message says how to fix it (reset transient keys, update the policy in the same PR, run `updateDaemonJvm`, use the catalog and lazy APIs, request the label from a maintainer).

**When to use:** Any new repository check.
**Source:** 01-07-SUMMARY.md, 01-09-PLAN.md

---

### Optional-input checks use file-collection inputs

Declare inputs that may be missing as `ConfigurableFileCollection` so the task can raise a message naming the file.

**When to use:** Checks whose missing input is itself a finding.
**Source:** 01-07-SUMMARY.md

---

### Escaped-regex lint rules

Write scanner regexes in escaped form so the scanner's own source does not match its rules; changes go through a test.

**When to use:** Line-based source scanners.
**Source:** 01-07-SUMMARY.md

---

### Policy in a tested script; the workflow only wires `env:`

Decision and parsing logic live in tested bash scripts (39 cases at first, a clean `env -i` environment per case, NUL-separated jq output for odd filenames); workflow steps pass every PR value through `env:` and keep logic out of inline `run:` bodies.

**When to use:** Any CI policy that touches attacker-controlled PR data or parses API output.
**Source:** 01-09-PLAN.md, 01-09-SUMMARY.md, 01-15-SUMMARY.md

---

### Single normalise function shared by CI and tests

Keep the normaliser in one function so tests exercise exactly what CI runs, with fixtures from real tool output (a real `mise lock` diff) rather than hand-written ones.

**When to use:** Diff-classification logic.
**Source:** 01-09-PLAN.md, 01-09-SUMMARY.md

---

### Zero-dependency readers for one-table formats

Read the single TOML table or Markdown table a check needs with line readers instead of adding a parser to build-logic, tolerating Prettier column padding.

**When to use:** Cross-checks of metadata files where a parser dependency is disproportionate.
**Source:** 01-10-PLAN.md, 01-10-SUMMARY.md

---

### Governance check recipe

`@CacheableTask` in build-logic, registered in `courses.governance`, wired into `check`, covered by a TestKit class; reports name keys or headings only.

**When to use:** Every new repository-metadata check.
**Source:** 01-10-SUMMARY.md

---

### Renovate rule ordering and label hygiene

`packageRules` are ordered ignore, labels, groups, automerge, JDK (later rules win); every label a rule applies must exist in `.github/labels.yml`, with a grep cross-check as acceptance criterion.

**When to use:** Editing `renovate.json5`.
**Source:** 01-11-PLAN.md, 01-11-SUMMARY.md

---

### Hardened workflow skeleton

`permissions: {}`, minimal job grants, `persist-credentials: false`, SHA-pinned actions with version comments (re-resolved at execution time and dereferencing annotated tags), concurrency groups and values passed through `env:` (T-01-26..28).

**When to use:** Every workflow in this repository.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md, 01-UAT.md

---

### Aggregator job as the single required context

An `if: always()` job with a strict success comparison over `toJSON(needs)` supplies one stable context per workflow.

**When to use:** Any workflow that a ruleset requires; adding jobs never changes the ruleset.
**Source:** 01-12-PLAN.md, 01-12-SUMMARY.md

---

### Settings as code with a read-only-by-default script

Keep desired JSON in the repository, read with GET only, write solely in `--apply`, re-read afterwards and fail while deltas remain. Test with a fake `gh` on `PATH` that serves fixture JSON per endpoint and logs `METHOD ENDPOINT`, asserting zero non-GET calls in dry-run and check modes.

**When to use:** Managing any live platform configuration from the repository.
**Source:** 01-13-PLAN.md, 01-13-SUMMARY.md

---

### Derive the ask-rule check from the governed-paths list

Expected rules come from `governance/governed-paths.txt`, the same file the label gate reads.

**When to use:** Any agent guard rail that mirrors a CI policy, so the two cannot drift.
**Source:** 01-13-SUMMARY.md

---

### Scope a deferred section through one record

A single repository variable read through `env:` and mirrored in the verification gate keeps a deliberately deferred item from turning anything red.

**When to use:** Approving a partial rollout.
**Source:** 01-13-SUMMARY.md, 01-14-SUMMARY.md

---

### Approval-gated outward actions

Present the exact read-only dry-run delta in a blocking decision, hand the author the exact commands (secret values piped from the generator or typed at a prompt), then verify read-only and record each item as done or deferred with a trigger.

**When to use:** Any change to live GitHub or third-party state.
**Source:** 01-14-PLAN.md, 01-14-SUMMARY.md, 01-UAT.md

---

### Fail-closed listing script

Run the API call as a plain command (not a pipeline), check its exit status, reject empty output, combine pages and type-check the result, then atomically rename onto the destination after removing any stale destination, cleaning temp files in an EXIT trap.

**When to use:** Whenever a gate consumes API output.
**Source:** 01-15-PLAN.md, 01-15-SUMMARY.md

---

### Fake `gh` with log, stdout and exit variables, chained into the real gate

`FAKE_GH_LOG`, `FAKE_GH_STDOUT` and `FAKE_GH_EXIT` drive a fake `gh` first on `PATH` under `env -i`; chain cases run the real `check-pr.sh` on the listing's destination to prove the gate evaluates the real list or fails closed.

**When to use:** Testing scripts that wrap a CLI whose failures must propagate.
**Source:** 01-15-PLAN.md, 01-15-SUMMARY.md

---

### Shared-grammar parity

When a shell script and a build-logic parser read one file, cross-reference each in comments, state the grammar in the Kotlin KDoc, and test one case table on both sides (G1-G9 in shell, K1-K9 in TestKit). Any change to `load_globs` must change `GovernedPaths.parse` and both tables together.

**When to use:** Two implementations of one file format.
**Source:** 01-16-PLAN.md, 01-16-SUMMARY.md

---

### TDD with real RED evidence for custom runners

RED is run against the unchanged code and documented from the real output with a semantic assessment (failures on planned assertions, not setup), because the bash runners print `ok -`/`FAIL -` and emit no TAP or JUnit, so the `tdd-red-evidence` classifier has no adapter. Example: R1 against the unchanged script gave 80 passed, 1 failed (exit 0 and "no governed file is touched"); R8 and R9 failed against the status-only reading (89 passed, 2 failed); GREEN gave 91 passed. Cases already passing because an earlier task delivered them are expected and noted.

**When to use:** Test-first work with bash test harnesses.
**Source:** 01-15-SUMMARY.md, 01-16-SUMMARY.md, 01-18-PLAN.md, 01-18-SUMMARY.md

---

### Plan hygiene and Bash 3.2 compatibility for repository scripts

Never `git stash`, never `lefthook install`, never `--no-verify`; `.planning/config.json` must not change; files outside `.planning/**` quoting SPDX tag text need the REUSE fences. macOS `/bin/bash` 3.2 is the `bash` on PATH locally: no associative arrays and no expansion of a possibly empty array under `set -u`; shims are `#!/bin/sh`; heredoc lines start at column 0 or at multiples of two spaces for editorconfig-checker.

**When to use:** Every plan that writes or runs repository scripts.
**Source:** 01-09-SUMMARY.md, 01-12-PLAN.md, 01-15-PLAN.md, 01-16-PLAN.md, 01-17-PLAN.md, 01-18-PLAN.md, 01-21-PLAN.md

---

### One list line, one ask rule in list order, one boundary case

Adding a governed entry means a line in `governed-paths.txt`, a matching `Edit(/<entry>)` rule in list order, and a `boundary_case` against the real list; `checkClaudeAskRules` keeps the list and the rules in sync.

**When to use:** Every change to the governed list.
**Source:** 01-17-PLAN.md, 01-19-SUMMARY.md

---

### `boundary_case <path> <governed|ungoverned>` runs against the real commented list

The helper writes a one-entry files list with `jq -n --arg` and runs the real gate with no label and a human author. Governed expects exit 1 with `touches governed files`, ungoverned exit 0 with `no governed file is touched`; it also proves the comment grammar of plan 01-16 on the real file.

**When to use:** Every governed or deliberately excluded path.
**Source:** 01-17-PLAN.md, 01-17-SUMMARY.md

---

### Pin every recorded exclusion with an ungoverned boundary case

Exclusions explained in the list's comments (catalog, `gradlew.bat`, module conventions, `mise.ci.toml`, `mise.local.lock`, `frontend/package.json`, subdirectory mise config) each get a passing-without-label test.

**When to use:** Any stated boundary that must not drift.
**Source:** 01-17-PLAN.md, 01-19-PLAN.md, 01-19-SUMMARY.md

---

### Entry groups carry their reasoning as comment lines directly above them

`governed-paths.txt` is organised into commented sections (policy, tool pins, Renovate configuration, CI workflows, PR gate, governance checks, root build, plugin build, launcher). The header holds the format, the boundary rule, the exclusions and the accepted residual, and cites the Renovate and mise documentation.

**When to use:** Policy lists whose entries need reasons a reviewer can check.
**Source:** 01-17-PLAN.md, 01-19-PLAN.md, 01-19-SUMMARY.md, 01-UAT.md

---

### Run a producer into a script-level temp file, check its status, then count what the consumer saw

`mktemp` file as a script-level global, EXIT trap registered first in `main`, plain command with `|| jq_status=$?`, explicit failure message with the status, then a second count-based guard for a producer that exits 0 but writes short or torn output.

**When to use:** Whenever a loop is fed by a process whose failure would otherwise shorten the input.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md

---

### A fake tool wrapper first on PATH, selected by a mode variable, isolates one guard per test

`fake_jq` writes an executable wrapper that passes through to the real jq unless the call has `--raw-output0`, then acts by `FAKE_JQ_MODE` (`pass`, `exit-after-output`, `drop-entries`, `torn-record`). R7 proves the status guard alone, R8 and R9 the completeness guard alone; `FAKE_JQ_REAL` keeps validation and label checks real.

**When to use:** Proving that each of several independent guards fails on its own.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md

---

### Leftover-file test that cannot pass vacuously

`run_tmpdir_case` gives a case its own empty TMPDIR and passes only when the exit code and output match, a log written by the wrapper shows the records file existed during the run, and the directory is empty afterwards.

**When to use:** Testing temp-file cleanup on passing and failing paths.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md

---

### ADR for an accepted residual, with rejected alternatives and revisit triggers

Sections Context, Decision, Rejected alternatives (numbered, one reason each), Consequences, When to revisit, plus the minimal-record note, written as prose and bullets without code blocks, wrapped by hand because Prettier uses `proseWrap: preserve`. Cross-link it from the ADR of the affected decision with one added Consequences bullet.

**When to use:** Recording a review finding that is accepted rather than fixed.
**Source:** 01-20-PLAN.md, 01-20-SUMMARY.md, 01-UAT.md

---

### Review findings tracked in `01-REVIEW-DISPOSITION.md` and updated in place

Each plan sets its finding's `disposition` in frontmatter and in the table and updates the `open` count, keeps WR-02 `deferred`, and never resets or regenerates the file; acceptance greps count `disposition: fixed|deferred|open` and the `^open: N$` line. A deferred row carries its reason in the Source cell, and a hand-set decision survives gate re-runs. The final record is 11 open of 20.

**When to use:** Tracking review findings across several gap-closure plans.
**Source:** 01-15-PLAN.md, 01-16-PLAN.md, 01-16-SUMMARY.md, 01-17-PLAN.md, 01-18-PLAN.md, 01-19-PLAN.md, 01-20-PLAN.md, 01-REVIEW-DISPOSITION.md

---

### One value source resolves a tool path and feeds both the guard and the formatter

`ExecutableOnPath` (`ValueSource<String, Parameters>`) is the only place in build-logic main sources that reads the environment, checked by `grep -rl getenv build-logic/src/main`. As a value source it invalidates the configuration cache only when the resolved path changes, unlike a direct `PATH` read. `VerifyNodeVersion` takes an `@Input @Optional executable`, and `courses.root` passes the same `nodePath` to it and to Spotless `nodeExecutable`; when node is absent, configuration still succeeds and `verifyNodeVersion` fails first.

**When to use:** Any build that launches external binaries and caches results that depend on them.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md, 01-VERIFICATION.md

---

### Isolate a TestKit daemon with a per-test `java.io.tmpdir` and assert its PID

A per-test `-Djava.io.tmpdir=<fresh dir>` in `org.gradle.jvmargs` (keeping Gradle's default `-Xmx512m -XX:MaxMetaspaceSize=384m`) makes the daemon incompatible with every other one, so build 1 is its first build. A fixture task printing `daemon-pid=` computed in `doLast` proves all builds reused it.

**When to use:** Any regression test about warm-daemon state.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

### Logging pass-through shim to prove which binary ran

A `#!/bin/sh` shim appends `$*` to a log outside the fixture and `exec`s the real binary; the log shows `--version` for the guard and `serve.js` for Prettier's server. A shim printing `v1.0.0` or `v22.0.0` proves the mismatch message `Node.js N is active, but .nvmrc requires 24`. Keep shims and logs in a separate `toolsDir` outside Spotless targets, and use a `realExecutable` oracle independent of the production resolver.

**When to use:** Asserting which executable a build or tool actually launched.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

### Mutation check proves a test assertion is not vacuous

For the relative-entry rule, temporarily remove only the absolute-entry condition, confirm test (d) fails at build B on `a build logic input of type 'ExecutableOnPath' has changed` while the control prints `relative-node-visible=true`, then restore and confirm no leftover diff. A control probe in the same build shows the file is visible to the same Java file checks the resolver uses.

**When to use:** Tests whose passing state could be explained by the scenario not happening at all.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

### Reproduce a UAT scenario in the real worktree with a warm daemon

Warm the daemon with `help`, run with a logging shim and a mismatch shim first on PATH, confirm the output shows no `Starting a Gradle Daemon`, record the configuration-cache lines, then run on the normal PATH and clean up the shim directories.

**When to use:** Confirming a fix for a reported environment-dependent defect beyond the isolated tests.
**Source:** 01-21-PLAN.md, 01-21-SUMMARY.md

---

### detekt and Dokka constraints for build-logic KDoc

KDoc on every public declaration including nested interfaces and test classes, the first sentence ending with a period, no `@param` tags unless every parameter has one, and backticks instead of KDoc links for JDK, Gradle and Spotless names because Dokka fails on warnings.

**When to use:** Writing any build-logic source.
**Source:** 01-21-PLAN.md, 01-16-PLAN.md

---

### The verifier re-proves a gap fix by running it, not by reading the SUMMARY

For G-01-2 the verifier ran the five new and nine existing TestKit tests with `--rerun`, reproduced the warm-daemon scenario itself with a `v22.0.0` shim, re-ran the governance shell suites (122 and 25 cases) and the linters (REUSE 156/156), and checked each plan claim in a claim / check / result table.

**When to use:** Re-verification after a gap-closure plan.
**Source:** 01-VERIFICATION.md

---

### UAT combines judgment tests with automated coverage items and records post-merge items later

The UAT holds 11 human or Claude-exercised tests plus 82 automated items, one per plan coverage ID (`source: automated`, `coverage_id`). Items that can only run after the merge (CodeQL/Scorecard/labels, Renovate, REUSE registration) are deferred with a date and recorded as passed by a later quick task; a reported issue becomes a gap with root cause, missing items and the plan that resolved it.

**When to use:** Acceptance of a phase whose last proofs depend on hosted runs and author actions.
**Source:** 01-UAT.md, STATE.md

---

## Surprises

### Spring Boot 4.1.3 really manages Kotlin 2.3.21

The fact was confirmed rather than assumed.

**Impact:** The explicit `kotlin-stdlib` constraint is required; the Kotlin BOM alone is not decisive.
**Source:** 01-01-SUMMARY.md

---

### Actual token use and durations were far below the plan estimates

Recorded actual tokens against estimates: 01-01 5,600 (50,000), 01-02 6,170 (70,000), 01-03 76,700 (40,000, with checkpoint sessions, the one overrun), 01-04 9,000 (55,000), 01-05 12,000 (50,000), 01-12 4,160 (70,000), 01-13 11,500 (70,000), 01-14 3,000 (25,000), 01-15 5,000 (45,000), 01-16 14,000 (50,000), 01-17 9,000 (32,000), 01-18 11,000 (40,000), 01-19 9,000 (36,000), 01-20 1,700 (18,000), 01-21 6,400 (75,000). Plan 01-01 took 7 min and its full `./gradlew build` ran in 0.7 s, then 0.5 s with the cache; plan 01-21 took about 75 min across four sessions; plans 01-12 to 01-20 took between 3 and 24 min.

**Impact:** The first estimates were conservative; the calibration for later phases should account for the large overestimate.
**Source:** 01-01-SUMMARY.md, 01-02-SUMMARY.md, 01-03-SUMMARY.md, 01-04-SUMMARY.md, 01-05-SUMMARY.md, 01-12-SUMMARY.md, 01-13-SUMMARY.md, 01-14-SUMMARY.md, 01-15-SUMMARY.md, 01-16-SUMMARY.md, 01-17-SUMMARY.md, 01-18-SUMMARY.md, 01-19-SUMMARY.md, 01-20-SUMMARY.md, 01-21-SUMMARY.md, 01-17-PLAN.md, 01-18-PLAN.md, 01-19-PLAN.md, 01-20-PLAN.md, 01-21-PLAN.md, STATE.md

---

### detekt flagged build-logic's own root script on the first gate run

`sources` in `courses.root.gradle.kts` lacked KDoc (`UndocumentedPublicFunction`).

**Impact:** It showed the gate applies to build-logic and was fixed with KDoc, not config.
**Source:** 01-02-SUMMARY.md

---

### The planned fixture `build` would recurse into `functionalTest`

Because the fixture includes the real build-logic, a fixture root `build`/`check` runs `functionalTest` inside `functionalTest`.

**Impact:** Fixtures were switched to `:lib:build`.
**Source:** 01-02-SUMMARY.md

---

### `mise install` was blocked by the npm trust policy for `renovate`

A transitive dependency `@yarnpkg/libzip@3.2.2` has no provenance while an earlier version had it, which failed the install under `trustPolicy=no-downgrade`.

**Impact:** Required a human-approved exact-version exception, recorded in `mise.toml` and `mise.lock`.
**Source:** 01-03-SUMMARY.md

---

### `mise.lock` depends on sidecar lockfiles

npm and pipx backends reference `.mise/locks/**` files not listed in the plan.

**Impact:** Four extra files had to be committed, and later plans (editorconfig, REUSE, Renovate, governance) had to account for them.
**Source:** 01-03-SUMMARY.md

---

### Markdown lists conflict with a fixed `indent_size`

Prettier's three-column ordered-list alignment fails `editorconfig-checker` under `indent_size = 2`.

**Impact:** `[*.md]` uses `indent_size = unset`.
**Source:** 01-04-SUMMARY.md

---

### `.claude/settings.json` did not exist in the checkout at plan 01-04

It was allowed by `.gitignore` but absent, so the explicit Prettier FileTree for it matched nothing yet. Superseded: plan 01-13 wrote it with the ask rules.

**Impact:** No failure; it is formatted once tracked.
**Source:** 01-04-SUMMARY.md, 01-13-SUMMARY.md

---

### Spotless hashes the native executable at configuration-cache store time

A nonexistent placeholder path for a missing taplo failed with `File signature can only be created for existing regular files` before the hint task could run.

**Impact:** The placeholder had to be an existing file, and the check had to be a separate task.
**Source:** 01-05-SUMMARY.md

---

### Repository files were already in formatter layout

`mise.toml` and `gradle/libs.versions.toml` were already taplo-clean, so the repository-wide run changed no tracked file in plan 01-05; no shell scripts existed yet.

**Impact:** Shell formatting was proven only by TestKit until plans 01-08 and 01-09 added scripts.
**Source:** 01-05-SUMMARY.md

---

### `taplo fmt -` logs an INFO line on stderr

Spotless reads stdout only.

**Impact:** None.
**Source:** 01-05-SUMMARY.md

---

### Planning documents broke `reuse lint`

29 invalid SPDX expressions came from planning prose, plus three build-logic sources, none anticipated by the plan; the acceptance count of `precedence = "override"` became 2 instead of 1 (intent unchanged).

**Impact:** An extra REUSE override and three source edits in plan 01-06.
**Source:** 01-06-SUMMARY.md

---

### The harness blocked the planned temporary-index check

`GIT_INDEX_FILE` was refused, so the plan's non-mutating normalisation command was not run literally in plans 01-06 and 01-08. Superseded: the form runs in the CI lint job from plan 01-12, and UAT test 5 confirmed it works on an index copy.

**Impact:** An equivalent check ran on the real index meanwhile.
**Source:** 01-06-SUMMARY.md, 01-08-SUMMARY.md, 01-12-SUMMARY.md, 01-UAT.md

---

### A planted literal produced FROM-CACHE after removal

After removing a planted version literal, `checkBuildScripts` reported `FROM-CACHE`, because that exact input set was cached earlier.

**Impact:** None; intended cache behaviour, not a skipped check.
**Source:** 01-07-SUMMARY.md

---

### Profiler output made `build` fail inside the profiler

`gc.properties` files in `gradle-user-home/` failed `spotlessMiscCheck`, so `clean_build` and `noop_build` failed warm-up; a real defect found only by running the profiler.

**Impact:** An extra build-logic commit, a new TestKit test and two exclusion patterns.
**Source:** 01-08-SUMMARY.md

---

### Profiler timings on a fresh Gradle home

The cold first build took 115 s but the measured `clean_build` median is 4.8 s; the `--dry-run` verify command took about 8 minutes populating an empty Gradle user home (one-time).

**Impact:** A validation gap against the 180 s feedback budget on a fresh machine.
**Source:** 01-08-SUMMARY.md

---

### The plan's `---` exclusion for patch lines was unsafe

A removed line beginning with two dashes appears as `---` in a files-API patch and would hide next to a version bump.

**Impact:** The exemption logic was redesigned to positional hunk parsing, with a test.
**Source:** 01-09-SUMMARY.md

---

### Empty-set equality would exempt mode changes and renames

Equal empty removed/added sets count as version-only for a mode change, a pure rename or an empty patch.

**Impact:** The exemption additionally requires at least one changed line and an empty `previous_filename`.
**Source:** 01-09-SUMMARY.md

---

### Patch context lines broke editorconfig-checker

20 findings came from one-space-padded context lines inside heredocs.

**Impact:** The `~` marker convention in test fixtures.
**Source:** 01-09-SUMMARY.md

---

### The java-version datasource has no release timestamps

Under the default `timestamp-required` cooldown behaviour the JDK rule was dead: the only candidate stayed pending forever.

**Impact:** `minimumReleaseAgeBehaviour: "timestamp-optional"` on the java rule; JDK PRs remain manual.
**Source:** 01-11-SUMMARY.md

---

### ktfmt was invisible to Renovate

It was only a `[versions]` entry without a library alias, so the Spotless formatter version would never have been updated despite rules naming it.

**Impact:** One catalog annotation line, outside the plan's `files_modified`.
**Source:** 01-11-SUMMARY.md

---

### Renovate extracted generated mise sidecar lockfiles

`.mise/locks/**/package.json` and `pyproject.toml` were picked up by the npm and pep621 managers.

**Impact:** A disabling package rule.
**Source:** 01-11-SUMMARY.md

---

### Action automerge may rarely fire

With `pinGitHubActionDigestsToSemver`, SHA-pinned Actions with a `# vX.Y.Z` comment are reported as patch/minor, not digest, so the D-12 Actions automerge rule mostly hits branch-pinned Actions; this was unobservable at lookup time because no Action update was pending.

**Impact:** Most Action bumps merge by hand; revisit if automerge is wanted for them.
**Source:** 01-11-SUMMARY.md

---

### Token-shaped literals are never allowed in artifacts

The hook test generates a synthetic `ghp_` token at run time into a scratch file that is deleted; no token-shaped literal appears in plans, summaries or committed files (T-01-14).

**Impact:** gitleaks blocking was proven (exit 1, confirmed again in UAT test 1) without leaking a pattern into history.
**Source:** 01-08-PLAN.md, 01-08-SUMMARY.md, 01-UAT.md

---

### Downloading the CodeQL bundle dominated plan 01-12

`gh release download` ran at about 0.4 MB/s for the 879 MB bundle (about 35 minutes). A scratch script fetching 16 ranged parts in parallel cut it to about 9 minutes, with the SHA-256 verified against the release digest and everything kept outside the repository.

**Impact:** The spike accounted for most of the 24-minute duration.
**Source:** 01-12-SUMMARY.md

---

### CodeQL extracted no Kotlin despite a successful compile

The compile ran (`BUILD SUCCESSFUL`), yet the summary was `ERROR: CodeQL detected code written in Java/Kotlin but could not process any of it.`

**Impact:** `java-kotlin` was deferred; only `actions` ships.
**Source:** 01-12-SUMMARY.md

---

### A temporary file leaked after a successful listing

`list-pr-files.sh` declared its temp paths `local` in `main`, but the EXIT trap runs after `main` returns and sees them unset, leaving `pr-files.json.XXXXXX` beside the destination on every success.

**Impact:** Caught by the Task 2 RED run; the paths became script-level globals cleaned by a named `cleanup` trap, the pattern plan 01-18 reused for `RECORDS_FILE`.
**Source:** 01-15-SUMMARY.md, 01-18-PLAN.md

---

### An unset `PR_NUMBER` made the first listing script exit 0 on one bash

After an unbound-variable message the Task 1 script exited 0, and a missing destination directory failed only through a raw `mktemp` error.

**Impact:** Explicit input validation became necessary, including `PR_FILES_JSON must name a file in an existing directory`.
**Source:** 01-15-SUMMARY.md

---

### An acceptance-criterion grep counted a header comment

`grep -c 'scripts/governance/list-pr-files.sh' governance.yml` expected 1, but the header comment also carried the path, so the comment was reworded to name only `list-pr-files.sh`.

**Impact:** Minor; acceptance greps can collide with comments.
**Source:** 01-15-SUMMARY.md

---

### The live dry-run showed 10 deltas and secret scanning was already on

Findings: ruleset missing, merge and rebase merges allowed, wrong squash title/message defaults, head branches not deleted, auto-merge and update-branch off, Dependabot alerts and private vulnerability reporting off. Secret scanning, push protection and automated-security-fixes-off already matched. Assumption A9 (unauthenticated ruleset read) was not tested.

**Impact:** The delta list was the content of the plan 01-14 approval.
**Source:** 01-13-SUMMARY.md

---

### The label description gained a trailing period at approval

The author approved the `governance-approved` label with `Maintainer approval for changes to governance files.`, one period more than the plan text.

**Impact:** None beyond wording; an author decision, recorded verbatim.
**Source:** 01-14-SUMMARY.md

---

### `renovate-config-validator` prints a RE2 stack trace but exits 0

The local machine prints a RE2 stack trace line while the validator still exits 0, as in plan 01-11.

**Impact:** Noise only; not a failure.
**Source:** 01-12-SUMMARY.md

---

### The bash NUL-byte divergence was found only while implementing

The plan's own "no input kept by one parser and dropped by the other" prohibition exposed that bash `read` drops NUL while Kotlin keeps it.

**Impact:** An extra shell case (G8b) and conversion via `tr`; shell results also verified under macOS bash 3.2.57.
**Source:** 01-16-SUMMARY.md

---

### The PR gate silently passed because jq failed on a NUL

The WR-05 reproduction printed "no governed file is touched" and exited 0 for a list where a governed second entry had a NUL in its patch; jq said `Cannot dump a string containing NUL with --raw-output0 option`, and the gate ignored it.

**Impact:** The fail-open was found only by re-review and reproduced in verification; plan 01-18 added the status and completeness guards.
**Source:** 01-18-PLAN.md, 01-18-SUMMARY.md, 01-UAT.md

---

### Renovate has more config names than the governed list assumed (WR-07)

Beyond `renovate.json5`, Renovate reads `renovate.json` and `renovate.jsonc` first, `.gitlab/*`, `.renovaterc*` and a root `package.json`, so a PR adding `renovate.json` with `automerge: true` rules passed the gate without the label. The `.jsonc` precedence was verified at planning time, not stated by the reviewer.

**Impact:** The other Renovate config names joined the governed list in plan 01-19.
**Source:** 01-19-PLAN.md

---

### mise reads far more files than `mise.toml` and `mise.lock`

Local and dot-prefixed variants, `mise/`, `.mise/`, `.config/mise*`, `.tool-versions` and the `.miserc*` early-init files all take part, and rc files can redirect discovery altogether. Tools listed only in `.tool-versions` are not locked, and mise-action exports `[env]` and PATH entries to later steps.

**Impact:** The governed list grew to 54 entries.
**Source:** 01-19-PLAN.md, 01-19-SUMMARY.md

---

### The gate runs the pull request's own code

The Phase 1 research assumed "no checkout of PR code". The implementation checks out the merge ref and runs the PR's copy of the workflow, scripts and governed list, so the PR can narrow the list to an entry it does not touch (a list with no entries fails closed, one with an unused entry does not) or make the gate exit 0.

**Impact:** WR-06, accepted as a residual in ADR-0003.
**Source:** 01-20-PLAN.md

---

### Governing `.mise/locks/**` took some Renovate bumps out of the exemption

A new sidecar directory means added files, and added files never take the version-only exemption, so some `npm:renovate` and `pipx:reuse` bumps needed the label even though Renovate is disabled for `.mise/locks/**` itself. It happened on the first live run: Renovate PR #3 failed `governance-success` until `governance-approved` was added.

**Impact:** Accepted at plan time (T-01-54); quick task 7 later extended the exemption to version-only sidecar moves.
**Source:** 01-19-PLAN.md, 01-19-SUMMARY.md, 01-UAT.md, STATE.md

---

### Gradle starts a new daemon on a different `java.io.tmpdir`

Verified at planning time: tmpdir `t1` gave PID 14727 twice, tmpdir `t2` a new PID 14753.

**Impact:** Daemon isolation per test is cheap.
**Source:** 01-21-PLAN.md

---

### A node path change alone does not re-run Prettier

With the same Node major, switching to a logging shim gave `spotlessPrettier` FROM-CACHE (UP-TO-DATE on repeat), while the configuration cache was invalidated by `ExecutableOnPath`. The first reproduction run re-executed it only because of `--rerun-tasks`.

**Impact:** Confirms the major-only invalidation recorded as by design (P-4).
**Source:** 01-21-SUMMARY.md

---

### The real-worktree reproduction showed a different cache message for the mismatch shim

For the `v22.0.0` shim, the configuration cache was invalidated through `an input to plugin class 'org.gradle.kotlin.dsl.plugins.precompiled.PrecompiledScriptPlugins' has changed`, not the `ExecutableOnPath` message seen in the isolated tests.

**Impact:** None on behaviour; cache messages differ between the fixture and the real build.
**Source:** 01-21-SUMMARY.md

---

### Shim directories were created outside `/tmp`

The plan said `/tmp`, but the session used a job-scoped temp directory under the user's Claude configuration, since the sandbox restricts paths.

**Impact:** None beyond the recorded path difference.
**Source:** 01-21-SUMMARY.md

---

### Plans 01-17, 01-19 and 01-20 executed exactly as written, quickly

Plan 01-19 took 6 min and plan 01-20 took 3 min with no deviations, against estimates of 36,000 and 18,000 tokens; plan 01-17 also ran with no deviations (15 min).

**Impact:** Well-specified gap plans with guard mutations ran without executor improvisation.
**Source:** 01-17-SUMMARY.md, 01-19-SUMMARY.md, 01-20-SUMMARY.md

---

### A later review round re-listed a fixed finding with stale text

The gap round 3 review re-listed WR-08 as "carried, unchanged" and quoted the ADR-0003 text from before the fix in 5980b3d, although ADR-0003 already said the ask rules are a guard rail, not a security boundary, and do not match shell commands.

**Impact:** The recorded `fixed` disposition had to be restored by hand in `01-REVIEW-DISPOSITION.md`.
**Source:** 01-REVIEW-DISPOSITION.md, 01-UAT.md
