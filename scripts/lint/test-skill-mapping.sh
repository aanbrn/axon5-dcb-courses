#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the skill-mapping step. The cases run the real git and jq on fixture repositories, because the verdict of that
# step is theirs.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# ---------------------------------------------------------------------------------------------------------------------
# Skill mapping: every tracked skill is mapped in agent_skills or listed with a reason, judged with the real git and jq on
# the fixture repositories of the claude-tracking cases. The fixture tracks the skills whole and only.

# skill_mapping_env <name>: a fresh case directory in D. The configuration maps whole for one agent (with a trailing
# slash) and holds one global: entry, and the list names only under a reason, so the clean fixture passes.
skill_mapping_env() {
  claude_tracking_env "$1"
  printf '{"agent_skills": {"gsd-executor": [".claude/skills/whole/", "global:plugin:skill"]}}\n' \
    >"$D/repo/.planning/config.json"
  printf '# The list.\n\n# Only the main session uses it.\nonly\n' >"$D/repo/governance/unmapped-skills.txt"
  claude_tracking_commit "$D/repo" "the skill mapping inputs" .planning/config.json governance/unmapped-skills.txt
}

skill_mapping_env skill-mapping-clean
mkdir -p "$D/repo/.claude/skills/untracked"
printf -- '---\nname: untracked\n---\n' >"$D/repo/.claude/skills/untracked/SKILL.md"
run_lint "$D" skill-mapping
assert_code "skill-mapping: the clean fixture, a mapped skill, a listed skill and an untracked skill directory" 0
assert_out "skill-mapping: the clean fixture passes" '^ok +skill-mapping'
assert_no_out "skill-mapping: the clean fixture has no finding" '^skill-mapping:'
assert_eq "skill-mapping: the step calls no fake tool" "$(called_tools "$D")" ""

skill_mapping_env skill-mapping-added
mkdir -p "$D/repo/.claude/skills/added"
printf -- '---\nname: added\n---\n' >"$D/repo/.claude/skills/added/SKILL.md"
git -C "$D/repo" add -f -- .claude/skills/added/SKILL.md
run_lint "$D" skill-mapping
assert_code "skill-mapping: a staged skill that is neither mapped nor listed" 1
assert_out "skill-mapping: the skill is named" \
  '^skill-mapping: \.claude/skills/added is mapped to no agent and not listed in governance/unmapped-skills\.txt$'
assert_out "skill-mapping: the fix names both files and the list" \
  '^  map it in agent_skills of \.planning/config\.json and of governance/gsd-config-policy\.json, or list it in governance/unmapped-skills\.txt '
assert_no_out "skill-mapping: the mapped and the listed skill are not named" 'skills/(whole|only) '
assert_out "skill-mapping: the step is reported as failed" '^fail +skill-mapping'
run_lint "$D" --ci skill-mapping
assert_code "skill-mapping: the same finding under --ci" 1
assert_out "skill-mapping: the skill is named under --ci" '^skill-mapping: \.claude/skills/added is mapped to no agent'

skill_mapping_env skill-mapping-gone
printf '\n# A skill that was removed.\ngone\n' >>"$D/repo/governance/unmapped-skills.txt"
run_lint "$D" skill-mapping
assert_code "skill-mapping: an entry that names no tracked skill" 1
assert_out "skill-mapping: the entry is named with its file and line" \
  '^skill-mapping: governance/unmapped-skills\.txt:7: gone is not a tracked skill$'
assert_out "skill-mapping: the fix is to remove the entry" '^  remove the entry$'

skill_mapping_env skill-mapping-mapped
printf '\n# A skill that agent_skills maps.\nwhole\n' >>"$D/repo/governance/unmapped-skills.txt"
run_lint "$D" skill-mapping
assert_code "skill-mapping: an entry that names a mapped skill" 1
assert_out "skill-mapping: the mapped entry is named with its file and line" \
  '^skill-mapping: governance/unmapped-skills\.txt:7: whole is mapped in agent_skills of \.planning/config\.json$'
assert_out "skill-mapping: the fix names both configuration files" \
  '^  remove the entry, or the mapping from both configuration files$'

skill_mapping_env skill-mapping-no-reason
printf '# The list.\n\n# Only the main session uses it.\nonly\n\nwhole-copy\n' >"$D/repo/governance/unmapped-skills.txt"
mkdir -p "$D/repo/.claude/skills/whole-copy"
printf -- '---\nname: whole-copy\n---\n' >"$D/repo/.claude/skills/whole-copy/SKILL.md"
git -C "$D/repo" add -f -- .claude/skills/whole-copy/SKILL.md
run_lint "$D" skill-mapping
assert_code "skill-mapping: an entry after a blank line with no comment above it" 1
assert_out "skill-mapping: the entry without a reason is named with its line" \
  '^skill-mapping: governance/unmapped-skills\.txt:6: whole-copy has no reason$'
assert_out "skill-mapping: the fix says where the reason goes" '^  write the reason in comment lines directly above the entry$'
assert_no_out "skill-mapping: an entry without a reason is not reported as unmapped" 'is mapped to no agent'
assert_no_out "skill-mapping: the entry with a reason is not named" 'unmapped-skills\.txt:4:'

skill_mapping_env skill-mapping-run
printf '# The list.\n\n# One reason for the run.\nonly\nwhole-copy\n' >"$D/repo/governance/unmapped-skills.txt"
mkdir -p "$D/repo/.claude/skills/whole-copy"
printf -- '---\nname: whole-copy\n---\n' >"$D/repo/.claude/skills/whole-copy/SKILL.md"
git -C "$D/repo" add -f -- .claude/skills/whole-copy/SKILL.md
run_lint "$D" skill-mapping
assert_code "skill-mapping: two entries that share one reason" 0
assert_no_out "skill-mapping: a run of entries under one comment has no finding" '^skill-mapping:'

skill_mapping_env skill-mapping-no-key
printf '{}\n' >"$D/repo/.planning/config.json"
run_lint "$D" skill-mapping
assert_code "skill-mapping: a configuration without agent_skills maps nothing" 1
assert_out "skill-mapping: the skill that the configuration mapped is now named" \
  '^skill-mapping: \.claude/skills/whole is mapped to no agent'

skill_mapping_env skill-mapping-not-json
printf 'not json at all\n' >"$D/repo/.planning/config.json"
run_lint "$D" skill-mapping
assert_code "skill-mapping: a configuration that is not JSON" 1
assert_out "skill-mapping: the unreadable configuration is named" \
  '^skill-mapping: cannot read agent_skills of \.planning/config\.json$'
assert_no_out "skill-mapping: an unreadable configuration is no pass" '^ok +skill-mapping'

skill_mapping_env skill-mapping-wrong-shape
printf '{"agent_skills": {"gsd-executor": ".claude/skills/whole"}}\n' >"$D/repo/.planning/config.json"
run_lint "$D" skill-mapping
assert_code "skill-mapping: an agent whose skills are no array" 1
assert_out "skill-mapping: the wrong shape is reported as unreadable" '^skill-mapping: cannot read agent_skills'

skill_mapping_env skill-mapping-no-list
rm "$D/repo/governance/unmapped-skills.txt"
run_lint "$D" skill-mapping
assert_code "skill-mapping: a missing list" 1
assert_out "skill-mapping: the missing list is named" '^skill-mapping: governance/unmapped-skills\.txt is missing$'

skill_mapping_env skill-mapping-hostile
hostile_dir=$(printf 'a\nskill-mapping: forged line')
mkdir -p "$D/repo/.claude/skills/$hostile_dir"
printf -- '---\nname: hostile\n---\n' >"$D/repo/.claude/skills/$hostile_dir/SKILL.md"
git -C "$D/repo" add -f -- ".claude/skills/$hostile_dir/SKILL.md"
run_lint "$D" skill-mapping
assert_code "skill-mapping: a tracked skill whose directory name holds a newline" 1
assert_out "skill-mapping: one fixed message names the problem" '^skill-mapping: a tracked path under \.claude/skills/ holds a newline'
assert_no_out "skill-mapping: the name cannot start a line of its own" '^skill-mapping: forged line'

D=$TMP/skill-mapping-usage
run_check_script "$D" "$SCRIPT_DIR/lint/skill-mapping.sh"
assert_code "skill-mapping.sh: no work directory is a usage error" 2
assert_out "skill-mapping.sh: no work directory is a usage error" '^usage: skill-mapping\.sh <work-dir>$'

finish
