---
phase: quick-261212-hgg
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - gradle/libs.versions.toml
  - backend/architecture-rules/build.gradle.kts
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/IdentifierFactoryProbes.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/UuidFactoryProbes.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/JugProbes.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/AliasProbes.kt
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt
  - docs/adr/0025-uuidv7-identifiers-from-one-generator.md
  - docs/tooling.md
  - .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md
  - .planning/todos/completed/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md
files_deleted:
  - .planning/todos/pending/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md
autonomous: true
requirements: [IDEM-04, TEST-14]

estimate:
  tokens: 160000
  raw_tokens: 160000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "IdentifierArchitectureTest checks the compiled `main` classes of every backend module with ArchUnit (`com.tngtech.archunit:archunit`, the core library, no second JUnit engine), not their source text: the compiler has already resolved import aliases, typealiases, receiver scopes such as `with(Uuid)`, default values and anonymous objects, so every spelling of a factory call or a subclass reaches the rule as the same resolved owner, method and superclass chain"
    - "The identifier factory rule reports every production class assignable to `org.axonframework.common.IdentifierFactory` (named, nested, local or anonymous, direct or through `DefaultIdentifierFactory` or a typealias) and requires the list to be exactly `io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory`; the compiled equivalents of the WR-12 inputs of 03-REVIEW.md at 89c37c7b are found: an anonymous subclass passed as a call argument, one as the default value of a constructor property and one built inside a lambda"
    - "The UUID factory rule reports every call and every method reference from production code to a method of `java.util.UUID` that returns `java.util.UUID`, except `fromString`, and to a method of `kotlin.uuid.Uuid.Companion` that returns `kotlin.uuid.Uuid`, except the decoding functions whose names start with `parse` or `from` and the `NIL` constant; the three WR-13 routes of 03-REVIEW.md at 89c37c7b are covered (`import kotlin.uuid.Uuid.Companion` followed by `Companion.random()` and `with(Uuid) { random() }` by probes, the star import of the companion by a probe or, when detekt rejects a star import in the probe source set, by the stated fact that it compiles to the same call as the probed `Uuid.random()`), and an import or typealias under another name is found; the constructor from raw bits stays allowed. The Java UUID Generator rule reports every dependency on a class of `com.fasterxml.uuid` from a production class that is not compiled from the kernel's `Version7UuidGenerator.kt`"
    - "Each rule has compiled probes in the `architectureTest` source set, and each probe test asserts the exact list of reported probe declarations, built from Kotlin references to them, including the forms that must not be reported; no probe test asserts only a number of matches (IN-20). The rules run green on today's production classes, and a scope test fails when a backend module with `main` Kotlin sources is missing from the imported classes or when the generator, its default or the project factory is missing"
    - "`inParallel` validates `threads` and its new `timeout` parameter (default 60 seconds), waits for the tasks in completion order against one deadline for the whole call measured from the release of the tasks, fails with the first task failure in time and attaches the other task failures as suppressed exceptions, fails a call whose tasks miss the deadline with a TimeoutException whose message names how many of how many tasks did not finish and their indexes, fails a call whose second task finishes after the timeout but before twice the timeout (so no wait restarts the clock), and keeps the interrupt contract of InParallelTest (WR-14, IN-21)"
    - "ADR-0025 carries an `Amendment of 2026-12-12 (quick task 261212-hgg)` that records why the regular expressions were replaced, the weighing of a custom detekt rule, Konsist with explicit alias handling and ArchUnit over compiled classes, the choice and its costs, and its Confirmation bullet for IdentifierArchitectureTest describes the compiled-class rules; docs/tooling.md lists ArchUnit in the Tools table and says that IdentifierArchitectureTest reads compiled classes"
    - "The phase 03 disposition marks WR-12, WR-13, WR-14, IN-20 and IN-21 `fixed` by quick task 261212-hgg with their commits, in the front matter and the table, and leaves WR-10 unchanged; each Source cell cites the finding's original text (03-REVIEW.md at 89c37c7b) and names only what a probe or test proves; the todo is closed through `gsd_run query todo.complete` with an `## Outcome (2026-12-12)` section that maps each finding to its original text, its fix, its commit and its proof"
    - "Each task ends in its own commits, one concern per commit, and every commit passed its own verify-touched-modules checks on exactly its content (the regression-gate build and licence check for the catalog change, the module checks of :architecture-rules, :contracts-kernel and :command-service, both architecture suites, the coverage rules before the inParallel commit, the ADR and tooling checks before the docs commit, Spotless); the closing step after Task 3 ran Qodana once with exit 0, the final coverage, architecture, ADR, tooling and Spotless run on the final HEAD, the governed-path guard and scripts/lint.sh on the clean tree; no suppression, baseline or relaxed threshold is added and no governed path changes"
  artifacts:
    - path: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"
      provides: "The three identifier rules over compiled backend production classes, the scope test and the probe tests"
      contains: "ClassFileImporter"
    - path: "backend/architecture-rules/build.gradle.kts"
      provides: "The main jars or class directories of every backend module, handed to the architectureTest JVM as a classpath input"
      contains: "CommandLineArgumentProvider"
    - path: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/IdentifierFactoryProbes.kt"
      provides: "Compiled subclass probes, including the anonymous subclass passed as an argument"
      contains: "IdentifierFactory"
    - path: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/UuidFactoryProbes.kt"
      provides: "Compiled UUID factory probes, including aliases, typealiases and receiver scopes"
      contains: "with(Uuid)"
    - path: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/JugProbes.kt"
      provides: "Compiled Java UUID Generator probes"
      contains: "com.fasterxml.uuid"
    - path: "backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt"
      provides: "inParallel with validation, completion-order failures and one call deadline"
      contains: "timeout"
    - path: "docs/adr/0025-uuidv7-identifiers-from-one-generator.md"
      provides: "The amendment that records the compiled-class rules and the weighing"
      contains: "Amendment of 2026-12-12"
    - path: ".planning/todos/completed/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md"
      provides: "The closed todo with its outcome"
      contains: "status: completed"
  key_links:
    - from: "backend/architecture-rules/build.gradle.kts"
      to: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"
      via: "the system property `courses.backendProductionClasses`, written by a CommandLineArgumentProvider with a @Classpath input and read by the test before it imports the classes"
      pattern: "courses.backendProductionClasses"
    - from: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactory.kt"
      via: "the subclass rule requires exactly this class among the production subclasses of IdentifierFactory"
      pattern: "io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory"
    - from: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"
      to: "backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt"
      via: "the only exemption of the Java UUID Generator rule, by source file name and package"
      pattern: "Version7UuidGenerator.kt"
    - from: "docs/adr/0025-uuidv7-identifiers-from-one-generator.md"
      to: "backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt"
      via: "the Confirmation bullet and the amendment of 2026-12-12 describe what the rules check and what stays with review"
      pattern: "IdentifierArchitectureTest"
---

<objective>
Do the todo "Replace the identifier rule's regular expressions with type-resolved checks" in full: the three identifier
rules of ADR-0025 check resolved types instead of masked source text, their probes assert which declarations matched,
the test helper `inParallel` gets the refinements the phase 03 review deferred, and the todo closes with an outcome.

Purpose: five review rounds of phase 03 showed that every regular-expression fix of `IdentifierArchitectureTest` opened
new bypasses (WR-12, WR-13, IN-20 deferred on 2026-11-30). A rule that reads what the compiler resolved cannot be
bypassed by spelling. `inParallel` hides the real failure behind a timeout when an earlier task hangs (WR-14) and
validates nothing (IN-21).

Output: ArchUnit-based identifier rules with compiled probes, the build wiring that hands them the backend production
classes, the reworked `inParallel` with its tests, the ADR-0025 amendment, the docs/tooling.md entries, the updated
phase 03 disposition and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.claude/skills/verify-touched-modules/SKILL.md
@.planning/todos/pending/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md
@backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt
@backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt
@backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt

## Decision taken in planning: ArchUnit over compiled classes

The todo names a custom detekt rule as the first candidate and asks to weigh it against Konsist with explicit alias
handling and to record the choice. Planning weighed three options and chose the third. The executor records this
weighing in the ADR-0025 amendment (Task 2); the reasons below are the planning evidence for it.

- Custom detekt rule over the Analysis API (detekt 2.0.0-alpha.7, `RequiresAnalysisApi` and `analyze {}` with
  `resolveToCall`, verified in the detekt migration guide through Context7). It is type-resolved, but it needs a new
  rule module, three governed files (`settings.gradle.kts`, `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`,
  `config/detekt/**`), test infrastructure for the Analysis API, and an alpha API that changes between detekt 2.0
  pre-releases, so every Renovate bump of detekt could break the rule. detekt runs per module, so the rule cannot count
  subclasses across modules. ADR-0025 lists "No new module or governed build change for one class" among its decision
  drivers. The built-in `ForbiddenMethodCall` covers resolved calls only; subclasses and fully qualified JUG uses would
  still need a custom rule.
- Konsist with explicit alias handling. Konsist parses syntax and resolves no types, so `with(Uuid) { random() }`, a value
  of the companion held in a variable, typealiases and aliased imports would need hand-written unwrapping again: the
  same loop the author stopped on 2026-11-30.
- ArchUnit over the compiled `main` classes of the backend modules (chosen). The compiler has resolved every spelling:
  aliases and typealiases are erased, `with` is inlined, a default value lives in a synthetic method, an anonymous object
  is a class with a superclass, a callable reference is a method reference or a synthetic method. The rule sees the owner
  and name of each called method and the superclass chain. One test counts subclasses across all modules, as today.
  ArchUnit 1.x is a stable API; `com.tngtech.archunit:archunit` 1.5.1 is the latest release on Maven Central (published
  2026-09-25, The Apache Software License 2.0, checked on 2026-12-12), and the stack research already names it for
  bytecode rules. Java sources, which the text rule left to review, are covered too. Costs: one test dependency,
  `:architecture-rules:architectureTest` builds the backend modules first, the module list is explicit in its build
  script (the scope test fails when a backend module with `main` sources is missing), and probes become compiled code.

## Planning evidence (observed at 456f8cbd on 2026-12-12)

- The todo's `files:` list predates the module moves of quick task 261205-dbi: the test lives in
  `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt`,
  and the source-masking helper lives in `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/`. The
  masking helper stays unchanged: GoldenFileArchitectureTest, ContainerImageArchitectureTest,
  SuppressReasonArchitectureTest, SuppressAnnotation and the catalogue generator use it.
- Backend projects (settings.gradle.kts): `:contracts-kernel`, `:contracts-events`, `:contracts-commands`,
  `:contracts-queries` (no `main` Kotlin file yet), `:serialization-jackson`, `:test-support`, `:architecture-rules`,
  `:command-service`. No backend module applies the Spring Boot plugin. The current rule's scope is the `main` source
  set of every module under `backend/`, including `:test-support` and `:architecture-rules`; keep that scope.
- `IdentifierFactory` and `DefaultIdentifierFactory` (a public, non-final class) live in `org.axonframework:axon-common`,
  which the Axon Framework BOM manages (Axon held at 5.4.1, ADR-0027) and the catalog does not list yet. JUG is
  `implementation` of `:contracts-kernel` only; `Version7UuidGenerator.kt` holds `Version7UuidGenerator` and
  `MonotonicVersion7Source`. Production calls only `UUID.fromString` today (`IdempotencyKey.kt`).
- Kotlin 2.5.0 stdlib: `kotlin.uuid.Uuid$Companion` has real (not inline-only) methods `random`, `generateV4`,
  `generateV7`, `generateV7NonMonotonicAt(kotlin.time.Instant)`, the internal `generateV7$kotlin_stdlib`, the decoders
  `parse*` and `from*`, `getNIL` and the deprecated `getLEXICAL_ORDER`. Some members are still opt-in
  (`ExperimentalUuidApi`). Write each probe without `@OptIn` first; add it only where the compiler
  requires the opt-in, and record each such place and the compiler message in the SUMMARY. `@OptIn` opts into an
  API and hides no finding, so it is not a suppression annotation in the sense of verify-touched-modules (author
  decision 2026-12-12).
- detekt config: `UndocumentedPublicClass` applies to the `architectureTest` source set (no excludes), and
  `UnnecessaryCompanionObjectAccess` is active, so a probe that spells `Uuid.Companion.random()` fails detekt. Probe
  declarations are `internal`, return what they build (no unused-value warning under `allWarningsAsErrors`) and avoid
  spellings that detekt rejects in test code.
- The architectureTest suite runs only Konsist today (`courses.architecture-tests`, not governed, describes the task as
  "Runs the Konsist architecture rules"); build-logic stays untouched, the module's build script sets the description of
  its own task.
- Precedent for the classpath handover: `build-logic/build.gradle.kts` lines 66-80, class `PluginClasspath` with a
  `@get:Classpath` FileCollection and a `-D` argument. Stable Gradle API only: the build script must not need a new
  `@Suppress("UnstableApiUsage")` (it has one, for `isolated`, at HEAD).
- Governed paths: none of `files_modified` is governed (`gradle/libs.versions.toml` is explicitly outside the boundary,
  governance/governed-paths.txt lines 42-43). Edit every file with the Edit and Write tools.
- Phase 03 disposition: the five findings are `disposition: deferred` in the front matter list (`  - id: WR-12` and the
  following lines) and `| WR-12 | warning | deferred | ... |` rows in the table under `# Phase 03: Code Review
  Disposition`. Precedent for closing deferred findings later: commit f417520e changed the row to `fixed` and appended
  `— fixed by quick task <id> in <sha> (<what>)` to the Source cell. WR-10 (the success-path guard of `inParallel`) is a
  separate deferred necessity finding, not in this todo.
- Closing a todo: `gsd_run query todo.complete <file>` (the dotted verb; the sandbox refuses the spaced form in a
  worktree) moves it and sets `completed` and `status: completed`; its dry run at 456f8cbd reported
  `would_complete: true`. `gsd_run` is on PATH in agent worktrees. Do not edit `.planning/STATE.md`; the orchestrator
  refreshes it.
- Callers of `inParallel`: InParallelTest, TypeIdPropertyTest and Version7UuidGeneratorTest in `:contracts-kernel`, and
  UuidGeneratorIdentifierFactoryTest in `:command-service`, so `:command-service` is a touched module (it consumes the
  fixture).
- Sibling items of batch 261212-hgf: 261212-hgh may also edit docs/tooling.md (its Lint section); the orchestrator
  orders same-file items. This plan edits only the Tools table row and the architecture-suite paragraph.
- Docker: the engine on this machine is colima. When `docker info` does not answer, every step that needs Docker (the
  regression-gate build, `:command-service:check`, Qodana) is `blocked` with the command and its output
  (verify-touched-modules section 6). Never install Docker Desktop to get an engine: the author declined it, because it
  takes over the Docker socket that Testcontainers reaches colima through. Never skip or narrow the check instead.

## Unit size and commit structure

A quick-batch item is one plan of one to three tasks (planner-quick-batch.md), so this unit cannot be split into two
plans. It stays reviewable and executable through its commits and its closing step:

| Step | Commits | Checks that ran on exactly the committed content |
|------|---------|--------------------------------------------------|
| Task 1 (tracer) | 1 test commit: the catalog entries, the build wiring, the subclass rule, its probes and the scope test | `build checkDependencyLicences` (the catalog is read by every module), both architecture suites, `spotlessCheck` |
| Task 2 | 1 test commit: the UUID factory and JUG rules with their probes; then 1 docs commit: ADR-0025 and docs/tooling.md | test commit: `:architecture-rules:check`, both architecture suites, `spotlessCheck`; docs commit: `checkAdrs checkToolingInventory`, both architecture suites (they read `docs/adr/`), `spotlessCheck` |
| Task 3 | 1 test-fixture commit: `inParallel` and its tests; then 1 docs commit: the phase 03 disposition and the closed todo | fixture commit: `:contracts-kernel:check :command-service:check`, `:koverVerify :checkCoverageTiers` (verify-touched-modules section 2 runs the coverage rules before every commit that changes Kotlin sources of a covered backend module), both architecture suites, `spotlessCheck`; docs commit: the disposition and todo gates of Task 3, `spotlessCheck` |
| Closing step (in `<verification>`) | none, except a `fix` commit when a gate reports a finding | Qodana once for the unit, the final coverage, architecture, ADR, tooling and Spotless run on the final HEAD, the governed-path guard, `scripts/lint.sh` on the clean tree |

Why the remaining size is justified: the todo names the rule replacement, the `inParallel` refinements and the closing
outcome as one piece of work, and the batch item is the whole todo. The three identifier rules share one test class, one
import of compiled classes and one build wiring, so they cannot be moved in halves without leaving the test half text
rule and half ArchUnit; Task 1 proves the wiring on one rule before Task 2 expands it. Of the 13 changed paths, four are
small compiled probe files that only the test references, and four are records (ADR, tooling page, disposition, todo);
the code under review is the test class, the build script, the catalog entries and the two `inParallel` files. Every
commit carries one concern, so a reviewer can read the unit commit by commit. Qodana runs once per unit by
verify-touched-modules section 3, because it analyses the committed HEAD of the whole repository and needs a Docker run
of several minutes; running it per task would repeat that cost without new evidence.

## Original text of the five findings (traceability)

The five findings come from one review round of phase 03 (reviewed 2026-11-30T16:00:00Z, two files reviewed). Phase 03
was squash-merged as d1cfa670, which kept only the last review round in `03-REVIEW.md`, so at HEAD the five survive only
as their titles in the front matter of `03-REVIEW-DISPOSITION.md`. Their full text is `03-REVIEW.md` as committed in
89c37c7b ("docs(03): add code review report", 2026-11-30) on the phase 03 branch `gsd/phase-03-command-walking-skeleton`,
an ancestor of c782f157, the head of pull request 36, which GitHub keeps as `refs/pull/36/head`. Read it with
`git show 89c37c7b:.planning/phases/03-command-walking-skeleton/03-REVIEW.md`; the object is in the local repository at
planning time, and `git fetch origin pull/36/head` restores it where it is missing. The quotes below are verbatim, and
"…" marks an omission. File paths and line numbers in that round predate quick task 261205-dbi, which moved the test to
`backend/architecture-rules`. The fix of each finding below replaces the review's suggested regular-expression fix with
the compiled-class rule; the claim is what the probes and tests prove, nothing more.

- WR-12, "An anonymous `IdentifierFactory` subclass inside an argument list is invisible to the rule". Quote: "a
  subclass declared inside an argument is never seen … I ran the same masking and regex over four inputs: …
  `IdentifierFactory.setInstance(object : IdentifierFactory() {})` is not found. …
  `register(object : IdentifierFactory() { override fun generate() = "x" })` is not found. …
  `class H(val f: IdentifierFactory = object : IdentifierFactory() {})` is not found. …
  `val x = listOf(1).map { object : IdentifierFactory() {} }` is found, because braces are not stripped." Fixed by Task 1.
  The review's inputs are text for a regular expression; the probes are their compiled equivalents: an anonymous
  subclass passed as an argument to a probe function, one as the default value of a constructor property, and one built
  inside a lambda. `IdentifierFactory.setInstance` does not exist in Axon 5.4.1 (javap of `axon-common` 5.4.1 at
  planning shows only `getInstance()` and `generateIdentifier()`), so that input cannot compile; the call-argument probe
  stands for it, because an anonymous class compiles to the same class file whichever function receives it. The Source
  cell and the Outcome state this equivalence instead of claiming a `setInstance` probe.
- WR-13, "An import of `Uuid.Companion` without a member name bypasses the UUID factory rule". Quote: "Three routes to
  the same factories stay unmatched: - `import kotlin.uuid.Uuid.Companion.*` followed by `random()` or `generateV4()`. …
  - `import kotlin.uuid.Uuid.Companion` followed by `Companion.random()`. … - `with(Uuid) { random() }`, which uses the
  companion as a receiver." Fixed by Task 2: route 2 is a probe in AliasProbes.kt, route 3 a probe in
  UuidFactoryProbes.kt. Route 1 is a probe in AliasProbes.kt unless detekt (its default `WildcardImport` rule, active
  through `buildUponDefaultConfig`) rejects the star import in the `architectureTest` source set; then it is left out,
  no suppression is added, and the Source cell, the Outcome and the SUMMARY state that a star-imported `random()`
  compiles to the same call of `kotlin.uuid.Uuid$Companion.random` as the probed `Uuid.random()`, instead of claiming a
  probe for it.
- WR-14, "`inParallel` loses the root cause when an earlier task hangs or fails after a later one". Quote: "the call
  reports the first failure by thread index, not by time. … If task 3 fails and task 0 is blocked because of that
  failure …, the call waits 60 seconds for task 0 and then throws a bare `TimeoutException`. The real exception of task
  3 is dropped without a trace … If several tasks fail, only the lowest-indexed exception is reported and the others are
  lost. … `TimeoutException` also has no message, so it does not say which thread or how many results were missing."
  Fixed by Task 3: completion order, the first failure in time as the call's exception, the other failures suppressed,
  and a TimeoutException message with the count and the indexes of the unfinished tasks; each part has a test.
- IN-20, "The probe tests assert a count of matches, not which sources matched". Quote: "… passes whenever the number
  of matches equals the constant. A regex change that stops matching one shape (such as `generateV7NonMonotonicAt`) and
  starts matching another (such as `Uuid.parse`) leaves the count unchanged, so the probe stays green while the rule has
  a hole." Fixed by Tasks 1 and 2: every probe test asserts the exact list of reported declarations, built from Kotlin
  references, with the negative probes referenced too; `generateV7NonMonotonicAt` is a positive probe and `Uuid.parse`
  a negative one, so the swap the review describes fails the test.
- IN-21, "`inParallel` validates nothing and its timeout is not a per-task deadline". Quote: "`threads <= 0` fails
  inside `Executors.newFixedThreadPool` with an `IllegalArgumentException` that does not name the parameter … The 60
  seconds restart at every `get`: a task that runs 100 seconds passes if the task before it ran 60 seconds (task i may
  take up to 60 * (i + 1) seconds), so "a task has to finish within that time" holds for the first task only." Fixed by
  Task 3: `require` with messages that name the value, and one deadline measured from the common release of the tasks,
  so every task has to finish within the timeout; a test where the second task finishes after the timeout but before
  twice it proves that no wait restarts the clock.
</context>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: The IdentifierFactory rule on compiled backend classes, end to end</name>
  <files>gradle/libs.versions.toml, backend/architecture-rules/build.gradle.kts, backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt, backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/IdentifierFactoryProbes.kt</files>
  <read_first>backend/architecture-rules/build.gradle.kts; build-logic/build.gradle.kts lines 66-86 (PluginClasspath, the argument-provider pattern); build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts (suite registration and inputs, not edited); gradle/libs.versions.toml lines 1-30 and 55-100; settings.gradle.kts (backend projects); tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt (backend, sourceSetOf, relativePath, repositoryRoot); backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactory.kt; the ArchUnit 1.5.1 core API through Context7 (/tng/archunit): ClassFileImporter.importPaths, JavaClass.isAssignableTo, JavaClass.getEnclosingCodeUnit and JavaClass.getSource</read_first>
  <precondition>A Docker engine (colima) answers `docker info` (the regression-gate build runs `:command-service:check`); when it does not, the task is `blocked` with the command and its output, never fixed by installing Docker Desktop, which the author declined.</precondition>
  <reversibility rating="reversible">ArchUnit is a test-only dependency of one suite; the rules could later move to another analyser without touching production code or stored data.</reversibility>
  <behavior>
    - The subclass probe test reports exactly the probe declarations that subclass IdentifierFactory: a named subclass, a fully qualified one, a subclass of DefaultIdentifierFactory, one with a default-valued constructor parameter, one with an annotated parameter, one through a typealias, an anonymous object held in a property, and the compiled equivalents of the WR-12 inputs quoted in the context (03-REVIEW.md at 89c37c7b): an anonymous object passed as an argument to a probe function, an anonymous object as the default value of a constructor property, and an anonymous object built inside a lambda; it does not report a class that only holds, returns or instantiates an IdentifierFactory, or a call of `IdentifierFactory.getInstance()`
    - On today's production classes the subclass rule finds exactly `io.github.aanbrn.courses.command.UuidGeneratorIdentifierFactory`
    - The scope test fails when a backend module with a `main` Kotlin file contributes no imported class, and when UuidGenerator, Version7UuidGenerator or the project factory is not among the imported classes
  </behavior>
  <action>
Catalog: add the version `archunit = "1.5.1"`, the library alias `archunit` for `com.tngtech.archunit:archunit` (the
core library only; no `archunit-junit5`, because JUnit stays the only runner, TEST-14) and the library alias
`axon-common` for `org.axonframework:axon-common` without a version, with a comment that the Axon Framework BOM governs
it like the other Axon entries.

Build script of `:architecture-rules`: declare `architectureTestImplementation` on `libs.archunit` and `libs.axon.common`
(the probes subclass IdentifierFactory and ArchUnit resolves the superclass chain of DefaultIdentifierFactory from the
classpath). Add a resolvable configuration, built with stable Gradle API only, that holds non-transitive project
dependencies on every backend project of settings.gradle.kts except this one (`:contracts-kernel`, `:contracts-events`,
`:contracts-commands`, `:contracts-queries`, `:serialization-jackson`, `:test-support`, `:command-service`) and resolves
their `main` jar (or class directories) with explicit JVM runtime library attributes, so no third-party artifact and no
test-fixtures variant enters it. Hand those files plus this module's own `main` class directories to the
`architectureTest` task through a `CommandLineArgumentProvider` class modelled on PluginClasspath, with a `@get:Classpath`
FileCollection that writes the system property `courses.backendProductionClasses` joined with the path separator, so
Gradle builds the modules first and a changed class re-runs the rules. Set the description of this module's
`architectureTest` task to say that it runs the Konsist rules over the sources of the repository and the ArchUnit
identifier rules over the compiled backend production classes. Keep a comment block in the style of the file that says
why the list is explicit and that the scope test fails when a backend module is missing from it. No cross-project model
access, no new suppression.

Probes: create the package `io.github.aanbrn.courses.architecture.identifierprobes` with IdentifierFactoryProbes.kt
holding the subclass probes of the behavior list and the negative forms, all `internal`, each implementing
`generateIdentifier()` with a constant, each returning what it builds so no unused-value warning arises. Anonymous
probes sit in named functions or properties, so a report can name the declaration that holds them.

Test: in IdentifierArchitectureTest, import the production classes once per test class with
`ClassFileImporter().importPaths(...)` from the system property, failing with a message that names the property when it
is absent. Replace the subclass test and its probe test: a rule function that, for given imported classes, returns every
class assignable to IdentifierFactory, each named by its own name or, for a local or anonymous class, by the declaration
that encloses it (via its enclosing code unit or enclosing class). The production test asserts the list equals the
single project factory class. The probe test imports the probe package from the test classpath and asserts the exact
list of reported names, built from Kotlin references to the probe declarations (for example a class literal's simple
name or a function reference's name), so each probe is referenced and a rename breaks compilation rather than meaning;
negative probes are referenced too. Replace the scope test: the imported classes contain UuidGenerator,
Version7UuidGenerator and the project factory, and every backend module directory that holds a Kotlin file under
`src/main/kotlin` (found through the Konsist backend scope and the production source set, as today) is the module
directory of at least one imported location (the path part before `/build/`); the clue names the missing module and the
build-script list to extend. Remove the supertype regular expression, its argument-emptying helper and the subclass
count constant; the UUID and JUG text rules and their probe tests stay untouched until Task 2.

Prove the wiring once by mutation: add a top-level internal property holding an anonymous IdentifierFactory to
UuidGeneratorIdentifierFactory.kt, run the targeted test and see it fail naming that property, then restore the file with
a single `git restore` of that path and confirm `git status --short` shows no change to it. Never commit the mutation;
record the failure line in the SUMMARY.

Before committing, run `mise x -- ./gradlew build checkDependencyLicences --console=plain` (the catalog is a file every
module reads, verify-touched-modules section 1) and `mise x -- ./gradlew :architecture-rules:architectureTest
:code-rules:architectureTest spotlessCheck --console=plain`. Fix every finding at its cause; no suppression or baseline.
Commit as one test commit.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :architecture-rules:architectureTest --tests 'io.github.aanbrn.courses.architecture.IdentifierArchitectureTest' --console=plain</automated>
    <automated>test "$(grep -c '^archunit = { module = "com.tngtech.archunit:archunit"' gradle/libs.versions.toml)" -ge 1 # [HEAD=0 EXPECT>=1 @456f8cbd]</automated>
    <automated>test "$(grep -c '^axon-common = { module = "org.axonframework:axon-common" }' gradle/libs.versions.toml)" -ge 1 # [HEAD=0 EXPECT>=1 @456f8cbd]</automated>
    <automated>test "$(grep -v '^[[:space:]]*\*' backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt | grep -v '^[[:space:]]*//' | grep -c -E 'IDENTIFIER_FACTORY_SUPERTYPE|withoutArguments')" -eq 0 # [HEAD=3 EXPECT==0 @456f8cbd]</automated>
    <automated>test "$(grep -c 'courses.backendProductionClasses' backend/architecture-rules/build.gradle.kts)" -ge 1 # [HEAD=0 EXPECT>=1 @456f8cbd]</automated>
    <automated>test "$(grep -c '@Suppress\|@file:Suppress' backend/architecture-rules/build.gradle.kts)" -le 1 # [HEAD=1 EXPECT<=1 @456f8cbd GUARD MUTATION: a new suppression in the build script, such as one for an incubating Gradle API, raises the count to 2]</automated>
  </verify>
  <done>The subclass rule and the scope test read compiled classes through the build wiring, the probe test asserts the exact probe names, production yields exactly the project factory, the mutation failed and was restored, and `build checkDependencyLicences` plus both architecture suites and spotlessCheck passed on the committed content. One commit.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The UUID factory and JUG rules on compiled classes, probes by site, ADR-0025 and the tooling page</name>
  <files>backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt, backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/UuidFactoryProbes.kt, backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/JugProbes.kt, backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/identifierprobes/AliasProbes.kt, docs/adr/0025-uuidv7-identifiers-from-one-generator.md, docs/tooling.md</files>
  <read_first>IdentifierArchitectureTest.kt as committed by Task 1; backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt (package and the two classes); docs/adr/0025-uuidv7-identifiers-from-one-generator.md (Decision Drivers, the end of Decision Outcome before Consequences, Confirmation, More Information); docs/adr/0010-test-levels-as-jvm-test-suites.md lines 343-360 (an amendment by a quick task that records a tool choice); docs/tooling.md lines 30-60 (Tools table) and 104-112 (architecture suites); .claude/skills/writing-for-readers/SKILL.md; the ArchUnit core API through Context7: JavaClass.getCodeUnitCallsFromSelf, getCodeUnitReferencesFromSelf (or getAccessesFromSelf once a probe proves it includes references) and getDirectDependenciesFromSelf</read_first>
  <behavior>
    - The UUID probe test reports exactly these probe declarations: a qualified `java.util.UUID.randomUUID()` call, an imported `randomUUID()`, the method reference `UUID::randomUUID`, a reference passed where a `java.util.function.Supplier` is expected, `UUID.nameUUIDFromBytes`, `Uuid.random()`, `Uuid.generateV4()`, `Uuid.generateV7()`, `Uuid.generateV7NonMonotonicAt(...)`, an import of `kotlin.uuid.Uuid` under another name, the three WR-13 routes quoted in the context (03-REVIEW.md at 89c37c7b): `import kotlin.uuid.Uuid.Companion` followed by `Companion.random()`, `with(Uuid) { random() }`, and `import kotlin.uuid.Uuid.Companion.*` followed by `random()` unless detekt rejects the star import (then left out and stated as covered by the same compiled call as `Uuid.random()`, as the context says), `Uuid.Companion` imported under another name, a typealias of `Uuid`, the companion held in a variable, a factory call inside a lambda, inside a default parameter value and inside a top-level property initializer; it does not report `UUID.fromString`, the `UUID(mostSigBits, leastSigBits)` constructor, `Uuid.parse`, `Uuid.fromLongs`, `Uuid.NIL`, a string constant that names a forbidden call, or a project function whose name resembles one
    - The JUG probe test reports exactly an imported use, a fully qualified use and an aliased import of a `com.fasterxml.uuid` class, and not a Jackson (`com.fasterxml.jackson`) class
    - On today's production classes both rules report nothing, and the JUG rule's exemption covers only classes compiled from `Version7UuidGenerator.kt` in package `io.github.aanbrn.courses.contracts.kernel`
  </behavior>
  <action>
Probes: create UuidFactoryProbes.kt and JugProbes.kt in the probe package with the forms of the behavior list, each an
`internal` declaration that returns what it builds, with `@OptIn` where a Kotlin UUID member still requires it. A form
that Kotlin rejects or that detekt flags in test code (for example an explicit `Uuid.Companion` qualifier, which
UnnecessaryCompanionObjectAccess rejects) is left out; the SUMMARY names it and the compiled probe whose instruction it
would produce. Imports are per file, so AliasProbes.kt in the same package holds every form that needs an import of
its own (`kotlin.uuid.Uuid` under another name, `Uuid.Companion` imported plainly and used as `Companion.random()`,
`Uuid.Companion` imported with a star and used as `random()`, `Uuid.Companion` under another name, a
`com.fasterxml.uuid` class under another name), and the other two files keep plain imports. When detekt rejects the
star import, remove only that probe, add no suppression, and record the equivalence the context states for WR-13
route 1 in the SUMMARY.

Rules: replace the text-based UUID factory test and its probe test with a rule function over imported classes that
returns, for every call and every method reference from a class, the violations whose target is (a) a method of
`java.util.UUID` with raw return type `java.util.UUID` other than `fromString`, or (b) a method of
`kotlin.uuid.Uuid$Companion` with raw return type `kotlin.uuid.Uuid` whose name starts neither with `parse` nor with
`from` and is not `getNIL`. The allowlist form is deliberate: a factory that a later JDK or Kotlin release adds is
reported until it is allowed explicitly. Replace the JUG test and its probe test with a rule function that returns every
direct dependency on a class in package `com.fasterxml.uuid` or below from a class that is not compiled from
`Version7UuidGenerator.kt` in package `io.github.aanbrn.courses.contracts.kernel` (source file name plus package, so a
renamed file loses the exemption loudly). Each violation is a readable line that names the origin declaration (the
function, property or class, or the enclosing declaration of a synthetic or anonymous class) and the target. The
production tests assert an empty list. The probe tests assert the exact list of reported origin names against an
expected list built from Kotlin references to the probe declarations, and reference the negative probes too (IN-20);
no probe test asserts a number of matches. Remove every regular expression, the remaining count constants and the
source-masking import from the test; the masking helper itself stays in :code-rules unchanged.

KDoc: rewrite the class KDoc of IdentifierArchitectureTest and the KDoc of each rule function for the compiled-class
reading: what each rule reports and allows, why the allowlist form, that probes assert sites, that the module list of
the build script feeds the import and the scope test guards it, and what stays with review (a UUID built from raw bits,
which decoding needs; reflection or method handles looked up by name; third-party code, by the author's decision in
ADR-0025). Java sources are now covered.

ADR-0025, following the writing-for-readers skill: move the front matter `date` to 2026-12-12; add a paragraph
`Amendment of 2026-12-12 (quick task 261212-hgg):` at the end of Decision Outcome, before `### Consequences`, in the
form of the ADR-0010 amendments. It tells the reader, from what they know to what is new, why the text rule was replaced
(the review rounds of phase 03 and the bypass kinds they found: anonymous subclasses as arguments, nested default
values, `Uuid.Companion` imports and aliases, `with(Uuid) { random() }`, typealiases; the author stopped the loop on
2026-11-30), the three options weighed with the reasons of the planning decision in this plan's context, the choice
and its costs. Rewrite the Confirmation bullet of IdentifierArchitectureTest for the compiled-class rules and their
remaining gaps, and add quick task 261212-hgg to More Information. Leave every other section unchanged.

docs/tooling.md: add an ArchUnit row to the Tools table (purpose: the identifier rules of ADR-0025 over the compiled
backend production classes; version source `gradle/libs.versions.toml`; resolved by Gradle; local, CI), and in the
paragraph on the `architectureTest` suites say that IdentifierArchitectureTest reads the compiled `main` classes of the
backend modules with ArchUnit, so the suite of `:architecture-rules` builds them first, with a link to ADR-0025.

Commits, each after its own checks passed on exactly its content (the table "Unit size and commit structure"). First
the test commit with the rules, the probes and the KDoc: before it, run `mise x -- ./gradlew :architecture-rules:check
:architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain` with only those files
changed. Then the docs commit with ADR-0025 and docs/tooling.md: before it, run `mise x -- ./gradlew checkAdrs
checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain`
(the architecture suites read `docs/adr/`). Fix every finding at its cause; a fix belongs to the commit whose content
it changes.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :architecture-rules:check checkAdrs checkToolingInventory spotlessCheck --console=plain</automated>
    <automated>test "$(grep -v '^[[:space:]]*\*' backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt | grep -v '^[[:space:]]*//' | grep -c -E 'Regex\(|KotlinCodeView')" -eq 0 # [HEAD=7 EXPECT==0 @456f8cbd]</automated>
    <automated>test "$(grep -c 'shouldHaveSize' backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/IdentifierArchitectureTest.kt)" -eq 0 # [HEAD=5 EXPECT==0 @456f8cbd]</automated>
    <automated>test "$(grep -c '^Amendment of 2026-12-12 (quick task 261212-hgg)' docs/adr/0025-uuidv7-identifiers-from-one-generator.md)" -ge 1 # [HEAD=0 EXPECT>=1 @456f8cbd]</automated>
    <automated>test "$(grep -c '^date: "2026-12-12"' docs/adr/0025-uuidv7-identifiers-from-one-generator.md)" -ge 1 # [HEAD=0 EXPECT>=1 @456f8cbd]</automated>
    <automated>test "$(grep -c 'ArchUnit' docs/adr/0025-uuidv7-identifiers-from-one-generator.md)" -ge 2 # [HEAD=0 EXPECT>=2 @456f8cbd]</automated>
    <automated>test "$(grep -c '^| ArchUnit ' docs/tooling.md)" -ge 1 # [HEAD=0 EXPECT>=1 @456f8cbd]</automated>
  </verify>
  <done>The UUID factory and JUG rules read compiled classes, report nothing on production, and their probe tests assert the exact reported declarations including WR-13 and the receiver-scope and typealias forms; no regular expression or source masking remains in the test; ADR-0025 and docs/tooling.md record the choice; the test commit passed `:architecture-rules:check`, both architecture suites and spotlessCheck, and the docs commit passed checkAdrs, checkToolingInventory, both architecture suites and spotlessCheck, each on exactly its content. Two commits (test, then docs); the SUMMARY names the WR-13 star-import route as probed or as covered by the same compiled call.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 3: inParallel by completion order with one deadline, then the phase 03 disposition and the closed todo</name>
  <files>backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt, .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md, .planning/todos/pending/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md, .planning/todos/completed/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md</files>
  <read_first>InParallel.kt and InParallelTest.kt (whole); backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt lines 30-95 and backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt lines 45-60 (callers); .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md lines 1-10, 120-150 and 271-312; the original text of the five findings, `git show 89c37c7b:.planning/phases/03-command-walking-skeleton/03-REVIEW.md` lines 40-165, and this plan's context section "Original text of the five findings"; .planning/todos/completed/2026-12-11-bound-the-contract-of-every-upstream-fix-in-the-process-rule.md (the Outcome form)</read_first>
  <precondition>A Docker engine (colima) answers `docker info` (`:command-service:check` needs it); when it does not, the task is `blocked` with the command and its output, never fixed by installing Docker Desktop, which the author declined.</precondition>
  <behavior>
    - A call whose task at index 0 waits (interruptibly) for a result that never comes while the task at index 1 throws fails with the exception of index 1, not with a TimeoutException (WR-14, the "task 3 fails and task 0 is blocked" case of the original text)
    - When two tasks fail, the call's exception is the failure that happened first in time, whatever the indexes, and the other failure is attached as a suppressed exception (WR-14)
    - A call whose task misses the deadline fails with a TimeoutException whose message says how many of how many tasks did not finish within the timeout and lists their indexes (WR-14 "has no message", IN-21)
    - A call whose task at index 0 finishes within the timeout and whose task at index 1 finishes after the timeout but before twice the timeout fails with a TimeoutException, so no wait restarts the clock (IN-21 "the 60 seconds restart at every get")
    - A zero or negative `threads`, and a zero or negative `timeout`, fail with an IllegalArgumentException that names the value, before any thread starts (IN-21)
    - The existing interrupt test passes unchanged: an interrupted call waits for its threads, rethrows the InterruptedException with no suppressed exception and keeps the interrupt flag
  </behavior>
  <action>
Write the new InParallelTest cases of the behavior list first and see them fail, then rework `inParallel`. Every test has
a block body. Order the two failures of the second case with a margin the shutdown cannot cut short: the later task
waits for a flag that the earlier task sets just before it throws, plus a busy wait on the clock, so an interrupt does
not end it early. The deadline tests pass a short `timeout`, so no test waits a minute; the one-deadline test gives the
second task a run time between the timeout and twice the timeout with a margin on both sides.

Part A, the fixture. `inParallel`: add a `timeout: kotlin.time.Duration` parameter with the default of 60 seconds before the trailing task
lambda, so every existing call compiles unchanged. Validate both arguments with `require` and messages that name the
value. Release the tasks behind the latch as now, then wait for them in completion order (for example an
ExecutorCompletionService over the pool) with one deadline for the whole call measured from the release, each wait
taking the remaining time. Stop at the first task failure in completion order and make its cause the call's exception.
At the deadline with tasks outstanding, make a TimeoutException with the message of the behavior list (the count and
the indexes of the unfinished tasks, which the per-index futures of the submissions give) the call's exception. After stopping, shut the pool down and wait for its threads as now; then attach as suppressed every other
task failure that the completion queue holds, in completion order, except an InterruptedException, which is a task's
expected answer to the shutdown. Keep the existing contracts: results in thread order on success, the interrupt path,
and the suppressed IllegalStateException when a thread ignores the shutdown, including the success-path guard (WR-10
stays deferred and out of scope). Update the KDoc for the parameter, the completion order, the one deadline and the
suppressed failures.

Before the fixture commit, with only the two `inParallel` files changed, run `mise x -- ./gradlew :contracts-kernel:check
:command-service:check :koverVerify :checkCoverageTiers :architecture-rules:architectureTest
:code-rules:architectureTest spotlessCheck --console=plain` (`:command-service` consumes the fixture; the coverage
rules run before every commit that changes Kotlin sources of a covered backend module, verify-touched-modules
section 2). Fix every finding at its cause. Commit as one test-fixture commit. Part A ends here; Qodana and lint belong
to the closing step in `<verification>`, not to this task.

Part B, the records. They come after the fixture commit because they cite the commits of all three tasks.

Disposition: in 03-REVIEW-DISPOSITION.md, for WR-12, WR-13, WR-14, IN-20 and IN-21 only, set `disposition: fixed` in
the front matter list and `fixed` in the Disposition cell of the table, and append to the Source cell, after the
existing text, `— fixed by quick task 261212-hgg in <sha> (<what>; finding text in 03-REVIEW.md at 89c37c7b)` with the
short hash of the commit that fixed it (the Task 1 test commit for WR-12, the Task 2 test commit for WR-13, both test
commits for IN-20 because each holds probe tests, the Part A fixture commit for WR-14 and IN-21). The `<what>` names
only what a probe or a test proves, per the context section "Original text of the five findings": for WR-12 the
compiled equivalents of the review's inputs, with `setInstance` named as absent from Axon 5.4.1; for WR-13 the three
routes, with route 1 named as probed or as covered by the same compiled call. Leave WR-10 and every other entry
unchanged.

Todo: append `## Outcome (2026-12-12)` to the pending todo: done by quick task 261212-hgg; the choice of ArchUnit over
a custom detekt rule and over Konsist with alias handling, with the short reasons and a pointer to the ADR-0025
amendment of 2026-12-12; what the three rules check and leave to review; then one line per finding (WR-12, WR-13,
WR-14, IN-20, IN-21) with its title as in the disposition front matter, the citation of its original text
(`03-REVIEW.md` at 89c37c7b on the phase 03 branch, pull request 36), its fix, its commit and the probe or test that
proves it, including the two stated equivalences of the context (WR-12 `setInstance`, WR-13 route 1 when it has no
probe); WR-10 left deferred; the stale paths of its `files:` list after quick task 261205-dbi and that the
source-masking helper stays because other rules use it. Then run `gsd_run query todo.complete
2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md` from the checkout root (dry run first); do not
move the file by hand. Stage the completed path and the pending path with two separate `git add` commands. Before the
docs commit, run the disposition and todo gates of this task's `<verify>` and `mise x -- ./gradlew spotlessCheck
--console=plain`; then commit the disposition and the todo as one docs commit. Do not edit `.planning/STATE.md`. Commit
messages carry no `owner/repo#N` reference.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :contracts-kernel:test --tests 'io.github.aanbrn.courses.contracts.kernel.InParallelTest' --console=plain</automated>
    <automated>test "$(grep -c '@Test' backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt)" -ge 6 # [HEAD=1 EXPECT>=6 @456f8cbd]</automated>
    <automated>test "$(awk '/^  - id: (WR-12|WR-13|WR-14|IN-20|IN-21)$/{id=1;next} id&&/disposition:/{print $2; id=0}' .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md | grep -c '^fixed$')" -ge 5 # [HEAD=0 EXPECT>=5 @456f8cbd]</automated>
    <automated>test "$(grep -c -E '^\| (WR-12|WR-13|WR-14|IN-20|IN-21) \| [a-z]+ \| fixed \| .*261212-hgg.*89c37c7b' .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md)" -ge 5 # [HEAD=0 EXPECT>=5 @456f8cbd]</automated>
    <automated>test "$(grep -c -E '^\| WR-10 \| warning \| deferred \|' .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md)" -ge 1 # [HEAD=1 EXPECT>=1 @456f8cbd GUARD MUTATION: marking WR-10 fixed or dropping its row makes it 0]</automated>
    <automated>test ! -e .planning/todos/pending/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md && grep -q '^status: completed' .planning/todos/completed/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md && grep -q '^## Outcome (2026-12-12)' .planning/todos/completed/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md && test "$(grep -c '89c37c7b' .planning/todos/completed/2026-11-30-replace-identifier-rule-regexes-with-type-resolved-checks.md)" -ge 1 # exit status; the todo is closed with its Outcome and cites the original finding text [HEAD=1 EXPECT==0 @456f8cbd]</automated>
    <automated>git diff --name-only 456f8cbd86d42165a38cd641448152f974889d7b -- governance/ config/ build-logic/ settings.gradle.kts build.gradle.kts gradle.properties .github/ scripts/ .claude/ # alone (sandbox rule); the number of paths printed [HEAD=0 EXPECT==0 @456f8cbd GUARD MUTATION: a change to a governed or gate path prints its path]</automated>
  </verify>
  <done>The new InParallelTest cases failed before the change and pass after it, the interrupt test passes unchanged, and the fixture commit passed `:contracts-kernel:check`, `:command-service:check`, the coverage rules, both architecture suites and spotlessCheck on exactly its content. The five findings are fixed in the disposition with their commits and the citation of their original text, each claim limited to what a probe or test proves, WR-10 is unchanged, and the todo is closed through GSD with an Outcome that maps each finding to its original text, fix, commit and proof; the docs commit passed its gates and spotlessCheck. Two commits (fixture, then docs); Qodana, the final run and lint follow in the closing step.</done>
</task>

</tasks>

<detector_outcomes>
- API coverage gate (`workflow.api_coverage_gate`): `.claude/gsd-core/bin/lib/api-coverage.cjs --json` over this PLAN
  body returned `detected: true` with one signal, the noun `api` in "Custom detekt rule over the Analysis API", which
  names the Kotlin compiler API of a rejected option. The task integrates no external API, SDK or service (ArchUnit is
  a test library read in-process), so planning wrote the reasoned declaration `COVERAGE.md` (`No external API
  integration: ...`) next to this plan instead of a matrix; `validateCoverageMatrix` accepts it (`valid: true`,
  `none_declared: true`). `gsd_run check api-coverage.verify-pre` resolves only roadmap phases and reports
  `phase_lookup_failed` for a quick-task directory.
- Assumption-delta gate (`workflow.assumption_delta`): `gsd_run query assumption-delta scan 261212-hgg --json` returned
  `{"skipped": true, "reason": "phase_unresolved"}` (a quick task has no roadmap phase); not a verdict, no checkpoint.
- Schema push gate (`workflow.schema_push_detection`): no ORM schema path (Payload, Prisma, Drizzle, Supabase, TypeORM)
  is in scope; no `[BLOCKING]` schema push task.
</detector_outcomes>

<threat_model>
ASVS level 1; findings of severity high block (workflow.security_asvs_level=1, workflow.security_block_on=high).

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Maven Central to the test classpath | A new third-party artifact (ArchUnit) and a newly named Axon module enter the `architectureTest` classpath of one module |
| Production identifiers to the rule that guards them | The rule decides whether a version 4 UUID or a second IdentifierFactory can reach production code unnoticed (ADR-0025, IDEM-04) |
| Committed documents to the public repository | The ADR, the tooling page, the disposition and the todo are public; local paths and user names stay out |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-hgg-01 | Tampering | `com.tngtech.archunit:archunit` 1.5.1 in gradle/libs.versions.toml | medium | mitigate | Coordinates, latest release and licence checked on Maven Central during planning; test-only classpath of one suite, never in an image; `checkDependencyLicences` runs in Task 1; Renovate keeps the version with its cooldown |
| T-hgg-02 | Elevation of privilege | Identifier rules of IdentifierArchitectureTest | medium | mitigate | Probes assert the exact reported declarations for every known bypass form (WR-12, WR-13, receiver scope, typealias, references, synthetic methods) and the negative forms; allowlist targets report any new factory; the Task 1 mutation proves the rule reads real production classes |
| T-hgg-03 | Repudiation | Module list of the backend production classes in backend/architecture-rules/build.gradle.kts | medium | mitigate | The scope test fails and names the module when a backend module with `main` Kotlin sources contributes no imported class, and when the generator, its default or the project factory is missing |
| T-hgg-04 | Denial of service | `inParallel` deadline and failure reporting | low | mitigate | One deadline for the whole call and a TimeoutException with a message keep a deadlock from hanging the build; the first failure in time is rethrown, so the cause is not hidden |
| T-hgg-05 | Tampering | Suppressions, baselines or gate configuration | low | mitigate | The Task 1 gate pins the build script's suppression count at its HEAD value; the governed-path guard of the closing step fails on any change under governance/, config/, build-logic/, the root build files, .github/, scripts/ or .claude/ |
| T-hgg-SC | Tampering | npm/pip/cargo installs | high | mitigate | No npm, pip or cargo install; the one new artifact is a Maven library covered by T-hgg-01, and every tool comes from mise.toml |
</threat_model>

<verification>
## Closing step (once, after Task 3 and before the SUMMARY commit)

The tasks end with their own commits and checks. This step runs the gates that verify-touched-modules runs once per unit
or on the final tree. It writes nothing, except a `fix` commit when a gate reports a finding.

1. Docker: `docker info` answers. When it does not, the closing step is `blocked` with the command and its output;
   never install Docker Desktop (the author declined it) and never skip Qodana.
2. Qodana once for the unit (verify-touched-modules section 3): run `scripts/qodana.sh` with no argument, in the
   foreground, with `QODANA_WORK_DIR` set to a directory of your own under `$HOME` (sibling items of the batch may run
   at the same time). It analyses the committed HEAD; the last commit of Task 3 is docs only, so HEAD carries every code
   commit. Exit 0 is required. Exit 255: fix each problem at its cause, run the section-2 checks of the touched module,
   commit as `fix(...)`, and run Qodana again. Any other exit: the unit is `blocked` with the output.
3. The final run on the final HEAD: `mise x -- ./gradlew :koverVerify :checkCoverageTiers
   :architecture-rules:architectureTest :code-rules:architectureTest checkAdrs checkToolingInventory spotlessCheck
   --console=plain`.
4. The governed-path guard of Task 3's `<verify>` (the `git diff --name-only` against 456f8cbd), re-run on the final
   HEAD as one command alone (sandbox rule): it prints no path.
5. `mise x -- scripts/lint.sh` on the clean committed tree (`git status --short` prints nothing).
6. The SUMMARY's Verification list (verify-touched-modules section 7): every command of every task and of this step,
   verbatim, with its result and the commit it ran on, including the Task 1 mutation evidence, the WR-13 route 1
   outcome (probed or covered by the same compiled call) and, for Qodana, the exit status, the problem count and the
   HEAD it printed.

## Further checks

- Planning gates: the detector outcomes above; the `<threat_model>` block is present with ASVS level 1 and the high
  threshold.
- Tasks 1 to 3 verify blocks pass in order on the committed content; each count gate meets its recorded EXPECT value.
- Traceability: each finding marked fixed has its original text quoted in the context section "Original text of the
  five findings" and cited (03-REVIEW.md at 89c37c7b) in its disposition Source cell and in the todo Outcome.
- Source audit: GOAL type-resolved identifier rules Tasks 1 and 2; the choice weighed and recorded Task 2 (ADR-0025
  amendment) and Task 3 (todo Outcome); probes assert matched declarations (IN-20) Tasks 1 and 2; ADR-0025 Confirmation
  and the rule KDoc Task 2; WR-12 Task 1, WR-13 Task 2; `inParallel` failures by time with suppressed others, a timeout
  message and validated `threads` (WR-14, IN-21) Task 3; the todo closed with an outcome Task 3. REQ IDEM-04 (one source
  of identifiers, guarded) Tasks 1 and 2; TEST-14 (JUnit stays the only runner; ArchUnit core library only) Task 1. No
  CONTEXT.md or RESEARCH.md exists for this quick task.
- Planner choices to report at approval: ArchUnit over compiled classes instead of the todo's first candidate, a custom
  detekt rule (reasons in the context section); the allowlist form of the UUID factory rule (any UUID-returning factory
  of `java.util.UUID` or `Uuid.Companion` except the decoders), which reports future JDK or Kotlin factories; the new
  `timeout` parameter of `inParallel`, added so the deadline is testable without a one-minute wait; the TimeoutException
  message lists the indexes of the unfinished tasks, because the original WR-14 text says the exception does not say
  which thread was missing; the five phase 03 disposition rows updated as in commit f417520e, with the citation of the
  original finding text added to each Source cell; the WR-12 and WR-13 equivalences of the context section for the
  inputs that cannot be compiled or may be rejected by detekt.
</verification>

<success_criteria>
- IdentifierArchitectureTest holds no regular expression and no source masking; its three rules read compiled backend
  production classes, report nothing on production and report exactly the expected probe declarations.
- `inParallel` reports the first failure in time with the others suppressed, fails a missed deadline with a message and
  refuses invalid arguments; every caller compiles unchanged.
- ADR-0025, docs/tooling.md, the phase 03 disposition and the closed todo record the change and the choice; every
  finding marked fixed cites its original text (03-REVIEW.md at 89c37c7b) and claims only what a probe or test proves.
- Each task ended in its own commits, each with its own verify-touched-modules checks on exactly its content; the
  closing step ran Qodana with exit 0, the final run, the governed-path guard and lint; nothing governed or suppressed
  changed.
</success_criteria>

<output>
Create `.planning/quick/261212-hgg-do-the-todo-planning-todos-pending-2026-11-30-replace-identi/261212-hgg-SUMMARY.md` when done
</output>
