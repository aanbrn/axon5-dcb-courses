#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the link-cycles step. The cases run the real awk and sort on fixture repositories, because the verdict of that
# step is theirs.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# ---------------------------------------------------------------------------------------------------------------------
# link-cycles: the links between the Markdown artifacts of a fixture repository must form no cycle (ADR-0029). The cases
# run the real awk and sort, and run lint.sh only through run_lint, which starts it under `env -i`.

D=$TMP/lc-inline
make_env "$D"
write_md "$D/repo" docs/a.md 'See [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md#top).'
commit_all "$D/repo" "two artifacts"
run_lint "$D" link-cycles
assert_code "link-cycles: two artifacts through inline links" 1
assert_out "link-cycles: the step fails" '^fail +link-cycles'
assert_out "link-cycles: a cycle of two" '^cycle of 2 artifacts:$'
assert_out "link-cycles: the first link is named with file and line" '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'
assert_out "link-cycles: the second link is named with file and line" '^  docs/b\.md -> docs/a\.md: docs/b\.md:3$'
assert_out "link-cycles: the closing line counts the cycles and names the rule" \
  '^link-cycles: 1 cycle\(s\); keep the link that uses what the other artifact owns and drop the one that only ''mentions it \(ADR-0029\)$'
FIRST_REPORT=$(sed -n '/^cycle of/,/^link-cycles:/p' <<<"$OUT")
run_lint "$D" link-cycles
assert_eq "link-cycles: the same failing fixture gives the same report" \
  "$(sed -n '/^cycle of/,/^link-cycles:/p' <<<"$OUT")" \
  "$FIRST_REPORT"
assert_eq "link-cycles: the report holds only printable ASCII" \
  "$(env LC_ALL=C grep -c '[^[:print:][:space:]]' <<<"$OUT")" "0"

D=$TMP/lc-forms
make_env "$D"
write_md "$D/repo" docs/a.md "Uses ${BT}docs/b.md${BT}."
write_md "$D/repo" docs/b.md "Uses the skill ${BT}alpha${BT}."
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'The skill.'
write_md "$D/repo" .claude/skills/alpha/references/r.md 'Back to [a](../../../../docs/a.md).'
commit_all "$D/repo" "three artifacts across three forms, a skill as one artifact"
run_lint "$D" link-cycles
assert_code "link-cycles: three artifacts across the three forms" 1
assert_out "link-cycles: a cycle of three" '^cycle of 3 artifacts:$'
assert_out "link-cycles: a skill directory is one artifact" \
  '^  \.claude/skills/alpha/ -> docs/a\.md: \.claude/skills/alpha/references/r\.md:3$'
assert_out "link-cycles: a code span with a path is a link" '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'
assert_out "link-cycles: a code span with a skill name is a link" \
  '^  docs/b\.md -> \.claude/skills/alpha/: docs/b\.md:3$'

D=$TMP/lc-skill-path
make_env "$D"
write_md "$D/repo" docs/a.md 'The text names .claude/skills/alpha/SKILL.md without a code span.'
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Back to [a](/docs/a.md).'
commit_all "$D/repo" "a skill path in plain text"
run_lint "$D" link-cycles
assert_code "link-cycles: an occurrence of a skill path in a line is a link" 1
assert_out "link-cycles: the occurrence is named" '^  docs/a\.md -> \.claude/skills/alpha/: docs/a\.md:3$'

D=$TMP/lc-reference
make_env "$D"
write_md "$D/repo" docs/a.md '[ref]: b.md'
write_md "$D/repo" docs/b.md 'See [a](a.md).'
commit_all "$D/repo" "a reference definition"
run_lint "$D" link-cycles
assert_code "link-cycles: a reference definition closes a cycle" 1
assert_out "link-cycles: the reference definition is named" '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'

# Fenced code is not read: the fence rules are those of CommonMark (ADR-0029).
D=$TMP/lc-fence
make_env "$D"
write_md "$D/repo" docs/a.md \
  'A backtick fence with a tilde line and a reference definition inside it:' \
  "${BT}${BT}${BT}markdown" \
  "See [b](b.md) and ${BT}docs/b.md${BT}." \
  '~~~' \
  '[ref]: b.md' \
  "   ${BT}${BT}${BT}" \
  'A tilde fence closed by a longer run, with a shorter run inside it:' \
  '~~~~' \
  'See [b](b.md).' \
  '~~~' \
  'See [b](b.md).' \
  '~~~~~~ ' \
  'No link is left in this file.'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "links inside fenced code blocks"
run_lint "$D" link-cycles
assert_code "link-cycles: a link inside a fenced code block is no link" 0
assert_out "link-cycles: the fenced links are not counted" \
  '^link-cycles: 1 dependency from 1 link between 2 artifacts, no cycle$'

D=$TMP/lc-fence-edges
make_env "$D"
write_md "$D/repo" docs/a.md \
  'The fence below is closed, so the link after it counts:' \
  "${BT}${BT}${BT}" \
  'See [b](b.md).' \
  "${BT}${BT}${BT}" \
  'After the fence: [b](b.md).' \
  "${BT}${BT}${BT}x${BT}${BT}${BT} is a code span, not a fence, so this link counts: [b](b.md)." \
  "    ${BT}${BT}${BT}" \
  'An indent of four spaces is no fence, so this link counts too: [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "the lines around a fence"
run_lint "$D" link-cycles
assert_code "link-cycles: the lines around a fenced code block are read" 1
assert_no_out "link-cycles: the link inside the fence is not named" 'docs/a\.md:5'
assert_out "link-cycles: the links after the fence, after a code span and after an indented fence line are named" \
  '^  docs/a\.md -> docs/b\.md: docs/a\.md:7 docs/a\.md:8 docs/a\.md:10$'

D=$TMP/lc-fence-open
make_env "$D"
write_md "$D/repo" docs/a.md \
  'A fence that never closes runs to the end of the file:' \
  "${BT}${BT}${BT}" \
  'See [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "a fence that never closes"
run_lint "$D" link-cycles
assert_code "link-cycles: an unclosed fence hides the rest of the file" 0

# Link targets are read as in CommonMark: percent escapes, the <...> form, parentheses and titles.
D=$TMP/lc-percent
make_env "$D"
write_md "$D/repo" docs/c.md 'See [d](d%20e.md).'
write_md "$D/repo" "docs/d e.md" 'Back to [c](c.md).'
commit_all "$D/repo" "a cycle through a name with a space, written with a percent escape"
run_lint "$D" link-cycles
assert_code "link-cycles: a percent escape resolves to a name with a space" 1
assert_out "link-cycles: the escaped target is named by its path" '^  docs/c\.md -> docs/d e\.md: docs/c\.md:3$'
assert_out "link-cycles: the link back is named" '^  docs/d e\.md -> docs/c\.md: docs/d e\.md:3$'

D=$TMP/lc-angle
make_env "$D"
write_md "$D/repo" docs/c.md 'See [d](<d e.md> "a title") and [x](<missing file.md>).'
write_md "$D/repo" "docs/d e.md" 'Back to [c](c.md).'
commit_all "$D/repo" "a cycle through a name with a space, written in angle brackets"
run_lint "$D" link-cycles
assert_code "link-cycles: an angle-bracket target may hold spaces" 1
assert_out "link-cycles: the angle-bracket target is named by its path" '^  docs/c\.md -> docs/d e\.md: docs/c\.md:3$'

D=$TMP/lc-parens
make_env "$D"
write_md "$D/repo" docs/c.md 'See [f](f(1).md), then [g](g\(2\).md "t (x)") and [h](h.md (a title)).'
write_md "$D/repo" "docs/f(1).md" 'Back to [c](c.md).'
write_md "$D/repo" "docs/g(2).md" 'Back to [c](c.md).'
write_md "$D/repo" docs/h.md 'Back to [c](c.md).'
commit_all "$D/repo" "targets with parentheses and titles"
run_lint "$D" link-cycles
assert_code "link-cycles: parentheses and titles in a target" 1
assert_out "link-cycles: a balanced pair of parentheses is part of the target" \
  '^  docs/c\.md -> docs/f\(1\)\.md: docs/c\.md:3$'
assert_out "link-cycles: an escaped pair of parentheses is part of the target" \
  '^  docs/c\.md -> docs/g\(2\)\.md: docs/c\.md:3$'
assert_out "link-cycles: a title in parentheses ends the target" '^  docs/c\.md -> docs/h\.md: docs/c\.md:3$'

D=$TMP/lc-utf8
make_env "$D"
write_md "$D/repo" docs/c.md 'See [d](note%C3%A9.md).'
write_md "$D/repo" $'docs/note\xc3\xa9.md' 'Back to [c](c.md).'
commit_all "$D/repo" "a cycle through a name with a non-ASCII letter, written with percent escapes"
run_lint "$D" link-cycles
assert_code "link-cycles: percent escapes of a UTF-8 name resolve" 1
assert_out "link-cycles: the escaped UTF-8 target is named" '^  docs/c\.md -> docs/note.*\.md: docs/c\.md:3$'

D=$TMP/lc-malformed
make_env "$D"
write_md "$D/repo" docs/a.md \
  'An unclosed [b](b.md and a space in a bare target [b](b c.md) are no links.' \
  'A broken angle form [b](<b.md) and a stray percent [b](100%.md) are none either.' \
  'A title that never ends [b](b.md "title) is none.'
write_md "$D/repo" docs/b.md 'See [a](a.md).'
write_md "$D/repo" "docs/b c.md" 'See [a](a.md).'
commit_all "$D/repo" "link-like text that is no link"
run_lint "$D" link-cycles
assert_code "link-cycles: link-like text that CommonMark does not read as a link" 0

D=$TMP/lc-not-links
make_env "$D"
write_md "$D/repo" docs/a.md \
  'Citations: ADR-0001, UP-0001, D-16, 261214-ssv and 2026-12-14.' \
  "A bare name ${BT}README.md${BT} is no link, and a name without a slash never is." \
  'A URL https://example.invalid/docs/b.md and [a site](https://example.invalid/docs/b.md) are no links.' \
  'An anchor [here](#top), a self link [a](a.md) and a missing file [m](missing.md) are none either.' \
  "Neither are ${BT}docs/missing.md${BT} and ${BT}docs/untracked.md${BT}, nor a glob like ${BT}docs/**/*.md${BT}."
write_md "$D/repo" docs/b.md 'See [a](a.md).'
write_md "$D/repo" README.md 'See [a](docs/a.md).'
write_md "$D/repo" .claude/skills/beta/SKILL.md 'See [r](references/r.md).'
write_md "$D/repo" .claude/skills/beta/references/r.md 'Back to [the skill](../SKILL.md).'
commit_all "$D/repo" "text that is no link"
write_md "$D/repo" docs/untracked.md 'See [a](a.md).'
run_lint "$D" link-cycles
assert_code "link-cycles: nothing counts that is no link" 0
assert_out "link-cycles: the step passes" '^ok +link-cycles'
assert_out "link-cycles: only the two real links are counted" \
  '^link-cycles: 2 dependencies from 2 links between 3 artifacts, no cycle$'

# The summary line counts links and dependencies apart: two links on two lines to one artifact are one dependency, and
# two forms to one artifact on one line are one link.
D=$TMP/lc-counts
make_env "$D"
write_md "$D/repo" docs/a.md "See [b](b.md) and ${BT}docs/b.md${BT} on one line." 'And [b](b.md) again on another.'
write_md "$D/repo" docs/b.md 'No link here.'
commit_all "$D/repo" "two links to one artifact"
run_lint "$D" link-cycles
assert_code "link-cycles: two links to one artifact" 0
assert_out "link-cycles: the line counts links and dependencies apart, and the singular is right" \
  '^link-cycles: 1 dependency from 2 links between 2 artifacts, no cycle$'

D=$TMP/lc-records
make_env "$D"
RECORDS='docs/adr/0001-x.md docs/upstream/0001-x.md docs/event-model/x.md .planning/phases/01-x/01-01-PLAN.md
.planning/quick/q/q-PLAN.md .planning/todos/pending/t.md .planning/debug/d.md .planning/spikes/s.md .planning/seeds/s.md
.planning/research/r.md .planning/notes/n.md .planning/RETROSPECTIVE.md .planning/knowledge-reconciliation.md
.planning/v9-MILESTONE-AUDIT.md .planning/REQUIREMENTS.md'
RECORD_LINES=()
for record in $RECORDS; do
  write_md "$D/repo" "$record" 'The reason of a rule is cited here: [a](/docs/a.md).'
  RECORD_LINES+=("A record: \`$record\`.")
done
write_md "$D/repo" docs/a.md "${RECORD_LINES[@]}"
commit_all "$D/repo" "one fixture file per entry of the record class"
run_lint "$D" link-cycles
assert_code "link-cycles: a link out of a record is a citation, for every entry of the record class" 0
assert_out "link-cycles: the records are in the graph as link targets" \
  '^link-cycles: 15 dependencies from 15 links between 16 artifacts, no cycle$'

D=$TMP/lc-ordinary
make_env "$D"
write_md "$D/repo" docs/a.md "Uses ${BT}.planning/PROJECT.md${BT} and ${BT}.planning/codebase/STACK.md${BT}."
write_md "$D/repo" .planning/PROJECT.md 'See [a](/docs/a.md).'
write_md "$D/repo" .planning/codebase/STACK.md 'See [a](/docs/a.md).'
commit_all "$D/repo" "ordinary planning artifacts"
run_lint "$D" link-cycles
assert_code "link-cycles: PROJECT.md and the codebase map are ordinary artifacts" 1
assert_out "link-cycles: a cycle of three" '^cycle of 3 artifacts:$'
assert_out "link-cycles: the link out of PROJECT.md counts" \
  '^  \.planning/PROJECT\.md -> docs/a\.md: \.planning/PROJECT\.md:3$'
assert_out "link-cycles: the link out of the codebase map counts" \
  '^  \.planning/codebase/STACK\.md -> docs/a\.md: \.planning/codebase/STACK\.md:3$'
assert_out "link-cycles: the link into PROJECT.md counts" '^  docs/a\.md -> \.planning/PROJECT\.md: docs/a\.md:3$'
assert_out "link-cycles: the link into the codebase map counts" \
  '^  docs/a\.md -> \.planning/codebase/STACK\.md: docs/a\.md:3$'

D=$TMP/lc-ordinary-more
make_env "$D"
write_md "$D/repo" docs/a.md \
  "Uses ${BT}.planning/ROADMAP.md${BT}, ${BT}.planning/STATE.md${BT} and ${BT}.planning/sub/v1-MILESTONE-AUDIT.md${BT}."
write_md "$D/repo" .planning/ROADMAP.md 'See [a](/docs/a.md).'
write_md "$D/repo" .planning/STATE.md 'See [a](/docs/a.md).'
write_md "$D/repo" .planning/sub/v1-MILESTONE-AUDIT.md 'See [a](/docs/a.md).'
commit_all "$D/repo" "ordinary planning artifacts, a milestone audit only counts directly under .planning"
run_lint "$D" link-cycles
assert_code "link-cycles: ROADMAP.md, STATE.md and a nested milestone audit are ordinary artifacts" 1
assert_out "link-cycles: a cycle of four" '^cycle of 4 artifacts:$'

D=$TMP/lc-generated
make_env "$D"
write_md "$D/repo" docs/a.md 'See [the rules](../.claude/CLAUDE.md).'
sed "s|^Fixture project text\\.\$|Fixture project text, see ${BT}docs/a.md${BT}.|" "$D/repo/.claude/CLAUDE.md" \
  >"$D/claude-md.new"
cat "$D/claude-md.new" >"$D/repo/.claude/CLAUDE.md"
commit_all "$D/repo" "a reference to docs/a.md inside a generated section"
run_lint "$D" link-cycles
assert_code "link-cycles: a reference inside a generated section is no link" 0
assert_out "link-cycles: only the link into CLAUDE.md is counted" \
  '^link-cycles: 1 dependency from 1 link between 2 artifacts, no cycle$'

D=$TMP/lc-hand
make_env "$D"
write_md "$D/repo" docs/a.md 'See [the rules](../.claude/CLAUDE.md).'
printf '\nA hand line with %s.\n' "${BT}docs/a.md${BT}" >>"$D/repo/.claude/CLAUDE.md"
HAND_LINE=$(awk '/^A hand line with/ { print NR }' "$D/repo/.claude/CLAUDE.md")
commit_all "$D/repo" "a reference to docs/a.md on a hand-written line"
run_lint "$D" link-cycles
assert_code "link-cycles: the same reference on a hand-written line is a link" 1
assert_out "link-cycles: the line of CLAUDE.md is named" \
  "^  \\.claude/CLAUDE\\.md -> docs/a\\.md: \\.claude/CLAUDE\\.md:$HAND_LINE\$"

D=$TMP/lc-newline
make_env "$D"
write_md "$D/repo" "docs/x"$'\n'"y.md" 'A file name with a newline.'
commit_all "$D/repo" "a Markdown path with a newline"
run_lint "$D" link-cycles
assert_code "link-cycles: a Markdown path with a newline" 1
assert_out "link-cycles: the step says that it cannot read the path" \
  '^link-cycles: a tracked Markdown path holds a newline'

D=$TMP/lc-reference-title
make_env "$D"
write_md "$D/repo" docs/a.md '[ref]: <b.md> "A title"' "[other]: c.md 'Another title'"
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
write_md "$D/repo" docs/c.md 'Back to [a](a.md).'
commit_all "$D/repo" "reference definitions with a title"
run_lint "$D" link-cycles
assert_code "link-cycles: a reference definition with a title" 1
assert_out "link-cycles: a definition in angle brackets with a title is a link" \
  '^  docs/a\.md -> docs/b\.md: docs/a\.md:3$'
assert_out "link-cycles: a bare definition with a title is a link" '^  docs/a\.md -> docs/c\.md: docs/a\.md:4$'

D=$TMP/lc-skill-dot
make_env "$D"
write_md "$D/repo" docs/a.md 'The skill is at .claude/skills/alpha.'
write_md "$D/repo" .claude/skills/alpha/SKILL.md 'Back to [a](/docs/a.md).'
commit_all "$D/repo" "a skill path at the end of a sentence"
run_lint "$D" link-cycles
assert_code "link-cycles: a skill path followed by the full stop of its sentence" 1
assert_out "link-cycles: the trailing dot is not part of the skill name" \
  '^  docs/a\.md -> \.claude/skills/alpha/: docs/a\.md:3$'

D=$TMP/lc-symlink
make_env "$D"
write_md "$D/repo" docs/a.md 'See [b](b.md).'
ln -s a.md "$D/repo/docs/b.md"
commit_all "$D/repo" "a symlink named like a Markdown file"
run_lint "$D" link-cycles
assert_code "link-cycles: a symlinked Markdown file is no artifact" 0
assert_out "link-cycles: nothing is read through the symlink" \
  '^link-cycles: 0 dependencies from 0 links between 0 artifacts, no cycle$'

D=$TMP/lc-deleted
make_env "$D"
write_md "$D/repo" docs/a.md 'See [b](b.md).'
write_md "$D/repo" docs/b.md 'Back to [a](a.md).'
commit_all "$D/repo" "two artifacts, one deleted from the working tree"
rm "$D/repo/docs/b.md"
run_lint "$D" link-cycles
assert_code "link-cycles: a tracked file that is deleted from the working tree is no artifact" 0

D=$TMP/lc-open-marker
make_env "$D"
write_md "$D/repo" docs/a.md 'See [the rules](../.claude/CLAUDE.md).'
printf '\n<!-- GSD:extra-start source:fixture -->\nA generated line.\n\nA hand line with %s.\n' "${BT}docs/a.md${BT}" \
  >>"$D/repo/.claude/CLAUDE.md"
OPEN_LINE=$(awk '/^<!-- GSD:extra-start/ { print NR }' "$D/repo/.claude/CLAUDE.md")
commit_all "$D/repo" "a GSD start marker with no end marker"
run_lint "$D" link-cycles
assert_code "link-cycles: a start marker with no end marker" 1
assert_out "link-cycles: the file and line of the open marker are named" \
  "^link-cycles: \\.claude/CLAUDE\\.md:$OPEN_LINE opens a GSD marker that no end marker closes"

D=$TMP/lc-usage
run_check_script "$D" "$SCRIPT_DIR/lint/link-cycles.sh"
assert_code "link-cycles.sh: no work directory is a usage error" 2
assert_out "link-cycles.sh: no work directory is a usage error" '^usage: link-cycles\.sh <work-dir>$'

finish
