#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The claude-tracking step fails on a file under .claude/skills/ that git does not track (GSD's own skills aside), on a
# tracked skill directory without its tracked SKILL.md, and on a file under .claude/ that is tracked although .gitignore
# ignores it. The exceptions of .gitignore are the one list of tracked .claude/ files (ADR-0014, ADR-0043). The step reads
# only the .gitignore files of the repository, so a pattern of .git/info/exclude or of a core.excludesFile changes
# nothing, and it needs no tool from mise.
#
# The step judges the index against the exceptions of .gitignore and nothing else. It makes three checks and reports
# every finding of all three in one run:
# (a) a file under .claude/ that is tracked although .gitignore ignores it, which is a file added with `git add -f`;
# (b) a file under .claude/skills/ that git does not track, ignored or not, grouped by its top-level directory, with the
#     directories of GSD's own skills (GSD_SKILL_PREFIX) left out;
# (c) a top-level directory of .claude/skills/ with a tracked file but no tracked SKILL.md.
# Only the .gitignore files of the repository decide: the step passes --exclude-per-directory=.gitignore and never
# --exclude-standard, so .git/info/exclude and a core.excludesFile of the machine change nothing. Git lists the paths
# sorted, so the paths of one directory follow each other and no associative array is needed (bash 3.2). Paths come
# NUL-separated, and a control character in a printed path becomes a question mark, so a file name cannot forge a line.
#
# Usage: claude-tracking.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 no finding, 1 a finding or the check cannot run, 2 usage error.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
readonly SCRIPT_DIR

# Loaded from beside the directory of this script, never from the linted tree. The file is tested first, because bash 3.2
# under set -e ends the script inside `source` when it cannot open the file, before the message below.
# shellcheck source=/dev/null
if [[ ! -f $SCRIPT_DIR/../lib/claude-files.sh || ! -r $SCRIPT_DIR/../lib/claude-files.sh ]] ||
  ! source "$SCRIPT_DIR/../lib/claude-files.sh"; then
  echo "lint: cannot load scripts/lib/claude-files.sh" >&2
  exit 1
fi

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

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: claude-tracking.sh <work-dir>" >&2
    exit 2
  fi
  claude_tracking_check "$1"
}

main "$@" || exit
