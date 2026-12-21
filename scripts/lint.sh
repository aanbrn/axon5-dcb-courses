#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Runs the checks of the CI Lint job over every tracked file (ADR-0036). The Lint job runs it
# with `--ci`; developers run `mise x -- scripts/lint.sh` before a push. Every step runs
# even when an earlier one failed, and the run ends with one summary. Nothing is installed or changed: the script calls
# the tools by their bare names, as `scripts/format-staged.sh` does, and never calls mise.
#
# Usage: lint.sh [--ci] [--list] [--print-tools] [--help] [--skip step]... [step...]
#   --ci           the Lint job's mode: no step is ever skipped by a fallback, and a missing GitHub token fails the
#                  zizmor step
#   --skip step    run every step except this one (repeatable; not combined with step arguments). The second workflow
#                  step of the Lint job uses it to leave zizmor out (ADR-0036). The excluded step is named in the
#                  output and in the summary, also under --ci.
#   --list         print the step ids, one per line, in the order they run
#   --print-tools  print the mise tool ids the Lint job installs (a test keeps them equal to its `install_args`)
#   --help         print this text
#   step...        run only these steps, always in the order below (default: all of them)
# Steps, in CI order: actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-tracking
# skill-mapping claude-md claude-md-citations link-cycles eol renovate compose shell-tests.
# The latin-script step fails on every letter that is not in the Latin script, in the content of every tracked text file
# and in every tracked path (see step_latin_script). governance/latin-script-allowlist.txt lists the exceptions, per file and per code point.
# The claude-tracking step fails on a file under .claude/skills/ that git does not track (GSD's own skills aside), on a
# tracked skill directory without its tracked SKILL.md, and on a file under .claude/ that is tracked although .gitignore
# ignores it. The exceptions of .gitignore are the one list of tracked .claude/ files (ADR-0014, ADR-0043). The step reads
# only the .gitignore files of the repository, so a pattern of .git/info/exclude or of a core.excludesFile changes
# nothing, and it needs no tool from mise (see step_claude_tracking).
# The skill-mapping step fails on a skill that git tracks under .claude/skills/ and that no list of `agent_skills` in
# .planning/config.json names and governance/unmapped-skills.txt does not list, on an entry of that list that names no
# tracked skill or a mapped one, on an entry without a reason, and on an input that it cannot read. The `agent_skills`
# decision of ADR-0004 owns the rule. The step needs jq and git (see step_skill_mapping).
# The claude-md step fails when a section of .claude/CLAUDE.md between GSD markers differs from what the pinned GSD
# writes from its current sources (see step_claude_md). It needs node and the GSD installation of the checkout, or of its
# main checkout in a linked worktree; the Lint job fetches the pinned release in a workflow step of its own.
# The claude-md-citations step fails when a tracked file under .claude/skills/ quotes the name of a section or rule of the
# hand-written part of .claude/CLAUDE.md, and prints the file, line and name of each quote (see
# step_claude_md_citations). It needs no tool from mise. ADR-0029 decides the rule and what counts as a citation.
# The link-cycles step fails when the links between the Markdown artifacts of the repository form a cycle, and prints
# each cycle with the file and line of every link in it (see step_link_cycles). It needs no tool from mise: it lists the
# tracked files with git and reads them with mktemp, awk, sort and sed (POSIX awk, so BSD and GNU alike). ADR-0029
# defines what a link is, which artifacts there are and which files are records.
# The renovate step runs renovate-config-validator and then checks every prBodyNotes entry of renovate.json5: a note
# must say "Ask Claude Code" and must name no command in a code span (see step_renovate). It needs no tool beyond the
# validator.
# The shell-tests step runs every tracked shell test with the variables of a GitHub Actions runner set to decoys. It fails
# when a test fails, and also when a test passes but starts a script of the repository with an inherited environment: it
# prints one `inherited environment: <test> started <script>` line for each such start (see step_shell_tests).
# Local fallbacks: on a developer machine some steps fall back instead of failing, and the summary names each one; the
# Local fallbacks bullet of docs/tooling.md lists them and their conditions.
# The token: zizmor alone receives a GitHub token, locally and in CI. ADR-0036 decides how no other tool gets one.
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
readonly STEP_IDS=(actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-tracking skill-mapping
  claude-md claude-md-citations link-cycles eol renovate compose shell-tests)
# The mise tool ids of the Lint job's `install_args`, in its order (scripts/test-lint.sh compares them).
readonly MISE_TOOLS=(aqua:rhysd/actionlint zizmor shellcheck editorconfig-checker python uv pipx:reuse npm:renovate typos vale
  aqua:BurntSushi/ripgrep jq)
# The allowlist of the latin-script step: per repository path, the code points that the file may hold.
readonly LATIN_ALLOWLIST=governance/latin-script-allowlist.txt
# A letter (Unicode category L) whose Script is none of Latin, Common and Inherited, as a ripgrep class intersection.
readonly LATIN_LETTER='[\p{L}&&[^\p{sc=Latin}\p{sc=Common}\p{sc=Inherited}]]'
# A well-formed UTF-8 line over raw bytes (RFC 3629, Unicode Table 3-7): no overlong form, no surrogate, nothing above U+10FFFF.
readonly LATIN_UTF8_LINE='(?-u)^(?:[\x00-\x7F]|[\xC2-\xDF][\x80-\xBF]|\xE0[\xA0-\xBF][\x80-\xBF]|[\xE1-\xEC\xEE\xEF][\x80-\xBF]{2}|\xED[\x80-\x9F][\x80-\xBF]|\xF0[\x90-\xBF][\x80-\xBF]{2}|[\xF1-\xF3][\x80-\xBF]{3}|\xF4[\x80-\x8F][\x80-\xBF]{2})*$'

# The claude-md step: the file it checks, the pin of the GSD that writes it, the generator inside the GSD installation,
# and the package name that the installation must report.
readonly CLAUDE_MD=.claude/CLAUDE.md
readonly GSD_PIN_FILE=governance/gsd-version
readonly GSD_TOOLS=.claude/gsd-core/bin/gsd-tools.cjs
readonly GSD_PACKAGE=@opengsd/gsd-core
# The sections that generate-claude-md writes, and the profile section that it adds when a file has none.
readonly CLAUDE_MD_SECTIONS=(project stack conventions architecture skills workflow profile)
# The directories in which generate-claude-md looks for project skills.
readonly CLAUDE_MD_SKILL_DIRS=(.claude/skills .agents/skills .cursor/skills .github/skills .codex/skills)
# GSD writes and prunes the skill directories whose names start with this prefix, so they are never project content: the
# claude-md and claude-tracking steps both leave them out.
readonly GSD_SKILL_PREFIX=gsd-
# The directory of the project skills, with the trailing slash that the claude-tracking step strips from listed paths.
readonly CLAUDE_SKILLS_DIR=.claude/skills/
# The two inputs of the skill-mapping step besides the index: the configuration whose `agent_skills` maps GSD agents to
# skills (ADR-0004), and the governed list of the tracked skills that it maps to no agent, each with its reason.
readonly SKILL_MAPPING_CONFIG=.planning/config.json
readonly SKILL_MAPPING_LIST=governance/unmapped-skills.txt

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
  skill-mapping) echo jq ;;
  claude-md) echo node jq ;;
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

# Every step below that existed on 2026-12-10 holds the command that the Lint job ran as a separate workflow step then,
# adapted only where the script needs it (the local fallbacks, the token handling and the cleanup of the eol step). The
# steps latin-script, claude-tracking, skill-mapping, claude-md, claude-md-citations and link-cycles did not exist then.
# A function that an `if` condition calls runs without errexit, so each multi-command step chains with && or returns its
# status explicitly.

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
    work=$(mktemp -d "${TMPDIR:-/tmp}/latin-script.XXXXXX") || exit 1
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

# The claude-tracking step. The exceptions of .gitignore are the one list of the tracked .claude/ files, the project
# skills included (ADR-0014, ADR-0043), so the step judges the index against them and nothing else. It makes three
# checks and reports every finding of all three in one run:
# (a) a file under .claude/ that is tracked although .gitignore ignores it, which is a file added with `git add -f`;
# (b) a file under .claude/skills/ that git does not track, ignored or not, grouped by its top-level directory, with the
#     directories of GSD's own skills (GSD_SKILL_PREFIX) left out;
# (c) a top-level directory of .claude/skills/ with a tracked file but no tracked SKILL.md.
# Only the .gitignore files of the repository decide: the step passes --exclude-per-directory=.gitignore and never
# --exclude-standard, so .git/info/exclude and a core.excludesFile of the machine change nothing. Git lists the paths
# sorted, so the paths of one directory follow each other and no associative array is needed (bash 3.2). Paths come
# NUL-separated, and a control character in a printed path becomes a question mark, so a file name cannot forge a line.

# claude_tracking_safe <path>: the path for a message, with every control character replaced by a question mark.
claude_tracking_safe() {
  printf '%s' "$1" | tr '[:cntrl:]' '?'
}

# claude_tracking_untracked <directory> <files>: the finding of check (b); the files are relative to the directory.
claude_tracking_untracked() {
  echo "claude-tracking: $(claude_tracking_safe "$CLAUDE_SKILLS_DIR$1") holds files that git does not track: $(claude_tracking_safe "$2")"
  echo "  commit them, and for a new skill first add its exception to .gitignore once the author has admitted it (ADR-0043); or delete them"
}

# claude_tracking_no_skill_md <directory>: the finding of check (c).
claude_tracking_no_skill_md() {
  local shown
  shown=$(claude_tracking_safe "$CLAUDE_SKILLS_DIR$1")
  echo "claude-tracking: $shown has tracked files but no tracked SKILL.md"
  echo "  commit its SKILL.md, or untrack the directory with git rm -r --cached -- $shown and drop its exception from .gitignore"
}

# claude_tracking_check <work directory>: prints the findings, returns 1 when there is one or a git listing failed.
claude_tracking_check() {
  local work=$1 findings=0 path rel dir file group files has_skill_md shown
  # Each listing goes to a file first, so that a failing git is a failure and not an empty list.
  git ls-files -z --cached --ignored --exclude-per-directory=.gitignore -- .claude/ >"$work/forced" || return 1
  git ls-files -z --others -- "$CLAUDE_SKILLS_DIR" >"$work/untracked" || return 1
  git ls-files -z --cached -- "$CLAUDE_SKILLS_DIR" >"$work/tracked" || return 1

  while IFS= read -r -d '' path; do
    shown=$(claude_tracking_safe "$path")
    echo "claude-tracking: $shown is tracked, but .gitignore ignores it"
    echo "  untrack it with git rm --cached -- $shown, or, when ADR-0014 or ADR-0043 records its admission, add its exception to .gitignore"
    findings=$((findings + 1))
  done <"$work/forced"

  group=''
  files=''
  while IFS= read -r -d '' path; do
    rel=${path#"$CLAUDE_SKILLS_DIR"}
    dir=${rel%%/*}
    case $dir in "$GSD_SKILL_PREFIX"*) continue ;; esac
    file=${rel#*/}
    if [[ $dir == "$group" ]]; then
      files="$files, $file"
      continue
    fi
    if [[ -n $group ]]; then
      claude_tracking_untracked "$group" "$files"
      findings=$((findings + 1))
    fi
    group=$dir
    files=$file
  done <"$work/untracked"
  if [[ -n $group ]]; then
    claude_tracking_untracked "$group" "$files"
    findings=$((findings + 1))
  fi

  group=''
  has_skill_md=false
  while IFS= read -r -d '' path; do
    rel=${path#"$CLAUDE_SKILLS_DIR"}
    # A tracked file directly under .claude/skills/ is no skill directory.
    if [[ $rel != */* ]]; then continue; fi
    dir=${rel%%/*}
    if [[ $dir != "$group" ]]; then
      if [[ -n $group && $has_skill_md == false ]]; then
        claude_tracking_no_skill_md "$group"
        findings=$((findings + 1))
      fi
      group=$dir
      has_skill_md=false
    fi
    if [[ $rel == "$dir/SKILL.md" ]]; then has_skill_md=true; fi
  done <"$work/tracked"
  if [[ -n $group && $has_skill_md == false ]]; then
    claude_tracking_no_skill_md "$group"
    findings=$((findings + 1))
  fi

  [[ $findings -eq 0 ]]
}

step_claude_tracking() {
  (
    work=$(mktemp -d "${TMPDIR:-/tmp}/claude-tracking.XXXXXX") || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    claude_tracking_check "$work"
  )
}

# The skill-mapping step. A skill reaches a GSD agent only through `agent_skills` of .planning/config.json, so every
# skill that git tracks under .claude/skills/ is either mapped there or listed in governance/unmapped-skills.txt with the
# reason that no agent loads it; the `agent_skills` decision of ADR-0004 owns the rule. A tracked skill is a directory
# directly under .claude/skills/ whose SKILL.md git tracks. A skill is mapped when a list of `agent_skills` holds
# `.claude/skills/<name>`, with or without a trailing slash, and every other string, such as a `global:` plugin skill,
# names no tracked skill and is ignored. The step reports, each with the fix:
# (a) a tracked skill that is neither mapped nor listed, sorted by name;
# (b) a list entry that names no tracked skill, or a mapped one, because its reason would be false;
# (c) a list entry without a reason: the reason is the comment lines directly above the entry, or above the run of
#     entries it belongs to, and a blank line ends it.
# A missing or unreadable input fails the step, so a check that reads nothing cannot pass. Every listing goes to a file
# first, so that a failing git or jq is a failure and not an empty list, and a control character in a printed name
# becomes a question mark, so a name cannot forge a line. Paths come NUL-separated, and bash 3.2 and the restricted PATH
# of the tests allow no comm or uniq.

# skill_mapping_jq_program: prints every string of every list of `agent_skills`, one per line; a missing `agent_skills`
# key means that nothing is mapped, and any other shape than an object of string arrays is an error.
skill_mapping_jq_program() {
  cat <<'JQ'
(.agent_skills // {})
| if type != "object" then error("agent_skills is not an object") else . end
| to_entries[]
| .key as $agent
| .value
| if type == "array" and all(.[]; type == "string") then .[] else error("agent_skills of " + $agent + " is not an array of strings") end
JQ
}

# skill_mapping_list_awk_program: prints `<reason>\t<line>\t<name>` for every entry of the list, where the reason is 1
# when a comment line stands directly above the entry or above the run of entries it belongs to, and 0 after a blank line
# or at the top of the file. It writes the bare names to the file named by the variable `names`.
skill_mapping_list_awk_program() {
  cat <<'AWK'
/^[ \t]*$/ { reason = 0; next }
/^[ \t]*#/ { reason = 1; next }
{
  name = $0
  sub(/^[ \t]+/, "", name)
  sub(/[ \t]+$/, "", name)
  printf "%d\t%d\t%s\n", reason, NR, name
  print name > names
}
AWK
}

# skill_mapping_check <work directory>: prints the findings, returns 1 when there is one or an input cannot be read.
skill_mapping_check() {
  local work=$1 findings=0 tab path rel name reason line shown
  tab=$(printf '\t')
  if [[ ! -f $SKILL_MAPPING_CONFIG ]]; then
    echo "skill-mapping: $SKILL_MAPPING_CONFIG is missing"
    return 1
  fi
  if [[ ! -f $SKILL_MAPPING_LIST ]]; then
    echo "skill-mapping: $SKILL_MAPPING_LIST is missing"
    return 1
  fi

  git ls-files -z --cached -- ":(glob)${CLAUDE_SKILLS_DIR}*/SKILL.md" >"$work/tracked" || return 1
  : >"$work/skills" || return 1
  while IFS= read -r -d '' path; do
    if [[ $path == *$'\n'* ]]; then
      echo "skill-mapping: a tracked path under $CLAUDE_SKILLS_DIR holds a newline, which the step cannot report; rename the file"
      return 1
    fi
    rel=${path#"$CLAUDE_SKILLS_DIR"}
    printf '%s\n' "${rel%/SKILL.md}" >>"$work/skills" || return 1
  done <"$work/tracked"
  LC_ALL=C sort -u -o "$work/skills" "$work/skills" || return 1

  skill_mapping_jq_program >"$work/mapped.jq" || return 1
  # HOME is the work directory, so that no ~/.jq of the machine is read.
  if ! HOME=$work jq -r -f "$work/mapped.jq" "$SKILL_MAPPING_CONFIG" >"$work/mapped" 2>"$work/jq.err"; then
    echo "skill-mapping: cannot read agent_skills of $SKILL_MAPPING_CONFIG"
    LC_ALL=C tr '\000-\010\013-\037\177' '?' <"$work/jq.err" | sed 's/^/  /'
    return 1
  fi
  awk -v dir="$CLAUDE_SKILLS_DIR" '
    index($0, dir) == 1 {
      n = substr($0, length(dir) + 1)
      sub(/\/$/, "", n)
      if (n != "" && index(n, "/") == 0) print n
    }' "$work/mapped" | LC_ALL=C sort -u >"$work/mapped-names" || return 1

  : >"$work/listed" || return 1
  skill_mapping_list_awk_program >"$work/list.awk" || return 1
  awk -v names="$work/listed" -f "$work/list.awk" "$SKILL_MAPPING_LIST" >"$work/entries" || return 1

  while IFS= read -r name; do
    if grep -Fxq -- "$name" "$work/mapped-names" || grep -Fxq -- "$name" "$work/listed"; then continue; fi
    echo "skill-mapping: $(claude_tracking_safe "$CLAUDE_SKILLS_DIR$name") is mapped to no agent and not listed in $SKILL_MAPPING_LIST"
    echo "  map it in agent_skills of $SKILL_MAPPING_CONFIG and of governance/gsd-config-policy.json, or list it in $SKILL_MAPPING_LIST under the reason that no agent loads it (ADR-0004)"
    findings=$((findings + 1))
  done <"$work/skills"

  while IFS=$tab read -r reason line name; do
    shown=$(claude_tracking_safe "$name")
    if ! grep -Fxq -- "$name" "$work/skills"; then
      echo "skill-mapping: $SKILL_MAPPING_LIST:$line: $shown is not a tracked skill"
      echo "  remove the entry"
      findings=$((findings + 1))
    elif grep -Fxq -- "$name" "$work/mapped-names"; then
      echo "skill-mapping: $SKILL_MAPPING_LIST:$line: $shown is mapped in agent_skills of $SKILL_MAPPING_CONFIG"
      echo "  remove the entry, or the mapping from both configuration files"
      findings=$((findings + 1))
    fi
    if [[ $reason -eq 0 ]]; then
      echo "skill-mapping: $SKILL_MAPPING_LIST:$line: $shown has no reason"
      echo "  write the reason in comment lines directly above the entry"
      findings=$((findings + 1))
    fi
  done <"$work/entries"

  [[ $findings -eq 0 ]]
}

step_skill_mapping() {
  (
    work=$(mktemp -d "${TMPDIR:-/tmp}/skill-mapping.XXXXXX") || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    skill_mapping_check "$work"
  )
}

# The claude-md step. The sections of .claude/CLAUDE.md between GSD markers are written by `generate-claude-md` from
# .planning/PROJECT.md, the codebase map under .planning/codebase/ and the project skills, and agents read them at the
# start of every session, so each must say what its source says. The step regenerates the file into a temporary copy,
# which never replaces the real one, and fails when any section differs from the committed text, the start marker
# (its `source:` value) included. It names the section, prints a diff and says where the text belongs. There is no list
# of expected differences. The Developer Profile section is compared with the placeholder that GSD writes when a file has
# none (the copy is made without it), because a generated profile describes a person and the repository holds none.
# Text outside the markers is not compared.
# The generator is the one of the GSD installation of the checkout, or, in a linked worktree that has none, of its main
# checkout. The text depends on the GSD release, so the step proves with `runtime-identity` that the installation is
# @opengsd/gsd-core at the version in governance/gsd-version, and node runs under `env -i` with PATH, HOME and an empty
# GSD_HOME of its own, so that no user-level GSD state (a defaults file, GSD_RUNTIME, GSD_WORKSTREAM) changes the text. The
# step fails, locally and under --ci and never skips, when a source is missing (the generator then falls back to a
# placeholder text), the generator fails, is missing or is of another version, the markers are malformed, a section is on
# one side only, or an untracked skill would change the Project Skills table here and not in CI (docs/tooling.md#lint).

# claude_md_where <section>: where the text of a section belongs.
claude_md_where() {
  case $1 in
  project) echo ".planning/PROJECT.md (its title and the sections What This Is, Core Value and Constraints)" ;;
  stack) echo ".planning/codebase/STACK.md" ;;
  conventions) echo ".planning/codebase/CONVENTIONS.md" ;;
  architecture) echo ".planning/codebase/ARCHITECTURE.md" ;;
  skills) echo "the description in the front matter of each skill's SKILL.md" ;;
  workflow) echo "GSD's built-in text, which this repository cannot edit" ;;
  profile) echo "GSD's placeholder, because a generated profile describes a person and stays out of the repository" ;;
  *) echo "not a section of generate-claude-md" ;;
  esac
}

# claude_md_source <section>: the file that generate-claude-md reads for a section.
claude_md_source() {
  case $1 in
  project) echo .planning/PROJECT.md ;;
  stack) echo .planning/codebase/STACK.md ;;
  conventions) echo .planning/codebase/CONVENTIONS.md ;;
  architecture) echo .planning/codebase/ARCHITECTURE.md ;;
  skills) echo "a SKILL.md in one of the skill directories" ;;
  *) echo "none" ;;
  esac
}

# claude_md_node <GSD_HOME> <node arguments>...: node, in an environment of PATH, HOME and the given GSD_HOME only.
claude_md_node() {
  env -i PATH="$PATH" HOME="${HOME-}" GSD_HOME="$1" node "${@:2}"
}

# claude_md_awk_program: a POSIX awk program (no three-argument match) that splits a file at its GSD markers and writes
# every section, from its start marker line to its end marker line, to the file dir/<name>. A marker is a whole line, so a
# marker mentioned inside a sentence is none. When the variable outside names a file, it also writes every line outside
# the sections to that file, the marker lines never. It fails, naming the label of the file and the line, on a start
# marker inside a section, a second section of the same name, an end marker without a start marker or of another section,
# and a section without an end.
claude_md_awk_program() {
  cat <<'AWK'
function name_of(text) {
  sub(/^<!-- GSD:/, "", text)
  sub(/-(start|end).*$/, "", text)
  return text
}
function fail(line, message) {
  printf "claude-md: %s:%d: %s\n", label, line, message
  failed = 1
  exit 1
}
/^<!-- GSD:[a-z]+-start( .*)? -->$/ {
  name = name_of($0)
  if (current != "") {
    fail(NR, "section " name " starts inside section " current ", which started on line " opened " and has no end marker")
  }
  if (name in seen) {
    fail(NR, "section " name " appears twice, first on line " seen[name])
  }
  current = name
  opened = NR
  seen[name] = NR
  print > (dir "/" name)
  next
}
/^<!-- GSD:[a-z]+-end -->$/ {
  name = name_of($0)
  if (current == "") {
    fail(NR, "end marker of section " name " has no start marker")
  }
  if (name != current) {
    fail(NR, "end marker of section " name " inside section " current)
  }
  print > (dir "/" name)
  close(dir "/" name)
  current = ""
  next
}
current != "" { print > (dir "/" current) }
current == "" && outside != "" { print > outside }
END {
  if (!failed && current != "") {
    fail(opened, "section " current " has no end marker")
  }
}
AWK
}

# claude_md_sections <file> <directory> <label> [<outside file>]: splits a file into its sections, one file per section in
# the directory. The program is written next to the directory, inside the step's temporary directory. The optional
# fourth argument is a file that receives the lines outside the sections; without it nothing is written there.
claude_md_sections() {
  claude_md_awk_program >"$2.awk" || return 1
  awk -v dir="$2" -v label="$3" -v outside="${4-}" -f "$2.awk" "$1"
}

# claude_md_check <work directory>: the whole step; prints what is wrong and returns 1, or prints one line and returns 0.
claude_md_check() {
  local work=$1 pin tools common main_root identity package version skill dir path name names known k status action
  local fallback left right message diff_text count=0 failures=0

  if [[ ! -f $CLAUDE_MD ]]; then
    echo "claude-md: $CLAUDE_MD is missing"
    echo "  create it with: node $GSD_TOOLS generate-claude-md"
    return 1
  fi
  if [[ ! -f $GSD_PIN_FILE ]]; then
    echo "claude-md: $GSD_PIN_FILE is missing; it holds the version of the GSD that writes $CLAUDE_MD"
    return 1
  fi
  pin=$(<"$GSD_PIN_FILE")
  if [[ ! $pin =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "claude-md: $GSD_PIN_FILE must hold one plain version such as 1.24.0"
    return 1
  fi

  tools=$PWD/$GSD_TOOLS
  if [[ ! -f $tools ]]; then
    tools=''
    common=$(git rev-parse --path-format=absolute --git-common-dir 2>/dev/null) || common=''
    main_root=${common%/.git}
    if [[ $main_root != "$common" && -f $main_root/$GSD_TOOLS ]]; then
      tools=$main_root/$GSD_TOOLS
      notice "claude-md: no GSD installation in this checkout, using the GSD of the main checkout: $tools"
    fi
  fi
  if [[ -z $tools ]]; then
    echo "claude-md: no GSD installation found: $GSD_TOOLS is missing here and in the main checkout"
    echo "  install the pinned release: npx -y $GSD_PACKAGE@$pin --claude --local"
    echo "  the CI Lint job provides it in the workflow step \"Fetch the pinned GSD for the claude-md check\""
    return 1
  fi

  mkdir "$work/gsd-home" "$work/committed" "$work/generated" || return 1
  if ! identity=$(claude_md_node "$work/gsd-home" "$tools" runtime-identity --raw 2>"$work/identity.err"); then
    echo "claude-md: runtime-identity of $tools failed:"
    sed 's/^/  /' "$work/identity.err"
    return 1
  fi
  package=$(printf '%s' "$identity" | jq -r '.packageName // ""' 2>/dev/null) || package=''
  version=$(printf '%s' "$identity" | jq -r '.version // ""' 2>/dev/null) || version=''
  if [[ $package != "$GSD_PACKAGE" || $version != "$pin" ]]; then
    echo "claude-md: $tools is ${package:-an unknown package} ${version:-of an unknown version}, but $GSD_PIN_FILE pins $pin"
    echo "  reinstall the pinned release: npx -y $GSD_PACKAGE@$pin --claude --local"
    return 1
  fi

  # The generator lists every skill directory that holds a SKILL.md, tracked or not, except those that
  # GSD_SKILL_PREFIX names.
  for dir in "${CLAUDE_MD_SKILL_DIRS[@]}"; do
    [[ -d $dir ]] || continue
    for skill in "$dir"/*/; do
      skill=${skill%/}
      [[ -d $skill && ! -L $skill && -f $skill/SKILL.md ]] || continue
      case ${skill##*/} in "$GSD_SKILL_PREFIX"*) continue ;; esac
      if ! git ls-files --error-unmatch -- "$skill/SKILL.md" >/dev/null 2>&1; then
        echo "claude-md: the skill $skill/SKILL.md is not tracked by git; it would enter the Project Skills table here and not in CI"
        echo "  commit it, or move it out of the skill directories"
        failures=$((failures + 1))
      fi
    done
  done
  if [[ $failures -gt 0 ]]; then return 1; fi

  claude_md_sections "$CLAUDE_MD" "$work/committed" "$CLAUDE_MD" || return 1
  # The copy has no profile section, so the generator supplies the placeholder that the committed section must equal.
  awk '/^<!-- GSD:profile-start( .*)? -->$/ { skip = 1 } !skip { print } /^<!-- GSD:profile-end -->$/ { skip = 0 }' \
    "$CLAUDE_MD" >"$work/copy.md" || return 1
  status=0
  claude_md_node "$work/gsd-home" "$tools" generate-claude-md --output "$work/copy.md" \
    >"$work/report.json" 2>"$work/generate.err" || status=$?
  if [[ $status -ne 0 ]]; then
    echo "claude-md: generate-claude-md failed (exit $status):"
    sed 's/^/  /' "$work/generate.err"
    return 1
  fi
  if ! action=$(jq -er '.action' "$work/report.json" 2>/dev/null) ||
    ! fallback=$(jq -r '(.sections_fallback // [])[]' "$work/report.json" 2>/dev/null); then
    echo "claude-md: generate-claude-md printed no JSON report"
    return 1
  fi
  if [[ $action != updated ]]; then
    echo "claude-md: generate-claude-md reported action $action instead of updated"
    jq -r '.reason // empty' "$work/report.json" 2>/dev/null | sed 's/^/  /'
    return 1
  fi
  if [[ -n $fallback ]]; then
    while IFS= read -r name; do
      echo "claude-md: section $name fell back to GSD's placeholder text because its source is missing: $(claude_md_source "$name")"
    done <<<"$fallback"
    return 1
  fi
  claude_md_sections "$work/copy.md" "$work/generated" "generate-claude-md output" || return 1

  # Every section of the known set and every section that either file holds, once and in alphabetical order.
  names=$(
    {
      printf '%s\n' "${CLAUDE_MD_SECTIONS[@]}"
      for path in "$work/committed"/* "$work/generated"/*; do
        if [[ -e $path ]]; then echo "${path##*/}"; fi
      done
    } | sort -u
  )
  while IFS= read -r name; do
    known=false
    for k in "${CLAUDE_MD_SECTIONS[@]}"; do
      if [[ $k == "$name" ]]; then known=true; fi
    done
    left=$work/committed/$name
    right=$work/generated/$name
    if [[ ! -e $left && ! -e $right ]]; then continue; fi
    if ! $known || [[ ! -e $right ]]; then
      message="is not generated by generate-claude-md"
      right=/dev/null
    elif [[ ! -e $left ]]; then
      message="is missing from $CLAUDE_MD"
      left=/dev/null
    else
      message="differs from what generate-claude-md writes"
    fi
    if diff_text=$(diff -u -L "$CLAUDE_MD" -L generate-claude-md "$left" "$right"); then
      count=$((count + 1))
      continue
    fi
    echo "claude-md: section $name $message"
    printf '%s\n' "$diff_text"
    echo "where it belongs: $(claude_md_where "$name")"
    failures=$((failures + 1))
  done <<<"$names"
  if [[ $failures -gt 0 ]]; then
    echo "hint: text between the GSD markers is written only by generate-claude-md; put a project rule outside the markers or change the source of the section, then run node $GSD_TOOLS generate-claude-md (docs/tooling.md#lint)"
    return 1
  fi
  echo "claude-md: $count sections equal what generate-claude-md writes (GSD $pin)"
}

step_claude_md() {
  (
    # The template names TMPDIR, which a mktemp without a template ignores on macOS.
    work=$(mktemp -d "${TMPDIR:-/tmp}/claude-md.XXXXXX") || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    claude_md_check "$work"
  )
}

# The claude-md-citations step. .claude/CLAUDE.md is loaded into every session, so a project skill never cites one of its
# rules or sections. ADR-0029 owns that rule and the contract of the check: what a name is, what counts as a citation and
# when the step fails. The code below reads the names from the lines of .claude/CLAUDE.md outside the GSD markers, as the
# claude-md splitter delimits them, so it keeps no list, and looks for each name in straight double quotes in every
# tracked file under .claude/skills/, paragraph by paragraph. The report prints paths, line numbers and names only, never
# file contents, and every line of it starts with the prefix of the step.

# claude_md_citations_names_awk_program: prints the heading texts and bold openings of a Markdown text, one per line.
claude_md_citations_names_awk_program() {
  cat <<'AWK'
function emit(text) {
  sub(/^[ \t]+/, "", text)
  sub(/[ \t]+$/, "", text)
  if (text != "") print text
}
{
  line = $0
  level = 0
  while (substr(line, level + 1, 1) == "#") level++
  if (level >= 1 && level <= 6 && substr(line, level + 1, 1) ~ /^[ \t]$/) {
    text = substr(line, level + 2)
    sub(/[ \t]+$/, "", text)
    k = length(text)
    while (k > 0 && substr(text, k, 1) == "#") k--
    if (k < length(text) && (k == 0 || substr(text, k, 1) ~ /^[ \t]$/)) text = substr(text, 1, k)
    emit(text)
    next
  }
  if (substr(line, 1, 2) == "- ") line = substr(line, 3)
  if (substr(line, 1, 2) != "**") next
  rest = substr(line, 3)
  stop = index(rest, "**")
  if (stop == 0) next
  text = substr(rest, 1, stop - 1)
  if (text ~ /[.:]$/) text = substr(text, 1, length(text) - 1)
  emit(text)
}
AWK
}

# claude_md_citations_awk_program: reads the names file, then one skill file, and prints `<line>\t<name>` for every
# occurrence of a name enclosed in straight double quotes. The line is the one on which the opening quote stands.
claude_md_citations_awk_program() {
  cat <<'AWK'
function locate(pos,   k) {
  for (k = lines; k >= 1; k--) if (starts[k] <= pos) return numbers[k]
  return numbers[1]
}
function flush(   i, quoted, from, hit) {
  if (lines == 0) return
  for (i = 1; i <= count; i++) {
    quoted = "\"" names[i] "\""
    from = 1
    while ((hit = index(substr(text, from), quoted)) > 0) {
      hit += from - 1
      printf "%d\t%s\n", locate(hit), names[i]
      from = hit + length(quoted)
    }
  }
  text = ""
  lines = 0
}
FNR == NR { if ($0 != "") names[++count] = $0; next }
/^[ \t]*$/ { flush(); next }
{
  line = $0
  sub(/^[ \t]+/, "", line)
  lines++
  starts[lines] = (lines > 1) ? length(text) + 2 : 1
  numbers[lines] = FNR
  text = (lines > 1) ? text " " line : line
}
END { flush() }
AWK
}

# claude_md_citations_check <work directory>: the whole step; prints what is wrong and returns 1, or prints one line and
# returns 0.
claude_md_citations_check() {
  local work=$1 path tab line name count found=0 files=0
  tab=$(printf '\t')
  if [[ ! -f $CLAUDE_MD ]]; then
    echo "claude-md-citations: $CLAUDE_MD is missing, so the step has no names to look for"
    return 1
  fi
  mkdir "$work/sections" || return 1
  : >"$work/hand.md" || return 1
  if ! claude_md_sections "$CLAUDE_MD" "$work/sections" "$CLAUDE_MD" "$work/hand.md"; then
    echo "claude-md-citations: cannot split $CLAUDE_MD at its GSD markers"
    return 1
  fi
  claude_md_citations_names_awk_program >"$work/names.awk" || return 1
  awk -f "$work/names.awk" "$work/hand.md" | sort -u >"$work/names" || return 1
  count=$(wc -l <"$work/names" | tr -d ' ') || return 1
  if [[ $count -eq 0 ]]; then
    echo "claude-md-citations: no section or rule name outside the GSD markers of $CLAUDE_MD, so the step would check nothing"
    return 1
  fi

  # The list is written to a file first, so that a failing git fails the step instead of giving an empty list.
  git ls-files -z -- "$CLAUDE_SKILLS_DIR" >"$work/paths" || return 1
  claude_md_citations_awk_program >"$work/citations.awk" || return 1
  while IFS= read -r -d '' path; do
    if [[ $path == *$'\n'* ]]; then
      echo "claude-md-citations: a tracked path under $CLAUDE_SKILLS_DIR holds a newline, which the step cannot report; rename the file"
      return 1
    fi
    if [[ ! -f $path || -L $path ]]; then continue; fi
    files=$((files + 1))
    awk -f "$work/citations.awk" "$work/names" "$path" | sort -t "$tab" -k1,1n -k2,2 >"$work/found" || return 1
    while IFS=$tab read -r line name; do
      echo "claude-md-citations: $path:$line: \"$name\" names a section or rule of $CLAUDE_MD"
      found=$((found + 1))
    done <"$work/found"
  done <"$work/paths"
  if [[ $found -gt 0 ]]; then
    echo "claude-md-citations: citations: $found; every session loads $CLAUDE_MD, so a skill states its own step or cites the ADR that owns the rule (ADR-0029)"
    return 1
  fi
  echo "claude-md-citations: no citation of $CLAUDE_MD in $CLAUDE_SKILLS_DIR (names: $count, files: $files)"
}

step_claude_md_citations() {
  (
    work=$(mktemp -d "${TMPDIR:-/tmp}/claude-md-citations.XXXXXX") || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    export LC_ALL=C
    claude_md_citations_check "$work"
  )
}

# The link-cycles step. Low coupling and high cohesion for every repository artifact (ADR-0029) need dependencies that
# point one way, so the step builds the graph of links between the Markdown artifacts of the tracked tree and fails on a
# cycle. An artifact is a tracked Markdown file, except that a skill directory (.claude/skills/<name>/ with a tracked
# SKILL.md) is one artifact. A link is one of three forms, resolved to an artifact (self links dropped):
#   1. a Markdown link target, inline `](target)` or a reference definition `[label]: target`, without its #anchor, URL
#      schemes and anchor-only targets skipped, a leading / meaning the repository root. The target is read as in
#      CommonMark: the <...> form may hold spaces, an unescaped ( ) pair is part of a bare target, a title may follow,
#      and %XX escapes are decoded;
#   2. a code span that is only a path with a / in it, ending in .md (and perhaps an #anchor), read from the repository
#      root first and then from the directory of the source; a bare file name is no link, because several tracked files
#      share one (README.md);
#   3. a code span that is only the name of a skill, or any occurrence of .claude/skills/<name> in a line.
# Plain-text citations (ADR-0013, D-16, a date) match no form. Fenced code blocks are not read, because no reader sees
# a link there: a fence opens with three or more backticks or tildes, indented by up to three spaces, and closes with at
# least as many of the same character, as in CommonMark. In .claude/CLAUDE.md the lines between GSD markers are
# skipped, as the claude-md step delimits them: their sources own that text (ADR-0028); a start marker with no end marker
# fails the step, because it would hide every later line. The step reads the whole tracked
# tree. The only path list is the record class below: a record stays an artifact, so a link into it counts as a
# dependency, and the step reads no link out of it, because a link out of a record is a citation of its reason. ADR-0029
# owns the class; a change of it amends the ADR and this list together. A path with a newline fails the step, because the
# lists below hold one path per line. The report prints paths and line numbers only, never file contents. Tarjan's
# algorithm runs in POSIX awk: `tsort` differs between BSD and GNU, and neither names the link that closes a loop.

# link_cycles_is_record <path>: whether the file is a record (ADR-0029): the ADRs, the upstream records and the Event
# Modeling pages, the planning history, the milestone audits (a file directly under .planning/) and the requirements.
link_cycles_is_record() {
  case $1 in
  docs/adr/* | docs/upstream/* | docs/event-model/*) return 0 ;;
  .planning/phases/* | .planning/quick/* | .planning/todos/* | .planning/debug/*) return 0 ;;
  .planning/spikes/* | .planning/seeds/* | .planning/research/* | .planning/notes/*) return 0 ;;
  .planning/RETROSPECTIVE.md | .planning/knowledge-reconciliation.md | .planning/REQUIREMENTS.md) return 0 ;;
  .planning/*-MILESTONE-AUDIT.md) [[ ${1#.planning/} != */* ]] ;;
  *) return 1 ;;
  esac
}

# link_cycles_extract_awk_program: reads the lists named by the variables md (tracked Markdown files), skills (skill
# names) and sources (the files to read), and prints one line per link: from, to, file and line, separated by tabs.
link_cycles_extract_awk_program() {
  cat <<'AWK'
function norm(p,   n, i, seg, m, out) {
  n = split(p, parts, "/")
  m = 0
  for (i = 1; i <= n; i++) {
    seg = parts[i]
    if (seg == "" || seg == ".") continue
    if (seg == "..") {
      if (m == 0) return ""
      m--
      continue
    }
    m++
    stk[m] = seg
  }
  out = ""
  for (i = 1; i <= m; i++) out = out (i > 1 ? "/" : "") stk[i]
  return out
}
function dirname_of(p,   k) {
  k = length(p)
  while (k > 0 && substr(p, k, 1) != "/") k--
  if (k > 1) return substr(p, 1, k - 1)
  return ""
}
function art(p,   rest, k, name) {
  if (p == "") return ""
  if (substr(p, 1, 15) == ".claude/skills/") {
    rest = substr(p, 16)
    k = index(rest, "/")
    name = (k > 0) ? substr(rest, 1, k - 1) : rest
    if (name in skill) return ".claude/skills/" name "/"
  }
  if (p in mdset) return p
  return ""
}
function emit(to) {
  if (to == "" || to == cur_owner) return
  if ((to SUBSEP cur_file SUBSEP cur_line) in seen) return
  seen[to, cur_file, cur_line] = 1
  printf "%s\t%s\t%s\t%d\n", cur_owner, to, cur_file, cur_line
}
function rel(p) {
  return norm(cur_dir == "" ? p : cur_dir "/" p)
}
function unpct(t,   out, k, h) {
  out = ""
  while ((k = index(t, "%")) > 0) {
    h = toupper(substr(t, k + 1, 2))
    if (h in hexchar) {
      out = out substr(t, 1, k - 1) hexchar[h]
      t = substr(t, k + 3)
    } else {
      out = out substr(t, 1, k)
      t = substr(t, k + 1)
    }
  }
  return out t
}
function title_end(s, i,   open, closer, c, n) {
  open = substr(s, i, 1)
  closer = (open == "(") ? ")" : open
  n = length(s)
  for (i++; i <= n; i++) {
    c = substr(s, i, 1)
    if (c == "\\") i++
    else if (c == closer) return i
  }
  return 0
}
function dest_of(s, inline,   n, i, c, d, depth) {
  dest_ok = 0
  dest_end = 0
  n = length(s)
  i = 1
  while (substr(s, i, 1) == " " || substr(s, i, 1) == "\t") i++
  d = ""
  if (substr(s, i, 1) == "<") {
    for (i++; i <= n; i++) {
      c = substr(s, i, 1)
      if (c == "\\" && i < n && index(PUNCT, substr(s, i + 1, 1)) > 0) {
        i++
        d = d substr(s, i, 1)
      } else if (c == "<") return ""
      else if (c == ">") break
      else d = d c
    }
    if (i > n) return ""
    i++
  } else {
    depth = 0
    for (; i <= n; i++) {
      c = substr(s, i, 1)
      if (c == "\\" && i < n && index(PUNCT, substr(s, i + 1, 1)) > 0) {
        i++
        d = d substr(s, i, 1)
        continue
      }
      if (c == " " || c == "\t") break
      if (c == "(") depth++
      else if (c == ")") {
        if (depth == 0) break
        depth--
      }
      d = d c
    }
    if (depth != 0) return ""
  }
  if (inline) {
    while (substr(s, i, 1) == " " || substr(s, i, 1) == "\t") i++
    c = substr(s, i, 1)
    if (c == "\"" || c == "'" || c == "(") {
      i = title_end(s, i)
      if (i == 0) return ""
      i++
      while (substr(s, i, 1) == " " || substr(s, i, 1) == "\t") i++
    }
    if (substr(s, i, 1) != ")") return ""
    dest_end = i
  }
  dest_ok = 1
  return d
}
function mdlink(t,   k, p) {
  k = index(t, "#")
  if (k > 0) t = substr(t, 1, k - 1)
  k = index(t, "?")
  if (k > 0) t = substr(t, 1, k - 1)
  if (t == "") return
  if (t ~ /^[A-Za-z][A-Za-z0-9+.-]*:/) return
  t = unpct(t)
  if (substr(t, 1, 1) == "/") p = norm(substr(t, 2))
  else p = rel(t)
  emit(art(p))
}
function span(c,   p, k, a) {
  if (c in skill) {
    emit(".claude/skills/" c "/")
    return
  }
  p = c
  k = index(p, "#")
  if (k > 0) p = substr(p, 1, k - 1)
  if (p ~ /[ \t]/ || index(p, "/") == 0 || p !~ /\.md$/) return
  a = art(norm(p))
  if (a == "") a = art(rel(p))
  emit(a)
}
function linelinks(line,   rest, t, c, name, k) {
  rest = line
  while ((k = index(rest, "](")) > 0) {
    rest = substr(rest, k + 2)
    t = dest_of(rest, 1)
    if (dest_ok) {
      rest = substr(rest, dest_end + 1)
      mdlink(t)
    }
  }
  if (line ~ /^[ \t]*\[[^]]*\]:[ \t]*[^ \t]/) {
    t = line
    sub(/^[ \t]*\[[^]]*\]:[ \t]*/, "", t)
    t = dest_of(t, 0)
    if (dest_ok) mdlink(t)
  }
  rest = line
  while (match(rest, /`[^`]+`/)) {
    c = substr(rest, RSTART + 1, RLENGTH - 2)
    rest = substr(rest, RSTART + RLENGTH)
    span(c)
  }
  rest = line
  while (match(rest, /\.claude\/skills\/[A-Za-z0-9_.-]+/)) {
    name = substr(rest, RSTART + 15, RLENGTH - 15)
    rest = substr(rest, RSTART + RLENGTH)
    while (substr(name, length(name), 1) == ".") name = substr(name, 1, length(name) - 1)
    if (name in skill) emit(".claude/skills/" name "/")
  }
}
function fence_line(line,   i, n, ch) {
  i = 0
  while (i < 3 && substr(line, i + 1, 1) == " ") i++
  ch = substr(line, i + 1, 1)
  if (ch != "`" && ch != "~") return ""
  n = 0
  while (substr(line, i + n + 1, 1) == ch) n++
  if (n < 3) return ""
  fence_n = n
  fence_rest = substr(line, i + n + 1)
  return ch
}
function scan(f,   line, hidden, opened, guard, fence, fence_len, ch) {
  cur_file = f
  cur_owner = art(f)
  cur_dir = dirname_of(f)
  cur_line = 0
  hidden = 0
  fence = ""
  guard = (f == ".claude/CLAUDE.md")
  while ((getline line < f) > 0) {
    cur_line++
    if (guard) {
      if (hidden) {
        if (line ~ /^<!-- GSD:[a-z]+-end -->$/) hidden = 0
        continue
      }
      if (line ~ /^<!-- GSD:[a-z]+-start( .*)? -->$/) {
        hidden = 1
        opened = cur_line
        continue
      }
    }
    ch = fence_line(line)
    if (fence != "") {
      if (ch == fence && fence_n >= fence_len && fence_rest ~ /^[ \t]*$/) fence = ""
      continue
    }
    if (ch != "" && !(ch == "`" && index(fence_rest, "`") > 0)) {
      fence = ch
      fence_len = fence_n
      continue
    }
    linelinks(line)
  }
  close(f)
  # An unclosed marker would hide every later line without a word, so it fails the step.
  if (hidden) print "link-cycles: " f ":" opened " opens a GSD marker that no end marker closes, so the step cannot tell which lines are generated" > problems
}
BEGIN {
  PUNCT = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~"
  for (n = 1; n < 256; n++) hexchar[sprintf("%02X", n)] = sprintf("%c", n)
  while ((getline line < md) > 0) mdset[line] = 1
  while ((getline line < skills) > 0) skill[line] = 1
  while ((getline path < sources) > 0) scan(path)
}
AWK
}

# link_cycles_components_awk_program: reads the links (from, to, file, line, tabs) on standard input, finds the strongly
# connected components with Tarjan's algorithm and writes to the file named by cyc one line per link inside a component
# of two or more artifacts: its smallest member, its size, from, to, file and line. It writes to the file named by stats
# the number of links (one per target, file and line), of dependencies (distinct pairs of artifacts), of artifacts with
# a link and of cycles.
link_cycles_components_awk_program() {
  cat <<'AWK'
function note(v) {
  if (!(v in known)) {
    known[v] = 1
    V++
    nodes[V] = v
  }
}
function visit(v,   k, w, u) {
  counter++
  idx[v] = counter
  low[v] = counter
  sp++
  stack[sp] = v
  onstack[v] = 1
  for (k = 1; k <= deg[v]; k++) {
    w = adj[v, k]
    if (!(w in idx)) {
      visit(w)
      if (low[w] < low[v]) low[v] = low[w]
    } else if (onstack[w]) {
      if (idx[w] < low[v]) low[v] = idx[w]
    }
  }
  if (low[v] == idx[v]) {
    ncomp++
    do {
      u = stack[sp]
      sp--
      onstack[u] = 0
      comp[u] = ncomp
      csize[ncomp]++
      if (!(ncomp in cmin) || ("" u) < ("" cmin[ncomp])) cmin[ncomp] = u
    } while (u != v)
  }
}
BEGIN { FS = "\t" }
{
  n++
  ef[n] = $1
  et[n] = $2
  eloc[n] = $3
  eline[n] = $4
  if (!(($1, $2) in pair)) {
    pair[$1, $2] = 1
    E++
    deg[$1]++
    adj[$1, deg[$1]] = $2
    note($1)
    note($2)
  }
}
END {
  for (i = 1; i <= V; i++) if (!(nodes[i] in idx)) visit(nodes[i])
  for (c = 1; c <= ncomp; c++) if (csize[c] > 1) K++
  printf "" > cyc
  for (i = 1; i <= n; i++) {
    c = comp[ef[i]]
    if (c == comp[et[i]] && csize[c] > 1) printf "%s\t%d\t%s\t%s\t%s\t%d\n", cmin[c], csize[c], ef[i], et[i], eloc[i], eline[i] > cyc
  }
  close(cyc)
  printf "%d %d %d %d\n", n, E, V, K > stats
  close(stats)
}
AWK
}

# link_cycles_report_awk_program: reads the links of the cycles sorted by component, from, to, file and line, and prints
# each cycle with one line per link between two of its artifacts.
link_cycles_report_awk_program() {
  cat <<'AWK'
function flush() {
  if (from != "") print "  " from " -> " to ":" locs
  from = ""
}
BEGIN { FS = "\t" }
{
  if ($1 != cur) {
    flush()
    cur = $1
    print "cycle of " $2 " artifacts:"
  }
  if ($3 != from || $4 != to) {
    flush()
    from = $3
    to = $4
    locs = ""
  }
  locs = locs " " $5 ":" $6
}
END { flush() }
AWK
}

# link_cycles_count <number> <singular> <plural>: the number with its noun in the right form.
link_cycles_count() {
  if [[ $1 -eq 1 ]]; then echo "$1 $2"; else echo "$1 $3"; fi
}

# link_cycles_check <work directory>: the whole step; prints what is wrong and returns 1, or prints one line and returns 0.
link_cycles_check() {
  local work=$1 path links edges artifacts cycles tab
  tab=$(printf '\t')
  git ls-files -z >"$work/paths" || return 1
  : >"$work/md" || return 1
  : >"$work/sources" || return 1
  while IFS= read -r -d '' path; do
    if [[ $path != *.md ]]; then continue; fi
    if [[ $path == *$'\n'* ]]; then
      echo "link-cycles: a tracked Markdown path holds a newline, which the step cannot read; rename the file"
      return 1
    fi
    if [[ ! -f $path || -L $path ]]; then continue; fi
    printf '%s\n' "$path" >>"$work/md"
    if ! link_cycles_is_record "$path"; then printf '%s\n' "$path" >>"$work/sources"; fi
  done <"$work/paths"
  sed -n 's|^\.claude/skills/\([^/]*\)/SKILL\.md$|\1|p' "$work/md" >"$work/skills" || return 1
  link_cycles_extract_awk_program >"$work/extract.awk" || return 1
  link_cycles_components_awk_program >"$work/components.awk" || return 1
  link_cycles_report_awk_program >"$work/report.awk" || return 1
  awk -v md="$work/md" -v skills="$work/skills" -v sources="$work/sources" -v problems="$work/problems" \
    -f "$work/extract.awk" </dev/null >"$work/links.tsv" || return 1
  if [[ -s $work/problems ]]; then
    cat "$work/problems"
    return 1
  fi
  awk -v cyc="$work/cycles.tsv" -v stats="$work/stats" -f "$work/components.awk" <"$work/links.tsv" || return 1
  read -r links edges artifacts cycles <"$work/stats" || return 1
  if [[ $cycles -eq 0 ]]; then
    # One link is a target on a line; a dependency is a pair of artifacts, however many links join it.
    echo "link-cycles: $(link_cycles_count "$edges" dependency dependencies) from $(link_cycles_count "$links" link links)" \
      "between $(link_cycles_count "$artifacts" artifact artifacts), no cycle"
    return 0
  fi
  sort -t "$tab" -k1,1 -k3,3 -k4,4 -k5,5 -k6,6n "$work/cycles.tsv" >"$work/sorted.tsv" || return 1
  awk -f "$work/report.awk" <"$work/sorted.tsv" || return 1
  echo "link-cycles: $cycles cycle(s); keep the link that uses what the other artifact owns and drop the one that only mentions it (ADR-0029)"
  return 1
}

step_link_cycles() {
  (
    work=$(mktemp -d "${TMPDIR:-/tmp}/link-cycles.XXXXXX") || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    export LC_ALL=C
    link_cycles_check "$work"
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
    temp_index=$(mktemp "${TMPDIR:-/tmp}/eol-index.XXXXXX") || exit 1
    trap 'rm -f "$temp_index"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    cp "$(git rev-parse --git-path index)" "$temp_index" || exit 1
    export GIT_INDEX_FILE=$temp_index
    git add --renormalize . && git diff --cached --exit-code --stat
  )
}

# The renovate step runs the config validator and then checks every pull request note of renovate.json5. A note is an
# entry of a prBodyNotes array, and Renovate copies it into the body of every pull request that its rule matches. That
# body is data that an agent reads while it takes in an update, so a note names the kind of update, tells a person to
# ask Claude Code and holds no step of its own: the update-dependencies skill, section "Steps per kind of update", owns
# that rule, and the check enforces it. Each note must contain the text "Ask Claude Code" and must name no command in a
# code span: a span names a command when it holds a blank and is not a setting of the form `word = word`, starts with
# ./, ../ or a slash (a slash command), or ends in .sh. The check is awk and not node because the Lint job and the shell
# tests run it without node, and because it never evaluates the data file: it reads the lines of renovate.json5 and
# fails closed on every form it cannot read, which is any prBodyNotes that does not start a line as `prBodyNotes: [`, a
# string that is not double-quoted or does not end on its line, a comment after a value, an array that never closes,
# and a note whose backticks do not pair up. Limit: a command written in plain words, outside a code span, is not
# detected; this repository writes every command in a code span. The awk is POSIX (no gawk extension), because macOS
# and the Lint job run different awks.

# renovate_notes_awk_program: the awk program of the note check. It is given the variables label (the file name for the
# messages), findings (the file that receives one line per finding) and stats (the file that receives the count of notes
# and the count of findings).
renovate_notes_awk_program() {
  cat <<'AWK'
function finding(line, message) {
  printf "%s:%d: %s\n", label, line, message >> findings
  failures++
}
function is_command(span) {
  if (span ~ /[ \t]/ && span !~ /^[A-Za-z0-9_]+ = [A-Za-z0-9_]+$/) { return 1 }
  if (span ~ /^(\.\/|\.\.\/|\/)/) { return 1 }
  if (span ~ /\.sh$/) { return 1 }
  return 0
}
function check_note(line, note,   parts, n, k) {
  notes++
  if (index(note, "Ask Claude Code") == 0) {
    finding(line, "the pull request note does not say \"Ask Claude Code\"")
  }
  n = split(note, parts, "`")
  if (n % 2 == 0) {
    finding(line, "cannot read the pull request note: its backticks do not pair up")
    return
  }
  for (k = 2; k <= n; k += 2) {
    if (is_command(parts[k])) {
      finding(line, "the pull request note names the command `" parts[k] "`")
    }
  }
}
function unreadable(line, why) {
  finding(line, "cannot read prBodyNotes: " why)
  in_array = 0
}
function scan_array(s, line,   i, n, c, note, closed, tail) {
  n = length(s)
  i = 1
  while (i <= n) {
    c = substr(s, i, 1)
    if (c == " " || c == "\t") {
      i++
      continue
    }
    if (c == "\"") {
      if (need_separator) {
        unreadable(line, "a comma is missing before this string")
        return
      }
      note = ""
      closed = 0
      i++
      while (i <= n) {
        c = substr(s, i, 1)
        if (c == "\\") {
          if (i == n) { break }
          c = substr(s, i + 1, 1)
          note = note ((c == "\"" || c == "\\") ? c : "\\" c)
          i += 2
          continue
        }
        if (c == "\"") {
          closed = 1
          i++
          break
        }
        note = note c
        i++
      }
      if (!closed) {
        unreadable(line, "a string does not end on its line")
        return
      }
      check_note(line, note)
      need_separator = 1
      continue
    }
    if (c == ",") {
      if (!need_separator) {
        unreadable(line, "a comma stands where a string is expected")
        return
      }
      need_separator = 0
      i++
      continue
    }
    if (c == "]") {
      in_array = 0
      tail = substr(s, i + 1)
      sub(/^[ \t]*,?[ \t]*/, "", tail)
      if (tail != "") { unreadable(line, "text follows the closing bracket") }
      return
    }
    unreadable(line, "only double-quoted strings and commas are read, not '" c "'")
    return
  }
}
/^[ \t]*\/\// { next }
in_array { scan_array($0, NR); next }
index($0, "prBodyNotes") > 0 {
  if ($0 ~ /^[ \t]*prBodyNotes:[ \t]*\[/) {
    rest = $0
    sub(/^[ \t]*prBodyNotes:[ \t]*\[/, "", rest)
    in_array = 1
    need_separator = 0
    opened = NR
    scan_array(rest, NR)
  } else {
    finding(NR, "cannot read prBodyNotes here: only a line that starts with `prBodyNotes: [` is read")
  }
}
END {
  if (in_array) { finding(opened, "cannot read prBodyNotes: the array is not closed before the end of the file") }
  printf "%d %d\n", notes + 0, failures + 0 >> stats
}
AWK
}

# renovate_notes_check: the whole check over renovate.json5 in the current directory; prints what is wrong and returns
# 1, or prints one line and returns 0. A missing file and a failed awk are failures, never zero notes.
renovate_notes_check() {
  (
    # The template names TMPDIR, which a mktemp without a template ignores on macOS.
    work=$(mktemp -d "${TMPDIR:-/tmp}/renovate-notes.XXXXXX") || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    if [[ ! -r renovate.json5 ]]; then
      echo "renovate: renovate.json5 is missing or unreadable, so its pull request notes cannot be checked"
      exit 1
    fi
    : >"$work/findings" || exit 1
    : >"$work/stats" || exit 1
    renovate_notes_awk_program >"$work/notes.awk" || exit 1
    if ! LC_ALL=C awk -v label=renovate.json5 -v findings="$work/findings" -v stats="$work/stats" \
      -f "$work/notes.awk" renovate.json5; then
      echo "renovate: the pull request note check failed to read renovate.json5"
      exit 1
    fi
    if ! read -r notes failures <"$work/stats" || [[ ! $notes =~ ^[0-9]+$ || ! $failures =~ ^[0-9]+$ ]]; then
      echo "renovate: the pull request note check printed no result"
      exit 1
    fi
    if [[ $failures -gt 0 ]]; then
      cat "$work/findings"
      echo "renovate: $failures finding(s) in the pull request notes; the note rule is the one of the" \
        "update-dependencies skill, section \"Steps per kind of update\" (ADR-0048)"
      exit 1
    fi
    noun=notes
    if [[ $notes -eq 1 ]]; then noun=note; fi
    echo "renovate: $notes pull request $noun checked; each says \"Ask Claude Code\" and names no command"
  )
}

# Both checks run on every call, and each exit status is kept, because run_step calls the step with errexit off and a
# later success must not hide an earlier failure.
step_renovate() {
  local validator_status=0 notes_status=0
  renovate-config-validator --strict renovate.json5 || validator_status=$?
  renovate_notes_check || notes_status=$?
  if [[ $validator_status -ne 0 || $notes_status -ne 0 ]]; then return 1; fi
  return 0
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
    work=$(mktemp -d "${TMPDIR:-/tmp}/shell-tests.XXXXXX") || exit 1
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
