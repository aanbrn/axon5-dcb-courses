---
id: "UP-0024"
product: "gsd"
product-version: "1.24.0"
status: "open"
workaround: false
upstream: []
reported: null
updated: "2026-12-06"
---

# UP-0024: The Project Skills table of `generate-claude-md` keeps the block scalar indicator of a skill description

## Symptom

`gsd-tools generate-claude-md` lists the project skills in a table and takes each description from the `description` key
of the `SKILL.md` front matter. When the description is a YAML block scalar, written `description: >` (folded) or
`description: |` (literal) with the text on the indented lines below, the indicator ends up in the table cell: a folded
description starts with `> ` and a literal one with `\| `, which the generator escapes like any pipe. A `>-` indicator
stays `>-`. A description on one line is copied as it is.

Seen in this repository: the Project Skills rows of `.claude/CLAUDE.md` for `dynamic-consistency-boundaries` and
`verify-touched-modules` start with `> `, because their descriptions are folded scalars. Reproduced on 2026-12-06 with
the fixture below. The code is the same in GSD 1.23.0, the version `governance/gsd-version` pins, and in 1.24.0, the
latest release on 2026-12-06, which the reproduction used.

Impact on this repository: cosmetic. The stray `> ` stays in the managed Project Skills section, which is generated and
is kept as it is, so the two rows keep it. The product `gsd` has no pinned key that the dependency-update advisory
compares, so the advisory never shows this record.

## Minimal reproduction

Run on 2026-12-06 with `gsd-core/bin/gsd-tools.cjs` of the unpacked 1.24.0 package (`<package>`) in a fresh temporary
directory. The GSD installer was not run. The draft below uses the command
`npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md` instead, which runs the same script, because the
`gsd-tools` bin of the package points at `gsd-core/bin/gsd-tools.cjs` (`package.json` of 1.24.0); `npx` was not run.

1. Create `.claude/skills/demo/SKILL.md`:

   ```text
   ---
   name: demo
   description: >
     Explain the demo skill
     on two lines.
   ---

   # Demo
   ```

2. Create `.claude/skills/literal/SKILL.md`:

   ```text
   ---
   name: literal
   description: |
     First line.
     Second line.
   ---

   # Literal
   ```

3. Run `node <package>/gsd-core/bin/gsd-tools.cjs generate-claude-md`. It generates the `skills` and `workflow`
   sections, uses the fallback text for the other four, and writes `.claude/CLAUDE.md`, whose Project Skills section
   reads:

   ```text
   <!-- GSD:skills-start source:skills/ -->

   ## Project Skills

   | Skill | Description | Path |
   |-------|-------------|------|
   | demo | > Explain the demo skill on two lines. | `.claude/skills/demo/SKILL.md` |
   | literal | \| First line. Second line. | `.claude/skills/literal/SKILL.md` |
   <!-- GSD:skills-end -->
   ```

Two more skills in the same kind of fixture: a description `>-` over two lines gives `>- Explain the chomp skill on two
lines.`, and a description on one line (`description: Explain the plain skill on one line.`) gives the text unchanged.

## Root cause

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, `extractSkillFrontmatter` (lines 480 to 510) splits the front matter
into lines. For the key `description` it assigns the raw text after the colon (line 498), which is `>` or `|` for a
block scalar, and appends every following indented line to it (lines 502 and 503). `generateSkillsSection` then
escapes backslashes and pipes, turns newlines into spaces and builds the row (lines 467 to 473, the escaping at line
470), so `|` becomes `\|`.

Source: the TypeScript lines of `src/profile-output.cts` at the v1.24.0 commit are 556 to 585 for
`extractSkillFrontmatter` and 541 to 546 for the table
([permalink](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L556-L585)).
The code is unchanged on `main` (commit `a2d97ec040`, read on 2026-12-06). On `next`, the default branch (commit
`6936743236`, read the same day), only the `cwd` parameter of the generators changed to a project context (`ctx`); the
cited logic is unchanged, and the function sits at lines 563 to 592 and the table at lines 548 to 553.

The package already has a front matter reader that parses both forms: `extractFrontmatter` in
`gsd-core/bin/lib/frontmatter.cjs` (line 778; `src/frontmatter.cts` line 792). Run on 2026-12-06 against the two
fixture files, it returns the description `Explain the demo skill on two lines.` with a trailing newline for the folded
scalar and `First line.\nSecond line.` with a trailing newline for the literal one. `profile-output.cjs` does not use
it.

## Workaround

None in code. By the author's decision of 2026-12-05, the managed sections of `.claude/CLAUDE.md` stay as they are,
and the descriptions keep their folded form, which YAML allows. A one-line `description` avoids the defect, but no file
is changed for it. No file carries a marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moves to `reported` when the issue is posted, with the issue
URL, the date and the Prior reports section already in place, and to `fixed-upstream` when a GSD release contains the
fix.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. The rows read
`| demo | Explain the demo skill on two lines. | ... |` and `| literal | First line. Second line. | ... |`, without
`>` or `\|` at the start of the description.

## Prior reports

Search of 2026-12-06, GET requests only, over the issues, pull requests and Discussions of `open-gsd/gsd-core`. The
upstream README links a Discord server, which needs an account and was not searched.

Issues, in every state, with `gh search issues --repo open-gsd/gsd-core --include-prs=false`: `generate-claude-md`
(a loose keyword match that listed the first 100 of 1625 results), `claude_md_assembly` (2 hits: #6159 and #2430),
`"CLAUDE.md link mode"` (3 hits, none about CLAUDE.md), `"@.planning/codebase"` (16 hits, none about skill
descriptions), `"folded scalar description"`, `"manually edited generate-claude-md"`, `"embed mode code block"` and
`"claude-md relative import"` (0 hits each). Three more queries found nothing: `extractSkillFrontmatter`,
`"block scalar" skill description` and `"Skipped (manually edited)"`. The exact phrase `"generate-claude-md"` through
the search API found 20 issues and 28 pull requests; none of their titles names one of the four defects of
`generate-claude-md`, and a search of their bodies for the terms of the four defects (manually edited, folded, block
scalar, `description: >`, `@.planning`, link mode, embed mode, `detectManualEdit`, `extractSkillFrontmatter`) found
nothing. Pull requests: `gh search prs --repo open-gsd/gsd-core generate-claude-md` listed none about skill
descriptions, and `extractSkillFrontmatter` found no pull request. Discussions, through the GraphQL `search` with
`type: DISCUSSION` for the same eight queries: 6 hits for `generate-claude-md` and 2 for `"@.planning/codebase"`, none
about this defect, and 0 for the rest.

Result: no duplicate. Related reports:

- [#6159](https://github.com/open-gsd/gsd-core/issues/6159), open, approved by the maintainer, no pull request yet:
  changes what `generate-claude-md` embeds by default (link mode for `stack`, `conventions` and `architecture`) and
  keeps the skills list embedded. It does not mention the description text, so it is related and not a duplicate.
- [#6921](https://github.com/open-gsd/gsd-core/issues/6921), open: `@` lines in agent bodies are not expanded by Claude
  Code. It concerns agent files, not the skills table, so it is related and not a duplicate.
- [#1098](https://github.com/open-gsd/gsd-core/issues/1098), closed, fixed by pull request #1118: moved the default
  output file to `.claude/CLAUDE.md` and guarded hand-written files. It did not touch the skills table.

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`), posted through
`https://github.com/open-gsd/gsd-core/issues/new?template=bug_report.yml` by pasting each block field into the field of
the same label. The footer closes `Additional context`, and the form appends the Privacy Checklist after it.

Status on 2026-12-06: drafted, reviewed by an independent fresh agent and revised, not published, and waiting for the
author's approval. By the author's decision of 2026-12-06 the line before the footer offers a fix pull request with a
regression test once a maintainer confirms the bug. Publication order: UP-0022, UP-0023, UP-0024, UP-0025, with
UP-0022 first because the UP-0023 and UP-0025 drafts write `#<UP-0022 issue>`, which the publisher replaces with that
issue's number before posting.

Title: bug(generate-claude-md): the Project Skills table keeps the block scalar indicator of a skill description

Form fields outside the block:

- Pre-submission checklist ticked: `I have searched existing issues and this bug has not already been reported`
- GSD Version: `1.24.0`
- Runtime: `Claude Code`
- Operating System: `macOS`
- Node.js Version: `v24.20.0`
- Shell: `/bin/zsh`
- Installation Method: `npx @opengsd/gsd-core@latest (fresh run)`
- How often does this happen?: `Every time (100% reproducible)`
- Impact: `Minor — Cosmetic or edge case`
- Privacy Checklist ticked: `I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary`
- GSD State (if relevant), Runtime settings.json (if relevant) and GSD Configuration: left empty

<!-- prettier-ignore -->
````markdown
### What happened?

`gsd-tools generate-claude-md` lists the project skills in a table and takes each description from the `description` key of the `SKILL.md` front matter. When the description is a YAML block scalar, written `description: >` (folded) or `description: |` (literal) with the text on the indented lines below, the indicator ends up in the table cell: a folded description starts with `> ` and a literal one with `\| `, which the generator escapes like any pipe. A `>-` indicator stays `>-`. A description on one line is copied as it is.

The Project Skills section as generated for the two skills of the steps below:

~~~markdown
<!-- GSD:skills-start source:skills/ -->

## Project Skills

| Skill | Description | Path |
|-------|-------------|------|
| demo | > Explain the demo skill on two lines. | `.claude/skills/demo/SKILL.md` |
| literal | \| First line. Second line. | `.claude/skills/literal/SKILL.md` |
<!-- GSD:skills-end -->
~~~

### What did you expect?

The description text without the indicator, folded into one cell: `| demo | Explain the demo skill on two lines. | ... |` and `| literal | First line. Second line. | ... |`. Both `SKILL.md` files are valid YAML, and the package's own front matter reader (`extractFrontmatter` in `gsd-core/bin/lib/frontmatter.cjs`) parses them to the text without the indicator.

### Steps to reproduce

1. In an empty directory, create `.claude/skills/demo/SKILL.md` and `.claude/skills/literal/SKILL.md` with the contents below.
2. Run `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md`.
3. Read the Project Skills section of `.claude/CLAUDE.md`.

`.claude/skills/demo/SKILL.md`:

~~~markdown
---
name: demo
description: >
  Explain the demo skill
  on two lines.
---

# Demo
~~~

`.claude/skills/literal/SKILL.md`:

~~~markdown
---
name: literal
description: |
  First line.
  Second line.
---

# Literal
~~~

### Error output / logs

$ npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md
{
  "claude_md_path": "<project>/.claude/CLAUDE.md",
  "action": "created",
  "sections_generated": [
    "skills",
    "workflow"
  ],
  "sections_fallback": [
    "project",
    "stack",
    "conventions",
    "architecture"
  ],
  "sections_skipped": [],
  "sections_total": 6,
  "profile_status": "placeholder_added",
  "message": "Generated 2/6 sections. Fallback: project, stack, conventions, architecture. Run /gsd-profile-user to unlock Developer Profile."
}
$ awk '/GSD:skills-start/,/GSD:skills-end/' .claude/CLAUDE.md
<!-- GSD:skills-start source:skills/ -->

## Project Skills

| Skill | Description | Path |
|-------|-------------|------|
| demo | > Explain the demo skill on two lines. | `.claude/skills/demo/SKILL.md` |
| literal | \| First line. Second line. | `.claude/skills/literal/SKILL.md` |
<!-- GSD:skills-end -->

### Workaround (if any)

A description on one line avoids it: `description: Explain the plain skill on one line.` appears in the table unchanged.

### Additional context

Claude Code 2.1.337 on macOS 27.2.1 (Darwin 27.2.0), Node.js v24.20.0, zsh. I first saw this with GSD 1.23.0 installed locally with `npx @opengsd/gsd-core --claude --local`, on two project skills with folded descriptions. The output above came from running `gsd-core/bin/gsd-tools.cjs` of the published 1.24.0 package with `node` in a fresh directory, the script that the `gsd-tools` bin of the package points at, so the `npx` command in the steps runs the same code. The cited code is the same in both versions.

**Analysis**

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, `extractSkillFrontmatter` (lines 480 to 510) splits the front matter into lines. For the key `description` it assigns the raw text after the colon (line 498), which is `>` or `|` for a block scalar, and appends every following indented line to it (lines 502 and 503). `generateSkillsSection` then escapes backslashes and pipes, turns newlines into spaces and builds the row (lines 467 to 473, the escaping at line 470), so `|` becomes `\|`.

The same code in the TypeScript source at the v1.24.0 commit: [`extractSkillFrontmatter`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L556-L585) (`src/profile-output.cts` lines 556 to 585) and the [table rows](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L541-L546) (lines 541 to 546).

I read the same file on `main` (commit a2d97ec04071a9d309e0304f11ba23a0c27b2631) and on `next` (commit 6936743236ceb92132d7328fc66b705097caec11) on 2026-12-06. `main` is identical to the v1.24.0 source. On `next` only the `cwd` parameter of the generators changed to a project context (`ctx`); the cited logic is unchanged, and the function sits at lines 563 to 592 and the table at lines 548 to 553.

The package already has a front matter reader that parses both forms: `extractFrontmatter` in `gsd-core/bin/lib/frontmatter.cjs` (line 778; [`src/frontmatter.cts` line 792](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/frontmatter.cts#L792)). Run against the two files above, it returns `Explain the demo skill on two lines.` for the folded scalar and `First line.` and `Second line.` on two lines for the literal one, each with a trailing newline. `profile-output.cjs` does not use it.

**Proposed fix**

Could `extractSkillFrontmatter` recognise a YAML block scalar header, that is `>` or `|` optionally followed by a chomping indicator (`-` or `+`) and an indentation digit, and drop it before it collects the continuation lines? Or could it reuse `extractFrontmatter`, which already parses these files?

**Related**

- #6159 (open, approved): changes what `generate-claude-md` embeds by default and keeps the skills list embedded. It does not mention the description text.
- #1098 (closed): moved the default output file to `.claude/CLAUDE.md` and guarded hand-written files. It did not touch the skills table.

Happy to send a fix PR with a regression test once this is confirmed.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
