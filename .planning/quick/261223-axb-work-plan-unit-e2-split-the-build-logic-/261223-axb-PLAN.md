---
phase: quick-261223-axb
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektSuppressionSites.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/FrontMatter.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/ToolingTableCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/generatedfiles/GeneratedFileCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/GitIgnoredPaths.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ComposeVersions.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageArguments.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ImageReferenceCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicenceExpression.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicencePolicy.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaEntryPointRules.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaExcludeRules.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileRules.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaXml.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt
  - build-logic/src/main/kotlin/courses.governance.gradle.kts
  - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
  - build-logic/src/main/kotlin/courses.licences.gradle.kts
  - build-logic/src/main/kotlin/courses.root.gradle.kts
  - build-logic/src/main/kotlin/courses.test-suites.gradle.kts
  - build-logic/build.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/ToolingTableCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/LineWidthFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/generatedfiles/GeneratedFileCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/images/ComposeVersionsFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/images/ContainerImageInputsFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/images/ImageReferenceCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheckFunctionalTest.kt
  - governance/governed-paths.txt
  - .claude/settings.json
  - .gitignore
  - .planning/codebase/ARCHITECTURE.md
  - .planning/codebase/CONCERNS.md
  - .planning/codebase/CONVENTIONS.md
  - .planning/codebase/STACK.md
  - .planning/codebase/STRUCTURE.md
  - .planning/codebase/TESTING.md
  - .claude/CLAUDE.md
  - docs/upstream/0016-detekt-compiler-plugins.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/pending/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md
  - .planning/todos/pending/2026-12-20-guard-the-container-image-property-contract-between-build-lo.md
  - .planning/todos/pending/2026-12-20-make-checkupstreamrecords-the-one-owner-of-the-upstream-mark.md
  - .planning/todos/pending/2026-12-20-make-licencepolicy-the-one-reader-of-the-licence-policy.md
  - .planning/todos/pending/2026-12-20-make-prtemplatecheck-read-headings-through-markdownoutline.md
  - .planning/todos/pending/2026-12-20-move-parsesecurely-into-a-shared-secure-xml-helper.md
  - .planning/todos/pending/2026-12-20-replace-the-hand-written-kotlin-lexers-with-the-kotlin-compi.md
  - .planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md
  - .planning/todos/pending/2026-12-20-share-one-major-version-rule-and-one-binary-version-probe-in.md
  - .planning/todos/pending/2026-12-20-share-one-manifest-type-between-the-stale-suppression-tasks.md
  - .planning/todos/pending/2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md
  - .planning/todos/completed/2026-12-20-split-the-build-logic-packages-by-concern.md
files_deleted:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ComposeVersions.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ContainerImageArguments.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/GitIgnoredPaths.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/VerifyFormatterBinary.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/VerifyNodeVersion.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/BuildScriptLintCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmConsistencyCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DependencyLicenceCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektCompilerErrorGate.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/DetektSuppressionSites.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/FrontMatter.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GeneratedFileCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ImageReferenceCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/LicenceExpression.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/LicencePolicy.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/MarkdownOutline.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/NoticeCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/PrTemplateCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaEntryPointRules.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaExcludeRules.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileRules.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaXml.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionVariants.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ToolingTableCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ComposeVersionsFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ContainerImageInputsFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/CoverageTiersFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/DiagramsFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/FormattingFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/LineWidthFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/BuildScriptLintCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DaemonJvmCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/DependencyLicenceCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/GeneratedFileCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ImageReferenceCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/NoticeCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/PrTemplateCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/QodanaProfileCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/TestFixturesCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ToolingTableCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheckFunctionalTest.kt
  - .planning/todos/pending/2026-12-20-split-the-build-logic-packages-by-concern.md
autonomous: true
requirements: [INFRA-12, AIDEV-06]

estimate:
  tokens: 120000
  raw_tokens: 240000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Every build-logic main type lives in the package of its one concern (D-02): the root package holds only ExecutableOnPath and JavaVersionFile, which several packages and plugins use, GeneratedFileCheck has its own generatedfiles package, and the governance package holds only AskRulesCheck, ConfigPolicyCheck, GovernanceHooks and GovernedPaths, the types that courses.governance applies for agent change control (D-01, D-02, D-03)"
    - "Every functional test lives in the test package of the concern it proves, and the fixture and the cross-concern tests stay in the root test package; no class is renamed, so the lane lists of build-logic/build.gradle.kts are unchanged and every lane passes (D-04)"
    - "The split changes no code: apart from package and import lines and the two path strings that name the file of DetektCompilerErrorGate, the build-logic diff against the merge base is exactly 48 renames (D-05)"
    - "The governed boundary is exactly as wide as at the merge base: the same 36 files under build-logic/src are governed and no other file becomes governed, no entry outside the build-logic packages changes, and checkClaudeAskRules passes with one ask rule per entry; the CONVENTIONS rule of Task 3 says that a new or moved check file, or a helper a check relies on, gets its own entry (D-06, D-07, D-08)"
    - "Every file under build-logic/src is tracked and matches no .gitignore rule; the functional tests of the coverage package are negated like its main sources (D-04)"
    - "Every moved check still runs on the real repository: :build-logic:check and the regression-gate build pass with the configuration cache and isolated projects, PackageCycleArchitectureTest finds no ring, Qodana reports zero problems on the committed HEAD and every step of mise x -- scripts/lint.sh passes (D-10, D-11)"
    - "Every current citation of a moved path or package follows it, and every line citation of a pending todo still shows the text it showed at the merge base; the history records keep their old paths (D-08, D-09)"
    - "The todo is completed with an Outcome, E2 is marked done in the work plan, and the label of F6 names the testfixtures package (D-08)"
  artifacts:
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt"
      provides: "The NOTICE check in the licences package, the tracer slice"
      contains: "package io.github.aanbrn.courses.buildlogic.licences"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt"
      provides: "The stale-suppression check in the detekt package, reading detekt reports through the qodana XML helpers"
      contains: "import io.github.aanbrn.courses.buildlogic.qodana.parseSecurely"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/generatedfiles/GeneratedFileCheck.kt"
      provides: "The generic generated-file check in its own governed package"
      contains: "package io.github.aanbrn.courses.buildlogic.generatedfiles"
    - path: ".gitignore"
      provides: "The negation that keeps the functional tests of the coverage package tracked"
      contains: "!/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/coverage/"
    - path: "governance/governed-paths.txt"
      provides: "The governed entries of the new packages, keeping every check governed"
      contains: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/**"
    - path: ".claude/settings.json"
      provides: "One ask rule per new governed entry"
      contains: "Edit(/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/**)"
    - path: ".planning/codebase/STRUCTURE.md"
      provides: "The build-logic package list with one purpose per package"
      contains: "`testfixtures/`"
    - path: ".planning/todos/completed/2026-12-20-split-the-build-logic-packages-by-concern.md"
      provides: "The completed todo"
      contains: "## Outcome"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.governance.gradle.kts"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt"
      via: "import io.github.aanbrn.courses.buildlogic.qodana.QodanaProfileCheck and tasks.register<QodanaProfileCheck>(\"checkQodanaProfile\")"
      pattern: "buildlogic.qodana.QodanaProfileCheck"
    - from: "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt"
      via: "import of TestFixturesCheck and testFixturesConsumers for checkTestFixtures"
      pattern: "buildlogic.testfixtures.TestFixturesCheck"
    - from: "build-logic/src/main/kotlin/courses.licences.gradle.kts"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt"
      via: "import of DependencyLicenceCheck for checkDependencyLicences of every Kotlin module"
      pattern: "buildlogic.licences.DependencyLicenceCheck"
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaXml.kt"
      via: "import of parseSecurely for the Kover reports"
      pattern: "buildlogic.qodana.parseSecurely"
    - from: "governance/governed-paths.txt"
      to: ".claude/settings.json"
      via: "checkClaudeAskRules requires exactly one Edit(/<entry>) ask rule per entry"
      pattern: "buildlogic/testfixtures/\\*\\*"
---

<objective>
The build-logic task classes live in one package per concern, so the name of each package states one purpose and a
check can be found, governed and reviewed by its concern (work plan unit E2; todo "Split the build-logic packages by
concern"; ADR-0029 audit T-63, questions 1 and 4). Today `io.github.aanbrn.courses.buildlogic.governance` mixes
document checks, the Qodana policy, the detekt gates and the licence policy, some of them applied by
`courses.kotlin-library` and `courses.licences` rather than by the governance plugin, and the root package mixes the
Compose generator, the formatter guards, the test-suite image input and shared helpers.

End state: the root package `io.github.aanbrn.courses.buildlogic` keeps only helpers that several packages or plugins
share; every other type sits in the package of D-02; the convention plugins import the new packages; the functional
tests moved along (D-04) and stay tracked; the governed list keeps exactly the same files governed (D-06); every current
citation of a moved path or package follows it, the history records keep theirs (D-08); the todo is completed and E2 is
marked done.
Proof: `:build-logic:check` (detekt, Dokka, every functional-test lane), the regression-gate build with the
configuration cache and isolated projects, `PackageCycleArchitectureTest` of `:code-rules`, Qodana with zero problems
on the committed HEAD and every step of `mise x -- scripts/lint.sh`. The pull request touches governed paths, so it
needs the `governance-approved` label (merge-pull-request skill, done by the orchestrator, not by this plan).

The decision IDs D-01 to D-11 below are the planning decisions of this plan; no CONTEXT.md exists for a quick task.
The plan moves code and changes no behaviour, so no task adds a test: the existing functional tests are the behaviour
proof, and the gates of D-11 prove that only package and import lines changed.

Owners of the rules this plan touches (ADR-0029):

- One purpose per package and no package ring: ADR-0029; `PackageCycleArchitectureTest` of `:code-rules` enforces the
  ring rule. For build-logic, the "Gradle code" conventions of `.planning/codebase/CONVENTIONS.md` state where task
  classes go, and Task 3 makes them state the package rule of D-01.
- The governed boundary: ADR-0041 decides what is governed, `governance/governed-paths.txt` is the one list, and
  `checkClaudeAskRules` (`AskRulesCheck`) keeps the ask rules of `.claude/settings.json` in step with it; the hooks of
  ADR-0015 ask before an edit or a merge. The "Gradle code" conventions gain the rule that a new check file outside a
  governed package gets its own entry (D-06, D-08).
- What git tracks: `.gitignore`, whose `coverage/` rule for coverage reports gains the negation of D-04.
- The list of build-logic packages and their purposes: the build-logic section of `.planning/codebase/STRUCTURE.md`,
  which `STACK.md` points to instead of keeping a copy (D-08).
- The generated sections of `.claude/CLAUDE.md`: ADR-0028; only `generate-claude-md` writes them.
- Upstream records and their sites: ADR-0013, checked by `checkUpstreamRecords`.
- The functional-test lanes: `functionalTestLaneClasses` of `build-logic/build.gradle.kts`, by simple class name.
- Import order and formatting: ktfmt through Spotless (`spotlessCheck`).
- What to run before a commit: the verify-before-commit skill; how map documents are edited: the write-codebase-map
  skill.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-20-split-the-build-logic-packages-by-concern.md
@docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
@docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
@.claude/skills/verify-before-commit/SKILL.md
</context>

<planning_decisions>
1. **D-01 The package rule.** A build-logic type lives in the sub-package of `io.github.aanbrn.courses.buildlogic`
   named after its one concern. The root package keeps only helpers that several packages or plugins share: after the
   split these are `ExecutableOnPath`, through which `courses.root`, the formatting guards and the diagrams resolve
   their binaries, and `JavaVersionFile`, which `courses.kotlin-library` and `courses.root` read. A `governance` package
   stays, and it holds only types that `courses.governance` applies for agent change control.
   Package names are single lower-case words, as detekt's naming rule and the existing `coverage` and `diagrams` want.

2. **D-02 The package set, derived from the code.** The todo proposed `detekt`, `qodana`, `licences`, `documents`,
   `compose` and `formatting`; the code needs these packages (main source set):

   | Package | Its one purpose | Types |
   |---------|-----------------|-------|
   | root | helpers that several packages or plugins share | `ExecutableOnPath`, `JavaVersionFile` (`readJavaMajorVersion`) |
   | `buildscripts` | the lint of the Gradle build scripts | `BuildScriptLintCheck` |
   | `coverage` | the coverage tiers (unchanged) | `CoverageTiers` |
   | `daemonjvm` | the daemon JVM criteria against `.java-version` | `DaemonJvmConsistencyCheck` |
   | `detekt` | the detekt gates | `DetektCompilerErrorGate`, `DetektSuppressionSites`, `StaleSuppressionCheck`, `StaleSuppressionVariants` |
   | `diagrams` | the Mermaid diagrams (unchanged) | `CheckDiagrams`, `DiagramStamp`, `RenderDiagrams` |
   | `documents` | the checks of the repository's Markdown documents and their readers | `AdrCheck`, `FrontMatter`, `MarkdownOutline`, `PrTemplateCheck`, `ToolingTableCheck`, `UpstreamRecordCheck` |
   | `formatting` | the guards of the formatter toolchain that Spotless runs | `GitIgnoredPaths`, `VerifyFormatterBinary`, `VerifyNodeVersion` |
   | `generatedfiles` | the check that a committed generated file is fresh | `GeneratedFileCheck` |
   | `governance` | agent change control: governed paths, ask rules, hooks, GSD config policy | `AskRulesCheck`, `ConfigPolicyCheck`, `GovernanceHooks`, `GovernedPaths` |
   | `images` | the container images of the version catalog (INFRA-09) | `ComposeVersions`, `ContainerImageArguments`, `ImageReferenceCheck` |
   | `licences` | the dependency licence policy and the NOTICE file | `DependencyLicenceCheck`, `LicenceExpression`, `LicencePolicy`, `NoticeCheck` |
   | `qodana` | the Qodana profile policy and its XML readers | `QodanaEntryPointRules`, `QodanaExcludeRules`, `QodanaProfileCheck`, `QodanaProfileRules`, `QodanaXml` |
   | `testfixtures` | the content rule of test fixtures (ADR-0010) | `TestFixturesCheck` |

   - `images`, not the todo's `compose`: of its three types only `ComposeVersions` is about Compose, and all three state
     their concern as the container images of the catalog (`ImageReferenceCheck` also covers images Compose never
     uses, `ContainerImageArguments` hands them to the test JVMs).
   - `GeneratedFileCheck` gets a package of its own, `generatedfiles`: it checks any committed file derived from one
     source, not images (STRUCTURE.md names its later use for `.env.example`), and only `courses.governance` uses it
     today, so it is no shared helper of D-01. It imports no other build-logic type. Its package is governed as a
     whole, as `governance/**` governed the file before.
   - `buildscripts`, `daemonjvm`, `generatedfiles` and `testfixtures` hold one type each, because each states a concern
     of its own; keeping them in `governance` would keep the mixed name that the todo fixes.
   - `QodanaXml` (`parseSecurely`, `childElements`) stays in `qodana`; `detekt` and `coverage` import it from there.
     Work plan unit E4 moves `parseSecurely` into a shared secure-XML helper, and its todo owns that change.
   - No new package depends on a package that depends back: `coverage` and `detekt` import `qodana`, `formatting`
     imports the root package, the root package imports no sub-package, and every functional-test package imports the
     root test package only.

3. **D-03 Main move map.** Paths below `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/`; G marks a
   file that the governed list covers before and after the move. 29 files move; `ExecutableOnPath.kt`,
   `JavaVersionFile.kt`, `coverage/`, `diagrams/` and the four `governance/` files of D-02 stay.

   | From | To | G | Task |
   |------|----|---|------|
   | `governance/DependencyLicenceCheck.kt` | `licences/DependencyLicenceCheck.kt` | G | 1 |
   | `governance/LicenceExpression.kt` | `licences/LicenceExpression.kt` | G | 1 |
   | `governance/LicencePolicy.kt` | `licences/LicencePolicy.kt` | G | 1 |
   | `governance/NoticeCheck.kt` | `licences/NoticeCheck.kt` | G | 1 |
   | `governance/GeneratedFileCheck.kt` | `generatedfiles/GeneratedFileCheck.kt` | G | 2 |
   | `governance/BuildScriptLintCheck.kt` | `buildscripts/BuildScriptLintCheck.kt` | G | 2 |
   | `governance/DaemonJvmConsistencyCheck.kt` | `daemonjvm/DaemonJvmConsistencyCheck.kt` | G | 2 |
   | `governance/DetektCompilerErrorGate.kt` | `detekt/DetektCompilerErrorGate.kt` | G | 2 |
   | `governance/DetektSuppressionSites.kt` | `detekt/DetektSuppressionSites.kt` | G | 2 |
   | `governance/StaleSuppressionCheck.kt` | `detekt/StaleSuppressionCheck.kt` | G | 2 |
   | `governance/StaleSuppressionVariants.kt` | `detekt/StaleSuppressionVariants.kt` | G | 2 |
   | `governance/AdrCheck.kt` | `documents/AdrCheck.kt` | G | 2 |
   | `governance/FrontMatter.kt` | `documents/FrontMatter.kt` | G | 2 |
   | `governance/MarkdownOutline.kt` | `documents/MarkdownOutline.kt` | G | 2 |
   | `governance/PrTemplateCheck.kt` | `documents/PrTemplateCheck.kt` | G | 2 |
   | `governance/ToolingTableCheck.kt` | `documents/ToolingTableCheck.kt` | G | 2 |
   | `governance/UpstreamRecordCheck.kt` | `documents/UpstreamRecordCheck.kt` | G | 2 |
   | `GitIgnoredPaths.kt` | `formatting/GitIgnoredPaths.kt` | G | 2 |
   | `VerifyFormatterBinary.kt` | `formatting/VerifyFormatterBinary.kt` | | 2 |
   | `VerifyNodeVersion.kt` | `formatting/VerifyNodeVersion.kt` | | 2 |
   | `ComposeVersions.kt` | `images/ComposeVersions.kt` | | 2 |
   | `ContainerImageArguments.kt` | `images/ContainerImageArguments.kt` | | 2 |
   | `governance/ImageReferenceCheck.kt` | `images/ImageReferenceCheck.kt` | G | 2 |
   | `governance/QodanaEntryPointRules.kt` | `qodana/QodanaEntryPointRules.kt` | G | 2 |
   | `governance/QodanaExcludeRules.kt` | `qodana/QodanaExcludeRules.kt` | G | 2 |
   | `governance/QodanaProfileCheck.kt` | `qodana/QodanaProfileCheck.kt` | G | 2 |
   | `governance/QodanaProfileRules.kt` | `qodana/QodanaProfileRules.kt` | G | 2 |
   | `governance/QodanaXml.kt` | `qodana/QodanaXml.kt` | G | 2 |
   | `governance/TestFixturesCheck.kt` | `testfixtures/TestFixturesCheck.kt` | G | 2 |

   The governed moves (G) are 25 files: 4 in Task 1 and 21 in Task 2.

4. **D-04 Functional tests.** A test lives in the test package of the concern it proves. `GradleFixture.kt` and the
   tests of the fixture itself, of shared helpers or of several plugins together stay in the root test package:
   `CiMavenMirrorFunctionalTest`, `ConventionsFunctionalTest`, `ExecutableOnPathFunctionalTest`,
   `GradleFixtureFileWatchingFunctionalTest`, `GradleFixtureRateLimitFunctionalTest`, `QualityGatesFunctionalTest`,
   `TestSuitesFunctionalTest`. `ClaudeSettingsFixtures.kt` serves only the `governance` tests and stays with them. No
   class is renamed; the lanes select classes by simple name (`classFilePatterns` with `**/` globs), so
   `functionalTestLaneClasses` needs no change. 19 files move, paths below
   `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/`; none is governed:

   | From | To | Task |
   |------|----|------|
   | `governance/DependencyLicenceCheckFunctionalTest.kt` | `licences/DependencyLicenceCheckFunctionalTest.kt` | 1 |
   | `governance/NoticeCheckFunctionalTest.kt` | `licences/NoticeCheckFunctionalTest.kt` | 1 |
   | `governance/GeneratedFileCheckFunctionalTest.kt` | `generatedfiles/GeneratedFileCheckFunctionalTest.kt` | 2 |
   | `governance/BuildScriptLintCheckFunctionalTest.kt` | `buildscripts/BuildScriptLintCheckFunctionalTest.kt` | 2 |
   | `CoverageTiersFunctionalTest.kt` | `coverage/CoverageTiersFunctionalTest.kt` | 2 |
   | `governance/DaemonJvmCheckFunctionalTest.kt` | `daemonjvm/DaemonJvmCheckFunctionalTest.kt` | 2 |
   | `governance/StaleSuppressionCheckFunctionalTest.kt` | `detekt/StaleSuppressionCheckFunctionalTest.kt` | 2 |
   | `DiagramsFunctionalTest.kt` | `diagrams/DiagramsFunctionalTest.kt` | 2 |
   | `governance/AdrCheckFunctionalTest.kt` | `documents/AdrCheckFunctionalTest.kt` | 2 |
   | `governance/PrTemplateCheckFunctionalTest.kt` | `documents/PrTemplateCheckFunctionalTest.kt` | 2 |
   | `governance/ToolingTableCheckFunctionalTest.kt` | `documents/ToolingTableCheckFunctionalTest.kt` | 2 |
   | `governance/UpstreamRecordCheckFunctionalTest.kt` | `documents/UpstreamRecordCheckFunctionalTest.kt` | 2 |
   | `FormattingFunctionalTest.kt` | `formatting/FormattingFunctionalTest.kt` | 2 |
   | `LineWidthFunctionalTest.kt` | `formatting/LineWidthFunctionalTest.kt` | 2 |
   | `ComposeVersionsFunctionalTest.kt` | `images/ComposeVersionsFunctionalTest.kt` | 2 |
   | `ContainerImageInputsFunctionalTest.kt` | `images/ContainerImageInputsFunctionalTest.kt` | 2 |
   | `governance/ImageReferenceCheckFunctionalTest.kt` | `images/ImageReferenceCheckFunctionalTest.kt` | 2 |
   | `governance/QodanaProfileCheckFunctionalTest.kt` | `qodana/QodanaProfileCheckFunctionalTest.kt` | 2 |
   | `governance/TestFixturesCheckFunctionalTest.kt` | `testfixtures/TestFixturesCheckFunctionalTest.kt` | 2 |

   `.gitignore` ignores every `coverage/` directory (line 115, for coverage reports) and negates only the main coverage
   package (line 117), so the functional-test `coverage/` directory would be ignored. Before the moves of Task 2 the
   negation `!/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/coverage/` goes directly below
   line 117, and the comment above them says that the coverage policy of the build and its functional tests are source
   code (TEST-08), not coverage reports. No other new directory matches a rule (checked with `git check-ignore
   --no-index` on every new path), and the ignore gate of D-11 proves it for the final tree.

5. **D-05 The only content changes in build-logic.** Each moved file gets the `package` line of its new directory.
   Imports are written where ktfmt puts them: one block sorted by ASCII order of the whole name, so upper-case names
   come before lower-case ones (`buildlogic.GradleFixture` before `buildlogic.addTest`, `buildlogic.ExecutableOnPath`
   before `buildlogic.diagrams...`, `groovy...` before `io.github...` before `java...`). Besides the package lines:

   - `coverage/CoverageTiers.kt` line 4: the import of `parseSecurely` comes from `qodana` (same line, no shift).
   - `detekt/StaleSuppressionCheck.kt`: imports of `io.github.aanbrn.courses.buildlogic.qodana.childElements` and
     `...qodana.parseSecurely` after `groovy.json.JsonSlurper` (two new lines 5-6).
   - `formatting/GitIgnoredPaths.kt` and `formatting/VerifyNodeVersion.kt`: `import
     io.github.aanbrn.courses.buildlogic.ExecutableOnPath` as the first import (new line 4), because their KDoc links
     `[ExecutableOnPath]`, which Dokka must resolve.
   - Functional tests that leave the root test package import what they use from it:
     `coverage/CoverageTiersFunctionalTest.kt`, `formatting/FormattingFunctionalTest.kt` and
     `formatting/LineWidthFunctionalTest.kt` import `io.github.aanbrn.courses.buildlogic.GradleFixture`;
     `diagrams/DiagramsFunctionalTest.kt` and `images/ComposeVersionsFunctionalTest.kt` import `GradleFixture` and
     `changeCatalog`; `images/ContainerImageInputsFunctionalTest.kt` imports `GradleFixture`, `addTest` and
     `changeCatalog`. The tests that move from one sub-package to another already import `GradleFixture`.
   - Fixture build scripts held in strings: `licences/DependencyLicenceCheckFunctionalTest.kt` line 238 imports
     `io.github.aanbrn.courses.buildlogic.licences.DependencyLicenceCheck`, and
     `documents/UpstreamRecordCheckFunctionalTest.kt` line 27 imports
     `io.github.aanbrn.courses.buildlogic.documents.UpstreamRecordCheck`.
   - The two path strings of the detekt gate: `QualityGatesFunctionalTest.kt` line 16 (`GATE_SOURCE`) and the comment
     of `build-logic/build.gradle.kts` line 147 name `src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektCompilerErrorGate.kt`.
   - The convention plugins import the new packages, each block in ktfmt order:
     `courses.licences` line 2 `licences.DependencyLicenceCheck`; `courses.test-suites` line 2
     `images.ContainerImageArguments`; `courses.kotlin-library` lines 3-8 `detekt.DetektCompilerErrorGate`,
     `detekt.StaleSuppressionCheck`, `detekt.StaleSuppressionVariants`, `readJavaMajorVersion`,
     `testfixtures.TestFixturesCheck`, `testfixtures.testFixturesConsumers`; `courses.root` lines 2-10
     `ExecutableOnPath`, `diagrams.CheckDiagrams`, `diagrams.RenderDiagrams`, `formatting.GitIgnoredPaths`,
     `formatting.VerifyFormatterBinary`, `formatting.VerifyNodeVersion`, `images.ComposeVersions`,
     `images.GenerateComposeVersions`, `readJavaMajorVersion`; `courses.governance` lines 2-14
     `buildscripts.BuildScriptLintCheck`, `daemonjvm.DaemonJvmConsistencyCheck`, `documents.AdrCheck`,
     `documents.PrTemplateCheck`, `documents.ToolingTableCheck`, `documents.UpstreamRecordCheck`,
     `generatedfiles.GeneratedFileCheck`, `governance.AskRulesCheck`, `governance.ConfigPolicyCheck`,
     `images.ComposeVersions`, `images.ImageReferenceCheck`, `licences.NoticeCheck`, `qodana.QodanaProfileCheck` (each
     name prefixed by `io.github.aanbrn.courses.buildlogic.`; the line counts of every block stay the same).

   Nothing else changes: no KDoc, no comment, no code. The prose "the governance checks" in the KDoc of `FrontMatter`
   names the checks of the governance plugin, which `AdrCheck` and `UpstreamRecordCheck` still are, and stays.

6. **D-06 The governed boundary stays exactly where it is.** ADR-0041 decides what is governed; the move must neither
   narrow nor widen it. Today the entry `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/**`
   governs every file of the `governance` package, and a file entry governs `GitIgnoredPaths.kt`. After the move the
   section "The Gradle governance checks and their wiring" of `governance/governed-paths.txt` lists, below the two
   plugin entries and in this order (prefix `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/`):
   `buildscripts/**`, `daemonjvm/**`, `detekt/**`, `documents/**`, `generatedfiles/**`, `governance/**`,
   `images/ImageReferenceCheck.kt`, `licences/**`, `qodana/**`, `testfixtures/**`. A whole package is governed where
   every file of it was (`generatedfiles/**` governs `GeneratedFileCheck.kt`, which `governance/**` governed before);
   `ImageReferenceCheck` shares its package with the ungoverned `ComposeVersions` and `ContainerImageArguments` and
   gets a file entry. The entry of `GitIgnoredPaths.kt` in the formatter section moves to
   `formatting/GitIgnoredPaths.kt`. The section comment gains two sentences: "The checks live in one package per
   concern; ImageReferenceCheck shares its package with ungoverned code, so it is listed by file. A new package or a
   check file outside these entries needs an entry of its own." `.claude/settings.json` gets exactly one
   `Edit(/<entry>)` ask rule per entry, in the same order at the same place as today's rules. No other entry, comment
   or rule changes.

   Width: the boundary stays exactly as wide as at the merge base. The same 36 files under `build-logic/src` are
   governed, no file loses or gains governance, and only the entry that covers a file changes. A new file in a governed
   package is governed, as a new file of the `governance` package was. A new check in a new package or in an
   ungoverned one (the root package, `images`, `formatting`) is not caught by any entry, unlike today, when every check
   landed in `governance/`. So Task 3 adds the rule to the build-logic conventions that such a file gets its own entry
   and ask rule (D-08).

7. **D-07 Governed files are changed with the file tools; their moves need the author's permission.** The hooks of
   ADR-0015 see only the Edit and Write tools. `git mv` of a governed file is a shell write the hooks cannot see, so the
   25 moves marked G in D-03 run only with the author's explicit permission, which the orchestrator obtains before
   dispatch and states in the dispatch prompt (the precedent is the author's answer "Allow both removals" for the two
   governed `git rm` of work plan unit D3). Every content change of a governed file (the moved files, the plugins,
   `build-logic/build.gradle.kts`, `coverage/CoverageTiers.kt`, `governance/governed-paths.txt`,
   `.claude/settings.json`) uses the Edit tool; a partial Read of a file's first lines is enough before an Edit of its
   header. Do not run `spotlessApply` over governed files: write imports in ktfmt order, and fix a `spotlessCheck`
   finding with the Edit tool. When a hook asks and the author declines, stop and report; never work around it. The
   executor runs in an agent worktree (`.claude/worktrees/agent-<id>`), where the edit hook stays silent; the governed
   changes reach the author through `ask-governed-merge.sh` when the orchestrator merges the branch back, and the
   orchestrator obtains the approval of the 25 moves and of the `.claude/settings.json` ask-rule edits before dispatch.

8. **D-08 Citations follow the move; history keeps its paths.** Current citations follow: the codebase map
   (`.planning/codebase/ARCHITECTURE.md`, `CONCERNS.md`, `CONVENTIONS.md`, `STACK.md`, `STRUCTURE.md`, `TESTING.md`,
   edited by hand by the write-codebase-map skill, `last_mapped_commit` unchanged), the generated `.claude/CLAUDE.md`
   (regenerated, never edited), `docs/upstream/0016-detekt-compiler-plugins.md` (seven site paths; its `updated` date
   becomes the date of the edit, as quick task 261222-x3o did for UP-0006), the pending todos that cite moved paths
   (eleven files besides the todo of this plan), and `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md` (E2 done;
   the label of F6, which moves `checkTestFixtures`, names the `testfixtures` package). History keeps its paths: phase,
   quick, milestone and debug records, completed todos, the bullets of the E2 entry in the work plan, and the
   historical sentence of ADR-0015 about the governance package. `scripts/governance/test-check-pr.sh` lines 887 and
   918 cite `governance/ConfigPolicyCheck.kt` and `governance/AskRulesCheckFunctionalTest.kt`, which stay, so it does not
   change. The todo of this plan is completed with `todo complete`; its text stays and gains an Outcome.
   Three edits go beyond a path. First, `STACK.md` lines 105-107 name the root files `ComposeVersions.kt` and
   `ContainerImageArguments.kt` by bare name in a list of what lives below the build-logic package root, which no path
   gate can see; the list becomes a pointer to the package list of `STRUCTURE.md`, its one owner (ADR-0029, question 2:
   two copies of the list are how this one went stale). Second, the "Gradle code" bullet of `CONVENTIONS.md` (lines
   391-392), the map's own rule for build-logic code, states two rules in its continuation lines: task classes go into
   the sub-package of `io.github.aanbrn.courses.buildlogic` named after their one concern, and the root package keeps
   only helpers that several packages or plugins share (D-01, ADR-0029); and a new or moved build-logic file that holds
   a governance check, or a helper that such a check relies on, gets its own entry in `governance/governed-paths.txt`
   and its ask rule in `.claude/settings.json` unless a package entry already covers it (ADR-0041 owns the scope of the
   list, `checkClaudeAskRules` pairs entries and rules). The first line of the bullet, the only line that the generator
   copies into `.claude/CLAUDE.md`, stays as it is, so the generated file changes only in its one citation line and the
   lane rule below holds. Third, the pending todo "Move parseSecurely into a shared secure-XML helper" moves
   `QodanaXml.kt` into the ungoverned root package, so its Solution gains the same note: the renamed file gets its own
   entry and ask rule, as `QodanaXml.kt` is governed today.
   Lane rule: work plan unit D3 edits `docs/tooling.md`, the Build Rules of `.claude/CLAUDE.md` and ADR-0019, 0028,
   0037, 0041 and 0045; this plan changes those files only on lines that cite a moved build-logic path. D3 merged in
   `7428d255` and added none: the citation search of D-11 over `origin/main` finds the same 119 lines as over the old
   merge base `8b5992c9`, and D3 touched no file of this plan besides `.claude/CLAUDE.md` and the work plan note.

9. **D-09 Line numbers that move.** The import lines of D-05 shift the lines below them; a todo citation follows the
   text it cites. The front matter entries of every pending todo are checked by the line gate of D-11; the prose
   citations below are listed because no gate reads prose.

   | File (after the move) | Shift | Citations to update |
   |-----------------------|-------|---------------------|
   | `detekt/StaleSuppressionCheck.kt` | +2 from old line 5 | todo `share-one-manifest-type...`: front matter `:70-80` and prose `(:70-80)` become `72-82`; todo `move-parsesecurely...`: front matter `:88` and the prose `StaleSuppressionCheck.kt:88` become `90` |
   | `formatting/VerifyNodeVersion.kt` | +1 from old line 4 | todo `share-one-major-version...`: front matter and prose `61-82`, `86-87`, `91-93` become `62-83`, `87-88`, `92-94` |
   | `formatting/GitIgnoredPaths.kt` | +1 from old line 4 | no line citation |
   | `coverage/CoverageTiers.kt` | none (line 4 changes in place) | the prose `coverage/CoverageTiers.kt:4` of todo `move-parsesecurely...` stays |

   The todo `move-parsesecurely...` also describes the package: its prose `governance/QodanaXml.kt:20` becomes
   `qodana/QodanaXml.kt:20`, "imports it from the `governance` package" becomes "imports it from the `qodana`
   package", and "depends on governance for a helper" becomes "depends on qodana for a helper". All other cited lines
   keep their numbers, because the move changes only the `package` line, which keeps its place.

10. **D-10 Execution rules.**
    - Preconditions: work plan unit D3 has merged (`7428d255`) and this branch contains it and `origin/main`
      (`git merge-base --is-ancestor 7428d255 HEAD` and `git merge-base --is-ancestor origin/main HEAD` exit 0, and
      `grep -c link-anchors scripts/lint.sh` is at least 1); the dispatch prompt states the author's permission of D-07;
      Docker answers `docker info` (the regression-gate build runs the integration suites).
    - Worktree: the executor runs in an agent worktree (D-07).
    - GSD tools: `T=.claude/gsd-core/bin/gsd-tools.cjs; test -f "$T" || T="$(sed -n 's|^gitdir: \(.*\)/\.git/worktrees/.*$|\1|p' .git)/$T"; test -f "$T"`
      resolves the installation of the checkout or, in a worktree without one, of the main checkout.
    - Run each line of a verify block as its own Bash call; every line must exit 0. Each git command runs on its own;
      `mkdir -p` of a target directory comes before the `git mv` into it, and one `git mv` moves all files of one
      source directory into one target directory.
    - Stage with plain `git add` of the task's paths; `git mv` stages its renames itself. Commit after the task's
      verify block passes, with the message given in the task. Do not edit `.planning/STATE.md`.
    - Long gates: wait for them as verify-before-commit section 4 says; run Qodana as its section 3 says, with an own
      `QODANA_WORK_DIR` under `$HOME` when another session may run Qodana at the same time.

11. **D-11 Verification design.** Gates run from the checkout root; baselines were measured at the merge base
    `8b5992c9` and hold at `origin/main` `7428d255`, the merge base after the branch merges D3: D3 changed nothing under
    `build-logic`, no governed build-logic entry and no file that a gate reads besides `.claude/CLAUDE.md` and the work
    plan note, and the citation search finds the same 119 lines there.
    - Behaviour: the functional tests of each moved package run by package name
      (`--tests 'io.github.aanbrn.courses.buildlogic.<package>.*'`, which fails when no test is in the package), the
      real checks run on the repository (`checkNotice`, `checkClaudeAskRules`, `checkDependencyLicences`), then
      `:build-logic:check` and the regression-gate build `mise x -- ./gradlew build --console=plain`, which includes
      `:build-logic:check`, both architecture suites and every governance check, with the configuration cache and
      isolated projects that `gradle.properties` turns on with problems failing the build.
    - Pure move: the diff of `build-logic` against the merge base is the expected number of renames, and every other
      changed line is a `package` or an `import` line of `io.github.aanbrn.courses.buildlogic` or one of the two path
      strings of D-05.
    - Layout: the `.kt` files below the two package roots are exactly the lists of D-03 and D-04; every `.kt` file
      under `build-logic/src` declares the package of its directory; `git check-ignore --no-index` matches no file
      under `build-logic/src`.
    - Governed status: a snapshot line writes the merge-base copies of `build-logic/src`, the pending todos and the
      governed list to `build-logic/build/tmp/axb/` (git-ignored) and the rename list next to them; an evaluation line
      then checks, with the matcher of `scripts/governance/governed-paths.sh`, that every file keeps its governed
      status across its rename and that no entry outside the build-logic packages changed. A guard run showed that
      dropping the `licences/**` entry after the tracer moves reports four changed files and fails.
    - Citations: `git grep` finds no current citation of an old path or package (119 lines at the merge base, history
      excluded), every front matter line citation of a pending todo shows the same text as at the merge base, the
      prose citations of D-09 changed, `STACK.md` names no moved root file by bare name, the "Gradle code" bullet
      states the package rule and the governed-entry rule and the parseSecurely todo the governed-entry note, and the
      diff of `.claude/CLAUDE.md` is the one regenerated citation line.
</planning_decisions>

<detector_outcomes>
- API coverage checkpoint (`workflow.api_coverage_gate` is true): the detector ran over this plan and returned
  `detected: false` with no signal, so it does not fire and no `COVERAGE.md` is needed.
- Assumption-delta checkpoint (`workflow.assumption_delta` is not set): `assumption-delta scan 261223-axb` returned
  `{"skipped": true, "reason": "phase_unresolved"}`, so it does not fire; a quick task has no ROADMAP phase section.
- Schema push gate (`workflow.schema_push_detection` is not set): skipped; no ORM schema file is in scope.
- Security (`workflow.security_enforcement` true, ASVS level 1, block on high): the `<threat_model>` below; no high
  threat is left unmitigated.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: Move the licence checks into a licences package, end to end from the plugins to the governed list</name>
  <files>build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheck.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicenceExpression.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/LicencePolicy.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/DependencyLicenceCheckFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheckFunctionalTest.kt, build-logic/src/main/kotlin/courses.licences.gradle.kts, build-logic/src/main/kotlin/courses.governance.gradle.kts, governance/governed-paths.txt, .claude/settings.json</files>
  <precondition>The branch contains origin/main with work plan unit D3 merged (`git merge-base --is-ancestor 7428d255 HEAD` and `git merge-base --is-ancestor origin/main HEAD` exit 0 and `grep -c link-anchors scripts/lint.sh` prints at least 1), the dispatch prompt states the author's permission for the governed `git mv` of D-07, and `docker info` succeeds.</precondition>
  <read_first>
    - .planning/todos/pending/2026-12-20-split-the-build-logic-packages-by-concern.md
    - governance/governed-paths.txt lines 1-40 (header, boundary rule, cost) and 165-183 (the section of D-06)
    - .claude/settings.json lines 35-50 (the ask rules next to the governance entry)
    - build-logic/src/main/kotlin/courses.licences.gradle.kts lines 1-35 and courses.governance.gradle.kts lines 1-16 and 130-140
    - the first 12 lines of each file that this task moves, and lines 230-245 of the licence functional test
    - .claude/skills/verify-before-commit/SKILL.md sections 1 to 4
  </read_first>
  <action>
Wire the thinnest whole path of the split, one concern through every layer it has: main sources, functional tests,
both convention plugins that apply it, and the governed list with its ask rule (D-01, D-02).

1. Check the precondition. `mkdir -p` the `licences` directories under the main and the functional-test package roots.
2. Move the four licence files of D-03 (Task 1 rows) with one `git mv` into the main `licences/` directory, and the two
   licence tests of D-04 with one `git mv` into the functional-test `licences/` directory. These are governed moves of
   D-07: run them only with the permission the precondition names.
3. With the Edit tool, set the `package` line of the six files to `io.github.aanbrn.courses.buildlogic.licences`, and
   the import inside the fixture build script of the dependency-licence test (line 238) to the `licences` package
   (D-05).
4. Edit the plugin imports (D-05): `courses.licences.gradle.kts` line 2 imports `DependencyLicenceCheck` from
   `licences`; in `courses.governance.gradle.kts` the `NoticeCheck` import comes from `licences` and moves below the
   last `governance` import, keeping the block sorted.
5. Edit `governance/governed-paths.txt` (D-06): add the entry
   `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/**` directly below the `governance/**`
   entry, and add the matching `Edit(/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/**)` ask
   rule directly below the `governance/**` rule of `.claude/settings.json`. Task 2 orders the whole section as D-06
   says.
6. Run the verify block. Then stage and commit with the message
   `refactor(quick-261223-axb): move the licence checks into a licences package`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew --console=plain :build-logic:functionalTest --tests 'io.github.aanbrn.courses.buildlogic.licences.*' --rerun</automated>
    <!-- exit status, licence tests by package name (Gradle fails when no test is in the package): [HEAD=1 EXPECT==0 @8b5992c9 GUARD MUTATION: leave a licence test in its old package] -->
    <automated>mise x -- ./gradlew --console=plain checkNotice --rerun checkClaudeAskRules --rerun :contracts-kernel:checkDependencyLicences --rerun</automated>
    <!-- exit status, real checks on the repository: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: drop the licences ask rule and checkClaudeAskRules fails] -->
    <automated>D=$(git diff -M -U0 --merge-base origin/main -- build-logic) || exit 1; L=$(printf '%s\n' "$D" | grep -E '^[-+]' | grep -Ev '^(---|\+\+\+) ' | grep -Ev '^[-+] *(package|import) io\.github\.aanbrn\.courses\.buildlogic(\.[A-Za-z]+)*$' | grep -Ev 'courses/buildlogic/(governance|detekt)/DetektCompilerErrorGate\.kt' || true); N=$(printf '%s\n' "$D" | grep -c '^rename to ' || true); printf 'renames %s, other changed lines [%s]\n' "$N" "$L"; test "$N" = 6 && test -z "$L"</automated>
    <!-- renames, with no other changed line: [HEAD=0 EXPECT==6 @8b5992c9 GUARD MUTATION: change a KDoc line of a moved file and the gate lists it and fails] -->
    <automated>MB=$(git merge-base HEAD origin/main) || exit 1; mkdir -p build-logic/build/tmp/axb/base || exit 1; git archive --output=build-logic/build/tmp/axb/base.tar "$MB" build-logic/src .planning/todos/pending governance/governed-paths.txt || exit 1; git diff -M --name-status --merge-base origin/main --output=build-logic/build/tmp/axb/renames.txt -- build-logic/src || exit 1; tar -xf build-logic/build/tmp/axb/base.tar -C build-logic/build/tmp/axb/base</automated>
    <!-- exit status, snapshot for the next line: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: without a fetched origin/main the merge-base step fails and the line exits 1] -->
    <automated>bash -c 'set -euo pipefail; export LC_ALL=C; . scripts/governance/governed-paths.sh; S=build-logic/build/tmp/axb; OLD=(); while IFS= read -r g; do OLD+=("$g"); done < <(governed_globs "$S/base/governance/governed-paths.txt"); NEW=(); while IFS= read -r g; do NEW+=("$g"); done < <(governed_globs governance/governed-paths.txt); rest() { printf "%s\n" "$@" | grep -v "^build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/" || true; }; [ "$(rest "${OLD[@]}")" = "$(rest "${NEW[@]}")" ] || { echo "governed entries outside the build-logic packages changed"; exit 1; }; n=0; g=0; bad=0; while IFS= read -r o; do p=$(awk -F"\t" -v o="$o" "\$1 ~ /^R/ && \$2 == o {print \$3}" "$S/renames.txt"); p=${p:-$o}; [ -f "$p" ] || { echo "missing after the move: $p"; bad=$((bad+1)); continue; }; a=0; b=0; first_governed_glob "$o" "${OLD[@]}" >/dev/null && a=1; first_governed_glob "$p" "${NEW[@]}" >/dev/null && b=1; n=$((n+1)); g=$((g+b)); [ "$a" = "$b" ] || { echo "governed status changed: $o ($a) -> $p ($b)"; bad=$((bad+1)); }; done < <(cd "$S/base" && find build-logic/src -type f | sort); echo "files $n, governed $g, changed governed status $bad"; [ "$bad" = 0 ] && [ "$n" -gt 0 ]'</automated>
    <!-- files whose governed status changed, of 81 files with 36 governed: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: without the licences entry the four licence files report a change and the gate fails, shown on a scratch clone] -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- exit status, module and regression gates of verify-before-commit: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: a plugin import left on the governance package fails compileKotlin of build-logic] -->
  </verify>
  <done>The four licence types and their two tests live in the `licences` packages and pass there; `checkNotice`,
  `checkDependencyLicences` and `checkClaudeAskRules` run on the repository through the new imports; the diff of
  `build-logic` is six renames plus package and import lines; every build-logic file keeps its governed status;
  `:build-logic:check` and the regression-gate build pass; one commit holds the slice.</done>
</task>

<task type="auto">
  <name>Task 2: Move every other check into the package of its concern and govern the new packages</name>
  <files>the 25 main files of D-03 marked Task 2, the 17 functional-test files of D-04 marked Task 2, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/QualityGatesFunctionalTest.kt, build-logic/src/main/kotlin/courses.governance.gradle.kts, build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts, build-logic/src/main/kotlin/courses.root.gradle.kts, build-logic/src/main/kotlin/courses.test-suites.gradle.kts, build-logic/build.gradle.kts, governance/governed-paths.txt, .claude/settings.json, .gitignore</files>
  <precondition>Task 1 is committed.</precondition>
  <read_first>
    - planning decisions D-02 to D-07 of this plan
    - build-logic/src/main/kotlin/courses.governance.gradle.kts, courses.kotlin-library.gradle.kts, courses.root.gradle.kts and courses.test-suites.gradle.kts, the import blocks (first 16 lines each)
    - build-logic/build.gradle.kts lines 140-150 and 370-440 (the detekt gate copy and the lanes)
    - governance/governed-paths.txt lines 165-183 and 250-262; .claude/settings.json lines 35-90
    - .gitignore lines 110-118
    - the first 12 lines of each file that this task moves or edits, and the lines that D-05 names
  </read_first>
  <action>
Move the rest of the packages of D-02, one target directory at a time, and keep every check wired and governed (D-02 to
D-07).

1. Add the negation of D-04 to `.gitignore` directly below line 117 and extend the comment above the two negations,
   so the functional-test `coverage/` directory is tracked before anything moves into it (`.gitignore` is not governed).
   Then, for each target package of D-03 and D-04 (Task 2 rows): `mkdir -p` the target directory, then one `git mv` per
   source directory moves that package's files into it. The `generatedfiles` packages are the targets of
   `GeneratedFileCheck.kt` and `GeneratedFileCheckFunctionalTest.kt`. The 21 governed moves run only with the permission
   of D-07.
2. Set the `package` line of every moved file to its new directory with the Edit tool (D-05).
3. Make the import edits of D-05: `CoverageTiers.kt`, `StaleSuppressionCheck.kt`, `GitIgnoredPaths.kt`,
   `VerifyNodeVersion.kt`, the five functional tests that leave the root test package, the fixture import string of the
   upstream-record test, and the import blocks of `courses.governance`, `courses.kotlin-library`, `courses.root` and
   `courses.test-suites` exactly as D-05 lists them. `GeneratedFileCheckFunctionalTest` keeps its import of
   `GradleFixture`.
4. Point the two path strings of the detekt gate (D-05) at the `detekt` directory: `GATE_SOURCE` of
   `QualityGatesFunctionalTest.kt` and the comment of `build-logic/build.gradle.kts` line 147.
5. Edit `governance/governed-paths.txt` and `.claude/settings.json` to the entries, comment sentences and rules of
   D-06, including the moved entry of `formatting/GitIgnoredPaths.kt` and its rule; the entry `generatedfiles/**` and
   its rule govern `GeneratedFileCheck.kt`, which `governance/**` governed before. The section keeps the `licences/**`
   entry of Task 1 at its place in the D-06 order.
6. Compile and fix only what the move itself breaks (a missed import or package line). A compile error that asks for
   any other change means the move map is wrong for that type: stop and report it instead of changing code.
7. Run the verify block. Then stage and commit with the message
   `refactor(quick-261223-axb): split the build-logic packages by concern`.
  </action>
  <verify>
    <automated>M='ExecutableOnPath.kt JavaVersionFile.kt buildscripts/BuildScriptLintCheck.kt coverage/CoverageTiers.kt daemonjvm/DaemonJvmConsistencyCheck.kt detekt/DetektCompilerErrorGate.kt detekt/DetektSuppressionSites.kt detekt/StaleSuppressionCheck.kt detekt/StaleSuppressionVariants.kt diagrams/CheckDiagrams.kt diagrams/DiagramStamp.kt diagrams/RenderDiagrams.kt documents/AdrCheck.kt documents/FrontMatter.kt documents/MarkdownOutline.kt documents/PrTemplateCheck.kt documents/ToolingTableCheck.kt documents/UpstreamRecordCheck.kt formatting/GitIgnoredPaths.kt formatting/VerifyFormatterBinary.kt formatting/VerifyNodeVersion.kt generatedfiles/GeneratedFileCheck.kt governance/AskRulesCheck.kt governance/ConfigPolicyCheck.kt governance/GovernanceHooks.kt governance/GovernedPaths.kt images/ComposeVersions.kt images/ContainerImageArguments.kt images/ImageReferenceCheck.kt licences/DependencyLicenceCheck.kt licences/LicenceExpression.kt licences/LicencePolicy.kt licences/NoticeCheck.kt qodana/QodanaEntryPointRules.kt qodana/QodanaExcludeRules.kt qodana/QodanaProfileCheck.kt qodana/QodanaProfileRules.kt qodana/QodanaXml.kt testfixtures/TestFixturesCheck.kt'; F='CiMavenMirrorFunctionalTest.kt ConventionsFunctionalTest.kt ExecutableOnPathFunctionalTest.kt GradleFixture.kt GradleFixtureFileWatchingFunctionalTest.kt GradleFixtureRateLimitFunctionalTest.kt QualityGatesFunctionalTest.kt TestSuitesFunctionalTest.kt buildscripts/BuildScriptLintCheckFunctionalTest.kt coverage/CoverageTiersFunctionalTest.kt daemonjvm/DaemonJvmCheckFunctionalTest.kt detekt/StaleSuppressionCheckFunctionalTest.kt diagrams/DiagramsFunctionalTest.kt documents/AdrCheckFunctionalTest.kt documents/PrTemplateCheckFunctionalTest.kt documents/ToolingTableCheckFunctionalTest.kt documents/UpstreamRecordCheckFunctionalTest.kt formatting/FormattingFunctionalTest.kt formatting/LineWidthFunctionalTest.kt generatedfiles/GeneratedFileCheckFunctionalTest.kt governance/AskRulesCheckFunctionalTest.kt governance/AskRulesCheckHooksFunctionalTest.kt governance/AskRulesCheckInputShapeFunctionalTest.kt governance/ClaudeSettingsFixtures.kt governance/ConfigPolicyCheckFunctionalTest.kt governance/GovernedPathsFormatFunctionalTest.kt images/ComposeVersionsFunctionalTest.kt images/ContainerImageInputsFunctionalTest.kt images/ImageReferenceCheckFunctionalTest.kt licences/DependencyLicenceCheckFunctionalTest.kt licences/NoticeCheckFunctionalTest.kt qodana/QodanaProfileCheckFunctionalTest.kt testfixtures/TestFixturesCheckFunctionalTest.kt'; P=build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/; Q=build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/; GM=$(find "$P" -type f -name '*.kt' | sed "s|^$P||" | LC_ALL=C sort | tr '\n' ' '); GF=$(find "$Q" -type f -name '*.kt' | sed "s|^$Q||" | LC_ALL=C sort | tr '\n' ' '); printf 'main [%s]\nfunctionalTest [%s]\n' "$GM" "$GF"; test "$GM" = "$M " && test "$GF" = "$F "</automated>
    <!-- exit status, layout equals the lists of D-03 and D-04: [HEAD=1 EXPECT==0 @8b5992c9 GUARD MUTATION: leave one file in its old directory] -->
    <automated>BAD=$(find build-logic/src -name '*.kt' | while IFS= read -r f; do d=$(dirname "$f" | sed 's|^build-logic/src/[A-Za-z]*/kotlin/||; s|/|.|g'); p=$(sed -n 's/^package //p' "$f" | head -1); test "$p" = "$d" || echo "$f"; done); N=$(find build-logic/src -name '*.kt' | wc -l | tr -d ' '); printf 'kt files %s, package off its directory [%s]\n' "$N" "$BAD"; test -z "$BAD" && test "$N" = 72</automated>
    <!-- files whose package is off their directory, of 72: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: move a file without editing its package line] -->
    <automated>S=$(find build-logic/src -type f) || exit 1; I=$(printf '%s\n' "$S" | git check-ignore --no-index -v --stdin); rc=$?; printf 'ignored files under build-logic/src [%s]\n' "$I"; test "$rc" = 1</automated>
    <!-- exit status of check-ignore, 1 when no file under build-logic/src matches an ignore rule: [HEAD=1 EXPECT==1 @8b5992c9 GUARD MUTATION: move CoverageTiersFunctionalTest.kt into the functional-test coverage directory without the .gitignore negation, and check-ignore exits 0] -->
    <automated>D=$(git diff -M -U0 --merge-base origin/main -- build-logic) || exit 1; L=$(printf '%s\n' "$D" | grep -E '^[-+]' | grep -Ev '^(---|\+\+\+) ' | grep -Ev '^[-+] *(package|import) io\.github\.aanbrn\.courses\.buildlogic(\.[A-Za-z]+)*$' | grep -Ev 'courses/buildlogic/(governance|detekt)/DetektCompilerErrorGate\.kt' || true); N=$(printf '%s\n' "$D" | grep -c '^rename to ' || true); printf 'renames %s, other changed lines [%s]\n' "$N" "$L"; test "$N" = 48 && test -z "$L"</automated>
    <!-- renames, with no other changed line: [HEAD=0 EXPECT==48 @8b5992c9 GUARD MUTATION: edit any code line of a moved file] -->
    <automated>MB=$(git merge-base HEAD origin/main) || exit 1; mkdir -p build-logic/build/tmp/axb/base || exit 1; git archive --output=build-logic/build/tmp/axb/base.tar "$MB" build-logic/src .planning/todos/pending governance/governed-paths.txt || exit 1; git diff -M --name-status --merge-base origin/main --output=build-logic/build/tmp/axb/renames.txt -- build-logic/src || exit 1; tar -xf build-logic/build/tmp/axb/base.tar -C build-logic/build/tmp/axb/base</automated>
    <automated>bash -c 'set -euo pipefail; export LC_ALL=C; . scripts/governance/governed-paths.sh; S=build-logic/build/tmp/axb; OLD=(); while IFS= read -r g; do OLD+=("$g"); done < <(governed_globs "$S/base/governance/governed-paths.txt"); NEW=(); while IFS= read -r g; do NEW+=("$g"); done < <(governed_globs governance/governed-paths.txt); rest() { printf "%s\n" "$@" | grep -v "^build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/" || true; }; [ "$(rest "${OLD[@]}")" = "$(rest "${NEW[@]}")" ] || { echo "governed entries outside the build-logic packages changed"; exit 1; }; n=0; g=0; bad=0; while IFS= read -r o; do p=$(awk -F"\t" -v o="$o" "\$1 ~ /^R/ && \$2 == o {print \$3}" "$S/renames.txt"); p=${p:-$o}; [ -f "$p" ] || { echo "missing after the move: $p"; bad=$((bad+1)); continue; }; a=0; b=0; first_governed_glob "$o" "${OLD[@]}" >/dev/null && a=1; first_governed_glob "$p" "${NEW[@]}" >/dev/null && b=1; n=$((n+1)); g=$((g+b)); [ "$a" = "$b" ] || { echo "governed status changed: $o ($a) -> $p ($b)"; bad=$((bad+1)); }; done < <(cd "$S/base" && find build-logic/src -type f | sort); echo "files $n, governed $g, changed governed status $bad"; [ "$bad" = 0 ] && [ "$n" -gt 0 ]'</automated>
    <!-- files whose governed status changed, of 81 files with 36 governed: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: omit the file entry of ImageReferenceCheck] -->
    <automated>mise x -- ./gradlew --console=plain spotlessCheck checkClaudeAskRules :code-rules:architectureTest --tests '*PackageCycleArchitectureTest' --rerun</automated>
    <!-- exit status, formatting, ask rules and package rings: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: import a sub-package type into a root helper that the sub-package imports back] -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- exit status, module and regression gates with the configuration cache and isolated projects: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: a moved type without its import in courses.root fails compilation] -->
  </verify>
  <done>The two package roots hold exactly the files of D-03 and D-04, each declaring the package of its directory, and
  no file under `build-logic/src` matches a `.gitignore` rule; the diff of `build-logic` is 48 renames plus the package,
  import and two path lines of D-05; every build-logic file keeps its governed status and the ask rules match the list;
  Spotless, the package-ring test, `:build-logic:check` and the regression-gate build pass; one commit holds the
  task.</done>
</task>

<task type="auto">
  <name>Task 3: Make every current citation follow the move, complete the todo and pass the final gates</name>
  <files>.planning/codebase/ARCHITECTURE.md, .planning/codebase/CONCERNS.md, .planning/codebase/CONVENTIONS.md, .planning/codebase/STACK.md, .planning/codebase/STRUCTURE.md, .planning/codebase/TESTING.md, .claude/CLAUDE.md, docs/upstream/0016-detekt-compiler-plugins.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, the eleven pending todos of files_modified, .planning/todos/pending/2026-12-20-split-the-build-logic-packages-by-concern.md, .planning/todos/completed/2026-12-20-split-the-build-logic-packages-by-concern.md</files>
  <precondition>Task 2 is committed.</precondition>
  <read_first>
    - .claude/skills/write-codebase-map/SKILL.md
    - planning decisions D-08 and D-09 of this plan
    - the lines that the citation gate of this task lists before the edits (run it first)
    - .planning/codebase/STRUCTURE.md lines 110-115, .planning/codebase/CONVENTIONS.md lines 390-396 and
      .planning/codebase/STACK.md lines 103-108
    - docs/upstream/0016-detekt-compiler-plugins.md lines 1-12 and 76-90
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md lines 264-275 and 395-400, and the done line of H2 (line 517)
    - .planning/todos/completed/2026-12-15-fix-the-flaky-generatedfilecheck-and-askrulescheckhooks-func.md (an Outcome)
  </read_first>
  <action>
Follow the move in every current citation, close the todo, and pass the gates of the whole unit (D-08, D-09).

1. Run the citation gate of this task once to list every stale line; it names the files of D-08 plus any line that
   work plan unit D3 added. Edit each listed citation to the new path or package of D-03 or D-04.
2. The map documents, by hand and by the write-codebase-map skill (D-08): the cited paths of `ARCHITECTURE.md`,
   `CONCERNS.md` (line 105 now cites `generatedfiles/GeneratedFileCheckFunctionalTest.kt`), `CONVENTIONS.md`,
   `STACK.md` and `TESTING.md`. In `STACK.md` the continuation lines 105-107 of the convention-plugin bullet stop
   listing files and say that the supporting Kotlin classes live in one package per concern under the package root, as
   the build-logic section of `.planning/codebase/STRUCTURE.md` lists them (D-08); line 104, which the generator copies,
   stays.
   `CONCERNS.md` line 123 recommends a new check "in a package of its concern under
   `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/`". In `STRUCTURE.md` the build-logic Contains line
   lists the task-class packages with the purpose of D-02 each, in code spans with a trailing slash (`buildscripts/`,
   `coverage/`, `daemonjvm/`, `detekt/`, `diagrams/`, `documents/`, `formatting/`, `generatedfiles/`, `governance/`,
   `images/`, `licences/`, `qodana/`, `testfixtures/`), then the shared helpers `ExecutableOnPath.kt` and
   `JavaVersionFile.kt` of the root package; its Key files line cites the moved paths. The "Gradle code" bullet of
   `CONVENTIONS.md` (lines 391-392) keeps its first line and states the two rules of D-08 in its continuation lines:
   task logic goes into the sub-package of `io.github.aanbrn.courses.buildlogic` named after its one concern, with only
   helpers that several packages or plugins share in the root package (ADR-0029), which makes the map the owner of the
   rule of D-01 for later build-logic work; and a new or moved file that holds a governance check, or a helper such a
   check relies on, gets its own entry in `governance/governed-paths.txt` and its ask rule unless a package entry covers
   it (ADR-0041, `checkClaudeAskRules`).
3. Regenerate `.claude/CLAUDE.md` with `env GSD_HOME="$(mktemp -d)" node "$T" generate-claude-md --output
   .claude/CLAUDE.md` from the checkout root, `$T` resolved as D-10 says. Its diff must be the one citation line that
   comes from `ARCHITECTURE.md`; anything else means stop and report the diff.
4. `docs/upstream/0016-detekt-compiler-plugins.md`: the seven site paths follow D-03, the wrapping of the list stays at
   120 columns, and `updated` becomes the date of the edit.
5. The pending todos (D-08, D-09): every front matter path follows D-03 and D-04, and the line numbers and prose of D-09
   change as its table and its last paragraph say. The Solution of the parseSecurely todo gains the governance note of
   D-08: the renamed file in the root package gets its own entry in `governance/governed-paths.txt` and its ask rule,
   because `QodanaXml.kt` is governed today and the root package is not. Keep each todo otherwise as it is.
6. The work plan note: the heading line of E2 becomes
   `**E2. Quick: Split the build-logic packages by concern** — done on <date>: quick task 261223-axb moved the task
   classes into one package per concern (` followed by the thirteen package names of D-02 in code spans and `), with the
   shared helpers in the root package.`, wrapped like the done line of H2; its bullets stay. In the entry of F6 the
   label names `buildlogic/testfixtures` instead of the governance package.
7. Complete the todo: run `node "$T" todo complete 2026-12-20-split-the-build-logic-packages-by-concern.md`, then
   append to the completed todo with the Edit tool, after its last line, a blank line, `## Outcome`, a blank line and
   one paragraph wrapped at 120 columns: done in quick task 261223-axb (<date>) on the branch
   `gsd/phase-4-buildlogic-packages`; the packages of D-02 and why `images` replaced the proposed `compose`; the
   functional tests moved along; the governed list keeps the same files governed. Stage the removed pending path and
   the new completed path with `git add`.
8. Run the verify block up to the Gradle line, stage and commit with the message
   `docs(quick-261223-axb): follow the build-logic package split in citations`, then run the remaining lines: the
   Gradle line, Qodana on the committed HEAD, the whole lint and the allowlist.
  </action>
  <verify>
    <automated>T='AdrCheck|BuildScriptLintCheck|DaemonJvmConsistencyCheck|DaemonJvmCheck|DependencyLicenceCheck|DetektCompilerErrorGate|DetektSuppressionSites|FrontMatter|GeneratedFileCheck|ImageReferenceCheck|LicenceExpression|LicencePolicy|MarkdownOutline|NoticeCheck|PrTemplateCheck|QodanaEntryPointRules|QodanaExcludeRules|QodanaProfileCheck|QodanaProfileRules|QodanaXml|StaleSuppressionCheck|StaleSuppressionVariants|TestFixturesCheck|ToolingTableCheck|UpstreamRecordCheck|testFixturesConsumers|parseSecurely|childElements'; E='([^A-Za-z0-9_]|$)'; R="governance/($T)(FunctionalTest)?\.kt|buildlogic\.governance\.($T)$E|buildlogic/(ComposeVersions|ContainerImageArguments|GitIgnoredPaths|VerifyFormatterBinary|VerifyNodeVersion)\.kt|buildlogic/(ComposeVersions|ContainerImageInputs|CoverageTiers|Diagrams|Formatting|LineWidth)FunctionalTest\.kt|buildlogic\.(ComposeVersions|GenerateComposeVersions|ContainerImageArguments|GitIgnoredPaths|VerifyFormatterBinary|VerifyNodeVersion)$E"; H=$(git grep -nE "$R" -- . ':!.planning/phases' ':!.planning/quick' ':!.planning/milestones' ':!.planning/debug' ':!.planning/todos/completed'); rc=$?; printf 'stale citations:\n%s\n' "$H"; test "$rc" = 1</automated>
    <!-- lines citing an old path or package, history excluded: [HEAD=119 EXPECT==0 @8b5992c9 GUARD MUTATION: keep one old path in a map document] -->
    <automated>MB=$(git merge-base HEAD origin/main) || exit 1; mkdir -p build-logic/build/tmp/axb/base || exit 1; git archive --output=build-logic/build/tmp/axb/base.tar "$MB" build-logic/src .planning/todos/pending governance/governed-paths.txt || exit 1; git diff -M --name-status --merge-base origin/main --output=build-logic/build/tmp/axb/renames.txt -- build-logic/src || exit 1; tar -xf build-logic/build/tmp/axb/base.tar -C build-logic/build/tmp/axb/base</automated>
    <automated>bash -c 'set -euo pipefail; S=build-logic/build/tmp/axb/base; n=0; bad=0; norm() { { grep -v "^package " || true; } | sed "s/io\.github\.aanbrn\.courses\.buildlogic[.a-z]*\./B./g"; }; fm() { awk "/^files:/{x=1;next} x&&/^[^ ]/{x=0} x" "$1" | sed -n "s/^  - \(build-logic\/src\/[^:]*\):\([0-9][0-9-]*\)\$/\1 \2/p"; }; for f in .planning/todos/pending/*.md; do [ -f "$S/$f" ] || continue; old=$(fm "$S/$f"); new=$(fm "$f"); [ -n "$old$new" ] || continue; if [ "$(printf "%s\n" "$old" | wc -l)" != "$(printf "%s\n" "$new" | wc -l)" ]; then echo "$f: entry count differs"; bad=$((bad+1)); continue; fi; while read -r op os np ns; do n=$((n+1)); ot=$(sed -n "${os%-*},${os#*-}p" "$S/$op" | norm); nt=$(sed -n "${ns%-*},${ns#*-}p" "$np" | norm); [ "$ot" = "$nt" ] || { echo "$f: $np:$ns does not show what $op:$os showed"; bad=$((bad+1)); }; done < <(paste -d" " <(printf "%s\n" "$old") <(printf "%s\n" "$new")); done; echo "line citations $n, moved text $bad"; [ "$bad" = 0 ] && [ "$n" -gt 0 ]'</automated>
    <!-- front matter line citations whose text moved, of 119 at the merge base and 114 after the todo of this plan leaves pending: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: keep the old line range of the manifest todo after the import shift] -->
    <automated>grep -nE 'StaleSuppressionCheck\.kt:(70-80|88)|`:(70-80|61-82|86-87)`|VerifyNodeVersion\.kt:(61-82|86-87|91-93)|governance/QodanaXml|the .governance. package|depends on governance' .planning/todos/pending/2026-12-20-move-parsesecurely-into-a-shared-secure-xml-helper.md .planning/todos/pending/2026-12-20-share-one-manifest-type-between-the-stale-suppression-tasks.md .planning/todos/pending/2026-12-20-share-one-major-version-rule-and-one-binary-version-probe-in.md; test $? = 1</automated>
    <!-- planner-discipline-allow: StaleSuppressionCheck\.kt:(70-80|88) -->
    <!-- lines with an old citation of D-09: [HEAD=12 EXPECT==0 @8b5992c9 GUARD MUTATION: skip the prose of the major-version todo] -->
    <automated>D=$(git diff -U0 --merge-base origin/main -- .claude/CLAUDE.md) || exit 1; L=$(printf '%s\n' "$D" | grep -E '^[-+]' | grep -Ev '^(---|\+\+\+) ' | grep -v 'buildlogic' || true); C=$(printf '%s\n' "$D" | grep -cE '^\+.*buildlogic/testfixtures/TestFixturesCheck\.kt' || true); printf 'unrelated changed lines [%s], new citation lines %s\n' "$L" "$C"; test -z "$L" && test "$C" = 1</automated>
    <!-- regenerated citation lines of CLAUDE.md, with no unrelated changed line: [HEAD=0 EXPECT==1 @8b5992c9 GUARD MUTATION: edit CLAUDE.md by hand outside the generated line] -->
    <automated>M=$(for p in buildscripts coverage daemonjvm detekt diagrams documents formatting generatedfiles governance images licences qodana testfixtures; do sed -n '/^\*\*`build-logic`:\*\*/,/^\*\*`docs\/`:\*\*/p' .planning/codebase/STRUCTURE.md | grep -q "\`$p/\`" || echo $p; done); printf 'packages missing from STRUCTURE.md [%s]\n' "$M"; test -z "$M"</automated>
    <!-- packages missing from the STRUCTURE.md build-logic section: [HEAD=10 EXPECT==0 @8b5992c9 GUARD MUTATION: list only the old packages] -->
    <automated>grep -nE '(^|[^/A-Za-z])(ComposeVersions|ContainerImageArguments|GitIgnoredPaths|VerifyFormatterBinary|VerifyNodeVersion)\.kt' .planning/codebase/STACK.md; test $? = 1</automated>
    <!-- STACK.md lines that name a file moved out of the root package by bare name: [HEAD=2 EXPECT==0 @8b5992c9 GUARD MUTATION: keep the old file list of the convention-plugin bullet] -->
    <automated>B=$(sed -n '/^\*\*Gradle code:\*\*/,/^- A task class is/p' .planning/codebase/CONVENTIONS.md); G=$(printf '%s\n' "$B" | grep -c 'governance/governed-paths\.txt' || true); K=$(printf '%s\n' "$B" | grep -c 'ADR-0041' || true); C=$(printf '%s\n' "$B" | grep -c 'one concern' || true); X=$(grep -c 'governed-paths\.txt' .planning/todos/pending/2026-12-20-move-parsesecurely-into-a-shared-secure-xml-helper.md || true); printf 'Gradle code bullet: governed-list %s, ADR-0041 %s, one concern %s; parseSecurely todo: governed-list %s\n' "$G" "$K" "$C" "$X"; test "$G" -ge 1 && test "$K" -ge 1 && test "$C" -ge 1 && test "$X" -ge 1</automated>
    <!-- exit status, the package rule and the governed-entry rule in CONVENTIONS.md and the note in the parseSecurely todo: [HEAD=1 EXPECT==0 @8b5992c9 GUARD MUTATION: state the package rule without the governed-entry rule] -->
    <automated>W=.planning/notes/2026-12-20-full-work-plan-to-phase-4.md; C=.planning/todos/completed/2026-12-20-split-the-build-logic-packages-by-concern.md; test "$(grep -c '^\*\*E2\. Quick: Split the build-logic packages by concern\*\* — done on ' "$W")" = 1 && test "$(grep -c 'Label (buildlogic/governance)' "$W")" = 0 && test "$(grep -c 'Label (buildlogic/testfixtures)' "$W")" = 1 && test ! -e .planning/todos/pending/2026-12-20-split-the-build-logic-packages-by-concern.md && test "$(grep -c '^completed: ' "$C")" = 1 && test "$(grep -c '^## Outcome$' "$C")" = 1 && grep -q '261223-axb' "$C" && test "$(grep -c '^updated: "2026-12-07"$' docs/upstream/0016-detekt-compiler-plugins.md)" = 0</automated>
    <!-- planner-discipline-allow: Label (buildlogic/governance) -->
    <!-- planner-discipline-allow: ^updated: "2026-12-07"$ -->
    <!-- exit status, work plan, completed todo and record date: [HEAD=1 EXPECT==0 @8b5992c9 GUARD MUTATION: complete the todo without an Outcome] -->
    <automated>mise x -- ./gradlew --console=plain checkUpstreamRecords --rerun checkAdrs --rerun</automated>
    <!-- exit status, record checks after the UP-0016 edit: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: an empty upstream list in UP-0016 fails checkUpstreamRecords] -->
    <automated>scripts/qodana.sh</automated>
    <!-- exit status, Qodana on the committed HEAD with zero problems: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: an unused import left in a moved file is a Qodana problem] -->
    <automated>mise x -- scripts/lint.sh</automated>
    <!-- exit status, every lint step, link-anchors of D3 included: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: a relative Markdown link to a missing heading anchor in a map document fails link-anchors] -->
    <automated>git diff --quiet --merge-base origin/main -- . ':(exclude)build-logic' ':(exclude).gitignore' ':(exclude)governance/governed-paths.txt' ':(exclude).claude/settings.json' ':(exclude).claude/CLAUDE.md' ':(exclude).planning/codebase' ':(exclude)docs/upstream/0016-detekt-compiler-plugins.md' ':(exclude).planning/notes/2026-12-20-full-work-plan-to-phase-4.md' ':(exclude).planning/todos' ':(exclude).planning/quick/261223-axb-work-plan-unit-e2-split-the-build-logic-'</automated>
    <automated>S=$(git status --porcelain) || exit 1; test -z "$S"</automated>
    <!-- exit status, allowlist and a clean tree: [HEAD=0 EXPECT==0 @8b5992c9 GUARD MUTATION: commit an edit of docs/tooling.md that is not a citation] -->
  </verify>
  <done>No current file cites an old path or package of the moved types; every front matter line citation of a pending
  todo shows the text it showed at the merge base, and the prose citations of D-09 follow; the map lists every package
  with its purpose once, in `STRUCTURE.md`, `STACK.md` names no moved root file, and `CONVENTIONS.md` states the package
  rule and the governed-entry rule, which the parseSecurely todo repeats for its renamed file; `.claude/CLAUDE.md`
  changed by regeneration in its one citation line; UP-0016 cites the new sites with a new `updated` date; E2 is done in
  the work plan and F6 names the `testfixtures` package; the todo is completed with an Outcome; the record checks,
  Qodana with zero problems and every lint step pass; nothing outside the allowlist changed.</done>
</task>

</tasks>

<source_audit>
| Source item | Covered by |
|-------------|------------|
| GOAL: the root package keeps only shared helpers | D-01, D-02; Task 2 (layout gate) |
| GOAL: governance-package and root-package types live in sub-packages of one purpose each | D-02, D-03; Tasks 1 and 2 |
| GOAL: the final set derives from the code, one concern per package, `governance` only for what its plugin applies | D-02 (table and reasons) |
| GOAL: the convention plugins import the new packages | D-05; Task 1 step 4, Task 2 step 3 |
| GOAL: the unit and functional tests move along | D-04 (build-logic has no `src/test`); Tasks 1 and 2 |
| GOAL: every citation follows (map, regenerated CLAUDE.md, skills, docs, ADRs, todos, planning notes); history stays | D-08, D-09; Task 3 (no skill or ADR cites a moved path at the merge base; the citation gate finds any) |
| GOAL: the todo moves to completed, E2 is marked done | Task 3 steps 6 and 7 |
| GOAL: `:build-logic:check` with detekt, Dokka and the functional-test lanes | Tasks 1 and 2 verify |
| GOAL: root `check` with the configuration cache and isolated projects | regression-gate `build` in Tasks 1 and 2 (`gradle.properties` turns both on, problems fail) |
| GOAL: `PackageCycleArchitectureTest` finds no ring | Task 2 verify, and every `build` |
| GOAL: Qodana zero problems on the committed HEAD; `mise x -- scripts/lint.sh` passes | Task 3 verify |
| GOAL: the pull request gets the governance label | orchestrator through the merge-pull-request skill (noted in the objective) |
| REQ INFRA-12: build-logic is first-class code | the whole plan |
| REQ AIDEV-06: governance files need the label | D-06, D-07; Tasks 1 and 2 governed-status gate |
| Orchestrator: D3 merged first; edits to `docs/tooling.md`, `.claude/CLAUDE.md` and the D3 ADRs only on citation lines | D-08 lane rule, D-10 precondition, Task 3 allowlist |
| Orchestrator: no research phase; 1-3 tasks; tracer first | three tasks, Task 1 is the tracer |
| RESEARCH | none for this quick task |
| CONTEXT | none for a quick task; planning decisions D-01 to D-11 |
</source_audit>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| governed list to the pull request gate and the hooks | `governance/governed-paths.txt` decides which files need the label and an ask; a wrong entry silently ungoverns a check |
| agent shell to governed files | `git mv` changes governed paths outside the Edit and Write tools that the ADR-0015 hooks see |
| convention plugins to every module build | a mis-wired import or package could drop a check from `check` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261223-axb-01 | Elevation of privilege | `governance/governed-paths.txt` after the move | high | mitigate | D-06 keeps the boundary exactly as wide as today and the CONVENTIONS rule of Task 3 keeps a future check in a new package from landing ungoverned; the governed-status gate of Tasks 1 and 2 proves that each of the 81 files keeps its status and no other entry changed (mutation shown); `checkClaudeAskRules` proves one ask rule per entry |
| T-261223-axb-02 | Tampering | governed files moved by `git mv` | high | mitigate | D-07: the author's explicit permission before dispatch, content edits only with the Edit tool, the pure-move gate proves that nothing but package, import and two path lines changed, the merge hook asks and the pull request needs `governance-approved` |
| T-261223-axb-03 | Denial of service | checks applied by the convention plugins | medium | mitigate | a wrong import fails compilation; the functional tests run by package name, the real checks run on the repository, `:build-logic:check` and the regression-gate build run every check |
| T-261223-axb-04 | Tampering | package structure of build-logic | medium | mitigate | `PackageCycleArchitectureTest` and D-02's dependency directions; Qodana and detekt on the moved code |
| T-261223-axb-05 | Repudiation | citations in the map, records and todos | low | mitigate | the citation gate, the line gate and the prose gate of Task 3 |
| T-261223-axb-SC | Tampering | npm/pip/cargo installs | low | accept | the plan installs no package; the build uses only the pinned catalog and mise tools |
</threat_model>

<verification>
- Task 1: the licence tests pass by package name, the real licence and ask-rule checks pass, the diff is six renames,
  the governed status holds, `:build-logic:check` and the regression-gate build pass.
- Task 2: the layout, package-line, ignore, pure-move (48 renames) and governed-status gates pass; Spotless, ask rules
  and the package-ring test pass; `:build-logic:check` and the regression-gate build pass.
- Task 3: no stale citation, the todo line citations show their text, `STACK.md` names no moved root file, the
  conventions state the package and governed-entry rules, the generated file changed in its one line, the records are
  updated, the record checks, Qodana and every lint step pass, nothing outside the allowlist changed.
</verification>

<success_criteria>
- `io.github.aanbrn.courses.buildlogic` holds only `ExecutableOnPath` and `JavaVersionFile`; every other type is in
  the package of D-02, `GeneratedFileCheck` in `generatedfiles`, and `governance` holds only its four change-control
  types.
- No file under `build-logic/src` matches a `.gitignore` rule.
- The functional tests sit in the packages of their concerns and every lane passes.
- The same files are governed as before, no more and no fewer, with one ask rule per entry; the conventions say that a
  new check file outside a governed package gets its own entry.
- `:build-logic:check`, the regression-gate build, `PackageCycleArchitectureTest`, Qodana (zero problems) and every
  step of `mise x -- scripts/lint.sh` pass on the final HEAD.
- Every current citation follows the move; the todo is completed with an Outcome; E2 is done in the work plan.
</success_criteria>

<output>
Create `.planning/quick/261223-axb-work-plan-unit-e2-split-the-build-logic-/261223-axb-SUMMARY.md` when done. It lists
the final package set, the governed entries before and after, the gate results with their counts, and notes that the
pull request touches governed paths and needs the `governance-approved` label.
</output>
