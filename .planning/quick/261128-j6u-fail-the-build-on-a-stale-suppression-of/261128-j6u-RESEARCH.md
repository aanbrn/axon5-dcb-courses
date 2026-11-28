# Quick 261128-j6u: Fail the build on a stale suppression of a detekt rule - Research

**Researched:** 2026-11-28
**Domain:** detekt 2.0.0-alpha.6 suppression mechanics, Gradle task wiring in build-logic
**Confidence:** HIGH on the mechanism (spiked end to end), MEDIUM on the build-logic self-coverage question

## Summary

detekt applies `@Suppress` inside `detekt-core` (`Analyzer.analyze`) after a rule has produced its findings, with no
configuration switch, no baseline interplay and no extension hook that sees the dropped findings, so a custom rule or
extension cannot observe a suppressed finding [VERIFIED: javap of `dev/detekt/core/suppressors/SuppressionsKt.class` in
`detekt-core-2.0.0-alpha.6.jar`, plus the `Analyzer.kt` of tag v2.0.0-alpha.6 via WebFetch]. detekt 2.0.0-alpha.6 has no
unused-suppression rule; the only suppression rule is `ForbiddenSuppress` [VERIFIED: `default-detekt-config.yml` in the
`detekt-core` jar, line 656; the va6 SUMMARY]. A web search found no upstream issue for such a rule
[ASSUMED: search returned nothing; the detekt issue tracker was not searched directly].

The reliable mechanism is therefore **mutation**: copy each Kotlin file that holds a detekt-id suppression into a shadow
tree, change exactly one id literal so that it no longer matches, run the stock `dev.detekt.gradle.Detekt` task over the
shadow tree with the module's own classpath and config, and require that detekt reports a finding of that rule in that
variant. No finding in the variant means the suppression is stale. The original code is green, so every finding in a
variant is one that the mutated suppression was hiding, and attribution needs no scope computation (the annotated
element can be a catch parameter, as in `Doctor.kt`, or a `try` expression, as in `DecisionCaptureEngine.kt`, which a
text parser could not delimit).

**Primary recommendation:** per Kotlin compilation, add three cacheable tasks to `courses.kotlin-library`: a variant
generator (build-logic task class), a clone of `detektMain` over the variants with `ignoreFailures`, and a verifier
(build-logic task class) that reads the manifest and the checkstyle XML. Wire the verifier into `check`.

## Spike result (mechanism proven)

An init script registered a second task of the `Detekt` class in `:tooling:doctor`, mirrored `classpath`, `friendPaths`,
`apiVersion`, `languageVersion` and `jvmTarget` from `detektMain`, pointed `source` at a copy of `Doctor.kt` with
`@Suppress("TooGenericExceptionCaught")` changed to `@Suppress("-TooGenericExceptionCaught")`, and enabled the
checkstyle report [VERIFIED: ran locally this session]. Result: exactly one finding, rule `TooGenericExceptionCaught`,
line 25, in the mutated copy. With a second, unmutated copy of the same file in another variant directory
(`variants/0/...` and `variants/1/...`, same package and class), the run still reported one finding and only in
variant 0, so duplicate declarations across variant directories do not disturb attribution [VERIFIED: ran locally
this session, rule not type-dependent]. The task ran in under 2 seconds with a warm daemon.

The checkstyle report format, verbatim from the run:

```xml
<file name="../../../../tmp/j6u-spike/variants/0/tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/Doctor.kt">
	<error line="25" column="18" severity="error" message="..." source="detekt.TooGenericExceptionCaught" />
</file>
```

`name` is relative to the detekt `basePath` (the root project directory), so map a report file back to a variant by the
variant directory index in the path, not by absolute path. Rule id = `source` minus the `detekt.` prefix [VERIFIED: the
run above and `CheckstyleOutputReport` string constant `source="detekt.`].

## Suppression semantics to honour (detekt 2.0.0-alpha.6)

From `SuppressionsKt.isSuppressedBy` [VERIFIED: javap constants of `SuppressionsKt.class`]: a suppression id matches when
it equals the rule id, one of the rule's `aliases`, `ALL`, `all`, `All`, or `<ruleSetId>.<id>` / `<ruleSetId>:<id>`,
after the `detekt.` / `detekt:` prefix and surrounding quotes are stripped (prefix handling is from the WebFetch summary
of `Suppressions.kt`, [CITED: github.com/detekt/detekt v2.0.0-alpha.6 `Suppressions.kt`]). `ForbiddenSuppress` can never
be suppressed. A `@file:Suppress` drops the rule before it runs for the file; an element-level `@Suppress` filters
findings by the finding's element and its ancestors.

Aliases matter: `default-detekt-config.yml` gives rules aliases that are also compiler or IntelliJ ids, for example
`UNCHECKED_CAST`, `DEPRECATION`, `UNUSED_PARAMETER`, `unused`, `ClassName`, `PackageName` [VERIFIED: lines 188-854 of the
config in the `detekt-core` jar]. The compiler ones are already forbidden by `CompilerSuppressionArchitectureTest`.

**Catalogue of detekt ids.** `default-detekt-config.yml` inside the `detekt-core` jar (24 KB, in the `detekt`
configuration, which is the `detektClasspath` input of every `Detekt` task) lists every rule of every rule set, active
or not, with `aliases: [...]`. Top-level keys at indent 0 are rule sets, PascalCase keys at indent 2 are rules. A
line-based read (no YAML library) is enough. Plugin rule sets would need their own config; none are used here
[ASSUMED: plugin rule sets ship a `config/config.yml`; irrelevant today].

## Architecture

Per Kotlin compilation (main, test, and each suite or fixture compilation), registered where `courses.kotlin-library`
already loops `kotlin.target.compilations.configureEach`:

1. `StaleSuppressionVariants` (build-logic task class, `@CacheableTask`, new in
   `io.github.aanbrn.courses.buildlogic.governance` or a new `quality` package). Inputs: the compilation's Kotlin source
   files (`.kt` and `.kts`, `@PathSensitive(RELATIVE)`), the `detektClasspath` (catalogue). Reads each file, finds
   `@Suppress` annotations on comment- and string-masked text, keeps string-literal ids that are in the catalogue, and for
   each (site, id) pair writes a variant `<out>/<n>/<module-relative path>` with only that id literal changed to
   `"-<id>"`, plus `manifest.json` (variant index, repo-relative file, line, id, accepted rule ids). Output is empty when
   no file holds a detekt id, so the next two tasks are NO-SOURCE. Keep the module-relative path (`src/test/kotlin/...`):
   the `excludes` globs in `config/detekt/detekt.yml` (`**/test/**`, `**/architectureTest/**`) must still match.
2. `detektStaleSuppression<Compilation>` (stock `dev.detekt.gradle.Detekt`, created with
   `tasks.register<Detekt>` in the convention). Mirror from the compilation's `detekt<Compilation>` task:
   `classpath`, `friendPaths`, `apiVersion`, `languageVersion`, `jvmTarget`; set `source` to the variant directory,
   `ignoreFailures = true`, enable only the checkstyle report to a file under `build/`. The plugin's task defaults
   (config, buildUponDefaultConfig, basePath, detektClasspath) apply to every `Detekt` task
   [VERIFIED: `DetektBasePlugin.setTaskDefaults`, the plugin sources jar]. It is `@CacheableTask` and has
   `@SkipWhenEmpty` source, so it is NO-SOURCE for modules without sites.
3. `StaleSuppressionCheck` (build-logic task class, `@CacheableTask`): inputs manifest and checkstyle XML; for every
   manifest entry, requires at least one `<error>` in that variant whose rule id equals the entry's accepted ids (rule id
   or alias); fails with `path:line: @Suppress("<id>") suppresses nothing; detekt reports no <rule> finding here`.
   Writes a report file as output. `check` depends on it. Name it explicitly in the CI command, like
   `checkDependencyLicences` (`.github/workflows/ci.yml` lines 88-97), so a module that loses the gate fails the run
   instead of skipping it [CITED: ci.yml comment].

Cost: one detekt analysis per (site, id), over one file each, and only in modules that have sites (today four
sites: `Doctor.kt`, `TypedId.kt`, `DecisionCaptureEngine.kt`, `DecisionRecordPublisher.kt`, plus the file-level
`StudentEvents.kt` [VERIFIED: grep of `@Suppress` over the repository this session]). Reruns are served from the build
cache; a module without sites adds only task-graph nodes. The `classpath` input means an edit of any file in a module
with sites reruns that module's variant task, like `detektMain` does.

### Fixture tests (existing pattern)

`build-logic/src/functionalTest/.../QualityGatesFunctionalTest.kt` uses `GradleFixture.standard(projectDir)`,
`fixture.file(path, content)`, `fixture.runAndFail(task)`, and asserts `result.task(...)?.outcome` and
`result.output shouldContain` [VERIFIED: read this session]. Add a new class (or tests there) with:
needed `@Suppress("TooGenericExceptionCaught")` on a real `catch (e: Exception)` passes; the same suppression on code
with no catch fails and the output names file, line and id; a stale id next to a needed id in one annotation fails for
the stale id only; two sites in one file, one stale one needed (the duplicate-file case, spiked only with an unmutated
twin, so this one is [ASSUMED] until run); a `@file:Suppress("MatchingDeclarationName")` needed vs stale; an alias id
(`unused`) accepted; a comment or string that only contains `@Suppress("TooGenericExceptionCaught")` is not a site;
an IntelliJ id such as `UnstableApiUsage` is ignored (not in the catalogue). Fixture source strings must not start with
an SPDX line (reuse lint reads the literal as a licence expression, vvk SUMMARY pattern). A TestKit run enables the
configuration cache and isolated projects on every run (`GradleFixture.run` doc), so the new tasks must be
configuration-cache and isolated-projects safe: no `Project` access at execution time, mirror properties with providers.

## Don't Hand-Roll

| Problem | Don't build | Use instead | Why |
|---------|-------------|-------------|-----|
| Deciding whether a suppression silences something | A text or PSI model of annotation scopes | Mutate the id and let detekt itself report | Scopes include catch parameters and `try` expressions; detekt also applies aliases, rule-set prefixes, `excludes` and `active: false` |
| Running detekt on the variants | A custom invoker of detekt-cli | A second task of class `dev.detekt.gradle.Detekt` with properties mirrored from `detektMain` | Same classpath, config, type resolution and caching as the real gate |
| Masking comments and strings | A regex over the raw text | The `KotlinCodeView` algorithm of `tooling/architecture` | A URL string holds `//`, a glob holds `/*`; both break regex stripping |

## Common Pitfalls

1. **Duplicating the parser.** `SuppressAnnotation` and `KotlinCodeView` live in `tooling/architecture/src/main`, which
   build-logic (a separate included build) cannot depend on. `SuppressAnnotation` also exposes only the id text, not the
   literal offsets that mutation needs. Port the masking scan into build-logic with its own tests, and extend the port
   with literal offsets; do not make `tooling/architecture` depend on build-logic. Accept the small duplication and say so
   in the KDoc, or the planner may choose to move both classes into a new small shared included build (not recommended for
   a quick task).
2. **build-logic cannot gate itself.** Task classes in build-logic `main` are not on the classpath of
   `build-logic/build.gradle.kts`, which has its own `detekt` setup (and the `detektMain`, `detektTest`,
   `detektFunctionalTest` tasks). Sources there today hold only IntelliJ ids (`UnstableApiUsage`,
   `ConvertCallChainIntoSequence`). Recommended default: cover the modules, the root and `tooling` through
   `courses.kotlin-library`, and state in `docs/tooling.md` that suppressions of detekt ids are not allowed in build-logic
   sources until a follow-up covers them; plan a Konsist guard only if the planner wants it enforced mechanically
   (it needs the id catalogue, which the architecture test module does not have). Raise as an open question.
3. **detekt does not analyse module build scripts.** `backend/**/build.gradle.kts` and `scripts/**/*.kts` are outside
   the compilations' sources (va6 SUMMARY), so a detekt-id suppression there is always ineffective and is not seen by the
   variant run. Precompiled scripts under `build-logic/src/main/kotlin` are analysed by build-logic's own `detektMain`.
   Mention the gap in the docs.
4. **Excluded or inactive rules.** A suppression of a rule that the config excludes for that path or sets
   `active: false` yields no finding in the variant, so it is reported stale. That is correct (it suppresses nothing) and
   worth a sentence in the docs and one fixture.
5. **Redundant but not stale in isolation.** If an outer suppression (class or file level) already covers a finding, the
   inner one is reported stale when mutated alone. That is the desired outcome. Conversely two sites of the same id never
   both pass on one finding, because each variant mutates one only.
6. **Path-sensitive config.** Do not place variants at a path that changes glob matching; keep `src/<set>/kotlin/...`
   below the variant directory. Do not use the repo-relative path with a `build/` prefix removed.
7. **Mutated id must not be a valid id.** `"-<id>"` is not stripped by the `detekt.`/`detekt:` normalisation and matches no
   rule or alias; do not use a prefix such as `detekt:`.
8. **Isolated projects.** An init script cannot read other projects under isolated projects (the spike needed
   `-Dorg.gradle.unsafe.isolated-projects=false`); the real wiring is per project inside the convention plugin, which
   is the supported shape.

## Environment Availability

All needed tools already run in the repository: Gradle wrapper through `mise x -- ./gradlew`, detekt 2.0.0-alpha.6 from
`gradle/libs.versions.toml` line 8, JDK from `.java-version`. No new dependency, no package to install, so no package
legitimacy audit. Spike artefacts are in `/tmp/j6u-spike` and `/tmp/j6u-*`; the repository is unchanged (`git status`
clean).

## Validation Architecture

| Property | Value |
|----------|-------|
| Framework | JUnit 6 + Kotest assertions + Gradle TestKit (`functionalTest` suite of `build-logic`) |
| Quick run | `mise x -- ./gradlew :build-logic:functionalTest --tests '*StaleSuppression*'` |
| Full suite | `mise x -- ./gradlew build checkDependencyLicences -x integrationTest -x :koverVerify -x :checkCoverageTiers` (the CI command, ci.yml lines 96-97) |

Requirements map: TEST-13 (already used by va6 and vvk for this thread; the planner must confirm the id in
`.planning/REQUIREMENTS.md`). Tests: the fixture cases listed above, plus a pure-Kotlin test of the ported scanner
(the build-logic build has only `main` and `functionalTest` source sets, so a scanner unit test needs the
`functionalTest` suite or a new `test` suite; prefer plain tests inside `functionalTest` that call the class directly,
as the `governance` subfolder of `functionalTest` does for the other checks [ASSUMED: not opened this session]).
Wave 0 gaps: the new test class; nothing else.

## Security Domain

No network, secrets, or untrusted input are involved; the task reads repository sources and writes under `build/`.
ASVS V5 applies in the small: the generator writes variant files at paths derived from repository-relative paths, so
normalise and reject any path that escapes the output directory (path traversal) and write only below the task output
directory. Pin nothing new. Keep the new tasks free of `Exec` and shell calls.

## Project Constraints (from CLAUDE.md)

- No new suppressions anywhere; every artifact auto-formatted (ktfmt via Spotless, `// SPDX-License-Identifier: MIT`
  header, 120 columns) and style-checked; build-logic is analysed by the same strict detekt (KDoc on public declarations,
  end-of-sentence format) and Dokka with `failOnWarning`.
- Idiomatic Kotlin, no kapt, no code generators; versions come from the catalog, nothing hard-coded.
- Cacheable tasks with declared inputs and outputs (INFRA-10); configuration cache and isolated projects stay on.
- Documentation in English; every artifact reference quality. Work goes through GSD, on the phase branch; executors run
  in isolated worktrees.
- Docs to update: `docs/tooling.md` (the suppression-policy bullet at lines 152-162 ends with "No gate reports a stale
  suppression of a detekt rule id ... so remove a suppression in the change that makes it unnecessary", which becomes
  false; also the detekt paragraph at lines 91-96) and ADR-0018 (same sentence in its Outcome; D-27 is its decision).
  ADR style: add an "Amendment of 2026-11-28" paragraph as ADR-0013 does, rather than rewriting history
  [CITED: docs/adr/0013 line 95 shows the amendment form].

## Assumptions Log

| # | Claim | Section | Risk if wrong |
|---|-------|---------|---------------|
| A1 | Two variants of one file with different mutated sites attribute correctly for type-dependent rules | Fixture tests | Low; fall back to one task invocation per round (at most one variant per file) |
| A2 | Plugin rule sets ship a default config the catalogue could read | Suppression semantics | None today; only core rule sets are used |
| A3 | No upstream detekt issue exists for an unused-suppression rule | Summary | None for this task; matters only for an upstream proposal |
| A4 | `functionalTest/governance` tests call check classes directly | Validation Architecture | Planner reads the folder before choosing the scanner test shape |
| A5 | TEST-13 is the requirement id of this thread | Validation Architecture | Wrong id in the plan front matter |

## Open Questions

1. **How to cover build-logic's own sources?** Not coverable by the same convention (pitfall 2). Recommend documenting the
   limit now; ask the author only if a mechanical guard is wanted.
2. **Should a detekt id in a `.kts` that detekt never analyses fail?** It is always ineffective. Cheap to add to the
   variant generator for build-logic-analysed scripts only; for module build scripts it needs a repository-wide scan
   with the catalogue. Recommend: document, defer.

## Sources

- Local, read or run this session: `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`,
  `build-logic/build.gradle.kts`, `config/detekt/detekt.yml`, `tooling/architecture/.../SuppressAnnotation.kt` and
  `KotlinCodeView.kt`, `CompilerSuppressionArchitectureTest.kt`, `QualityGatesFunctionalTest.kt`, `GradleFixture.kt`,
  `docs/tooling.md`, `docs/adr/0018-...md`, the va6 and vvk SUMMARY files, `.github/workflows/ci.yml`.
- detekt 2.0.0-alpha.6 artifacts from the Gradle cache: `detekt-core` jar (`default-detekt-config.yml`,
  `SuppressionsKt`), `detekt-report-checkstyle` jar (`CheckstyleOutputReport`), `detekt-gradle-plugin` sources jar
  (`Detekt.kt`, `DetektBasePlugin.kt`, `SharedTasks.kt`) - HIGH.
- github.com/detekt/detekt tag v2.0.0-alpha.6: `detekt-core/.../Analyzer.kt`, `suppressors/Suppressions.kt` via WebFetch
  summaries - MEDIUM (summaries, not verbatim). detekt.dev suppression docs and Discussion #4890 (origin of
  `ForbiddenSuppress`) via WebSearch - LOW.

**Valid until:** until the detekt version in `gradle/libs.versions.toml` changes (alpha API; re-run the spike on a bump).
