---
phase: quick-261215-8yf
plan: 01
subsystem: upstream-contribution
tags: [detekt, gradle-plugin, kotlin-gradle-plugin, upstream, UP-0035]
requires: []
provides:
  - "One new local commit ebd7e9d864 in the detekt scratch clone that replaces the over-engineered fix of detekt/detekt#9993"
  - "UP-0035 with the maintainer review, the new contract, the new commit and the new short pull request body"
  - "Reply draft to the maintainer review"
affects: [UP-0035, detekt/detekt#9993]
actuals:
  tokens: 24000
  tasks: 3
  commits: 1
plan_head_before: bb5f67d47c82d58821f5180707630f6be71b0ecb
plan_head_after: 0d2eab99d577dddf4594dea14b745227db7fa8b8
tech-stack:
  added: []
  patterns: ["one range check instead of build-time CLI introspection"]
key-files:
  created:
    - .planning/quick/261215-8yf-rework-detekt-pr-9993-up-0035-to-the-sim/261215-8yf-REPLY-DRAFT.md
  modified:
    - docs/upstream/0035-detekt-plugin-default-language-version.md
key-decisions:
  - "The window is three versions below to one above detekt's own Kotlin; the lower bound is documented, the upper bound is observed only"
  - "The one build script line (Kotlin Gradle plugin API on the unit test suite) stays, because buildHealth fails without it"
requirements-completed: [UPS-01, UPS-03]
duration: 24min
completed: 2026-12-15
status: complete
---

# Phase quick-261215-8yf Plan 01: Rework detekt PR 9993 to the simplest fix Summary

**The detekt fix shrinks to one helper, one range check and two named offsets (three below, one above detekt's own Kotlin), as one new unpushed commit `ebd7e9d864` on top of `5683203d83`; UP-0035 and a reply draft to 3flex say the same.**

## Performance

- **Duration:** about 24 min
- **Completed:** 2026-12-15
- **Tasks:** 3
- **Files modified in this repository:** 2 (the record and the new reply draft); 3 in the clone

## Accomplishments

- Clone `detekt` (outside this repository): commit `ebd7e9d864c9fa119753abc565c0cb84fb4780ad`, `Simplify the default Kotlin version fallback`, parent `5683203d83291cd2c98e7ac4ff00099d370af275`, not pushed, status clean, `origin/fix/type-resolution-default-language-version` still `5683203d83`.
- `git diff --numstat b8e3d96962 HEAD`: `detekt-gradle-plugin/build.gradle.kts` 1/0, `SharedTasks.kt` 45/12, `DetektJvmSpec.kt` 75/2.
- `DetektJvmSpec`: 10 of 10 pass (2 existing, 3 new cases for (a) to (c), 5 rows of the window table for (d): `2.1 false`, `2.2 true`, `2.5 true`, `2.6 true`, `2.7 false`).
- All gates and end-to-end runs pass without the build cache (below).
- UP-0035 updated (`updated: "2026-12-15"`, new first paragraph of Contract, new subsection `Maintainer review of 2026-12-14 and the simpler fix`, new Pull request draft body) and `261215-8yf-REPLY-DRAFT.md` written.

## Task Commits

1. **Task 1 (tracer): the simpler fix** - `ebd7e9d864` in the detekt clone (not part of this repository)
2. **Task 2: gates, publish, end-to-end runs** - no code change, no amend needed
3. **Task 3: UP-0035 and the reply draft** - `0d2eab99` in this repository (`docs(quick-261215-8yf)`)

## Gates (clone, JDK 17, `--no-daemon`, no GitHub token, `-PenablePTS=false`, `--no-build-cache`; logs in `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/up35-detekt/logs/r10`)

| Log | Command | Result |
|-----|---------|--------|
| `spec.log` | `-pdetekt-gradle-plugin test --rerun --tests 'dev.detekt.gradle.DetektJvmSpec'` (on the committed tree) | exit 0, 10 of 10 |
| `plugin-build.log` | `-PwarningsAsErrors=true --rerun-tasks -pdetekt-gradle-plugin build -x detekt` | exit 0, 2 min 46 s, 32 tasks executed, 0 `FROM-CACHE`; unit suite 29 tests, `functionalTest` 148 tests with 29 skipped, `functionalTestMinSupportedGradle` 2 |
| `plugin-detekt.log` | `--rerun-tasks -pdetekt-gradle-plugin detektMain detektTest detektFunctionalTest detektTestFixtures` | exit 0, 23 tasks executed, 0 `FROM-CACHE` |
| `buildhealth.log` | `--rerun-tasks :detekt-gradle-plugin:buildHealth` | exit 0, 102 tasks executed, 0 `FROM-CACHE` |
| `publish.log` | `-Dsnapshot=true publishToMavenLocal` | exit 0 |
| `e2e-kgp25.log` | `-p r4-kgp25 clean compileKotlin detektMain` | exit 0; `--api-version 2.5 --language-version 2.5`; 0 compiler-errors messages |
| `e2e-reverse.log` | `-p r4-reverse ...` (Kotlin Gradle plugin 2.4.21, smart-cast example) | exit 0; both flags 2.4; 0 compiler-errors messages |
| `e2e-kgp21.log` | `-p r4-kgp21 ...` (2.1.21) | exit 0; 0 `--language-version`, 0 `--api-version`; `detektMain` reached the CLI |
| `e2e-kgp25-cli-alpha7.log` | `-p r4-kgp25-cli-alpha7 ...` (Kotlin Gradle plugin 2.5.0, 2.0.0-alpha.7 CLI selected, `Uuid.generateV7()`) | exit 0; both flags 2.5; 0 compiler-errors messages |

Flag order on the command line: the API flag first, then the language flag. In this repository: `checkUpstreamRecords` and `spotlessCheck` pass; `mise x -- scripts/lint.sh` on the committed tree: 14 of 14 steps passed. No Kotlin or Gradle file of this repository changed, so Qodana does not apply.

## Production diff

`SharedTasks.kt` (clone): the two convention blocks of each registration function became one call of `setKotlinVersionConventions(languageVersion, apiVersion)`; added the helper, `isSupportedByCli`, the constants `SUPPORTED_OLDER_LANGUAGE_VERSIONS = 3` and `SUPPORTED_NEWER_LANGUAGE_VERSIONS = 1` (each with a one-line comment; the upper one says "Observed, not documented") and a private `majorAndMinor`. No tool-version check, no free-argument check, no class loader read, no range fields in BuildConfig.

## Decisions Made

- The `libs.kotlin.gradlePluginApi` test-suite line stays. The orchestrator asked to try without it first: with the spec as written, `buildHealth` fails ("These transitive dependencies should be declared directly: `testImplementation(libs.kotlin.gradlePluginApi)`", log `buildhealth-try1.log`), because the compile-task cases need `KotlinJvmCompile` and `KotlinVersion`, which live only in the plugin API artifact. Dropping those cases would drop D-05 (b) and (c). So the build script differs from the base by exactly this one added line.
- Lines of the new record text that point to the contract instead of repeating it (orchestrator addition 3).

## Deviations from Plan

**1. [Plan inconsistency] "No kidding." is not in the review**
- **Found during:** Task 3
- **Issue:** The plan asks for the quoted review text "including the quote of the AI footer and 'No kidding.'". The review on GitHub (read-only calls) has no such text: its body is `> Prepared with an AI coding agent` followed by "This looks like an over-engineered solution and I think this can be fixed with something much simpler.", and there are no inline comments and no other comment by 3flex on #9993 or #9992.
- **Fix:** the record quotes what the review says and nothing more.

**2. [Rule 2 - CLAUDE.md] Commit trailer of this repository**
- The detekt clone commit carries `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>` as ordered. The commit in this repository carries the trailer of the session's attribution rule (`Claude Sonnet 5.5`).

**3. [Rule 1 - Vale] Fixed a Vale finding in the record**
- The first commit attempt was refused by the pre-commit Vale step (`kotlin` outside a code span in a quoted build message); the text was reworded and committed.

**Total deviations:** 3 (one plan inconsistency, two minor). **Impact:** none on the code or the verification.

## Issues Encountered

None beyond the above. No gate failed, so no amend was needed.

## `gh` calls made (all reads, no write)

- `gh api repos/detekt/detekt/pulls/9993/reviews` (twice, once filtered)
- `gh api repos/detekt/detekt/issues/9993/comments`
- `gh api repos/detekt/detekt/pulls/9993/comments --jq length` (0)
- `gh api repos/detekt/detekt/issues/9992/comments` (no comments)

Nothing was pushed or published; the remote-tracking ref of the pull request branch is unchanged.

## Known Stubs

None.

## Threat Flags

None.

## Next Phase Readiness

The author reviews the code of `ebd7e9d864` in the clone; after his approval: push, body edit (`gh pr edit 9993 --body-file`, the body is the Pull request draft of UP-0035), the reply of `261215-8yf-REPLY-DRAFT.md`, the re-requested review.

## Self-Check: PASSED

- Clone commit `ebd7e9d864` is on `HEAD` of the clone with `5683203d83` as parent; this repository's commit `0d2eab99` exists; both files exist (`261215-8yf-REPLY-DRAFT.md`, the record).
