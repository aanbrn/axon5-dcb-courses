---
created: 2026-12-20T12:00:00.000Z
title: Link the generated catalogues from the Event Model pages
area: docs
severity: minor
files:
  - docs/templates/event-model-slice.md:12-14
  - docs/templates/event-model-slice.md:25-26
  - docs/templates/event-model-slice.md:40-41
  - docs/templates/event-model-slice.md:91-95
  - docs/templates/event-model-slice.md:99
  - docs/event-model/subscribe-student.md:251-269
  - docs/event-model/create-course.md:112-125
  - docs/event-model/register-student.md:68-82
  - docs/event-model/unsubscribe-student.md:113-128
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt:119
completed: 2026-12-29
status: completed
---

## Problem

The rejection codes and the rule test tags are owned by the `*Rejection` objects and the test tags, and
`generateCatalogues` publishes them in `docs/catalogues/rejection-codes.md` and `docs/catalogues/business-rules.md`. Yet
the Event Model template prescribes hand copies of both (`docs/templates/event-model-slice.md:40-41`, `:91-95`, `:99`),
and every page carries them: `subscribe-student.md:251-258`, `:262-269`; `create-course.md:112-118`, `:122-125`;
`register-student.md:68-73`, `:77-82`; `unsubscribe-student.md:113-121`, `:125-128`. `EventModelPageArchitectureTest`
checks only the `Test:` names (`:119`), so a code copy can drift unseen. The template also carries history (`:25-26`)
and restates the reasons of ADR-0017 (`:12-14`). This breaks questions 1 and 2 of ADR-0029. ADR-0029 audit T-33.

## Solution

Replace the copies with links to the catalogue rows; cite ADR-0017 instead of its reasons; drop the history. If a page
must keep the codes inline for readers, the architecture test checks each against its `*Rejection` object. Related, not
a duplicate: the pending todo "Link slice pages to the aggregate comparison in DOC-07" edits the same pages.

Verification: `./gradlew :architecture-rules:architectureTest :architecture-rules:generateCatalogues` (no diff); `mise x
-- scripts/lint.sh` (link-cycles, Vale, typos). Size M.

## Outcome

Closed in quick task 261229-smu on 2026-12-29.

- The four pages and the template link both catalogues without an anchor, because a table row has none.
- Four more codes name their requirement in the catalogue of rejection codes.
- `EventModelPageArchitectureTest` checks the links, the codes, the requirement IDs, the types and the alt texts of a
  page, and that no table of a page repeats a row.
