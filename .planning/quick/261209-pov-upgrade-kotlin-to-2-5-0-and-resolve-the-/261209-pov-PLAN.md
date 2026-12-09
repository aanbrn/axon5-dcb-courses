---
phase: quick-261209-pov
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  # Task 1 (tracer): the version bump of Renovate pull request #119 and one site of every rewrite form
  - gradle/libs.versions.toml
  - .planning/spikes/build.gradle.kts
  - .claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts
  - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdVectorsTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt
  # Task 2: architecture-rules and code-rules
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CatalogueArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt
  - backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt
  - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
  - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/SuppressReasonArchitectureTest.kt
  - tooling/code-rules/src/test/kotlin/io/github/aanbrn/courses/coderules/SuppressAnnotationTest.kt
  # Task 3: command-service and the final gates
  - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionCaptureIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/RegisterStudentIntegrationTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt
  - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/EventTagsTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicyTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EntityIdResolversTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentTest.kt
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentTest.kt
  - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt
autonomous: true
requirements: [INFRA-09, CICD-04, TEST-13, TEST-10]

estimate:
  tokens: 300000
  raw_tokens: 300000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "The build compiles every module with Kotlin 2.5.0 from the version catalog, and both vendored spike builds pin `kotlin(\"jvm\")` and `kotlin(\"plugin.spring\")` 2.5.0: the same three-file change as Renovate pull request #119, which this work supersedes"
    - "Every module compiles on 2.5.0 with warnings as errors and with no new compiler option: no `-Xname-based-destructuring` flag, no `languageVersion` setting, and no change under `build-logic/`, `config/detekt/`, `qodana.yaml`, `.qodana/`, `platform/` or `gradle.properties`"
    - "Each of the 98 sites of the Kotlin 2.5.0 Qodana run uses a form that is Stable in 2.5.0. Position-based types (Pair, Map.Entry, MatchResult.Destructured) use square brackets in the original order. Data classes with one to five used properties use the full name-based form, with a rename where a name would clash or differs from the property. The five data-class sites that use six to eight properties scope their assertions in a `with(...)` block (planner decision PD-1), because detekt allows five destructuring entries (CD-2a of quick task 261207-d05)"
    - "No suppression annotation, baseline, inspection-disabling comment, exclude, relaxed threshold or Qodana profile change was added"
    - "The KDoc of `CompilerSuppressionArchitectureTest` states the facts of the Kotlin 2.5.0 K2 frontend: 1206 diagnostic names in the K2 containers, the same four single-word names, and unchanged case handling. `SINGLE_WORD_DIAGNOSTICS` is unchanged (PD-2)"
    - "On the final HEAD, `scripts/qodana.sh` exits 0 with 0 problems. The regression-gate build, both architecture suites, the coverage rules, the licence check, spotlessCheck, editorconfig-checker and reuse lint all pass"
  artifacts:
    - path: gradle/libs.versions.toml
      provides: "The Kotlin version that the Gradle plugin, kotlin-bom and kotlin-stdlib resolve"
      contains: 'kotlin = "2.5.0"'
    - path: .planning/spikes/build.gradle.kts
      provides: "The spike build's Kotlin plugin versions"
      contains: 'version "2.5.0" apply false'
    - path: .claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts
      provides: "The vendored spike sources' Kotlin plugin versions"
      contains: 'version "2.5.0" apply false'
    - path: backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt
      provides: "A full-form rename that keeps `prefix`, a member of the enclosing class, unshadowed"
      contains: "(val actualPrefix = prefix, val uuid) = TypeId.decode(value)"
    - path: backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt
      provides: "Bracket destructuring in a main source set, which Dokka reads"
      contains: "val [box, id, text] = match.destructured"
    - path: tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
      provides: "The compiler-suppression rule documented against the Kotlin 2.5.0 frontend"
      contains: "Kotlin 2.5.0"
  key_links:
    - from: gradle/libs.versions.toml
      to: build-logic/build.gradle.kts
      via: "`implementation(libs.kotlin.gradle.plugin)` puts KGP 2.5.0 on the convention-plugin classpath. `courses.kotlin-library` sets no `languageVersion`, so every module compiles at language version 2.5. That is what turns the three IntelliJ inspections on"
    - from: gradle/libs.versions.toml
      to: platform/build.gradle.kts
      via: "`api(platform(libs.kotlin.bom))` and the `api(libs.kotlin.stdlib)` override align every runtime Kotlin artifact to 2.5.0 over Spring Boot's managed version"
    - from: backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt
      to: config/detekt/detekt.yml
      via: "detekt's `DestructuringDeclarationWithTooManyEntries` (default `maxDestructuringEntries` 5) counts full-form entries too, so a site that uses more than five properties takes the `with(...)` form, not the full form"
    - from: tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt
      to: gradle/libs.versions.toml
      via: "The rule claims to follow the K2 frontend of the catalog's Kotlin version, so its KDoc facts move with the version"
---

<objective>
Upgrade Kotlin to 2.5.0, superseding Renovate pull request #119 (title "fix(deps): update kotlin to v2.5.0", branch
`renovate/kotlin`). Its only failing job is Qodana, with 98 findings: DestructuringDeclaration 68,
DestructingShortFormNameMismatch 23 and CustomComponentDestructuringMigration 7. Fix every finding by rewriting the
source with syntax that is Stable in Kotlin 2.5.0.

Purpose: keep the language current (INFRA-09, the version lives once in the catalog; CICD-04, the Renovate update)
without weakening any gate (TEST-13). The code uses the destructuring idioms of the language version it compiles with
(TEST-10).

Output: the three-file version bump, 98 rewritten sites in 41 Kotlin files of `:contracts-kernel`,
`:architecture-rules`, `:code-rules` and `:command-service`, and the Kotlin-version facts in the KDoc of
`CompilerSuppressionArchitectureTest`. The final HEAD passes every gate, Qodana with 0 problems included.

Hard limits from the orchestrator, and the reason for them. Add no experimental compiler flag, no suppression, no
baseline, no Qodana profile change and no detekt config change. If any of these turns out to be needed, stop and report.
Do not work around it.

Decisions this plan takes. They are reversible and are reported in the SUMMARY for the author's final approval:
- PD-1, sites with more than five used properties. The research expected DestructuringDeclaration never to fire when
  three or more properties are used. The SARIF of the pinned image contradicts that: it reports sites that use 4, 6, 7
  and 8 properties. A full-form declaration with six or more entries fails detekt's
  `DestructuringDeclarationWithTooManyEntries`, whose limit of 5 the project adopted in CD-2a (quick task 261207-d05).
  The planner probed this with detekt-cli 2.0.0-alpha.7 and saw a finding for both a local and a lambda form. So the five
  sites that use six to eight properties drop the local. Their assertions go into a `with(<the initializer>) { ... }`
  block, which the Kotlin docs recommend for "calling functions on the context object when you don't need to use the
  returned result". Rejected alternatives:
  - Raising `maxDestructuringEntries`: a gate config change, which is forbidden.
  - A suppression: forbidden.
  - Kotest's `assertSoftly(x) { ... }`: it changes hard assertions into soft ones and brings in an idiom the repository
    does not use yet.
  - Two partial destructurings of one value: contorted.
- PD-2, the facts in `CompilerSuppressionArchitectureTest`. Its KDoc says the rule follows "the K2 frontend of Kotlin
  2.4.21" and counts that version's diagnostic names. The upgrade makes that statement false, so this plan updates it
  with the 2.5.0 facts that the planner verified (see the context). The rule's behaviour does not change.
- PD-3, an extra Qodana run on the tracer commit. It proves on the pinned image, before 87 more rewrites, that every
  rewrite form clears its finding and raises no new one. Task 3's run stays the gate.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.claude/skills/verify-touched-modules/SKILL.md
@.planning/quick/261209-pov-upgrade-kotlin-to-2-5-0-and-resolve-the-/261209-pov-RESEARCH.md

The site list. The SARIF of the #119 Qodana run is outside the repository, at the absolute path
`/private/tmp/claude-501/s/393441276428/scratchpad/q119/qodana.sarif.json`. Read it there. If it is gone, regenerate it
with `scripts/qodana.sh` on the Task 1 commit, which adds the 11 tracer sites back to the remaining 87. At planning time
every SARIF line matched the current file at HEAD `5378e56`. Each task below lists its sites as
`path:line rule -> rewrite`. Rule abbreviations: DD for DestructuringDeclaration, DSFNM for
DestructingShortFormNameMismatch, CCDM for CustomComponentDestructuringMigration. "(n props: a, b)" means the
properties used through the variable in its scope, as the planner counted them. Recount them while editing.

Syntax that is Stable in Kotlin 2.5.0, verified by the research with kotlinc 2.5.0 `-Werror`, ktfmt 0.65 and
detekt-cli alpha.7:
- Square brackets, position-based: `val [a, b] = pair` for a local, `{ [a, b] -> ... }` for a lambda, `[_, b]` to skip
  a position. Brackets keep the exact positional order of the old parentheses.
- Full name-based form for data classes: `(val a, val b) = value` for a local, with no leading `val`, and
  `{ (val a, val b) -> ... }` for a lambda. Entries bind by property name. List only the used properties, in the order
  of the type's primary constructor. A rename is `(val localName = propertyName)`.
- Never write a rename to the same name, which RedundantDestructuringRename reports. Never write `_` in a full-form local
  declaration, which RedundantDestructuringUnderscore reports. The plain parenthesised form `val (a, b)` stays
  position-based in 2.5.0, and it is exactly what the three inspections report.

Facts the planner verified on 2026-12-09:
- detekt-cli 2.0.0-alpha.7 with `config/detekt/detekt.yml` reports "The destructuring declaration contains 6 but only 5
  are allowed" for a six-entry full form, both as a local and as a lambda parameter. Five entries pass.
- kotlinc 2.5.0: inside `with(x) { ... }` a local or parameter of the enclosing function wins over a member of `x` with
  the same name, and no warning is reported. So inside a `with` block, write a member whose name matches an outer
  local as `this.name`. The unused-return-value checker that 2.5.0 enables also reports a `with` call whose block ends
  in a must-use stdlib value (seen with `trim()`). A block that ends in a Kotest assertion or a Unit call is fine.
- K2 diagnostic containers (`FirErrors`, `FirJvmErrors`, `FirJsErrors`, `FirNativeErrors`, `FirWasmErrors`,
  `FirWebCommonErrors`, `FirSyntaxErrors`). The method is `javap -p` on each class, counting the static
  `KtDiagnosticFactory*` fields. Run on `kotlin-compiler-embeddable-2.4.21.jar` from the Gradle cache, it reproduces the
  KDoc's figures: 1160 names, of which `DEPRECATION`, `REDECLARATION`, `SYNTAX` and `UNSUPPORTED` have no underscore.
  On 2.5.0 (Homebrew `kotlinc` 2.5.0, `libexec/lib/kotlin-compiler.jar`, same class names) there are 1208 fields and
  1206 distinct names. `INAPPLICABLE_EAGER_INITIALIZATION` and `JS_MODULE_PROHIBITED_ON_VAR_IN_MODULE_FILE` each sit in
  two containers. The four single-word names are the same. In
  `AbstractDiagnosticCollector$Companion.correctDiagnosticCase`, 2.5.0 keeps `warnings`, `infos` and `errors` and
  upper-cases the rest with `Locale.ROOT`, as 2.4.21 did. `getDiagnosticsSuppressedForContainer` still reads only
  `FirLiteralExpression` values that are strings.
- Governed paths. None of the files in `files_modified` is listed in `governance/governed-paths.txt`. Of the `.claude/`
  and `.planning/` paths, only `.claude/settings.json` and `.planning/config.json` are governed. So no ADR-0015 ask
  prompt is expected at merge. Edit
  `.claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts` with the Edit tool anyway, as every file
  under `.claude/`.
- Left unchanged on purpose:
  - Historical observations that name Kotlin 2.4.21 together with a date or a run: ADR-0002, ADR-0018, the `docs/upstream/` records, and the UP-0010 comment in `.github/workflows/codeql.yml`.
  - The arbitrary fixture value `kotlinVersion=2.4.21` in `BuildScriptLintCheckFunctionalTest`.
  - The GSD-generated stack table in `.claude/CLAUDE.md`.

How to read a site cheaply: use the Read tool with `offset`/`limit` around the line (about 30 lines), not the whole
file. Recount the used properties in the variable's real scope before choosing between the full form and `with`.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Kotlin 2.5.0 end to end, with one site of every rewrite form through compiler, ktfmt, detekt, Dokka, Konsist and Qodana</name>
  <files>gradle/libs.versions.toml, .planning/spikes/build.gradle.kts, .claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts, backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdVectorsTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt, backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt</files>
  <precondition>`gradle/libs.versions.toml` at HEAD still holds the pre-upgrade Kotlin version, and `docker info` succeeds (colima running), because `:command-service:check` and `scripts/qodana.sh` need Docker. Otherwise report the task blocked.</precondition>
  <read_first>
    - .claude/skills/verify-touched-modules/SKILL.md (sections 1 to 5)
    - gradle/libs.versions.toml (line 2)
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt (lines 40-65)
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeId.kt (line 12, `DecodedTypeId`)
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt (lines 60-135)
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt (the `DecisionRecord` data class)
  </read_first>
  <action>
    1. Version bump, identical to the diff of pull request #119. In `gradle/libs.versions.toml`, set `kotlin = "2.5.0"`.
       In `.planning/spikes/build.gradle.kts` and
       `.claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts`, set both `kotlin("jvm")` and
       `kotlin("plugin.spring")` to `version "2.5.0"`. Use the Edit tool. Change nothing else in these files: the
       catalog entries `kotlin-gradle-plugin`, `kotlin-bom` and `kotlin-stdlib` follow `version.ref = "kotlin"`.
    2. Rewrite the 11 tracer sites:
       - `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt:56` DSFNM.
         `DecodedTypeId(prefix, uuid)` is a data class, and the enclosing class has a member `prefix` that the next line
         compares against. Renaming the variable to `prefix` would shadow that member, so use the full form with a
         rename: `(val actualPrefix = prefix, val uuid) = TypeId.decode(value)`. The `require` and its message keep
         `actualPrefix`.
       - `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/CourseNameTest.kt:277` CCDM
         `(capital, lower)` -> `[capital, lower]`, and `:292` CCDM `(text, normalized)` -> `[text, normalized]`.
       - `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdVectorsTest.kt:35` DD,
         local `decoded` (2 props: prefix, uuid) -> `(val prefix, val uuid) = TypeId.decode(...)`. Use a rename if
         either name already exists in the scope.
       - `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt:26`
         and `:77` DSFNM. `drawnWithin` returns a Pair, so `val [uuid, window] = drawnWithin { ... }`.
       - `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt:89`
         CCDM on `MatchResult.Destructured`, for which square brackets are the only form:
         `val [box, id, text] = match.destructured`.
       - `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt`:
         - `:71` DD on the `record` local initialised from `recorder.records.single()` (7 props: commandType,
           attempt, sourcingCriteria, sourcedEvents, appendCriteria, consistencyMarker, outcome). Seven entries
           exceed detekt's limit, so apply PD-1: drop the local, wrap the statements that read it in
           `with(recorder.records.single()) { ... }`, and write each property bare. The statements in between, the
           `sourced` local and `recorder.shouldHaveAppended(...)`, move into the block unchanged. They neither clash
           with a `DecisionRecord` member nor need to stay outside.
         - `:99` DD on the second such local (4 props: outcome, sourcedEvents, appendedEvents, consistencyMarker) ->
           full form with the same initializer.
         - `:114` DD `conflictingEvent` (2 props: type, payload) -> `(val type, val payload) = checkNotNull(...)`, with
           the multi-line initializer kept.
         - `:130` DD `retry` (2 props: outcome, sourcedEvents) -> full form. The `single { it.attempt == 2 }` lambda
           stays: it reads one property and is not a site.
    3. Run `mise x -- ./gradlew spotlessApply --console=plain` so ktfmt formats the new forms, then run the verify
       commands up to and including `editorconfig-checker`. This build is the regression-gate build of
       verify-touched-modules section 1, because the catalog changed. It can outlast the 10-minute foreground limit, so
       run it with `run_in_background` and take the result from the tool's completion report (skill section 4). Do not
       start a polling loop next to it. If the compiler, detekt (research assumption A1), Dokka
       (`dokkaGeneratePublicationHtml` with `failOnWarning`) or Konsist (A2) rejects a new form, stop and report the
       task blocked with the failing task and message. Do not fall back to a flag, a suppression or a config change.
    4. Commit the nine files as one commit, for example `fix(deps): update Kotlin to 2.5.0`. The body says that the
       commit takes over the Renovate update and moves the contracts-kernel sites, the Requirements catalogue parser
       and the DecisionCaptureTest sites to the Kotlin 2.5 destructuring syntax. Write no `#N` or `owner/repo#N`
       reference in the message. End it with the trailer `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.
    5. PD-3: run Qodana on this commit with its own work dir:
       `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-pov" scripts/qodana.sh`. Run it in the background as in
       step 3. Exit 255 is expected. Then run the SARIF count command of the verify block. It must print 87 problems
       split 4 / 20 / 63 and no path from this task. If a tracer file still has a finding, or any rule outside the
       three appears, fix it at its cause, commit the fix, and run Qodana again. If the fix would need a flag, a
       suppression, a baseline or a profile change, stop and report.
  </action>
  <verify>
    <automated>grep -c '^kotlin = "2.5.0"$' gradle/libs.versions.toml # [HEAD=0 EXPECT==1 @5378e56]</automated>
    <automated>grep -c '2\.4\.21' gradle/libs.versions.toml # [HEAD=1 EXPECT==0 @5378e56]</automated>
    <automated>grep -c 'version "2.5.0" apply false' .planning/spikes/build.gradle.kts # [HEAD=0 EXPECT==2 @5378e56]</automated>
    <automated>grep -c 'version "2.5.0" apply false' .claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts # [HEAD=0 EXPECT==2 @5378e56]</automated>
    <automated>grep -c '2\.4\.21' .planning/spikes/build.gradle.kts # [HEAD=2 EXPECT==0 @5378e56]</automated>
    <automated>grep -c '2\.4\.21' .claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts # [HEAD=2 EXPECT==0 @5378e56]</automated>
    <automated>grep -c '(val actualPrefix = prefix, val uuid) = TypeId.decode(value)' backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedId.kt # [HEAD=0 EXPECT==1 @5378e56]</automated>
    <automated>grep -c 'val \[box, id, text\] = match.destructured' backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/Requirements.kt # [HEAD=0 EXPECT==1 @5378e56]</automated>
    <automated>grep -c 'val record = recorder.records.single()' backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt # [HEAD=2 EXPECT==0 @5378e56]</automated>
    <automated>grep -c 'with(recorder.records.single())' backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/DecisionCaptureTest.kt # [HEAD=0 EXPECT==1 @5378e56]</automated>
    <automated>mise x -- ./gradlew build checkDependencyLicences :koverVerify :checkCoverageTiers :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain # BUILD SUCCESSFUL; the regression-gate build on Kotlin 2.5.0, needs Docker, run in the background</automated>
    <automated>mise x -- editorconfig-checker # exit 0 (CI lint step the hook does not run; the catalog and the spike builds are root files)</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-pov" scripts/qodana.sh # after the commit; exit 255 expected at this point (87 problems)</automated>
    <automated>python3 -I -c "import json,os,collections;r=json.load(open(os.path.expanduser('~/.cache/axon5-dcb-courses/qodana-pov/results/qodana.sarif.json')))['runs'][0]['results'];u=[x['locations'][0]['physicalLocation']['artifactLocation']['uri'] for x in r];print(len(r),sorted(collections.Counter(x['ruleId'] for x in r).items()),[p for p in u if p.endswith(('TypedId.kt','CourseNameTest.kt','TypeIdVectorsTest.kt','Version7UuidGeneratorTest.kt','Requirements.kt','DecisionCaptureTest.kt'))])" # EXPECT: 87 [('CustomComponentDestructuringMigration', 4), ('DestructingShortFormNameMismatch', 20), ('DestructuringDeclaration', 63)] []</automated>
  </verify>
  <done>Kotlin 2.5.0 compiles the whole build with warnings as errors. The regression-gate build, the licence check, the coverage rules, both architecture suites, spotlessCheck and editorconfig-checker pass on the committed tracer content. This proves that the compiler, ktfmt, type-resolved detekt, Dokka and Konsist accept square brackets, the full form, the full-form rename and the `with` scoping. Qodana on the tracer commit reports exactly 87 problems, none in a tracer file and no rule outside the three, so every rewrite form clears its finding on the pinned image without raising a new one.</done>
</task>

<task type="auto">
  <name>Task 2: Rewrite the 43 sites of :architecture-rules and :code-rules, and restate the compiler-suppression rule against the 2.5.0 frontend</name>
  <files>backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CatalogueArchitectureTest.kt, backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt, backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt, backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt, backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/GenerateCatalogues.kt, backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt, backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt, tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt, tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt, tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/SuppressReasonArchitectureTest.kt, tooling/code-rules/src/test/kotlin/io/github/aanbrn/courses/coderules/SuppressAnnotationTest.kt</files>
  <read_first>
    - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt (lines 1-80 and 200-250: the KDoc, the stale-entry check and the companion constants)
    - tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/BuildLogicDetektSuppressionArchitectureTest.kt (lines 45-80 and 235-275)
    - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RejectionCatalogue.kt (lines 90-140 and 200-265)
    - backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/RuleCatalogue.kt (lines 110-220)
  </read_first>
  <action>
    1. Rewrite the 23 sites of `:architecture-rules`. Path prefixes: `AT` is
       `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/`, and `CAT` is
       `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/catalogue/`.
       - `AT` CatalogueArchitectureTest.kt:
         - `:64` CCDM `(code, all)` -> `[code, all]`.
         - `:73` DD, the `.map` lambda after `filterNot` (2 props: code, location) ->
           `{ (val code, val location) -> ... }`.
         - `:82` and `:94` DD `it` (2 props: code, constant) -> full form.
         - `:323` DD `it` (2 props: tag, label) -> `{ (val tag, val label) -> tag to label }`.
       - `AT` GoldenFileArchitectureTest.kt:121 DD `event ->` (2 props: name, version). The planner saw `name` and/or
         `version` declared nearby, so check the scope and rename where a name clashes.
       - `AT` RuleTagArchitectureTest.kt:75 and `:145` DD `it` (2 props: proseName, nestedProseNames) -> full form.
       - `AT` SliceArchitectureTest.kt:68 CCDM `(_, files)` -> `[_, files]`, and `:77` CCDM `(slice, models)` ->
         `[slice, models]`.
       - `CAT` GenerateCatalogues.kt:33 CCDM `(name, text)` -> `[name, text]`.
       - `CAT` RejectionCatalogue.kt:
         - DSFNM on Pairs from `quotedValues`, `partition` or `to`: `:98` `(code, line)` -> `[code, line]`, `:134`
           `(code, _)` -> `[code, _]`, `:249` `(_, code)` -> `[_, code]`, `:250` `(name, _)` -> `[name, _]` and `:259`
           `(name, code)` -> `[name, code]`.
         - `:207` DD `entry ->` (4 props: code, command, rule, tests) -> full form. Rename an entry where `code` or
           `command` is already visible.
         - `:224` DD `it` (3 props: code, carriedBy, meaning) -> full form.
       - `CAT` RuleCatalogue.kt:
         - `:120` DD `it` (3 props: tag, label, path), `:135` DD `it` (2 props: id, complete), `:202` DD
           `requirement ->` (2 props: id, text) and `:212` DD `it` (3 props: level, label, path) -> full form.
         - `:155` DD `section ->` (2 props: title, requirements): rename if `requirements` is already visible.
       These are `main` sources that generate `docs/catalogues/`. The rewrite does not change behaviour, so the
       generated pages must stay byte-identical. `:architecture-rules:architectureTest` fails on a stale page, and so
       does any behaviour change. Never edit a catalogue page by hand.
    2. Rewrite the 20 sites of `:code-rules`. Path prefix `CRA` is
       `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/`.
       - `CRA` BuildLogicDetektSuppressionArchitectureTest.kt:
         - `:54`, `:64` and `:72` DSFNM `(path, text)` -> `[path, text]`. `buildLogicSources()` and
           `buildLogicScripts()` return `List<Pair<String, String>>`.
         - `:241` and `:247` DSFNM `(path, _)` -> `[path, _]`.
         - `:74` DD, twice: the outer `entry ->` and the inner `it` both read path and id. Rewrite both without
           shadowing. The outer lambda takes `(val path, val id)`, and the inner one renames its entries,
           `(val foundPath = path, val foundId = id)`, then compares `foundPath == path && foundId == id`. A role
           prefix that reads better is fine. Never let an inner entry reuse an outer name.
         - `:251` DD `annotation ->` (3 props: ids, line, name) -> full form, renamed if `line` is visible.
         - `:264` DD, twice: the outer `found ->` and the inner `it`, both reading path and id. Same pattern as `:74`.
         - `:265` DD `found ->` (4 props: path, line, annotation, id) -> full form, and the message template uses the
           bare names.
       - `CRA` CompilerSuppressionArchitectureTest.kt: `:76` (twice) and `:220` (twice) follow the same outer/inner
         pattern as above. `:209` DD `annotation ->` (2 props: ids, line). `:221` DD `found ->` (3 props: path, line,
         id).
       - `CRA` SuppressReasonArchitectureTest.kt:43 DD `annotation ->` (2 props: start, end).
       - `tooling/code-rules/src/test/kotlin/io/github/aanbrn/courses/coderules/SuppressAnnotationTest.kt:71` and
         `:82` DD, the `annotation` locals (2 props: ids, end) -> full form.
    3. PD-2: update the KDoc of `CompilerSuppressionArchitectureTest` to the Kotlin 2.5.0 frontend, using the facts in
       the context. In the class KDoc, the sentence that names the Kotlin version of the frontend names 2.5.0, and the
       sentence that counts the diagnostic names of the K2 containers says 1206. In the KDoc of
       `SINGLE_WORD_DIAGNOSTICS`, the version reads 2.5.0. Keep every other word, and keep the constant and the
       classifier unchanged: the four single-word names, the case handling and the literal-only reading are the same in
       2.5.0. Re-running the planner's `javap` count is optional. If you run it and it disagrees with the context
       (another single-word name, or changed case handling), stop and report. That would change the rule, not only its
       documentation.
    4. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the verify commands. Fix every finding at its cause
       (verify-touched-modules section 5).
    5. Commit the 11 files, for example `refactor(architecture): adopt the Kotlin 2.5 destructuring syntax in
       architecture-rules and code-rules`, with no `#N` reference and with the `Co-Authored-By` trailer of Task 1.
  </action>
  <verify>
    <automated>grep -c 'Kotlin 2\.4\.21' tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt # [HEAD=2 EXPECT==0 @5378e56]</automated>
    <automated>grep -c 'Kotlin 2\.5\.0' tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt # [HEAD=0 EXPECT==2 @5378e56]</automated>
    <automated>grep -c '1206 diagnostic names' tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt # [HEAD=0 EXPECT==1 @5378e56]</automated>
    <automated>grep -c 'setOf("DEPRECATION", "REDECLARATION", "SYNTAX", "UNSUPPORTED")' tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/CompilerSuppressionArchitectureTest.kt # [HEAD=1 EXPECT==1 @5378e56 GUARD MUTATION: editing the single-word set makes the count 0]</automated>
    <automated>mise x -- ./gradlew :architecture-rules:check :code-rules:check :koverVerify :checkCoverageTiers spotlessCheck --console=plain # BUILD SUCCESSFUL; the module checks include detekt on every compilation, Dokka, both architecture suites and the catalogue staleness check</automated>
    <automated>git status --porcelain -- docs/catalogues # EXPECT: empty output (the generated catalogue pages are unchanged)</automated>
  </verify>
  <done>The 43 sites of `:architecture-rules` and `:code-rules` use square brackets or the full form, with no shadowed or clashing name. The catalogue pages are unchanged. The KDoc of `CompilerSuppressionArchitectureTest` names Kotlin 2.5.0 and 1206 diagnostic names, with the single-word set unchanged. Both module checks, the coverage rules and spotlessCheck pass on the committed content.</done>
</task>

<task type="auto">
  <name>Task 3: Rewrite the 44 sites of :command-service and pass every gate on the final HEAD, Qodana with 0 problems</name>
  <files>backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionCaptureIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/IdempotencyIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/NarrowBoundariesIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/OverloadIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/RegisterStudentIntegrationTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt, backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/EventTagsTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngineTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordCoreTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/idempotency/CommandOutcomesTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/FullJitterRetryPolicyTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/EntityIdResolversTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/registerstudent/RegisterStudentTest.kt, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentTest.kt, backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt</files>
  <read_first>
    - backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt (lines 55-80)
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt (lines 70-110)
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt (lines 110-150 and 205-225)
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionCaptureIntegrationTest.kt (lines 85-130)
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt (lines 75-90)
  </read_first>
  <action>
    1. Rewrite the 44 sites. Path prefixes: `IT` is
       `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/`, and `UT` is
       `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/`. Square brackets for Pairs
       (DSFNM), full form for data classes with one to five used properties (DD), and PD-1 `with(...)` for six or
       more:
       - `backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt:278`
         DD `it` (2 props: key, value). Take the full form if the element type is a data class. If it is a non-data
         type with component functions, take square brackets.
       - `IT` CommandServiceIntegrationTest.kt:161 DD `record` (4 props: commandType, attempt, outcome,
         appendedEvents) -> full form.
       - `IT` DecisionCaptureIntegrationTest.kt:
         - `:92` DD `event` (2 props: type, payload) -> full form.
         - `:99` and `:100` DD: the outer `retry ->` (commandId, attempt) contains the inner `earlier ->` (attempt,
           outcome). Rename the inner entry so that it does not shadow `attempt`, for example
           `(val earlierAttempt = attempt, val outcome)`.
         - `:113` DD on the `record` local from `recorder.committed().single()` (7 props) -> PD-1
           `with(recorder.committed().single()) { ... }`.
       - `IT` DecisionRecordIntegrationTest.kt:
         - `:120` and `:138` DD on the `recorded` locals from `awaitRecords(commandId, count = 1).single()` (6 props
           each) -> PD-1 `with(awaitRecords(commandId, count = 1).single()) { ... }`.
         - `:215` DD `decision` (3 props: commandId, knowledgeMarker, sourcedEvents) -> full form, renamed if a
           `commandId` is already visible.
       - `IT` IdempotencyIntegrationTest.kt:185 DSFNM `(command, key)` -> `[command, key]`.
       - `IT` NarrowBoundariesIntegrationTest.kt:94 DSFNM `(course, student)` -> `[course, student]`. `:104` and
         `:106` DSFNM `val (x, y) = a to b` -> `val [x, y] = a to b`.
       - `IT` OverloadIntegrationTest.kt:121 DD `overload ->` (2 props: failure, details) -> full form.
       - `IT` RegisterStudentIntegrationTest.kt:63 DD `record` (2 props: appendCriteria, consistencyMarker) and `:79`
         DD `record` (2 props: outcome, appendedEvents) -> full form.
       - `IT` SubscribeRaceIntegrationTest.kt:
         - `:158` DSFNM `(_, outcome)` -> `[_, outcome]` and `:159` DSFNM `(course, _)` -> `[course, _]`.
         - `:176` DD `it` (2 props: commandType, attempt) -> full form.
         - `:187` DD `conflict ->` (2 props: outcome, appendedEvents) and `:190` DD `event` (2 props: type, payload)
           -> full form, with no name reused between the nested scopes.
       - `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt:220`
         DD `it` in `.map { AppendedTag(it.key, it.value) }` (2 props: key, value) -> full form. Leave the
         `compareBy({ it.key }, { it.value })` selectors alone: each reads one property and is not a site. This is
         production code, so its behaviour must be identical. `DecisionRecordPublisherTest` covers it.
       - `UT` EventTagsTest.kt:134 DSFNM on `partition` -> `val [records, domainEvents] = ...`.
       - `UT` capture/DecisionCaptureEngineTest.kt:77 DD `appended` (2 props: type, tags) and `:112` DD `event` (2
         props: type, payload) -> full form.
       - `UT` capture/DecisionRecordCoreTest.kt:56 DD (4 props), `:67` DD (2 props) and `:96` DD (2 props) -> full
         form.
       - `UT` capture/DecisionRecordPublisherTest.kt:
         - `:81` DD on the `recorded` local (8 props, including commandId) -> PD-1
           `with(awaitRecords(commandId, count = 1).single()) { ... }`. The function has a `commandId` local, which
           wins over the member inside `with`. So the assertion on the record's own command id reads
           `this.commandId shouldBe commandId`. Write every other member bare.
         - `:89` DD `appended` (2 props: type, tags) -> full form. It moves inside the `with` block if the block
           covers it.
         - `:103` DD `recorded` (4 props) -> full form.
       - `UT` capture/DecisionReferenceTest.kt:83 DD `loser` (2 props: commandId, rejectionCode) and `:85` DD `retry`
         (2 props: outcome, rejectionCode). Both live in one block, and both would declare `rejectionCode`, which is a
         redeclaration. Rename the later entry, for example `(val outcome, val retryRejectionCode = rejectionCode)`.
         The `retry` initializer then reads the `commandId` entry of `loser`.
       - `UT` idempotency/CommandOutcomesTest.kt:48 and `:60` DSFNM `(command, success)` and `(command, rejection)` ->
         square brackets.
       - `UT` retry/FullJitterRetryPolicyTest.kt:123 DD `defaults` (3 props: base, cap, maxRetries) -> full form.
       - `UT` slice/EntityIdResolversTest.kt:40 DD `key` (2 props: courseId, normalizedName), and `:48` and `:56` DD
         `key` (2 props: courseId, studentId) -> full form.
       - `UT` slice/createcourse/CreateCourseTest.kt:178, `UT` slice/registerstudent/RegisterStudentTest.kt:81 and
         `UT` slice/unsubscribe/UnsubscribeStudentTest.kt:82 DD `decision` (2 props: outcome, appendedEvents) -> full
         form.
       - `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt`:
         - `:70` DD `event` (2 props: type, tags). The function's parameters are named `type` and `tags`, so rename
           the entries, for example `(val appendedType = type, val appendedTags = tags)`, and compare them against the
           parameters.
         - `:74` DSFNM `tags.map { (key, value) -> ... }` over `vararg tags: Pair<String, String>` ->
           `{ [key, value] -> ... }`.
       Rules for every PD-1 block:
       - The block holds exactly the statements that used the dropped local. Statements in between move in unchanged.
       - Inside the block, a member whose name equals a local or parameter of the enclosing function is written
         `this.name`. A test-class property with the same name as a member of the record would be hidden by the member,
         so check for that too.
       - If the compiler reports an unused return value on the `with` call, reorder independent assertions so the block
         ends in a Kotest assertion or a Unit call. If no order works, stop and report.
       - If a recount shows a site with five or fewer properties, use the full form instead. If a recount shows more
         than five at a site listed for the full form, use `with`.
    2. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the Gradle verify command. It needs Docker and can
       outlast the foreground limit, so run it in the background with `run_in_background` (skill section 4). Fix every
       finding at its cause.
    3. Commit the 22 files, for example `refactor(command): adopt the Kotlin 2.5 destructuring syntax in
       command-service`, with no `#N` reference and with the `Co-Authored-By` trailer of Task 1.
    4. Run the remaining verify commands on that commit: `editorconfig-checker`, `reuse lint`, the four git guards and,
       last, `scripts/qodana.sh` with the work dir of Task 1. Qodana must exit 0 with 0 problems. On exit 255, fix each
       reported problem at its cause, commit, rerun the Gradle verify command, and run Qodana again. Any other exit
       status is a launcher or Docker failure: report blocked. Never add a suppression, a baseline or an exclude, and
       never change `qodana.yaml`, `.qodana/**` or `config/detekt/**`.
    5. The SUMMARY's Verification list follows verify-touched-modules section 7. It gives every command verbatim, its
       result, the commit it ran on, and the Qodana exit status, problem count and printed HEAD. It also lists the
       sites per rule (68 / 23 / 7) with the form chosen, the PD-1 `with` sites, and the PD-2 KDoc change.
  </action>
  <verify>
    <automated>grep -c 'with(awaitRecords(commandId, count = 1).single())' backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionRecordIntegrationTest.kt # [HEAD=0 EXPECT==2 @5378e56]</automated>
    <automated>grep -c 'with(awaitRecords(commandId, count = 1).single())' backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisherTest.kt # [HEAD=0 EXPECT==1 @5378e56]</automated>
    <automated>grep -c 'with(recorder.committed().single())' backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/DecisionCaptureIntegrationTest.kt # [HEAD=0 EXPECT==1 @5378e56]</automated>
    <automated>mise x -- ./gradlew build checkDependencyLicences :koverVerify :checkCoverageTiers :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain # BUILD SUCCESSFUL on the final code commit; needs Docker, run in the background</automated>
    <automated>mise x -- editorconfig-checker # exit 0</automated>
    <automated>mise x -- reuse lint # exit 0</automated>
    <automated>git diff --name-only main...HEAD -- build-logic config/detekt qodana.yaml .qodana gradle.properties platform # guard, EXPECT empty output (also empty at 5378e56): no gate, compiler-option or platform change</automated>
    <automated>git diff --name-only main...HEAD -- '*.gradle.kts' # EXPECT exactly two lines: .claude/skills/spike-findings-axon5-dcb-courses/sources/build.gradle.kts and .planning/spikes/build.gradle.kts (no module build script gained a compiler option)</automated>
    <automated>git diff --name-only -G 'Suppress[(]' main...HEAD -- backend tooling # guard, EXPECT empty output (also empty at 5378e56): no suppression added or removed</automated>
    <automated>git diff --name-only -G 'name-based-destructuring' main...HEAD -- backend tooling build-logic gradle platform # guard, EXPECT empty output (also empty at 5378e56): no experimental flag</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-pov" scripts/qodana.sh # exit 0, 0 problems, on the final code HEAD; run in the background</automated>
  </verify>
  <done>All 98 sites are rewritten. The regression-gate build, the licence check, the coverage rules, both architecture suites, spotlessCheck, editorconfig-checker and reuse lint pass on the final code commit. The guards show no change to any gate config, build-logic, platform, module build script or suppression, and no experimental flag. `scripts/qodana.sh` exits 0 with 0 problems on that HEAD. The SUMMARY records every command with its result and commit.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Maven Central -> Gradle build | Kotlin 2.5.0 compiler, Gradle plugin, stdlib and BOM artifacts enter the build and every runtime classpath |
| Agent edits -> quality gates | The executor could make findings disappear by weakening a gate instead of fixing code |
| Source rewrite -> runtime behaviour | 98 mechanical rewrites in tests, test fixtures and two `main` sources must not change behaviour |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-pov-01 | Tampering | Kotlin 2.5.0 artifacts resolved by Gradle | medium | mitigate | The version is the one from the Renovate update, which passed the `renovate/stability-days` check. Only the version of existing `org.jetbrains.kotlin` coordinates changes, and no coordinate is added. `checkDependencyLicences` runs in Tasks 1 and 3. Checksum verification stays deferred to CICD-05 (STATE.md) |
| T-pov-02 | Tampering | Quality gates (detekt config, Qodana profile, build-logic, compiler options, suppressions) | high | mitigate | Task 3 runs the four git guards: no diff under `build-logic`, `config/detekt`, `qodana.yaml`, `.qodana`, `gradle.properties` or `platform`; only the two spike build scripts among `*.gradle.kts`; no `Suppress(` line; no `name-based-destructuring` text. The final Qodana run must exit 0 on the committed HEAD |
| T-pov-03 | Tampering | Rewritten destructuring sites | medium | mitigate | Square brackets keep the exact positional order. The full form binds by name. Renames avoid shadowing and redeclaration. Inside `with`, a clashing member is written `this.name`. Every test suite, the architecture suites and the byte-identical catalogue check run on the final code. `DecisionRecordPublisher` is covered by `DecisionRecordPublisherTest` |
| T-pov-04 | Information disclosure | Qodana runs | low | accept | `scripts/qodana.sh` analyses locally in Docker and uploads nothing. The work dir is under `$HOME/.cache` |
| T-pov-SC | Tampering | Dependency version bump (Gradle, not npm, pip or cargo) | medium | mitigate | No package-manager install happens, so the Package Legitimacy Gate does not apply. The bump changes only an existing first-party JetBrains coordinate family, already resolved by #119's green CI; see T-pov-01 |
</threat_model>

<verification>
- Task 1 (tracer) proves the stack on Kotlin 2.5.0. The regression-gate build passes with brackets, the full form, the
  full-form rename and the `with` scoping in `main` and test sources. Qodana on the tracer commit reports exactly
  87 problems, 4 / 20 / 63, none in a tracer file.
- Task 2 passes `:architecture-rules:check :code-rules:check :koverVerify :checkCoverageTiers spotlessCheck`, with
  `docs/catalogues/` unchanged and the KDoc of `CompilerSuppressionArchitectureTest` restated for 2.5.0.
- Task 3 passes the regression-gate build, the CI lint steps that the hook does not run, the four git guards, and
  `scripts/qodana.sh` with exit 0 and 0 problems on the final code HEAD.
</verification>

<success_criteria>
- `gradle/libs.versions.toml` and both spike builds name Kotlin 2.5.0, and nothing names the old version there.
- 0 Qodana problems on the final code HEAD: all 98 findings are fixed in code and none is added.
- No experimental compiler flag, suppression, baseline, exclude, Qodana profile change or detekt config change.
- Every module check, both architecture suites, the coverage rules, the licence check, spotlessCheck,
  editorconfig-checker and reuse lint pass on the committed content.
- The SUMMARY records PD-1 (the five `with` sites), PD-2 (the KDoc facts) and PD-3 (the tracer Qodana count) for the
  author's final approval.
</success_criteria>

<output>
Create `.planning/quick/261209-pov-upgrade-kotlin-to-2-5-0-and-resolve-the-/261209-pov-SUMMARY.md` when done
</output>
