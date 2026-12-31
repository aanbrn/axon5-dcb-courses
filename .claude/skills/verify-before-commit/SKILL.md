---
name: verify-before-commit
description: Verification that every code-changing agent of this repository runs before it commits. Use after editing Kotlin sources, Gradle scripts, build-logic or the documents the architecture rules read, before every commit, before marking a finding fixed or a task done, and when the hook or scripts/lint.sh reports a Vale or typos finding. It maps the touched files to the Gradle check of each module, the architecture suite, the coverage rules and the Qodana gate, forbids suppressions and baselines, says how to wait for a gate and what to report, and orders the fixes of a prose finding.
---

# Verify before commit

Every agent that changes files in this repository follows this skill: GSD executors, code fixers, quick tasks and
debug fixes. Follow it before every commit that changes a file named below, before marking a review finding fixed and
before marking a task or plan done. Every command runs from the repository root through `mise x --`, which uses the
tools pinned in `mise.toml`, with `--console=plain`. Every command runs in the foreground, and section 4 says how to
wait when a run cannot.

## Why

The regression gate (`workflow.test_command` in `.planning/config.json`) runs the whole build and Qodana. On
2026-11-30 it failed twice on a test fixture of `:contracts-kernel`, first in detekt on the `testFixtures` source set
and then in Qodana, because the fixers had verified only targeted tests and Spotless. A targeted test run, a compile
task or `spotlessCheck` is no evidence that a module passes its gates.

## 1. Find the touched modules

- List the changed files: `git status --porcelain` and `git diff --name-only` against the base of the work.
- Map each file to its Gradle project through `settings.gradle.kts`. The `include(...)` list names the projects, and
  `project(":x").projectDir = file("...")` maps the flat names to their directories (`backend/contracts/kernel` is
  `:contracts-kernel`, `tooling/code-rules` is `:code-rules`). A project without such a line lives at the directory
  its name names (`:platform` is `platform`). `build-logic/` is the included build
  `:build-logic`. Read the file rather than trusting these examples: phases add modules.
- A module that uses a declaration you changed (public API, test fixtures) is touched too.
- A change to a file that every module reads means the regression-gate build in addition to the per-module checks:
  `mise x -- ./gradlew build --console=plain`. Those files are the convention plugins in
  `build-logic/src/main/kotlin/**`, `platform/**`, `gradle/libs.versions.toml`, `config/detekt/**`, the root
  `build.gradle.kts`, `settings.gradle.kts` and `gradle.properties`. Use the same build when you doubt the reach of a
  change. Like the gate since 2026-12-02 (ADR-0054), the build runs the TestKit suite through `:build-logic:check`,
  whose `functionalTestLanes` runs it in four lanes: the suite executes, about three to four minutes, when one of its
  inputs changed, and is up to date or comes from the build cache otherwise. The build needs Docker, because `:command-service:check`
  runs inside it.

## 2. Run the checks before each commit

- A Kotlin source, Gradle script or resource of module `:m`:
  `mise x -- ./gradlew :m:check --console=plain`, in one invocation that names every touched module (for example
  `:contracts-kernel:check :command-service:check`). The `check` compiles with warnings as errors, runs the
  type-resolved detekt task of every compilation (`detektMain`, `detektTest`, `detektTestFixtures`,
  `detektComponentTest`, `detektIntegrationTest`), the stale-suppression check, every test suite of the module, its
  coverage rule and its licence check. `:command-service:check` starts Axon Server through Testcontainers and needs
  Docker.
- Anything under `build-logic/`: `mise x -- ./gradlew :build-logic:check --console=plain`, and then the
  regression-gate build of section 1. Run the regression-gate build second, because it consumes the plugins that the
  first one just tested. The `:build-logic:check` includes the slow TestKit suite through `functionalTestLanes`, which
  CI runs in its own job, and the only suite that exercises a convention plugin end to end. A focused
  `:build-logic:functionalTest --tests ...` run is narrower evidence (section 6).
- The architecture suites, `mise x -- ./gradlew architectureTest --console=plain`, when anything under
  `docs/event-model/`, `docs/catalogues/`, `docs/adr/`, `backend/backend-rules/`, `backend/catalogues/` or `tooling/`
  changes. Run them also when any `.kt` file below a `src` directory, any `.kts` script, golden JSON under
  `backend/**/src/test/resources/golden/` or `.planning/REQUIREMENTS.md` changes, because their Konsist rules scan
  those files across the whole repository and no other module's check runs them. Fix a stale catalogue page with
  `mise x -- ./gradlew :catalogues:generateCatalogues --console=plain` and commit the regenerated pages,
  never edit them by hand.
- Main or test Kotlin sources of a backend module:
  `mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain`. These are the root project's coverage rules
  over the merged suites of every module, and no module check enforces them.
- Every change: `mise x -- ./gradlew spotlessCheck --console=plain`. Fix a failure with `spotlessApply`.
- A change to `compose.yaml` or `compose/**`: start the stack as the CI job "Compose smoke test" does,
  `docker compose up -d --wait`, under a `COMPOSE_PROJECT_NAME` unique to your worktree, set `POSTGRES_PORT` to a free
  host port when 5432 is taken, and end with `docker compose down -v`. Axon Server keeps the fixed host ports 8024 and
  8124, so only one stack runs on a machine at a time.
- A file outside every module (`docs/`, `governance/`, `scripts/`, `.github/`, root configuration): run the root task
  that reads it, which the plugins that the root `build.gradle.kts` applies wire into `check` (for example `checkAdrs`
  for `docs/adr/`, `checkGsdConfigPolicy` for `.planning/config.json` and `checkToolingInventory` for the tool table of
  the tooling page). For a changed shell script, also run its test script `scripts/test-<name>.sh` or
  `scripts/<dir>/test-<name>.sh`.
- A change to `renovate.json5`: run the `renovate` step of `scripts/lint.sh` and read its exit status as the verdict,
  because the validator can print a warning that RE2 is not usable and still exit 0. Without RE2 the JavaScript engine
  checks the regular expressions, and it can accept a pattern that the hosted app rejects. Then prove the managers, the
  proposed updates and the grouping with extract and lookup dry runs of Renovate with `--platform=local`. Such a run
  reads only the files that `git ls-files` lists and ignores an untracked configuration without a message, so stage the
  change first. Pass a token only as a process environment variable. Labels, the cooldown status check and automerge show
  only on the first run of the hosted app.

A check counts for a commit only if it ran on exactly the content being committed.

## 3. Run Qodana once per unit of work and lint before every push

- When the unit of work (a plan, a quick task or a code-review fix run) changed any Kotlin or Gradle file, run
  `scripts/qodana.sh` with no argument once, in the foreground, or as section 4 says when it can outlast the shell
  tool's timeout. Run it after the last commit that changes code and before the final commit of the unit (the
  SUMMARY.md or REVIEW-FIX.md commit).
- It analyses the committed HEAD, never the working tree, so it sees only committed changes. It needs Docker.
- Exit 0 means zero problems. Exit 255 means findings: read the problems the run printed, or `results/` under the work
  dir (`${QODANA_WORK_DIR:-${XDG_CACHE_HOME:-$HOME/.cache}/axon5-dcb-courses/qodana}/results`), fix them at their cause,
  commit and run it again until it exits 0. Any other exit is a launcher or Docker failure and no analysis ran: report
  the unit as `blocked` with the output (section 6).
- Leave `QODANA_WORK_DIR` unset, because the default work directory keeps the downloaded dependencies between runs. The
  launcher empties `project/` there on every run, so two runs must never share a work directory. When `docker ps` shows
  that another Qodana is running, wait for its end in a loop with an upper bound, then start yours.
- Set `QODANA_WORK_DIR` to a directory of your own only when two runs have to overlap. Its cache starts empty, so the
  run downloads every dependency again and takes about half an hour. The directory lies under `$HOME`, because colima
  shares only `$HOME`.
- Before every push, run `mise x -- scripts/lint.sh` after the last commit (ADR-0036), because the hook screens only
  the staged files. When a Kotlin or Gradle file changed since the last Qodana run that passed, run Qodana first, as
  this section says.

## 4. Wait for a gate without hanging

- Run every command whose result the unit needs in the foreground: the checks of sections 2 and 3 and the
  regression-gate build of section 1. Give the call a tool timeout that covers the run, and take the exit status and
  the output from that call.
- Send the output of a long gate to a log in a directory of your own (`mktemp -d`), never to a fixed shared name,
  because parallel agents share the machine. Print only the log path and its last lines, and read the full log only
  after a failure.
- Run a gate in the background only when it can outlast the longest timeout that the shell tool allows, and launch it
  so that its exit status survives. When the shell tool runs the command in the background, its report of the end
  carries the exit status (the Claude Code Bash tool with `run_in_background` does).
- Otherwise launch the command so that its log ends with its exit status, for example
  `scripts/qodana.sh >"$log" 2>&1; echo "exit $?" >>"$log"`, and read that last line. Or keep the process id from `$!`
  and check it with `kill -0`, because `wait` works only in the shell that started the process. Section 3 decides on
  the exit status, so a wait that loses it is not enough, and a wait that ends without it leaves the status `blocked`
  (section 6).
- A pattern over process command lines is the last resort, and it must not match itself:
  `pgrep -f '[s]cripts/qodana.sh'`. The bracket class matches the text `scripts/qodana.sh` but not the text
  `[s]cripts/qodana.sh` in the loop's own command line. It still matches any other process whose command line names
  the script in plain text, including another agent's Qodana run.
- Never poll with a pattern that the loop's own command line matches.
  `while pgrep -f "scripts/qodana.sh"; do sleep 15; done` never ends. On Linux, `pgrep` matches the shell that runs the
  loop. On macOS, whose `pgrep` skips its own ancestors, it matches every other loop that polls the same text, so such
  loops keep each other alive. `ps | grep` has the same flaw. On 2026-11-30 the executor of quick task 261130-w50 left
  five such loops spinning for over five hours after Qodana had finished, and they kept its agent "waiting on 5 shells".

## 5. Fix every finding

- Fix each finding at its cause before committing.
- Never add a suppression annotation of any kind, a detekt or Qodana baseline, an inspection-disabling comment, an
  exclude entry, a `-x` that skips a failing task, a disabled test or a relaxed threshold (ADR-0035).
- Never edit the gate configuration (`config/detekt/**`, `qodana.yaml`, `.qodana/**`, all governed) to make a finding
  go away.
- A finding in a module you touched blocks your commit even when your change did not introduce it. If fixing it needs
  a decision outside your task, stop and report it as a blocker.
- After a fix, run the failing command again together with the other commands of section 2.

### A Vale or typos finding

When the pre-commit hook or `scripts/lint.sh` reports a Vale or typos finding, resolve it in this order and take the
first step that fits:

1. Fix the text when the finding is a real mistake.
2. Reword a coined word form (`unsubscriptions`, `tokened`, `unguessability`) or a Google style finding (future tense,
   first person, the Latin abbreviations) instead of adding it to the vocabulary.
3. Put a command, path, flag, key or identifier in a code span.
4. Add a product, tool or person name to `accept.txt` as an exact entry, spelled as the product's own documentation
   spells it. Add a generic technical word as a `(?i)` entry. Add a form that is always wrong to `reject.txt`. ADR-0019
   (the Vocabulary paragraph of its Decision Outcome) decides which terms go into each file and in which form, and its
   Governance paragraph says which of these files need the `governance-approved` label.
5. For typos only, add the narrowest `extend-ignore-re` pattern that silences exactly one finding, with a comment.

Never switch off a file or a block.

## 6. Evidence and status

- Mark a review finding `fixed` in REVIEW-FIX.md, or a task or plan done in SUMMARY.md, only after every command that
  sections 2 and 3 require passed on the committed content.
- Targeted test runs (`--tests`), compile tasks, `spotlessCheck` alone and the code fixer's Tier 1 and Tier 2 checks
  are narrower evidence and never enough. The code fixer's Tier 2 table has no row for Kotlin files and Gradle Kotlin
  DSL scripts, so the module `check` of section 2 is the Tier 2 check for them.
- A fix that fails its checks and cannot be completed within the finding is rolled back as the code fixer's rollback
  strategy says. Report it with the failing command and never commit it as fixed.
- When a required command cannot run (no Docker, a timeout, a missing tool), the status is `blocked`, with the command
  and the reason, not fixed or done.

## 7. Report

In SUMMARY.md or REVIEW-FIX.md, add a Verification list. For every command give:

- the command verbatim;
- its result: `BUILD SUCCESSFUL`, or the failing task and finding; for Qodana the exit status, the problem count and
  the HEAD it printed;
- the commit it ran on.
