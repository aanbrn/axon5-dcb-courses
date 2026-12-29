---
phase: quick-261229-asq
plan: 01
subsystem: api
tags: [kotlin, axon-framework, dcb, rename, jackson]

requires: []
provides:
  - "`SubscribeStudentResult`, `SubscribeStudentRejection`, `UnsubscribeStudentResult` and `UnsubscribeStudentRejection`"
  - "The slice packages `command.slice.subscribestudent` and `command.slice.unsubscribestudent`"
  - "A permanent test of the JSON of both cases of the unsubscribe result"
affects: [G9, resolver tests, SubscriptionKey rename]

actuals:
  tokens: 48968
  tasks: 3
  commits: 4
commits: 4
plan_head_before: 93270e1299c444fb3826c9e810bef14452343957
plan_head_after: e1516b160370b30b4de8a7244d6c2e9686aeaed4

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-results-after-their-com.md
    - .planning/todos/completed/2026-12-20-rename-the-subscribe-and-unsubscribe-slice-packages-after-th.md
  modified:
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt
    - backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/UnsubscribeStudent.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/unsubscribestudent/UnsubscribeStudentSlice.kt
    - backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt
    - docs/adr/0007-kotlin-ids-tags-and-serialization.md
    - docs/adr/0026-one-narrow-decision-model-per-slice.md
    - .claude/CLAUDE.md

key-decisions: []

requirements-completed: [SUBS-01, SUBS-06, SUBS-07, IDEM-01]

coverage:
  - id: D1
    description: "The results and rejection tables of both commands carry the full command name"
    requirement: SUBS-01
    verification:
      - kind: unit
        ref: ":command-service:test --rerun"
        status: pass
      - kind: integration
        ref: ":command-service:integrationTest --rerun"
        status: pass
      - kind: other
        ref: "git grep for the four old type names, no match outside records, ADR-0018 and UP-0014"
        status: pass
    human_judgment: false
  - id: D2
    description: "Both slices and their tests live in the packages of their commands"
    requirement: SUBS-06
    verification:
      - kind: integration
        ref: ":command-service:componentTest --rerun"
        status: pass
      - kind: other
        ref: "git grep -nwE 'slice[./](un)?subscribe' over code and living documents"
        status: pass
    human_judgment: false
  - id: D3
    description: "Decided and restored results come back with the same message type and JSON as before"
    requirement: IDEM-01
    verification:
      - kind: integration
        ref: "temporary ResultWireProbeIntegrationTest, run before the first edit and after each rename"
        status: pass
      - kind: other
        ref: "git diff --exit-code 47344b45 over golden files, events, kernel contracts and rejection codes"
        status: pass
    human_judgment: false
  - id: D4
    description: "The JSON of both cases of the unsubscribe result is pinned"
    requirement: SUBS-06
    verification:
      - kind: unit
        ref: "JsonRoundTripTest#the unsubscribed result is written as its type name alone and reads back as the same singleton"
        status: pass
      - kind: unit
        ref: "JsonRoundTripTest#a not-subscribed rejection carries its type name and code and round trips unchanged"
        status: pass
    human_judgment: false
  - id: D5
    description: "ADRs, event model pages, catalogue, codebase map and CLAUDE.md name the new types and paths"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh, 18 of 18 steps"
        status: pass
    human_judgment: false
  - id: D6
    description: "The two rename todos are closed, the two open resolver todos name files that exist"
    verification:
      - kind: other
        ref: "Task 3 check of status and location of the four todos"
        status: pass
    human_judgment: false

duration: 35min
completed: 2026-12-29
status: complete
---

# Quick task 261229-asq: names of the subscribe and unsubscribe results and slices

**The results, rejection tables and slice packages of `SubscribeStudent` and `UnsubscribeStudent` now carry the full
command name, and the wire form of both results is measured to be unchanged.**

## Performance

- **Duration:** about 35 min
- **Started:** 2026-12-29T01:18:13Z
- **Completed:** 2026-12-29T01:53Z
- **Tasks:** 3
- **Files changed:** 34 (renames counted once)

## Task Commits

1. **Task 1, pinned JSON** - `4ebc1921` (test)
2. **Task 1, rename of the results** - `dd5ea550` (refactor)
3. **Task 2, move of the slice packages** - `74207128` (refactor, four renames)
4. **Task 3, documents and todos** - `e1516b16` (docs)

## Probe runs

The probe is Block B of the plan, the same file in all runs (SHA-1 `4ccbb36d0adbcbbc933b9879811944b84b1693f2` for the
copy brought back). It never entered a commit and is deleted, the copy outside the tree too.

| Run                                  | Code                                | Result                     |
| ------------------------------------ | ----------------------------------- | -------------------------- |
| Before the first edit                | 93270e12                            | 1 test, 0 failures, 26.3 s |
| After the rename of the results      | the tree committed as `dd5ea550`    | 1 test, 0 failures, 24.6 s |
| After the move of the packages       | the tree committed as `74207128`    | 1 test, 0 failures, 23.4 s |

All runs used `mise x -- ./gradlew :command-service:integrationTest --rerun --tests '*ResultWireProbeIntegrationTest'
--console=plain`. The first run without `--rerun` came from the build cache and is not counted.

The probe asserts the exact output, so each passing run returned these eight lines, in this order (`C` stands for
`io.github.aanbrn.courses.contracts.commands`):

```text
C.Subscribed#0.0.1 {"@type":"Subscribed"}
C.Subscribed#0.0.1 {"@type":"Subscribed"}
C.Rejected#0.0.1 {"@type":"Rejected","code":"already-subscribed"}
C.Rejected#0.0.1 {"@type":"Rejected","code":"idempotency-key-reused"}
C.Unsubscribed#0.0.1 {"@type":"Unsubscribed"}
C.Unsubscribed#0.0.1 {"@type":"Unsubscribed"}
C.Rejected#0.0.1 {"@type":"Rejected","code":"not-subscribed"}
C.Rejected#0.0.1 {"@type":"Rejected","code":"idempotency-key-reused"}
```

## Verification

### Task 1, on the tree committed as `dd5ea550`, and again on that commit as the tracer gate

- `mise x -- ./gradlew :contracts-commands:check :serialization-jackson:check :command-service:check
  :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers spotlessCheck --console=plain`:
  `BUILD SUCCESSFUL`. The suites came from the build cache, so they were also executed with `--rerun`: 199 unit, 13
  component and 31 integration tests, no failure.
- `git diff --exit-code 47344b45 -- backend/serialization-jackson/src/test/resources backend/contracts/events
  backend/contracts/kernel docs/catalogues`: exit 0.
- The search for the four old type names in `backend`, `tooling` and `build-logic`: no match.
- The probe file is absent: exit 0.
- Before `4ebc1921`: `:serialization-jackson:check`, both architecture suites, `:koverVerify`, `:checkCoverageTiers` and
  `spotlessCheck`: `BUILD SUCCESSFUL`.

### Task 2, on the tree committed as `74207128`

- `mise x -- ./gradlew :command-service:check :architecture-rules:check :code-rules:architectureTest :koverVerify
  :checkCoverageTiers checkAdrs spotlessCheck --console=plain`: `BUILD SUCCESSFUL`. The three suites of
  `:command-service` and the backend architecture suite were also executed with `--rerun`: 243 tests of
  `:command-service`, no failure.
- `mise x -- scripts/lint.sh typos vale latin-script link-cycles link-anchors editorconfig`: 6 of 6 passed. Vale printed
  five warnings in files that this task does not touch.
- The catalogue comparison with 47344b45: exit 0.
- `git diff --exit-code 47344b45` over golden files, events, kernel and `rejection-codes.md`: exit 0.
- The search for the old package names: no match. The probe file is absent: exit 0.
- All 33 relative links of ADR-0026 and the two event model pages open a file.

### Task 3, on `e1516b16`

- `mise x -- ./gradlew :command-service:check :contracts-commands:check :serialization-jackson:check
  :architecture-rules:check :code-rules:architectureTest :koverVerify :checkCoverageTiers checkAdrs checkUpstreamRecords
  spotlessCheck --console=plain`: `BUILD SUCCESSFUL`. Both architecture suites were also executed with `--rerun`.
- `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-asq" scripts/qodana.sh`: exit 0, 0 problems, HEAD `e1516b16`.
  The work directory is deleted.
- `mise x -- scripts/lint.sh`: exit 0, 18 of 18 steps, `claude-md` among them.
- The last three verify commands of the plan (old names, the two removed phrases of the map, the four todos): exit 0.

## origin/main

Not merged. `git fetch origin main` left `origin/main` at `47344b45`, and `git log HEAD..origin/main` lists no commit.

## Changes that another lane has to make

- `docs/upstream/0014-entity-creator-without-events.md`, lines 81 and 84: the paths of the two slice files get the new
  package directories.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`, unit G8 (line 529): mark it as done in the form of G5 and
  G6, with the date and quick task 261229-asq.

## Decisions Made

None - followed plan as specified.

## Deviations from Plan

No code or document differs from the plan. Three points of execution differ:

1. **No merge in Task 3.** The orchestrator merges at shipping, so only the fetch and the log ran.
2. **Suites executed with `--rerun`.** The build cache answered the plan's commands, and the done criteria ask for a run
   on a real Axon Server.
3. **One command was refused.** The harness safety check could not parse a zsh array expansion around the second
   substitution of Block C. The command held no removal and did not run. It ran again in plain syntax with the six files
   named on the command line.

**Total deviations:** 0 auto-fixed. **Impact on plan:** none.

## Known Stubs

None.

## Next Phase Readiness

Unit G9 can start: both open resolver todos name the moved files, and their line numbers hold.

## Self-Check: PASSED

The four task commits are ancestors of `HEAD`, and the moved slices and closed todos exist on disk.
