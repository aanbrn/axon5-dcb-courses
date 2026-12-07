---
status: "accepted"
date: "2026-12-06"
decision-makers: ["repository author (decision D-27 of phase 03, as amended on 2026-11-26)"]
---

# ADR-0018: Qodana runs a committed inspection profile, Spring entry points and the pinned Axon Framework plugin

## Context and Problem Statement

The required `qodana` job runs the IntelliJ IDEA inspections of the Community image with `failThreshold: 0`, no baseline
and no suppression (D-27). At commit `6a9b2e6` it reported 12 findings that the author's IDE did not show:

- 10 `UnusedSymbol` on members that only a framework calls: four `@CommandHandler` `handle` methods, four
  `@EventSourcingHandler(payloadType = ...)` handlers, the `@InjectEntityId` constructor property of `EnrolmentDecision`
  and the `@Bean` method of the test configuration of `CommandServiceComponentTest`.
- 2 `SameParameterValue` on the public contract constructors `RegisterStudentResult.Rejected(code)` and
  `UnsubscribeResult.Rejected(code)`; `code` is the shared result shape of D-17.

The IDE has the bundled Spring plugins and the Axon Framework plugin, which mark those members as used. The Community
image has neither. The IDE also showed an error that Qodana never reported, at `DecisionCaptureEngine.kt:172`: an
inaccessible `org.jetbrains.annotations.UnknownNullability` annotation on an inferred type. D-27 named the plugin route
first (pinned version, checksum, never "latest") and a profile with entry points as the fallback.

## Decision Drivers

- Zero findings with `failThreshold: 0`, no baseline and no suppression.
- The gate and the IDE agree, so the committed profile is also importable into the IDE.
- Third-party code that runs inside a required gate is pinned, verified and reviewed on every bump.
- A mechanism that silently stops working turns the gate red instead of leaving it green.

## Considered Options

- Suppressions in the code. Rejected by D-27.
- A baseline. Rejected by D-27.
- Registering the handlers explicitly instead of by annotation. A design change of the framework wiring to please an
  inspection.
- Entry points through the `bootstrap` key of `qodana.yaml`. Tried and failed in this repository (see Outcome).
- Entry points installed by the launcher, with an analysis cache that is emptied every run (chosen, for Spring).
- Spring by a code change to the test bean. Not needed once the entry point exists.
- The `plugins:` key of `qodana.yaml` for Axon. Rejected: Qodana installs whatever version the Marketplace resolves at
  run time, which does not meet D-27 (pinned version and checksum).
- The pinned Axon Framework plugin, downloaded by version, verified and mounted read-only by the launcher (chosen, for
  Axon).
- Axon annotations as entry points. Rejected: a duplicate mechanism hides a plugin that fails to load.
- A YAML profile or an XML profile. XML chosen, because the IDE can import it.

## Decision Outcome

Chosen: a committed XML profile, the Spring entry points installed by the launcher, and the pinned Axon Framework
plugin as the only mechanism for Axon, with every framework annotation covered by exactly one mechanism.

### The profile

`.qodana/profiles/courses.xml` is loaded by `profile.path` in `qodana.yaml` (Qodana logs "Inspecting with the 'courses'
profile"; the launcher passes no profile flag, which would override it). It is IntelliJ's `Default` plus three deviations,
pinned by `checkQodanaProfile`:

- **`SameParameterValue.highestModifier` is `PRIVATE`.** The inspection skips a method whose visibility sorts before the
  option (the enum order is `PUBLIC`, `PROTECTED`, `PACKAGE_LOCAL`, `PRIVATE`, default `PROTECTED`), so public API is not
  reported because of its in-project call sites, which say nothing about a public contract, while private methods are.
  Measured: with `PRIVATE`, public and `internal` methods and public constructors called with one constant are skipped
  and a private function is reported. `PACKAGE_LOCAL` and `packageLocal` are dropped by Qodana (an empty option in
  `effective.profile.xml`, so the default applies); only `PRIVATE` is applied. Kotlin has no package-level visibility, so
  for this code base `PRIVATE` is the same scope.
- **`Annotator` runs with `highlightErrorElements`, `runAnnotators` and `runVisitors` all `true`.** Their 2026.3
  defaults are `true`, `true` and `false`; `runVisitors` adds compiler-level diagnostics such as the IDE's
  inaccessible-annotation error. Experiment on the commit with line 172 unchanged: it reports the
  `UnknownNullability` annotation at `DecisionCaptureEngine.kt:172` (twice) and adds findings that are all real: two
  unused catch parameters (`DecisionRecordPublisher.kt:133`, `TypedId.kt:71`) and "never used" duplicates of the
  framework members. Fixes, each in its own commit: explicit lambda parameter types at line 172, and `_` for the two
  catch parameters. No finding was left to tool noise.
- **`LatestMinorVersion` is off (amendment of 2026-12-02).** The Gradle best-practice inspection reports a wrapper
  `distributionUrl` that is behind the newest Gradle release. Its element sets `enabled` and `enabled_by_default` to
  `false` and keeps the `Default` level `WARNING`, because Renovate keeps the wrapper current. The reasons are in the
  amendment under More Information.

### The Spring entry point

IntelliJ keeps entry-point annotations per project, in `.idea/misc.xml` (component `EntryPointsManager`), not in an
inspection profile. The Community image has no Spring plugin, so `.qodana/entry-points.xml` lists each Spring
annotation whose members Spring calls reflectively and Qodana reports as unused, by its full name and only once a finding
proves the need:

- `org.springframework.context.annotation.Bean`, for the `@Bean` methods of the test configurations (the component test
  first reported it).
- `org.springframework.test.context.DynamicPropertySource`, for the static method that hands the Testcontainers Axon
  Server address to the Spring context of `CommandServiceIntegrationTest` (added on 2026-11-27, when wave 7 of phase 03
  introduced the first such method and the gate reported it as an unused function).

Other Spring names are not listed: nothing reports them today. A new one is added the same way, to the list and to the
policy of `checkQodanaProfile`, rather than by rewriting test code around the missing plugin.

- **The `bootstrap` route failed.** Copying the file to `.idea/misc.xml` from the `bootstrap` key left Qodana without
  modules ("This project contains no modules. Inspection cannot proceed.", 0 modules against a baseline of 53). The same
  happened with an empty `.idea/` created by the bootstrap and with a copy of Qodana's own `gradle.xml`.
- **The launcher route works.** `scripts/qodana.sh` writes the committed file to `.idea/misc.xml` of the exported
  project before `docker run`, refuses a project that already has `.idea/` or a symlinked list, and names an analysis
  cache by the git blob of the list. Measured: 53 modules, the `@Bean` finding gone, the test file unchanged, a
  lookalike private annotation named `Bean` still reported (the entry point matches the full name only).
- **A warm analysis cache breaks the import.** With the same key and the cache left by the previous run, Qodana skipped
  the Gradle sync, kept the cached project model and reported 93 false "Unresolved reference" findings in the precompiled
  script plugins of `build-logic` (53 modules either way). Qodana restores `.idea` settings from its analysis cache
  before it reads the project (QD-13987). The launcher therefore empties the analysis cache before every run and keeps
  the shared Gradle home, which is what makes a run cheap: a run takes about two minutes. CI caches only
  `cache/gradle`.

### The Axon Framework plugin

`.qodana/axon-plugin.properties` pins `io.axoniq.ide.intellij` 0.10.1 (Marketplace id 18628) and the SHA-256 of its zip,
`20836a04198db59ddb5e958076cb364d15ce85f6ca30055c839a47cd7ecb695f`; the plugin jar inside is
`924cb8f1ba3c30e0d3970191d2adbbf2b2ab7e9d2012f355f100bdfa44181fef`, and both were verified. The launcher owns the
endpoint and the one allowed id, validates the pin (one `id`, a dotted version, 64 lower-case hex digits), downloads
exactly that version over HTTPS, verifies the zip before it unpacks anything, and mounts the unpacked directory read-only
at `/opt/idea/plugins/IdeaPlugin`. A wrong checksum or a different id exits 1 before Docker starts (both probed). The
plugin loads: `Axon Framework (io.axoniq.ide.intellij, 0.10.1)` appears in `idea.log`.

- Renovate proposes new versions from the JetBrains Marketplace updates API with the 7-day cooldown and no automerge.
  The pull request uses the repository's existing `deps` label, because the `deps:*` labels belong to
  `.github/labels.yml`; its body note lists the checksum steps. The pin never takes the `renovate[bot]` governance
  exemption, so a bump needs the `governance-approved` label (three cases in `test-check-pr.sh`).
- **Sentry.** The plugin bundles a Sentry client. Static analysis of the jar: `ReportingService` initialises Sentry with a
  hard-coded DSN, `sampleRate` 1.0 and `enableUncaughtExceptionHandler` false, and is referenced only by the `Report to AxonIQ`
  button of the IDE error dialog and a Tools-menu action, both user actions. The inspections and the usage provider
  never touch it, and the word "sentry" does not occur in the run log. The gate sends nothing without a user action.
- Nine members were reported as unused before the plugin; the plugin clears the eight handlers. The ninth, the stored
  `@InjectEntityId` property of `EnrolmentDecision`, was real dead state (the model never reads the key), so the forced
  creator now takes no parameter, like `StudentRegistrationDecision`, and `UnsubscribeStudentTest` stays green.

### One mechanism per annotation

Spring is covered by the entry point, Axon by the plugin only. If the profile and the plugin both covered an annotation,
a plugin that failed to load would leave the gate green and the failure invisible. With one mechanism a plugin that does
not load brings the Axon findings back and fails the gate. `checkQodanaProfile` therefore rejects any Axon name in the
entry-point list.

### `RejectionCode` is not a value class

Even with `PRIVATE`, the two `Rejected(code)` constructors stayed reported. A probe with the same shape but an `Int`
parameter was not reported, so the cause is the parameter type: Kotlin compiles every constructor that takes a value
class to a private constructor with a mangled signature, and Qodana's reference graph sees that as a private method.
No `highestModifier` value can tell it from a private method that is meant to be reported. The author decided that
`RejectionCode` becomes a regular immutable class (equality by value, `toString()` returns the value, the same format rule
and JSON form), which keeps the shared result shape of D-17 and the public API.

### The guard and the IDE

`checkQodanaProfile` (part of `check`; 20 functional tests) parses both files with an XXE-hardened DOM parser and fails on
any other tool, attribute, option, entry point or wildcard, with a DOCTYPE, or with a missing file. The policy is written
in the governed `courses.governance.gradle.kts`. To use the profile in IntelliJ IDEA without committing `.idea/`, import it
(Settings | Editor | Inspections | Import Profile...) and select `courses`; the IDE needs no entry-point configuration
because its bundled Spring plugin and the Axon Framework plugin already apply.

### Consequences

- Good, because the gate reports zero findings with no suppression, no baseline and no exclusion change, and the IDE and
  the gate agree.
- Good, because third-party code in the gate is pinned by version and checksum, verified before it is unpacked, mounted
  read-only and reviewed on every bump.
- Good, because a mechanism that stops working fails the gate.
- Bad, because the gate downloads the plugin on a cold work directory and needs `curl` and `unzip`.
- Bad, because the analysis cache is rebuilt on every run (about two minutes) to avoid the stale project model.
- Bad, because `RejectionCode` loses the inline representation of a value class; it is a small immutable class used in a
  handful of result types.

### Confirmation

`scripts/qodana.sh` exits 0 with zero results on the final commit (53 modules, plugin loaded). `checkQodanaProfile` and its
functional tests, the probes (a lookalike `Bean`, an unannotated unused function, a private same-value parameter, a bad
checksum and a different plugin id) and `bash scripts/governance/test-check-pr.sh` pin the behaviour.

The phase-end confirmation of Phase 3 (plan 03-25, run on 2026-11-29 at commit `5cef6e0`, the final commit of the phase's
sources) found the decision unchanged:

- **The gate.** `scripts/qodana.sh` on the committed HEAD exited 0 with "Analysis results: 0 problem detected", with
  `failThreshold: 0`, no baseline, no suppression and 53 modules in `projectStructure/Modules.json`. The `courses` profile
  was applied and `Axon Framework (io.axoniq.ide.intellij, 0.10.1)` appeared in `idea.log`. The phase added no new Spring
  or Axon annotation to the entry-point list: `.qodana/entry-points.xml` still holds `Bean` and `DynamicPropertySource`
  only, and `grep -c 'itemvalue="org.axonframework' .qodana/entry-points.xml` prints 0.
- **The probe.** On a copy of the commit outside the repository, one unannotated private function that nothing calls
  (`private fun probeControlUnused(value: Int): Int = value + 1`) was added to `CreateCourseHandler`, and the launcher ran
  on the copy. It exited 255 with exactly two results, both for that function (`UnusedSymbol` and its `Annotator`
  duplicate). No member that carries `@CommandHandler`, `@EventSourcingHandler`, `@EventCriteriaBuilder`,
  `@ForcedEntityCreator`, `@InjectEntityId` or `@EventSourced` was reported, although the four slices use all six (4
  `@CommandHandler`, 8 `@EventSourcingHandler`, 4 `@EventCriteriaBuilder`, 4 `@ForcedEntityCreator`, 2 `@InjectEntityId`
  and 4 `@EventSourced` occurrences), so the pinned plugin covers every Axon annotation of the phase on its own. A first probe whose control returned the constant
  `42` also reported `SameReturnValue`, which came from the shape of the control, not from the plugin.
- **No finding was fixed in this plan.** The run reported none, so no source changed and no suppression, baseline,
  exclusion or entry point was added.

A later change that adds an Axon annotation outside these six, or a Spring annotation whose members Qodana reports, amends
this ADR the way the entry for `DynamicPropertySource` did.

## Pros and Cons of the Options

### Entry points through the `bootstrap` key

- Bad, because it produced a project without modules in every variant tried here, so no inspection ran.

### Entry points installed by the launcher

- Good, because Qodana reads a project that already has the settings when it opens it, and the Gradle import still
  yields every module once the analysis cache is empty.
- Bad, because the launcher owns a file copy and a cache rule that Qodana does not document as a contract.

### The `plugins:` key of `qodana.yaml`

- Good, because it needs no launcher code.
- Bad, because the compatible version can change when the Marketplace publishes an update, which does not meet the
  pinned-version-and-checksum condition of D-27.

### The pinned plugin mounted by the launcher

- Good, because the version and checksum are the pin, the download is verified, and the mount is read-only.
- Bad, because the launcher has more code to maintain and a bump needs a manual checksum update.

### Axon annotations as entry points

- Good, because no third-party code runs in the gate.
- Bad, because it duplicates the plugin and hides a plugin that fails to load, and the list grows with every Axon
  annotation the code uses.

## More Information

- This ADR amends the Qodana Key Decision in `.planning/PROJECT.md` and D-27 in `03-CONTEXT.md`; plan 03-25 shrinks to a
  phase-end confirmation that amends this ADR.
- Revisit when the image's year.minor changes (re-check the option names, their defaults and whether `PACKAGE_LOCAL` is
  applied), when the plugin's build range excludes the image, when Qodana offers a configuration key for entry points or
  fixes the warm-cache import, when a Spring plugin becomes mountable, or when a framework annotation appears that
  neither mechanism covers.

Amendment of 2026-11-28 (author decision): a suppression of a detekt rule id that no longer silences anything was the one
unguarded kind. Qodana's `RedundantSuppression` ignores detekt ids, detekt 2.0.0-alpha.6 has no unused-suppression rule,
and compiler diagnostics are forbidden outright by `CompilerSuppressionArchitectureTest`, which left D-27's rule that a
suppression exists only while it is needed unenforced for detekt. Every Kotlin module now runs `checkStaleSuppressions`,
part of `check` and named by the CI build step. It decides by mutation: for each detekt id it writes a copy of the file
with only that id switched off and runs the stock detekt task over the copies, so a suppression whose rule reports
nothing in its copy is stale. Mutation was chosen because detekt applies aliases, prefixes, `excludes` and `active: false`
itself, and no extension hook sees a suppressed finding. build-logic cannot apply its own task classes in its build
script, so `BuildLogicDetektSuppressionArchitectureTest` forbids any detekt-id suppression below `build-logic/`, with an
empty allowlist. Which ids count comes from the `default-detekt-config.yml` of `detekt-core`, and an id that IntelliJ and
detekt both honour (`unused`, `RedundantVisibilityModifier`, `ALL`) counts as a detekt id, so it must silence a detekt
finding where it stands. The build scripts of the modules and `scripts/**/*.kts` are not analysed by detekt, so a detekt id
there never takes effect and no gate reports it; that gap is documented in `docs/tooling.md`, not gated. Confirmation:
the fixtures of `StaleSuppressionCheckFunctionalTest`, a probe suppression in `tooling/architecture` and one in
`build-logic` that each failed their gate and passed once removed, and CI naming the task. The first run found a stale
`SwallowedException` suppression in `TypedId.kt`, which this change removed.

Amendment of 2026-11-28 (author decision): the 125 active detekt rules and the inspections of the committed Qodana
profile overlap, and both gates keep every overlapping defect class. The audit ran a probe corpus of 160 one-construct
Kotlin files through both tools (detekt 2.0.0-alpha.6 with `config/detekt/detekt.yml`, Qodana image 2026.3, five Qodana
runs and four detekt runs, evidence kept outside the repository). Of the 125 rules, 42 have a Qodana inspection that
reports the same defect, 11 overlap only in part and 72 are detekt-only; the tables below record the verdict of each.
Both gates stay because they answer different needs: detekt gives Gradle-level feedback in every local build without
Docker, and Qodana is the safety net with wider forms of the same defect and the build scripts that detekt does not
analyse. A wholesale de-duplication was considered and rejected: switching off 20 detekt rules (the control-flow empty
bodies, the `unused` family and the naming rules that Qodana reports more widely) and excluding 22 Qodana inspections
for the detekt source directories. It would have cost the fast local feedback for the most frequent finding class,
forced a rewrite of the `unused` fixture of `StaleSuppressionCheckFunctionalTest` and left a 22-entry exclude list to
keep in step with the module list. No Qodana exclude is added and no detekt rule is switched off for overlap.

The suppression rule follows from this. A suppression uses the id of the tool that reports the finding, so where both
tools report the same site, both ids are needed to silence it. `checkStaleSuppressions` keeps a detekt id honest and
Qodana's `RedundantSuppression` keeps an IntelliJ id honest, each only for its own ids. A shared id such as `unused`
counts as a detekt id and must silence a detekt finding where it stands, as the previous amendment says. Fixing the
finding stays the default; no suppression of an overlapping class exists today.

Contradiction check: configuration changes only where one tool's configured scope or strictness deliberately allows
something that the other still flags and the difference bites today. None does. The one configured detekt scope with a
Qodana twin is the `naming.FunctionNaming` exclude for test sources; Qodana's `FunctionName` and `TestFunctionName` also
cover tests, accept the prose names in backticks that the exclude exists for and report nothing at HEAD, so Qodana is
stricter there, not contradictory. The other differences are latent and do not bite: detekt `UnusedVariable` and
`UnusedParameter` exempt the names `ignored` and `_` where Qodana flags `val ignored` (no such name exists in the
sources), detekt `UnusedPrivate*` has no entry points where Qodana has the Spring entry points and the Axon plugin (no
private function carries a framework annotation), and detekt `PackageNaming` is stricter than IntelliJ while detekt
`EnumNaming` is looser than `EnumEntryName`. When one of them first bites, the stricter verdict stands and the code
changes. A framework-invoked member that only detekt flags gets a narrow detekt `ignoreAnnotated` configuration that
mirrors the Qodana entry points, never a suppression, and each such change gets its own amendment.

Compiler-duplicate probe: four detekt rules repeat K2 compiler warnings (`UnnecessaryNotNullOperator`,
`UnnecessarySafeCall`, `UnsafeCast`, `UnusedUnaryOperator`). A rule is switched off only if `allWarningsAsErrors` fails
every compilation on its warning. A probe on an unmodified copy of the base commit put the four constructs in one file
per compilation:

| Compilation                                   | `!!` on a non-null value | `?.` on a non-null value | impossible cast | unused unary `+`        |
| --------------------------------------------- | ------------------------ | ------------------------ | --------------- | ----------------------- |
| `:contracts-kernel:compileKotlin`             | error                    | error                    | error           | error                   |
| `:contracts-kernel:compileTestKotlin`         | error                    | error                    | error           | error                   |
| `:command-service:compileComponentTestKotlin` | error                    | error                    | error           | error                   |
| `:build-logic:compileKotlin`                  | no diagnostic            | no diagnostic            | no diagnostic   | warning, build succeeds |

Every module compilation fails with `warnings found and -Werror specified`, but build-logic does not set
`allWarningsAsErrors` and reports no diagnostic for three of the constructs and a plain warning for the fourth. In
build-logic detekt is therefore the only gate for those three and the second gate for the fourth, and the four rules
share one configuration file across modules and build-logic, so all four stay active and `config/detekt/detekt.yml` is
unchanged. The condition for revisiting is that build-logic compiles with warnings as errors, which is a compiler-flag
change outside this amendment.

The `exclude` list of `qodana.yaml` is now pinned like the profile and the entry-point list: `checkQodanaProfile`
compares it with the policy in `courses.governance.gradle.kts` and fails on an added, removed or duplicated name, an
added or removed path, a name without paths (which excludes the inspection for the whole project), a glob and any YAML
form outside the fixed shape. Only directory prefixes work in this Qodana CLI: a glob excludes nothing, and the
`inspections:` key that the current Qodana documentation shows aborts the run. A new module adds its build directory both
to `qodana.yaml` and to the policy in the same pull request. The earlier sentence "no exclusion change" stays true,
because the pin mirrors the two entries that exist.

Confirmation: the probe corpus above, the fixtures of `QodanaProfileCheckFunctionalTest` that each failed before the
pin existed, the compiler probe matrix, and the green gates of the change (the CI build command, the functional tests,
the lint tools and Qodana with zero findings on the committed result). Revisit when the detekt version or the year.minor
of the Qodana image changes: run the corpus again.

### Duplicates: the same defect in both tools (42 rules)

Verdicts: EXACT means the same defect on every probed form, D>Q means detekt reports forms that Qodana does not, and
Q>D means Qodana reports forms that detekt does not or covers more source sets. Both gates keep every row.

| detekt rule                                                                                                 | Qodana inspection                                          | Verdict | Probe evidence                                                                                                                                            |
| ----------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------- | ------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `EmptyClassBlock`                                                                                           | `RemoveEmptyClassBody`                                     | D>Q     | detekt also flags `enum class E { ; }`                                                                                                                    |
| `EmptyDefaultConstructor`                                                                                   | `RemoveEmptyPrimaryConstructor`                            | EXACT   | `class A()` and `class B constructor()` flagged by both, `private constructor()` by neither                                                               |
| `EmptyInitBlock`                                                                                            | `RedundantEmptyInitializerBlock`                           | EXACT   | empty `init` block                                                                                                                                        |
| `EmptySecondaryConstructor`                                                                                 | `RemoveEmptySecondaryConstructorBody`                      | EXACT   | empty secondary constructor body                                                                                                                          |
| `ReturnFromFinally`                                                                                         | `ReturnFromFinallyBlock`                                   | EXACT   | `return` inside `finally`                                                                                                                                 |
| `ClassNaming`                                                                                               | `ClassName`                                                | EXACT   | `lowerClass` and `Bad_Class`                                                                                                                              |
| `InvalidPackageDeclaration`                                                                                 | `PackageDirectoryMismatch`                                 | EXACT   | package that differs from the directory                                                                                                                   |
| `ObjectPropertyNaming`                                                                                      | `ObjectPropertyName`                                       | EXACT   | `_bad` in an object; detekt `TopLevelPropertyNaming` still covers top-level properties                                                                    |
| `AvoidReferentialEquality`                                                                                  | `StringReferentialEquality`                                | EXACT   | `===` on `String`; both default to `kotlin.String` only, so `Any === Any` is flagged by neither                                                           |
| `EqualsWithHashCodeExist`                                                                                   | `EqualsOrHashCode`                                         | EXACT   | `equals` without `hashCode` and the reverse                                                                                                               |
| `HasPlatformType`                                                                                           | `HasPlatformType`                                          | EXACT   | public property flagged, internal and private functions not, by both                                                                                      |
| `UnreachableCode`                                                                                           | `KotlinUnreachableCode`                                    | EXACT   | after `throw`, after `while (true)`, after `break`                                                                                                        |
| `WrongEqualsTypeParameter`                                                                                  | `KotlinCovariantEquals`                                    | EXACT   | `equals(other: A)`                                                                                                                                        |
| `MayBeConstant`                                                                                             | `MayBeConstant`                                            | EXACT   | three companion-object forms                                                                                                                              |
| `ModifierOrder`                                                                                             | `SortModifiers`                                            | EXACT   | `lateinit private`, `override final`; ktfmt does not sort modifiers, so no third gate covers this class                                                   |
| `ObjectLiteralToLambda`                                                                                     | `ObjectLiteralToLambda`                                    | EXACT   | `Runnable` and `Comparator` object literals                                                                                                               |
| `ProtectedMemberInFinalClass`                                                                               | `ProtectedInFinal`                                         | EXACT   | `protected` member of a final class                                                                                                                       |
| `UnusedVariable`                                                                                            | `UnusedVariable`                                           | EXACT   | Qodana also flags `val ignored`, which detekt exempts through `allowedNames`; the rule also keeps the `unused` alias alive for the stale-suppression gate |
| `UselessCallOnNotNull`                                                                                      | `UselessCallOnNotNull`                                     | D>Q     | detekt also flags `listOfNotNull(1)`                                                                                                                      |
| `UseArrayLiteralsInAnnotations`                                                                             | `ReplaceArrayOfWithLiteral`                                | EXACT   | `arrayOf` inside an annotation                                                                                                                            |
| `VarCouldBeVal`                                                                                             | `CanBeVal`                                                 | D>Q     | detekt also flags `private var` class properties, Qodana only locals                                                                                      |
| `RedundantSuspendModifier`                                                                                  | `RedundantSuspendModifier`                                 | EXACT   | `suspend` function without a suspending call                                                                                                              |
| `EmptyIfBlock`, `EmptyElseBlock`, `EmptyWhileBlock`, `EmptyForBlock`, `EmptyDoWhileBlock`, `EmptyWhenBlock` | `ControlFlowWithEmptyBody`                                 | Q>D     | Qodana also flags `while (x) ;` and `for (...) ;`, which detekt misses                                                                                    |
| `InvalidRange`                                                                                              | `EmptyRange`                                               | Q>D     | Qodana also flags `5.rangeTo(1)`; detekt covers `2..1`, `1 until 1`, `1 downTo 2` and `3..<3`                                                             |
| `SleepInsteadOfDelay`                                                                                       | `BlockingMethodInNonBlockingContext`                       | Q>D     | Qodana flags `Thread.sleep` in a `suspend` function without a coroutines library, and every other blocking call                                           |
| `OptionalAbstractKeyword`                                                                                   | `RedundantModalityModifier`                                | Q>D     | Qodana also reports a redundant `final` and `open`                                                                                                        |
| `SafeCast`                                                                                                  | `IfThenToSafeAccess`                                       | Q>D     | same form flagged; the Qodana inspection is the wider family                                                                                              |
| `UseIsNullOrEmpty`                                                                                          | `VerboseNullabilityAndEmptiness`                           | Q>D     | Qodana flags all six probed forms, detekt three                                                                                                           |
| `UnusedPrivateClass`, `UnusedPrivateFunction`, `UnusedPrivateProperty`, `UnusedParameter`                   | `UnusedSymbol` (alias `unused`)                            | Q>D     | Qodana also reports public, internal and open members and the `ignored` names; detekt reports private members and parameters only                         |
| `ConstructorParameterNaming`, `FunctionParameterNaming`, `VariableNaming`                                   | `PropertyName`, `PrivatePropertyName`, `LocalVariableName` | Q>D     | Qodana also flags lambda parameters, `for` variables, `catch` parameters and destructuring entries, which detekt flags in none of four forms              |
| `FunctionNaming`                                                                                            | `FunctionName`, `TestFunctionName`                         | Q>D     | equal on `Bad_Name`, `_underscore` and local functions; Qodana also covers the test source sets that detekt excludes                                      |
| `EnumNaming`                                                                                                | `EnumEntryName`                                            | Q>D     | Qodana also flags `Bad_Entry`, which the detekt pattern allows                                                                                            |

### Partial or disjoint overlaps (11 rules)

| detekt rule                                         | Qodana inspection                                      | Why the two cannot be separated                                                                                                                                  |
| --------------------------------------------------- | ------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `EmptyFunctionBlock`                                | `EmptyMethod`                                          | detekt flags empty `override` bodies, Qodana flags empty `open`, interface and abstract-class bodies; both flag final, private and top-level functions           |
| `UnnecessaryFilter`                                 | `SimplifiableCallChain`                                | the Qodana inspection is a broad family; detekt also flags `.filter { }.size`                                                                                    |
| `ExplicitItLambdaParameter`                         | `RedundantLambdaArrow`                                 | the Qodana inspection is broader; detekt also flags `{ it: Int -> }`                                                                                             |
| `PackageNaming`                                     | `PackageName`                                          | detekt is stricter: it rejects `bad_pkg` and digits in the first segment, while IntelliJ accepts underscores                                                     |
| `TopLevelPropertyNaming`                            | `ObjectPropertyName`, `ConstPropertyName`              | disjoint: detekt flags a top-level `const val Mixed_Case`, Qodana's `ConstPropertyName` only `object { const val badConst }`                                     |
| `EqualsNullCall`                                    | `ReplaceCallWithBinaryOperator`                        | disjoint: detekt flags `x.equals(null)`, Qodana flags `x.equals(y)`                                                                                              |
| `UselessPostfixExpression`                          | `AssignedValueIsNeverRead`, `KotlinConstantConditions` | Qodana reports the probe only through data flow, with different messages                                                                                         |
| `UnnecessaryNotNullOperator`, `UnnecessarySafeCall` | `KotlinDeprecation` (carries compiler diagnostics)     | the Kotlin compiler also reports both; see the compiler probe above                                                                                              |
| `UnsafeCast`                                        | none                                                   | the compiler reports "This cast can never succeed."; see the compiler probe above                                                                                |
| `UnusedUnaryOperator`                               | `UnusedUnaryOperator`, `UnusedExpression`              | Qodana reports the same site under two inspections and the compiler reports "Expression is unused."; excluding one Qodana id would not remove the Qodana finding |

### Rules that only detekt has (72 rules)

No Qodana inspection reported any probe of these rules.

| Rule set            | Rules                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| ------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| comments (6)        | `UndocumentedPublicClass`, `UndocumentedPublicFunction`, `UndocumentedPublicProperty`, `OutdatedDocumentation`, `KDocReferencesNonPublicProperty`, `EndOfSentenceFormat` (Qodana only has `KDocUnresolvedReference`, a different defect)                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| complexity (7)      | `ComplexCondition`, `CyclomaticComplexMethod`, `LargeClass`, `LongMethod`, `LongParameterList`, `NestedBlockDepth`, `TooManyFunctions`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| coroutines (2)      | `InjectDispatcher`, `SuspendFunWithFlowReturnType` (not probed: no module has kotlinx.coroutines, and the performed Qodana inspections have no twin)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| empty-blocks (4)    | `EmptyCatchBlock`, `EmptyFinallyBlock`, `EmptyKotlinFile`, `EmptyTryBlock`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |
| exceptions (10)     | `ExceptionRaisedInUnexpectedLocation`, `InstanceOfCheckForException`, `PrintStackTrace`, `RethrowCaughtException`, `SwallowedException`, `ThrowingExceptionFromFinally`, `ThrowingExceptionsWithoutMessageOrCause`, `ThrowingNewInstanceOfSameException`, `TooGenericExceptionCaught`, `TooGenericExceptionThrown`                                                                                                                                                                                                                                                                                                                                                         |
| naming (3)          | `MatchingDeclarationName`, `MemberNameEqualsClassName`, `NoNameShadowing`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| performance (4)     | `ArrayPrimitive`, `ForEachOnRange`, `SpreadOperator`, `UnnecessaryTemporaryInstantiation`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| potential-bugs (10) | `DoubleMutabilityForCollection`, `EqualsAlwaysReturnsTrueOrFalse`, `ExplicitGarbageCollectionCall`, `IgnoredReturnValue`, `ImplicitDefaultLocale`, `IteratorHasNextCallsNextMethod`, `IteratorNotThrowingNoSuchElementException`, `MapGetWithNotNullAssertionOperator`, `UnreachableCatchBlock`, `UnsafeCallOnNullableType`                                                                                                                                                                                                                                                                                                                                                |
| style (26)          | `AbstractClassCanBeConcreteClass`, `AbstractClassCanBeInterface`, `DestructuringDeclarationWithTooManyEntries`, `ExplicitItLambdaMultipleParameters`, `ForbiddenComment`, `ForbiddenVoid`, `FunctionOnlyReturningConstant`, `LoopWithTooManyJumpStatements`, `MagicNumber`, `MaxLineLength`, `NestedClassesVisibility`, `NewLineAtEndOfFile`, `RedundantHigherOrderMapUsage`, `ReturnCount`, `SerialVersionUIDInSerializableClass`, `ThrowsCount`, `UnnecessaryApply`, `UnnecessaryInheritance`, `UseAnyOrNoneInsteadOfFind`, `UseCheckNotNull`, `UseCheckOrError`, `UseOrEmpty`, `UseRequire`, `UseRequireNotNull`, `UtilityClassWithPublicConstructor`, `WildcardImport` |

### Qodana-only inspections

Of the 238 Kotlin inspections that ran, about 190 have no detekt twin. They stay as they are: the Kotlin probable-bug
inspections (`KotlinConstantConditions`, `KDocUnresolvedReference`, `VariableNeverRead`, `ThrowableNotThrown`), the
redundant-construct inspections (`UnusedImport` among them), the style inspections (`ConvertCallChainIntoSequence`,
`TrailingComma`), 15 coroutine inspections, the Java-interop, migration and deprecation checks, the JVM and UAST checks
(`UnstableApiUsage`, `removal`, `JUnitMalformedDeclaration`, the logging checks), the Gradle best-practice inspections,
`RedundantSuppression`, the EditorConfig, XML, JSON, RegExp and properties inspections, and the five Axon inspections.

### Compiler warnings in build-logic

Amendment of 2026-11-28 (author decision): build-logic now compiles with warnings as errors, the rule every module
already follows, and the four compiler-duplicate detekt rules still stay active. The amendment above that probed the four
rules named "build-logic compiles with warnings as errors" as the condition for revisiting them. This change meets the
condition, re-runs the probe and records the outcome. The compiler-duplicate paragraph of that amendment, with its
build-logic row and the statement that build-logic does not set `allWarningsAsErrors`, describes the state before this
change and is left as written.

The change is one line in `build-logic/build.gradle.kts`: a project-level `kotlin { compilerOptions {
allWarningsAsErrors.set(true) } }`, the form that `courses.kotlin-library` uses for the modules. It reaches every
compilation of build-logic: `compileKotlin` (which also compiles the bodies of the precompiled script plugins), the test
compilation and `compileFunctionalTestKotlin`. The committed sources compiled without a warning.

The probe of the earlier amendment showed that build-logic reported no diagnostic for three of the four constructs. The
observed cause, on Gradle 9.9.2 with the `kotlin-dsl` plugin 6.7.13 (`gradle-kotlin-dsl-plugins`, confirmed with
`./gradlew -p build-logic buildEnvironment`) and the Kotlin 2.4.21 compiler that Gradle bundles:

- The `kotlin-dsl` plugin sets Kotlin language version 2.2 and API version 2.2 on every build-logic compile task, the
  settings that Gradle uses for Kotlin DSL scripts. The compatibility page of the Gradle 9.9.2 user guide lists language
  version 2.2 for every bundled Kotlin from 2.2.x to 2.4.21.
- The compiler arguments of the plugin (`-java-parameters`, `-jvm-default=enable`, `-Xjsr305=strict`,
  `-Xjspecify-annotations=strict` and `-Xsam-conversions=class`) suppress no diagnostic, and the plugin sets no
  warnings-as-errors flag, so a project-level value reaches the compile tasks.
- With the language version of the compile tasks raised to 2.3 in a scratch copy, the same compiler reports the
  unnecessary `!!`, the unnecessary `?.` and the impossible cast as warnings. Raising it to 2.4 gives the same result.
  At 2.2 it reports none of the three.
- detekt analyses the same probe in build-logic and reports all three (`UnnecessaryNotNullOperator`,
  `UnnecessarySafeCall` and `UnsafeCast`).

This ADR states the observation and names no language feature behind it, because no source of the compiler was read.

The probe matrix below shows the diagnostic for one construct per file. The first four columns are the constructs of the
earlier probe. The last column is the continuation form that `UnusedUnaryOperator` documents: `val x = 1 + 2`, then
`+ 3 + 4` on the next line. The compiler reads that line as a binary call, not as an unused expression. The evidence logs
are kept outside the repository, like those of the earlier amendment.

| Compilation                                                     | `!!` on a non-null value | `?.` on a non-null value | impossible cast | unused unary `+2` | continuation `+ 3 + 4` |
| --------------------------------------------------------------- | ------------------------ | ------------------------ | --------------- | ----------------- | ---------------------- |
| build-logic `compileKotlin`, language 2.2, without the flag     | no diagnostic            | no diagnostic            | no diagnostic   | warning           | not probed             |
| build-logic `compileKotlin`, language 2.2, with the flag        | no diagnostic            | no diagnostic            | no diagnostic   | error             | no diagnostic          |
| build-logic precompiled script plugin, 2.2, with the flag       | not probed               | not probed               | not probed      | error             | not probed             |
| build-logic `compileTestKotlin`, 2.2, with the flag             | not probed               | not probed               | not probed      | error             | not probed             |
| build-logic `compileFunctionalTestKotlin`, 2.2, with the flag   | not probed               | not probed               | not probed      | error             | not probed             |
| build-logic `compileKotlin`, language 2.3, API 2.2 (scratch)    | warning                  | warning                  | warning         | warning           | not probed             |
| build-logic `compileKotlin`, language and API 2.4 (scratch)     | warning                  | warning                  | warning         | warning           | not probed             |
| `:contracts-kernel:compileKotlin` (language 2.4, with the flag) | error                    | error                    | error           | error             | no diagnostic          |
| detekt, `detektMain` of build-logic                             | reported                 | reported                 | reported        | reported          | reported               |

In the precompiled script plugin row the unused `+2` stood at the top level of the script and inside a function, and the
compiler failed on both. The test and `functionalTest` rows used a function with the unused `+2`. The two scratch rows
without the flag were built with a task-level override in a copy of the unchanged base commit. The detekt row names the
rules `UnnecessaryNotNullOperator`, `UnnecessarySafeCall`, `UnsafeCast` and `UnusedUnaryOperator`, one per construct, and
`UnusedUnaryOperator` for the continuation form.

Rejected alternative: raising the language version, and with it the API version, on the build-logic compile tasks. It
works today. In a scratch copy build-logic compiled cleanly at 2.4, and a root build script called a public object of
build-logic and ran (`./gradlew help`). It is rejected because it departs from the configuration of the `kotlin-dsl`
plugin, which compiles build logic with the same settings as the Kotlin DSL scripts that apply it, and because the
author's rule for this change is to prefer the supported path and record the limit. It would also make build-logic the
one place where the compiler version and the Kotlin DSL script version differ, with no documented guarantee from Gradle
that the override stays safe.

Per-rule outcome, by the rule that a detekt rule is switched off only if every compilation that detekt analyses fails on
what the rule reports. All four stay active and `config/detekt/detekt.yml` is unchanged.

- `UnnecessaryNotNullOperator`, `UnnecessarySafeCall` and `UnsafeCast` stay. The build-logic compilations report nothing
  for them at language version 2.2, while detekt reports them there, so detekt remains the only gate in build-logic. The
  shared rule file serves build-logic and the modules, so a rule switched off for the modules would be off in build-logic
  too.
- `UnusedUnaryOperator` stays. Every compilation now fails on a standalone `+2`, but the continuation form compiles
  without a diagnostic in build-logic and in a module, and detekt reports it.

The reach of that gate in build-logic has two limits, both in detekt 2.0.0-alpha.6 (found on 2026-11-28). detekt
type-checks without the SAM-with-receiver compiler plugin of `kotlin-dsl`, so the hand-written `.kt` sources pass an
anonymous function with an explicit receiver where a Gradle `Action` takes a lambda, and the rules see its body
([UP-0016](../upstream/0016-detekt-compiler-plugins.md)). detekt also has no Gradle script definition, so in the
precompiled script plugins it misses code that goes through the implicit `Project` receiver, a Gradle default import or
a generated accessor ([UP-0017](../upstream/0017-detekt-precompiled-script-plugins.md)). `docs/tooling.md` shows how to
list the remaining compiler errors.

Revisit when a Gradle upgrade raises the language version of the `kotlin-dsl` plugin to 2.3 or later (read the
compatibility page in the Renovate pull request) or when the detekt version changes, and re-run the probe then. Once
build-logic fails on the first three constructs, those rules qualify for removal, while `UnusedUnaryOperator` stays as
long as the continuation form compiles silently.

Confirmation: the probe logs outside the repository (`~/.cache/axon5-dcb-courses/ol9-evidence/`), the scratch copy of
the committed change in which each of the four compilations failed on an unused expression, and the green gates of the
change (the CI build command, `:build-logic:functionalTest`, the lint tools and Qodana with zero findings on the
committed result).

### Gradle version freshness

Amendment of 2026-12-02 (author decision): Renovate alone keeps the Gradle wrapper current, and the committed profile
switches the `LatestMinorVersion` inspection off.

The problem. `LatestMinorVersion` belongs to the plugin `com.intellij.gradle`, category `Gradle/Best practices`, with IDE
level `WARNING` and Qodana severity High. It reports when a newer minor Gradle version is available in the
`distributionUrl` property of `gradle-wrapper.properties`, or when a Gradle task is triggered. With `failThreshold: 0`,
no baseline and no suppression, every pull request failed from the day of a Gradle release until the wrapper moved,
while Renovate proposes the update only after its seven-day cooldown (CICD-04). Gradle 9.9.3, released on 2026-11-27,
did exactly that: PR #41 failed, and the wrapper moved on 2026-12-01 as a one-off cooldown exception (quick task
261201-s93, PR #42). The inspection duplicates Renovate's job with a zero-day threshold, and an external release breaks
unrelated pull requests.

Options considered:

- Keep the inspection and adopt every Gradle release inside its cooldown as an author exception. Rejected: every release
  turns every pull request red until someone acts, and each time the cooldown that protects the supply chain is
  bypassed.
- A Renovate rule with no cooldown for the wrapper. Rejected: it drops the cooldown for the tool that runs every build,
  and pull requests still fail between the release and the merge.
- An exclude of `gradle/wrapper` in `qodana.yaml`. Rejected: the IDE that imports the profile would still report it, so
  the gate and the IDE would disagree, which is a decision driver of this ADR. The exclude list also holds paths whose
  findings are expected, not a check that another tool owns.
- A baseline or a suppression. Rejected: D-27 forbids both.
- Chosen: switch the inspection off in the committed profile.

The outcome and the guard. `checkQodanaProfile` gains a `disabledTools` input. The policy in
`courses.governance.gradle.kts` names `LatestMinorVersion` as the only switched-off tool, with level `WARNING`.
Re-enabling it, enabling it by default or removing its element fails `check`, and so does switching off any other tool
(the existing `UnusedSymbol` fixture). The three new functional tests cover the first three cases. `qodana.yaml` and its
exclude list are unchanged. No suppression or baseline exists, and `checkStaleSuppressions` is unaffected, because it
checks detekt ids only. The other 14 Gradle inspections that `Default` enables stay on: `AvoidApplyPluginMethod`,
`AvoidDependencyNamedArgumentsNotation`, `AvoidDuplicateDependencies`, `AvoidDuplicateRepositories`,
`BintrayPublishingPlugin`, `ConfigurationAvoidance`, `DependencyNotationArgument`, `DeprecatedConfigurations`,
`ForeignDelegate`, `IncorrectPluginDslStructure`, `JCenterRepository`, `MultipleRepositoryUrls`,
`RedundantKotlinStdLibDependency` and `TaskMissingDescription`. `AvoidRepositoriesInBuildGradle` stays off as in
`Default`.

Consequences:

- Good, because a Gradle release no longer turns unrelated pull requests red.
- Good, because Renovate is the one owner of version freshness, with the same cooldown for every dependency.
- Good, because the IDE and the gate still agree.
- Bad, because an IDE with the imported profile no longer hints at a newer Gradle.
- Bad, because the wrapper can lag a new release by the cooldown plus the time until the manual Renovate pull request
  (label `deps:gradle`) is merged.
- Bad, because a Gradle security release waits out the cooldown unless the author adopts it as an exception.

Confirmation: `checkQodanaProfile` and its functional tests, among them the three new fixtures. The Qodana run on the
committed result reports 0 problems, its effective profile has no enabled `LatestMinorVersion` and still enables the 14
Gradle inspections, and its set of enabled classes equals the run before the change minus that one inspection. The local
Renovate lookup of 2026-12-01 (quick task 261201-s93) listed the then-pending 9.9.3 update for the `gradle-wrapper`
manager, which shows that Renovate tracks the wrapper.

Revisit:

- when Renovate stops tracking the wrapper or the cooldown changes;
- when the year.minor of the Qodana image changes: check that the inspection id still exists, because an element that no
  longer matches switches nothing off and a renamed inspection would report again, visibly.

### Pinned Claude Code settings schema

Amendment of 2026-12-06 (author decision): `JsonSchemaCompliance` validates `.claude/settings.json` against a vendored,
checksum-pinned copy of the SchemaStore schema, and no remote schema is read for that file.

The problem. The `$schema` of `.claude/settings.json` was the unpinned SchemaStore URL
`https://json.schemastore.org/claude-code-settings.json`. On 2026-11-30, CI run 46366645538 on `main` failed with eight
`JsonSchemaCompliance` problems on the two governance hooks, while the file and the image digest were unchanged.
SchemaStore had added `onFailure` to command hooks on 2026-11-28 (commit 95063e32), so the schema that the URL served
evidently still lacked the field. With `failThreshold: 0`, every Claude Code field that ships before SchemaStore catches
up breaks the gate again, and the failure comes from a document that this repository does not control.

Options considered:

- A vendored copy of the schema, checked against a pinned checksum. Chosen.
- Excluding `JsonSchemaCompliance` for the file. Rejected: the gate and the IDE would lose the validation of a file that
  carries the governance hooks, and an exclusion hides a check that has no other owner.
- Accepting a re-run as a known flake. Rejected: a required gate would depend on an external document that changes
  without notice.

The outcome and the guard:

- The copy is `config/json-schemas/claude-code-settings.json`, byte for byte the SchemaStore file at commit
  `5e3e9063eb6dc7aec2bbe2cbbf851533610af7b7`, which is older than the seven-day cooldown that Renovate applies. Its pin
  `config/json-schemas/claude-code-settings.properties` records the source URL with the full commit and the SHA-256.
- The `$schema` of `.claude/settings.json` is the relative path `../config/json-schemas/claude-code-settings.json`.
  IntelliJ IDEA 2026.3 ranks a user mapping first, then the `$schema` property, then the built-in providers, and resolves
  a `$schema` that is not an absolute URL against the file. The IDE therefore needs no configuration, and the Qodana
  image uses the same mechanism as the IDE. Two runs of the committed result proved it (see the confirmation).
- Claude Code declares `$schema` in its settings reader as an optional string, with the same factory as `apiKeyHelper`,
  and the binary of the tested release 2.1.337 contains no reference to the schema URL. So it accepts the relative value
  and never writes the URL back. A settings file that Claude Code rejects would switch off the governance hooks and ask
  rules, which is why the evidence was collected before the change.
- `scripts/qodana.sh` refuses to start Docker when the copy's SHA-256 differs from the pin, when the pin's source is not a
  SchemaStore raw URL at a full commit, when the copy or the pin is a symbolic link, when a pin key is missing or
  repeated, or when `.claude/settings.json` names any other `$schema`. `scripts/test-qodana.sh` proves each refusal and
  the intact case without Docker or the network.
- Spotless, editorconfig-checker and typos skip exactly that one file, and a functional test proves that Spotless leaves
  the copy unchanged while a sibling JSON file is still formatted. REUSE resolves the copy to Apache-2.0 with the
  SchemaStore copyright, and `NOTICE` carries the attribution that section 4(d) of that licence asks for.
- `config/json-schemas/**` is a governed path with exactly one ask rule, so a change to the copy needs the
  `governance-approved` label.
- No Renovate manager tracks the copy. The `git-refs` data source follows the head of a branch, so it would propose every
  SchemaStore commit, no data source follows the last commit that touched one file, and re-copying a file needs
  post-upgrade commands that the repository does not use. The update procedure in `docs/tooling.md` (Qodana) replaces a
  manager.

Consequences:

- Good, because the gate is deterministic: it validates against the same bytes on every run.
- Good, because the IDE and the gate agree, with no mapping to set up.
- Good, because drift is visible and governed: a changed copy fails the launcher before Docker starts.
- Bad, because the copy lags new Claude Code settings until someone updates it. Until then the gate reports a field that
  Claude Code accepts, and the fix is the update procedure, never an exclusion.
- Bad, because updates are manual.

Confirmation: two runs of `scripts/qodana.sh` on exports of the commit that introduced the copy (`f4bd16b`). In run A,
the copy lacked `onFailure` in the command-hook branch. The run exited with 255 and reported eight problems, all
`JsonSchemaCompliance` in `.claude/settings.json`, which is the 2026-11-30 failure reproduced. The remote schema has the
field, so only the copy can produce those findings. In run B, the copy allowed an extra hook property that the remote
schema forbids, and the settings file used it. The run exited with 0 and reported no problem, and its effective profile
enables `JsonSchemaCompliance`, so the remote schema was not applied. The shell test, the functional test and the Qodana
run on the final committed result of this change (0 problems) complete the confirmation.

Revisit:

- when Claude Code publishes its own schema or SchemaStore versions the file;
- when the year.minor of the Qodana image changes: repeat the run A and run B check, because the precedence of the schema
  sources could change;
- when Renovate gains a data source that follows one file of a repository;
- when Claude Code's `$schema` becomes stricter than an optional string.

### detekt 2.0.0-alpha.7

Amendment of 2026-12-07 (author decision of 2026-12-07): detekt moves from 2.0.0-alpha.6 to 2.0.0-alpha.7, the config
activates seven more rules, the code is fixed instead of the new default rules being loosened, and the overlap corpus of
the 2026-11-28 amendment is re-run, as that amendment requires on a detekt version change.

The trigger. Renovate pull request #86 changed only the catalog version and failed CI. alpha.7 renamed the property
`classpath` of the detekt task to `libraries` (detekt pull request 9872) and deprecated the old name, so build-logic,
which compiles with warnings as errors, failed to compile and detekt never ran there. The stale-suppression task now
sets `libraries`, and no other detekt task property used in build-logic is deprecated. This amendment replaces the
Renovate pull request. The active rule count rises from 125 to 142: 129 detekt defaults (alpha.6 had 119), the six
`comments` rules that the config activates, and the seven rules of decision CD-3. Every type-resolved detekt task passes
in every module and in build-logic.

Decisions of the author:

- CD-1, `StringShouldBeRawString` stays active with its defaults (`maxEscapedCharacterCount: 2`, empty
  `ignoredCharacters`). The rule is newly active by default and reported 203 findings (20 in `main` source sets, 183 in
  test source sets). All of them are fixed in code by converting the literals to raw strings with the same runtime
  value, which follows the Kotlin coding conventions for regexes and multi-line text. Rejected: switching the rule off,
  raising `maxEscapedCharacterCount`, listing characters in `ignoredCharacters`, a baseline and a suppression, because
  each one weakens a default that the project otherwise follows, and the project allows no baseline and no suppression.
  Two regexes hold three consecutive quotes, which a raw string cannot, so they write the quote run as `"{3}`. The test
  helpers that built multi-line text through `+` chains now use `listOf(...).joinToString` or one raw string, because
  `trimIndent()` runs after interpolation and drops only a blank first and last line.
- CD-2a, `maxDestructuringEntries` follows detekt's new default of 5, with no config change. Reason: 3 was the old
  default that the project inherited, not a project decision, and the project follows detekt's defaults unless it
  deviates on purpose. The probe of `DestructuringDeclarationWithTooManyEntries` has four entries and no longer
  reproduces, so the corpus uses six entries now, and the rule reports there.
- CD-3, seven rules are activated with detekt's defaults, each with a comment in `config/detekt/detekt.yml` that states
  why. Each reported nothing on the code base and fires on its probe, so activating them costs no code change today.
  - `AvoidDollarLiteralInterpolation`, `CollapseAnnotationUseSiteTargets`, `UnnecessaryChainedSafeCall` and
    `UnnecessaryCompanionObjectAccess` under `style`, `UnnecessarySubjectlessWhen` under `performance`, and
    `EqualsWithHashCodeUseSameFields` and `IgnoredJavaDefaultMethod` under a new `potential-bugs` section.
  - The probe of `CollapseAnnotationUseSiteTargets` is reported in `:contracts-kernel`. The same construct in
    build-logic, which compiles at language version 2.2, produced no finding of the rule, as expected.
  - Three new rules stay inactive. `ForbiddenSuperclass` has an empty default list, so it does nothing, and no decision
    names a forbidden superclass; with a probe list of `Thread`, `TimerTask` and `Error` it also reported 0.
    `MissingStackTraceRecoverable` reports two findings, `FrontMatter.Failure` in build-logic and
    `CommandOverloadedException`, both noise: a parse error with a message, and fields that come from Axon's
    `HandlerExecutionException`. No production code uses coroutines, and the standard-library API behind the rule is
    experimental with an opt-in requirement at level ERROR, so it is revisited with the coroutine-based BFF.
    `OneTopLevelClassOrObjectPerFile` reports 34 findings that contradict ADR-0026 (one `<Command>Slice.kt` per slice),
    `.planning/codebase/CONVENTIONS.md` (a command, its sealed result and its rejection table share one file) and the
    Konsist `CommandContractArchitectureTest`.
- CD-4, no other rule is deactivated or loosened, and no suppression, baseline or exclude is added. `config/detekt/**`
  changes only by the seven added entries.

The corpus. The 2026-11-28 corpus grew by 18 files: 17 probes, one for each of the ten rules that alpha.7 activates by
default and for the seven rules of CD-3, plus a support file that declares the `androidx.annotation.CallSuper`
annotation. It ran on an export of the code commit through detekt 2.0.0-alpha.7 with `config/detekt/detekt.yml` and
through the Qodana image 2026.3, one Qodana run and two detekt runs; the second detekt run only checked the adjusted
probe of CD-2a. Every probe reproduced its detekt rule (positive control), except the one adjusted for CD-2a and the
support file, which carries no rule. The `StringShouldBeRawString` probe has two literals with exactly two escapes that
the rule must not report, and it reports only the literal with four. Verdicts, with the legend of the 2026-11-28
amendment:

| detekt rule                             | Qodana inspection                                           | Verdict     | Probe evidence                                                                                                                                  |
| --------------------------------------- | ----------------------------------------------------------- | ----------- | ----------------------------------------------------------------------------------------------------------------------------------------------- |
| `ObjectExtendsThrowable`                | `ObjectInheritsException`                                   | EXACT       | both `object` declarations flagged by both, and `JavaIoSerializableObjectMustHaveReadResolve` flags them for another reason                     |
| `ExplicitCollectionElementAccessMethod` | `ReplaceGetOrSet`, `ReplacePutWithAssignment`               | EXACT       | `get`, `put` and `set` on a map and a list, all four lines flagged by both                                                                      |
| `RedundantConstructorKeyword`           | `RedundantConstructorKeyword`                               | EXACT       | `constructor` without modifiers, flagged by both, `private constructor` by neither                                                              |
| `UnnecessaryBracesAroundTrailingLambda` | `MoveLambdaOutsideParentheses`                              | EXACT       | both call forms                                                                                                                                 |
| `UnusedImport`                          | `KotlinUnusedImport`                                        | EXACT       | the unused import flagged by both, the used one by neither                                                                                      |
| `AvoidDollarLiteralInterpolation`       | `CanConvertToMultiDollarString`, `CanUnescapeDollarLiteral` | EXACT       | `"${'$'}HOME"` and `$$"price $${'$'}5"` flagged by both, each Qodana inspection covering one form; `RedundantInterpolationPrefix` stayed silent |
| `CharArrayToStringCall`                 | `KotlinArrayToString`                                       | Q>D         | `CharArray.toString()` flagged by both; Qodana also flags an array passed to `println`, which detekt does not                                   |
| `UnnecessaryCompanionObjectAccess`      | `RedundantCompanionReference`                               | Q>D         | Qodana flags all three forms, bare `Companion.`, `Owner.Companion.` and a constant access, detekt only `Owner.Companion.`                       |
| `UnnecessarySubjectlessWhen`            | `IntroduceWhenSubject`                                      | Q>D         | both flag the `is` chain, Qodana also flags the `==` chain over a nullable value                                                                |
| `ErrorUsageWithThrowable`               | none                                                        | detekt-only | `error(e)` with an exception: no Qodana finding                                                                                                 |
| `MissingSuperCall`                      | none                                                        | detekt-only | override of a `@CallSuper` function without a `super` call: no Qodana finding                                                                   |
| `StringShouldBeRawString`               | none                                                        | detekt-only | only `MayBeConstant`, which reports the constant, not the escapes                                                                               |
| `UseEmptyCounterpart`                   | none                                                        | detekt-only | `listOf<Int>()` and four more forms: only `KotlinArrayToString` on the `arrayOf` line, a different defect                                       |
| `CollapseAnnotationUseSiteTargets`      | none                                                        | detekt-only | four explicit use-site targets: no Qodana finding                                                                                               |
| `EqualsWithHashCodeUseSameFields`       | none                                                        | detekt-only | `equals` over `a` and `hashCode` over `b`: `EqualsOrHashCode` stayed silent                                                                     |
| `IgnoredJavaDefaultMethod`              | none                                                        | detekt-only | `Comparator<String> by delegate`: `JavaDefaultMethodsNotOverriddenByDelegation` stayed silent                                                   |
| `UnnecessaryChainedSafeCall`            | none                                                        | detekt-only | `?.trim()?.length!!`, `requireNotNull(...)` and `checkNotNull(...)`: no Qodana finding                                                          |

The totals are now 51 duplicates (42 and nine new ones), 11 partial or disjoint overlaps, and 80 detekt-only rules (72
and eight new ones), which add up to the 142 active rules. Where the corpus differs from the expectation of the plan,
the observed verdict stands:

- `EqualsWithHashCodeUseSameFields` was expected to overlap in part with `EqualsOrHashCode`. The inspection only checks
  that both methods exist, so on a class that has both it reports nothing, and the rule is detekt-only on the probe.
  The partial overlap would need a probe of a class with one method, which `EqualsWithHashCodeExist` and
  `EqualsOrHashCode` already cover.
- `IgnoredJavaDefaultMethod` was expected to have the twin `JavaDefaultMethodsNotOverriddenByDelegation`. The
  inspection is enabled in the effective profile and ran, but reported nothing on a delegation to a `Comparator`. No
  other probe form was tried, so the twin is not shown, and the rule counts as detekt-only. The default of the
  inspection on the Kotlin JVM-default mode was not investigated.
- `AvoidDollarLiteralInterpolation` was expected to meet three Qodana inspections. Two fired, on one form each, and
  `RedundantInterpolationPrefix` did not fire on the multi-dollar probe.
- The twin of `UnnecessaryCompanionObjectAccess` is `RedundantCompanionReference`, as expected, and Qodana's
  `RemoveRedundantQualifierName` and `SameReturnValue` also reported the probe. They report other aspects of the same
  lines and are not twins.

By the policy of 2026-11-28, overlapping rules stay in both gates. Three of the four expected Qodana twin pairs show in
the corpus: `UnnecessaryCompanionObjectAccess` with `RedundantCompanionReference`, `UnnecessarySubjectlessWhen` with
`IntroduceWhenSubject`, and `AvoidDollarLiteralInterpolation` with `CanUnescapeDollarLiteral` and
`CanConvertToMultiDollarString`. The fourth, `IgnoredJavaDefaultMethod` with
`JavaDefaultMethodsNotOverriddenByDelegation`, did not fire, and the partial overlap of
`EqualsWithHashCodeUseSameFields` with `EqualsOrHashCode` is not shown either. Both stay in both gates, because their
Qodana twins are active and may report other forms. The detekt rule `UnusedImport` now has the Qodana twin `KotlinUnusedImport`
that the paragraph "Qodana-only inspections" lists, and it stays in both gates as well. No Qodana exclude is added and no
detekt rule is switched off for overlap.

Retained rules. No verdict of a retained rule changed, and none of the Qodana inspections that the tables cite changed
its findings on the 96 probes that both corpora share. Four observations belong to the record:

- The `DestructuringDeclarationWithTooManyEntries` probe was adjusted, as CD-2a says, and Qodana was not run on the
  adjusted form. The rule is detekt-only, and Qodana reported nothing on the four-entry form of both corpora.
- `UnusedParameter` now also reports an unused constructor parameter (`class C(a: Int)`), which alpha.6 reported as
  `UnusedPrivateProperty`. The Q>D verdict of the `UnusedPrivate*`, `UnusedParameter` row holds, because Qodana's
  `UnusedSymbol` still reports that form and more.
- The default-active `RedundantConstructorKeyword` also reports the `class B constructor()` form of the
  `EmptyDefaultConstructor` probe, next to `EmptyDefaultConstructor`. The EXACT verdict of that row holds.
- The `Annotator` and `UnusedSymbol` findings of eight shared probes differ in the report of an unused first
  declaration of the file (for example the class of the `EqualsWithHashCodeExist` probe). The cited rows concern
  private members and parameters, which are unchanged, and the cause was not investigated.

Rule-set moves. alpha.7 adds the rule set `standard-library` to its default config and moves 33 rules into it, among
them 17 that the tables above name under their alpha.6 rule set, and two of the ten newly default-active rules
(`CharArrayToStringCall` and `UseEmptyCounterpart`). The tables keep the alpha.6 names as history. This list maps them:

- performance: `ArrayPrimitive` and `ForEachOnRange`.
- potential-bugs: `DoubleMutabilityForCollection`, `IteratorHasNextCallsNextMethod`,
  `IteratorNotThrowingNoSuchElementException` and `MapGetWithNotNullAssertionOperator`.
- style: `RedundantHigherOrderMapUsage`, `UnnecessaryApply`, `UnnecessaryFilter`, `UseAnyOrNoneInsteadOfFind`,
  `UseCheckNotNull`, `UseCheckOrError`, `UseIsNullOrEmpty`, `UseOrEmpty`, `UseRequire`, `UseRequireNotNull` and
  `UselessCallOnNotNull`.

Of the 16 other moved rules, 14 (for example `UnnecessaryLet` and `UseLet`) are inactive in detekt's defaults and in
this project. A move changes the section of a rule in the config, not its id, so `config/detekt/detekt.yml` needs no
change for it. The catalogue parser of `checkStaleSuppressions` reads rule ids from every top-level key of
`default-detekt-config.yml` except `config` and `console-reports`, so it also reads `standard-library`, whose name
contains a hyphen. The report-processor key of alpha.6 is gone.

The guards. alpha.7 still has no unused-suppression rule, so `checkStaleSuppressions` stays, and it passes on the alpha.7
catalogue. `BuildLogicDetektSuppressionArchitectureTest` is unchanged. UP-0016 and UP-0017 were re-verified with their
own removal procedures and both reproduce (`isDirectory` unresolved in a `visit` lambda, and 597 compiler errors in the
eight precompiled script plugins), so the limits that the earlier amendments state for build-logic still hold: detekt
there analyses the precompiled script plugins only in part, and it applies no compiler plugin to `Action` lambdas.

Evidence. The corpus, its scripts, the parsed results and the alpha.7 default config are kept outside the repository, in
`~/.cache/axon5-dcb-courses/d05-evidence/`. The previous evidence stays in `~/.cache/axon5-dcb-courses/m4x-evidence/`.
The revisit condition of the 2026-11-28 amendment still holds: run the corpus again when the detekt version or the
year.minor of the Qodana image changes.

Confirmation: the corpus above, the green detekt tasks of every module and of build-logic on the final commit, the
build-logic TestKit suite, both architecture suites, the module test suites, the coverage rules, the licence check, every
step of the CI lint job and Qodana with zero problems on the final commit.
