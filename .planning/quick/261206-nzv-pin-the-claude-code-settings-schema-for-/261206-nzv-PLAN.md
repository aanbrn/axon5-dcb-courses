---
phase: quick-261206-nzv
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - config/json-schemas/claude-code-settings.json
  - config/json-schemas/claude-code-settings.properties
  - .claude/settings.json
  - governance/governed-paths.txt
  - build-logic/src/main/kotlin/courses.root.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/FormattingFunctionalTest.kt
  - scripts/qodana.sh
  - scripts/test-qodana.sh
  - _typos.toml
  - .editorconfig-checker.json
  - REUSE.toml
  - NOTICE
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/tooling.md
  - .planning/todos/pending/2026-11-30-pin-the-claude-code-settings-schema-for-qodana.md (moved to .planning/todos/completed/)
  # Attempt 2 of Task 1 only (if the relative $schema does not take effect): .qodana/json-schemas.xml
autonomous: true
requirements: [CICD-01, CICD-04, INFRA-16, AIDEV-06, DOC-03]

estimate:
  tokens: 230000
  raw_tokens: 230000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "Qodana validates `.claude/settings.json` against the vendored copy `config/json-schemas/claude-code-settings.json` and never against the remote SchemaStore URL: a scratch Qodana run whose copy lacks `onFailure` in the command-hook branch reports JsonSchemaCompliance only in `.claude/settings.json`, and a scratch run whose copy allows a hook property that the remote schema forbids reports zero problems (author decision of 2026-12-06, option 1)"
    - "IntelliJ IDEA resolves the same reference without project configuration (attempt 1: the relative `$schema` `../config/json-schemas/claude-code-settings.json`); if attempt 2 was needed, `docs/tooling.md` states the one IDE step"
    - "`config/json-schemas/claude-code-settings.json` is byte-identical to `src/schemas/json/claude-code-settings.json` of SchemaStore commit `5e3e9063eb6dc7aec2bbe2cbbf851533610af7b7` (SHA-256 `1fb7d5722628b31c608ca5c2f86a43ffb092cfee32a9b873bfa780c6e0b8693d`, git blob `38a553ba85ee71becdb6ead267f26f8c93be5a49`), or of a newer commit that is at least seven days old at execution, and `config/json-schemas/claude-code-settings.properties` records its source URL with the full commit SHA and its SHA-256"
    - "`scripts/qodana.sh` refuses to start Docker, with exit 1 and a message, when the copy's SHA-256 differs from the pin, the pin's source is not a full-commit SchemaStore URL, the copy or the pin is a symbolic link, a pin key is missing or repeated, or `.claude/settings.json` names any other `$schema`; `scripts/test-qodana.sh` proves every case and the intact case without Docker or network"
    - "No formatter or linter rewrites or flags the copy: Spotless, editorconfig-checker and typos exclude exactly that one file, and a functional test proves that Spotless leaves it unchanged while a sibling JSON file is still formatted"
    - "REUSE resolves the copy to Apache-2.0 with the SchemaStore copyright, NOTICE carries the SchemaStore attribution, and `config/json-schemas/**` is a governed path with exactly one ask rule"
    - "ADR-0018 carries an amendment of 2026-12-06 that records the problem (CI run 46366645538 on 2026-11-30), the three options, the chosen vendored copy, the proven mechanism, the guard, the update procedure and why no Renovate manager tracks the copy; `docs/tooling.md` documents the copy and its update"
    - "The final HEAD passes `:build-logic:check`, the regression build with the coverage rules, both architecture suites, the root governance checks, every CI lint step and `scripts/qodana.sh` with zero problems, and the todo lives in `.planning/todos/completed/`"
  artifacts:
    - path: config/json-schemas/claude-code-settings.json
      provides: "Byte for byte copy of the SchemaStore Claude Code settings schema at the pinned commit"
      contains: "\"title\": \"Claude Code Settings\""
    - path: config/json-schemas/claude-code-settings.properties
      provides: "The pin: source URL with the full commit SHA and the SHA-256 of the copy"
      contains: "sha256="
    - path: scripts/qodana.sh
      provides: "Pre-Docker check of the copy against the pin and of the settings `$schema`"
      contains: "claude-code-settings.properties"
    - path: scripts/test-qodana.sh
      provides: "Shell test of every refusal and of the intact case of that check"
      contains: "claude-code-settings"
    - path: docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
      provides: "The dated amendment of 2026-12-06"
      contains: "Amendment of 2026-12-06"
  key_links:
    - from: .claude/settings.json
      to: config/json-schemas/claude-code-settings.json
      via: "relative `$schema`, resolved by IntelliJ JsonFileResolver.resolveSchemaUrlByReference against the file (attempt 1)"
      pattern: "\\.\\./config/json-schemas/claude-code-settings\\.json"
    - from: scripts/qodana.sh
      to: config/json-schemas/claude-code-settings.properties
      via: "sha256 and source pin compared before `docker run`"
      pattern: "claude-code-settings\\.properties"
    - from: governance/governed-paths.txt
      to: .claude/settings.json
      via: "checkClaudeAskRules: exactly one Edit(/config/json-schemas/**) ask rule"
      pattern: "config/json-schemas/\\*\\*"
    - from: build-logic/src/main/kotlin/courses.root.gradle.kts
      to: config/json-schemas/claude-code-settings.json
      via: "Spotless `excluded` list"
      pattern: "config/json-schemas/claude-code-settings\\.json"
---

<objective>
Pin the JSON schema that the Qodana gate and IntelliJ IDEA apply to `.claude/settings.json`, as the author decided on
2026-12-06 (option 1 of the todo: a vendored copy). Today the file names the unpinned remote
`$schema` of SchemaStore, and `JsonSchemaCompliance` with `failThreshold: 0` failed CI run 46366645538 on 2026-11-30
when the served schema lagged a Claude Code hook field.

Purpose: a required gate must not depend on an external document that changes without notice.
Output: the vendored copy at a pinned commit, the reference that makes Qodana and the IDE use it (proven in Qodana),
a launcher check that ties the copy to its recorded SHA-256, formatter, lint and licensing coverage, governance of the
new directory, the ADR-0018 amendment, the update procedure in `docs/tooling.md`, and the completed todo.

The rejected options stay rejected: no exclusion of `JsonSchemaCompliance` (in the profile or in `qodana.yaml`), and no
acceptance of flakes. If a mechanism cannot be made to work in two attempts, the executor stops and reports.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.claude/skills/verify-touched-modules/SKILL.md
@.planning/todos/pending/2026-11-30-pin-the-claude-code-settings-schema-for-qodana.md

Planning-time observations (2026-12-06), so the executor does not repeat the discovery:

- The todo file is `2026-11-30-pin-the-claude-code-settings-schema-for-qodana.md`; the name `...-for-the-qodana-gate.md`
  in the task description does not exist.
- `.idea/` is git-ignored and untracked. `scripts/qodana.sh` analyses a `git archive` export (or the CI checkout) and
  already installs one committed IDE file into the analysed copy (`.qodana/entry-points.xml` as `.idea/misc.xml`).
- Claude Code 2.1.337 (the installed binary) declares `$schema` with the same optional string factory as `apiKeyHelper`
  and contains no reference to the settings-schema URL, so it accepts a relative value and never writes the URL back.
  The SchemaStore schema declares `$schema` as a plain string as well.
- IntelliJ 2026.3 (intellij-community branch `263`): `JsonSchemaServiceImpl.getSchemasForFile` ranks user mappings
  first, then the `$schema` property, then built-in providers, and only suggests SchemaStore catalog matches;
  `JsonFileResolver.resolveSchemaUrlByReference` resolves a `$schema` that is not an absolute URL against the file. The
  JetBrains help page for JSON documents neither precedence nor relative paths, so the Qodana runs of Task 1 are the
  proof.
- The effective Qodana profile enables `JsonSchemaCompliance` at level WARNING.
- Renovate: no `postUpgradeTasks` in `renovate.json5`; `docs/tooling.md` (Vendored skills) already explains why a custom
  manager cannot re-copy vendored files. The `git-refs` datasource follows a branch head, so it would propose every
  SchemaStore `master` commit, and no datasource follows the last commit that touched one file. A documented
  procedure therefore replaces a Renovate manager.
- typos and editorconfig-checker (with the repository `.editorconfig`) pass on the pinned file today; the exclusions
  of Task 2 follow the vendored-copy rule, not a current finding.
- `.qodana/**` is governed, so a shell copy into it is not allowed. `config/json-schemas/` is not yet governed; Task 1
  places the copy there with a shell copy of the verified download and governs the directory in the same change.
  261127-d2o placed the vendored Vale style the same way.
- The upstream `NOTICE` reads "JSON Schema Store / Copyright 2015-Current Mads Kristensen and Contributors"; Apache-2.0
  section 4(d) requires that attribution in our NOTICE.
- ADR-0018 has no `### Coming from aggregates` subsection, so `scripts/adr/reader-test.sh` and
  `scripts/adr/shape-check.sh` (which cover only that subsection) do not apply to this amendment.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Vendor the pinned schema, point .claude/settings.json at it and prove the mechanism in Qodana</name>
  <files>config/json-schemas/claude-code-settings.json, .claude/settings.json, governance/governed-paths.txt, build-logic/src/main/kotlin/courses.root.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/FormattingFunctionalTest.kt</files>
  <precondition>A Docker-compatible engine answers `docker info`, `gh auth status` succeeds and raw.githubusercontent.com is reachable; otherwise report the task blocked.</precondition>
  <read_first>
    - scripts/qodana.sh (how an argument directory is analysed; `.idea/` refusal; results and work-dir layout)
    - build-logic/src/main/kotlin/courses.root.gradle.kts (the `excluded` list and its comment)
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/FormattingFunctionalTest.kt (the test `a vendored Vale style is never formatted`, `MESSY_JSON`)
    - governance/governed-paths.txt (header rules; the `qodana.yaml` / `.qodana/**` block)
    - .claude/settings.json (`$schema`, `permissions.ask`, `hooks.PreToolUse`)
  </read_first>
  <action>
    Implements the author decision of 2026-12-06: vendor a copy of the schema and validate against it. Excluding the
    inspection and accepting flakes are rejected.

    1. Pin. At planning time the newest SchemaStore `master` commit touching `src/schemas/json/claude-code-settings.json`
       was `5e3e9063eb6dc7aec2bbe2cbbf851533610af7b7` (2026-11-28T14:26:56Z). It is the commit right after 95063e32,
       which added `onFailure`, and it is older than the seven-day cooldown that Renovate applies to everything
       (`minimumReleaseAge`). Re-query the newest commits for that path with `gh api` (repos/SchemaStore/schemastore/commits,
       `path=` and `sha=master`). Keep this pin unless a newer commit is at least seven days old. In that case use the
       newer commit and its values everywhere below.
    2. Download from raw.githubusercontent.com by the full commit SHA into a new, empty scratch directory outside the
       repository, with `curl --fail --proto '=https'`. Check `shasum -a 256` (expect 1fb7d5722628b31c608ca5c2f86a43ffb092cfee32a9b873bfa780c6e0b8693d),
       `git hash-object` (expect 38a553ba85ee71becdb6ead267f26f8c93be5a49) and the blob id from `gh api`
       repos/SchemaStore/schemastore/contents/src/schemas/json/claude-code-settings.json with `ref=<commit>` and
       `--jq .sha`. Skim the hook and permission definitions to confirm that the file is plain draft-07 JSON Schema
       data and contains no external `$ref`.
    3. Copy the verified download to `config/json-schemas/claude-code-settings.json` with one plain `cp`, before the
       directory becomes governed. `config/` holds tool configuration and the vendored Vale style. The IDE and Qodana
       both read this copy, so it is not a Qodana-only file and does not go in `.qodana/`, which is governed already
       and must not take a shell write. The Write tool cannot reproduce a 234 KB file byte for byte. This `cp` is the
       only shell write in the whole plan. Every governed file below changes with Edit or Write only. Re-check the
       SHA-256 of the copy in place.
    4. Govern the directory and switch the reference, both with Edit. In `governance/governed-paths.txt` add
       `config/json-schemas/**` directly after `.qodana/**`: it is configuration of a job that `ci-success` requires,
       which the header's boundary rule covers. In `.claude/settings.json` add exactly one ask rule
       `Edit(/config/json-schemas/**)` after `Edit(/.qodana/**)`, because `checkClaudeAskRules` requires one per entry.
       Then set `$schema` to the relative path `../config/json-schemas/claude-code-settings.json` (attempt 1). Leave
       the rest of the settings untouched.
    5. Keep formatters off the copy. In `courses.root.gradle.kts` add the exact path
       `config/json-schemas/claude-code-settings.json` to the `excluded` list next to `config/vale/styles/Google/**`,
       and extend the comment above the list: a byte for byte copy, recorded by its pin. The pre-commit hook runs
       Spotless on staged files, so this exclusion must land in the same commit as the copy. In
       `FormattingFunctionalTest.kt`, next to the Vale test, add a backticked prose test for the vendored JSON schema.
       It writes `MESSY_JSON` at `config/json-schemas/claude-code-settings.json` and the same text at a sibling path
       under `config/json-schemas/`. It runs `spotlessApply` and asserts that the copy is unchanged and the sibling is
       reformatted, which proves the exclusion is exact. Follow the KDoc, naming and assertion style of the file.
    6. Check that Claude Code accepts the relative value: repeat the planning-time evidence on the installed binary. Use
       a `python3 -I` byte search of the resolved `claude` executable for the description text
       `JSON Schema reference for Claude Code settings`, and show that `$schema` uses the same optional factory as
       `apiKeyHelper`. Show also that the binary contains no `claude-code-settings.json` URL. Record both in the
       SUMMARY. If `$schema` turns out stricter than an optional string, stop and report: a settings file that Claude
       Code rejects switches off the governance hooks and ask rules.
    7. Run the per-commit gates of the verify block and commit. Then prove the mechanism with `scripts/qodana.sh`.
       Export the commit twice with `git archive` into fresh directories under
       `$HOME/.cache/axon5-dcb-courses/nzv-proof/`. colima shares only `$HOME`, and the directories must not contain
       `.idea/`. Keep the default `QODANA_WORK_DIR`: its warm Gradle home avoids a run of about 30 minutes, and with an
       argument the launcher leaves `project/` alone. After each run copy `results/qodana.sarif.json` and
       `results/log/effective.profile.xml` into the proof directory, because the next run empties `results/`. A run
       can outlast the shell tool's timeout, so wait as section 4 of the verify-touched-modules skill says.
       - Run A shows that the copy is used. In tree A, delete `onFailure` from
         `.definitions.hookCommand.anyOf[0].properties` of the copy with jq. Expect exit 255 and nothing but
         JsonSchemaCompliance results, all located in `.claude/settings.json`: the 2026-11-30 failure, reproduced. The
         remote schema has `onFailure`, so only the copy can produce these findings.
       - Run B shows that the remote is not used. In tree B, add a string property `qodanaProof` to the same
         command-hook branch of the copy, and set `qodanaProof` on `.hooks.PreToolUse[0].hooks[0]` of tree B's
         `.claude/settings.json`. Expect exit 0 and zero results. The remote command branch forbids extra properties,
         so any finding means the remote schema is still applied. Confirm in the copied effective profile that
         JsonSchemaCompliance is enabled.
       - Attempt 2 applies only if run A or run B misbehaves, or if Qodana reports that it cannot resolve the
         `$schema`. Use a project-level user mapping, which IntelliJ ranks above `$schema`. Commit
         `.qodana/json-schemas.xml`: the `JsonSchemaMappingsProjectConfiguration` state that maps
         `.claude/settings.json` to the copy by project-relative paths. `scripts/qodana.sh` installs it as
         `.idea/jsonSchemas.xml` exactly as it installs `.qodana/entry-points.xml` (a regular file, never a symbolic
         link). Set `$schema` to whatever the mechanism needs, never an http or https URL, and repeat runs A and B.
         Task 3 then documents the same mapping for the IDE.
       - Stop and report blocked, keeping the proof directories, if attempt 2 fails too or if any run reports a finding
         inside the copy. Never exclude the inspection, never add a `qodana.yaml` exclusion and never restore the
         remote URL.
  </action>
  <verify>
    <automated>shasum -a 256 config/json-schemas/claude-code-settings.json | grep -c '^1fb7d5722628b31c608ca5c2f86a43ffb092cfee32a9b873bfa780c6e0b8693d ' # [HEAD=0 EXPECT==1 @cd7b1e4] (with a newer pin, its SHA-256 replaces the literal)</automated>
    <automated>jq -r '."$schema"' .claude/settings.json | grep -c -x '\.\./config/json-schemas/claude-code-settings\.json' # [HEAD=0 EXPECT==1 @cd7b1e4] (attempt 1)</automated>
    <automated>grep -c -x 'config/json-schemas/\*\*' governance/governed-paths.txt # [HEAD=0 EXPECT==1 @cd7b1e4]</automated>
    <automated>jq '[.permissions.ask[] | select(. == "Edit(/config/json-schemas/**)")] | length' .claude/settings.json # [HEAD=0 EXPECT==1 @cd7b1e4]</automated>
    <automated>grep -c 'config/json-schemas/claude-code-settings.json' build-logic/src/main/kotlin/courses.root.gradle.kts # [HEAD=0 EXPECT==1 @cd7b1e4]</automated>
    <automated>mise x -- ./gradlew :build-logic:check --console=plain # then, second: mise x -- ./gradlew build --console=plain (needs Docker); both BUILD SUCCESSFUL</automated>
    <automated>mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck checkClaudeAskRules --console=plain</automated>
    <automated>mise x -- editorconfig-checker &amp;&amp; mise x -- reuse lint</automated>
    <automated>scripts/qodana.sh "$HOME/.cache/axon5-dcb-courses/nzv-proof/run-a" # expect exit 255; jq -r '.runs[].results[] | [.ruleId, .locations[0].physicalLocation.artifactLocation.uri] | @tsv' on the copied SARIF prints at least one row, every row JsonSchemaCompliance in .claude/settings.json</automated>
    <automated>scripts/qodana.sh "$HOME/.cache/axon5-dcb-courses/nzv-proof/run-b" # expect exit 0; jq '[.runs[].results[]] | length' on the copied SARIF prints 0</automated>
    <human-check>At the end of the unit, for the author: (1) a fresh Claude Code session in the merged main checkout shows no settings error, and /hooks lists both PreToolUse governance hooks; (2) in IntelliJ IDEA 2026.3 the status-bar JSON schema widget of .claude/settings.json names the local copy, and navigating from the $schema value opens it.</human-check>
  </verify>
  <done>The copy is byte-identical to the pinned upstream file, the settings reference it and the directory is governed with its ask rule. Spotless provably leaves the copy alone. The commit passes its gates. Run A (copy used) and run B (remote not used) behave as expected, and their SARIF files, effective profile and the Claude Code binary evidence are recorded for the SUMMARY.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: Pin the copy's SHA-256 and make the Qodana launcher refuse a drifted copy or reference</name>
  <files>config/json-schemas/claude-code-settings.properties, scripts/qodana.sh, scripts/test-qodana.sh, _typos.toml, .editorconfig-checker.json</files>
  <read_first>
    - scripts/qodana.sh (the plugin pin block: `pin_value`, `sha256_of`, the regex constants, the order of the checks)
    - .qodana/axon-plugin.properties (pin-file shape and header comment)
    - scripts/test-doctor.sh or scripts/ci/test-functional-test-inputs.sh (the repository's shell-test style: fixtures, assertions, exit status)
    - _typos.toml and .editorconfig-checker.json (how the vendored Vale style is excluded, with a reason per entry)
  </read_first>
  <behavior>
    - The intact fixture (copy, pin, settings and qodana.yaml from the repository, `linter:` deliberately invalid) gets past the schema stage and fails at the linter check, exit 1 with the linter message.
    - One byte appended to the copy: exit 1, and the message names both SHA-256 values.
    - Pin `source` naming a branch instead of a 40-character commit: exit 1, and the message names `source`.
    - Malformed `sha256`, or a pin key that is missing or repeated: exit 1.
    - The copy or the pin as a symbolic link: exit 1.
    - `.claude/settings.json` whose `$schema` is an https URL, or is missing: exit 1, and the message names `$schema`.
    - None of the cases calls docker, curl or the network.
  </behavior>
  <action>
    1. With Write, create the pin `config/json-schemas/claude-code-settings.properties` in the shape of
       `.qodana/axon-plugin.properties`. Start with an SPDX MIT header comment that says what the copy is for, that
       `scripts/qodana.sh` checks the copy against `sha256` before Docker starts, that the launcher never downloads
       anything from `source`, and that `docs/tooling.md` (Qodana) has the update procedure. Then two keys:
       - `source=`: the raw.githubusercontent.com URL of `src/schemas/json/claude-code-settings.json` at the full
         40-character commit of Task 1.
       - `sha256=`: the copy's SHA-256.
       Write the commit date in the comment. The pin is the only place that records the commit and the checksum.
    2. With Edit, in `scripts/qodana.sh`:
       - Move the helpers `pin_value` (generalised to take the file as an argument) and `sha256_of` above their first
         use, and adapt the plugin call sites.
       - After the `qodana.yaml` presence check and before the entry-point stage, add the schema stage. It reads the
         pin and the copy from the analysed tree and refuses symbolic links and non-regular files. It requires
         `source` to match a fixed regex constant of the form
         `^https://raw\.githubusercontent\.com/SchemaStore/schemastore/[0-9a-f]{40}/src/schemas/json/claude-code-settings\.json$`
         and `sha256` to match the existing `SHA256_PATTERN`. It compares `sha256_of` the copy with the pin and prints
         both values on a mismatch.
       - In the same stage, require exactly one `"$schema"` line in `.claude/settings.json`, read with a fixed-shape
         sed reader (no jq dependency), whose value equals a readonly constant set to the reference that Task 1
         proved: the relative path for attempt 1. Under attempt 2, the constant is the value that attempt chose, and
         the reader also rejects any http or https value.
       - Every refusal prints `qodana: ...` to stderr and exits 1, like the existing checks. Placing the stage before
         the entry-point and linter stages means a refusal needs neither Docker nor the network.
       - Extend the header comment with one paragraph about the stage.
       - Under attempt 2, also keep the `.idea/jsonSchemas.xml` installation from Task 1 consistent with the
         entry-point installation, including the analysis-cache key comment.
    3. Create `scripts/test-qodana.sh` (not governed). Use a `#!/usr/bin/env bash` shebang and the SPDX MIT line 2,
       the format Spotless's shfmt step enforces, and follow the style of the existing shell tests. It builds a fresh
       temporary fixture for each case of the behavior block by copying `qodana.yaml`, `.claude/settings.json` and the
       two `config/json-schemas` files from the repository root. In the intact case it overwrites the fixture's
       `linter:` line with an invalid value, so a pass of the schema stage shows as the linter refusal. It runs
       `bash scripts/qodana.sh <fixture>` with `QODANA_WORK_DIR` in a temporary directory, asserts the exit status
       and a message fragment per case, cleans up through a trap, and exits non-zero on the first failed assertion
       with a clear line. The CI lint job runs it through its `scripts/test-*.sh` glob, with no workflow change. Write
       the test first and watch it fail against the unchanged launcher, then implement the stage.
    4. With Edit, add exactly the copy to `_typos.toml` `extend-exclude` (`/config/json-schemas/claude-code-settings.json`,
       with a reason comment like the Vale entry) and to `.editorconfig-checker.json` `Exclude`
       (an anchored regex for that one path). Neither tool reports the copy today. The entries follow the rule that a
       byte for byte copy is never checked by tools that would demand edits to it.
  </action>
  <verify>
    <automated>bash scripts/test-qodana.sh # expect exit 0 (the file does not exist at HEAD)</automated>
    <automated>grep -c "^sha256=$(shasum -a 256 config/json-schemas/claude-code-settings.json | cut -d' ' -f1)\$" config/json-schemas/claude-code-settings.properties # [HEAD=error:2 EXPECT==1 @cd7b1e4]</automated>
    <automated>grep -c 'claude-code-settings.properties' scripts/qodana.sh # [HEAD=0 EXPECT>=1 @cd7b1e4]</automated>
    <automated>grep -c 'config/json-schemas/claude-code-settings' _typos.toml # [HEAD=0 EXPECT==1 @cd7b1e4]</automated>
    <automated>grep -c 'config/json-schemas/claude-code-settings' .editorconfig-checker.json # [HEAD=0 EXPECT==1 @cd7b1e4]</automated>
    <automated>mise x -- shellcheck scripts/qodana.sh scripts/test-qodana.sh &amp;&amp; mise x -- editorconfig-checker &amp;&amp; git ls-files -z | xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkClaudeAskRules --console=plain</automated>
  </verify>
  <done>The pin records the full-commit source URL and the SHA-256 of the copy. The launcher refuses every drift case of the behavior block before Docker starts, and the new shell test proves each case plus the intact one. typos and editorconfig-checker skip exactly the copy, and the commit passes its gates.</done>
</task>

<task type="auto">
  <name>Task 3: Record the decision in ADR-0018, document the copy and its update, cover its licence, close the todo and gate the final HEAD</name>
  <files>docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, docs/tooling.md, REUSE.toml, NOTICE, .planning/todos/pending/2026-11-30-pin-the-claude-code-settings-schema-for-qodana.md</files>
  <read_first>
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md (front matter and the last amendment, `### Gradle version freshness`, as the shape to follow)
    - docs/tooling.md (inventory table rows for the Axon plugin and the Google Vale style; the Qodana section; Vendored skills; Tracked Claude Code files)
    - REUSE.toml and NOTICE (the vendored Vale style and TypeID entries)
  </read_first>
  <action>
    1. ADR-0018 (Edit). Set the front-matter `date` to 2026-12-06, the day of the last update, as the 2026-12-02
       amendment did. Append a level-3 section at the end, for example `### Pinned Claude Code settings schema`. Shape
       it like the Gradle-freshness amendment, and open it with "Amendment of 2026-12-06 (author decision): ...".
       - The problem: the `$schema` of `.claude/settings.json` was the unpinned SchemaStore URL. On 2026-11-30, CI run
         46366645538 on `main` failed with eight JsonSchemaCompliance problems on the governance hooks while the file
         and the image digest were unchanged. SchemaStore added `onFailure` to command hooks on 2026-11-28 (95063e32),
         so the served schema evidently lagged. With `failThreshold: 0`, every Claude Code field that ships before
         SchemaStore catches up breaks the gate again.
       - Options considered:
         - the vendored copy (chosen);
         - excluding JsonSchemaCompliance for the file, rejected: the gate and the IDE would lose the validation, and
           an exclusion hides a check that has no other owner;
         - accepting re-runs as a known flake, rejected: a required gate would depend on an external document that
           changes without notice.
       - The outcome and the guard:
         - the copy, its pin and where they live;
         - the mechanism that the runs proved, with the IntelliJ 263 precedence and relative-path evidence;
         - the Claude Code evidence: an optional string, the URL never written;
         - the launcher stage and its shell test;
         - the formatter and lint exclusions, the licence and the governed directory with its ask rule;
         - why no Renovate manager tracks the copy: `git-refs` follows a branch head, no datasource follows one file,
           and re-copying needs post-upgrade commands;
         - the update procedure, in `docs/tooling.md`.
       - Consequences:
         - Good: the gate is deterministic, the IDE and the gate agree, and drift is visible and governed.
         - Bad: the copy lags new Claude Code settings until someone updates it. Until then the gate reports a field
           that Claude Code accepts, and the fix is the update procedure, never an exclusion.
         - Bad: updates are manual.
       - Confirmation: runs A and B with their commit and results, the final-HEAD Qodana run with 0 problems, the
         shell test and the functional test.
       - Revisit:
         - when Claude Code publishes its own schema or SchemaStore versions the file;
         - when the image's year.minor changes (repeat the run-A and run-B check, because the precedence could change);
         - when Renovate gains a datasource that follows one file of a repository;
         - when Claude Code's `$schema` becomes stricter.
       Write for the reader of `docs/` (Vale with the Google style lints it). This amendment needs no
       `Coming from aggregates` subsection.
    2. docs/tooling.md (Edit):
       - Add an inventory row for the Claude Code settings schema, modelled on the Google Vale style row: purpose
         "the JSON schema that Qodana and IntelliJ IDEA validate `.claude/settings.json` against"; version source
         `config/json-schemas/claude-code-settings.properties`; installation "vendored byte for byte from SchemaStore
         at a pinned commit, checked against the pinned SHA-256 by `scripts/qodana.sh`; nothing to install"; where:
         local, CI.
       - In the Qodana section, add a bullet on the settings schema: the mechanism, the launcher stage, and that the
         IDE needs no configuration (attempt 1) or the single mapping step (attempt 2). Add an updating bullet with the
         procedure:
         1. Find the newest upstream commit of the file that is at least seven days old. If it is the pin, there is
            nothing to do.
         2. Read the compare view, limited to the file, and get the author's approval in the pull request.
         3. Download by the full commit into an empty directory, and check the blob id against the GitHub contents
            API.
         4. Replace the copy byte for byte with that download, never re-serialised.
         5. Update `source` and `sha256`, then run `bash scripts/test-qodana.sh` and `scripts/qodana.sh`. The pull
            request needs the governance-approved label.
         Name when to check: when `.claude/settings.json` starts to use a Claude Code field the copy lacks, and
         whenever the Claude Code minimum version on this page moves. Explain in one sentence why no Renovate manager
         tracks it.
       - In Tracked Claude Code files, say that the `$schema` of `.claude/settings.json` names the vendored copy.
       - Mention the stage in the Local run bullet only if that bullet lists the launcher's checks.
    3. REUSE.toml (Edit): add an `override` annotation for exactly `config/json-schemas/claude-code-settings.json`.
       Model it on the TypeID and Vale entries: a comment saying it is a byte for byte copy whose pin names the commit,
       `SPDX-FileCopyrightText` with the upstream NOTICE holder (2015-Current Mads Kristensen and Contributors) and
       `SPDX-License-Identifier` Apache-2.0. The pin file keeps the aggregate MIT annotation.
    4. NOTICE (Edit): add a section like "Vale style". The JSON schema in `config/json-schemas/claude-code-settings.json`
       is copied byte for byte from https://github.com/SchemaStore/schemastore (`src/schemas/json/claude-code-settings.json`),
       stays under that project's Apache-2.0 licence, and reproduces its attribution notice: "JSON Schema Store,
       Copyright 2015-Current Mads Kristensen and Contributors". The pin names the commit, and REUSE.toml records the
       licence.
    5. Commit the documentation change after its per-commit gates. Then close the todo with the GSD verb
       `query todo.complete` and the todo file name. Run it through the gsd_run resolver of the main installation,
       with `--cwd` set to the worktree root, because agent worktrees do not contain `.claude/gsd-core`. Commit the
       move.
    6. Final HEAD: run every command of the verify block on the final commit, in that order, with Qodana last among
       the code gates. Record each command, result and commit in the SUMMARY's Verification list, as section 7 of the
       verify-touched-modules skill says. Add the Claude Code binary evidence, the run A and run B results and the two
       human checks of Task 1, which stay open for the author.
  </action>
  <verify>
    <automated>grep -c 'Amendment of 2026-12-06' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md # [HEAD=0 EXPECT==1 @cd7b1e4]</automated>
    <automated>grep -c '^date: "2026-12-06"$' docs/adr/0018-qodana-profile-and-axon-framework-plugin.md # [HEAD=0 EXPECT==1 @cd7b1e4]</automated>
    <automated>grep -c 'claude-code-settings.properties' docs/tooling.md # [HEAD=0 EXPECT>=2 @cd7b1e4]</automated>
    <automated>grep -c 'config/json-schemas/claude-code-settings.json' REUSE.toml # [HEAD=0 EXPECT==1 @cd7b1e4]</automated>
    <automated>grep -c 'config/json-schemas/claude-code-settings.json' NOTICE # [HEAD=0 EXPECT>=1 @cd7b1e4]</automated>
    <automated>ls .planning/todos/completed | grep -c -x '2026-11-30-pin-the-claude-code-settings-schema-for-qodana.md' # [HEAD=0 EXPECT==1 @cd7b1e4]</automated>
    <automated>ls .planning/todos/pending | grep -c -x '2026-11-30-pin-the-claude-code-settings-schema-for-qodana.md' # [HEAD=1 EXPECT==0 @cd7b1e4]</automated>
    <automated>Final HEAD, in order: mise x -- ./gradlew :build-logic:check --console=plain; mise x -- ./gradlew build :koverVerify :checkCoverageTiers --console=plain; mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain; mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory checkQodanaProfile checkClaudeAskRules checkNotice --console=plain</automated>
    <automated>CI lint steps: mise x -- actionlint; mise x -- zizmor --no-progress .github/workflows .github/actions; git ls-files -z '*.sh' | xargs -0 -r mise x -- shellcheck; mise x -- editorconfig-checker; mise x -- reuse lint; git ls-files -z | xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude; git ls-files -z -- '*.md' | xargs -0 -r mise x -- vale --no-global --config .vale.ini; the renormalisation check of the lint job (temporary index, git add --renormalize ., git diff --cached --exit-code --stat); mise x -- renovate-config-validator --strict renovate.json5; docker compose config --quiet; git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' | xargs -0 -r -n1 bash</automated>
    <automated>scripts/qodana.sh # no argument, on the final committed HEAD; expect exit 0 and 0 problems</automated>
  </verify>
  <done>ADR-0018 records the decision as a dated amendment, and checkAdrs passes. The reader gate does not apply, and the SUMMARY says why. docs/tooling.md documents the copy, its update procedure and the reason there is no Renovate manager. REUSE and NOTICE cover the Apache-2.0 copy. The todo is completed. Every final-HEAD gate passes, and Qodana exits 0 with zero problems on the printed HEAD.</done>
</task>

</tasks>

<threat_model>
ASVS level 1; block on high (workflow.security_asvs_level, workflow.security_block_on).

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| SchemaStore → repository | The schema is third-party content; it enters only by a full-commit download whose checksum and blob id are verified and reviewed |
| Pull request content → `scripts/qodana.sh` | The pin, the copy and `.claude/settings.json` come from the analysed tree; the launcher validates them and never executes or downloads from their values |
| `.claude/settings.json` → Claude Code | The file carries the governance ask rules and hooks (ADR-0015); Claude Code must keep accepting it after the `$schema` change |
| Agent worktree → main checkout | Governed files reach the main checkout only through the merge, after the author confirms the governed diff (ADR-0015) |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-nzv-01 | Tampering | `config/json-schemas/claude-code-settings.json` | medium | mitigate | `scripts/qodana.sh` compares its SHA-256 with the pin before Docker starts (Task 2). The directory is governed (governance-approved label and ask rule), and Spotless, editorconfig-checker and typos never rewrite it (Tasks 1 and 2) |
| T-nzv-02 | Spoofing | Vendoring download | medium | mitigate | Download by full 40-character commit over HTTPS with `curl --fail --proto '=https'`, and verify the SHA-256, `git hash-object` and the GitHub contents-API blob id. The file is plain JSON Schema data with no external `$ref` (Task 1, step 2) |
| T-nzv-03 | Elevation of privilege | `.claude/settings.json` `$schema` | high | mitigate | Binary evidence that Claude Code declares `$schema` as an optional string and never writes the URL. Stop if it is stricter (Task 1, step 6), plus the author's human check of the hooks in a fresh session after merge |
| T-nzv-04 | Tampering | Pin values read by the launcher | medium | mitigate | `source` must match a fixed full-commit regex and `sha256` the hex pattern. A key must occur exactly once. Symbolic links are refused. Values are never executed or used to download (Task 2) |
| T-nzv-05 | Repudiation | Silent return to a remote `$schema` | low | mitigate | The launcher accepts only the proven `$schema` value (Task 2). `.claude/settings.json` stays governed |
| T-nzv-06 | Denial of service | A stale copy versus new Claude Code fields | low | accept | The gate then reports a field that Claude Code accepts. The documented update procedure fixes it (Task 3), and an exclusion is never the fix |
| T-nzv-07 | Information disclosure | Vendored schema | low | accept | Public data. No secrets are involved, and nothing is uploaded |
| T-nzv-SC | Tampering | npm/pip/cargo installs | high | accept | No package-manager install in this plan. The only external artifact is the schema, covered by T-nzv-02 |
</threat_model>

<verification>
- Task 1's runs A and B show that Qodana applies the vendored copy to `.claude/settings.json` and does not apply the
  remote schema.
- `bash scripts/test-qodana.sh` proves every refusal of the launcher stage and the intact case.
- The final HEAD passes `:build-logic:check`, `build :koverVerify :checkCoverageTiers`, both architecture suites,
  `spotlessCheck checkAdrs checkToolingInventory checkQodanaProfile checkClaudeAskRules checkNotice`, every CI lint
  step and `scripts/qodana.sh` with 0 problems.
- Governed files changed only through Edit or Write. The one byte for byte `cp` landed before
  `config/json-schemas/**` became governed. The orchestrator shows the governed diff to the author at merge.
</verification>

<success_criteria>
- `.claude/settings.json` is validated against a pinned, checksum-recorded copy in both the gate and the IDE, and no
  remote schema is fetched for it.
- A drifted copy or reference fails the required `qodana` job before analysis.
- ADR-0018 and `docs/tooling.md` record the decision, the evidence and the update procedure.
- The todo is completed, and every gate is green on the final HEAD.
</success_criteria>

<output>
Create `.planning/quick/261206-nzv-pin-the-claude-code-settings-schema-for-/261206-nzv-SUMMARY.md` when done
</output>
