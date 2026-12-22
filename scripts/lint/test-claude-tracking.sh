#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the claude-tracking step. The cases run the real git, because the verdict of that step is git's view of the
# tree.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# ---------------------------------------------------------------------------------------------------------------------
# Claude tracking: the exceptions of .gitignore are the one list of tracked .claude/ files, and the step judges the index
# against them with the real git. The fixture .gitignore has the shape of the real one: a skill admitted as a whole
# directory (whole), and a skill that admits only its SKILL.md (only).

claude_tracking_env claude-tracking-clean
mkdir -p "$D/repo/.claude/skills/gsd-installed"
printf -- '---\nname: gsd-installed\n---\n' >"$D/repo/.claude/skills/gsd-installed/SKILL.md"
run_lint "$D" claude-tracking
assert_code "claude-tracking: the clean fixture, an untracked gsd-* skill and the untracked GSD installation" 0
assert_out "claude-tracking: the clean fixture passes" '^ok +claude-tracking'
assert_no_out "claude-tracking: the clean fixture has no finding" '^claude-tracking:'
assert_eq "claude-tracking: no tool is called" "$(called_tools "$D")" ""

claude_tracking_env claude-tracking-new
mkdir -p "$D/repo/.claude/skills/new-skill"
printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a skill that no exception admits" 1
assert_out "claude-tracking: the unadmitted skill directory is named" \
  '^claude-tracking: \.claude/skills/new-skill holds files that git does not track: SKILL\.md$'
assert_out "claude-tracking: the fix names .gitignore" '^  commit them, .* exception to \.gitignore '
assert_out "claude-tracking: the step is reported as failed" '^fail +claude-tracking'
run_lint "$D" --ci claude-tracking
assert_code "claude-tracking: the same finding under --ci" 1

claude_tracking_env claude-tracking-only
mkdir -p "$D/repo/.claude/skills/only/agents"
printf 'interface: {}\n' >"$D/repo/.claude/skills/only/agents/openai.yaml"
run_lint "$D" claude-tracking
assert_code "claude-tracking: an ignored file beside the SKILL.md of a SKILL.md-only skill" 1
assert_out "claude-tracking: the skill and the file are named" \
  '^claude-tracking: \.claude/skills/only holds files that git does not track: agents/openai\.yaml$'

claude_tracking_env claude-tracking-whole
printf 'notes\n' >"$D/repo/.claude/skills/whole/notes.md"
run_lint "$D" claude-tracking
assert_code "claude-tracking: an unadded file in a skill that is admitted as a whole" 1
assert_out "claude-tracking: the directory and the file are named" \
  '^claude-tracking: \.claude/skills/whole holds files that git does not track: notes\.md$'

claude_tracking_env claude-tracking-lookalike
mkdir -p "$D/repo/.claude/skills/whole-copy"
printf -- '---\nname: whole-copy\n---\n' >"$D/repo/.claude/skills/whole-copy/SKILL.md"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a directory that only looks like an admitted one" 1
assert_out "claude-tracking: the lookalike is named" '^claude-tracking: \.claude/skills/whole-copy holds files'
assert_no_out "claude-tracking: the admitted directory is not named" 'skills/whole holds'

claude_tracking_env claude-tracking-no-skill-md
mkdir -p "$D/repo/.claude/skills/half"
printf '!/.claude/skills/half/\n' >>"$D/repo/.gitignore"
printf 'notes\n' >"$D/repo/.claude/skills/half/notes.md"
claude_tracking_commit "$D/repo" "a skill directory without SKILL.md" .gitignore .claude/skills/half
run_lint "$D" claude-tracking
assert_code "claude-tracking: an admitted directory committed with no SKILL.md" 1
assert_out "claude-tracking: the directory and SKILL.md are named" \
  '^claude-tracking: \.claude/skills/half has tracked files but no tracked SKILL\.md$'

claude_tracking_env claude-tracking-forced-agent
mkdir -p "$D/repo/.claude/agents"
printf 'agent\n' >"$D/repo/.claude/agents/x.md"
git -C "$D/repo" add -f -- .claude/agents/x.md
claude_tracking_commit "$D/repo" "a forced agent"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a .claude file added with git add -f" 1
assert_out "claude-tracking: the forced file is named" \
  '^claude-tracking: \.claude/agents/x\.md is tracked, but \.gitignore ignores it'
assert_out "claude-tracking: the fix names git rm --cached" 'git rm --cached -- \.claude/agents/x\.md'

claude_tracking_env claude-tracking-forced-skill
mkdir -p "$D/repo/.claude/skills/forced"
printf -- '---\nname: forced\n---\n' >"$D/repo/.claude/skills/forced/SKILL.md"
git -C "$D/repo" add -f -- .claude/skills/forced/SKILL.md
claude_tracking_commit "$D/repo" "a forced skill"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a skill added with git add -f and no exception" 1
assert_out "claude-tracking: the forced skill file is named" \
  '^claude-tracking: \.claude/skills/forced/SKILL\.md is tracked, but \.gitignore ignores it'

# The verdict depends on the index and the .gitignore files of the repository, not on the machine's ignore settings.
claude_tracking_env claude-tracking-machine
mkdir -p "$D/repo/.claude/skills/new-skill"
printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
printf '/.claude/skills/new-skill/\n/.claude/CLAUDE.md\n' >"$D/repo/.git/info/exclude"
printf '/.claude/skills/new-skill/\n/.claude/CLAUDE.md\n' >"$D/machine-ignore"
git -C "$D/repo" config core.excludesFile "$D/machine-ignore"
run_lint "$D" claude-tracking
assert_code "claude-tracking: an untracked skill that .git/info/exclude and core.excludesFile list" 1
assert_out "claude-tracking: the skill is still named" '^claude-tracking: \.claude/skills/new-skill holds files'
assert_no_out "claude-tracking: a tracked file that those lists ignore is no finding" 'CLAUDE\.md'

claude_tracking_env claude-tracking-hostile
mkdir -p "$D/repo/.claude/skills/new-skill"
printf 'x\n' >"$D/repo/.claude/skills/new-skill/$(printf 'a\nclaude-tracking: forged line')"
run_lint "$D" claude-tracking
assert_code "claude-tracking: a file name with a newline" 1
assert_no_out "claude-tracking: the name cannot start a line of its own" '^claude-tracking: forged line'

claude_tracking_env claude-tracking-all
mkdir -p "$D/repo/.claude/skills/new-skill" "$D/repo/.claude/skills/only/agents" "$D/repo/.claude/agents"
printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
printf 'interface: {}\n' >"$D/repo/.claude/skills/only/agents/openai.yaml"
printf 'agent\n' >"$D/repo/.claude/agents/x.md"
git -C "$D/repo" add -f -- .claude/agents/x.md
claude_tracking_commit "$D/repo" "a forced agent"
run_lint "$D" claude-tracking
assert_code "claude-tracking: three kinds of finding in one fixture" 1
assert_out "claude-tracking: the unadmitted skill is named" '^claude-tracking: \.claude/skills/new-skill holds files'
assert_out "claude-tracking: the ignored file of a SKILL.md-only skill is named" \
  '^claude-tracking: \.claude/skills/only holds files .*agents/openai\.yaml'
assert_out "claude-tracking: the forced file is named too" '^claude-tracking: \.claude/agents/x\.md is tracked'

# A copy of lint.sh and its check scripts without the facts about .claude/ fails and names the library.
mkdir -p "$TMP/no-claude-files/scripts/lib"
cp "$LINT" "$TMP/no-claude-files/scripts/lint.sh"
cp -R "$SCRIPT_DIR/lint" "$TMP/no-claude-files/scripts/lint"
cp "$SCRIPT_DIR/lib/claude-md-sections.sh" "$TMP/no-claude-files/scripts/lib/claude-md-sections.sh"
D=$TMP/claude-no-claude-files
make_env "$D"
real_lint=$LINT
LINT=$TMP/no-claude-files/scripts/lint.sh
run_lint "$D" claude-tracking
LINT=$real_lint
assert_code "lint: a missing scripts/lib/claude-files.sh fails the run" 1
assert_out "lint: a missing scripts/lib/claude-files.sh is named" '^lint: cannot load scripts/lib/claude-files\.sh$'

D=$TMP/claude-tracking-usage
run_check_script "$D" "$SCRIPT_DIR/lint/claude-tracking.sh"
assert_code "claude-tracking.sh: no work directory is a usage error" 2
assert_out "claude-tracking.sh: no work directory is a usage error" '^usage: claude-tracking\.sh <work-dir>$'

finish
