---
id: "UP-0022"
product: "gsd"
product-version: "1.24.0"
status: "open"
workaround: false
upstream: []
reported: null
updated: "2026-12-06"
---

# UP-0022: `generate-claude-md` link mode writes `@` imports relative to the project root, which load nothing from `.claude/CLAUDE.md`

## Symptom

`gsd-tools generate-claude-md` in link mode (`claude_md_assembly.mode` set to `link`, or
`claude_md_assembly.blocks.<section>` for single sections) writes each managed section as an `@` import with the path of
the planning document relative to the project root, for example `@.planning/codebase/STACK.md`. The path is the same
whatever directory the output file is in. Claude Code resolves a relative import against the file that contains it, not
against the working directory. The default output file is `.claude/CLAUDE.md`, so the import points at
`.claude/.planning/codebase/STACK.md`, which does not exist, and the document never loads. Every project that keeps the
default output path is affected.

Found on 2026-12-05 while a regeneration of this repository's `.claude/CLAUDE.md` was previewed in a scratch copy
(`claude_md_path` is `./.claude/CLAUDE.md` in `.planning/config.json`), and reproduced on 2026-12-06 with the fixture
below. The code is the same in GSD 1.23.0, the version `governance/gsd-version` pins, and in 1.24.0, the latest release
on 2026-12-06, which the reproduction used.

Impact on this repository: link mode would keep the Technology Stack, Conventions and Architecture sections short, and
the managed sections cannot move to it while the imports load nothing. The managed sections stay as they are, and the
todo that tracks the four `generate-claude-md` defects adopts link mode once it is fixed. The product `gsd` has no
pinned key that the dependency-update advisory compares, so the advisory never shows this record.

## Minimal reproduction

Run on 2026-12-06 with `gsd-core/bin/gsd-tools.cjs` of the unpacked 1.24.0 package (`<package>`) in a fresh temporary
directory. The GSD installer was not run.

1. Create `.planning/PROJECT.md` with the heading `# Demo Project` and a `## What This Is` section of one sentence,
   `.planning/codebase/STACK.md` with the heading `# Technology Stack`, a `## Languages` heading and the bullet
   `- Kotlin 2.4`, and `.planning/config.json` with `{"claude_md_assembly": {"mode": "link"}}`.
2. Run `node <package>/gsd-core/bin/gsd-tools.cjs generate-claude-md`. It reports:

   ```text
   {
     "claude_md_path": "<project>/.claude/CLAUDE.md",
     "action": "created",
     "sections_generated": [
       "project",
       "stack",
       "workflow"
     ],
     "sections_fallback": [
       "conventions",
       "architecture",
       "skills"
     ],
     "sections_skipped": [],
     "sections_total": 6,
     "profile_status": "placeholder_added",
     "message": "Generated 3/6 sections. Fallback: conventions, architecture, skills. Run /gsd-profile-user to unlock Developer Profile."
   }
   ```

3. `grep -n '^@' .claude/CLAUDE.md` prints `5:@.planning/PROJECT.md` and `12:@.planning/codebase/STACK.md`.
4. `find .claude .planning -type f | sort` lists `.claude/CLAUDE.md`, `.planning/PROJECT.md`,
   `.planning/codebase/STACK.md` and `.planning/config.json`, so nothing sits at `.claude/.planning/`, where the import
   points from `.claude/`.

Two more fixtures with the same files and one more key in the configuration. With
`"claude_md_path": "./.claude/CLAUDE.md"` the file and the two import lines are the same. With
`"claude_md_path": "./CLAUDE.md"` the project root file gets the same two import lines, and the files they name exist
next to it.

## Root cause

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0 every generator returns a root-relative `linkPath`:
`.planning/PROJECT.md` (line 335), `.planning/codebase/STACK.md` or `.planning/research/STACK.md` (lines 343 and 347),
`.planning/codebase/CONVENTIONS.md` (line 393) and `.planning/codebase/ARCHITECTURE.md` (line 414).
`buildSectionContent` (lines 1085 to 1091) writes `@${gen.linkPath}` unchanged, whatever directory `outputPath` (line
1075, default `.claude/CLAUDE.md` at line 1045) is in, and the `--auto` branch builds the same string as the expected
body (lines 1139 to 1141).

Source: the TypeScript lines of `src/profile-output.cts` at the v1.24.0 commit are 418, 427 to 431, 466 and 483 for the
link paths, 1161 for the default output path, 1203 to 1209 for `buildSectionContent` and 1259 to 1261 for the expected
body
([permalink](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1203-L1209)).
The code is unchanged on `main` (commit `a2d97ec040`, read on 2026-12-06). On `next`, the default branch (commit
`6936743236`, read the same day), only the signatures changed from `cwd` to a project context, and the same logic sits
at lines 1218 to 1224 and 1274 to 1276.

The Claude Code documentation (https://code.claude.com/docs/en/memory, fetched on 2026-12-06) says: "A project CLAUDE.md
can be stored in either `./CLAUDE.md` or `./.claude/CLAUDE.md`." and "Relative paths resolve relative to the file
containing the import, not the working directory." An import in a project-level memory file counts as external, and
triggers an approval dialog, when its path resolves outside the working directory.

The GSD configuration reference describes link mode as writing "`@.planning/<source-path>` instead" of the content,
where "Claude Code expands the reference at runtime" (`docs/CONFIGURATION.md`, row `claude_md_assembly.mode`, line 200
at the v1.24.0 commit), and the feature page documents `claude_md_path` as defaulting to `./.claude/CLAUDE.md`
(`docs/features/configurable-claudemd-path.md`, REQ-CMDPATH-01). With that default the documented import does not
expand.

## Workaround

None in code. By the author's decision of 2026-12-05, the managed Technology Stack, Conventions and Architecture
sections of `.claude/CLAUDE.md` stay as they are, in embed mode, and no file adopts link mode until the imports resolve.
No file carries a marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moves to `reported` when the issue is posted, with the issue
URL, the date and the Prior reports section already in place, and to `fixed-upstream` when a GSD release contains the
fix.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. The import lines in `.claude/CLAUDE.md`
name the documents as seen from `.claude/`, for example `@../.planning/codebase/STACK.md`, and the file that such a
line names exists. With `claude_md_path` set to `./CLAUDE.md` the lines stay `@.planning/...`.

## Prior reports

Search of 2026-12-06, GET requests only, over the issues, pull requests and Discussions of `open-gsd/gsd-core`. The
upstream README links a Discord server, which needs an account and was not searched.

Issues, in every state, with `gh search issues --repo open-gsd/gsd-core --include-prs=false`: `generate-claude-md`
(a loose keyword match that listed the first 100 of 1625 results), `claude_md_assembly` (2 hits: #6159 and #2430),
`"CLAUDE.md link mode"` (3 hits, none about CLAUDE.md), `"@.planning/codebase"` (16 hits, none about imports in a
generated CLAUDE.md except #6159), `"folded scalar description"`, `"manually edited generate-claude-md"`,
`"embed mode code block"` and `"claude-md relative import"` (0 hits each). The exact phrase `"generate-claude-md"`
through the search API found 20 issues and 28 pull requests; none of their titles names one of the four defects of
`generate-claude-md`, and a search of their bodies for the terms of the four defects (manually edited, folded, block
scalar, `description: >`, `@.planning`, link mode, embed mode, `detectManualEdit`, `extractSkillFrontmatter`) found
nothing. Pull requests: `gh search prs --repo open-gsd/gsd-core generate-claude-md` listed none about link-mode paths.
Discussions, through the GraphQL `search` with `type: DISCUSSION` for the same eight queries: 6 hits
for `generate-claude-md` and 2 for `"@.planning/codebase"`, none about this defect, and 0 for the rest.

Result: no duplicate. Related reports:

- [#6159](https://github.com/open-gsd/gsd-core/issues/6159), open, approved by the maintainer, no pull request yet:
  makes link mode the default for `stack`, `conventions` and `architecture`. Its default would write the imports of this
  record into `.claude/CLAUDE.md`, so the two meet; it does not mention the path resolution.
- [#6921](https://github.com/open-gsd/gsd-core/issues/6921), open: `@` lines in agent bodies are not expanded by Claude
  Code. It concerns agent files, not the generated CLAUDE.md, so it is related and not a duplicate.
- [#1098](https://github.com/open-gsd/gsd-core/issues/1098), closed, fixed by pull request #1118: moved the default
  output file to `.claude/CLAUDE.md`, which is why root-relative imports no longer resolve for the default path.

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`), posted through
`https://github.com/open-gsd/gsd-core/issues/new?template=bug_report.yml` by pasting each block field into the field of
the same label. The footer closes `Additional context`, and the form appends the Privacy Checklist after it.

Status on 2026-12-06: drafted, not yet reviewed, not published. An independent fresh-agent review runs before the author
sees it. Open question for the author: whether the issue should offer a pull request (as drafted it does not).

Title: `generate-claude-md` link mode writes `@` imports relative to the project root, which load nothing from `.claude/CLAUDE.md`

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
- GSD State (if relevant) and Runtime settings.json (if relevant): left empty

<!-- prettier-ignore -->
````markdown
### What happened?

`gsd-tools generate-claude-md` in link mode (`claude_md_assembly.mode` set to `link`, or `claude_md_assembly.blocks.<section>` for single sections) writes each managed section as an `@` import with the path of the planning document relative to the project root, for example `@.planning/codebase/STACK.md`. The path is the same whatever directory the output file is in. With the default output file `.claude/CLAUDE.md`, Claude Code resolves the import against `.claude/`, where `.planning/codebase/STACK.md` does not exist, so the document is never loaded.

### What did you expect?

Imports that Claude Code resolves to the generated documents from the directory of the file that holds them, for example `@../.planning/codebase/STACK.md` in `.claude/CLAUDE.md` and the unchanged `@.planning/codebase/STACK.md` in a root `CLAUDE.md`.

The Claude Code memory documentation (https://code.claude.com/docs/en/memory) says: "A project CLAUDE.md can be stored in either `./CLAUDE.md` or `./.claude/CLAUDE.md`." and "Relative paths resolve relative to the file containing the import, not the working directory."

The GSD configuration reference describes link mode as writing "`@.planning/<source-path>` instead" of the content, where "Claude Code expands the reference at runtime" (`docs/CONFIGURATION.md`, row `claude_md_assembly.mode`), and the feature page documents `claude_md_path` as defaulting to `./.claude/CLAUDE.md` (`docs/features/configurable-claudemd-path.md`, REQ-CMDPATH-01). With that default the documented import does not expand.

### Steps to reproduce

1. In an empty directory, install GSD 1.24.0 locally with `npx @opengsd/gsd-core@1.24.0 --claude --local`.
2. Create `.planning/PROJECT.md` with the heading `# Demo Project` and a `## What This Is` section of one sentence.
3. Create `.planning/codebase/STACK.md` with the heading `# Technology Stack`, a `## Languages` heading and the bullet `- Kotlin 2.4`.
4. Create `.planning/config.json` with `{"claude_md_assembly": {"mode": "link"}}`.
5. Run `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`.
6. Run `grep -n '^@' .claude/CLAUDE.md`.
7. Run `find .claude .planning -type f | sort`.

### Error output / logs

$ node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md
{
  "claude_md_path": "<project>/.claude/CLAUDE.md",
  "action": "created",
  "sections_generated": [
    "project",
    "stack",
    "workflow"
  ],
  "sections_fallback": [
    "conventions",
    "architecture",
    "skills"
  ],
  "sections_skipped": [],
  "sections_total": 6,
  "profile_status": "placeholder_added",
  "message": "Generated 3/6 sections. Fallback: conventions, architecture, skills. Run /gsd-profile-user to unlock Developer Profile."
}
$ grep -n '^@' .claude/CLAUDE.md
5:@.planning/PROJECT.md
12:@.planning/codebase/STACK.md
$ find .claude .planning -type f | sort
.claude/CLAUDE.md
.planning/PROJECT.md
.planning/codebase/STACK.md
.planning/config.json

### GSD Configuration

{"claude_md_assembly": {"mode": "link"}}

### Workaround (if any)

Embed mode, the default, which writes the content instead of an import. Setting `claude_md_path` to `./CLAUDE.md` at the project root also works as far as the paths go: the root file gets the same `@.planning/...` lines, and the files they name exist next to it. I have not changed my configuration and I leave the generated sections as they are.

### Additional context

Claude Code 2.1.337 on macOS 27.2.1 (Darwin 27.2.0), Node.js v24.20.0, zsh. I first saw this with GSD 1.23.0 installed locally with `npx @opengsd/gsd-core --claude --local`. I reproduced it with 1.24.0 by running `gsd-core/bin/gsd-tools.cjs` of the published package in a fresh directory, without running the installer, and the steps above assume the layout of my 1.23.0 local install, where the script sits at `.claude/gsd-core/bin/`. I did not run Claude Code against the generated file: that imports resolve against the importing file is taken from the documentation quoted above.

**Analysis**

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, every section generator returns a root-relative `linkPath`: `.planning/PROJECT.md` (line 335), `.planning/codebase/STACK.md` or `.planning/research/STACK.md` (lines 343 and 347), `.planning/codebase/CONVENTIONS.md` (line 393) and `.planning/codebase/ARCHITECTURE.md` (line 414). `buildSectionContent` (lines 1085 to 1091) writes `@${gen.linkPath}` unchanged, whatever directory `outputPath` is in (line 1075, default `.claude/CLAUDE.md` at line 1045), and the `--auto` branch builds the same string as the expected body (lines 1139 to 1141).

The same lines in the TypeScript source at the v1.24.0 commit: [link paths](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L418) (`src/profile-output.cts` lines 418, 427 to 431, 466 and 483), [default output path](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1161), [`buildSectionContent`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1203-L1209) and the [`--auto` expected body](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1259-L1261).

I read the same file on `main` (commit a2d97ec04071a9d309e0304f11ba23a0c27b2631) and on `next` (commit 6936743236ceb92132d7328fc66b705097caec11) on 2026-12-06. `main` is identical to the v1.24.0 source. On `next` only the function signatures changed from `cwd` to a project context, and the same logic sits at lines 1218 to 1224 and 1274 to 1276.

**Proposed fix**

Would it be right to write the import as the path from the directory of the output file to the document, for example `path.relative(path.dirname(outputPath), path.join(cwd, gen.linkPath))` with forward slashes, and to use the same value in `buildSectionContent` and in the `--auto` expected body? For `.claude/CLAUDE.md` that gives `@../.planning/codebase/STACK.md`, and for a root `CLAUDE.md` it keeps `@.planning/codebase/STACK.md`. A test for the default `.claude/CLAUDE.md` would pin it.

**Related**

- #6159 (open, approved): makes link mode the default for `stack`, `conventions` and `architecture`. With the default output file `.claude/CLAUDE.md`, that default would write the imports described here, and it does not mention how Claude Code resolves them.
- #1098 (closed): moved the default output file from the repository root to `.claude/CLAUDE.md`, the move after which a root-relative import no longer resolves for the default path.
- #6921 (open): `@` lines in agent bodies are not expanded by Claude Code. That concerns agent files, not the generated instruction file.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
