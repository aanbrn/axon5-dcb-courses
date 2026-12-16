---
phase: quick-261216-neh
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/templates/upstream-record.md
  - docs/templates/upstream-issue.md
  - .planning/todos/completed/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md
  - .planning/todos/completed/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md
  - .planning/quick/261216-neh-make-the-upstream-issue-and-upstream-record-templates-follow/261216-neh-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md
  - .planning/todos/pending/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md
autonomous: true
requirements: [UPS-01, UPS-03, UPS-04]

estimate:
  tokens: 60000
  raw_tokens: 120000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The comment of docs/templates/upstream-record.md restates no publication rule: one Publication paragraph of at most four lines cites ADR-0030 for how an upstream text or patch of the record is searched for, reviewed, approved, published and answered, and states the privacy rule once (tokens, local paths with user names, e-mail addresses and other private data stay out of the record and the draft); the paragraphs on the front matter, the status lifecycle and the markers are byte-identical to 650839f6, and the Product key paragraph changes only in its first line, which cites ADR-0031 for the advisory (D-A, D-B, D-C)"
    - "The record template's sections Root cause, Contract and Local CodeRabbit review cite ADR-0030 instead of saying when and why they are required; Prior reports keeps only what to write in it; the Contract bullets, the CodeRabbit entry fields, the definition of core and the sections Symptom, Minimal reproduction, Workaround, Removal criteria, How to verify removal and Upstream issue draft are unchanged (D-A, D-E)"
    - "docs/templates/upstream-issue.md keeps its skeleton byte-identical and a comment of at most eight lines that says who reads the draft, where it is filled, that an issue form's layout wins, and that ADR-0030 decides how the draft reads (as a user who hit the problem would write it), what stays in the record and how the draft is searched for, reviewed, approved and published; it cites no other ADR and no longer states the privacy rule (D-B, D-C, D-G)"
    - "Neither template cites ADR-0013, a dated section of an ADR, a requirement ID of the approval gate or the tooling page, and every citation is a plain-text ADR ID, not a Markdown link (D-D)"
    - "The SUMMARY answers the three review questions of ADR-0029 for both templates, maps every changed sentence to its owner, lists every ordinary artifact that references a template and every copy of a template rule that a sibling item owns, and records the ADR-0013 Records-bullet finding of quick task 261216-ano for the orchestrator (D-F)"
    - "Both todos are in .planning/todos/completed/ with an Outcome note and gone from .planning/todos/pending/, and no file outside the declared files changed"
  artifacts:
    - path: "docs/templates/upstream-record.md"
      provides: "The shape of an upstream record, with one ADR-0030 pointer for publication, one ADR-0031 citation for the advisory and the privacy rule stated once"
      contains: "Product key: name the key that the dependency-update advisory (ADR-0031) matches, that is a version alias of"
    - path: "docs/templates/upstream-issue.md"
      provides: "The skeleton of an upstream issue draft, with one ADR-0030 sentence for how the draft reads and is published"
      contains: "When the upstream project has an issue form, its layout wins"
    - path: ".planning/quick/261216-neh-make-the-upstream-issue-and-upstream-record-templates-follow/261216-neh-SUMMARY.md"
      provides: "Decisions, change map, ADR-0029 review, citation inventory, notes for the orchestrator, verification"
      contains: "## Citations"
  key_links:
    - from: "docs/templates/upstream-record.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "plain-text ADR-0030 citations in the Publication paragraph and the sections Root cause, Contract and Local CodeRabbit review"
    - from: "docs/templates/upstream-record.md"
      to: "docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md"
      via: "a plain-text ADR-0031 citation in the first line of the Product key paragraph"
    - from: "docs/templates/upstream-issue.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "one plain-text ADR-0030 sentence in the comment"
    - from: "docs/templates/upstream-record.md"
      to: "docs/templates/upstream-issue.md"
      via: "the kept code span in the section Upstream issue draft, the one link between the two templates, which runs one way"
---

<objective>
Make the two upstream templates follow ADR-0029 (todos
`.planning/todos/pending/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md` and
`.planning/todos/pending/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md`). The audit of quick task
261214-ssv found that the comments and some section texts of `docs/templates/upstream-issue.md` and
`docs/templates/upstream-record.md` restate the publication process: the approval gate, the Discourse forum rule, the
search first, the fresh-agent and Codex reviews with the brief of the fact pass, the AI-assistance footer, the plain
issue text, the answers to maintainers, the contract of a fix and the local CodeRabbit review with its CLI version check.
Quick task 261216-ano moved all of these rules out of ADR-0013 into ADR-0030, so the templates now cite a section of
ADR-0013 that only points elsewhere. Replace each restated rule with a citation of its current owner, keep what the
templates own (their shape), apply the review question of ADR-0029, and close both todos.

Decisions that bind this plan:

- D-A (what is a copy and what is shape): the copies are the issue template's comment lines 3-17 and the record
  template's comment lines 42-67 at 650839f6, plus the sentences in the record sections Root cause, Prior reports,
  Contract and Local CodeRabbit review that say when and why a section is required or how a finding is triaged. The
  comment paragraphs of the record template on the front matter (16-18), the product key (20-23), the status lifecycle
  (25-35) and the markers (37-40) describe what `checkUpstreamRecords` enforces; the audit judged them the template's own
  shape, and ADR-0013's Records bullet names the template for that shape. They stay byte-identical, except the first
  line of the product key paragraph (D-B).
- D-B (owners): ADR-0030 owns every publication and process rule that the templates restated. ADR-0031 owns the
  dependency-update advisory, which the Product key paragraph names as the reason for the key, so that paragraph's first
  line cites it. ADR-0013 gets no citation: no replaced sentence uses an ADR-0013 rule beyond the shape kept under D-A,
  and the Prior reports requirement sentences are dropped because the kept status lifecycle paragraph already states
  them. ADR-0044 gets no citation: neither template keeps a sentence that uses the rule on judging findings by their
  meaning or the rule that the author alone confirms clarity, and the brief of a fact pass on an issue draft stays in
  ADR-0030 (sibling item 261216-ned).
- D-C (the privacy rule): both templates state it, so it is written once, in the record template's Publication
  paragraph, in the wider wording of the issue template ("and other private data"), because the draft lives in the
  record and that sentence covers both. The issue template drops its copy. No other artifact holds the rule at
  650839f6 (`git grep` of "user names" and "local paths"); ADR-0029 allows a template to own a rule.
- D-D (citation form): plain-text ADR IDs, as both templates and `docs/templates/doc-page.md` already write them, and no
  part names, so the citations survive sibling 261216-ned moving two bullets out of ADR-0030's part Reviews. No Markdown
  link and no code-span path is added, so the `link-cycles` step sees no new edge. The pointer to the Reviews section of
  the tooling page goes, which also removes a template-to-page dependency that the page's own pending todo would face.
- D-E (rules the templates own, kept verbatim): the issue-form rule, the release-tag permalink rule of Root cause, "When
  no search was recorded, say so plainly instead of inventing one.", the definition of core, the Contract bullets, the
  CodeRabbit entry fields, the skeleton of the issue template and the instruction to delete an optional section that does
  not apply. `git grep` at 650839f6 finds the issue-form, release-tag and "say so plainly" rules nowhere else outside
  planning history. The upstream-contribution skill (line 19, 71-72) and the tooling page (line 1112) use the templates
  as the owners of the section shapes.
- D-F (scope): edit only the two templates, move the two todos, write the SUMMARY. No ADR, skill, tooling page,
  `.planning/STATE.md` or `.planning/ROADMAP.md` changes. Quick task 261216-ano proposed to drop the clause "which is
  what the advisory matches" from ADR-0013's Records bullet "in the same change that repoints the record template"; the
  catalog row of this item does not name ADR-0013, and the clause can be read as a reason citation (ADR-0029 rule 4)
  rather than a mention, so ADR-0013 stays untouched and the SUMMARY records the finding with both readings for the
  orchestrator.
- D-G (the user's voice): the issue template's todo asks to keep the user's voice in the comment. It stays as part of the
  sentence that cites its owner: "ADR-0030 decides how the draft reads, as a user who hit the problem would write it,
  ...", which uses the owner's rule instead of restating it on its own.

Sibling items of batch 261216-nec: 261216-ned creates ADR-0044 and edits ADR-0030, 261216-nee edits the tooling page,
261216-nef edits the upstream-contribution skill, 261216-nel repoints other ADR-0013 citations. None touches this item's
files, so `depends_on` is empty. ADR-0044 does not exist in this item's worktree and is not cited (D-B).

Governed paths: none. `docs/templates/**` and `.planning/todos/**` are outside `governance/governed-paths.txt`.

Purpose: one owner per rule (ADR-0029 rule 2), so that a change of the publication process changes ADR-0030 and no
template, and the templates hold only the shape of a record and of an issue draft.

Output: the two templates, the two todos in `completed/` with Outcome notes, and the SUMMARY.
</objective>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate` true): the detector
  (`.claude/gsd-core/bin/lib/api-coverage.cjs --json`) ran on this item's description and returned `{"detected":false}`.
  The item edits documentation and integrates no external API or SDK. No coverage matrix.
- Assumption-Delta Architecture Checkpoint: `gsd-tools query assumption-delta scan 261216-neh --json` returned
  `{"skipped":true,"reason":"phase_unresolved"}`, because a quick-batch item has no ROADMAP phase section. Not raised.
- Schema Push Detection Gate: no ORM schema file is in scope. Skipped.
- Security (`security_enforcement` true): the threat model below has no open `high` threat.
- Estimate: `gsd-tools query estimate-calibration` returned factor 0.5 over 83 samples, confidence high.
- Shell and target: the three `<automated>` gate scripts were dry-run in bash and in zsh (the shell of the Bash tool) at
  650839f6, where each fails with only the expected items, and the Task 1 and Task 2 gates were also run on a scratch
  copy of both templates edited to the target text of this plan, where both pass; a mutation of that copy (a changed
  Symptom sentence, a reworded Product key continuation line, a changed Contract bullet, a changed CodeRabbit entry) failed Task 1's
  gate on each. Vale on the edited copy reported 0 alerts, and no line of it exceeds 120 columns.
</planner_contributions>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md
@.planning/todos/pending/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md
@docs/templates/upstream-issue.md
@docs/templates/upstream-record.md
@docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Base commit of the plan: 650839f6 (the batch base, `base_revision` of `.planning/quick-batches/261216-nec/BATCH.json`).
Line numbers below are those at 650839f6. Read ADR-0013 (`docs/adr/0013-upstream-records-and-workaround-markers.md`)
and ADR-0031 (`docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md`) for the review; neither changes.
The closest model of the SUMMARY sections is
`.planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md`, which
also holds finding D-B (the two rules that go to ADR-0044), D-C (ADR-0030 owns the brief of a fact pass) and the
ADR-0013 Records-bullet finding of D-F.

Where each restated rule lives now, in ADR-0030:

- Approval before anything is published, the draft kept in the record until then, the AI-assistance disclosure: part
  The approval gate.
- The search for an existing report before each text, its record in Prior reports, adding to an existing report instead
  of a duplicate: part Search first (what Prior reports holds and which statuses need it stays with ADR-0013's Lifecycle
  bullet, which ADR-0030 links).
- The plain issue text (the user's words, at most one pointer to the likely place, the analysis in the record, the
  end-to-end check through the public API and the checked entry point), the Discourse forum rule, the answers to
  maintainer responses and to an approach suggestion: part Texts for maintainers.
- The fresh-agent review, the Codex second opinion, the brief of the fact pass on an issue draft, the local CodeRabbit
  review and the CLI version check against `mise.upstream.toml`, the triage of local CodeRabbit findings: part Reviews.
- The section Contract, from the first draft of the fix on, confirmed by the author, and triage against the contract:
  part The contract of a fix.

What the templates reference and who references them (ordinary artifacts outside the record class of ADR-0029, at
650839f6):

- `.claude/skills/upstream-contribution/SKILL.md:19` (the shapes are the two templates) and `:72` (the Contract section
  "in the shape of" the record template, still citing the old ADR-0013 section; sibling 261216-nef).
- `docs/tooling.md:1112` names the record template for the section Local CodeRabbit review and restates its entry
  fields (sibling 261216-nee).
- `.planning/codebase/STRUCTURE.md:219` (a record is made from the record template).
- `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt:134` (the failure
  message names the record template) and
  `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheckFunctionalTest.kt:613`
  (a fixture file of that name).
- `.planning/ROADMAP.md:163` states the success criterion that an issue draft holds no private data, the requirement the
  privacy rule fulfils (a planning source, unchanged).
- `checkUpstreamRecords` excludes `docs/templates/**` from its marker scan, and no Gradle task reads either template.
  Spotless formats them with Prettier (`proseWrap: preserve`, so lines are wrapped by hand at 120 columns). Vale skips
  HTML comments, so it lints only the section texts.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Make the record template cite ADR-0030 and ADR-0031 and own the privacy rule</name>
  <files>docs/templates/upstream-record.md</files>
  <read_first>
    - docs/templates/upstream-record.md, whole
    - .planning/todos/pending/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md, whole
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md, the six parts of Decision Outcome
    - docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md, Decision Outcome and Consequences
    - docs/adr/0013-upstream-records-and-workaround-markers.md, section Records and markers
    - .claude/skills/writing-for-readers/SKILL.md, sections Before drafting and Check before showing a draft
  </read_first>
  <action>
Edit `docs/templates/upstream-record.md` with the Edit tool, per D-A to D-E, so that each changed place cites its owner
and nothing else of the file changes. Wrap every changed paragraph by hand at no more than 120 columns, because Prettier
keeps prose as written. Plain-text ADR IDs only, no Markdown link (D-D).

1. Comment, Product key paragraph (line 20): change only its first line, to exactly
   "Product key: name the key that the dependency-update advisory (ADR-0031) matches, that is a version alias of"
   (D-B). Lines 21-23 stay as they are, so the line break after "version alias of" stays where it is.
2. Comment, from the paragraph that starts "Publication: an upstream issue is published" (line 42) through the last line
   before the closing comment marker (line 67): replace all five paragraphs (publication, search first, local CodeRabbit
   review, contract, maintainer responses) with one paragraph of three lines (D-B, D-C):
   "Publication: ADR-0030 decides how an upstream text or patch for this record is searched for, reviewed, approved and
   published, and how a maintainer's response is answered. Keep tokens, local paths with user names, e-mail addresses and
   other private data out of the record and the draft." The comment then ends with this paragraph and the closing
   marker, with no blank line between them, as now.
3. Section Root cause: keep its first sentences through "after upstream moves on." unchanged. Replace the last sentence
   (from "The analysis stays here:" through the dated ADR-0013 citation that closes the paragraph) with
   "The analysis stays here and not in the issue draft (ADR-0030)." (ADR-0030, Texts for maintainers, owns the rule.)
4. Section Prior reports: the body becomes exactly two sentences, both kept verbatim from it: "For each publication
   (the issue, the forum topic, a comment, the pull request) give the date, where the search ran (the project's issues,
   pull requests, discussions and forum), the queries, and the result, with a link to each related report and how it
   differs from this defect." and "When no search was recorded, say so plainly instead of inventing one." The two
   requirement sentences at the start go, because the kept status lifecycle paragraph of the comment states when the
   section is required and that the check fails an empty one (D-B); the sentence about linking an existing report and
   adding to it goes, because ADR-0030 owns it (part Search first) and the comment's Publication paragraph points there.
5. Section Contract: replace the three lines before the first bullet with "The contract of the upstream fix that this
   repository prepares; ADR-0030 says when the section is required and who confirms it. Delete it for a record without
   such a fix. Core is the upstream code that the fix builds on or replaces. As bullets:". The five bullets stay
   byte-identical (D-E).
6. Section Local CodeRabbit review: replace the two lines before the first bullet with "The local CodeRabbit CLI reviews
   of the patch; ADR-0030 says when they run and who confirms the section. Delete it for a record whose pull request
   needs no such review. One entry per review run, with:". First bullet: keep "- the date and the CLI version that
   `coderabbit --version` printed right before the run;" and drop the rest of it, the clause on the pin check and its
   dated ADR-0013 citation, because ADR-0030 (part Reviews) owns the version check and the record logs only the printed
   version. The second and third bullets stay. Last bullet: keep its text through "where the pull request answers it."
   and the closing sentence "A run without findings says so.", and drop the parenthesised dated ADR-0013 citations
   between them, rewrapping the two-line bullet with its two-space continuation indent.
7. Leave everything else byte-identical: the front matter, the comment's opening, Front matter, Status lifecycle and
   Workaround and markers paragraphs, the title and the sections Symptom, Minimal reproduction, Workaround, Removal
   criteria, How to verify removal and Upstream issue draft.

Read the changed paragraphs once as a reader who copies the template to write a new record (writing-for-readers): each
pointer must say which question ADR-0030 answers, so the reader knows when to open it. Then run
`mise x -- ./gradlew spotlessApply --console=plain` (it does not touch `.planning/`), run the verify command, and commit
only this file with plain git: `docs(261216-neh): make the upstream record template cite the owners of its process rules`.
<!-- planner-discipline-allow: private data -->
  </action>
  <verify>
    <automated>R=docs/templates/upstream-record.md; B=650839f6; P=docs/templates/upstream-record.md; m=0; flat(){ tr '\n' ' ' | tr -s ' ' | sed 's/^ //; s/ $//'; }; sec(){ awk -v h="$1" '$0==h{f=1; print; next} /^## /{f=0} f'; }; top(){ awk '/^## /{exit} {print}'; }; keep(){ awk '/^Product key:/{next} /^Publication:/{s=1} /^-->$/{s=0} !s'; }; pub(){ awk '/^Publication:/{s=1} /^-->$/{s=0} s'; }; bul(){ awk '/^- /{f=1} f'; }; intro(){ awk '/^- /{exit} {print}'; }; ids(){ grep -o 'ADR-[0-9][0-9][0-9][0-9]' | sort -u | tr '\n' ' ' | sed 's/ $//'; }; O=$(git show "$B:$P") || { echo "no base content at $B"; m=1; }; { diff -q <(printf '%s\n' "$O" | top | keep) <(top <"$R" | keep) >/dev/null || { echo "comment changed outside the Product key line and the Publication paragraph"; m=1; }; }; for h in '## Symptom' '## Minimal reproduction' '## Workaround' '## Removal criteria' '## How to verify removal' '## Upstream issue draft'; do diff -q <(printf '%s\n' "$O" | sec "$h") <(sec "$h" <"$R") >/dev/null || { echo "section changed: $h"; m=1; }; done; test "$(grep -c -x -F 'Product key: name the key that the dependency-update advisory (ADR-0031) matches, that is a version alias of' "$R")" = 1 || { echo "Product key line does not cite ADR-0031"; m=1; }; PB=$(pub <"$R"); test "$(printf '%s\n' "$PB" | grep -c .)" -le 4 || { echo "Publication paragraph is longer than four lines"; m=1; }; test "$(printf '%s' "$PB" | ids)" = 'ADR-0030' || { echo "Publication paragraph does not cite ADR-0030 alone"; m=1; }; printf '%s' "$PB" | flat | grep -q -F 'private data out of the record and the draft.' || { echo "privacy sentence missing from the Publication paragraph"; m=1; }; RC=$(sec '## Root cause' <"$R" | flat); printf '%s' "$RC" | grep -q -F "$(printf '%s\n' "$O" | sec '## Root cause' | flat | sed 's/ The analysis stays here:.*//')" || { echo "Root cause lost its kept sentences"; m=1; }; test "$(printf '%s' "$RC" | ids)" = 'ADR-0030' || { echo "Root cause does not cite ADR-0030 alone"; m=1; }; test "$(sec '## Prior reports' <"$R" | flat)" = "## Prior reports For each publication (the issue, the forum topic, a comment, the pull request) give the date, where the search ran (the project's issues, pull requests, discussions and forum), the queries, and the result, with a link to each related report and how it differs from this defect. When no search was recorded, say so plainly instead of inventing one." || { echo "Prior reports is not the two kept sentences"; m=1; }; diff -q <(printf '%s\n' "$O" | sec '## Contract' | bul) <(sec '## Contract' <"$R" | bul) >/dev/null || { echo "Contract bullets changed"; m=1; }; CI=$(sec '## Contract' <"$R" | intro | flat); test "$(printf '%s' "$CI" | ids)" = 'ADR-0030' || { echo "Contract intro does not cite ADR-0030 alone"; m=1; }; printf '%s' "$CI" | grep -q -F 'Core is the upstream code that the fix builds on or replaces.' || { echo "Contract intro lost the meaning of core"; m=1; }; LC=$(sec '## Local CodeRabbit review' <"$R"); test "$(printf '%s' "$LC" | ids)" = 'ADR-0030' || { echo "Local CodeRabbit review does not cite ADR-0030 alone"; m=1; }; printf '%s' "$LC" | intro | flat | grep -q 'ADR-0030' || { echo "Local CodeRabbit intro lacks the ADR-0030 pointer"; m=1; }; for l in '- the date and the CLI version that `coderabbit --version` printed right before the run;' '- the upstream repository, the base revision (the full SHA passed to `--base-commit`) and the reviewed head;' '- the mode, OSS or Free, and how it was determined;' "where the pull request answers it. A run without findings says so."; do printf '%s' "$LC" | flat | grep -q -F -- "$l" || { echo "Local CodeRabbit entry shape lost: $l"; m=1; }; done; test "$(ids <"$R")" = 'ADR-0030 ADR-0031' || { echo "record template cites other ADRs than ADR-0030 and ADR-0031: $(ids <"$R")"; m=1; }; for l in amendment UPS-03 docs/tooling; do test "$(grep -c -i -F -- "$l" "$R")" = 0 || { echo "record template still holds: $l"; m=1; }; done; test "$m" = 0 && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles</automated>
    Baselines, measured with the gate part of the command (before `mise`), in gate order:
    - problem lines for the comment outside the Product key line and the Publication paragraph, and for the six
      unchanged sections: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a reworded Symptom sentence and a reworded Product key continuation line each printed a problem line]
    - Product key lines citing ADR-0031: [HEAD=0 EXPECT==1 @650839f6]
    - non-empty lines from "Publication:" to the closing marker: [HEAD=26 EXPECT<=4 @650839f6]
    - ADR-0030 in that paragraph: [HEAD=absent EXPECT==present @650839f6]
    - distinct ADR IDs other than ADR-0030 in that paragraph: [HEAD=1 EXPECT==0 @650839f6]
    - privacy phrase in that paragraph: [HEAD=absent EXPECT==present @650839f6]
    - Root cause kept sentences: [HEAD=present EXPECT==present @650839f6 GUARD MUTATION: deleting the words never at a branch from Root cause printed the Root cause problem line]
    - ADR-0030 in Root cause: [HEAD=absent EXPECT==present @650839f6]
    - Prior reports body equal to the two kept sentences: [HEAD=absent EXPECT==present @650839f6]
    - Contract bullet lines that differ from the base: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a reworded rejection bullet printed the Contract bullets problem line]
    - ADR-0030 in the Contract intro: [HEAD=absent EXPECT==present @650839f6]
    - ADR-0030 in Local CodeRabbit review: [HEAD=absent EXPECT==present @650839f6]
    - Local CodeRabbit entry-shape literals present: [HEAD=2 EXPECT==4 @650839f6]
    - distinct ADR IDs in the file other than ADR-0030 and ADR-0031: [HEAD=1 EXPECT==0 @650839f6]
    - lines with "amendment" (case-insensitive): [HEAD=8 EXPECT==0 @650839f6]
    - lines with "UPS-03": [HEAD=3 EXPECT==0 @650839f6]
    - lines with "docs/tooling": [HEAD=1 EXPECT==0 @650839f6]
    At 650839f6 the gate printed 15 problem lines and exited 1 in bash and zsh; in a throwaway clone with this plan's
    target text committed it exited 0 in both.
  </verify>
  <done>The record template's comment holds one three-line Publication paragraph that cites ADR-0030 and states the
  privacy rule with "other private data"; the Product key line cites ADR-0031; Root cause, Contract and Local CodeRabbit
  review cite ADR-0030; Prior reports holds its two kept sentences; everything else equals 650839f6; the gate,
  `spotlessCheck` and the six lint steps pass; the file is committed alone.</done>
</task>

<task type="auto">
  <name>Task 2: Reduce the issue template's comment to what shapes the draft and one ADR-0030 sentence</name>
  <files>docs/templates/upstream-issue.md</files>
  <read_first>
    - docs/templates/upstream-issue.md, whole
    - .planning/todos/pending/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md, whole
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md, parts The approval gate, Search first, Texts for
      maintainers and Reviews
    - docs/templates/upstream-record.md as committed by Task 1, for the privacy sentence it now owns
  </read_first>
  <action>
Edit `docs/templates/upstream-issue.md` with the Edit tool, per D-B, D-C, D-D, D-E and D-G. Only the comment (lines 1-18)
changes; the skeleton from "# <short summary of the defect>" to the end stays byte-identical.

1. Replace the comment's text (lines 2-17) with five lines, wrapped by hand at no more than 120 columns:
   "Skeleton for an upstream issue, written for the maintainers of the product, who do not know this repository. Fill it
   into the "Upstream issue draft" section of the record in docs/upstream/. When the upstream project has an issue form,
   its layout wins and the scenario opens its first free-text field. ADR-0030 decides how the draft reads, as a user who
   hit the problem would write it, what stays in the record, and how the draft is searched for, reviewed, approved and
   published."
   The opening line `<!--` and the closing line `-->` stay on their own lines.
2. What goes, and where it lives (for the SUMMARY's change map): the approval clause with its requirement ID (ADR-0030,
   The approval gate); the privacy sentence, now written once in the record template (D-C); the Discourse forum sentence
   (ADR-0030, Texts for maintainers); the search-first sentences (ADR-0030, Search first); the review sentences with the
   Codex second opinion, the pointer to the Reviews section of the tooling page, the AI-assistance footer and the brief of
   the fact pass (ADR-0030, Reviews and The approval gate); the plain issue text with the end-to-end check and the
   checked entry point (ADR-0030, Texts for maintainers). The issue-form sentence is kept verbatim (D-E).

Read the new comment once as a reader about to fill the skeleton (writing-for-readers): it must say who reads the draft,
where it goes and what to open for the rules. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify
command, and commit only this file with plain git:
`docs(261216-neh): make the upstream issue template cite ADR-0030 for its process rules`.
  </action>
  <verify>
    <automated>I=docs/templates/upstream-issue.md; R=docs/templates/upstream-record.md; B=650839f6; P=docs/templates/upstream-issue.md; m=0; flat(){ tr '\n' ' ' | tr -s ' ' | sed 's/^ //; s/ $//'; }; ids(){ grep -o 'ADR-[0-9][0-9][0-9][0-9]' | sort -u | tr '\n' ' ' | sed 's/ $//'; }; cmt(){ awk 'NR==1 && $0!="<!--"{exit} {print} /^-->$/{exit}'; }; O=$(git show "$B:$P") || { echo "no base content at $B"; m=1; }; diff -q <(printf '%s\n' "$O" | awk '/^# /{f=1} f') <(awk '/^# /{f=1} f' "$I") >/dev/null || { echo "the skeleton below the comment changed"; m=1; }; C=$(cmt <"$I"); test "$(printf '%s\n' "$C" | grep -c .)" -le 8 || { echo "the comment is longer than eight lines"; m=1; }; for l in 'Skeleton for an upstream issue, written for the maintainers of the product, who do not know this repository.' 'Fill it into the "Upstream issue draft" section of the record in docs/upstream/.' 'a user who hit the problem' 'When the upstream project has an issue form, its layout wins and the scenario opens its first free-text field.'; do printf '%s' "$C" | flat | grep -q -F -- "$l" || { echo "comment lost what shapes the draft: $l"; m=1; }; done; test "$(printf '%s' "$C" | ids)" = 'ADR-0030' || { echo "comment does not cite ADR-0030 alone"; m=1; }; test "$(ids <"$I")" = 'ADR-0030' || { echo "issue template cites other ADRs than ADR-0030: $(ids <"$I")"; m=1; }; for l in amendment UPS-03 docs/tooling 'private data'; do test "$(grep -c -i -F -- "$l" "$I")" = 0 || { echo "issue template still holds: $l"; m=1; }; done; test "$(flat <"$R" | grep -o -F 'other private data out of the record and the draft' | wc -l | tr -d ' ')" = 1 || { echo "the record template does not own the privacy rule once"; m=1; }; test "$m" = 0 && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles</automated>
    Baselines, measured with the gate part of the command, in gate order:
    - problem lines for the skeleton below the comment: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a reworded Expected behavior sentence printed the skeleton problem line]
    - non-empty comment lines, markers included: [HEAD=18 EXPECT<=8 @650839f6]
    - kept-shape literals present in the comment (the Fill-it sentence continues with the approval clause at the base):
      [HEAD=3 EXPECT==4 @650839f6]
    - ADR-0030 in the comment: [HEAD=absent EXPECT==present @650839f6]
    - distinct ADR IDs in the file other than ADR-0030: [HEAD=1 EXPECT==0 @650839f6]
    - lines with "amendment" (case-insensitive): [HEAD=2 EXPECT==0 @650839f6]
    - lines with "UPS-03": [HEAD=3 EXPECT==0 @650839f6]
    - lines with "docs/tooling": [HEAD=1 EXPECT==0 @650839f6]
    - lines with "private data": [HEAD=1 EXPECT==0 @650839f6]
    - occurrences of the privacy phrase in the record template (holds after Task 1): [HEAD=0 EXPECT==1 @650839f6]
    At 650839f6 the gate printed 9 problem lines and exited 1 in bash and zsh; in a throwaway clone with this plan's
    target text of both templates committed it exited 0 in both.
  </verify>
  <done>The issue template's comment is the five-line text of step 1 between its markers, cites only ADR-0030 and no
  longer states the privacy rule; the skeleton equals 650839f6; the record template holds the privacy phrase once; the
  gate, `spotlessCheck` and the six lint steps pass; the file is committed alone.</done>
</task>

<task type="auto">
  <name>Task 3: Apply the ADR-0029 review question, inventory the citations, close both todos and verify</name>
  <files>.planning/quick/261216-neh-make-the-upstream-issue-and-upstream-record-templates-follow/261216-neh-SUMMARY.md, .planning/todos/completed/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md, .planning/todos/completed/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, sections Scope and owner, The four rules,
      Choosing the direction of a link, the record class under What the check reads, and Confirmation
    - both templates as committed by Tasks 1 and 2
    - both pending todos, whole, and .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md for the form
      of an Outcome note
    - .planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md for
      the form of the sections and for its findings D-B, D-C and the ADR-0013 Records-bullet finding
  </read_first>
  <action>
Close the item: the review, the inventory, the two todos and the full verification.

1. ADR-0029 review. For each template, write its one-sentence purpose first (the record template: the shape of an
   upstream record that `checkUpstreamRecords` validates; the issue template: the skeleton of an upstream issue draft),
   then answer the three yes-or-no questions of ADR-0029's Confirmation. In question 2 say for the record template that
   the kept paragraphs on the front matter, the product key, the status lifecycle and the markers are the shape of D-A,
   and name the rules each template owns alone (D-C, D-E), each with the `git grep` that shows no other holder outside
   planning history. In question 3 name every reference each template makes: the plain-text ADR-0030 and ADR-0031
   citations (uses of their rules), the record template's code span to the issue template in the section Upstream issue
   draft (a use of the draft's shape), and the issue template's "the record in docs/upstream/" (where the draft goes,
   with no link form); say that no reference points back. A "no" that this item can fix inside the two templates is
   fixed with a new commit before this task ends, and the Task 1 and Task 2 verify commands run again on it; any other
   "no" is a finding with a one-line proposal.
2. Citation inventory, in the SUMMARY section Citations, in three parts:
   - The citations the templates now carry: one row per citation with `file:line`, the rule it uses and its owner.
   - Every ordinary artifact that references a template: run
     `git grep -n -e 'templates/upstream-issue' -e 'templates/upstream-record'` over the tree minus the two templates and
     the record class of ADR-0029 (the path list of the variable X in the verify command), and write one row per hit
     with what it relies on and whether it still holds. Expected at 650839f6: the upstream-contribution skill (lines
     19 and 72), the tooling page (line 1112), `.planning/codebase/STRUCTURE.md:219`, `UpstreamRecordCheck.kt:134` and
     `UpstreamRecordCheckFunctionalTest.kt:613`.
   - Copies of a template rule or a stale citation of one in a sibling item's file: the tooling page line 1112 restates
     the entry fields of the section Local CodeRabbit review (sibling 261216-nee), and skill line 72 cites the old ADR-0013
     section for the Contract shape (sibling 261216-nef). Name the sibling for each, and say that this item edits neither
     file.
   Then one count line per record class of ADR-0029 for the hits there, which stay (links out of a record are reason
   citations, rule 4).
3. SUMMARY. Write it with `status: complete` in its front matter and the sections `## Decisions` (D-A to D-G as
   applied), `## Change map` (columns: Source at 650839f6 as file and lines, Rule, Owner now, Form: cited, kept as
   shape, kept as owned here, dropped as a duplicate, or moved here), `## ADR-0029 review`, `## Citations`,
   `## Notes for the orchestrator` and `## Verification`, and leave it uncommitted: the batch orchestrator commits it at
   completion. Notes for the orchestrator: the STATE.md lines that link the two pending todos (164 and 165 at
   650839f6), which the batch completion updates; the ADR-0013 Records-bullet finding of 261216-ano with both readings
   (a mention that fails question 3, or the reason of the product-key rule under rule 4) and that this item left ADR-0013
   unchanged (D-F); that ADR-0044 is not cited and why (D-B); the sibling copies of part 2; no governed path touched.
4. Todos. For each of the two todos, move it with `git mv` from `.planning/todos/pending/` to
   `.planning/todos/completed/` under the same file name and append a `## Outcome` section: the day of execution, quick
   task 261216-neh, what the template keeps (its shape and the rules it owns), which restated rules now point to
   ADR-0030 (and, for the record template, the advisory to ADR-0031), where the privacy rule lives (D-C), and the
   result of the review question with any finding. Commit both moves together with plain git, the removals staged by
   `git mv`, not with `gsd-tools query commit`, which can drop a file deletion (UP-0033):
   `docs(261216-neh): close the todos for the upstream templates`. Do not edit `.planning/STATE.md`, and do not run
   Prettier with write on `.planning/` files.
5. Verification. Run this task's verify command, run the Task 1 and Task 2 verify commands again on the final commit,
   and record each command with its result in the SUMMARY section Verification. No Kotlin or Gradle file changes, so
   Qodana and the architecture suites do not run. If the merge base with the batch branch is not this item's dispatch
   base, point the scope diff to the dispatch commit that the orchestrator names, and say so in the SUMMARY.
  </action>
  <verify>
    <automated>Q=.planning/quick/261216-neh-make-the-upstream-issue-and-upstream-record-templates-follow; S=$Q/261216-neh-SUMMARY.md; m=0; for t in issue record; do n=2026-12-14-make-the-upstream-$t-template-follow-adr-0029.md; test ! -e ".planning/todos/pending/$n" || { echo "todo still pending: $n"; m=1; }; test "$(grep -c -x '## Outcome' ".planning/todos/completed/$n" 2>/dev/null)" = 1 || { echo "completed todo lacks one Outcome heading: $n"; m=1; }; for l in '261216-neh' 'ADR-0030'; do grep -q -F -- "$l" ".planning/todos/completed/$n" 2>/dev/null || { echo "Outcome of $n lacks: $l"; m=1; }; done; done; for s in '## Decisions' '## Change map' '## ADR-0029 review' '## Citations' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" 2>/dev/null || { echo "SUMMARY lacks section: $s"; m=1; }; done; X=(':!docs/templates/upstream-issue.md' ':!docs/templates/upstream-record.md' ':!docs/adr' ':!docs/upstream' ':!docs/event-model' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos' ':!.planning/debug' ':!.planning/notes' ':!.planning/spikes' ':!.planning/seeds' ':!.planning/research' ':!.planning/RETROSPECTIVE.md' ':!.planning/*-MILESTONE-AUDIT.md' ':!.planning/knowledge-reconciliation.md' ':!.planning/REQUIREMENTS.md'); G=$(git grep -l -e 'templates/upstream-issue' -e 'templates/upstream-record' -- "${X[@]}") || { echo "the reference grep found nothing"; m=1; }; MISS=$(printf '%s\n' "$G" | while IFS= read -r f; do test -z "$f" || grep -q -F -- "$f" "$S" 2>/dev/null || printf 'SUMMARY does not list: %s\n' "$f"; done); test -z "$MISS" || { printf '%s\n' "$MISS"; m=1; }; BASE=$(git merge-base HEAD gsd/phase-4-adr-0029-owners-4) || { echo "no merge base with the batch branch"; m=1; }; D=$(git diff --name-only --no-renames "$BASE" HEAD) || { echo "the scope diff failed"; m=1; }; O=$(printf '%s\n' "$D" | grep -v -E '^$|^\.planning/quick/261216-neh-' | grep -v -x -F -e docs/templates/upstream-issue.md -e docs/templates/upstream-record.md -e .planning/todos/pending/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md -e .planning/todos/pending/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md -e .planning/todos/completed/2026-12-14-make-the-upstream-issue-template-follow-adr-0029.md -e .planning/todos/completed/2026-12-14-make-the-upstream-record-template-follow-adr-0029.md); test -z "$O" || { echo "changed outside the plan: $O"; m=1; }; W=$(git status --porcelain -- docs .planning/todos) || { echo "git status failed"; m=1; }; test -z "$W" || { echo "uncommitted besides the SUMMARY: $W"; m=1; }; test "$m" = 0 && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh</automated>
    Baselines, measured with the gate part of the command, in gate order (no SUMMARY exists at the base):
    - todos still pending: [HEAD=2 EXPECT==0 @650839f6]
    - completed todos with one Outcome heading: [HEAD=0 EXPECT==2 @650839f6]
    - Outcome literals 261216-neh and ADR-0030: [HEAD=absent EXPECT==present @650839f6]
    - SUMMARY sections missing: [HEAD=6 EXPECT==0 @650839f6]
    - ordinary artifacts that reference a template, missing from the SUMMARY: [HEAD=5 EXPECT==0 @650839f6]
    - paths changed outside the plan: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: a committed edit of the tooling page printed the changed-outside-the-plan line]
    - uncommitted files besides the SUMMARY: [HEAD=0 EXPECT==0 @650839f6 GUARD MUTATION: an uncommitted edit of the tooling page printed the uncommitted line]
    At 650839f6 the gate printed 19 problem lines and exited 1 in bash and zsh; in a throwaway clone with the target
    templates, both todo moves and a SUMMARY with the six sections and the five paths committed, it exited 0 in both.
  </verify>
  <done>The SUMMARY holds D-A to D-G as applied, the change map, the ADR-0029 answers for both templates with every
  finding and proposal, the three-part citation inventory with the record-class counts, the notes for the orchestrator
  and the Verification list; both todos are in `completed/` with an Outcome note and gone from `pending/`; only the
  declared files changed; the gate, `spotlessCheck` and the full `scripts/lint.sh` pass, and the Task 1 and Task 2 gates
  pass again on the final commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| owner ADRs to template text | A template sentence is cut because ADR-0030 or ADR-0031 owns its rule; a cut that drops a rule no owner states loses it |
| template to the records copied from it | Every new record starts from the record template, so a lost section shape or entry field spreads into later records |
| this item to the sibling items of batch 261216-nec | 261216-ned edits ADR-0030 and creates ADR-0044; 261216-nee and 261216-nef edit the files that copy template rules |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-neh-01 | Tampering | record template shape (front matter, lifecycle, markers, Contract bullets, CodeRabbit entry fields, six unchanged sections) | medium | mitigate | Task 1's gate compares every kept region with 650839f6 and checks the four entry-field literals; a scratch mutation of four kept places failed it |
| T-261216-neh-02 | Repudiation | rules the templates own alone (privacy, issue form, release-tag permalinks, "say so plainly") | medium | mitigate | D-C and D-E keep each once; Task 1 checks the privacy phrase and the kept Root cause and Prior reports sentences, Task 2 checks the issue-form sentence and that the record template holds the privacy phrase exactly once |
| T-261216-neh-03 | Tampering | citations that survive the sibling edit of ADR-0030 | low | mitigate | D-D cites plain ADR IDs without part names; the gates require the exact ADR ID sets {ADR-0030, ADR-0031} and {ADR-0030} |
| T-261216-neh-04 | Elevation of privilege | governed files and sibling files | medium | mitigate | Task 3's scope gate fails on any changed path outside the two templates, the two todo moves and this item's directory; no governed path is in scope; no command writes to GitHub |
| T-261216-neh-05 | Information disclosure | public template text | low | accept | Every kept sentence is already public in the templates or ADR-0030; no secret, token, path with a user name or account detail is added |
| T-261216-neh-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; Spotless, Vale, typos and the lint tools come from the pinned `mise.lock` |
</threat_model>

<verification>
- The Task 1 and Task 2 gates pass on their commits and again on the final commit; the Task 3 gate passes on the final
  commit.
- `mise x -- ./gradlew spotlessCheck --console=plain` ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` passes
  every step; a step that a local fallback skips is reported in the SUMMARY with the notice it printed.
- No Kotlin, Gradle or ADR file changes, so Qodana, `checkAdrs` and the architecture suites do not run;
  `checkUpstreamRecords` reads no template.
</verification>

<success_criteria>
- Each rule that the two templates restated is cited to its current owner (ADR-0030, or ADR-0031 for the advisory) and
  no longer restated; the rules the templates own are written once; the record and issue shapes are unchanged.
- The SUMMARY answers the ADR-0029 review question for both templates, maps every change, inventories the references
  and the sibling copies, and records the ADR-0013 Records-bullet finding for the orchestrator.
- Both todos are closed with Outcome notes; only the declared files changed; every gate passes.
</success_criteria>

<output>
Create `.planning/quick/261216-neh-make-the-upstream-issue-and-upstream-record-templates-follow/261216-neh-SUMMARY.md`
with the sections `## Decisions` (D-A to D-G as applied), `## Change map` (columns: Source at 650839f6, Rule, Owner now,
Form), `## ADR-0029 review` (per template: purpose sentence, questions 1 to 3, findings with proposals), `## Citations`
(the citations the templates carry; the ordinary artifacts that reference a template; the sibling copies; one count line
per record class), `## Notes for the orchestrator` (STATE.md lines 164 and 165, the ADR-0013 Records-bullet finding,
ADR-0044 not cited, the sibling copies, no governed path) and `## Verification`. Leave it uncommitted.
</output>
