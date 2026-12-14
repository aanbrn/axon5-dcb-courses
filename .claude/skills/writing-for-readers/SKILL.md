---
name: writing-for-readers
description: Writing discipline for every text a person reads, told as a story from what the reader knows to what is new instead of a wall of correct terms and analysis. Use it before drafting, rewriting or reviewing an upstream issue, comment, forum post, pull request body or maintainer reply, a README or documentation page, an ADR section for readers or a decision document for the author, and when writing or applying the reader role of a review brief.
---

# Writing for readers

Follow this skill for every text that a person reads, from the first draft to the check before anyone sees it. It holds
the order of a text for readers and the reader pass of the reviews. Facts and publication rules live elsewhere.

## Start here

- `upstream-contribution` holds the upstream rules and facts on top of ADR-0013. This skill never repeats them.
- The shapes are `docs/templates/upstream-issue.md` and `docs/templates/doc-page.md`. The commands of the review passes
  are in `docs/tooling.md`, section "Reviews".
- No check lets a model decide whether a text is clear. The check below and the reader pass give findings only, never a
  verdict, and the clarity of a text is confirmed by the author alone (ADR-0013, second amendment of 2026-12-12).

## Why

An agent writes what it learned in the order it learned it, right after reading the code and running the tests. The
result is a wall of correct terms and analysis. Reviews that check facts and completeness then add more analysis, and
none of them asks whether a reader knows after the first paragraph what the text is about and how much it matters.

- UP-0026: the first version of AxonIQ/AxonFramework#5379 opened with versions, a unit-level reproduction of
  `AsyncRetryScheduler` and a line-by-line analysis. On 2026-12-07 the maintainer answered that it explained the problem
  in very technical terms, not from the parts of Axon Framework that a user touches, and that its length made it hard to
  tell whether the problem was big or small. Reason: UP-0026, the record of the answer.
- UP-0031: the draft of open-gsd/gsd-core#7162 grew into a source analysis with the history of our runs through two
  review rounds whose brief asked for evidence, until a plain user report replaced it. Reason: UP-0031, 2026-12-11.
- UP-0035: the Solution, Behavior change and Verification sections of the detekt pull request draft were long flat
  lists of implementation details, and no review round, fact pass or reader pass, flagged them. Rewritten top level
  first, they read much clearer to the author: Solution gives the idea of the fix, then its three guard conditions, then
  the mechanism; Behavior change a one-sentence summary, then the cases grouped by where a version is set; Verification
  the three ways of checking, then one labelled list for each. Reason: UP-0035, section Pull request draft, 2026-12-14.

Two texts that work. The README lead opens with two students who press Subscribe for the last free seat, goes through
what an Axon Framework 4 reader knows and where it breaks, and names DCB only when the story needs it. Forum topic 6865
(UP-0032) says why the answer was needed, gives the root problem in one paragraph, groups the cases by meaning and ends
with one clear question.

## Before drafting

Write one line for yourself, not into the text: who reads, what they already know, why they read and what they will ask
first. Then list the facts the reader needs, and write from that list, not from the order of the work. Before the first
sentence of the text, sketch the detail tree from that list: the top level, and under each point its next level (point 6
of the pattern). When the reader's first question has no answer yet, such as when and how often a user meets a problem
through the public entry points of a project, find it out first (for a defect, a check through those entry points)
instead of drafting around the gap. Reason: the first version of AxonIQ/AxonFramework#5379 could not say who meets the
hang, because nobody had checked yet; a rewrite of that text alone opened with the symptom but still not with who meets
it (quick task 261212-e7v). Typical readers are a maintainer who has not seen the problem, a developer who knows Axon
Framework 4 aggregates, and the author who decides between options.

## The pattern

1. Enter through what the reader sees or knows: a scene, a symptom, their own task. Never enter through the inner
   workings of the code.
2. The first paragraph carries the reader's entry point and tells the reader whether and how much the text concerns
   them. A fix, a cause found in the code or a verdict never opens the text.
3. Bring new ideas one at a time, each when the story cannot move on without it. Every term is known to the reader or
   explained where it first appears, in words the reader already has. Details go further down or into the record.
4. The analysis, the evidence chains and the history of the work are working material, not the text. They stay in the UP
   record or the planning artifacts, and the text carries at most one pointer to them.
5. Length is not the measure; completeness and clarity of the meaning are. An addition that makes the meaning fuller or
   clearer for the reader belongs even when the text grows, as the full scope did in topic 6865. An addition that only
   proves what the reader already accepts, or retells how the work was done, does not.
6. Lay out the detail as a tree, from general to specific: the detail tree. A reader holds about 5-7 details at once,
   so the text, and every section of it, opens with its top level of about 5-7 points, then goes one level down, again
   about 5-7 points per step, and so on down the tree. A longer list splits into labelled groups, each label a point of
   the level above. The count measures attention: it limits the points at one level, never the length of the text,
   which point 5 leaves to the meaning.

## By kind of text

- Upstream issue: the symptom as a user meets it, what was run, what was expected, the steps and the output, and at most
  one pointer to the likely place. ADR-0013 and the form of the target project decide the headings, and the scenario
  opens the first free-text field of a form.
- Forum topic: why the answer is needed, the problem underneath in one paragraph, cases grouped by meaning with the
  mechanism first and then the effect, and one clear question.
- Pull request body: the shape that `upstream-contribution` names. Its first paragraph says what a user of the project
  gains.
- Reply in a running thread: the first sentence answers the question that was asked. Never retell what the thread
  already knows.
- README or documentation page: choose the kind of page first (tutorial, how-to, reference or explanation, as Diataxis
  names them) and do not mix them. The README lead is an explanation that opens with a scene.
- ADR section for readers: the "Coming from aggregates" subsection opens with a scenario (`docs/templates/adr.md`).

Issues, topics and replies are read in order, while site pages and long ADRs are skimmed. Only the skimmed texts need
headings that answer the reader's questions.

## Check before showing a draft

Answer each question with yes or no on the draft itself, read as the reader of the line above. Fix every no before
anyone sees the draft.

1. After the first paragraph, does the reader know what this is about, whether it concerns them and how much?
2. Does every new idea arrive where the story needs it?
3. Would a person who merely hit the problem, or a reader who only wants the idea, need every sentence? Cut each one
   they would not.
4. Is every analysis, evidence chain, source link and history of our runs cut or reduced to one pointer?
5. Does every addition make the meaning fuller or clearer, and would the reader miss nothing that was cut?
6. Is every term known to the reader or explained where it first appears?
7. Does the text, and every section of it, give its top level before any detail, with about 5-7 points per level, and
   does every longer list come in labelled groups (the detail tree)?

The reader pass below finds more in a text that matters and, like this check, gives no verdict.

## Reader pass in the reviews

The fresh agent and Codex each run it as a separate run from the fact check, with the text and one reader line and
nothing else: no repository, no records, no account of the work. The commands are in `docs/tooling.md`, section
"Reviews". The pass gives findings only, never a verdict, and the author alone confirms that the text is clear. Paste
this brief and fill `<reader>` and `<text>`:

```text
Read the text below once, from the top, as this reader: <reader>. You have nothing else: no repository, no records, no
other context. Answer in the order you read, and quote the text for every point.
1. After the first paragraph, in your own words: what is this about, does it concern you, and how much does it matter?
2. Where did you lose the thread? Quote the sentence and say what you lacked there: a term, a step, or why you should
care.
3. Which sentences or paragraphs could go without you missing anything?
4. Which term or reference did you have to guess?
5. Where did a section or a list give you more parts at once than you could keep in mind, before telling you what its
main parts are? Quote where it starts.
Report only these five kinds of finding. Do not check facts, ask for evidence or review the style.
Give no overall verdict on whether the text is clear or ready.
The text: <text>
```

A Codex request appends the two sentences that `docs/tooling.md` requires of every Codex request. Never add a remark
about the size of the text or a target size to either request.

Triage is one rule for every kind of text, an upstream issue draft included (ADR-0013, amendment of 2026-12-12). The
author's agent judges every finding of the fact pass and of the reader pass by one question: does the change make the
meaning fuller or clearer for the reader, with no length norm in either direction.

- Accept an addition when the finding names an open question of the reader that the text leaves unanswered, such as the
  scope of a problem (forum topic 6865 of UP-0032).
- Decline an addition that only proves what the reader already accepts, adds an evidence chain or retells the work.
  Point 4 keeps those in the record.
- Accept a cut that the reader would not miss.
- Accept a regrouping that gives the reader the top level before the details (point 6), because it moves and groups
  what is there and adds no analysis.

## Not this skill

- No length norms: no counts of words, sentences or paragraphs, in either direction. The about 5-7 of the detail tree
  counts the points at one level of the tree, never words, sentences, paragraphs or the length of a text.
- It is not a style or AI-tell checker.
- Facts, publication steps and the upstream form rules stay in `upstream-contribution` and ADR-0013.
- It is no clarity gate: neither its check nor the reader pass decides that a text is clear, the author does.

## Sources

Ideas adapted and paraphrased; no text is copied from any of them.

- Google Technical Writing: audience, paragraphs and large documents (developers.google.com/tech-writing).
- The plain language guide of digital.gov: organize, and paraphrase testing.
- Simon Tatham, "How to Report Bugs Effectively": symptoms before diagnosis.
- The bug writing guidelines of Mozilla: steps, expected and actual results, facts apart from speculation.
- Diataxis (diataxis.fr): explanation as its own kind of page.
- Kasmik004/clear-technical-writing (MIT): the reader line, concrete before abstract, glosses built from the reader's
  words, and that clear is not short.
- MikeWinsGithub/writing-for-humans: a final draft written apart from the work that solved the problem.
- The Reader Testing stage of the `doc-coauthoring` skill of anthropics/skills and the `reader-reviewer` of
  EveryInc/compound-writing: the cold read.
