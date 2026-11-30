---
phase: 03
review: 03-REVIEW.md
titles: json
findings:
  - id: WR-01
    severity: warning
    disposition: open
    title: "`RANDOM_UUID_CALL` can be bypassed through the `Uuid.Companion` spelling"
  - id: WR-02
    severity: warning
    disposition: open
    title: "`IDENTIFIER_FACTORY_SUPERTYPE` matches any constructor call after a comma, and its KDoc claims otherwise"
  - id: WR-03
    severity: warning
    disposition: open
    title: "ADR states that `unguessable()` is lock-free; JUG's generator takes a lock"
  - id: IN-01
    severity: info
    disposition: open
    title: "\"74 random bits\" is 73 for `timeOrdered()`"
  - id: IN-02
    severity: info
    disposition: open
    title: "The generator exemption is by file name only"
  - id: IN-03
    severity: info
    disposition: open
    title: "\"whatever the wall clock does\" overpromises; a forward clock jump persists"
  - id: IN-04
    severity: info
    disposition: open
    title: "ADR describes the pre-lock design in two places"
  - id: IN-05
    severity: info
    disposition: open
    title: "Generality without instantiation — `UuidGenerator` substitution through `ServiceLoader` has one implementation"
  - id: IN-06
    severity: info
    disposition: open
    title: "ADR-0025 says `unguessable()` is lock-free, but JUG takes a lock on every call"
  - id: IN-07
    severity: info
    disposition: open
    title: "`Both` KDoc states the opposite call order from the code"
  - id: IN-08
    severity: info
    disposition: open
    title: "The UUIDv7 assertion helper and its constants are duplicated in four places"
  - id: IN-09
    severity: info
    disposition: open
    title: "Small reliability gaps in `CommandServiceComponentTest`"
open: 12
total: 12
recorded: 2026-11-30T11:09:44.168Z
---

# Phase 03: Code Review Disposition

| Finding | Severity | Disposition | Source |
|---------|----------|-------------|--------|
| WR-01 | warning | open | - |
| WR-02 | warning | open | - |
| WR-03 | warning | open | - |
| IN-01 | info | open | - |
| IN-02 | info | open | - |
| IN-03 | info | open | - |
| IN-04 | info | open | - |
| IN-05 | info | open | - (not in the current review) |
| IN-06 | info | open | old IN-01 of review 7904197; same defect as WR-03 |
| IN-07 | info | open | old IN-02 of review 7904197 |
| IN-08 | info | open | old IN-03 of review 7904197 |
| IN-09 | info | open | old IN-04 of review 7904197 |

Dispositions: `open` (recorded, not yet triaged), `fixed`, `skipped`, `deferred`.
Set `deferred` by hand and put the reason in the Source cell; both are preserved. A `|` in the reason is kept as prose and escaped on the next run.
Re-running the gate keeps every row it can. A row the current review no longer reports is kept and its Source cell flagged, so a finding does not leave this record silently. ONE exception: when a finding id is REUSED by a different finding, the earlier decision cannot keep a row — the id is taken — and it is dropped. A RECORDED decision (anything but `open`) is named on the console when that happens; a row still at `open` is replaced silently, because `open` records no decision to lose.
