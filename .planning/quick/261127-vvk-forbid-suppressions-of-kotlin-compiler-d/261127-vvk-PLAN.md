---
phase: quick-261127-vvk
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotation.kt
  - tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotationTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CompilerSuppressionArchitectureTest.kt
  - tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ScopeSanityArchitectureTest.kt
  - tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt
  - build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
  - docs/tooling.md
autonomous: true
requirements: [TEST-13]

estimate:
  tokens: 120000
  raw_tokens: 120000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "A `@Suppress`, `@file:Suppress` (any use-site target) or `@kotlin.Suppress` whose string-literal id names a Kotlin compiler diagnostic fails `:tooling:architecture:architectureTest`, and so `check`, with a message that names the repository-relative path, the line and the id"
    - "The rule covers every `.kt` file below a `src` directory of the repository (backend, tooling and build-logic: main, test, every test suite, functionalTest) and every `.kts` script (root and module build scripts, `settings.gradle.kts` files, build-logic precompiled plugins, `scripts/ci/*.init.gradle.kts`)"
    - "The vendored spike sources under `.claude/skills/spike-findings-axon5-dcb-courses/sources` and `.planning/spikes`, which hold `UNUSED_PARAMETER`, `UNCHECKED_CAST` and `unused` suppressions, and the agent worktrees under `.claude/worktrees` are not scanned, because hidden directories, build output and `node_modules` are skipped; the rule is green on today's code"
    - "An id counts as a compiler diagnostic in every spelling Kotlin 2.4 matches: snake case in any letter case (`UNCHECKED_CAST`, `unchecked_cast`), a single all-capitals word other than `ALL` (`DEPRECATION`), the single-word diagnostic names `DEPRECATION`, `REDECLARATION`, `SYNTAX` and `UNSUPPORTED` in any letter case, and the catch-all keys `warnings`, `infos` and `errors`"
    - "No id in use today is a compiler diagnostic (`TooGenericExceptionCaught`, `MatchingDeclarationName`, `SwallowedException`, `UnstableApiUsage`, `ConvertCallChainIntoSequence`), and neither are `RedundantVisibilityModifier`, `unused`, `ALL`, `all` or prefixed ids such as `detekt:MagicNumber`, `detekt.style.MagicNumber` and `ktlint:standard:max-line-length`"
    - "Fixture tests prove that the rule fails on a violation, and an end-to-end probe proves the wiring: a temporary `.kt` file below `build-logic/src` and a temporary `.kts` script make the `architectureTest` task run again, not come from the cache, and fail with both paths named; after the probes are deleted the task is green"
    - "The allowlist is empty. An entry names a path and an id and needs a non-blank reason (construction fails without one). It admits only that suppression, and an entry that no longer matches a suppression fails the rule"
    - "`SuppressReasonArchitectureTest` reads annotation spans through the shared `SuppressAnnotation` parser and still fails on a suppression without a reason comment (probe)"
    - "The suppression-policy bullet of `docs/tooling.md` says that compiler-diagnostic suppressions are forbidden, why, which rule enforces it and where an exception goes"
    - "`:tooling:architecture:check`, `spotlessCheck`, `:build-logic:detektMain`, the `TestSuitesFunctionalTest` TestKit tests, Vale, typos, editorconfig-checker, `reuse lint` and Qodana (zero results on the committed HEAD) all pass"
  artifacts:
    - path: "tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotation.kt"
      provides: "The shared parser: every `@Suppress` annotation of a source text with its start, end, line and string-literal ids, read through `KotlinCodeView`"
      contains: "fun findIn(source: String): List<SuppressAnnotation>"
    - path: "tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotationTest.kt"
      provides: "Unit tests of the parser: ids, named varargs, use-site targets, multi-line spans, comments and strings"
      contains: "class SuppressAnnotationTest"
    - path: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CompilerSuppressionArchitectureTest.kt"
      provides: "The rule over Kotlin sources and scripts, the id classifier, the allowlist, and the fixture tests that prove a violation fails"
      contains: "no Kotlin script suppresses a compiler diagnostic"
    - path: "tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt"
      provides: "`kotlinSources()`, `kotlinScripts()` and `relativePath(path)`"
      contains: "fun kotlinScripts(): List<Path>"
    - path: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ScopeSanityArchitectureTest.kt"
      provides: "Sanity tests that the two new scopes hold what they must and nothing below a hidden directory"
      contains: "the Kotlin script list holds"
    - path: "build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts"
      provides: "The `scannedKotlinFiles` task input that mirrors both scopes, so an edit to a scanned file runs the rules again"
      contains: "scannedKotlinFiles"
    - path: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt"
      provides: "The reason-comment rule, now on the shared parser"
      contains: "SuppressAnnotation.findIn"
    - path: "docs/tooling.md"
      provides: "The updated suppression-policy bullet"
      contains: "CompilerSuppressionArchitectureTest"
  key_links:
    - from: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CompilerSuppressionArchitectureTest.kt"
      to: "tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotation.kt"
      via: "`SuppressAnnotation.findIn(source)` supplies the ids and lines that the classifier judges"
    - from: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CompilerSuppressionArchitectureTest.kt"
      to: "tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt"
      via: "`ArchitectureScopes.kotlinSources()` and `ArchitectureScopes.kotlinScripts()` decide what is scanned"
    - from: "build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts"
      to: "tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt"
      via: "the `scannedKotlinFiles` file tree (`**/src/**/*.kt`, `**/*.kts`, minus hidden, build and node_modules directories) skips the same directories as the two scopes; a gap means a cached green result after a breaking edit"
    - from: "tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt"
      to: "tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotation.kt"
      via: "`SuppressAnnotation.findIn(source)` supplies the start and closing offsets that the reason check uses"
---

<objective>
Forbid suppressions of Kotlin compiler diagnostics. A new Konsist architecture rule, `CompilerSuppressionArchitectureTest`,
sits next to `SuppressReasonArchitectureTest` in `tooling/architecture`. It fails `check` on any `@Suppress` or
`@file:Suppress` whose id names a Kotlin compiler diagnostic, in every Kotlin source and script of the repository. An
explicit allowlist, empty today, takes an exception only with a reason.

Background: quick task 261127-va6 measured that no gate reports a stale suppression of a compiler diagnostic. Qodana, the
compiler with `allWarningsAsErrors`, and detekt all stay silent. A compiler suppression can therefore outlive its cause
unnoticed, so the project forbids them instead of trying to detect redundancy.

Purpose: a stale compiler suppression can hide the next real diagnostic at that spot, and no tool would ever say so. The
ban makes the gap impossible rather than unreported.

Output: a shared `@Suppress` parser (`SuppressAnnotation`) with unit tests; the rule with fixture tests, a classifier and
an allowlist; two new scopes plus scope sanity tests; the task-input declaration that keeps the rule from being served
from the build cache; `SuppressReasonArchitectureTest` on the shared parser; and the updated suppression-policy bullet in
`docs/tooling.md`.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/quick/261127-va6-experiment-which-kinds-of-redundant-supp/261127-va6-SUMMARY.md
@tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt
@tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContainerImageArchitectureTest.kt
@tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ScopeSanityArchitectureTest.kt
@tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt
@tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/KotlinCodeView.kt
@tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/KotlinCodeViewTest.kt
@build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts
@docs/tooling.md

Facts checked at planning time (HEAD 795ad9d):

- Suppressions in project code today (`git grep -n Suppress -- '*.kt' '*.kts' ':!.claude' ':!.planning'`). The ids are
  `TooGenericExceptionCaught` (DecisionRecordPublisher.kt:139, the multi-line annotation at DecisionCaptureEngine.kt:294,
  Doctor.kt:25), `MatchingDeclarationName` (`@file:Suppress` in StudentEvents.kt:2), `SwallowedException` (on a catch
  parameter in TypedId.kt:74), `ConvertCallChainIntoSequence` (build-logic ToolingTableCheck.kt:87) and `UnstableApiUsage`
  (build-logic `build.gradle.kts` and `settings.gradle.kts`, the precompiled plugins `courses.architecture-tests`,
  `courses.kotlin-library`, `courses.licences`, `courses.settings.settings` and `courses.test-suites`,
  `scripts/ci/maven-central-mirror.init.gradle.kts`, `tooling/architecture/build.gradle.kts`, and a raw-string fixture in
  CiMavenMirrorFunctionalTest.kt:116). All are PascalCase IntelliJ or detekt ids. None is a compiler diagnostic, so the
  rule is green at HEAD.
- Compiler-diagnostic suppressions exist only in vendored spike sources, which are not project code:
  `.claude/skills/spike-findings-axon5-dcb-courses/sources/**` and `.planning/spikes/**` (`UNUSED_PARAMETER`,
  `UNCHECKED_CAST`, `unused`). Agent worktrees with full repository copies live under `.claude/worktrees/` (more than 10
  exist now). Every one of these is below a hidden directory.
- Konsist 1.0.0-beta.1 (read from its sources jar): the project scan skips every directory whose name starts with `.`,
  every `node_modules`, and `build` or `target` outside a `src` directory (`ProjectDirectoryFilter`). It collects only
  files whose name ends with `.kt` (`FileExtension.KOTLIN = ".kt"`), so no Konsist scope ever holds a `.kts` script.
  `Konsist.scopeFromProject()` keeps the files below a module's `src` directory and drops only `buildSrc`, which this
  repository does not have. It therefore covers backend, tooling and build-logic (`src/main`, `src/test`,
  `src/functionalTest`), and any future module, without a directory list. The `.kts` scripts need a walk of their own.
- Kotlin 2.4.21 (javap on `kotlin-compiler-embeddable-2.4.21.jar`). The K2 frontend's
  `AbstractDiagnosticCollector.Companion.correctDiagnosticCase` keeps the catch-all keys `warnings`, `infos` and `errors`
  and upper-cases every other suppression id with `Locale.ROOT` before matching it, so `@Suppress("unchecked_cast")`
  suppresses `UNCHECKED_CAST`. `getDiagnosticsSuppressedForContainer` reads only string `FirLiteralExpression` values of
  `kotlin.Suppress`. Of the 1160 diagnostic names in the K2 containers (`FirErrors`, `FirJvmErrors`, `FirJsErrors`,
  `FirNativeErrors`, `FirWasmErrors`, `FirWebCommonErrors`, `FirSyntaxErrors`), four have no underscore: `DEPRECATION`,
  `REDECLARATION`, `SYNTAX`, `UNSUPPORTED`. So a lower-case single word can name a compiler diagnostic
  (`deprecation`), while IntelliJ's `unused` cannot (`UNUSED` is no diagnostic). IntelliJ's suppress-everything id is
  `ALL`.
- `KotlinCodeView.of` blanks comments and literal contents but keeps the quote delimiters and template code. Every offset
  and line therefore matches the source, and the ids are read from the source between the kept quotes.
- `courses.architecture-tests` declares one input tree today, `scannedSources`, with the patterns
  `backend/**/src/**/*.kt`, `backend/**/build.gradle.kts`, `tooling/**/src/**/*.kt`, `build-logic/src/functionalTest/**/*.kt`,
  the golden JSON, `docs/event-model/**`, `docs/catalogues/**` and `.planning/REQUIREMENTS.md`, and excludes only
  `**/build/**`. A root-wide `**/*.kts` or `**/src/**/*.kt` pattern in that tree would also match every agent-worktree copy
  under `.claude/`. A hidden-directory exclude cannot go into that tree either, because it would also drop
  `.planning/REQUIREMENTS.md`, so the Kotlin files need a second tree.
- `build-logic/src/functionalTest/.../TestSuitesFunctionalTest.kt` applies `courses.architecture-tests` in a TestKit
  fixture (`prose test names without KDoc pass detekt in the component, integration and architecture suites`), so the
  plugin edit is exercised there.
- detekt: `UndocumentedPublicClass` applies to every source set, so every new class, test classes included, carries KDoc.
  `UndocumentedPublicFunction` and `UndocumentedPublicProperty` exclude test and `architectureTest` sources. The test
  naming rule requires the suffix `Test` in `src/test`, `ArchitectureTest` in `src/architectureTest`, and block-bodied,
  backticked prose test names.
- Not governed: `tooling/architecture/**` and `build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts` are
  named as outside the boundary in `governance/governed-paths.txt`, and `docs/tooling.md` is not listed. Nothing in this
  plan edits a governed path.
- Pending phase-03 plans: 03-24 edits `CatalogueArchitectureTest.kt` and `RuleTagArchitectureTest.kt` and 03-23 adds
  `EventModelPageArchitectureTest.kt`. This plan touches none of them. No pending plan modifies a file in
  `files_modified`; 03-25 only reads `docs/tooling.md`.
- Alternative considered and not taken: detekt's `ForbiddenSuppress` (shipped inactive in 2.0.0-alpha.6) takes a fixed
  list of ids rather than a pattern, and detekt does not analyse the build scripts here. The task asks for a Konsist rule.

<interfaces>
New shared parser (Task 1). `tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotation.kt`:

```kotlin
/** One `@Suppress` annotation of a Kotlin source text (KDoc describes each property). */
data class SuppressAnnotation(
    val start: Int,       // offset of the `@`
    val end: Int,         // offset of the closing parenthesis of the argument list, or of the last name character
    val line: Int,        // 1-based line of the `@`
    val ids: List<String>,// contents of the string-literal arguments, in source order
) {
    companion object {
        fun findIn(source: String): List<SuppressAnnotation>
    }
}
```

New scope helpers (Tasks 1 and 2), in `object ArchitectureScopes`:

```kotlin
fun kotlinSources(): KoScope            // Konsist.scopeFromProject()
fun kotlinScripts(): List<Path>         // every *.kts below the repository root, sorted
fun relativePath(path: String): String  // repository-relative, '/' separators
```

Existing API used: `KotlinCodeView.of(source: String): String`, `ArchitectureScopes.repositoryRoot: Path`, and Konsist's
`List<KoFileDeclaration>.assertTrue(strict = true) { file -> addFailureReason(...); Boolean }` with `file.path` and
`file.text`.
</interfaces>
</context>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: End to end, a compiler-diagnostic suppression in any Kotlin source fails check</name>
  <files>tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotation.kt, tooling/architecture/src/test/kotlin/io/github/aanbrn/courses/architecture/SuppressAnnotationTest.kt, tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CompilerSuppressionArchitectureTest.kt, tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt, build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts</files>
  <behavior>
    SuppressAnnotationTest (src/test, kotest matchers, backticked prose names, class KDoc like KotlinCodeViewTest):
    - `a single id is read with the offsets and line of the annotation`: in "val a = 1\n@Suppress(\"UNCHECKED_CAST\") val b = 2" there is one annotation, start is the offset of `@` (10), line is 2, ids are [UNCHECKED_CAST], and end is the offset of its closing parenthesis.
    - `several ids and a named vararg array are read in order`: `@Suppress("A", "B")` gives [A, B]; `@Suppress(names = ["C", "D"])` gives [C, D].
    - `use-site targets and the qualified name are annotations`: `@file:Suppress("A")`, `@get:Suppress("B")` and `@kotlin.Suppress("C")` give three annotations with ids A, B and C.
    - `a multi-line annotation ends at its closing parenthesis`: the DecisionCaptureEngine shape, "@Suppress(\n    \"TooGenericExceptionCaught\",\n) // reason", gives ids [TooGenericExceptionCaught], and end is the offset of the `)` on line 3.
    - `an annotation in a comment or a string is not found`: the same annotation in a line comment, a KDoc, a string literal and a raw string gives an empty list.
    - `SuppressWarnings is not a Suppress annotation`.
    - `a comment inside the argument list hides the ids it contains`: `@Suppress("A" /* "B" */, "C")` gives [A, C].
    CompilerSuppressionArchitectureTest fixture tests (in the same class as the rule, the pattern of ContainerImageArchitectureTest):
    - `a suppression of a compiler diagnostic is reported with its path, line and id`: the fixture path `fixture/Sample.kt` with `@Suppress("UNCHECKED_CAST")` on line 3 gives exactly one violation, and it contains `fixture/Sample.kt:3` and `UNCHECKED_CAST`. A `@file:Suppress("TooGenericExceptionCaught", "unchecked_cast")` gives one violation, naming `unchecked_cast` only.
    - `a compiler diagnostic id is recognised in every spelling the compiler accepts`: UNCHECKED_CAST, UNUSED_PARAMETER, unchecked_cast, Unchecked_Cast, " UNCHECKED_CAST " (trimmed), DEPRECATION, deprecation, Redeclaration, SYNTAX, UNSUPPORTED, warnings, infos and errors are all compiler ids. Each assertion is wrapped in `withClue(id)`.
    - `IntelliJ, detekt and ktlint ids are not compiler diagnostic ids`: TooGenericExceptionCaught, MatchingDeclarationName, SwallowedException, UnstableApiUsage, ConvertCallChainIntoSequence, RedundantVisibilityModifier, SpellCheckingInspection, unused, ALL, all, detekt:MagicNumber, detekt.style.MagicNumber and ktlint:standard:max-line-length are not.
    - `a compiler id in a comment or a string literal is not a suppression`: a line comment, a KDoc and a string holding the annotation give no violation.
    - `an allowlist entry admits only the suppression it names`: an entry for `fixture/Sample.kt` and `UNCHECKED_CAST` removes the violation. An entry for another path, or for the same path with id `UNUSED_PARAMETER`, does not.
    - `an allowlist entry without a reason is rejected`: constructing an entry with a blank reason throws IllegalArgumentException (`shouldThrow`).
  </behavior>
  <action>
RED first. Write `SuppressAnnotationTest.kt` and `CompilerSuppressionArchitectureTest.kt` with the tests from
`<behavior>`, and run `mise x -- ./gradlew :tooling:architecture:test :tooling:architecture:architectureTest --console=plain`.
It fails because `SuppressAnnotation` and the classifier do not exist. Record that RED output for the SUMMARY and commit
`test(quick-261127-vvk): add failing tests for compiler-diagnostic suppressions`. Then GREEN.

1. `SuppressAnnotation.kt` (src/main). Write the data class and the `findIn` companion function from `<interfaces>`,
   with KDoc on the class, on every property and on `findIn`. `findIn` masks the source with `KotlinCodeView.of` and
   finds each annotation in the masked text with the regular expression that `SuppressReasonArchitectureTest` uses today
   (`@`, an optional lower-case use-site target with a colon, an optional `kotlin.` qualifier, then `Suppress` and a word
   boundary). Comments and strings therefore never match, and `SuppressWarnings` does not match either. Move the span
   logic of the reason rule unchanged: skip whitespace after the name; when the next character is an opening
   parenthesis, walk to its matching closing parenthesis by depth, or to the end of the text if it never closes;
   otherwise `end` is the last character of the name. Read the ids from the masked argument span. Match, without
   overlap, either three quotes, non-quote characters and three quotes, or one quote, non-quote characters and one
   quote; this works because the view keeps only the delimiters of a literal. Each id is the source text between the
   delimiters of one match. `line` is one more than the number of line breaks before `start`. Keep the function small
   enough for detekt's complexity rules, using private helpers as needed.
2. `ArchitectureScopes.kt`. Add `kotlinSources(): KoScope = Konsist.scopeFromProject()` with KDoc stating what it holds
   and what it skips: every `.kt` below a module `src` directory of backend, tooling and build-logic, including all test
   suites and functionalTest. Konsist skips hidden directories (the vendored spike sources under `.claude/skills` and
   `.planning/spikes`, which are not project code, and the agent worktrees under `.claude/worktrees`), `node_modules`
   and build output. Also add `relativePath(path: String): String`, which relativises against `repositoryRoot` and uses
   `/` separators (`invariantSeparatorsPathString`), with KDoc.
3. `CompilerSuppressionArchitectureTest.kt` (src/architectureTest). Give the class a KDoc that states the rule and why
   it exists: quick task 261127-va6 showed that Qodana, the compiler and detekt never report a stale compiler-diagnostic
   suppression, so the project forbids them. The KDoc also covers which ids count and why, with the K2 facts from
   `<context>` (upper-casing with the catch-all keys kept, literal arguments only, the four single-word names read from
   Kotlin 2.4.21), the scope, and how to add an allowlist entry. Inside the class:
   - a private nested `data class AllowedCompilerSuppression(path, id, reason)` whose `init` requires a non-blank
     reason. `path` is repository-relative with `/` separators and the id is matched as written. The companion holds
     `ALLOWED: List<AllowedCompilerSuppression> = emptyList()`, with a KDoc saying that an entry is the exception for one
     suppression in one file and must state why the diagnostic cannot be fixed;
   - a companion function `isCompilerDiagnosticId(id: String): Boolean` over the trimmed id: true for snake case in any
     letter case (letters and digits joined by one or more underscores, nothing else), for a single all-capitals word of
     two or more characters other than `ALL`, for a single word whose upper-case form is `DEPRECATION`, `REDECLARATION`,
     `SYNTAX` or `UNSUPPORTED`, and for exactly `warnings`, `infos` or `errors`. Name these constants in the companion
     with KDoc on their provenance;
   - a private `violationsIn(path: String, source: String, allowed: List<AllowedCompilerSuppression> = ALLOWED): List<String>`.
     For every id of every `SuppressAnnotation.findIn(source)` that is a compiler id and not admitted by an entry with
     the same path and id, it returns `"$path:${annotation.line}: @Suppress(\"$id\") suppresses a Kotlin compiler diagnostic; fix the code, or allow it with a reason in CompilerSuppressionArchitectureTest.ALLOWED"`;
   - the scope-wide test `no Kotlin source suppresses a compiler diagnostic`:
     `ArchitectureScopes.kotlinSources().files.assertTrue(strict = true) { file -> ... }` with `addFailureReason` per
     violation, and the path given as `ArchitectureScopes.relativePath(file.path)`;
   - `every allowlist entry names a suppression that still exists`: collect the compiler suppressions of all
     `kotlinSources()` files with an empty allowlist, then assert with kotest that no `ALLOWED` entry is missing among
     them (`shouldBeEmpty`, not Konsist, because the list is empty today);
   - the fixture tests from `<behavior>`.
4. `courses.architecture-tests.gradle.kts`. In the existing tree, remove the three `.kt` include patterns (the backend
   source pattern, the tooling source pattern and the functional-test source pattern) and rename its property to
   `scannedDataFiles`. Add a second `inputs.files(fileTree(rootDirectory) { ... })` with property `scannedKotlinFiles`
   and `PathSensitivity.RELATIVE`. It includes `**/src/**/*.kt` and excludes `**/.*/**`, `**/build/**` and
   `**/node_modules/**`, so it skips the same directories as Konsist's project scan and never fingerprints the
   agent-worktree copies under `.claude/`. Rewrite the comment above the inputs to match: one tree for the Kotlin files
   that the rules scan, the other for the data files.

Run spotless with `mise x -- ./gradlew spotlessApply` if `spotlessCheck` fails. Commit
`feat(quick-261127-vvk): forbid suppressions of Kotlin compiler diagnostics`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew spotlessCheck :tooling:architecture:check --console=plain && grep -qE 'tests="[0-9]+" skipped="0" failures="0" errors="0"' tooling/architecture/build/test-results/test/TEST-io.github.aanbrn.courses.architecture.SuppressAnnotationTest.xml && grep -qE 'tests="[0-9]+" skipped="0" failures="0" errors="0"' tooling/architecture/build/test-results/architectureTest/TEST-io.github.aanbrn.courses.architecture.CompilerSuppressionArchitectureTest.xml && grep -qF '<testcase name="a suppression of a compiler diagnostic is reported with its path, line and id()"' tooling/architecture/build/test-results/architectureTest/TEST-io.github.aanbrn.courses.architecture.CompilerSuppressionArchitectureTest.xml && grep -qF '<testcase name="no Kotlin source suppresses a compiler diagnostic()"' tooling/architecture/build/test-results/architectureTest/TEST-io.github.aanbrn.courses.architecture.CompilerSuppressionArchitectureTest.xml && test "$(grep -c '"\*\*/src/\*\*/\*.kt"' build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts)" -eq 1 && test "$(grep -c 'build-logic/src/functionalTest/\*\*/\*.kt' build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts)" -eq 0 && echo TASK1-OK # gates in order: SuppressAnnotationTest XML [HEAD=absent EXPECT==present @795ad9d]; CompilerSuppressionArchitectureTest XML [HEAD=absent EXPECT==present @795ad9d]; "**/src/**/*.kt" count [HEAD=0 EXPECT==1 @795ad9d]; functional-test source pattern count [HEAD=1 EXPECT==0 @795ad9d]</automated>
  </verify>
  <done>The parser, the classifier, the allowlist and the rule over every Kotlin source exist. All new unit and fixture tests pass and the rule is green on HEAD. A suppression such as `@Suppress("UNCHECKED_CAST")` in a fixture yields exactly one violation that names the path, the line and the id. The Kotlin sources are declared as task inputs through `scannedKotlinFiles`. The RED run and two commits (test, then feat) are recorded.</done>
</task>

<task type="auto">
  <name>Task 2: Extend the rule to Kotlin scripts and prove the scope and input wiring end to end</name>
  <files>tooling/architecture/src/main/kotlin/io/github/aanbrn/courses/architecture/ArchitectureScopes.kt, tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CompilerSuppressionArchitectureTest.kt, tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ScopeSanityArchitectureTest.kt, build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts</files>
  <action>
1. `ArchitectureScopes.kt`. Add `kotlinScripts(): List<Path>`. It walks `repositoryRoot` with
   `File.walkTopDown().onEnter { ... }` and never enters a directory below the root whose name starts with `.`, equals
   `build` or equals `node_modules`. It returns the files whose name ends with `.kts` as sorted paths. Its KDoc says why
   the walk exists: Konsist collects only `.kt` files, so build scripts, settings scripts, precompiled script plugins and
   init scripts need it. It also says which directories it skips and why (vendored spike sources, agent worktrees,
   build output including the generated Kotlin DSL accessors), and that `courses.architecture-tests` declares the same
   files as task inputs.
2. `CompilerSuppressionArchitectureTest.kt`. Add `no Kotlin script suppresses a compiler diagnostic`. It reads each
   path of `kotlinScripts()` as text, applies `violationsIn` with the repository-relative path, asserts
   `withClue("no Kotlin script was found") { scripts.shouldNotBeEmpty() }`, and asserts that the collected violations
   are empty (kotest `shouldBeEmpty`, which prints them). Extend `every allowlist entry names a suppression that still exists` to
   collect over the sources and the scripts. Update the class KDoc to name both scopes.
3. `ScopeSanityArchitectureTest.kt`. Add two tests, both on repository-relative paths:
   - `the Kotlin source scope holds backend, tooling and build-logic sources and nothing below a hidden directory`:
     `kotlinSources()` holds a path starting with `backend/`, one with `tooling/`, one with `build-logic/src/main/`
     and one with `build-logic/src/functionalTest/`, and no path has a segment that starts with `.`;
   - `the Kotlin script list holds the root, module, build-logic and CI scripts and nothing below a hidden or build directory`:
     `kotlinScripts()` contains `build.gradle.kts`, `settings.gradle.kts`, `build-logic/settings.gradle.kts`,
     `build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts`, `tooling/architecture/build.gradle.kts` and
     `scripts/ci/maven-central-mirror.init.gradle.kts`, and no path has a segment that starts with `.` or equals
     `build`.
   Use `withClue` messages that name what is missing, as the existing sanity tests do.
4. `courses.architecture-tests.gradle.kts`. Add `**/*.kts` to the includes of `scannedKotlinFiles` and remove the
   backend build-script pattern from `scannedDataFiles`, because the new include covers it. Update the comment.
5. End-to-end probe. It proves the scopes and the input declaration, not just the logic. Run the commands of the
   verify chain. A temporary `build-logic/src/probe/kotlin/CompilerSuppressionProbe.kt` (a `.kt` below a `src` directory
   that no source set compiles) holds `@Suppress("UNUSED_PARAMETER")`. A temporary
   `tooling/architecture/compiler-suppression-probe.gradle.kts` (a script that no build applies) holds
   `@Suppress("unchecked_cast")`. With both in place the `architectureTest` task must run again rather than come from the
   cache, and must fail, and its JUnit XML must name both paths. Delete both probes whatever happens, and the task must be
   green again. Then run `git status --porcelain` on its own (worktree sandbox rule): it must print nothing. Record in
   the SUMMARY the two failure lines from the XML and whether the third run was executed or came from the cache.
6. Commit `feat(quick-261127-vvk): extend the compiler-suppression rule to Kotlin scripts`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew spotlessCheck :tooling:architecture:check :build-logic:detektMain --console=plain && grep -qF '<testcase name="no Kotlin script suppresses a compiler diagnostic()"' tooling/architecture/build/test-results/architectureTest/TEST-io.github.aanbrn.courses.architecture.CompilerSuppressionArchitectureTest.xml && grep -qE 'tests="[0-9]+" skipped="0" failures="0" errors="0"' tooling/architecture/build/test-results/architectureTest/TEST-io.github.aanbrn.courses.architecture.ScopeSanityArchitectureTest.xml && test "$(grep -c '"\*\*/\*.kts"' build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts)" -eq 1 && test "$(grep -c 'backend/\*\*/build.gradle.kts' build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts)" -eq 0 && mkdir -p build-logic/src/probe/kotlin && printf '// SPDX-License-Identifier: MIT\n@Suppress("UNUSED_PARAMETER") // Probe: a compiler suppression in build-logic.\nfun compilerSuppressionProbe(value: Int) = Unit\n' > build-logic/src/probe/kotlin/CompilerSuppressionProbe.kt && printf '// SPDX-License-Identifier: MIT\n@Suppress("unchecked_cast") // Probe: a compiler suppression in a script.\nval compilerSuppressionProbe = 0\n' > tooling/architecture/compiler-suppression-probe.gradle.kts && ! mise x -- ./gradlew :tooling:architecture:architectureTest --console=plain && grep -q 'build-logic/src/probe/kotlin/CompilerSuppressionProbe.kt:2' tooling/architecture/build/test-results/architectureTest/TEST-io.github.aanbrn.courses.architecture.CompilerSuppressionArchitectureTest.xml && grep -q 'tooling/architecture/compiler-suppression-probe.gradle.kts:2' tooling/architecture/build/test-results/architectureTest/TEST-io.github.aanbrn.courses.architecture.CompilerSuppressionArchitectureTest.xml && rm -r build-logic/src/probe tooling/architecture/compiler-suppression-probe.gradle.kts && mise x -- ./gradlew :tooling:architecture:architectureTest :build-logic:functionalTest --tests '*TestSuitesFunctionalTest*' --console=plain && echo TASK2-OK # gates in order: script testcase in XML [HEAD=absent EXPECT==present @795ad9d]; "**/*.kts" count [HEAD=0 EXPECT==1 @795ad9d]; backend build-script pattern count [HEAD=1 EXPECT==0 @795ad9d]; probe lines in XML during the probe run [HEAD=absent EXPECT==present @795ad9d]; on any failure delete both probe paths before retrying</automated>
  </verify>
  <done>Every `.kts` script of the repository is scanned and declared as a task input. The scope sanity tests pin both new scopes, including that nothing below a hidden directory is scanned. The probe run showed that a compiler suppression in a build-logic source and in a script fails the gate and is not served from the cache, and the tree is clean afterwards. `TestSuitesFunctionalTest` passes with the edited plugin. One feat commit.</done>
</task>

<task type="auto">
  <name>Task 3: Put SuppressReasonArchitectureTest on the shared parser, document the policy, and pass every gate on the committed HEAD</name>
  <files>tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt, docs/tooling.md</files>
  <precondition>Docker is reachable for Qodana: `docker info` exits 0 (colima running).</precondition>
  <action>
1. `SuppressReasonArchitectureTest.kt`. Replace the private annotation search with `SuppressAnnotation.findIn(source)`:
   the reason check takes `annotation.start` and `annotation.end` where it used the regex match start and the computed
   closing offset. Delete the private regex companion constant and the private function that finds the closing
   parenthesis, because they now live in `SuppressAnnotation`. Keep the `Lines` helper, the masked view it needs, the
   failure message and the scope (backend plus tooling) unchanged, so the rule behaves exactly as before. Update the KDoc
   only where it refers to the moved logic.
   Probe the refactor; this rule has no fixture tests of its own. Create a temporary
   `tooling/architecture/src/probe/kotlin/SuppressReasonProbe.kt` with an SPDX line, a blank line, an unexplained
   `@Suppress("MagicNumber")` on line 3 before `val first = 1`, and below it the multi-line shape of
   DecisionCaptureEngine.kt:294, with its reason on the closing line, before `val second = 2`. Run
   `:tooling:architecture:architectureTest`: it must fail, and the JUnit XML of SuppressReasonArchitectureTest must name
   `SuppressReasonProbe.kt:3` and no other line of the probe. Delete the probe and rerun until green. The verify chain
   does this.
   Commit `refactor(quick-261127-vvk): share the Suppress annotation parser with the reason rule`.
2. `docs/tooling.md`, Qodana section, the bullet that begins "The policy is to fix a finding". Keep the first two
   sentences (the policy and Qodana's `RedundantSuppression` on IntelliJ ids). Replace the rest with this content, in the
   page's style (plain sentences, no "e.g.", Vale-clean):
   - a suppression of a Kotlin compiler diagnostic (`UNCHECKED_CAST`, `UNUSED_PARAMETER`) is not allowed;
   - why: no gate reports one that has gone stale, since Qodana, the compiler and detekt all stay silent (quick task
     261127-va6);
   - `CompilerSuppressionArchitectureTest` fails `check` on any `@Suppress` or `@file:Suppress` whose id names a compiler
     diagnostic, in every Kotlin source and script of the repository, in any spelling the compiler matches (any letter
     case, and the catch-all keys `warnings`, `infos` and `errors`);
   - a real exception goes into the rule's allowlist with a reason;
   - no gate reports a stale suppression of a detekt rule id (`TooGenericExceptionCaught`) either, so remove a
     suppression in the change that makes it unnecessary.
   Keep the bullet's line width consistent with its neighbours.
   Commit `docs(quick-261127-vvk): document the ban on compiler-diagnostic suppressions`.
3. Run the verify chain after both commits. Qodana analyses the committed HEAD, so it must come last. If Qodana reports
   a result in a touched file, fix it in place without a suppression, a `noinspection` comment or a profile change,
   commit it as `fix(quick-261127-vvk): ...`, and rerun the chain.
  </action>
  <verify>
    <automated>test "$(grep -c 'closingOffset' tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt)" -eq 0 && test "$(grep -c 'SuppressAnnotation.findIn' tooling/architecture/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SuppressReasonArchitectureTest.kt)" -ge 1 && test "$(sed -n '/^## Qodana/,/^## Prose and spelling/p' docs/tooling.md | grep -c 'CompilerSuppressionArchitectureTest')" -ge 1 && mkdir -p tooling/architecture/src/probe/kotlin && printf '// SPDX-License-Identifier: MIT\n\n@Suppress("MagicNumber")\nval first = 1\n\n@Suppress(\n    "MagicNumber",\n) // Probe: a multi-line annotation with its reason on the closing line.\nval second = 2\n' > tooling/architecture/src/probe/kotlin/SuppressReasonProbe.kt && ! mise x -- ./gradlew :tooling:architecture:architectureTest --console=plain && test "$(grep -oE 'SuppressReasonProbe\.kt:[0-9]+' tooling/architecture/build/test-results/architectureTest/TEST-io.github.aanbrn.courses.architecture.SuppressReasonArchitectureTest.xml | sort -u)" = "SuppressReasonProbe.kt:3" && rm -r tooling/architecture/src/probe && mise x -- ./gradlew spotlessCheck :tooling:architecture:check --console=plain && mise x -- vale --no-global --config .vale.ini docs/tooling.md && mise x -- typos --isolated --config _typos.toml --force-exclude docs/tooling.md tooling/architecture build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- bash scripts/qodana.sh && test "$(jq '.runs[0].results | length' "$HOME/.cache/axon5-dcb-courses/qodana/results/qodana.sarif.json")" -eq 0 && echo TASK3-OK # gates in order: span-helper name count [HEAD=2 EXPECT==0 @795ad9d]; SuppressAnnotation.findIn count [HEAD=0 EXPECT>=1 @795ad9d]; rule name in the Qodana section [HEAD=0 EXPECT>=1 @795ad9d]; Qodana results [HEAD=absent EXPECT==0 UNPINNED]; on any failure delete tooling/architecture/src/probe before retrying</automated>
  </verify>
  <done>SuppressReasonArchitectureTest uses the shared parser, behaves as before (green on HEAD, and the probe is reported at line 3 only), and holds no copy of the span logic. The suppression-policy bullet states the ban, the reason, the enforcing rule and the allowlist. Every gate passes on the committed HEAD, Qodana included with zero results. There is a refactor commit, a docs commit, and any fix commits.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Contributor code to the `check` gate | Any change to a Kotlin source or script reaches `main` only through CI's `check`. This rule is the only gate that sees compiler-diagnostic suppressions. |
| Gradle build cache to CI result | The `architectureTest` result is cacheable. Its declared inputs decide whether an edit runs the rules again or replays an older green result. |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-vvk-01 | Tampering | A compiler-diagnostic suppression that hides a real or a future diagnostic (`@Suppress`, `@file:Suppress`, `@kotlin.Suppress`, any use-site target) | medium | mitigate | Task 1's rule over every `.kt` below a `src` directory and Task 2's rule over every `.kts`, with fixture tests and an end-to-end probe that prove a violation fails `check`. |
| T-vvk-02 | Tampering | Evading the classifier by spelling (`unchecked_cast`, `Deprecation`, `warnings`) | medium | mitigate | The classifier follows K2's own matching (upper-casing except `warnings`, `infos` and `errors`; single-word names from Kotlin 2.4.21). Task 1 pins every spelling in a fixture test. |
| T-vvk-03 | Tampering | A stale cached green `architectureTest` after an edit to a newly scanned file (build-logic sources, scripts) | medium | mitigate | `scannedKotlinFiles` declares `**/src/**/*.kt` and `**/*.kts` with the scopes' exclusions. The Task 2 probe shows the task runs again and fails when a build-logic source and a script change. |
| T-vvk-04 | Elevation of Privilege | The allowlist as a blanket bypass | low | mitigate | An entry admits one path and id only, needs a non-blank reason, and fails the rule once stale. Every entry appears in the reviewed diff. Like every architecture test, the file is outside the governed boundary (`governance/governed-paths.txt`), which is the accepted residual for test code. |
| T-vvk-05 | Denial of Service | The script walk or the input fingerprinting traversing `.claude/worktrees` copies or `node_modules` | low | mitigate | The walk does not enter hidden, `build` or `node_modules` directories, the input tree excludes the same, and the Task 2 sanity test asserts that no scanned path is below a hidden or build directory. |
| T-vvk-06 | Repudiation | A false failure from vendored spike sources that are not project code | low | mitigate | Hidden-directory exclusion in Konsist and in the walk, pinned by the scope sanity tests. The rule is green at HEAD although the spikes hold compiler suppressions. |
| T-vvk-SC | Tampering | npm/pip/cargo installs | high | accept | The plan installs no package and changes no dependency. Konsist, Kotest and the tools are already pinned in the catalog and `mise.toml`, so the package-legitimacy gate has nothing to audit. |
</threat_model>

<verification>
- The automated chains of Tasks 1, 2 and 3 each print their `TASKn-OK` marker. Task 3 runs last, on the final committed
  HEAD.
- `git log --format=%s` of the executor branch shows, in order: `test(quick-261127-vvk): ...`,
  `feat(quick-261127-vvk): forbid ...`, `feat(quick-261127-vvk): extend ...`, `refactor(quick-261127-vvk): ...`,
  `docs(quick-261127-vvk): ...`, then any fix commits. Run it as a separate command (worktree sandbox rule).
- `git diff --stat` against the plan's base commit lists only the eight files in `files_modified`.
- `git status --porcelain` prints nothing: no probe file is left behind.
</verification>

<success_criteria>
- A Kotlin compiler-diagnostic suppression anywhere in the project's Kotlin sources or scripts fails `check`, in every
  spelling the compiler matches. IntelliJ, detekt and ktlint ids are untouched, and so are the vendored spike sources.
- The rule's failure is proven by fixture tests and by an end-to-end probe through Gradle, including the build-cache
  input wiring.
- The allowlist exists, is empty, needs a reason per entry, and cannot go stale silently.
- One `@Suppress` parser serves both suppression rules.
- `docs/tooling.md` states the ban, its reason, the enforcing rule and the exception path.
- Every gate passes, including Qodana with zero results and no suppression.
</success_criteria>

<output>
Create `.planning/quick/261127-vvk-forbid-suppressions-of-kotlin-compiler-d/261127-vvk-SUMMARY.md`. Record:

- the RED output of Task 1 and the final test counts of SuppressAnnotationTest, CompilerSuppressionArchitectureTest
  and ScopeSanityArchitectureTest;
- the number of files in `kotlinSources()` and in `kotlinScripts()` at the final HEAD;
- the two probe failure lines of Task 2, and whether the third run was executed or came from the cache;
- the SuppressReason probe line of Task 3;
- the Qodana result count of the final HEAD;
- every commit hash.

Observations outside this plan, for the orchestrator to raise with the author (none of them is acted on here):
- `SuppressReasonArchitectureTest` covers only backend and tooling. Several build-logic and script suppressions have no
  reason comment of their own, and in `build-logic/settings.gradle.kts` the line above `@Suppress("UnstableApiUsage")`
  is the SPDX header, which the rule would accept as a reason if it scanned that file.
- The `architectureTest` paragraph of `docs/tooling.md` lists only five of its rule classes.
- A stale detekt-id suppression is still reported by no gate (the other follow-up of 261127-va6).
</output>
