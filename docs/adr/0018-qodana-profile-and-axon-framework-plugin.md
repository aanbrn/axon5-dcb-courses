---
status: "accepted"
date: "2026-12-26"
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
pinned by `checkQodanaConfiguration`:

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
policy of `checkQodanaConfiguration`, rather than by rewriting test code around the missing plugin.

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
  `.github/labels.yml`; its body note tells a person to ask Claude Code, and the update-dependencies skill holds the
  checksum steps. The pin never takes the `renovate[bot]` governance exemption, so a bump needs the
  `governance-approved` label (three cases in `test-check-pr.sh`).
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
not load brings the Axon findings back and fails the gate. `checkQodanaConfiguration` therefore rejects any Axon name in
the entry-point list.

### `RejectionCode` is not a value class

Even with `PRIVATE`, the two `Rejected(code)` constructors stayed reported. A probe with the same shape but an `Int`
parameter was not reported, so the cause is the parameter type: Kotlin compiles every constructor that takes a value
class to a private constructor with a mangled signature, and Qodana's reference graph sees that as a private method.
No `highestModifier` value can tell it from a private method that is meant to be reported. The author decided that
`RejectionCode` becomes a regular immutable class (equality by value, `toString()` returns the value, the same format rule
and JSON form), which keeps the shared result shape of D-17 and the public API.

### The guard and the IDE

`checkQodanaConfiguration` (part of `check`) parses the profile and the entry-point list with an XXE-hardened DOM parser
and fails on any other tool, attribute, option, entry point or wildcard, with a DOCTYPE, or with a missing file. It also
checks the `exclude` list of `qodana.yaml` (amendment of 2026-11-28). The policy is written in the governed
`courses.governance.gradle.kts`. To use the profile in IntelliJ IDEA without committing `.idea/`, import it
(Settings | Editor | Inspections | Import Profile...) and select `courses`; the IDE needs no entry-point configuration
because its bundled Spring plugin and the Axon Framework plugin already apply.

**IDE parity.** The year.minor of the image tag in `qodana.yaml` is the IntelliJ IDEA release used for development, and
the IDE runs the Axon Framework plugin at the version of `.qodana/axon-plugin.properties` with the committed profile
imported. The reason is the decision driver that the gate and the IDE agree: an image older than the IDE misses
inspections that the IDE runs, and the 2026.2 image lacked one in the evaluation behind the Key Decision of 2026-11-22.
When Renovate proposes a new year.minor, the IDE moves to it in the same pull request. A digest-only update needs no
change of the IDE. The rule spans `qodana.yaml`, the plugin pin and the developer's IDE, so no one config comment can
own it.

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

`scripts/qodana.sh` exits 0 with zero results on the final commit (53 modules, plugin loaded).
`checkQodanaConfiguration` and its functional tests, the probes (a lookalike `Bean`, an unannotated unused function, a
private same-value parameter, a bad checksum and a different plugin id) and `bash scripts/governance/test-check-pr.sh`
pin the behaviour.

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
- On 2026-12-16 the detekt decisions that the amendments of 2026-11-28 and 2026-12-07 had added to this ADR moved to
  [ADR-0035](0035-detekt-rule-set-and-stale-suppression-gate.md): the stale-suppression gate, the overlap with Qodana
  with its probe corpus, the compiler warnings in build-logic, and the rule set of detekt 2.0.0-alpha.7. They change
  when detekt changes, not when Qodana changes, which rule 1 of
  [ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md) keeps apart. A change of the year.minor of the
  image also re-runs the probe corpus of ADR-0035.
- Updated on 2026-12-17 (quick task 261217-kf1): no decision changed. The IDE parity rule, which only the tooling page,
  `qodana.yaml` and `renovate.json5` stated, is now written in the section The guard and the IDE, and they cite it
  (ADR-0029, rule 2).
- Updated on 2026-12-19 (quick task 261219-p71): no decision changed. The checksum steps of a plugin update moved from
  the Renovate note into the update-dependencies skill, and the note now tells a person to ask Claude Code (ADR-0048).
- Updated on 2026-12-19 (quick task 261219-p72): no decision changed. The update procedure of the settings schema moved
  from the tooling page into the update-dependencies skill (ADR-0048), and the page keeps a start line for people.
- Updated on 2026-12-26 (quick task 261226-isz): what the gate analyses did not change. The build directories of the
  modules were written in `qodana.yaml` and again in the policy, so the check compared two copies with each other and
  missed a module that neither named. The policy now takes them from the projects that `settings.gradle.kts` includes
  and from the included builds, and `qodana.yaml` holds the one list (ADR-0029). The check reads three files, so its
  name changed from the profile to the configuration: `checkQodanaConfiguration`.

Amendment of 2026-11-28 (author decision): the `exclude` list of `qodana.yaml` is now pinned like the profile and the
entry-point list: `checkQodanaConfiguration` compares it with the policy in `courses.governance.gradle.kts` and fails on
an added, removed or duplicated name, an added or removed path, a name without paths (which excludes the inspection for
the whole project), a glob and any YAML form outside the fixed shape. Only directory prefixes work in this Qodana CLI: a
glob excludes nothing, and the `inspections:` key that the current Qodana documentation shows aborts the run. The
directories of the build output are written in `qodana.yaml` only (update of 2026-12-26). The earlier sentence
"no exclusion change" stays true, because the pin mirrors the two entries that exist.

Confirmation: the fixtures of `QodanaConfigurationCheckFunctionalTest` that each failed before the pin existed, and the
green gates of the change (the CI build command, the functional tests, the lint tools and Qodana with zero findings on
the committed result).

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

The outcome and the guard. `checkQodanaConfiguration` gains a `disabledTools` input. The policy in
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

Confirmation: `checkQodanaConfiguration` and its functional tests, among them the three new fixtures. The Qodana run on
the committed result reports 0 problems, its effective profile has no enabled `LatestMinorVersion` and still enables the
14 Gradle inspections, and its set of enabled classes equals the run before the change minus that one inspection. The
local Renovate lookup of 2026-12-01 (quick task 261201-s93) listed the then-pending 9.9.3 update for the
`gradle-wrapper` manager, which shows that Renovate tracks the wrapper.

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
  post-upgrade commands that the repository does not use. The update procedure of the update-dependencies skill replaces
  a manager.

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

### Bounded image pull

Amendment of 2026-12-19, at the author's request (quick task 261219-bpa): `scripts/qodana.sh` pulls the pinned image
itself, with a time limit for each attempt and one retry, and the analysis never starts a pull of its own.

The problem. `docker run` pulled the missing image on its own, and nothing bounded that pull short of the 60-minute
timeout of the `qodana` job. On 2026-12-19, attempt 1 of the Qodana job of run 50421535917 (pull request 209) spent its
`Run Qodana` step, 00:55:55 to 01:12:37 UTC, mostly in that pull and was cancelled after about 17 minutes. The rerun
pulled the same digest in 17 seconds, and run 50415107867 on `main` had pulled it in 18 seconds, 50 minutes before. A
stalled download is a fault of the registry that a second try removes, yet it cost the author most of an hour, and a
lasting stall would have ended as the job timeout, with no message that says what happened.

Options considered:

- A step of the `qodana` job that pulls first, in a tested script. Rejected: it reads the `linter:` value a second time,
  and that value comes from pull request content, which the launcher already validates before Docker starts. Local runs,
  the post-merge gate of the GSD workflow among them, would also keep the unbounded pull.
- Rerunning the whole step on failure. Rejected: a stall is no failure exit, and a rerun repeats the analysis, which is
  why the `qodana` job already takes no step retry.
- A shorter timeout of the job. Rejected: it turns a stall into a failure and never into a retry.
- Relying on the download retries of Docker. Rejected: they did not end the stall of the incident.
- The launcher pulls the image before the analysis. Chosen. The pull belongs to the launcher that local runs share, so
  this ADR owns it, while ADR-0016 decides the Gradle downloads of the CI jobs.

The outcome and the guard:

- The launcher pulls only when the engine does not hold the image, so a local run with the image works offline and sends
  no registry request, as the implicit pull of `docker run` did. A GitHub runner starts with no images, so CI always
  pulls.
- Each attempt runs `timeout --foreground <seconds> docker pull <reference>`. GNU `timeout` on the runner and the
  `timeout` of macOS take the same option and end with status 124 when the limit ends the command. `--foreground` signals
  the command directly and keeps it in the process group of the terminal, so Ctrl-C still reaches the pull, and the
  launcher starts no background process that could outlive it. A host without `timeout` is refused next to the check for
  Docker.
- The default limit is 300 seconds for one attempt, and `QODANA_PULL_TIMEOUT_SECONDS` sets another one. Basis: the
  healthy pulls took 17 and 18 seconds on a runner, the compressed layers of the pinned digest total 1,006,203,610 bytes
  for linux/amd64 and 1,002,128,112 for linux/arm64, and the image is 2,795,465,617 bytes on disk. So 300 seconds is
  more than 15 times a healthy runner pull, and the download alone fits it at about 27 Mbit/s (8 x 1,006,203,610 bits in
  300 seconds). A slower connection raises the variable, which the failure message names.
- A failed or timed-out attempt is followed at once by a second one, never by a third. A malformed or zero variable ends
  the launcher with status 2 before any work, and a message that names the variable and not its value. When both attempts
  fail, the launcher ends with status 1 and a message that names the reference and says that two attempts failed.
- The analysis runs with `--pull never`, so the bounded pull is the only pull.
- A successful pull prints one line with the elapsed seconds, so a CI log shows the pull time at a glance. A run whose
  image is present prints nothing about it.
- The reference comes from `qodana.yaml` only, through the `linter` value that the launcher validates already, so the
  pull, the presence check and the run use the same validated string. `qodana.yaml` and the workflow are unchanged.

Consequences:

- Good, because a stalled pull costs one time limit before the retry, and a lasting outage ends after two limits with a
  message instead of the job timeout.
- Good, because local runs share the bound, and a local run with the image still works offline.
- Good, because every CI log shows the pull time.
- Bad, because a first local pull on a connection slower than about 27 Mbit/s needs the variable.
- Bad, because `timeout` is a new prerequisite of the host that runs the launcher.
- Bad, because a CI run still pulls the image every time, since a runner starts without images.
- Bad, because an outage costs up to two time limits before the failure shows.

Confirmation: eight cases of `scripts/test-qodana.sh` run the launcher under `env -i` with a fake `docker` and the real
`timeout`. They prove that a present image is not pulled, that a first pull succeeds, that a stalled and a failed first
pull are followed by exactly one more, that two failed and two stalled pulls end with status 1 before any analysis, with
the stall cases far below the 30 seconds that the fake sleeps, and that a malformed and a zero variable end with status
2 before the fake is called. Every case that reaches the analysis checks `--pull never` and the reference. On the real
engine (Docker 29.10 on colima), with the local image removed, a run with a limit of 1 s ended after two attempts that
the limit cut, with status 1, the final message and no analysis, and the image was still absent. A run with the default
then pulled the image in 173 s of its 300 s limit, found it with `--pull never`, and the gate exited 0 with 0 problems
on the committed HEAD `1b7b2173`.

Revisit:

- when Docker gains a time limit for a pull of its own;
- when the healthy pull time on a runner, or the compressed size of the image, changes by an order of magnitude;
- when the image moves to another registry, or a mirror serves it;
- when the year.minor of the image changes and the image grows.
