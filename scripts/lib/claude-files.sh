# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The facts about .claude/ that several checks read, written once (ADR-0029): the CLAUDE.md file, the directory of the
# project skills, the prefix of GSD's own skill directories and the safe printer of a path in a message. Source this
# file.
# The constants are exported although no child process needs them: shellcheck checks this file alone and reports a
# variable that only the sourcing scripts read as unused, and `declare -rx` is the one form that it accepts. The values
# are public repository paths.

# The CLAUDE.md of the project, relative to the repository root.
declare -rx CLAUDE_MD=.claude/CLAUDE.md
# GSD writes and prunes the skill directories whose names start with this prefix, so they are never project content, and
# a check leaves them out.
declare -rx GSD_SKILL_PREFIX=gsd-
# The directory of the project skills. It ends in a slash, because a check strips it from the front of a listed path and
# reads the name of the skill from the rest.
declare -rx CLAUDE_SKILLS_DIR=.claude/skills/

# claude_tracking_safe <path>: the path for a message, with every control character replaced by a question mark.
claude_tracking_safe() {
  printf '%s' "$1" | tr '[:cntrl:]' '?'
}
