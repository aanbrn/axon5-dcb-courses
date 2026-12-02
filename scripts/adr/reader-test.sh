#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Reader test for the `### Coming from aggregates` subsection of an ADR (DOC-03, docs/templates/adr.md).
#
# Fresh print-mode Claude Code agents take part in each of three runs: a reader; a follow-up and a definition judge
# when the reader quotes a term; and a judge. The reader gets only the subsection and the reader definition below: a
# developer who knows Axon Framework 4 aggregates and has not met DCB terms. It retells the scenario, what happens with
# aggregates and what DCB does, and quotes every unexplained term and every outside reference. The follow-up is the
# same reader, with the subsection and its own answer in front of it: for each term it quoted, it says what the
# subsection would have to say, and where, for it not to list the term. The definition judge sees only each quoted term
# and those words of the reader, never the subsection, and decides whether the reader asks for a definition of the
# term, what it means or names, that by the reader's own words the subsection does not give anywhere. The judge sees
# only the retelling and the points the subsection must convey, never the subsection.
#
# The agents answer a little differently from run to run, so the verdict is a majority of the three runs. A quoted term
# is the reader's report unless the definition judge finds that the reader does not ask for a definition the
# subsection lacks; such a term is printed in the verdict and fails nothing. The follow-up also answers
# needs_missing_definition, its own true or false, which is kept in its answer file and never counted. A follow-up or a
# definition judge without an answer that fits its schema twice, or without an entry for a term, leaves the term
# reported. A reported term or a quoted outside reference counts only when the subsection contains it (letter case,
# spacing and Markdown emphasis aside, and a Markdown link read as its text) and at least two of the three readers
# report it, in the same words or one inside the other; a report of one reader only, or of words the subsection does
# not contain, is printed in the verdict and fails nothing. The test passes when no term and no outside reference
# counts, at least two readers call the text clear after one reading, and for each of the headings Scenario, With
# aggregates and With DCB at least two judges find every point conveyed.
#
# The agents run without tools, in safe mode (no CLAUDE.md, skills, plugins, hooks or MCP servers), without session
# persistence and from the output directory, and answer through a fixed JSON schema. jq checks each answer against the
# schema (every required field present, with its type) before any field is read, and an answer that fails the check is
# asked for once more. CI has no Claude Code session, so the plan that writes or rewrites such an ADR runs the test
# locally.
#
# Usage: reader-test.sh <ADR file> <points file> <output directory>
#   <ADR file>          docs/adr/NNNN-<slug>.md; its four-digit number NNNN names the points block
#   <points file>       a file, usually the PLAN.md that writes the ADR, holding the points between the lines
#                       `<!-- points-NNNN:begin -->` and `<!-- points-NNNN:end -->`, under the headings Scenario,
#                       With aggregates and With DCB
#   <output directory>  receives the prompts, the answers of all three runs and the verdict
#
# Exit status: 0 when the test passes, 1 when it fails, 2 on a usage error, a missing input or tool, or a reader or
# judge that gives no structured answer that fits the schema twice; a follow-up or a definition judge without one never
# ends the test. Run it from the repository root through `mise x --`, which provides jq; claude is the installed Claude
# Code. A failing test is fixed in the ADR text, never in the prompts, the points or this script.
set -euo pipefail

if [[ $# -ne 3 ]]; then
  echo "usage: reader-test.sh <ADR file> <points file> <output directory>" >&2
  exit 2
fi
adr=$1 points=$2 out=$3
n=$(basename "$adr" | cut -c1-4)
if [[ ! $n =~ ^[0-9]{4}$ ]]; then
  echo "no four-digit ADR number at the start of the file name $adr" >&2
  exit 2
fi
for tool in claude jq; do
  command -v "$tool" >/dev/null || {
    echo "$tool is not on PATH" >&2
    exit 2
  }
done
mkdir -p "$out"

# block <file> <name>: the lines between `<!-- name:begin -->` and `<!-- name:end -->`.
block() { awk -v b="$2" '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$1"; }

cat >"$out/reader-system.txt" <<'EOF'
You are a backend developer who has built event-sourced systems with Axon Framework 4. You know aggregates well: one
aggregate per entity, each with its own stream of events; a command loads one aggregate, changes it and appends new
events; two commands that change the same aggregate at the same time collide on its version number, so one of them
fails or is retried; a rule that spans several aggregates needs extra machinery such as a saga or a lookup table.

You have never read about Dynamic Consistency Boundaries (DCB) and you do not know its vocabulary, for example: tag,
criteria or criterion, consistency marker, knowledge marker, append condition, conditional append, sourcing or to
source events, consistency boundary, decision model. You know nothing about the project the text comes from beyond
what the text itself says.

Answer from the text only. Do not fill a gap with what you might know about DCB or guess about the project. When the
text does not explain something you need, report it.
EOF

cat >"$out/reader-task.txt" <<'EOF'
The text between the lines BEGIN TEXT and END TEXT is one subsection of an architecture decision record, given to you
on its own. Read it once, as the developer your instructions describe, and fill in every field from the text only.

- scenario: retell in your own words the concrete situation the text describes: who does what, and what happens at the
  same time if the text says so.
- with_aggregates: retell what happens in that situation when it is built with aggregates, as the text tells it,
  including the consequence that a user or a developer would notice.
- with_dcb: retell what the DCB design does instead, and why the outcome differs.
- unexplained_terms: every technical term or name, a word or a short phrase, that the text uses without saying what it
  means where it appears, and whose meaning you cannot tell. Words of the background your instructions describe, such
  as aggregate, event, stream, event store, version, command, retry, saga, event handler or lookup table, need no
  explanation. Quote each term exactly as the text writes it. List words whose meaning is unclear, not details you
  would like to know more about. An empty list when there is none.
- open_questions: details you would like to know more about after reading, for example how a mechanism works inside.
  These do not count against the text. An empty list when there is none.
- outside_references: every place where the text points to something it does not contain and that you would have to
  read to follow it, such as an earlier section, a decision identifier or another document. Quote the words of the text
  that point there, exactly as the text writes them. A link offered only for further reading does not count. An empty
  list when there is none.
- clear_after_one_reading: true only when, after this one reading, you could explain the scenario, what happens with
  aggregates and what DCB does to a colleague without the rest of the document.
EOF

cat >"$out/reader-schema.txt" <<'EOF'
{"type":"object","additionalProperties":false,"required":["scenario","with_aggregates","with_dcb","unexplained_terms","open_questions","outside_references","clear_after_one_reading"],"properties":{"scenario":{"type":"string"},"with_aggregates":{"type":"string"},"with_dcb":{"type":"string"},"unexplained_terms":{"type":"array","items":{"type":"string"}},"open_questions":{"type":"array","items":{"type":"string"}},"outside_references":{"type":"array","items":{"type":"string"}},"clear_after_one_reading":{"type":"boolean"}}}
EOF

cat >"$out/followup-task.txt" <<'EOF'
The text between BEGIN TEXT and END TEXT above is the text you read, and between YOUR ANSWER and END ANSWER is the
answer you gave as the developer your instructions describe. This is a follow-up about that answer: it does not change
the answer, and there is no right or wrong reply. For each term in your field unexplained_terms, in the order you
listed them, fill in one entry of terms, from the text only, as the same developer:

- term: the term, exactly as you quoted it.
- text_would_need_to_say: what the text would have to say, and where, for you not to list the term, in one or two
  sentences.
- needs_missing_definition: true when what you wrote in text_would_need_to_say asks for a definition of the term, a
  statement of what the term means or what it names, that the text does not give anywhere. Using the term, or
  describing something near it without saying that the term means or names it, does not give one. false when the text
  gives such a statement somewhere, even if you would like it earlier, in other words or in more detail, and when you
  ask only for where the term comes from, who uses it, whether it is established, a source, a number, an example or
  how something works inside.
EOF

cat >"$out/followup-schema.txt" <<'EOF'
{"type":"object","additionalProperties":false,"required":["terms"],"properties":{"terms":{"type":"array","items":{"type":"object","additionalProperties":false,"required":["term","text_would_need_to_say","needs_missing_definition"],"properties":{"term":{"type":"string"},"text_would_need_to_say":{"type":"string"},"needs_missing_definition":{"type":"boolean"}}}}}}
EOF

# The check of a follow-up answer: an object whose terms array holds one entry per listed term ($k), each with a string
# term, a string text_would_need_to_say and a boolean needs_missing_definition.
cat >"$out/followup-check.jq" <<'EOF'
.structured_output as $o
| ($o | type) == "object" and ($o.terms | type) == "array" and ($o.terms | length) == $k
  and all($o.terms[]; type == "object" and (.term | type) == "string"
    and (.text_would_need_to_say | type) == "string" and (.needs_missing_definition | type) == "boolean")
EOF

cat >"$out/definition-judge-system.txt" <<'EOF'
You read what a reader said about terms the reader listed as unexplained after reading a text once. You do not see
the text. Decide from the reader's own words only: do not judge whether the text should explain a term, and do not use
what you know about a term.
EOF

cat >"$out/definition-judge-task.txt" <<'EOF'
REQUESTS is a JSON array. Each entry holds a term that a reader listed as unexplained after reading a text once, and
request: the reader's own answer to the question what the text would have to say, and where, for the reader not to
list the term. For each entry of REQUESTS, in the same order, fill in one entry of requests:

- term: the term, exactly as REQUESTS gives it.
- asks_for_missing_definition: true when the request asks for a definition of the term, a statement of what the term
  means or what it names, that by the reader's words the text does not give anywhere. By the reader's words, a text
  that uses the term, or that describes something near it without saying that the term means or names it, does not
  give one. false only when the reader's words say that the text gives such a statement somewhere, even if the reader
  would like it earlier, in other words or in more detail, or when the request asks only for where the term comes
  from, who uses it, whether it is established, a source, a number, an example or how something works inside. When
  the reader's words do not settle it, true.
EOF

cat >"$out/definition-judge-schema.txt" <<'EOF'
{"type":"object","additionalProperties":false,"required":["requests"],"properties":{"requests":{"type":"array","items":{"type":"object","additionalProperties":false,"required":["term","asks_for_missing_definition"],"properties":{"term":{"type":"string"},"asks_for_missing_definition":{"type":"boolean"}}}}}}
EOF

# The check of a definition judgement: an object whose requests array holds one entry per follow-up entry ($k), each
# with a string term and a boolean asks_for_missing_definition.
cat >"$out/definition-judge-check.jq" <<'EOF'
.structured_output as $o
| ($o | type) == "object" and ($o.requests | type) == "array" and ($o.requests | length) == $k
  and all($o.requests[]; type == "object" and (.term | type) == "string"
    and (.asks_for_missing_definition | type) == "boolean")
EOF

cat >"$out/judge-system.txt" <<'EOF'
You compare a reader's retelling of one section of a document with the points that section must convey. You do not
see the section itself. Judge substance, not wording: a point counts as conveyed when the retelling states its idea in
any words. It does not count when the retelling is vaguer than the point, leaves out the consequence the point names,
or contradicts it. Do not give credit for what a reader could have known without the section.
EOF

cat >"$out/judge-task.txt" <<'EOF'
POINTS lists, under the three headings Scenario, With aggregates and With DCB, what a reader must take away from one
section. RETELLING is the JSON a reader wrote after reading that section once: its fields scenario, with_aggregates and
with_dcb answer the three headings. For each heading, decide whether the retelling conveys every point listed under it,
and list each point it misses, quoted from POINTS.
EOF

cat >"$out/judge-schema.txt" <<'EOF'
{"type":"object","additionalProperties":false,"required":["scenario_conveyed","with_aggregates_conveyed","with_dcb_conveyed","missed_points"],"properties":{"scenario_conveyed":{"type":"boolean"},"with_aggregates_conveyed":{"type":"boolean"},"with_dcb_conveyed":{"type":"boolean"},"missed_points":{"type":"array","items":{"type":"string"}}}}
EOF

# The verdict over the three runs. Reports and the subsection are compared in one form: lower case, every Markdown link
# reduced to its text, no Markdown emphasis, backticks or straight double quotes, single spaces.
cat >"$out/verdict.jq" <<'EOF'
def norm: ascii_downcase | gsub("\\[(?<t>[^\\]]*)\\]\\([^)]*\\)"; "\(.t)") | gsub("[`*_\"]"; "") | gsub("\\s+"; " ") | sub("^ "; "") | sub(" $"; "");
def quoted($t): [.[] | norm | select(length > 0) | . as $x | select($t | contains($x))] | unique;
def missing($t): [.[] | norm | select(length > 0) | . as $x | select($t | contains($x) | not)] | unique;
def agreed: . as $l
  | [$l[][] as $x
    | select([$l[] | select(any(.[]; . as $u | ($u | contains($x)) or ($x | contains($u))))] | length >= 2)
    | $x]
  | unique;
($text | norm) as $t
| [.counted[] | quoted($t)] as $terms
| [.readers[] | .unexplained_terms | quoted($t)] as $listed
| [.readers[] | .outside_references | quoted($t)] as $refs
| {
    unexplained_terms: ($terms | agreed),
    outside_references: ($refs | agreed),
    reported_by_one_reader_only: (([$terms[][]] - ($terms | agreed)) + ([$refs[][]] - ($refs | agreed)) | unique),
    reported_but_not_in_the_text: ([.readers[] | (.unexplained_terms + .outside_references) | missing($t)[]] | unique),
    listed_without_missing_definition: ([$listed[][]] - [$terms[][]] | unique),
    clear_runs: ([.readers[] | select(.clear_after_one_reading)] | length),
    scenario_conveyed_runs: ([.judges[] | select(.scenario_conveyed)] | length),
    with_aggregates_conveyed_runs: ([.judges[] | select(.with_aggregates_conveyed)] | length),
    with_dcb_conveyed_runs: ([.judges[] | select(.with_dcb_conveyed)] | length),
    missed_points: [.judges[] | .missed_points]
  }
| .pass = ((.unexplained_terms | length) == 0 and (.outside_references | length) == 0 and .clear_runs >= 2
    and .scenario_conveyed_runs >= 2 and .with_aggregates_conveyed_runs >= 2 and .with_dcb_conveyed_runs >= 2)
EOF

# The terms one reader reports: every term it listed, except one for which every follow-up entry naming it is judged,
# under the same term, not to ask for a missing definition.
cat >"$out/counted.jq" <<'EOF'
. as $answer
| $definitions[0] as $d
| $judged[0] as $j
| if ($d | type) != "object" or ($j | type) != "object" then $answer.unexplained_terms
  else [$answer.unexplained_terms[] | . as $t
    | [range(0; $d.terms | length) as $x
      | select(($d.terms[$x].term | norm) == ($t | norm))
      | $j.requests[$x]
      | if type == "object" and (.term | type) == "string" and (.term | norm) == ($d.terms[$x].term | norm)
        then .asks_for_missing_definition else null end] as $v
    | select(($v | length) == 0 or any($v[]; . != false))]
  end
EOF

block "$points" "points-$n" >"$out/points-$n.txt"
test -s "$out/points-$n.txt" || {
  echo "missing block points-$n in $points" >&2
  exit 2
}
awk '/^### Coming from aggregates$/ { s = 1; next } s && /^#/ { exit } s' "$adr" >"$out/text-$n.md"
test -s "$out/text-$n.md" || {
  echo "no Coming from aggregates subsection in $adr" >&2
  exit 2
}
{
  cat "$out/reader-task.txt"
  printf '\nBEGIN TEXT\n'
  cat "$out/text-$n.md"
  printf 'END TEXT\n'
} >"$out/reader-prompt-$n.txt"

# conforms <schema file> <answer file>: the structured output of the answer holds every field that the schema requires,
# each with the type the schema gives it (an array property holds strings). The CLI enforces the schema only in the
# normal case, so the script checks it again before any field is read.
conforms() {
  jq -e --slurpfile schema "$1" '
    def typed($p): if $p.type == "array" then type == "array" and all(.[]; type == "string") else type == $p.type end;
    .structured_output as $o
    | ($o | type) == "object"
      and all($schema[0].required[]; . as $k | ($o | has($k)) and ($o[$k] | typed($schema[0].properties[$k])))' \
    "$2" >/dev/null 2>&1
}

# call <system file> <schema file> <prompt file> <answer file>, all relative to the output directory: one print-mode
# agent without tools, in safe mode, without session persistence and from the output directory.
call() {
  (cd "$out" && claude -p --safe-mode --tools "" --no-session-persistence --model sonnet --output-format json \
    --system-prompt "$(cat "$1")" --json-schema "$(cat "$2")" "$(cat "$3")" </dev/null) >"$out/$4" || true
}

# ask <system file> <schema file> <prompt file> <answer file>, all relative to the output directory. An answer without
# structured output, or whose structured output lacks a required field or has one of the wrong type, is asked for once
# more before the test gives up.
ask() {
  local attempt
  for attempt in 1 2; do
    call "$1" "$2" "$3" "$4"
    conforms "$out/$2" "$out/$4" && return 0
    echo "no structured answer that fits the schema in $out/$4 (attempt $attempt of 2)" >&2
  done
  exit 2
}

# follow_up <i>: the follow-up of reader i, as the same reader, on its prompt and its own answer, when it listed at
# least one term. Writes the structured output to definitions-NNNN-<i>.json: {"terms":[]} without a call when the
# reader listed nothing, and null when no answer passes followup-check.jq twice, so that every term the reader listed
# stays reported. A follow-up never ends the test.
follow_up() {
  local i=$1 k attempt
  k=$(jq '.unexplained_terms | length' "$out/retelling-$n-$i.json")
  if [[ $k -eq 0 ]]; then
    echo '{"terms":[]}' >"$out/definitions-$n-$i.json"
    return 0
  fi
  {
    cat "$out/reader-prompt-$n.txt"
    printf '\nYOUR ANSWER\n'
    cat "$out/retelling-$n-$i.json"
    printf 'END ANSWER\n\n'
    cat "$out/followup-task.txt"
  } >"$out/followup-prompt-$n-$i.txt"
  for attempt in 1 2; do
    call reader-system.txt followup-schema.txt "followup-prompt-$n-$i.txt" "followup-$n-$i.json"
    if jq -e --argjson k "$k" -f "$out/followup-check.jq" "$out/followup-$n-$i.json" >/dev/null 2>&1; then
      jq '.structured_output' "$out/followup-$n-$i.json" >"$out/definitions-$n-$i.json"
      return 0
    fi
    echo "no follow-up answer that fits the schema in $out/followup-$n-$i.json (attempt $attempt of 2)" >&2
  done
  echo null >"$out/definitions-$n-$i.json"
  echo "ADR-$n follow-up run $i: no answer, so every term reader $i listed counts" >&2
}

# judge_definitions <i>: the definition judge of reader i's follow-up, when the follow-up gave an answer that fits its
# schema. It sees each quoted term and the reader's words for it, never the subsection or the follow-up's own true or
# false, and writes its structured output to judged-NNNN-<i>.json: {"requests":[]} without a call when the reader
# listed nothing, and null when the follow-up gave no such answer or no judgement passes definition-judge-check.jq
# twice, so that every term the reader listed stays reported. A definition judge never ends the test.
judge_definitions() {
  local i=$1 m attempt answer
  answer="definition-judge-$n-$i.json"
  if ! jq -e 'type == "object"' "$out/definitions-$n-$i.json" >/dev/null; then
    echo null >"$out/judged-$n-$i.json"
    return 0
  fi
  m=$(jq '.terms | length' "$out/definitions-$n-$i.json")
  if [[ $m -eq 0 ]]; then
    echo '{"requests":[]}' >"$out/judged-$n-$i.json"
    return 0
  fi
  {
    cat "$out/definition-judge-task.txt"
    printf '\nREQUESTS\n'
    jq '[.terms[] | {term, request: .text_would_need_to_say}]' "$out/definitions-$n-$i.json"
  } >"$out/definition-judge-prompt-$n-$i.txt"
  for attempt in 1 2; do
    call definition-judge-system.txt definition-judge-schema.txt "definition-judge-prompt-$n-$i.txt" "$answer"
    if jq -e --argjson k "$m" -f "$out/definition-judge-check.jq" "$out/$answer" >/dev/null 2>&1; then
      jq '.structured_output' "$out/$answer" >"$out/judged-$n-$i.json"
      return 0
    fi
    echo "no definition judgement that fits the schema in $out/$answer (attempt $attempt of 2)" >&2
  done
  echo null >"$out/judged-$n-$i.json"
  echo "ADR-$n definition judge run $i: no answer, so every term reader $i listed counts" >&2
}

for i in 1 2 3; do
  ask reader-system.txt reader-schema.txt "reader-prompt-$n.txt" "reader-$n-$i.json"
  jq '.structured_output' "$out/reader-$n-$i.json" >"$out/retelling-$n-$i.json"
  follow_up "$i"
  judge_definitions "$i"
  jq --slurpfile definitions "$out/definitions-$n-$i.json" --slurpfile judged "$out/judged-$n-$i.json" \
    "$(head -n 1 "$out/verdict.jq" && cat "$out/counted.jq")" "$out/retelling-$n-$i.json" >"$out/counted-$n-$i.json"
  {
    cat "$out/judge-task.txt"
    printf '\nPOINTS\n'
    cat "$out/points-$n.txt"
    printf '\nRETELLING\n'
    cat "$out/retelling-$n-$i.json"
  } >"$out/judge-prompt-$n-$i.txt"
  ask judge-system.txt judge-schema.txt "judge-prompt-$n-$i.txt" "judge-$n-$i.json"
  jq '.structured_output' "$out/judge-$n-$i.json" >"$out/judgement-$n-$i.json"
  echo "ADR-$n reader run $i:"
  cat "$out/retelling-$n-$i.json"
  echo "ADR-$n follow-up run $i:"
  cat "$out/definitions-$n-$i.json"
  echo "ADR-$n definition judge run $i:"
  cat "$out/judged-$n-$i.json"
  echo "ADR-$n judge run $i:"
  cat "$out/judgement-$n-$i.json"
done

jq -s '{readers: .[0:3], judges: .[3:6], counted: .[6:9]}' "$out/retelling-$n-1.json" "$out/retelling-$n-2.json" \
  "$out/retelling-$n-3.json" "$out/judgement-$n-1.json" "$out/judgement-$n-2.json" "$out/judgement-$n-3.json" \
  "$out/counted-$n-1.json" "$out/counted-$n-2.json" "$out/counted-$n-3.json" >"$out/answers-$n.json"
jq --rawfile text "$out/text-$n.md" -f "$out/verdict.jq" "$out/answers-$n.json" >"$out/verdict-$n.json"
echo "ADR-$n verdict:"
cat "$out/verdict-$n.json"
jq -e '.pass' "$out/verdict-$n.json" >/dev/null || {
  echo "ADR-$n reader test: FAIL" >&2
  exit 1
}
echo "ADR-$n reader test: PASS (majority of 3 runs)"
