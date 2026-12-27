---
created: 2026-12-23T15:58:39.482Z
title: Guard every value class used as an @EventTag type with its own toString()
area: testing
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Ids.kt:19
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/
  - docs/upstream/0004-tag-resolver-value-classes.md
completed: 2026-12-27
status: completed
---

## Problem

Every value class of the contracts declares its own `toString()` today: `CourseId` and `StudentId` give the TypeID
(`Ids.kt`), and `CourseName`, `Capacity`, `IdempotencyKey` and others give their value. That holds
by discipline only: no check enforces it. A new id value class without its own `toString()` that is the type of an
`@EventTag` property gets the default text, such as `XId(raw=...)`, from `KotlinTagResolver` (and later from the
upstream `AnnotationBasedKotlinTagResolver` of UP-0004, which tags a value class with its `toString()` too). Criteria
built from the id then ask for another text, miss the events, and the DCB invariants stop being enforced without any
error: the failure class that UP-0004 started from.

Found on 2026-12-23 while answering the question of a maintainer on AxonIQ/AxonFramework#5421, where the same silent
failure is the main benefit of the upstream opt-in.

## Solution

End state: a Konsist rule in the `architectureTest` suite of `:architecture-rules` fails the build when a value class
that is the type of an `@EventTag` property, directly or as the element type of a tagged collection, does not declare
its own `toString()`. Proven by the rule passing on the current contracts and failing on a planted value class without
its own `toString()` (a scratch copy or a fixture scope of the suite). The rule names its owner in its KDoc (UP-0004
and the tag contract of the slices), as the other architecture rules do.

## Outcome

Closed in quick task 261227-tjl on 2026-12-27.

- The rule is `EventTagValueArchitectureTest` of `:architecture-rules`.
- It reports an `@EventTag` property whose written type names a value class without its own `toString()`, also as
  nullable or as an element of a collection at any depth, and a tagged property without a written type.
- Its planted cases stay in the class, one test for the reported properties and one for the accepted ones.
- It passes on the current contracts and failed on a value class without `toString()` planted in the events module.
- One correction to the Problem section: the criteria of today's slices call the same `toString()`, so the default text
  would match until the class or its property is renamed, or until criteria are built from the canonical text.
