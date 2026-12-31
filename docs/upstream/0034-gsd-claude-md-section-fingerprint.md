---
id: "UP-0034"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7206", "https://github.com/open-gsd/gsd-core/issues/7219"]
reported: "2026-12-13"
updated: "2026-12-31"
---

# UP-0034: `generate-claude-md` keeps no record of what it wrote, so `--auto` has to guess which managed sections a person edited

## Symptom

`gsd-tools generate-claude-md --auto` is meant to leave the sections of `.claude/CLAUDE.md` that a person edited and to
regenerate the others. GSD stores nothing about what it wrote last time, so `--auto` predicts what a write would leave
on disk for the text it generates now and compares that with the section. Two faces of that guess reach a user.

- A section that nobody edited is reported as `Skipped (manually edited)` and left as it is. In the scenario S1 below, a
  source document (`.planning/codebase/CONVENTIONS.md`) gets a new bullet after the last write, and `--auto` answers
  `Generated 3/6 sections. Fallback: project, skills. Skipped (manually edited): conventions.` The conventions section
  was never touched, and its text is now stale.
- A hand edit inside a managed section is lost on a plain run (S2), while `--auto` keeps it and gives the same message
  as for the unedited section (S3). The message does not tell the two cases apart.

A user reaches `generate-claude-md` and `--auto` through the CLI (`gsd-tools generate-claude-md`) and through the
`new-project` workflow, which runs `gsd_run query generate-claude-md --output "$INSTRUCTION_FILE"` without `--auto`
(`gsd-core/workflows/new-project.md` line 1163). At `03712c37e`, the head of
[open-gsd/gsd-core#7103](https://github.com/open-gsd/gsd-core/pull/7103), that is the only workflow, command or agent
file that names the command, and none of them passes `--auto`. This is about to change: the maintainer ruling on
[#7107](https://github.com/open-gsd/gsd-core/issues/7107) of 2026-12-12 ([UP-0027](0027-gsd-map-codebase-claude-md-not-refreshed.md))
adds an offer at the end of `/gsd-map-codebase` to run `--auto` when a section still holds fallback text and the user
agrees, and "hand-edited sections stay untouched" is part of that ruling. A wrong answer of `--auto` then reaches users
who never run it by hand.

Why the question comes up now: every review round of #7103 (the fix of
[#7040](https://github.com/open-gsd/gsd-core/issues/7040), recorded in
[UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)) found a new case where the prediction and the real write
disagree, and three open bugs will change the text or the normalizer that the prediction depends on:
[#7037](https://github.com/open-gsd/gsd-core/issues/7037) (link imports, [UP-0022](0022-gsd-claude-md-link-mode-relative-imports.md)),
[#7038](https://github.com/open-gsd/gsd-core/issues/7038) (embed drops content,
[UP-0023](0023-gsd-claude-md-embed-mode-drops-content.md)) and
[#7119](https://github.com/open-gsd/gsd-core/issues/7119) (fenced blocks,
[UP-0028](0028-gsd-markdown-write-changes-fenced-blocks.md)).

Impact on this repository: `.claude/CLAUDE.md` holds its hand-written text outside every managed section. The file
starts with the project start marker, so nothing sits above it. The paragraph "No deviation from GSD" sits between the
workflow end marker and the profile section, and the sections from "Decision Precedence" to "Working Rules" follow the
profile end marker. By the author's decision of 2026-12-13 ([ADR-0028](../adr/0028-generated-claude-md-sections.md))
every managed section is kept exactly as `generate-claude-md` writes it, and the `claude-md` lint step and an edit hook
enforce that, so the question this record asks does not arise in this repository and the record changes nothing in the
file. The product `gsd` has no pinned key that the dependency-update advisory compares, so the advisory never
shows this record.

## Minimal reproduction

Run on 2026-12-13 with the built `gsd-core/bin/gsd-tools.cjs` of a build of `03712c37e` in a local worktree of the
upstream clone, and with nothing else of GSD installed. Each case ran in a fresh `mktemp -d` directory outside any git
repository, with `env -i` and only `PATH`, `HOME` and `TMPDIR` set, the last two inside the case directory, and with no
`.planning/config.json`. Paths below are relative to the project directory.

Fixture, three files under `.planning/codebase/`, each a `#` heading, a `##` heading and one bullet:

```text
STACK.md          # Technology Stack / ## Languages / - Kotlin 2.4
CONVENTIONS.md    # Conventions / ## Naming / - Classes use PascalCase.
ARCHITECTURE.md   # Architecture / ## Layers / - Hexagonal.
```

The first run is `node <build>/gsd-core/bin/gsd-tools.cjs generate-claude-md`. It creates `.claude/CLAUDE.md` with the
generated sections `stack`, `conventions`, `architecture` and `workflow`, and the fallback text for `project` and
`skills`. The three cases continue from there:

1. S1, the source changes after the last write. Append the line `- Extra bullet appended later.` to
   `.planning/codebase/CONVENTIONS.md`, then run `generate-claude-md --auto`. The message is
   `Generated 3/6 sections. Fallback: project, skills. Skipped (manually edited): conventions.`, with
   `sections_skipped: ["conventions"]`. Nobody edited the section.
2. S2, a hand edit lost. Add the line `- hand edit` inside the conventions section of `.claude/CLAUDE.md`, right before
   `<!-- GSD:conventions-end -->`, then run `generate-claude-md` without `--auto`. The message is
   `Generated 4/6 sections. Fallback: project, skills.`, there is no skipped section, and `- hand edit` is gone from the
   file.
3. S3, the control. The same edit, then `generate-claude-md --auto`. The message is
   `Generated 3/6 sections. Fallback: project, skills. Skipped (manually edited): conventions.`, the file still holds
   `- hand edit`, and the message is word for word the one of S1.

The `claude_md_path` of every answer lay inside its case directory.

### The re-spacing probe (research assumption A4)

The question behind the probe: if GSD hashes a section from normalized text and then hands the document to the write,
which normalizes again, can the second normalization change bytes that the hash covers, or hand text outside the
markers?

How the build was tied to the ref: the worktree's `HEAD` was `03712c37ea9824d5cc0677c5a31bb6621d4ff6ae`, and its
`gsd-core/bin/lib/*.cjs` files are build output that git ignores. For all 298 non-declaration `src/**/*.cts` files at that ref
(subdirectories included), `ts.transpileModule` with the compiler options that `tsconfig.build.json` yields, run with
the worktree's own TypeScript 6.0.3, gave text equal to the built file: 298 equal, 0 different, 0 missing, among them
`shell-command-projection`, `markdown-line-diff` and `profile-output`. Nothing was built, checked out or written in the
worktree, and its `git status --porcelain --untracked-files=all` was identical before and after the run.

The probe calls only `normalizeContent('CLAUDE.md', …)` of that build, so nothing touches disk.

- Hand text outside the markers whose spacing a whole-document normalization would change: a `#` heading followed
  directly by a paragraph line, a `##` heading followed directly by a two-item list, and a closing paragraph.
- The prior, standing for the file on disk: that hand text, an empty line, then a `stack` section with the markers that
  `buildSection` writes, holding `## Technology Stack`, an empty line and one bullet.
- The document for N pairs: the same text and markers, the section body holding `## Technology Stack`, an empty line and
  N raw pairs, each a `## H<i>` line directly followed by a `- b<i>` line, joined by single newlines as the generators
  return them.
- Pass 1 is `normalizeContent` of the document with that prior. Pass 2 is `normalizeContent` of pass 1 with the same
  prior, which is what `platformWriteSync` would do to a stamped document written without `verbatim` over the same
  file.

Result:

```text
A4 n=20  pass1_keeps_hand=true pass2_changed=false pass2_keeps_hand=true
A4 n=120 pass1_keeps_hand=true pass2_changed=true  pass2_keeps_hand=false
A4-BOUNDARY pass2_first_change=101 pass1_first_rewrite=200 max_scoped_edit_distance=400
```

So the hazard of the research is real on the ref. With 20 pairs the second pass changes nothing. With 120 pairs the first
pass stays scoped and keeps the hand spacing, and the second pass takes the whole-document path and re-spaces the hand
text. Over a sweep from 1 to 300 pairs, the second pass first changes the document at 101 pairs and the first pass first
re-spaces the hand text at 200 pairs. The raw document has two lines per pair and the normalized one four, so the second
pass crosses the limit of 400 changed lines (`MAX_SCOPED_EDIT_DISTANCE`) at half the size.

Three more probes, with the same prior:

```text
MARKER changed_with_prior=false changed_without_prior=true
CRLF normalizes_back=false
VERBATIM unchanged=true
CONTROL regular_hand marker_changed_without_prior=false crlf_normalizes_back=true
```

- `MARKER`: a start marker with an added attribute `sha256:` of 16 hex characters after `source:`, in the normalized
  20-pair document, is left alone when normalized with the prior.
- Without a prior the same document changed, and so did the CRLF copy. That is not the attribute and not the CRLF
  conversion. With no prior the normalizer re-spaces the whole document, and the hand text of this probe has irregular
  spacing. The `CONTROL` line repeats both probes with hand text that is already in canonical spacing, and then neither
  the attribute nor the CRLF copy changes anything. The research recorded the two probes as unchanged because it ran
  them on a regular document.
- `VERBATIM`: `normalizeContent` with `verbatim: true` returns the 120-pair document unchanged, prior or not.

## Root cause

### How `--auto` decides today

At `03712c37e`, `src/profile-output.cts`:

- `buildSection` (lines 345 to 351) writes `<!-- GSD:<name>-start source:<file> -->`, the body and
  `<!-- GSD:<name>-end -->`. Every reader finds a marker by the prefix `<!-- GSD:<name>-start` and the first `-->`
  after it (`extractSectionContent` 334 to 343, `updateSection` 353 to 364), so an attribute added after `source:` is
  read by this code and by older releases. The managed sections are `project`, `stack`, `conventions`,
  `architecture`, `skills` and `workflow` (line 1237). The profile section has bare markers and is outside `--auto`.
- `classifyAutoSection` (lines 381 to 419) answers `edited`, `replace` or `current`. It builds the section as the write
  would leave it, by normalizing the whole document through `normalizeContent(outputPath, document, { prior })` with the
  prior of `markdownWritePrior(outputPath)` (line 1366), and compares that with the body generated now and with the
  fallback body of the current runtime. Its comments name the cases it keeps as written only.
- GSD stores no record of what it wrote. The limits that #7103 documents follow from that: the fallback text of an older
  release or another runtime, a source document that changed after the last write, and the effects of the 400-line scope
  and of the 2 MiB bound on the prior.
- There is no opt-out. A section whose markers a person removed is appended again at the end of the file while another
  GSD marker remains (lines 1402 to 1405 and `updateSection`); with none left, the #1098 guard skips the file unless
  `--force` is given.
- Of the six generators, four are lossy filters of a source document (`project` keeps a subset of
  `.planning/PROJECT.md`; `stack`, `conventions` and `architecture` keep the headings, bullets and table rows of their
  documents), `skills` builds a table from `SKILL.md` front matter, and `workflow` is a constant of the code.

`src/shell-command-projection.cts`: `normalizeContent` (line 1537) returns the content unchanged when
`opts.verbatim === true` (line 1539), `MAX_PRIOR_BYTES` is 2 MiB (line 1646), and `markdownWritePrior` is at line 1687.
`src/markdown-line-diff.cts` line 19: `MAX_SCOPED_EDIT_DISTANCE = 400`. `classifyAutoSection` exists only on the head of
#7103: a read of `src/profile-output.cts` at the tag v1.25.0 finds `detectManualEdit` and no `classifyAutoSection`, and so
does `next`. The marker writer is the same on `next`
([`buildSection` at `f39554d`](https://github.com/open-gsd/gsd-core/blob/f39554d356b04823d6f754248f26ed5648cab21d/src/profile-output.cts#L345-L351)).

### The three ideas

1. A fingerprint of the persisted section in its start marker. After GSD assembles the document and normalizes it once,
   it hashes each managed section and adds the hash as an attribute of the start marker, for example
   `<!-- GSD:stack-start source:codebase/STACK.md sha256:3f2a9c1d4e5b6a70 -->`, then writes the result with
   `verbatim: true`. `--auto` compares the hash of the section on disk with the recorded one: equal means GSD wrote
   exactly these bytes and nobody changed them, different means edited. It detects any edit made outside GSD (an
   editor, Claude Code, another agent, a formatter), at the next run. Older releases read the marker by prefix, rewrite
   it without the attribute on their next write, and the section falls back to today's comparison. In link mode the
   section is a heading and an `@` import line, and the fingerprint covers the import line. Verdict: the mechanism that
   removes the guess.
2. An explicit keep marker that a person adds, for example a `keep` attribute in the start marker. `--auto` and the plain
   run skip the section before any comparison. It protects only a person who remembers it, so an unmarked edit is lost
   as today. It needs no migration and answers the missing opt-out. Verdict: a useful small addition to idea 1, not the
   mechanism. It adds a concept, so it would be a feature request.
3. A GSD workflow that routes an edit to the source of the section. For `stack`, `conventions` and `architecture` the
   generators are lossy filters, so there is no deterministic way back from the embedded text to the source line, and
   `workflow` has no user-owned source. It cannot see an edit made in an editor or by an agent's direct edit. The
   existing `hooks/gsd-workflow-guard.js` is advisory, off by default and Claude Code only, and the maintainers kept the
   rule that repository edits start from a GSD command flat
   ([`.out-of-scope/claude-md-direct-edit-carve-out.md`](https://github.com/open-gsd/gsd-core/blob/next/.out-of-scope/claude-md-direct-edit-carve-out.md)).
   Verdict: a good practice to document ("put hand text outside the markers or in the source document"), not a detector.

### Prior art

Tools that must know whether generated text was edited keep a checksum in the generated region or outside the file. The
in-file form travels with the file through git, copies and CI. The outside form needs its sidecar committed with the
file, and `.claude/CLAUDE.md` may be committed while `.planning/` is not, depending on `commit_docs`.

| Tool                    | How it tells generated from hand-written                                                                    | Hash in the marker | State outside the file |
| ----------------------- | ----------------------------------------------------------------------------------------------------------- | ------------------ | ---------------------- |
| cog                     | `[[[end]]]` carries a checksum of the output, and cog stops to avoid overwriting edited output              | yes, end marker    | no                     |
| Go generated files      | the header `// Code generated … DO NOT EDIT.`, a convention for humans and tools                            | no                 | no                     |
| terraform-docs          | `BEGIN_TF_DOCS` and `END_TF_DOCS` comments, the region is replaced, manual changes in replace mode are lost | no                 | no                     |
| Ansible `blockinfile`   | `# {mark} ANSIBLE MANAGED BLOCK` markers, the module updates the block                                      | no                 | no                     |
| `Gazelle`               | a `# keep` comment on a rule, attribute or value, honored on every run                                      | n/a                | no                     |
| `dpkg` `conffiles`      | the md5sum of the shipped file in the `dpkg` database, compared on upgrade                                  | no                 | yes                    |
| Flyway `validate`       | a checksum per applied migration in the schema history table                                                | no                 | yes                    |
| Copier update           | regenerates the old template version and diffs it against the project; answers in `.copier-answers.yml`     | not documented     | yes                    |
| Yeoman                  | every write over an existing file goes through a conflict prompt                                            | no                 | no                     |
| GSD installer (in-repo) | a SHA-256 per installed file in `gsd-file-manifest.json`, modified files backed up to `gsd-local-patches/`  | n/a                | yes                    |

Sources, read for the research of 2026-12-13: the cog documentation (running cog, `-c`), `go help generate` on pkg.go.dev, the
terraform-docs output configuration page, the Ansible `blockinfile` module page, the Gazelle reference, the Debian wiki
page on `dpkg` `conffiles`, the Flyway `validate` documentation, the Copier updating page, the Yeoman file system page and
`bin/install.js` of GSD at the ref (the manifest and local-patches constants at lines 10700 to 10706, `saveLocalPatches` from line 11339). Not checked: `JHipster`, OpenAPI Generator,
`doctoc`, markdown-magic, migration checksums of Rails and Django, and agent-file tools beyond a search hit for OpenSpec.
Two cells rest on documentation that was not read in full (cog on output without a checksum, `dpkg` on a `conffile` without
a stored checksum), and the table does not rely on them.

### Recommendation

Propose idea 1 as an enhancement of existing behavior, in the narrow form below, and ask whether the maintainers want
ideas 2 and 3 at all.

- What the hash covers. The text between the `-->` that closes the start marker and the start of the end marker, as
  `extractSectionContent` returns it, in the canonical form of the #7103 contract: line endings, runs of empty lines and
  white space at the ends do not count, any other change does. The `source:` attribute is not hashed, because GSD
  refreshes it. Exact bytes instead would turn a blank line or a formatter pass into an edit.
- One explicit normalization, then a verbatim write. GSD normalizes the assembled document once (the call that
  `classifyAutoSection` already makes), computes and stamps the hashes from that text, and writes the result with
  `verbatim: true`. The reason is the A4 result above: with a large regenerated section, a second normalization on the
  write changes a document whose first pass kept the hand text, and it can re-space the hand text outside the markers
  after the hash was taken. The write then stores exactly the bytes that the hash describes.
- The stamping rule. A fingerprint means that GSD wrote exactly these bytes or verified them as its own. GSD stamps only
  the sections it replaced in this run and the sections that the legacy comparison judged unedited or current, and never
  a section classified as edited, because stamping would bless the edit and the next run would overwrite it. An edited
  section keeps its old marker and stays edited until a plain run regenerates it.
- Migration. A section without a fingerprint takes today's comparison unchanged, and the first write that classifies it
  as replace or current stamps it. Files written by 1.24 or earlier have none, so the benefit starts after one run of a
  release that stamps. Ordering matters: if the generator changes of #7037 and #7038 ship before any stamping run,
  sections written by the older generator mismatch the new body and read as edited, which is the case the triage of
  #7037 warns about.
- What it resolves and what it does not. It removes the guess for every stamped section: fallback text of an older
  release or another runtime, a source document changed after the last write, the 400-line and 2 MiB effects, and every
  later change of a generator or of the normalizer. It does not answer whether the generator's output changed since the
  last write; that still compares the body generated now with the section on disk. A second attribute holding a hash of
  the raw generated body would answer it without prediction, at the cost of a longer marker.
- The keep marker as an optional small addition: a feature request only if the maintainers want an opt-out, because
  removing the markers of one section today appends it again while another GSD marker remains.
- The edit workflow as documentation only: one sentence in `docs/CONFIGURATION.md` or the feature page that hand text
  belongs outside the markers or in the source document.
- Trade-offs. Gains: an exact, version-independent answer to "did a person change it". Costs: a longer marker line and
  one more diff line per regenerated section, a change in how `generate-claude-md` writes (the verbatim write), a benefit
  that lags the first stamping release, and a fingerprint that is tamper-evident but not tamper-proof (a person who edits
  the text and fixes the hash is, for the file, not an edit). Hazards: a formatter or pre-commit hook that rewrites
  `CLAUDE.md` turns its sections into "edited" until a plain run, which is why the canonical form matters, and a plain
  run still overwrites an edited section silently, as documented, unless the maintainers want a backup like
  `gsd-local-patches/` or a refusal like the one of #3689.

### Questions for the maintainers

1. Is a fingerprint attribute on the start marker acceptable, or does the project prefer state outside the file, such as
   a manifest like `gsd-file-manifest.json`? This is the one question the upstream text asks.
2. What counts as an edit: the #7103 contract (line endings, runs of empty lines and white space at the ends do not
   count), or any byte change? Does a Markdown formatter pass over `CLAUDE.md` count?
3. May the write for `CLAUDE.md` normalize once explicitly and then write verbatim, so that the hash is of the persisted
   bytes? Is there an existing seam that returns the persisted text of a write that the project would rather use?
4. Ordering: should the fingerprint ship before the generator changes of #7037 and #7038 and the normalizer change of
   #7119, so that files written in between are recognized as GSD's own? What should `--auto` do for a section without a
   fingerprint whose text matches no known body once generator output has changed?
5. Should a plain `generate-claude-md` keep overwriting an edited section silently, back it up, or refuse? Is a way to
   take over a section wanted, as a keep marker or otherwise?
6. Is "put hand text outside the markers or in the source document" the documented answer for hand edits, and should it
   be written down in `docs/CONFIGURATION.md` or the feature page whatever the mechanism?

### Relation to open work

The proposal builds on #7103 and replaces its prediction only for stamped sections, so it is proposed next to #7103, not
against it. #7103 is open, its head is `03712c37e`, its merge state is `blocked`, and its only review (CHANGES_REQUESTED
by the maintainer, 2026-12-10) is of an older head. #7037, #7038, #7040, #7107 and #7119 are open with `confirmed-bug`.
#6159 (link mode as the default for stack, conventions and architecture) is open with `approved-enhancement`, and its
text keeps `embed` available. The time of publication is the author's decision. The latest release is v1.25.0
(2026-12-12), and `governance/gsd-version` pins 1.24.0.

## Workaround

None, in code or in a marker. By the author's decision of 2026-12-13
([ADR-0028](../adr/0028-generated-claude-md-sections.md)) this repository keeps its hand text outside the managed
sections, as the Symptom section describes, and every managed section stays exactly as `generate-claude-md` writes it.
That is a project rule, not a workaround: it stays when GSD ships the fingerprint.

## Removal criteria

Not applicable while there is no workaround. The record moves to `reported` when the proposal is posted, with its link
and date, to `fixed-upstream` when a released GSD version records a baseline for its managed sections (the fingerprint
or another form that the maintainers choose) and `--auto` uses it, and to `wont-fix` if the maintainers decline.

## How to verify removal

On that release, rerun S1 to S3 of the reproduction: S1 regenerates the unedited section and reports no skipped
section, and S3 still keeps the hand edit. Then rerun the A4 construction through the CLI with a large regenerated
section (more than 100 heading-and-bullet pairs in a source document, hand text with irregular spacing around the
markers) and check that the fingerprint recorded in each start marker equals the hash of the section on disk, and that
the hand text is byte for byte what it was.

## Prior reports

The research of this task searched on 2026-12-13 with GET only: `gh search issues --include-prs` for `CLAUDE.md`,
`generate-claude-md`, `managed sections`, `claude-md`, `GSD markers`, `hand-edited`, `manually edited`, `checksum`,
`do not edit` and `claude_md_assembly`, and a read-only GraphQL `search` of Discussions for `CLAUDE.md`,
`generate-claude-md`, `managed section` and `hand edit`. No result proposed a hash, a keep marker or an edit workflow
for `CLAUDE.md`.

Repeated on 2026-12-13, all reads, `gh api --method GET` for the REST API and `curl --get` for the public Discussions
pages (REST has no endpoint for the discussion categories, and GraphQL needs POST). `search/issues` with
`q=repo:open-gsd/gsd-core <term>`, issues and pull requests in every state, the totals being token matches:

| Query                | Total | Related results                                                                                                 |
| -------------------- | ----- | --------------------------------------------------------------------------------------------------------------- |
| `fingerprint`        | 154   | none; the hits are the verification fingerprint (#5056 family, #4623, #4894) and a plan-checker fix             |
| `checksum`           | 25    | none; installer migration checksums (#670, #675) and a few unrelated items                                      |
| `sha256`             | 69    | #7107, which is about the refresh and proposes no hash; the rest is the verification digest and unrelated items |
| `"manually edited"`  | 5     | #7040, #7103, #7107                                                                                             |
| `hand-edited`        | 339   | #7103, #7040, #7107, #7037, #3689 and unrelated items                                                           |
| `"managed section"`  | 11    | #7103, #6159, #7040, #7037, #7107 and two Codex config items                                                    |
| `generate-claude-md` | 1702  | #7037, #7129, #7119, #6159, #7038, #7040, #7107, #7103                                                          |
| `"keep marker"`      | 45    | none; unrelated markers                                                                                         |
| `"do not edit"`      | 156   | #7107, #5036, #6159 and unrelated items                                                                         |

The Discussions search page (`discussions_q`) for `CLAUDE.md` listed three topics (2921, 5294, 2298), for
`generate-claude-md` six (2921, 2298, 742, 2937, 2749, 655) and for `fingerprint` one (2921), none about the ownership of
sections of `CLAUDE.md`. The Discussions categories are announcements, eos-registry, general, ideas, polls, q-a and
show-and-tell, and the repository has no `.github/DISCUSSION_TEMPLATE` (a 404), so no category has a form. The newest
activity in Ideas is dated 2026-10-14, and its latest topics (5385, 5264, 3837, 3759) show no comment.

Related items and how each differs:

- [#1098](https://github.com/open-gsd/gsd-core/issues/1098) (closed, fixed): a file without GSD markers is left alone
  unless `--force`. The only ownership decision so far; it does not decide anything about text inside the markers.
- [#3689](https://github.com/open-gsd/gsd-core/issues/3689) and
  [#3828](https://github.com/open-gsd/gsd-core/pull/3828) (merged 2026-08-24): a ledger write refuses when the rendered
  table disagrees with its JSON source. A precedent for refusing instead of overwriting a derived region.
- [#6159](https://github.com/open-gsd/gsd-core/issues/6159) (open, `approved-enhancement`): which text the generated
  file should hold. Makes link mode the common case; it does not touch the question of which sections a person edited.
- [#7037](https://github.com/open-gsd/gsd-core/issues/7037), [#7038](https://github.com/open-gsd/gsd-core/issues/7038)
  and [#7119](https://github.com/open-gsd/gsd-core/issues/7119): they change the generated text or the normalizer and
  so change what a prediction says; none records what was written.
- [#7040](https://github.com/open-gsd/gsd-core/issues/7040) and
  [#7103](https://github.com/open-gsd/gsd-core/pull/7103): the prediction that this record would replace for stamped
  sections.
- [#7107](https://github.com/open-gsd/gsd-core/issues/7107): offers `--auto` at the end of `/gsd-map-codebase` when fallback text remains.
- [#7129](https://github.com/open-gsd/gsd-core/issues/7129) (open): `generate-claude-md` with `--output` set to a FIFO;
  unrelated to the question.
- `.out-of-scope/claude-md-direct-edit-carve-out.md` (from #5036, 2026-09-27): the rule that repository edits start from a
  GSD command is deliberate. It concerns repository edits, not edits of `CLAUDE.md`.

Nothing was published: no issue, comment, reaction or label, and no `gh` command other than `gh api --method GET`. The
forms were read on 2026-12-13 from `next`: `enhancement.yml` (blob `436ee9b35919d1d9697b45e70134121c3c32ca98`, labels
`enhancement` and `needs-review`) and `feature_request.yml`, with `blank_issues_enabled: false` in `config.yml`.
CONTRIBUTING sends an improvement of existing behavior straight to the Enhancement form and waits for
`approved-enhancement`, and a feature needs `approved-feature` after "Discuss first". Five recent enhancement issues
(#7186, #7154, #7139, #7135, #7134) were labeled `approved-enhancement` within about an hour to three days.

The search ran again on 2026-12-26 before the code was written, with GET requests on `open-gsd/gsd-core`, issues and
pull requests in every state: `7206` found four that hold the number, and `fingerprint section` in titles found only
#7206. None is another request for the fingerprint, and there is no pull request for #7206.

## Contract

The contract of the change for open-gsd/gsd-core#7206, prepared by the session on 2026-12-27. The author confirms it together
with the pull request. Core is the behaviour of `next` at `c8727bc0c710ec4b194f6dbf1151afdfded70921`, which holds the fixes of #7040, #7107, #7119, #7129
and #7219.

- Promise: `generate-claude-md --auto` regenerates a managed section that GSD wrote, also after its source changed,
  and keeps one that somebody edited since.
- Differences from core:
  - The start marker of a managed section ends with ` sha256:` and 16 hexadecimal digits: the start of the SHA-256 of
    the text between the markers, with CRLF as LF, trimmed, and with runs of empty lines as one.
  - Under `--auto`, a section whose text matches its fingerprint is regenerated. One whose text differs is kept,
    marker included, and listed in `sections_skipped`.
  - A section that core judges unedited and that has no fingerprint gets one. A skipped section never gets one.
  - Every run changes only what it regenerates. When it appends a section that the file does not have, it also trims
    white space at the end of the file, as core does. Core can change blank lines in the whole file, and it turns CRLF
    into LF.
- Boundary: everything else behaves as core. A section without a fingerprint in exactly that form is compared as
  today. A section gets a fingerprint only when the file holds one start marker of it and then one end marker. A run
  without `--auto` regenerates every section, and the profile section has no fingerprint. The row `claude_md_path` of
  `docs/CONFIGURATION.md` says so, except for the profile section, with commit `b38f76dc7e`.
- Marker text in a source: a regenerated section goes into the file after all sections are decided, so marker text that
  it brings in never changes what the same run replaces elsewhere. Core can delete the text between two sections there.
  From the next run on, the file holds that marker twice, and `--auto` compares the section it names as core does.
- Without a fingerprint a section that holds exactly the text GSD would write now counts as unedited. Core also needs
  the spacing to fit the text around the section, so it lists a section that somebody put into a code fence.
- Rejections: none. A mismatch is reported the way core reports an edit.
- Exception, beyond the approved text. The issue says that a section is kept and listed when its text differs from its
  fingerprint. When the section holds exactly the text GSD would write now, the change does not list it and corrects its
  fingerprint instead. What does not count for a fingerprint (line endings, runs of empty lines, white space at both
  ends) does not count here either; every other blank line does. The session recommended the exception, the author
  accepted that on 2026-12-26, and the comment of that day asks the maintainer for it. A merge needs it, as the next
  point shows.
- Limit in merges: when two branches regenerate the same section with different results, both change its fingerprint, and `git merge` reports
  a conflict on the start marker. In core the same merge is clean when the changed lines of the text do not overlap. The
  person who resolves it keeps either marker line, which fits the text of one branch and not the merged text, and then
  runs `--auto`, which corrects the fingerprint. The source documents have to be merged too. When they are not, for
  example because `.planning/` is ignored, `--auto` lists the section, as core does. It also lists it when the merged
  text differs from the generated one, even by a blank line only.
- Other limits: a section that core already skips has no fingerprint while `--auto` skips it, and a run without `--auto` adds one; with a
  fingerprint, a blank line that a person or a formatter added or removed counts as an edit, where core ignores some of
  them; on a file of an earlier version the first `--auto` adds fingerprints and keeps the text, except where it is a
  text that GSD has replaced since, such as the fallback text of a source that exists by now or the workflow section of
  v1.25.0, which it regenerates, as core does; one of the first runs can change blank lines, because it writes the
  sections with the spacing of today; and in a team that mixes releases an
  older one, v1.26.0 of 2026-12-26 included, drops fingerprints, and can report an unedited section as edited when a
  source holds an unclosed code fence. It loses no text. The issue names these limits, except the changed blank
  lines and the unclosed code fence. A marker quoted in front of its section can be taken
  for the real one, as core does, so a run without `--auto` can delete or repeat the text between the two.
- The fingerprint finds accidental edits. It does not protect against somebody who edits the text and writes the
  matching hash into the marker.
- Out of scope, by the ruling of 2026-12-15: keeping an edited section on a run without `--auto`.
- Open with the maintainer: the exception. The comment of 2026-12-26 on #7206 asks for it and names the merge
  conflict, which the issue does not mention. The pull request waits for the answer.

## Local CodeRabbit review

Three runs on 2026-12-27 against the base `c8727bc0c710ec4b194f6dbf1151afdfded70921` of open-gsd/gsd-core. The CLI said that the
repository is not connected to an organization of the account and used the free allowance. It reviewed 8 files each time.

| Run | CLI          | Head         | Findings        |
| --- | ------------ | ------------ | --------------- |
| 1   | 1.0.0        | `137e37bf2`  | none            |
| 2   | 1.20261221.1 | `a2b629c2cf` | two, both minor |
| 3   | 1.0.0        | `b38f76dc7e` | no new ones     |

The CLI had replaced itself with 1.20261221.1 during the first run. The second run started without the check of the
version, which is why it ran on a release other than the pin. The pin was installed again before and after the third run.

| Finding of run 2                                                                                               | Inside contract? | Disposition                                                                                                                                                                          |
| -------------------------------------------------------------------------------------------------------------- | ---------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| After a merge, keeping either marker line does not always let `--auto` recover                                 | yes              | Fixed in `b38f76dc7e`: the documentation, the changeset and the body name the run without `--auto` for a section that is still listed                                                |
| A source that starts with the fallback sentence of its section and then holds its end marker grows on each run | no               | Kept. Core does the same without `--auto`, and with it when the source document appears later. With any other text before the marker the second `--auto` keeps and lists the section |

## Upstream issue draft

Target: `open-gsd/gsd-core`, created with `gh issue create`, the body writing out the fields of the Enhancement Proposal
form (`.github/ISSUE_TEMPLATE/enhancement.yml`, blob `436ee9b35919d1d9697b45e70134121c3c32ca98` on `next`) as `### <label>`
sections, in the form's order. The labels `enhancement` and `needs-review` come from the form and are left to the
maintainers. Why this venue, from the reads of 2026-12-13: CONTRIBUTING sends an improvement of existing behavior
straight to this form and answers it with `approved-enhancement` or a close, blank issues are off, and the latest topics
of the Ideas category have no comment while five recent enhancement issues were approved within about an hour to three
days. The fingerprint changes how `--auto` decides and not what a user runs, so it fits the form's first checkbox; the
keep marker and the workflow are features and appear in the text only as alternatives.

Review round 1 (fact pass and reader pass by a fresh agent and by Codex) changed the
text: the #7107 ruling offers `--auto` only when a section still holds fallback text, so it is not a routine step; a
section already skipped by today's comparison stays unstamped after an upgrade; the write must keep skipped sections
byte for byte, because a large regenerated sibling can re-space the whole document (Codex reproduced that on the build of
`03712c37e`); a section is left alone only when its `source:` value is current too; an unrecognized fingerprint or
unpaired markers fall back to today's comparison; the stricter answer for a removed write-added blank line and the
one-time false edit in teams that mix releases are named as limits; removing the markers of one section re-appends it
only while another GSD marker remains, so that argument was dropped; and the idea was already mentioned in the reply on
#7103, which the text now says. Review round 2 (Codex fact and reader passes and a fresh reader pass; the fresh fact
pass was cut off by a network failure and reran) changed it again: a fingerprint is written and read only for one
ordered marker pair, because today a missing end marker makes `--auto` append a second section (Codex reproduced that),
and marker text inside a source must not shorten the span; the write carries skipped and untouched sections into the
file unchanged and normalizes only what it regenerates; an unstamped section judged unedited gets only a marker change;
the 400 limit is an edit distance and the 2 MiB bound applies to the existing file; the #7107 offer needs fallback text
for a section whose map document exists and the user's consent; a mixed-release false edit lasts until a plain run;
and the #7037 triage concerns the old import line. The rerun fresh fact pass added that the write must also keep the
text outside the markers unchanged (one normalization already re-spaces it from 200 regenerated pairs, and always above
2 MiB), that the #7107 offer is planned and not yet added, that the stricter answer also covers blank-line-only changes
above 2 MiB, and that a run without `--auto` still regenerates every section. A repeated search on 2026-12-13 found no
proposal of a fingerprint; #6104 generates a region in GSD's own files with a parity check, not in a user's
`CLAUDE.md`. By the stopping rule of two rounds, the text goes to the author next.

Publication on 2026-12-13, approved by the author: the text below was posted as
[open-gsd/gsd-core#7206](https://github.com/open-gsd/gsd-core/issues/7206) at 13:22:43Z with `gh issue create`, and its
body read back equal to the approved text. A bot labeled it `needs-triage`. Next step: wait for the maintainers' answer
to the question in the start marker or a manifest; a pull request waits for `approved-enhancement`. The record stays
`reported` until a released GSD version contains a change.

Comment of 2026-12-13, approved by the author: a comment was posted on the issue at 13:39:26Z
([comment](https://github.com/open-gsd/gsd-core/issues/7206#issuecomment-7673320869)), and its body read back equal to
the approved text, which follows. It adds a gap that the fingerprint alone does not close: nothing tells an agent or a
person where their own text belongs in `CLAUDE.md`, and nothing tells them when text put inside a managed section will
be lost or will freeze that section. It tells the case of this repository. The spike and sketch wrap-up steps ask the
agent to add a routing line for the new findings skill and do not say where. The lines went inside the Project Skills
section (commit 9ae2d94b for the spike findings, 5d73cf95 for the vendored DCB skill, d1cfa670 for
`verify-touched-modules`), `--auto` then kept the section as edited, so new skills never appeared in it, and commit
11dce00 regenerated it on 2026-12-05, which replaced the hand-written descriptions with the generated table. The comment
proposes two changes: tell the agent in advance where project rules belong, and tell the user when a section is kept or
lost, after the precedent of #3689. It asks whether the second change belongs in the pull request of the fingerprint or
in a separate proposal, and offers to report the first as a bug of the wrap-up steps. Next step: wait for the
maintainers' answer to both questions.

<!-- prettier-ignore -->
````markdown
A related gap that the fingerprint alone does not close: nothing tells an agent or a person where their own text belongs in `CLAUDE.md`, and nothing tells them when text they put inside a managed section will be lost or will freeze that section.

It happened in my own project. The spike wrap-up workflow (`/gsd-spike --wrap-up`, step `update_claude_md`; the sketch wrap-up has the same step) asks the agent to add a routing line, a line that points to the new findings skill, to the project's `CLAUDE.md`, and it does not say where. The agent put it inside the skills section, between the `GSD:skills` markers, and later lines for other skills followed. From then on `--auto` kept that section as `Skipped (manually edited)`, so new skills never appeared in it, and the message did not say why or what to do. We found the cause ourselves and regenerated the section by hand, which replaced the hand-written descriptions with the generated table.

Two changes around the fingerprint would close this:

- Tell the agent in advance. The text GSD generates into `CLAUDE.md` could say that the content between `GSD:` markers is generated, and that project rules go outside the markers or into the section's source (for the skills table, the `description` in each `SKILL.md`). The wrap-up steps could say the same about their routing line.
- Tell the user when it happens. For a section with a recognized fingerprint that differs from what GSD last wrote, a run without `--auto` would keep the section instead of replacing it, name it, and give that same advice, with an explicit option to regenerate it anyway. The `--auto` skip message would give the same advice. #3689 took this approach for the generated table of `.planning/WINDOWS.md`: the write checks for hand edits first and refuses instead of reporting the loss afterwards.

Sections without a recognized fingerprint would keep today's behavior.

Would you want the second change in the same pull request as the fingerprint, or as a separate proposal once this one is settled? The first change does not depend on the fingerprint, and I can report it separately as a bug of the wrap-up steps.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Maintainer ruling of 2026-12-15 ([comment](https://github.com/open-gsd/gsd-core/issues/7206#issuecomment-7752191057),
trek-e, 22:38:30Z; the issue is labeled `approved-enhancement`): the proposal is approved with the fingerprint in the
section's start marker, because the record travels with `CLAUDE.md` through git and team checkouts while the installer's
file manifest is a per-install record. Both follow-up changes of the comment are separate proposals: keeping a section
whose fingerprint does not match on a run without `--auto`, with an offer to regenerate it, is its own enhancement, filed
once the fingerprint is settled; guidance on where project text belongs, including the spike and sketch wrap-up steps,
goes in its own issue. The fingerprint builds on the fix of #7040 (pull request #7103) and lands after it.

Follow-up issue of 2026-12-16, approved by the author: the guidance asked for in the ruling was posted as
[open-gsd/gsd-core#7219](https://github.com/open-gsd/gsd-core/issues/7219) at 01:50:09Z with `gh issue create`, in the
fields of the Bug Report form, and its body read back equal to the approved text, which follows. It went through two
review rounds (fact and reader passes by a fresh agent and by Codex). Round 1 isolated the routing line in the
reproduction, because a new skill alone already makes `--auto` skip the section, and added the required form fields.
Round 2 narrowed the effect of the line to what it causes itself (`--auto` reports the section as edited with no source
change, and a run without `--auto` drops the line), tied the mode of the proposed wrap-up run to #7206, and said what the
step does when the user declines adding GSD sections to a hand-written `CLAUDE.md`. On the author's direction the
expected behavior routes the findings skill through `generate-claude-md` instead of a hand-written line, with no
separate section and no fallback to a line outside the markers. Next step: the pull request of the fingerprint after
#7103 merges; the keep-on-mismatch proposal after the fingerprint is settled; wait for the triage of #7219.

<!-- prettier-ignore -->
````markdown
Title: bug(spike-wrap-up, sketch-wrap-up): the hand-written routing line for the findings skill can land inside the generated skills section of `CLAUDE.md`

### Pre-submission checklist

- [x] I have searched existing issues and this bug has not already been reported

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

Updated from a previous version

### What happened?

This is the separate issue asked for in the [ruling on #7206](https://github.com/open-gsd/gsd-core/issues/7206#issuecomment-7752191057): where project text belongs in `CLAUDE.md`, including the spike and sketch wrap-up steps.

`/gsd-spike --wrap-up` asks the agent to add a routing line for the new findings skill (`spike-findings-<project>`) to the project's `CLAUDE.md` (step `update_claude_md` of `spike-wrap-up.md`), and it does not say where. `/gsd-sketch --wrap-up` has the same step for `sketch-findings-<project>`. In my project `.claude/CLAUDE.md` is written by `generate-claude-md`, and the agent put the line inside the generated Project Skills section, between the `GSD:skills` markers. There it breaks either way: `generate-claude-md --auto` then reports the section as manually edited even when no skill changed, and a run without `--auto` regenerates the section and drops the line without a word.

The generated text does not say that the content between `GSD:` markers is generated, except in the Developer Profile placeholder ("do not edit manually"), so neither an agent nor a person can tell where their own text belongs.

### What did you expect?

That the wrap-up steps put the findings skill into `CLAUDE.md` through `generate-claude-md` instead of writing a line by hand. The skill would then appear in the generated skills table with the `description` the wrap-up already writes into its `SKILL.md`, which says what the skill is for. Which mode the step should run depends on #7206: today `--auto` would skip the skills section as edited as soon as the new skill changes the table, and a plain run regenerates all six generated sections.

When `CLAUDE.md` has no GSD sections yet, `generate-claude-md` leaves the file alone unless it gets `--force`, which adds the GSD sections after the existing text. A project with a hand-written `CLAUDE.md` would then get nothing, so the step would ask the user first, and on a no it would name the skill in its summary instead of writing a line.

And that the generated `CLAUDE.md` says once that the content between the `GSD:` markers is generated and that project text goes outside them.

### Steps to reproduce

1. In a fresh project, put `# Demo` in `.planning/PROJECT.md` and create `.claude/skills/spike-findings-demo/SKILL.md` with the front matter `name: spike-findings-demo` and `description: Spike findings for demo.`. Run `gsd-tools generate-claude-md --output .claude/CLAUDE.md`. The Project Skills table lists `spike-findings-demo`.
2. Insert the routing line of `spike-wrap-up.md` just before `<!-- GSD:skills-end -->`, where it landed in my project:
   ``- **Spike findings for demo** (implementation patterns, constraints, gotchas) → `Skill("spike-findings-demo")` ``
3. Run `gsd-tools generate-claude-md --output .claude/CLAUDE.md --auto`. Without step 2 this run reports no skipped section; with it, the output below.
4. Run `gsd-tools generate-claude-md --output .claude/CLAUDE.md` without `--auto`. The table is regenerated and the routing line is gone.

### Error output / logs

"message": "Generated 2/6 sections. Fallback: stack, conventions, architecture. Skipped (manually edited): skills."

### How often does this happen?

Every time (100% reproducible)

### Impact

Moderate — Feature is broken but I have a workaround

### Workaround (if any)

Move the routing line outside the `GSD:` markers and run `gsd-tools generate-claude-md --output .claude/CLAUDE.md` once without `--auto`. That run regenerates all six generated sections, so it also drops any other text inside their markers.

### Privacy Checklist

- [x] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

Title: enhancement(generate-claude-md): stamp a fingerprint on each managed section so `--auto` knows what was hand-edited

````markdown
### Pre-submission checklist

- [x] I have confirmed this improves existing behavior — it does not add a new command, workflow, or concept
- [x] I have searched existing issues and this enhancement has not already been proposed
- [x] I have read CONTRIBUTING.md and understand I must wait for `approved-enhancement` before writing any code
- [x] I can clearly describe the concrete benefit — not just "it would be nicer"

### What existing feature or behavior does this improve?

How `gsd-tools generate-claude-md --auto` decides that a person edited a managed section of `CLAUDE.md`, so that it keeps that section instead of regenerating it.

### Current behavior

`--auto` can report a section that nobody edited as `Skipped (manually edited)` and leave its old text in place. On a build of `03712c37e`, the head of #7103 (the open fix of #7040), in a fresh project whose `.planning/codebase/` holds `STACK.md`, `CONVENTIONS.md` and `ARCHITECTURE.md` with a heading, a subheading and one bullet each:

1. `gsd-tools generate-claude-md` writes the three sections.
2. I add a bullet to `.planning/codebase/CONVENTIONS.md`.
3. `gsd-tools generate-claude-md --auto` returns `sections_skipped: ["conventions"]` with the message `Generated 3/6 sections. Fallback: project, skills. Skipped (manually edited): conventions.`, and the conventions section keeps its old text, without the new bullet.

The section is skipped because GSD keeps no record of what it wrote. `--auto` can only compare the section on disk with the text it would generate now. After the source changed, the two differ, and that difference looks the same as a hand edit. A real hand edit gets the same answer: in a separate copy of the project where I added `- hand edit` to the conventions section, `--auto` kept it and printed the same message, and a run without `--auto` removed it. From the result alone, neither a person nor a workflow can tell a stale section from an edited one.

v1.25.0 compares the section with the generated text after trimming it and collapsing blank lines. #7103 also predicts how the write will space that text. The write normally re-spaces only the lines it changes, but it re-spaces the whole file when the change is larger than 400 lines of edit distance or when the existing file is over 2 MiB. #7103 documents what its prediction still misses: fallback text older than the one the current runtime writes, a source whose generated text changed (as above), and spacing that differs from what a write into today's file would produce, such as spacing an earlier write left.

Today a person runs `--auto` by hand. The ruling on #7107 plans an offer at the end of `/gsd-map-codebase`: when `CLAUDE.md` still holds fallback text for a section whose map document now exists, it asks the user whether to run `--auto`, so more users will meet this decision.

### Proposed behavior

GSD records what it wrote: each managed section it writes gets a fingerprint in its start marker, for example (the attribute name and the hash length are open):

```text
<!-- GSD:stack-start source:codebase/STACK.md sha256:3f2a9c1d4e5b6a70 -->
```

The fingerprint is a SHA-256 of the section text between the markers as written to disk, after converting CRLF to LF, trimming white space at both ends and collapsing runs of empty lines. Under `--auto`:

- The fingerprint matches: the section is as GSD wrote it, so GSD may regenerate it. It leaves the section alone when the text and the `source:` value it would write now are the same.
- The fingerprint differs: someone changed the section (a person, an editor, an agent or a formatter), so GSD keeps it and lists it in `sections_skipped` as today.
- No fingerprint, or one in a format GSD does not recognize: today's comparison, unchanged.

GSD writes and reads a fingerprint only for a section with exactly one start marker followed by one end marker, including when the source text itself contains marker text. Any other section behaves as today.

Three rules keep the fingerprint true to the file:

- GSD stamps a section when it writes it. A section without a fingerprint that today's comparison judges unedited gets one on its start marker, and its text stays as it is. A section skipped as edited is never stamped: that would make the edit look like GSD's text, and the next run would overwrite it.
- The write carries the text between the markers of every skipped section and every section it leaves alone, and the text outside the markers, into the file byte for byte, and normalizes only the sections it regenerates. Today a large regenerated section can make the write re-space the whole file, which also changes the spacing of a skipped section.
- The file is written as it was hashed, with the existing `verbatim: true` option of `platformWriteSync`, and not normalized a second time. On the #7103 build, normalizing an already normalized document again re-spaced hand-written text outside the markers.

Would you accept the fingerprint in the start marker, or would you rather keep that record outside the file, for example in a manifest like the installer's `gsd-file-manifest.json`?

### Reason and benefit

Why the current behavior is a problem: a stale section is reported as edited and keeps old text, with the same result as a section a person changed. Every change to the generated text or to the write can open a new case: the fixes of #7037, #7038 and #7119 would change one or the other, and the triage of #7037 already requires `--auto` to recognize the old import line that the fix replaces as generated text.

Concrete benefit: for a stamped section, "was it changed after GSD wrote it" no longer depends on predicting the generator or the write. Any change outside the stated white-space rules counts, whoever made it.

Limits:

- An existing file gains fingerprints only as GSD writes or recognizes its sections. A section that today's comparison already skips as edited stays unstamped until a run without `--auto` regenerates it.
- For a stamped section the answer can be stricter than #7103: removing a blank line that the write added between two lines counts as an edit, and so does a change only to blank lines in a file over 2 MiB.
- An older release that re-spaces the whole file can change a stamped section and leave its fingerprint. In a team that mixes releases, such a section then reads as edited until a run without `--auto` regenerates it.

### Scope of changes

Files modified:

- `src/profile-output.cts`: compute and stamp the fingerprint where sections are built, read it where `--auto` classifies a section (`classifyAutoSection` in #7103, `detectManualEdit` on `next`), and keep skipped and unchanged sections byte for byte in the assembled file.
- `src/shell-command-projection.cts`: only if the write needs a way to return the text it will persist.
- `tests/claude-md.test.cjs`: matching, differing, missing and unrecognized fingerprints; unpaired markers and marker text inside a source; a source switch with an unchanged body; a skipped section next to a large regenerated one.
- `docs/CONFIGURATION.md`: the marker attribute, and that hand-written text belongs outside the markers or in the source document.
- A changeset.

The change builds on #7103.

### Breaking changes

None for the CLI options and the JSON field names; the values change where a stamped section is now classified differently. The start marker of a section changes when GSD first stamps it and when GSD rewrites the section. Readers find a marker by the prefix `<!-- GSD:<name>-start`, so older releases read a stamped file. They drop the attribute when they replace a section and keep it on a section they skip.

### Alternatives considered

- The fingerprint outside the file, in a manifest. The markers stay as they are, but the manifest has to travel with the file wherever the check runs, and a manifest under `.planning/` can be missing from a checkout that has `.claude/CLAUDE.md`.
- A `keep` attribute that a person adds to a marker. It protects only someone who remembers it. A run without `--auto` regenerates every section, and `--auto` would still have to guess about an unmarked edit.
- A workflow that routes a requested edit to the source document. It cannot see an edit made in an editor or by an agent, and in embed mode the stack, conventions and architecture sections copy selected lines of their sources, so an arbitrary edit of the section cannot always be carried back to the source.
- Refining the prediction further, as #7103 does. It keeps working without a record of what was written, at the cost of the new cases described above.

### Area affected

Context management (context engineering, summaries)

### Additional context

Related: #7040 and #7103 (the comparison this would replace for stamped sections; I raised the idea in a reply on #7103 and found no issue that proposes it), #7107, #7037, #7038, #7119, and #6159 (link mode as the default for stack, conventions and architecture; for a linked section the fingerprint covers the heading and the import line). The classification on the head of #7103: [`classifyAutoSection`](https://github.com/open-gsd/gsd-core/blob/03712c37ea9824d5cc0677c5a31bb6621d4ff6ae/src/profile-output.cts#L381-L419).

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Triage of open-gsd/gsd-core#7219 (2026-12-22)

trek-e triaged the issue at 23:43:22Z on 2026-12-22 in
[comment 7972203496](https://github.com/open-gsd/gsd-core/issues/7219#issuecomment-7972203496), which the comment marks
as generated by AI during triage. At 23:43:23Z the issue got `bug` and `confirmed-bug` and lost `needs-triage`.

What the triage found:

- Reproduced on `next` at `9e3f6ecab`. With the line inside the skills section, `--auto` skips that section as manually
  edited, and a run without `--auto` deletes the line. With the line after the last `GSD:` marker, both runs keep it and
  nothing is skipped.
- Root cause: the `update_claude_md` step asks for a routing line and names no position, at
  `gsd-core/workflows/spike-wrap-up.md:212` and `gsd-core/workflows/sketch-wrap-up.md:218`; the step opens at the same
  lines in v1.25.0. It came with `f983925ec` (2026-04-17), which added both workflows.
- Blast radius low. Coupled: the generator's section text and the tests that pin the generated file.
- Regression test: after a wrap-up the line is outside every marker pair, `--auto` skips nothing, and both run modes keep
  the line.

The maintainer's decision: the wrap-up steps place the line outside the `GSD:` markers, and the generated file says once
that text inside them is generated. The fix does not depend on #7206, and registering the skill through
`generate-claude-md` is not part of it.

Acceptance criteria:

- Both wrap-up steps tell the agent to place the line outside every `GSD:` marker pair.
- A line placed that way survives both generator modes, and no section is reported as edited.
- The generated `CLAUDE.md` states once that text inside the markers is generated and project text goes outside.
- An existing routing line is not added again.

Out of scope: section fingerprints (#7206), regenerating the skills table during a wrap-up, and moving lines already
placed inside a section.

The decision differs from the expected behavior of our issue. On the author's direction, the issue routed the findings
skill through `generate-claude-md` with no line outside the markers; the decision puts the line outside the markers. That
is also the rule of this repository (ADR-0028: hand-written text stays outside the managed sections). By ADR-0030 (Answer
to an approach suggestion) the answer is our pull request that implements the decision, with the author's approval before
publication.

Our pull request #7103, on which the fingerprint builds, merged into `next` on 2026-12-16 and #7040 closed
([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)). v1.25.0, the latest release, does not contain it, and
`governance/gsd-version` now pins 1.25.0; the section "Relation to open work" says 1.24.0 as of 2026-12-13.

Next steps, which replace the wait for the triage in the entry of 2026-12-16:

- the pull request of the fingerprint of #7206, due now that #7103 merged;
- our pull request for #7219;
- the keep-on-mismatch proposal, once the fingerprint is settled.

Before publishing the pull request for #7219, check its overlap with the fingerprint branch and with #7127 in the
generator's section text. The record stays `reported`.

### Fix of open-gsd/gsd-core#7119 merged into next (2026-12-23)

trek-e's #7367, the fix of #7119 ([UP-0028](0028-gsd-markdown-write-changes-fenced-blocks.md)), merged into `next` at
18:33:04Z on 2026-12-23. It changes the shared write that the fingerprint builds on: the lines of a fenced block stay as
given, because `_normalizeMd` now asks `scanFencedBlocks`, the option `preserveFencedMarkdownStructure` is gone, and
text outside fences keeps its normalization. So the normalizer change of #7119 that question 4 of the section Questions
for the maintainers names lands before the fingerprint, and the fingerprint pull request of #7206 builds on a `next`
that contains it.

Next step: the next steps of the entry of 2026-12-22 stand, beginning with the fingerprint pull request of #7206 on that
`next`. The record stays `reported`.

### Fix of open-gsd/gsd-core#7219 merged into next (2026-12-24)

trek-e opened [open-gsd/gsd-core#7451](https://github.com/open-gsd/gsd-core/pull/7451) for #7219 at 19:03:33Z on
2026-12-24, merged it into `next` at 20:48:14Z as merge commit `f375fd32dd` and closed #7219 as completed at 20:48:16Z.
It implements the decision of the triage of 2026-12-22: both wrap-up steps place the routing line after the last `GSD:`
end marker and do not add a line that is already there, the workflow section of the generated `CLAUDE.md` says once
that the text between the markers is generated, and `--auto` still treats the workflow section of an earlier version as
unedited. The compare `v1.25.0...f375fd32dd` is ahead by 146 commits, and v1.25.0 is still the latest release.

So our pull request for #7219 is not needed. Next steps: the fingerprint pull request of #7206, then the keep-on-mismatch
proposal once the fingerprint is settled; a GSD release that contains #7451 is checked when Renovate proposes it. The
record stays `reported`.

### Comment on open-gsd/gsd-core#7206 about the exception (2026-12-26)

The fingerprint causes a merge conflict that the issue does not mention, and the change for #7206 needs one exception to
the approved rule because of it. `CONTRIBUTING.md` of the target asks for a comment on the issue and a new approval when
the scope changes. So the author published
[comment 8104848585](https://github.com/open-gsd/gsd-core/issues/7206#issuecomment-8104848585) at 22:26:56Z on
2026-12-26.

- It tells what happens: two branches change different bullets of a source document, each runs `generate-claude-md`,
  and git reports a conflict on the start marker, where it can merge the two files today.
- It says why that needs an answer: the marker that is kept holds the hash of one branch, so under the approved rule
  `--auto` would list the merged section as edited and skip it until a run without `--auto`.
- It asks for the exception: when a section already holds exactly the text that GSD would write now, `--auto` leaves
  the text alone, updates the start marker and does not list the section.
- It offers the approved rule without the exception as the other answer. The merge conflict stays in both cases.

Right before the publication the issue was open with 2 comments, and the search of the pull requests for `7206` showed
no competing one. There is no answer yet. The record stays `reported`.

### Pull request for open-gsd/gsd-core#7206 (prepared on 2026-12-27)

The change stands on the branch `enhance/7206-section-fingerprint` of a local clone, on `next` at `c8727bc0c710ec4b194f6dbf1151afdfded70921`. Nothing is
pushed.

| Commit       | Content                                                                           |
| ------------ | --------------------------------------------------------------------------------- |
| `5f289af785` | The tests, which fail without the change                                          |
| `8027f8f883` | The fingerprint, the decision of `--auto` and the write that changes only its own |
| `b38f76dc7e` | The documentation and the changeset                                               |

The design in short:

- **The hash describes what is on disk.** The write used to change blank lines after the file was assembled. Now each
  section that GSD writes is normalized on its own, its hash is taken from the assembled file, and the file is written
  with the existing `verbatim: true`. #7521 writes `ROADMAP.md` in the same way.
- **The comparison of #7040 stays for sections without a fingerprint.** Its tests still cover it: their helper takes
  the fingerprints out of the file after every run, as if an earlier version wrote it.
- **One function finds the section of a fingerprint, for writing and for reading it.** So marker text in a source, a
  missing end marker or a second copy of a section never gets a fingerprint, and such a section behaves as before.

The overlap with our own [#7127](https://github.com/open-gsd/gsd-core/pull/7127), read at `c32bbd7d21`: a trial merge
conflicts in `src/profile-output.cts`, `docs/CONFIGURATION.md`, `docs/features/configurable-claudemd-path.md` and the
generated `docs/FEATURES.md`. Whichever pull request merges second keeps both changes in the code and edits one helper
of the #7037 tests: `writeRootRelativeLinkFile` puts the import of an earlier version into a new file, so it has to take
the fingerprints out. The requirement of this change gets a new number, because `next` has taken REQ-CMDPATH-06 and
#7127 has 07 (read on 2026-12-31).

The checks on `b38f76dc7e`:

- Without the change 27 of the 98 tests of `tests/claude-md.test.cjs` fail, and none with it. The one new test that
  also passes without it is marked `(control)`.
- 240 combinations through the CLI, on the last commit and on its base: fingerprint absent, matching, different,
  malformed or doubled; source same or changed; text untouched, edited or without a blank line that the write added;
  file below and above 2 MiB; LF and CRLF; with and without `--auto`. Without a recognized fingerprint both skip the
  same sections. After the change the text outside the markers never changes, and a second run leaves the file as it is,
  except that it puts a missing blank line back into a section that got its fingerprint on the first run.
- Two branches that regenerate the same section from different lines of its source: on the base the merge is clean.
  After the change it conflicts on the start marker alone, and with either line kept `--auto` lists nothing and changes
  only the fingerprint, to the right one.
- `npm run lint:ci`: passed.
- The changeset lint and the documentation lint pass with a temporary number in the changeset. The committed file has
  `pr: 0`, which both refuse until the pull request has a number.
- The full suite in a `node:24` container with `jq`, `GSD_EMITTED_BASE` at the base above, in two halves: 84,942 tests, 84,587 passed, 0 failed, 354 skipped.

The reviews before publication, all on 2026-12-27. While the branch is unpublished, each fix is folded into the commit
that introduced the code:

- **Fresh agent, facts and code, one round.** No high finding. Fixed: the texts said that a file of v1.25.0 keeps its
  text on the first `--auto`, tests were missing for a source that moved with the same text and for mixed line endings,
  and several sentences claimed too much. Declined: a test for the order of the two markers, because no input reaches the
  case and the test could not fail.
- **Codex, facts and code, one round and two control rounds.** Each round found a way to lose text, and all are fixed:
  - _Marker text in a new source deleted the text between two sections._ The first fix guarded one case, and the control
    round found a second one. Now a regenerated section goes into the file after all sections are decided.
  - _The placeholder of that fix could stand in the file already._ It now carries a random UUID.
  - _Tests that passed with the behaviour broken._ The property test now compares the regenerated sections, and the test
    above 2 MiB again holds the spacing of an earlier version.
- **Declined findings of Codex.** They are outside the contract or have no effect that a user meets:
  - _A section block inside another section can be regenerated._ Core does the same with a fallback text.
  - _A section in a code fence counts as unedited._ The contract names this difference.
  - _A stray carriage return before a CRLF does not count as an edit._ Line endings do not count.
  - _A file that is not UTF-8 loses bytes._ Core reads every file as UTF-8.
  - _`docs/COMMANDS.md` and `docs/USER-GUIDE.md` do not describe the rule._ The row `claude_md_path` owns it.
  - _The writer and the reader both spell the marker format, and the module has several purposes._ The first pair is
    pinned by a test, and the second was so before.
- **Reader passes of the body, a fresh agent and Codex, two rounds.** Accepted: the first paragraph says what went wrong,
  the table names the exception, the implementation starts with its two parts, the earlier changes outside the sections
  and the property tests are lists, and the text explains how a quoted marker led to a deletion. Kept: `<ANSWER>` and the
  empty boxes, which wait for the maintainer.
- **Local CodeRabbit review:** the section above.

The draft of the body, in the enhancement template of the target. Two things in it wait for the maintainer's answer on
the exception: `<ANSWER>` becomes the link to that answer, and three boxes stay empty until it is there, the two under
"Scope confirmation" and "Changes are scoped to the approved enhancement" in the checklist.

Title: enhance(#7206): generate-claude-md --auto updates sections that nobody edited

````markdown
## Enhancement PR

---

## Linked Issue

Closes #7206

---

## What this enhancement improves

`gsd-tools generate-claude-md --auto`, which should update the sections of `CLAUDE.md` that GSD wrote and keep the ones that a person edited. Until now it stopped updating a section as soon as its source document changed, so agents kept reading outdated instructions.

## Before / After

**Before:** GSD kept no record of what it had written, so `--auto` compared a section with the text it would write now. When `.planning/codebase/STACK.md` changed, the two differed, and `--auto` reported the stack section as manually edited and left its old text in place, although nobody had edited it.

**After:** GSD records a fingerprint, a short hash of the section's text, in the start marker:

```text
<!-- GSD:stack-start source:codebase/STACK.md sha256:3f2a9c1d4e5b6a70 -->
```

| Under `--auto`, a section               | Result                                                                                             |
| --------------------------------------- | -------------------------------------------------------------------------------------------------- |
| whose text matches its fingerprint      | is regenerated, also after its source changed                                                      |
| whose text differs from its fingerprint | is kept and listed in `sections_skipped`, unless it already holds the text GSD would write now     |
| without a fingerprint                   | is compared with the text GSD would write now, as before, and gets a fingerprint if it is unedited |

A run without `--auto` still regenerates every section.

The text outside the sections a run writes now also stays exactly as it was, with and without `--auto`. There are two exceptions: white space at the end of the file when a missing section is appended, and, as before, a marker quoted in front of its section, which GSD can still take for the real one. Before, a run could change that text in three ways:

- It turned CRLF line endings into LF.
- A large regenerated section or a file over 2 MiB could change blank lines in hand-written text.
- When a source quoted the marker of another section as an example, GSD took the quoted marker for the real one and could delete the text in front of that section.

## How it was implemented

The change has two parts, both in `src/profile-output.cts`:

- **The write.** A fingerprint has to describe the text on disk, but the write used to change blank lines after the file was assembled. Now each section is normalized on its own, the fingerprint is taken from the assembled file, and that file is written with the existing `verbatim` option of `platformWriteSync`. Regenerated sections go into the file only after every section is decided, so a quoted marker cannot mislead the same run.
- **The decision.** `--auto` first checks whether the section already holds the text GSD would write now. If not, the fingerprint decides. A section without one still goes through the comparison from #7040.

The first commit holds the failing tests.

Two things to know for the review:

- **One case goes beyond the text of the issue, as agreed in <ANSWER>.** When a section already holds the text GSD would write now, `--auto` does not list it and corrects its fingerprint, even if the recorded one differs. Without this, a section would count as edited after two branches that both regenerated it are merged, because neither of their two fingerprints fits the merged text.
- **Pull request #7127 is open and changes some of the same lines.** Whichever of the two merges second needs a rebase.

## Testing

### How I verified the enhancement works

`tests/claude-md.test.cjs` runs the command and compares the file on disk:

- **The decision:** sections with a matching, different, missing or malformed fingerprint, before and after their source changed.
- **The rest of the file:** unchanged in the three cases listed above, and with mixed line endings.
- **Random sources, in three property tests:**
  - `--auto` skips exactly the edited section, and a second run changes nothing.
  - `--auto` never deletes the text between the sections when a source quotes their markers.
  - A section whose marker the file holds twice gets no fingerprint.

The full suite passes in a `node:24` container: 84,587 tests passed, none failed, 354 were skipped.

### Platforms tested

- [x] macOS (`tests/claude-md.test.cjs` and `tests/map-codebase-instruction-refresh.test.cjs`)
- [ ] Windows (including backslash path handling)
- [x] Linux
- [ ] N/A (not platform-specific)

### Runtimes tested

- [ ] Claude Code
- [ ] Antigravity
- [ ] OpenCode
- [ ] Other: ___
- [x] N/A (not runtime-specific)

---

## Scope confirmation

- [ ] The implementation matches the scope approved in the linked issue — no additions or removals
- [ ] If scope changed during implementation, I updated the issue and got re-approval before continuing

---

## Documentation

- [x] Updated the relevant file(s) under `docs/` to reflect this change
- [x] All `docs/` content added in this PR is written in English

## Checklist

- [x] Issue linked above with `Closes #NNN`
- [x] Linked issue has the `approved-enhancement` label
- [ ] Changes are scoped to the approved enhancement — nothing extra included
- [x] All existing tests pass (`npm test`)
- [x] New or updated tests cover the enhanced behavior
- [x] `.changeset/` fragment added
- [x] No unnecessary dependencies added

## Breaking changes

None for the options and the JSON fields. Existing files change in three ways:

- **Markers.** The start markers get the new attribute when `--auto` finds their section unedited or a run regenerates it, unless the file holds a marker of that section twice. Tools that find a marker by its beginning, `<!-- GSD:<name>-start`, still work, older releases of GSD included.
- **The first runs after the upgrade.** The first `--auto` adds fingerprints to the sections it finds unedited. A section nobody edited whose source changed before the upgrade is usually still skipped, until a run without `--auto` regenerates it and adds its fingerprint. `--auto` still regenerates a text GSD has replaced since, such as the fallback text of a source that exists by now. A section in link mode is not affected, because it holds only the import. One of the first runs can also change blank lines inside the sections.
- **Merges.** When two branches have regenerated the same section with different results, `git merge` now reports a conflict on its start marker, because both recorded a new fingerprint. Before, that merge was clean when the changed lines of the text did not overlap. To resolve it, keep either marker line, merge the source documents too, then run `--auto`, which corrects the fingerprint. If the merged text is not what GSD would write, `--auto` lists the section, and a run without `--auto` regenerates it.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

What is left, in this order:

1. The gate: the pull request waits for the maintainer's answer to the comment of 2026-12-26 on #7206.
2. The answer. When the maintainer accepts the exception, `<ANSWER>` gets the link, and all three boxes are ticked.
   When the maintainer prefers the approved rule, the list below applies. Any other answer goes to the author first.
3. Right before the texts go to the author, the orchestrating session repeats the search for prior reports and for
   competing open and draft pull requests, as `upstream-contribution` asks, and records it in "Prior reports". It
   repeats the trial merge and fetches `next` again. When `next` has moved, it rebases and repeats the checks on the new
   last commit.
4. The author decides on the diff, the contract, the title and the body.
5. After the approval: push the branch to the fork, open the pull request against `next` with the title and the body
   above, write its number into the changeset in a commit of its own, push that commit, and read the pull request back.
6. Once the maintainer has settled the fingerprint, the proposal to keep an edited section without `--auto` follows.

When the maintainer declines the exception, these places change. The session ran this variant on
2026-12-27: of the two changed test files only the test named below failed, as it should.

- Code, in `classifyByFingerprint` of `src/profile-output.cts`: the lines after `const held`
  become, in this order, the match of `recorded`, `if (recorded && held !== recorded[1]) return 'edited';`, the line that
  returns `'current'`, and `return recorded ? 'replace' : null;`.
- Tests, in `tests/claude-md.test.cjs`: "a wrong fingerprint on the text GSD would write now is no hand edit" becomes
  "is kept and listed", and expects `['stack']` in `sections_skipped` and the file unchanged. No other test changes.
- Documentation, in the row `claude_md_path`: the clause "unless it holds exactly the text the generator would write
  now" goes, and the way out of the merge conflict becomes "keep either marker line, then run without `--auto`, which
  regenerates every section". The changeset gets the same way out. The requirement of this change, REQ-CMDPATH-06 on the
  branch, loses its clause "unless it holds the text the generator would write now" in
  `docs/features/configurable-claudemd-path.md`, and `npm run regen:derived` carries that into `docs/FEATURES.md`.
- Comment and commit: the comment of `classifyByFingerprint` no longer says "whatever its marker says", and the message
  of commit `8027f8f883` loses "unless it is the text GSD would write now".
- Texts: the contract loses the exception, and its point on merges and the point under "Breaking changes" of the body
  name the same way out. The body loses the point "One case goes beyond the text of the issue" and the clause
  "unless it already holds the text GSD would write now" of its table, and its point "The decision" starts with the
  fingerprint. The first box under
  "Scope confirmation" and the box in the checklist are ticked. The second box under "Scope confirmation" stays empty,
  because the scope then did not change.
- Then the checks above run again on the new commits. The script for the 240 combinations and the merge is the block
  `probe.cjs` of the plan of quick task 261226-ump, under `.planning/quick/` of this repository. It expects the
  exception, so it then reports exactly 12 violations: eight for an untouched section with a different fingerprint under
  `--auto`, and four for the merge.
