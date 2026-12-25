---
created: 2026-12-15T06:44:00.000Z
title: Test or bound the NFKC course name length on Axon Server
area: testing
severity: major
files:
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt
  - docs/adr/0039-one-normalisation-for-course-names.md
  - .planning/phases/03-command-walking-skeleton/03-VERIFICATION.md
completed: 2026-12-25
status: completed
---

## Problem

`CourseName` bounds the display name to `MAX_LENGTH` (100) Unicode code points, but the normalised form that becomes the
`course-name` tag value of `CourseCreated` is not bounded. Normalisation to NFKC can expand one code point into many:
U+FDFA becomes 18 code points. No test creates such a name against Axon Server, so nobody knows whether the store
accepts a tag value of that length. It may break success criterion SC1 of phase 3, which says a valid name must end in a
typed result and never in a technical error. It is not a confirmed defect.

## Solution

First write an integration test on Axon Server that creates a course whose name is `MAX_LENGTH` copies of U+FDFA and
asserts a typed result. If the store fails, decide with the author between a bound on the length of the normalised name,
which amends ADR-0039, and another key form for the name. Write code points as U+XXXX in every file.
