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
# The renovate step runs renovate-config-validator and then scripts/lint/renovate-notes.sh, and fails when either fails.
# Each repository check is a script under scripts/lint/ named after its step, whose header says what it checks.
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

# The generated sections of CLAUDE.md, shared with the CLAUDE.md hook. Loaded from the directory of this script, never
# from LINT_ROOT, so a linted tree cannot supply it. The file is tested first, because bash 3.2 under set -e ends the
# script inside `source` when it cannot open the file, before the message below.
# shellcheck source=/dev/null
if [[ ! -f $SCRIPT_DIR/lib/claude-md-sections.sh || ! -r $SCRIPT_DIR/lib/claude-md-sections.sh ]] ||
  ! source "$SCRIPT_DIR/lib/claude-md-sections.sh"; then
  echo "lint: cannot load scripts/lib/claude-md-sections.sh" >&2
  exit 1
fi

# The facts about .claude/ that several checks read, loaded the same way.
# shellcheck source=/dev/null
if [[ ! -f $SCRIPT_DIR/lib/claude-files.sh || ! -r $SCRIPT_DIR/lib/claude-files.sh ]] ||
  ! source "$SCRIPT_DIR/lib/claude-files.sh"; then
  echo "lint: cannot load scripts/lib/claude-files.sh" >&2
  exit 1
fi

# The steps in CI order, and the binaries each one needs from mise. The docker and gh binaries are optional and handled
# in their steps.
readonly STEP_IDS=(actionlint zizmor shellcheck editorconfig reuse typos vale latin-script claude-tracking skill-mapping
  claude-md claude-md-citations link-cycles eol renovate compose shell-tests)
# The mise tool ids of the Lint job's `install_args`, in its order (scripts/test-lint.sh compares them).
readonly MISE_TOOLS=(aqua:rhysd/actionlint zizmor shellcheck editorconfig-checker python uv pipx:reuse npm:renovate typos vale
  aqua:BurntSushi/ripgrep jq)
# The claude-md step: the pin of the GSD that writes the file it checks, the generator inside the GSD installation, and
# the package name that the installation must report.
readonly GSD_PIN_FILE=governance/gsd-version
readonly GSD_TOOLS=.claude/gsd-core/bin/gsd-tools.cjs
readonly GSD_PACKAGE=@opengsd/gsd-core
# The directories in which generate-claude-md looks for project skills.
readonly CLAUDE_MD_SKILL_DIRS=(.claude/skills .agents/skills .cursor/skills .github/skills .codex/skills)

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

# with_work_dir <name> <command> [argument]...: runs the command in a subshell with a new temporary directory as its
# last argument. The subshell owns the directory, so it is removed on exit and on an interrupt (Ctrl-C, a runner
# cancellation). This is the one place of the script that makes a temporary path.
with_work_dir() {
  local name=$1
  shift
  (
    # The template names TMPDIR, which a mktemp without a template ignores on macOS.
    work=$(mktemp -d "${TMPDIR:-/tmp}/$name.XXXXXX") || exit 1
    trap 'rm -rf "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
    "$@" "$work"
  )
}

# run_check <name>: runs scripts/lint/<name>.sh with a work directory. The bash that runs this script runs the check
# from the directory of this script, never from LINT_ROOT, so neither a linted tree nor a fixture repository can supply
# a check, and a copy that lost its executable bit still runs.
run_check() {
  with_work_dir "$1" "$BASH" "$SCRIPT_DIR/lint/$1.sh"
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

step_latin_script() {
  run_check latin-script
}

step_claude_tracking() {
  run_check claude-tracking
}

step_skill_mapping() {
  run_check skill-mapping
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

# claude_md_node <GSD_HOME> <node arguments>...: node, in an environment of PATH, HOME and the given GSD_HOME only.
claude_md_node() {
  env -i PATH="$PATH" HOME="${HOME-}" GSD_HOME="$1" node "${@:2}"
}

# claude_md_check <work directory>: the whole step; prints what is wrong and returns 1, or prints one line and returns 0.
claude_md_check() {
  local work=$1 pin tools common main_root identity package version skill dir path name names sections known status
  local action fallback origin place opens closes left right message diff_text count=0 failures=0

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
  if ! claude_md_split "$CLAUDE_MD" "$work/sections" "claude-md: $CLAUDE_MD:" "$work/hand.md"; then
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

# eol_renormalise <work directory>: renormalises a copy of the index, never the real one, and fails when that would
# change anything. It runs in the subshell of with_work_dir, so GIT_INDEX_FILE leaks nowhere.
eol_renormalise() {
  local temp_index=$1/index
  cp "$(git rev-parse --git-path index)" "$temp_index" || return 1
  export GIT_INDEX_FILE=$temp_index
  git add --renormalize . && git diff --cached --exit-code --stat
}

step_eol() {
  if ! $CI_MODE && ! git diff --quiet HEAD --; then
    notice "eol: tracked files differ from HEAD, and the check re-adds the working tree; commit first, then run it"
    STEP_STATE=skipped
    STEP_REASON="tracked files differ from HEAD; commit first"
    return 0
  fi
  with_work_dir eol eol_renormalise
}

# The note check of the renovate step is scripts/lint/renovate-notes.sh.

# Both checks run on every call, and each exit status is kept, because run_step calls the step with errexit off and a
# later success must not hide an earlier failure.
step_renovate() {
  local validator_status=0 notes_status=0
  renovate-config-validator --strict renovate.json5 || validator_status=$?
  run_check renovate-notes || notes_status=$?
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

step_shell_tests() {
  run_check shell-tests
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
