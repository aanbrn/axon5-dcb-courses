---
phase: quick-261219-syb
plan: 01
subsystem: governance
tags: [adr, review-question, naming, coupling-and-cohesion]
requires: []
provides:
  - "ADR-0029 with a fourth review question on the name of an artifact, the whole-artifact scope and the second audit"
affects: [ADR-0029, review questions of every agent]
actuals:
  tokens: 1500
  tasks: 2
  commits: 1
plan_head_before: fb1277909ed0fb569905f8031b6b77eb688d6829
plan_head_after: baafdc6ea880af53d00629683f882c5ae45f43dc
tech-stack:
  added: []
  patterns: []
key-files:
  created:
    - .planning/quick/261219-syb-amend-adr-0029-with-a-naming-question-an/261219-syb-SUMMARY.md
  modified:
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
key-decisions:
  - "Question 4 asks whether the name of an artifact states its one purpose, with a code form"
  - "Every agent asks all four questions about the whole artifact, not only about its diff"
  - "Found violations records the second audit of the existing artifacts, program code included"
requirements-completed: [DOC-03]
duration: 20min
completed: 2026-12-19
status: complete
---

# Quick Task 261219-syb: Amend ADR-0029 with a naming question and whole-artifact review Summary

**ADR-0029 now asks four review questions, the fourth on the name of an artifact, asks them about the whole artifact and not only its diff, and records the author's second audit of the existing artifacts.**

## Performance

- **Tasks:** 2 (Task 1 committed, Task 2 produced no code change: the sweep found nothing to fix)
- **Files modified:** 1 tracked file (`docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md`) plus this SUMMARY (uncommitted)

## Task Commits

1. **Task 1: Amend ADR-0029** - `baafdc6e` (docs)
2. **Task 2: Sweep, review, SUMMARY, gates** - no commit: the sweep found no restatement, so no file was fixed

## Decisions for the author

- D-01, question 4: added as the fourth numbered item of Confirmation, with a general form (file, skill, document,
  workflow, script, ADR title) and a code form (module, package, class, function, Gradle task, script). Questions 1 to 3
  keep their numbers and words. The introducing sentence counts four.
- D-02, rule 1 names the name: one sentence added to rule 1, no fifth rule. This is a choice the author may reverse,
  leaving the name rule to question 4 alone.
- D-03, whole artifact: one sentence in Confirmation says that the agent asks all four questions about the whole
  artifact, not only about its diff. The triggers in `.claude/CLAUDE.md` and `AGENTS.md` stay unchanged, so the rule has
  one owner. This is the choice to keep the triggers unchanged.
- D-04, Found violations: the list of judgment questions gains the name, and a third paragraph records the amendment of
  2026-12-19 (second audit, four questions, one todo per violating artifact, no date, replaces the "no separate audit"
  statement for that audit). No audit ran and no todo was opened.
- D-05, update note and front matter: the note of quick task 261219-syb sits after the 261219-bp9 note and before the
  revisit bullet, a third `decision-makers` entry was added, and `date` stays 2026-12-19, which is also the execution
  day. The 261219-bp9 note is unchanged.
- D-06, citation sweep: found no restatement, fixed none (see below).

## Citation sweep

Purpose search: 16 hit lines. Thirteen are use hits (ADR update notes that moved a decision "so that each ADR has one
reason to change", ADR-0003, 0007, 0009, 0013, 0014, 0022, 0030, 0031, 0036, 0037, 0039, 0040, 0041), two are a use
for one case with its reason (ADR-0043 on `orchestrate-gsd`) and one is a citation (ADR-0048, rule 1). None restates.

Owner search: 23 hit lines. Citations or uses: ADR-0001, 0003, 0004, 0006, 0026, 0034, 0043, 0048, `docs/tooling.md` line
446, ADR-0014 line 252. History rows: `.planning/STATE.md` lines 471 and 476. Other sense: the "single source of truth"
of versions in `.claude/CLAUDE.md`, `.planning/codebase/STACK.md` and `.planning/PROJECT.md` (INFRA-09), "never copied"
of ADR-0004 line 119, a plugin in `docs/tooling.md` line 722, "one owner" of Renovate in ADR-0018 line 308, and the
Konsist owner in `PackageCycleArchitectureTest.kt` line 25. The skills `codebase-map-citations` and
`upstream-contribution` say that they cite or restate no rule of another owner, which is a use of rule 2 for their own
case. None restates.

Links search: 19 hit lines. Check facts (`link-cycles` in `scripts/lint.sh`, `scripts/test-lint.sh`, `docs/tooling.md`,
`PackageCycleArchitectureTest.kt`, `SliceArchitectureTest.kt`, with their own owners in ADR-0026 and ADR-0029) and uses
(`.claude/CLAUDE.md` and `.planning/codebase/ARCHITECTURE.md` "Circular imports", ADR-0048 lines 105 and 124). One hit is
vendored: `config/json-schemas/claude-code-settings.json` line 654, upstream text outside the scope of ADR-0029, listed
and not fixed. None restates.

Name search: 3 hit lines. All are other senses: the file name check of `AdrCheck.kt` and its functional test, and a
sentence of the KDoc of `UuidGeneratorIdentifierFactory.kt` about a name. None restates.

Words search: 23 hit lines. Citations: `.claude/CLAUDE.md`, `AGENTS.md`, `.claude/skills/independent-reviews/SKILL.md`,
`.claude/skills/reconcile-knowledge/SKILL.md`, ADR-0004, ADR-0043, ADR-0048, `docs/templates/adr.md`,
`docs/templates/doc-page.md`, `docs/tooling.md`, plus ADR-0018 line 244 and ADR-0035 line 376, which cite ADR-0029 for
another purpose. History rows: `.planning/STATE.md` lines 406, 477 and 478. Other sense: "Documentation coupling" in
`.planning/codebase/ARCHITECTURE.md` line 321, and a comment in `scripts/lint.sh` line 602 that cites ADR-0029. None
restates.

The ten citing passages, each read in its paragraph, cite ADR-0029, count no questions and stay true with four questions
asked about the whole artifact:

- `.claude/CLAUDE.md`, Working Rule "Coupling and cohesion": cites ADR-0029, no count. Stays true.
- `AGENTS.md`: sends Codex to the questions in Confirmation for each artifact that the work creates or changes, no count.
  Stays true, because the artifact is named and the questions are asked about it.
- `.claude/skills/independent-reviews/SKILL.md`, Fact pass: the fact pass gets the text or the diff but verifies with
  probes in the repository, so it can answer about the whole artifact. Stays true.
- `.claude/skills/reconcile-knowledge/SKILL.md`, Adding a project skill, step 5: cites the review question for the new
  skill, no count. Stays true.
- ADR-0004: the `AGENTS.md` bullet and the update note cite ADR-0029, no count. Stays true.
- ADR-0043, Confirmation: "the review question of ADR-0029". Stays true.
- ADR-0048, Confirmation: cites ADR-0029 for judgment decisions. Stays true.
- `docs/templates/adr.md` and `docs/templates/doc-page.md`: "Answer the review question in the Confirmation section of
  ADR-0029". Stays true.
- `docs/tooling.md`, Reviews: "the review questions in the Confirmation section of ADR-0029". Stays true.

Question texts outside ADR-0029 (`copied from no owner`, `copied by no other artifact`, `pointing back to a user`,
`only mentioning another artifact`): none. A count of the questions outside ADR-0029 occurs only in ADR-0005, 0009,
0012 and 0014, which count questions of their own context.

Fixed: none.

## ADR-0029 review

Purpose of the record in one sentence: ADR-0029 decides how every repository artifact, program code included, keeps one
purpose and one-way dependencies, and how a violation is caught when the artifact is created.

1. One purpose, one reason to change: yes. The record holds the rules, the link check, the code checks, the policy for
   violations and the review question as parts of one decision, as its Decision Outcome says.
2. Every rule written only here and copied by no other artifact: yes. The sweep above found no copy and no count.
3. Links point to owners of something the record uses, none back: yes. It is a record, so its links cite reasons, and
   `link-cycles` reads none out of it.
4. The name states the one purpose: yes. The title "Low coupling and high cohesion for every repository artifact"
   states the purpose of the record.

Observation, not a finding and not fixed: the sentence in Decision Outcome that leaves "what a check cannot judge (one
purpose, one owner, copies)" to the question does not list the name. It stays true, and the author may want to add it
when the audit of the next task reads the record. No verdict is given on whether a text is clear: the author alone
confirms that (ADR-0044).

## Notes for the orchestrator

- `.planning/STATE.md` quick-task row to add: `261219-syb | Amend ADR-0029 with a naming question and whole-artifact
  review | 2026-12-19 | baafdc6e | .planning/quick/261219-syb-amend-adr-0029-with-a-naming-question-an/`.
- Governed paths: `governance/governed-paths.txt` lists none of the changed files, which are only
  `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` and this quick task's PLAN and SUMMARY, so the
  pull request needs no `governance-approved` label.
- The author reads rule 1, question 4, the whole-artifact sentence, the amendment of Found violations and the update
  note for clarity (ADR-0044), and confirms or reverses D-02, D-03 and D-06.
- The audit of the existing artifacts against all four questions is the next task. The name of the skill
  `verify-touched-modules` is its first finding. It is not renamed here.
- The orchestrator's planner and reviewer briefs should cite the Confirmation section of ADR-0029 instead of pasting the
  questions, so no brief carries an old count. This quick task did not touch GSD agent files.
- Checkpoints raised by the sweep: none. Findings of the ADR-0029 review outside the text this item wrote: none.
- Qodana did not run: no Kotlin or Gradle source changed.

## Deviations from Plan

None - plan executed exactly as written.

## Verification

- `mise x -- ./gradlew spotlessApply --console=plain` before commit `baafdc6e`: BUILD SUCCESSFUL, no change to the file.
- Task 1 verify block (counts of questions, name clause, four rules, found violations, update note, front matter, the
  `date` line): every output matched its EXPECT on the content of `baafdc6e`.
- `mise x -- ./gradlew spotlessCheck checkAdrs --console=plain` on `baafdc6e`: BUILD SUCCESSFUL.
- `mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script claude-md link-cycles` on `baafdc6e`: 7 steps,
  7 passed, 0 failed (vale 0 errors, claude-md 7 sections equal, link-cycles 126 dependencies, no cycle).
- Citation sweep, five searches on `baafdc6e`: 16, 23, 19, 3 and 23 hit lines, 84 lines, none a restatement.
- `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest
  --console=plain` on `baafdc6e`: BUILD SUCCESSFUL.
- Full `mise x -- scripts/lint.sh` on `baafdc6e` with this SUMMARY untracked: lint summary 14 steps, 14 passed, 0
  failed, 0 skipped, 0 partial (shell-tests 70 passed, 0 failed).
- Task 2 verify block (SUMMARY sections and keywords, five labelled searches, 10 files citing the questions, no copied
  question text, 4 count hits in ADR-0005, 0009, 0012 and 0014, no citing artifact changed, no undeclared file changed):
  every output matched its EXPECT.
