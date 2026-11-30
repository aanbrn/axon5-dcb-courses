---
created: 2026-11-30T15:16:14.412Z
title: Replace the identifier rule's regular expressions with type-resolved checks
area: tooling
severity: minor
files:
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/KotlinCodeView.kt
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
  - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  - .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md
---

## Problem

`IdentifierArchitectureTest` guards ADR-0025 (one UUID source, one `IdentifierFactory` subclass) with regular
expressions over masked source text (`KotlinCodeView`). Plan 03-28 chose text matching on purpose, so that anonymous
objects and subclasses of `DefaultIdentifierFactory` are covered too, which Konsist's declared parents do not show. Five
phase 03 review rounds (WR-02, WR-04, WR-06, WR-08, WR-12, WR-13, IN-12, IN-20 in `03-REVIEW-DISPOSITION.md`) then
showed that every regex fix opens new bypasses: anonymous `IdentifierFactory` subclasses passed as arguments, nested
default values, `Uuid.Companion` star imports and aliases, `with(Uuid) { random() }`, typealiases. The author stopped the
loop on 2026-11-30 and deferred WR-12, WR-13 and IN-20. Production code is clean today (every round grep-checked it), so
the gap is in the guard, not in the code it guards.

The test helper `inParallel` has the same open refinements (WR-14, IN-21): it reports the first failure by task index
rather than by time, so a hung task can surface as a bare `TimeoutException` that hides the real failure, and it does not
validate `threads`.

## Solution

Check by resolved types, not by text. Konsist parses syntax but does not resolve types, so aliases, typealiases and star
imports would still need hand-written unwrapping there. The project already runs detekt with type resolution on every
compilation, so the first candidate is a custom detekt rule that inspects resolved calls (`kotlin.uuid.Uuid` factories,
`java.util.UUID.randomUUID` / `nameUUIDFromBytes`, `com.fasterxml.uuid`) and resolved supertypes (`IdentifierFactory`,
including anonymous objects), with the default generator's file as the only exemption. Weigh it against Konsist plus
explicit alias handling, and record the choice. Probe tests assert the matched texts, not only their count (IN-20).
Update ADR-0025's Confirmation and the rule KDoc. For `inParallel`, collect failures as they complete, attach the others
as suppressed exceptions, give the timeout a message and validate `threads`.
