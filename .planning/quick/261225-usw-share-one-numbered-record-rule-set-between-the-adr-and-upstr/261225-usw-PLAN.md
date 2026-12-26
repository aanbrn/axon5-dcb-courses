---
phase: quick-261225-usw
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/RecordProblem.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/NumberedRecordRules.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordRules.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/GenerateUpstreamIndex.kt
  - build-logic/src/main/kotlin/courses.governance.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/upstream/0016-detekt-compiler-plugins.md
  - .planning/todos/completed/2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md
  - .planning/todos/pending/2026-12-20-give-the-excluded-directory-list-of-the-build-one-owner.md
  - .planning/todos/pending/2026-12-20-split-courses-root-into-one-convention-plugin-per-concern.md
  - .planning/todos/pending/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md
  - .planning/todos/pending/2026-12-20-make-checkupstreamrecords-the-one-owner-of-the-upstream-mark.md
files_deleted:
  - .planning/todos/pending/2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md
autonomous: true
requirements: [INFRA-12]

must_haves:
  truths:
    - "Every rule that an ADR and an upstream record share is written once, in `NumberedRecordRules.kt`: the form of the file name, the identifier made of the prefix and the number, the unreadable, unknown, missing, non-string and blank front matter value, the blank item of a list, the calendar day, the title heading, the missing and the empty section, and the duplicate"
    - "`AdrCheck.kt` and `UpstreamRecordRules.kt` each hold one `NumberedRecordRules` with their own prefix, keys and sections, and only the rules that the other kind does not have"
    - "The order of the problems, the form `path:line: message`, the report file and the failure text of both checks are written once, in `RecordProblem.kt`"
    - "`checkAdrs` and `checkUpstreamRecords` keep their names, inputs, report files and every message: all existing cases of both functional tests pass unchanged, and a set of broken files gives byte-identical reports before and after"
    - "`generateUpstreamIndex` is the only task that writes `build/reports/governance/upstream-index.md`. It runs with every run of `checkUpstreamRecords`, a failed one included, lists only the records without problems and never fails on the others"
    - "The rows of the index are unchanged; only its second line names the new task as the generator"
    - "The marker rule and its code in `UpstreamRecordCheck.kt` are unchanged, because the pending todo about its one owner covers them"
  artifacts:
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/NumberedRecordRules.kt"
      provides: "The rules of every numbered record, the reader of the record files and the typed access to their content"
      contains: "internal class NumberedRecordRules("
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/RecordProblem.kt"
      provides: "One problem of a record check, and how a check reports its problems"
      contains: "internal class RecordProblem("
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordRules.kt"
      provides: "The rules of one upstream record, used by the check and by the index"
      contains: "internal object UpstreamRecordRules"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/GenerateUpstreamIndex.kt"
      provides: "The task that writes the index of the upstream records"
      contains: "abstract class GenerateUpstreamIndex : DefaultTask()"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt"
      provides: "The proof that a failed check still leaves the index of the valid records"
      contains: "a failed check still writes the index of the valid records"
    - path: ".planning/todos/completed/2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md"
      provides: "The closed todo"
      contains: "status: completed"
  key_links:
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/NumberedRecordRules.kt"
      via: "the prefix ADR, the keys and the sections of an ADR"
      pattern: "NumberedRecordRules\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordRules.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/NumberedRecordRules.kt"
      via: "the prefix UP, the keys and the sections of an upstream record"
      pattern: "NumberedRecordRules\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordRules.kt"
      via: "the validated records, whose problems it reports"
      pattern: "UpstreamRecordRules\\.validateAll\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/GenerateUpstreamIndex.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordRules.kt"
      via: "the validated records, whose valid ones it lists"
      pattern: "UpstreamRecordRules\\.validateAll\\("
    - from: "build-logic/src/main/kotlin/courses.governance.gradle.kts"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/GenerateUpstreamIndex.kt"
      via: "the finalizer of checkUpstreamRecords"
      pattern: "finalizedBy\\(generateUpstreamIndex\\)"
---

<objective>
An ADR and an upstream record are both numbered Markdown records: a file `NNNN-<slug>.md` with front matter, a title that
carries the number and a fixed set of sections. `AdrCheck.kt` and `UpstreamRecordCheck.kt` each implement the rules of
such a record, word for word the same, so a change of one rule needs two edits (question 2 of ADR-0029).
`UpstreamRecordCheck` also writes the index of the upstream records, a second purpose that its name does not state
(questions 1 and 4). This is audit item T-70.

Purpose: a shared rule changes in one file, and each task does what its name says.

Output: `NumberedRecordRules` with both kinds of record on top of it, `generateUpstreamIndex` as a task of its own that
the check runs with, one new functional test, ADR-0013 and UP-0016 corrected where they describe the code, and the todo
closed. No finding, message or task name changes.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md
@.claude/skills/verify-before-commit/SKILL.md
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt

A quick item has no CONTEXT.md, so the decisions below are the planning decisions of this plan, taken at b016fc60, the
base of the lane branch. Planning built the whole change on a scratch clone of that commit:

- `:build-logic:check` passed with 333 functional tests, among them the 26 of `AdrCheckFunctionalTest` and the 30 of
  `UpstreamRecordCheckFunctionalTest` (29 of today and the new one). Both architecture suites, `checkBuildScripts` and
  the Vale, typos, link-cycles and link-anchors steps passed. The root `build` and Qodana did not run there.
- `checkAdrs` and `checkUpstreamRecords` ran on that clone and on an unchanged one, on the valid files of the repository
  and on a planted set of broken ones with 80 ADR problems and 46 record problems. The reports and the console text of
  the failures were byte-identical; the index differed in its second line alone.
- After the plan check, the rules of the blank list item and of the identifier moved to the shared rules too. The two
  test classes, both architecture suites, detekt on the main sources, Dokka and `spotlessCheck` passed again, and the
  comparison of the verify block of Task 1 ended with `diff exit status 0` on 80 and 46 problems. It ended with 1 once
  the rule of the blank item was broken on purpose. The whole `:build-logic:check` did not run again.
- With the reports deleted, and with the check up to date or restored from the build cache, the finalizer still produced
  the index.
- Two mutations showed what the tests catch. Without the finalizer, five tests of `UpstreamRecordCheckFunctionalTest`
  fail. With an index task that fails on an invalid record, only the new test fails.
</context>

<planning_decisions>
1. **`NumberedRecordRules` is a class, and each kind holds one instance** with its prefix, keys and sections. What only
   one kind has stays with that kind: the gapless numbering and the people of an ADR; the `id`, the `workaround` flag,
   the lifecycle and the Prior reports section of an upstream record. Four checks look alike in both kinds and still
   stay there, because each is a different rule with a message of its own:
   - `status`: each kind has its own values, and an ADR also takes `superseded by ADR-NNNN`;
   - a date: a record also takes `null`, an ADR does not; what a calendar day is, is shared;
   - the type of a list key: an ADR also takes a single string, a record takes a list only; the blank item is shared;
   - the number in the title: an ADR compares it with the file name, a record with its `id`.
2. **The reporting has a file of its own, `RecordProblem.kt`.** Both tasks sort, write and fail in the same way, but that
   changes for another reason than the rules of a record, so it does not join `NumberedRecordRules.kt` (question 1).
3. **The rules of an upstream record move to `UpstreamRecordRules.kt`**, because the check and the index task both use
   them. The marker rules stay in `UpstreamRecordCheck.kt`, untouched: the pending todo "Make checkUpstreamRecords the
   one owner of the upstream marker rule" starts from there.
4. **The task class is `GenerateUpstreamIndex` and the task `generateUpstreamIndex`**, the name of the todo and the form
   of `GenerateComposeVersions`.
5. **`checkUpstreamRecords` is finalized by `generateUpstreamIndex`.** Today a run of the check alone writes the index,
   also when it fails, and four existing tests read the index after such a run. A finalizer keeps exactly that without
   making the check wait for a page that it does not read.
6. **The second line of the index names `generateUpstreamIndex`.** It said `checkUpstreamRecords`, which stops being
   true. It is no finding and no test reads it.
7. **KDoc cites the owner of a rule instead of repeating it.** ADR-0013 owns the rules of the upstream records, and the
   comment in `docs/templates/adr.md` owns those of the ADRs. `docs/adr/` has no README, although the item names one.
   The KDoc of `UpstreamRecordRules` and `AdrCheck` cites these owners and names only what the owner does not state.
8. **ADR-0013 changes in one bullet**, because it says that `checkUpstreamRecords` writes the index. No rule changes.
9. **The stale line citations of three pending todos are corrected here**, because this change moves the lines of
   `courses.governance.gradle.kts` and no sibling item edits these three todos.

Review questions of ADR-0029 for each whole artifact after the change:

| Artifact | Answers |
|---|---|
| `NumberedRecordRules.kt`, `UpstreamRecordRules.kt`, `GenerateUpstreamIndex.kt`, `AdrCheck.kt`, `UpstreamRecordCheckFunctionalTest.kt` | yes to all four |
| `RecordProblem.kt` | questions 1, 3 and 4 yes; question 2 no for the lines that write a report file, which the pending todo "Share one helper file for build-logic task reports and file reads" owns |
| `UpstreamRecordCheck.kt` | questions 1, 3 and 4 yes; question 2 no for the marker rule, which its KDoc repeats from ADR-0013 and `scripts/doctor.sh` copies; the pending todo of decision 3 owns it |
| `courses.governance.gradle.kts` | questions 1, 3 and 4 yes; question 2 no for the excluded directories and the Qodana module directories, which have a pending todo each |
| ADR-0013, UP-0016 | yes to all four |
</planning_decisions>

<follow_up_places>
The executor edits none of these places, checks each against the final change and copies the list into the SUMMARY.

- `.planning/codebase/STRUCTURE.md:113`: `documents/` is "the checks of the repository's Markdown documents and their
  readers"; it now also holds the generator of the upstream index.
- `.planning/STATE.md:212`: the pending entry of this todo goes, because the todo is closed.
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`: the entry of this item in unit E5, and unit E6, whose
  `courses.governance.gradle.kts:188-238` becomes `201-251`.
- `.planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md`: its list of report
  writers never named the two checks of this item. `RecordProblem.kt:24-25` and `GenerateUpstreamIndex.kt:37-39` write a
  report file too. Item 261225-usv edits this todo, so this item leaves it alone.

Checked and still true, so nothing to change: `.claude/CLAUDE.md` lines 208 and 290,
`.planning/codebase/CONVENTIONS.md` lines 325, 334-335 and 443-444, `.planning/codebase/ARCHITECTURE.md:88`,
`docs/adr/0030-upstream-publication-after-reviews-and-approval.md` lines 177 and 229, `scripts/doctor.sh` lines 948-986
and `governance/governed-paths.txt:183`, whose entry `documents/**` covers the new files.
</follow_up_places>

<detector_outcomes>
- API coverage checkpoint: the detector ran over this plan and does not fire, so no `COVERAGE.md` is needed.
- Assumption-delta checkpoint: `assumption-delta scan` returned `{"skipped": true, "reason": "phase_unresolved"}`,
  because a quick item has no ROADMAP section, so it does not fire.
- Schema push gate: no schema file is in scope, so it does not fire.
- Security: the `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<tasks>

<task type="tracer">
  <name>Task 1: Put the shared rules into NumberedRecordRules and let both checks parameterise it</name>
  <files>build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/RecordProblem.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/NumberedRecordRules.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordRules.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt, docs/upstream/0016-detekt-compiler-plugins.md</files>
  <precondition>`docker info` succeeds, because the root build starts containers. Without it, halt before the first edit and report.</precondition>
  <read_first>
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/AdrCheck.kt, whole
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt, whole
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/FrontMatter.kt, lines 23-60
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt, lines 17-38
    - docs/adr/0013-upstream-records-and-workaround-markers.md, lines 36-66, and the comment in docs/templates/adr.md
    - docs/upstream/0016-detekt-compiler-plugins.md, lines 66-106
  </read_first>
  <action>
Everything under `documents/` is governed, so use the Write and Edit tools only and never run `spotlessApply`; fix a
formatting finding with Edit. When the author declines a prompt, stop and report. Every message stays word for word as it
is today, and every new declaration is `internal` unless it is used in its own file only. Each new file starts with the
SPDX line and the package line of `AdrCheck.kt`, and every declaration that another file uses has a KDoc.

1. `RecordProblem.kt` holds the class `RecordProblem(path, line, message)`, which replaces `AdrProblem` and `Problem`,
   with their `render` as a private function. Its companion has `failOn(problems, report, kind, hint)`: it sorts by path,
   line and message, writes the rendered lines to the file `report` (creating its directory, and leaving the file empty
   without a problem) and throws the `GradleException` of today, whose first line is made with `kind` ("ADR" or
   "upstream record") and whose last paragraph is `hint`. The KDoc states the form and the order, which both task KDocs
   state today (decision 2).
2. `NumberedRecordRules.kt` holds three classes.
   - `NumberedRecord(path, lines)` replaces `AdrFile` and `RecordFile`, with `number` as in `AdrFile`. The pattern of
     the file name is private in its companion, next to `readAll(files)`, which takes a `FileCollection` and returns the
     records sorted by path: the body of `adrFiles` with its anonymous function and its `UP-0016` marker.
   - `NumberedRecordRules(prefix, keys, sections)` has `check(record, problems)`. It adds to the mutable list `problems`
     the malformed file name, the front matter that cannot be read, the unknown keys, the missing title heading and each
     missing section, and returns a `RecordContent`, or null when the front matter cannot be read. The pattern of the
     title is built once from `prefix`; its first group is the whole identifier, its second the text. `id(number)` returns
     the identifier for the number of a file name, and both kinds use it instead of joining the two. The companion has
     `isDate(value)`, the function of today, and `duplicates(name, values)`, which takes the value of each record by the
     path of its file and reports every path of a group, naming the others, for "number" and for "id".
   - `RecordContent` wraps the parsed front matter, the headings of the body and the list of problems. It offers
     `front`, `title` (the identifier and the text, or null), `problem(line, message)`, `line(key)`, `entry(key)` and
     `text(key)` as `EntryReader` has them today, `checkItems(key, items)`, which reports a blank item of a list, and
     `section(name)`, which returns the level-2 heading or null and reports an empty section but not a missing one.
   The KDoc of `NumberedRecordRules` states the shared rules, the blank value and the blank item included, and links to
   `FrontMatter` and `MarkdownOutline`; it names none of its users. Do not document one constructor property alone with a
   `@property` tag: detekt then asks for all.
3. `AdrCheck.kt` keeps the task, its two properties and their annotations. `check` passes the result of
   `AdrRules.validate(NumberedRecord.readAll(adrs))` to `RecordProblem.failOn` with the closing sentence of today.
   `AdrRules` holds one `NumberedRecordRules` with the prefix `ADR`, the required and optional keys and the three
   sections, and keeps only the gaps, the mismatch of the title number, the status, the date and the people, whose blank
   items go through `checkItems`. An optional key that is missing is still not reported. In the KDoc of the task, keep the
   first paragraph and let it cite the comment in `docs/templates/adr.md` as the owner of the rules; replace the
   paragraphs on the file, the front matter, the structure and the form of a problem with one that links to
   `NumberedRecordRules`, and keep the one rule that the template does not state, on strings, lists and an empty
   `decision-makers` (decision 7).
4. `UpstreamRecordRules.kt` takes the rules of one record from `UpstreamRecordCheck.kt` (decision 3).
   - `IndexRow` becomes the data class `UpstreamRecord`, what a record without problems says. `ValidatedRecord` moves
     with its KDoc and stays a data class, because detekt limits the constructor parameters of other classes; its `row`
     becomes `record`. `Checked` and `EntryReader` go away.
   - `UpstreamRecordRules` is an object with the prefix `UP`, one `NumberedRecordRules` with the eight keys and the six
     sections, `isId(value)`, `validateAll(files)`, which reads and validates every record, and the constant for the
     status `workaround-removed`, which the marker rules use. The reads of `id`, `status`, `workaround`, `upstream` and
     the dates, `lifecycle`, the mismatch between the title and the `id` and the Prior reports rule move here, with the
     blank items of `upstream` going through `checkItems` and the last rule built on `section`. `record` is present only
     when the record has no problems at all, the file name included.
   - Its KDoc cites ADR-0013 for the rules and links to `NumberedRecordRules` (decision 7).
5. `UpstreamRecordCheck.kt` keeps the task, the scan of the sources, the warning about tolerated markers, `Marker` and
   `Markers`, and the object of the rules, renamed to `MarkerRules` and reduced to what works on markers: `scan`,
   `consistency` and its helpers. `check` calls `validateAll`, reports duplicate ids through `duplicates`, warns before
   it calls `failOn`, and until Task 2 still writes the index before that, from the valid records. The Records paragraph
   of the KDoc says that every record follows the `UpstreamRecordRules` and that two records never share an `id`; the
   Markers paragraph stays.
6. In `docs/upstream/0016-detekt-compiler-plugins.md`, correct the places of the workaround: the bullet of `AdrCheck.kt`
   names `NumberedRecordRules.kt` with `readAll`, the bullet of `UpstreamRecordCheck.kt` names `scanMarkers` alone, and
   How to verify removal names the anonymous function in `NumberedRecordRules.kt` and the call on `files.asFileTree`. The
   Symptom keeps `AdrCheck`, because it reports what was observed then. Set `updated` to the day of the commit.
7. Stage the six paths by name and prepare the proof that no finding changed. In `${TMPDIR:-/tmp}/261225-usw`, make two
   clones of this worktree, `base` and `new`, both at b016fc60. Write the staged change with
   `git diff --cached --binary --output=<file> b016fc60`, apply that file in `new`, and run each git command on its own.
   Then write one script that plants the same broken files in a clone, and run it on both:
   - ADRs with a duplicate, a missing, a malformed and a `0000` number, unreadable front matter, a missing, unknown, blank
     and wrongly typed key, a list with a blank item, a wrong status, a superseding ADR that is missing or the ADR itself,
     an impossible date, a missing and a mismatching title, and a missing and an empty section;
   - records with the same faults, plus a wrong and a mismatching `id`, a `reported` status without link and date, and a
     missing and an empty Prior reports section;
   - sources with a malformed, an unknown, a missing and a surplus marker.

   The comparison in the verify block then runs both checks in both clones, prints the number of ADR and record problems
   and compares the two reports byte for byte. Any exit status of `diff` but 0 is a defect of this task: fix the code,
   stage it, make `new` again and repeat. When the dispatch names a scratch directory, set `TMPDIR` to it for these steps
   and for that command. Keep the printed counts and the exit status for the SUMMARY.
8. Run the verify block on exactly the staged content, one Gradle build at a time, and make one commit with the subject
   `refactor(build-logic): share one rule set between the checks of the numbered records`.
  </action>
  <verify>
    <automated>D=build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents; test "$(grep -rlE 'LocalDate\.parse|\[a-z0-9-\]\+|must be a string"|has an empty item|missing the section `|missing the title|unknown front matter key|missing front matter key' "$D")" = "$D/NumberedRecordRules.kt" && echo 'verify: one file implements the shared rules'</automated>
    <!-- files that implement a shared rule [HEAD=2 EXPECT==1]; the one is NumberedRecordRules.kt; exits 1 at HEAD and 0 on the planned change -->
    <automated>mise x -- ./gradlew checkAdrs checkUpstreamRecords checkBuildScripts spotlessCheck :build-logic:functionalTest --tests '*AdrCheckFunctionalTest' --tests '*UpstreamRecordCheckFunctionalTest' --console=plain</automated>
    <!-- a regression gate, green at HEAD on purpose: the 26 and the 29 tests of today, unchanged; about two minutes -->
    <automated>C="${TMPDIR:-/tmp}/261225-usw"; R=build/reports/governance; for k in base new; do rm -rf "$C/$k/$R"; (cd "$C/$k" && mise x -- ./gradlew checkAdrs checkUpstreamRecords --continue --console=plain) > "$C/$k.log" 2>&1; done; test -s "$C/base/$R/adrs.txt" && test -s "$C/base/$R/upstream-records.txt" && wc -l "$C/base/$R/adrs.txt" "$C/base/$R/upstream-records.txt" && { diff -r -x upstream-index.md "$C/base/$R" "$C/new/$R"; rc=$?; echo "diff exit status $rc"; test "$rc" -eq 0; }</automated>
    <!-- the comparison of step 7; both Gradle runs fail on the planted files, as they must. Exits 1 before step 7, because the clones do not exist, and 0 on the planned change -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <!-- detekt, Dokka and the whole TestKit suite in its lanes; tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- the regression-gate build, with the configuration cache and isolated projects of gradle.properties and both architecture suites; tool timeout 1800000 ms -->
    <automated>mise x -- scripts/lint.sh typos vale link-cycles link-anchors</automated>
    <!-- for the upstream record; a regression gate -->
  </verify>
  <done>One commit holds the six files. Every shared rule stands in `NumberedRecordRules.kt` alone, both kinds of record parameterise it, and both checks report through `RecordProblem.failOn`. All 55 tests of the two classes pass without an edit, the planted comparison ends with `diff exit status 0`, and `:build-logic:check` and the root `build` pass.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: Generate the upstream index in a task of its own that the check is finalized by</name>
  <files>build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/GenerateUpstreamIndex.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt, build-logic/src/main/kotlin/courses.governance.gradle.kts, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt, docs/adr/0013-upstream-records-and-workaround-markers.md</files>
  <read_first>
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ComposeVersions.kt, lines 95-124, the form of a generator task
    - build-logic/src/main/kotlin/courses.governance.gradle.kts, lines 1-24, 145-186 and 250-265
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheckFunctionalTest.kt, lines 1-107 and 693-754
    - docs/adr/0013-upstream-records-and-workaround-markers.md, lines 1-5, 59-65 and 92-114
  </read_first>
  <behavior>
    - A record without the key `product` and a valid record with the number 0002, both without a workaround: `checkUpstreamRecords` fails and names the missing key, `generateUpstreamIndex` still ends with `SUCCESS`, and the index has the row of UP-0002 and no UP-0001.
    - The four existing cases that read the index after a run of `checkUpstreamRecords` pass unchanged.
  </behavior>
  <action>
`GenerateUpstreamIndex.kt`, `UpstreamRecordCheck.kt` and `courses.governance.gradle.kts` are governed: the rules at the
start of Task 1 hold here too.

1. In `UpstreamRecordCheckFunctionalTest`, add the test "a failed check still writes the index of the valid records"
   after the one on the sorted index, with the first case of the behaviour block, and extend the class KDoc by what the
   class proves now: that `generateUpstreamIndex` runs with the check and lists the valid records. Run it and see it fail
   on the outcome of a task that does not exist yet.
2. Write `GenerateUpstreamIndex.kt`: a `@CacheableTask` with `records`, annotated and documented as in
   `UpstreamRecordCheck`, and the output file `index`. Its action writes the page from the valid records of
   `UpstreamRecordRules.validateAll(records)`. `renderIndex` and `cell` move here from `UpstreamRecordCheck.kt` as private
   functions, with the page unchanged except its second line, which names `generateUpstreamIndex` (decision 6). The KDoc
   says what the page is and why the task leaves out an invalid record instead of failing: `checkUpstreamRecords` reports
   it.
3. In `UpstreamRecordCheck.kt`, remove the output `index`, the code that writes it and every word about it in the KDoc.
4. In `courses.governance.gradle.kts`, declare the file tree of the records once, for both tasks. Register
   `generateUpstreamIndex` above the check, in the group `documentation`, with the description "Writes the index of the
   upstream records as a Markdown table." and the output path of today, under a comment that says who publishes the index
   (UPS-02, ADR-0013) and that the check is finalized by the task, so that the index is written also when the check
   fails. Replace the `index` line of the check with the finalizer (decision 5). The `check` task needs no new
   dependency.
5. In ADR-0013, change only this (decision 8): the bullet "One task, one parser" becomes "One check, one parser" and says
   that `checkUpstreamRecords` shares with `checkAdrs` its front-matter parser and the rules that every numbered record
   follows, and that `generateUpstreamIndex` writes the status index of the valid records after every run of the check.
   Append an item to More Information in the form of the others, for quick task 261225-usw on the day of the commit: no
   rule of the records or the markers changed; the shared rules have one owner in the code, `NumberedRecordRules`, and
   the index a task of its own (ADR-0029). Set `date` in the front matter to the same day.
6. Stage the five paths by name, run the verify block on exactly that content, one Gradle build at a time, and make one
   commit with the subject `refactor(build-logic): generate the upstream index in a task of its own`.
  </action>
  <verify>
    <automated>mise x -- ./gradlew generateUpstreamIndex checkAdrs checkUpstreamRecords checkBuildScripts spotlessCheck --console=plain && grep -q '^| UP-0001 | ' build/reports/governance/upstream-index.md</automated>
    <!-- fails before the task: Gradle knows no task generateUpstreamIndex -->
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests '*UpstreamRecordCheckFunctionalTest' --console=plain && grep -q 'name="a failed check still writes the index of the valid records' build-logic/build/test-results/functionalTest/TEST-io.github.aanbrn.courses.buildlogic.documents.UpstreamRecordCheckFunctionalTest.xml</automated>
    <!-- fails before the task: the report has no such test; 30 tests after it -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <!-- tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- the regression-gate build, with checkAdrs and the architecture suites for ADR-0013; tool timeout 1800000 ms -->
    <automated>mise x -- scripts/lint.sh typos vale link-cycles link-anchors</automated>
    <!-- for ADR-0013; a regression gate -->
  </verify>
  <done>One commit holds the five files. `generateUpstreamIndex` is the only code that writes the index, a run of `checkUpstreamRecords` alone still produces it, also when the check fails, and the new test proves it. `UpstreamRecordCheck` has one output, its report. ADR-0013 names the task that writes the index, and both builds pass.</done>
</task>

<task type="auto">
  <name>Task 3: Close the todo and correct the citations that this change moved</name>
  <files>.planning/todos/completed/2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md, .planning/todos/pending/2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md (moved), .planning/todos/pending/2026-12-20-give-the-excluded-directory-list-of-the-build-one-owner.md, .planning/todos/pending/2026-12-20-split-courses-root-into-one-convention-plugin-per-concern.md, .planning/todos/pending/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md, .planning/todos/pending/2026-12-20-make-checkupstreamrecords-the-one-owner-of-the-upstream-mark.md</files>
  <read_first>
    - the five todos, whole
    - .planning/todos/completed/2026-12-20-make-licencepolicy-the-one-reader-of-the-licence-policy.md, for the front matter of a closed todo
    - build-logic/src/main/kotlin/courses.governance.gradle.kts as Task 2 left it
  </read_first>
  <action>
1. Move the todo of this item from `pending/` to `completed/` with `git mv`. Add `completed:` with the day of the commit
   and `status: completed` at the end of its front matter, and change nothing else in it.
2. Correct the citations of `courses.governance.gradle.kts` in three pending todos, in the front matter and in the text
   (decision 9). Take each number from the file, because the ones below hold only if the script got the 13 lines that
   planning measured:
   - the todo about the excluded directories: `43` becomes `44`;
   - the todo that splits `courses.root`: `107-108` becomes `108-109`;
   - the todo about the Qodana module directories: `188-195` becomes `201-208`, `200` becomes `213` (in the text `:200`)
     and `226-238` becomes `239-251`.
3. In the todo that makes `checkUpstreamRecords` the owner of the marker rule, add the path of `UpstreamRecordRules.kt` to
   `files`, below that of `UpstreamRecordCheck.kt`, and let the first sentence of its Problem name both files, the first
   for the marker rule and the second for the reader of the front matter. Its scope and its Solution stay.
4. Edit neither `.planning/STATE.md` nor any other place of the follow-up list. Make one commit with the subject
   `docs(planning): close the numbered-record todo and correct the citations it moved`.
  </action>
  <verify>
    <automated>t=2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md; test ! -e ".planning/todos/pending/$t" && grep -qx 'status: completed' ".planning/todos/completed/$t" && grep -qxE 'completed: 2026-12-[0-9]{2}' ".planning/todos/completed/$t"</automated>
    <!-- fails before the task: the todo is pending -->
    <automated>G=build-logic/src/main/kotlin/courses.governance.gradle.kts; T=.planning/todos/pending; a=$(grep -n '^// Directories that are generated' "$G" | cut -d: -f1); b=$(grep -n '^// The expected text is the rendering' "$G" | cut -d: -f1); c=$(grep -n '^// The Qodana gate may run only' "$G" | cut -d: -f1); d=$(grep -n '^ *"build",$' "$G" | cut -d: -f1); grep -q "gradle.kts:$a\$" "$T/2026-12-20-give-the-excluded-directory-list-of-the-build-one-owner.md" && grep -q "gradle.kts:$b-" "$T/2026-12-20-split-courses-root-into-one-convention-plugin-per-concern.md" && q="$T/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md" && grep -q "gradle.kts:$c-" "$q" && grep -q "gradle.kts:$d-" "$q" && old=$(grep -rnE 'courses\.governance\.gradle\.kts:(43|107|188|200|226)([^0-9]|$)' "$T" || test $? -eq 1) && test -z "$old"</automated>
    <!-- the citations name the lines that hold the cited code, and no old number is left; exits 1 before the task and 0 on the planned change -->
    <automated>mise x -- scripts/lint.sh typos link-cycles link-anchors</automated>
    <!-- a regression gate -->
  </verify>
  <done>The todo is in `completed/` with its date and status. The three pending todos cite the lines that hold the code they describe, and the todo about the marker rule names the file that now reads the record front matter.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| pull request to record checks | ADRs and upstream records are data from a pull request that the two checks read and judge |
| pull request to governance gate | a change to a check or to its wiring needs the author's review and the label |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-usw-01 | Tampering | a rule gets lost or weaker in the move, so a broken record or a workaround without a record passes | medium | mitigate | the 55 existing functional tests stay unchanged, and the verify block of Task 1 compares the reports of both checks on planted broken files with those of the base commit |
| T-usw-02 | Repudiation | an invalid record disappears from the index without a word | low | mitigate | the index task runs with the check, which reports that record and fails; the new functional test covers this case |
| T-usw-03 | Tampering | an edit of the governed plugin or of `documents/**` changes more than planned | low | mitigate | every edit asks the author, the merge hook asks about the branch, and the pull request needs the `governance-approved` label |
| T-usw-SC | Tampering | npm/pip/cargo installs | low | accept | the item installs no package and adds no dependency |
</threat_model>

<verification>
- Every command of a verify block passes on the staged content before its commit, one Gradle build at a time.
- `git status --porcelain` is empty after the last commit except for the item's own planning files.
- The orchestrator runs `scripts/qodana.sh` once on the merged branch and the full `mise x -- scripts/lint.sh` before the
  push; the executor runs neither.
</verification>

<success_criteria>
- The shared rules of the numbered records live once, in `NumberedRecordRules`, which the ADR rules and the upstream
  record rules parameterise.
- The upstream index is written by `generateUpstreamIndex`, a task class of its own next to its check.
- `checkAdrs` and `checkUpstreamRecords` report exactly what they reported before, as the existing tests and the planted
  comparison prove.
- The todo is closed, and the SUMMARY lists the places of `<follow_up_places>`.
</success_criteria>

<output>
Create `.planning/quick/261225-usw-share-one-numbered-record-rule-set-between-the-adr-and-upstr/261225-usw-SUMMARY.md`
when done, with the Verification list of the verify-before-commit skill, the places of `<follow_up_places>` and the
comparison of Task 1: the exit status of the byte-for-byte `diff` of the two reports, quoted as the command printed it,
and the two problem counts, one for the ADRs and one for the upstream records.
</output>
