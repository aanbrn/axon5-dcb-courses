---
phase: quick-261223-nj3
plan: 01
subsystem: tooling
tags: [kotlin-compiler, psi, gradle-worker, detekt, suppressions, build-logic]

requires: []
provides:
  - "The Kotlin compiler front end as the only lexer and suppression parser of the repository"
  - "StaleSuppressionManifest as the one owner of the manifest format"
  - "Array forms and bare rule-set ids covered by all four suppression checks"
affects: [build-logic, code-rules, checkStaleSuppressions, work plan unit E3]

actuals:
  tokens: 32447
  tasks: 3
  commits: 7

commits: 7
plan_head_before: 000fd8725632960d11acd1768db832ae3f6d4673
plan_head_after: 85a2dcbad8cd3e960b510bdd4e04d3a33ed106f0

tech-stack:
  added: [kotlin-compiler-embeddable]
  patterns:
    - "One thin adapter per build sets the compiler up; its opt-ins are the visible break point of a Kotlin upgrade"
    - "build-logic loads the compiler only in a classloader-isolated Gradle worker"

key-files:
  created:
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/KotlinSourceParser.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/DetektRuleCatalogue.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionManifest.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/SuppressionSites.kt
    - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/KotlinSourceParser.kt
  modified:
    - build-logic/build.gradle.kts
    - build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionVariants.kt
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt
    - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/KotlinCodeView.kt
    - tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/SuppressAnnotation.kt
    - tooling/code-rules/build.gradle.kts
    - gradle/libs.versions.toml

key-decisions:
  - "The compiler is on the compile classpath of build-logic through a configuration of its own, not compileOnly, so the accessor generation never loads it"
  - "The stale-suppression worker parses only sources that mention Suppress"
  - "detekt's matching is followed for a bare rule-set id and for the detekt prefix in any letter case"

patterns-established:
  - "A Kotlin source is read through the compiler: KotlinLexer for a masked view, PSI for annotations"

requirements-completed: [INFRA-09, INFRA-10, INFRA-12, TEST-13, AIDEV-06]

duration: "Three executor runs from 2026-12-23 to 2026-12-25"
completed: 2026-12-25
status: complete
---

# Quick task 261223-nj3: the Kotlin compiler front end replaces the hand-written lexers

The compiler's PSI finds suppressions and its `KotlinLexer` builds the masked view in both builds, so all four
suppression checks now see the array forms, and the two stale-suppression tasks share one manifest type.

## Checkpoint answer

The author answered the Task 1 checkpoint with `approved`. The dispatch of Task 2 added the `Suppress` text filter,
asked for the Kotlin Gradle plugin warning about `kotlin-compiler-embeddable` to be removed, and granted both
permissions: (a) the `git mv` of `DetektSuppressionSites.kt` and (b) one site entry in
`docs/upstream/0016-detekt-compiler-plugins.md`. Task 2 used both.

The dispatch of Task 3 says that neither grant was given in its conversation. Task 3 therefore did no rename and edited
no line that needs a grant, and it left the work of Task 2 as it was. **The orchestrator should confirm both grants
before the pull request merges.**

The sites file has the name `SuppressionSites.kt`.

## Probe numbers

Details are in [261223-nj3-PROBE.md](261223-nj3-PROBE.md). The committed code with the text filter:

| Forced run            | All modules, warm | One module, warm | Daemon RSS     | Metaspace used |
| --------------------- | ----------------- | ---------------- | -------------- | -------------- |
| Old code              | 1.0 to 1.2 s      | 0.7 s            | 515 to 637 MiB | 65 to 66 MB    |
| Probe, filter variant | 1.6 s             | 0.7 s            | 770 MiB        | 135 MB         |
| Committed filter      | 1.3 to 1.4 s      | 0.6 s            | 788 MiB        | about 131 MiB  |

The configuration cache stores and reuses an entry with isolated projects on.

## Commits

| Task | Commit     | Subject                                                                                 |
| ---- | ---------- | --------------------------------------------------------------------------------------- |
| 1    | `94a2926b` | feat: find detekt suppressions through the compiler in an isolated worker               |
| 1    | `12a3a22f` | docs: record the probe of the compiler front end                                        |
| 2    | `8756766c` | fix: keep the compiler off the classpath of the accessor generation                     |
| 2    | `4368e02f` | perf: parse only the sources that mention Suppress                                      |
| 2    | `0de85eff` | refactor: give the stale-suppression manifest, sites and catalogue their own owners     |
| 3    | `11baa3df` | refactor: read suppressions and the masked view through the compiler front end          |
| 3    | `85a2dcba` | style: destructure the annotation in the new parser tests                               |

## Equivalence (D-10)

- **Manifests:** all 42 module manifests equal the ones the old code wrote at `000fd872`, checked after Tasks 1 and 2.
- **View and parser:** a temporary test, never committed, ran the merge-base `KotlinCodeView` and `SuppressAnnotation`
  beside the new ones over 257 files (233 Kotlin sources and 24 scripts), with and without `SuppressWarnings`.
- **Result:** 0 mask differences, 17 annotations from the old parser and 17 from the new one, 0 array forms and 0 other
  differences.
- **A shape outside the repository:** `return @Suppress("A") x` is no longer read as an annotation. The compiler parses
  it as the labeled return `return@Suppress` with a syntax error, so a compiling source cannot hold a suppression there.
- **Catalogues:** `generateCatalogues` writes no diff.

## Gate results

All gates of the Task 3 verify block pass. Gates 1 to 9 ran on `11baa3df`; the contract-test gate and the four
suppression checks ran again on `85a2dcba`, and Qodana, lint, the process gate and the allowlist ran on `85a2dcba`.

- `:code-rules:check`, `:architecture-rules:check` and `build`: pass.
- No hand-written lexer or annotation regex is left; three adapter files import the compiler.
- `KotlinCodeViewTest` is unchanged; `SuppressAnnotationTest` lost no line and gained 35.
- The four suppression checks pass by name.
- The stack map, its regenerated copy and the completed lexer todo: pass.
- Qodana: 0 problems (the first run on `11baa3df` found 2, fixed by `85a2dcba`).
- `scripts/lint.sh`: 18 of 18 steps passed, none skipped.
- Process gate and lane allowlist: pass, clean tree.

## Line citations of pending todos (D-12)

One range is admitted as changed on purpose: `courses.kotlin-library.gradle.kts:64-192` (merge base `64-177`) in the
todo that renames `courses.kotlin-library`.

## Deviations from Plan

1. **The compiler is not `compileOnly` in build-logic (D-02).** With `compileOnly` the Kotlin Gradle plugin warned that
   the compiler was in the build classpath. A non-transitive `suppressionCompiler` configuration is prepended to the
   main compile classpath after the plugin is applied. This relies on Gradle 9.9.4 capturing that classpath for the
   accessor generation when `kotlin-dsl` is applied, so a Gradle upgrade could bring the warning back. The compiler has
   to stand first, because the Kotlin Gradle plugin jar carries relocated copies of compiler classes.
2. **[Rule 1] The planted `.kts` case uses another shape.** The plan names an annotated argument of a top-level call. The
   `.kt` grammar finds that one too, through its error recovery, so it cannot show that a script is read as a script.
   The cases use an annotated expression in a lambda with a parameter, which only the script grammar reads.
3. **Two governed files were first edited by script.** In Task 2, `StaleSuppressionVariants.kt` and
   `StaleSuppressionCheck.kt` were changed with Python scripts instead of the Edit and Write tools. Both were then
   written in full with the Write tool with the same content; `4368e02f` was made from the script edit.
4. **The process gate of Tasks 1 and 2** identified workers by their parent process instead of their working directory,
   as the orchestrator asked. Task 3 ran both forms.
5. **Lint ran after the fix commit `85a2dcba`, not before it.** It passed on that commit.

## Processes

Task 3 started no probe daemon. A Gradle daemon (pid 35988, started 2026-12-25 07:17 by a build, during Task 3) and its
Kotlin compile daemon (pid 37399) were left running: they are the shared daemons of `gradle.properties`, which other
work may use. No daemon was killed and no `./gradlew --stop` ran.

## Known Stubs

None.

## Hand-offs for the orchestrator

- The pull request touches governed paths and needs the `governance-approved` label.
- Mark unit E3 done in the work plan.
- Confirm the grants of the `git mv` and of the UP-0016 entry (see Checkpoint answer). The entry is already in the
  record, in `0de85eff`.
- `STATE.md` and `ROADMAP.md` were not touched.

## Self-Check: PASSED

The five created files exist, and the seven commits are ancestors of the branch head.
