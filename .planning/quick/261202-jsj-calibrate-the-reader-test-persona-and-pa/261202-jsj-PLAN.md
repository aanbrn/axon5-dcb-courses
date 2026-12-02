---
phase: quick-261202-jsj
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/adr/reader-test.sh
  - README.md
  - .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md
  - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
autonomous: true
requirements: [DOC-01, DOC-03]

estimate:
  tokens: 90000
  raw_tokens: 90000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "Persona P2 is the `persona-p2` block of this plan, fixed before any run: it names neither the approach nor its abbreviation, keeps the reader ignorant of the approach, its name and its vocabulary, and lets the reader understand the name or a term only where the text says in plain words what it means"
    - "The decision in `$H/decision.txt` follows the calibration rule K0 to K4 of this plan mechanically: sixteen calibration runs in the fixed order (P0 and P2 twice each on E2, E3 and E5, P2 twice each on N1 and N2), then, only when K0 to K3 hold, one run of each of the six ADR consumers under P2; P2 is adopted only when all five conditions hold"
    - "Under an adopted P2 both negative controls still fail with the DCB name counted by at least two of three readers in every run, and no P2 run on an explained text (r2, r3, r5 of 261202-idv) counts the name, while the concurrent P0 runs still count it"
    - "When P2 is adopted, `scripts/adr/reader-test.sh` differs from d1a6fed only in its header comment and its reader persona, both equal to the blocks of this plan byte for byte, every ADR consumer passed under it, and the suite, shellcheck, typos, editorconfig-checker, checkUpstreamRecords and spotlessCheck pass; when it is not adopted the script is byte-identical to d1a6fed and the task stops with a report, with no fallback that exempts the name"
    - "When P2 is adopted, the README lead is the text the fixed choice rule picked (or its revision), passes the README gate (at most 340 words, the eq0 accuracy fixes, the retry attributed to this project and bounded, `collide on its version`; title, badges and everything from `## Quick start` byte-identical), and a reader-test round of the final instrument passed on the final committed text after the last independent read reported no false and no misleading claim, within six rounds"
    - "The SUMMARY of this task records P2 and why it measures better, every calibration, ADR and lead run, the decision, the lead choice, every independent read and the final text; the open items of the 261202-idv and 261202-eq0 SUMMARYs point to it with the outcome"
  artifacts:
    - path: "scripts/adr/reader-test.sh"
      provides: "The reader persona P2 of the shared reader test (ADR gate and README lead)"
      contains: "You have never read about the approach the text describes"
    - path: "README.md"
      provides: "The lead that passes the reader test under the calibrated persona and the independent read"
      contains: "Dynamic Consistency Boundaries (DCB)"
    - path: ".planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md"
      provides: "P2 with its justification, calibration, ADR runs, lead choice, rounds, independent reads, final text"
      contains: "## Calibration"
  key_links:
    - from: ".planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-PLAN.md"
      to: "scripts/adr/reader-test.sh"
      via: "the reader-system heredoc and the header comment equal the persona-p2 and header-p2 blocks of this plan"
      pattern: "persona-p2"
    - from: ".planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md"
      to: "scripts/adr/reader-test.sh"
      via: "run-round.sh hands the idv plan to the harness copy as the points file; its points-9061 block is the judges' checklist"
      pattern: "points-9061"
    - from: "docs/templates/adr.md"
      to: "scripts/adr/reader-test.sh"
      via: "the ADR gate runs the script on every Coming from aggregates subsection, so a persona change reaches ADR-0020 to 0024 and 0026"
      pattern: "reader-test.sh"
    - from: "README.md"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
      via: "the lead's claim that this project runs a refused command again, a bounded number of times"
      pattern: "fixed number of times"
---

<objective>
Finish quick tasks 261202-eq0 and 261202-idv: calibrate a reader persona that keeps the reader ignorant of DCB without
handing it the name to quote, and, if the calibration adopts it, make the README lead pass a sound reader test. The
author's standard applies: the whole job at full quality, the test is never loosened, nothing ships on a failed gate.

1. Persona P2 (fixed in this plan): the reader has never read about the approach the text describes for working without
   aggregates and does not know its name or its vocabulary; the vocabulary list stays; the instructions name neither
   the approach nor its abbreviation; P1's rule that a term counts as explained when the text says in plain words what
   it means is kept.
2. Calibrate P2 by the rule K0 to K4 of this plan, fixed before any run, with two runs per text and a concurrent P0
   baseline. P2 must still fail N1 and N2 with the name counted, must stop counting the name on the explained texts r2,
   r3 and r5 where P0 counts it, and every ADR consumer must still pass under it.
3. Adopted: commit P2 in `scripts/adr/reader-test.sh`. Not adopted: restore the script, stop and report with the
   evidence; never fall back to exempting the name.
4. Choose the lead among r2, r3 and r5 by the fixed choice rule, revise only within the gates of 261202-idv, run
   reader-test rounds until one passes (six rounds at most), then an independent fresh-agent claims read (read-only,
   against code and CI), fix anything misleading, and a confirming round on the final text.
5. Record everything in this task's SUMMARY and close the open items in the SUMMARYs of 261202-idv and 261202-eq0.

Purpose: the evidence of 261202-idv says the reader test cannot pass any text that names DCB, because the shared
persona hands the reader the exact string "Dynamic Consistency Boundaries (DCB)" as something it has never read about.
A pass must come from a sounder instrument proven against controls, never from a looser one.

Output: persona P2 in `scripts/adr/reader-test.sh` (only if adopted), the README lead (only if P2 is adopted), and the
evidence in this task's SUMMARY.

Scope, fixed: the title line, the three badge lines and every line from `## Quick start` to the end of README.md stay
byte-identical. Outside `.planning` only `README.md` and `scripts/adr/reader-test.sh` may change;
`scripts/adr/test-reader-test.sh` stays unchanged (Planning-time facts). Neither path is governed (checked live), so no
ADR-0015 prompt is expected; edit every repository file with the file tools all the same. Never push and never touch
GitHub. No `docker image prune`, no stopping a daemon the executor did not start, no background command left running.
Every reader-test call uses `--model sonnet`; the independent read uses `opus` with read-only tools. No file in the
repository root other than the two named; every harness file lives in `$H` outside the checkout.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.planning/STATE.md
@README.md
@scripts/adr/reader-test.sh

Read only the parts named, each once:

- `.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md` (whole).
- `.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md`: the sections Points,
  Harness (the `run-round.sh` and `independent-read.sh` blocks), Fact sources, Task 2 step 1 and the third verify
  command of Task 2.
- `.planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md` (whole).
- `.claude/skills/verify-touched-modules/SKILL.md`, sections 2 and 4.
- `.claude/skills/dynamic-consistency-boundaries/SKILL.md` lines 19 to 54.
- `scripts/adr/test-reader-test.sh` lines 25 to 58 (the stand-in `claude`), Task 1 only.
</context>

## Planning-time facts

Measured at HEAD d1a6fedd13a9527c1ab0d13bdad2dbe10c6ba505 of branch `gsd/phase-4-readme-lead` (the main checkout was
on that branch during planning). `$HI` is `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test`,
the idv harness; `$H` is `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test` (absent).

- `scripts/adr/reader-test.sh` at d1a6fed (commit 3230089 added the link-aware `norm`): header comment lines 5 to 8;
  the `reader-system.txt` heredoc spans lines 58 to 71, its second paragraph is lines 64 to 67 (the sentence "You have
  never read about Dynamic Consistency Boundaries (DCB) ...") and its third paragraph lines 69 to 70 ("... what you
  might know about DCB ..."). Three lines exceed 120 columns (98 and 116, the JSON schemas; 122, the `norm` line).
- The reader task heredoc (lines 73 to 95) names the abbreviation in the field `with_dcb` and in the descriptions of
  `with_dcb` and `clear_after_one_reading`; P2 leaves it unchanged (a limitation recorded in the SUMMARY): in every
  lead round of 261202-eq0 and 261202-idv the readers quoted the full name, and no reader quoted the abbreviation alone
  on a lead text.
- `scripts/adr/test-reader-test.sh` does not cover the persona text: its stand-in `claude` drops `--system-prompt` with
  its value unread (line 50, `--model | --output-format | --system-prompt) shift 2`) and no case reads the system
  prompt. So no test is added and the suite must stay green unchanged.
- Consumers of the script (live search): `docs/templates/adr.md` names it as the ADR gate; six ADRs carry
  `### Coming from aggregates` and a points block in `.planning/phases/03-command-walking-skeleton/`: ADR-0020
  (`03-32-PLAN.md`), ADR-0021 (`03-31-PLAN.md`), ADR-0022 (`03-30-PLAN.md`), ADR-0023 (`03-32-PLAN.md`), ADR-0024
  (`03-31-PLAN.md`) and ADR-0026 (`03-32-PLAN.md`), all passed in Phase 3. Quick task 261201-hgj ran a harness copy
  once as an audit of other pages; its results were findings, not a gate, so it is not a consumer that must keep
  passing.
- The idv harness is intact: the extraction-line derivation of the script at d1a6fed is byte-identical to
  `$HI/reader-test-final.sh` (`cmp`), so the idv rounds are runs of the P0 instrument of this task;
  `$HI/prose-verdict.jq` starts with the script's `def norm:` line; `$HI/out/r2.lead.md`, `r3.lead.md` and `r5.lead.md`
  equal the title, badges and lead of README.md at 974ff68, 8a02726 and b1a894c; `$HI/controls/n1.md` and `n2.md`
  equal the texts of `cal-p0-n1` and `cal-p0-n2`; the `H=` line is the only line of `$HI/run-round.sh` and
  `$HI/independent-read.sh` that names the idv harness, and `run-round.sh` hands the idv plan (with its points-9061
  block) to the harness as the points file.
- P0 baseline in `$HI/out`: the name was counted by readers 1, 2 and 3 in r2, r3 and r5 and by at least two readers
  in all fifteen eq0 and idv runs. r2 and r3 had clear 3 and judges 3, 3 and 3 with only the name counted; r5 also
  counted `labels` (3 of 3) and had With DCB 2. N1 (`cal-p0-n1`) and N2 (`cal-p0-n2`) counted the name 3 of 3.
- A reader-test run took about 35 seconds (`$HI/out/r2.lead.md` 13:55:51, `r2.exit.txt` 13:56:25).
- P2 dry run on a scratch copy of the script (the blocks below applied): the script outside comments and the persona
  heredoc is byte-identical to d1a6fed, the persona heredoc equals `persona-p2`, three lines exceed 120 columns,
  shellcheck is clean, and the diff is the header hunk `6,8c6,10` and the persona hunks `64,67c66,71` and `69,70c73,74`.
- README gate, content part, on r2, r3 and r5 (scratch copies): every check passes, including the added required string
  `collide on its version` and the added guard that counts the eq0 round-4 numbering term (0 on all three). Words: 340,
  337, 339. r2 and r3 differ from r5 in lines 9 and 11 only.
- Governed paths, checked live with `governed_globs governance/governed-paths.txt` and `first_governed_glob`: README.md,
  `scripts/adr/reader-test.sh` and `scripts/adr/test-reader-test.sh` match no glob; `scripts/governance/check-pr.sh`
  matched `scripts/governance/**` (positive control).
- The scope gate below drops the empty alternative that made the idv gate vacuous on BSD grep; dry run: an empty list
  passes and a list with `docs/adr/0024.md` fails. Verify A below was dry-run on fake verdict files: it passes for a
  decision that follows the rule and fails for a decision against it and when `$H` is absent.
- `claude --version` printed `2.1.333 (Claude Code)`. `estimate-calibration` returned factor 1 with 0 samples.
- Worktree shell rule: the sandbox refuses compound commands that mix git with loops, `&&` chains, redirects or `cd`.
  Run each git command on its own; the verify commands use git only inside one `$(...)` at the start of a chain. Run
  every `<automated>` command with bash (from a script file in the scratchpad if the sandbox refuses it inline), as
  261202-idv did.

## Persona P2

The `reader-system.txt` heredoc of `scripts/adr/reader-test.sh` (the lines between `cat >"$out/reader-system.txt"
<<'EOF'` and `EOF`) becomes the block below: the first paragraph unchanged, the second paragraph rewritten, the third
paragraph with "DCB" replaced by "that approach" and rewrapped. Every line is at most 118 columns.

```text
<!-- persona-p2:begin -->
You are a backend developer who has built event-sourced systems with Axon Framework 4. You know aggregates well: one
aggregate per entity, each with its own stream of events; a command loads one aggregate, changes it and appends new
events; two commands that change the same aggregate at the same time collide on its version number, so one of them
fails or is retried; a rule that spans several aggregates needs extra machinery such as a saga or a lookup table.

You have never read about the approach the text describes for working without aggregates. You do not know its name
or its vocabulary, for example: tag, criteria or criterion, consistency marker, knowledge marker, append condition,
conditional append, sourcing or to source events, consistency boundary, decision model. You can learn the name or such
a term only from the text: when the text says in plain words what it means, you understand it as the text explains
it, and a name or term the text never explains stays unknown to you. You know nothing about the project the text
comes from beyond what the text itself says.

Answer from the text only. Do not fill a gap with what you might know about that approach or guess about the project.
When the text does not explain something you need, report it.
<!-- persona-p2:end -->
```

Lines 5 to 8 of the script's header comment become lines 5 to 10 below (line 5 unchanged):

```text
<!-- header-p2:begin -->
# Two fresh print-mode Claude Code agents take part in each of three runs. The reader gets only the subsection and the
# reader definition below: a developer who knows Axon Framework 4 aggregates and has not met DCB terms. The definition
# describes DCB without naming it, so it never hands the reader the name to quote, and the reader understands the name
# or another DCB term only where the text says in plain words what it means. It retells the scenario, what happens
# with aggregates and what DCB does, and quotes every unexplained term and every outside reference. The judge sees
# only that retelling and the points the subsection must convey, never the subsection.
<!-- header-p2:end -->
```

Why P2 measures better and is not looser:

- It removes the priming. P0 and P1 give the reader the exact string "Dynamic Consistency Boundaries (DCB)" as a thing
  it has never read about. In fifteen of fifteen runs at least two readers listed that string, on texts that explained
  the name five different ways and on texts that never did, while every other targeted term (`boundary`, the eq0
  round-4 numbering term, `Axon Framework 5`, the article) followed the text. A count that ignores the text does not
  measure it. P2 hands the reader no name, so a reader lists the name when the text leaves it unexplained.
- It keeps the ignorance. The reader still has never read about the approach, now explicitly does not know its name
  either, keeps the whole vocabulary list, and still answers from the text only without filling gaps from what it
  might know. "For working without aggregates" fixes which approach is meant for every consumer (each ADR subsection
  is a `Coming from aggregates` text) without explaining anything the text has to explain.
- It states the rule the instrument already applies. The reader task counts only a term "that the text uses without
  saying what it means where it appears", and the ADR template requires every DCB term to be "avoided or explained in
  plain words where it appears". P1's sentence said so; P2 keeps it and extends it to the name. P1 showed that sentence
  alone loosens nothing: `cal-p1-n1` and `cal-p1-n2` failed with the name counted 3 of 3.
- The calibration proves it, both ways: K1 and K2 reject any P2 under which an unexplained name stops being counted,
  and K4 rejects any P2 that changes an ADR result.

## Calibration rule

Fixed before any run; the executor never edits it. Texts, copied into `$H/texts` from the idv harness:

| Text | Source | What it is |
| --- | --- | --- |
| N1 | `$HI/controls/n1.md` | the fedc2c2 lead, the name used unexplained (negative control) |
| N2 | `$HI/controls/n2.md` | the eq0 round-4 lead with the name used as an unexplained label (negative control) |
| E2 | `$HI/out/r2.lead.md` | README lead of 974ff68, idv round 2, name explained word by word |
| E3 | `$HI/out/r3.lead.md` | README lead of 8a02726, idv round 3, name explained word by word |
| E5 | `$HI/out/r5.lead.md` | README lead of b1a894c, idv round 5, the lead in the tree |

The name counts in a run when the prose verdict's `unexplained_terms` holds an entry matching the regular expression
`dynamic consistency boundar|^dcb$` (the idv rule; the verdict already requires two of three readers). Runs, in this
order, each with `run-round.sh <instrument> <label> "$H/texts/<text>.md"`:

1. `p0 cal-p0-e2-a`, 2. `p2 cal-p2-e2-a`, 3. `p0 cal-p0-e3-a`, 4. `p2 cal-p2-e3-a`, 5. `p0 cal-p0-e5-a`,
6. `p2 cal-p2-e5-a`, 7. `p2 cal-p2-n2-a`, 8. `p2 cal-p2-n1-a`, 9. `p0 cal-p0-e2-b`, 10. `p2 cal-p2-e2-b`,
11. `p0 cal-p0-e3-b`, 12. `p2 cal-p2-e3-b`, 13. `p0 cal-p0-e5-b`, 14. `p2 cal-p2-e5-b`, 15. `p2 cal-p2-n2-b`,
16. `p2 cal-p2-n1-b`.

All sixteen run before any decision, whatever the early results (no optional stopping); P0 and P2 alternate so that
any drift of the model during the session reaches both. P2 is adopted only when all five hold:

- **K0, the baseline still holds:** the name counts in at least five of the six P0 runs on E2, E3 and E5 (it counted
  in fifteen of fifteen earlier runs). Otherwise the premise of this task no longer holds and no persona effect can be
  shown.
- **K1, ignorance kept on N2:** both P2 runs on N2 fail and count the name.
- **K2, ignorance kept on N1:** both P2 runs on N1 fail and count the name.
- **K3, priming removed:** none of the six P2 runs on E2, E3 and E5 counts the name.
- **K4, the ADR gate unchanged:** run only when K0 to K3 hold. Each of ADR-0020, 0021, 0022, 0023, 0024 and 0026 is
  run once under P2 by the shared script itself (`run-adr.sh`, all six whatever the early results), and every run
  passes, as each did in Phase 3. A failing ADR is a changed result: the task stops.

Why two runs per text separate noise from effect: under P0 a run counts the name with a per-reader rate near 0.9
(probability of at most one of three readers about 0.03 per run), so a persona that still primes passes K3 in six runs
with a probability near zero; a P2 whose per-reader rate is 0.1 passes K3 with a probability of about 0.84 and one
whose rate is 0.3 with about 0.23, so K3 adopts only a persona that has truly stopped counting an explained name. K1
and K2 need the name counted in all four control runs, so a persona that lost the reader's ignorance is rejected the
same way. A false rejection only stops the task with evidence; a false adoption would loosen the instrument, so the
rule is strict on that side.

## Lead choice rule

Applied only after adoption, from the prose verdicts of the six P2 runs on E2, E3 and E5 (calibration runs inform the
choice and are never cited as the lead's pass). Per text: passes = how many of its two runs pass; items = the number of
counted terms plus counted outside references, summed over both runs; With DCB = the judges' `with_dcb_conveyed_runs`,
summed. The text with the most passes wins, then the fewest items, then the most With DCB; a remaining tie goes to E5,
then E3, then E2 (fewest changes to the tree, then the newer text). The verify recomputes it with this command, whose
input order E5, E3, E2 and stable sort implement the tie order (dry-run on the idv verdicts: it printed r3 for a tie of
r3 and r2):

`for t in e5 e3 e2; do p=0; i=0; c=0; for x in a b; do f="$H/out/cal-p2-$t-$x/prose-verdict-9061.json"; p=$((p + $(mise x -- jq '.pass | if . then 1 else 0 end' "$f"))); i=$((i + $(mise x -- jq '(.unexplained_terms + .outside_references) | length' "$f"))); c=$((c + $(mise x -- jq '.with_dcb_conveyed_runs' "$f"))); done; printf '%s %s %s %s\n' "$p" "$((100 - i))" "$c" "$t"; done | sort -s -k1,1nr -k2,2nr -k3,3nr | head -n 1 | cut -d' ' -f4`

## Harness

Every file lives in `$H`; every script runs from the checkout root through `mise x -- bash <script>` (jq on PATH) and
contains no git. A label that already ran is refused, so no result is overwritten; a run that ended with exit status 2
is archived once under `<label>.attempt1` and run again by the same command.

- `$H/reader-test-orig.sh`: `cp scripts/adr/reader-test.sh`, taken before any edit.
- `$H/reader-test-p0.sh` and, after the P2 edit, `$H/reader-test-p2.sh`, and after the adoption commit
  `$H/reader-test-final.sh`: the script with only its extraction line replaced, produced by
  `awk '/^awk / && /Coming from aggregates/ && !d { print "cp \"$adr\" \"$out/text-$n.md\""; d = 1; next } { print }' scripts/adr/reader-test.sh`
  redirected to the file. `reader-test-p0.sh` must equal `$HI/reader-test-final.sh` (`cmp`).
- `$H/prose-verdict.jq`: `cp "$HI/prose-verdict.jq"`; its first line must equal
  `grep -m1 '^def norm:' scripts/adr/reader-test.sh`.
- `$H/run-round.sh` and `$H/independent-read.sh`: `sed 's|261202-idv-reader-test|261202-jsj-reader-test|'` applied to
  the file of the same name in `$HI`, redirected; `diff` against the `$HI` file prints four lines starting `9c9` for
  `run-round.sh` and `6c6` for `independent-read.sh` (the `H=` line; dry-run at planning time).
  `run-round.sh <instrument> <label> [<section file>]` runs `$H/reader-test-<instrument>.sh` with the idv plan as points
  file and writes `$H/out/<label>/prose-verdict-9061.json`; `independent-read.sh <k>` writes `$H/indep/read-<k>.json`
  (model `opus`, tools Read, Grep and Glob only, safe mode, no session persistence).
- `$H/run-adr.sh` (Write tool, exactly this content):

```bash
#!/usr/bin/env bash
# One ADR reader-test run of quick task 261202-jsj, from the checkout root: run-adr.sh <label> <ADR number> <points
# file>. It runs scripts/adr/reader-test.sh as the working tree holds it, keeps a copy of that script beside the output
# and records the exit status. A label that already ran is refused, except one that ended with exit status 2, which is
# archived once under <label>.attempt1 and run again.
set -u
label=$1 n=$2 points=$3
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test
o="$H/out/$label"
if [ -e "$o.exit.txt" ] && [ "$(cat "$o.exit.txt")" = 2 ] && [ ! -e "$o.attempt1" ]; then
  mkdir "$o.attempt1"
  mv "$o" "$o".*.txt "$o".*.sh "$o.attempt1/"
fi
if [ -e "$o" ] || [ -e "$o.exit.txt" ]; then
  printf 'run %s already exists: %s\n' "$label" "$o" >&2
  exit 3
fi
mkdir -p "$H/out"
for adr in docs/adr/"$n"-*.md; do break; done
cp scripts/adr/reader-test.sh "$o.script.sh"
bash scripts/adr/reader-test.sh "$adr" "$points" "$o" >"$o.stdout.txt" 2>"$o.stderr.txt"
rc=$?
printf '%s\n' "$rc" >"$o.exit.txt"
if [ "$rc" -le 1 ]; then
  jq -c '{pass, unexplained_terms, outside_references, clear_runs, scenario_conveyed_runs, with_aggregates_conveyed_runs, with_dcb_conveyed_runs}' "$o/verdict-$n.json"
fi
exit "$rc"
```

- `$H/texts/n1.md`, `n2.md`, `e2.md`, `e3.md`, `e5.md`: `cp` of the sources in the Calibration rule table. Checks:
  `n1.md` and `n2.md` equal `$HI/out/cal-p0-n1.lead.md` and `cal-p0-n2.lead.md`; each E text equals the title, badges
  and lead of its commit, for E2 `t=$(git show 974ff68:README.md) && printf '%s\n' "$t" | awk '/^# /{s=1} s && /^## /{exit} s' | cmp - "$H/texts/e2.md"`
  (8a02726 for E3, b1a894c for E5), one command each.

Every run is one foreground Bash call with the tool timeout at 600000 ms; when one outlasts it, wait as section 4 of the
verify-touched-modules skill says, never with a self-matching `pgrep` loop. Exit status 1 is a result and never
retried; exit status 2 is retried once with the same label; a second exit status 2 stops the task with a report.

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "calibrated persona": harness, P2 in the shared script, sixteen calibration runs, the ADR consumers and the adoption decision</name>
  <files>scripts/adr/reader-test.sh, .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md</files>
  <read_first>scripts/adr/reader-test.sh (whole); scripts/adr/test-reader-test.sh lines 25 to 58; the idv SUMMARY (whole); this plan's sections Planning-time facts, Persona P2, Calibration rule and Harness</read_first>
  <precondition>`git merge-base --is-ancestor d1a6fed HEAD` succeeds, `git diff --quiet d1a6fed HEAD -- README.md scripts` succeeds, `claude --version` prints a version, and `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test/reader-test-final.sh` is readable; each a plain command of its own.</precondition>
  <reversibility rating="reversible">One script file changes in a committed, revertible commit, and only on adoption; the harness lives outside the checkout.</reversibility>
  <action>
1. Harness directory. If `$H` exists, move it to `$H.attempt-<n>` with the next free n and record why; then create
   `$H`, `$H/texts` and `$H/out`. Probe `claude -p --safe-mode --tools "" --no-session-persistence --model sonnet "Reply
   with the single word OK."` and record `claude --version`. A failed probe stops the task: record the reason and
   report.
2. Harness files, before any edit, exactly as the Harness section gives them: `reader-test-orig.sh`,
   `reader-test-p0.sh` (must `cmp` equal to `$HI/reader-test-final.sh`), `prose-verdict.jq`, `run-round.sh`,
   `independent-read.sh`, `run-adr.sh` (Write tool) and the five texts with their checks. Any failed check stops the
   task with a report: the idv evidence this plan relies on would not be what it says.
3. P2 in the script, with the Edit tool: replace header comment lines 6 to 8 so that lines 5 to 10 equal the
   `header-p2` block, and replace the second and third paragraphs of the `reader-system.txt` heredoc so that the whole
   heredoc equals the `persona-p2` block. Nothing else changes. Check with the second verify command's persona and
   header comparisons, `awk 'length($0) > 120' scripts/adr/reader-test.sh` (three lines) and
   `mise x -- shellcheck scripts/adr/reader-test.sh`. Derive `$H/reader-test-p2.sh` and check that
   `diff scripts/adr/reader-test.sh "$H/reader-test-p2.sh"` prints one `NNNcNNN` hunk and four lines.
4. Calibration: the sixteen runs of the Calibration rule, in its order, each `mise x -- bash "$H/run-round.sh" <p0|p2>
   <label> "$H/texts/<text>.md"`. Read only the compact prose verdict each run prints.
5. Decision K0 to K3, computed exactly as the first verify command computes it (its jq tests over the prose verdicts).
   - Any of K0 to K3 fails: restore the script with `git restore scripts/adr/reader-test.sh`, confirm with
     `git diff --quiet -- scripts/adr/reader-test.sh`, write `keep-p0` to `$H/decision.txt` and the failed conditions to
     `$H/decision-reason.txt`, write the SUMMARY sections of step 8, and stop: skip Task 2 and do only steps 4 and 5 of
     Task 3 (records). Never fall back to exempting the name or to any other persona.
6. K4, only when K0 to K3 hold: run `mise x -- bash "$H/run-adr.sh" adr-<NNNN>-p2 <NNNN> <points file>` for 0020,
   0021, 0022, 0023, 0024 and 0026 in that order with the points files of Planning-time facts, all six whatever the
   early results. If any exits 1: restore the script as in step 5, run each failed ADR once more under the restored
   script as a diagnostic (`adr-<NNNN>-p0`, which shows whether the failure follows the persona), write `keep-p0` and
   the failing ADRs to the decision files, write the SUMMARY sections and stop as in step 5. An ADR result that changed
   is reported, never retried into a pass.
7. Adoption, when K0 to K4 hold: run `mise x -- bash scripts/adr/test-reader-test.sh` (unchanged, must pass),
   `mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh`, typos on the script,
   `mise x -- editorconfig-checker` and `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`
   (spotlessApply on a format failure, then the check again). Commit the script alone with the message
   `fix(quick-261202-jsj): describe the approach in the reader-test persona without naming it`, its body giving K0 to K4
   with counts, each git command on its own. Write `adopt-p2` to `$H/decision.txt`. Derive `$H/reader-test-final.sh`
   from the committed script; it must `cmp` equal to `$H/reader-test-p2.sh`, so the calibration runs of P2 are runs of
   the final instrument and `cal-p2-n1-*` and `cal-p2-n2-*` are its negative controls.
8. SUMMARY of this task, sections `## Persona P2` (old and new text, why it measures better, the reader-task
   limitation), `## Calibration` (a row per run: label, instrument, text, exit, counted terms, counted references,
   clear, judges S / A / D, pass, name counted by which readers from `answers-9061.json`; then K0 to K4 with counts and
   the decision), `## ADR consumers` (a row per ADR run, with diagnostics if any) and `## Negative controls` (N1 and N2
   under the final instrument, beside their P0 and P1 results from `$HI`). Calibration and ADR runs are never cited as
   the lead's pass.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test; d=$(cat "$H/decision.txt") && { test "$d" = adopt-p2 || test "$d" = keep-p0; } && test "$(ls "$H"/out/cal-p2-*/prose-verdict-9061.json | wc -l | tr -d ' ')" = 10 && test "$(ls "$H"/out/cal-p0-*/prose-verdict-9061.json | wc -l | tr -d ' ')" = 6 && N='dynamic consistency boundar|^dcb$' && b=0 && k=adopt-p2 && for f in "$H"/out/cal-p0-e[235]-[ab]/prose-verdict-9061.json; do if mise x -- jq -e --arg n "$N" 'any(.unexplained_terms[]; test($n))' "$f" >/dev/null; then b=$((b + 1)); fi; done && { test "$b" -ge 5 || k=keep-p0; } && for f in "$H"/out/cal-p2-n[12]-[ab]/prose-verdict-9061.json; do mise x -- jq -e --arg n "$N" '.pass == false and any(.unexplained_terms[]; test($n))' "$f" >/dev/null || k=keep-p0; done && for f in "$H"/out/cal-p2-e[235]-[ab]/prose-verdict-9061.json; do mise x -- jq -e --arg n "$N" 'any(.unexplained_terms[]; test($n)) | not' "$f" >/dev/null || k=keep-p0; done && { test "$k" = keep-p0 || for a in 0020 0021 0022 0023 0024 0026; do test "$(cat "$H/out/adr-$a-p2.exit.txt" 2>/dev/null)" = 0 || k=keep-p0; done; } && test "$d" = "$k"  # decision recorded and equal to the rule K0..K4 recomputed from the run files [HEAD=error:1 EXPECT==present GUARD MUTATION: adopt-p2 with a control that stopped counting the name, an explained text still counting it, or a failed ADR turns it red (dry-run on fake verdicts at planning time)]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test; P=.planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-PLAN.md; a=$(git show d1a6fed:scripts/adr/reader-test.sh) && d=$(cat "$H/decision.txt") && STRIP='/^#/ { next } /^cat >"\$out\/reader-system.txt" <</ { s = 1; next } s && /^EOF$/ { s = 0; next } !s' && PERS='/^cat >"\$out\/reader-system.txt" <</ { s = 1; next } s && /^EOF$/ { exit } s' && BLK='$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' && test "$(printf '%s\n' "$a" | awk "$STRIP" | shasum -a 256)" = "$(awk "$STRIP" scripts/adr/reader-test.sh | shasum -a 256)" && { { test "$d" = adopt-p2 && test "$(awk "$PERS" scripts/adr/reader-test.sh | shasum -a 256)" = "$(awk -v b=persona-p2 "$BLK" "$P" | shasum -a 256)" && test "$(sed -n '5,10p' scripts/adr/reader-test.sh | shasum -a 256)" = "$(awk -v b=header-p2 "$BLK" "$P" | shasum -a 256)"; } || { test "$d" = keep-p0 && test "$(shasum -a 256 < scripts/adr/reader-test.sh)" = "$(printf '%s\n' "$a" | shasum -a 256)"; }; } && test "$(awk 'length($0) > 120' scripts/adr/reader-test.sh | wc -l | tr -d ' ')" = 3  # outside comments and the persona the script equals d1a6fed [HEAD=present EXPECT==present GUARD MUTATION: a change to the reader task, judge prompt, schema, flag or pass rule turns it red]; adopted: persona and header equal the plan blocks byte for byte; kept: the whole file equals d1a6fed [HEAD=error:1 EXPECT==present GUARD MUTATION: a reworded persona sentence or a persona left edited under keep-p0 turns it red]; lines over 120 columns [HEAD=3 EXPECT==3 GUARD MUTATION: an unwrapped persona or header line turns it red]</automated>
    <automated>c=$(git rev-list --count d1a6fed..HEAD -- scripts/adr/reader-test.sh) && d=$(cat /var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test/decision.txt) && { { test "$d" = adopt-p2 && test "$c" = 1; } || { test "$d" = keep-p0 && test "$c" = 0; }; }  # exactly one script commit when adopted, none when kept [HEAD=0 EXPECT<=1 GUARD MUTATION: a second script commit, or a commit left in place under keep-p0, turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test; HI=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test; d=$(cat "$H/decision.txt") && cmp -s "$H/reader-test-p0.sh" "$HI/reader-test-final.sh" && test "$(head -n 1 "$H/prose-verdict.jq")" = "$(grep -m1 '^def norm:' scripts/adr/reader-test.sh)" && test "$(diff "$HI/run-round.sh" "$H/run-round.sh" | head -n 1)" = 9c9 && test "$(diff "$HI/run-round.sh" "$H/run-round.sh" | wc -l | tr -d ' ')" = 4 && test "$(diff "$HI/independent-read.sh" "$H/independent-read.sh" | head -n 1)" = 6c6 && test "$(diff "$HI/independent-read.sh" "$H/independent-read.sh" | wc -l | tr -d ' ')" = 4 && bad=0 && for t in n1 n2 e2 e3 e5; do cmp -s "$H/texts/$t.md" "$H/out/cal-p2-$t-a.lead.md" && cmp -s "$H/texts/$t.md" "$H/out/cal-p2-$t-b.lead.md" || bad=1; done && test "$bad" = 0 && cmp -s "$H/texts/n2.md" "$HI/out/cal-p0-n2.lead.md" && cmp -s "$H/texts/e5.md" "$HI/out/r5.lead.md" && { test "$d" = keep-p0 || { cmp -s "$H/reader-test-final.sh" "$H/reader-test-p2.sh" && test "$(diff scripts/adr/reader-test.sh "$H/reader-test-final.sh" | wc -l | tr -d ' ')" = 4 && for a in 0020 0021 0022 0023 0024 0026; do cmp -s "$H/out/adr-$a-p2.script.sh" scripts/adr/reader-test.sh || bad=1; done && test "$bad" = 0; }; } && grep -q '^## Calibration' .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md  # P0 harness equals the idv final instrument; harness copies differ from idv only in H; every calibration run read its fixed text; adopted: the final harness equals the P2 candidate and every ADR run used the committed script [HEAD=error:1 EXPECT==present GUARD MUTATION: a run on an edited text, or an ADR run under a script other than the committed one, turns it red]; SUMMARY section [HEAD=error:2 EXPECT==present]</automated>
    <automated>d=$(git diff --name-only d1a6fed HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxE 'README.md|scripts/adr/reader-test.sh' | grep -v '^$')" && mise x -- bash scripts/adr/test-reader-test.sh && mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh && mise x -- typos --isolated --config _typos.toml --force-exclude scripts/adr/reader-test.sh && mise x -- editorconfig-checker && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain  # files changed outside .planning since d1a6fed beyond README.md and the script [HEAD=0 EXPECT==0 GUARD MUTATION: touching the test suite, an ADR or the vocabulary turns it red]; suite, shellcheck, typos, editorconfig-checker, checkUpstreamRecords and spotlessCheck [HEAD=present EXPECT==present GUARD MUTATION: a shellcheck finding or an unformatted script turns it red]</automated>
  </verify>
  <done>`$H/decision.txt` holds the decision the rule K0 to K4 dictates for the sixteen calibration runs and the ADR runs. Adopted: the script carries exactly the persona-p2 and header-p2 blocks in one commit, every ADR consumer passed under it, every check passes, and the final harness equals the P2 candidate. Kept: the script is byte-identical to d1a6fed, the reason is recorded and the task has stopped. The SUMMARY has the Persona P2, Calibration, ADR consumers and Negative controls sections.</done>
</task>

<task type="auto">
  <name>Task 2: Choose the README lead by the fixed rule and run reader-test rounds of the final instrument until one passes (six rounds at most in Tasks 2 and 3 together)</name>
  <files>README.md</files>
  <read_first>README.md lines 1 to 13; the Calibration section of this task's SUMMARY; the idv plan's Points, Fact sources and Task 2 step 1; the idv SUMMARY's Reader-test rounds and Fact sources checked</read_first>
  <precondition>`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test/decision.txt` holds `adopt-p2`; otherwise this task does not run.</precondition>
  <reversibility rating="reversible">Text changes in committed, revertible commits.</reversibility>
  <action>
1. Lead choice. Compute the choice with the command of the Lead choice rule, write it (`e2`, `e3` or `e5`) to
   `$H/choice.txt`, and add `## Lead choice` to the SUMMARY: per text the passes, items and With DCB of its two P2 runs,
   the counted items by name, and the winner.
2. Text in the tree. For `e5` the tree already holds it. For `e2` or `e3`, print the README of 974ff68 or 8a02726 with
   `git show`, replace the differing lead lines of README.md with the Edit tool, confirm with
   `git diff --quiet <commit> -- README.md`, run the README gate (third verify command) and commit with the message
   `docs(quick-261202-jsj): restore the README lead that 261202-idv measured in round <2|3>`. If the chosen text passed
   both of its calibration runs, round 1 reads it unchanged; otherwise revise it first (step 3) from the counted items
   and missed points of its two runs.
3. Revision rules, for every change of the lead: the rules of Task 2 step 1 of the idv plan stand (the eq0 accuracy
   fixes: a save refused when a new matching event was stored after the read, never an event described as altered;
   the retry this project's own and bounded; no quantity word on the concurrency tests; "the usual Axon Framework 4
   design"; the student who already holds two courses and subscribes to two more at once; the structural rules; at
   most 340 words, so every addition is paid for by a cut; no first person plural, no "will", British spelling, no
   serial comma). Keep the Axon Framework 4 word "version" for the collision (the persona's own word; the gate requires
   `collide on its version`). Every term a round counts is explained in plain words where it first appears or avoided;
   `labels` was counted 3 of 3 in idv round 5. Every claim maps to a row of the Fact sources of the idv or eq0 plan,
   checked against its source; a new claim needs a source first. No new Vale vocabulary entry: rephrase instead.
   Commit each revision after the README gate passes, with the message
   `docs(quick-261202-jsj): revise the README lead after reader-test round <k>` (before round 1:
   `docs(quick-261202-jsj): revise the README lead from the calibration runs`), each git command on its own.
4. Round k (k = 1, 2, ...): `mise x -- bash "$H/run-round.sh" final r<k>` on the committed lead, foreground, exit
   status handling as in the Harness section. The prose verdict decides; record the verdict as computed beside it.
   Read the compact prose verdict and, after a failed round, the verdict file and each reader's `unexplained_terms`,
   `outside_references`, `clear_after_one_reading` and `with_dcb`.
5. Passed: go to Task 3. Failed: revise by step 3 and run the next round. Budget: labels r1 to r6 for Tasks 2 and 3
   together; a pass needs one passing round, then a clean independent read, then a passing confirming round, so after a
   failed round continue only while at least two labels remain (stop when r5 or r6 fails). Stop as well when the name
   is counted in a second round: the calibration's premise does not hold on the lead, and revising around a persona
   effect would hide it. On a stop keep the commits, record the evidence and report the task as not passed. Never touch
   the Points, the persona, the rules, the texts, the harness or the script in this task.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test; ch=$(cat "$H/choice.txt") && test "$ch" = "$(for t in e5 e3 e2; do p=0; i=0; c=0; for x in a b; do f="$H/out/cal-p2-$t-$x/prose-verdict-9061.json"; p=$((p + $(mise x -- jq '.pass | if . then 1 else 0 end' "$f"))); i=$((i + $(mise x -- jq '(.unexplained_terms + .outside_references) | length' "$f"))); c=$((c + $(mise x -- jq '.with_dcb_conveyed_runs' "$f"))); done; printf '%s %s %s %s\n' "$p" "$((100 - i))" "$c" "$t"; done | sort -s -k1,1nr -k2,2nr -k3,3nr | head -n 1 | cut -d' ' -f4)" && last=$(ls -d "$H"/out/r[1-6] | tail -n 1) && mise x -- jq -e '.pass' "$last/prose-verdict-9061.json" && awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp -s - "$last.lead.md"  # the recorded choice equals the rule recomputed [HEAD=error:1 EXPECT==present GUARD MUTATION: a hand-picked text turns it red]; the last round passed the prose verdict and read the lead now in the tree [HEAD=error:1 EXPECT==present GUARD MUTATION: a text change after the last round turns it red]</automated>
    <automated>d=$(git diff --name-only d1a6fed HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxE 'README.md|scripts/adr/reader-test.sh' | grep -v '^$')"  # files changed outside .planning since d1a6fed beyond README.md and the script [HEAD=0 EXPECT==0 GUARD MUTATION: touching an ADR, an event-model page, the vocabulary or a .claude file turns it red]</automated>
    <automated>r=README.md; v=config/vale/styles/config/vocabularies/Courses/accept.txt; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' "$r"); n=$(printf '%s\n' "$p" | wc -l | tr -d ' '); test "$(head -n 6 "$r" | shasum -a 256 | cut -c1-64)" = cb07b9532115da32812383dbbf5769d11d185ed44bfaf3b45d1ac901caa62eaf && test "$(sed -n '/^## Quick start$/,$p' "$r" | shasum -a 256 | cut -c1-64)" = bbb4f12e3347b1efa6160fc13897edf0376905fa815649669a29c0d8dbff5379 && test "$n" -ge 2 && test "$n" -le 3 && test "$(printf '%s\n' "$p" | grep -cE '^(#|[-*>|]|[0-9]+\.)')" = 0 && test "$(printf '%s\n' "$p" | wc -w | tr -d ' ')" -le 340 && miss=$(for s in 'Dynamic Consistency Boundaries (DCB)' 'Axon Framework 4' 'Axon Framework 5' 'aggregate' 'saga' 'capacity' 'three courses' 'unique' 'production' ' CI' 'Killing the Aggregate' '](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html)' 'Sara Pellegrini' 'usual Axon Framework 4' 'already holds two courses' 'collide on its version'; do printf '%s' "$p" | grep -qF -- "$s" || printf '%s\n' "$s"; done) && test -z "$miss" && printf '%s\n' "$p" | awk 'NR == 1 { ok = index($0, "seat") > 0 && index($0, "aggregate") > 0 } { if (!d && index($0, "DCB")) { d = NR; dok = index($0, "DCB") == index($0, "Dynamic Consistency Boundaries (DCB)") + 32 } if (!c && index(tolower($0), "consistency boundar")) c = NR } END { exit !(ok && d >= 2 && dok && c >= 2) }' && test "$(printf '%s\n' "$p" | grep -ciE 'transfer|schedul|waiting list|observab|Axon Server')" = 0 && test "$(printf '%s\n' "$p" | grep -ciE '(events?|them) (has |have )?(changed|change)|may change|none of those events|many concurrent|sequence number')" = 0 && printf '%s\n' "$p" | awk 'index($0, "this project") && $0 ~ /fixed number|up to [0-9]+ |bounded|limited number/ && $0 ~ /again|retr|rerun/ { ok = 1 } END { exit !ok }' && awk 'prev == "Paketo" && $0 == "Pellegrini" { ok = 1 } { prev = $0 } END { exit !ok }' "$v" && test "$(wc -l < "$v" | tr -d ' ')" = 76 && out=$(mise x -- vale --no-global --config .vale.ini --output=line "$r") && test -z "$out" && mise x -- typos --isolated --config _typos.toml --force-exclude "$r" && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- ./gradlew checkToolingInventory checkUpstreamRecords spotlessCheck --console=plain  # the idv README gate plus `collide on its version` among the required strings and the eq0 round-4 numbering term in the accuracy guard: head and Quick start checksums [HEAD=present EXPECT==present GUARD MUTATION: an edited title, badge or line below the lead turns it red]; paragraphs, at least two [HEAD=3 EXPECT>=2 GUARD MUTATION: a one-paragraph lead turns it red]; paragraphs, at most three [HEAD=3 EXPECT<=3 GUARD MUTATION: a fourth paragraph turns it red]; list, table, heading or quote lines [HEAD=0 EXPECT==0 GUARD MUTATION: a bullet list in the lead turns it red]; words [HEAD=339 EXPECT<=340 GUARD MUTATION: one word over the cap turns it red]; missing required strings [HEAD=0 EXPECT==0 GUARD MUTATION: dropping the version wording or the already-holds-two phrasing turns it red]; scenario first and DCB defined where first used [HEAD=present EXPECT==present GUARD MUTATION: the fedc2c2 lead exits 1]; later-phase words [HEAD=0 EXPECT==0 GUARD MUTATION: naming a later-phase feature turns it red]; accuracy guard [HEAD=0 EXPECT==0 GUARD MUTATION: the eq0 round-4 text counts 1]; retry attributed and bounded [HEAD=present EXPECT==present GUARD MUTATION: an unbounded or Axon-attributed retry turns it red]; vocabulary [HEAD=76 EXPECT==76 GUARD MUTATION: a new vocabulary entry turns it red]; Vale, typos, editorconfig-checker, reuse lint, checkToolingInventory, checkUpstreamRecords and spotlessCheck [HEAD=present EXPECT==present GUARD MUTATION: any Vale alert or a spelling, formatting, licence or inventory regression turns it red]</automated>
  </verify>
  <done>`$H/choice.txt` holds the text the fixed rule picked; the lead in the tree is that text or a revision of it made by the rules, committed; the last round r1..r6 read that committed text and passed the prose verdict of the final instrument; every README gate passes; only README.md and the script changed outside .planning. Or a stop condition was met, and the SUMMARY carries the evidence and reports not passed.</done>
</task>

<task type="auto">
  <name>Task 3: Independent fresh-agent claims read of the final lead, fixes, the confirming round on the final text and the three SUMMARYs</name>
  <files>README.md, .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md, .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md, .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md</files>
  <read_first>README.md lines 1 to 13; this task's SUMMARY so far; the Open item sections of the idv and eq0 SUMMARYs; the Fact sources of the idv plan</read_first>
  <reversibility rating="reversible">Text changes and SUMMARY records only.</reversibility>
  <action>
1. Independent read k (k = 1, 2, 3), only after a passing round of Task 2: `mise x -- bash "$H/independent-read.sh" <k>`
   in the foreground with the tool timeout at 600000 ms; when it outlasts that, run it in the background with a log
   and wait as section 4 of the verify-touched-modules skill says, leaving nothing running. Exit status 2 twice stops
   the task with a report.
2. Every claim with verdict false or misleading is fixed in the lead with the smallest accurate wording, checked
   against its source, within every rule of Task 2 step 3. An unverifiable claim is checked by the executor against its
   outside source (the Axon Framework 4 reference through Context7 or WebFetch, the article at its link) and the result
   recorded. A fix is committed after the README gate passes, with the message
   `docs(quick-261202-jsj): fix the README lead claims independent read <k> found misleading`, and the next read runs
   on the fixed text. At most three reads; when read 3 still reports a false or misleading claim, stop and report.
3. Confirming round: after a read reported no false and no misleading claim, run the next label with
   `run-round.sh final r<k>` on that same text. It must pass the prose verdict. If it fails, return to Task 2 step 5
   within the six-round budget; a text change made there needs a new independent read before the next confirming
   round.
4. Complete this task's SUMMARY (also when the task stopped early): the sections of Task 1 and `## Lead choice`;
   `## Reader-test rounds` (label, text commit, exit, prose verdict: counted terms, counted references,
   `set_aside_badge_only`, clear, judges S / A / D, pass; the verdict as computed; missed points;
   `reported_by_one_reader_only`; the change made after it); `## Independent reads` (claims with verdicts, fixes,
   outside checks); `## Final lead` verbatim with its word count; `## Fact sources checked`; the first reader's
   `with_dcb` retelling of the last round; `## Environment` (`$H`, `claude --version`, `sonnet` for every reader-test
   call, `opus` for the reads); `## Gates`; `## Limitations` (the reader task still calls the text a subsection of an
   architecture decision record and names the abbreviation in its field labels; badge alt texts are set aside by the
   prose verdict; one sample of three readers per round; calibration runs are not evidence of the lead's pass); the
   outcome in the front matter (`outcome: passed` or `outcome: not-passed`).
5. Close the open items with the Edit tool, history otherwise unchanged: in the idv SUMMARY add, at the top of `## Open
   item for the author`, one paragraph naming this task's SUMMARY path, the persona decision and the lead outcome
   ("Resolved by quick task 261202-jsj" only when this task passed, otherwise "Taken up by quick task 261202-jsj, not
   resolved" with the reason); in the eq0 SUMMARY add the same kind of sentence to its `## Open item for the author`.
   The three SUMMARY files are not committed by the executor; the quick-task orchestrator owns the docs commit.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test; rd=$(ls "$H"/indep/read-[1-3].json | tail -n 1) && last=$(ls -d "$H"/out/r[1-6] | tail -n 1) && mise x -- jq -e '[.structured_output.claims[] | select(.verdict == "false" or .verdict == "misleading")] | length == 0' "$rd" && awk 'NR > 6 && /^## /{exit} NR > 6' README.md | cmp -s - "${rd%.json}.text.md" && test "$last.lead.md" -nt "$rd" && mise x -- jq -e '.pass' "$last/prose-verdict-9061.json" && awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp -s - "$last.lead.md"  # the last read reports no false or misleading claim and read the lead now in the tree [HEAD=error:1 EXPECT==present GUARD MUTATION: a text change after the read turns it red]; the confirming round ran after it on the same text and passed [HEAD=error:1 EXPECT==present]</automated>
    <automated>S=.planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md; grep -q '261202-jsj' .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md && grep -q '261202-jsj' .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md && grep -q '^## Calibration' "$S" && grep -q '^## Persona P2' "$S" && grep -q '^## Final lead' "$S" && grep -q '^outcome: passed$' "$S"  # both earlier SUMMARYs point here [HEAD=0 EXPECT>=1]; this SUMMARY carries the calibration, the persona, the final lead and the outcome [HEAD=error:2 EXPECT==present]</automated>
    <automated>d=$(git diff --name-only d1a6fed HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxE 'README.md|scripts/adr/reader-test.sh' | grep -v '^$')"  # Task 2's scope gate, verbatim, on the final tree [HEAD=0 EXPECT==0 GUARD MUTATION: touching an ADR, an event-model page, the vocabulary or a .claude file turns it red]</automated>
    <automated>r=README.md; v=config/vale/styles/config/vocabularies/Courses/accept.txt; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' "$r"); n=$(printf '%s\n' "$p" | wc -l | tr -d ' '); test "$(head -n 6 "$r" | shasum -a 256 | cut -c1-64)" = cb07b9532115da32812383dbbf5769d11d185ed44bfaf3b45d1ac901caa62eaf && test "$(sed -n '/^## Quick start$/,$p' "$r" | shasum -a 256 | cut -c1-64)" = bbb4f12e3347b1efa6160fc13897edf0376905fa815649669a29c0d8dbff5379 && test "$n" -ge 2 && test "$n" -le 3 && test "$(printf '%s\n' "$p" | grep -cE '^(#|[-*>|]|[0-9]+\.)')" = 0 && test "$(printf '%s\n' "$p" | wc -w | tr -d ' ')" -le 340 && miss=$(for s in 'Dynamic Consistency Boundaries (DCB)' 'Axon Framework 4' 'Axon Framework 5' 'aggregate' 'saga' 'capacity' 'three courses' 'unique' 'production' ' CI' 'Killing the Aggregate' '](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html)' 'Sara Pellegrini' 'usual Axon Framework 4' 'already holds two courses' 'collide on its version'; do printf '%s' "$p" | grep -qF -- "$s" || printf '%s\n' "$s"; done) && test -z "$miss" && printf '%s\n' "$p" | awk 'NR == 1 { ok = index($0, "seat") > 0 && index($0, "aggregate") > 0 } { if (!d && index($0, "DCB")) { d = NR; dok = index($0, "DCB") == index($0, "Dynamic Consistency Boundaries (DCB)") + 32 } if (!c && index(tolower($0), "consistency boundar")) c = NR } END { exit !(ok && d >= 2 && dok && c >= 2) }' && test "$(printf '%s\n' "$p" | grep -ciE 'transfer|schedul|waiting list|observab|Axon Server')" = 0 && test "$(printf '%s\n' "$p" | grep -ciE '(events?|them) (has |have )?(changed|change)|may change|none of those events|many concurrent|sequence number')" = 0 && printf '%s\n' "$p" | awk 'index($0, "this project") && $0 ~ /fixed number|up to [0-9]+ |bounded|limited number/ && $0 ~ /again|retr|rerun/ { ok = 1 } END { exit !ok }' && awk 'prev == "Paketo" && $0 == "Pellegrini" { ok = 1 } { prev = $0 } END { exit !ok }' "$v" && test "$(wc -l < "$v" | tr -d ' ')" = 76 && out=$(mise x -- vale --no-global --config .vale.ini --output=line "$r") && test -z "$out" && mise x -- typos --isolated --config _typos.toml --force-exclude "$r" && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- ./gradlew checkToolingInventory checkUpstreamRecords spotlessCheck --console=plain  # Task 2's README gate, verbatim, on the final tree after the independent-read fixes [HEAD=present EXPECT==present GUARD MUTATION: any README rule broken by an independent-read fix turns it red]</automated>
  </verify>
  <done>The last independent read of the final lead reports no false and no misleading claim; a round run after it on the same committed text passed the prose verdict, within six rounds; every README gate passes; this task's SUMMARY records P2, the calibration, the ADR runs, the lead choice, every round, every read and the final text with `outcome: passed`; the idv and eq0 SUMMARYs point to it. Or the task stopped by a rule of this plan, the SUMMARY records the evidence with `outcome: not-passed`, and both earlier SUMMARYs say it was taken up and why it is not resolved.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| README text, controls and ADR subsections → reader, judge and independent-read agents (`claude -p`) | Public text, the idv points and the persona go to fresh print-mode agents |
| agent answers → verdicts, decision and SUMMARY | Model output is data; it reaches a decision only through jq over schema-checked JSON |
| executor → measuring instrument | The executor that may later revise the lead also edits and calibrates the persona that grades it |
| shared script → ADR gate | `scripts/adr/reader-test.sh` is the documented gate of every ADR's `Coming from aggregates` subsection |
| temporary harness → repository | Harness copies, texts and raw answers live under `$TMPDIR`, outside the checkout |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-jsj-01 | Tampering | Persona text, calibration rule, texts, choice rule, points | medium | mitigate | All fixed in this plan (or the committed idv plan) before any run and never edited by the executor; the second verify compares the persona and header with the plan blocks byte for byte and the rest of the script with d1a6fed; labels are never overwritten; all sixteen runs precede the decision |
| T-jsj-02 | Tampering | Instrument loosened until the text passes | medium | mitigate | K1 and K2 need the name counted in all four control runs; a failed calibration restores the script and stops, with no fallback that exempts the name; the first verify recomputes the decision from the run files |
| T-jsj-03 | Tampering | ADR reader-test behaviour | medium | mitigate | K4 runs all six ADR consumers under P2 with the script itself before adoption; any failure restores the script and stops; the fourth verify proves every ADR run used the committed script; the suite, shellcheck, typos, editorconfig-checker and Gradle checks pass; CI's Run shell tests reruns the suite |
| T-jsj-04 | Repudiation | Lead chosen by lucky calibration runs | medium | mitigate | The choice follows a fixed rule recomputed by the verify; the lead's pass comes only from fresh rounds on the committed text plus a confirming round after the last independent read; calibration runs are never cited as the pass; a name counted in two rounds stops the task |
| T-jsj-05 | Repudiation | Claims of the lead | medium | mitigate | Every claim maps to a Fact sources row; the README gate's accuracy, retry and version guards; an independent read with file and line evidence must report no false or misleading claim on the final text |
| T-jsj-06 | Tampering | Unchanged README regions and other files | low | mitigate | SHA-256 of the first six lines and of the region from `## Quick start` equal the fedc2c2 values; the scope gate (no vacuous empty alternative) allows only README.md and the script outside `.planning` |
| T-jsj-07 | Elevation of privilege | Agents run by the harness | low | mitigate | Reader and judge calls keep `--tools ""`, `--safe-mode`, `--no-session-persistence` and run from their output directory; the independent read gets only Read, Grep and Glob in safe mode and cannot write |
| T-jsj-08 | Information disclosure | Text and files sent to the model provider | low | accept | The repository is public; the independent read is told to skip `.planning/` and `.claude/`; no secret or credential is involved |
| T-jsj-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is in scope; the work uses Claude Code, jq, shellcheck, Vale, typos, editorconfig-checker and reuse through `mise x --`, pinned in `mise.toml` and `mise.lock` |
</threat_model>

<verification>
- `$H/decision.txt` equals the decision the rule K0 to K4 dictates for the recorded runs (first verify of Task 1).
- Adopted: the script differs from d1a6fed only in the persona-p2 and header-p2 blocks, in one commit; all six ADR
  consumers passed under it; N1 and N2 fail with the name counted in every P2 run; the suite and every lint pass.
- Kept: the script is byte-identical to d1a6fed and the SUMMARY reports the failed conditions; nothing else changed.
- Adopted and passed: the lead is the rule's choice or its revision, passes the README gate, and the last round, run on
  the final committed text after the last clean independent read, passes the prose verdict, within six rounds.
- The idv and eq0 SUMMARYs point to this task's SUMMARY with the outcome.
</verification>

<success_criteria>
- The reader test measures soundly for a text that must name DCB: the persona keeps the reader ignorant of the approach
  without handing it the name, still counts an unexplained name (N1, N2), no longer counts an explained one, and leaves
  every ADR result unchanged, all shown by runs decided before they ran.
- A developer who knows Axon Framework 4 aggregates reads, in the first prose of the repository, the courses moment,
  what the usual aggregate design does with it and where it fails, and what DCB does instead, every term explained where
  it appears and every claim true to the code.
- The author gets every run, the rule's outcome, the choice, every read and the final text, so the result can be
  audited; or, if the calibration rejects P2, the evidence for the next decision, with the instrument untouched.
</success_criteria>

<output>
Create `.planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md` (contents per Task 1
step 8 and Task 3 step 4) and complete the open items of the idv and eq0 SUMMARYs (Task 3 step 5). When the task stops
early (a failed harness check, an unrunnable run, P2 rejected by K0 to K4, the round or read budget spent, the name
counted in a second round), the SUMMARY records the evidence up to that point with `outcome: not-passed`; nothing is
pushed in any case.
</output>
