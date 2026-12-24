---
id: "UP-0027"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7107"]
reported: "2026-12-07"
updated: "2026-12-24"
---

# UP-0027: `/gsd-map-codebase` never regenerates the project instruction file, so the Stack, Conventions and Architecture sections keep the fallback text that `/gsd-new-project` wrote

## Symptom

A user runs `/gsd-new-project` on a project whose codebase is not mapped yet, and `/gsd-map-codebase` afterwards. The
first command writes the project instruction file (`.claude/CLAUDE.md` for Claude Code) with a section for the
technology stack, one for conventions and one for architecture. No codebase document exists at that time, so each
section holds fallback text:

```text
Technology stack not yet documented. Will populate after codebase mapping or first phase.
Conventions not yet established. Will populate as patterns emerge during development.
Architecture not yet mapped. Follow existing patterns found in the codebase.
```

Only the Stack text mentions mapping, and it promises that the section will be populated after codebase mapping or
first phase. The Conventions text promises only that patterns will emerge during development, and the Architecture text
promises nothing. The second command writes the seven documents under `.planning/codebase/` and commits them, but it
does not touch the instruction file, so the three sections keep the fallback text for good, whatever the documents say.
Nothing else in the workflows refreshes them either, and no phase command calls the generator, so the "or first phase"
part of the Stack text is not kept (section Root cause).

The order that triggers the defect is mapping after `/gsd-new-project`. In the map-first order that `/gsd-new-project`
recommends for existing code, the generator finds the documents and fills the sections. Mapping comes later on these
paths: a project started in a repository without code and mapped once code exists, existing code after the answer "Skip
mapping", `/gsd-new-project --auto`, which skips the mapping offer, and the codebase-drift gate of `/gsd-execute-phase`
and `/gsd-plan-phase`, which advises a later mapping run (`/gsd-map-codebase` with `--paths`) for a project that is
mapped already. After such a later run a section generated from an older map keeps the content of that map and is not
refreshed either (step 9 of the reproduction). The related enhancement #6159, approved by a maintainer, takes the
refresh for granted: it calls `gsd-tools generate-claude-md` the command "run by `/gsd-new-project` and
`/gsd-map-codebase`" (quoted in full in Prior reports).

Found on 2026-12-05 while a regeneration of this repository's `.claude/CLAUDE.md` was previewed in a scratch copy, and
reproduced on 2026-12-07 along the real calls of the two workflows (see Minimal reproduction). This repository shows the
defect itself, read with single git commands on 2026-12-07:

- The order here is the one that triggers it. The initial commit `1c02e96` holds only `LICENSE`. `.planning/PROJECT.md`
  and `.claude/CLAUDE.md` first appear in `2717e34` (2026-11-22, the commit of phase 1), phases 2 (`9ae2d94`,
  2026-11-25) and 3 (`d1cfa67`, 2026-12-01) were completed after it, and the map came last, in `d383b1c` (2026-12-06,
  subject "docs: map the codebase before Phase 4").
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

On 2026-12-13 this repository's own `.claude/CLAUDE.md` was found stale in exactly the way described above: the stack
section was the research snapshot, and the conventions and architecture sections were the fallback text, although the
codebase map documented both. It was regenerated by hand with a plain `generate-claude-md` run, so the Impact above
describes the state before that run.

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

9. A later mapping run, on 1.24.0 and on the head of #7103 (`9b8d3817b0`, built as in step 8), each in a fresh project
   after steps 1 to 3 (same sha256 `eeaf2627e2b9e6747f9193718dc5c4506ad4323bab3cf8919e6b1be276d018a2` before the run). A
   first `--auto` run follows the first map. The later mapping run then appends the bullet
   `- Constants use UPPER_SNAKE_CASE.` to `.planning/codebase/CONVENTIONS.md`, runs `stamp-codebase-map` (seven documents
   stamped, `"failed": []`) and `query commit "docs: map existing codebase" --files .planning/codebase/*.md`, which
   committed, and a second `--auto` run follows it. The messages:

   ```text
   1.24.0, first and second --auto:
   Generated 2/6 sections. Fallback: skills. Skipped (manually edited): stack, conventions, architecture.
   #7103, first --auto:
   Generated 5/6 sections. Fallback: skills.
   #7103, second --auto:
   Generated 4/6 sections. Fallback: skills. Skipped (manually edited): conventions.
   ```

   On both, the sha256 of `.claude/CLAUDE.md` after the second run equals the one after the first, and the file holds no
   line with `UPPER_SNAKE_CASE`. On the #7103 head, the sections for stack and architecture, whose documents did not
   change, still matched and were regenerated; the Conventions section was generated from the older document, so it
   counts as edited and is skipped. A plain run in a copy writes the bullet
   (`Generated 5/6 sections. Fallback: skills.`).

   Link mode, with the mode set before step 2, after steps 1 to 3:

   ```text
   1.24.0, --auto after step 3:
   Generated 2/6 sections. Fallback: skills. Skipped (manually edited): stack, conventions, architecture.
   sha256 3662dadf47c097115ce4172b2b38f21ecc40c3b0a970e883ed653aff04f6fee2 before and after
   #7103, plain run after step 3 (the three imports):
   Generated 5/6 sections. Fallback: skills.
   sha256 016fd7c7b9bc5d97442b2565185ed006ea2dbd3aa156d1a5adddfdc412f04548
   #7103, --auto after the later mapping run:
   Generated 5/6 sections. Fallback: skills.
   sha256 016fd7c7b9bc5d97442b2565185ed006ea2dbd3aa156d1a5adddfdc412f04548 (unchanged)
   ```

   So in link mode, once a plain run has written the imports, a later mapping run needs no refresh, because the imports
   follow the documents; before that run the file holds fallback text, which is the defect.

10. The generator can be called outside the workflows. In a copy of a project after step 3, a direct call
    `node <package>/gsd-core/bin/gsd-tools.cjs generate-claude-md` (without `query`) reports
    `Generated 5/6 sections. Fallback: skills.` and fills the three sections, and a line added by hand to the
    Conventions section before the run was gone after it. No workflow runs this call after a mapping run.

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

Why mapping comes after `/gsd-new-project`, with lines on `next` at `b9c2760a30` (lines of the 1.24.0 package where they
differ) and the entry paths of the workflows:

- A repository without code. `src/init.cts` 1650 (1.24.0: 1640) sets `isBrownfield` to `hasCode || hasPackageFile`, with
  `hasCodeFilesInternal` (`src/onboard-projection.cts` 117, a scan of code files down to depth 3) and
  `hasPackageFileInternal` (136), and line 1685 (1.24.0: 1675) sets
  `needs_codebase_map: isBrownfield && !hasCodebaseMap`. The section `codebase-map-offer` of
  `gsd-core/workflows/new-project.md` (115, `when="state:needs-codebase-map"`) is read only then, so a repository
  without code files and without a package file gets no mapping offer, and the call at line 1156 writes fallback text. A
  map made once code exists comes later.
- Existing code and the answer "Skip mapping". `gsd-core/workflows/new-project/steps/codebase-map-offer.md` offers "Map
  codebase first" (line 9, Recommended) and "Skip mapping" (line 10), and the first answer ends with "Run
  `/gsd:map-codebase` first, then return to `/gsd:new-project`" (line 15). The second answer goes on with the
  initialisation, and the call at line 1156 finds no document. `gsd-core/workflows/onboard.md` (line 171, the case
  `complete-map-before-new-project`) and the "Next Up" text of `map-codebase.md` (line 480, `/gsd:new-project`) follow
  the map-first order.
- `/gsd-new-project --auto`. Under `## 2. Brownfield Offer` (line 111), line 113 reads
  `**If auto mode:** Skip to Step 4 (assume greenfield, synthesize PROJECT.md from provided document).`, so the offer is
  never shown.
- The codebase-drift gate. `gsd-core/workflows/execute-phase/steps/codebase-drift-gate.md` ends its warning with
  `Run /gsd:map-codebase --paths {affected_paths} to refresh planning context.` (line 60, 1.24.0: line 58), and
  `gsd-core/workflows/plan-phase.md` line 601 says the drift message ends with a `/gsd:map-codebase` pointer. The check
  skips when `.planning/codebase/STRUCTURE.md` does not exist (`src/gate-codebase-drift.cts` 98 to 106,
  `no-structure-md`), so this path is a later mapping run of a project that has a map. The `auto-remap` branch (line 65;
  `workflow.drift_action` at line 130, default `warn`) runs
  `gsd_run stamp-codebase-map --files STRUCTURE.md,ARCHITECTURE.md` (line 113) and never regenerates the instruction
  file; in 1.24.0 these lines are 63, 128 and 111. `map-codebase.md` offers "Refresh" and "Update" when a map exists
  (lines 104 and 105) and accepts `--paths` (lines 33 to 35).

The registry `gsd-core/templates/README.md` agrees with the workflows. Its row for `CLAUDE.md` (line 24, identical in
1.24.0) lists `/gsd:new-project` and `/gsd:profile-user` as the producers, and not `/gsd:map-codebase`. The row came
with `cda42b259` (2026-11-27), pull request #6793 (merged 2026-11-27), which fixed issue #6787 (closed). The body of
#6787 names `/gsd:new-project` as the command that assembles the instruction file (`generate-claude-md`) and
`/gsd:profile-user` as the one that adds the profile section, and does not mention map-codebase. So no documentation
promises a refresh after mapping apart from the Stack fallback text.

The limit of `--auto` for a later mapping run. On the head of #7103 (`9b8d3817b0`), `detectManualEdit`
(`src/profile-output.cts` 378 to 410, doc comment 364 to 377, called at line 1325 with the references built at lines
1321 to 1324) treats a section as unedited when it matches one of its references, "the body generated now, then the
fallback body" (comment lines 366 and 367). A section generated from an older document matches neither after a later
mapping run, so it counts as edited and is skipped, whatever the cause of the difference (step 9 of the reproduction).
On `next`, `detectManualEdit` is at line 364 (called at 1277) and compares only with the body generated now. So with
#7103 `--auto` refreshes the sections that still hold the fallback text or the body of the current documents, which
covers the first mapping run and a later one that leaves a document unchanged, and not a section generated from an older
document.

So the defect is the missing call, in one order. Only `/gsd-new-project` runs `generate-claude-md`, once, at the end of
project initialisation. When it runs before the codebase is mapped it writes fallback text, and the Stack text says
mapping will populate it. `/gsd-map-codebase` writes the documents the sections are built from and never regenerates the
file, and no later command does. The statement of #6159 that `/gsd-map-codebase` runs the command holds for neither
workflow text nor history. The Stack fallback text promises a population that nothing performs, the Conventions text
promises only that patterns will emerge, and the Architecture text promises nothing.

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

None in code. By the author's decision of 2026-12-13 ([ADR-0028](../adr/0028-generated-claude-md-sections.md)) the
managed sections of `.claude/CLAUDE.md` are regenerated with a plain run of `generate-claude-md` whenever a source
changes, the codebase map included, and the `claude-md` lint step fails until that happens. A plain run fills them from
the documents, and it would also overwrite a section that was edited by hand, which no managed section holds. A run with
`--auto` would skip them while they hold the fallback text, because the fallback text counts as an edit; that belongs to [UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md), whose issue #7040 asks for
the fix and is triaged as a confirmed bug. A refresh from `/gsd-map-codebase` that keeps hand edits would use `--auto`
and so depends on that fix. The open pull request #7103 proposes it, and the probe of 2026-12-07 (step 8 of the
reproduction) shows that with its head commit `--auto` regenerates the three sections from the documents and still skips
a section edited by hand. It fills only sections that still hold the fallback text or the body of the current documents,
so an unedited section generated from an older document is skipped after a later mapping run (step 9). Until #7040 is
fixed, a plain run is the only way to fill them, with the loss of hand edits in managed sections; it is a direct call of
`gsd-tools` (step 10) that no GSD command makes after mapping. No file carries a marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moved to `reported` on 2026-12-07, when the issue was posted,
and moves to `fixed-upstream` when a GSD release contains the fix that the maintainer ruled on 2026-12-12: the wording
fix of the fallback text and the refresh question at the end of `/gsd-map-codebase`.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. After step 3 the instruction file must
reflect `.planning/codebase/`: the Stack, Conventions and Architecture sections hold the content of the mapped documents
(or, if the maintainers choose to stop promising it, the fallback text no longer says that mapping will populate it).
Under the ruling of 2026-12-12 the refresh is a question at the end of `/gsd-map-codebase`, so answer yes before
checking the three sections, and check that the Stack fallback text that the release writes no longer says that mapping
will populate it.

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
were searched for `map-codebase`, and only #6159 mentions it. That search skipped #6787; its body, with no comment, was
read with `gh issue view 6787 --repo open-gsd/gsd-core --json title,state,labels,body,comments` on 2026-12-07 (closed,
labels `bug`, `confirmed-bug` and `needs-triage`) and does not mention map-codebase, and the body of pull request #6793,
read with `gh pr view 6793 --repo open-gsd/gsd-core --json title,state,mergedAt,body` (merged 2026-11-27), does not either.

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
  [#7103](https://github.com/open-gsd/gsd-core/pull/7103) proposes it. With its head commit, a section generated from an
  older document is still skipped after a later mapping run (step 9 of the reproduction).
- [#6787](https://github.com/open-gsd/gsd-core/issues/6787), closed, fixed by pull request
  [#6793](https://github.com/open-gsd/gsd-core/pull/6793) (merged 2026-11-27): corrected the producers in the registry
  `gsd-core/templates/README.md`. The `CLAUDE.md` row lists `/gsd:new-project` and `/gsd:profile-user` and not
  `/gsd:map-codebase`, so the registry does not promise a refresh after mapping. It is not a duplicate: it does not
  concern the fallback text.
- [#7093](https://github.com/open-gsd/gsd-core/issues/7093), open, `needs-triage`: asks whether `gsd-workspace` should
  generate an instruction file at the workspace root. It concerns workspace creation, not a refresh after mapping.
  The issue was closed as not planned on 2026-12-12 at 15:06:16Z with the labels `enhancement` and `wontfix`
  ([comment](https://github.com/open-gsd/gsd-core/issues/7093#issuecomment-7653892364)), because the maintainer ruled
  that the root instruction file comes from `/gsd-new-project` at the workspace root.
- [#1098](https://github.com/open-gsd/gsd-core/issues/1098), closed, fixed by pull request #1118: guarded hand-written
  instruction files against overwrites and moved the default output file to `.claude/CLAUDE.md`. It did not add a call
  to `/gsd-map-codebase`.

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`), posted through
`https://github.com/open-gsd/gsd-core/issues/new?template=bug_report.yml` by pasting each block field into the field of
the same label. The footer closes `Additional context`, and the form appends the Privacy Checklist after it.

Status on 2026-12-07: posted as [open-gsd/gsd-core#7107](https://github.com/open-gsd/gsd-core/issues/7107) with
`gh issue create`, after independent review 1, the control review and a final check, all with their findings applied,
and the author's approval of the text. A fresh search of issues and pull requests just before posting ("map-codebase
CLAUDE.md", "Will populate after codebase mapping", "CLAUDE.md fallback", "generate-claude-md", "instruction file
map-codebase") found nothing new. As for UP-0022 to UP-0025, the body writes out the layout of the form: every field as
a `### <label>` section in the order of the form, the log in a `shell` fence, `_No response_` in each empty field and
the Privacy Checklist last. The title line and the block below match the posted title and body field for field, read
back with `gh issue view 7107 -R open-gsd/gsd-core --json title,body` on 2026-12-07. A non-collaborator cannot add
labels with `gh issue create`, so the form's `bug` label is left to the maintainers; right after creation the issue
carried no label.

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

Disposition of independent review 1 (3 Major, 5 Minor, 3 Nits). Each fact was re-checked against `next` at `b9c2760a30`,
the 1.24.0 package or a probe before it was applied (Symptom to Prior reports above hold the evidence); the review's
suggested wording served as a starting point only. No finding turned out wrong; three details differ from the review.

- Major 1, entry point incomplete: applied. The draft states the order that triggers the defect (mapping after
  `/gsd-new-project`) in "What happened?" and in step 1, with the four paths (a project in a repository without code
  mapped later, "Skip mapping", `/gsd-new-project --auto`, the codebase-drift gate) and the map-first order that works.
  Root cause cites each path with file and line. The review did not name the precondition of the mapping offer
  (`needs_codebase_map`), which the record adds. Detail: the drift gate advice is at line 58 of the 1.24.0 package and
  at line 60 on `next`.
- Major 2, promise overstated: applied. The title and "What did you expect?" are narrowed to the Stack text,
  `or first phase` included; the Conventions text is quoted for what it says; the registry row of
  `gsd-core/templates/README.md` is named.
- Major 3, option gaps: applied. The draft lists three additive options from the smallest, none sends the user to the
  CLI verb as a normal step, and the option tied to the end of a phase is gone. The limit of `--auto` for a later
  mapping run is stated in the option that uses it and proved by step 9 on 1.24.0 and on the #7103 head. Detail: the
  message figures of the review's probe differ from step 9 (other fixture documents), the behaviour is the same. The
  review's wording of the smallest option named "the tests that snapshot" the generated text; a `git grep` of `next`
  finds the fallback text only in `src/profile-output.cts`, so the draft does not claim it.
- Minor 1, no documentation found: applied. The registry row (line 24, pull request #6793) is named and "I found no
  documentation" is gone.
- Minor 2, workaround as a normal step: applied. The workaround says that no GSD command runs `gsd-tools` directly and
  quotes the call verified in step 10.
- Minor 3, #7103 limitation: applied in "Related" of the draft and in the Root cause.
- Minor 4, readability: applied. "What happened?" holds the user scenario only, the `git log -S` sentence and the #6159
  sentence moved to "Related", the history paragraph is cut, the analysis is folded into `<details>` with one set of
  locations, and link mode takes one sentence.
- Minor 5, logs: applied. The JSON is gone; the sha256 pair and the `grep` output stay. The message line of the
  generator is left out as well, since the hash pair and the `grep` output carry the point.
- Nits: the sentence "that does not match the workflow" became "which `map-codebase.md` does not do today"; "byte for
  byte" and the Installation Method value stay as the review judged them acceptable.

The draft is 9192 characters, 2274 fewer than the 11466 of the previous version.

Disposition of the control review (2 Major, 3 Minor, 5 Nits, 6 readability cuts), whose probes on the 1.24.0 package,
the `next` build and the #7103 build confirmed every other fact of the draft:

- Major A, "Each is additive" contradicted the first option, which changes the generated text for new files and leaves
  the old text in earlier files: applied. Only options 2 and 3 are called opt-in, and option 1 states its effect.
- Major B, the codebase-drift gate was listed as a fourth path to the fallback text: applied. The gate is skipped
  without `STRUCTURE.md` (`codebase-drift-gate.md` line 32 on `next`), so it fires only after a first map and leaves
  stale map content, not fallback text. The draft lists three paths and names a later re-map, the gate's advice
  included, in a separate sentence.
- Minor 1, option 2 credited #7040 with keeping hand edits, which `--auto` already does: applied; the option says that
  on `next` `--auto` skips the fallback sections and that #7040 removes that skip.
- Minor 2, the workaround said that no GSD command runs `gsd-tools`, which `/gsd-new-project` does, and named only the
  path of a local install: applied, with the path of a global install.
- Minor 3, the `auto-remap` branch refreshes `STRUCTURE.md` and `ARCHITECTURE.md`, which the draft had described as only stamping them again:
  applied.
- Nits: the line shift on `next` is given as lines 278 to 280; "also with `--auto`" became "in interactive and `--auto`
  runs alike"; the mapping offer is shown by the workflow, with `src/init.cts` only computing the flag; link mode is
  named as the `claude_md_assembly.mode` value that #6159 proposes as the default; #7103 is named as the reporter's own
  pull request.
- Readability: the paths became a list; "What did you expect?" lost the repeated Conventions and Architecture quotes;
  the environment sentence keeps only what the form fields do not hold; the history sentence left the #6159 bullet; the
  #7103 bullet is shorter. The title stays as it is, because the Stack promise is the point of the report.

A final check of the changed passages found no Blocker or Major; its Minor ("Options 2 and 3" pointed into a bulleted
list) and three nits (the "or first phase" sentence, "a plain run", the re-map limit repeated under Related) were
applied.

Maintainer triage on 2026-12-12 ([comment](https://github.com/open-gsd/gsd-core/issues/7107#issuecomment-7655148463)),
which the comment marks as generated by AI during triage: the maintainer (trek-e) confirmed the bug. Read back on
2026-12-13 from the timeline of the issue, the comment came at 16:01:51Z, the maintainer removed `needs-triage` and set
`bug` at 16:01:52Z, and `confirmed-bug` followed at 16:01:53Z. The triage reproduced the symptom on the built CLI from
`next` (`2745848805`) in a scratch repository with `.planning/PROJECT.md` and seven codebase documents: before the map
the generator gave `Generated 2/6 sections` with the fallback for stack, conventions, architecture and skills (the same
hash as the issue), after the map the file was unchanged and the three fallback lines were still there, and a manual
`generate-claude-md` run then gave `Generated 5/6 sections`, so the generator reads the map correctly and nothing runs
it after mapping. Root cause as the comment gives it, in two parts: `gsd-core/workflows/map-codebase.md`
(`commit_codebase_map` at line 440, `offer_next` at line 450) never calls `generate-claude-md`, and the only workflow
caller is `new-project.md:1163` (line 1156 in the 1.24.0 package of the Root cause section above); and
`buildClaudeMdFallbacks` (`src/profile-output.cts:280`) emits "Will populate after codebase mapping or first phase.", a
promise that no command keeps. Both date from `4cf6c04a3` (2026-03-16). The comment rates the blast radius medium and
names the coupling that this record has: a refresh through `--auto` depends on #7040 and its pull request #7103
([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)), because `--auto` treats a section that holds fallback text as
hand-edited (`detectManualEdit`, `src/profile-output.cts:1324-1337`). It also names #7119 and #7129 as touching the same
module (UP-0028 and UP-0029). Desired behaviour in the Agent Brief: when `/gsd-map-codebase` completes, a section that
still holds fallback text and whose map document now exists is generated from the map without discarding hand edits, and
the fallback wording no longer promises what no command does. The comment puts the new-project call, what the generator
reads from the map, the `skills` fallback, the `--auto` comparison fix of #7040 and the redesign of #6159 out of scope.
It names the same two causes as the Root cause section above. `github-actions[bot]` then commented at 16:02:06Z that it
created the branch `fix/7107-bug-map-codebase-claude-claude-md-keeps-` in `open-gsd/gsd-core`
([comment](https://github.com/open-gsd/gsd-core/issues/7107#issuecomment-7655152330)). Read on 2026-12-13 with a GET
request for the branch, its head is `a2e507b7d6`, a merge commit of `next` of 2026-12-12T15:13:45Z, so it holds no fix,
as UP-0025 says of the #7040 branch.

Maintainer ruling on 2026-12-12 ([comment](https://github.com/open-gsd/gsd-core/issues/7107#issuecomment-7655214871)),
which the comment marks as generated by AI during triage: at 16:06:04Z, four minutes after the triage, the maintainer
ruled "option 2 plus a wording fix" on the fix options of the issue, and the ruling answers the question that closes the
Proposed fix ("Which of these, if any, would you accept?"). The wording part: the Stack fallback text stops promising
that codebase mapping will fill it in, and no fallback text promises an automatic refresh. The refresh part: at the end
of `/gsd-map-codebase` a question appears only when the instruction file still holds fallback text for a section whose
map document now exists; if the user agrees, the step runs `generate-claude-md --auto` and commits the instruction file,
and hand-edited sections stay untouched. The sequencing: the refresh depends on #7040 (#7103), because on `next`
`--auto` counts fallback text as a hand edit, while the wording fix does not depend on it. The comment says that it
supersedes the desired behaviour and the acceptance criteria of the Agent Brief wherever they differ.

The triage needs no answer in the issue under the ADR-0013 amendment of 2026-11-28, because it contains no question,
request or decision awaiting the author. The ruling is a maintainer's choice of how to build the fix, and under the
ADR-0013 amendment of 2026-12-08, "Answer to an approach suggestion", the answer to it is the prepared pull request,
opened through the steps of the amendment of 2026-11-27, and not a comment. The author decision of 2026-12-07 above
already says that the pull request follows only after the maintainers answer. Nothing was posted. Whether this
repository prepares that pull request is the author's decision. The wording fix does not depend on #7103; the refresh
needs #7040 fixed, and #7103 ([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)) has an unanswered
changes-requested review of 2026-12-10. The record stays `reported`, because the lifecycle of ADR-0013 has no state for
a confirmed bug and moves it to `fixed-upstream` only when a released GSD version contains the fix.

Title: bug(map-codebase): `.claude/CLAUDE.md` keeps the Stack, Conventions and Architecture fallback text after `/gsd-map-codebase`, and the Stack text says mapping will populate it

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

I started a project with `/gsd-new-project` in a repository that had no code, built three phases, then ran `/gsd-map-codebase`. The Stack, Conventions and Architecture sections of the project instruction file (`.claude/CLAUDE.md`) still hold the fallback text that `/gsd-new-project` wrote, although `/gsd-map-codebase` committed the seven documents under `.planning/codebase/`.

Only `/gsd-new-project` runs `gsd-tools generate-claude-md` (step 8 of `gsd-core/workflows/new-project.md`, in interactive and `--auto` runs alike), and `/gsd-map-codebase` never refreshes the file. When the codebase is mapped first, as `/gsd-new-project` recommends for existing code ("Map codebase first"), the generator finds the documents and fills the sections. Mapping comes after `/gsd-new-project` when:

- the repository had no code at `/gsd-new-project` (the mapping offer needs code files or a package file) and is mapped later;
- the user answered "Skip mapping";
- `/gsd-new-project --auto` was used, which skips the mapping offer.

A later re-map, such as the `/gsd-map-codebase --paths ...` that the codebase-drift gate of `/gsd-execute-phase` and `/gsd-plan-phase` advises, does not refresh the file either, so the sections keep the fallback text or the content of the earlier map.

The three fallback texts are:

- `Technology stack not yet documented. Will populate after codebase mapping or first phase.`
- `Conventions not yet established. Will populate as patterns emerge during development.`
- `Architecture not yet mapped. Follow existing patterns found in the codebase.`

### What did you expect?

After `/gsd-map-codebase`, the three sections reflect `.planning/codebase/`, as the Stack fallback text promises (`Will populate after codebase mapping or first phase.`). It is the only place that promises this: `gsd-core/templates/README.md` lists `/gsd:new-project` and `/gsd:profile-user` as the producers of `CLAUDE.md`. Its "or first phase" does not hold either, since no phase command calls the generator. If no refresh is intended, the Stack text should not promise it.

### Steps to reproduce

1. Run `/gsd-new-project` before the codebase is mapped: in an empty repository, or in an existing one after answering "Skip mapping". Open `.claude/CLAUDE.md`: the Conventions and Architecture sections hold the fallback text, and so does the Stack section, unless the research step wrote `.planning/research/STACK.md`.
2. Run `/gsd-map-codebase` and wait until it has committed the map.
3. Open `.claude/CLAUDE.md` again. The three sections hold the same fallback text, byte for byte.

<details>
<summary>The same with the shell calls of the two workflows</summary>

In an empty directory, run `git init` and create `.planning/PROJECT.md` and, before `stamp-codebase-map`, the seven documents of the map under `.planning/codebase/` (`STACK.md`, `INTEGRATIONS.md`, `ARCHITECTURE.md`, `STRUCTURE.md`, `CONVENTIONS.md`, `TESTING.md`, `CONCERNS.md`), each with a heading and one bullet. The two fixtures:

`.planning/PROJECT.md`:

~~~markdown
# Demo Project

## What This Is

A small demo project for the reproduction.
~~~

`.planning/codebase/CONVENTIONS.md`, for example:

~~~markdown
# Coding Conventions

## Overview

- Classes use PascalCase.
~~~

The calls:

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

$ shasum -a 256 .claude/CLAUDE.md   (after the call of /gsd-new-project)
eeaf2627e2b9e6747f9193718dc5c4506ad4323bab3cf8919e6b1be276d018a2  .claude/CLAUDE.md

(documents written, stamp-codebase-map and the map commit done)

$ shasum -a 256 .claude/CLAUDE.md
eeaf2627e2b9e6747f9193718dc5c4506ad4323bab3cf8919e6b1be276d018a2  .claude/CLAUDE.md

$ grep -n -E 'not yet documented|not yet established|not yet mapped' .claude/CLAUDE.md
14:Technology stack not yet documented. Will populate after codebase mapping or first phase.
21:Conventions not yet established. Will populate as patterns emerge during development.
28:Architecture not yet mapped. Follow existing patterns found in the codebase.

### Workaround (if any)

No GSD command regenerates the file after mapping. Running the generator by hand from the project root fills the three sections: `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` (`~/.claude/gsd-core/bin/gsd-tools.cjs` for a global install) reports `Generated 5/6 sections. Fallback: skills.` It regenerates every managed section, though, so a line I had added to the Conventions section was removed. `--auto` keeps hand edits, but it skips all three sections here (`Skipped (manually edited): stack, conventions, architecture.`), because the fallback text counts as an edit (#7040).

### Additional context

Claude Code 2.1.337 on macOS 27.2.1. I first saw this on a real project, where the Conventions and Architecture sections kept the fallback text after the map was committed. The output above is from the published 1.24.0 package in a fresh git repository. The same scenario gives identical results with `gsd-core/bin/gsd-tools.cjs` built from `next` (commit `b9c2760a30b378f0d91598ff5b1766e57d2e7d79`).

<details>
<summary>Analysis</summary>

In the TypeScript source at the v1.24.0 commit, [`buildClaudeMdFallbacks`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L274-L279) holds the three texts, which the section generators return when their documents do not exist; the same texts are at lines 278–280 on `next` (b9c2760).

The only workflow call is `gsd_run query generate-claude-md --output "$INSTRUCTION_FILE"` at line 1156 of `gsd-core/workflows/new-project.md`. Line 113 (`**If auto mode:** Skip to Step 4`) skips the mapping offer, which is shown only when `needs_codebase_map` (`isBrownfield && !hasCodebaseMap` in `src/init.cts`) is true. `gsd-core/workflows/map-codebase.md` ends with `verify_output`, `stamp_codebase_map`, `scan_for_secrets`, `commit_codebase_map` (only `.planning/codebase/*.md`) and `offer_next`, and none names the instruction file. The drift gate (`gsd-core/workflows/execute-phase/steps/codebase-drift-gate.md`: "Run /gsd:map-codebase --paths {affected_paths} to refresh planning context.") and `gsd-core/workflows/plan-phase.md` line 601 point at a later mapping run, and the `auto-remap` branch of the gate refreshes only `STRUCTURE.md` and `ARCHITECTURE.md` and does not touch the instruction file.

Link mode (`claude_md_assembly.mode: link`, the default #6159 proposes) does not avoid this: with no source document the generator writes the fallback text, not an `@` import, and `--auto` after mapping skips the section.

</details>

**Proposed fix**

Could `/gsd-map-codebase` refresh the instruction file? Options, from the smallest. The second and third are opt-in: nothing changes unless the user agrees or a config key is set.

- Stack fallback text that does not promise a refresh after mapping. This changes the generated text for new files; a file written earlier keeps the old text, which `--auto` would then count as an edit. It does not depend on #7040.
- A question in `offer_next` of `map-codebase.md`, shown only when the instruction file still holds fallback text for a section whose document now exists. If the user agrees, the step runs `generate-claude-md --auto` and commits the file. This needs #7040 fixed (my pull request #7103): on `next`, `--auto` counts the fallback text as an edit and skips the three sections. Even then it fills only sections that still hold the fallback text: after a later re-map, a section generated from the older map counts as edited, so embed mode still needs a run without `--auto`, while link mode follows the documents.
- The same step without the question, behind a config key that defaults to off.

Which of these, if any, would you accept?

**Related**

- #6159 (open, approved): describes `generate-claude-md` as "run by `/gsd-new-project` and `/gsd-map-codebase`", which `map-codebase.md` does not do today. It does not propose a refresh after mapping.
- #7040 (open, confirmed bug) and my open pull request #7103: `--auto` treats a section that still holds the fallback text, or an unedited generated section, as manually edited. I built the head of #7103 (`9b8d3817b0`): after the steps above `--auto` fills the three sections, a second run after a hand edit skips only that section.

Happy to send a PR with a regression test for the option you pick.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Upstream changes up to 2026-12-23

Our pull request #7103 merged into `next` on 2026-12-16 and #7040 closed
([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)); the issue of this record is unchanged. The remark of the
ruling paragraph that #7103 had an unanswered review is superseded: the fix that the offered `--auto` refresh needs is in
`next`, not yet in a release. Next step: the pull request for #7107 follows the one for #7129
([UP-0029](0029-gsd-claude-md-special-output-target.md)), the order of the todos of 2026-12-16.

### Fix of open-gsd/gsd-core#7129 by the maintainer (2026-12-23)

trek-e opened #7353 for #7129 on 2026-12-23 ([UP-0029](0029-gsd-claude-md-special-output-target.md)), so our own pull
request for #7129 is not sent. This supersedes the next step of the entry before: the pull request for #7107 now follows
the one for #7119 ([UP-0028](0028-gsd-markdown-write-changes-fenced-blocks.md)), the next of our own offered fixes, which
keeps the order of the todos of 2026-12-16. The record stays `reported`.

### Fix pull request open-gsd/gsd-core#7379 from the maintainer (2026-12-23)

trek-e opened [#7379](https://github.com/open-gsd/gsd-core/pull/7379) for #7107 at 12:44:21Z on 2026-12-23, from
`fix/7107-map-codebase-refreshes-instructions` into `next`. At +333/-7 in 12 files, it changes among others
`gsd-core/workflows/map-codebase.md` and `src/profile-output.cts`. Its body says "Fixes #7107".

Its body says what the change does:

- When the map is committed, the command checks the instruction file.
- When the Stack, Conventions or Architecture section holds nothing but its placeholder and its map document exists, the
  command asks whether to fill it, and on yes it runs `generate-claude-md --auto` and commits the file.
- Sections edited by hand are kept, and a file without GSD markers is left alone.
- The placeholder texts no longer promise anything.

It follows the ruling of 2026-12-12. The root cause that it names is that `map-codebase.md` never called the generator,
and that the placeholder text in `src/profile-output.cts` promised a refresh, as in the analysis of this record. Its
body reports tests on Linux.

Our own pull request for #7107 is therefore not needed. With the maintainer's fix of #7119
([UP-0028](0028-gsd-markdown-write-changes-fenced-blocks.md)), none of the three fixes offered on 2026-12-16 is ours to
send. This supersedes the next step of the entry before.

State at 2026-12-24T07:57Z: open.

Next step: wait for #7379 to merge and for a GSD release that contains it, then run How to verify removal with that
release. The record then moves to `fixed-upstream`. The record stays `reported`.

### Merge of open-gsd/gsd-core#7379 (2026-12-24)

#7379 merged into `next` at 10:49:51Z as merge commit `afb921441f`, and the closing reference closed #7107 as completed
at 10:49:53Z. This supersedes the next step of the entry before.

v1.25.0, the version that `governance/gsd-version` pins, does not contain it: the compare `v1.25.0...afb921441f` reads
`ahead` by 123 commits.

State at 2026-12-24T15:10Z: merged.

Next step: wait for a GSD release that contains `afb921441f`, then run How to verify removal with that release. The
record then moves to `fixed-upstream`. The record stays `reported`.
