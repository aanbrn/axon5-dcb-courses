---
created: 2026-12-20T12:00:00.000Z
title: Make checkUpstreamRecords the one owner of the upstream marker rule
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordRules.kt
  - scripts/doctor.sh:963-964
  - scripts/doctor.sh:997-998
  - scripts/upstream/changed-dependencies.sh:165-216
completed: 2026-12-26
status: completed
---

## Problem

The `// UPSTREAM:` marker rule (`UpstreamRecordCheck.kt`) and the reader of upstream-record front matter
(`UpstreamRecordRules.kt`) are owned by `checkUpstreamRecords`, yet `scripts/doctor.sh:963-964` and `:997-998` copy the
pattern ("The pattern mirrors the marker rule ... `checkUpstreamRecords` stays the authority") and
`scripts/upstream/changed-dependencies.sh:165-216` is a second front-matter reader. This breaks question 2 of ADR-0029.
ADR-0029 audit T-45.

## Solution

The upstream-removal reminder becomes output of the owner (a report of `checkUpstreamRecords`, or of one reader under
`scripts/upstream/` that both doctor and `changed-dependencies.sh` use); doctor no longer parses records.

Verification: `./gradlew checkUpstreamRecords` and its functional test with a planted fixed-upstream record that still
has a marker; `scripts/test-doctor.sh`; the test of `changed-dependencies.sh`. Size M.

## Outcome

Closed in quick task 261226-q85 on 2026-12-26.

- The reminder is a task beside the check, `remindUpstreamRemoval`. It finalizes `checkUpstreamRecords`, warns about
  each record that is fixed upstream while its workaround remains, and names the record and its file. The doctor holds
  no marker pattern and reads no record.
- The advisory reads the export of the new task `exportUpstreamRecords`, which depends on the check and leaves out the
  settled records. `changed-dependencies.sh` parses no Markdown and names no status.
- A shared shell reader under `scripts/upstream` lost, because `checkUpstreamRecords` needs its Kotlin rules anyway and
  `checkAdrs` shares them, so a shell copy of the front matter rule and the marker rule would have stayed.
- `RemindUpstreamRemovalFunctionalTest` proves that a planted record which is fixed upstream and still has a marker is
  named in every run. A changed front matter key, status or marker fails the reminder and the export
  (`failsOnAnotherFormat`), and `ExportUpstreamRecordsFunctionalTest` pins the JSON and the statuses that it leaves out.
  `scripts/upstream/test-changed-dependencies.sh` proves that a failed git command, a failed Gradle run and an
  incomplete export fail the advisory.
