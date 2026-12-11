#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Self-contained tests for reader-test.sh. Every case runs the real script on a small ADR with a stand-in `claude` first
# on PATH that returns scripted structured answers, so no Claude Code session is needed and CI can run them. The cases
# prove the pass rule of the script's header: a term a reader quotes is that reader's report unless the definition
# judge, reading the term and the reader's follow-up words, finds that the reader does not ask for a definition the
# subsection lacks, whatever the follow-up's own needs_missing_definition says; a follow-up or a definition judge
# without an answer that fits its schema twice, or without an entry for the term, leaves the term reported; a term or
# an outside reference fails the test only when at least two of the three readers report it, in the same words or one
# inside the other, and the subsection contains it (letter case, spacing and Markdown emphasis aside, and a Markdown
# link read as its text); a report of one reader only, of words the subsection does not contain or of a term the
# definition judge finds no missing definition for is listed in the verdict and fails nothing; at least two readers
# must find the text clear and at least two judges each heading conveyed. They also prove that a reader or judge answer
# without structured output, or with a missing field or a field of the wrong type, is asked for once more and a second
# one exits 2 without a verdict, that a usage error or a missing input exits 2, and that every agent runs without
# tools, in safe mode, without session persistence, with model sonnet and from the output directory, with the reader
# seeing only the subsection, the follow-up the subsection and its reader's answer under the reader's instructions, the
# definition judge only the quoted terms and the reader's follow-up words under its own instructions, and the judge
# never the subsection.
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
SCRIPT="$SCRIPT_DIR/reader-test.sh"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

passed=0
failed=0

# --- stand-in claude -----------------------------------------------------------------------------

# claude: answers like `claude -p --output-format json --json-schema <schema> <prompt>`. The role comes from the
# schema, tested in this order: one that names asks_for_missing_definition makes the call a definition-judge call (role
# definition), one that names needs_missing_definition a follow-up call (role followup), one that names
# unexplained_terms a reader call, any other a judge call. The k-th call of a role prints {"structured_output": ...}
# with the contents of $STANDIN_DIR/<role>.<k>.json, or an answer without structured output when that file does not
# exist. It records the prompt, the isolation flags it saw, its physical working directory, the value of
# --system-prompt and the value of --model in <role>.<k>.prompt, <role>.<k>.flags, <role>.<k>.cwd, <role>.<k>.system
# and <role>.<k>.model.
mkdir -p "$TMP/bin"
cat >"$TMP/bin/claude" <<'STANDIN'
#!/usr/bin/env bash
set -euo pipefail
role=judge flags='' prompt='' system='' model=''
while [[ $# -gt 0 ]]; do
  case $1 in
  --json-schema)
    if [[ $2 == *asks_for_missing_definition* ]]; then
      role=definition
    elif [[ $2 == *needs_missing_definition* ]]; then
      role=followup
    elif [[ $2 == *unexplained_terms* ]]; then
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
  --system-prompt)
    system=$2
    shift 2
    ;;
  --model)
    model=$2
    shift 2
    ;;
  --output-format)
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
printf '%s\n' "$system" >"$STANDIN_DIR/$role.$count.system"
printf '%s\n' "$model" >"$STANDIN_DIR/$role.$count.model"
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
# holds_null <file...>: each output file exists and holds null.
holds_null() {
  local f
  for f in "$@"; do
    [[ -f $CASE/out/$f && $(<"$CASE/out/$f") == null ]] || return 1
  done
}
calls() { cat "$STANDIN_DIR/$1.count" 2>/dev/null || echo 0; }
calls_are() { [[ $(calls "$1") -eq $2 ]]; }
no_agent_ran() { calls_are reader 0 && calls_are judge 0 && calls_are followup 0 && calls_are definition 0; }
# every_call <role> <test...>: the test, given the path of each recorded call file without its suffix, holds for every
# call of the role; a role without a call counter made no call.
every_call() {
  local role=$1 k
  shift
  for ((k = 1; k <= $(calls "$role"); k++)); do
    "$@" "$STANDIN_DIR/$role.$k" || return 1
  done
}
isolated() { [[ $(<"$1.flags") == 'safe-mode tools-none no-session-persistence' ]]; }
in_output_directory() { [[ $(<"$1.cwd") == "$(cd "$CASE/out" && pwd -P)" ]]; }
with_model_sonnet() { [[ $(<"$1.model") == sonnet ]]; }
reader_sees_only_the_subsection() {
  grep -Fq 'press the button' "$1.prompt" && ! grep -Fq 'never sees' "$1.prompt"
}
judge_never_sees_the_subsection() {
  ! grep -Fq 'press the button' "$1.prompt" && grep -Fq 'Two administrators create one course name' "$1.prompt"
}
# The follow-up runs under the reader's system prompt, not the judge's, on the subsection, the reader's answer and the
# reader's quoted term.
followup_is_the_reader() {
  cmp -s "$1.system" "$STANDIN_DIR/reader.1.system" && ! cmp -s "$1.system" "$STANDIN_DIR/judge.1.system"
}
followup_sees_the_subsection_and_the_answer() {
  local p=$1.prompt
  grep -Fq 'press the button' "$p" && grep -Fq 'YOUR ANSWER' "$p" && grep -Fq 'END ANSWER' "$p" &&
    grep -Fq 'Normalised Name' "$p" && grep -Fq 'needs_missing_definition' "$p" && ! grep -Fq 'never sees' "$p"
}
# The definition judge runs under a system prompt of its own on the quoted terms and the reader's follow-up words, never
# on the subsection, the reader's answer or the follow-up's own true or false.
definition_judge_has_its_own_instructions() {
  ! cmp -s "$1.system" "$STANDIN_DIR/reader.1.system" && ! cmp -s "$1.system" "$STANDIN_DIR/judge.1.system"
}
definition_judge_sees_only_the_requests() {
  local p=$1.prompt
  grep -Fq 'REQUESTS' "$p" && grep -Fq 'Normalised Name' "$p" && grep -Fq 'REQUEST-WORDS' "$p" &&
    grep -Fq 'asks_for_missing_definition' "$p" && ! grep -Fq 'press the button' "$p" &&
    ! grep -Fq 'needs_missing_definition' "$p" && ! grep -Fq 'YOUR ANSWER' "$p"
}

# --- scenario helpers ----------------------------------------------------------------------------

CASE=''
STANDIN_DIR=''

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

# followup <k> <entries>: the answer of the k-th follow-up call; entries is a JSON array of term entries.
followup() {
  printf '{"terms":%s}\n' "$2" >"$STANDIN_DIR/followup.$1.json"
}

# definition <k> <entries>: the answer of the k-th definition-judge call; entries is a JSON array of request entries.
definition() {
  printf '{"requests":%s}\n' "$2" >"$STANDIN_DIR/definition.$1.json"
}

# asks <k> <term> <follow-up boolean> <judge boolean>: the k-th follow-up and the k-th definition judgement for one
# term, given as a JSON string. The follow-up's words carry the marker REQUEST-WORDS, so a case can see where they go.
asks() {
  followup "$1" "[$(request "$2" "$3")]"
  definition "$1" "[{\"term\":$2,\"asks_for_missing_definition\":$4}]"
}

# request <term> <follow-up boolean>: one follow-up entry for a term given as a JSON string, with the marked words.
request() {
  printf '{"term":%s,"text_would_need_to_say":"REQUEST-WORDS: say what it means.","needs_missing_definition":%s}' \
    "$1" "$2"
}

# all_good: three readers who report nothing and find the text clear, three judges who find every heading conveyed.
all_good() {
  local k
  for k in 1 2 3; do
    reader "$k" '[]' '[]' true
    judge "$k" true true true
  done
}

# run_test [<argument>...]: runs the script in an environment built from nothing: `env -i` with the stand-in first on
# PATH, a HOME inside the test's temporary directory and the case's stand-in directory is the whole environment, so no
# variable of the caller reaches the script. By default it runs on the fixture ADR, the points file and the case's
# output directory. Sets OUT (both streams) and CODE.
run_test() {
  if [[ $# -eq 0 ]]; then
    set -- "$ADR" "$POINTS" "$CASE/out"
  fi
  CODE=0
  OUT=$(env -i PATH="$TMP/bin:$PATH" HOME="$TMP" STANDIN_DIR="$STANDIN_DIR" "$SCRIPT" "$@" 2>&1) || CODE=$?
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
expect "clean runs: no follow-up call" calls_are followup 0
expect "clean runs: no definition judge call" calls_are definition 0
expect "isolation: every reader call has no tools, safe mode, no session persistence" every_call reader isolated
expect "isolation: every judge call has no tools, safe mode, no session persistence" every_call judge isolated
expect "isolation: every call runs from the output directory" eval \
  'every_call reader in_output_directory && every_call judge in_output_directory'
expect "isolation: the reader gets the subsection and nothing after it" every_call reader reader_sees_only_the_subsection
expect "isolation: the judge gets the points and never the subsection" every_call judge judge_never_sees_the_subsection

# 2. A term that one reader only reports is listed and fails nothing. In cases 2 to 5 every reader that lists a term
# gets a follow-up and a definition judgement that it asks for a missing definition, so the term is its report.
new_case
all_good
reader 1 '["Normalised Name"]' '[]' true
asks 1 '"Normalised Name"' true true
run_test
expect "one reader's term: exits 0" exit_code_is 0
expect "one reader's term: listed under reported_by_one_reader_only" \
  verdict '.unexplained_terms == [] and .reported_by_one_reader_only == ["normalised name"]'

# 3. A term that two readers report in different letter case and spacing counts, and the test fails.
new_case
all_good
reader 1 '["Normalised Name"]' '[]' true
reader 2 '["*normalised  name*"]' '[]' true
asks 1 '"Normalised Name"' true true
asks 2 '"*normalised  name*"' true true
run_test
expect "two readers' term: exits 1" exit_code_is 1
expect "two readers' term: prints the FAIL line" contains 'ADR-0099 reader test: FAIL'
expect "two readers' term: counted as unexplained" verdict '(.pass | not) and .unexplained_terms == ["normalised name"]'

# 4. Two reports of which one lies inside the other count as agreement.
new_case
all_good
reader 1 '["normalised name"]' '[]' true
reader 3 '["normalised"]' '[]' true
asks 1 '"normalised name"' true true
asks 2 '"normalised"' true true
run_test
expect "one term inside the other: exits 1" exit_code_is 1
expect "one term inside the other: both counted" verdict '.unexplained_terms == ["normalised", "normalised name"]'

# 5. Words that the subsection does not contain are listed and fail nothing, even when two readers report them.
new_case
all_good
reader 1 '["consistency marker"]' '[]' true
reader 2 '["Consistency Marker"]' '[]' true
asks 1 '"consistency marker"' true true
asks 2 '"Consistency Marker"' true true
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

# 12. Follow-up and definition judge. listed_by_two: a fresh case in which readers 1 and 2 list Normalised Name, reader
# 3 lists nothing, every reader finds the text clear and every judge finds every heading conveyed. The k-th follow-up
# and definition-judge calls belong to reader k.
listed_by_two() {
  new_case
  all_good
  reader 1 '["Normalised Name"]' '[]' true
  reader 2 '["Normalised Name"]' '[]' true
}

# Only a reader that lists a term gets a follow-up and a definition judge, each isolated with model sonnet: the
# follow-up as the reader on the subsection and its answer, the definition judge on the quoted term and the reader's
# words only.
listed_by_two
asks 1 '"Normalised Name"' true true
asks 2 '"Normalised Name"' true true
run_test
expect "follow-up isolation: two follow-up and two definition judge calls" \
  eval 'calls_are followup 2 && calls_are definition 2'
expect "follow-up isolation: every follow-up call has no tools, safe mode, no session persistence" \
  every_call followup isolated
expect "follow-up isolation: every follow-up call runs from the output directory with model sonnet" \
  eval 'every_call followup in_output_directory && every_call followup with_model_sonnet'
expect "follow-up isolation: every follow-up call has the reader's system prompt, not the judge's" \
  every_call followup followup_is_the_reader
expect "follow-up isolation: every follow-up call gets the subsection, the answer and the term" \
  every_call followup followup_sees_the_subsection_and_the_answer
expect "follow-up isolation: every definition judge call has no tools, safe mode, no session persistence" \
  every_call definition isolated
expect "follow-up isolation: every definition judge call runs from the output directory with model sonnet" \
  eval 'every_call definition in_output_directory && every_call definition with_model_sonnet'
expect "follow-up isolation: every definition judge call has a system prompt of its own" \
  every_call definition definition_judge_has_its_own_instructions
expect "follow-up isolation: every definition judge call gets the terms and the reader's words only" \
  every_call definition definition_judge_sees_only_the_requests

# A term that the definition judge finds asking for a missing definition counts.
listed_by_two
asks 1 '"Normalised Name"' true true
asks 2 '"Normalised Name"' true true
run_test
expect "follow-up judged to ask for a missing definition: exits 1" exit_code_is 1
expect "follow-up judged to ask for a missing definition: counted" \
  verdict '(.pass | not) and .unexplained_terms == ["normalised name"] and .listed_without_missing_definition == []'

# A term that the definition judge finds not asking for a missing definition is listed and fails nothing.
listed_by_two
asks 1 '"Normalised Name"' false false
asks 2 '"Normalised Name"' false false
run_test
expect "follow-up judged not to ask for a missing definition: exits 0" exit_code_is 0
expect "follow-up judged not to ask for a missing definition: listed under listed_without_missing_definition" \
  verdict '.pass and .unexplained_terms == [] and .listed_without_missing_definition == ["normalised name"]
    and .reported_by_one_reader_only == []'

# The follow-up's own true or false is never read: the definition judge decides.
listed_by_two
asks 1 '"Normalised Name"' true false
asks 2 '"Normalised Name"' true false
run_test
expect "follow-up boolean true, judged not to ask: exits 0" exit_code_is 0
expect "follow-up boolean true, judged not to ask: listed under listed_without_missing_definition" \
  verdict '.listed_without_missing_definition == ["normalised name"]'
listed_by_two
asks 1 '"Normalised Name"' false true
asks 2 '"Normalised Name"' false true
run_test
expect "follow-up boolean false, judged to ask: exits 1" exit_code_is 1
expect "follow-up boolean false, judged to ask: counted" verdict '.unexplained_terms == ["normalised name"]'

# A term that the definition judge finds asking for one reader only is that reader's report only.
listed_by_two
asks 1 '"Normalised Name"' true true
asks 2 '"Normalised Name"' false false
run_test
expect "follow-up of one reader only judged to ask: exits 0" exit_code_is 0
expect "follow-up of one reader only judged to ask: listed under reported_by_one_reader_only" \
  verdict '.unexplained_terms == [] and .reported_by_one_reader_only == ["normalised name"]'

# A follow-up without structured output is asked for once more; a second one keeps every listed term, with no
# definition judge, and never exits 2.
listed_by_two
run_test
expect "follow-up without structured output: exits 1, not 2" exit_code_is 1
expect "follow-up without structured output: four follow-up calls, no definition judge call" \
  eval 'calls_are followup 4 && calls_are definition 0'
expect "follow-up without structured output: says so" contains 'no follow-up answer that fits'
expect "follow-up without structured output: counted" verdict '.unexplained_terms == ["normalised name"]'
expect "follow-up without structured output: no definitions and no judgement" \
  holds_null definitions-0099-1.json judged-0099-1.json

# A follow-up with a field of the wrong type, the wrong number of entries or no terms array is no answer.
listed_by_two
followup 1 '[{"term":"Normalised Name","text_would_need_to_say":"x","needs_missing_definition":"no"}]'
followup 2 "[$(request '"Normalised Name"' false), $(request '"Normalised Name"' false)]"
echo '{"text_would_need_to_say":"x"}' >"$STANDIN_DIR/followup.3.json"
echo '{"terms":"Normalised Name"}' >"$STANDIN_DIR/followup.4.json"
run_test
expect "follow-up of the wrong shape: exits 1" exit_code_is 1
expect "follow-up of the wrong shape: four follow-up calls, no definition judge call" \
  eval 'calls_are followup 4 && calls_are definition 0'
expect "follow-up of the wrong shape: counted" verdict '.unexplained_terms == ["normalised name"]'

# A follow-up that fails once and then fits is used.
listed_by_two
echo '{"terms":[{"term":"Normalised Name"}]}' >"$STANDIN_DIR/followup.1.json"
followup 2 "[$(request '"Normalised Name"' false)]"
followup 3 "[$(request '"Normalised Name"' false)]"
definition 1 '[{"term":"Normalised Name","asks_for_missing_definition":false}]'
definition 2 '[{"term":"Normalised Name","asks_for_missing_definition":false}]'
run_test
expect "follow-up asked again: exits 0" exit_code_is 0
expect "follow-up asked again: three follow-up and two definition judge calls" \
  eval 'calls_are followup 3 && calls_are definition 2'
expect "follow-up asked again: listed under listed_without_missing_definition" \
  verdict '.listed_without_missing_definition == ["normalised name"]'

# A follow-up without an entry for the listed term keeps it, whatever the judge says about another term.
listed_by_two
asks 1 '"course"' false false
asks 2 '"course"' false false
run_test
expect "follow-up for another term: exits 1" exit_code_is 1
expect "follow-up for another term: counted" verdict '.unexplained_terms == ["normalised name"]'

# Terms are judged one by one.
new_case
all_good
reader 1 '["Normalised Name", "Event Modeling"]' '[]' true
reader 2 '["Normalised Name", "Event Modeling"]' '[]' true
for k in 1 2; do
  followup "$k" "[$(request '"Normalised Name"' true), $(request '"Event Modeling"' false)]"
  definition "$k" '[{"term":"Normalised Name","asks_for_missing_definition":false},
    {"term":"Event Modeling","asks_for_missing_definition":true}]'
done
run_test
expect "follow-up per term: exits 1" exit_code_is 1
expect "follow-up per term: only the term judged to ask counts" \
  verdict '.unexplained_terms == ["event modeling"] and .listed_without_missing_definition == ["normalised name"]'

# A definition judge without structured output is asked for once more; a second one keeps every term of that reader,
# and never exits 2.
listed_by_two
followup 1 "[$(request '"Normalised Name"' false)]"
followup 2 "[$(request '"Normalised Name"' false)]"
run_test
expect "follow-up judge without structured output: exits 1, not 2" exit_code_is 1
expect "follow-up judge without structured output: four definition judge calls" calls_are definition 4
expect "follow-up judge without structured output: says so" contains 'no definition judgement that fits'
expect "follow-up judge without structured output: counted" verdict '.unexplained_terms == ["normalised name"]'
expect "follow-up judge without structured output: no judgement" \
  holds_null judged-0099-1.json

# A definition judgement with a field of the wrong type, the wrong number of entries or no requests array is no answer.
listed_by_two
followup 1 "[$(request '"Normalised Name"' false)]"
followup 2 "[$(request '"Normalised Name"' false)]"
definition 1 '[{"term":"Normalised Name","asks_for_missing_definition":"no"}]'
definition 2 '[{"term":"Normalised Name","asks_for_missing_definition":false},
  {"term":"Normalised Name","asks_for_missing_definition":false}]'
echo '{"term":"Normalised Name"}' >"$STANDIN_DIR/definition.3.json"
echo '{"requests":"Normalised Name"}' >"$STANDIN_DIR/definition.4.json"
run_test
expect "follow-up judge of the wrong shape: exits 1" exit_code_is 1
expect "follow-up judge of the wrong shape: four definition judge calls" calls_are definition 4
expect "follow-up judge of the wrong shape: counted" verdict '.unexplained_terms == ["normalised name"]'

# A definition judgement that fails once and then fits is used.
listed_by_two
followup 1 "[$(request '"Normalised Name"' false)]"
followup 2 "[$(request '"Normalised Name"' false)]"
echo '{"requests":[{"term":"Normalised Name"}]}' >"$STANDIN_DIR/definition.1.json"
definition 2 '[{"term":"Normalised Name","asks_for_missing_definition":false}]'
definition 3 '[{"term":"Normalised Name","asks_for_missing_definition":false}]'
run_test
expect "follow-up judge asked again: exits 0" exit_code_is 0
expect "follow-up judge asked again: three definition judge calls" calls_are definition 3
expect "follow-up judge asked again: listed under listed_without_missing_definition" \
  verdict '.listed_without_missing_definition == ["normalised name"]'

# A definition judgement that names another term than the follow-up keeps the term.
listed_by_two
followup 1 "[$(request '"Normalised Name"' false)]"
followup 2 "[$(request '"Normalised Name"' false)]"
definition 1 '[{"term":"course","asks_for_missing_definition":false}]'
definition 2 '[{"term":"course","asks_for_missing_definition":false}]'
run_test
expect "follow-up judge naming another term: exits 1" exit_code_is 1
expect "follow-up judge naming another term: counted" verdict '.unexplained_terms == ["normalised name"]'

echo
echo "$passed passed, $failed failed"
[[ $failed -eq 0 ]]
