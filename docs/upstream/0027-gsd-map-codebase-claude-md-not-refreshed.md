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
sha256).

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

Source on upstream `next` and the history: see the later steps of this record.

## Workaround

None in code. By the author's decision of 2026-12-05, the managed Technology Stack, Conventions and Architecture sections
of `.claude/CLAUDE.md` stay as they are. A plain run of `generate-claude-md` would fill them from the documents, and it
would also overwrite a section that was edited by hand. A run with `--auto` would skip them, because the fallback text
counts as an edit; that belongs to [UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md), whose issue #7040 asks for
the fix and is triaged as a confirmed bug (an open pull request, #7103, proposes it). A refresh from `/gsd-map-codebase`
that keeps hand edits would use `--auto` and so depends on that fix. No file carries a marker for this record.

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
