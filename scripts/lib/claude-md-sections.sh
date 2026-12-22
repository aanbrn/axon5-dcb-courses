# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The generated sections of a CLAUDE.md (ADR-0028), written once for every reader: their names, the source that
# generate-claude-md reads for each and the place where its text belongs. The readers are the claude-md step of
# scripts/lint.sh and the hook scripts/governance/deny-claude-md-managed-edit.sh. Source this file; it defines functions
# only and keeps no state. The functions run under bash 3.2, the bash macOS ships, and its awk. A caller captures each
# result before it uses it, so a failed call never looks like an empty text.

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
