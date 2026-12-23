#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the claude-md step. The fake `node` of the harness plays the GSD generator, so the cases prove what the step
# does with each answer of the generator, without a GSD installation.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# ---------------------------------------------------------------------------------------------------------------------
# claude-md: the sections between the GSD markers of .claude/CLAUDE.md must equal what generate-claude-md writes. The fake
# `node` plays the generator: by default it leaves the copy of the file as it is (and appends the profile placeholder), so
# the committed file passes; a case file `generated-claude-md` is the text that the generator writes instead.

# edit_claude_md <sed expression>...: rewrites .claude/CLAUDE.md of the repository in $D with sed and commits it.
edit_claude_md() {
  sed "$@" "$D/repo/.claude/CLAUDE.md" >"$D/claude-md.new"
  cat "$D/claude-md.new" >"$D/repo/.claude/CLAUDE.md"
  commit_all "$D/repo" "edit CLAUDE.md"
}

# claude_md_snapshot: remembers .claude/CLAUDE.md of $D, for assert_claude_md_untouched.
claude_md_snapshot() {
  claude_before=$(cksum <"$D/repo/.claude/CLAUDE.md")
}

# assert_claude_md_untouched <name>: the step never writes the file, and it leaves no temporary file behind.
assert_claude_md_untouched() {
  assert_eq "$1: .claude/CLAUDE.md is not written" "$(cksum <"$D/repo/.claude/CLAUDE.md")" "$claude_before"
  assert_eq "$1: no temporary file is left" "$(find "$D/tmp" -mindepth 1 | wc -l | tr -d ' ')" "0"
}

D=$TMP/claude-pass
make_env "$D"
claude_md_snapshot
run_lint "$D" claude-md
assert_code "claude-md: the committed file equals the generated one" 0
assert_out "claude-md: the step passes" '^ok +claude-md'
assert_out "claude-md: the success line names the section count and the GSD version" \
  '^claude-md: 3 sections equal what generate-claude-md writes \(GSD 1\.0\.0\)$'
assert_calls "$D" \
  "claude-md: node asks the identity first" '^node .*/\.claude/gsd-core/bin/gsd-tools\.cjs runtime-identity --raw '
assert_calls "$D" "claude-md: node writes into a copy, never into the file" \
  '^node .*/gsd-tools\.cjs generate-claude-md --output .*/copy\.md '
assert_no_calls "$D" "claude-md: the real file is never the output" 'output \.claude/CLAUDE\.md'
assert_claude_md_untouched "claude-md"
run_lint "$D" --ci claude-md
assert_code "claude-md under --ci" 0
sed 's/^Hand text before the sections\.$/Hand text that the generator keeps.\nOne more hand line./' \
  "$D/repo/.claude/CLAUDE.md" >"$D/generated-claude-md"
run_lint "$D" claude-md
assert_code "claude-md: text outside the markers is not compared" 0
assert_out "claude-md: a marker inside a sentence is no marker" '3 sections equal'
assert_claude_md_untouched "claude-md hand text"

D=$TMP/claude-body
make_env "$D"
claude_md_snapshot
sed 's/^Fixture project text\.$/Changed by the generator./' "$D/repo/.claude/CLAUDE.md" >"$D/generated-claude-md"
run_lint "$D" claude-md
assert_code "claude-md: a changed section body" 1
assert_out "claude-md: a changed section body: the step fails" '^fail +claude-md'
assert_out "claude-md: a changed section body: the summary names the step" 'failed steps: claude-md'
assert_out "claude-md: the section is named" '^claude-md: section project differs from what generate-claude-md writes$'
assert_out "claude-md: the diff has the committed header" '^--- \.claude/CLAUDE\.md'
assert_out "claude-md: the diff has the generated header" '^\+\+\+ generate-claude-md'
assert_out "claude-md: the diff shows the committed line" '^-Fixture project text\.$'
assert_out "claude-md: the diff shows the generated line" '^\+Changed by the generator\.$'
assert_out "claude-md: the output says where the text belongs" \
  '^where it belongs: .*\.planning/PROJECT\.md.*What This Is, Core Value and Constraints'
assert_out "claude-md: the hint says who writes the sections and where the docs are" \
  '^hint: text between the GSD markers is written only by generate-claude-md; .*docs/tooling\.md#lint'
assert_out "claude-md: the hint names the regeneration command" \
  'node \.claude/gsd-core/bin/gsd-tools\.cjs generate-claude-md'
assert_no_out "claude-md: a section that is equal is not named" 'section skills'
assert_claude_md_untouched "claude-md body"
run_lint "$D" --ci claude-md
assert_code "claude-md: a changed section body under --ci" 1

D=$TMP/claude-marker
make_env "$D"
sed 's|source:PROJECT\.md|source:codebase/OTHER.md|' "$D/repo/.claude/CLAUDE.md" >"$D/generated-claude-md"
run_lint "$D" claude-md
assert_code "claude-md: a changed start marker" 1
assert_out "claude-md: a changed start marker: the section is named" '^claude-md: section project differs from '
assert_out "claude-md: a changed start marker: the diff shows the committed marker" \
  '^-<!-- GSD:project-start source:PROJECT\.md -->$'
assert_out "claude-md: a changed start marker: the diff shows the generated marker" \
  '^\+<!-- GSD:project-start source:codebase/OTHER\.md -->$'

D=$TMP/claude-missing-section
make_env "$D"
write_claude_md "$D/generated-claude-md"
edit_claude_md '/^<!-- GSD:skills-start/,/^<!-- GSD:skills-end -->$/d'
run_lint "$D" claude-md
assert_code "claude-md: a section missing from the committed file" 1
assert_out "claude-md: a missing section is named" '^claude-md: section skills is missing from \.claude/CLAUDE\.md$'
assert_out "claude-md: a missing section: the diff shows the text that is missing" '^\+## Project Skills$'
assert_out "claude-md: a missing section: the output says where it belongs" \
  '^where it belongs: the description in the front matter of each skill.s SKILL\.md'

D=$TMP/claude-extra-section
make_env "$D"
printf '\n<!-- GSD:extra-start -->\n\n## Extra\n\nHand text inside markers.\n<!-- GSD:extra-end -->\n' \
  >>"$D/repo/.claude/CLAUDE.md"
commit_all "$D/repo" "a hand-written section between GSD markers"
run_lint "$D" claude-md
assert_code "claude-md: a section that generate-claude-md does not write" 1
assert_out "claude-md: an unknown section is named" '^claude-md: section extra is not generated by generate-claude-md$'
assert_out "claude-md: an unknown section: the output says it is no section of the generator" \
  '^where it belongs: not a section of generate-claude-md'

D=$TMP/claude-profile
make_env "$D"
edit_claude_md 's/^> Profile not yet configured\..*$/> A generated profile of a person./'
run_lint "$D" claude-md
assert_code "claude-md: a profile that is not the placeholder" 1
assert_out "claude-md: the profile section is named" '^claude-md: section profile differs from '
assert_out "claude-md: the profile belongs to GSD's placeholder" \
  '^where it belongs: GSD.s placeholder, because a generated profile describes a person'

# Malformed markers in the committed file fail with the line number, and the generator never runs.
claude_md_bad() { # <case name> <expected message regex> <sed expression>...
  local case_name=$1 expected=$2
  shift 2
  D=$TMP/claude-bad-$case_name
  make_env "$D"
  edit_claude_md "$@"
  run_lint "$D" claude-md
  assert_code "claude-md: $case_name" 1
  assert_out "claude-md: $case_name: names the file, the line and the problem" "$expected"
  assert_no_calls "$D" "claude-md: $case_name: the generator does not run" 'generate-claude-md'
}
claude_md_bad "nested" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: section skills starts inside section project, which started on line 5 and has no end marker$' \
  '/^<!-- GSD:project-end -->$/d'
claude_md_bad "unterminated" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: section extra has no end marker$' \
  '/^Hand text after the sections\.$/a\
<!-- GSD:extra-start -->'
claude_md_bad "duplicate" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: section project appears twice, first on line 5$' \
  '/^## Hand section$/i\
<!-- GSD:project-start source:PROJECT.md -->\
Again.\
<!-- GSD:project-end -->'
claude_md_bad "stray-end" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: end marker of section extra has no start marker$' \
  '/^## Hand section$/i\
<!-- GSD:extra-end -->'
claude_md_bad "wrong-end" '^claude-md: \.claude/CLAUDE\.md:[0-9]+: end marker of section skills inside section project$' \
  's/^<!-- GSD:project-end -->$/<!-- GSD:skills-end -->/'

# A shared library whose splitter program is empty fails the step instead of finding no section on either side. The case
# runs a copy of lint.sh and scripts/lint/, whose claude-md check loads the libraries beside its own directory.
mkdir -p "$TMP/empty-program/scripts/lib"
cp "$LINT" "$TMP/empty-program/scripts/lint.sh"
cp -R "$SCRIPT_DIR/lint" "$TMP/empty-program/scripts/lint"
{
  cat "$SCRIPT_DIR/lib/claude-md-sections.sh"
  echo 'claude_md_split_program() { :; }'
} >"$TMP/empty-program/scripts/lib/claude-md-sections.sh"
cp "$SCRIPT_DIR/lib/claude-files.sh" "$SCRIPT_DIR/lib/gsd.sh" "$SCRIPT_DIR/lib/main-checkout.sh" \
  "$TMP/empty-program/scripts/lib/"
D=$TMP/claude-empty-program
make_env "$D"
real_lint=$LINT
LINT=$TMP/empty-program/scripts/lint.sh
run_lint "$D" claude-md
LINT=$real_lint
assert_code "claude-md: a splitter program that is empty fails the step" 1
assert_out "claude-md: a splitter program that is empty names the shared file" 'cannot build the splitter program'

# A copy of lint.sh and scripts/lint/ without the shared libraries fails and names the library.
mkdir -p "$TMP/no-library/scripts"
cp "$LINT" "$TMP/no-library/scripts/lint.sh"
cp -R "$SCRIPT_DIR/lint" "$TMP/no-library/scripts/lint"
D=$TMP/claude-no-library
make_env "$D"
real_lint=$LINT
LINT=$TMP/no-library/scripts/lint.sh
run_lint "$D" claude-md
LINT=$real_lint
assert_code "lint: a missing shared library fails the run" 1
assert_out "lint: a missing shared library is named" '^lint: cannot load scripts/lib/claude-md-sections\.sh$'

# A copy that has every shared library but one never goes on without it.
for library in gsd.sh main-checkout.sh; do
  mkdir -p "$TMP/no-$library/scripts"
  cp "$LINT" "$TMP/no-$library/scripts/lint.sh"
  cp -R "$SCRIPT_DIR/lint" "$TMP/no-$library/scripts/lint"
  cp -R "$SCRIPT_DIR/lib" "$TMP/no-$library/scripts/lib"
  rm "$TMP/no-$library/scripts/lib/$library"
  D=$TMP/claude-no-$library
  make_env "$D"
  real_lint=$LINT
  LINT=$TMP/no-$library/scripts/lint.sh
  run_lint "$D" claude-md
  LINT=$real_lint
  assert_code "lint: a copy without $library fails the run" 1
  assert_out "lint: a copy without $library says cannot load scripts/lib/$library" \
    "^lint: cannot load scripts/lib/$library\$"
done

D=$TMP/claude-fallback
make_env "$D"
printf '{"action":"updated","sections_generated":["project"],"sections_fallback":["stack","conventions"],"sections_skipped":[]}\n' \
  >"$D/generate-json"
run_lint "$D" claude-md
assert_code "claude-md: sections that fell back to GSD's placeholder text" 1
assert_out "claude-md: a fallback names the section and its source" \
  "^claude-md: section stack fell back to GSD's placeholder text because its source is missing: \\.planning/codebase/STACK\\.md\$"
assert_out "claude-md: every fallback is named" \
  "^claude-md: section conventions fell back to GSD's placeholder text because its source is missing: \\.planning/codebase/CONVENTIONS\\.md\$"
printf '{"action":"skipped","reason":"no GSD markers","sections_fallback":[]}\n' >"$D/generate-json"
run_lint "$D" claude-md
assert_code "claude-md: an action that is not updated" 1
assert_out "claude-md: the action is named" 'generate-claude-md reported action skipped instead of updated'
printf 'not json at all\n' >"$D/generate-json"
run_lint "$D" claude-md
assert_code "claude-md: a report that is not JSON" 1
assert_out "claude-md: the missing report is named" 'generate-claude-md printed no JSON report'

D=$TMP/claude-generator-fails
make_env "$D"
claude_md_snapshot
touch "$D/fail-node"
run_lint "$D" claude-md
assert_code "claude-md: a failing generator" 1
assert_out "claude-md: a failing generator is named" '^claude-md: generate-claude-md failed \(exit 1\):$'
assert_out "claude-md: its standard error is printed" 'fake node: cannot read \.planning/codebase/STACK\.md'
assert_claude_md_untouched "claude-md generator failure"

D=$TMP/claude-no-generator
make_env "$D"
rm "$D/repo/.claude/gsd-core/bin/gsd-tools.cjs"
run_lint "$D" claude-md
assert_code "claude-md: no GSD installation" 1
assert_out "claude-md: the missing installation is named" '^claude-md: no GSD installation found'
assert_out "claude-md: the install command of the pin is printed" \
  'npx -y @opengsd/gsd-core@1\.0\.0 --claude --local'
assert_out "claude-md: the CI step that provides GSD is named" 'Fetch the pinned GSD for the claude-md check'
assert_no_calls "$D" "claude-md: no installation, no node" '^node '
run_lint "$D" --ci claude-md
assert_code "claude-md: no GSD installation under --ci" 1
assert_out "claude-md: no GSD installation under --ci: the step fails and never skips" '^fail +claude-md'

D=$TMP/claude-identity
make_env "$D"
printf '1.2.3\n' >"$D/node-version"
run_lint "$D" claude-md
assert_code "claude-md: GSD of another version than the pin" 1
assert_out "claude-md: the version and the pin are named" \
  '@opengsd/gsd-core 1\.2\.3, but governance/gsd-version pins 1\.0\.0'
assert_out "claude-md: the reinstall command is printed" 'npx -y @opengsd/gsd-core@1\.0\.0 --claude --local'
assert_no_calls "$D" "claude-md: another version never generates" 'generate-claude-md'
rm "$D/node-version"
printf 'some-other-package\n' >"$D/node-package"
run_lint "$D" claude-md
assert_code "claude-md: another package than @opengsd/gsd-core" 1
assert_out "claude-md: the package is named" 'some-other-package 1\.0\.0, but governance/gsd-version pins 1\.0\.0'
rm "$D/node-package"
touch "$D/fail-identity"
run_lint "$D" claude-md
assert_code "claude-md: runtime-identity fails" 1
assert_out "claude-md: a failing runtime-identity is named with its standard error" 'fake node: identity failed'
assert_no_calls "$D" "claude-md: no identity, no generation" 'generate-claude-md'

D=$TMP/claude-pin
make_env "$D"
printf 'latest\n' >"$D/repo/governance/gsd-version"
commit_all "$D/repo" "a pin that is no version"
run_lint "$D" claude-md
assert_code "claude-md: a malformed pin" 1
assert_out "claude-md: a malformed pin is named" '^claude-md: governance/gsd-version must hold one plain version'
assert_no_calls "$D" "claude-md: a malformed pin: no node" '^node '
printf '1.0.0\n2.0.0\n' >"$D/repo/governance/gsd-version"
commit_all "$D/repo" "two lines in the pin"
run_lint "$D" claude-md
assert_code "claude-md: a pin of two lines" 1
git -C "$D/repo" rm -q governance/gsd-version
commit_all "$D/repo" "no pin"
run_lint "$D" claude-md
assert_code "claude-md: a missing pin" 1
assert_out "claude-md: a missing pin is named" '^claude-md: governance/gsd-version is missing'

D=$TMP/claude-no-file
make_env "$D"
git -C "$D/repo" rm -q .claude/CLAUDE.md
commit_all "$D/repo" "no CLAUDE.md"
run_lint "$D" claude-md
assert_code "claude-md: a missing .claude/CLAUDE.md" 1
assert_out "claude-md: a missing file is named" '^claude-md: \.claude/CLAUDE\.md is missing'
assert_out "claude-md: a missing file: the regeneration command is named" \
  'node \.claude/gsd-core/bin/gsd-tools\.cjs generate-claude-md'

# Skills: the generator lists every skill directory that holds a SKILL.md, tracked or not, except gsd-*. A skill that git
# does not track would change the table here and not in CI, so the step fails on it.
D=$TMP/claude-skills
make_env "$D"
mkdir -p "$D/repo/.claude/skills/fixture" "$D/repo/.claude/skills/gsd-installed" "$D/repo/.claude/skills/no-skill-md"
printf -- '---\nname: fixture\n---\n' >"$D/repo/.claude/skills/fixture/SKILL.md"
commit_all "$D/repo" "a tracked skill"
printf -- '---\nname: gsd-installed\n---\n' >"$D/repo/.claude/skills/gsd-installed/SKILL.md"
printf 'notes\n' >"$D/repo/.claude/skills/no-skill-md/notes.txt"
run_lint "$D" claude-md
assert_code "claude-md: a tracked skill, an untracked gsd-* skill and a directory without SKILL.md" 0
mkdir -p "$D/repo/.claude/skills/new-skill" "$D/repo/.agents/skills/other"
printf -- '---\nname: new-skill\n---\n' >"$D/repo/.claude/skills/new-skill/SKILL.md"
printf -- '---\nname: other\n---\n' >"$D/repo/.agents/skills/other/SKILL.md"
run_lint "$D" claude-md
assert_code "claude-md: untracked skills" 1
assert_out "claude-md: an untracked skill of .claude/skills is named" \
  '^claude-md: the skill \.claude/skills/new-skill/SKILL\.md is not tracked by git'
assert_out "claude-md: an untracked skill of .agents/skills is named" \
  '^claude-md: the skill \.agents/skills/other/SKILL\.md is not tracked by git'
assert_no_out "claude-md: a tracked skill is not named" 'skills/fixture/SKILL'
assert_no_out "claude-md: a gsd-* skill is not named" 'gsd-installed'

# Isolation: node runs with PATH, HOME and a GSD_HOME of its own, so no user-level GSD state changes the text.
D=$TMP/claude-isolation
make_env "$D"
EXTRA_ENV='GSD_RUNTIME=codex GSD_WORKSTREAM=other GSD_HOME=/nonexistent/gsd-home GH_TOKEN=job-token' run_lint "$D" claude-md
assert_code "claude-md: GSD variables in the environment" 0
assert_eq "claude-md: node was started twice, the identity and the generation" "$(grep -c . "$D/node-env.log")" "2"
assert_eq "claude-md: GSD_RUNTIME and GSD_WORKSTREAM do not reach node, GSD_HOME is the step's own directory" \
  "$(grep -c "^GSD_RUNTIME=unset GSD_WORKSTREAM=unset GSD_HOME=$D/tmp/[^ ]*/gsd-home HOME=$D/home LINT_ROOT=unset\$" \
    "$D/node-env.log")" "2"
assert_no_calls "$D" "claude-md: no tool sees the token" 'token=yes'

# A linked worktree has no GSD installation of its own: the step uses the main checkout's and says so.
D=$TMP/claude-worktree
make_env "$D"
git -C "$D/repo" worktree add -q -b linked "$D/wt"
ROOT_OVERRIDE="$D/wt" run_lint "$D" claude-md
assert_code "claude-md: a linked worktree without GSD" 0
assert_out "claude-md: a linked worktree: a notice names the main checkout" \
  '^notice: claude-md: .* the GSD of the main checkout'
assert_calls "$D" "claude-md: a linked worktree: node is the main checkout's" \
  '^node .*/repo/\.claude/gsd-core/bin/gsd-tools\.cjs runtime-identity '
assert_no_calls "$D" "claude-md: a linked worktree: the tools of the worktree are not used" '/wt/\.claude/gsd-core'
rm "$D/repo/.claude/gsd-core/bin/gsd-tools.cjs"
ROOT_OVERRIDE="$D/wt" run_lint "$D" claude-md
assert_code "claude-md: a linked worktree and a main checkout without GSD" 1
assert_out "claude-md: a linked worktree without any GSD names the install command" 'npx -y @opengsd/gsd-core@1\.0\.0'

# Without node the preflight fails before any step runs.
D=$TMP/claude-no-node
make_env "$D"
rm "$D/bin/node"
run_lint "$D" claude-md
assert_code "claude-md without node" 1
assert_out "claude-md without node: names the tool" 'missing tool\(s\) for the selected steps: node'
assert_out "claude-md without node: names the fix" 'mise install'
assert_no_out "claude-md without node: no step ran" '==> claude-md'

D=$TMP/claude-md-usage
run_check_script "$D" "$SCRIPT_DIR/lint/claude-md.sh"
assert_code "claude-md.sh: no work directory is a usage error" 2
assert_out "claude-md.sh: no work directory is a usage error" '^usage: claude-md\.sh <work-dir>$'

finish
