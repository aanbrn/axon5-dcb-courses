---
phase: quick-261226-uou
verified: 2026-12-26T17:16:19Z
status: passed
score: 7/7 must-haves verified
covered_files:
  - ".claude/CLAUDE.md"
  - ".planning/quick/261226-uou-split-the-idempotency-tag-out-of-kotlint/261226-uou-PLAN.md"
  - ".planning/quick/261226-uou-split-the-idempotency-tag-out-of-kotlint/261226-uou-SUMMARY.md"
  - "backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt"
  - "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolver.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/EventTagsTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolverTest.kt"
  - "docs/adr/0007-kotlin-ids-tags-and-serialization.md"
  - "docs/adr/0021-idempotency-keys-inside-the-decision.md"
  - "docs/catalogues/business-rules.md"
  - "docs/upstream/0004-tag-resolver-value-classes.md"
covered_digest: "v4:sha256:cdacf5448aa54be6c9cc82f6fcb0aa4f4028a32b103fb500e5f6cc9439637b9b"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261226-uou: Split the idempotency tag out of KotlinTagResolver, Verification Report

**Goal:** the value-class workaround (UP-0004) and the tag `idempotency=<key>` (D-10) are two units, so that the
workaround can be removed without touching the idempotency check.
**Verified:** 2026-12-26 at `d1ef28a6`, updated for `9d83fb3d`
**Status:** passed. The one warning is resolved in `9d83fb3d`.
**Re-verification:** No, initial verification.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | An event of a keyed command carries `idempotency=<key>` beside its payload tags, in the unit fixture, in the Spring context and on Axon Server | VERIFIED | 191 unit, 13 component and 31 integration tests pass, run live with `--rerun`. Mutation 1 makes 16 of them fail |
| 2 | An event without a unit of work, a decision record and an event appended while a non-command message is handled get no key tag | VERIFIED | `IdempotencyTagResolverTest`, `DecisionReferenceTest`. Mutation 2 (read the key from any message) fails the "another event" test |
| 3 | `KotlinTagResolver` resolves payload tags only and names no command, metadata key or idempotency | VERIFIED | Whole file read (97 lines): one `resolve`, no such import, name or KDoc word. Nothing in `command.idempotency` names the class |
| 4 | The decorator composes with whatever `TagResolver` is registered, one that reads the unit of work included | VERIFIED | `registerDecorator(TagResolver::class.java, 0)`, enhancer line 98. Mutation 2 (drop the context for the delegate) fails the context-aware test |
| 5 | A test fails when the decorator is not registered | VERIFIED | Mutation 1, below |
| 6 | The marker, ADR-0007, ADR-0021, UP-0004, the coverage tiers, the map documents and `.claude/CLAUDE.md` describe two units | VERIFIED | Diffs read against the code. `CoverageTiers.kt` lines 44 and 45 already hold `command.idempotency.*` and `command.KotlinTagResolver*`. The three changed `CLAUDE.md` rows equal those of `ARCHITECTURE.md` |
| 7 | The todo is completed | VERIFIED | In `todos/completed` with `status: completed` and an Outcome section; gone from `pending` |

**Score:** 7/7 truths verified (0 present, behavior-unverified).

### Mutations

Each ran in a temporary clone of `d1ef28a6` in the session scratchpad. The lane was not edited. `9d83fb3d` changes no
production code and no test code besides one KDoc line, so the results hold for it.

| # | Mutation | Result |
| - | -------- | ------ |
| 1 | Delete the `registerDecorator(TagResolver...)` line | 9 of 191 unit, 2 of 13 component and 5 of 31 integration tests fail. The unit and component names equal the SUMMARY list |
| 2 | `delegate.resolve(event)` without the context, and the key read from any message | 2 of 6 tests of `IdempotencyTagResolverTest` fail, one for each change |
| 3 | Delete the registration of `KotlinTagResolver` (unit and component only) | 42 of 191 unit and 7 of 13 component tests fail. The wiring test of the tag resolver still passes, see Information 1 |

### Moved tests compared with `53ccc6fe`

No behaviour case is lost. Payload tests of `KotlinTagResolverTest` are unchanged.

| Case at `53ccc6fe` | Now in `IdempotencyTagResolverTest` |
| ------------------ | ----------------------------------- |
| command with a key | same, on a stub delegate. The composition with the real resolver stays proven by `IdempotencyTest` and the integration tests |
| published without a unit of work, key in metadata | same, and stronger: both forms equal the payload tag |
| command without a key | same |
| another event with a key is handled | same |
| unit of work without a message | same |
| (none) | new: a decorated resolver that reads the unit of work receives it |

One assertion is narrower: the component test pinned the class `KotlinTagResolver` in the Spring context and now pins
only the outer `IdempotencyTagResolver`.

### Required Artifacts and Key Links

`verify.artifacts`: 5 of 5 pass. `verify.key-links`: 3 of 3 verified. The new class is wired by the enhancer and used in
the running context (truths 1 and 5). No value is hardcoded: the key comes from the metadata of the handled command.

### Behavioral Spot-Checks

| Command | Result |
| ------- | ------ |
| `./gradlew :command-service:test :command-service:componentTest :command-service:integrationTest :architecture-rules:architectureTest :code-rules:architectureTest`, each with `--rerun` | BUILD SUCCESSFUL: 191, 13, 31, 85 and 48 tests, no failure, none skipped |

These runs were at `d1ef28a6`. For `9d83fb3d` the orchestrator reports that `:command-service:test` and the
architecture suites passed on its content; they were not re-run here.

Not re-run here: `koverVerify`, `checkCoverageTiers`, `scripts/lint.sh` and Qodana. The SUMMARY records Qodana as
0 problems at `d1ef28a6`. `9d83fb3d` changes a Kotlin file after that run, so `verify-before-commit` section 3 asks for
another one before the push.

Step 7c (probes): not applicable.

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| `IDEM-01` | SATISFIED | Truths 1 and 2. The catalogue row now lists the six tests of the new class |

## Findings

### Resolved in `9d83fb3d`

Checked in the diff `d1ef28a6..9d83fb3d` (four files) and against the cited lines.

- Warning: the pending todo about ADR-0007 now cites `146-147`, in the front matter and in the Problem section. Those
  lines hold the bullet "Revisit the codec decision".
- `CONCERNS.md` now cites `ConflictRetry.kt:35,93,132,167`, the four `UPSTREAM:` markers of the file.
- `ARCHITECTURE.md` step 8 now cites `retry/ConflictRetry.kt:168`, the line of `finalFailure`.
- The first KDoc line of `EventTagsTest.kt` now says "the payload tags of every event class", which is what the test
  checks.

### Information

1. The test name `the Axon configuration holds the production tag resolver, ...`
   (`CommandServiceComponentTest.kt:218`) stays, as the orchestrator decided: the test reads the resolver that the
   production configuration holds. It asserts only the outer class; the third mutation shows that the behaviour tests
   catch a missing `KotlinTagResolver`.
2. `IdempotencyTagResolver` KDoc links back to its user `[IdempotencyInterceptor]`, which links to it. Both are in one
   package, so there is no code ring. Dropping the link is the author's choice.
3. One runtime difference, tags unchanged: `KotlinTagResolver` now inherits Axon's default `resolve(event, context)`,
   which caches payload tags by event identifier for the unit of work (read in the 5.4.3 sources). Before, they were
   computed on every call. The key is added outside the cache.
4. `.planning/STATE.md:207` still links the todo under `pending`. The orchestrator updates `STATE.md`.

### Line numbers

Every citation of a changed source file in the map documents and the two re-cited todos points to the line it means
(enhancer 91-93, 94, 109, 119, 142-145, 147-150, 149, 151, 177-220, 195-210; `KotlinTagResolver.kt` 37 and 48-96;
`IdempotencyInterceptor.kt` 68, 73-78, 104-131). The drift found in the first pass is resolved above.

### Old single unit

A search of code, tests and documents found no present-tense text that still gives the key tag to `KotlinTagResolver`.
What remains are records of their time (spikes, completed todos, a `STATE.md` history row, the ADR update notes that
say "used to") and the test name of Information 1.

### Review questions of ADR-0029

Code and test files, the enhancer and the interceptor were judged whole. For the long documents the changed sections
were read, and purpose and name were judged for the whole; a full duplicate search of their other sections was not made.

| Artifact | 1 purpose | 2 one owner | 3 direction | 4 name |
| -------- | --------- | ----------- | ----------- | ------ |
| `IdempotencyTagResolver.kt` | yes | yes (ADR-0021 owns the rule, the KDoc documents the code) | yes (Information 2) | yes |
| `KotlinTagResolver.kt` | yes | yes | yes | yes |
| `IdempotencyInterceptor.kt` | yes | yes | yes | yes |
| `CommandServiceConfigurationEnhancer.kt` | no, older: also declares `ConflictRetryExecutor` and `RecorderGuard` | yes | no, older, same cause (todo of audit T-84) | yes |
| `IdempotencyTagResolverTest.kt`, `KotlinTagResolverTest.kt` | yes | yes | yes | yes |
| `EventTagsTest.kt`, `CommandServiceComponentTest.kt` | yes | yes | yes | yes (Information 1 on a test name) |
| ADR-0007 | no, older: three decisions (todo of audit T-16) | yes | yes | yes |
| ADR-0021, UP-0004 | yes | yes | yes | yes |
| Map documents, `CLAUDE.md`, catalogue (generated), work plan, todos | yes | yes | yes | yes |

## Human Verification Required

None.

## Gaps Summary

No gap. The two units exist, are wired and are proven by tests that fail when either registration is removed.

---

_Verified: 2026-12-26T17:16:19Z_
_Verifier: Claude (gsd-verifier)_
