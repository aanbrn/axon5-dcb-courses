---
phase: quick-261229-ass
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/lint/locale-assignments.sh
  - scripts/lint/test-locale-assignments.sh
  - scripts/lint.sh
  - scripts/ci/retry-on-rate-limit.sh
  - scripts/governance/test-deny-claude-md-managed-edit.sh
  - scripts/lib/claude-md-sections.sh
  - scripts/lint/renovate-notes.sh
  - scripts/lint/skill-mapping.sh
  - scripts/lint/test-latin-script.sh
  - scripts/lint/test-link-cycles.sh
  - docs/upstream/0038-libintl-setlocale-crash-after-fork.md
  - config/vale/styles/config/vocabularies/Courses/accept.txt
  - .planning/codebase/CONVENTIONS.md
  - .claude/CLAUDE.md
  - docs/tooling.md
  - .planning/todos/completed/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md
files_deleted:
  - .planning/todos/pending/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md
autonomous: true
requirements: [CICD-08, UPS-01, UPS-02]

estimate:
  tokens: 30000
  raw_tokens: 60000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "The step shell-tests-and-isolation of scripts/lint.sh passes with macOS bash 3.2 first on PATH and with Homebrew bash 5.3 first on PATH, both without a locale variable in the environment, with no failed case and no case skipped or removed"
    - "No tracked shell script holds a form that makes bash go back to the default locale: LC_ALL or LANG before a command, declared with local, declare or typeset, unset or set to an empty value"
    - "A script that brings one of these forms back fails the shellcheck step of scripts/lint.sh, which names the file and the line and says what to write instead"
    - "UP-0038 says what crashes, with the smallest input and every form known to trigger it, why it is a defect of libintl and not of bash or of our scripts, who reported it before, and when the check can go; nothing was published"
    - "Whoever writes a shell script reads in the conventions that either bash can be first on PATH and that env sets the locale of one command"
    - "The todo of 2026-12-22 lies in .planning/todos/completed with its outcome"
  artifacts:
    - path: "scripts/lint/locale-assignments.sh"
      provides: "The check that finds these forms in every tracked shell script"
      contains: "UPSTREAM: UP-0038"
    - path: "scripts/lint/test-locale-assignments.sh"
      provides: "The allowed forms, the forms that are found, the exit statuses and the wiring into the shellcheck step"
      contains: "every form is named with its file and line"
    - path: "docs/upstream/0038-libintl-setlocale-crash-after-fork.md"
      provides: "The upstream record of the libintl defect"
      contains: "status: \"reported\""
    - path: ".planning/codebase/CONVENTIONS.md"
      provides: "The convention for writing shell scripts for both bashes"
      contains: "Write for macOS bash 3.2 and for bash 5"
    - path: ".planning/todos/completed/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md"
      provides: "The closed todo"
      contains: "status: completed"
  key_links:
    - from: "scripts/lint.sh"
      to: "scripts/lint/locale-assignments.sh"
      via: "step_shellcheck runs it through run_check after shellcheck"
      pattern: "run_check locale-assignments"
    - from: "scripts/lint/locale-assignments.sh"
      to: "docs/upstream/0038-libintl-setlocale-crash-after-fork.md"
      via: "the marker that checkUpstreamRecords matches with the record"
      pattern: "UPSTREAM: UP-0038"
    - from: "scripts/lint/test-locale-assignments.sh"
      to: "scripts/lint.sh"
      via: "run_lint shellcheck, so the test fails when the step no longer runs the check"
      pattern: "run_lint \"\\$D\" shellcheck"
---

<objective>
The shell tests pass whichever bash comes first on `PATH`, macOS bash 3.2 or Homebrew bash 5.3, and a check keeps out
the form that made them crash and the three other forms that crash in the same way.

Purpose: on 2026-12-22 two cases of `scripts/test-lint.sh` died with `Segmentation fault: 11` under Homebrew bash. The
cause is a defect of `libintl`, which a script triggers with `LC_ALL=C command` in a subshell. The failure is a race, so
without a check it would come back unseen.
Output: ten one-word edits, a check of 68 lines with its test, the upstream record UP-0038, one corrected and one new
convention, and the closed todo.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/todos/pending/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md
@.claude/skills/verify-before-commit/SKILL.md
@.claude/skills/write-codebase-map/SKILL.md
@docs/adr/0013-upstream-records-and-workaround-markers.md
@scripts/lint/harness.sh
@scripts/lint/renovate-notes.sh
</context>

<evidence>
Measured on 2026-12-29 at `47344b45` on macOS 27.2.1 with `/opt/homebrew/bin/bash` 5.3.20 and gettext 1.0.

**The cause.** After `LC_ALL=C command`, bash puts the old locale back. With neither `LC_ALL` nor `LANG` in the
environment it calls `setlocale(LC_ALL, "")`. Homebrew bash takes `setlocale` from `libintl`, which then asks
CoreFoundation for the preferred languages. In a subshell this happens in a forked child, where macOS does not support
CoreFoundation, and the child sometimes crashes. All crash reports of 2026-12-22 show this one path.

| Input, without a locale in the environment                                     | Crashes              |
| ------------------------------------------------------------------------------ | -------------------- |
| `bash -c '(LC_ALL=C true; :)'`, the smallest input                             | 23 of 400            |
| `x=$(LC_ALL=C grep -c a <<<abc)`                                               | 23 of 400            |
| the smallest input with `env LC_ALL=C true`                                    | 0 of 400             |
| `LC_ALL=C true` outside a subshell                                             | 0 of 400             |
| the smallest input with `LANG=C.UTF-8`, or under `/bin/bash` 3.2               | 0 of 400             |
| `(LANG=C true; :)`                                                             | 18 of 400            |
| `f() { local LC_ALL=C; }; (f; :)`                                              | 18 of 400            |
| the same with `declare`, and with `typeset`                                    | 21 and 26 of 400     |
| `(unset LC_ALL; :)`                                                            | 28 of 400            |
| `(export LC_ALL=; :)`, and the same without `export`                           | 31 and 33 of 400     |
| `LANG` with `local`, `unset` and an empty value                                | 24, 27 and 21 of 400 |
| `(export LC_ALL=C; :)`                                                         | 0 of 400             |
| the `local` form outside a subshell, `declare` outside a function              | 0 of 400 each        |
| `LC_CTYPE`, `LC_COLLATE` and `LC_MESSAGES` before a command                    | 0 of 400 each        |
| the `local` and the `unset` form with `LANG=C.UTF-8`, or under `/bin/bash` 3.2 | 0 of 400 each        |
| the C program of R1: `setlocale`, `fork`, `setlocale` in the child             | 45 of 400            |
| the same program without the first `setlocale`, or without `libintl`           | 0 of 400 each        |

So it is a defect of `libintl`, neither of bash nor of a script that relies on undefined behaviour. The isolation rule
makes the tests meet it: `env -i` drops the `LANG` of the terminal.

**The tests of 2026-12-22.** Four runs of `scripts/test-lint.sh` at `abf12bee`, the state of that day, gave 7, 4, 2 and
13 failed cases. The crashes hit the checks claude-md, skill-mapping and renovate-notes, which were functions in a
subshell of `scripts/lint.sh`.

**The tests of today.** The failure does not reproduce any more. Pull request #266 (quick task 261222-n01), merged a few
hours after the todo was written, gave each check a process of its own, so those commands no longer run in a subshell.
The whole step passed under Homebrew bash: 29 test files with a total line, 2552 passed, 0 failed, 545 seconds. The
hazard is still there. An instrumented copy of Homebrew bash, which logs every `setlocale(…, "")` of a forked child, ran
the whole step and named exactly three places: `scripts/lint/test-latin-script.sh:31` and `:138` and
`scripts/lint/test-link-cycles.sh:33`. A crash there is silent, because `grep` has printed its answer before.

**The trial.** The texts below were applied to a scratch clone.

- The new check listed the ten places of task 1 before the edits and none after them, in 0.1 seconds. Its awk program
  gave the same answers with the awk of macOS and with mawk 1.3.4 on Debian. The runner of the Lint job was not tried.
- Its test passed under both bashes, 6 passed and 0 failed. So did `scripts/test-lint.sh`, 166 passed, and the seven
  other tests of the touched scripts.
- The whole step passed with either bash first on `PATH`, without a locale variable: bash 3.2.57 and bash 5.3.20 each
  gave 30 test files, 2558 passed, 0 failed, exit 0. That was before the check learned the three other forms, which
  added no case.
- `checkUpstreamRecords`, `spotlessCheck` and the lint steps shellcheck, editorconfig, reuse, typos, vale, latin-script,
  claude-tracking, skill-mapping, claude-md-citations, link-cycles and link-anchors passed.
</evidence>

<planning_decisions>
**`env LC_ALL=C sort` instead of `LC_ALL=C sort`.** `env` sets the variable for the command alone, bash has no locale to
restore, and nothing else changes. The report on the bash list proposes the same. The options that were weighed:

- A locale in the allowlist of the tests hides the failure: a script that a person starts without `LANG` would still
  crash. The isolation rule also allows a locale only for a case that depends on it.
- `export LC_ALL=C` at the top is right for a script that needs one locale throughout, and many scripts do it. It is
  wrong for `scripts/ci/retry-on-rate-limit.sh`, whose command must see the locale of its caller.
- Pinning `/bin/bash` 3.2 does not remove the cause and does not work on the runner.

**All ten places change, not only the three that run in a subshell today.** Whether a command runs in a subshell depends
on the caller, and pull request #266 showed that it changes with a refactoring. One rule without exceptions can be read
from the text of a script. "Not in a subshell" cannot.

**The check reports all four forms, and only for `LC_ALL` and `LANG`.** Whatever makes bash set the default locale again
crashes as often as the prefix does, so the check names `local`, `declare`, `typeset`, `unset` and the empty value too.
That costs two patterns, and no tracked script uses these forms. The other locale variables are left out: `libintl` asks
CoreFoundation only when all parts of the locale are set at once, and `LC_CTYPE`, `LC_COLLATE` and `LC_MESSAGES` did not
crash in 400 runs each.

**The guard is a check of the text.** A test that waits for the crash would need hundreds of runs, and the Lint job runs
on Linux, where the crash cannot happen. The check takes 0.1 seconds.

**The check is a script under `scripts/lint/` that the `shellcheck` step runs after shellcheck.** ADR-0036 wants a check
of the repository's own as a script there. The `renovate` step already runs a tool and then such a script. A step of its
own would change the count and the lists in `scripts/test-lint.sh` and `docs/tooling.md` and protect nothing more. The two
commands are chained with `&&`, which the comment above the steps allows.

**One marker, in the check.** The check is the workaround of UP-0038. The ten `env` forms are ordinary code that can
stay after the defect is gone.

**The record has the status `reported`.** ADR-0013 lets a link to an existing report count, with its date. The defect
was reported to the gettext list on 2026-11-04. Nothing is published by this task.

**Owners.** `scripts/lint/locale-assignments.sh` owns the rule and its limits. UP-0038 owns the defect. CONVENTIONS.md
owns the shell conventions and points to both (ADR-0029). The isolation rule of `.claude/CLAUDE.md` does not change.

**Assumptions.**

- UP-0038 is the next free number. On 2026-12-29 the highest number was 0037 on `origin/main` and in the lane that works
  on the upstream records. Check it again before the commit, and take the next free number everywhere when it is taken.
- The crash needs a region in System Settings that the C library has no locale for. Another Mac may never show it. The
  proof of this task therefore rests on the check and on both runs, not on counting crashes.

**Governed paths.** `scripts/lint.sh`, `scripts/lint/**`, `scripts/lib/**`, `scripts/ci/**` and `scripts/governance/**`
are governed. The pull request needs the label `governance-approved`.

**Out of scope.** The todo on one isolation harness for the shell tests. ADR-0015, whose sentence on bash 3.2 is about
the hooks that Claude Code starts. The other upstream records and `.planning/notes/`, which another lane edits.
</planning_decisions>

<detector_outcomes>
- ai-integration (external API coverage): does not apply. No external API is integrated.
- assumption-delta: skipped, a quick task has no phase section in the roadmap. The assumptions are listed above.
- schema-gate: does not apply. No schema or migration file changes.
- security: fires; `<threat_model>` below, ASVS level 1, block on high; no high threat is open.
</detector_outcomes>

<safety>
- Edit the governed files with the file tools only, never with a shell write. When a prompt is declined, stop and report.
- Publish nothing: no mail to a list, no issue, no comment.
- Name in no file the region or language settings of this machine, and paste no crash report into a file.
- No `git stash`, no push. STATE.md and the commit of the SUMMARY belong to the orchestrator.
- `PATH` holds an entry with a blank here, so quote it in every command: `PATH="/opt/homebrew/bin:$PATH"`.
</safety>

<texts>
Use these texts word for word. They passed the checks in the trial.

**S1. `scripts/lint/locale-assignments.sh`** (new, executable like its neighbours):

```bash
#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The shellcheck step runs shellcheck and then this check, because shellcheck has no such rule: no tracked shell script
# makes bash go back to the default locale. Four forms do that:
#   LC_ALL=C sort file   LC_ALL or LANG directly before a command
#   local LC_ALL=C       declare and typeset too, because the variable ends with its function
#   unset LC_ALL
#   export LC_ALL=       an empty value, without export too
# UPSTREAM: UP-0038 in a subshell, bash 5 on macOS can crash when it goes back to the default locale.
# Write `env LC_ALL=C sort file` or `env -u LC_ALL sort file` instead, or export the variable near the top of the
# script, which a builtin such as read needs. The check reads the text of the scripts, because the crash is rare and
# happens on macOS only. It knows neither quotes nor subshells, so it errs in both directions:
#   It misses a form at the start of a string, as in bash -c 'LC_ALL=C sort file', a form after another variable whose
#   quoted value holds a blank, and a value that is empty only at run time.
#   It reports a form that cannot crash, such as one outside a subshell, because the caller of a script or a function
#   can add the subshell. It also reports text that is no such form, in a string or in a comment behind code, and an
#   assignment with a redirection, as in LC_ALL=C >file.
#
# Usage: locale-assignments.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 no script has a form, 1 a finding or the check cannot run, 2 usage error.
set -euo pipefail

# locale_assignments_awk_program: the awk program of the check. It joins continued lines, skips comment lines and prints
# `<file>:<line>: <text>` for a form that stands where a command starts. A word list in parentheses after an equals sign
# is an array and no command.
locale_assignments_awk_program() {
  cat <<'AWK'
BEGIN {
  start = "(^|[;&|{!)]|(^|[^=])[(]|(^|[^A-Za-z0-9_-])(if|then|else|elif|do|while|until|time)[ \t])[ \t]*"
  others = "([A-Za-z_][A-Za-z0-9_]*=[^ \t]*[ \t]+)*"
  before_command = "(LC_ALL|LANG)=[^ \t;|&)]*[ \t]+[^ \t#;|&)]"
  scoped_or_unset = "(local|declare|typeset|unset)[ \t]([^;|&]*[ \t])?(LC_ALL|LANG)([= \t;|&)]|$)"
  empty = "(export[ \t]+)?(LC_ALL|LANG)=(\"\"|'')?([ \t;|&)]|$)"
  form = start others "(" before_command "|" scoped_or_unset "|" empty ")"
}
FNR == 1 { text = "" }
text == "" && /^[ \t]*#/ { next }
{
  if (text == "") { line = FNR }
  text = text $0
  if (sub(/\\$/, " ", text)) { next }
  if (text ~ form) { printf "%s:%d: %s\n", FILENAME, line, text }
  text = ""
}
AWK
}

# locale_assignments_check <work directory>: prints the findings, returns 1 when there is one or a file cannot be read.
locale_assignments_check() {
  local work=$1
  locale_assignments_awk_program >"$work/program.awk" || return 1
  git ls-files -z -- '*.sh' >"$work/files" || return 1
  xargs -0 -r awk -f "$work/program.awk" <"$work/files" >"$work/findings" || return 1
  if [[ ! -s $work/findings ]]; then return 0; fi
  cat "$work/findings"
  echo "locale-assignments: write env LC_ALL=C <command>, or export the variable near the top of the script (UP-0038)"
  return 1
}

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: locale-assignments.sh <work-dir>" >&2
    exit 2
  fi
  locale_assignments_check "$1"
}

main "$@" || exit
```

**S2. `scripts/lint/test-locale-assignments.sh`** (new, executable like its neighbours):

```bash
#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the locale check that the shellcheck step runs after shellcheck. The cases run lint.sh only through run_lint,
# which starts it under `env -i`.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# write_script <repo> <path> <line>...: a tracked shell script of these lines, the first one on line 1. An @ stands for
# LC_ALL, so this file holds none of the forms that the check looks for.
write_script() {
  local repo=$1 path=$2
  shift 2
  printf '%s\n' "$@" | sed 's/@/LC_ALL/' >"$repo/$path"
  git -C "$repo" add -- "$path"
}

D=$TMP/la-allowed
make_env "$D"
write_script "$D/repo" scripts/allowed.sh 'export @=C' '@=C' '  @=C # a note' 'env @=C sort file' 'env -u @ sort file' \
  "env -i PATH=\"\$tools\" \\" '  @=C bash script.sh' 'list+=(@=C)' '(@=C; sort file)' "[[ \${@:-} == C ]]" \
  '# @=C sort file' "local caller=\${@:-}" 'LC_CTYPE=C sort file'
run_lint "$D" shellcheck
assert_code "locale-assignments: the allowed forms" 0

D=$TMP/la-found
make_env "$D"
write_script "$D/repo" scripts/found.sh '@=C sort file' "if ! @=C grep a file; then" "x=\$(@=C grep -c a file)" \
  'cat file | @=C sort' 'IFS= @=C read -r line' "true \\" '  && @=C awk 1 file' "case \$x in a) @=C sort file ;; esac" \
  'LANG=C sort file' '  local @=C' 'f() { declare -x @=C; }' 'typeset a=1 @' '(unset @; sort file)' 'export @=' '@=""'
run_lint "$D" shellcheck
assert_code "locale-assignments: a script that goes back to the default locale" 1
assert_eq "locale-assignments: every form is named with its file and line" \
  "$(sed -n 's/^scripts\/found\.sh:\([0-9]*\): .*/\1/p' <<<"$OUT" | tr '\n' ' ')" "1 2 3 4 5 6 8 9 10 11 12 13 14 15 "
assert_out "locale-assignments: the closing line says what to write" \
  '^locale-assignments: write env LC_ALL=C <command>, or export the variable'
assert_out "locale-assignments: the shellcheck step fails" '^fail +shellcheck'

D=$TMP/la-usage
run_check_script "$D" "$SCRIPT_DIR/lint/locale-assignments.sh"
assert_code "locale-assignments.sh: no work directory is a usage error" 2

finish
```

**S3. `scripts/lint.sh`**, three edits. In the header, the line that begins "# Each repository check is a script under
scripts/lint/" becomes:

```text
# The shellcheck step runs shellcheck and, when it passes, scripts/lint/locale-assignments.sh.
# Every other repository check is a script under scripts/lint/ named after its step. The header of each of these scripts
# says what it checks.
```

In the comment above `step_actionlint`, the two lines that begin "# A repository check is a script under scripts/lint/"
become:

```text
# A repository check is a script under scripts/lint/. The renovate and shellcheck steps run one after their tool, and
# every other such step only runs its check. A function that an `if` condition calls runs without errexit, so each
# multi-command step chains with && or returns its status explicitly.
```

The body of `step_shellcheck`:

```text
  git ls-files -z '*.sh' | xargs -0 -r shellcheck && run_check locale-assignments
```

**R1. `docs/upstream/0038-libintl-setlocale-crash-after-fork.md`** (new):

````markdown
---
id: "UP-0038"
product: "gettext"
product-version: "1.0"
status: "reported"
workaround: true
upstream:
  [
    "https://lists.gnu.org/archive/html/bug-gettext/2026-11/msg00001.html",
    "https://lists.gnu.org/archive/html/bug-bash/2026-11/msg00004.html",
    "https://lists.gnu.org/archive/html/bug-bash/2026-10/msg00049.html",
  ]
reported: "2026-11-04"
updated: "2026-12-29"
---

# UP-0038: On macOS, a subshell of Homebrew bash can crash when it goes back to the default locale

## Symptom

A shell script sorts a file with `LC_ALL=C sort file` inside a subshell. Under Homebrew bash 5.3.20 on macOS the
subshell sometimes dies with `Segmentation fault: 11` right after the command has finished. Under the bash 3.2 of macOS
it does not.

The defect is not in bash but in `libintl`, the library of GNU gettext that Homebrew bash uses for its locale and the
bash of macOS does not. Homebrew links bash 5.3.20 with gettext 1.0. The product key `gettext` is a host package without
a pinned key in this repository, so the dependency-update advisory never matches this record.

The impact on this repository:

- On 2026-12-22 `scripts/test-lint.sh` gave 532 passed and 2 failed cases with Homebrew bash first on `PATH`, and the
  step `shell-tests-and-isolation` of `scripts/lint.sh` failed with it. Four new runs of the scripts of that day failed
  on 2026-12-29 too, with 2 to 13 failed cases. The crashes hit the checks `claude-md`, `skill-mapping` and
  `renovate-notes`, which ran as functions in a subshell of `scripts/lint.sh` then.
- Since quick task 261222-n01 of the same day each check is a process of its own. So its commands run outside a subshell
  and no longer crash. Three assertions of the shell tests still had such a command in a command substitution. A crash
  there stayed unseen, because `grep` had already printed its answer.
- The tests start every script with a cleared environment, so they meet the defect while a terminal that sets `LANG`
  does not.

## Minimal reproduction

macOS with Homebrew bash first on `PATH`, no locale variable in the environment. One run crashes rarely, so count:

```shell
crashes=0
for run in $(seq 400); do
  env -i /opt/homebrew/bin/bash -c '(LC_ALL=C true; :)' 2>/dev/null || crashes=$((crashes + 1))
done
echo "$crashes of 400 runs crashed"
```

Results of 2026-12-29 on macOS 27.2.1, Apple silicon, bash 5.3.20 and gettext 1.0, both from Homebrew:

| Command                                          | Crashes          |
| ------------------------------------------------ | ---------------- |
| `(LC_ALL=C true; :)`                             | 23 of 400        |
| `x=$(LC_ALL=C grep -c a <<<abc)`                 | 23 of 400        |
| `f() { local LC_ALL=C; }; (f; :)`                | 18 of 400        |
| the same with `declare`, and with `typeset`      | 21 and 26 of 400 |
| `(unset LC_ALL; :)`                              | 28 of 400        |
| `(export LC_ALL=; :)`, and without `export`      | 31 and 33 of 400 |
| `(env LC_ALL=C true; :)`                         | 0 of 400         |
| `(export LC_ALL=C; :)`                           | 0 of 400         |
| `LC_ALL=C true; :`                               | 0 of 400         |
| the first command with `LANG=C.UTF-8` set before | 0 of 400         |
| the first command under `/bin/bash` 3.2          | 0 of 400         |

`LANG` in the place of `LC_ALL` crashed in 18 to 27 of 400 runs. `LC_CTYPE`, `LC_COLLATE` and `LC_MESSAGES` before a
command crashed in none.

Bash is not needed. This C program does the same as the first command:

```c
#include <locale.h>
#include <libintl.h>
#include <sys/wait.h>
#include <unistd.h>

int main(void) {
  int status;
  setlocale(LC_ALL, "");
  if (fork() == 0) {
    setlocale(LC_ALL, "");
    _exit(0);
  }
  wait(&status);
  return WIFSIGNALED(status) ? 1 : 0;
}
```

Save it as `crash.c`, build it with the gettext of Homebrew and run `env -i ./crash` in the loop above. It exits with 1
when its child crashed:

```shell
cc -I/opt/homebrew/include -L/opt/homebrew/lib -lintl crash.c -o crash
```

It crashed in 45 of 400 runs. Without the first `setlocale`, or without `libintl.h` and `-lintl`, it crashed in none.
The author of the report to bug-gettext could not make a C program crash that calls `setlocale` only in forked children,
and this one differs because it calls `setlocale` in the parent too.

## Root cause

Bash sets the locale again when a script changes `LC_ALL` or `LANG`: after a command that had one of them in front of
it, at the end of a function that declared one, after `unset` and with an empty value. When neither of the two has a
value then, bash calls `setlocale(LC_ALL, "")`. In a subshell this runs in a forked child.

`libintl` replaces `setlocale` on macOS. For an empty name it asks macOS for the default locale. When the C library
does not know that locale, such as `en_DE`, `libintl` asks for the preferred languages with
`CFLocaleCopyPreferredLanguages`
([`setlocale.c` line 1543 at the tag `v1.0`](https://cgit.git.savannah.gnu.org/cgit/gettext.git/tree/gettext-runtime/intl/setlocale.c?h=v1.0#n1543)),
and it does so again on every call that sets all parts of the locale at once. Therefore a change of `LC_CTYPE` alone
does no harm. That function belongs to CoreFoundation. The manual page `fork(2)` of macOS calls every framework unsafe
in a forked child before `exec`. The parent makes the same call when it starts, and without that call the child did not
crash.

The crash reports of macOS show this path: `dispose_temporary_env`, `sv_locale`, `reset_locale_vars`,
`libintl_setlocale`, `CFLocaleCopyPreferredLanguages`, `_os_log_preferences_refresh`, with the notes "multi-threaded
process forked" and "crashed on child side of fork pre-exec".

## Workaround

No shell script of this repository puts `LC_ALL` or `LANG` directly before a command, declares one with `local`,
`declare` or `typeset`, removes one with `unset` or gives it an empty value. It writes `env LC_ALL=C sort file`, so
`env` sets the variable and bash has no locale to restore, or it exports the variable near its top.

- `scripts/lint/locale-assignments.sh`: the check that keeps these forms out of every tracked shell script, carrying
  `UPSTREAM: UP-0038`. Its header names what it misses and what it reports although it cannot crash.

## Removal criteria

Homebrew bash uses a gettext release whose `setlocale` no longer calls CoreFoundation in a forked child, or a bash
release that no longer sets the locale there. Then the check, its test and its call in `scripts/lint.sh` can go. The
`env` forms do no harm and can stay.

## How to verify removal

Run the loop of the minimal reproduction on macOS, with the region of System Settings set so that the C library does not
know the locale, for example English with the region Germany. The defect is gone when none of the 400 runs crashes.

## Prior reports

The defect was already reported by others, so nothing was published for this record. The search ran on 2026-12-29, as a
web search and in the archives of the lists bug-bash (October and November 2026), bug-gettext and bug-gnulib (November
and December 2026). The queries were `libintl setlocale CFLocaleCopyPreferredLanguages fork`,
`gettext setlocale macOS CoreFoundation fork crash` and `bash 5.3 segfault subshell LC_ALL=C gettext`.

- [bug-gettext, 2026-11-04](https://lists.gnu.org/archive/html/bug-gettext/2026-11/msg00001.html), also sent to
  bug-gnulib: the same defect with a patch that keeps the first answer of `CFLocaleCopyPreferredLanguages`. No reply was
  in the archives.
- [bug-bash, 2026-11-04](https://lists.gnu.org/archive/html/bug-bash/2026-11/msg00004.html): a patch of the same kind for
  the copy of `libintl` that bash carries. The maintainer of bash
  [answered on 2026-11-12](https://lists.gnu.org/archive/html/bug-bash/2026-11/msg00015.html) that he waits for the
  gettext developers.
- [bug-bash, 2026-10-28](https://lists.gnu.org/archive/html/bug-bash/2026-10/msg00049.html): the same crash in a command
  substitution, with `env LC_ALL=C sort` as a proposed workaround. The maintainer
  [called it a macOS quirk to work around](https://lists.gnu.org/archive/html/bug-bash/2026-10/msg00052.html).
- No issue of Homebrew about it was found.
````

**C1. `.planning/codebase/CONVENTIONS.md`**, section "Shell scripts", the bullet that begins "Write for macOS bash 3.2",
and a new bullet after it:

```text
- Write for macOS bash 3.2 and for bash 5, because either can be first on the local `PATH`: no associative arrays, no
  expansion of a possibly empty array under `set -u`, and an unquoted replacement in a pattern substitution, because
  bash 3.2 keeps the quotes of a quoted replacement (`${content//"$old"/$new}`, `replace_in` in
  `scripts/upstream/test-changed-dependencies.sh`). Start a shim with `#!/bin/sh`. Start a heredoc line at column 0 or at
  a multiple of two spaces, because `editorconfig-checker` reads the indent size of shell files from `.editorconfig`.
- Set the locale of one command through `env`, as in `env LC_ALL=C sort`, or export it near the top of the script.
  `LC_ALL` or `LANG` directly before a command, declared with `local`, `declare` or `typeset`, unset or set to an empty
  value can crash a subshell of Homebrew bash on macOS (UP-0038, `scripts/lint/locale-assignments.sh`).
```

**D1. `docs/tooling.md`**, section Lint, bullet Steps. The passage from "checks of the repository's own: each is a
script" to "Name steps" becomes:

```text
  checks of the repository's own: each is a script under `scripts/lint/` named after its step, with its test
  `scripts/lint/test-{name}.sh`. Each step that calls a tool holds the command that the job ran as a separate workflow
  step before 2026-12-10. Two of these steps run a check of the repository's own after that command, and it has its test
  beside it too: `renovate` runs the note check, `scripts/lint/renovate-notes.sh`, and `shellcheck` runs the locale
  check, `scripts/lint/locale-assignments.sh`, which keeps the crash of
  [UP-0038](upstream/0038-libintl-setlocale-crash-after-fork.md) out of the shell scripts. Name steps
```
</texts>

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: Find the crashing forms in every shell script, and write the ten places with env</name>
  <files>scripts/lint/locale-assignments.sh, scripts/lint/test-locale-assignments.sh, scripts/lint.sh, scripts/ci/retry-on-rate-limit.sh, scripts/governance/test-deny-claude-md-managed-edit.sh, scripts/lib/claude-md-sections.sh, scripts/lint/renovate-notes.sh, scripts/lint/skill-mapping.sh, scripts/lint/test-latin-script.sh, scripts/lint/test-link-cycles.sh, docs/upstream/0038-libintl-setlocale-crash-after-fork.md, config/vale/styles/config/vocabularies/Courses/accept.txt</files>
  <read_first>scripts/lint/renovate-notes.sh (the shape of a check that follows a tool in its step), scripts/lint.sh (the header and step_shellcheck), docs/adr/0013-upstream-records-and-workaround-markers.md (Records and markers)</read_first>
  <behavior>
    - A tracked script with `LC_ALL` or `LANG` before a command fails the shellcheck step, and the output names file and line: at the start of a line, after `if !`, inside `$(`, after a pipe, after another assignment, on a continued line and in a case branch.
    - So does a script that declares one with `local`, `declare` or `typeset`, unsets one or gives it an empty value.
    - `env LC_ALL=C sort`, `env -u LC_ALL sort`, an exported or plain assignment, an array element, a comment, a continued `env -i` allowlist and `LC_CTYPE=C sort` pass.
    - A call without a work directory exits 2.
    - The real repository passes after the edits. Before them the check names ten places.
  </behavior>
  <action>
    Check that no record 0038 exists on origin/main (see Assumptions). Create S1 and S2, make them executable (`chmod +x`, the file tool sets no such bit) and make the three S3 edits. Stage the two new scripts, because the check reads the files that git lists.

    Red: run the check on the unchanged scripts and note its output for the SUMMARY. It must name exactly these ten places: scripts/ci/retry-on-rate-limit.sh:69, scripts/governance/test-deny-claude-md-managed-edit.sh:100, scripts/lib/claude-md-sections.sh:147, scripts/lint/renovate-notes.sh:150, scripts/lint/skill-mapping.sh:93, :99 and :107, scripts/lint/test-latin-script.sh:31 and :138, and scripts/lint/test-link-cycles.sh:32 (the assertion starts there, the command is on its continued line 33).

    Green: in each place put the word `env` and a blank before the locale variable, and change nothing else. Every environment that runs these scripts with a restricted PATH already links `env`.

    Create R1. Open its link to setlocale.c and correct the line number when the call is on another line. When Savannah answers 502, compare with the same tag in the GitHub mirror autotools-mirror/gettext, where line 1543 was read. Add the entry `gettext` to the vocabulary, between `Gathier` and `gitleaks`, because the word stands in the front matter of the record, where a code span is not possible. Record and marker belong in one commit, because checkUpstreamRecords fails on a marker without a record.

    Run the verification, then commit.
  </action>
  <verify>
    <automated>bash -c 'set -eu; for first in /bin /opt/homebrew/bin; do for test in scripts/lint/test-locale-assignments.sh scripts/lint/test-latin-script.sh scripts/lint/test-link-cycles.sh scripts/lint/test-skill-mapping.sh scripts/lint/test-renovate-notes.sh scripts/lint/test-claude-md.sh scripts/ci/test-retry-on-rate-limit.sh scripts/governance/test-deny-claude-md-managed-edit.sh; do env -u LANG -u LC_ALL -u LC_CTYPE PATH="$first:$PATH" mise x -- "$first/bash" "$test" >/dev/null || { echo "FAILED under $first/bash: $test"; exit 1; }; done; done; mise x -- scripts/lint.sh shellcheck typos vale editorconfig reuse; mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain'</automated>
  </verify>
  <done>The check names ten places at 47344b45 and none in the commit. The eight tests of the touched scripts pass under both bashes, and shellcheck, typos, vale, editorconfig, reuse, checkUpstreamRecords and spotlessCheck pass. No case was removed or skipped.</done>
</task>

<task type="auto">
  <name>Task 2: Say in the conventions and on the tooling page what a script author needs to know</name>
  <files>.planning/codebase/CONVENTIONS.md, .claude/CLAUDE.md, docs/tooling.md</files>
  <read_first>.claude/skills/write-codebase-map/SKILL.md</read_first>
  <action>
    Replace the bullet and add the new one of C1 in CONVENTIONS.md. The old bullet says that bash 3.2 is the first bash on the local PATH, which is not true on every machine. Keep the first line of the new bullet as it is, a whole sentence, because the generator copies only the first line of a bullet.

    Regenerate .claude/CLAUDE.md from the root of this checkout, with the GSD tools of the main checkout, because a worktree has none of its own: `node /Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/bin/gsd-tools.cjs generate-claude-md`. The `claude_md_path` that it prints must lie in this checkout. The diff must be the two lines of these two bullets and nothing else.

    Replace the passage of D1 in docs/tooling.md. Run the verification, then commit.
  </action>
  <verify>
    <automated>bash -c 'set -eu; test "$(grep -cF "Write for macOS bash 3.2 and for bash 5" .claude/CLAUDE.md)" -eq 1; test "$(grep -cF "Set the locale of one command through" .claude/CLAUDE.md)" -eq 1; mise x -- scripts/lint.sh claude-md claude-md-citations link-cycles link-anchors typos vale editorconfig; mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain'</automated>
  </verify>
  <done>Both counts are 1 [HEAD=0 EXPECT=1]. The generated section equals its source, the claude-md step passes, and the tooling page names the locale check and links UP-0038.</done>
</task>

<task type="auto">
  <name>Task 3: Prove the whole step under both bashes and close the todo</name>
  <files>.planning/todos/completed/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md</files>
  <precondition>The commits of tasks 1 and 2 are in place and `git status --porcelain` lists no tracked file, so both runs test the committed content.</precondition>
  <action>
    Run the whole step shell-tests-and-isolation once with each bash first on PATH and without a locale variable, which is the environment in which the crash appears. One run takes about nine minutes. Run them one after the other in the foreground with a tool timeout of 30 minutes each, or in the background as section 4 of verify-before-commit says. Send each output to a log in a directory of your own. Take the counts with the awk command of the verification below. It adds up the total lines of the test files. At 47344b45 the Homebrew run had 29 such lines with 2552 passed and 0 failed. The new test adds one line and 6 cases, so the trial gave 30 lines and 2558 passed under both. Edit no script while a run is going: bash reads a script as it runs, and an edit of scripts/lint.sh during a run ended two trial runs with "id: unbound variable" after all their tests had passed. Another change of a test on main can move the numbers, so the verification compares the two runs with each other and not with these numbers. It fails when a run did not use its bash, when the counts differ and when a case failed.

    Then run the other lint steps with `mise x -- scripts/lint.sh --skip shell-tests-and-isolation`.

    When a case fails, find its cause and fix it in the script, then run both again. Never skip a case, never add a locale to a test environment to make it pass, and never run a failed test again until it passes.

    Move the todo with `git mv` to .planning/todos/completed. Add `completed: 2026-12-29` (the day of the work) and `status: completed` to its front matter, and a section Outcome with: the cause in two sentences, UP-0038, that #266 had already ended the two failures, the ten edits, the check in the shellcheck step, and the counts of both runs. Leave its Problem and Solution as they are. Commit. The line of the todo in STATE.md belongs to the orchestrator.
  </action>
  <verify>
    <automated>bash -c 'set -u; logs=$(mktemp -d); result=0; run() { log=$logs/bash$2log; env -u LANG -u LC_ALL -u LC_CTYPE PATH="$1:$PATH" mise x -- bash -c "bash --version | head -1; exec bash scripts/lint.sh shell-tests-and-isolation" >"$log" 2>&1; rc=$?; head -1 "$log" | grep -F "version $2" || { echo "the run of $1 did not use bash $2x"; result=1; }; counts=$(awk "/^[0-9]+ passed, [0-9]+ failed/ { files++; passed += \$1; failed += \$3 } END { printf \"%d files, %d passed, %d failed\", files, passed, failed }" "$log"); echo "$counts, exit $rc"; [[ $rc -eq 0 && $counts != "0 files,"* && $counts == *", 0 failed" ]] || result=1; if grep -a "Segmentation fault" "$log"; then result=1; fi; }; run /bin 3.2.; first=$counts; run /opt/homebrew/bin 5.; [[ $counts == "$first" ]] || { echo "the counts of the two runs differ"; result=1; }; echo "logs: $logs"; exit "$result"'</automated>
    <automated>bash -c 'set -eu; mise x -- scripts/lint.sh --skip shell-tests-and-isolation; test ! -e .planning/todos/pending/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md; grep -q "^status: completed$" .planning/todos/completed/2026-12-22-make-the-shell-tests-pass-under-homebrew-bash.md'</automated>
  </verify>
  <done>Both runs print their bash version (3.2.57 and 5.3.20), 0 failed, exit 0 and the same number of files and passed cases, and neither log holds a segmentation fault. The other lint steps pass. The todo is closed with the counts.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
| -------- | ----------- |
| pull request → Lint job | The check reads the text of scripts that a contributor wrote and prints matching lines into the job log |
| this machine → public repository | The record describes a crash that was measured on a private machine |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
| --------- | -------- | --------- | -------- | ----------- | --------------- |
| T-261229-ass-01 | Tampering | scripts/lint/locale-assignments.sh and its call in scripts/lint.sh | medium | mitigate | Both are governed paths, so a change needs the label; the test runs the check through lint.sh and fails when the step no longer runs it |
| T-261229-ass-02 | Spoofing | the printed finding | low | mitigate | Every finding starts with `<file>:<line>: `, so a line of a script cannot start a workflow command of GitHub Actions; the check never runs the text it reads |
| T-261229-ass-03 | Information disclosure | docs/upstream/0038-libintl-setlocale-crash-after-fork.md | medium | mitigate | The record names symbols, versions and counts only, no path with a user name, no crash report and no language or region setting of the machine |
| T-261229-ass-04 | Denial of service | the Lint job | low | accept | The check adds 0.1 seconds to the step |
| T-261229-ass-SC | Tampering | npm/pip/cargo installs | high | mitigate | No package is installed or added |
</threat_model>

<verification>
- The verification of each task, on the committed content.
- `git diff 47344b45 --stat` lists only the files of this plan. No other upstream record and nothing under
  `.planning/notes/` changed.
- No Kotlin or Gradle file changed, so Qodana is not needed (verify-before-commit, section 3).
- Before the push the orchestrator runs `mise x -- scripts/lint.sh`. The pull request touches governed paths and needs the
  label.
</verification>

<success_criteria>
- The cause is recorded: `libintl` calls CoreFoundation in a forked child when bash restores the locale. The smallest
  input is `bash -c '(LC_ALL=C true; :)'` without a locale in the environment.
- The whole step passes under bash 3.2 and bash 5.3, proven by both counts.
- Each form known to crash fails the lint run when it comes back, and the record and the conventions name them all.
- UP-0038 exists, checkUpstreamRecords passes, and nothing was published.
- The todo is closed.
</success_criteria>

<output>
Create `.planning/quick/261229-ass-make-the-shell-tests-pass-under-homebrew/261229-ass-SUMMARY.md` when done, with the red
output of the check, the counts of both runs and the Verification list of verify-before-commit, section 7.
</output>
