#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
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
# The step needs node, jq and git. The Lint job fetches the pinned GSD release in a workflow step of its own.
#
# Usage: claude-md.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
# Exit codes: 0 every section equals what the generator writes, 1 a difference or the check cannot run, 2 usage error.
set -euo pipefail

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

# The facts about .claude/ that several checks read, loaded the same way.
# shellcheck source=/dev/null
if [[ ! -f $SCRIPT_DIR/../lib/claude-files.sh || ! -r $SCRIPT_DIR/../lib/claude-files.sh ]] ||
  ! source "$SCRIPT_DIR/../lib/claude-files.sh"; then
  echo "lint: cannot load scripts/lib/claude-files.sh" >&2
  exit 1
fi

# The claude-md step: the pin of the GSD that writes the file it checks, the generator inside the GSD installation, and
# the package name that the installation must report.
readonly GSD_PIN_FILE=governance/gsd-version
readonly GSD_TOOLS=.claude/gsd-core/bin/gsd-tools.cjs
readonly GSD_PACKAGE=@opengsd/gsd-core
# The directories in which generate-claude-md looks for project skills.
readonly CLAUDE_MD_SKILL_DIRS=(.claude/skills .agents/skills .cursor/skills .github/skills .codex/skills)

# claude_md_node <GSD_HOME> <node arguments>...: node, in an environment of PATH, HOME and the given GSD_HOME only.
claude_md_node() {
  env -i PATH="$PATH" HOME="${HOME-}" GSD_HOME="$1" node "${@:2}"
}

# claude_md_read_inputs: the CLAUDE.md file exists and the pin file holds one plain version; sets pin.
claude_md_read_inputs() {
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
}

# claude_md_find_gsd: finds the GSD tools of the checkout, else of the main checkout; sets tools.
claude_md_find_gsd() {
  local common main_root
  tools=$PWD/$GSD_TOOLS
  if [[ ! -f $tools ]]; then
    tools=''
    common=$(git rev-parse --path-format=absolute --git-common-dir 2>/dev/null) || common=''
    main_root=${common%/.git}
    if [[ $main_root != "$common" && -f $main_root/$GSD_TOOLS ]]; then
      tools=$main_root/$GSD_TOOLS
      printf 'notice: %s\n' "claude-md: no GSD installation in this checkout, using the GSD of the main checkout: $tools"
    fi
  fi
  if [[ -z $tools ]]; then
    echo "claude-md: no GSD installation found: $GSD_TOOLS is missing here and in the main checkout"
    echo "  install the pinned release: npx -y $GSD_PACKAGE@$pin --claude --local"
    echo "  the CI Lint job provides it in the workflow step \"Fetch the pinned GSD for the claude-md check\""
    return 1
  fi
}

# claude_md_verify_gsd: `runtime-identity` of those tools is the pinned package and version.
claude_md_verify_gsd() {
  local identity package version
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
}

# claude_md_find_untracked_skills: no untracked skill would enter the Project Skills table.
claude_md_find_untracked_skills() {
  local dir skill failures=0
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
}

# claude_md_generate: splits the committed file, regenerates a copy of it, checks the report and splits the result.
claude_md_generate() {
  local opens closes status action fallback name origin
  claude_md_split "$CLAUDE_MD" "$work/committed" "claude-md: $CLAUDE_MD:" || return 1
  # The copy has no profile section, so the generator supplies the placeholder that the committed section must equal.
  opens=$(claude_md_marker_pattern start profile) || return 1
  closes=$(claude_md_marker_pattern end profile) || return 1
  awk -v opens="$opens" -v closes="$closes" '$0 ~ opens { skip = 1 } !skip { print } $0 ~ closes { skip = 0 }' \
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
      origin=$(claude_md_source "$name") || return 1
      echo "claude-md: section $name fell back to GSD's placeholder text because its source is missing: $origin"
    done <<<"$fallback"
    return 1
  fi
  claude_md_split "$work/copy.md" "$work/generated" "claude-md: generate-claude-md output:" || return 1
}

# claude_md_compare: compares the two sets of sections and prints each difference, or the one success line.
claude_md_compare() {
  local path name names sections known left right message diff_text place count=0 failures=0
  # Every section of the known set and every section that either file holds, once and in alphabetical order.
  sections=$(claude_md_section_names) || return 1
  names=$(
    {
      printf '%s\n' "$sections"
      for path in "$work/committed"/* "$work/generated"/*; do
        if [[ -e $path ]]; then echo "${path##*/}"; fi
      done
    } | sort -u
  )
  while IFS= read -r name; do
    known=false
    case $'\n'$sections$'\n' in *$'\n'"$name"$'\n'*) known=true ;; esac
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
    place=$(claude_md_where "$name") || return 1
    echo "where it belongs: $place"
    failures=$((failures + 1))
  done <<<"$names"
  if [[ $failures -gt 0 ]]; then
    echo "hint: text between the GSD markers is written only by generate-claude-md; put a project rule outside the markers or change the source of the section, then run node $GSD_TOOLS generate-claude-md (docs/tooling.md#lint)"
    return 1
  fi
  echo "claude-md: $count sections equal what generate-claude-md writes (GSD $pin)"
}

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: claude-md.sh <work-dir>" >&2
    exit 2
  fi
  # What one function finds and a later one reads: the work directory, the pinned version and the path of the GSD tools.
  work=$1 pin='' tools=''
  mkdir "$work/gsd-home" "$work/committed" "$work/generated" || return 1
  claude_md_read_inputs || return 1
  claude_md_find_gsd || return 1
  claude_md_verify_gsd || return 1
  claude_md_find_untracked_skills || return 1
  claude_md_generate || return 1
  claude_md_compare || return 1
}

main "$@" || exit
