---
id: "UP-0024"
product: "gsd"
product-version: "1.24.0"
status: "fixed-upstream"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7039", "https://github.com/open-gsd/gsd-core/pull/7075"]
reported: "2026-12-06"
updated: "2026-12-23"
---

# UP-0024: The Project Skills table of `generate-claude-md` misreads block scalar and quoted skill descriptions

## Symptom

`gsd-tools generate-claude-md` lists the project skills in a table and takes each description from the `description` key
of the `SKILL.md` front matter. The reader is line-based, not YAML, and two kinds of description come out wrong. When the
description is a YAML block scalar, written `description: >` (folded) or `description: |` (literal) with the text on the
indented lines below, the indicator ends up in the table cell: a folded description starts with `> ` and a literal one
with `\| `, which the generator escapes like any pipe. A `>-` indicator stays `>-`, and so do `|-`, `|+` and `|2`. A
blank line inside a block scalar ends the description, so `description: |` with two paragraphs keeps only the first. A
quoted one-line description keeps its quotes (`"Quoted: one line."`). A plain description on one line is copied as it
is.

Seen in this repository: the Project Skills rows of `.claude/CLAUDE.md` for `dynamic-consistency-boundaries` and
`verify-touched-modules` start with `> `, because their descriptions are folded scalars. Reproduced on 2026-12-06 with
the fixture below. The code is the same in GSD 1.23.0, the version `governance/gsd-version` pins, and in 1.24.0, the
latest release on 2026-12-06, which the reproduction used.

Impact on this repository: cosmetic. The three skill descriptions of this repository (two folded scalars without an
empty line and one plain line, checked on 2026-12-06 in `.claude/skills/*/SKILL.md`) hit only the indicator, and no
description is quoted. The stray `> ` stays in the managed Project Skills section, which is kept exactly as generated
([ADR-0028](../adr/0028-generated-claude-md-sections.md)), so the two rows keep it. The product `gsd` has no pinned key that the dependency-update advisory compares, so the
advisory never shows this record.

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

3. Create `.claude/skills/paragraphs/SKILL.md`, a literal block of two paragraphs with an empty line between them:

   ```text
   ---
   name: paragraphs
   description: |
     Para one.

     Para two.
   ---

   # Paragraphs
   ```

4. Create `.claude/skills/quoted/SKILL.md`, a quoted one-line description:

   ```text
   ---
   name: quoted
   description: "Quoted: one line."
   ---

   # Quoted
   ```

5. Run `node <package>/gsd-core/bin/gsd-tools.cjs generate-claude-md`. It generates the `skills` and `workflow`
   sections, uses the fallback text for the other four, and writes `.claude/CLAUDE.md`, whose Project Skills section
   reads:

   ```text
   <!-- GSD:skills-start source:skills/ -->

   ## Project Skills

   | Skill | Description | Path |
   |-------|-------------|------|
   | demo | > Explain the demo skill on two lines. | `.claude/skills/demo/SKILL.md` |
   | literal | \| First line. Second line. | `.claude/skills/literal/SKILL.md` |
   | paragraphs | \| Para one. | `.claude/skills/paragraphs/SKILL.md` |
   | quoted | "Quoted: one line." | `.claude/skills/quoted/SKILL.md` |
   <!-- GSD:skills-end -->
   ```

The `paragraphs` row lost `Para two.`, and the `quoted` row kept its quotes. More skills in the same kind of fixture
(rerun on 2026-12-06): a description `>-` over two lines gives `>- Explain the chomp skill on two lines.`, the forms
`|-`, `|+` and `|2` keep their indicators the same way, and a plain description on one line
(`description: Explain the plain skill on one line.`) gives the text unchanged.

## Root cause

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, `extractSkillFrontmatter` (lines 480 to 510) is a line-based reader,
not a YAML parser. It splits the front matter into lines. For the key `description` it assigns the trimmed raw text
after the colon (line 498), which is `>` or `|` for a block scalar and the text with its quotes for a quoted
description, so an indicator or the quotes stay. Lines 502 to 507 append an indented line to the description and reset
`currentKey` on any other line, an empty one included, so after a blank line inside a block scalar no later line counts
as a continuation and the text after it is dropped. `generateSkillsSection` then escapes backslashes and pipes, turns
newlines into spaces and builds the row (lines 467 to 473, the escaping at line 470), so `|` becomes `\|`.

Source: the TypeScript lines of `src/profile-output.cts` at the v1.24.0 commit are 556 to 585 for
`extractSkillFrontmatter` and 541 to 546 for the table
([permalink](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L556-L585)).
The code is unchanged on `main` (commit `a2d97ec040`, read on 2026-12-06). On `next`, the default branch (commit
`6936743236`, read the same day), the generators and the command functions take a project context (`ctx`) instead of
`cwd`; the cited logic is unchanged, and the function sits at lines 563 to 592 and the table at lines 548 to 553.

The package already has a front matter reader that parses all four forms: `extractFrontmatter` in
`gsd-core/bin/lib/frontmatter.cjs` (line 778; `src/frontmatter.cts` line 792). Run on 2026-12-06 against the four
fixture files, it returns the description `Explain the demo skill on two lines.` with a trailing newline for the folded
scalar, `First line.\nSecond line.` with a trailing newline for the literal one, `Para one.\n\nPara two.` with a
trailing newline for `paragraphs` and `Quoted: one line.` without quotes for `quoted`. It also parses `>-`, `|-`, `|+`
and `|2` descriptions without the indicator. `profile-output.cjs` does not use it.

## Workaround

None in code. By the author's decision of 2026-12-13 ([ADR-0028](../adr/0028-generated-claude-md-sections.md)) the
managed sections of `.claude/CLAUDE.md` are kept exactly as generated, and the two existing descriptions keep their
folded form, which YAML allows. A plain, unquoted `description` on one line avoids the defect, and the skill
`add-project-skill` asks new skills for one, but no existing file is changed for it. No file carries a marker for this
record.

## Removal criteria

Not applicable while there is no workaround. The record moved to `reported` on 2026-12-06, when the issue was posted,
and moves to `fixed-upstream` when a GSD release contains the fix.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. The rows read
`| demo | Explain the demo skill on two lines. | ... |` and `| literal | First line. Second line. | ... |`, without
`>` or `\|` at the start of the description. The `paragraphs` row holds both paragraphs, `Para one.` and `Para two.`,
and the `quoted` row reads `Quoted: one line.` without the quotes.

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

Search for a competing pull request, GET requests only: `gh pr list -R open-gsd/gsd-core --search "7039" --state all`
returned no pull request on 2026-12-06, and the search `7039 in:title,body` again none on 2026-12-07, before
[open-gsd/gsd-core#7075](https://github.com/open-gsd/gsd-core/pull/7075) was opened; the issue was then open with the
labels `bug` and `confirmed-bug`. No other search, for example for open or draft pull requests that touch
`src/profile-output.cts`, is recorded.

## Local CodeRabbit review

`open-gsd/gsd-core` has a `.coderabbit.yaml`, so ADR-0013 asks for a local review, although CodeRabbit is not installed
on the repository. Run 1 used CLI 0.9.7, as `coderabbit --version` printed, pinned through `MISE_ENV=upstream`, and
printed the banner `New update available! 0.9.7 -> 0.9.8`. During run 1 the CLI replaced its own binary in the 0.9.7
install directory, so runs 2 to 7 ran CLI 0.9.8 while the pin stayed 0.9.7 (see the correction at the end of this
section). Every run took place inside the upstream clone, whose `origin` is the author's fork and whose `upstream` is
`open-gsd/gsd-core`, with `review --committed --base-commit <sha> --fresh --plain`. The mode was Free in every run,
determined from the line the CLI printed, which says, without the repository name that opens it, "is not connected to a
CodeRabbit organization you can access, so this review will use the free CLI allowance." The CLI named the author's fork
there, because it took the repository from the `origin` remote and not from `upstream`. This section was written on
2026-12-07, after the pull request was opened, from the notes of the session; the raw CLI outputs of all seven runs are
kept outside the repository, and were found on 2026-12-08.

- Run 1, 2026-12-06: CLI 0.9.7, repository `open-gsd/gsd-core`, base `3102e77c9886aa2369a2abbd8833d24fbcc6a455`, head
  `a302d5293a126063526312c7dba9217920d9d488`, mode Free from the printed line. No findings, 3 files reviewed.
- Run 2, 2026-12-06: CLI 0.9.8, repository `open-gsd/gsd-core`, base `a59ff78ac1b2e84e08b596f92c4da926e343375e` (after a
  rebase), head `9260ff79ee902fe58b7694704c7dbeebad4f56c2` (the selector design), mode Free from the printed line. Two
  minor findings: (a) a comment-only header, `description: # summary` with an indented `Run tests`, rendered
  `# summary Run tests`; (b) an empty `description:` with a plain next-line value went through YAML and lost the text
  after ` #`. Both were fixed first in `c583b91eddbf7c6f07f4bc80be36f7e65c6c81c7`, which extended the selector, and then
  superseded by the redesign `dfc98d493b262e45b57817854559afcba0d8d4e1`; with it (a) renders `Run tests` and (b) is the
  disclosed YAML comment behaviour, and test rows pin both.
- Run 3, 2026-12-06: CLI 0.9.8, repository `open-gsd/gsd-core`, base `a59ff78ac1b2e84e08b596f92c4da926e343375e`, head
  `c583b91eddbf7c6f07f4bc80be36f7e65c6c81c7`, mode Free from the printed line. Two minor findings: (a) comment lines
  between `description:` and a next-line block scalar made the selector skip YAML; (b) a blank separation line before a
  next-line quoted value cleared the line reader's state, giving an empty cell. Both were resolved by the redesign
  `dfc98d493b262e45b57817854559afcba0d8d4e1`, which hands them to YAML, with the test rows
  `a comment-only header and a comment line before a folded next-line value` and
  `a blank line before a double-quoted next-line value` added.
- Run 4, 2026-12-06: CLI 0.9.8, repository `open-gsd/gsd-core`, base `a59ff78ac1b2e84e08b596f92c4da926e343375e`, head
  `dfc98d493b262e45b57817854559afcba0d8d4e1`, mode Free from the printed line. A first attempt, the fourth review within
  the hour, was refused with "Review limit reached" (the Free CLI allows 3 reviews per hour). The rerun after the reset
  reported "No new findings". The CLI still listed the two findings of run 3 as previous findings, because it keeps them
  until `coderabbit review findings --clear`, which was not run.

The commits after run 4 and before the maintainer review were not re-reviewed by CodeRabbit. They changed comments only
(`5a276ea`), rebased the branch onto `09a591d6f` without conflicts (`4ac233e8b`) and backfilled the pull request number
of the changeset (`afe3c6b26af57ef29d4763ea10ecd6bda8b0676e`).

Runs 5 to 7 reviewed the review-response commits on 2026-12-07, with CLI 0.9.8 and the same mode and flags, comparing the
branch against the local `next`; the CLI printed `Compare : fix/7039-skill-description-yaml → next` and not the base SHA, so
no base SHA is recorded. Each head below is the commit made shortly before the run, matched by time from the reference
log of the clone and the times of the saved outputs (`cr5.log` to `cr7.log` in the session's scratch directory). All
three printed the Free-mode line and reviewed three files: `.changeset/lively-wasps-parade.md`,
`src/profile-output.cts` and `tests/profile-output.test.cjs`.

- Run 5, head `4f75942918b5c30206932b716cb4029cfdc85554`: one minor finding. The plain-scalar check used `\S` after
  `-`, `?` or `:`, so `description: -` followed by a no-break space and `Run #1 tests` fell back to YAML and lost
  ` #1 tests`; YAML separation white space is only space or tab. Fixed in
  `75795e51e11caa5ea5c85ec65503c99841a09200`, which accepts any character other than space or tab there and adds a test
  row.
- Run 6, head `aad4245312af41ca3b98a1b5e9066082ae4a0f3e`: "No new findings", with the finding of run 5 still listed as
  a previous finding.
- Run 7, head `75795e51e11caa5ea5c85ec65503c99841a09200`: "No new findings", with the same previous finding listed,
  because `coderabbit review findings --clear` was not run.

Correction of 2026-12-08: this section first said that every run used CLI 0.9.7, taken from the notes of the session,
and that the raw CLI outputs were lost. Both statements were wrong. The outputs of all seven runs are kept outside the
repository. The output of run 1 was created at 2026-12-06T15:44:04Z and last written at 15:46:19Z, and it shows the
banner `New update available! 0.9.7 -> 0.9.8`. The binary in the 0.9.7 install directory was created at 15:44:18Z and
changed at 15:46:19Z, the end of run 1, so the CLI replaced its own binary during that run. The outputs of runs 2 to 4
were written between 16:07Z and 16:47Z on 2026-12-06 and those of runs 5 to 7 between 04:13Z and 04:27Z on 2026-12-07,
and none of the six shows the banner. On 2026-12-08 the SHA-256 of the installed binary equalled the one of the binary
in the 0.9.8 release archive of `cli.coderabbit.ai` and differed from the 0.9.7 one, as
[UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md) found on 2026-12-07. So run 1 ran CLI 0.9.7, and runs 2 to 7
ran CLI 0.9.8. `coderabbit update` was not run. The findings and resolutions above are unchanged.

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`), posted through
`https://github.com/open-gsd/gsd-core/issues/new?template=bug_report.yml` by pasting each block field into the field of
the same label. The footer closes `Additional context`, and the form appends the Privacy Checklist after it.

Status on 2026-12-06: posted as [open-gsd/gsd-core#7039](https://github.com/open-gsd/gsd-core/issues/7039) with
`gh issue create`, after two independent reviews by fresh agents and the author's approval of the text. The issue was
created from the command line instead of through the form named above, so its body writes out the layout of the form:
every field as a `### <label>` section in the order of the form, the log in a `shell` fence as the `render` attribute of
the form produces it, the configuration field empty, `_No response_` in each empty field and the Privacy Checklist last.
The title line and the block below match the posted title and body field for field, read back with
`gh issue view 7039 -R open-gsd/gsd-core --json title,body` on 2026-12-06. Because a non-collaborator cannot add labels
with `gh issue create`, the form's `bug` label could not be set and is left to the maintainers. Read back with
`gh issue view 7039 -R open-gsd/gsd-core --json labels` on 2026-12-06, the issue carried the label `needs-triage` and no
other, added automatically by `github-actions[bot]` within seconds of creation, as the events of the issue show. By the
author's decision of 2026-12-06 the line before the footer offers a fix pull request with a regression test once a
maintainer confirms the bug.

Maintainer triage on 2026-12-06 ([comment](https://github.com/open-gsd/gsd-core/issues/7039#issuecomment-7458827569)),
which the comment marks as generated by AI during triage: read back on 2026-12-06 from the labels and the events of the
issue, the maintainer removed `needs-triage` and set `bug` and `confirmed-bug`. The triage reproduced the bug on `next`
at `f7e5620ce6`: for the four SKILL.md files of the issue the Project Skills table shows `> Explain the demo skill on
two lines.`, `\| First line. Second line.`, `\| Para one.` and `"Quoted: one line."`, while the package's own
`extractFrontmatter` returns the correct text for all four. Root cause as the comment gives it:
`extractSkillFrontmatter` (`src/profile-output.cts:563-592`) is a line reader that stores the raw text after
`description:` (`>`, `|` or the quoted string) and resets its continuation state on a blank line, so text after a blank
line inside a block scalar is dropped, and `generateSkillsSection` then escapes the `|` indicator
(`src/profile-output.cts:551`). It was added in `b5992684e4`. Desired behaviour in the Agent Brief: the description cell
holds the YAML-parsed description text, paragraphs folded into one cell, using the front matter parsing that the package
already ships, `extractFrontmatter` of `src/frontmatter.cts`. Acceptance: folded, literal, two-paragraph literal and
quoted descriptions, and `>-`, `|-` and `|+`, render as their parsed text with no indicator and no quotes, a plain
one-line description is unchanged, a `|` inside a description is still escaped, and skills with missing or invalid front
matter are skipped as before. The comment puts the name and path columns, the no-skills fallback text and the default
mode flip (#6159) out of scope.

No answer in the issue is due under the ADR-0013 amendment of 2026-11-28, because the comment contains no question,
request or decision awaiting the author; the fix pull request is the next upstream text. Author decision of 2026-12-06:
prepare a fix pull request for each of the four issues, in the order #7039, #7040, #7037 and #7038 (UP-0024, UP-0025,
UP-0022 and UP-0023), each through the pull request steps of ADR-0013 and with the author's approval before publication.
The record stays `reported`, because the lifecycle of ADR-0013 has no state for a confirmed bug.

Pull request on 2026-12-07: [open-gsd/gsd-core#7075](https://github.com/open-gsd/gsd-core/pull/7075), opened with
`gh pr create` against `next` from the branch `fix/7039-skill-description-yaml` of the author's fork, after the author
approved the final diff and text on 2026-12-07. Its title is
`fix(#7039): show the parsed skill description in the skills table`. The body uses the fix template
`.github/PULL_REQUEST_TEMPLATE/fix.md`, holds `Closes #7039` and ends with the AI-assistance footer. The pull request
has two commits: `4ac233e8b`, the fix, on the `next` commit `09a591d6fc816838893d01ae1d6ed8ab1300c39c`, and
`afe3c6b26af57ef29d4763ea10ecd6bda8b0676e`, which backfills the pull request number of the changeset (`pr: 0` became
`pr: 7075`) as a new commit, without a force-push.

Steps of the pull request procedure of ADR-0013 followed for this pull request. Step 1: the branch is based on
upstream `next` and was rebased onto `09a591d6fc816838893d01ae1d6ed8ab1300c39c` without conflicts. Step 2: the search
for a competing pull request, see Prior reports. Step 5: review rounds 1 and 2 found no major finding; control review 1
found a major finding, a quadratic regular expression in the cell rendering, which was fixed; control review 2 found no
major finding. The local CodeRabbit review of the second amendment of 2026-12-06 ran four times, see the section
`Local CodeRabbit review`. Step 6: the final review after the sync found no major finding, and its two minor findings
were applied (the wording on duplicate keys, and the wording on the ` #` comment start against the triage); after the
redesign a second final review found no major finding, and its minor findings were applied (the triage note on
"skipped" against "listed", the wording of `FIELD_LINE_BREAK_RE`, a stale doc comment and comment grammar). Step 7: the
author approved the final diff and text on 2026-12-07 before `gh pr create`. For code style, the upstream
`npm run lint` and `npm run lint:ci` exit 0.

Design as merged into the pull request: the description is taken from `extractFrontmatter` whenever it parses to a
string, as the skills manifest of `src/init.cts` and `src/health-diagnostic-rules/project-skills-budget.cts` already
read it. The line reader stays as the fallback when YAML refuses the block or the value is not a string. The cell is
split on every line terminator (LF, CR, NEL, LS, PS), the pieces are trimmed, empty ones are dropped and the rest are
joined with one space. The remaining C0 and C1 control characters except tab, and DEL, become a space. Every match is of
a single character, as the upstream ADR-3212 §5 asks. The visible consequence, disclosed in the pull request and its
changeset, is that in an unquoted description a ` #` starts a YAML comment, so the text after it is no longer shown;
quoting keeps it. The pull request offers the maintainer to change that.

History in short: a first version used YAML everywhere. After the first final review the author was asked, and a
selector that keeps plain descriptions unchanged was tried: YAML only for a value that starts with `>`, `|`, `"` or
`'`, or is empty. CodeRabbit runs 2 and 3 each found YAML corners that the selector missed, which showed the selector to
be a hand-rolled YAML parser. The design went back to YAML everywhere, which matches the desired behaviour of the
triage ("the YAML-parsed description text, … using the front matter parsing that the package already ships") and the
other skill readers of the package.

Tests: about 41 cases whose names start with `#7039:` in `tests/profile-output.test.cjs`. That test file, with the head
tests run on a build of `next`, gives 73 tests with 27 failures, all of them #7039 cases, and 73 of 73 pass on the head.
`tests/claude-md.test.cjs` and `tests/profile-output.test.cjs` together pass 100 of 100. Full suite: `npm test` at
`afe3c6b26af57ef29d4763ea10ecd6bda8b0676e` in a fresh clone after `npm ci`, in a Linux `node:24` Docker container
(Debian 12, Node v24.23.0): 66136 tests, 65826 pass, 0 fail, 309 skipped, 1 todo. On macOS with Node v24.20.0,
`npm run test:unit` has six failures that fail the same way on the base commit, checked on a base build in a temporary
worktree, and are caused by the environment (for example `/private/var` against `/var` in a `realpath`): decisions
#4939, effort-local-install #4988, git-head-tree #4432 F6, gsd-mcp-server #5325 (two) and host-integration #2627 (the
dispatch-isolation CLI route). Upstream CI on 2026-12-07: 14 checks pass. `Self-test report` first failed with
`fail_suite_not_passed`, because the report said `full_suite: skipped`; after the Linux run the report was updated, the
author having approved the new JSON, and the check passed. `Reviewed or maintainer` fails with `fail_no_approval`
until a maintainer approves, which is expected.

Approvals of the author recorded for this pull request: the answer to the design question put to the author after the
first final review, the approval of the final diff and text on 2026-12-07 before `gh pr create`, and the approval of the
new self-test report JSON. No other approval is claimed. The record stays `reported`, because the lifecycle of ADR-0013
moves it to `fixed-upstream` only when a released GSD version contains the fix, and an open pull request is not a
release.

Maintainer review on 2026-12-07T02:50:31Z: trek-e requested changes at `afe3c6b26af57ef29d4763ea10ecd6bda8b0676e`
([review](https://github.com/open-gsd/gsd-core/pull/7075#pullrequestreview-6215028735)), with Blocker 0, Major 1,
Minor 2 and Nit 0. Major 1: a plain one-line description that contains ` #` lost the text after it
(`Workaround for issue #123 in the parser` rendered `Workaround for issue`), against the regression list of the Agent
Brief ("a plain one-line description is unchanged"); the review leaves accepting the YAML behaviour to the maintainer's
ruling. Minor 1: `description: # note` with no value showed `# note`, because YAML reads null there and the line reader
took over. Minor 2: the cell sanitizer had no fast-check property, which the upstream test conventions require for
parsers. The review lists the name column, missing front matter, escape order, non-string values and the changeset as
verified, not findings, and notes that fork CI is not released while the verdict has findings.

Response, published on 2026-12-07 after the author approved the diff and text: three new commits on the branch, without
a force-push.

- `4f75942918b5c30206932b716cb4029cfdc85554` keeps a plain one-line description as written.
- `aad4245312af41ca3b98a1b5e9066082ae4a0f3e` extends that to every plain description, wrapped lines included.
- `75795e51e11caa5ea5c85ec65503c99841a09200` decides "plain" on the white space of YAML itself (the CodeRabbit finding
  of run 5 and a control review finding).

Design at `75795e51e`: when the value on the key line, with only space and tab stripped after the colon, starts a YAML
plain scalar (`ns-plain-first`; after `-`, `?` or `:` the next character must not be space or tab), the description is
the line reader's text, exactly as on `next`, wrapped lines included. Every other description is the YAML value of
`rawFrontmatterField(content, 'description')`: a string is used as parsed, null gives an empty cell (`description:` and
`description: # note`), and anything else, or a block YAML refuses, falls back to the line reader. The cell rendering
is the exported `skillsTableCell`, checked by two fast-check properties seeded through
`tests/helpers/fast-check-setup.cjs`. Property 1: no line terminator, no control character other than tab, no unescaped
`|`, no outer white space, and the visible characters of the input kept in order. Property 2: a one-line text with no
terminator, control character, backslash or pipe is its own trimmed cell. New test rows cover a ` #` on a wrapped line,
an indented comment line shown as before, a no-break space before a quote and after `-`, a column-0 comment, and
comment-only and empty descriptions giving an empty cell.

Reviews before publication: independent fresh-agent reviews and a control review of the code found that a ` #` on a
wrapped plain line was still cut, which led to the key-line rule, and that trimming stripped a no-break space and a BOM
before the plain check, which led to stripping only space and tab; both were fixed before publication. The reply text
got an independent review.

Tests at `75795e51e`: `tests/profile-output.test.cjs` on a build of `next` has 81 tests with 28 failures (26 #7039 rows
and both properties, since `skillsTableCell` does not exist there); `tests/claude-md.test.cjs` and
`tests/profile-output.test.cjs` together pass 108 of 108; `npm run lint` and `npm run lint:ci` exit 0. Full suite:
`npm test` in a Linux `node:24` container (Node v24.23.0): 66144 tests, 65834 pass, 0 fail, 309 skipped, 1 todo. The
self-test report JSON in the body names head `75795e51e11caa5ea5c85ec65503c99841a09200`.

Publication: the pull request body and the changeset were updated, and the reply
([comment](https://github.com/open-gsd/gsd-core/pull/7075#issuecomment-7473162292)) was posted at 05:50:36Z with the
AI-assistance footer. The reply lists three trade-offs and asks the maintainer to choose. A plain value on the line
after an empty `description:` is read as YAML, which is a change from `next`. Plain descriptions keep the quirks of the
line reader. The early return for plain descriptions could be dropped if the maintainer wants YAML everywhere. A fact
check after posting found a wrong claim about which property-test mutations are caught, "one-line change" in place of
the real extent, the next-line case not named as a change from `next`, and the fallback not named. With the author's
approval the comment was edited at 06:12:59Z, with an edit note in italics before the footer. The author re-requested
trek-e's review at 06:02:31Z. On 2026-12-07 the review stays CHANGES_REQUESTED and waits for trek-e. `Self-test report`
passes at `75795e51e`, and `Reviewed or maintainer` fails until a maintainer approves. The branch is behind `next`
without conflicts; it is not updated unless a maintainer asks.

Approval and merge, as read with GET requests on 2026-12-11 at 06:38Z (UTC). trek-e merged `next` into the branch
twice, as `b8c1be17a4` at 18:31:46Z on 2026-12-10 and as `811f7f9491` at 03:44:23Z on 2026-12-11, without a change of
the fix: the three files of the pull request have the same blobs at `75795e51e` and at `811f7f9491`. On `b8c1be17a4`,
`Required tests` failed through a Windows conformance shard, in `tests/plan-phase-drift-guard.test.cjs`, which the pull
request does not touch. trek-e opened issue [#7158](https://github.com/open-gsd/gsd-core/issues/7158) for it at
03:44:46Z (the drift-guard step 13b test killed at a 15 s wall clock on Windows) and the fix pull request
[#7159](https://github.com/open-gsd/gsd-core/pull/7159) at 04:08:58Z, which was merged at 05:35:10Z and closed #7158 as
completed. After each merge `Self-test report` failed, because the report JSON in the body still named the head
`75795e51e` and not the new head, which the review below calls `fail_stale_sha`; on `811f7f9491` it failed at 03:44:40Z,
and `Required tests` passed there at 04:20:41Z. trek-e approved at `811f7f9491` at 04:23:24Z
([review](https://github.com/open-gsd/gsd-core/pull/7075#pullrequestreview-6292892250)) with no finding (Blocker,
Major, Minor and Nit all zero): the three findings of 2026-12-07 are fixed, "the owner's ruling on the trade-offs in
the reply is to keep plain descriptions as they are", `Self-test report` is advisory and not required on `next`, and
`Reviewed or maintainer` is satisfied by that review.

With the author's approval, the orchestrating session of 2026-12-11 ran a fresh `npm test` at head `811f7f9491` in a
Linux `node:24` container and updated the self-test report JSON in the body to that head, read back equal; these are
that session's facts, which a GET read cannot repeat. `Self-test report` then passed at 04:52:53Z. The figures of that
run are quoted verbatim from the `output_excerpt` of the JSON in the live body, their public source, read at 06:39:31Z:
"summed over 35 chunks, tests 67518, pass 67194, fail 0, skipped 323, todo 1", "108/108" for the two targeted test
files, and "npm run lint and npm run lint:ci exit 0". trek-e merged #7075 into `next` at 05:15:58Z on 2026-12-11, as
the merge commit `691826ea508c1794303806eb878e491daf5cd8dd`, and
[#7039](https://github.com/open-gsd/gsd-core/issues/7039) was closed as completed at 05:16:00Z. The latest GSD release
is still v1.24.0, published on 2026-11-29, so no release contains the fix yet, and the record stays `reported` until
one does. This session's assessment, not the author's, is that the amendment of 2026-11-28 of ADR-0013 calls for no
answer: the approval decides the trade-offs that the earlier reply put to the maintainer and asks nothing, and a
thank-you without content is not posted.

Title: bug(generate-claude-md): the Project Skills table misreads YAML block scalar and quoted skill descriptions (indicator kept, text after a blank line dropped)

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

`gsd-tools generate-claude-md` lists the project skills in a table and takes each description from the `description` key of the `SKILL.md` front matter. When the description is a YAML block scalar, written `description: >` (folded) or `description: |` (literal) with the text on the indented lines below, the indicator ends up in the table cell: a folded description starts with `> ` and a literal one with `\| `, which the generator escapes like any pipe. A `>-` indicator stays `>-`. A plain description on one line is copied as it is.

The reader is line-based, not YAML: a blank line inside a block scalar ends the description, so `description: |` with two paragraphs keeps only the first, and a quoted one-line description keeps its quotes (`"Quoted: one line."`).

The Project Skills section as generated for the four skills of the steps below:

~~~markdown
<!-- GSD:skills-start source:skills/ -->

## Project Skills

| Skill | Description | Path |
|-------|-------------|------|
| demo | > Explain the demo skill on two lines. | `.claude/skills/demo/SKILL.md` |
| literal | \| First line. Second line. | `.claude/skills/literal/SKILL.md` |
| paragraphs | \| Para one. | `.claude/skills/paragraphs/SKILL.md` |
| quoted | "Quoted: one line." | `.claude/skills/quoted/SKILL.md` |
<!-- GSD:skills-end -->
~~~

### What did you expect?

The description text without the indicator, without the quotes and with every paragraph, folded into one cell: `| demo | Explain the demo skill on two lines. | ... |`, `| literal | First line. Second line. | ... |`, `| paragraphs | Para one. Para two. | ... |` and `| quoted | Quoted: one line. | ... |`. All four `SKILL.md` files are valid YAML, and the package's own front matter reader (`extractFrontmatter` in `gsd-core/bin/lib/frontmatter.cjs`) parses them to the text without the indicator, without the quotes and with both paragraphs.

### Steps to reproduce

1. In an empty directory, create `.claude/skills/demo/SKILL.md`, `.claude/skills/literal/SKILL.md`, `.claude/skills/paragraphs/SKILL.md` and `.claude/skills/quoted/SKILL.md` with the contents below.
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

`.claude/skills/paragraphs/SKILL.md`:

~~~markdown
---
name: paragraphs
description: |
  Para one.

  Para two.
---

# Paragraphs
~~~

`.claude/skills/quoted/SKILL.md`:

~~~markdown
---
name: quoted
description: "Quoted: one line."
---

# Quoted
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
| paragraphs | \| Para one. | `.claude/skills/paragraphs/SKILL.md` |
| quoted | "Quoted: one line." | `.claude/skills/quoted/SKILL.md` |
<!-- GSD:skills-end -->

### Workaround (if any)

A plain, unquoted description on one line avoids it: `description: Explain the plain skill on one line.` appears in the table unchanged.

### Additional context

Claude Code 2.1.337 on macOS 27.2.1 (Darwin 27.2.0), Node.js v24.20.0, zsh. I first saw this with GSD 1.23.0 installed locally with `npx @opengsd/gsd-core --claude --local`, on two project skills with folded descriptions. Output above is from `node gsd-core/bin/gsd-tools.cjs` of the published 1.24.0 package (the `gsd-tools` bin target) in a fresh directory. The cited code is the same in both versions.

**Analysis**

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, `extractSkillFrontmatter` (lines 480 to 510) splits the front matter into lines. The reader is line-based, not a YAML parser. For the key `description` it assigns the trimmed raw text after the colon (line 498), which is `>` or `|` for a block scalar and the text with its quotes for a quoted description, so an indicator or the quotes stay. Lines 502 to 507 append an indented line to the description and reset `currentKey` on any other line, an empty one included, so after a blank line inside a block scalar no later line counts as a continuation and the text after it is dropped. `generateSkillsSection` then escapes backslashes and pipes, turns newlines into spaces and builds the row (lines 467 to 473, the escaping at line 470), so `|` becomes `\|`.

The same code in the TypeScript source at the v1.24.0 commit: [`extractSkillFrontmatter`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L556-L585) (`src/profile-output.cts` lines 556 to 585) and the [table rows](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L541-L546) (lines 541 to 546).

I read the same file on `main` (commit a2d97ec04071a9d309e0304f11ba23a0c27b2631) and on `next` (commit 6936743236ceb92132d7328fc66b705097caec11) on 2026-12-06. `main` is identical to the v1.24.0 source. On `next` the generators and the command functions take a project context (`ctx`) instead of `cwd`; the cited logic is unchanged, and the function sits at lines 563 to 592 and the table at lines 548 to 553.

The package already has a front matter reader that parses all four forms: `extractFrontmatter` in `gsd-core/bin/lib/frontmatter.cjs` (line 778; [`src/frontmatter.cts` line 792](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/frontmatter.cts#L792)). Run against the four files above, it returns `Explain the demo skill on two lines.` for the folded scalar, `First line.` and `Second line.` on two lines for the literal one, `Para one.`, an empty line and `Para two.` for `paragraphs`, each with a trailing newline, and `Quoted: one line.` without quotes for `quoted`. `extractFrontmatter` also handles `>-`, `|-`, `|+` and indentation indicators. `profile-output.cjs` does not use it.

**Proposed fix**

Could `extractSkillFrontmatter` reuse `extractFrontmatter`, which already parses these files?

**Related**

- #6159 (open, approved): changes what `generate-claude-md` embeds by default and keeps the skills list embedded. It does not mention the description text.
- #1098 (closed): moved the default output file to `.claude/CLAUDE.md` and guarded hand-written files. It did not touch the skills table.

Happy to send a fix PR with a regression test once this is confirmed.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Fix released in GSD 1.25.0 (2026-12-12)

v1.25.0, published at 15:03:03Z on 2026-12-12, contains merge commit `691826ea` of #7075: the compare
`691826ea...v1.25.0` reads 18 commits ahead and 0 behind, read on 2026-12-23. This repository pins 1.25.0 in
`governance/gsd-version` since 2026-12-20. A rerun of the Minimal reproduction on 2026-12-23 with the installed 1.25.0
gave the four rows that "How to verify removal" expects:

- `| demo | Explain the demo skill on two lines. |`
- `| literal | First line. Second line. |`
- `| paragraphs | Para one. Para two. |`
- `| quoted | Quoted: one line. |`

So by ADR-0013 the record moves to `fixed-upstream`, and with no workaround nothing is left to remove. #7040, the next
issue of the order of 2026-12-06, closed on 2026-12-16 when #7103 merged
([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)). Step 3 of the `add-project-skill` skill still gives this defect
as the reason for a one-line description, a reason that no longer holds.
