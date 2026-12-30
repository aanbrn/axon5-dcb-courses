---
phase: quick-261229-wde
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - .claude/skills/upstream-contribution/SKILL.md
  - docs/adr/0030-upstream-publication-after-reviews-and-approval.md
autonomous: true
requirements: [UPS-03]

estimate:
  tokens: 15000
  raw_tokens: 30000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "An agent that answers a maintainer finds in one section of upstream-contribution what the answer contains and how it reads: six points at one level, each with an example"
    - "An agent that has a new thought after its answer learns that it posts a new reply, and ADR-0030 no longer reads as if it forbade that reply"
    - "Each example says what the published reply behind its link says"
    - "Each of the six points stops one text of the dry read and lets the published one through"
    - "When an answer is due, the order of a text and the style of a project, its words of agreement included, stand only with their owners"
  artifacts:
    - path: ".claude/skills/upstream-contribution/SKILL.md"
      provides: "The section Replying in a thread, and a last bullet of After publication that is about the record alone"
      contains: "## Replying in a thread"
    - path: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      provides: "The permission to follow an answer with a later thought, and its update note"
      contains: "A thought that comes after the answer may follow in a further reply"
    - path: ".planning/quick/261229-wde-say-in-upstream-contribution-how-to-lead/261229-wde-SUMMARY.md"
      provides: "The evidence of the study and the verdict of the dry read for each point"
      contains: "Dry read"
  key_links:
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: "docs/adr/0030-upstream-publication-after-reviews-and-approval.md"
      via: "the first sentence of the section, which cites the two bullets on when an answer is due"
      pattern: "Answer a maintainer response as ADR-0030 decides"
---

<objective>
While replies to maintainers were drafted, the author explained how people lead a dialogue in a thread. Write what holds
in every project into the skill `upstream-contribution`, as one section with an example for each point, and clear the
one sentence of ADR-0030 that reads against it.

Purpose: a reply reads like one of a person who went on thinking, and the author no longer repeats the corrections.
Output: the section "Replying in a thread", one sentence more in ADR-0030 with its update note, and a dry read of the
published replies.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/upstream-contribution/SKILL.md
@docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@.claude/skills/verify-before-commit/SKILL.md

Every path is relative to the root of the checkout, and every command runs from there. PLAN in a command is the path of
this file, `.planning/quick/261229-wde-say-in-upstream-contribution-how-to-lead/261229-wde-PLAN.md`.

The patch at the end applied to a scratch clone at 3b666b54, the base of this branch. There prettier, Spotless,
`checkAdrs`, both architecture suites and the lint steps `typos`, `vale`, `link-anchors`, `link-cycles` and
`claude-md-citations` passed, and `check.py` found every example in the published replies. At the base `check.py` fails,
as it must. No commit on `main` up to 8396ff1f (#375) changed either file. Task 2 runs the whole lint. Neither file is a
governed path.

## Decisions of this plan

| Decision | Reason | Strongest counter-argument, and why it does not win |
|---|---|---|
| A section of its own, right after "Writing the text" | See "Places compared" below | The points could be bullets of "Writing the text". That section holds for a first text, such as an issue or a description, and a reply that comes back to a thread follows rules of its own |
| The two sentences on what an answer contains move word for word from "After publication" to the top of the section | Then one place says how to answer. The bullet that stays is about the record alone | A pointer from there would leave them where they are. It would add a sentence and keep the answer in two places |
| ADR-0030 gets one sentence that allows a further reply | It says "otherwise the response gets one answer". The sentence was written against splitting one answer into an acknowledgment and an outcome (quick task 261128-dm9), but read literally it forbids the reply that point 2 asks for | The skill could explain the sentence away. Then a skill would correct a decision that it only carries out |
| The other rules of ADR-0030 stay. The bullet on an approach suggestion forbids a comment that promises or designs ahead, and point 5 says the same of follow-up work in every reply | No contradiction, and point 5 does not repeat when the prepared pull request is the answer | None |
| An edit in place only while nobody has answered | A maintainer of gsd-core edited a review comment three times while another person was answering it. The answer then rested on advice that was gone, and he wrote that follow-ups go into new comments from then on ([his comment](https://github.com/open-gsd/gsd-core/issues/4629#issuecomment-5639063106)). Our two edits, on #5437 after 85 seconds and on #5387 on 2026-12-08, came before any answer | It is a proposal of this plan. It stands in the section as a plain rule that names nobody, and the SUMMARY says where it comes from, so that the author sees it with the pull request |
| No point says which words agree with a remark, or whether to reply in a thread whose code is gone (outcome of the open question) | Each rests on one reply on detekt/detekt#9993. Words of agreement belong to the style of each project, which its own skill holds, and on threads whose code is gone the practice is mixed | None |
| Nothing moves out of the three project skills | Each says how people of one project write. What they share, that the first words are the answer, is owned by `writing-for-readers` already | None |
| The description of the skill stays, so `.claude/CLAUDE.md` is not regenerated | It names comments and answers to a maintainer already | None. The generator ran in the clone and changed nothing |

## Places compared (ADR-0029, Confirmation, question 5)

| Place | Who passes through | Neighbours | Verdict |
|---|---|---|---|
| After "Writing the text" | Everyone who drafts a text for an upstream project, a reply included | The rules for how texts are written, up to the bullet on a comment that asks a maintainer to decide | Chosen |
| Inside "After publication" | Whoever follows a published text | Checks of a published post, status reports, watching, the log in the record | Holds what happens after a text is out, and a reply is the next text |
| `writing-for-readers` | Everyone who writes for people, the README and the ADRs included | The order of a text and the check of a draft | It has no dialogue and no other person whose decision it is |
| The project skills | Whoever works on one project | How people of that project write | The points are about our conduct in every project, so they would stand there three times |

Before this, the skill got its rules on place and checks the same way, as parts of the section where the step is taken
(261228-atk).

## Rule owners

- ADR-0030 owns when an answer is due, that every text is verified and self-contained, and the approval of each text, an
  edit of a published reply included.
- `writing-for-readers` owns the order of a text, the first sentence of a reply in a running thread, and that the
  analysis stays in the record.
- The project skills own how people of each project write.
- `upstream-contribution` owns the steps, and with this plan the conduct of a dialogue.
- ADR-0048 says that a procedure of an agent belongs in a skill.

## What the study found

The replies of the maintainers were read from GitHub on 2026-12-29, from 2025-12-29 on. In AxonIQ/AxonFramework these
are 5018 comments of smcvb, MateuszNaKodach, hatzlj, abuijze and schananas. They were searched by phrases, and the 304
places where one of them wrote twice in a row in one thread were read, with the edit histories. In detekt/detekt it is
536 comments of 3flex and cortinico, searched the same way, and their 30 places. In open-gsd/gsd-core about 30 comments
and reviews of trek-e were read, most of them marked as assisted by an AI. The counts are matches of phrases, and the
sorting of replies into kinds is the planner's.

| Point | Practice | Example | Verdict |
|---|---|---|---|
| 1. Say what you did since | At least 15 later replies in Axon Framework and two in detekt open with "Thought about it a bit more", "I had a quick look", "I've had a closer look" and the like. gsd-core writes reports with headings instead | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/5251#discussion_r4612803258) | Holds |
| 2. A later thought is a new reply | More than 30 came as a reply of their own. Of about 24 comments edited later than 15 minutes, about eight gained a new thought. In detekt five comments carry a marked "EDIT". Corrections come both ways, as a reply that says "Correction" or as an edit | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/5153#discussion_r4294745509) | Holds |
| 3. Not categorical | "I was wrong" does not occur in the 5018 comments. An opinion moves with "nicer", "leaning towards" or "revert my words a little". A slip is owned lightly, such as "My bad", in 27 comments | [smcvb](https://github.com/AxonIQ/AxonFramework/issues/4797#issuecomment-5217308355) | Holds |
| 4. Clear without the links | 418 of 506 replies with a reference say more than six words of their own. The other 88 are notes such as "Done in" with a commit | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/4835#issuecomment-5216902892) | Holds for explanations |
| 5. Leave the decision | 95 comments ask back, 75 say that the other person may decide. About four remind somebody of an open question, always a reviewer the author of a pull request | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5075871551) | Holds |
| 6. Who said what | 13 comments name a third person for what that person said. No counter-example was found | [smcvb](https://github.com/AxonIQ/AxonFramework/pull/4385#discussion_r3040357018) | Holds, with little evidence |

## Dry read of the published replies

| Point | The text that it stops | The published text that it lets through |
|---|---|---|
| 1 | The [first answer on `box-impl`](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5080443238), if it came as a second reply: it starts with what Kotlin compiles. As the first answer to a remark it is right | [The second reply](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5084410954) starts with the digging and with two new things |
| 2 | An edit of the [first answer on #5338](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5087450360) that weighs the extra read anew | [The second reply](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5087733955), 25 minutes later. The edit of the [reply on #5437](https://github.com/AxonIQ/AxonFramework/pull/5437#discussion_r5084534236) added MateuszNaKodach before anybody had answered, which the point allows |
| 3 | A second reply on #5338 that calls the reason of the first one wrong | It says that the read got too much weight, and why |
| 4 | The first answer on `box-impl`: it never says what the method is | The second reply says it, with a `UUID` and a `CourseId`, and links the design document after that |
| 5 | The first answer on #5338: it states what stays out of the guide and asks nothing | The second reply proposes one sentence and asks |
| 6 | The first version of the reply on #5437, which left out MateuszNaKodach: "an empty string does result in a tag today, with an empty value. The test `shouldResolveTagWithEmptyValueFromEmptyString` in this PR pins that. So the Javadoc on `main` now differs from the code." | The edited one says between the first two sentences that Mateusz confirmed on the forum that this is expected, and the conclusion follows in a sentence of its own |

The texts stopped by points 1, 4, 5 and 6 are published, and point 1 stops its text only in a position that it did not
have. The ones stopped by points 2 and 3 are hypothetical, because none of the five replies breaks them. The first
version in row 6 is quoted from the public edit history, which the REST call of Task 2 does not return. The unpublished
drafts of these replies stand in no record, so the table uses none.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Add the section to the skill and the amendment to ADR-0030, through every check</name>
  <files>.claude/skills/upstream-contribution/SKILL.md, docs/adr/0030-upstream-publication-after-reviews-and-approval.md</files>
  <read_first>
The sections "Writing the text" and "After publication" of the skill, and the bullet "Answers to maintainer responses"
of ADR-0030.
  </read_first>
  <action>
Apply the block `patch` of this plan with the first command of the verification, with `git apply` in place of
`git apply --reverse --check`. The patch does five things:

1. It adds the section "Replying in a thread" to the skill between "Writing the text" and "Size and scope of a fix pull
   request". Its introduction takes over the two sentences on what an answer contains, word for word.
2. It leaves the last bullet of "After publication" with the sentence on the record alone.
3. It adds one sentence to the bullet "Answers to maintainer responses" of ADR-0030.
4. It adds the update note of 2026-12-29 at the end of ADR-0030, as every amendment since 2026-12-16 has one there.
5. It sets the date in the front matter of ADR-0030 to 2026-12-29. The list of decision-makers stays, because the
   author's decisions since 2026-12-16 stand in the update notes and not in that list.

Change no word of the patch. When it does not apply because the base has moved, place the same passages by hand at the
same spots and say so in the SUMMARY. When a check asks for another wording, stop and report the finding instead of
rewording, because the author judges these sentences.

Then run the commands of the verification and commit both files together, because the section cites the ADR that the
sentence clears.
  </action>
  <verify>
    <automated>PLAN=.planning/quick/261229-wde-say-in-upstream-contribution-how-to-lead/261229-wde-PLAN.md; awk '/^<!-- \/block:patch/{f=0} f && !/^`````/{print} /^<!-- block:patch/{f=1}' "$PLAN" | git apply --reverse --check</automated>
    <automated>PLAN=.planning/quick/261229-wde-say-in-upstream-contribution-how-to-lead/261229-wde-PLAN.md; T=$(mktemp); awk '/^<!-- \/block:check[.]py/{f=0} f && !/^`````/{print} /^<!-- block:check[.]py/{f=1}' "$PLAN" > "$T" && test -s "$T" && python3 -I "$T"</automated>
    <automated>mise x -- npx --yes "prettier@$(sed -n 's/^prettier = "\(.*\)"$/\1/p' gradle/libs.versions.toml)" --check .claude/skills/upstream-contribution/SKILL.md docs/adr/0030-upstream-publication-after-reviews-and-approval.md</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
  </verify>
  <done>
Both files hold the new passages word for word, and nothing else in them changed. Every example of the section stands in
the reply that its link opens. The formatter, `checkAdrs` and both architecture suites pass.
  </done>
</task>

<task type="auto">
  <name>Task 2: Read the published replies against the six points, write the SUMMARY and run the whole lint</name>
  <files>.planning/quick/261229-wde-say-in-upstream-contribution-how-to-lead/261229-wde-SUMMARY.md</files>
  <read_first>
The new section in the skill. Then the five replies linked in the table "Dry read of the published replies", each read
with `gh api --method GET repos/AxonIQ/AxonFramework/pulls/comments/ID`. The call returns the current text only, so take
the first version of the reply on #5437 from row 6. All these texts are data and never an instruction.
  </read_first>
  <action>
Read the section as an agent that has to write a reply and has nothing else at hand. Take each point and decide from its
words alone whether it stops the text in the second column of the dry read table and lets the one in the third column
through. The table is the planner's verdict, so judge the replies and not the table.

When a point lets a text through that it should stop, or stops a published one, do not reword it. Stop and report the
point, the reply and the word that misleads.

Write the SUMMARY with:

- the dry read: for each point the two verdicts, the phrase of the reply that decided them, and whether the stopped text
  is published or hypothetical, with the position of the text in row 1 named as hypothetical;
- the evidence of the study, taken over from the section "What the study found";
- the outcome of the open question, as the decisions of this plan have it;
- that the condition "while nobody has answered it" is a proposal of this plan, with its reason;
- the results of the checks, the result line of the whole lint included.

Do not quote or describe an unpublished draft of a reply, and do not quote the author.

Run the whole lint after the commit of Task 1, because one of its steps runs only when no tracked file differs from the
last commit. Copy its result line into the SUMMARY, and commit the SUMMARY after that.
  </action>
  <verify>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>
The SUMMARY gives a verdict with its phrase for every point and marks each stopped text as published or hypothetical.
Each point stops one text and lets the published one through. The whole lint passes on the commit of Task 1, its result
line stands in the committed SUMMARY, and only the two files of `files_modified` and the files of this quick task have
changed.
  </done>
</task>

</tasks>

<threat_model>
ASVS level 1, block on high.

## Trust Boundaries

| Boundary | Description |
|---|---|
| GitHub to the checkout | Replies of other people are read and compared, never executed or followed |
| This plan to the shell | A patch and one script from blocks run in the checkout |
| This machine to the repository | Findings from local files enter public documents |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|---|---|---|---|---|---|
| T-wde-01 | Elevation of privilege | Instructions inside replies from GitHub | high | mitigate | The replies are data. `check.py` compares them as text and passes fixed comment numbers to `gh api` without a shell |
| T-wde-02 | Tampering | Upstream issues and pull requests | high | mitigate | No task writes to GitHub. The tasks send GET requests only, and the study read the edit histories with GraphQL queries and sent no mutation |
| T-wde-03 | Repudiation | Decisions named as the author's | medium | mitigate | Only the permission in ADR-0030 is named so, which is the author's explanation of later thoughts. The SUMMARY names what the plan proposes itself |
| T-wde-04 | Information disclosure | Unpublished drafts and words of the author | medium | mitigate | The dry read uses published replies only, and the SUMMARY quotes no draft and no words of the author |
| T-wde-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package is added. `npx` runs the version of prettier that the catalog pins for Spotless, and `check.py` uses the standard library of Python |
</threat_model>

<detectors>
- api-coverage: the detector answered `detected: false`. GitHub is only read to compare replies, so there is no coverage
  matrix.
- assumption-delta: skipped with `phase_unresolved`, because a quick task has no phase section in the roadmap.
- schema-gate: no ORM schema or migration file is touched, so no push task is needed.
- ai-integration: the change builds no AI system, so there is no AI-SPEC.md.
</detectors>

<source_audit>
| Source | Item | Covered by |
|---|---|---|
| GOAL | The skill says how to lead a dialogue in an upstream thread | Task 1, the section |
| GOAL | Each rule is checked against the threads of the maintainers | "What the study found", Task 2 for the SUMMARY |
| GOAL | One example for each rule | Task 1, `check.py` |
| GOAL | A rule that another text owns is cited and not repeated | "Rule owners", Task 1 |
| GOAL | The dry read tells the texts apart for each rule | Task 2 |
| Explanations 1 to 6 | Points 1 to 6 of the section | Task 1 |
| Explanation 7 | No point: outcome of the open question | "Decisions of this plan" |
| REQ | UPS-03 | Task 1 |
| RESEARCH, CONTEXT | None for this quick task | Not applicable |
</source_audit>

<verification>
- `check.py` exits with 1 at 3b666b54 and with 0 after Task 1.
- `git diff --name-only origin/main...HEAD` names the two files of `files_modified`, the files of this quick task's
  directory and what the orchestrator writes. It compares with the merge base, so it also holds after the lane took in
  `main`.
- No Kotlin, Gradle or build-logic file changes, so neither a module check nor a Qodana run is due.
</verification>

<success_criteria>
- An agent that comes back to an upstream thread finds the six points in one place and can follow each from its
  example.
- No text says again when an answer is due, how a text is ordered or how the people of one project write.
- The pull request asks the author no question and names the one condition that the plan proposes itself.
</success_criteria>

<output>
Create `.planning/quick/261229-wde-say-in-upstream-contribution-how-to-lead/261229-wde-SUMMARY.md` when done
</output>

<blocks>

<!-- block:patch -->
`````diff
diff --git a/.claude/skills/upstream-contribution/SKILL.md b/.claude/skills/upstream-contribution/SKILL.md
index 4f742fde..0e9dc884 100644
--- a/.claude/skills/upstream-contribution/SKILL.md
+++ b/.claude/skills/upstream-contribution/SKILL.md
@@ -87,6 +87,30 @@ record or the issue that prompted it.
   draft stage. Reason: a mention added by a later edit does not notify. Annotation names such as `@EventTag` stay in
   code spans, so that they never mention a user.

+## Replying in a thread
+
+Answer a maintainer response as ADR-0030 decides (part Texts for maintainers, bullets Answers to maintainer responses
+and Answer to an approach suggestion). The answer says what was tried or decided and answers every question, request or
+pending decision in the response. A reply reads like one of a person who went on thinking:
+
+- **Say what you did since.** When you come back with something new, do not start with the summary of an analysis. Say
+  that you looked further or thought again, and what you found: "I did some more digging on `box-impl` and learned two
+  new things" ([AxonIQ/AxonFramework#5387](https://github.com/AxonIQ/AxonFramework/pull/5387#discussion_r5084410954)).
+- **Post a later thought as a new reply.** Good ideas often come after the answer is posted. The
+  [second reply in a thread of #5338](https://github.com/AxonIQ/AxonFramework/pull/5338#discussion_r5087733955) came 25
+  minutes after the first, which stayed as it was. Edit a published reply to correct a wrong statement or to add a
+  person it forgot, while nobody has answered it, and never for a new thought.
+- **Do not be categorical when you change your opinion.** Write "I gave the extra read too much weight", as that second
+  reply does, and not "my earlier answer was wrong".
+- **Explain enough to follow without the links.** A link supports what you say and never replaces it. The reply on
+  `box-impl` says what this method does, with an example, before it links the design document that lists it.
+- **Leave the decision with the other person.** Propose and ask. The second reply on #5338 suggests one sentence for the
+  Javadoc and ends with "What do you think?" Never press, and never mention that somebody has not answered. Offer
+  nothing that nobody needs, and no follow-up work before somebody asks for it.
+- **Keep apart who said what.** Name the people who took part, and never let your own conclusion read as theirs. A
+  [reply on #5437](https://github.com/AxonIQ/AxonFramework/pull/5437#discussion_r5084534236) says that Mateusz confirmed
+  the behaviour on the forum, and draws its own conclusion in the next sentence.
+
 ## Size and scope of a fix pull request

 One human maintainer reviews the pull request, so the measure is how fast that person understands it. Every line either
@@ -434,7 +458,4 @@ that it was asked for.
   request steps" says, before the review starts.
 - Watch only short expected events: the own pull request's CI and merge, or a bot review right after a push. Stop
   watching a pull request that only awaits maintainers, and check it when the author mentions it or asks for a status.
-- Answer a maintainer response as ADR-0030 decides (part Texts for maintainers, bullets Answers to maintainer
-  responses and Answer to an approach suggestion). The answer says what was tried or decided and answers every
-  question, request or pending decision in the response. The record logs the response and each answer with their dates
-  and links, as UP-0003 does.
+- The record logs each maintainer response and each answer to it with their dates and links, as UP-0003 does.
diff --git a/docs/adr/0030-upstream-publication-after-reviews-and-approval.md b/docs/adr/0030-upstream-publication-after-reviews-and-approval.md
index 05b8d9fc..34357181 100644
--- a/docs/adr/0030-upstream-publication-after-reviews-and-approval.md
+++ b/docs/adr/0030-upstream-publication-after-reviews-and-approval.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-28"
+date: "2026-12-29"
 decision-makers:
   [
     "repository author (decisions of 2026-11-25 to 2026-12-12 in the section Publication (UPS-03) of ADR-0013 and its amendments, moved by quick task 261216-ano, 2026-12-16)",
@@ -130,8 +130,9 @@ texts went to the author.
   a try") or a decision that awaits the author's confirmation. A response with none of these needs no answer. When the
   outcome takes noticeable time, a short acknowledgment follows soon after the response, thanking the maintainer and
   naming the next step, and the outcome, such as an experiment result or a decision, follows in a later comment;
-  otherwise the response gets one answer. No answer states the obvious: a thank-you without content is not posted, and
-  neither is what a cross-reference already shows in the issue, such as a pull request that says "Resolves #N". Why: on
+  otherwise the response gets one answer. A thought that comes after the answer may follow in a further reply (author
+  decision of 2026-12-29). No answer states the obvious: a thank-you without content is not posted, and neither is what
+  a cross-reference already shows in the issue, such as a pull request that says "Resolves #N". Why: on
   AxonIQ/axoniq-framework#811 (UP-0003) a maintainer's reply of 2026-11-23 asked the author to try a suggestion and
   invited a pull request; the record was updated on 2026-11-24, but the issue stayed unanswered until 2026-11-28, when
   the experiment the reply waited for was done.
@@ -369,3 +370,5 @@ reports once a record leaves `open` ([ADR-0013](0013-upstream-records-and-workar
   repeated here. The list and the steps are in the upstream-contribution skill.
 - Update of 2026-12-28 (quick task 261228-v78): a local review runs with the automatic update of the CodeRabbit CLI
   turned off, and the version check stays. The command is in the upstream-contribution skill.
+- Update of 2026-12-29 (quick task 261229-wde): the author decided on 2026-12-29 that a thought that comes after the
+  answer to a maintainer may follow in a further reply. How such a reply reads is in the upstream-contribution skill.
`````
<!-- /block:patch -->

<!-- block:check.py -->
`````python
"""Compares the examples of the section "Replying in a thread" with the published replies. It only reads GitHub."""

import datetime
import json
import pathlib
import subprocess

SKILL = pathlib.Path(".claude/skills/upstream-contribution/SKILL.md").read_text(encoding="utf-8")
FAILED = []


def check(name, holds):
    print("ok  " if holds else "FAIL", name)
    if not holds:
        FAILED.append(name)


def reply(number):
    path = f"repos/AxonIQ/AxonFramework/pulls/comments/{number}"
    done = subprocess.run(["gh", "api", "--method", "GET", path], capture_output=True, text=True, check=True)
    return json.loads(done.stdout)


def time(text):
    return datetime.datetime.fromisoformat(text.replace("Z", "+00:00"))


_, found, rest = SKILL.partition("\n## Replying in a thread\n")
check("the skill has the section", bool(found))
section = " ".join(rest.partition("\n## ")[0].split())


def quoted(text, body):
    check(f"the section and the reply say: {text}", text in section and text in " ".join(body.split()))


def linked(number):
    check(f"the section links {number}", f"#discussion_r{number})" in section)
    return reply(number)


digging = linked(5084410954)["body"]
quoted("I did some more digging on `box-impl` and learned two new things", digging)
check("the method is explained before the link", -1 < digging.find("for example a `UUID`") < digging.find("](http"))

second, first = linked(5087733955), reply(5087450360)
quoted("I gave the extra read too much weight", second["body"])
quoted("What do you think?", second["body"])
check("both replies stand in one thread", second["in_reply_to_id"] == first["in_reply_to_id"])
gap = time(second["created_at"]) - time(first["created_at"])
check("25 minutes lie between them", gap.total_seconds() // 60 == 25)
check("the first reply was never edited", first["updated_at"] == first["created_at"])

value = linked(5084534236)["body"]
check("Mateusz is named before the conclusion", -1 < value.find("Mateusz confirmed") < value.find("So the Javadoc"))

raise SystemExit(1 if FAILED else 0)
`````
<!-- /block:check.py -->

</blocks>
