#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The link-anchors step. A relative Markdown link that names a heading (`page.md#a-heading`, or `#a-heading` for the
# file itself) must name a heading that its target has, because GitHub opens such a page at its top without a word when
# the anchor is wrong.
#
# Files: every tracked Markdown file that is a regular file, records and the generated sections of .claude/CLAUDE.md
# included, because a reader opens those on GitHub as well. A tracked path with a newline or a tab fails the step, because
# the lists below hold one path per line and tab-separated fields. The YAML front matter (a first line `---` up to the
# next `---` line), fenced code blocks and code spans (a backtick run up to the next run of the same length on the line)
# are not read, neither for links nor for headings.
#
# Links: an inline link is a `](` that closes a `[` still open in the same paragraph, the lines since the last blank line,
# fence line, heading or end of the front matter (a backslash-escaped bracket does not count), with its destination read
# as CommonMark reads it; a reference definition is a line `[label]: destination` with up to three leading spaces. The
# step checks a destination that holds `#` and has no URL scheme. The part before `#`, without a `?query` and with `%XX`
# decoded, names the target: empty means the file itself, a leading / the repository root, anything else the directory of
# the file, with `..` resolved. The part after `#`, with `%XX` decoded, is the anchor. A target that does not end in .md
# is skipped, because a line anchor such as `#L12` of a source file names no heading. An empty anchor is skipped.
#
# Anchors: the slugs that GitHub gives the ATX headings of the target (one to six `#` after at most three spaces, then a
# space or the line end; a closing run of `#` after a space is not text), as github-slugger computes them: the text as
# GitHub renders it (a code span keeps its content verbatim, a link or an image keeps its text, a `_` delimiter of an
# emphasis is dropped, blanks at both ends are trimmed), lowercased, without the characters that are no letter, mark,
# number or connector punctuation (Unicode categories L, M, N, Pc), space or hyphen, and with a hyphen for each space.
# The second heading with the same slug gets `-1`, the third `-2`.
#
# Tools: POSIX awk, with the Markdown reading of scripts/lib/markdown-links.awk that link-cycles shares, writes the
# headings and the links into tab-separated files. jq computes the slugs and compares, because it knows the Unicode
# categories and POSIX awk does not. jq lowercases ASCII only, so a slug that holds a letter outside ASCII matches an
# anchor without regard to case, and an anchor that holds an uppercase letter never resolves. jq runs with HOME in the
# step's temporary directory, so a personal ~/.jq adds nothing.
#
# Limits: these are not read as GitHub reads them, so the step can miss a broken anchor or report one that resolves:
# setext headings, HTML anchors (`<a id>`, `<a name>`), inline HTML, character references and reference-style links in a
# heading, headings inside a block quote or a list item, a code span that crosses a line break, a link destination on the
# line after its `](`, a fence indented by more than three spaces or inside a block quote, and an indented code block or
# an HTML comment, whose links are read as text.
#
# Output: every line of the step starts with `link-anchors: `, so no path or anchor starts a log line, and every control
# character (C0, C1 and DEL) of a printed path or anchor is written as <U+XXXX>, so a hostile file name or anchor cannot
# forge a log line or a workflow command. One line per finding, sorted by source path, line and anchor.
#
# Usage: link-anchors.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 no broken anchor, 1 a broken anchor or the check cannot run, 2 usage error.
set -euo pipefail
export LC_ALL=C

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
readonly SCRIPT_DIR

# The Markdown reading that link-cycles shares. Loaded from beside the directory of this script, never from the linted
# tree, as the first program that awk reads.
readonly MARKDOWN_LIB=$SCRIPT_DIR/../lib/markdown-links.awk
if [[ ! -f $MARKDOWN_LIB || ! -r $MARKDOWN_LIB ]]; then
  echo "link-anchors: cannot load scripts/lib/markdown-links.awk" >&2
  exit 1
fi

# link_anchors_extract_awk_program: reads the files named by the list of the variable sources and writes to the file of
# links_out one line per link with an anchor (source, line, target, anchor) and to the file of headings_out one line per
# ATX heading (file, text), both separated by tabs.
link_anchors_extract_awk_program() {
  cat <<'AWK'
function run_at(s, i,   n) {
  n = 0
  while (substr(s, i + n, 1) == "`") n++
  return n
}
# close_at: the position of the next run of exactly len backticks from i on, or 0.
function close_at(s, i, len,   k, n) {
  while ((k = index(substr(s, i), "`")) > 0) {
    i += k - 1
    n = run_at(s, i)
    if (n == len) return i
    i += n
  }
  return 0
}
# In the text of a heading, an underscore that is not an emphasis delimiter is written as \001 and other punctuation that
# must not count as syntax as \002; jq restores the first and drops the second, as GitHub's slug rule drops punctuation.
function literal(c) {
  if (c == "_") return "\001"
  if (c == "-") return c
  return "\002"
}
function code_text(t) {
  if (length(t) > 1 && substr(t, 1, 1) == " " && substr(t, length(t), 1) == " " && t ~ /[^ ]/) t = substr(t, 2, length(t) - 2)
  gsub(/_/, "\001", t)
  gsub(/[][()!\\]/, "\002", t)
  return t
}
# unspan: the line without its code spans. A link reads "x" in place of a span; a heading keeps its content. It jumps
# from one backtick or backslash to the next, because the tree holds megabytes of Markdown.
function unspan(s, heading,   out, c, k, j) {
  out = ""
  while (match(s, /[`\\]/)) {
    out = out substr(s, 1, RSTART - 1)
    s = substr(s, RSTART)
    c = substr(s, 1, 1)
    if (c == "\\") {
      c = substr(s, 2, 1)
      if (c != "" && index(PUNCT, c) > 0) {
        out = out (heading ? literal(c) : "\\" c)
        s = substr(s, 3)
      } else {
        out = out "\\"
        s = substr(s, 2)
      }
      continue
    }
    k = run_at(s, 1)
    j = close_at(s, k + 1, k)
    if (j == 0) {
      out = out substr(s, 1, k)
      s = substr(s, k + 1)
    } else {
      out = out (heading ? code_text(substr(s, k + 1, j - k - 1)) : "x")
      s = substr(s, j + k)
    }
  }
  return out s
}
# heading_text: sets is_heading and returns the text of an ATX heading without its closing run.
function heading_text(line,   i, n, t) {
  is_heading = 0
  i = 0
  while (i < 3 && substr(line, i + 1, 1) == " ") i++
  n = 0
  while (substr(line, i + n + 1, 1) == "#") n++
  if (n < 1 || n > 6) return ""
  t = substr(line, i + n + 1)
  if (t != "" && t !~ /^[ \t]/) return ""
  is_heading = 1
  sub(/^[ \t]+/, "", t)
  sub(/[ \t]+$/, "", t)
  if (t ~ /^#+$/) return ""
  sub(/[ \t]+#+$/, "", t)
  return t
}
# flat: a field that holds no tab and no line break. Their code points stay visible, and no slug holds "<".
function flat(t) {
  gsub(/\t/, "<U+0009>", t)
  gsub(/\n/, "<U+000A>", t)
  gsub(/\r/, "<U+000D>", t)
  return t
}
function anchor_link(t,   k, path, anchor, target) {
  k = index(t, "#")
  if (k == 0 || t ~ /^[A-Za-z][A-Za-z0-9+.-]*:/ || substr(t, 1, 2) == "//") return
  anchor = unpct(substr(t, k + 1))
  path = substr(t, 1, k - 1)
  k = index(path, "?")
  if (k > 0) path = substr(path, 1, k - 1)
  path = unpct(path)
  if (anchor == "") return
  if (path == "") target = cur_file
  else {
    if (path !~ /\.md$/) return
    if (substr(path, 1, 1) == "/") target = norm(substr(path, 2))
    else target = norm(cur_dir == "" ? path : cur_dir "/" path)
    if (target == "") target = path
  }
  printf "%s\t%d\t%s\t%s\n", cur_file, cur_line, flat(target), flat(anchor) > links_out
}
# links: the links of a line, with open_brackets counting the brackets that the paragraph has not closed.
function links(line,   s, rest, c, t) {
  # A line without a bracket opens and closes nothing.
  if (index(line, "[") == 0 && index(line, "]") == 0) return
  s = unspan(line, 0)
  rest = s
  while (match(rest, /[][\\]/)) {
    c = substr(rest, RSTART, 1)
    rest = substr(rest, RSTART + 1)
    if (c == "\\") {
      if (rest != "" && index(PUNCT, substr(rest, 1, 1)) > 0) rest = substr(rest, 2)
    } else if (c == "[") open_brackets++
    else if (open_brackets > 0) {
      open_brackets--
      if (substr(rest, 1, 1) == "(") {
        t = dest_of(substr(rest, 2), 1)
        if (dest_ok) {
          anchor_link(t)
          rest = substr(rest, dest_end + 2)
        }
      }
    }
  }
  if (s ~ /^ ? ? ?\[[^]^][^]]*\]:[ \t]*[^ \t]/) {
    sub(/^ ? ? ?\[[^]]*\]:[ \t]*/, "", s)
    t = dest_of(s, 0)
    if (dest_ok) anchor_link(t)
  }
}
function scan(f,   line, lines, n, i, start, text) {
  cur_file = f
  cur_dir = dirname_of(f)
  n = 0
  while ((getline line < f) > 0) lines[++n] = line
  close(f)
  start = 1
  if (n > 0 && lines[1] ~ /^---[ \t]*$/) {
    for (i = 2; i <= n; i++) {
      if (lines[i] ~ /^---[ \t]*$/) {
        start = i + 1
        break
      }
    }
  }
  # in_fence of the library keeps its state in the global fence, so every file starts outside a block.
  fence = ""
  open_brackets = 0
  for (i = start; i <= n; i++) {
    line = lines[i]
    cur_line = i
    if (in_fence(line) || line ~ /^[ \t]*$/) {
      open_brackets = 0
      continue
    }
    text = heading_text(line)
    if (is_heading) {
      open_brackets = 0
      links(text)
      open_brackets = 0
      text = unspan(text, 1)
      gsub(/\t/, "", text)
      printf "%s\t%s\n", f, text > headings_out
      continue
    }
    links(line)
  }
}
BEGIN {
  printf "" > links_out
  printf "" > headings_out
  while ((getline path < sources) > 0) scan(path)
}
AWK
}

# link_anchors_jq_program: computes the slugs of the headings of the targets and prints one line with the numbers of
# checked links and of broken ones, and then one line per broken link.
link_anchors_jq_program() {
  cat <<'JQ'
def hexdigits: if . == 0 then "" else ((. / 16 | floor) | hexdigits) + "0123456789ABCDEF"[(. % 16):(. % 16) + 1] end;
def codepoint: hexdigits as $h | "U+" + (if ($h | length) < 4 then ("0" * (4 - ($h | length))) + $h else $h end);
def esc:
  explode | map(if . < 32 or (. >= 127 and . <= 159) then ("<" + codepoint + ">" | explode) else [.] end) | add // []
  | implode;
# The class of a neighbour of a "_" run: 0 a blank or the text's end, 1 punctuation, 2 anything else.
def kind:
  if . == "" or test("^\\s$") then 0
  elif . == "\u0001" or . == "\u0002" or test("^[\\p{P}\\p{S}]$") then 1
  else 2 end;
# Drops the "_" delimiters that open and close an emphasis, as CommonMark pairs them; a run with no partner stays.
def unemphasise:
  [scan("_+|[^_]+")] as $c
  | reduce range(0; $c | length) as $i ({left: [$c[] | length], stack: []};
      if ($c[$i] | startswith("_")) | not then .
      else
        ((if $i > 0 then $c[$i - 1][-1:] else "" end) | kind) as $p
        | ((if $i + 1 < ($c | length) then $c[$i + 1][:1] else "" end) | kind) as $n
        | ($n != 0 and ($n != 1 or $p != 2)) as $opens
        | ($p != 0 and ($p != 1 or $n != 2)) as $closes
        | if $closes and (($opens | not) or $n == 1) then
            until((.stack | length) == 0 or .left[$i] == 0;
              .stack[-1] as $o
              | ([.left[$o], .left[$i]] | min) as $m
              | .left[$o] -= $m
              | .left[$i] -= $m
              | if .left[$o] == 0 then .stack |= .[:-1] else . end)
          else . end
        | if .left[$i] > 0 and $opens and (($closes | not) or $p == 1) then .stack += [$i] else . end
      end)
  | .left as $left
  | [range(0; $c | length) as $i | if $c[$i] | startswith("_") then "_" * $left[$i] else $c[$i] end] | add // "";
def unlink: gsub("!?\\[(?<t>[^\\[\\]]*)\\]\\((?:[^()]|\\([^()]*\\))*\\)"; .t);
def slug:
  unlink | unlink | sub("^ +"; "") | sub(" +$"; "") | unemphasise | gsub("\u0001"; "_") | ascii_downcase
  | gsub("[^\\p{L}\\p{M}\\p{N}\\p{Pc} \\-]"; "") | gsub(" "; "-");
# The anchors of the slugs of one file, as the keys of an object, repeats numbered as github-slugger numbers them.
def anchors:
  reduce .[] as $s ({n: {}};
    .r = $s
    | until(.r as $r | .n | has($r) | not; .n[$s] += 1 | .r = "\($s)-\(.n[$s])")
    | .r as $r
    | .n[$r] = 0)
  | .n;
def resolves($set; $anchor):
  ($anchor | test("\\p{Lu}") | not)
  and (($set | has($anchor))
    or any($set | keys_unsorted[]; . as $s | (explode | any(. > 127)) and ($anchor | test("^" + $s + "$"; "i"))));
def lines: split("\n") | map(select(length > 0));
($md | lines | map({(.): true}) | add // {}) as $tracked
| ($links | lines | map(split("\t") | {source: .[0], line: (.[1] | tonumber), target: .[2], anchor: .[3]})) as $all
| (reduce $all[] as $k ({}; .[$k.target] = true)) as $wanted
| (reduce ($headings | lines[] | split("\t") | select($wanted[.[0]] == true)) as $h ({}; .[$h[0]] += [$h[1] // "" | slug]))
    as $slugs
| ($slugs | map_values(anchors)) as $anchors
| [
    $all[] | . as $k
    | if $tracked[$k.target] != true then $k + {missing: true}
      elif resolves($anchors[$k.target] // {}; $k.anchor) then empty
      else $k end
  ] | sort_by([.source, .line, .anchor]) as $broken
| "\($all | length) \($broken | length)",
  ($broken[]
    | "link-anchors: \(.source | esc):\(.line): "
      + if .missing then "\(.target | esc) is not a tracked Markdown file, so #\(.anchor | esc) cannot resolve"
        else "no heading of \(.target | esc) has the anchor #\(.anchor | esc)" end)
JQ
}

# link_anchors_check <work directory>: the whole step; prints what is wrong and returns 1, or prints one line and returns 0.
link_anchors_check() {
  local work=$1 path checked broken
  git ls-files -z >"$work/paths" || return 1
  : >"$work/md" || return 1
  while IFS= read -r -d '' path; do
    if [[ $path != *.md ]]; then continue; fi
    if [[ $path == *$'\n'* || $path == *$'\t'* ]]; then
      echo "link-anchors: a tracked Markdown path holds a newline or a tab, which the step cannot read; rename the file"
      return 1
    fi
    if [[ ! -f $path || -L $path ]]; then continue; fi
    printf '%s\n' "$path" >>"$work/md"
  done <"$work/paths"
  link_anchors_extract_awk_program >"$work/extract.awk" || return 1
  link_anchors_jq_program >"$work/report.jq" || return 1
  awk -v sources="$work/md" -v links_out="$work/links.tsv" -v headings_out="$work/headings.tsv" \
    -f "$MARKDOWN_LIB" -f "$work/extract.awk" </dev/null || return 1
  HOME=$work jq -n -r --rawfile md "$work/md" --rawfile links "$work/links.tsv" --rawfile headings "$work/headings.tsv" \
    -f "$work/report.jq" >"$work/report" || return 1
  {
    read -r checked broken || return 1
    cat
  } <"$work/report"
  if [[ $broken -eq 0 ]]; then
    echo "link-anchors: $checked anchor link(s), all resolve"
    return 0
  fi
  echo "link-anchors: $broken broken anchor link(s); correct the anchor or the heading it names, or put a link that a" \
    "record only quotes in a code span"
  return 1
}

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: link-anchors.sh <work-dir>" >&2
    exit 2
  fi
  link_anchors_check "$1"
}

main "$@" || exit
