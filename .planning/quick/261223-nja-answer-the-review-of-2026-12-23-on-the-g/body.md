## Fix PR

---

## Linked Issue

Closes #7037

---

## What was broken

With `claude_md_assembly.mode: link`, `generate-claude-md` writes `@` imports of the planning documents instead of their text, but in the default `.claude/CLAUDE.md` none of those imports loads. Each one is written as the path from the project root, such as `@.planning/codebase/STACK.md`, while Claude Code resolves an import from the directory of the file that holds it. So it looks for `.claude/.planning/...`, finds nothing, and the session starts without the project's documents.

## What this fix does

Each import is now the path from the instruction file to the document, so the default `.claude/CLAUDE.md` gets `@../.planning/codebase/STACK.md`, and Claude Code loads it. Existing files repair themselves: `--auto` regenerates a section that still holds the old import.

**What changes, in link mode only:**
- An instruction file in a subdirectory gets the path from its own directory. That covers the default file, the Copilot and Trae files, and any deeper `claude_md_path` or `--output`.
- When `.claude` is a symbolic link, the path starts from the directory the link points to, because that is where Claude Code resolves it from.
- A space in such a path is escaped, because Claude Code reads an unescaped space as the end of the import.
- `--auto` treats the old import of the same source as generated text, in LF and CRLF files. Hand edits are still kept.

**What stays as on `next`:** embed mode, a file at the project root, and an output outside the project, which keeps `@.planning/...`.

The rule is documented in the `claude_md_assembly.mode` row of `docs/CONFIGURATION.md` (also in its zh-CN and pt-BR translations) and in REQ-CMDPATH-06. The translated pages that still gave `./CLAUDE.md` as the default of `claude_md_path` now give `./.claude/CLAUDE.md`.

One existing test changes: the link-mode case of `tests/map-codebase-instruction-refresh.test.cjs` expected the old import in `.claude/CLAUDE.md` and now expects the new one.

Out of scope, as the triage says: making link mode the default (#6159), the content of embed mode (#7038) and `@` handling in agent files (#6921).

## Root cause

`buildSectionContent` in `src/profile-output.cts` wrote the document's path from the project root wherever the output file was, and the comparison under `--auto` repeated it. That was right when link mode was added in 2b494407e (#2484), because the default output was a root `CLAUDE.md`. The default moved to `.claude/CLAUDE.md` in 827011b86 (#1118), and the imports did not follow.

## Testing

### How I verified the fix

I checked it in three ways: regression tests that fail without the fix, Claude Code itself loading the generated file, and the full suite.

**Regression tests.** `tests/claude-md-path.test.cjs` gets 19 `#7037:` tests:
- 13 fail on the merge base with `next` and pass here:
  - where the file lands: the default path, nested, absolute and symlinked outputs, the Copilot file, a path with a space, and a property test over output locations;
  - link mode set for a single section;
  - an old import that `--auto` regenerates, in LF and CRLF files.
- 6 pass on both and pin what must not change: root files, outputs outside the project, embed mode, hand edits and the text written when a source document is missing.

The test file creates directory links, so it is also added to the tests that CI runs on Windows.

**Claude Code.** I generated the file in link mode and asked Claude Code 2.1.357 and 2.1.358 on macOS for a code word that only the project's own document holds:
- plain `.claude`: loads; with the old import in the same place: does not load;
- `.claude` linked to a directory inside the project: loads; at the head reviewed on 2026-12-23 it loaded a different file;
- `.claude` linked to a directory outside the project: loads.

With Claude Code I did not check Windows junctions, Linux or an interactive session.

**Suites at this head:**
- The five test files that cover the generated instruction file pass (214 tests), and so does `npm run lint:ci`.
- The full `npm test` in a `node:24` Linux container, run as five shards: 76,055 tests pass, none fail, 409 are skipped and 1 is marked todo.

### Regression test added?

- [x] Yes — added a test that would have caught this bug
- [ ] No — explain why: <!-- e.g., environment-specific, non-deterministic -->

### Platforms tested

- [x] macOS
- [ ] Windows (including backslash path handling)
- [x] Linux
- [ ] N/A (not platform-specific)

### Runtimes tested

- [x] Claude Code
- [ ] Antigravity
- [ ] OpenCode
- [x] Other: the instruction files of Copilot and Codex, as `gsd-tools` writes them (the runtimes themselves were not run)
- [ ] N/A (not runtime-specific)

---

## Self-test report

```json
{
  "schema": 1,
  "head_sha": "c32bbd7d2126160e3499d8bfc17ac1d33179d2fd",
  "tool": "npm-test",
  "failing_first": {
    "test": "tests/claude-md-path.test.cjs",
    "fails_on_base": true,
    "passes_on_head": true
  },
  "commands": [
    "npm run build:lib",
    "node --test tests/claude-md-path.test.cjs tests/map-codebase-instruction-refresh.test.cjs tests/claude-md.test.cjs tests/profile-output.test.cjs tests/profile-pipeline.test.cjs",
    "npm run lint:ci",
    "GSD_EMITTED_BASE=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 AUDIT_BASELINE_REF=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 npm test -- --shard 1/5",
    "GSD_EMITTED_BASE=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 AUDIT_BASELINE_REF=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 npm test -- --shard 2/5",
    "GSD_EMITTED_BASE=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 AUDIT_BASELINE_REF=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 npm test -- --shard 3/5",
    "GSD_EMITTED_BASE=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 AUDIT_BASELINE_REF=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 npm test -- --shard 4/5",
    "GSD_EMITTED_BASE=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 AUDIT_BASELINE_REF=2c12a2aa8e7b631f4368544e3575fad8d710ffe1 npm test -- --shard 5/5"
  ],
  "full_suite": {
    "command": "npm test, as shards 1/5 to 5/5",
    "result": "passed",
    "passed": 76055,
    "failed": 0
  },
  "environment": {
    "os": "Debian GNU/Linux 12 (bookworm), node:24 Docker image",
    "node": "v24.24.0"
  },
  "output_excerpt": "# tests 2727\n# suites 438\n# pass 2727\n# fail 0\n# cancelled 0\n# skipped 0\n# todo 0\n# duration_ms 129852.762799\nrun-tests: chunk 7/7 completed in 130531ms\nrun-tests: temp sweep after chunk 7/7 — removed 1 leaked entry"
}
```

---

## Checklist

- [x] Issue linked above with `Fixes #NNN` — **PR will be auto-closed if missing**
- [x] Linked issue has the `confirmed-bug` label
- [x] Fix is scoped to the reported bug — no unrelated changes included
- [x] Regression test added (or explained why not)
- [x] All existing tests pass (`npm test`)
- [x] `.changeset/` fragment added if this is a user-facing fix (`npm run changeset -- --type Fixed --pr <NNN> --body "..."`) — or `no-changelog` label applied
- [x] No unnecessary dependencies added

## Breaking changes

None

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
