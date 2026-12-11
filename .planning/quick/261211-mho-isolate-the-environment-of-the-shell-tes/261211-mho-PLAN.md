---
phase: quick-261211-mho
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/test-lint.sh
  - scripts/lint.sh
  - scripts/ci/test-wait-for-wrapper-validation.sh
  - scripts/ci/test-functional-test-inputs.sh
  - scripts/ci/test-retry-on-rate-limit.sh
  - scripts/ci/test-dump-java-processes.sh
  - scripts/test-apply-github-settings.sh
  - scripts/test-qodana.sh
  - scripts/adr/test-reader-test.sh
  - scripts/adr/test-shape-check.sh
  - docs/tooling.md
  - .claude/CLAUDE.md
autonomous: true
requirements: [CICD-08, CICD-01]

estimate:
  tokens: 85000
  raw_tokens: 85000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "Every shell test under scripts/ starts every repository script it runs, and every copy of one, in an environment built from nothing: `env -i` followed by an explicit allowlist of exactly what the script and its fakes need. The eight tests that inherited their environment at 54147210 (scripts/adr/test-reader-test.sh, scripts/adr/test-shape-check.sh, scripts/ci/test-dump-java-processes.sh, scripts/ci/test-functional-test-inputs.sh, scripts/ci/test-retry-on-rate-limit.sh, scripts/ci/test-wait-for-wrapper-validation.sh, scripts/test-apply-github-settings.sh, scripts/test-qodana.sh) are converted, none of them keeps a variable-unsetting env invocation, and the wait test no longer exports its own decoys"
    - "The `shell-tests` step of scripts/lint.sh runs every tracked test with the variables a GitHub Actions runner exports set to decoys (GITHUB_ACTIONS=true, CI=true, GITHUB_REPOSITORY, GITHUB_SHA, GITHUB_BASE_REF, GITHUB_HEAD_REF, GITHUB_EVENT_NAME, GITHUB_OUTPUT, GITHUB_STEP_SUMMARY, RUNNER_TEMP, JAVA_HOME) and with a bash startup hook (BASH_ENV). The hook records every bash script whose name ends in `.sh` and does not start with `test-` that a test starts with its inherited environment. The step fails when a test fails or the hook recorded anything, and prints one line `inherited environment: <test> started <script>` per recorded pair, on a workstation and in CI alike. No token variable reaches a test"
    - "scripts/test-lint.sh proves the step with fixtures: a test that starts its script through `env -i` passes, and a test that starts it plainly, through an assignment prefix and its shebang, through an env that only unsets some names, or as a copy in a temporary directory fails the step with one report line each, although each fixture test passes on its own. `bash -c` commands and executables without a `.sh` name are not reported, the decoys reach the tests but not lint.sh itself, and the hook leaves the started script's output and exit status unchanged"
    - "Each changed test passes when run directly with the runner decoys, GH_TOKEN and the tunables of its script exported in the calling shell. Mutation evidence from a scratch copy outside the checkout: the 54147210 versions of the eight tests make the step print exactly eight report lines while each of them passes on its own, and the wait test with its run line put back to the form before f088a0eb (unsetting only GITHUB_ACTIONS and WRAPPER_VALIDATION_ATTEMPTS) reports `103 passed, 6 failed` under the runner decoys, which reproduces the 261211-k1a CI failure"
    - "docs/tooling.md (Lint section) states the rule, the allowlist guidance, the enforcement and how to run one test alone, and .claude/CLAUDE.md lists the rule under Build Rules with the check that enforces it"
    - "`mise x -- scripts/lint.sh` runs and passes all eleven steps on the committed content, with no skipped and no partial step: its summary reads `0 failed, 0 skipped, 0 partial` and ends with `lint: all selected steps passed` (not a PARTIAL run), and it prints no report line. This needs a clean tree for eol, a reachable docker engine (colima) for compose and a `gh auth token` for online zizmor. `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain` passes"
  artifacts:
    - path: "scripts/lint.sh"
      provides: "shell-tests step: per-test runs with runner decoys and the BASH_ENV hook, the report and the failure"
      contains: "BASH_ENV"
    - path: "scripts/test-lint.sh"
      provides: "Positive and negative fixture cases of the hostile shell-tests step"
      contains: "inherited environment: "
    - path: "scripts/ci/test-wait-for-wrapper-validation.sh"
      provides: "run_wait in a cleared environment, without exported decoys"
      contains: "env -i"
    - path: "docs/tooling.md"
      provides: "The shell-test environment rule and its enforcement"
      contains: "**Shell tests.**"
    - path: ".claude/CLAUDE.md"
      provides: "Build Rules entry for the shell-test environment rule"
      contains: "env -i"
  key_links:
    - from: "scripts/lint.sh"
      to: "scripts/test-lint.sh"
      via: "step_shell_tests runs every git ls-files match of scripts/test-*.sh and scripts/*/test-*.sh with the decoys and the BASH_ENV hook; test-lint.sh drives it through run_lint on fixture repositories"
      pattern: "BASH_ENV"
    - from: ".github/workflows/ci.yml"
      to: "scripts/lint.sh"
      via: "Lint job step `scripts/lint.sh --ci --skip zizmor` (unchanged), so CI runs the same hostile shell-tests step"
      pattern: "scripts/lint.sh --ci --skip zizmor"
    - from: "scripts/ci/test-wait-for-wrapper-validation.sh"
      to: "scripts/ci/wait-for-wrapper-validation.sh"
      via: "run_wait starts the script with env -i and its assignments array as the whole environment"
      pattern: "env -i"
    - from: "docs/tooling.md"
      to: "scripts/lint.sh"
      via: "Lint section, Shell tests bullet, describes the step the script implements"
      pattern: "Shell tests"
---

<objective>
Isolate the environment of every shell test that runs a repository script, and make the `shell-tests` lint step prove it
on every run, locally and in CI.

Purpose: quick task 261211-k1a passed 109/109 on a workstation and failed six cases in CI, because its test removed
GITHUB_REPOSITORY or GITHUB_SHA from a denylist while the runner exports both to every step. Its fix (f088a0eb) still
unsets a list of names. Eight of the fifteen shell tests start their script under test with an inherited environment
(measured at 54147210, see Planning evidence). A test that builds its environment from nothing behaves the same on
every machine, and a check that sees the environment a script actually received catches every regression, whatever the
shell style of the test.

Output: the hostile `shell-tests` step with its fixture tests, eight converted tests, the rule in docs/tooling.md and
.claude/CLAUDE.md, and the isolation and mutation evidence in the SUMMARY.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.claude/skills/verify-touched-modules/SKILL.md
@scripts/lint.sh

## Decisions taken in planning (the rule and its check)

Rule. A shell test starts every script of the repository it runs (any bash script whose name ends in `.sh` and does not
start with `test-`, and any copy of one) with `env -i` followed by an explicit allowlist: PATH (fake directories first);
HOME and TMPDIR pointing into the test's own temporary directory when the script or a tool it runs reads them; the git
isolation pair GIT_CONFIG_NOSYSTEM=1 and GIT_CONFIG_GLOBAL=/dev/null when the script runs git (the tests export them for
their own git calls, and `env -i` drops exported variables); a locale only when a case depends on it, with a comment that
names the dependency; and the case's own variables. Nothing else.

Check. The rule is enforced at run time by the `shell-tests` step, not by parsing the tests. The step starts each test
with BASH_ENV pointing at a hook file. bash loads that file in every process that inherits it, and `env -i` drops it, so
only a script started with a cleared environment never loads it. The hook installs a one-shot DEBUG trap; at the first
command of the started script the trap removes itself and, when the base name of `$0` ends in `.sh` and does not start
with `test-`, appends the pair (test, script) to the step's log. A static rule was rejected because the existing styles
defeat line-based parsing: the `env -i` of nine invocations sits on the line before the script (backslash
continuation), scripts/ci/test-retry-on-rate-limit.sh runs its script through a runner array, scripts/test-doctor.sh and
both governance hook tests run copies of their script, other lines use the script path as data (`cp "$HOOK"`,
`edit_input Edit "$HOOK"`, `sed ... "$SCRIPT"`, `grep ... "$WAIT"`), and scripts/ci/test-dump-java-processes.sh starts
its script through `exec env` in a background subshell. The hook sees the environment each script really received.
Limits, documented: it sees scripts that bash starts (every non-test script under scripts/ is bash; the two files
without a shebang, scripts/governance/governed-paths.sh and hook-common.sh, are only sourced, and no test sources a
script into its own shell); it sees executed paths (no test branches on the platform, and the step runs on macOS
workstations and Linux CI); deliberately removing BASH_ENV is review territory.

Decoys. The step adds the runner variables listed in the must-haves to each test's environment only, so lint.sh's own
GITHUB_ACTIONS logic and its GITHUB_STEP_SUMMARY row stay untouched. GH_TOKEN and GITHUB_TOKEN are not decoyed: lint.sh
promises that no tool inherits a token, and scripts/test-lint.sh asserts that no shell test sees one. The script tunables
(WRAPPER_VALIDATION_ATTEMPTS, RATE_LIMIT_RETRY_DELAY_SECONDS, QODANA_WORK_DIR and so on) are not decoyed in the step,
because the hook already catches any inheritance; the one-off proof of Task 3 exports them. The decoys cost no time:
the planning harness ran all fifteen tests at 54147210 with them and every test passed (4 min 56 s locally, most of it
scripts/test-doctor.sh at 176 s).

## Planning evidence (measured at 54147210)

- Hook prototype (DEBUG trap, decoys) over all fifteen tracked tests: all pass, and exactly eight (test, script) pairs
  are recorded: test-reader-test.sh/reader-test.sh, test-shape-check.sh/shape-check.sh,
  test-dump-java-processes.sh/dump-java-processes.sh, test-functional-test-inputs.sh/functional-test-inputs.sh,
  test-retry-on-rate-limit.sh/retry-on-rate-limit.sh, test-wait-for-wrapper-validation.sh/wait-for-wrapper-validation.sh,
  test-apply-github-settings.sh/apply-github-settings.sh, test-qodana.sh/qodana.sh. The four governance tests,
  test-changed-dependencies.sh, test-doctor.sh and test-lint.sh record nothing.
- macOS /bin/bash 3.2 sets `$0` to the shell's own name while it reads BASH_ENV (bash 5.3 sets the script path), so a
  hook that reads `$0` immediately misses every script on bash 3.2. A DEBUG trap that fires at the first command sees
  the script path on both versions (verified with /bin/bash 3.2.57 and Homebrew bash 5.3). It records plain runs,
  variable-unsetting env runs and copies, and ignores `env -i` runs, `bash -c` and the test itself.
- The wait test with the run line before f088a0eb and without its own decoy exports, run with GITHUB_ACTIONS=true,
  GITHUB_REPOSITORY and GITHUB_SHA exported: `103 passed, 6 failed` (the three expectations of `!GITHUB_REPOSITORY` and
  of `!GITHUB_SHA` in case 10), the CI failure of 261211-k1a.
- zsh does not split an unquoted `$var` into words: `env $decoys cmd` passes one argument. Write every proof harness as
  a bash script file and run it with `bash`.

## Constraints for the executor

- scripts/lint.sh and scripts/ci/** are governed paths (governance/governed-paths.txt): change them with the Edit and
  Write tools only, never with shell writes. The pull request needs the `governance-approved` label, which only the
  author grants; the orchestrator handles that at ship time.
- scripts/ci is a directory input of scripts/ci/functional-test-inputs.sh, so this pull request runs the build-logic
  TestKit suite in the CI `functional-test` job (about four minutes). Do not change functional-test-inputs.sh or its
  input list.
- Keep scripts/lint.sh runnable by macOS /bin/bash 3.2 and by bash 5 (no mapfile, no associative arrays), as today.
- shellcheck runs with its default severity (no .shellcheckrc), so a single-quoted `$` string fails it (SC2016): write
  the hook file from a quoted heredoc.
- The step prints the output of every test (about 2000 lines): redirect it to a log file and read the summary and the
  report lines from the log.
- No suppressions, no baselines, no disabled cases. No Kotlin changes, so no Qodana run (verify-touched-modules section 3).
</context>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: Hostile shell-tests step with the inherited-environment hook, proven by fixtures and on the wait test</name>
  <files>scripts/test-lint.sh, scripts/lint.sh, scripts/ci/test-wait-for-wrapper-validation.sh</files>
  <read_first>scripts/lint.sh (step_eol for the temp-dir subshell pattern, step_shell_tests, run_step, main), scripts/test-lint.sh (make_repo, make_env, commit_all, run_lint, the SYSBIN tool list, the shell-tests cases near the end and the token cases), scripts/ci/test-wait-for-wrapper-validation.sh (lines 1-30 and run_wait, lines 140-175), scripts/governance/test-list-pr-files.sh lines 60-95 and scripts/governance/test-check-pr.sh lines 20-40 (the existing env -i pattern to follow)</read_first>
  <behavior>
    - Positive fixture: a fixture repository whose test `scripts/test-isolated.sh` starts the fixture script `scripts/target.sh` with `env -i PATH="$PATH"`, also runs a `bash -c` command and an executable without a `.sh` name with its inherited environment, and records the values it sees of every decoy. `run_lint <dir> shell-tests` ends with `ok    shell-tests`, prints no `inherited environment: ` line, the recorded decoys equal the step's decoy values, the lint output has no `::group::` line (lint.sh itself never saw GITHUB_ACTIONS), and the shell-test token log still reads `token=`.
    - Negative fixtures, each of which checks the target's output line and exits 0 on its own: `scripts/test-inherits.sh` (plain `bash` on the script), `scripts/test-denylist.sh` (an env that only unsets GITHUB_ACTIONS and GITHUB_REPOSITORY in front of the script), `scripts/sub/test-prefix.sh` (an assignment prefix and execution through the script's shebang), `scripts/test-copy.sh` (a copy of target.sh in a temporary directory, run plainly). With all fixtures committed, the step fails (`fail  shell-tests`, summary names it), prints exactly four `inherited environment: ` lines, one per negative fixture, each ending in `target.sh`, none naming test-isolated.sh, and every fixture test's own output shows it passed, so the failure comes from the report.
    - The existing cases keep passing: tracked tests run, the untracked one does not, a failing test fails the step, no shell test sees a token in either CI invocation or when zizmor is not selected.
    - The real step on this repository, after the wait test is converted: exit 1 with exactly seven report lines, none for scripts/ci/test-wait-for-wrapper-validation.sh.
  </behavior>
  <action>
    RED first: add the fixture cases above to scripts/test-lint.sh in a case directory of their own (make_env, then write the fixture files and commit them with commit_all; do not change make_repo, whose test-ok.sh and test-nested.sh other cases count). `target.sh` is executable, reads nothing and prints one fixed line. Add to SYSBIN any tool the new step needs that it lacks (use `sort -u`, not uniq). Run `bash scripts/test-lint.sh` and confirm the new cases fail, then commit the failing tests (`test(quick-261211-mho): ...`).

    GREEN: rewrite step_shell_tests in scripts/lint.sh. Follow step_eol: a subshell owns a work directory from `mktemp -d` and removes it on EXIT, INT and TERM. In it, write the hook file from a quoted heredoc: the hook installs a DEBUG trap whose action first removes the trap, then appends one line holding the test name (from a variable the step sets per test, read with a `${NAME-}` default so `set -u` never trips) and `$0` to the log file named by a second exported variable, only when the base name of `$0` ends in `.sh` and does not start with `test-`. The trap action prints nothing and ends with status 0, because with extdebug a non-zero DEBUG trap skips the command. Use a DEBUG trap, not an immediate read of `$0`, because bash 3.2 has not set `$0` to the script while it reads BASH_ENV (Planning evidence). List the tests with the same `git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh'` as today, into a file in the work directory, failing the step when git fails. Run each test with `bash`, in its own `env` invocation that adds the decoys (GITHUB_ACTIONS=true, CI=true, GITHUB_REPOSITORY=decoy/inherited, GITHUB_SHA=a 40-character lowercase hex decoy, GITHUB_BASE_REF, GITHUB_HEAD_REF and GITHUB_EVENT_NAME decoy words, GITHUB_OUTPUT and GITHUB_STEP_SUMMARY empty files in the work directory, RUNNER_TEMP a directory in it, JAVA_HOME a path in it that does not exist), BASH_ENV, the log variable and the test-name variable; never add GH_TOKEN or GITHUB_TOKEN. Keep running after a failing test and remember the failure, as xargs did. After the loop, when the log has lines, print one line that states the rule and points to docs/tooling.md#lint, then the unique sorted pairs as `inherited environment: <test> started <script>`, with the script relative to the repository root when it lies inside it and as started otherwise, and fail the step. Update the comment above step_shell_tests and the lint.sh header (the Steps line keeps the step id; say what shell-tests now does and what fails it). Commit (`feat(quick-261211-mho): ...`).

    Tracer path on a real test: in scripts/ci/test-wait-for-wrapper-validation.sh, run_wait starts the script with `env -i` followed by its assignments array, which becomes the whole environment (add HOME and TMPDIR into the test's temp directory, because the script captures gh's stderr in a temp file). Delete the block that exported runner decoys at the top of the file together with its comment, and drop the unset list from the run line. Keep the `!VAR` removal mechanism. Rewrite the run_wait comment to say the environment is built from nothing. Run the test, the fixture suite and the real step; commit.
  </action>
  <verify>
    <automated>mise x -- bash scripts/test-lint.sh && mise x -- bash scripts/ci/test-wait-for-wrapper-validation.sh && mise x -- shellcheck scripts/lint.sh scripts/test-lint.sh scripts/ci/test-wait-for-wrapper-validation.sh</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(grep -v '^[[:space:]]*#' scripts/lint.sh | grep -c 'BASH_ENV')" -ge 1 # [HEAD=0 EXPECT>=1 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(grep -v '^[[:space:]]*#' scripts/ci/test-wait-for-wrapper-validation.sh | grep -c 'env -i')" -ge 1 # [HEAD=0 EXPECT>=1 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(grep -v '^[[:space:]]*#' scripts/ci/test-wait-for-wrapper-validation.sh | grep -c 'env -u')" -eq 0 # [HEAD=1 EXPECT==0 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(grep -c '^export GITHUB_REPOSITORY=decoy' scripts/ci/test-wait-for-wrapper-validation.sh)" -eq 0 # [HEAD=1 EXPECT==0 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>bash -c 'log="${TMPDIR:-/tmp}/mho-shell-tests-1.log"; mise x -- scripts/lint.sh shell-tests >"$log" 2>&1; s=$?; n=$(grep "^inherited environment: " "$log" | sort -u | wc -l | tr -d " "); echo "exit=$s report=$n"; test "$s" -eq 1 && test "$n" -eq 7 && ! grep -q "^inherited environment: scripts/ci/test-wait-for-wrapper-validation.sh " "$log"' # [HEAD=0 EXPECT==7 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    Needs a Bash tool timeout of at least 600000 ms (the shell-tests step takes about five minutes, most of it scripts/test-doctor.sh); the step output goes to the log file named in the command, never to the tool output.
  </verify>
  <done>The new test-lint.sh cases failed before the step changed and pass after it, every older test-lint.sh case still passes, the wait test passes (109 passed, 0 failed) in a cleared environment without exported decoys, and the real step names exactly the seven unconverted tests. Three commits: the failing fixture cases, the step, the wait test.</done>
</task>

<task type="auto">
  <name>Task 2: Clear the environment of the CI-launcher and settings tests</name>
  <files>scripts/ci/test-functional-test-inputs.sh, scripts/ci/test-retry-on-rate-limit.sh, scripts/ci/test-dump-java-processes.sh, scripts/test-apply-github-settings.sh</files>
  <read_first>scripts/ci/test-functional-test-inputs.sh (lines 18-30 git isolation, run_script and run_pr around lines 150-170, section 10 around lines 410-425), scripts/ci/test-retry-on-rate-limit.sh (header, run_wrapper around lines 110-126, cases 11 and 13 from line 225), scripts/ci/test-dump-java-processes.sh (header, run_dump around line 98, the background `--after 30` case around line 185), scripts/test-apply-github-settings.sh (run_apply around lines 115-128 and the RUN_IN_ACTIONS case near line 456), and for each the script under test, to list what it reads</read_first>
  <action>
    Convert every start of a script under test in these four files to `env -i` plus the allowlist of the Rule in the plan context; the step's report from Task 1 lists the starts that remain. Specifics:

    scripts/ci/test-functional-test-inputs.sh: run_script and the section-10 call with the `unexpected` argument. Allowlist: PATH, HOME and TMPDIR into the test's temp directory (the script creates a temp file and runs git and python3), GIT_CONFIG_NOSYSTEM=1 and GIT_CONFIG_GLOBAL=/dev/null, and the case's variables. Routing the section-10 call through run_script (for example by letting it take script arguments after a separator) is the executor's choice; either way every start goes through `env -i`. Rewrite the run_script comment.

    scripts/ci/test-retry-on-rate-limit.sh: the runner array of run_wrapper starts from `env -i` with PATH, TMPDIR, FAKE_DIR and the delay, and adds GITHUB_ACTIONS=true only when the case runs as a workflow step. Cases 11 and 13 use the same base. In case 13 the unset-locale branch simply passes no LC_ALL, and the POSIX branch passes LC_ALL=POSIX; the header promise that the command sees the caller's environment unchanged, its locale included, still holds, because the caller's environment is now the allowlist.

    scripts/ci/test-dump-java-processes.sh: run_dump and the background `--after 30` case start the script with `env -i`, PATH (stub first) and STUB_DIR. Keep `exec` in the background case, because env executes bash in the same process and the case finds the `sleep` with `pgrep -P` on that pid. JAVA_HOME is now absent by construction: adjust the header and helper comments.

    scripts/test-apply-github-settings.sh: run_apply starts the script with `env -i`, PATH (fake gh first), FAKE_GH_FIXTURES, FAKE_GH_LOG, and GITHUB_ACTIONS=true only under RUN_IN_ACTIONS. GITHUB_REPOSITORY is absent by construction. Rewrite the run_apply comment.

    Run each test after its change and run shellcheck on it. Do not change any case's expectations. Commit (`test(quick-261211-mho): ...`).
  </action>
  <verify>
    <automated>mise x -- bash scripts/ci/test-functional-test-inputs.sh && mise x -- bash scripts/ci/test-retry-on-rate-limit.sh && mise x -- bash scripts/ci/test-dump-java-processes.sh && mise x -- bash scripts/test-apply-github-settings.sh && mise x -- shellcheck scripts/ci/test-functional-test-inputs.sh scripts/ci/test-retry-on-rate-limit.sh scripts/ci/test-dump-java-processes.sh scripts/test-apply-github-settings.sh</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(grep -v '^[[:space:]]*#' scripts/ci/test-functional-test-inputs.sh | grep -c 'env -u')" -eq 0 # [HEAD=2 EXPECT==0 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(grep -v '^[[:space:]]*#' scripts/ci/test-retry-on-rate-limit.sh | grep -c 'env -u')" -eq 0 # [HEAD=3 EXPECT==0 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(grep -v '^[[:space:]]*#' scripts/ci/test-dump-java-processes.sh | grep -c 'env -u')" -eq 0 # [HEAD=2 EXPECT==0 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(grep -v '^[[:space:]]*#' scripts/test-apply-github-settings.sh | grep -c 'env -u')" -eq 0 # [HEAD=1 EXPECT==0 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>bash -c 'for f in scripts/ci/test-functional-test-inputs.sh scripts/ci/test-retry-on-rate-limit.sh scripts/ci/test-dump-java-processes.sh scripts/test-apply-github-settings.sh; do test "$(grep -v "^[[:space:]]*#" "$f" | grep -c "env -i")" -ge 1 || { echo "no env -i in $f"; exit 1; }; done' # [HEAD=0 EXPECT>=1 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>bash -c 'log="${TMPDIR:-/tmp}/mho-shell-tests-2.log"; mise x -- scripts/lint.sh shell-tests >"$log" 2>&1; s=$?; n=$(grep "^inherited environment: " "$log" | sort -u | wc -l | tr -d " "); echo "exit=$s report=$n"; grep "^inherited environment: " "$log"; test "$s" -eq 1 && test "$n" -eq 3 && for t in scripts/test-qodana.sh scripts/adr/test-reader-test.sh scripts/adr/test-shape-check.sh; do grep -qF "inherited environment: $t started " "$log" || exit 1; done' # [HEAD=0 EXPECT==3 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    Needs a Bash tool timeout of at least 600000 ms (the shell-tests step takes about five minutes); the step output goes to the log file named in the command, never to the tool output.
  </verify>
  <done>The four tests pass with unchanged expectations, none keeps a variable-unsetting env invocation, and the real step names only test-qodana.sh, test-reader-test.sh and test-shape-check.sh. One commit.</done>
</task>

<task type="auto">
  <name>Task 3: Clear the remaining tests, document the rule and record the isolation and mutation evidence</name>
  <files>scripts/test-qodana.sh, scripts/adr/test-reader-test.sh, scripts/adr/test-shape-check.sh, docs/tooling.md, .claude/CLAUDE.md</files>
  <read_first>scripts/test-qodana.sh (run_launcher, lines 66-75), scripts/adr/test-reader-test.sh (run_test, lines 270-282), scripts/adr/test-shape-check.sh (lines 14-21 git isolation, run_check around line 120, section 9 around line 305), their scripts under test, docs/tooling.md (Lint section, lines 275-312), .claude/CLAUDE.md (Build Rules section)</read_first>
  <action>
    Tests. scripts/test-qodana.sh: run_launcher starts the launcher with `env -i`, PATH, HOME and TMPDIR into the test's temp directory and QODANA_WORK_DIR; XDG_CACHE_HOME is absent by construction. scripts/adr/test-reader-test.sh: run_test starts the script with `env -i`, PATH (stand-in first) and HOME into the temp directory when the script or the stand-in reads it. scripts/adr/test-shape-check.sh: run_check and the section-9 no-argument call start the script with `env -i`, PATH and the git isolation pair the test exports. Add a locale only if a case fails without one, with a comment naming the dependency. Run each test and shellcheck, then commit (`test(quick-261211-mho): ...`).

    Docs. docs/tooling.md, Lint section: in the Steps bullet, describe `shell-tests` as running every tracked test in a runner-like environment and point to the new bullet; add a bullet that starts with `**Shell tests.**` and states the Rule of the plan context (with the allowlist guidance), why (the runner exports GITHUB_* to every step, so a test that inherits passes on a workstation and fails in CI, as 261211-k1a did), how the step enforces it (the decoys, the BASH_ENV hook and its scope, the report line, that the step fails even when every test passed, that tokens are never decoyed), how to run one test alone (`mise x -- bash scripts/<dir>/test-<name>.sh`, which has no hook), and that scripts/test-lint.sh proves the step. Write it for Vale and typos (no Latin abbreviations, 120-column Prettier wrapping). .claude/CLAUDE.md, Build Rules: add one bullet in the style of the existing one: a shell test starts every repository script it runs with `env -i` and an explicit allowlist, and the `shell-tests` step of `scripts/lint.sh` fails otherwise, with a link to `../docs/tooling.md#lint`. Commit (`docs(quick-261211-mho): ...`).

    Evidence for the SUMMARY (write each harness as a bash script in a `mktemp -d` directory outside the checkout and run it with `bash`; never edit committed files back).
    1. Decoy run: inside one `mise x -- bash <harness>` the harness exports GITHUB_ACTIONS=true, CI=true, GITHUB_REPOSITORY=decoy/inherited, GITHUB_SHA (40-hex decoy), GITHUB_BASE_REF, GITHUB_HEAD_REF, GITHUB_EVENT_NAME, GITHUB_OUTPUT and GITHUB_STEP_SUMMARY and RUNNER_TEMP and JAVA_HOME (non-existent paths), GH_TOKEN=decoy-token, and the tunables WRAPPER_VALIDATION_ATTEMPTS=1, WRAPPER_VALIDATION_POLL_SECONDS=7, RATE_LIMIT_RETRY_DELAY_SECONDS=7, QODANA_WORK_DIR and XDG_CACHE_HOME (non-existent paths), LINT_ROOT (non-existent path), then runs the nine changed tests (the eight converted ones and scripts/test-lint.sh) with plain `bash`; each must end with `0 failed`. Record every result line.
    2. Step mutation: extract the final commit with `git archive HEAD` into a scratch directory, `git init` it and commit with a fixed identity under GIT_CONFIG_GLOBAL=/dev/null, overwrite the eight converted tests with their versions from `git show 54147210:<path>`, untrack (`git rm -q --cached`) the other seven tests so only those eight run, then run `mise x -- bash <scratch>/scripts/lint.sh shell-tests` with the output in a log. Expected: exit 1, exactly eight `inherited environment: ` lines (one per base test), and every base test ends with `0 failed`.
    3. Behavioural mutation of the motivating case: copy the converted scripts/ci/test-wait-for-wrapper-validation.sh, scripts/ci/wait-for-wrapper-validation.sh and .github/workflows into a scratch tree, replace the `env -i` start in the copy's run_wait with the start before f088a0eb (an env that unsets only GITHUB_ACTIONS and WRAPPER_VALIDATION_ATTEMPTS, followed by the assignments array), and run the copy with GITHUB_ACTIONS=true, GITHUB_REPOSITORY=decoy/inherited and GITHUB_SHA=fedcba9876543210fedcba9876543210fedcba98 exported. Expected: `103 passed, 6 failed`, the six failures being the `!GITHUB_REPOSITORY` and `!GITHUB_SHA` expectations of case 10. The unmutated copy under the same exports: `109 passed, 0 failed`.

    Run evidence 2 with a Bash tool timeout of at least 600000 ms and its output in a log file.

    Final checks after the last commit: the full lint (`mise x -- scripts/lint.sh`, Bash tool timeout of at least 600000 ms, output in a log file) must be a complete run and not a PARTIAL one. Its summary must read `0 failed, 0 skipped, 0 partial` and end with `lint: all selected steps passed`. That needs a clean tree of tracked files for eol, a reachable docker engine (colima) for compose and `gh auth token` for online zizmor. When one of these is missing, report the check as `blocked` with the reason instead of accepting the skip. Then run `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain`. Record the commands, results and commit in the SUMMARY Verification list (verify-touched-modules section 7), together with the three evidence blocks.
  </action>
  <verify>
    <automated>mise x -- bash scripts/test-qodana.sh && mise x -- bash scripts/adr/test-reader-test.sh && mise x -- bash scripts/adr/test-shape-check.sh && mise x -- shellcheck scripts/test-qodana.sh scripts/adr/test-reader-test.sh scripts/adr/test-shape-check.sh</automated>
    [VALIDATED: bash -n exit 0]
    <automated>bash -c 'for f in scripts/test-qodana.sh scripts/adr/test-reader-test.sh scripts/adr/test-shape-check.sh; do test "$(grep -v "^[[:space:]]*#" "$f" | grep -c "env -i")" -ge 1 || { echo "no env -i in $f"; exit 1; }; done' # [HEAD=0 EXPECT>=1 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(grep -c '^- \*\*Shell tests\.\*\*' docs/tooling.md)" -ge 1 # [HEAD=0 EXPECT>=1 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>test "$(sed -n '/^## Build Rules/,/^## Agent Git Workflow/p' .claude/CLAUDE.md | grep -c 'env -i')" -ge 1 # [HEAD=0 EXPECT>=1 @54147210]</automated>
    [VALIDATED: bash -n exit 0]
    <automated>bash -c 'docker info >/dev/null 2>&1 || { echo "BLOCKED: no reachable docker engine (colima), so the compose step would be skipped"; exit 1; }; gh auth token >/dev/null 2>&1 || { echo "BLOCKED: no gh auth token, so zizmor would run offline (partial)"; exit 1; }; test -z "$(git status --porcelain --untracked-files=no)" || { echo "BLOCKED: tracked files differ from HEAD, so eol would be skipped; commit first"; exit 1; }; log="${TMPDIR:-/tmp}/mho-lint-3.log"; mise x -- scripts/lint.sh >"$log" 2>&1; s=$?; n=$(grep -c "^inherited environment: " "$log"); echo "exit=$s report=$n"; tail -n 6 "$log"; test "$s" -eq 0 && test "$n" -eq 0 && grep -q "^ok    shell-tests" "$log" && grep -qE "^lint summary: .*, 0 failed, 0 skipped, 0 partial$" "$log" && grep -qx "lint: all selected steps passed" "$log"' # [HEAD=0 EXPECT==0 @54147210 GUARD MUTATION: evidence 2 puts the 54147210 tests back in a scratch copy and the step prints 8 report lines]</automated>
    [VALIDATED: bash -n exit 0]
    Needs a Bash tool timeout of at least 600000 ms (the shell-tests step alone takes about five minutes); the full lint output goes to the log file named in the command, never to the tool output. The command fails rather than accept a PARTIAL run: compose needs a reachable docker engine (colima answered `docker info` at planning), online zizmor needs `gh auth token` (it answered at planning), and eol needs a clean tree of tracked files. When the docker engine is unreachable at execution time, the status of this check is `blocked` with that reason (verify-touched-modules section 6), not passed. The orchestrator then decides between starting colima and accepting the CI Lint job as the proof of compose, because `--ci` never skips a step.
    <automated>mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain</automated>
    [VALIDATED: bash -n exit 0]
  </verify>
  <done>All fifteen shell tests pass in the hostile step with no report line, the full lint passes all eleven steps on the committed content with `0 failed, 0 skipped, 0 partial` (not a PARTIAL run), spotlessCheck and checkToolingInventory pass, docs/tooling.md and .claude/CLAUDE.md state the rule, and the SUMMARY records the decoy run (nine tests, 0 failed each), the step mutation (exit 1, eight report lines, each base test 0 failed) and the behavioural mutation (103 passed, 6 failed; unmutated 109 passed, 0 failed). Two commits (tests, docs) before the SUMMARY.</done>
</task>

</tasks>

<threat_model>
ASVS level 1; findings of severity high block (workflow.security_asvs_level=1, workflow.security_block_on=high).

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| CI runner or workstation environment to shell test | The Lint job step and a developer shell export variables (runner GITHUB_*, tokens, tunables) that a test inherits |
| Shell test to script under test | The test decides which variables the script receives; an inherited value changes what the script decides |
| shell-tests step to every bash process a test starts | BASH_ENV makes bash source a step-owned file in each inheriting process |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-mho-01 | Information disclosure | Tokens reaching a script under test | medium | mitigate | lint.sh keeps unsetting GH_TOKEN and GITHUB_TOKEN before any step; the step never adds a token decoy; every script under test runs under `env -i`, so a token exported in a developer shell cannot reach it; test-lint.sh keeps asserting that no shell test sees a token |
| T-mho-02 | Tampering | Gate integrity: a test that passes on a workstation and fails in CI (or the reverse) | medium | mitigate | The step runs every test with the runner decoys on both, and the BASH_ENV hook fails the step on any inherited start, proven by the negative fixtures in test-lint.sh and by the step mutation evidence |
| T-mho-03 | Tampering | Leaked writes to the real GITHUB_OUTPUT or GITHUB_STEP_SUMMARY of the Lint job | low | mitigate | The tests receive decoy files in the step's work directory in place of the job's files, and lint.sh writes its own summary row outside the tests' environment |
| T-mho-04 | Tampering | Hook file and log in a shared temporary directory | low | mitigate | `mktemp -d` creates a directory only the user can write; the subshell removes it on EXIT, INT and TERM |
| T-mho-05 | Denial of service | The hook changing a started script's behaviour (false failures) | low | mitigate | The DEBUG trap removes itself at the first command, prints nothing, ends with status 0 and only appends to the log; a fixture case proves the target's output and exit status are unchanged |
| T-mho-06 | Elevation of privilege | Weakening the check through an edit of the governed lint launcher or CI scripts | medium | mitigate | scripts/lint.sh and scripts/ci/** stay governed (governance-approved label from the author); the fixture cases in test-lint.sh fail if the hook or the decoys are dropped |
| T-mho-07 | Repudiation | A test that deliberately removes BASH_ENV or the log variable to hide an inherited start | low | accept | Out of scope for a runtime check; such a line is visible in review, and docs/tooling.md states the limit |
| T-mho-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package-manager install and no new tool: the step uses bash builtins, git, env, mktemp and sort that the Lint job already has; mise.toml is unchanged |
</threat_model>

<verification>
- Planning gates (recorded): API coverage detector and assumption-delta scan outcomes are listed in the planner's return; no ORM schema files are in scope, so no schema push task.
- Task 1 to 3 verify blocks pass in order; the real step's report shrinks from seven (after Task 1) to three (after Task 2) to zero (after Task 3).
- `mise x -- scripts/lint.sh` runs and passes all eleven steps on the committed content: `ok    shell-tests`, no `inherited environment: ` line, a summary with `0 failed, 0 skipped, 0 partial` and the final line `lint: all selected steps passed`. A PARTIAL run (compose skipped without docker, eol skipped on a dirty tree, zizmor offline) does not count; such a run is `blocked`, not passed.
- `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain` passes.
- The three evidence blocks of Task 3 are in the SUMMARY with their commands and outputs.
- Source audit: GOAL 1 (cleared environment for every test) Tasks 1-3; GOAL 2 (isolation proof and mutation evidence) Task 3 evidence 1-3; GOAL 3 (mechanical check in the shell-tests step, its own fixture test, decoy-exported run decided and automated) Task 1; GOAL 4 (docs) Task 3; constraints (governed paths with file tools, lint and Spotless clean, TestKit input cost noted, TDD for the check) in context and Task 1; REQ CICD-08 (scripts linted and their checks run locally and in CI) and CICD-01 (CI runs every test level) Tasks 1-3; no RESEARCH.md or CONTEXT.md exists for this quick task.
</verification>

<success_criteria>
- Every start of a repository script in a shell test under scripts/ goes through `env -i` with an explicit allowlist, and the step proves it on every lint run, locally and in CI.
- The step fails with a named `inherited environment: <test> started <script>` line for any inherited start, proven by positive and negative fixtures in scripts/test-lint.sh, with no suppression and no baseline.
- The changed tests pass under runner decoys, GH_TOKEN and their tunables; the mutation evidence shows that the 54147210 tests are caught by the step and that the pre-f088a0eb wait test fails six cases under the runner decoys.
- docs/tooling.md and .claude/CLAUDE.md state the rule.
</success_criteria>

<output>
Create `.planning/quick/261211-mho-isolate-the-environment-of-the-shell-tes/261211-mho-SUMMARY.md` when done
</output>
