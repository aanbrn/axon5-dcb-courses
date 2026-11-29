---
status: testing
phase: 03-command-walking-skeleton
source: [03-VERIFICATION.md]
started: 2026-11-29T04:53:03Z
updated: 2026-11-29T04:53:03Z
---

## Current Test

number: 1
name: Judge prohibition (03-07): a DecisionRecorded event and the publisher log lines must not store event payloads, sourced event content or user-entered names
expected: |
  Accept that `DecisionRecorded` holds types, tags, criteria, markers and codes only. Verifier verdict (non-authoritative, LLM judgment): the event has no payload field, the publisher logs batch size and failure type only, and student names never appear (the student tag is a TypeID). One tension for the author to rule on: for `CreateCourse` the criteria strings and the appended-event tags contain `course-name=<normalised course name>`, a transformed user-entered course name. The prohibition's second clause allows tags and criteria, so the verifier reads it as permitted.
awaiting: user response

## Tests

### 1. Judge prohibition (03-07): a DecisionRecorded event and the publisher log lines must not store event payloads, sourced event content or user-entered names
expected: Accept that `DecisionRecorded` holds types, tags, criteria, markers and codes only. Verifier verdict (non-authoritative, LLM judgment): the event has no payload field, the publisher logs batch size and failure type only, and student names never appear (the student tag is a TypeID). One tension for the author to rule on: for `CreateCourse` the criteria strings and the appended-event tags contain `course-name=<normalised course name>`, a transformed user-entered course name. The prohibition's second clause allows tags and criteria, so the verifier reads it as permitted.
result: [pending]

### 2. Judge prohibitions (03-17, 03-18): concurrency and idempotency proofs are not weakened
expected: Verifier verdict (non-authoritative): PASS. SubscribeRaceIntegrationTest, IdempotencyIntegrationTest, NarrowBoundariesIntegrationTest and DecisionCaptureIntegrationTest dispatch from a fixed thread pool through an ArrivalBarrier that holds the first append of every command, assert that no result is an exception, assert exact counts, assert a recorded conflict, use the default retry bound (25), and never purge the store. The 90 s `get` timeout is a hang guard, not a timing assertion. The retry bound of one appears only in OverloadIntegrationTest, whose subject is the bound.
result: [pending]

### 3. Judge prohibition (03-19): slice pages describe no case, code or boundary criterion that no test proves and no decision model contains
expected: Verifier verdict (non-authoritative): PASS. Four slice pages plus the overview exist; the Konsist `EventModelPageArchitectureTest` (part of the 111 passing architecture tests) fails when a page names a test that does not exist; the rejection-code catalogue lists every code with a referencing test.
result: [pending]

### 4. Judge prohibition (03-24): no test is tagged with a requirement it does not prove, and no infrastructure test is tagged to fill the catalogue
expected: Verifier verdict (non-authoritative): PASS on a spot check. Tags sit on slice tests and on the race, idempotency and typed-result integration tests; component, serialization, conditional-append and record-journal tests carry none. Not every tag was read against its test body.
result: [pending]

### 5. Judge prohibition (03-21): the coverage gate is not reached by lowering thresholds, adding exclusions or asserting nothing
expected: Verifier verdict (non-authoritative): PASS. `CoverageTiers` holds 95/90 (high tier) and 80/70 (whole backend); the exclusion list holds the Spring Boot entry point, the Spring and Axon wiring classes and test-fixture packages, each with a reason; no exclusion annotation exists. Measured on the verifier's own run: whole backend 97.0 % lines and 90.1 % branches, high tier 98.1 % lines and 91.0 % branches.
result: [pending]

## Summary

total: 5
passed: 0
issues: 0
pending: 5
skipped: 0
blocked: 0

## Gaps
