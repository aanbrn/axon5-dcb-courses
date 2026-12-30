---
phase: quick-261230-puz
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0011-local-runtime-is-one-compose-project.md
  - .planning/todos/completed/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md
files_deleted:
  - docs/adr/0011-local-runtime-and-doctor.md
  - .planning/todos/pending/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md
autonomous: true
requirements: [DOC-03]

estimate:
  tokens: 5000
  raw_tokens: 10000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "The file of ADR-0011 is docs/adr/0011-local-runtime-is-one-compose-project.md, and its text is the text it had under the old name"
    - "The old file name stands only in completed todos, quick task and batch records, and phase records"
    - "checkAdrs accepts the renamed record, and the lint steps for links pass"
  artifacts:
    - path: "docs/adr/0011-local-runtime-is-one-compose-project.md"
      provides: "ADR-0011 under a name that states its one decision"
      contains: "# ADR-0011: The local runtime is one compose project"
    - path: ".planning/todos/completed/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md"
      provides: "The closed todo"
      contains: "## Outcome"
  key_links: []
---

<objective>
The file of ADR-0011 is still called `0011-local-runtime-and-doctor.md`, although the doctor decision moved to ADR-0034
on 2026-12-16. The record is titled "The local runtime is one compose project", and the file takes that name.

Purpose: a reader who meets only the file name learns the one decision of the record (ADR-0029, question 4).

Output: one renamed file with an unchanged text, and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md
@.claude/skills/verify-before-commit/SKILL.md

Planning made both renames in a scratch clone of 67eacd15. Every command of the verify block passed there, and the
second one failed before the renames.
</context>

<planning_decisions>

**The name.** The slug is the title without its leading article, as in the files of ADR-0037
(`0037-main-ruleset-binds-administrators-and-requires-no-approval.md`) and ADR-0038
(`0038-contracts-carry-framework-annotations-as-metadata-only.md`).

**No live reference has to change.** The search covered the whole tracked tree: the slug with and without `.md`, parts
of it, wrapped lines and the old title. Outside history only the todo itself holds the old name. The skill
`spike-findings-axon5-dcb-courses`, `INTEGRATIONS.md`, ADR-0009 and ADR-0034 cite "ADR-0011" by its number, and the
repository has no index of the ADRs. On GitHub only the closed pull request 21 names the old file.

**The text of the record stays, without an update note.** Its note of 2026-12-16 already says that the doctor decision
moved to ADR-0034, and git follows the rename.

**Corrected in the todo.** It expects `link-cycles` to find a broken link. That step finds cycles only, and
`link-anchors` reads only links with an anchor, so neither reports a link to a file that is gone. The search in the
verify block proves that no such link exists.

**Outside this item.** ADR-0009 says twice that the project path `:doctor` appears in ADR-0011 (the amendment of
2026-12-05 and the consequence of the same date). That fact has stood in ADR-0034 since 2026-12-16. Quick task
261216-anr left the correction to the author, because it amends another record. Leave it, and name it in the SUMMARY.

**The questions of ADR-0029 for the record.** One purpose, the composition of the local runtime. It owns its rules, and
others cite it by number. Its links are reasons, which a record may hold. The name now states the decision. It stands
with the other ADRs in `docs/adr/`, where `checkAdrs` reads it.

**Governed paths.** None: `governance/governed-paths.txt` leaves `docs/adr/**` out on purpose. No Kotlin or Gradle file
changes, so no Qodana run is needed.

**GSD detectors of plan:pre.** API coverage: ran on this plan, `detected: false`. Assumption delta: skipped,
`phase_unresolved`, because a quick task has no section in the roadmap. Schema gate: no path matches an ORM pattern.
Security: the threat model below, ASVS level 1, blocking on high.
</planning_decisions>

<tasks>

<task type="tracer">
  <name>Task 1: Name the file of ADR-0011 after its title</name>
  <files>docs/adr/0011-local-runtime-and-doctor.md, docs/adr/0011-local-runtime-is-one-compose-project.md, .planning/todos/pending/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md, .planning/todos/completed/2026-12-20-rename-the-file-of-adr-0011-to-its-title.md</files>
  <read_first>
    - .planning/todos/completed/2026-12-20-move-the-two-amendments-of-adr-0010-to-their-owners.md, for the form of a closed todo
  </read_first>
  <action>
1. `git mv docs/adr/0011-local-runtime-and-doctor.md docs/adr/0011-local-runtime-is-one-compose-project.md`. Change
   nothing in the file.
2. Close the todo: `git mv` it from `.planning/todos/pending/` to `.planning/todos/completed/`, and add
   `completed: 2026-12-30`, or the day of the run, and `status: completed` as the last two lines of its front matter.
   Leave Problem and Solution as they are. Add a section `## Outcome` that starts "Closed in quick task 261230-puz on"
   with the date and says: the file has the name that this todo proposed, and its text did not change; no live text named
   the old file, so no reference had to follow; `link-cycles` finds cycles and no missing files, so a search for the old
   name proved that instead.
3. Run the verify commands, then commit both changes together as
   `docs(adr): name the file of ADR-0011 after its title`.
4. Leave `.planning/STATE.md` and the done line of unit F8 in the work plan to the orchestrator.
  </action>
  <verify>
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <fails_when>non-zero exit, or no "BUILD SUCCESSFUL" line</fails_when>
    <automated>test "$(git grep -lI local-runtime-and-doctor -- . ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/todos/completed'; echo "rc $?")" = 'rc 1' && test "$(git hash-object docs/adr/0011-local-runtime-is-one-compose-project.md)" = 3c0d438e7a4e9758ba96e920d887a8613d937ee0 # [HEAD=1 EXPECT==0 @67eacd15]</automated>
    <fails_when>non-zero exit, the value that the baseline note counts: a file outside history still names the old file, git grep itself failed (its status is then not 1), or the renamed record is missing or its text changed</fails_when>
    <automated>mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script link-cycles link-anchors</automated>
    <fails_when>non-zero exit, with "lint: failed steps:" or "missing tool(s)" in the output</fails_when>
  </verify>
  <done>One commit holds the renamed record and the closed todo, every verify command passed on the committed content, and no other file changed.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| none | The plan renames a document. No code, configuration, gate or input changes |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-puz-01 | Repudiation | the text of an accepted decision that changes unnoticed along with its name | low | mitigate | The hash in the verify block accepts only the text of 67eacd15 |
| T-puz-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package and changes no dependency |
</threat_model>

<verification>
- Every command of the verify block passes on exactly the content that is committed.
- The orchestrator runs `mise x -- scripts/lint.sh` before the push.
</verification>

<success_criteria>
- `docs/adr/` lists ADR-0011 under the name of its title.
- Nobody who follows a live reference meets the old name.
- The todo is closed.
</success_criteria>

<output>
Create
`.planning/quick/261230-puz-the-file-of-adr-0011-is-named-after-its-title-end-state-the/261230-puz-SUMMARY.md` when
done, with the Verification list of the `verify-before-commit` skill, both renames as declared deletions, and the two
places in ADR-0009 that still name ADR-0011 for the project path `:doctor`.
</output>
