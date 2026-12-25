---
phase: quick-261225-kyd
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - config/detekt/detekt.yml
autonomous: true
requirements: [TEST-13]

must_haves:
  truths:
    - "config/detekt/detekt.yml writes the list of test source globs once, as the YAML anchor `testSources` at its first use (`UndocumentedPublicFunction`), and the other four rules (`UndocumentedPublicProperty`, `TooManyFunctions`, `FunctionNaming`, `SpreadOperator`) take it by the alias `*testSources`"
    - "The file parses to the same tree as the version on origin/main, so detekt gets the same configuration for every rule and every module"
    - "A planted class that breaks all five rules is reported for each of them in the main code of :command-service and for none of them in the test, componentTest and integrationTest suites of :command-service, the architectureTest suite of :code-rules and a *FunctionalTest.kt file of build-logic, while a rule without excludes reports the class in all six places"
    - "Every module's detekt tasks and :build-logic:check pass with the changed file, with no suppression, baseline or new exclude"
    - "The comments of the file say why the list stands inside a rule and name the convention plugins that own the suite names, instead of describing several lists"
  artifacts:
    - path: "config/detekt/detekt.yml"
      provides: "The detekt overrides of every module, with one list of test source globs"
      contains: "&testSources ["
  key_links:
    - from: "build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts"
      to: "config/detekt/detekt.yml"
      via: "`config.setFrom` of the detekt extension, which every type-resolved detekt task and the stale-suppression analysis read"
      pattern: "config/detekt/detekt.yml"
    - from: "build-logic/build.gradle.kts"
      to: "config/detekt/detekt.yml"
      via: "`config.setFrom` of the detekt extension of build-logic itself"
      pattern: "config/detekt/detekt.yml"
---

<objective>
Write the test source globs of `config/detekt/detekt.yml` once. Five rules exclude the same test sources, and today each
of them spells the same twelve globs. After this plan the list stands once, by a YAML anchor, and a planted finding
proves that every rule still excludes the same test sources and still fails in main code.

Purpose: a new test suite or a renamed one needs one edit instead of five (question 2 of ADR-0029, audit entry T-81).

Output: one changed file, `config/detekt/detekt.yml`, whose parsed content equals the old one.

Source: todo `2026-12-20-write-the-test-source-globs-of-config-detekt-detekt-yml-once`. The orchestrator moves the todo
after the merge; this plan does not touch it.

Result of the probe the todo asks for (2026-12-25, detekt 2.0.0-alpha.8, the release of the catalog key `detekt`):

- detekt accepts an anchor with aliases, so the generator task that the todo names as the fallback is not needed. Its
  loader resolves the alias, and its config validation passes.
- detekt rejects a top-level key made only to hold the list ("Property 'testSources' is misspelled or does not exist",
  exit 3), so the anchor stands at the first rule that uses the list.
- A misspelled alias stops detekt with "found undefined alias", so it cannot pass silently.
- The probe of `<planted_findings>` ran in a scratch clone through the real Gradle tasks, once with the old file and once
  with the anchored one, and printed the same table both times. An extra run of the detekt CLI with the lists emptied
  reported all five rules in all six files, so the planted class does break them everywhere.

Owners of the rules this plan touches (ADR-0029):

- Which test sources the five rules exclude: `config/detekt/detekt.yml`, once after this plan.
- The names of the JVM test suites: `courses.test-suites` and `courses.architecture-tests`. The comment cites them. The
  globs still spell the names, in the one list, as the todo accepts.
- Which rules are active and why: ADR-0035. Not changed.

No permanent test is added, on purpose. A rule that loses its alias fails at once on the repository's own tests, which
`check` analyses, and two TestKit tests stay as the standing guards of the now shared list:
`prose test names without KDoc pass detekt in the component, integration and architecture suites` and
`an undocumented public function in testFixtures fails detekt`, both in `TestSuitesFunctionalTest.kt`.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@config/detekt/detekt.yml
@.planning/todos/pending/2026-12-20-write-the-test-source-globs-of-config-detekt-detekt-yml-once.md
@.claude/skills/verify-before-commit/SKILL.md

`config/detekt/**` is a governed path (`governance/governed-paths.txt`), so change the file with the Edit tool only, never
with a shell write. The pull request of the batch needs the `governance-approved` label. When a prompt for the edit is
declined, stop and report.

<target_shape>
The header comment, in full, in place of the current one:

```yaml
# Strict overrides on top of the detekt defaults (buildUponDefaultConfig). There is no baseline file.
#
# `testSources` is the one list of test source globs. It stands at the first rule that takes it, because detekt
# rejects a top-level key that it does not know, and the other rules take it by its alias. It holds globs of detekt's
# own default for test source sets plus the test sources of this repository that those globs miss: the TestKit test
# classes (`*FunctionalTest.kt`) and the suites that `courses.test-suites` and `courses.architecture-tests` add. The
# rules that take it do not fit tests, which are named in backticked prose without KDoc and pass test data through
# spread arguments. The shared TestKit fixture and the `testFixtures` source set are not excluded and stay fully
# documented.
```

The anchor as Prettier formats it, with the twelve globs unchanged and in their order, and one alias:

```yaml
  UndocumentedPublicFunction:
    active: true
    excludes:
      &testSources [
        "**/test/**",
        # ... the other eleven globs, unchanged (this line is not part of the file)
      ]
  UndocumentedPublicProperty:
    active: true
    excludes: *testSources
```

The comment of `SpreadOperator`, in full, in place of the current one:

```yaml
  # SpreadOperator is a performance rule: spreading an array into a vararg copies it. detekt's own
  # default exempts its test source sets, because the copy costs nothing measurable in a test; the
  # shared list adds the test sources of this repository. Production code keeps the rule.
```
</target_shape>

<planted_findings>
A throwaway script for the proof. Save it outside the checkout (in a directory from `mktemp -d`), run it with `bash` from
the checkout root, and do not commit it. It plants one class per source set, runs the type-resolved detekt task of each
of the six source sets in one Gradle invocation, and removes the classes when it ends. It takes about half a minute and
needs no Docker. None of the planted paths is governed.

```bash
#!/usr/bin/env bash
# Run from the checkout root. Plants one class per source set, runs detekt on it and removes the planted files.
set -euo pipefail
command=io/github/aanbrn/courses/command
planted=(
  "backend/command-service/src/main/kotlin/$command/PlantedMain.kt"
  "backend/command-service/src/test/kotlin/$command/PlantedTest.kt"
  "backend/command-service/src/componentTest/kotlin/$command/PlantedComponentTest.kt"
  "backend/command-service/src/integrationTest/kotlin/$command/PlantedIntegrationTest.kt"
  tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/PlantedArchitectureTest.kt
  build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/PlantedFunctionalTest.kt
)
trap 'rm -f "${planted[@]}"' EXIT
for file in "${planted[@]}"; do
  package="${file#*/kotlin/}"
  {
    echo "// SPDX-License-Identifier: MIT"
    echo "package $(dirname "$package" | tr / .)"
    echo
    echo "/** The missing period of this sentence is the finding of a rule that has no excludes */"
    echo "class $(basename "$file" .kt) {"
    echo '    val planted: String = "planted"'
    echo
    echo '    fun `a prose name`(names: Array<String>): List<String> = listOf(*names)'
    for name in a b c d e f g h i j k; do
      printf '\n    fun %s(text: String): String = text.trim()\n' "$name"
    done
    echo "}"
  } >"$file"
done
log="$(mktemp -d)/planted.log"
echo "log: $log"
rc=0
mise x -- ./gradlew :command-service:detektMain :command-service:detektTest :command-service:detektComponentTest \
  :command-service:detektIntegrationTest :code-rules:detektArchitectureTest :build-logic:detektFunctionalTest \
  --continue --console=plain >"$log" 2>&1 || rc=$?
echo "gradle exit: $rc"
{ grep -oE 'Planted[A-Za-z]+\.kt:.*\[[A-Za-z]+\]$' "$log" || true; } |
  sed -E 's/:.*\[(.*)\]$/ \1/' | sort | uniq -c
```

The expected output after the log path, the same with the old file and with the new one. `EndOfSentenceFormat` has no
excludes, so its row in each file proves that detekt did analyse the file. The other five rules share the list, and only
`PlantedMain.kt` may have a row of them:

```text
gradle exit: 1
   1 PlantedArchitectureTest.kt EndOfSentenceFormat
   1 PlantedComponentTest.kt EndOfSentenceFormat
   1 PlantedFunctionalTest.kt EndOfSentenceFormat
   1 PlantedIntegrationTest.kt EndOfSentenceFormat
   1 PlantedMain.kt EndOfSentenceFormat
   1 PlantedMain.kt FunctionNaming
   1 PlantedMain.kt SpreadOperator
   1 PlantedMain.kt TooManyFunctions
  12 PlantedMain.kt UndocumentedPublicFunction
   1 PlantedMain.kt UndocumentedPublicProperty
   1 PlantedTest.kt EndOfSentenceFormat
```
</planted_findings>
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Anchor the test source globs once and prove that every rule keeps its excludes</name>
  <files>config/detekt/detekt.yml</files>
  <action>
Change `config/detekt/detekt.yml` with the Edit tool, to the form that `<target_shape>` shows:

1. Put the anchor `&testSources` on the glob list of `UndocumentedPublicFunction`, the first rule that uses it. Keep the
   twelve globs and their order. Do not move the list to a top-level key, because detekt's config validation rejects one.
2. Replace the glob list of `UndocumentedPublicProperty`, `TooManyFunctions`, `FunctionNaming` and `SpreadOperator` with
   the alias `*testSources`. Change no other key: this plan switches no rule on or off, adds no exclude and drops none.
3. Replace the header comment and the comment of `SpreadOperator` with the texts of `<target_shape>`. The current ones
   describe several lists and repeat the suite names; the new ones say why the list stands inside a rule and cite the
   convention plugins that own the names.

Then prove it, in this order, one Gradle build at a time:

4. Run the first three commands of the verify block below: the parsed tree equals the one on origin/main (exit 0, and
   exit 1 when a list of any rule differs), and the list stands once with four aliases.
5. Run the script of `<planted_findings>` and compare its table with the expected one, row by row. A row of one of the
   five rules for a file other than `PlantedMain.kt` means a lost exclude; a missing row of `PlantedMain.kt` means a rule
   that went silent in main code; a missing `EndOfSentenceFormat` row means a file that detekt did not analyse, so the
   run proves nothing. Fix the cause and run it again. Afterwards `git status --porcelain` must list
   `config/detekt/detekt.yml` and no planted file; remove one by hand if the run was interrupted.
6. Run the regression-gate build that `verify-before-commit` requires for a change under `config/detekt/`, in the
   foreground, with its output in a log of your own:
   `mise x -- ./gradlew build spotlessCheck --console=plain`. It runs the detekt tasks of every module on the real
   sources and `:build-logic:check` with its TestKit suite, whose inputs include this file. It needs Docker. Do not run
   `:build-logic:check` on its own before it, because the build already contains it.

Commit only `config/detekt/detekt.yml`, after all of them passed on exactly that content, with the subject
`refactor(detekt): write the test source globs once`. Qodana is not needed, because no Kotlin or Gradle file changes.
  </action>
  <verify>
    <automated>ruby -ryaml -e 'old = YAML.load(IO.popen(%w[git show origin/main:config/detekt/detekt.yml], &:read)); exit(old == YAML.load_file("config/detekt/detekt.yml"))'</automated>
    <automated>grep -cF '"**/test/**"' config/detekt/detekt.yml # [HEAD=5 EXPECT==1 @245e3001]</automated>
    <automated>grep -cF 'excludes: *testSources' config/detekt/detekt.yml # [HEAD=0 EXPECT==4 @245e3001]</automated>
    <automated>mise x -- ./gradlew build spotlessCheck --console=plain</automated>
  </verify>
  <done>
The glob list stands once in `config/detekt/detekt.yml` and four rules take it by alias. The parsed tree equals the one
on origin/main. The planted run printed the expected table and left no file behind. The regression-gate build ended with
`BUILD SUCCESSFUL` on the committed content, and the commit holds only `config/detekt/detekt.yml`.
  </done>
</task>

</tasks>

<threat_model>
ASVS level 1, block on high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| change of the rule set → static-analysis gate | `config/detekt/detekt.yml` decides what every module's detekt task reports, so a wrong edit can switch a rule off while CI stays green |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-kyd-01 | Tampering | the `excludes` of the five rules in `config/detekt/detekt.yml` | high | mitigate | The parsed tree must equal the one on origin/main (step 4), and the planted class must be reported for all five rules in main code (step 5) |
| T-kyd-02 | Tampering | planted classes in six source sets | low | mitigate | The script removes them in an `EXIT` trap, `git status --porcelain` is read after the run, and the commit names one file |
| T-kyd-03 | Elevation of privilege | the governed path `config/detekt/**` | medium | mitigate | The Edit tool only, never a shell write, so the hooks of ADR-0015 can ask; the pull request needs the `governance-approved` label |
| T-kyd-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs no package and adds no dependency |
</threat_model>

<planner_checkpoints>
Outcome of the plan:pre contributions:

- API coverage: the detector ran over this plan and printed `"detected": false`, so no coverage matrix is needed.
- Assumption delta: `assumption-delta scan` printed `"skipped": true` with the reason `phase_unresolved`, because a
  quick-batch item has no phase section, so the checkpoint does not apply.
- Schema push: no ORM schema file is in scope, so no push task is needed.
- Security: the threat model above, ASVS level 1, block on high.
</planner_checkpoints>

<verification>
- The two gates of the list (one list, four aliases) and the comparison of the parsed trees.
- The table of the planted run, which the SUMMARY quotes in full with the command.
- `mise x -- ./gradlew build spotlessCheck --console=plain`, which contains the detekt tasks of every module,
  `:build-logic:check` and the architecture suites.
- The review questions of ADR-0029 for the whole of `config/detekt/detekt.yml`: one purpose (the overrides of detekt's
  defaults); the globs written once; the comments cite the owners of the suite names and point back to no user; the name
  is the one detekt's documentation uses for its config file.
- `mise x -- scripts/lint.sh` runs before the push of the batch branch, which the orchestrator does.
</verification>

<success_criteria>
- One list of test source globs in `config/detekt/detekt.yml`, taken by five rules.
- The same rules exclude the same test sources as before, and all five still report in main code.
- No suppression, no baseline, no new or dropped exclude, no change to another file.
</success_criteria>

<output>
Create `.planning/quick/261225-kyd-write-the-test-source-globs-of-config-detekt-detekt-yml-once/261225-kyd-SUMMARY.md`
when done, with the Verification list that `verify-before-commit` asks for and the table of the planted run.

List in it the places outside this item that cite the moved list. A search of the repository on 2026-12-25 found no
other copy of the globs, and these citations, which stay true and need no edit:

- `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`, the comment above `checkStaleSuppressions`: the shared
  config excludes rules per source set.
- `docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md`: the `naming.FunctionNaming` exclude for test sources.
- `.planning/STATE.md`, the decisions of Phase 01 and of quick task 261127-8xv on the test exclusions (records).
- `GradleFixture.kt` of the build-logic functional tests copies the whole file into its fixtures and names no glob.

Also record one observation without acting on it: the defaults of detekt 2.0.0-alpha.8 name two more test source sets,
`androidHostTest` and `webTest`. The shared list leaves them out as before, because the item keeps the same excludes and
no module of this JVM repository has such a source set.
</output>
