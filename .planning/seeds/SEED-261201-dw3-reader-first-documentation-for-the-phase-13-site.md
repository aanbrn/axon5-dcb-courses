---
id: SEED-261201-dw3
status: dormant
planted: 2026-12-01
planted_during: Phase 03 (Command Walking Skeleton)
trigger_when: when Phase 13 (documentation site, DOC-07/DOC-08) is discussed or planned
scope: medium
---

# SEED-261201-dw3: Apply the reader-first documentation rule to the Phase 13 documentation site

## Why This Matters

The scenario-led `### Coming from aggregates` rewrite of ADR-0020 to ADR-0024 and ADR-0026 (UAT gap G-03-116, plans
03-30 to 03-32) fixed explanations that were correct but too technical for their reader. Four things made it work:

- an explicit reader per document type (for the site and the README: a developer who knows Axon Framework 4
  aggregates and has not met DCB terms);
- a concrete courses-domain scenario before any mechanism;
- the visible consequence of the aggregate design, then the DCB answer with every DCB term avoided or explained where
  it appears;
- the author's own reading, which alone confirms that a text is clear; in Phase 03 a fresh-agent reader test ran before
  it, and it was removed on 2026-12-12 (quick task 261212-vcw) because no check may let a model decide whether a text is
  clear.

The Phase 13 site is the project's main teaching surface. Writing its explanatory pages this way from the start is
cheaper than rewriting them after a UAT finds the same defect.

## When to Surface

**Trigger:** when Phase 13 (documentation site, DOC-07/DOC-08) is discussed or planned.

Then write the rule into the DOC-07/DOC-08 requirements and the Phase 13 plans: a reader definition per page type,
scenario-first explanatory pages, and the author's reading of every explanatory page. Reference and generated pages
(business-rules catalogue, tooling inventory, OpenAPI) are exempt; they need accuracy and completeness, not a story.

## Scope Estimate

**Medium**: a requirement change plus per-plan must-haves and gates in Phase 13.

## Breadcrumbs

- `.planning/ROADMAP.md`: the DOC-03 row (the ADR form of the rule, installed by plan 03-31) and the Phase 13
  requirements line (DOC-07, DOC-08)
- `docs/templates/adr.md`: the ADR template comment and body that state the rule
- `scripts/adr/check-coming-from-aggregates.sh`: the shape check of the ADR subsection
- `.planning/debug/coming-from-aggregates-sections-too-technical.md`: the diagnosis of G-03-116
- `.planning/phases/03-command-walking-skeleton/03-30-SUMMARY.md` to `03-32-SUMMARY.md`: the rounds and verdicts of
  the removed reader test, including the ADR-0023 lesson (author decision AD-6: show a consequence inside the story instead of
  pointing at rules)

## Notes

Planted at the author's request on 2026-12-01, after the G-03-116 rewrite. A follow-up audit of the existing
explanatory texts (README, `docs/event-model/` slice pages) is planned after Phase 03 closes.
