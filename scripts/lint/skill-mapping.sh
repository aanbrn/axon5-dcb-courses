#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# The skill-mapping step fails on a skill that git tracks under .claude/skills/ and that no list of `agent_skills` in
# .planning/config.json names and governance/unmapped-skills.txt does not list, on an entry of that list that names no
# tracked skill or a mapped one, on an entry without a reason, and on an input that it cannot read. The `agent_skills`
# decision of ADR-0004 owns the rule. The step needs jq and git.
#
# A skill reaches a GSD agent only through `agent_skills` of .planning/config.json, so every skill that git tracks under
# .claude/skills/ is either mapped there or listed in governance/unmapped-skills.txt with the reason that no agent loads
# it. A tracked skill is a directory directly under .claude/skills/ whose SKILL.md git tracks. A skill is mapped when a
# list of `agent_skills` holds `.claude/skills/<name>`, with or without a trailing slash, and every other string, such as
# a `global:` plugin skill, names no tracked skill and is ignored. The step reports, each with the fix:
# (a) a tracked skill that is neither mapped nor listed, sorted by name;
# (b) a list entry that names no tracked skill, or a mapped one, because its reason would be false;
# (c) a list entry without a reason: the reason is the comment lines directly above the entry, or above the run of
#     entries it belongs to, and a blank line ends it.
# A missing or unreadable input fails the step, so a check that reads nothing cannot pass. Every listing goes to a file
# first, so that a failing git or jq is a failure and not an empty list, and a control character in a printed name
# becomes a question mark, so a name cannot forge a line. Paths come NUL-separated, and bash 3.2 and the restricted PATH
# of the tests allow no comm or uniq.
#
# Usage: skill-mapping.sh <work-dir>, in the repository root; lint.sh runs it with a temporary work directory.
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

# The two inputs of the skill-mapping step besides the index: the configuration whose `agent_skills` maps GSD agents to
# skills (ADR-0004), and the governed list of the tracked skills that it maps to no agent, each with its reason.
readonly SKILL_MAPPING_CONFIG=.planning/config.json
readonly SKILL_MAPPING_LIST=governance/unmapped-skills.txt

# skill_mapping_jq_program: prints every string of every list of `agent_skills`, one per line; a missing `agent_skills`
# key means that nothing is mapped, and any other shape than an object of string arrays is an error.
skill_mapping_jq_program() {
  cat <<'JQ'
(.agent_skills // {})
| if type != "object" then error("agent_skills is not an object") else . end
| to_entries[]
| .key as $agent
| .value
| if type == "array" and all(.[]; type == "string") then .[] else error("agent_skills of " + $agent + " is not an array of strings") end
JQ
}

# skill_mapping_list_awk_program: prints `<reason>\t<line>\t<name>` for every entry of the list, where the reason is 1
# when a comment line stands directly above the entry or above the run of entries it belongs to, and 0 after a blank line
# or at the top of the file. It writes the bare names to the file named by the variable `names`.
skill_mapping_list_awk_program() {
  cat <<'AWK'
/^[ \t]*$/ { reason = 0; next }
/^[ \t]*#/ { reason = 1; next }
{
  name = $0
  sub(/^[ \t]+/, "", name)
  sub(/[ \t]+$/, "", name)
  printf "%d\t%d\t%s\n", reason, NR, name
  print name > names
}
AWK
}

# skill_mapping_check <work directory>: prints the findings, returns 1 when there is one or an input cannot be read.
skill_mapping_check() {
  local work=$1 findings=0 tab path rel name reason line shown
  tab=$(printf '\t')
  if [[ ! -f $SKILL_MAPPING_CONFIG ]]; then
    echo "skill-mapping: $SKILL_MAPPING_CONFIG is missing"
    return 1
  fi
  if [[ ! -f $SKILL_MAPPING_LIST ]]; then
    echo "skill-mapping: $SKILL_MAPPING_LIST is missing"
    return 1
  fi

  git ls-files -z --cached -- ":(glob)${CLAUDE_SKILLS_DIR}*/SKILL.md" >"$work/tracked" || return 1
  : >"$work/skills" || return 1
  while IFS= read -r -d '' path; do
    if [[ $path == *$'\n'* ]]; then
      echo "skill-mapping: a tracked path under $CLAUDE_SKILLS_DIR holds a newline, which the step cannot report; rename the file"
      return 1
    fi
    rel=${path#"$CLAUDE_SKILLS_DIR"}
    printf '%s\n' "${rel%/SKILL.md}" >>"$work/skills" || return 1
  done <"$work/tracked"
  LC_ALL=C sort -u -o "$work/skills" "$work/skills" || return 1

  skill_mapping_jq_program >"$work/mapped.jq" || return 1
  # HOME is the work directory, so that no ~/.jq of the machine is read.
  if ! HOME=$work jq -r -f "$work/mapped.jq" "$SKILL_MAPPING_CONFIG" >"$work/mapped" 2>"$work/jq.err"; then
    echo "skill-mapping: cannot read agent_skills of $SKILL_MAPPING_CONFIG"
    LC_ALL=C tr '\000-\010\013-\037\177' '?' <"$work/jq.err" | sed 's/^/  /'
    return 1
  fi
  awk -v dir="$CLAUDE_SKILLS_DIR" '
    index($0, dir) == 1 {
      n = substr($0, length(dir) + 1)
      sub(/\/$/, "", n)
      if (n != "" && index(n, "/") == 0) print n
    }' "$work/mapped" | LC_ALL=C sort -u >"$work/mapped-names" || return 1

  : >"$work/listed" || return 1
  skill_mapping_list_awk_program >"$work/list.awk" || return 1
  awk -v names="$work/listed" -f "$work/list.awk" "$SKILL_MAPPING_LIST" >"$work/entries" || return 1

  while IFS= read -r name; do
    if grep -Fxq -- "$name" "$work/mapped-names" || grep -Fxq -- "$name" "$work/listed"; then continue; fi
    echo "skill-mapping: $(claude_tracking_safe "$CLAUDE_SKILLS_DIR$name") is mapped to no agent and not listed in $SKILL_MAPPING_LIST"
    echo "  map it in agent_skills of $SKILL_MAPPING_CONFIG and of governance/gsd-config-policy.json, or list it in $SKILL_MAPPING_LIST under the reason that no agent loads it (ADR-0004)"
    findings=$((findings + 1))
  done <"$work/skills"

  while IFS=$tab read -r reason line name; do
    shown=$(claude_tracking_safe "$name")
    if ! grep -Fxq -- "$name" "$work/skills"; then
      echo "skill-mapping: $SKILL_MAPPING_LIST:$line: $shown is not a tracked skill"
      echo "  remove the entry"
      findings=$((findings + 1))
    elif grep -Fxq -- "$name" "$work/mapped-names"; then
      echo "skill-mapping: $SKILL_MAPPING_LIST:$line: $shown is mapped in agent_skills of $SKILL_MAPPING_CONFIG"
      echo "  remove the entry, or the mapping from both configuration files"
      findings=$((findings + 1))
    fi
    if [[ $reason -eq 0 ]]; then
      echo "skill-mapping: $SKILL_MAPPING_LIST:$line: $shown has no reason"
      echo "  write the reason in comment lines directly above the entry"
      findings=$((findings + 1))
    fi
  done <"$work/entries"

  [[ $findings -eq 0 ]]
}

main() {
  if [[ $# -ne 1 || ! -d $1 ]]; then
    echo "usage: skill-mapping.sh <work-dir>" >&2
    exit 2
  fi
  skill_mapping_check "$1"
}

main "$@" || exit
