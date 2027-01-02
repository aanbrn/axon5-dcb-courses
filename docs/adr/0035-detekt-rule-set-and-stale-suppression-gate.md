---
status: "accepted"
date: "2027-01-02"
decision-makers:
  [
    "repository author (amendments of ADR-0018 of 2026-11-28 and 2026-12-07)",
    "repository author (agreement of 2026-12-31 to end the regular runs of the probe corpus, quick task 261231-iig)",
  ]
---

# ADR-0035: The rule set, the Kotlin version, the compiler-error gate and the stale-suppression gate of detekt

## Context and Problem Statement

Every Kotlin compilation of this repository is analysed by detekt, type-resolved, with the one shared
`config/detekt/detekt.yml`. There is no baseline, and a suppression stays only while it is needed (D-27). Every module
and build-logic compile with warnings as errors (INFRA-12), and Qodana runs the IDE inspections as a second gate
([ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md)).

Five questions follow, and each one came up when detekt or the build changed:

- Which rules run, in particular when a detekt release switches new ones on?
- Does a rule go when the compiler already reports the same defect?
- Does a rule go when a Qodana inspection also reports it?
- What catches a detekt suppression that silences nothing? Qodana's `RedundantSuppression` ignores detekt ids, detekt
  2.0.0-alpha.7 has no rule for an unused suppression, and `CompilerSuppressionArchitectureTest` forbids suppressions of
  compiler diagnostics outright.
- At which Kotlin version does detekt analyse, when its Gradle plugin hands detekt a language and API version only if
  the compile task sets one ([UP-0035](../upstream/0035-detekt-plugin-default-language-version.md))?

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

The Kotlin version of the analysis:

- Give the type-resolved task of every compilation the versions of its compile task, or the default of the Kotlin Gradle
  plugin, with the API version following the language version (chosen).
- Write the Kotlin version into the build as a literal (rejected: the analysis has to follow the Kotlin Gradle plugin,
  and `checkBuildScripts` fails on a version literal).
- Pass `-Xname-based-destructuring=only-syntax` to detekt only (chosen), or to the compiler as well (rejected: pull
  request #121 keeps the compiler free of experimental flags).

## Decision Outcome

Chosen, one option for each of the five parts:

- Active rules: follow detekt's defaults, fix the code when a release activates a rule, and add a rule only with a
  reason (CD-1 to CD-4).
- Rules that repeat compiler warnings: keep all four. A rule goes only when every compilation that detekt analyses
  fails on what it reports.
- Overlap with Qodana: keep both gates for every overlapping defect class, and keep each suppression honest with the
  tool that reports the finding.
- Stale suppressions: a mutation check per detekt id, plus an architecture test that keeps detekt ids out of
  build-logic.
- The Kotlin version of the analysis: detekt takes the language and API version of each compile task, with no version
  literal in the build, and one bridge flag for detekt alone until detekt analyses on Kotlin 2.5 or later (the flag left
  on 2026-12-20, see More Information).

### Active rules

The release of the catalog key `detekt` runs the rule set of `config/detekt/detekt.yml`. Measured on detekt
2.0.0-alpha.7 on 2026-12-07, it had 142 active rules: 129 of detekt's defaults, the six `comments` rules that the config
activates and the seven rules of CD-3. Every type-resolved detekt task passes in every module and in build-logic. Four
decisions of the author, taken on 2026-12-07 when the project moved to alpha.7, say how the rule set is kept.

- **CD-1: `StringShouldBeRawString` stays active with its defaults** (`maxEscapedCharacterCount: 2`, empty
  `ignoredCharacters`). alpha.7 activates the rule by default, and on 2026-12-07 it reported 203 findings, 20 in `main`
  source sets and 183 in test source sets. All of them are fixed in code by converting the literals to raw strings with
  the same runtime value, which follows the Kotlin coding conventions for regexes and multi-line text. Two regexes hold
  three consecutive quotes, which a raw string cannot, so they write the quote run as `"{3}`. The test helpers that
  built multi-line text through `+` chains now use `listOf(...).joinToString` or one raw string, because `trimIndent()`
  runs after interpolation and drops only a blank first and last line.
- **CD-2a: `maxDestructuringEntries` follows detekt's default of 5**, with no config entry. The default was 3 before
  alpha.7, which the project inherited without deciding on it, and the project follows detekt's defaults unless it
  deviates on purpose. The probe of
  `DestructuringDeclarationWithTooManyEntries` has six entries, because four no longer reproduce.
- **CD-3: seven more rules are active with detekt's defaults**, each with a comment in `config/detekt/detekt.yml` that
  states why. Each reported nothing on the code base and fires on its probe, so activating them cost no code change.
  `AvoidDollarLiteralInterpolation`, `CollapseAnnotationUseSiteTargets`, `UnnecessaryChainedSafeCall` and
  `UnnecessaryCompanionObjectAccess` sit under `style`, `UnnecessarySubjectlessWhen` under `performance`, and
  `EqualsWithHashCodeUseSameFields` and `IgnoredJavaDefaultMethod` under a `potential-bugs` section. The probe of
  `CollapseAnnotationUseSiteTargets` is reported in `:contracts-kernel`; the same construct in build-logic, which
  compiles at language version 2.2, produced no finding of the rule.
- **CD-4: no rule is deactivated or loosened, and no suppression, baseline or exclude is added**, when a release
  activates a rule. In the move to alpha.7, `config/detekt/detekt.yml` changed only by the seven entries of CD-3.

Three rules that alpha.7 adds stay inactive. Their findings were counted on 2026-12-07:

- `ForbiddenSuperclass` has an empty default list, so it does nothing, and no decision names a forbidden superclass.
  With a probe list of `Thread`, `TimerTask` and `Error` it also reported 0.
- `MissingStackTraceRecoverable` reports two findings, `FrontMatter.Failure` in build-logic and
  `CommandOverloadedException`, both noise: a parse error with a message, and fields that come from Axon's
  `HandlerExecutionException`. No production code uses coroutines, and the standard-library API behind the rule is
  experimental with an opt-in requirement at level ERROR, so the rule is revisited with the coroutine-based BFF.
- `OneTopLevelClassOrObjectPerFile` reports 34 findings that contradict
  [ADR-0026](0026-one-narrow-decision-model-per-slice.md) (one `<Command>Slice.kt` per slice),
  `.planning/codebase/CONVENTIONS.md` (a command, its sealed result and its rejection table share one file) and the
  Konsist `CommandContractArchitectureTest`.

A move of a rule to another rule set of detekt changes the section of the rule in the config, not its id. alpha.7 added
the rule set `standard-library` to its default config and moved 33 rules into it, so the tables under More Information
group the rules by the rule sets of alpha.7.

### Rules that repeat compiler warnings

Four detekt rules repeat K2 compiler warnings: `UnnecessaryNotNullOperator`, `UnnecessarySafeCall`, `UnsafeCast` and
`UnusedUnaryOperator`. A detekt rule is switched off only if every compilation that detekt analyses fails on what the
rule reports. All four stay active.

Every compilation fails on a compiler warning through `allWarningsAsErrors`. The modules set it in
`courses.kotlin-jvm` (INFRA-12), and build-logic sets it with one project-level `kotlin { compilerOptions {
allWarningsAsErrors.set(true) } }` in `build-logic/build.gradle.kts`, the form that `courses.kotlin-jvm` uses. It
reaches every compilation of build-logic: `compileKotlin`, which also compiles the bodies of the precompiled script
plugins, the test compilation and `compileFunctionalTestKotlin`. The committed sources compile without a warning.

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

| Compilation                                                     | `!!` on a non-null value | `?.` on a non-null value | Impossible cast | Unused unary `+2` | Continuation `+ 3 + 4` |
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
2026-11-28. Its logs were kept outside the repository and were gone by 2026-12-31, so this matrix and the planning
record of quick task 261128-ol9 hold what was measured.

The outcome for each rule follows from the rule that a detekt rule goes only if every compilation that detekt analyses
fails on what it reports.

- `UnnecessaryNotNullOperator`, `UnnecessarySafeCall` and `UnsafeCast` stay. The build-logic compilations report nothing
  for them at language version 2.2, while detekt reports them there, so detekt is the only gate in build-logic. The
  shared rule file serves build-logic and the modules, so a rule switched off for the modules would be off in
  build-logic too.
- `UnusedUnaryOperator` stays. Every compilation fails on a standalone `+2`, but the continuation form compiles without
  a diagnostic in build-logic and in a module, and detekt reports it.

The reach of detekt in build-logic has two limits, both found on 2026-11-28. Their upstream records say in which
releases of detekt they were observed since. detekt type-checks without the SAM-with-receiver compiler plugin of
`kotlin-dsl`, so the hand-written `.kt` sources pass an anonymous function with an explicit receiver where a Gradle
`Action` takes a lambda, and the rules see its body ([UP-0016](../upstream/0016-detekt-compiler-plugins.md);
`isDirectory` stays unresolved in a `visit` lambda). detekt also has no Gradle script definition, so in the precompiled
script plugins it misses code that goes through the implicit `Project` receiver, a Gradle default import or a generated
accessor ([UP-0017](../upstream/0017-detekt-precompiled-script-plugins.md), which also says how to list the remaining
compiler errors).

### Overlap with Qodana

Both gates keep every overlapping defect class. Of the 142 detekt rules that were active on 2026-12-07, 51 had a Qodana
inspection that reported the same defect, 11 overlapped only in part and 80 were detekt-only; the tables under More
Information give the verdict of each rule. Both gates stay because they answer different needs: detekt gives
Gradle-level feedback in every local build without Docker, and Qodana is the safety net, with wider forms of the same
defect and the build scripts that detekt does not analyse. No Qodana inspection is excluded and no detekt rule is
switched off for overlap.

A wholesale de-duplication was considered and rejected: switching off 20 detekt rules (the control-flow empty bodies,
the `unused` family and the naming rules that Qodana reports more widely) and excluding 22 Qodana inspections for the
detekt source directories. Pros and Cons of the Options gives its costs.

The suppression rule follows from this. A suppression uses the id of the tool that reports the finding, so where both
tools report the same site, both ids are needed to silence it. `checkStaleSuppressions` keeps a detekt id honest and
Qodana's `RedundantSuppression` keeps an IntelliJ id honest, each only for its own ids. A shared id such as `unused`
counts as a detekt id and must silence a detekt finding where it stands. Fixing the finding stays the default, and no
suppression of an overlapping class existed when the corpus ran.

The contradiction check: configuration changes only where one tool's configured scope or strictness deliberately allows
something that the other still flags and the difference bites. None did when the corpus ran.

- The one configured detekt scope with a Qodana twin is the `naming.FunctionNaming` exclude for test sources. Qodana's
  `FunctionName` and `TestFunctionName` also cover tests, accept the prose names in backticks that the exclude exists
  for and reported nothing, so Qodana is stricter there, not contradictory.
- The other differences were latent. detekt `UnusedVariable` and `UnusedParameter` exempt the names `ignored` and `_`
  where Qodana flags `val ignored` (no such name exists in the sources). detekt `UnusedPrivate*` has no entry points
  where Qodana has the Spring entry points and the Axon plugin of
  [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md) (no private function carries a framework annotation).
  detekt `PackageNaming` is stricter than IntelliJ, while detekt `EnumNaming` is looser than `EnumEntryName`.
- When one of them first bites, the stricter verdict stands and the code changes. A framework-invoked member that only
  detekt flags gets a narrow detekt `ignoreAnnotated` configuration that mirrors the Qodana entry points, never a
  suppression, and each such change amends this ADR.

The verdicts come from a probe corpus, run through both tools:

- 160 one-construct Kotlin files of 2026-11-28, through detekt 2.0.0-alpha.6 with `config/detekt/detekt.yml` and the
  Qodana image 2026.3, in five Qodana runs and four detekt runs.
- 18 more files of 2026-12-07, through detekt 2.0.0-alpha.7 and the same Qodana image, in one Qodana run and two detekt
  runs: 17 probes, one for each of the ten rules that alpha.7 activates by default and for the seven rules of CD-3,
  plus a support file that declares the `androidx.annotation.CallSuper` annotation. The second detekt run only checked
  the adjusted probe of CD-2a. Every probe reproduced its detekt rule (positive control), except the adjusted one and
  the support file, which carries no rule. The `StringShouldBeRawString` probe has two literals with exactly two escapes
  that the rule must not report, and it reports only the literal with four.
- The corpus, its scripts and the raw results were kept outside the repository and were gone by 2026-12-31. The tables
  under More Information and the planning records of quick tasks 261128-m4x and 261207-d05 hold what was measured.

### Stale suppressions

D-27 says that a suppression exists only while it is needed, and nothing enforced that for detekt ids: Qodana's
`RedundantSuppression` ignores them, detekt has no rule for an unused suppression (alpha.7 still has none), and
`CompilerSuppressionArchitectureTest` covers compiler diagnostics only.

A suppression of a Kotlin compiler diagnostic is forbidden outright, because once it silences nothing no tool reports
it: Qodana, the Kotlin compiler with warnings as errors and detekt all stay silent (measured by quick task 261127-va6).
So it can outlive its cause and hide the next real diagnostic at the same place. `CompilerSuppressionArchitectureTest`
therefore bans it, and a real exception goes into the allowlist of that rule with a reason.

Two mechanisms close the gap for detekt ids.

- `checkStaleSuppressions` runs in every Kotlin module. It is part of `check` and the CI build step names it. It decides
  by mutation: for each detekt id it writes a copy of the file with only that id switched off and runs the stock detekt
  task over the copies, so a suppression whose rule reports nothing in its copy is stale. Mutation was chosen because
  detekt applies aliases, prefixes, `excludes` and `active: false` itself, and no extension hook sees a suppressed
  finding.
- build-logic cannot apply its own task classes in its build script, so `BuildLogicDetektSuppressionArchitectureTest`
  forbids any detekt-id suppression below `build-logic/`, with an empty allowlist.

Which ids count comes from the `default-detekt-config.yml` of `detekt-core`. An id that IntelliJ and detekt both honour
(`unused`, `RedundantVisibilityModifier`, `ALL`) counts as a detekt id and must silence a detekt finding where it
stands. The build scripts of the modules and `scripts/**/*.kts` are not analysed by detekt, so a detekt id there never
takes effect and no gate reports it. That gap is not gated: do not write one there.

The gate costs little. On 2026-11-28 a forced rerun of the two copies in the command service took about 8 seconds, and
an unchanged rerun over the whole build about 2 seconds.

### The Kotlin version of the analysis

detekt reads the code with a Kotlin compiler of its own, and that compiler can be older than the one that builds the
modules. The detekt Gradle plugin hands detekt a language and API version only when the compile task sets one
([UP-0035](../upstream/0035-detekt-plugin-default-language-version.md)), and the modules set none. So on 2026-12-13
(quick task 261213-wqa) detekt 2.0.0-alpha.7, which runs on Kotlin 2.4.10, analysed modules that compile with Kotlin
2.5.0 at its own language version, and code that is valid for the compiler, such as name-based destructuring, came back
as compiler errors in 12 of the 27 type-resolved detekt tasks that have sources. Three parts of the decision follow.

- **The versions.** `courses.detekt` gives the type-resolved task of every compilation the language version of
  its compile task, or the default of the Kotlin Gradle plugin when the build sets none, and the API version of the
  compile task, or that language version, as the compiler defaults it. No version number is written in the build, so the
  analysis follows the Kotlin Gradle plugin.
- **A Kotlin minor upgrade waits.** The upgrade has to wait until a detekt release analyses with that Kotlin, because the
  compiler-error gate fails the detekt tasks otherwise.
- **The bridge flag.** `-Xname-based-destructuring=only-syntax` goes to detekt only, never to the compiler: Kotlin 2.4.10
  still marks name-based destructuring experimental, while Kotlin 2.5 made this mode stable and its default, and pull
  request #121 keeps the compiler free of experimental flags. The flag leaves in the pull request that moves detekt to a
  release whose analysis runs on Kotlin 2.5 or later (2.0.0-alpha.8 is the first), because Kotlin 2.5 accepts it
  silently and nothing else forces its removal. UP-0035 holds the removal criteria of the version conventions. The flag
  left on 2026-12-20 (see More Information).

### The compiler-error gate

detekt cannot always resolve the code that it analyses. The rules that need type information can then miss findings, but
detekt only prints how many compiler errors it met, and its task stays green. A gap in the analysis would pass unnoticed.
A type-resolved detekt task therefore fails when its analysis reports a compiler error (`DetektCompilerErrorGate`). The
known causes are:

- detekt's Kotlin is older than the one of the project, as the section above describes;
- a classpath entry of the analysis is missing;
- the code needs a compiler plugin ([UP-0016](../upstream/0016-detekt-compiler-plugins.md)) or a script definition
  ([UP-0017](../upstream/0017-detekt-precompiled-script-plugins.md)) that detekt does not apply.

Two analyses report compiler errors by design and stay outside the gate: `detektPrecompiledScripts` and the analysis of
the stale-suppression copies. The comment at each one gives the reason.

### Consequences

- Good, because the project follows detekt's defaults and fixes the code when a release activates a rule, so no
  baseline, loosened default or suppression is needed.
- Good, because seven more rules cost no code change today.
- Bad, because a release that activates rules can cost a code change in every module, as the 203 findings of
  `StringShouldBeRawString` did.
- Good, because one rule file serves the modules and build-logic, so a compiler-duplicate rule stays in step in both.
- Bad, because detekt is the only gate for three constructs in build-logic, and its reach there has two limits, UP-0016
  and UP-0017.
- Good, because both gates keep every overlapping defect class: local builds get detekt feedback without Docker, and
  Qodana keeps the wider forms and the build scripts that detekt does not analyse.
- Bad, because an overlapping defect is reported twice, and a suppression of a class that both tools report needs both
  ids.
- Bad, because a new release of detekt or Qodana can make a verdict of the overlap tables outdated, and nothing shows it
  until somebody probes the rule again.
- Good, because a stale detekt suppression fails `check`, with no baseline and no exclusion.
- Bad, because a detekt id in a module build script or in `scripts/**/*.kts` never takes effect, and no gate reports it.
- Good, because detekt analyses at the version the compiler uses, so valid code no longer comes back as compiler errors,
  and no version literal sits in the build.
- Bad, because a Kotlin minor upgrade waits for a detekt release that analyses with that Kotlin.

### Confirmation

- The probe corpus of 2026-11-28 and 2026-12-07 with its positive controls (see Overlap with Qodana).
- On the final commit of the move to alpha.7: the green detekt tasks of every module and of build-logic, the build-logic
  TestKit suite, both architecture suites, the module test suites, the coverage rules, the licence check, every step of
  the CI lint job and Qodana with zero problems.
- The fixtures of `StaleSuppressionCheckFunctionalTest`.
- Two probe suppressions of 2026-11-28, one in a module and one in build-logic, that each failed their gate and passed
  once removed, and the CI build step that names the task. The first run found a stale `SwallowedException` suppression
  in `TypedId.kt`, which was removed.
- The compiler probe of 2026-11-28 (the matrix in Rules that repeat compiler warnings) and the scratch copy in which
  each of the four compilations of build-logic failed on an unused expression.
- The TestKit test `a compiler error in detekt's analysis fails detekt` (`QualityGatesFunctionalTest`) pins the gate
  that fails a detekt task whose analysis reports compiler errors, so a gap between detekt's Kotlin and the project's
  comes back as a red build and never as a printed line.
- The test `build-logic's own detekt wiring is the convention's wiring` (`QualityGatesFunctionalTest`) compares the
  region `DetektWiring` of `courses.detekt` with its copy in `build-logic/build.gradle.kts`, so the region never changes
  in one file alone. It does not compare the lines outside the region.

## Pros and Cons of the Options

### Switch a rule off, raise a threshold, list ignored characters, add a baseline or a suppression

- Bad, because each of them weakens a default that the project otherwise follows, and the project allows no baseline and
  no suppression.

### Raise the language and API version of the compile tasks of build-logic

- Good, because it works: in a scratch copy build-logic compiled cleanly at 2.4, and a root build script that called a
  public object of build-logic ran (`./gradlew help`).
- Bad, because it departs from the configuration of the `kotlin-dsl` plugin, which compiles build logic with the same
  settings as the Kotlin DSL scripts that apply it, and the author's rule for this change is to prefer the supported
  path and record its limit.
- Bad, because build-logic would be the one place where the compiler version and the Kotlin DSL script version differ,
  with no documented guarantee from Gradle that the override stays safe.

### De-duplicate the two gates wholesale

- Bad, because it costs the fast local feedback for the most frequent finding class.
- Bad, because it forces a rewrite of the `unused` fixture of `StaleSuppressionCheckFunctionalTest`.
- Bad, because it leaves a 22-entry exclude list to keep in step with the module list.

### Reproduce detekt's handling of suppressions

- Bad, because detekt applies aliases, prefixes, `excludes` and `active: false` itself, so a copy of that handling
  duplicates logic that detekt owns.
- Bad, because no extension hook of detekt sees a suppressed finding.

## More Information

- Origin: these decisions were first recorded as amendments of
  [ADR-0018](0018-qodana-profile-and-axon-framework-plugin.md) on 2026-11-28 (quick tasks 261128-j6u, 261128-m4x and
  261128-ol9) and on 2026-12-07 (quick task 261207-d05). They moved here on 2026-12-16 (quick task 261216-ans), because
  they change when detekt changes, not when Qodana changes, which rule 1 of
  [ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md) keeps apart.
- Revisit the overlap with Qodana when somebody wants to switch off a detekt rule or a Qodana inspection because the
  other tool reports the same defect. Probe that rule with both tools first, because the tables below show the verdicts
  of 2026-11-28 and 2026-12-07.
- Revisit the compiler-duplicate rules when a Gradle upgrade raises the language version of the `kotlin-dsl` plugin to
  2.3 or later (read the compatibility page in the Renovate pull request) or when the detekt version changes, and run
  the probe again then. A detekt version change also asks whether detekt has gained a rule for an unused suppression.
  Once build-logic fails on the first three constructs, those rules qualify for removal, while `UnusedUnaryOperator`
  stays as long as the continuation form compiles silently.
- Revisit `MissingStackTraceRecoverable` with the coroutine-based BFF.
- Revisit the Kotlin version of the analysis when the project moves to Kotlin 2.5.20 or later: check whether the version
  conventions can go by the removal criteria of UP-0035.
- Updated on 2026-12-17 (quick task 261217-kf1): no decision changed. The reason why a suppression of a Kotlin compiler
  diagnostic is forbidden (section Stale suppressions) and the Kotlin version of detekt's analysis (section The Kotlin
  version of the analysis), decided on 2026-12-13 by quick task 261213-wqa and until now stated only on the tooling page
  and in a build comment, are written here, and the page cites them (ADR-0029, rule 2).
- Updated on 2026-12-20 (quick task 261220-b9r): no decision changed. The revisit for detekt 2.0.0-alpha.8 ran. Every
  type-resolved detekt task passes the compiler-error gate without the bridge flag, so the flag left
  `courses.kotlin-library`. The plugin still hands detekt no default language version, so the version conventions of
  UP-0035 stay. The count of 142 active rules in section Active rules is dated to the release it was measured on.
- Updated on 2026-12-27 (quick task 261227-peh): no decision changed. The revisit note waits for a Kotlin release and no
  longer for one of detekt, because the pull request of UP-0035 makes detekt report the versions of its analysis and
  leaves them as they are.
- Updated on 2026-12-29 (quick task 261229-knc): no decision changed. The detekt gates of a module moved out of
  `courses.kotlin-library`, now `courses.kotlin-jvm`, into a plugin of their own, `courses.detekt`, and a test guards
  the copy of its wiring in build-logic.
- Updated on 2026-12-31 (quick task 261231-dwo): no decision changed. The section The compiler-error gate and the cost of
  the stale-suppression gate moved here from `docs/tooling.md`, where no record owned them (ADR-0029, rule 2). The
  title of the record names the compiler-error gate since then.
- Updated on 2026-12-31 (quick task 261231-iig): the amendment below is the one decision that changed. The numbers of
  the overlap and the costs name the day they were measured, and the upstream records say in which releases the two
  limits of detekt in build-logic were observed. The probe corpus and the probe logs are gone, and so is a paragraph of
  the corpus notes that repeated the tables. The title names the Kotlin version of the analysis too.
- The revisit of the compiler-duplicate rules ran for detekt 2.0.0-alpha.8 on 2026-12-31 with Gradle 9.9.4 (quick task
  261231-iig), and all four stay. It was due since alpha.8 arrived on 2026-12-18; the revisit of 2026-12-20 covered only
  the bridge flag and the version conventions. Only one hand-written file in the main sources of build-logic was probed
  again. There the compiler still reports nothing for the first three constructs of the matrix and for the continuation
  form, and detekt reports all five. One such compilation is enough to keep a rule. alpha.8 has no rule for an unused
  suppression.
- Amendment of 2026-12-31 (quick task 261231-iig, recommended by the agent, agreed by the author): the probe corpus no
  longer runs again for every new release of detekt or Qodana. Both gates keep every rule, so a changed verdict changes
  no configuration, and a contradiction between the two tools that bites in the code fails one of the gates. The corpus
  last ran on 2026-12-07, and its tables stay as the evidence of the decision.
- Updated on 2027-01-02 (quick task 270102-hno): no decision changed. The comments of the detekt gates cite this record
  and no longer repeat it. That a stale suppression of a compiler diagnostic can hide the next one stood only in the
  KDoc of `CompilerSuppressionArchitectureTest` and is in section Stale suppressions now. How the code reads the rule
  catalogue is not repeated here any more.

### Duplicates: the same defect in both tools (51 rules)

The tables of this and the next two sections are the evidence of 2026-11-28 and 2026-12-07, from detekt 2.0.0-alpha.6
and 2.0.0-alpha.7 and the Qodana image 2026.3. They are not kept up to date.

Verdicts: EXACT means the same defect on every probed form, D>Q means detekt reports forms that Qodana does not, and Q>D
means Qodana reports forms that detekt does not or covers more source sets. Both gates keep every row. A row can name
several rules, so 41 rows cover 51 rules.

| detekt rule                                                                                                 | Qodana inspection                                           | Verdict | Probe evidence                                                                                                                                            |
| ----------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------- | ------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `EmptyClassBlock`                                                                                           | `RemoveEmptyClassBody`                                      | D>Q     | detekt also flags `enum class E { ; }`                                                                                                                    |
| `EmptyDefaultConstructor`                                                                                   | `RemoveEmptyPrimaryConstructor`                             | EXACT   | `class A()` and `class B constructor()` flagged by both, `private constructor()` by neither                                                               |
| `EmptyInitBlock`                                                                                            | `RedundantEmptyInitializerBlock`                            | EXACT   | empty `init` block                                                                                                                                        |
| `EmptySecondaryConstructor`                                                                                 | `RemoveEmptySecondaryConstructorBody`                       | EXACT   | empty secondary constructor body                                                                                                                          |
| `ReturnFromFinally`                                                                                         | `ReturnFromFinallyBlock`                                    | EXACT   | `return` inside `finally`                                                                                                                                 |
| `ClassNaming`                                                                                               | `ClassName`                                                 | EXACT   | `lowerClass` and `Bad_Class`                                                                                                                              |
| `InvalidPackageDeclaration`                                                                                 | `PackageDirectoryMismatch`                                  | EXACT   | package that differs from the directory                                                                                                                   |
| `ObjectPropertyNaming`                                                                                      | `ObjectPropertyName`                                        | EXACT   | `_bad` in an object; detekt `TopLevelPropertyNaming` still covers top-level properties                                                                    |
| `AvoidReferentialEquality`                                                                                  | `StringReferentialEquality`                                 | EXACT   | `===` on `String`; both default to `kotlin.String` only, so `Any === Any` is flagged by neither                                                           |
| `EqualsWithHashCodeExist`                                                                                   | `EqualsOrHashCode`                                          | EXACT   | `equals` without `hashCode` and the reverse                                                                                                               |
| `HasPlatformType`                                                                                           | `HasPlatformType`                                           | EXACT   | public property flagged, internal and private functions not, by both                                                                                      |
| `UnreachableCode`                                                                                           | `KotlinUnreachableCode`                                     | EXACT   | after `throw`, after `while (true)`, after `break`                                                                                                        |
| `WrongEqualsTypeParameter`                                                                                  | `KotlinCovariantEquals`                                     | EXACT   | `equals(other: A)`                                                                                                                                        |
| `MayBeConstant`                                                                                             | `MayBeConstant`                                             | EXACT   | three companion-object forms                                                                                                                              |
| `ModifierOrder`                                                                                             | `SortModifiers`                                             | EXACT   | `lateinit private`, `override final`; ktfmt does not sort modifiers, so no third gate covers this class                                                   |
| `ObjectLiteralToLambda`                                                                                     | `ObjectLiteralToLambda`                                     | EXACT   | `Runnable` and `Comparator` object literals                                                                                                               |
| `ProtectedMemberInFinalClass`                                                                               | `ProtectedInFinal`                                          | EXACT   | `protected` member of a final class                                                                                                                       |
| `UnusedVariable`                                                                                            | `UnusedVariable`                                            | EXACT   | Qodana also flags `val ignored`, which detekt exempts through `allowedNames`; the rule also keeps the `unused` alias alive for the stale-suppression gate |
| `UselessCallOnNotNull`                                                                                      | `UselessCallOnNotNull`                                      | D>Q     | detekt also flags `listOfNotNull(1)`                                                                                                                      |
| `UseArrayLiteralsInAnnotations`                                                                             | `ReplaceArrayOfWithLiteral`                                 | EXACT   | `arrayOf` inside an annotation                                                                                                                            |
| `VarCouldBeVal`                                                                                             | `CanBeVal`                                                  | D>Q     | detekt also flags `private var` class properties, Qodana only locals                                                                                      |
| `RedundantSuspendModifier`                                                                                  | `RedundantSuspendModifier`                                  | EXACT   | `suspend` function without a suspending call                                                                                                              |
| `EmptyIfBlock`, `EmptyElseBlock`, `EmptyWhileBlock`, `EmptyForBlock`, `EmptyDoWhileBlock`, `EmptyWhenBlock` | `ControlFlowWithEmptyBody`                                  | Q>D     | Qodana also flags `while (x) ;` and `for (...) ;`, which detekt misses                                                                                    |
| `InvalidRange`                                                                                              | `EmptyRange`                                                | Q>D     | Qodana also flags `5.rangeTo(1)`; detekt covers `2..1`, `1 until 1`, `1 downTo 2` and `3..<3`                                                             |
| `SleepInsteadOfDelay`                                                                                       | `BlockingMethodInNonBlockingContext`                        | Q>D     | Qodana flags `Thread.sleep` in a `suspend` function without a coroutines library, and every other blocking call                                           |
| `OptionalAbstractKeyword`                                                                                   | `RedundantModalityModifier`                                 | Q>D     | Qodana also reports a redundant `final` and `open`                                                                                                        |
| `SafeCast`                                                                                                  | `IfThenToSafeAccess`                                        | Q>D     | same form flagged; the Qodana inspection is the wider family                                                                                              |
| `UseIsNullOrEmpty`                                                                                          | `VerboseNullabilityAndEmptiness`                            | Q>D     | Qodana flags all six probed forms, detekt three                                                                                                           |
| `UnusedPrivateClass`, `UnusedPrivateFunction`, `UnusedPrivateProperty`, `UnusedParameter`                   | `UnusedSymbol` (alias `unused`)                             | Q>D     | Qodana also reports public, internal and open members and the `ignored` names; detekt reports private members and parameters only                         |
| `ConstructorParameterNaming`, `FunctionParameterNaming`, `VariableNaming`                                   | `PropertyName`, `PrivatePropertyName`, `LocalVariableName`  | Q>D     | Qodana also flags lambda parameters, `for` variables, `catch` parameters and destructuring entries, which detekt flags in none of four forms              |
| `FunctionNaming`                                                                                            | `FunctionName`, `TestFunctionName`                          | Q>D     | equal on `Bad_Name`, `_underscore` and local functions; Qodana also covers the test source sets that detekt excludes                                      |
| `EnumNaming`                                                                                                | `EnumEntryName`                                             | Q>D     | Qodana also flags `Bad_Entry`, which the detekt pattern allows                                                                                            |
| `ObjectExtendsThrowable`                                                                                    | `ObjectInheritsException`                                   | EXACT   | both `object` declarations flagged by both, and `JavaIoSerializableObjectMustHaveReadResolve` flags them for another reason                               |
| `ExplicitCollectionElementAccessMethod`                                                                     | `ReplaceGetOrSet`, `ReplacePutWithAssignment`               | EXACT   | `get`, `put` and `set` on a map and a list, all four lines flagged by both                                                                                |
| `RedundantConstructorKeyword`                                                                               | `RedundantConstructorKeyword`                               | EXACT   | `constructor` without modifiers, flagged by both, `private constructor` by neither                                                                        |
| `UnnecessaryBracesAroundTrailingLambda`                                                                     | `MoveLambdaOutsideParentheses`                              | EXACT   | both call forms                                                                                                                                           |
| `UnusedImport`                                                                                              | `KotlinUnusedImport`                                        | EXACT   | the unused import flagged by both, the used one by neither                                                                                                |
| `AvoidDollarLiteralInterpolation`                                                                           | `CanConvertToMultiDollarString`, `CanUnescapeDollarLiteral` | EXACT   | `"${'$'}HOME"` and `$$"price $${'$'}5"` flagged by both, each Qodana inspection covering one form; `RedundantInterpolationPrefix` stayed silent           |
| `CharArrayToStringCall`                                                                                     | `KotlinArrayToString`                                       | Q>D     | `CharArray.toString()` flagged by both; Qodana also flags an array passed to `println`, which detekt does not                                             |
| `UnnecessaryCompanionObjectAccess`                                                                          | `RedundantCompanionReference`                               | Q>D     | Qodana flags all three forms, bare `Companion.`, `Owner.Companion.` and a constant access, detekt only `Owner.Companion.`                                 |
| `UnnecessarySubjectlessWhen`                                                                                | `IntroduceWhenSubject`                                      | Q>D     | both flag the `is` chain, Qodana also flags the `==` chain over a nullable value                                                                          |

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
| `UnnecessaryNotNullOperator`, `UnnecessarySafeCall` | `KotlinDeprecation` (carries compiler diagnostics)     | the Kotlin compiler also reports both; see Rules that repeat compiler warnings                                                                                   |
| `UnsafeCast`                                        | none                                                   | the compiler reports "This cast can never succeed."; see Rules that repeat compiler warnings                                                                     |
| `UnusedUnaryOperator`                               | `UnusedUnaryOperator`, `UnusedExpression`              | Qodana reports the same site under two inspections and the compiler reports "Expression is unused."; excluding one Qodana id would not remove the Qodana finding |

### Rules that only detekt has (80 rules)

No Qodana inspection reported the same defect on any probe of these rules.

| Rule set              | Rules                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| --------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| comments (6)          | `EndOfSentenceFormat`, `KDocReferencesNonPublicProperty`, `OutdatedDocumentation`, `UndocumentedPublicClass`, `UndocumentedPublicFunction`, `UndocumentedPublicProperty` (Qodana only has `KDocUnresolvedReference`, a different defect)                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| complexity (7)        | `ComplexCondition`, `CyclomaticComplexMethod`, `LargeClass`, `LongMethod`, `LongParameterList`, `NestedBlockDepth`, `TooManyFunctions`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| coroutines (2)        | `InjectDispatcher`, `SuspendFunWithFlowReturnType` (not probed: no module has kotlinx.coroutines, and the performed Qodana inspections have no twin)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| empty-blocks (4)      | `EmptyCatchBlock`, `EmptyFinallyBlock`, `EmptyKotlinFile`, `EmptyTryBlock`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| exceptions (11)       | `ErrorUsageWithThrowable`, `ExceptionRaisedInUnexpectedLocation`, `InstanceOfCheckForException`, `PrintStackTrace`, `RethrowCaughtException`, `SwallowedException`, `ThrowingExceptionFromFinally`, `ThrowingExceptionsWithoutMessageOrCause`, `ThrowingNewInstanceOfSameException`, `TooGenericExceptionCaught`, `TooGenericExceptionThrown`                                                                                                                                                                                                                                                                                                                                       |
| naming (3)            | `MatchingDeclarationName`, `MemberNameEqualsClassName`, `NoNameShadowing`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           |
| performance (2)       | `SpreadOperator`, `UnnecessaryTemporaryInstantiation`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| potential-bugs (9)    | `EqualsAlwaysReturnsTrueOrFalse`, `EqualsWithHashCodeUseSameFields` (`EqualsOrHashCode` stayed silent), `ExplicitGarbageCollectionCall`, `IgnoredJavaDefaultMethod` (`JavaDefaultMethodsNotOverriddenByDelegation` stayed silent), `IgnoredReturnValue`, `ImplicitDefaultLocale`, `MissingSuperCall`, `UnreachableCatchBlock`, `UnsafeCallOnNullableType`                                                                                                                                                                                                                                                                                                                           |
| standard-library (15) | `ArrayPrimitive`, `DoubleMutabilityForCollection`, `ForEachOnRange`, `IteratorHasNextCallsNextMethod`, `IteratorNotThrowingNoSuchElementException`, `MapGetWithNotNullAssertionOperator`, `RedundantHigherOrderMapUsage`, `UnnecessaryApply`, `UseAnyOrNoneInsteadOfFind`, `UseCheckNotNull`, `UseCheckOrError`, `UseEmptyCounterpart` (only `KotlinArrayToString` reported the probe, on the `arrayOf` line, a different defect), `UseOrEmpty`, `UseRequire`, `UseRequireNotNull`                                                                                                                                                                                                  |
| style (21)            | `AbstractClassCanBeConcreteClass`, `AbstractClassCanBeInterface`, `CollapseAnnotationUseSiteTargets`, `DestructuringDeclarationWithTooManyEntries`, `ExplicitItLambdaMultipleParameters`, `ForbiddenComment`, `ForbiddenVoid`, `FunctionOnlyReturningConstant`, `LoopWithTooManyJumpStatements`, `MagicNumber`, `MaxLineLength`, `NestedClassesVisibility`, `NewLineAtEndOfFile`, `ReturnCount`, `SerialVersionUIDInSerializableClass`, `StringShouldBeRawString` (only `MayBeConstant` reported the probe, for the constant and not for the escapes), `ThrowsCount`, `UnnecessaryChainedSafeCall`, `UnnecessaryInheritance`, `UtilityClassWithPublicConstructor`, `WildcardImport` |

### Qodana-only inspections

Of the 238 Kotlin inspections that ran on 2026-11-28, about 190 have no detekt twin. They stay as they are: the Kotlin
probable-bug inspections (`KotlinConstantConditions`, `KDocUnresolvedReference`, `VariableNeverRead`,
`ThrowableNotThrown`), the redundant-construct inspections, the style inspections (`ConvertCallChainIntoSequence`,
`TrailingComma`), 15 coroutine inspections, the Java-interop, migration and deprecation checks, the JVM and UAST checks
(`UnstableApiUsage`, `removal`, `JUnitMalformedDeclaration`, the logging checks), the Gradle best-practice inspections,
`RedundantSuppression`, the EditorConfig, XML, JSON, RegExp and properties inspections, and the five Axon inspections.
The rules that detekt 2.0.0-alpha.7 activated on 2026-12-07 gave further inspections a detekt twin
(`KotlinUnusedImport` among them), so the figure is the one measured on 2026-11-28.

### Corpus notes

Overlapping rules stay in both gates. Where the corpus of 2026-12-07 differs from what was expected, the observed
verdict stands:

- `EqualsWithHashCodeUseSameFields` could overlap in part with `EqualsOrHashCode`. The inspection only checks that both
  methods exist, so on a class that has both it reports nothing, and the rule is detekt-only on the probe. A partial
  overlap would need a probe of a class with one method, which `EqualsWithHashCodeExist` and `EqualsOrHashCode` already
  cover.
- `IgnoredJavaDefaultMethod` could have the twin `JavaDefaultMethodsNotOverriddenByDelegation`. The inspection is
  enabled in the effective profile and ran, but reported nothing on a delegation to a `Comparator`. No other probe form
  was tried, so the twin is not shown, and the rule counts as detekt-only. The default of the inspection on the Kotlin
  JVM-default mode was not investigated.
- `AvoidDollarLiteralInterpolation` could meet three Qodana inspections. Two fired, on one form each, and
  `RedundantInterpolationPrefix` did not fire on the multi-dollar probe.
- The twin of `UnnecessaryCompanionObjectAccess` is `RedundantCompanionReference`. Qodana's
  `RemoveRedundantQualifierName` and `SameReturnValue` also reported the probe, but they report other aspects of the
  same lines and are not twins.

On the re-run, no verdict of a retained rule changed, and none of the Qodana inspections that the tables cite changed
its findings on the 96 probes that both corpora share. Four observations belong to the record:

- The `DestructuringDeclarationWithTooManyEntries` probe was adjusted, as CD-2a says, and Qodana was not run on the
  adjusted form. The rule is detekt-only, and Qodana reported nothing on the four-entry form of both corpora.
- With alpha.7, `UnusedParameter` also reports an unused constructor parameter (`class C(a: Int)`), which alpha.6
  reported as `UnusedPrivateProperty`. The Q>D verdict of the `UnusedPrivate*`, `UnusedParameter` row holds, because
  Qodana's `UnusedSymbol` still reports that form and more.
- The default-active `RedundantConstructorKeyword` also reports the `class B constructor()` form of the
  `EmptyDefaultConstructor` probe, next to `EmptyDefaultConstructor`. The EXACT verdict of that row holds.
- The `Annotator` and `UnusedSymbol` findings of eight shared probes differ in the report of an unused first declaration
  of the file (for example the class of the `EqualsWithHashCodeExist` probe). The cited rows concern private members and
  parameters, which are unchanged, and the cause was not investigated.
