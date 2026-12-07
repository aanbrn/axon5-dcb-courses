---
id: "UP-0027"
product: "gsd"
product-version: "1.24.0"
status: "open"
workaround: false
upstream: []
reported: null
updated: "2026-12-07"
---

# UP-0027: `/gsd-map-codebase` never regenerates the project instruction file, so the Stack, Conventions and Architecture sections keep the fallback text that `/gsd-new-project` wrote

## Symptom

A user runs `/gsd-new-project` on a project that has no codebase map yet, and later `/gsd-map-codebase`. The first command
writes the project instruction file (`.claude/CLAUDE.md` for Claude Code) with a section for the technology stack, one
for conventions and one for architecture. No codebase document exists at that time, so each section holds fallback text:

```text
Technology stack not yet documented. Will populate after codebase mapping or first phase.
Conventions not yet established. Will populate as patterns emerge during development.
Architecture not yet mapped. Follow existing patterns found in the codebase.
```

The stack text promises that the section will be populated after codebase mapping. The second command writes the seven
documents under `.planning/codebase/` and commits them, but it does not touch the instruction file, so the three
sections keep the fallback text for good, whatever the documents say. Nothing else in the workflows refreshes them
either (section Root cause). The related enhancement #6159, approved by a maintainer, takes the refresh for granted: it
calls `gsd-tools generate-claude-md` the command "run by `/gsd-new-project` and `/gsd-map-codebase`" (quoted in full in
Prior reports).

Found on 2026-12-05 while a regeneration of this repository's `.claude/CLAUDE.md` was previewed in a scratch copy, and
reproduced on 2026-12-07 along the real calls of the two workflows (see Minimal reproduction). This repository shows the
defect itself, read with single git commands on 2026-12-07:

- `.planning/codebase/CONVENTIONS.md` and `.planning/codebase/ARCHITECTURE.md` first appeared in commit `d383b1c`
  (2026-12-06), the only commit that touched either file.
- `.claude/CLAUDE.md` still holds "Conventions not yet established. Will populate as patterns emerge during development."
  (line 266) and "Architecture not yet mapped. Follow existing patterns found in the codebase." (line 273). Both lines
  arrived in commit `2717e34` (2026-11-22), and `git log -S` on each line shows that no later commit changed them. The
  commit of the map did not touch the file.
- Its Technology Stack section carries the marker `source:research/STACK.md` and arrived in the same commit `2717e34`,
  so it shows the research document of the project start and not the mapped `.planning/codebase/STACK.md`.

GSD 1.24.0 is both the version `governance/gsd-version` pins and the latest release on 2026-12-07 (npm `latest`). The
reproduction used the published 1.24.0 package, whose `profile-output.cjs` is byte-identical to the installed copy (same
sha256). The same scenario behaves identically on upstream `next`, the default branch, at commit
`b9c2760a30b378f0d91598ff5b1766e57d2e7d79` (`b9c2760a30` below), read on 2026-12-07.

Impact on this repository: the managed Conventions and Architecture sections tell every agent session that conventions
and architecture are undocumented, although the committed codebase map documents both, and the Stack section is the
pre-mapping research. The product `gsd` has no pinned key that the dependency-update advisory compares, so the advisory
never shows this record.

## Minimal reproduction

Run on 2026-12-07 with `gsd-core/bin/gsd-tools.cjs` of the unpacked 1.24.0 package (`<package>`), in fresh temporary
git repositories (`<project>`) with the local identity `Demo`, `demo@example.invalid`. Every call is `node
<package>/gsd-core/bin/gsd-tools.cjs <verb>`, which is what `gsd_run <verb>` runs: the launcher of the workflows ends in
`node "$GSD_TOOLS" "$@"`, and the `gsd-tools` bin of the package points at the same file (`package.json` of 1.24.0). The
GSD installer and `npx` were not run, and nothing ran in the repository checkout.

1. Create `.planning/PROJECT.md` with the heading `# Demo Project` and a `## What This Is` section of one sentence. There
   is no `.planning/codebase/`, no `.planning/research/` and no `.planning/config.json`. `new-project.md` writes no
   `claude_md_path` or `claude_md_assembly` key, so the defaults apply (embed mode, `.claude/CLAUDE.md`).
2. The call of `/gsd-new-project` (steps 1 and 8 of `gsd-core/workflows/new-project.md`): first
   `query project-instruction-file --runtime claude`, which prints `.claude/CLAUDE.md`, then
   `query generate-claude-md --output .claude/CLAUDE.md`. It reports:

   ```text
   {
     "claude_md_path": "<project>/.claude/CLAUDE.md",
     "action": "created",
     "sections_generated": [
       "project",
       "workflow"
     ],
     "sections_fallback": [
       "stack",
       "conventions",
       "architecture",
       "skills"
     ],
     "sections_skipped": [],
     "sections_total": 6,
     "profile_status": "placeholder_added",
     "message": "Generated 2/6 sections. Fallback: stack, conventions, architecture, skills. Run /gsd-profile-user to unlock Developer Profile."
   }
   ```

   The sha256 of the file is `eeaf2627e2b9e6747f9193718dc5c4506ad4323bab3cf8919e6b1be276d018a2`, and
   `grep -n -E 'not yet documented|not yet established|not yet mapped' .claude/CLAUDE.md` finds the three fallback lines
   (14, 21 and 28). The workflow commits the file together with the roadmap files; the run used
   `query commit "docs: create roadmap (1 phases)" --files .planning/PROJECT.md .claude/CLAUDE.md`, which committed.

3. The remaining steps of `/gsd-map-codebase` (`gsd-core/workflows/map-codebase.md`), after the mappers wrote the seven
   documents `STACK.md`, `INTEGRATIONS.md`, `ARCHITECTURE.md`, `STRUCTURE.md`, `CONVENTIONS.md`, `TESTING.md` and
   `CONCERNS.md` under `.planning/codebase/` (here a heading, an analysis date, a `## Overview` heading and one bullet
   each, for example `- Classes use PascalCase.` in `CONVENTIONS.md`): `stamp-codebase-map`, which reported all seven
   documents as `stamped` and `"failed": []` at the commit of step 2; the secrets scan of the step `scan_for_secrets`
   (`SECRETS_FOUND=false`); and `query commit "docs: map existing codebase" --files .planning/codebase/*.md`, which
   committed. No step names the instruction file. Afterwards the sha256 of `.claude/CLAUDE.md` is still
   `eeaf2627e2b9e6747f9193718dc5c4506ad4323bab3cf8919e6b1be276d018a2` and the same `grep` still finds lines 14, 21 and 28.
4. In a copy of the project after step 3, a plain `query generate-claude-md --output .claude/CLAUDE.md` fills the sections
   from the documents (`"message": "Generated 5/6 sections. Fallback: skills."`). The Conventions section then reads:

   ```text
   <!-- GSD:conventions-start source:CONVENTIONS.md -->

   ## Conventions

   ## Overview

   - Classes use PascalCase.
   <!-- GSD:conventions-end -->
   ```

   In another copy, `--auto` skips all three, because the fallback text counts as an edit
   (section Workaround):

   ```text
   "message": "Generated 2/6 sections. Fallback: skills. Skipped (manually edited): stack, conventions, architecture."
   ```

5. Link mode, with `.planning/config.json` holding `{"claude_md_assembly": {"mode": "link"}}` before step 2, which is the
   default that #6159 asks for. After step 2 the project section holds the import `@.planning/PROJECT.md`, and the three
   sections hold the same fallback text, not an `@` import. After step 3 they still do (same sha256 before and after,
   `grep` finds lines 12, 19 and 26). A plain run after step 3 then writes the imports `@.planning/codebase/STACK.md`,
   `@.planning/codebase/CONVENTIONS.md` and `@.planning/codebase/ARCHITECTURE.md`. So link mode writes fallback text
   when the source document is missing and does not avoid the defect.
6. A project whose `/gsd-new-project` ran the research step has `.planning/research/STACK.md` at step 2, and the Stack
   section embeds it (`source:research/STACK.md`, message `Generated 3/6 sections. Fallback: conventions, architecture,
skills.` at the start of the message). After `.planning/codebase/STACK.md` is added, which takes precedence over the research document, `--auto`
   reports `Skipped (manually edited): stack.` and the section keeps the research text. This is how the Stack section of
   this repository came about.
7. The same on upstream `next` at `b9c2760a30` (a detached worktree of a clone, built with `npm ci --ignore-scripts` and
   `npm run build:lib`, which needed no install script), running its `gsd-core/bin/gsd-tools.cjs` through steps 1 to 6 in
   fresh projects. Every result matches 1.24.0: the sha256 of `.claude/CLAUDE.md` after step 2 and after step 3 is
   `eeaf2627e2b9e6747f9193718dc5c4506ad4323bab3cf8919e6b1be276d018a2` (the same file, byte for byte, as on 1.24.0), the
   `grep` finds lines 14, 21 and 28 after both steps, a plain run reports `Generated 5/6 sections. Fallback: skills.`,
   `--auto` reports `Skipped (manually edited): stack, conventions, architecture.`, link mode keeps the fallback text
   (`3662dadf47c097115ce4172b2b38f21ecc40c3b0a970e883ed653aff04f6fee2` before and after step 3) until a plain run writes
   the three imports, and the research variant ends with `Skipped (manually edited): stack.` and the research text.
8. The open pull request #7103 (head `9b8d3817b0`, base `next`) changes the `--auto` result. Built the same way in a
   detached worktree at its head commit, in a fresh project after steps 1 to 3 (the same sha256 before the run), `--auto`
   regenerates all three sections from the documents (`"sections_skipped": []`, message
   `Generated 5/6 sections. Fallback: skills.`). After one bullet, `- Methods use camelCase.`, was added by hand to the
   Conventions section, a second `--auto` run skips exactly that section and keeps the bullet:

   ```text
   "message": "Generated 4/6 sections. Fallback: skills. Skipped (manually edited): conventions."
   ```

## Root cause

Entry points, searched in the whole 1.24.0 package (`agents`, `bin`, `commands`, `gsd-core`, `hooks`, `skills`,
`scripts`) for `generate-claude-md`, `generateClaudeMd`, `cmdGenerateClaudeMd`, `project-instruction-file`,
`INSTRUCTION_FILE`, `claude_md_path` and the section markers `GSD:stack`, `GSD:conventions` and `GSD:architecture`:

- The only workflow call is line 1156 of `gsd-core/workflows/new-project.md`, `gsd_run query generate-claude-md --output
"$INSTRUCTION_FILE"` (no `--auto`), under the heading "Generate or refresh project instruction file before final
  commit" (line 1153), and the file is committed at line 1164. `INSTRUCTION_FILE` is set at line 96 from
  `gsd_run query project-instruction-file --runtime "$RUNTIME"`. `/gsd-new-project --auto` reaches the same call: its
  `--auto` branches skip the questions, the research decision and the roadmap approval, and hand over to
  `/gsd:discuss-phase 1 --auto` at the end (lines 113, 133, 197, 304, 717, 839, 975, 1102 and 1188 to 1194).
  The call sits in step 8, after the optional research step 6 and before any later `/gsd-map-codebase`. When the codebase
  is mapped first, which the brownfield offer of step 2 recommends (`steps/codebase-map-offer.md`: "Map codebase first"),
  the call finds the documents and fills the sections.
- `gsd-core/workflows/map-codebase.md` ends with the steps `verify_output` (line 354), `stamp_codebase_map` (371, the
  `stamp-codebase-map` call at 375), `scan_for_secrets` (405), `commit_codebase_map` (440, line 444 commits only
  `.planning/codebase/*.md`) and `offer_next` (450), and its next-step text names `/gsd:new-project`. It does not mention
  the instruction file, `generate-claude-md` or `INSTRUCTION_FILE`.
- `gsd-core/workflows/profile-user.md` (lines 376 and 384) calls `generate-claude-profile`, which writes only the
  `GSD:profile` section (`profile-output.cjs` lines 978 to 1000). `spike-wrap-up.md` (line 212) and `sketch-wrap-up.md`
  (line 218) append one routing line to the project `CLAUDE.md`. No other file under `gsd-core/workflows/` (109 entries,
  among them `execute-phase`, `plan-phase`, `transition`, `complete-milestone`, `new-milestone`, `update`, `docs-update`,
  `onboard` and `ingest-docs`), no command, agent or hook calls `generate-claude-md` or writes the Stack, Conventions
  or Architecture sections.
- The other hits in `bin` are not callers: the registries `cli-surface.cjs` (lines 134 and 403), `command-aliases.cjs`
  (794) and `capability-registry.cjs` (3532, 8502), the router `profile-pipeline-command-router.cjs`
  (`routeGenerateClaudeMd`, lines 163 to 171), the launcher `gsd-tools.cjs` (1487 to 1500, 5421) and the defaults
  `config-defaults.manifest.json` and `config.cjs` (default `./.claude/CLAUDE.md`). The file `profile-output-probe.cjs`
  repeats the generator and nothing in the package requires it.

The generator, `gsd-core/bin/lib/profile-output.cjs` of 1.24.0: `buildClaudeMdFallbacks` (lines 191 to 199, the three
texts at 194 to 196), `generateStackSection` (337 to 372, source `.planning/codebase/STACK.md`, then
`.planning/research/STACK.md`, then the fallback at line 350), `generateConventionsSection` (374, fallback at 379),
`generateArchitectureSection` (395, fallback at 400), `buildSectionContent` (1086 to 1092, which writes the `@` import
only when the generator has a source and no fallback) and `cmdGenerateClaudeMd` (1007). The command reads the documents
again on every run, so it would fill the sections, as the plain run of step 4 shows.

So the defect is the missing call. Only `/gsd-new-project` runs `generate-claude-md`, once, at the end of project
initialisation, and when no codebase document exists it writes fallback text that says mapping will populate it.
`/gsd-map-codebase` writes the documents the sections are built from and never regenerates the file, and no later
command does. The statement of #6159 that `/gsd-map-codebase` runs the command holds for neither workflow text nor
history, and the fallback text promises a population that nothing performs.

Source in TypeScript, `src/profile-output.cts`. At the v1.24.0 commit `9302bb79b05978f2f061cbaf0cfe4e9929dac960`:
`buildClaudeMdFallbacks` from line 274 (the three texts at 277 to 279), `generateStackSection` 421 (fallback at 434),
`generateConventionsSection` 452 (457), `generateArchitectureSection` 469 (474), `buildSectionContent` 1203 to 1209,
`cmdGenerateClaudeMd` 1121 and the `--auto` branch from 1257
([permalink](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L274-L279)).
On `next` at `b9c2760a30b378f0d91598ff5b1766e57d2e7d79` (read on 2026-12-07; the functions take a project context `ctx`
instead of `cwd`, so the lines move by 1 to 15): `buildClaudeMdFallbacks` from line 275 (texts at 278 to 280),
`generateStackSection` 423 (fallback at 437), `generateConventionsSection` 455 (461), `generateArchitectureSection` 473
(479), `buildSectionContent` 1218 to 1224, `cmdGenerateClaudeMd` 1134 and the `--auto` branch from 1272.

The search of `next` for callers, over `agents`, `commands`, `hooks`, `gsd-core/workflows`, `gsd-core/references`,
`gsd-core/templates`, `skills`, `src`, `bin`, `scripts`, `docs` and `capabilities`, gives the same picture as the
package. The only workflow call is line 1156 of `gsd-core/workflows/new-project.md` (`INSTRUCTION_FILE` at line 96), the
other hits are registries and documentation (`src/cli-surface.cts`, `src/command-aliases.cts`,
`src/runtime-name-policy.cts`, `docs/CLI-SURFACE-MANIFEST.json`, `docs/CLI-TOOLS.md`,
`capabilities/profile-pipeline/capability.json`), and `src/profile-output.cts` is the only file with the section
markers. `gsd-core/workflows/map-codebase.md` has the same steps (`verify_output` 354, `stamp_codebase_map` 371,
`scan_for_secrets` 405, `commit_codebase_map` 440, `offer_next` 450), `commands/gsd/map-codebase.md` names no instruction
file, and a search of the documentation (outside the changelog, the research notes and the ADRs) for a statement that mapping
fills or refreshes the instruction file (the phrases "populate after", "after mapping" and any line that names both
`map-codebase` and `CLAUDE.md` or the instruction file) found none. Only `profile-user.md` calls `generate-claude-profile`. The tests that mention `generate-claude-md`
(`tests/claude-md.test.cjs`, `tests/claude-md-path.test.cjs`, `tests/profile-output.test.cjs`,
`tests/project-instruction-file-parity.test.cjs` and a helper) do not mention `map-codebase`.

History in a detached worktree of `next`, each with `git log -S`:

```text
git log --oneline -S 'generate-claude-md' -- '*map-codebase.md'
(no output)
git log --format='%h %ad %s' --date=short -S 'generate-claude-md' -- '*new-project.md'
f5167a5ca 2026-03-17 feat(claude-md): add workflow enforcement guidance
git log --format='%h %ad %s' --date=short -S 'Will populate after codebase mapping'
a27cb6b2f 2026-09-08 enhance(#4139): Phase 6 — the lazily-read remainder and the artifact templates (#4540)
11918dcc3 2026-05-25 chore(#191): retire sdk package seam
c5b144552 2026-04-20 feat(sdk): golden parity harness and query handler CJS alignment (#2302 Track A) (#2341)
4cf6c04a3 2026-03-16 feat: add developer profiling pipeline (#1084)
```

So `/gsd-map-codebase` never ran `generate-claude-md` in the history of any path that ends in `map-codebase.md` (the same
search over every path that contains `map-codebase` is empty too), `/gsd-new-project` first mentions it on 2026-03-17, and
the fallback text first appears in the profiling pipeline commit of 2026-03-16, the commit that the triage of #7040
names as the origin of `detectManualEdit`.

## Workaround

None in code. By the author's decision of 2026-12-05, the managed Technology Stack, Conventions and Architecture sections
of `.claude/CLAUDE.md` stay as they are. A plain run of `generate-claude-md` would fill them from the documents, and it
would also overwrite a section that was edited by hand. A run with `--auto` would skip them, because the fallback text
counts as an edit; that belongs to [UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md), whose issue #7040 asks for
the fix and is triaged as a confirmed bug. A refresh from `/gsd-map-codebase` that keeps hand edits would use `--auto`
and so depends on that fix. The open pull request #7103 proposes it, and the probe of 2026-12-07 (step 8 of the
reproduction) shows that with its head commit `--auto` regenerates the three sections from the documents and still skips
a section edited by hand. Until #7040 is fixed, a plain run is the only way to fill them, with the loss of hand edits in
managed sections. No file carries a marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moves to `reported` when the issue is posted and to
`fixed-upstream` when a GSD release refreshes the sections after mapping or stops promising it.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. After step 3 the instruction file must
reflect `.planning/codebase/`: the Stack, Conventions and Architecture sections hold the content of the mapped documents
(or, if the maintainers choose to stop promising it, the fallback text no longer says that mapping will populate it).

## Prior reports

Search of 2026-12-07, GET requests only (`gh search`, `gh issue view`, `gh pr view` and `gh api` GraphQL queries), over
the issues, pull requests in every state and Discussions of `open-gsd/gsd-core`. The upstream README links a Discord
server, which needs an account and was not searched.

Issues, in every state, with `gh search issues --repo open-gsd/gsd-core --include-prs=false --limit 100`: 0 hits for each
of `map-codebase CLAUDE.md`, `refresh CLAUDE.md`, `CLAUDE.md stale`, `regenerate CLAUDE.md`,
`generate-claude-md map-codebase`, `CLAUDE.md not updated`, `CLAUDE.md codebase map`,
`Will populate after codebase mapping`, `Will populate as patterns emerge`, `Architecture not yet mapped`, `claude_md`,
`map-codebase generate` and `instruction file map-codebase`; 1 hit for `not yet documented` (#2101, closed, a runtime
migration) and 1 for `CLAUDE.md sections` (#6339, open, a correction-ladder chore). The query `map-codebase CLAUDE.md` found
nothing although #6159 holds both terms, so the multi-term queries alone are not conclusive. Supplementary scans with
`--limit 1000`: `map-codebase` (141 issues), `CLAUDE.md` (104) and `instruction file` (48), each read by title, and the
bodies of the first two read for the other topic. Only #6159 puts `map-codebase` and `CLAUDE.md` together, and no
issue reports or proposes that `/gsd-map-codebase` or a later command refreshes the instruction file. The exact phrase
`"generate-claude-md"` found 13 issues (#6159, #7037, #7038, #7039, #7040, #5167, #6787, #5036, #1098, #2565, #1529,
#3538 and #2430) and 9 pull requests (#7103, #7075, #5110, #1118, #1574, #2659, #5281, #296 and #5486). The bodies and
comments of 12 of the issues (all but #6787) and 6 of the pull requests (#7103, #7075, #5110, #1118, #1574 and #2659)
were searched for `map-codebase`, and only #6159 mentions it.

Pull requests in every state, with `gh search prs --repo open-gsd/gsd-core --limit 100`: 0 hits for each of
`map-codebase CLAUDE.md`, `generate-claude-md map-codebase`, `regenerate CLAUDE.md`, `refresh CLAUDE.md`,
`map-codebase generate` and `Will populate after codebase mapping`. The open pull requests that match `map-codebase`
(`--state open`, 22 hits) are about other topics; the only one about `generate-claude-md` is #7103.

Discussions, through `gh api graphql` with `search(query: "repo:open-gsd/gsd-core <query>", type: DISCUSSION, first: 50)`:
0 hits for each of the thirteen queries above that found no issue and for `CLAUDE.md sections`; 2 hits for
`not yet documented` (#3759 and #119, both unrelated). Supplementary: `map-codebase` found 3
(#276, #347 and #2937, none about the instruction file), `CLAUDE.md` 2 (#5294 and #2298) and `generate-claude-md` 6
(#2298, #742, #2749, #2937, #655 and #2921), none about this defect.

The sentence of #6159 on `/gsd-map-codebase`, read with `gh issue view 6159 --repo open-gsd/gsd-core` on 2026-12-07
(open, labels `enhancement` and `approved-enhancement`), under "What existing feature or behavior does this improve?":

> `gsd-tools generate-claude-md` (`cmdGenerateClaudeMd` in `src/profile-output.cts`), run by `/gsd-new-project` and `/gsd-map-codebase`, and the instruction file it writes (`.claude/CLAUDE.md` by default).

Its "Scope of changes" lists "`gsd-core/workflows/new-project.md` and `map-codebase.md` only if they describe the
output". The single maintainer comment of 2026-11-13 approves the default change to `link` for `stack`, `conventions`
and `architecture`. Neither text puts a refresh after mapping into the scope of the issue.

Result: no duplicate. Related reports:

- [#6159](https://github.com/open-gsd/gsd-core/issues/6159), open, approved: states that `/gsd-map-codebase` runs
  `generate-claude-md` and changes the default mode for three sections. It does not report or propose a refresh, so it
  is a premise and not a duplicate. In link mode the defect remains (step 5 of the reproduction).
- [#7040](https://github.com/open-gsd/gsd-core/issues/7040), open, confirmed bug (UP-0025): `--auto` treats an unedited
  section, and a section that still holds the fallback text once its source exists, as manually edited. A refresh with
  `--auto` depends on its fix, and the open pull request
  [#7103](https://github.com/open-gsd/gsd-core/pull/7103) proposes it.
- [#7093](https://github.com/open-gsd/gsd-core/issues/7093), open, `needs-triage`: asks whether `gsd-workspace` should
  generate an instruction file at the workspace root. It concerns workspace creation, not a refresh after mapping.
- [#1098](https://github.com/open-gsd/gsd-core/issues/1098), closed, fixed by pull request #1118: guarded hand-written
  instruction files against overwrites and moved the default output file to `.claude/CLAUDE.md`. It did not add a call
  to `/gsd-map-codebase`.

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`), posted through
`https://github.com/open-gsd/gsd-core/issues/new?template=bug_report.yml` by pasting each block field into the field of
the same label. The footer closes `Additional context`, and the form appends the Privacy Checklist after it.

Status on 2026-12-07: drafted, not published; the findings of independent review 1 are being applied.

Author decisions of 2026-12-07: the Bug Report form stays. The line before the footer offers a pull request for the
option a maintainer picks, as the drafts of the four earlier GSD reports (UP-0022 to UP-0025) end with an offer, and the
pull request itself follows only after maintainers answer, along the pull request steps of ADR-0013. The issue is posted
once the author approves the text, without waiting for #7103, and the draft states the dependency on #7040 and #7103
neutrally.

The record's own reasons and facts, not the author's statements: the Bug Report form fits because the contribution
types of `CONTRIBUTING.md` define a fix as correcting something that is "broken, crashes, produces wrong output, or
behaves contrary to documented behavior", and the generated fallback text itself promises "Will populate after codebase
mapping or first phase." while nothing populates it. The Enhancement form says it improves something that "already
exists" and asks the reporter to confirm that the thing "actually exists and works today", and the Feature Request form
is for something new, such as a command or workflow; a maintainer could still read the report as an enhancement and
relabel it. The Chore and Docs forms do not fit: the behaviour is user-facing, and the cause is a missing call, not
wording. The smallest option of the draft, Stack fallback text that does not promise a refresh, does not depend on
#7040.

Title: bug(map-codebase): `/gsd-map-codebase` never regenerates the instruction file, so the Stack, Conventions and Architecture sections keep the fallback text that says mapping will populate them

Form fields outside the block:

- Pre-submission checklist ticked: `I have searched existing issues and this bug has not already been reported`
- GSD Version: `1.24.0`
- Runtime: `Claude Code`
- Operating System: `macOS`
- Node.js Version: `v24.20.0`
- Shell: `/bin/zsh`
- Installation Method: `npx @opengsd/gsd-core@latest (fresh run)`
- How often does this happen?: `Every time (100% reproducible)`
- Impact: `Moderate — Feature is broken but I have a workaround`
- Privacy Checklist ticked: `I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary`
- GSD State (if relevant), Runtime settings.json (if relevant) and GSD Configuration: left empty

<!-- prettier-ignore -->
````markdown
### What happened?

After `/gsd-new-project` and then `/gsd-map-codebase`, the Stack, Conventions and Architecture sections of the project instruction file (`.claude/CLAUDE.md`) still hold the fallback text that `/gsd-new-project` wrote, for example `Technology stack not yet documented. Will populate after codebase mapping or first phase.`, although `/gsd-map-codebase` committed the seven documents under `.planning/codebase/`.

Only `/gsd-new-project` runs `gsd-tools generate-claude-md`, once, at the end of project initialization, when no codebase document exists yet (`gsd-core/workflows/new-project.md`, also with `--auto`). `gsd-core/workflows/map-codebase.md` never runs it: its last steps stamp the documents, scan them for secrets and commit `.planning/codebase/*.md`. In a clone of `next` (commit `b9c2760a30b378f0d91598ff5b1766e57d2e7d79`), `git log -S 'generate-claude-md' -- '*map-codebase*'` prints nothing, and no other workflow, command, agent or hook calls the command or writes these three sections.

#6159 (open, approved) describes `generate-claude-md` as "run by `/gsd-new-project` and `/gsd-map-codebase`". For the second command that does not match the workflow.

The three fallback texts are:

- `Technology stack not yet documented. Will populate after codebase mapping or first phase.`
- `Conventions not yet established. Will populate as patterns emerge during development.`
- `Architecture not yet mapped. Follow existing patterns found in the codebase.`

### What did you expect?

After `/gsd-map-codebase`, the three sections reflect `.planning/codebase/`, as the fallback text promises. If a refresh from the mapping workflow is not intended, the fallback text should not promise it. I found no documentation that says either.

### Steps to reproduce

1. In a project that has no codebase map, run `/gsd-new-project`. Open `.claude/CLAUDE.md`: the Conventions and Architecture sections hold the fallback text, and so does the Stack section, unless the research step wrote `.planning/research/STACK.md`.
2. Run `/gsd-map-codebase` and wait until it has committed the map.
3. Open `.claude/CLAUDE.md` again. The three sections hold the same fallback text, byte for byte.

<details>
<summary>The same with the shell calls of the two workflows</summary>

1. In an empty directory, run `git init` and create `.planning/PROJECT.md` with the contents below.
2. Run the call of `/gsd-new-project` (step 1 and step 8 of `gsd-core/workflows/new-project.md`), then commit the file as the workflow does.
3. Create the seven documents of the map under `.planning/codebase/` (`STACK.md`, `INTEGRATIONS.md`, `ARCHITECTURE.md`, `STRUCTURE.md`, `CONVENTIONS.md`, `TESTING.md` and `CONCERNS.md`), each with a heading and one bullet, for example `.planning/codebase/CONVENTIONS.md` below.
4. Run the remaining steps of `/gsd-map-codebase` (`stamp_codebase_map`, `commit_codebase_map`).
5. Compare the instruction file with the output after step 2.

`.planning/PROJECT.md`:

~~~markdown
# Demo Project

## What This Is

A small demo project for the reproduction.
~~~

`.planning/codebase/CONVENTIONS.md`:

~~~markdown
# Coding Conventions

## Overview

- Classes use PascalCase.
~~~

```bash
npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools query project-instruction-file --runtime claude
npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools query generate-claude-md --output .claude/CLAUDE.md
npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools query commit "docs: create roadmap (1 phases)" --files .planning/PROJECT.md .claude/CLAUDE.md
shasum -a 256 .claude/CLAUDE.md
npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools stamp-codebase-map
npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools query commit "docs: map existing codebase" --files .planning/codebase/*.md
shasum -a 256 .claude/CLAUDE.md
grep -n -E 'not yet documented|not yet established|not yet mapped' .claude/CLAUDE.md
```

</details>

### Error output / logs

$ npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools query generate-claude-md --output .claude/CLAUDE.md
{
  "claude_md_path": "<project>/.claude/CLAUDE.md",
  "action": "created",
  "sections_generated": [
    "project",
    "workflow"
  ],
  "sections_fallback": [
    "stack",
    "conventions",
    "architecture",
    "skills"
  ],
  "sections_skipped": [],
  "sections_total": 6,
  "profile_status": "placeholder_added",
  "message": "Generated 2/6 sections. Fallback: stack, conventions, architecture, skills. Run /gsd-profile-user to unlock Developer Profile."
}

$ shasum -a 256 .claude/CLAUDE.md   (after the call above)
eeaf2627e2b9e6747f9193718dc5c4506ad4323bab3cf8919e6b1be276d018a2  .claude/CLAUDE.md

(documents written, stamp-codebase-map and the map commit done)

$ shasum -a 256 .claude/CLAUDE.md
eeaf2627e2b9e6747f9193718dc5c4506ad4323bab3cf8919e6b1be276d018a2  .claude/CLAUDE.md

$ grep -n -E 'not yet documented|not yet established|not yet mapped' .claude/CLAUDE.md
14:Technology stack not yet documented. Will populate after codebase mapping or first phase.
21:Conventions not yet established. Will populate as patterns emerge during development.
28:Architecture not yet mapped. Follow existing patterns found in the codebase.

### Workaround (if any)

A plain `generate-claude-md` after mapping fills the three sections from the documents (`Generated 5/6 sections. Fallback: skills.`), but it regenerates every managed section: in a fixture, a line I had added to the Conventions section was removed by it. `--auto` keeps hand edits, but it skips all three sections here (`Skipped (manually edited): stack, conventions, architecture.`), because the fallback text counts as an edit (#7040).

### Additional context

Claude Code 2.1.337 on macOS 27.2.1 (Darwin 27.2.0), Node.js v24.20.0, zsh. I first saw this on a real project, where `.claude/CLAUDE.md` kept the Conventions and Architecture fallback text after `/gsd-map-codebase` had committed `.planning/codebase/CONVENTIONS.md` and `.planning/codebase/ARCHITECTURE.md`. The output above is from `node gsd-core/bin/gsd-tools.cjs` of the published 1.24.0 package (the `gsd-tools` bin target) in a fresh git repository, with the calls of the two workflows. The same scenario gives identical results with `gsd-core/bin/gsd-tools.cjs` built from `next` (commit `b9c2760a30b378f0d91598ff5b1766e57d2e7d79`).

**Analysis**

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, `buildClaudeMdFallbacks` (lines 191 to 199, the three texts at lines 194 to 196) holds the texts. `generateStackSection` (line 337), `generateConventionsSection` (line 374) and `generateArchitectureSection` (line 395) return the fallback when `.planning/codebase/STACK.md` and `.planning/research/STACK.md`, `.planning/codebase/CONVENTIONS.md` or `.planning/codebase/ARCHITECTURE.md` do not exist. The only workflow call is `gsd_run query generate-claude-md --output "$INSTRUCTION_FILE"` at line 1156 of `gsd-core/workflows/new-project.md`, in step 8 and before its commit of the roadmap files. `gsd-core/workflows/map-codebase.md` ends with `verify_output` (line 354), `stamp_codebase_map` (371), `scan_for_secrets` (405), `commit_codebase_map` (440, which commits only `.planning/codebase/*.md`) and `offer_next` (450), and none of them names the instruction file.

The same code in the TypeScript source at the v1.24.0 commit: [`buildClaudeMdFallbacks`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L274-L279) (`src/profile-output.cts` lines 274 to 279), [`generateStackSection`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L421-L434) (lines 421 to 434, fallback at 434) and [`buildSectionContent`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1203-L1209) (lines 1203 to 1209). On `next` at `b9c2760a30b378f0d91598ff5b1766e57d2e7d79` the functions take a project context (`ctx`) instead of `cwd`, which moves the lines by 1 to 15: `buildClaudeMdFallbacks` from line 275 (texts at 278 to 280), `generateStackSection` 423 (fallback at 437), `generateConventionsSection` 455 (461), `generateArchitectureSection` 473 (479) and `buildSectionContent` 1218 to 1224. In `next`, `gsd-core/workflows/new-project.md` has the same call at line 1156, and `gsd-core/workflows/map-codebase.md` has the same steps.

`git log -S` on `next` shows that the fallback text first appears in the commit that added the developer profiling pipeline (`4cf6c04a3`, 2026-03-16), that `new-project.md` first mentions `generate-claude-md` in `f5167a5ca` (2026-03-17), and that no commit in its history put `generate-claude-md` into a file whose path contains `map-codebase`.

Link mode does not avoid this. With `claude_md_assembly.mode` set to `link`, the default that #6159 asks for, the generator writes the fallback text, not an `@` import, when the source document is missing, so the three sections keep the fallback text after mapping, and only a later plain run writes the imports. When the research step of `/gsd-new-project` ran, the Stack section holds `.planning/research/STACK.md` instead, and a later `--auto` run skips it once `.planning/codebase/STACK.md` exists.

**Proposed fix**

Could `/gsd-map-codebase` refresh the instruction file? Each option below is additive, none changes an existing command's output for projects that do not use it, and they differ in how much they change the default behavior:

- A final step before `commit_codebase_map` that runs `gsd_run query generate-claude-md --auto --output "$INSTRUCTION_FILE"` and adds the instruction file to that commit. This changes the default: a mapping run would write the instruction file. It keeps hand edits only once #7040 is fixed.
- The same step after a phase transition, so that the sections follow the documents when they change. This changes more behavior than the first option.
- A line in the closing text of `offer_next` that names the command, for example "Run `gsd-tools generate-claude-md` to refresh the instruction file from the new map". This changes only the printed text, and it is the smallest option.
- Fallback text that names the command that fills it, for example `Technology stack not yet documented. Run generate-claude-md after /gsd-map-codebase to populate it.`, instead of the promise that nothing keeps. This changes only generated text, and tests that snapshot the generated file would change with it.

Which of these, if any, would you accept? If the refresh is not wanted, the last option alone would remove the misleading promise.

**Related**

- #6159 (open, approved): describes `generate-claude-md` as "run by `/gsd-new-project` and `/gsd-map-codebase`" and makes link mode the default for `stack`, `conventions` and `architecture`. It does not propose a refresh after mapping, and in link mode the sections keep the fallback text as described above.
- #7040 (open, confirmed bug) and the open pull request #7103: `--auto` treats a section that still holds the fallback text, or an unedited generated section, as manually edited. A refresh with `--auto` keeps hand edits only once that is fixed. I built the head of #7103 (`9b8d3817b0`) in a scratch worktree: after the steps above `--auto` regenerates the three sections from the documents, and after one bullet was added by hand to the Conventions section a second `--auto` run skips exactly that section.

Happy to send a PR with a regression test for the option you pick.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
