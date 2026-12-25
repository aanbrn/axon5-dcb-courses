---
created: 2026-12-20T12:00:00.000Z
title: Share one validity rule between CourseName and StudentName
area: backend
severity: minor
files:
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt:21-27
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentName.kt:36
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt:66-72
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseName.kt:85
completed: 2026-12-25
status: completed
---

## Problem

The validity rule of a display name is written twice, `StudentName.kt:21-27`, `:36` and `CourseName.kt:66-72`, `:85`.
This breaks question 2 of ADR-0029. ADR-0029 audit T-91.

## Solution

Add one internal `requireValidName(value, maxLength, label)` in the kernel; keep two length limits only if they are
independent decisions, stated in KDoc. Related, not a duplicate: the pending todo "Test or bound the NFKC course name
length on Axon Server" concerns the course-name limit itself.

Verification: `./gradlew :contracts-kernel:check` (property tests), the golden files of `:serialization-jackson`, both
architecture suites, `scripts/qodana.sh`. Size S.
