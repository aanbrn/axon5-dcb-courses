---
created: 2026-12-20T12:00:00.000Z
title: Replace the hand-written Kotlin lexers with the Kotlin compiler front end
area: tooling
severity: major
files:
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/KotlinCodeView.kt:23
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/SuppressAnnotation.kt:30
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/SuppressAnnotation.kt:37
  - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/SuppressAnnotation.kt:44
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektSuppressionSites.kt:22
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektSuppressionSites.kt:210
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektSuppressionSites.kt:216
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektSuppressionSites.kt:222
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektSuppressionSites.kt:278
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektSuppressionSites.kt:304
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt:80
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt:281
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/SuppressReasonArchitectureTest.kt
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ContainerImageArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt
  - gradle/libs.versions.toml:2
completed: 2026-12-25
status: completed
---

## Problem

The repository has two copies of a hand-written Kotlin lexer and two copies of a regex parser of `@Suppress`, and the
parsers are blind to two annotation forms. ADR-0029 audit T-64.

- The lexers: `object KotlinCodeView` (`tooling/code-rules`, `KotlinCodeView.kt:23`) and `internal object
  KotlinCodeMask` (`DetektSuppressionSites.kt:22`, about 190 lines). Each returns a same-length copy of a source in
  which comments and literal contents are blanked. The KDoc of `KotlinCodeMask` says the copy is forced, because
  build-logic is an included build and cannot depend on `:code-rules`. Each Kotlin syntax change (multi-dollar
  interpolation was one) must be ported by hand twice (question 2 of ADR-0029).
- The parsers: `SuppressAnnotation.findIn` (`SuppressAnnotation.kt:30`, `:37`, `:44`) and `SuppressionSites.findIn`
  (`DetektSuppressionSites.kt:210`, `:216`, `:222`) use the same regex
  `@(?:[a-z]+:)?(?<name>kotlin\.Suppress|java\.lang\.SuppressWarnings|SuppressWarnings|Suppress)\b` over the mask.
- A blind spot: the array-annotation forms `@[Suppress("X")]` and `@file:[Suppress("X")]` are valid Kotlin and are
  missed by all four suppression checks that use these parsers: `CompilerSuppressionArchitectureTest`,
  `SuppressReasonArchitectureTest`, `BuildLogicDetektSuppressionArchitectureTest` and the stale-suppression variants of
  `checkStaleSuppressions` (`StaleSuppressionVariants`). A suppression written that way passes the ban and is never
  checked for staleness.
- A divergence from detekt: detekt (`dev/detekt/core/suppressors/Suppressions.kt` of detekt-core 2.0.0-alpha.8, the
  catalog's `detekt` key) honours a bare rule-set id such as `@Suppress("style")`, but `DetektRuleCatalogue.honours()`
  (`DetektSuppressionSites.kt:304`) and its architecture-test twin (`Catalogue`,
  `BuildLogicDetektSuppressionArchitectureTest.kt:281`) do not, so a stale `@Suppress("style")` never gets a variant and
  is never checked.
- One file, several types: `DetektSuppressionSites.kt` also holds `SuppressionSites` and `DetektRuleCatalogue` (`:210`,
  `:278`), so its name states one of three purposes (questions 1 and 4).

The other users of the masked text are `ContainerImageArchitectureTest` (call shapes in code only),
`GoldenFileArchitectureTest` (`X::class` references), `RuleCatalogue` (backticked function names) and
`RejectionCatalogue` (`RejectionCode("...")` literals and references in function bodies).

## Solution

The author decided on 2026-12-20: replace both hand-written lexers and both regex `@Suppress` parsers with the Kotlin
compiler front end (`org.jetbrains.kotlin:kotlin-compiler-embeddable`) at the catalog's `kotlin` version.

- Find suppressions through the compiler PSI (`KtAnnotationEntry`, with exact offsets of the annotation and of each
  literal's content), which also covers annotated expressions, local declarations, type annotations and `.kts`.
- Build the masked "code without comments and literals" view from `KotlinLexer` tokens, keeping its same-length
  contract, so the regex users of the mask (container images, golden files, catalogues) stay as they are; the comments
  that `SuppressReasonArchitectureTest` reads come from the same tokens.
- In `:code-rules` (and through it `:architecture-rules`) the jar is already on the runtime classpath at the catalog
  version through Konsist and the kotlin BOM of `:platform`; declare it explicitly instead of inheriting it.
- In build-logic, run the compiler in an isolated Gradle worker (Worker API `classLoaderIsolation` with a `@Classpath`
  input from a resolvable configuration), never on the plugin classpath. One thin adapter then exists in each build; it
  calls the compiler and is no second lexer.
- First step: a probe that the isolated worker works with the configuration cache and isolated projects, whether a
  `compileOnly` dependency on the compiler coexists with the `kotlin-dsl` compile classpath, and what the worker's
  start-up costs per module. If the probe fails, fall back to a small shared included build on `KotlinLexer` that both
  builds use.
- `KotlinCoreEnvironment` needs opt-ins in 2.5.0 (`CoreEnvironmentDeprecation`, `CompilerConfiguration.Internals`,
  `ExperimentalCompilerApi`); keep that set-up in one small helper per build, so a Kotlin upgrade breaks it visibly at
  compile time in the Renovate pull request.
- Align `DetektRuleCatalogue.honours()` and its architecture-test twin with detekt-core alpha.8 `Suppressions.kt` (the
  bare rule-set id), and move `DetektRuleCatalogue` into its own file.
- Konsist stays for the declaration scopes; `checkStaleSuppressions` and the compiler-suppression ban stay, because
  neither detekt nor the Kotlin compiler reports a stale suppression.

Mandatory test cases, in the unit tests of both adapters and as planted cases of the architecture suites and the
functional test of `checkStaleSuppressions`: `@[Suppress("X")]` and `@file:[Suppress("X")]` are found;
`@Suppress("style")` is honoured as detekt honours it; and the existing cases (multi-dollar templates, nested comments,
backticked names with an apostrophe, `@kotlin.Suppress(names = [...])`, expression annotations in `.kts`) keep their
results.

Depends on "Split the build-logic packages by concern". Verification: `./gradlew :code-rules:check
:architecture-rules:check :build-logic:check` and the root `check` with the configuration cache and isolated projects;
`./gradlew :architecture-rules:generateCatalogues` shows no diff; `scripts/qodana.sh`. Size L.

## Outcome

Done in quick task 261223-nj3. The Kotlin compiler front end at the catalog `kotlin` version is the only lexer and
suppression parser left: `:code-rules` builds its masked view from `KotlinLexer` tokens and reads suppressions from the
PSI, and build-logic does the latter in a classloader-isolated Gradle worker, parsing only sources that mention
`Suppress`. A forced run over all modules takes about 1.3 to 1.6 s against 1.0 to 1.2 s before, and one module stays at
about 0.7 s. All four checks now find the array forms, and a bare rule-set id is checked as detekt honours it. A one-off
comparison over 257 Kotlin sources and scripts gave no mask difference and the same 17 annotations from the old and the
new parser. build-logic has no unit-test suite, so the cases of its adapter live in
`StaleSuppressionCheckFunctionalTest`; the unit and `.kts` cases are in `SuppressAnnotationTest` of `:code-rules`.
