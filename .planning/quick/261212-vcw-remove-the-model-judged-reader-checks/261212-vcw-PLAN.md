---
phase: quick-261212-vcw
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/adr/reader-test.sh
  - scripts/adr/test-reader-test.sh
  - docs/templates/adr.md
  - .planning/ROADMAP.md
  - .planning/PROJECT.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/tooling.md
  - .claude/skills/writing-for-readers/SKILL.md
  - .claude/skills/upstream-contribution/SKILL.md
  - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md
  - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json
  - .planning/todos/pending/2026-12-01-generalize-the-reader-gate-beyond-adrs.md
  - .planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md
  - .planning/notes/explain-from-simple-to-complex.md
  - .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md
autonomous: true
requirements: [DOC-03, UPS-03]

estimate:
  tokens: 110000
  raw_tokens: 110000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "The ADR reader test and its shell test are deleted, and no template, tooling page, skill, script, build file or workflow names them or a points block (VD-3)"
    - "DOC-03 is satisfied by ADRs that the author reads: the ADR template and the ROADMAP DOC-03 row ask for the shape check and the author's reading, and no build or CI check requires a model-judged reader test (VD-1, VD-3)"
    - "docs/tooling.md section Reviews and ADR-0013 (second amendment of 2026-12-12) state that the reader-role reviews by Claude and Codex give findings only, never a verdict, and that the clarity of a text is confirmed by the author alone; the skills writing-for-readers and upstream-contribution follow it (VD-4)"
    - "The 261212-qvx gate is not merged; its SUMMARY carries an Outcome section (dropped, why, the calibration table and the costs) and its calibration/result.json sits in its quick directory, byte-identical to the blob of commit 0a4d452e (VD-2)"
    - "The todo of 2026-12-01 is under completed with an Outcome that says it was dropped and why; the note records the decision of 2026-12-12 without erasing its history; the seed and PROJECT.md no longer rely on a reader gate (VD-2, VD-5)"
    - "checkAdrs, checkToolingInventory, checkUpstreamRecords, spotlessCheck, the architecture suites, scripts/lint.sh with shell-tests and the Gradle build pass, with no suppression (VD-6)"
  artifacts:
    - path: "docs/templates/adr.md"
      provides: "The DOC-03 rule: shape check by script, clarity by the author"
      contains: "shape-check.sh"
    - path: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      provides: "The second amendment of 2026-12-12"
      contains: "Second amendment of 2026-12-12"
    - path: "docs/tooling.md"
      provides: "The findings-only rule in section Reviews"
      contains: "Findings, not verdicts"
    - path: ".planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md"
      provides: "The Outcome of the dropped gate"
      contains: "## Outcome (2026-12-12)"
    - path: ".planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json"
      provides: "The calibration verdicts per invocation"
      contains: "matched"
    - path: ".planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome (2026-12-12)"
  key_links:
    - from: "docs/tooling.md"
      to: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      via: "the paragraph Findings, not verdicts links the second amendment of 2026-12-12"
      pattern: "second amendment of 2026-12-12"
    - from: ".claude/skills/writing-for-readers/SKILL.md"
      to: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      via: "Start here and Reader pass in the reviews cite the second amendment"
      pattern: "second amendment of 2026-12-12"
    - from: "docs/templates/adr.md"
      to: "scripts/adr/shape-check.sh"
      via: "the template comment names the one remaining script gate of DOC-03"
      pattern: "shape-check.sh"
    - from: ".planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md"
      to: ".planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json"
      via: "the Outcome table is built from result.json"
      pattern: "calibration/result.json"
---

<objective>
Remove every check in which a model decides whether a text is clear, by the author's decision of 2026-12-12, and close
out the attempt that led to it.

Purpose: quick task 261212-qvx built a narrative reader gate and calibrated it on four texts. The model readers reported
lost threads in the two texts the author holds as good (the README lead, forum topic 6865) and none in the two bad ones
(the first-posted body of AxonIQ/AxonFramework#5379, the long draft of open-gsd/gsd-core#7162), so the gate failed every
text. The author decided that no check may let a model decide whether a text is clear; clarity is confirmed only by the
author. The old ADR reader test rests on the same idea and goes too, while the reader-role reviews stay as a source of
findings.

Output: the two reader-test scripts deleted; the ADR template, the ROADMAP DOC-03 row, PROJECT.md, `docs/tooling.md`,
both skills, the note and the seed free of the removed check; ADR-0013 with a second amendment of 2026-12-12; the
261212-qvx SUMMARY with an Outcome and its `calibration/result.json`; the todo closed as dropped.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md
@.planning/todos/pending/2026-12-01-generalize-the-reader-gate-beyond-adrs.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md
</context>

## Locked decisions (author, 2026-12-12, from the orchestrator's task)

- **VD-1.** No check may let a model decide whether a text is clear. Clarity is confirmed only by the author.
- **VD-2.** The 261212-qvx gate is not merged. Its SUMMARY gets an Outcome section (dropped, why, the calibration table
  and the costs copied from its evidence), `calibration/result.json` is copied into its quick directory from commit
  `0a4d452e9fd5ab149f6e99a39a50459a7ad87dc6` (head of branch `worktree-agent-a8a72c6e788115fe4`), and the todo
  `2026-12-01-generalize-the-reader-gate-beyond-adrs.md` is closed as completed with an Outcome that says it was dropped
  and why.
- **VD-3.** The old reader test is deleted with every file that only it uses, every live reference is removed, and any
  check that requires the reader test for DOC-03 goes. DOC-03 stays satisfied by ADRs that the author reads.
- **VD-4.** `docs/tooling.md` "Reviews" and ADR-0013, in a new dated amendment of 2026-12-12, state that the reader-role
  reviews by Claude and Codex give findings only, never a verdict, and that the clarity of a text is confirmed by the
  author alone.
- **VD-5.** Historical quick-task directories and completed phase artifacts stay untouched. The note records the
  decision and does not erase its history.
- **VD-6.** The build stays green with no suppression: `checkToolingInventory`, `checkAdrs`, `scripts/lint.sh` with
  `shell-tests`, and the Gradle build.
- **VD-7.** Governed paths (`governance/governed-paths.txt`) are edited with Edit or Write only, and the plan lists every
  governed path it touches. This plan touches none (checked entry by entry at planning: `scripts/adr/`, `docs/templates/`,
  `docs/tooling.md`, `.claude/skills/`, `.planning/` apart from `.planning/config.json`, and `docs/adr/` are outside the
  boundary; `scripts/lint.sh` is governed and stays unchanged).

## Planner's discretion

- **PD-1.** The 261212-qvx SUMMARY front matter moves from `status: checkpoint` to `status: halted`, the summary
  template's status for a plan that reached a designed stop on a gate failure. Nothing depends on that plan.
- **PD-2.** The reader-pass brief in `writing-for-readers` gets one sentence that asks for no overall verdict, and the
  reader-pass bullet of `upstream-contribution` gets the rule. Without them the brief would still invite a verdict that
  VD-4 forbids.
- **PD-3.** `.planning/STATE.md` stays with the orchestrator's docs commit: its pending-todo line for the closed todo
  and its Phase 03 decision line that names the removed script. The executor does not edit it.
- **PD-4.** The Phase 3 plan list of `.planning/ROADMAP.md` (the lines of 03-30-PLAN.md and 03-31-PLAN.md) is the
  record of a completed phase and stays, so `reader-test` remains on exactly those two lines.
- **PD-5.** `scripts/adr/shape-check.sh` and its test stay: they check placement, room and self-containment of the
  subsection by fixed rules; no model judges anything there.
- **PD-6.** `result.json` lands at `calibration/result.json` of the 261212-qvx directory, the path its SUMMARY already
  cites. It is copied with `git checkout <commit> -- <path>`, one plain git command, because the worktree sandbox refuses
  a git command with a redirect.

## Live search at planning time (authorizes the file scope)

Searched every tracked file outside `.planning/quick` and `.planning/phases` for `reader-test`, `reader test`,
`reader gate`, `points-NNNN`, `points-[0-9]{4}`, the reader-test prompt and schema names and DOC-03 wiring.

- Files to delete: `scripts/adr/reader-test.sh`, `scripts/adr/test-reader-test.sh`. Nothing else is used only by
  them: their prompts, schemas and jq programs are heredocs inside the script, written to the caller's output
  directory at run time. The only `points-NNNN` blocks are in the completed Phase 3 plans 03-30 to 03-32 and in historical
  quick plans (261201-hgj, 261202-eq0, 261202-idv), which stay (VD-5).
- DOC-03 wiring: none in any check. `AdrCheck` (`checkAdrs`) validates file names, numbering, front matter and the three
  MADR sections only; no workflow, Gradle task or lint step runs the reader test; `scripts/lint.sh` finds shell tests by
  the glob `scripts/*/test-*.sh`, so deleting the test needs no lint change. The requirement lives in prose only: the
  template comment (`docs/templates/adr.md` lines 41 to 47) and the ROADMAP DOC-03 row (`.planning/ROADMAP.md` line
  387).
- Live references: `docs/templates/adr.md` 44 to 47; `docs/tooling.md` 613 (section Reviews; no inventory row or
  reader-test section exists on this branch); `.claude/skills/writing-for-readers/SKILL.md` 16 to 17 and 131;
  `.planning/ROADMAP.md` 387; `.planning/PROJECT.md` 117; `.planning/notes/explain-from-simple-to-complex.md` 21, 64 and
  Plan step 2; `.planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md` 22, 32, 37 to 38,
  45 and 47; the pending todo itself.
- History that stays: `.planning/ROADMAP.md` 187 and 188 (PD-4), `.planning/debug/coming-from-aggregates-sections-too-technical.md`
  (diagnosed G-03-116), `.planning/todos/completed/*`, `.planning/STATE.md` (PD-3), every `.planning/quick/*` and
  `.planning/phases/*` file.
- Not involved: `docs/tooling.md` inventory (no reader-test tool row; `jq` serves other scripts), `governance/latin-script-allowlist.txt`
  and `REUSE.toml` (no entry for these files), `.github/` (no reference).

## Planner contributions (plan:pre)

- API coverage decision checkpoint: not fired. The detector, run on the task scope at planning, returned
  `detected: false`; the plan deletes two scripts and edits documents, and integrates no external API, SDK or service.
- Assumption-delta architecture checkpoint: the detector skipped (`phase_unresolved`, a quick task has no phase
  section). Judged by hand it does not fire: nothing goes from one to many, from required to optional or from derived
  to chosen; a check is removed and a rule is stated.
- Schema push detection gate: not fired. No ORM schema file is in scope.
- Security: the `<threat_model>` block below, ASVS level 1, blocking on high.

## Source coverage audit

| Source | Item | Task | Status |
| --- | --- | --- | --- |
| GOAL | 1. Do not merge the 261212-qvx gate | 3 (records it), verification | COVERED |
| GOAL | 1. Complete the 261212-qvx SUMMARY with an Outcome: dropped, why, calibration table, costs | 3 | COVERED |
| GOAL | 1. Copy `calibration/result.json` from the qvx branch | 3 | COVERED |
| GOAL | 1. Close the todo as completed with an Outcome | 3 | COVERED |
| GOAL | 2. Delete both scripts and every file only they use (found by live search) | 1 | COVERED |
| GOAL | 2. Remove every live reference: template, tooling, skill, ROADMAP, PROJECT, seed, note | 1, 2, 3 | COVERED |
| GOAL | 2. Remove any check that requires the reader test for DOC-03 | 1 | COVERED (prose rule only; no check exists) |
| GOAL | 2. Historical quick directories and completed phase artifacts untouched | 1, 2, 3 | COVERED |
| GOAL | 3. Findings only, never a verdict; clarity confirmed by the author alone, in tooling Reviews and ADR-0013 | 2 | COVERED |
| GOAL | 4. Build green without suppressions | 1, 2, 3, verification | COVERED |
| REQ | DOC-03 (ADRs record decisions; the `Coming from aggregates` rule) | 1 | COVERED |
| REQ | UPS-03 (upstream drafts published after the author's approval) | 2 | COVERED |
| CONTEXT | VD-1 to VD-7 | 1, 2, 3 | COVERED |

Out of scope: STATE.md (PD-3); re-reading existing ADRs or the README (the author's reading of them stands); the
deletion of branch `worktree-agent-a8a72c6e788115fe4` (the orchestrator's cleanup).

## Rules for every task

- Prose follows `.claude/skills/writing-for-readers/SKILL.md`: start from what the reader knows (the old check existed,
  it was measured, it failed), one idea at a time, no length norm, analysis in the record.
- After this plan, `docs/tooling.md`, both skills, `docs/templates/adr.md`, `scripts/` and every other live file outside
  the records listed under "History that stays" contain none of the strings matched by the sweep of Task 3. ADR-0013,
  `.planning/ROADMAP.md` (lines 187 and 188 only), `.planning/PROJECT.md`, the note and the seed may name the removed
  test as history.
- Commit messages carry no `owner/repo#N` reference and no upstream URL, and are scoped `quick-261212-vcw`.
- Verification follows `verify-touched-modules`: every command runs from the checkout root through `mise x --`, in the
  foreground. No suppression, baseline or skipped step. In the worktree, run each git command on its own (no `&&`,
  pipe, redirect or `cd` around git).

<tasks>

<task type="tracer">
  <name>Task 1: Remove the ADR reader test and its DOC-03 requirement end to end</name>
  <files>scripts/adr/reader-test.sh, scripts/adr/test-reader-test.sh, docs/templates/adr.md, .planning/ROADMAP.md, .planning/PROJECT.md</files>
  <read_first>
    - docs/templates/adr.md lines 29 to 48 (the comment paragraph "Coming from aggregates", which states the gate)
    - .planning/ROADMAP.md line 387 (the DOC-03 row) and lines 185 to 189 (the Phase 3 plan list, history)
    - .planning/PROJECT.md line 117 (the Key Decisions row of the `Coming from aggregates` sections)
    - scripts/adr/shape-check.sh lines 1 to 18 (what stays and what it checks)
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheck.kt lines 20 to 38 (no rule reads a points block or a reader verdict)
  </read_first>
  <action>
<!-- planner-discipline-allow: reader-test -->
This is the thin path through every layer the plan changes: the scripts, the document that states the DOC-03 rule, and
the planning records that repeat it (VD-3).

1. Delete `scripts/adr/reader-test.sh` and `scripts/adr/test-reader-test.sh` with `git rm`, each in its own command. The
   live search found no other file used only by them (see "Live search at planning time"). Keep
   `scripts/adr/shape-check.sh` and `scripts/adr/test-shape-check.sh` (PD-5). Do not touch `scripts/lint.sh`: it is
   governed and finds the shell tests by glob.
2. In `docs/templates/adr.md`, in the comment paragraph that starts with "Coming from aggregates:", replace the
   sentences from "The gate is two scripts" to the end of that paragraph ("as the header comment of the script
   describes.") with two sentences: `scripts/adr/shape-check.sh <ADR file>`, run from the repository root, checks the
   placement, the room and that the subsection reads on its own; and whether the subsection is clear for its reader is
   confirmed by the author alone, who reads it before the ADR is accepted, because no check lets a model decide whether a
   text is clear (author decision of 2026-12-12). Keep the phrase "confirmed by the author alone" as written (the gate
   below matches it). Leave the rest of the template unchanged (VD-1, VD-3).
3. In `.planning/ROADMAP.md`, edit only the DOC-03 row (line 387) with a scoped Edit: replace the clause that begins
   ", and gates the subsection with an independent fresh-agent reader test" and ends after "`scripts/adr/shape-check.sh`
   checks the shape)" with "; `scripts/adr/shape-check.sh` checks the shape, and the subsection is confirmed by the
   author alone, who reads it, because no check lets a model decide whether a text is clear (author decision of
   2026-12-12, quick task 261212-vcw)". The row keeps the reader, the shape and the points for the writer, and its tail
   from "; the ADR tells its scenario in words" on. Leave the Phase 3 plan list as it is (PD-4).
4. In `.planning/PROJECT.md`, rewrite the row of the `Coming from aggregates` sections (line 117). Decision cell: the
   scenario-led `Coming from aggregates` sections, with their shape checked by `scripts/adr/shape-check.sh` and their
   clarity confirmed by the author's reading (DOC-03). Rationale cell unchanged. Outcome cell: keep "✓ Good — Phase 3;
   to extend to the Phase 13 site (SEED-261201-dw3)" and add that the fresh-agent reader test which also gated them was
   removed on 2026-12-12 (quick task 261212-vcw), because no check may let a model decide whether a text is clear (VD-1).
5. Run the verification below, then commit the deletions and the three edits as one commit, for example
   `refactor(quick-261212-vcw): remove the ADR reader test and its DOC-03 gate`.
  </action>
  <verify>
    <automated>ls scripts/adr | grep -c 'reader-test' # [HEAD=2 EXPECT==0]</automated>
    <automated>grep -r -l -i -E 'reader-test|reader test|points-NNNN' docs/templates scripts build-logic/src .github README.md | grep -c . # [HEAD=3 EXPECT==0]</automated>
    <automated>grep -E '^\| DOC-03' .planning/ROADMAP.md | grep -c -i -E 'reader-test|reader test|points-NNNN' # [HEAD=1 EXPECT==0]</automated>
    <automated>grep -E '^\| DOC-03' .planning/ROADMAP.md | grep -c 'confirmed by the author alone' # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c 'reader-test' .planning/ROADMAP.md # [HEAD=3 EXPECT==2]</automated>
    <automated>tr '\n' ' ' < docs/templates/adr.md | tr -s ' ' | grep -c 'confirmed by the author alone' # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c 'gated by a fresh-agent reader test' .planning/PROJECT.md # [HEAD=1 EXPECT==0]</automated>
    <automated>grep -F 'Coming from aggregates' .planning/PROJECT.md | grep -c '261212-vcw' # [HEAD=0 EXPECT==1]</automated>
    <automated>mise x -- scripts/lint.sh shellcheck reuse vale shell-tests</automated>
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck --console=plain</automated>
  </verify>
  <done>Both scripts are gone; the template and the ROADMAP DOC-03 row ask for the shape check and the author's reading
  and name no reader test or points block; PROJECT.md records the removal with the quick id; the Phase 3 plan list is
  unchanged; shell-tests, Vale, checkAdrs and Spotless pass; one commit holds the change.</done>
</task>

<task type="auto">
  <name>Task 2: State the findings-only rule for the reader-role reviews in ADR-0013, the tooling page and both skills</name>
  <files>docs/adr/0013-upstream-records-and-workaround-markers.md, docs/tooling.md, .claude/skills/writing-for-readers/SKILL.md, .claude/skills/upstream-contribution/SKILL.md</files>
  <read_first>
    - docs/adr/0013-upstream-records-and-workaround-markers.md lines 337 to 350 (the amendment of 2026-12-12, the form to follow) and lines 397 to 442 (More Information, one bullet per amendment)
    - docs/tooling.md lines 522 to 628 (section Reviews: the review map, the second opinion, the reader pass and its commands)
    - .claude/skills/writing-for-readers/SKILL.md (all 146 lines)
    - .claude/skills/upstream-contribution/SKILL.md lines 30 to 50 (the review bullets)
    - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md lines 68 to 122 (the calibration facts for the reason)
  </read_first>
  <action>
<!-- planner-discipline-allow: reader-test -->
Every edit states the same rule in the same words, so a reader of any one place finds it: the reader-role reviews by
Claude and Codex give findings only, never a verdict, and the clarity of a text is confirmed by the author alone (VD-1,
VD-4). Use those two phrases verbatim in each file; the gates below match them with line breaks folded.

1. ADR-0013. Add a paragraph right after the paragraph "Amendment of 2026-12-12 (author decision of 2026-12-12,
   recorded by quick task 261212-e7v)" and before `### Consequences`, starting with "Second amendment of 2026-12-12
   (author decision of 2026-12-12, recorded by quick task 261212-vcw):". It says, in this order: no check, review or gate
   lets a model decide whether a text is clear; the reader-role reviews by Claude (the fresh agent) and Codex, that is the
   reader pass of the project skill `writing-for-readers`, give findings only, never a verdict, on every text they cover
   (upstream issue, comment, forum post and pull request drafts, decision documents, ADR sections for readers and
   documentation pages); the clarity of a text is confirmed by the author alone when the author reads it, which for an
   upstream text is the reading before the approval of Publication, unchanged; the author's agent still triages each
   finding by the meaning criterion of the amendment above. Then "Why:" with the facts of the 261212-qvx calibration: a
   gate in which model readers and judges decided whether a text tells its story was calibrated on the README lead and
   forum topic 6865 (UP-0032), which the author holds as good, and on the first-posted body of AxonIQ/AxonFramework#5379
   (UP-0026) and the long draft of open-gsd/gsd-core#7162 (UP-0031), which are bad; in both rounds the readers counted one
   to six lost-thread quotes per invocation on the good texts and none on the bad ones, so the gate failed all four; the
   opening judge, the one condition that told a bad text apart, failed only the #5379 body and passed the #7162 draft, too
   little to rely on. Then: the same decision removed the ADR reader test of DOC-03 (`scripts/adr/reader-test.sh` and
   its shell test), whose readers and judges also decided clarity, while `scripts/adr/shape-check.sh` stays because it
   checks by rule. End with "No other rule of this ADR changes." Add one More Information bullet after the bullet of the
   amendment of 2026-12-12: the second amendment of 2026-12-12 (author decision, recorded by quick task 261212-vcw) made
   every reader-role review a source of findings only and left the confirmation of clarity to the author;
   `docs/tooling.md` "Reviews" and the skills `writing-for-readers` and `upstream-contribution` follow it. Leave the front
   matter as it is (its date is already 2026-12-12). Write no `UPSTREAM:` marker syntax (`checkUpstreamRecords` scans
   Markdown).
2. `docs/tooling.md`, section Reviews. (a) Rewrite the sentence at line 613 that compares the fresh agent with the
   removed ADR script so it states the isolation on its own: the fresh agent runs in print mode, with no tools, in safe
   mode (so no `CLAUDE.md`, skills, plugins, hooks or MCP servers), without session persistence and in an empty working
   directory. (b) After the paragraph that ends "lists the reader-pass findings next to the fact-pass findings.", add a
   paragraph with the bold lead "**Findings, not verdicts.**": the reader-role reviews by Claude (the fresh agent) and
   Codex give findings only, never a verdict, so neither says that a text is clear, ready or good enough, and no script,
   check or gate of this repository lets a model decide that; the clarity of a text is confirmed by the author alone, who
   reads it before approving it, linked as `[ADR-0013](adr/0013-upstream-records-and-workaround-markers.md)`, second
   amendment of 2026-12-12; one sentence of why: a gate in which model readers and judges decided clarity failed its
   calibration in quick task 261212-qvx, because the readers lost the thread more often in the texts the author holds as
   good than in the bad ones. Do not use the words of the sweep (see Rules for every task) in this file.
3. `.claude/skills/writing-for-readers/SKILL.md` (PD-2). (a) Start here: replace the bullet that names the measured ADR
   reader gate with: no check lets a model decide whether a text is clear; the check below and the reader pass give
   findings only, never a verdict, and the clarity of a text is confirmed by the author alone (ADR-0013, second amendment
   of 2026-12-12). (b) Replace the line "The reader pass below is the stronger check for a text that matters." with a
   sentence that the reader pass finds more in a text that matters and, like this check, gives no verdict. (c) Reader
   pass in the reviews: after its first paragraph, add that the pass gives findings only, never a verdict, and that the
   author alone confirms that the text is clear. In the brief, after the line "Report only these four kinds of finding. Do
   not check facts, ask for evidence or review the style.", add the line "Give no overall verdict on whether the text is
   clear or ready." (d) Not this skill: replace the bullet that names the measured reader gate with: it is no clarity gate;
   neither its check nor the reader pass decides that a text is clear, the author does. Keep the Sources list unchanged.
4. `.claude/skills/upstream-contribution/SKILL.md`: extend the bullet "Both reviewers also run the reader pass of
   `writing-for-readers`" with: it gives findings only, never a verdict, and the author alone confirms that the text is
   clear (ADR-0013, second amendment of 2026-12-12).
5. Run the verification below, then commit the four files as one commit, for example
   `docs(quick-261212-vcw): reader-role reviews give findings, never a verdict`.
  </action>
  <verify>
    <automated>grep -c '^Second amendment of 2026-12-12' docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT==1]</automated>
    <automated>tr '\n' ' ' < docs/adr/0013-upstream-records-and-workaround-markers.md | tr -s ' ' | grep -c 'findings only, never a verdict' # [HEAD=0 EXPECT==1]</automated>
    <automated>tr '\n' ' ' < docs/adr/0013-upstream-records-and-workaround-markers.md | tr -s ' ' | grep -c 'confirmed by the author alone' # [HEAD=0 EXPECT==1]</automated>
    <automated>tr '\n' ' ' < docs/tooling.md | tr -s ' ' | grep -c 'findings only, never a verdict' # [HEAD=0 EXPECT==1]</automated>
    <automated>tr '\n' ' ' < docs/tooling.md | tr -s ' ' | grep -c 'confirmed by the author alone' # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c 'Findings, not verdicts' docs/tooling.md # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c 'reader-test' docs/tooling.md # [HEAD=1 EXPECT==0]</automated>
    <automated>grep -c 'reader-test' .claude/skills/writing-for-readers/SKILL.md # [HEAD=2 EXPECT==0]</automated>
    <automated>tr '\n' ' ' < .claude/skills/writing-for-readers/SKILL.md | tr -s ' ' | grep -c 'findings only, never a verdict' # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c 'Give no overall verdict on whether the text is clear or ready.' .claude/skills/writing-for-readers/SKILL.md # [HEAD=0 EXPECT==1]</automated>
    <automated>tr '\n' ' ' < .claude/skills/upstream-contribution/SKILL.md | tr -s ' ' | grep -c 'findings only, never a verdict' # [HEAD=0 EXPECT==1]</automated>
    <automated>mise x -- ./gradlew checkAdrs checkToolingInventory checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh vale typos latin-script editorconfig</automated>
  </verify>
  <done>ADR-0013 carries the dated second amendment of 2026-12-12 with its reason and a More Information bullet;
  `docs/tooling.md` "Reviews" states the rule and describes the fresh agent's isolation without the removed script; both
  skills state the rule and the brief asks for no overall verdict; the ADR, tooling, upstream-record and Spotless checks,
  the architecture suites and the four lint steps pass; one commit holds the change.</done>
</task>

<task type="auto">
  <name>Task 3: Close out 261212-qvx, its todo, the note and the seed</name>
  <files>.planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md, .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json, .planning/todos/pending/2026-12-01-generalize-the-reader-gate-beyond-adrs.md, .planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md, .planning/notes/explain-from-simple-to-complex.md, .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md</files>
  <precondition>The 261212-qvx SUMMARY is tracked at the plan commit (`git ls-files --error-unmatch .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md` succeeds) and commit 0a4d452e9fd5ab149f6e99a39a50459a7ad87dc6 exists (`git cat-file -e 0a4d452e9fd5ab149f6e99a39a50459a7ad87dc6^{commit}` succeeds).</precondition>
  <read_first>
    - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md (all of it: front matter, Calibration with its tables and Totals, Options)
    - .planning/todos/completed/2026-12-12-add-a-writing-skill-for-texts-people-read.md lines 1 to 12 and 37 to 55 (the form of a closed todo and its Outcome)
    - .planning/notes/explain-from-simple-to-complex.md (all 76 lines)
    - .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md (all 54 lines)
  </read_first>
  <action>
<!-- planner-discipline-allow: reader-test -->
<!-- planner-discipline-allow: reader gate -->
1. Copy the evidence (VD-2, PD-6): run `git checkout 0a4d452e9fd5ab149f6e99a39a50459a7ad87dc6 --
   .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json` as one command. The file
   must hash to blob `3a5e9cc32d57ea87306c41f0cfc851e5a0a3aace`. Copy nothing else from that commit.
2. The 261212-qvx SUMMARY (VD-2, PD-1). Change `status: checkpoint` to `status: halted` and touch no other front matter
   key. Insert a section `## Outcome (2026-12-12): dropped` directly after the title heading, above the paragraph that
   begins "Status: checkpoint", and keep every other line of the file (it is the history). The section tells, in this
   order: the author dropped the gate on 2026-12-12 and decided that no check may let a model decide whether a text is
   clear, clarity being confirmed by the author alone; the gate was never merged, its ten commits (`89c1d4c4` to
   `0a4d452e`) exist only on the agent branch `worktree-agent-a8a72c6e788115fe4`, so the evidence kept here is
   `calibration/result.json` and the tables of this file; why, with a table built from `calibration/result.json` with jq
   (per text: the author's verdict, the counted `lost_thread` quotes per invocation for round 1 and round 2, the
   `opening_conveyed_runs` per invocation for round 1 and round 2, and the gate's result); the costs; what replaced it;
   and that the attempt should not be repeated without new evidence that model readers agree with the author on good
   texts. The planner checked the expected values against the committed evidence: README lead (good) lost thread 3, 6
   and 3, 3, opening 1, 1 and 3, 3; forum topic 6865 (good) lost thread 4, 2 and 3, 1, opening 3, 3 and 3, 2; the
   first-posted #5379 body (bad) lost thread 0, 0 and 0, 0, opening 0, 0 and 0, 0; the long #7162 draft (bad) lost thread
   0, 0 and 0, 0, opening 3, 3 and 3, 3; every one of the 16 invocations failed (`pass` false). Costs from the 16
   `summary.json` files, summed at planning and equal to the Totals paragraph of this SUMMARY: round 1 136 agent calls,
   781 s, 499550 tokens, USD 1.62; round 2 132 agent calls, 831 s, 490821 tokens, USD 1.50; together 990371 tokens and
   USD 3.12, about USD 0.2 and 100 seconds per invocation. If the jq output differs from these numbers, stop and report.
   What replaced it: quick task 261212-vcw removed the ADR reader test and stated in ADR-0013 (second amendment of
   2026-12-12) and `docs/tooling.md` "Reviews" that the reader-role reviews give findings only, never a verdict.
3. The todo (VD-2). Run `node .claude/gsd-core/bin/gsd-tools.cjs query todo complete
   2026-12-01-generalize-the-reader-gate-beyond-adrs.md`, which moves the file to `.planning/todos/completed/` and sets
   `completed` and `status: completed`. Append `## Outcome (2026-12-12)` to the moved file: dropped, not done; quick task
   261212-qvx built the document-agnostic gate and its calibration failed in both rounds (the readers lost the thread in
   the two good texts and in neither bad one, so every text failed); the author decided that no check may let a model
   decide whether a text is clear and that clarity is confirmed by the author alone; quick task 261212-vcw removed the
   ADR reader test and recorded the rule for the reader-role reviews in ADR-0013 (second amendment of 2026-12-12) and
   `docs/tooling.md` "Reviews"; the evidence is in the 261212-qvx SUMMARY and its `calibration/result.json`. Stage the
   move with `git add -A -- .planning/todos/pending/2026-12-01-generalize-the-reader-gate-beyond-adrs.md
   .planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md`.
4. The note `.planning/notes/explain-from-simple-to-complex.md` (VD-5). Keep every existing line. Append " (dropped on
   2026-12-12, see Update of 2026-12-12)" to the end of decision (b) and of Plan step 2. Add at the end a section
   `## Update of 2026-12-12` that records: decision (b) was tried by quick task 261212-qvx and dropped after its
   calibration failed; the author decided that no check may let a model decide whether a text is clear and that clarity
   is confirmed by the author alone; decision (a) stays, with the reader pass giving findings only, never a verdict
   (ADR-0013, second amendment of 2026-12-12); quick task 261212-vcw removed the ADR reader test that the Problem section
   names.
5. The seed (VD-3). In Why This Matters, replace the fourth bullet with: the author's own reading, which alone confirms
   that a text is clear; in Phase 03 a fresh-agent reader test ran before it, and it was removed on 2026-12-12 (quick task
   261212-vcw) because no check may let a model decide whether a text is clear. In When to Surface, replace "and the
   reader gate before the author's reading" with "and the author's reading of every explanatory page". In Scope Estimate,
   drop the clause about the dependency on the generalized gate and its todo. In Breadcrumbs, replace the bullet of the
   two ADR scripts with one for `scripts/adr/shape-check.sh` (the shape check of the ADR subsection), and in the bullet of
   the 03-30 to 03-32 summaries call them the rounds and verdicts of the removed reader test.
6. Do not edit `.planning/STATE.md` (PD-3). Run the verification below, then commit everything of this task as one
   commit, for example `docs(quick-261212-vcw): close out quick task 261212-qvx and its todo`.
  </action>
  <verify>
    <automated>git diff --exit-code 0a4d452e9fd5ab149f6e99a39a50459a7ad87dc6 -- .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json</automated>
    <automated>jq '[.matched == false, .instrument == "710365e32a149779ebffcfa10dcb616404b376f4", .cal_fixed == "6b4dbad2f9a1cb260c032074cdf87ad6a80e5513", ([.rounds[].invocations[]] | length) == 16] | map(select(.)) | length' .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json # [HEAD=error:2 EXPECT==4]</automated>
    <automated>grep -c '^status: halted' .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c '^## Outcome (2026-12-12)' .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c 'USD 3.12' .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md # [HEAD=1 EXPECT>=2]</automated>
    <automated>ls .planning/todos/pending | grep -c '^2026-12-01-generalize-the-reader-gate-beyond-adrs\.md$' # [HEAD=1 EXPECT==0]</automated>
    <automated>ls .planning/todos/completed | grep -c '^2026-12-01-generalize-the-reader-gate-beyond-adrs\.md$' # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c -E '^## Outcome \(2026-12-12\)|^status: completed' .planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md # [HEAD=error:2 EXPECT==2]</automated>
    <automated>grep -c 'scripts/adr/reader-test.sh' .planning/notes/explain-from-simple-to-complex.md # [HEAD=1 EXPECT==1 GUARD MUTATION: deleting the Problem sentence of the note, which VD-5 keeps as history]</automated>
    <automated>grep -c '261212-vcw' .planning/notes/explain-from-simple-to-complex.md # [HEAD=0 EXPECT>=1]</automated>
    <automated>grep -c -E 'reader-test\.sh|reader gate' .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md # [HEAD=3 EXPECT==0]</automated>
    <automated>grep -c '261212-vcw' .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md # [HEAD=0 EXPECT>=1]</automated>
    <automated>! grep -r -l -i -E 'reader-test|reader test|reader gate' docs scripts build-logic/src .github README.md .claude/skills .claude/CLAUDE.md .planning --exclude-dir=quick --exclude-dir=phases --exclude-dir=debug --exclude-dir=completed --exclude=STATE.md --exclude=explain-from-simple-to-complex.md --exclude='SEED-261201-dw3-*' --exclude=PROJECT.md --exclude=ROADMAP.md --exclude=0013-upstream-records-and-workaround-markers.md | grep -c . # [HEAD=6 EXPECT==0]</automated>
    <automated>mise x -- scripts/lint.sh</automated>
    <automated>mise x -- ./gradlew build --console=plain</automated>
  </verify>
  <done>`calibration/result.json` is byte-identical to the blob of commit 0a4d452e; the 261212-qvx SUMMARY is halted
  with an Outcome that holds the decision, the table, the costs and what replaced the gate; the todo sits under completed
  with an Outcome; the note keeps its history and records the update; the seed relies on the author's reading; the
  sweep finds no live reference outside the records; the full lint and the Gradle build pass; one commit holds the
  change.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| model review to the author's approval | A reader-role review of Claude or Codex reaches the author before an upstream text or a document is approved |
| agent branch to the repository record | Calibration evidence moves from an unmerged agent branch into a tracked quick directory |
| repository to the governed boundary | Edits must stay outside `governance/governed-paths.txt` or be listed and approved |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-vcw-01 | Elevation of privilege | reader-role reviews of upstream and documentation texts | medium | mitigate | ADR-0013 (second amendment of 2026-12-12), `docs/tooling.md` "Reviews" and both skills state findings only, never a verdict, and the brief asks for no overall verdict (Task 2), so no model output can stand in for the author's confirmation before Publication (UPS-03) |
| T-vcw-02 | Repudiation | calibration evidence of 261212-qvx | low | mitigate | `result.json` is copied by `git checkout` from the fixed commit and checked against blob `3a5e9cc3`; the Outcome table and costs are rebuilt from it and from the per-invocation summaries checked at planning (Task 3), so the record survives the deletion of the agent branch |
| T-vcw-03 | Tampering | governed paths | low | mitigate | No governed path is in scope (VD-7); the plan verification compares `git diff --name-only` of the plan's commits with `governance/governed-paths.txt`; `scripts/lint.sh` stays unchanged |
| T-vcw-04 | Denial of service | shell-test coverage | low | accept | The deleted test covered only the deleted script; `shape-check.sh` keeps its own test, and the `shell-tests` step still runs every remaining test by glob |
| T-vcw-05 | Information disclosure | `calibration/result.json` | low | accept | It holds lower-cased quotes of published or committed texts (the README lead, forum topic 6865, the public issue bodies) and commit ids; the latin-script and lint steps pass on it |
| T-vcw-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install in this plan; every tool comes from the existing `mise.lock` pins |
</threat_model>

<verification>
- Every `<automated>` command of the three tasks passes on the final commit, with its recorded expectation.
- `test ! -e scripts/docs/reader-gate.sh` exits 0 on the final commit (invariant, HEAD exit 0: the 261212-qvx gate is
  not merged).
- `mise x -- ./gradlew checkAdrs checkToolingInventory checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`,
  `mise x -- scripts/lint.sh` and `mise x -- ./gradlew build --console=plain` pass on the final commit, without any
  suppression or skipped step. Qodana does not run: no Kotlin or Gradle file changes (`verify-touched-modules`,
  section 3).
- `git diff --name-only <PLAN_BASE>..HEAD` lists no path that matches an entry of `governance/governed-paths.txt`.
- `.planning/STATE.md` is unchanged by the executor's commits (PD-3).
</verification>

<success_criteria>
- No check, script or rule of the repository lets a model decide whether a text is clear; the ADR reader test is gone
  and DOC-03 asks for the shape check and the author's reading.
- ADR-0013 and `docs/tooling.md` "Reviews" say that the reader-role reviews by Claude and Codex give findings only,
  never a verdict, and that the clarity of a text is confirmed by the author alone; both skills follow.
- The 261212-qvx attempt is closed with its Outcome, table, costs and `result.json`; the todo is closed as dropped; the
  note and the seed carry the decision without losing their history.
- The lint, the governance checks, the architecture suites and the Gradle build are green.
</success_criteria>

<output>
Create `.planning/quick/261212-vcw-remove-the-model-judged-reader-checks/261212-vcw-SUMMARY.md` when done. Note in it
for the orchestrator's docs commit: remove the pending-todo line of `2026-12-01-generalize-the-reader-gate-beyond-adrs.md`
from `.planning/STATE.md`, and record the decision of 2026-12-12 there next to the Phase 03 decision line that names the
removed script (PD-3).
</output>
