---
phase: quick-261128-cl6
plan: 01
subsystem: docs
tags: [adr, upstream, publication, templates]
requires: []
provides:
  - "ADR-0013 amendment of 2026-11-28: every maintainer response is acknowledged soon and answered upstream"
  - "Record template reminder of the answer rule"
affects: [docs/adr/0013-upstream-records-and-workaround-markers.md, docs/templates/upstream-record.md]
key-files:
  modified:
    - docs/adr/0013-upstream-records-and-workaround-markers.md
    - docs/templates/upstream-record.md
decisions:
  - "Every maintainer response on an upstream issue, pull request or forum topic is answered there; acknowledgment first, outcome in a later comment"
metrics:
  tasks: 2
  completed: 2026-11-28
status: complete
actuals:
  tokens: 1500
  tasks: 2
  commits: 2
plan_head_before: 5debbfde8f94a3274857d86ab283f194615d7643
plan_head_after: f3580a4d6db47c69071c83accbeda348bd5dd737
---

# Phase quick-261128-cl6 Plan 01: Amend ADR-0013 answer rule Summary

ADR-0013's Publication (UPS-03) section now carries a dated amendment (2026-11-28) requiring every maintainer response on an upstream GitHub issue, pull request or Axoniq forum topic to be acknowledged soon and answered there, mirrored as a reminder in the record template.

## Commits

- `7b3bd15` docs(quick-261128-cl6): require an answer to every maintainer response in ADR-0013 (Task 1)
- `f3580a4` docs(quick-261128-cl6): remind record authors to answer maintainer responses upstream (Task 2)

## Final text

ADR-0013 amendment (two paragraphs after step 7, before Consequences): it opens with "Amendment of 2026-11-28 (author
decision):", states that the answer acknowledges the response, says what was tried or decided and answers every question or
request (for example "please give X a try"); then "Acknowledge first": a short acknowledgment soon after, the outcome in a
later comment, each following the section's rules (author approval, AI-assistance disclosure, self-contained, Discourse
paragraph for forum answers), the record logs response and answers, and the case in point AxonIQ/axoniq-framework#811
(UP-0003). Front-matter `date` moved to 2026-11-28; one More Information bullet names the amendment and quick task
261128-cl6.

Template sentence (record template comment, after the Publication paragraph): "A maintainer's response in the upstream
issue, pull request or forum topic is answered there, not only logged in this record: a short acknowledgment soon after it,
then the outcome in a later comment that says what was tried or decided and answers any question or request, each passing
the same approval, as ADR-0013 prescribes under "Publication (UPS-03)"."

## Gate results

Task 1: typos 0; spotlessCheck, checkAdrs, checkUpstreamRecords BUILD SUCCESSFUL; reuse 0; editorconfig-checker 0; Vale
0 errors, 0 warnings (count 1). Counts: amendment 11-28 = 1, amendment 11-27 = 1, date 11-28 = 1, decision-makers = 1,
min_first_post_typing_time = 1, numbered steps = 7, order = 1, axoniq-framework#811 = 3, AI-assistance disclosure = 2,
"please give X a try" = 1, forum = 2, acknowledg = 2, "in a later comment" = 1, discourse = 1, 261128-cl6 = 1. The
`git diff --numstat 374b34a` check printed 20 added and 1 deleted (the front-matter date); the plan's `awk` that sums the
deleted column reads field 2 of that output and so was not applicable literally, the deleted count is 1 as expected.

Task 2: typos 0; spotlessCheck, checkAdrs, checkUpstreamRecords BUILD SUCCESSFUL; reuse 0; editorconfig-checker 0; Vale
over ADR and both templates `0 errors, 0 warnings and 0 suggestions in 3 files`. Counts: ADR-0013 = 1, maintainer = 2,
forum = 1, acknowledg = 1, order = 1, numstat 4 added and 0 deleted; `upstream-issue.md` has no diff against 374b34a.

## Deviations from Plan

None. A first template edit appended the sentence to the existing line; it was corrected before staging so the change is
insertion-only on new lines. No Vale or typos findings forced rewording. No `gh` GET re-check was made; nothing was
pushed or published.

## Self-Check: PASSED

Both commits exist (`7b3bd15`, `f3580a4`); both files changed as described; `git status` clean.
