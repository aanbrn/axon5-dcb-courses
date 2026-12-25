---
created: 2026-12-20T12:00:00.000Z
title: Make PrTemplateCheck read headings through MarkdownOutline
area: tooling
severity: minor
files:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt:5
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt:9-10
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt:98-113
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt:108
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt:122
completed: 2026-12-25
status: completed
---

## Problem

`MarkdownOutline` (`MarkdownOutline.kt:5`, `:9-10`) owns how build-logic reads Markdown headings, but `PrTemplateCheck`
parses headings itself (`PrTemplateCheck.kt:98-113`) with a different fence rule (`:108`, `:122`). This breaks question
2 of ADR-0029. ADR-0029 audit T-71.

## Solution

Give `MarkdownOutline.headings` a start line and HTML-comment skipping, and let `PrTemplateCheck` use it over the body
lines.

Verification: `./gradlew :build-logic:check` (detekt, Dokka, unit and functional tests, run in its lanes) and the root
`check` with the configuration cache and isolated projects; `scripts/qodana.sh`; `./gradlew checkPrTemplate` (or the
task that runs `PrTemplateCheck`) with a fenced heading case. Size S.
