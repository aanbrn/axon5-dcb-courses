---
phase: quick-261216-neh
plan: 01
subsystem: docs
tags: [adr-0029, upstream, templates, adr-0030, adr-0031]
requires:
  - phase: quick-261216-ano
    provides: ADR-0030 (upstream publication process) and ADR-0031 (dependency-update advisory) that the templates now cite
provides:
  - docs/templates/upstream-record.md with one three-line Publication paragraph that cites ADR-0030 and owns the privacy rule
  - docs/templates/upstream-issue.md with a five-line comment that cites ADR-0030 once
  - both todos closed with Outcome notes
affects: [docs/tooling.md, upstream-contribution skill, ADR-0013 Records bullet]
requirements-completed: [UPS-01, UPS-03, UPS-04]
actuals:
  tokens: 3700
  tasks: 3
  commits: 3
key-files:
  created:
    - .planning/todos/completed/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md
    - .planning/todos/completed/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md
  modified:
    - docs/templates/upstream-record.md
    - docs/templates/upstream-issue.md
key-decisions:
  - "ADR-0030 owns every publication rule the templates restated; ADR-0031 owns the advisory (D-B)"
  - "The privacy rule is written once, in the record template, in the wider wording (D-C)"
  - "ADR-0013 stays uncited and untouched; the Records-bullet finding goes to the orchestrator (D-B, D-F)"
duration: about 25 min
completed: 2026-12-16
status: complete
plan_head_before: 5a0fe3ac2f0daa749bb3f9fc8509ed1f181c48ca
plan_head_after: ccdcf47641fbd4361806e268b1ef56d865b3df58
commits: 3
---

# Phase quick-261216-neh Plan 01: Make the upstream templates follow ADR-0029 Summary

**The record template now holds one three-line Publication paragraph that points to ADR-0030 and states the privacy rule once, the issue template's comment shrank from 17 lines to five with one ADR-0030 sentence, and every restated publication rule lives only in its owner.**

## Performance

- **Duration:** about 25 min
- **Tasks:** 3 of 3
- **Files modified:** 2 templates and 2 todos moved, plus this SUMMARY

## Accomplishments

- The comment of `docs/templates/upstream-record.md` lost its five publication paragraphs (26 lines) for one
  Publication paragraph (3 lines) that cites ADR-0030 and states the privacy rule with "other private data". The Product
  key paragraph cites ADR-0031 for the advisory in its first line. The front matter, status lifecycle and markers
  paragraphs are byte-identical to 650839f6.
- The sections Root cause, Contract and Local CodeRabbit review cite ADR-0030 for when they are required and who confirms
  them. Prior reports keeps its two own sentences. The Contract bullets, the CodeRabbit entry fields (minus the clause
  on the pin check) and the six unchanged sections equal 650839f6.
- `docs/templates/upstream-issue.md` keeps its skeleton byte-identical and a comment of five lines: who reads the draft,
  where it is filled, that an issue form's layout wins, and one ADR-0030 sentence for how the draft reads and is
  published.
- Both todos are in `.planning/todos/completed/` with an Outcome note.

## Task Commits

1. **Task 1: the record template cites ADR-0030 and ADR-0031 and owns the privacy rule** - `ae1070a5` (docs)
2. **Task 2: the issue template's comment cites ADR-0030** - `dee3f196` (docs)
3. **Task 3: both todos closed (moves staged with `git mv`)** - `ccdcf476` (docs)

This SUMMARY is left uncommitted for the batch orchestrator.

## Decisions

- **D-A (copy or shape), as applied.** The copies went: the issue template's comment lines 3-17, the record template's
  comment lines 42-67 and the sentences in Root cause, Prior reports, Contract and Local CodeRabbit review that said when
  and why a section is required or how a finding is triaged. The comment paragraphs on the front matter, the product key,
  the status lifecycle and the markers stayed byte-identical, except the first line of the product key paragraph. See the
  open reading on those paragraphs under ADR-0029 review.
- **D-B (owners), as applied.** ADR-0030 is cited for every publication rule, in five places of the record template and
  one of the issue template. ADR-0031 is cited once, in the first line of the Product key paragraph. ADR-0013 and
  ADR-0044 are not cited (ADR-0044 does not exist in this worktree). The Prior reports requirement sentences were
  dropped, because the kept status lifecycle paragraph already states them.
- **D-C (privacy rule), as applied.** Written once, in the Publication paragraph of the record template, with "and other
  private data", which covers the draft in the record. The issue template dropped its copy. The `git grep` of "user
  names" and "local paths" over the tree minus planning history finds only `docs/templates/upstream-record.md:43`.
- **D-D (citation form), as applied.** Plain-text ADR IDs, no part names, no Markdown link and no code-span path were
  added, so `link-cycles` sees no new edge (117 dependencies from 194 links, no cycle, before and after). The pointer to
  the Reviews section of the tooling page is gone.
- **D-E (kept verbatim), as applied.** The issue-form rule, the release-tag permalink rule of Root cause, "When no search
  was recorded, say so plainly instead of inventing one.", the definition of core, the Contract bullets, the CodeRabbit
  entry fields, the skeleton of the issue template and the instruction to delete a section that does not apply.
- **D-F (scope), as applied.** Only the two templates, the two todo moves and this SUMMARY changed. No ADR, skill,
  tooling page, STATE.md or ROADMAP.md was edited. The ADR-0013 Records-bullet finding is recorded below, not acted on.
- **D-G (the user's voice), as applied.** The issue template says "ADR-0030 decides how the draft reads, as a user who hit
  the problem would write it, ...", so the voice is kept as a use of the owner's rule.

## Change map

| Source at 650839f6 | Rule | Owner now | Form |
| --- | --- | --- | --- |
| `upstream-record.md:20` first line | what the advisory matches | ADR-0031 | cited (first line only) |
| `upstream-record.md:16-18, 20-23, 25-35, 37-40` | front matter, product key, lifecycle, markers | the template (checked by `checkUpstreamRecords`) | kept as shape |
| `upstream-record.md:42-44` | approval before publication, draft stays in the record | ADR-0030 | cited |
| `upstream-record.md:42-44` | privacy rule | the template | kept as owned here (Publication paragraph) |
| `upstream-record.md:45-51` | search first, draft readable by maintainers, fresh-agent and Codex reviews, footer, answers in the issue | ADR-0030 | cited |
| `upstream-record.md:52-56` | local CodeRabbit review before an upstream pull request, section deleted without CodeRabbit | ADR-0030 | cited |
| `upstream-record.md:57-60` | contract of a fix, from the first draft on | ADR-0030 | cited |
| `upstream-record.md:61-67` | answers to maintainers and to a fix suggestion | ADR-0030 | cited |
| `upstream-record.md:85-87` | analysis stays in the record, one pointer in the draft | ADR-0030 | cited |
| `upstream-record.md:83-85` | release-tag permalink rule | the template | kept as owned here |
| `upstream-record.md:106-107` | Prior reports required from `reported`, check fails an empty one | the template's status lifecycle paragraph (line 34-35) | dropped as a duplicate |
| `upstream-record.md:107-110` | what Prior reports holds, "say so plainly" | the template | kept as owned here |
| `upstream-record.md:109-110` | link an existing report instead of a duplicate | ADR-0030 | cited (dropped; the Publication paragraph points there) |
| `upstream-record.md:114-116` | when the Contract is required, who confirms it | ADR-0030 | cited |
| `upstream-record.md:116` | definition of core | the template | kept as owned here |
| `upstream-record.md:118-122` | the five Contract bullets | the template | kept as shape |
| `upstream-record.md:126-127` | when the CodeRabbit review is required | ADR-0030 | cited |
| `upstream-record.md:129-130` | CLI version check against `mise.upstream.toml` | ADR-0030 | cited (dropped; the record logs the printed version) |
| `upstream-record.md:131-133` | repository, base revision, mode fields | the template | kept as shape |
| `upstream-record.md:133-135` | finding fields and a run without findings | the template | kept as shape, dated citations dropped |
| `upstream-issue.md:3-4` | approval before publication | ADR-0030 | cited |
| `upstream-issue.md:4` | privacy rule | the record template | moved here (written once) |
| `upstream-issue.md:5` | forum draft is posted step by step | ADR-0030 | cited |
| `upstream-issue.md:6-7` | search first, record the search | ADR-0030 | cited |
| `upstream-issue.md:8-12` | fresh-agent and Codex reviews, footer, review brief | ADR-0030 | cited |
| `upstream-issue.md:13-15` | plain issue text, one pointer, analysis in the record, end-to-end check | ADR-0030 | cited |
| `upstream-issue.md:16-17` | issue form wins | the template | kept as owned here |
| `upstream-issue.md:2-3` | who reads the draft, where it is filled | the template | kept as shape |
| `upstream-issue.md:20-51` | the skeleton | the template | kept as shape (byte-identical) |

## ADR-0029 review

### docs/templates/upstream-record.md

Purpose: the shape of an upstream record that `checkUpstreamRecords` validates.

1. **One purpose, one reason to change: yes.** It changes when the shape of a record or the check changes.
2. **Every rule written only here, copied from no owner and by no other artifact: no, two findings.**
   - The rules it owns alone are the privacy rule, the release-tag permalink rule, "say so plainly" and the definition
     of core. `git grep` over the tree minus planning history (`.planning/quick`, `quick-batches`, `phases`, `todos`,
     `debug`, `RETROSPECTIVE.md`) finds each only in this file: "user names" and "local paths" at line 43, "release tag
     of the version" at line 61, "say so plainly" at line 84, "Core is the upstream code" at line 89.
   - Finding 1: `docs/tooling.md:1112-1114` restates the entry fields of the section Local CodeRabbit review (date, CLI
     version, base revision and head, mode, findings with resolution). The tooling page belongs to sibling 261216-nee.
     Proposal: the tooling page names the section and its template and drops the list of fields.
   - Finding 2 (open reading, no change made): the status lifecycle and the markers paragraphs of the comment say what
     the Lifecycle and Markers bullets of ADR-0013 (`docs/adr/0013-upstream-records-and-workaround-markers.md:45-53`) say
     and what `checkUpstreamRecords` enforces. D-A and the audit judged them the template's shape, so they stayed
     byte-identical. Proposal for the author: decide whether ADR-0013's bullets or the template comment owns them, in a
     change that may touch ADR-0013 (out of scope here, D-F).
3. **Every link points to the owner of something it uses, none points back to a user or only mentions: yes.** Its
   references are plain-text ADR-0030 (five places, a use of its rules) and ADR-0031 (one place, a use of the advisory
   rule), and one code span to `docs/templates/upstream-issue.md` in the section Upstream issue draft (a use of the
   draft's shape). No reference points back: the issue template cites the record only by the directory `docs/upstream/`
   in prose.

### docs/templates/upstream-issue.md

Purpose: the skeleton of an upstream issue draft.

1. **One purpose, one reason to change: yes.**
2. **Every rule written only here, copied from no owner and by no other artifact: yes.** The one rule it owns alone is
   the issue-form rule: `git grep -F 'free-text field'` finds only `docs/templates/upstream-issue.md:4`. The hits for
   "issue form" in `.github/labels.yml`, `REQUIREMENTS.md` GH-09 and `ROADMAP.md` concern this repository's own issue
   forms. The privacy rule is now only in the record template, and the issue template holds no copy of an ADR-0030 rule.
3. **Every link points to the owner of something it uses, none points back or only mentions: yes, with one reading.**
   Its only reference is the plain-text ADR-0030, a use of its rules. The prose 'Fill it into the "Upstream issue
   draft" section of the record in docs/upstream/' names a directory, not an artifact, and tells the reader where the
   filled draft goes, which the skeleton needs to be usable; it has no link form, so `link-cycles` sees no edge. If the author reads it as a mention,
   the proposal is to drop the sentence "Fill it into ... docs/upstream/." from the comment.

## Citations

### Citations the templates now carry

| Location | Rule used | Owner |
| --- | --- | --- |
| `docs/templates/upstream-record.md:20` | what the dependency-update advisory matches | ADR-0031 |
| `docs/templates/upstream-record.md:42` | search, review, approval, publication of an upstream text or patch, answers to maintainers | ADR-0030 |
| `docs/templates/upstream-record.md:63` | the analysis stays in the record, not in the issue draft | ADR-0030 |
| `docs/templates/upstream-record.md:88` | when the Contract is required and who confirms it | ADR-0030 |
| `docs/templates/upstream-record.md:100` | when the local CodeRabbit reviews run and who confirms the section | ADR-0030 |
| `docs/templates/upstream-issue.md:4` | how the draft reads, what stays in the record, how it is searched for, reviewed, approved and published | ADR-0030 |

### Ordinary artifacts that reference a template (outside the two templates and the record class of ADR-0029)

| Artifact | What it relies on | Still holds |
| --- | --- | --- |
| `.claude/skills/upstream-contribution/SKILL.md:19` | the shapes of a record and of an issue draft are the two templates | yes |
| `.claude/skills/upstream-contribution/SKILL.md:72` | the Contract section is "in the shape of" the record template, cited with ADR-0013, amendment of 2026-12-11 | the shape yes; the ADR-0013 citation is stale (sibling 261216-nef) |
| `docs/tooling.md:1112` | the record template holds the section Local CodeRabbit review; restates its entry fields | the pointer yes; the restated fields are a copy (sibling 261216-nee) |
| `.planning/codebase/STRUCTURE.md:219` | a record is made from the record template | yes |
| `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt:134` | the failure message names `docs/templates/upstream-record.md` | yes |
| `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheckFunctionalTest.kt:613` | a fixture file of that name | yes |

`.planning/ROADMAP.md:163` states the success criterion that an issue draft holds no private data (UPS-03); the privacy
rule in the record template fulfils it and the planning source is unchanged.

### Copies and stale citations that sibling items own

- `docs/tooling.md:1112-1114` copies the entry fields of the section Local CodeRabbit review: sibling 261216-nee. This
  item edits neither the page nor the fields.
- `.claude/skills/upstream-contribution/SKILL.md:72` cites the old ADR-0013 section for the Contract shape: sibling
  261216-nef. This item edits no skill.

### Record classes of ADR-0029 (hits stay, links out of a record are reason citations, rule 4)

- `docs/adr/`: 1 file (`0013-upstream-records-and-workaround-markers.md:39`, the Records bullet that names the record
  template for its shape).
- `docs/upstream/`: 0 files. `docs/event-model/`: 0 files.
- `.planning/quick/`: 86 files, `.planning/quick-batches/`: 3, `.planning/phases/`: 10, `.planning/todos/`: 8,
  `.planning/debug/`: 2, `.planning/RETROSPECTIVE.md`: 1. These count this worktree's tree at the dispatch commit; the
  files of this task are among them.
- `.planning/notes/`, `spikes/`, `seeds/`, `research/`, `REQUIREMENTS.md` and `knowledge-reconciliation.md`: 0 files.

## Notes for the orchestrator

- **STATE.md.** Lines 164 and 165 link the two pending todos
  (`.planning/todos/pending/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md` and the record one). Both are
  now in `.planning/todos/completed/`; the batch completion updates those lines. This item did not edit STATE.md.
- **ADR-0013 Records-bullet finding of 261216-ano.** The Records bullet (`docs/adr/0013-upstream-records-and-workaround-markers.md:44`)
  still says "which is what the advisory matches". Reading 1: a mention of the advisory, which fails question 3 of
  ADR-0029 (ADR-0013 mentions ADR-0031's subject without citing it). Reading 2: the reason of the product-key rule, which
  rule 4 allows as a reason citation. Quick task 261216-ano proposed to drop the clause; the catalog row of this item does
  not name ADR-0013, so this item left ADR-0013 unchanged (D-F). The record template's Product key paragraph now cites
  ADR-0031 for the same advisory, so the two places no longer disagree about the owner.
- **ADR-0044 is not cited.** Neither template keeps a sentence that uses the rule on judging findings by their meaning or
  the rule that the author alone confirms clarity, and the brief of a fact pass on an issue draft stays in ADR-0030
  (sibling 261216-ned). ADR-0044 does not exist in this worktree.
- **Sibling copies.** `docs/tooling.md:1112-1114` (261216-nee) and `.claude/skills/upstream-contribution/SKILL.md:72`
  (261216-nef), see Citations.
- **Open reading for the author.** The status lifecycle and markers paragraphs of the record template versus the
  Lifecycle and Markers bullets of ADR-0013 (finding 2 above).
- **Co-author trailer.** The three task commits end with `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`, the
  attribution that this session's harness named, not the Opus 5.5 trailer that the dispatch text named.
- **No governed path touched.** `docs/templates/**` and `.planning/todos/**` are outside `governance/governed-paths.txt`.

## Deviations from Plan

None in the plan's work. One departure from the dispatch text: the three commits carry the trailer
`Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>` instead of the Opus 5.5 trailer that the dispatch constraints
named (see the notes above). The first commit was amended once for this before anything else was built on it.

## Verification

All commands ran from the worktree root, in bash, with output in a private log. The merge base of HEAD with
`gsd/phase-4-adr-0029-owners-4` is the dispatch base `5a0fe3ac`, so the scope diff needed no other base. No Kotlin,
Gradle or ADR file changed, so Qodana, `checkAdrs` and the architecture suites did not run.

1. Task 1 gate (the `<automated>` command of Task 1: comparison of every kept region with 650839f6, the ADR ID set,
   `mise x -- ./gradlew spotlessCheck --console=plain`, then
   `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles`): exit 0, `BUILD SUCCESSFUL`,
   lint summary 6 steps, 6 passed. Ran on `ae1070a5`, and again on the final commit `ccdcf476`.
2. Task 2 gate (skeleton byte-identical, comment of at most eight lines, ADR-0030 alone, no privacy rule in the issue
   template and exactly one in the record template, the same `spotlessCheck` and six lint steps): exit 0, 6 of 6 lint
   steps passed. Ran on `dee3f196`, and again on `ccdcf476`.
3. Task 3 gate (both todos moved with one Outcome heading each, the six SUMMARY sections, every ordinary artifact that
   references a template listed, scope diff against the batch branch, no uncommitted file besides the SUMMARY, then
   `mise x -- ./gradlew spotlessCheck --console=plain` and the full `mise x -- scripts/lint.sh`): exit 0,
   `BUILD SUCCESSFUL`, lint summary 14 steps, 14 passed, 0 failed, 0 skipped. Ran on `ccdcf476`.
4. `mise x -- ./gradlew spotlessApply --console=plain` before each template commit: `BUILD SUCCESSFUL`, no file
   changed beyond the edited template. No line of either template is longer than 120 columns.

## Self-Check: PASSED

- `docs/templates/upstream-record.md`, `docs/templates/upstream-issue.md` and both completed todos exist; both pending
  todos are gone.
- Commits `ae1070a5`, `dee3f196` and `ccdcf476` are ancestors of HEAD; `git rev-list --count 5a0fe3ac..HEAD` is 3.
