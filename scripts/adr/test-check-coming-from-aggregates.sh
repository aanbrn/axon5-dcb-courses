#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for check-coming-from-aggregates.sh. Every case runs the real script inside a scratch git
# repository whose one commit, the base, holds a small ADR in the old shape: the Context first, then a
# `### Coming from aggregates` subsection at its end that points elsewhere. The cases prove that the old shape fails and
# the new one passes against the base: the subsection opens the Context and is the only one there, `### In this project`
# follows it, it has two to four paragraphs, it reads on its own and no Considered Option is an aggregate design, while
# the front matter (its date aside), the title, the rest of the Context and everything from Decision Drivers on equal
# the base apart from lines appended at the end. They also prove that each kind of pointer fails reads-on-its-own while
# plain words of place and time do not, and that a usage error, a missing file or a base commit without the file
# exits 2. A base that is already in the new shape passes after a change of the subsection alone.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
SCRIPT="$SCRIPT_DIR/check-coming-from-aggregates.sh"
# shellcheck source=/dev/null
source "$SCRIPT_DIR/../lib/tool-links.sh"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

# Isolate git from the developer's and the runner's configuration.
export GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null

passed=0
failed=0

# --- fixtures ------------------------------------------------------------------------------------

REPO="$TMP/repo"
ADR=docs/adr/0099-test-decision.md
HEAD_PART='---
status: "accepted"
date: "2026-11-27"
decision-makers: ["test"]
---

# 0099. Test decision'
CONTEXT_REST='The project checks course names when a course is created.

- A bullet of the Context.'
TAIL_PART='## Decision Drivers

- A driver.

## Considered Options

- Option one
- Option two

## Decision Outcome

Chosen option: Option one.

## More Information

- An earlier note.'
SUBSECTION='Two administrators create one course name at the same moment.

With aggregates, each course sees only itself, so both courses are created.

With DCB, the decision reads every course with that name, so only one of them is created.'

# base_adr: the ADR in the old shape, with the subsection at the end of the Context.
base_adr() {
  printf '%s\n\n## Context and Problem Statement\n\n%s\n\n### Coming from aggregates\n\n%s\n\n%s\n' "$HEAD_PART" \
    "$CONTEXT_REST" 'An aggregate sees only itself, as named above (D-22).' "$TAIL_PART" >"$REPO/$ADR"
}

# rewritten [<subsection> [<rest of the Context>]]: the ADR in the new shape, the subsection first and the rest of the
# Context under In this project, with a dated note appended at the end.
rewritten() {
  printf '%s\n\n## Context and Problem Statement\n\n### Coming from aggregates\n\n%s\n\n### In this project\n\n%s\n\n%s\n%s\n' \
    "$HEAD_PART" "${1:-$SUBSECTION}" "${2:-$CONTEXT_REST}" "$TAIL_PART" '- The update of 2026-12-01 changed no decision.' \
    >"$REPO/$ADR"
}

# replace_line <old> <new>: replaces every line of the ADR that equals <old> with the line <new>.
replace_line() {
  awk -v old="$1" -v new="$2" '$0 == old { $0 = new } 1' "$REPO/$ADR" >"$TMP/edited"
  mv "$TMP/edited" "$REPO/$ADR"
}

# insert_after <line> <new>: inserts the line <new> after every line of the ADR that equals <line>.
insert_after() {
  awk -v old="$1" -v new="$2" '{ print } $0 == old { print new }' "$REPO/$ADR" >"$TMP/edited"
  mv "$TMP/edited" "$REPO/$ADR"
}

mkdir -p "$REPO/docs/adr"
git -C "$REPO" -c init.defaultBranch=main init -q
base_adr
git -C "$REPO" add "$ADR"
git -C "$REPO" -c user.name=test -c user.email=test@example.invalid -c commit.gpgsign=false commit -q -m base
BASE=$(git -C "$REPO" rev-parse HEAD)

# --- assertion helpers ---------------------------------------------------------------------------

# expect <name> <command...>: passes when the command succeeds; a failure prints the script's output.
expect() {
  local name=$1
  shift
  if "$@"; then
    passed=$((passed + 1))
    echo "ok   - $name"
  else
    failed=$((failed + 1))
    echo "FAIL - $name (exit $CODE)"
    while IFS= read -r line; do
      echo "       | $line"
    done <<<"$OUT"
  fi
}

contains() { grep -Fq -- "$1" <<<"$OUT"; }
exit_code_is() { [[ $CODE -eq $1 ]]; }
last_line_is() { [[ $(tail -n 1 <<<"$OUT") == "$1" ]]; }
# line_count_is <prefix> <count>: exactly <count> lines of the output start with the fixed prefix.
line_count_is() { [[ $(grep -Fc -- "$1" <<<"$OUT" || true) -eq $2 ]]; }

# The environment that the script starts with, and nothing else: a PATH of the tools that it runs and the git isolation
# pair (`env -i` drops the exported copies above).
link_tools "$TMP/tools" awk bash git grep tr wc
BASE_ENV=(PATH="$TMP/tools" GIT_CONFIG_NOSYSTEM=1 GIT_CONFIG_GLOBAL=/dev/null)

# run_check [<argument>...]: runs the script from the scratch repository in an environment built from nothing (`env -i`
# with BASE_ENV), by default on the ADR against the base. Sets OUT (both streams) and CODE.
run_check() {
  if [[ $# -eq 0 ]]; then
    set -- "$ADR" "$BASE"
  fi
  CODE=0
  OUT=$(cd "$REPO" && env -i "${BASE_ENV[@]}" "$SCRIPT" "$@" 2>&1) || CODE=$?
}

# --- cases ---------------------------------------------------------------------------------------

# 1. The old shape fails every placement check and reads-on-its-own.
base_adr
run_check "$ADR"
expect "old shape: exits 1" exit_code_is 1
expect "old shape: the subsection does not open the Context" contains 'FAIL opens-context'
expect "old shape: In this project does not follow it" contains 'FAIL rest-under-in-this-project'
expect "old shape: one paragraph" contains 'FAIL two-to-four-paragraphs'
expect "old shape: two pointers" contains 'FAIL reads-on-its-own: got [2], want [0]'
expect "old shape: four FAIL lines" last_line_is 'shape: FAIL (4)'

# 2. The new shape passes every check, the three against the base included.
rewritten
run_check
expect "new shape: exits 0" exit_code_is 0
expect "new shape: nine PASS lines" line_count_is 'PASS ' 9
expect "new shape: the last line is the pass line" last_line_is 'shape: PASS'

# 3. Plain words of place and time are no pointer.
rewritten "$SUBSECTION

Before the first student subscribes and after the course fills up, a count above the limit stays below it, and the
next student or the following week changes nothing."
run_check
expect "plain words of place and time: pass" last_line_is 'shape: PASS'

# 4. Every kind of pointer fails reads-on-its-own, also when a line break splits it.
for pointer in '(see below)' 'as named Above' 'The Context above' 'As the paragraph before says' 'ADR-0007' \
  'The next section' 'the paragraphs below' 'D-22' 'UP-0001' 'G-03-116' 'the Decision Outcome' 'as named
above' 'As the paragraph
before says' 'the Considered
Options'; do
  label=${pointer//$'\n'/ (line break) }
  rewritten "$SUBSECTION $pointer."
  run_check
  expect "pointer '$label': fails reads-on-its-own" contains 'FAIL reads-on-its-own: got [1], want [0]'
  expect "pointer '$label': only that check fails" last_line_is 'shape: FAIL (1)'
done

# 5. Two to four paragraphs pass; one or five fail.
rewritten 'One paragraph.'
run_check
expect "one paragraph: fails" contains 'FAIL two-to-four-paragraphs'
rewritten 'One.

Two.'
run_check
expect "two paragraphs: pass" last_line_is 'shape: PASS'
rewritten 'One.

Two.

Three.

Four.'
run_check
expect "four paragraphs: pass" last_line_is 'shape: PASS'
rewritten 'One.

Two.

Three.

Four.

Five.'
run_check
expect "five paragraphs: fails" contains 'FAIL two-to-four-paragraphs'

# 6. A second subsection in the Context fails, and so does a Considered Option that is an aggregate design.
rewritten "$SUBSECTION" "$CONTEXT_REST

### Coming from aggregates

Again."
run_check "$ADR"
expect "second subsection: fails one-subsection" contains 'FAIL one-subsection: got [2], want [1]'
rewritten
replace_line '- Option two' '- Aggregates, one per course'
run_check "$ADR"
expect "aggregate option: fails no-aggregates-option" contains 'FAIL no-aggregates-option: got [1], want [0]'

# 7. In this project must directly follow the subsection, not appear under a later section.
printf '%s\n\n## Context and Problem Statement\n\n### Coming from aggregates\n\n%s\n\n%s\n\n### In this project\n\n%s\n' \
  "$HEAD_PART" "$SUBSECTION" "$TAIL_PART" "$CONTEXT_REST" >"$REPO/$ADR"
run_check "$ADR"
expect "In this project under a later section: fails" \
  contains 'FAIL rest-under-in-this-project: got [## Decision Drivers], want [### In this project]'

# 8. Against the base, a change outside the subsection fails, except lines appended at the end.
rewritten
replace_line '# 0099. Test decision' '# 0099. Another decision'
run_check
expect "changed title: fails" contains 'FAIL front-matter-and-title-unchanged'
expect "changed title: only that check fails" last_line_is 'shape: FAIL (1)'
rewritten
replace_line '- A bullet of the Context.' '- A changed bullet of the Context.'
run_check
expect "changed Context: fails" contains 'FAIL rest-of-context-unchanged'
expect "changed Context: only that check fails" last_line_is 'shape: FAIL (1)'
rewritten
replace_line 'Chosen option: Option one.' 'Chosen option: Option two.'
run_check
expect "changed decision: fails" contains 'FAIL decision-sections-unchanged'
expect "changed decision: only that check fails" last_line_is 'shape: FAIL (1)'
rewritten
insert_after '- A driver.' '- A driver added in the middle.'
run_check
expect "line inserted before the end: fails" contains 'FAIL decision-sections-unchanged'
# The front matter may change only in its date, the day of the last update.
rewritten
replace_line 'date: "2026-11-27"' 'date: "2026-12-01"'
run_check
expect "changed date: passes" last_line_is 'shape: PASS'
rewritten
replace_line 'status: "accepted"' 'status: "proposed"'
run_check
expect "changed status: fails" contains 'FAIL front-matter-and-title-unchanged'
expect "changed status: only that check fails" last_line_is 'shape: FAIL (1)'
rewritten
replace_line 'date: "2026-11-27"' 'date: "2026-12-01"'
replace_line 'decision-makers: ["test"]' 'decision-makers: ["someone else"]'
run_check
expect "changed date and decision-makers: fails" contains 'FAIL front-matter-and-title-unchanged'

# Text added to the last line of the base is a change, not a line appended at the end; no appended line at all is none.
rewritten
sed '$d' "$REPO/$ADR" >"$TMP/edited"
mv "$TMP/edited" "$REPO/$ADR"
run_check
expect "nothing appended: passes" last_line_is 'shape: PASS'
replace_line '- An earlier note.' '- An earlier note. And now more.'
run_check
expect "last line of the base extended: fails" contains 'FAIL decision-sections-unchanged'
expect "last line of the base extended: only that check fails" last_line_is 'shape: FAIL (1)'

# A small ADR has no Decision Drivers: the base comparison starts at Considered Options and passes when nothing changed.
SMALL_TAIL=${TAIL_PART#"## Decision Drivers

- A driver.

"}
printf '%s\n\n## Context and Problem Statement\n\n%s\n\n### Coming from aggregates\n\n%s\n\n%s\n' "$HEAD_PART" \
  "$CONTEXT_REST" 'An aggregate sees only itself, as named above (D-22).' "$SMALL_TAIL" >"$REPO/$ADR"
git -C "$REPO" add "$ADR"
git -C "$REPO" -c user.name=test -c user.email=test@example.invalid -c commit.gpgsign=false commit -q -m 'small ADR'
SMALL_BASE=$(git -C "$REPO" rev-parse HEAD)
printf '%s\n\n## Context and Problem Statement\n\n### Coming from aggregates\n\n%s\n\n### In this project\n\n%s\n\n%s\n%s\n' \
  "$HEAD_PART" "$SUBSECTION" "$CONTEXT_REST" "$SMALL_TAIL" '- The update of 2026-12-01 changed no decision.' >"$REPO/$ADR"
run_check "$ADR" "$SMALL_BASE"
expect "no Decision Drivers: passes against the base" last_line_is 'shape: PASS'
expect "no Decision Drivers: the decision check passes" contains 'PASS decision-sections-unchanged'
replace_line 'Chosen option: Option one.' 'Chosen option: Option two.'
run_check "$ADR" "$SMALL_BASE"
expect "no Decision Drivers, changed decision: fails" contains 'FAIL decision-sections-unchanged'

# A base that is already in the new shape, as after an earlier rewrite: a later update of the subsection alone passes,
# and a change under In this project still fails.
rewritten
git -C "$REPO" add "$ADR"
git -C "$REPO" -c user.name=test -c user.email=test@example.invalid -c commit.gpgsign=false commit -q -m 'new shape ADR'
NEW_SHAPE_BASE=$(git -C "$REPO" rev-parse HEAD)
rewritten "$SUBSECTION

A fourth paragraph that rewords the subsection."
replace_line 'date: "2026-11-27"' 'date: "2026-12-02"'
run_check "$ADR" "$NEW_SHAPE_BASE"
expect "new-shape base, subsection reworded: passes" last_line_is 'shape: PASS'
expect "new-shape base, subsection reworded: nine PASS lines" line_count_is 'PASS ' 9
rewritten
replace_line '- A bullet of the Context.' '- A changed bullet of the Context.'
run_check "$ADR" "$NEW_SHAPE_BASE"
expect "new-shape base, changed Context: fails" contains 'FAIL rest-of-context-unchanged'
expect "new-shape base, changed Context: only that check fails" last_line_is 'shape: FAIL (1)'

# 9. A usage error, a missing file or a base commit without the file exits 2.
CODE=0
OUT=$(cd "$REPO" && env -i "${BASE_ENV[@]}" "$SCRIPT" 2>&1) || CODE=$?
expect "no argument: exits 2" exit_code_is 2
expect "no argument: prints the usage" contains 'usage: check-coming-from-aggregates.sh'
run_check "$ADR" "$BASE" extra
expect "three arguments: exits 2" exit_code_is 2
run_check docs/adr/0098-missing.md
expect "missing file: exits 2" exit_code_is 2
cp "$REPO/$ADR" "$REPO/docs/adr/0098-new.md"
run_check docs/adr/0098-new.md "$BASE"
expect "base without the file: exits 2" exit_code_is 2
expect "base without the file: says so" contains 'holds no file docs/adr/0098-new.md'

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
