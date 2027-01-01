---
phase: quick-270101-fvu
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/add-project-skill/SKILL.md
  - docs/upstream/0024-gsd-skill-description-folded-scalar.md
  - .planning/todos/pending/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md
  - .planning/todos/completed/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md
files_deleted:
  - .planning/todos/pending/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md
autonomous: true

must_haves:
  truths:
    - "An agent that adds a project skill is no longer asked for a one-line description, and no step of the skill gives a defect that is fixed in the pinned GSD as its reason"
    - "The other five steps of the skill read as before and are numbered 1 to 5"
    - "UP-0024 makes no claim about the skill any more, and its account of the defect, the fix and the rerun is unchanged"
    - "No skill description changed, so generate-claude-md still writes the committed .claude/CLAUDE.md"
  artifacts:
    - path: ".claude/skills/add-project-skill/SKILL.md"
      provides: "The steps of adding a project skill, without the one-line requirement"
      contains: "3. Change these places together"
    - path: "docs/upstream/0024-gsd-skill-description-folded-scalar.md"
      provides: "The record of the fixed defect, which names no user of it"
      contains: "avoids the defect, but no existing file is"
    - path: ".planning/todos/completed/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md"
      provides: "The closed todo with the result of the trial"
      contains: "## Outcome"
  key_links:
    - from: ".claude/skills/add-project-skill/SKILL.md"
      to: "docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md"
      via: "the skill carries out the decision of ADR-0043 and cites it as the owner"
      pattern: "ADR-0043"
---

<objective>
Step 3 of the skill `add-project-skill` asks for a one-line description "because the GSD generator mangles a folded one
(UP-0024)". GSD 1.25.0, which this repository pins, fixed that. The step goes, because nothing else needs it either.

Purpose: an agent that adds a skill follows only requirements that have a reason today.
Output: the skill with five steps, UP-0024 without its two sentences about the skill, and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md
@.claude/skills/add-project-skill/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md
</context>

<planning_decisions>

**The trial, run while planning.** In a scratch clone of the lane at 64e53b54 the description of `add-project-skill` was
rewritten in seven forms with the same words: folded (`>` and `>-`), literal (`|`), wrapped plain text, text that starts
on the next line, and both kinds of quotes. For each form `generate-claude-md` of the installed GSD 1.25.0 wrote a
`.claude/CLAUDE.md` that was byte for byte the committed one. So the reason of the step is gone.

**No other reader needs one line.**

| Reader of a description                            | Result with a folded one                                                                  |
| -------------------------------------------------- | ----------------------------------------------------------------------------------------- |
| `skill-manifest` of GSD, which its agents read     | the full text, in all seven forms; the health rule W033 uses the same YAML reader          |
| lint steps `claude-md`, `claude-tracking`, `skill-mapping`, `typos` | pass; `claude-md` ran on a commit that held the folded form              |
| Vale, editorconfig-checker and Spotless            | do not read `.claude/skills/`                                                             |
| Claude Code                                        | lists `dynamic-consistency-boundaries`, whose description is folded, with its plain text   |

**So the step is dropped, not reworded.** A new reason would have to be invented. The steps after it move up by one. No
live text cites a step of this skill by its number; only finished plans of December do, and they stay.

**Corrected in the todo.** It names one place in UP-0024, the last paragraph. The section Workaround makes the same claim
("the skill `add-project-skill` asks new skills for one"), so both sentences change. `updated` of the record stays at
2026-12-23, because nothing happened upstream; the last edit of this sentence (ceca5c87) left it alone too.

**The questions of ADR-0029.** The skill keeps its one purpose, name and place, and cites only owners: ADR-0043, ADR-0004
and UP-0023, whose defect is still open (`reported`), so the reason in the last step holds. The record loses its two
pointers to a user of it (question 3).

**Governed files:** none. **Not needed:** a regeneration of `.claude/CLAUDE.md`, because no description changes, and
Qodana, because no Kotlin or Gradle file does.

**GSD detectors of plan:pre.** API coverage: `detected: false` on this plan. Assumption delta: skipped,
`phase_unresolved`, because a quick task has no section in the roadmap. Schema gate: no schema file. Security: the threat
model below.
</planning_decisions>

<tasks>

<task type="tracer">
  <name>Task 1: Drop the one-line requirement from the skill and its two mentions in UP-0024</name>
  <files>.claude/skills/add-project-skill/SKILL.md, docs/upstream/0024-gsd-skill-description-folded-scalar.md, .planning/todos/pending/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md, .planning/todos/completed/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md</files>
  <read_first>
    - docs/upstream/0024-gsd-skill-description-folded-scalar.md, the section Workaround and the last section
  </read_first>
  <action>
The quotation marks below only delimit the lines.

1. In `.claude/skills/add-project-skill/SKILL.md` delete this line:

   "3. Write the description as one plain line, because the GSD generator mangles a folded one (UP-0024)."

   Renumber the three steps after it: "4. Change these places together" becomes 3, "5. Decide which GSD agents" becomes
   4, and "6. Regenerate the whole" becomes 5. Nothing else changes, the front matter above all.
2. In the section Workaround of `docs/upstream/0024-gsd-skill-description-folded-scalar.md` replace these three lines:

   "folded form, which YAML allows. A plain, unquoted `description` on one line avoids the defect, and the skill"
   "`add-project-skill` asks new skills for one, but no existing file is changed for it. No file carries a marker for this"
   "record."

   by these two:

   "folded form, which YAML allows. A plain, unquoted `description` on one line avoids the defect, but no existing file is"
   "changed for it. No file carries a marker for this record."
3. At the end of the same file replace the last two lines:

   "([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md)). Step 3 of the `add-project-skill` skill still gives this defect"
   "as the reason for a one-line description, a reason that no longer holds."

   by this one:

   "([UP-0025](0025-gsd-claude-md-auto-false-manual-edit.md))."
4. Close the todo in the root of the checkout with the GSD verb, which moves the file and writes the two front matter
   lines: `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete
   2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md`. Then append a section "## Outcome" to
   the moved file, which starts "Closed in quick task 270101-fvu on" with the date and says in a few bullets: the step is
   dropped and the later steps moved up; with GSD 1.25.0 `generate-claude-md` wrote the same file, byte for byte, for a
   folded, literal, wrapped and quoted description, and no other reader needs one line; UP-0024 made the claim in two
   places, not one, and both sentences are gone; no description changed.
5. Commit everything together as `docs(skills): drop the one-line description rule from add-project-skill`, then run
   the verify commands on the commit. Leave `.planning/STATE.md` to the orchestrator.
  </action>
  <verify>
    <automated>test "$(git hash-object .claude/skills/add-project-skill/SKILL.md)" = 69c8e678a805db54d1dab479892f1446cb7bd09b</automated>
    <fails_when>non-zero exit, as at 64e53b54: the step is still there, or another text of the skill changed</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(git hash-object docs/upstream/0024-gsd-skill-description-folded-scalar.md)" = bb19dd4b293003b00ed47be0bd6d1fd99af2d709</automated>
    <fails_when>non-zero exit, as at 64e53b54: a claim about the skill is still there, or another text of the record changed</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>test ! -e .planning/todos/pending/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md && grep -q '^## Outcome$' .planning/todos/completed/2026-12-23-drop-the-fixed-up-0024-defect-as-a-reason-in-add-project-ski.md</automated>
    <fails_when>non-zero exit, as at 64e53b54: the todo is still pending or has no outcome</fails_when>
    [VALIDATED: bash -n exit 0]
    <automated>mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain --no-watch-fs</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    [VALIDATED: bash -n exit 0] Syntax only: the command was not run while planning, because the machine was under load.
    <automated>mise x -- scripts/lint.sh</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output; the step claude-md proves that no description changed</fails_when>
    [VALIDATED: bash -n exit 0] Syntax only: the command was not run while planning, because the machine was under load.
  </verify>
  <done>One commit holds the skill with five steps, the record without its two sentences about the skill and the closed todo. Every verify command passed on it, and no other file changed.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| none | The plan changes three texts. No code, check, configuration or permission changes, and no outside input is read |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-fvu-01 | Tampering | another step of the skill, such as the author's admission or the governed paths, that changes along with the dropped one | low | mitigate | The hash of the file allows only the planned text |
| T-fvu-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package and changes no dependency |
</threat_model>

<verification>
- Every command of the verify block passes on exactly the content that is committed.
- The diff of the commit touches the skill, the record and the todo only.
</verification>

<success_criteria>
- The skill and UP-0024 agree: the defect is fixed, and nothing asks for a one-line description because of it.
- The todo is closed with the result of the trial.
</success_criteria>

<output>
Create `.planning/quick/270101-fvu-step-3-of-the-skill-add-project-skill-gives-no-fixed-defect/270101-fvu-SUMMARY.md`
when done, with the result of the trial from this plan and the Verification list of the `verify-before-commit` skill.
</output>
