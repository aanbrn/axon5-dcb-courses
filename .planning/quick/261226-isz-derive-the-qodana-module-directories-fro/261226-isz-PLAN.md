---
phase: quick-261226-isz
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/courses.governance.gradle.kts
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaExcludeRules.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheck.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheckFunctionalTest.kt
  - build-logic/build.gradle.kts
  - qodana.yaml
  - .qodana/entry-points.xml
  - .qodana/profiles/courses.xml
  - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
  - docs/tooling.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/pending/2026-12-20-drop-the-pointer-to-docs-tooling-md-from-the-qodana-profile.md
  - .planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md
  - .planning/todos/pending/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md
  - .planning/todos/pending/2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md
  - .planning/todos/completed/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md
files_deleted:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheckFunctionalTest.kt
  - .planning/todos/pending/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md
autonomous: true
requirements: [INFRA-12]

estimate:
  tokens: 60000
  raw_tokens: 120000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "A project that settings.gradle.kts includes and whose build directory qodana.yaml does not list fails the check, which names the missing directory; adding the line to qodana.yaml alone makes the check pass"
    - "A new included build fails the check the same way until qodana.yaml lists its build, .gradle and .kotlin directories"
    - "The governance plugin holds no list of module directories; qodana.yaml is the only written one, and its path entries are the same as before"
    - "A path that qodana.yaml lists and the build does not produce still fails the check, so the exclude list cannot grow unnoticed"
    - "`./gradlew check` runs checkQodanaConfiguration, with the configuration cache and isolated projects on and no problem reported"
    - "scripts/qodana.sh reports zero problems on the committed result"
    - "The instruction for adding a module stands once, beside the `All` entry of qodana.yaml, and qodana.yaml no longer points to docs/tooling.md"
    - "Every living citation says checkQodanaConfiguration or QodanaConfigurationCheck, and the todo lies in .planning/todos/completed with its outcome"
  artifacts:
    - path: "build-logic/src/main/kotlin/courses.governance.gradle.kts"
      provides: "The policy of the Qodana gate, with the build directories taken from the projects and included builds"
      contains: "gradle.includedBuilds"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheck.kt"
      provides: "The task class, named for the three files it checks"
      contains: "abstract class QodanaConfigurationCheck"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheckFunctionalTest.kt"
      provides: "The tests of a planted project and a planted included build"
      contains: "a new project fails until qodana yaml lists its build directory"
    - path: "qodana.yaml"
      provides: "The one written list of build directories and the one instruction for a new module"
      contains: "module adds its build directory here"
    - path: ".planning/todos/completed/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md"
      provides: "The closed todo"
      contains: "status: completed"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.governance.gradle.kts"
      to: "settings.gradle.kts"
      via: "allprojects and gradle.includedBuilds, whose project directories the settings fix"
      pattern: "allprojects\\.map"
    - from: "build-logic/src/main/kotlin/courses.governance.gradle.kts"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheck.kt"
      via: "the excludes input of the task, and the dependsOn of `check`"
      pattern: "checkQodanaConfiguration"
    - from: "build-logic/build.gradle.kts"
      to: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheckFunctionalTest.kt"
      via: "the class name in the first functional test lane"
      pattern: "QodanaConfigurationCheckFunctionalTest"
---

<objective>
Qodana skips the build output of every module because `qodana.yaml` lists the build directories. The governance plugin
holds a second copy of that list, and the check `checkQodanaProfile` compares the two copies with each other. A module
that neither copy names passes the check, and whoever adds a module has to write its directory twice.

Purpose: the build itself says which directories exist. The check takes them from the projects that
`settings.gradle.kts` includes, so a forgotten module fails at once and there is one list to edit.

Output: the derived policy in the governance plugin with two new functional tests, the task and class renamed to
`checkQodanaConfiguration` and `QodanaConfigurationCheck`, every living citation following, and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/skills/verify-before-commit/SKILL.md
@.planning/todos/pending/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md
@qodana.yaml
@settings.gradle.kts
</context>

<planning_decisions>

**Where the directories come from.** The governance plugin is applied to the root project. It reads
`allprojects.map { it.projectDir }` and `gradle.includedBuilds.map { it.projectDir }`. Both are fixed by the settings
before a project is configured, and isolated projects allow the root project to read them. Planning ran this on a copy
of HEAD with Gradle 9.9.4: the configuration cache entry was stored and then reused without a problem, and the derived
set equals the 17 path entries of today's `qodana.yaml`, so no entry changes.

**What was compared with it.** Each alternative is larger or worse:

| Alternative | Why not |
|---|---|
| `project.isolated` / `IsolatedProject` | Incubating in Gradle 9.9.4, so Qodana would report an unstable API |
| The settings plugin hands a list to the root project | More code for data that the root project can already read |
| Reading the text of `settings.gradle.kts` | A second reader of the mapping that Gradle applies already |
| Reading `layout.buildDirectory` of each project | Isolated projects forbid it; `build` is Gradle's default, and no module changes it |

**`build-logic` is an included build.** It comes in through `gradle.includedBuilds`, with its `build`, `.gradle` and
`.kotlin` directories, so the plugin holds no literal for it. Gradle and the Kotlin plugin keep their caches at the root
of a build only, so a project of the main build adds `build` alone.

**A parent without a build script** gets no special case. Every project that Gradle includes counts. The flat names of
ADR-0009 create no implicit parent project, and one that appeared would fail the check until it is listed or removed.

**The comparison stays exact in both directions.** The class keeps its `excludes` input and needs no new one.

**The functional test has an exclude list of its own.** The fixture is a build with a root project only, so the
committed list would name directories that the fixture does not have. The rest of `qodana.yaml` is still the committed
file, so the inputs in `build-logic/build.gradle.kts` and `scripts/ci/functional-test-inputs.sh` stay. That the real
list fits the real projects is proven by `check` on the repository itself.

**Names that stay.** `QodanaProfileRules.kt`, `ProfilePolicy`, `QodanaEntryPointRules.kt`, `QodanaAttributeRules.kt` and
`QodanaExcludeRules.kt` each cover exactly the part they are named for.

**What stays as it is.** Dated history keeps the old names: `.planning/phases/**`, `.planning/quick/**`,
`.planning/quick-batches/**`, `.planning/debug/**` and `.planning/todos/completed/**`. The sentence in
`.qodana/profiles/courses.xml` that points to `docs/tooling.md` belongs to the pending todo "Drop the pointer to
docs/tooling.md from the Qodana profile"; only the task name in it changes. `scanExcludes` belongs to unit E8 of the
work plan.

**Review questions of ADR-0029, section Confirmation**, answered per artifact:

| Artifact | 1 One purpose | 2 Each rule once | 3 Links to owners only | 4 Name |
|---|---|---|---|---|
| Qodana block of `courses.governance.gradle.kts` | Declares the policy of the Qodana gate | The module directories leave it; it says why they are derived, not how to add one | Reads the settings through Gradle, cites ADR-0018 | `checkQodanaConfiguration` |
| `QodanaConfigurationCheck.kt` | Compares the three files with the policy it is given | Holds no policy value; the message states a fact and gives no instruction | Names the plugin and ADR-0018 as owners | Covers all three files, not the profile alone |
| `QodanaExcludeRules.kt` | Reads and compares the exclude list | Only a message changes | None added | Unchanged and right |
| `QodanaConfigurationCheckFunctionalTest.kt` | Tests that one task | Its exclude list describes the fixture, not the repository | Mutates the committed files | Follows the class |
| `qodana.yaml` | Configures the Qodana gate | Owns the module list and the one instruction | The link back to the tooling page goes | Fixed by the tool |
| ADR-0018 | Unchanged by this task; its split is a todo of its own | States that the list is written once; the instruction goes | Cites ADR-0029 | Unchanged |
| `docs/tooling.md` | Explains the tools to people | Names the place of the instruction instead of repeating it | Links to ADR-0018 | Unchanged |

**Planner detectors.** API coverage: does not fire, no external API is integrated. Assumption delta: skipped, because
its query reads a phase section of the ROADMAP and a quick task has none. Judged by hand it does not apply: one list
replaces two, and nothing turns from one to many or from required to optional. Schema push: does not fire, no database
schema. Security: fires, see `<threat_model>`.

</planning_decisions>

<reference_code>
Planning ran this code in a throwaway copy with the final names: 35 tests passed, detekt, ktfmt, Dokka and
`checkBuildScripts` accepted it. The same tests against the old plugin gave five failures (Task 1).

**Block A, the plugin.** It replaces the comment above the task and the `All` list. Everything else in the task block
stays. Task 1 writes it with the old task and class names.

```kotlin
// The directories that the `All` entry of qodana.yaml has to name, which hold what the build writes into the checkout.
// They follow the projects that settings.gradle.kts includes and the included builds, so no list of them stands here.
// Under isolated projects the root project may read the directory of another project, which the settings fix, but not
// its `layout.buildDirectory`, so `build` is Gradle's default name, which every project of this build keeps. The caches
// `.gradle` and `.kotlin` lie at the root of a build only.
val includedBuildDirectories = gradle.includedBuilds.map { it.projectDir }
val buildOutput =
    (allprojects.map { it.projectDir } + includedBuildDirectories).map { it.resolve("build") } +
        (listOf(projectDir) + includedBuildDirectories).flatMap { listOf(it.resolve(".gradle"), it.resolve(".kotlin")) }

// The Qodana gate may run only the committed profile and entry-point list of ADR-0018 (D-27): IntelliJ's `Default`
// profile plus the SameParameterValue scope and the Annotator options, with LatestMinorVersion switched off because
// Renovate owns Gradle version freshness (ADR-0018, amendment of 2026-12-02), and the two Spring entry points. No other
// inspection may be switched off, and qodana.yaml may exclude nothing but the build output and .editorconfig. This
// block is the policy; an edit to one of the three files that it does not mirror fails the build. Axon annotations are
// covered by the pinned Axon Framework plugin and must never become an entry point.

        excludes.putAll(
            mapOf(
                "All" to buildOutput.map { it.relativeTo(projectDir).invariantSeparatorsPath },
                "EditorConfigOptionRedundancy" to listOf(".editorconfig"),
            ),
        )
```

**Block B, the helpers of the functional test.** `copyConfig()` replaces `fixture.copyFromRepo(config)` in
`committedFiles()` and in the two tests of a missing profile and a missing entry-point list. The list is built from
strings because the editorconfig check refuses a raw string with this indentation.

```kotlin
    private val settings = "settings.gradle.kts"

    /**
     * Copies the committed `qodana.yaml` with an exclude list of the fixture's own, because the list names the build
     * directories of the build that holds it, and the fixture starts with a root project only.
     */
    private fun copyConfig() {
        fixture.copyFromRepo(config)
        val excludes =
            listOf(
                    "exclude:",
                    "  - name: All",
                    "    paths:",
                    "      - build",
                    "      - .gradle",
                    "      - .kotlin",
                    "  - name: EditorConfigOptionRedundancy",
                    "    paths:",
                    "      - .editorconfig",
                )
                .joinToString("\n", postfix = "\n")
        fixture.file(config, fixture.read(config).substringBefore("exclude:\n") + excludes)
    }

    /** Adds [statements] to the end of the fixture's settings script. */
    private fun extendSettings(statements: String) {
        fixture.file(settings, fixture.read(settings) + statements.trimIndent())
    }
```

**Block C, the two new tests**, after the test of a removed excluded path. Task 1 writes the old task name.

```kotlin
    @Test
    fun `a new project fails until qodana yaml lists its build directory`() {
        committedFiles()
        fixture.file("backend/orders/build.gradle.kts", GradleFixture.HEADER + "\n")
        extendSettings(
            """
            include(":order-service")

            project(":order-service").projectDir = file("backend/orders")

            """,
        )

        failureOutput() shouldContain "exclude `All` must cover `backend/orders/build`"

        mutate(config, "      - build\n", "      - build\n      - backend/orders/build\n")
        fixture.run("checkQodanaConfiguration").task(":checkQodanaConfiguration")?.outcome shouldBeIn
            GradleFixture.PASSED
    }

    @Test
    fun `a new included build fails and names its build and cache directories`() {
        committedFiles()
        fixture.file("tools/settings.gradle.kts", GradleFixture.HEADER + "\n")
        extendSettings(
            """
            includeBuild("tools")

            """,
        )

        val output = failureOutput()

        output shouldContain "exclude `All` must cover `tools/build`"
        output shouldContain "exclude `All` must cover `tools/.gradle`"
        output shouldContain "exclude `All` must cover `tools/.kotlin`"
    }
```

**Block D, the comments of `qodana.yaml`.** The first is the end of the header, the second stands above `exclude:`, the
third inside it above the `All` entry. No setting and no path entry changes.

```yaml
# same image and flags; ADR-0018 owns the IDE parity rule.

# checkQodanaConfiguration pins this list (ADR-0018) and takes the build directories that it expects from the
# projects of the build. Only directory prefixes work, because globs match nothing in this Qodana CLI.
exclude:
  # Build output and Gradle-generated Kotlin DSL accessors (240 findings, none in our code). A new
  # module adds its build directory here. The gate fails closed: a missing entry shows up as findings
  # in generated code and never hides real ones.
```

**Block E, ADR-0018.** First the new bullet, which goes directly after the bullet "Updated on 2026-12-19 (quick task
261219-p72)" in More Information. Then the end of the paragraph "Amendment of 2026-11-28", from "Only directory
prefixes" on.

```markdown
- Updated on 2026-12-26 (quick task 261226-isz): what the gate analyses did not change. The build directories of the
  modules were written in `qodana.yaml` and again in the policy, so the check compared two copies with each other and
  missed a module that neither named. The policy now takes them from the projects that `settings.gradle.kts` includes
  and from the included builds, and `qodana.yaml` holds the one list (ADR-0029). The check reads three files, so its
  name changed from the profile to the configuration: `checkQodanaConfiguration`.
```

```markdown
whole project), a glob and any YAML form outside the fixed shape. Only directory prefixes work in this Qodana CLI: a
glob excludes nothing, and the `inspections:` key that the current Qodana documentation shows aborts the run. The
directories of the build output are written in `qodana.yaml` only (update of 2026-12-26). The earlier sentence
"no exclusion change" stays true, because the pin mirrors the two entries that exist.
```

**Block F, `docs/tooling.md`**, the two places that name the task. The page keeps its number of lines, because pending
todos cite line ranges of it.

```markdown
  with its reason. `checkQodanaConfiguration` pins the profile, the entry-point list and the exclude list of
  `qodana.yaml`, and fails on any other tool, option, switched-off inspection, entry point or exclusion.
```

```markdown
  that entry in `qodana.yaml` gives the reason (INFRA-14). `checkQodanaConfiguration` fails when a module of the build
  has no entry for its build directory, and the comment beside the `All` entry says what a new module adds. The
  [More Information](adr/0018-qodana-profile-and-axon-framework-plugin.md#more-information) of ADR-0018 says why only
  directory prefixes work. The reader accepts one fixed shape and reports any other
  line by number. The overlap with detekt is not excluded on the Qodana side
```
</reference_code>

<rules_for_every_task>
- Governed paths of this plan: `qodana.yaml`, `.qodana/**`, `build-logic/build.gradle.kts`,
  `courses.governance.gradle.kts` and everything under `buildlogic/qodana/` in the main source set. Change them with the
  Edit and Write tools only, never with a shell write, and rename the class file with `git mv`. When the author declines
  a prompt, stop and report; do not work around it.
- No suppression, no baseline, no disabled test, no `git stash`. Fix a finding at its cause.
- Do not cut scope. When something here does not work as written, stop and report what you saw.
- Lines stay within 120 columns. `mise x -- ./gradlew spotlessApply --console=plain` formats Kotlin and Markdown; read
  what it changed before you commit.
- Do not run `./gradlew --stop`: it would stop the daemons of other lanes.
- The SUMMARY, this plan, `.planning/STATE.md` and `.planning/ROADMAP.md` are the orchestrator's to commit.
</rules_for_every_task>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: Take the build directories from the projects of the build, proven by a planted project</name>
  <files>build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheckFunctionalTest.kt, build-logic/src/main/kotlin/courses.governance.gradle.kts, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaExcludeRules.kt</files>
  <read_first>
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheckFunctionalTest.kt (whole file)
    - build-logic/src/main/kotlin/courses.governance.gradle.kts (lines 196 to 280)
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaExcludeRules.kt (lines 100 to 137)
  </read_first>
  <behavior>
    - A fixture whose settings include `:order-service` in the directory `backend/orders` fails and the output names
      `backend/orders/build`. The project name differs from its directory on purpose. With the line added to the
      fixture's `qodana.yaml` the same build passes.
    - A fixture whose settings include the build `tools` fails and names `tools/build`, `tools/.gradle` and
      `tools/.kotlin`.
    - A fixture without `.gradle` in the list fails with the message that `All` must cover `.gradle`.
    - The committed files with the fixture's own exclude list pass, and every other existing case keeps its result.
  </behavior>
  <action>
    Keep the old task and class names in this task. The tests have to run against the old plugin first, and Task 2
    renames everything at once.

    Test first. In the functional test class add the `settings` property and the helpers `copyConfig` and
    `extendSettings` of Block B, and call `copyConfig()` where Block B says. Leave the test of a missing `qodana.yaml`
    alone. Three existing tests mutate entries that the fixture's list does not have: the added excluded path and the
    glob path now insert after the `.kotlin` entry instead of the one of `build-logic`, and the removed excluded path
    removes the `.gradle` entry and expects the message of the third behavior line. Add the two tests of Block C. Extend
    the class KDoc: the build directories of the exclude list are pinned to the projects and included builds.

    Run the class with the first verify command and keep the summary for the SUMMARY file. Expected on the old plugin:
    35 tests, 5 failed, namely the committed files, the second run with unchanged inputs, the removed excluded path, the
    new project and the new included build. A different set means that something differs from planning: find out why
    before you go on.

    Then change the plugin as Block A shows: the two values with their comment go above the policy comment, the policy
    comment replaces the old one, and the `All` entry takes the derived paths. No other input of the task changes. In
    `pathProblems` of `QodanaExcludeRules.kt` the message for an expected path that is absent becomes "must cover", the
    counterpart of "must not cover": the old wording said that the list had covered the path before, which is wrong for
    a new module.

    Run both verify commands. The second one runs the check on the repository itself, whose `qodana.yaml` is unchanged,
    so it proves that the derived directories equal the committed list. Commit the three files together as
    `refactor(build-logic): take the build directories of the Qodana exclude list from the projects`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests '*QodanaProfileCheckFunctionalTest' --console=plain</automated>
    <automated>mise x -- ./gradlew checkQodanaProfile checkBuildScripts spotlessCheck :build-logic:detektMain :build-logic:detektPrecompiledScripts :build-logic:detektFunctionalTest --console=plain</automated>
  </verify>
  <done>The five tests failed on the old plugin and all 35 pass on the new one. The check passes on the repository with
  the path entries of `qodana.yaml` untouched, and Gradle reports a stored configuration cache entry and no problem. The
  plugin names no module directory. The three files are committed.</done>
</task>

<task type="auto">
  <name>Task 2: Name the task and its class for the three files they check</name>
  <files>build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheck.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaConfigurationCheckFunctionalTest.kt, build-logic/src/main/kotlin/courses.governance.gradle.kts, build-logic/build.gradle.kts, qodana.yaml, .qodana/entry-points.xml, .qodana/profiles/courses.xml</files>
  <read_first>
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt (whole file)
    - build-logic/build.gradle.kts (lines 390 to 415)
    - .qodana/entry-points.xml and .qodana/profiles/courses.xml (the header comment of each)
  </read_first>
  <action>
    Rename the class file and the functional test file with `git mv` to the names in the files list, and read each one
    again before you edit it. The class becomes `QodanaConfigurationCheck`, the test class
    `QodanaConfigurationCheckFunctionalTest`, and the task and its value in the plugin `checkQodanaConfiguration`. The
    rename covers the import and the `dependsOn` of `check` in the plugin, the report file, which becomes
    `qodana-configuration.txt`, every task name in the test class, and the class name in the first lane of
    `functionalTestLaneClasses` in `build-logic/build.gradle.kts`.

    In the class, two texts still describe less than it does. The KDoc of the task action says that it compares the
    three files with the policy. The last paragraph of `failureMessage` says: the policy is declared in
    courses.governance.gradle.kts and explained in ADR-0018; change it deliberately in the same pull request (governed
    paths); the build directories that the exclude list must cover follow the projects of the build. Whoever adds a
    module meets this message, and without the last sentence it sends them to the plugin, which holds no list any more.
    Keep the number of lines above `failureMessage` as it is, because a pending todo cites two places there.

    In `qodana.yaml` write the comments of Block D and the new task name in the comment above `profile:`. The header
    loses its pointer to the tooling page, the comment above `exclude:` loses its copy of the instruction, and the
    instruction beside the `All` entry stays as the only one. In the header comment of `.qodana/entry-points.xml` and of
    `.qodana/profiles/courses.xml` change the task name only; in the profile move words to the next line, so that no
    line passes 120 columns and the number of lines stays.

    Run spotlessApply, then the verify commands, and commit the seven files together as
    `refactor(build-logic): name the Qodana check for all the files it checks`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests '*QodanaConfigurationCheckFunctionalTest' --console=plain</automated>
    <automated>mise x -- ./gradlew checkQodanaConfiguration checkBuildScripts spotlessCheck :build-logic:detektMain :build-logic:detektPrecompiledScripts :build-logic:detektFunctionalTest --console=plain</automated>
    <automated>set -o pipefail; mise x -- ./gradlew check --dry-run --console=plain | grep -c '^:checkQodanaConfiguration ' # [HEAD=0 EXPECT==1]</automated>
  </verify>
  <done>All 35 tests pass under the new name, `check` still runs the task, and the check passes on the repository. The
  diff of `qodana.yaml` holds comment lines only, the file does not point to the tooling page, and it says once what a
  new module adds. The seven files are committed, with git showing two renames.</done>
</task>

<task type="auto">
  <name>Task 3: Let the citations follow, close the todo and run the closing gates</name>
  <files>docs/adr/0018-qodana-profile-and-axon-framework-plugin.md, docs/tooling.md, .planning/codebase/CONVENTIONS.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/pending/2026-12-20-drop-the-pointer-to-docs-tooling-md-from-the-qodana-profile.md, .planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md, .planning/todos/pending/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md, .planning/todos/pending/2026-12-20-split-architecture-rules-into-backend-rules-and-catalogues.md, .planning/todos/completed/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md</files>
  <precondition>Docker runs (`docker info` succeeds), because the build and Qodana need it.</precondition>
  <read_first>
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md (lines 1 to 10, 50 to 60, 88 to 95, 130 to 152, 174 to 180, 236 to 320)
    - docs/tooling.md (lines 230 to 280)
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md (lines 330 to 350 and 390 to 397)
    - .planning/todos/completed/2026-12-26-stop-an-interrupted-write-from-failing-the-governed-paths-re.md (the form of a closed todo)
  </read_first>
  <action>
    ADR-0018: put the new task name in the eight places of the old one and the new test class name in the one place of
    its old name. The sentence that counts "20 functional tests" loses the count, which has been wrong for a while. Make
    the two edits of Block E and set the `date` of the front matter to 2026-12-26. In `docs/tooling.md` make the two
    edits of Block F and check that the page still has 1004 lines.

    `.planning/codebase/CONVENTIONS.md` names the class file once, in the bullet about an input whose absence is a
    finding: write the new file name. Then run
    `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` in the
    root of your checkout. Planning saw no change in `.claude/CLAUDE.md`; commit one if there is one.

    The pending todos and the work plan are instructions for later work, so they follow too:
    - "Drop the pointer to docs/tooling.md from the Qodana profile" and "Split :architecture-rules" name the task in
      their verification.
    - "Share one helper file" names the class file in four places. Compare its line ranges, 90-96 for the report and
      99-100 for `existing`, with the renamed file and correct them if they moved.
    - "Split ADR-0018 by decision" cites headings of the ADR by line, in its front matter and in its text. The new
      bullet moves three of them, in planning from 266 to 271, from 327 to 332 and from 399 to 404; 138 stays. Take the
      numbers from the file.
    - In the work plan mark unit E6 as done in the form of E5, "— done on 2026-12-26: quick task 261226-isz". Its body
      names the class file as it is now and says that G12 edits only `qodana.yaml`, because the check takes the
      directories from the build. Unit E12 names the class once.

    Close the todo: `git mv` it from `pending` to `completed`, add `completed: 2026-12-26` and `status: completed` at the
    end of its front matter, keep Problem and Solution, and add a section Outcome that starts "Closed in quick task
    261226-isz on 2026-12-26." and says where the directories come from now, how an included build is treated, which
    tests prove it, and that the instruction stands beside the `All` entry of `qodana.yaml`. Leave STATE.md and
    ROADMAP.md to the orchestrator.

    Run spotlessApply and the first three verify commands. Commit the ADR and the tooling page as
    `docs(adr): record that the Qodana exclude list follows the projects of the build`, and the planning files as
    `docs(planning): close the todo of the Qodana module directories`.

    Then run the closing gates on the committed tree. They are three independent lines of work, so start them side by
    side, each with a timeout of 1800000 ms, its log in a directory of your own from `mktemp -d` and its exit status
    kept:
    - the check of build-logic and after it the full build, one after the other because the build uses the plugins that
      the check has tested;
    - Qodana, with the work directory of the verify command, because another lane may use the default one;
    - the lint, whose shell tests take about seven minutes.
    When one fails because the machine ran out of memory, run it again alone. Fix a finding at its cause, commit, and
    run every gate again whose input changed. Delete your Qodana work directory when Qodana has passed.
  </action>
  <verify>
    <automated>git grep -q -e checkQodanaProfile -e QodanaProfileCheck -e 'qodana-profile\.txt' -- . ':!.planning/quick' ':!.planning/quick-batches' ':!.planning/phases' ':!.planning/debug' ':!.planning/todos/completed'; test $? -eq 1 # [HEAD=present EXPECT==absent]</automated>
    <automated>test ! -e .planning/todos/pending/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md && grep -q '^status: completed$' .planning/todos/completed/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md</automated>
    <automated>mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- ./gradlew :build-logic:check --console=plain && mise x -- ./gradlew build --console=plain</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261226-isz" scripts/qodana.sh</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>No living text names the old task, class or report file. The todo lies in `completed` with its outcome. On the
  committed tree the check of build-logic, the full build with the configuration cache and isolated projects, Qodana
  with zero problems and every lint step exit 0. `git status --short` shows nothing but the planning files of the
  orchestrator.</done>
</task>

</tasks>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request -> Qodana gate | `qodana.yaml` of a pull request decides which directories the required gate skips; the governed plugin decides whether that list is accepted |
| settings -> expected list | The projects and included builds now decide which build directories the check expects |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-isz-01 | Tampering | `qodana.yaml`, an exclude that hides sources from the gate | high | mitigate | The comparison stays exact in both directions; the tests of an added path, a glob, an entry without paths and a new inspection stay and must pass |
| T-isz-02 | Elevation of Privilege | `settings.gradle.kts`, a mapping that makes the check accept another directory | low | accept | A project can add only the `build` directory below its own, never a source directory, and `settings.gradle.kts`, the plugin and `qodana.yaml` are all governed |
| T-isz-03 | Tampering | `checkQodanaConfiguration`, a rename that drops the check from `check` or from the governed paths | high | mitigate | The dry run in Task 2 shows the task in `check`; `governance/governed-paths.txt` governs the directory `buildlogic/qodana/**`, so the renamed file stays governed |
| T-isz-04 | Denial of Service | a module without its entry in `qodana.yaml` | low | mitigate | The check fails in the build and names the directory, where before only Qodana reported findings in generated code |
| T-isz-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- The new tests fail on the old plugin and pass on the new one (Task 1).
- `check` runs the renamed task (Task 2), and the full build passes with the configuration cache and isolated projects
  (Task 3).
- `scripts/qodana.sh` reports zero problems and `scripts/lint.sh` passes on the committed tree (Task 3).
</verification>

<success_criteria>
- Adding a module without its line in `qodana.yaml` fails the build with the directory in the message, and that one line
  is all the exclude list needs.
- The governance plugin holds no module directory.
- The task, its class, its test and its report are named for the configuration they check, in every living text.
- The todo is completed.
</success_criteria>

<output>
Create `.planning/quick/261226-isz-derive-the-qodana-module-directories-fro/261226-isz-SUMMARY.md` when done. It holds
the five failures of the tests on the old plugin, the result of each closing gate with its command, and every deviation
from this plan. The orchestrator commits it.
</output>
