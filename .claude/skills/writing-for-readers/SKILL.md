---
name: writing-for-readers
description: Writing discipline for every text a person reads, told as a story from what the reader knows to what is new instead of a wall of correct terms and analysis. Use it before drafting, rewriting or reviewing an upstream issue, comment, forum post, pull request body or maintainer reply, a README or documentation page, an ADR section for readers or a decision document for the author, and when writing or applying the reader role of a review brief.
---

# Writing for readers

Follow this skill for every text that a person reads, from the first draft to the check before anyone sees it. It holds
the order of a text for readers and the reader pass of the reviews. Facts and publication rules live elsewhere.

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

Two texts whose order works. The README lead opens with two students who press Subscribe for the last free seat, goes
through what an Axon Framework 4 reader knows and where it breaks, and names DCB only when the story needs it. Forum
topic 6865 (UP-0032) says why the answer was needed, gives the root problem in one paragraph, groups the cases by
meaning and ends with one clear question.

## Before drafting

Write one line for yourself, not into the text: who reads, what they already know, why they read and what they will ask
first. Then list the facts the reader needs, and write from that list, not from the order of the work. Before the first
sentence of the text, sketch the detail tree from that list: the top level, and for a complex problem the next (point 6
of the pattern). When the reader's first question has no answer yet, such as when and how often a user meets a problem
through the public entry points of a project, find it out first (for a defect, a check through those entry points)
instead of drafting around the gap. Reason: the first version of AxonIQ/AxonFramework#5379 could not say who meets the
hang, because nobody had checked yet; a rewrite of that text alone opened with the symptom but still not with who meets
it (quick task 261212-e7v). It is also too early to write when the problem cannot be said in one plain sentence. Typical
readers are a maintainer who has not seen the problem, a developer who knows Axon Framework 4 aggregates, and the author
who decides between options.

## The pattern

1. Enter through what the reader sees or knows: a scene, a symptom, their own task. Never open with versions, a test or
   a walk through the code.
2. The first paragraph says in plain words what happens, whom it concerns and how much. It names the cause too when the
   cause fits into one plain sentence next to its effect.
3. Bring new ideas one at a time, each when the story cannot move on without it. Every term is known to the reader or
   explained where it first appears, in words the reader already has. Say what the code does and not your own name for a
   mechanism: "the call can throw an exception, and nothing handles it" instead of "that call is not covered by the
   fallback", which a draft of AxonIQ/AxonFramework#5446 said. Details go further down or into the record.
4. The analysis, the evidence chains and the history of the work are working material, not the text. They stay in the UP
   record or the planning artifacts, and the text carries at most one pointer to them.
5. Length is not the measure; completeness and clarity of the meaning are. An addition that makes the meaning fuller or
   clearer for the reader belongs even when the text grows, as the full scope did in topic 6865. An addition that
   explains what the reader knows, repeats what follows from the rest, only proves what the reader already accepts, or
   retells how the work was done, does not. Reason: the drafts of AxonIQ/AxonFramework#5446 showed the maintainers how
   to declare a bean and ended with paragraphs that followed from the text above them.
6. Lay out the detail as a tree, from general to specific: the detail tree. A reader holds about 5-7 details at once, so
   the text, and every section of it, opens with its top level of about 5-7 points and, where the problem needs it, goes
   one level down, again about 5-7 points per step, and so on down the tree. A longer list splits into labelled groups,
   each label a point of the level above. The count measures attention: it limits the points at one level, never the
   length of the text, which point 5 leaves to the meaning.

   How deep the tree goes follows from the problem. One level is enough to explain a simple problem, so the text ends
   there, without headings. When the problem is complex and its explanation does not fit into one section on which the
   reader can keep the focus, the text unfolds step by step from general to specific, and every part, the problem
   included, stands under a heading of its own. A form that the text follows, such as an issue template, keeps its
   headings in both cases. Reason: on 2026-12-26 the author found the structured draft of a pull request body redundant
   for a simple change and preferred it for a complex one.

## By kind of text

- Reply in a running thread: the first sentence answers the question that was asked. Never retell what the thread
  already knows.
- README or documentation page: choose the kind of page first (tutorial, how-to, reference or explanation, as Diataxis
  names them) and do not mix them. The README lead is an explanation that opens with a scene.

Issues, topics and replies are read in order, while site pages and long ADRs are skimmed. Only the headings of the
skimmed texts need to answer the reader's questions.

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
   does every longer list come in labelled groups (the detail tree)? Does a text on a simple problem stop after one
   level, without headings of its own? Does one whose explanation does not fit into one section on which the reader can
   keep the focus unfold step by step, with every part under a heading?

## Reader pass in the reviews

Paste this brief and fill `<reader>` and `<text>`:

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

Never add a remark about the size of the text or a target size to the request.

The author's agent judges every finding of the reader pass by the meaning rule of ADR-0044:

- Accept an addition when the finding names an open question of the reader that the text leaves unanswered, such as the
  scope of a problem (forum topic 6865 of UP-0032).
- Decline an addition that only proves what the reader already accepts, adds an evidence chain or retells the work.
  Point 4 keeps those in the record.
- Accept a cut that the reader would not miss.
- Accept a regrouping that gives the reader the top level before the details (point 6), because it moves and groups
  what is there and adds no analysis.

## Not this skill

- No length norms (ADR-0044). The about 5-7 of the detail tree counts the points at one level of the tree, never
  words, sentences, paragraphs or the length of a text.
- It is not a style or AI-tell checker.
- It holds how to write only, not facts, publication steps or form rules.
- It does not triage the findings of the fact pass: ADR-0030 and ADR-0044 own that triage.

## Sources

Ideas adapted and paraphrased; no text is copied from any of them.

- Google Technical Writing: audience, paragraphs and large documents (developers.google.com/tech-writing).
- The plain language guide of digital.gov: organize, and paraphrase testing.
- Simon Tatham, "How to Report Bugs Effectively": symptoms before diagnosis.
- Diataxis (diataxis.fr): explanation as its own kind of page.
- Kasmik004/clear-technical-writing (MIT): the reader line, concrete before abstract, glosses built from the reader's
  words, and that clear is not short.
- MikeWinsGithub/writing-for-humans: a final draft written apart from the work that solved the problem.
- The Reader Testing stage of the `doc-coauthoring` skill of anthropics/skills and the `reader-reviewer` of
  EveryInc/compound-writing: the cold read.
