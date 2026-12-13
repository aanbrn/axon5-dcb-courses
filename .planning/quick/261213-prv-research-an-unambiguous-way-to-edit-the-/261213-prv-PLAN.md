---
phase: quick-261213-prv
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0034-gsd-claude-md-section-fingerprint.md
  - .planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md
files_deleted:
  - .planning/todos/pending/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md
autonomous: true
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 95000
  raw_tokens: 95000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "The re-spacing probe of RESEARCH.md assumption A4 ran on the built `gsd-core/bin/lib` of the read-only worktree at `03712c37ea9824d5cc0677c5a31bb6621d4ff6ae` (the head of open-gsd/gsd-core#7103), after a provenance check showed that transpiling the ref's `src/*.cts` with the worktree's own TypeScript and `tsconfig.build.json` gives text equal to the built files the probe loads; it reports the two research points (20 and 120 heading-plus-bullet pairs), the sweep boundaries, the marker-attribute, CRLF and `verbatim` probes, and the worktree's status is identical before and after"
    - "A user-visible scenario ran end to end through `gsd-tools generate-claude-md` of the same build, in fresh `mktemp -d` projects outside any git repository with `env -i` and an explicit allowlist: S1 an unedited section reported as manually edited by `--auto` after its source document changed, S2 a hand edit inside a managed section removed by a plain run, S3 the control that `--auto` keeps that hand edit; the GSD workflows and commands that call `generate-claude-md` at the ref were read with `git grep`"
    - "Live upstream state was read at execution time with GET only (`gh api --method GET`, and `curl --get` for the public Discussions pages, because REST has no endpoint for discussion categories and GraphQL needs POST): the issue forms and `config.yml`, the fields of the Enhancement Proposal form, the enhancement and feature process of CONTRIBUTING, the Discussions categories and the recent activity of Ideas, the states of #7103, #7037, #7038, #7040, #7107, #7119 and #6159, the latest release, and a repeated search for an existing proposal; nothing was posted, commented, reacted to or labelled"
    - "`docs/upstream/0034-gsd-claude-md-section-fingerprint.md` exists from the record template with id UP-0034, product `gsd`, the product-version of `governance/gsd-version`, status `open` (the not-yet-reported state of the ADR-0013 lifecycle; `checkUpstreamRecords` accepts no `draft` status), `workaround: false`, an empty `upstream` list and `reported: null`; it has the sections Symptom, Minimal reproduction, Root cause, Workaround, Removal criteria, How to verify removal, Prior reports and Upstream issue draft, and neither the template's HTML comment block nor its sections Contract and Local CodeRabbit review"
    - "The record carries the recommendation: a fingerprint of each managed section in its start marker, computed from the section in its canonical form after the one normalization of the write and written with `verbatim: true`, stamped only on sections GSD replaced or judged unedited, with today's comparison for a section without one; the keep marker as an optional small addition that is a feature request only if the maintainers want an opt-out; the edit workflow as documentation only (hand text outside the markers or in the source document); with the evidence (code facts at the ref, the probes, the upstream items, the prior art) and the six maintainer questions"
    - "The section Upstream issue draft names the venue that the live reads support, with the reason, and carries the text in one verbatim publishable block that fills every field of that form in its order; its first free-text field opens with what a GSD user sees (`--auto` reporting a section that nobody edited as manually edited, or a hand edit lost), the text asks exactly one question, keeps the analysis in the record, has no link to this repository and ends with the AI-assistance footer; the executor ran no review, and the SUMMARY hands the draft with its reader line to the orchestrator"
    - "The todo sits under `.planning/todos/completed/` with `status: completed`, a `completed:` date and an `## Outcome (<date>)` section whose first sentence answers the todo, and the commit that closes it records the pending file as deleted"
    - "`mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` and `mise x -- scripts/lint.sh` pass on the committed content, and neither the record nor the outcome holds a local path, the local user name, an e-mail address or a token"
  artifacts:
    - path: "docs/upstream/0034-gsd-claude-md-section-fingerprint.md"
      provides: "The upstream record of the fingerprint proposal: the evidence, the recommendation, the maintainer questions and the unpublished upstream text"
      contains: "id: \"UP-0034\""
    - path: ".planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md"
      provides: "The closed todo with its outcome and the link to UP-0034"
      contains: "## Outcome ("
  key_links:
    - from: ".planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md"
      to: "docs/upstream/0034-gsd-claude-md-section-fingerprint.md"
      via: "the Outcome section names UP-0034 and its path"
    - from: "docs/upstream/0034-gsd-claude-md-section-fingerprint.md"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt"
      via: "checkUpstreamRecords validates the front matter, the status set, the id against the file number and the required sections"
    - from: "docs/upstream/0034-gsd-claude-md-section-fingerprint.md"
      to: "docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md"
      via: "a relative link to UP-0025, the record of the comparison that the fingerprint replaces for stamped sections"
---

<objective>
Do the todo `2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md`: turn the research of this
quick task into a new upstream record UP-0034 under `docs/upstream/` per ADR-0013, with the recommendation, the evidence
and an unpublished upstream text that asks the open-gsd/gsd-core maintainers one question; repeat the re-spacing probe
of research assumption A4 on a build of `03712c37e`; and close the todo with an outcome. Nothing is published upstream.

The recommendation (from RESEARCH.md, section Recommendation, unchanged by this plan): a fingerprint of the normalized
section in each start marker, written verbatim after one normalization; the keep marker as an optional small addition;
the edit workflow as documentation only.

Status: the record gets `status: "open"`. The request named a `draft` status, but the lifecycle of ADR-0013 has no such
state and `checkUpstreamRecords` rejects any status outside `open`, `reported`, `fixed-upstream`, `workaround-removed`
and `wont-fix`; `open` is the lifecycle state for "found and recorded, not yet reported upstream", which is what the
request means. A new state would need an ADR-0013 amendment by the author, which is outside this task.

Division of work on the upstream text: the executor writes it and hands it over. The independent reviews (a fresh agent
and Codex, each with a fact pass and a reader pass, `docs/tooling.md` "Reviews"), the repeated search right before the
text goes to the author (ADR-0013, amendment of 2026-12-08) and the author's approval and choice of publication time
belong to the orchestrator after this plan.

Purpose: `generate-claude-md --auto` guesses hand edits by predicting the write, and every review round of #7103 found a
new case where prediction and write disagree. A recorded baseline ends the guessing; the maintainers decide whether
they want it, so the record prepares the question and keeps the analysis.

Output: the probe evidence in the SUMMARY, `docs/upstream/0034-gsd-claude-md-section-fingerprint.md` with its
unpublished upstream text, and the closed todo under `.planning/todos/completed/`.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md
@.planning/quick/261213-prv-research-an-unambiguous-way-to-edit-the-/261213-prv-RESEARCH.md
@docs/adr/0013-upstream-records-and-workaround-markers.md
@docs/templates/upstream-record.md
@docs/templates/upstream-issue.md
@docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Facts gathered at planning time (2026-12-13, base `b2e82583f54d7ebda1f813d67658508d0383cba0`). The live upstream facts
are re-read at execution time; where they differ, the live read wins and the SUMMARY says what changed.

Read-only inputs outside the checkout, named absolutely only as inputs:

- The worktree `/Users/afanasyev/.cache/gsd-7040/merge` of the local open-gsd/gsd-core clone, at
  `03712c37ea9824d5cc0677c5a31bb6621d4ff6ae`, the head of #7103. Its tracked files are clean, and its built
  `gsd-core/bin/lib/*.cjs` are gitignored build output (`tsconfig.build.json`: `rootDir` `src`, `outDir`
  `gsd-core/bin/lib`, `module` `nodenext`, `.cts` sources emit `.cjs`). There is no `dist/`. Its `node_modules` holds
  TypeScript 6.0.3. At planning time, `ts.transpileModule` of `git show 03712c37e:src/<name>.cts` with the options that
  `ts.parseJsonConfigFileContent` reads from `tsconfig.build.json`, and the `.cts` file name, gave text equal to the
  built `gsd-core/bin/lib/<name>.cjs` for all 269 non-declaration `src/*.cts` files at the ref, among them
  `shell-command-projection`, `markdown-line-diff` and `profile-output`; a `.d.cts` declaration file has no output and
  makes `transpileModule` throw, so it is skipped.
- Never modify that worktree: no build, no checkout, no install, no file written into it. Use only `require` of its
  built files and read-only git commands with `--no-optional-locks` (`rev-parse`, `show`, `grep`, `status`), so that
  git does not refresh its index either.
- The exports used: `normalizeContent(filePath, content, opts)` of `shell-command-projection.cjs`, where only the
  extension of `filePath` matters (`.md` selects `_normalizeMd`), `opts.prior` is the prior file text that scopes the
  normalization, and `opts.verbatim === true` returns the content unchanged; `markdownWritePrior` (the prior the write
  reads, `MAX_PRIOR_BYTES` 2 MiB) from the same file; `MAX_SCOPED_EDIT_DISTANCE` (400) of `markdown-line-diff.cjs`. The
  marker lines are the ones `buildSection` writes (RESEARCH.md, How the code works now, Markers).
- A feasibility run of the A4 probe at planning time against that build: with 20 pairs pass 2 changed nothing; with 120
  pairs pass 1 kept the hand spacing and pass 2 changed the document and re-spaced the hand text; with 200 pairs pass 1
  already re-spaced the hand text. A feasibility run of S1 (Task 1) with `env -i` in a `mktemp -d` project answered
  `Generated 3/6 sections. Fallback: project, skills. Skipped (manually edited): conventions.`, and the worktree status
  stayed clean. These are the hypothesis; the executor's run decides.

Upstream, read with GET at planning time:

- open-gsd/gsd-core: default branch `next`, `has_discussions` true. `.github/ISSUE_TEMPLATE/` holds `bug_report.yml`,
  `chore.yml`, `config.yml`, `docs_issue.yml`, `enhancement.yml` and `feature_request.yml`; `config.yml` has
  `blank_issues_enabled: false` and a contact link "Discussions: Share ideas or ask general questions". There is no
  `.github/DISCUSSION_TEMPLATE/` (404), so no Discussions category has a form.
- Discussions categories (public page, HTTP GET): announcements, eos-registry, general, ideas, polls, q-a,
  show-and-tell. In Ideas, the four latest topics listed (#5385, #5264, #3837, #3759) show no comment, and the newest
  activity in the category dates from 2026-10-14. Recent enhancement issues got `approved-enhancement` within days
  (#7186, #7154, #7139, #7135, #7134), with titles such as `enhancement(research): ...`.
- `enhancement.yml` on `next` (blob `436ee9b35919d1d9697b45e70134121c3c32ca98`) applies the labels `enhancement` and
  `needs-review` and has, in order: Pre-submission checklist (four required checkboxes, among them "I have confirmed this
  improves existing behavior — it does not add a new command, workflow, or concept"), What existing feature or behavior
  does this improve? (input), Current behavior, Proposed behavior, Reason and benefit, Scope of changes, Breaking
  changes, Alternatives considered (required textareas), Area affected (dropdown with options such as "Context
  management (context engineering, summaries)" and "Output / formatting") and Additional context (optional textarea).
- CONTRIBUTING on `next`: an enhancement "improves an existing feature" and "does not add new commands, new workflows,
  or new concepts", goes straight to the Enhancement form, and waits for `approved-enhancement`; a feature needs
  `approved-feature`, and its process starts with "Discuss first — check Discussions to see if the idea has been raised".
- States: #7103 open, head `03712c37e`, merge state `blocked`; #7037, #7038, #7040, #7107 and #7119 open with
  `confirmed-bug`; #6159 open with `approved-enhancement`; the latest release is v1.25.0 (2026-12-12);
  `governance/gsd-version` pins 1.24.0.

Venue (decided here, re-checked live in Task 2): the Enhancement Proposal form. CONTRIBUTING routes an improvement of
existing behaviour straight to it and a maintainer answers it with `approved-enhancement` or a close, which is the
answer to the question; the research classes the fingerprint as an enhancement of `--auto` and the keep marker and the
workflow as features; blank issues are off; and the Ideas category, the only other place for an idea, shows no
maintainer reply on its latest topics, while enhancement issues get one within days. Fallback rule for Task 2: if the
live read shows that the enhancement form is gone, fill the fields of the live form that CONTRIBUTING names for an
improvement of existing behaviour; if no such form remains, target the Ideas category (title and body, since it has no
form) and say why; if neither exists, stop and report.

This repository:

- The highest record is `docs/upstream/0033-gsd-commit-drops-file-deletion.md`, so the next free number is 0034.
  `checkUpstreamRecords` (`UpstreamRecordCheck.kt`) requires the eight front matter keys, `id` equal to the file number,
  the title `# UP-NNNN: <title>`, the sections Symptom, Minimal reproduction, Root cause, Workaround, Removal criteria
  and How to verify removal, a non-empty Prior reports section whenever one exists, and a status from the five above.
- UP-0032 is the closest analog of a proposal record: it fills the defect sections for a working component (Symptom
  says why the answer is needed, the analysis goes under Root cause in subsections, Workaround says none is needed, and
  Removal criteria say when the status moves). UP-0033 (lines 198 to 345) shows the draft form for a GSD issue posted
  with `gh issue create`: a `Target:` line, a `Status on <date>:` line, a `Title:` line and the body as `### <label>`
  sections of every form field in a block fenced with four backticks and the info string `markdown`, each paragraph on
  one line, the footer `_Prepared with an AI coding agent; I reviewed and approved the text before posting._` as the
  last line of Additional context. `.prettierrc.yaml` sets `proseWrap: preserve`, so the long lines stay.
- `.claude/CLAUDE.md` has the managed sections project, stack, conventions, architecture, skills and workflow and the
  bare profile markers; the "No deviation from GSD" rule sits right after the workflow end marker, outside every managed
  section. UP-0025 records the author's decision of 2026-12-05 to keep the managed Stack, Conventions and Architecture
  sections as they are.
- A completed todo carries `completed: <date>`, `status: completed` and an `## Outcome (<date>)` section. `gsd_run query
  todo complete <filename>` writes those two front matter fields and moves the file; it does not touch git. A todo is
  committed with plain git (UP-0033: the shipped check-todos commit leaves the removal out), and the executor rules allow
  `git add` on a removed tracked path to stage its removal.
- The GSD install is gitignored, so an agent worktree has no `.claude/gsd-core/`; `gsd_run` resolves the install of the
  main checkout through `CLAUDE_CONFIG_DIR`, as in quick task 261212-hgi.
- `build/` is gitignored at every depth and the lint steps read only tracked files, so `build/261213-prv-probe/` in the
  worktree is the scratch area of Task 1; Spotless skips git-ignored files.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Probe the build of 03712c37e end to end: provenance, the A4 re-spacing probe and the user-visible CLI scenario</name>
  <files>build/261213-prv-probe/run.sh, build/261213-prv-probe/probe.cjs (gitignored scratch, never committed)</files>
  <read_first>
    - .planning/quick/261213-prv-research-an-unambiguous-way-to-edit-the-/261213-prv-RESEARCH.md (How the code works now; the re-spacing hazard; Assumptions Log A4)
    - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md (Minimal reproduction: the fixture and the later-mapping limit)
    - /Users/afanasyev/.cache/gsd-7040/merge/gsd-core/bin/lib/shell-command-projection.cjs (functions `normalizeContent`, `markdownWritePrior`, `_normalizeMd`; read-only input)
    - /Users/afanasyev/.cache/gsd-7040/merge/tsconfig.build.json (read-only input)
    - .claude/CLAUDE.md (Build Rules: the `env -i` allowlist)
  </read_first>
  <action>
Write two files with the Write tool under `build/261213-prv-probe/` in the worktree: a bash driver `run.sh` (`set -euo
pipefail`) and a node script `probe.cjs`. Both take the path of the read-only worktree as their first argument. They
are working material, never committed; their output goes into the SUMMARY and the record. Never write into that
worktree and never build it (per threat T-261213-prv-01).

`run.sh`, in this order, each result on one prefixed line of stdout:

1. Guard: `git --no-optional-locks -C <worktree> rev-parse HEAD` must equal
   `03712c37ea9824d5cc0677c5a31bb6621d4ff6ae`, else exit 2. Save the output of `git --no-optional-locks -C <worktree>
   status --porcelain --untracked-files=all` for the comparison in step 6.
2. Provenance (per threat T-261213-prv-06): `probe.cjs` mode `provenance` requires the worktree's
   `node_modules/typescript`, reads the compiler options of `tsconfig.build.json` with `ts.readConfigFile` and
   `ts.parseJsonConfigFileContent`, and for every `src/*.cts` file at the ref except the `.d.cts` declaration files
   (listed with `git ls-tree -r --name-only <ref> src/`), transpiles `git show <ref>:src/<name>.cts` with
   `ts.transpileModule` (file name `<worktree>/src/<name>.cts`) and compares the text with the built
   `gsd-core/bin/lib/<name>.cjs`. Print `PROVENANCE <name> EQUAL`, `PROVENANCE <name> DIFF` or
   `PROVENANCE <name> MISSING` (no built file), and then `PROVENANCE-TOTAL equal=<n> diff=<n> missing=<n>`. Exit 2 on
   any `DIFF` or `MISSING`: the build is then not the ref, and the task stops and reports instead of rebuilding.
3. The A4 probe: `probe.cjs` mode `respacing` loads `shell-command-projection.cjs` and `markdown-line-diff.cjs` of the
   worktree and calls only `normalizeContent` with the file name `CLAUDE.md` (nothing touches disk).
   - Hand text outside the markers whose spacing the whole-document normalization would change: a `#` heading followed
     directly by a paragraph line, a `##` heading followed directly by a two-item bullet list, and a closing paragraph.
   - The prior: the hand text, an empty line, then a `stack` section with the start and end markers exactly as
     `buildSection` writes them (source `codebase/STACK.md`), holding `## Technology Stack`, an empty line and one
     bullet. It stands for the file on disk.
   - The document for N pairs: the same hand text and markers, the section body holding `## Technology Stack`, an empty
     line and N raw pairs, a `## H<i>` line followed directly by a `- b<i>` line, joined by single newlines, as a
     generator returns them.
   - Pass 1 is `normalizeContent` of the document with that prior; pass 2 is `normalizeContent` of pass 1 with the
     same prior, which is what `platformWriteSync` does to a stamped document written without `verbatim` over the same
     file.
   - Print `A4 n=<N> pass1_keeps_hand=<bool> pass2_changed=<bool> pass2_keeps_hand=<bool>` for N = 20 and N = 120 (the
     research points), where keeps_hand means the result still starts with the hand text byte for byte. Sweep N from 1
     to 300 and print one line `A4-BOUNDARY pass2_first_change=<N|none> pass1_first_rewrite=<N|none>
     max_scoped_edit_distance=<value>`, the smallest N whose pass 2 changes the document and the smallest N whose pass 1
     no longer keeps the hand text.
   - Print `MARKER changed_with_prior=<bool> changed_without_prior=<bool>`: take pass 1 for N = 20 (a normalized
     document), add a `sha256:` attribute of 16 hex characters after the `source:` attribute of the start marker, and
     normalize the result once with pass 1 as the prior and once with no prior.
   - Print `CRLF normalizes_back=<bool>`: the CRLF copy of that pass 1 normalized with no prior equals pass 1.
   - Print `VERBATIM unchanged=<bool>`: `normalizeContent` of the 120-pair document with the prior and
     `verbatim: true` returns it unchanged.
4. The user-visible scenario, through the public command of the same build (ADR-0013, amendment of 2026-12-08: verified
   end to end in the default configuration). Each case gets its own directory from `mktemp -d` in the system temp
   directory, outside any git repository and outside the worktree of the executor, with `home/`, `tmp/` and `proj/`
   inside. Every node call runs from `proj/` in a subshell started with `env -i` and an explicit allowlist only:
   `PATH` built from the directory of the real node binary (`node -p process.execPath` in the invoking shell, because a
   mise shim needs the user's configuration) plus `/usr/bin` and `/bin`, and `HOME` and `TMPDIR` inside the case
   directory (per threat T-261213-prv-02). The fixture is the one of UP-0025 widened: `.planning/codebase/STACK.md`,
   `CONVENTIONS.md` and `ARCHITECTURE.md`, each a `#` heading, a `##` heading and one bullet, with no
   `.planning/config.json`. The command is `node <worktree>/gsd-core/bin/gsd-tools.cjs generate-claude-md`, with
   `--auto` where named; parse each JSON answer with node.
   - S1, the source changes after the last write: a plain run, then a bullet appended to
     `.planning/codebase/CONVENTIONS.md`, then an `--auto` run.
   - S2, a hand edit lost: a plain run, then the line `- hand edit` added inside the conventions section of
     `.claude/CLAUDE.md` right before its end marker, then a plain run.
   - S3, the control: the same hand edit, then an `--auto` run.
   - Print per case one line `CLI <case> message=<message of the last answer> skipped=<list> kept=<yes|no|n/a>
     path_inside=<yes|no>`, where the list is `sections_skipped` joined by commas (a dash when it is empty), kept says
     whether `- hand edit` is still in the file (n/a for S1) and path_inside whether the `claude_md_path` of every
     answer of the case lies inside its case directory.
   - Remove the case directories at the end unless `KEEP=1` is set.
5. Entry points: `git --no-optional-locks -C <worktree> grep -n -e 'generate-claude-md' <ref> --` over the workflow,
   command and agent Markdown of the ref (not `src/`, `tests/` or `docs/`), printed as `ENTRY <path>:<line> auto=<yes|no>`.
6. Print `WORKTREE-STATUS unchanged` when the porcelain status of step 1 equals a fresh one, else
   `WORKTREE-STATUS changed` and exit 2.

`run.sh` exits 0 once every step ran, whatever GSD answered: the results are data. Run it once and keep the output in
`build/261213-prv-probe/probe.out`. Then write down for Task 2: whether A4 holds on the ref (pass 2 changes a document
whose pass 1 kept the hand text) with the boundary numbers, the three probes, the S1 to S3 messages, and which shipped
workflow or command passes `--auto` at the ref. If A4 does not reproduce, say so: Task 2 then records that the second
normalization did not change the document in the sweep, and keeps the verbatim write only as the way to make the
fingerprint cover the bytes on disk, without the hazard as its reason.

This task changes no tracked file and makes no commit. Confirm with a plain `git status --porcelain` in the worktree
that it prints nothing.
  </action>
  <verify>
    <automated>bash build/261213-prv-probe/run.sh /Users/afanasyev/.cache/gsd-7040/merge > build/261213-prv-probe/probe.out && grep -c -E '^(PROVENANCE (shell-command-projection|markdown-line-diff|profile-output) EQUAL$|A4 n=(20|120) |A4-BOUNDARY |MARKER |CRLF |VERBATIM |CLI S[123] |WORKTREE-STATUS unchanged$)' build/261213-prv-probe/probe.out # [HEAD=error:127 EXPECT==13 UNPINNED]</automated>
  </verify>
  <acceptance_criteria>
    - The automated command prints `13`: three `PROVENANCE ... EQUAL` lines, two `A4 n=` lines, one each of `A4-BOUNDARY`, `MARKER`, `CRLF` and `VERBATIM`, three `CLI` lines and `WORKTREE-STATUS unchanged`. At the base `run.sh` does not exist and bash exits 127 [HEAD=error:127 EXPECT==13 UNPINNED].
    - `grep -c -E '^PROVENANCE [^ ]+ (DIFF|MISSING)$' build/261213-prv-probe/probe.out` prints `0`, and the `PROVENANCE-TOTAL` line reports `diff=0 missing=0` (at planning time 269 sources were equal) [HEAD=error:2 EXPECT==0 UNPINNED].
    - `grep -c 'path_inside=no' build/261213-prv-probe/probe.out` prints `0` [HEAD=error:2 EXPECT==0 UNPINNED].
    - `s=$(git status --porcelain --untracked-files=all) && printf '%s\n' "$s" | grep -c .`, run in the worktree, prints `0`, as at the base; the status is captured first so that a failing git cannot read as clean [HEAD=0 EXPECT==0 @b2e82583 GUARD MUTATION: a CLI case run with the worktree root as its working directory leaves an untracked or changed file].
    - `d=$(git diff --name-only -- .claude/CLAUDE.md) && printf '%s\n' "$d" | grep -c .` prints `0`, so no scenario wrote into the tracked instruction file [HEAD=0 EXPECT==0 @b2e82583 GUARD MUTATION: generate-claude-md resolving its project root to the worktree rewrites .claude/CLAUDE.md].
  </acceptance_criteria>
  <done>The probe ran on a build proven equal to the ref and reports the A4 points and boundaries, the three marker probes and the three CLI cases; the read-only worktree and this checkout are unchanged.</done>
</task>

<task type="auto">
  <name>Task 2: Read the live upstream state with GET only and write the record UP-0034 with the evidence and the recommendation</name>
  <files>docs/upstream/0034-gsd-claude-md-section-fingerprint.md</files>
  <read_first>
    - docs/templates/upstream-record.md
    - docs/upstream/0032-tag-resolver-contract.md (lines 1 to 40 and 251 to 330: how a proposal record fills the defect sections)
    - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md (sections Contract and Upstream issue draft: the #7103 limits and the review)
    - docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md (lines 1 to 70: the #7107 ruling)
    - docs/adr/0013-upstream-records-and-workaround-markers.md (Lifecycle; Publication with the amendments of 2026-12-06, 2026-12-08 and 2026-12-11)
    - .planning/quick/261213-prv-research-an-unambiguous-way-to-edit-the-/261213-prv-RESEARCH.md (the whole file)
    - build/261213-prv-probe/probe.out
    - .claude/CLAUDE.md (the marker lines)
  </read_first>
  <action>
Part A, live reads with GET only (per threat T-261213-prv-03). Use `gh api --method GET` for every REST call, with query
fields passed as `-f` under that method, and `curl -sS --get` only for the public Discussions pages, because REST has no
endpoint for the discussion categories of a repository and GraphQL needs POST. Never run `gh issue`, `gh pr`, `gh api
graphql` or any write verb. Read and keep for the record and the SUMMARY, each with its date:
- `repos/open-gsd/gsd-core` (`has_discussions`, default branch), the listing of `.github/ISSUE_TEMPLATE` and the files
  `config.yml`, `enhancement.yml` (its blob SHA and every field label in order) and `feature_request.yml` on `next`,
  `.github/DISCUSSION_TEMPLATE` (a 404 means no category has a form), and the Enhancement and Feature sections of
  `CONTRIBUTING.md` on `next`.
- The Discussions page and the Ideas category page: the category slugs, and for the latest topics in Ideas their dates
  and comment counts.
- The states of #7103 (head, merge state, reviews through `pulls/7103/reviews`), #7037, #7038, #7040, #7107, #7119 and
  #6159 (state, labels, last update), `releases/latest`, and `src/profile-output.cts` at the tag of that release (does it
  hold `classifyAutoSection` or still `detectManualEdit`).
- A repeated search for an existing proposal (ADR-0013, amendments of 2026-12-06 and 2026-12-08): `search/issues` with
  `q=repo:open-gsd/gsd-core <term>` (issues and pull requests, every state) for at least fingerprint, checksum, sha256,
  `"manually edited"`, hand-edited, `"managed section"`, `generate-claude-md`, `"keep marker"` and `"do not edit"`, and
  the Discussions search page with `discussions_q` for CLAUDE.md, generate-claude-md and fingerprint. Record every query
  and its result.
Apply the venue rule of the context section to the live forms and say which form the draft fills and why.

Part B, the record. First confirm that `docs/upstream/` still ends at 0033; if 0034 is taken on the base, stop and
report instead of renumbering, because the path is fixed in this plan. Write
`docs/upstream/0034-gsd-claude-md-section-fingerprint.md` from `docs/templates/upstream-record.md` (UPS-01). Delete the
template's HTML comment block, its section Contract (ADR-0013 requires it only for a record whose upstream fix pull
request this repository prepares) and its section Local CodeRabbit review (required only before a pull request goes to
a repository that runs CodeRabbit). Wrap prose at 120 columns like the other records.

- Front matter: `id: "UP-0034"`, `product: "gsd"`, `product-version` the version in `governance/gsd-version`,
  `status: "open"` (see the objective for why not `draft`), `workaround: false`, `upstream: []`, `reported: null`,
  `updated` the execution date.
- Title `# UP-0034: <what a GSD user meets>`, in the words of the command and its effect, for example that
  `generate-claude-md` keeps no record of what it wrote, so `--auto` has to guess which sections a person edited.
- Symptom, entering through what a user sees (writing-for-readers): `--auto` reporting `Skipped (manually edited)` for a
  section that nobody touched (S1, with its message), and a hand edit inside a managed section lost on a plain run (S2),
  while `--auto` keeps it (S3); how a user reaches `generate-claude-md` and `--auto` today, from the `ENTRY` lines, and
  that the #7107 ruling makes `--auto` the last step of `/gsd-map-codebase`, which turns a wrong answer into a routine
  event; why the question arises now (every review round of #7103 met a new disagreement between prediction and write,
  and #7037, #7038 and #7119 will change the generated text and the normalizer). Then the impact on this repository,
  checked in `.claude/CLAUDE.md`: where its hand text sits relative to the markers, and the UP-0025 decision to keep the
  managed Stack, Conventions and Architecture sections as they are. End with the sentence that the product `gsd` has no
  pinned key that the dependency-update advisory compares, as UP-0025 says.
- Minimal reproduction: the S1 to S3 steps on a fresh project with relative paths and the messages verbatim, then the A4
  probe: how the build was proven equal to `03712c37e` (without the local path), the construction, the lines for 20 and
  120 pairs, the boundaries, and the marker, CRLF and `verbatim` results. This closes research assumption A4; say what it
  showed, also when it differs from the research.
- Root cause, with subsections as UP-0032 has them:
  - How `--auto` decides today: `classifyAutoSection` predicts the persisted form of the body generated now and of the
    fallback body and compares; there is no record of what GSD wrote; the limits #7103 documents (an older or other
    runtime's fallback text, a source changed after the last write, the 400-line and 2 MiB scope effects); no opt-out
    (removing the markers re-appends the section); four of the six generators are lossy filters and `workflow` is a
    constant. Cite `path:line` at `03712c37e` as the research does, plus one permalink to the `next` commit where the
    function exists there too.
  - The three ideas, each with its mechanism, whether it detects an edit made outside GSD (an editor, Claude Code, an
    agent, a formatter), migration and link mode, and its verdict, from the research.
  - Prior art: the research table, with its citations, and what it says.
  - Recommendation: the fingerprint of the narrow form; what the hash covers (the section between the markers in the
    canonical form of the #7103 contract: line endings, runs of empty lines and white space at the ends do not count);
    one explicit normalization of the whole document, stamping, then the write with `verbatim: true`, with the A4 result
    as the reason; the stamping rule (only sections GSD replaced or judged unedited, never an edited one); migration (a
    section without a fingerprint keeps today's comparison) and the ordering against #7037, #7038 and #7119; what it
    resolves and what it does not (whether the generator's output changed still needs the comparison); the keep marker
    as an optional small addition, a feature request only if the maintainers want an opt-out; the edit workflow as
    documentation only, "hand text outside the markers or in the source document", in `docs/CONFIGURATION.md` or the
    feature page; and the trade-offs.
  - Questions for the maintainers: the six of the research, with the one that the upstream text asks marked, which is
    question 1 (the fingerprint in the start marker, or state outside the file such as a manifest).
  - The relation to open work: it builds on #7103 and replaces its prediction only for stamped sections, so it is
    proposed next to #7103, not against it; the time of publication is the author's decision.
- Workaround: none in code and no marker. Say how this repository keeps its hand text meanwhile, as checked above.
- Removal criteria: not applicable while there is no workaround; the record moves to `reported` when the proposal is
  posted, with its link and date, and to `fixed-upstream` when a GSD release records a baseline for its managed sections
  (the fingerprint or another form the maintainers choose) and `--auto` uses it; `wont-fix` if they decline.
- How to verify removal: rerun S1 to S3 on that release (S1 regenerates the unedited section and reports no skip, S3
  still keeps the hand edit), and rerun the A4 construction through the CLI with a large regenerated section to check
  that the recorded fingerprint equals the section on disk.
- Prior reports: the research's search of 2026-12-13 as the research describes it (its Discussions search was a
  read-only GraphQL query), then this task's GET reads and searches with date, queries and results, each related item
  with how it differs (#1098, #3689 and #3828, #6159, #7037, #7038, #7040 and #7103, #7107, #7119, the
  `.out-of-scope` note on #5036), and the sentence that nothing was published.
- Link UP-0025, UP-0027 and UP-0028 with relative links where the text names them.
- Keep the record free of tokens, absolute local paths (the worktree path and the scratch path included), the local
  user name and e-mail addresses (per threat T-261213-prv-04). Name the build as "a build of `03712c37e` in a local
  worktree".

Leave the section Upstream issue draft to Task 3. Check and commit: `mise x -- ./gradlew checkUpstreamRecords
spotlessCheck --console=plain` on the staged content (fix a formatting failure with `spotlessApply` and stage again),
then stage the record with plain `git add` and commit with plain `git commit` per the executor's task commit protocol,
each git command on its own.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain</automated>
  </verify>
  <acceptance_criteria>
    - `grep -c -E '^(id: "UP-0034"|product: "gsd"|status: "open"|workaround: false|upstream: \[\]|reported: null)$' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` prints `6` [HEAD=error:2 EXPECT==6 @b2e82583].
    - `grep -c -E '^## (Symptom|Minimal reproduction|Root cause|Workaround|Removal criteria|How to verify removal|Prior reports)$' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` prints `7`; UP-0033 prints 7 [HEAD=error:2 EXPECT==7 @b2e82583].
    - `grep -c -E '^## (Contract|Local CodeRabbit review)$|^<!--$' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` prints `0`; UP-0033 prints 0 [HEAD=error:2 EXPECT==0 @b2e82583].
    - `grep -c -E '^### ' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` prints at least `5`, the subsections of Root cause [HEAD=error:2 EXPECT>=5 @b2e82583].
    - `grep -c -E 'verbatim' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` prints at least `1`, and `grep -c -E '\(0025-gsd-claude-md-auto-false-manual-edit\.md\)' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` prints at least `1` [HEAD=error:2 EXPECT>=1 @b2e82583].
    - `grep -c -F "$HOME" docs/upstream/0034-gsd-claude-md-section-fingerprint.md`, `grep -c -F "$(id -un)" docs/upstream/0034-gsd-claude-md-section-fingerprint.md` and `grep -c -E '[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` each print `0`; UP-0033 prints 0 for each [HEAD=error:2 EXPECT==0 @b2e82583].
    - Every `gh` command of this task carries `--method GET`, every `curl` carries `--get`, and the list with results is kept for the SUMMARY.
    - `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` exits 0 on the committed record.
  </acceptance_criteria>
  <done>The live upstream state is read with GET only and recorded; UP-0034 exists with status open, the evidence of Task 1, the recommendation and the six questions, passes checkUpstreamRecords and spotless, and is committed.</done>
</task>

<task type="auto">
  <name>Task 3: Draft the upstream text as one question, close the todo with its outcome, check and commit</name>
  <files>docs/upstream/0034-gsd-claude-md-section-fingerprint.md, .planning/todos/pending/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md (removed), .planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md</files>
  <read_first>
    - .claude/skills/writing-for-readers/SKILL.md
    - .claude/skills/upstream-contribution/SKILL.md
    - docs/templates/upstream-issue.md
    - docs/upstream/0033-gsd-commit-drops-file-deletion.md (lines 198 to 345: the draft form of a GSD issue)
    - docs/upstream/0034-gsd-claude-md-section-fingerprint.md (as committed by Task 2)
    - .planning/todos/completed/2026-12-12-add-a-writing-skill-for-texts-people-read.md (the outcome form)
    - .claude/skills/verify-touched-modules/SKILL.md
  </read_first>
  <action>
Part A, the upstream text, in the section Upstream issue draft of the record (UPS-03; ADR-0013, Publication: the text
stays in the record, in a verbatim publishable block, until the author approves it). Follow writing-for-readers from
its "Before drafting" step: write the reader line first and put it into the SUMMARY, not into the text. The reader: a
GSD maintainer who knows `generate-claude-md`, its markers and the review of #7103, has not seen this repository, reads
a proposal in the enhancement queue and asks first what goes wrong for a user today and what exactly would change in
the file and in the write.

Before the block, as in UP-0033: a `Target:` line naming `open-gsd/gsd-core` and the form that Task 2 chose (by default
the Enhancement Proposal form, `.github/ISSUE_TEMPLATE/enhancement.yml`, the body writing out its fields as `### <label>`
sections for `gh issue create`, the form's labels left to the maintainers because a non-collaborator cannot set them),
with the reason for the venue in one or two sentences from the Task 2 reads; a `Status on <date>:` line saying that the
text is not posted and awaits the independent reviews, the repeated search and the author's approval and choice of
time; and a `Title:` line in the style of recent enhancement titles, such as `enhancement(generate-claude-md): ...`,
that names the user's gain.

The body: one block fenced with four backticks and the info string `markdown`, every field of the live form as a
`### <label>` section in the form's order, each paragraph and list item on one line. With the enhancement form:
- Pre-submission checklist: the four boxes ticked as `- [x]` lines with the form's own labels; tick them only because
  the facts hold (the fingerprint changes how `--auto` decides, not what a user runs; the search of Task 2; no code
  before approval).
- What existing feature or behavior does this improve?: one line naming `generate-claude-md --auto` and its detection
  of hand-edited sections.
- Current behavior: the first paragraph enters through what a GSD user sees: `--auto` reporting a section that nobody
  edited as `Skipped (manually edited)` after its source document changed, with the message of S1, and how a user
  reaches it today and after #7107; then the second face, that a plain run removes a hand edit inside a section. Then,
  in a sentence or two, why: GSD keeps no record of what it wrote, so `--auto` predicts the write and compares, which is
  what #7103 refines.
- Proposed behavior: the fingerprint of the narrow form, in plain words, with one example of the start marker line with
  the new attribute; what `--auto` then does for a matching, a differing and an unstamped section; the stamping rule in
  one sentence. End this field with the one question of the text: whether the maintainers would accept the fingerprint
  in the start marker, or prefer the state outside the file, such as a manifest like the installer's.
- Reason and benefit: what goes wrong today and what becomes exact, including that generator and normalizer changes
  (#7037, #7038, #7119) no longer turn unedited sections into "edited" once they are stamped.
- Scope of changes: the files, as the research names them (`src/profile-output.cts`, the write path in
  `src/shell-command-projection.cts` only if a seam is needed, the tests in `tests/claude-md.test.cjs`,
  `docs/CONFIGURATION.md` with the sentence that hand text belongs outside the markers or in the source document, and a
  changeset), and that the write normalizes once and writes verbatim, with the A4 result as the reason in one sentence.
- Breaking changes: the longer marker line and its diff line per regenerated section, older releases reading the
  marker by prefix and dropping the attribute on their next write, and no change for files without a fingerprint.
- Alternatives considered: the keep marker (protects only people who remember it; could come as a separate feature
  request if an opt-out is wanted), an edit workflow routing edits to the source documents (cannot see an edit made in
  an editor; the documentation sentence covers the practice), and state outside the file.
- Area affected: the dropdown option that fits, by default "Context management (context engineering, summaries)".
- Additional context: related items in one short list (#7040 and #7103, #7107, #7037, #7038, #7119, #6159) and the
  footer `_Prepared with an AI coding agent; I reviewed and approved the text before posting._` as its last line, the
  only AI line.
If Task 2 chose the Ideas category by the fallback rule, write a title and a body instead, with the same order of ideas:
what a user sees, the proposal, the one question, the alternatives in a sentence each, the related items and the footer.

Rules for the text: no link to this repository, its records, ADRs or planning files, and no local path, user name or
token (per threat T-261213-prv-04); at most one pointer to code (one permalink, by preference to `classifyAutoSection`
on the #7103 head or to the marker writer on `next`); the analysis, the prior art, the probe details and the other five
questions stay in the record. Before handing over, answer the six questions of the skill's "Check before showing a
draft" on the text and fix every no. Do not review the text with other agents, do not run Codex, do not show it to the
author and run no `gh` command in this task: nothing is posted (per threat T-261213-prv-03).

Part B, close the todo: from the worktree root run `gsd_run query todo complete
2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md`, then add with the Edit tool an
`## Outcome (<the completed date>)` section at the end of the completed file. Its reader is the author, so its first
sentence answers the todo: which way of telling hand edits from GSD's output is unambiguous, and that it is recorded as
UP-0034 with an unpublished upstream text. Then, briefly: the A4 result on the build of `03712c37e`; the S1 to S3
results; the verdicts on the keep marker and the edit workflow; the venue and why; that the record has status `open`
because the lifecycle has no `draft` state; the upstream state that matters for the time of publication (#7103 and
#7107); and that nothing was published and the reviews, the repeated search and the author's approval are pending with
the orchestrator. Name the probe only as a scratch probe outside the tracked tree, never by a path. Leave
`.planning/STATE.md` to the orchestrator.

Part C, check and commit (per threat T-261213-prv-05): `mise x -- ./gradlew checkUpstreamRecords spotlessCheck
--console=plain` on the staged content (fix a formatting failure with `spotlessApply` and stage again); stage each path
with plain `git add`, the record, the completed todo and the removed pending path (this stages its removal; `git rm` is
not allowed on a file this task did not create); commit with plain `git commit` per the executor's task commit
protocol; confirm with `git show --name-status --no-renames --format= HEAD`. Run each git command on its own. After the
commit run `mise x -- scripts/lint.sh`; fix every failure at its cause (Vale, typos and the latin-script step read the
record) and commit the fix, never with a suppression or a baseline.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain</automated>
  </verify>
  <acceptance_criteria>
    - `grep -c '^## Upstream issue draft$' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` prints `1`; UP-0033 prints 1 [HEAD=error:2 EXPECT==1 @b2e82583].
    - `grep -c -E '^(Target|Title): ' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` prints `2`; UP-0033 prints 2 [HEAD=error:2 EXPECT==2 @b2e82583].
    - `grep -c '^````markdown$' docs/upstream/0034-gsd-claude-md-section-fingerprint.md` prints `1`, one verbatim block; UP-0033 prints 1 [HEAD=error:2 EXPECT==1 @b2e82583].
    - The text block is the output of `awk '/^````markdown$/{f=1;next} /^````$/{f=0} f' docs/upstream/0034-gsd-claude-md-section-fingerprint.md`. With the enhancement form, the block piped through `grep -c -E '^### (Pre-submission checklist|What existing feature or behavior does this improve\?|Current behavior|Proposed behavior|Reason and benefit|Scope of changes|Breaking changes|Alternatives considered|Area affected|Additional context)$'` prints `10`, or the number of fields of the live form when Task 2 found it changed, stated in the SUMMARY [HEAD=error:2 EXPECT==10 @b2e82583].
    - With the enhancement form, the first non-empty line under `### Current behavior`, taken from the block with `awk '/^### Current behavior$/{f=1;next} f&&NF{print;exit}'`, piped through `grep -c -E 'generate-claude-md|manually edited'` prints `1` [HEAD=error:2 EXPECT==1 @b2e82583].
    - The block without its `### ` label lines holds exactly one question mark: the block piped through `grep -v '^### ' | grep -o '?' | wc -l` prints `1` [HEAD=error:2 EXPECT==1 @b2e82583].
    - The block piped through `grep -c -F '_Prepared with an AI coding agent; I reviewed and approved the text before posting._'` prints `1`; UP-0033's block prints 1 [HEAD=error:2 EXPECT==1 @b2e82583].
    - The block piped through `grep -c -E 'UP-[0-9]{4}|ADR-[0-9]{4}|docs/upstream|docs/adr|\.planning/|axon5-dcb-courses|/Users/|gh[pousr]_[A-Za-z0-9]{20,}|github_pat_'` prints `0`, so it is self-contained and carries no token or local path; UP-0033's block prints 0 [HEAD=error:2 EXPECT==0 @b2e82583].
    - `test -e .planning/todos/pending/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md` finds no file, and `git cat-file -e HEAD:.planning/todos/pending/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md` exits 128 after the commit [HEAD=present EXPECT==absent @b2e82583].
    - `grep -c -E '^(status: completed|completed: .+|## Outcome \(.+\))$' .planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md` prints `3` [HEAD=error:2 EXPECT==3 @b2e82583].
    - `grep -c 'UP-0034' .planning/todos/completed/2026-12-13-research-an-unambiguous-way-to-edit-the-gsd-managed-claude-md.md` prints at least `1` [HEAD=error:2 EXPECT>=1 @b2e82583].
    - `git show --name-status --no-renames --format= HEAD` on the commit that closes the todo lists `D` for the pending path and `A` for the completed path; quote its output in the SUMMARY.
    - For the record and the completed todo: `grep -c -F "$HOME" <file>`, `grep -c -F "$(id -un)" <file>` and `grep -c -E '[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}' <file>` each print `0` [HEAD=error:2 EXPECT==0 @b2e82583].
    - The SUMMARY states the reader line and that the fresh-agent and Codex reviews (fact pass and reader pass), the repeated search and the author's approval are pending with the orchestrator; no `gh` command ran in this task.
    - `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` exits 0, and `mise x -- scripts/lint.sh` passes every step on the committed content.
  </acceptance_criteria>
  <done>UP-0034 carries the unpublished upstream text in one verbatim block that fills the live form, enters through what a user sees and asks one question; the todo is closed with an outcome and its removal from pending is in the commit; spotless, checkUpstreamRecords and lint pass; nothing went upstream, and the reviews and the approval are handed to the orchestrator.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| probe to the read-only worktree | The probe loads built code and runs git and the GSD CLI of a worktree that belongs to the upstream clone; nothing may be written there |
| GSD CLI to the file system | `generate-claude-md` writes an instruction file relative to its working directory; it must reach only the scratch projects |
| session to GitHub | The reads cross to open-gsd/gsd-core; any write there is a publication that needs the author's approval (UPS-03) |
| record and todo to the public repository | The text of the record, the upstream text and the outcome become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261213-prv-01 | Tampering | the worktree at `03712c37e` | high | mitigate | Only `require` of its built files and git with `--no-optional-locks` (`rev-parse`, `show`, `grep`, `status`); no build, checkout or install; `run.sh` compares the porcelain status with untracked files before and after and exits 2 on a change |
| T-261213-prv-02 | Tampering | the CLI scenario of `run.sh` | high | mitigate | Each case in its own `mktemp -d` directory outside any git repository, every node call from the case's `proj/` under `env -i` with `PATH`, `HOME` and `TMPDIR` only, `HOME` and `TMPDIR` inside the case; `path_inside` checks every `claude_md_path`; Task 1 asserts a clean worktree status and an unchanged `.claude/CLAUDE.md` |
| T-261213-prv-03 | Elevation of privilege | the upstream reads and the upstream text | high | mitigate | `gh api --method GET` and `curl --get` only, in Task 2 alone; no `gh issue`, `gh pr`, `gh api graphql`, comment, reaction, label or any POST, PATCH or PUT; the text exists only in the record with status `open`, and goes upstream only after the orchestrator's reviews and the author's approval |
| T-261213-prv-04 | Information disclosure | record, upstream text and todo outcome | medium | mitigate | No tokens, absolute local paths (the worktree and scratch paths included), local user name or e-mail address; the build is named by commit only; acceptance greps for `$HOME`, `$(id -un)`, an e-mail pattern and, in the block, local paths and GitHub token prefixes return 0 |
| T-261213-prv-05 | Repudiation | the commit that closes the todo | medium | mitigate | The removal of the pending todo is staged with `git add` and committed with plain git, not through `query commit --files` (UP-0033); `git show --name-status --no-renames` must list `D` for it |
| T-261213-prv-06 | Spoofing | the build the probe loads | medium | mitigate | `run.sh` checks the worktree HEAD against the full SHA and proves every built module of a non-declaration `src/*.cts` equal to `ts.transpileModule` of the ref's source with the worktree's own TypeScript and `tsconfig.build.json`, and stops on any difference or missing file instead of rebuilding |
| T-261213-prv-SC | Tampering | npm/pip/cargo installs | low | accept | This plan installs no package; it uses the installed node, git, mise and the worktree's existing `node_modules` read-only |
</threat_model>

<verification>
- `bash build/261213-prv-probe/run.sh /Users/afanasyev/.cache/gsd-7040/merge` exits 0, proves the build equal to the
  ref, and prints the A4 lines, the three marker probes, the three CLI cases and `WORKTREE-STATUS unchanged`; the
  SUMMARY carries the output.
- `git status --porcelain` in the worktree is clean after Task 1, and `.claude/CLAUDE.md` is unchanged.
- `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` exits 0 after Task 2 and after Task 3.
- `mise x -- scripts/lint.sh` passes every step on the committed content.
- `git show --name-status --no-renames --format= HEAD` of the closing commit lists `D` for the pending todo and `A` for
  the completed todo.
- The SUMMARY lists every `gh` and `curl` command with its method (GET only) and states that nothing was published.
</verification>

<success_criteria>
- Research assumption A4 is decided on a build proven equal to `03712c37e`, with the research points and the boundaries.
- A user-visible scenario through `gsd-tools generate-claude-md` of that build shows both faces of the problem that the
  upstream text opens with.
- UP-0034 exists with status `open`, the evidence, the recommendation (fingerprint written verbatim after one
  normalization; keep marker as an optional addition; edit workflow as documentation), the six questions, and an
  unpublished upstream text for the venue that the live reads support, which asks one question.
- The todo is closed under `.planning/todos/completed/` with an outcome, and its removal from `pending/` is in the commit.
- Nothing was published upstream.
</success_criteria>

<output>
Create `.planning/quick/261213-prv-research-an-unambiguous-way-to-edit-the-/261213-prv-SUMMARY.md` when done. It carries
the probe output, the A4 verdict with the boundaries, the entry points found at the ref, the live upstream reads and
searches (date, command, result, every one with GET), the venue and why, the paths created or removed, the quoted
name-status of the closing commit, the reader line of the upstream text, and the hand-over: the fresh-agent and Codex
reviews (fact pass and reader pass), the repeated search and the author's approval are pending with the orchestrator.
</output>
