---
status: "accepted"
date: "2026-12-26"
decision-makers: ["repository author"]
---

# ADR-0013: Upstream defects are records with two-way workaround markers, checked by `check`

## Context and Problem Statement

Building on Axon Framework 5, Axon Server and a recent toolchain exposes defects that the project works around: an Axon
tag resolver that ignores Kotlin value classes, a retry that cannot classify a remote conflict, an empty token that leaves
Axon Server running with dead endpoints, a container engine that cannot export an image. The project follows an
upstream-first policy: a workaround is temporary, so it must be findable, justified and removable when upstream fixes the
defect (UPS-01 to UPS-04).

Without a system a workaround is a comment that nobody removes, or a record that nobody can tie to code. The
question is how records and code stay consistent.

## Decision Drivers

- Every workaround in the code points to a record, and every open record points to its workaround.
- The consistency is enforced by `check`, so it cannot rot.
- The records feed the documentation site.

## Considered Options

- A record per defect under `docs/upstream/` with `UPSTREAM: UP-NNNN` markers in the workaround sites, checked by a Gradle
  task in `build-logic` (chosen).
- The check logic as a Gradle task with TestKit (chosen), shared with the ADR check, versus separate parsers.

## Decision Outcome

Chosen option: "records and two-way markers", because it turns the policy into checks that fail the build at the
introducing commit.

### Records and markers (UPS-01, UPS-02, D-33, D-45)

- **Records.** `docs/upstream/NNNN-<slug>.md`, from `docs/templates/upstream-record.md`, has front matter with the eight
  keys `id` (`UP-NNNN` with the number of the file name), `product`, `product-version`, `status`, `workaround`,
  `upstream`, `reported` and `updated`, a `# UP-NNNN: <title>` heading and the sections Symptom, Minimal reproduction,
  Root cause, Workaround, Removal criteria and How to verify removal and, once the status leaves `open`, Prior reports.
  The `product` names a version key of the catalog, a tool key of
  `mise.toml`, or `mise` (the mise version, the top-level `min_version` of `mise.toml`), `gradle`, `java`, `node` or
  `action:<owner>/<repo>`, which is what the dependency-update advisory (ADR-0031) matches.
- **Lifecycle.** `open` (found and recorded, not yet reported upstream), then `reported`, then `fixed-upstream` (a
  released version contains the fix; the workaround is still in the code), then `workaround-removed` (the workaround is
  gone from the code and the Removal criteria are met), or `wont-fix`. A `reported` record needs a non-empty `upstream`
  list with the issue or pull request URL and the `reported` date; a link to an existing upstream issue counts, with
  that issue's opening date. Every status but `open` also needs the section Prior reports, which says where and with
  which queries the search for an existing upstream report ran, on which day and what it found (amendment of
  2026-12-06). A Prior reports section that a record has is never empty, whatever its status.
- **Markers.** A comment `UPSTREAM: UP-NNNN` sits on its own line next to the workaround. Every marker must name an existing
  record. A record with `workaround: true` needs at least one marker unless its status is `workaround-removed`, and a record
  with `workaround: false` or the status `workaround-removed` has none. The malformed `UP-00010` or `UP-0001x` are errors, not
  markers of another record.
- **`wont-fix` keeps its markers.** If upstream declines, the workaround becomes permanent, so its markers stay (D-45); only a
  record whose workaround has been removed forbids markers. This clarifies UPS-02.
- **One check, one parser.** `checkUpstreamRecords` is a cacheable Gradle task in `build-logic` with TestKit tests, part of
  `check` (carried forward from the Phase 1 decision on governance checks). It shares with `checkAdrs` its front-matter
  parser and the rules that every numbered record follows (D-33 and D-38), so the two cannot drift. No script reads a
  record or looks for a marker by rules of its own: `exportUpstreamRecords` writes the checked records as JSON for the
  advisory of ADR-0031. It leaves out the settled ones, `workaround-removed` and `wont-fix`, whose workaround is gone or
  stays for good.
- **The reminder.** Every build that runs the check also runs `remindUpstreamRemoval`, which warns about each record
  with the status `fixed-upstream` and `workaround: true` and names its file, whatever its product. The check has proven
  that such a record still has a marker, so the warning ends only when the workaround is gone.
- **The index.** After every run of the check, `generateUpstreamIndex` writes the status index of the valid records, a
  Markdown table sorted by `id`, that the documentation site publishes from its Phase 5 skeleton on. The owner of that
  half is recorded in the REQUIREMENTS.md traceability row
  `UPS-02 | Phase 2 (markers, check, index), Phase 5 (index on the documentation site)` and in the ROADMAP Cross-Cutting row
  `CICD-09 (npm half), UPS-02 (index on the site) | Phase 5`.

### The dependency-update advisory (UPS-04, D-32)

ADR-0031 decides the dependency-update advisory (UPS-04, D-32) and supersedes this section.

### Publication (UPS-03)

ADR-0030 decides the publication of upstream texts and patches (UPS-03), with all the amendments of this section, and
supersedes this section.

### Consequences

- Good, because a workaround without a record, or an open record without a workaround, fails the build.
- Good, because the same data feeds the documentation site.
- Bad, because markers are text conventions: a workaround that is not marked is invisible to the check. Reviewing new
  workarounds for a marker is a review duty.

### Confirmation

- `checkUpstreamRecords` runs in `check`, with TestKit tests in `build-logic`; it fails on a missing record, a missing or
  surplus marker, a malformed marker, a `reported` record without link and date and a record whose status is not `open`
  without a non-empty Prior reports section.
- Each published record carries the issue link, the date and the Prior reports section, which the check requires.

## Pros and Cons of the Options

### Records and two-way markers

- Good, because consistency in both directions is machine-checked.
- Bad, because every workaround costs a record and a marker.

## More Information

- Decisions: D-33 and D-45 (clarifying UPS-02), and UPS-01 and UPS-02.
- The amendment of 2026-12-06 (author decision, recorded by quick task 261206-d7h) made the search for an existing report
  the rule before every upstream publication, recorded in the Prior reports section that `checkUpstreamRecords` requires
  past `open`, and backfilled the 18 records past `open`. UP-0004 records the overlap that prompted it.
- Update of 2026-12-16 (quick task 261216-ano): the section Publication (UPS-03) with its amendments of 2026-11-27 to
  2026-12-12, among them the two rules of 2026-12-12 on review findings and on who confirms clarity (the amendment and
  the second amendment of that day), moved to ADR-0030, and the advisory (UPS-04, D-32) with its change of 2026-12-01
  moved to ADR-0031, so that each ADR has one reason to change (ADR-0029).
- Update of 2026-12-17 (quick task 261217-kf0): the meaning of the statuses `open`, `fixed-upstream` and
  `workaround-removed`, and the rule that a Prior reports section is never empty, moved here from the record template.
  The template now cites this ADR for the lifecycle and the markers, so that one artifact states them (ADR-0029). The
  Records bullet names ADR-0031 as the owner of the advisory that the product key serves.
- Update of 2026-12-19 (quick task 261219-a3b): the Records bullet states that `id` carries the number of the file name,
  which until then only the record template stated. The record template and the ADR template now cite this ADR for the
  record keys and for the parser that `checkUpstreamRecords` shares with `checkAdrs`, so that one artifact states each
  (ADR-0029).
- Update of 2026-12-25 (quick task 261225-usw): no rule of the records or the markers changed. The rules that a record
  shares with an ADR have one owner in the code, `NumberedRecordRules`, and the index has a task of its own,
  `generateUpstreamIndex`, so that each task has one purpose (ADR-0029).
- Update of 2026-12-26 (quick task 261226-q85): no rule of the records or the markers changed. `scripts/doctor.sh` had a
  copy of the marker rule and a front matter reader for the reminder, and the script of the advisory had another reader
  (ADR-0029). The reminder is now a task beside the check, and the advisory reads the export. The warning names the
  record instead of printing its removal criteria and the places of its markers.
