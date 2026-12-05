---
last_mapped_commit: eff94c57e3a97c22c38c71ca396bbe7d315c776b
last_mapped_at: 2026-12-05
---
# Coding Conventions

**Analysis Date:** 2026-12-05

Every convention below is enforced by a check (compiler, Spotless, detekt, Konsist, a governance task or Qodana) or set by an ADR. The evidence follows each bullet.

## Naming Patterns

**Files:**
- Name a Kotlin file after its main declaration in PascalCase (`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Capacity.kt`); a file that groups related messages takes a plural name (`backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt`).
- Put one slice in one file `<Command>Slice.kt` under `command/slice/<lowercasecommand>/`, holding the decision model, its key type, an `EntityIdResolver` where the key is composite, and the handler (ADR-0026, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt`).
- Name a test class with the suffix of its suite and of no other suite: `*Test` in `src/test`, `*ComponentTest` in `src/componentTest`, `*IntegrationTest` in `src/integrationTest`, `*ArchitectureTest` in `src/architectureTest`, `*FunctionalTest` in build-logic `src/functionalTest` (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt`).
- Name golden event files `golden/events/<EventName>-v<version>.json`, one per event version (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt`).
- Name an Event Modeling page after the kebab-case of its command class: `docs/event-model/<kebab>.md` with `<kebab>.mmd`, `<kebab>-light.svg` and `<kebab>-dark.svg` (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt`).

**Packages:**
- Root package is `io.github.aanbrn.courses.<module>` (`contracts.kernel`, `command`, `serialization`, `testsupport`, `coderules`, `buildlogic`); test fixtures live in a `fixtures` sub-package (`backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/`).
- Gradle project names are flat (`:contracts-kernel`, `:command-service`, `:code-rules`) and mapped to nested directories in `settings.gradle.kts` (ADR-0009).

**Functions:**
- camelCase for production functions; backticked prose names only in test sources, never in production code (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt`).
- Name `@EventSourcingHandler` methods `on(event: X)` and the companion `@EventCriteriaBuilder` method `criteria(id)` (ADR-0026).

**Types:**
- A command result is a sealed interface `<Name>Result` with exactly one success `data object` and one `data class Rejected(override val code: RejectionCode) : ..., Rejection`; every `@Command` implements `StateChangingCommand<Result>`; the rejection-code table `object <Name>Rejection` lives in the file of its command (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CommandContractArchitectureTest.kt`).
- Rejection codes are unique, lower-case kebab-case strings (`RejectionCode("course-full")`) and never change meaning once released (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CatalogueArchitectureTest.kt`).
- Entity IDs are `@JvmInline value class <Entity>Id(override val uuid: UUID)` whose `toString()` is the canonical TypeID, with `parse`/`parseOrNull` (ADR-0007, `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Ids.kt`).
- Constants are `UPPER_SNAKE_CASE` (`const val MAX_COURSES_PER_STUDENT = 3` in `SubscribeStudentSlice.kt`).

## Code Style

**Formatting:**
- ktfmt in kotlinlang style via Spotless, 4-space indent, 120-column limit, for `*.kt` and `*.kts`; never ktlint (`build-logic/src/main/kotlin/courses.root.gradle.kts`, `.editorconfig`).
- Every Kotlin file starts with `// SPDX-License-Identifier: MIT`, applied by Spotless from `config/spotless/license-header.txt`.
- Spotless also formats JSON/YAML/Markdown (Prettier), TOML (taplo) and shell; `.editorconfig` is checked by `editorconfig-checker` in CI.
- Fix formatting with `./gradlew spotlessApply`; `spotlessCheck` gates every change (`.claude/skills/verify-touched-modules/SKILL.md`).

**Linting and compiler:**
- The compiler runs with `allWarningsAsErrors`, `-Xjsr305=strict` and `-Xjspecify-annotations=strict` (`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`).
- detekt 2 runs type-resolved on every compilation (main, test, testFixtures, every suite) with `buildUponDefaultConfig` and the shared overrides in `config/detekt/detekt.yml`; `MaxLineLength` 140 is only a backstop above the formatter.
- Qodana runs with zero tolerated problems (`qodana.yaml`, `scripts/qodana.sh`, ADR-0018).
- No baseline exists for any tool, and agents never add a suppression, a baseline, an exclude entry, a disabled test, a skipped task or a relaxed threshold (`.claude/skills/verify-touched-modules/SKILL.md` section 5).
- An existing `@Suppress` carries a `//` reason comment on its closing line or the line directly above (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/SuppressReasonArchitectureTest.kt`).
- No source or script suppresses a Kotlin compiler diagnostic (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt`).
- A detekt suppression that no longer silences a finding fails `checkStaleSuppressions` (`courses.kotlin-library.gradle.kts`).

## Import Organization

**Order:**
- One lexicographically sorted block of explicit imports, as ktfmt writes it (`io.github...`, `io.kotest...`, `java...`, `org...`); unused imports fail the build through `allWarningsAsErrors` and detekt.

**Module boundaries (enforced by Konsist):**
- Contracts production sources import no Spring, no Jackson runtime, and only the annotation packages of Axon and Jackson, declared `compileOnly` (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContractsArchitectureTest.kt`).
- A slice imports nothing from another slice and nothing from the cross-cutting packages `capture`, `retry` and `idempotency`; the command service imports no tooling package and the contracts import nothing of the command service (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt`).

**Path Aliases:**
- Not applicable (Kotlin/JVM). All dependency versions come from `gradle/libs.versions.toml` through the `:platform` module; the JDK version comes only from `.java-version` (`courses.kotlin-library.gradle.kts`).

## Domain and Messaging Patterns

- Every `@Event`, `@Command` and `@Query` declares `namespace`, `name` and `version` as named arguments; the namespace is `MessageNamespace.COURSES`, or `MessageNamespace.DIAGNOSTICS` in the events' `diagnostics` package (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/MessageArchitectureTest.kt`).
- Every `@EventTag` key references the `Tags` registry (`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Tags.kt`); only diagnostics events carry `Tags.DECISION` and they carry no other tag (`DiagnosticsIsolationArchitectureTest.kt`).
- Event properties use permissive types only (IDs, `String`, `Int`, `Long`, `Boolean`, their collections and nullable forms, classes of the events module), never validating kernel value types (`EventsPackageArchitectureTest.kt`).
- Every event class is listed in `EventCatalogue` and has a golden JSON file for each version (ADR-0023, `GoldenFileArchitectureTest.kt`).
- Each slice holds exactly one decision model, an `@EventSourced(idType = ...)` class whose only creator is a `@ForcedEntityCreator` constructor and whose whole consistency boundary is its companion `@EventCriteriaBuilder` method; a handler injects only its own slice's model (ADR-0026, `SliceArchitectureTest.kt`).
- Slices hold the business rule only; idempotency, decision capture and conflict retry are applied by interceptors and decorators registered in `CommandServiceConfigurationEnhancer.kt` (ADR-0021, ADR-0024, ADR-0020).
- UUIDs come only from the kernel `UuidGenerator` (UUIDv7), and `UuidGeneratorIdentifierFactory` is the only `IdentifierFactory` subclass (ADR-0025, `IdentifierArchitectureTest.kt`).

## Error Handling

**Patterns:**
- Validate input in value-type constructors with `require(...)` in `init`, so an invalid value cannot be constructed and decisions check business rules only (ADR-0022, `Capacity.kt`, `CourseName.kt`).
- Return business rejections as typed `Rejected(code)` results, never as exceptions; check rules in the declared order of the `<Name>Rejection` object so the first broken rule wins (`SubscribeStudentSlice.kt`, `SubscribeStudent.kt`).
- Report exhaustion of the conflict retry as the typed transient `CommandOverloadedException` / `CommandOverloaded`, kept apart from rejection codes (ADR-0024, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`).
- Throw the framework's own exception for framework contract violations (`EntityIdResolutionException` in an `EntityIdResolver`).

## Logging

**Framework:** Not detected. No logger is declared in the backend or tooling sources; decision outcomes are observed through decision records published as diagnostics events (ADR-0020, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/`).

## Comments

**When to Comment:**
- Explain why, citing the decision or requirement ID that governs the code (`D-16`, `SUBS-03`, `ADR-0026`), as in `SubscribeStudentSlice.kt`.
- Mark every workaround of a third-party defect with an `UPSTREAM: UP-NNNN` comment on its own line that names an existing record in `docs/upstream/` (ADR-0013, checked by `checkUpstreamRecords`).
- Explain every convention plugin block with a leading `//` paragraph (`build-logic/src/main/kotlin/courses.test-suites.gradle.kts`).

**KDoc:**
- Document every public class, function and property with KDoc in full sentences (detekt `UndocumentedPublic*`, `EndOfSentenceFormat`, `OutdatedDocumentation` in `config/detekt/detekt.yml`); test sources are exempt, `testFixtures` are not.
- Use `@property`, `@param`, `@return` and `@throws` tags (`Capacity.kt`, `SubscribeStudent.kt`); Dokka fails on warnings (`courses.kotlin-library.gradle.kts`).

## Function Design

**Size:** Keep a handler a single `when` expression over the decision model (`SubscribeStudentHandler.handle`); detekt complexity defaults apply.

**Parameters:** Use typed value classes (`CourseId`, `Capacity`) instead of raw `UUID`/`Int` in commands; use default arguments for optional collaborators (`CommandServiceFixture.create(recorder = ...)`).

**Return Values:** Prefer expression bodies for production functions that compute one value; mutable state of a decision model is `var ... private set`.

## Module Design

**Exports:** Contracts expose messages, value types and the `Tags`/`MetadataKeys` registries; services expose nothing to other modules.

**Test fixtures:** Java Test Fixtures hold only test helpers that tests of other modules consume; code any `main` needs lives in `main` with a plain project dependency, and a module whose only code is test fixtures is a design error (ADR-0010, `checkTestFixtures` in `courses.kotlin-library.gradle.kts`).

**Barrel Files:** Not applicable.

---

*Convention analysis: 2026-12-05*
