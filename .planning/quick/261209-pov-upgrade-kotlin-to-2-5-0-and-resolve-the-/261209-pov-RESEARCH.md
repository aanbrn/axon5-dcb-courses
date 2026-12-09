# Quick Task 261209-pov: Kotlin 2.4.21 to 2.5.0 and the 98 Qodana findings - Research

**Researched:** 2026-12-09
**Domain:** Kotlin 2.5.0 name-based destructuring migration, IntelliJ/Qodana inspections, toolchain compatibility
**Confidence:** HIGH (claims below were reproduced locally with kotlinc 2.5.0, ktfmt, detekt and read from the IntelliJ inspection sources)

## DECISIONS FOR THE AUTHOR (read first)

**No option below needs an experimental compiler flag, a suppression, a baseline or a Qodana profile change.** All three
inspections are satisfied by rewriting the 98 sites with syntax that is Stable in 2.5.0 and compiles without any flag
under `allWarningsAsErrors`. Rejected options, listed only so the author can veto the recommendation:

| Option | Needs author approval | Verdict |
|--------|----------------------|---------|
| Rewrite sites (recommended) | none | Use it |
| `-Xname-based-destructuring=name-mismatch` or `complete` | Experimental compiler flag | Not needed, do not add. The compiler flag only adds compiler-side duplicates of the same warning |
| `languageVersion = 2.4` in `courses.kotlin-library.gradle.kts` to keep the inspections gated off | Build change that defeats the upgrade | Reject |
| Disable the 3 inspections or raise `maxUnusedComponentsInDestructuring` in `.qodana/profiles/courses.xml` | Profile change (ADR-0018 deviation; governed path, `verify-touched-modules` forbids it) | Reject; for `DestructuringDeclaration` it would not even help `reportNonParameterCases` (see below) |
| `@Suppress` / baseline | Forbidden by the repository | Reject |

One non-obvious fact the author may not expect: the 68 `DestructuringDeclaration` findings are not a "new rule", they
are the same inspection that was already on, but it escalates from INFORMATION to WEAK WARNING for data classes once the
file's language version is 2.5 (details in section 2). The "recommended form" the IDE quick fix produces is the new
full name-based form `(val a, val b) = x`, which is Stable.

## Summary

Kotlin 2.5.0 (released 2026-12-02) makes the first stage of KEEP-0438 Stable: the explicit name-based form
`(val x, val y) = e` and the new position-based square-bracket syntax `[x, y]` / `val [x, y]` / `{ [x, y] -> }`, with the
parenthesised short form `val (x, y)` staying position-based (mode `only-syntax`, the default). The IDE inspections that
prepare users for the later flip (`name-mismatch` and `complete` modes, both still Experimental) switch on as soon as the
project's language version is 2.5, which is why Qodana 2026.3 reports 98 findings on code the 2.5.0 compiler accepts
without a single warning. All 98 are fixable by editing sources. The only edit outside source is the version bump of
PR #119 (3 files).

**Primary recommendation:** Supersede #119 by cherry-picking its 3-file version bump, then rewrite the 98 sites:
`[a, b]` for position-based types (Pair, Triple, List, Map.Entry with other names, `MatchResult.Destructured`), `(val a, val b)` for data classes
(lambda `it`-chains and `val x = ...single()` locals), and rename-or-full-form for data classes whose variable names
differ from the property names.

## Findings per question

### 1. Stability and defaults [CITED: kotlinlang.org/docs/whatsnew25.html, kotlinlang.org/docs/destructuring-declarations.html]

- "Name-based destructuring in `only-syntax` mode, which is now the default" is listed under Stable language features
  of 2.5.0. `val (x, y)` keeps position-based behaviour, `(val x, val y)` is name-based. Square brackets are the
  position-based syntax: `[val name, val age] = person`, `val [a, b] = pair`, `{ [key, value] -> ... }`.
- The `-Xname-based-destructuring` flag has three values: `only-syntax` (default), `name-mismatch` and `complete`. The docs
  state "The `name-mismatch` and `complete` modes are Experimental". Nothing needs the flag.
- The Kotlin 2.5 compatibility guide has no destructuring item and no new default warning that touches destructuring
  [CITED: kotlinlang.org/docs/compatibility-guide-25.html].
- [VERIFIED: local run, kotlinc-jvm 2.5.0 on JDK 25] A file with `val [a, b] = pair`, `val [a, b, c] = regex.destructured`,
  `(val x, val y) = dataClass`, `(val id = x, val n = y) = dataClass`, `{ [k, v] -> }` on Map and on Pair lists,
  `{ (val a, val b) -> }` on a data class, `for ((val a, val b) in list)`, `for ([x, y] in list)` and
  `(val slice = key, val models = value)` on `Map.Entry` compiled with `kotlinc T.kt -Werror` and no other option, and
  also with `-language-version 2.5`; the program ran. The only warnings seen came from my own test code (unused `map`
  result, the new unused-return-value checker that 2.5.0 enables by default in `check` mode). Repository code already
  passes that checker, because the build of #119 is green.
- [VERIFIED: local run] With `-Xname-based-destructuring=name-mismatch` the compiler emits "variable name 'c2' differs from
  accessed property name 'commandId' ... Use the full name-based destructuring syntax '(val c2 = commandId, ...)', the new
  positional destructuring syntax '[c2, ...]', or align the names". That is the same migration advice as the IDE
  inspection below, which confirms the rewrite targets.

### 2. Why the three inspections fire, and the exact satisfying rewrite

Source read this session: `JetBrains/intellij-community` master, `plugins/kotlin/code-insight/inspections-k2/src/org/jetbrains/kotlin/idea/codeInsight/inspections/`
(`DestructuringDeclarationInspection.kt`, `declarations/DestructingShortFormNameMismatchInspection.kt`,
`declarations/CustomComponentDestructuringMigrationInspection.kt`, registration in `resources/intellij.kotlin.codeInsight.inspections.xml`).
Master may differ in detail from the 2026.3 release that the pinned image ships, but it matches the observed SARIF.
Inspectopedia pages for both migration inspections say "Bundled with IntelliJ IDEA 2026.3 and Qodana for JVM 2026.3"
[CITED: jetbrains.com/help/inspectopedia/DestructingShortFormNameMismatch.html, .../CustomComponentDestructuringMigration.html].

Gate (shared by all): the file's language version supports `LanguageFeature.NameBasedDestructuring`, which is true for
languageVersion 2.5 (our default, since `courses.kotlin-library.gradle.kts` sets no `languageVersion`) and false for 2.4.
That is the whole reason main (2.4.21) reports none.

| Inspection | Count | Level | Fires when | Rewrite that satisfies it |
|-----------|-------|-------|------------|---------------------------|
| `CustomComponentDestructuringMigration` | 7 | WEAK WARNING | `val (..)` / `{ (..) -> }` short form with parentheses where a `componentN` is not a data-class primary property: non-data types, or more entries than primary parameters. `Map.Entry` is exempt only when the names are exactly `key`, `value` | Square brackets: `[a, b]`. For `Map.Entry` the alternative is naming the entries `key` and `value` or full form `(val a = key, val b = value)`. For `MatchResult.Destructured` (Requirements.kt:89) square brackets are the only form |
| `DestructingShortFormNameMismatch` | 23 | WARNING | short form parentheses, variable names differ from the primary-constructor names in order. Types `Pair`, `Triple`, `IndexedValue` get the "prefer positional" branch; every other data class gets the "rename" branch. `_` entries are ignored | `Pair`/`Triple`/`IndexedValue`: square brackets (quick fix "Convert to positional destructuring"). Own data classes: rename variables to the property names (quick fix) or use the full form with rename `(val a = prop, val b = prop2)` |
| `DestructuringDeclaration` | 68 | WEAK WARNING, normally INFORMATION | See below | Full name-based form, as the IDE quick fix generates it: `(val commandId, val attempt) = recorder.records.single()`, `{ (val code, val location) -> ... }` |

`DestructuringDeclaration` detail: for a data class and language 2.5 the inspection sets `useFullFormNameBasedDestructuring`,
which forces the warning level when the destructuring would introduce exactly two used components (`reportAsWarning &&
!atMostOneUsedComponent && !tooManyFullFormEntries`, with `tooManyFullFormEntries = used > maxUnusedComponentsInDestructuring`,
default 2). So it reports locals such as `val record = x.single()` or lambdas using `it.a` and `it.b` and nothing else.
On 2.4.21 the same sites were INFORMATION (`reportNonParameterCases` off) and Qodana hid them. Consequences:

- Using 1 property or 3 or more properties of the object never fires it, so there is no need to touch those sites.
- Turning on `reportNonParameterCases` in the profile would not change the result, because the new branch already
  warns.
- Do NOT answer the finding by adding a third accessed property or by other contortions. Rewrite to the full form.
- Full form entries only list the used components, in any order, and entries default to the property names. The
  quick fix keeps the variable name when it differs by adding a rename, `(val short = longProperty)`.

Would the recommended forms still trigger something? Checked in the same sources:

- `ConvertNameBasedDestructuringFullFormToShort` and `ConvertNameBasedDestructuringShortFormToFull`: level INFORMATION, and
  the first one is available only in `complete` mode. They do not appear in Qodana's warning set.
- `RedundantDestructuringRename` (WARNING): fires on `(val x = x)`; never write a rename to the same name.
- `RedundantDestructuringUnderscore` (WARNING): fires for `_` entries in the full form of a local declaration; in the full
  form omit unused entries instead of writing `_`. It skips lambda parameters and `for` loops, and skips square brackets.
- Brackets are skipped by all three inspections and by `RedundantDestructuringRename`.

Not destructuring at all is no way out of `DestructuringDeclaration`: the inspection fires precisely on code that
accesses two properties through a variable, so only the destructured form (or changing how many properties the code
uses) clears it. Not destructuring is a way out of the other two only trivially (they fire on existing destructuring),
and would replace idiomatic code with `.first` / `.second`, so it is not recommended.

### 3. Tooling parses the new syntax

| Tool | Result | Evidence |
|------|--------|----------|
| ktfmt 0.65 (catalog value; published as `org.jetbrains.kotlinx:ktfmt` since this release, Maven metadata of `com.facebook:ktfmt` still ends at 0.64) | Parses and formats `val [a, b] = pair`, `{ [k, v] -> }`, `{ [_, v] -> }`, `for ([x, y] in ..)`, `[val q, val r] = pair`, `(val a, val b) = x`, `{ (val a, val b) -> }`, `for ((val a, val b) in ..)`. Output was byte-identical to the input in `--kotlinlang-style`, so Spotless will neither fail nor reformat | [VERIFIED: ran ktfmt-0.65-with-dependencies.jar and 0.65.1 on a sample, `diff` empty]. Release notes of 0.65: "Support val/var keywords in destructuring entries (#637)". Issue Kotlin/ktfmt#704 (bracket destructuring crash) is closed; it reproduced on an older ktfmt resolved by Spotless |
| detekt 2.0.0-alpha.7 (parser: `kotlin-compiler` 2.4.10) | PSI parser accepts every form; the CLI run reported only an unrelated `MatchingDeclarationName` on my sample | [VERIFIED: ran detekt-cli-2.0.0-alpha.7-all.jar without type resolution]. Type-resolution runs (what the build uses) were not reproduced: [ASSUMED] they behave the same, because detekt does not report compiler diagnostics. The executor's `detekt*` tasks decide |
| Qodana `jetbrains/qodana-jvm-community:2026.3` (the pinned image) | Understands both forms. It produced exactly these inspection results and no syntax `Annotator` errors | [VERIFIED: SARIF of the #119 run]; reading `declaration.hasSquareBrackets()` early-returns in the inspection sources |
| Konsist 1.0.0-beta.1 (architecture suites parse our sources) | Declares `kotlin-compiler-embeddable` 2.4.21 at runtime, and the :platform BOM aligns Kotlin to 2.5.0. The 2.4.10 PSI parser used by detekt accepts the brackets, so [ASSUMED] Konsist does too | Run `architectureTest` in the touched modules |

### 4. Compatibility of the Kotlin-coupled entries with 2.5.0

[VERIFIED: `gh pr checks 119`] Every job of #119 passed except `Qodana` (and the aggregate `ci-success` that depends on it):
Build, Lint, Integration tests and coverage, Functional tests (build-logic), Doctor, Compose smoke test, Governance policy,
CodeQL, Gradle wrapper validation. So with `allWarningsAsErrors` the project compiles on 2.5.0 and Spotless, detekt, Kover,
Dokka, Konsist, MockK, Kotest assertions and kotlin-logging (as far as they are used) work on it.

Specifics from the compatibility guide [CITED: kotlinlang.org/docs/compatibility-guide-25.html, whatsnew25.html]:

- Kotlin 2.5.0 is "fully compatible with Gradle 8.14 through 9.8.1; newer Gradle versions may produce deprecation
  warnings". Our wrapper is Gradle 9.9.3 [VERIFIED: gradle/wrapper/gradle-wrapper.properties]. Green CI shows no break, but a Gradle deprecation message may appear. Not a compiler warning, so `allWarningsAsErrors` is unaffected.
- The compiler needs JDK 17+ at runtime; ours is JDK 25 [VERIFIED: `.java-version`].
- `-language-version 2.0` and `2.1` are now errors, 2.2 a warning. We set no `languageVersion`, so unaffected. The
  unused-return-value checker is enabled by default in check mode, which is a source of new warnings; the green build
  shows none exist.
- `kotlin("plugin.spring")` and `kotlin("jvm")` move together with `kotlin` in the catalog; `kotlin-bom`, `kotlin-stdlib`
  and the Gradle plugin entries all follow `version.ref = "kotlin"` [VERIFIED: gradle/libs.versions.toml lines 2, 42, 50, 58].
  The Spring Boot BOM manages its own Kotlin version; the catalog override already exists for 2.4.21.
- `axon-kotlin` built with 2.4.20 is read by the 2.5.0 compiler as an older-metadata library; this is the normal
  forward-compatible direction [ASSUMED from Kotlin's metadata policy; shown by the green `Build` and integration jobs].
- KSP and kapt are not used in this repository (CLAUDE.md: no kapt) [CITED: .claude/CLAUDE.md "Decision Precedence"].
- The three files of #119: `gradle/libs.versions.toml` (`kotlin = "2.5.0"`), `.planning/spikes/build.gradle.kts` and
  `.claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts` (both `kotlin("jvm")` and
  `kotlin("plugin.spring")` from `2.4.21` to `2.5.0`) [VERIFIED: `gh pr diff 119`]. The last two are `.claude/` and
  `.planning/` paths; check whether they are governed paths before editing them.

## Where the 98 sites are and how to treat each class

SARIF at `/private/tmp/claude-501/s/393441276428/scratchpad/q119/qodana.sarif.json`, rule counts [VERIFIED: parsed]:
`DestructuringDeclaration` 68, `DestructingShortFormNameMismatch` 23, `CustomComponentDestructuringMigration` 7.

| Class | Sites (file:line, from the SARIF) | Rewrite |
|-------|-----------------------------------|---------|
| `CustomComponentDestructuringMigration` (7) | `CatalogueArchitectureTest.kt:64` `(code, all)`; `SliceArchitectureTest.kt:68` `(_, files)` and `:77` `(slice, models)`; `GenerateCatalogues.kt:33` `(name, text)`; `Requirements.kt:89` `val (box, id, text) = match.destructured`; `CourseNameTest.kt:277` `(capital, lower)` and `:292` `(text, normalized)` | `[code, all]`, `[_, files]`, `[slice, models]`, `[name, text]`, `val [box, id, text] = match.destructured`, `[capital, lower]`, `[text, normalized]`. The `Map.Entry` lambdas (`mapValues`, `forEach` over a map) may instead be written `(val files = value)` style, but brackets keep the names |
| `DestructingShortFormNameMismatch` (23) | `RejectionCatalogue.kt` 98, 134, 249, 250, 259; `IdempotencyIntegrationTest.kt:185`; `NarrowBoundariesIntegrationTest.kt` 94, 104, 106; `SubscribeRaceIntegrationTest.kt` 158, 159; `EventTagsTest.kt:134`; `CommandOutcomesTest.kt` 48, 60; `CommandServiceFixture.kt:74`; `TypedId.kt:56`; `Version7UuidGeneratorTest.kt` 26, 77; `BuildLogicDetektSuppressionArchitectureTest.kt` 54, 64, 72, 241, 247 | Most are `Pair` (`quotedValues` returns `List<Pair<String, Int>>`, `drawnWithin` returns `Pair<UUID, LongRange>`, `buildLogicSources()` returns `List<Pair<String, String>>`, `partition`, `a to b`): square brackets. `TypedId.kt:56` destructures a data class `DecodedTypeId(val prefix: String, val uuid: UUID)`: the enclosing class already has a member `prefix` (`require(actualPrefix == prefix)`), so renaming the variable to `prefix` would shadow it; use the full form `(val actualPrefix = prefix, val uuid) = TypeId.decode(value)`. For any other site, decide by the type of the right-hand side: `Pair`/`Triple`/`IndexedValue` to brackets, an own data class to the property names |
| `DestructuringDeclaration` (68) | Spread over `architecture-rules`, `command-service`, `contracts/kernel`, `tooling/code-rules`; patterns: (a) `{ it.x ... it.y }` lambdas, (b) `val record = ....single()` locals using two properties, (c) `{ entry -> ... entry.a ... entry.b }` lambdas | (a) `{ (val code, val location) -> ... }`; (b) `(val commandId, val attempt) = recorder.records.single()`, (c) the same in the parameter. Use the IDE quick fix "Use full name-based destructuring declaration", or apply by hand. Do not add underscores, do not write `val x = x` |

Executor guidance: apply the quick fix by hand per file (Qodana's `--apply-fixes` is not part of `scripts/qodana.sh`), keep each rewrite on
the same lines so ktfmt output stays identical, and run `spotlessApply`. A rewrite can shadow an outer name or collide
with an existing local; the compiler (`allWarningsAsErrors`) and detekt catch most, and `ConvertToPositional` does not
rename anything.

## Don't Hand-Roll / Anti-patterns

- Do not suppress, baseline, disable the inspection or edit `qodana.yaml`, `.qodana/**` or `config/detekt/**`
  [CITED: .claude/skills/verify-touched-modules/SKILL.md lines 119-121].
- Do not enable `-Xname-based-destructuring=...`; it is Experimental and `complete` would flip `val (x, y)` to name-based
  semantics for the entire codebase.
- Do not convert Pair / Triple / list destructuring to the name-based form; they have no named properties to match.
- Do not rename a variable to the property name where that name is already visible in scope (`TypedId.kt`).

## Validation Architecture

The gate for this task is exactly the repository's own gate, not new tests.

| Step | Command (from `verify-touched-modules`) | Covers |
|------|------------------------------------------|--------|
| Per touched module | the module's `check` through `mise x -- ./gradlew ... --console=plain` (compile with `allWarningsAsErrors`, detekt per compilation, all test suites, architecture suite) | The rewritten sites still compile and the tests stay green |
| Formatting | `mise x -- ./gradlew spotlessCheck --console=plain`, fix with `spotlessApply` | ktfmt accepts brackets and full forms |
| Inspections | `scripts/qodana.sh` once, in the foreground (or the background pattern of the skill), problem count must be 0 | The 98 findings are gone and nothing new appeared |
| Build-logic | `build-logic` is edited only if the version bump needs it; the catalog is `gradle/libs.versions.toml` | Version bump |

Done when Qodana reports 0 problems, `spotlessCheck` is clean, and the touched modules' `check` (including detekt with type
resolution on every compilation, which this research could not reproduce) is `BUILD SUCCESSFUL`.

## Security Domain

No code path with input handling, authentication or cryptography is touched; this is a toolchain version bump and source rewrite.
ASVS categories: none applicable. Supply chain: the bump is a Renovate update that met the stability-days check
[VERIFIED: `gh pr checks 119`, `renovate/stability-days` pass]; no new dependency is added.

## Assumptions Log

| # | Claim | Section | Risk if Wrong |
|---|-------|---------|---------------|
| A1 | detekt with type resolution (2.0.0-alpha.7 on a 2.4.10 compiler) accepts bracket and full-form destructuring | 3 | `detekt*` task fails on the rewritten file; fallback is the full form for Pair sites too (not possible), so the executor must report |
| A2 | Konsist 1.0.0-beta.1 parses bracket destructuring in the sources it reads | 3 | An architecture test crashes while scanning; shows up in `architectureTest` |
| A3 | `axon-kotlin` 2.4.20 metadata is readable by the 2.5.0 compiler | 4 | None observed; green `Build` job in #119 makes this near-certain |
| A4 | Qodana 2026.3 (the pinned image) matches IntelliJ master for the three inspections | 2 | A finding class differs in detail; the SARIF count (98) and sites matched the master logic |
| A5 | The first-party quick fix for `Map.Entry` lambdas produces brackets in the pinned image | 2 | Only affects how the executor applies it by hand |

## Open Questions

1. **Does the author want `.planning/spikes/build.gradle.kts` and the skill's `sources/build.gradle.kts` bumped by this task?**
   - They are in #119. Recommendation: keep them in the same change so #119 can be closed as superseded.
2. **Should the final report list the sites rewritten per inspection and their types?**
   - Recommendation: yes, with the count per rule matching the SARIF (68 / 23 / 7).

## Sources

### Primary (HIGH)
- https://kotlinlang.org/docs/whatsnew25.html (stability, Gradle range, unused-return checker)
- https://kotlinlang.org/docs/destructuring-declarations.html (modes and flag values, bracket syntax, lambdas)
- https://kotlinlang.org/docs/compatibility-guide-25.html (no destructuring item, JVM/Gradle changes)
- https://github.com/Kotlin/KEEP/blob/main/proposals/KEEP-0438-name-based-destructuring.md (phases, parentheses vs brackets)
- https://github.com/JetBrains/intellij-community/tree/master/plugins/kotlin/code-insight/inspections-k2 (inspection sources read)
- https://www.jetbrains.com/help/inspectopedia/CustomComponentDestructuringMigration.html , .../DestructingShortFormNameMismatch.html , .../DestructuringDeclaration.html
- https://github.com/Kotlin/ktfmt/releases (v0.65, v0.65.1); issue Kotlin/ktfmt#704
- Local runs: kotlinc 2.5.0, ktfmt 0.65 and 0.65.1, detekt-cli 2.0.0-alpha.7 (scratchpad, nothing written to the repository)
- `gh pr view 119`, `gh pr diff 119`, `gh pr checks 119`; the SARIF; `gradle/libs.versions.toml`, `qodana.yaml`, `.qodana/profiles/courses.xml`

### Secondary (MEDIUM)
- Web search summary of the JetBrains blog "the road to name based destructuring" (blog page itself returned 403)

## Metadata

**Confidence breakdown:**
- Stability and flag defaults: HIGH (docs plus reproduction)
- Why inspections fire and the rewrite: HIGH (source read, matches SARIF counts and sample sites)
- Tooling (ktfmt/detekt/Konsist): HIGH for ktfmt, MEDIUM for detekt type resolution and Konsist
- Compatibility: HIGH (green CI of #119 plus the compatibility guide)

**Research date:** 2026-12-09
**Valid until:** 2026-12-23 (JetBrains may adjust these inspections in IDE 2026.3.x or 2026.4; the pinned image decides)
