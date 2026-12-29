---
phase: quick-261229-qay
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/ci/functional-test-inputs.sh
  - scripts/ci/test-functional-test-inputs.sh
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernanceHooks.kt
  - build-logic/src/main/kotlin/courses.governance.gradle.kts
  - build-logic/build.gradle.kts
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsFixtures.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckHooksFunctionalTest.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckInputShapeFunctionalTest.kt
  - scripts/governance/governed-paths.sh
  - scripts/governance/test-check-pr.sh
  - governance/governed-paths.txt
  - docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
  - docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
  - docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
  - .planning/codebase/TESTING.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/todos/completed/2026-12-20-make-the-shell-governed-paths-grammar-the-only-implementatio.md
  - .planning/todos/completed/2026-12-20-cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md
  - .planning/todos/completed/2026-12-20-give-the-list-of-mise-config-locations-one-owner.md
files_deleted:
  - build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernedPaths.kt
  - build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernedPathsFormatFunctionalTest.kt
  - .planning/todos/pending/2026-12-20-make-the-shell-governed-paths-grammar-the-only-implementatio.md
  - .planning/todos/pending/2026-12-20-cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md
  - .planning/todos/pending/2026-12-20-give-the-list-of-mise-config-locations-one-owner.md
autonomous: true
requirements: [AIDEV-06, AIDEV-08]

estimate:
  tokens: 35000
  raw_tokens: 70000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "scripts/governance/governed-paths.sh is the only implementation of the grammar and of the matching, and checkClaudeGovernanceSettings asks its functions"
    - "Every malformed list, unmatched entry and wrong hook setting that fails the check today still fails it, and a malformed line is reported with its number and the reason"
    - "Without bash, without the library, without the list, or with a library that fails or prints nothing, the check fails and never reads the list as empty"
    - "The library and the list are inputs of the task, so a change of either one runs the check again, with the configuration cache on"
    - "The mise locations stand once, in governance/governed-paths.txt, and a location added there counts as an input of the functional tests without any other edit"
    - "scripts/ci/functional-test-inputs.sh fails and writes no decision when it cannot read the governed list, or when a mise entry of the list cannot become a pathspec, and then it names the entry"
    - "The header of the list cites the shell file for the grammar and ADR-0041 for the boundary, names no consumer, and every entry keeps its reason"
    - "The entries of the list are the same before and after, and the governed files of the tree differ only by the deleted GovernedPaths.kt"
    - "The three todos lie in .planning/todos/completed with their outcome, and unit E10 of the work plan is marked as done"
  artifacts:
    - path: "build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt"
      provides: "The check of the ask rules and hooks, which runs the functions of the shell library"
      contains: "governedPathsLibrary"
    - path: "build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckFunctionalTest.kt"
      provides: "The cases of a missing, broken and silent library, of a missing list and of a missing bash"
      contains: "a library that gives no answer fails instead of governing nothing"
    - path: "scripts/ci/functional-test-inputs.sh"
      provides: "The inputs of the functional tests, with the mise locations read from the governed list"
      contains: "governed_globs"
    - path: "scripts/ci/test-functional-test-inputs.sh"
      provides: "The cases of an added and a removed location, of an entry that is no pathspec, and of a malformed and a missing list"
      contains: "governed list, an added mise location"
    - path: "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
      provides: "The whole boundary rule, the part from the header of the list included"
      contains: "A path is governed when a change to it alone"
  key_links:
    - from: "build-logic/src/main/kotlin/courses.governance.gradle.kts"
      to: "scripts/governance/governed-paths.sh"
      via: "the task input governedPathsLibrary, run by the bash that ExecutableOnPath resolves"
      pattern: "governedPathsLibrary\\.set"
    - from: "build-logic/build.gradle.kts"
      to: "scripts/governance/governed-paths.sh"
      via: "a declared input of the functional tests, because the fixtures copy the file"
      pattern: "\\.\\./scripts/governance/governed-paths\\.sh"
    - from: "scripts/ci/functional-test-inputs.sh"
      to: "governance/governed-paths.txt"
      via: "governed_globs of the sourced library"
      pattern: "governed_globs \"\\$SCRIPT_DIR/\\.\\./\\.\\./governance/governed-paths\\.txt\""
    - from: "governance/governed-paths.txt"
      to: "docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md"
      via: "the citation in the header"
      pattern: "ADR-0041 decides which"
---

<objective>
The grammar of `governance/governed-paths.txt` has one implementation, `scripts/governance/governed-paths.sh`, as the
author decided on 2026-12-20. The Gradle check asks that script, the Kotlin twin and its tests go, the header of the
list cites the owners instead of repeating them, and the CI script that knew the mise locations by heart reads them from
the list.

Purpose: this list decides which edits ask the author and which pull requests need the label. Two parsers, a header and
a second copy of the mise names had to be kept equal by hand (ADR-0029, questions 2 and 3).
Output: one task that runs the shell functions, one CI script that reads the list, a shorter header, the boundary rule
in ADR-0041, the tests, and three closed todos.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-20-make-the-shell-governed-paths-grammar-the-only-implementatio.md
@.planning/todos/pending/2026-12-20-cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md
@.planning/todos/pending/2026-12-20-give-the-list-of-mise-config-locations-one-owner.md
@.claude/skills/verify-before-commit/SKILL.md
@scripts/governance/governed-paths.sh
@scripts/ci/functional-test-inputs.sh
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt
@build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt
</context>

<evidence>
Measured on 2026-12-29 at `5b96f29a` in throwaway clones, with the texts below applied.

| Trial | Result |
| ----- | ------ |
| `test-functional-test-inputs.sh` with the test part of S1 on the old script | the new cases fail, 11 of them |
| the same with all of S1 and nothing else | 175 passed (161 before) |
| the same with S1 and S2, under bash 3.2 and Homebrew bash 5 | 177 passed under both |
| `.config/mise.**.toml` in the list and a changed `.config/mise.new.toml`, without the stop at such an entry | the suite was skipped without a word; 2 cases fail |
| The new functional tests on the old production code | 3 of 35 fail: no bash, no answer, the message of an empty list |
| The functional tests of the check with S2 | all 35 pass, about 25 s |
| `checkAdrs`, `spotlessCheck`, `detektMain` and `detektFunctionalTest` of build-logic | pass |
| P1 on the final texts | exits with 0, 18 lines ok, 24 s; 111 entries before and after, 229 files before and 228 after |
| P1 on the unchanged base | exits with 1: the parser still there, and the empty, silent and missing library unnoticed |
| P1 on `5b96f29a` with quick task 261229-o5h merged in, then S1, S2, S3 and F1 | exits with 0, all texts apply |
| All shell tests under the environment of a runner (`shell-tests-and-isolation`) | pass, 458 s; run before the last three cases of S1 |
| The other half of `scripts/lint.sh` | each step passed, `claude-md` with a link to the GSD installation; the ones that read S1 and F1 ran again on the final texts |
| A library that succeeds and prints nothing, planted | 119 of 170 cases of `test-check-pr.sh` fail, and 15 of `test-functional-test-inputs.sh` |

Not tried: `:build-logic:check` as a whole, `./gradlew build`, the architecture suites and Qodana. Tasks 2 and 3 run them.
</evidence>

<planning_decisions>
**The check runs the functions, as `RenderDiagrams` runs docker.** `ExecutableOnPath` resolves `bash`, `ExecOperations`
starts it by its absolute path, the library and the list are `@InputFile`s, and the path of bash is `@Internal`, because
it does not change the answer. The task starts `source "$1" && "${@:2}"` with the library, the function and its arguments
as positional parameters, so no path ever becomes program text. A command-line mode of `governed-paths.sh` would be a new
interface for one caller, and the file promises to define functions only.

**No answer is a problem.** `governed_globs` counts only when it ends with 0 and prints an entry. Otherwise the check
fails with the lines of the library, or with its exit value when it says nothing. The matcher answers "governed" only by
exit value 0, so a broken matcher reads as "is not a governed path", which fails too.

**What each reader does when something is missing, and the test that proves it.**

| Failure | `checkClaudeGovernanceSettings` | `functional-test-inputs.sh` |
| ------- | ------------------------------- | --------------------------- |
| No library | Gradle names the missing input: "without bash, the library or the list the check fails" | "governed-paths.sh, missing: decides nothing" |
| A library without the function | "a library that gives no answer fails instead of governing nothing" | "governed-paths.sh, empty: decides nothing" |
| The function fails | the same test, exit values 3 and 1 | "governed list, malformed: decides nothing" |
| The function succeeds and prints nothing | the same test, exit value 0 | "governed-paths.sh, no answer: decides nothing" |
| The matcher is missing | the same test, "is not a governed path" | does not use it |
| No list | "without bash, the library or the list the check fails" | "governed list, missing: decides nothing" |
| A mise entry with `**` elsewhere than in a final `/**` | matches it like any other entry | "governed list, a mise entry that is no pathspec: decides nothing" |
| A malformed list, a list without entries | the two tests of the input shape, P1 on the real list | "governed list, malformed: names the reason" |
| No bash | "without bash, the library or the list the check fails" | cannot start |

The hooks and `check-pr.sh` do not change. Their cases for a missing or unusable list and library stay in
`test-hook-protocol.sh`, `test-check-pr.sh` and `test-governed-paths.sh`.

**The functional tests keep what the shell tests cannot show.** K1 to K8 have twins in `test-check-pr.sh` (G1 to G9), so
they go. K9, two equal entries that expect one rule, tests the check itself and moves to
`ClaudeSettingsGovernanceCheckFunctionalTest`. One malformed list stays as an end-to-end case. The fixtures copy the real
library, so it becomes a declared input of the functional tests and of the CI script.

**The CI script reads the list instead of a test comparing two lists.** It can read the owner, so no copy is needed. It
takes the entries with `mise` in their name and `.tool-versions`. `mise.toml` and `mise.lock` stay compared by content and
`.mise/locks/` stays no input, as before. The guard against an empty answer costs four lines. Without it a library that
prints nothing would skip the suite for a change of a mise file.

**An entry that is no pathspec stops the script.** The grammar allows `**` anywhere, and the script compares with literal
pathspecs, so it can take a file or a directory with a final `/**` and nothing else. Any other mise entry would match
nothing and skip the suite. The script names it and ends, for every event, so the pull request that adds the entry sees
it. The other way, matching the changed names with `first_governed_glob` as `check-pr.sh` does, has a gap of its own: git
prints a name such as `mise/é.toml` quoted, which no entry matches (tried). It would need a second reading of the names
with NUL separators next to the pathspecs of the other inputs. An entry is text that the author of a pull request
controls, so the script prints it with `print_files`, inside the stop-commands block that its header promises. That is why
the loop stands below this function.

**The boundary rule moves whole.** ADR-0041 had the rule on the required jobs but not the general one from lines 17 to 27
of the header. It now opens the Decision Outcome there, in the same words as far as the sentence allows. The remark on
`**/` moves to `glob_match`. The cost paragraph, the exclusions, the residual and the reasons of the entries stay.

**Owners (ADR-0029).** Grammar and matching: `governed-paths.sh`. Boundary: ADR-0041. The hooks: ADR-0015. The lanes and
inputs of the functional tests: ADR-0033. The trust boundary of the gate: ADR-0003, which does not change.

**Assumptions.** Every place that runs `check` has bash: the CI runners, macOS and Linux do. Entries are printable ASCII,
one per line, because the grammar says so. A new mise location has `mise` in its name.

**Governed paths.** Edit them with the file tools only. The pull request needs the label `governance-approved`.

- Edited: `scripts/ci/functional-test-inputs.sh`, `scripts/ci/test-functional-test-inputs.sh`,
  `ClaudeSettingsGovernanceCheck.kt`, `GovernanceHooks.kt`, `courses.governance.gradle.kts`,
  `build-logic/build.gradle.kts`, `scripts/governance/governed-paths.sh`, `scripts/governance/test-check-pr.sh`,
  `governance/governed-paths.txt`.
- Deleted: `GovernedPaths.kt`, with one `git rm`, which no hook sees. The author gave permission on 2026-12-29 to delete
  this one file that way in this task.

**Found on the way, not part of this task.** Name these in the SUMMARY, so that the orchestrator can put them to the
author.

- `check-pr.sh` and the hooks trust the exit value of `governed_globs`. A library that succeeds and prints nothing would
  pass there. The required Lint job catches such a library (119 failing cases), and now the build job does too.
- Comments of `ci.yml` still cite ADR-0010 and its amendments for decisions that moved to ADR-0033. S1 corrects the same
  citation in the header of `functional-test-inputs.sh`.
- Two pending todos of 2026-12-23 name lines that this task removes: the one on renaming `check-pr.sh` (the line in the
  library, the one in the list and the deleted test) and the one on shared shell libraries (`governed-paths.sh`, done).
</planning_decisions>

<detector_outcomes>
- ai-integration (external API coverage): does not apply. No external API or SDK is integrated.
- assumption-delta: skipped, a quick task has no phase section in the roadmap. The assumptions are listed above.
- schema-gate: does not apply. No schema or migration file changes.
- security: fires; `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<safety>
- Edit the governed files with the file tools only, never with a shell write, and that includes the texts below. When a
  prompt is declined, stop and report.
- P1 plants its defects in a clone that it removes. Never plant one in this checkout.
- Do not touch `.claude/CLAUDE.md`, any map document under `.planning/codebase/` but `TESTING.md`, ADR-0004, 0010, 0032, 0048, 0054 and 0055,
  `docs/tooling.md`, `docs/agent-skills-survey.md`, `docs/upstream/**`, `scripts/doctor.sh` and `.claude/skills/**`. Other
  lanes own them. In the work plan note, change only unit E10.
- `.planning/STATE.md` belongs to the orchestrator, who also updates the links to the three todos there.
- Never open, print or stage `.env`. No `git stash`, no push, no `lefthook install`.
- Other lanes use Gradle on this machine: one Gradle call at a time, and never stop a Gradle daemon. Run one full build,
  in task 2, and one Qodana run, in task 3.
- File watching of Gradle can miss an edit made right before a build. When a run that must fail passes, look whether its
  task ran, and run it again with `--no-watch-fs`.
</safety>

<texts>
Use these texts word for word. They passed the checks in the trial.

**S1. The mise locations come from the governed list** (task 1):

```diff
diff --git a/scripts/ci/functional-test-inputs.sh b/scripts/ci/functional-test-inputs.sh
index b54a6d45..9124e218 100755
--- a/scripts/ci/functional-test-inputs.sh
+++ b/scripts/ci/functional-test-inputs.sh
@@ -8,8 +8,8 @@
 # minutes in four lanes, while most pull requests (documentation, upstream records, domain code) change nothing it
 # reads. The job still has to end with `success`: the required `ci-success` context counts a job that was skipped as a
 # whole as a failure (docs/adr/0001-workflow-permissions-and-required-checks.md), so the skip happens step by step
-# inside a job that always runs. docs/adr/0010-test-levels-as-jvm-test-suites.md records the decision (amendment of
-# 2026-12-01), the parallel suite (the two amendments of 2026-12-02) and the mise comparison (the second of them).
+# inside a job that always runs. docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md records the decision,
+# the parallel suite and the mise comparison.
 #
 # The base. For a `pull_request` event actions/checkout checks out a merge commit of the pull request into its base
 # branch. Its first parent is that base, and `fetch-depth: 2` is enough to have both parents. Comparing HEAD with its
@@ -27,10 +27,11 @@
 #      init script lives there and the job runs the other scripts of that directory.
 #   3. The environment of the job itself: the workflow, the local maven-central-mirror action, and every mise
 #      configuration, lock and rc location that mise reads at the root, which decide the shfmt and taplo the job
-#      installs. Node.js and the JDK come from .nvmrc and .java-version (groups 2 and 1). Of mise.toml and mise.lock
-#      the job reads only `min_version`, `[settings]`, `[env]` and the entries of the two tools it installs, so a change
-#      of either file counts only when it changes more than the `[tools]` entries of other tools (below).
-#      .mise/locks holds the sidecar lock files of npm and pipx tools the job never installs and is no input.
+#      installs. governance/governed-paths.txt lists these locations. Node.js and the JDK come from .nvmrc and
+#      .java-version (groups 2 and 1). Of mise.toml and mise.lock the job reads only `min_version`, `[settings]`,
+#      `[env]` and the entries of the two tools it installs, so a change of either file counts only when it changes more
+#      than the `[tools]` entries of other tools (below). .mise/locks holds the sidecar lock files of npm and pipx tools
+#      the job never installs and is no input.
 #
 # The mise comparison. For each of mise.toml and mise.lock that the merge changes, the script writes the base and head
 # versions to a temporary directory and compares them with `python3 -I` and the standard library's tomllib, after
@@ -45,9 +46,10 @@
 # that to stay cacheable), and scripts/ci/test-functional-test-inputs.sh then fails until the file is listed here.
 #
 # What it never does: skip on an event other than `pull_request`, skip when HEAD is not a merge commit with both
-# parents present, print file names outside a `::stop-commands::` block under Actions (a changed file name is text a
-# pull request author controls and could look like a workflow command), or write anything but `skip=true` or
-# `skip=false` to GITHUB_OUTPUT. A git failure fails the step, which fails the job and never skips the suite.
+# parents present, print a file name or an entry of the governed list outside a `::stop-commands::` block under Actions
+# (it is text a pull request author controls and could look like a workflow command), or write anything but `skip=true`
+# or `skip=false` to GITHUB_OUTPUT. A git failure or a governed list that it cannot use fails the step, which fails the
+# job and never skips the suite.
 #
 # Usage: functional-test-inputs.sh   (no arguments; run inside the checkout, it acts on the repository of the current
 #                                     directory)
@@ -57,11 +59,19 @@
 #   GITHUB_OUTPUT      the file that receives `skip=true` or `skip=false`; nothing is written when it is empty
 #   GITHUB_ACTIONS     when `true`, the decision also prints annotations and the listings sit in a stop-commands block
 #
-# Exit codes: 0 for every decision; 2 for a usage error; any other status is a failed git command.
+# Exit codes: 0 for every decision; 2 for a usage error; any other status is a failed git command or an unusable
+# governed list.
 set -euo pipefail
 
+# The grammar of the governed list asks for byte-wise comparison.
+export LC_ALL=C
+
+SCRIPT_DIR=$(cd -P -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../governance/governed-paths.sh"
+
 # Git pathspecs: files, or directories whose whole content counts.
-readonly INPUTS=(
+INPUTS=(
   # 1. The suite and the build that compiles and runs it.
   build-logic
   settings.gradle.kts
@@ -85,23 +95,11 @@ readonly INPUTS=(
   .nvmrc
   renovate.json5
   scripts/ci
+  scripts/governance/governed-paths.sh
 
-  # 3. The environment of the job: the workflow, its local action and the mise configuration, lock and rc files.
-  # mise.toml and mise.lock are compared apart (see JOB_TOOLS), and changed names below .mise/locks are dropped.
+  # 3. The environment of the job: the workflow, its local action and, added below, the mise locations.
   .github/workflows/ci.yml
   .github/actions/maven-central-mirror
-  .mise
-  .mise.toml
-  mise.local.toml
-  .mise.local.toml
-  mise
-  .config/mise.toml
-  .config/mise.local.toml
-  .config/mise
-  .tool-versions
-  .miserc.toml
-  .miserc.local.toml
-  .config/miserc.toml
 )
 
 # The tools the job installs: equal to the `install_args` of the mise-action step of the functional-test job in
@@ -173,6 +171,29 @@ print_files() {
   fi
 }
 
+# The mise locations are the entries of the governed list that have mise in their name, and .tool-versions. An entry
+# that names a file, or a directory with `/**`, becomes a pathspec, and any other `**` stops the script, because a
+# literal pathspec cannot match it. mise.toml and mise.lock are compared apart (see JOB_TOOLS).
+governed=$(governed_globs "$SCRIPT_DIR/../../governance/governed-paths.txt")
+if [[ -z $governed ]]; then
+  echo "functional-test-inputs: governed-paths.sh gave no answer" >&2
+  exit 1
+fi
+while IFS= read -r entry; do
+  case $entry in
+  mise.toml | mise.lock | '.mise/locks/**') ;;
+  *mise* | .tool-versions)
+    if [[ ${entry%'/**'} == *'**'* ]]; then
+      echo "functional-test-inputs: a mise entry of the governed list is neither a file nor a directory with /**:" >&2
+      print_files "$entry" >&2
+      exit 1
+    fi
+    INPUTS+=("${entry%'/**'}")
+    ;;
+  esac
+done <<<"$governed"
+readonly INPUTS
+
 cd "$(git rev-parse --show-toplevel)"
 
 event=${GITHUB_EVENT_NAME:-}
@@ -197,9 +218,7 @@ fi
 # deletion there, and forced path quoting keeps every name on one line.
 diff_names=(git --literal-pathspecs -c core.quotePath=true diff --no-renames --name-only HEAD^1 HEAD)
 changed=$("${diff_names[@]}")
-# The sidecar lock files of the npm and pipx tools under .mise/locks are no input. A quoted name below it fails this
-# prefix match and still counts, which is the safe side.
-changed_inputs=$("${diff_names[@]}" -- "${INPUTS[@]}" | { grep -v '^\.mise/locks/' || true; })
+changed_inputs=$("${diff_names[@]}" -- "${INPUTS[@]}")
 changed_count=$(grep -c . <<<"$changed" || true)
 
 # compare_mise_file <file>: sets mise_counts to `true` when the merge's change of the file counts as an input, which is
diff --git a/scripts/ci/test-functional-test-inputs.sh b/scripts/ci/test-functional-test-inputs.sh
index 2bbe5596..3eae27b3 100755
--- a/scripts/ci/test-functional-test-inputs.sh
+++ b/scripts/ci/test-functional-test-inputs.sh
@@ -2,7 +2,7 @@
 # SPDX-License-Identifier: MIT
 # Self-contained tests for functional-test-inputs.sh, which decides whether the `functional-test` job of ci.yml runs the
 # build-logic TestKit suite. Every case builds a throwaway git repository with a real `git merge --no-ff` merge commit
-# (the commit actions/checkout checks out for a pull request), runs the real script inside it and proves six things:
+# (the commit actions/checkout checks out for a pull request), runs the real script inside it and proves seven things:
 # a pull request that changes none of the suite's inputs is skipped, with the changed files listed and a notice shown;
 # a pull request that changes any one input runs the suite and names that input; every other event, a checkout that
 # lacks the two merge parents and a missing GITHUB_OUTPUT never skip the suite by accident; changed file names cannot
@@ -11,7 +11,8 @@
 # functional test copies out of the repository (the drift guard, which reads the real checkout); and a change of
 # mise.toml or mise.lock counts only when it changes more than the `[tools]` entries of tools the job does not install,
 # with malformed TOML, a failing python3 and a missing file on either side running the suite, and the script's
-# job-tool list equal to the functional-test job's `install_args` (section 11, whose drift guard reads ci.yml).
+# job-tool list equal to the functional-test job's `install_args` (section 11, whose drift guard reads ci.yml). The last
+# section proves that the script takes the mise locations from the governed list and decides nothing without it.
 # The spec list and the negative list below are the executable specification of the input list, kept apart from the
 # script's own array on purpose.
 set -euo pipefail
@@ -256,6 +257,7 @@ SPEC_PATHS=(
   scripts/ci/maven-central-mirror.init.gradle.kts
   scripts/ci/retry-on-rate-limit.sh
   scripts/ci/functional-test-inputs.sh
+  scripts/governance/governed-paths.sh
   .github/workflows/ci.yml
   .github/actions/maven-central-mirror/action.yml
   mise.toml
@@ -265,6 +267,8 @@ SPEC_PATHS=(
   .mise.local.toml
   mise/config.toml
   .mise/config.toml
+  .mise/config.local.toml
+  .mise/conf.d/tools.toml
   .config/mise.toml
   .config/mise.local.toml
   .config/mise/config.toml
@@ -601,6 +605,59 @@ OUT="script: '$script_tools', workflow: '$workflow_tools'"
 same_tools() { [[ -n $script_tools && $script_tools == "$workflow_tools" ]]; }
 expect "mise, drift guard: the job-tool list equals the functional-test job's install_args" same_tools
 
+# --- 12. the mise locations come from the governed list ---------------------------------------------------
+
+# new_tree: copies the script with the library and the list it reads into a tree of its own, which a case then changes,
+# and makes run_script run that copy. Sets TREE and SCRIPT.
+TREE=''
+new_tree() {
+  TREE="$TMP/tree-$CASE"
+  mkdir -p "$TREE/scripts/ci" "$TREE/scripts/governance" "$TREE/governance"
+  cp "$SCRIPT_DIR/functional-test-inputs.sh" "$TREE/scripts/ci/"
+  cp "$REPO_ROOT/scripts/governance/governed-paths.sh" "$TREE/scripts/governance/"
+  cp "$REPO_ROOT/governance/governed-paths.txt" "$TREE/governance/"
+  SCRIPT="$TREE/scripts/ci/functional-test-inputs.sh"
+}
+# decides_nothing: the step fails and writes no decision.
+decides_nothing() { [[ $CODE -ne 0 && ! -s $OUTFILE ]]; }
+
+new_repo
+pr_merge .config/mise.new.toml .tool-versions
+new_tree
+echo '.config/mise.new.toml' >>"$TREE/governance/governed-paths.txt"
+run_pr "$REPO"
+expect "governed list, an added mise location: runs the suite" runs_suite
+expect "governed list, an added mise location: names it" has_line '  .config/mise.new.toml'
+
+echo '.config/mise.**.toml' >>"$TREE/governance/governed-paths.txt"
+run_pr "$REPO" GITHUB_ACTIONS=true
+expect "governed list, a mise entry that is no pathspec: decides nothing" decides_nothing
+expect "governed list, a mise entry that is no pathspec: names it in a stop-commands block" \
+  wrapped_in_stop_block '  .config/mise.**.toml'
+
+grep -vFx '.tool-versions' "$REPO_ROOT/governance/governed-paths.txt" >"$TREE/governance/governed-paths.txt"
+run_pr "$REPO"
+expect "governed list, a removed mise location: is no input any more" skips_suite
+
+printf 'mise\t.toml\n' >>"$TREE/governance/governed-paths.txt"
+run_pr "$REPO"
+expect "governed list, malformed: decides nothing" decides_nothing
+expect "governed list, malformed: names the reason" contains 'entry contains a character outside printable ASCII'
+rm "$TREE/governance/governed-paths.txt"
+run_pr "$REPO"
+expect "governed list, missing: decides nothing" decides_nothing
+
+new_tree
+: >"$TREE/scripts/governance/governed-paths.sh"
+run_pr "$REPO"
+expect "governed-paths.sh, empty: decides nothing" decides_nothing
+echo 'governed_globs() { :; }' >"$TREE/scripts/governance/governed-paths.sh"
+run_pr "$REPO"
+expect "governed-paths.sh, no answer: decides nothing" decides_nothing
+rm "$TREE/scripts/governance/governed-paths.sh"
+run_pr "$REPO"
+expect "governed-paths.sh, missing: decides nothing" decides_nothing
+
 echo
 echo "$passed passed, $failed failed"
 [[ $failed -eq 0 ]]
```

**S2. The check asks the shell library** (task 2). The two deletions are not in the diff:

```diff
diff --git a/build-logic/build.gradle.kts b/build-logic/build.gradle.kts
index 771cf496..849a0980 100644
--- a/build-logic/build.gradle.kts
+++ b/build-logic/build.gradle.kts
@@ -329,6 +329,7 @@ tasks
                 "../.nvmrc",
                 "../renovate.json5",
                 "../scripts/ci/maven-central-mirror.init.gradle.kts",
+                "../scripts/governance/governed-paths.sh",
             )
             .withPropertyName("repoFiles")
             .withPathSensitivity(PathSensitivity.RELATIVE)
diff --git a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
index 32eb4acd..b7a459d6 100644
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt
@@ -5,6 +5,7 @@ import java.io.File
 import java.nio.channels.FileChannel
 import java.nio.file.Files
 import java.nio.file.Path
+import java.nio.file.StandardCopyOption
 import java.nio.file.StandardOpenOption
 import org.gradle.testkit.runner.BuildResult
 import org.gradle.testkit.runner.GradleRunner
@@ -122,14 +123,14 @@ class GradleFixture(
     fun read(path: String): String = Files.readString(projectDir.resolve(path))
 
     /**
-     * Copies the repository file at [relativePath] to the same relative location in the fixture.
+     * Copies the repository file at [relativePath] to the same relative location in the fixture, over a file there.
      *
      * @return the absolute path of the copy.
      */
     fun copyFromRepo(relativePath: String): Path {
         val target = projectDir.resolve(relativePath)
         Files.createDirectories(target.parent)
-        return Files.copy(repoRoot.resolve(relativePath), target)
+        return Files.copy(repoRoot.resolve(relativePath), target, StandardCopyOption.REPLACE_EXISTING)
     }
 
     /** Adds the project with the given Gradle [projectPath], for example `:lib`, to the build. */
diff --git a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsFixtures.kt b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsFixtures.kt
index 5507903f..b09f0e84 100644
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsFixtures.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsFixtures.kt
@@ -21,6 +21,9 @@ internal const val HOOK_SCRIPTS_ENTRY = "scripts/governance/**"
 /** The ask rule for [HOOK_SCRIPTS_ENTRY]. */
 internal const val HOOK_SCRIPTS_RULE = "Edit(/$HOOK_SCRIPTS_ENTRY)"
 
+/** The library with the grammar of the governed list, relative to the repository root. */
+internal const val GOVERNED_PATHS_LIBRARY = "scripts/governance/governed-paths.sh"
+
 /** The `timeout` of a hook handler in the fixtures; the check accepts any. */
 private const val HOOK_TIMEOUT_SECONDS = 30
 
@@ -64,6 +67,16 @@ internal fun claudeSettings(
 /** The ask rules for the governed [entries]: one `Edit(/<entry>)` rule each, plus [CONFIG_SET_RULE]. */
 internal fun askRules(entries: List<String>): List<String> = entries.map { "Edit(/$it)" } + CONFIG_SET_RULE
 
+/**
+ * Writes the [settings] and the governed [paths] that `checkClaudeGovernanceSettings` compares, and the repository's
+ * own library that it reads the paths with.
+ */
+internal fun GradleFixture.writeSettingsAndPaths(settings: String, paths: String) {
+    file(".claude/settings.json", settings)
+    file("governance/governed-paths.txt", paths)
+    copyFromRepo("scripts/governance/governed-paths.sh")
+}
+
 /** Writes both governance hook scripts, which `checkClaudeGovernanceSettings` requires to exist. */
 internal fun GradleFixture.writeHookScripts() {
     listOf(EDIT_HOOK, MERGE_HOOK).forEach { file(it, "#!/usr/bin/env bash\nexit 0\n") }
diff --git a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckFunctionalTest.kt b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckFunctionalTest.kt
index 719712ac..54622d2e 100644
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckFunctionalTest.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckFunctionalTest.kt
@@ -7,6 +7,7 @@ import io.kotest.matchers.collections.shouldBeIn
 import io.kotest.matchers.collections.shouldContain
 import io.kotest.matchers.string.shouldContain
 import io.kotest.matchers.string.shouldNotContain
+import java.nio.file.Files
 import java.nio.file.Path
 import org.gradle.testkit.runner.TaskOutcome
 import org.junit.jupiter.api.Test
@@ -25,8 +26,7 @@ class ClaudeSettingsGovernanceCheckFunctionalTest {
         paths: String = GOVERNED,
     ): GradleFixture =
         GradleFixture.governance(projectDir).apply {
-            file(".claude/settings.json", settings)
-            file("governance/governed-paths.txt", paths)
+            writeSettingsAndPaths(settings, paths)
             writeHookScripts()
         }
 
@@ -105,6 +105,50 @@ class ClaudeSettingsGovernanceCheckFunctionalTest {
         result.task(":$TASK")?.outcome shouldBeIn GradleFixture.PASSED
     }
 
+    @Test
+    fun `a governed path listed twice expects one rule`() {
+        val twice = GOVERNED + "  mise.lock\n"
+
+        fixture(paths = twice).run(TASK).task(":$TASK")?.outcome shouldBeIn GradleFixture.PASSED
+
+        val duplicated = settings(*(EXPECTED + "Edit(/mise.lock)").toTypedArray())
+        fixture(duplicated, twice).runAndFail(TASK).output shouldContain "duplicated: Edit(/mise.lock)"
+    }
+
+    @Test
+    fun `a library that gives no answer fails instead of governing nothing`() {
+        val fixture = fixture()
+        val library = fixture.read(GOVERNED_PATHS_LIBRARY)
+        fixture.run(TASK)
+
+        mapOf(
+                "" to "governed_globs: command not found",
+                "governed_globs() { return 3; }" to "$GOVERNED_PATHS_LIBRARY gave no answer, exit value 3",
+                "governed_globs() { :; }" to "$GOVERNED_PATHS_LIBRARY gave no answer, exit value 0",
+                "governed_globs() { echo mise.toml; return 1; }" to
+                    "$GOVERNED_PATHS_LIBRARY gave no answer, exit value 1",
+                "$library\nunset -f first_governed_glob" to "hook script $EDIT_HOOK is not a governed path",
+            )
+            .forEach { (broken, problem) ->
+                fixture.file(GOVERNED_PATHS_LIBRARY, "$broken\n")
+
+                fixture.runAndFail(TASK).output shouldContain problem
+            }
+    }
+
+    @Test
+    fun `without bash, the library or the list the check fails`() {
+        val fixture = fixture()
+
+        fixture.runAndFailWithout("bash", TASK, "--rerun").output shouldContain "bash was not found on the PATH"
+
+        listOf(GOVERNED_PATHS_LIBRARY, "governance/governed-paths.txt").forEach {
+            Files.delete(projectDir.resolve(it))
+
+            fixture.runAndFail(TASK).output shouldContain "$it' which doesn't exist"
+        }
+    }
+
     @Test
     fun `a second run with unchanged inputs is up to date and a drift is still reported`() {
         val fixture = fixture()
diff --git a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckHooksFunctionalTest.kt b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckHooksFunctionalTest.kt
index 93831449..3d8a8717 100644
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckHooksFunctionalTest.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckHooksFunctionalTest.kt
@@ -24,8 +24,10 @@ class ClaudeSettingsGovernanceCheckHooksFunctionalTest {
         scripts: Boolean = true,
     ): GradleFixture =
         GradleFixture.governance(projectDir).apply {
-            file(".claude/settings.json", claudeSettings(askRules(entries), hooks, extra))
-            file("governance/governed-paths.txt", entries.joinToString("\n", postfix = "\n"))
+            writeSettingsAndPaths(
+                claudeSettings(askRules(entries), hooks, extra),
+                entries.joinToString("\n", postfix = "\n"),
+            )
             if (scripts) {
                 writeHookScripts()
             }
diff --git a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckInputShapeFunctionalTest.kt b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckInputShapeFunctionalTest.kt
index d26665c1..0ad2a371 100644
--- a/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckInputShapeFunctionalTest.kt
+++ b/build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckInputShapeFunctionalTest.kt
@@ -3,6 +3,7 @@ package io.github.aanbrn.courses.buildlogic.governance
 
 import io.github.aanbrn.courses.buildlogic.GradleFixture
 import io.kotest.matchers.string.shouldContain
+import io.kotest.matchers.string.shouldNotContain
 import java.nio.file.Path
 import org.junit.jupiter.api.Test
 import org.junit.jupiter.api.io.TempDir
@@ -15,10 +16,7 @@ class ClaudeSettingsGovernanceCheckInputShapeFunctionalTest {
     @TempDir lateinit var projectDir: Path
 
     private fun fixture(settings: String, paths: String = GOVERNED): GradleFixture =
-        GradleFixture.governance(projectDir).apply {
-            file(".claude/settings.json", settings)
-            file("governance/governed-paths.txt", paths)
-        }
+        GradleFixture.governance(projectDir).apply { writeSettingsAndPaths(settings, paths) }
 
     @Test
     fun `settings without permissions ask fail`() {
@@ -56,7 +54,19 @@ class ClaudeSettingsGovernanceCheckInputShapeFunctionalTest {
     fun `an empty governed path list fails instead of passing vacuously`() {
         val output = fixture(settings(*EXPECTED), paths = "\n\n").runAndFail(TASK).output
 
-        output shouldContain "governance/governed-paths.txt lists no governed path"
+        output shouldContain Regex("lists no governed path: .*governance/governed-paths.txt")
+    }
+
+    @Test
+    fun `a malformed governed path list fails naming every line and the reason`() {
+        val paths = listOf("mise.toml", "\u00a0.mcp.json", "mise\t.toml").joinToString("\n")
+
+        val output = fixture(settings(*EXPECTED), paths).runAndFail(TASK).output
+
+        val reason = "entry contains a character outside printable ASCII"
+        output shouldContain
+            Regex("governance/governed-paths.txt line 2: $reason\\s.*governance/governed-paths.txt line 3: $reason")
+        output shouldNotContain "missing:"
     }
 
     @Test
diff --git a/build-logic/src/main/kotlin/courses.governance.gradle.kts b/build-logic/src/main/kotlin/courses.governance.gradle.kts
index 24f15b2d..ded4b282 100644
--- a/build-logic/src/main/kotlin/courses.governance.gradle.kts
+++ b/build-logic/src/main/kotlin/courses.governance.gradle.kts
@@ -1,5 +1,6 @@
 // SPDX-License-Identifier: MIT
 import io.github.aanbrn.courses.buildlogic.ExcludedDirectories
+import io.github.aanbrn.courses.buildlogic.ExecutableOnPath
 import io.github.aanbrn.courses.buildlogic.buildscripts.BuildScriptLintCheck
 import io.github.aanbrn.courses.buildlogic.daemonjvm.DaemonJvmConsistencyCheck
 import io.github.aanbrn.courses.buildlogic.documents.AdrCheck
@@ -41,6 +42,8 @@ val checkClaudeGovernanceSettings =
         description = "Fails when the Claude Code ask rules and governance hooks do not cover the governed paths."
         claudeSettings.set(layout.projectDirectory.file(".claude/settings.json"))
         governedPaths.set(layout.projectDirectory.file("governance/governed-paths.txt"))
+        governedPathsLibrary.set(layout.projectDirectory.file("scripts/governance/governed-paths.sh"))
+        bash.set(providers.of(ExecutableOnPath::class.java) { parameters.executableName.set("bash") })
         report.set(reports.map { it.file("claude-governance-settings.txt") })
     }
 
diff --git a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt
index 40e937db..ad38af19 100644
--- a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt
+++ b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt
@@ -3,26 +3,35 @@ package io.github.aanbrn.courses.buildlogic.governance
 
 import groovy.json.JsonException
 import groovy.json.JsonSlurper
+import java.io.ByteArrayOutputStream
 import java.io.File
+import javax.inject.Inject
 import org.gradle.api.DefaultTask
 import org.gradle.api.GradleException
 import org.gradle.api.file.ConfigurableFileCollection
 import org.gradle.api.file.RegularFileProperty
+import org.gradle.api.provider.Property
 import org.gradle.api.tasks.CacheableTask
 import org.gradle.api.tasks.InputFile
 import org.gradle.api.tasks.InputFiles
+import org.gradle.api.tasks.Internal
 import org.gradle.api.tasks.OutputFile
 import org.gradle.api.tasks.PathSensitive
 import org.gradle.api.tasks.PathSensitivity
 import org.gradle.api.tasks.TaskAction
+import org.gradle.process.ExecOperations
+import org.gradle.process.ExecSpec
 
 /**
  * Fails the build when the Claude Code ask rules or the governance hooks drift from the governed paths.
  *
  * `.claude/settings.json` must carry, in `permissions.ask`, exactly one `Edit(/<path>)` rule for every entry of
- * `governance/governed-paths.txt`, parsed by `GovernedPaths`, and one `Bash(*config-set*)` rule, so the agent has to
- * ask the author before it edits a governance file or changes the GSD configuration. The order of the rules does not
- * matter and further rules are allowed.
+ * `governance/governed-paths.txt` and one `Bash(*config-set*)` rule, so the agent has to ask the author before it edits
+ * a governance file or changes the GSD configuration. The order of the rules does not matter and further rules are
+ * allowed.
+ *
+ * `scripts/governance/governed-paths.sh` holds the grammar of the list and the matching of a path, so the check asks
+ * its functions and reads the list in no other way. No answer is a problem and never an empty list.
  *
  * The ask rules anchor at the directory a session starts in and miss the worktrees of subagents, so the settings must
  * also register the governance hooks that `GovernanceHooks` defines, and their scripts must exist and be governed paths
@@ -30,14 +39,25 @@ import org.gradle.api.tasks.TaskAction
  * (`checkGsdConfigPolicy` and the governance workflow) stays the enforcement.
  */
 @CacheableTask
-abstract class ClaudeSettingsGovernanceCheck : DefaultTask() {
+abstract class ClaudeSettingsGovernanceCheck @Inject constructor(private val execOperations: ExecOperations) :
+    DefaultTask() {
 
     /** The Claude Code project settings, `.claude/settings.json`. */
     @get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE) abstract val claudeSettings: RegularFileProperty
 
-    /** The single list of governed path globs, `governance/governed-paths.txt`. */
+    /** The single list of governed path globs, `governance/governed-paths.txt`, whose scope ADR-0041 decides. */
     @get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE) abstract val governedPaths: RegularFileProperty
 
+    /** The library that reads [governedPaths], `scripts/governance/governed-paths.sh`. */
+    @get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE) abstract val governedPathsLibrary: RegularFileProperty
+
+    /**
+     * The absolute path of `bash`, absent when it is not installed.
+     *
+     * It is not an input: which bash runs the library does not change what it answers.
+     */
+    @get:Internal abstract val bash: Property<String>
+
     /**
      * The scripts of the governance hooks, resolved against the directory that holds `.claude/`, which is the project
      * directory Claude Code substitutes for `${CLAUDE_PROJECT_DIR}`. They are derived from [claudeSettings] and are
@@ -59,12 +79,12 @@ abstract class ClaudeSettingsGovernanceCheck : DefaultTask() {
     /** Compares the ask rules and hooks of [claudeSettings] with the paths listed in [governedPaths]. */
     @TaskAction
     fun check() {
-        val governed = GovernedPaths.parse(governedPaths.get().asFile.readText())
+        val governed = ask("governed_globs", listOf(governedPaths.get().asFile.path))
         val problems =
-            when {
-                governed.problems.isNotEmpty() -> governed.problems.map { "$GOVERNED_PATH $it" }
-                governed.entries.isEmpty() -> listOf(NO_GOVERNED_PATHS)
-                else -> problems(governed)
+            if (governed.exitValue == 0 && governed.output.isNotEmpty()) {
+                problems(governed.output)
+            } else {
+                governed.errors.ifEmpty { listOf("$LIBRARY_PATH gave no answer, exit value ${governed.exitValue}") }
             }
         report.get().asFile.apply {
             parentFile.mkdirs()
@@ -91,14 +111,40 @@ abstract class ClaudeSettingsGovernanceCheck : DefaultTask() {
         )
     }
 
-    private fun problems(governed: GovernedPaths): List<String> {
+    private fun problems(governed: List<String>): List<String> {
         val file = claudeSettings.get().asFile
         val settings = parse(file)
-        return (askProblems(governed.entries, settings) +
-                GovernanceHooks.problems(settings, governed, projectDirectory(file)))
+        val governs = { path: String -> ask("first_governed_glob", listOf(path) + governed).exitValue == 0 }
+        return (askProblems(governed, settings) + GovernanceHooks.problems(settings, governs, projectDirectory(file)))
             .sorted()
     }
 
+    /** What a function of [governedPathsLibrary] answered: its exit value and the lines it printed. */
+    private class Answer(val exitValue: Int, val output: List<String>, val errors: List<String>)
+
+    /** Calls [function] of [governedPathsLibrary] with [arguments]. */
+    private fun ask(function: String, arguments: List<String>): Answer {
+        val program = bash.orNull ?: throw GradleException(NO_BASH)
+        val output = ByteArrayOutputStream()
+        val errors = ByteArrayOutputStream()
+        // UPSTREAM: UP-0016 Not a lambda: detekt cannot resolve the receiver of an `Action` lambda.
+        val result =
+            execOperations.exec(
+                fun ExecSpec.() {
+                    commandLine(program, "-c", CALL, program, governedPathsLibrary.get().asFile.path, function)
+                    args(arguments)
+                    environment("LC_ALL", "C")
+                    standardOutput = output
+                    errorOutput = errors
+                    isIgnoreExitValue = true
+                },
+            )
+        return Answer(result.exitValue, lines(output), lines(errors))
+    }
+
+    private fun lines(stream: ByteArrayOutputStream): List<String> =
+        stream.toString(Charsets.UTF_8).lines().filter { it.isNotEmpty() }
+
     private fun askProblems(governed: List<String>, settings: Map<*, *>): List<String> {
         val ask = (settings["permissions"] as? Map<*, *>)?.get("ask")
         return when {
@@ -132,7 +178,11 @@ abstract class ClaudeSettingsGovernanceCheck : DefaultTask() {
         const val SETTINGS_PATH = ".claude/settings.json"
         const val GOVERNED_PATH = "governance/governed-paths.txt"
         const val CONFIG_SET_RULE = "Bash(*config-set*)"
-        const val NO_GOVERNED_PATHS = "$GOVERNED_PATH lists no governed path"
+        const val LIBRARY_PATH = "scripts/governance/governed-paths.sh"
+        const val NO_BASH = "bash was not found on the PATH, and only $LIBRARY_PATH can read $GOVERNED_PATH"
+
+        /** The shell program that loads the library, its first argument, and calls the function that follows. */
+        const val CALL = $$"""source "$1" && "${@:2}""""
         const val NO_ASK_RULES = "permissions.ask is missing or empty"
         const val NOT_A_LIST = "permissions.ask is not a list"
         const val NOT_A_STRING = "permissions.ask contains a value that is not a string:"
diff --git a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernanceHooks.kt b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernanceHooks.kt
index d4ff3a6a..e18a7542 100644
--- a/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernanceHooks.kt
+++ b/build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernanceHooks.kt
@@ -35,10 +35,10 @@ internal object GovernanceHooks {
 
     /**
      * Lists the problems with the hooks: their registration in [settings], the parsed `.claude/settings.json`, and
-     * their scripts under the repository [root], each of which must be one of the [governed] paths. The list is empty
-     * when every hook is in place.
+     * their scripts under the repository [root], each of which must be a governed path, as [governs] tells. The list is
+     * empty when every hook is in place.
      */
-    fun problems(settings: Map<*, *>, governed: GovernedPaths, root: File): List<String> = buildList {
+    fun problems(settings: Map<*, *>, governs: (String) -> Boolean, root: File): List<String> = buildList {
         if (settings["disableAllHooks"] == true) {
             add("disableAllHooks is true, which switches the governance hooks off")
         }
@@ -53,7 +53,7 @@ internal object GovernanceHooks {
             if (!root.resolve(hook.script).isFile) {
                 add("hook script ${hook.script} does not exist")
             }
-            if (!governed.governs(hook.script)) {
+            if (!governs(hook.script)) {
                 add("hook script ${hook.script} is not a governed path")
             }
         }
diff --git a/scripts/governance/governed-paths.sh b/scripts/governance/governed-paths.sh
index e311f4ef..2f2f36f8 100644
--- a/scripts/governance/governed-paths.sh
+++ b/scripts/governance/governed-paths.sh
@@ -1,9 +1,8 @@
 # SPDX-License-Identifier: MIT
 # shellcheck shell=bash
-# The grammar of governance/governed-paths.txt and the glob matcher, in one place for every shell consumer: the pull
-# request gate (check-pr.sh) and the Claude Code hooks (ask-governed-edit.sh, ask-governed-merge.sh). Source this file;
-# it defines functions only and keeps no state. The grammar is shared with `GovernedPaths` in build-logic's governance
-# package, which backs `checkClaudeGovernanceSettings`; both must change together (WR-04).
+# The grammar of governance/governed-paths.txt and the glob matcher. This is their only implementation: whatever reads
+# the list or matches a path against it calls these functions. Source this file; it defines functions only and keeps no
+# state.
 #
 # Callers export LC_ALL=C first, so every comparison is byte-wise and a look-alike Unicode character never matches an
 # ASCII pattern. The functions run under bash 3.2, the bash macOS ships, because Claude Code starts the hooks with the
@@ -62,7 +61,8 @@ governed_globs() {
 }
 
 # glob_match <path> <glob>: succeeds when the path matches the glob. `**` matches any characters including `/`; every
-# other character is literal, so a plain name matches exactly.
+# other character is literal, so a plain name matches exactly. A glob that starts with `**/` matches the name in every
+# subdirectory but not at the repository root, so a root file needs an entry of its own.
 glob_match() {
   local path=$1 glob=$2
   if [[ $glob != *'**'* ]]; then
diff --git a/scripts/governance/test-check-pr.sh b/scripts/governance/test-check-pr.sh
index 198aa261..db40c29c 100755
--- a/scripts/governance/test-check-pr.sh
+++ b/scripts/governance/test-check-pr.sh
@@ -762,7 +762,6 @@ run_tmpdir_case "R11 no records file is left behind when the gate passes" 0 \
   PR_FILES_JSON="$docs_only" PR_LABELS_JSON="$LABEL_NONE"
 
 # --- governed paths grammar (WR-04) -------------------------------------------------------------
-# The same case table runs against GovernedPaths.parse in build-logic (GovernedPathsFormatFunctionalTest).
 
 # governed_file <name> <text>: stores `printf %b` of the text as $TMP/<name>.txt and prints its path,
 # so a case can spell tabs, carriage returns and raw bytes as escapes.
```

**S3. The header of the list and the ADRs** (task 3):

```diff
diff --git a/docs/adr/0015-governance-hooks-for-worktrees-and-merges.md b/docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
index 9e1f3fe2..ae790427 100644
--- a/docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
+++ b/docs/adr/0015-governance-hooks-for-worktrees-and-merges.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-24"
+date: "2026-12-29"
 decision-makers: ["repository author (debug session ask-rules-skip-worktree-agents)", "repository author (2026-11-24)"]
 ---
 
@@ -146,8 +146,8 @@ only where the file lives.
   the governed list from the session's tree and matches a path in folded ASCII case; and `hook-paths.sh` the
   reading of a path as written and with its symbolic links followed, by one helper.
   [ADR-0003](0003-governance-gate-trust-boundary.md) does not require the gate to be self-contained: `governed-paths.sh`
-  lies under the same governed `scripts/governance/**` and comes from the same tree. `GovernedPaths` in
-  build-logic mirrors both the grammar and the matcher.
+  lies under the same governed `scripts/governance/**` and comes from the same tree. `checkClaudeGovernanceSettings` runs
+  its functions too, so the grammar and the matcher have one implementation.
 - **Protocol.** A hook prints one JSON object with `permissionDecision: "ask"`, or nothing, and exits 0. It never returns
   `allow`, so it only adds prompts; when hooks disagree, Claude Code lets `ask` win over `allow`. An EXIT trap turns any
   unexpected failure into an ask, a missing `jq` gets a fixed JSON answer, and an input, list, ref, manifest or directory
@@ -283,3 +283,6 @@ only where the file lives.
   `shell-lexer.sh`, which has its own test. The merge hook now takes the shell names, the two merge words and the capped
   list of a reason from one owner each, and the edit hook finds the agent worktrees in one function
   ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), questions 1 and 2).
+- Update of 2026-12-29 (quick task 261229-qay): no decision changed. `checkClaudeGovernanceSettings` runs the functions of
+  `governed-paths.sh` instead of a second implementation in Kotlin, as the author decided on 2026-12-20
+  ([ADR-0029](0029-low-coupling-and-high-cohesion-for-every-artifact.md), question 2). It needs `bash` on the `PATH`.
diff --git a/docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md b/docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
index 67cf5f07..d07cb501 100644
--- a/docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
+++ b/docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md
@@ -1,6 +1,6 @@
 ---
 status: "accepted"
-date: "2026-12-24"
+date: "2026-12-29"
 decision-makers:
   ["repository author (decisions of 2026-12-01, 2026-12-02, 2026-12-17 and 2026-12-24, restated by 261216-anq)"]
 ---
@@ -119,13 +119,14 @@ The inputs come from what the suite reads, in the three groups of the script:
 - **The repository files the fixtures copy or read.** They are the files that the `functionalTest` tasks declare as
   inputs, plus `scripts/ci`.
 - **The environment of the job.** The workflow, the `maven-central-mirror` action and the mise configuration, lock and
-  run-control files. The job reads from `mise.toml` and `mise.lock` only `min_version`, `[settings]`, `[env]` and the
-  entries of the two tools it installs, `aqua:mvdan/sh` and `aqua:tamasfe/taplo` (the `install_args` of its mise-action
-  step). So a change of either file counts only through that. The script compares the base and head versions of each
-  file with the standard library's `tomllib` under `python3 -I`, after dropping from the top-level `tools` table every
-  entry of a tool the job does not install, and counts the file only when the rest differs. A change of `min_version`,
-  of any other table, or of the shfmt and taplo entries and their lock entries counts. The sidecar lock files under
-  `.mise/locks` belong to npm and pipx tools that the job never installs and are no input.
+  run-control files, whose locations the script takes from `governance/governed-paths.txt`. The job reads from
+  `mise.toml` and `mise.lock` only `min_version`, `[settings]`, `[env]` and the entries of the two tools it installs,
+  `aqua:mvdan/sh` and `aqua:tamasfe/taplo` (the `install_args` of its mise-action step). So a change of either file
+  counts only through that. The script compares the base and head versions of each file with the standard library's
+  `tomllib` under `python3 -I`, after dropping from the top-level `tools` table every entry of a tool the job does not
+  install, and counts the file only when the rest differs. A change of `min_version`, of any other table, or of the
+  shfmt and taplo entries and their lock entries counts. The sidecar lock files under `.mise/locks` belong to npm and
+  pipx tools that the job never installs and are no input.
 
 The root build script, the module build scripts, the documentation and the other workflows are deliberately not inputs,
 because the fixtures never read them. The rule for a fixture that reads a new repository file is to declare the file as
@@ -140,7 +141,8 @@ The decision fails safe in these cases:
   `skip != 'true'`.
 - A missing file on either side of the mise comparison, TOML that does not parse, a missing `python3` and any other
   failure of the comparison count the file as a changed input.
-- A failing git command fails the step, which fails the job and never skips the suite.
+- A failing git command, or a governed list that the script cannot use, fails the step, which fails the job and never
+  skips the suite.
 
 The cost is that a skipped pull request relies on the last push run of main for the same inputs. The up-to-date branch
 rule of the `main` ruleset makes the tip of main the base, and every push to main runs the suite in full. Drift outside
@@ -594,3 +596,6 @@ logs only then.
   longer reaches it. `check depends on checkDiagrams` of `DiagramsFunctionalTest` therefore runs in the default mode,
   only the four tests of `CiMavenMirrorFunctionalTest` keep the included mode, and the revisit criterion about that list
   is gone.
+- Updated on 2026-12-29 (quick task 261229-qay): no decision changed. The script reads the locations of the mise files
+  from `governance/governed-paths.txt`, their one list, instead of a copy (ADR-0029). `.mise/` therefore counts through
+  its configuration files and no longer as a whole.
diff --git a/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md b/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
index 27f1acd5..24c5ad69 100644
--- a/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
+++ b/docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md
@@ -48,7 +48,11 @@ wire a required gate, and the exemption never covers the pins that `never_exempt
 unlabelled edit relaxes a required gate while CI stays green, no release that runs in the maintainer's Claude Code
 session is adopted unreviewed, and Renovate's other version bumps still pass without the label.
 
-Three rules follow, one for each option:
+A path is governed when a change to it alone can rewrite the policy, stop a governance check from running, or make one
+pass without evaluating. That covers the policy files, the tool pins and the dependency update policy among them, under
+every file name their tool reads; the checks and their wiring; the root build configuration that applies and selects
+them; the build that compiles them; the convention plugins of the root project and of the settings; and the launcher
+that CI runs them with. Three rules add to it, one for each option:
 
 - **The required jobs' configuration and launchers are governed.** The list covers the configuration of every job that
   `ci-success` requires, under every file name and directory level its tool reads, and the launchers those jobs run. An
@@ -107,3 +111,6 @@ every pull request.
   detekt with its stale-suppression check moved into `courses.detekt`, and `checkTestFixtures` moved into
   `courses.test-suites`. That last plugin stood outside the list while it wired no such gate. It is governed now, so
   each later edit of it asks the author and needs the label.
+- Updated on 2026-12-29 (quick task 261229-qay): no decision changed. The rule on what the governance checks themselves
+  need, which opens the Decision Outcome, moved here from the header of `governance/governed-paths.txt`. The header now
+  cites this ADR, so that the boundary has one owner (ADR-0029).
diff --git a/governance/governed-paths.txt b/governance/governed-paths.txt
index e7b943fb..c9365f55 100644
--- a/governance/governed-paths.txt
+++ b/governance/governed-paths.txt
@@ -1,34 +1,9 @@
-# Governed paths.
+# Governed paths, one glob per line. scripts/governance/governed-paths.sh holds the grammar, and ADR-0041 decides which
+# paths belong here.
 #
-# A pull request that touches one of these paths needs the `governance-approved` label
-# (scripts/governance/check-pr.sh), and Claude Code asks before it edits one
-# (.claude/settings.json, kept in sync by the checkClaudeGovernanceSettings Gradle task: exactly one
-# `Edit(/<entry>)` ask rule per entry, plus the hooks of ADR-0015, which ask before an edit in
-# the main checkout or in a worktree that is not an agent worktree, and before a merge that
-# brings a change to one into a worktree).
-#
-# Format. One glob per line. `**` matches any characters including `/`; every other character
-# is literal. Blank lines and lines starting with `#` are ignored. Leading and trailing spaces,
-# tabs and carriage returns are stripped. Entries must be printable ASCII. A file without any
-# entry fails closed. The shell gate, the Claude Code hooks and the Gradle check read this file
-# with one grammar. An entry that starts with `**/` matches the name in every subdirectory but not
-# at the repository root, so a root file needs an entry of its own.
-#
-# Boundary rule. A path is governed when a change to it alone can rewrite the policy, stop a
-# governance check from running, or make one pass without evaluating. That covers the policy
-# files, the checks and their wiring, the root build configuration that applies and selects
-# them, the build that compiles them, the convention plugins applied to the root project and to
-# settings, the module convention plugins that wire required gates into every Kotlin module, and
-# the launcher CI runs them with. The policy files include the tool pins and the
-# Renovate update policy, under every file name mise and Renovate read them from. The boundary also
-# covers the configuration of every job that `ci-success` requires, under every file name and
-# directory level its tool reads, and the launchers those jobs run (author decision of
-# 2026-11-24): an edit to one alone can add an exclusion, an override or an ignore entry, switch a
-# rule off, or make the job pass without analysing while CI stays green.
-#
-# Cost. Every entry makes each later edit of its path ask the author and need the label, so a
-# plan that widens this list names that cost first, for example the module list in the root
-# settings script or a future root package.json.
+# Cost. Every entry makes each later edit of its path ask the author and need the `governance-approved` label, so a plan
+# that widens this list names that cost first, for example the module list in the root settings script or a future root
+# package.json.
 #
 # Outside the boundary, on purpose:
 #   - module convention plugins that only add a test suite (courses.architecture-tests): under
```

**P1. The proof on the real tree** (task 3). Save it outside the repository:

```bash
#!/usr/bin/env bash
# Usage: proof.sh <checkout> <base commit>. Proves the committed HEAD of the checkout in a clone of its own, so no
# governed file of the checkout is touched: the governed set is the one of the base, and each planted defect fails
# checkClaudeGovernanceSettings with its reason.
set -euo pipefail
export LC_ALL=C
checkout=$1 base=$2 failed=0
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
git clone -q --no-hardlinks "$checkout" "$work/clone"
cd "$work/clone"
export MISE_TRUSTED_CONFIG_PATHS=$PWD

expect() {
  if "${@:2}"; then echo "ok   $1"; else echo "FAIL $1"; failed=1; fi
}

# governed_set <commit>: the entries of the list and the files of the tree that they match, read with the library of the
# same commit, into $work/<commit>.entries and $work/<commit>.files.
governed_set() (
  git show "$1:scripts/governance/governed-paths.sh" >"$work/library.sh"
  git show "$1:governance/governed-paths.txt" >"$work/list.txt"
  source "$work/library.sh"
  governed_globs "$work/list.txt" >"$work/$1.entries"
  globs=()
  while IFS= read -r glob; do globs+=("$glob"); done <"$work/$1.entries"
  git ls-tree -r --name-only -z "$1" >"$work/tree"
  while IFS= read -r -d '' path; do
    if first_governed_glob "$path" "${globs[@]}" >/dev/null; then printf '%s\n' "$path"; fi
  done <"$work/tree" >"$work/$1.files"
)
governed_set "$base"
governed_set HEAD
echo "governed: $(wc -l <"$work/HEAD.entries") entries, $(wc -l <"$work/HEAD.files") files"
expect "the entries are the same, in the same order" cmp "$work/$base.entries" "$work/HEAD.entries"
echo '< build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernedPaths.kt' >"$work/expected"
{ diff "$work/$base.files" "$work/HEAD.files" || true; } | { grep '^[<>]' || true; } >"$work/difference"
expect "the governed files differ by the deleted parser only" diff "$work/expected" "$work/difference"

# check <name> <reason, or nothing when the check must pass>: runs the check and restores the clone.
check() {
  local rc=0
  mise x -- ./gradlew checkClaudeGovernanceSettings --no-watch-fs --console=plain >"$work/log" 2>&1 || rc=$?
  if [[ -z $2 ]]; then
    expect "$1: passes" test "$rc" -eq 0
  else
    expect "$1: fails" test "$rc" -ne 0
    expect "$1: names $2" grep -qF -- "$2" "$work/log"
  fi
  git checkout -q HEAD -- .
}
list=governance/governed-paths.txt
library=scripts/governance/governed-paths.sh
line=$(($(wc -l <"$list") + 1))

check "the committed tree" ''
printf 'mise\t.toml\n' >>"$list"
check "a malformed entry" "$list line $line: entry contains a character outside printable ASCII"
echo 'docs/planted.md' >>"$list"
check "an entry without a rule" 'missing: Edit(/docs/planted.md)'
echo '# nothing' >"$list"
check "a list without entries" 'lists no governed path'
grep -vFx 'scripts/governance/**' "$list" >"$work/shorter"
cp "$work/shorter" "$list"
check "ungoverned hook scripts" 'hook script scripts/governance/ask-governed-edit.sh is not a governed path'
: >"$library"
check "an empty library" 'governed_globs: command not found'
echo 'governed_globs() { :; }' >"$library"
check "a library that answers nothing" "$library gave no answer, exit value 0"
rm "$library"
check "a missing library" "$library' which doesn't exist"
check "the committed tree again" ''
exit "$failed"
```

**T1. The end of** `make-the-shell-governed-paths-grammar-the-only-implementatio.md`:

```markdown

## Outcome

Closed in quick task 261229-qay on 2026-12-29.

- `checkClaudeGovernanceSettings` runs `governed_globs` and `first_governed_glob` of `scripts/governance/governed-paths.sh`
  through `ExecutableOnPath`. The library and the list are inputs of the task.
- `GovernedPaths.kt` and `GovernedPathsFormatFunctionalTest` are gone. The case of two equal entries and one malformed list
  stay in the functional tests of the check, and the cases of the grammar stay in `test-check-pr.sh`.
- A missing, broken or silent library, a missing list and a missing `bash` fail the check, each with a test.
```

**T2. The end of** `cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md`:

```markdown

## Outcome

Closed in quick task 261229-qay on 2026-12-29.

- The header of the list cites `scripts/governance/governed-paths.sh` for the grammar and ADR-0041 for the boundary, and
  names no consumer. Every entry and every exclusion keeps its reason.
- The general rule on what the governance checks need stood only in the header. It moved to the Decision Outcome of
  ADR-0041.
```

**T3. The end of** `give-the-list-of-mise-config-locations-one-owner.md`:

```markdown

## Outcome

Closed in quick task 261229-qay on 2026-12-29.

- The governed list owns the locations, and `scripts/ci/functional-test-inputs.sh` reads them from it with the shared
  grammar. The script fails and decides nothing when it cannot read the list or turn a mise entry into a pathspec.
- `.mise/` counts through its configuration files and no longer as a whole. No other file lies there but `.mise/locks/`,
  which was no input before.
```

**F1. The codebase map** (task 3). In `.planning/codebase/TESTING.md`, the bullet that begins "When a shell script and a
build-logic parser read one file" becomes the text below. `.claude/CLAUDE.md` is not generated from this document, only
from `PROJECT.md`, `STACK.md`, `CONVENTIONS.md`, `ARCHITECTURE.md` and the skills, so nothing is regenerated.

```markdown
- The governed list has one grammar, `scripts/governance/governed-paths.sh`, which build-logic runs too (ADR-0015). Its
  case table is G1-G9 in `scripts/governance/test-check-pr.sh`. Of the grammar, the functional tests of
  `ClaudeSettingsGovernanceCheck` prove only that a malformed list and a library without an answer fail the task.
```
</texts>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: The CI script reads the mise locations from the governed list</name>
  <files>scripts/ci/test-functional-test-inputs.sh, scripts/ci/functional-test-inputs.sh</files>
  <read_first>text S1; scripts/governance/governed-paths.sh; .claude/skills/verify-before-commit/SKILL.md sections 2 and 4</read_first>
  <behavior>
    - A location added to the list, .config/mise.new.toml, runs the suite and is named as an input.
    - A location removed from the list is no input any more.
    - A mise entry with `**` elsewhere than in a final `/**`, .config/mise.**.toml: the script fails, writes no decision
      and names the entry inside a stop-commands block.
    - A malformed list, a missing list, and an empty, a silent and a missing library: the script fails and writes neither
      skip=true nor skip=false. For the malformed list it prints the reason.
    - Every location that counted before still counts, and .mise/config.local.toml and .mise/conf.d are pinned as well.
    - A change of governed-paths.sh runs the suite. A change below .mise/locks still does not.
  </behavior>
  <action>
    This is the thin slice through the whole design: the list, the one grammar and a new reader of it, end to end.
    Apply the part of S1 for the test script first and run it. Exactly eleven cases must fail: the input
    governed-paths.sh, and ten of the last section. Then apply the rest of S1. The script loads the library relative to
    its own place, not to the current directory, because the test runs it inside other repositories. It exports LC_ALL,
    which the grammar demands. It drops its copy of the locations and the filter for the sidecar locks, which no
    pathspec reaches any more. It stops at a mise entry that no literal pathspec can express. Its header cites ADR-0033,
    which holds the decision now, instead of ADR-0010. The cases start the script through run_script, which clears the
    environment as the Build Rules ask. Commit both files as
    "refactor(ci): read the mise locations of the functional-test inputs from the governed list".
  </action>
  <verify>
    <automated>mise x -- bash scripts/ci/test-functional-test-inputs.sh</automated>
    <automated>mise x -- scripts/lint.sh shellcheck editorconfig reuse typos</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
  </verify>
  <acceptance_criteria>
    - Eleven cases failed before the script changed, and 175 pass after it, where the base has 161, and none fails.
    - `grep -cE '^  \.?(mise\.local|miserc|config/mise|tool-versions)' scripts/ci/functional-test-inputs.sh` prints 0,
      because the copy of the locations is gone [HEAD=9 EXPECT==0 @5b96f29a]
    - `grep -c 'adr/0010' scripts/ci/functional-test-inputs.sh` prints 0 [HEAD=1 EXPECT==0 @5b96f29a]
  </acceptance_criteria>
  <done>The locations stand once, in the governed list, an unusable list, entry or library stops the decision, and the change is committed.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: checkClaudeGovernanceSettings asks the shell library, and the Kotlin parser goes</name>
  <files>build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsFixtures.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckHooksFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheckInputShapeFunctionalTest.kt, build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernedPathsFormatFunctionalTest.kt, build-logic/build.gradle.kts, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/ClaudeSettingsGovernanceCheck.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernanceHooks.kt, build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/GovernedPaths.kt, build-logic/src/main/kotlin/courses.governance.gradle.kts, scripts/governance/governed-paths.sh, scripts/governance/test-check-pr.sh</files>
  <precondition>`docker info` succeeds, because the full build needs Docker; otherwise halt before the first edit and report. The author gave permission on 2026-12-29 to delete the governed `GovernedPaths.kt` with `git rm` in this task. It covers no other governed file.</precondition>
  <read_first>text S2; build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/diagrams/RenderDiagrams.kt for the same way to launch a tool; .claude/skills/verify-before-commit/SKILL.md sections 1, 2 and 4</read_first>
  <behavior>
    - After a passing run, each broken library fails the next one: an empty file, a function that fails with 3, one that
      prints nothing, one that prints an entry and fails, and a library without the matcher. That also proves that the
      library is an input of the task.
    - Without bash the check says so. Without the library or the list Gradle names the missing file.
    - A list with two malformed lines names both in ascending order with the reason, and reports no missing rule.
    - A list without entries fails with the message of the library.
    - An entry that stands twice expects one rule, and a second rule is reported as duplicated.
    - Everything else that the functional tests of the check assert today stays as it is.
  </behavior>
  <action>
    The task touches thirteen files, because the tests, the task and the deletion must land in one commit to compile. The
    texts are ready, so the size is in the list and not in the work.
    Apply the parts of S2 for the five files under src/functionalTest first, and run the first command of the verify
    block. Exactly three tests must fail: the one without bash, the one with a library that gives no answer, and the one
    with an empty list. Then apply the rest of S2. Remove GovernedPaths.kt with one git rm, under the permission that the
    precondition states, and GovernedPathsFormatFunctionalTest.kt with another. In governed-paths.sh and
    test-check-pr.sh only comments change.
    Then run the checks that verify-before-commit asks for a change in build-logic, in this order: :build-logic:check, then
    the one full build of this plan. Commit all files as
    "refactor(build-logic): let the governance check ask the shell library for the governed paths".
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:functionalTest --tests '*ClaudeSettingsGovernanceCheck*' --no-watch-fs --console=plain</automated>
    <automated>mise x -- bash scripts/ci/test-functional-test-inputs.sh</automated>
    <automated>mise x -- bash scripts/governance/test-check-pr.sh</automated>
    <automated>mise x -- bash scripts/governance/test-governed-paths.sh</automated>
    <automated>mise x -- bash scripts/governance/test-hook-protocol.sh</automated>
    <automated>mise x -- ./gradlew :build-logic:check checkClaudeGovernanceSettings spotlessCheck --console=plain</automated>
    <automated>mise x -- ./gradlew build --console=plain</automated>
  </verify>
  <acceptance_criteria>
    - Three of 35 tests failed before the production code changed, and all 35 pass after it.
    - The shell tests pass with 177, 170, 2 and 45 cases. The first number grew by two, for the new declared input.
    - `git grep -w -e GovernedPaths -e GovernedPathsFormatFunctionalTest -- build-logic scripts docs governance` prints
      nothing and exits with 1, which means no match. At 5b96f29a it prints 11 lines.
  </acceptance_criteria>
  <done>One implementation of the grammar answers every reader, the Kotlin parser and its twin tests are gone, and the change is committed after a green :build-logic:check and a green build.</done>
</task>

<task type="auto">
  <name>Task 3: The list and the ADRs cite the owners, the todos close, and the committed state is proven</name>
  <files>governance/governed-paths.txt, docs/adr/0041-scope-of-the-governed-list-and-of-the-renovate-exemption.md, docs/adr/0015-governance-hooks-for-worktrees-and-merges.md, docs/adr/0033-ci-execution-of-the-build-logic-testkit-suite.md, .planning/codebase/TESTING.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md, .planning/todos/completed/2026-12-20-make-the-shell-governed-paths-grammar-the-only-implementatio.md, .planning/todos/completed/2026-12-20-cite-adr-0041-in-governance-governed-paths-txt-and-drop-its.md, .planning/todos/completed/2026-12-20-give-the-list-of-mise-config-locations-one-owner.md</files>
  <precondition>Quick task 261229-o5h is in this branch: `git ls-files '.planning/quick/261229-o5h-*/261229-o5h-SUMMARY.md'` prints one path. Otherwise halt before the first edit and report, because that lane owned the codebase map.</precondition>
  <read_first>texts S3, P1, T1, T2, T3 and F1; .claude/skills/write-codebase-map/SKILL.md; .planning/todos/completed/2026-12-20-make-maxlinewidth-the-one-owner-of-the-line-width.md for the form of a closed todo</read_first>
  <action>
    Apply S3 and F1. In the list, only the comment lines above "Outside the boundary, on purpose" change. Move the three
    todos with git mv from .planning/todos/pending/ to .planning/todos/completed/, add the lines "completed: 2026-12-29" and
    "status: completed" at the end of their front matter, and append T1, T2 and T3. In the work plan, append
    " — done on 2026-12-29: quick task 261229-qay" to the heading of unit E10, wrapped at 120 columns as in the heading
    of E9, and change nothing else. Use the day of the work when it is a later one, in S3 too. Run the first command of the
    verify block and commit as
    "docs(governance): cite the owners of the grammar and the boundary in the governed list".
    Then prove the committed state. Save P1 outside the repository and run it with this checkout and the merge base with
    main as the base commit, so that it reports the changes of this branch only. Run Qodana with a work
    directory of its own, and delete that directory after a run that ended with 0. Run the two halves of the lint script
    at the same time, each as its own command with its own log and exit status. Fix a finding at its cause, commit the
    fix, and run the checks that cover the changed file again.
    Write the SUMMARY with the Verification list of verify-before-commit section 7, the output of P1 and the notes
    "Found on the way", and commit it alone as "docs(quick-261229-qay): summarise the one governed-paths grammar".
  </action>
  <verify>
    <automated>mise x -- ./gradlew :build-logic:check checkClaudeGovernanceSettings checkAdrs spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>bash "${TMPDIR:-/tmp}/261229-qay-proof.sh" "$PWD" "$(git merge-base HEAD origin/main)"</automated>
    <automated>QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-261229-qay" scripts/qodana.sh</automated>
    <automated>mise x -- scripts/lint.sh --skip shell-tests-and-isolation</automated>
    <automated>mise x -- scripts/lint.sh shell-tests-and-isolation</automated>
  </verify>
  <acceptance_criteria>
    - P1 exits with 0. It compares the entries and the governed files of the base and of HEAD, plants seven defects in a
      clone, and fails by itself when one of them passes or fails for another reason. On the base it exits with 1.
    - `sed -n '1,/^# Cost/p' governance/governed-paths.txt | grep -cE 'check-pr|settings\.json|hooks|Gradle'` prints 0
      [HEAD=4 EXPECT==0 @5b96f29a], and the same lines hold `ADR-0041` once [HEAD=0 EXPECT==1 @5b96f29a]
    - `git ls-files '.planning/todos/*shell-governed-paths-grammar*' '.planning/todos/*cite-adr-0041*'
      '.planning/todos/*mise-config-locations*'` prints three paths, all under completed/. At 5b96f29a all are under
      pending/.
    - `grep -c 'GovernedPathsFormatFunctionalTest' .planning/codebase/TESTING.md` prints 0 [HEAD=1 EXPECT==0 @5b96f29a]
    - `grep -A1 -F '**E10.' .planning/notes/2026-12-20-full-work-plan-to-phase-4.md | grep -c '261229-qay'` prints 1
      [HEAD=0 EXPECT==1 @5b96f29a]
    - Qodana and both halves of the lint script exit with 0 on a tree where `git status --porcelain
      --untracked-files=no` prints nothing.
  </acceptance_criteria>
  <done>The header and the ADRs name one owner for each rule, the governed set is proven unchanged, the todos are closed, and every gate passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
| -------- | ----------- |
| pull request → required checks | A pull request can change the list, the library and their readers, and the gate reads them from the same tree (ADR-0003) |
| governed list → shell and Gradle | Text of a file reaches bash as arguments and git as pathspecs |
| list → decision to skip the functional tests | A shorter list of inputs can skip a suite that should run |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
| --------- | -------- | --------- | -------- | ----------- | --------------- |
| T-qay-01 | Elevation of Privilege | A missing, broken or silent library that reads as "nothing is governed" | high | mitigate | Both new readers accept an answer only with exit value 0 and at least one entry; the table in the planning decisions names the test of each failure, and P1 plants them on the real tree |
| T-qay-02 | Tampering | An answer of the task that outlives a change of the library | medium | mitigate | The library is an `@InputFile`; the functional test breaks it after a passing run and expects a failure |
| T-qay-03 | Tampering | An entry or a hook path that bash runs as code | medium | mitigate | The program text is a constant, and every path is a positional parameter; the CI script passes entries to git with `--literal-pathspecs`, as before |
| T-qay-04 | Tampering | A mise location that no longer counts, so a pull request skips the functional tests | medium | mitigate | The test pins every location by name, apart from the list; an entry that no pathspec can express stops the script; removing an entry needs the label; every push to main runs the suite in full (ADR-0033) |
| T-qay-05 | Tampering | One edit of the shared library now changes the Gradle check as well as the gate and the hooks, where the Kotlin twin could disagree | medium | mitigate | `scripts/governance/**` is governed, and the cases of `test-check-pr.sh`, `test-governed-paths.sh` and `test-hook-protocol.sh` run in the required Lint job |
| T-qay-06 | Elevation of Privilege | `git rm` of the governed `GovernedPaths.kt`, which no edit hook sees | medium | mitigate | The author gave permission for this one file on 2026-12-29, P1 shows that no other governed file goes, and the pull request needs the label |
| T-qay-07 | Tampering | The environment of the Gradle process, such as `BASH_ENV` or another `bash` first on the `PATH` | low | accept | Whoever controls the environment of the build controls every check of it; in CI the governed workflow sets it |
| T-qay-SC | Tampering | npm/pip/cargo installs | high | mitigate | Nothing is installed and no version changes |
</threat_model>

<verification>
- `mise x -- bash scripts/ci/test-functional-test-inputs.sh` passes on the commits of tasks 1 and 2.
- `mise x -- ./gradlew :build-logic:check` and `mise x -- ./gradlew build` pass on the commit of task 2.
- The five commands of task 3 end with 0 on the final code commit.
- `git diff --name-status origin/main...HEAD` lists only the files of the front matter and of this directory.
</verification>

<success_criteria>
- One implementation of the grammar serves the gate, the hooks, the Gradle check and the CI script.
- Every failure of a list, a rule or a hook that the check reports today is still reported, with the line and the reason.
- No reader takes a missing answer for an empty list.
- The governed set is the same, and the three todos are closed.
</success_criteria>

<output>
Create `.planning/quick/261229-qay-give-the-governed-paths-grammar-one-impl/261229-qay-SUMMARY.md` when done.
</output>
