---
phase: quick-261225-usv
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/KoverXmlReport.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/Ratio.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageMeasurement.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageSummary.kt
  - build-logic/src/main/kotlin/courses.coverage.gradle.kts
  - .planning/todos/completed/2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md
  - .planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md
files_deleted:
  - .planning/todos/pending/2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md
autonomous: true
requirements: [TEST-08, INFRA-12]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 2
  confidence: high

must_haves:
  truths:
    - "`CoverageTiers.kt` holds only the policy: the four bounds, the high-tier patterns, the exclusions with their reasons and the rules for changing them. It has no import and no function, and no bound, pattern or reason changed"
    - "`KoverXmlReport` is the only code that knows the format of the Kover XML report, and the only file of the coverage package that uses `parseSecurely`"
    - "`CoverageMeasurement` is the only code that decides which class counts toward which scope, and it takes every bound and pattern from `CoverageTiers`"
    - "`CoverageTiersCheck` and `CoverageSummary` each have a file of their own, which also holds the text that only this task writes"
    - "The comment of `courses.coverage.gradle.kts` names the two scopes and cites `CoverageTiers`; it states no bound, no exclusion and no rule of the policy"
    - "The coverage gate behaves as before: the ten tests of `CoverageTiersFunctionalTest` pass unchanged, and `koverVerify` and `checkCoverageTiers` pass on the merged report of the backend"
    - "Every file of the coverage package is governed as before, because the entry `coverage/**` of `governance/governed-paths.txt` and its ask rule cover the new files"
  artifacts:
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt"
      provides: "The coverage policy"
      contains: "object CoverageTiers {"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/KoverXmlReport.kt"
      provides: "The reader of the Kover XML report and the counts of one class"
      contains: "internal object KoverXmlReport {"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/Ratio.kt"
      provides: "The count of covered and missed units that the reader, the measurement and both tasks share"
      contains: "internal data class Ratio("
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageMeasurement.kt"
      provides: "The measurement of both scopes against the policy"
      contains: "internal object CoverageMeasurement {"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt"
      provides: "The task that fails on a breached bound, with its messages"
      contains: "abstract class CoverageTiersCheck : DefaultTask()"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageSummary.kt"
      provides: "The task that writes the coverage table, with the rendering of the table"
      contains: "abstract class CoverageSummary : DefaultTask()"
    - path: "build-logic/src/main/kotlin/courses.coverage.gradle.kts"
      provides: "The plugin that applies the policy"
      contains: "`CoverageTiers` is the coverage policy"
  key_links:
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageMeasurement.kt"
      via: "the task action measures the classes that KoverXmlReport reads"
      pattern: "CoverageMeasurement\\.measure\\(KoverXmlReport\\.readClasses\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageSummary.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageMeasurement.kt"
      via: "the task action measures the classes that KoverXmlReport reads"
      pattern: "CoverageMeasurement\\.measure\\(KoverXmlReport\\.readClasses\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageMeasurement.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt"
      via: "the exclusions, the high-tier patterns and the four bounds"
      pattern: "CoverageTiers\\.(EXCLUDED_CLASSES|HIGH_TIER_CLASSES|ALL_LINE|ALL_BRANCH|HIGH_LINE|HIGH_BRANCH)"
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/KoverXmlReport.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/SecureXml.kt"
      via: "imports of parseSecurely and childElements"
      pattern: "import io\\.github\\.aanbrn\\.courses\\.buildlogic\\.parseSecurely"
    - from: "build-logic/src/main/kotlin/courses.coverage.gradle.kts"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt"
      via: "the Kover filter and the bounds of the whole-backend rule"
      pattern: "CoverageTiers\\.(EXCLUDED_CLASSES\\.keys|ALL_LINE|ALL_BRANCH)"
---

<objective>
Make `CoverageTiers.kt` hold what its name says, the coverage policy. Today the file also reads the Kover XML report,
measures the two scopes, renders the summary and the violations, and holds two task classes, and the comment of its
plugin repeats the bounds and most of the rules (questions 1, 2 and 4 of ADR-0029, audit item T-68).

Purpose: a reader who asks for a bound, an exclusion or a coverage rule finds one short file, and a change of the report
format, the measurement or a task touches the file named after it.

Output: five new files next to a reduced `CoverageTiers.kt`, a plugin comment that cites the policy instead of copying
it, and the closed todo. The coverage gate, its messages, its tables and its task names stay as they are.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md
@.claude/skills/verify-before-commit/SKILL.md
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt
@build-logic/src/main/kotlin/courses.coverage.gradle.kts

A quick item has no CONTEXT.md, so the decisions below are the planning decisions of this plan, taken at b016fc60, the
base of the lane branch. Line numbers of `CoverageTiers.kt` and of the plugin are those of that commit.

Planning built the change of both tasks on a scratch clone of b016fc60. `:build-logic:check` and `checkClaudeAskRules`
passed. Two comments were reworded after that run, and `spotlessCheck`, detekt, Dokka, the coverage tests and every gate
that reads files passed on the final text. The old and the new tasks ran on the same two Kover reports, one that meets
every bound and one with planted breaches: the summary tables, the violation files and the failure message were
byte-identical. Two planted faults, a reader that keeps the slashes of the class names and a measurement that skips the
exclusions, failed four tests and one test of `CoverageTiersFunctionalTest`, so the tests do cover the moved code. The
root `build` and Qodana did not run in planning.
</context>

<planning_decisions>
1. **`CoverageTiers.kt` keeps the bounds, the patterns, the reasons and the rules, and nothing that runs.** The matcher
   of the patterns (`matchesAny`, `glob`) goes to the measurement, its only user. The object stays public, as today.
2. **`KoverXmlReport.kt` holds the reader and `ClassCoverage`, what it reads.** The reader turns the slashes of the
   report into dots, so the matcher stops doing it a second time: the format of the report has one owner.
3. **`CoverageMeasurement.kt` holds `measure` and `ScopeCoverage`, what it returns.** It applies the exclusions before
   the tier patterns, as today.
4. **`Ratio` gets a file of its own, unchanged.** The reader, the measurement and both tasks use it, so in any of their
   files it would be a second purpose, and three of the four would depend on a file named after something else.
5. **The table goes to `CoverageSummary` and the violations go to `CoverageTiersCheck`, as private functions.** Each
   text has exactly one user. A shared renderer would have no second caller.
6. **The new types and objects are `internal`**, like the other helpers of build-logic. Only the two task classes, which
   a build script registers by type, stay public.
7. **Each rule moves to one owner.** `CoverageTiers` takes from the plugin the reason why no exclusion annotation exists
   and the rule that coverage is never bought with tests that assert nothing. `CoverageTiersCheck` alone says why it
   exists next to `koverVerify` (a Kover rule carries no class filter) and that a scope without an executed line fails.
   `CoverageMeasurement` alone says that the exclusions are applied again after the filter of Kover. `CoverageTiers`
   stops naming its users. The test levels belong to ADR-0010, which the plugin cites instead of listing them.
8. **No new test and no moved test.** `CoverageTiersFunctionalTest` drives both tasks through real builds and names no
   internal type, so an unchanged test is the right proof of a move.
9. **Governance needs no edit.** The new files lie under the entry `coverage/**` of `governance/governed-paths.txt`
   (line 196), its ask rule in `.claude/settings.json` (line 58) and the exception in `.gitignore` (lines 117-118), so
   no governed policy loses its protection. The changed files are governed, so the merge asks the author and the pull
   request needs the `governance-approved` label.
10. **One code commit.** A commit between the steps would hold a rule twice or a type without an owner, and every commit
    that touches these sources reruns the whole TestKit suite. Five of the seven files are moves out of one.
11. **The pending todo about shared helper functions is repointed here.** Its citation of `CoverageTiers.kt:277-280`
    names code that this item moves. The todo is no hot file, and `files_modified` lists it, so the batch sees an
    overlap with another item.

Review questions of ADR-0029 for each whole artifact after the change:

| Artifact | Answers |
|---|---|
| `CoverageTiers.kt`, `KoverXmlReport.kt`, `Ratio.kt`, `CoverageMeasurement.kt` | yes to all four |
| `CoverageTiersCheck.kt`, `CoverageSummary.kt` | questions 1, 3 and 4 yes; question 2 no for the lines that create the directory of the output file and write it, which the tasks of build-logic copy. The pending todo "Share one helper file for build-logic task reports and file reads" owns that fix for every task |
| `courses.coverage.gradle.kts` | yes to all four: it applies the policy, and its comment cites the owners |

Dependencies run one way: the plugin uses the tasks and the policy, the tasks use the measurement and the reader, the
measurement uses the policy and what the reader returns, and `Ratio` and `CoverageTiers` use none of them.
</planning_decisions>

<follow_up_places>
Follow-up places. These lines lie in hot files, so the executor changes none of them and copies this list into the
SUMMARY. One follow-up task applies them after both lanes merge. Nothing here breaks the build.

- `governance/governed-paths.txt:191-194`: the comment above the coverage entries says that `courses.coverage` "lists
  the excluded classes", which only `CoverageTiers` does, and that an edit to "either" of two files can weaken the gate.
  Needed: `courses.coverage` applies the aggregated Kover verification and registers the tier check that `check` and CI
  run; in the coverage package `CoverageTiers` holds the bounds, the high-tier class patterns and the exclusions with
  their reasons, and the other files read the Kover report, measure the scopes and fail the check, so an edit to any one
  of them alone can lower a bound, add an exclusion, pass without evaluating or drop the tier check while CI stays
  green. The entries on lines 195 and 196 stay.
- `.planning/codebase/STRUCTURE.md:113`: it describes `coverage/` as "the coverage tiers". Needed: the coverage policy,
  the reader and the measurement of the Kover report, and their two tasks.

Checked and still true: `.github/workflows/ci.yml:98-105` and `:156-159` (task names),
`.claude/skills/verify-before-commit/SKILL.md:62` (task names), `docs/adr/0010-test-levels-as-jvm-test-suites.md:60` and
`:88-91`, `.planning/codebase/STACK.md:114-116`, `.planning/codebase/CONVENTIONS.md:43-44` and `:445-449`,
`.planning/codebase/TESTING.md:483-505` and `.gitignore:114-118`. The finished plans, summaries and notes that name
`CoverageTiers.kt` are history and stay. The Pending Todos list of `.planning/STATE.md` still names the closed todo; the
orchestrator regenerates it.
</follow_up_places>

<detector_outcomes>
- API coverage checkpoint: considered; the detector ran over this plan and does not fire (`detected: false`).
- Assumption-delta checkpoint: considered; it does not fire, `assumption-delta scan` returned
  `{"skipped": true, "reason": "phase_unresolved"}`, because a quick item has no ROADMAP section.
- Schema push gate: considered; it does not fire, because no schema file is in scope.
- Security: the `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: Split CoverageTiers.kt by purpose and let the plugin comment cite the policy</name>
  <files>build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/KoverXmlReport.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/Ratio.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageMeasurement.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageSummary.kt, build-logic/src/main/kotlin/courses.coverage.gradle.kts</files>
  <precondition>`docker info` succeeds, because the root build and the coverage report run the integration suite. Without it, halt before the first edit and report.</precondition>
  <read_first>
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt, whole
    - build-logic/src/main/kotlin/courses.coverage.gradle.kts, whole
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersFunctionalTest.kt, whole; it stays as it is
  </read_first>
  <action>
Every file of this task is governed, so change them only with the Write and Edit tools and never run `spotlessApply`;
fix a formatting finding with Edit. When a prompt is declined, stop and report. Move code and KDoc unchanged unless a
step says otherwise. Each new file starts with the SPDX line and the package line of `CoverageTiers.kt`.

1. `KoverXmlReport.kt`: first `ClassCoverage` with its KDoc (lines 230-237), now `internal`; then an `internal object
   KoverXmlReport` with `readClasses` (lines 115-125) and the private `counter` extension (lines 185-189). It imports
   `childElements`, `parseSecurely`, `java.io.File` and `org.w3c.dom.Element`. The KDoc of the object says that it is
   the reader of the XML report that Kover writes, in the JaCoCo XML format: one `class` element per class, each with
   its own `LINE` and `BRANCH` counters, and class names written with slashes. The KDoc of `readClasses` says that it
   reads the coverage of every class of the report and that a missing counter reads as nothing covered and nothing
   missed.
2. `Ratio.kt`: `Ratio` with its KDoc (lines 196-228), now `internal`.
3. `CoverageMeasurement.kt`: first `ScopeCoverage` with its KDoc (lines 239-254), now `internal`; then an `internal
   object CoverageMeasurement` with `measure` (lines 131-138), private `matchesAny` and `glob` (lines 93-109) and the
   private `sumLines` and `sumBranches` (lines 191-193). `measure` reads the exclusions, the tier patterns and the
   four bounds as members of `CoverageTiers`. `matchesAny` matches the class name as it is, without its replacement of
   slashes (decision 2). The KDoc of the object says that it measures the two coverage scopes with the class patterns
   and the bounds of `CoverageTiers`. The KDoc of `measure` says that the whole backend comes first and the high tier
   second, and that Kover removes the excluded classes from its own reports and they are removed again here, so an
   exclusion holds even for a report that was produced without the filter.
4. `CoverageTiersCheck.kt`: the task class with its KDoc (lines 256-288). Its action measures
   `KoverXmlReport.readClasses` of the report file with `CoverageMeasurement.measure` and collects the violations of
   each scope through a private `violationsOf(scope: ScopeCoverage)`, which holds the branch of lines 172-179,
   followed by the private `Ratio.violation` (lines 182-183). Every message keeps its text. The first sentence of the
   class KDoc ends with: and when a scope has no executed line at all, so that an empty report never passes.
5. `CoverageSummary.kt`: the task class with its KDoc (lines 290-314) and `summaryTable` with its KDoc (lines 140-168)
   as a private function below the action, which measures in the same way.
6. `CoverageTiers.kt`: the class KDoc and the object up to the end of `EXCLUDED_CLASSES` (line 90) stay, everything
   below goes, and so does every import. In the class KDoc, remove the paragraph on Kover and the two enforcers (lines
   26-28) and the rule on a scope without an executed line (line 36). End the rule on exclusion annotations with: no
   exclusion annotation exists anywhere, so code cannot opt itself out. Add as the last rule: Coverage is never bought
   with tests that execute code without asserting its behaviour. Reduce the KDoc of `EXCLUDED_CLASSES` (lines 73-77)
   to its first sentence. The bounds, the patterns and the reasons do not change by a character.
7. `courses.coverage.gradle.kts`: replace the comment of lines 8-28 with two paragraphs, wrapped within 120
   characters. The first says that the plugin applies to the root project, which merges the Kover reports of the
   backend modules (`kover(project(...))` in the root build script) over every test level (ADR-0010), as
   `courses.test-suites` instruments every `Test` task; it keeps the opening "Backend coverage (TEST-08, D-32)". The
   second says: `CoverageTiers` is the coverage policy: the two scopes, the whole backend and the high tier, with
   their bounds, class patterns and exclusions, and the rules for changing them. This plugin applies it. Kover's own
   filter drops the excluded classes from every report. `koverVerify` enforces the whole backend and
   `checkCoverageTiers` enforces both scopes from the same XML report; both read the bounds from `CoverageTiers` and
   both run in `check`. The KDoc of `CoverageTiersCheck` says why the high tier is not a rule of Kover. Change nothing
   below the comment.
8. Stage the seven paths by name and run the checks of the verify block on exactly that content, one Gradle build at a
   time. Then make one commit with the subject
   `refactor(build-logic): reduce CoverageTiers.kt to the coverage policy`.
  </action>
  <verify>
    <automated>D=build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage; test "$(ls $D | xargs)" = "CoverageMeasurement.kt CoverageSummary.kt CoverageTiers.kt CoverageTiersCheck.kt KoverXmlReport.kt Ratio.kt" && test "$(grep -l 'buildlogic.parseSecurely' $D/*.kt)" = "$D/KoverXmlReport.kt" && test "$(grep -cE '^import |[[:space:]]fun ' $D/CoverageTiers.kt)" = 0 && test "$(grep -l '^abstract class' $D/*.kt | xargs -n1 basename | xargs)" = "CoverageSummary.kt CoverageTiersCheck.kt" && echo 'verify: one purpose per file'</automated>
    <!-- import and function lines of CoverageTiers.kt [HEAD=30 EXPECT==0 @b016fc60]; at HEAD the command already fails at its first test, because the package holds one file -->
    <automated>P=build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt; OLD=$(git show b016fc60:$P) && diff <(printf '%s\n' "$OLD" | sed -n '38,90p' | grep -vE '^ *(/?\*|$)') <(sed -n '/^object CoverageTiers {$/,$p' $P | sed '$d' | grep -vE '^ *(/?\*|$)') && echo 'verify: every bound, pattern and reason unchanged'</automated>
    <!-- compares the 34 code lines of the policy without comments and blank lines; at HEAD it fails, because the object goes on after them -->
    <automated>test "$(grep -cE '[0-9]+ %' build-logic/src/main/kotlin/courses.coverage.gradle.kts)" = 0 && echo 'verify: the plugin copies no bound'</automated>
    <!-- lines of the plugin that state a bound [HEAD=2 EXPECT==0 @b016fc60] -->
    <automated>mise x -- ./gradlew spotlessCheck :build-logic:functionalTest --tests '*CoverageTiersFunctionalTest' --console=plain</automated>
    <!-- about a minute, for a fast answer; ten tests run, on a report above the bounds, below a bound of each scope, without an executed line, with an excluded class and with a DOCTYPE. They pass at HEAD too, because the behaviour stays; the planted faults of the context section show that they fail when it breaks -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <!-- detekt, Dokka and the whole TestKit suite in its lanes; tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- the regression-gate build, with the configuration cache and isolated projects of gradle.properties, both architecture suites and checkClaudeAskRules; tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew :koverVerify :checkCoverageTiers :coverageSummary --console=plain && cat build/reports/kover/summary.md</automated>
    <!-- the coverage gate on the merged report of the backend; the table lists "Whole backend" and then "High tier", each at or above its bounds -->
  </verify>
  <done>One commit holds the split and the plugin comment. `CoverageTiers.kt` holds the policy alone with every bound, pattern and reason unchanged, each other file of the package has the one purpose of its name, and the plugin states no bound. The ten coverage tests, `:build-logic:check`, the root `build`, `koverVerify` and `checkCoverageTiers` pass.</done>
</task>

<task type="auto">
  <name>Task 2: Close the todo and repoint the todo that cites the moved lines</name>
  <files>.planning/todos/completed/2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md, .planning/todos/pending/2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md (moved), .planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md</files>
  <read_first>
    - .planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md, lines 18 and 32-35
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt, the four lines that open the report file, create its directory and write the violations
  </read_first>
  <action>
1. Move `2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md` from `.planning/todos/pending/` to
   `.planning/todos/completed/` with one `git mv`. Add the lines `completed: 2026-12-25` and `status: completed` at
   the end of its front matter, as the earlier completed todos have them, and change nothing else in it. When the work
   ends on a later day, write that day.
2. In the pending todo about the shared helper file, two places cite lines 277-280 of the file that Task 1 split: the
   front matter (line 18) and the text (line 35). Let both name `CoverageTiersCheck.kt`, in the same path form as
   before, with the lines that now hold those four statements. Planning measured them as `35-38`; read the file and
   write what it holds. Keep each line of the text within 120 characters.
3. Do not edit `.planning/STATE.md` or any hot file. Commit the moved and the repointed todo with the subject
   `docs(todos): close the CoverageTiers.kt todo and repoint the report-helper todo`.
4. Copy the list of `<follow_up_places>` into the SUMMARY.
  </action>
  <verify>
    <automated>N=2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md; test ! -e .planning/todos/pending/$N && grep -qx 'status: completed' .planning/todos/completed/$N && grep -qxE 'completed: 2026-12-[0-9]{2}' .planning/todos/completed/$N && echo 'verify: the todo is closed'</automated>
    <!-- at HEAD it fails at the first test, because the todo is pending -->
    <automated>T=.planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md; C=build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt; R=$(grep -oE 'coverage/CoverageTiersCheck\.kt:[0-9]+-[0-9]+' $T | sort -u | cut -d: -f2); test "$(grep -c 'coverage/CoverageTiersCheck.kt' $T)" -ge 2 && test "$(grep -c 'coverage/CoverageTiers.kt' $T)" = 0 && sed -n "${R/-/,}p" $C | grep -q 'report.get().asFile.apply' && sed -n "${R/-/,}p" $C | grep -q 'writeText(violations' && echo 'verify: the todo cites the lines that write the report'</automated>
    <!-- citations of the old place [HEAD=2 EXPECT==0 @b016fc60] and of the new one [HEAD=0 EXPECT>=2 @b016fc60] -->
  </verify>
  <done>The todo of this item is in `completed/` with its two front matter lines, and the pending todo about the shared helper file cites the report-writing lines of `CoverageTiersCheck.kt` in both places.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request to coverage gate | a change of the policy, the measurement or the check needs the author's review and the label |
| Kover XML report to build JVM | a generated report is parsed inside the Gradle daemon |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-usv-01 | Tampering | a bound, a pattern or an exclusion changes unseen inside the move, and the gate gets weaker | medium | mitigate | the diff gate of Task 1 proves the policy lines unchanged against b016fc60, and the functional tests cover a breach in each scope, the empty report and the exclusion |
| T-usv-02 | Tampering | a new file of the package lands outside the governed list, so a later edit weakens the gate without the label | medium | mitigate | every new file lies under the governed entry `coverage/**` and its ask rule; the first gate of Task 1 lists the whole package |
| T-usv-03 | Information disclosure | the moved reader parses the report with an unhardened parser and resolves an external entity | low | mitigate | `KoverXmlReport` calls `parseSecurely`, and the DOCTYPE test of `CoverageTiersFunctionalTest` passes unchanged |
| T-usv-SC | Tampering | npm/pip/cargo installs | low | accept | the item installs no package and adds no dependency |
</threat_model>

<verification>
- Every command of both verify blocks passes, the Gradle checks of Task 1 on the staged content before its commit.
- `git status --porcelain` is empty after the last commit except for the item's own planning files.
- The orchestrator runs `scripts/qodana.sh` once on the merged branch, because one Qodana run at a time fits on this
  machine, and `mise x -- scripts/lint.sh` before the push. The SUMMARY names both as not run by this item.
</verification>

<success_criteria>
- `CoverageTiers.kt` is the coverage policy and nothing else, and the plugin comment cites it.
- The report reader, the measurement and each task have the file that their name says.
- The coverage gate fails and passes on the same reports with the same texts as before.
- The todo is closed, and the SUMMARY lists the follow-up places.
</success_criteria>

<output>
Create `.planning/quick/261225-usv-reduce-coveragetiers-kt-to-the-coverage-policy-coveragetiers/261225-usv-SUMMARY.md`
when done, with the Verification list of the verify-before-commit skill and the places of `<follow_up_places>`.
</output>
