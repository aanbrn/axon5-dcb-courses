---
created: 2026-12-20T12:00:00.000Z
title: Rename Doctor.kt to TestcontainersProbe.kt
area: tooling
severity: minor
files:
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/Doctor.kt:9
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/Doctor.kt:15
  - tooling/doctor/build.gradle.kts
completed: 2026-12-30
status: completed
---

## Problem

`Doctor.kt` holds only the Testcontainers probe (`:9`, `:15`); the task is `testcontainersProbe` and the main class
`DoctorKt` (`tooling/doctor/build.gradle.kts`), while `scripts/doctor.sh` is the doctor. The file name states a larger
purpose (question 4 of ADR-0029). ADR-0029 audit T-99.

## Solution

Rename the file to `TestcontainersProbe.kt` and the main class to `TestcontainersProbeKt` in the build script.

Verification: `./gradlew :doctor:check :doctor:testcontainersProbe`; `scripts/doctor.sh`; `scripts/qodana.sh`. Size S.

## Outcome

Closed in quick task 261230-pv6 on 2026-12-30.

- The file of the probe is `TestcontainersProbe.kt` with the main class `TestcontainersProbeKt`. Its source is unchanged.
- The governance test `scripts/governance/test-check-pr.sh`, four map documents and the generated `.claude/CLAUDE.md`
  follow.
- The module `:doctor`, its package and the task `doctor` keep their names, because they stand for the whole set of
  JVM-side checks.
