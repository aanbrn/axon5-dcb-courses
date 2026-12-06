---
id: "UP-0023"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7038"]
reported: "2026-12-06"
updated: "2026-12-06"
---

# UP-0023: `generate-claude-md` embed mode drops prose, list continuation lines and the contents of fenced blocks from codebase documents

## Symptom

In embed mode, the default, `gsd-tools generate-claude-md` writes the Technology Stack, Conventions and Architecture
sections as a summary of `.planning/codebase/STACK.md`, `CONVENTIONS.md` and `ARCHITECTURE.md`. The summary keeps only
the headings that are not level-one headings, the lines that start with `- ` or `* `, the table rows and, for
Architecture, the lines that start with three backticks. Every other line is dropped. The fixture below loses prose
paragraphs, the numbered list, the indented continuation line of a bullet (the bullet stops in the middle of its
sentence), a bold label that groups bullets, and the contents of fenced blocks: Architecture keeps an empty fenced
block, and Conventions drops the fenced block altogether. A document in which the filter keeps nothing is embedded
whole, level one heading included, so what a document loses depends on whether it holds a single bullet.

Found on 2026-12-05 while a regeneration of this repository's `.claude/CLAUDE.md` was previewed in a scratch copy: the
"System Overview" of `.planning/codebase/ARCHITECTURE.md` became an empty fenced block and "Layers" lost its structure,
so the managed Architecture section was not regenerated. Reproduced on 2026-12-06 with the fixture below. The code is
the same in GSD 1.23.0, the version `governance/gsd-version` pins, and in 1.24.0, the latest release on 2026-12-06,
which the reproduction used.

Impact on this repository: the managed Technology Stack, Conventions and Architecture sections stay as they are, so
they do not reflect the committed codebase map. The product `gsd` has no pinned key that the dependency-update advisory
compares, so the advisory never shows this record.

## Minimal reproduction

Run on 2026-12-06 with `gsd-core/bin/gsd-tools.cjs` of the unpacked 1.24.0 package (`<package>`) in a fresh temporary
directory with no `.planning/config.json`. The GSD installer was not run. The draft below uses the command
`npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md` instead, which runs the same script, because the
`gsd-tools` bin of the package points at `gsd-core/bin/gsd-tools.cjs` (`package.json` of 1.24.0); `npx` was not run.

1. Create `.planning/PROJECT.md` with the heading `# Demo Project` and a `## What This Is` section of one sentence.
2. Create `.planning/codebase/ARCHITECTURE.md`:

   ````text
   # Architecture

   ## System Overview

   The demo system has two parts. The writer part accepts commands and the reader part answers queries.

   ```text
   client --> writer --> store
   client --> reader --> store
   ```

   ## Layers

   **Request path:**
   - Presentation: handles requests and
     hands them to the application layer.
   - Application: runs use cases.

   1. Request arrives.
   2. Use case runs.
   ````

3. Create `.planning/codebase/CONVENTIONS.md`:

   ````text
   # Conventions

   ## Naming

   Names use camel case.

   - Classes use PascalCase.

   ```kotlin
   class DemoService
   ```
   ````

4. Create `.planning/codebase/STACK.md`:

   ```text
   # Technology Stack

   ## Languages

   Kotlin is the main language of the demo.

   | Name | Version |
   |------|---------|
   | Kotlin | 2.4 |
   ```

5. Run `node <package>/gsd-core/bin/gsd-tools.cjs generate-claude-md`. It generates five of six sections, with a fallback
   for `skills` only, and writes `.claude/CLAUDE.md`, whose three sections read:

   ````text
   <!-- GSD:stack-start source:codebase/STACK.md -->

   ## Technology Stack

   ## Languages

   | Name | Version |
   |------|---------|
   | Kotlin | 2.4 |
   <!-- GSD:stack-end -->

   <!-- GSD:conventions-start source:CONVENTIONS.md -->

   ## Conventions

   ## Naming

   - Classes use PascalCase.

   <!-- GSD:conventions-end -->

   <!-- GSD:architecture-start source:ARCHITECTURE.md -->

   ## Architecture

   ## System Overview

   ```text

   ```

   ## Layers

   - Presentation: handles requests and
   - Application: runs use cases.

   <!-- GSD:architecture-end -->
   ````

Lost: in Stack the sentence under `## Languages`; in Conventions the sentence under `## Naming` and the whole `kotlin`
block; in Architecture the paragraph and both diagram lines under `## System Overview` (the empty fence stays), the
`**Request path:**` label, the continuation line of the first bullet and the numbered list.

A second fixture shows the all-or-nothing behaviour. A `CONVENTIONS.md` of a heading, `Names use camel case.` and `Tests
live next to the code.` as two paragraphs gives a section that holds both paragraphs and the `# Conventions` heading,
which lands below the `## Conventions` section heading (rerun on 2026-12-06). Adding the bullet
`- Classes use PascalCase.` to the same file gives a section that holds only the bullet.

## Root cause

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0 the filter loops of `generateStackSection` (lines 355 to 370, the
result at line 371), `generateConventionsSection` (lines 383 to 391, result at line 392) and
`generateArchitectureSection` (lines 404 to 412, result at line 413) test each line of the document. A line that starts
with `#` is kept when it is not a level-one heading (the Stack loop also keeps one once something was kept), and a line
that starts with `- ` or `* ` or with `|` is kept. Architecture also keeps a line that starts with three backticks.
Every other line is dropped, blank lines included, and the loop has no notion of a block, so a fence line is kept
without its contents, a bullet without its continuation lines and a numbered list not at all. The result is
`summaryLines.join` when anything was kept and `content.trim()` otherwise.

Source: the TypeScript lines of `src/profile-output.cts` at the v1.24.0 commit are 439 to 448 for Stack, 461 to 465 for
Conventions and 478 to 482 for Architecture
([permalink](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L478-L482)).
The code is unchanged on `main` (commit `a2d97ec040`, read on 2026-12-06). On `next`, the default branch (commit
`6936743236`, read the same day), the generators and the command functions take a project context (`ctx`) instead of
`cwd`; the cited logic is unchanged, and the loops sit at lines 442 to 451, 465 to 469 and 483 to 487.

The configuration reference says that `embed`, the default, "inlines content between GSD markers"
(`docs/CONFIGURATION.md`, row `claude_md_assembly.mode`, line 200 at the v1.24.0 commit). The code calls the result a
summary, and no document describes which parts of a codebase document it keeps.

## Workaround

None in code. By the author's decision of 2026-12-05, the managed Technology Stack, Conventions and Architecture
sections of `.claude/CLAUDE.md` stay as they are, and they are not regenerated from the codebase map. No file carries a
marker for this record.

The draft names link mode with `claude_md_path` set to `./CLAUDE.md` as a partial workaround. Link mode with the default
`.claude/CLAUDE.md` writes imports that do not resolve (UP-0022), so the draft says so and cites that issue.

## Removal criteria

Not applicable while there is no workaround. The record moved to `reported` on 2026-12-06, when the issue was posted,
and moves to `fixed-upstream` when a GSD release contains the fix.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. The maintainer chose a block-aware summary
on 2026-12-06, so the sections stay summaries in which every fenced block is kept whole or left out whole, with no empty
or unclosed fence. Every kept bullet or numbered item keeps its continuation lines, no level-one heading appears below
the section heading, and a document of which nothing is kept has the same shape as one of which something is kept. Table
rows and headings are kept as before, and the documentation of `claude_md_assembly.mode` in the release says what embed
mode keeps.

## Prior reports

Search of 2026-12-06, GET requests only, over the issues, pull requests and Discussions of `open-gsd/gsd-core`. The
upstream README links a Discord server, which needs an account and was not searched.

Issues, in every state, with `gh search issues --repo open-gsd/gsd-core --include-prs=false`: `generate-claude-md`
(a loose keyword match that listed the first 100 of 1625 results), `claude_md_assembly` (2 hits: #6159 and #2430),
`"CLAUDE.md link mode"` (3 hits, none about CLAUDE.md), `"@.planning/codebase"` (16 hits, none about the content of a
generated CLAUDE.md except #6159), `"folded scalar description"`, `"manually edited generate-claude-md"`,
`"embed mode code block"` and `"claude-md relative import"` (0 hits each). The exact phrase `"generate-claude-md"`
through the search API found 20 issues and 28 pull requests; none of their titles names one of the four defects of
`generate-claude-md`, and a search of their bodies for the terms of the four defects (manually edited, folded, block
scalar, `description: >`, `@.planning`, link mode, embed mode, `detectManualEdit`, `extractSkillFrontmatter`) found
nothing. Pull requests: `gh search prs --repo open-gsd/gsd-core generate-claude-md` listed none about the content of the
embedded sections. Discussions, through the GraphQL `search` with `type: DISCUSSION` for the same eight queries: 6 hits
for `generate-claude-md` and 2 for `"@.planning/codebase"`, none about this defect, and 0 for the rest.

Result: no duplicate. Related reports:

- [#6159](https://github.com/open-gsd/gsd-core/issues/6159), open, approved by the maintainer, no pull request yet:
  makes link mode the default for `stack`, `conventions` and `architecture` and keeps `embed` available. It calls the
  embedded sections summaries and wants them shorter, and it does not mention what the summary drops, so it is related
  and not a duplicate.
- [#6921](https://github.com/open-gsd/gsd-core/issues/6921), open: `@` lines in agent bodies are not expanded by Claude
  Code. It concerns agent files, not the generated CLAUDE.md, so it is related and not a duplicate.
- [#1098](https://github.com/open-gsd/gsd-core/issues/1098), closed, fixed by pull request #1118: asked that
  `generate-claude-md` stop writing broad project detail into `CLAUDE.md`, and moved the default output file to
  `.claude/CLAUDE.md`. It did not change what the summary keeps.

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`), posted through
`https://github.com/open-gsd/gsd-core/issues/new?template=bug_report.yml` by pasting each block field into the field of
the same label. The footer closes `Additional context`, and the form appends the Privacy Checklist after it.

Status on 2026-12-06: posted as [open-gsd/gsd-core#7038](https://github.com/open-gsd/gsd-core/issues/7038) with
`gh issue create`, after two independent reviews by fresh agents and the author's approval of the text. The issue was
created from the command line instead of through the form named above, so its body writes out the layout of the form:
every field as a `### <label>` section in the order of the form, the log in a `shell` fence as the `render` attribute of
the form produces it, the configuration field empty, `_No response_` in each empty field and the Privacy Checklist last.
The title line and the block below match the posted title and body field for field, read back with
`gh issue view 7038 -R open-gsd/gsd-core --json title,body` on 2026-12-06. The reference to the UP-0022 issue in the
`Workaround (if any)` field was filled in as #7037 before posting, and the block below carries #7037. Because a
non-collaborator cannot add labels with `gh issue create`, the form's `bug` label could not be set and is left to the
maintainers. Read back with `gh issue view 7038 -R open-gsd/gsd-core --json labels` on 2026-12-06, the issue carried the
label `needs-triage` and no other, added automatically by `github-actions[bot]` within seconds of creation, as the
events of the issue show. By the author's decision of 2026-12-06 the line before the footer offers a fix pull request
with a regression test once a maintainer confirms the bug.

Maintainer triage on 2026-12-06 ([comment](https://github.com/open-gsd/gsd-core/issues/7038#issuecomment-7458826846)),
which the comment marks as generated by AI during triage: read back on 2026-12-06 from the labels and the events of the
issue, the maintainer removed `needs-triage` and set `bug` and `confirmed-bug`. The triage reproduced the bug on `next`
at `f7e5620ce6` with the issue's `ARCHITECTURE.md`: the embedded Architecture section holds an empty `text` fenced
block, a bullet cut at `handles requests and`, and no paragraph, `**Request path:**` label or numbered list. Root cause
as the comment gives it: the Stack, Conventions and Architecture generators are line filters with no notion of a block
(`src/profile-output.cts:439-452`, `src/profile-output.cts:463-470`, `src/profile-output.cts:481-488`), and a document
of which the filter keeps nothing is embedded whole with its level-one heading. The filter dates from `4cf6c04a3e`
(#1084). Desired behaviour in the Agent Brief, where the maintainer chose a block-aware summary over embedding whole
documents: a fenced block is kept whole or omitted whole, a list item, bulleted or numbered, keeps its continuation
lines, the level-one heading never appears below the section heading, and the documentation says what embed keeps.
Acceptance: no emitted fenced block is empty or unclosed, no kept item loses continuation lines, a document of which
nothing is kept has the same shape as one of which something is kept, table rows and headings are kept as before, and
link mode and the fallback text are unchanged. The comment puts the default mode flip (#6159), the link-mode import
paths (#7037) and the `--auto` comparison (#7040) out of scope.

No answer in the issue is due under the ADR-0013 amendment of 2026-11-28, because the comment contains no question,
request or decision awaiting the author; the fix pull request is the next upstream text. Author decision of 2026-12-06:
prepare a fix pull request for each of the four issues, in the order #7039, #7040, #7037 and #7038 (UP-0024, UP-0025,
UP-0022 and UP-0023), each through the pull request steps of ADR-0013 and with the author's approval before publication.
The record stays `reported`, because the lifecycle of ADR-0013 has no state for a confirmed bug.

Title: bug(generate-claude-md): embed mode drops prose, list continuation lines and the contents of fenced blocks from codebase documents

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

In embed mode, the default, `gsd-tools generate-claude-md` writes the Technology Stack, Conventions and Architecture sections as a summary of `.planning/codebase/STACK.md`, `CONVENTIONS.md` and `ARCHITECTURE.md`. The summary keeps only the headings that are not level-one headings, the lines that start with `- ` or `* `, the table rows and, for Architecture, the lines that start with three backticks. Every other line is dropped, so the summary cuts content in the middle of a block.

With the three documents of the steps below, the generated sections lose:

- In Stack: the sentence under `## Languages`.
- In Conventions: the sentence under `## Naming` and the whole `kotlin` fenced block.
- In Architecture:
  - the paragraph under `## System Overview`
  - both diagram lines, so an empty fenced block stays
  - the `**Request path:**` label
  - the continuation line of the first bullet, so the bullet stops in the middle of its sentence
  - the numbered list

The three sections as generated:

~~~markdown
<!-- GSD:stack-start source:codebase/STACK.md -->

## Technology Stack

## Languages

| Name | Version |
|------|---------|
| Kotlin | 2.4 |
<!-- GSD:stack-end -->

<!-- GSD:conventions-start source:CONVENTIONS.md -->

## Conventions

## Naming

- Classes use PascalCase.

<!-- GSD:conventions-end -->

<!-- GSD:architecture-start source:ARCHITECTURE.md -->

## Architecture

## System Overview

```text

```

## Layers

- Presentation: handles requests and
- Application: runs use cases.

<!-- GSD:architecture-end -->
~~~

A document in which the filter keeps no line is embedded whole, level-one heading included. A `CONVENTIONS.md` of a heading and two paragraphs gives a section with both paragraphs and the `# Conventions` heading, which lands below the `## Conventions` section heading, and the same file with one bullet added gives a section with only the bullet. So what a document loses depends on whether it holds a single bullet.

### What did you expect?

An embedded section that keeps what the document says, or at least a summary that never cuts a block: a fenced block kept whole or left out whole, and a bullet kept with its continuation lines. The configuration reference says that `embed`, the default, "inlines content between GSD markers" (`docs/CONFIGURATION.md`, row `claude_md_assembly.mode`).

### Steps to reproduce

1. In an empty directory, create `.planning/PROJECT.md` with the heading `# Demo Project` and a `## What This Is` section of one sentence.
2. Create `.planning/codebase/ARCHITECTURE.md`, `.planning/codebase/CONVENTIONS.md` and `.planning/codebase/STACK.md` with the contents below.
3. Run `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md`.
4. Read the Stack, Conventions and Architecture sections of `.claude/CLAUDE.md`.

`.planning/codebase/ARCHITECTURE.md`:

~~~markdown
# Architecture

## System Overview

The demo system has two parts. The writer part accepts commands and the reader part answers queries.

```text
client --> writer --> store
client --> reader --> store
```

## Layers

**Request path:**
- Presentation: handles requests and
  hands them to the application layer.
- Application: runs use cases.

1. Request arrives.
2. Use case runs.
~~~

`.planning/codebase/CONVENTIONS.md`:

~~~markdown
# Conventions

## Naming

Names use camel case.

- Classes use PascalCase.

```kotlin
class DemoService
```
~~~

`.planning/codebase/STACK.md`:

~~~markdown
# Technology Stack

## Languages

Kotlin is the main language of the demo.

| Name | Version |
|------|---------|
| Kotlin | 2.4 |
~~~

### Error output / logs

$ npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md
{
  "claude_md_path": "<project>/.claude/CLAUDE.md",
  "action": "created",
  "sections_generated": [
    "project",
    "stack",
    "conventions",
    "architecture",
    "workflow"
  ],
  "sections_fallback": [
    "skills"
  ],
  "sections_skipped": [],
  "sections_total": 6,
  "profile_status": "placeholder_added",
  "message": "Generated 5/6 sections. Fallback: skills. Run /gsd-profile-user to unlock Developer Profile."
}

### Workaround (if any)

Link mode with `claude_md_path` set to `./CLAUDE.md`, which writes `@.planning/codebase/ARCHITECTURE.md` and the other two imports instead of the summary (link mode with the default `.claude/CLAUDE.md` writes imports that do not resolve, see #7037).

### Additional context

Claude Code 2.1.337 on macOS 27.2.1 (Darwin 27.2.0), Node.js v24.20.0, zsh. I first saw this with GSD 1.23.0 installed locally with `npx @opengsd/gsd-core --claude --local`, on the `ARCHITECTURE.md` of a real project. Output above is from `node gsd-core/bin/gsd-tools.cjs` of the published 1.24.0 package (the `gsd-tools` bin target) in a fresh directory. The cited code is the same in both versions.

**Analysis**

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0 the filter loops of `generateStackSection` (lines 355 to 370, result at line 371), `generateConventionsSection` (lines 383 to 391, result at line 392) and `generateArchitectureSection` (lines 404 to 412, result at line 413) test each line of the document. A line that starts with `#` is kept when it is not a level-one heading (the Stack loop also keeps one once something was kept), and a line that starts with `- ` or `* ` or with `|` is kept. Architecture also keeps a line that starts with three backticks. Every other line is dropped, blank lines included. The loop has no notion of a block, so a fence line is kept without its contents, a bullet without its continuation lines and a numbered list not at all. The result is the kept lines when there are any and `content.trim()` otherwise.

The same loops in the TypeScript source at the v1.24.0 commit: [Stack](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L439-L448) (`src/profile-output.cts` lines 439 to 448), [Conventions](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L461-L465) (lines 461 to 465) and [Architecture](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L478-L482) (lines 478 to 482).

I read the same file on `main` (commit a2d97ec04071a9d309e0304f11ba23a0c27b2631) and on `next` (commit 6936743236ceb92132d7328fc66b705097caec11) on 2026-12-06. `main` is identical to the v1.24.0 source. On `next` the generators and the command functions take a project context (`ctx`) instead of `cwd`; the cited logic is unchanged, and the loops sit at lines 442 to 451, 465 to 469 and 483 to 487.

**Proposed fix**

Is the summary meant to keep CLAUDE.md short? If so, could the filter keep blocks whole, a fenced block or a list item with its continuation lines, or leave a block out entirely, and could the documentation say what embed mode keeps? If not, could embed mode embed the whole document, as it already does when the filter keeps nothing (ideally without its level-one heading, which today lands below the `##` section heading)?

**Related**

- #6159 (open, approved): makes link mode the default for `stack`, `conventions` and `architecture`, and keeps `embed` available through `claude_md_assembly`. It calls the embedded sections summaries and wants them shorter, and it does not mention what the summary drops.
- #1098 (closed): asked that `generate-claude-md` stop writing broad project detail into `CLAUDE.md`, and moved the default output file to `.claude/CLAUDE.md`. It did not change what the summary keeps.

Happy to send a fix PR with a regression test once this is confirmed.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
