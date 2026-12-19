---
phase: quick-261219-syb
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - .planning/quick/261219-syb-amend-adr-0029-with-a-naming-question-an/261219-syb-SUMMARY.md
  # Conditional (mutable scope): each file that the live sweep of Task 2 finds restating the review questions, named in
  # the SUMMARY as a "- Fixed:" line. None at planning time (HEAD ad7ea366).
autonomous: true
# DOC-03 (ADRs record every significant decision): the plan records the author's decision of 2026-12-19 in ADR-0029.
requirements: [DOC-03]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "The review question in the Confirmation section of ADR-0029 has four yes-or-no questions. The fourth asks whether the artifact's name states its one purpose, for a file, a skill, a document, a workflow, a script and the title of an ADR, and in its code form whether the name of each module, package, class, function, Gradle task and script states its one responsibility. Rule 1 says that the name states the purpose, and the section still has four rules (D-01, D-02)"
    - "Confirmation says plainly that every agent asks all four questions about the whole artifact it creates, changes or reviews, not only about its diff (D-03)"
    - "Found violations keeps the first audit as written and records the author's amendment of 2026-12-19: the existing artifacts, program code included, are audited once more against all four questions, this replaces for that audit the earlier statement that the existing code gets no separate audit, and each violating artifact gets one todo. This task runs no audit and opens no todo (D-04)"
    - "A dated update note under More Information gives the reason: the name of the skill verify-touched-modules does not say that its responsibility is to verify a change before it is committed, the skill passed questions 1 to 3, and an agent that changed an artifact asked the questions about its diff only. `decision-makers` names the author's decision recorded by quick task 261219-syb, `date` is the execution day, and the earlier note of 261219-bp9 stays as written (D-05)"
    - "The questions are written only in ADR-0029. A sweep of the tracked scope outside the planning history, by the topic of each question (one purpose, one owner, one-way links, the name) and by the words of the questions, finds every passage that restates them, and each one now cites the Confirmation section of ADR-0029 instead, or waits at a checkpoint when its fix needs a decision. At planning time the sweep finds none: the ten artifacts that cite the questions still cite ADR-0029, none states how many questions there are, and none of them changed (D-06)"
    - "checkAdrs, spotlessCheck, both architecture suites and the full `scripts/lint.sh`, link-cycles and claude-md included, pass on the final commit, and only ADR-0029, the PLAN and SUMMARY of this quick task and the files that the SUMMARY lists as fixed changed"
  artifacts:
    - path: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      provides: "The one owner of the four review questions, of how far an agent asks them, and of the second audit of the existing artifacts"
      contains: "261219-syb"
    - path: ".planning/quick/261219-syb-amend-adr-0029-with-a-naming-question-an/261219-syb-SUMMARY.md"
      provides: "The ADR-0029 review of the amended record, the result of the citation sweep and the evidence of every gate"
      contains: "## Citation sweep"
  key_links:
    - from: ".claude/CLAUDE.md"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "the hand-written Working Rule 'Coupling and cohesion', which brings every Claude agent to the review questions (unchanged)"
    - from: "AGENTS.md"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "the code span path that sends Codex to the questions in the Confirmation section in every review (unchanged)"
    - from: ".claude/skills/reconcile-knowledge/SKILL.md"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "step 5 of 'Adding a project skill', the review question answered before a new skill, and so its name, is committed (unchanged)"
    - from: "docs/templates/adr.md"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "the template comment that has every new ADR answer the review question, so a new ADR title meets question 4 (unchanged)"
---

<objective>
Make the review question of ADR-0029 catch what it misses today. Two misses showed up together. The project skill
`verify-touched-modules` verifies a change before it is committed, but its name speaks of touched modules, and it passed
all three questions, because none of them asks about a name. And an agent that changed an artifact asked the questions
about its diff only, so a name that no diff touched was never questioned.

This plan:

1. amends ADR-0029, the one owner of the questions: a fourth question on the name with its form for program code, rule 1
   naming the name, the statement that every agent asks all four questions about the whole artifact and not only about
   its diff, the author's amendment of Found violations that audits the existing artifacts once more, and a dated update
   note with the reason (tracer, end to end: the owner changes, and the triggers that already cite it bring every agent
   to the new text);
2. sweeps the tracked scope outside the planning history by the topic of each question and by their words, makes every
   passage that restates the questions cite ADR-0029 instead (none at planning time), applies the four questions to the
   whole amended ADR, writes the SUMMARY and runs every gate.

The audit itself is the next task and is not part of this plan.

Purpose: a misleading name becomes a finding in every kind of work, and the existing artifacts get one pass against the
complete set of questions. Output: the amended ADR-0029 and the SUMMARY.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/templates/adr.md

## Owners of the rules this plan touches (ADR-0029 applied to the plan)

| Rule or fact | Owner | What this plan does there |
|---|---|---|
| One purpose per artifact, and now that its name states it | ADR-0029, The four rules, rule 1 | Name clause added (Task 1, D-02) |
| The review question: its four questions, who asks them, when and about how much of an artifact | ADR-0029, Confirmation | Question 4, the count, the whole-artifact sentence (Task 1, D-01, D-03) |
| The policy for violations that already exist, and the audits | ADR-0029, Found violations | Dated amendment (Task 1, D-04) |
| The reason for an amendment of ADR-0029 | ADR-0029, More Information | Update note (Task 1, D-05) |
| Every Claude agent meets the questions | Hand-written Working Rule "Coupling and cohesion" of `.claude/CLAUDE.md` | Unchanged, cites ADR-0029 (D-06) |
| Codex meets the questions; why `AGENTS.md` carries the pointer | `AGENTS.md`; ADR-0004 | Unchanged, cite ADR-0029 (D-06) |
| Review duties that use the questions | Skills `independent-reviews` and `reconcile-knowledge`, ADR-0043 and ADR-0048 (Confirmation), `docs/templates/adr.md`, `docs/templates/doc-page.md`, `docs/tooling.md` (Reviews) | Unchanged, cite ADR-0029 (D-06) |
| The form of names (Kotlin files and classes, tests, packages, golden files, shell tests; Gradle project names; workflow and job names; the steps for naming a new skill) | `.planning/codebase/CONVENTIONS.md` (Naming Patterns); ADR-0009; ADR-0047; `reconcile-knowledge` (Adding a project skill) | Unchanged. Question 4 asks whether a name states the purpose, not which form it takes, so it copies none of them |
| ADR front matter, `date` with an update note, structure | `checkAdrs` (`AdrCheck.kt`); `docs/templates/adr.md` | Followed |
| Clarity of a text | ADR-0044: the author alone confirms it | The author reads the amended sections |
| Generated sections of `.claude/CLAUDE.md` | ADR-0028 (`generate-claude-md`) | Not touched; the claude-md lint step confirms |
| How to write a text people read | `writing-for-readers` | Invoked before drafting |
| What to verify and how to report it | `verify-touched-modules` | Followed (its name is a finding for the next task, not for this one) |

No planned file is a governed path: `governance/governed-paths.txt` lists none of `docs/adr/`, `.claude/CLAUDE.md`,
`AGENTS.md`, `.claude/skills/`, `docs/templates/` or `docs/tooling.md`, and its comments name `docs/adr/**` as data that
`checkAdrs` reads. The pull request therefore needs no `governance-approved` label.

## Decisions (made by the planner for this quick task; the author approves them at the end)

- D-01: Question 4. Append it as the fourth numbered item of the review question in Confirmation, after question 3, in
  the form of questions 1 to 3: the question for every artifact, then "For code:" with the code form. General form: the
  name of a file, a skill, a document, a workflow or a script, and the title of an ADR. Code form: the name of each
  module, package, class, function, Gradle task and script states its one responsibility. Questions 1 to 3 keep their
  numbers and words. The sentence that introduces the questions counts four instead of three. The other counts in the
  ADR stay, because they count other things: "Three checks and one review question" (still one review question, now
  of four parts), "Three gaps stood in the way" in Context, and "Three checks cover it" in "What checks program code".
- D-02: Rule 1 names the name. Questions 1 to 3 each ask about a rule of "The four rules", so a question with no rule
  behind it would leave a reader of that section without it. Rule 1 gets one more sentence, that the artifact's name
  states that purpose, because a reader often meets the name alone, in a list of skills, files or tasks. No fifth rule:
  the name belongs to the one purpose of rule 1, and the count "four rules" in Decision Outcome stays true. The author
  may reverse this, leaving the rule to the question alone.
- D-03: Whole artifact. Confirmation, the owner of who asks the questions and when, gets one sentence after the list of
  occasions: the agent asks all four questions about the whole artifact, not only about its diff, because a name or a
  purpose that a change leaves alone can still be wrong. The Working Rule of `.claude/CLAUDE.md` and `AGENTS.md` stay as
  they are: both cite ADR-0029, and copying "whole artifact" into them would give the rule a second owner (rule 2).
- D-04: Found violations. Its first paragraph stays as it is. In the second paragraph, the list of the questions that
  need judgment gains the name (one responsibility, a name that states it, and one owner per piece of knowledge); the
  rest of that paragraph, its statement that the existing code gets no separate audit included, stays as written. A
  third paragraph records the amendment: decided by the author on 2026-12-19, the existing artifacts, program code
  included, are audited once more against all four questions of Confirmation; for that audit it replaces the statement
  of the second paragraph; each violating artifact gets one todo that groups all its violations, as the first paragraph
  says; the reason is in the update note of quick task 261219-syb under More Information. No date for fixing the
  todos and no other rule of the audit is added, because the author decided none. This task runs no audit and opens no
  todo.
- D-05: Update note and front matter, in the form of the 261219-bp9 note. Under More Information, after the note of
  quick task 261219-bp9 and before the revisit bullet, one bullet "Updated on <execution day> (recorded by quick task
  261219-syb, on the decision of the author): ...". It says what changed (question 4, the name in rule 1, the whole
  artifact, the second audit) and why: the name of the project skill `verify-touched-modules` says that it verifies the
  touched modules, while its responsibility is to verify a change before it is committed; it passed questions 1 to 3,
  which ask about purpose, owners and links and not about a name; and an agent that changed an artifact asked the
  questions about its diff only, so a name that no diff touched was never questioned. It ends with "No decision of the
  link check or of the code checks changed." The note names no other reasons for the questions it passed, because
  nobody has checked them one by one. `decision-makers` gains a third entry, "repository author (decision of 2026-12-19
  on the naming question and a second audit, recorded by quick task 261219-syb)", and `date` becomes the execution day,
  as `docs/templates/adr.md` says that an update note and a new date go together. The note of 261219-bp9, which speaks
  of "the code form of the three review questions", stays as written: it records what changed that day.
- D-06: Citation sweep, found and fixed in this task.
  - Scope: every tracked file except the planning history of ADR-0029's record class (`.planning/phases/`,
    `.planning/quick/`, `.planning/todos/`, `.planning/debug/`, `.planning/spikes/`, `.planning/seeds/`,
    `.planning/research/`, `.planning/notes/`, `.planning/RETROSPECTIVE.md`, `.planning/knowledge-reconciliation.md`,
    the milestone audits), `.planning/quick-batches/`, `.planning/milestones/`, `docs/upstream/` and ADR-0029 itself.
    Those stay as written history. The ADRs, skills, docs, templates, scripts, sources and the hand-written part of
    `.claude/CLAUDE.md` are in scope.
  - Searches: one per question topic and one for the words of the questions, each a fixed-string search, listed in
    Task 2, step 1. They find a restatement written in other words than the questions, which a search for the question
    texts alone misses.
  - Restatement: a passage that tells an agent or a reviewer to check one or more of the four properties (one purpose
    and one reason to change, one owner and no copy, links and dependencies that point one way, a name that states the
    purpose) as its own checklist or rule, without naming ADR-0029 as the owner. Not a restatement: a citation of
    ADR-0029 or of one of its rules, even with a short gloss of which rule; a use of a rule for one case with its reason,
    such as an ADR update note that moved a decision "so that each ADR has one reason to change (ADR-0029)"; a fact of
    a check that owns its own rule (`link-cycles`, `PackageCycleArchitectureTest`, `SliceArchitectureTest` with
    ADR-0026); a history row; another sense of the words (a licence copy, a one-way persisted value).
  - Fix in this task: replace the restatement with a citation of the Confirmation section of ADR-0029 that states no
    count of the questions, and list the file in the SUMMARY as a "- Fixed:" line. An ADR fixed this way also gets an
    update note in its own form ("no decision changed") and the execution day as `date`. A Kotlin or Gradle source fixed
    this way also runs the checks of its module and the Qodana gate (`verify-touched-modules`).
  - Checkpoint instead, because the fix needs a decision: a governed path (`governance/governed-paths.txt`, for example
    `.github/**` or `scripts/lint.sh`), a generated section of `.claude/CLAUDE.md` or its source (a skill's
    `description`, `.planning/PROJECT.md`, `.planning/codebase/*.md`), and `.planning/REQUIREMENTS.md`, whose
    requirements the author approved. Vendored copies (the DCB and Kotlin backend skills, the Google style of Vale, the
    settings schema) are upstream text outside the scope of ADR-0029 and are listed, not fixed.
  - Planning measurement: the five searches return 84 hit lines in 43 files, and none restates the questions. Ten
    artifacts cite them, all through ADR-0029: `.claude/CLAUDE.md` (Working Rule "Coupling and cohesion"), `AGENTS.md`,
    `.claude/skills/independent-reviews/SKILL.md` (Fact pass), `.claude/skills/reconcile-knowledge/SKILL.md` (Adding a
    project skill, step 5), ADR-0004 (the Codex decision and its update note), ADR-0043 (Confirmation), ADR-0048
    (Confirmation), `docs/templates/adr.md`, `docs/templates/doc-page.md` and `docs/tooling.md` (Reviews). None counts
    the questions, and every sentence stays true with four: the fact pass of `independent-reviews` gets "the text or
    the diff" as its input but verifies with probes in the repository, so it can answer about the whole artifact.
  - Outside the tracked scope: the planner and reviewer briefs are the orchestrator's prompts for each run, and the GSD
    agents are installed files outside the scope of ADR-0029; the SUMMARY tells the orchestrator to cite the
    Confirmation section in its briefs instead of pasting the questions. The skill `verify-touched-modules` keeps its
    name here: renaming it is a finding of the audit of the next task.

## Facts measured at planning time (HEAD ad7ea366, 2026-12-19)

- ADR-0029 has 347 lines. Front matter: `date: "2026-12-19"` and a multi-line `decision-makers` list with two entries.
  Rule 1 is lines 95-96 and holds no word "name". Confirmation runs from its heading at line 233 to line 256, before
  "Pros and Cons of the Options" at line 257; it has three numbered questions, indented two spaces, with continuation
  lines indented five; the introducing sentence wraps over lines 245-246 and counts three; the word "diff" does not
  occur in the section. Found violations runs from its heading at line 208 to line 217, before Consequences at line
  218; it has two paragraphs, the second ending "with no separate audit of the existing code". More Information ends
  with the note of 261219-bp9 (lines 337-342) and the revisit bullet (lines 343-346).
- With the exclusions of D-06, the search for the words "review question" and "yes-or-no" lists exactly the ten files
  of D-06. Phrases of questions 1 to 3 ("copied from no owner", "copied by no other artifact",
  "pointing back to a user", "only mentioning another artifact") occur in no file outside ADR-0029. The phrases "three
  questions" and "four questions" outside ADR-0029 occur only in ADR-0005, ADR-0009, ADR-0012 and ADR-0014, where they
  count questions of their own context.
- Spotless leaves `.planning` and `.claude` out (`build-logic/src/main/kotlin/courses.root.gradle.kts`), and
  `.prettierrc.yaml` sets `proseWrap: preserve`, so Markdown is wrapped by hand at 120 columns. Vale reads `docs/`, so
  it reads ADR-0029. `scripts/lint.sh` accepts step names; its `eol` step skips while tracked files differ from `HEAD`.
- No generated section of `.claude/CLAUDE.md` draws on ADR-0029, so nothing is regenerated.

## Constraints for the executor

- Invoke the `writing-for-readers` skill before drafting any text and follow it. Plain present tense, British spelling,
  "for example" instead of the Latin abbreviation. Wrap by hand at 120 columns.
- The texts cite quick task 261219-syb and the date of the author's decision, never the D-numbers of this plan.
- No suppression, exclusion, baseline, Vale rule change or typos rule change; fix every finding in the text
  (`verify-touched-modules`, section 5).
- If the executor runs in an agent worktree: run each git command on its own, never `git stash`, never force-push.
- Edit no file other than ADR-0029, the SUMMARY and a file that the live sweep of Task 2 finds restating the
  questions and that D-06 lets this task fix; such a file gets its "- Fixed:" line in the SUMMARY. Never edit a
  citing artifact to add the new question or the whole-artifact rule. Rename nothing.
- Commits use plain git with the trailer exactly `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`. Later
  edits are new commits; amend nothing.
</context>

<checkpoint_detectors>
Planner contributions of plan:pre, run at planning time:

- API coverage (`workflow.api_coverage_gate` true): `api-coverage.cjs --json` over the item text returned
  `detected: false`, a real negative and not `skipped`. The item changes one ADR and integrates no external API, so no
  `COVERAGE.md` is written.
- Assumption delta: `workflow.assumption_delta` is unset, so the contribution is inactive. The scan
  `gsd-tools query assumption-delta scan 261219-syb --json` returned `{"skipped": true, "reason": "phase_unresolved"}`,
  because a quick item has no ROADMAP phase section. Read by hand, the item widens the unit the questions are asked
  about from the diff of a change to the whole artifact. Decision: promote, recorded below.
- Schema push detection: `workflow.schema_push_detection` is unset, and no file of any ORM schema pattern is in scope.
  Detected: false, so no push task.
- Security (`security_asvs_level` 1, `security_block_on` high): the threat model below. No threat is high, so none
  blocks; the verify lines of both tasks check the mitigations.
</checkpoint_detectors>

<assumption_delta_decision>
Primary noun: the artifact as a whole, the unit that the review questions are asked about. Decision: promote. The diff
of a change becomes only the occasion that brings an agent to the artifact, not the scope of the questions. Rationale:
asking the questions about the diff alongside the whole artifact as an option would leave a name or a purpose that no
diff touches unquestioned, which is the miss this item closes (D-03).
</assumption_delta_decision>

<tasks>

<task type="tracer">
  <name>Task 1: Amend ADR-0029 with the naming question, the whole artifact, the second audit and the reason</name>
  <files>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md</files>
  <read_first>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (whole), docs/templates/adr.md (the comment on `date`, `decision-makers` and update notes), the writing-for-readers skill, the verify-touched-modules skill (sections 2 and 5), and the Decisions D-01 to D-05 and the Facts of this plan's context</read_first>
  <action>
Prove the item on its thinnest path: the owner of the questions carries the fourth question, says how far an agent
asks them, records the second audit and gives the reason, and the triggers that already cite it bring every agent to
the new text (D-01 to D-05).

1. Invoke the `writing-for-readers` skill. The readers are every agent that the Working Rule of `.claude/CLAUDE.md` or
   `AGENTS.md` sends to this ADR, and the author and contributors who read it.
2. Front matter (D-05): add the third `decision-makers` entry "repository author (decision of 2026-12-19 on the naming
   question and a second audit, recorded by quick task 261219-syb)" in the style of the two entries above it, with a
   trailing comma, and set `date` to the execution day.
3. The four rules (D-02): extend rule 1 with one sentence saying that the artifact's name states that purpose, because a
   reader often meets the name alone, in a list of skills, files or tasks. Rules 2 to 4 stay, and no rule is added.
4. Confirmation (D-01, D-03), the bullet of the review question:
   a. After the sentence that lists when an agent asks it (when it plans, before each commit when it executes, and in
      every review), add one sentence: it asks all four questions about the whole artifact, not only about its diff,
      because a name or a purpose that a change leaves alone can still be wrong. The words "whole artifact" and "diff"
      appear in it.
   b. In the sentence that introduces the questions, change the count from three to four; the rest of that sentence
      stays.
   c. Append question 4 after question 3, indented like questions 1 to 3 (two spaces before "4.", five on each
      continuation line). Words that fit: "Does the artifact's name state its one purpose? This covers the name of a
      file, a skill, a document, a workflow or a script, and the title of an ADR. For code: the name of each module,
      package, class, function, Gradle task and script states its one responsibility."
   d. Questions 1 to 3, the bullets of the three checks, the line "Three checks and one review question" and the
      paragraph on a "no" after the list stay as they are.
5. Found violations (D-04):
   a. The first paragraph stays as it is.
   b. In the second paragraph, the list of the questions that need judgment becomes: one responsibility, a name that
      states it, and one owner per piece of knowledge. Everything else in that paragraph stays, its last clause on the
      existing code included.
   c. Add a third paragraph, the amendment: decided by the author on 2026-12-19, the existing artifacts, program code
      included, are audited once more, against all four questions of Confirmation. For that audit it replaces the
      statement of the paragraph above that the existing code gets no separate audit. Each violating artifact gets one
      todo that groups all its violations, as the first paragraph says. The update of quick task 261219-syb under More
      Information gives the reason. The words "once more" and "four questions" appear in it. Add no date for fixing the
      todos and no other rule of the audit.
6. More Information (D-05): after the bullet of quick task 261219-bp9 and before the revisit bullet, add one bullet,
   "Updated on <execution day> (recorded by quick task 261219-syb, on the decision of the author): ...", with what
   changed (question 4 on the name, rule 1 naming the name, the whole artifact instead of the diff, the second audit in
   Found violations) and why: the name of the project skill `verify-touched-modules` says that it verifies the touched
   modules, while its responsibility is to verify a change before it is committed; it passed questions 1 to 3, which
   ask about purpose, owners and links and not about a name; and an agent that changed an artifact asked the questions
   about its diff only, so a name that no diff touched was never questioned. End it with "No decision of the link check
   or of the code checks changed." Name the skill in a code span; the ADR is a record, so link-cycles reads no link out
   of it. Leave the bullet of 261219-bp9 as written.
7. Change nothing else in the ADR: Context, Decision Drivers, Considered Options, the other sections of Decision
   Outcome, Consequences and Pros and Cons stay.
8. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify block in one bash shell, so that the
   variable of its first line reaches the later lines; compare each output with its EXPECT. Fix every finding in
   the text, never in a rule. Commit the ADR with plain git, the subject
   `docs(261219-syb): add the naming question and a second audit to ADR-0029` and the trailer of the constraints.
  </action>
  <verify>
    <automated>A=docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
awk '/^### Confirmation/{f=1;next} /^#+ /{f=0} f' "$A" | grep -c -E '^  [0-9]\. ' # [HEAD=3 EXPECT==4 @ad7ea366]
awk '/^### Confirmation/{f=1;next} /^#+ /{f=0} f' "$A" | awk '/^  4\. /{s=1} s && /^$/{s=0} s' | tr '\n' ' ' | tr -s ' ' | grep -o -F -e 'name' -e 'Gradle task' -e 'skill' -e 'ADR' | sort -u | wc -l | tr -d ' ' # [HEAD=0 EXPECT==4 @ad7ea366]
awk '/^### Confirmation/{f=1;next} /^#+ /{f=0} f' "$A" | tr '\n' ' ' | tr -s ' ' | grep -o -F 'Four yes-or-no questions' | wc -l | tr -d ' ' # [HEAD=0 EXPECT==1 @ad7ea366]
awk '/^### Confirmation/{f=1;next} /^#+ /{f=0} f' "$A" | tr '\n' ' ' | tr -s ' ' | grep -o -F 'Three yes-or-no questions' | wc -l | tr -d ' ' # [HEAD=1 EXPECT==0 @ad7ea366]
awk '/^### Confirmation/{f=1;next} /^#+ /{f=0} f' "$A" | tr '\n' ' ' | tr -s ' ' | grep -o -i -F 'whole artifact' | wc -l | tr -d ' ' # [HEAD=0 EXPECT>=1 @ad7ea366]
awk '/^### Confirmation/{f=1;next} /^#+ /{f=0} f' "$A" | grep -c -w -i 'diff' # [HEAD=0 EXPECT>=1 @ad7ea366]
awk '/^### The four rules/{f=1;next} /^#+ /{f=0} f' "$A" | awk '/^1\. /{s=1} /^2\. /{s=0} s' | grep -c -i 'name' # [HEAD=0 EXPECT>=1 @ad7ea366]
awk '/^### The four rules/{f=1;next} /^#+ /{f=0} f' "$A" | grep -c -E '^[0-9]\. ' # [HEAD=4 EXPECT==4 @ad7ea366 GUARD MUTATION: a fifth rule instead of the name sentence in rule 1]
awk '/^### Found violations/{f=1;next} /^#+ /{f=0} f' "$A" | tr '\n' ' ' | tr -s ' ' | grep -o -F 'once more' | wc -l | tr -d ' ' # [HEAD=0 EXPECT==1 @ad7ea366]
awk '/^### Found violations/{f=1;next} /^#+ /{f=0} f' "$A" | tr '\n' ' ' | tr -s ' ' | grep -o -F 'four questions' | wc -l | tr -d ' ' # [HEAD=0 EXPECT>=1 @ad7ea366]
awk '/^### Found violations/{f=1;next} /^#+ /{f=0} f' "$A" | grep -o -F '2026-12-19' | wc -l | tr -d ' ' # [HEAD=1 EXPECT>=2 @ad7ea366]
awk '/^### Found violations/{f=1;next} /^#+ /{f=0} f' "$A" | tr '\n' ' ' | tr -s ' ' | grep -o -F 'with no separate audit of the existing code' | wc -l | tr -d ' ' # [HEAD=1 EXPECT==1 @ad7ea366 GUARD MUTATION: delete the first-audit statement instead of amending it]
awk '/^## More Information/{f=1;next} /^## /{f=0} f' "$A" | grep -c '261219-syb' # [HEAD=0 EXPECT==1 @ad7ea366]
awk '/^## More Information/{f=1;next} /^## /{f=0} f' "$A" | grep -c -F 'verify-touched-modules' # [HEAD=0 EXPECT==1 @ad7ea366]
tr '\n' ' ' < "$A" | tr -s ' ' | grep -o -F 'the code form of the three review questions' | wc -l | tr -d ' ' # [HEAD=1 EXPECT==1 @ad7ea366 GUARD MUTATION: rewrite the history of the 261219-bp9 note]
awk '/^---$/{n++; next} n==1' "$A" | grep -c '261219-syb' # [HEAD=0 EXPECT==1 @ad7ea366]
grep -c -x "date: \"$(date +%F)\"" "$A" # [HEAD=1 EXPECT==1 @ad7ea366 GUARD MUTATION: leave a date other than the execution day; HEAD passes because the ADR's date is 2026-12-19, the planning day]
mise x -- ./gradlew spotlessCheck checkAdrs --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh editorconfig reuse typos vale latin-script claude-md link-cycles # [EXPECT exit 0]</automated>
    <human-check>The author reads rule 1, question 4 and the whole-artifact sentence of Confirmation, the amendment of Found violations and the update note, and confirms that they are clear (ADR-0044); models give findings only.</human-check>
  </verify>
  <done>ADR-0029 has four yes-or-no questions in Confirmation, the fourth on the name with its general and code forms; rule 1 says that the name states the purpose and the section still has four rules; Confirmation says that every agent asks all four questions about the whole artifact and not only about its diff; Found violations keeps both earlier paragraphs, the second listing the name among the questions that need judgment, and adds the author's amendment of 2026-12-19 for a second audit against all four questions; More Information carries the update note of 261219-syb with the reason and keeps the 261219-bp9 note as written; the front matter has the third decision-makers entry and the execution day as `date`; spotlessCheck and checkAdrs end `BUILD SUCCESSFUL`, the selected lint steps exit 0, and the ADR is committed.</done>
</task>

<task type="auto">
  <name>Task 2: Sweep for restated questions and make them cite ADR-0029, review the amended ADR, write the SUMMARY and run the full gates</name>
  <files>.planning/quick/261219-syb-amend-adr-0029-with-a-naming-question-an/261219-syb-SUMMARY.md; conditionally (mutable scope), each file that the live sweep of step 1 finds restating the questions and that D-06 lets this task fix, named in the SUMMARY as a "- Fixed:" line (none at planning time)</files>
  <read_first>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md (as committed by Task 1, whole), the ten citing passages of D-06 (`.claude/CLAUDE.md` Working Rule "Coupling and cohesion", `AGENTS.md`, `.claude/skills/independent-reviews/SKILL.md` section "Fact pass", `.claude/skills/reconcile-knowledge/SKILL.md` section "Adding a project skill", ADR-0004 the bullet on `AGENTS.md` and the update note of 261219-bp9, ADR-0043 Confirmation, ADR-0048 Confirmation, `docs/templates/adr.md` and `docs/templates/doc-page.md` the final line of their comments, `docs/tooling.md` section "Reviews"), .planning/quick/261219-kdq-widen-the-untrusted-data-rule-of-adr-004/261219-kdq-SUMMARY.md (the form of the decisions, the review, the notes and the verification), the verify-touched-modules skill (sections 6 and 7)</read_first>
  <action>
Close the item: the sweep that keeps the questions in one owner and fixes what restates them, the review of the
amended record, the SUMMARY and the full verification (D-06).

1. Sweep. In one bash shell, define the `sweep` function of the second line of the verify block below (git grep over
   the scope of D-06, failing loudly), then run the five searches and read every hit in its paragraph:
   a. Purpose search: `sweep -n -i -F -e 'one purpose' -e 'reason to change' -e 'reasons to change'
      -e 'one responsibility' -e 'single responsibility'`.
   b. Owner search: `sweep -n -i -F -e 'one owner' -e 'single source of truth' -e 'never copied' -e 'copy of a rule'
      -e 'copies of the rule' -e 'restates none' -e 'restate none' -e 'instead of restating' -e 'restates it'
      -e 'restating it'`.
   c. Links search: `sweep -n -i -F -e 'point one way' -e 'points one way' -e 'one-way dependenc' -e 'link back'
      -e 'links back' -e 'point back' -e 'points back' -e 'ring of packages' -e 'link cycle' -e 'no cycle'`.
   d. Name search: `sweep -n -i -F -e 'name states' -e 'name that states' -e 'name says' -e 'name that says'
      -e 'misleading name'`.
   e. Words search: `sweep -n -i -F -e 'coupling' -e 'cohesion' -e 'review question' -e 'yes-or-no'`.
   Each search is one command line; the line breaks above fall between its arguments. Classify every hit with
   the classes of D-06: citation, use, check fact, history, other sense, vendored or restatement. At planning time the
   five searches return 16, 23, 19, 3 and 23 lines, 84 lines in 43 files, and none is a restatement. For each of the
   ten citing passages of D-06, also record that it cites ADR-0029, counts no questions and stays true with four
   questions asked about the whole artifact.
2. Fix. For each restatement in a file that D-06 lets this task fix, replace the restating sentences with a citation
   of the Confirmation section of ADR-0029 that states no count of the questions, keeping the rest of the passage. An
   ADR fixed this way also gets an update note in its own form that says no decision changed, and the execution day as
   `date`; a Kotlin or Gradle source also runs the checks of its module and the Qodana gate (`verify-touched-modules`).
   Add one line per fixed file to the Citation sweep section of the SUMMARY, in the form "- Fixed: `<path>`, line
   <n>: <what it restated>", and commit the fixes together with the subject
   `docs(261219-syb): cite ADR-0029 instead of restating its review questions` and the trailer of the constraints. For
   a restatement in the checkpoint class of D-06, finish and commit the rest of this task first, then return a
   checkpoint that quotes the passage, names its owner and proposes the citation. A citing passage that becomes untrue
   after Task 1 is a restatement too and follows the same two paths. With no restatement, the section says
   "Fixed: none".
3. Review (ADR-0029, Confirmation): state the purpose of ADR-0029 in one sentence and answer all four questions about
   the whole amended record, not only about the lines Task 1 changed; question 4 asks whether its title still states
   its one purpose. A "no" in text that Task 1 wrote is fixed in a new commit with a subject starting
   `fix(261219-syb):`, and the verify lines of Task 1 run again. A "no" elsewhere in the record is a finding for the
   audit of the next task, with a one-line proposal, not a fix. Give no verdict on whether a text is clear: the author
   alone confirms that (ADR-0044).
4. Write the SUMMARY at the output path in the summary template's form, with these sections in this order:
   `## Decisions for the author` (D-01 to D-06, each with its outcome; D-02 marked as a choice the author may reverse,
   leaving the name rule to question 4 alone; D-03 as the choice to keep the triggers unchanged), `## Citation sweep`
   (steps 1 and 2: one paragraph per search, labelled "Purpose search", "Owner search", "Links search", "Name search"
   and "Words search", with its hit count and the files of each class; the ten citing passages with their verdicts; the
   vendored hits; then the "- Fixed:" lines or "Fixed: none"), `## ADR-0029 review` (step 3),
   `## Notes for the orchestrator` and `## Verification` (every command of step 5 with its result and the commit it ran
   on, as section 7 of `verify-touched-modules` says). The notes hold: the `.planning/STATE.md` quick-task row to add;
   whether a changed file is a governed path, checked against `governance/governed-paths.txt` (none is planned, so
   the pull request needs no `governance-approved` label); that the author reads the amended sections for clarity
   (ADR-0044); that the audit of the existing artifacts against all four questions is the next task, and that the
   name of `verify-touched-modules` is its first finding, not renamed here; that the orchestrator's planner and
   reviewer briefs cite the Confirmation section of ADR-0029 instead of pasting the questions, so no brief carries an
   old count; every checkpoint of step 2 and every finding of step 3 outside the text this item wrote.
5. Run the verify block in one bash shell, so that the variables and the `sweep` function of its first two lines reach
   the later lines; compare each output with its EXPECT. The full `scripts/lint.sh` runs after the last commit, with
   this SUMMARY present as an untracked file, because its `eol` step skips while tracked files differ from `HEAD`;
   record its summary line. When no Kotlin or Gradle source changed, the Qodana gate does not run; say so in the
   SUMMARY.
  </action>
  <verify>
    <automated>SUM=.planning/quick/261219-syb-amend-adr-0029-with-a-naming-question-an/261219-syb-SUMMARY.md; G=$(git log --format=%H -F --grep='docs(261219-syb): add the naming question') || G=''; F=$(printf '%s\n' "$G" | sed '/^$/d' | tail -n 1); BASE=$(git rev-parse "$F^" 2>/dev/null) || BASE=MISSING-BASE
for h in '## Decisions for the author' '## Citation sweep' '## ADR-0029 review' '## Notes for the orchestrator' '## Verification'; do grep -q -x -F -- "$h" "$SUM" 2>/dev/null || echo "missing: $h"; done | wc -l | tr -d ' ' # [HEAD=5 EXPECT==0 @ad7ea366]
for k in 'ADR-0044' 'STATE.md' 'governed-paths.txt' 'verify-touched-modules' 'AGENTS.md' 'reconcile-knowledge'; do grep -q -F -- "$k" "$SUM" 2>/dev/null || echo "missing: $k"; done | wc -l | tr -d ' ' # [HEAD=6 EXPECT==0 @ad7ea366]
sweep() { git grep "$@" -- ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/milestones' ':!.planning/todos' ':!.planning/debug' ':!.planning/spikes' ':!.planning/seeds' ':!.planning/research' ':!.planning/notes' ':!.planning/RETROSPECTIVE.md' ':!.planning/knowledge-reconciliation.md' ':!.planning/*-MILESTONE-AUDIT.md' ':!docs/upstream' ':!docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md'; rc=$?; [ "$rc" -le 1 ] || echo "git grep failed: $rc"; }
for g in 'Purpose search' 'Owner search' 'Links search' 'Name search' 'Words search'; do awk '/^## Citation sweep/{f=1;next} /^## /{f=0} f' "$SUM" 2>/dev/null | grep -q -F -- "$g" || echo "missing: $g"; done | wc -l | tr -d ' ' # [HEAD=5 EXPECT==0 @ad7ea366]
sweep -l -i -F -e 'review question' -e 'yes-or-no' | sed '/^$/d' | wc -l | tr -d ' ' # [HEAD=10 EXPECT>=10 @ad7ea366 GUARD MUTATION: a citing artifact stops citing the questions; a fix that replaces a restatement with a citation may add one; a failed git grep prints a line instead of the file list]
sweep -n -i -F -e 'copied from no owner' -e 'copied by no other artifact' -e 'pointing back to a user' -e 'only mentioning another artifact' | sed '/^$/d' | wc -l | tr -d ' ' # [HEAD=0 EXPECT==0 @ad7ea366 GUARD MUTATION: a copy of a question text outside its owner; a failed git grep prints a line and fails the gate]
sweep -n -i -F -e 'three questions' -e 'three review questions' -e 'three yes-or-no questions' -e 'four questions' -e 'four review questions' -e 'four yes-or-no questions' | sed '/^$/d' | wc -l | tr -d ' ' # [HEAD=4 EXPECT==4 @ad7ea366 GUARD MUTATION: a citing artifact counts the questions; the four hits are ADR-0005, 0009, 0012 and 0014, which count questions of their own context]
for f in .claude/CLAUDE.md AGENTS.md .claude/skills/independent-reviews/SKILL.md .claude/skills/reconcile-knowledge/SKILL.md docs/adr/0004-gsd-configuration.md docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md docs/adr/0048-documentation-for-people-and-skills-for-agents.md docs/templates/adr.md docs/templates/doc-page.md docs/tooling.md; do grep -q -F -- "- Fixed: \`$f\`" "$SUM" 2>/dev/null && continue; git diff --quiet "$BASE" HEAD -- "$f" 2>/dev/null || echo "changed: $f"; done | wc -l | tr -d ' ' # [HEAD=10 EXPECT==0 @ad7ea366 GUARD MUTATION: copy the whole-artifact rule or the fourth question into a citing artifact that restated nothing; HEAD has no Task 1 commit, so every diff read fails closed]
N=$(git diff --name-only "$BASE" HEAD 2>/dev/null) || N='READ OF THE DIFF FAILED'; FX=$(sed -n 's/^- Fixed: `\([^`]*\)`.*/\1/p' "$SUM" 2>/dev/null) || FX=''; printf '%s\n' "$N" | sed '/^$/d' | grep -v -x -E 'docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact\.md|\.planning/quick/261219-syb-[^/]+/261219-syb-(PLAN|SUMMARY)\.md' | grep -v -x -F -f <(printf '%s\n' "$FX" 'no-such-path/sentinel' | sed '/^$/d') | wc -l | tr -d ' ' # [HEAD=1 EXPECT==0 @ad7ea366 GUARD MUTATION: commit a file that is neither declared nor listed as fixed in the SUMMARY; HEAD has no Task 1 commit, so the diff read fails closed]
mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain # [EXPECT BUILD SUCCESSFUL]
mise x -- scripts/lint.sh # [EXPECT exit 0 on the final commit]</automated>
    <human-check>The author reads the amended sections of ADR-0029 and confirms that they are clear (ADR-0044), and confirms or reverses D-02 (the name sentence in rule 1), D-03 (the triggers stay unchanged) and D-06 (the sweep's verdicts, every fixed file and every checkpoint it raised).</human-check>
  </verify>
  <done>The SUMMARY has the five sections: the decisions with their outcomes; the citation sweep with the five labelled searches, their hit counts and classes, a verdict for each of the ten citing passages, and the "- Fixed:" lines or "Fixed: none"; the review of the whole amended ADR-0029 against all four questions; the notes for the orchestrator (STATE row, governed paths and the label, the author's reading, the audit as the next task with the skill name as its first finding, briefs that cite instead of paste, checkpoints and findings outside this item); and the Verification list. Every restatement the sweep found in a file this task may fix now cites the Confirmation section of ADR-0029, every other one waits at a checkpoint, no artifact outside ADR-0029 copies a question text or counts the questions, no citing artifact that restated nothing changed, and only the declared files and the files listed as fixed changed. spotlessCheck, checkAdrs and both architecture suites end `BUILD SUCCESSFUL`, and the full `scripts/lint.sh` exits 0 on the final commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| repository text to every agent | The Working Rule of `.claude/CLAUDE.md` and `AGENTS.md` send every Claude agent and Codex to ADR-0029, whose text they follow as instructions in every kind of work |
| author's decision to the record | The amendment and the second audit are the author's decision of 2026-12-19 and must be recorded as such |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261219-syb-01 | Tampering | a copy of the review questions outside ADR-0029 that keeps three questions or the diff-only scope, so agents ask an old set | medium | mitigate | The questions stay written only in ADR-0029 and every trigger cites it (D-06); Task 2 sweeps the tracked scope by the topic of each question and by their words, replaces each restatement it may fix with a citation of the Confirmation section and raises a checkpoint for the rest; its verify lines fail on a copied question text, a count of the questions or an edit of a citing artifact that restated nothing |
| T-261219-syb-02 | Repudiation | an amendment of ADR-0029 that does not show who decided it and when | low | mitigate | The `decision-makers` entry, the dated amendment paragraph in Found violations and the update note name the author's decision of 2026-12-19 and quick task 261219-syb (Task 1, steps 2, 5c and 6); verify lines check each of them |
| T-261219-syb-03 | Elevation of privilege | an instruction in the ADR that an executor reads as an order to run the second audit, rename the skill or open todos inside this task | low | mitigate | The amendment records the decision only and adds no date or rule of the audit (D-04); the constraints forbid any rename and any edit beyond ADR-0029, the SUMMARY and a restatement the sweep found; the Task 2 scope guard fails on a file that is neither declared nor listed as fixed |
| T-261219-syb-04 | Tampering | the generated sections of `.claude/CLAUDE.md` or a governed path, edited outside their mechanism | low | mitigate | The plan edits neither: no generated section draws on ADR-0029, no planned file is governed, and a restatement found in either goes to a checkpoint instead of a fix (D-06); the claude-md lint step and the scope guard of Task 2 confirm it |
| T-261219-syb-SC | Tampering | npm, pip and cargo installs | low | accept | The plan installs nothing and adds no dependency |
</threat_model>

<verification>
- ADR-0029: four yes-or-no questions in Confirmation, the fourth on the name with its general and code forms; rule 1
  names the name and the section keeps four rules; the whole-artifact sentence; Found violations keeps both earlier
  paragraphs and adds the author's amendment of 2026-12-19; the update note of 261219-syb with the reason; the third
  `decision-makers` entry and the execution day as `date`; the 261219-bp9 note unchanged.
- Sweep: the five searches of Task 2 read in full; every restatement in a file this task may fix cites the
  Confirmation section of ADR-0029 and is listed as fixed, every other one is a checkpoint; none expected.
- Unchanged unless listed as fixed: the ten citing artifacts of D-06, among them `.claude/CLAUDE.md` and `AGENTS.md`.
- Gates on the final commit: `mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest
  :code-rules:architectureTest --console=plain` ends `BUILD SUCCESSFUL`, and `mise x -- scripts/lint.sh` exits 0 with
  vale, claude-md and link-cycles green.
</verification>

<success_criteria>
- An agent that plans, executes or reviews any artifact meets, through the triggers that already cite ADR-0029, a
  question that asks whether the artifact's name states its one purpose, and asks it about the whole artifact, not only
  about its diff.
- ADR-0029 records the author's decision to audit the existing artifacts once more against all four questions, with
  one todo per violating artifact, and the reason for the change; the audit itself waits for the next task.
- The questions have one owner: an artifact that restated them, in their words or in its own, now cites ADR-0029 or
  waits at a checkpoint; no other artifact copies them or counts them, and no link cycle exists.
- Every gate passes on the final commit, and only the declared files and the files listed as fixed changed.
</success_criteria>

<output>
Create `.planning/quick/261219-syb-amend-adr-0029-with-a-naming-question-an/261219-syb-SUMMARY.md` when done.
</output>
