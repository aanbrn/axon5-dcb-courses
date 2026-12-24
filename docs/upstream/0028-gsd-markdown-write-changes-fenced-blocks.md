---
id: "UP-0028"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7119"]
reported: "2026-12-08"
updated: "2026-12-24"
---

# UP-0028: GSD's shared Markdown write changes the contents of fenced code blocks

## Symptom

A user runs `/gsd-new-project` on a project whose `.planning/PROJECT.md` holds a fenced code block under
`## Constraints`, for example the build commands of the project. The last step of the workflow runs
`gsd-tools generate-claude-md`, which copies the body of `## Constraints` into the project section of the project
instruction file (`.claude/CLAUDE.md` for Claude Code). In the written file the code block has a blank line before and
after every line that starts with `#` and a space, so a shell comment becomes three lines, and a blank line after a
list-shaped line that is followed by a line without indentation, so a YAML sequence is split from the key after it.

The cause is not the generator but the shared Markdown write: `platformWriteSync` runs every `.md` write through
`normalizeContent`, whose `_normalizeMd` adds and removes blank lines by line shape. By default it does not look at
fenced blocks:

- a blank line before and after a line that starts with one to six `#` and white space, inside a fenced block too;
- a blank line after a list line followed by a line that starts without white space, inside a fenced block too;
- fence tracking by "the line starts with three backticks", so an inner three-backtick line of a four-backtick block
  toggles the state and gets blank lines, and a `~~~` fence is not recognised;
- in a write without a prior document, runs of three or more newlines collapse to one blank line, inside fenced
  blocks too;
- its list rule knows the `N.` ordered marker but not `N)`.

The option `preserveFencedMarkdownStructure` stops the first two rules inside fenced blocks, but only `src/phase.cts`
passes it, and even with it the inner-fence rule and the collapse still change fenced content.

Found on 2026-12-07 while preparing the fix for open-gsd/gsd-core#7038
([UP-0023](0023-gsd-claude-md-embed-mode-drops-content.md)): the maintainers' brief asks that a fenced block be kept
whole or omitted whole in the embedded summaries, and review round 1 of the prepared change showed that the write adds
blank lines inside every kept block, so "kept whole" cannot hold in the written file. The prepared change omits fenced
blocks outside list items whole for that reason.

Versions: the published 1.24.0 package and `next` at 9463e34dd81fafa39a139b1a0f090720bb5df31a; the three source files
involved are unchanged on `next` at 0fa6cf0d3c (2026-12-08). Impact on this repository: none on its own instruction
file, because the `## What This Is`, `## Core Value` and `## Constraints` sections of `.planning/PROJECT.md` hold no
fenced block; it blocks a #7038 fix that keeps fenced blocks whole. `gsd` has no key that the dependency-update advisory
compares, so the advisory never names this record.

## Minimal reproduction

Run on 2026-12-08 with the built files of the unpacked 1.24.0 package (`<package>`, from `npm pack
@opengsd/gsd-core@1.24.0`) and of a build of `next` at 9463e34dd8 (`<next>`); both give byte-identical output. The
installer and `npx` were not run; the draft names `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md`,
whose bin target is the same `gsd-core/bin/gsd-tools.cjs`.

1. User path. In a fresh directory with `git init` and a fresh `HOME`, create `.planning/PROJECT.md`:

   ````text
   # Demo Project

   ## What This Is

   A demo service.

   ## Constraints

   Build and test with:

   ```bash
   # build the service
   ./gradlew build
   # run the tests
   ./gradlew test
   ```

   CI matrix:

   ```yaml
   node:
     - 22
     - 24
   os: linux
   ```
   ````

2. Run `node <build>/gsd-core/bin/gsd-tools.cjs generate-claude-md` (`/gsd-new-project` runs
   `gsd_run query generate-claude-md --output "$INSTRUCTION_FILE"`, line 1156 of `gsd-core/workflows/new-project.md`).
   The constraints part of the project section of `.claude/CLAUDE.md`, line ends shown as `$`:

   ````text
   ```bash$
   $
   # build the service$
   $
   ./gradlew build$
   $
   # run the tests$
   $
   ./gradlew test$
   ```$
   $
   CI matrix:$
   $
   ```yaml$
   node:$
     - 22$
     - 24$
   $
   os: linux$
   ```$
   ````

   A second run leaves the file byte-identical: the write is scoped to what changed against the file it replaces
   (#5165), so the blank lines stay. `extractMarkdownSection` copies the lines of the section unchanged (read in
   `src/profile-output.cts`); `normalizeContent('x.md', <section text>, {})` from the built module adds the same blank
   lines, so the change comes from the write.

3. Write probe. A `node -e` script calls `normalizeContent('x.md', fixture, opts)` from
   `gsd-core/bin/lib/shell-command-projection.cjs` for a fixture with a `bash` block holding `# build the service`,
   `./gradlew build`, `- item` and `next line`; a four-backtick block holding a `kotlin` block; a `text` block with
   four blank lines in a row; a `~~~` block holding `# not a heading`; a list item holding an indented `sh` block with
   `# comment`; and outside every fence `1. dot item` and `1) paren item`, each followed by a line without indentation.

   - `{}`: blank lines around both `#` lines of the `bash` block and around `# not a heading` in the `~~~` block, one
     after `- item`; in the four-backtick block a blank line after the outer opening fence, before the inner closing
     fence and after it; the four blank lines collapse to one; a blank line between `1. dot item` and its next line,
     none after `1) paren item`; the indented block in the list item is unchanged.
   - `{ preserveFencedMarkdownStructure: true }`: the `bash` and `~~~` blocks are unchanged; the four-backtick block,
     the collapse and the two list items change as with `{}`.
   - `{ verbatim: true }` and `{ prior }` with the fixture as the prior document except one line of the `bash` block:
     the output equals the input. With a prior document that lacks the block (`# T` and `old`), a new `bash` block
     gets the same blank lines as with `{}`, so a regeneration after the block was added changes it too.

## Root cause

`src/shell-command-projection.cts` on `next` at 9463e34dd8 (identical at 0fa6cf0d3c):

- `ContentNormalizationOptions.preserveFencedMarkdownStructure` (line 1269), with the doc comment "Bracket ROADMAP
  writers preserve heading/list-shaped fenced examples." It came with `57942161d` (`fix(#5528)`, pull request #5750,
  2026-10-27).
- `_normalizeMd` (line 1292): the fence state uses `const fenceRegex = /^```/;` (line 1319), which matches any line
  that starts with three backticks at column 0, so it misses `~~~` and indented fences and toggles on the inner line of
  a longer fence. The canonical scanner `scanFencedBlocks` fills `insideSharedFence` only under the option (lines 1340
  to 1345), and `normalizeStructuralLine` (line 1357) gates only the heading and list rules on it. The fence rules
  (lines 1365 to 1367 and 1384) and the blank-run collapse `replace(/\n{3,}/g, '\n\n')` (line 1394, whole-document
  mode only) ignore the option. The list rule (lines 1385 to 1388) matches `\d+\.` and not `\d+\)`.
- `PlatformWriteOptions` has `verbatim` (line 1476) and `prior` (line 1484); `normalizeContent` (line 1537) returns the
  content unchanged for `verbatim`, and `platformWriteSync` (line 2057) reads the destination file as `prior` for a
  `.md` write (lines 2216 to 2220), which scopes the rules to the written junctions (#5165).

`git grep "platformWriteSync("` finds 90 lines in 32 files under `src`, which are 87 calls besides the definition and
two comments; only `src/phase.cts`, at lines 3089 and
5212, passes `preserveFencedMarkdownStructure`. The `generate-claude-md` writes in `src/profile-output.cts` (lines
1241 and 1298) and the `generate-claude-profile` writes (lines 1117 and 1120) pass only `allowSpecialTarget`. At the
v1.24.0 commit the same code is at
[`_normalizeMd`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1288),
[the fence rule](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1315),
[the list rule](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1381)
and
[the collapse](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1390).

## Workaround

None in code. Link mode for the project section (`claude_md_assembly.blocks.project: link`) writes
`@.planning/PROJECT.md` instead of the section body (probe on `<next>`), so nothing fenced is written, but its import
path is root-relative ([UP-0022](0022-gsd-claude-md-link-mode-relative-imports.md)). The prepared #7038 change
omits fenced blocks outside list items whole because of this record. No file carries a marker for this record.

## Removal criteria

A GSD release whose Markdown writes leave every line inside a fenced block byte-identical, at least for the
`generate-claude-md` writes, verified as below.

## How to verify removal

Run the user path of the minimal reproduction with the release and compare the project section with the fenced blocks
of `.planning/PROJECT.md`: every line inside each block, blank lines included, is unchanged. Run the write probe with
`{}`: every fenced block of the fixture is unchanged.

## Prior reports

Searched on 2026-12-08 in open-gsd/gsd-core, GET requests only: issues in every state with
`gh search issues --include-prs=false`, pull requests in every state with `gh search prs`, and Discussions with the
GraphQL `search` of type `DISCUSSION`, for each of "fenced" (90 issues, 100 pull requests, 0 discussions), "code fence"
(10, 26, 0), "code block blank line" (0, 0, 0), "blank lines inside code block" (0, 0, 0), "inside fenced" (13, 16, 0),
"fenced block normalization" (0, 0, 0), `normalizeContent` (8, 7, 0), `_normalizeMd` (10, 7, 0), `platformWriteSync`
(26, 51, 0), `preserveFencedMarkdownStructure` (0, 1, 0), "markdown normalization" (3, 4, 0), "nested fence" (3, 10,
0), "four backticks" (1, 3, 0), "tilde fence" (2, 4, 0), "blank line comment code block" (0, 0, 0), "CLAUDE.md code
block" (0, 0, 0), "Constraints code block" (0, 0, 2) and "ordered list parenthesis" (0, 0, 0). The hits were read by
title and filtered for writes that change Markdown; the Discord server the README links needs an account and was not
searched. No issue, pull request or discussion reports that the write changes the contents of fenced blocks or
proposes to make it fence-aware for all writes. Related, each different:

- #3854 (closed): `phase.complete` injected blank lines into ROADMAP.md lists; fixed by keeping tight lists (#4049).
- #4725 (closed): a blank line inserted into prose of a phase section; the "separate a list from a preceding
  paragraph" rule was removed (#4842).
- #5544 (closed): the write changed whitespace inside archived `<details>` blocks of ROADMAP.md.
- #5165 (closed): among others, write-scoped normalization, so a rewrite changes only the lines it wrote (#5571).
- #5528 (closed): its fix, pull request #5750, added `preserveFencedMarkdownStructure` for the bracket ROADMAP writers
  only.
- #6169 (open): plan rows go above a fenced `# comment` in ROADMAP.md, a reader issue, not the write.
- #7040 (open, our UP-0025): `--auto` compares against text from before normalization.

Verdict: no duplicate; a new Bug Report.

The search was repeated on 2026-12-08 right before the texts went to the author, GET requests only: issues and pull
requests for `normalizeContent` (15 listed), `_normalizeMd` (17), `preserveFencedMarkdownStructure` (1),
`platformWriteSync` (30), "fenced block normalization" and "fenced block blank line" (0 each) hold nothing created
after 2026-12-07 except #7103, which fixes #7040; the open pull requests that touch `src/shell-command-projection.cts`
(#6948, #6923 and #5550) change no normalization or fence code. No duplicate.

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`, re-fetched at `next` on
2026-12-08), posted with `gh issue create` from the block below, which holds every form field as `### <label>` in form
order, as the form renders an issue body.

Status on 2026-12-08: posted as [open-gsd/gsd-core#7119](https://github.com/open-gsd/gsd-core/issues/7119) with
`gh issue create --body-file`, after independent review 1, the control review, a final check and the author's approval
of the text. Title and body read back with `gh issue view 7119 --json title,body` equal the title line and the block
below. A non-collaborator cannot set labels, so the form's `bug` label is left to the maintainers; read back right
after posting, the issue carried only `needs-triage`.

Disposition of independent review 1 (0 Blocker, 0 Major, 2 Minor and 3 Nit on this text; the reviewer reproduced the
user path on 1.24.0 and `next`, confirmed every `normalizeContent` claim, the permalinks, the option's origin and
callers and the form layout, and found no duplicate):

- Minor: 90 is the number of lines that contain `platformWriteSync(`, including the definition and two comments; the
  draft now says 87 calls, which a re-count on `next` confirmed.
- Minor: the workaround only works with `claude_md_path` set to `./CLAUDE.md`, because with the default
  `.claude/CLAUDE.md` the written import does not resolve; the draft now says so and points to #7037 for the reason.
- Nits, applied: the generator copies the section body (it demotes the heading), the shown snippet is the two blocks
  as written, the three unchanged files are named, and the #7038 brief allows rather than asks that a fenced block be
  kept whole.

Disposition of the control review (0 Blocker, 0 Major, 1 Minor and 4 Nit on this text; the reviewer reproduced the
user path on both builds, confirmed the counts, the option's callers, the permalinks, the workaround with
`claude_md_path` set to `./CLAUDE.md` and the form layout, and found no duplicate):

- Minor: a `prior` document protects only the lines already in it; a fenced block new to the file gets the same blank
  lines, so a regeneration after adding the block changes it too (confirmed with a probe on `next`). The Analysis and
  the write probe above now say so.
- Nits, applied: the title names the platform write, as earlier issues of the write do; the scenario says that
  `/gsd-new-project` wrote the `PROJECT.md` and the steps start from such a file and run `generate-claude-md` as the
  command does at its end; the sentence on the `1)` list rule, which concerns text outside fenced blocks, left the
  draft (it stays in the probe above); `next` moved to 792f432838, which changes none of the three files, and the draft
  names that commit.

Disposition of the final check (0 Blocker, 0 Major and 2 Nit on this text; the reviewer reproduced the user path on
1.24.0, `next` and a build of the prepared change, and confirmed the `prior` sentence, the commit on `next` and the
form layout): the collapse bullet now says that with a prior document it applies to lines new to the file, and step 1
says that `/gsd-new-project` writes the `PROJECT.md` and the fenced block comes from the user's constraints.

Form: Bug Report, because the write changes the content of a file it is asked to write, which upstream
`CONTRIBUTING.md` treats as a bug, not an enhancement. Impact `Minor — Cosmetic or edge case`: the probes show added and
removed blank lines only; a shell script or a YAML sequence keeps its meaning, while a Markdown example inside a longer
fence renders differently.

Maintainer triage on 2026-12-12 ([comment](https://github.com/open-gsd/gsd-core/issues/7119#issuecomment-7653982637)),
which the comment marks as generated by AI during triage: the maintainer (trek-e) confirmed the bug. Read back on
2026-12-13 from the timeline of the issue, the comment came at 15:10:54Z and at 15:10:56Z the maintainer removed
`needs-triage` and set `bug` and `confirmed-bug`. The triage reproduced the symptom on the built CLI at `next`
(`2745848805`): `generate-claude-md` over the fixture of the issue writes blank lines around each `#` line inside the
`bash` fence and between `- 24` and `os: linux` inside the `yaml` fence, and a direct `normalizeContent` probe
reproduces the other three claims (the four-backtick block, the `~~~` block and the collapse of a blank-line run), while
`{ verbatim: true }` leaves the text unchanged. Root cause as the comment gives it: `_normalizeMd`
(`src/shell-command-projection.cts:1292-1397`, reached through `normalizeContent` from `platformWriteSync`) treats
fenced content as prose, because its private fence tracker knows no fence length and no `~~~`, the CommonMark-aware scan
gates only the heading and list rules under the opt-in option, and the blank-line collapse ignores fences; the
`generate-claude-md` writes pass no option. The tracker dates from `d4859220e` (2026-04-02) and the option from
`57942161d` (#5750, 2026-10-27). The comment rates the blast radius medium, because `_normalizeMd` serves every `.md`
write, and counts 94 callers of `platformWriteSync` with CodeGraph where the Root cause section counts 87 calls with
`git grep`. Desired behaviour in the Agent Brief: for every Markdown write the lines of a fenced block (backtick or
tilde fence, any length of three or more) are written exactly as given, in whole-document and scoped writes, and text
outside fences keeps today's normalization. Acceptance: the fixture of the issue produces identical blocks, a default
write keeps `bash`, `yaml`, `~~~` and four-backtick blocks byte-identical, the same holds when a prior document exists
and the block is new to the file, a parity test ties the normalizer to the shared fence scanner, and a fast-check
property proves the round trip and idempotence. The comment puts #3854, #4725, #5165, #7038, #7037, non-`.md` writes and
`verbatim` writes out of scope. It names the same places as the Root cause section above. Its desired behaviour for
every write matches in effect the third option of the issue's Proposed fix, although the comment does not name an
option, and it meets both the Removal criteria (at least the `generate-claude-md` writes) and the two checks of How to
verify removal (the user path and the write probe with `{}`). The cross-reference event of 16:01:52Z on the issue comes
from the triage comment of #7107 ([UP-0027](0027-gsd-map-codebase-claude-md-not-refreshed.md)), which names this issue
as touching the same module.

No answer in the issue is due under the ADR-0013 amendment of 2026-11-28, because the comment contains no question,
request or decision awaiting the author, and nothing was posted. The record stays `reported`, because the lifecycle of
ADR-0013 has no state for a confirmed bug and moves it to `fixed-upstream` only when a released GSD version contains the
fix. The issue ends with the offer "Happy to send a PR with a regression test for the option you pick.", and the Agent
Brief now states the desired behaviour. Whether this repository prepares that pull request, through the pull request
steps of ADR-0013 and with the author's approval before anything is published, is the author's decision; the author took
that decision for UP-0022 to UP-0025 on 2026-12-06. Until then the Workaround section stays.

Title: bug(platform-write): Markdown writes add blank lines inside fenced code blocks, so `generate-claude-md` changes code copied from `.planning/PROJECT.md`

<!-- prettier-ignore -->
````markdown
### Pre-submission checklist

- [X] I have searched existing issues and this bug has not already been reported

### GSD Version

1.24.0

### Runtime

Claude Code

### Operating System

macOS

### Node.js Version

v24.20.0

### Shell

/bin/zsh

### Installation Method

npx @opengsd/gsd-core@latest (fresh run)

### What happened?

I ran `/gsd-new-project` and described the build commands of the project, so the `.planning/PROJECT.md` it wrote holds them in a `bash` block under `## Constraints`. In the `.claude/CLAUDE.md` it then generated, the copied block has a blank line before and after each `# ...` comment, and a `yaml` block in the same section has a blank line between `- 24` and `os: linux`.

The generator copies the section body unchanged; the blank lines come from the shared Markdown write. `platformWriteSync` runs every `.md` write through `normalizeContent` → `_normalizeMd`, which by default does not look at fenced blocks:

- a blank line before and after a line that starts with `#`–`######` and a space, also inside a fenced block;
- a blank line after a list line followed by a line without indentation, also inside a fenced block;
- fences are tracked as "the line starts with three backticks", so the inner ```` ``` ```` line of a four-backtick block gets blank lines and a `~~~` fence is not seen as a fence;
- runs of three or more newlines collapse to one blank line, also inside a fenced block (in a write with a prior document, only in lines new to the file).

The two blocks as written to `.claude/CLAUDE.md`:

~~~markdown
```bash

# build the service

./gradlew build

# run the tests

./gradlew test
```

CI matrix:

```yaml
node:
  - 22
  - 24

os: linux
```
~~~

### What did you expect?

The lines inside a fenced block written as given, as `preserveFencedMarkdownStructure` does for the bracket ROADMAP writers ("Bracket ROADMAP writers preserve heading/list-shaped fenced examples."). Even with that option, the inner fence line of a four-backtick block still gets blank lines and blank-line runs inside a block still collapse.

### Steps to reproduce

1. Have a `.planning/PROJECT.md` as `/gsd-new-project` writes it, whose `## Constraints` section holds a fenced block with `# comment` lines, for example the fixture below.
2. Run `generate-claude-md`, as `/gsd-new-project` does at its end (see below).
3. Open `.claude/CLAUDE.md`: the block in the project section has blank lines around each comment line.

<details>
<summary>The same from the shell</summary>

In an empty directory, run `git init`, create `.planning/PROJECT.md`:

~~~markdown
# Demo Project

## What This Is

A demo service.

## Constraints

Build and test with:

```bash
# build the service
./gradlew build
# run the tests
./gradlew test
```

CI matrix:

```yaml
node:
  - 22
  - 24
os: linux
```
~~~

then run `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md` and look at the project section of `.claude/CLAUDE.md`.

</details>

### Error output / logs

_No response_

### GSD Configuration

_No response_

### GSD State (if relevant)

_No response_

### Runtime settings.json (if relevant)

_No response_

### How often does this happen?

Every time (100% reproducible)

### Impact

Minor — Cosmetic or edge case

### Workaround (if any)

Link mode for the project section (`claude_md_assembly.blocks.project: link`) with `claude_md_path` set to `./CLAUDE.md` writes `@.planning/PROJECT.md` instead of the copied text, so nothing fenced is written (with the default `.claude/CLAUDE.md` the import does not resolve, see #7037).

### Additional context

Claude Code 2.1.337, macOS 27.2.1, Node.js v24.20.0, zsh. Same output on 1.24.0 and on `next` at 9463e34dd8; `src/shell-command-projection.cts`, `src/profile-output.cts` and `src/phase.cts` are unchanged on `next` at 792f432838.

<details>
<summary>Analysis</summary>

At the v1.24.0 commit: [`_normalizeMd`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1288), [the fence rule](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1315) (`/^```/`), [the list rule](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1381) and [the collapse](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/shell-command-projection.cts#L1390). `scanFencedBlocks` marks fenced lines only under `preserveFencedMarkdownStructure` (added by #5750 for #5528), and only the heading and list rules honor it. Of the 87 `platformWriteSync(` calls under `src`, only the two in `src/phase.cts` pass the option; the `generate-claude-md` and `generate-claude-profile` writes in `src/profile-output.cts` do not.

`normalizeContent('x.md', fixture, {})` on a fixture with a `bash` block, a four-backtick block, a `text` block with four blank lines and a `~~~` block changes all four; with `{ preserveFencedMarkdownStructure: true }` the `bash` and `~~~` blocks stay and the other two still change; `{ verbatim: true }` leaves the text unchanged; with a `prior` document, lines already in it stay unchanged, but a fenced block new to the file is normalized as with `{}`, so regenerating over an existing `.claude/CLAUDE.md` after adding the block gives the same blank lines.

</details>

**Proposed fix**

Could the write leave fenced content alone? Options, from the smallest:

- The `generate-claude-md` and `generate-claude-profile` writes pass `preserveFencedMarkdownStructure`. This changes only their output; the inner-fence rule and the collapse still change fenced content.
- The option also covers the inner-fence rule and the collapse, so no line inside a fenced block changes for the writers that pass it.
- The default fence detection uses `scanFencedBlocks` for every rule and the collapse skips fenced blocks, so no write changes a line inside a fenced block. This changes the default output of every `.md` write that holds such a block.

Which of these, if any, would you accept?

**Related**

- #7038: its brief allows keeping a fenced block whole in the embedded codebase summaries, which the write prevents today.
- #5165 (scoped writes), #5544, #3854 and #4725: earlier fixes of what the write changes outside fenced blocks.
- #7040: `--auto` compares against text from before normalization.

Happy to send a PR with a regression test for the option you pick.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

### Privacy Checklist

- [X] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary
````

### Upstream changes up to 2026-12-23

Our pull request #7103 merged into `next` on 2026-12-16 and #7040 closed
([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)); the issue of this record is unchanged. Next step: the pull
request for #7119 follows the fingerprint pull request of #7206
([UP-0034](0034-gsd-claude-md-section-fingerprint.md)), because both change the shared write and
`src/profile-output.cts`.

### Fix pull request open-gsd/gsd-core#7367 from the maintainer (2026-12-23)

trek-e opened [#7367](https://github.com/open-gsd/gsd-core/pull/7367) for #7119 at 11:21:21Z on 2026-12-23, from
`fix/7119-markdown-write-keeps-fences` into `next`. At +524/-377 in 9 files, it changes among others
`src/shell-command-projection.cts`, `src/markdown-sectionizer.cts` and `src/phase.cts`. Its body says "Fixes #7119".

Its body says what the change does:

- Every Markdown write leaves the lines of a fenced block as given, for backtick and tilde fences of any length, also a
  block that opens on a list item.
- Text outside fences keeps today's normalization.
- The option that gave this protection only to the bracket roadmap writers is removed, because the protection now
  always applies. The diff shows that it is `preserveFencedMarkdownStructure`.

The root cause that it names is that `_normalizeMd` used its own one-pattern fence check, and it now asks the shared
`scanFencedBlocks`. That is the analysis of the Root cause section of this record. Its body reports tests on Linux.

It merged into `next` at 18:33:04Z as merge commit `f9ddd2f69`, and the closing reference closed #7119 as completed at
18:33:06Z.

Our own pull request for #7119, offered in the issue and planned on 2026-12-16, is therefore not needed. This supersedes
the next step of the entry before, which placed it after the fingerprint pull request of #7206.

v1.25.0 of 2026-12-12, the latest release and the version that `governance/gsd-version` pins, does not contain the merge
commit: the compare `v1.25.0...f9ddd2f69` reads `ahead` by 89 commits.

State at 2026-12-24T07:55Z: merged.

Next step: wait for a GSD release that contains `f9ddd2f69`, then run How to verify removal with that release. With no
workaround to remove, the record then moves to `fixed-upstream` (ADR-0013). The record stays `reported` until then.
