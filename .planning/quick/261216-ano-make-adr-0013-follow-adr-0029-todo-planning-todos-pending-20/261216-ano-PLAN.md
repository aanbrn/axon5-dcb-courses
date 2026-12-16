---
phase: quick-261216-ano
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
  - docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md
  - .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md
  - .planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-adr-0013-follow-adr-0029.md
autonomous: true

must_haves:
  truths:
    - "ADR-0030 states every rule of the former section Publication (UPS-03) of ADR-0013 and of all its dated amendments, the two of 2026-12-12 included, once, in its current form, each with the dated event that is its reason, and carries no amendment history"
    - "ADR-0031 states the dependency-update advisory (UPS-04, D-32) with its considered options, consequences, confirmation and the mise-key rule of 2026-12-01 in its current form"
    - "ADR-0013 decides only records, markers and `checkUpstreamRecords`: its section Records and markers and the subsection Records and two-way markers are byte-identical to commit 39501581, its Considered Options and Confirmation are the base minus exactly the advisory bullet, its headings Publication (UPS-03) and The dependency-update advisory each hold one pointer that cites the new ADR by ID, and its front matter date and a dated update note record the move"
    - "docs/adr/ in this item's worktree runs 0001 to 0031 without a gap, ADR-0030 and ADR-0031 follow docs/templates/adr.md, and `checkAdrs` passes"
    - "No document that copies the moved rules changes (the tooling page, the skills, the templates, ADR-0029, STATE.md); the SUMMARY lists every file that cites ADR-0013, with the cited rule, its new owner and the pending todo that repoints it"
    - "The SUMMARY answers the three review questions of ADR-0029 for ADR-0013, ADR-0030 and ADR-0031"
    - "The todo is in .planning/todos/completed/ with an Outcome note and no longer in .planning/todos/pending/"
  artifacts:
    - path: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      provides: "The upstream publication process: approval gate, search first, texts for maintainers, reviews and their findings, pull request steps, the contract of a fix"
      contains: "# ADR-0030: "
    - path: "docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md"
      provides: "The CI advisory that names the records a dependency update may make removable"
      contains: "# ADR-0031: "
    - path: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      provides: "Records, two-way markers and checkUpstreamRecords, with pointers to the two new ADRs"
      contains: "ADR-0031"
    - path: ".planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md"
      provides: "Decisions, move map, ADR-0029 review, citations to repoint, notes for the orchestrator, verification"
      contains: "## Citations of moved rules"
  key_links:
    - from: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      to: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      via: "a Markdown link where a publication rule uses the record format (the draft kept in the record, the section Prior reports, what counts for `reported`)"
    - from: "docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md"
      to: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      via: "a Markdown link where the advisory uses the `product` key, the `status` and the Removal criteria section of a record"
    - from: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "plain-text citations of ADR-0030 and ADR-0031 in the two stub headings and the update note, reason citations under rule 4 of ADR-0029, never links back to a user"
---

<objective>
Make ADR-0013 follow ADR-0029 (todo `.planning/todos/pending/2026-12-14-make-adr-0013-follow-adr-0029.md`). The todo
finds three purposes in ADR-0013: records and markers (change with `checkUpstreamRecords`), the dependency-update
advisory (changes with the update flow) and publication (changes with the writing and review process). Move the
section Publication (UPS-03) with all its dated amendments into ADR-0030, and the dependency-update advisory into
ADR-0031. Each new ADR states its rules once, in their current form, with the dated event behind each rule as its reason
and no amendment history, and supersedes the moved part. ADR-0013 keeps records, markers and `checkUpstreamRecords` and
cites both new ADRs by ID. No document that copies the moved rules is edited; the SUMMARY lists every citation that a
later task repoints. The review question of ADR-0029 is applied to all three ADRs, and the todo is closed.

Decisions that bind this plan:

- D-A (orchestrator decision of 2026-12-16): create both new ADRs, ADR-0030 for publication and ADR-0031 for the
  advisory, because under rule 1 of ADR-0029 the advisory is a purpose of its own, and because `checkAdrs` requires the
  numbering without gaps across the batch, whose sibling items create 0032 to 0035. The record format keeps the `product`
  key, which names exactly the version sources the advisory compares; ADR-0031 links ADR-0013 for it, so a new pin
  source changes ADR-0013's Records bullet and ADR-0031 together (the SUMMARY records this coupling).
- D-B: the two rules of 2026-12-12 (a review finding on a text people read counts when it makes the meaning fuller or
  clearer; reader-role reviews give findings only and the author alone confirms clarity) move with the section into
  ADR-0030, as the item says. Their written scope also covers texts that never leave the repository (decision documents,
  ADR sections, documentation pages); Task 3 reports this as a finding of question 1 of ADR-0029 with a proposal, since
  this item may use no other ADR number.
- D-C: ADR-0030 owns what the brief of a fact pass on an upstream issue draft asks; the reader-pass brief stays with the
  project skill that owns it; the copies in the tooling page, the upstream-contribution skill and the issue template are
  repointed by their own pending todos. Recorded in the SUMMARY only.

`checkAdrs` and this item's worktree: 0030 and 0031 follow 0029 directly, so the numbering in this worktree has no gap
and `checkAdrs` passes here. A sibling worktree, which holds 0032 to 0035 without 0030 and 0031, fails it alone; the
merged batch passes. The gates of this plan therefore keep `checkAdrs`.

Purpose: one ADR, one reason to change (ADR-0029 rule 1), and one owner per rule (rule 2), so that a refinement of the
upstream writing and review process or of the update flow no longer amends the ADR of the record check.

Output: ADR-0030 and ADR-0031, a narrowed ADR-0013, the todo in `completed/` with an Outcome note, and the SUMMARY.
</objective>

<planner_contributions>
- API Coverage Decision Checkpoint: detector run on the item description, `{"detected":false}` (exit 1, a real
  negative). The work moves documentation and integrates no external API or SDK. No coverage matrix.
- Assumption-Delta Architecture Checkpoint: `assumption-delta scan 261216-ano` returned
  `{"skipped":true,"reason":"phase_unresolved"}`, because a quick-batch item has no ROADMAP phase section. Not raised.
- Schema Push Detection Gate: no ORM schema file is in scope. Skipped.
- Security: the threat model below uses ASVS level 1 and blocks on `high`; no threat is left open at `high`.
</planner_contributions>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-14-make-adr-0013-follow-adr-0029.md
@docs/adr/0013-upstream-records-and-workaround-markers.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Base commit of the plan: 39501581 (the batch base). Line numbers below refer to ADR-0013 at that commit.

File names, fixed so that `files_modified` holds:

- ADR-0030: `docs/adr/0030-upstream-publication-after-reviews-and-approval.md`, title
  `# ADR-0030: Upstream texts and patches are published only after reviews and the author's approval`.
- ADR-0031: `docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md`, title
  `# ADR-0031: A dependency update names the upstream workarounds that it may make removable`.

Move map (source in ADR-0013 at 39501581, destination, form):

- Context, lines 17-19: the clause on the reminder at a dependency update goes to the ADR-0031 Context, the clause on
  when a defect is reported upstream to the ADR-0030 Context; ADR-0013 keeps "how records and code stay consistent" as
  its one question.
- Decision Drivers: line 25 (the update surfaces removable workarounds) goes verbatim to ADR-0031, line 26 (approval
  before anything reaches a third party) verbatim to ADR-0030; lines 23, 24 and 27 stay.
- Considered Options, lines 33-34 (the targeted CI check versus a pull request comment versus a static note): ADR-0031
  Considered Options, one bullet per option, named as the three Pros and Cons headings of lines 397-411 name them.
  Lines 31-32 and 35 stay unchanged.
- Decision Outcome, lines 39-40: ADR-0013's chosen option becomes "records and two-way markers", with its reason cut to
  the checks that fail the build at the introducing commit; the reminder half becomes ADR-0031's reason.
- Lines 42-67, section Records and markers: stays byte-identical, the Records bullet with its words on what the advisory
  matches included.
- Lines 69-79, section The dependency-update advisory (UPS-04, D-32): the paragraph moves verbatim into ADR-0031
  Decision Outcome; ADR-0013 keeps the heading with one pointer sentence. The change of 2026-12-01 (lines 427-430) becomes
  the reason of the mise-key rule in ADR-0031: before it, a mise bump changed no key, so a record about mise itself, such
  as UP-0019, never showed.
- Lines 81-365, section Publication (UPS-03), into ADR-0030 Decision Outcome, in six parts (below). ADR-0013 keeps the
  heading with one pointer sentence.
  - Lines 83-89, the approval rule and the draft kept in the record: part "The approval gate". The list of the first
    published batch and of the per-record statuses (UP-0001 to UP-0013) states no rule; each record holds its own status
    and links, so it is dropped.
  - Lines 91-97, the Discourse posting rule of 2026-11-25: part "Texts for maintainers", with its reason.
  - Lines 99-127, pull request steps 1 to 7 (2026-11-27): part "Pull request steps", each step in its current form with
    the cross-references to later amendments resolved into the step: step 2 holds the search (pointing to part "Search
    first") and the read of shared code first; step 4 holds the committed IDE profile and the planted probe; step 5 holds
    the stop to ask about scope; step 7 holds the approval, the disclosure and the re-request of a CHANGES_REQUESTED
    review. Reason: the first upstream code contribution, the fix for AxonIQ/AxonFramework#5328, 2026-11-27.
  - Lines 129-150, answers to maintainer responses (2026-11-28): part "Texts for maintainers". Its sentences on
    approval, the disclosure, self-contained texts and verified statements go to part "The approval gate" once. Reason:
    AxonIQ/axoniq-framework#811 (UP-0003).
  - Lines 152-169, search first and the rest of the checklist (2026-12-06): part "Search first" (scope of the search,
    adding to an existing report instead of a duplicate, recording it) and part "Reviews" (a fresh agent reviews every
    draft). What the section Prior reports holds and that a link to an existing report counts for `reported` stay in the
    Lifecycle bullet of ADR-0013, which ADR-0030 links instead of restating. Reason: AxonIQ/AxonFramework#4995 (UP-0004).
    The backfill of the 18 records stays in ADR-0013 as records history.
  - Lines 171-208, the local CodeRabbit review (second amendment of 2026-12-06): part "Reviews" (when it runs, where,
    against what, in addition to the fresh agent, its place before the final review, findings, the record section
    `Local CodeRabbit review`, the CLI alone, the opt-in mise environment `upstream` in `mise.upstream.toml` selected
    with `MISE_ENV=upstream`, the login in the home directory, issue drafts out of its scope, this repository's own pull
    requests a separate decision). The four free-only facts of 2026-12-06 with their URLs go to ADR-0030 More Information
    as evidence of that date. Reason: the CodeRabbit review of AxonIQ/AxonFramework#5374 (UP-0004).
  - Lines 210-259 (2026-12-08): Issue texts merges into Plain issue texts, keeping its end-to-end check through the
    public API in the default configuration, the entry point checked in the code, and the reasons of #5379 (UP-0026) and
    #7040 (UP-0025); Search right before each text goes to "Search first"; Answer to an approach suggestion and
    Re-requested review go to "Texts for maintainers" (the re-request also in step 7); Scope of a fix, Shared code first
    and Stop and ask about scope go to "The contract of a fix" (and steps 2 and 5); CodeRabbit version goes to "Reviews".
  - Lines 261-269, the Codex second opinion (2026-12-10): part "Reviews", with the author's approval of 2026-12-10 that
    drafts and patches go to OpenAI through the Codex CLI.
  - Lines 271-286 (second amendment of 2026-12-10): Inspection profile goes into step 4; Local CodeRabbit findings goes
    to "Reviews".
  - Lines 288-335 (2026-12-11): Contract of a fix, Triage against the contract, Widening the contract and Behaves as
    core go to "The contract of a fix"; Plain issue texts goes to "Texts for maintainers"; Review brief for an issue draft
    goes to "Reviews" in the wording that the change of 2026-12-12 gave it. The clause that sends the records of UP-0001,
    UP-0020, UP-0022 and UP-0025 a section Contract is a rule only while a record still lacks it: at 39501581 UP-0025
    and UP-0004 have it, UP-0001, UP-0020 and UP-0022 do not.
  - Lines 337-349 and 351-365 (the two rules of 2026-12-12): part "Reviews", under a bold label for each, in their
    current form with their written scope (D-B): one rule judges every review finding on a text people read; reader-role
    reviews give findings only, never a verdict, and the author alone confirms clarity, for an upstream text in the
    reading before approval; the calibration on four texts as the reason; the removal of the model-judged ADR reader-test
    script of DOC-03; `scripts/adr/shape-check.sh` stays because it checks fixed rules.
- Consequences, lines 369-379: lines 370-371 (a bump shows the workarounds to re-test), 373-374 (the advisory matches
  version keys only) and 375-376 (the doctor listing covers what the advisory cannot match) go to ADR-0031; the clause on
  the one visible gate (line 372) and the bad consequence that publication needs the author (line 379) go to ADR-0030;
  lines 369, 372 without its clause, and 377-378 stay.
- Confirmation, lines 383-388: the bullet on the shell test and the CI job of the advisory (lines 386-387) goes to
  ADR-0031; the other two bullets stay unchanged.
- Pros and Cons, lines 392-411: the subsection Records and two-way markers stays; the three subsections of the advisory
  options go verbatim to ADR-0031.
- More Information, lines 413-461: line 415 keeps D-33, D-45, UPS-01 and UPS-02 in ADR-0013, D-32 and UPS-04 go to
  ADR-0031, UPS-03 to ADR-0030; line 416 (the templates line) is dropped, because the record template is named in the
  Records bullet and neither new ADR names a template; lines 417-418 split verbatim, the advisory half to ADR-0031 and
  the publication half to ADR-0030, and leave ADR-0013; the history entries of the moved amendments (lines 419-430 and
  435-459) are dropped, because git keeps them and the new ADRs cite their dates as reasons; the entry of 2026-12-06
  (lines 431-434) keeps only its records part (Prior reports required past `open`, 18 records backfilled); the skill
  pointer (lines 460-461) is dropped as a mention (ADR-0029 question 3).

ADR-0030 Decision Outcome, the top level of its detail tree (writing-for-readers point 6): the chosen-option sentence,
one sentence that names six parts, then one level-3 heading per part in this order: The approval gate, Search first,
Texts for maintainers, Reviews, Pull request steps, The contract of a fix; then Consequences and Confirmation.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Create ADR-0031 with the whole advisory and ADR-0030 with the approval gate, and narrow ADR-0013 outside the Publication body</name>
  <files>docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md, docs/adr/0030-upstream-publication-after-reviews-and-approval.md, docs/adr/0013-upstream-records-and-workaround-markers.md</files>
  <read_first>
    - docs/templates/adr.md (every section, and the rule that a tooling decision has no Coming from aggregates
      subsection and no In this project heading)
    - docs/adr/0013-upstream-records-and-workaround-markers.md at 39501581, whole
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, sections The four rules, Choosing the
      direction of a link and Confirmation
    - .claude/skills/writing-for-readers/SKILL.md (the reader line, the pattern and the check before showing a draft)
  </read_first>
  <action>
Prove the split end to end per D-A: both new ADRs exist and pass the ADR checks, and ADR-0013 loses everything of the
two moved purposes except the body of its section Publication, which Task 2 moves.

1. Front matter of both new ADRs, from docs/templates/adr.md with the template comment deleted: status "accepted", date
   the day of execution (`date +%F`), decision-makers a one-item list of one quoted string that names the repository
   author, says where in ADR-0013 the decision was made (for ADR-0030 the section Publication (UPS-03) and its
   amendments, for ADR-0031 decision D-32 and the section on the advisory) and names quick task 261216-ano as the move.
   Titles as fixed in the context. No Coming from aggregates subsection and no In this project heading.
2. ADR-0031, complete, from the move map. Context: one or two short paragraphs for the author who reviews a dependency
   update: a workaround is temporary and has removal criteria in its record (link ADR-0013); the question is how an
   update reminds the author of the workarounds it may make removable (UPS-04). Decision Drivers: the moved driver of
   line 25. Considered Options: the three options. Decision Outcome: the chosen-option sentence (the targeted CI check,
   because it needs read-only permission, posts nothing and names only the records the change touches, a reminder at the
   moment a dependency moves), then the advisory paragraph of lines 71-79 verbatim, then one sentence with the reason of
   the mise key (2026-12-01, UP-0019), then Consequences (the three moved bullets) and Confirmation (the moved bullet).
   Pros and Cons of the Options: the three moved subsections verbatim. More Information: D-32 and UPS-04; the moved
   revisit criterion of the advisory; one sentence that this ADR supersedes the section on the advisory of ADR-0013,
   moved on the day of execution by quick task 261216-ano so that each ADR has one reason to change (ADR-0029). Link
   ADR-0013 with a Markdown link where the advisory uses the `product` key, the `status` and the Removal criteria.
3. ADR-0030, the parts that do not depend on Task 2:
   - Context and Problem Statement: write the reader line of writing-for-readers for yourself first (a contributor of
     this repository about to send a text or patch upstream, and the author who approves it). Open with what the
     project does upstream (UPS-03: defects and gaps of used products reported with a minimal reproduction, drafts
     prepared by the AI and published only after the author's explicit approval) and why a text that leaves under the
     author's name needs a process; name at most two of the dated failures the rules answer, then the question the ADR
     decides. No history list.
   - Decision Drivers: the moved driver of line 26 verbatim, then four or five drivers taken only from the reasons the
     source gives (texts that stand on their own and state verified facts; no duplicate report or competing pull
     request; a finding that a public reviewer would post is settled before publication; a fix promises nothing beyond
     what the upstream code does unless the maintainers ask; no model decides whether a text is clear).
   - Considered Options: only options that the source names with a rejected alternative, in the "(chosen), versus"
     style of ADR-0013's own list: the approval of a draft as the only rule, as first decided for UPS-03, versus the gate
     with search, reviews, recorded triage and the pull request steps (chosen); the CodeRabbit CLI alone (chosen) versus
     the Claude Code plugin with an automatic fix loop; Qodana's recommended profile versus the profile the upstream
     project commits for IntelliJ IDEA (chosen); an issue with its analysis in a collapsed details block versus a plain
     user report with the analysis kept in the record (chosen); a comment that accepts, promises or designs a fix ahead
     versus the prepared pull request as the answer to an approach suggestion (chosen); review findings on an issue draft
     that only correct facts and never grow the text versus findings judged by whether they make the meaning fuller or
     clearer (chosen); a gate in which model readers and judges decide whether a text is clear versus findings only, with
     the author confirming clarity (chosen).
   - Decision Outcome: the chosen-option sentence (the gate with search, reviews, recorded triage and the pull request
     steps, because each part closes a failure that a maintainer or a public reviewer met, and the reason stands with
     each rule), the one sentence that names the six parts, and the part "The approval gate": the draft stays in the
     record in a verbatim publishable block until the author approves it (link ADR-0013 for the record); nothing is
     published, commented on or reacted to before the author approves the final text, and for a pull request the final
     diff; every text is self-contained for maintainers who do not know this repository and points at none of its
     internal documents; every statement is verified against the facts before it is posted; every post ends with the
     AI-assistance disclosure in the form that the already published texts use; the author's reading before approval is
     where the clarity of an upstream text is confirmed (part Reviews). Reuse the source sentences where they are
     current and merge their repetitions across the amendments into one statement.
   - Consequences: the two moved publication consequences, as a Good and a Bad bullet.
   - Confirmation: the author's approval of every text and patch is the review duty that enforces the gate; no build
     check enforces it.
   - More Information: one sentence that this ADR supersedes the section Publication (UPS-03) of ADR-0013 and all its
     amendments, moved on the day of execution by quick task 261216-ano so that each ADR has one reason to change
     (ADR-0029); the requirement UPS-03; the moved revisit criterion of the publication gate, verbatim.
   Both new ADRs link only to ADR-0013 and name no document, skill or template that applies or describes their rules
   (ADR-0029 question 3).
4. Narrow ADR-0013 per the move map, outside the body of the section Publication, without rewording a rule that stays:
   front matter date to the day of execution; the Context sentence reduced to its one remaining question; the two moved
   drivers removed; the moved Considered Options bullet removed; the chosen-option sentence reduced as the map says; the
   body of the section on the advisory replaced by one sentence that ADR-0031 decides it and supersedes this section,
   citing ADR-0031 as a plain-text ID, never a Markdown link (a reason citation under rule 4 of ADR-0029, so no link
   points back to a user); the first paragraph of the section Publication (lines 83-89) replaced by one sentence that
   ADR-0030 holds the publication decision and supersedes this section with its amendments, also as a plain-text ID, the
   rest of that section staying until Task 2; Consequences, Confirmation, Pros and Cons and More Information cut as the
   map says; then the update note at the end of More Information: "Update of <day> (quick task 261216-ano):" the section
   Publication (UPS-03) with its amendments of 2026-11-27 to 2026-12-12, among them the two rules of 2026-12-12 on review
   findings and on who confirms clarity (the amendment and the second amendment of that day), moved to ADR-0030, and the
   advisory (UPS-04, D-32) with its change of 2026-12-01 moved to ADR-0031, so that each ADR has one reason to change
   (ADR-0029). Plain-text IDs only.
5. Run `mise x -- ./gradlew spotlessApply --console=plain` if Spotless reports a Markdown difference, then the verify
   command. Commit the three files: `docs(adr): split the advisory and the publication gate out of ADR-0013`.
  </action>
  <verify>
    <automated>A=docs/adr/0013-upstream-records-and-workaround-markers.md; P=docs/adr/0030-upstream-publication-after-reviews-and-approval.md; V=docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md; n() { sed '/<!--/,/-->/d' "$2" | grep -c -F -- "$1"; }; B0=$(git show 39501581:"$A") && test -f "$P" && test -f "$V" && test "$(n '# ADR-0030: ' "$P")" -eq 1 && test "$(n '# ADR-0031: ' "$V")" -eq 1 && for l in 'Nothing is published to a third party' 'so a defect can wait unreported' 'publication has one visible gate' 'published to an upstream tracker' 'reminds the author of removable workarounds' 'read-only advisory' 'second maintainer' 'docs/templates/upstream-issue.md' 'A dependency update surfaces' 'Upstream records advisory' 'changed-dependencies.sh' 'colima' 'doctor.sh' 'A pull request comment'; do test "$(n "$l" "$A")" -eq 0 || { echo "still in ADR-0013: $l"; false; }; done && for l in 'Nothing is published to a third party' 'so a defect can wait unreported' 'second maintainer'; do test "$(n "$l" "$P")" -eq 1 || { echo "not once in ADR-0030: $l"; false; }; done && for l in 'A dependency update surfaces' 'Upstream records advisory' 'test-changed-dependencies.sh' 'colima' 'doctor.sh' 'min_version' '### A pull request comment' '### A static note in the Renovate pull request body' '](0013-upstream-records-and-workaround-markers.md)'; do test "$(n "$l" "$V")" -ge 1 || { echo "missing in ADR-0031: $l"; false; }; done && test "$(sed '/<!--/,/-->/d' "$A" | grep -c -E '2612(04-t8e|06-qr3|08-br8|10-fuf|10-jq8|11-q1r|12-e7v|12-vcw)|2611(27-iih|28-cl6|28-dm9)')" -eq 0 && test "$(n 'ADR-0030' "$A")" -ge 2 && test "$(n 'ADR-0031' "$A")" -ge 2 && test "$(awk '/^### The dependency-update advisory/{f=1;next} /^### /{f=0} f' "$A" | grep -c .)" -le 3 && test "$(grep -c "^date: \"$(date +%F)\"" "$A")" -eq 1 && diff <(printf '%s\n' "$B0" | awk '/^### Records and markers/{f=1} /^### The dependency-update advisory/{f=0} f') <(awk '/^### Records and markers/{f=1} /^### The dependency-update advisory/{f=0} f' "$A") && diff <(printf '%s\n' "$B0" | awk '/^### Records and two-way markers/{f=1;next} /^#/{f=0} f') <(awk '/^### Records and two-way markers/{f=1;next} /^#/{f=0} f' "$A") && diff <(printf '%s\n' "$B0" | awk '/^### Confirmation/{f=1} /^## Pros and Cons/{f=0} f' | awk '/^- `scripts\/upstream\/test-changed-dependencies\.sh`/{s=1;next} /^- /{s=0} !s') <(awk '/^### Confirmation/{f=1} /^## Pros and Cons/{f=0} f' "$A") && diff <(printf '%s\n' "$B0" | awk '/^## Considered Options/{f=1} /^## Decision Outcome/{f=0} f' | awk '/^- A targeted CI check/{s=1;next} /^- /{s=0} !s') <(awk '/^## Considered Options/{f=1} /^## Decision Outcome/{f=0} f' "$A") && mise x -- ./gradlew checkAdrs spotlessCheck --console=plain && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles</automated>
    Baselines, measured at 39501581, in gate order (the HTML-comment filter keeps a leftover template comment from
    counting; `checkAdrs` passes in this worktree because 0030 and 0031 follow 0029 without a gap):
    - ADR-0030 file: [HEAD=absent EXPECT==present @39501581]
    - ADR-0031 file: [HEAD=absent EXPECT==present @39501581]
    - ADR-0030 title: [HEAD=error:2 EXPECT==1 @39501581]
    - ADR-0031 title: [HEAD=error:2 EXPECT==1 @39501581]
    - each of the fourteen moved literals in ADR-0013 except two: [HEAD=1 EXPECT==0 @39501581]
    - `Upstream records advisory` and `changed-dependencies.sh` in ADR-0013: [HEAD=2 EXPECT==0 @39501581]
    - each of the three publication literals in ADR-0030: [HEAD=error:2 EXPECT==1 @39501581]
    - each of the nine advisory literals in ADR-0031: [HEAD=error:2 EXPECT>=1 @39501581]
    - quick-task IDs of the moved amendments in ADR-0013: [HEAD=15 EXPECT==0 @39501581]
    - `ADR-0030` in ADR-0013 (stub and update note): [HEAD=0 EXPECT>=2 @39501581]
    - `ADR-0031` in ADR-0013 (stub and update note): [HEAD=0 EXPECT>=2 @39501581]
    - non-blank lines under the advisory heading: [HEAD=9 EXPECT<=3 @39501581]
    - today's date in ADR-0013: [HEAD=0 EXPECT==1 @39501581]
    - diff lines of the section Records and markers: [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: any edit of lines 42-67 of ADR-0013]
    - diff lines of the subsection Records and two-way markers: [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: any edit of lines 392-395 of ADR-0013]
    - diff lines of Confirmation against the base minus the advisory bullet: [HEAD=2 EXPECT==0 @39501581]
    - diff lines of Considered Options against the base minus the advisory bullet: [HEAD=2 EXPECT==0 @39501581]
  </verify>
  <done>ADR-0031 is complete and ADR-0030 has every section with the part The approval gate; ADR-0013 holds none of the
  advisory and none of the approval rule, its drivers, consequences, options, history entries or revisit criteria,
  cites both new ADRs by plain-text ID, carries today's date and the update note, and its kept sections match
  39501581; `checkAdrs`, `spotlessCheck` and the lint steps pass; one commit.</done>
</task>

<task type="auto">
  <name>Task 2: Move the remaining publication rules, the two review rules of 2026-12-12 included, into ADR-0030</name>
  <files>docs/adr/0030-upstream-publication-after-reviews-and-approval.md, docs/adr/0013-upstream-records-and-workaround-markers.md</files>
  <read_first>
    - docs/adr/0013-upstream-records-and-workaround-markers.md at 39501581, lines 81-365 (the whole section)
    - the move map in the context of this plan
    - docs/upstream records UP-0001, UP-0020 and UP-0022: check with grep for a level-2 heading Contract before writing
      the clause on records that still lack it
  </read_first>
  <action>
Finish the move per D-A and D-B, following the move map line by line, so every rule of the section lands in exactly one
place.

1. ADR-0030, Decision Outcome, after The approval gate, write the five remaining parts in the order the context fixes.
   Each rule appears once, in its current form, reusing the source sentences where they are current, with the dated
   event that prompted it as its reason in the form the source uses ("Why: ..." or a reason sentence naming the date,
   the record and the issue or pull request). Resolve every cross-reference between amendments into the rule itself or
   into a reference to another part of this ADR; write no "amendment of" phrase, no "replaced by" and no superseded
   wording:
   - Search first: the search before any text, issue, discussion, forum post, comment or pull request, across issues,
     pull requests (open, draft, merged and closed), discussions and the forum, and before a pull request also open and
     draft pull requests that touch the same code; the repeat right before each text goes to the author; recording it
     in the record's section Prior reports, linking ADR-0013 for what that section holds and for an existing report
     counting for `reported`; adding to an existing report instead of a duplicate issue or a competing pull request.
   - Texts for maintainers: plain issue texts (a user's report: command or API, what happened, what was expected, steps
     and output, at most one pointer; the analysis stays in the record; the scenario verified end to end through the
     public API in the default configuration and the entry point checked in the code); the Discourse forum rule with
     its reason of 2026-11-25; answers to maintainer responses (when an answer is due, the short acknowledgment, nothing
     obvious, the record logs each response and answer); the prepared pull request as the answer to an approach
     suggestion; the re-request of a CHANGES_REQUESTED review listed in the publication plan.
   - Reviews: the independent fresh-agent review of every draft; the Codex second opinion on every upstream text and
     patch (read-only sandbox, a request to verify every claim and to write in English, after the fresh-agent rounds,
     for a pull request together with the local CodeRabbit review before the final review, the author's approval of
     2026-12-10 that drafts and patches go to OpenAI); the local CodeRabbit review with every element the move map
     lists, including the version check before each run, the logged version and no self-update; every local CodeRabbit
     finding treated as a public comment, fixed or shown to the author with its trade-off, never declined on the agent's
     own judgment; the brief of a fact pass on an upstream issue draft (check the facts, cut what such a user would not
     write, add only what makes the meaning fuller or clearer for the reader, never analysis or evidence chains, which
     stay in the record); the two rules of 2026-12-12 under their own bold labels, with their written scope (D-B), the
     calibration as their reason, the removal of the model-judged ADR reader-test script of DOC-03 and the shape check
     that stays; triage of every finding: a finding on a text by the meaning rule, a finding on a fix against its
     contract (part The contract of a fix).
   - Pull request steps: steps 1 to 7 as the move map describes, numbered, with the upstream code-style scheme and the
     diff-mode Qodana run (its start option, the separate worktree, the mounted git directory) kept verbatim in steps 3
     and 4.
   - The contract of a fix: scope of a fix; shared code first; stop and ask about scope; the record section Contract from
     the first draft of a fix on, confirmed by the author at approval and not checked by `checkUpstreamRecords`; the
     clause on the records that still lack the section, naming only those your grep finds without it (drop the clause
     if none); triage against the contract in a findings table with its contract column, decided by what the code does
     with the input; widening the contract as a separate author decision with its own marker, never in a recommended
     bundle; the meaning of "behaves as core".
   Add to More Information the four CodeRabbit free-only facts of 2026-12-06 with their four URLs as evidence of that
   date. Keep Consequences short: add only what the moved parts change (every text costs review rounds before the author
   sees it; drafts and diffs go to OpenAI and to CodeRabbit, which uses no code for training; the CodeRabbit CLI replaces
   itself, so the version check is a manual step). Name no document, skill or template that applies or describes a rule
   of this ADR.
2. ADR-0013: delete the remaining body of the section Publication (UPS-03) after the Task 1 sentence, so the section is
   the heading and that sentence.
3. Follow writing-for-readers for ADR-0030: run its check before showing a draft (all seven questions) and fix every no.
   Run spotlessApply if needed, then the verify command. Commit:
   `docs(adr): move the upstream publication process from ADR-0013 into ADR-0030`.
  </action>
  <verify>
    <automated>A=docs/adr/0013-upstream-records-and-workaround-markers.md; P=docs/adr/0030-upstream-publication-after-reviews-and-approval.md; V=docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md; n() { sed '/<!--/,/-->/d' "$2" | grep -c -F -- "$1"; }; e() { sed '/<!--/,/-->/d' "$2" | grep -c -E -- "$1"; }; B0=$(git show 39501581:"$A") && test "$(e '^(Second )?[Aa]mendment of 20[0-9-]+ \(author' "$A")" -eq 0 && test "$(awk '/^### Publication/{f=1;next} /^### /{f=0} f' "$A" | grep -c .)" -le 3 && for l in 'min_first_post_typing_time' 'Inside contract?' 'axon_code_style.xml' 'widens the contract' 'reader-test.sh'; do test "$(n "$l" "$A")" -eq 0 || { echo "still in ADR-0013: $l"; false; }; done && for l in 'min_first_post_typing_time' 'Inside contract?' 'axon_code_style.xml' 'widens the contract' 'reader-test.sh' 'shape-check.sh' '--diff-start' 'coderabbit --version' 'MISE_ENV=upstream' 'docs.coderabbit.ai/cli/index.md' '](0013-upstream-records-and-workaround-markers.md)'; do test "$(n "$l" "$P")" -ge 1 || { echo "missing in ADR-0030: $l"; false; }; done && test "$(e '[Aa]mendment of 20' "$P")" -eq 0 && test "$(e '[Aa]mendment of 20' "$V")" -eq 0 && test "$(e 'docs/tooling|\.claude/skills/|docs/templates/|upstream-contribution|writing-for-readers' "$P")" -eq 0 && test "$(e 'docs/tooling|\.claude/skills/|docs/templates/|upstream-contribution|writing-for-readers' "$V")" -eq 0 && diff <(printf '%s\n' "$B0" | awk '/^### Records and markers/{f=1} /^### The dependency-update advisory/{f=0} f') <(awk '/^### Records and markers/{f=1} /^### The dependency-update advisory/{f=0} f' "$A") && diff <(printf '%s\n' "$B0" | awk '/^### Records and two-way markers/{f=1;next} /^#/{f=0} f') <(awk '/^### Records and two-way markers/{f=1;next} /^#/{f=0} f' "$A") && mise x -- ./gradlew checkAdrs spotlessCheck --console=plain && mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles</automated>
    Baselines, measured at 39501581, in gate order:
    - amendment paragraphs in ADR-0013: [HEAD=10 EXPECT==0 @39501581]
    - non-blank lines of the section Publication in ADR-0013: [HEAD=260 EXPECT<=3 @39501581]
    - each of the five distinctive literals in ADR-0013: [HEAD=1 EXPECT==0 @39501581]
    - each of the eleven literals in ADR-0030: [HEAD=error:2 EXPECT>=1 @39501581]
    - amendment phrases in ADR-0030: [HEAD=error:2 EXPECT==0 @39501581]
    - amendment phrases in ADR-0031: [HEAD=error:2 EXPECT==0 @39501581]
    - pointers to documents that apply the rules, in ADR-0030: [HEAD=error:2 EXPECT==0 @39501581]
    - pointers to documents that apply the rules, in ADR-0031: [HEAD=error:2 EXPECT==0 @39501581]
    - diff lines of the section Records and markers: [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: any edit of lines 42-67 of ADR-0013]
    - diff lines of the subsection Records and two-way markers: [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: any edit of lines 392-395 of ADR-0013]
  </verify>
  <done>Every rule of the former section lives once in ADR-0030, in its current form with its dated reason, in the six
  parts of the context, and ADR-0030 links ADR-0013 only; ADR-0013's section Publication (UPS-03) is the heading and the
  pointer sentence; numbering runs 0001 to 0031 and `checkAdrs`, `spotlessCheck` and the lint steps pass; one
  commit.</done>
</task>

<task type="auto">
  <name>Task 3: Apply the ADR-0029 review question, list every citation to repoint, close the todo and verify</name>
  <files>.planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md, .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md, docs/adr/0030-upstream-publication-after-reviews-and-approval.md, docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, section Confirmation (the three questions)
    - the three changed ADRs as committed by Tasks 1 and 2
    - .planning/todos/pending/2026-12-14-make-adr-0013-follow-adr-0029.md, whole, and the completed todo
      .planning/todos/completed/2026-12-14-keep-only-the-skill-s-own-rules-in-writing-for-readers.md for the form of an
      Outcome note
  </read_first>
  <action>
Close the item: the review, the citation list, the todo and the full verification.

1. Answer the three yes-or-no questions of ADR-0029's Confirmation for ADR-0013, ADR-0030 and ADR-0031, each with the
   one-sentence purpose first. A "no" on ADR-0030 or ADR-0031 that this item can fix within the two ADRs is fixed there
   with a new commit before this task ends. Two answers are expected to stay "no" and are reported as findings with a
   one-line proposal instead: question 1 for ADR-0030, because the two rules of 2026-12-12 cover texts that never leave
   the repository (D-B; proposal: their own ADR in a later task), and question 3 for ADR-0013, whose kept Records bullet
   mentions what the advisory matches (kept rules are not reworded in this item).
2. Build the citation list with
   `git grep -n -F -e 'ADR-0013' -e '0013-upstream-records' -- ':!docs/adr/0013-upstream-records-and-workaround-markers.md'`.
   For every hit in an ordinary artifact (every tracked file outside the record class of ADR-0029: the tooling page, the
   skills, the templates, `.claude/CLAUDE.md`, `.github/SECURITY.md`, `mise.upstream.toml`, `renovate.json5`,
   `scripts/lint.sh`, the build-logic source, `.planning/STATE.md` and `.planning/codebase/*.md`) and for every hit in
   another ADR, write one row: `file:line`, the rule the line cites, where that rule lives now (ADR-0030, ADR-0031, or
   "stays in ADR-0013" for records, markers, `checkUpstreamRecords`, the record format with its section Prior reports
   and the status index), and the pending todo under `.planning/todos/pending/` that repoints it (the todos for the
   tooling page, the upstream-contribution skill, the upstream issue template and the upstream record template; "none"
   otherwise). Mark a file that is a governed path (`governance/governed-paths.txt`) and a line inside the generated
   sections of `.claude/CLAUDE.md` (its owner is the skill description, ADR-0028). For the records (`docs/upstream/`, the
   planning history and `.planning/REQUIREMENTS.md`) write one line per class with the count of hits and why they stay:
   links out of a record are reason citations (ADR-0029 rule 4).
3. Write the SUMMARY with `status: complete` in its front matter and the sections of the output block, and leave it
   uncommitted: the batch orchestrator commits the SUMMARY at completion. In Decisions, state D-A with the coupling it leaves (the
   `product` key in ADR-0013 and the version sources in ADR-0031), D-B with the reported finding, and D-C. In Move map,
   one row per source unit: every one of the 23 bold labels of the former section Publication, its approval and
   Discourse paragraphs, each dated paragraph, the advisory paragraph and every moved driver, option, consequence,
   confirmation bullet, Pros and Cons subsection and More Information line, with its destination and whether it moved
   verbatim, merged or was dropped and why. In Notes for the orchestrator, say that `checkAdrs` passed in this worktree
   and that a sibling worktree fails it alone until 0030 and 0031 are merged.
4. Move the todo with `git mv .planning/todos/pending/2026-12-14-make-adr-0013-follow-adr-0029.md
   .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md` and append `## Outcome`: the day and quick
   task 261216-ano; what moved to ADR-0030 and to ADR-0031; the two findings of step 1; that the Rule 2 copies are the
   subject of the pending todos named in the SUMMARY and that the SUMMARY lists every citation to repoint. Commit the
   move with plain git (the removal staged by `git mv`), not `gsd-tools query commit`, which can drop a file deletion
   (UP-0033): `docs: close the todo that makes ADR-0013 follow ADR-0029`. Do not edit `.planning/STATE.md`; the batch
   completion updates it. Do not run Prettier with write on `.planning/` files.
5. Run the full verification of this task and record each command with its result in the SUMMARY section Verification.
   No Kotlin or Gradle file changes, so Qodana does not run.
  </action>
  <verify>
    <automated>S=.planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md; B0=$(git show 39501581:docs/adr/0013-upstream-records-and-workaround-markers.md) && G=$(git grep -l -F -e 'ADR-0013' -e '0013-upstream-records' -- ':!docs/adr/0013-upstream-records-and-workaround-markers.md' ':!docs/upstream' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos' ':!.planning/debug' ':!.planning/notes' ':!.planning/spikes' ':!.planning/seeds' ':!.planning/research' ':!.planning/RETROSPECTIVE.md' ':!.planning/*-MILESTONE-AUDIT.md' ':!.planning/knowledge-reconciliation.md' ':!.planning/REQUIREMENTS.md') && test "$(printf '%s\n' "$B0" | awk '/^### Publication/{f=1;next} /^### /{f=0} f' | grep -o -E '\*\*[^*]+\.\*\*' | sed -E 's/^\*\*(.*)\.\*\*$/\1/' | while IFS= read -r l; do grep -qF -- "$l" "$S" || echo "missing: $l"; done | wc -l | tr -d ' ')" -eq 0 && test "$(printf '%s\n' "$G" | while IFS= read -r f; do grep -qF -- "$f" "$S" || echo "missing: $f"; done | wc -l | tr -d ' ')" -eq 0 && for s in '## Decisions' '## Move map' '## ADR-0029 review' '## Citations of moved rules' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$s" "$S" || { echo "missing section: $s"; false; }; done && test ! -e .planning/todos/pending/2026-12-14-make-adr-0013-follow-adr-0029.md && test "$(grep -c -x '## Outcome' .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md)" -eq 1 && BASE=$(git merge-base HEAD gsd/phase-4-adr-0029-owners-1) && D=$(git diff --name-only --no-renames "$BASE"...HEAD) && test "$(printf '%s\n' "$D" | grep -v -E '^\.planning/quick/261216-ano-' | grep -v -x -F -e docs/adr/0013-upstream-records-and-workaround-markers.md -e docs/adr/0030-upstream-publication-after-reviews-and-approval.md -e docs/adr/0031-dependency-update-advisory-for-upstream-workarounds.md -e .planning/todos/pending/2026-12-14-make-adr-0013-follow-adr-0029.md -e .planning/todos/completed/2026-12-14-make-adr-0013-follow-adr-0029.md | grep -c .)" -eq 0 && mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain && mise x -- scripts/lint.sh</automated>
    Baselines, measured at 39501581, in gate order (no SUMMARY exists there, so every label and file is missing; after
    Task 2 the two new ADRs also cite ADR-0013, so 24 files must be listed; if the batch runs on a branch other than
    gsd/phase-4-adr-0029-owners-1, set BASE to the start commit that the dispatch names):
    - bold labels of the former section missing from the SUMMARY: [HEAD=23 EXPECT==0 @39501581]
    - files outside the record class that cite ADR-0013, missing from the SUMMARY: [HEAD=22 EXPECT==0 @39501581]
    - SUMMARY sections present: [HEAD=0 EXPECT==6 @39501581]
    - the pending todo: [HEAD=present EXPECT==absent @39501581]
    - Outcome heading in the completed todo: [HEAD=error:2 EXPECT==1 @39501581]
    - changed paths outside the plan's scope: [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: an edit of any file outside files_modified, such as docs/tooling.md]
  </verify>
  <done>The SUMMARY holds D-A, D-B and D-C, the move map with all 23 labels and every other moved unit, the ADR-0029
  answers for the three ADRs with every fixable "no" fixed and the two expected findings reported with proposals, the
  citation table covering every file outside the record class that cites ADR-0013, the notes for the orchestrator and
  the Verification list; the todo is in `completed/` with its Outcome and gone from `pending/`; only the plan's files
  changed; `spotlessCheck`, `checkAdrs`, both architecture suites and the full `scripts/lint.sh` pass on the final
  commit.</done>
</task>

</tasks>

<!-- planner-discipline-allow: docs/tooling -->
<!-- planner-discipline-allow: docs/templates/ -->
<!-- planner-discipline-allow: upstream-contribution -->
<!-- planner-discipline-allow: writing-for-readers -->
<!-- planner-discipline-allow: .claude/skills/ -->

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| author decisions to ADR text | Rules the author decided are rewritten into their current form; a lost or altered rule changes what binds every upstream publication and every dependency update |
| documentation to the public repository | The ADRs and the SUMMARY become public on merge |
| this item to the sibling items of batch 261216-ann | The ADR numbering is shared: a gap fails `checkAdrs` for all of them |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-ano-01 | Tampering | ADR-0030 and ADR-0031 | medium | mitigate | Current source sentences are reused where they are current; the move map of the context fixes the destination of every unit; Tasks 1 and 2 gate the distinctive literals into the new ADRs and out of ADR-0013; Task 3 gates every one of the 23 bold labels into the SUMMARY move map |
| T-261216-ano-02 | Tampering | rules that stay in ADR-0013 | medium | mitigate | The section Records and markers and the subsection Records and two-way markers are diffed byte for byte against 39501581, and Confirmation and Considered Options against the base minus exactly the advisory bullet |
| T-261216-ano-03 | Repudiation | readers following an old citation | low | mitigate | ADR-0013 keeps the headings Publication (UPS-03) and The dependency-update advisory, each with a pointer naming the new ADR, and a dated update note names which dated rules moved where; the SUMMARY lists every citation to repoint |
| T-261216-ano-04 | Denial of service | `checkAdrs` on the merged batch | medium | mitigate | ADR-0030 and ADR-0031 are both created (D-A), so 0001 to 0035 have no gap after the batch merges; the SUMMARY tells the orchestrator that each sibling worktree alone fails `checkAdrs` until 0030 and 0031 are merged |
| T-261216-ano-05 | Elevation of privilege | documents outside the item | low | mitigate | The scope gate of Task 3 fails on any changed path outside the five declared files and this item's directory; governed paths that cite moved rules are only listed |
| T-261216-ano-06 | Information disclosure | public ADR text | low | accept | Every moved sentence is already public in ADR-0013; no secret, token or account detail is added |
| T-261216-ano-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; Spotless, Vale, typos and the lint tools come from the pinned `mise.lock` |
</threat_model>

<verification>
- Task 1 and Task 2 gates pass on their commits; Task 3 gates pass on the final commit.
- `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` passes with every step; a step that a local fallback skips is
  reported in the SUMMARY with the notice it printed.
- `checkAdrs` passes in this item's worktree (0030 and 0031 follow 0029); on the merged batch it also covers the sibling
  ADRs 0032 to 0035.
- `scripts/adr/shape-check.sh` does not apply: neither new ADR has a Coming from aggregates subsection.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- ADR-0013 decides records, markers and `checkUpstreamRecords` only, cites ADR-0030 and ADR-0031 by ID, and its kept
  sections are unchanged.
- ADR-0030 states the upstream publication process in six parts and ADR-0031 the dependency-update advisory, each rule
  once, in its current form, with its dated reason and no amendment history.
- ADR numbering runs 0001 to 0031 without a gap in this worktree.
- The SUMMARY lists every citation of ADR-0013 with its new owner and repointing todo, and answers the ADR-0029 review
  question for all three ADRs, with the two expected findings reported.
- The todo is closed with an Outcome note; only the declared files changed; every gate passes.
</success_criteria>

<output>
Create `.planning/quick/261216-ano-make-adr-0013-follow-adr-0029-todo-planning-todos-pending-20/261216-ano-SUMMARY.md`
with the sections `## Decisions` (D-A, D-B, D-C), `## Move map` (columns: Source in ADR-0013 at 39501581, Destination,
Form), `## ADR-0029 review` (per ADR: purpose sentence, questions 1 to 3, findings), `## Citations of moved rules`
(columns: File:line, Cited rule, Now in, Repointing todo; then one count line per record class), `## Notes for the
orchestrator` (the ADR numbering note for the sibling items, the STATE.md lines that cite moved rules, governed paths
among the citations, citations that no pending todo covers) and `## Verification`.
</output>
