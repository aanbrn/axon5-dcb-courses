---
phase: quick-261225-kya
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPathFunctionalTest.kt
  - docs/upstream/0016-detekt-compiler-plugins.md
autonomous: true
requirements: [INFRA-09, INFRA-12]

estimate:
  tokens: 25000
  raw_tokens: 50000
  tasks: 1
  confidence: high

must_haves:
  truths:
    - "`MajorVersion.kt` is the only file of the main sources of build-logic that cuts a version text at its first dot and turns the first part into a number"
    - "`BinaryVersion.kt` is the only file of the main sources of build-logic that runs a binary with `--version`"
    - "The name of every file that the item creates or changes states its one purpose: `JavaVersionFile.kt` holds only the reading of `.java-version` and `VerifyFormatterBinary.kt` only its task"
    - "`verifyNodeVersion` still fails when `.nvmrc` names another major version than the active Node.js, and when `.nvmrc` names no major version"
    - "`verifyNodeVersion` and `verifyTaplo` still fail with their own `mise install` hint when the binary is not on `PATH` and when it exits with an error"
    - "`checkDaemonJvm` reports a non-numeric `.java-version` with the message of `readJavaMajorVersion`, and its other messages stay as they are"
    - "UP-0016 lists `BinaryVersion.kt` as the one probe that carries its marker, in place of the two verify tasks, and `checkUpstreamRecords` passes"
    - "The SUMMARY hands the governed entries and ask rules of `JavaVersionFile.kt` and `MajorVersion.kt` to the follow-up task of the batch"
  artifacts:
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt"
      provides: "The one rule for the major version of a version text"
      contains: "internal fun majorVersionOrNull(text: String): Int?"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt"
      provides: "The reading of .java-version, on top of the rule"
      contains: "majorVersionOrNull(text)"
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt"
      provides: "The one binary-version probe, next to the two tasks that use it"
      contains: "internal fun ExecOperations.binaryVersion(path: String, unavailable: String): String"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPathFunctionalTest.kt"
      provides: "The proof that both tasks turn a failing binary into their own hint"
      contains: "a node and a taplo that exit with an error fail their checks with a mise install hint"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt"
      provides: "The proof that verifyNodeVersion fails on a wrong .nvmrc"
      contains: "an nvmrc without a major version fails verifyNodeVersion with its text"
    - path: "docs/upstream/0016-detekt-compiler-plugins.md"
      provides: "The site list of the UP-0016 workaround with the one probe"
      contains: "formatting/BinaryVersion.kt`: `binaryVersion`"
  key_links:
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt"
      via: "readJavaMajorVersion on the text of .java-version"
      pattern: "readJavaMajorVersion\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt"
      via: "majorVersionOrNull on the text of .java-version"
      pattern: "majorVersionOrNull\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt"
      via: "majorVersionOrNull on .nvmrc and on the output of node"
      pattern: "majorVersionOrNull\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt"
      via: "the probe binaryVersion with the Node.js hint"
      pattern: "binaryVersion\\("
    - from: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt"
      to: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt"
      via: "the probe binaryVersion with the hint of the pinned tool"
      pattern: "binaryVersion\\("
---

<objective>
Give the major-version rule and the binary-version probe of build-logic one owner each. `JavaVersionFile.kt` says how a
major version is read, but `DaemonJvmConsistencyCheck` and `VerifyNodeVersion` parse it again, and `VerifyNodeVersion`
also repeats the code with which `VerifyFormatterBinary` runs a binary and reads its version. That breaks question 2 of
ADR-0029 (audit item T-74).

Purpose: a change to either rule happens in one place, and the two tasks that run a binary fail in the same way.

Output: `majorVersionOrNull` in the new `MajorVersion.kt`, `binaryVersion` in the new `BinaryVersion.kt`, the three
files that use them, two new functional tests and the updated site list of UP-0016.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-share-one-major-version-rule-and-one-binary-version-probe-in.md
@.claude/skills/verify-before-commit/SKILL.md

A quick item has no CONTEXT.md, so the decisions below are the planning decisions of this plan, taken at 245e3001, the
base of the lane branch. Planning built the change on a scratch clone of that commit. With the test changes alone,
exactly one of 12 selected tests failed, the changed message of `DaemonJvmCheckFunctionalTest`. With the change,
the focused command of the verify block, together with detekt and Dokka of build-logic, passed with 32 tests. With the
two entries of decision 6 added on the clone, `checkClaudeAskRules` passed too. Planning did not run the whole
`:build-logic:check`, the root `build` or Qodana.
</context>

<planning_decisions>
1. **`VerifyNodeVersion` stays a task of its own.** The todo proposes to make it a `VerifyFormatterBinary` with an
   optional major check. The two tasks differ in everything but the probe: the pin (`.nvmrc` or `mise.toml`), the hint,
   and the output file, which for Node.js holds only the major version, so that a patch update of Node.js keeps the
   Prettier results cached. One class would need a condition at each of these points, against question 1 of ADR-0029.
   Sharing the probe function meets the item with less change and leaves the governed `courses.root.gradle.kts` alone.
2. **The probe throws, and each task gives it the message.** Both tasks turn the same three cases, no binary, a binary
   that does not start and one that exits with an error, into one failure. The probe keeps the cause of a failed start,
   which `VerifyNodeVersion` reports today and `VerifyFormatterBinary` drops.
3. **The prefix `v` stays in `VerifyNodeVersion`.** Only Node.js writes it, and `.java-version` must not accept it.
4. **`checkDaemonJvm` takes the message of the owner.** `readJavaMajorVersion` already has one for a non-numeric file, so
   the second wording goes, and one test expectation changes with it. The check for an empty file stays, because it is
   not part of the rule and its message names the command to run.
5. **Each of the two rules gets a file of its own, which departs from the file names in the item.** The item names
   `JavaVersionFile` and `VerifyFormatterBinary` as the owners, and its end state is one owner for each rule.
   `VerifyNodeVersion` uses both rules, for `.nvmrc` and for `node`, so inside those two files each rule would serve
   more than the name of its file says (question 4 of ADR-0029), and `VerifyFormatterBinary.kt` would have two reasons to
   change (question 1). `MajorVersion.kt` goes into the root package, because `JavaVersionFile.kt` and the formatting
   package share it. `BinaryVersion.kt` goes into the formatting package, because only its two tasks use it. No file is
   renamed. The SUMMARY reports the departure.
6. **`JavaVersionFile.kt` and `MajorVersion.kt` belong on the governed list, and the batch adds them after this item.**
   The governed `checkDaemonJvm` parses `.java-version` itself today. After the change it reads the file through these
   two, which no entry covers.
   - Against entries: the same functions set the toolchain of every module and of `updateDaemonJvm`, so an edit changes
     the JDK of the build and not only the verdict of the check. The case "different majors fail and name the
     regeneration command" fails in the required `functional-test` job when the rule returns a constant. And
     `ComposeVersions.kt`, which feeds the governed `checkComposeVersions`, has no entry.
   - For entries: the boundary rule in the header of `governance/governed-paths.txt` asks whether a change to the path
     alone can make a check pass without evaluating, and a rule that returns a constant does that. The governed checks
     have functional tests as well and are listed all the same. The "Gradle code" rule of
     `.planning/codebase/CONVENTIONS.md` asks for an entry for every new file with a helper that a governance check
     relies on. Without the entries the boundary would be narrower than it is today.

   The entries win, but this item does not write them: the governed list is a hot file of the batch, and item 261225-ky7
   edits it. The follow-up task that the "Parallel work" section of the orchestrate-gsd skill runs on the branch of the
   batch before its pull request merges adds them, so no uncovered helper reaches `main`. `<places_to_report>` holds the
   exact lines. The cost that the header asks a plan to name: every later edit of either file asks the author and needs
   the label. `JavaVersionFile.kt` has not changed since the commit that created it, on 2026-11-25. `BinaryVersion.kt`
   needs no entry, because no governance check uses the probe.
7. **Two new tests pin behaviour that no test covers today:** a `.nvmrc` without a major version, such as an nvm alias,
   and a binary that exits with an error, as a mise shim does when no version of its tool is active. They pass before the
   change as well, and they guard the code that moves.
8. **One task and one commit.** Both owners meet in `VerifyNodeVersion.kt`, the edits are small, and a second commit would
   run the slow gates twice.
9. **File tools for the governed file.** `DaemonJvmConsistencyCheck.kt` is governed (`daemonjvm/**`). Its entry and ask
   rule exist, so it needs no new one. The pull request of the batch needs the `governance-approved` label.

Review questions of ADR-0029 for each whole artifact after the change:

| Artifact | Answers |
|---|---|
| `MajorVersion.kt`, `BinaryVersion.kt` | yes to all four |
| `JavaVersionFile.kt` | yes to all four; it keeps only the reading of `.java-version` and uses the rule |
| `DaemonJvmConsistencyCheck.kt` | questions 1, 3 and 4 yes; question 2 no for `existing` and for the lines that write the report, see below |
| `VerifyFormatterBinary.kt`, `VerifyNodeVersion.kt` | questions 1, 3 and 4 yes, because each file holds only its task and both use the probe and never each other; question 2 no for the lines that write the output file, see below |
| the three functional tests | yes to all four; a message in an expectation is what the test sets against the code |
| UP-0016 | yes to all four |

The copies behind the three answers "no" are older than this item and stay as they are. Their owner is the pending todo
"Share one helper file for build-logic task reports and file reads".
</planning_decisions>

<places_to_report>
These places lie outside the files of this item. The executor changes none of them and lists them in the SUMMARY.

- `governance/governed-paths.txt`, for the follow-up task of the batch (decision 6): the entries
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt` and
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt`, next to the entry of
  `SecureXml.kt` that item 261225-ky7 adds. The comment of that section names the files that are listed by file, so it
  gains both names. In the same commit `.claude/settings.json` gets the two matching rules, `Edit(/<entry>)` with each
  entry in full, at the matching place, and `./gradlew checkClaudeAskRules` proves the pairs. The entries move the lines
  below them by two, so the citations in the two todos that the plan of item 261225-ky7 names for its own shift move on
  by two more.
- `.planning/codebase/STRUCTURE.md` line 113 says that the root package holds only `ExecutableOnPath.kt` and
  `JavaVersionFile.kt`. `MajorVersion.kt` joins them.
- `.planning/todos/pending/2026-12-20-share-one-helper-file-for-build-logic-task-reports-and-file.md`:
  `DaemonJvmConsistencyCheck.kt:60-61` becomes `61-62`, in the front matter and in the text. Its list of the tasks that
  write a report also lacks `DaemonJvmConsistencyCheck.kt`, `VerifyFormatterBinary.kt` and `VerifyNodeVersion.kt`. The
  SUMMARY gives their lines as they stand in the commit of this item.
- `.planning/codebase/STACK.md` and `CONVENTIONS.md` cite the existing files, and what they say stays true. They need no
  change.
- ADR-0033 and the files of `.planning/debug/` cite the files as they were on the day of a measurement or a debug
  session. They stay as they are.
- No other place in the repository copies the major-version rule or the probe.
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

<task type="tracer" tdd="true">
  <name>Task 1: Read major versions through MajorVersion.kt and binary versions through BinaryVersion.kt only</name>
  <files>build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmCheckFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPathFunctionalTest.kt, docs/upstream/0016-detekt-compiler-plugins.md</files>
  <precondition>`docker info` succeeds, because the regression-gate build and Qodana need Docker.</precondition>
  <read_first>
    - the four main source files above that exist already, whole
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmCheckFunctionalTest.kt, lines 58-80
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/formatting/FormattingFunctionalTest.kt, lines 66-95
    - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPathFunctionalTest.kt, lines 113-135 and the helpers `executable` and `onPath`
    - docs/upstream/0016-detekt-compiler-plugins.md, the front matter and the site list of the Workaround section
  </read_first>
  <behavior>
    - Changed: `checkDaemonJvm` with a `.java-version` of `latest` fails with ".java-version must hold a numeric JDK major version, but it holds 'latest'".
    - New, true before and after: `verifyNodeVersion` with a `.nvmrc` of `lts/krypton` fails with "Cannot read a Node.js major version from 'lts/krypton'".
    - New, true before and after: with a `node` and a `taplo` first on `PATH` that only exit with status 1, `verifyNodeVersion` and `verifyTaplo` both fail, each with its own message "is not available on PATH".
    - Kept: every other case of the three test classes, unchanged. The case "a Node major different from nvmrc fails verifyNodeVersion naming nvmrc" is the proof that the item asks for.
  </behavior>
  <action>
Edit every existing file with the Edit tool and create the two new ones with the Write tool. Do not run
`spotlessApply`, which would write a governed file from the shell; fix a formatting finding with Edit. When the author
declines a prompt, stop and report.

1. Tests first.
   - `DaemonJvmCheckFunctionalTest`: change the expected message of "a non-numeric java-version fails naming the file" to
     the one of the behavior block.
   - `FormattingFunctionalTest`: after the case with the different Node major, add "an nvmrc without a major version fails
     verifyNodeVersion with its text". It asserts the FAILED outcome of `:verifyNodeVersion` and the message.
   - `ExecutableOnPathFunctionalTest`: after the case "without node on PATH", add "a node and a taplo that exit with an
     error fail their checks with a mise install hint". It writes both stand-ins with `executable` into one directory
     under `toolsDir`, runs `verifyNodeVersion` and `verifyTaplo` in one `runAndFail` with `--continue` and
     `onPath(...)`, and asserts both FAILED outcomes, "Node.js is not available on PATH, but .nvmrc requires it" and
     "taplo is not available on PATH, but mise.toml pins it". A comment says that a mise shim does the same when no
     version of its tool is active.
   - Run `mise x -- ./gradlew :build-logic:functionalTest --tests '*DaemonJvmCheckFunctionalTest' --tests '*FormattingFunctionalTest.*nvmrc*' --tests '*ExecutableOnPathFunctionalTest.a node and a taplo*' --console=plain`.
     Exactly the case of `DaemonJvmCheckFunctionalTest` fails. With any other result, stop and report.
2. Create `MajorVersion.kt` in the root package with `internal fun majorVersionOrNull(text: String): Int?`. It holds the
   rule as it stands in `readJavaMajorVersion` today (trim, cut at the first dot, number or null), and the KDoc paragraph
   that explains the rule moves to it. It names no file and no tool. In `JavaVersionFile.kt`, `readJavaMajorVersion`
   calls it and keeps its signature and its message; its KDoc points to the new function for the rule.
3. `DaemonJvmConsistencyCheck.kt`: `javaMajor` keeps its failure for a blank file and returns `readJavaMajorVersion` of the
   text otherwise. The second parse and its message go.
4. Create `BinaryVersion.kt` in the formatting package with the top-level function
   `internal fun ExecOperations.binaryVersion(path: String, unavailable: String): String`. It takes over the private
   function `runsVersion` of `VerifyFormatterBinary.kt`: it runs the binary at `path` with `--version` and returns the
   trimmed standard output. An empty `path`, a start that throws `GradleException` and an exit status other than 0 all
   fail with a `GradleException` whose message is `unavailable`, and the failed start is its cause. Use two `throw`
   statements, one for the failed start and one for the other two cases, because the `ThrowsCount` rule of detekt
   refuses a third. Keep the anonymous function with the `ExecSpec` receiver and its UP-0016 marker line. The KDoc
   describes both parameters and the failure. In `VerifyFormatterBinary.kt`, `runsVersion` and the unused imports go, and
   `verify` calls the probe with the message that it has today and writes the same two lines to `output`.
5. `VerifyNodeVersion.kt`: `verify` gets the version from `binaryVersion`, with an empty string when `executable` is absent
   and today's "not available" message as a constant of a private companion object. `parseMajor` becomes `nodeMajor`: it
   removes the prefix `v`, calls `majorVersionOrNull` and keeps its message. The functions `activeNodeVersion` and
   `missingNode`, the marker line and the unused imports go. The three task properties and the output stay as they are, so
   `courses.root.gradle.kts` does not change.
6. `docs/upstream/0016-detekt-compiler-plugins.md`: in the site list, replace the items of `VerifyFormatterBinary.kt` and
   `VerifyNodeVersion.kt` with one for `formatting/BinaryVersion.kt` that names `binaryVersion`. Set `updated` to the
   day of the commit. The counts in the Symptom section stay, because they are observations of 2026-11-28.
7. Stage the ten paths by name and run the first five checks of the verify block on exactly that content, one Gradle
   build at a time, because other agents of the batch build on the same machine. Then make one commit with the subject
   `refactor(build-logic): share one major-version rule and one binary-version probe`.
8. On that commit run Qodana. When it reports a finding, fix it at its cause, run the Gradle checks again, commit and
   repeat. Remove the Qodana work directory of this item once Qodana has exited 0 and its result is noted for the
   SUMMARY.
  </action>
  <verify>
    <automated>test "$(grep -rlF "substringBefore('.')" build-logic/src/main)" = build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/MajorVersion.kt && echo 'verify: MajorVersion.kt alone cuts a version at its first dot'</automated>
    <!-- files of the main sources that cut a version at its first dot [HEAD=3 EXPECT==1 @245e3001] -->
    <automated>test "$(grep -rlF '"--version"' build-logic/src/main)" = build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/BinaryVersion.kt && echo 'verify: BinaryVersion.kt alone asks a binary for its version'</automated>
    <!-- files of the main sources that run a binary with this argument [HEAD=2 EXPECT==1 @245e3001] -->
    <automated>mise x -- ./gradlew spotlessCheck checkUpstreamRecords checkBuildScripts checkDaemonJvm verifyNodeVersion :build-logic:functionalTest --tests '*DaemonJvmCheckFunctionalTest' --tests '*FormattingFunctionalTest' --tests '*ExecutableOnPathFunctionalTest' --tests '*ConventionsFunctionalTest*java-version*' --console=plain</automated>
    <!-- 32 tests, one to three minutes, by the load of the machine; the case for the message of .java-version fails without the change, as step 1 shows -->
    <automated>mise x -- ./gradlew :build-logic:check --console=plain</automated>
    <!-- detekt, Dokka and the whole TestKit suite in its lanes; tool timeout 1800000 ms -->
    <automated>mise x -- ./gradlew build --console=plain</automated>
    <!-- the regression-gate build, with the configuration cache and isolated projects of gradle.properties and both architecture suites; tool timeout 1800000 ms -->
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261225-kya" scripts/qodana.sh</automated>
    <!-- after the commit; exit 0 means zero problems; its own work directory, because other items may run Qodana at the same time -->
  </verify>
  <done>One commit holds the change, its tests and the UP-0016 record. Only `MajorVersion.kt` cuts a version at its first dot and only `BinaryVersion.kt` runs a binary for its version in the main sources of build-logic. `verifyNodeVersion` fails on both kinds of wrong `.nvmrc`. The 32 focused tests, `checkUpstreamRecords`, `:build-logic:check`, the root `build` and Qodana pass.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| `PATH` of the build to the probe | the build runs a binary that the environment provides |
| pull request to the version checks | a pull request can change `.nvmrc`, `.java-version` and the code that reads them |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-kya-01 | Elevation of Privilege | `binaryVersion` runs a binary by a bare name, so a warm daemon runs one from a stale `PATH` | medium | mitigate | the probe takes only the absolute path that `ExecutableOnPath` resolved, and the unchanged case "a node switched on PATH between builds of one daemon" of `ExecutableOnPathFunctionalTest` must still pass |
| T-kya-02 | Tampering | the shared code lets a wrong version pass, so Prettier or the daemon runs on a runtime that the repository does not pin | medium | mitigate | the functional tests for a different major, a missing major, a missing binary and a failing binary must fail their tasks |
| T-kya-03 | Tampering | `checkDaemonJvm` is governed, and it now reads `.java-version` through `JavaVersionFile.kt` and `MajorVersion.kt`, which are not, so an edit of one of them alone can make the check pass without evaluating | medium | mitigate | the SUMMARY hands the two entries and ask rules of `<places_to_report>` to the follow-up task of the batch, which adds them before the pull request merges (decision 6); until then the unchanged mismatch case of `DaemonJvmCheckFunctionalTest` fails when the rule returns a constant |
| T-kya-SC | Tampering | npm/pip/cargo installs | low | accept | the item installs no package and adds no dependency |
</threat_model>

<verification>
- Every command of the task's verify block passes, the first five on the staged content before the commit and Qodana on
  the commit.
- `git status --porcelain` is empty after the commit except for the item's own planning files.
- The full `mise x -- scripts/lint.sh` runs before the push of the batch branch, by the orchestrator.
</verification>

<success_criteria>
- `MajorVersion.kt` owns how a major version is read, and `BinaryVersion.kt` owns the binary-version probe.
- `JavaVersionFile.kt`, `DaemonJvmConsistencyCheck.kt`, `VerifyFormatterBinary.kt` and `VerifyNodeVersion.kt` use the
  owners and repeat neither.
- A functional test proves that `verifyNodeVersion` still fails on a wrong `.nvmrc`.
- The SUMMARY lists the places of `<places_to_report>`, with the two governed entries first, and reports decisions 5
  and 6.
</success_criteria>

<output>
Create `.planning/quick/261225-kya-share-one-major-version-rule-and-one-binary-version-probe-in/261225-kya-SUMMARY.md`
when done, with the Verification list of the verify-before-commit skill, the places of `<places_to_report>` and
decisions 5 and 6.
</output>
