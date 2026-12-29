---
phase: quick-261229-knc
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts
  - build-logic/src/main/kotlin/courses.detekt.gradle.kts
  - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
  - build-logic/build.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt
  - tooling/doctor/build.gradle.kts
  - config/detekt/stale-suppression-variants.yml
  - governance/governed-paths.txt
  - .claude/settings.json
  - scripts/governance/test-check-pr.sh
  - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
  - docs/adr/0010-test-levels-as-jvm-test-suites.md
  - docs/adr/0012-dependency-licence-policy.md
  - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
  - docs/tooling.md
  - docs/upstream/0035-detekt-plugin-default-language-version.md
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/STACK.md
  - .planning/codebase/STRUCTURE.md
  - .planning/codebase/TESTING.md
  - .claude/CLAUDE.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/pending/2026-12-20-cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md
  - .planning/todos/pending/2026-12-20-give-the-list-of-mise-config-locations-one-owner.md
  - .planning/todos/completed/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md
  - .planning/todos/completed/2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md
files_deleted:
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
  - .planning/todos/pending/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md
  - .planning/todos/pending/2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md
autonomous: true
requirements: [INFRA-12, TEST-12, AIDEV-06]

estimate:
  tokens: 60000
  raw_tokens: 120000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Every Kotlin module gets its conventions from `courses.kotlin-jvm`, and the old plugin name is left only in records and in dated notes"
    - "The detekt wiring and the stale-suppression gate have one owner, `courses.detekt`, which `courses.kotlin-jvm` applies, and `checkTestFixtures` is wired in `courses.test-suites`"
    - "`check` runs every task that it ran before the change; the only added tasks are those of the test suites of `:doctor`"
    - "Any change of the region `DetektWiring`, a commented-out line included, in `build-logic/build.gradle.kts` alone or in `courses.detekt` alone fails a functional test; lines outside the region are not compared"
    - "An edit of any plugin that wires a required gate into a module needs the `governance-approved` label"
    - "ADR-0041, ADR-0010, ADR-0012, ADR-0035, the tooling page, UP-0035, the codebase map and the generated CLAUDE.md name the new plugins"
    - "The two todos of 2026-12-20 lie in `completed` with their outcome"
  artifacts:
    - path: "build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts"
      provides: "What makes a module a Kotlin JVM module: alignment, toolchain, compiler options, test forks, Dokka, and the two gate plugins it applies"
      contains: "id(\"courses.detekt\")"
    - path: "build-logic/src/main/kotlin/courses.detekt.gradle.kts"
      provides: "The detekt gates of a module and the original of the region DetektWiring"
      contains: "// region DetektWiring"
    - path: "build-logic/src/main/kotlin/courses.test-suites.gradle.kts"
      provides: "The test suites and the gate on test fixtures"
      contains: "checkTestFixtures"
    - path: "build-logic/build.gradle.kts"
      provides: "The guarded copy of the region DetektWiring"
      contains: "// region DetektWiring"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt"
      provides: "The test that compares both copies"
      contains: "build-logic's own detekt wiring is the convention's wiring"
    - path: "governance/governed-paths.txt"
      provides: "The entries of the three gate-wiring plugins"
      contains: "build-logic/src/main/kotlin/courses.detekt.gradle.kts"
    - path: "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
      provides: "The rule which module convention plugins are governed"
      contains: "`courses.detekt`"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts"
      to: "build-logic/src/main/kotlin/courses.detekt.gradle.kts"
      via: "the plugins block"
      pattern: "id\\(\"courses\\.detekt\"\\)"
    - from: "build-logic/src/main/kotlin/courses.test-suites.gradle.kts"
      to: "build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts"
      via: "the plugins block"
      pattern: "id\\(\"courses\\.kotlin-jvm\"\\)"
    - from: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt"
      to: "build-logic/src/main/kotlin/courses.detekt.gradle.kts"
      via: "the constant WIRING_SOURCE"
      pattern: "courses\\.detekt\\.gradle\\.kts"
    - from: "tooling/doctor/build.gradle.kts"
      to: "build-logic/src/main/kotlin/courses.test-suites.gradle.kts"
      via: "the plugins block, which keeps checkTestFixtures in :doctor"
      pattern: "id\\(\"courses\\.test-suites\"\\)"
    - from: ".claude/settings.json"
      to: "governance/governed-paths.txt"
      via: "one ask rule per entry, compared by checkClaudeGovernanceSettings"
      pattern: "courses\\.detekt\\.gradle\\.kts"
---

<objective>
The convention plugin that every Kotlin JVM module applies says so in its name, `courses.kotlin-jvm`, and each gate it
used to hold has one owner: `courses.detekt` for the detekt gates, `courses.test-suites` for the gate on test fixtures.
The region that build-logic copies from the detekt wiring can no longer change in one file alone.

Purpose: the old name says "library", but applications and tools apply the plugin too (question 4 of ADR-0029), and it
owned two gates that change for their own reasons (question 1). The copy in build-logic had no check (question 2). These
are the audit items T-66 and T-78. The author decided the names and the split on 2026-12-20.
Output: the three plugins, the guarded copy, the governed list with ADR-0041, the documents that name the plugins, and the
two closed todos.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.planning/todos/pending/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md
@.planning/todos/pending/2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md
@build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
@build-logic/build.gradle.kts
@docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/write-codebase-map/SKILL.md
</context>

<planning_decisions>

**The design was built and measured in a scratch clone of 6b1d05f8.** The reference blocks are that code.

| Question | Decision and reason |
|---|---|
| Which wiring does build-logic share with a module? | The extension `detekt {}`, the loop that puts the type-resolved tasks into `check` with the compiler-error gate, and the transfer of the type resolution to a second detekt task. They become one region, `DetektWiring`, identical in both files. The path of the rule set stands inside the region, so it is compared too; only the value `repositoryRoot`, declared before the region, differs. |
| Why not one script that both apply? | A script applied with `apply(from = ...)` does not see the classes of the plugins block of the script that applies it, so it would need a classpath of its own with a second detekt version. The comparison is the mechanism that the repository already has for the gate class. |
| Where does the comparison live? | In `QualityGatesFunctionalTest`, beside the comparison of the gate class. Both use one helper, which compares every line that is not blank, comments included. The old helper dropped each line that starts with a comment marker, so a line that `/*` and `*/` switch off in one copy, or code after `/* */`, compared equal. The two copies of the gate class have the same comments today and differ only in a blank line that ktfmt sets, so the stricter comparison needs no change of them. `textOutsideRegion` and its assertion go: the line that attaches the gate is inside the compared region now, and `a compiler error in detekt's analysis fails detekt` proves it for the convention. With two regions in the build script that helper would also cut the wrong lines. |
| What does the comparison not see? | A line outside the region that sets a value of detekt again. Both files are governed (Task 2), so such an edit asks the author and needs the label. The comments at both regions say it. |
| Why does `:doctor` change its plugin? | It is the one module that applies the old plugin directly. All others apply `courses.test-suites` or `courses.architecture-tests`. With `checkTestFixtures` in `courses.test-suites`, `:doctor` would lose that gate without any signal. It applies `courses.test-suites` instead, like `:contracts-queries`, which has no tests either. The cost is empty suites, whose tasks report NO-SOURCE. |
| Which plugins are governed? | `courses.kotlin-jvm`, `courses.detekt` and `courses.test-suites`; `courses.licences` already is. The task names `courses.detekt` because it carries a gate. `courses.test-suites` follows from the same driver of ADR-0041: the wiring of `checkTestFixtures` has been in a governed file so far, and a move must not take it out of the list. Cost: each later edit of `courses.test-suites` asks the author and needs the label; the file has changed in three commits so far. This entry is a decision of this plan, not of the author, so the SUMMARY and the pull request name it. |

**Measured in the scratch clone**

- `check --dry-run`: 576 distinct tasks before, 25 of them of `:build-logic`, and 599 after. Nothing was lost, and all 23 added tasks belong to `:doctor`.
- Each of the five planted differences of Task 1 failed its test, and the clean tree passed both tests. With the old
  filter of comment lines the three that use comment markers passed unnoticed.
- `:build-logic:check` without its functional-test lanes, `:doctor:check`, both architecture suites, `checkAdrs`,
  `checkUpstreamRecords`, `checkToolingInventory`, `checkClaudeGovernanceSettings`, `spotlessCheck` and the prose steps of
  the lint passed with the texts below. `test-check-pr.sh` gave 169 passed, 0 failed (168 before).
- Not run there: all functional-test lanes, the full build and Qodana.

**Owners of the rules this plan touches:** ADR-0035 the detekt gates, ADR-0010 the test levels and the rule on test
fixtures, ADR-0041 the scope of the governed list, ADR-0012 the licence check, ADR-0028 the generated CLAUDE.md,
ADR-0029 the review questions. No rule changes its owner; ADR-0041 states its rule for the new plugins.

**Review questions of ADR-0029, for each artifact**

| Artifact | Purpose (1, 4) | Rule at one owner (2) | Links (3) and place (5) |
|---|---|---|---|
| `courses.kotlin-jvm` | What makes a module a Kotlin JVM module | Holds no gate of its own besides the compiler's and Dokka's | Applies `courses.detekt` and `courses.licences`; neither names it back in code |
| `courses.detekt` | The detekt gates of a module | The original of the wiring; ADR-0035 owns the rules | Knows no other convention |
| `courses.test-suites` | The test levels and what they may consume | `checkTestFixtures` once, beside the suites that consume fixtures | Applies `courses.kotlin-jvm` |
| `build-logic/build.gradle.kts` | The build of the plugins | A copy, which a test compares with its original | Names the original |
| `governance/governed-paths.txt` | The list | Cites ADR-0041 for the gates of each plugin instead of repeating them | ADR-0041 names no path of the list |

**Texts that keep the old name, because they record what happened:** `.planning/STATE.md` (its list of pending todos is
the orchestrator's), `.planning/quick`, `.planning/quick-batches`, `.planning/phases`, completed todos, resolved debug
sessions, `.planning/v1-phase-02-MILESTONE-AUDIT.md`, `.planning/notes/2026-12-20-adr-0029-audit-decisions.md`, the work
plan except the done mark of E9, the dated notes in ADR-0035 and ADR-0041, and the measurement in UP-0017. ADR-0025 says
"the Kotlin library convention" in its reasoning of 2026-11-30; that stays too.

**Two lines that were wrong before this task and are corrected with it** (reported by the lane that splits ADR-0018,
both checked at 6b1d05f8). Keep each correction to its line:

- `build-logic/build.gradle.kts:47` sends the reader to ADR-0018 for "detekt is the gate for them". That decision stands
  in ADR-0035, section "Rules that repeat compiler warnings".
- `.planning/codebase/CONVENTIONS.md:88-89` lists `CourseName` as a regular class. `CourseName.kt:55-56` declares it a
  `@JvmInline value class`; `RejectionCode` is a regular class. Only line 89 changes, so the generated CLAUDE.md, which
  copies line 88, does not.

**Governed paths.** Each edit asks the author, and the pull request needs the label. Checked with the matcher of
`scripts/governance/governed-paths.sh` against the list at 6b1d05f8 and against the list of Block G:

| Task | Governed when the task edits them | Not governed at that moment |
|---|---|---|
| 1 | `courses.kotlin-library.gradle.kts` (its removal by the rename), `build-logic/build.gradle.kts`, `config/detekt/stale-suppression-variants.yml`, `tooling/doctor/build.gradle.kts` (the entry `tooling/doctor/**`) | `courses.kotlin-jvm.gradle.kts`, `courses.detekt.gradle.kts`, `courses.test-suites.gradle.kts`, which the list names only from Task 2 on; the functional tests |
| 2 | `governance/governed-paths.txt`, `.claude/settings.json`, `scripts/governance/test-check-pr.sh` | ADR-0041 |
| 3 | none | every file of the task |

After Task 2 any further edit of the three plugins, for example after a Qodana finding, asks the author as well.

Edit governed files with Edit or Write only. When a prompt is declined, stop and report; never work around it. A shell
write to one needs the explicit approval of the author. This plan holds one, the `git mv` of the plugin in Task 1, which
runs only with that approval; without it the task stops at a checkpoint before its first change. The front matter still
says `autonomous: true`, because with the approval in the dispatch prompt nothing else waits. `spotlessApply` is a shell
write too, so Task 1 uses `spotlessCheck` and corrects a governed file with Edit.

**Other lanes.** Do not touch the files of the formatting lane (`courses.formatting.gradle.kts`, `.editorconfig`,
`.prettierrc.yaml`, `.taplo.toml`, `lefthook.yml`, `_typos.toml`, `.vale.ini`, `scripts/lint.sh`,
`scripts/format-staged.sh`, `LineWidthFunctionalTest`) or of the ADR-0018 lane (ADR-0018, new ADR files,
`scripts/qodana.sh`, the skill `update-dependencies`). This plan needs none of them.

**GSD detectors:** schema push does not fire (no ORM file); API coverage does not fire (no external API); assumption
delta has no phase section in a quick task and was judged by hand (no identity and no data model changes); security
fires, so the threat model below covers the gates. Nothing is installed, so no package audit is needed.

**Source audit:** end states 1 and 2 are Task 1, 3 is Task 1, 4 is Tasks 2 and 3, 5 is Task 3. Nothing is left out.
</planning_decisions>

<reference_code>

**Block A. The region, identical in `courses.detekt.gradle.kts` and `build-logic/build.gradle.kts`**

```kotlin
// region DetektWiring
detekt {
    buildUponDefaultConfig.set(true)
    config.setFrom(repositoryRoot.file("config/detekt/detekt.yml"))
    source.setFrom()
}

kotlin.target.compilations.configureEach {
    val typeResolvedDetekt = tasks.named<Detekt>("detekt" + name.replaceFirstChar { it.uppercase() })
    tasks.named("check") { dependsOn(typeResolvedDetekt) }
    typeResolvedDetekt.configure { DetektCompilerErrorGate.attachTo(this) }
}

/** Gives this detekt task the type resolution of [typeResolved]: its classpath and its compiler options. */
fun Detekt.takeTypeResolutionFrom(typeResolved: Provider<Detekt>) {
    libraries.from(typeResolved.map { it.libraries })
    friendPaths.from(typeResolved.map { it.friendPaths })
    apiVersion.convention(typeResolved.flatMap { it.apiVersion })
    languageVersion.convention(typeResolved.flatMap { it.languageVersion })
    jvmTarget.convention(typeResolved.flatMap { it.jvmTarget })
    jdkHome.convention(typeResolved.flatMap { it.jdkHome })
    optIn.convention(typeResolved.flatMap { it.optIn })
    noJdk.convention(typeResolved.flatMap { it.noJdk })
    // `freeCompilerArgs` is @Incubating in detekt, and Qodana's UnstableApiUsage gate allows no suppression, so the
    // property is read and set by name.
    setProperty(
        "freeCompilerArgs",
        typeResolved.flatMap { task ->
            (task.property("freeCompilerArgs") as ListProperty<*>).map { arguments -> arguments.map { it.toString() } }
        },
    )
    multiPlatformEnabled.convention(typeResolved.flatMap { it.multiPlatformEnabled })
}

// endregion
```

**Block B. `courses.detekt.gradle.kts` before the region** (the licence line of the other plugins comes first)

```kotlin
import dev.detekt.gradle.Detekt
import io.github.aanbrn.courses.buildlogic.detekt.DetektCompilerErrorGate
import io.github.aanbrn.courses.buildlogic.detekt.StaleSuppressionCheck
import io.github.aanbrn.courses.buildlogic.detekt.StaleSuppressionVariants
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("dev.detekt")
}

// The detekt gates of a Kotlin module (ADR-0035): the analysis of every compilation with the one shared rule set, and
// the check that every suppression of a detekt rule still silences a finding.

val repositoryRoot: Directory = layout.settingsDirectory

// Strict analysis without a baseline; the overrides live in one shared file. detekt runs with type resolution on every
// Kotlin compilation of the module, and `check` depends on each of those tasks, so rules that need type information
// gate the build. The plain task, which the detekt plugin wires into `check` itself, gets no sources and reports
// NO-SOURCE, so nothing is analysed twice. A task whose analysis reports compiler errors fails too, through
// `DetektCompilerErrorGate`, because those errors silently weaken the rules that need type information.
//
// The task of a compilation is looked up by the plugin's naming (`detekt` plus the compilation name; the plugin's
// constant for it is internal), and `tasks.named` makes a renamed task fail configuration instead of silently dropping
// the gate. `configureEach` reaches the suites and fixtures that other conventions register later.
//
// build-logic needs the same wiring for its own sources and cannot apply a plugin that it builds, so
// `build-logic/build.gradle.kts` holds a verbatim copy of the region. `QualityGatesFunctionalTest` fails when the two
// regions differ, comments included, so a change goes into both. It compares nothing outside them: a line elsewhere
// that sets a value of detekt again goes unnoticed.
```

**Block C. `courses.detekt.gradle.kts` after the region.** Lines 59-89 and 98-189 of the old file (the comment and task
`checkStaleSuppressions`, `libs`, `staleSuppressionCompiler`, and the loop over the compilations), moved word for word with
these changes in the loop:

1. The line `tasks.named("check") { dependsOn(typeResolvedDetekt) }` (103) goes; the region has it.
2. In `typeResolvedDetekt.configure` the comment on the gate and the line `DetektCompilerErrorGate.attachTo(this)`
   (115-120) go; the region has the line. The marker of UP-0035 and the two version conventions stay.
3. The variant analysis (152-177) becomes the code below. Lines 91-97, `compilerArgsOf` and the comment on the lookup,
   do not move: Blocks A and B hold them.

```kotlin
    // The copies repeat the declarations of their file, one copy per suppression id, so detekt reports redeclarations
    // in them by design, and this task stays without `DetektCompilerErrorGate`. The type-resolved task of the same
    // compilation, which has the same classpath and the same options, is gated and covers every error that is not a
    // property of the copies.
    val variantAnalysis =
        tasks.register<Detekt>("detektStaleSuppression$suffix") {
            description = "Analyses the $compilationName suppression variants with type resolution."
            setSource(variants.flatMap { it.variantsDirectory })
            takeTypeResolutionFrom(typeResolvedDetekt)
            // A variant is meant to produce findings; the verifier reads them from the report. The extra config file
            // switches off the console report, so a green build does not print them; the real tasks never load it.
            config.setFrom(detekt.config, repositoryRoot.file("config/detekt/stale-suppression-variants.yml"))
            ignoreFailures.set(true)
            reports.checkstyle.required.set(true)
            reports.checkstyle.outputLocation.set(workDirectory.map { it.file("detekt.xml") })
            reports.html.required.set(false)
            reports.sarif.required.set(false)
            reports.markdown.required.set(false)
        }
```

**Block D. `courses.kotlin-jvm.gradle.kts`.** What stays of the old file: the platform alignment, the toolchain, the
compiler options, the test forks (20-45) and Dokka (234-236). The head becomes:

```kotlin
import io.github.aanbrn.courses.buildlogic.readJavaMajorVersion

plugins {
    `java-library`
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.dokka")
    id("courses.detekt")
    id("courses.licences")
}
```

**Block E. `build-logic/build.gradle.kts`.** Lines 50-59, the comment and the `detekt {}` block, become this text,
followed by a blank line and Block A:

```kotlin
// build-logic is analysed under the same rules as every module (INFRA-12): the strict detekt configuration is shared
// and Dokka fails the build on warnings. A build cannot apply a plugin that it builds, so the region below is a
// verbatim copy of the one in `src/main/kotlin/courses.detekt.gradle.kts`, which says what it wires and why.
// `QualityGatesFunctionalTest` fails when the two regions differ, comments included, so a change goes into both. It
// compares nothing outside them: a line elsewhere that sets a value of detekt again goes unnoticed.
val repositoryRoot: Directory = layout.projectDirectory.dir("..")
```

**Block F. `QualityGatesFunctionalTest.kt`.** The constants and helpers replace `GATE_REGION`, `gateRegion` and
`textOutsideRegion`; the first test replaces the test of the same name; the second test is new and follows it.

```kotlin
private const val GATE_REGION = "DetektCompilerErrorGate"
private const val GATE_SOURCE = "src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt"
private const val WIRING_REGION = "DetektWiring"
private const val WIRING_SOURCE = "src/main/kotlin/courses.detekt.gradle.kts"
private const val BUILD_SCRIPT = "build.gradle.kts"

/** The directory of build-logic, whose build script holds the copies that the tests below compare. */
private val buildLogic: Path =
    Path.of(checkNotNull(System.getProperty("buildLogic")) { "System property 'buildLogic' is not set" })

/**
 * The lines of the region [name] of [file], a path relative to build-logic, without the blank ones, which ktfmt sets by
 * the declaration around a region. Comments stay, because a comment can switch code off in one copy alone.
 *
 * Fails with a message that names [file] when the region is missing, appears more than once or has no end.
 */
private fun region(name: String, file: String): List<String> {
    val lines = Files.readAllLines(buildLogic.resolve(file))
    val starts = lines.indices.filter { lines[it].trim() == "// region $name" }
    check(starts.size == 1) { "$file must hold exactly one line '// region $name', but holds ${starts.size}." }
    val end = lines.indices.firstOrNull { it > starts.single() && lines[it].trim() == "// endregion" }
    checkNotNull(end) { "The region $name of $file has no '// endregion' line." }
    return lines.subList(starts.single() + 1, end).filter { it.isNotBlank() }
}

/** Fails when the copy of the region [name] in the build script of build-logic differs from the one in [source]. */
private fun requireVerbatimCopy(name: String, source: String) {
    withClue("The region $name of $BUILD_SCRIPT differs from the one in $source; change both together.") {
        region(name, BUILD_SCRIPT) shouldBe region(name, source)
    }
}
```

```kotlin
    @Test
    fun `build-logic's own detekt gate is the convention's gate`() {
        requireVerbatimCopy(GATE_REGION, GATE_SOURCE)

        // The copy has no imports of its own, so it may name only what a Gradle Kotlin script imports by default.
        val imports =
            Files.readAllLines(buildLogic.resolve(GATE_SOURCE))
                .filter { it.startsWith("import ") }
                .map { it.removePrefix("import ") }
        withClue(
            "$GATE_SOURCE may import only default imports of Gradle Kotlin scripts, or the copy would not compile.",
        ) {
            imports.filterNot { it.substringBeforeLast('.') in GRADLE_DEFAULT_IMPORT_PACKAGES } shouldBe emptyList()
        }
    }

    @Test
    fun `build-logic's own detekt wiring is the convention's wiring`() {
        requireVerbatimCopy(WIRING_REGION, WIRING_SOURCE)
    }
```

**Block G. `governance/governed-paths.txt`**

The boundary rule, lines 21-22:

```text
# settings, the module convention plugins that wire required gates into every Kotlin module, and
# the launcher CI runs them with. The policy files include the tool pins and the
```

The bullet on module convention plugins, lines 34-44:

```text
#   - module convention plugins that only add a test suite (courses.architecture-tests): under
#     isolated projects they cannot reach the root project's tasks, and checkBuildScripts rejects
#     allprojects, subprojects and afterEvaluate. The plugins that wire a required gate into every
#     Kotlin module are governed below, and ADR-0041 names the gates of each. CI also names
#     checkDependencyLicences, checkStaleSuppressions and checkTestFixtures on its command line, so
#     a build in which no module registers one of them fails;
```

The comment and the entry, lines 224-229:

```text
# The module convention plugins that wire required build-job gates into every Kotlin module, so an edit to one of them
# alone can switch a gate off while CI stays green (ADR-0041). Renovate extracts them as gradle package files without
# dependencies, so the renovate[bot] version-only exemption never applies to them.
build-logic/src/main/kotlin/courses.detekt.gradle.kts
build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts
build-logic/src/main/kotlin/courses.test-suites.gradle.kts
```

**Block H. `scripts/governance/test-check-pr.sh`.** Lines 889-891, then lines 922-923:

```bash
# The module convention plugins that wire required gates into every module are governed (ADR-0041).
boundary_case build-logic/src/main/kotlin/courses.detekt.gradle.kts governed
boundary_case build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts governed
boundary_case build-logic/src/main/kotlin/courses.test-suites.gradle.kts governed
```

```bash
# The module convention plugin that only adds a test suite stays outside the boundary.
```

**Block I. ADR-0041**

The second considered option (40-41):

```markdown
- Every module convention plugin stays outside the list, versus the ones that wire a required gate governed for that
  wiring (chosen).
```

The chosen option (46-49):

```markdown
Chosen option: "the list covers the required jobs' configuration and launchers and the module convention plugins that
wire a required gate, and the exemption never covers the pins that `never_exempt_reason` names", because then no
unlabelled edit relaxes a required gate while CI stays green, no release that runs in the maintainer's Claude Code
session is adopted unreviewed, and Renovate's other version bumps still pass without the label.
```

The second rule, the bullet that starts with the old plugin name:

```markdown
- **A module convention plugin that wires a required gate is governed.** Four plugins wire such gates into every Kotlin
  module, so an unlabelled edit to one of them could switch a build-job gate off while CI stays green.
  `courses.kotlin-jvm` sets `allWarningsAsErrors` and Dokka's `failOnWarning` and applies the next two. `courses.detekt`
  applies detekt with the governed rule set and wires `checkStaleSuppressions`. `courses.licences` wires
  `checkDependencyLicences`. `courses.test-suites` wires `checkTestFixtures`. A plugin that only adds a test suite,
  `courses.architecture-tests`, and every module's own build script stay outside, because under isolated projects they
  cannot reach the root project's governance tasks.
```

Confirmation, from "Its boundary cases" to the end of the paragraph:

```markdown
in the Lint job and locally. Its boundary cases pin governed and ungoverned paths: nested configuration files and the
module convention plugins that wire a gate are governed, `courses.architecture-tests` and a module build script are not.
Its Renovate cases pin the exemption: a version-only bump passes, a human author with a version-only diff needs the
label, and a bump of either pin is told that the pin is never exempt. The `governance-success` job runs `check-pr.sh` on
every pull request.
```

The last bullet of More Information:

```markdown
- Updated on 2026-12-29 (quick task 261229-knc): the rule of `courses.kotlin-library` follows its gates. By the author's
  decision of 2026-12-20 that plugin became `courses.kotlin-jvm`, detekt with its stale-suppression check moved into
  `courses.detekt`, and `checkTestFixtures` moved into `courses.test-suites`. That last plugin stood outside the list
  while it wired no such gate. It is governed now, so each later edit of it asks the author and needs the label.
```

**Block J. The other documents**

ADR-0010, last bullet of More Information:

```markdown
- The update of 2026-12-29 (quick task 261229-knc) changed no decision. `checkTestFixtures` moved from
  `courses.kotlin-library`, now `courses.kotlin-jvm`, to `courses.test-suites`, which declares the suites that consume
  the fixtures. `:doctor` was the one module that applied only the first plugin. It applies the second one now, so every
  Kotlin module still has the check.
```

ADR-0035, last bullet of Confirmation, and last bullet of the notes before the heading "Duplicates":

```markdown
- The test `build-logic's own detekt wiring is the convention's wiring` (`QualityGatesFunctionalTest`) compares the
  region `DetektWiring` of `courses.detekt` with its copy in `build-logic/build.gradle.kts`, so the region never changes
  in one file alone. It does not compare the lines outside the region.
```

```markdown
- Updated on 2026-12-29 (quick task 261229-knc): no decision changed. The detekt gates of a module moved out of
  `courses.kotlin-library`, now `courses.kotlin-jvm`, into a plugin of their own, `courses.detekt`, and a test guards
  the copy of its wiring in build-logic.
```

`docs/tooling.md`, the four lines from "load classes of the build it configures" to "How the `.kt` sources". The number of
lines stays, because open todos cite lines of this page:

```markdown
load classes of the build it configures or apply its plugins, so `build-logic/build.gradle.kts` holds verbatim copies of
the gate class and of the detekt wiring of `courses.detekt`, as the regions `DetektCompilerErrorGate` and
`DetektWiring`. `QualityGatesFunctionalTest` fails `:build-logic:check` when a copy differs from its original; the
script is an input of the functional-test tasks, so a change of a copy alone reruns that test. How the `.kt` sources
```

**Block K. Single places.** OLD is the old plugin name. Find each place by its text.

| File | Place | New text |
|---|---|---|
| ADR-0010 | "`checkTestFixtures`, registered by `OLD`" | `courses.test-suites` |
| ADR-0012 | "in each Kotlin module through `OLD`" | `courses.kotlin-jvm` |
| ADR-0035 | "The modules set it in `OLD`", "the form that `OLD` uses" | `courses.kotlin-jvm`, both |
| ADR-0035 | "**The versions.** `OLD` gives" | `courses.detekt` |
| `docs/tooling.md` | "`OLD` hands those versions" | `courses.detekt` |
| UP-0035 | the two paths of the workaround | `courses.detekt.gradle.kts` |
| ARCHITECTURE.md | "Used by: every module through `OLD`" | `courses.kotlin-jvm` |
| ARCHITECTURE.md | the examples of convention plugins | `courses.kotlin-jvm.gradle.kts`, then `courses.detekt.gradle.kts` added after it |
| CONCERNS.md | "Hand-maintained functional-test lane lists": the range `190-269` and "at line 231", both already stale | `395-457` and "at line 428" |
| CONCERNS.md | "CI guards gates by task name", Files: the old path with `64-75,180` | `courses.detekt.gradle.kts:79-85,169` and `courses.test-suites.gradle.kts:139-171`, each with its directory |
| CONCERNS.md | "Gates present in every module", Files | `courses.detekt.gradle.kts` and `courses.test-suites.gradle.kts`, each with its directory |
| CONCERNS.md | "Gates present in every module", Risk | "A module that stops applying the conventions silently loses all three gates, and one that applies `courses.kotlin-jvm` without `courses.test-suites` silently lacks `checkTestFixtures`." |
| CONVENTIONS.md | compiler options, Dokka, `.java-version` (three places) | `courses.kotlin-jvm.gradle.kts` |
| CONVENTIONS.md | `checkStaleSuppressions`; the example of a leading comment paragraph | `courses.detekt.gradle.kts`, both |
| CONVENTIONS.md | "`checkTestFixtures` in" | `courses.test-suites.gradle.kts` |
| CONVENTIONS.md | line 89, "(`RejectionCode`, `CourseName`) with" | "(`RejectionCode`) with" |
| STACK.md | JDK (two places), platform alignment, compiler options | `courses.kotlin-jvm`, in the form of each place |
| STACK.md | the list of convention plugins | `courses.kotlin-jvm`, `courses.detekt`, and the paragraph wrapped again |
| STRUCTURE.md | the list of script plugins; Key files | `courses.kotlin-jvm`, then `courses.detekt` added after it, in both |
| TESTING.md | "The unit suite forks up to half the processors" | `courses.kotlin-jvm.gradle.kts` |

The line numbers are those of the scratch clone. Compare them with your files and write what you find.
</reference_code>

<tasks>

<!-- planner-discipline-allow: kotlin-library -->

<task type="tracer">
  <name>Task 1: Split and rename the plugin, keep every check, and guard the copy in build-logic</name>
  <files>build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts, build-logic/src/main/kotlin/courses.detekt.gradle.kts, build-logic/src/main/kotlin/courses.test-suites.gradle.kts, build-logic/build.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheckFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheckFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt, tooling/doctor/build.gradle.kts, config/detekt/stale-suppression-variants.yml</files>
  <precondition>Docker runs (`docker info` succeeds), because the full build starts Axon Server, and no build file has been edited yet, because the first step records the tasks of the unchanged build.</precondition>
  <read_first>
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts (whole file, 236 lines)
    - build-logic/build.gradle.kts (lines 20-125)
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt (whole file)
    - Blocks A to F of this plan
  </read_first>
  <behavior>
    - The region DetektWiring of `build-logic/build.gradle.kts` equals the one of `courses.detekt.gradle.kts`: passes.
    - A line removed, a value changed, a line switched off by `/*` and `*/` on lines of their own, or code added after
      `/* */`, in one of the two files only: the test fails and says to change both together.
    - The same holds for the region of the gate class, whose test uses the same helper.
    - The region missing in one file: the test fails and names the file.
    - The existing tests on type-resolved findings, compiler errors, stale suppressions and test fixtures pass unchanged.
  </behavior>
  <action>
    Check the approval first. The rename below is a shell write to a governed path, so it runs only when the prompt that
    dispatched you says that the author approved the `git mv` of `courses.kotlin-library.gradle.kts`. Without that
    sentence change nothing: return a checkpoint that names the old and the new path and asks for this approval.

    Then, before the first edit, record what `check` runs today: run the first verify command with `before` in place of `after`
    in its two file names and without the comparisons. `build/knc` is ignored by git. Expect 576 tasks.

    Write the test first. Put Block F into `QualityGatesFunctionalTest` and run
    `:build-logic:functionalTest --tests '*QualityGatesFunctionalTest.*wiring*'`. It has to fail because the build script
    holds no region DetektWiring. Note the message for the SUMMARY.

    Rename the plugin with `git mv` from `courses.kotlin-library.gradle.kts` to `courses.kotlin-jvm.gradle.kts` in
    `build-logic/src/main/kotlin`, so its history follows. This is the one shell write to a governed path, and it has the
    approval checked above. Every other change of a governed file is made with Edit or Write; the section Governed paths
    lists them, `tooling/doctor/build.gradle.kts` included.

    Create `courses.detekt.gradle.kts` from Block B, Block A and Block C, in this order. Reduce
    `courses.kotlin-jvm.gradle.kts` to Block D.

    Move `checkTestFixtures` (old lines 191-232, the comment included) word for word to the end of
    `courses.test-suites.gradle.kts`. Add the imports of `TestFixturesCheck`, `testFixturesConsumers` and
    `LifecycleBasePlugin`, and apply `courses.kotlin-jvm` there.

    In `build-logic/build.gradle.kts` put Block E with Block A in place of lines 50-59. Delete the loop over the
    compilations with its comment (108-118), because the region holds it. In `detektPrecompiledScripts` keep the lines
    that set `config` and `buildUponDefaultConfig`, and replace everything from `libraries.from` to
    `multiPlatformEnabled` by a call of `takeTypeResolutionFrom` with `detektMain`. In the comments, line 26 names
    `courses.detekt`, because the compiler configuration moved there, and the example of a plugin adapter becomes
    `Courses_detektPlugin`, because the plugin it named is gone. Line 47 cites ADR-0035 instead of ADR-0018; change
    nothing else in that comment.

    `tooling/doctor/build.gradle.kts` applies `courses.test-suites`, so that `:doctor` keeps `checkTestFixtures`. The
    comment in `config/detekt/stale-suppression-variants.yml` names `courses.detekt`.

    Tests: `GradleFixture` (its KDoc and the script of `:lib`), `BuildScriptLintCheckFunctionalTest` and the script in
    `QualityGatesFunctionalTest` name `courses.kotlin-jvm`. The consumer script of `TestFixturesCheckFunctionalTest`
    applies `courses.test-suites`, which owns the gate now. In `DependencyLicenceCheckFunctionalTest` the test name that
    says "the library convention" says "the Kotlin JVM convention".

    Run `spotlessCheck`, not `spotlessApply`, because three of the changed files are governed. The blocks are formatted
    already; in the KDoc of `GradleFixture` the shorter plugin name moves the word "dependencies" up one line. When it
    reports a difference, correct it with Edit.

    Then run the first three verify commands. A task that is missing in the comparison is a lost gate: find where it
    went, never accept it. The third command is the one full build of this plan and covers the architecture suites, which
    read the changed scripts. Give each verify command the timeout that its comment names, because the shell tool stops a
    command after 120 seconds otherwise.

    Commit as `refactor(build-logic): name the Kotlin JVM convention after its purpose and give each gate one owner`. Then
    run the fourth verify command. It clones the commit into a temporary directory five times, plants one difference in
    each clone, and expects the test of that region to fail each time: a line removed from the copy, a value changed in
    the original, a line of the copy switched off by comment markers on lines of their own, code added to the original
    after a closed comment, and a line switched off in the copy of the gate class. No file of the checkout is edited for
    it.
  </action>
  <verify>
    <automated>mkdir -p build/knc && mise x -- ./gradlew check --dry-run --console=plain > build/knc/after.log && grep -oE '^:[^ ]+ SKIPPED' build/knc/after.log | sed 's/ SKIPPED//' | env LC_ALL=C sort -u > build/knc/after.txt && test -s build/knc/before.txt && test -s build/knc/after.txt && test -z "$(env LC_ALL=C comm -23 build/knc/before.txt build/knc/after.txt)" && test -z "$(env LC_ALL=C comm -13 build/knc/before.txt build/knc/after.txt | grep -v '^:doctor:')" # tasks [HEAD=576 EXPECT==599], timeout 600000 ms</automated>
    <automated>mise x -- ./gradlew :build-logic:check :doctor:check --console=plain # timeout 1800000 ms</automated>
    <automated>mise x -- ./gradlew build checkDependencyLicences checkStaleSuppressions checkTestFixtures --console=plain > build/knc/build.log 2>&1 && grep -qE 'Configuration cache entry (stored|reused)' build/knc/build.log # timeout 1800000 ms</automated>
    <automated>bash -c 'W="$(mktemp -d)"; ok=0; B=build-logic/build.gradle.kts; D=build-logic/src/main/kotlin/courses.detekt.gradle.kts; plant() { git clone -q . "$W/$1" && perl -0pi -e "$4" "$W/$1/$2" && test -n "$(git -C "$W/$1" status --short)" || return 1; ! mise x -- "$W/$1/gradlew" -p "$W/$1" :build-logic:functionalTest --tests "*QualityGatesFunctionalTest.*own detekt*" --console=plain >"$W/$1.log" 2>&1 && grep -q "The region $3 of build.gradle.kts differs" "$W/$1"/build-logic/build/test-results/functionalTest/*.xml; }; plant removed "$B" DetektWiring "s/ {4}jvmTarget\.convention\([^\n]*\n//" && plant changed "$D" DetektWiring "s/buildUponDefaultConfig\.set\(true\)/buildUponDefaultConfig.set(false)/" && plant commented "$B" DetektWiring "s{(.*attachTo\(this\).*\n)}{/*\n\$1*/\n}" && plant added "$D" DetektWiring "s{( {4}source\.setFrom\(\)\n)}{\$1    /* */ ignoreFailures.set(true)\n}" && plant gate "$B" DetektCompilerErrorGate "s{(.*doLast\(VerifyAction.*\n)}{/*\n\$1*/\n}" && ok=1; rm -rf "$W"; test "$ok" = 1' # timeout 1800000 ms</automated>
    <automated>test ! -e build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts && ! git grep -n 'kotlin-library' -- build-logic backend tooling platform config '*.gradle.kts' # matching lines [HEAD=9 EXPECT==0]</automated>
  </verify>
  <done>The three plugins exist, the old one is gone, and every module compiles and passes the full build with configuration
  cache and isolated projects, which `gradle.properties` switches on. `check` lost no task, and the added ones are those
  of `:doctor`. The wiring test failed before the region existed and passes now, and each of the five planted
  differences fails the test of its region.</done>
</task>

<task type="auto">
  <name>Task 2: Govern the plugins that wire a gate, with the rule in ADR-0041</name>
  <files>governance/governed-paths.txt, .claude/settings.json, scripts/governance/test-check-pr.sh, docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md</files>
  <precondition>Task 1 is committed, so the paths that the list names exist.</precondition>
  <read_first>
    - governance/governed-paths.txt (lines 1-60 and 215-235)
    - scripts/governance/test-check-pr.sh (lines 880-930)
    - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md (whole file)
    - Blocks G, H and I of this plan
  </read_first>
  <action>
    Start with the boundary cases of Block H and run `scripts/governance/test-check-pr.sh`. It has to fail, because the
    list does not hold the new paths yet.

    Then change `governance/governed-paths.txt` as Block G says, three places. The list cites ADR-0041 for the gates of
    each plugin and no longer repeats them. In `.claude/settings.json` replace the ask rule of the old plugin by three
    rules of the same form, for `courses.detekt`, `courses.kotlin-jvm` and `courses.test-suites`, in the order of the list.

    ADR-0041: the texts of Block I and the date 2026-12-29 in the front matter. The note of quick task 261124-hbh under
    More Information records the past and stays. The rule on required jobs and the rule on pins stay as they are.

    Name the cost in the SUMMARY, as the header of the list asks: `courses.detekt` is a new governed file, and
    `courses.test-suites` becomes governed, so each later edit of either asks the author and needs the label. Say that
    the second entry is a decision of this plan with its reason, so the author can judge it in the pull request.

    Run the verify commands, each with the timeout that its comment names. The architecture suites are among them because
    they read `docs/adr/`. The third command compares `.claude/settings.json` with its version at 6b1d05f8 after the one
    replacement, because `checkClaudeGovernanceSettings` passes with an extra ask rule and with an added allow list. Then
    commit as `chore(governance): govern every module convention plugin that wires a gate`.
  </action>
  <verify>
    <automated>env -i PATH="$PATH" HOME="$HOME" bash scripts/governance/test-check-pr.sh # timeout 600000 ms</automated>
    <automated>mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest checkClaudeGovernanceSettings checkAdrs spotlessCheck --console=plain # timeout 1800000 ms</automated>
    <automated>base="$(git show 6b1d05f8:.claude/settings.json)" && diff <(printf '%s\n' "$base" | perl -pe 'if (/courses\.kotlin-library/) { my $rule = $_; $_ = join "", map { (my $new = $rule) =~ s/kotlin-library/$_/; $new } qw(detekt kotlin-jvm test-suites) }') .claude/settings.json # exit status [HEAD=1 EXPECT==0]</automated>
  </verify>
  <done>The list, the ask rules and the boundary cases name `courses.kotlin-jvm`, `courses.detekt` and
  `courses.test-suites`, `courses.architecture-tests` stays outside, and nothing else in `.claude/settings.json` changed.
  ADR-0041 states the rule once, with the gates of
  each plugin, and the list cites it.</done>
</task>

<task type="auto">
  <name>Task 3: Bring in main, update the other documents, close the todos and run the last gates</name>
  <files>docs/adr/0010-test-levels-as-jvm-test-suites.md, docs/adr/0012-dependency-licence-policy.md, docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md, docs/tooling.md, docs/upstream/0035-detekt-plugin-default-language-version.md, .planning/codebase/ARCHITECTURE.md, .planning/codebase/CONCERNS.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/STACK.md, .planning/codebase/STRUCTURE.md, .planning/codebase/TESTING.md, .claude/CLAUDE.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/pending/2026-12-20-cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md, .planning/todos/pending/2026-12-20-give-the-list-of-mise-config-locations-one-owner.md, .planning/todos/completed/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md, .planning/todos/completed/2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md</files>
  <precondition>Tasks 1 and 2 are committed and `git status --short` shows nothing but planning files of the orchestrator.</precondition>
  <read_first>
    - Blocks J and K of this plan
    - .claude/skills/write-codebase-map/SKILL.md
    - the two todos to close and the two pending todos that this task corrects
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md (units E8 and E9)
  </read_first>
  <action>
    First bring in main. Run `git fetch origin main`, then `git log --oneline HEAD..origin/main`. When it lists commits,
    run `git merge --no-edit origin/main`. At planning time main had moved to cd2aba64, one row of `docs/tooling.md` and
    planning files. In a conflict in `.claude/CLAUDE.md` take the version of main; the file is generated again below. Stop
    and report any other conflict. When the merge brought in build files, run `:build-logic:check` again, not the full
    build: CI runs that on the merged state.

    The ADRs, the tooling page and UP-0035: the texts of Block J and the places of Block K. Set the date in the front
    matter of ADR-0010 and ADR-0035 to 2026-12-29. In ADR-0012 only a name changes, so its date stays. Do not add or
    remove a line above the changed sentence of ADR-0010, because an open todo cites lines there.

    The codebase map: the places of Block K and nothing else, as the skill `write-codebase-map` says. Line 89 of
    CONVENTIONS.md is a correction of an old error, not part of the rename; change that one line only.

    Generate CLAUDE.md with
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`, run in
    the root of your checkout. In planning three lines changed, those that named the plugin, and the generator dropped
    one blank line. Never edit a generated section by hand.

    Two pending todos cite lines that Task 2 moved. In "Give the list of mise config locations one owner" the range of
    `governance/governed-paths.txt` becomes `118-134`, in both places; the first line of the range is `mise.toml`, the
    last one `.config/miserc.toml`. In "Cite ADR-0041 in governance/governed-paths.txt and drop its consumer list" drop the two
    ranges `36-41` and `224-228`, set the range in ADR-0041 to `53-57` in both places, drop the clause that the rule on the
    old plugin is stated twice, and drop the sentence of the Solution on the rename. Add that the list cites ADR-0041 for
    the gates of the module convention plugins since quick task 261229-knc. The rest of that todo stays open.

    Close the two todos of this work with the GSD verb, from the root of your checkout, one call for each file name:
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs query todo complete 2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md`
    and the same with `2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md`. The verb moves the file
    from `pending` to `completed` and writes `completed` and `status`; do neither by hand. Then add a section Outcome at
    the end of each moved file that starts "Closed in quick task 261229-knc on" with the date the verb wrote. For the
    rename it says which plugin holds what now, that the comparison of the tasks of `check` found nothing lost, that
    `:doctor` applies `courses.test-suites` to keep its gate, and which plugins are governed. For the guard it says that
    the wiring is one region that a test compares, comments included, that a planted difference in either file fails it, and
    that lines outside the region are not compared. The verb stages
    nothing, so stage the deleted and the new path of each with `git add`.

    In the work plan add only the done mark to the heading of unit E9, in the form of unit E8: after the closing
    asterisks, a dash and "done on 2026-12-29: quick task 261229-knc", wrapped as there.

    Run spotlessApply; the governed files are committed and formatted, so it writes none of them. Run the first verify
    command, commit as `docs(planning): name the new convention plugins in the documents and close their todos`, then run
    the other verify commands on the committed tree. Qodana analyses the committed HEAD; exit 0 means zero problems. Give
    each command the timeout that its comment names, or run it as section 4 of `verify-before-commit` says, so that the
    exit status survives. Fix a finding at its cause, commit, and repeat the
    command. When all have passed, delete `$HOME/.cache/axon5-dcb-courses/qodana-knc` and `build/knc`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest checkAdrs checkUpstreamRecords checkToolingInventory checkClaudeGovernanceSettings spotlessCheck --console=plain # timeout 1800000 ms</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-knc" scripts/qodana.sh # timeout 1800000 ms</automated>
    <automated>mise x -- scripts/lint.sh # timeout 1800000 ms</automated>
    <automated>test "$(git grep -l 'kotlin-library' -- . ':!.planning')" = "$(printf '%s\n' docs/adr/0010-test-levels-as-jvm-test-suites.md docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md docs/upstream/0017-detekt-precompiled-script-plugins.md)" # files with a dated note or a record [HEAD=19 EXPECT==4]</automated>
    <automated>git grep -n 'kotlin-library' -- .planning/codebase .planning/todos/pending .claude; test $? -eq 1 # matching lines [HEAD=34 EXPECT==0]</automated>
    <automated>! git grep -n 'See ADR-0018' -- build-logic/build.gradle.kts && ! grep -n '`RejectionCode`, `CourseName`' .planning/codebase/CONVENTIONS.md # matching lines [HEAD=2 EXPECT==0]</automated>
    <automated>for f in 2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md 2026-12-20-guard-the-detekt-wiring-that-build-logic-build-gradle-kts-co.md; do grep -q '^status: completed$' ".planning/todos/completed/$f" && grep -q '^## Outcome$' ".planning/todos/completed/$f" && test ! -e ".planning/todos/pending/$f" || exit 1; done</automated>
    <automated>test "$(sed -n 118p governance/governed-paths.txt)" = mise.toml && test "$(sed -n 134p governance/governed-paths.txt)" = .config/miserc.toml && ! grep -n '123-139' .planning/todos/pending/2026-12-20-give-the-list-of-mise-config-locations-one-owner.md # matching lines [HEAD=2 EXPECT==0]</automated>
  </verify>
  <done>The branch contains origin/main. Every living document names the new plugins, the generated CLAUDE.md equals its
  sources, the two old errors are corrected, both todos are completed with their outcome, unit E9 carries its done mark,
  and Qodana and the lint pass on the committed tree.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request -> `main` | The required checks decide what may merge, so a change of their wiring is a change of the boundary |
| agent -> governed files | The ask rules and the label keep the author in control of the gates |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-knc-01 | Tampering | A gate is lost in the move, so a module merges without detekt, the stale-suppression check, the licence check or the check of its test fixtures | high | mitigate | The task lists of `check` before and after the change are compared (Task 1); a missing task fails the command. The functional tests prove that each gate still fails a violation |
| T-knc-02 | Tampering | `:doctor` keeps the convention without `checkTestFixtures`, and nothing reports it | high | mitigate | `:doctor` applies `courses.test-suites`; the same comparison covers it, and CONCERNS.md names the remaining risk for a future module |
| T-knc-03 | Elevation of Privilege | The wiring of a gate leaves the governed list with the move, so an unlabelled edit can switch it off | high | mitigate | Task 2 governs all three plugins; `checkClaudeGovernanceSettings` compares list and ask rules, and the boundary cases pin the paths |
| T-knc-04 | Tampering | The copy of the wiring in build-logic drifts, so the sources of the checks are analysed under weaker rules than the modules | medium | mitigate | The region comparison of `QualityGatesFunctionalTest`, comments included, proven by five planted differences. A line outside the region is not compared; both files are governed, so such an edit needs the label |
| T-knc-05 | Repudiation | A new governed file is added without the author seeing its cost | low | mitigate | The SUMMARY, ADR-0041 and the pull request name the entry of `courses.test-suites`, its reason and its cost |
| T-knc-06 | Elevation of Privilege | A rule of `.claude/settings.json` changes beside the replaced one and widens what an agent may do | high | mitigate | Task 2 compares the whole file with its version at 6b1d05f8 after the one replacement |
| T-knc-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- `check` runs every task that it ran before, and the added tasks belong to `:doctor` (Task 1).
- `:build-logic:check` and one full build pass with configuration cache and isolated projects (Task 1).
- Each of five planted differences, three of them made with comment markers, fails the test of its region (Task 1).
- `.claude/settings.json` differs from 6b1d05f8 only in the one ask rule that became three (Task 2).
- `checkClaudeGovernanceSettings` and the boundary cases pass with the three governed plugins (Task 2).
- `scripts/qodana.sh` reports zero problems and `scripts/lint.sh` passes every step on the committed tree (Task 3).
- The searches find the old name only in the records and dated notes that this plan names (Task 3).
</verification>

<success_criteria>
- From the name of a convention plugin a reader gets its purpose, and from a gate the one plugin that wires it.
- No module lost a check, and the region that build-logic copies cannot change in one file alone without a red build.
- Every plugin that wires a required gate needs the label, and ADR-0041 says why.
- Both todos are completed, and the next unit on the governed list can start from a todo whose line numbers are right.
</success_criteria>

<output>
Create `.planning/quick/261229-knc-rename-courses-kotlin-library-to-courses/261229-knc-SUMMARY.md` when done. It holds:

- the number of tasks of `check` before and after, and the added ones;
- the message of the wiring test before the region existed, and the result of the five planted differences;
- the result of each verify command with the commit it ran on, and whether origin/main was merged;
- the approval of the author for the `git mv`, the governed paths that were touched, and the entry of `courses.test-suites` as a decision of this plan with its cost;
- the two corrections of older errors: `build-logic/build.gradle.kts` cites ADR-0035 for the gate on the constructs that
  the compiler does not report there, and CONVENTIONS.md no longer calls `CourseName` a regular class;
- every deviation from this plan.

The orchestrator commits it.
</output>
