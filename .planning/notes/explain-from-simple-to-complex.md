---
title: Explain from simple to complex for a human reader
date: 2026-12-12
context: /gsd-explore session after the upstream replies of 2026-12-11
---

# Explain from simple to complex for a human reader

## Problem

The agent's texts for people come out mechanistic and technical: a wall of correct terms and analysis instead of a
story that starts from what the reader knows and builds up. Two causes work together:

- The agent writes from its own work: it has just read the code and run the tests, so it presents what it learned in the
  order it learned it.
- The reviews push the wrong way. The fresh agent and Codex check facts and completeness, so a finding such as "this
  claim needs evidence" adds analysis; neither asks whether a reader understands, after the first paragraph, what this
  is about and how much it matters. The first draft of the GSD issue on `type="tracer"` grew into an analysis through
  two review rounds this way.

The reader gate (`scripts/adr/reader-test.sh`) does not catch it either: it checks that readers retell the key points
and that no term stays unexplained, so a wall of defined terms passes.

## Examples

Good:

- The README lead paragraph: it opens with a scene anyone understands (two students press Subscribe for the last free
  seat), goes through what the reader already knows (Axon Framework 4 aggregates) and where it breaks, and only then
  introduces the new idea; the name DCB comes when the story needs it.
- Forum topic 6865 (UP-0032): it opens with why the author needed the answer, gives the root problem in one paragraph,
  groups the cases by meaning, each with mechanism and then effect, and ends with one clear question.

Bad:

- The first version of AxonIQ/AxonFramework#5379 (UP-0026): it opened with technical conditions (decoration orders
  between `Integer.MIN_VALUE + 100` and `Integer.MIN_VALUE + 1000`), then a unit test of `AsyncRetryScheduler`, then a
  line-by-line analysis. The maintainer answered that the LLM explains "extremely technically", does not reason "from
  the edges that an Axon Framework user would actually touch", and that the wall of text made it hard to tell whether
  the problem was big or small.
- The first draft of open-gsd/gsd-core#7162 (UP-0031): a root-cause analysis with many source links and the history of
  our runs, where the issue form asked for what was run, what happened and what was expected. The published version is
  a plain user report with one pointer to the likely place.

## Pattern of a good text

1. The reader enters through what they see or know: a scene, a symptom, their own task, not the inner workings of the
   code.
2. The reader's first question is answered at once: does this concern me, and how much.
3. New ideas come one at a time, each when the story cannot move on without it; details go further down or into the
   record.
4. The analysis is the agent's working material, not the text: it stays in the UP record or the planning artifacts,
   and the text carries at most a pointer to it.
5. Length is not the measure, completeness and clarity of the meaning are. An addition that makes the meaning fuller or
   clearer for the reader belongs in the text even when it makes the text longer, as the full scope did in topic 6865;
   an addition that only proves what the reader already accepts, or retells how we worked, does not.

## Decision

- (a) A writing discipline for every text a person reads: a project skill with the pattern above and a check before a
  draft is shown, and a reader role in the briefs of the fresh-agent and Codex reviews (what is clear after the first
  paragraph, where the thread is lost, what can go). Every review finding is judged by one question: does the change
  make the meaning fuller or clearer for the reader. There is no length norm.
- (b) A measured reader gate, as `reader-test.sh` does today but aimed at the narrative, for the critical texts:
  documentation (README, the Phase 13 site pages, the ADR sections for readers) and new upstream topics and issues;
  for an upstream pull request body only when the pull request is large. Replies in running discussions (maintainer
  answers, CodeRabbit replies) get (a) only (dropped on 2026-12-12, see Update of 2026-12-12).

## Plan

1. Quick task for (a): todo `2026-12-12-add-a-writing-skill-for-texts-people-read.md`.
2. Quick task with `--validate` for (b): todo `2026-12-01-generalize-the-reader-gate-beyond-adrs.md`, rewritten for this
   aim (dropped on 2026-12-12, see Update of 2026-12-12).
3. The todo on cited sources in the reader test is closed: it treated a symptom of one case.
4. Then the batch of the three tooling todos (identifier checks by resolved types, the non-English lint step, deletions
   in `gsd query commit`).

## Update of 2026-12-12

- Decision (b) was tried by quick task 261212-qvx and dropped after its calibration failed: the model readers lost the
  thread in the README lead and forum topic 6865, which the author holds as good, and in neither bad text.
- The author decided that no check may let a model decide whether a text is clear, and that the clarity of a text is
  confirmed by the author alone.
- Decision (a) stays, with the reader pass giving findings only, never a verdict (ADR-0013, second amendment of
  2026-12-12).
- Quick task 261212-vcw removed the ADR reader test that the Problem section names.
