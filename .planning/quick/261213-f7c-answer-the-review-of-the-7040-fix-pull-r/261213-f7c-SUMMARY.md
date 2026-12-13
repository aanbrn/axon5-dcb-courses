---
phase: quick-261213-f7c
plan: 01
subsystem: upstream-records
tags: [upstream, gsd-core, ADR-0013, UP-0025]
requires: []
provides:
  - "The changes-requested review of the #7040 fix pull request answered with eight commits, a new body and a reply, and the review re-requested"
affects: [upstream-contribution, writing-for-readers]
status: complete
tech-stack:
  added: []
  patterns: ["probe builds of the merge base and the published head before choosing a fix", "fact check and cold reader pass of the reply before approval"]
key-files:
  created: []
  modified:
    - docs/upstream/0025-gsd-claude-md-auto-false-manual-edit.md
key-decisions:
  - "Minor 1 fixed by leaving sections that already hold their persisted form as they are, plus one shared prior function (markdownWritePrior); the remaining false-edited cases are documented as a limit (option B)"
  - "The Project fallback of another runtime and a missing end marker are answered by the Contract, not fixed"
  - "An exact answer needs a fingerprint in the start marker; that is the todo of 2026-12-13 and a separate upstream issue"
---

# Quick task 261213-f7c: answer the review of the #7040 fix pull request

Upstream branch `fix/7040-auto-unedited-sections` went from `a36ac28eb5` to `03712c37e` with eight commits answering the
three Minor findings. Two review rounds (fresh agent, Codex, local CodeRabbit), a focused Codex check, a final CodeRabbit
run with no new findings, a fact check and two reader passes of the texts preceded the author's approval. The full suite
in a Linux container passed at the final head, and upstream CI passed except the maintainer-approval check.

Published on 2026-12-13 with the author's approval: push without force, body replaced, reply posted, review re-requested
from trek-e (through the browser, because the API refuses the request for the pull request's author). UP-0025 records
the contract, the preparation, the CodeRabbit runs 2 to 4 and the publication.

## Self-Check: PASSED
