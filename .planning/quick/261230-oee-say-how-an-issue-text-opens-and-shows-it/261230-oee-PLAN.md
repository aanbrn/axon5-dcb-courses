---
phase: quick-261230-oee
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/writing-for-readers/SKILL.md
  - .claude/skills/upstream-contribution/SKILL.md
  - .claude/skills/contribute-to-axoniq/SKILL.md
  - docs/templates/upstream-issue.md
autonomous: true
requirements: [AIDEV-02, UPS-03]

estimate:
  tokens: 10000
  raw_tokens: 20000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "A text that names the cause in one plain sentence next to its effect passes the pattern and its checks, and a text that opens with versions, a test or a walk through the code does not"
    - "An agent that drafts an issue from the skills alone opens it with what came before, why it comes up now and the problem, names all cases together in the steps, and neither promises nor offers a fix"
    - "Read with the new texts, the published AxonIQ/AxonFramework#5446 passes, and its drafts fail at each place that the dry read names"
    - "Each lesson stands as a rule in one place: what holds for every text in writing-for-readers, what holds for an issue in upstream-contribution, and what holds for AxonIQ in contribute-to-axoniq"
    - "The skeleton of an issue has a place for the introduction above its sections and asks for no offer of a fix"
    - "No rule on the length of a text is added, and no description of a skill changes"
  artifacts:
    - path: ".claude/skills/writing-for-readers/SKILL.md"
      provides: "What never opens a text, what the first paragraph says, and the two lessons that hold for every text"
      contains: "The first paragraph says in plain words what happens, whom it concerns and how much."
    - path: ".claude/skills/upstream-contribution/SKILL.md"
      provides: "How an issue opens and how it shows several cases"
      contains: "An issue opens with an introduction"
    - path: ".claude/skills/contribute-to-axoniq/SKILL.md"
      provides: "Who sets the type of an issue"
      contains: "silently drops the type of an issue"
    - path: "docs/templates/upstream-issue.md"
      provides: "The place of the introduction in the skeleton of an issue"
      contains: "<the introduction, with the problem in plain words>"
    - path: ".planning/quick/261230-oee-say-how-an-issue-text-opens-and-shows-it/261230-oee-SUMMARY.md"
      provides: "The verdict of the dry read for each case"
      contains: "Dry read"
  key_links:
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: ".claude/skills/writing-for-readers/SKILL.md"
      via: "the introduction of an issue, which counts as the first paragraph of the pattern"
      pattern: "`writing-for-readers` the introduction counts as the first paragraph"
---

<objective>
AxonIQ/AxonFramework#5446 was correct after its independent reviews, and still hard to read until the author went
through it on 2026-12-30. The skills say how an issue text opens and shows its problem, so that the next draft starts
there. They no longer forbid what a good opening does.

Purpose: the author reads a draft that already has the introduction, the cases together, plain words and nothing extra.
Output: two rewritten and two extended passages in `writing-for-readers`, two points in `upstream-contribution`, one
sentence in `contribute-to-axoniq`, and the skeleton of an issue brought in line.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/contribute-to-axoniq/SKILL.md
@docs/templates/upstream-issue.md

Every path is relative to the root of the checkout, and every command runs from there. PLAN in a command is the path of
this file, `.planning/quick/261230-oee-say-how-an-issue-text-opens-and-shows-it/261230-oee-PLAN.md`.

The patch at the end was made and checked in a scratch clone at f0f4970c, the base of this branch. There
`spotlessCheck`, `checkAdrs` and the lint steps `typos`, `vale`, `editorconfig`, `reuse`, `latin-script`,
`claude-tracking`, `skill-mapping`, `claude-md-citations`, `link-cycles` and `link-anchors` passed, and
`generate-claude-md` changed nothing. Of the four files Vale and Spotless read only the skeleton, so Prettier ran on the
skills by hand. It passes on `writing-for-readers` and `upstream-contribution`. In `contribute-to-axoniq` it reports two
old places, a table and a broken line, and none in the new sentence. Those places stay. None of the four files is a
governed path, and no file is deleted or renamed.

## Who owns what

| Rule | Owner |
|---|---|
| What never opens a text, what the first paragraph says, and that it can name the cause | `writing-for-readers`, points 1 and 2 of the pattern |
| Say what the code does, not a name of your own | `writing-for-readers`, point 3, which already asks for words that the reader has |
| Cut what the reader knows and what follows from the rest | `writing-for-readers`, point 5, which already says which addition does not belong |
| It is too early to write while the problem does not fit into one plain sentence | `writing-for-readers`, "Before drafting", beside the other case in which writing has to wait |
| The introduction of an issue, and that it neither promises nor offers a fix | `upstream-contribution`, "Writing the text", new |
| Several cases of an issue, their order, and cases that an application has | `upstream-contribution`, "Writing the text", new |
| The type of an issue at AxonIQ | `contribute-to-axoniq`, "Write an issue", new |
| The sections of an issue for a project without a template | `docs/templates/upstream-issue.md` |
| An issue is a plain user report with at most one pointer to the likely place | ADR-0030, bullet Plain issue texts, unchanged |

Three lessons went to `writing-for-readers` and not to `upstream-contribution`, because they fail in every text and an
existing sentence there already covers most of each: a reader of an ADR or of a pull request does not know "the
fallback" either. The other lessons need the form of an issue, its steps and its sections, which no other text has.
Every author of an issue reads both skills, because `upstream-contribution` starts with `writing-for-readers`.

## Decisions of this plan

| Decision | Reason | Strongest counter-argument, and why it does not win |
|---|---|---|
| Point 1 names what never opens a text, and point 2 says only what the first paragraph holds | One ban in one place, and it names what #5379 really opened with. The section "Why" tells that story, so the point does not repeat it. "The inner workings of the code" could be read as a ban on the sentence about the cause | The old words are wider. Versions and a test were never inner workings, and a walk through the code is what the old words protected against |
| The first paragraph also says how much the text concerns the reader | Point 2 asked for it, and so do the first check question and the reader brief | None |
| The introduction of an issue counts as the first paragraph, and each part of it is needed, said in `upstream-contribution` | In #5446 the first paragraph tells what came before and the second one the problem. Taken literally, the first check question answers no, and the third one cuts what came before, because whoever merely hit the problem does not need it | Three places in `writing-for-readers` could say "or the introduction". That loosens the rule for every page with a long lead, and only an issue has sections that follow |
| "What came before" is named with an earlier issue and a remark in a review | Point 4 keeps the history of our work out of the text, and this is the history that the maintainers share | None |
| Point 5 speaks of what "explains" what the reader knows, not of what mentions it | Point 1 enters through what the reader knows, as the introduction of #5446 does with two earlier threads | None |
| The skeleton changes in three places | It let the scenario open the first field, had no place for the introduction and asked for the offer of a fix. Whoever fills it in would break the new points | It is used only where a project has no template. That is why it changes no more than this |
| The point on the introduction allows the pointer to the likely place and does not ask for it | ADR-0030 allows at most one, and the skeleton calls it optional | The published #5446 has one. It fits there, and an issue whose place nobody knows is complete without it |
| The sentence for AxonIQ says "without push access" | The GitHub documentation of the REST API names this right for the type of a new issue | None |

## What does not contradict the new texts and stays

- The check questions and the reader brief of `writing-for-readers`: question 1 of both asks what point 2 now says,
  question 3 covers the cuts of point 5, and question 6 the words of point 3. For the introduction of an issue the new
  point in `upstream-contribution` answers questions 1 and 3.
- The section "Why" and the introduction of that skill: they already describe the opening of #5379 as point 1 does.
- Its two good examples and "By kind of text". The old ban contradicted both: the README lead names the cause in its
  first paragraph, and the first sentence of a reply can be the verdict or the fix.
- `independent-reviews`: its fact pass cuts what a user would not write and adds what makes the meaning clearer.
- ADR-0030, bullet Plain issue texts: the command, what happened, what was expected, the steps, the output and at
  most one pointer to the likely place. #5446 has all of it, and an introduction adds no analysis. So the ADR gets no change and
  no update note.
- "A workaround" in `contribute-to-axoniq`, "Write an issue": #5446 says that the command fails as expected without the
  class, which is the workaround.
- What a project asks for in its issues, such as the fields of its template: its rules win over ours (ADR-0030, part Pull
  requests), so point 5 needs no exception for them.
- The upstream records, the planning notes and the old plans are history.

## Dry read

The words that have to decide each case. The table quotes or describes what it needs from the draft of #5446, because
the draft is not in the repository. The published text comes from `gh issue view 5446 -R AxonIQ/AxonFramework`.

| # | The text | What the new texts say | Decided by |
|---|---|---|---|
| 1 | The first version of #5379: the versions, then a JUnit class for `AsyncRetryScheduler`, then the analysis of the source | Not the opening of a text | `writing-for-readers`, point 1 |
| 2 | The published #5446 above "Basic information": the earlier issue #5327, the remark in the review of #5338, then the call that can throw, that nothing handles it, and what the caller gets | Passes, with the cause in it | Points 1 and 2, and the first new point of `upstream-contribution` |
| 3 | An opening in one sentence: "When a retry throws, nothing catches it, and the caller waits forever." | Passes. The old ban on a cause rejected it | Point 2 |
| 4 | An opening that follows `RetryTask.run` line by line until the reader finds the cause | Not the opening of a text | Point 1 |
| 5 | The draft of #5446 opens with "Basic information" and the versions | The introduction is missing | Point 1, and the first new point of `upstream-contribution` |
| 6 | The draft, in its last paragraphs: "The same happens when an event is appended without loading an entity, for example with `EventGateway.publish`" | Both cases stand in the steps, the account that is opened twice before the transfer, and neither publishes an event by hand to an account that already has events | The second new point of `upstream-contribution` |
| 7 | A later draft: "that call is not covered by the fallback to the original rejection" | Say what the code does | Point 3 |
| 8 | The draft declares a `ConfigurationEnhancer` bean that registers the decorator | Goes, because the maintainers know it. One sentence names the class to register | Point 5 |
| 9 | The draft: "If you want, I can send a fix that returns the original rejection in these cases." | Goes | The first new point of `upstream-contribution`, and the skeleton no longer asks for it |
| 10 | The README lead with the two students | Still passes | Points 1 and 2 |
| 11 | A reply that begins with "Good catch. It now takes one snapshot" | Still passes, and nothing forbids it any more | "By kind of text" |
| 12 | The type of #5446 is empty after its creation | A maintainer has to set it, and nothing on our side is wrong | `contribute-to-axoniq`, "Write an issue" |
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Put the new passages into the three skills and the skeleton, through every check</name>
  <files>.claude/skills/writing-for-readers/SKILL.md, .claude/skills/upstream-contribution/SKILL.md, .claude/skills/contribute-to-axoniq/SKILL.md, docs/templates/upstream-issue.md</files>
  <read_first>
`writing-for-readers` whole, the section "Writing the text" of `upstream-contribution`, the section "Write an issue" of
`contribute-to-axoniq`, and the skeleton whole.
  </read_first>
  <action>
Apply the block `patch` of this plan with the first command of the verification, with `git apply` in place of
`git apply --reverse --check`. The patch does four things:

1. In `writing-for-readers` it adds one sentence to "Before drafting" and changes points 1, 2, 3 and 5 of the pattern.
2. In `upstream-contribution` it adds two points to "Writing the text", after the point on the plain user report.
3. In `contribute-to-axoniq` it adds one sentence at the end of "Write an issue".
4. In the skeleton it rewords the sentence on the layout of a form, adds the introduction below the title and drops the
   offer of a fix from "Likely place".

Change no word of the patch. When it does not apply because the base has moved, place the same passages by hand at the
same spots and say so in the SUMMARY. When a check asks for another wording, stop and report the finding instead of
rewording, because the author judges these sentences.

Then run the commands of the verification and commit the four files together. No description of a skill changes, so
`.claude/CLAUDE.md` is not regenerated.
  </action>
  <verify>
    <automated>PLAN=.planning/quick/261230-oee-say-how-an-issue-text-opens-and-shows-it/261230-oee-PLAN.md; awk '/^<!-- \/block:patch/{f=0} f && !/^`````/{print} /^<!-- block:patch/{f=1}' "$PLAN" | git apply --reverse --check</automated>
    <automated>mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check .claude/skills/writing-for-readers/SKILL.md .claude/skills/upstream-contribution/SKILL.md docs/templates/upstream-issue.md</automated>
    <automated>mise x -- scripts/lint.sh typos vale editorconfig claude-md claude-md-citations link-cycles link-anchors reuse</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs --console=plain</automated>
  </verify>
  <done>
The four files hold the new passages word for word, and nothing else in them changed. The generated sections of
`.claude/CLAUDE.md` match their sources without a change, and no link closes a cycle.
  </done>
</task>

<task type="auto">
  <name>Task 2: Read the twelve cases against the new texts and write the SUMMARY</name>
  <files>.planning/quick/261230-oee-say-how-an-issue-text-opens-and-shows-it/261230-oee-SUMMARY.md</files>
  <read_first>
`writing-for-readers` whole as it is now, the two new points of `upstream-contribution`, the section "Write an issue" of
`contribute-to-axoniq`, the skeleton, and the published issue with `gh issue view 5446 -R AxonIQ/AxonFramework`.
  </read_first>
  <action>
Take each case of the table "Dry read" as an agent that has only the texts, and decide from their words whether the
passage passes, changes or goes. The third and fourth column are the planner's verdict, so judge the words and not the
table. Then answer the seven check questions of `writing-for-readers` for the published #5446.

When the words let a passage of the draft stand that the table lets go, or reject the published text, do not reword
them. Stop and report the case, the sentence and the word that misleads.

Answer the five questions of ADR-0029 (Confirmation) for each of the four files. For question 2 look for each lesson in
the other three files: none may state it as a rule of its own.

Write the SUMMARY with the section "Dry read" (for each case the verdict and the phrase that decided it), the answers to
the check questions and to the five questions, and the results of the checks of Task 1. Name no path that exists on one
machine only, and quote no words of the author. Commit the SUMMARY.
  </action>
  <verify>
    <automated>S=.planning/quick/261230-oee-say-how-an-issue-text-opens-and-shows-it/261230-oee-SUMMARY.md; awk -F'|' '/^## Dry read/{d=1;next} /^## /{d=0} d && $2 ~ /^ *[0-9]+ *$/{n[$2+0]=1} END{for(i=1;i<=12;i++) if(!n[i]) exit 1}' "$S"</automated>
  </verify>
  <done>
The SUMMARY gives a verdict with its phrase for each of the twelve cases, and all twelve end as the table says. The
published #5446 passes the seven check questions, and only the four files of `files_modified` and the files of this
quick task have changed.
  </done>
</task>

</tasks>

<threat_model>
ASVS level 1, block on high.

## Trust Boundaries

| Boundary | Description |
|---|---|
| The texts to every agent | Agents follow them as instructions when they write for people outside the repository |
| This plan to the shell | A patch from a block is applied to the checkout |
| Published issues to this plan | Text from GitHub is quoted as data |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|---|---|---|---|---|---|
| T-oee-01 | Tampering | A looser rule lets a source analysis open a text again | medium | mitigate | Point 1 names versions, a test and a walk through the code. Cases 1, 4 and 5 of the dry read prove it |
| T-oee-02 | Information disclosure | "What came before" brings the history of our work into a public issue | medium | mitigate | The point names an earlier issue and a remark in a review, and point 4 of the pattern and ADR-0030 (bullet Self-contained) stay |
| T-oee-03 | Repudiation | An issue promises a fix that nobody sends | low | mitigate | The new point and the skeleton drop the offer |
| T-oee-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package is added. `npx` runs the version of prettier that the catalog pins for Spotless |
</threat_model>

<detectors>
- api-coverage: the detector answered `detected: false`. The change touches texts only, so there is no coverage matrix.
- assumption-delta: skipped, because a quick task has no phase section in the roadmap.
- schema-gate: no ORM schema or migration file is touched, so no push task is needed.
- ai-integration: the change builds no AI system, so there is no AI-SPEC.md.
</detectors>

<source_audit>
| Source | Item | Covered by |
|---|---|---|
| GOAL 1 | The ban on a fix, a cause or a verdict is gone, and the first paragraph can name the cause | Task 1, points 1 and 2 of the pattern |
| GOAL 1 | What does not open a text is what #5379 opened with, and point 1 agrees with point 2 | Task 1, point 1 |
| GOAL 2 | Introduction | Task 1, the first new point of `upstream-contribution`, and the skeleton |
| GOAL 2 | Several cases together, in one order, as an application meets them, with examples that it has | Task 1, the second new point |
| GOAL 2 | What the code does instead of a name, one plain sentence before writing, and the cuts | Task 1, "Before drafting" and points 3 and 5 of `writing-for-readers` |
| GOAL 2 | Where the defect sits instead of a promise | Task 1, the first new point, which leaves the pointer to ADR-0030, and the skeleton |
| GOAL 3 | The type that the REST API drops | Task 1, `contribute-to-axoniq` |
| GOAL | One owner for each lesson, and nothing left that contradicts it | "Who owns what", "What does not contradict", Task 2 |
| REQ | AIDEV-02, UPS-03 | Task 1 |
| RESEARCH, CONTEXT | None for this quick task | Not applicable |
</source_audit>

<verification>
- The first command of Task 1 exits with 1 at f0f4970c and with 0 after Task 1.
- `git diff --name-only origin/main...HEAD` names the four files of `files_modified`, the files of this quick task's
  directory and what the orchestrator writes. `.claude/CLAUDE.md` is not among them.
- No Kotlin, Gradle or build-logic file changes, so neither a module check nor a Qodana run is due. The orchestrator
  runs the whole lint.
</verification>

<success_criteria>
- Whoever drafts the next upstream issue finds in the skills how it opens, how it shows several cases and what it leaves
  out.
- The good examples of the repository, the README lead and the published #5446, pass the rules as they are written.
- No new file, check or ADR change appears, and no text gets a length.
</success_criteria>

<output>
Create `.planning/quick/261230-oee-say-how-an-issue-text-opens-and-shows-it/261230-oee-SUMMARY.md` when done
</output>

<blocks>

<!-- block:patch -->
`````diff
diff --git a/.claude/skills/contribute-to-axoniq/SKILL.md b/.claude/skills/contribute-to-axoniq/SKILL.md
index 26718024..2f731d42 100644
--- a/.claude/skills/contribute-to-axoniq/SKILL.md
+++ b/.claude/skills/contribute-to-axoniq/SKILL.md
@@ -60,6 +60,9 @@ maintainers mostly give every section its own material: what happens today stand
 options under Wanted Behaviour, as in
 [AxonIQ/AxonFramework#5311](https://github.com/AxonIQ/AxonFramework/issues/5311).
 
+Without push access the REST API silently drops the type of an issue, so a maintainer has to set it, as for
+[AxonIQ/AxonFramework#5446](https://github.com/AxonIQ/AxonFramework/issues/5446).
+
 ## How people write there
 
 Read on 2026-12-27 in the files of AxonIQ/AxonFramework, in recently merged pull requests and in the conversations on
diff --git a/.claude/skills/upstream-contribution/SKILL.md b/.claude/skills/upstream-contribution/SKILL.md
index 5f3633c1..418e61cc 100644
--- a/.claude/skills/upstream-contribution/SKILL.md
+++ b/.claude/skills/upstream-contribution/SKILL.md
@@ -72,6 +72,17 @@ record or the issue that prompted it.
   showed the scenario to be narrower than the first text said, and on open-gsd/gsd-core#7040 (UP-0025) no GSD workflow
   passes `--auto` to `generate-claude-md`, because the only workflow call omits it, so only a direct call with `--auto`
   reaches the code that the issue describes.
+- An issue opens with an introduction: what came before, if anything, such as an earlier issue or a remark in a review,
+  then why it comes up now, and the problem in a sentence or two. The sections of the template then show the problem.
+  For the pattern and the checks of `writing-for-readers` the introduction counts as the first paragraph, and each part
+  of it is needed. Neither promise nor offer a fix: the one pointer to the likely place that ADR-0030 allows is enough.
+  Reason: AxonIQ/AxonFramework#5446, whose draft was correct after its reviews on 2026-12-30, but opened with the
+  versions and ended with the offer of a fix.
+- An issue with several cases names all of them together in the steps, in the order in which they happen in the life of
+  an application, and keeps that order in every section. Each case is one that an application really has: an account
+  opened twice, and not an event published by hand to an account that already has events. Reason: the draft of
+  AxonIQ/AxonFramework#5446 announced one case and brought the second one, with `EventGateway.publish`, only in its last
+  paragraphs.
 - A forum topic says why the answer is needed, gives the problem underneath in one paragraph, groups the cases by
   meaning with the mechanism first and then the effect, and ends with one clear question. Reason: forum topic 6865 of
   UP-0032 on 2026-12-11, a text the author holds as good.
diff --git a/.claude/skills/writing-for-readers/SKILL.md b/.claude/skills/writing-for-readers/SKILL.md
index 6f5f3f02..fd389d79 100644
--- a/.claude/skills/writing-for-readers/SKILL.md
+++ b/.claude/skills/writing-for-readers/SKILL.md
@@ -40,22 +40,27 @@ of the pattern). When the reader's first question has no answer yet, such as whe
 through the public entry points of a project, find it out first (for a defect, a check through those entry points)
 instead of drafting around the gap. Reason: the first version of AxonIQ/AxonFramework#5379 could not say who meets the
 hang, because nobody had checked yet; a rewrite of that text alone opened with the symptom but still not with who meets
-it (quick task 261212-e7v). Typical readers are a maintainer who has not seen the problem, a developer who knows Axon
-Framework 4 aggregates, and the author who decides between options.
+it (quick task 261212-e7v). It is also too early to write when the problem cannot be said in one plain sentence. Typical
+readers are a maintainer who has not seen the problem, a developer who knows Axon Framework 4 aggregates, and the author
+who decides between options.
 
 ## The pattern
 
-1. Enter through what the reader sees or knows: a scene, a symptom, their own task. Never enter through the inner
-   workings of the code.
-2. The first paragraph carries the reader's entry point and tells the reader whether and how much the text concerns
-   them. A fix, a cause found in the code or a verdict never opens the text.
+1. Enter through what the reader sees or knows: a scene, a symptom, their own task. Never open with versions, a test or
+   a walk through the code.
+2. The first paragraph says in plain words what happens, whom it concerns and how much. It names the cause too when the
+   cause fits into one plain sentence next to its effect.
 3. Bring new ideas one at a time, each when the story cannot move on without it. Every term is known to the reader or
-   explained where it first appears, in words the reader already has. Details go further down or into the record.
+   explained where it first appears, in words the reader already has. Say what the code does and not your own name for a
+   mechanism: "the call can throw an exception, and nothing handles it" instead of "that call is not covered by the
+   fallback", which a draft of AxonIQ/AxonFramework#5446 said. Details go further down or into the record.
 4. The analysis, the evidence chains and the history of the work are working material, not the text. They stay in the UP
    record or the planning artifacts, and the text carries at most one pointer to them.
 5. Length is not the measure; completeness and clarity of the meaning are. An addition that makes the meaning fuller or
-   clearer for the reader belongs even when the text grows, as the full scope did in topic 6865. An addition that only
-   proves what the reader already accepts, or retells how the work was done, does not.
+   clearer for the reader belongs even when the text grows, as the full scope did in topic 6865. An addition that
+   explains what the reader knows, repeats what follows from the rest, only proves what the reader already accepts, or
+   retells how the work was done, does not. Reason: the drafts of AxonIQ/AxonFramework#5446 showed the maintainers how
+   to declare a bean and ended with paragraphs that followed from the text above them.
 6. Lay out the detail as a tree, from general to specific: the detail tree. A reader holds about 5-7 details at once, so
    the text, and every section of it, opens with its top level of about 5-7 points and, where the problem needs it, goes
    one level down, again about 5-7 points per step, and so on down the tree. A longer list splits into labelled groups,
diff --git a/docs/templates/upstream-issue.md b/docs/templates/upstream-issue.md
index b5274c6a..eed1365c 100644
--- a/docs/templates/upstream-issue.md
+++ b/docs/templates/upstream-issue.md
@@ -1,13 +1,15 @@
 <!--
 Skeleton for an upstream issue, written for the maintainers of the product, who do not know this repository. Fill it
 into the "Upstream issue draft" section of the record in docs/upstream/. When the upstream project has an issue form,
-its layout wins and the scenario opens its first free-text field. ADR-0030 decides how the draft reads, as a user who
-hit the problem would write it, what stays in the record, and how the draft is searched for, reviewed, approved and
-published.
+its layout wins, and the introduction stands above its first section or opens its first free-text field. ADR-0030
+decides how the draft reads, as a user who hit the problem would write it, what stays in the record, and how the draft
+is searched for, reviewed, approved and published.
 -->
 
 # <short summary of the defect>
 
+<the introduction, with the problem in plain words>
+
 ## Where a user hits this
 
 <a few sentences: the application, the public API or command the user calls, the setup, and what the user sees>
@@ -36,5 +38,5 @@ What happens instead: the output, with the exact error message or stack trace ex
 
 ## Likely place
 
-Optional. At most one pointer, such as one permalink, to where the defect probably sits, and one optional sentence that
-offers to send a fix. The design of the fix stays in the record.
+Optional. At most one pointer, such as one permalink, to where the defect probably sits. The design of the fix stays in
+the record.
`````
<!-- /block:patch -->

</blocks>
