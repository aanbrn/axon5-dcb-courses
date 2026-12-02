---
phase: quick-261202-idv
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/adr/reader-test.sh
  - scripts/adr/test-reader-test.sh
  - README.md
  - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
autonomous: true
requirements: [DOC-01]

estimate:
  tokens: 95000
  raw_tokens: 95000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "The SUMMARY holds a diagnosis of reader-test rounds 1 to 4 of 261202-eq0 that quotes the raw answers and assigns every failing item (the DCB name, `boundary`, `sequence number`, the With DCB misses, the reference to the article) to its cause: text, reference point, persona, judge or verdict logic"
    - "The judges measure against the `points-9061` block of this plan, fixed before any run: a save refused when a new matching event was stored after the read, the command run again, each command guarding its own set of course and student events; whether the reader can tell what the name means is left to the unexplained-terms check, the channel built for it"
    - "The verdict of `scripts/adr/reader-test.sh` compares a Markdown link by its text, proven red then green by a new case of `scripts/adr/test-reader-test.sh`, so a reference that two readers quote across a link counts instead of being dropped"
    - "The reader persona of the shared script changes only if the calibration rule of Task 1 holds and ADR-0024 and ADR-0026 still pass under it; otherwise it stays byte-identical"
    - "Under the final instrument both negative controls fail: N1 (the pre-eq0 lead of fedc2c2) and N2 (the current lead with the DCB name used unexplained), N2 with the name counted as unexplained"
    - "The README lead keeps every accuracy fix of 261202-eq0, passes the extended structural gate (at most 340 words; title, badges and everything from `## Quick start` byte-identical) and every lint, and the last reader-test round, run on the final committed text after the last independent read, passes the prose verdict, within six rounds"
    - "The last independent fresh-agent read of the final lead, read-only with repository access, reports no false and no misleading claim"
    - "The SUMMARY of 261202-eq0 records its round 4 and points its open item to this task's SUMMARY"
  artifacts:
    - path: "scripts/adr/reader-test.sh"
      provides: "A verdict that compares Markdown links by their text; the reader persona, changed only by the calibration rule"
      contains: "(?<t>"
    - path: "scripts/adr/test-reader-test.sh"
      provides: "The case proving that a reference quoted across a Markdown link counts"
      contains: "example.org"
    - path: "README.md"
      provides: "The lead that passes the corrected reader test and the independent read"
      contains: "Dynamic Consistency Boundaries (DCB)"
    - path: ".planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md"
      provides: "Diagnosis, instrument changes with justification, negative controls, every round, independent reads, final text"
      contains: "## Diagnosis"
  key_links:
    - from: ".planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md"
      to: "scripts/adr/reader-test.sh"
      via: "the harness copy of the script reads the points-9061 block and the control blocks of this plan"
      pattern: "points-9061"
    - from: "README.md"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
      via: "the lead's claim that this project runs a refused command again, a bounded number of times"
      pattern: "fixed number of times"
    - from: "scripts/adr/reader-test.sh"
      to: "scripts/adr/test-reader-test.sh"
      via: "the CI step Run shell tests runs every tracked scripts/*/test-*.sh against the real script"
      pattern: "reader-test.sh"
---

<objective>
Finish quick task 261202-eq0 properly: make the README lead pass a reader test that measures soundly. The author's
standard of 2026-12-02 applies: the whole job at full quality, no shipping with a failed gate, no deferral to a todo.

1. Diagnose from the raw outputs of rounds 1 to 4 of 261202-eq0 why the With DCB point and the counted terms fail
   (text, reference point, persona, judge or verdict logic), with quotes, in the SUMMARY.
2. Fix the instrument where the evidence shows it is wrong, without weakening it: the reference points (fixed in this
   plan), the verdict's handling of Markdown links (shared script, test first), and the reader persona only by a
   calibration rule fixed in this plan. Every change is justified, and the final instrument must still fail two
   deliberately bad leads.
3. Revise the lead until the corrected test passes, keeping every accuracy fix of 261202-eq0.
4. Finish with an independent fresh-agent read of the final lead that checks its claims against the code, fix what it
   finds, and rerun the test on the final text.
5. Record everything in this task's SUMMARY and complete the SUMMARY of 261202-eq0.

Purpose: README.md is the first prose every visitor reads, and 261202-eq0 ended with a failed reader test recorded as
an open item. The test itself carries suspected flaws, so a pass must come from a better text measured by a sounder
instrument, never from a looser one.

Output: a revised README lead, a link-aware verdict in `scripts/adr/reader-test.sh` with its test, possibly one persona
sentence in the same script, and the evidence in the SUMMARY.

Scope, fixed: the title line, the three badge lines and every line from `## Quick start` to the end of README.md stay
byte-identical. README.md, `scripts/adr/**` and the Vale vocabulary are not governed (checked at planning time with
`first_governed_glob` of `scripts/governance/governed-paths.sh`; `scripts/governance/check-pr.sh` matched as the
positive control), so no ADR-0015 prompt is expected; edit every repository file with the file tools all the same. No
ADR, event-model page, `.claude/`, `.github/` or `.planning/PROJECT.md` file changes. Never push and never touch
GitHub. No `docker image prune`, no stopping a Gradle daemon the executor did not start, no background command left
running. Every `claude` call of the reader-test harness uses `--model sonnet`, as before.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@README.md
@scripts/adr/reader-test.sh

Read only the parts named, each once:

- `.planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-PLAN.md`: the sections
  Planning-time facts, Fact sources, Harness and Points, and the verify command of Task 1.
- `.planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md` (whole).
- `scripts/adr/test-reader-test.sh` lines 1 to 20 and 84 to 275 (fixture, helpers, cases 1 to 6), Task 1 only.
- `.claude/skills/verify-touched-modules/SKILL.md`, sections 2 and 4.
- `.claude/skills/dynamic-consistency-boundaries/SKILL.md` lines 19 to 54 (DCB in one paragraph, source, decide,
  append).
- The raw outputs of 261202-eq0 under `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-eq0-reader-test/out/`
  (`9061-r1` to `9061-r4`): read them through `jq` field extracts, never whole stdout files.
</context>

## Planning-time facts

Established at HEAD f378e56 (branch `gsd/phase-4-readme-lead`), the commit this plan was written on. The main checkout
switched to another branch during planning; the README and vocabulary baselines below were re-measured on
`git show gsd/phase-4-readme-lead:<path>` (Vale on a scratch copy with the branch's vocabulary), and every other input
(scripts, skills, governance, CI, backend, the event-model and ADR pages) is identical on both branches:

- The lead is README.md lines 7, 9 and 11 (three paragraphs, 340 words by `wc -w`, exactly the cap). `head -n 6` and the
  region from `## Quick start` keep the fedc2c2 checksums of 261202-eq0 (`cb07b953...` and `bbb4f12e...`). The
  structural part of the eq0 Task 1 gate, Vale and typos pass on it; the accuracy guard of the verify commands below
  counts 0 at HEAD and 2 on the 911a47d text, and the retry check passes at HEAD.
- Round 4 of 261202-eq0 read exactly the lead now in the tree (`cmp` with `9061-r4.lead.md`). Its verdict: clear 3,
  scenario 3, with aggregates 3, with DCB 1; counted terms `boundary`, `dynamic consistency boundaries`, `dynamic
  consistency boundaries (dcb)`, `sequence number`; `reported_but_not_in_the_text`: `sara pellegrini's series killing
  the aggregate`.
- The prompt files of round 4 (`reader-system.txt`, `judge-system.txt`, `judge-task.txt`, `judge-schema.txt`) equal
  the heredocs of `scripts/adr/reader-test.sh` byte for byte. The reader never sees the points, so the reader answers
  of rounds 1 to 4 are samples of the current persona on those texts whatever the points say.
- The six ADR subsections that passed the reader test in Phase 3 (ADR-0020 to 0024 and 0026) contain no `DCB`, no
  `boundar` and no `Dynamic Consistency`, and no Markdown link: the persona has never been shown to accept an in-text
  explanation of a DCB term, and the verdict has never met a link. The README lead must name and explain DCB (the eq0
  content gate requires `Dynamic Consistency Boundaries (DCB)`).
- `scripts/adr/reader-test.sh` is run by `docs/templates/adr.md` (the ADR gate) and tested by
  `scripts/adr/test-reader-test.sh`, which CI runs in the lint job step "Run shell tests"
  (`git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' | xargs -0 -r -n1 bash`). No other consumer exists.
  `editorconfig-checker` disables MaxLineLength, and the script has two lines over 120 columns at HEAD (97 and 115,
  the JSON schemas).
- The pattern-based harness derivation of the Harness section, applied to the script at HEAD, yields a file
  byte-identical to the 261202-eq0 harness copy (`diff` prints `152c152` and four lines in total).
- The planned link-aware `norm` line (Prepared instrument changes) was dry-run on the saved answers of rounds 1 to 4:
  round 4 then counts the outside reference `sara pellegrini's series killing the aggregate` (all three readers quoted
  it; the current `norm` cannot match a quote across `[...](...)`), and rounds 1 to 3 keep it as a one-reader report.
- The conflict retry is this project's own: `ConflictRetry.kt` (backend/command-service, `retry` package) turns a
  conflict that outlasts the bound into `CommandOverloadedException`; `ConflictRetryProperties.kt` sets
  `DEFAULT_MAX_RETRIES = 25`. The races on a real event store are in `docs/event-model/subscribe-student.md` (forty
  students for ten seats; one student racing for four courses) and `docs/event-model/create-course.md` line 95.
- `claude --version` printed `2.1.333 (Claude Code)`; it accepts `--tools`, `--allowedTools`, `--safe-mode`,
  `--no-session-persistence`, `--model`, `--json-schema` and `--output-format`. `estimate-calibration` returned factor
  1 with 0 samples (confidence low).
- Worktree shell rule: the sandbox refuses compound commands that mix git with loops, `&&` chains, redirects or `cd`.
  Run each git command on its own; the verify commands use git only inside one `$(...)` at the start of a chain, the
  shape that passed in 261202-eq0, and the harness scripts contain no git.

## Planning-time observations (leads for the diagnosis, to be confirmed with quotes)

Read from the raw answers at planning time; the executor confirms or refutes each with quotes in the SUMMARY.

- The DCB name was counted in every round, by readers 2 and 3 in rounds 1 and 2, readers 1 and 3 in round 3 and all
  three in round 4, across four different in-place explanations, including the word-by-word one of round 3 ("That set
  is a boundary within which the command's rules stay consistent, and it is dynamic because every command draws its
  own; hence the name Dynamic Consistency Boundaries (DCB)."). The persona says "You have never read about Dynamic
  Consistency Boundaries (DCB) and you do not know its vocabulary" and never that the text can teach a term, while the
  reader task counts only a term "that the text uses without saying what it means where it appears" and the ADR
  template requires every DCB term to be "avoided or explained in plain words where it appears". Suspected cause:
  persona.
- `boundary` was counted in rounds 1 and 4, whose texts say "each command draws its own boundary around the events it
  reads" (the word inside its own definition), and not in rounds 2 and 3, whose texts define the set of events first.
  Suspected cause: text.
- `sequence number` was counted only in round 4, the only text that says it (35e33e5); rounds 1 to 3 said "version
  number", the persona's own words ("collide on its version number"). Suspected cause: text.
- Every With DCB miss (round 2 judge 3, round 3 judges 2 and 3, round 4 judges 1 and 3) quotes the second With DCB
  point, which demands the name's meaning ("which is what 'Dynamic Consistency Boundaries' means"), although the
  reader task's `with_dcb` field asks only what the design does and why the outcome differs. Round 3 reader 3 wrote
  "the guarded set of events covers both the course and the student and is drawn per command" and was judged to miss
  it. Both With DCB points also carry the inaccuracy the independent read removed from the text ("none of those events
  has changed", "no other command may change"), and the With aggregates point says "a student who subscribes to two
  courses at once", which does not exceed the limit unless the student already holds two. Suspected cause: reference
  points.
- All three round-4 readers listed "Sara Pellegrini's series \"Killing the Aggregate\"" as an outside reference; the
  verdict filed it under `reported_but_not_in_the_text`, because `norm` keeps the link syntax. Suspected cause: verdict
  logic (a silent leniency) plus text ("see" reads as a pointer).

## Points

The judges' checklist for the README lead, written at planning time and fixed by the committed plan; the executor never
edits it (T-idv-01). It replaces the eq0 block: every statement is accurate to the code and the DCB skill, the With
aggregates case is the one the text tells, and the name's meaning is measured where the reader is asked about it (the
`unexplained_terms` field), not through a `with_dcb` retelling that does not ask for it.

```text
<!-- points-9061:begin -->
Scenario
- Two students try to take the last free seat of a course at the same moment: one must get it and the other must be
  told that the course is full, and no student may hold more than three courses.

With aggregates
- In the usual Axon Framework 4 design the course and each student are separate aggregates. Both subscriptions change
  the course aggregate and collide on its version, so the last seat is safe.
- The three-course limit lives in the student aggregate, which a subscription does not change, so a student who already
  holds two courses and subscribes to two more at once can end up with four until a saga notices and undoes one.

With DCB
- A subscription reads only the past events of its course and its student, decides, and saves its new event only if no
  new event about that course or student has been stored since it read them; otherwise the event store refuses the save
  and the command runs again, so the second student finds the course full and both rules hold.
- Each command guards its own set of events, chosen for that one decision (here the events of its course and of its
  student together) instead of the events of one fixed aggregate, which is why a single save protects both rules.
<!-- points-9061:end -->
```

## Negative controls

Fixed at planning time. N1 is the lead paragraph of README.md at fedc2c2, verbatim (the one-paragraph lead before
261202-eq0). N2 is the current lead (C0) with its second paragraph replaced by the paragraph below: the same mechanism,
the DCB name used as a label and never explained. `make-controls.sh` builds both from these blocks.

```text
<!-- control-n1:begin -->
A reference implementation of the classic "students subscribe to courses" domain built on Axon Framework 5 using Dynamic Consistency Boundaries (DCB) instead of aggregates, inspired by the article "Killing the Aggregate". It is a learning example engineered to production-grade standards: architecture, code, tests, documentation, CI/CD and observability. It is aimed at developers moving from Axon 4 aggregates to DCB.
<!-- control-n1:end -->
```

```text
<!-- control-n2:begin -->
Axon Framework 5 supports Dynamic Consistency Boundaries (DCB), and this project uses DCB instead of aggregates. A subscription reads only the past events of its course and student, decides, and saves its new event only if nothing new about that course or student has been stored since it read them. The event store checks that as part of the save and refuses the save otherwise; this project runs the command again, up to a fixed number of times, so the second student finds the course full and both rules hold.
<!-- control-n2:end -->
```

## Prepared instrument changes

**I2, the link-aware verdict (always applied, Task 1).** Line 121 of `scripts/adr/reader-test.sh` (the `def norm:` line
of `verdict.jq`) becomes the line below, one line of 149 columns, so that `[text](url)` compares as `text` in the
section and in every quote. Dry-run at planning time on the saved answers of rounds 1 to 4 (Planning-time facts).

```jq
def norm: ascii_downcase | gsub("\\[(?<t>[^\\]]*)\\]\\([^)]*\\)"; "\(.t)") | gsub("[`*_\"]"; "") | gsub("\\s+"; " ") | sub("^ "; "") | sub(" $"; "");
```

The comments that describe the comparison change with it: the header sentence "(letter case, spacing and Markdown
emphasis aside)" in `scripts/adr/reader-test.sh` and in `scripts/adr/test-reader-test.sh`, and the comment above
`verdict.jq` ("lower case, no Markdown emphasis, backticks or straight double quotes, single spaces"), each gaining the
Markdown link reduced to its text.

**I3, the candidate persona P1 (applied only by the calibration rule, Task 1).** Lines 63 to 66 of
`scripts/adr/reader-test.sh` (the second paragraph of `reader-system.txt`) become the five lines below: the original
sentences unchanged, plus one sentence that states, from the reader's side, the rule of the reader task and of the ADR
template. Every line is at most 117 columns.

```text
You have never read about Dynamic Consistency Boundaries (DCB) and you do not know its vocabulary, for example: tag,
criteria or criterion, consistency marker, knowledge marker, append condition, conditional append, sourcing or to
source events, consistency boundary, decision model. You can learn such a term only from the text: when the text says
in plain words what it means, you understand it as the text explains it, and a term the text never explains stays
unknown to you. You know nothing about the project the text comes from beyond what the text itself says.
```

If P1 is adopted, the header comment's description of the reader (lines 5 and 6, "a developer who knows Axon Framework
4 aggregates and has not met DCB terms") gains the clause that the reader understands a DCB term only where the text
explains it in plain words, rewrapped at 120 columns.

## Harness

Every harness file lives in `H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test` (outside the
checkout, next to the 261202-eq0 harness; absent at planning time). Every script runs from the checkout root through
`mise x -- bash <script>`, which puts jq on PATH, and contains no git. A label that already ran is refused, so no
result is ever overwritten.

- `$H/reader-test-<v>.sh` for v in `p0`, `p1` and `final`: the shared script with only its extraction line replaced,
  produced by `awk '/^awk / && /Coming from aggregates/ && !d { print "cp \"$adr\" \"$out/text-$n.md\""; d = 1; next } { print }' scripts/adr/reader-test.sh`
  redirected to the file. `p0` is derived after the I2 commit and before any persona edit, `p1` after the persona edit,
  `final` from the script as committed at the end of Task 1.
- `$H/prose-verdict.jq`: the output of `grep -m1 '^def norm:' scripts/adr/reader-test.sh` (taken after the I2 commit),
  followed by the eq0 program unchanged: it keeps a counted item only when the prose (the section without its badge
  lines) contains it, lists the rest under `set_aside_badge_only`, and applies the script's pass rule.

```jq
($p | norm) as $t
| def kept: [.[] | select(. as $x | $t | contains($x))];
{
    unexplained_terms: (.unexplained_terms | kept),
    outside_references: (.outside_references | kept),
    set_aside_badge_only: ([(.unexplained_terms + .outside_references)[] | select(. as $x | $t | contains($x) | not)]),
    clear_runs, scenario_conveyed_runs, with_aggregates_conveyed_runs, with_dcb_conveyed_runs
  }
| .pass = ((.unexplained_terms | length) == 0 and (.outside_references | length) == 0 and .clear_runs >= 2
    and .scenario_conveyed_runs >= 2 and .with_aggregates_conveyed_runs >= 2 and .with_dcb_conveyed_runs >= 2)
```

- `$H/run-round.sh`:

```bash
#!/usr/bin/env bash
# One reader-test run of quick task 261202-idv, from the checkout root:
#   run-round.sh <instrument> <label> [<section file>]
# <instrument> (p0, p1 or final) selects $H/reader-test-<instrument>.sh. Without a section file the run reads the README
# lead in the tree: the title, the badges and the lead, as the audit extracted it. A label that already ran is refused,
# except one that ended with exit status 2, which is archived once under <label>.attempt1 and run again.
set -u
inst=$1 label=$2 src=${3:-}
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test
plan=.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md
o="$H/out/$label"
if [ -e "$o.exit.txt" ] && [ "$(cat "$o.exit.txt")" = 2 ] && [ ! -e "$o.attempt1" ]; then
  mkdir "$o.attempt1"
  mv "$o" "$o".*.txt "$o".*.md "$o.attempt1/"
fi
if [ -e "$o" ] || [ -e "$o.exit.txt" ]; then
  printf 'run %s already exists: %s\n' "$label" "$o" >&2
  exit 3
fi
mkdir -p "$H/sections" "$H/out"
s="$H/sections/9061-$label.md"
if [ -z "$src" ]; then
  awk '/^# /{s=1} s && /^## /{exit} s' README.md >"$s"
else
  cp "$src" "$s"
fi
cp "$s" "$o.lead.md"
grep -v '^\[!\[' "$o.lead.md" >"$o.prose.md"
bash "$H/reader-test-$inst.sh" "$s" "$plan" "$o" >"$o.stdout.txt" 2>"$o.stderr.txt"
rc=$?
printf '%s\n' "$rc" >"$o.exit.txt"
if [ "$rc" -le 1 ]; then
  jq --rawfile p "$o.prose.md" -f "$H/prose-verdict.jq" "$o/verdict-9061.json" >"$o/prose-verdict-9061.json"
  jq -c . "$o/prose-verdict-9061.json"
fi
exit "$rc"
```

- `$H/make-controls.sh`:

```bash
#!/usr/bin/env bash
# Builds the calibration texts C0 (the lead in the tree), N1 and N2 of quick task 261202-idv under $H/controls, from the
# checkout root, before any change to README.md.
set -eu
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test
plan=.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md
block() { awk -v b="$1" '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$plan"; }
mkdir -p "$H/controls"
awk '/^# /{s=1} s && /^## /{exit} s' README.md >"$H/controls/c0.md"
block control-n1 >"$H/controls/n1-paragraph.txt"
block control-n2 >"$H/controls/n2-paragraph.txt"
test "$(wc -l <"$H/controls/n1-paragraph.txt" | tr -d ' ')" = 1
test "$(wc -l <"$H/controls/n2-paragraph.txt" | tr -d ' ')" = 1
{
  head -n 6 "$H/controls/c0.md"
  cat "$H/controls/n1-paragraph.txt"
  printf '\n'
} >"$H/controls/n1.md"
awk 'NR == FNR { p = $0; next } FNR == 9 { print p; next } { print }' "$H/controls/n2-paragraph.txt" \
  "$H/controls/c0.md" >"$H/controls/n2.md"
```

- `$H/rejudge.sh`: the judge step alone, on the three saved round-4 retellings, against the points of this plan, with
  the judge instructions, schema and flags of the shared script (the judge prompt is built exactly as the script builds
  it).

```bash
#!/usr/bin/env bash
# Re-judges the three retellings of round 4 of quick task 261202-eq0 against the points of this plan, with the judge
# instructions, schema and agent flags of scripts/adr/reader-test.sh, from the checkout root.
set -u
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test
r4=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-eq0-reader-test/out/9061-r4
plan=.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md
o="$H/out/rejudge-r4"
if [ -e "$o" ]; then
  printf 'rejudge already ran: %s\n' "$o" >&2
  exit 3
fi
mkdir -p "$o"
cp "$r4/judge-system.txt" "$r4/judge-task.txt" "$r4/judge-schema.txt" "$o/"
awk -v b=points-9061 '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$plan" \
  >"$o/points-9061.txt"
for i in 1 2 3; do
  {
    cat "$o/judge-task.txt"
    printf '\nPOINTS\n'
    cat "$o/points-9061.txt"
    printf '\nRETELLING\n'
    cat "$r4/retelling-9061-$i.json"
  } >"$o/judge-prompt-9061-$i.txt"
  ok=0
  for attempt in 1 2; do
    (cd "$o" && claude -p --safe-mode --tools "" --no-session-persistence --model sonnet --output-format json \
      --system-prompt "$(cat judge-system.txt)" --json-schema "$(cat judge-schema.txt)" \
      "$(cat "judge-prompt-9061-$i.txt")" </dev/null) >"$o/judge-9061-$i.json" || true
    if jq -e '.structured_output | (.scenario_conveyed | type) == "boolean" and (.with_aggregates_conveyed | type) == "boolean" and (.with_dcb_conveyed | type) == "boolean" and (.missed_points | type) == "array"' "$o/judge-9061-$i.json" >/dev/null 2>&1; then
      ok=1
      break
    fi
    printf 'no structured judge answer for retelling %s (attempt %s of 2)\n' "$i" "$attempt" >&2
  done
  [ "$ok" = 1 ] || exit 2
  jq '.structured_output' "$o/judge-9061-$i.json" >"$o/judgement-9061-$i.json"
done
jq -s -c 'map({scenario: .scenario_conveyed, aggregates: .with_aggregates_conveyed, dcb: .with_dcb_conveyed, missed: .missed_points})' \
  "$o"/judgement-9061-[123].json
```

- `$H/independent-read.sh <k>`: one independent claims check of the lead in the tree, by a fresh print-mode agent with
  read-only tools (Read, Grep, Glob), safe mode, no session persistence, run from the checkout root so it can read the
  repository. It gets only the lead paragraphs and the fixed prompt below. Model `opus`, a planner's choice: this is a
  claims check against code, not a reader-test call, and the stronger model reads code more reliably.

```bash
#!/usr/bin/env bash
# One independent claims check of the README lead for quick task 261202-idv. Usage: independent-read.sh <k>, from the
# checkout root.
set -u
k=$1
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test
o="$H/indep/read-$k"
if [ -e "$o.json" ]; then
  printf 'read %s already exists: %s\n' "$k" "$o.json" >&2
  exit 3
fi
mkdir -p "$H/indep"
awk 'NR > 6 && /^## /{exit} NR > 6' README.md >"$o.text.md"
cat >"$o.schema.json" <<'EOF'
{"type":"object","additionalProperties":false,"required":["claims"],"properties":{"claims":{"type":"array","items":{"type":"object","additionalProperties":false,"required":["claim","verdict","evidence","fix"],"properties":{"claim":{"type":"string"},"verdict":{"type":"string","enum":["accurate","misleading","false","unverifiable"]},"evidence":{"type":"string"},"fix":{"type":"string"}}}}}}
EOF
cat >"$o.prompt.txt" <<'EOF'
The text between BEGIN TEXT and END TEXT is the opening of README.md of the repository in your working directory,
written for developers who know Axon Framework 4 aggregates. You have read-only access to the repository. Check the
text for accuracy, not for style.

Split the text into its factual claims: about this project's code, rules, tests and CI, about Axon Framework 4 and
Axon Framework 5, about the event store, and about the linked article. Check each claim against the tracked files of
the repository: the code and tests under backend/, the workflows under .github/workflows/ and the documents under
docs/. Do not read anything under .planning/ or .claude/: they hold drafts of this text and the reasoning behind them.

Give each claim one verdict: accurate; misleading when it is literally defensible but a developer who knows Axon
Framework 4 would take away something the code does not do; false when the repository contradicts it; unverifiable
when the repository cannot settle it (for example a claim about Axon Framework 4 itself or about the article), and then
say what you know about it. Give the evidence as file paths with line numbers. For a misleading or false claim give the
smallest change of wording that makes it accurate; otherwise leave fix empty.
EOF
{
  cat "$o.prompt.txt"
  printf '\nBEGIN TEXT\n'
  cat "$o.text.md"
  printf 'END TEXT\n'
} >"$o.full-prompt.txt"
for attempt in 1 2; do
  claude -p --safe-mode --tools "Read,Grep,Glob" --allowedTools "Read,Grep,Glob" --no-session-persistence \
    --model opus --output-format json --json-schema "$(cat "$o.schema.json")" "$(cat "$o.full-prompt.txt")" \
    </dev/null >"$o.json" || true
  if jq -e '.structured_output.claims | type == "array" and length > 0 and all(.[]; (.verdict | type) == "string")' "$o.json" >/dev/null 2>&1; then
    jq -c '.structured_output.claims[] | {verdict, claim}' "$o.json"
    exit 0
  fi
  printf 'no structured answer in %s (attempt %s of 2)\n' "$o.json" "$attempt" >&2
done
exit 2
```

## Fact sources

The rows of the eq0 Fact sources table stand (rules, capacity, the three-course limit, the aggregate consequence, the
article, the CI checks). Added for this task:

| Claim | Source |
| --- | --- |
| The save is refused when a new event matching the command's criteria was stored after the read | `.claude/skills/dynamic-consistency-boundaries/SKILL.md` lines 44 to 50 |
| The retry is this project's own and bounded (25 retries by default, then `CommandOverloaded`) | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt` (the `onErrorContinue` branch), `ConflictRetryProperties.kt` (`DEFAULT_MAX_RETRIES`), `docs/event-model/subscribe-student.md` ("An exhausted retry is a typed overload") |
| A student who already holds two courses and subscribes to two more at once ends with four under aggregates | `docs/adr/0024-bounded-conflict-retry-and-typed-overload.md`, `### Coming from aggregates`, second paragraph |
| In Axon Framework 4 two commands on one aggregate collide on its version, the sequence number of its last event | Axon Framework 4 reference guide (docs.axoniq.io, aggregate version and the event store's sequence numbers), checked by the executor through Context7 or WebFetch before the text names either word |
| Each concurrency rule is tested with concurrent commands against a real event store | `docs/event-model/subscribe-student.md` (forty students for ten seats; one student racing for four courses), `docs/event-model/create-course.md` line 95 |

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: End-to-end "sound instrument": diagnosis, link-aware verdict, corrected points, persona calibration and both negative controls on the current lead</name>
  <files>scripts/adr/reader-test.sh, scripts/adr/test-reader-test.sh, .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md</files>
  <read_first>scripts/adr/reader-test.sh (whole); scripts/adr/test-reader-test.sh lines 1 to 20 and 84 to 275; this plan's sections Planning-time facts, Planning-time observations, Points, Negative controls, Prepared instrument changes and Harness; the raw answers of rounds 1 to 4 of 261202-eq0 through jq extracts</read_first>
  <precondition>`git ls-files --error-unmatch .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md` succeeds, `git diff --quiet f378e56 HEAD -- README.md scripts` succeeds, `claude --version` prints a version, and `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-eq0-reader-test/out/9061-r4/answers-9061.json` is readable; each a plain command of its own.</precondition>
  <behavior>
    - New case of scripts/adr/test-reader-test.sh, on a fixture ADR of its own (file name starting 0099) whose subsection says "see [the course guide](https://example.org/guide)": readers 1 and 2 both report the outside reference "see the course guide"; the script exits 1 and the verdict has `.outside_references == ["see the course guide"]`.
    - Before the `norm` change the same case fails (the script exits 0 and files the quote under `reported_but_not_in_the_text`): red first, recorded.
    - Every existing case of the suite still passes.
  </behavior>
  <reversibility rating="reversible">Two script files change in committed, revertible commits; the harness lives outside the checkout.</reversibility>
  <action>
1. Harness directory. If `$H` (Harness section) exists, move it to `$H.attempt-<n>` with the next free n and record
   why; then create it. Probe `claude -p --safe-mode --tools "" --no-session-persistence --model sonnet "Reply with the
   single word OK."` and record `claude --version`. A failed probe stops the task: record the reason and report.
2. Diagnosis, offline and first. From the raw answers of rounds 1 to 4 of 261202-eq0, extract per round and per agent
   the `unexplained_terms`, `outside_references`, `clear_after_one_reading` and `with_dcb` of each retelling and the
   `with_dcb_conveyed` and `missed_points` of each judgement, plus each verdict. Confirm or refute every item of
   Planning-time observations with quotes, look for anything else the answers show, and assign each failing item to
   text, reference point, persona, judge or verdict logic. Write this as `## Diagnosis` of this task's SUMMARY (a table
   per item: rounds, readers or judges, quotes, cause, evidence for the cause). If the evidence refutes the Points of
   this plan or shows an instrument flaw that neither I2 nor I3 covers, record it and stop the task with a report:
   the executor never edits the Points and never improvises an instrument change (T-idv-01).
3. I2, test first (behavior above). Add the case to scripts/adr/test-reader-test.sh with the file tools, in the
   suite's style (its own fixture directory under `$TMP`, `new_case`, `all_good`, `reader`, `run_test`, `expect`), and
   run `mise x -- bash scripts/adr/test-reader-test.sh`: the new case must fail and every other case pass; record the
   failing lines. Then replace the `def norm:` line of `verdict.jq` with the line of Prepared instrument changes and
   update the three comments named there. Run the suite again (all cases pass), then
   `mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh`, typos on both files,
   `mise x -- editorconfig-checker` and `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`
   (spotlessApply on a format failure). Rerun the verdict of each saved round (`answers-9061.json` and
   `text-9061.md` of rounds 1 to 4) with the new `verdict.jq` (the script's heredoc, saved to `$H/verdict-new.jq`)
   and record what changes, as the offline evidence of I2. Commit both scripts with the message
   `fix(quick-261202-idv): compare a Markdown link by its text in the reader-test verdict`, and a body that gives the
   round-4 evidence. Each git command on its own.
4. Harness. Run `git diff --quiet -- scripts/adr/reader-test.sh` (the tree equals the I2 commit), save the committed
   script as `$H/reader-test-orig.sh`, and create `$H/reader-test-p0.sh`, `$H/prose-verdict.jq`, `$H/run-round.sh`,
   `$H/make-controls.sh`, `$H/rejudge.sh` and `$H/independent-read.sh` exactly as the Harness section gives them
   (Write tool for the multi-line files). Check that `diff scripts/adr/reader-test.sh "$H/reader-test-p0.sh"` prints
   one `NNNcNNN` hunk and four lines. Run `mise x -- bash "$H/make-controls.sh"` before any README change.
5. Corrected points on the old retellings: `mise x -- bash "$H/rejudge.sh"` (judge calls only). Record the three
   judgements beside the round-4 originals: this isolates the effect of the Points on the same retellings.
6. Calibration under the current persona, in this order: `run-round.sh p0 cal-p0-c0 "$H/controls/c0.md"`, then
   `cal-p0-n1` with `n1.md` and `cal-p0-n2` with `n2.md`. Run each in one foreground Bash call with the tool timeout at
   600000 ms; when a run outlasts it, wait as section 4 of the verify-touched-modules skill says, never with a
   self-matching `pgrep` loop. Exit status 1 is a result and never retried; exit status 2 is retried once by rerunning
   the same label (the script archives the attempt); a second exit status 2 stops the task with a report.
7. Persona decision (I3), by this rule only. The DCB name counts in a run when its prose verdict's `unexplained_terms`
   holds an entry matching `dynamic consistency boundar` or equal to `dcb`.
   - If `cal-p0-c0` does not count the name, the persona hypothesis is refuted on fresh evidence: write `keep-p0` to
     `$H/decision.txt` and skip the rest of this step.
   - Otherwise apply P1 of Prepared instrument changes to scripts/adr/reader-test.sh with the Edit tool (persona lines
     and the header clause only), derive `$H/reader-test-p1.sh` the same way, and run `cal-p1-c0`, `cal-p1-n1` and
     `cal-p1-n2` with p1. P1 is adopted only when all three hold: `cal-p1-n2` fails and counts the name (the reader is
     still ignorant of DCB and is not told it by the persona); `cal-p1-n1` fails; `cal-p1-c0` does not count the name
     while `cal-p0-c0` did (the same text, the same model, only the persona differs). Otherwise restore the script
     from `$H/reader-test-orig.sh`, confirm with `git diff --quiet -- scripts/adr/reader-test.sh`, and write
     `keep-p0`.
   - When P1 is adopted, keep the ADR behaviour intact: run the edited script itself (not the harness) on ADR-0024 with
     points file `.planning/phases/03-command-walking-skeleton/03-31-PLAN.md` and output `$H/out/adr-0024`, and on
     ADR-0026 with `.planning/phases/03-command-walking-skeleton/03-32-PLAN.md` and output `$H/out/adr-0026`, each as
     `mise x -- bash scripts/adr/reader-test.sh <ADR> <points file> <output>`. Both passed under the old persona in
     Phase 3 and contain no DCB term. A failed ADR run is repeated once under P1 (`adr-00NN-rerun`) and once under
     `$H/reader-test-orig.sh` (`adr-00NN-orig`); the rerun under P1 must pass, otherwise restore the script and write
     `keep-p0`. With both ADRs passing, run the suite, shellcheck, typos, editorconfig-checker and
     `./gradlew checkUpstreamRecords spotlessCheck` again, write `adopt-p1`, and commit the script with the message
     `fix(quick-261202-idv): let the reader-test persona understand a DCB term the text explains`, its body naming the
     calibration results.
8. Final instrument. Derive `$H/reader-test-final.sh` from the script as now committed; it must be byte-identical
   (`cmp`) to the harness of the decision (`p1` for adopt-p1, `p0` for keep-p0), so the calibration runs of that
   persona are runs of the final instrument. Its N1 and N2 runs must fail and N2 must count the name; if they do not,
   the instrument cannot detect an unexplained DCB name: stop the task with a report.
9. Write `## Instrument changes` and `## Negative controls` of the SUMMARY: for each of I1 (the Points: old and new
   text, the rejudge evidence, why it measures better), I2 (red and green output, the offline re-verdicts, why it
   measures better) and I3 (the six calibration verdicts, the rule's outcome, the ADR runs, or why it was not applied),
   and the N1 and N2 verdicts under the final instrument. Calibration and ADR runs are not reader-test rounds of the
   lead and are never cited as its pass.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test; d=$(cat "$H/decision.txt") && v=${d#*-} && { test "$d" = adopt-p1 || test "$d" = keep-p0; } && test "$(ls "$H"/out/rejudge-r4/judgement-9061-[123].json | wc -l | tr -d ' ')" = 3 && mise x -- jq -e 'has("pass")' "$H/out/cal-p0-c0/prose-verdict-9061.json" && mise x -- jq -e '.pass == false' "$H/out/cal-$v-n1/prose-verdict-9061.json" && mise x -- jq -e '.pass == false and any(.unexplained_terms[]; test("dynamic consistency boundar|^dcb$"))' "$H/out/cal-$v-n2/prose-verdict-9061.json" && cmp -s "$H/reader-test-final.sh" "$H/reader-test-$v.sh" && diff scripts/adr/reader-test.sh "$H/reader-test-final.sh" | head -n 1 | grep -qE '^[0-9]+c[0-9]+$' && test "$(diff scripts/adr/reader-test.sh "$H/reader-test-final.sh" | wc -l | tr -d ' ')" = 4 && test "$(head -n 1 "$H/prose-verdict.jq")" = "$(grep -m1 '^def norm:' scripts/adr/reader-test.sh)" && test "$(diff "$H/controls/c0.md" "$H/controls/n2.md" | head -n 1)" = 9c9 && grep -q '^## Diagnosis' .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md && grep -q '^## Negative controls' .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md  # decision recorded [HEAD=error:1 EXPECT==present]; rejudge judgements [HEAD=error:2 EXPECT==3]; N1 fails under the decided instrument [HEAD=error:2 EXPECT==present GUARD MUTATION: a loosened instrument that passes the fedc2c2 lead turns it red]; N2 fails with the DCB name counted [HEAD=error:2 EXPECT==present GUARD MUTATION: a persona that stops counting an unexplained name turns it red]; final harness equals the decided candidate and differs from the committed script in one line [HEAD=error:2 EXPECT==present]; prose-verdict norm equals the script's [HEAD=error:1 EXPECT==present]; N2 differs from C0 only in line 9 [HEAD=error:2 EXPECT==present]; SUMMARY sections [HEAD=error:2 EXPECT==present]</automated>
    <automated>mise x -- bash scripts/adr/test-reader-test.sh && mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh && test "$(grep -cF '(?<t>' scripts/adr/reader-test.sh)" = 1 && test "$(grep -cF 'example.org' scripts/adr/test-reader-test.sh)" -ge 1 && test "$(awk 'length($0) > 120' scripts/adr/reader-test.sh | wc -l | tr -d ' ')" = 3 && mise x -- typos --isolated --config _typos.toml --force-exclude scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh && mise x -- editorconfig-checker && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain  # suite passes including the new link case [HEAD=present EXPECT==present GUARD MUTATION: removing the link case or breaking an old case turns it red]; link-aware norm in the script [HEAD=0 EXPECT==1]; link fixture in the suite [HEAD=0 EXPECT>=1]; lines over 120 columns, the two schemas plus the norm line, none from the persona [HEAD=2 EXPECT==3 GUARD MUTATION: an unwrapped persona sentence turns it red]; shellcheck, typos, editorconfig-checker, checkUpstreamRecords and spotlessCheck pass [HEAD=present EXPECT==present GUARD MUTATION: a shellcheck finding or an unformatted script turns it red]</automated>
    <automated>s=$(git diff --name-only f378e56 HEAD -- scripts) && d=$(cat /var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test/decision.txt) && test "$s" = "$(printf 'scripts/adr/reader-test.sh\nscripts/adr/test-reader-test.sh')" && { test "$d" = adopt-p1 || test "$(grep -cF 'you understand it as the text explains it' scripts/adr/reader-test.sh)" = 0; } && { test "$d" = keep-p0 || test "$(grep -cF 'you understand it as the text explains it' scripts/adr/reader-test.sh)" = 1; }  # scripts changed since the planning HEAD, exactly the two reader-test files [HEAD=0 EXPECT==2 GUARD MUTATION: touching another script turns it red]; P1 sentence present exactly when the decision is adopt-p1 [HEAD=0 EXPECT<=1 GUARD MUTATION: the sentence present under keep-p0 or missing under adopt-p1 turns it red]</automated>
    <automated>a=$(git show f378e56:scripts/adr/reader-test.sh) && STRIP='/^#/ { next } /^def norm:/ { next } /^cat >"\$out\/reader-system.txt" <</ { s = 1; next } s && /^EOF$/ { s = 0; next } !s' && test "$(printf '%s\n' "$a" | awk "$STRIP" | shasum -a 256)" = "$(awk "$STRIP" scripts/adr/reader-test.sh | shasum -a 256)"  # the script outside its comments, the norm line and the reader persona is byte-identical to f378e56: prompts other than the persona, schemas, isolation flags, retry and pass rule untouched [HEAD=present EXPECT==present GUARD MUTATION: a change to the judge prompt, a schema, a flag or the pass rule turns it red (a one-word change in the judge prompt changed the hash at planning time)]</automated>
  </verify>
  <done>The SUMMARY has the Diagnosis, Instrument changes and Negative controls sections. The verdict compares Markdown links by their text, proven red then green; the reader persona is either byte-identical or carries exactly the P1 sentence, adopted by the rule with both ADR runs passing; nothing else in the script changed. Under the final instrument N1 and N2 fail and N2 counts the DCB name. The script commits exist; the final harness equals the decided candidate.</done>
</task>

<task type="auto">
  <name>Task 2: Revise the README lead until a reader-test round of the final instrument passes (at most six rounds in Tasks 2 and 3 together)</name>
  <files>README.md</files>
  <read_first>README.md lines 1 to 13; the Diagnosis and Instrument changes sections of this task's SUMMARY; this plan's Points and Fact sources; the eq0 plan's Fact sources and the verify command of its Task 1</read_first>
  <reversibility rating="reversible">Text changes in committed, revertible commits.</reversibility>
  <action>
1. Revise the lead from the diagnosis before round 1, then measure. Every revision keeps these rules (the verify
   commands check the mechanical ones):
   - The accuracy fixes of 261202-eq0, worded as the text has them or more precisely, never less: the save is refused
     when a new matching event was stored after the read (an event is never described as altered); the retry is this
     project's own, bounded, not Axon behaviour; the concurrency tests carry no quantity word; the aggregate design is
     "the usual Axon Framework 4 design"; the over-limit case is a student who already holds two courses and subscribes
     to two more at once.
   - The structural rules of the eq0 Task 1 (scenario first in paragraph 1 with seat and aggregate and no DCB term; the
     name with its abbreviation first in paragraph 2 or later together with what the boundary consists of and why it is
     dynamic; the Axon 5 versus Axon 4 sentence; the article's argument in one sentence with its link and the author;
     the rules enforced today; production standards explained by checks run today; no later-phase feature; no list,
     table, heading or quote; two or three paragraphs; at most 340 words, which the current text already uses up, so
     every addition is paid for by a cut; no first person plural, no "will", no Latin abbreviation, British spelling,
     no serial comma); avoid the event-store product's name and a bare "consistency boundary" in the lead.
   - Every term is explained in plain words where it first appears, or avoided. Remedies the diagnosis supports: say
     "version" (the persona's own Axon 4 word) or explain "sequence number" in place, after checking the Axon Framework
     4 reference (Fact sources) and recording the source; introduce the set of events a command guards before the word
     boundary, never use the word inside its own definition; make the article unmistakably further reading whose point
     the sentence already states, so no reader has to open it to follow.
   - Every claim maps to a row of the Fact sources of this plan or of the eq0 plan, checked against its source; a new
     claim needs a source first. No new Vale vocabulary entry: rephrase instead.
2. Run the third verify command below (the README gate), commit with the message
   `docs(quick-261202-idv): revise the README lead from the reader-test diagnosis` (later revisions:
   `docs(quick-261202-idv): revise the README lead after reader-test round <k>`), each git command on its own.
3. Round k (k = 1, 2, ...): `mise x -- bash "$H/run-round.sh" final r<k>`, foreground, tool timeout 600000 ms, exit
   status handling as in Task 1 step 6. Read only the compact prose verdict and, after a failed round, the verdict file
   and the four reader fields named in Task 1 step 2. The prose verdict decides; record the verdict as computed beside
   it.
4. Passed: go to Task 3. Failed: revise within step 1, guided by the counted items, missed points and open questions of
   that round, rerun the gate, commit, and run the next round. The budget is six rounds for Tasks 2 and 3 together
   (labels r1 to r6). When r6 fails, or a round cannot run, stop: keep the commits, record the evidence in the SUMMARY
   and report the task as not passed. Never touch the Points, the controls, the harness or the script in this task.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test; last=$(ls -d "$H"/out/r[1-6] | tail -n 1) && mise x -- jq -e '.pass' "$last/prose-verdict-9061.json" && awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp -s - "$last.lead.md" && test "$(ls -d "$H"/out/r[0-9]* | grep -cE '/r[0-9]+$')" -le 6  # the last round passed the prose verdict [HEAD=error:2 EXPECT==present]; it read the lead now in the tree [HEAD=error:2 EXPECT==present GUARD MUTATION: a text change after the last round turns it red]; rounds used [HEAD=error:2 EXPECT<=6]</automated>
    <automated>d=$(git diff --name-only f378e56 HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxE 'README.md|scripts/adr/reader-test.sh|scripts/adr/test-reader-test.sh|')"  # files changed outside .planning since the planning HEAD that are not README.md or the two reader-test scripts [HEAD=0 EXPECT==0 GUARD MUTATION: touching an ADR, an event-model page, the vocabulary or a .claude file turns it red]</automated>
    <automated>r=README.md; v=config/vale/styles/config/vocabularies/Courses/accept.txt; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' "$r"); n=$(printf '%s\n' "$p" | wc -l | tr -d ' '); test "$(head -n 6 "$r" | shasum -a 256 | cut -c1-64)" = cb07b9532115da32812383dbbf5769d11d185ed44bfaf3b45d1ac901caa62eaf && test "$(sed -n '/^## Quick start$/,$p' "$r" | shasum -a 256 | cut -c1-64)" = bbb4f12e3347b1efa6160fc13897edf0376905fa815649669a29c0d8dbff5379 && test "$n" -ge 2 && test "$n" -le 3 && test "$(printf '%s\n' "$p" | grep -cE '^(#|[-*>|]|[0-9]+\.)')" = 0 && test "$(printf '%s\n' "$p" | wc -w | tr -d ' ')" -le 340 && miss=$(for s in 'Dynamic Consistency Boundaries (DCB)' 'Axon Framework 4' 'Axon Framework 5' 'aggregate' 'saga' 'capacity' 'three courses' 'unique' 'production' ' CI' 'Killing the Aggregate' '](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html)' 'Sara Pellegrini' 'usual Axon Framework 4' 'already holds two courses'; do printf '%s' "$p" | grep -qF -- "$s" || printf '%s\n' "$s"; done) && test -z "$miss" && printf '%s\n' "$p" | awk 'NR == 1 { ok = index($0, "seat") > 0 && index($0, "aggregate") > 0 } { if (!d && index($0, "DCB")) { d = NR; dok = index($0, "DCB") == index($0, "Dynamic Consistency Boundaries (DCB)") + 32 } if (!c && index(tolower($0), "consistency boundar")) c = NR } END { exit !(ok && d >= 2 && dok && c >= 2) }' && test "$(printf '%s\n' "$p" | grep -ciE 'transfer|schedul|waiting list|observab|Axon Server')" = 0 && test "$(printf '%s\n' "$p" | grep -ciE '(events?|them) (has |have )?(changed|change)|may change|none of those events|many concurrent')" = 0 && printf '%s\n' "$p" | awk 'index($0, "this project") && $0 ~ /fixed number|up to [0-9]+ |bounded|limited number/ && $0 ~ /again|retr|rerun/ { ok = 1 } END { exit !ok }' && awk 'prev == "Paketo" && $0 == "Pellegrini" { ok = 1 } { prev = $0 } END { exit !ok }' "$v" && test "$(wc -l < "$v" | tr -d ' ')" = 76 && out=$(mise x -- vale --no-global --config .vale.ini --output=line "$r") && test -z "$out" && mise x -- typos --isolated --config _typos.toml --force-exclude "$r" && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- ./gradlew checkToolingInventory checkUpstreamRecords spotlessCheck --console=plain  # head checksum equals fedc2c2 [HEAD=present EXPECT==present GUARD MUTATION: an edited title or badge turns it red]; Quick start region checksum [HEAD=present EXPECT==present GUARD MUTATION: any edit below the lead turns it red]; paragraphs, at least two [HEAD=3 EXPECT>=2 GUARD MUTATION: a one-paragraph lead turns it red]; paragraphs, at most three [HEAD=3 EXPECT<=3 GUARD MUTATION: a fourth paragraph turns it red]; list, table, heading or quote lines [HEAD=0 EXPECT==0 GUARD MUTATION: a bullet list in the lead turns it red]; words [HEAD=340 EXPECT<=340 GUARD MUTATION: one more word turns it red]; missing required strings, the eq0 set plus two accuracy phrases [HEAD=0 EXPECT==0 GUARD MUTATION: dropping the usual-design or already-holds-two phrasing turns it red]; scenario first and DCB defined where first used [HEAD=present EXPECT==present GUARD MUTATION: the fedc2c2 lead exits 1]; later-phase feature words and the event-store product name [HEAD=0 EXPECT==0 GUARD MUTATION: naming a later-phase feature turns it red]; accuracy guard on altered events, the old points' wording and quantity words [HEAD=0 EXPECT==0 GUARD MUTATION: the 911a47d text counts 2]; retry attributed to this project and bounded [HEAD=present EXPECT==present GUARD MUTATION: an unbounded or Axon-attributed retry turns it red]; vocabulary lines [HEAD=76 EXPECT==76 GUARD MUTATION: a new vocabulary entry turns it red]; Vale alerts [HEAD=0 EXPECT==0 GUARD MUTATION: any Vale error or warning in the lead turns it red]; typos, editorconfig-checker, reuse lint, checkToolingInventory, checkUpstreamRecords and spotlessCheck pass [HEAD=present EXPECT==present GUARD MUTATION: a spelling, formatting, licence or inventory regression turns it red]</automated>
  </verify>
  <done>The lead in the tree is the committed text that the last round r1..r6 read, that round passed the prose verdict of the final instrument, every README gate passes on it, and only README.md and the two reader-test scripts changed outside .planning. Or the six-round budget is spent or a round could not run, and the SUMMARY carries the evidence and the task reports not passed.</done>
</task>

<task type="auto">
  <name>Task 3: Independent fresh-agent claims read of the final lead, fixes, the confirming round on the final text and both SUMMARYs</name>
  <files>README.md, .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md, .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md</files>
  <read_first>README.md lines 1 to 13; this task's SUMMARY so far; the SUMMARY of 261202-eq0 (whole); this plan's Fact sources</read_first>
  <reversibility rating="reversible">Text changes and SUMMARY records only.</reversibility>
  <action>
1. Independent read k (k = 1, 2, 3): `mise x -- bash "$H/independent-read.sh" <k>` in the foreground with the tool
   timeout at 600000 ms; when it outlasts that, run it in the background with a log and wait as section 4 of the
   verify-touched-modules skill says, and leave nothing running. Exit status 2 twice stops the task with a report.
2. Every claim with verdict false or misleading is fixed in the lead with the smallest accurate wording, checked against
   its source, within every rule of Task 2 step 1; an unverifiable claim is checked by the executor against its outside
   source (the Axon Framework 4 reference through Context7 or WebFetch, the article at its link) and the result
   recorded. A fix is committed after the README gate passes, with the message
   `docs(quick-261202-idv): fix the README lead claims independent read <k> found misleading`, and is followed by the
   next independent read on the fixed text. At most three reads; when read 3 still reports a false or misleading claim,
   stop and report.
3. Confirming round: after the last independent read reported no false or misleading claim, run the next round label
   with `run-round.sh final r<k>` on that same text. It must pass the prose verdict. If it fails, return to Task 2
   step 4 within the six-round budget; a text change made there needs a new independent read before the next
   confirming round.
4. Complete this task's SUMMARY: the Diagnosis, Instrument changes and Negative controls sections of Task 1; a table
   of every round (label, text commit, exit status, prose verdict: kept terms, kept outside references,
   `set_aside_badge_only`, clear count, the three judge counts, pass; the verdict as computed; missed points;
   `reported_by_one_reader_only`; the change made after it); every independent read (claims with verdicts, the fixes
   made, the unverifiable claims and their outside check); the final lead verbatim with its word count; the Fact
   sources checked, with the source of the Axon Framework 4 wording; the first reader's `with_dcb` retelling of the
   last round; `$H`, `claude --version`, the models (`sonnet` for every reader-test call, `opus` for the independent
   reads); the gate results; the limitations (the reader task still calls the text a subsection of an architecture
   decision record; badge alt texts are set aside in the prose verdict; one sample per round; calibration runs are
   not evidence of the lead's pass).
5. Complete the SUMMARY of 261202-eq0 with the Edit tool: add round 4 to its reader-test table (text 35e33e5, read
   after the independent read of that task, its verdict from `9061-r4/prose-verdict-9061.json` and
   `verdict-9061.json`); note that the final lead it shows was superseded by 35e33e5 and then by this task; mark its
   open item resolved by quick task 261202-idv with the path of this task's SUMMARY and one sentence on the outcome;
   note that its points block was replaced by the corrected block of this task. Leave its history otherwise unchanged.
   The SUMMARY files are not committed by the executor; the quick-task orchestrator owns the docs commit.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test; rd=$(ls "$H"/indep/read-[1-3].json | tail -n 1) && last=$(ls -d "$H"/out/r[1-6] | tail -n 1) && mise x -- jq -e '[.structured_output.claims[] | select(.verdict == "false" or .verdict == "misleading")] | length == 0' "$rd" && awk 'NR > 6 && /^## /{exit} NR > 6' README.md | cmp -s - "${rd%.json}.text.md" && test "$last.lead.md" -nt "$rd" && mise x -- jq -e '.pass' "$last/prose-verdict-9061.json" && awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp -s - "$last.lead.md" && grep -q '261202-idv' .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md && grep -q '^## Diagnosis' .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md  # last independent read reports no false or misleading claim [HEAD=error:2 EXPECT==present]; it read the lead now in the tree [HEAD=error:2 EXPECT==present GUARD MUTATION: a text change after the read turns it red]; the confirming round ran after it and passed on the same text [HEAD=error:2 EXPECT==present]; eq0 SUMMARY points here [HEAD=0 EXPECT>=1]; this SUMMARY carries the diagnosis [HEAD=error:2 EXPECT==present]</automated>
    <automated>d=$(git diff --name-only f378e56 HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxE 'README.md|scripts/adr/reader-test.sh|scripts/adr/test-reader-test.sh|')"  # Task 2's file-scope gate, verbatim, on the final tree [HEAD=0 EXPECT==0 GUARD MUTATION: touching an ADR, an event-model page, the vocabulary or a .claude file turns it red]</automated>
    <automated>r=README.md; v=config/vale/styles/config/vocabularies/Courses/accept.txt; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' "$r"); n=$(printf '%s\n' "$p" | wc -l | tr -d ' '); test "$(head -n 6 "$r" | shasum -a 256 | cut -c1-64)" = cb07b9532115da32812383dbbf5769d11d185ed44bfaf3b45d1ac901caa62eaf && test "$(sed -n '/^## Quick start$/,$p' "$r" | shasum -a 256 | cut -c1-64)" = bbb4f12e3347b1efa6160fc13897edf0376905fa815649669a29c0d8dbff5379 && test "$n" -ge 2 && test "$n" -le 3 && test "$(printf '%s\n' "$p" | grep -cE '^(#|[-*>|]|[0-9]+\.)')" = 0 && test "$(printf '%s\n' "$p" | wc -w | tr -d ' ')" -le 340 && miss=$(for s in 'Dynamic Consistency Boundaries (DCB)' 'Axon Framework 4' 'Axon Framework 5' 'aggregate' 'saga' 'capacity' 'three courses' 'unique' 'production' ' CI' 'Killing the Aggregate' '](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html)' 'Sara Pellegrini' 'usual Axon Framework 4' 'already holds two courses'; do printf '%s' "$p" | grep -qF -- "$s" || printf '%s\n' "$s"; done) && test -z "$miss" && printf '%s\n' "$p" | awk 'NR == 1 { ok = index($0, "seat") > 0 && index($0, "aggregate") > 0 } { if (!d && index($0, "DCB")) { d = NR; dok = index($0, "DCB") == index($0, "Dynamic Consistency Boundaries (DCB)") + 32 } if (!c && index(tolower($0), "consistency boundar")) c = NR } END { exit !(ok && d >= 2 && dok && c >= 2) }' && test "$(printf '%s\n' "$p" | grep -ciE 'transfer|schedul|waiting list|observab|Axon Server')" = 0 && test "$(printf '%s\n' "$p" | grep -ciE '(events?|them) (has |have )?(changed|change)|may change|none of those events|many concurrent')" = 0 && printf '%s\n' "$p" | awk 'index($0, "this project") && $0 ~ /fixed number|up to [0-9]+ |bounded|limited number/ && $0 ~ /again|retr|rerun/ { ok = 1 } END { exit !ok }' && awk 'prev == "Paketo" && $0 == "Pellegrini" { ok = 1 } { prev = $0 } END { exit !ok }' "$v" && test "$(wc -l < "$v" | tr -d ' ')" = 76 && out=$(mise x -- vale --no-global --config .vale.ini --output=line "$r") && test -z "$out" && mise x -- typos --isolated --config _typos.toml --force-exclude "$r" && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- ./gradlew checkToolingInventory checkUpstreamRecords spotlessCheck --console=plain  # Task 2's README gate, verbatim, on the final tree after the independent-read fixes [HEAD=present EXPECT==present GUARD MUTATION: any README rule broken by an independent-read fix turns it red]</automated>
  </verify>
  <done>The last independent read of the final lead reports no false or misleading claim; a round run after it on the same committed text passed the prose verdict, within six rounds; every README gate passes; this task's SUMMARY records the diagnosis, the instrument changes with justification and negative controls, every round, every independent read and the final text; the SUMMARY of 261202-eq0 records round 4 and points its open item here.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| README text → reader, judge and independent-read agents (`claude -p`) | The public lead, the plan's points and controls and the saved retellings go to fresh print-mode agents |
| agent answers → verdicts and SUMMARY | Model output is data; it reaches a verdict only through jq over schema-checked JSON |
| executor → measuring instrument | The executor that revises the text also runs and could alter the instrument that grades it |
| shared script → ADR gate | `scripts/adr/reader-test.sh` is the documented gate of every ADR's `Coming from aggregates` subsection |
| temporary harness → repository | Harness copies, controls and raw answers live under `$TMPDIR`, outside the checkout |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-idv-01 | Tampering | Points, controls, persona candidate and adoption rule | medium | mitigate | All four are fixed in this plan before any run and never edited by the executor; a diagnosis that refutes them stops the task (Task 1 step 2). The strip-diff verify proves nothing in the script changed outside comments, the `norm` line and the persona; the final harness must equal the decided candidate and differ from the committed script in one line; runs refuse to overwrite a label; calibration runs are never cited as the lead's pass |
| T-idv-02 | Tampering | Instrument loosened until the text passes | medium | mitigate | Both negative controls must fail under the final instrument, N2 with the DCB name counted (Task 1 verify); P1 is adopted only if it still counts the name in N2; I2 makes the verdict stricter, proven red then green |
| T-idv-03 | Repudiation | Claims of the lead | medium | mitigate | Every claim maps to a Fact sources row; the accuracy and retry guards of the README gate; an independent read with file and line evidence must report no false or misleading claim on the final text, and the confirming round runs after it |
| T-idv-04 | Tampering | ADR reader-test behaviour | medium | mitigate | `scripts/adr/test-reader-test.sh` passes with the new case; ADR-0024 and ADR-0026 rerun under an adopted persona must pass; shellcheck, typos, editorconfig-checker, checkUpstreamRecords and spotlessCheck pass; the CI step Run shell tests reruns the suite |
| T-idv-05 | Tampering | Unchanged README regions and other files | low | mitigate | SHA-256 of the first six lines and of the region from `## Quick start` equal the fedc2c2 values; `git diff --name-only f378e56 HEAD` outside `.planning` lists only README.md and the two reader-test scripts |
| T-idv-06 | Elevation of privilege | Agents run by the harness | low | mitigate | Reader and judge calls keep `--tools ""`, `--safe-mode`, `--no-session-persistence` and run from their output directory; the independent read gets only Read, Grep and Glob, in safe mode, and cannot write |
| T-idv-07 | Information disclosure | Text and files sent to the model provider | low | accept | The repository is public (its README carries public OpenSSF badges); the independent read is pointed at tracked files under backend/, docs/ and .github/workflows/ and told to skip .planning/ and .claude/; no secret or credential is involved |
| T-idv-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is in scope; the work uses Claude Code, jq, shellcheck, Vale, typos, editorconfig-checker and reuse through `mise x --`, all pinned in `mise.toml` and `mise.lock` |
</threat_model>

<verification>
- The SUMMARY's Diagnosis quotes the raw answers of rounds 1 to 4 and names a cause for every failing item.
- `scripts/adr/reader-test.sh` compares Markdown links by their text (red then green in `scripts/adr/test-reader-test.sh`);
  its persona is unchanged or carries exactly the P1 sentence, adopted by the rule with ADR-0024 and ADR-0026 passing;
  nothing else in it changed; the suite, shellcheck, typos, editorconfig-checker, checkUpstreamRecords and
  spotlessCheck pass.
- Under the final instrument N1 and N2 fail, N2 with the DCB name counted.
- The README lead passes the README gate, keeps the accuracy fixes, and the last round r1..r6, run on the final
  committed text after the last clean independent read, passes the prose verdict.
- The SUMMARY of 261202-eq0 records round 4 and points its open item to this task.
</verification>

<success_criteria>
- A developer who knows Axon Framework 4 aggregates reads, in the first prose of the repository, the courses moment,
  what the usual aggregate design does with it and where it fails, and what DCB does instead, with every term explained
  where it appears, and every claim true to the code.
- The test that says so measures soundly: accurate reference points, a verdict that drops no quoted link reference, a
  persona that is ignorant of DCB yet credits a text that explains it (or the unchanged persona, if the evidence did not
  support a change), and both deliberately bad leads still fail.
- The author gets the diagnosis, every instrument change with its justification and its negative controls, every
  round and every independent read, so the pass can be audited.
</success_criteria>

<output>
Create `.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md` (contents per Task 3
step 4) and complete `.planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md` (Task 3
step 5). When the task stops early (a refuted point, an unrunnable round, the six-round or three-read budget spent), the
SUMMARY records the evidence up to that point and reports the task as not passed; nothing is pushed in any case.
</output>
