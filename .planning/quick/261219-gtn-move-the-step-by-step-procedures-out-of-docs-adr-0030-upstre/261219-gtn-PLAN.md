---
phase: quick-261219-gtn
plan: 01
type: execute
wave: 2
depends_on: ["261219-gtk"]
files_modified:
  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/tooling.md
  - .planning/quick/261219-gtn-move-the-step-by-step-procedures-out-of-docs-adr-0030-upstre/261219-gtn-SUMMARY.md
autonomous: true

must_haves:
  truths:
    - "ADR-0030 holds the decisions and their dated reasons only: the approval gate, the search that comes first, the texts that maintainers read, the reviews, pull requests (fork, the upstream project's own code style and committed IDE inspection profile with its reason, review rounds and a final review, publication after approval) and the contract of a fix. No decision changed, and every decision bullet it had keeps its bold label exactly once (D-01, D-02)"
    - "The steps that carry those decisions out exist once, in the upstream-contribution skill: where the search runs and how an existing report is joined, the end-to-end check of an issue scenario, what the fresh agent gets, the brief of an issue draft, the order of the reviews, how a local CodeRabbit review runs and how its findings are dispositioned, the seven labelled pull request steps with the reading of shared code, the findings table of the triage against the contract, the mark of a widening, the content and logging of an answer to a maintainer and the re-request of a review (D-03, D-04)"
    - "Each rule has one owner: ADR-0030 no longer restates what the Prior reports section holds (ADR-0013) or what a local CodeRabbit run logs (the record template); the skill restates no decision of ADR-0030 and cites it by part and bullet, and every such pointer names a part or bullet that exists (D-05)"
    - "ADR-0030 carries the execution day as `date`, one dated update note naming quick task 261219-gtn, and one line for people that names the upstream-contribution skill in plain words and says how the author starts the work, in no link form of ADR-0029 (D-06)"
    - "The skill's description is unchanged, so the generated Project Skills table of `.claude/CLAUDE.md` stays as it is (D-07)"
    - "Every reference to moved text outside the records is repointed, in plain words where it names the skill; the citations of kept decisions (the templates, `.github/SECURITY.md`, the other ADRs) are unchanged, and no file under `docs/upstream/` or the planning history changes (D-08)"
    - "checkAdrs reports nothing; spotlessCheck, checkToolingInventory and both architecture suites pass; the full `scripts/lint.sh`, its link-cycles step included, exits 0 on the final commit"
  artifacts:
    - path: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      provides: "The decision of how an upstream text or patch is searched for, reviewed, approved and published, without its steps"
      contains: "### Pull requests"
    - path: ".claude/skills/upstream-contribution/SKILL.md"
      provides: "The one home of the steps that carry out ADR-0030"
      contains: "## Pull request steps"
    - path: ".planning/quick/261219-gtn-move-the-step-by-step-procedures-out-of-docs-adr-0030-upstre/261219-gtn-SUMMARY.md"
      provides: "The move map of every bullet of ADR-0030, the reference dispositions and the ADR-0029 review"
      contains: "## Move map"
  key_links:
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "citations of a part and a bullet for the decision each step serves (a link into a record, so no cycle)"
    - from: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      to: ".claude/skills/upstream-contribution/SKILL.md"
      via: "the plain-words line for people in Decision Outcome (no link form, as ADR-0048 asks)"
    - from: "docs/tooling.md"
      to: ".claude/skills/upstream-contribution/SKILL.md"
      via: "plain words only where the page names the home of the issue-draft brief, because the skill cites the page"
---

<objective>
Take the step-by-step procedures out of ADR-0030 and give them one home in the upstream-contribution skill, as
ADR-0048 decides: an ADR holds the decision, a skill the procedure that carries it out.

Today ADR-0030 mixes three kinds of text: the decisions with their dated reasons, the steps an agent follows (where to
search, the briefs and the order of the reviews, the seven pull request steps with every command option, the triage
table) and copies of rules that ADR-0013 and the record template own. The skill, in turn, points to ADR-0030 for most
of those steps, so an agent that loads the skill still has to open the ADR to know what to do. This plan:

1. moves the pull request steps, end to end, with every sentence that orders a review against them, and sets up the
   ADR's date, update note and line for people (tracer, D-01 to D-07);
2. moves every remaining step, removes the copies on both sides and repoints the references to moved text (D-01, D-03,
   D-04, D-05, D-08);
3. records the move map, the reference dispositions and the ADR-0029 review, and runs every gate.

Purpose: an agent meets every upstream step through the skill's description, and a reader of ADR-0030 sees the
decisions and their reasons without the working detail. Output: the edited ADR-0030 and skill, any repointed reference,
and the SUMMARY. No decision changes.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/notes/documentation-boundary-between-people-and-agents.md
@docs/adr/0048-documentation-for-people-and-skills-for-agents.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@.claude/skills/upstream-contribution/SKILL.md

## Owners of the rules this plan touches (ADR-0029 applied to the plan)

| Rule or fact | Owner | What this plan does there |
|---|---|---|
| Which kind of text lives where; the plain-words line where a procedure leaves | ADR-0048 | Applied; unchanged |
| The publication gate of upstream texts and patches and its reasons | ADR-0030 | Keeps only the decisions (Tasks 1 and 2) |
| The steps that carry out ADR-0030 | The upstream-contribution skill | Receives them (Tasks 1 and 2) |
| What the section Prior reports holds and which statuses need it; the `reported` link | ADR-0013 (Lifecycle) | Cited, the copy in ADR-0030 removed (Task 2) |
| What a local CodeRabbit run entry logs; the Contract section's shape | `docs/templates/upstream-record.md` | Cited, unchanged |
| The Codex sandbox and the approval of what goes to OpenAI for the GSD lane | ADR-0004 | Cited only if needed, unchanged |
| Findings judged by their meaning; clarity confirmed by the author | ADR-0044 | Cited, unchanged |
| The commands of the Codex review and of the local CodeRabbit review | Wherever 261219-gtk left them (the tooling page or a skill) | Pointed to, not copied |
| Link forms, records and cycles; the review questions | ADR-0029 | Followed; questions answered in Task 3 |
| The generated Project Skills table of `.claude/CLAUDE.md` | ADR-0028 and the skill descriptions | Untouched (D-07) |
| Verification before a commit; writing for readers | `verify-touched-modules` skill; `writing-for-readers` skill | Followed |

No file of this plan is a governed path (`governance/governed-paths.txt` lists `.github/**` and `.claude/settings.json`,
not `docs/` or `.claude/skills/`). Edit every file with the Edit or Write tool, never with a shell write.

## Decisions (made by the planner; the author approves them at the end)

- D-01: Sorting rule for every sentence of ADR-0030. A sentence that says what is required, what is forbidden or who
  decides, together with its Why, stays in the ADR. A sentence that says how, in which order, with which command or
  option, or what a brief asks, moves to the skill. A sentence that restates a rule another artifact owns (ADR-0013, the
  record template, ADR-0004) becomes a citation of that owner. The move map below applies the rule to every bullet.
- D-02: The ADR keeps its six parts and their headings, except that the pull request part's heading becomes
  `### Pull requests`, because its steps leave. `### Reviews` keeps its name: the tooling page links its anchor. The
  other part headings keep their names, so the skill's pointers of the form "part X, bullet Y" keep resolving. The
  Decision Outcome sentence that lists the six parts names the fifth one "pull requests". The four Search first bullets
  become one decision paragraph followed by the unchanged Why paragraph.
- D-03: The skill gets a section `## Pull request steps` with the seven steps as a numbered list whose items keep the
  bold labels of the ADR: Fork, Search first, Code style, Inspection, Review rounds, Final review, Publication. It gets a
  section `## Reviews` for the review steps, unless the skill at the item's base already has a section on the same
  subject (261219-gtk may add one), in which case the steps go there. The other moved steps go into the existing
  sections: the search into "Before drafting", the end-to-end check into "Writing the text", the answer content and its
  log into "After publication", the mark of a widening and the re-request into "Approval and publication". The skill
  states each step once: a step that two sections need sits in one of them, and the other points to it.
- D-04: A reason travels with its rule. A moved step carries its reason as a `Reason:` sentence, in the skill's style.
  A reason that justifies a kept decision stays in the ADR, and a skill step that rests on it cites the ADR part instead
  of copying the reason.
- D-05: Copies removed on both sides: the ADR's restatement of what Prior reports holds (ADR-0013 owns it); the ADR's
  sentence on the version that the record logs before each run (the record template owns the fields); in the skill,
  "Start here" stops listing the pull request steps as a part of ADR-0030, the Verification pointer to "step 4 of its
  pull request steps" goes (the step is in the skill), the pointer to the Local CodeRabbit findings bullet merges into
  the review steps, and the re-request appears once.
- D-06: Front matter: `date` becomes the execution day, `decision-makers` stays, because no decision changed and the
  update note names ADR-0048 as the direction. One update note goes at the end of More Information, in the form of the
  existing notes, beginning "Update of <execution day> (quick task 261219-gtn):", saying that no decision changed, what
  moved to the skill (named in plain words), which copies became citations, and that the brief of an issue draft that
  the 2026-12-16 update kept here now lives in the skill. Older notes are history and stay as written. Right after the
  Decision Outcome sentence that lists the parts, one short paragraph for people says that the steps are a procedure of
  Claude Code in the upstream-contribution skill and that the author starts the work with a GSD quick task (for example
  one that drafts the issue of an upstream record or prepares its fix), approving every text and patch before it leaves.
  It names the skill in plain words: no code span with the skill name and no path into the skills directory (ADR-0048,
  The order of the moves, step 3).
- D-07: The skill's description stays as it is. It is still true ("working details ... on top of ADR-0030") and its
  triggers (drafting, reviewing, publishing, planning, sizing or verifying a fix, triaging local CodeRabbit findings)
  cover every moved step. A changed description would regenerate the Project Skills table of `.claude/CLAUDE.md`
  (ADR-0028), which sibling 261219-gto edits in this batch.
- D-08: References. A citation of a decision that stays in ADR-0030 is left as it is: the two templates, `.github/SECURITY.md`,
  ADR-0004, ADR-0013, ADR-0043, ADR-0044, ADR-0048, `mise.upstream.toml`, `renovate.json5` and the tooling page's
  citations of the rules of both reviews, the triage rule, "only after both reviews", "the CLI alone" and the rounds
  until no finding is left unresolved. A reference that places moved text in ADR-0030 (at the planning HEAD: the issue
  draft's review brief, twice on the tooling page and once in the skill) is repointed to the skill, in plain words
  outside the skill. ADRs are records: no other ADR is edited, including the Bad consequence of ADR-0048 that names
  ADR-0030 (a statement of the time of that decision; the batch close decides on it, see the notes).
- D-09: This item depends on 261219-gtk. Both edit the skill and the review text of the tooling page; 261219-gtk moves
  the review commands and briefs of the tooling page first, then this item merges the steps of ADR-0030 into whatever
  the skill holds at its base and repoints the references that remain, so each step has one place.

## Move map (applies D-01 to every bullet of ADR-0030 at the planning HEAD)

| Part, bullet | Kind | Stays in ADR-0030 | Moves to the skill | Task |
|---|---|---|---|---|
| The approval gate: Approval, Self-contained, Verified, Disclosure | decision | all four bullets | nothing (the skill keeps its disclosure footer and pointer) | none |
| Search first: Scope | decision and steps | the search comes before every upstream text and pull request, and before any code of a fix | where it runs: issues, pull requests in every state, discussions and the forum; before a pull request also the open and draft pull requests that touch the same code | 2 |
| Search first: Again before each text | decision and steps | the repeat right before each text goes to the author | competing open and draft pull requests included, even when an earlier search for the record exists | 2 |
| Search first: Record | copy | a citation: the search is recorded in the section Prior reports that ADR-0013 defines | a pointer to ADR-0013 for what to record | 2 |
| Search first: An existing report | decision and steps | an existing report is joined, never duplicated by a new issue or a competing pull request; the link counts for `reported` (ADR-0013) | how to join: a comment on the issue, or a comment that joins the existing draft pull request | 2 |
| Search first: Why paragraph | reason | all | nothing | none |
| Texts for maintainers: Plain issue texts | decision and steps | the user-report form, the analysis in the record, the Why of the #5379 request and of UP-0031 | the end-to-end check of the scenario through the public API in the default configuration and the entry point checked in the code, with its reasons (the narrower scenario on #5379, the `--auto` call on #7040) | 2 |
| Texts for maintainers: The Discourse forum | decision | all | nothing | none |
| Texts for maintainers: Answers to maintainer responses | decision and steps | when a response gets an answer upstream, the short acknowledgment when the outcome takes time, no post that states the obvious, the Why | what the answer says, and that the record logs the response and each answer with dates and links | 2 |
| Texts for maintainers: Answer to an approach suggestion | decision | all, without its pointer to "the steps below" | nothing | 1 |
| Texts for maintainers: Re-requested review | steps | nothing | the re-request in the publication plan, with its reason (#7075, UP-0024) | 1 |
| Reviews: Fresh agent | decision and steps | an independent fresh agent that sees no earlier conclusions and works read-only reviews every draft before the author | what it gets (the text or the diff, and the issue) and that it verifies its findings with probes | 2 |
| Reviews: Codex second opinion | decision and steps | every text and patch, a model of another family, reviewing read-only, in addition and never instead (for a pull request also to the local CodeRabbit review), before the author, every finding fixed or answered with a reason, the approval of 2026-12-10, the Why | its order among the pull request steps (Task 1); how it runs, by a pointer to the owner of its command and request (Task 2) | 1, 2 |
| Reviews: Local CodeRabbit review | decision and steps | the condition, in addition and never instead, under the upstream project's own CodeRabbit configuration, again after the fixes until no finding is left unresolved, the record section and the author's confirmation, issue drafts and own pull requests outside, the Why | its order among the pull request steps (Task 1); inside the upstream clone, against the merge base with the upstream default branch (Task 2) | 1, 2 |
| Reviews: The CodeRabbit CLI and its version | decision and copy | the CLI alone without the plugin and the fix loop, the opt-in pin, the login outside the repository, no `coderabbit update`, the running version checked against the pin before each local review and no review on a mismatch, the Why | the command-level comparison (a pointer to the command's owner); the logged version becomes a citation of the record template | 2 |
| Reviews: Local CodeRabbit findings | decision and steps | every finding treated as public, none declined on the agent's own judgment, each fixed or shown to the author with its trade-off and the author decides, the Why | how a fix is folded into the commit that introduced the code with a test, where code that stays is answered, and that a triage entry alone is no disposition | 2 |
| Reviews: Review brief for an issue draft | steps | nothing | the whole brief with its reason (UP-0031, 2026-12-11), citing ADR-0044 for how findings count | 2 |
| Pull request steps: intro and steps 1 to 7 | decision and steps | one decision paragraph under `### Pull requests` with the Why of the first contribution (#5328, 2026-11-27) and the Why of the committed IDE profile | the seven steps with every option, the planted probe and the author's decision on fixtures that only reflection reads | 1 |
| The contract of a fix: The section Contract, Scope of a fix, Stop and ask about scope, Behaves as core | decision | all | nothing | none |
| The contract of a fix: Shared code first | steps | nothing | step 2, with its reason (UP-0023, UP-0028) | 1 |
| The contract of a fix: Triage against the contract | decision and steps | every finding triaged against the contract first; inside means a defect, outside is answered by documentation under the boundary rule and never by code; an outside CodeRabbit finding still goes to the author; the Why | the findings table and its column, and checking what the code does with an input before calling a finding outside | 2 |
| The contract of a fix: Widening the contract | decision and steps | a separate author decision, never in a recommended bundle; the Why | how the approval message lists it on its own with the mark | 2 |
| Consequences, Confirmation, More Information | explanation and evidence | all, plus the new date and update note | nothing | 1, 2 |

## Facts measured at planning time (HEAD c89330e9, 2026-12-19)

- ADR-0030 has 312 lines, `date: "2026-12-16"`, eight level-3 headings and 33 bold bullet labels (the seven numbered
  steps among them). The skill has 117 lines and cites ADR-0030 thirteen times, by "part X" and "bullet Y"; every such
  pointer resolves today.
- Outside the records and the planning history, ADR-0030 is named in `.claude/CLAUDE.md` (the generated skill table),
  the skill, `.github/SECURITY.md`, `.planning/PROJECT.md`, `.planning/STATE.md`, ADR-0004, ADR-0013, ADR-0043,
  ADR-0044, ADR-0048, both upstream templates, `docs/tooling.md` (lines 92, 646, 702, 707, 709, 983, 1002 and 1038),
  `mise.upstream.toml` and `renovate.json5`. Only the tooling page links an anchor of it, `#reviews`, twice.
- The references that place moved text in ADR-0030 are the tooling page's "owns the rules of both reviews and the brief"
  sentence, its "the brief that ADR-0030 holds" request item, and the skill's "which also says what the brief ... asks".
  Every other reference cites a decision that stays.
- No other artifact links a pull request step of ADR-0030 by number. The 2026-12-16 update note of ADR-0030 says the
  record keeps the issue-draft brief; it is history.
- The ADR template's comment says that an update note under More Information and a new `date` go together. `checkAdrs`
  checks the front matter, numbering and required sections, not the notes.
- ADR-0030 sits in the record class of ADR-0029, so the link-cycles step reads no link out of it; ADR-0048 still asks
  for plain words. The skill links `docs/tooling.md` and both templates by path, so none of them may link the skill
  back.
- Sibling items: 261219-gtk moves the review commands and briefs of the tooling page (possibly into this skill),
  261219-gtl edits other sections of the tooling page, 261219-gto edits the hand-written part of `.claude/CLAUDE.md`,
  261219-gtm edits ADR-0004. This item runs after 261219-gtk (D-09) and edits neither ADR-0004 nor `.claude/CLAUDE.md`.
- The batch's shared todo, "Move agent procedures from the docs into skills", stays pending for the batch close.

## Constraints for the executor

- Read the skill and the tooling page as they are at the item's base, after 261219-gtk merged: sections may have moved
  or been added. Merge into what is there; never re-add a step that already exists in another section.
- Invoke the `writing-for-readers` skill before rewriting the ADR's kept text and follow it. Wrap Markdown by hand at
  120 columns (Prettier keeps prose as written). Plain present tense, British spelling, "for example" instead of the
  Latin abbreviation.
- Texts cite ADR numbers, record IDs and quick task 261219-gtn, never the D-numbers of this plan.
- No decision changes: a sentence that would need a new or different rule to move cleanly stays in the ADR and becomes
  a finding in the SUMMARY.
- No suppression, exclusion, baseline, Vale or typos rule change; fix every finding in the text.
- The executor runs in an agent worktree: run each git command on its own, never `git stash`, never amend; a later edit
  of a committed file is a new commit.
</context>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` true): `node .claude/gsd-core/bin/lib/api-coverage.cjs --json` over the
  item text returned `detected: false`, a real negative (no `skipped` key), and the run over this plan's body is in the
  planner's return. The item moves text between two documents and integrates no external API, so no `COVERAGE.md`.
- Assumption delta: `workflow.assumption_delta` is unset, so the contribution is inactive.
  `gsd-tools query assumption-delta scan 261219-gtn --json` returned `{"skipped": true, "reason": "phase_unresolved"}`,
  because a quick item has no ROADMAP phase section. Read by hand: the home of an upstream step changes from two places
  (the ADR and the skill) to one (the skill). Decision: promote (below).
- Schema push detection: `workflow.schema_push_detection` is unset, and no file of an ORM schema pattern is in scope.
  Detected: false, so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below; no threat is high.
</checkpoint_detectors>

<assumption_delta_decision>
Primary noun: the upstream-contribution skill as the one home of every upstream step, with ADR-0030 as the owner of the
decisions. Decision: promote. Rationale: the steps leave the ADR instead of being copied beside it, and the skill's
pointers to ADR-0030 are rewritten into its own steps, so no reader meets two versions of a step.
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: Move the pull request steps from ADR-0030 into the skill, end to end, with the ADR's date, note and line for people</name>
  <files>docs/adr/0030-upstream-publication-after-reviews-and-approval.md, .claude/skills/upstream-contribution/SKILL.md</files>
  <read_first>docs/adr/0030-upstream-publication-after-reviews-and-approval.md (whole), the skill file in this task's files (whole, as at the item's base), docs/adr/0048-documentation-for-people-and-skills-for-agents.md (Where agent instructions live; The order of the moves), docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (What the link check reads, the record class), docs/templates/adr.md (the comment on `date` and update notes), docs/adr/0013-upstream-records-and-workaround-markers.md (More Information, the form of an update note), .claude/CLAUDE.md (the generated section "GSD Workflow Enforcement", for the entry point, read only), the writing-for-readers skill, and the Decisions and Move map of this plan's context</read_first>
  <action>
Prove the item on its thinnest path: one procedure, the pull request steps, leaves ADR-0030 for the skill with every
sentence that depends on it, the ADR keeps the decision and its reasons, and the gates pass (D-01 to D-07).

1. Invoke the `writing-for-readers` skill. The reader of the ADR is a maintainer who asks what the publication gate
   decides and why; the reader of the skill is the agent that carries a contribution out.
2. In ADR-0030, replace the pull request part (its intro and the seven numbered steps) by `### Pull requests` (D-02)
   with one decision paragraph: a pull request to an upstream project passes the same approval gate as an issue; it is
   prepared in a fork cloned outside this repository; it is judged against the upstream project's own code style and the
   inspection profile that the upstream project commits for IntelliJ IDEA; it goes through independent review rounds and
   a final review after the last sync; it is published only after the author approved the final diff and text. Keep the
   Why of the first upstream code contribution (#5328, 2026-11-27) and the Why of the committed profile (the recommended
   Qodana profile disables its inspections for test sources; the planted unused function in a test that was not reported
   on 2026-12-08; the author's choice of IDE parity on 2026-12-08 and 2026-12-09).
3. In ADR-0030, take out every sentence that depends on the numbered steps and move its content to the skill (D-01):
   the bullet Re-requested review (whole); the bullet Shared code first (whole); in the bullet Codex second opinion, the
   sentence on when it runs relative to the fresh-agent rounds, the local CodeRabbit review and the final review, keeping
   "it runs before the text goes to the author"; in the bullet Local CodeRabbit review, the sentence on when it runs
   relative to the review rounds, the sync and the final review, keeping that it runs again after the fixes until no
   finding is left unresolved; in the bullet Answer to an approach suggestion, the pointer to "the steps below" (the
   answer stays the prepared pull request). In the Decision Outcome sentence that lists the six parts, the fifth becomes
   "pull requests".
4. In the skill, add `## Pull request steps` (D-03) with a numbered list of seven items, each opening with the bold
   label of the ADR's step (Fork, Search first, Code style, Inspection, Review rounds, Final review, Publication), and
   carry every working detail of the old steps over, citing the ADR part a step serves instead of restating it (D-04):
   - Fork: the fork outside this repository, a branch freshly based on the upstream default branch, synced before every
     verification run and before publication.
   - Search first: the search runs before any code is written, including open and draft pull requests that touch the
     same code (point to the skill's own search steps, which Task 2 completes); then read and probe the shared code that
     the output of the fix passes through, before designing the fix, with the reason of UP-0023 and UP-0028.
   - Code style: the IntelliJ command-line formatter with the upstream scheme (the Axon Framework scheme file the ADR
     named) in dry-run mode with a separate IDE configuration directory; judge only the added lines and never reformat
     untouched legacy formatting.
   - Inspection: Qodana JVM Community in diff mode against the merge base, with the upstream committed IntelliJ profile
     passed by path (for Axon Framework the project default profile under `.idea/inspectionProfiles/`), on a separate
     `git worktree` of the fork because diff mode checks out the base commit, with the git directory mounted into the
     container; the planted probe (an unused private function in a test class) must be reported before the result
     counts; test fixtures that only reflection reads are accepted only by the author's decision. Carry the exact
     options and file names over from the ADR text.
   - Review rounds: each round is the independent fresh-agent review on the diff and the issue; rounds repeat until none
     finds a major defect, and a control review of the whole branch closes them; while the branch is unpublished, fold
     each fix into the commit that introduced the code, with a test that fails without it; when the rounds keep finding
     new layers of the same root problem, stop and ask as ADR-0030 says (part The contract of a fix, bullet Stop and ask
     about scope). Then, once the rounds have closed and the branch is synced, run the local CodeRabbit review and the
     Codex second opinion together, and run CodeRabbit again after the fixes.
   - Final review: once the base and the sync are final, a last review checks the code for regressions after the rebase
     and the pull request text against the code (every claim, table and behaviour list); it also covers the fixes of the
     Codex and CodeRabbit reviews.
   - Publication: push, pull request and comments only after the author approved the final diff and text (ADR-0030,
     part The approval gate); a response to a review that requested changes also re-requests that review after the
     push, the body edit and the reply, because the re-request is a separate action, with the reason of #7075
     (UP-0024: reply at 05:50Z, re-request at 06:02Z on 2026-12-07). Keep the re-request in one place of the skill:
     either here or in the publication plan of "Approval and publication", with a pointer from the other.
   Place the section after "Size and scope of a fix pull request".
5. In the skill, remove the copies this move creates (D-05): the "Start here" bullet that lists what ADR-0030 holds
   stops listing the numbered steps and says that ADR-0030 holds the decisions and their reasons while this skill holds
   the steps that carry them out and restates none of the decisions; the Verification bullet that sends Qodana to the
   ADR's step goes (the step is now in the skill). Leave the skill's description untouched (D-07).
6. In ADR-0030 (D-06): set `date` to the execution day; keep `decision-makers`; add right after the Decision Outcome
   sentence that lists the parts the paragraph for people that names the upstream-contribution skill in plain words and
   says that the author starts the work with a GSD quick task and approves every text and patch before it leaves; add at
   the end of More Information the update note, covering what this task moved (Task 2 extends the same note).
7. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify lines, each on its own. Fix every finding in
   the text. Commit both files with the subject
   `docs(261219-gtn): move the upstream pull request steps from ADR-0030 into the upstream-contribution skill`.
  </action>
  <verify>
    <automated>A=docs/adr/0030-upstream-publication-after-reviews-and-approval.md; S=.claude/skills/upstream-contribution/SKILL.md; F=$(git log --format=%H --reverse --grep=261219-gtn -- docs/adr .claude/skills) || F='READ OF THE LOG FAILED'; F=$(printf '%s\n' "$F" | head -n 1); BASE_REV=$(git rev-parse --verify -q "${F}^" 2>/dev/null) || BASE_REV=HEAD
grep -c -E '^[1-7]\. \*\*' "$A" # [HEAD=7 EXPECT==0 @c89330e9]
grep -c -E '^[1-7]\. \*\*(Fork|Search first|Code style|Inspection|Review rounds|Final review|Publication)\.\*\*' "$S" # [HEAD=0 EXPECT==7 @c89330e9]
grep -c -x '### Pull requests' "$A" # [HEAD=0 EXPECT==1 @c89330e9]
grep -c -x '### Pull request steps' "$A" # [HEAD=1 EXPECT==0 @c89330e9]
grep -c -F -- '--diff-start' "$A" # [HEAD=1 EXPECT==0 @c89330e9]
grep -c -F -- '--diff-start' "$S" # [HEAD=0 EXPECT>=1 @c89330e9]
grep -c -F 'CHANGES_REQUESTED' "$A" # [HEAD=3 EXPECT==0 @c89330e9]
grep -c -F 'CHANGES_REQUESTED' "$S" # [HEAD=0 EXPECT>=1 @c89330e9]
for l in 'Re-requested review' 'Shared code first'; do grep -q -F -- "**$l.**" "$A" && echo "still here: $l"; done | wc -l | tr -d ' ' # [HEAD=2 EXPECT==0 @c89330e9]
for l in Approval Self-contained Verified Disclosure 'Plain issue texts' 'The Discourse forum' 'Answers to maintainer responses' 'Answer to an approach suggestion' 'Fresh agent' 'Codex second opinion' 'Local CodeRabbit review' 'The CodeRabbit CLI and its version' 'Local CodeRabbit findings' 'The section Contract' 'Scope of a fix' 'Stop and ask about scope' 'Triage against the contract' 'Widening the contract' 'Behaves as core'; do test "$(grep -c -F -- "**$l.**" "$A")" -eq 1 || echo "lost: $l"; done | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: drop or duplicate a decision bullet while moving its steps]
grep -c -F 'pull request steps 1 to 7' "$S" # [HEAD=1 EXPECT==0 @c89330e9]
grep -c -x "date: \"$(date +%F)\"" "$A" # [HEAD=0 EXPECT==1 @c89330e9]
grep -c -F 'quick task 261219-gtn' "$A" # [HEAD=0 EXPECT==1 @c89330e9]
grep -c -F 'upstream-contribution skill' "$A" # [HEAD=0 EXPECT>=1 @c89330e9]
grep -c -F '`upstream-contribution`' "$A" # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: name the skill in a link form]
grep -c -F '.claude/skills/upstream-contribution' "$A" # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: name the skill by its path]
T=$(tr '\n' ' ' < "$S" | tr -s ' '); printf '%s' "$T" | grep -o -E '(bullet|part) [A-Z][A-Za-z ]*[A-Za-z]' | while IFS= read -r m; do k=${m%% *}; n=${m#* }; if [ "$k" = bullet ]; then grep -q -F -- "**$n.**" "$A" || echo "dangling bullet: $n"; else grep -q -x -F -- "### $n" "$A" || echo "dangling part: $n"; fi; done | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: rename or remove a part or bullet the skill points at]
D=$(git diff "$BASE_REV" -- "$S") || D='+description: READ OF THE DIFF FAILED'; printf '%s\n' "$D" | grep -c -E '^[-+]description:' # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: change the skill description, which regenerates the CLAUDE.md table]
R=build/reports/governance/adrs.txt; rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; if [ -f "$R" ]; then grep -c . "$R"; else echo 'REPORT MISSING'; fi # [HEAD=0 EXPECT==0 GUARD MUTATION: a broken front matter or a removed required section]
mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script claude-md link-cycles # [EXPECT exit 0]</automated>
  </verify>
  <done>ADR-0030 has no numbered steps and a `### Pull requests` decision paragraph with both reasons; the bullets Re-requested review and Shared code first and every ordering sentence that named a step are gone from it, while each of its 19 decision bullets keeps its label exactly once. The skill holds the seven labelled steps with every option and reason, its "Start here" no longer lists the steps as part of the ADR, and its description is unchanged. The ADR carries the execution day, one update note naming quick task 261219-gtn and a plain-words line for people. checkAdrs reported nothing, the Gradle gates ended `BUILD SUCCESSFUL`, the selected lint steps exited 0 on the committed content, and the commit is in place.</done>
</task>

<task type="auto">
  <name>Task 2: Move the remaining steps, remove the copies on both sides and repoint the references to moved text</name>
  <files>docs/adr/0030-upstream-publication-after-reviews-and-approval.md, .claude/skills/upstream-contribution/SKILL.md, docs/tooling.md</files>
  <read_first>docs/adr/0030-upstream-publication-after-reviews-and-approval.md and the skill file in this task's files (both as committed by Task 1), docs/adr/0013-upstream-records-and-workaround-markers.md (the Lifecycle bullet: Prior reports and the `reported` link, to cite), docs/templates/upstream-record.md (sections Prior reports, Contract and Local CodeRabbit review, to cite), docs/templates/upstream-issue.md (the comment, to confirm its citation), docs/adr/0044-findings-by-meaning-and-clarity-by-the-author.md (Findings judged by their meaning, to cite), docs/adr/0004-gsd-configuration.md (the bullets on what goes to OpenAI and the sandbox, read only), docs/tooling.md (every line that names ADR-0030, as at the item's base), .github/SECURITY.md (the line that cites ADR-0030, read only), any skill that 261219-gtk created or changed and that names ADR-0030, and the Decisions and Move map of this plan's context</read_first>
  <action>
Finish the move: every remaining step leaves ADR-0030, the copies on both sides go, and every reference to moved text
points to its new home (D-01, D-03, D-04, D-05, D-08).

1. Search first (D-02): in ADR-0030, rewrite the four bullets into one decision paragraph: the search for an existing
   report of the same problem in the upstream project comes before every upstream text and pull request and before any
   code of a fix, and runs again right before each text goes to the author; it is recorded in the section Prior reports
   of the record, whose content and required statuses ADR-0013 defines (cite, do not list); an existing report is joined
   and never duplicated by a new issue or a competing pull request, and the link counts for `reported` (ADR-0013). The
   Why paragraph stays as it is. In the skill's "Before drafting", add the steps: where the search runs (issues, pull
   requests open, draft, merged and closed, discussions and the forum), before a pull request also the open and draft
   pull requests that touch the same code, the repeat with competing pull requests included even when an earlier search
   exists, recording it as ADR-0013 says, and how to join an existing report (a comment on the issue, or a comment that
   joins the existing draft pull request). Keep the existing pacing bullet next to them.
2. Texts for maintainers: from Plain issue texts move the end-to-end check of the scenario (public API, default
   configuration, the user's entry point checked in the code) with its two reasons (#5379's narrower scenario, the
   `--auto` call on #7040) into "Writing the text"; the ADR keeps the user-report form and the Why of the #5379 request
   and of UP-0031. From Answers to maintainer responses move what the answer says and the logging of the response and
   each answer in the record into "After publication", next to the skill's pointer to that bullet; the ADR keeps when to
   answer, the acknowledgment and the rule against obvious posts with the Why. The Discourse forum and Answer to an
   approach suggestion stay whole.
3. Reviews: in ADR-0030, Fresh agent keeps that an independent fresh agent, seeing no earlier conclusions and working
   read-only, reviews every draft before the author; Codex second opinion keeps its decision sentences and the approval
   of 2026-12-10 but loses the sentence that names its command and request; Local CodeRabbit review loses the place and
   base of the run (inside the upstream clone, against the merge base with the upstream default branch) but keeps that
   the review runs under the upstream project's own CodeRabbit configuration; The CodeRabbit CLI and its version keeps the
   decision that the running version is checked against the pin before each local review and that no review runs on a
   mismatch, and loses the sentence on the version that the record logs (the record template owns the fields); Local
   CodeRabbit findings keeps the decision and loses the mechanics of a fix, of an answer to kept code and of triage
   entries; the bullet on the review brief of an issue draft goes whole. In the skill's review section (D-03), add each
   moved step once: what the fresh agent gets and that it verifies findings with probes; the review brief of an issue
   draft with its reason (UP-0031, 2026-12-11), citing ADR-0044 for how findings count; how the Codex second opinion and
   the local CodeRabbit review run, by a pointer to the owner of their commands (wherever 261219-gtk left them), plus the
   place and base of the CodeRabbit run and recording each run in the record section in the template's shape; the
   disposition of a local CodeRabbit finding (fold a fix into the commit that introduced the code, with a test for a
   defect; answer code that stays in the pull request body or a prepared reply; a triage entry alone is no disposition).
   Merge the skill's Verification pointer to the bullet Local CodeRabbit findings into this section.
4. The contract of a fix: from Triage against the contract move the findings table with its column and the check of
   what the code does with an input before a finding is called outside; from Widening the contract move how the approval
   message lists such an item on its own with its mark. Rewrite the skill's matching bullets (Verification and "Approval
   and publication") so each holds the step once and cites the ADR bullet for the decision.
5. Extend the update note of Task 1 with what this task moved and which copies became citations (D-06).
6. References (D-08): run `git grep -n -e 'ADR-0030' -e '0030-upstream'` over the tracked tree, excluding ADR-0030
   itself, `docs/upstream/`, the planning history (`.planning/` except `PROJECT.md`, `ROADMAP.md`, `STATE.md` and
   `codebase/`) and `.planning/REQUIREMENTS.md`. For each hit decide: it cites a decision that stays (leave it), or it
   places moved text in ADR-0030 (repoint it). At the planning HEAD the second kind is the issue draft's review brief, in
   two places of the tooling page and in the skill. On the tooling page, or in any file other than the skill, name the
   new home in plain words ("the upstream-contribution skill"), never as a code span with the skill name or a path into
   the skills directory, because the skill links the tooling page. A hit in a file outside this plan's files (for
   example a skill that 261219-gtk added) is repointed the same way and named in the SUMMARY. Change no ADR other than
   ADR-0030, no template and no `.github/` file: their citations name decisions that stay.
7. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify lines, each on its own. Fix every finding in
   the text. Commit with the subject
   `docs(261219-gtn): move the remaining upstream steps from ADR-0030 into the skill and repoint their references`.
  </action>
  <verify>
    <automated>A=docs/adr/0030-upstream-publication-after-reviews-and-approval.md; S=.claude/skills/upstream-contribution/SKILL.md; F=$(git log --format=%H --reverse --grep=261219-gtn -- docs/adr .claude/skills) || F='READ OF THE LOG FAILED'; F=$(printf '%s\n' "$F" | head -n 1); BASE_REV=$(git rev-parse --verify -q "${F}^" 2>/dev/null) || BASE_REV=HEAD
grep -c -i 'evidence chain' "$A" # [HEAD=1 EXPECT==0 @c89330e9]
grep -c -i 'evidence chain' "$S" # [HEAD=0 EXPECT>=1 @c89330e9]
grep -c -F 'with which queries' "$A" # [HEAD=1 EXPECT==0 @c89330e9]
grep -c -F 'with which queries' "$S" # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: copy the Prior reports content of ADR-0013 into the skill]
grep -c -F 'Inside contract?' "$A" # [HEAD=1 EXPECT==0 @c89330e9]
grep -c -F 'Inside contract?' "$S" # [HEAD=0 EXPECT>=1 @c89330e9]
grep -c -F 'codex exec' "$A" # [HEAD=1 EXPECT==0 @c89330e9]
grep -q -F -- '**Review brief for an issue draft.**' "$A"; echo $? # [HEAD=0 EXPECT==1 @c89330e9]
for l in Approval Self-contained Verified Disclosure 'Plain issue texts' 'The Discourse forum' 'Answers to maintainer responses' 'Answer to an approach suggestion' 'Fresh agent' 'Codex second opinion' 'Local CodeRabbit review' 'The CodeRabbit CLI and its version' 'Local CodeRabbit findings' 'The section Contract' 'Scope of a fix' 'Stop and ask about scope' 'Triage against the contract' 'Widening the contract' 'Behaves as core'; do test "$(grep -c -F -- "**$l.**" "$A")" -eq 1 || echo "lost: $l"; done | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: drop or duplicate a decision bullet while moving its steps]
M=$(git ls-files -- '*.md' ':!docs/adr' ':!docs/upstream' ':!.planning') && printf '%s\n' "$M" | tr '\n' '\0' | xargs -0 awk 'BEGIN{RS=""} { p=$0; gsub(/\n[ ]*[-*] /, ". ", p); gsub(/\n[ ]*[0-9]+\. /, ". ", p); gsub(/\n/, " ", p); gsub(/ +/, " ", p); k=split(p, s, /[.;] /); for (i=1;i<=k;i++) if (s[i] ~ /ADR-0030/ && s[i] ~ /brief (for|of the fact pass on) an upstream issue draft|brief that ADR-0030 holds/) n++ } END{print n+0}' || echo 'READ OF THE FILE LIST FAILED' # [HEAD=3 EXPECT==0 @c89330e9]
grep -c -E '`upstream-contribution`|\.claude/skills/upstream-contribution' docs/tooling.md # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: link the skill from the page it cites, closing a cycle]
git diff --quiet "$BASE_REV" -- docs/templates/upstream-record.md docs/templates/upstream-issue.md .github/SECURITY.md; echo $? # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: rewrite a citation of a kept decision]
T=$(tr '\n' ' ' < "$S" | tr -s ' '); printf '%s' "$T" | grep -o -E '(bullet|part) [A-Z][A-Za-z ]*[A-Za-z]' | while IFS= read -r m; do k=${m%% *}; n=${m#* }; if [ "$k" = bullet ]; then grep -q -F -- "**$n.**" "$A" || echo "dangling bullet: $n"; else grep -q -x -F -- "### $n" "$A" || echo "dangling part: $n"; fi; done | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: rename or remove a part or bullet the skill points at]
D=$(git diff "$BASE_REV" -- "$S") || D='+description: READ OF THE DIFF FAILED'; printf '%s\n' "$D" | grep -c -E '^[-+]description:' # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: change the skill description]
grep -c -F 'quick task 261219-gtn' "$A" # [HEAD=0 EXPECT==1 @c89330e9]
R=build/reports/governance/adrs.txt; rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; if [ -f "$R" ]; then grep -c . "$R"; else echo 'REPORT MISSING'; fi # [HEAD=0 EXPECT==0 GUARD MUTATION: a broken front matter or a removed required section]
mise x -- ./gradlew spotlessCheck checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script claude-md link-cycles # [EXPECT exit 0]</automated>
  </verify>
  <done>ADR-0030 holds no search checklist, no copy of the Prior reports content, no command, no review brief, no findings table and no mechanics of a CodeRabbit disposition, while each of its 19 decision bullets keeps its label once and the Search first part is one decision paragraph with its Why. The skill holds each moved step once, cites ADR-0030, ADR-0013, ADR-0044 and the record template for what they own, and its pointers all resolve. No non-record file places the issue draft's brief in ADR-0030 any more, the tooling page names the skill only in plain words, and the templates and `.github/SECURITY.md` are unchanged. The update note covers both tasks. checkAdrs reported nothing, the Gradle gates ended `BUILD SUCCESSFUL`, the selected lint steps exited 0, and the commit is in place.</done>
</task>

<task type="auto">
  <name>Task 3: Record the move map and the reference dispositions, apply the ADR-0029 review, write the SUMMARY and run the full gates</name>
  <files>.planning/quick/261219-gtn-move-the-step-by-step-procedures-out-of-docs-adr-0030-upstre/261219-gtn-SUMMARY.md</files>
  <read_first>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (Confirmation, the three questions), ADR-0030 at the item's base (`git show <base>:docs/adr/0030-upstream-publication-after-reviews-and-approval.md`) and as committed, the skill file and docs/tooling.md as committed, .planning/quick/261218-ts1-name-ci-jobs-in-one-style-state-the-job-naming-rule-in-its-o/261218-ts1-SUMMARY.md (the form of a review and of notes for the orchestrator), the verify-touched-modules skill (section 7, what to report)</read_first>
  <action>
Close the item: the account of every bullet, the references, the review and the full verification.

1. Review (ADR-0029, Confirmation): answer the three yes-or-no questions for ADR-0030, for the skill and for each other
   file this item changed, each starting with the artifact's purpose in one sentence. For question 2, take a distinctive
   phrase of each moved step and of each kept decision and `git grep` it outside the records, expecting one owner each
   (the skill for a step, ADR-0030 for a decision). A "no" that this item can fix without changing a decision is fixed in
   a new commit with a subject starting `fix(261219-gtn):`, after which the Task 1 and Task 2 verify lines run again. A
   "no" elsewhere is a finding with a one-line proposal. No verdict on whether a text is clear: the author alone confirms
   that (ADR-0044).
2. SUMMARY at the output path, in the summary template's form, with these sections in this order:
   - `## Move map`: one row for every bold bullet label of ADR-0030 at the item's base (33 labels, the seven steps
     included), with its kind, what stayed in the ADR, where its steps went in the skill (section name) and the task;
     add a row for every sentence moved from a paragraph without a label.
   - `## References`: every tracked file outside the records and the planning history that names ADR-0030 at the end,
     each with its disposition (unchanged, because it cites a decision that stays; or repointed, with the new words),
     and any file outside this plan's files that was changed, with the reason.
   - `## Duplications removed`: each copy removed on either side and the owner that is now cited.
   - `## ADR-0029 review`.
   - `## Notes for the orchestrator`: the shared todo "Move agent procedures from the docs into skills" stays pending for
     the batch close, and this item's part of it is done; the quick-task row for `.planning/STATE.md`; no governed path
     changed, so no label and no merge prompt; for the author's approval at the end: the move map (no decision changed),
     the unchanged skill description (D-07) and the paragraph for people in ADR-0030; what 261219-gtk had left in the
     skill and on the tooling page and how this item merged with it; the Bad consequence of ADR-0048 that names ADR-0030
     as still holding procedures, left unchanged for the batch close to decide; any finding outside this item.
   - `## Verification`: every command of step 3 with its result, in the form of section 7 of the verify-touched-modules
     skill.
   Whether the SUMMARY is committed by this executor or by the orchestrator follows the dispatch constraints.
3. Run the verify lines, each on its own. The full `scripts/lint.sh` runs after the last commit, because its `eol` step
   skips while tracked files differ from `HEAD`; record its summary line. No Kotlin or Gradle file changed, so Qodana
   does not run.
  </action>
  <verify>
    <automated>A=docs/adr/0030-upstream-publication-after-reviews-and-approval.md; S=.claude/skills/upstream-contribution/SKILL.md; SUM=.planning/quick/261219-gtn-move-the-step-by-step-procedures-out-of-docs-adr-0030-upstre/261219-gtn-SUMMARY.md; F=$(git log --format=%H --reverse --grep=261219-gtn -- docs/adr .claude/skills) || F='READ OF THE LOG FAILED'; F=$(printf '%s\n' "$F" | head -n 1); BASE_REV=$(git rev-parse --verify -q "${F}^" 2>/dev/null) || BASE_REV=HEAD
for h in '## Move map' '## References' '## Duplications removed' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$h" "$SUM" 2>/dev/null || echo "missing: $h"; done | wc -l | tr -d ' ' # [HEAD=6 EXPECT==0 @c89330e9]
B0=$(git show "$BASE_REV:$A") || B0='READ OF THE BASE FAILED'; printf '%s\n' "$B0" | grep -o -E '\*\*[^*]+\.\*\*' | sed -E 's/^\*\*(.*)\.\*\*$/\1/' | sort -u | while IFS= read -r l; do awk '/^## Move map/{f=1; next} /^## /{f=0} f' "$SUM" 2>/dev/null | grep -q -F -- "$l" || echo "missing: $l"; done | wc -l | tr -d ' ' # [HEAD=33 EXPECT==0 @c89330e9]
G=$(git grep -l -F -e 'ADR-0030' -e '0030-upstream' -- ':!docs/adr/0030-upstream-publication-after-reviews-and-approval.md' ':!docs/upstream' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos' ':!.planning/debug' ':!.planning/notes' ':!.planning/spikes' ':!.planning/seeds' ':!.planning/research' ':!.planning/RETROSPECTIVE.md' ':!.planning/*-MILESTONE-AUDIT.md' ':!.planning/knowledge-reconciliation.md' ':!.planning/REQUIREMENTS.md') || G='READ OF THE GREP FAILED'; printf '%s\n' "$G" | while IFS= read -r f; do awk '/^## References/{s=1; next} /^## /{s=0} s' "$SUM" 2>/dev/null | grep -q -F -- "$f" || echo "missing: $f"; done | wc -l | tr -d ' ' # [HEAD=15 EXPECT==0 @c89330e9]
L=$(git log --format= --name-only --grep=261219-gtn "$BASE_REV"..HEAD) || L='READ OF THE LOG FAILED'; printf '%s\n' "$L" | sed '/^$/d' | sort -u | grep -E '^(docs/upstream/|docs/adr/|docs/templates/|\.github/|\.planning/)' | grep -v -x -E 'docs/adr/0030-upstream-publication-after-reviews-and-approval\.md|\.planning/quick/261219-gtn-[^/]+/261219-gtn-(PLAN|SUMMARY)\.md' | grep -c . # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: edit a record, another ADR, a template, a .github file or the planning history]
printf '%s\n' "$L" | sed '/^$/d' | sort -u | grep -v -x -E 'docs/adr/0030-upstream-publication-after-reviews-and-approval\.md|\.claude/skills/upstream-contribution/SKILL\.md|docs/tooling\.md|\.planning/quick/261219-gtn-[^/]+/261219-gtn-(PLAN|SUMMARY)\.md' | while IFS= read -r f; do grep -q -F -- "$f" "$SUM" 2>/dev/null || echo "unplanned: $f"; done | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @c89330e9 GUARD MUTATION: commit another file under a 261219-gtn subject without naming it in the SUMMARY]
R=build/reports/governance/adrs.txt; rm -f "$R"; mise x -- ./gradlew checkAdrs --console=plain; if [ -f "$R" ]; then grep -c . "$R"; else echo 'REPORT MISSING'; fi # [HEAD=0 EXPECT==0 GUARD MUTATION: break the ADR in a review fix]
mise x -- ./gradlew spotlessCheck checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh # [EXPECT exit 0 on the final commit; a local fallback is reported in the SUMMARY with its notice]</automated>
  </verify>
  <done>The SUMMARY has the six sections; its move map accounts for all 33 labels of the base ADR-0030 and every moved unlabelled sentence; its references section names every non-record file that cites ADR-0030 with a disposition; the ADR-0029 review answers the three questions for every changed file; no record, other ADR, template, `.github/` file or planning-history file changed under a 261219-gtn subject, and every other changed file is named. checkAdrs reported nothing, the Gradle gates ended `BUILD SUCCESSFUL` and the full `scripts/lint.sh` exited 0 on the final commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| ADR-0030 to every upstream publication | The approval gate decides that nothing leaves the repository without the author's approval; a lost rule weakens it |
| the skill to the agent that publishes | An agent follows the skill; a step lost or changed in the move changes what reaches a maintainer |
| documents to the link graph | The skill links the tooling page and the templates; a link back closes a cycle that the Lint job rejects |
| sibling 261219-gtk to this item | Both edit the skill and the review text of the tooling page; this item runs after it |
| repository to the public | The edited ADR, skill, page and SUMMARY become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261219-gtn-01 | Elevation of privilege | the approval gate and the other decisions of ADR-0030 | medium | mitigate | A gate keeps each of the 19 decision bullets exactly once in Tasks 1 and 2; the move map in the SUMMARY accounts for every one of the 33 base labels; the author reads the ADR diff before merge |
| T-261219-gtn-02 | Tampering | the moved steps (planted Qodana probe, version check, re-request, review brief, triage table) | medium | mitigate | Token gates prove the diff-mode option, the requested-changes review state and the triage column reached the skill and left the ADR; the ADR-0029 question 2 search confirms one owner per step |
| T-261219-gtn-03 | Tampering | the link graph between the skill, the tooling page and ADR-0030 | low | mitigate | ADR-0030 and the tooling page name the skill in plain words only (guard gates); the link-cycles step runs in Tasks 1 to 3 |
| T-261219-gtn-04 | Repudiation | records, other ADRs and planning history | low | mitigate | A guard gate fails when a 261219-gtn commit touches `docs/upstream/`, another ADR, a template, `.github/` or the planning history; the older update notes of ADR-0030 stay as written and a new dated note records the move |
| T-261219-gtn-05 | Tampering | merge with 261219-gtk's changes to the skill and the page | low | mitigate | `depends_on` orders the items; the executor merges into the sections at its base and names in the SUMMARY what it found and how it merged |
| T-261219-gtn-06 | Information disclosure | text added to a public repository | low | accept | The moved text is already public in ADR-0030; no token, local path with a user name or e-mail address is added, and gitleaks runs in the hook |
| T-261219-gtn-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is planned; every tool runs from the existing `mise.lock` pins |
</threat_model>

<verification>
- Decisions: ADR-0030 keeps every decision with its dated reason, its six parts (the fifth now "Pull requests"), the
  execution day as `date`, one update note naming quick task 261219-gtn and one plain-words line for people.
- Steps: the skill holds the seven labelled pull request steps and every other moved step once, cites the owners of the
  decisions, the Prior reports content and the record template's fields, and keeps its description.
- References: no non-record file places moved text in ADR-0030; the tooling page names the skill in plain words only;
  the templates, `.github/SECURITY.md` and the other ADRs are unchanged.
- Gates: checkAdrs reports nothing;
  `mise x -- ./gradlew spotlessCheck checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`; `mise x -- scripts/lint.sh` exits 0 on the final commit. No Kotlin or Gradle file changes, so
  Qodana does not run.
</verification>

<success_criteria>
- An agent that loads the upstream-contribution skill finds every step from the search to the status report there, and
  needs ADR-0030 only for why a step exists.
- A reader of ADR-0030 sees the decisions and their reasons, and one line that says where the steps live and how the
  author starts the work.
- Each rule has one owner, no link cycle exists, and the SUMMARY accounts for every bullet that moved or stayed.
</success_criteria>

<output>
Create `.planning/quick/261219-gtn-move-the-step-by-step-procedures-out-of-docs-adr-0030-upstre/261219-gtn-SUMMARY.md` when done
</output>
