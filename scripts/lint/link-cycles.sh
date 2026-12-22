#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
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
# The step needs no tool from mise: it lists the tracked files with git and reads them with awk, sort and sed (POSIX awk,
# so BSD and GNU alike).
#
# Usage: link-cycles.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 no cycle, 1 a cycle or the check cannot run, 2 usage error.
set -euo pipefail
export LC_ALL=C

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
readonly SCRIPT_DIR

# The generated sections of CLAUDE.md, shared with the CLAUDE.md hook. Loaded from beside the directory of this script,
# never from the linted tree. The file is tested first, because bash 3.2 under set -e ends the script inside `source`
# when it cannot open the file, before the message below.
# shellcheck source=/dev/null
if [[ ! -f $SCRIPT_DIR/../lib/claude-md-sections.sh || ! -r $SCRIPT_DIR/../lib/claude-md-sections.sh ]] ||
  ! source "$SCRIPT_DIR/../lib/claude-md-sections.sh"; then
  echo "lint: cannot load scripts/lib/claude-md-sections.sh" >&2
  exit 1
fi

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
# names) and sources (the files to read), and prints one line per link: from, to, file and line, separated by tabs. The
# variables marker_start and marker_end hold the patterns of the GSD markers, whose sections it leaves out.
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
        if (line ~ marker_end) hidden = 0
        continue
      }
      if (line ~ marker_start) {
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
  local work=$1 path links edges artifacts cycles tab marker_start marker_end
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
  marker_start=$(claude_md_marker_pattern start) || return 1
  marker_end=$(claude_md_marker_pattern end) || return 1
  awk -v md="$work/md" -v skills="$work/skills" -v sources="$work/sources" -v problems="$work/problems" \
    -v marker_start="$marker_start" -v marker_end="$marker_end" \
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

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: link-cycles.sh <work-dir>" >&2
    exit 2
  fi
  link_cycles_check "$1"
}

main "$@" || exit
