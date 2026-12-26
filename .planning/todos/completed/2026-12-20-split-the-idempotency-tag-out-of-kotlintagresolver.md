---
created: 2026-12-20T12:00:00.000Z
title: Split the idempotency tag out of KotlinTagResolver
area: backend
severity: minor
files:
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:42
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt:49-50
completed: 2026-12-26
status: completed
---

## Problem

`KotlinTagResolver` resolves the `@EventTag` properties of a payload (the workaround of UP-0004), and it also adds
`idempotency=<key>` to every event appended in a keyed command (`:42`, `:49-50`), an idempotency concern that its name
does not state (questions 1 and 4 of ADR-0029). ADR-0029 audit T-89.

## Solution

Add a `TagResolver` decorator in `command.idempotency` that adds the idempotency tag; `KotlinTagResolver` keeps only the
payload tags; the enhancer registers the decorator. Related, not a duplicate: the pending todo "Propose an explicit
contract for AnnotationBasedTagResolver from an analysis of its gray zones" concerns the upstream resolver.

Verification: `./gradlew :command-service:check` (all suites, detekt, Dokka, coverage tiers), both architecture suites
(`:architecture-rules:architectureTest`, `:code-rules:architectureTest`), `scripts/qodana.sh`; the idempotency
integration tests (resend, reused key). Size M.

## Outcome

Closed in quick task 261226-uou on 2026-12-26.

- `IdempotencyTagResolver` in `command.idempotency` decorates the registered `TagResolver` and adds the key of the
  handled command to the tags of an event. `KotlinTagResolver` resolves the payload tags only.
- UP-0004 can now be removed by deleting `KotlinTagResolver` and registering the upstream resolver in its place.
- Without the registration of the decorator the unit and component suites fail: seven tests of `IdempotencyTest`, one
  each of `DecisionRecordCoreTest` and `DecisionReferenceTest`, and two of `CommandServiceComponentTest`, the wiring
  test and the one in which a resent registration appends once.
