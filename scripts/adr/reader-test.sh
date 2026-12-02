#!/usr/bin/env bash
# SPDX-License-Identifier: MIT
# Reader test for the `### Coming from aggregates` subsection of an ADR (DOC-03, docs/templates/adr.md).
#
# Two fresh print-mode Claude Code agents take part in each of three runs. The reader gets only the subsection and the
# reader definition below: a developer who knows Axon Framework 4 aggregates and has not met DCB terms. It retells the
# scenario, what happens with aggregates and what DCB does, and quotes every unexplained term and every outside
# reference. The judge sees only that retelling and the points the subsection must convey, never the subsection.
#
# The agents answer a little differently from run to run, so the verdict is a majority of the three runs. A quoted term
# or outside reference counts only when the subsection contains it (letter case, spacing and Markdown emphasis aside,
# and a Markdown link read as its text) and at least two of the three readers report it, in the same words or one
# inside the other; a report of one reader only, or of words the subsection does not contain, is printed in the verdict
# and fails nothing. The test passes when no term and no outside reference counts, at least two readers call the text
# clear after one reading, and for each of the headings Scenario, With aggregates and With DCB at least two judges find
# every point conveyed.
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
# Exit status: 0 when the test passes, 1 when it fails, 2 on a usage error, a missing input or tool, or an agent that
# gives no structured answer that fits the schema twice. Run it from the repository root through `mise x --`, which
# provides jq; claude is the installed Claude Code. A failing test is fixed in the ADR text, never in the prompts, the
# points or this script.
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
| [.readers[] | .unexplained_terms | quoted($t)] as $terms
| [.readers[] | .outside_references | quoted($t)] as $refs
| {
    unexplained_terms: ($terms | agreed),
    outside_references: ($refs | agreed),
    reported_by_one_reader_only: (([$terms[][]] - ($terms | agreed)) + ([$refs[][]] - ($refs | agreed)) | unique),
    reported_but_not_in_the_text: ([.readers[] | (.unexplained_terms + .outside_references) | missing($t)[]] | unique),
    clear_runs: ([.readers[] | select(.clear_after_one_reading)] | length),
    scenario_conveyed_runs: ([.judges[] | select(.scenario_conveyed)] | length),
    with_aggregates_conveyed_runs: ([.judges[] | select(.with_aggregates_conveyed)] | length),
    with_dcb_conveyed_runs: ([.judges[] | select(.with_dcb_conveyed)] | length),
    missed_points: [.judges[] | .missed_points]
  }
| .pass = ((.unexplained_terms | length) == 0 and (.outside_references | length) == 0 and .clear_runs >= 2
    and .scenario_conveyed_runs >= 2 and .with_aggregates_conveyed_runs >= 2 and .with_dcb_conveyed_runs >= 2)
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

# ask <system file> <schema file> <prompt file> <answer file>, all relative to the output directory. An answer without
# structured output, or whose structured output lacks a required field or has one of the wrong type, is asked for once
# more before the test gives up.
ask() {
  local attempt
  for attempt in 1 2; do
    (cd "$out" && claude -p --safe-mode --tools "" --no-session-persistence --model sonnet --output-format json \
      --system-prompt "$(cat "$1")" --json-schema "$(cat "$2")" "$(cat "$3")" </dev/null) >"$out/$4" || true
    conforms "$out/$2" "$out/$4" && return 0
    echo "no structured answer that fits the schema in $out/$4 (attempt $attempt of 2)" >&2
  done
  exit 2
}

for i in 1 2 3; do
  ask reader-system.txt reader-schema.txt "reader-prompt-$n.txt" "reader-$n-$i.json"
  jq '.structured_output' "$out/reader-$n-$i.json" >"$out/retelling-$n-$i.json"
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
  echo "ADR-$n judge run $i:"
  cat "$out/judgement-$n-$i.json"
done

jq -s '{readers: .[0:3], judges: .[3:6]}' "$out/retelling-$n-1.json" "$out/retelling-$n-2.json" \
  "$out/retelling-$n-3.json" "$out/judgement-$n-1.json" "$out/judgement-$n-2.json" "$out/judgement-$n-3.json" \
  >"$out/answers-$n.json"
jq --rawfile text "$out/text-$n.md" -f "$out/verdict.jq" "$out/answers-$n.json" >"$out/verdict-$n.json"
echo "ADR-$n verdict:"
cat "$out/verdict-$n.json"
jq -e '.pass' "$out/verdict-$n.json" >/dev/null || {
  echo "ADR-$n reader test: FAIL" >&2
  exit 1
}
echo "ADR-$n reader test: PASS (majority of 3 runs)"
