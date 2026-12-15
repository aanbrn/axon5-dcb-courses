---
created: 2026-12-15T00:00:00.000Z
title: Compare Astra 6.3 and Sol 6.2 as the independent Codex reviewer
area: tooling
severity: minor
files:
  - .planning/config.json
  - docs/tooling.md
  - docs/adr/0004-gsd-configuration.md
---

## Problem

The author asked on 2026-12-13 whether Astra 6.3 (`gpt-6.3-astra`) would make a better independent reviewer than the
pinned Sol 6.2 (`review.models.codex: gpt-6.2-sol`). The local Codex model list describes Astra as the most capable
model and Sol as the fast everyday coding model, and an independent reviewer gains more from depth than from speed. But
Astra's context window is 272000 tokens against 500000 for Sol. GSD refuses a prompt above 65% of the window, so the
cap would drop from about 325000 to about 177000 tokens, and a review the size of Phase 3 (about 221000) would not fit.
The comparison was queued on 2026-12-13 but never filed, so it was lost.

## Solution

Before `/gsd-plan-phase 4`, whose plans Codex reviews: run both models with one brief on a diff with a known defect
(for example the original diff of open-gsd/gsd-core#7127 with the Windows `realpathSync.native` bug), and compare which
model finds it, how many findings are real, how much noise and how long each takes. Check whether Astra's window can be
raised toward its `max_context_window` and at what cost. Switch `review.models.codex`, the window setting and
`docs/tooling.md` only through a GSD task, and only if Astra is clearly better; decide first how large phase reviews
fit.

## Outcome

2026-12-15, quick task 261215-fy2: keep Sol 6.2. On two cases with known defects Sol scored 6 of 6 and Astra 5 of 6,
which the rule fixed before the runs calls no clear difference; Astra missed the Windows `realpathSync.native` defect.
The raised Astra window could not be tested, because codex-cli 0.177.4 refuses a turn input above 1,048,576
characters; `docs/tooling.md` now names that limit. Report:
`.planning/quick/261215-fy2-compare-astra-6-3-and-sol-6-2-as-the-ind/261215-fy2-REPORT.md`.
