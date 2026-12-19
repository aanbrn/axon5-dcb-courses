---
phase: quick-261219-gtm
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0004-gsd-configuration.md
  - .claude/skills/orchestrate-gsd/SKILL.md
  - .claude/CLAUDE.md
  - .planning/quick/261219-gtm-move-the-step-by-step-procedures-out-of-docs-adr-0004-gsd-co/261219-gtm-SUMMARY.md
autonomous: true

must_haves:
  truths:
    - "ADR-0004 holds no step-by-step procedure of a configuration change: the sections on changing the configuration deliberately and on recording later keys are gone, and the codebase mapper decision no longer prescribes the sync command of the agent files; every decision those texts held stands in the policy decision (the reason for every non-obvious key is recorded in ADR-0004, a key that GSD writes at runtime is never committed or copied into the policy with `workflow._auto_chain_active` at `false` as the one exception, both files are governed paths that the author confirms and labels) (D-01, D-02)"
    - "The orchestrate-gsd skill has one section `## Changing the GSD configuration` with five steps (change both files, record the decision of a non-obvious key in ADR-0004, reset runtime keys before each commit, ship with the author's label, sync the agent files after an `effort` change), each citing its owner and restating no rule of ADR-0004, ADR-0015, ADR-0001 or ADR-0003 (D-02)"
    - "The skill's description names a change of the GSD configuration as a trigger, and the Project Skills table of `.claude/CLAUDE.md` equals a fresh run of the pinned generate-claude-md (D-03)"
    - "Where the procedure left, ADR-0004 keeps one line for people on how to start a change and what to expect, naming the skill in plain words and in none of the link forms of ADR-0029 (D-04)"
    - "ADR-0004 carries one new dated update note under More Information, recorded by quick task 261219-gtm, that says no decision changed, and its front matter `date` is that note's day"
    - "No tracked artifact outside the records refers to the removed sections; `checkAdrs`, `spotlessCheck`, both architecture suites and the full `scripts/lint.sh` pass on the final commit, and only the files of `files_modified` change"
    - "The SUMMARY answers the three review questions of ADR-0029 for ADR-0004, the skill and the regenerated table row, as findings only"
  artifacts:
    - path: ".claude/skills/orchestrate-gsd/SKILL.md"
      provides: "The procedure of every change of `.planning/config.json`, loaded by its description"
      contains: "## Changing the GSD configuration"
    - path: "docs/adr/0004-gsd-configuration.md"
      provides: "The GSD configuration decisions and their reasons, without the steps that carry them out"
      contains: "orchestrate GSD skill"
    - path: ".claude/CLAUDE.md"
      provides: "The regenerated Project Skills row of orchestrate-gsd"
      contains: "GSD configuration"
    - path: ".planning/quick/261219-gtm-move-the-step-by-step-procedures-out-of-docs-adr-0004-gsd-co/261219-gtm-SUMMARY.md"
      provides: "The sorting by kind of text, the ADR-0029 review, the notes for the orchestrator and the Verification list"
      contains: "## ADR-0029 review"
  key_links:
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: "docs/adr/0004-gsd-configuration.md"
      via: "plain-text citations of ADR-0004 (decision D-14, the policy decision, the codebase mapper decision); a use of the owner"
    - from: "docs/adr/0004-gsd-configuration.md"
      to: ".claude/skills/orchestrate-gsd/SKILL.md"
      via: "the line for people names the orchestrate GSD skill in plain words only, so no link closes a cycle (ADR-0048, order of the moves)"
    - from: ".claude/CLAUDE.md"
      to: ".claude/skills/orchestrate-gsd/SKILL.md"
      via: "generate-claude-md copies the skill description into the Project Skills table (ADR-0028)"
---

<objective>
Move the step-by-step procedure of a GSD configuration change out of ADR-0004 into the orchestrate-gsd skill, as
ADR-0048 decides: an ADR holds the decision, a skill holds the procedure that carries it out.

Today an agent that changes `.planning/config.json` meets the steps only if it knows to open ADR-0004: the numbered
steps of "Changing the configuration deliberately", the rule of "Recording later keys" under More Information, and the
sync command buried in the codebase mapper decision. This plan:

1. sorts every section of ADR-0004 by kind of text (D-01), moves the three procedure pieces into one new section of the
   orchestrate-gsd skill whose description now names the trigger, keeps every decision and reason in the ADR's policy
   decision with one line for people on how to start a change, adds a dated update note and regenerates the Project
   Skills row of `.claude/CLAUDE.md` (D-02, D-03, D-04);
2. sweeps the repository for references to the moved text, applies the ADR-0029 review to every touched artifact and
   runs every gate.

Purpose: the procedure reaches the agent through the skill's description when its task changes the configuration, and
ADR-0004 keeps one reason to change, the decisions. Output: the edited ADR-0004, the new skill section and description,
the regenerated `.claude/CLAUDE.md` and the SUMMARY.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0048-documentation-for-people-and-skills-for-agents.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0004-gsd-configuration.md
@.claude/skills/orchestrate-gsd/SKILL.md
@docs/templates/adr.md

## Owners of the rules this plan touches (ADR-0029 applied to the plan)

| Rule or fact | Owner | What this plan does there |
|---|---|---|
| Where a procedure, a decision and a line for people live; the order of the moves | ADR-0048 | Followed, unchanged |
| The policy pins the whole file (D-14); where the reason for a key is recorded; runtime keys | ADR-0004, policy decision | Receives the decision sentences of the removed sections (Task 1) |
| The steps of a configuration change | orchestrate-gsd skill, new section (moved from ADR-0004) | Created (Task 1) |
| The ask rules for edits of the file and for `config-set` calls | AIDEV-08 (`.claude/settings.json`) | Cited, unchanged |
| Edit and merge hooks in agent worktrees | ADR-0015 | Cited, unchanged |
| Governed paths need the `governance-approved` label | ADR-0001, with the point of ADR-0003 | Cited, unchanged |
| How an ADR update is noted and dated | `docs/templates/adr.md` | Followed and cited by the skill |
| Why a change of `effort` needs a sync of the agent files | ADR-0004, codebase mapper decision | Explanation kept, command moved |
| The generated sections of `.claude/CLAUDE.md` | ADR-0028, sources: skill descriptions | Regenerated, never edited by hand |
| Link forms, records and cycles; the review questions | ADR-0029 | Followed; answered in the SUMMARY |
| The GSD update review and the Reviews setup in `docs/tooling.md` | That page now; sibling items 261219-gtl and 261219-gtk move them | The pointers to them in ADR-0004 stay as they stand (D-01) |
| What `checkGsdConfigPolicy` prints on failure | `ConfigPolicyCheck` in build-logic (governed) | Unchanged (D-05) |

No file of `files_modified` is a governed path (`governance/governed-paths.txt` lists `.planning/config.json`,
`.claude/settings.json`, `governance/**` and `.github/**`, and names `docs/adr/**` as ungoverned). Edit every file with
the file tools anyway. This plan changes neither `.planning/config.json` nor `governance/gsd-config-policy.json`.

## Decisions (made by the planner; the author approves them at the end)

- D-01: The sorting of ADR-0004 by kind of text. Three pieces are agent procedure: the four numbered steps of the section
  on changing the configuration deliberately, the body of the section on recording later keys, and the clause of the
  codebase mapper decision that names the command which rewrites the agent files after a change of `effort`. Everything
  else stays:

  | Section | Kind | Outcome |
  |---|---|---|
  | Context and Problem Statement | explanation | stays |
  | Considered Options (1 to 36) | decision (rejected options with reasons) | stays |
  | Decision: the policy pins the whole file | decision, reference to the check | stays, gains the decisions below |
  | Changing the configuration deliberately, steps 1 to 4 | agent procedure | moves to the skill |
  | the same section, paragraph after the steps (runtime keys, `workflow._auto_chain_active` at `false`, failure message) | decision | folds into the policy decision |
  | the same section, step 1's ask rules and step 3's label and ADR-0003 point | explanation of the controls, citing owners | folds into the policy decision as one reason bullet |
  | Decision: the planner may search the web | decision, reasons, risks, mitigations | stays |
  | Decision: GSD agents load skills through `agent_skills` | decision, table, reasons, caveats; the entry syntax is reference for the decision's own entries | stays |
  | Decision: the execute-phase gates run the Gradle build | decision, reasons, measurements, timeouts | stays |
  | Decision: the runtime and the model-ID mode are explicit | decision, reasons, measurement | stays |
  | Decision: the codebase mapper runs on opus at high effort | decision, reasons, cost; "How it reaches the agent" is explanation plus one procedure clause | the procedure clause moves, the explanation stays |
  | Decision: Codex is the default cross-AI reviewer | decision, reasons, accepted residual risk | stays |
  | Consequences | decision | stays |
  | More Information, update notes | record | stays, gains one note |
  | Recording later keys | agent procedure around one decision | the decision (reasons recorded here) and the status of the example keys fold into the policy decision, the steps move to the skill |
  | When to revisit | decision (revisit triggers) | stays |

  The parenthetical pointers of ADR-0004 to `docs/tooling.md`, sections "GSD updates" and "Reviews" (in the mapper and
  Codex decisions and in When to revisit), point to procedures that sibling items 261219-gtl and 261219-gtk move. Those
  items own their pointers, so this plan leaves them exactly as they stand in the base the executor starts from. The
  glued paragraph on the regression gate inside the Timeouts list of the gates decision is a formatting defect outside
  this item; report it, do not fix it.
- D-02: The decisions go to the policy decision of ADR-0004 as three bullets: the reason for every non-obvious key is
  recorded in this ADR, with the three example keys that have none yet; the runtime-key rule with its one exception;
  the governed-path controls with their owners. The procedure goes to one new section of the orchestrate-gsd skill
  (fixed by the item description), placed after the section on changes to GitHub or a third-party service, because both
  are changes that wait for the author's approval. Each step uses an owner and restates none of its rules.
- D-03: The skill's description gains the trigger "when the GSD configuration in .planning/config.json changes". A
  section that no description names is a page the agent never opens, the failure ADR-0048 starts from. The description
  feeds the generated Project Skills table, so `.claude/CLAUDE.md` is regenerated with the pinned generator (ADR-0028).
- D-04: The line for people stays at the end of the policy decision, as ADR-0048 asks where a procedure leaves: how a
  person starts a change and what to expect. It names the skill as "the orchestrate GSD skill", in plain words, never as
  a code span of the skill name and never with the skill's path, because those are link forms of ADR-0029. No page of
  `docs/` gets a new line: the procedure left ADR-0004 only.
- D-05: The failure message of `checkGsdConfigPolicy` stays as it is. It names the next action at the point of failure,
  cites D-14 and names no section that moved; changing it would touch a governed Kotlin file and its functional test for
  no failure a user meets.
- D-06: `depends_on` is empty. ADR-0004, the skill and `.claude/CLAUDE.md` are shared with siblings of the batch
  (261219-gtk, 261219-gtl and 261219-gto may edit them), and the batch's file-overlap partition orders those items into
  separate waves. The executor works from its current base and keeps every change a sibling made there.
- D-07: The executor commits Task 1 and any fix that Task 2 makes, but not the SUMMARY: in a quick batch the
  orchestrator commits the PLAN and the SUMMARY after the merge, as in quick tasks 261216-k8y and 261217-kf6.

## Facts measured at planning time (HEAD c89330e9, 2026-12-19)

- ADR-0004 has 569 lines and front matter `date: "2026-12-19"`. The procedure sections are at lines 118 to 136 and 530 to
  534; the mapper clause is at lines 413 to 416; the last update note, of quick task 261219-bp9, ends at line 528.
- No tracked artifact outside the records and ADR-0004 itself mentions either section, the anchor of either heading or
  the sync command: the sweep of Task 2 found only ADR-0004's lines 118, 415 and 530. ADR-0048 mentions ADR-0004 in its Context and in an interim
  consequence ("until the moves land"); both stay true as written, and ADR-0048 is not edited.
- The orchestrate-gsd description is one plain YAML line (line 3, 591 characters) and does not mention the
  configuration. The skill cites ADRs in plain text, and every section ends with a `Reason:` line or bullet.
- `node .claude/gsd-core/bin/gsd-tools.cjs effort` lists `sync` as its subcommand (GSD 1.24.0, `governance/gsd-version`);
  `effort sync --apply` rewrites the installed agent files and records their hashes in the install manifest, so the
  doctor `gsd` step stays green. `.claude/agents/gsd-codebase-mapper.md` carries `effort: high`.
- `docs/adr/**` and `.claude/skills/**` are not governed paths; ADR-0004 is a record, so the link-cycles step reads no
  link out of it.

## Constraints for the executor

- Invoke the `writing-for-readers` skill before writing the ADR sentences and the line for people. Wrap Markdown by
  hand at 120 columns (Prettier keeps prose as written). Plain present tense, no first person, British spelling, "for
  example" instead of the Latin abbreviation.
- Repository texts cite ADR numbers, requirement IDs, decision D-14 and quick task 261219-gtm, never the D-numbers of
  this plan.
- Before each edit, read the current file: a sibling of the batch may have changed ADR-0004, the skill (its description
  included) or `.claude/CLAUDE.md` in an earlier wave. Keep every such change, and add to the description rather than
  replace it.
- No suppression, exclusion, baseline, Vale or typos rule change; fix every finding in the text.
- The executor runs in an agent worktree: run each git command on its own, never `git stash`, and reach the GSD
  installation of the main checkout by its absolute path where a step needs it.
</context>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API Coverage Decision Checkpoint (`workflow.api_coverage_gate: true`): `api-coverage.cjs --json` over this plan body
  and the item description returned `detected: false` with no signal (exit 1, a real negative, not `skipped`). The item
  moves documentation between repository files and integrates no external API, so no `COVERAGE.md` is written.
- Assumption-Delta Architecture Checkpoint (`workflow.assumption_delta` unset, so inactive): the scan
  `gsd-tools.cjs query assumption-delta scan 261219-gtm --json` returned `{"skipped": true, "reason": "phase_unresolved"}`,
  because a quick item has no ROADMAP phase section. Read by hand, no identity model, key or abstraction gains a second
  case: one procedure changes its home. Decision recorded below.
- Schema Push Detection Gate (`workflow.schema_push_detection` unset): no file of any ORM schema pattern is in scope
  (one ADR, one skill, the generated instruction file and a SUMMARY), so no push task.
- Security (`workflow.security_enforcement: true`, ASVS level 1, block on high): the `<threat_model>` block below; no
  threat is rated high.
</checkpoint_detectors>

<assumption_delta_decision>
- Primary noun: the procedure of a GSD configuration change, whose home becomes the orchestrate-gsd skill.
- Decision: promote. The skill becomes the one home of the steps and ADR-0004 keeps only the decision and a line for
  people, so no second copy of the steps remains alongside (ADR-0048, ADR-0029 rule 2).
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: Move the configuration-change procedure from ADR-0004 into the orchestrate-gsd skill, end to end</name>
  <files>docs/adr/0004-gsd-configuration.md, .claude/skills/orchestrate-gsd/SKILL.md, .claude/CLAUDE.md</files>
  <read_first>docs/adr/0004-gsd-configuration.md (whole, as it stands in the base), .claude/skills/orchestrate-gsd/SKILL.md (whole), docs/adr/0048-documentation-for-people-and-skills-for-agents.md (Where agent instructions live, The order of the moves), docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (What the link check reads, Confirmation), docs/templates/adr.md (the comment: date and update note), docs/adr/0015-governance-hooks-for-worktrees-and-merges.md (Decision Outcome and its amendment only), .claude/CLAUDE.md (the rule on generated sections, outside the GSD markers), the header of scripts/lint.sh (the claude-md step and how it finds the GSD installation from a linked worktree), the writing-for-readers skill, and the Decisions and Facts of this plan's context</read_first>
  <action>
Prove the whole move on one path: the steps live in the skill, the skill is found by its description, the decisions
stay in the ADR, and every gate these three files face passes (D-01, D-02, D-03, D-04).

1. Invoke the `writing-for-readers` skill. The reader of ADR-0004 is a contributor or the maintainer who asks what the
   GSD configuration decides and why; the reader of the skill section is the session that is about to change the file.
2. Skill section (D-02). In `.claude/skills/orchestrate-gsd/SKILL.md`, after the section on changes to GitHub or a
   third-party service, add the level-2 section `## Changing the GSD configuration`. One opening sentence: these steps
   carry out the policy decision of ADR-0004 for every change of `.planning/config.json`, whether `/gsd-settings`,
   `/gsd-config`, a `config-set` call or the Edit tool makes it. Then five numbered steps:
   a. Change `.planning/config.json` and make the same change to `governance/gsd-config-policy.json`;
      `checkGsdConfigPolicy` passes only when the two agree. The author confirms the change when the ask rules of
      AIDEV-08 or the hooks of ADR-0015 ask: at the edit, at the `config-set` call, or at the merge out of an agent
      worktree.
   b. For a key whose reason is not obvious, record the decision in ADR-0004 in the same pull request: a
      `### Decision:` section under Decision Outcome with the decision and its reason, a revisit trigger under When to
      revisit, and the update note and date that `docs/templates/adr.md` asks for.
   c. Before each commit, read `git diff -- .planning/config.json` and reset to its committed value every key that a GSD
      run wrote at runtime, for example `workflow._auto_chain_active` set to `true` by a run with `--auto`, as ADR-0004
      decides for such keys.
   d. Ship the change in the pull request of its phase or quick task. Both files are governed paths, so that pull
      request needs the author's `governance-approved` label (ADR-0001).
   e. When the change touches `effort`, run `node .claude/gsd-core/bin/gsd-tools.cjs effort sync --apply` in the main
      checkout once the change is there, and check the `effort:` line of the changed agent's file under
      `.claude/agents/`; the codebase mapper decision of ADR-0004 says why.
   End with the bullet `Reason:` decision D-14 and ADR-0004; the steps moved here from ADR-0004 on the execution day
   (quick task 261219-gtm), because an ADR holds the decision and a skill the procedure (ADR-0048). Cite ADRs in plain
   text, as the rest of the skill does.
3. Skill description (D-03). In the one-line `description` of the front matter, insert "when the GSD configuration in
   .planning/config.json changes," directly after "when a change to GitHub or a third-party service needs the author's
   approval,". Keep the line a plain YAML scalar and keep any trigger a sibling added.
4. ADR-0004, policy decision (D-02, D-04). Under `### Decision: the policy pins the whole file`, keep its sentence on
   D-14 and its three bullets, then add three bullets:
   a. The reason for every non-obvious key is recorded in this ADR. `model_profile`, `git.branching_strategy` and
      `workflow.security_enforcement` are examples of keys that may need one; none has a recorded reason now.
   b. A key that GSD writes at runtime is reset before committing and is never copied into the policy to make the check
      pass, and the failure message of the check names the offending key path. `workflow._auto_chain_active` is the one
      exception: it is committed at `false` for the reason given in the execute-phase gates decision (keep the existing
      in-page anchor link `#decision-the-execute-phase-gates-run-the-gradle-build`), and a `true` value is never
      committed.
   c. Both files are governed paths. The author confirms a change of either through the ask rules of AIDEV-08 in
      `.claude/settings.json` and the hooks of ADR-0015, and the pull request needs the `governance-approved` label for
      `governance-success` to pass (ADR-0001). The gate runs from the pull request's own tree, so the label guards against
      accidental change and the maintainer's reading of the diff remains the control (ADR-0003). Keep the existing
      relative Markdown links to ADR-0015, ADR-0001 and ADR-0003.
   Then one paragraph, the line for people: to change the configuration, ask Claude Code for the change; the session
   follows the steps in the orchestrate GSD skill, asks the author to confirm the change and ships it in a pull request
   that waits for the author's `governance-approved` label. Name the skill only in these plain words.
5. ADR-0004, removals (D-01). Delete the whole level-3 section that follows the policy decision and holds the four
   numbered steps of a deliberate change (its heading, the steps and the paragraph after them, whose content step 4
   placed), and the whole level-3 section under More Information on keys recorded later (heading and body, whose
   decision step 4a placed), so that `### When to revisit` follows the update notes directly. In the codebase mapper decision, rewrite "How it reaches the agent" so that after "at install time"
   it says that a change of `effort` reaches the agent only when the agent files are synced again, drops the clause that
   names the command, and keeps the sentence that a GSD update or reinstall must keep the override with its
   parenthetical pointer exactly as it stands. Change nothing else in the ADR (D-01).
6. ADR-0004, note and date. Add the last update note under More Information: "Updated on <execution day> (recorded by
   quick task 261219-gtm): the steps of a configuration change moved to the orchestrate GSD skill, because an ADR holds
   the decision and a skill the procedure that carries it out (ADR-0048). They were the numbered steps of a deliberate
   change, the rule for keys recorded later and the sync step of the agent files in the codebase mapper decision. The
   decisions those texts held now stand in the policy decision: the reason for every non-obvious key is recorded here, a
   key that GSD writes at runtime is never committed or copied into the policy, and both files are governed paths. No
   decision changed." Keep that wording free of the two removed headings, because the sweep of Task 2 reads ADR-0004
   too. Set the front matter `date` to the same execution day.
7. Regenerate `.claude/CLAUDE.md` from the worktree root with a plain run of the pinned generator, never by hand and never
   with `--auto` (ADR-0028): use `.claude/gsd-core/bin/gsd-tools.cjs` when it exists in the worktree, otherwise the same
   path under the main checkout root from `git rev-parse --path-format=absolute --git-common-dir`; run node under
   `env -i` with only `PATH`, `HOME` and `GSD_HOME` set to a fresh empty directory from `mktemp -d`, with the argument
   `generate-claude-md`. Read the diff: only the orchestrate-gsd row of the Project Skills table may change. Revert and
   report anything else the generator wrote.
8. Run the gates of the verify block on the working tree, fix any finding in the text, then commit the three files with
   plain git as `docs(261219-gtm): move the GSD configuration-change steps from ADR-0004 into orchestrate-gsd`, with
   the trailer exactly `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # BUILD SUCCESSFUL</automated>
    <automated>mise x -- scripts/lint.sh claude-md link-cycles typos vale latin-script editorconfig reuse # exit 0</automated>
    <automated>test "$(grep -c -E '^### (Changing the configuration|Recording later)' docs/adr/0004-gsd-configuration.md)" -eq 0 # [HEAD=2 EXPECT==0]</automated>
    <automated>test "$(tr '\n' ' ' < docs/adr/0004-gsd-configuration.md | tr -s ' ' | grep -c 'gsd-tools effort')" -eq 0 # [HEAD=1 EXPECT==0]</automated>
    <automated>test "$(awk '/^### Decision: the policy pins the whole file/{f=1;next} /^### /{f=0} f' docs/adr/0004-gsd-configuration.md | tr '\n' ' ' | tr -s ' ' | grep -o -E 'never copied into the policy|non-obvious key' | sort -u | wc -l)" -eq 2 # [HEAD=0 EXPECT==2]</automated>
    <automated>test "$(tr '\n' ' ' < docs/adr/0004-gsd-configuration.md | tr -s ' ' | grep -o 'orchestrate GSD skill' | wc -l)" -ge 2 # [HEAD=0 EXPECT>=2]: the line for people and the update note</automated>
    <automated>test "$(grep -c '^## Changing the GSD configuration$' .claude/skills/orchestrate-gsd/SKILL.md)" -eq 1 # [HEAD=0 EXPECT==1]</automated>
    <automated>test "$(tr '\n' ' ' < .claude/skills/orchestrate-gsd/SKILL.md | tr -s ' ' | grep -c 'effort sync --apply')" -eq 1 # [HEAD=0 EXPECT==1]</automated>
    <automated>test "$(awk 'NR>1 && /^---$/{exit} NR>1' .claude/skills/orchestrate-gsd/SKILL.md | tr '\n' ' ' | grep -c 'GSD configuration')" -eq 1 # [HEAD=0 EXPECT==1]: the trigger is in the description</automated>
  </verify>
  <done>The skill holds the five steps in one section and its description names the trigger; ADR-0004 holds the
  decisions those steps carry out, the line for people, a dated update note and the matching date, and no procedure;
  `.claude/CLAUDE.md` differs from the base only in the orchestrate-gsd row; every gate of the verify block passes on the
  committed tree.</done>
</task>

<task type="auto">
  <name>Task 2: Sweep the repository for the moved text, review every touched artifact with ADR-0029 and run every gate</name>
  <files>.planning/quick/261219-gtm-move-the-step-by-step-procedures-out-of-docs-adr-0004-gsd-co/261219-gtm-SUMMARY.md</files>
  <read_first>The diff of Task 1's commit, docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (Confirmation: the three review questions), docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md (Confirmation), the verify-touched-modules skill, .claude/gsd-core/templates/summary.md</read_first>
  <action>
Expand from the proven move to the whole repository and close the item (D-01, D-05, D-06).

1. Sweep. Run the sweep command of the verify block. It lists tracked files outside the records (the record class of
   ADR-0029 plus `.planning/quick-batches/`, which holds the batch's own item texts), ADR-0004 included, that still name
   either removed section or the old form of the sync command. At planning time it found only ADR-0004's own lines,
   which Task 1 removed; a sibling of an earlier wave may have added another reference. Fix a hit in a file of this
   plan's `files_modified` to cite the skill or the policy decision instead. For a hit in any other file, edit nothing
   and name it under "Notes for the orchestrator" as an open item that blocks shipping.
2. ADR-0029 review, as findings only (never a verdict on clarity, which the author alone gives). Answer the three
   questions of its Confirmation for ADR-0004 (one purpose: the GSD configuration decisions; every rule written once,
   the governed-path controls cited to their owners; links only to owners, and the skill named in plain words), for the
   orchestrate-gsd skill (the new section fits its purpose of refining GSD workflows; it restates no rule of ADR-0004,
   ADR-0015, ADR-0001, ADR-0003 or the ADR template; it cites them in plain text), and for the regenerated row of
   `.claude/CLAUDE.md` (owned by the skill description, ADR-0028). Record the outcome of D-05 for the
   `checkGsdConfigPolicy` failure message. A "no" is a finding to fix in Task 1's files and commit before the SUMMARY.
3. Gates on the final committed tree: the Gradle line and the full `mise x -- scripts/lint.sh` of the verify block, and
   the scope check against the base SHA of the worktree branch check. No Kotlin or Gradle file changes, so Qodana does
   not run (verify-touched-modules, section 3).
4. Write the SUMMARY with the sections `## Sorting of ADR-0004` (the table of D-01 as applied, with the line ranges that
   moved), `## Decisions for the author` (D-01 to D-07 with their outcome), `## ADR-0029 review`, `## Notes for the
   orchestrator` and `## Verification` (each command, its result and the commit it ran on). The notes name: the pointers
   of ADR-0004 to the "GSD updates" and "Reviews" sections of `docs/tooling.md`, left for 261219-gtl and 261219-gtk; the
   interim consequence of ADR-0048 that still lists ADR-0004 (a record, unchanged); the formatting defect of the
   regression-gate paragraph inside the Timeouts list of the gates decision, for a todo; the pending todo "Move agent
   procedures from the docs into skills", which this item does not close; and that the author reviews the changed skill
   with the review question of ADR-0029 before the merge (ADR-0043). Give the SUMMARY `status: complete` in its front
   matter and do not commit it (D-07).
  </action>
  <verify>
    <automated>git grep -n -i -e 'changing the configuration deliberately' -e 'recording later keys' -e 'gsd-tools effort' -- . ':!docs/upstream' ':!.planning/phases' ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/todos' ':!.planning/debug' ':!.planning/spikes' ':!.planning/seeds' ':!.planning/research' ':!.planning/notes' ':!.planning/RETROSPECTIVE.md' ':!.planning/knowledge-reconciliation.md' ':!.planning/*-MILESTONE-AUDIT.md'; test $? -eq 1 # git grep exits 1 when nothing matches [HEAD=3 matches, all in ADR-0004 EXPECT==0 matches]</automated>
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # BUILD SUCCESSFUL on the final commit</automated>
    <automated>mise x -- scripts/lint.sh # exit 0 on the final commit</automated>
    <automated>git diff --exit-code --name-only BASE_SHA HEAD -- . ':!docs/adr/0004-gsd-configuration.md' ':!.claude/skills/orchestrate-gsd/SKILL.md' ':!.claude/CLAUDE.md' ':!.planning/quick/261219-gtm-move-the-step-by-step-procedures-out-of-docs-adr-0004-gsd-co/261219-gtm-SUMMARY.md' # BASE_SHA is the base of the worktree branch check; exit 0 when no path outside files_modified changed, and the output names any that did</automated>
    <human-check>The author reads the new section and description of the orchestrate-gsd skill and the changed policy decision of ADR-0004 with the review question of ADR-0029 before the merge (ADR-0043, Confirmation); a model's answers are findings only (ADR-0044).</human-check>
  </verify>
  <done>No tracked artifact outside the records refers to the removed sections or the old command form, or the SUMMARY
  names each such reference as a blocking open item; the SUMMARY holds the sorting, the decisions, the ADR-0029 findings,
  the notes for the orchestrator and the verification list; every gate passes on the final commit and only the files of
  `files_modified` changed.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| project skill to every orchestrating session | A skill enters the context of each session whose task fits its description, so the new section steers every future change of the GSD configuration |
| skill description to the generated instruction file | `generate-claude-md` copies the description into `.claude/CLAUDE.md`, which every Claude session reads |
| documentation to the governed configuration | The procedure describes changes of `.planning/config.json` and `governance/gsd-config-policy.json`, both governed; this plan changes neither |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261219-gtm-01 | Elevation of privilege | the new skill section | medium | mitigate | Step a keeps the author's confirmation through the ask rules of AIDEV-08 and the hooks of ADR-0015, step d keeps the author's `governance-approved` label, and no step tells the agent to add the label or to skip a prompt; the author reviews the section before the merge (ADR-0043) |
| T-261219-gtm-02 | Tampering | the decisions of ADR-0004 | medium | mitigate | Task 1's region gate requires the non-obvious-key and runtime-key decisions inside the policy decision, the update note says no decision changed, and the SUMMARY maps every removed line range to its new home |
| T-261219-gtm-03 | Tampering | generated sections of `.claude/CLAUDE.md` | medium | mitigate | Regenerated only by the pinned generator under `env -i` with an empty `GSD_HOME`, never edited by hand; the claude-md lint step compares the sections with a fresh run |
| T-261219-gtm-04 | Repudiation | the history of the procedure | low | mitigate | The update note of ADR-0004 and the `Reason:` bullet of the skill name quick task 261219-gtm, ADR-0048 and the day of the move |
| T-261219-gtm-05 | Information disclosure | ADR-0004, skill, SUMMARY | low | accept | The texts hold key names, paths, commands and IDs only, never configuration values; gitleaks runs in the pre-commit hook and in `scripts/lint.sh` |
| T-261219-gtm-SC | Tampering | package installs | low | accept | The plan installs no npm, pip or cargo package; Prettier runs through Spotless at the catalog version the build already uses |
</threat_model>

<verification>
- Task gates: Task 1's automated verify passes on its commit, Task 2's on the final commit.
- Content: ADR-0004 holds no step-by-step procedure; its policy decision holds the decisions of the removed sections and
  the line for people; the orchestrate-gsd skill holds the five steps in one section and names the trigger in its
  description; `.claude/CLAUDE.md` differs only in that skill's row.
- Gates on the committed tree:
  `mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` passes with every step, link-cycles and claude-md included.
- Scope: only the declared files change; `.planning/config.json` and `governance/gsd-config-policy.json` do not.
- No Kotlin or Gradle file changes, so Qodana does not run.
</verification>

<success_criteria>
- An agent that changes the GSD configuration meets the steps through the description of the orchestrate-gsd skill.
- ADR-0004 keeps one reason to change: the decisions of the GSD configuration and their reasons, with a dated note of
  the move.
- No link cycle, no stale reference, and every gate green on the final commit.
</success_criteria>

<output>
Create `.planning/quick/261219-gtm-move-the-step-by-step-procedures-out-of-docs-adr-0004-gsd-co/261219-gtm-SUMMARY.md`
when done.
</output>
