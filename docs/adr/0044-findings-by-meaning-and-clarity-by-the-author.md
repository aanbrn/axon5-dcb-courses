---
status: "accepted"
date: "2026-12-23"
decision-makers: ["repository author (decisions of 2026-12-12, recorded by quick tasks 261212-e7v and 261212-vcw)"]
---

# ADR-0044: Review findings on texts people read are judged by their meaning, and only the author confirms clarity

## Context and Problem Statement

The repository produces texts that people read. Some leave it: an upstream issue draft, a comment, a forum post or a
pull request text. Others stay: an ADR section, a page of the repository's own documentation and a decision document for
the author. An agent drafts them, a fresh agent and Codex review them, and the author reads them last.

Every review returns findings, so two things need a rule: which findings change a text, and who decides that a text is
clear. Two events showed the need. On 2026-12-11 a review brief that asked for evidence grew the issue draft of UP-0031
into a source analysis. A gate in which model readers and judges decided whether a text is clear, calibrated on four
texts, could not tell the good texts from the bad ones.

The question is how a review finding on any text that people read is judged, and who confirms that the text is clear.

## Decision Drivers

- One rule for every text that people read, whether it leaves the repository or not.
- No model decides whether a text is clear.

## Considered Options

- Review findings on a text that count when they make the meaning fuller or clearer (chosen), versus findings that only
  correct facts and never grow the text.
- Reviews that give findings only, with the author confirming that a text is clear (chosen), versus a gate in which
  model readers and judges decide whether a text is clear.

## Decision Outcome

Chosen options: "review findings on a text that count when they make the meaning fuller or clearer" and "reviews that
give findings only, with the author confirming that a text is clear", because a review then neither grows a text into an
analysis nor cuts what its reader needs, and no model verdict stands in for the author's reading. Each rule below
carries the dated event that prompted it.

- **Findings judged by their meaning.** One rule judges every review finding on a text that people read: an upstream
  issue draft, comment, forum post or pull request text, and equally a decision document, an ADR section or a
  documentation page. A finding counts when the change makes the meaning fuller or clearer for the reader, with no
  length norm in either direction. The analysis, the evidence chains and the history of the work stay in the record.
  Why: on 2026-12-11 the issue draft of UP-0031 grew into a source analysis through two review rounds whose brief asked
  for evidence, and the author asked for a plain problem description. An evidence chain does not make the meaning
  clearer for a user who hit the problem, so the rule rejects it. It also keeps an addition that a reader needs, such as
  the scope of a problem (UP-0032 on 2026-12-11, whose forum topic named every gray zone so that the maintainers saw the
  full scope).
- **Clarity confirmed by the author alone.** No check, review or gate lets a model decide whether a text is clear. The
  reader-role reviews by Claude (the fresh agent) and Codex give findings only, never a verdict, on every text they
  cover: upstream issue, comment, forum post and pull request drafts, decision documents, ADR sections for readers and
  documentation pages. The clarity of a text is confirmed by the author alone, when the author reads it. The author's
  agent still judges each finding by the meaning rule above. Why: a gate in which model readers and judges decided
  whether a text tells its story was calibrated on four texts. Two the author holds as good: the README lead and forum
  topic 6865 (UP-0032). Two are bad: the first-posted body of AxonIQ/AxonFramework#5379 (UP-0026) and the long draft of
  open-gsd/gsd-core#7162 (UP-0031). In both calibration rounds the readers counted one to six lost-thread quotes per
  invocation on the good texts and none on the bad ones, so the gate failed all four. Its opening judge, the one
  condition that told a bad text apart, failed only the #5379 body and passed the #7162 draft, which is too little to
  rely on. The same decision removed the ADR reader test of DOC-03 (`scripts/adr/reader-test.sh` and its shell test),
  whose readers and judges also decided clarity. `scripts/adr/check-coming-from-aggregates.sh` stays, because it checks
  by fixed rules and no model judges anything there.

### Consequences

- Good, because one rule judges the findings on every text people read, so a review neither grows a text into an
  analysis nor cuts what its reader needs.
- Good, because no model verdict passes or blocks a text, after a calibrated gate of model readers and judges failed on
  all four texts it was tried on.
- Bad, because the clarity of every text waits for the author's reading, which no check replaces.

### Confirmation

No build check or review gate confirms either rule, and none may confirm the second. The author's agent applies the
meaning rule to each finding that a review returns, and the author confirms the clarity of a text by reading it.

## More Information

- Until 2026-12-16 these rules were part of ADR-0030, which took them over from the two amendments of 2026-12-12 to
  ADR-0013 on the same day. Quick batch 261216-nec moved them here because they cover texts that never leave the
  repository (ADR-0029, rule 1). This ADR supersedes that part of ADR-0030. The rules are stated in their current form,
  and no decision changed.
- Updated on 2026-12-23 (quick task 261223-cbe): no decision changed. The script that checks the
  `Coming from aggregates` subsection of an ADR is named `scripts/adr/check-coming-from-aggregates.sh`, after the one
  subsection that it checks.
- Decisions: the author decisions of 2026-12-12, recorded by quick tasks 261212-e7v (the meaning rule) and 261212-vcw
  (the clarity rule).
