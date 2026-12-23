---
id: "UP-0025"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7040"]
reported: "2026-12-06"
updated: "2026-12-23"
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

Impact on this repository: before 2026-12-13 the managed Technology Stack, Conventions and Architecture sections did
not reflect the committed codebase map. Since the author's decision of that day
([ADR-0028](../adr/0028-generated-claude-md-sections.md)) the defect no longer touches the file, because the file is
regenerated only with a plain run and `--auto` is not used. The product `gsd` has no pinned key that the
dependency-update advisory compares, so the advisory never shows this record.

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

None in code. By the author's decision of 2026-12-13 ([ADR-0028](../adr/0028-generated-claude-md-sections.md)) the file
is regenerated only with a plain run, never with `--auto`, and no managed section holds a hand edit, so a plain run
loses nothing. No file carries a marker for this record.

## Removal criteria

Not applicable while there is no workaround. The record moved to `reported` on 2026-12-06, when the issue was posted,
and moves to `fixed-upstream` when a GSD release contains the fix.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. The first `--auto` run lists no skipped
section, and a section edited by hand still reports `Skipped (manually edited)`. After `.planning/codebase/CONVENTIONS.md`
is added, the second run regenerates `conventions`, because the maintainer ruled on 2026-12-06 that a section that
still holds the fallback text counts as unedited.
The fixed release still skips a section whose source document changed after the last write (the later-mapping limit
under Pull request), so after an update of `.planning/codebase/` only a run without `--auto` refreshes such a section.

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

Search for a competing pull request on 2026-12-07, before the branch was cut, with GET requests only: `gh pr list -R
open-gsd/gsd-core --search 7040 --state all`, `gh search prs --repo open-gsd/gsd-core` for `7040`, `detectManualEdit`
and `generate-claude-md --auto` found nothing, and `manually edited` found five pull requests whose titles settle them
as unrelated (#4835, #4372, #2392, #667 and #2290). Of the 76 open pull requests, the ones that touch a file of the fix
are #7075 (this author's fix for #7039, `src/profile-output.cts`, a different function), #6948, #6923 and #5550, which
change `src/shell-command-projection.cts`, and ten that change `docs/CONFIGURATION.md`; only #7075 touches
`src/profile-output.cts`, so none changes `detectManualEdit` or the `--auto` branch. The issue had no assignee and no
linked pull request, and `git ls-remote` of `open-gsd/gsd-core` listed no branch for #7037 to #7040: the bot branch
`fix/7040-bug-generate-claude-md-auto-treats-unedi` that the triage created had been deleted.

## Contract

The contract of the fix in open-gsd/gsd-core#7103, as prepared on 2026-12-13 (local head `877e0b533` when confirmed, `03712c37e` at the end) in answer to
the review of 2026-12-10 (ADR-0013, amendment of 2026-12-11), confirmed by the author on 2026-12-13. Core is the behaviour of `generate-claude-md` on `next`
(merge base `a2e507b7d6`) and the normalization of `platformWriteSync`, which the fix reuses and does not change.

- Promise: under `--auto`, a managed section counts as edited by hand, is kept and is listed in `sections_skipped` only
  when its text matches neither the body generated now nor the fallback body written while its source was missing. Both
  are compared as `--auto` always compared them, and as the write would persist them into the file as read. Line
  endings, runs of empty lines and white space at the ends of the section do not count; any other change does.
- Unedited sections are not written again: one that already holds the body generated now, as the write persists it,
  stays byte for byte, so text around it keeps its spacing (Minor 1 of the review, found by the probes of 2026-12-13). A
  section that holds the fallback body is replaced once its source exists.
- Boundary, documented in `docs/CONFIGURATION.md`: the write re-spaces blank lines across the whole document, hand
  text outside the markers included, when the file is over 2 MiB or the regenerated sections change more than 400
  lines. That is core behaviour of every `generate-claude-md` run, not of `--auto`.
- Not promised: a blank line the write inserted and the author removed is kept in the file but is not listed in
  `sections_skipped`, because the write would persist the generated body the same way; a carriage return added by hand
  is normalized away. Marker text inside a source document stays outside #7040.
- Answered by the contract, not fixed (author's decision of 2026-12-13, findings of the first Codex review round):
  - the fallback body is the one the runtime of the current run writes, so a Project fallback written for another
    runtime (`/gsd-new-project` against `$gsd-new-project` on a shared `--output`) counts as a hand edit once the source
    exists;
  - a missing end marker leaves an orphan start marker after the first `--auto`, and the second run pairs the markers
    wrongly and keeps the section; `next` behaves the same, and #7040 does not touch marker pairing.
- No change of the contract against the published head `a36ac28eb`: the fix of Minor 1 removes a loss of hand edits
  that the published head caused; it adds no supported case.

## Local CodeRabbit review

`open-gsd/gsd-core` has a `.coderabbit.yaml`, so ADR-0013 asks for a local review. The run used the binary that
`MISE_ENV=upstream mise which coderabbit` resolved, inside the upstream clone, with `review --committed --base-commit
<sha> --fresh --plain`; the raw output is kept outside the repository with the other evidence of the preparation. The
mode was Free, determined from the line the CLI printed, which says, without the repository name that opens it, "is not
connected to a CodeRabbit organization you can access, so this review will use the free CLI allowance"; the CLI named
the author's fork there, because it took the repository from the `origin` remote.

CLI version: `coderabbit --version` printed 0.9.8, although `mise.upstream.toml` pins 0.9.7 and the binary lies in the
mise install directory of 0.9.7. On 2026-12-07 the SHA-256 of that binary equalled the one of the binary in the 0.9.8
release archive of `cli.coderabbit.ai` and differed from the 0.9.7 one, and its modification time is the evening of
2026-12-06, after the install. The CLI logs "starting auto update" on every run, so it replaced itself in place;
`coderabbit update` was not run. The pin therefore does not hold the version.

- Run 1, 2026-12-07: CLI 0.9.8, repository `open-gsd/gsd-core`, base `b9c2760a30b378f0d91598ff5b1766e57d2e7d79`, head
  `c5aa2d304a9ead19e188c84fc06e6735bd93f1bb`, mode Free from the printed line. "No findings", 4 files reviewed.

After run 1 the fix commit was amended once more, to `fe7481d8adc2d0e722f2e0525e6080f3afd2ee22`, on the final review: a
shorter changeset sentence and a commit message with its lines wrapped again. The code and tests are those of the
reviewed head, so CodeRabbit did not run again.

- Runs 2 to 4, 2026-12-13, on the answer to the review, base `a2e507b7d6bda891b3bdcbe67a77c4c8c584d43c`, each started
  with the pinned 0.9.8: run 2 at `877e0b533` gave two minor findings, a surrogate pair split by the property's
  insertion point and a raw-match `replace` that bypassed the byte-for-byte path, both fixed; run 3 at `762088420` and
  run 4 at `a2090a80f` gave no new findings. After each run `coderabbit --version` printed 0.9.9, so the CLI replaced
  itself again during the run, and `MISE_ENV=upstream mise install --force http:coderabbit` restored 0.9.8 from the
  lock. The documentation read on 2026-12-13 names no setting that turns automatic updates off; `coderabbit doctor`
  reports "Auto-update is eligible".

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

Pull request preparation on 2026-12-07, nothing published yet: the branch `fix/7040-auto-unedited-sections` of the
clone, one commit `fe7481d8adc2d0e722f2e0525e6080f3afd2ee22` on the `next` commit
`b9c2760a30b378f0d91598ff5b1766e57d2e7d79`, which was still the head of `upstream/next` at the sync after the review
rounds. Design: `detectManualEdit` keeps the comparison of `next` (trim, collapse runs of three or more newlines) as the
first test, so every section `next` regenerates is still regenerated; when it does not match, the reference is put in
place of the section in the file as read, that document is normalized with `normalizeContent` against the file, as the
write does, and the section read back is compared with the section on disk, line endings aside. Only the reference is
normalized, so a blank line added or removed by hand still counts as an edit. The references are the body generated now
and the fallback body of the current runtime. The changed outcomes against `next`, all in `--auto` runs: an unedited
section the write re-spaces is regenerated, a section holding the fallback text is regenerated once its source exists,
and a section that differs only by CR line endings is regenerated. Two limits stay as on `next`: fallback text of an
older version or of another runtime still counts as edited, and in a file over the 2 MiB `prior` bound the write still
re-spaces blank lines across the whole document. `docs/CONFIGURATION.md` and a changeset (`pr: 0` until the pull request
exists) say what `--auto` preserves.

Tests: a `#7040:` block of 30 tests in `tests/claude-md.test.cjs`, with 7 fix rows, 20 rows that pin unchanged behaviour
and three fast-check properties (seed 42, 200 runs, through the repository's `fast-check-setup.cjs`). On a build of
`next` 10 fail, the 7 fix rows and the 3 properties, and the 20 others pass; with the fix all 30 pass, and the three
CLAUDE.md test files pass in full (99 tests). A mutation check showed that the property over plain runs with changing
sources fails when the reference is normalized without the file as `prior`. `npm run lint` and `npm run lint:ci` exit 0.
The evidence runs below used `c5aa2d304a9ead19e188c84fc06e6735bd93f1bb`, which has the same code and tests as the final
commit and differs only in the changeset text. Full `npm test` in a `node:24` Linux container (Debian 12, Node.js
24.23.0): exit 0, and summed over its 30 chunks 66,861 tests, 66,541 pass, 0 fail, 319 skipped, 1 todo. A first
container run failed one test, `differential attribution over the real tree`, because the clone's `next` and
`origin/next` still pointed at the older `next` commit `f7e5620ce6da41f13f5f9dfc64e6954025c6fd3a`, so the gate measured
upstream commits that are not part of the branch; the rerun set `GSD_EMITTED_BASE` to the base commit, as the upstream
CI pins it. On macOS, `npm run test:unit` has the same 11 failures, in six test groups this change does not touch, on
`next` (65,896 tests) and with the fix (65,926 tests).

ADR-0013 steps so far. Step 1: the branch is based on upstream `next` and was synced before the evidence runs. Step 2:
the competing pull request search, see Prior reports. Step 5, all on 2026-12-07: review round 1 found no major finding,
and its six minor findings were fixed (among them a reference that holds the end-marker text, now excluded from the
persisted comparison with a test); the control review found one major finding, a blank line removed or added by hand
that the comparison overwrote because both sides were normalized, fixed by normalizing the reference only, with two
tests, and its minor findings were fixed; review round 2 found no major finding, and its minor findings were applied
(the whole-document comparison, unneeded and untested, was removed and a property added; the documentation and the
changeset name the 2 MiB exception and runs of empty lines; a test helper no longer calls `fs.rmSync`). The local
CodeRabbit review found nothing. Step 6, on 2026-12-07: the final review of the code after the sync and of the pull
request text found no blocker or major finding; its three minor findings were applied (the pull request body was
shortened, with the mechanism and the test list folded, the changeset sentence shortened, and the Linux totals stated as
summed over the chunks) or answered (the changeset `pr: 0` is backfilled after the pull request exists, with the
report's `head_sha` updated), and its three nits were applied. Before approving, the author pointed out that a GSD user
runs commands, not `generate-claude-md`; the code showed that no GSD command passes `--auto` (`/gsd-new-project` runs
`generate-claude-md` without it), so the body's first section was rewritten to say that the defect is reached by running
`gsd-tools generate-claude-md --auto` directly, and a fresh-agent fact check of that section found no major finding, its
wording findings applied. Step 7: the author approved the final diff and text on 2026-12-07.

Pull request on 2026-12-07: [open-gsd/gsd-core#7103](https://github.com/open-gsd/gsd-core/pull/7103), opened with `gh pr
create` against `next` from the branch `fix/7040-auto-unedited-sections` of the author's fork, after the author's
approval. Its title is `fix(#7040): keep only hand-edited sections under --auto`. The body uses the fix template
`.github/PULL_REQUEST_TEMPLATE/fix.md`, holds `Closes #7040` and ends with the AI-assistance footer. The pull request
has two commits: `fe7481d8adc2d0e722f2e0525e6080f3afd2ee22`, the fix, on the `next` commit
`b9c2760a30b378f0d91598ff5b1766e57d2e7d79`, still the head of `upstream/next` at publication, and
`9b8d3817b0cc2005932a45700ba69f9b65304771`, which backfills the pull request number of the changeset (`pr: 0` became
`pr: 7103`) as a new commit, without a force-push; the body's self-test report was then edited to name that head, and
the upstream evaluator accepted it. The four reviewers named in the publication plan were requested automatically when
the pull request opened; a request with `gh pr edit --add-reviewer` is refused for the author's account, which lacks the
permission.

Later-mapping limit, found on 2026-12-07 by the independent review of the UP-0027 draft and reproduced the same day on
the `next` build `b9c2760a3` and on the build of the pull request head `9b8d3817b`: after a run without `--auto` with
the codebase documents present, a line added to `.planning/codebase/CONVENTIONS.md` makes the next `--auto` run report
`Generated 4/6 sections. Fallback: skills. Skipped (manually edited): conventions.`, while a run without `--auto` picks
the change up. A section generated from an older version of its source document still counts as edited once that
document changes, because nothing records what the generator wrote before. The limit predates the pull request, which
does not remove it. After the author's approval, the pull request body was edited on 2026-12-07: "Two limits stay as on
`next`" became "Three limits stay as on `next`", with this limit named between the other two. The self-test report
still validates (`ok_report`), and the re-run checks pass except "Reviewed or maintainer", which waits for a
maintainer's approval as before.

Maintainer review on 2026-12-10T18:45:33Z: trek-e requested changes at `9b8d3817b0cc2005932a45700ba69f9b65304771`
([review](https://github.com/open-gsd/gsd-core/pull/7103#pullrequestreview-6286092738)). It is the first review of the
pull request, with Blocker 0, Major 0, Minor 3 and Nit 0. It finds the acceptance criteria of #7040 met and no conflict
with `next`, and it ran no test, because CI is its test evidence. Minor 1: `detectManualEdit` re-derives the
normalization of the write per section instead of sharing it, while the write normalizes the whole document once with
`prior` from `readPriorMarkdown` (2 MiB cap), so above `MAX_SCOPED_EDIT_DISTANCE` (400 lines,
`src/markdown-line-diff.cts:19`) the two can disagree and the docs do not cover that case; the fix is one function that
both the write and the detector call, or a row that pins the over-400-line case and a note in `docs/CONFIGURATION.md`.
Minor 2: the three properties run the shared 200 runs, each run spawns the CLI two to four times, which is roughly 1,000
child processes, and the sibling `tests/code-review-disposition.property.test.cjs` lowers `numRuns` for exactly this
reason; the fix is an explicit lower `numRuns`. Minor 3: "hand-edited sections stay skipped" is generative only for an
added bullet line, while whitespace-only hand edits have three fixed examples; the fix is a property that applies a
random single-character edit inside the non-marker text of a section and asserts that the section is kept. No reply and
no change answer the review yet.

Merge of `next` on 2026-12-13: the branch was behind `next`, and `a2e507b7d6` was merged in cleanly as `a36ac28eb5`,
with the parents `9b8d3817b0` and `a2e507b7d6`, committed at 2026-12-12T16:35:50Z and pushed on 2026-12-13, with its
first check suite created at 01:28:01Z. The author approved the push and each body edit of 2026-12-13; that is the
author's statement and was not read from upstream. The timeline holds no force-push event. The compare
`a2e507b7d6...a36ac28eb5` reads ahead by 3, behind by 0, four files. The body names the new head and reports the full
suite in a Linux container with exit 0 and, summed over its 35 chunks, 67,842 tests, 67,518 pass, 0 fail, 323 skipped
and 1 todo, and 148 tests in the three CLAUDE.md test files. On `a36ac28eb5` the latest run of every check passed or was
skipped except `Reviewed or maintainer`, which reflects the open changes-requested review.

State on 2026-12-13: read on 2026-12-13, the pull request is open and not a draft, it has no label and no comment, its
head is `a36ac28eb5`, its merge state is `blocked`, three reviewers of the repository are requested, and the
changes-requested review of 2026-12-10 is its only review. Next step: answer the three Minor findings with changes and a
reply through the pull request steps of ADR-0013, with the author's approval before anything is pushed or posted, and
then ask for the review again, as the amendment of 2026-12-08 says of a response to a CHANGES_REQUESTED review. That is
the author's decision. The refresh that the maintainer ruled for #7107 depends on this pull request
([UP-0027](0027-gsd-map-codebase-claude-md-not-refreshed.md)). The record stays `reported`, because the lifecycle of
ADR-0013 moves it to `fixed-upstream` only when a released GSD version contains the fix.

Answer to the review, prepared on 2026-12-13: eight commits on top of `a36ac28eb5`, the last
`03712c37ea9824d5cc0677c5a31bb6621d4ff6ae`, in the local clone. The merge-tree check against `next` at `2154f58acd`
showed no conflict, so `next` was not merged again; the merge base stays `a2e507b7d6`. Probes on builds of the merge base
and of the published head showed that Minor 1 was more than a wrong report: an unedited section that the write had
re-spaced was written back from its raw body, and for a large section that crossed the 400-line scope, so the write
re-spaced the whole file and lost a blank line removed by hand in another section and the spacing of hand text outside
the markers. The commits, in order:

- `41a6c9893`: an unedited section that already holds its persisted form is left as it is (`detectManualEdit` became
  `classifyAutoSection` with the dispositions `edited`, `replace` and `current`); a row pins the over-400-line case.
- `7cce7002e`: the properties run 50 cases (Minor 2); the block takes about 7 s instead of 24 s.
- `877e0b533`: a property with one visible character inserted, deleted or replaced inside a random section (Minor 3);
  a detector that regenerates an unmatched section fails it on the first case.
- `2a75ba43ace6f209c54ad08c75a6bedf6043eb39` and `762088420`, from review round 1: the white-space exemptions also hold for the persisted form, the
  byte-for-byte check runs before the comparison of `next`, a moved source refreshes the marker, and the property
  inserts at code-point boundaries.
- `3f7b9b00f`, `a2090a80f` and `03712c37e`, option B of the author on 2026-12-13 after review round 2: the write and the
  detector take `prior` from one function, `markdownWritePrior` (the reviewer's first fix of Minor 1), and
  `docs/CONFIGURATION.md` names the remaining limit: the prediction models a write into the file as it is now, so a
  section whose spacing an earlier write left differently, or a large section whose rewrite crosses 400 lines, can be
  reported as edited; its text is then not replaced. The author chose on 2026-12-13 to finish this pull request with that
  limit and to take up the fingerprint idea right after it (todo of 2026-12-13).

Reviews: round 1 (fresh agent, Codex, local CodeRabbit run 2) and round 2 (fresh agent, Codex, CodeRabbit run 3), a
focused Codex check of `3f7b9b00f`, CodeRabbit run 4 on `a2090a80f`, and a fact check and two reader passes of the
reply and the body. Every finding was fixed in code or text, except the two that the Contract answers and the
documented limit above. The 37 tests of the `#7040` block pass; against a build of the merge base 17 fail (13 fix rows
and 4 properties) and 20 pass.

Publication on 2026-12-13, approved by the author: the branch was pushed without force from `a36ac28eb5` to
`03712c37e`, the body was replaced (new head, the changed fix and limit wording, 37 tests, and the full suite in a Linux
container at `03712c37e` with exit 0: 67,849 tests, 67,525 pass, 0 fail, 323 skipped, 1 todo; a first run at that head
had one failure in `tests/claude-local-uninstall-settings-local.test.cjs`, `ENOENT` under `hooks/dist/`, which passed on
the rerun), and the reply was posted at 10:45:25Z
([comment](https://github.com/open-gsd/gsd-core/pull/7103#issuecomment-7670785836)); the body and the reply read back
equal to the approved texts. The review request to trek-e through the API returned 404 for the pull request's author,
so the author's agent pressed "Re-request review" in a browser session the author signed in to, at 10:47:02Z. On
`03712c37e` every check passed or was skipped except `Reviewed or maintainer`, which waits for a maintainer's approval.
Next step: wait for trek-e's review; the fingerprint todo of 2026-12-13 starts now.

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

### Merge of open-gsd/gsd-core#7103 (2026-12-16)

trek-e reviewed the head again on 2026-12-16, asked for one change, approved it and merged the pull request:

- [review 6362958008](https://github.com/open-gsd/gsd-core/pull/7103#pullrequestreview-6362958008), CHANGES_REQUESTED at
  00:49:37Z on `03712c37e`, with one nit: the write checked the `.md` extension twice.
- The reply from the author's account at 01:22:12Z,
  [comment 7755691662](https://github.com/open-gsd/gsd-core/pull/7103#issuecomment-7755691662): the nit is fixed in
  `9936d234b`.
- [review 6374246466](https://github.com/open-gsd/gsd-core/pull/7103#pullrequestreview-6374246466), APPROVED at
  15:21:18Z on `9936d234b`.
- Added to the merge queue at 15:21:21Z and merged into `next` at 15:52:37Z as merge commit `ab3c89e34`. The closing
  reference closed #7040 as completed at 15:52:39Z.

The posted reply of 01:22:12Z ends with the footer
`_Prepared with an AI coding agent; I reviewed and approved the text before posting._` (read on 2026-12-23), and this
repository holds no draft, review or approval of it.

v1.25.0, the latest release, does not contain the merge commit: the compare `v1.25.0...ab3c89e34` reads `ahead` by 27
commits, read on 2026-12-23. So the record stays `reported` until a release does, and then "How to verify removal" runs.
The fingerprint and the follow-ups that build on this fix are recorded in
[UP-0034](0034-gsd-claude-md-section-fingerprint.md). Next step: wait for a GSD release that contains `ab3c89e34`.
