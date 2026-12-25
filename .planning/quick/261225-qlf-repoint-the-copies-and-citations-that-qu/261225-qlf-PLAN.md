---
phase: quick-261225-qlf
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - governance/governed-paths.txt
  - .claude/settings.json
  - .planning/codebase/STRUCTURE.md
  - .planning/codebase/CONCERNS.md
  - docs/adr/0012-dependency-licence-policy.md
  - .planning/todos/pending/2026-12-20-cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md
  - .planning/todos/pending/2026-12-20-declare-one-repositoryroot-extension-for-the-convention-plug.md
  - .planning/todos/pending/2026-12-20-derive-the-qodana-module-directories-from-the-settings-proje.md
  - .planning/todos/pending/2026-12-20-give-the-excluded-directory-list-of-the-build-one-owner.md
  - .planning/todos/pending/2026-12-20-give-the-typos-and-vale-invocations-and-the-format-glob-one.md
  - .planning/todos/pending/2026-12-20-make-maxlinewidth-the-one-owner-of-the-line-width.md
  - .planning/todos/pending/2026-12-20-reduce-coveragetiers-kt-to-the-coverage-policy.md
  - .planning/todos/pending/2026-12-20-rename-courses-kotlin-library-to-courses-kotlin-jvm-and-move.md
  - .planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md
  - .planning/todos/pending/2026-12-20-share-one-numbered-record-rule-set-between-adr-and-upstream.md
  - .planning/todos/pending/2026-12-20-split-courses-root-into-one-convention-plugin-per-concern.md
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt
autonomous: true
requirements: [AIDEV-06, INFRA-12, CICD-09]

estimate:
  tokens: 20000
  raw_tokens: 40000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "`governance/governed-paths.txt` lists `JavaVersionFile.kt` and `MajorVersion.kt` of the build-logic root package next to `SecureXml.kt`, `.claude/settings.json` asks before an edit of each, and `checkClaudeAskRules` passes"
    - "`.planning/codebase/STRUCTURE.md` names exactly the Kotlin files that the build-logic root package holds and describes `qodana/` without the XML readers"
    - "`.planning/codebase/CONCERNS.md` cites the lines of `courses.licences.gradle.kts` that register `checkDependencyLicences` and wire it into `check`, and the `claude-md` lint step finds `.claude/CLAUDE.md` equal to what `generate-claude-md` writes"
    - "`docs/adr/0012-dependency-licence-policy.md` states no number of test cases and no number or list of the artifacts with an exception"
    - "Every line citation in `.planning/todos/pending` into a file that batch 261225-ky6 or this task changed names the lines that hold the cited code"
    - "The wrong-`.nvmrc` case of `FormattingFunctionalTest` fails when the version probe always fails"
    - "A case of `PrTemplateCheckFunctionalTest` fails when `MarkdownOutline` lets a fence line inside an HTML comment open a fence"
    - "No file under `build-logic/src/main` changes"
  artifacts:
    - path: "governance/governed-paths.txt"
      provides: "The governed entries of the two files from which checkDaemonJvm takes its rule"
      contains: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt"
    - path: ".claude/settings.json"
      provides: "The ask rules that pair with the two entries"
      contains: "Edit(/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt)"
    - path: ".planning/codebase/STRUCTURE.md"
      provides: "The files of the build-logic root package"
      contains: "`MajorVersion.kt` and `SecureXml.kt`"
    - path: "docs/adr/0012-dependency-licence-policy.md"
      provides: "The licence decision without copied counts"
      contains: "Updated on 2026-12-25 (quick task 261225-qlf)"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt"
      provides: "The proof that a wrong .nvmrc is compared with a version that was read"
      contains: "is active, but .nvmrc requires 1."
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt"
      provides: "The proof that a fence line inside a comment means nothing"
      contains: "a fence line inside an HTML comment does not hide the headings after it"
  key_links:
    - from: "governance/governed-paths.txt"
      to: ".claude/settings.json"
      via: "checkClaudeAskRules, which wants one Edit rule per entry"
      pattern: "Edit\\(/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/(JavaVersionFile|MajorVersion)\\.kt\\)"
    - from: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt"
      via: "the text of the mismatch message, which the message of a failed probe does not hold"
      pattern: "is active, but \\.nvmrc requires"
    - from: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt"
      via: "checkPrTemplate over a template with a fence line inside a comment"
      pattern: "checkPrTemplate"
---

<objective>
Make true again what quick batch 261225-ky6 left stale outside its own items. The seven items moved rules between files
of build-logic, and the places that copy or cite those rules still describe the old state: the governed list, two map
documents, ADR-0012 and eleven pending todos. The verifiers of two items also found a test that passes for the wrong
reason and a rule without a test.

Purpose: a reader who follows a citation lands on the cited code, an edit of the rule behind `checkDaemonJvm` needs the
maintainer's label, and both tests fail when their behaviour breaks.

Output: two governed entries with their ask rules, a corrected map and ADR-0012, eleven todos with current line
numbers, one stronger assertion and one new test case. No production code of build-logic changes.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md

A quick task has no CONTEXT.md, so the decisions below are the planning decisions of this plan, taken at 140733e8, the
head of the lane branch. The batch started at 245e3001. Planning applied every change of this plan to a scratch clone of
140733e8. There the lint steps of task 2, `scripts/governance/test-check-pr.sh`, `checkClaudeAskRules`, `checkAdrs`,
`spotlessCheck`, both architecture suites, `:build-logic:check` and the gates of all three tasks passed, and each
planted fault failed its own test and no other. The root `build` and Qodana did not run in planning.

Paths are relative to the checkout root, and every command runs there.
</context>

<planning_decisions>
1. **Owners.** ADR-0015 and ADR-0041 own the governed paths, ADR-0028 the generated sections, ADR-0012 the licence
   decision with `governance/dependency-licences.json` as the owner of the exceptions, ADR-0029 the one-owner rule,
   `MarkdownOutline.kt` the heading rule and `VerifyNodeVersion.kt` the Node.js messages. None of them changes its rule.
2. **Two entries by file, not a glob.** The root package also holds `ExecutableOnPath.kt`, which is not governed, so
   the two files are listed one by one like `SecureXml.kt`. The comment above the entries says why each is there. It
   grows by one line, so everything below it moves by three lines.
3. **`checkClaudeAskRules` does not prove the entries.** It wants a rule for every entry, so it still passes when an
   entry and its rule are both missing. An exact-line gate therefore stands next to it.
4. **ADR-0012 names no number and copies no list.** The number of artifacts and the number of test cases went stale
   because the policy file and the test classes own them. A new number would go stale the same way.
5. **`.claude/CLAUDE.md` is regenerated and stays the same.** `STRUCTURE.md` and `CONCERNS.md` are not sources of a
   generated section. Planning ran the generator on the changed tree and got no difference, so the file is not in
   `files_modified`.
6. **The citations were measured.** Planning mapped every line citation of the pending todos from 245e3001 to the
   current files instead of trusting the SUMMARY lists, and compared the cited text. The block `<citations>` is the
   result and is also the input of the gate in task 2. A citation of another file, or of lines that did not move, is
   right and stays.
7. **One citation was off by one before the batch.** The Qodana comment of `courses.governance.gradle.kts` was cited as
   186 to 193 but stood at 187 to 194, so it becomes 188 to 195 and not 187 to 194.
8. **One citation goes.** The JSON read of `NoticeCheck.kt` that the helper-file todo cites no longer exists, because
   item 261225-ky9 gave that read to `LicencePolicy.kt`.
9. **The outline case lives in `PrTemplateCheckFunctionalTest`.** build-logic has only the TestKit suite, and that class
   already holds the other two cases of the fence and comment rules of `MarkdownOutline`.
10. **The planted faults live in a scratch clone.** `MarkdownOutline.kt` is governed, so a fault in the checkout would
    ask the author twice for an edit that nobody keeps. The gate of task 3 plants both faults in a temporary clone and
    deletes it, so nothing has to be reverted and the verifier can repeat the proof.
11. **Qodana runs here, the full lint after the merge.** Task 3 changes Kotlin files, so section 3 of the
    verify-before-commit skill wants Qodana on its commit before the task is reported done. That commit is the last one
    of this task that changes code, so one run covers all three. The orchestrator runs Qodana once more on the final
    head after it merges `main`, together with the full lint. This task runs only the lint steps that its files need.

Review questions of ADR-0029 for each whole artifact after the change:

| Artifact | Answers |
|---|---|
| `governance/governed-paths.txt` | questions 1 and 4 yes; 2 and 3 no for the restated scope of ADR-0041, the grammar and the consumer list, which the pending todos "Cite ADR-0041 in governance/governed-paths.txt and drop its consumer list" and "Make the shell governed-paths grammar the only implementation" own |
| `.claude/settings.json` | yes to all four; its ask rules repeat the entries because Claude Code reads no other form, and `checkClaudeAskRules` ties the two |
| `STRUCTURE.md`, `CONCERNS.md` | yes to all four; they describe the code and hold no rule |
| `docs/adr/0012-dependency-licence-policy.md` | yes to all four; question 2 improves, because the copied list of artifacts goes |
| the eleven todos | yes to all four; each describes one problem and links to the code it is about |
| the two functional test classes | yes to all four; each proves its own check |

Detectors of the planning hooks:

- API coverage: `detected: false`, no signals. The task integrates no outside API, so there is no `COVERAGE.md`.
- Assumption delta: the query answered `skipped`, `phase_unresolved`, because a quick task has no roadmap section. The
  same detector run directly on the task description found no signal. On the text of this plan it fires for the words
  "also", "another" and "second", none of which is about an identity model, so the decision is `no-change`.
- Schema push: no schema file is in scope.
</planning_decisions>

<target_text>
**A. `governance/governed-paths.txt`**, the end of the comment and the start of the entries. The first two lines of the
comment, the two convention plugins and everything after `SecureXml.kt` stay:

```text
# concern. A file that shares its package with ungoverned code is listed by itself: ImageReferenceCheck, SecureXml (the
# parser that checks read XML with), JavaVersionFile and MajorVersion (how checkDaemonJvm reads the JDK version). A new
# package or a check file outside these entries needs an entry of its own.
build-logic/src/main/kotlin/courses.governance.gradle.kts
build-logic/src/main/kotlin/courses.licences.gradle.kts
build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt
build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt
build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/SecureXml.kt
```

**B. `.claude/settings.json`**, two lines right before the rule of `SecureXml.kt`:

```text
      "Edit(/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt)",
      "Edit(/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt)",
```

**C. `.planning/codebase/STRUCTURE.md`**, two phrases of the "Contains" line of `build-logic`:

- "`qodana/` (the Qodana profile policy and its XML readers)" becomes "`qodana/` (the Qodana profile policy)"
- "the shared helpers `ExecutableOnPath.kt` and `JavaVersionFile.kt`;" becomes "the shared helpers
  `ExecutableOnPath.kt`, `JavaVersionFile.kt`, `MajorVersion.kt` and `SecureXml.kt`;"

**D. `docs/adr/0012-dependency-licence-policy.md`**, four places. The front matter gets `date: "2026-12-25"`. The item
"Exceptions per artifact" of the Decision Outcome becomes:

```text
- **Exceptions per artifact.** `exceptions` lists each Axoniq artifact under the commercial terms with the verbatim
  licence text `Axoniq Terms of Service` and a written reason. An exception matches one artifact, never a pattern. The
  policy refuses to be weakened: a wildcard exception, a blank text or reason, an alias that resolves to a forbidden
  licence, and an allowed identifier that matches a forbidden family make it invalid.
```

The last sentence of the first Confirmation item becomes "The TestKit suite in `build-logic` covers both checks." Under
More Information, between the "Decisions" item and the "Revisit" item, stands:

```text
- Updated on 2026-12-25 (quick task 261225-qlf): no decision changed. The record no longer copies the list of artifacts
  with an exception, which `governance/dependency-licences.json` holds, and no longer counts the test cases.
```

**E. `PrTemplateCheckFunctionalTest.kt`**, a new case right after the case
`a longer fence hides a heading behind a shorter fence line and a comment opener`:

```kotlin
    @Test
    fun `a fence line inside an HTML comment does not hide the headings after it`() {
        val commented =
            template("Summary", "Changes") +
                "<!--\n```\n-->\n" +
                template("Requirements Addressed", "Verification", "Key Decisions")

        val result = fixture(commented, "{}").run("checkPrTemplate")

        result.task(":checkPrTemplate")?.outcome shouldBeIn GradleFixture.PASSED
    }
```
</target_text>

The citations of the pending todos to change. The columns are the start of the todo's name after its date, the cited
file, the lines cited now, the lines that held the cited code at 245e3001 and the lines to cite after task 1. The value
`gone` means that the citation is removed.

<citations>
cite-adr-0041         governed-paths.txt             216-220 216-220 220-224
rename-courses-kotlin governed-paths.txt             221     221     225
declare-one-repos     courses.licences.gradle.kts    14-17   14-17   15-18
derive-the-qodana     courses.governance.gradle.kts  186-193 187-194 188-195
derive-the-qodana     courses.governance.gradle.kts  199     199     200
derive-the-qodana     courses.governance.gradle.kts  225-237 225-237 226-238
derive-the-qodana     QodanaProfileCheck.kt          21      21      22
derive-the-qodana     QodanaProfileCheck.kt          74      74      75
give-the-excluded     courses.root.gradle.kts        21      21      22
give-the-excluded     courses.root.gradle.kts        39-42   39-42   40-43
give-the-excluded     courses.governance.gradle.kts  42      42      43
give-the-typos        courses.root.gradle.kts        186-200 186-200 187-201
make-maxlinewidth     courses.root.gradle.kts        131     131     132
reduce-coveragetiers  CoverageTiers.kt               17-19   17-19   18-20
reduce-coveragetiers  CoverageTiers.kt               114     114     115
reduce-coveragetiers  CoverageTiers.kt               130     130     131
reduce-coveragetiers  CoverageTiers.kt               140     140     141
reduce-coveragetiers  CoverageTiers.kt               170     170     171
reduce-coveragetiers  CoverageTiers.kt               267     267     264
reduce-coveragetiers  CoverageTiers.kt               300     300     297
share-one-helper      DependencyLicenceCheck.kt      46-54   46-54   42-50
share-one-helper      DependencyLicenceCheck.kt      66      66      62
share-one-helper      NoticeCheck.kt                 47-55   47-55   45-53
share-one-helper      NoticeCheck.kt                 67      67      gone
share-one-helper      PrTemplateCheck.kt             52-60   52-60   55-63
share-one-helper      PrTemplateCheck.kt             81      81      84
share-one-helper      CheckDiagrams.kt               61-64   61-64   57-60
share-one-helper      CheckDiagrams.kt               106-107 106-107 103-104
share-one-helper      CoverageTiers.kt               280-283 280-283 277-280
share-one-helper      LicencePolicy.kt               114     114     120
share-one-helper      DaemonJvmConsistencyCheck.kt   60-61   60-61   61-62
share-one-helper      QodanaProfileCheck.kt          98-99   98-99   99-100
share-one-numbered    courses.governance.gradle.kts  183     183     184
split-courses-root    courses.root.gradle.kts        21-232  21-232  22-233
split-courses-root    courses.root.gradle.kts        234-245 234-245 235-246
split-courses-root    courses.root.gradle.kts        235     235     236
split-courses-root    courses.root.gradle.kts        247-281 247-281 248-284
split-courses-root    courses.root.gradle.kts        287-295 287-295 290-298
split-courses-root    courses.governance.gradle.kts  106-107 106-107 107-108
</citations>

<places_to_report>
The executor changes none of these and lists them in the SUMMARY for the orchestrator.

- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`, which the orchestrator keeps, still cites lines from before
  the batch: line 334 `courses.governance.gradle.kts:183` (now 184), line 342 `courses.governance.gradle.kts:186-237`
  (now 188-238), line 356 `courses.governance.gradle.kts:42,106-107` (now 43, 107-108) and line 365
  `governance/governed-paths.txt:221` (225 after task 1).
- The helper-file todo misses five tasks that write a report the same way: `StaleSuppressionCheck.kt`,
  `QodanaProfileCheck.kt`, `DaemonJvmConsistencyCheck.kt`, `VerifyFormatterBinary.kt` and `VerifyNodeVersion.kt`. The
  list was incomplete before the batch, so it is no stale citation and stays out of this task.
- The pull request of the lane needs the `governance-approved` label, because two governed files change.
</places_to_report>

<tasks>

<task type="tracer">
  <name>Task 1: Govern the two files from which checkDaemonJvm takes its rule</name>
  <files>governance/governed-paths.txt, .claude/settings.json</files>
  <precondition>`docker info` succeeds, because the root `build` and Qodana of task 3 need Docker, and `git diff --stat 140733e8 -- governance/governed-paths.txt .claude/settings.json .planning/codebase .planning/todos/pending docs/adr/0012-dependency-licence-policy.md build-logic` prints nothing, because the numbers of this plan were measured on that tree. Otherwise halt before the first edit and report.</precondition>
  <read_first>
    - governance/governed-paths.txt, lines 1-41 and 165-225
    - .claude/settings.json, whole
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt, whole
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt and MajorVersion.kt, whole
  </read_first>
  <action>
Both files are governed. Edit them only with the Edit tool, one edit per file, and never from the shell. When the author
declines a prompt, stop and report.

1. In `governance/governed-paths.txt`, bring the comment and the entries to block A of `<target_text>` (decision 2).
2. In `.claude/settings.json`, add the two rules of block B, in the order of the entries.
3. Run the three commands of the verify block. The first two do not need Gradle and may run side by side with the third.
4. Stage the two files by name and commit with the subject
   `chore(quick-261225-qlf): govern the files that checkDaemonJvm reads the JDK version with`.
  </action>
  <verify>
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
B=build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic
for name in JavaVersionFile MajorVersion; do
  test -f "$B/$name.kt" || gate_failed "$name.kt exists"
  grep -q -x -F "$B/$name.kt" governance/governed-paths.txt || gate_failed "$name.kt is governed"
  test "$(jq --arg rule "Edit(/$B/$name.kt)" '[.permissions.ask[] | select(. == $rule)] | length' .claude/settings.json)" = 1 || gate_failed "$name.kt has an ask rule"
done
test "$(sed -n '225p' governance/governed-paths.txt)" = build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts || gate_failed "the entries below moved by three lines"
echo "verify: both files are governed and asked for" )</automated>
    <!-- exact entry of each of the two files in governed-paths.txt: [HEAD=0 EXPECT==1 @140733e8] -->
    <!-- ask rule of each of the two files in settings.json: [HEAD=0 EXPECT==1 @140733e8] -->
    <!-- courses.kotlin-library.gradle.kts entry on line 225: [HEAD=222 EXPECT==225 @140733e8]; the citations of task 2 rest on it -->
    <automated>scripts/governance/test-check-pr.sh</automated>
    <!-- the boundary cases over the real list, 165 passed and 0 failed in planning, about 12 seconds -->
    <automated>mise x -- ./gradlew checkClaudeAskRules spotlessCheck --console=plain</automated>
    <!-- one ask rule for every entry; passes at HEAD too, so the first gate proves the entries (decision 3) -->
  </verify>
  <done>One commit holds the two entries, their comment and their two ask rules. The entries stand as exact lines next to `SecureXml.kt`, `checkClaudeAskRules` and the shell test pass, and an edit of either file now needs the author's confirmation and the label.</done>
</task>

<task type="auto">
  <name>Task 2: Repoint the map, ADR-0012 and the pending todos</name>
  <files>.planning/codebase/STRUCTURE.md, .planning/codebase/CONCERNS.md, docs/adr/0012-dependency-licence-policy.md, and the eleven files under .planning/todos/pending/ that `files_modified` lists</files>
  <precondition>Task 1 is committed, because three citations rest on the new line numbers of `governance/governed-paths.txt`.</precondition>
  <read_first>
    - .planning/codebase/STRUCTURE.md, lines 107-115; .planning/codebase/CONCERNS.md, lines 191-198
    - docs/adr/0012-dependency-licence-policy.md, whole; governance/dependency-licences.json, `exceptions`
    - build-logic/src/main/kotlin/courses.licences.gradle.kts, lines 25-40
    - each of the eleven todos, whole
  </read_first>
  <action>
1. In `.planning/codebase/STRUCTURE.md`, make the two replacements of block C. In `.planning/codebase/CONCERNS.md`, in the
   "Files" line of the item "CI guards gates by task name", let the citation of `courses.licences.gradle.kts` name lines
   30 to 39. Nothing else in the two documents changes.
2. In `docs/adr/0012-dependency-licence-policy.md`, make the four changes of block D (decision 4). When the commit falls
   on a later day, use that day in the front matter and in the "Updated on" item.
3. In the eleven todos, change the citations of the block `<citations>`. Replace the lines cited now with the lines of
   the last column wherever that todo cites them for that file, in the `files:` list and in the text, where a citation
   may stand as bare lines after the file was named. Every row changes both places, except `CoverageTiers.kt` 17 to 19,
   which stands only in the list. For the row marked `gone`, delete the line of the `files:` list and the mention in the
   text (decision 8). Change no other word of a todo, and touch no completed todo and no record of a past quick task.
4. Run `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` with
   your checkout root as the working directory. A worktree has no GSD installation, so this is the one of the main
   checkout, which the lint step uses too. `git status --porcelain .claude/CLAUDE.md` must then print nothing (decision
   5). When it prints the file, a source of a generated section changed: stop and report.
5. Run the verify block. The two gates and the lint steps need no Gradle and may run side by side with the Gradle
   command. Fix a Vale or typos finding by rewording, as section 5 of the verify-before-commit skill orders.
6. Stage the fourteen files by name and commit with the subject
   `docs(quick-261225-qlf): repoint the map, ADR-0012 and the pending todos after batch 261225-ky6`.
  </action>
  <verify>
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
PLAN=.planning/quick/261225-qlf-repoint-the-copies-and-citations-that-qu/261225-qlf-PLAN.md
ends() { sed -n -e "${1%-*}p" -e "${1#*-}p"; }
count() { grep -o -E ":$1([^0-9-]|\$)" | wc -l | tr -d ' '; }
rows=0
while read -r todo name was base now; do
  file=$(git ls-files -- ":(glob)**/$name") && test -n "$file" || gate_failed "$name is tracked"
  note=$(git ls-files -- ".planning/todos/pending/2026-12-20-$todo*") && test -n "$note" || gate_failed "the todo $todo is pending"
  test "$(count "$was" <"$note")" = 0 || gate_failed "$todo still cites $name:$was"
  if test "$now" != gone; then
    text=$(git show "245e3001:$note") || gate_failed "read $todo at 245e3001"
    before=$(printf '%s\n' "$text" | count "$was") && test "$before" -gt 0 || gate_failed "$todo cited $name:$was"
    test "$(count "$now" <"$note")" = "$before" || gate_failed "$todo cites $name:$now $before times"
    text=$(git show "245e3001:$file") || gate_failed "read $name at 245e3001"
    old=$(printf '%s\n' "$text" | ends "$base") && new=$(ends "$now" <"$file") || gate_failed "read $name"
    test -n "$new" && test "$old" = "$new" || gate_failed "$name:$now holds the lines that $name:$base held at 245e3001"
  fi
  rows=$((rows + 1))
done < <(sed -n '/^<citations>$/,/^<\/citations>$/p' "$PLAN" | sed '1d;$d')
test "$rows" = 39 || gate_failed "39 rows read, not $rows"
echo "verify: $rows citations hold" )</automated>
    <!-- for each row: the old citation occurs nowhere in the todo, the new one as often as the old one did at 245e3001, and the first and the last cited line hold the text that they held at 245e3001. At HEAD the gate stops at the first row -->
    <!-- rows that the gate reports to hold: [HEAD=0 EXPECT==39 @140733e8] -->
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
S=.planning/codebase/STRUCTURE.md
L=build-logic/src/main/kotlin/courses.licences.gradle.kts
A=docs/adr/0012-dependency-licence-policy.md
named=$(grep -o 'the root package holds only the shared helpers [^;]*' "$S" | grep -o '[A-Za-z]*\.kt' | sort) || gate_failed "STRUCTURE.md names the root package"
held=$(find build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic -maxdepth 1 -name '*.kt' -exec basename {} ';' | sort) || gate_failed "read the root package"
test "$named" = "$held" || gate_failed "STRUCTURE.md names the files of the root package"
test "$(grep -c 'XML readers' "$S")" = 0 || gate_failed "STRUCTURE.md places no XML reader in qodana"
grep -q -F 'courses.licences.gradle.kts:30-39`' .planning/codebase/CONCERNS.md || gate_failed "CONCERNS.md cites lines 30-39"
test "$(sed -n '30p' "$L")" = 'val checkDependencyLicences =' || gate_failed "line 30 starts the licence check"
test "$(sed -n '39p' "$L")" = 'tasks.named("check") { dependsOn(checkDependencyLicences) }' || gate_failed "line 39 wires the licence check"
test "$(grep -c -E 'covers? [0-9]+|(Five|Seven|[0-9]+) Axoniq' "$A")" = 0 || gate_failed "ADR-0012 states no count"
test "$(grep -c -E 'io\.axoniq(\.framework)?:' "$A")" = 0 || gate_failed "ADR-0012 copies no artifact of the policy file"
grep -q -E '^- Updated on [0-9-]+ \(quick task 261225-qlf\): no decision changed\.' "$A" || gate_failed "ADR-0012 records the update"
echo "verify: the map and ADR-0012 agree with the code" )</automated>
    <!-- files of the four in the root package that STRUCTURE.md names: [HEAD=2 EXPECT==4 @140733e8] -->
    <!-- "XML readers" in STRUCTURE.md: [HEAD=1 EXPECT==0 @140733e8] -->
    <!-- citation of lines 30-39 in CONCERNS.md: [HEAD=0 EXPECT==1 @140733e8] -->
    <!-- lines of ADR-0012 with a count of cases or artifacts: [HEAD=2 EXPECT==0 @140733e8] -->
    <!-- lines of ADR-0012 with artifact coordinates: [HEAD=3 EXPECT==0 @140733e8] -->
    <!-- "Updated on" item of this task: [HEAD=0 EXPECT==1 @140733e8] -->
    <automated>mise x -- scripts/lint.sh editorconfig typos vale claude-md link-cycles link-anchors</automated>
    <!-- claude-md regenerates a copy with the pinned GSD and compares every section; about 7 seconds -->
    <automated>mise x -- ./gradlew checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <!-- the checks that read docs/adr/ -->
  </verify>
  <done>One commit holds the two map documents, ADR-0012 and the eleven todos. The 39 rows of `<citations>` hold, `STRUCTURE.md` names the four files of the root package, `CONCERNS.md` cites the licence check, ADR-0012 states no count and copies no artifact, and the `claude-md` step finds `.claude/CLAUDE.md` equal to the generator's output.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 3: Let the two weak tests hold their behaviour</name>
  <files>build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/documents/PrTemplateCheckFunctionalTest.kt</files>
  <read_first>
    - FormattingFunctionalTest.kt, lines 70-110
    - PrTemplateCheckFunctionalTest.kt, whole
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt and BinaryVersion.kt, whole
    - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/MarkdownOutline.kt, whole
  </read_first>
  <behavior>
    - A `.nvmrc` with major version 1: `verifyNodeVersion` fails with the message that another Node.js is active and that `.nvmrc` requires 1. The message of a failed probe names `.nvmrc` and the fix too, so the present assertions also pass when the probe is broken.
    - A template whose only fence line stands inside an HTML comment, with three required headings after the comment: `checkPrTemplate` passes. When the fence line opened a fence, the three headings would be hidden and the check would fail.
    - Both cases pass on the production code as it is. The red run is the one with the planted faults, in which exactly these two cases fail.
  </behavior>
  <action>
Change no file under `build-logic/src/main`.

1. In `FormattingFunctionalTest`, in the case
   `a Node major different from nvmrc fails verifyNodeVersion naming nvmrc`, replace the assertion on the bare file name
   with one that the output contains `is active, but .nvmrc requires 1.`. The name of the case, its fixture and its
   other two assertions stay.
2. In `PrTemplateCheckFunctionalTest`, add the case of block E (decision 9).
3. Run the first two commands of the verify block, one after the other. The second one clones the checkout into a
   temporary directory, copies the two changed test classes into it, plants both faults there and expects exactly the two
   cases to fail (decision 10). Note its output as the red run for the SUMMARY.
4. Stage the two files by name, then run the third and the fourth command of the verify block, one after the other,
   because they share the Gradle build of this checkout.
5. Commit with the subject
   `test(quick-261225-qlf): prove the Node.js mismatch and the comment rule of the outline`.
6. On that commit run Qodana, the last command. When it reports a finding in the two test classes, fix it at its cause,
   run the first four commands again, commit and repeat. When a finding needs a change in any other file, or Qodana
   exits with a status other than 0 and 255, stop and report. Remove the Qodana work directory of this task once Qodana
   has exited 0 and its result is noted for the SUMMARY.
  </action>
  <verify>
    <automated>git diff --quiet 140733e8 -- build-logic/src/main && mise x -- ./gradlew :build-logic:functionalTest --tests '*FormattingFunctionalTest.a Node major different*' --tests '*PrTemplateCheckFunctionalTest' spotlessCheck --console=plain</automated>
    <!-- no production code changed, and both cases pass; 13 tests in planning, under a minute -->
    <automated>( set -o pipefail
gate_failed() { echo "verify FAILED gate: $1" >&2; exit 1; }
W=$(mktemp -d) || exit 1
trap 'rm -rf "$W"' EXIT
T=build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic
M=build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic
F=formatting/FormattingFunctionalTest.kt
P=documents/PrTemplateCheckFunctionalTest.kt
git clone -q --no-hardlinks . "$W/c" || gate_failed "clone the checkout"
cp "$T/$F" "$W/c/$T/$F" && cp "$T/$P" "$W/c/$T/$P" || gate_failed "copy the two test classes"
sed -i.bak 's/^    if (exitValue != 0) {$/    if (exitValue != 0 || true) {/' "$W/c/$M/formatting/BinaryVersion.kt"
sed -i.bak 's/startsWith(COMMENT_START) -> inComment = COMMENT_END !in text$/startsWith(COMMENT_START) -> { inComment = COMMENT_END !in text; fence = fenceOpenedBy(text) }/' "$W/c/$M/documents/MarkdownOutline.kt"
grep -q 'exitValue != 0 || true' "$W/c/$M/formatting/BinaryVersion.kt" || gate_failed "the probe fault is planted"
grep -q '; fence = fenceOpenedBy(text) }' "$W/c/$M/documents/MarkdownOutline.kt" || gate_failed "the comment fault is planted"
if ( cd "$W/c" && MISE_TRUSTED_CONFIG_PATHS="$W/c" mise x -- ./gradlew :build-logic:functionalTest --tests '*FormattingFunctionalTest.a Node major different*' --tests '*PrTemplateCheckFunctionalTest' --console=plain ) >"$W/log" 2>&1; then gate_failed "the tests fail under the two faults"; fi
node_case='a Node major different from nvmrc fails verifyNodeVersion naming nvmrc() FAILED'
fence_case='a fence line inside an HTML comment does not hide the headings after it() FAILED'
grep -q -F "$node_case" "$W/log" || { tail -n 40 "$W/log"; gate_failed "the wrong-.nvmrc case notices the failed probe"; }
grep -q -F "$fence_case" "$W/log" || { tail -n 40 "$W/log"; gate_failed "the new case notices the opened fence"; }
if grep '() FAILED$' "$W/log" | grep -v -F -e "$node_case" -e "$fence_case"; then gate_failed "no other test fails"; fi
echo "verify: each planted fault fails its own test and no other" )</automated>
    <!-- failing cases under the two planted faults: [HEAD=0 EXPECT==2 @140733e8]. HEAD=0 is what the verifiers of 261225-kya and 261225-ky8 measured. Half a minute; the faults exist only in the temporary clone -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <!-- detekt, Dokka and the whole TestKit suite in its lanes, three and a half minutes in planning; tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- the regression-gate build over the content of all three tasks; needs Docker; tool timeout 1800000 ms -->
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-qlf" scripts/qodana.sh</automated>
    <!-- after the commit, because it analyses the committed HEAD; exit 0 means zero problems; needs Docker; its own work directory, because every run empties the project directory of the one it uses; tool timeout 1800000 ms -->
  </verify>
  <done>The changed assertion and the new case are committed. Both pass on the unchanged production code, each planted fault fails its own case and no other, `git diff 140733e8 -- build-logic/src/main` is empty, `:build-logic:check` and the root `build` pass, and Qodana exits 0 on the last commit that changes code.</done>
</task>

</tasks>

<threat_model>
ASVS level 1, block on high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| change of an agent or a contributor to the governance checks | the governed list decides which edits ask the author and which pull requests need the maintainer's label |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-qlf-01 | Tampering | `JavaVersionFile.kt` and `MajorVersion.kt` | medium | mitigate | both hold the rule that the governed `checkDaemonJvm` compares with, so an edit without the label could switch the check off; task 1 adds an entry and an ask rule for each |
| T-qlf-02 | Tampering | the governed list and the ask rules, edited by this task | medium | mitigate | the task edits them with the Edit tool only, stops when the author declines, and the exact-line gate, `checkClaudeAskRules` and `test-check-pr.sh` run before the commit; the pull request needs the label |
| T-qlf-03 | Repudiation | a missing entry that `checkClaudeAskRules` does not report | low | mitigate | the gate of task 1 looks for each entry as an exact line |
| T-qlf-04 | Tampering | a planted fault that reaches the production code | medium | mitigate | the faults exist only in a temporary clone that the gate deletes, and task 3 compares `build-logic/src/main` with 140733e8 |
| T-qlf-SC | Tampering | npm/pip/cargo installs | low | accept | the task installs no package and adds no dependency |
</threat_model>

<verification>
- Every command of the three verify blocks passes on the content that its task commits, Qodana on the commit of task 3
  and before the SUMMARY is committed.
- `git diff --name-only 140733e8` lists the files of `files_modified` and this task's planning files, and nothing else
  that this task changed.
- `git status --porcelain` is empty after the last commit except for this task's own planning files.
- After it merges `main`, the orchestrator runs the full `mise x -- scripts/lint.sh` and Qodana once more on the final
  head.
</verification>

<success_criteria>
- The governed list and the ask rules name `JavaVersionFile.kt` and `MajorVersion.kt` next to `SecureXml.kt`.
- The map documents describe the build-logic root package and cite the licence check as they are, and
  `.claude/CLAUDE.md` is what `generate-claude-md` writes.
- ADR-0012 states no count that the code or the policy file can contradict.
- Every line citation of a pending todo into a changed file names the lines of the cited code.
- Each of the two tests fails under its planted fault.
- No file under `build-logic/src/main` changed.
</success_criteria>

<output>
Create `.planning/quick/261225-qlf-repoint-the-copies-and-citations-that-qu/261225-qlf-SUMMARY.md` when done, with the
Verification list of the verify-before-commit skill, the red run of task 3 and the places of `<places_to_report>`.
</output>
