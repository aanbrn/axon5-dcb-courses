---
phase: quick-261212-hgg
plan: 01
subsystem: testing
tags: [archunit, architecture-rules, identifiers, uuid, axon, inParallel, adr-0025]
requires:
  - phase: 03-command-walking-skeleton
    provides: "ADR-0025, IdentifierArchitectureTest, the inParallel fixture and the deferred review findings WR-12, WR-13, WR-14, IN-20, IN-21"
provides:
  - "IdentifierArchitectureTest rules over the compiled main classes of every backend module (ArchUnit), with compiled probes"
  - "inParallel with validation, completion-order failures, suppressed failures and one call deadline"
  - "ADR-0025 amendment of 2026-12-12, the ArchUnit row of docs/tooling.md, the five phase 03 findings fixed, the todo closed"
affects: [phase-04, architecture-rules, contracts-kernel]
actuals:
  tokens: 70000
  tasks: 3
  commits: 6
plan_head_before: 48b2d65a156f3f57019e0e3c7e7777a91fe70dc9
plan_head_after: b832a239b790078806ffe0a586918d05d5c1e4ae
tech-stack:
  added: [com.tngtech.archunit:archunit 1.5.1 (core library, test only), org.axonframework:axon-common (BOM-managed, test only)]
  patterns:
    - "Architecture rules read compiled classes: the build script resolves the class directories of the listed backend modules and hands them to the test JVM through a CommandLineArgumentProvider"
    - "A probe test asserts the exact list of reported declarations, built from Kotlin references to compiled probes"
key-files:
  created:
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/IdentifierFactoryProbes.kt
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/UuidFactoryProbes.kt
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/AliasProbes.kt
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/JugProbes.kt
    - .planning/todos/completed/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md
  modified:
    - gradle/libs.versions.toml
    - backend/architecture-rules/build.gradle.kts
    - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
    - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt
    - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
    - docs/tooling.md
    - .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md
key-decisions:
  - "ArchUnit over compiled classes, not a custom detekt rule and not Konsist with alias handling (recorded in the ADR-0025 amendment)"
  - "The UUID factory rule is an allowlist over java.util.UUID and kotlin.uuid.Uuid.Companion methods that return a UUID"
  - "Declarations are named by the enclosing function, property holder or class; a top-level property initializer is named by its file class"
requirements-completed: [IDEM-04, TEST-14]
duration: 90min
completed: 2026-12-12
status: complete
---

# Phase quick-261212-hgg Plan 01: Identifier rules on compiled classes Summary

**The three identifier rules of ADR-0025 now read the compiled `main` classes of every backend module with ArchUnit, with compiled probes that assert the exact reported declarations, and `inParallel` reports the first failure in time against one call deadline.**

## Performance

- **Duration:** about 90 min
- **Tasks:** 3 (6 commits)
- **Files modified:** 14 (4 of them new probe files)

## Accomplishments

- `IdentifierArchitectureTest` holds no regular expression and no source masking. The subclass rule, the UUID factory
  rule and the Java UUID Generator rule read class files, report nothing on today's production classes and report
  exactly the expected probe declarations. The scope test fails when a backend module with `main` Kotlin sources is
  missing from the imported classes, or when the generator, its default or the project factory is missing.
- The build script of `:architecture-rules` resolves the class directories of the listed backend modules in a
  non-transitive configuration (the `classes` variant of the runtime elements) and hands them to the `architectureTest`
  JVM in `courses.backendProductionClasses` through a `CommandLineArgumentProvider` with a `@Classpath` input. No new
  suppression and no incubating API.
- `inParallel` validates `threads` and the new `timeout`, waits in completion order against one deadline measured from
  the release of the tasks, fails with the first failure in time and attaches the others as suppressed exceptions, and
  fails a missed deadline with a `TimeoutException` that names how many tasks and which did not finish.
- ADR-0025 carries the amendment of 2026-12-12 (the weighing of the three options, the choice and its costs) and a
  rewritten Confirmation bullet; `docs/tooling.md` lists ArchUnit. WR-12, WR-13, WR-14, IN-20 and IN-21 are `fixed` in
  the phase 03 disposition with their commits and the citation of their original text (03-REVIEW.md at 89c37c7b), WR-10
  is unchanged, and the todo is closed through `todo.complete` with an Outcome.

## Task Commits

1. **Task 1: the IdentifierFactory rule on compiled backend classes (tracer)** - `db6f51d6` (test)
2. **Task 2: the UUID factory and JUG rules, probes** - `95e77e42` (test); **ADR-0025 and the tooling page** - `244ce5e0` (docs)
3. **Task 3: inParallel** - `ad3035f3` (test); **disposition and the closed todo** - `c9375851` (docs)
4. **Qodana findings of the new code** - `b832a239` (fix)

TDD note: the plan fixes the commit shape (one test commit per concern), so each commit holds its tests and the code
that makes them pass. The RED of Task 3 was observed before the change: with only the `timeout` parameter added, 5 of 7
`InParallelTest` cases failed on their assertions (a TimeoutException instead of the task's exception, a missing message,
no suppressed failure, no validation, no deadline) and the interrupt test and the thread-order test passed unchanged.

## Probe outcomes the plan asked to record

- **WR-13 route 1 (`import kotlin.uuid.Uuid.Companion.*`).** It cannot be probed, because the Kotlin compiler rejects it
  (`CANNOT_ALL_UNDER_IMPORT_FROM_SINGLETON`: "Cannot import on demand from object 'Companion'"), not because detekt
  does. A star-imported `random()` cannot occur in production code either. `importedMember` (an import of the member
  `generateV4` by name) probes the nearest spelling that compiles. The disposition, the todo Outcome and the probe file
  say so.
- **WR-12 `setInstance`.** `IdentifierFactory.setInstance` does not exist in Axon 5.4.1, so its input has no probe; the
  call-argument probe `anonymousAsArgument` stands for it.
- **`@OptIn`.** One place needed it: `kotlinV7At` (`Uuid.generateV7NonMonotonicAt`), compiler message "This declaration
  needs opt-in. Its usage must be marked with '@kotlin.uuid.ExperimentalUuidApi' or
  '@OptIn(kotlin.uuid.ExperimentalUuidApi::class)'". Every other probe compiles without it.
- **Forms left out.** None besides route 1. An explicit `Uuid.Companion.random()` qualifier is covered by
  `importedCompanion` and `renamedCompanion`, which compile to the same call.
- **Task 1 mutation.** A top-level `internal val mutationProbe: IdentifierFactory = object : IdentifierFactory() {...}`
  appended to `UuidGeneratorIdentifierFactory.kt` made the subclass test fail with `expected:<["io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory"]> but was:<[..."io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactoryKt"]>`,
  and the file was restored with `git restore` (clean `git status`). The report names the file class that holds the
  property, because a class file keeps no property name for a top-level initializer. A second mutation, a top-level
  function that calls `java.util.UUID.randomUUID()`, made the UUID rule fail with
  `UuidGeneratorIdentifierFactoryKt.mutationProbe -> java.util.UUID.randomUUID`, and was restored the same way.

## Decisions Made

- ArchUnit over compiled classes, as the plan chose (the ADR amendment holds the weighing).
- A declaration is named by its enclosing function, property holder or class. The part of a synthetic function name after
  the first `$` is dropped (`$default`, `$lambda$N`, `$name` for a callable-reference adapter).
- `archunit` carries its own version in the catalog and is not constrained in `:platform`, because the `:platform`
  constraint adds nothing when the library entry names the version, and the plan lists no change to `platform/`.
- The JUG rule reports per origin class (a dependency has no code unit), the UUID rule per code unit.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 3 - Blocking] Build script of `:architecture-rules` also adds two probe dependencies in Task 2**
- **Found during:** Task 2
- **Issue:** the JUG probes use `com.fasterxml.uuid` and the negative probe a Jackson annotation, and neither is on the
  `architectureTest` classpath; the plan's Task 2 file list does not name `backend/architecture-rules/build.gradle.kts`.
- **Fix:** `architectureTestImplementation(libs.java.uuid.generator)` and `architectureTestImplementation(libs.jackson.annotations)`
  (both already in the catalog) in the Task 2 test commit.
- **Files modified:** backend/architecture-rules/build.gradle.kts
- **Committed in:** 95e77e42

**2. [Rule 1 - Bug] The first suffix regex of Task 1 was wrong**
- **Found during:** Task 2, the first probe run
- **Issue:** `SYNTHETIC_SUFFIX` ended in a character class `[$]` that matches a literal `$`, so `inDefaultValue$default` and
  `inLambda$lambda$0` were not normalised; the Task 1 probes did not exercise it.
- **Fix:** the regex was replaced by `substringBefore('$')`, which also covers the `supplierReference$randomUUID` adapter
  that Kotlin generates for `Supplier(UUID::randomUUID)`.
- **Files modified:** IdentifierArchitectureTest.kt
- **Committed in:** 95e77e42

**3. [Rule 1 - Bug] Detekt findings in new code**
- `namesTheCall` returned a constant (`FunctionOnlyReturningConstant`): it takes a parameter now. `awaitInCompletionOrder`
  had four returns (`ReturnCount`): the loop was reshaped and the deadline check moved into `missedDeadline`. Both
  fixed before the commit that carried them.

**4. [Rule 1 - Bug] Qodana reported 21 findings on the committed new code**
- **Found during:** the closing Qodana run (`scripts/qodana.sh`, exit 255, "Detected 21 problems", fail threshold 0).
- **Issue:** unused probe members (`factory` properties, `generate` functions, `inPropertyInitializer`), redundant qualifiers
  in the probes that spell a package, a call chain that Qodana wants as a sequence, a multi-dollar string candidate, a
  `busyWait` parameter that always had one value and a redundant SAM constructor in `inParallel`.
- **Fix:** probe holders implement `() -> T`, so the held member is used through an overridden function; the three
  probes that spell a package moved to `QualifiedProbes.kt`, a file that imports none of those names; a negative probe
  `readsProperty` uses the top-level property; the rule walks the class files as a sequence; `$$"kotlin.uuid.Uuid$Companion"`;
  `busyWait()` takes no parameter; `completion.submit { ... }`. No suppression, no baseline.
- **Files modified:** IdentifierArchitectureTest.kt, IdentifierFactoryProbes.kt, JugProbes.kt, UuidFactoryProbes.kt, QualifiedProbes.kt (new), InParallelTest.kt, InParallel.kt
- **Committed in:** b832a239

**Total deviations:** 4 auto-fixed (1 blocking, 3 bugs). **Impact:** none on the plan's scope.

## Issues Encountered

- **`checkGsdConfigPolicy` fails on HEAD, not caused by this unit.** `mise x -- ./gradlew build --continue` ended with one
  failing task, `:checkGsdConfigPolicy`: `.planning/config.json` deviates from `governance/gsd-config-policy.json`
  (added: `agent_skills.gsd-doc-writer`, `agent_skills.gsd-executor[5]`; changed: `agent_skills.gsd-executor[3]` and `[4]`).
  The deviation is in `.planning/config.json` as the batch planning commit 48b2d65a left it, and the policy file is
  governed, so this unit did not touch either. Every other task of the regression-gate build passed. The orchestrator has
  to bring the policy file in line (or reset the config) before the batch ships.
- The Task 3 RED run took two minutes, because the old `inParallel` waited its 60 seconds for the timeouts the new tests
  provoke.

## Known Stubs

None.

## Threat Flags

None. ArchUnit is a test-only dependency of one suite (T-hgg-01), and no network surface was added.

## Verification

All commands ran from the worktree root with `mise x --` and `--console=plain`.

| Command | Result | Commit |
|---|---|---|
| `./gradlew build checkDependencyLicences --continue` | all tasks passed except `:checkGsdConfigPolicy` (see Issues) | on the Task 1 content (uncommitted at the run, then committed unchanged as db6f51d6) |
| `./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck` | BUILD SUCCESSFUL | Task 1 content |
| `./gradlew :architecture-rules:check :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck` | BUILD SUCCESSFUL | Task 2 test content (95e77e42) |
| `./gradlew spotlessApply checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck` | BUILD SUCCESSFUL (the vale check of the commit hook rejected "typealias" and "supertype" once; the text was reworded and the hook passed) | Task 2 docs content (244ce5e0) |
| `./gradlew :contracts-kernel:check :command-service:check :koverVerify :checkCoverageTiers :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck` | BUILD SUCCESSFUL (run twice, the second time on the committed content) | Task 3 fixture content (ad3035f3) |
| `./gradlew :contracts-kernel:test --tests '...InParallelTest' --rerun` (3 times) | BUILD SUCCESSFUL, 7 tests | ad3035f3 |
| `./gradlew spotlessApply spotlessCheck`, the disposition and todo gates, the governed-path guard (`git diff --name-only 456f8cbd... -- governance/ config/ build-logic/ settings.gradle.kts build.gradle.kts gradle.properties .github/ scripts/ .claude/`) | spotless BUILD SUCCESSFUL, gates pass (5, 5, 1, TODO_OK), guard printed no path | c9375851 |
| `scripts/qodana.sh` (first run, `QODANA_WORK_DIR` under the home directory) | exit 255, 21 problems | c9375851 |
| `scripts/qodana.sh` (second run) | exit 0 | b832a239 |
| `./gradlew spotlessApply :architecture-rules:check :architecture-rules:architectureTest :code-rules:architectureTest :contracts-kernel:check :command-service:check :koverVerify :checkCoverageTiers spotlessCheck` | BUILD SUCCESSFUL | b832a239 content |
| `./gradlew :architecture-rules:architectureTest :contracts-kernel:test --rerun` | BUILD SUCCESSFUL (87 architecture-rules tests, 8 in `IdentifierArchitectureTest`) | b832a239 |
| `./gradlew :koverVerify :checkCoverageTiers :architecture-rules:architectureTest :code-rules:architectureTest checkAdrs checkToolingInventory spotlessCheck` | BUILD SUCCESSFUL | b832a239 |
| governed-path guard (`git diff --name-only 456f8cbd... -- governance/ config/ ...`) | printed nothing | b832a239 |
| `scripts/lint.sh` | exit 0 | c9375851, and again on b832a239 (see Self-Check) |

## Self-Check

## Self-Check: PASSED

All created files exist and the six commits (db6f51d6, 95e77e42, 244ce5e0, ad3035f3, c9375851, b832a239) are ancestors of HEAD. `scripts/lint.sh` exited 0 on b832a239 as well.
