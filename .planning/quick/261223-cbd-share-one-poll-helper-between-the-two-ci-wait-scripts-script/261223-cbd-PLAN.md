---
phase: quick-261223-cbd
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/ci/github-api-poll.sh
  - scripts/ci/test-wait-for-wrapper-validation.sh
  - scripts/ci/wait-for-wrapper-validation.sh
  - scripts/ci/test-wait-for-dependency-snapshots.sh
  - scripts/ci/wait-for-dependency-snapshots.sh
  - .github/workflows/ci.yml
  - .github/workflows/scorecard.yml
  - .planning/todos/pending/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md
  - .planning/todos/completed/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md
files_deleted:
  - .planning/todos/pending/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md
autonomous: true
requirements: [CICD-08]

estimate:
  tokens: 50000
  raw_tokens: 100000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "scripts/ci/github-api-poll.sh is the one place that checks the shared inputs (GITHUB_REPOSITORY, the commit ids, GH_TOKEN, the attempt and interval bounds), calls gh with its standard error reduced to the HTTP status, runs the bounded attempt loop with its attempt line and its wait between attempts, owns the temporary directory and its EXIT trap, and prints a final line with its annotation; every global and function it defines starts with POLL_ or poll_; neither wait script keeps its own copy of any of these (the combined negative gate drops from 31 at the base to 0)"
    - "Both wait scripts source the helper from their own directory and keep only what differs: their name, endpoint, bound, commit variables, decision per answer and final messages; a copy of either script without the helper beside it fails and names scripts/ci/github-api-poll.sh"
    - "Each shell test keeps every line it had at the batch base 7428d255 and gains permanent cases, run in the environment of the Build Rules of .claude/CLAUDE.md, that pin the wait between attempts (two waits of 10 seconds for three attempts without an interval variable, two of the given 7 seconds with one, none after the last attempt) and the whole standard error of every input check, with nothing on standard output"
    - "Each extended test passes with the same count against its base script and against the moved code, under /bin/bash 3.2: 167 passed for the dependency snapshot wait and 131 for the wrapper validation wait, so every decision, message, exit code, wait, input check and output-injection guard behaves as before in CI"
    - "The temporary directory of a run lies in TMPDIR, also on macOS, and is gone when the script exits"
    - "Each shared rule is written once: the header of the helper owns the input, gh-failure, attempt-loop, temporary-directory and annotation contract, and the header of each wait script keeps only its own reason, decision, bound and variables and cites the helper for the rest (ADR-0029 question 2)"
    - "The workflows run the wait scripts exactly as before (same paths, jobs, permissions and env); the comment on the checkout of the dependency-review job and the comment on the contents permission of the wrapper-validation job both say that the job takes the wait script and the helper it sources from the tree"
    - "mise x -- scripts/lint.sh passes on the committed tree, and the todo is in .planning/todos/completed/ with an Outcome"
  artifacts:
    - path: "scripts/ci/github-api-poll.sh"
      provides: "The bounded poll of one GitHub API endpoint that both CI wait scripts source: input checks, gh call, attempt loop, temporary directory, final report"
      contains: "poll_until"
    - path: "scripts/ci/test-wait-for-wrapper-validation.sh"
      provides: "The wrapper wait test, extended by the interval and input-message cases that run in the environment of the Build Rules"
      contains: "run_wait_isolated"
    - path: "scripts/ci/test-wait-for-dependency-snapshots.sh"
      provides: "The dependency snapshot wait test, extended by the interval and input-message cases that run in the environment of the Build Rules"
      contains: "run_wait_isolated"
    - path: "scripts/ci/wait-for-wrapper-validation.sh"
      provides: "The wait for a successful Gradle wrapper validation run of the commit, reduced to its endpoint, bound, decision and messages"
      contains: "readonly WORKFLOW_FILE=gradle-wrapper-validation.yml"
    - path: "scripts/ci/wait-for-dependency-snapshots.sh"
      provides: "The wait for the dependency snapshots of both compared commits, reduced to its endpoint, bound, answer parser, decision and messages"
      contains: "split_answer"
    - path: ".planning/todos/completed/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome"
  key_links:
    - from: "scripts/ci/wait-for-wrapper-validation.sh"
      to: "scripts/ci/github-api-poll.sh"
      via: "source by the path of the script's own directory; poll_configure, poll_until with the decision function, poll_report"
      pattern: "github-api-poll\\.sh"
    - from: "scripts/ci/wait-for-dependency-snapshots.sh"
      to: "scripts/ci/github-api-poll.sh"
      via: "source by the path of the script's own directory; poll_configure, poll_until with the decision function, poll_report"
      pattern: "github-api-poll\\.sh"
    - from: "scripts/ci/test-wait-for-wrapper-validation.sh"
      to: "scripts/ci/wait-for-wrapper-validation.sh"
      via: "WAIT, the path of the real script next to the test, run by run_wait and run_wait_isolated"
      pattern: "wait-for-wrapper-validation\\.sh"
    - from: "scripts/ci/test-wait-for-dependency-snapshots.sh"
      to: "scripts/ci/wait-for-dependency-snapshots.sh"
      via: "WAIT, the path of the real script next to the test, run by run_wait and run_wait_isolated"
      pattern: "wait-for-dependency-snapshots\\.sh"
    - from: ".github/workflows/scorecard.yml"
      to: "scripts/ci/wait-for-wrapper-validation.sh"
      via: "run step of job wrapper-validation, unchanged and guarded by the wiring cases of its shell test"
      pattern: "run: scripts/ci/wait-for-wrapper-validation.sh"
    - from: ".github/workflows/ci.yml"
      to: "scripts/ci/wait-for-dependency-snapshots.sh"
      via: "run step of job dependency-review, unchanged and guarded by the wiring cases of its shell test"
      pattern: "run: scripts/ci/wait-for-dependency-snapshots.sh"
---

<objective>
Share one poll helper between the two CI wait scripts. Today `scripts/ci/wait-for-dependency-snapshots.sh` and
`scripts/ci/wait-for-wrapper-validation.sh` each hold the same input checks, the same reduction of gh's standard error to
an HTTP status, the same annotation printer, the same temporary files with their EXIT trap and the same bounded attempt
loop; only names differ. That breaks question 2 of ADR-0029 (audit T-53, todo
`.planning/todos/pending/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md`).

End state: a new sourced file `scripts/ci/github-api-poll.sh` owns the shared helpers and the poll skeleton; both wait
scripts source it and keep only what differs (their name, endpoint, bound, commit variables, decision per answer and
final messages). Behaviour in CI stays identical, which the two shell tests prove. The old cases left two things open:
every case sets the interval to 0, so no case sees the wait between attempts, and the invalid-input rows check only the
variable name, not the message. So each test first gains permanent cases that pin both and passes against its base
script; then the same test passes against the moved code with the same count. Every line a test had at the base stays
as it was. `mise x -- scripts/lint.sh` passes.

Owners of the rules this item touches: ADR-0029 owns the cohesion questions; the header of `scripts/ci/github-api-poll.sh`
becomes the owner of the shared poll contract (input checks, gh failure handling, attempt line, wait, temporary
directory, annotation); the header of each wait script stays the owner of its own reason, decision per poll, bound and
variables; ADR-0045 keeps owning the dependency review and is cited, not changed; the Build Rules of `.claude/CLAUDE.md`
own the shell-test isolation rule, which the added cases follow; the header of each test owns what the test covers.

Purpose: one owner per piece of poll logic, so a fix of the gh failure handling or of the injection guard lands once.
Output: the helper, the two reduced wait scripts, the two extended shell tests, corrected comments in
`.github/workflows/ci.yml` and `.github/workflows/scorecard.yml`, the closed todo.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md
@scripts/ci/wait-for-wrapper-validation.sh
@scripts/ci/wait-for-dependency-snapshots.sh
@scripts/ci/test-wait-for-wrapper-validation.sh
@scripts/ci/test-wait-for-dependency-snapshots.sh
@scripts/lib/claude-files.sh

Facts the planner checked on the base 7428d25539c626ef68a1493568d949156850f1dc (the batch base), so the executor does
not have to rediscover them:

- Both workflows check out the whole repository before they run the scripts (`.github/workflows/scorecard.yml:49-56`,
  `.github/workflows/ci.yml:666-680`), so a sibling file in `scripts/ci/` is present at run time. The env of both steps
  stays as it is.
- The precedent for a sourced shell file is `scripts/lib/claude-files.sh`: no shebang, first line the SPDX tag, second
  line `# shellcheck shell=bash`, file mode 100644, loaded by its callers with a `# shellcheck source=/dev/null` line
  above the `source` of an absolute path built from the caller's own directory.
- shellcheck 0.12.0 (the version the Lint job uses through mise) checks each file alone. Measured on 2026-12-23: a
  caller that reads an upper-case variable assigned only in a sourced file gets no finding, a caller that reads a
  lower-case one gets SC2154, and a file that assigns a variable that only another file reads gets SC2034. So every
  global the helper shares with its callers is upper case and is also read inside the helper.
- macOS `mktemp` without a template ignores TMPDIR (measured on 2026-12-23, and `scripts/lint.sh:80` says the same);
  GNU `mktemp -d` on a runner uses TMPDIR or `/tmp`. A template of the form `"${TMPDIR:-/tmp}/<name>.XXXXXX"` behaves
  the same as today on a runner and honours TMPDIR on macOS.
- `/bin/bash` 3.2 is first on PATH in the main checkout and under `mise x --`; the tests start the scripts through
  their `#!/usr/bin/env bash` shebang with the caller's PATH, so the scripts run under bash 3.2 there. Indirect
  expansion with a default taken from another variable works in bash 3.2. A missing file under `source` with
  `set -euo pipefail` ends a bash 3.2 script with status 1 and a message that names the file.
- Base test counts with `mise x -- /bin/bash`: 142 passed, 0 failed (dependency snapshots); 109 passed, 0 failed
  (wrapper validation).
- The planner prototyped the added cases of Tasks 1 and 2, as specified below, in a scratch copy on 2026-12-23. Against
  the base scripts the extended wrapper test printed `131 passed, 0 failed` and the extended dependency test
  `167 passed, 0 failed` (109 + 22 and 142 + 25 checks), and the diff against the base held added lines only. Planted
  faults in a base script each turned at least one added case red: a wait after the last attempt, a default interval
  of 0, a fixed `sleep 10` that ignores the interval variable, an input message printed on standard output, and a
  changed message text.
- In an agent's shell, `command -v rm` finds a guard that Claude Code puts first on PATH and that runs the next rm on
  PATH. Linked into a directory that is the whole PATH of a case, it finds no rm, and the script ends with status 127
  from its EXIT trap (measured in the prototype). So the added cases link the system tools as found over `/usr/bin` and
  `/bin` only, and jq as found on the caller's PATH, where mise puts the pinned version. Other tests link tools into
  such a directory too (`scripts/test-doctor.sh:18-24`, `scripts/governance/test-ask-governed-edit.sh:276-281`) and run
  in the Lint job.
- `run_wait` of both tests puts the caller's PATH behind the fake gh, as several older shell tests do. The checker of
  this plan asked to keep every existing case as it is, so `run_wait` stays unchanged and the added cases get their own
  runner in the environment of the Build Rules.
- `git cat-file blob <commit>:<path>` prints a file of a commit byte for byte. The gates name the base commit by its
  literal id, because in zsh a `:s` right after a variable is a substitution modifier.
- No other lane branch changes `.github/workflows/` or `scripts/ci/` (checked on 2026-12-23). Item 261223-cbc of this
  batch also edits `.github/workflows/ci.yml`, in the GSD fetch step of the Lint job, and its precondition needs this
  item's helper, so it runs after this item; this item changes only the comment above the checkout of the
  dependency-review job.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: The wrapper validation wait runs end to end on the new shared poll helper, its test pinning the wait and the input messages first</name>
  <files>scripts/ci/test-wait-for-wrapper-validation.sh, scripts/ci/github-api-poll.sh, scripts/ci/wait-for-wrapper-validation.sh</files>
  <read_first>
    - scripts/ci/wait-for-wrapper-validation.sh (whole file; its header is the model for what moves)
    - scripts/ci/wait-for-dependency-snapshots.sh (whole file, so the helper fits the second caller without a later change)
    - scripts/ci/test-wait-for-wrapper-validation.sh (whole file: the fake gh, the predicates, `run_wait` and its comment, what the cases assert, the `readonly WORKFLOW_FILE=` guard line at :299)
    - .claude/CLAUDE.md, section Build Rules (the environment a shell test starts a repository script in)
    - scripts/test-doctor.sh lines 18-24 (a directory of links to real tools)
    - scripts/lib/claude-files.sh (the form of a sourced file)
    - .planning/codebase/CONVENTIONS.md lines 447-473 (shell script rules: failed reads, temporary paths and the EXIT trap, input validation, bash 3.2)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 291-306 (the four questions)
  </read_first>
  <action>
All three files lie under the governed `scripts/ci/**`: create and edit them with the Write and Edit tools only, never
with a shell write.

1. Pin what the wrapper test leaves open, before any code moves: the checker of this plan asked for permanent cases,
   measured on the base script first. Add to `scripts/ci/test-wait-for-wrapper-validation.sh`, between case 13 and the
   closing summary lines, one block of added lines; no line the file has at the base changes or goes. One added
   comment line at the end of the header may say that the last cases run the script in the environment of the Build
   Rules with a fake sleep. The test stays self-contained, as its header says. The block holds, each part with a
   comment in the style of the file:
   - A directory `$TMP/tools` with one link per tool that the script, its helper and the fakes run: awk, bash, cat,
     dirname, env, jq, mktemp and rm. Each system tool is resolved with `command -v` over the PATH `/usr/bin:/bin`
     only, and jq with `command -v` over the caller's PATH; a tool that is not found stops the test with a message on
     standard error and exit 1. The comment says why there are two sources: a stand-in that a shell puts first on PATH
     (the rm guard of the context facts) must never become a link, and jq is the version mise pins.
   - A fake sleep in its own directory `$TMP/fake-sleep`, never in `$TMP/bin`, so the old cases keep the real sleep and
     an environment exactly as before. It has the shebang of the fake gh and appends one line
     `<gh calls so far> <its arguments>` to `$FAKE_DIR/sleep.log`, the count read from `$FAKE_DIR/count` (0 when that
     file is absent).
   - A runner `run_wait_isolated [VAR=value ...]` with a comment in the style of the one of `run_wait`. It starts the
     real script with `env -i` and only these assignments: GITHUB_REPOSITORY=octo/repo, GITHUB_SHA of the test,
     GH_TOKEN=fake-token, FAKE_DIR, a PATH of `$TMP/fake-sleep`, `$TMP/bin` and `$TMP/tools` in that order and nothing
     after them, HOME and TMPDIR set to `$TMP`, then the case's assignments, which win over a default of the same name
     as in `run_wait`. It sets no interval variable, so a case sees the script's own default. It sets OUT to standard
     error alone, keeps standard output in `$FAKE_DIR/stdout` and sets CODE.
   - Three predicates next to it: standard error is exactly a given text; standard output is empty; the sleep log is
     exactly a given text.
   - Case 14, the wait between attempts. With one scripted in-progress answer, which the fake gh repeats,
     `run_wait_isolated WRAPPER_VALIDATION_ATTEMPTS=3` exits 1, calls gh three times, and its sleep log is exactly the
     two lines `1 10` and `2 10`: the default interval, waited after the first and the second attempt and not after
     the last. A second scenario that adds `WRAPPER_VALIDATION_POLL_SECONDS=7` has the sleep log `1 7` and `2 7`, which
     proves that the interval comes from the script's own variable. Four checks.
   - Case 15, one row per input check of the base script, each a bad value and the whole message:
     `GITHUB_REPOSITORY=octo` and `GITHUB_REPOSITORY=octo/..` with `GITHUB_REPOSITORY must be owner/name`; GITHUB_SHA
     cut to 39 characters with `GITHUB_SHA must be a full lowercase 40-character commit id`; an empty GH_TOKEN with
     `GH_TOKEN must be set`; `WRAPPER_VALIDATION_ATTEMPTS=0` with
     `WRAPPER_VALIDATION_ATTEMPTS must be a positive integer`; `WRAPPER_VALIDATION_POLL_SECONDS=x` with
     `WRAPPER_VALIDATION_POLL_SECONDS must be a non-negative integer`. Each row checks exit 2, standard error exactly
     the test's WAIT_PREFIX, a space and the message, and empty standard output. Eighteen checks.
   Run the extended test against the unchanged wrapper script: it prints `131 passed, 0 failed` (109 + 22). Another
   count or a failure stops the task with a report, because the base would then behave otherwise than the planner
   measured. Run shellcheck on the test and commit it alone, with a conventional `test(261223-cbd): ...` message, so
   the history shows the characterization before the move.

2. Create `scripts/ci/github-api-poll.sh` in the form of `scripts/lib/claude-files.sh` (no shebang, SPDX line,
   `# shellcheck shell=bash`, mode 100644). It sets no shell options; its header says the caller starts with
   `set -euo pipefail` and sources the file by the absolute path of its own directory, never by a bare name, which bash
   would look up on PATH. Every global and function it defines starts with `POLL_` or `poll_`, the internal ones too
   (the HTTP-status reader and the cleanup function); the header lists the names a caller may read or call. The
   reason for the prefix, rather than only naming the non-negative integer pattern in the header as one constant
   callers may read: both wait scripts declare read-only globals of their own (ERROR_TITLE, SHAPE_FILTER and more), and
   in one shell a second read-only declaration of a name ends a script under errexit, so one prefix keeps every name
   of the helper apart from every caller's, today's and a later one's, and marks the shared names where a caller
   reads them. On source it only exports the byte-wise locale (moved with its comment from the scripts), declares the
   four input patterns as read-only constants `POLL_REPO_PATTERN`, `POLL_SHA_PATTERN`, `POLL_POSITIVE_PATTERN` and
   `POLL_NUMBER_PATTERN` (the wrapper reads the last one for its counts and run id) and initialises `POLL_NAME`,
   `POLL_ATTEMPTS`, `POLL_SECONDS`, `POLL_WORK` and `POLL_STATE` to empty strings. Write it for bash 3.2.
   Its API, each function with a one-line comment of its contract in the style of the existing scripts:
   - `poll_configure <name> <attempts-variable>=<default> <poll-seconds-variable>=<default> <commit-variable>...` sets
     `POLL_NAME`, reads the two bound variables by indirect expansion with their defaults (an empty value takes the
     default, as `:-` does today), then checks, in today's order, GITHUB_REPOSITORY (owner/name, and a repository name
     that is not `.` or `..`), each named commit variable, GH_TOKEN, the attempts variable and the poll-seconds
     variable. The first bad value prints `<name>: <message>` on standard error and exits 2, with today's message texts
     word for word (`GITHUB_REPOSITORY must be owner/name`, `<VAR> must be a full lowercase 40-character commit id`,
     `GH_TOKEN must be set`, `<VAR> must be a positive integer`, `<VAR> must be a non-negative integer`). A rejected
     value is never printed. The comment that says why the values are checked before any gh call moves here.
   - `poll_until <decide-function> <gh-api-argument>...` registers the EXIT trap of the helper's cleanup function, then
     creates `POLL_WORK` as a private temporary directory with a template under `${TMPDIR:-/tmp}` (the macOS reason of
     `scripts/lint.sh:80`), ending that line with an explicit `|| exit 1`. It sets `POLL_STATE` to `no answer yet` and
     runs at most `POLL_ATTEMPTS` attempts. One attempt calls gh's api subcommand with the given arguments, standard
     output to `$POLL_WORK/answer` and standard error to a second file in `POLL_WORK`. A non-zero gh status sets
     `POLL_STATE` to today's text, `gh exited with status N` plus ` (HTTP NNN)` when the three digits after `(HTTP ` are
     found in gh's standard error (today's awk reader moves here as `poll_http_status`). A zero status calls the
     decide function with the answer path: status 0 makes `poll_until` return 0, any other status keeps waiting with
     the `POLL_STATE` that the function set. After an unfinished attempt it prints
     `<name>: attempt <n> of <attempts>: <state>` on standard output and waits `POLL_SECONDS` unless that was the last
     attempt. It returns 1 when the attempts run out, with `POLL_STATE` holding the last state. Callers call it in a
     condition, where errexit is off, so every status inside is checked explicitly.
   - `poll_report <level> <title> <message>` prints the message line and, only when GITHUB_ACTIONS is `true`, the
     workflow command `::<level> title=<title>::<message>` after it, as the two scripts do today.
   - The cleanup function `poll_cleanup` removes `POLL_WORK` when it is set; the directory holds every temporary file of
     a run, so one removal covers the answer, gh's standard error and any scratch file of a decide function.
   The header owns the shared contract once: what the helper does per attempt, that a failing gh call is one failed
   attempt because the API can fail transiently, that gh's standard error is reduced to the three digits after
   `(HTTP ` so no text of the API or of gh reaches the log, the attempt line, the wait after every attempt but the last,
   the temporary directory and its trap, the annotation only under GITHUB_ACTIONS, the input checks with exit 2 that name the variable and never its value, and
   the contract of a decide function (it receives the answer path, may keep scratch files in `POLL_WORK`, prints its
   own success or warning line and returns 0 to end the wait, or sets `POLL_STATE` and returns 1; it never prints text
   of the answer). The header does not list its callers by path, because a link from an owner back to its users is a
   finding of ADR-0029 question 3.

3. Reduce `scripts/ci/wait-for-wrapper-validation.sh` to what differs. After `set -euo pipefail` it resolves its own
   directory from `BASH_SOURCE` and sources the helper from there (with the `# shellcheck source=/dev/null` line);
   without the guard block of the lint scripts, because bash itself names the missing file and exits 1, and these
   scripts run only in CI and in their tests. It keeps `readonly WORKFLOW_FILE=gradle-wrapper-validation.yml` exactly
   (the test greps that line), its two titles, its summary and shape filters, and a decide function `decide_runs` that
   holds today's answer reading and decision with locals instead of globals: shape or summary unusable sets
   `unusable answer`; a success prints today's success line and returns 0; every run completed without success prints
   today's warning through `poll_report warning` and returns 0; otherwise it sets today's waiting state and returns 1.
   `main` calls `poll_configure wait-for-wrapper-validation WRAPPER_VALIDATION_ATTEMPTS=60 WRAPPER_VALIDATION_POLL_SECONDS=10 GITHUB_SHA`,
   then `poll_until decide_runs` with today's endpoint path as the one argument, returns 0 on success, and otherwise
   prints today's timeout line through `poll_report error` and returns 1. Every line it prints starts with
   `${POLL_NAME}: ` and keeps today's text, so the output is byte for byte what the tests expect. Its own copies of the
   input patterns, the locale export, the temporary-file globals, the trap, the input check, the annotation printer,
   the HTTP-status reader, the gh call, the attempt loop and the wait are gone.
   Its header keeps the reason (Scorecard), what it never does, the decision per poll, the usage, which values its own
   lines carry (the validated commit id, jq counts and a run id that matched `POLL_NUMBER_PATTERN`), its
   variables (GITHUB_SHA, the `actions: read` permission that its GH_TOKEN needs, the two bound variables with their
   defaults) and its exit codes (0 and 1 as today, and 2 for invalid input, which the helper checks); for the shared
   rules it cites `scripts/ci/github-api-poll.sh` instead of restating them. Exit code 1 also covers a helper that bash
   cannot load; say so in one clause.

4. Check the result: run the verify commands below. The test committed in step 1 now runs against the moved code with
   the same count, and the base-run gate proves that the committed test still passes against the base script. If the
   moved code runs a tool that is not in `$TMP/tools`, add it to the list of step 1 and say so in the SUMMARY; that
   changes only an added line. Then commit the helper and the wrapper with a conventional message that names quick task
   261223-cbd, after the checks of the verify-before-commit skill (a changed shell script: shellcheck and its test; no
   Kotlin or Gradle file changes, so no Gradle task and no Qodana).
  </action>
  <verify>
    <automated>out=$(mise x -- /bin/bash scripts/ci/test-wait-for-wrapper-validation.sh) && grep -qx '131 passed, 0 failed' <<<"$out"   # [HEAD=error:1 EXPECT==0 @7428d255]: the extended test passes against the moved code; dropping the poll_report call of the warning path of decide_runs turns the "completed without success" cases red</automated>
    <automated>set -o pipefail; d=''; fail() { [ -z "$d" ] || rm -rf "$d"; printf 'GATE FAILED: %s\n' "$1"; exit 1; }; d=$(mktemp -d "${TMPDIR:-/tmp}/cbd-base.XXXXXX") || fail 'scratch directory'; mkdir -p "$d/scripts/ci" "$d/.github" || fail 'scratch layout'; cp -R .github/workflows "$d/.github/" || fail 'copy the workflows'; cp scripts/ci/test-wait-for-wrapper-validation.sh "$d/scripts/ci/" || fail 'copy the test'; git cat-file blob 7428d25539c626ef68a1493568d949156850f1dc:scripts/ci/wait-for-wrapper-validation.sh >"$d/scripts/ci/wait-for-wrapper-validation.sh" || fail 'base script'; chmod +x "$d/scripts/ci/wait-for-wrapper-validation.sh" || fail 'mode of the base script'; out=$(mise x -- /bin/bash "$d/scripts/ci/test-wait-for-wrapper-validation.sh") || fail 'the test fails against the base script'; grep -qx '131 passed, 0 failed' <<<"$out" || fail 'count against the base script'; rm -rf "$d"   # [HEAD=error:1 EXPECT==0 @7428d255]: the same test passes against the base script</automated>
    <automated>set -o pipefail; fail() { printf 'GATE FAILED: %s\n' "$1"; exit 1; }; diff_out=$(git diff 7428d25539c626ef68a1493568d949156850f1dc -- scripts/ci/test-wait-for-wrapper-validation.sh) || fail 'git diff'; n=$(awk '/^diff --git / { h = 0 } /^@@/ { h = 1; next } h && /^-/ { c++ } h && /^\+/ && /:\$PATH/ { c++ } END { print c + 0 }' <<<"$diff_out") || fail 'count'; echo "$n"; test "$n" = 0 || fail "$n removed, changed or caller-PATH lines"   # [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: change or delete a line the test had at the base, or add a line that puts the caller's PATH behind the fakes]</automated>
    <automated>mise x -- shellcheck scripts/ci/github-api-poll.sh scripts/ci/wait-for-wrapper-validation.sh scripts/ci/test-wait-for-wrapper-validation.sh   # [HEAD=error:2 EXPECT==0 @7428d255]</automated>
    <automated>set -o pipefail; fail() { printf 'GATE FAILED: %s\n' "$1"; exit 1; }; code=$(grep -hv '^[[:space:]]*#' scripts/ci/wait-for-wrapper-validation.sh) || fail 'code lines of the wrapper'; n=$(grep -cE '^(annotate|http_status|cleanup|die_input)\(\)|for \(\(attempt|trap |mktemp|LC_ALL=|_PATTERN=|^[[:space:]]*gh api|^[[:space:]]*sleep ' <<<"$code") || test "$n" = 0 || fail 'count'; echo "$n"; test "$n" = 0 || fail "$n shared pieces left in the wrapper"   # [HEAD=15 EXPECT==0 @7428d255]</automated>
    <automated>set -o pipefail; d=''; fail() { [ -z "$d" ] || rm -rf "$d"; printf 'GATE FAILED: %s\n' "$1"; exit 1; }; d=$(mktemp -d "${TMPDIR:-/tmp}/cbd-lone.XXXXXX") || fail 'scratch directory'; cp scripts/ci/wait-for-wrapper-validation.sh "$d/" || fail 'copy the wrapper'; rc=0; out=$(env -i PATH=/usr/bin:/bin HOME="$d" TMPDIR="$d" /bin/bash "$d/wait-for-wrapper-validation.sh" 2>&1) || rc=$?; test "$rc" != 0 || fail 'a copy without the helper ran'; grep -q 'github-api-poll\.sh' <<<"$out" || fail 'the error does not name the helper'; rm -rf "$d"   # [HEAD=error:1 EXPECT==0 @7428d255]: a copy without the helper beside it fails and names the helper</automated>
    <automated>set -o pipefail; d=''; fail() { [ -z "$d" ] || rm -rf "$d"; printf 'GATE FAILED: %s\n' "$1"; exit 1; }; d=$(mktemp -d "${TMPDIR:-/tmp}/cbd-clean.XXXXXX") || fail 'scratch directory'; mkdir "$d/bin" "$d/tmp" || fail 'scratch layout'; printf '#!/bin/sh\nls -A "$TMPDIR" >"$TMPDIR/../seen"\necho "gh: Server Error (HTTP 502)" >&2\nexit 1\n' >"$d/bin/gh" || fail 'fake gh'; chmod +x "$d/bin/gh" || fail 'mode of the fake gh'; rc=0; out=$(env -i PATH="$d/bin:$PATH" HOME="$d" TMPDIR="$d/tmp" GITHUB_REPOSITORY=octo/repo GITHUB_SHA=0123456789abcdef0123456789abcdef01234567 GH_TOKEN=fake WRAPPER_VALIDATION_ATTEMPTS=1 WRAPPER_VALIDATION_POLL_SECONDS=0 scripts/ci/wait-for-wrapper-validation.sh 2>&1) || rc=$?; test "$rc" = 1 || fail "exit status $rc, expected 1"; seen=$(grep -c '' "$d/seen") || fail 'TMPDIR was empty or unread while gh ran'; test "$seen" = 1 || fail "TMPDIR held $seen entries while gh ran"; left=$(ls -A "$d/tmp") || fail 'list TMPDIR after the run'; test -z "$left" || fail 'TMPDIR is not empty after the run'; grep -q 'attempt 1 of 1: gh exited with status 1 (HTTP 502)' <<<"$out" || fail 'attempt line'; rm -rf "$d"   # [HEAD=error:1 EXPECT==0 @7428d255]: the run's directory lies in TMPDIR while gh runs (macOS mktemp ignored TMPDIR at the base) and is gone after exit</automated>
    <automated>test -f scripts/ci/github-api-poll.sh && test ! -x scripts/ci/github-api-poll.sh   # [HEAD=error:1 EXPECT==0 @7428d255]: the helper exists as a sourced file, mode 100644 like scripts/lib</automated>
  </verify>
  <done>
The wrapper test keeps every base line and gains the interval and input-message cases in the environment of the Build
Rules; it passes 131/0 under /bin/bash 3.2 against the base script (committed first) and against the moved code;
shellcheck is clean on the three files; the helper's names all start with `POLL_` or `poll_`; the wrapper keeps none of
the shared helpers or the loop (gate 15 to 0); a copy without the helper fails and names it; a run's temporary
directory lies in TMPDIR and is removed on exit; the helper's header owns the shared contract and the wrapper's header
cites it; the test commit and the helper-and-wrapper commit exist.
  </done>
</task>

<task type="auto">
  <name>Task 2: The dependency snapshot wait runs on the same helper, its test pinning the wait and the input messages first, and both workflow comments say what the jobs take from the tree</name>
  <files>scripts/ci/test-wait-for-dependency-snapshots.sh, scripts/ci/wait-for-dependency-snapshots.sh, .github/workflows/ci.yml, .github/workflows/scorecard.yml</files>
  <read_first>
    - scripts/ci/github-api-poll.sh (as Task 1 left it: the API and the decide-function contract)
    - scripts/ci/test-wait-for-wrapper-validation.sh (the block that Task 1 added: the links, the fake sleep, `run_wait_isolated`, the predicates and cases 14 and 15)
    - scripts/ci/wait-for-dependency-snapshots.sh (whole file)
    - scripts/ci/test-wait-for-dependency-snapshots.sh (whole file: the helper `answer`, `run_wait`, the exact lines asserted, such as the gh call logged as `api --include <path>`, the attempt and timeout lines, the guard cases over ci.yml)
    - .github/workflows/ci.yml lines 650-694 (the dependency-review job)
    - .github/workflows/scorecard.yml lines 38-56 (the wrapper-validation job)
  </read_first>
  <action>
All four files are governed (`scripts/ci/**`, `.github/**`): edit them with the Edit tool only. Do not change the
helper unless the dependency script needs something the wrapper did not; if it does, keep the wrapper's test green and
say why in the SUMMARY.

1. Pin what the dependency test leaves open, before any code of the dependency script moves, exactly as step 1 of
   Task 1 did for the wrapper test and in the same words: the same added-lines-only block with the links directory,
   the fake sleep, `run_wait_isolated` and the three predicates, appended between case 11 and the closing summary
   lines. Here the runner's valid call has BASE_SHA and HEAD_SHA of the test in place of GITHUB_SHA, and the scripted
   answer of the interval cases is one that keeps the script waiting (the test's `answer` helper with a snapshot
   warning and an empty JSON array, which the fake gh repeats).
   - Case 12, the wait between attempts: `run_wait_isolated DEPENDENCY_SNAPSHOT_ATTEMPTS=3` exits 1, calls gh three
     times and has the sleep log `1 10` and `2 10`; with `DEPENDENCY_SNAPSHOT_POLL_SECONDS=7` added, `1 7` and `2 7`.
     Four checks.
   - Case 13, one row per input check of the base script: `GITHUB_REPOSITORY=octo` and `GITHUB_REPOSITORY=octo/..`
     with `GITHUB_REPOSITORY must be owner/name`; BASE_SHA and HEAD_SHA, each cut to 39 characters, with
     `BASE_SHA must be a full lowercase 40-character commit id` and
     `HEAD_SHA must be a full lowercase 40-character commit id`; an empty GH_TOKEN with `GH_TOKEN must be set`;
     `DEPENDENCY_SNAPSHOT_ATTEMPTS=0` with `DEPENDENCY_SNAPSHOT_ATTEMPTS must be a positive integer`;
     `DEPENDENCY_SNAPSHOT_POLL_SECONDS=x` with `DEPENDENCY_SNAPSHOT_POLL_SECONDS must be a non-negative integer`.
     Each row checks exit 2, standard error exactly the test's WAIT_PREFIX, a space and the message, and empty standard
     output. Twenty-one checks.
   Run the extended test against the unchanged dependency script: it prints `167 passed, 0 failed` (142 + 25). Another
   count or a failure stops the task with a report. Run shellcheck on the test and commit it alone, with a conventional
   `test(261223-cbd): ...` message.

2. Reduce `scripts/ci/wait-for-dependency-snapshots.sh` as Task 1 reduced the wrapper. It sources the helper the same
   way, keeps its error title, its shape filter and `split_answer` unchanged, and gets a decide function
   `decide_snapshots` that receives the answer path, keeps its parsed body in a scratch file inside `POLL_WORK` and
   empties that file before each parse (today's reason: a stale body must never be read), and holds today's decision
   in today's order: an unusable split or verdict sets `unusable answer`, a warning sets
   `GitHub reports a snapshot warning`, a body that is not a JSON array sets `unusable answer`, and otherwise it prints
   today's success line naming both commits and returns 0. `main` calls
   `poll_configure wait-for-dependency-snapshots DEPENDENCY_SNAPSHOT_ATTEMPTS=180 DEPENDENCY_SNAPSHOT_POLL_SECONDS=10 BASE_SHA HEAD_SHA`,
   then `poll_until decide_snapshots` with `--include` and today's compare path as the two arguments, and on running
   out prints today's timeout line, word for word, through `poll_report error` and returns 1. Every printed line starts
   with `${POLL_NAME}: ` and keeps today's text.
   Its header keeps the reason, what it never does, the question asked per poll, the decision per poll with its order
   (step 1 may say that a failing gh call counts as unusable and cite the helper for why), the header-name and blank
   rules, the usage, the values its own lines carry (the two validated commit ids, counts, the HTTP status the helper
   reduces), its variables (BASE_SHA, HEAD_SHA, the `contents: read` permission that its GH_TOKEN needs, the two bound
   variables with their defaults and today's paragraph on why 180 polls 10 seconds apart), the ADR-0045 citation and
   its exit codes; shared rules cite `scripts/ci/github-api-poll.sh` instead of restating them, in the same words the
   wrapper uses for the same citation.

3. Two workflow comments say what a job takes from the tree, and both become incomplete once a wait script sources
   the helper (ADR-0029: every comment stays true). In `.github/workflows/ci.yml`, the comment above the checkout step
   of the `dependency-review` job says the wait script is the only thing taken from the tree; in
   `.github/workflows/scorecard.yml`, the trailing comment of `contents: read` in the permissions of the
   `wrapper-validation` job says the job checks out the wait script. Change only these two comments so each says the
   job takes the wait script and the helper it sources, `scripts/ci/github-api-poll.sh`, from the tree. Each line
   stays within 120 columns. No key, step, permission, `env` or `run:` line changes, and the other workflows stay as
   they are, because their comments stay true.

4. Run the verify commands below, then commit the dependency script and the two workflows with a conventional message
   that names quick task 261223-cbd, after the verify-before-commit checks (shellcheck, both tests, actionlint for the
   workflows).
  </action>
  <verify>
    <automated>out=$(mise x -- /bin/bash scripts/ci/test-wait-for-dependency-snapshots.sh) && grep -qx '167 passed, 0 failed' <<<"$out"   # [HEAD=error:1 EXPECT==0 @7428d255]: the extended test passes against the moved code; skipping the emptying of the scratch body file in decide_snapshots, or printing a header value, turns the stale-body or injection cases red</automated>
    <automated>set -o pipefail; d=''; fail() { [ -z "$d" ] || rm -rf "$d"; printf 'GATE FAILED: %s\n' "$1"; exit 1; }; d=$(mktemp -d "${TMPDIR:-/tmp}/cbd-base.XXXXXX") || fail 'scratch directory'; mkdir -p "$d/scripts/ci" "$d/.github" || fail 'scratch layout'; cp -R .github/workflows "$d/.github/" || fail 'copy the workflows'; cp scripts/ci/test-wait-for-dependency-snapshots.sh "$d/scripts/ci/" || fail 'copy the test'; git cat-file blob 7428d25539c626ef68a1493568d949156850f1dc:scripts/ci/wait-for-dependency-snapshots.sh >"$d/scripts/ci/wait-for-dependency-snapshots.sh" || fail 'base script'; chmod +x "$d/scripts/ci/wait-for-dependency-snapshots.sh" || fail 'mode of the base script'; out=$(mise x -- /bin/bash "$d/scripts/ci/test-wait-for-dependency-snapshots.sh") || fail 'the test fails against the base script'; grep -qx '167 passed, 0 failed' <<<"$out" || fail 'count against the base script'; rm -rf "$d"   # [HEAD=error:1 EXPECT==0 @7428d255]: the same test passes against the base script</automated>
    <automated>out=$(mise x -- /bin/bash scripts/ci/test-wait-for-wrapper-validation.sh) && grep -qx '131 passed, 0 failed' <<<"$out"   # [HEAD=error:1 EXPECT==0 @7428d255]: a helper change for the second caller that alters the attempt line or the wait turns the wrapper cases red</automated>
    <automated>set -o pipefail; fail() { printf 'GATE FAILED: %s\n' "$1"; exit 1; }; diff_out=$(git diff 7428d25539c626ef68a1493568d949156850f1dc -- scripts/ci/test-wait-for-wrapper-validation.sh scripts/ci/test-wait-for-dependency-snapshots.sh) || fail 'git diff'; n=$(awk '/^diff --git / { h = 0 } /^@@/ { h = 1; next } h && /^-/ { c++ } h && /^\+/ && /:\$PATH/ { c++ } END { print c + 0 }' <<<"$diff_out") || fail 'count'; echo "$n"; test "$n" = 0 || fail "$n removed, changed or caller-PATH lines"   # [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: change or delete a line either test had at the base, or add a line that puts the caller's PATH behind the fakes]</automated>
    <automated>mise x -- shellcheck scripts/ci/github-api-poll.sh scripts/ci/wait-for-dependency-snapshots.sh scripts/ci/wait-for-wrapper-validation.sh scripts/ci/test-wait-for-dependency-snapshots.sh scripts/ci/test-wait-for-wrapper-validation.sh   # [HEAD=error:2 EXPECT==0 @7428d255]</automated>
    <automated>set -o pipefail; fail() { printf 'GATE FAILED: %s\n' "$1"; exit 1; }; code=$(grep -hv '^[[:space:]]*#' scripts/ci/wait-for-dependency-snapshots.sh scripts/ci/wait-for-wrapper-validation.sh) || fail 'code lines of the wait scripts'; n=$(grep -cE '^(annotate|http_status|cleanup|die_input)\(\)|for \(\(attempt|trap |mktemp|LC_ALL=|_PATTERN=|^[[:space:]]*gh api|^[[:space:]]*sleep ' <<<"$code") || test "$n" = 0 || fail 'count'; echo "$n"; test "$n" = 0 || fail "$n shared pieces left in the wait scripts"   # [HEAD=31 EXPECT==0 @7428d255]</automated>
    <automated>set -o pipefail; d=''; fail() { [ -z "$d" ] || rm -rf "$d"; printf 'GATE FAILED: %s\n' "$1"; exit 1; }; d=$(mktemp -d "${TMPDIR:-/tmp}/cbd-lone.XXXXXX") || fail 'scratch directory'; cp scripts/ci/wait-for-dependency-snapshots.sh scripts/ci/wait-for-wrapper-validation.sh "$d/" || fail 'copy the wait scripts'; for s in wait-for-dependency-snapshots.sh wait-for-wrapper-validation.sh; do rc=0; out=$(env -i PATH=/usr/bin:/bin HOME="$d" TMPDIR="$d" /bin/bash "$d/$s" 2>&1) || rc=$?; test "$rc" != 0 || fail "a copy of $s without the helper ran"; grep -q 'github-api-poll\.sh' <<<"$out" || fail "the error of $s does not name the helper"; done; rm -rf "$d"   # [HEAD=error:1 EXPECT==0 @7428d255]</automated>
    <automated>mise x -- actionlint .github/workflows/ci.yml .github/workflows/scorecard.yml   # [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: a comment edit that breaks the YAML block of the dependency-review or wrapper-validation job]</automated>
    <automated>grep -q 'github-api-poll\.sh' .github/workflows/ci.yml && grep -q 'github-api-poll\.sh' .github/workflows/scorecard.yml   # [HEAD=error:1 EXPECT==0 @7428d255]: both workflow comments name the helper</automated>
    <automated>set -o pipefail; fail() { printf 'GATE FAILED: %s\n' "$1"; exit 1; }; for f in .github/workflows/ci.yml .github/workflows/scorecard.yml; do base=$(git cat-file blob "7428d25539c626ef68a1493568d949156850f1dc:$f") || fail "base copy of $f"; base=$(sed -E -e '/^[[:space:]]*#/d' -e 's/^([[:space:]]*contents: read) #.*$/\1/' <<<"$base") || fail "strip the comments of the base $f"; now=$(sed -E -e '/^[[:space:]]*#/d' -e 's/^([[:space:]]*contents: read) #.*$/\1/' "$f") || fail "strip the comments of $f"; test "$base" = "$now" || fail "$f changed beyond comment text"; done   # [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: delete, add or change a permission line, or change a key, step, env or run line, of either workflow]: with full-line comments and the trailing comment of a contents: read line stripped, both workflows equal the base</automated>
  </verify>
  <done>
The dependency test keeps every base line and gains the interval and input-message cases; it passes 167/0 against the
base script (committed first) and against the moved code, and the wrapper test still passes 131/0; no wait script keeps
a shared helper or the loop (gate 31 to 0); both lone copies fail and name the helper; shellcheck and actionlint are
clean; ci.yml and scorecard.yml differ from the base in comment text only, and both comments name the helper; the test
commit and the script-and-workflows commit exist.
  </done>
</task>

<task type="auto">
  <name>Task 3: Close the todo and prove the committed tree</name>
  <files>.planning/todos/pending/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md, .planning/todos/completed/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md</files>
  <read_first>
    - .planning/todos/completed/2026-12-20-reduce-scripts-lint-sh-to-a-launcher-of-separate-check-scrip.md (from its `## Outcome` heading to the end: the form of an Outcome)
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md lines 291-306
  </read_first>
  <action>
1. Ask the four questions of ADR-0029 about each of the three scripts and the two tests as a whole artifact, not only
   about the diff. A "no" inside these five files is fixed here (governed files: Edit tool only) without changing a
   line a test had at the base, followed by both tests, both base-run gates of Tasks 1 and 2 and shellcheck again and
   a commit. Then search the tracked tree outside the files of this plan for text that restates
   a rule that moved into the helper (for example `git grep -n -e 'wait-for-wrapper-validation' -e 'wait-for-dependency-snapshots' -e 'HTTP ' -- ':!scripts/ci' ':!.planning'`
   and read each hit); list every such place in the SUMMARY with file and line, as the quick-batch rule of the
   orchestrate-gsd skill asks. On the base the known citations (`docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md`
   near line 152, `.github/workflows/scorecard.yml:11`, `.github/workflows/gradle-wrapper-validation.yml:21-24`,
   `docs/tooling.md:970`) point at a wait script for its decision, which stays in that script, so they stay true.
2. Move the todo with `git mv` from `.planning/todos/pending/` to `.planning/todos/completed/` (one git command per
   call) and append an `## Outcome` section in the form of the read Outcome: done in quick task 261223-cbd (2026-12-23)
   of batch 261223-cbb on the branch `gsd/phase-4-script-cohesion`; `scripts/ci/github-api-poll.sh` owns the input
   checks, the gh call with its HTTP-status reduction, the attempt loop, the temporary directory and the annotation;
   the two wait scripts keep their endpoint, bound, decision and messages; their shell tests kept every base line,
   gained cases that pin the wait between attempts and the whole message of every input check, and passed with the
   same counts (131 and 167) against the base scripts and the moved code; the plan and summary are in `.planning/quick/261223-cbd-share-one-poll-helper-between-the-two-ci-wait-scripts-script/`.
   Leave `.planning/STATE.md` and the work plan note alone: the batch workflow records the task and the orchestrator
   marks the unit. Commit.
3. On the clean committed tree run `mise x -- scripts/lint.sh` as the last check before the SUMMARY. Exit 0 is the
   verdict; locally zizmor may run partial without a token and compose may be skipped without docker, which the
   summary of lint.sh names and which are not failures.
  </action>
  <verify>
    <automated>test -f .planning/todos/completed/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md && test ! -e .planning/todos/pending/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md && grep -qx '## Outcome' .planning/todos/completed/2026-12-20-share-one-poll-helper-between-the-two-ci-wait-scripts.md   # [HEAD=error:1 EXPECT==0 @7428d255]</automated>
    <automated>git diff --quiet HEAD --   # [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: an uncommitted edit of a tracked file]: the tree that lint.sh reads is the committed one</automated>
    <automated>mise x -- scripts/lint.sh   # [HEAD=0 EXPECT==0 @7428d255 GUARD MUTATION: a shellcheck or editorconfig finding in the helper, or a test started without env -i, fails the run]</automated>
  </verify>
  <done>
The three scripts answer yes to the four ADR-0029 questions; places outside the plan's files that restate a moved rule
are listed in the SUMMARY (or the SUMMARY says there are none); the todo is closed with an Outcome; `mise x --
scripts/lint.sh` exits 0 on the committed tree.
  </done>
</task>

</tasks>

<planner_contributions>
Outcomes of the four planner contributions (plan:pre), recorded as the orchestrator asked:

- ai-integration (API coverage, `workflow.api_coverage_gate`): the detector ran on the item text and returned
  `detected: true` on the noun "API" in "GitHub API helpers". Re-reading the scope confirms that the item integrates no
  external API: it moves the existing calls of two GitHub REST endpoints into a shared helper and adds or removes no
  capability. A reasoned declaration is written to `COVERAGE.md` in this directory instead of a matrix.
- assumption-delta (`workflow.assumption_delta`): the scan returned `skipped: true` with `phase_unresolved`, because a
  quick task has no ROADMAP phase section. Not a verdict and not raised.
- schema-gate (`workflow.schema_push_detection`): no file of the scope matches an ORM schema pattern. Skipped.
- security (`workflow.security_enforcement`, ASVS level 1, block on high): the threat model below.
</planner_contributions>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| GitHub API answer and gh's standard error to the job log | Untrusted text that could forge a workflow command if printed |
| Runner environment and pull-request event to the script | Values that reach the API path and the loop bounds |
| Checked-out tree to the code that runs with GH_TOKEN | The wait script and now its sourced helper run with a read token |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-cbd-01 | Spoofing | Job log of the dependency-review and wrapper-validation jobs: API text or gh's standard error printed as a workflow command | medium | mitigate | The helper reduces gh's standard error to three digits and prints no answer text; decide functions print fixed text and validated values only; the injection cases that the tests had at the base (dependency test case 8, wrapper test case 12) pass against the moved code (Tasks 1-2) |
| T-cbd-02 | Tampering | API path and loop bounds built from GITHUB_REPOSITORY, the commit ids and the bound variables | medium | mitigate | `poll_configure` checks every value before any gh call, in today's order and with today's messages, and exits 2; the old invalid-input rows of both tests and the added rows, which compare the whole standard error with the text of the base script, pass against the base and the moved code (Tasks 1-2) |
| T-cbd-03 | Elevation of privilege | Loading the helper: a file of the same name found through PATH or the working directory | medium | mitigate | Each script sources the helper by the absolute path of its own directory from `BASH_SOURCE`, never by a bare name; the lone-copy gate proves a script does not find a helper elsewhere (Tasks 1-2) |
| T-cbd-04 | Information disclosure | GH_TOKEN or a rejected input value in the output | low | mitigate | Messages name the variable only; the old "never prints the value" rows pass, and the added rows prove that standard error is exactly the message and standard output is empty; the helper never prints the token (Tasks 1-2) |
| T-cbd-05 | Denial of service | The wait bound: a changed attempt count or interval could cut a submission off, hold a job too long or poll the API without a pause | low | mitigate | Each script passes its own defaults to `poll_configure`: 60 or 180 attempts and 10 seconds. The old cases that run without an attempts variable print `attempt 1 of 60` and `attempt 1 of 180`, which proves the attempt defaults; the added interval cases prove the 10-second default, an interval read from the script's own variable and no wait after the last attempt, against the base and the moved code (Tasks 1-2) |
| T-cbd-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed by this plan; the gate does not apply |
</threat_model>

<verification>
- `mise x -- /bin/bash scripts/ci/test-wait-for-dependency-snapshots.sh` prints `167 passed, 0 failed` and
  `mise x -- /bin/bash scripts/ci/test-wait-for-wrapper-validation.sh` prints `131 passed, 0 failed`, against the moved
  code and, through the base-run gates, against the base scripts; each test differs from the batch base in added lines
  only, none of which puts the caller's PATH behind the fakes.
- The combined negative gate over the two wait scripts is 0 (31 at the base); shellcheck is clean on the three scripts
  and the two tests.
- A copy of either wait script without the helper fails and names `github-api-poll.sh`; a run's temporary directory
  lies in TMPDIR and is gone after exit.
- `.github/workflows/ci.yml` and `.github/workflows/scorecard.yml` differ from the base in comment text only, and both
  comments name the helper; actionlint passes.
- `mise x -- scripts/lint.sh` exits 0 on the committed tree.
</verification>

<success_criteria>
- One owner for each piece of poll logic: `scripts/ci/github-api-poll.sh`; both wait scripts source it and keep only
  what differs.
- Behaviour in CI is unchanged, proven by shell tests that keep every base case, pin the wait between attempts and the
  whole message of every input check, and pass with the same counts against the base scripts and the moved code.
- The todo is closed with an Outcome, and the SUMMARY lists any place outside the plan's files that restates a moved
  rule.
</success_criteria>

<output>
Create `.planning/quick/261223-cbd-share-one-poll-helper-between-the-two-ci-wait-scripts-script/261223-cbd-SUMMARY.md`
when done. Its Verification list follows section 7 of the verify-before-commit skill (each check, the commit it ran on,
its result), and it gives the counts of the two characterization runs (step 1 of Tasks 1 and 2) with the commit each
ran on. Note for the orchestrator that all five scripts lie under the governed `scripts/ci/**` and that
`.github/workflows/ci.yml` and `.github/workflows/scorecard.yml` are governed, ci.yml also a hot file, so the merge back
asks the author and the batch pull request needs the governance label; no Kotlin or Gradle file changed, so no Gradle task and no Qodana run apply. Any Markdown
link quoted in the SUMMARY goes into a code span, because the link-anchors step reads it.
</output>
