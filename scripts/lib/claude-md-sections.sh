# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The generated sections of a CLAUDE.md (ADR-0028), written once for every reader: their names, the source that
# generate-claude-md reads for each, the place where its text belongs, the grammar of the GSD markers and the splitter
# built on it. The readers are the claude-md, claude-md-citations and link-cycles checks under scripts/lint/ and the hook
# scripts/governance/deny-claude-md-managed-edit.sh. Source this file; it defines functions only and keeps no state. The
# functions run under bash 3.2, the bash macOS ships, and its awk. A caller captures each result before it uses it, so a
# failed call never looks like an empty text.

# claude_md_table: one row per generated section: the name, the source that the generator reads and a detail, separated
# by bars. A section without a source in the repository leaves the source empty, and its detail is the whole place text.
claude_md_table() {
  printf '%s\n' \
    'project|.planning/PROJECT.md|its title and the sections What This Is, Core Value and Constraints' \
    'stack|.planning/codebase/STACK.md|' \
    'conventions|.planning/codebase/CONVENTIONS.md|' \
    'architecture|.planning/codebase/ARCHITECTURE.md|' \
    "skills|the description in the front matter of each skill's SKILL.md|" \
    "workflow||GSD's built-in text, which this repository cannot edit" \
    "profile||GSD's placeholder, because a generated profile describes a person and stays out of the repository"
}

# claude_md_section_names: the generated sections, one per line, in the order of the table.
claude_md_section_names() {
  claude_md_table | awk -F '|' '{ print $1 }'
}

# claude_md_source <section>: the source of a section, or `none` for a section without one and for an unknown name.
claude_md_source() {
  claude_md_table | awk -F '|' -v name="$1" '$1 == name { source = $2 } END { print (source == "" ? "none" : source) }'
}

# claude_md_where <section>: where the text of a section belongs: its source, with the detail in parentheses when there is
# one, or the detail alone when there is no source.
claude_md_where() {
  claude_md_table | awk -F '|' -v name="$1" '
    $1 == name {
      found = 1
      if ($2 == "") print $3
      else if ($3 == "") print $2
      else print $2 " (" $3 ")"
    }
    END { if (!found) print "not a section of generate-claude-md" }'
}

# claude_md_marker_piece <opening|name|start|end>: one piece of a marker line, each written here once: the fixed opening,
# the class of a section name, and what follows the name on a start marker, with its optional `source:` text, and on an
# end marker.
claude_md_marker_piece() {
  case $1 in
  opening) printf '%s\n' '<!-- GSD:' ;;
  name) printf '%s\n' '[a-z]+' ;;
  start) printf '%s\n' '-start( .*)? -->' ;;
  end) printf '%s\n' '-end -->' ;;
  *) return 1 ;;
  esac
}

# claude_md_marker_pattern <start|end> [<section>]: the extended regular expression of a whole marker line, of any
# section or of the named one. It fails for another kind and for a name outside the name class. A pattern holds no
# backslash, because `awk -v` processes escapes.
claude_md_marker_pattern() {
  local opening class suffix name
  case $1 in
  start | end) ;;
  *) return 1 ;;
  esac
  opening=$(claude_md_marker_piece opening) || return 1
  class=$(claude_md_marker_piece name) || return 1
  suffix=$(claude_md_marker_piece "$1") || return 1
  name=${2-$class}
  if [[ $# -gt 1 && ! $name =~ ^$class$ ]]; then return 1; fi
  printf '^%s%s%s$\n' "$opening" "$name" "$suffix"
}

# claude_md_split_program: the POSIX awk program (no three-argument match) of claude_md_split, which passes it the
# markers. A marker is a whole line, so a marker mentioned inside a sentence is none. Exit 65 says that the markers are
# malformed, which awk itself never exits with.
claude_md_split_program() {
  cat <<'AWK'
function name_of(text) {
  sub(opening, "", text)
  match(text, name_class)
  return substr(text, RSTART, RLENGTH)
}
function fail(line, message) {
  printf "%s%d: %s\n", location, line, message
  failed = 1
  exit 65
}
$0 ~ start {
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
$0 ~ end {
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

# claude_md_split <file> <directory> <location prefix> [<outside file>]: splits a file at its markers and writes every
# section, from its start marker line to its end marker line, to the file <directory>/<name>. The directory exists. The
# optional outside file receives the lines outside the sections, the marker lines never. It returns 0 on success; 1 on
# malformed markers (a start marker inside a section, a second section of one name, an end marker without a start marker
# or of another section, a section without an end), after it prints one line, the prefix followed by the line number and
# the problem; and 2 when it cannot split the file.
claude_md_split() {
  local program opening class start end rc=0
  # An empty program would make awk exit 0 with no section, which reads as a file without managed text.
  program=$(claude_md_split_program) || program=''
  if [[ -z $program ]]; then
    echo "scripts/lib/claude-md-sections.sh: cannot build the splitter program" >&2
    return 2
  fi
  opening=$(claude_md_marker_piece opening) || return 2
  class=$(claude_md_marker_piece name) || return 2
  start=$(claude_md_marker_pattern start) || return 2
  end=$(claude_md_marker_pattern end) || return 2
  # The C locale makes every caller split byte for byte alike.
  env LC_ALL=C awk -v dir="$2" -v location="$3" -v outside="${4-}" -v opening="$opening" -v name_class="$class" \
    -v start="$start" -v end="$end" "$program" "$1" || rc=$?
  case $rc in
  0) return 0 ;;
  65) return 1 ;;
  *) return 2 ;;
  esac
}
