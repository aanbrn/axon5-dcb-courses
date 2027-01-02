---
phase: quick-270102-hno
verified: 2027-01-02T12:05:44Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - ".planning/PROJECT.md"
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/TESTING.md"
  - ".planning/quick/270102-hno-no-tracked-live-artifact-retells-a-decis/270102-hno-PLAN.md"
  - ".planning/quick/270102-hno-no-tracked-live-artifact-retells-a-decis/270102-hno-SUMMARY.md"
  - ".planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md"
  - "backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt"
  - "backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt"
  - "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CapacityTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IgnorableCodePointsTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/StudentNameTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGeneratorTest.kt"
  - "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt"
  - "backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt"
  - "backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt"
  - "backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironment.kt"
  - "build-logic/src/functionalTest/resources/junit-platform.properties"
  - "build-logic/src/main/kotlin/courses.detekt.gradle.kts"
  - "build-logic/src/main/kotlin/courses.test-suites.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt"
  - "docs/adr/0010-test-levels-as-jvm-test-suites.md"
  - "docs/adr/0033-execution-of-the-build-logic-testkit-suite.md"
  - "docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md"
  - "docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md"
  - "scripts/ci/dump-java-processes.sh"
  - "settings.gradle.kts"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt"
  - "tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt"
covered_digest: "v4:sha256:2a8238a34b3078429f34c4352cfd6ca2c525bf0e521325335640ad1a563b3a09"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 270102-hno Verification Report

**Goal:** No tracked live artifact retells a decision of ADR-0009, 0010, 0033, 0035, 0038, 0042, 0052, 0058 or 0059.
**Verified:** 2027-01-02T12:05:44Z
**Status:** passed
**Re-verification:** No, initial verification
**Range:** `7ea9aaf8..131d2e4f` (work `b155ac44`)

## Observable truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | No tracked live artifact retells a decision of the nine ADRs, and the SUMMARY has the table of every place | VERIFIED | Searches with wording of the verifier's own over the tracked live files, templates, READMEs, skills, the codebase map and the comments of build scripts, workflows and tests found only citations, instructions and map lines, and the places that the PLAN lists as staying. The SUMMARY has the tables and names every changed file. |
| 2 | Each reason or fact that left a place stands at its owner | VERIFIED | The owners were opened in the section named. The three new facts stand in ADR-0010 (bullet on the libraries), ADR-0033 (Context, item 5) and ADR-0035 (Stale suppressions). |
| 3 | The texts that contradicted an owner agree with it | VERIFIED | `.planning/codebase/TESTING.md` names `CiMavenMirrorFunctionalTest`, the only test class that passes `includeBuildLogic = true`. |
| 4 | Build scripts, Kotlin sources, the shell script and the JUnit settings differ in comments only | VERIFIED | An own check over the whole diff (comment-stripping tokenizer for Kotlin, hash-line stripping for the rest, directive comments, KDoc tags, file modes, added and deleted files) passed on 22 `.kt`, 3 `.kts`, 1 `.sh`, 1 `.properties`. It caught all seven planted changes in a scratch copy: six code changes and one removed `UPSTREAM:` marker. |
| 5 | The todo names this part as done, says truly what is left and no longer holds the suspect of ADR-0035 | VERIFIED | The todo names 270102-hno with the nine ADRs and says that the comparison with the other ADRs is left. |

**Score:** 5/5

## Artifacts and links

- `verify.key-links`: 4 of 4 verified.
- `verify.artifacts`: 3 of 4. The miss for ADR-0033 is a line wrap only: the required phrase spans two lines (lines 46-47), and it is present in the text with the line break removed.

## Checks run

| Check | Result |
| ----- | ------ |
| Own comment-only check, with planted changes | PASS, 7 of 7 caught |
| `scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles claude-md claude-md-citations skill-mapping shellcheck reuse` | 11 passed, 0 failed (vale: 0 errors, 5 warnings) |
| `bash scripts/ci/test-dump-java-processes.sh` | 37 passed, 0 failed |
| `./gradlew checkAdrs checkUpstreamRecords architectureTest` | successful, results from the build cache |
| `./gradlew :code-rules:architectureTest --rerun :catalogues:architectureTest --rerun :backend-rules:architectureTest --rerun :contracts-kernel:test --rerun` | successful, all four executed |

The whole build, Qodana and the whole lint were not repeated.

## Requirements coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| DOC-03 | SATISFIED | The decisions keep one owner, their ADR, with dated update notes. |
| TEST-11 | SATISFIED | The suites are unchanged (truth 4), and ADR-0010 owns their reasons. |
| TEST-14 | SATISFIED | ADR-0010 now holds why JUnit 6 with Kotest. |

## Review questions of ADR-0029 over the whole changed artifacts

| Question | Answer | Notes |
| -------- | ------ | ----- |
| 1, one purpose | yes, one exception | `TestNamingArchitectureTest` checks suffixes and block bodies (info I-3). |
| 2, one owner | yes for the rules of this part's ADRs, one exception | The detekt id catalogue exists twice, with its reason written (info I-4). The copied `DetektWiring` region of `build-logic/build.gradle.kts` is guarded by `QualityGatesFunctionalTest`. |
| 3, links to owners only | yes | `link-cycles` passes, and each new citation points from a user to an owner. |
| 4, name states the purpose | yes, one exception | The same class as in question 1. |
| 5, placement | yes | No new class, state field or helper. The new sentences stand in the ADR sections whose bullets or items hold the same kind of reason. |

## Findings

**Blockers:** none.

**Warnings:** none.

**Infos** (none changes the status):

- I-1: `.planning/codebase/STRUCTURE.md:186` gives `architecture` as an example package. No source uses it (`:backend-rules` uses `backendrules`). The file is not changed by this task, and this is a stale map line, not a retelling.
- I-2: `.planning/codebase/CONVENTIONS.md:144-146` names two places of `@Suppress("UnstableApiUsage")` in Gradle scripts. There are more (`build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts:46`, `build-logic/build.gradle.kts:281`, `build-logic/settings.gradle.kts:2`, `scripts/ci/maven-central-mirror.init.gradle.kts:2`). It predates this task.
- I-3: `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt:10` states two rules, suffix and block body, under a name that says naming only. It predates this task.
- I-4: `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt:33-34` is a twin of `DetektRuleCatalogue`, because the module cannot depend on build-logic. It predates this task.
- I-5: The SUMMARY answers the ADR-0029 questions about the changed passages only. The table above covers the whole artifacts.

The open place of the PLAN (ADR-0058 on a task name that no module has) is tracked in `.planning/codebase/CONCERNS.md` and is no gap.

## Human verification required

None.

---

_Verified: 2027-01-02T12:05:44Z_
_Verifier: Claude (gsd-verifier)_
