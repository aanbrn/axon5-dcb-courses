---
phase: quick-261128-m4x
plan: 01
subsystem: governance
tags: [qodana, detekt, governance, adr, build-logic]
status: complete
requires: []
provides:
  - qodana.yaml exclude list pinned by checkQodanaProfile
  - ADR-0018 amendment of 2026-11-28 with the detekt and Qodana overlap tables
affects: [build-logic, docs/adr, docs/tooling.md, qodana.yaml]
tech-stack:
  added: []
  patterns: [fixed-shape line reader that fails closed and reports line numbers, never text]
key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaExcludeRules.kt
  modified:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt
    - build-logic/src/main/kotlin/courses.governance.gradle.kts
    - build-logic/build.gradle.kts
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt
    - qodana.yaml
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/tooling.md
decisions:
  - Both gates keep every overlapping defect class; no Qodana exclude is added and no detekt rule is switched off
  - The four compiler-duplicate detekt rules stay active because build-logic does not compile with warnings as errors
  - A suppression uses the id of the tool that reports the finding, and both ids where both report it
metrics:
  duration: about 2h
  completed: 2026-11-28
requirements: [TEST-13, CICD-01]
actuals:
  tokens: 40000
  tasks: 3
  commits: 4
plan_head_before: e2fa6f80d15e0f68b22fd1c8cfd6004e903e95cd
plan_head_after: 18dbb1956fd9a4c3da7f699497659d5c16f161ac
---

# Phase quick-261128-m4x Plan 01: detekt and Qodana overlap Summary

`checkQodanaProfile` now pins the `exclude` list of `qodana.yaml` with a fixed-shape line reader, and ADR-0018 records
the full detekt and Qodana overlap (42 duplicates, 11 partial, 72 detekt-only) with the policy that both gates stay.

## What was done

**Task 1 (tracer): the exclude pin.** `QodanaExcludeRules.kt` reads the `exclude` section line by line in one shape
(`  - name:`, `    paths:`, `      - <prefix>`) and reports anything else as `qodana.yaml:<line>: unsupported form`,
without echoing text. It fails on an added, removed or duplicated name, an added or removed path, a name without paths,
a glob and a second `exclude:`. The policy in `courses.governance.gradle.kts` mirrors today's two entries. 10 new
fixtures were written first and all 10 failed on the unchanged code (RED); `QodanaProfileCheckFunctionalTest` now
has 30 tests, all green. `../qodana.yaml` joined the functionalTest inputs.

**Task 2: probe, contradiction check, ADR and docs.**

Compiler-duplicate probe (unmodified copy of the base commit, one probe file per compilation, scratch copy deleted):

| Compilation                                   | `!!` on non-null | `?.` on non-null | impossible cast | unused unary `+`            |
| --------------------------------------------- | ---------------- | ---------------- | --------------- | --------------------------- |
| `:contracts-kernel:compileKotlin`             | error            | error            | error           | error                       |
| `:contracts-kernel:compileTestKotlin`         | error            | error            | error           | error                       |
| `:command-service:compileComponentTestKotlin` | error            | error            | error           | error                       |
| `:build-logic:compileKotlin`                  | no diagnostic    | no diagnostic    | no diagnostic   | `w:` warning, build passes  |

No rule qualifies, so all four stay active and `config/detekt/detekt.yml` is unchanged. Revisit when build-logic
compiles with warnings as errors.

Contradiction check: none bites. No local or parameter named `ignored`, no private function with a framework
annotation, test names are prose in backticks, and the `FunctionNaming` test exclude has Qodana as the stricter twin.
Latent differences are recorded in the ADR with the rule that the stricter verdict stands.

The ADR amendment carries the overlap tables, the both-gates policy, the rejected wholesale de-duplication, the
suppression rule, the probe matrix and the pin. `docs/tooling.md` describes the policy, the suppression rule, the pin
and the new-module step. `qodana.yaml` changed only in comments.

**Task 3: gates.** The CI build command passed (256 tasks). The full `:build-logic:functionalTest` passed (305 tests, 0
failures). `editorconfig-checker`, `reuse lint`, typos and Vale are clean. The first Qodana run found 2 problems in the
new code (`RegExpRepeatedSpace`, `CollectionConcatenationToBuildCollection`); both were fixed in code, and the rerun on
the committed HEAD reported `Analysis results: 0 problem detected`.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Two Qodana findings in the new reader and task code**
- **Found during:** Task 3 (Qodana run)
- **Issue:** a two-space literal in a regex and a chained `+` over three lists
- **Fix:** `Regex(" {2}- name: ...")` and `buildList { addAll(...) }`; no suppression
- **Files modified:** `QodanaExcludeRules.kt`, `QodanaProfileCheck.kt`
- **Commit:** 18dbb19

### Differences from planning-time expectations

- The plan predicted that build-logic only prints `w:` lines for the four compiler warnings. The probe showed that
  build-logic prints a warning only for the unused unary operator and no diagnostic for the other three. The outcome
  (all four rules stay) is the same; the ADR records the observed matrix.
- No ledger file was written for the commit count; `plan_head_before` is the base commit named in the dispatch, and
  `commits: 4` was measured with `git rev-list --count` from it.

## Known Stubs

None.

## Threat Flags

None. The reader is hand-written, adds no dependency and no network surface.

## Verification

- `git diff 796da75 -- StaleSuppressionCheckFunctionalTest.kt` is empty.
- The diff from 796da75 for `*.kt` and `*.kts` has no added line with `Suppress`.
- `qodana.yaml` still has exactly 2 `  - name:` entries; `config/detekt/detekt.yml` has 0 `active: false` blocks.

## Self-Check: PASSED

- FOUND: `QodanaExcludeRules.kt`, ADR amendment (2 `Amendment of 2026-11-28` paragraphs), this summary.
- FOUND commits: 390b11a, ee8a42a, ae9f4bc, 18dbb19.
