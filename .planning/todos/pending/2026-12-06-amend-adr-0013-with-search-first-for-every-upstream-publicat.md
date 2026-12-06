---
created: 2026-12-06T02:20:13.354Z
title: Amend ADR-0013 with search first for every upstream publication
area: docs
severity: minor
files:
  - docs/adr/0013-upstream-records-and-workaround-markers.md:79-143
  - docs/upstream/
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt
---

## Problem

ADR-0013's Publication section requires a search for existing reports only for a pull request (step 2, "Search first",
of the amendment of 2026-11-27). An issue, a comment, a discussion or a forum post to an upstream project has no such
rule, so a duplicate report is possible and the search that was done leaves no trace in the UP record. The other habits
the author applies before any upstream post live only in session practice, not in the ADR: drafts are self-contained
for maintainers who do not know this repository, an independent fresh agent reviews every draft before the author sees
it, every post carries the ADR-0013 footer, and replies to maintainers go into the issue itself. The UP-0004 work showed
the cost: a related open report surfaced only during the review of the pull request for AxonIQ/AxonFramework#5328.

## Solution

Add a dated amendment (author decision) to ADR-0013's Publication section:

- Before any issue, discussion, forum post, comment or pull request goes to an upstream project, search that project's
  issues, pull requests, discussions and forum for an existing report of the same problem.
- Record the search in the UP record: queries, places searched, date and result.
- When a report exists, link it and add to it instead of opening a duplicate.
- State the rest of the checklist: self-contained drafts, an independent fresh-agent review before the author sees a
  draft, the ADR-0013 footer, and replies to maintainers in the issue.

Then decide with the author whether `checkUpstreamRecords` should require a recorded search for records whose status
is `reported` or later (a dedicated section or field in the record format), and if so add it with a failing probe and
backfill the existing records. Update the More Information list of ADR-0013 with the amendment.
