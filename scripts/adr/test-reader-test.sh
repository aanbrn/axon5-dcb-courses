#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for reader-test.sh. Every case runs the real script on a small ADR with a stand-in `claude` first
# on PATH that returns scripted structured answers, so no Claude Code session is needed and CI can run them. The cases
# prove the pass rule of the script's header: a term or an outside reference fails the test only when at least two of
# the three readers report it, in the same words or one inside the other, and the subsection contains it (letter case,
# spacing and Markdown emphasis aside, and a Markdown link read as its text); a report of one reader only, or of words
# the subsection does not contain, is listed in the verdict and fails nothing; at least two readers must find the text
# clear and at least two judges each heading conveyed. They also prove that an answer without structured output, or
# with a missing field or a field of the wrong type, is asked for once more and a second one exits 2 without a verdict,
# that a usage error or a missing input exits 2, and that every agent runs without tools, in safe mode, without session
# persistence and from the output directory, with the reader seeing only the subsection and the judge never seeing it.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
SCRIPT="$SCRIPT_DIR/reader-test.sh"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

passed=0
failed=0

# --- stand-in claude -----------------------------------------------------------------------------

# claude: answers like `claude -p --output-format json --json-schema <schema> <prompt>`. A schema that names
# unexplained_terms makes the call a reader call, any other a judge call. The k-th call of a role prints
# {"structured_output": ...} with the contents of $STANDIN_DIR/<role>.<k>.json, or an answer without structured output
# when that file does not exist. It records the prompt, the isolation flags it saw and its physical working directory
# in <role>.<k>.prompt, <role>.<k>.flags and <role>.<k>.cwd.
mkdir -p "$TMP/bin"
cat >"$TMP/bin/claude" <<'STANDIN'
#!/usr/bin/env bash
set -euo pipefail
role=judge flags='' prompt=''
while [[ $# -gt 0 ]]; do
  case $1 in
  --json-schema)
    if [[ $2 == *unexplained_terms* ]]; then
      role=reader
    fi
    shift 2
    ;;
  --tools)
    if [[ -z $2 ]]; then
      flags="$flags tools-none"
    fi
    shift 2
    ;;
  --model | --output-format | --system-prompt)
    shift 2
    ;;
  --safe-mode | --no-session-persistence)
    flags="$flags ${1#--}"
    shift
    ;;
  -p)
    shift
    ;;
  *)
    prompt=$1
    shift
    ;;
  esac
done
count=0
if [[ -f $STANDIN_DIR/$role.count ]]; then
  count=$(<"$STANDIN_DIR/$role.count")
fi
count=$((count + 1))
echo "$count" >"$STANDIN_DIR/$role.count"
printf '%s\n' "$prompt" >"$STANDIN_DIR/$role.$count.prompt"
printf '%s\n' "${flags# }" >"$STANDIN_DIR/$role.$count.flags"
pwd -P >"$STANDIN_DIR/$role.$count.cwd"
if [[ -f $STANDIN_DIR/$role.$count.json ]]; then
  printf '{"type":"result","structured_output":%s}\n' "$(<"$STANDIN_DIR/$role.$count.json")"
else
  printf '{"type":"result","result":"no structured output"}\n'
fi
STANDIN
chmod +x "$TMP/bin/claude"

# --- fixtures ------------------------------------------------------------------------------------

# The subsection holds an emphasised term with a double space and a pointer, so the cases can report both. Its last
# sentence and the text under In this project are markers: the reader prompt must carry the first and never the second.
mkdir -p "$TMP/adr"
ADR="$TMP/adr/0099-test-decision.md"
cat >"$ADR" <<'ADR'
# Test decision

## Context and Problem Statement

### Coming from aggregates

Two administrators create the course "Event Modeling" at the same moment, and the check compares the
**normalised  name** of each course, as named above.

Both administrators press the button at the same moment.

### In this project

The rest of the Context, which the reader never sees.

## Decision Drivers

- A driver.
ADR

POINTS="$TMP/points.md"
{
  echo 'Points of the test ADR.'
  printf '<!-- points-%s:begin -->\n' 0099
  echo 'Scenario'
  echo '- Two administrators create one course name at the same moment.'
  printf '<!-- points-%s:end -->\n' 0099
} >"$POINTS"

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
# verdict <jq filter>: the verdict file exists and the filter is true for it.
verdict() { jq -e "$1" "$CASE/out/verdict-0099.json" >/dev/null 2>&1; }
no_verdict() { [[ ! -e $CASE/out/verdict-0099.json ]]; }
calls_are() { [[ $(cat "$STANDIN_DIR/$1.count" 2>/dev/null || echo 0) -eq $2 ]]; }
no_agent_ran() { calls_are reader 0 && calls_are judge 0; }
# every_call <role> <test...>: the test, given the path of each recorded call file without its suffix, holds for every
# call of the role.
every_call() {
  local role=$1 k
  shift
  for ((k = 1; k <= $(cat "$STANDIN_DIR/$role.count"); k++)); do
    "$@" "$STANDIN_DIR/$role.$k" || return 1
  done
}
isolated() { [[ $(<"$1.flags") == 'safe-mode tools-none no-session-persistence' ]]; }
in_output_directory() { [[ $(<"$1.cwd") == "$(cd "$CASE/out" && pwd -P)" ]]; }
reader_sees_only_the_subsection() {
  grep -Fq 'press the button' "$1.prompt" && ! grep -Fq 'never sees' "$1.prompt"
}
judge_never_sees_the_subsection() {
  ! grep -Fq 'press the button' "$1.prompt" && grep -Fq 'Two administrators create one course name' "$1.prompt"
}

# --- scenario helpers ----------------------------------------------------------------------------

CASE=''
STANDIN_DIR=''
export STANDIN_DIR

# new_case: a fresh case directory, so one case never sees another's answers, counters or output.
new_case() {
  CASE=$(mktemp -d "$TMP/case.XXXXXX")
  STANDIN_DIR="$CASE/standin"
  mkdir -p "$STANDIN_DIR"
}

# reader <k> <terms> <references> <clear>: the answer of the k-th reader call; terms and references are JSON arrays.
reader() {
  printf '{"scenario":"s","with_aggregates":"a","with_dcb":"d","unexplained_terms":%s,"open_questions":["q"],"outside_references":%s,"clear_after_one_reading":%s}\n' \
    "$2" "$3" "$4" >"$STANDIN_DIR/reader.$1.json"
}

# judge <k> <scenario> <with aggregates> <with DCB>: the answer of the k-th judge call.
judge() {
  printf '{"scenario_conveyed":%s,"with_aggregates_conveyed":%s,"with_dcb_conveyed":%s,"missed_points":[]}\n' \
    "$2" "$3" "$4" >"$STANDIN_DIR/judge.$1.json"
}

# all_good: three readers who report nothing and find the text clear, three judges who find every heading conveyed.
all_good() {
  local k
  for k in 1 2 3; do
    reader "$k" '[]' '[]' true
    judge "$k" true true true
  done
}

# run_test [<argument>...]: runs the script with the stand-in first on PATH, by default on the fixture ADR, the points
# file and the case's output directory. Sets OUT (both streams) and CODE.
run_test() {
  if [[ $# -eq 0 ]]; then
    set -- "$ADR" "$POINTS" "$CASE/out"
  fi
  CODE=0
  OUT=$(PATH="$TMP/bin:$PATH" "$SCRIPT" "$@" 2>&1) || CODE=$?
}

# --- cases ---------------------------------------------------------------------------------------

# 1. Three clean runs pass, and every agent runs isolated, the reader on the subsection only, the judge without it.
new_case
all_good
run_test
expect "clean runs: exits 0" exit_code_is 0
expect "clean runs: the last line is the pass line" last_line_is 'ADR-0099 reader test: PASS (majority of 3 runs)'
expect "clean runs: the verdict passes with three clear readers" verdict '.pass and .clear_runs == 3'
expect "clean runs: three reader and three judge calls" eval 'calls_are reader 3 && calls_are judge 3'
expect "isolation: every reader call has no tools, safe mode, no session persistence" every_call reader isolated
expect "isolation: every judge call has no tools, safe mode, no session persistence" every_call judge isolated
expect "isolation: every call runs from the output directory" eval \
  'every_call reader in_output_directory && every_call judge in_output_directory'
expect "isolation: the reader gets the subsection and nothing after it" every_call reader reader_sees_only_the_subsection
expect "isolation: the judge gets the points and never the subsection" every_call judge judge_never_sees_the_subsection

# 2. A term that one reader only reports is listed and fails nothing.
new_case
all_good
reader 1 '["Normalised Name"]' '[]' true
run_test
expect "one reader's term: exits 0" exit_code_is 0
expect "one reader's term: listed under reported_by_one_reader_only" \
  verdict '.unexplained_terms == [] and .reported_by_one_reader_only == ["normalised name"]'

# 3. A term that two readers report in different letter case and spacing counts, and the test fails.
new_case
all_good
reader 1 '["Normalised Name"]' '[]' true
reader 2 '["*normalised  name*"]' '[]' true
run_test
expect "two readers' term: exits 1" exit_code_is 1
expect "two readers' term: prints the FAIL line" contains 'ADR-0099 reader test: FAIL'
expect "two readers' term: counted as unexplained" verdict '(.pass | not) and .unexplained_terms == ["normalised name"]'

# 4. Two reports of which one lies inside the other count as agreement.
new_case
all_good
reader 1 '["normalised name"]' '[]' true
reader 3 '["normalised"]' '[]' true
run_test
expect "one term inside the other: exits 1" exit_code_is 1
expect "one term inside the other: both counted" verdict '.unexplained_terms == ["normalised", "normalised name"]'

# 5. Words that the subsection does not contain are listed and fail nothing, even when two readers report them.
new_case
all_good
reader 1 '["consistency marker"]' '[]' true
reader 2 '["Consistency Marker"]' '[]' true
run_test
expect "words not in the text: exits 0" exit_code_is 0
expect "words not in the text: listed under reported_but_not_in_the_text" \
  verdict '.unexplained_terms == [] and .reported_but_not_in_the_text == ["consistency marker"]'

# 6. An outside reference that two readers report counts, and one that one reader only reports does not.
new_case
all_good
reader 1 '[]' '["named above"]' true
reader 2 '[]' '["as named above"]' true
run_test
expect "two readers' reference: exits 1" exit_code_is 1
expect "two readers' reference: counted" verdict '.outside_references == ["as named above", "named above"]'
new_case
all_good
reader 3 '[]' '["as named above"]' true
run_test
expect "one reader's reference: exits 0" exit_code_is 0
expect "one reader's reference: listed under reported_by_one_reader_only" \
  verdict '.outside_references == [] and .reported_by_one_reader_only == ["as named above"]'

# 7. Two readers who find the text unclear fail it; one does not.
new_case
all_good
reader 1 '[]' '[]' false
reader 3 '[]' '[]' false
run_test
expect "two unclear readers: exits 1" exit_code_is 1
expect "two unclear readers: one clear run" verdict '.clear_runs == 1'
new_case
all_good
reader 2 '[]' '[]' false
run_test
expect "one unclear reader: exits 0" exit_code_is 0

# 8. For each heading, two judges who miss its points fail the test; one judge who misses every heading does not.
new_case
all_good
judge 1 false true true
judge 2 false true true
run_test
expect "two judges miss Scenario: exits 1" exit_code_is 1
expect "two judges miss Scenario: one conveyed run" verdict '.scenario_conveyed_runs == 1'
new_case
all_good
judge 2 true false true
judge 3 true false true
run_test
expect "two judges miss With aggregates: exits 1" exit_code_is 1
expect "two judges miss With aggregates: one conveyed run" verdict '.with_aggregates_conveyed_runs == 1'
new_case
all_good
judge 1 true true false
judge 3 true true false
run_test
expect "two judges miss With DCB: exits 1" exit_code_is 1
expect "two judges miss With DCB: one conveyed run" verdict '.with_dcb_conveyed_runs == 1'
new_case
all_good
judge 2 false false false
run_test
expect "one judge misses every heading: exits 0" exit_code_is 0

# 9. An answer without structured output is asked for once more; a second one exits 2 without a verdict.
new_case
reader 2 '[]' '[]' true
reader 3 '[]' '[]' true
reader 4 '[]' '[]' true
for k in 1 2 3; do
  judge "$k" true true true
done
run_test
expect "one missing answer: asked again and passes" exit_code_is 0
expect "one missing answer: four reader calls" calls_are reader 4
new_case
all_good
rm "$STANDIN_DIR/reader.1.json" "$STANDIN_DIR/reader.2.json"
run_test
expect "two missing reader answers: exits 2" exit_code_is 2
expect "two missing reader answers: says so" contains 'no structured answer'
expect "two missing reader answers: no verdict" no_verdict
new_case
all_good
rm "$STANDIN_DIR/judge.1.json" "$STANDIN_DIR/judge.2.json"
run_test
expect "two missing judge answers: exits 2" exit_code_is 2
expect "two missing judge answers: no verdict" no_verdict

# A structured answer with a missing field or a field of the wrong type is no answer: it is asked for once more, and a
# second one exits 2 without a verdict.
new_case
all_good
echo '{"scenario":"s"}' >"$STANDIN_DIR/reader.1.json"
for k in 1 2 3; do
  reader "$((k + 1))" '[]' '[]' true
done
run_test
expect "one answer with missing fields: asked again and passes" exit_code_is 0
expect "one answer with missing fields: four reader calls" calls_are reader 4
new_case
all_good
echo '{"scenario":"s"}' >"$STANDIN_DIR/reader.1.json"
echo '{"scenario":"s"}' >"$STANDIN_DIR/reader.2.json"
run_test
expect "two answers with missing fields: exits 2" exit_code_is 2
expect "two answers with missing fields: says so" contains 'no structured answer that fits the schema'
expect "two answers with missing fields: no verdict" no_verdict
expect "two answers with missing fields: no jq error" eval '! contains "jq: error"'
new_case
all_good
reader 1 '[]' '[]' '"yes"'
reader 2 '[]' '["a", 1]' true
run_test
expect "answers with fields of the wrong type: exits 2" exit_code_is 2
expect "answers with fields of the wrong type: no verdict" no_verdict
new_case
all_good
echo '{"scenario_conveyed":true}' >"$STANDIN_DIR/judge.1.json"
echo '[]' >"$STANDIN_DIR/judge.2.json"
run_test
expect "two judge answers with the wrong shape: exits 2" exit_code_is 2
expect "two judge answers with the wrong shape: no verdict" no_verdict

# 10. A usage error or a missing input exits 2 before any agent runs.
new_case
run_test "$ADR" "$POINTS"
expect "two arguments: exits 2" exit_code_is 2
expect "two arguments: prints the usage" contains 'usage: reader-test.sh'
expect "two arguments: no agent ran" no_agent_ran
new_case
cp "$ADR" "$CASE/test-decision.md"
run_test "$CASE/test-decision.md" "$POINTS" "$CASE/out"
expect "no ADR number: exits 2" exit_code_is 2
expect "no ADR number: says so" contains 'no four-digit ADR number'
expect "no ADR number: no agent ran" no_agent_ran
new_case
echo 'No points here.' >"$CASE/empty.md"
run_test "$ADR" "$CASE/empty.md" "$CASE/out"
expect "no points block: exits 2" exit_code_is 2
expect "no points block: says so" contains 'missing block points-0099'
expect "no points block: no agent ran" no_agent_ran
new_case
printf '# Test decision\n\n## Context and Problem Statement\n\nNo subsection.\n' >"$CASE/0099-no-subsection.md"
run_test "$CASE/0099-no-subsection.md" "$POINTS" "$CASE/out"
expect "no subsection: exits 2" exit_code_is 2
expect "no subsection: says so" contains 'no Coming from aggregates subsection'
expect "no subsection: no agent ran" no_agent_ran

# 11. A Markdown link compares as its text, so an outside reference that two readers quote across a link counts.
mkdir -p "$TMP/adr-link"
LINK_ADR="$TMP/adr-link/0099-link-decision.md"
cat >"$LINK_ADR" <<'ADR'
# Link decision

## Context and Problem Statement

### Coming from aggregates

Two administrators create the course "Event Modeling" at the same moment; for the naming rules,
see [the course guide](https://example.org/guide).

## Decision Drivers

- A driver.
ADR
new_case
all_good
reader 1 '[]' '["see the course guide"]' true
reader 2 '[]' '["see the course guide"]' true
run_test "$LINK_ADR" "$POINTS" "$CASE/out"
expect "two readers' reference across a link: exits 1" exit_code_is 1
expect "two readers' reference across a link: counted" verdict '.outside_references == ["see the course guide"]'

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
