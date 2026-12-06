---
id: "UP-0025"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7040"]
reported: "2026-12-06"
updated: "2026-12-06"
---

# UP-0025: `generate-claude-md --auto` treats unedited embedded stack, conventions and architecture sections as manually edited because it compares against text from before normalization

## Symptom

`gsd-tools generate-claude-md --auto` is meant to leave the sections of `.claude/CLAUDE.md` that someone edited by hand
and to regenerate the others. The defect that this record reports: it reports `Skipped (manually edited)` for a section
that nobody edited, and leaves it as it is. It happens to a section that the generator wrote from a codebase document and
that nobody changed since. The next `--auto` run skips it, because the comparison runs on the raw generated text, while
the file holds the text after the Markdown normalization of the write, which adds blank lines.

The same issue also asked one related question. A section that still holds the fallback text that the generator wrote
when its source document did not exist is skipped too, once the source document appears, because the comparison is
against the new content, so the fallback text counts as an edit. The draft asked whether that is intended instead of
reporting it as a defect, and on 2026-12-06 the maintainer ruled the case part of the fix (section Upstream issue
draft).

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
directory with no `.planning/config.json`. The GSD installer was not run. The draft below uses the command
`npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md` instead, which runs the same script, because the
`gsd-tools` bin of the package points at `gsd-core/bin/gsd-tools.cjs` (`package.json` of 1.24.0); `npx` was not run.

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

4. Evidence for the related question, which the draft carries inline and not as a step: create
   `.planning/codebase/CONVENTIONS.md` with the heading `# Conventions`, a `## Naming` heading and the bullet
   `- Classes use PascalCase.`, and run `--auto` again. The message is:

   ```text
   Generated 1/6 sections. Fallback: project, architecture, skills. Skipped (manually edited): stack, conventions.
   ```

The stack section on disk, after the trim, as a JSON string, is
`"## Technology Stack\n\n## Languages\n\n- Kotlin 2.4\n\n## Build\n\n- Gradle 9.9"`. The body that `--auto` compares it
with, built by hand from the code (the kept lines joined by newlines after the section heading), is
`"## Technology Stack\n\n## Languages\n- Kotlin 2.4\n## Build\n- Gradle 9.9"`. After the trim and the collapse of three
newlines that `detectManualEdit` applies, the two differ from index 34 on, right after `## Languages`, where the write
inserted a blank line.

The comparison through the normalization seam, run on 2026-12-06 in a fresh fixture with
`contentChangedAfterNormalize` of the package's `shell-command-projection.cjs`: the section as `--auto` extracts it keeps
the blank lines after the start marker, `"\n\n## Technology Stack\n\n## Languages\n\n- Kotlin 2.4\n\n## Build\n\n- Gradle 9.9\n\n"`
as a JSON string, and compared with the body above it returns `true`. With `.trim()` on the extracted section it returns
`false`, and after the bullet `- my edit` is added to the section it returns `true`.

A run without `--auto` regenerates every managed section, including a section with a hand-written line: after a line
was added to the conventions section, `--auto` kept it and skipped the section, and the plain run removed it. In link
mode the fixture gives no false positive, because the body `--auto` compares is `## Technology Stack`, an empty line
and the `@` import, which the write does not change; the `--auto` run listed no skipped section.

## Root cause

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, `detectManualEdit` (lines 275 to 281) compares the section on disk
with the expected body after `s.trim().replace(/\n{3,}/g, '\n\n')` on both sides and nothing else. The `--auto` branch
(lines 1137 to 1152) builds the expected body as the heading, an empty line and `gen.content` (lines 1139 to 1141), and
the generators return the kept lines joined by single newlines (for example lines 371, 392 and 413). The file is
written through `platformWriteSync` (lines 1106 and 1164, the create path and the final write), which runs
`normalizeContent`, and for a Markdown file `_normalizeMd`, before it writes: it adds a blank line after a heading and
before one (`gsd-core/bin/lib/shell-command-projection.cjs`, `_normalizeMd` lines 1187 to 1304, `normalizeContent` lines
1375 to 1388, the call in `platformWriteSync` at line 2050). So the raw body does not equal the persisted section when a
heading is followed directly by a bullet or by another heading.

The comment above `contentChangedAfterNormalize` in the same file (lines 1389 to 1402) says that a raw comparison of
pre-normalization strings reports differences that the persisted bytes do not have, and that such checks must go through
that seam or an equivalent re-read of the written bytes. `detectManualEdit` asks the same question for one section,
whether rewriting it would change it, but compares with its own normalization, the trim and the collapse of three
newlines, instead of that seam. The draft leaves out the two issue numbers that the comment cites: the second, #3691, is
an unrelated closed issue in `open-gsd/gsd-core` (about a prompt cap of review lanes), and a bare number in the draft
would only link to it.

The related question has a different cause: `detectManualEdit` compares the section with the content generated now, and
nothing records what the generator wrote before, so the fallback text, which differs from the new content, looks like an
edit.

Source: the TypeScript lines are `detectManualEdit` 363 to 368, the `--auto` branch 1257 to 1270 (the expected body at
1259 to 1261) and the write at 1283 in `src/profile-output.cts`, and `_normalizeMd` 1288 to 1393, `normalizeContent`
1533 to 1544, `contentChangedAfterNormalize` 1546 to 1567 and the normalization in `platformWriteSync` at 2217 in
`src/shell-command-projection.cts`, all at the v1.24.0 commit
([permalink](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L363-L368)).
The code is unchanged on `main` (commit `a2d97ec040`, read on 2026-12-06). On `next`, the default branch (commit
`6936743236`, read the same day), the generators and the command functions take a project context (`ctx`) instead of
`cwd`; the cited logic is unchanged, so the lines of `src/profile-output.cts` move by 1 to 15, and
`src/shell-command-projection.cts` is identical.

I found no documentation of what `--auto` is meant to preserve. The documented flag is `--force`, for an existing file
without GSD markers (`docs/features/configurable-claudemd-path.md`, REQ-CMDPATH-04).

## Workaround

None in code. By the author's decision of 2026-12-05, the managed Technology Stack, Conventions and Architecture
sections of `.claude/CLAUDE.md` stay as they are, and they are not regenerated. A run without `--auto` would regenerate
them, and it would also overwrite a section that was edited by hand. No file carries a marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moved to `reported` on 2026-12-06, when the issue was posted,
and moves to `fixed-upstream` when a GSD release contains the fix.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. The first `--auto` run lists no skipped
section, and a section edited by hand still reports `Skipped (manually edited)`. After `.planning/codebase/CONVENTIONS.md`
is added, the second run regenerates `conventions`, because the maintainer ruled on 2026-12-06 that a section that
still holds the fallback text counts as unedited.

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

Status on 2026-12-06: posted as [open-gsd/gsd-core#7040](https://github.com/open-gsd/gsd-core/issues/7040) with
`gh issue create`, after two independent reviews by fresh agents and the author's approval of the text. The issue was
created from the command line instead of through the form named above, so its body writes out the layout of the form:
every field as a `### <label>` section in the order of the form, the log in a `shell` fence as the `render` attribute of
the form produces it, the configuration field empty, `_No response_` in each empty field and the Privacy Checklist last.
The title line and the block below match the posted title and body field for field, read back with
`gh issue view 7040 -R open-gsd/gsd-core --json title,body` on 2026-12-06. The reference to the UP-0022 issue in the
`#6159` item of the Related list in `Additional context` was filled in as #7037 before posting, and the block below
carries #7037. Because a non-collaborator cannot add labels with `gh issue create`, the form's `bug` label could not be
set and is left to the maintainers. Read back with `gh issue view 7040 -R open-gsd/gsd-core --json labels` on
2026-12-06, the issue carried the label `needs-triage` and no other, added automatically by `github-actions[bot]` within
seconds of creation, as the events of the issue show. By the author's decision of 2026-12-06 the line before the footer
offers a fix pull request with a regression test once a maintainer confirms the bug.

Maintainer triage on 2026-12-06 ([comment](https://github.com/open-gsd/gsd-core/issues/7040#issuecomment-7458828302)),
which the comment marks as generated by AI during triage: read back on 2026-12-06 from the labels and the events of the
issue, the maintainer removed `needs-triage` and set `bug` and `confirmed-bug`. The triage reproduced the bug on `next`
at `f7e5620ce6`: `generate-claude-md` and then `generate-claude-md --auto` with nothing edited give `sections_skipped:
["stack"]` and `Skipped (manually edited): stack.` for the issue's `STACK.md`, and the related case reproduces too,
because after a first generate wrote the conventions fallback text and `CONVENTIONS.md` was added, `--auto` skips
`conventions`. Root cause as the comment gives it: `detectManualEdit` (`src/profile-output.cts:364-369`) compares the
on-disk section with the expected body after only a trim and a three-newline collapse, while the `--auto` branch builds
the expected body from raw generator output (`src/profile-output.cts:1272-1277`) and the file holds the text after
Markdown normalization on write; for the related case the comparison has one reference only, the body generated now. It
was added in `4cf6c04a3e` (#1084). Desired behaviour in the Agent Brief: a section counts as edited only when its text
differs from what the generator would persist now, compared the way the write persists it, or from the fallback text it
wrote earlier, and hand-edited sections stay skipped; the maintainer ruled that the fallback-text case is part of this
fix. Acceptance: an unedited generate and then `--auto` skips no section in embed and link mode, a hand-added bullet
skips exactly that section, a section holding the fallback text written before its source existed is regenerated,
`--force`, files without GSD markers and the profile section behave as before, and the documentation says what `--auto`
preserves. The comment puts the link-mode import paths (#7037), the embed summary content (#7038) and the default mode
flip (#6159) out of scope. `github-actions[bot]` then commented that it created the branch
`fix/7040-bug-generate-claude-md-auto-treats-unedi` in `open-gsd/gsd-core`, with the head at `f7e5620ce6`, the commit
the triage reproduced on, so it holds no fix.

No answer in the issue is due under the ADR-0013 amendment of 2026-11-28, because the comment contains no question,
request or decision awaiting the author; the fix pull request is the next upstream text. Author decision of 2026-12-06:
prepare a fix pull request for each of the four issues, in the order #7039, #7040, #7037 and #7038 (UP-0024, UP-0025,
UP-0022 and UP-0023), each through the pull request steps of ADR-0013 and with the author's approval before publication.
The record stays `reported`, because the lifecycle of ADR-0013 has no state for a confirmed bug.

Title: bug(generate-claude-md): `--auto` treats unedited embedded stack, conventions and architecture sections as manually edited because it compares against text from before normalization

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

`gsd-tools generate-claude-md --auto` skips a section that nobody edited and reports it as `Skipped (manually edited)`. It happens to a section that the generator wrote from a codebase document and that nobody changed since. The comparison runs on the raw generated text, while the file holds the text after the Markdown normalization of the write, which adds blank lines.

In the steps below the `--auto` run, with nothing edited, reports `Skipped (manually edited): stack.`

The stack section on disk, after the trim, as a JSON string, is `"## Technology Stack\n\n## Languages\n\n- Kotlin 2.4\n\n## Build\n\n- Gradle 9.9"`. The body that `--auto` compares it with, built by hand from the code (the kept lines joined by newlines after the section heading), is `"## Technology Stack\n\n## Languages\n- Kotlin 2.4\n## Build\n- Gradle 9.9"`. After the trim and the collapse of three newlines that `detectManualEdit` applies, the two differ from index 34 on, right after `## Languages`, where the write inserted a blank line.

### What did you expect?

An unedited section is regenerated by `--auto`. A section edited by hand is still skipped. I found no documentation of what `--auto` is meant to preserve, and the message says `manually edited`.

### Steps to reproduce

1. In an empty directory, create `.planning/codebase/STACK.md` with the contents below.
2. Run `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md`.
3. Run `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md --auto`, without editing anything.

`.planning/codebase/STACK.md`:

~~~markdown
# Technology Stack

## Languages

- Kotlin 2.4

## Build

- Gradle 9.9
~~~

### Error output / logs

$ npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md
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

$ npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md --auto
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

### Workaround (if any)

A run without `--auto` regenerates every managed section, including a section with a hand-written line: after I added a line to the conventions section of a fixture, `--auto` kept it and skipped the section, and the plain run removed it. That makes the plain run an unsafe workaround for a file with real edits. I did not try `--force`: by the code it matters only for a file without GSD markers.

### Additional context

Claude Code 2.1.337 on macOS 27.2.1 (Darwin 27.2.0), Node.js v24.20.0, zsh. I first saw this with GSD 1.23.0 installed locally with `npx @opengsd/gsd-core --claude --local`, on a real project: `--auto` skipped the stack section, which equalled the generated output. Output above is from `node gsd-core/bin/gsd-tools.cjs` of the published 1.24.0 package (the `gsd-tools` bin target) in a fresh directory. The cited code is the same in both versions.

**Analysis**

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, `detectManualEdit` (lines 275 to 281) compares the section on disk with the expected body after `s.trim().replace(/\n{3,}/g, '\n\n')` on both sides and nothing else. The `--auto` branch (lines 1137 to 1152) builds the expected body as the heading, an empty line and `gen.content` (lines 1139 to 1141), and the generators return the kept lines joined by single newlines (for example lines 371, 392 and 413). The file is written through `platformWriteSync` (lines 1106 and 1164), which runs `normalizeContent` and, for a Markdown file, `_normalizeMd` before it writes. In `gsd-core/bin/lib/shell-command-projection.cjs` that is `_normalizeMd` (lines 1187 to 1304), `normalizeContent` (lines 1375 to 1388) and the call in `platformWriteSync` (line 2050). `_normalizeMd` adds a blank line after a heading and before one, so the raw body does not equal the persisted section when a heading is followed directly by a bullet or by another heading.

The comment above `contentChangedAfterNormalize` in the same file (lines 1389 to 1402) says that a raw comparison of pre-normalization strings reports differences that the persisted bytes do not have, and that such checks must go through that seam or an equivalent re-read of the written bytes. `detectManualEdit` asks the same question for one section, whether rewriting it would change it, but compares with its own normalization, the trim and the collapse of three newlines, instead of that seam.

The same code in the TypeScript source at the v1.24.0 commit: [`detectManualEdit`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L363-L368) (`src/profile-output.cts` lines 363 to 368), the [`--auto` branch](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1257-L1270) (lines 1257 to 1270), [`contentChangedAfterNormalize`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1546-L1567) (`src/shell-command-projection.cts` lines 1546 to 1567), [`_normalizeMd`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1288-L1393) (lines 1288 to 1393) and the [normalization in `platformWriteSync`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L2217) (line 2217).

I read the same files on `main` (commit a2d97ec04071a9d309e0304f11ba23a0c27b2631) and on `next` (commit 6936743236ceb92132d7328fc66b705097caec11) on 2026-12-06. `main` is identical to the v1.24.0 source. On `next` the generators and the command functions in `src/profile-output.cts` take a project context (`ctx`) instead of `cwd`; the cited logic is unchanged, which moves its later lines by up to 15, and `src/shell-command-projection.cts` is identical.

**Related question** (separate from the fix below)

After `.planning/codebase/CONVENTIONS.md` is added with the heading `# Conventions`, a `## Naming` heading and the bullet `- Classes use PascalCase.`, the next `--auto` run reports `Skipped (manually edited): stack, conventions.` The conventions section still held the fallback text that the generator wrote while its source document did not exist, and `detectManualEdit` compares the section with the content generated now, so the fallback text counts as an edit. Is that intended, or should a section that equals the fallback text count as unedited, so that `--auto` regenerates it once a source document exists?

**Proposed fix**

Could `detectManualEdit` compare through the normalization seam, for example `contentChangedAfterNormalize(outputPath, currentContent.trim(), expectedContent)`, with the output path passed in from the `--auto` branch? In a scratch check against 1.24.0 this returns `false` for the unedited stack section above and `true` once a bullet is added; without `.trim()` it still returns `true`, because the extracted section keeps the blank lines after the start marker.

**Related**

- #6159 (open, approved): makes link mode the default for `stack`, `conventions` and `architecture`. In link mode this case does not arise, which I checked in a fixture, because the expected body is the heading, an empty line and the `@` import, which the write does not change. Embed stays available (see #7037 for link mode with the default `.claude/CLAUDE.md`).
- #1098 (closed): guarded hand-written instruction files against overwrites, wired the `--force` flag and moved the default output file to `.claude/CLAUDE.md`. It did not touch `--auto`.

Happy to send a fix PR with a regression test once this is confirmed.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````
