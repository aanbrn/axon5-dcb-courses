---
phase: quick-261128-ol9
plan: 01
subsystem: build-logic
tags: [kotlin, compiler-warnings, detekt, adr-0018, build-logic]
requires:
  - phase: quick-261128-m4x
    provides: the compiler-duplicate probe and the revisit condition for the four detekt rules
provides:
  - allWarningsAsErrors for every build-logic Kotlin compilation
  - ADR-0018 amendment with the root cause, probe matrix, rejected override and per-rule outcome
affects: [build-logic, docs/adr/0018, docs/tooling.md]
tech-stack:
  added: []
  patterns: [project-level kotlin compilerOptions convention reaching kotlin-dsl compile tasks]
key-files:
  created: []
  modified:
    - build-logic/build.gradle.kts
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/tooling.md
key-decisions:
  - "build-logic keeps the kotlin-dsl language and API version 2.2; overriding it is a rejected alternative with revisit condition (Gradle raises the kotlin-dsl language version to 2.3 or later, or the detekt version changes)"
  - "All four compiler-duplicate detekt rules stay active; config/detekt/detekt.yml is unchanged"
requirements-completed: [INFRA-12, TEST-13]
duration: ~45 min
completed: 2026-11-28
status: complete
actuals:
  tokens: 14000
  tasks: 3
  commits: 2
plan_head_before: f4ad25150d60a9ac5d9fea0e6c7c08b1e036a92b
plan_head_after: 0175cc3ba0a791e0bd88775b242cf02f97dc91e6
---

# Phase quick-261128-ol9 Plan 01: allWarningsAsErrors for build-logic Summary

**build-logic now fails every Kotlin compilation on a compiler warning through one project-level `allWarningsAsErrors` line, and the four compiler-duplicate detekt rules stay active because the kotlin-dsl plugin compiles at language version 2.2.**

## Accomplishments

- `build-logic/build.gradle.kts` sets `kotlin { compilerOptions { allWarningsAsErrors.set(true) } }`. The committed build-logic sources compile cleanly on main, test (no sources) and functionalTest. No suppression, no language-version override.
- Root cause reproduced with logs: the `kotlin-dsl` plugin 6.7.13 (Gradle 9.9.2, Kotlin 2.4.21) sets language and API version 2.2. At 2.2 the compiler reports only `Expression is unused.` for the four-construct probe. With language version 2.3 or 2.4 (scratch override) it also reports the unnecessary `!!`, the unnecessary `?.` and the impossible cast. detekt reports all four in build-logic.
- ADR-0018 has the third amendment `### Compiler warnings in build-logic` and docs/tooling.md states the current reason with the phrase `language version 2.2` and a link to the anchor.

## Probe evidence (kept in ~/.cache/axon5-dcb-courses/ol9-evidence/)

First probe matrix (before the change, scratch copy of the base commit):

| Compilation | `!!` | `?.` | cast | unused `+2` |
| --- | --- | --- | --- | --- |
| build-logic compileKotlin, 2.2, no flag (before-stock.log) | none | none | none | warning |
| language 2.3 / API 2.2 override (before-lv23.log) | warning | warning | warning | warning |
| language and API 2.4 override (before-lv24.log) | warning | warning | warning | warning |
| detektMain (before-detekt.log) | reported | reported | reported | reported |

Second probe matrix (scratch copy of the committed change):

| Compilation | Result |
| --- | --- |
| compileKotlin, four constructs (after-main.log) | FAILED, only `Expression is unused.` listed |
| precompiled script plugin, top level and in a function (after-script.log) | FAILED on both lines |
| compileTestKotlin (after-test.log) | FAILED |
| compileFunctionalTestKotlin (after-functionalTest.log) | FAILED |
| continuation form `+ 3 + 4`, build-logic compileKotlin (after-continuation-buildlogic.log) | BUILD SUCCESSFUL, no diagnostic |
| continuation form, detektMain (after-continuation-detekt.log) | `[UnusedUnaryOperator]` reported |
| continuation form, `:contracts-kernel:compileKotlin` (after-continuation-module.log) | BUILD SUCCESSFUL |
| four constructs, `:contracts-kernel:compileKotlin` (after-module-four.log) | FAILED on all four (extra probe for the ADR matrix) |

Rejected alternative: language/API version override on build-logic compile tasks. It worked in a scratch copy (clean compile at 2.4, a root build script called a build-logic object: before-lv24-rootscript.log), but it departs from the kotlin-dsl plugin configuration. Recorded in the ADR with its revisit condition. Approved by the author.

Per-rule outcome: `UnnecessaryNotNullOperator`, `UnnecessarySafeCall`, `UnsafeCast` stay (build-logic compilation silent at 2.2, detekt reports); `UnusedUnaryOperator` stays (continuation form compiles silently in build-logic and in a module, detekt reports it).

## Gates

- CI build command (`build checkDependencyLicences checkStaleSuppressions` with the plan's exclusions, run via `mise x --`): BUILD SUCCESSFUL in 7m 5s; includes detekt on every compilation, checkStaleSuppressions, architecture tests, checkAdrs.
- `:build-logic:functionalTest`: BUILD SUCCESSFUL in 12m 21s; 305 tests, 0 skipped, 0 failures, 0 errors.
- editorconfig-checker, reuse lint, typos (changed files), Vale (changed files via the commit hook and manually): clean.
- Qodana (`scripts/qodana.sh`, committed HEAD 0175cc3): `Analysis results: 0 problem detected`.
- No `Suppress` line added to any Kotlin file since 5fd7334. `config/detekt/detekt.yml` is byte-identical to 5fd7334.

## Governed files for the merge prompt

- `build-logic/build.gradle.kts` (governance/governed-paths.txt line 187). `config/detekt/detekt.yml` is unchanged.

The build gained no task and no plugin, so it stays as fast as before. The one-off cost is a rebuild of build-logic, because its compiler options changed.

## Task Commits

1. Task 1 (tracer): `38bc3bf` feat(quick-261128-ol9): treat compiler warnings as errors in build-logic
2. Task 2: `0175cc3` docs(quick-261128-ol9): record the build-logic compiler-warning probe and the four detekt rules
3. Task 3: verification only, no commit

## Deviations from Plan

None in the sense of the deviation rules. Notes:

- `spotlessApply` and the other tools need `mise x --` in this worktree (shfmt, taplo and node are not on PATH otherwise); the verify lines in the plan name them without it.
- Vale flagged the bare word `functionalTest` in the first draft of the ADR text; it was put in code format before the commit.
- The plan commit ledger file under the git dir could not be written by the file tools; `commits:` is measured against the known base f4ad251 (`git rev-list --count f4ad251..HEAD` = 2).
- An extra probe (four constructs in `:contracts-kernel`) was run so that the module row of the ADR matrix rests on logs, not on the earlier amendment.
- `:build-logic:detektMain` prints "596 compiler errors found during analysis" (generated accessors on its classpath). The same number appears in the pre-change scratch run, so it is pre-existing and unrelated.
- The ADR matrix marks cells that were not probed as "not probed" instead of copying planning-time claims.

## Known Stubs

None.

## Threat Flags

None. The change adds one compiler flag and documentation.

## Self-Check: PASSED

- build-logic/build.gradle.kts, docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, docs/tooling.md modified and committed (38bc3bf, 0175cc3 are ancestors of HEAD).
- Evidence logs present under ~/.cache/axon5-dcb-courses/ol9-evidence/; scratch copies and tar files removed.
