---
status: "accepted"
date: "2026-12-16"
decision-makers: ["repository author (amendments of ADR-0018 of 2026-11-28 and 2026-12-07)"]
---

# ADR-0035: The detekt rule set and the stale-suppression gate

## Context and Problem Statement

Every Kotlin compilation of this repository is analysed by detekt, type-resolved, with the one shared
`config/detekt/detekt.yml`. There is no baseline, and a suppression stays only while it is needed (D-27). Every module
and build-logic compile with warnings as errors (INFRA-12), and Qodana runs the IDE inspections as a second gate
([ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md)).

Four questions follow, and each one came up when detekt or the build changed:

- Which rules run, in particular when a detekt release switches new ones on?
- Does a rule go when the compiler already reports the same defect?
- Does a rule go when a Qodana inspection also reports it?
- What catches a detekt suppression that silences nothing? Qodana's `RedundantSuppression` ignores detekt ids, detekt
  2.0.0-alpha.7 has no rule for an unused suppression, and `CompilerSuppressionArchitectureTest` forbids suppressions of
  compiler diagnostics outright.

## Decision Drivers

- Zero findings, with no baseline, no suppression and no exclusion (D-27).
- A suppression exists only while it is needed.
- Fast feedback in every local build, without Docker.
- Follow detekt's defaults unless the project deviates on purpose.
- A mechanism that stops working turns the gate red instead of leaving it green.
- Prefer the supported path of a tool and record its limit.

## Considered Options

Active rules:

- Fix the code when a release activates a rule, and follow detekt's defaults (chosen, CD-1 and CD-2a).
- Switch the rule off, raise its threshold, list ignored characters, add a baseline or add a suppression (rejected,
  CD-1).
- Activate seven more rules that report nothing today (chosen, CD-3).
- Activate the three rules that stay inactive (rejected).

Rules that repeat compiler warnings:

- Keep the four rules (chosen).
- Switch a rule off where every compilation that detekt analyses fails on what it reports (the condition, not met).
- Raise the language and API version of the compile tasks of build-logic (rejected).

Overlap with Qodana:

- Keep both gates for every overlapping defect class (chosen).
- De-duplicate wholesale: switch off 20 detekt rules and exclude 22 Qodana inspections (rejected).

Stale suppressions:

- A mutation check per detekt id over the stock detekt task (chosen).
- Reproduce detekt's own handling of aliases, prefixes, excludes and inactive rules, or hook into detekt where it sees a
  suppressed finding, which detekt does not offer (rejected).

## Decision Outcome

Chosen, one option for each of the four parts:

- Active rules: follow detekt's defaults, fix the code when a release activates a rule, and add a rule only with a
  reason (CD-1 to CD-4).
- Rules that repeat compiler warnings: keep all four. A rule goes only when every compilation that detekt analyses
  fails on what it reports.
- Overlap with Qodana: keep both gates for every overlapping defect class, and keep each suppression honest with the
  tool that reports the finding.
- Stale suppressions: a mutation check per detekt id, plus an architecture test that keeps detekt ids out of
  build-logic.

### Rules that repeat compiler warnings

Four detekt rules repeat K2 compiler warnings: `UnnecessaryNotNullOperator`, `UnnecessarySafeCall`, `UnsafeCast` and
`UnusedUnaryOperator`. A detekt rule is switched off only if every compilation that detekt analyses fails on what the
rule reports. All four stay active.

Every compilation fails on a compiler warning through `allWarningsAsErrors`. The modules set it in `courses.kotlin-library`
(INFRA-12), and build-logic sets it with one project-level `kotlin { compilerOptions { allWarningsAsErrors.set(true) } }`
in `build-logic/build.gradle.kts`, the form that `courses.kotlin-library` uses. It reaches every compilation of
build-logic: `compileKotlin`, which also compiles the bodies of the precompiled script plugins, the test compilation and
`compileFunctionalTestKotlin`. The committed sources compile without a warning.

The flag does not make the compiler see more. In build-logic the compiler reports no diagnostic for three of the four
constructs. The observed cause, on Gradle 9.9.2 with the `kotlin-dsl` plugin 6.7.13 (`gradle-kotlin-dsl-plugins`,
confirmed with `./gradlew -p build-logic buildEnvironment`) and the Kotlin 2.4.21 compiler that Gradle bundles:

- The `kotlin-dsl` plugin sets Kotlin language version 2.2 and API version 2.2 on every build-logic compile task, the
  settings that Gradle uses for Kotlin DSL scripts. The compatibility page of the Gradle 9.9.2 user guide lists language
  version 2.2 for every bundled Kotlin from 2.2.x to 2.4.21.
- The compiler arguments of the plugin (`-java-parameters`, `-jvm-default=enable`, `-Xjsr305=strict`,
  `-Xjspecify-annotations=strict` and `-Xsam-conversions=class`) suppress no diagnostic, and the plugin sets no
  warnings-as-errors flag, so a project-level value reaches the compile tasks.
- With the language version of the compile tasks raised to 2.3 in a scratch copy, the same compiler reports the
  unnecessary `!!`, the unnecessary `?.` and the impossible cast as warnings. Raising it to 2.4 gives the same result.
  At 2.2 it reports none of the three.
- detekt analyses the same probe in build-logic and reports all three.

This ADR states the observation and names no language feature behind it, because no source of the compiler was read.

The matrix shows the diagnostic for each construct. The last column is the continuation form that `UnusedUnaryOperator`
documents: `val x = 1 + 2`, then `+ 3 + 4` on the next line, which the compiler reads as a binary call and not as an
unused expression.

| Compilation                                                     | `!!` on a non-null value | `?.` on a non-null value | impossible cast | unused unary `+2` | continuation `+ 3 + 4` |
| --------------------------------------------------------------- | ------------------------ | ------------------------ | --------------- | ----------------- | ---------------------- |
| `:contracts-kernel:compileKotlin` (language 2.4, with the flag) | error                    | error                    | error           | error             | no diagnostic          |
| `:contracts-kernel:compileTestKotlin`                           | error                    | error                    | error           | error             | not probed             |
| `:command-service:compileComponentTestKotlin`                   | error                    | error                    | error           | error             | not probed             |
| build-logic `compileKotlin`, language 2.2, with the flag        | no diagnostic            | no diagnostic            | no diagnostic   | error             | no diagnostic          |
| build-logic precompiled script plugin, 2.2, with the flag       | not probed               | not probed               | not probed      | error             | not probed             |
| build-logic `compileTestKotlin`, 2.2, with the flag             | not probed               | not probed               | not probed      | error             | not probed             |
| build-logic `compileFunctionalTestKotlin`, 2.2, with the flag   | not probed               | not probed               | not probed      | error             | not probed             |
| build-logic `compileKotlin`, language 2.3, API 2.2 (scratch)    | warning                  | warning                  | warning         | warning           | not probed             |
| build-logic `compileKotlin`, language and API 2.4 (scratch)     | warning                  | warning                  | warning         | warning           | not probed             |
| detekt, `detektMain` of build-logic                             | reported                 | reported                 | reported        | reported          | reported               |

The rows of `:contracts-kernel:compileTestKotlin` and `:command-service:compileComponentTestKotlin` come from a probe
that put the four constructs in one file per compilation, on an unmodified copy of the base commit. Every module
compilation fails there with `warnings found and -Werror specified`. The other rows show one construct per file.
In the precompiled script plugin row the unused `+2` stood at the top level of the script and inside a function, and
the compiler failed on both. The test and `functionalTest` rows of build-logic used a function with the unused `+2`.
The two scratch rows were built without the flag, with a task-level override, in a copy of the unchanged base commit.
The detekt row names the rules `UnnecessaryNotNullOperator`, `UnnecessarySafeCall`, `UnsafeCast` and
`UnusedUnaryOperator`, one per construct, and `UnusedUnaryOperator` for the continuation form. The evidence is dated
2026-11-28, and its logs are kept outside the repository (`~/.cache/axon5-dcb-courses/ol9-evidence/`).

The outcome for each rule follows from the rule that a detekt rule goes only if every compilation that detekt analyses
fails on what it reports.

- `UnnecessaryNotNullOperator`, `UnnecessarySafeCall` and `UnsafeCast` stay. The build-logic compilations report nothing
  for them at language version 2.2, while detekt reports them there, so detekt is the only gate in build-logic. The
  shared rule file serves build-logic and the modules, so a rule switched off for the modules would be off in build-logic
  too.
- `UnusedUnaryOperator` stays. Every compilation fails on a standalone `+2`, but the continuation form compiles without
  a diagnostic in build-logic and in a module, and detekt reports it.

The reach of detekt in build-logic has two limits, both found on 2026-11-28 in detekt 2.0.0-alpha.6 and re-verified with
alpha.7 on 2026-12-07 by the removal procedures of their records. detekt type-checks without the SAM-with-receiver
compiler plugin of `kotlin-dsl`, so the hand-written `.kt` sources pass an anonymous function with an explicit receiver
where a Gradle `Action` takes a lambda, and the rules see its body
([UP-0016](../upstream/0016-detekt-compiler-plugins.md); `isDirectory` stays unresolved in a `visit` lambda). detekt also
has no Gradle script definition, so in the precompiled script plugins it misses code that goes through the implicit
`Project` receiver, a Gradle default import or a generated accessor
([UP-0017](../upstream/0017-detekt-precompiled-script-plugins.md); 597 compiler errors in the eight precompiled script
plugins). `docs/tooling.md` shows how to list the remaining compiler errors.

### Stale suppressions

D-27 says that a suppression exists only while it is needed, and nothing enforced that for detekt ids: Qodana's
`RedundantSuppression` ignores them, detekt has no rule for an unused suppression (alpha.7 still has none), and
`CompilerSuppressionArchitectureTest` covers compiler diagnostics only. Two mechanisms close the gap.

- `checkStaleSuppressions` runs in every Kotlin module. It is part of `check` and the CI build step names it. It decides
  by mutation: for each detekt id it writes a copy of the file with only that id switched off and runs the stock detekt
  task over the copies, so a suppression whose rule reports nothing in its copy is stale. Mutation was chosen because
  detekt applies aliases, prefixes, `excludes` and `active: false` itself, and no extension hook sees a suppressed
  finding.
- build-logic cannot apply its own task classes in its build script, so `BuildLogicDetektSuppressionArchitectureTest`
  forbids any detekt-id suppression below `build-logic/`, with an empty allowlist.

Which ids count comes from the `default-detekt-config.yml` of `detekt-core`. The parser reads rule ids from every
top-level key except `config` and `console-reports`, so it also reads `standard-library`, whose name contains a hyphen.
An id that IntelliJ and detekt both honour (`unused`, `RedundantVisibilityModifier`, `ALL`) counts as a detekt id and
must silence a detekt finding where it stands. The build scripts of the modules and `scripts/**/*.kts` are not analysed
by detekt, so a detekt id there never takes effect and no gate reports it. That gap is documented in `docs/tooling.md`
and not gated.

### Consequences

- Good, because a stale detekt suppression fails `check`, with no baseline and no exclusion.
- Good, because one rule file serves the modules and build-logic, so a compiler-duplicate rule stays in step in both.
- Bad, because detekt is the only gate for three constructs in build-logic, and its reach there has two limits, UP-0016
  and UP-0017.
- Bad, because a detekt id in a module build script or in `scripts/**/*.kts` never takes effect, and no gate reports it.

### Confirmation

- The fixtures of `StaleSuppressionCheckFunctionalTest`.
- Two probe suppressions of 2026-11-28, one in a module and one in build-logic, that each failed their gate and passed
  once removed, and the CI build step that names the task. The first run found a stale `SwallowedException` suppression
  in `TypedId.kt`, which was removed.
- The compiler probe logs in `~/.cache/axon5-dcb-courses/ol9-evidence/` and the scratch copy in which each of the four
  compilations of build-logic failed on an unused expression.

## Pros and Cons of the Options

### Raise the language and API version of the compile tasks of build-logic

- Good, because it works: in a scratch copy build-logic compiled cleanly at 2.4, and a root build script that called a
  public object of build-logic ran (`./gradlew help`).
- Bad, because it departs from the configuration of the `kotlin-dsl` plugin, which compiles build logic with the same
  settings as the Kotlin DSL scripts that apply it, and the author's rule for this change is to prefer the supported
  path and record its limit.
- Bad, because build-logic would be the one place where the compiler version and the Kotlin DSL script version differ,
  with no documented guarantee from Gradle that the override stays safe.

### Reproduce detekt's handling of suppressions

- Bad, because detekt applies aliases, prefixes, `excludes` and `active: false` itself, so a copy of that handling
  duplicates logic that detekt owns.
- Bad, because no extension hook of detekt sees a suppressed finding.

## More Information

- Origin: these decisions were first recorded as amendments of [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md)
  on 2026-11-28 (quick tasks 261128-j6u and 261128-ol9) and on 2026-12-07 (quick task 261207-d05). They moved here on
  2026-12-16 (quick task 261216-ans), because they change when detekt changes, not when Qodana changes, which rule 1 of
  [ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md) keeps apart.
- Revisit the compiler-duplicate rules when a Gradle upgrade raises the language version of the `kotlin-dsl` plugin to
  2.3 or later (read the compatibility page in the Renovate pull request) or when the detekt version changes, and run
  the probe again then. A detekt version change also asks whether detekt has gained a rule for an unused suppression.
  Once build-logic fails on the first three constructs, those rules qualify for removal, while `UnusedUnaryOperator`
  stays as long as the continuation form compiles silently.
