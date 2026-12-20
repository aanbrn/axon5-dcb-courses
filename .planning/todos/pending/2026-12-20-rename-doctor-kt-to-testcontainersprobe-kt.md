---
created: 2026-12-20T12:00:00.000Z
title: Rename Doctor.kt to TestcontainersProbe.kt
area: tooling
severity: minor
files:
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/Doctor.kt:9
  - tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/Doctor.kt:15
  - tooling/doctor/build.gradle.kts
---

## Problem

`Doctor.kt` holds only the Testcontainers probe (`:9`, `:15`); the task is `testcontainersProbe` and the main class
`DoctorKt` (`tooling/doctor/build.gradle.kts`), while `scripts/doctor.sh` is the doctor. The file name states a larger
purpose (question 4 of ADR-0029). ADR-0029 audit T-99.

## Solution

Rename the file to `TestcontainersProbe.kt` and the main class to `TestcontainersProbeKt` in the build script.

Verification: `./gradlew :doctor:check :doctor:testcontainersProbe`; `scripts/doctor.sh`; `scripts/qodana.sh`. Size S.
