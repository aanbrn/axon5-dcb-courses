---
phase: quick-261126-pf1
plan: 01
subsystem: qodana-gate
tags: [qodana, governance, axon-plugin, spring-entry-point]
status: complete
plan_head_before: 0aa7420b0100011c0bb2947e4aadeaf85bd43a60
plan_head_after: 0f2e7e2
commits: 19
requirements: [CICD-01, AIDEV-05, AIDEV-06, DOC-03]
---

# Quick 261126-pf1: Qodana profile, launcher-installed Spring entry point, pinned Axon plugin, gates run Qodana

The gate reports zero findings on HEAD `0f2e7e2` (`scripts/qodana.sh` exit 0, 53 modules, plugin loaded) and the
GSD-style gate command exits 0. Nothing weakens the gate: `failThreshold: 0`, no baseline, no exclusion change, no new
suppression (the only `@Suppress` in the diff is the existing `SwallowedException` one on the catch parameter of
`TypedId.parseOrNull`, which keeps its annotation while the parameter name becomes `_`).

## Plugin block (for the author's review before any merge)

| Item | Value |
| --- | --- |
| Plugin id | `io.axoniq.ide.intellij` ("Axon Framework", vendor AxonIQ, `https://axoniq.io/`) |
| Marketplace id | `18628` |
| Version | `0.10.1` (since-build 242, no until-build; `require-restart="true"`) |
| By-version URL | `https://plugins.jetbrains.com/plugin/download?pluginId=io.axoniq.ide.intellij&version=0.10.1` |
| Resolved file URL | `https://downloads.marketplace.jetbrains.com/files/18628/1119101/IdeaPlugin-0.10.1-signed.zip?updateId=1119101&pluginId=18628&family=INTELLIJ` |
| Zip SHA-256 | `20836a04198db59ddb5e958076cb364d15ce85f6ca30055c839a47cd7ecb695f` (equals the pin and the value in 03-RESEARCH.md) |
| Plugin jar SHA-256 | `924cb8f1ba3c30e0d3970191d2adbbf2b2ab7e9d2012f355f100bdfa44181fef` (`IdeaPlugin/lib/IdeaPlugin-0.10.1.jar`, equals the expected value) |
| Zip contents | `IdeaPlugin/lib/IdeaPlugin-0.10.1.jar` (263867 bytes), `IdeaPlugin/lib/sentry-8.50.1.jar` (sha256 `0bac4f4330e94ca19eb91640618d22a89b47ce45ffb79aa3d55e41f9b4f33517`) |
| Licence | Apache-2.0 (header of `plugin.xml`; source `github.com/AxonFramework/IdeaPlugin`) |
| Depends on | `com.intellij.modules.platform`, `com.intellij.modules.java`, `org.jetbrains.kotlin` |
| Registers | `implicitUsageProvider` `AxonImplicitUsageProvider`, line markers, ten Axon local inspections (Java and Kotlin), an `errorHandler` (`AxonErrorReportSubmitter`), two Tools-menu actions |
| Mount used | `/opt/idea/plugins/IdeaPlugin:ro` (the unpacked, verified directory); it loaded, so the `/data/cache/plugins` fallback was not needed; the `plugins:` key of `qodana.yaml` is not used |
| Load line (`idea.log`, run `06-plugin-probe`) | `Axon Framework (io.axoniq.ide.intellij, 0.10.1)` in the `Loaded bundled plugins` list |

**Sentry finding (static analysis of the jar, nothing executed).** `ReportingService` (an application service) calls
`Sentry.init` with a hard-coded DSN (`https://9b77d81e7522478daeb1351e9e651222@o1158005.ingest.sentry.io/6240788`),
`sampleRate=1.0`, `tracesSampleRate=0.1`, `enableUncaughtExceptionHandler=false`. The only references to
`ReportingService` are `AxonErrorReportSubmitter` (the IDE's "Report to AxonIQ" button of its error dialog, a user
action) and `ReportFeedbackAction` (a Tools-menu action, a user action). `Sentry.captureException`, `captureEvent` and
`captureUserFeedback` appear only in those two paths. Nothing in the inspections or the usage provider touches it, so
a headless Qodana run never instantiates it. In the run logs (`06-plugin-probe/idea.log`) the string "sentry" occurs
0 times. The stop condition (data sent without a user action) is therefore not met. The residual risk is that
`require-restart` plugins load their services eagerly in a future version; a version bump needs the governance label
and a re-read of this finding.

Fail-closed probes, both before Docker starts (exports of HEAD with one pin edited):

```
sha256 with the last digit changed -> exit 1
qodana: the io.axoniq.ide.intellij 0.10.1 zip has SHA-256 20836a04...ecb695f, the pin expects 20836a04...ecb695e
id=com.example.other               -> exit 1
qodana: the plugin id must be io.axoniq.ide.intellij, not com.example.other
```

## The three findings that blocked the first pass, and their resolution (author decisions of 2026-11-26)

1. **Two `SameParameterValue` findings on `RegisterStudentResult.Rejected(code)` and `UnsubscribeResult.Rejected(code)`**
   survived every `highestModifier` value. Cause, measured with probes: `RejectionCode` was a value class, and Kotlin
   compiles a constructor that takes a value class to a private constructor with a mangled signature, which Qodana's
   reference graph judges as private (a probe with an `Int` parameter in the same shape was not reported). Resolution
   (commit `f2e045c`): `RejectionCode` is a regular immutable class with equality by value and `toString()` returning
   the value; the format rule, the public API and the JSON form are unchanged, and the kernel, contract,
   `serialization-jackson` (`JsonRoundTripTest`) and command-service checks pass.
2. **`EnrolmentDecision`'s `@InjectEntityId private val key` was real dead state** and the plugin does not clear it
   (dropping only `private val` made the `Annotator` report the parameter). Resolution (commit `e21b095`): the forced
   creator takes no parameter, like `StudentRegistrationDecision`; the KDoc and the `UP-0014` comment are adjusted;
   `UnsubscribeStudentTest` and the integration suites stay green (Axon does not need the id).
3. Run `08-zero` on `e21b095`: exit 0, 0 results, 53 modules, 103 s.

Task 3 is done: gate keys and ADR-0004 (`2656b8b`, `0f2e7e2`), ADR-0018 (`078190d`), the D-27, PROJECT.md, ROADMAP.md
and RESEARCH.md amendments, plans 03-19, 03-20 and 03-23 renumbered to ADR-0019..ADR-0023, and plan 03-25 shrunk to a
phase-end confirmation (`cef2229`). The configured command, run through `run-with-timeout 2700 -- bash -c ...` as the
gates run it, exited 0 in 143 s (warm Gradle build cache); a last `scripts/qodana.sh` on `0f2e7e2` exited 0 with 0
problems. The `ci.yml` job, `docs/tooling.md`, `checkAdrs`, `checkGsdConfigPolicy`, `checkQodanaProfile`,
editorconfig-checker, reuse and actionlint are green.

## Runs (Docker, colima; results in `~/.cache/axon5-dcb-courses/qodana-runs/`)

| Run | What | Modules | Duration | Result |
| --- | --- | --- | --- | --- |
| `00-baseline` | earlier commit | 53 | n/a | 13 results |
| `01-profile-failed` | first executor, bootstrap route (`a46ce66`) | 0 | 27 s | "This project contains no modules. Inspection cannot proceed." (also with an empty `.idea/` and with a copy of Qodana's own `gradle.xml`) |
| `02-launcher` | launcher installs `.idea/misc.xml` (`3ddfbd7`), empty keyed analysis cache, line 172 unchanged | 53 | 127 s | `UnusedSymbol` 9 (all Axon, the test `@Bean` is gone), `SameParameterValue` 2, `Annotator` 13 |
| `03-private` | same, `highestModifier=PRIVATE`, warm analysis cache | 53 | 61 s | `Annotator` 106: 93 `Unresolved reference` in `build-logic/src/main/kotlin`; no Gradle sync ran (610 log lines, no `RESOLVE_PROJECT`) |
| `04-probe-cold` | probe, emptied analysis cache, public/internal/private same-value methods | 53 | 140 s | public and internal skipped, private reported; the two contract constructors still reported; Gradle sync ran |
| `05-probe-ctor` | probe: nested data class with `override val`, plain data class, plain class, all with `Int` | 53 | 131 s | none of the probe constructors reported; the two contract constructors reported |
| `06-plugin-probe` | HEAD plus plugin plus lookalike-`Bean` probe | 53 | 140 s | plugin loaded; 8 of 9 Axon findings cleared; see below |
| `07-key-fix-evidence` | probe with `private val` dropped from `key` | 53 | 126 s | `Annotator` "Parameter key is never used" and the two `SameParameterValue` |
| `08-zero` | HEAD `e21b095` (RejectionCode class, parameterless creator) | 53 | 103 s | 0 results, exit 0 |
| gate | `run-with-timeout 2700 -- bash -c "<test_command>"` on `cef2229` | 53 | 143 s | exit 0 (Gradle build with warm cache, then Qodana: 0 problems) |
| final | `scripts/qodana.sh` on `0f2e7e2` | 53 | about 2 min | exit 0, 0 problems |

Run `06-plugin-probe` findings: `UnusedSymbol` on `probeUnusedUnit`, `probeAnnotatedWithLookalike` (a private
annotation named `Bean`, so the entry point `org.springframework.context.annotation.Bean` is matched by its full name
only) and `probeCaller`; `Annotator` duplicates of those three; `EmptyMethod` on the two empty probe functions;
`SameParameterValue` on `probeSame` (always `1`). Plus the three open findings above (`key` twice, the two
constructors). The gate with the empty analysis cache is about 2 to 2.5 minutes, not ten.

### Nine-finding table (run `02-launcher` against `06-plugin-probe`)

| Member | Run 02 (no plugin) | Run 06 (plugin) |
| --- | --- | --- |
| `CreateCourseSlice.kt:129` `handle` | reported | cleared |
| `RegisterStudentSlice.kt:85` `handle` | reported | cleared |
| `SubscribeStudentSlice.kt:202` `handle` | reported | cleared |
| `UnsubscribeStudentSlice.kt:143` `handle` | reported | cleared |
| `RegisterStudentSlice.kt:45` `onStudentRegistered` | reported | cleared |
| `SubscribeStudentSlice.kt:106` `onStudentRegistered` | reported | cleared |
| `UnsubscribeStudentSlice.kt:73` `onStudentSubscribed` | reported | cleared |
| `UnsubscribeStudentSlice.kt:79` `onStudentUnsubscribed` | reported | cleared |
| `UnsubscribeStudentSlice.kt:64` `@InjectEntityId private val key` | reported | remaining; removed by the code fix `e21b095` (run `08-zero`: 0 results) |

## Task 1 findings

- **Bootstrap route.** `a46ce66` copied the list in `qodana.yaml`'s `bootstrap`. Result: 0 modules; the same with an
  empty `.idea/`; the same with Qodana's own `gradle.xml` seeded. The launcher route (writing `.idea/misc.xml` into the
  exported project before `docker run`) gave 53 modules on a fresh analysis cache. The warm analysis cache is a second,
  independent failure, measured here: with the same key and the cache left from run 02, Qodana skipped the Gradle sync
  and reported 93 false `Unresolved reference` findings in the precompiled script plugins of `build-logic`. The
  launcher therefore empties the analysis cache before every run and keeps the shared Gradle home (CI caches only
  `cache/gradle`).
- **`highestModifier`.** `PRIVATE` is serialised back as `private` and applied. `PACKAGE_LOCAL` and `packageLocal`
  are dropped. Kotlin has no package-level visibility, so for this code base `PRIVATE` is the faithful scope.
- **Annotator experiment (line 172 unchanged, run 02).** `runVisitors=true` reports the inaccessible
  `org.jetbrains.annotations.UnknownNullability` annotation at `DecisionCaptureEngine.kt:172` (twice), and adds 11
  more findings: `Parameter "interrupted" is never used` (`DecisionRecordPublisher.kt:133`), `Parameter "ignored" is
  never used` (`TypedId.kt:71`), and 9 "never used" duplicates of the Axon members (they clear with the plugin, except
  `key`). Fixes: line 172 got explicit lambda parameter types (own commit `4ce3734`); the two catch parameters became
  `_` (commit `f7fcdab`; `:command-service:test`, `:contracts-kernel:test` and detekt are green).
- **Spring entry point.** With `.qodana/entry-points.xml` (the one item `org.springframework.context.annotation.Bean`)
  installed as `.idea/misc.xml`, the `@Bean` of `CommandServiceComponentTest` is no longer reported and the test file
  is unchanged. The lookalike `Bean` probe is still reported.
- **`checkQodanaProfile`.** 20 functional tests (every mutation kind of the behaviour list, DOCTYPE rejected, missing
  file named, second run up to date) pass; detekt, the compiler with `allWarningsAsErrors` and `checkBuildScripts` are
  green; it is wired into `check`.

## Deviations

- **Renovate label (minor).** The plan asks for a label on the plugin pull request. All `deps:*` labels live in
  `.github/labels.yml`, which the label-sync tooling owns, so I used the existing default `deps` label and the PR body
  note only. Adding `deps:ide-plugin` is a one-line follow-up in `.github/labels.yml` plus the rule.
- **CI cache path (Rule 1).** Because the analysis cache is emptied every run, the `qodana` job now restores and saves
  only `qodana/cache/gradle`.
- **`PACKAGE_LOCAL` committed then reverted** (`3850223`, `b4e44c2`): the plan's fallback to the psi form was tried and
  measured not to apply.

## Commits

`a46ce66` (first executor, base `0aa7420`), then: `3ddfbd7` launcher installs the entry point; `fa2cb4c`
`highestModifier=PRIVATE`; `e39ab4f` RED tests; `4ce3734` line 172; `f7fcdab` catch parameters; `3850223` psi form
(reverted); `fb2cad6` `checkQodanaProfile`; `3c27eaa` empty analysis cache; `e92796e` plugin pin and launcher;
`07be592` Renovate; `8e5b2b7` governance exemption; `b4e44c2` back to `PRIVATE`; `3ea9bc6` docs/tooling.md; `f2e045c`
`RejectionCode` regular class; `e21b095` `EnrolmentDecision` creator; `078190d` ADR-0018; `2656b8b` gate keys and
ADR-0004; `cef2229` D-27, PROJECT, ROADMAP, RESEARCH, renumbering and plan 03-25; `0f2e7e2` measured gate duration in
ADR-0004.

## Deviations (additions to the list above)

- The `ci.yml` cache restores and saves only `qodana/cache/gradle`, and the Renovate pull request uses the existing
  `deps` label (see "Deviations" above); both are recorded in ADR-0018.
- `.planning/ROADMAP.md` lines 216 and 225 only; plans 03-19, 03-20 and 03-23 carry the scripted renumbering (42 changed
  lines) plus two hand edits in 03-20.

## Self-Check: PASSED

Commits exist (`git log 0aa7420..HEAD`: 19). `scripts/qodana.sh` on `0f2e7e2` exits 0 with 0 problems and 53 modules; the
GSD-style gate command exits 0; 20 functional tests of `checkQodanaProfile` and `test-check-pr.sh` (176) pass;
`renovate-config-validator --strict` passes and a local Renovate lookup finds `io.axoniq.ide.intellij` 0.10.1 through the
new datasource and manager; shellcheck, actionlint, editorconfig-checker and reuse are clean. The executed records
03-09 are untouched.
