---
phase: quick-261226-uou
plan: 01
subsystem: api
tags: [dcb, idempotency, tag-resolver, axon-framework, kotlin, refactoring]

requires:
  - phase: 03-command-side
    provides: the idempotency check inside the decision (ADR-0021) and the value-class tag resolver (UP-0004)
provides:
  - IdempotencyTagResolver, a decorator that adds idempotency=<key> to the tags of whatever TagResolver is registered
  - KotlinTagResolver reduced to the payload tags, removable as a whole with UP-0004
affects: [UP-0004 removal, tag resolution, idempotency]

actuals:
  tokens: 35966
  tasks: 3
  commits: 3
plan_head_before: 1efcf1c6fd158e28acee970330eecd03fd66bdd6
plan_head_after: ba2b55d5e4925bbcd259ba3fe3db489a3d735042

tech-stack:
  added: []
  patterns:
    - A rule of the project decorates an Axon component, so that the workaround beneath it can be deleted alone

key-files:
  created:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolver.kt
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolverTest.kt
    - .planning/todos/completed/2026-12-20-split-the-idempotency-tag-out-of-kotlintagresolver.md
  modified:
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt
    - docs/adr/0007-kotlin-ids-tags-and-serialization.md
    - docs/adr/0021-idempotency-keys-inside-the-decision.md
    - docs/upstream/0004-tag-resolver-value-classes.md
    - docs/catalogues/business-rules.md
    - .planning/codebase/ARCHITECTURE.md
    - .claude/CLAUDE.md

key-decisions:
  - "The key tag is a decorator of the TagResolver component and not part of the value-class workaround, so that removing UP-0004 does not touch the idempotency check"

requirements-completed: [IDEM-01]

coverage:
  - id: D1
    description: "IdempotencyTagResolver adds the key of the handled command to the tags of an event, around any resolver, and the stored events carry the same tags as before"
    requirement: IDEM-01
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyTagResolverTest.kt"
        status: pass
      - kind: integration
        ref: "mise x -- ./gradlew :command-service:integrationTest --rerun (31 tests)"
        status: pass
    human_judgment: false
  - id: D2
    description: "KotlinTagResolver resolves the payload tags only and names no command, metadata key or idempotency"
    verification:
      - kind: unit
        ref: "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/KotlinTagResolverTest.kt"
        status: pass
      - kind: other
        ref: "! grep -qiE 'idempoten|MetadataKeys|CommandMessage|ProcessingContext' KotlinTagResolver.kt"
        status: pass
    human_judgment: false
  - id: D3
    description: "A missing registration of the decorator fails the unit and component suites"
    requirement: IDEM-01
    verification:
      - kind: other
        ref: "mise x -- ./gradlew :command-service:test :command-service:componentTest --continue, run before the registration: 9 unit and 2 component tests failed"
        status: pass
    human_judgment: false
  - id: D4
    description: "ADR-0007, ADR-0021, UP-0004, the map documents and CLAUDE.md describe the two units"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh; checkAdrs checkUpstreamRecords"
        status: pass
    human_judgment: true
    rationale: "The checks prove structure, links and prose style, not that the texts describe the code correctly"
  - id: D5
    description: "The todo lies in completed with its outcome"
    verification:
      - kind: other
        ref: "test ! -e pending/<todo> && grep -q '^status: completed$' completed/<todo>"
        status: pass
    human_judgment: false

duration: 19min
completed: 2026-12-26
status: complete
---

# Quick task 261226-uou: Split the idempotency tag out of KotlinTagResolver Summary

**A new `IdempotencyTagResolver` decorates the tag resolver of the command service and adds `idempotency=<key>`, so
`KotlinTagResolver` is now only the UP-0004 workaround and can be deleted as a whole.**

## Performance

- **Duration:** 19 min, of which the full lint took about 11 min
- **Started:** 2026-12-26T16:39:00Z
- **Completed:** 2026-12-26T16:57:36Z
- **Tasks:** 3
- **Files changed:** 20

## Accomplishments

- `IdempotencyTagResolver` adds the key of the handled command around whatever resolver is registered. No event gets
  another tag than before.
- `KotlinTagResolver` has one `resolve` and no word about commands or keys.
- ADR-0007, ADR-0021, UP-0004, the map documents, CLAUDE.md, the catalogue and the work plan describe the two units, and
  the todo is completed.

## Task Commits

1. **Task 1: Give the idempotency tag its own decorator** - `315b5b66` (refactor)
2. **Task 2: Let the decisions and the upstream record describe the two units** - `fe3f8fbd` (docs)
3. **Task 3: Update the map and CLAUDE.md, close the todo** - `ba2b55d5` (docs)

The plan puts the new test and the new class in one commit, so there is no separate `test(...)` commit.

## Failures seen without the registration

With `IdempotencyTagResolver` written, `KotlinTagResolver` reduced and the enhancer unchanged, 9 of 191 unit tests and
2 of 13 component tests failed, as planning saw:

- `IdempotencyTest` (7):
  - a key that is reused with another payload is rejected as reused and appends nothing
  - every event of a command holds the key as a tag and the key and the fingerprint as metadata
  - a key that is reused for another command is rejected with the result type of that command
  - a course creation that is sent again with its key returns Created and appends nothing
  - a registration that is sent again with its key returns Registered and appends nothing
  - a subscription sent again after later changes returns Subscribed and appends nothing
  - a rejected command is decided afresh when it is sent again with the same key
- `DecisionRecordCoreTest` (1): a key reused for another payload reaches the record as idempotency-key-reused
- `DecisionReferenceTest` (1): a decision record event carries no command metadata and no idempotency tag
- `CommandServiceComponentTest` (2):
  - the Axon configuration holds the production tag resolver, capture engine and retrying command bus
  - the command interceptors include idempotency and rejection code, and a resent registration appends once

Before that, the two compilations failed only on the unresolved `IdempotencyTagResolver`.

## Verification

| Command                                                                                                                                                                 | Result                                                                  | Commit                      |
| ----------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------- | --------------------------- |
| `mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain` | BUILD SUCCESSFUL                                                        | content of `315b5b66`       |
| `! grep -qiE 'idempoten\|MetadataKeys\|CommandMessage\|ProcessingContext' .../KotlinTagResolver.kt`                                                                        | exit 0                                                                  | content of `315b5b66`       |
| `mise x -- ./gradlew :command-service:test --rerun :command-service:componentTest --rerun :command-service:integrationTest --rerun --console=plain`                        | BUILD SUCCESSFUL, 191 unit, 13 component, 31 integration, no failure    | content of `315b5b66`       |
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`                        | BUILD SUCCESSFUL                                                        | content of `fe3f8fbd`       |
| `mise x -- scripts/lint.sh typos vale latin-script link-cycles link-anchors editorconfig`                                                                                 | exit 0, 6 of 6 steps passed                                             | content of `fe3f8fbd`       |
| `mise x -- ./gradlew :command-service:check :architecture-rules:architectureTest :code-rules:architectureTest :koverVerify :checkCoverageTiers checkAdrs checkUpstreamRecords spotlessCheck --console=plain` | BUILD SUCCESSFUL                                                        | `ba2b55d5`                  |
| `test ! -e .planning/todos/pending/<todo> && grep -q '^status: completed$' .planning/todos/completed/<todo>`                                                              | exit 0                                                                  | `ba2b55d5`                  |
| `mise x -- scripts/lint.sh`                                                                                                                                              | exit 0, 18 of 18 steps passed, `shell-tests-and-isolation` in 646 s     | `ba2b55d5`                  |

Qodana ran on the merged branch (`d1ef28a6`) with `mise x -- scripts/qodana.sh`: 0 problems, no baseline.

## Main

`git fetch origin main` followed by `git log --oneline HEAD..origin/main` listed no commit, so nothing was merged.
`origin/main` was at `53ccc6fe`.

## Deviations from Plan

No auto-fixed issue. Two points differ from a literal reading of the plan or the brief:

- The Gradle build cache served the command service suites of the Task 1 verify command, so the three suites were also
  run with `--rerun`, which proves them on a live Axon Server.
- The commits end with `Co-Authored-By: Claude Sonnet 5.6`, the model that wrote them and the trailer of the session,
  not the `Claude Opus 5.6` line of the common executor brief.

## Issues Encountered

None.

## User Setup Required

None - no external service configuration required.

## Next Steps

- The orchestrator commits this file and the planning files.
- No governed path changed, so the pull request needs no `governance-approved` label.

## Self-Check: PASSED

The three created files exist, and `315b5b66`, `fe3f8fbd` and `ba2b55d5` are ancestors of HEAD.
