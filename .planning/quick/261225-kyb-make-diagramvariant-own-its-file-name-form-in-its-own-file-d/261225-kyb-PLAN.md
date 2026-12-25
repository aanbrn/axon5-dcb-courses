---
phase: quick-261225-kyb
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramVariant.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt
  - build-logic/src/main/kotlin/courses.root.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt
  - docs/adr/0017-diagrams-rendered-to-svg.md
autonomous: true
requirements: [INFRA-12]

must_haves:
  truths:
    - "`DiagramVariant.kt` is the only file of the main sources of build-logic that writes the light and dark SVG names of a diagram, in code and in KDoc"
    - "`DiagramStamp.kt` holds only the stamp and the stamped SVG, and no file names"
    - "`checkDiagrams` reports a light and a dark SVG without a source, each naming the missing `.mmd` file"
    - "`checkDiagrams` and `renderDiagrams` get the names of the SVG files and the source from `DiagramVariant`, and so do the file patterns of `courses.root`"
    - "Why drift is judged by stamps and not by rendering again stands in ADR-0017 alone: `DiagramStamp.kt` cites it, and both tasks link to `DiagramStamp`"
    - "Every other case of `DiagramsFunctionalTest` passes unchanged, and `checkDiagrams` passes on the diagrams of the repository"
  artifacts:
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramVariant.kt"
      provides: "The two variants of a diagram and the names that tie an SVG file to its source, in both directions"
      contains: "fun of(svg: File): DiagramVariant?"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt"
      provides: "The proof that both variants are recognised by name and traced back to their source"
      contains: "an SVG of either variant without a source fails naming the missing source"
  key_links:
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramVariant.kt"
      via: "of and sourceOf for the SVG files without a source, fileFor for the missing ones"
      pattern: "DiagramVariant\\.of\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramVariant.kt"
      via: "fileFor for the outputs, as today"
      pattern: "variant\\.fileFor\\(source\\)"
    - from: "build-logic/src/main/kotlin/courses.root.gradle.kts"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramVariant.kt"
      via: "the include patterns of the file trees of both tasks"
      pattern: "DiagramVariant\\.entries\\.map"
---

<objective>
Give the names of the rendered diagrams one owner. `slice.mmd` is rendered to `slice-light.svg` and `slice-dark.svg`, and
that form is written in `DiagramStamp.kt`, where `DiagramVariant` lives under a file name that does not mention it, twice
in the code of `CheckDiagrams.kt`, in the include patterns of `courses.root.gradle.kts` and in the KDoc of both tasks.
That breaks questions 2 and 4 of ADR-0029 (audit item T-77). The KDoc of the same three files also repeats a reason that
ADR-0017 owns, and the change removes those copies while it edits the KDoc.

Purpose: a change of the name form happens in one file, and that file is found by its name.

Output: `DiagramVariant.kt`, both tasks and the convention plugin that use it, one functional test extended to the dark
variant, and ADR-0017 with a true pointer to the code. No task changes its behaviour.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-make-diagramvariant-own-its-file-name-form-in-its-own-file.md
@.claude/skills/verify-before-commit/SKILL.md
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt

A quick item has no CONTEXT.md, so the decisions below are the planning decisions of this plan, taken at 245e3001, the
base of the lane branch. Planning built the whole change on a scratch clone of that commit: `spotlessKotlinCheck`,
`spotlessKotlinGradleCheck`, `checkDiagrams`, detekt of the main and functional-test sources, Dokka and the 17 tests of
`DiagramsFunctionalTest` passed. Two mutations showed what the extended test is for: with the dark variant left out of
the include patterns of `courses.root`, and with it left out of `DiagramVariant.of`, exactly that one test failed. The
test of today plants a light SVG only, so it would miss both. Decision 8 came after that run and changes only KDoc and
ADR-0017, so the executor's Spotless, detekt, Dokka and `checkAdrs` runs are the first on that text.
</context>

<planning_decisions>
1. **`DiagramVariant` gets the two functions of the todo.** `of(svg)` in its companion returns the variant that a file
   name belongs to, or null. `sourceOf(svg)` is a member, the inverse of the existing member `fileFor(source)`. Both
   build on one property, `fileNameEnding`, so the form stands once in the file.
2. **`DiagramVariant` also holds `SOURCE_EXTENSION`.** `sourceOf` needs the extension of the source, and `CheckDiagrams`
   and `courses.root` need it too, so its private constant moves out of `CheckDiagrams`.
3. **`courses.root.gradle.kts` changes too, although the todo does not list it.** Its include patterns write both SVG
   names again, so without this change `DiagramVariant.kt` is not the only place that knows them. The Ant-style part of
   a pattern stays in the script, because which files of `docs` a task reads is the script's decision. The file is
   governed, so the edit asks the author and the pull request needs the label.
4. **The KDoc of both tasks names `DiagramVariant` instead of repeating the file names** (question 2 of ADR-0029). For
   `RenderDiagrams.kt` this and decision 8 are the only changes, both in its class KDoc.
5. **`DiagramStamp.kt` gets no use of `DiagramVariant`.** The item says that `DiagramStamp.kt` and `CheckDiagrams.kt` use
   it; the todo says "let both tasks use it", which are `CheckDiagrams` and `RenderDiagrams`. A stamp knows hashes and an
   image and no file name, so an artificial use there would be a dependency without a reason (question 3 of ADR-0029).
6. **No governed entry for the new file.** The `diagrams` package is not in `governance/governed-paths.txt`, because the
   diagram check guards documentation and not the change control that ADR-0041 scopes the list to.
7. **One extended test, no new class.** The functional-test suite runs the plugin through real builds, and the literal
   names in `DiagramsFunctionalTest` stay literal: a test that took them from `DiagramVariant` could not fail when the
   form changes by mistake.
8. **ADR-0017 is the one owner of the reason for stamps.** That drift is judged by stamps and not by rendering again, so
   that the check needs neither Docker nor the same processor architecture, is the decision of ADR-0017, and the KDoc of
   `DiagramStamp`, `CheckDiagrams` and `RenderDiagrams` repeats it. A reason that three files share needs a document as
   its owner (ADR-0029, Scope and owner), so no KDoc keeps it: `DiagramStamp` cites the ADR, and the tasks link to
   `DiagramStamp`. What each fact of the stamp catches stays only in the list of `CheckDiagrams`, which reports it, so
   `DiagramStamp` no longer names the task that uses it (question 3). `CheckDiagrams` keeps "without Docker" in its
   first sentence, a fact about that task. `RenderDiagrams` loses the clause that `check` needs no Docker: it is
   part of the same copy, and it is wrong for the whole build, because `:command-service:check` starts containers.
   ADR-0017 says today that the three classes carry its reasoning in their KDoc, which stops being true, so the same
   commit corrects that line. The decision itself does not change.

Review questions of ADR-0029 for each whole artifact after the change:

| Artifact | Answers |
|---|---|
| `DiagramVariant.kt`, `DiagramStamp.kt`, `DiagramsFunctionalTest.kt` | yes to all four |
| `CheckDiagrams.kt`, `RenderDiagrams.kt` | questions 1, 3 and 4 yes; question 2 no for `relative` in both and the lines that write the report in the first, which the pending todo "Share one helper file for build-logic task reports and file reads" owns |
| `docs/adr/0017-diagrams-rendered-to-svg.md` | questions 1, 3 and 4 yes; question 2 no for the reasons that `docs/templates/event-model-slice.md` repeats, which the pending todo "Link the generated catalogues from the Event Model pages" owns |
| `courses.root.gradle.kts` | question 3 yes; questions 1 and 4 no, which the pending todo "Split courses.root into one convention plugin per concern" owns; question 2 no for the line width and the excluded directories, which have a pending todo each |
</planning_decisions>

<places_to_report>
The executor changes none of these places and lists them in the SUMMARY.

Copies of the name form outside build-logic. None goes stale, because the names stay the same, and none can read Kotlin
of build-logic:

- `.editorconfig-checker.json:12` and `_typos.toml:34-35`, the exclusions of the two linters.
- `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt`,
  lines 23 and 274 and the planted names of lines 155 to 157: the files that a page of the Event Model needs.
- `docs/templates/event-model-slice.md` lines 18, 56 and 57, and the `<picture>` element of every page under
  `docs/event-model/`.
- The Decision Outcome of `docs/adr/0017-diagrams-rendered-to-svg.md`, the record that decided the names, and
  `.planning/codebase/CONVENTIONS.md` line 35 and `.planning/codebase/STRUCTURE.md` line 175.

Line citations of pending todos that this item shifts, for the follow-up task on the batch branch, in the front matter
and in the text of each. The numbers hold when no other item of the batch has changed the same file before:

- `2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md`: `CheckDiagrams.kt:61-64` becomes `57-60`
  and `:106-107` becomes `103-104`. `RenderDiagrams.kt:147-148` stays.
- `2026-12-20-split-courses-root-into-one-convention-plugin-per-concern.md`: `21-232` becomes `22-233`, `234-245` becomes
  `235-246`, `235` becomes `236`, `247-281` becomes `248-284` and `287-295` becomes `290-298`.
- `2026-12-20-give-the-excluded-directory-list-of-the-build-one-owner.md`: `courses.root.gradle.kts:21` becomes `22` and
  `39-42` becomes `40-43`.
- `2026-12-20-make-maxlinewidth-the-one-owner-of-the-line-width.md`: `courses.root.gradle.kts:131` becomes `132`.
- `2026-12-20-give-the-typos-and-vale-invocations-and-the-format-glob-one.md`: `courses.root.gradle.kts:186-200` becomes
  `187-201`.

The todo of this item moves after the merge, by the orchestrator.
</places_to_report>

<detector_outcomes>
- API coverage checkpoint: the detector ran over this plan and returned `detected: false`, so no `COVERAGE.md` is
  needed.
- Assumption-delta checkpoint: `assumption-delta scan` returned `{"skipped": true, "reason": "phase_unresolved"}`,
  because a quick item has no ROADMAP section, so it does not fire.
- Schema push gate: no schema file is in scope.
- Security: the `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: Move DiagramVariant into its own file and let the check, the renderer and the plugin take the names from it</name>
  <files>build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramVariant.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt, build-logic/src/main/kotlin/courses.root.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt, docs/adr/0017-diagrams-rendered-to-svg.md</files>
  <precondition>`docker info` succeeds, because the root build and Qodana need Docker. Without it, halt before the first edit and report.</precondition>
  <read_first>
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramStamp.kt, lines 1-24 and 98-126
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/CheckDiagrams.kt, whole
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt, lines 25-40
    - build-logic/src/main/kotlin/courses.root.gradle.kts, lines 1-12 and 247-281
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/DiagramsFunctionalTest.kt, lines 128-136
    - docs/adr/0017-diagrams-rendered-to-svg.md, lines 1-5, Decision Outcome and More Information
  </read_first>
  <action>
Use the Write and Edit tools for every change, because `courses.root.gradle.kts` is governed. Do not run
`spotlessApply`, which would write that file from the shell; fix a formatting finding with Edit. When the author declines
a prompt, stop and report. Outside `DiagramVariant.kt`, no main source of build-logic writes one of the two SVG names,
not in a comment or KDoc either, because the first check reads those too.

1. In `DiagramsFunctionalTest`, extend the test about an SVG without a source: rename it to
   "an SVG of either variant without a source fails naming the missing source", plant `docs/orphan-dark.svg` beside the
   light file, stamped the same way with the dark body, and assert the same message for it. It passes before and after
   the change, because the behaviour stays; the context section says which mistakes it catches.
2. Write `DiagramVariant.kt` in the `diagrams` package: the SPDX line, the package line, the import of `java.io.File`
   and the enum of `DiagramStamp.kt` with its two constants, their KDoc and its two constructor properties unchanged.
   Its class KDoc says that these are the two renderings of every diagram and the file names that tie them to the
   Mermaid source, with `slice.mmd` and its two SVG files as the example; `@property suffix` is the part of the file name
   that names the variant. Add, each with a KDoc (decisions 1 and 2):
   - the property `fileNameEnding`, a `String` made of a hyphen, `suffix` and `.svg`: what the name of an SVG file of
     this variant ends with, after the name of the source without its extension;
   - `fileFor(source)`, as today, but built from `nameWithoutExtension` and `fileNameEnding`;
   - `sourceOf(svg)`, which returns the sibling of `svg` whose name is the name of `svg` without `fileNameEnding`,
     followed by a dot and `SOURCE_EXTENSION`;
   - a companion object with the public `const val SOURCE_EXTENSION`, which is `mmd`, and `of(svg)`, which returns the
     first entry whose `fileNameEnding` ends the name of `svg`, or null when `svg` is not a rendered diagram.
3. In `DiagramStamp.kt`, delete the enum with its KDoc and the import of `java.io.File`, which nothing else there uses.
   In the class KDoc, keep the sentence about the three facts of the stamp and replace the sentence after it, the one
   about `checkDiagrams`, with this one (decision 8): Comparing them with the files shows a drift without rendering
   again, for the reasons that ADR-0017 gives.
4. In `CheckDiagrams.kt`:
   - filter the sources by `DiagramVariant.SOURCE_EXTENSION` and delete the private constant;
   - make `orphanProblem` take any file of the tree and return `String?`: it asks `DiagramVariant.of(file)` for the
     variant and that variant's `sourceOf(file)` for the source, returns null when there is no variant or the source is
     a file, and otherwise the message of today, word for word. Give it a one-line KDoc that says so;
   - build `problems` from the problems of the sources plus `files.mapNotNull` over `orphanProblem`, sorted, and delete
     the local `svgs` and the private `sourceOf`;
   - in the class KDoc, let the second paragraph start: Every source in [diagramFiles] must have the SVG of each
     [DiagramVariant] beside it, and each SVG must start with a [DiagramStamp] that still holds. Delete the sentence
     after it, the one about comparing instead of rendering, and introduce the list with "The check reports:"
     (decision 8). The list and the first sentence of the KDoc stay. In the KDoc of `diagramFiles`, write: The Mermaid
     sources and the SVG files of every [DiagramVariant], a file tree under `docs`.
5. In `RenderDiagrams.kt`, change only the class KDoc:
   - decision 4: For every source the task writes the SVG of each [DiagramVariant] next to it, both from the same bytes
     of the source and in one run, and starts each file with the [DiagramStamp] of what it was rendered from;
   - decision 8: end the first sentence of the second paragraph at "it is not part of `check`", without the clause about
     Docker, and end the sentence about the cacheable task with: and two machines of different architectures share the
     result, which the [DiagramStamp] makes safe.
6. In `courses.root.gradle.kts`, import `DiagramVariant` between the imports of the two diagram tasks. Below
   `docsDirectory`, add the value `diagramSourcePattern`, the pattern for any file under any directory whose extension is
   `DiagramVariant.SOURCE_EXTENSION`, and include it in both file trees in place of the literal pattern. In
   `diagramFileTree`, replace the two SVG patterns with a second `include` that takes a list: `DiagramVariant.entries`
   mapped to the pattern for any file under any directory whose name ends with `fileNameEnding`. The `exclude` line and
   the two task registrations stay (decision 3).
7. In ADR-0017, change only these lines (decision 8). In More Information, let the first item say that `RenderDiagrams`,
   `CheckDiagrams` and `DiagramStamp`, in the directory it names today, implement the decision. Append an item in the
   form of the other ADRs: Updated on the day of the commit (quick task 261225-kyb): no decision changed. The KDoc of the
   three classes no longer repeats the reasons of this record. Set `date` in the front matter to the same day.
8. Stage the seven paths by name and run the first four checks of the verify block on exactly that content, one Gradle
   build at a time, because other agents of the batch build on the same machine. Then make one commit with the subject
   `refactor(build-logic): make DiagramVariant the one owner of the diagram file names`.
9. On that commit run Qodana. When it reports a finding, fix it at its cause, run the Gradle checks again, commit and
   repeat. Remove the Qodana work directory of this item once Qodana has exited 0 and its result is noted for the
   SUMMARY.
  </action>
  <verify>
    <automated>D=build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams; test "$(grep -rlE -e '-(light|dark)|suffix\}\.svg|"mmd"' build-logic/src/main/kotlin)" = "$D/DiagramVariant.kt" && echo 'verify: DiagramVariant.kt is the one owner of the diagram file names'</automated>
    <!-- main sources of build-logic that write the name form [HEAD=4 EXPECT==1]; the one is DiagramVariant.kt; comments count on purpose; it exits 1 at HEAD and 0 on the planned change -->
    <automated>mise x -- ./gradlew spotlessCheck checkDiagrams :build-logic:functionalTest --tests '*DiagramsFunctionalTest' --console=plain</automated>
    <!-- about a minute, for a fast answer: the check on the real diagrams and the 17 tests of the class -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <!-- detekt, Dokka and the whole TestKit suite in its lanes; tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- the regression-gate build, with the configuration cache and isolated projects of gradle.properties, checkAdrs and both architecture suites; tool timeout 1800000 ms -->
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-kyb" scripts/qodana.sh</automated>
    <!-- after the commit; exit 0 means zero problems; its own work directory, because other items may run Qodana at the same time -->
  </verify>
  <done>One commit holds the seven files. `DiagramVariant.kt` is the only main source of build-logic that writes the light and dark SVG names, `DiagramStamp.kt` holds only the stamp, and both tasks and the patterns of `courses.root` take the names from the enum. No KDoc of the three classes says why drift is judged by stamps; `DiagramStamp` cites ADR-0017 for it, and ADR-0017 no longer says that they repeat it. `checkDiagrams` passes on the repository, the 17 tests of `DiagramsFunctionalTest` pass with the dark orphan covered, and `:build-logic:check`, the root `build` and Qodana pass.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request to drift check | committed SVG files are generated content that a reader trusts to match its source |
| pull request to governance gate | a change to `courses.root.gradle.kts` needs the author's review and the label |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-kyb-01 | Tampering | a variant falls out of the derived include patterns or of `DiagramVariant.of`, so an SVG without a source goes unreported | low | mitigate | the extended functional test plants an orphan of both variants; two mutations showed that it fails in each case |
| T-kyb-02 | Tampering | the edit of the governed `courses.root.gradle.kts` changes more than the diagram patterns | low | mitigate | the edit asks the author, the merge hook asks about the branch, and the pull request needs the `governance-approved` label |
| T-kyb-SC | Tampering | npm/pip/cargo installs | low | accept | the item installs no package and adds no dependency |
</threat_model>

<verification>
- Every command of the task's verify block passes, the first four on the staged content before the commit, Qodana on the
  commit.
- `git status --porcelain` is empty after the commit except for the item's own planning files.
- The full `mise x -- scripts/lint.sh` runs before the push of the batch branch, by the orchestrator.
</verification>

<success_criteria>
- `DiagramVariant` lives in `DiagramVariant.kt`, the only place in build-logic that knows the light and dark SVG names of
  a diagram source.
- `CheckDiagrams`, `RenderDiagrams` and `courses.root` use it, and `checkDiagrams` passes.
- An SVG of either variant without a source fails, as a functional test proves.
- The reason for judging drift by stamps is written in ADR-0017 and in no KDoc of the `diagrams` package.
- The SUMMARY lists the places of `<places_to_report>`.
</success_criteria>

<output>
Create `.planning/quick/261225-kyb-make-diagramvariant-own-its-file-name-form-in-its-own-file-d/261225-kyb-SUMMARY.md`
when done, with the Verification list of the verify-before-commit skill and the places of `<places_to_report>`.
</output>
