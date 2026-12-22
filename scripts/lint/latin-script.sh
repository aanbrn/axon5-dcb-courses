#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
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
# The step needs rg, jq and git.
#
# Usage: latin-script.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 no finding, 1 a finding or the check cannot run, 2 usage error.
set -euo pipefail

# The allowlist of the latin-script step: per repository path, the code points that the file may hold.
readonly LATIN_ALLOWLIST=governance/latin-script-allowlist.txt
# A letter (Unicode category L) whose Script is none of Latin, Common and Inherited, as a ripgrep class intersection.
readonly LATIN_LETTER='[\p{L}&&[^\p{sc=Latin}\p{sc=Common}\p{sc=Inherited}]]'
# A well-formed UTF-8 line over raw bytes (RFC 3629, Unicode Table 3-7): no overlong form, no surrogate, nothing above U+10FFFF.
readonly LATIN_UTF8_LINE='(?-u)^(?:[\x00-\x7F]|[\xC2-\xDF][\x80-\xBF]|\xE0[\xA0-\xBF][\x80-\xBF]|[\xE1-\xEC\xEE\xEF][\x80-\xBF]{2}|\xED[\x80-\x9F][\x80-\xBF]|\xF0[\x90-\xBF][\x80-\xBF]{2}|[\xF1-\xF3][\x80-\xBF]{3}|\xF4[\x80-\x8F][\x80-\xBF]{2})*$'

latin_rg() {
  xargs -0 -r "$BASH" -c 'rg "$@"; test "$?" -le 1' rg --no-config -a -E none "$@"
}

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: latin-script.sh <work-dir>" >&2
    exit 2
  fi
  local work=$1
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
}

main "$@" || exit
