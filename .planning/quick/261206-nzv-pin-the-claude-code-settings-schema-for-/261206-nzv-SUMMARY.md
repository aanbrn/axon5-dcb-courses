---
phase: quick-261206-nzv
plan: 01
subsystem: ci-qodana-governance
tags: [qodana, json-schema, claude-code, supply-chain, governance]
requires: []
provides:
  - "Vendored, checksum-pinned SchemaStore schema for .claude/settings.json"
  - "Launcher stage in scripts/qodana.sh that refuses a drifted copy, pin or $schema before Docker starts"
affects: [qodana-gate, claude-code-settings, governance-paths]
tech-stack:
  added: []
  patterns: ["vendored byte-for-byte copy with a pin file and a launcher checksum guard"]
key-files:
  created:
    - config/json-schemas/claude-code-settings.json
    - config/json-schemas/claude-code-settings.properties
    - scripts/test-qodana.sh
  modified:
    - .claude/settings.json
    - governance/governed-paths.txt
    - build-logic/src/main/kotlin/courses.root.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/FormattingFunctionalTest.kt
    - scripts/qodana.sh
    - _typos.toml
    - .editorconfig-checker.json
    - REUSE.toml
    - NOTICE
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/tooling.md
decisions:
  - "Attempt 1 (relative $schema ../config/json-schemas/claude-code-settings.json) works in Qodana; attempt 2 (.qodana/json-schemas.xml) was not needed"
  - "No Renovate manager tracks the copy; a documented update procedure replaces it"
metrics:
  duration: "about 1h 15m"
  completed: 2026-12-06
status: complete
actuals:
  tokens: 66000
  tasks: 3
  commits: 4
plan_head_before: 19b706ee0bcf12afefc327d01d1513d3c5c8a377
plan_head_after: 89c7f0c3d436042415c00b64fa3b0c9de8a4bc49
---

# Phase quick-261206-nzv Plan 01: Pin the Claude Code settings schema Summary

Qodana and IntelliJ IDEA now validate `.claude/settings.json` against a vendored, SHA-256-pinned copy of the SchemaStore
schema (commit 5e3e9063) through a relative `$schema`, and `scripts/qodana.sh` refuses a drifted copy, pin or reference
before Docker starts.

## What was built

- **Task 1 (tracer), f4bd16b.** `config/json-schemas/claude-code-settings.json` is a byte-for-byte copy of
  `src/schemas/json/claude-code-settings.json` at SchemaStore commit
  `5e3e9063eb6dc7aec2bbe2cbbf851533610af7b7` (2026-11-28T14:26:56Z; still the newest commit for that path on 2026-12-06,
  so the plan's pin stood). SHA-256 `1fb7d572...b6693d`, git blob `38a553ba...f5be49` (matches the GitHub contents API),
  234064 bytes, draft-07, no external `$ref`. It was placed with one `cp` before the directory became governed. The
  `$schema` of `.claude/settings.json` is now `../config/json-schemas/claude-code-settings.json`;
  `config/json-schemas/**` is governed with one `Edit(/config/json-schemas/**)` ask rule; Spotless excludes exactly the
  copy, proven by a new functional test (the sibling file is still formatted).
- **Task 2, 2980b3a.** `claude-code-settings.properties` pins `source` (full-commit raw URL) and `sha256`.
  `scripts/qodana.sh` has a schema stage before the entry-point stage. It refuses non-regular files and symbolic links, a
  `source` that is not a SchemaStore full-commit raw URL, a malformed, missing or repeated pin key, a SHA-256 mismatch
  (printing both values) and any `$schema` other than the proven relative path. `pin_value` now takes the file as an
  argument. `scripts/test-qodana.sh` has 30 assertions over 13 cases plus the intact case, with no Docker or network;
  it failed 13 assertions against the unchanged launcher first (RED), then passed (GREEN). typos and
  editorconfig-checker exclude exactly the copy.
- **Task 3, 8a4b412 and 89c7f0c.** ADR-0018 carries the "Pinned Claude Code settings schema" amendment of 2026-12-06 and
  its front-matter date moved to 2026-12-06. `docs/tooling.md` has an inventory row, a Qodana bullet for the mechanism and
  one for the update procedure, and a note in Tracked Claude Code files. `REUSE.toml` resolves the copy to Apache-2.0
  with the SchemaStore copyright, and `NOTICE` carries the attribution. The todo moved to `.planning/todos/completed/`
  with `query todo.complete` (run through the main installation's `gsd-tools.cjs` with `--cwd` at the worktree).

## Proof of the mechanism (Qodana, attempt 1)

Both runs analysed `git archive` exports of f4bd16b under `$HOME/.cache/axon5-dcb-courses/nzv-proof/`, with the default
warm `QODANA_WORK_DIR`. Run B used the exported tree's own launcher (the Task 1 launcher, which has no pin stage yet).

- **Run A (copy is used).** `onFailure` deleted from `."$defs".hookCommand.anyOf[0].properties` of the copy (the schema uses
  `$defs`, not `definitions`). Exit 255, eight results, all `JsonSchemaCompliance` in `.claude/settings.json`
  (`Property 'onFailure' is not allowed`, `Property 'args' is not allowed`, `Property 'command' is not allowed`, ...):
  the 2026-11-30 failure reproduced. The remote schema has `onFailure`, so only the copy can produce them.
- **Run B (remote is not used).** String property `qodanaProof` added to the same branch of the copy and set on
  `.hooks.PreToolUse[0].hooks[0]`. Exit 0, zero results; the copied `effective.profile.xml` has
  `JsonSchemaCompliance enabled="true" level="WARNING"`. The remote command branch forbids extra properties.
- Files kept in `$HOME/.cache/axon5-dcb-courses/nzv-proof/`: `run-a.log`, `run-b.log`, `final.log`,
  `results-a/`, `results-b/` (SARIF and effective profile), `results-final/`.

## Claude Code evidence (T-nzv-03)

Installed binary `/opt/homebrew/Caskroom/claude-code@latest/2.1.337/claude` (412399232 bytes), searched with
`python3 -I`:

- The description text `JSON Schema reference for Claude Code settings` occurs twice. The settings reader declares
  `$schema:()=>n().optional().describe("JSON Schema reference for Claude Code settings")` followed directly by
  `apiKeyHelper:()=>n().optional().describe("Path to a script that outputs ...")`: the same optional string factory.
- The strings `claude-code-settings.json` and `json.schemastore.org` occur zero times in the binary, so it never
  references or writes back the URL.

## Verification

Final HEAD is `89c7f0c3d436042415c00b64fa3b0c9de8a4bc49`, working tree clean.

- `mise x -- ./gradlew :build-logic:check --console=plain` on 89c7f0c: BUILD SUCCESSFUL (2m 45s; the TestKit suite ran).
  Earlier on f4bd16b: BUILD SUCCESSFUL (3m 35s).
- `mise x -- ./gradlew build :koverVerify :checkCoverageTiers --console=plain` on 89c7f0c: BUILD SUCCESSFUL (nearly all
  tasks up to date or cached from the f4bd16b run, where `build :architecture-rules:architectureTest
  :code-rules:architectureTest checkClaudeAskRules` was BUILD SUCCESSFUL in 2m 8s with Docker).
- `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` on 89c7f0c:
  BUILD SUCCESSFUL.
- `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory checkQodanaProfile checkClaudeAskRules checkNotice
  --console=plain` on 89c7f0c: BUILD SUCCESSFUL.
- CI lint steps on 89c7f0c: `actionlint` 0 findings; `zizmor --no-progress .github/workflows .github/actions` no
  findings; `shellcheck` over every tracked `*.sh` clean; `editorconfig-checker` clean; `reuse lint` compliant;
  `typos --isolated --config _typos.toml --force-exclude` over `git ls-files` clean; `vale --no-global --config .vale.ini`
  over every tracked Markdown file clean; the renormalisation check (temporary index, `git add --renormalize .`,
  `git diff --cached --exit-code --stat HEAD`) exit 0; `renovate-config-validator --strict renovate.json5` validated
  (the local `re2` native module is missing and Renovate falls back to RegExp with a warning; CI is unaffected);
  `docker compose config --quiet` exit 0; every `scripts/test-*.sh` and `scripts/*/test-*.sh` exit 0, including
  `bash scripts/test-qodana.sh` (30 passed, 0 failed).
- `scripts/qodana.sh` (no argument) on 89c7f0c: exit 0, 0 problems, printed `analysing the committed HEAD 89c7f0c`.
- Per-commit pre-commit hooks (format, gitleaks, reuse, typos, vale, shellcheck where staged) passed for all four commits.

ADR reader gate: not applicable, ADR-0018 has no `### Coming from aggregates` subsection, which is all that
`scripts/adr/reader-test.sh` and `scripts/adr/shape-check.sh` cover.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Plan inaccuracy] Schema path uses `$defs`**
- **Found during:** Task 1, run A preparation
- **Issue:** The plan named `.definitions.hookCommand.anyOf[0].properties`; the vendored schema keeps its definitions
  under `$defs`.
- **Fix:** Used `."$defs".hookCommand.anyOf[0].properties` for both proof trees. No effect on the proof.

**2. [Rule 3 - Blocking] Task 1 launcher for run B**
- **Issue:** Run B was due on the Task 1 commit, but the Task 2 launcher in the worktree requires a pin that the f4bd16b
  export lacks.
- **Fix:** Ran the exported tree's own `scripts/qodana.sh` (the Task 1 version). That is the same instrument as run A.

**3. [Rule 1 - Bug] shellcheck SC2016 on the first stage draft**
- **Issue:** Single-quoted `\$schema` patterns raised SC2016 (info) in `qodana.sh` and `test-qodana.sh`.
- **Fix:** Rewrote the patterns as `[$]schema` and a double-quoted `"\$schema"`; no suppression directive.

**4. [Rule 3 - Blocking] Vale spelling of "datasource"**
- **Fix:** Wrote "data source" in the ADR and the tooling guide; no vocabulary change.

**5. Table width.** A long first cell in the tooling inventory made Prettier re-pad the whole table (128 changed lines).
The row now fits the existing column widths (`Claude Code settings schema (config/json-schemas)`, version source
`claude-code-settings.properties`), keeping the tooling.md diff at 24 lines.

### Process notes

- The plan commit ledger (`gsd-plan-head-before-*` in the git dir) could not be written: the sandbox refuses writes to
  the shared git directory from an agent worktree. `plan_head_before` is the known worktree base 19b706e, and
  `commits: 4` is `git rev-list --count 19b706e..HEAD`.
- One attempted `sed -i` on `scripts/qodana.sh` was denied by the auto-mode classifier (governed path, not an approved
  shell write); the same edit was then made with the Edit tool, as the plan requires.

## Authentication gates

None.

## Known Stubs

None.

## Threat Flags

None. The only new surface is the vendored schema (T-nzv-01, T-nzv-02 mitigated as planned) and the launcher stage
(T-nzv-04, T-nzv-05 mitigated as planned).

## Open items for the author

- Human check 1: a fresh Claude Code session in the merged main checkout shows no settings error, and `/hooks` lists both
  PreToolUse governance hooks (T-nzv-03).
- Human check 2: in IntelliJ IDEA 2026.3 the status-bar JSON schema widget for `.claude/settings.json` names the local
  copy, and navigating from the `$schema` value opens it.
- Governed files changed by this branch (the merge hook will list them): `.claude/settings.json`,
  `governance/governed-paths.txt`, `build-logic/src/main/kotlin/courses.root.gradle.kts`, `scripts/qodana.sh`,
  `_typos.toml`, `.editorconfig-checker.json`, `REUSE.toml`, `config/json-schemas/**`.
- The `cp` of the verified schema into `config/json-schemas/` was the only shell write to a path that became governed in
  the same change, as approved.

## Self-Check: PASSED

- FOUND: config/json-schemas/claude-code-settings.json, config/json-schemas/claude-code-settings.properties,
  scripts/test-qodana.sh, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md (amendment present).
- FOUND commits: f4bd16b, 2980b3a, 8a4b412, 89c7f0c (all ancestors of HEAD).
