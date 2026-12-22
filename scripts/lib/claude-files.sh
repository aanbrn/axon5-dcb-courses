# SPDX-License-Identifier: MIT
# shellcheck shell=bash
# The facts about .claude/ that several checks read, written once (ADR-0029): the CLAUDE.md file, the directory of the
# project skills, the prefix of GSD's own skill directories and the safe printer of a path in a message. The readers are
# scripts/lint/claude-tracking.sh, scripts/lint/skill-mapping.sh and the claude-md and claude-md-citations steps of
# scripts/lint.sh. Source this file.
# The constants are exported although no child process needs them: shellcheck checks this file alone and reports a
# variable that only the sourcing scripts read as unused, and `declare -rx` is the one form that it accepts. The values
# are public repository paths.

# The CLAUDE.md that the claude-md step checks and the claude-md-citations step takes the names from.
declare -rx CLAUDE_MD=.claude/CLAUDE.md
# GSD writes and prunes the skill directories whose names start with this prefix, so they are never project content: the
# claude-md and claude-tracking steps both leave them out.
declare -rx GSD_SKILL_PREFIX=gsd-
# The directory of the project skills, with the trailing slash that the claude-tracking step strips from listed paths.
declare -rx CLAUDE_SKILLS_DIR=.claude/skills/

# claude_tracking_safe <path>: the path for a message, with every control character replaced by a question mark.
claude_tracking_safe() {
  printf '%s' "$1" | tr '[:cntrl:]' '?'
}
