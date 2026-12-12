---
created: 2026-12-01T03:42:08.224Z
title: Turn the reader gate into a check of the narrative for documentation and new upstream texts
area: tooling
severity: major
files:
  - scripts/adr/reader-test.sh
  - scripts/adr/test-reader-test.sh
  - docs/templates/adr.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - .planning/notes/explain-from-simple-to-complex.md
  - .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md
completed: 2026-12-12
status: completed
---

## Problem

`scripts/adr/reader-test.sh` (plans 03-30 to 03-32, UAT gap G-03-116) is the only tool that tests whether an
explanation reaches its reader: three fresh reader agents retell a text, three judge agents check the retellings
against a points checklist, and a majority rule decides. It is wired to one shape (the `### Coming from aggregates`
subsection of an ADR, a `points-NNNN` block in a plan file, a reader who knows Axon Framework 4 aggregates), and it
measures the wrong thing for the problem we actually have: it checks that the key points are retold and that no term
stays unexplained, so a wall of correct, defined terms passes. The real failure is the narrative: texts that do not
start from what the reader knows, do not answer the reader's first question, and bring in ideas before the story needs
them (note `.planning/notes/explain-from-simple-to-complex.md`, decision (b), 2026-12-12).

## Solution

- Make the gate document-agnostic (for example under `scripts/docs/`): a Markdown file or section, a reader-definition
  file and a points file as inputs; keep the isolation (`--tools ""`, `--safe-mode`, `--no-session-persistence`, a
  temporary working directory), the schema-checked answers and the majority rule, and keep `scripts/adr/reader-test.sh`
  as a thin wrapper or migrate its callers (template, ROADMAP DOC-03 row) in the same change.
- Measure the narrative: what the reader understood after the first paragraph, whether the reader's first question
  (does this concern me, and how much) is answered at the start, where the reader lost the thread, and which idea came
  before the text had led up to it.
- Reader presets for documentation (a developer coming from Axon Framework 4 aggregates, a newcomer to the project) and
  for a new upstream topic or issue (a maintainer who did not see our work); the points of an upstream text are nearly
  standard: what happened, who meets it, how much it matters, what is asked.
- Calibrate on the examples of the note before relying on it: the first versions of AxonIQ/AxonFramework#5379 and
  open-gsd/gsd-core#7162 must fail, the README lead and forum topic 6865 must pass; fix these rules before any run.
- Amend ADR-0013 so that a new upstream topic or issue, and the body of a large upstream pull request, pass the gate
  before the author sees the draft; replies in running discussions do not.
- Carry the shell tests over and extend them to the new inputs. Address the open review findings on the current script
  if they are still deferred.

## Outcome (2026-12-12)

Dropped, not done.

- Quick task 261212-qvx built the document-agnostic gate and calibrated it. The calibration failed in both rounds: the
  readers lost the thread in the two good texts (the README lead and forum topic 6865) and in neither bad one (the
  first-posted body of AxonIQ/AxonFramework#5379 and the long draft of open-gsd/gsd-core#7162), so every text failed.
- The author decided that no check may let a model decide whether a text is clear, and that the clarity of a text is
  confirmed by the author alone.
- Quick task 261212-vcw removed the ADR reader test and recorded the rule for the reader-role reviews in ADR-0013
  (second amendment of 2026-12-12) and `docs/tooling.md` "Reviews": they give findings only, never a verdict.
- The evidence is in the 261212-qvx SUMMARY and its `calibration/result.json`.
