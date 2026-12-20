---
created: 2026-12-20T12:00:00.000Z
title: Make FullJitterRetryPolicy the one owner of the back-off validity rule
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryProperties.kt:34-37
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicy.kt:39-40
---

## Problem

The validity rule of the back-off settings (base, cap, retries) is owned by `FullJitterRetryPolicy` (`:39-40`) and
written again in the `init` of `ConflictRetryProperties` (`:34-37`). This breaks question 2 of ADR-0029. ADR-0029 audit
T-87.

## Solution

Let the properties construct the policy, or call one validator of the policy, in `init`, adding the property names to
the message. Coordinate with the pending todo "Remove the workarounds of UP-0018, UP-0021 and UP-0026": if it brings
back Axon's retry chain, the retry types named here may change or go, so do that todo first and re-read the sites.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`; a component test that a
bad `courses.command.retry.*` value still stops startup with a message naming the property. Size S.
