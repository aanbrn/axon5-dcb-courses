---
status: "accepted"
date: "2026-11-26"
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
profile"; the launcher passes no profile flag, which would override it). It is IntelliJ's `Default` plus two deviations,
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
checksum and a different plugin id) and `bash scripts/governance/test-check-pr.sh` pin the behaviour. Plan 03-25 confirms
the gate at the end of Phase 3 and amends this ADR if it changes.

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
