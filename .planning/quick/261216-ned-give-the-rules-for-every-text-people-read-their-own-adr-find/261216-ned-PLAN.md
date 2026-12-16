---
phase: quick-261216-ned
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md
  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
  - .claude/skills/writing-for-readers/SKILL.md
  - .planning/quick/261216-ned-give-the-rules-for-every-text-people-read-their-own-adr-find/261216-ned-SUMMARY.md
autonomous: true

must_haves:
  truths:
    - "ADR-0044 (`docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md`) states the two rules on every text people read once, in their current form: the meaning rule (bullet Findings judged by their meaning, without the sentence on the brief of an upstream issue draft) and the clarity rule (bullet Clarity confirmed by the author alone, without the clause that applies it to the approval of an upstream text), with the driver and the two considered options that ADR-0030 held for them and every dated reason (UP-0031, UP-0032, the calibration on four texts, the removal of the ADR reader test)"
    - "ADR-0044 follows docs/templates/adr.md: front matter with status accepted, the execution day as date and the decision-makers of 2026-12-12; no aggregate subsection, no template comment, no `consulted` or `informed` key and no Markdown link; other records are named by plain-text ID only"
    - "ADR-0030 decides the upstream process only: the two bullets, their driver and their two options are gone; its part Reviews holds the bullet Review brief for an issue draft (what the brief of a fact pass on an upstream issue draft asks, with its UP-0031 reason) citing the meaning rule of ADR-0044; its Approval bullet cites ADR-0044 for where the clarity of an upstream text is confirmed; every other line is unchanged; it carries the execution day and a dated update note"
    - "`.claude/skills/writing-for-readers/SKILL.md` cites ADR-0044 instead of the ADR-0013 amendment of 2026-12-12 in its triage paragraph, and nothing else in the skill changes"
    - "The SUMMARY maps every moved, kept and dropped passage, answers the three review questions of ADR-0029 for ADR-0044, ADR-0030 and the skill, lists every place outside the planning history that states or cites the two rules with its owner and the item or todo that changes it, says that no todo is closed, and holds the Verification list"
    - "Only the files of `files_modified` change: no other ADR, template, skill, `docs/tooling.md`, `.claude/CLAUDE.md`, ROADMAP, PROJECT or STATE"
    - "`checkAdrs` reports nothing (docs/adr runs 0001 to 0044), and `spotlessCheck`, both architecture suites and the full `scripts/lint.sh` pass on the committed tree"
  artifacts:
    - path: "docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md"
      provides: "The two rules on every text people read, moved out of ADR-0030, in their current form"
      contains: "# ADR-0044: Review findings on texts people read are judged by their meaning, and only the author confirms clarity"
    - path: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      provides: "The upstream publication process with the brief of a fact pass on an upstream issue draft, citing ADR-0044 for both rules"
      contains: "Review brief for an issue draft"
    - path: ".claude/skills/writing-for-readers/SKILL.md"
      provides: "The triage paragraph citing ADR-0044"
      contains: "ADR-0044"
    - path: ".planning/quick/261216-ned-give-the-rules-for-every-text-people-read-their-own-adr-find/261216-ned-SUMMARY.md"
      provides: "The move map, the ADR-0029 answers, the citation inventory, the notes for the orchestrator and the Verification list"
      contains: "## Citations of the moved rules"
  key_links:
    - from: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      to: "docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md"
      via: "the Approval bullet, the bullet Review brief for an issue draft and the dated update note name ADR-0044 as a plain ID"
    - from: ".claude/skills/writing-for-readers/SKILL.md"
      to: "docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md"
      via: "the triage paragraph of section Reader pass in the reviews cites ADR-0044 as a plain ID"
    - from: "docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "the origin note under More Information names ADR-0030 as the record that held the rules until the split (a reason citation)"
---

<objective>
Give the rules for every text people read their own ADR (finding D-B of quick task 261216-ano). ADR-0030 decides how an
upstream text or patch is searched for, reviewed and published, yet two of its bullets in the part Reviews, Findings
judged by their meaning and Clarity confirmed by the author alone, cover texts that never leave the repository too:
decision documents, ADR sections and documentation pages. That breaks rule 1 of ADR-0029 (one purpose per artifact).

Move both bullets, with the driver and the two considered options that ADR-0030 holds for them, into the new record
`docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md` (ADR-0044, no other number), following
`docs/templates/adr.md`, stated once in their current form. ADR-0030 keeps what concerns upstream texts only: what the
brief of a fact pass on an upstream issue draft asks, and that the author's reading before the approval is where the
clarity of an upstream text is confirmed; it cites ADR-0044 by plain-text ID. Repoint the one citation in
`.claude/skills/writing-for-readers/SKILL.md` that still names an ADR-0013 amendment for a rule that now lives in
ADR-0044 (citation only). Apply the review question of ADR-0029 and list in the SUMMARY every other place that states or
cites the two rules, with the item or todo that owns its change. Edit no other file.

Purpose: a reader who asks how a review finding on any text is judged, or who confirms that a text is clear, finds one
record whose title says so, and ADR-0030 changes only when the upstream process changes.

Output: ADR-0044, the narrowed ADR-0030, the repointed skill citation, and the SUMMARY with the move map, the ADR-0029
answers, the citation inventory, the notes for the orchestrator and the Verification list.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md
@docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
@.planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Facts gathered at planning time (HEAD 650839f6, the batch base, 2026-12-16):

- Line map of `docs/adr/0030-upstream-publication-after-reviews-and-approval.md` (330 lines). Front matter 1-8 (`date`
  line 3, "2026-12-16"; `decision-makers` lines 4-7). Title 10. Context 12-25 (names no clarity rule). Decision Drivers
  27-34; line 34 is the driver of the clarity rule. Considered Options 36-50; lines 47-48 are the option of the meaning
  rule and lines 49-50 the option of the clarity rule. Decision Outcome 52-59 ("The decision has six parts").
  `### The approval gate` 61-74: the Approval bullet 66-69, whose last line ends with a parenthesised pointer to the part
  Reviews. `### Search first` 76-99. `### Texts for maintainers` 101-141. `### Reviews` 143-206: Fresh agent 145-146,
  Codex second opinion 147-154, Local CodeRabbit review 155-164, The CodeRabbit CLI and its version 165-174, Local
  CodeRabbit findings 175-182, the meaning bullet 183-193 and the clarity bullet 194-206. In the meaning bullet, lines
  187-189 up to "evidence chains." are the one sentence on the brief of an upstream issue draft (it starts with "So");
  its Why clause runs 189-193. In the clarity bullet, the clause after the semicolon on line 197 up to the end of the
  sentence on line 198 applies the rule to the approval of an upstream text. `### Pull request steps` 208-239.
  `### The contract of a fix` 241-287. `### Consequences` 289-298 (none is about the two rules). `### Confirmation`
  300-305. `## More Information` 307-330.
- Every phrase of the two bullets, the driver and the two options that the gates below look for was checked to occur in
  ADR-0030 at HEAD, with whitespace normalised. ADR-0030 has no Markdown link to another ADR except ADR-0013, and no file
  links into it.
- The Approval bullet (66-69) already says that the author's reading before the approval is where the clarity of an
  upstream text is confirmed, so the upstream application of the clarity rule is written once there.
- Origin: the meaning rule is the amendment of 2026-12-12 to ADR-0013 (author decision, quick task 261212-e7v), the
  clarity rule the second amendment of that day (quick task 261212-vcw). Quick task 261216-ano moved both into ADR-0030
  with their written scope and recorded finding D-B (`261216-ano-SUMMARY.md`, Decisions and ADR-0029 review). No pending
  todo holds D-B (checked with `grep` over `.planning/todos/pending/`), so this item closes no todo. No source states a
  revisit criterion for either rule.
- `.claude/skills/writing-for-readers/SKILL.md` has exactly one line with an ADR ID, line 111 of the triage paragraph,
  which cites the amendment of 2026-12-12 to ADR-0013 for the meaning rule. Quick task 261215-vhm kept the triage
  paragraph as the skill's own rule with that citation as a reason citation. The skill is self-contained with no links
  (quick task 261214-nzs), so it cites by plain-text ID.
- Places outside the planning history that state or cite the two rules at HEAD (`git grep` of Task 3, step 1): the
  upstream-contribution skill lines 44-47, 52-53 and 82 (sibling 261216-nef); `docs/tooling.md` lines 664-666, 726,
  733-734 and 761-764 (sibling 261216-nee); `docs/templates/upstream-issue.md` line 11 (sibling 261216-neh);
  `docs/templates/adr.md` lines 45-46 (the clarity rule for the aggregate subsection, "(author decision of 2026-12-12)",
  no sibling item and no pending todo); `.planning/ROADMAP.md` line 387 (the DOC-03 row restates the clarity rule) and
  `.planning/PROJECT.md` line 117 (a Key Decisions row gives it as the reason; sibling 261216-nek covers only line 150),
  neither covered; `.planning/STATE.md` line 134 (cites the second amendment of ADR-0013); `docs/adr/0029` lines 36-37
  (a Markdown link to ADR-0013, second amendment of 2026-12-12, for the clarity rule; a record, and a candidate for the
  repointing of sibling 261216-nel, whose right target is ADR-0044, not ADR-0030); `docs/adr/0013` lines 70-71 (says
  ADR-0030 decides publication with all the amendments) and 101-102 (its dated update note); `docs/adr/0025` line 162 (an
  unrelated amendment of 2026-12-12, a false positive of the date pattern); the records `.planning/RETROSPECTIVE.md`,
  `docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md` and `docs/upstream/0035-detekt-plugin-default-language-version.md`.
  `.claude/CLAUDE.md` and `.planning/codebase/` have no hit.
- `checkAdrs` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheck.kt`) requires the
  keys `status`, `date` and `decision-makers`, the title `# ADR-NNNN: <title>` with the file's number, the non-empty
  sections Context and Problem Statement, Considered Options and Decision Outcome, and numbers from 0001 without gaps. At
  HEAD `docs/adr/` runs 0001 to 0043 and `build/reports/governance/adrs.txt` is empty. ADR-0044 is reserved for this
  item, so the report stays empty when the item is correct. Sibling items cite ADR-0044 by plain-text ID only.
- Baselines at HEAD (2026-12-16): `mise x -- ./gradlew spotlessCheck --console=plain` and
  `mise x -- ./gradlew checkAdrs --console=plain` end `BUILD SUCCESSFUL`, and
  `mise x -- scripts/lint.sh vale typos link-cycles latin-script` passes 4 of 4 (link-cycles: 72 artifacts, no cycle).
- Formatting: Spotless formats `docs/` Markdown with Prettier 3.10.2 (`proseWrap: preserve`, `printWidth: 120`), so new
  prose is wrapped by hand at 120 columns and moved lines keep their wrapping; Spotless excludes `.planning` and
  `.claude`. Vale lints `docs/**/*.md` with the vendored Google style and the project style: British spelling, no first
  person, no future tense, no serial comma, ISO dates, "for example" instead of Latin abbreviations. The lint steps read
  `git ls-files`, so a new file is staged before they run.
- Governance: none of the plan's files is a governed path (`governance/governed-paths.txt` lists `docs/adr/**` among the
  files that checks read as data, and no `.claude/skills/` entry). `.claude/` is watched by the edit hooks of
  `.claude/settings.json`, which do not ask inside an agent worktree for a path that is not governed. Edit the skill and
  ADR-0030 with the Edit tool.

Decisions taken at planning (Claude's discretion, each with its reason):

- D-A. New file `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md`, title
  `# ADR-0044: Review findings on texts people read are judged by their meaning, and only the author confirms clarity`,
  which states the decision in one sentence (ADR-0029 rule 1). Front matter `status: "accepted"` (both rules were accepted
  on 2026-12-12 and the move changes neither), `date` the execution day, and
  `decision-makers: ["repository author (decisions of 2026-12-12, recorded by quick tasks 261212-e7v and 261212-vcw)"]`;
  no `consulted` or `informed`. No aggregate subsection: an aggregate design would decide this review question the same
  way (template rule).
- D-B. What moves and what stays. To ADR-0044: driver line 34; option lines 47-50; the meaning bullet without its
  sentence on the brief; the clarity bullet without its upstream clause; both bold labels; all reasons. Stays in
  ADR-0030: the sentence on the brief, as a bullet of its own with the label Review brief for an issue draft (the name it
  had in ADR-0013 on 2026-12-11) and its UP-0031 reason, citing the meaning rule of ADR-0044; and the Approval bullet,
  whose pointer to the part Reviews becomes a citation of ADR-0044. This is what the item calls the part that concerns
  upstream texts only.
- D-C. The upstream clause of the clarity bullet is dropped, not moved, because ADR-0030's Approval bullet already states
  it. Keeping it in ADR-0044 would copy a rule of ADR-0030 (rule 2) and make the owner point to one of its users (rule 3).
- D-D. The UP-0031 event of 2026-12-11 is the reason of the brief (ADR-0030) and of the meaning rule (ADR-0044), so both
  records cite it. A record ID and a date are reason citations (ADR-0029 rule 4), not a copied rule.
- D-E. ADR-0030 and ADR-0044 name each other by plain-text ID only, never by Markdown link (batch fact; ADR-0029, What
  the check reads). ADR-0044 holds no Markdown link at all.
- D-F. ADR-0044 has no Pros and Cons section and no revisit criterion: the template makes both optional, ADR-0030 held
  none for these options, the Why clauses carry the reasons, and no source states a revisit criterion.
- D-G. The skill change is the citation only, without rewrapping: line 111 keeps every other word. The triage sentence
  that follows it restates the meaning rule; quick task 261215-vhm kept it deliberately, so it is reported as a predating
  finding of ADR-0029 question 2 with a proposal, and not changed here.
- D-H. No todo is closed: the source of the item is a finding in a SUMMARY, and no pending todo holds it.
- D-I. Every other place that states or cites the two rules is listed, not edited (the sibling items own the tooling
  page, the upstream-contribution skill and the upstream templates; the rest goes to the notes for the orchestrator).
</context>

<planner_contributions>
- API Coverage Decision Checkpoint (`workflow.api_coverage_gate: true`): `api-coverage.cjs --json` over the item
  description returned `detected: false` (exit 1, no signal). The item integrates no external API, so no coverage matrix
  is written.
- Assumption-Delta Architecture Checkpoint (advisory): a quick-batch item has no ROADMAP phase, so
  `assumption-delta.cjs --json` ran over the item description and returned `detected: false`. Decision recorded below.
- Schema Push Detection Gate: no schema file is in scope (two Markdown records, one skill and a SUMMARY), so no push task
  is injected.
- Security (`workflow.security_enforcement: true`, ASVS level 1, block on high): the `<threat_model>` block below; no
  threat is rated high, so none blocks.
</planner_contributions>

<assumption_delta_decision>
- Primary noun: the decision record (an ADR), unchanged.
- Decision: no-change. Two rules move from one record into a new record of the same kind under the one-record-per-decision
  model of `docs/adr/`; no identity model, key or abstraction gains a second case, and no invariant test applies to a
  documentation move.
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: Create ADR-0044 with the two rules moved out of ADR-0030, end to end</name>
  <files>docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md, docs/adr/0030-upstream-publication-after-reviews-and-approval.md</files>
  <precondition>`git diff --quiet 650839f6 HEAD -- docs/adr/0030-upstream-publication-after-reviews-and-approval.md .claude/skills/writing-for-readers/SKILL.md` exits 0 and no file matches `docs/adr/0044-*`, so the line map of the context holds.</precondition>
  <read_first>
    - docs/adr/0030-upstream-publication-after-reviews-and-approval.md (the whole file, once)
    - docs/templates/adr.md (the whole file, once)
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md lines 1-40 and its More Information (the shape of a record split out of another)
    - .planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md sections Decisions and ADR-0029 review (finding D-B)
    - .claude/skills/writing-for-readers/SKILL.md sections The pattern and Check before showing a draft
  </read_first>
  <action>
The whole move happens first: the new record with every section, the moved text gone from ADR-0030, the upstream
remainder citing ADR-0044, and the gates. Line numbers are those of HEAD 650839f6.

0. Record the starting commit for the SUMMARY: `git rev-parse HEAD`.
1. Create `docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md` from `docs/templates/adr.md` per decision D-A:
   the front matter and the title exactly as D-A gives them; delete the template comment, the keys `consulted` and
   `informed`, the two Context subsection headings with their placeholder, the section Pros and Cons of the Options
   (decision D-F) and every placeholder.
2. Context and Problem Statement, two or three short paragraphs that go from what the reader knows to the question, in
   plain words and with plain-text IDs only. Content: the repository produces texts that people read, both those that
   leave it (the upstream kinds that the meaning bullet names) and those that stay (ADR sections, the repository's own
   pages and the decision documents for the author); agents draft them, and a fresh agent and Codex review them before
   the author reads them; every review returns findings, so two things need a rule: which findings change a text, and
   who decides that a text is clear. Name the two events that showed the need in one sentence each (a review brief that
   asked for evidence grew the issue draft of UP-0031 into a source analysis; a gate of model readers and judges could
   not tell good texts from bad ones in its calibration) and leave their details to the Why clauses. End with the
   question.
3. Decision Drivers, two bullets: "One rule for every text that people read, whether it leaves the repository or not.",
   then the driver of ADR-0030 line 34, word for word.
4. Considered Options: the two option bullets of ADR-0030 lines 47-50, word for word, in that order.
5. Decision Outcome. A chosen-option sentence that names both chosen options in the words of step 4 and gives the reason
   tied to the drivers, for example that a review then neither grows a text into an analysis nor cuts what its reader
   needs, and that no model verdict stands in for the author's reading. Then the two bullets, with their bold labels,
   meaning first so that "the meaning rule above" stays true:
   a. The meaning bullet: ADR-0030 lines 183-193 word for word, without the one sentence on lines 187-189 that starts
      with "So" and says what the brief of an upstream issue draft asks (it stays in ADR-0030, step 9). Its Why clause
      stays whole (decision D-D).
   b. The clarity bullet: ADR-0030 lines 194-206 word for word, without the clause after the semicolon on line 197 that
      applies the rule to the approval of an upstream text (decision D-C), so that the sentence ends with "when the
      author reads it."
6. `### Consequences`: Good, because one rule judges the findings on every text people read, so a review neither grows a
   text into an analysis nor cuts what its reader needs; Good, because no model verdict passes or blocks a text after
   a calibrated gate of model readers and judges failed on all four texts it was tried on; Bad, because the clarity of
   every text waits for the author's reading, which no check replaces.
7. `### Confirmation`: no build check or review gate confirms either rule, and none may for the second; the author's
   agent applies the meaning rule when it triages the findings of a review, and the author confirms the clarity of a
   text by reading it.
8. `## More Information`: an origin bullet, for example "Until <day> these rules were part of ADR-0030, which took them
   over from the two amendments of 2026-12-12 to ADR-0013 on 2026-12-16. Quick task 261216-ned moved them here because
   they cover texts that never leave the repository (ADR-0029, rule 1). This ADR supersedes that part of ADR-0030. The
   rules are stated in their current form, and no decision changed."; then "Decisions: the author decisions of
   2026-12-12, recorded by quick tasks 261212-e7v (the meaning rule) and 261212-vcw (the clarity rule)." No revisit
   bullet (decision D-F).
9. In ADR-0030, with the Edit tool, change exactly this and nothing else:
   a. Delete the driver line 34 and the option lines 47-50.
   b. Replace lines 183-206 (the two bullets) with one bullet, word for word: "- **Review brief for an issue draft.**
      The brief of the fresh agent and of Codex for an upstream issue draft asks them to check the facts, to cut what
      such a user would not write, and to add only what makes the meaning fuller or clearer for the reader, never
      analysis or evidence chains. Every finding on an upstream text is judged by the meaning rule of ADR-0044. Why: on
      2026-12-11 the issue draft of UP-0031 grew into a source analysis through two review rounds whose brief asked for
      evidence, and the author asked for a plain problem description.", wrapped at 120 columns with a two-space
      continuation indent like its neighbours.
   c. On line 69 replace the parenthesised pointer to the part Reviews with `(ADR-0044)`; lines 66-68 stay as they are.
   d. Set the front matter `date` to the execution day (YYYY-MM-DD).
   e. Append a last bullet to More Information, for example "Update of <day> (quick task 261216-ned): the two rules of
      2026-12-12 that cover every text people read, that review findings count by their meaning and that the author
      alone confirms clarity, moved to ADR-0044 with their driver, their two considered options and their reasons,
      because they also cover texts that never leave the repository (ADR-0029, rule 1). ADR-0044 supersedes that part of
      this record. This record keeps the brief of a fact pass on an upstream issue draft and the author's reading before
      the approval, and cites ADR-0044 for both rules. No decision changed." Plain-text IDs, no Markdown link (decision
      D-E).
10. Apply the check of `writing-for-readers` (section Check before showing a draft) to the sentences this task wrote in
    ADR-0044 (Context, drivers, chosen option, consequences, confirmation, origin note) and in ADR-0030 (the update
    note); the moved rules keep their words.
11. Stage both files (`git add`), so the lint steps see the new record, and run the gates below. If `spotlessCheck`
    fails, run `mise x -- ./gradlew spotlessApply --console=plain`, confirm with `git status --short` that only the two
    ADRs changed, and stage them again. Never run Prettier with `--write` on a file under `.planning/` or `.claude/`. If
    the sandbox refuses a gate chain because it mixes git with other commands, run the git command on its own and the
    rest unchanged.
12. Commit both files: `docs(261216-ned): move the rules for every text people read into ADR-0044`.
  </action>
  <verify>
    <automated>B=650839f6; F=docs/adr/0030-upstream-publication-after-reviews-and-approval.md; N=docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md; R=build/reports/governance/adrs.txt; D=$(date +%F); T=$(mktemp -d); has() { tr '\n' ' ' < "$2" | tr -s ' ' | grep -q -F -- "$1"; }; rhas() { awk -v s="$2" '$0 ~ s {f=1; print; next} f && /^##/{f=0} f' "$1" | tr '\n' ' ' | tr -s ' ' | grep -q -F -- "$3"; }; test -f "$N" && test "$(ls docs/adr | grep -c '^0044-')" = 1 && grep -qxF '# ADR-0044: Review findings on texts people read are judged by their meaning, and only the author confirms clarity' "$N" && grep -qxF 'status: "accepted"' "$N" && grep -qxF "date: \"$D\"" "$N" && grep -qxF 'decision-makers: ["repository author (decisions of 2026-12-12, recorded by quick tasks 261212-e7v and 261212-vcw)"]' "$N" && ! grep -q -F '<!--' "$N" && ! grep -q -E '^### (Coming from aggregates|In this project)' "$N" && ! grep -q -E '^(consulted|informed):' "$N" && ! grep -q -F '](' "$N" && ! grep -q -F '## Pros and Cons of the Options' "$N" && ( for p in '## Context and Problem Statement' '## Decision Drivers' '## Considered Options' '## Decision Outcome' '### Consequences' '### Confirmation' '## More Information' '**Findings judged by their meaning.**' '**Clarity confirmed by the author alone.**' 'One rule for every text that people read, whether it leaves the repository or not.' 'No model decides whether a text is clear.' 'Review findings on a text that count when they make the meaning fuller or clearer (chosen), versus findings that only correct facts and never grow the text.' 'Reviews that give findings only, with the author confirming that a text is clear (chosen), versus a gate in which model readers and judges decide whether a text is clear.' 'One rule judges every review finding on a text that people read: an upstream issue draft, comment, forum post or pull request text, and equally a decision document, an ADR section or a documentation page.' 'A finding counts when the change makes the meaning fuller or clearer for the reader, with no length norm in either direction.' 'The analysis, the evidence chains and the history of the work stay in the record.' 'An evidence chain does not make the meaning clearer for a user who hit the problem, so the rule rejects it.' 'whose forum topic named every gray zone so that the maintainers saw the full scope' 'No check, review or gate lets a model decide whether a text is clear.' 'reader-role reviews by Claude (the fresh agent) and Codex give findings only, never a verdict, on every text they cover: upstream issue, comment, forum post and pull request drafts, decision documents, ADR sections for readers and documentation pages.' 'The clarity of a text is confirmed by the author alone, when the author reads it.' 'The author'"'"'s agent still judges each finding by the meaning rule above.' 'was calibrated on four texts' 'so the gate failed all four' 'which is too little to rely on' '`scripts/adr/reader-test.sh`' '`scripts/adr/shape-check.sh` stays, because it checks by fixed rules and no model judges anything there.' 'UP-0031' 'UP-0032' 'ADR-0030' 'ADR-0029' '261216-ned' '261212-e7v' '261212-vcw'; do has "$p" "$N" || { echo "ADR-0044 lacks: $p"; exit 1; }; done ) && ( for p in 'reading before the approval' 'So the brief' 'to cut what such a user would not write'; do has "$p" "$N" && { echo "ADR-0044 keeps: $p"; exit 1; }; done; exit 0 ) && git show "$B:$F" > "$T/base" && sed -n '1,2p;4,33p;35,46p;51,68p;70,182p;207,330p' "$T/base" > "$T/kept" && ! grep -v -x -F -f "$F" "$T/kept" && grep -qxF "date: \"$D\"" "$F" && ( for p in '**Findings judged by their meaning.**' '**Clarity confirmed by the author alone.**' 'No model decides whether a text is clear.' '(part Reviews)' 'lost-thread' 'reader-test.sh' 'documentation page' 'One rule judges every review finding'; do has "$p" "$F" && { echo "ADR-0030 keeps: $p"; exit 1; }; done; exit 0 ) && rhas "$F" '^### Reviews' '**Review brief for an issue draft.** The brief of the fresh agent and of Codex for an upstream issue draft asks them to check the facts, to cut what such a user would not write, and to add only what makes the meaning fuller or clearer for the reader, never analysis or evidence chains.' && rhas "$F" '^### Reviews' 'Every finding on an upstream text is judged by the meaning rule of ADR-0044.' && rhas "$F" '^### Reviews' 'on 2026-12-11 the issue draft of UP-0031 grew into a source analysis through two review rounds whose brief asked for evidence, and the author asked for a plain problem description.' && rhas "$F" '^### The approval gate' 'clarity of an upstream text is confirmed (ADR-0044).' && awk '/^## More Information/{m=1} m' "$F" | grep -q -F '261216-ned' && awk '/^## More Information/{m=1} m' "$F" | grep -q -F 'ADR-0044' && ! grep -q -F '](0044' "$F" && rm -r "$T" && mise x -- ./gradlew spotlessCheck --console=plain && mise x -- scripts/lint.sh vale typos link-cycles latin-script && { rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain && test -f "$R" && test ! -s "$R"; }</automated>
    <!-- planner-discipline-allow: to cut what such a user would not write -->
    <!-- planner-discipline-allow: reading before the approval -->
    <!-- ADR-0044 file, title, front matter, required sections, the moved bullets, driver, options and reasons, the new driver and the origin IDs: [HEAD=absent EXPECT==present @650839f6] -->
    <!-- in ADR-0044 the upstream approval clause, the brief sentence, any Markdown link, the template comment, aggregate headings, consulted/informed, Pros and Cons: [HEAD=absent EXPECT==absent @650839f6 GUARD MUTATION: moving the two bullets whole turns the gate red] -->
    <!-- lines of ADR-0030 outside the moved ones (1-2, 4-33, 35-46, 51-68, 70-182, 207-330) still present verbatim, out of 299: [HEAD=299 EXPECT==299 @650839f6 GUARD MUTATION: deleting or rewording any kept line turns the gate red] -->
    <!-- in ADR-0030 the bold label of the meaning bullet (1), of the clarity bullet (1), driver line 34 (1), the pointer to the part Reviews (1), lost-thread (1), reader-test.sh (1), documentation page (2), the first sentence of the meaning rule (1): [HEAD>=1 each EXPECT==0 @650839f6] -->
    <!-- in ADR-0030 the bullet Review brief for an issue draft, the citation of the meaning rule of ADR-0044, the UP-0031 reason in part Reviews, the ADR-0044 citation in the Approval bullet, the update note with 261216-ned and ADR-0044 (ADR-0044 count 0 and label count 0 at HEAD): [HEAD=absent EXPECT==present @650839f6] -->
    <!-- spotlessCheck, the four lint steps and checkAdrs (empty report) pass at HEAD; after the edit the report stays empty because 0044 follows 0043 -->
  </verify>
  <done>ADR-0044 exists with every required section and states the meaning rule and the clarity rule once, in their
  current form, with their driver, options and reasons and no upstream-only clause; ADR-0030 no longer holds either rule,
  keeps the brief of a fact pass on an upstream issue draft as its own bullet citing ADR-0044, cites ADR-0044 in its
  Approval bullet, keeps every other line and carries the execution day and a dated update note; `spotlessCheck`, Vale,
  typos, link-cycles and latin-script pass; `checkAdrs` reports nothing; one commit holds both files.</done>
</task>

<task type="auto">
  <name>Task 2: Cite ADR-0044 in the triage paragraph of writing-for-readers</name>
  <files>.claude/skills/writing-for-readers/SKILL.md</files>
  <read_first>
    - .claude/skills/writing-for-readers/SKILL.md lines 90-121 (section Reader pass in the reviews)
  </read_first>
  <action>
1. Confirm that the skill holds exactly one ADR citation: `grep -n -E 'ADR-[0-9]{4}|amendment' .claude/skills/writing-for-readers/SKILL.md`
   prints line 111 only. If it prints more, stop and report: the item repoints only citations of ADR-0013 amendments for
   rules that now live in ADR-0030 or ADR-0044, and the plan knows of one.
2. With the Edit tool, on line 111 replace `(ADR-0013, amendment of 2026-12-12)` with `(ADR-0044)` (decision D-G).
   Change no other character: no rewrapping of the shortened line, no change to the triage sentence that follows. The
   skill is not formatted by Spotless; never run Prettier on it.
3. Run the gate below and commit the file: `docs(261216-ned): cite ADR-0044 in the triage of writing-for-readers`.
  </action>
  <verify>
    <automated>B=650839f6; S=.claude/skills/writing-for-readers/SKILL.md; T=$(mktemp -d); git show "$B:$S" > "$T/base" && sed 's/(ADR-0013, amendment of 2026-12-12)/(ADR-0044)/' "$T/base" | diff - "$S" && rm -r "$T" && test "$(grep -c -F 'ADR-0044' "$S")" = 1 && test "$(grep -c -F 'ADR-0013' "$S")" = 0 && test "$(grep -c -E 'ADR-[0-9]{4}' "$S")" = 1 && mise x -- scripts/lint.sh editorconfig typos latin-script link-cycles</automated>
    <!-- planner-discipline-allow: ADR-0013 -->
    <!-- lines of the skill that differ from the base with only the citation substituted (line 111 at HEAD): [HEAD=1 EXPECT==0 @650839f6] -->
    <!-- ADR-0044 lines in the skill: [HEAD=0 EXPECT==1 @650839f6]; ADR-0013 lines: [HEAD=1 EXPECT==0 @650839f6] -->
    <!-- lines with any ADR ID in the skill: [HEAD=1 EXPECT==1 @650839f6 GUARD MUTATION: a second citation added to the skill turns the gate red] -->
    <!-- the four lint steps pass at HEAD -->
  </verify>
  <done>The triage paragraph of `writing-for-readers` cites ADR-0044 as a plain ID, the skill differs from the base in
  that citation only, the four lint steps pass, and one commit holds the file.</done>
</task>

<task type="auto">
  <name>Task 3: Answer the ADR-0029 review, list every place that states or cites the two rules, and verify</name>
  <files>.planning/quick/261216-ned-give-the-rules-for-every-text-people-read-their-own-adr-find/261216-ned-SUMMARY.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 80-98 and 165-179 (the four rules, the direction of a link, the review question)
    - .planning/quick/261216-k8y-make-adr-0014-follow-adr-0029-todo-planning-todos-pending-20/261216-k8y-SUMMARY.md (the form of the move map, the review answers and the citation tables)
  </read_first>
  <action>
1. Inventory: run
   `git grep -n -i -F -e 'fuller or clearer' -e 'findings only' -e 'author alone' -e 'confirmed by the author' -e 'whether a text is clear' -e 'amendment of 2026-12-12' -e 'author decision of 2026-12-12' -e 'no length norm' -e 'lets a model decide' -e 'model decides' -e 'ADR-0030' -e '0030-upstream-publication' -e 'ADR-0044' -- . ':!docs/adr/0030-upstream-publication-after-reviews-and-approval.md' ':!docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md' ':!.planning/quick' ':!.planning/todos' ':!.planning/phases' ':!.planning/quick-batches' ':!.planning/debug' ':!.planning/research' ':!.planning/notes' ':!.planning/seeds' ':!.planning/spikes'`
   and read each hit in its context. In the SUMMARY section `## Citations of the moved rules`, give one table with the
   file and line (the full repository-relative path as `git grep` prints it, because the gate looks for that path),
   what the line states or cites, the owner now (ADR-0044, ADR-0030 for the brief, or none for a false positive) and who
   owns the change: sibling 261216-nef (`.claude/skills/upstream-contribution/SKILL.md`), sibling 261216-nee
   (`docs/tooling.md`), sibling 261216-neh (`docs/templates/upstream-issue.md`), this item (the skill line 111, done),
   or "none" with the reason (`docs/templates/adr.md`, `.planning/ROADMAP.md`, `.planning/PROJECT.md`,
   `.planning/STATE.md`, the records `docs/adr/0013-upstream-records-and-workaround-markers.md`,
   `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md`, `.planning/RETROSPECTIVE.md` and the two
   upstream records, and the false positive `docs/adr/0025-uuidv7-identifiers-from-one-generator.md`). Mark a copy of a
   rule (text that restates it) apart from a citation (an ID or a date that points to it). The planning facts list the
   expected hits; classify any further hit the same way. Count the hits in the excluded planning history per directory
   and leave them as they are (ADR-0029 rule 4). Edit none of these files.
2. Answer the three review questions of ADR-0029 (Confirmation) with yes or no, each with one sentence of purpose, in
   the SUMMARY section `## ADR-0029 review`, for ADR-0044, for ADR-0030 and for `writing-for-readers`. Expected answers
   to check, not to copy: ADR-0044 yes, yes, yes (it links nothing, and its origin note names ADR-0030 as a reason);
   ADR-0030 yes for question 1 now, yes for question 2 (the brief's wording is the brief's own, decision D-B), yes for
   question 3 (it cites the owner of what it uses, ADR-0044, and links ADR-0013 as before); `writing-for-readers` no
   for question 2, predating: the triage sentence after line 111 restates the meaning rule of ADR-0044, kept on purpose
   by quick task 261215-vhm; propose to reduce it to a use of the rule (for example "judges every finding by the meaning
   rule of ADR-0044") with its four bullets kept as the skill's working detail, for the author to decide. A "no" that
   this plan caused (a copy, a Markdown link between the two records, a rule stated twice, an upstream-only clause in
   ADR-0044) is fixed in a new commit `docs(261216-ned): <what it fixes>` before the SUMMARY is written. A "no" that
   predates the plan is reported with its owner, unfixed. A "no" is a finding, never a verdict on whether a text is
   clear.
3. Write the SUMMARY with `status: complete` in its front matter and these sections:
   - `## Decisions`: decisions D-A to D-I as applied, with the starting commit of Task 1.
   - `## Move map`: every passage of ADR-0030 that moved, stayed, was replaced or was dropped, by its line at 650839f6,
     with its destination and form (verbatim, verbatim without a named sentence or clause, replaced by a citation of
     ADR-0044, dropped with the reason of decision D-C), and the one changed line of the skill.
   - `## ADR-0029 review` and `## Citations of the moved rules` from steps 1 and 2.
   - `## Notes for the orchestrator`: no todo is closed (decision D-H); `checkAdrs` passes in this worktree with an
     empty report, and the sibling worktrees pass without ADR-0044 because 0044 lies past their last number; the
     `docs/adr/0029` lines 36-37 link to ADR-0013 for the clarity rule, which now lives in ADR-0044, so sibling 261216-nel
     should repoint it to ADR-0044 and not to ADR-0030 if it takes the line; `docs/templates/adr.md` lines 45-46,
     `.planning/ROADMAP.md` line 387 and `.planning/PROJECT.md` line 117 restate the clarity rule and no sibling item or
     pending todo covers them; `.planning/STATE.md` line 134 cites the second amendment of ADR-0013; the pointer of
     `docs/adr/0013` lines 70-71 still says ADR-0030 holds all the amendments, and a reader reaches ADR-0044 through the
     update note of ADR-0030; the predating finding on the skill's triage sentence, which no todo owns.
   - `## Verification`: the list of `verify-touched-modules` section 7 (command, result, commit) for the commands of
     step 4.
4. Verify on the committed tree per `verify-touched-modules`: the gate below runs
   `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
   (`BUILD SUCCESSFUL`; the architecture suites run because `docs/adr/` changed) with an empty
   `build/reports/governance/adrs.txt`, and `mise x -- scripts/lint.sh` with every step (report a local fallback that
   skips a step with the notice it printed). No Kotlin or Gradle file changes, so Qodana does not run. Fix a failure at
   its cause in a new commit, with no suppression and no relaxed check. Never run Prettier with `--write` on
   `.planning/` files.
5. Do not commit the SUMMARY: in a quick batch the orchestrator commits it after the merge. The untracked SUMMARY does
   not stop the `eol` step, which compares tracked files only. Do not edit `.planning/STATE.md`.
  </action>
  <verify>
    <automated>S=.planning/quick/261216-ned-give-the-rules-for-every-text-people-read-their-own-adr-find/261216-ned-SUMMARY.md; R=build/reports/governance/adrs.txt; test -f "$S" && grep -q -E '^status: complete' "$S" && ( for s in '## Decisions' '## Move map' '## ADR-0029 review' '## Citations of the moved rules' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" || { echo "SUMMARY lacks section: $s"; exit 1; }; done ) && ( for p in 'ADR-0044' 'ADR-0030' 'writing-for-readers' '261216-nel' '261215-vhm'; do grep -q -F -- "$p" "$S" || { echo "SUMMARY lacks: $p"; exit 1; }; done ) && L=$(git grep -l -i -F -e 'fuller or clearer' -e 'findings only' -e 'author alone' -e 'confirmed by the author' -e 'whether a text is clear' -e 'amendment of 2026-12-12' -e 'author decision of 2026-12-12' -e 'no length norm' -e 'lets a model decide' -e 'model decides' -e 'ADR-0030' -e '0030-upstream-publication' -e 'ADR-0044' -- . ':!docs/adr/0030-upstream-publication-after-reviews-and-approval.md' ':!docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md' ':!.planning/quick' ':!.planning/todos' ':!.planning/phases' ':!.planning/quick-batches' ':!.planning/debug' ':!.planning/research' ':!.planning/notes' ':!.planning/seeds' ':!.planning/spikes') && test -n "$L" && printf '%s\n' "$L" | ( ok=0; while IFS= read -r p; do grep -q -F -- "$p" "$S" || { echo "SUMMARY misses $p"; ok=1; }; done; exit $ok ) && H=$(git log --format=%H -E --grep='^docs\(261216-ned\)') && test "$(printf '%s\n' "$H" | sed '/^$/d' | wc -l | tr -d ' ')" -ge 2 && G=$(git log --format= --name-only -E --grep='^docs\(261216-ned\)') && ! printf '%s\n' "$G" | sed '/^$/d' | sort -u | grep -v -x -E 'docs/adr/0030-upstream-publication-after-reviews-and-approval\.md|docs/adr/0044-findings-by-meaning-and-clarity-by-the-author\.md|\.claude/skills/writing-for-readers/SKILL\.md|\.planning/quick/261216-ned-[^/]+/261216-ned-(PLAN|SUMMARY)\.md' && B=$(git log --reverse --format=%H -E --grep='^docs\(261216-ned\)') && B=$(printf '%s\n' "$B" | sed '/^$/d' | head -1) && test -n "$B" && git diff --quiet "$B^" HEAD -- docs/tooling.md docs/templates docs/upstream .claude/CLAUDE.md .claude/skills/upstream-contribution .planning/ROADMAP.md .planning/PROJECT.md .planning/STATE.md .planning/codebase .planning/todos scripts governance && DD=$(git diff --name-only "$B^" HEAD -- docs .claude) && test -z "$(printf '%s\n' "$DD" | sed '/^$/d' | grep -v -x -E 'docs/adr/0030-upstream-publication-after-reviews-and-approval\.md|docs/adr/0044-findings-by-meaning-and-clarity-by-the-author\.md|\.claude/skills/writing-for-readers/SKILL\.md')" && { rm -f "$R"; mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && test -f "$R" && test ! -s "$R"; } && mise x -- scripts/lint.sh</automated>
    <!-- SUMMARY with status complete, its six sections and the IDs it must discuss: [HEAD=absent EXPECT==present @650839f6] -->
    <!-- every file that states or cites the two rules outside the planning history and the two ADRs (14 files at HEAD: two skills, PROJECT, RETROSPECTIVE, ROADMAP, STATE, ADR-0013, ADR-0025, ADR-0029, the ADR and upstream-issue templates, docs/tooling.md, two upstream records) named in the SUMMARY: [HEAD=absent EXPECT==present @650839f6] -->
    <!-- item commits (Task 1, Task 2, any review fix; the orchestrator commits the SUMMARY): [HEAD=0 EXPECT>=2 @650839f6] -->
    <!-- files of item commits outside the declared set, and changes since the first item commit's parent to the sibling files, other templates, upstream records, CLAUDE.md, ROADMAP, PROJECT, STATE, codebase map, todos, scripts, governance and any docs or .claude file but the three declared: [HEAD=absent EXPECT==absent @650839f6 GUARD MUTATION: any edit of these paths turns the gate red] -->
    <!-- spotlessCheck, checkAdrs (empty report), both architecture suites and the full lint pass at HEAD -->
  </verify>
  <done>The SUMMARY maps every moved, kept, replaced and dropped passage, answers the ADR-0029 review question for
  ADR-0044, ADR-0030 and the skill, lists and classifies every place that states or cites the two rules with the owner of
  its change, holds the notes for the orchestrator and the Verification list; every gate passes on the committed tree;
  the SUMMARY is left uncommitted.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| decision record to binding rules | ADR-0044 becomes the owner of how review findings on every text are judged and who confirms clarity; ADR-0030 stays the owner of the upstream gate; contributors and later tasks follow what they say |
| upstream publication gate | ADR-0030's approval gate decides what may leave the repository under the author's name; the move must not loosen it |
| executor worktree to excluded paths | The item may edit only its two ADRs, one line of one skill and its SUMMARY; sibling items own the tooling page, the upstream-contribution skill and the upstream templates |
| documentation to the public repository | The two ADRs, the skill and the SUMMARY become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-ned-01 | Tampering | the two rules in ADR-0044 | medium | mitigate | Task 1 gates every sentence, option, driver and reason of the moved bullets by phrase in ADR-0044 and gates absent only the two passages that decisions D-B and D-C keep in ADR-0030, so a rule cannot be lost or reworded in the move |
| T-261216-ned-02 | Tampering | ADR-0030 approval gate and reviews | medium | mitigate | Task 1's kept-lines guard requires all 299 lines outside the moved ones to stay verbatim (the approval, self-contained, verified and disclosure bullets, the search, the other reviews, the pull request steps and the contract), and the Approval bullet's clarity sentence is gated present with its ADR-0044 citation |
| T-261216-ned-03 | Repudiation | citations of the moved rules | low | mitigate | Task 3 lists every place that states or cites the two rules with the item or todo that changes it, checked by its gate against `git grep -l`, and the notes name the places that no sibling item or todo covers |
| T-261216-ned-04 | Tampering | sibling files | low | mitigate | Task 2's diff gate allows only the citation change in the skill, and Task 3's scope gate fails on any change to the sibling files, other templates, upstream records, `.claude/CLAUDE.md`, ROADMAP, PROJECT, STATE, todos, scripts or governance |
| T-261216-ned-05 | Information disclosure | ADR-0044 and SUMMARY | low | accept | The texts name rules, IDs, dates and file paths only, and no command output with environment values goes into the SUMMARY; gitleaks runs in the pre-commit hook and `scripts/lint.sh` |
| T-261216-ned-SC | Tampering | package installs | low | accept | The plan installs no npm, pip or cargo package; Spotless runs the Prettier version of the catalog that every build already uses |
</threat_model>

<verification>
- Task gates: each task's automated verify passes on its commit; Task 3's on the final commit.
- Content: ADR-0044 holds the meaning rule and the clarity rule once, in their current form, with their driver, options,
  reasons, consequences, confirmation and origin note, and names other records by plain-text ID only; ADR-0030 holds the
  upstream process only, keeps the brief of a fact pass on an upstream issue draft and the author's reading before the
  approval, cites ADR-0044 for both rules and carries the execution day and a dated update note; the skill cites
  ADR-0044 in its triage paragraph and is otherwise unchanged.
- Gates on the committed tree:
  `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL` with an empty `build/reports/governance/adrs.txt`; `mise x -- scripts/lint.sh` passes with
  every step.
- Scope: only the declared files change.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- A reader who asks how a review finding on any text is judged, or who confirms that a text is clear, finds one record,
  ADR-0044, whose title says so, and ADR-0030 answers only how an upstream text or patch is searched for, reviewed and
  published.
- No rule of either record is lost, weakened or stated twice in the move; the upstream application of each rule is
  written once, in ADR-0030, and cites ADR-0044.
- The skill `writing-for-readers` cites the owner of the rule it uses.
- The SUMMARY lists every other place that states or cites the two rules, with the item or todo that changes it, and
  answers the ADR-0029 review question for the three changed artifacts.
- Every gate passes on the committed tree, and `checkAdrs` reports nothing.
</success_criteria>

<output>
Create `.planning/quick/261216-ned-give-the-rules-for-every-text-people-read-their-own-adr-find/261216-ned-SUMMARY.md`
when done
</output>
