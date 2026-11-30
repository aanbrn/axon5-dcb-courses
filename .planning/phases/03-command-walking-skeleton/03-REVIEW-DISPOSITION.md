---
phase: 03
review: 03-REVIEW.md
titles: json
findings:
  - id: WR-01
    severity: warning
    disposition: fixed
    title: "`timeOrdered()` violates its strict-ordering contract when the clock steps backwards"
  - id: WR-02
    severity: warning
    disposition: fixed
    title: "`IdentifierArchitectureTest` rules can be bypassed in ways that bring back version 4 UUIDs"
  - id: IN-01
    severity: info
    disposition: open
    title: "ADR-0025 says `unguessable()` is lock-free, but JUG takes a lock on every call"
  - id: IN-02
    severity: info
    disposition: open
    title: "`Both` KDoc states the opposite call order from the code"
  - id: IN-03
    severity: info
    disposition: open
    title: "The UUIDv7 assertion helper and its constants are duplicated in four places"
  - id: IN-04
    severity: info
    disposition: open
    title: "Small reliability gaps in `CommandServiceComponentTest`"
  - id: IN-05
    severity: info
    disposition: open
    title: "Generality without instantiation — `UuidGenerator` substitution through `ServiceLoader` has one implementation"
  - id: WR-03
    severity: warning
    disposition: fixed
    title: "String-typed value deserializers accept any JSON scalar and misreport structured tokens"
open: 5
total: 8
recorded: 2026-11-30T09:23:04.203Z
---

# Phase 03: Code Review Disposition

| Finding | Severity | Disposition | Source |
|---------|----------|-------------|--------|
| WR-01 | warning | fixed | 03-REVIEW-FIX.md |
| WR-02 | warning | fixed | 03-REVIEW-FIX.md |
| IN-01 | info | open | - |
| IN-02 | info | open | - |
| IN-03 | info | open | - |
| IN-04 | info | open | - |
| IN-05 | info | open | - |
| WR-03 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |

Dispositions: `open` (recorded, not yet triaged), `fixed`, `skipped`, `deferred`.
Set `deferred` by hand and put the reason in the Source cell; both are preserved. A `|` in the reason is kept as prose and escaped on the next run.
Re-running the gate keeps every row it can. A row the current review no longer reports is kept and its Source cell flagged, so a finding does not leave this record silently. ONE exception: when a finding id is REUSED by a different finding, the earlier decision cannot keep a row — the id is taken — and it is dropped. A RECORDED decision (anything but `open`) is named on the console when that happens; a row still at `open` is replaced silently, because `open` records no decision to lose.
