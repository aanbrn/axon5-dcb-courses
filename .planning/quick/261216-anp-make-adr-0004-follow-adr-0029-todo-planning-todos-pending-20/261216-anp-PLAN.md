---
phase: quick-261216-anp
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0004-gsd-configuration.md
  - docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md
  - .planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md
files_deleted:
  - .planning/todos/pending/2026-12-14-make-adr-0004-follow-adr-0029.md
autonomous: true

must_haves:
  truths:
    - "`docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md` exists, follows `docs/templates/adr.md` (status accepted, title `# ADR-0032: ...`, Context and Problem Statement, Considered Options, Decision Outcome with Consequences and Confirmation, More Information, no Coming from aggregates subsection) and states the knowledge-reconciliation decision once, in its current form: the capability that delivers the skill call at ship time, the install model, the record of a run, the six rejected options, the consequences, the controls, the spike of 2026-12-10 and the revisit trigger"
    - "ADR-0032 states no routing rule (where each kind of knowledge goes) and no summary of the skill's steps; it names the `reconcile-knowledge` skill as the owner of the procedure and the routing"
    - "ADR-0004 no longer holds the reconciliation decision, its rejected options 34-39, its three consequences or its revisit trigger; it keeps the whole-file pin, the change procedure, its seven other decisions and options 1-33; its date is 2026-12-16 and an update note under More Information links ADR-0032 as the new home of the moved decision"
    - "The Codex decision of ADR-0004 keeps the decision, the egress approval and the accepted residual risk, and cites `docs/tooling.md`, section Reviews, for the setup of the CLI instead of restating it"
    - "The todo is in `.planning/todos/completed/` with an Outcome note that answers each of its findings; the SUMMARY lists every place that cites ADR-0004 for the moved rule, with the pending todo that will repoint it"
    - "`docs/tooling.md`, `.claude/skills/reconcile-knowledge/SKILL.md`, `.claude/CLAUDE.md`, `scripts/doctor.sh` and ADR-0014 are unchanged"
    - "`mise x -- scripts/lint.sh`, `spotlessCheck` and both architecture suites pass on the committed tree, and `checkAdrs` reports no problem other than the sibling numbers ADR-0030 and ADR-0031 that batch 261216-ann creates in other items"
  artifacts:
    - path: "docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md"
      provides: "The knowledge-reconciliation decision as its own record"
      contains: "# ADR-0032: Knowledge reconciliation before a phase ships"
    - path: "docs/adr/0004-gsd-configuration.md"
      provides: "The pinned GSD configuration and the reasons of its keys, with an update note that points to ADR-0032"
      contains: "](0032-knowledge-reconciliation-before-a-phase-ships.md)"
    - path: ".planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md"
      provides: "The closed todo with its Outcome note"
      contains: "## Outcome"
  key_links:
    - from: "docs/adr/0004-gsd-configuration.md"
      to: "docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md"
      via: "the update note under More Information, a reason citation from one record to another (ADR-0029, rule 4)"
    - from: ".claude/skills/reconcile-knowledge/SKILL.md"
      to: "docs/adr/0004-gsd-configuration.md"
      via: "the skill still cites ADR-0004 for the decision; the update note keeps that citation resolvable until the skill's own todo repoints it to ADR-0032"
---

<objective>
Do the todo `.planning/todos/pending/2026-12-14-make-adr-0004-follow-adr-0029.md` (read it in full) for batch item
261216-anp: move the knowledge-reconciliation decision out of `docs/adr/0004-gsd-configuration.md` into the new record
`docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md` (number 0032 and no other), stated once in its current
form and following `docs/templates/adr.md`. ADR-0004 keeps the `.planning/config.json` policy and cites the new ADR.
Apply the review question of ADR-0029 to both records and close the todo with an Outcome note.

Purpose: ADR-0029 rule 1 (one purpose per artifact). ADR-0004 pins `.planning/config.json` and records the reason of its
keys; the reconciliation decision pins no key of that file and changes for another reason. Rule 2 (one owner per rule):
the routing rule and the summary of the skill's steps are copies of what the `reconcile-knowledge` skill owns, and the
Codex section of ADR-0004 restates setup rules that `docs/tooling.md`, section Reviews, owns.

Output: one new ADR, one changed ADR, the todo moved to `completed/` with an Outcome note. Simplest first: move text,
do not reword what stays; the only new sentences are the ones this plan gives word for word.
</objective>

<planning_decisions>
Decisions taken at planning time (report them at the final approval; do not reopen them during execution):

- Scope of the move. Everything in ADR-0004 that belongs to the reconciliation decision moves: options 34-39 (lines
  97-105 at HEAD 39501581), the decision section (lines 472-531), the three consequences (lines 558-561) and the revisit
  bullet (lines 604-606). Nothing else of ADR-0004 moves.
- Rule 1 for what stays. After the move, each remaining decision of ADR-0004 records the reason of keys of
  `.planning/config.json` (the whole-file pin, `agent_tools`, `agent_skills`, the `workflow` gate keys, `runtime` and
  `resolve_model_ids`, the mapper overrides, the `review` keys), which is the one purpose its section "Recording later
  keys" gives the record. The `.claude/settings.json` Bash cap and the root `AGENTS.md` in the Codex section exist only
  because `review.default_reviewers` names codex, so they belong to that key's decision. The audit's suggestion to also
  split the Codex reviewer and the gate commands into their own records is therefore not taken; the item assigns only
  ADR number 0032, and the Outcome note gives this reason.
- Rule 2, routing rule. The owner of the routing rule (where each kind of knowledge goes) is the `reconcile-knowledge`
  skill, as both this todo's fix and the Solution of the skill's own todo say. ADR-0032 drops the routing sentences
  (ADR-0004 lines 485-486) and names the skill as owner. The ADR-0014 todo names ADR-0004 as the owner of this rule; the
  SUMMARY flags that pointer as outdated.
- Rule 2, skill steps. The last sentence of the What paragraph (lines 479-481, from "The skill extracts" to the end of
  the paragraph) summarises the skill's steps and is replaced by one pointer sentence. The second sentence of the Record
  paragraph (the start point of the next run) is dropped, because the skill's section Log format owns it. The sentences
  that carry a decision with its reason stay: memory edits after the merge (option 39), the unchanged configuration and
  graduation, the advisory step (option 37).
- Rule 2, Codex setup. This todo is where the owner of the Codex CLI setup is chosen (the `docs/tooling.md` todo defers to
  it): `docs/tooling.md`, section Reviews, paragraph Setup, owns it. ADR-0004 keeps the decision, the egress approval and
  the residual risk, and cites the section for the setup. Option 30 still records why the CLI is not in mise.
- Front matter of ADR-0032: status "accepted" (the author decided on 2026-12-10), date "2026-12-16" (the day the record
  was written), decision-makers the author with the decision date and quick task 261210-jq8, which recorded it. No
  Coming from aggregates subsection: a tooling decision, which the template leaves without it.
- No edit outside the three files: `docs/tooling.md`, the `reconcile-knowledge` skill, `.claude/CLAUDE.md`,
  `scripts/doctor.sh`, ADR-0014, the other todos and `.planning/STATE.md` stay as they are. The SUMMARY lists the places
  that still cite ADR-0004 for the moved rule; the update note in ADR-0004 keeps those citations resolvable meanwhile.
- Sibling ADR numbers. `checkAdrs` fails on a gap in the numbering. In this item's isolated worktree ADR-0030 and ADR-0031
  (item 261216-ano) do not exist yet, so the per-item gate accepts exactly those two gap lines and nothing else. The
  merged batch passes `checkAdrs` only when both exist; that check belongs to the orchestrator after the merge.
</planning_decisions>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` on): the detector over the item text returned `detected: false` with no
  signals, so no coverage matrix.
- Assumption delta: `assumption-delta scan 261216-anp` returned `skipped: phase_unresolved`, because a quick-batch item
  has no ROADMAP phase section; the checkpoint does not fire.
- Schema push detection (`workflow.schema_push_detection` not set): no schema file is in scope (Markdown records only),
  so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below; no threat reaches high.
</checkpoint_detectors>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-make-adr-0004-follow-adr-0029.md
@docs/adr/0004-gsd-configuration.md
@docs/templates/adr.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Line numbers below are those of HEAD 39501581; re-locate each passage with grep before editing.

Other passages to read (only these ranges):

- `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` lines 80-87 (the four rules) and 165-179
  (Confirmation, the review question).
- `.claude/skills/reconcile-knowledge/SKILL.md` lines 1-21 (purpose and Rules) and 65-81 (section 5, the routes), to
  confirm that the skill states the routing rule ADR-0032 leaves to it, and lines 114-118 (Log format), which state the
  start point of the next run.
- `docs/tooling.md` lines 683-689 (Reviews, paragraph Setup), to confirm that it states the Codex setup ADR-0004 drops.
- `docs/adr/0001-workflow-permissions-and-required-checks.md` lines 91-98, the form of an update note.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Move the reconciliation decision into ADR-0032 and leave a pointer in ADR-0004, end to end</name>
  <files>docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md, docs/adr/0004-gsd-configuration.md</files>
  <read_first>
    - docs/adr/0004-gsd-configuration.md (the whole file, once; the todo asks for a full-depth reading)
    - docs/templates/adr.md
    - .planning/todos/pending/2026-12-14-make-adr-0004-follow-adr-0029.md
  </read_first>
  <action>
The whole decision moves in one commit: the new record, the removal from ADR-0004 and the pointer.

1. Create `docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md`. Wrap prose by hand at 120 columns (Prettier
   preserves line breaks here), use straight ASCII quotes, and keep moved sentences word for word unless a step below
   says otherwise. Structure, in this order:
   a. Front matter, flat lines with double-quoted strings: `status: "accepted"`, `date: "2026-12-16"`,
      `decision-makers: ["repository author (decision of 2026-12-10, quick task 261210-jq8)"]`. No other key.
   b. Title: `# ADR-0032: Knowledge reconciliation before a phase ships, through a project GSD capability`.
   c. `## Context and Problem Statement`, two paragraphs, no subsection headings:
      - First paragraph, this wording: "Claude Code keeps an auto-memory for this project on each machine, and sessions
        save working rules and procedures into it." Then ADR-0004 line 483 without its bold label and line 484 up to
        "holds them there." (the two sentences on procedures in the memory of one machine and the author decision of
        2026-12-10), word for word. Then: "The project skill `reconcile-knowledge` owns that step: its procedure and its
        routing, which decides where each piece of knowledge goes."
      - Second paragraph, this wording: "The question is how the step reaches the orchestrator at every phase ship, so
        that it is not skipped when it is not on the author's mind, while it never blocks the ship and changes nothing in
        the GSD configuration that ADR-0004 pins."
      - The routing sentences of ADR-0004 lines 485-486 do not move (planning decision, the skill owns them).
   d. `## Considered Options`: a bullet list. First bullet, this wording: "A project GSD capability that asks the
      orchestrator to run the skill before a phase ships, installed per checkout and advisory (chosen)." Then options 34
      to 39 of ADR-0004 (lines 97-105), one bullet each, in their order, word for word without their numbers.
   e. `## Decision Outcome`, opening with this sentence: 'Chosen option: "a project GSD capability that asks the
      orchestrator to run the skill before a phase ships", because only a hook at ship time reminds the orchestrator of
      the step, and the capability needs no key in `.planning/config.json`.' Then these level-3 sections:
      - `### What runs, and when`: the What paragraph of ADR-0004 (lines 474-481) without its bold label, word for word up
        to "can change between releases.", with two glosses for terms a contributor may not know: after "A project GSD
        capability" insert ", an extension that the repository defines for GSD and each checkout installs," (so the
        sentence reads "A project GSD capability, an extension ..., delivers the call."), and directly after "at
        `ship:pre`" insert " (in `/gsd-ship`, before the phase branch is pushed)". Replace the paragraph's last sentence
        (from "The skill extracts" to the paragraph end) with: "The skill owns the procedure, the author's approval of
        every change included." Then a second paragraph: the fifth Controls bullet of ADR-0004
        (lines 526-528, the unchanged configuration and graduation) as prose, word for word.
      - `### How a checkout installs it`: the Install model paragraph (lines 488-491) without its bold label, word for
        word.
      - `### The record of each run`: the Record paragraph (lines 530-531) without its bold label, keeping its first and
        third sentences word for word and dropping the second (the start point of the next run, owned by the skill's
        section Log format).
      - `### Consequences`: first the bullet "Good, because the project knowledge of each phase reaches reviewed
        repository files before the phase ships, instead of staying in the memory of one machine." Then the three
        consequences of ADR-0004 lines 558-561, each prefixed with "Bad, because " and its first letter lower-cased,
        otherwise word for word.
      - `### Confirmation`: the sentence "Four controls keep the step in place:" and then Controls bullets one to four of
        ADR-0004 (lines 517-525: the doctor step, the skill's self-check, the ask rules, the governed source), word for
        word.
   f. `## More Information`:
      - First a bullet, this wording: "Moved from ADR-0004 on 2026-12-16 (quick task 261216-anp), where the decision was
        recorded on 2026-12-10, because it pins no key of `.planning/config.json` (ADR-0029, rule 1). The decision did
        not change; the routing of knowledge and the steps of the procedure are left to the skill that owns them."
      - `### Spike of 2026-12-10`: ADR-0004 lines 493-513 without the bold label (the introductory sentence and its eight
        bullets), word for word.
      - `### When to revisit`: the Knowledge reconciliation bullet of ADR-0004 (lines 604-606) as one paragraph that
        starts "Revisit when a GSD release changes the capability or loop contract", otherwise word for word.
2. Edit `docs/adr/0004-gsd-configuration.md`:
   a. Remove options 34 to 39 (lines 97-105). Options 1 to 33 and their numbers stay.
   b. Remove the whole knowledge-reconciliation decision section (lines 472-531, from its level-3 heading to the end of
      the Record paragraph), so that `### Consequences` follows the Codex section.
   c. Remove the three reconciliation consequences (lines 558-561) and the Knowledge reconciliation bullet of When to
      revisit (lines 604-606).
   d. Set the front matter date to "2026-12-16".
   e. Under `## More Information`, before `### Recording later keys`, add one bullet, this wording: "Updated on
      2026-12-16 (recorded by quick task 261216-anp): the decision that knowledge is reconciled before a phase ships
      moved, with its rejected options, consequences and revisit trigger, to
      [ADR-0032](0032-knowledge-reconciliation-before-a-phase-ships.md), because it pins no key of `.planning/config.json`
      (ADR-0029, rule 1). No decision that stays here changed." Task 2 inserts one sentence before the last one.
   f. Change nothing else in ADR-0004.
3. Check the format of both files: `npx --yes prettier@3.10.2 --check` on them, or fix with
   `mise x -- ./gradlew spotlessApply --console=plain` (it formats `docs/` only, never `.planning/` or `.claude/`).
4. Commit both files: `docs(261216-anp): move the knowledge-reconciliation decision from ADR-0004 into ADR-0032`.
  </action>
  <verify>
    <automated>A=docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md; B=docs/adr/0004-gsd-configuration.md; flat(){ tr '\n' ' ' <"$1" | tr -s ' '; }; m=0; for p in 'A `step` hook with `ref.skill`' 'A global-scope install of the capability' 'A blocking gate that halts the ship until a reconciliation record exists' 'Switching `features.global_learnings` on' 'Editing the memory at ship time, before the pull request merges' 'The range is capped on purpose' 'a cloned repository cannot activate a capability by itself' 'Memory edits follow only after the phase pull request merges' 'Graduation promotes recurring clusters across phases' 'asks before `capability install` and `capability update`' 'After the consent record was deleted' 'phase ship costs an extraction and an approval round' 'when the orchestrator skips a reconciliation despite the contribution' 'The skill owns the procedure' 'Procedures that live only in the memory of one machine are not reviewed, not shared and lost with the machine'; do flat "$A" | grep -q -F -- "$p" || { echo "missing in ADR-0032: $p"; m=1; }; done; for h in 'the policy pins the whole file' 'the planner may search the web' 'GSD agents load skills through' 'the execute-phase gates run the Gradle build' 'the runtime and the model-ID mode are explicit' 'the codebase mapper runs on opus at high effort' 'Codex is the default cross-AI reviewer'; do grep -q "^### Decision: $h" "$B" || { echo "missing decision in ADR-0004: $h"; m=1; }; done; test $m = 0 && grep -q '^# ADR-0032: Knowledge reconciliation before a phase ships' "$A" && grep -q '^status: "accepted"$' "$A" && grep -q '^## Context and Problem Statement$' "$A" && grep -q '^## Considered Options$' "$A" && grep -q '^## Decision Outcome$' "$A" && grep -q '^### Consequences$' "$A" && grep -q '^### Confirmation$' "$A" && grep -q '^## More Information$' "$A" && ! grep -q -e '^### Coming from aggregates' -e '^### In this project' "$A" && ! flat "$A" | grep -q -F -e 'nearly every session' -e 'baseline of the next run' -e 'routes each one' && ! grep -q -e '^### Decision: knowledge is reconciled' -e '^3[4-9]\. ' "$B" && ! flat "$B" | grep -q -F -e 'ref.skill' -e 'engines.gsd' -e 'knowledge-reconciliation.md' -e 'nearly every session' -e 'skips a reconciliation despite' -e 'phase ship costs an extraction' && grep -q '^33\. The English rule only in the GSD prompt' "$B" && grep -q '^date: "2026-12-16"$' "$B" && grep -q '](0032-knowledge-reconciliation-before-a-phase-ships.md)' "$B" && { rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain >/dev/null 2>&1; true; } && test -f build/reports/governance/adrs.txt && ! grep -v -x -E 'docs/adr: ADR-003[01] is missing; numbering runs from 0001 without gaps' build/reports/governance/adrs.txt | grep -q . && npx --yes prettier@3.10.2 --check "$A" "$B" && mise x -- scripts/lint.sh link-cycles typos vale latin-script editorconfig</automated>
    <!-- moved phrases in ADR-0032: [HEAD=absent EXPECT==present @39501581]; each phrase is present in ADR-0004 at HEAD, so a verbatim move satisfies it -->
    <!-- routing rule, start-point sentence and step summary in ADR-0032: [HEAD=absent EXPECT==absent @39501581 GUARD MUTATION: moving the routing sentences, the start-point sentence or the step-summary sentence of ADR-0004 into ADR-0032 word for word turns the gate red] -->
    <!-- moved literals in ADR-0004 (ref.skill, engines.gsd, the log path, routing, revisit, consequence; options 34-39; the decision heading): [HEAD=present EXPECT==absent @39501581] -->
    <!-- the seven decision headings that stay in ADR-0004: [HEAD=present EXPECT==present @39501581 GUARD MUTATION: removing or renaming any of them turns the gate red] -->
    <!-- option 33 in ADR-0004: [HEAD=present EXPECT==present @39501581 GUARD MUTATION: renumbering or removing options 1-33 turns the gate red] -->
    <!-- date 2026-12-16 and the ADR-0032 link in ADR-0004: [HEAD=absent EXPECT==present @39501581] -->
    <!-- checkAdrs report lines other than the sibling gaps 0030/0031: [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: a front-matter key outside the template, a title number other than 0032 or a missing required section in ADR-0032 turns the gate red] -->
    <!-- The Prettier check and the five lint steps pass at HEAD; they guard the edit. -->
  </verify>
  <done>ADR-0032 holds the whole reconciliation decision once, in template form, without the routing rule or the step
  summary; ADR-0004 holds none of it, keeps its seven other decisions and options 1-33, carries date 2026-12-16 and the
  update note with the ADR-0032 link; `checkAdrs` reports only the sibling gaps; one commit holds both files.</done>
</task>

<task type="auto">
  <name>Task 2: Leave the Codex CLI setup to docs/tooling.md and answer the ADR-0029 review question for both records</name>
  <files>docs/adr/0004-gsd-configuration.md, docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md</files>
  <read_first>
    - docs/tooling.md lines 683-689 (Reviews, paragraph Setup)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 80-87 and 165-179
    - .claude/skills/reconcile-knowledge/SKILL.md lines 1-21, 65-81 and 114-118
  </read_first>
  <action>
1. Owner check, noted for the SUMMARY with file and line: `docs/tooling.md`, section Reviews, paragraph Setup (lines
   683-689 at HEAD), states how to install and sign in to the Codex CLI, that mise does not pin it and CI never runs it,
   that doctor checks it, and which sandbox setting the configuration file must keep. Stated, so no owner edit.
2. In the Codex decision of `docs/adr/0004-gsd-configuration.md`:
   a. The sandbox bullet (line 461 at HEAD): replace the clause that follows "the lane passes no sandbox option" up to the
      end of that sentence (the clause on what the user's Codex configuration file must not set) with "; the setup in
      `docs/tooling.md`, section "Reviews", keeps it read-only." Keep the next sentence, on what the read-only sandbox
      stops, word for word.
   b. The host-tool bullet (lines 468-470): make it read "The Codex CLI is a host tool, like Claude Code (option 30).
      `docs/tooling.md`, section "Reviews", has the setup and the second-opinion command." The setup facts after "like
      Claude Code" and the doctor sentence go, because the Setup paragraph owns them; option 30 keeps the reason the CLI
      is not in mise.
   c. In the update note under More Information, insert before its last sentence: "The Codex decision cites
      `docs/tooling.md`, section "Reviews", for the setup of the CLI instead of restating it (ADR-0029, rule 2)."
   d. The egress bullet, the residual-risk bullet, the `AGENTS.md` bullet, the Bash-cap bullet and every other line stay.
3. Answer the three questions of the review question in ADR-0029 Confirmation for ADR-0032 and for ADR-0004 as changed,
   and note each answer for the SUMMARY:
   - Question 1. Planned answers: ADR-0032 records how knowledge is reconciled before a phase ships and changes when that
     delivery changes; ADR-0004 records how `.planning/config.json` is pinned and the reason of each non-obvious key, and
     changes when the file or its pin changes (planning decision Rule 1). If either answer is no for another reason,
     stop and report it instead of splitting further, because the item assigns no other ADR number.
   - Question 2. A no caused by this plan (a sentence of ADR-0032 that copies the skill or another owner, beyond what the
     planning decisions keep as decisions with reasons) is fixed here in a new commit. A no that predates this plan goes
     into the SUMMARY with the pending todo that owns it, unfixed: `docs/tooling.md` copying the install model, the doctor
     step or the residual risk belongs to `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md`;
     the skill restating decisions of ADR-0032 (graduation, memory edits after the merge, the unset learnings key)
     belongs to `.planning/todos/pending/2026-12-14-make-the-reconcile-knowledge-skill-follow-adr-0029.md`.
   - Question 3. Both are records, so their links out are reason citations (ADR-0029 rule 4); the answer is yes unless an
     ordinary artifact gained a link back, which this plan does not add.
   A no is a finding, never a verdict on clarity.
4. Apply the check before showing a draft of `writing-for-readers` to the sentences this plan adds to ADR-0032 (the
   Context, the chosen option, the two glosses, the pointer sentence, the Good consequence, the Confirmation lead-in and
   the More Information bullet), read as a contributor who uses GSD but has not seen the decision. Fix a no in those
   sentences only; moved sentences stay word for word. Note the result for the SUMMARY; the author alone confirms that
   the text is clear.
5. Commit: `docs(261216-anp): leave the Codex CLI setup of ADR-0004 to docs/tooling.md`.
  </action>
  <verify>
    <automated>A=docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md; B=docs/adr/0004-gsd-configuration.md; flat(){ tr '\n' ' ' <"$1" | tr -s ' '; }; m=0; for h in 'the policy pins the whole file' 'the planner may search the web' 'GSD agents load skills through' 'the execute-phase gates run the Gradle build' 'the runtime and the model-ID mode are explicit' 'the codebase mapper runs on opus at high effort' 'Codex is the default cross-AI reviewer'; do grep -q "^### Decision: $h" "$B" || { echo "missing decision in ADR-0004: $h"; m=1; }; done; test $m = 0 && ! flat "$B" | grep -q -F -e 'Homebrew cask' -e 'codex login' -e 'sandbox_mode' && flat "$B" | grep -q -F 'The read-only sandbox stops writes and network access of the commands that Codex runs, not reads' && flat "$B" | grep -q -F 'Residual risk, accepted by the author on 2026-12-10' && flat "$B" | grep -q -F 'The Codex CLI in an opt-in mise environment' && flat "$B" | grep -q -F 'The Codex CLI is a host tool, like Claude Code (option 30)' && flat "$B" | grep -q -F 'section "Reviews", has the setup and the second-opinion command' && flat "$B" | grep -q -F '(ADR-0029, rule 2)' && flat "$B" | grep -q -F 'No decision that stays here changed.' && ! flat "$A" | grep -q -F -e 'nearly every session' -e 'baseline of the next run' -e 'routes each one' && git diff --quiet 39501581 -- docs/tooling.md .claude/skills/reconcile-knowledge .claude/CLAUDE.md && npx --yes prettier@3.10.2 --check "$A" "$B" && mise x -- scripts/lint.sh link-cycles typos vale latin-script editorconfig</automated>
    <!-- each Codex setup literal in ADR-0004: [HEAD=1 EXPECT==0 @39501581] -->
    <!-- the seven decision headings that stay in ADR-0004: [HEAD=present EXPECT==present @39501581 GUARD MUTATION: removing or renaming any of them turns the gate red] -->
    <!-- the sandbox fact, the residual risk, option 30 and the cited Reviews setup sentence in ADR-0004: [HEAD=present EXPECT==present @39501581 GUARD MUTATION: removing the residual risk, the read-only fact or option 30 turns the gate red] -->
    <!-- the rewritten host-tool sentence and the rule-2 sentence of the update note: [HEAD=absent EXPECT==present @39501581] -->
    <!-- The owners stay unchanged (git diff), and the Prettier check and the five lint steps pass at HEAD; they guard the edit. -->
  </verify>
  <done>The Codex decision of ADR-0004 keeps its decision, egress approval and residual risk and cites the Setup
  paragraph of `docs/tooling.md` for the CLI setup; the update note names both changes; the review-question answers for
  both records and the writing check of the new sentences are noted, each predating no with its owning todo.</done>
</task>

<task type="auto">
  <name>Task 3: List the citations of the moved rule, close the todo with an Outcome note and run the final gates</name>
  <files>.planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md</files>
  <read_first>
    - .planning/todos/pending/2026-12-14-make-adr-0004-follow-adr-0029.md
    - .planning/todos/completed/2026-12-14-keep-only-the-skill-s-own-rules-in-writing-for-readers.md lines 52-59 (the
      form of an Outcome note)
  </read_first>
  <action>
1. Inventory, read only. Run
   `git grep -n -E 'ADR-0004|0004-gsd-configuration' -- . ':!docs/adr/0004-gsd-configuration.md' ':!docs/adr/0032-*' ':!.planning/phases' ':!.planning/quick' ':!.planning/quick-batches'`
   and read each hit in its context. Classify each as citing ADR-0004 for the moved rule (knowledge reconciliation, the
   capability or its doctor step, the routing or frequency rule, the unset learnings key, the reconciliation log) or for
   a decision that stays (configuration pin, web search, `agent_skills`, gates, runtime keys, mapper, Codex). At HEAD
   39501581 the moved-rule hits are:
   - ordinary artifacts, to be repointed to ADR-0032 by a later task: `.claude/skills/reconcile-knowledge/SKILL.md` lines
     10 and 19 (owning todo: the skill's todo), `docs/tooling.md` line 781 (owning todo: the `docs/tooling.md` todo) and
     `scripts/doctor.sh` line 514 (the comment of the `gsd-capabilities` step; no pending todo covers it, so flag it for
     the orchestrator);
   - records, whose reason citations stay and resolve through the update note: ADR-0014 line 173, the completed todo
     `.planning/todos/completed/2026-12-10-extract-the-learnings-of-phases-1-2-and-3-before-planning-ph.md` lines 13 and
     21, and the line references to ADR-0004's moved text in the pending todos of the skill (lines 20, 23, 32, 37-40),
     of `docs/tooling.md` (lines 19 and 56), of the hand-written `.claude/CLAUDE.md` (line 16) and of ADR-0014 (lines
     51-55, whose fix names ADR-0004 as the owner of the frequency rule, now the skill per planning decision Rule 2).
   Report any further hit the grep finds; `.claude/CLAUDE.md` has none at HEAD. Edit none of these files.
2. Close the todo: `git mv .planning/todos/pending/2026-12-14-make-adr-0004-follow-adr-0029.md .planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md`,
   then append a section `## Outcome` with one paragraph in the form of the read example, starting
   "2026-12-16, quick task 261216-anp:". It says, in plain sentences: the reconciliation decision moved to
   `docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md` with its options, consequences, controls, spike and
   revisit trigger, and ADR-0004 points to it; ADR-0004 keeps the whole-file pin, the change procedure and the decisions
   that each record the reason of keys of `.planning/config.json`, its one purpose, so the further split of the Codex
   reviewer and the gate commands was not needed (Rule 1); ADR-0032 states no routing rule and names the skill as its
   owner (Rule 2); the Codex decision cites `docs/tooling.md`, section Reviews, for the CLI setup (Rule 2); the SUMMARY
   lists the places that still cite ADR-0004 for the moved rule. Leave the front matter and the earlier sections as they
   are. Do not edit `.planning/STATE.md`; the orchestrator updates its todo list.
3. Check the todo with `npx --yes prettier@3.10.2 --check` (never `--write` on `.planning/`); fix a finding by hand.
4. Commit: `docs(261216-anp): close the ADR-0004 todo with its outcome`.
5. Final gates on the committed tree, as `verify-touched-modules` prescribes for `docs/adr/` changes: the full
   `mise x -- scripts/lint.sh`, `spotlessCheck`, both architecture suites and `checkAdrs` (the sibling gaps 0030 and 0031
   are the only accepted report lines). No Kotlin, Gradle or `.planning/config.json` change, so no Qodana run and no
   `checkGsdConfigPolicy`. Fix a failure at its cause in a new commit, with no suppression or relaxed check.
  </action>
  <verify>
    <automated>T=.planning/todos/completed/2026-12-14-make-adr-0004-follow-adr-0029.md; test -f "$T" && test ! -e .planning/todos/pending/2026-12-14-make-adr-0004-follow-adr-0029.md && grep -q '^## Outcome$' "$T" && grep -q '261216-anp' "$T" && grep -q 'docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md' "$T" && grep -q '^## Full-read audit findings' "$T" && npx --yes prettier@3.10.2 --check "$T" docs/adr/0004-gsd-configuration.md docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md && git diff --quiet 39501581 -- docs/tooling.md .claude/skills/reconcile-knowledge .claude/CLAUDE.md scripts/doctor.sh docs/adr/0014-claude-code-skills-and-mcp-servers.md && D=$(git diff --name-only 39501581..HEAD -- docs .claude scripts governance build-logic backend tooling .github) && test -z "$(printf '%s\n' "$D" | grep -v -x -E '^$|docs/adr/0004-gsd-configuration\.md|docs/adr/0032-knowledge-reconciliation-before-a-phase-ships\.md')" && S=$(git status --porcelain) && test -z "$S" && { rm -f build/reports/governance/adrs.txt; mise x -- ./gradlew checkAdrs --console=plain >/dev/null 2>&1; true; } && test -f build/reports/governance/adrs.txt && ! grep -v -x -E 'docs/adr: ADR-003[01] is missing; numbering runs from 0001 without gaps' build/reports/governance/adrs.txt | grep -q . && mise x -- scripts/lint.sh && mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <!-- the todo in completed/ with an Outcome naming the item and ADR-0032: [HEAD=absent EXPECT==present @39501581] -->
    <!-- the todo in pending/: [HEAD=present EXPECT==absent @39501581] -->
    <!-- the audit findings section of the todo: [HEAD=present EXPECT==present @39501581 GUARD MUTATION: rewriting the earlier sections turns the gate red] -->
    <!-- files outside the three of this plan in docs/.claude/scripts/governance/build/code paths: [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: an edit to docs/tooling.md, the reconcile-knowledge skill or scripts/doctor.sh turns the gate red] -->
    <!-- checkAdrs report lines other than the sibling gaps 0030/0031: [HEAD=0 EXPECT==0 @39501581 GUARD MUTATION: a front-matter key outside the template, a title number other than 0032 or a missing required section in ADR-0032 turns the gate red] -->
    <!-- The full lint, spotlessCheck and both architecture suites pass at HEAD; they guard the edit. -->
  </verify>
  <done>The todo is closed in `completed/` with an Outcome note that answers its findings; the citation inventory is
  recorded for the SUMMARY with the owning todo of each ordinary artifact; the forbidden files are unchanged; the full
  lint, spotlessCheck, both architecture suites and the sibling-tolerant `checkAdrs` gate pass on the committed
  tree.</done>
</task>

</tasks>

<source_audit>
| Source item (batch item text and todo) | Plan coverage |
|---|---|
| Read the todo in full | Task 1 read_first and context |
| Move the knowledge-reconciliation decision into `docs/adr/0032-<slug>.md`, no other number | Task 1, step 1 (number 0032, slug fixed) |
| Follow `docs/templates/adr.md`, stated once in its current form | Task 1, step 1 (template sections, moved text word for word, current values) |
| ADR-0004 keeps the `.planning/config.json` policy and cites the new ADR | Task 1, step 2 (removals, update note with the link) |
| Todo Rule 1: the reconciliation decision is a second purpose | Task 1 (moved); planning decision Rule 1 for the other decisions, stated in the Outcome note |
| Todo Rule 2: the routing rule copied in ADR-0004, the skill and `docs/tooling.md` | Task 1 (ADR-0032 names the skill as owner, routing sentences not moved); the skill and `docs/tooling.md` copies listed for their todos |
| Todo Solution: the summary of the skill steps shrinks to the reasons | Task 1, steps 1e (pointer sentence, start-point sentence dropped) |
| Todo Rule 2: the Codex section restates the setup rules of `docs/tooling.md` | Task 2, step 2 |
| Check the other decisions of ADR-0004 at full depth | Task 1 read_first (whole file) and Task 2, step 3 (question 1 for ADR-0004) |
| Do not edit `docs/tooling.md`, the skill or `.claude/CLAUDE.md`; list every place that cites ADR-0004 for the moved rule | Task 3, step 1 and its `git diff --quiet` gate |
| Apply the review question of ADR-0029 | Task 2, step 3 |
| Close the todo with an Outcome note | Task 3, steps 2-4 |
| Each item edits only its own ADR, its new ADR and its own todo | `files_modified`, `files_deleted` and the Task 3 path gate |
| No Prettier `--write` on `.planning/` or `.claude/`; `mise x -- scripts/lint.sh` passes | Tasks 1-3 (check only on `.planning/`), Task 3 final gates |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| decision records to later agents and contributors | Planners, executors and contributors act on ADR-0004 and ADR-0032; a lost or altered sentence changes how the ship step and the GSD configuration are handled |
| todo closure to later planning | A closed todo leaves the pending list; a finding it does not answer disappears from planning |
| repository text to the public | Both ADRs become public when the branch merges |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261216-anp-01 | Tampering | the moved decision | medium | mitigate | Moved text stays word for word; Task 1 gates check a phrase from every moved part in ADR-0032 and the absence of each moved part from ADR-0004; the decision count and option 33 guard what stays; the SUMMARY maps each moved part to its new place |
| T-261216-anp-02 | Repudiation | the closed todo | medium | mitigate | The Outcome note answers each finding (Rule 1, both Rule 2 items) and the SUMMARY lists every remaining ADR-0004 citation of the moved rule with its owning todo, flagging `scripts/doctor.sh`, which has none |
| T-261216-anp-03 | Tampering | files owned by sibling items and later todos | medium | mitigate | `git diff --quiet` on `docs/tooling.md`, the skill, `.claude/CLAUDE.md`, `scripts/doctor.sh` and ADR-0014, and a path gate over the code and docs trees (Tasks 2 and 3) |
| T-261216-anp-04 | Tampering | ADR numbering | low | mitigate | The `checkAdrs` gate accepts only the gap lines of ADR-0030 and ADR-0031, which item 261216-ano creates; the orchestrator runs `checkAdrs` on the merged batch |
| T-261216-anp-05 | Information disclosure | added text | low | mitigate | ASCII prose with no local paths, names or e-mail addresses; `typos`, `vale` and `latin-script` run in every task |
| T-261216-anp-SC | Tampering | npm package fetched by `npx` | low | accept | `prettier@3.10.2` is the exact version pinned in `gradle/libs.versions.toml` and already run by Spotless; no new package is installed |
</threat_model>

<verification>
- Every automated gate of Tasks 1-3 passes on the committed tree.
- `mise x -- scripts/lint.sh`, `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest
  :code-rules:architectureTest --console=plain` exit 0, and `checkAdrs` reports nothing but the sibling gaps 0030 and
  0031.
- `git diff --name-status 39501581..HEAD` in the executor's worktree shows, outside the batch's planning files, only the
  two ADRs and the rename of the todo.
</verification>

<success_criteria>
The knowledge-reconciliation decision lives once, in ADR-0032, without copies of what the skill or `docs/tooling.md`
own; ADR-0004 has one purpose, the pinned GSD configuration and the reasons of its keys, and points to ADR-0032; the
todo is closed with an Outcome note; every place that still cites ADR-0004 for the moved rule is listed with the todo
that will repoint it; all gates pass.
</success_criteria>

<output>
Create `.planning/quick/261216-anp-make-adr-0004-follow-adr-0029-todo-planning-todos-pending-20/261216-anp-SUMMARY.md`
when done. Besides the usual sections it holds:

- a table with one row per moved part of ADR-0004 (options 34-39, What, Why, Install model, Spike, Controls, Record, the
  three consequences, the revisit bullet): its new place in ADR-0032, and whether it moved word for word, was replaced
  (with the replacement) or was dropped (with the owner that states it, file and line);
- the Codex change of Task 2 with the owner evidence of `docs/tooling.md` (file and line);
- the citation inventory of Task 3, step 1, in its two groups, with the owning todo of each ordinary artifact and the
  flag that no todo covers `scripts/doctor.sh`;
- the ADR-0029 answers for both records, each predating no with the todo that owns it, and the result of the writing
  check of the new sentences;
- the `checkAdrs` report lines seen in the worktree and the note that the merged batch needs ADR-0030 and ADR-0031;
- a Verification list as `verify-touched-modules` prescribes.
</output>
