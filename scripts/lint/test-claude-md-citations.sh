#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the claude-md-citations step. The cases run the real git, awk and sort on fixture repositories, because the
# verdict of that step is theirs.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# ---------------------------------------------------------------------------------------------------------------------
# claude-md-citations: a project skill never quotes the name of a section or rule of the hand-written part of
# .claude/CLAUDE.md (ADR-0029). The fixture file has the hand names "Fixture instructions" and "Hand section"; the
# headings "Project", "Project Skills" and "Developer Profile" sit between GSD markers and are no names. The cases run the
# real git, awk and sort and use write_md of the harness (its text starts on line 3).
# citations_closing <count>: the pattern of the line that ends a failing step.
citations_closing() {
  echo "^claude-md-citations: citations: $1; every session loads \\.claude/CLAUDE\\.md, so a skill states its own step or" \
    "cites the ADR that owns the rule \\(ADR-0029\\)\$"
}

D=$TMP/cmc-allowed
make_env "$D"
write_md "$D/repo" .claude/skills/alpha/SKILL.md \
  "Regenerate ${BT}.claude/CLAUDE.md${BT} after the map refresh." \
  "Route a rule into the ${BT}## Hand section${BT} heading." \
  'The generated heading "Project Skills" is quoted, and so is "Project".' \
  'The words "Hand" and "section" stand apart.'
commit_all "$D/repo" "a skill that names the file, a code-span heading and apart words"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: a skill that only names the file or a heading in a code span" 0
assert_out "claude-md-citations: the step passes" '^ok +claude-md-citations'
assert_out "claude-md-citations: the passing line counts the names and the files read" \
  '^claude-md-citations: no citation of \.claude/CLAUDE\.md in \.claude/skills/ \(names: 2, files: 1\)$'

D=$TMP/cmc-planted
make_env "$D"
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Follow the rule "Hand section" of the file.'
commit_all "$D/repo" "a skill that quotes a section of .claude/CLAUDE.md"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: a skill that quotes a section name" 1
assert_out "claude-md-citations: the step fails" '^fail +claude-md-citations'
assert_out "claude-md-citations: the file, the line and the name are printed" \
  '^claude-md-citations: \.claude/skills/alpha/SKILL\.md:3: "Hand section" names a section or rule of \.claude/CLAUDE\.md$'
assert_out "claude-md-citations: the closing line counts the citations and names the owner" \
  "$(citations_closing 1)"

D=$TMP/cmc-wrapped
make_env "$D"
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'The rule "Hand' '  section" wraps onto the next line.'
write_md "$D/repo" .claude/skills/alpha/references/guide.md 'Intro.' '' 'It cites "Fixture instructions" here.'
commit_all "$D/repo" "a wrapped name and a name after a blank line"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: a name that wraps onto the next line" 1
assert_out "claude-md-citations: a wrapped name is reported on the line where its quote opens" \
  '^claude-md-citations: \.claude/skills/alpha/SKILL\.md:3: "Hand section" names a section or rule of \.claude/CLAUDE\.md$'
assert_out "claude-md-citations: a file below the skill directory is read, and the blank line does not move the line" \
  '^claude-md-citations: \.claude/skills/alpha/references/guide\.md:5: "Fixture instructions" names a section'
assert_out "claude-md-citations: two citations are counted" "$(citations_closing 2)"

D=$TMP/cmc-bold
make_env "$D"
printf '\n- **Fixture rule.** A hand rule.\n\n**Bold paragraph:** A hand paragraph.\n' >>"$D/repo/.claude/CLAUDE.md"
awk '{ print } $0 == "Fixture project text." { print ""; print "- **Generated rule.** A generated rule." }' \
  "$D/repo/.claude/CLAUDE.md" >"$D/claude-md.new"
cat "$D/claude-md.new" >"$D/repo/.claude/CLAUDE.md"
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Quote "Fixture rule" here.' 'Quote "Bold paragraph" here.' \
  'Quote "Generated rule" here.'
commit_all "$D/repo" "bold names of the hand-written part and a bold line of a generated section"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: the bold names of the hand-written part" 1
assert_out "claude-md-citations: a bold line that opens a list item is a name" \
  '^claude-md-citations: \.claude/skills/alpha/SKILL\.md:3: "Fixture rule" names a section'
assert_out "claude-md-citations: a bold paragraph opening loses its colon" \
  '^claude-md-citations: \.claude/skills/alpha/SKILL\.md:4: "Bold paragraph" names a section'
assert_no_out "claude-md-citations: a bold line between GSD markers is no name" '"Generated rule"'
assert_out "claude-md-citations: exactly two citations" "$(citations_closing 2)"

D=$TMP/cmc-no-claude-md
make_env "$D"
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Nothing quoted here.'
commit_all "$D/repo" "a skill and a missing .claude/CLAUDE.md"
rm "$D/repo/.claude/CLAUDE.md"
run_lint "$D" claude-md-citations
assert_code "claude-md-citations: .claude/CLAUDE.md is missing" 1
assert_out "claude-md-citations: the missing file is named" \
  '^claude-md-citations: \.claude/CLAUDE\.md is missing, so the step has no names to look for$'

D=$TMP/cmc-usage
run_check_script "$D" "$SCRIPT_DIR/lint/claude-md-citations.sh"
assert_code "claude-md-citations.sh: no work directory is a usage error" 2
assert_out "claude-md-citations.sh: no work directory is a usage error" '^usage: claude-md-citations\.sh <work-dir>$'

finish
