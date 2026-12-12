#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Runs the checks of the CI Lint job over every tracked file (ADR-0001, amendment of 2026-12-10). The Lint job runs it
# with `--ci`; developers run `mise x -- scripts/lint.sh` before a push, so the two cannot drift apart. Every step runs
# even when an earlier one failed, and the run ends with one summary. Nothing is installed or changed: the script calls
# the tools by their bare names, as `scripts/format-staged.sh` does, and never calls mise.
#
# Usage: lint.sh [--ci] [--list] [--print-tools] [--help] [--skip step]... [step...]
#   --ci           the Lint job's mode: no step is ever skipped by a fallback, and a missing GitHub token fails the
#                  zizmor step
#   --skip step    run every step except this one (repeatable; not combined with step arguments). The Lint job runs
#                  zizmor in a workflow step of its own, with the job token, and everything else with --skip zizmor, so
#                  no other check has the token. The excluded step is named in the output and in the summary, also
#                  under --ci.
#   --list         print the step ids, one per line, in the order they run
#   --print-tools  print the mise tool ids the Lint job installs (a test keeps them equal to its `install_args`)
#   --help         print this text
#   step...        run only these steps, always in the order below (default: all of them)
# Steps, in CI order: actionlint zizmor shellcheck editorconfig reuse typos vale latin-script eol renovate compose
# shell-tests.
# The latin-script step fails on every letter that is not in the Latin script, in the content of every tracked text file
# and in every tracked path (see step_latin_script). governance/latin-script-allowlist.txt lists the exceptions, per file and per code point.
# The shell-tests step runs every tracked shell test with the variables of a GitHub Actions runner set to decoys. It fails
# when a test fails, and also when a test passes but starts a script of the repository with an inherited environment: it
# prints one `inherited environment: <test> started <script>` line for each such start (see step_shell_tests).
# Local fallbacks (never under --ci; each one is named in the summary, and a run with one is marked partial or skipped):
#   - zizmor runs with --offline when no GitHub token is found in GH_TOKEN, GITHUB_TOKEN or `gh auth token`; the online
#     audits (impostor commits, ref confusion) are skipped.
#   - compose is skipped when docker or its compose plugin is missing.
#   - eol is skipped while tracked files differ from HEAD, because the check re-adds the working tree: commit first.
# The token: it is read only when the zizmor step is selected, and GH_TOKEN and GITHUB_TOKEN are unset on every run, so
# no tool inherits them; the zizmor step alone passes the value to zizmor. In CI the token is in the environment of the
# zizmor workflow step only, and the step that runs the other checks has none.
# Output: one result line per step, then the summary. Under GITHUB_ACTIONS every step is a log group, a failed step is an
# error annotation, and a table of the steps goes to GITHUB_STEP_SUMMARY.
# Environment (for the shell tests): LINT_ROOT is the repository root (default: the parent of this script's directory).
# Exit codes: 0 no step failed (a skipped or partial step is not a failure), 1 a step or a tool check failed, 2 usage
# error.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
readonly SCRIPT_DIR
ROOT=${LINT_ROOT:-$(cd "$SCRIPT_DIR/.." && pwd)}
readonly ROOT

# The steps in CI order, and the binaries each one needs from mise. The docker and gh binaries are optional and handled
# in their steps.
readonly STEP_IDS=(actionlint zizmor shellcheck editorconfig reuse typos vale latin-script eol renovate compose shell-tests)
# The mise tool ids of the Lint job's `install_args`, in its order (scripts/test-lint.sh compares them).
readonly MISE_TOOLS=(aqua:rhysd/actionlint zizmor shellcheck editorconfig-checker python uv pipx:reuse npm:renovate typos vale
  aqua:BurntSushi/ripgrep jq)
# The allowlist of the latin-script step: per repository path, the code points that the file may hold.
readonly LATIN_ALLOWLIST=governance/latin-script-allowlist.txt
# A letter (Unicode category L) whose Script is none of Latin, Common and Inherited, as a ripgrep class intersection.
readonly LATIN_LETTER='[\p{L}&&[^\p{sc=Latin}\p{sc=Common}\p{sc=Inherited}]]'
# A well-formed UTF-8 line over raw bytes (RFC 3629, Unicode Table 3-7): no overlong form, no surrogate, nothing above U+10FFFF.
readonly LATIN_UTF8_LINE='(?-u)^(?:[\x00-\x7F]|[\xC2-\xDF][\x80-\xBF]|\xE0[\xA0-\xBF][\x80-\xBF]|[\xE1-\xEC\xEE\xEF][\x80-\xBF]{2}|\xED[\x80-\x9F][\x80-\xBF]|\xF0[\x90-\xBF][\x80-\xBF]{2}|[\xF1-\xF3][\x80-\xBF]{3}|\xF4[\x80-\x8F][\x80-\xBF]{2})*$'

CI_MODE=false
SELECTED=()
EXCLUDED=()
TOKEN=''
# Set by a step function that did not run in full: the state is skipped or partial, the reason goes to the summary.
STEP_STATE=''
STEP_REASON=''
COUNT_PASSED=0
COUNT_FAILED=0
COUNT_SKIPPED=0
COUNT_PARTIAL=0
FAILED_STEPS=()
NOTES=()

usage() {
  sed -n '2,/^set -euo/p' "${BASH_SOURCE[0]}" | sed -e '$d' -e '1d' -e 's/^# \{0,1\}//'
}

die_usage() {
  echo "lint.sh: $1" >&2
  echo "Run lint.sh --help for the usage." >&2
  exit 2
}

# notice <text>: a line the reader should not miss, outside the tools' own output.
notice() {
  printf 'notice: %s\n' "$1"
}

# binary_of <step>: the mise-provided binaries a step calls, or nothing when it needs none.
binary_of() {
  case $1 in
  actionlint) echo actionlint ;;
  zizmor) echo zizmor ;;
  shellcheck) echo shellcheck ;;
  editorconfig) echo editorconfig-checker ;;
  reuse) echo reuse ;;
  typos) echo typos ;;
  vale) echo vale ;;
  latin-script) echo rg jq ;;
  renovate) echo renovate-config-validator ;;
  *) echo '' ;;
  esac
}

is_step() {
  local id
  for id in "${STEP_IDS[@]}"; do
    if [[ $id == "$1" ]]; then return 0; fi
  done
  return 1
}

is_excluded() {
  local id
  for id in "${EXCLUDED[@]}"; do
    if [[ $id == "$1" ]]; then return 0; fi
  done
  return 1
}

is_selected() {
  local id
  for id in "${SELECTED[@]}"; do
    if [[ $id == "$1" ]]; then return 0; fi
  done
  return 1
}

# Every step below holds the command that the Lint job ran as a separate workflow step before 2026-12-10, adapted only
# where the script needs it (the local fallbacks, the token handling and the cleanup of the eol step). A function that
# an `if` condition calls runs without errexit, so each multi-command step chains with && or returns its status
# explicitly.

step_actionlint() {
  actionlint
}

step_zizmor() {
  if [[ -n $TOKEN ]]; then
    # The token is for zizmor's online audits; main unset it from the environment, so no other tool has it.
    GH_TOKEN=$TOKEN zizmor --no-progress .github/workflows .github/actions
    return
  fi
  if $CI_MODE; then
    echo "zizmor needs a GitHub token under --ci: the Lint job passes GH_TOKEN."
    return 1
  fi
  notice "no GitHub token (GH_TOKEN, GITHUB_TOKEN or gh auth token): zizmor runs offline and skips its online audits"
  STEP_STATE=partial
  STEP_REASON="online audits skipped, no GitHub token; set GH_TOKEN or run gh auth login for the full audit"
  zizmor --offline --no-progress .github/workflows .github/actions
}

step_shellcheck() {
  git ls-files -z '*.sh' | xargs -0 -r shellcheck
}

step_editorconfig() {
  editorconfig-checker
}

step_reuse() {
  reuse lint
}

# typos reads only _typos.toml and applies its exclusions to the files git lists. Vale reads only .vale.ini, whose
# section header selects the human-facing documents among the Markdown files; the Google style is vendored, so nothing
# is downloaded at lint time (ADR-0019).
step_typos() {
  git ls-files -z | xargs -0 -r typos --isolated --config _typos.toml --force-exclude
}

step_vale() {
  git ls-files -z -- '*.md' | xargs -0 -r vale --no-global --config .vale.ini
}

# The latin-script step enforces the rule that every artifact is in English (.claude/CLAUDE.md, Constraints). It flags a
# letter, in Unicode category L, whose Script is none of Latin, Common and Inherited: Latin letters with diacritics pass,
# and so do the Common letters (the micro sign U+00B5), punctuation, symbols and combining marks. The scope is every
# tracked file, the planning artifacts and the agent files included, unlike typos and Vale: the text of chat sessions
# lands there, so a phrase in another language is likeliest there, and the step has no noise to exclude. A tracked file
# that holds a NUL byte is binary and skipped; that is ripgrep's own test, applied here by a first pass because ripgrep
# searches a file named on its command line even when it looks binary. ripgrep decides with the Unicode tables that are
# built into the pinned binary, so a local run and the Lint job give the same verdict, and jq only turns its JSON into
# the report; no base-system interpreter takes part. Every ripgrep call ignores the personal configuration (--no-config)
# and reads raw bytes (-E none), and every path comes after `--`, so a path that starts with a dash stays a path. xargs
# folds every status from 1 to 125 into 123, so the wrapper below lets a ripgrep status of 1 (no match) through and keeps
# 2 (an error) a failure of the step. jq runs with HOME in the step's temporary directory, so a personal ~/.jq adds
# nothing. A finding is `<path>:<line>:<column>: U+XXXX`, the column counted in characters.
# Strict UTF-8: ripgrep's regex engine never matches an ill-formed byte, so a text file with one would pass the letter pass
# unread. A second pass, inverted, finds the first line that is not well-formed UTF-8 (LATIN_UTF8_LINE); the file is then
# one finding, its letters are not reported, and its allowlist entry is neither used nor called stale, because the file
# must be fixed first. File names: the path list of git ls-files, binaries and symlinks included, goes through the same
# two patterns with the paths as NUL-terminated lines, and a path has no allowlist (rename the file). Every printed path
# is escaped, so the output is ASCII only: a character outside U+0020 to U+007E is written as <U+XXXX>, and a newline in
# a hostile name cannot forge a report line.
# The allowlist (LATIN_ALLOWLIST, an absent file means no exceptions): `#` lines are comments, blank lines are ignored, and
# every other line is a repository path, exactly as git ls-files prints it, then code points `U+XXXX` (four to six
# uppercase hex digits) separated by blanks. Code points, not letters, so a reader sees which letter is allowed and the
# file stays free of the letters it excuses. A listed code point passes in that file only. The step fails on a malformed
# line (a code point above U+10FFFF or a surrogate included), a path listed twice, a code point that the step would not
# flag (ripgrep decides that too: the characters are written to a probe file and the letter pattern runs on it), a path
# that is not a tracked text file and a code point that the file no longer holds, so the list cannot outgrow the tree. The
# jq program parses the allowlist with ASCII bracket classes only, so ripgrep's tables are the only Unicode tables.
latin_rg() {
  xargs -0 -r "$BASH" -c 'rg "$@"; test "$?" -le 1' rg --no-config -a -E none "$@"
}

step_latin_script() {
  (
    work=$(mktemp -d) || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    # Regular files only: ripgrep follows a symlink and descends into a directory named on its command line, and a gitlink
    # or a tracked file missing from the working tree is not a file to read.
    git ls-files -z >"$work/paths" || exit 1
    : >"$work/files" || exit 1
    while IFS= read -r -d '' path; do
      if [[ -f $path && ! -L $path ]]; then printf '%s\0' "$path" >>"$work/files"; fi
    done <"$work/paths"
    latin_rg --files-without-match --null -e '(?-u)\x00' -- <"$work/files" >"$work/text" || exit 1
    latin_rg --json -e "$LATIN_LETTER" -- <"$work/text" >"$work/letters.json" || exit 1
    latin_rg --json -v -e "$LATIN_UTF8_LINE" -- <"$work/text" >"$work/illformed.json" || exit 1
    # The paths are NUL-terminated lines on standard input; a status of 1 means no match.
    rg --no-config -E none --json --null-data -e "$LATIN_LETTER" <"$work/paths" >"$work/path-letters.json" ||
      [[ $? -le 1 ]] || exit 1
    rg --no-config -E none --json --null-data -v -e "$LATIN_UTF8_LINE" <"$work/paths" >"$work/path-illformed.json" ||
      [[ $? -le 1 ]] || exit 1
    allow_file=/dev/null
    if [[ -f $LATIN_ALLOWLIST ]]; then allow_file=$LATIN_ALLOWLIST; fi
    : >"$work/probe.json" || exit 1
    # The quoted heredoc keeps the jq program free of shell expansion. One program serves both runs, so both parse the
    # allowlist with the same definitions.
    cat >"$work/report.jq" <<'JQ'
def ulen: if . < 128 then 1 elif . < 2048 then 2 elif . < 65536 then 3 else 4 end;
def hexdigits: if . == 0 then "" else ((. / 16 | floor) | hexdigits) + "0123456789ABCDEF"[(. % 16):(. % 16) + 1] end;
def codepoint: hexdigits as $h | "U+" + (if ($h | length) < 4 then ("0" * (4 - ($h | length))) + $h else $h end);
def hex2n: reduce explode[] as $c (0; . * 16 + (if $c <= 57 then $c - 48 else $c - 55 end));
def esc: explode | map(if . >= 32 and . <= 126 then [.] else ("<" + codepoint + ">" | explode) end) | add // [] | implode;
def pathof: .text // (.bytes | @base64d);
def first_cp: .match.text | explode | .[0];
def allowlist:
  [
    $allowtext | split("\n") | to_entries[] | {n: (.key + 1), text: .value}
    | select((.text | test("^[ \t]*$") or test("^[ \t]*#")) | not)
    | . as $l
    | ([.text | capture("^(?<path>.*?)[ \t]+(?<cps>U\\+[0-9A-F]{4,6}([ \t]+U\\+[0-9A-F]{4,6})*)[ \t]*$")] | .[0]) as $m
    | if $m == null or $m.path == "" then {n: $l.n, malformed: true}
      else
        ([$m.cps | scan("U\\+([0-9A-F]+)") | .[0] | hex2n]) as $cps
        | if ($cps | any(. > 1114111 or (. >= 55296 and . <= 57343))) then {n: $l.n, malformed: true}
          else {n: $l.n, path: $m.path, cps: $cps}
          end
      end
  ];
def probe: allowlist | map(select(.malformed | not) | .cps[]) | unique | .[] | [.] | implode;
def report:
  allowlist as $entries
  | ($entries | map(select(.malformed | not))) as $valid
  | (reduce $valid[] as $e ({}; if has($e.path) then . else .[$e.path] = $e end)) as $first
  | ([$text | split("\u0000")[] | {key: ., value: true}] | from_entries) as $texts
  | ([$illformed[] | select(.type == "match") | {path: (.data.path | pathof), line: .data.line_number}]
      | group_by(.path) | map({key: .[0].path, value: (map(.line) | min)}) | from_entries) as $ill
  | ([$probe[] | select(.type == "match") | .data.submatches[] | first_cp]) as $flagged
  | ([
      $letters[] | select(.type == "match") | .data as $d | ($d.path | pathof) as $p
      | select($ill | has($p) | not)
      | ([foreach ($d.lines.text | explode)[] as $c (0; . + ($c | ulen); . - ($c | ulen))]) as $offsets
      | $d.submatches[] | .start as $start
      | {path: $p, line: $d.line_number, column: (([$offsets[] | select(. < $start)] | length) + 1), cp: first_cp}
    ]) as $hits
  | ($hits | group_by(.path) | map({key: .[0].path, value: (map(.cp) | unique)}) | from_entries) as $holds
  | ([
      ($hits[] | . as $h | select(($first[$h.path].cps // []) | any(.[]; . == $h.cp) | not)
        | {path, line, column, text: "\(.path | esc):\(.line):\(.column): \(.cp | codepoint)"}),
      ($ill | to_entries[]
        | {
            path: .key,
            line: .value,
            column: 0,
            text: "\(.key | esc):\(.value): not valid UTF-8, so its letters cannot be read"
          }),
      ($pathletters[] | select(.type == "match") | .data as $d | ($d.lines | pathof | rtrimstr("\u0000")) as $p
        | [$d.submatches[] | first_cp] | unique[]
        | {path: $p, line: 0, column: 0, text: "\($p | esc): the path holds \(. | codepoint)"}),
      ($pathill[] | select(.type == "match") | .data.lines | pathof | rtrimstr("\u0000") | . as $p
        | {path: $p, line: 0, column: 0, text: "\($p | esc): the path is not valid UTF-8"})
    ] | sort_by([.path, .line, .column, .text]) | map(.text)) as $findings
  | ([
      $entries[] | . as $e
      | (
          if $e.malformed then "malformed line"
          else
            (
              if $first[$e.path].n != $e.n
              then "\($e.path | esc) is listed twice (first on line \($first[$e.path].n))"
              else empty end
            ),
            (if $texts | has($e.path) | not then "stale entry: \($e.path | esc) is not a tracked text file" else empty end),
            ($e.cps[] as $cp
              | if $flagged | any(.[]; . == $cp) | not then "\($cp | codepoint) is not a letter the step flags"
                elif ($texts | has($e.path)) and ($ill | has($e.path) | not) and (($holds[$e.path] // []) | any(.[]; . == $cp) | not)
                then "stale entry: \($e.path | esc) no longer holds \($cp | codepoint)"
                else empty end)
          end
        ) as $message
      | "\($allow):\($e.n): \($message)"
    ]) as $problems
  | $findings + $problems
  | ., (if length > 0 then
      "hint: every tracked text file is in English (.claude/CLAUDE.md, Constraints); translate the text, or list the code points of test data, a proper name or quoted upstream text under the path of the file in " + $allow + " with the reason (docs/tooling.md#lint)" else empty end)
  | if type == "array" then .[] else . end;
if $mode == "probe" then probe else report end
JQ
    run_jq() {
      HOME=$work jq -n -r --arg mode "$1" --arg allow "$LATIN_ALLOWLIST" --rawfile allowtext "$allow_file" \
        --rawfile text "$work/text" --slurpfile letters "$work/letters.json" \
        --slurpfile illformed "$work/illformed.json" --slurpfile pathletters "$work/path-letters.json" \
        --slurpfile pathill "$work/path-illformed.json" --slurpfile probe "$work/probe.json" -f "$work/report.jq"
    }
    run_jq probe >"$work/probe.txt" || exit 1
    rg --no-config -a -E none --json -e "$LATIN_LETTER" -- "$work/probe.txt" >"$work/probe.json" || [[ $? -le 1 ]] || exit 1
    run_jq report >"$work/report" || exit 1
    if [[ -s $work/report ]]; then
      cat "$work/report"
      exit 1
    fi
  )
}

# Renormalise a copy of the index, never the real one, and fail when that would change anything.
step_eol() {
  if ! $CI_MODE && ! git diff --quiet HEAD --; then
    notice "eol: tracked files differ from HEAD, and the check re-adds the working tree; commit first, then run it"
    STEP_STATE=skipped
    STEP_REASON="tracked files differ from HEAD; commit first"
    return 0
  fi
  # The subshell owns the temporary index, so an interrupt (Ctrl-C, a runner cancellation) removes it as well.
  (
    temp_index=$(mktemp) || exit 1
    trap 'rm -f "$temp_index"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    cp "$(git rev-parse --git-path index)" "$temp_index" || exit 1
    export GIT_INDEX_FILE=$temp_index
    git add --renormalize . && git diff --cached --exit-code --stat
  )
}

step_renovate() {
  renovate-config-validator --strict renovate.json5
}

# No .env exists on the runner and no secret is involved: compose/versions.env supplies the image references and every
# other variable has a default. Fails on an unresolvable include, a missing variable or a schema error.
step_compose() {
  if ! command -v docker >/dev/null 2>&1 || ! docker compose version >/dev/null 2>&1; then
    if $CI_MODE; then
      echo "docker compose is not available, and --ci never skips a step."
      return 1
    fi
    notice "compose: docker or its compose plugin is missing, so the compose files are not validated"
    STEP_STATE=skipped
    STEP_REASON="docker or its compose plugin is missing"
    return 0
  fi
  docker compose config --quiet
}

# Every tracked shell test runs, so a new scripts/**/test-*.sh joins the job without editing the workflow. Each test runs
# in the environment of a GitHub Actions runner: the variables a runner exports to every step are set to decoys, so a
# test that inherits one behaves the same on a workstation as in CI. The step also proves that no test inherits its
# environment into a script of the repository. It starts every test with BASH_ENV pointing at a hook file. bash sources
# that file in every process that inherits it, and `env -i` drops it, so only a script started with a cleared environment
# never loads it. The hook installs a one-shot DEBUG trap: at the first command of the started script the trap removes
# itself and, when the base name of `$0` ends in `.sh` and does not start with `test-`, appends the test and the script to
# a log. A trap that fires at the first command sees the script path on macOS bash 3.2 as well, which has not set `$0` to
# the script yet while it reads BASH_ENV. The step fails when a test fails or the log has a line, and prints one
# `inherited environment: <test> started <script>` line per pair. Limits: the hook sees the scripts that a test starts
# with bash, not scripts started by a script under test, and a test that removes BASH_ENV escapes it (docs/tooling.md,
# Lint section). GH_TOKEN and GITHUB_TOKEN are never decoyed: no test sees a token.
step_shell_tests() {
  (
    work=$(mktemp -d) || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    hook=$work/bash-env-hook
    log=$work/inherited-environment.log
    tests=$work/tests.list
    failed=0
    # The hook is written from a quoted heredoc, because the trap text holds the `$0` that bash expands at run time. With
    # extdebug a non-zero status of a DEBUG trap would skip the command, so the trap ends with `:`.
    cat >"$hook" <<'HOOK'
trap 'trap - DEBUG; case ${0##*/} in test-*) ;; *.sh) { printf "%s %s\n" "${LINT_HOOK_TEST-}" "$0" >>"${LINT_HOOK_LOG-/dev/null}"; } 2>/dev/null ;; esac; :' DEBUG
HOOK
    : >"$log" || exit 1
    mkdir "$work/runner-temp" || exit 1
    for name in output step-summary env path state; do
      : >"$work/github-$name" || exit 1
    done
    git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' >"$tests" || exit 1
    # The list comes in on descriptor 3 and a test reads an empty standard input, so no test can consume the list.
    while IFS= read -r -d '' -u 3 test; do
      env GITHUB_ACTIONS=true CI=true GITHUB_REPOSITORY=decoy/inherited \
        GITHUB_SHA=fedcba9876543210fedcba9876543210fedcba98 GITHUB_BASE_REF=decoy-base GITHUB_HEAD_REF=decoy-head \
        GITHUB_EVENT_NAME=decoy-event GITHUB_OUTPUT="$work/github-output" GITHUB_STEP_SUMMARY="$work/github-step-summary" \
        GITHUB_ENV="$work/github-env" GITHUB_PATH="$work/github-path" GITHUB_STATE="$work/github-state" \
        RUNNER_TEMP="$work/runner-temp" JAVA_HOME="$work/no-java" \
        BASH_ENV="$hook" LINT_HOOK_LOG="$log" LINT_HOOK_TEST="$test" bash "$test" </dev/null || failed=1
    done 3<"$tests"
    if [[ -s $log ]]; then
      failed=1
      echo "shell-tests: a shell test started a script of the repository with an inherited environment."
      echo "A test starts every script it runs with env -i and an explicit allowlist (docs/tooling.md#lint):"
      while IFS= read -r line; do
        script=${line#* }
        case $script in
        "$ROOT"/*) script=${script#"$ROOT"/} ;;
        esac
        printf 'inherited environment: %s started %s\n' "${line%% *}" "$script"
      done <"$log" | sort -u
    fi
    exit "$failed"
  )
}

# resolve_token: GH_TOKEN, then GITHUB_TOKEN, then `gh auth token`, into TOKEN. Only the zizmor step passes it on.
resolve_token() {
  TOKEN=${GH_TOKEN:-${GITHUB_TOKEN:-}}
  if [[ -z $TOKEN ]] && command -v gh >/dev/null 2>&1; then
    TOKEN=$(gh auth token 2>/dev/null || true)
  fi
}

# preflight: the selected steps need their binaries; fail before any step runs, and say how to get them.
preflight() {
  local id bins bin missing=()
  for id in "${SELECTED[@]}"; do
    bins=$(binary_of "$id")
    for bin in $bins; do
      if ! command -v "$bin" >/dev/null 2>&1; then missing+=("$bin"); fi
    done
  done
  if [[ ${#missing[@]} -eq 0 ]]; then return 0; fi
  echo "lint.sh: missing tool(s) for the selected steps: ${missing[*]}" >&2
  echo "  fix: mise install" >&2
  echo "  then run the script through mise, so the pinned tools are on PATH: mise x -- scripts/lint.sh" >&2
  return 1
}

# run_step <id>: runs one step, prints its result line and records it.
run_step() {
  local id=$1 start=$SECONDS status=0 result seconds
  STEP_STATE=''
  STEP_REASON=''
  if [[ ${GITHUB_ACTIONS:-} == true ]]; then echo "::group::$id"; fi
  echo "==> $id"
  "step_${id//-/_}" || status=$?
  seconds=$((SECONDS - start))
  if [[ $status -ne 0 ]]; then
    result=failed
    COUNT_FAILED=$((COUNT_FAILED + 1))
    FAILED_STEPS+=("$id")
  elif [[ $STEP_STATE == skipped ]]; then
    result=skipped
    COUNT_SKIPPED=$((COUNT_SKIPPED + 1))
    NOTES+=("skipped $id: $STEP_REASON")
  elif [[ $STEP_STATE == partial ]]; then
    result=partial
    COUNT_PARTIAL=$((COUNT_PARTIAL + 1))
    NOTES+=("partial $id: $STEP_REASON")
  else
    result=passed
    COUNT_PASSED=$((COUNT_PASSED + 1))
  fi
  case $result in
  passed) printf 'ok    %s (%ss)\n' "$id" "$seconds" ;;
  failed) printf 'fail  %s (%ss)\n' "$id" "$seconds" ;;
  *) printf '%s %s (%ss)\n' "$result" "$id" "$seconds" ;;
  esac
  if [[ ${GITHUB_ACTIONS:-} == true ]]; then
    echo "::endgroup::"
    if [[ $result == failed ]]; then echo "::error title=lint::$id failed"; fi
    if [[ -n ${GITHUB_STEP_SUMMARY:-} ]]; then printf '| %s | %s | %s |\n' "$id" "$result" "$seconds" >>"$GITHUB_STEP_SUMMARY"; fi
  fi
}

summarise() {
  local total=${#SELECTED[@]} noun=steps i
  if [[ $total -eq 1 ]]; then noun=step; fi
  echo
  echo "lint summary: $total $noun, $COUNT_PASSED passed, $COUNT_FAILED failed, $COUNT_SKIPPED skipped, $COUNT_PARTIAL partial"
  for ((i = 0; i < ${#NOTES[@]}; i++)); do
    echo "  ${NOTES[$i]}"
  done
  if [[ ${#EXCLUDED[@]} -gt 0 ]]; then
    echo "  excluded by --skip: ${EXCLUDED[*]}"
  fi
  if [[ $COUNT_FAILED -gt 0 ]]; then
    echo "lint: failed steps: ${FAILED_STEPS[*]}"
  elif [[ $((COUNT_SKIPPED + COUNT_PARTIAL)) -gt 0 ]]; then
    echo "lint: PARTIAL run, not equivalent to the CI Lint job; run it with a token, docker and a clean tree for the full check"
  else
    echo "lint: all selected steps passed"
  fi
}

main() {
  local arg id list=false print_tools=false
  while [[ $# -gt 0 ]]; do
    arg=$1
    shift
    case $arg in
    --ci) CI_MODE=true ;;
    --list) list=true ;;
    --print-tools) print_tools=true ;;
    --skip)
      if [[ $# -eq 0 ]]; then die_usage "--skip needs a step id"; fi
      if ! is_step "$1"; then die_usage "unknown step to skip: $1"; fi
      EXCLUDED+=("$1")
      shift
      ;;
    --help | -h)
      usage
      return 0
      ;;
    -*) die_usage "unknown step or option: $arg" ;;
    *)
      if ! is_step "$arg"; then die_usage "unknown step or option: $arg"; fi
      SELECTED+=("$arg")
      ;;
    esac
  done
  if $list; then
    printf '%s\n' "${STEP_IDS[@]}"
    return 0
  fi
  if $print_tools; then
    echo "${MISE_TOOLS[*]}"
    return 0
  fi

  if [[ ${#EXCLUDED[@]} -gt 0 && ${#SELECTED[@]} -gt 0 ]]; then
    die_usage "--skip runs every step but the named ones and cannot be combined with step arguments"
  fi

  # The steps run in CI order, whatever the order of the arguments.
  if [[ ${#EXCLUDED[@]} -gt 0 ]]; then
    for id in "${STEP_IDS[@]}"; do
      if ! is_excluded "$id"; then SELECTED+=("$id"); fi
    done
    if [[ ${#SELECTED[@]} -eq 0 ]]; then die_usage "--skip excludes every step"; fi
  elif [[ ${#SELECTED[@]} -eq 0 ]]; then
    SELECTED=("${STEP_IDS[@]}")
  else
    local ordered=()
    for id in "${STEP_IDS[@]}"; do
      if is_selected "$id"; then ordered+=("$id"); fi
    done
    SELECTED=("${ordered[@]}")
  fi

  cd "$ROOT"
  preflight || return 1
  # Read the token only for zizmor, then drop it from the environment whatever the selection, so that no tool inherits it.
  if is_selected zizmor; then resolve_token; fi
  unset GH_TOKEN GITHUB_TOKEN
  if [[ ${#EXCLUDED[@]} -gt 0 ]]; then
    notice "excluded by --skip: ${EXCLUDED[*]}; this run does not cover them"
  fi
  if [[ ${GITHUB_ACTIONS:-} == true && -n ${GITHUB_STEP_SUMMARY:-} ]]; then
    printf '| Step | Result | Seconds |\n| --- | --- | --- |\n' >>"$GITHUB_STEP_SUMMARY"
  fi
  for id in "${SELECTED[@]}"; do
    run_step "$id"
  done
  summarise
  if [[ $COUNT_FAILED -gt 0 ]]; then return 1; fi
  return 0
}

main "$@"
