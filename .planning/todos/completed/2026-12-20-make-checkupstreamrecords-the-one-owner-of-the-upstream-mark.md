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
