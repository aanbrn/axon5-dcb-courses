---
created: 2026-12-16T16:00:00.000Z
title: Cite owners for the leftover copies found in ADR-0029 batch 4
area: docs
severity: minor
files:
  - .claude/skills/verify-touched-modules/SKILL.md
  - docs/event-model/create-course.md
  - .claude/skills/writing-for-readers/SKILL.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/templates/upstream-record.md
---

## Problem

Quick batch 261216-nec found single leftover copies: `.claude/skills/verify-touched-modules/SKILL.md:78` states the
lint-before-push rule without citing ADR-0036 (261216-nei); `docs/event-model/create-course.md:11-14` restates the
course-name bounds that ADR-0022 owns (261216-nek); the triage sentence after line 111 of
`.claude/skills/writing-for-readers/SKILL.md` still restates the meaning rule of ADR-0044 (the ADR-0044 item of the
batch, whose SUMMARY proposes a rewording); the lifecycle and markers paragraphs of `docs/templates/upstream-record.md`
say what the Lifecycle and Markers bullets of ADR-0013 say, and ADR-0013:44 keeps the clause "which is what the advisory
matches", which may be a reason citation (allowed by ADR-0029 rule 4) or a copy of ADR-0031 (261216-neh SUMMARY gives
both readings).

## Solution

Replace each copy with a citation of its owner. For the template and ADR-0013, decide which one owns the lifecycle
and markers text and make the other cite it; keep the advisory clause if it reads as the reason of the product-key rule.

## Outcome

2026-12-17, quick task 261217-kf0: the verify-touched-modules skill now cites ADR-0036 for the lint run before a push
and keeps its reason, and the triage sentence of writing-for-readers is a use of the meaning rule of ADR-0044 with its
four bullets unchanged. Both event-model pages cite ADR-0022 for valid command input and state no bound: the
register-student page was found at planning time, and both pages had a drifted claim that the name is trimmed, where
ADR-0022 refuses an untrimmed name. ADR-0013 owns the record lifecycle and the markers: the meaning of `open`,
`fixed-upstream` and `workaround-removed` and the rule that a Prior reports section is never empty moved into its
Lifecycle bullet, the record template cites it in one paragraph, and the advisory clause of its Records bullet stays as
the reason of the product-key rule with a citation of ADR-0031. The review question of ADR-0029 found three findings and
changed no text. The Product key paragraph of the template lists the keys that the Records bullet of ADR-0013 lists, and
the SUMMARY of quick task 261217-kf0 proposes that it cite that bullet. The no-length-norm bullet of writing-for-readers
repeats the clause of ADR-0044 beside the 5-7 rule of the skill, and the SUMMARY proposes that it cite ADR-0044 for the
clause. `.github/CONTRIBUTING.md:108` says what `scripts/lint.sh` runs, and the SUMMARY proposes that it cite ADR-0036.
The three went to the SUMMARY as proposals for the orchestrator, and nothing else was edited.
