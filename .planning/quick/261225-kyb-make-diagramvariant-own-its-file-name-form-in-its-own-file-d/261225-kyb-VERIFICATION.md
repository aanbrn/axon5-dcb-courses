---
phase: quick-261225-kyb
verified: 2026-12-25T12:06:15Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".planning/quick/261225-kyb-make-diagramvariant-own-its-file-name-form-in-its-own-file-d/261225-kyb-PLAN.md"
  - ".planning/quick/261225-kyb-make-diagramvariant-own-its-file-name-form-in-its-own-file-d/261225-kyb-SUMMARY.md"
  - "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt"
  - "build-logic/src/main/kotlin/courses.root.gradle.kts"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramVariant.kt"
  - "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt"
  - "docs/adr/0017-diagrams-rendered-to-svg.md"
covered_digest: "v4:sha256:51bb500422ab9d5769f2c3020d4651457231a15353398c9b619f1e44e837845e"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261225-kyb Verification Report

**Item goal:** Make `DiagramVariant` own its file-name form in its own file: `DiagramVariant.kt` is the only place that
knows the light and dark SVG names of a diagram source, and the diagram code uses it, proven by its tests and by
`checkDiagrams` passing.

**Verified:** 2026-12-25T12:06:15Z, on HEAD `468d58bd` (item commit `0e63796c`)
**Status:** passed
**Re-verification:** No, initial verification

The description says that `DiagramStamp.kt` uses `DiagramVariant`. Planning decision 5 of the PLAN records against it:
a stamp knows hashes and an image and no file name. This counts as the goal, and the code matches the decision.

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
|---|-------|--------|----------|
| 1 | `DiagramVariant.kt` is the only main source of build-logic that writes the light and dark SVG names, in code and KDoc | VERIFIED | The grep gate of the PLAN returns that one file. `git grep -nE 'light\|dark' build-logic/src/main` finds elsewhere only the prose "a light and a dark SVG", no file name |
| 2 | `DiagramStamp.kt` holds only the stamp and the stamped SVG, and no file names | VERIFIED | The file declares `DiagramStamp` and `StampedSvg` only; the enum and `import java.io.File` are gone |
| 3 | `checkDiagrams` reports a light and a dark SVG without a source, each naming the missing `.mmd` | VERIFIED | The extended test passes on HEAD. In a scratch clone, dropping `DARK` from the include patterns, and separately from `DiagramVariant.of`, each fails exactly that one test of 17 |
| 4 | Both tasks and the file patterns of `courses.root` get the names from `DiagramVariant` | VERIFIED | `CheckDiagrams.kt` uses `SOURCE_EXTENSION`, `fileFor`, `of` and `sourceOf`; `RenderDiagrams.kt:68` and `:98` use `fileFor`; `courses.root.gradle.kts:254-260` derives the patterns |
| 5 | Why drift is judged by stamps stands in ADR-0017 alone | VERIFIED | `DiagramStamp.kt:12-13` cites ADR-0017, both tasks link `[DiagramStamp]`, and no KDoc of the package gives the reason |
| 6 | Every other case of `DiagramsFunctionalTest` passes unchanged, and `checkDiagrams` passes on the repository | VERIFIED | The diff of the test touches one case. 17 tests, 0 failures, 0 skipped. `checkDiagrams` ran and passed in the lane with `--rerun` |

**Score:** 6/6 truths verified (0 present, behavior-unverified)

### Required Artifacts and Key Links

`gsd-tools query verify.artifacts` returned 2/2 passed, and `verify.key-links` returned 3/3 verified (`CheckDiagrams`,
`RenderDiagrams` and `courses.root` to `DiagramVariant`). All are used by a running task, as the tests above show.

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
|----------|---------|--------|--------|
| Diagrams of the repository are fresh | `./gradlew checkDiagrams --rerun` in the lane | task executed, no failure | PASS |
| The 17 cases of the class | `:build-logic:functionalTest --rerun --tests '*DiagramsFunctionalTest'` in a scratch clone of HEAD | `BUILD SUCCESSFUL in 2m 12s`, 17/0/0 | PASS |
| Guard: `DARK` missing from the include patterns | same, planted fault in the clone | 17 tests, 1 failed | PASS |
| Guard: `DARK` missing from `DiagramVariant.of` | same, planted fault in the clone | 17 tests, 1 failed | PASS |
| Broad checks on HEAD | `./gradlew build`, run by the orchestrator (`e4-build.log`) | `build rc 0` | PASS |

The first focused test run, in the lane itself, failed with `NoSuchFileException` on
`build-logic/build/test-results/functionalTest/binary/in-progress-results-generic.bin`. Other Gradle builds used the
lane at that time, so the run was repeated in an isolated clone. This is not a fault of the item.

No probes are declared or apply. Qodana and `scripts/lint.sh` belong to the orchestrator and were not run.

### Requirements Coverage

| Requirement | Status | Evidence |
|-------------|--------|----------|
| INFRA-12 | SATISFIED | build-logic stays KDoc-documented and covered by TestKit tests; `build` passes with its detekt and Dokka checks |

### ADR-0029 Review Questions and Second Copies

None of these blocks the goal. No debt marker (`TBD`, `FIXME`, `XXX`, `TODO`, `HACK`) is in the changed files.

| File | Finding | Severity |
|------|---------|----------|
| `build-logic/.../diagrams/RenderDiagrams.kt:28-29` | Question 3: the KDoc mentions `checkDiagrams`, while `CheckDiagrams` uses the task name `renderDiagrams` in its fix hint, so the two mention each other. The sentence predates the item; the PLAN answers "yes" | Warning (judgement) |
| `build-logic/src/main/kotlin/courses.root.gradle.kts:248-252` | Question 2: the comment restates what `checkDiagrams` fails on and what `renderDiagrams` needs, which the KDoc of the two tasks owns. Predates the item | Warning |
| `courses.root.gradle.kts:248,267,276`, `CheckDiagrams.kt:111`, `RenderDiagrams.kt:46`, `DiagramStamp.kt:11,17,72` | The source extension `.mmd` is still written in comments, KDoc and messages beside `SOURCE_EXTENSION`. The goal is about the SVG names, so it is met | Info |
| `backend/architecture-rules/.../EventModelPageArchitectureTest.kt:77,105,106` | `.mmd` copies that the list of the SUMMARY does not name (it names lines 23, 155-157 and 274). The backend cannot read build-logic | Info |
| `docs/templates/event-model-slice.md:12-14` | Restates the reason of ADR-0017; already owned by the pending todo "Link the generated catalogues from the Event Model pages" | Info |

The SVG name form outside build-logic (`_typos.toml:34-35`, `.editorconfig-checker.json:12`,
`EventModelPageArchitectureTest.kt`, the template and the pages, ADR-0017, the codebase map) is listed in the SUMMARY.
The shifted line citations that the SUMMARY lists match the files at HEAD.

### Human Verification Required

None.

### Gaps Summary

No gaps. The name form of the two SVG variants has one owner in build-logic, the check, the renderer and the plugin use
it, and the extended test catches a variant that falls out of either path.

---

_Verified: 2026-12-25T12:06:15Z_
_Verifier: Claude (gsd-verifier)_
