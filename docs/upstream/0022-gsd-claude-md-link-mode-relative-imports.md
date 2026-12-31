---
id: "UP-0022"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7037"]
reported: "2026-12-06"
updated: "2026-12-31"
---

# UP-0022: `generate-claude-md` link mode writes `@` imports relative to the project root, which load nothing from `.claude/CLAUDE.md`

## Symptom

`gsd-tools generate-claude-md` in link mode (`claude_md_assembly.mode` set to `link`, or
`claude_md_assembly.blocks.<section>` set to `link` for single sections) writes each managed section as an `@` import
with the path of the planning document relative to the project root, for example `@.planning/codebase/STACK.md`. The
path is the same whatever directory the output file is in. Claude Code resolves a relative import against the file that
contains it, not against the working directory. The default output file is `.claude/CLAUDE.md`, so the import points at
`.claude/.planning/codebase/STACK.md`, which does not exist, and the document never loads. The author observed the
missing load in Claude Code 2.1.337 on 2026-12-06 (see Minimal reproduction). Every project that keeps the default
output path is affected.

Found on 2026-12-05 while a regeneration of this repository's `.claude/CLAUDE.md` was previewed in a scratch copy
(`claude_md_path` is `./.claude/CLAUDE.md` in `.planning/config.json`), and reproduced on 2026-12-06 with the fixture
below. The code is the same in GSD 1.23.0, the version `governance/gsd-version` pins, and in 1.24.0, the latest release
on 2026-12-06, which the reproduction used.

Impact on this repository: link mode would keep the Technology Stack, Conventions and Architecture sections short, and
the managed sections cannot move to it while the imports load nothing. By the author's decision of 2026-12-13
([ADR-0028](../adr/0028-generated-claude-md-sections.md)) every managed section is kept exactly as a plain run of the
pinned GSD writes it, in embed mode. The product `gsd` has no pinned key that the dependency-update advisory compares,
so the advisory never shows this record.

## Minimal reproduction

Run on 2026-12-06 with `gsd-core/bin/gsd-tools.cjs` of the unpacked 1.24.0 package (`<package>`) in a fresh temporary
directory. The GSD installer was not run. The draft below uses the command
`npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md` instead, which runs the same script, because the
`gsd-tools` bin of the package points at `gsd-core/bin/gsd-tools.cjs` (`package.json` of 1.24.0); `npx` was not run.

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
4. `ls .claude/.planning/codebase/STACK.md .planning/codebase/STACK.md` prints a `No such file or directory` line for
   the first path and lists the second one, so nothing sits at `.claude/.planning/`, where the import points from
   `.claude/`:

   ```text
   ls: .claude/.planning/codebase/STACK.md: No such file or directory
   .planning/codebase/STACK.md
   ```

Two more fixtures with the same files and one more key in the configuration. With
`"claude_md_path": "./.claude/CLAUDE.md"` the file and the two import lines are the same. With
`"claude_md_path": "./CLAUDE.md"` the project root file gets the same two import lines, and the files they name exist
next to it.

A root `CLAUDE.md` that already holds one hand-written line and no GSD markers is left alone. Run without `--force`, the
same fixture reports `"action": "skipped"`, with a reason that says the existing instruction file has no GSD markers and
is not overwritten without `--force`, and the file stays as it was (the guard at line 1108 of
`gsd-core/bin/lib/profile-output.cjs`). With `--force` the run appends the GSD sections below the existing text, and the
hand-written line stays first (`updateSection`, line 273, the `appended` result for a section without markers; checked
again on 2026-12-06 in a fresh fixture).

The author ran Claude Code by hand on 2026-12-06 on macOS: Claude Code 2.1.337, an interactive session, a trusted folder
that is a git repository. Fixture A is the output of step 2, with `.planning/codebase/STACK.md` holding the heading
`# Technology Stack`, the heading `## Languages` and the bullet `- Kotlin 2.4`. In A, `/context` lists under Memory
files `~/.claude/CLAUDE.md` (199 tokens) and `.claude/CLAUDE.md` (472 tokens) and no imported file. Asked what the
Technology Stack section of its project instructions says, Claude answered that the section is the single line
`@.planning/codebase/STACK.md`, that the import was not expanded, and it read the file with a tool. Fixture B is the same
with the two import lines rewritten to `@../.planning/PROJECT.md` and `@../.planning/codebase/STACK.md`, the fix that the
draft proposes. In B, `/context` lists `~/.claude/CLAUDE.md` (199 tokens), `.claude/CLAUDE.md` (474 tokens),
`.planning/PROJECT.md` (25 tokens) and `.planning/codebase/STACK.md` (31 tokens), so both imported documents load.

## Root cause

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0 every generator returns a root-relative `linkPath`:
`.planning/PROJECT.md` (line 335), `.planning/codebase/STACK.md` or `.planning/research/STACK.md` (lines 343 and 347),
`.planning/codebase/CONVENTIONS.md` (line 393) and `.planning/codebase/ARCHITECTURE.md` (line 414).
`buildSectionContent` (lines 1085 to 1091) writes `@${gen.linkPath}` unchanged, whatever directory `outputPath` (line
1075, default `.claude/CLAUDE.md` at line 1045) is in, and the `--auto` branch builds the same string as the expected
body (lines 1139 to 1141). A fix that changes the import also changes this expected body, so a file that holds the old
import would look edited to `--auto`, the comparison that UP-0025 describes.

Source: the TypeScript lines of `src/profile-output.cts` at the v1.24.0 commit are 418, 427 to 431, 466 and 483 for the
link paths, 1161 for the default output path, 1203 to 1209 for `buildSectionContent` and 1259 to 1261 for the expected
body
([permalink](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1203-L1209)).
The code is unchanged on `main` (commit `a2d97ec040`, read on 2026-12-06). On `next`, the default branch (commit
`6936743236`, read the same day), the generators and the command functions take a project context (`ctx`) instead of
`cwd`; the cited logic is unchanged, and it sits at lines 1218 to 1224 and 1274 to 1276.

The Claude Code documentation (https://code.claude.com/docs/en/memory, fetched on 2026-12-06) says: "A project CLAUDE.md
can be stored in either `./CLAUDE.md` or `./.claude/CLAUDE.md`." and "Relative paths resolve relative to the file
containing the import, not the working directory." An import in a project-level memory file counts as external, and
triggers an approval dialog, when its path resolves outside the working directory.

The GSD configuration reference describes link mode as writing "`@.planning/<source-path>` instead" of the content,
where "Claude Code expands the reference at runtime" (`docs/CONFIGURATION.md`, row `claude_md_assembly.mode`, line 200
at the v1.24.0 commit), and the feature page documents `claude_md_path` as defaulting to `./.claude/CLAUDE.md`
(`docs/features/configurable-claudemd-path.md`, REQ-CMDPATH-01). With that default the documented import does not
expand. The author's Claude Code run of 2026-12-06 (Minimal reproduction) confirms the resolution rule: with the
generated file `/context` lists no imported document, and with `../` paths it lists both.

## Workaround

None in code. By the author's decision of 2026-12-13 ([ADR-0028](../adr/0028-generated-claude-md-sections.md)) every
managed section of `.claude/CLAUDE.md` is kept exactly as a plain run of the pinned GSD writes it, in embed mode, and no
file adopts link mode until the imports resolve. No file carries a marker for this record.

The draft names `claude_md_path` set to `./CLAUDE.md` as a partial workaround. It fits a new root file, or a run
with `--force`, which appends the GSD sections below the existing text, because a hand-written root `CLAUDE.md` without
GSD markers is otherwise left untouched.

## Removal criteria

Not applicable while there is no workaround. The record moved to `reported` on 2026-12-06, when the issue was posted,
and moves to `fixed-upstream` when a GSD release contains the fix.

## How to verify removal

Rerun the Minimal reproduction with the `gsd-tools.cjs` of the fixed release. The import lines in `.claude/CLAUDE.md`
name the documents as seen from `.claude/`, for example `@../.planning/codebase/STACK.md`, and the file that such a
line names exists. With `claude_md_path` set to `./CLAUDE.md` the lines stay `@.planning/...`. In an interactive Claude Code session in
the fixture, `/context` also lists both imported documents under Memory files, a check only a person can run.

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

Search for a competing pull request on 2026-12-08, before the branch was cut, and again right before the pull request
texts were drafted, GET requests only: `gh pr list -R open-gsd/gsd-core --search 7037 --state all` and `gh search prs
--repo open-gsd/gsd-core` for `7037`, `linkPath`, `claude_md_assembly`, `"link mode"`, `"relative import"` and `6159`
found no pull request for this defect; the only hits were this author's #7103 (the fix for #7040), which changes the
`--auto` comparison in the same function, and older pull requests whose titles settle them as unrelated (#5284, #861 and
#5233). The issue had no assignee and no linked pull request. Of the open pull requests, #7103 and #7075 (this author's
fix for #7039) touch `src/profile-output.cts`, and several others change `docs/CONFIGURATION.md`; the second search read
their diffs and found that none of them changes a `claude_md` row. #7103 kept its head
`9b8d3817b0cc2005932a45700ba69f9b65304771` throughout.

Search of 2026-12-23, and again on 2026-12-25 right before the texts went to the author, GET requests only: `gh pr list`
and `gh search` over the issues and pull requests of `open-gsd/gsd-core`, in every state, for `7037`, `linkImportPath`,
`"link mode"`, `claude_md_assembly` and `classifyAutoSection`, and the open pull requests that change the same files. No
competing pull request and no other report of the defect; #7037 is open and has no assignee. #7353 (merged since) and
#7379 changed `src/profile-output.cts` and came in with the merge of `next`; the other open pull requests touch
`docs/CONFIGURATION.md` only, none of them a `claude_md` row.

## Contract

The contract of the fix in open-gsd/gsd-core#7127 at the published head `db8a0f4eed`, as prepared on 2026-12-23 and
widened on 2026-12-31 in answer to the reviews of those days. Core is the behaviour of `generate-claude-md` on `next` at
the merge base `9a68b8cefa`, including `classifyAutoSection` of #7103, which the fix reuses and does not change.

- Difference from core, link mode only: an import is written as the path from the real directory of the instruction
  file (the native real path of its directory) to the document. Claude Code resolves an import from that real
  directory, so it loads the import also when `.claude` is a symbolic link. The output counts as inside the project when
  its directory, as written with `..` resolved or by its real path, has an ancestor with the project's real path. So a
  project reached through a link is still recognized, and so is an output that a link leads into the project. Any other
  output keeps `@.planning/`.
- A space in an import path is escaped, because Claude Code ends an import at a space. A target on another Windows drive
  gets an absolute path.
- The rule holds for the instruction file of every runtime: the `copilot` and `trae` files get `../`, files at the
  project root keep `@.planning/`.
- `--auto` counts the project-root-relative import that earlier versions wrote as unedited, in LF and CRLF files, and
  regenerates it.
- Boundary, documented in `docs/CONFIGURATION.md` and REQ-CMDPATH-07 at `db8a0f4eed`: everything else behaves as `next`,
  byte for byte. That covers embed mode, every file at the project root (a root `CLAUDE.md` that is a symbolic link
  included), every output whose path and real directory are both outside the project, such as `/dev/stdout`, the
  fallback sections and the hand-edit classification.
- The fix adds no rejection.
- Changes of the contract, of which only the last widens it:
  - the triage's Agent Brief of 2026-12-06 (outside paths keep today's import, other runtimes follow the same rule,
    `--auto` accepts the earlier import);
  - the special-target branch dropped on 2026-12-08;
  - the symbolic-link handling settled by the control reviews and approved by the author on 2026-12-09;
  - the CRLF limit removed after #7103 merged (reply of 2026-12-17);
  - 2026-12-23, decided by the author after a Claude Code probe showed that a `.claude` linked to a directory inside
    the project loads the import from the link target's directory: the import is now written from the real directory
    of the instruction file, which supersedes the symbolic-link handling of 2026-12-09. It does not widen the contract,
    because it makes the promised import load in a layout that the tests already claimed;
  - 2026-12-31, approved by the author in answer to finding F1: an output also counts as inside the project when only
    its real directory lies there, so its imports load.
- Open question to the maintainers: none.

Rule decided by the author at Checkpoint A, 2026-12-23. At Checkpoint B, 2026-12-25, the author approved the publication
after the two layouts that stay as on `next` were explained: an output reached through a link from outside the project,
which the change of 2026-12-31 fixes, and a root `CLAUDE.md` that is a link. The author confirmed this section on
2026-12-25, after the publication and from a plain explanation of its content, without reading the full text, and its
widening on 2026-12-31 in the same way.

## Local CodeRabbit review

`open-gsd/gsd-core` has a `.coderabbit.yaml`, so ADR-0013 asks for a local review. Each run used the binary that
`MISE_ENV=upstream mise which coderabbit` resolved, inside the upstream clone, with `review --committed --base-commit
<sha> --fresh --plain`; the raw output is kept outside the repository with the other evidence of the preparation. The
mode was Free, determined from the line the CLI printed, which says that the repository "is not connected to a
CodeRabbit organization you can access, so this review will use the free CLI allowance"; the CLI named the author's fork
there, because it took the repository from the `origin` remote. `coderabbit --version` printed 0.9.7, the version
`mise.upstream.toml` pins, right before each run and 0.9.9 right after it, because the CLI replaced itself during the
run; the pin was reinstalled with `MISE_ENV=upstream mise install --force http:coderabbit` after each run and printed
0.9.7 again. `coderabbit update` was not run.

- Run 1, 2026-12-08: CLI 0.9.7, repository `open-gsd/gsd-core`, base `c50452d777376fcfc56d42d69ca63d40681310b0`, head
  `93ed80268d7e2a1e15bbbdcc8c01a5e36a3ce8c6`, mode Free from the printed line. One minor finding on `expectedLinkBody`:
  for a section with CRLF line endings that holds the earlier import, `--auto` still skips the section, because
  `detectManualEdit` compares the raw text, while REQ-CMDPATH-05 promised the regeneration without a restriction. Every
  independent reviewer had named the same behaviour. By the author's decision of 2026-12-08 it was answered in the
  documentation: REQ-CMDPATH-05 now names the same restriction as the changeset (a CRLF file only once #7040 is fixed),
  and `detectManualEdit` stays untouched, because #7103 rewrites it and with #7103 merged a CRLF file is regenerated; the
  fix commit was amended to `43f96ca1db78d2a1c3fd158893f9e82a2b3cf65e`.
- Run 2, 2026-12-08: CLI 0.9.7, same repository and base, head `43f96ca1db78d2a1c3fd158893f9e82a2b3cf65e`, mode Free
  from the printed line. "No new findings", with the finding of run 1 listed as previous; 8 files reviewed.

After run 2 the fix commit was amended once more, to `f99ccd56619fd18ac6ca2ec7e4b68d38a2bf523f`, on the final review:
the changeset and REQ-CMDPATH-05 word the CRLF restriction more plainly, and the zh-CN and pt-BR rows of
`docs/CONFIGURATION.md` describe the import path as the English row does. The code and tests are those of the reviewed
head, so CodeRabbit did not run again.

Runs 3 to 8 reviewed the answer to the review of 2026-12-23, with the same command, repository and Free mode, read from
the same printed line. The pin was 0.9.9 on 2026-12-23 and 1.0.0 on 2026-12-25; `coderabbit --version` printed the pin
right before each run.

- Run 3, 2026-12-23: CLI 0.9.9, base `dabb7b4dd8e83712d8f93206510de11bdc25a797`, head
  `2cce1659c8c63b49e1837942b798b90ff298f6c1`. One minor finding, inside the contract: a space in a directory name ends
  the import. Fixed in `d9c4c348e`.
- Run 4, 2026-12-23: CLI 0.9.9, same base, head `868bac2b95148635361920b0c484625f73478825`. One unverified finding,
  inside the contract: an absolute `--output` with `..` after a link gets the import of the wrong directory. Fixed in
  `781fb199f`.
- Run 5, 2026-12-23: CLI 0.9.9, same base, head `9a67a02f168b992149a8e8bef9880d0a464f46f6`. Two unverified findings.
  Inside the contract: the new test expects the POSIX directory on Windows; fixed in `7410b624c`. Outside: a
  `.claude/CLAUDE.md` that is itself a link would load its imports from the target's directory; refuted, because the
  generator replaces a linked file with a regular file.
- Run 6, 2026-12-25: CLI 1.0.0, base `2c12a2aa8e7b631f4368544e3575fad8d710ffe1`, head
  `def5b44f9df330bb35dcc00936070bdae343c2e8`. The refuted finding of run 5 again.
- Run 7, 2026-12-25: CLI 1.0.0, same base, head `a6569012d3984e34bf3f3f6bb21ef824b94795a6`. The refuted finding of run 5
  again.
- Run 8, 2026-12-25: CLI 1.0.0, same base, head `c32bbd7d2126160e3499d8bfc17ac1d33179d2fd`. Two unverified findings: the
  refuted finding of run 5 again, and the question whether a space in the import path is escaped, which it is, with a
  test, since `d9c4c348e`.

The author's decision on the refuted finding, 2026-12-25: it stays without a change and without an answer in the pull
request. It was named in the approval request as a finding that the generator's behaviour refutes, and the author
approved the publication. The author confirmed this section on the same day, after the publication and from a plain
explanation of its content.

There was no run on `e59723a7f0`, `02cf1b03a7` and `db8a0f4eed`, the merge of `next` and the answers to the reviews of
2026-12-30 and 2026-12-31. The agent recommended to leave it out for these commits, and the author agreed on 2026-12-31.

## Upstream issue draft

Target: `open-gsd/gsd-core`, Bug Report form (`.github/ISSUE_TEMPLATE/bug_report.yml`), posted through
`https://github.com/open-gsd/gsd-core/issues/new?template=bug_report.yml` by pasting each block field into the field of
the same label. The footer closes `Additional context`, and the form appends the Privacy Checklist after it.

Status on 2026-12-06: posted as [open-gsd/gsd-core#7037](https://github.com/open-gsd/gsd-core/issues/7037) with
`gh issue create`, after two independent reviews by fresh agents and the author's approval of the text. The issue was
created from the command line instead of through the form named above, so its body writes out the layout of the form:
every field as a `### <label>` section in the order of the form, the log in a `shell` fence and the configuration in a
`json` fence as the `render` attributes of the form produce them, `_No response_` in each empty field and the Privacy
Checklist last. The title line and the block below match the posted title and body field for field, read back with
`gh issue view 7037 -R open-gsd/gsd-core --json title,body` on 2026-12-06. Because a non-collaborator cannot add labels
with `gh issue create`, the form's `bug` label could not be set and is left to the maintainers. Read back with
`gh issue view 7037 -R open-gsd/gsd-core --json labels` on 2026-12-06, the issue carried the label `needs-triage` and no
other, added automatically by `github-actions[bot]` within seconds of creation, as the events of the issue show. By the
author's decision of 2026-12-06 the line before the footer offers a fix pull request with a regression test once a
maintainer confirms the bug.

Maintainer triage on 2026-12-06 ([comment](https://github.com/open-gsd/gsd-core/issues/7037#issuecomment-7458825999)),
which the comment marks as generated by AI during triage: read back on 2026-12-06 from the labels and the events of the
issue, the maintainer removed `needs-triage` and set `bug` and `confirmed-bug`. The triage reproduced the bug on `next`
at `f7e5620ce6`: link mode with the default `.claude/CLAUDE.md` writes `@.planning/PROJECT.md` and
`@.planning/codebase/STACK.md`, and `.claude/.planning/codebase/STACK.md` does not exist while
`.planning/codebase/STACK.md` does. The triage did not run Claude Code and takes the import rule from the Claude Code
memory documentation that the issue quotes. Root cause as the comment gives it: `buildSectionContent` writes
`@${gen.linkPath}` with the root-relative `linkPath` that each generator returns (`src/profile-output.cts:1218-1224`),
whatever directory the output file is in, and the `--auto` expected body repeats the string
(`src/profile-output.cts:1274-1276`). Link mode was added in `2b494407e5` (#2484), and the default output moved to
`.claude/CLAUDE.md` afterwards (#1098). The comment rates the blast radius low in code, but notes that #6159 (approved)
makes link mode the default for stack, conventions and architecture. Desired behaviour in the Agent Brief: the import is
the path from the instruction file's directory to the document, so it resolves in the default `.claude/CLAUDE.md` and in
a root `CLAUDE.md`; an output path outside the project and special targets keep today's output. Acceptance: the default
gives `@../.planning/codebase/STACK.md`, `claude_md_path` `./CLAUDE.md` gives `@.planning/codebase/STACK.md`, `--auto`
after a generate skips nothing, a file that holds the old root-relative import is not skipped as edited, and embed
output is byte-identical. The comment puts the default mode flip (#6159), the embed content (#7038), the `--auto`
comparison mismatch (#7040) and `@` handling in agent files (#6921) out of scope.

No answer in the issue is due under the ADR-0013 amendment of 2026-11-28, because the comment contains no question,
request or decision awaiting the author; the fix pull request is the next upstream text. Author decision of 2026-12-06:
prepare a fix pull request for each of the four issues, in the order #7039, #7040, #7037 and #7038 (UP-0024, UP-0025,
UP-0022 and UP-0023), each through the pull request steps of ADR-0013 and with the author's approval before publication.
The record stays `reported`, because the lifecycle of ADR-0013 has no state for a confirmed bug.

Pull request preparation on 2026-12-08, nothing published yet: the branch `fix/7037-link-imports-from-output-dir` of the
clone, one commit `f99ccd56619fd18ac6ca2ec7e4b68d38a2bf523f` on the `next` commit
`c50452d777376fcfc56d42d69ca63d40681310b0`, the head of `upstream/next` at the sync after the review rounds; the branch
was first cut from `ba03edb8f9a84ff7db096621cbf0e66bb8105612` and rebased without a conflict. This preparation follows
the order of 2026-12-06; the preparation for #7038 (UP-0023) ran earlier at the author's request and is paused. Design:
the closure `linkImportPath` in `cmdGenerateClaudeMd` writes each import as the path from the output file's directory,
as that directory is spelled, to the document; the project root is found among the directory's ancestors by native real
path, so a symlinked or differently cased spelling of the root still counts as inside the project, and an output path
with no such ancestor keeps the project-root-relative import. `buildSectionContent` and the link arm of the `--auto`
expected body both take the import from it, and the closure `expectedLinkBody` accepts the project-root-relative import
earlier versions wrote once, so `--auto` regenerates such a section instead of skipping it as edited. The three edge
cases of the draft were settled by the triage's Agent Brief: an output path outside the project keeps today's import,
and `/dev/stdout` is outside it; non-Claude instruction files follow the same rule, so the copilot
`.github/copilot-instructions.md` gets `@../.planning/...` and the root files `AGENTS.md` and `GEMINI.md` keep
`@.planning/...`; the `--auto` expected body uses the same import and accepts the earlier one. A special-target branch
(a FIFO or device inside the project) was dropped: no CLI route writes to such a target on `next` or on the branch
(writing to a FIFO hangs and `/dev/stdout` into a pipe fails, on macOS and Linux alike), so it could not be tested.
Changed outcomes against `next`, link mode only: an instruction file in a subdirectory of the project gets imports that
resolve from it, and a section that already holds the directory-relative import is no longer skipped by `--auto`. Limit:
a CRLF file holding the earlier import is still skipped by `--auto`, as every section of a CRLF file is on `next`, until
#7103 lands. `docs/CONFIGURATION.md`, REQ-CMDPATH-05 of the configurable CLAUDE.md path feature, the regenerated
`docs/FEATURES.md`, the zh-CN and pt-BR translations of the `docs/CONFIGURATION.md` row and a changeset (`pr: 0` until
the pull request exists) describe the import path. The evidence runs below used
`43f96ca1db78d2a1c3fd158893f9e82a2b3cf65e`, which has the same code and tests as the final commit.

Relation to #7103: both change the `--auto` path of `cmdGenerateClaudeMd`, this change only the expected body. `git
merge-tree` with the #7103 branch conflicts only in `docs/CONFIGURATION.md`, whose adjacent `claude_md_path` and
`claude_md_assembly.mode` rows each pull request edits; keeping both rows resolves it. The merged tree built, passed the
three CLAUDE.md test files (115 tests), regenerated a CRLF file holding the earlier import, and regenerated a link
section whose source appeared after a fallback was written. Follow-ups for whichever lands second: a CRLF test of the
earlier import under `--auto`, and the earlier import named as a third accepted form in the `claude_md_path` row.
Nothing conflicts with #7075.

Tests: a `#7037:` block of 16 tests in `tests/claude-md-path.test.cjs`, with 10 fix tests (the default path with
`--auto` right after, a file written in link mode by `next` and copied from such a run, nested and absolute
`claude_md_path`, `--output` through a symlinked spelling of the root, a `.claude` directory linked inside and outside
the project, per-block link with `research/STACK.md`, the copilot file and a fast-check property over output locations,
seed 42 through the repository's `fast-check-setup.cjs`, 50 runs) and 6 tests that pin unchanged behaviour. On a build
of `next` the 10 fix tests fail and the 6 others pass; the property's shrunk counterexample is a file one directory
deep. With the fix the file passes in full (26 tests), and the three CLAUDE.md test files pass (85 tests). Mutation
checks: accepting no earlier import fails the test of the file written by `next`, and treating every output as inside
the project fails the outside-path test. The CLI of `next` and of the branch gave identical bytes on macOS and in a
Linux container for embed mode (default, nested, per-block), link mode with a root `CLAUDE.md`, an absolute output
outside the project and the codex `AGENTS.md`; link mode at the default path differed only in its `@` lines. The file
creates directory junctions, so it joins the platform conformance tier; its fixture paths use `fs.realpathSync.native`,
and `WINDOWS_TIER_SIZE_BASELINE` grew by one with the reason, which the sync exposed when the tier test failed. `npm run
lint` and `npm run lint:ci` exit 0. Full `npm test` in a `node:24` Linux container (Debian 12, Node.js 24.23.0), with
`GSD_EMITTED_BASE` and `AUDIT_BASELINE_REF` pinned to the base commit: exit 0, and summed over its 35 chunks 67,234
tests, 66,910 pass, 0 fail, 323 skipped, 1 todo. On macOS, `npm run test:unit` has the same 11 failures on `next`
(66,281 tests) and with the fix (66,297 tests); three more failed only in the first run with the fix and passed when
rerun, two of them because the ignored `hooks/dist` was not rebuilt after the rebase.

ADR-0013 steps so far. Step 1: the branch is based on upstream `next` and was synced before the evidence runs. Step 2:
the competing pull request search, see Prior reports. Step 5, on 2026-12-08 and 2026-12-09: review round 1 found no
major finding; its minor findings led to dropping the untestable special-target branch, fewer property runs and a docs
clause, and the CRLF finding was kept as a limit tied to #7103. Control review 1 found no defect of major weight (its
major item was the changeset `pr: 0`, backfilled after the pull request exists); its symlink finding, also raised in
round 1, led to a real path comparison with a test. Control review 2 found a major regression introduced by that change:
the real path of a root `CLAUDE.md` that is a symlink pointed into `.claude/`, so the imports escaped the project; it
was fixed by resolving the output directory instead of the file, with a test that fails on the earlier candidate.
Control review 3 found no major finding; its finding that a symlinked `.claude` directory got imports relative to the
link target led to the spelled-directory computation, with a test. Control review 4, run on the author's decision, found
no major finding; the native real path, a guard and a test for a `.claude` link to outside the project were applied. The
local CodeRabbit review is recorded above. Step 6, on 2026-12-09: the final review of the code after the sync and of the
pull request text found no blocker or major finding and re-measured the failing-first split, the merge with #7103, the
CRLF limit and the totals of the body. Its findings were applied: the body names the instruction file of the `trae`
runtime, `.trae/rules/rules.md` as a further subdirectory file, says that the CRLF caveat can go if #7103 lands first,
cites #1118 for the commit that moved the default, gives the reason for `fs.realpathSync.native` in five existing tests,
labels a parity row correctly and shortens the macOS paragraph; the changeset and REQ-CMDPATH-05 word the CRLF
restriction more plainly; the zh-CN and pt-BR rows, which matched the English row of `next` word for word, were updated.
Its note that the test of a `.claude` link to outside the project resolves `..` on the path text, as Claude Code is
assumed to, needs no change, because `next` fails that case either way and the body says Claude Code was not run. The
body passes the upstream template and self-test checks for the new head. Step 7: the author approved the final diff and
text on 2026-12-09.

Pull request on 2026-12-09: [open-gsd/gsd-core#7127](https://github.com/open-gsd/gsd-core/pull/7127), opened with `gh pr
create` against `next` from the branch `fix/7037-link-imports-from-output-dir` of the author's fork, after the author's
approval. Its title is `fix(#7037): write link-mode imports relative to the instruction file`. The body uses the fix
template `.github/PULL_REQUEST_TEMPLATE/fix.md`, holds `Closes #7037` and ends with the AI-assistance footer. Right
before the push, upstream `next` had moved by one commit to `faed5d916c4b076035483eda3408cf07bf48f7a1` (#7124, the
code-review reviewer lanes), which touches none of the files of the fix, and `git merge-tree` showed no conflict, so the
branch was not rebased again. The pull request has two commits: `f99ccd56619fd18ac6ca2ec7e4b68d38a2bf523f`, the fix, and
`fb9e3b073d76da44feaa1f29c764030d1dcb84dd`, which backfills the pull request number of the changeset (`pr: 0` became
`pr: 7127`) as a new commit, without a force-push; the body's self-test report was then edited to name that head and
read back equal to the draft, apart from a final newline. The four reviewers of the repository were requested
automatically when the pull request opened.

Maintainer review on 2026-12-10T18:14:26Z: trek-e requested changes at `fb9e3b073d76da44feaa1f29c764030d1dcb84dd`
([review](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6285608359)), with Blocker 1 and no other
finding. Blocker 1: the branch conflicted with `next` at `bc63f54766` in `tests/platform-conformance-tier.test.cjs`,
which `ad165b7271` (#7128) and `96844df6e5` (#7050) had changed on `next`. The review says that the substance is
reviewed once the branch merges cleanly, and suggests merging `next`, taking its tier baseline lines plus the pull
request's own `+N (#7037)` clause, and regenerating both tier lists. The maintainer set the label `needs-review:
merge-conflict` a second later, at 18:14:27Z. Then #7163, merged into `next` on 2026-12-11 at 15:53:56Z as `896f109b4a`,
replaced the shared tier size scalars with per-file admission ledgers (`tests/windows-tier-admission.tsv`,
`tests/macos-tier-admission.tsv` and `tests/helpers/tier-admission-ledger.cjs`). So `WINDOWS_TIER_SIZE_BASELINE`, which
the preparation above raised by one, no longer exists on `next`. #7163 came after the review and shaped how the conflict
was resolved, not why the label was set.

Merge of `next` on 2026-12-13: `next` at `a2e507b7d6` (the merge of #7189 of 2026-12-12 at 15:13:45Z) was merged into
the branch as `9c665fff9f`, with the parents `fb9e3b073d` and `a2e507b7d6`, committed at 2026-12-12T16:32:25Z and pushed
on 2026-12-13, with its first check suite created at 01:27:59Z. The author approved the push and each body edit of
2026-12-13; that is the author's statement and was not read from upstream. The timeline holds no force-push event, and
the two earlier commits stay. The conflict was resolved by taking `next`'s `tests/platform-conformance-tier.test.cjs`,
which the compare does not list as changed, and by adding one line to `tests/windows-tier-admission.tsv` for
`tests/claude-md-path.test.cjs`, with the #7037 reason that the file links junctions and proves path behavior only on a
Windows lane, and the same file name to the generated list `scripts/lib/platform-conformance-tier.generated.cjs`. The
compare `a2e507b7d6...9c665fff9f` reads ahead by 3, behind by 0, ten files. The body was updated with the author's
approval, with the results and the self-test report for the new head.

Windows conformance on 2026-12-13: the first Windows conformance run that read the file as part of the tier, on
`9c665fff9f`, failed nine path comparisons in [the job of shard 4 of
6](https://github.com/open-gsd/gsd-core/actions/runs/49051221604/job/150880593486), at the step "Run
platform-conformance-tier tests", and `Required tests` failed with it. The log shows five failures in existing tests
(two in `cmdGenerateClaudeProfile reads claude_md_path from config` and three in `cmdGenerateClaudeMd reads
claude_md_path from config`) and four in the `#7037:` block. In each, the child process reported a path under
`C:\Users\RUNNER~1` while the test expected the same path under `C:\Users\runneradmin`, because the tests had switched
the expected paths to `fs.realpathSync.native`, which expands Windows 8.3 short names, while the child reports its
working directory as spelled. Commit `23837dfebc` (committed at 2026-12-13T01:55:14Z, first check suite at 02:32:29Z,
pushed with the author's approval) changes only `tests/claude-md-path.test.cjs`, by 15 lines, and returns it to
`fs.realpathSync`, the convention that `tests/helpers.cjs` documents, so the five existing tests are back to their form
on `next`. The body was updated again with the author's approval: it names the new head, gives 67,828 tests, 67,504
pass, 0 fail, 323 skipped and 1 todo for the full suite in a Linux container, and says that two earlier runs before the
last commit each failed `tests/claude-local-uninstall-settings-local.test.cjs` because
`hooks/dist/gsd-cursor-post-tool.js` was missing, while later runs on both trees passed (the author's statement). On
`23837dfebc` the latest run of every check passed or was skipped except `Reviewed or maintainer`, including all six
Windows conformance shards. This supersedes the statements above that the fixture paths use `fs.realpathSync.native` and
that the body gives a reason for it in five existing tests.

Lesson of 2026-12-13: the body of 2026-12-09 gave a reason for `fs.realpathSync.native` on Windows that no Windows run
had checked, and the macOS and Linux runs could not disprove it. A test that joins the Windows conformance tier is
proven only by the Windows lane of the upstream CI, so a statement about Windows path behavior in a pull request body
waits for the result of that lane or says that it is unverified.

State on 2026-12-13: the GitHub account of the author posted a
[comment](https://github.com/open-gsd/gsd-core/pull/7127#issuecomment-7664790714) at 02:59:50Z, addressed to trek-e. It
says that the conflict with `next` is resolved, that `tests/claude-md-path.test.cjs` now joins the Windows tier as its
own line in the ledger, that CI is green on the new head including the Windows conformance lane, and asks to remove the
label `needs-review: merge-conflict`. It ends with the AI-assistance footer. Read on 2026-12-13, the pull request is
open and not a draft, its head is `23837dfebc`, its only label is `needs-review: merge-conflict`, its merge state is
`blocked`, three reviewers of the repository are requested, and the changes-requested review of 2026-12-10 is the only
review. The maintainer has not answered yet. Next step: wait for the maintainer to remove the label and to review the
substance, and answer any maintainer response under ADR-0013 with the author's approval before anything is posted. The
record stays `reported`, because the lifecycle of ADR-0013 moves it to `fixed-upstream` only when a released GSD version
contains the fix.

Title: bug(generate-claude-md): link mode writes root-relative `@` imports that do not resolve from the default `.claude/CLAUDE.md`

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

`gsd-tools generate-claude-md` in link mode (`claude_md_assembly.mode` set to `link`, or `claude_md_assembly.blocks.<section>` set to `link` for single sections) writes each managed section as an `@` import with the path of the planning document relative to the project root, for example `@.planning/codebase/STACK.md`. The path is the same whatever directory the output file is in. With the default output file `.claude/CLAUDE.md`, Claude Code resolves the import against `.claude/`, where `.planning/codebase/STACK.md` does not exist, so the document is never loaded.

### What did you expect?

Imports that Claude Code resolves to the generated documents from the directory of the file that holds them, for example `@../.planning/codebase/STACK.md` in `.claude/CLAUDE.md` and the unchanged `@.planning/codebase/STACK.md` in a root `CLAUDE.md`.

The Claude Code memory documentation (https://code.claude.com/docs/en/memory) says: "A project CLAUDE.md can be stored in either `./CLAUDE.md` or `./.claude/CLAUDE.md`." and "Relative paths resolve relative to the file containing the import, not the working directory."

The GSD configuration reference describes link mode as writing "`@.planning/<source-path>` instead" of the content, where "Claude Code expands the reference at runtime" (`docs/CONFIGURATION.md`, row `claude_md_assembly.mode`), and the feature page documents `claude_md_path` as defaulting to `./.claude/CLAUDE.md` (`docs/features/configurable-claudemd-path.md`, REQ-CMDPATH-01). With that default the documented import does not expand.

### Steps to reproduce

1. In an empty directory, create `.planning/PROJECT.md` with the heading `# Demo Project` and a `## What This Is` section of one sentence.
2. Create `.planning/codebase/STACK.md` with the heading `# Technology Stack`, a `## Languages` heading and the bullet `- Kotlin 2.4`.
3. Create `.planning/config.json` with `{"claude_md_assembly": {"mode": "link"}}`.
4. Run `npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md`.
5. Run `grep -n '^@' .claude/CLAUDE.md`.
6. Run `ls .claude/.planning/codebase/STACK.md .planning/codebase/STACK.md`.

### Error output / logs

$ npx -y -p @opengsd/gsd-core@1.24.0 gsd-tools generate-claude-md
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
$ ls .claude/.planning/codebase/STACK.md .planning/codebase/STACK.md
ls: .claude/.planning/codebase/STACK.md: No such file or directory
.planning/codebase/STACK.md

### GSD Configuration

{"claude_md_assembly": {"mode": "link"}}

### Workaround (if any)

Embed mode, the default, which writes the content instead of an import. Setting `claude_md_path` to `./CLAUDE.md` at the project root also works as far as the paths go: the root file gets the same `@.planning/...` lines, and the files they name exist next to it. A hand-written root `CLAUDE.md` without GSD markers is left untouched unless `--force` is passed (`profile-output.cjs`, line 1108), so the root-file route fits a new root file, or a run with `--force`, which appends the GSD sections below the existing text (`updateSection`, line 273).

### Additional context

Claude Code 2.1.337 on macOS 27.2.1 (Darwin 27.2.0), Node.js v24.20.0, zsh. I first saw this with GSD 1.23.0 installed locally with `npx @opengsd/gsd-core --claude --local`. Output above is from `node gsd-core/bin/gsd-tools.cjs` of the published 1.24.0 package (the `gsd-tools` bin target) in a fresh directory.

I also ran Claude Code 2.1.337 in an interactive session in a fixture like the one in the steps (a trusted folder in a git repository). With the generated file, `/context` lists `~/.claude/CLAUDE.md` and `.claude/CLAUDE.md` under Memory files and no imported file. Asked what the Technology Stack section of its project instructions says, Claude answered that the section is the single line `@.planning/codebase/STACK.md`, that the import was not expanded, and read the file with a tool. With the two lines rewritten to `@../.planning/PROJECT.md` and `@../.planning/codebase/STACK.md`, `/context` also lists `.planning/PROJECT.md` and `.planning/codebase/STACK.md`. This confirms the resolution rule quoted above and the fix proposed below.

**Analysis**

In `gsd-core/bin/lib/profile-output.cjs` of 1.24.0, every section generator returns a root-relative `linkPath`: `.planning/PROJECT.md` (line 335), `.planning/codebase/STACK.md` or `.planning/research/STACK.md` (lines 343 and 347), `.planning/codebase/CONVENTIONS.md` (line 393) and `.planning/codebase/ARCHITECTURE.md` (line 414). `buildSectionContent` (lines 1085 to 1091) writes `@${gen.linkPath}` unchanged, whatever directory `outputPath` is in (line 1075, default `.claude/CLAUDE.md` at line 1045), and the `--auto` branch builds the same string as the expected body (lines 1139 to 1141).

The same lines in the TypeScript source at the v1.24.0 commit: [link paths](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L418) (`src/profile-output.cts` lines 418, 427 to 431, 466 and 483), [default output path](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1161), [`buildSectionContent`](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1203-L1209) and the [`--auto` expected body](https://github.com/open-gsd/gsd-core/blob/9302bb79b05978f2f061cbaf0cfe4e9929dac960/src/profile-output.cts#L1259-L1261).

I read the same file on `main` (commit a2d97ec04071a9d309e0304f11ba23a0c27b2631) and on `next` (commit 6936743236ceb92132d7328fc66b705097caec11) on 2026-12-06. `main` is identical to the v1.24.0 source. On `next` the generators and the command functions take a project context (`ctx`) instead of `cwd`; the cited logic is unchanged, and it sits at lines 1218 to 1224 and 1274 to 1276.

**Proposed fix**

Would it be right to write the import as the path from the directory of the output file to the document, for example `path.relative(path.dirname(outputPath), path.join(cwd, gen.linkPath))` with forward slashes, and to use the same value in `buildSectionContent` and in the `--auto` expected body? For `.claude/CLAUDE.md` that gives `@../.planning/codebase/STACK.md`, and for a root `CLAUDE.md` it keeps `@.planning/codebase/STACK.md`. A test for the default `.claude/CLAUDE.md` would pin it.

Three edge cases need a decision. An absolute `claude_md_path` or `--output` outside the project, or a special target such as `/dev/stdout`, gives an odd relative path. Non-Claude instruction files such as `.github/copilot-instructions.md` would get a `../` path too, though those runtimes may not expand `@` imports at all. And the expected body of `--auto` (lines 1139 to 1141) would change too, so existing files with the old import would then look edited to `--auto`, and the comparison may need to accept the old form once.

**Related**

- #6159 (open, approved): makes link mode the default for `stack`, `conventions` and `architecture`. With the default output file `.claude/CLAUDE.md`, that default would write the imports described here, and it does not mention how Claude Code resolves them.
- #1098 (closed): moved the default output file from the repository root to `.claude/CLAUDE.md`, the move after which a root-relative import no longer resolves for the default path.
- #6921 (open): `@` lines in agent bodies are not expanded by Claude Code. That concerns agent files, not the generated instruction file.

Happy to send a fix PR with a regression test once this is confirmed.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Reviews of open-gsd/gsd-core#7127 (2026-12-16 and 2026-12-17)

After the entry of 2026-12-13, trek-e requested changes twice more, and the author's account replied to both reviews:

- [review 6362958218](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6362958218), CHANGES_REQUESTED at
  00:49:39Z on 2026-12-16 on `23837dfeb`. Major 1: a line of the body would also close #7040 on merge. Minor 1:
  `expectedLinkBody` had its own normalizer next to `detectManualEdit`. Minor 2: a test fixture was pinned to generator
  text that the fix does not own. At 00:49:40Z the maintainer removed the label `needs-review: merge-conflict`.
- The reply at 02:55:26Z,
  [comment 7757501763](https://github.com/open-gsd/gsd-core/pull/7127#issuecomment-7757501763): all three are fixed in
  `76c5d1033`.
- #7103 merged at 15:52:37Z ([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)).
  [review 6375421141](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6375421141), CHANGES_REQUESTED at
  16:20:53Z on `bb9b3152d`, confirms the three fixes and finds Blocker 1: a conflict with `next` at `ab3c89e34` in
  `docs/CONFIGURATION.md`. At 16:20:55Z the maintainer set the labels `review: changes requested` and
  `needs-review: merge-conflict`.
- The reply at 02:39:06Z on 2026-12-17,
  [comment 7793058493](https://github.com/open-gsd/gsd-core/pull/7127#issuecomment-7793058493): `next` is merged and the
  conflict resolved. #7103 had replaced `detectManualEdit` with `classifyAutoSection`, so `expectedLinkBody` no longer
  compiled and is removed; the earlier import is now one more unedited reference of `classifyAutoSection`. A CRLF file
  that holds the earlier import is regenerated too, so the changeset drops its CRLF caveat and a test row covers the
  case. The reply reports that the rows of both fixes pass together, the full suite passes on Linux and
  `git merge-tree` against `next` is clean.

Each of the two posted replies ends with the footer
`_Prepared with an AI coding agent; I reviewed and approved the text before posting._` (read on 2026-12-23), and this
repository holds no draft, review or approval of either.

State at 2026-12-23T02:26Z: open, not a draft, head `ecadeeb6a`, mergeable, merge state `blocked`, labels
`review: changes requested` and `needs-review: merge-conflict`, requested reviewers `jeremymcs`, `davesienkowski` and
`Solvely-Colin`. The head is a test-only commit of 03:10:58Z on 2026-12-17, made after the second reply: it builds the
CRLF fixture with `splitLines`. The self-test report in the body names this head, while the text of the body still
describes the state before #7103 merged: that `--auto` skips a CRLF file, that the code and tests of the two pull
requests merge without a conflict (the reply of 2026-12-17 found a conflict that git did not show), that the rows of
`docs/CONFIGURATION.md` conflict, and which of the two pull requests should land first.

The review was not re-requested after the reply of 2026-12-17: the timeline holds no `review_requested` event after
2026-12-09, although `upstream-contribution` lists the re-request in the publication plan of a response to a
CHANGES_REQUESTED review. No maintainer has acted since 2026-12-16 at 16:20:55Z. A review request from the pull
request's author through the API returned 404 on #7103 on 2026-12-13, so the re-request goes through the browser as it
did there. Next step: rewrite the part of the body on #7103 and its CRLF limit, with the review of a text that leaves
the repository (`upstream-contribution`, `independent-reviews`), and re-request trek-e's review, both with the author's
approval (`change-outside-services`), then wait for the review. The record stays `reported`.

### Review of open-gsd/gsd-core#7127 (2026-12-23)

trek-e reviewed again without a re-request from this side:
[review 6474752633](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6474752633), CHANGES_REQUESTED at
07:02:41Z on 2026-12-23 on `ecadeeb6a`. Every finding, nits included, must be resolved before approval. The conflict of
2026-12-16 is resolved, and the state line below gives the live mergeable value. At 07:02:54Z the maintainer removed the
stale label `needs-review: merge-conflict`, as the comment of 2026-12-13 asked, and added `area: core`. The review finds
the fix at the root cause, checks the acceptance criteria with the CLI of `next` and of this head, and finds no code
defect.

All six findings are text:

- Minor 1: the parenthesis in `docs/features/configurable-claudemd-path.md:14` and `docs/FEATURES.md:2995` describes a
  CRLF limit that no longer exists.
- Minor 2: the `claude_md_path` row of `docs/CONFIGURATION.md:203` names two accepted texts, and the pull request adds a
  third, the earlier project-root-relative import.
- Minor 3: in `docs/pt-BR/CONFIGURATION.md` and `docs/zh-CN/CONFIGURATION.md`, line 156 still gives `./CLAUDE.md` as the
  default while the line this pull request adds below it gives `.claude/CLAUDE.md`.
- Minor 4: the body still describes the CRLF limit, treats #7103 as unmerged and counts 16 tests where the block has 17.
- Nit 1: the comment above `classifyAutoSection` lists two references, and the caller now passes three.
- Nit 2: the changeset body does not use the `**change** — explanation` form of `CONTRIBUTING.md`.

Outside the findings, the code comment says that an import resolves from the directory "as that directory is spelled".
The review notes that neither it nor the pull request ran Claude Code on a `.claude` that is a symbolic link, that this
is not a finding, and that a line in the body would settle it if it was checked.

This supersedes the next step of the entry of 2026-12-16 and 2026-12-17: the review came without the re-request, and the
stale part of the body is now Minor 4.

State at 2026-12-23T09:23Z: open, not a draft, head `ecadeeb6a`, mergeable, merge state `blocked`, labels `area: core`
and `review: changes requested`, requested reviewers `jeremymcs`, `davesienkowski` and `Solvely-Colin`.

Next step: fix the six findings on the branch `fix/7037-link-imports-from-output-dir`, rewrite the body and answer the
symbolic link question. The patch and the texts that leave the repository are reviewed (`upstream-contribution`,
`independent-reviews`), and the author approves them before the push and the reply. The publication plan ends with the
re-request of trek-e's review after the push, the body edit and the reply, as `upstream-contribution` lists it. The
record stays `reported`.

Review answer preparation on 2026-12-23 and 2026-12-25: the symbolic link question was checked first. With `.claude`
linked to a directory inside the project, Claude Code 2.1.357 loaded a decoy beside the link target at `ecadeeb6a`, so
it resolves an import from the real directory of the file and the published head was wrong there. The author decided on
2026-12-23 to write the import from that real directory, `5475ab249`. After it Claude Code loads the project's document
through a link inside and a link outside the project, on 2.1.357 and 2.1.358. One answer of the last check said that the
plain case did not load; nine repeats on the same fixture all loaded and the control with the old import never did, so
it was the answer of the small model, and the repeated check passed. Not checked with Claude Code: Windows junctions,
Linux and an interactive session.

The findings: Minor 1 in `16c9503c4`, Minor 2 in `5d0725e58` and `a6569012d`, Minor 3 in `fff5654f2`, with the same old
default of two translated feature pages in `a6569012d`, Minor 4 in the new body, Nit 1 in `a6569012d` and Nit 2 in
`c5573c8af`. The reviews added the escaped space (`d9c4c348e`), the import base of an output with `..` after a link
(`781fb199f`, `7410b624c`, `a6569012d`) and more exact documentation (`868bac2b9`, `9a67a02f1`).

`next` was merged on 2026-12-25 in `def5b44f9`, because it conflicted, with the merge base `2c12a2aa8`. #7379 had
brought a test that expected the earlier import in `.claude/CLAUDE.md`; it failed in the full suite and was corrected in
`a6569012d`. The later commits of `next` merge without a conflict, so it was not merged again.

State of the branch at the head `c32bbd7d2`: 19 tests of #7037, of which 13 fail on the merge base and 6 pin unchanged
behaviour; the five test files of the instruction file with 214 tests and `lint:ci` pass; the full `npm test` in a
`node:24` Linux container, as five shards with the base pinned, passes at that head: 76,055 tests pass, none fail, 409
are skipped and 1 is marked todo. The patch and the texts were reviewed by fresh Opus agents, by Codex, by CodeRabbit
(runs 3 to 8) and, for the texts, by reader passes of Opus and Codex. The last fresh review found no code defect. Codex
rated one case HIGH: an absolute `--output` whose `..` leaves the project as written while a link leads the file back
inside it keeps `@.planning/`. By the contract such an output is outside the project and behaves as `next`.

On 2026-12-25 a reminder of trek-e's review bot said that the pull request closes as stale after five days without
activity.

Published on 2026-12-25 with the author's approval: the fast-forward push of `ecadeeb6a..c32bbd7d2`, the new body, and
the reply at 10:38:11Z ([comment 8063701970](https://github.com/open-gsd/gsd-core/pull/7127#issuecomment-8063701970)).
The API refused the review request again with 404, so the author re-requested trek-e's review in the browser at
10:52:38Z. State after it: open, mergeable, labels `area: core` and `review: changes requested`. Upstream CI passes at
that head, the Windows and macOS shards included; only the check `Reviewed or maintainer` fails, as it did on the
earlier heads. Next step: wait for the review. The record stays `reported`.

Corrected on 2026-12-25 with the author's approval, after the verification of quick task 261223-nja had found two
sentences too broad; no commit was added. The body now says that a file in a subdirectory gets the path from its own
directory, because `--output .planning/codebase/CLAUDE.md` gets `@STACK.md` and not one `../` per level. The reply,
edited at 11:30:43Z, now limits the `..` after a link to a path that as written stays inside the project; any other such
path behaves as on `next`. The review request stayed in place. The two sentences went to the author without a
fresh-agent review, a Codex review or a new search for prior reports. The verifier checked them after the publication,
and they hold.

### Reviews of open-gsd/gsd-core#7127 (2026-12-30 and 2026-12-31)

[trek-e's review](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6563574073) of 16:57:26Z on
2026-12-30, on `c32bbd7d2`, finds the six findings of 2026-12-23 fixed and no code defect. Two findings are left, both
on text:

- Minor 1: a line of `docs/features/configurable-claudemd-path.md` and one of the changeset fail the language lint that
  `next` gained after the last push, with #7850 and #7911.
- Nit 1: the rows of `claude_md_assembly.mode` in `docs/pt-BR/CONFIGURATION.md` and `docs/zh-CN/CONFIGURATION.md` leave
  out the case of the Windows drive.

On 2026-12-31 `e59723a7f0` merged `next` at `9a68b8cefa`, and `02cf1b03a7` fixed both findings. The code of the fix is
the same as before. The merge changed two things around it:

- The requirement is now REQ-CMDPATH-07, because `next` had taken the number 06.
- Since [#7875](https://github.com/open-gsd/gsd-core/issues/7875) `gsd_run` refuses a path with `..` and most places
  outside the project. So the two tests whose output path has `..` go through `gsd_exec`, and the tests have a home
  folder of their own. The body now says what this means for a `.claude` that links outside the project: `gsd_exec`
  writes the file, and `gsd_run` refuses it, except in a temporary folder.

The full suite on `02cf1b03a7`, in the same container as two shards with the base `9a68b8cefa`: 88,664 tests, 88,301
passed, none failed, 362 were skipped and 1 is marked todo.

A fresh Opus agent and Codex reviewed the merge, the commit, the body and the reply. Codex found that the body and the
reply were wrong on when `gsd_exec` is needed, and that the self-test report still quoted the old run. Both were
corrected after the reviews, when the results of the full suite were filled in too, and no reviewer read the texts
again. Declined was the finding of Codex that a test repeats the launcher call of `tests/helpers.cjs`, because that
helper serves nearly all tests.

The author approved the push, the new body and the
[reply](https://github.com/open-gsd/gsd-core/pull/7127#issuecomment-8241278331) of 02:00:28Z. trek-e's review was
requested again at 02:11:16Z.

[The next review](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6569885007) came at 03:44:56Z, on
`02cf1b03a7`. Both findings are fixed, and the CI passes except for the check `Reviewed or maintainer`. One Minor is
new, F1: the code looked only at the path as written, so a file that a link leads into the project kept `@.planning/`,
which loads nothing there. The example of the review has a `..` after a link, and a probe showed that a link from
outside the project is enough. The review asked for a fix or a documented limit. The agent recommended the fix, and
the author agreed.

`db8a0f4eed` counts an output as inside the project when its path as written or its real directory lies there. That
covers the example, the link from outside, and a missing directory that `..` cancels before a link.

Checks of `db8a0f4eed`:

- Of the 21 tests of #7037, 15 fail on the merge base `9a68b8cefa` and 6 pin unchanged behaviour. The two new ones fail
  on `02cf1b03a7`.
- The five test files of the instruction file with 221 tests, `npm run lint:ci`, the language lint and the lints of the
  changeset and the documentation pass.
- The full suite, in the same container and shards: 88,666 tests, 88,303 passed, none failed, 362 were skipped and 1 is
  marked todo.

A fresh Opus agent reviewed the change, its five LOW findings are applied, and it had none left on the last version.
Codex read an earlier version, and the author approved the publication without a second pass of it. Its findings:

- **Fixed:** the case of the missing directory, a sentence of the changeset that was wrong for a `.claude` that links
  outside, a code comment that holds on POSIX only, and the missing reference to `CONTRIBUTING.md` in the body.
- **Declined:** to publish no reply, because the rule it cites is about inline threads and the review has none; to split
  the row of `docs/CONFIGURATION.md`, because it is built like its neighbours and the language lint exempts the file;
  and to state the rule in one place instead of in each row, because that repetition was there before.
- **Declined too:** to compare the real directory by `path.relative` instead of a second walk up its ancestors, because
  one function decides for both paths this way.

The push, a fast-forward on `02cf1b03a7`, the new body and the
[reply](https://github.com/open-gsd/gsd-core/pull/7127#issuecomment-8245062076) of 05:15:31Z followed.

The author requested trek-e's review again at 05:20:56Z, and the review is awaited. The record stays `reported`.
