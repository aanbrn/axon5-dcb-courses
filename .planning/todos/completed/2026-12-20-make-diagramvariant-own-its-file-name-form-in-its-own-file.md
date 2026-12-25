---
created: 2026-12-20T12:00:00.000Z
title: Make DiagramVariant own its file-name form in its own file
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt:112
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt:117
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt:125
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt:57
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt:102-103
completed: 2026-12-25
status: completed
---

## Problem

The file-name form of a diagram variant (light or dark SVG of a `.mmd` source) is written in `DiagramStamp.kt:112`,
`:117`, `:125` and again in `CheckDiagrams.kt:57`, `:102-103`; `DiagramVariant` lives inside `DiagramStamp.kt`, whose
name does not state it. This breaks questions 2 and 4 of ADR-0029. ADR-0029 audit T-77.

## Solution

Give `DiagramVariant` the functions `of(svg)` and `sourceOf(svg)`, move it into `DiagramVariant.kt`, and let both tasks
use it.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`; `./gradlew checkDiagrams`. Size S.
