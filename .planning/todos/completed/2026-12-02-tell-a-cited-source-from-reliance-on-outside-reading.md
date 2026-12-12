---
created: 2026-12-02T15:05:55.052Z
title: Tell a cited source from reliance on outside reading in the reader test
area: tooling
severity: minor
files:
  - scripts/adr/reader-test.sh
  - scripts/adr/test-reader-test.sh
  - .planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md
  - .planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md
---

## Problem

The reader test counts any sentence a reader quotes as an `outside_references` entry once two of three readers quote
it, whether the sentence makes the text depend on outside reading or only cites where an idea comes from. In quick task
261202-tld the final README lead (commit 9c11332) passed round r3 but failed round r2 on the same text: two of three
readers listed the attribution sentences "Sara Pellegrini introduced the technique, named later, in her 2023 article
series ..." and "dcb.events describes the technique and lists libraries implementing it" as outside references, while
only one reader did in r1 and r3. Readers of earlier rounds (261202-kmv, 261202-p44) had asked for exactly this
attribution, so the instrument penalises a text for answering its readers. The verdict on a cited source is therefore
a matter of sampling, not of the text.

## Solution

Apply the 261202-ryw approach, which fixed the same flaw for `unexplained_terms`: for each quoted outside reference, a
follow-up asks the reader whether understanding the text needs the outside source and what the text would have to say
instead; a separate judge, which sees only the reader's own words, decides whether the reference counts; a malformed or
missing answer keeps it counted. Fix the calibration rules before any run: N1 (the pre-eq0 lead) must still fail on
"inspired by the article Killing the Aggregate" in every run; an explained lead with a pure attribution must not fail
on it; no ADR that uses the script gets worse on a re-verdict of the same raw answers. Test first in
`scripts/adr/test-reader-test.sh`, then calibrate, and only then change `scripts/adr/reader-test.sh`.

## Outcome (2026-12-12)

Closed without a change. The flaw is real (round r2 of quick task 261202-tld) but it treats a symptom of one case, in
which a source article to cite happened to exist. The underlying problem is the narrative of the text, not the
counting of outside references; the note `.planning/notes/explain-from-simple-to-complex.md` records the decision, and
the rewritten todo `2026-12-01-generalize-the-reader-gate-beyond-adrs.md` aims the reader gate at the narrative.
