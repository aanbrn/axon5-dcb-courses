---
phase: 03
review: 03-REVIEW.md
titles: json
findings:
  - id: WR-01
    severity: warning
    disposition: fixed
    title: "Invisible format characters pass the name rules and defeat course-name uniqueness"
  - id: WR-02
    severity: warning
    disposition: fixed
    title: "Shutting down the retry executor with `shutdownNow()` strands in-flight conflict retries"
  - id: WR-03
    severity: warning
    disposition: fixed
    title: "String-typed value deserializers accept any JSON scalar and misreport structured tokens"
  - id: IN-01
    severity: info
    disposition: open
    title: "`DecisionRecorder` KDoc still describes Phase 2"
  - id: IN-02
    severity: info
    disposition: open
    title: "The component suite is described as PostgreSQL-backed, and receives container images, but starts no container"
  - id: IN-03
    severity: info
    disposition: open
    title: "Comment reflow left a one-word orphan line in two comments"
  - id: IN-04
    severity: info
    disposition: open
    title: "A record offered while `close()` runs can be stranded without being counted"
  - id: IN-05
    severity: info
    disposition: open
    title: "The normalised course name can be far longer than the 100-character limit, and is used as a tag value"
open: 5
total: 8
recorded: 2026-11-29T04:39:48.970Z
---

# Phase 03: Code Review Disposition

| Finding | Severity | Disposition | Source |
|---------|----------|-------------|--------|
| WR-01 | warning | fixed | 03-REVIEW-FIX.md |
| WR-02 | warning | fixed | 03-REVIEW-FIX.md |
| WR-03 | warning | fixed | 03-REVIEW-FIX.md |
| IN-01 | info | open | - |
| IN-02 | info | open | - |
| IN-03 | info | open | - |
| IN-04 | info | open | - |
| IN-05 | info | open | - |

Dispositions: `open` (recorded, not yet triaged), `fixed`, `skipped`, `deferred`.
Set `deferred` by hand and put the reason in the Source cell; both are preserved. A `|` in the reason is kept as prose and escaped on the next run.
Re-running the gate keeps every row it can. A row the current review no longer reports is kept and its Source cell flagged, so a finding does not leave this record silently. ONE exception: when a finding id is REUSED by a different finding, the earlier decision cannot keep a row — the id is taken — and it is dropped. A RECORDED decision (anything but `open`) is named on the console when that happens; a row still at `open` is replaced silently, because `open` records no decision to lose.
