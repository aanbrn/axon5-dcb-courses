---
phase: quick-261231-qfl
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - .claude/skills/orchestrate-gsd/SKILL.md
autonomous: true
requirements: [DOC-03]

estimate:
  tokens: 6000
  raw_tokens: 12000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "Question 5 of ADR-0029 says that for code the answer is written down, one line for each new class, each new field that holds state and each new helper, and that the line says who nearby already does the same and why this is not their job"
    - "It says who gives the lines and where: the writer of the code in the summary of the work, the reviewer in the report, and a review without them is incomplete"
    - "Question 5 still reads as a yes-or-no question whose answer needs facts, and the other questions and rules of the ADR are unchanged"
    - "A dated note gives the reason, and says that the agent proposed the rule and the author approved it"
    - "An executor that writes code is sent to the Confirmation section of ADR-0029 by its dispatch, as the checking agents already are"
    - "No other artifact copies the rule or contradicts it"
    - "spotlessCheck, checkAdrs, the architecture suites and the lint pass"
  artifacts:
    - path: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      provides: "The rule in question 5 of Confirmation, and the update note with its reason"
      contains: "new field that holds state"
    - path: ".claude/skills/orchestrate-gsd/SKILL.md"
      provides: "The sentence of the executor dispatch that sends to the section Confirmation"
      contains: "before its first edit"
  key_links:
    - from: ".claude/skills/orchestrate-gsd/SKILL.md"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "the bullet names the section and question 5 and does not say what a line holds"
      pattern: "answers of question 5"
---

<objective>
For program code, question 5 of ADR-0029 is answered in writing, so a class, a cache or a helper that duplicates its
neighbour is noticed by the one who writes it, and at the latest by the one who reviews it.

Purpose: in AxonIQ/AxonFramework#5387 a resolver got a second cache beside the one of its base class. Question 5 was in
the brief of the reviews, one of them reported "no additional placement or ownership issue" without a word on the cache,
and the maintainer raised it on 2026-12-31.
Output: two sentences in question 5, an update note, and one bullet in the skill that briefs the executors.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@.claude/skills/orchestrate-gsd/SKILL.md
</context>

<planning_decisions>

**Owner.** ADR-0029 owns the review questions, "written only here". The rule stands in question 5 alone. The skill
`orchestrate-gsd` owns what the dispatch of an executor says, and it only sends to the question.

**The new sentences fit the old ones.** The question stays a yes-or-no question. The sentence before says that the
answer needs facts, and the new ones say in which form code gives them. A missing fact makes the answer "no", and
missing lines make a review incomplete, so neither rule replaces the other.

**One consumer needs a sentence, because the rule would not reach the executors.** The Working Rule "Coupling and
cohesion" of `.claude/CLAUDE.md` names the ADR to every agent. The session logs of the agents that ran from 2026-12-28
to 2026-12-31 show what that achieves:

| Agent            | Opened ADR-0029 | What sends the agent there                                    |
| ---------------- | --------------- | ------------------------------------------------------------- |
| gsd-verifier     | 48 of 48        | its brief, as "Briefs of checking agents" of the skill asks   |
| gsd-plan-checker | 41 of 47        | the same                                                      |
| gsd-planner      | 44 of 49        | in most cases its prompt                                      |
| gsd-executor     | 13 of 51        | the Working Rule alone, in most cases                         |

The counts are approximate, because they depend on how the logs are searched. The plan checker of this task counted
again: 10 of 49 executors opened the ADR and 39 never did, and 45 of 45 verifiers opened it. Both counts say the same,
most executors never opened it and every verifier did, so the bullet of the skill gives no numbers.

The counts cover every task of these days, those without code included. An executor that does not open the ADR cannot
know that it has to write the lines, and the verifier would ask for them only after the code is written. A brief is
what works, so the bullet goes into "Executor dispatch context", beside the other reminders for that prompt.

**The other consumers need no edit.** Each one cites the section or the question and says nothing about the form of an
answer:

| Consumer                                                       | What it says                                                             |
| -------------------------------------------------------------- | ------------------------------------------------------------------------ |
| `.claude/CLAUDE.md`, "Coupling and cohesion"                   | every agent applies the review questions of ADR-0029                     |
| `AGENTS.md`                                                    | Codex answers the questions of the section Confirmation in every review  |
| `independent-reviews`, "Fact pass" and "Codex second opinion"  | the brief asks for answers about each whole artifact                     |
| `orchestrate-gsd`, "Briefs of checking agents"                 | the brief names the section and copies no question                       |
| `upstream-contribution`, "Before drafting"                     | question 5 is answered before the first line and kept for the approval   |
| `verify-before-commit`, "Report"                               | the commands in the SUMMARY; the review questions are not its subject    |
| `docs/templates/`, `.github/`, `.planning/codebase/`           | no text about the review questions                                       |

**Facts of the note, checked on 2026-12-31.**

- The remark of the maintainer: https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5107596327. It asks how the
  form of the cache came about and says that the base class was expected to own it.
- The comment in the sketch, on the public branch `probe/5387-minimal-fix`, line 46 of
  `AnnotationBasedKotlinTagResolver.kt`: "keyed by Member, so it pins payload classes; move into the core ClassValue if
  the hook ships".
- The published head of that day, `88e376f211`, still holds the second cache. The change that removes it was not pushed
  yet, so the note does not say that the cache moved.

**No test and no script.** Whether a neighbour already does the same is a judgment, and the ADR keeps judgments in its
review questions.

**Not governed.** `governance/governed-paths.txt` lists neither file, so no prompt and no label.

**Tested in a scratch copy of 76511fb3**, with the patch below: the lint steps `typos`, `vale` (no finding in the ADR),
`editorconfig`, `latin-script`, `claude-md-citations`, `link-cycles` and `skill-mapping` pass, and Prettier accepts the
ADR. The Gradle checks run in Task 1. No Qodana run: no Kotlin or Gradle file changes. No unmerged branch changes the
ADR.

**GSD detectors of plan:pre.** API coverage: `detected: false` on this plan. Assumption delta: skipped,
`phase_unresolved`, because a quick task has no section in the roadmap. Schema gate: no schema file. Security: the
threat model below.
</planning_decisions>

<tasks>

<task type="tracer">
  <name>Task 1: Ask for a written answer to question 5 for code, and send the executors to it</name>
  <files>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, .claude/skills/orchestrate-gsd/SKILL.md</files>
  <read_first>
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, the front matter, Confirmation and More Information
    - .claude/skills/orchestrate-gsd/SKILL.md, "Briefs of checking agents" and "Executor dispatch context"
  </read_first>
  <action>
1. Change the ADR exactly as the section patch_adr below shows: the date and one entry in the front matter, the new text
   at the end of question 5, and the update note before the bullet that starts with "Revisit when an artifact kind".
2. Add the bullet of the section patch_skill below at the end of "Executor dispatch context" in
   `.claude/skills/orchestrate-gsd/SKILL.md`.
3. Read question 5, the paragraph that introduces the questions and the note as a whole, then each consumer of the table
   in planning_decisions, and write into the SUMMARY whether one of them copies the rule or contradicts it.
4. Commit both files as one commit, with the message
   `docs(adr): ask for a written answer on the place of new code (quick task 261231-qfl)`. Leave `.planning/STATE.md` to
   the orchestrator.
  </action>
  <verify>
    <automated>test "$(git grep -lE 'new field that holds state' -- . ':!.planning')" = docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md # the rule stands in one file outside the planning history [HEAD=absent EXPECT==present]</automated>
    <automated>awk '/^```diff$/{f=1;next} /^```$/{f=0} f' .planning/quick/261231-qfl-question-5-of-adr-0029-asks-for-a-writte/261231-qfl-PLAN.md | git apply --reverse --check # both texts stand word for word as the two patches of this plan give them; fails at 76511fb3</automated>
    <automated>test "$(git diff --shortstat 76511fb3 -- docs .claude)" = ' 2 files changed, 16 insertions(+), 2 deletions(-)' # nothing else changed; the two deletions are the date and the last line of question 5</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh typos vale editorconfig latin-script claude-md claude-md-citations link-cycles link-anchors eol # eol needs the clean tree after the commit</automated>
  </verify>
  <done>Question 5 asks for the written lines and names both who gives them, the note gives the reason and the
  attribution, the dispatch of an executor sends to the section, no other artifact copies or contradicts the rule, and
  every command above ends with 0 on the commit.</done>
</task>

</tasks>

<patch_adr>

```diff
--- a/docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
+++ b/docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-28"
+date: "2026-12-31"
 decision-makers:
   [
     "repository author (quick task 261214-ssv, 2026-12-14)",
@@ -9,6 +9,7 @@ decision-makers:
     "repository author (decision of 2026-12-20 on the grouping of the second audit)",
     "repository author (decision of 2026-12-21 on skills citing .claude/CLAUDE.md, quick task 261221-nx7)",
     "repository author (decision of 2026-12-28 on the place of a change, quick task 261228-atk)",
+    "repository author (agreement of 2026-12-31 to written answers on the place of new code, quick task 261231-qfl)",
   ]
 ---
 
@@ -309,7 +310,10 @@ Four checks and one review question:
   5. Does the artifact stand in the place where it belongs, and does each of its parts, be it code, a test or a text?
      For what the change adds or moves, answer with facts: which places were compared, who passes through each of them
      (the callers of a function, the runs of a test suite, the readers of a page), where the neighbours stand, and where
-     the project put similar things before. Without these facts the answer is "no".
+     the project put similar things before. Without these facts the answer is "no". For code, the answer is written
+     down, one line for each new class, each new field that holds state (a cache above all) and each new helper: who
+     nearby already does the same, and why this is not their job. The one who writes the code gives the lines in the
+     summary of the work, the one who reviews it gives them in the report, and a review without them is incomplete.
 
 A "no" is a finding. It is never a verdict on whether a text is clear, which the author alone decides.
 
@@ -427,6 +431,12 @@ A "no" is a finding. It is never a verdict on whether a text is clear, which the
   they test is in `detekt-core` (UP-0035). The reviews asked for the place of a documentation text only, and the author
   asked about the tests the next day. The question wants facts, because an agent that chose a place finds it right. No
   decision of the link check or of the code checks changed.
+- Updated on 2026-12-31 (quick task 261231-qfl): the agent proposed that the answer to question 5 is written down for
+  program code, and the author approved it. The reason: in AxonIQ/AxonFramework#5387 (UP-0004) the Kotlin tag resolver
+  had a cache of its own beside the cache of its base class, although a comment in the sketch that it was built from
+  said to move that cache into the base class. The reviews had question 5 in their brief and checked that the cache is
+  thread-safe and lets classes unload, but none asked whether it belongs there, until the maintainer did on 2026-12-31.
+  An answer given only in the mind is easily "yes", while a written one shows a weak reason.
 - Revisit when an artifact kind appears that the three link forms cannot see, or when a record class entry stops being
   a citation-only file. Revisit the code check when Kotlin code names a declaration of another package by its full name
   instead of an import, when Konsist gains a cycle assertion of its own, or when a second JVM language joins the
```

</patch_adr>

<patch_skill>

```diff
--- a/.claude/skills/orchestrate-gsd/SKILL.md
+++ b/.claude/skills/orchestrate-gsd/SKILL.md
@@ -213,6 +213,10 @@ milestone is to run at the same time as the current one.
   the enum in `.claude/gsd-core/templates/summary.md`, one value per entry: a `componentTest` run is `integration`, a
   grep or any other command is `other`. Reason: the phase 3 UAT, where the kinds `command`, `component` and
   `integration, command` sent tests 4 to 16 to a human pass despite passing evidence.
+- When a plan creates or changes program code, the prompt tells the executor to read the Confirmation section of
+  `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` before its first edit and to give the written
+  answers of question 5 in the SUMMARY. Reason: quick task 261231-qfl, where most executors of 2026-12-28 to 2026-12-31
+  never opened that ADR, while every verifier, whose brief names the section, did.
 
 ## Executor worktrees
 
```

</patch_skill>

## Steps of the orchestrator

1. Show the author the final text of question 5, the note and the bullet of the skill before the merge. The author
   approved the proposed rule on 2026-12-31. Its exact English wording, the note and the skill bullet still await the
   author.
2. Run the full `mise x -- scripts/lint.sh` once after the last commit and before the push, as verify-before-commit says.

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| ADR and skill text -> every agent of this repository | Agents follow these texts as instructions |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261231-qfl-01 | Tampering | Another question or rule of the ADR changes unseen in the same edit | low | mitigate | The second and third verify commands of Task 1 fail when the texts differ from the patches or anything else changed |
| T-261231-qfl-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- Every verify command of Task 1 ends with 0 on the commit.
- The SUMMARY holds the reading of question 5 as a whole and of each consumer.
</verification>

<success_criteria>
- Who writes or reviews code finds in question 5 what to write down, for what and where.
- The rule stands in one place, and both the writers and the reviewers are sent there.
</success_criteria>

<output>
Create `.planning/quick/261231-qfl-question-5-of-adr-0029-asks-for-a-writte/261231-qfl-SUMMARY.md` when done.
</output>
