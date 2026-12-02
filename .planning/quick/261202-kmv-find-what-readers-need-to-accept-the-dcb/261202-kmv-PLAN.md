---
phase: quick-261202-kmv
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - README.md
  - scripts/adr/reader-test.sh
  - .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md
  - .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md
  - .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md
  - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
autonomous: true
requirements: [DOC-01, DOC-03]

estimate:
  tokens: 120000
  raw_tokens: 120000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "Before any fix, 36 diagnostic reader calls ran (9 each on E2, E3, E5 and N2, interleaved), each exactly the reader call of the unchanged shared script under persona P0 and model sonnet, and every reader that listed a term was asked in a separate follow-up call why, what the term means from the text and what the text would have to say; the diagnostic harness lives outside the repository and cannot change an ADR result"
    - "The route (few, a, b, c or other) is the output of the route rule of this plan, fixed before any run and recomputed by the verify from the diagnostic files; the executor never re-codes a reader's reason"
    - "Candidate T1 (the task-t1 and header-t1 blocks) is adopted only when K0 to K4 hold: both negative controls still fail with the DCB name counted in every run, no T1 run on an explained text counts the name while P0 still does, and all six ADR consumers pass under it; otherwise the script is byte-identical to 020e417, and an ADR result change stops the task; the name is never exempted"
    - "When the route asks for content (a or c), the lead in the tree was revised to answer every content reason held by at least a quarter of the readers who listed the name on the explained texts, within the README gate (at most 340 words, the eq0 and idv accuracy fixes, `collide on its version`; title, badges and everything from `## Quick start` byte-identical), every claim checked against code, CI or a quoted outside source"
    - "The task passes only when a reader-test round of the final instrument passed on the final committed lead after the last independent fresh-agent read reported no false and no misleading claim, within six rounds; otherwise it stops with the evidence"
    - "The SUMMARY of this task records the diagnostic, the route, the fix and its calibration, every round and read and the final text; the open items of the 261202-jsj, 261202-idv and 261202-eq0 SUMMARYs point to it with the outcome"
  artifacts:
    - path: "README.md"
      provides: "The lead that passes the reader test after the root-cause fix and the independent read"
      contains: "Dynamic Consistency Boundaries (DCB)"
    - path: "scripts/adr/reader-test.sh"
      provides: "The shared reader test: the task-t1 definition when adopted, otherwise byte-identical to 020e417"
    - path: ".planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md"
      provides: "Diagnosis, route, fix, calibration, rounds, independent reads, final lead"
      contains: "## Diagnosis"
  key_links:
    - from: ".planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-PLAN.md"
      to: "scripts/adr/reader-test.sh"
      via: "setup.sh extracts the reader prompts from the script's heredocs; an adopted T1 makes the script equal the reconstruction from the task-t1 and header-t1 blocks"
      pattern: "task-t1"
    - from: ".planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md"
      to: "scripts/adr/reader-test.sh"
      via: "run-round.sh hands the idv plan to the harness copy as the points file; its points-9061 block is the judges' checklist"
      pattern: "points-9061"
    - from: "docs/templates/adr.md"
      to: "scripts/adr/reader-test.sh"
      via: "the ADR gate runs the script on every Coming from aggregates subsection, so T1 reaches ADR-0020 to 0024 and 0026"
      pattern: "reader-test.sh"
    - from: "README.md"
      to: "backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt"
      via: "the lead's claim that this project runs a refused command again, a bounded number of times"
      pattern: "fixed number of times"
---

<objective>
Finish quick tasks 261202-eq0, 261202-idv and 261202-jsj: find out, from the readers themselves, why the reader test
counts the name "Dynamic Consistency Boundaries (DCB)" as unexplained on lead texts that explain it, fix that root cause
by a rule fixed before any run, and make the README lead pass a sound reader test. The author's standard applies: the
whole job at full quality, the instrument is never loosened, nothing ships on a failed gate, and exempting the name
from the count is excluded.

1. Diagnostic first, with no instrument change: 36 reader calls of the unchanged instrument (persona P0, model sonnet)
   on the explained leads E2, E3 and E5 and the negative control N2, each followed, when the reader listed a term, by a
   follow-up call that asks the same reader why it listed each term, what the term means from the text and what the
   text would have to say. The harness lives in `$H`, outside the repository.
2. The route rule turns the readers' self-coded reasons into one route: `a` (content the lead lacks: revise the lead),
   `b` (the reader task's definition makes them list an explained name: calibrate candidate T1), `c` (both), `few` (the
   name is rarely listed any more: measure the lead in the tree) or `other` (no fixable reason: stop and report).
3. Fix: for `a` and `c` revise the lead (E6) from the readers' requests; for `b` and `c` calibrate T1 by the rule K0 to
   K4 against N1, N2, the explained texts and all six ADR consumers, adopt it only when every condition holds, and stop
   on any ADR result change.
4. Rounds of the final instrument until one passes (six labels at most), then an independent fresh-agent claims read
   (read-only, against code and CI), fixes, and a confirming round on the final text.
5. Record everything in this task's SUMMARY and close the open items of the jsj, idv and eq0 SUMMARYs.

Purpose: across about 31 runs of three tasks most readers listed the name on every text, explained or not, under P0 and
under P2, which never names it; the reader output carries no reason. A pass must come from the cause the readers name,
fixed and proven against controls, never from a looser instrument.

Output: the README lead, `scripts/adr/reader-test.sh` with T1 (only if adopted), and the evidence in this task's
SUMMARY.

Scope, fixed: the title line, the three badge lines and every line from `## Quick start` to the end of README.md stay
byte-identical. Outside `.planning` only `README.md` and `scripts/adr/reader-test.sh` are edited; neither is governed
(checked live), so no ADR-0015 prompt is expected, and every repository file is edited with the file tools all the same.
Never push and never touch GitHub. No `docker image prune`, no stopping a daemon the executor did not start, no
background command left running. Every reader-test and diagnostic call uses `--model sonnet`; the independent read uses
`opus` with read-only tools. No file in the repository root other than README.md; every harness file lives in `$H`.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@README.md
@scripts/adr/reader-test.sh

Read only the parts named, each once:

- `.planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md` (whole).
- `.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md`: the sections Reader-test
  rounds, Fact sources checked and Open item for the author.
- `.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md`: the sections Points and
  Fact sources, and Task 2 step 1.
- `.planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-PLAN.md`: the section Fact sources.
- `.planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md`: the section Open item
  for the author.
- `.claude/skills/verify-touched-modules/SKILL.md`, sections 2 and 4.
- `.claude/skills/dynamic-consistency-boundaries/SKILL.md` lines 19 to 54.
</context>

## Planning-time facts

Measured in the worktree at HEAD 020e417082df11aa7447bd26db7ac7b2fc6c7333 of branch `worktree-agent-a546a07f7f72e70c3`
(d1a6fed of `gsd/phase-4-readme-lead` plus the jsj plan and records). `$H` is
`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test` (absent); `$HJ` is
`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test` and `$HI` is
`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test` (both read only).

- No file outside `.planning` changed since d1a6fed; README.md equals b1a894c (the r5 lead, 339 words) and `scripts/`
  equals d1a6fed. 020e417 is the base of every scope gate below.
- The jsj harness is intact and matches the script: the extraction-line derivation of the script equals
  `$HJ/reader-test-p0.sh`; the reader-system, reader-task and reader-schema heredocs, extracted from the script by the
  `heredoc` function of `setup.sh`, equal the files of `$HJ/out/cal-p0-e2-a` (`cmp`); the reader prompt built the
  script's way from `$HJ/texts/e2.md` equals `$HJ/out/cal-p0-e2-a/reader-prompt-9061.txt`. Every run directory holds
  `reader-system.txt`, `reader-schema.txt`, `reader-prompt-9061.txt`, `text-9061.md` and `retelling-9061-<i>.json`,
  which `diagnose.sh round` reads. `$HJ/texts` holds N1, N2, E2, E3 and E5, each checked by jsj.
- `run-round.sh`, `independent-read.sh` and `run-adr.sh` of `$HJ` differ from the kmv copies `setup.sh` makes only in
  the `H=` line (dry run: one hunk of four lines each).
- `claude --version` printed `2.1.333 (Claude Code)`. A print-mode probe (sonnet, safe mode, no tools) with a schema
  that nests an array of objects with a string enum returned conforming structured output, so the follow-up schema
  works.
- Harness dry run on a scratch copy of every block below (only `H` and `P` changed) with a stand-in `claude` first on
  PATH: `setup.sh` passed every check; 36 labels ran; a used label was refused (exit 3), an unknown mode too (exit 3);
  two unfit answers gave exit 2, the label was archived under `.attempt1` and its rerun succeeded; the follow-up check
  rejected a wrong count, an unknown reason, a missing field and a wrong type; `tabulate.sh` and `route.jq` produced a
  route; `decide.sh` printed the expected line for every branch (adopt, a failed ADR, K3, K1, K0 under routes c and b,
  routes a, few and other, pending ADR runs, an incomplete calibration). shellcheck is clean on `setup.sh`,
  `diagnose.sh`, `tabulate.sh` and `decide.sh`. Task 1 verify 1 passed on the dry harness and failed on a mutated route
  and on a mutated text.
- T1 dry run on a scratch copy of the script (the blocks below applied): `diff` prints the hunks `7,8c7,10` and
  `82,86c84,91`; three lines exceed 120 columns, as before (the two schemas and `norm`); shellcheck is clean;
  `scripts/adr/test-reader-test.sh` run against the edited copy printed `63 passed, 0 failed` (its stand-in tells a
  reader call by `unexplained_terms` in the schema, which T1 does not change, and no case reads the task wording), once
  the copy kept its executable bit (the suite runs the script directly; the Edit tool keeps the mode). The
  reconstruction of Task 2 verify 2 equals the edited copy, and the extraction-line derivation still finds its line.
- README gate, content part, at HEAD: head and Quick start checksums equal, three paragraphs, 339 words, vocabulary 76
  lines, later-phase and accuracy guards 0, Vale silent.
- Governed paths, checked live: under `scripts/` only `scripts/governance/**` and `scripts/apply-github-settings.sh`
  are governed; README.md and `scripts/adr/**` match no glob of `governance/governed-paths.txt`.
- ADR consumers (live): ADR-0022 in `.planning/phases/03-command-walking-skeleton/03-30-PLAN.md`, ADR-0021 and 0024 in
  `03-31-PLAN.md`, ADR-0020, 0023 and 0026 in `03-32-PLAN.md`; all six passed in Phase 3. `docs/templates/adr.md` asks
  that every DCB term be "avoided or explained in plain words where it appears", which T1 keeps.
- Outside source: the first chapter of Sara Pellegrini's series (2023-04-11) carries the page label "dynamic
  consistency boundary", but its visible text does not define the term; the DCB skill (lines 21 and 22) says DCB was
  introduced by Sara Pellegrini in "Killing the Aggregate". A claim about where the name comes from therefore needs a
  quote from a chapter of the series, or another outside source, checked before the lead makes it.
- `estimate-calibration` returned factor 1 with 0 samples.
- Worktree shell rules (from jsj and idv): the sandbox refuses compound commands that mix git with loops, `&&` chains,
  redirects or `cd`, so run each git command on its own and run every `<automated>` command with bash from a script
  file in the session scratchpad; BSD grep rejects an empty alternative in `-E` (no gate here has one); `TMPDIR` ends
  in a slash, so every harness path is written in full; BSD `sed -i` needs an argument, so no step uses it.

## Diagnostic design

The question the earlier tasks could not answer is why a reader lists the name. The reader task asks only for the list,
so the diagnostic keeps the reader call exactly as the instrument makes it and asks afterwards, in a separate call:

- **The reader call is the instrument's.** `diagnose.sh new` copies the reader-system, reader-task and reader-schema
  texts that `setup.sh` extracted from the unchanged shared script, builds the prompt the script's way and calls
  `claude` with the script's agent flags (`-p --safe-mode --tools "" --no-session-persistence --model sonnet
  --output-format json`), from the label's directory, with the script's schema check. So the list of terms is a P0
  list, comparable with every earlier run.
- **The follow-up is a separate call to the same persona.** It gets the same system prompt, the reader prompt (task and
  text), the reader's own answer between `YOUR ANSWER` and `END ANSWER`, and the follow-up task below, and answers
  through the follow-up schema, one entry per listed term in order. The schema puts the free-text fields (what the term
  means from the text, the closest explanation, why it was listed, what the text would have to say) before the
  reason code, so the code summarises the reader's own answer instead of steering it.
- **What the answers settle.** `can_say_meaning_from_text` and `meaning_from_text` show whether the reader can say from
  the text what the name means; `primary_reason` names the cause from a fixed codebook; `text_would_need_to_say` is the
  content request a revision can answer. N2 (the name used as an unexplained label) runs beside the explained texts, so
  the SUMMARY can show how the answers differ when the text really leaves the name unexplained.
- **Sample, fixed:** 9 reader calls per text, 36 in all, in the order i = 1 to 9, and within each i E2, E3, E5, N2,
  so any drift of the model reaches every text. Under P0 about 17 of 18 readers listed the name on the explained texts,
  so about 25 name diagnoses on E2, E3 and E5 are expected.
- **Not a gate.** The diagnostic never edits, sources or runs `scripts/adr/reader-test.sh`; it reads prompt texts
  copied from it. No ADR result can change by it. Its files live in `$H/diag`.

The codebook (the `primary_reason` values of the follow-up schema) and the class each value belongs to:

| Value | Meaning given to the reader | Class |
| --- | --- | --- |
| `cannot-tell-meaning` | the text does not let me tell what the term means or names | content |
| `words-not-tied` | I can roughly tell what it refers to, but the text does not tie the term or its words to what it describes | content |
| `explained-not-where-used` | the text explains it, but not where the term is first used | content |
| `origin-or-standing-missing` | the text does not say where the term comes from, what it is called elsewhere, who uses it or whether it is established | content |
| `source-missing` | the text gives no source that defines the term | content |
| `name-of-approach` | I can tell from the text what it means, but it is the name of an approach I had not met, and I list every such name | definition |
| `my-instructions` | my instructions say I have never read about it | definition |
| `other` | none of these; `why_listed` says why | other |

## Route rule

Fixed before any run and computed by `route.jq` (the `kmv-route` block) from `$H/diag/table.jsonl`; the executor never
re-codes an answer. A name diagnosis is an entry whose term matches `dynamic consistency boundar|^dcb$` after lower
casing (the rule of idv and jsj); per reader only its first name entry counts. Over the name diagnoses of the readers of
E2, E3 and E5: n is their number, c the number in the content class, d in the definition class.

| Condition (first match wins) | Route | What follows |
| --- | --- | --- |
| n < 9 | `few` | fewer than a third of the 27 readers list the name any more: no fix; rounds of the unchanged instrument on the lead in the tree |
| 4c ≥ n and 4d ≥ n | `c` | revise the lead (E6), then calibrate T1 on E6 |
| 4c ≥ n | `a` | revise the lead (E6); rounds of the unchanged instrument |
| 4d ≥ n | `b` | calibrate T1 on E2, E3 and E5 |
| otherwise (more than half `other`) | `other` | no fixable reason: stop and report the answers |

Why a quarter: a lead passes only when fewer than two of three readers list the name, so every reason held by a
substantial share of readers must be removed. At the P0 listing rate (about 0.94 per reader), a reason held by a quarter
of the listing readers alone keeps the name counted in about one round in seven, and two such reasons together in about
one round in two, while a pass needs a passing round and a passing confirming round. A smaller share is left to the
rounds, where any remaining count shows. The thresholds are the same for both classes, so neither fix is favoured.

N2 is not part of the route; its diagnoses are recorded beside the explained texts. Whether T1 keeps N2 failing is
decided by the calibration (K1), not predicted from the readers' self-report.

## Candidate T1

Applied only on routes `b` and `c`. In `scripts/adr/reader-test.sh` the `unexplained_terms` item of the reader task
(lines 82 to 86) becomes the `task-t1` block, and header comment lines 7 and 8 become the last four lines of the
`header-t1` block (its first two lines equal lines 5 and 6, unchanged), so lines 5 to 10 equal `header-t1`. Nothing else
changes: not the persona, the other fields, the schema, the judge, the verdict or the pass rule. Every line is at most
118 columns.

```text
<!-- task-t1:begin -->
- unexplained_terms: every technical term or name, a word or a short phrase, whose meaning you cannot say from what
  the text says where it appears. A term or name is explained when the text says there in plain words what it means
  or what it names; a name explained this way counts as explained even when you meet it for the first time in this
  text and would like to know more about it. A term or name the text only uses, without saying what it means, is
  unexplained even when you could guess its meaning from the context. Words of the background your instructions
  describe, such as aggregate, event, stream, event store, version, command, retry, saga, event handler or lookup
  table, need no explanation. Quote each term exactly as the text writes it. List words whose meaning is unclear, not
  details you would like to know more about. An empty list when there is none.
<!-- task-t1:end -->
```

```text
<!-- header-t1:begin -->
# Two fresh print-mode Claude Code agents take part in each of three runs. The reader gets only the subsection and the
# reader definition below: a developer who knows Axon Framework 4 aggregates and has not met DCB terms. It retells the
# scenario, what happens with aggregates and what DCB does, and quotes every outside reference and every term or name
# whose meaning it cannot say from what the subsection says where the term appears; a name the subsection explains
# there counts as explained even when the reader meets it for the first time. The judge sees only that retelling and
# the points the subsection must convey, never the subsection.
<!-- header-t1:end -->
```

Why T1 measures better and is not looser:

- It makes the criterion the reader task already names the only one: a term counts when the reader cannot say what it
  means from what the text says where it appears. Route `b` or `c` means a quarter or more of the readers listed a name
  they could explain from the text because it is a name of an approach, or because their instructions say they have
  never read about it; the old wording ("every technical term or name ... that the text uses") lets them do that.
- It closes the opposite gap explicitly: a term or name the text only uses stays unexplained even when the reader could
  guess its meaning from the context. Under the old wording a guessable term could go unlisted ("whose meaning you
  cannot tell"), so for an unexplained name, the N2 case, T1 is stricter, not looser.
- It keeps "where it appears" (the ADR template's rule), the background words, "quote exactly" and "unclear, not
  details you would like to know more about".
- The calibration proves it both ways: K1 and K2 reject any T1 under which an unexplained name stops being counted, K3
  rejects a T1 that does not stop counting an explained one, and K4 rejects any T1 that changes an ADR result.

## Calibration rule

Routes `b` and `c` only; fixed before any run; the executor never edits it. Texts, in `$H/texts`: N1 and N2 (negative
controls), and the explained slots x1, x2 and x3:

| Route | x1 | x2 | x3 |
| --- | --- | --- | --- |
| `b` | E2 (974ff68) | E3 (8a02726) | E5 (b1a894c) |
| `c` | E6 | E6 | E6 |

E6 is the lead revised from the diagnosis (route `c`, Task 2 step 1), committed before any calibration run. Runs, in
this order, each `mise x -- bash "$H/run-round.sh" <p0|t1> <label> "$H/texts/<text>.md"`: 1. `p0 cal-p0-x1-a`,
2. `t1 cal-t1-x1-a`, 3. `p0 cal-p0-x2-a`, 4. `t1 cal-t1-x2-a`, 5. `p0 cal-p0-x3-a`, 6. `t1 cal-t1-x3-a`,
7. `t1 cal-t1-n2-a` (N2), 8. `t1 cal-t1-n1-a` (N1), then 9 to 16 the same with `-b`. All sixteen run before any
decision. The name counts in a run when the prose verdict's `unexplained_terms` holds an entry matching
`dynamic consistency boundar|^dcb$` (two of three readers, as the verdict requires).

- **K0, the baseline:** the name counts in at least five of the six P0 runs on x1 to x3. If K0 fails on route `c`, E6
  alone already reduced the count, so T1 cannot be shown to be needed: T1 is not adopted and the rounds run under the
  unchanged instrument on E6. If K0 fails on route `b`, the premise of 31 earlier runs no longer holds: stop and report.
- **K1, N2 still counted:** both T1 runs on N2 fail and count the name.
- **K2, N1 still counted:** both T1 runs on N1 fail and count the name.
- **K3, the effect:** none of the six T1 runs on x1 to x3 counts the name.
- **K4, the ADR gate unchanged:** run only when K0 to K3 hold. ADR-0020, 0021, 0022, 0023, 0024 and 0026 each run once
  under T1 by the shared script itself (`run-adr.sh`, all six whatever the early results), with the points files of
  Planning-time facts; every run passes, as each did in Phase 3.
- **Decision:** T1 is adopted only when K0 to K4 hold. K1, K2 or K3 failing rejects T1 and stops the task (the
  explained texts would still count the name under the unchanged instrument, which K0 confirmed). K4 failing is an ADR
  result change and stops the task. There is no fallback: no exemption of the name and no other definition.

`decide.sh` (the `kmv-decide` block) is the executable form of this rule and of the route table; it prints
`<decision> <next>`. Why two runs per slot separate noise from effect, and why K3 is strict, is argued in the jsj plan's
Calibration rule and holds unchanged: a false rejection only stops the task with evidence, a false adoption would loosen
the instrument.

## Lead choice rule

- Route `b` with T1 adopted: from the prose verdicts of the six T1 runs on x1 to x3. Per text: passes = how many of its
  two runs pass; items = counted terms plus counted outside references, summed; With DCB = `with_dcb_conveyed_runs`,
  summed. Most passes wins, then fewest items, then most With DCB; a remaining tie goes to E5, then E3, then E2. The
  verify recomputes it with this command (input order and stable sort implement the tie order):
  `for s in x3:e5 x2:e3 x1:e2; do x=${s%:*}; t=${s#*:}; p=0; i=0; c=0; for k in a b; do f="$H/out/cal-t1-$x-$k/prose-verdict-9061.json"; p=$((p + $(mise x -- jq '.pass | if . then 1 else 0 end' "$f"))); i=$((i + $(mise x -- jq '(.unexplained_terms + .outside_references) | length' "$f"))); c=$((c + $(mise x -- jq '.with_dcb_conveyed_runs' "$f"))); done; printf '%s %s %s %s\n' "$p" "$((100 - i))" "$c" "$t"; done | sort -s -k1,1nr -k2,2nr -k3,3nr | head -n 1 | cut -d' ' -f4`
- Routes `a` and `c` (any decision that leads to rounds): E6. Route `few`: E5, the lead in the tree.

## Lead revision rules

Every change of the lead, in Task 2 and Task 3, keeps these rules:

- The accuracy fixes of 261202-eq0 and 261202-idv, worded as the text has them or more precisely, never less: a save
  refused when a new matching event was stored after the read (an event is never described as altered); the retry
  this project's own and bounded, not Axon behaviour; no quantity word on the concurrency tests; "the usual Axon
  Framework 4 design"; a student who already holds two courses and subscribes to two more at once; the Axon Framework 4
  word "version" for the collision (`collide on its version`).
- The structural rules: the scenario first in paragraph 1 with seat and aggregate and no DCB term; the name with its
  abbreviation first in paragraph 2 or later; the Axon Framework 5 versus Axon Framework 4 sentence; the article's
  argument in one sentence with its link and its author, offered for further reading; the rules enforced today;
  production standards explained by the checks run today; no later-phase feature; the event-store product's name stays
  out; no list, table, heading or quote; two or three paragraphs; at most 340 words, so every addition is paid for by
  a cut; no first person plural, no "will", no Latin abbreviation, British spelling, no serial comma.
- Every term a round counts is explained in plain words where it first appears, or avoided.
- Every claim maps to a row of the Fact sources of the eq0 plan, of the idv plan or of this plan, checked against its
  source; a new claim needs a source first, and a claim about something outside the repository needs a quote from that
  source, recorded in the SUMMARY. No new Vale vocabulary entry: rephrase instead.

The lead revised from the diagnosis (E6, routes `a` and `c`) starts from the lead in the tree (E5) and answers the
readers' content requests:

- Inputs: the name diagnoses of E2, E3 and E5 whose `primary_reason` is in the content class, with their `why_listed`,
  `text_would_need_to_say` and `closest_explanation`, grouped by `primary_reason`.
- Every content reason held by at least a quarter of those name diagnoses (n/4, as in the route rule) must be
  answered; a reason held by fewer is answered when the word cap allows.
- Answering means the lead says, in plain words and at the place the readers name, what their `text_would_need_to_say`
  answers ask for, as far as an accurate, sourced claim allows. `cannot-tell-meaning` and `words-not-tied`: the
  sentence that names the approach says what the name stands for and ties each of its words to the mechanism the lead
  already describes. `explained-not-where-used`: the meaning moves into the sentence where the name first appears in
  the prose (the title stays byte-identical; a request about it is recorded as out of scope).
  `origin-or-standing-missing`: the lead says where the name comes from or that it is the established name of the
  approach, only after a quote from an outside source supports it (see Planning-time facts and Fact sources).
  `source-missing`: the lead ties the existing article link to the approach, still offered for further reading.
- A request that would need an unsupported or inaccurate claim, a later-phase feature, the product's name, a change of
  the title, the badges or the region from `## Quick start`, or more than 340 words is not answered; the SUMMARY
  records it with the reason.

## Fact sources

The rows of the Fact sources tables of the eq0 and idv plans stand. Added for this task:

| Claim | Source |
| --- | --- |
| The name was introduced by Sara Pellegrini (only if the lead says where the name comes from) | `.claude/skills/dynamic-consistency-boundaries/SKILL.md` lines 21 and 22, and a quote from the article series at its link (WebFetch), checked before the lead says it; chapter 1's visible text does not define the term |
| Axon Framework 5 supports the approach (only if the lead says so in other words than today) | the axoniq-app-dev skill ("The primary model for stateful command handling in AF5 is DCB") and the Axon Framework 5 reference through Context7 |

## Harness

Every file lives in `$H`; every script runs from the checkout root through `mise x -- bash <script>` (jq on PATH) and
contains no git. A label that already ran is refused, so no result is overwritten; a run or diagnosis that ended with
exit status 2 is archived once under `<label>.attempt1` and run again by the same command, and a second exit status 2
stops the task with a report. Exit status 1 of a reader-test run is a result and is never retried.

The executor creates the harness with three commands: `mkdir -p "$H"`; the extraction of the `kmv-setup` block,
`awk -v b=kmv-setup '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-PLAN.md`
redirected to `$H/setup.sh`; and `mise x -- bash "$H/setup.sh"`, which must print `harness ready`. `setup.sh` extracts
every other block itself, so every harness file equals its block byte for byte.

- `setup.sh`: copies the script to `reader-test-orig.sh`, derives `reader-test-p0.sh` (must equal `$HJ`'s), copies
  `prose-verdict.jq`, makes `run-round.sh`, `independent-read.sh` and `run-adr.sh` from the `$HJ` files with only the
  `H=` line changed, extracts the three reader prompts from the script's heredocs (each must equal the jsj P0 run's
  file), extracts the follow-up prompt, schema and checks and the diagnostic scripts from this plan, and copies the five
  texts with their checks (E5 must also equal the lead in the tree).
- `diagnose.sh new <label> <text>` and `diagnose.sh round <label> <run directory> <i>`: the diagnostic (see Diagnostic
  design). `round` asks the follow-up of reader i of a saved reader-test run; it guides revisions in Task 3 only.
- `tabulate.sh`: writes `$H/diag/table.jsonl` and `$H/diag/route.json` from the 36 `d-*` labels.
- `route.jq`: the route rule. `decide.sh`: the calibration rule and the route table.
- `run-round.sh <instrument> <label> [<text>]` (from `$HJ`): runs `$H/reader-test-<instrument>.sh` with the idv plan
  as points file, writes `$H/out/<label>/prose-verdict-9061.json` and prints it; without a text it reads the lead in
  the tree. Instruments: `p0`, `t1` (derived after the T1 edit) and `final` (derived from the script as committed at
  the end of Task 2).
- `run-adr.sh <label> <NNNN> <points file>` (from `$HJ`): one run of the shared script as the working tree holds it on
  `docs/adr/NNNN-*.md`; it keeps a copy of the script beside the output.
- `independent-read.sh <k>` (from `$HJ`): one claims check of the lead in the tree, model `opus`, tools Read, Grep and
  Glob only, safe mode, no session persistence; writes `$H/indep/read-<k>.json`.

Every run is one foreground Bash call with the tool timeout at 600000 ms; when one outlasts it, wait as section 4 of the
verify-touched-modules skill says, never with a self-matching `pgrep` loop.

```bash
<!-- kmv-setup:begin -->
#!/usr/bin/env bash
# Builds the harness of quick task 261202-kmv in $H, from the checkout root, before any edit of the shared script: the
# reader prompts as scripts/adr/reader-test.sh writes them, the follow-up prompt, the diagnostic scripts and the texts.
# Any failed check stops it with a non-zero exit status.
set -eu
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test
HJ=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test
HI=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test
P=.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-PLAN.md
S=scripts/adr/reader-test.sh
block() { awk -v b="$1" '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P"; }
heredoc() { awk -v f="$1" 'index($0, "cat >\"$out/" f "\" <<") == 1 { s = 1; next } s && $0 == "EOF" { exit } s' "$S"; }
derive() { awk '/^awk / && /Coming from aggregates/ && !d { print "cp \"$adr\" \"$out/text-$n.md\""; d = 1; next } { print }' "$S"; }
mkdir -p "$H/prompts" "$H/texts" "$H/out" "$H/diag"
cp "$S" "$H/reader-test-orig.sh"
derive >"$H/reader-test-p0.sh"
cmp "$H/reader-test-p0.sh" "$HJ/reader-test-p0.sh"
cp "$HJ/prose-verdict.jq" "$H/prose-verdict.jq"
test "$(head -n 1 "$H/prose-verdict.jq")" = "$(grep -m1 '^def norm:' "$S")"
for f in run-round.sh independent-read.sh run-adr.sh; do
  sed 's|261202-jsj-reader-test|261202-kmv-reader-test|' "$HJ/$f" >"$H/$f"
  test "$(diff "$HJ/$f" "$H/$f" | grep -c '^[<>] H=')" = 2
  test "$(diff "$HJ/$f" "$H/$f" | wc -l | tr -d ' ')" = 4
done
for f in reader-system.txt reader-task.txt reader-schema.txt; do
  heredoc "$f" >"$H/prompts/$f"
  cmp "$H/prompts/$f" "$HJ/out/cal-p0-e2-a/$f"
done
for b in followup-task followup-schema reader-check followup-check; do
  block "kmv-$b" >"$H/prompts/$b.txt"
  test -s "$H/prompts/$b.txt"
done
jq -e . "$H/prompts/followup-schema.txt" >/dev/null
block kmv-diagnose >"$H/diagnose.sh"
block kmv-tabulate >"$H/tabulate.sh"
block kmv-route >"$H/route.jq"
block kmv-decide >"$H/decide.sh"
for t in n1 n2 e2 e3 e5; do cp "$HJ/texts/$t.md" "$H/texts/$t.md"; done
cmp "$H/texts/n1.md" "$HI/out/cal-p0-n1.lead.md"
cmp "$H/texts/n2.md" "$HI/out/cal-p0-n2.lead.md"
cmp "$H/texts/e2.md" "$HI/out/r2.lead.md"
cmp "$H/texts/e3.md" "$HI/out/r3.lead.md"
cmp "$H/texts/e5.md" "$HI/out/r5.lead.md"
awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp - "$H/texts/e5.md"
echo "harness ready: $H"
<!-- kmv-setup:end -->
```

```bash
<!-- kmv-diagnose:begin -->
#!/usr/bin/env bash
# Diagnostic of quick task 261202-kmv, from the checkout root. It is not a gate and never part of
# scripts/adr/reader-test.sh, whose results it cannot change.
#   diagnose.sh new <label> <text file>
#     one reader call exactly as scripts/adr/reader-test.sh makes it (its prompt files, copied to $H/prompts by
#     setup.sh, and its agent flags), then, when the reader listed a term, one follow-up call to the same reader
#     persona that asks about each listed term
#   diagnose.sh round <label> <reader-test output directory> <i>
#     the follow-up call alone, on reader i of a saved reader-test run
# Writes $H/diag/<label>/ and prints one compact line. A label that already ran is refused, except one that ended with
# exit status 2, which is archived once under <label>.attempt1 and run again.
set -u
mode=$1 label=$2
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test
o="$H/diag/$label"
case $mode in
new | round) ;;
*)
  printf 'unknown mode %s\n' "$mode" >&2
  exit 3
  ;;
esac
if [ -e "$o.exit.txt" ] && [ "$(cat "$o.exit.txt")" = 2 ] && [ ! -e "$o.attempt1" ]; then
  mkdir "$o.attempt1"
  mv "$o" "$o.exit.txt" "$o.attempt1/"
fi
if [ -e "$o" ] || [ -e "$o.exit.txt" ]; then
  printf 'diagnosis %s already exists: %s\n' "$label" "$o" >&2
  exit 3
fi
mkdir -p "$o"
finish() {
  printf '%s\n' "$1" >"$o.exit.txt"
  exit "$1"
}
# call <system> <schema> <prompt> <answer> <check> [jq arguments]: one print-mode call with the agent flags of the
# shared script's ask(), from the output directory; asked once more when the jq program <check> rejects the answer.
call() {
  local attempt
  for attempt in 1 2; do
    (cd "$o" && claude -p --safe-mode --tools "" --no-session-persistence --model sonnet --output-format json \
      --system-prompt "$(cat "$1")" --json-schema "$(cat "$2")" "$(cat "$3")" </dev/null) >"$o/$4" || true
    jq -e --slurpfile schema "$o/$2" "${@:6}" -f "$o/$5" "$o/$4" >/dev/null 2>&1 && return 0
    printf 'no structured answer that fits in %s (attempt %s of 2)\n' "$o/$4" "$attempt" >&2
  done
  finish 2
}
if [ "$mode" = new ]; then
  cp "$H/prompts/reader-system.txt" "$H/prompts/reader-schema.txt" "$H/prompts/reader-check.txt" "$o/"
  cp "$3" "$o/text.md"
  {
    cat "$H/prompts/reader-task.txt"
    printf '\nBEGIN TEXT\n'
    cat "$o/text.md"
    printf 'END TEXT\n'
  } >"$o/reader-prompt.txt"
  call reader-system.txt reader-schema.txt reader-prompt.txt reader.json reader-check.txt
  jq '.structured_output' "$o/reader.json" >"$o/answer.json"
else
  cp "$3/reader-system.txt" "$3/reader-schema.txt" "$o/"
  cp "$3/text-9061.md" "$o/text.md"
  cp "$3/reader-prompt-9061.txt" "$o/reader-prompt.txt"
  cp "$3/retelling-9061-$4.json" "$o/answer.json"
fi
k=$(jq '.unexplained_terms | length' "$o/answer.json")
if [ "$k" = 0 ]; then
  printf '{"terms":[]}\n' >"$o/diagnosis.json"
else
  cp "$H/prompts/followup-schema.txt" "$H/prompts/followup-check.txt" "$o/"
  {
    cat "$o/reader-prompt.txt"
    printf '\nYOUR ANSWER\n'
    cat "$o/answer.json"
    printf 'END ANSWER\n\n'
    cat "$H/prompts/followup-task.txt"
  } >"$o/followup-prompt.txt"
  call reader-system.txt followup-schema.txt followup-prompt.txt followup.json followup-check.txt --argjson k "$k"
  jq '.structured_output' "$o/followup.json" >"$o/diagnosis.json"
fi
jq -c --arg label "$label" --slurpfile a "$o/answer.json" \
  '{label: $label, listed: $a[0].unexplained_terms, clear: $a[0].clear_after_one_reading, reasons: [.terms[] | {term, can_say: .can_say_meaning_from_text, reason: .primary_reason}]}' \
  "$o/diagnosis.json"
finish 0
<!-- kmv-diagnose:end -->
```

```bash
<!-- kmv-tabulate:begin -->
#!/usr/bin/env bash
# Tabulates the diagnostic of quick task 261202-kmv: one JSON line per term that the reader of a d-<text>-<i> label
# listed, marking the DCB name, then the route that route.jq computes from the table. Run through mise x --.
set -eu
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test
N='dynamic consistency boundar|^dcb$'
test "$(find "$H/diag" -maxdepth 1 -type d -name 'd-*-[1-9]' | wc -l | tr -d ' ')" = 36
for d in "$H"/diag/d-[en][235]-[1-9]; do
  label=${d##*/}
  text=${label#d-}
  text=${text%-*}
  test "$(cat "$d.exit.txt")" = 0
  jq -c --arg label "$label" --arg text "$text" --arg n "$N" --slurpfile a "$d/answer.json" \
    '{label: $label, text: $text, listed_name: any($a[0].unexplained_terms[]; ascii_downcase | test($n))} as $r
    | if (.terms | length) == 0 then $r + {i: null}
      else .terms | to_entries[] | $r + {i: .key, term: .value.term, name: (.value.term | ascii_downcase | test($n)),
        can_say: .value.can_say_meaning_from_text, reason: .value.primary_reason} end' "$d/diagnosis.json"
done >"$H/diag/table.jsonl"
jq -s -c -f "$H/route.jq" "$H/diag/table.jsonl" >"$H/diag/route.json"
cat "$H/diag/route.json"
<!-- kmv-tabulate:end -->
```

```jq
<!-- kmv-route:begin -->
def content: ["cannot-tell-meaning", "words-not-tied", "explained-not-where-used", "origin-or-standing-missing", "source-missing"];
def definition: ["name-of-approach", "my-instructions"];
def rate($t): [.[] | select(.text == $t) | {label, listed_name}] | unique | {readers: length, listed_name: map(select(.listed_name)) | length};
{e2: rate("e2"), e3: rate("e3"), e5: rate("e5"), n2: rate("n2")} as $rates
| [.[] | select(.name == true)] | group_by(.label) | map(min_by(.i)) as $all
| [$all[] | select(.text != "n2")] as $e
| [$all[] | select(.text == "n2")] as $m
| ($e | length) as $n
| ([$e[] | select(.reason as $r | any(content[]; . == $r))] | length) as $c
| ([$e[] | select(.reason as $r | any(definition[]; . == $r))] | length) as $d
| ([$e[] | select(.reason == "other")] | length) as $o
| (4 * $c >= $n) as $a
| (4 * $d >= $n) as $b
| {rates: $rates, n: $n, content: $c, definition: $d, other: $o,
    e_can_say: ([$e[] | select(.can_say == true)] | length),
    by_reason: ($e | group_by(.reason) | map({key: .[0].reason, value: length}) | from_entries),
    n2: ($m | length), n2_can_say: ([$m[] | select(.can_say == true)] | length),
    n2_by_reason: ($m | group_by(.reason) | map({key: .[0].reason, value: length}) | from_entries),
    content_quarter: $a, definition_quarter: $b,
    route: (if $n < 9 then "few" elif $a and $b then "c" elif $a then "a" elif $b then "b" else "other" end)}
<!-- kmv-route:end -->
```

```jq
<!-- kmv-reader-check:begin -->
def typed($p): if $p.type == "array" then type == "array" and all(.[]; type == "string") else type == $p.type end;
.structured_output as $o
| ($o | type) == "object"
  and all($schema[0].required[]; . as $k | ($o | has($k)) and ($o[$k] | typed($schema[0].properties[$k])))
<!-- kmv-reader-check:end -->
```

```jq
<!-- kmv-followup-check:begin -->
$schema[0].properties.terms.items as $item
| .structured_output as $o
| ($o | type) == "object" and ($o.terms | type) == "array" and ($o.terms | length) == $k
  and all($o.terms[]; . as $t | type == "object"
    and all($item.required[]; . as $f | ($t | has($f)) and ($t[$f] | type) == $item.properties[$f].type)
    and any($item.properties.primary_reason.enum[]; . == $t.primary_reason))
<!-- kmv-followup-check:end -->
```

```text
<!-- kmv-followup-task:begin -->
The text between BEGIN TEXT and END TEXT above is the text you read, and between YOUR ANSWER and END ANSWER is the
answer you gave as the developer your instructions describe. This is a follow-up about that answer: it does not change
the answer, and there is no right or wrong reply. For each term in your field unexplained_terms, in the order you
listed them, fill in one entry of terms, from the text only, as the same developer:

- term: the term, exactly as you quoted it.
- meaning_from_text: what the term means or names, in your own words, from what the text says; the single word unknown
  when the text does not let you say.
- can_say_meaning_from_text: true when the text lets you say what the term means or names, even if you would like to
  know more about it; false otherwise.
- closest_explanation: the words of the text that come closest to explaining the term, quoted exactly; an empty string
  when there are none.
- why_listed: why you listed the term, in one or two sentences.
- text_would_need_to_say: what the text would have to say, and where, for you not to list the term, in one or two
  sentences.
- primary_reason: the one value below that best describes why you listed the term.
  - cannot-tell-meaning: the text does not let me tell what the term means or names.
  - words-not-tied: I can roughly tell what the term refers to, but the text does not tie the term or its words clearly
    to what it describes.
  - explained-not-where-used: the text explains the term, but not where the term is first used.
  - origin-or-standing-missing: the text does not say where the term comes from, what it is called elsewhere, who uses
    it or whether it is an established term.
  - source-missing: the text gives no source that defines the term.
  - name-of-approach: I can tell from the text what the term means, but it is the name of an approach I had not met,
    and I list every such name.
  - my-instructions: my instructions say I have never read about it.
  - other: none of these; why_listed says why.
<!-- kmv-followup-task:end -->
```

```json
<!-- kmv-followup-schema:begin -->
{"type":"object","additionalProperties":false,"required":["terms"],"properties":{"terms":{"type":"array","items":{"type":"object","additionalProperties":false,"required":["term","meaning_from_text","can_say_meaning_from_text","closest_explanation","why_listed","text_would_need_to_say","primary_reason"],"properties":{"term":{"type":"string"},"meaning_from_text":{"type":"string"},"can_say_meaning_from_text":{"type":"boolean"},"closest_explanation":{"type":"string"},"why_listed":{"type":"string"},"text_would_need_to_say":{"type":"string"},"primary_reason":{"type":"string","enum":["cannot-tell-meaning","words-not-tied","explained-not-where-used","origin-or-standing-missing","source-missing","name-of-approach","my-instructions","other"]}}}}}}
<!-- kmv-followup-schema:end -->
```

```bash
<!-- kmv-decide:begin -->
#!/usr/bin/env bash
# The fix rule of quick task 261202-kmv, recomputed from the run files. Prints "<decision> <next>": decision not-run,
# incomplete, pending, keep-p0 or adopt-t1; next rounds-p0, rounds-t1, run-k4 or stop. Run through mise x --.
set -u
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test
N='dynamic consistency boundar|^dcb$'
route=$(jq -r .route "$H/diag/route.json")
case $route in
a | few)
  echo "not-run rounds-p0"
  exit 0
  ;;
b | c) ;;
*)
  echo "not-run stop"
  exit 0
  ;;
esac
v() { printf '%s/out/%s/prose-verdict-9061.json' "$H" "$1"; }
named() { jq -e --arg n "$N" 'any(.unexplained_terms[]; test($n))' "$(v "$1")" >/dev/null; }
for r in a b; do
  for l in "cal-p0-x1-$r" "cal-t1-x1-$r" "cal-p0-x2-$r" "cal-t1-x2-$r" "cal-p0-x3-$r" "cal-t1-x3-$r" "cal-t1-n2-$r" \
    "cal-t1-n1-$r"; do
    if [ ! -s "$(v "$l")" ]; then
      echo "incomplete stop"
      exit 0
    fi
  done
done
k0=0
for l in cal-p0-x1-a cal-p0-x2-a cal-p0-x3-a cal-p0-x1-b cal-p0-x2-b cal-p0-x3-b; do
  if named "$l"; then k0=$((k0 + 1)); fi
done
if [ "$k0" -lt 5 ]; then
  if [ "$route" = c ]; then echo "keep-p0 rounds-p0"; else echo "keep-p0 stop"; fi
  exit 0
fi
for l in cal-t1-n1-a cal-t1-n1-b cal-t1-n2-a cal-t1-n2-b; do
  if ! jq -e --arg n "$N" '.pass == false and any(.unexplained_terms[]; test($n))' "$(v "$l")" >/dev/null; then
    echo "keep-p0 stop"
    exit 0
  fi
done
for l in cal-t1-x1-a cal-t1-x2-a cal-t1-x3-a cal-t1-x1-b cal-t1-x2-b cal-t1-x3-b; do
  if named "$l"; then
    echo "keep-p0 stop"
    exit 0
  fi
done
for a in 0020 0021 0022 0023 0024 0026; do
  e="$H/out/adr-$a-t1.exit.txt"
  if [ ! -e "$e" ]; then
    echo "pending run-k4"
    exit 0
  fi
  if [ "$(cat "$e")" != 0 ]; then
    echo "keep-p0 stop"
    exit 0
  fi
done
echo "adopt-t1 rounds-t1"
<!-- kmv-decide:end -->
```

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "why readers list the name": harness, 36 diagnostic reader calls with follow-ups, and the route</name>
  <files>.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md</files>
  <read_first>scripts/adr/reader-test.sh (whole); the jsj SUMMARY (whole); this plan's sections Planning-time facts, Diagnostic design, Route rule and Harness</read_first>
  <precondition>`git merge-base --is-ancestor 020e417 HEAD` succeeds, `git diff --quiet 020e417 HEAD -- README.md scripts` succeeds, `claude --version` prints a version, and `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test/reader-test-p0.sh` is readable; each a plain command of its own.</precondition>
  <reversibility rating="reversible">No repository file changes; the harness lives outside the checkout.</reversibility>
  <action>
1. Harness directory. If `$H` exists, move it to `$H.attempt-<n>` with the next free n and record why. Probe
   `claude -p --safe-mode --tools "" --no-session-persistence --model sonnet "Reply with the single word OK."` and
   record `claude --version`; a failed probe stops the task with a report.
2. Harness: the three commands of the Harness section (`mkdir -p "$H"`, the extraction of the `kmv-setup` block to
   `$H/setup.sh`, `mise x -- bash "$H/setup.sh"`). It must print `harness ready`. Any failed check stops the task with a
   report: the evidence this plan relies on would not be what it says. Never edit a harness file by hand.
3. Diagnostic, in the fixed order of Diagnostic design: for i = 1 to 9, one foreground Bash call that runs
   `mise x -- bash "$H/diagnose.sh" new d-<t>-<i> "$H/texts/<t>.md"` for t = e2, e3, e5 and n2 in that order, the four
   commands joined by `;`. Read only the compact line each label prints. After each call, a label whose
   `$H/diag/d-<t>-<i>.exit.txt` holds 2 runs once more by the same command (the script archives the failed attempt); a
   second exit status 2 stops the task with a report. All 36 labels run before any look at the route, and no label is
   rerun to change a result.
4. Route: `mise x -- bash "$H/tabulate.sh"`, then write the `.route` value of `$H/diag/route.json` to `$H/route.txt`
   with `jq -r`. The executor never edits a diagnostic file and never re-codes a reason; the route stands as computed.
5. SUMMARY section `## Diagnosis`: the harness checks and `claude --version`; the per-text rates (`rates` of
   route.json); the counts of the name diagnoses by `primary_reason` and by `can_say_meaning_from_text` on E2, E3 and E5
   and on N2, side by side; route.json verbatim and the route with the condition that chose it; for every reason value
   present among the E-text name diagnoses at least one verbatim `why_listed` and `text_would_need_to_say` with its
   label, and every one for a reason held by a quarter or more; a few `meaning_from_text` answers beside the text's own
   explanation; the other terms readers listed, with counts; the limitations (self-reported reasons, an answer given
   after the fact, codes chosen by the reader). Extract with jq over `$H/diag/d-*/diagnosis.json` and `answer.json`;
   never paraphrase a quote.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test; P=.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-PLAN.md; S=.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md; bad=0; a=$(git show 020e417:scripts/adr/reader-test.sh) || bad=1; test "$(printf '%s\n' "$a" | shasum -a 256)" = "$(shasum -a 256 < "$H/reader-test-orig.sh")" || bad=1; blk() { awk -v b="$1" '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P"; }; hd() { awk -v f="$1" 'index($0, "cat >\"$out/" f "\" <<") == 1 { s = 1; next } s && $0 == "EOF" { exit } s' "$H/reader-test-orig.sh"; }; for b in setup diagnose tabulate decide; do blk "kmv-$b" | cmp -s - "$H/$b.sh" || bad=1; done; blk kmv-route | cmp -s - "$H/route.jq" || bad=1; for b in followup-task followup-schema reader-check followup-check; do blk "kmv-$b" | cmp -s - "$H/prompts/$b.txt" || bad=1; done; for f in reader-system.txt reader-task.txt reader-schema.txt; do hd "$f" | cmp -s - "$H/prompts/$f" || bad=1; done; for d in "$H"/diag/d-[en][235]-[1-9]; do t=${d##*/d-}; t=${t%-*}; { cmp -s "$d/text.md" "$H/texts/$t.md" && cmp -s "$d/reader-system.txt" "$H/prompts/reader-system.txt" && cmp -s "$d/reader-schema.txt" "$H/prompts/reader-schema.txt"; } || bad=1; done; test "$bad" = 0 && mise x -- bash "$H/tabulate.sh" >/dev/null && test "$(cat "$H/route.txt")" = "$(mise x -- jq -r .route "$H/diag/route.json")" && grep -q '^## Diagnosis' "$S"  # the diagnostic used the prompts of the script at 020e417, every harness file equals its plan block, every label read its fixed text, 36 labels ended 0 (tabulate.sh) and the recorded route equals the rule recomputed [HEAD=error:1 EXPECT==present GUARD MUTATION: a changed route.txt or an edited label text turns it red (dry-run on the stand-in harness at planning time)]; SUMMARY section [HEAD=error:2 EXPECT==present]</automated>
    <automated>d=$(git diff --name-only 020e417 HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxE 'README.md|scripts/adr/reader-test.sh' | grep -v '^$')" && test -z "$(git status --porcelain -- . ':(exclude).planning')"  # files changed outside .planning since 020e417 beyond README.md and the script [HEAD=0 EXPECT==0 GUARD MUTATION: a harness file left in the checkout or an edited ADR turns it red]; uncommitted or untracked files outside .planning [HEAD=0 EXPECT==0 GUARD MUTATION: a stray file in the repository root turns it red]</automated>
  </verify>
  <done>36 diagnostic labels ended with exit status 0; every harness file equals its plan block; every label's reader prompts are those of the script at 020e417; `$H/route.txt` holds the route `route.jq` computes from the files; the SUMMARY has `## Diagnosis` with counts, verbatim quotes and the route. No repository file changed.</done>
</task>

<task type="auto">
  <name>Task 2: Apply the route: the lead revised from the readers' requests (routes a and c), the calibration of T1 (routes b and c), the ADR consumers, and adoption or restore</name>
  <files>README.md, scripts/adr/reader-test.sh, .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md</files>
  <read_first>README.md lines 1 to 13; this task's SUMMARY so far; this plan's sections Route rule, Candidate T1, Calibration rule, Lead revision rules, Fact sources and Harness; the Fact sources of the eq0 and idv plans; scripts/adr/test-reader-test.sh lines 25 to 58 (routes b and c only)</read_first>
  <precondition>`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test/route.txt` holds one of few, a, b, c or other.</precondition>
  <reversibility rating="reversible">The lead and the script change in committed, revertible commits; T1 is committed only on adoption.</reversibility>
  <action>
1. Route `other`: write `not-run` to `$H/decision.txt` and `stop` to `$H/next.txt`, add `## Fix decision` to the
   SUMMARY (the route, why no fix applies, the `other` answers verbatim) and go to step 7. Route `few`: write `not-run`
   and `rounds-p0`, then go to step 7.
2. Routes `a` and `c`: revise the lead in the tree into E6 by the Lead revision rules, answering the content requests
   as they prescribe. Check every claim against its Fact sources row first, with a quoted outside source for any claim
   about where the name comes from. Run the README gate (Task 3 verify 5) and commit README.md alone with the message
   `docs(quick-261202-kmv): revise the README lead from the reader diagnosis`, each git command on its own. Write the
   commit hash to `$H/e6-commit.txt` and the title, badges and lead of the committed README to `$H/texts/e6.md` with
   `awk '/^# /{s=1} s && /^## /{exit} s' README.md`. Add `## Lead revision` to the SUMMARY: per content reason its count
   of n, a representative request with its label, and the E6 sentence that answers it or why it is not answered; then
   E6 verbatim with its word count and the sources checked.
3. Routes `b` and `c`: apply T1 with the Edit tool and nothing else: header comment lines 7 and 8 become the last four
   lines of the `header-t1` block, and the `unexplained_terms` item of the reader-task heredoc (lines 82 to 86) becomes
   the `task-t1` block. Check before any run: the reconstruction of Task 2 verify 2 equals the working-tree script;
   `awk 'length($0) > 120' scripts/adr/reader-test.sh` prints three lines; `test -x scripts/adr/reader-test.sh`;
   `mise x -- shellcheck scripts/adr/reader-test.sh`; `mise x -- bash scripts/adr/test-reader-test.sh` prints
   `63 passed, 0 failed`. Derive `$H/reader-test-t1.sh` by running the awk of the `derive()` line of `setup.sh` on the
   edited script; `diff scripts/adr/reader-test.sh "$H/reader-test-t1.sh"` prints one hunk of four lines.
4. Calibration, routes `b` and `c`: the sixteen runs of the Calibration rule in its order with the slot texts of its
   table, each one foreground Bash call `mise x -- bash "$H/run-round.sh" <p0|t1> <label> "$H/texts/<text>.md"`. Read
   only the compact prose verdict each prints. Then run `mise x -- bash "$H/decide.sh"`.
5. When it prints `pending run-k4`: run `mise x -- bash "$H/run-adr.sh" adr-<NNNN>-t1 <NNNN> <points file>` for 0020,
   0021, 0022, 0023, 0024 and 0026 in that order, all six whatever the early results, with the points files named in
   Planning-time facts, then `decide.sh` again.
6. Write the two words of the final `decide.sh` line to `$H/decision.txt` and `$H/next.txt`; an `incomplete` line stops
   the task with a report.
   - `adopt-t1 rounds-t1`: run `mise x -- bash scripts/adr/test-reader-test.sh`,
     `mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh`,
     `mise x -- typos --isolated --config _typos.toml --force-exclude scripts/adr/reader-test.sh`,
     `mise x -- editorconfig-checker` and `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain`
     (spotlessApply on a format failure, then the check again). Commit the script alone with the message
     `fix(quick-261202-kmv): count a reader-test term only when the reader cannot say what it means`, its body giving
     the route and K0 to K4 with counts, each git command on its own.
   - `keep-p0 ...`: restore the script with `git restore scripts/adr/reader-test.sh` and confirm
     `cmp "$H/reader-test-orig.sh" scripts/adr/reader-test.sh`. If an ADR run exited 1, run that ADR once more under the
     restored script as a diagnostic (`adr-<NNNN>-p0`) and record whether the failure follows T1; an ADR result is never
     retried into a pass. Never fall back to exempting the name or to another definition.
7. Derive `$H/reader-test-final.sh` from the script as committed (the same `derive()` awk): it must `cmp` equal
   `$H/reader-test-t1.sh` after adoption and `$H/reader-test-p0.sh` otherwise.
8. SUMMARY sections: `## Fix decision` (route, decision, next and why); for routes `b` and `c` also `## Candidate T1`
   (old and new text, why it measures better), `## Calibration` (a row per run: label, instrument, text, exit, counted
   terms, counted references, clear, judges S / A / D, pass, which readers listed the name in `answers-9061.json`; then
   K0 to K4 with counts), `## ADR consumers` (a row per ADR run, with diagnostics) and `## Negative controls` (N1 and N2
   under T1 beside their P0, P1 and P2 results in the idv and jsj SUMMARYs). Calibration runs are never cited as the
   lead's pass.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test; P=.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-PLAN.md; blk() { awk -v b="$1" '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P"; }; d=$(cat "$H/decision.txt") && nx=$(cat "$H/next.txt") && r=$(cat "$H/route.txt") && blk kmv-decide | cmp -s - "$H/decide.sh" && test "$(mise x -- bash "$H/decide.sh")" = "$d $nx" && case "$d" in not-run | keep-p0 | adopt-t1) true ;; *) false ;; esac && case "$r" in b) m='x1:e2 x2:e3 x3:e5' ;; c) m='x1:e6 x2:e6 x3:e6' ;; *) m='' ;; esac && bad=0 && for s in $m; do for k in a b; do for i in p0 t1; do cmp -s "$H/out/cal-$i-${s%:*}-$k.lead.md" "$H/texts/${s#*:}.md" || bad=1; done; done; done && for t in n1 n2; do for k in a b; do test -z "$m" || cmp -s "$H/out/cal-t1-$t-$k.lead.md" "$H/texts/$t.md" || bad=1; done; done && test "$bad" = 0  # the recorded decision and next step equal the fix rule recomputed from the run files, and every calibration run read its slot text [HEAD=error:1 EXPECT==present GUARD MUTATION: adopt-t1 written while a control stopped counting the name, an explained run still counts it or an ADR failed, or a run on another text, turns it red (decide.sh branches dry-run at planning time)]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test; P=.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-PLAN.md; o="$H/reader-test-orig.sh"; blk() { awk -v b="$1" '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P"; }; d=$(cat "$H/decision.txt") && { { test "$d" = adopt-t1 && { sed -n '1,4p' "$o"; blk header-t1; sed -n '9,81p' "$o"; blk task-t1; sed -n '87,$p' "$o"; } | cmp -s - scripts/adr/reader-test.sh && cmp -s "$H/reader-test-final.sh" "$H/reader-test-t1.sh"; } || { test "$d" != adopt-t1 && cmp -s "$o" scripts/adr/reader-test.sh && cmp -s "$H/reader-test-final.sh" "$H/reader-test-p0.sh"; }; } && test "$(awk 'length($0) > 120' scripts/adr/reader-test.sh | wc -l | tr -d ' ')" = 3 && test -x scripts/adr/reader-test.sh && c=$(git rev-list --count 020e417..HEAD -- scripts/adr/reader-test.sh) && { { test "$d" = adopt-t1 && test "$c" = 1; } || { test "$d" != adopt-t1 && test "$c" = 0; }; }  # adopted: the script equals the 020e417 script with exactly the header-t1 and task-t1 blocks in place, and the final instrument is the calibrated one; otherwise the script equals 020e417 and the final instrument is P0 [HEAD=error:1 EXPECT==present GUARD MUTATION: a reworded T1 sentence, any other script change, or T1 left in place under keep-p0 turns it red (reconstruction dry-run at planning time)]; lines over 120 columns [HEAD=3 EXPECT==3 GUARD MUTATION: an unwrapped T1 or header line turns it red]; script commits since 020e417 [HEAD=0 EXPECT<=1 GUARD MUTATION: a second script commit turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test; S=.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md; r=$(cat "$H/route.txt") && case "$r" in a | c) c=$(cat "$H/e6-commit.txt") && t=$(git show "$c:README.md") && printf '%s\n' "$t" | awk '/^# /{s=1} s && /^## /{exit} s' | cmp -s - "$H/texts/e6.md" && git merge-base --is-ancestor "$c" HEAD && test "$(git log -1 --format=%s "$c")" = 'docs(quick-261202-kmv): revise the README lead from the reader diagnosis' && grep -q '^## Lead revision' "$S" ;; *) test ! -e "$H/texts/e6.md" ;; esac && grep -q '^## Fix decision' "$S"  # routes a and c: E6 is the committed revision and the calibration text [HEAD=error:1 EXPECT==present GUARD MUTATION: an E6 text that differs from its commit turns it red]; SUMMARY sections [HEAD=error:2 EXPECT==present]</automated>
    <automated>d=$(git diff --name-only 020e417 HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxE 'README.md|scripts/adr/reader-test.sh' | grep -v '^$')" && test -z "$(git status --porcelain -- . ':(exclude).planning')" && mise x -- bash scripts/adr/test-reader-test.sh && mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh && mise x -- typos --isolated --config _typos.toml --force-exclude scripts/adr/reader-test.sh && mise x -- editorconfig-checker && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain  # files changed outside .planning since 020e417 beyond README.md and the script [HEAD=0 EXPECT==0 GUARD MUTATION: touching the test suite, an ADR or the vocabulary turns it red]; uncommitted or untracked files outside .planning [HEAD=0 EXPECT==0 GUARD MUTATION: a stray file in the repository root turns it red]; suite, shellcheck, typos, editorconfig-checker, checkUpstreamRecords and spotlessCheck [HEAD=present EXPECT==present GUARD MUTATION: a shellcheck finding or an unformatted script turns it red]</automated>
  </verify>
  <done>`$H/decision.txt` and `$H/next.txt` hold what `decide.sh` computes from the run files. Routes a and c: E6 is committed and recorded with the requests it answers. Adopted: the script carries exactly the header-t1 and task-t1 blocks in one commit, every ADR consumer passed under it, N1 and N2 failed with the name counted in every T1 run, and every check passes. Not adopted: the script equals 020e417 and the reason is recorded; on next = stop the task has stopped with the evidence. The final instrument is derived from the committed script.</done>
</task>

<task type="auto">
  <name>Task 3: Lead choice, reader-test rounds of the final instrument, the independent claims read, the confirming round and the four SUMMARYs (six rounds at most)</name>
  <files>README.md, .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md, .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md, .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md, .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md</files>
  <read_first>README.md lines 1 to 13; this task's SUMMARY so far; this plan's Lead choice rule, Lead revision rules and Fact sources; the Open item sections of the jsj, idv and eq0 SUMMARYs</read_first>
  <reversibility rating="reversible">Text changes in committed, revertible commits and SUMMARY records only.</reversibility>
  <action>
1. `$H/next.txt` holds `stop`: go to step 7.
2. Lead choice by the Lead choice rule, written to `$H/choice.txt` (`e2`, `e3`, `e5` or `e6`), and `## Lead choice` in
   the SUMMARY (route `b`: per text the passes, items and With DCB of its two T1 runs, the counted items by name, the
   winner). For `e2` or `e3`, print README.md of 974ff68 or 8a02726 with `git show`, replace the lead lines of README.md
   with the Edit tool, confirm `git diff --quiet <commit> -- README.md`, run the README gate (verify 5) and commit with
   `docs(quick-261202-kmv): restore the README lead that 261202-idv measured in round <2|3>`. For `e5` and `e6` the tree
   already holds the text.
3. Round 1 reads the chosen text unchanged when every calibration run of the final instrument on it passed (route `b`:
   its two T1 runs; route `c` with T1 adopted: the six T1 runs on E6; route `c` without: the six P0 runs on E6) or when
   no calibration run exists for it (routes `a` and `few`). Otherwise revise it first from the counted items and missed
   points of those runs by the Lead revision rules and commit with
   `docs(quick-261202-kmv): revise the README lead from the calibration runs`.
4. Round k (k = 1, 2, ...): `mise x -- bash "$H/run-round.sh" final r<k>` on the committed lead, foreground, exit
   status handling as in the Harness section. The prose verdict decides; record the verdict as computed beside it.
   After a failed round read the verdict file and each reader's `unexplained_terms`, `outside_references`,
   `clear_after_one_reading` and `with_dcb`; when the name was counted, run
   `mise x -- bash "$H/diagnose.sh" round f-r<k>-<i> "$H/out/r<k>" <i>` for each reader i that listed it (a diagnostic,
   not a gate) and let its `text_would_need_to_say` guide the revision. Revise by the Lead revision rules, run the README
   gate, commit with `docs(quick-261202-kmv): revise the README lead after reader-test round <k>`, each git command on
   its own, and run the next round. Budget: labels r1 to r6 for rounds and confirming rounds together. A pass needs a
   passing round, then a clean independent read, then a passing confirming round, so after a failed round continue only
   while at least two labels remain (stop when r5 or r6 fails). Stop as well when the name is counted in a second
   round: the fix did not remove the cause on the lead, and revising around it would hide that. On a stop keep the
   commits, record the evidence and report not passed. Never touch the points, the persona, the rules, the texts, the
   harness or the script in this task.
5. Independent read k (k = 1, 2, 3), only after a passing round: `mise x -- bash "$H/independent-read.sh" <k>` in the
   foreground with the tool timeout at 600000 ms; when it outlasts that, run it in the background with a log and wait as
   section 4 of the verify-touched-modules skill says, leaving nothing running. Exit status 2 twice stops the task.
   Every claim with verdict false or misleading is fixed in the lead with the smallest accurate wording, checked against
   its source, within the Lead revision rules; an unverifiable claim is checked by the executor against its outside
   source (the Axon Framework 4 or 5 reference through Context7, the article at its link through WebFetch) and the
   result recorded. A fix is committed after the README gate passes, with the message
   `docs(quick-261202-kmv): fix the README lead claims independent read <k> found misleading`, and the next read runs on
   the fixed text. At most three reads; when read 3 still reports a false or misleading claim, stop and report.
6. Confirming round: after a read reported no false and no misleading claim, run the next label with
   `run-round.sh final r<k>` on that same text. It must pass the prose verdict. If it fails, return to step 4 within the
   budget; a text change made there needs a new independent read before the next confirming round.
7. Complete this task's SUMMARY, also when the task stopped early: `## Reader-test rounds` (label, text commit, exit,
   prose verdict: counted terms, counted references, `set_aside_badge_only`, clear, judges S / A / D, pass; the verdict
   as computed; missed points; `reported_by_one_reader_only`; the follow-up diagnoses; the change made after it);
   `## Independent reads` (claims with verdicts, fixes, outside checks); `## Final lead` verbatim with its word count;
   `## Fact sources checked`; the first reader's `with_dcb` retelling of the last round; `## Environment` (`$H`,
   `claude --version`, `sonnet` for every reader-test and diagnostic call, `opus` for the reads); `## Gates`;
   `## Limitations` (the reader task still calls the text a subsection of an architecture decision record and names the
   abbreviation in its field labels; badge alt texts are set aside by the prose verdict; one sample of three readers per
   round; self-reported reasons in the diagnostic; calibration runs are not evidence of the lead's pass); `## Commits`;
   the outcome in the front matter (`outcome: passed` or `outcome: not-passed`).
8. Close the open items with the Edit tool, history otherwise unchanged: in the jsj SUMMARY add, at the top of
   `## Open item for the author`, one paragraph naming this task's SUMMARY path, the route, the fix decision and the lead
   outcome ("Resolved by quick task 261202-kmv" only when this task passed, otherwise "Taken up by quick task
   261202-kmv, not resolved" with the reason); in the idv and eq0 SUMMARYs add the same kind of sentence after the
   existing 261202-jsj sentence of their `## Open item for the author`. The four SUMMARY files are not committed by the
   executor; the quick-task orchestrator owns the docs commit.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test; ch=$(cat "$H/choice.txt") && nx=$(cat "$H/next.txt") && r=$(cat "$H/route.txt") && case "$nx/$r" in rounds-t1/b) e=$(for s in x3:e5 x2:e3 x1:e2; do x=${s%:*}; t=${s#*:}; p=0; i=0; c=0; for k in a b; do f="$H/out/cal-t1-$x-$k/prose-verdict-9061.json"; p=$((p + $(mise x -- jq '.pass | if . then 1 else 0 end' "$f"))); i=$((i + $(mise x -- jq '(.unexplained_terms + .outside_references) | length' "$f"))); c=$((c + $(mise x -- jq '.with_dcb_conveyed_runs' "$f"))); done; printf '%s %s %s %s\n' "$p" "$((100 - i))" "$c" "$t"; done | sort -s -k1,1nr -k2,2nr -k3,3nr | head -n 1 | cut -d' ' -f4) ;; rounds-p0/few) e=e5 ;; rounds-t1/c | rounds-p0/a | rounds-p0/c) e=e6 ;; *) e=none ;; esac && test "$ch" = "$e" && test "$(ls -d "$H"/out/r[0-9]* | grep -cE '/r[0-9]+$')" -le 6 && last=$(ls -d "$H"/out/r[1-6] | tail -n 1) && mise x -- jq -e '.pass' "$last/prose-verdict-9061.json" && awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp -s - "$last.lead.md"  # the recorded choice equals the rule [HEAD=error:1 EXPECT==present GUARD MUTATION: a hand-picked text turns it red]; rounds used [HEAD=error:1 EXPECT<=6]; the last round passed the prose verdict and read the lead now in the tree [HEAD=error:1 EXPECT==present GUARD MUTATION: a text change after the last round turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test; rd=$(ls "$H"/indep/read-[1-3].json | tail -n 1) && last=$(ls -d "$H"/out/r[1-6] | tail -n 1) && mise x -- jq -e '[.structured_output.claims[] | select(.verdict == "false" or .verdict == "misleading")] | length == 0' "$rd" && awk 'NR > 6 && /^## /{exit} NR > 6' README.md | cmp -s - "${rd%.json}.text.md" && test "$last.lead.md" -nt "$rd" && mise x -- jq -e '.pass' "$last/prose-verdict-9061.json" && awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp -s - "$last.lead.md"  # the last independent read reports no false or misleading claim and read the lead now in the tree [HEAD=error:1 EXPECT==present GUARD MUTATION: a text change after the read turns it red]; the confirming round ran after it on the same text and passed [HEAD=error:1 EXPECT==present]</automated>
    <automated>S=.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md; Q=.planning/quick; grep -q '261202-kmv' "$Q/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md" && grep -q '261202-kmv' "$Q/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md" && grep -q '261202-kmv' "$Q/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md" && grep -q '^## Diagnosis' "$S" && grep -q '^## Fix decision' "$S" && grep -q '^## Final lead' "$S" && grep -q '^outcome: passed$' "$S"  # each of the three earlier SUMMARYs points here [HEAD=0 EXPECT>=1 GUARD MUTATION: an open item left without the kmv sentence turns it red]; this SUMMARY carries the diagnosis, the fix decision, the final lead and the outcome [HEAD=error:2 EXPECT==present]</automated>
    <automated>d=$(git diff --name-only 020e417 HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxE 'README.md|scripts/adr/reader-test.sh' | grep -v '^$')" && test -z "$(git status --porcelain -- . ':(exclude).planning')"  # Task 2's scope gate on the final tree [HEAD=0 EXPECT==0 GUARD MUTATION: touching an ADR, an event-model page, the vocabulary or a .claude file turns it red]</automated>
    <automated>r=README.md; v=config/vale/styles/config/vocabularies/Courses/accept.txt; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' "$r"); n=$(printf '%s\n' "$p" | wc -l | tr -d ' '); test "$(head -n 6 "$r" | shasum -a 256 | cut -c1-64)" = cb07b9532115da32812383dbbf5769d11d185ed44bfaf3b45d1ac901caa62eaf && test "$(sed -n '/^## Quick start$/,$p' "$r" | shasum -a 256 | cut -c1-64)" = bbb4f12e3347b1efa6160fc13897edf0376905fa815649669a29c0d8dbff5379 && test "$n" -ge 2 && test "$n" -le 3 && test "$(printf '%s\n' "$p" | grep -cE '^(#|[-*>|]|[0-9]+\.)')" = 0 && test "$(printf '%s\n' "$p" | wc -w | tr -d ' ')" -le 340 && miss=$(for s in 'Dynamic Consistency Boundaries (DCB)' 'Axon Framework 4' 'Axon Framework 5' 'aggregate' 'saga' 'capacity' 'three courses' 'unique' 'production' ' CI' 'Killing the Aggregate' '](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html)' 'Sara Pellegrini' 'usual Axon Framework 4' 'already holds two courses' 'collide on its version'; do printf '%s' "$p" | grep -qF -- "$s" || printf '%s\n' "$s"; done) && test -z "$miss" && printf '%s\n' "$p" | awk 'NR == 1 { ok = index($0, "seat") > 0 && index($0, "aggregate") > 0 } { if (!d && index($0, "DCB")) { d = NR; dok = index($0, "DCB") == index($0, "Dynamic Consistency Boundaries (DCB)") + 32 } if (!c && index(tolower($0), "consistency boundar")) c = NR } END { exit !(ok && d >= 2 && dok && c >= 2) }' && test "$(printf '%s\n' "$p" | grep -ciE 'transfer|schedul|waiting list|observab|Axon Server')" = 0 && test "$(printf '%s\n' "$p" | grep -ciE '(events?|them) (has |have )?(changed|change)|may change|none of those events|many concurrent|sequence number')" = 0 && printf '%s\n' "$p" | awk 'index($0, "this project") && $0 ~ /fixed number|up to [0-9]+ |bounded|limited number/ && $0 ~ /again|retr|rerun/ { ok = 1 } END { exit !ok }' && awk 'prev == "Paketo" && $0 == "Pellegrini" { ok = 1 } { prev = $0 } END { exit !ok }' "$v" && test "$(wc -l < "$v" | tr -d ' ')" = 76 && out=$(mise x -- vale --no-global --config .vale.ini --output=line "$r") && test -z "$out" && mise x -- typos --isolated --config _typos.toml --force-exclude "$r" && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- ./gradlew checkToolingInventory checkUpstreamRecords spotlessCheck --console=plain  # the jsj README gate, verbatim: head and Quick start checksums [HEAD=present EXPECT==present GUARD MUTATION: an edited title, badge or line below the lead turns it red]; paragraphs, at least two [HEAD=3 EXPECT>=2 GUARD MUTATION: a one-paragraph lead turns it red]; paragraphs, at most three [HEAD=3 EXPECT<=3 GUARD MUTATION: a fourth paragraph turns it red]; list, table, heading or quote lines [HEAD=0 EXPECT==0 GUARD MUTATION: a bullet list in the lead turns it red]; words [HEAD=339 EXPECT<=340 GUARD MUTATION: one word over the cap turns it red]; missing required strings [HEAD=0 EXPECT==0 GUARD MUTATION: dropping the version wording or the already-holds-two phrasing turns it red]; scenario first and DCB defined where first used [HEAD=present EXPECT==present GUARD MUTATION: the fedc2c2 lead exits 1]; later-phase words [HEAD=0 EXPECT==0 GUARD MUTATION: naming a later-phase feature turns it red]; accuracy guard [HEAD=0 EXPECT==0 GUARD MUTATION: the eq0 round-4 text counts 1]; retry attributed and bounded [HEAD=present EXPECT==present GUARD MUTATION: an unbounded or Axon-attributed retry turns it red]; vocabulary [HEAD=76 EXPECT==76 GUARD MUTATION: a new vocabulary entry turns it red]; Vale, typos, editorconfig-checker, reuse lint, checkToolingInventory, checkUpstreamRecords and spotlessCheck [HEAD=present EXPECT==present GUARD MUTATION: any Vale alert or a spelling, formatting, licence or inventory regression turns it red]</automated>
  </verify>
  <done>The last independent read of the final lead reports no false and no misleading claim; a round run after it on the same committed text passed the prose verdict of the final instrument, within six rounds; every README gate passes; this task's SUMMARY records the diagnosis, the fix, every round and read and the final text with `outcome: passed`; the jsj, idv and eq0 SUMMARYs point to it. Or the task stopped by a rule of this plan, the SUMMARY records the evidence with `outcome: not-passed`, and the three earlier SUMMARYs say it was taken up and why it is not resolved.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| lead texts, controls and ADR subsections → reader, follow-up, judge and independent-read agents (`claude -p`) | Public text, the idv points and the prompts go to fresh print-mode agents |
| agent answers → route, decision and SUMMARY | Model output is data; it reaches a route or a decision only through jq over schema-checked JSON |
| executor → measuring instrument | The executor that revises the lead also diagnoses, and may calibrate, the instrument that grades it |
| shared script → ADR gate | `scripts/adr/reader-test.sh` is the documented gate of every ADR's `Coming from aggregates` subsection |
| temporary harness → repository | Harness copies, texts and raw answers live under `$TMPDIR`, outside the checkout |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-kmv-01 | Tampering | Follow-up prompt, schema, codebook, route rule, T1, calibration rule, choice rule | medium | mitigate | All fixed in this plan before any run and extracted from it by `setup.sh`; Task 1 verify 1 compares every harness file with its block and recomputes the route; labels are never overwritten; all 36 diagnostic labels and all sixteen calibration runs precede their decisions |
| T-kmv-02 | Tampering | The diagnostic changing an ADR result | medium | mitigate | The diagnostic only reads prompt texts copied from the script and lives in `$H`; Task 2 verify 2 proves the script equals 020e417 or exactly the T1 reconstruction; the scope gates allow only README.md and the script outside `.planning` |
| T-kmv-03 | Tampering | Instrument loosened until the text passes | medium | mitigate | K1 and K2 need the name counted in all four control runs; T1 is stricter for an unexplained name; a failed condition restores the script with no fallback that exempts the name; Task 2 verify 1 recomputes the decision with `decide.sh` |
| T-kmv-04 | Tampering | ADR reader-test behaviour | medium | mitigate | K4 runs all six ADR consumers under T1 with the script itself; any failure restores the script and stops the task; the suite, shellcheck, typos, editorconfig-checker and Gradle checks pass; CI reruns the suite |
| T-kmv-05 | Repudiation | Route chosen to fit a preferred fix | medium | mitigate | The route is computed by `route.jq` from the readers' own codes; the executor never re-codes; the SUMMARY quotes the answers verbatim |
| T-kmv-06 | Repudiation | Lead pass by lucky rounds | medium | mitigate | A pass needs a passing round, a clean independent read and a passing confirming round on the same text; six labels at most; the name counted in a second round stops the task; calibration runs are never cited as the pass |
| T-kmv-07 | Repudiation | Claims of the lead | medium | mitigate | Every claim maps to a Fact sources row; outside claims need a quoted source; the README gate's accuracy, retry and version guards; an independent read with file and line evidence must report no false or misleading claim on the final text |
| T-kmv-08 | Tampering | Unchanged README regions and other files | low | mitigate | SHA-256 of the first six lines and of the region from `## Quick start` equal the fedc2c2 values; the scope gate and `git status` allow nothing else outside `.planning` |
| T-kmv-09 | Elevation of privilege | Agents run by the harness | low | mitigate | Reader, follow-up and judge calls keep `--tools ""`, `--safe-mode`, `--no-session-persistence` and run from their output directory; the independent read gets only Read, Grep and Glob in safe mode and cannot write |
| T-kmv-10 | Information disclosure | Text and files sent to the model provider | low | accept | The repository is public; the independent read is told to skip `.planning/` and `.claude/`; no secret or credential is involved |
| T-kmv-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is in scope; the work uses Claude Code, jq, shellcheck, Vale, typos, editorconfig-checker and reuse through `mise x --`, pinned in `mise.toml` and `mise.lock` |
</threat_model>

<verification>
- `$H/route.txt` equals the route `route.jq` recomputes from the 36 diagnostic labels, which used the prompts of the
  script at 020e417 (Task 1 verify 1).
- `$H/decision.txt` and `$H/next.txt` equal what `decide.sh` recomputes from the run files (Task 2 verify 1).
- Adopted: the script differs from 020e417 only by the header-t1 and task-t1 blocks, in one commit; all six ADR
  consumers passed under it; N1 and N2 failed with the name counted in every T1 run; the suite and every lint pass. Not
  adopted: the script equals 020e417 (Task 2 verify 2).
- Passed: the lead passes the README gate, and the last round, run on the final committed text after the last clean
  independent read, passed the prose verdict within six rounds (Task 3 verify 1, 2 and 5).
- The jsj, idv and eq0 SUMMARYs point to this task's SUMMARY with the outcome (Task 3 verify 3).
</verification>

<success_criteria>
- The readers' own answers say why the name was counted, recorded verbatim and classified by a rule fixed before any
  run, and the fix follows that cause: the lead gives the content the readers ask for, the reader task stops counting a
  name the text explains, or both.
- The reader test still counts an unexplained name (N1 and N2), no longer counts an explained one if T1 is adopted, and
  leaves every ADR result unchanged, all shown by runs decided before they ran.
- A developer who knows Axon Framework 4 aggregates reads, in the first prose of the repository, the courses moment,
  what the usual aggregate design does with it and where it fails, and what DCB does instead, every term explained where
  it appears and every claim true to the code.
- The author gets every run, the route, the fix, every read and the final text, so the result can be audited; or, if a
  rule stops the task, the evidence for the next decision with the instrument untouched.
</success_criteria>

<output>
Create `.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md` (contents per Task 1
step 5, Task 2 step 8 and Task 3 step 7) and complete the open items of the jsj, idv and eq0 SUMMARYs (Task 3 step 8).
When the task stops early (a failed harness check, an unrunnable label or run, route `other`, T1 rejected by K0 to K4,
the round or read budget spent, the name counted in a second round), the SUMMARY records the evidence up to that point
with `outcome: not-passed`; nothing is pushed in any case.
</output>
