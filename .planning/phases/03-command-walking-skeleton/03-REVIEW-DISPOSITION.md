---
phase: 03
review: 03-REVIEW.md
titles: json
findings:
  - id: WR-04
    severity: warning
    disposition: fixed
    title: "`IDENTIFIER_FACTORY_SUPERTYPE` misses a second `IdentifierFactory` whose header contains `=`"
  - id: WR-05
    severity: warning
    disposition: fixed
    title: "Upstream records state that the comments are \"not posted\" while the same records say they are published"
  - id: IN-10
    severity: info
    disposition: fixed
    title: "`register-student.md` omits the `idempotency-key-reused` row that every other slice page lists"
  - id: IN-11
    severity: info
    disposition: fixed
    title: "The UUIDv7 checks and the thread helper are repeated across tests"
  - id: IN-12
    severity: info
    disposition: fixed
    title: "The identifier rules block version 4 and 3 factories only, so the \"one source\" claim has unguarded routes"
  - id: WR-01
    severity: warning
    disposition: fixed
    title: "`RANDOM_UUID_CALL` can be bypassed through the `Uuid.Companion` spelling"
  - id: WR-02
    severity: warning
    disposition: fixed
    title: "`IDENTIFIER_FACTORY_SUPERTYPE` matches any constructor call after a comma, and its KDoc claims otherwise"
  - id: WR-03
    severity: warning
    disposition: fixed
    title: "ADR states that `unguessable()` is lock-free; JUG's generator takes a lock"
  - id: IN-01
    severity: info
    disposition: fixed
    title: "\"74 random bits\" is 73 for `timeOrdered()`"
  - id: IN-02
    severity: info
    disposition: fixed
    title: "The generator exemption is by file name only"
  - id: IN-03
    severity: info
    disposition: fixed
    title: "\"whatever the wall clock does\" overpromises; a forward clock jump persists"
  - id: IN-04
    severity: info
    disposition: fixed
    title: "ADR describes the pre-lock design in two places"
  - id: IN-05
    severity: info
    disposition: open
    title: "Generality without instantiation — `UuidGenerator` substitution through `ServiceLoader` has one implementation"
  - id: IN-06
    severity: info
    disposition: fixed
    title: "ADR-0025 says `unguessable()` is lock-free, but JUG takes a lock on every call"
  - id: IN-07
    severity: info
    disposition: fixed
    title: "`Both` KDoc states the opposite call order from the code"
  - id: IN-08
    severity: info
    disposition: fixed
    title: "The UUIDv7 assertion helper and its constants are duplicated in four places"
  - id: IN-09
    severity: info
    disposition: fixed
    title: "Small reliability gaps in `CommandServiceComponentTest`"
open: 1
total: 17
recorded: 2026-11-30T14:20:57.473Z
---

# Phase 03: Code Review Disposition

| Finding | Severity | Disposition | Source |
|---------|----------|-------------|--------|
| WR-04 | warning | fixed | 03-REVIEW-FIX.md |
| WR-05 | warning | fixed | 03-REVIEW-FIX.md |
| IN-10 | info | fixed | 03-REVIEW-FIX.md |
| IN-11 | info | fixed | 03-REVIEW-FIX.md |
| IN-12 | info | fixed | 03-REVIEW-FIX.md |
| WR-01 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-02 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| WR-03 | warning | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-01 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-02 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-03 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-04 | info | fixed | 03-REVIEW-FIX.md (not in the current review) |
| IN-05 | info | open | - (not in the current review) |
| IN-06 | info | fixed | old IN-01 of review 7904197; fixed as WR-03 in 5df682e (not in the current review) |
| IN-07 | info | fixed | old IN-02 of review 7904197; fixed in fb437e3 (quick task 261130-pzs) (not in the current review) |
| IN-08 | info | fixed | old IN-03 of review 7904197; fixed in 237c8bc (quick task 261130-pzs) (not in the current review) |
| IN-09 | info | fixed | old IN-04 of review 7904197; fixed in 11abf1d (quick task 261130-pzs) (not in the current review) |

Dispositions: `open` (recorded, not yet triaged), `fixed`, `skipped`, `deferred`.
Set `deferred` by hand and put the reason in the Source cell; both are preserved. A `|` in the reason is kept as prose and escaped on the next run.
Re-running the gate keeps every row it can. A row the current review no longer reports is kept and its Source cell flagged, so a finding does not leave this record silently. ONE exception: when a finding id is REUSED by a different finding, the earlier decision cannot keep a row — the id is taken — and it is dropped. A RECORDED decision (anything but `open`) is named on the console when that happens; a row still at `open` is replaced silently, because `open` records no decision to lose.
