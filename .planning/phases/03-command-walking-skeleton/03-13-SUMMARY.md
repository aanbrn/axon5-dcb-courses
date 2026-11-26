---
phase: 03-command-walking-skeleton
plan: 13
subsystem: command-service
tags: [idempotency, dcb, handler-interceptor, tag-resolver, correlation-data, fingerprint, sha-256, jackson-3, kotlin-reflect]

requires:
  - phase: 03-command-walking-skeleton
    provides: "Plan 03-10: the Spring shell and the enhancer registration of the service; plan 03-12: the four state-changing commands with their sealed results (subscribe and unsubscribe)"
provides:
  - "IdempotencyRejection.IDEMPOTENCY_KEY_REUSED, the one rejection code every command result can carry"
  - "fingerprintOf(CommandMessage): <command name>#sha-256:<hex> over canonical JSON with sorted properties, equal for a command object and for the JSON bytes of the same command"
  - "CommandOutcomes: success and rejected(code) restored by reflection from the sealed result of StateChangingCommand<R>; STATE_CHANGING_COMMANDS lists the command classes by message type name"
  - "IdempotencyInterceptor: in-boundary key check; a resend returns the success and appends nothing, a reused key is a typed rejection, a missing or malformed key is a technical error"
  - "IdempotencyMetadataProvider: key and fingerprint in the metadata of every event of a keyed command"
  - "KotlinTagResolver.resolve(event, context): idempotency=<key> on every event appended in the unit of work of a keyed command"
  - "CommandServiceConfigurationEnhancer registers the interceptor and the provider; slices hold no idempotency code"
affects: [03-14, 03-15, 03-16, 03-17, 03-18]

plan_head_before: b856ba23cf5a02145420a6d202ecfe35674a6d6b
plan_head_after: 0e68617570fe8c85218ad18f8d0d6fcdb0d3fa1c

actuals:
  tokens: 13500
  tasks: 2
  commits: 3

tech-stack:
  added: []
  patterns:
    - "A command handler interceptor sources the key criterion through the event store transaction of the command's own unit of work, so the criterion joins the append condition and the check stays inside the DCB boundary"
    - "The tag resolver reads the idempotency key from the command message in the processing context (two-argument resolve); the interceptor puts the command into the context it passes to the transaction, because the transaction keeps the first context it is asked for"
    - "Correlation data provider plus interceptor registry decoration in the enhancer, never lazily"
    - "Canonical JSON for fingerprints: a JSON tree with sorted properties (JsonNodeFeature.WRITE_PROPERTIES_SORTED), so objects and bytes from Axon Server hash alike"

key-files:
  created:
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyRejection.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprint.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomes.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyMetadataProvider.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandFingerprintTest.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt

key-decisions:
  - "The fingerprint is computed over a JSON tree, not over the typed object: a command arriving over Axon Server holds the JSON bytes of its payload, so both forms are turned into a tree and written with sorted keys and give one fingerprint"
  - "CommandOutcomes works on the command class, not on a command object, and the interceptor finds the class from the payload type or, for bytes, from a list of the four commands by message type name (STATE_CHANGING_COMMANDS, guarded by a completeness test over the contracts package)"
  - "The tag resolver takes the key only from a CommandMessage in the context, never from any other message, so a later event handler that appends events does not inherit the key of the event it handles"
  - "An event of a key without a fingerprint is a technical error (IllegalStateException), not a reuse"

patterns-established:
  - "Idempotency lives only in the enhancer-registered interceptor, provider and tag resolver; a Konsist rule (plan 03-15) can assert that slices import none of it"

requirements-completed: [IDEM-01, IDEM-02]

coverage:
  - id: D1
    description: "A state-changing command sent again with its key returns its original success and appends no event, even after later changes (register, create, subscribe-unsubscribe-subscribe)"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/command-service IdempotencyTest (a registration, a course creation and a subscription sent again)"
        status: pass
    human_judgment: false
  - id: D2
    description: "A command rejected by a business rule changed nothing and is decided afresh on resend with the same key (student-not-found, then Subscribed after registration)"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/command-service IdempotencyTest#a rejected command is decided afresh when it is sent again with the same key"
        status: pass
    human_judgment: false
  - id: D3
    description: "The same key with another payload or another command is the typed rejection idempotency-key-reused of that command's result type and appends nothing"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/command-service IdempotencyTest (reused with another payload, reused for another command)"
        status: pass
    human_judgment: false
  - id: D4
    description: "A create command with a client-generated ID is safely repeatable with its key and a new key is a business rejection, never a second entity"
    requirement: IDEM-02
    verification:
      - kind: unit
        ref: "backend/command-service IdempotencyTest (course creation sent again; client generated ID with a new key)"
        status: pass
    human_judgment: false
  - id: D5
    description: "A missing or non-canonical key fails as a technical error and appends nothing"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/command-service IdempotencyTest (without a key; not the canonical lower case text)"
        status: pass
    human_judgment: false
  - id: D6
    description: "Every event of a keyed command carries the tag idempotency=<key> and the metadata idempotencyKey and commandFingerprint; events published without a context carry none"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/command-service IdempotencyTest#every event of a command holds the key as a tag and the key and the fingerprint as metadata; KotlinTagResolverTest (four idempotency tests)"
        status: pass
    human_judgment: false
  - id: D7
    description: "The fingerprint format and its collision resistance: equal commands equal, any differing field or command name different, property order and JSON formatting irrelevant, objects and bytes alike"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/command-service CommandFingerprintTest (7 tests, two properties)"
        status: pass
    human_judgment: false
  - id: D8
    description: "Outcome restoration for all four commands and the completeness of the command list against the contracts package"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/command-service CommandOutcomesTest (13 tests)"
        status: pass
    human_judgment: false
  - id: D9
    description: "Concurrent same-key sends on Axon Server (T-03-17 race half) and the Axon Server byte-payload path of the interceptor"
    requirement: IDEM-01
    verification: []
    human_judgment: true
    rationale: "The concurrent same-key proofs on Axon Server are plan 03-18; this plan proves the mechanism on the in-memory fixture, and the existing Axon Server integration tests pass with keyed commands (first-use path only)"

duration: 52min
completed: 2026-11-26
status: complete
---

# Phase 3 Plan 13: Central idempotency Summary

**Every state-changing command is repeatable by its key inside its own DCB decision: a handler interceptor sources the `idempotency=<key>` events in the command's unit of work, so a resend returns the original success without appending, a reused key is a typed `idempotency-key-reused` rejection, and the key and a canonical-JSON SHA-256 fingerprint ride on every event as tag and metadata.**

## Performance

- **Duration:** 52 min
- **Started:** 2026-11-26T14:19:00Z
- **Completed:** 2026-11-26T15:11:00Z
- **Tasks:** 2 (both TDD)
- **Files modified:** 11 (8 created, 3 modified)

## Accomplishments

- `IdempotencyInterceptor` runs before the handler in the unit of work of the command. It parses the key (missing or malformed fails the command with an `IllegalArgumentException`, D-12), sources `EventCriteria.havingTags(idempotency=<key>)` through the transaction of the same context, and answers from the first event: no event proceeds, an equal fingerprint returns the restored success with no handler call, another fingerprint returns the rejection of the command's own result type. Because the sourcing happens in the command's transaction, the key criterion joins the append condition, so two concurrent sends of one key conflict on the append and the retry finds the first events (T-03-17).
- `KotlinTagResolver.resolve(event, context)` adds `idempotency=<key>` when the context holds a `CommandMessage` with the key; the one-argument method and a null context give payload tags only, so `DecisionRecorded` events are never keyed. `IdempotencyMetadataProvider` stamps `idempotencyKey` and `commandFingerprint` into the metadata of every event of the command.
- `fingerprintOf` hashes the canonical JSON (a JSON tree with sorted properties at every level) with SHA-256 and prefixes the command name and the algorithm: `courses.RegisterStudent#sha-256:<64 hex>`.
- `CommandOutcomes` restores the success `data object` and the rejection case from the sealed result of `StateChangingCommand<R>` by Kotlin reflection, cached per class; a command whose result is not sealed, or has no success object or no rejection case, fails with an `IllegalStateException` that names it.
- The enhancer decorates `HandlerInterceptorRegistry` (`registerCommandInterceptor`) and `CorrelationDataProviderRegistry` (`registerProvider`). No slice file contains idempotency code (0 matches).
- 35 new tests: `IdempotencyTest` 11, `CommandFingerprintTest` 7 (equal and differing commands as properties), `CommandOutcomesTest` 13 (eight of them dynamic, one per command and kind), `KotlinTagResolverTest` +4 (10 in total).

## TDD Gate Compliance

- **Task 1 RED** `823fb17` (`test(03-13)`): `IdempotencyTest` plus the kernel constant `IdempotencyRejection` (the specification needs it to compile, as in plans 03-08 and 03-12). 9 of 11 failed. `gsd_run check tdd-red-evidence` returned `RED_EVIDENCE_OK` (`target_test_failed`) for the target `a registration that is sent again with its key returns Registered and appends nothing()`. Semantic assessment: the target ran and failed on its own assertion (`Rejected(student-already-registered)` where `Registered` was expected, because the second send was decided again); the other failures are assertions of the same kind (a reused key answered `Created`, no tag found, a keyless command that succeeded). The two passing tests describe unchanged behaviour (the same payload with a new key, a client-generated ID with a new key).
- **Task 1 GREEN** `aeea561` (`feat(03-13)`): interceptor, provider, fingerprint, outcomes, context-aware tag resolver, enhancer registrations; 11 of 11 pass, the whole `:command-service:test` set stays green.
- **Task 2** `0e68617` (`test(03-13)`): the fingerprint, outcome and tag-resolver tests were written after the implementation of Task 1, which the plan orders that way, so no RED run exists for them (an unexpected green by construction, not a missing feature). Their teeth were checked by mutation instead: turning off `JsonNodeFeature.WRITE_PROPERTIES_SORTED` fails the byte-order test; leaving the tag out of the events (before the context fix of Task 1) failed 7 `IdempotencyTest` tests. Turning on `SORT_CREATOR_PROPERTIES_FIRST` changes nothing, because the tree is sorted afterwards; that setting is kept as a harmless second guard.
- **REFACTOR:** none needed.

## Task Commits

1. **Task 1: Resending a command with its key returns the original outcome** - `823fb17` (test, RED), `aeea561` (feat, GREEN)
2. **Task 2: The fingerprint, the outcome restoration and the key tag hold for every command** - `0e68617` (test)

**Plan metadata:** committed with this SUMMARY (docs: complete plan)

## Files Created/Modified

- `backend/contracts/kernel/.../IdempotencyRejection.kt` - `IDEMPOTENCY_KEY_REUSED`
- `backend/command-service/.../idempotency/CommandFingerprint.kt` - canonical-JSON SHA-256 fingerprint
- `backend/command-service/.../idempotency/CommandOutcomes.kt` - outcome restoration by reflection and `STATE_CHANGING_COMMANDS`
- `backend/command-service/.../idempotency/IdempotencyInterceptor.kt` - the in-boundary check
- `backend/command-service/.../idempotency/IdempotencyMetadataProvider.kt` - key and fingerprint as event metadata
- `backend/command-service/.../KotlinTagResolver.kt` - context-aware idempotency tag
- `backend/command-service/.../CommandServiceConfigurationEnhancer.kt` - registrations and KDoc
- `backend/command-service/src/test/.../idempotency/*Test.kt`, `KotlinTagResolverTest.kt` - the specifications

## Decisions Made

See `key-decisions`. In short: the fingerprint is taken over a JSON tree so that bytes from Axon Server and command objects agree; outcomes are restored from the command class, found from a four-entry list when the payload is bytes; the tag comes from a `CommandMessage` only.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] The key tag was missing from every event because the transaction kept a message-less context**
- **Found during:** Task 1 GREEN (7 of 11 tests still failed after the first implementation)
- **Issue:** `DefaultEventStoreTransaction` keeps the context it is first asked for and tags every event with it. The interceptor asks first, before the handler adds the command to the context, so `Message.fromContext` found no command and `resolve(event, context)` added no tag. The key criterion then matched nothing and every resend was decided again, silently (the failure mode RESEARCH Pitfall 5 warns about, by another route).
- **Fix:** The interceptor passes `Message.addToContext(context, message)` to `eventStore.transaction`, so the context the transaction keeps holds the command. Commented in the code.
- **Files modified:** `IdempotencyInterceptor.kt`
- **Verification:** `IdempotencyTest` 11 of 11, the event-tag test reads the key tag back from the store
- **Committed in:** `aeea561`

**2. [Rule 1 - Bug] A command that arrives over Axon Server has no Java payload, so the plan's object-based design would fail there**
- **Found during:** Task 1 design (read of `CommandConverter`: the connector sends and delivers the payload as `byte[]`)
- **Issue:** `fingerprintOf` over the payload object and `CommandOutcomes.success(command: Any)` need the typed command, which the in-memory test wiring has and Axon Server does not.
- **Fix:** The fingerprint reads a `byte[]` payload as a JSON tree and a typed payload with `valueToTree`, both written with sorted keys. `CommandOutcomes` takes the command class (`success(commandType: Class<*>)`) instead of an instance, and the interceptor derives the class from the payload type or, for bytes, from `STATE_CHANGING_COMMANDS` by message type name. `CommandOutcomesTest` fails when a command of the contracts package is missing from that list. This changes the signature named in the plan; behaviour and test intent are as planned.
- **Files modified:** `CommandFingerprint.kt`, `CommandOutcomes.kt`, `IdempotencyInterceptor.kt`
- **Verification:** `CommandFingerprintTest` (bytes and objects agree), `CommandOutcomesTest`, the Axon Server integration suite passes with keyed commands, which reach the handler as bytes, so the first-use path (fingerprint over bytes, key tag, metadata) ran on Axon Server; the resend path over bytes on Axon Server is plan 03-18
- **Committed in:** `aeea561`

**3. [Rule 2 - Missing critical] The key tag is added only for a command, not for any message in the context**
- **Found during:** Task 1 (resolver design)
- **Issue:** The plan says "when `Message.fromContext(context)` holds the key". The correlation provider copies the key into the metadata of the events of a command, so an event handler of a later service that appends events would have seen that metadata on the event it handles and tagged its own events with the same key.
- **Fix:** `KotlinTagResolver` reads the key from `Message.fromContext(context) as? CommandMessage` only. Covered by `KotlinTagResolverTest#an event appended while another event is handled is never tagged with the key of that event`.
- **Files modified:** `KotlinTagResolver.kt`, `KotlinTagResolverTest.kt`
- **Committed in:** `aeea561`, `0e68617`

---

**Total deviations:** 3 auto-fixed (2 bugs, 1 missing critical)
**Impact on plan:** No scope change. All three are needed for the mechanism to work (1), to work over Axon Server (2) and to stay correct for automations (3).

## Issues Encountered

- The `ForbiddenVoid` finding of `:command-service:detektTest` in `DecisionRecordPublisherTest.kt:273` (`CompletableFuture<Void>` in a test helper of plan 03-07) fails that task when run alone. It is not part of `build` (the full `build` is green) and not touched by this plan; recorded for the orchestrator as out of scope.
- **Qodana was not run to completion.** `scripts/qodana.sh` over the committed HEAD with a fresh work directory (no warm Gradle home, so the container resolved every dependency again) was still in its project-opening stage after 19 minutes, and I stopped it. The post-merge gate of the orchestrator runs it with the shared warm cache. The code was checked by detekt (`:command-service:detekt` clean after one `ReturnCount` fix), spotless and the full `build`, and written without `@Suppress`, `!!` or unused parameters, but the Qodana result for the new files is not known.
- The Spring component suite and the Axon Server integration suite already send keyed commands (plan 03-02 fixtures), so they ran green through the new interceptor in `mise x -- ./gradlew build -x :build-logic:functionalTest` (BUILD SUCCESSFUL in 1m 7s).

## Known Stubs

None.

## Threat Flags

None. T-03-15 (replay with an altered payload) is mitigated by the fingerprint compared on resend and the collision properties; T-03-17 (race of one key) by the key criterion in the append condition, with its Axon Server proof in plan 03-18; T-03-16 stays accepted.

## Next Phase Readiness

Ready for plan 03-14 and 03-15 (a Konsist rule can assert that slices import no idempotency code and that `@Suppress` carries its reason), 03-16 (decision reference and rejection code on every record) and 03-18 (concurrent same-key sends on Axon Server, which also exercise the resend path of the interceptor over byte payloads). A new state-changing command must be added to `STATE_CHANGING_COMMANDS`; `CommandOutcomesTest` fails until it is.

## Self-Check: PASSED

- Created files exist: the eight files of `key-files.created` (FOUND).
- Commits `823fb17`, `aeea561`, `0e68617` are ancestors of HEAD.
- Acceptance criteria, task 1: `idempotency-key-reused` in `IdempotencyRejection.kt` 1, `context: ProcessingContext?` in `KotlinTagResolver.kt` 1, `registerCommandInterceptor` in the enhancer 1, slice files naming `IdempotencyKey` or `Tags.IDEMPOTENCY` 0, `IdempotencyTest` `tests="11" skipped="0" failures="0"` (8 or more required).
- Acceptance criteria, task 2: `sha-256` in `CommandFingerprintTest.kt` 2, `UnsubscribeStudent` in `CommandOutcomesTest.kt` 4, `CommandFingerprintTest` 7, `CommandOutcomesTest` 13 and `KotlinTagResolverTest` 10 tests with zero failures and zero skipped, `mise x -- ./gradlew build -x :build-logic:functionalTest` exits 0.
