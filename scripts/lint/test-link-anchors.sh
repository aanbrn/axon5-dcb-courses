#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Tests of the link-anchors step. The cases run the real git, awk and jq on fixture repositories, because the verdict of
# that step is theirs. A letter or a dash outside ASCII is written by an octal escape, so this file stays ASCII.
set -euo pipefail

# shellcheck source=/dev/null
source "$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/harness.sh"

# ---------------------------------------------------------------------------------------------------------------------
# link-anchors: a relative Markdown link with an anchor names a heading of its target, by GitHub's slug rule. The cases
# run lint.sh only through run_lint, which starts it under `env -i`.

# anchors_closing <count>: the pattern of the line that ends a failing step.
anchors_closing() {
  echo "^link-anchors: $1 broken anchor link\\(s\\); correct the anchor or the heading it names, or put a link that a" \
    "record only quotes in a code span\$"
}

# anchors_passing <count>: the pattern of the line of a passing step.
anchors_passing() {
  echo "^link-anchors: $1 anchor link\\(s\\), all resolve\$"
}

# step_lines: the lines that the step printed, between its heading and its result line.
step_lines() {
  sed -n '/^==> link-anchors$/,/^[a-z]* *link-anchors (/p' <<<"$OUT" | sed '1d;$d'
}

D=$TMP/la-pass
make_env "$D"
ACCENTED=$(printf 'menu-\303\251')
write_md "$D/repo" docs/b.md '## Second part'
write_md "$D/repo" 'docs/with space.md' 'A page.'
write_md "$D/repo" "docs/$ACCENTED.md" 'A page.'
write_md "$D/repo" docs/a.md \
  'An [inline link](b.md#second-part) and a [same-file link](#fixture).' \
  'A [root-relative link](/docs/b.md#second-part) and a [titled link](b.md#second-part "the title").' \
  'A [percent-encoded path](with%20space.md#fixture) and [another](menu-%C3%A9.md#fixture).' \
  '' \
  '[reference]: ./b.md?plain=1#second-part'
commit_all "$D/repo" "links that resolve"
run_lint "$D" link-anchors
assert_code "link-anchors: links that resolve" 0
assert_out "link-anchors: the step passes" '^ok +link-anchors'
assert_out "link-anchors: the passing line counts the links" "$(anchors_passing 7)"

D=$TMP/la-broken
make_env "$D"
write_md "$D/repo" docs/b.md '## Second part'
write_md "$D/repo" docs/a.md 'A [broken anchor](b.md#no-such-heading).'
commit_all "$D/repo" "a planted broken anchor"
run_lint "$D" link-anchors
assert_code "link-anchors: a planted broken anchor" 1
assert_out "link-anchors: the step fails" '^fail +link-anchors'
assert_out "link-anchors: the finding names the source, the line, the target and the anchor" \
  '^link-anchors: docs/a\.md:3: no heading of docs/b\.md has the anchor #no-such-heading$'
assert_out "link-anchors: the closing line counts the links and names the fixes" "$(anchors_closing 1)"

D=$TMP/la-untracked
make_env "$D"
write_md "$D/repo" docs/a.md 'A [link](u.md#fixture) and a [link above the root](../../../x.md#fixture).'
commit_all "$D/repo" "links to files that are not tracked"
write_md "$D/repo" docs/u.md 'Not tracked.'
run_lint "$D" link-anchors
assert_code "link-anchors: an anchor into an untracked file" 1
assert_out "link-anchors: an untracked target is no tracked Markdown file" \
  '^link-anchors: docs/a\.md:3: docs/u\.md is not a tracked Markdown file, so #fixture cannot resolve$'
assert_out "link-anchors: a target above the root is printed as written" \
  '^link-anchors: docs/a\.md:3: \.\./\.\./\.\./x\.md is not a tracked Markdown file, so #fixture cannot resolve$'
assert_out "link-anchors: two findings are counted" "$(anchors_closing 2)"

# GitHub's slug rule, as github-slugger computes it.
EM_DASH=$(printf '\342\200\224')
UPPER=$(printf '\303\211tude')
LOWER=$(printf '\303\251tude')
D=$TMP/la-slug
make_env "$D"
write_md "$D/repo" docs/b.md \
  "## Alpha $EM_DASH beta" \
  "## The ${BT}lint.sh${BT} script (all steps)." \
  '## Twice' \
  '## Twice' \
  '## An _emphasis_ and a snake_case name' \
  "## The ${BT}__init__${BT} file" \
  "## $UPPER" \
  '## Closing hashes ##' \
  "## A [linked](a.md) word and a ![picture](p.png)"
write_md "$D/repo" docs/a.md \
  '[1](b.md#alpha--beta) [2](b.md#the-lintsh-script-all-steps) [3](b.md#twice) [4](b.md#twice-1)' \
  '[5](b.md#an-emphasis-and-a-snake_case-name) [6](b.md#the-__init__-file)' \
  "[7](b.md#$LOWER) [8](b.md#closing-hashes) [9](b.md#a-linked-word-and-a-picture)"
commit_all "$D/repo" "anchors that GitHub makes"
run_lint "$D" link-anchors
assert_code "link-anchors: the anchors that GitHub makes resolve" 0
assert_out "link-anchors: nine slugs resolve" "$(anchors_passing 9)"

write_md "$D/repo" docs/a.md "[1](b.md#twice-2) [2](b.md#Twice) [3](b.md#$UPPER) [4](b.md#an-_emphasis_-and)"
commit_all "$D/repo" "anchors that GitHub does not make"
run_lint "$D" link-anchors
assert_code "link-anchors: anchors that GitHub does not make" 1
assert_out "link-anchors: a third heading that does not exist" 'has the anchor #twice-2$'
assert_out "link-anchors: an anchor with an uppercase ASCII letter" 'has the anchor #Twice$'
assert_out "link-anchors: an anchor with an uppercase letter outside ASCII" "has the anchor #$UPPER\$"
assert_out "link-anchors: an emphasis delimiter is not part of a slug" 'has the anchor #an-_emphasis_-and$'
assert_out "link-anchors: four findings are counted" "$(anchors_closing 4)"

D=$TMP/la-not-read
make_env "$D"
write_md "$D/repo" docs/b.md '## Second part'
write_md "$D/repo" docs/a.md \
  "${BT}${BT}${BT}text" \
  '[in a fenced block](b.md#nope)' \
  "${BT}${BT}${BT}" \
  '' \
  "A code span ${BT}[x](b.md#nope)${BT} and ${BT}${BT} a ${BT} [y](b.md#nope) ${BT}${BT} quote a link." \
  'A bracket that closes nothing](b.md#nope) and an escaped one \[z](b.md#nope).' \
  'An [open bracket' \
  '' \
  'that a blank line cuts off](b.md#nope).' \
  '[an external page](https://example.com/p.md#nope) and [a source line](../scripts/test-ok.sh#L2).' \
  '[no anchor](b.md) and [an empty anchor](b.md#).'
commit_all "$D/repo" "text that holds no link to check"
run_lint "$D" link-anchors
assert_code "link-anchors: text that holds no link to check" 0
assert_out "link-anchors: no link is read" "$(anchors_passing 0)"

D=$TMP/la-front-matter
make_env "$D"
printf -- '---\n# in the front matter\nlink: "[x](#nope)"\n---\n\n# Title\n' >"$D/repo/docs/b.md"
write_md "$D/repo" docs/a.md \
  '[a heading of the front matter](b.md#in-the-front-matter)' \
  'and a link [over' \
  'two lines](b.md#nope).'
commit_all "$D/repo" "a front matter and a link over two lines"
run_lint "$D" link-anchors
assert_code "link-anchors: a heading in the front matter and a link over two lines" 1
assert_out "link-anchors: the front matter holds no heading" \
  '^link-anchors: docs/a\.md:3: no heading of docs/b\.md has the anchor #in-the-front-matter$'
assert_out "link-anchors: a link over two lines of a paragraph is read" \
  '^link-anchors: docs/a\.md:5: no heading of docs/b\.md has the anchor #nope$'
assert_out "link-anchors: the link in the front matter is not read" "$(anchors_closing 2)"

D=$TMP/la-hostile
make_env "$D"
HOSTILE=$(printf 'docs/x\033y.md')
write_md "$D/repo" "$HOSTILE" '[x](#a%0A::error::forged)' '[y](#b%1B%7F)'
commit_all "$D/repo" "control characters in a file name and in anchors"
run_lint "$D" link-anchors
assert_code "link-anchors: control characters in a file name and in anchors" 1
assert_out "link-anchors: a control character of a path and a newline of an anchor are printed as code points" \
  '^link-anchors: docs/x<U\+001B>y\.md:3: no heading of docs/x<U\+001B>y\.md has the anchor #a<U\+000A>::error::forged$'
assert_out "link-anchors: an escape and a delete of an anchor are printed as code points" \
  'has the anchor #b<U\+001B><U\+007F>$'
assert_eq "link-anchors: every line of the step starts with its name" \
  "$(step_lines | grep -cv '^link-anchors: ')" "0"
assert_eq "link-anchors: the step printed the findings and the closing line" "$(step_lines | grep -c .)" "3"

D=$TMP/la-tab
make_env "$D"
write_md "$D/repo" "$(printf 'docs/x\ty.md')" 'A page.'
commit_all "$D/repo" "a tab in a path"
run_lint "$D" link-anchors
assert_code "link-anchors: a tracked path with a tab" 1
assert_out "link-anchors: the step says why it cannot read the path" \
  '^link-anchors: a tracked Markdown path holds a newline or a tab, which the step cannot read; rename the file$'

D=$TMP/la-usage
run_check_script "$D" "$SCRIPT_DIR/lint/link-anchors.sh"
assert_code "link-anchors.sh: no work directory is a usage error" 2
assert_out "link-anchors.sh: no work directory is a usage error" '^usage: link-anchors\.sh <work-dir>$'

finish
