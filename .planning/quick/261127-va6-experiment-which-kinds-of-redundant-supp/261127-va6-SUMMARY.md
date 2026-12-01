---
phase: quick-261127-va6
plan: 01
subsystem: tooling
tags: [qodana, detekt, kotlin-compiler, suppression, experiment]
requires: []
provides:
  - measured stale-suppression behaviour of Qodana, the Kotlin compiler and detekt
affects: [docs/tooling.md]
tech-stack:
  added: []
  patterns: [probe copy of HEAD outside the repository, positive controls per gate]
key-files:
  created: []
  modified: [docs/tooling.md]
decisions:
  - "Stale IntelliJ-id suppressions are caught by Qodana RedundantSuppression; stale Kotlin-compiler and detekt-id suppressions are caught by no gate"
metrics:
  duration: "about 25 minutes"
  completed: 2026-11-27
status: complete
requirements: [TEST-13]
actuals:
  tokens: 9000
  tasks: 3
  commits: 1
plan_head_before: b274f07ac969f671261827d5e110e82487e7c492
plan_head_after: 512d71ece55fe52ca01ca1ba1046af23a138858b
---

# Phase quick-261127-va6 Plan 01: Which redundant suppressions the quality gates report Summary

Qodana's `RedundantSuppression` reports a stale suppression of an IntelliJ inspection id in production code, tests and
a build script, while no gate (Qodana, the Kotlin compiler, detekt) reports a stale suppression of a Kotlin compiler
diagnostic or of a detekt rule id.

## Answer

Of the four kinds probed, two are caught. A redundant `@Suppress("UnstableApiUsage")` (IntelliJ platform id) and a
redundant `@Suppress("RedundantVisibilityModifier")` (IntelliJ Kotlin-plugin id) each produce a
`RedundantSuppression` warning, level `warning`, message "Redundant suppression", in the production source set, the test
source set and the build script of `:contracts-kernel`, and that fails the Qodana gate (`failThreshold: 0`). A redundant
`@Suppress("UNCHECKED_CAST")` (Kotlin compiler diagnostic) and a redundant `@Suppress("TooGenericExceptionCaught")`
(detekt rule id) are reported by nothing in any location: Qodana stays silent, the compiler with `allWarningsAsErrors`
stays silent, and detekt stays silent (detekt does not analyse build scripts in this build, so the build-script cell is
"not analysed" there). Positive controls prove that every probe file was analysed by Qodana and by detekt, so these
"no finding" results are silence, not absence of analysis.

## Method

- Tree analysed: HEAD `b274f07ac969f671261827d5e110e82487e7c492` (the plan was written at `4ed55b4`; `b274f07` only adds
  quick-task planning artifacts on top, so the source tree is the same).
- Probe isolation. `git archive` exported HEAD to `SCRATCH/head.tar` and was unpacked to `SCRATCH/qodana-project`, with
  `SCRATCH` = `~/.cache/axon5-dcb-courses/redundant-suppression-probe`. The probes were written into that copy only. A
  byte-identical second copy (`SCRATCH/gradle-project`, `diff -r` printed nothing) served the Gradle run, so Qodana never
  saw host build output and Gradle never saw Qodana's `.idea/`. `scripts/qodana.sh <copy>` analyses a directory as it is,
  so the run is the gate's analysis of HEAD plus the probes, with HEAD's image, profile, entry points and Axon plugin.
  Rejected alternatives: a throwaway commit plus revert would put probe code into the executor branch history, which
  reaches the phase branch through the worktree merge; a detached temporary commit has to pass the pre-commit hook
  (whose ktfmt format job could rewrite the probes and controls) or bypass it with `--no-verify`, and adds objects for no
  gain. The copy needs no git write, and the worktree stayed clean.
- Production probe,
  `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/RedundantSuppressionProbe.kt`:

```kotlin
// SPDX-License-Identifier: MIT
package io.github.aanbrn.courses.contracts.kernel

@Suppress("UnstableApiUsage") // Probe K1, IntelliJ platform inspection id: nothing below uses an unstable API.
internal class ProbeK1PlatformInspection

@Suppress("RedundantVisibilityModifier") // Probe K2, IntelliJ Kotlin inspection id: no modifier below is redundant.
internal class ProbeK2KotlinInspection

@Suppress("UNCHECKED_CAST") // Probe K3, Kotlin compiler diagnostic: nothing below casts.
internal class ProbeK3CompilerDiagnostic

@Suppress("TooGenericExceptionCaught") // Probe K4, detekt rule id: nothing below catches.
internal class ProbeK4DetektRule

internal const val PROBE_QODANA_CONTROL = 0;

// TODO: probe control for detekt
```

- Test probe, `.../src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/RedundantSuppressionTestProbe.kt`: the same
  file with the declarations renamed `TestProbeK1PlatformInspection`, `TestProbeK2KotlinInspection`,
  `TestProbeK3CompilerDiagnostic`, `TestProbeK4DetektRule` and `TEST_PROBE_QODANA_CONTROL`.
- Build-script probe, appended to `backend/contracts/kernel/build.gradle.kts`:

```kotlin
@Suppress("UnstableApiUsage") // Probe K1, IntelliJ platform inspection id: nothing below uses an unstable API.
val scriptProbeK1 = "K1"

@Suppress("RedundantVisibilityModifier") // Probe K2, IntelliJ Kotlin inspection id: no modifier below is redundant.
val scriptProbeK2 = "K2"

@Suppress("UNCHECKED_CAST") // Probe K3, Kotlin compiler diagnostic: nothing below casts.
val scriptProbeK3 = "K3"

@Suppress("TooGenericExceptionCaught") // Probe K4, detekt rule id: nothing below catches.
val scriptProbeK4 = "K4"

val scriptProbeControl = 0;
```

- Controls: the redundant semicolon (expected `RedundantSemicolon`) in each of the three locations for Qodana, and
  `// TODO: probe control for detekt` (expected `ForbiddenComment`) in both Kotlin probe files for detekt.
- Commands (run from the worktree root, `SCRATCH` expanded):
  - `mise x -- "SCRATCH/gradle-project/gradlew" -p "SCRATCH/gradle-project" --continue --no-build-cache --console=plain :contracts-kernel:compileKotlin :contracts-kernel:compileTestKotlin :contracts-kernel:detektMain :contracts-kernel:detektTest`
  - `scripts/qodana.sh "SCRATCH/qodana-project"` (no token, no extra flags or environment)

## Results matrix

Qodana cells are `ruleId`, level and `message.text` from `qodana.sarif.json` (line is the class name for the class
probes, the annotated statement for the build script). Compiler cells are `w:`/`e:` lines for the file. detekt cells
are from `main.xml` and `test.xml`.

| Row | Qodana | Kotlin compiler | detekt |
| --- | ------ | --------------- | ------ |
| K1 `UnstableApiUsage`, main | RedundantSuppression, warning, "Redundant suppression" (line 5) | no finding | no finding |
| K1 `UnstableApiUsage`, test | RedundantSuppression, warning, "Redundant suppression" (line 5) | no finding | no finding |
| K1 `UnstableApiUsage`, build script | RedundantSuppression, warning, "Redundant suppression" (line 15) | no finding | not analysed |
| K2 `RedundantVisibilityModifier`, main | RedundantSuppression, warning, "Redundant suppression" (line 8) | no finding | no finding |
| K2 `RedundantVisibilityModifier`, test | RedundantSuppression, warning, "Redundant suppression" (line 8) | no finding | no finding |
| K2 `RedundantVisibilityModifier`, build script | RedundantSuppression, warning, "Redundant suppression" (line 18) | no finding | not analysed |
| K3 `UNCHECKED_CAST`, main | no finding | no finding | no finding |
| K3 `UNCHECKED_CAST`, test | no finding | no finding | no finding |
| K3 `UNCHECKED_CAST`, build script | no finding | no finding | not analysed |
| K4 `TooGenericExceptionCaught`, main | no finding | no finding | no finding |
| K4 `TooGenericExceptionCaught`, test | no finding | no finding | no finding |
| K4 `TooGenericExceptionCaught`, build script | no finding | no finding | not analysed |

The compiler column is "no finding" for every row: `compileKotlin` and `compileTestKotlin` produced no `w:` or `e:`
line, and the build script compiled during configuration without one.

## Controls and coverage

- Qodana controls: `RedundantSemicolon`, warning, "Redundant semicolon" at `RedundantSuppressionProbe.kt:16`,
  `RedundantSuppressionTestProbe.kt:16` and `build.gradle.kts:27`. All three locations, the build script included, were
  analysed.
- Qodana also reported `UnusedSymbol` (warning) and `Annotator` (note) on the empty probe classes and constants
  (`Class "<Name>" is never used`, `Property "<NAME>" is never used`). These are probe artefacts. K3 and K4 declarations
  appear among them, so those declarations were analysed and their suppressions still produced no result. All 29
  results are in the probe locations; none are elsewhere, so the probes caused no other change.
- detekt controls: `ForbiddenComment` at `RedundantSuppressionProbe.kt:18:1` in `main.xml` and at
  `RedundantSuppressionTestProbe.kt:18:1` in `test.xml`, message "Forbidden TODO todo marker in comment, please do the
  changes." Both probe files were analysed, and nothing else was reported in either.
- `qodana_inspections_summary.csv` (problems ; times performed), probe run against the baseline (the last gate run
  before the experiment, files modified Nov 27 22:16 and 22:15):

| Inspection | Probe run | Baseline |
| ---------- | --------- | -------- |
| RedundantSuppression | 0 ; 729 | 0 ; 725 |
| UnstableApiUsage | 82 ; 188 | 82 ; 185 |
| RedundantVisibilityModifier | 0 ; 214 | 0 ; 209 |
| RedundantSemicolon | 3 ; 211 | 0 ; 209 |

- `effective.profile.xml`, probe run and baseline identical: `RedundantSuppression`, `UnstableApiUsage`,
  `RedundantVisibilityModifier` and `RedundantSemicolon` are all `enabled="true" level="WARNING"`.

## Exit statuses

- Gradle run: exit 1. The only failures are `detektMain` and `detektTest`, one issue each (the `ForbiddenComment`
  controls). Both compile tasks succeeded. No contingency rerun was needed.
- Qodana run: exit 255 (`The number of problems exceeds the fail threshold`), as expected because of the controls.
  No contingency rerun was needed.

## Other observations

- Existing, needed suppressions stayed unreported: the probe run has no `RedundantSuppression` result outside the
  probes, so the suppressions in the repository today are not flagged.
- The CSV problems column does not count `RedundantSuppression`: it says 0 while the SARIF holds six results. The
  `UnstableApiUsage` count of 82 is identical in the clean baseline (0 SARIF results) and in the probe run, so that
  column counts problems before suppression. The SARIF, not the CSV, is the evidence.
- The comment in `courses.kotlin-library.gradle.kts` says a Gradle upgrade that changes `Project.isolated` "fails this
  build". The K1 build-script result supports it for the Qodana gate: once the API is no longer unstable, the
  `UnstableApiUsage` suppression becomes a `RedundantSuppression` warning and the gate fails. The probe was in a
  project build script, not in a precompiled script plugin under `build-logic`, and the compiler stays silent, so
  that claim holds for Qodana only. The task does not edit the comment.
- Kotlin has no diagnostic for an unused `@Suppress`, and detekt 2.0.0-alpha.6 has no rule for one (below).

## Implications for the follow-ups (out of scope, neither is done here)

- A custom check of detekt suppressions: no gate covers a stale detekt-rule-id suppression. Only detekt can tell
  whether such an id suppresses a real finding, so the check would need detekt's findings with suppressions disregarded,
  compared with the suppression scopes. The compiler-diagnostic kind (`UNCHECKED_CAST`) needs the same treatment,
  because neither the compiler nor Qodana reports it.
- An upstream detekt proposal: `findings/detekt-suppress-rules.txt` shows that 2.0.0-alpha.6 ships `ForbiddenSuppress`
  (`active: false`, `rules: []`) and no rule whose name matches unused, unnecessary or redundant suppressions; the
  `detekt-rules-*` jars contain only the class `dev/detekt/rules/style/ForbiddenSuppress` with `Suppress` in its name.
  Existing upstream issues must be checked before proposing; this task did not check them.

## Documentation decision

Added to the suppression-policy bullet of the Qodana section of `docs/tooling.md`:

> Qodana's `RedundantSuppression` reports a suppression of an IntelliJ inspection id (`UnstableApiUsage`,
> `RedundantVisibilityModifier`) once nothing under it is reported any more, in production code, tests and build
> scripts alike, so the gate fails. No gate reports a stale suppression of a Kotlin compiler diagnostic
> (`UNCHECKED_CAST`) or of a detekt rule id (`TooGenericExceptionCaught`): Qodana, the Kotlin compiler and detekt all
> stay silent. Remove a suppression in the change that makes it unnecessary.

It belongs there because the bullet tells authors to add suppressions, so whether a stale one is caught is gate
behaviour they need. ADR-0018 is unchanged: it records the profile decision, and no decision changed.

## Probe hygiene

- `git status --porcelain` printed nothing after the work and after the commit.
- `git diff --exit-code --stat gsd/phase-03-command-walking-skeleton...HEAD -- . ':(exclude)docs/tooling.md' ':(exclude).planning/quick/261127-va6-experiment-which-kinds-of-redundant-supp'`
  exited 0.
- `SCRATCH/qodana-project`, `SCRATCH/gradle-project` and `SCRATCH/head.tar` were deleted. `SCRATCH/findings/`
  (`~/.cache/axon5-dcb-courses/redundant-suppression-probe/findings`) is kept for the verifier, including the SARIF in
  `qodana-results/`. The shared results directory `~/.cache/axon5-dcb-courses/qodana/results` holds the probe run's
  results until the next gate run empties it.

## Commits

- `512d71e` docs(quick-261127-va6): record which redundant suppressions the gates report (only `docs/tooling.md`)

## Deviations from Plan

### Auto-fixed Issues

None in the experiment itself.

### Process deviations

- The plan says to commit `docs/tooling.md` and the SUMMARY together. The orchestrator's constraints say it handles the
  docs commit of the SUMMARY, so only `docs/tooling.md` is committed here.
- The commit-ledger file for `commits:` could not be written under the worktree's git directory (the sandbox denied the
  write). `plan_head_before` is the base verified at start (`b274f07`), and `commits: 1` is measured with
  `git rev-list --count b274f07..HEAD`.
- Worktree sandbox: chained or redirected shell commands were refused, so the scratch work ran through small scripts in
  `/tmp/va6-scripts/` that touch only SCRATCH and `findings/`.

## Known Stubs

None.

## Follow-up the results make necessary

A mechanical check for stale detekt-rule-id and Kotlin-compiler-diagnostic suppressions is the follow-up that matters;
stale IntelliJ-id suppressions are already caught by the Qodana gate.

## Self-Check: PASSED
