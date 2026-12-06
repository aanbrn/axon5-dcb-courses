---
id: "UP-0025"
product: "gsd"
product-version: "1.24.0"
status: "open"
workaround: false
upstream: []
reported: null
updated: "2026-12-06"
---

# UP-0025: `generate-claude-md --auto` reports unedited sections as manually edited and skips them

## Symptom

`gsd-tools generate-claude-md --auto` is meant to leave the sections of `.claude/CLAUDE.md` that someone edited by hand
and to regenerate the others. It reports `Skipped (manually edited)` for sections that nobody edited, and leaves them
as they are, in two cases:

1. A section that the generator wrote itself, from a codebase document, and that is unchanged. The next `--auto` run
   skips it, because the comparison runs on the raw generated text, while the file holds the text after the Markdown
   normalisation of the write, which adds blank lines.
2. A section that still holds the fallback text that the generator wrote when its source document did not exist, once
   the source document appears. The comparison is against the new content, so the fallback text counts as an edit.

Found on 2026-12-05 while a regeneration of this repository's `.claude/CLAUDE.md` was previewed in a scratch copy:
`--auto` skipped the Stack section, which equalled the generated output, and the Conventions and Architecture sections,
which still held the fallback text after the codebase map was committed. Reproduced on 2026-12-06 with the fixture
below. The code is the same in GSD 1.23.0, the version `governance/gsd-version` pins, and in 1.24.0, the latest release
on 2026-12-06, which the reproduction used.

Impact on this repository: the managed Technology Stack, Conventions and Architecture sections stay as they are, so
they do not reflect the committed codebase map. The product `gsd` has no pinned key that the dependency-update advisory
compares, so the advisory never shows this record.

## Minimal reproduction

Run on 2026-12-06 with `gsd-core/bin/gsd-tools.cjs` of the unpacked 1.24.0 package (`<package>`) in a fresh temporary
directory with no `.planning/config.json`. The GSD installer was not run.

1. Create `.planning/codebase/STACK.md`:

   ```text
   # Technology Stack

   ## Languages

   - Kotlin 2.4

   ## Build

   - Gradle 9.9
   ```

2. Run `node <package>/gsd-core/bin/gsd-tools.cjs generate-claude-md`. It creates `.claude/CLAUDE.md`, with the stack
   section from the document and the fallback text for `project`, `conventions`, `architecture` and `skills`.
3. Run `node <package>/gsd-core/bin/gsd-tools.cjs generate-claude-md --auto` without editing anything. The output lists
   `"sections_skipped": ["stack"]` and the message:

   ```text
   Generated 1/6 sections. Fallback: project, conventions, architecture, skills. Skipped (manually edited): stack.
   ```

4. Create `.planning/codebase/CONVENTIONS.md` with the heading `# Conventions`, a `## Naming` heading and the bullet
   `- Classes use PascalCase.`, and run `--auto` again. The message is:

   ```text
   Generated 1/6 sections. Fallback: project, architecture, skills. Skipped (manually edited): stack, conventions.
   ```

The stack section on disk, as a JSON string, is
`"## Technology Stack\n\n## Languages\n\n- Kotlin 2.4\n\n## Build\n\n- Gradle 9.9"`. The body that `--auto` compares it
with, built by hand from the code (the kept lines joined by newlines after the section heading), is
`"## Technology Stack\n\n## Languages\n- Kotlin 2.4\n## Build\n- Gradle 9.9"`. After the trim and the collapse of three
newlines that `detectManualEdit` applies, the two differ from index 34 on, right after `## Languages`, where the write
inserted a blank line.

A run without `--auto` regenerates every managed section, including a section with a hand-written line: after a line
was added to the conventions section, `--auto` kept it and skipped the section, and the plain run removed it. In link
mode the fixture gives no false positive, because the body `--auto` compares is `## Technology Stack`, an empty line
and the `@` import, which the write does not change.

## Root cause

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, `detectManualEdit` (lines 275 to 281) compares the section on disk
with the expected body after `s.trim().replace(/\n{3,}/g, '\n\n')` on both sides and nothing else. The `--auto` branch
(lines 1137 to 1152) builds the expected body as the heading, an empty line and `gen.content` (lines 1139 to 1141), and
the generators return the kept lines joined by single newlines (for example lines 371, 392 and 413). The file is
written through `platformWriteSync` (line 1164), which runs `normalizeContent`, and for a Markdown file `_normalizeMd`,
before it writes: it adds a blank line after a heading and before one
(`gsd-core/bin/lib/shell-command-projection.cjs`, `_normalizeMd` lines 1187 to 1304, `normalizeContent` lines 1375 to
1388, the call in `platformWriteSync` at line 2050). So the raw body does not equal the persisted section when a
heading is followed directly by a bullet or by another heading.

The comment above `contentChangedAfterNormalize` in the same file (lines 1389 to 1402) says that any "did this write
change the file?" check must go through that seam, and cites #3685 and #3691. `detectManualEdit` does not.

The second case has a different cause: `detectManualEdit` compares the section with the content generated now, and
nothing records what the generator wrote before, so the fallback text, which differs from the new content, looks like an
edit.

Source: the TypeScript lines are `detectManualEdit` 363 to 368, the `--auto` branch 1257 to 1270 (the expected body at
1259 to 1261) and the write at 1283 in `src/profile-output.cts`, and `_normalizeMd` 1288 to 1393, `normalizeContent`
1533 to 1545, `contentChangedAfterNormalize` 1547 to 1567 and the normalisation in `platformWriteSync` at 2217 in
`src/shell-command-projection.cts`, all at the v1.24.0 commit
([permalink](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L363-L368)).
The code is unchanged on `main` (commit `a2d97ec040`, read on 2026-12-06). On `next`, the default branch (commit
`6936743236`, read the same day), only the function signatures changed from `cwd` to a project context, so the lines of
`src/profile-output.cts` move by 1 to 15, and `src/shell-command-projection.cts` is identical.

I found no documentation of what `--auto` is meant to preserve. The documented flag is `--force`, for an existing file
without GSD markers (`docs/features/configurable-claudemd-path.md`, REQ-CMDPATH-04).

## Workaround

None in code. By the author's decision of 2026-12-05, the managed Technology Stack, Conventions and Architecture
sections of `.claude/CLAUDE.md` stay as they are, and they are not regenerated. A run without `--auto` would regenerate
them, and it would also overwrite a section that was edited by hand. No file carries a marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moves to `reported` when the issue is posted, with the issue
URL, the date and the Prior reports section already in place, and to `fixed-upstream` when a GSD release contains the
fix.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. The first `--auto` run lists no skipped
section, and after `.planning/codebase/CONVENTIONS.md` is added the second one regenerates `conventions`, if the
maintainers agree that a section holding the fallback text counts as unedited. A section edited by hand still reports
`Skipped (manually edited)`.

## Prior reports

Search of 2026-12-06, GET requests only, over the issues, pull requests and Discussions of `open-gsd/gsd-core`. The
upstream README links a Discord server, which needs an account and was not searched.

Issues, in every state, with `gh search issues --repo open-gsd/gsd-core --include-prs=false`: `generate-claude-md`
(a loose keyword match that listed the first 100 of 1625 results), `claude_md_assembly` (2 hits: #6159 and #2430),
`"CLAUDE.md link mode"` (3 hits, none about CLAUDE.md), `"@.planning/codebase"` (16 hits, none about `--auto`),
`"folded scalar description"`, `"manually edited generate-claude-md"`, `"embed mode code block"` and
`"claude-md relative import"` (0 hits each). Three more queries found nothing: `detectManualEdit`,
`"Skipped (manually edited)"` and `extractSkillFrontmatter`. The exact phrase `"generate-claude-md"` through the
search API found 20 issues and 28 pull requests; none of their titles names one of the four defects of
`generate-claude-md`, and a search of their bodies for the terms of the four defects (manually edited, folded, block
scalar, `description: >`, `@.planning`, link mode, embed mode, `detectManualEdit`, `extractSkillFrontmatter`) found
nothing. Pull requests: `gh search prs --repo open-gsd/gsd-core generate-claude-md` listed none about `--auto`, and
`detectManualEdit` and `"Skipped (manually edited)"` found no pull request. Discussions, through the GraphQL `search`
with `type: DISCUSSION` for the same eight queries: 6 hits for `generate-claude-md` and 2 for `"@.planning/codebase"`,
none about this defect, and 0 for the rest.

Result: no duplicate. Related reports:

- [#6159](https://github.com/open-gsd/gsd-core/issues/6159), open, approved by the maintainer, no pull request yet:
  makes link mode the default for `stack`, `conventions` and `architecture`. In link mode the first case of this record
  does not arise, but embed stays available and is still the mode of everyone who chooses it, so it does not make this
  record a duplicate.
- [#6921](https://github.com/open-gsd/gsd-core/issues/6921), open: `@` lines in agent bodies are not expanded by Claude
  Code. It concerns agent files, not `--auto`, so it is related and not a duplicate.
- [#1098](https://github.com/open-gsd/gsd-core/issues/1098), closed, fixed by pull request #1118: guarded hand-written
  instruction files against overwrites, wired the `--force` flag and moved the default output file to
  `.claude/CLAUDE.md`. It did not touch `--auto`.

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`), posted through
`https://github.com/open-gsd/gsd-core/issues/new?template=bug_report.yml` by pasting each block field into the field of
the same label. The footer closes `Additional context`, and the form appends the Privacy Checklist after it.

Status on 2026-12-06: drafted, not yet reviewed, not published. An independent fresh-agent review runs before the author
sees it. Open question for the author: whether the issue should offer a pull request (as drafted it does not).

Title: `generate-claude-md --auto` reports unedited sections as manually edited and skips them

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

`gsd-tools generate-claude-md --auto` skips sections that nobody edited and reports them as `Skipped (manually edited)`. It happens in two cases.

- A section that the generator wrote from a codebase document and that is unchanged: the next `--auto` run skips it. The comparison runs on the raw generated text, while the file holds the text after the Markdown normalisation of the write, which adds blank lines.
- A section that still holds the fallback text that the generator wrote when its source document did not exist: once the source document appears, `--auto` skips it, because the comparison is against the new content.

In the steps below the first `--auto` run, with nothing edited, reports `Skipped (manually edited): stack.`, and after `.planning/codebase/CONVENTIONS.md` is added the second one reports `Skipped (manually edited): stack, conventions.`

The stack section on disk, as a JSON string, is `"## Technology Stack\n\n## Languages\n\n- Kotlin 2.4\n\n## Build\n\n- Gradle 9.9"`. The body that `--auto` compares it with, built by hand from the code (the kept lines joined by newlines after the section heading), is `"## Technology Stack\n\n## Languages\n- Kotlin 2.4\n## Build\n- Gradle 9.9"`. After the trim and the collapse of three newlines that `detectManualEdit` applies, the two differ from index 34 on, right after `## Languages`, where the write inserted a blank line.

### What did you expect?

An unedited section is regenerated by `--auto`, and a section that still holds the fallback text is regenerated too once its source document exists. A section edited by hand is still skipped. I found no documentation of what `--auto` is meant to preserve, and the message says `manually edited`.

### Steps to reproduce

1. In an empty directory, install GSD 1.24.0 locally with `npx @opengsd/gsd-core@1.24.0 --claude --local`.
2. Create `.planning/codebase/STACK.md` with the contents below.
3. Run `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`.
4. Run `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md --auto`, without editing anything.
5. Create `.planning/codebase/CONVENTIONS.md` with the heading `# Conventions`, a `## Naming` heading and the bullet `- Classes use PascalCase.`
6. Run `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md --auto` again.

`.planning/codebase/STACK.md`:

~~~markdown
# Technology Stack

## Languages

- Kotlin 2.4

## Build

- Gradle 9.9
~~~

### Error output / logs

$ node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md
{
  "claude_md_path": "<project>/.claude/CLAUDE.md",
  "action": "created",
  "sections_generated": [
    "stack",
    "workflow"
  ],
  "sections_fallback": [
    "project",
    "conventions",
    "architecture",
    "skills"
  ],
  "sections_skipped": [],
  "sections_total": 6,
  "profile_status": "placeholder_added",
  "message": "Generated 2/6 sections. Fallback: project, conventions, architecture, skills. Run /gsd-profile-user to unlock Developer Profile."
}

$ node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md --auto
{
  "claude_md_path": "<project>/.claude/CLAUDE.md",
  "action": "updated",
  "sections_generated": [
    "workflow"
  ],
  "sections_fallback": [
    "project",
    "conventions",
    "architecture",
    "skills"
  ],
  "sections_skipped": [
    "stack"
  ],
  "sections_total": 6,
  "profile_status": "exists",
  "message": "Generated 1/6 sections. Fallback: project, conventions, architecture, skills. Skipped (manually edited): stack."
}

$ node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md --auto
{
  "claude_md_path": "<project>/.claude/CLAUDE.md",
  "action": "updated",
  "sections_generated": [
    "workflow"
  ],
  "sections_fallback": [
    "project",
    "architecture",
    "skills"
  ],
  "sections_skipped": [
    "stack",
    "conventions"
  ],
  "sections_total": 6,
  "profile_status": "exists",
  "message": "Generated 1/6 sections. Fallback: project, architecture, skills. Skipped (manually edited): stack, conventions."
}

### Workaround (if any)

A run without `--auto` regenerates every managed section, including a section with a hand-written line: after I added a line to the conventions section of a fixture, `--auto` kept it and skipped the section, and the plain run removed it. That makes the plain run an unsafe workaround for a file with real edits. I did not try `--force`: by the code it matters only for a file without GSD markers. In my project I have not changed anything and I leave the generated sections as they are.

### Additional context

Claude Code 2.1.337 on macOS 27.2.1 (Darwin 27.2.0), Node.js v24.20.0, zsh. I first saw this with GSD 1.23.0 installed locally with `npx @opengsd/gsd-core --claude --local`, on a real project: `--auto` skipped the stack section, which equalled the generated output, and the conventions and architecture sections, which still held the fallback text after a codebase map was committed. I reproduced it with 1.24.0 by running `gsd-core/bin/gsd-tools.cjs` of the published package in a fresh directory, without running the installer, and the steps above assume the layout of my 1.23.0 local install, where the script sits at `.claude/gsd-core/bin/`. The cited code is the same in both versions.

**Analysis**

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, `detectManualEdit` (lines 275 to 281) compares the section on disk with the expected body after `s.trim().replace(/\n{3,}/g, '\n\n')` on both sides and nothing else. The `--auto` branch (lines 1137 to 1152) builds the expected body as the heading, an empty line and `gen.content` (lines 1139 to 1141), and the generators return the kept lines joined by single newlines (for example lines 371, 392 and 413). The file is written through `platformWriteSync` (line 1164), which runs `normalizeContent` and, for a Markdown file, `_normalizeMd` before it writes. In `gsd-core/bin/lib/shell-command-projection.cjs` that is `_normalizeMd` (lines 1187 to 1304), `normalizeContent` (lines 1375 to 1388) and the call in `platformWriteSync` (line 2050). `_normalizeMd` adds a blank line after a heading and before one, so the raw body does not equal the persisted section when a heading is followed directly by a bullet or by another heading.

The comment above `contentChangedAfterNormalize` in the same file (lines 1389 to 1402) says that any "did this write change the file?" check must go through that seam, and cites #3685 and #3691. `detectManualEdit` does not.

The second case has a different cause: `detectManualEdit` compares the section with the content generated now, and nothing records what the generator wrote before, so the fallback text, which differs from the new content, looks like an edit.

The same code in the TypeScript source at the v1.24.0 commit: [`detectManualEdit`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L363-L368) (`src/profile-output.cts` lines 363 to 368), the [`--auto` branch](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1257-L1270) (lines 1257 to 1270), [`contentChangedAfterNormalize`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1547-L1567) (`src/shell-command-projection.cts` lines 1547 to 1567), [`_normalizeMd`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1288-L1393) (lines 1288 to 1393) and the [normalisation in `platformWriteSync`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L2217) (line 2217).

I read the same files on `main` (commit a2d97ec04071a9d309e0304f11ba23a0c27b2631) and on `next` (commit 6936743236ceb92132d7328fc66b705097caec11) on 2026-12-06. `main` is identical to the v1.24.0 source. On `next` only the function signatures of `src/profile-output.cts` changed from `cwd` to a project context, which moves its later lines by up to 15, and `src/shell-command-projection.cts` is identical.

**Proposed fix**

Could `detectManualEdit` compare both sides through the normalisation seam, for example `contentChangedAfterNormalize(outputPath, currentSection, expectedBody)`, which already answers whether the persisted bytes would differ? I have not tried it. For the fallback case, should a section that equals the fallback text count as unedited, so that `--auto` regenerates it once a source document exists? Or is the intent that `--auto` never touches a section whose content differs from what it would write now, and the fallback text should carry a marker that tells it apart from an edit?

**Related**

- #6159 (open, approved): makes link mode the default for `stack`, `conventions` and `architecture`. In link mode the first case does not arise, which I checked in a fixture, because the expected body is the heading, an empty line and the `@` import, which the write does not change. Embed stays available.
- #1098 (closed): guarded hand-written instruction files against overwrites, wired the `--force` flag and moved the default output file to `.claude/CLAUDE.md`. It did not touch `--auto`.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
