---
phase: quick-270101-ikl
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/lib/tool-links.sh
  - scripts/lib/test-tool-links.sh
  - governance/governed-paths.txt
  - scripts/adr/test-check-coming-from-aggregates.sh
  - scripts/ci/test-dump-java-processes.sh
  - scripts/ci/test-functional-test-inputs.sh
  - scripts/ci/test-retry-on-rate-limit.sh
  - scripts/governance/test-ask-governed-edit.sh
  - scripts/governance/test-ask-governed-merge.sh
  - scripts/governance/test-check-branch-name.sh
  - scripts/governance/test-check-governed-files.sh
  - scripts/governance/test-check-pr-title.sh
  - scripts/governance/test-deny-claude-md-managed-edit.sh
  - scripts/governance/test-governed-paths.sh
  - scripts/governance/test-hook-protocol.sh
  - scripts/governance/test-list-pr-files.sh
  - scripts/lint/harness.sh
  - scripts/test-doctor.sh
  - scripts/test-github-settings.sh
  - scripts/test-qodana.sh
  - scripts/upstream/test-changed-dependencies.sh
  - scripts/ci/github-api-poll-harness.sh
  - scripts/ci/test-wait-for-dependency-snapshots.sh
  - scripts/ci/test-wait-for-wrapper-validation.sh
  - scripts/lint/shell-tests-and-isolation.sh
  - scripts/lint/test-shell-tests-and-isolation.sh
  - .claude/CLAUDE.md
  - .planning/todos/pending/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md
  - .planning/todos/completed/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md
files_deleted:
  - .planning/todos/pending/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md
autonomous: true
requirements: [CICD-08, AIDEV-08]

estimate:
  tokens: 45000
  raw_tokens: 90000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "Who writes a shell test that hands the PATH of its caller to a repository script, as PATH=\"$PATH\" or after a directory of fakes, gets a failed shell-tests-and-isolation step that names the test and the script"
    - "A repository script under test finds only the fakes and the tools that its test names, so a tool that the test forgot is missing on a workstation and on a runner alike"
    - "Who runs a shell test without a tool it needs reads the name of the tool and the command that starts the test correctly"
    - "The fake gh, the fake sleep, the start of the script and the predicates of the two wait tests exist once, and each test still shows its script, its variables and its answers"
    - "Every shell test passes with the cases it had before, in bash 3.2 and in bash 5, and the test of the step has one more, 27"
    - "The Build Rule says what a test must do, names link_tools as the way to build the directory of links, and forbids the PATH of the caller"
  artifacts:
    - path: "scripts/lib/tool-links.sh"
      provides: "link_tools, the one way a shell test builds the directory of links to the real tools"
      contains: "link_tools() {"
    - path: "scripts/ci/github-api-poll-harness.sh"
      provides: "The fakes, the isolated start, the predicates and the workflow guards that both wait tests use"
      contains: "run_isolated() {"
    - path: "scripts/lint/shell-tests-and-isolation.sh"
      provides: "The check, with a second look that finds the PATH of the caller behind env -i"
      contains: "callers_path"
    - path: "scripts/lint/test-shell-tests-and-isolation.sh"
      provides: "The planted tests that hand the PATH of the caller on, and the positive fixture with a PATH of its own"
      contains: "scripts/test-path.sh"
    - path: ".planning/todos/completed/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md"
      provides: "The closed todo"
      contains: "## Outcome"
  key_links:
    - from: "scripts/governance/test-hook-protocol.sh"
      to: "scripts/lib/tool-links.sh"
      via: "the test sources the library and no longer holds the function, as every other test with a directory of links does"
      pattern: "lib/tool-links\\.sh"
    - from: "scripts/ci/test-wait-for-wrapper-validation.sh"
      to: "scripts/ci/github-api-poll-harness.sh"
      via: "the test sources the harness, and run_wait adds the variables of a valid call to run_isolated"
      pattern: "github-api-poll-harness\\.sh"
    - from: "scripts/ci/github-api-poll-harness.sh"
      to: "scripts/lib/tool-links.sh"
      via: "the harness links the tools of the wait scripts with link_tools"
      pattern: "lib/tool-links\\.sh"
    - from: ".claude/CLAUDE.md"
      to: "scripts/lib/tool-links.sh"
      via: "the Build Rule names the function and leaves its details to the comment of the function"
      pattern: "link_tools"
---

<objective>
A script under test sees only the fakes and the tools that its test names. One function builds the directory of these
tools, the two wait tests share one harness, and the lint step fails a test that hands the PATH of its caller on.

Purpose: twelve shell tests start their script with `env -i` and then put the PATH of the caller back. Such a script
finds every tool of the workstation, so a tool that the runner lacks, or a stand-in that only the workstation has, goes
unnoticed until CI runs. The step cannot see it today, because its hook sees only a start without `env -i`.
Output: three commits in one pull request. The first gives every test its directory of links, the second moves what the
two wait tests share into one file, and the third adds the check, changes the rule and closes the todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/skills/verify-before-commit/SKILL.md
@.planning/todos/pending/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md
</context>

<planning_decisions>

**Who passes the PATH on today.** A search for `PATH=` followed by `$PATH` in the shell tests found 35 lines in 13 files
at ba70a7d6. Twelve are tests: the one in `scripts/adr/`, the five in `scripts/ci/`, `scripts/test-qodana.sh`, and in
`scripts/governance/` those of both ask hooks, the deny hook, the check of the governed files and the listing of the
files of a pull request. The thirteenth is the test of the step, whose fixtures do it on purpose. The new step, run over
14 of the old tests, reported the same twelve and no other. The reason is convenience in all of them: no tool resists a
link, the lists were only never written. The patch of Task 1 and the harness of Task 2 hold the list of each test.

**Two files, one purpose each** (ADR-0029, questions 1 and 5). Neither is `scripts/lint/harness.sh`, which builds the
fixture repositories and the fake lint tools of the lint tests.

- `scripts/lib/tool-links.sh` holds `link_tools` alone. The function exists already, in `test-hook-protocol.sh`, and
  thirteen other files make the same links by hand. It moves to `scripts/lib/`, where every script directory looks for
  shared shell code.
- `scripts/ci/github-api-poll-harness.sh` holds what only the two wait tests share. It stands beside
  `github-api-poll.sh`, the code that both wait scripts share, and carries its name. It is no `test-*.sh`, or the step
  would run it.

A test still writes its own `env -i` line, because the variables behind it differ in every test and a reader of the test
looks for them there. So the general part is one function and no framework. The order of PATH is visible in that line:
fakes, then links. The fake `sleep` has two users, the wait tests, so it lives in their harness.

**New helpers, and why not in an existing one** (question 5):

- `link_tools`: a function of a test until now. New is only the message for a missing tool, which replaces the one that
  `harness.sh` had for `rg` and `jq`.
- `run_isolated`: both wait tests have it twice each, as `run_wait` and `run_wait_isolated`. They differ in the fake
  `sleep` and in which stream they keep. With the fake `sleep` in every case one function is enough.
- `text_only_in`: `id_token_only_in` and `write_only_in` were one function with two literals.
- `finish`: the last three lines of both wait tests. `scripts/lint/harness.sh` has the same function, but it builds the
  fixtures of the lint tests when it is loaded.
- `expect_equal` in `test-tool-links.sh`: `assert_eq` of `scripts/lint/harness.sh` does the same, but that file loads
  `tool-links.sh`, so the test of the library would depend on a user of the library.
- `callers_path` and the `env` program in it: both belong to the step, beside its hook file. The hook cannot do this
  work, as `env -i` drops it.

**How the step sees the PATH of the caller.** It puts a directory of its own first on the PATH of every test. A PATH
that names this directory can only come from the caller. The directory holds an `env` that looks at the PATH it is told
to set, notes the test and the script when that PATH names the directory, and becomes the real `env`. So the check asks
what the script gets and not how the test wrote it, and a test may build its PATH without `link_tools`. Output:
`inherited PATH: scripts/test-path.sh started scripts/target.sh`.

| Other way                          | Why not                                                                                                     |
| ---------------------------------- | ----------------------------------------------------------------------------------------------------------- |
| A search for `$PATH` in the source | The header of the step says that it does not read the source. It misses a PATH under another name, which the third planted test has, and it reports a test that gives `$PATH` to a tool and not to a script |
| A stand-in for `bash`              | Every fake starts through `env bash`, so each of its starts would pay for one more process, and every directory of links would link the stand-in |
| A function `env` in the hook file  | `command -v env` then prints the bare name, so a link made from it leads to itself                         |

**What escapes, and why that is acceptable.** `/usr/bin/env` by its path, a PATH of system directories written out, a
removed BASH_ENV, `bash -c`, a program without `.sh` in its name, and a grandchild. The last four were limits before.
Nobody writes the first two by accident, all 35 lines of today have none of them, and the header of the step names each
for a reviewer.

**bash 3.2 and 5, macOS and Linux.** All of this ran while planning:

- Links that could break: the `rm` stand-in that a coding session puts first on PATH works through a link, and so do
  `shasum` (a perl script), `git`, `timeout`, `ps` and `python3` of mise. So the second lookup of the wait tests, which
  took system tools from `/usr/bin:/bin` only, goes. `python3` of pyenv fails (`pyenv-exec: sed: command not found`), as
  a shim needs more than its link. Every test therefore runs under `mise x --`, as the repository documents it.
- macOS, bash 3.2.57 and 5.3.20: 21 tests with 1718 cases passed through the new step, in bash 5 with its `env` still
  started by `sh`. Task 3 runs the whole step in both.
- Linux (Debian 12 in a container, bash 5.2, `sh` is dash, Python 3.11): 19 of the 21 tests passed.
  `test-check-governed-files.sh` and `test-list-pr-files.sh` failed there on `--raw-output0`, because the jq 1.6 of
  Debian lacks it, and not on a link. The runner has the jq of `mise.toml`. `test-dump-java-processes.sh` needs a
  container that reaps its orphans (`--init`), before and after this change.
- CI itself was not observed: the GitHub CLI had no valid login. The lint tests already link `jq` and `rg` of mise in
  the same way, and they run on the runner.

**No tool is missing in silence.** Several hooks hide standard error and have an answer for a failure, so a case could
pass for a wrong reason. In a copy every script under test logged each command that bash did not find, and the tests ran
again. The log held only the cases that take a tool or a library away on purpose.

**Time.** Measured while planning, in turn on a busy machine in bash 3.2: 20 tests took 220 s and 204 s before the
change, with 134 s and 125 s of processor time. The same tests and the new one took 199 s and 125 s after it. With an
`env` started by `sh`, which is bash on macOS, they took 255 s and 149 s, so the step starts it with `dash` where the
machine has one, as macOS and the runner do. The whole step took 481 s with this change at ba70a7d6.

**Corrected in the todo.**

- `scripts/test-apply-github-settings.sh` is `scripts/test-github-settings.sh` today, and it is isolated already.
- "Every shell test starts its scripts through it" becomes: every test builds its directory of links with the library.
  The start stays in the test, for the reason above.
- `scripts/lint/harness.sh` is not extended.

**Corrected in the Build Rule.** It asks for `env` in the directory of links for the shebang of a fake. The kernel
starts `/usr/bin/env` by its path, and only `bash` is looked up. Most of the lists have no `env`.

**Two lists become strict.** `harness.sh` and `test-doctor.sh` skipped a tool that the machine lacks. `link_tools` fails
instead. Both lists hold `sha256sum` and `shasum`. `test-doctor.sh` needs both already, because it removes each in turn,
and macOS and the runner have both. The list of `harness.sh` gains `chmod`, which the step of Task 3 runs to make its
`env` executable: 15 of the 27 cases of its test fail without it.

**Owners.** The Build Rules of `.claude/CLAUDE.md` own how a test starts a script, the header of the step how that is
checked and what escapes, `tool-links.sh` how the links are made, and ADR-0029 the split. The Build Rules are text
outside the GSD markers, so nothing is generated. `docs/tooling.md` and `.planning/codebase/TESTING.md` stay as they
are: what they say about the step and about `env -i` is still true.

**One pull request.** The check can only go in after the last test is converted, and the whole removes more lines than
it adds. Three commits keep the review in parts, and the lint is green after each.

**Governed.** `governance/governed-paths.txt` and every changed file under `scripts/lib/`, `scripts/ci/`,
`scripts/governance/` and `scripts/lint/`, 21 files. They change only with the Edit and Write tools. The edit hook is
silent in the worktree of an executor (ADR-0015, amendment of 2026-11-24), and the merge back asks the author once, with
the list of these files. The pull request needs the label `governance-approved`.

**Not needed.** No Qodana run and no Gradle check of a module, because no Kotlin or Gradle file changes. `scripts/ci` is
an input of the functional tests of `build-logic`, so the pull request runs that job. The work plan has no row for this
todo.

**GSD detectors of plan:pre.** API coverage: no external API. Assumption delta: skipped, because a quick task has no
section in the roadmap. Schema gate: no schema file. Security: the threat model below.
</planning_decisions>

<tasks>

<task type="tracer">
  <name>Task 1: Give every script under test only the tools that its test names</name>
  <files>scripts/lib/tool-links.sh, scripts/lib/test-tool-links.sh, governance/governed-paths.txt, scripts/adr/test-check-coming-from-aggregates.sh, scripts/ci/test-dump-java-processes.sh, scripts/ci/test-functional-test-inputs.sh, scripts/ci/test-retry-on-rate-limit.sh, scripts/governance/test-ask-governed-edit.sh, scripts/governance/test-ask-governed-merge.sh, scripts/governance/test-check-branch-name.sh, scripts/governance/test-check-governed-files.sh, scripts/governance/test-check-pr-title.sh, scripts/governance/test-deny-claude-md-managed-edit.sh, scripts/governance/test-governed-paths.sh, scripts/governance/test-hook-protocol.sh, scripts/governance/test-list-pr-files.sh, scripts/lint/harness.sh, scripts/test-doctor.sh, scripts/test-github-settings.sh, scripts/test-qodana.sh, scripts/upstream/test-changed-dependencies.sh</files>
  <read_first>
    The section new_files and the section patch_task_1 below; each test before its first edit.
  </read_first>
  <action>
    Write scripts/lib/tool-links.sh and scripts/lib/test-tool-links.sh with the Write tool, from new_files. Then make
    the test executable with chmod +x, which changes no content: nearly every test is executable, and the library is
    not.

    Apply patch_task_1 with the Edit tool, file by file, tracer first: test-hook-protocol.sh, where the function comes
    from, then test-check-governed-files.sh and test-list-pr-files.sh, which starts two scripts. Run these three
    before the rest. Use replace_all for the repeated start lines of a file. In each test the library is sourced right
    after the paths of the test, and link_tools is called after TMP exists. Keep the order of the tools as the patch
    has it.

    When a case fails after the change, the script needs a tool that the list lacks. Find it in the script, add it to
    the list and say so in the summary. Never add a tool that nothing runs, and never fall back to the PATH of the
    caller.

    The comment of governance/governed-paths.txt gains the phrase for the new library, in the list of its neighbours.

    The first verify command runs every test of the list and takes 8 minutes: run it in the background.

    Commit: "test(scripts): give a script under test only the tools that its test names (quick task 270101-ikl)".
  </action>
  <verify>
    <automated>bash -c 'n=0; bad=0; while read -r _ t want; do n=$((n + 1)); out=$(mise x -- bash "$t" 2>&1 </dev/null) || bad=1; grep -A4 "^FAIL" <<<"$out"; got=$(tail -n 1 <<<"$out"); echo "$t: $got"; [[ " $got" == *" $want passed, 0 failed" ]] || { echo "  expected $want"; bad=1; }; done < <(grep "^1 scripts/" .planning/quick/270101-ikl-*/270101-ikl-PLAN.md); [[ $n -gt 0 && $bad -eq 0 ]]'</automated>
    <automated>bash -c 'set -uo pipefail; files=$(git grep -lwE "PATH=\"?[^\" ]*[$][{]?PATH" -- "scripts/test-*.sh" "scripts/*/test-*.sh" "scripts/*/*harness.sh") || exit 1; echo "$files"; ! grep -vE "^scripts/(ci/test-wait-for-|lint/test-shell-tests-and-isolation)" <<<"$files" && [[ $(wc -l <<<"$files") -eq 3 ]]'</automated> [HEAD=13 EXPECT==3]
    <automated>bash -c 'loops=$(git grep -n "ln -s .*command -v" -- scripts) || [[ $? -eq 1 ]] || exit 1; echo "$loops"; [[ -z $loops ]]'</automated> [HEAD=13 EXPECT==0]
    <automated>mise x -- scripts/lint.sh shellcheck editorconfig reuse typos vale latin-script</automated>
  </verify>
  <done>Every test of the list passes with the number of cases that test_counts gives, the two wait tests and the
  fixtures of the step are the only places left that hand the PATH of the caller on, and no test builds its links with a
  loop of its own.</done>
</task>

<task type="auto">
  <name>Task 2: Let the two wait tests share one harness</name>
  <files>scripts/ci/github-api-poll-harness.sh, scripts/ci/test-wait-for-dependency-snapshots.sh, scripts/ci/test-wait-for-wrapper-validation.sh</files>
  <read_first>
    Both tests in full, scripts/ci/github-api-poll.sh, and the sections new_files and wait_tests below.
  </read_first>
  <action>
    Write scripts/ci/github-api-poll-harness.sh with the Write tool, from new_files. Then change both tests as the
    section wait_tests lists it. Every case keeps its name, its answers and its expectations, and only the two helper
    calls that wait_tests names change inside a case. Rewriting a whole test with one Write is fine, as most of the
    change is a removal; compare the cases with git diff afterwards.

    What changes for a case: it always runs with the fake sleep, so the variable that set the interval to 0 goes, and
    OUT holds standard output and then standard error instead of the two interleaved. No case reads the order.

    Commit: "test(ci): keep what the two wait tests share in one harness (quick task 270101-ikl)".
  </action>
  <verify>
    <automated>bash -c 'n=0; bad=0; while read -r _ t want; do n=$((n + 1)); out=$(mise x -- bash "$t" 2>&1 </dev/null) || bad=1; grep -A4 "^FAIL" <<<"$out"; got=$(tail -n 1 <<<"$out"); echo "$t: $got"; [[ " $got" == *" $want passed, 0 failed" ]] || { echo "  expected $want"; bad=1; }; done < <(grep "^2 scripts/" .planning/quick/270101-ikl-*/270101-ikl-PLAN.md); [[ $n -gt 0 && $bad -eq 0 ]]'</automated>
    <automated>bash -c 'set -euo pipefail; names() { grep -oE "expect \"[^\"]+\"" | sort; }; for t in dependency-snapshots wrapper-validation; do f=scripts/ci/test-wait-for-$t.sh; old=$(git show "ba70a7d6:$f"); diff <(names <<<"$old") <(names <"$f"); done; echo "the names of the cases are the same"'</automated>
    <automated>bash -c 'names() { grep -oE "^[a-z_]+\(\)" "scripts/ci/test-wait-for-$1.sh" | sort; }; both=$(comm -12 <(names dependency-snapshots) <(names wrapper-validation)); echo "$both"; [[ $both == "run_wait()" && $(wc -l <<<"$both") -eq 1 ]]'</automated> [HEAD=22 EXPECT==1]
    <automated>mise x -- scripts/lint.sh shellcheck editorconfig reuse typos vale latin-script</automated>
  </verify>
  <done>The two tests define one function of the same name, run_wait, which holds what differs: the script and its
  variables. Both pass with the cases they had, 167 and 131.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 3: Fail a test that hands the PATH of its caller on, and close the todo</name>
  <files>scripts/lint/shell-tests-and-isolation.sh, scripts/lint/test-shell-tests-and-isolation.sh, .claude/CLAUDE.md, .planning/todos/pending/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md, .planning/todos/completed/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md</files>
  <read_first>
    Both files of the step in full, and the section patch_task_3 below.
  </read_first>
  <behavior>
    - A planted test that runs env -i with PATH="$PATH" passes on its own, fails the step and is named with its script.
    - So is one that puts a directory before the PATH of the caller in an array, and one that copies the PATH into
      another variable and starts env through exec. The first .sh argument is the script, a later one is not.
    - A test whose last PATH is its own is not reported, even when an earlier one was the caller's.
    - The positive fixture passes with a PATH that holds no directory of the caller, and sees the decoys as before.
    - The four ways to inherit the whole environment are reported as before, word for word.
  </behavior>
  <action>
    Change the test first, from patch_task_3, and run it: the case "inherited PATH: one report line per negative
    fixture" must fail, because the step does not look yet. Then change the step from the same patch, and run the test
    again. The Build Rule in .claude/CLAUDE.md changes with the same patch; it stands outside the GSD markers, so
    generate nothing.

    Move the todo with git mv to .planning/todos/completed/ and add a section Outcome at its end, in the form of its
    neighbours: the task and the date, then one point each for the library, the harness of the wait tests, the check
    with its message and what escapes it, and the three corrections of the todo from planning_decisions.

    Commit: "feat(lint): fail a shell test that hands the PATH of its caller on (quick task 270101-ikl)".

    Last, run the whole lint in bash 3.2 and the step once more in bash 5. The second verify command does both and
    fails when one of the two is missing, because which bash comes first on PATH depends on how the shell was started.
    Run it in the background, as it takes more than 15 minutes.
  </action>
  <verify>
    <automated>bash -c 'n=0; bad=0; while read -r _ t want; do n=$((n + 1)); out=$(mise x -- bash "$t" 2>&1 </dev/null) || bad=1; grep -A4 "^FAIL" <<<"$out"; got=$(tail -n 1 <<<"$out"); echo "$t: $got"; [[ " $got" == *" $want passed, 0 failed" ]] || { echo "  expected $want"; bad=1; }; done < <(grep "^3 scripts/" .planning/quick/270101-ikl-*/270101-ikl-PLAN.md); [[ $n -gt 0 && $bad -eq 0 ]]'</automated>
    <automated>bash -c 'set -eu; pin=$(mktemp -d); trap "rm -rf \"$pin\"" EXIT; for run in "/bin/bash 3" "/opt/homebrew/bin/bash 5 shell-tests-and-isolation"; do set -- $run; ln -sf "$1" "$pin/bash"; PATH="$pin:$PATH" mise x -- bash -c "((BASH_VERSINFO[0] == $2)) || { echo \"bash $2 is missing\"; exit 1; }; scripts/lint.sh ${3-}" || exit 1; done'</automated>
    <automated>bash -c 'old=.planning/todos/pending/2026-12-23-give-the-shell-tests-one-isolation-harness-and-reject-an-inh.md; [[ ! -e $old ]] && grep -q "^## Outcome$" "${old/pending/completed}"'</automated>
  </verify>
  <done>The step names each planted test that hands the PATH of its caller on, its test passes with 27 cases, the whole
  lint passes, and the step passes with bash 5 too. The todo is closed.</done>
</task>

</tasks>

<test_counts>

The task, the test and its number of cases at the end of that task. The first verify command of each task reads these
lines. Apart from the new `test-tool-links.sh` and the last line, the numbers are those of ba70a7d6.

```text
1 scripts/adr/test-check-coming-from-aggregates.sh 72
1 scripts/ci/test-dump-java-processes.sh 37
1 scripts/ci/test-functional-test-inputs.sh 186
1 scripts/ci/test-retry-on-rate-limit.sh 57
1 scripts/governance/test-ask-governed-edit.sh 64
1 scripts/governance/test-ask-governed-merge.sh 170
1 scripts/governance/test-check-branch-name.sh 12
1 scripts/governance/test-check-governed-files.sh 172
1 scripts/governance/test-check-pr-title.sh 29
1 scripts/governance/test-deny-claude-md-managed-edit.sh 67
1 scripts/governance/test-governed-paths.sh 2
1 scripts/governance/test-hook-protocol.sh 45
1 scripts/governance/test-list-pr-files.sh 25
1 scripts/lib/test-tool-links.sh 4
1 scripts/lint/test-claude-md-citations.sh 20
1 scripts/lint/test-claude-md.sh 124
1 scripts/lint/test-claude-tracking.sh 36
1 scripts/lint/test-cooldown.sh 13
1 scripts/lint/test-latin-script.sh 54
1 scripts/lint/test-link-anchors.sh 34
1 scripts/lint/test-link-cycles.sh 68
1 scripts/lint/test-locale-assignments.sh 6
1 scripts/lint/test-renovate-notes.sh 34
1 scripts/lint/test-settings-schema.sh 57
1 scripts/lint/test-shell-tests-and-isolation.sh 26
1 scripts/lint/test-skill-mapping.sh 38
1 scripts/test-doctor.sh 433
1 scripts/test-github-settings.sh 147
1 scripts/test-lint.sh 181
1 scripts/test-qodana.sh 130
1 scripts/upstream/test-changed-dependencies.sh 117
2 scripts/ci/test-wait-for-dependency-snapshots.sh 167
2 scripts/ci/test-wait-for-wrapper-validation.sh 131
3 scripts/lint/test-shell-tests-and-isolation.sh 27
```

</test_counts>

<new_files>

`scripts/lib/tool-links.sh`, mode 644:

```bash
# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# Builds a directory of links to real tools for the PATH of a script that a shell test starts, written once (ADR-0029).
# Source this file.

# link_tools <directory> <tool>...: makes the directory when it is missing and links each tool into it under its own
# name, as the PATH of the test finds it. A PATH of the fakes and this directory holds only what the test names, so a
# tool that the test forgets is missing on every machine. `type -P` finds the program where bash has a builtin of that
# name. A missing tool is named on standard error, and the function fails. A script or a fake that starts through
# `#!/usr/bin/env bash` needs bash among the tools. The shim of a version manager needs more than its link, so a test
# runs under mise, which puts the programs themselves on PATH.
link_tools() {
  local directory=$1 tool program
  shift
  mkdir -p "$directory" || return
  for tool in "$@"; do
    program=$(type -P "$tool") || {
      echo "link_tools: $tool is not on PATH; run the test as mise x -- bash <test script>" >&2
      return 1
    }
    ln -s "$program" "$directory/$tool" || return
  done
}
```

`scripts/lib/test-tool-links.sh`, mode 755:

```bash
#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests of link_tools in tool-links.sh. The function runs in a subshell of this test, so no case starts a
# script.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
# shellcheck source=/dev/null
source "$SCRIPT_DIR/tool-links.sh"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

passed=0
failed=0

# expect_equal <name> <actual> <expected>
expect_equal() {
  if [[ $2 == "$3" ]]; then
    passed=$((passed + 1))
    echo "ok   - $1"
  else
    failed=$((failed + 1))
    echo "FAIL - $1"
    printf '       got: %s\n       expected: %s\n' "$2" "$3"
  fi
}

# printf is a builtin of bash too: the link leads to the program.
status=0
output=$(link_tools "$TMP/new/tools" printf cat 2>&1) || status=$?
expect_equal "two tools: succeeds without a word" "$status $output" "0 "
expect_equal "two tools: the directory holds these tools and nothing else" \
  "$(cd "$TMP/new/tools" && printf '%s ' *)" "cat printf "
expect_equal "a builtin: the link runs the program of that name" "$("$TMP/new/tools/printf" '%s' text)" "text"

status=0
output=$(link_tools "$TMP/some" cat no-such-tool 2>&1) || status=$?
expect_equal "a missing tool: fails and names the tool" "$status $output" \
  "1 link_tools: no-such-tool is not on PATH; run the test as mise x -- bash <test script>"

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
```

`scripts/ci/github-api-poll-harness.sh`, mode 644:

```bash
# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The shared setup of the tests of the scripts that wait for the GitHub API through github-api-poll.sh. Source this file
# after `set -euo pipefail`; it sets no shell option. A case runs the real script with a fake `gh`, which logs its
# arguments and replays scripted answers, and a fake `sleep`, which logs what the script would wait for. The guard
# helpers read one job or the triggers of a real workflow file.

# shellcheck source=/dev/null
source "$(dirname "${BASH_SOURCE[0]}")/../lib/tool-links.sh"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

# The PATH of a case: the fakes in bin, then the tools that the script, its helper and the fakes run.
mkdir -p "$TMP/bin"
link_tools "$TMP/tools" awk bash cat dirname jq mktemp rm

passed=0
failed=0

# --- the fakes -----------------------------------------------------------------------------------

# For call N the fake prints $FAKE_DIR/call.N.json to standard output, writes $FAKE_DIR/call.N.stderr to standard
# error when that file exists and exits with $FAKE_DIR/call.N.status (default 0). When N exceeds the number of
# scripted answers (the file $FAKE_DIR/scripted), the last scripted answer repeats. Every call logs its arguments
# as one line to $FAKE_DIR/gh.log.
cat >"$TMP/bin/gh" <<'FAKE'
#!/usr/bin/env bash
set -u
count=0
if [[ -f $FAKE_DIR/count ]]; then
  count=$(<"$FAKE_DIR/count")
fi
count=$((count + 1))
echo "$count" >"$FAKE_DIR/count"
echo "$*" >>"$FAKE_DIR/gh.log"
scripted=$(<"$FAKE_DIR/scripted")
n=$count
if ((n > scripted)); then
  n=$scripted
fi
if [[ -f $FAKE_DIR/call.$n.json ]]; then
  cat "$FAKE_DIR/call.$n.json"
fi
if [[ -f $FAKE_DIR/call.$n.stderr ]]; then
  cat "$FAKE_DIR/call.$n.stderr" >&2
fi
status=0
if [[ -f $FAKE_DIR/call.$n.status ]]; then
  status=$(<"$FAKE_DIR/call.$n.status")
fi
exit "$status"
FAKE

# Every call of the fake sleep appends one line to $FAKE_DIR/sleep.log: the number of gh calls so far and the arguments
# of the sleep.
cat >"$TMP/bin/sleep" <<'FAKE'
#!/usr/bin/env bash
set -u
count=0
if [[ -f $FAKE_DIR/count ]]; then
  count=$(<"$FAKE_DIR/count")
fi
echo "$count $*" >>"$FAKE_DIR/sleep.log"
FAKE
chmod +x "$TMP/bin/gh" "$TMP/bin/sleep"

# --- assertion helpers ---------------------------------------------------------------------------

CASE=0
FAKE_DIR=''
OUT=''
CODE=0

# expect <name> <command...>: passes when the command succeeds; a failure prints the last run's output.
expect() {
  local name=$1 line
  shift
  if "$@"; then
    passed=$((passed + 1))
    echo "ok   - $name"
  else
    failed=$((failed + 1))
    echo "FAIL - $name (exit $CODE, $(calls) call(s))"
    while IFS= read -r line; do
      echo "       | $line"
    done <<<"$OUT"
  fi
}

contains() { grep -Fq -- "$1" <<<"$OUT"; }
absent() { ! grep -Fq -- "$1" <<<"$OUT"; }
exit_code_is() { [[ $CODE -eq $1 ]]; }
calls_is() { [[ $(calls) -eq $1 ]]; }
# line_count_is <fixed-string-prefix> <count>: exactly <count> lines of the output start with the prefix.
line_count_is() { [[ $(grep -c -- "^$1" <<<"$OUT" || true) -eq $2 ]]; }
# logged_call_is <n> <text>: the n-th logged gh call is exactly the text.
logged_call_is() { [[ $(sed -n "${1}p" "$FAKE_DIR/gh.log" 2>/dev/null) == "$2" ]]; }
stderr_is() { [[ $(<"$FAKE_DIR/stderr") == "$1" ]]; }
stdout_is_empty() { [[ ! -s $FAKE_DIR/stdout ]]; }
# sleeps_are <text>: the log of the fake sleep is exactly the text.
sleeps_are() { [[ $(cat "$FAKE_DIR/sleep.log" 2>/dev/null) == "$1" ]]; }
not() { ! "$@"; }

calls() {
  if [[ -f "$FAKE_DIR/count" ]]; then
    cat "$FAKE_DIR/count"
  else
    echo 0
  fi
}

# finish: the totals, and exit 1 when a case failed. It ends the test.
finish() {
  echo
  echo "$passed passed, $failed failed"
  if [[ $failed -ne 0 ]]; then exit 1; fi
}

# --- scenario helpers ----------------------------------------------------------------------------

# new_case: a fresh scenario directory, so one case never sees another's counter or scripted answers.
new_case() {
  CASE=$((CASE + 1))
  FAKE_DIR="$TMP/case-$CASE"
  mkdir -p "$FAKE_DIR"
  : >"$FAKE_DIR/gh.log"
  OUT=''
  CODE=0
}

# script_call <n> <status> <stdout-text> [stderr-text]: scripts answer <n> of the fake gh.
script_call() {
  local n=$1 status=$2 text=$3 err=${4:-}
  printf '%s' "$text" >"$FAKE_DIR/call.$n.json"
  echo "$status" >"$FAKE_DIR/call.$n.status"
  if [[ -n $err ]]; then
    printf '%s\n' "$err" >"$FAKE_DIR/call.$n.stderr"
  fi
  echo "$n" >"$FAKE_DIR/scripted"
}

# run_isolated <script> [VAR=value | !VAR ...]: runs the script in an environment built from nothing: `env -i` followed
# by the PATH of the case, a HOME and a TMPDIR inside the temporary directory of the test (the script keeps the answer
# and the standard error of gh in temporary files), the directory of the case for the fakes, and the given variables. A
# later assignment of a name wins, and a leading "!" removes the name. It sets CODE and OUT, which is standard output
# and then standard error, and keeps each stream in a file of the case.
run_isolated() {
  local script=$1 arg item
  shift
  local -a assignments=("PATH=$TMP/bin:$TMP/tools" "HOME=$TMP" "TMPDIR=$TMP" "FAKE_DIR=$FAKE_DIR") kept
  for arg in "$@"; do
    if [[ $arg == '!'* ]]; then
      kept=()
      for item in "${assignments[@]}"; do
        [[ $item == "${arg#!}="* ]] || kept+=("$item")
      done
      assignments=("${kept[@]}")
    else
      assignments+=("$arg")
    fi
  done
  CODE=0
  env -i "${assignments[@]}" "$script" >"$FAKE_DIR/stdout" 2>"$FAKE_DIR/stderr" || CODE=$?
  OUT=$(cat "$FAKE_DIR/stdout" "$FAKE_DIR/stderr")
}

# --- guard helpers -------------------------------------------------------------------------------

# code_lines <file>: the file without comment lines, so a guard matches on code only.
code_lines() { grep -v '^[[:space:]]*#' "$1" || true; }

# job_block <file> <job>: the lines of one job, from its two-space-indented key to the next job key or the end.
job_block() {
  code_lines "$1" | awk -v job="$2" '
    $0 ~ "^  " job ":[[:space:]]*$" { inblock = 1; print; next }
    /^[^[:space:]]/ { inblock = 0 }
    /^  [^[:space:]]/ { inblock = 0 }
    inblock { print }'
}

# on_block <file>: the `on:` block, from the `on:` line to the next line that starts with a non-space character.
on_block() {
  code_lines "$1" | awk '
    /^on:/ { inblock = 1; print; next }
    /^[^[:space:]]/ { inblock = 0 }
    inblock { print }'
}

# The matchers read a captured block, never a pipe: with pipefail, `grep -q` closing the pipe early would fail the
# pipeline of a match.
# job_has_line <file> <job> <line>: the job block has exactly this line.
job_has_line() {
  local block
  block=$(job_block "$1" "$2")
  grep -Fxq -- "$3" <<<"$block"
}
# job_matches <file> <job> <ere>: some line of the job block matches the pattern.
job_matches() {
  local block
  block=$(job_block "$1" "$2")
  grep -Eq -- "$3" <<<"$block"
}
# on_matches <file> <ere>: some line of the `on:` block matches the pattern.
on_matches() {
  local block
  block=$(on_block "$1")
  grep -Eq -- "$2" <<<"$block"
}
# text_only_in <file> <job> <text>: the text appears exactly once in the code of the file, and inside that job.
text_only_in() {
  local total inside block
  total=$(code_lines "$1" | grep -c -- "$3" || true)
  block=$(job_block "$1" "$2")
  inside=$(grep -c -- "$3" <<<"$block" || true)
  [[ $total -eq 1 && $inside -eq 1 ]]
}
```

</new_files>

<wait_tests>

The same steps for `test-wait-for-dependency-snapshots.sh` (S) and `test-wait-for-wrapper-validation.sh` (W). Everything
that is not named stays.

1. Header: the line that starts with "The last cases run the script in the environment of the Build Rules" becomes
   `# github-api-poll-harness.sh starts the script and holds the fakes.`
2. After the `WORKFLOWS=` line come `# shellcheck source=/dev/null` and, on the next line,
   `source "$SCRIPT_DIR/github-api-poll-harness.sh"`. The lines from `TMP=$(mktemp -d)` to `failed=0` go.
3. The sections "fake gh" and "assertion helpers" go.
4. In "scenario helpers", `new_case` and `script_call` go with their comments. `answer` (S) and `runs_json` (W) stay.
   `run_wait` and its comment become, with `"BASE_SHA=$BASE" "HEAD_SHA=$HEAD"` in S where W has `"GITHUB_SHA=$SHA"`:

   ```bash
   # run_wait [VAR=value | !VAR ...]: runs the real wait script as run_isolated does, with the variables of a valid call
   # unless the case overrides or removes one.
   run_wait() {
     run_isolated "$WAIT" GITHUB_REPOSITORY=octo/repo "GITHUB_SHA=$SHA" GH_TOKEN=fake-token "$@"
   }
   ```

5. In "guard helpers", `code_lines`, `job_block`, `on_block`, the comment about the matchers, `job_has_line`,
   `job_matches`, `on_matches` and `not` go. So do `write_only_in` (S) and `id_token_only_in` (W).
   `job_key_block`, `job_needs`, `line_of`, `step_before` (S), `code_matches` and `validation_users` (W) stay.
6. Two calls change: `write_only_in "$SUBMISSION" submit` becomes `text_only_in "$SUBMISSION" submit 'contents: write'`
   (S), and `id_token_only_in "$SCORECARD" analysis` becomes `text_only_in "$SCORECARD" analysis 'id-token: write'` (W).
7. Everything from the comment "The tools that the script, its helper and the fakes run" to the line before the comment
   of the next numbered case goes: the links, the fake `sleep`, `run_wait_isolated` and three predicates.
8. `run_wait_isolated` becomes `run_wait` in the last two groups of cases and in their comment.
9. The last three lines, which print the totals, become `finish`.

The results have 311 (S) and 291 (W) lines.
</wait_tests>

<patch_task_1>

Exact text for the Edit tool. The line numbers are those of ba70a7d6.

```diff
--- a/governance/governed-paths.txt
+++ b/governance/governed-paths.txt
@@ -290,4 +290,5 @@ scripts/lint/**
 # worktree, scripts/lib/sha256.sh how a script hashes a file that it compares with a pin or a manifest,
-# scripts/lib/usage.sed how a script prints its header as its usage text, and scripts/lib/markdown-links.awk the reading
-# of Markdown paths, link destinations and fenced blocks of the link-cycles and link-anchors checks.
+# scripts/lib/tool-links.sh which real tools a shell test lets a script see, scripts/lib/usage.sed how a script prints
+# its header as its usage text, and scripts/lib/markdown-links.awk the reading of Markdown paths, link destinations and
+# fenced blocks of the link-cycles and link-anchors checks.
 scripts/lib/**
--- a/scripts/adr/test-check-coming-from-aggregates.sh
+++ b/scripts/adr/test-check-coming-from-aggregates.sh
@@ -15,2 +15,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 SCRIPT="$SCRIPT_DIR/check-coming-from-aggregates.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 
@@ -118,5 +120,6 @@ line_count_is() { [[ $(grep -Fc -- "$1" <<<"$OUT" || true) -eq $2 ]]; }
 
-# The environment that the script starts with, and nothing else: PATH and the git isolation pair (`env -i` drops the
-# exported copies above).
-BASE_ENV=(PATH="$PATH" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null)
+# The environment that the script starts with, and nothing else: a PATH of the tools that it runs and the git isolation
+# pair (`env -i` drops the exported copies above).
+link_tools "$TMP/tools" awk bash git grep tr wc
+BASE_ENV=(PATH="$TMP/tools" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null)
 
--- a/scripts/ci/test-dump-java-processes.sh
+++ b/scripts/ci/test-dump-java-processes.sh
@@ -13,2 +13,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 SCRIPT="$SCRIPT_DIR/dump-java-processes.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 
@@ -48,2 +50,5 @@ chmod +x "$TMP/bin/jcmd"
 
+# The tools that the script and the stub run.
+link_tools "$TMP/tools" bash cat cp dirname find grep mkdir ps sleep timeout
+
 # --- assertion helpers ---------------------------------------------------------------------------
@@ -98,7 +103,7 @@ new_case() {
 # run_dump <argument...>: runs the script inside the case directory in an environment built from nothing: `env -i` with
-# the stub first on PATH and the case directory is the whole environment, so JAVA_HOME is absent by construction and
-# no real JVM is touched. Sets OUT (both streams) and CODE.
+# a PATH of the stub and the linked tools and with the case directory is the whole environment, so JAVA_HOME and a real
+# jcmd are absent by construction and no real JVM is touched. Sets OUT (both streams) and CODE.
 run_dump() {
   CODE=0
-  OUT=$(cd "$STUB_DIR" && env -i PATH="$TMP/bin:$PATH" STUB_DIR="$STUB_DIR" bash "$SCRIPT" "$@" 2>&1) || CODE=$?
+  OUT=$(cd "$STUB_DIR" && env -i PATH="$TMP/bin:$TMP/tools" STUB_DIR="$STUB_DIR" bash "$SCRIPT" "$@" 2>&1) || CODE=$?
 }
@@ -186,3 +191,3 @@ expect "--after 1: dumps after the wait" file_has "$DUMP/jcmd-l.txt" 'sun.tools.
 new_case
-(cd "$STUB_DIR" && exec env -i PATH="$TMP/bin:$PATH" STUB_DIR="$STUB_DIR" bash "$SCRIPT" --after 30 "$DUMP") \
+(cd "$STUB_DIR" && exec env -i PATH="$TMP/bin:$TMP/tools" STUB_DIR="$STUB_DIR" bash "$SCRIPT" --after 30 "$DUMP") \
   >"$STUB_DIR/after.log" 2>&1 &
--- a/scripts/ci/test-functional-test-inputs.sh
+++ b/scripts/ci/test-functional-test-inputs.sh
@@ -21,2 +21,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 SCRIPT="$SCRIPT_DIR/functional-test-inputs.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 REPO_ROOT=$(cd "$SCRIPT_DIR/../.." && pwd)
@@ -155,7 +157,8 @@ new_out() {
 
-# The environment that the script starts with, and nothing else: PATH, a HOME and a TMPDIR inside the test's own
-# temporary directory (the script creates a temporary directory and runs git and python3), and the hermetic git pair
-# (`env -i` drops the exported copies). No variable of the caller, such as the Actions variables of a runner, reaches the
-# script.
-BASE_ENV=(PATH="$PATH" HOME="$TMP" TMPDIR="$TMP" GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1)
+# The environment that the script starts with, and nothing else: a PATH of the tools that it runs, a HOME and a TMPDIR
+# inside the test's own temporary directory (the script creates a temporary directory and runs git and python3), and the
+# hermetic git pair (`env -i` drops the exported copies). No variable of the caller, such as the Actions variables of a
+# runner, reaches the script.
+link_tools "$TMP/tools" bash dirname git grep mktemp od python3 rm tr
+BASE_ENV=(PATH="$TMP/tools" HOME="$TMP" TMPDIR="$TMP" GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1)
 
@@ -540,3 +543,3 @@ printf '#!/bin/sh\nexit 1\n' >"$TMP/failing-python/python3"
 chmod +x "$TMP/failing-python/python3"
-run_pr "$REPO" PATH="$TMP/failing-python:$PATH"
+run_pr "$REPO" PATH="$TMP/failing-python:$TMP/tools"
 expect "mise, a python3 that fails: runs the suite" runs_suite
--- a/scripts/ci/test-retry-on-rate-limit.sh
+++ b/scripts/ci/test-retry-on-rate-limit.sh
@@ -11,2 +11,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 WRAPPER="$SCRIPT_DIR/retry-on-rate-limit.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 
@@ -59,2 +61,5 @@ chmod +x "$TMP/fake-command" "$TMP/fake-args"
 
+# The tools that the wrapper and the fake commands run.
+link_tools "$TMP/tools" bash cat env grep mktemp rm sleep tee
+
 # --- assertion helpers ---------------------------------------------------------------------------
@@ -114,6 +119,7 @@ runs() {
 # run_wrapper <delay> <github-actions> <command...>: runs the wrapper with the given delay, in an environment built
-# from nothing: `env -i` with a PATH, a TMPDIR inside the test's temporary directory (the wrapper keeps the output of the
-# command in a temporary file), the case directory and the delay is the whole environment, so the cases behave the same
-# on a runner and on a workstation. github-actions is `true` to run as a workflow step, which adds GITHUB_ACTIONS=true,
-# and anything else to run without the variable. Sets OUT (both streams, interleaved as a log would show them) and CODE.
+# from nothing: `env -i` with a PATH of the linked tools, a TMPDIR inside the test's temporary directory (the wrapper
+# keeps the output of the command in a temporary file), the case directory and the delay is the whole environment, so the
+# cases behave the same on a runner and on a workstation. github-actions is `true` to run as a workflow step, which adds
+# GITHUB_ACTIONS=true, and anything else to run without the variable. Sets OUT (both streams, interleaved as a log would
+# show them) and CODE.
 run_wrapper() {
@@ -121,3 +127,3 @@ run_wrapper() {
   shift 2
-  local -a runner=(env -i PATH="$PATH" TMPDIR="$TMP")
+  local -a runner=(env -i PATH="$TMP/tools" TMPDIR="$TMP")
   if [[ $actions == true ]]; then
@@ -241,3 +247,3 @@ script_run 2 0
 CODE=0
-OUT=$(env -i FAKE_DIR="$FAKE_DIR" PATH="$FAKE_DIR/bin:$PATH" TMPDIR="$TMP" "$WRAPPER" "$TMP/fake-command" 2>&1) || CODE=$?
+OUT=$(env -i FAKE_DIR="$FAKE_DIR" PATH="$FAKE_DIR/bin:$TMP/tools" TMPDIR="$TMP" "$WRAPPER" "$TMP/fake-command" 2>&1) || CODE=$?
 expect "default delay: exits 0" exit_code_is 0
@@ -262,3 +268,3 @@ for caller_lc_all in '<unset>' POSIX; do
   script_run 2 0 stdout 'BUILD SUCCESSFUL in 5s'
-  caller_env=(PATH="$PATH" TMPDIR="$TMP" FAKE_DIR="$FAKE_DIR" RATE_LIMIT_RETRY_DELAY_SECONDS=0)
+  caller_env=(PATH="$TMP/tools" TMPDIR="$TMP" FAKE_DIR="$FAKE_DIR" RATE_LIMIT_RETRY_DELAY_SECONDS=0)
   if [[ $caller_lc_all != '<unset>' ]]; then
--- a/scripts/governance/test-ask-governed-edit.sh
+++ b/scripts/governance/test-ask-governed-edit.sh
@@ -8,2 +8,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 HOOK="$SCRIPT_DIR/ask-governed-edit.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 BASH_BIN=$(command -v bash)
@@ -68,2 +70,8 @@ ln -s "$REPO/docs/.editorconfig" "$AGENT/sub/.editorconfig"
 
+# The tools that the hook runs, and the same without jq.
+TOOLS="$TMP/tools"
+NO_JQ="$TMP/no-jq"
+link_tools "$NO_JQ" cat git tr readlink dirname
+link_tools "$TOOLS" cat git tr readlink dirname jq
+
 # edit_input <tool> <path> [cwd]: the PreToolUse input for a file tool call.
@@ -116,3 +124,3 @@ run_case() {
   local output code=0
-  output=$(env -i PATH="$PATH" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
+  output=$(env -i PATH="$TOOLS" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
     CLAUDE_PROJECT_DIR="$REPO" "$@" "$BASH_BIN" "$HOOK" <<<"$input" 2>/dev/null) || code=$?
@@ -275,8 +283,3 @@ rm -f "$LOOP"
 
-# A PATH with the commands the hook needs, without jq: the hook still answers, with the static reason.
-NO_JQ="$TMP/no-jq"
-mkdir -p "$NO_JQ"
-for tool in cat git tr readlink dirname; do
-  ln -s "$(command -v "$tool")" "$NO_JQ/$tool"
-done
+# On a PATH without jq the hook still answers, with the static reason.
 run_case "without jq the hook asks with the static reason" ask 'could not finish its check' \
@@ -288,3 +291,3 @@ mkdir -p "$LONELY"
 cp "$HOOK" "$LONELY/"
-lonely_output=$(env -i PATH="$PATH" CLAUDE_PROJECT_DIR="$REPO" "$BASH_BIN" "$LONELY/ask-governed-edit.sh" \
+lonely_output=$(env -i PATH="$TOOLS" CLAUDE_PROJECT_DIR="$REPO" "$BASH_BIN" "$LONELY/ask-governed-edit.sh" \
   <<<"$(edit_input Edit "$REPO/docs/readme.md")" 2>/dev/null) && lonely_code=0 || lonely_code=$?
@@ -297,3 +300,3 @@ cp "$HOOK" "$SCRIPT_DIR/hook-protocol.sh" "$SCRIPT_DIR/governed-paths.sh" "$SCRI
   "$SCRIPT_DIR/hook-paths.sh" "$NO_ROOT_LIB/"
-no_root_lib_output=$(env -i PATH="$PATH" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
+no_root_lib_output=$(env -i PATH="$TOOLS" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
   CLAUDE_PROJECT_DIR="$REPO" "$BASH_BIN" "$NO_ROOT_LIB/ask-governed-edit.sh" \
@@ -310,3 +313,3 @@ cp "$SCRIPT_DIR/../lib/main-checkout.sh" "$TMP/undecided/lib/"
 awk '{ print } /^install_fail_closed$/ { print "exit 3" }' "$HOOK" >"$UNDECIDED" 2>/dev/null || : >"$UNDECIDED"
-undecided_output=$(env -i PATH="$PATH" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
+undecided_output=$(env -i PATH="$TOOLS" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
   CLAUDE_PROJECT_DIR="$REPO" "$BASH_BIN" "$UNDECIDED" \
--- a/scripts/governance/test-ask-governed-merge.sh
+++ b/scripts/governance/test-ask-governed-merge.sh
@@ -9,2 +9,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 HOOK="$SCRIPT_DIR/ask-governed-merge.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 BASH_BIN=$(command -v bash)
@@ -96,2 +98,8 @@ echo '{"worktrees": [' >"$TMP/malformed-manifest.json"
 
+# The tools that the hook runs, and the same without jq.
+TOOLS="$TMP/tools"
+NO_JQ="$TMP/no-jq"
+link_tools "$NO_JQ" cat git tr dirname sed
+link_tools "$TOOLS" awk cat git tr dirname sed jq
+
 # bash_input <command> [cwd]: the PreToolUse input for a Bash call.
@@ -136,3 +144,3 @@ run_raw() {
   local output code=0
-  output=$(env -i PATH="$PATH" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
+  output=$(env -i PATH="$TOOLS" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
     CLAUDE_PROJECT_DIR="$REPO" "$@" "$BASH_BIN" "$HOOK" <<<"$input" 2>/dev/null) || code=$?
@@ -474,7 +482,2 @@ fi
 
-NO_JQ="$TMP/no-jq"
-mkdir -p "$NO_JQ"
-for tool in cat git tr dirname sed; do
-  ln -s "$(command -v "$tool")" "$NO_JQ/$tool"
-done
 run_raw "without jq a merge command asks with the static reason" ask 'could not finish its check' \
@@ -486,3 +489,3 @@ mkdir -p "$LONELY"
 cp "$HOOK" "$LONELY/"
-lonely_output=$(env -i PATH="$PATH" CLAUDE_PROJECT_DIR="$REPO" "$BASH_BIN" "$LONELY/ask-governed-merge.sh" \
+lonely_output=$(env -i PATH="$TOOLS" CLAUDE_PROJECT_DIR="$REPO" "$BASH_BIN" "$LONELY/ask-governed-merge.sh" \
   <<<"$(bash_input 'git merge governed')" 2>/dev/null) && lonely_code=0 || lonely_code=$?
@@ -490,3 +493,3 @@ check "a hook without its shared scripts asks on a merge" ask 'could not read it
   "$lonely_code" "$lonely_output"
-lonely_output=$(env -i PATH="$PATH" CLAUDE_PROJECT_DIR="$REPO" "$BASH_BIN" "$LONELY/ask-governed-merge.sh" \
+lonely_output=$(env -i PATH="$TOOLS" CLAUDE_PROJECT_DIR="$REPO" "$BASH_BIN" "$LONELY/ask-governed-merge.sh" \
   <<<"$(bash_input 'ls -la')" 2>/dev/null) && lonely_code=0 || lonely_code=$?
@@ -500,3 +503,3 @@ cp "$SCRIPT_DIR/hook-protocol.sh" "$SCRIPT_DIR/governed-paths.sh" "$SCRIPT_DIR/g
 awk '{ print } /^install_fail_closed$/ { print "exit 3" }' "$HOOK" >"$UNDECIDED" 2>/dev/null || : >"$UNDECIDED"
-undecided_output=$(env -i PATH="$PATH" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
+undecided_output=$(env -i PATH="$TOOLS" HOME="$TMP" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
   CLAUDE_PROJECT_DIR="$REPO" "$BASH_BIN" "$UNDECIDED" \
--- a/scripts/governance/test-check-branch-name.sh
+++ b/scripts/governance/test-check-branch-name.sh
@@ -8,2 +8,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 CHECK="$SCRIPT_DIR/check-branch-name.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 
@@ -19,4 +21,3 @@ failed=0
 TOOLS="$TMP/tools"
-mkdir "$TOOLS"
-ln -s "$(command -v bash)" "$TOOLS/bash"
+link_tools "$TOOLS" bash
 BASE_ENV=(PATH="$TOOLS")
--- a/scripts/governance/test-check-pr-title.sh
+++ b/scripts/governance/test-check-pr-title.sh
@@ -9,2 +9,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 CHECK="$SCRIPT_DIR/check-pr-title.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 
@@ -20,4 +22,3 @@ failed=0
 TOOLS="$TMP/tools"
-mkdir "$TOOLS"
-ln -s "$(command -v bash)" "$TOOLS/bash"
+link_tools "$TOOLS" bash
 BASE_ENV=(PATH="$TOOLS")
--- a/scripts/governance/test-check-governed-files.sh
+++ b/scripts/governance/test-check-governed-files.sh
@@ -8,2 +8,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 CHECK="$SCRIPT_DIR/check-governed-files.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 GOVERNED="$SCRIPT_DIR/../../governance/governed-paths.txt"
@@ -16,2 +18,6 @@ failed=0
 
+# The tools that the script and the fake jq run.
+TOOLS="$TMP/tools"
+link_tools "$TOOLS" bash dirname jq ls mktemp rm sed sort tr
+
 # Defaults for a pull request from a human; a case overrides any of them by naming the variable again.
@@ -28,3 +34,3 @@ run_case() {
   local output code=0
-  output=$(env -i PATH="$PATH" GOVERNED_PATHS_FILE="$GOVERNED" "${DEFAULT_ENV[@]}" "$@" \
+  output=$(env -i PATH="$TOOLS" GOVERNED_PATHS_FILE="$GOVERNED" "${DEFAULT_ENV[@]}" "$@" \
     bash "$CHECK" 2>&1) || code=$?
@@ -713,3 +719,3 @@ run_tmpdir_case() {
   local output code=0 leftover during
-  output=$(env -i PATH="$PATH" GOVERNED_PATHS_FILE="$GOVERNED" "${DEFAULT_ENV[@]}" \
+  output=$(env -i PATH="$TOOLS" GOVERNED_PATHS_FILE="$GOVERNED" "${DEFAULT_ENV[@]}" \
     TMPDIR="$tmpdir" FAKE_JQ_LOG="$log" "$@" bash "$CHECK" 2>&1) || code=$?
@@ -735,3 +741,3 @@ run_case "R7 a jq that exits non-zero after writing every record fails on its st
   "jq exited with status 3" \
-  PATH="$fake_dir:$PATH" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=exit-after-output \
+  PATH="$fake_dir:$TOOLS" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=exit-after-output \
   PR_FILES_JSON="$docs_only" PR_LABELS_JSON="$LABEL_NONE"
@@ -748,6 +754,6 @@ run_case "R8 a jq that exits 0 one record short fails on the completeness check
   "1 of 2 entries were evaluated" \
-  PATH="$fake_dir:$PATH" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=drop-entries \
+  PATH="$fake_dir:$TOOLS" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=drop-entries \
   PR_FILES_JSON="$two_entries" PR_LABELS_JSON="$LABEL_NONE"
 run_case "R9 a torn record fails the completeness check" 1 "0 of 1 entries were evaluated" \
-  PATH="$fake_dir:$PATH" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=torn-record \
+  PATH="$fake_dir:$TOOLS" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=torn-record \
   PR_FILES_JSON="$docs_only" PR_LABELS_JSON="$LABEL_NONE"
@@ -756,3 +762,3 @@ run_tmpdir_case "R10 no records file is left behind when the gate fails" 1 \
   "jq exited with status 3" "$TMP/r10-tmp" "$TMP/r10.log" \
-  PATH="$fake_dir:$PATH" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=exit-after-output \
+  PATH="$fake_dir:$TOOLS" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=exit-after-output \
   PR_FILES_JSON="$docs_only" PR_LABELS_JSON="$LABEL_NONE"
@@ -760,3 +766,3 @@ run_tmpdir_case "R11 no records file is left behind when the gate passes" 0 \
   "no governed file is touched" "$TMP/r11-tmp" "$TMP/r11.log" \
-  PATH="$fake_dir:$PATH" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=pass \
+  PATH="$fake_dir:$TOOLS" FAKE_JQ_REAL="$REAL_JQ" FAKE_JQ_MODE=pass \
   PR_FILES_JSON="$docs_only" PR_LABELS_JSON="$LABEL_NONE"
@@ -794,3 +800,3 @@ run_order_case() {
   local output code=0
-  output=$(env -i PATH="$PATH" GOVERNED_PATHS_FILE="$GOVERNED" "${DEFAULT_ENV[@]}" "$@" \
+  output=$(env -i PATH="$TOOLS" GOVERNED_PATHS_FILE="$GOVERNED" "${DEFAULT_ENV[@]}" "$@" \
     bash "$CHECK" 2>&1) || code=$?
--- a/scripts/governance/test-deny-claude-md-managed-edit.sh
+++ b/scripts/governance/test-deny-claude-md-managed-edit.sh
@@ -13,2 +13,4 @@ HOOK="$SCRIPT_DIR/deny-claude-md-managed-edit.sh"
 SETTINGS="$ROOT/.claude/settings.json"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 BASH_BIN=$(command -v bash)
@@ -162,2 +164,10 @@ check() {
 
+# The tools that the hook runs, and the same without jq or without tr.
+TOOLS="$TMP/tools"
+NO_JQ="$TMP/no-jq"
+NO_TR="$TMP/no-tr"
+link_tools "$TOOLS" awk cat cmp env jq mkdir mktemp readlink rm sort tr
+link_tools "$NO_JQ" cat readlink tr
+link_tools "$NO_TR" cat jq readlink
+
 # run_case <name> <deny|ask|none> <reason regex> <input JSON> [VAR=value ...]: starts the hook with an explicit allowlist
@@ -168,3 +178,3 @@ run_case() {
   local output code=0
-  output=$(env -i PATH="$PATH" HOME="$TMP/home" TMPDIR="$TMP/tmp" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
+  output=$(env -i PATH="$TOOLS" HOME="$TMP/home" TMPDIR="$TMP/tmp" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null \
     "$@" "$BASH_BIN" "$HOOK" <<<"$input" 2>/dev/null) || code=$?
@@ -304,11 +314,2 @@ run_case "a relative file path with a relative cwd asks" ask 'no absolute cwd' \
 # A PATH without jq: the hook still answers, with the fixed text. A PATH without tr: the hook cannot fold the file name.
-NO_JQ="$TMP/no-jq"
-NO_TR="$TMP/no-tr"
-mkdir -p "$NO_JQ" "$NO_TR"
-for tool in cat tr readlink; do
-  ln -s "$(command -v "$tool")" "$NO_JQ/$tool"
-done
-for tool in cat jq readlink; do
-  ln -s "$(command -v "$tool")" "$NO_TR/$tool"
-done
 run_case "without jq the hook asks with the fixed reason" ask 'could not finish its check' \
@@ -323,3 +324,3 @@ cp "$SCRIPT_DIR/hook-protocol.sh" "$SCRIPT_DIR/hook-paths.sh" "$TMP/undecided/"
 awk '{ print } /^install_fail_closed$/ { print "exit 3" }' "$HOOK" >"$UNDECIDED" 2>/dev/null || : >"$UNDECIDED"
-undecided_output=$(env -i PATH="$PATH" HOME="$TMP/home" TMPDIR="$TMP/tmp" "$BASH_BIN" "$UNDECIDED" \
+undecided_output=$(env -i PATH="$TOOLS" HOME="$TMP/home" TMPDIR="$TMP/tmp" "$BASH_BIN" "$UNDECIDED" \
   <<<"$(edit_input "$MAIN" "Hand text first." "x")" 2>/dev/null) && undecided_code=0 || undecided_code=$?
@@ -333,3 +334,3 @@ copy_case() {
   local name=$1 expectation=$2 reason=$3 copy=$4 input=$5 output code=0
-  output=$(env -i PATH="$PATH" HOME="$TMP/home" TMPDIR="$TMP/tmp" "$BASH_BIN" "$copy" <<<"$input" 2>/dev/null) ||
+  output=$(env -i PATH="$TOOLS" HOME="$TMP/home" TMPDIR="$TMP/tmp" "$BASH_BIN" "$copy" <<<"$input" 2>/dev/null) ||
     code=$?
--- a/scripts/governance/test-governed-paths.sh
+++ b/scripts/governance/test-governed-paths.sh
@@ -11,2 +11,4 @@ LIBRARY="$SCRIPT_DIR/governed-paths.sh"
 BASH_BIN=$(command -v bash)
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 
@@ -15,7 +17,3 @@ trap 'rm -rf "$TMP"' EXIT
 TOOLS="$TMP/tools"
-mkdir -p "$TOOLS"
-for tool in sleep tr; do
-  real=$(command -v "$tool")
-  ln -s "$real" "$TOOLS/$tool"
-done
+link_tools "$TOOLS" sleep tr
 
--- a/scripts/governance/test-hook-protocol.sh
+++ b/scripts/governance/test-hook-protocol.sh
@@ -13,2 +13,4 @@ ROOT=$(cd -P -- "$SCRIPT_DIR/../.." && pwd -P)
 BASH_BIN=$(command -v bash)
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 
@@ -22,12 +24,2 @@ failed=0
 
-# link_tools <directory> <tool>...: a PATH directory that holds these tools and nothing else.
-link_tools() {
-  local directory=$1 tool
-  shift
-  mkdir -p "$directory"
-  for tool in "$@"; do
-    ln -s "$(command -v "$tool")" "$directory/$tool"
-  done
-}
-
 # The tools of the protocol cases, a PATH without jq, and the tools of the hooks in the load matrix.
--- a/scripts/governance/test-list-pr-files.sh
+++ b/scripts/governance/test-list-pr-files.sh
@@ -12,2 +12,4 @@ CHECK="$SCRIPT_DIR/check-pr.sh"
 GOVERNED="$SCRIPT_DIR/../../governance/governed-paths.txt"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 
@@ -30,2 +32,6 @@ chmod +x "$TMP/bin/gh"
 
+# The tools that the listing, the gate and the fake run.
+TOOLS="$TMP/tools"
+link_tools "$TOOLS" bash cat dirname jq mktemp mv rm sed sort tr
+
 passed=0
@@ -80,3 +86,3 @@ run_list() {
   CODE=0
-  OUT=$(env -i PATH="$TMP/bin:$PATH" "${assignments[@]}" bash "$LIST" 2>&1) || CODE=$?
+  OUT=$(env -i PATH="$TMP/bin:$TOOLS" "${assignments[@]}" bash "$LIST" 2>&1) || CODE=$?
 }
@@ -89,3 +95,3 @@ run_gate() {
   CODE=0
-  OUT=$(env -i PATH="$PATH" GOVERNED_PATHS_FILE="$GOVERNED" PR_FILES_JSON="$files" \
+  OUT=$(env -i PATH="$TOOLS" GOVERNED_PATHS_FILE="$GOVERNED" PR_FILES_JSON="$files" \
     PR_LABELS_JSON='[]' PR_AUTHOR=maintainer "$@" bash "$CHECK" 2>&1) || CODE=$?
--- a/scripts/lint/harness.sh
+++ b/scripts/lint/harness.sh
@@ -13,2 +13,4 @@ LINT="$SCRIPT_DIR/lint.sh"
 BASH_BIN=$(command -v bash)
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/lib/tool-links.sh"
 
@@ -24,12 +26,4 @@ trap 'rm -rf "$TMP"' EXIT
 SYSBIN="$TMP/sysbin"
-mkdir -p "$SYSBIN"
-for tool in bash env git xargs mktemp cp rm cat sed awk grep sort tr head tail wc dirname basename touch find printf \
-  cksum mkdir ls rg jq diff cut sha256sum shasum; do
-  if command -v "$tool" >/dev/null 2>&1; then ln -s "$(command -v "$tool")" "$SYSBIN/$tool"; fi
-done
-# The loop skips a missing tool silently, and some cases need the real rg and jq.
-if [[ ! -e $SYSBIN/rg || ! -e $SYSBIN/jq ]]; then
-  echo "${0##*/}: rg and jq must be on PATH; run it as mise x -- bash <test script>" >&2
-  exit 1
-fi
+link_tools "$SYSBIN" bash env git xargs mktemp cp rm cat sed awk grep sort tr head tail wc dirname basename touch find \
+  printf cksum mkdir ls chmod rg jq diff cut sha256sum shasum
 
--- a/scripts/test-doctor.sh
+++ b/scripts/test-doctor.sh
@@ -12,2 +12,4 @@ BASH_BIN=$(command -v bash)
 REAL_GIT=$(command -v git)
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/lib/tool-links.sh"
 
@@ -19,7 +21,4 @@ trap 'rm -rf "$TMP"' EXIT
 SYSBIN="$TMP/sysbin"
-mkdir -p "$SYSBIN"
-for tool in bash env awk sed sort grep cat dirname basename jq paste tr head tail find git shasum sha256sum \
-  comm xargs wc uname cmp; do
-  if command -v "$tool" >/dev/null 2>&1; then ln -s "$(command -v "$tool")" "$SYSBIN/$tool"; fi
-done
+link_tools "$SYSBIN" bash env awk sed sort grep cat dirname basename jq paste tr head tail find git shasum sha256sum \
+  comm xargs wc uname cmp
 
--- a/scripts/test-github-settings.sh
+++ b/scripts/test-github-settings.sh
@@ -11,2 +11,4 @@ RULESET="$SCRIPT_DIR/../.github/rulesets/main.json"
 SETTINGS="$SCRIPT_DIR/../.github/repository-settings.json"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/lib/tool-links.sh"
 
@@ -16,3 +18,3 @@ LOG="$TMP/calls.log"
 BODIES="$LOG.bodies"
-mkdir -p "$TMP/bin" "$TMP/tools"
+mkdir -p "$TMP/bin"
 
@@ -20,5 +22,3 @@ mkdir -p "$TMP/bin" "$TMP/tools"
 # and these tools and nothing else (the allowlist of the Build Rules in .claude/CLAUDE.md).
-for tool in bash env jq dirname sed diff tail grep cat; do
-  ln -s "$(command -v "$tool")" "$TMP/tools/$tool"
-done
+link_tools "$TMP/tools" bash env jq dirname sed diff tail grep cat
 
--- a/scripts/test-qodana.sh
+++ b/scripts/test-qodana.sh
@@ -15,2 +15,4 @@ LAUNCHER="$SCRIPT_DIR/qodana.sh"
 SCHEMA=config/json-schemas/claude-code-settings.json
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/lib/tool-links.sh"
 
@@ -75,2 +77,6 @@ ELAPSED=0
 
+# The tools that the launcher and the fake docker run. The launcher refuses to start without a curl, but no case calls
+# the real one: the case that downloads brings a fake.
+link_tools "$TMP/tools" bash cp curl cut dirname find grep head id mkdir mktemp rm sed shasum sleep timeout tr unzip wc
+
 # replace_line <file> <key> <new line>: replaces the line of the key in a file of $PROJECT.
@@ -137,3 +143,3 @@ FAKE
 # run_launcher [VAR=value ...]: runs the launcher on $PROJECT and records its output, exit status and duration. The
-# launcher starts in an environment built from nothing: `env -i` with the PATH that puts the fake docker first, a HOME
+# launcher starts in an environment built from nothing: `env -i` with a PATH of the fakes and the linked tools, a HOME
 # and a TMPDIR inside the test's temporary directory, the work directory and the variables of the case is the whole
@@ -143,3 +149,3 @@ run_launcher() {
   CODE=0
-  OUT=$(env -i PATH="$BIN:$PATH" HOME="$TMP" TMPDIR="$TMP" QODANA_WORK_DIR="$TMP/work$n" "$@" \
+  OUT=$(env -i PATH="$BIN:$TMP/tools" HOME="$TMP" TMPDIR="$TMP" QODANA_WORK_DIR="$TMP/work$n" "$@" \
     bash "$LAUNCHER" "$PROJECT" 2>&1) || CODE=$?
@@ -278,3 +284,3 @@ refused_line() {
 CODE=0
-OUT=$(env -i PATH="$PATH" HOME="$TMP" bash "$LAUNCHER" one two 2>&1) || CODE=$?
+OUT=$(env -i PATH="$TMP/tools" HOME="$TMP" bash "$LAUNCHER" one two 2>&1) || CODE=$?
 assert_code "two arguments" 2
@@ -312,11 +318,9 @@ refused_line qodana.yaml linter "linter: jetbrains/qodana-jvm-community:2000.1"
 image_case present
-mkdir "$TMP/tools"
-for tool in bash cut dirname grep head sed; do
-  ln -s "$(command -v "$tool")" "$TMP/tools/$tool"
-done
-refused "no SHA-256 command" "neither sha256sum nor shasum is on PATH" PATH="$TMP/tools"
-ln -s "$(command -v shasum)" "$TMP/tools/shasum"
+FEW_TOOLS="$TMP/few-tools"
+link_tools "$FEW_TOOLS" bash cut dirname grep head sed
+refused "no SHA-256 command" "neither sha256sum nor shasum is on PATH" PATH="$FEW_TOOLS"
+link_tools "$FEW_TOOLS" shasum
 for tool in docker timeout curl unzip; do
-  refused "no $tool" "qodana: $tool is not on PATH" PATH="$TMP/tools"
-  ln -s "$BIN/docker" "$TMP/tools/$tool"
+  refused "no $tool" "qodana: $tool is not on PATH" PATH="$FEW_TOOLS"
+  ln -s "$BIN/docker" "$FEW_TOOLS/$tool"
 done
--- a/scripts/upstream/test-changed-dependencies.sh
+++ b/scripts/upstream/test-changed-dependencies.sh
@@ -13,2 +13,4 @@ SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
 SCRIPT="$SCRIPT_DIR/changed-dependencies.sh"
+# shellcheck source=/dev/null
+source "$SCRIPT_DIR/../lib/tool-links.sh"
 
@@ -21,6 +23,4 @@ BASELINE="$TMP/baseline"
 TOOLS="$TMP/tools"
-mkdir -p "$TMP/bin" "$TOOLS"
-for tool in bash env awk cat cp grep jq mkdir mktemp rm sed sort; do
-  ln -s "$(command -v "$tool")" "$TOOLS/$tool"
-done
+mkdir -p "$TMP/bin"
+link_tools "$TOOLS" bash env awk cat cp grep jq mkdir mktemp rm sed sort
 cat >"$TMP/bin/git" <<'FAKE'
```

</patch_task_1>

<patch_task_3>

```diff
--- a/.claude/CLAUDE.md
+++ b/.claude/CLAUDE.md
@@ -488,10 +488,10 @@ Rules of the build that every plan and change must follow from the start; each h
 - A shell test starts every repository script it runs (a bash script whose name ends in `.sh` and does not start with
-  `test-`), and every copy of one, with `env -i` and an explicit allowlist: `PATH` with the fakes first and then a
-  directory of links to the real tools that the script and the fakes run, `bash` and `env` included for a fake's
-  shebang; a `HOME` and a `TMPDIR` in its own temporary directory when the script or a tool it runs reads them; the git
-  isolation pair `GIT_CONFIG_NOSYSTEM=1` and `GIT_CONFIG_GLOBAL=/dev/null` when the script runs git; a locale only when a
-  case depends on it, with a comment that names the dependency; the variables of the case; nothing else. It never starts
-  one with an inherited environment or an `env` that only unsets names, because a runner exports `GITHUB_*` variables
-  that a workstation lacks. The `shell-tests-and-isolation` step of `scripts/lint.sh` fails otherwise, in the Lint job
-  and locally.
+  `test-`), and every copy of one, with `env -i` and an explicit allowlist: a `PATH` of the fakes first and then the
+  directory in which `link_tools` of `scripts/lib/tool-links.sh` links the real tools that the test names; a `HOME` and
+  a `TMPDIR` in its own temporary directory when the script or a tool it runs reads them; the git isolation pair
+  `GIT_CONFIG_NOSYSTEM=1` and `GIT_CONFIG_GLOBAL=/dev/null` when the script runs git; a locale only when a case depends
+  on it, with a comment that names the dependency; the variables of the case; nothing else. It never starts one with an
+  inherited environment, the `PATH` of its caller or an `env` that only unsets names, because a runner exports
+  `GITHUB_*` variables that a workstation lacks, and the two have different tools. The `shell-tests-and-isolation` step
+  of `scripts/lint.sh` fails otherwise, in the Lint job and locally.
 
--- a/scripts/lint/shell-tests-and-isolation.sh
+++ b/scripts/lint/shell-tests-and-isolation.sh
@@ -18,8 +18,16 @@
 # to a log. A trap that fires at the first command sees the script path on macOS bash 3.2 as well, which has not set `$0`
-# to the script yet while it reads BASH_ENV. The step fails when a test fails or the log has a line, even when every test
-# passed, and prints one `inherited environment: <test> started <script>` line per pair.
+# to the script yet while it reads BASH_ENV.
 #
-# Limits: the hook sees the scripts that a test starts with bash, not `bash -c` commands, executables without a `.sh`
-# name or the scripts that a script under test starts in turn (a grandchild), and a test that removes BASH_ENV escapes
-# it, which a review has to catch.
+# `env -i` drops the hook, so a test that clears the environment and then hands the caller's PATH back needs a second
+# look. The step starts every test with a directory of its own first on PATH, so a PATH that names this directory comes
+# from the caller. The directory holds one program, an `env` that appends the test and the script to the same log when
+# the PATH it is told to set names the directory, and then becomes the real `env`.
+#
+# The step fails when a test fails or the log has a line, even when every test passed, and prints one line per pair:
+# `inherited environment: <test> started <script>` or `inherited PATH: <test> started <script>`.
+#
+# Limits: neither look sees `bash -c` commands, executables without a `.sh` name or the scripts that a script under test
+# starts in turn (a grandchild). A test escapes the first when it removes BASH_ENV, and the second when it starts `env`
+# by its path or writes the system directories into PATH instead of a directory of links. Nobody does that by accident,
+# so a review has to catch it.
 #
@@ -29,3 +37,3 @@
 # Usage: shell-tests-and-isolation.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
-# Exit codes: 0 every test passes and none inherits its environment, 1 otherwise, 2 usage error.
+# Exit codes: 0 every test passes and none hands on its environment or its PATH, 1 otherwise, 2 usage error.
 set -euo pipefail
@@ -43,3 +51,4 @@ main() {
   hook=$work/bash-env-hook
-  log=$work/inherited-environment.log
+  callers_path=$work/callers-path
+  log=$work/inherited.log
   tests=$work/tests.list
@@ -49,4 +58,30 @@ main() {
   cat >"$hook" <<'HOOK'
-trap 'trap - DEBUG; case ${0##*/} in test-*) ;; *.sh) { printf "%s %s\n" "${LINT_HOOK_TEST-}" "$0" >>"${LINT_HOOK_LOG-/dev/null}"; } 2>/dev/null ;; esac; :' DEBUG
+trap 'trap - DEBUG; case ${0##*/} in test-*) ;; *.sh) { printf "environment %s %s\n" "${LINT_HOOK_TEST-}" "$0" >>"${LINT_HOOK_LOG-/dev/null}"; } 2>/dev/null ;; esac; :' DEBUG
 HOOK
+  # The program is no `env bash` script, because that env would be this one again, and dash starts several times faster
+  # than the bash that is sh on macOS. The last PATH before the script is the one that env sets.
+  real_env=$(type -P env) || exit 1
+  shell=$(type -P dash) || shell=/bin/sh
+  mkdir "$callers_path" || exit 1
+  {
+    printf '#!%s\ncallers_path=%q\nreal_env=%q\n' "$shell" "$callers_path" "$real_env"
+    cat <<'ENV'
+path=
+for argument in "$@"; do
+  case $argument in
+  PATH=*) path=${argument#PATH=} ;;
+  *=*) ;;
+  */test-*.sh | test-*.sh) break ;;
+  *.sh)
+    case :$path: in
+    *":$callers_path:"*) echo "PATH ${LINT_HOOK_TEST-} $argument" >>"${LINT_HOOK_LOG:-/dev/null}" ;;
+    esac
+    break
+    ;;
+  esac
+done
+exec "$real_env" "$@"
+ENV
+  } >"$callers_path/env" || exit 1
+  chmod +x "$callers_path/env" || exit 1
   : >"$log" || exit 1
@@ -64,2 +99,3 @@ HOOK
       RUNNER_TEMP="$work/runner-temp" JAVA_HOME="$work/no-java" \
+      PATH="$callers_path:$PATH" \
       BASH_ENV="$hook" LINT_HOOK_LOG="$log" LINT_HOOK_TEST="$test" bash "$test" </dev/null || failed=1
@@ -68,10 +104,6 @@ HOOK
     failed=1
-    echo "shell-tests-and-isolation: a shell test started a script of the repository with an inherited environment."
+    echo "shell-tests-and-isolation: a shell test handed its environment or its PATH to a script of the repository."
     echo "A test starts every script it runs with env -i and an explicit allowlist (.claude/CLAUDE.md, Build Rules):"
-    while IFS= read -r line; do
-      script=${line#* }
-      case $script in
-      "$ROOT"/*) script=${script#"$ROOT"/} ;;
-      esac
-      printf 'inherited environment: %s started %s\n' "${line%% *}" "$script"
+    while read -r what test script; do
+      printf 'inherited %s: %s started %s\n' "$what" "$test" "${script#"$ROOT"/}"
     done <"$log" | sort -u
--- a/scripts/lint/test-shell-tests-and-isolation.sh
+++ b/scripts/lint/test-shell-tests-and-isolation.sh
@@ -26,4 +26,5 @@ assert_out "a failing shell test: the step fails" '^fail +shell-tests-and-isolat
 # Shell tests: the environment of every repository script a test starts. The step runs each test with the variables of
-# a GitHub Actions runner set to decoys and with a bash startup hook that reports every `*.sh` script (not a `test-*`
-# one) that a test starts with its inherited environment.
+# a GitHub Actions runner set to decoys, with a bash startup hook that reports every `*.sh` script (not a `test-*` one)
+# that a test starts with its inherited environment, and with an `env` that reports every such script that a test starts
+# with the PATH of the caller.
 
@@ -59,4 +60,5 @@ TEST
 
-# The positive fixture: the test starts its script through `env -i` and runs a `bash -c` command and an executable
-# without a `.sh` name with its inherited environment, which the hook must not report. It records the decoys it sees.
+# The positive fixture: the test starts its script through `env -i` with a PATH of its own, and runs a `bash -c` command
+# and an executable without a `.sh` name with its inherited environment, which the step must not report. It records the
+# decoys it sees.
 D=$TMP/hostile-ok
@@ -67,3 +69,3 @@ cat >"$D/repo/scripts/test-isolated.sh" <<'TEST'
 #!/usr/bin/env bash
-out=$(env -i PATH="$PATH" bash scripts/target.sh) && status=0 || status=$?
+out=$(env -i PATH=/nowhere "$(command -v bash)" scripts/target.sh) && status=0 || status=$?
 if [[ $out == target-ran && $status -eq 7 ]]; then
@@ -96,3 +98,3 @@ assert_code "isolated shell test" 0
 assert_out "isolated shell test: the step passes" '^ok +shell-tests-and-isolation'
-assert_no_out "isolated shell test: nothing is reported" '^inherited environment: '
+assert_no_out "isolated shell test: nothing is reported" '^inherited '
 assert_out "isolated shell test: the fixture test passed on its own" '^fixture-pass scripts/test-isolated\.sh$'
@@ -119,3 +121,4 @@ assert_no_out "isolated shell test: the tokens are never printed" 'secret-'
 
-# The negative fixtures: four ways to start a script with the inherited environment. Each fixture test passes on its own.
+# The negative fixtures: four ways to start a script with the inherited environment, and three ways to hand the PATH of
+# the caller on. Each fixture test passes on its own.
 D=$TMP/hostile-bad
@@ -125,4 +128,15 @@ write_target_fixture "$D/repo"
 write_fixture_test "$D/repo" scripts/test-isolated.sh <<'START'
+out=$(env -i PATH="$PATH" PATH=/nowhere "$(command -v bash)" scripts/target.sh) && status=0 || status=$?
+START
+write_fixture_test "$D/repo" scripts/test-path.sh <<'START'
 out=$(env -i PATH="$PATH" bash scripts/target.sh) && status=0 || status=$?
 START
+write_fixture_test "$D/repo" scripts/test-path-after-fakes.sh <<'START'
+base_env=(HOME=/nowhere "PATH=/nowhere:$PATH")
+out=$(env -i "${base_env[@]}" scripts/target.sh one.sh) && status=0 || status=$?
+START
+write_fixture_test "$D/repo" scripts/test-path-renamed.sh <<'START'
+callers=$PATH
+out=$(exec env -i PATH="$callers" "$(command -v bash)" scripts/target.sh) && status=0 || status=$?
+START
 write_fixture_test "$D/repo" scripts/test-inherits.sh <<'START'
@@ -159,5 +173,8 @@ assert_out "inherited environment: a copy in a temporary directory is reported"
   '^inherited environment: scripts/test-copy\.sh started .*/target\.sh$'
-assert_no_out "inherited environment: the isolated fixture is not reported" \
-  '^inherited environment: scripts/test-isolated\.sh'
-assert_eq "inherited environment: every fixture test passed on its own" "$(grep -c '^fixture-pass ' <<<"$OUT")" "5"
+assert_no_out "the isolated fixture is not reported" '^inherited [A-Za-z]+: scripts/test-isolated\.sh'
+assert_eq "inherited PATH: one report line per negative fixture" "$(grep '^inherited PATH: ' <<<"$OUT")" \
+  "inherited PATH: scripts/test-path-after-fakes.sh started scripts/target.sh
+inherited PATH: scripts/test-path-renamed.sh started scripts/target.sh
+inherited PATH: scripts/test-path.sh started scripts/target.sh"
+assert_eq "inherited environment: every fixture test passed on its own" "$(grep -c '^fixture-pass ' <<<"$OUT")" "8"
 assert_no_out "inherited environment: no fixture test failed on its own" '^fixture-fail '
```

</patch_task_3>

<threat_model>
Security: ASVS level 1, blocking threshold high.

## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| A tool call of an agent -> the governance hooks, and a pull request -> the governance gate | Four of the changed tests prove what these scripts refuse |
| A shell test -> the repository script that it starts | What crosses is the environment, and with it the tools that the script finds |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-270101-ikl-01 | Tampering | A test of a hook or of the gate passes for a wrong reason, because its list lacks a tool and the script answers the failure with a refusal | medium | mitigate | The cases check the reason of each answer and not only the refusal, a list without mktemp or mkdir failed 41 cases while planning, and the probe for commands not found was clean |
| T-270101-ikl-02 | Repudiation | The step stays silent about a test that hands its PATH on | medium | mitigate | Three planted tests must be named in Task 3, and the header names every form that escapes |
| T-270101-ikl-03 | Tampering | The `env` of the step changes what a script under test receives | low | mitigate | It becomes the real env with the arguments unchanged, and every test passes through the step with the cases it has alone |
| T-270101-ikl-04 | Information Disclosure | A token of the caller reaches a script or a log through the new code | low | accept | lint.sh drops GH_TOKEN and GITHUB_TOKEN before the step, the log holds names of files only, and the existing cases on tokens stay |
| T-270101-ikl-SC | Tampering | npm/pip/cargo installs | low | accept | The plan installs nothing |
</threat_model>

<verification>
- Every verify command of Task 3 ends with 0 on the last commit.
- The three commits together touch only the files of the front matter, and `git status --short` is empty.
</verification>

<success_criteria>
- Who writes a shell test names the tools of the script in one line, and the lint tells them when they pass their own
  PATH on instead.
- Who changes how links are made, or the fakes of the wait tests, edits one file.
- A reader of a test still sees in the test what its script gets.
</success_criteria>

<output>
Create `.planning/quick/270101-ikl-one-sourced-harness-owns-how-a-shell-tes/270101-ikl-SUMMARY.md` when done. It
gives one line for each new helper, program and field that holds state (ADR-0029, question 5): who nearby already does
the same, and why this is not their job. Start from the list in planning_decisions and correct it where the code
differs.
</output>
