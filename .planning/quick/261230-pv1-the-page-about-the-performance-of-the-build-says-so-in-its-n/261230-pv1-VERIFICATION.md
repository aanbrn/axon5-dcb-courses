---
phase: quick-261230-pv1
verified: 2026-12-30T13:08:50Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".planning/codebase/CONCERNS.md"
  - ".planning/codebase/STACK.md"
  - ".planning/codebase/STRUCTURE.md"
  - ".planning/quick/261230-pv1-the-page-about-the-performance-of-the-build-says-so-in-its-n/261230-pv1-PLAN.md"
  - ".planning/quick/261230-pv1-the-page-about-the-performance-of-the-build-says-so-in-its-n/261230-pv1-SUMMARY.md"
  - "build-performance.scenarios"
  - "docs/build-performance.md"
covered_digest: "v4:sha256:725e4864fa91f3a84ef55aa36bf05df693dbcdfcffb90b4f20f0a7ab27bba090"
behavior_unverified: 0
overrides_applied: 0
---

# Quick task 261230-pv1: Verification Report

**Goal:** The page about the performance of the build says so in its name, `docs/build-performance.md`, and so does its
scenario file, `build-performance.scenarios`, and nothing live names the old files.

**Verified:** 2026-12-30T13:08:50Z on HEAD `2d1043bf`, change `git diff -M 72303aea 8b5dc814`
plus commit `2d1043bf`; rechecked on `6f6b4752` after the merge of `main`
**Status:** passed, with one warning on text that the change did not write
**Re-verification:** Initial verification, updated in place for `2d1043bf` and `6f6b4752`

## Goal Achievement

### Observable Truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | The page and the scenario file carry the new names | VERIFIED | Both new files exist, `docs/performance.md` and `performance.scenarios` are gone; `e194ec10` names exactly the planned files |
| 2 | The command of the page reads the renamed file and resolves the same four scenarios | VERIFIED | Command extracted from the page, run with `--dump-scenarios`, against `72303aea:performance.scenarios`: both exit 0, 47 lines each, `clean_build`, `noop_build`, `abi_change`, `config_cache_hit`, empty `diff`. No benchmark ran, no `profile-out` or `gradle-user-home` appeared |
| 3 | Spotless still checks the scenario file, and the lint steps for links, prose and spelling pass | VERIFIED | `courses.formatting.gradle.kts:182` selects `**/*.scenarios` and `.editorconfig:41` keeps its section; `spotlessCheck` BUILD SUCCESSFUL (its check tasks were UP-TO-DATE); lint 9 of 9 steps passed |
| 4 | No live text names the old files | VERIFIED | No hit outside `.planning`; inside it, outside history, only `.planning/STATE.md:170`, which the orchestrator removes. The three map documents name the new files on HEAD |
| 5 | Only names, the shortened header and the sentence on test forks changed, and `2d1043bf` then shortened the lead sentence of the speed-ups | VERIFIED | Whole diff read: names in the page (2 lines) and the map documents, 3 header comment lines removed and 1 shortened in the scenario file, 1 bullet rewritten; the scenario blocks are untouched. `2d1043bf` changes one line of the page: "and the build fails rather than silently losing one" is gone |
| 6 | The sentence on test forks matches the build scripts | VERIFIED | `courses.kotlin-jvm.gradle.kts:34-37` gives every `Test` task half of the processors (at least 1); `courses.test-suites.gradle.kts:93,104` sets 1 for `componentTest` and `integrationTest`; no module build script overrides `architectureTest`; `build-logic` has no unit or architecture test sources, so "of the modules" leaves nothing false |

Truth 6 on runtime order: the override wins over the earlier `configureEach`. `TestSuitesFunctionalTest.kt:182-196`
asserts `FORKS componentTest=1` and `FORKS integrationTest=1`; it was read, not run.

**Score:** 6/6 (0 present, behavior-unverified)

### Required Artifacts and Key Links

| Artifact or link | Status | Details |
| ---------------- | ------ | ------- |
| `docs/build-performance.md` | VERIFIED | Title `# Build performance` |
| `build-performance.scenarios` | VERIFIED | Four blocks |
| Page to scenario file (`--scenario-file`, page line 12) | WIRED | Exercised by truth 2 |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Same scenarios before and after | `gradle-profiler ... --dump-scenarios`, then `diff` | identical | PASS |
| Format check | `./gradlew spotlessCheck --no-daemon --no-watch-fs` | BUILD SUCCESSFUL, on `2d1043bf` with `spotlessPrettierCheck` executed | PASS |
| Lint on the changed files | `scripts/lint.sh editorconfig reuse typos vale latin-script claude-md claude-md-citations link-cycles link-anchors` | 9 passed on `09a4af7b`; the 7 that read the page (all but the two `claude-md` steps) passed again on `2d1043bf`; 5 Vale warnings in files this task did not change | PASS |

### Requirements Coverage

| Requirement | Status | Evidence |
| ----------- | ------ | -------- |
| INFRA-10 ("build performance tracked with gradle-profiler scenarios") | SATISFIED for this task | The scenarios resolve under the new name |

### Review Questions of ADR-0029

Asked about the whole page, the whole scenario file, the three map documents and the closed todo.

| Question | Result |
| -------- | ------ |
| 1, one purpose | Yes for all |
| 2, one owner, no copy | **No** for the page with the scenario file (W1). The map documents retell decisions elsewhere in them, not in the changed lines; the pending todo `2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md` covers ADR retellings |
| 3, links one way | Yes. The scenario file no longer points back to the page; the page links only to gradle-profiler |
| 4, name states the purpose | Yes. Both new names say "build" |
| 5, place | Yes. The rename moves neither file to another directory: the page stays beside `local-runtime.md` and `tooling.md`, the scenario file in the root, from which the command runs. Nothing links to the page, before or after |

### Warnings

It does not block the goal, and the change did not introduce it.

**W1. The page and the scenario file say the same thing twice (ADR-0029 question 2).**
`docs/build-performance.md:25-30`, columns "Tasks" and "What it measures", retells the `tasks` lines and the block
comments of `build-performance.scenarios` (lines 4-5, 14, 21-22, 30-31 and each `tasks =`). A change of a scenario
leaves the page wrong unnoticed. The plan's "The rest passes" missed it. Fix: give each fact one owner, for example keep
what a scenario measures on one side only. It stays open in the pending todo
`2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md:37`.

### Closed Findings

**W2, withdrawn: the page is right about the collector.** `gradle.properties:9` does not name it, but the Kotlin daemon
gets it anyway: each of the 221 Kotlin daemon logs in the temporary directory of this machine that records its JVM
arguments has `-XX:+UseParallelGC`, at every heap size, 2.5.0 daemons with `-Xmx1g` of 2026-12-30 among them. No log was
tied to a build of this repository, and where Kotlin adds the option was not found.

**W3, fixed in `2d1043bf`.** `docs/build-performance.md:34` now reads "Each of these is a deliberate choice." and
promises no guard.

### After the Merge of `main` (`6f6b4752`)

`git diff 54adfb15 6f6b4752` on the covered files changes `CONCERNS.md` (line references to `ci.yml`) and one line of
`STRUCTURE.md` ("composite actions"). Neither touches a line of this task. A search of `6f6b4752` outside the planning
history finds the old file names only in `.planning/STATE.md:170`, as before. Truths 1 to 6 stand; the commands and
checks above were not run again.

### Anti-Patterns

| File | Pattern | Severity | Impact |
| ---- | ------- | -------- | ------ |
| `.planning/STATE.md:170` | Link to the todo's old pending path | Info | Known, the orchestrator removes the row |
| `.planning/codebase/CONCERNS.md:11` | The words `TODO`, `FIXME`, `XXX` | Info | Prose about markers in an unchanged line, not a debt marker |

### Not Checked

- The whole lint of this HEAD (another process runs it), Qodana, `./gradlew build` and the functional tests.
- The claim of the plan and the todo that nothing on GitHub or in the OpenSSF Best Practices entry names the old files
  (no network calls).
- No `.env` file was opened.

### Human Verification Required

None.

---

_Verified: 2026-12-30T13:08:50Z_
_Verifier: Claude (gsd-verifier)_
