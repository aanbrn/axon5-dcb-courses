---
phase: quick-261225-ky7
plan: 01
subsystem: infra
tags: [build-logic, xml-hardening, governance, adr-0029]

requires: []
provides:
  - "build-logic/.../buildlogic/SecureXml.kt: the one hardened XML parser of the build-logic main sources and the walk over element children"
  - "qodana/QodanaAttributeRules.kt: the exact-attribute-set rule of the Qodana policies"
affects: [reduce-coveragetiers-to-the-coverage-policy, map-documents]

actuals:
  tokens: 2692
  tasks: 1
  commits: 1
plan_head_before: 2651acfdd1456074c8ac970d576945be68023a4e
plan_head_after: 93d4a5602272cabfcc369a4b68e77fc54f2be435

tech-stack:
  added: []
  patterns: ["A governed file in an otherwise ungoverned package is listed by file, with its own ask rule"]

key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/SecureXml.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaAttributeRules.kt
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileRules.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaEntryPointRules.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt
    - governance/governed-paths.txt
    - .claude/settings.json

key-decisions:
  - "The plan's decisions 1 to 8 were followed as written"
  - "The commit is attributed to Claude Sonnet 5.6, the model that made it, not to the model named in the batch brief"

patterns-established: []

requirements-completed: [INFRA-12, AIDEV-06]

coverage:
  - id: D1
    description: "SecureXml.kt is the only file of the build-logic main sources that creates an XML parser, no other package under buildlogic imports from the qodana package, and QodanaXml.kt is gone"
    requirement: "INFRA-12"
    verification:
      - kind: other
        ref: "static grep and test chain of the plan's verify block, output 'verify: SecureXml.kt owns the parser and is governed'"
        status: pass
    human_judgment: false
  - id: D2
    description: "A Qodana profile, an entry-point list and a Kover report that declare a DOCTYPE still fail their checks"
    requirement: "INFRA-12"
    verification:
      - kind: integration
        ref: "build-logic functionalTest --tests '*DOCTYPE*' (3 tests, 0 failures)"
        status: pass
    human_judgment: false
  - id: D3
    description: "The move leaves every hardening line unchanged"
    requirement: "INFRA-12"
    verification:
      - kind: other
        ref: "git diff -M --numstat 245e3001 HEAD on SecureXml.kt and QodanaXml.kt: one rename line, 1 added, 17 deleted"
        status: pass
    human_judgment: false
  - id: D4
    description: "SecureXml.kt has its governed entry and ask rule in the commit that creates it"
    requirement: "AIDEV-06"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkClaudeAskRules (build-cache hit on identical inputs) and the exact-line grep of the governed list"
        status: pass
    human_judgment: false

duration: 66min
completed: 2026-12-25
status: complete
---

# Quick 261225-ky7: Shared secure-XML helper Summary

**The hardened XML parser of build-logic now lives in the governed `SecureXml.kt` of the root `buildlogic` package, and
the qodana, detekt and coverage packages import it from there.**

## Performance

- **Duration:** 66 min, of which the Qodana gate took most (one out-of-memory run, the wait, one rerun)
- **Started:** 2026-12-25T09:26:40Z
- **Completed:** 2026-12-25T10:33:00Z
- **Tasks:** 1
- **Files:** 9 in the commit (1 rename, 1 new, 7 modified)

## Accomplishments

- `parseSecurely` and `childElements` moved unchanged into `SecureXml.kt`.
- `attributeProblems` and the now private `attributeMap` moved into `qodana/QodanaAttributeRules.kt`.
- `CoverageTiers.counter` uses `childElements` instead of its own copy of the walk.
- `SecureXml.kt` has an entry in `governance/governed-paths.txt` and an ask rule in `.claude/settings.json`.

## Task Commits

1. **Task 1: Move the hardened XML parser into SecureXml.kt of the root package, with its governance** - `93d4a560`
   (refactor)

The SUMMARY is not committed, as the dispatch asked.

## Decisions Made

None beyond the plan's, except the commit attribution (see Deviations).

## Deviations from Plan

No change to the planned code or governance.

- **Commit attribution.** The batch brief asks for `Co-Authored-By: Claude Opus 5.6`. The commit says
  `Claude Sonnet 5.6`, which is the model that made it and what the harness's attribution reminder gives.
- **Qodana needed two runs.** The first run of `93d4a560` ended with exit 137 ("terminated after running out of
  memory") while other Qodana containers shared the 16 GB Docker VM. It analysed nothing. I waited for them to end and
  ran it again on the same commit. Two other containers started during the rerun; it passed.
- **`git rm` of the governed `QodanaXml.kt`.** Done once, on the permission that the dispatch prompt states. I could not
  confirm that permission myself; the edit hooks of ADR-0015 do not see `git rm`.

## Verification

All Gradle checks before the commit ran on the staged content that became `93d4a560`.

| Command | Result | Ran on |
|---|---|---|
| Static check of the plan's verify block (parser owner, no qodana import, no `QodanaXml.kt`, one governed line) | pass | staged content of `93d4a560` |
| `mise x -- ./gradlew spotlessCheck checkClaudeAskRules checkQodanaProfile :build-logic:functionalTest --tests '*DOCTYPE*' --console=plain` | `BUILD SUCCESSFUL`, 3 DOCTYPE tests; both checks and `compileKotlin` `FROM-CACHE` | staged content of `93d4a560` |
| `mise x -- ./gradlew :build-logic:check --console=plain` | `BUILD SUCCESSFUL` in 5m 14s; lanes: 32 suites, 326 tests, 0 failures, 0 skipped; `detektMain` and Dokka `FROM-CACHE` | staged content of `93d4a560` |
| `mise x -- ./gradlew build --console=plain` | `BUILD SUCCESSFUL` in 3m 21s; both architecture suites, `:koverVerify` and `:checkCoverageTiers` ran | staged content of `93d4a560` |
| `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-ky7" scripts/qodana.sh` | first run exit 137 (out of memory, no analysis); rerun exit 0, 0 problems, "analysing the committed HEAD 93d4a560" | `93d4a560` |
| `git diff -M --numstat 245e3001 HEAD -- .../SecureXml.kt .../qodana/QodanaXml.kt` | one rename line, 1 added, 17 deleted | `93d4a560` |

Not run: `mise x -- scripts/lint.sh`, which the plan leaves to the orchestrator before the push. The planner's mutation
of `disallow-doctype-decl` was not repeated. The Qodana work directory of this item is removed.

## Places left for the follow-up task

All lie outside the files of this item; none was changed. Line numbers were checked against `93d4a560`.

- `.planning/codebase/STRUCTURE.md:113`: says that `qodana/` holds "the Qodana profile policy and its XML readers" and
  that the root package holds only `ExecutableOnPath.kt` and `JavaVersionFile.kt`.
- `.planning/todos/pending/2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md`, front matter and text:
  `CoverageTiers.kt` `17-19` to `18-20`, `114` to `115`, `130` to `131`, `140` to `141`, `170` to `171`, `267` to
  `264`, `300` to `297`.
- `.planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md`, front matter and
  text: `CoverageTiers.kt:280-283` to `277-280`, `QodanaProfileCheck.kt:98-99` to `99-100`. Its list of report-writing
  tasks also lacks `StaleSuppressionCheck.kt:61-64` and `QodanaProfileCheck.kt:90-96`.
- `.planning/todos/pending/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md`:
  `QodanaProfileCheck.kt:21` to `22`, `:74` to `75`.
- `.planning/todos/pending/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md`:
  `governed-paths.txt:221` to `222`.
- `.planning/todos/pending/2026-12-20-cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md`:
  `governed-paths.txt:216-220` to `217-221`.
- `.planning/todos/pending/2026-12-20-move-parsesecurely-into-a-shared-secure-xml-helper.md` and its line in
  `.planning/STATE.md`: this item's own todo, which the orchestrator moves after the merge.

`docs/adr/0018-qodana-profile-and-axon-framework-plugin.md:150` states that the profile check fails on a DOCTYPE; that
is still true and needs no change. `TestSuitesFunctionalTest` keeps its own parser by design.

## Issues Encountered

The Qodana out-of-memory run above. Parallel Qodana runs can exhaust the Docker VM, so a batch that runs several at once
may meet it again.

## Next Phase Readiness

The todo "Reduce CoverageTiers.kt to the coverage policy", which waits for this item, can start after the merge.

## Self-Check: PASSED

- FOUND: `SecureXml.kt` and `qodana/QodanaAttributeRules.kt`; `qodana/QodanaXml.kt` is absent.
- FOUND: commit `93d4a560` as the only commit since `2651acfd`.
