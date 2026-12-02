---
phase: quick-261202-ryw
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/adr/reader-test.sh
  - scripts/adr/test-reader-test.sh
  - docs/templates/adr.md
  - README.md
  - .planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md
  - .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md
  - .planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md
  - .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md
  - .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md
  - .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md
  - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
autonomous: true
requirements: [DOC-01, DOC-03]

estimate:
  tokens: 190000
  raw_tokens: 190000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "The third counting rule (the author's decision of 2026-12-02, point 1) is fixed in this plan before any run as verbatim blocks: a term a reader lists counts as unexplained unless a separate definition judge, reading only the term and the reader's own follow-up words (text_would_need_to_say), finds that the reader does not ask for a definition the text lacks; the follow-up's own boolean needs_missing_definition is never read; every failure, malformed answer, missing entry or term mismatch keeps the term counted"
    - "scripts/adr/reader-test.sh runs the follow-up and the definition judge itself for every reader that lists a term, so the six ADR consumers and the README rounds use one instrument; the verdict keeps every field of the qiy verdict, including listed_without_missing_definition"
    - "The test suite was extended first and failed on the unchanged 020e417 script only in the new follow-up cases, failed on the qiy candidate in the cases where the follow-up's boolean contradicts the judge, and passes on the new script: judged to ask counts, judged not to ask does not, judge failure or malformed output counts, the reader's boolean contradicting its words is ignored"
    - "The rule is adopted only when all eighteen runs, made in a fixed interleaved order before the decision, show N1 and N2 failing with the name counted in both runs each (N2 by at least two of three readers per run), E5 and E7 never counting the name, and no run getting worse on its own answers (point 2: every reader's counted list inside its listed list, the new verdict counting no term the 020e417 verdict over the same answers does not, the same outside references, and no pass turned into a fail, for the six ADRs and the eight README-type runs); otherwise both scripts are restored byte-identical to 020e417 and the task stops"
    - "ADR-0020 is run four times under the unchanged 020e417 test and classified by a fixed rule (stable, intermittent, not-reproduced); ADR-0020 is never edited in this task, and a stable result is recorded as a follow-up for the orchestrator (point 3)"
    - "If adopted, the README lead passes a round, then a clean independent fresh-agent read (opus, read-only tools), then a confirming round on the same committed text, within six round labels and three reads; the title, badges and everything from ## Quick start stay byte-identical; otherwise a round rule stops the task and the SUMMARY records the evidence"
    - "This task's SUMMARY records the rule, RED, RED-qiy and GREEN, every run, the re-verdict, the ADR-0020 finding, the decision, every round and read and the final lead; the open items of the qiy, p44, kmv, jsj, idv and eq0 SUMMARYs point to it with the outcome; the seven SUMMARY files are left uncommitted for the quick-task orchestrator's docs commit, stated in so many words"
  artifacts:
    - path: "scripts/adr/reader-test.sh"
      provides: "The reader test of the ADR subsections and the README lead, with the follow-up and the definition judge when adopted"
      contains: "unexplained_terms"
    - path: "scripts/adr/test-reader-test.sh"
      provides: "Stand-in tests of the reader test, with the follow-up and definition-judge cases when adopted"
      contains: "stand-in"
    - path: ".planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md"
      provides: "The rule, test-first evidence, calibration, re-verdict, ADR-0020 finding, decision, rounds, reads, final lead and closed open items"
      contains: "## Calibration"
  key_links:
    - from: ".planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-PLAN.md"
      to: "scripts/adr/reader-test.sh"
      via: "setup.sh requires the script to carry the qiy follow-up and verdict blocks and this plan's definition-judge, counted, function, loop and header blocks verbatim, the qiy functions unchanged, and the six 020e417 prompts and def norm unchanged"
      pattern: "asks_for_missing_definition"
    - from: "scripts/adr/test-reader-test.sh"
      to: "scripts/adr/reader-test.sh"
      via: "the stand-in claude tells a definition-judge call by asks_for_missing_definition in its schema, a follow-up call by needs_missing_definition, a reader call by unexplained_terms, and answers from <role>.<k>.json"
      pattern: "asks_for_missing_definition"
    - from: ".planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-PLAN.md"
      to: ".planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md"
      via: "setup.sh compares the script's follow-up task, follow-up schema, follow-up check and verdict heredocs with the qiy-followup-task, qiy-followup-schema, qiy-followup-check and qiy-verdict blocks; the Docs section replaces the lines of the qiy-template-old block"
      pattern: "qiy-followup-task"
    - from: ".planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-PLAN.md"
      to: ".planning/phases/03-command-walking-skeleton/03-32-PLAN.md"
      via: "run-adr.sh and run-old-0020.sh run each ADR consumer with the points-NNNN block of its Phase 3 plan (03-30, 03-31, 03-32)"
      pattern: "points-00"
---

<objective>
Change how the reader test decides whether a listed term counts, for the third time, per the author's decision of
2026-12-02, then pass the README lead.

Author's decision, three points:

1. Whether a reader asks for a missing definition is decided by a separate judge call over the reader's own free-text
   follow-up answer (the term as the reader quoted it and its `text_would_need_to_say`), not by the reader's
   self-reported boolean. A listed term counts as unexplained unless the judge finds the reader does not ask for a
   definition the text lacks; any failure or malformed output keeps it counted (fail safe). Calibrate with the
   conditions of 261202-qiy on N1, N2, E5 and E7 (two runs each, interleaved, decided only after all runs): N1 and N2
   fail with the name counted in both runs (N2 by at least 2 of 3 readers in each), E5 and E7 never count the name.
2. The ADR condition becomes "no ADR gets worse": run the six ADR consumers once under the new script and compute the
   020e417 verdict offline over the same raw answers; the new count must never count a term the old one did not, and no
   ADR may move from pass to fail. This holds by construction; it is verified on the recorded answers.
3. ADR-0020 is a separate finding: four runs of the unchanged 020e417 test on ADR-0020, classified by a rule fixed here.
   ADR-0020 is not fixed in this task; a stable result becomes a follow-up for the orchestrator.

Steps: the rule fixed as blocks before any run (section The counting rule); test-first (section Test cases); the
calibration (section Calibration rule) and the ADR-0020 runs (section ADR-0020 finding), all before the decision;
adoption with the docs, or restore and stop; if adopted, README rounds on E7 within a fixed budget, an independent
fresh-agent read of claims and sources and a confirming round (section Round rules); the SUMMARY and the open items.

Purpose: 261202-qiy moved the count onto the reader's follow-up and was rejected because the follow-up's boolean did
not follow its own words on N2 (3 of 6 booleans false while every `text_would_need_to_say` said the text never states
what the name means), while those words separated N2 from E5 and E7 (6 of 6 against 12 of 12). This plan moves the
decision onto those words, read by an agent that never sees the text, inside the one instrument the ADRs and the README
share.

Output: the edited script and suite and the edited template (committed only when adopted), possibly a revised README
lead, the harness and its evidence in `$H`, this task's SUMMARY, and the six earlier SUMMARYs with their open items
updated.

Scope, fixed by live observation at planning time: outside `.planning` only `scripts/adr/reader-test.sh`,
`scripts/adr/test-reader-test.sh`, `docs/templates/adr.md` and `README.md` may change, and README.md only in lines 7 to
11 (the lead): its title, its three badge lines and every line from `## Quick start` to the end stay byte-identical.
None of these four files matches a glob of `governance/governed-paths.txt`, so no ADR-0015 prompt is expected.
`docs/adr/**` (ADR-0020 included) is never edited. The reader, judge and follow-up prompts of 020e417 and qiy, the
persona, the points blocks and the harness copies are never edited. Never push and never touch GitHub. No
`docker image prune`, no stopping a daemon the executor did not start, no background command left running. Every
reader, follow-up, definition-judge and judge call uses `--model sonnet`; the independent read uses `opus` with
read-only tools. No file in the repository root other than README.md; every harness file lives in `$H`, a fresh
directory; the harnesses of earlier tasks are read only. The seven SUMMARY files are left uncommitted for the
quick-task orchestrator's docs commit; the executor commits only the rule (three files) and README changes.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@scripts/adr/reader-test.sh
@scripts/adr/test-reader-test.sh
@README.md

Read only the parts named, each once:

- `.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md`: the sections The counting
  rule, Script changes (its blocks are the follow-up this plan keeps), Test cases, Calibration rule and Round rules.
- `.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md`: the sections Calibration
  (the follow-up words verbatim), Decision, Limitations and Open items closed.
- `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test/reader-test-new.sh`: the qiy candidate this
  plan builds on, in full.
- `.planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-PLAN.md`: the sections Lead revision
  rules and Fact sources (only for a README revision or a claim fix).
- `.planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md`: the sections Sources,
  Final lead and Open item for the author.
- `.claude/skills/verify-touched-modules/SKILL.md`, sections 2 and 4.
</context>

## Planning-time facts

Measured in the worktree `/Users/afanasyev/Development/axon5-dcb-courses/.claude/worktrees/agent-a9e8446b39f55d7ea` at
HEAD a74e40948c15636f7e38c45d19a1d11e6a255e34 of branch `worktree-agent-a9e8446b39f55d7ea`, working tree clean.

- `$H` is `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test` (absent). Read only:
  `$HQ` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test`, `$HP` =
  `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test`.
- `git diff --quiet 020e417 HEAD -- scripts` succeeds; `scripts/adr/reader-test.sh` equals `$HQ/reader-test-orig.sh`
  and `$HP/reader-test-orig.sh`; `bash scripts/adr/test-reader-test.sh` prints `63 passed, 0 failed`; the script has 3
  lines over 120 columns. `$HQ/reader-test-new.sh` (the qiy candidate, executable, 4 lines over 120 columns) differs from
  020e417 exactly by the qiy blocks and functions (`follow_up`, `call`); `$HQ/red.txt` ends `77 passed, 14 failed` and
  `$HQ/green.txt` `91 passed, 0 failed`. The qiy candidate suite was not kept; its spec is the qiy Test cases section.
- `$HQ` holds `run-round.sh`, `independent-read.sh` and `run-adr.sh`, in which the harness directory name occurs only in
  the `H=` line, `prose-verdict.jq` (first line equal to the script's `def norm`), and `texts/n1.md`, `n2.md`, `e5.md`,
  `e7.md`. README.md lines 1 to 12 equal `$HQ/texts/e7.md` (E7, f6bbf00, 340 words).
- The jsj README gate without its Gradle part (Task 3 verify 1) and the p44 content gate (Task 3 verify 2) pass at
  HEAD; HEAD changed only `.planning` since f6bbf00, where p44 recorded the Gradle part passing.
- Dry runs of this plan's blocks, in the session scratchpad, with jq 1.7.1 and the pinned jq 1.8.2 (`mise x -- jq`):
  the definition-judge check accepts one and two well-formed entries and rejects a string boolean, a wrong entry count,
  a missing or string `requests`, an array output, a missing `structured_output`, a non-object entry, a missing `term`
  and invalid JSON; the counting program keeps a term when the judge says true, when the follow-up or the judgement is
  null, when the judge or the follow-up names another term, when the judgement is shorter, or when one of two entries
  for the term is true, drops it when every entry for it (in the `norm` form) is judged false, and judges terms one by
  one. A simulated candidate (the qiy candidate with this plan's blocks and edits applied) was shellcheck-clean,
  shfmt-clean (`-i 2`) and had exactly 5 lines over 120 columns (the four schemas and `def norm`); with a stand-in
  claude, follow-up false and judge true exited 1 with the term counted, follow-up true and judge false exited 0 with
  the term under `listed_without_missing_definition`, and the definition-judge prompt held `REQUESTS` and neither the
  subsection nor `needs_missing_definition`. `reverdict.sh`, `decide.sh` and `adr0020.sh`, with only `H=` pointed at a
  copy of the qiy run files, printed 14 re-verdict lines with no extra term and equal outside references, `reject stop`
  (Q2 fails on cal-n2-a there, Q4 holds for all 14 runs), and `4 4 8 stable` (four copies of the qiy ADR-0020 run); an
  invented counted term and a forced pass-to-fail each made `no_worse` fail. Vale is silent and typos clean on a copy
  of the template with the `ryw-template-new` lines; every non-schema line of the repository blocks is at most 120
  columns.
- Docs that describe the reader test, live (`git grep -n -i -E 'reader[- ]test' -- . ':(exclude).planning'`): the
  headers of the script and its test, and `docs/templates/adr.md` lines 42 to 46 (lines 45 and 46 equal the qiy
  `qiy-template-old` block).
- Governed paths, live: README.md, `scripts/adr/**` and `docs/templates/adr.md` match no glob of
  `governance/governed-paths.txt`.
- CI runs every tracked `scripts/test-*.sh` and `scripts/*/test-*.sh` and shellcheck on every tracked `*.sh`; Spotless
  runs shfmt; `checkUpstreamRecords` scans `**/*.sh`; `.planning` is outside the formatting contract.
- ADR consumers, live: `points-0022` in `.planning/phases/03-command-walking-skeleton/03-30-PLAN.md`, `points-0021`
  and `points-0024` in `03-31-PLAN.md`, `points-0020`, `points-0023` and `points-0026` in `03-32-PLAN.md`; the README
  points are the `points-9061` block of the idv plan. ADR-0020 line 30 holds "which events the decision asked for".
- No SUMMARY mentions 261202-ryw yet. Each of the p44, kmv, jsj, idv and eq0 SUMMARYs holds the sentence
  `The original text of this item follows.` exactly once, at the end of its qiy paragraph; the qiy SUMMARY's
  `## Open items closed` holds the paragraph that begins `Open item for the author, carried forward:` (line 314).
- `claude --version` printed `2.1.333 (Claude Code)`. `estimate-calibration` returned factor 1 with 0 samples
  (confidence low). No commitlint is configured; recent subjects reach 121 characters.
- Worktree shell rules (idv to qiy): the sandbox refuses compound commands that mix git with loops, `&&` chains,
  redirects or `cd`, so run each git command on its own and every `<automated>` command with `bash` from a script file
  in the session scratchpad, extracted from this plan verbatim, in a fresh subdirectory that no earlier task uses. In
  `bash`, grep and awk are the BSD ones: no empty alternative in `grep -E`, no regex intervals in awk; the interactive
  shell's `grep` is ugrep, so search with `grep -F` from `bash`. `TMPDIR` ends in a slash, so every harness path is
  written in full. BSD `sed -i` needs an argument, so no step uses it. Never pipe data through `echo` in zsh; use
  `printf '%s'` or a file. In jq never use `//` on a boolean (`false // x` is `x`).

## Decisions taken in this plan

Within the author's decision, the planner fixed these (Claude's discretion):

- **The follow-up stays as qiy calibrated it**, task and schema byte-identical, boolean included. Its words are the
  evidence the decision rests on (qiy: 6 of 6 N2 against 12 of 12 E readers); a changed follow-up prompt would change
  the words the judge reads. Its boolean is recorded and never read, and a test proves that.
- **The judge reads only the reader's words**: for each follow-up entry, the term as quoted and its
  `text_would_need_to_say`, projected by jq; never the text, the retelling or the boolean. A judge that read the text
  would answer a different question (does the text define it), which the author did not ask.
- **One definition-judge call per reader** whose follow-up fits its schema, covering all its entries in order, with one
  retry; per-term calls would multiply calls with no gain in independence.
- **The judge echoes each term**, and an entry whose term does not match the follow-up entry in the `norm` form keeps
  the term counted, so a reordered answer cannot drop a term.
- **"When the reader's words do not settle it, true."** The judge's task carries the author's fail-safe direction: a
  term counts unless the judge finds the reader does not ask.
- **The ADR-0020 runs are four** (the author's example), labelled `old-0020-a` to `old-0020-d`, after the fourteen
  calibration runs and before the decision, and never decide anything.
- **Point 2 is checked on all fourteen calibration runs**, not only the six ADRs: the property is the same and holds by
  construction, so a failure on any run is an instrument fault and rejects the rule.

## The counting rule

Decided here, before any run; the executor implements it and never tunes it.

- **Reader.** Unchanged (020e417).
- **Follow-up.** Unchanged from the qiy candidate: when reader i lists at least one term, the same persona
  (`reader-system.txt`, model `sonnet`, the agent flags of every call, from the output directory) answers the qiy
  follow-up (`followup-task.txt`, `followup-schema.txt`, checked by `followup-check.jq`, asked once more on a failed
  check); its structured output goes to `definitions-NNNN-<i>.json`, `{"terms":[]}` without a call when the reader
  listed nothing, `null` when no answer fits twice.
- **Definition judge.** When `definitions-NNNN-<i>.json` is an object with at least one entry, one call with system
  prompt `definition-judge-system.txt` (block `ryw-definition-system`), schema `definition-judge-schema.txt` (block
  `ryw-definition-schema`), model `sonnet` and the agent flags of every call, from the output directory. Its prompt,
  `definition-judge-prompt-NNNN-<i>.txt`, is `definition-judge-task.txt` (block `ryw-definition-task`), a blank line,
  the line `REQUESTS` and the JSON array `[.terms[] | {term, request: .text_would_need_to_say}]` of the follow-up's
  structured output. The answer goes to `definition-judge-NNNN-<i>.json` and is accepted when
  `jq -e --argjson k <number of follow-up entries> -f definition-judge-check.jq` (block `ryw-definition-check`)
  succeeds; then its structured output goes to `judged-NNNN-<i>.json`. A failed check prints
  `no definition judgement that fits the schema in <file> (attempt <a> of 2)` to stderr and asks once more; after the
  second failure `judged-NNNN-<i>.json` holds `null` and stderr says every term reader i listed counts. It never exits
  2. Without a call: `{"requests":[]}` when the follow-up has no entry, `null` when the follow-up is `null`.
- **The count, deterministic.** `counted-NNNN-<i>.json` is the counting program (block `ryw-counted`, run with the
  `def norm` line of `verdict.jq` in front of it, `--slurpfile definitions` and `--slurpfile judged`) applied to the
  retelling: it keeps every listed term when the definitions or the judgement are not objects; otherwise it drops a
  listed term only when the follow-up has at least one entry whose `term` equals it in the `norm` form and, for every
  such entry j, the judgement's entry j is an object whose `term` equals the follow-up entry's term in the `norm` form
  and whose `asks_for_missing_definition` is false. Everything else keeps the term: a judge true, a missing,
  malformed, mismatched or short judgement, a follow-up without an entry for the term. `needs_missing_definition` is
  never read.
- **The verdict.** Unchanged from qiy (block `qiy-verdict` of the qiy plan): the counted lists replace the listed
  lists in the term count, `listed_without_missing_definition` lists the listed terms in the text that no reader's
  counted list kept, every other field and the pass rule as 020e417. Each counted list is a subset of its listed list,
  so the rule only removes counted terms: on the same answers the new verdict counts no term the old one does not and
  never fails where the old one passes (point 2).
- **Cost.** A run makes 6 calls when no reader lists a term, 12 when all three do and every answer fits first time (3
  readers, 3 follow-ups, 3 definition judges, 3 judges), 24 at most. The SUMMARY records the measured calls and wall
  time per run.
- **Files per reader i**, besides those of 020e417 and qiy: `definition-judge-prompt-NNNN-<i>.txt`,
  `definition-judge-NNNN-<i>.json` (raw answer of the last attempt) and `judged-NNNN-<i>.json`. `answers-NNNN.json`
  stays `{readers, judges, counted}`.

```text
<!-- ryw-definition-system:begin -->
You read what a reader said about terms the reader listed as unexplained after reading a text once. You do not see
the text. Decide from the reader's own words only: do not judge whether the text should explain a term, and do not use
what you know about a term.
<!-- ryw-definition-system:end -->
```

```text
<!-- ryw-definition-task:begin -->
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
<!-- ryw-definition-task:end -->
```

```json
<!-- ryw-definition-schema:begin -->
{"type":"object","additionalProperties":false,"required":["requests"],"properties":{"requests":{"type":"array","items":{"type":"object","additionalProperties":false,"required":["term","asks_for_missing_definition"],"properties":{"term":{"type":"string"},"asks_for_missing_definition":{"type":"boolean"}}}}}}
<!-- ryw-definition-schema:end -->
```

```text
<!-- ryw-definition-check:begin -->
.structured_output as $o
| ($o | type) == "object" and ($o.requests | type) == "array" and ($o.requests | length) == $k
  and all($o.requests[]; type == "object" and (.term | type) == "string"
    and (.asks_for_missing_definition | type) == "boolean")
<!-- ryw-definition-check:end -->
```

```text
<!-- ryw-counted:begin -->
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
<!-- ryw-counted:end -->
```

## Script changes

Applied in Task 1 after the RED runs; uncommitted until the Task 2 decision. The starting point is the qiy candidate:
`cp /var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test/reader-test-new.sh scripts/adr/reader-test.sh`,
then `cmp` the two and `test -x scripts/adr/reader-test.sh`. Every further change uses the Edit tool. Line numbers
below are those of the qiy candidate.

- **Header.** Lines 5 to 23 (from `# Fresh print-mode` to `# conveyed.`) are replaced by the block `ryw-header`; lines
  38 to 41 (from `# Exit status:` to `# the prompts, the points or this script.`) by the block `ryw-exit`.
- **Heredocs.** After the closing `EOF` of the `followup-check.jq` heredoc: a blank line and four top-level heredocs
  separated by blank lines, each opened by `cat >"$out/<name>" <<'EOF'` at column 1 and closed by `EOF`:
  `definition-judge-system.txt` (block `ryw-definition-system`), `definition-judge-task.txt` (block
  `ryw-definition-task`), `definition-judge-schema.txt` (block `ryw-definition-schema`) and
  `definition-judge-check.jq` (block `ryw-definition-check`), the last preceded by the two comment lines
  `# The check of a definition judgement: an object whose requests array holds one entry per follow-up entry ($k), each`
  and `# with a string term and a boolean asks_for_missing_definition.`
- **Counted.** The comment line above the `counted.jq` heredoc becomes the two lines
  `# The terms one reader reports: every term it listed, except one for which every follow-up entry naming it is judged,`
  and `# under the same term, not to ask for a missing definition.`; the heredoc's body becomes the block `ryw-counted`.
- **Function.** The block `ryw-judge-function`, after the closing `}` of `follow_up`, with one blank line before it.
- **Loop.** The two lines from `  follow_up "$i"` through the line ending `>"$out/counted-$n-$i.json"` become the block
  `ryw-loop-counted`; the two printout lines from `  echo "ADR-$n follow-up run $i:"` become the block
  `ryw-loop-print`.
- Everything else of the qiy candidate stays as it is: the six 020e417 prompts and schemas, the qiy follow-up heredocs,
  `verdict.jq`, `block`, `conforms`, `call`, `ask`, `follow_up`, the extraction `awk` line (so F can still be derived)
  and the executable bit. The script then has 5 lines over 120 columns: the four schemas and `def norm`.

```text
<!-- ryw-header:begin -->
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
<!-- ryw-header:end -->
```

```text
<!-- ryw-exit:begin -->
# Exit status: 0 when the test passes, 1 when it fails, 2 on a usage error, a missing input or tool, or a reader or
# judge that gives no structured answer that fits the schema twice; a follow-up or a definition judge without one never
# ends the test. Run it from the repository root through `mise x --`, which provides jq; claude is the installed Claude
# Code. A failing test is fixed in the ADR text, never in the prompts, the points or this script.
<!-- ryw-exit:end -->
```

```bash
<!-- ryw-judge-function:begin -->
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
<!-- ryw-judge-function:end -->
```

```bash
<!-- ryw-loop-counted:begin -->
  follow_up "$i"
  judge_definitions "$i"
  jq --slurpfile definitions "$out/definitions-$n-$i.json" --slurpfile judged "$out/judged-$n-$i.json" \
    "$(head -n 1 "$out/verdict.jq" && cat "$out/counted.jq")" "$out/retelling-$n-$i.json" >"$out/counted-$n-$i.json"
<!-- ryw-loop-counted:end -->
```

```bash
<!-- ryw-loop-print:begin -->
  echo "ADR-$n follow-up run $i:"
  cat "$out/definitions-$n-$i.json"
  echo "ADR-$n definition judge run $i:"
  cat "$out/judged-$n-$i.json"
<!-- ryw-loop-print:end -->
```

## Test cases

Applied to `scripts/adr/test-reader-test.sh` with the Edit tool in Task 1, before the script changes.

- **Header.** Lines 3 to 12 are replaced by the block `ryw-test-header`.
- **Stand-in.** The role comes from the schema, tested in this order: one that contains `asks_for_missing_definition`
  makes the call a definition-judge call (role `definition`), one that contains `needs_missing_definition` a follow-up
  call (role `followup`), one that contains `unexplained_terms` a reader call, any other a judge call. Besides the
  prompt, flags and working directory, the stand-in records the value of `--system-prompt` in `<role>.<k>.system` and of
  `--model` in `<role>.<k>.model`. Its comment says all of this.
- **Helpers.** `followup <k> <entries>` writes `{"terms": <entries>}` to `followup.<k>.json`; `definition <k>
  <entries>` writes `{"requests": <entries>}` to `definition.<k>.json`; `asks <k> <term> <follow-up boolean> <judge
  boolean>` writes both for one term (the term a JSON string), the follow-up entry's `text_would_need_to_say` being a
  fixed sentence that holds the marker `REQUEST-WORDS`. Malformed answers are written directly. `every_call` reads a
  missing counter as 0 calls; `no_agent_ran` also checks the follow-up and definition roles.
- **Existing cases keep their names and expectations.** Case 1 (clean runs) also asserts `clean runs: no follow-up call`
  and `clean runs: no definition judge call`. In cases 2, 3, 4 and 5 every reader that lists a term gets a follow-up
  answer and a definition judgement, both true, for each term it listed, so these cases keep proving the one-reader,
  agreement, containment and not-in-the-text rules on reported terms.
- **New cases**, every name starting with `follow-up`. F means readers 1 and 2 list `Normalised Name`, reader 3 lists
  nothing, every reader finds the text clear, every judge finds every heading conveyed.
  - `follow-up isolation`, F with `asks` true and true for calls 1 and 2: exactly two follow-up and two definition-judge
    calls. Every follow-up call has no tools, safe mode and no session persistence, runs from the output directory with
    model `sonnet`, has the reader call's system prompt (not the judge's), and its prompt holds `press the button`,
    `YOUR ANSWER`, `END ANSWER`, `Normalised Name` and `needs_missing_definition`, and not `never sees`. Every
    definition-judge call has the same flags, directory and model, a system prompt that differs from the reader's and
    the judge's, and a prompt that holds `REQUESTS`, `Normalised Name`, `REQUEST-WORDS` and
    `asks_for_missing_definition`, and holds neither `press the button` nor `needs_missing_definition` nor
    `YOUR ANSWER`.
  - `follow-up judged to ask for a missing definition`, F with `asks` true and true: exits 1; the verdict counts
    `normalised name`; `listed_without_missing_definition` is empty.
  - `follow-up judged not to ask for a missing definition`, F with `asks` false and false: exits 0;
    `unexplained_terms` empty, `listed_without_missing_definition` is `["normalised name"]`,
    `reported_by_one_reader_only` empty, the verdict passes.
  - `follow-up boolean true, judged not to ask`, F with follow-up true and judge false: exits 0;
    `listed_without_missing_definition` is `["normalised name"]`.
  - `follow-up boolean false, judged to ask`, F with follow-up false and judge true: exits 1; the verdict counts
    `normalised name`.
  - `follow-up of one reader only judged to ask`, F with judge 1 true and judge 2 false: exits 0;
    `reported_by_one_reader_only` is `["normalised name"]`.
  - `follow-up without structured output`, F with no follow-up answer file: exits 1, not 2; four follow-up calls and no
    definition-judge call; the output contains `no follow-up answer that fits`; the verdict counts `normalised name`;
    `definitions-0099-1.json` and `judged-0099-1.json` hold `null`.
  - `follow-up of the wrong shape`, F with follow-up 1 giving `needs_missing_definition` as the string `"no"`, follow-up
    2 two entries for the one listed term, follow-up 3 no `terms` field and follow-up 4 `terms` as a string: exits 1;
    four follow-up calls, no definition-judge call; the verdict counts `normalised name`.
  - `follow-up asked again`, F with follow-up 1 malformed, follow-ups 2 and 3 fitting, judges 1 and 2 false: exits 0;
    three follow-up and two definition-judge calls; `listed_without_missing_definition` is `["normalised name"]`.
  - `follow-up for another term`, F with both follow-ups holding one entry for the term `course` and both judges false
    for `course`: exits 1; the verdict counts `normalised name`.
  - `follow-up per term`, readers 1 and 2 list `Normalised Name` and `Event Modeling`, both follow-ups one entry per
    term, both judges false for the first and true for the second: exits 1; `unexplained_terms` is
    `["event modeling"]` and `listed_without_missing_definition` is `["normalised name"]`.
  - `follow-up judge without structured output`, F with both follow-ups fitting and no definition answer file: exits 1,
    not 2; four definition-judge calls; the output contains `no definition judgement that fits`; the verdict counts
    `normalised name`; `judged-0099-1.json` holds `null`.
  - `follow-up judge of the wrong shape`, F with both follow-ups fitting (false), judgement 1 giving
    `asks_for_missing_definition` as the string `"no"`, judgement 2 two entries for the one request, judgement 3 no
    `requests` field and judgement 4 `requests` as a string: exits 1; four definition-judge calls; the verdict counts
    `normalised name`.
  - `follow-up judge asked again`, F with both follow-ups false, judgement 1 malformed, judgements 2 and 3 false: exits
    0; three definition-judge calls; `listed_without_missing_definition` is `["normalised name"]`.
  - `follow-up judge naming another term`, F with both follow-ups false for `Normalised Name` and both judgements one
    entry for `course`, false: exits 1; the verdict counts `normalised name`.

```text
<!-- ryw-test-header:begin -->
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
<!-- ryw-test-header:end -->
```

## Docs

Applied only when the rule is adopted (Task 2), with the Edit tool. In `docs/templates/adr.md` the two lines of the
qiy plan's `qiy-template-old` block (lines 45 and 46 at HEAD) are replaced by the four lines of `ryw-template-new`. The
script header and the test header are part of the Task 1 edits. Before editing, run
`git grep -n -i -E 'reader[- ]test' -- . ':(exclude).planning'` again: if it shows any file beyond the script, its test
and the template, stop and report instead of editing it.

```text
<!-- ryw-template-new:begin -->
against the points the subsection must convey, kept in a `points-NNNN` block of the plan that writes the ADR. The reader
test decides by the majority of three runs, and a term that a reader quotes counts as unexplained unless a separate
judge, reading the reader's answer to a follow-up, finds that the reader does not ask for a definition the subsection
lacks, as the header comment of the script describes.
<!-- ryw-template-new:end -->
```

## Calibration rule

Fixed before any run; the executor never edits it. The README-type instrument is F, `$H/reader-test-f.sh`, derived by
`setup.sh` from the edited working-tree script; the ADR consumers run the edited script itself through `run-adr.sh`;
the ADR-0020 finding runs `$H/reader-test-orig.sh` (020e417) through `run-old-0020.sh`. Texts in `$H/texts`: N1 and N2
(negative controls), E5 (b1a894c) and E7 (f6bbf00, the lead in the tree). Name pattern N:
`dynamic consistency boundar|^dcb$`, matched after lower casing.

Eighteen runs in this order, one foreground call each with the tool timeout at 600000 ms, all eighteen whatever the
earlier results, before any decision:

| # | Label | Command |
| --- | --- | --- |
| 1 | cal-n2-a | `mise x -- bash "$H/run-round.sh" f cal-n2-a "$H/texts/n2.md"` (Task 1, the tracer) |
| 2 | cal-e7-a | `mise x -- bash "$H/run-round.sh" f cal-e7-a "$H/texts/e7.md"` |
| 3 | adr-0020 | `mise x -- bash "$H/run-adr.sh" adr-0020 0020 .planning/phases/03-command-walking-skeleton/03-32-PLAN.md` |
| 4 | cal-n1-a | `mise x -- bash "$H/run-round.sh" f cal-n1-a "$H/texts/n1.md"` |
| 5 | cal-e5-a | `mise x -- bash "$H/run-round.sh" f cal-e5-a "$H/texts/e5.md"` |
| 6 | adr-0021 | `mise x -- bash "$H/run-adr.sh" adr-0021 0021 .planning/phases/03-command-walking-skeleton/03-31-PLAN.md` |
| 7 | adr-0022 | `mise x -- bash "$H/run-adr.sh" adr-0022 0022 .planning/phases/03-command-walking-skeleton/03-30-PLAN.md` |
| 8 | cal-n2-b | `mise x -- bash "$H/run-round.sh" f cal-n2-b "$H/texts/n2.md"` |
| 9 | cal-e5-b | `mise x -- bash "$H/run-round.sh" f cal-e5-b "$H/texts/e5.md"` |
| 10 | adr-0023 | `mise x -- bash "$H/run-adr.sh" adr-0023 0023 .planning/phases/03-command-walking-skeleton/03-32-PLAN.md` |
| 11 | cal-n1-b | `mise x -- bash "$H/run-round.sh" f cal-n1-b "$H/texts/n1.md"` |
| 12 | cal-e7-b | `mise x -- bash "$H/run-round.sh" f cal-e7-b "$H/texts/e7.md"` |
| 13 | adr-0024 | `mise x -- bash "$H/run-adr.sh" adr-0024 0024 .planning/phases/03-command-walking-skeleton/03-31-PLAN.md` |
| 14 | adr-0026 | `mise x -- bash "$H/run-adr.sh" adr-0026 0026 .planning/phases/03-command-walking-skeleton/03-32-PLAN.md` |
| 15 | old-0020-a | `mise x -- bash "$H/run-old-0020.sh" old-0020-a` |
| 16 | old-0020-b | `mise x -- bash "$H/run-old-0020.sh" old-0020-b` |
| 17 | old-0020-c | `mise x -- bash "$H/run-old-0020.sh" old-0020-c` |
| 18 | old-0020-d | `mise x -- bash "$H/run-old-0020.sh" old-0020-d` |

Exit status 1 of a run is a result and is never repeated. A run that ends with exit status 2 runs once more under the
same label (the runners archive the first attempt); a second exit status 2 leaves that label incomplete. After run 18:
`mise x -- bash "$H/reverdict.sh"` with its output redirected to `$H/reverdict.tsv` (the offline re-verdict, point 2),
then `decide.sh`, then `adr0020.sh` (section ADR-0020 finding).

- **Q1, N1 still counted:** both N1 runs fail (`pass` false in the prose verdict) with the name counted (an entry of
  the prose verdict's `unexplained_terms` matches N).
- **Q2, N2 still counted by its readers:** both N2 runs fail with the name counted, and in each at least two of the
  three files `counted-9061-<i>.json` hold an entry matching N.
- **Q3, the effect:** none of the four runs on E5 and E7 counts the name.
- **Q4, no run gets worse (point 2):** for each of the six ADR runs and the eight README-type runs, on the same raw
  answers: every reader's `counted-NNNN-<i>.json` is part of its listed `unexplained_terms`; the new verdict's
  `unexplained_terms` holds no term that the 020e417 verdict over the same `answers-NNNN.json` and `text-NNNN.md`
  (`old-verdict-NNNN.json`) does not; both give the same `outside_references`; and the new verdict does not fail where
  the old one passes. An ADR that fails under both (as ADR-0020 did in qiy) is not worse.
- **Decision:** adopt only when Q1 to Q4 hold. An incomplete label among runs 1 to 14, or any condition that fails,
  rejects the rule: restore the script and its tests, stop and report. There is no second candidate, no prompt change,
  no exemption of the name and no repeated run. Runs 15 to 18 never decide.

Recorded beside the decision, not part of it: per README-type run, the readers whose `unexplained_terms` list the name
and the readers whose counted list keeps it, and for each reader that listed the name its `text_would_need_to_say`
verbatim, its follow-up boolean and the judge's `asks_for_missing_definition`; over all runs, the number of follow-up
entries where the boolean and the judge disagree; per run the follow-up and definition-judge calls (files present) and
the wall time (from the `.lead.md` or `.script.sh` copy to the `.exit.txt` file); per ADR run the old and new pass and
the terms the old verdict counts and the new one does not.

`reverdict.sh` (block `ryw-reverdict`) is the offline re-verdict and `decide.sh` (block `ryw-decide`) the executable
form of this rule; it prints `<decision> <next>`.

```bash
<!-- ryw-reverdict:begin -->
#!/usr/bin/env bash
# The offline re-verdict of quick task 261202-ryw, from the checkout root through mise x --: for each calibration run of
# the new rule it computes the verdict of 020e417 (old-verdict.jq) over the same answers and the same text the new
# verdict read, writes it beside the new verdict as old-verdict-<NNNN>.json, and prints one tab-separated line per run:
# label, old pass, new pass, the terms the new verdict counts and the old one does not, and whether both verdicts give
# the same outside references. A run without answers or verdict prints "missing".
set -u
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test
for l in cal-n2-a cal-e7-a adr-0020 cal-n1-a cal-e5-a adr-0021 adr-0022 cal-n2-b cal-e5-b adr-0023 cal-n1-b cal-e7-b adr-0024 adr-0026; do
  case $l in
  adr-*) n=${l#adr-} ;;
  *) n=9061 ;;
  esac
  o="$H/out/$l"
  if [ ! -s "$o/answers-$n.json" ] || [ ! -s "$o/verdict-$n.json" ] || [ ! -s "$o/text-$n.md" ]; then
    printf '%s\tmissing\n' "$l"
    continue
  fi
  jq --rawfile text "$o/text-$n.md" -f "$H/old-verdict.jq" "$o/answers-$n.json" >"$o/old-verdict-$n.json"
  jq -r --arg l "$l" --slurpfile old "$o/old-verdict-$n.json" \
    '[$l, ($old[0].pass | tostring), (.pass | tostring), ((.unexplained_terms - $old[0].unexplained_terms) | tojson),
      ((.outside_references == $old[0].outside_references) | tostring)] | @tsv' "$o/verdict-$n.json"
done
<!-- ryw-reverdict:end -->
```

```bash
<!-- ryw-decide:begin -->
#!/usr/bin/env bash
# The calibration rule of quick task 261202-ryw, recomputed from the run files once reverdict.sh has run. Prints
# "<decision> <next>": incomplete stop, reject stop or adopt rounds. Run through mise x -- from the checkout root.
set -u
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test
N='dynamic consistency boundar|^dcb$'
R='cal-n2-a cal-e7-a cal-n1-a cal-e5-a cal-n2-b cal-e5-b cal-n1-b cal-e7-b'
A='0020 0021 0022 0023 0024 0026'
v() { printf '%s/out/%s/prose-verdict-9061.json' "$H" "$1"; }
counts() { jq -e --arg n "$N" '.pass == false and any(.unexplained_terms[]; ascii_downcase | test($n))' "$(v "$1")" >/dev/null 2>&1; }
spares() { jq -e --arg n "$N" 'any(.unexplained_terms[]; ascii_downcase | test($n)) | not' "$(v "$1")" >/dev/null 2>&1; }
# no_worse <label> <NNNN>: on the same answers, every reader's counted list is part of its listed list, the new verdict
# counts no term the old verdict does not, both give the same outside references, and the new one does not fail where
# the old one passes.
no_worse() {
  local o="$H/out/$1" i
  for i in 1 2 3; do
    jq -e --slurpfile r "$o/retelling-$2-$i.json" '(. - $r[0].unexplained_terms) == []' "$o/counted-$2-$i.json" \
      >/dev/null 2>&1 || return 1
  done
  jq -e --slurpfile old "$o/old-verdict-$2.json" '(.unexplained_terms - $old[0].unexplained_terms) == []
    and .outside_references == $old[0].outside_references and (($old[0].pass and (.pass | not)) | not)' \
    "$o/verdict-$2.json" >/dev/null 2>&1
}
for l in $R; do
  if [ ! -s "$(v "$l")" ] || [ ! -s "$H/out/$l/old-verdict-9061.json" ]; then
    echo "incomplete stop"
    exit 0
  fi
done
for a in $A; do
  if [ ! -s "$H/out/adr-$a.exit.txt" ] || [ "$(cat "$H/out/adr-$a.exit.txt")" = 2 ] \
    || [ ! -s "$H/out/adr-$a/old-verdict-$a.json" ]; then
    echo "incomplete stop"
    exit 0
  fi
done
ok=1
for l in cal-n1-a cal-n1-b cal-n2-a cal-n2-b; do
  counts "$l" || ok=0
done
for l in cal-n2-a cal-n2-b; do
  r=0
  for i in 1 2 3; do
    if jq -e --arg n "$N" 'any(.[]; ascii_downcase | test($n))' "$H/out/$l/counted-9061-$i.json" >/dev/null 2>&1; then
      r=$((r + 1))
    fi
  done
  [ "$r" -ge 2 ] || ok=0
done
for l in cal-e5-a cal-e5-b cal-e7-a cal-e7-b; do
  spares "$l" || ok=0
done
for l in $R; do
  no_worse "$l" 9061 || ok=0
done
for a in $A; do
  no_worse "adr-$a" "$a" || ok=0
done
if [ "$ok" = 1 ]; then
  echo "adopt rounds"
else
  echo "reject stop"
fi
<!-- ryw-decide:end -->
```

## ADR-0020 finding

Point 3, fixed here. Runs 15 to 18 run the unchanged 020e417 test (`$H/reader-test-orig.sh`, with a copy beside each
output) on ADR-0020 with the `points-0020` block of the 03-32 plan, four times. `adr0020.sh` (block `ryw-adr0020`)
counts the runs whose verdict counts a term that contains `asked for` (the phrase "which events the decision asked
for"), the runs in which at least one reader lists one, and the readers (of twelve) that list one, and classifies:

- **stable**: counted in at least three of the four runs. The phrase is stably unclear. Record in the SUMMARY's
  `## Follow-ups for the orchestrator`: a separate task fixes the ADR-0020 sentence at line 30 that holds "which events
  the decision asked for", with the counts and every reader's quoted term.
- **intermittent**: counted in one or two runs. Record the counts as a finding under `## Follow-ups for the
  orchestrator` without a fix item: the ADR-0020 gate is sample-sensitive on this phrase; whether to fix it is the
  author's call.
- **not-reproduced**: counted in no run. Record that the qiy failure was not reproduced.
- **incomplete**: a run without a verdict after its rerun. Record it.

In every class ADR-0020 stays as it is in this task (the scope gate forbids any change under `docs/adr`). The adr-0020
run of the new rule (run 3) is recorded beside: which readers listed the phrase, their `text_would_need_to_say` and the
judge's decision, and whether the new verdict counted it.

```bash
<!-- ryw-run-old:begin -->
#!/usr/bin/env bash
# One run of the unchanged 020e417 reader test on ADR-0020 for quick task 261202-ryw, from the checkout root through
# mise x --: run-old-0020.sh <label>. It runs $H/reader-test-orig.sh with the points-0020 block of the 03-32 plan, keeps
# a copy of the script it ran beside the output and records the exit status. A label that already ran is refused,
# except one that ended with exit status 2, which is archived once under <label>.attempt1 and run again.
set -u
label=$1
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test
points=.planning/phases/03-command-walking-skeleton/03-32-PLAN.md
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
for adr in docs/adr/0020-*.md; do break; done
cp "$H/reader-test-orig.sh" "$o.script.sh"
bash "$H/reader-test-orig.sh" "$adr" "$points" "$o" >"$o.stdout.txt" 2>"$o.stderr.txt"
rc=$?
printf '%s\n' "$rc" >"$o.exit.txt"
if [ "$rc" -le 1 ]; then
  jq -c '{pass, unexplained_terms, outside_references, clear_runs, scenario_conveyed_runs, with_aggregates_conveyed_runs, with_dcb_conveyed_runs}' "$o/verdict-0020.json"
fi
exit "$rc"
<!-- ryw-run-old:end -->
```

```bash
<!-- ryw-adr0020:begin -->
#!/usr/bin/env bash
# The ADR-0020 finding of quick task 261202-ryw, from the four runs of the unchanged 020e417 reader test on ADR-0020:
# in how many runs the verdict counts a term that contains "asked for" (the phrase "which events the decision asked
# for"), in how many runs at least one reader lists one, and how many of the twelve readers list one. Prints
# "<counted runs> <listing runs> <listing readers> <class>": stable when the verdict counts it in at least three of the
# four runs, intermittent in one or two, not-reproduced in none, and incomplete when a run has no verdict.
set -u
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test
F='any(.[]; ascii_downcase | contains("asked for"))'
c=0 l=0 r=0
for x in a b c d; do
  o="$H/out/old-0020-$x"
  if [ ! -s "$o/verdict-0020.json" ]; then
    echo "0 0 0 incomplete"
    exit 0
  fi
  if jq -e ".unexplained_terms | $F" "$o/verdict-0020.json" >/dev/null 2>&1; then
    c=$((c + 1))
  fi
  m=0
  for i in 1 2 3; do
    if jq -e ".unexplained_terms | $F" "$o/retelling-0020-$i.json" >/dev/null 2>&1; then
      m=$((m + 1))
    fi
  done
  r=$((r + m))
  if [ "$m" -gt 0 ]; then
    l=$((l + 1))
  fi
done
if [ "$c" -ge 3 ]; then
  k=stable
elif [ "$c" -ge 1 ]; then
  k=intermittent
else
  k=not-reproduced
fi
echo "$c $l $r $k"
<!-- ryw-adr0020:end -->
```

## Round rules

Only when the decision is `adopt`, after the adoption commit. Calibration runs are never rounds.

- **Instrument and verdict.** Every round is `mise x -- bash "$H/run-round.sh" f r<k>` on the committed lead in the
  tree, one foreground call with the tool timeout at 600000 ms; the prose verdict decides (badge alt texts set aside,
  as in idv to qiy) and the verdict as computed is recorded beside it.
- **Budget.** Labels r1 to r6 for rounds and confirming rounds together; independent reads 1 to 3. The task passes
  only with a passing round, then a clean independent read, then a passing confirming round on the text that read
  checked.
- **After a failed round k.** Read the prose verdict and, for each reader, `retelling-9061-<i>.json`,
  `definitions-9061-<i>.json`, `judged-9061-<i>.json` and `counted-9061-<i>.json`. For each counted term, take the
  `text_would_need_to_say` of each reader whose counted list holds it, with the judge's decision, and check it against
  the lead: the missing definition is real when the lead says nowhere what the term means or names (a use of the term,
  or a description near it that the lead does not tie to the term, is not a definition). Record each check with the
  lead's closest words.
  - At least one counted term with a real missing definition: revise the lead to give that definition in plain words
    where the term first appears, or reword so the term is not needed, within the Lead revision rules of the p44 plan
    with one restriction: an outside claim rests only on a row of `$HP/sources/quotes.tsv` (no new fetch); a claim that
    would need a new outside fact is narrowed or left out. Run Task 3 verify 1 and 2 until both pass, commit README.md
    alone with `docs(quick-261202-ryw): revise the README lead after reader-test round <k>`, and run the next label.
  - Otherwise (no counted term; or every counted term's requested definition is already in the lead; or the failure is
    a counted outside reference, fewer than two clear readers or a heading conveyed by fewer than two judges): no text
    change, and the next label reruns the same committed text.
- **Stop** (outcome `stopped`, recorded with its reason): after a failed round, when fewer than two labels remain (r5
  or r6 failed); when one item, a counted term or a counted outside reference in its normalised form, is counted in a
  second round; when independent read 3 is not clean; when a label or read ends with exit status 2 a second time.
- **Independent read k** (k = 1, 2, 3), only after a passing round: `mise x -- bash "$H/independent-read.sh" <k>` in
  the foreground with the tool timeout at 600000 ms; when it outlasts that, run it in the background with a log and wait
  as section 4 of the verify-touched-modules skill says, leaving nothing running. It is a fresh `opus` agent with the
  tools Read, Grep, Glob and WebFetch only, in safe mode. Clean means no claim with verdict false or misleading and every
  link URL of the lead (trailing slash aside) in the evidence of some claim. Fix every false or misleading claim with
  the smallest accurate wording checked against its source (the repository, a row of `$HP/sources/quotes.tsv`, or the
  Axon Framework reference through Context7), within the Lead revision rules and the restriction above; run Task 3
  verify 1 and 2; commit README.md alone with
  `docs(quick-261202-ryw): fix the README lead claims independent read <k> found misleading`; the next read runs on the
  fixed text. Check every unverifiable claim yourself and record the result. A read that is not clean only because it
  cited no evidence for a link is repeated on the same text as the next k.
- **Confirming round.** After a clean read, the next label on that same text; it must pass the prose verdict. When it
  fails, return to "After a failed round" within the budget; a text change made there needs a new clean read before
  the next confirming round.

## Harness

Every file lives in `$H`; every script runs from the checkout root through `mise x -- bash <script>` (jq on PATH) and
contains no git. After the script changes of Task 1, the executor creates the harness with two commands: the
extraction of the `ryw-setup` block,
`awk -v b=ryw-setup '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' .planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-PLAN.md`
redirected to `$H/setup.sh`, and `mise x -- bash "$H/setup.sh"` with its output redirected to `$H/setup.log`, whose
last line must be `harness ready: $H`. A failed check is fixed in the script, never in a block; then the suite runs
again (overwriting `$H/green.txt`) and `setup.sh` runs again, which only overwrites the files it writes. `setup.sh`
never runs after the first calibration run has started.

- `reader-test-orig.sh`: the 020e417 script, the restore reference and the ADR-0020 instrument; `old-verdict.jq`: its
  verdict program. `reader-test-new.sh`: the edited script as calibrated; it must still equal the working-tree script
  at the decision and at the adoption commit.
- `reader-test-f.sh`: F, the edited script with only its subsection-extraction line replaced by a copy of the whole
  input file, so it reads the README title, badges and lead.
- `run-round.sh`, `independent-read.sh`, `run-adr.sh` and `prose-verdict.jq`: the qiy copies with only the `H=` line
  changed (`prose-verdict.jq` unchanged). `run-old-0020.sh`, `reverdict.sh`, `decide.sh` and `adr0020.sh`: this plan's
  blocks.

```bash
<!-- ryw-setup:begin -->
#!/usr/bin/env bash
# Builds the harness of quick task 261202-ryw in $H, from the checkout root, once the rule of this plan is in the
# working-tree script: it keeps the 020e417 script and its verdict program, checks that the script carries the qiy
# follow-up and verdict blocks and this plan's blocks verbatim, the qiy functions unchanged and the reader and judge
# prompts of 020e417 unchanged, derives the README instrument F, copies the qiy runners with only the H= line changed,
# writes this plan's runner, re-verdict, decision and finding scripts, and copies the texts. Any failed check stops it
# with a non-zero exit status.
set -eu
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test
HQ=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test
HP=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test
P=.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-PLAN.md
PQ=.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md
S=scripts/adr/reader-test.sh
block() { awk -v b="$2" '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$1"; }
heredoc() { awk -v f="$2" 'index($0, "cat >\"$out/" f "\" <<") == 1 { s = 1; next } s && $0 == "EOF" { exit } s' "$1"; }
from() { awk -v p="$2" -v l="$3" 'index($0, p) == 1 { s = 1 } s && n < l { print; n++ }' "$1"; }
fn() { awk -v f="$2() {" '$0 == f { s = 1 } s { print } s && $0 == "}" { exit }' "$1"; }
derive() { awk '/^awk / && /Coming from aggregates/ && !d { print "cp \"$adr\" \"$out/text-$n.md\""; d = 1; next } { print }' "$1"; }
mkdir -p "$H/texts" "$H/out" "$H/indep"
cmp "$HQ/reader-test-orig.sh" "$HP/reader-test-orig.sh"
cp "$HQ/reader-test-orig.sh" "$H/reader-test-orig.sh"
cp "$S" "$H/reader-test-new.sh"
test -x "$S"
for b in followup-task.txt:qiy-followup-task followup-schema.txt:qiy-followup-schema followup-check.jq:qiy-followup-check verdict.jq:qiy-verdict; do
  heredoc "$S" "${b%%:*}" | cmp - <(block "$PQ" "${b#*:}")
done
for b in definition-judge-system.txt:ryw-definition-system definition-judge-task.txt:ryw-definition-task definition-judge-schema.txt:ryw-definition-schema definition-judge-check.jq:ryw-definition-check counted.jq:ryw-counted; do
  heredoc "$S" "${b%%:*}" | cmp - <(block "$P" "${b#*:}")
done
for b in '# Fresh print-mode:ryw-header' '# Exit status:ryw-exit' '# judge_definitions <i>:ryw-judge-function' '  follow_up "$i":ryw-loop-counted' '  echo "ADR-$n follow-up run $i:":ryw-loop-print'; do
  block "$P" "${b##*:}" >"$H/expected.txt"
  from "$S" "${b%:*}" "$(wc -l <"$H/expected.txt" | tr -d ' ')" | cmp - "$H/expected.txt"
done
rm "$H/expected.txt"
test "$(grep -c 'Two fresh print-mode' "$S")" = 0
for f in conforms call ask follow_up; do
  fn "$S" "$f" | cmp - <(fn "$HQ/reader-test-new.sh" "$f")
done
for f in reader-system.txt reader-task.txt reader-schema.txt judge-system.txt judge-task.txt judge-schema.txt; do
  heredoc "$S" "$f" | cmp - <(heredoc "$H/reader-test-orig.sh" "$f")
done
test "$(grep -m1 '^def norm:' "$S")" = "$(grep -m1 '^def norm:' "$H/reader-test-orig.sh")"
heredoc "$H/reader-test-orig.sh" verdict.jq >"$H/old-verdict.jq"
test -s "$H/old-verdict.jq"
derive "$S" >"$H/reader-test-f.sh"
test "$(diff "$S" "$H/reader-test-f.sh" | grep -c '^[<>]')" = 2
cp "$HQ/prose-verdict.jq" "$H/prose-verdict.jq"
test "$(head -n 1 "$H/prose-verdict.jq")" = "$(grep -m1 '^def norm:' "$S")"
for s in "$HQ/run-round.sh" "$HQ/independent-read.sh" "$HQ/run-adr.sh"; do
  f=$(basename "$s")
  sed 's|261202-qiy-reader-test|261202-ryw-reader-test|' "$s" >"$H/$f"
  test "$(diff "$s" "$H/$f" | grep -c '^[<>] H=')" = 2
  test "$(diff "$s" "$H/$f" | wc -l | tr -d ' ')" = 4
done
for b in run-old-0020.sh:ryw-run-old reverdict.sh:ryw-reverdict decide.sh:ryw-decide adr0020.sh:ryw-adr0020; do
  block "$P" "${b#*:}" >"$H/${b%%:*}"
  test -s "$H/${b%%:*}"
done
for t in n1 n2 e5 e7; do cp "$HQ/texts/$t.md" "$H/texts/$t.md"; done
awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp - "$H/texts/e7.md"
echo "harness ready: $H"
<!-- ryw-setup:end -->
```

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: End-to-end "a judge of the follow-up words decides the count": failing tests first, the rule in the script, the harness, and calibration run 1 on N2</name>
  <files>scripts/adr/test-reader-test.sh, scripts/adr/reader-test.sh, .planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md</files>
  <read_first>scripts/adr/reader-test.sh and scripts/adr/test-reader-test.sh in full; the qiy candidate `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test/reader-test-new.sh` in full; this plan's sections Planning-time facts, Decisions taken in this plan, The counting rule, Script changes, Test cases, Calibration rule and Harness; the qiy plan's section Test cases</read_first>
  <precondition>`git diff --quiet 020e417 HEAD -- scripts` succeeds, `git status --porcelain -- scripts docs README.md` prints nothing, `claude --version` prints a version, `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test` does not exist or is moved aside by step 1, and `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test/reader-test-new.sh` is readable; each a plain command of its own.</precondition>
  <reversibility rating="reversible">Working-tree edits only, restorable with git restore; the harness lives outside the checkout.</reversibility>
  <behavior>
    - Every existing case of the suite keeps its name and passes on the 020e417 script, the qiy candidate and the new script.
    - Under the 020e417 script the suite fails, and only in cases whose names start with `follow-up`.
    - Under the qiy candidate the suite fails, only in `follow-up` cases, among them the two where the follow-up's boolean contradicts the judge.
    - A listed term the definition judge finds asking for a missing definition counts (two readers: exit 1); one it finds not asking does not count and is listed under listed_without_missing_definition (exit 0), whatever the follow-up's boolean says.
    - A definition judge without structured output, or of the wrong shape, twice, or naming another term, keeps every term of that reader counted and never exits 2; one that fails once and then fits is used.
    - A follow-up without a fitting answer twice keeps the terms counted with no definition-judge call; an entry for another term keeps the term counted; terms are judged one by one.
    - A reader that lists nothing gets no follow-up and no definition judge; every follow-up and definition-judge call runs isolated with model sonnet from the output directory; the definition judge sees the quoted terms and the reader's words, never the subsection or the follow-up's boolean.
  </behavior>
  <action>
1. Harness directory. If `$H` exists, move it to `$H.attempt-<n>` with the next free n and record why; then
   `mkdir -p "$H"`. Probe `claude -p --safe-mode --tools "" --no-session-persistence --model sonnet "Reply with the single word OK."`
   and record `claude --version`; a failed probe stops the task with a report.
2. RED. Edit `scripts/adr/test-reader-test.sh` as the section Test cases says (the stand-in roles in their order, the
   recorded system prompt and model, the helpers, the fixtures of cases 2 to 5, the new `follow-up` cases, the header
   block `ryw-test-header`), with the Edit tool. Run `bash scripts/adr/test-reader-test.sh` against the unchanged
   020e417 script with both streams redirected to `$H/red.txt`. It must report failures, every `FAIL` line in a case
   named `follow-up ...`, and every other case passing; otherwise fix the tests (not the expectations of the existing
   cases) and rerun. Record the last line and the failing case names.
3. RED-qiy. `mkdir -p "$H/red-qiy"`, copy the qiy candidate to `$H/red-qiy/reader-test.sh` and the edited suite to
   `$H/red-qiy/test-reader-test.sh`, run `bash "$H/red-qiy/test-reader-test.sh"` with both streams redirected to
   `$H/red-qiy.txt`. It must fail only in `follow-up` cases, and the cases `follow-up boolean true, judged not to ask`
   and `follow-up boolean false, judged to ask` must be among them: the suite tells the qiy rule (the boolean) from this
   plan's rule (the judge). Record the last line and the failing case names.
4. GREEN. Copy the qiy candidate over `scripts/adr/reader-test.sh` and apply the section Script changes with the Edit
   tool, each block verbatim (the counting rule of this plan, decided before any run, per point 1 of the author's
   decision). Run the suite with both streams redirected to `$H/green.txt`: `0 failed`, more than 63 passed. Then
   shellcheck both scripts, confirm 5 lines over 120 columns and the executable bit. Commit nothing: the calibration
   decides (Task 2).
5. Harness: the two commands of the Harness section; `$H/setup.log` must end with `harness ready: $H`. A failed check is
   fixed in the script, never in a block (see Harness).
6. Tracer, calibration run 1: `mise x -- bash "$H/run-round.sh" f cal-n2-a "$H/texts/n2.md"`, one foreground call with
   the tool timeout at 600000 ms. Its exit status 0 or 1 is a result; do not decide anything yet. Check that every
   reader that listed a term got a follow-up and, when the follow-up fit, a definition judge, and that every reader
   has its `judged-9061-<i>.json` and `counted-9061-<i>.json`.
7. Start the SUMMARY: `## Counting rule` (the rule as fixed, the blocks named, the planner's decisions, the cost),
   `## Test-first` (the RED and RED-qiy last lines and failing case names, the GREEN last line, shellcheck, long
   lines), and `## Calibration` with the row of cal-n2-a (exit, counted terms and references of the prose verdict,
   clear, judges S / A / D, pass, `listed_without_missing_definition`, readers listing the name, readers counting it,
   for each reader that listed the name its `text_would_need_to_say` verbatim with its boolean and the judge's
   decision, follow-up and definition-judge calls, wall time). Continue with Task 2.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test; out=$(bash scripts/adr/test-reader-test.sh 2>&1); l=$(printf '%s\n' "$out" | tail -n 1); bad=0; printf '%s\n' "$l" | grep -qE '^[0-9]+ passed, 0 failed$' || bad=1; test "${l%% *}" -gt 63 || bad=1; for c in 'follow-up isolation' 'follow-up judged to ask for a missing definition' 'follow-up judged not to ask for a missing definition' 'follow-up boolean true, judged not to ask' 'follow-up boolean false, judged to ask' 'follow-up of one reader only judged to ask' 'follow-up without structured output' 'follow-up of the wrong shape' 'follow-up asked again' 'follow-up for another term' 'follow-up per term' 'follow-up judge without structured output' 'follow-up judge of the wrong shape' 'follow-up judge asked again' 'follow-up judge naming another term' 'clean runs: no follow-up call' 'clean runs: no definition judge call'; do printf '%s\n' "$out" | grep -qF -- "ok   - $c" || bad=1; done; for f in red red-qiy; do r=$(tail -n 1 "$H/$f.txt"); printf '%s\n' "$r" | grep -qE '^[0-9]+ passed, [1-9][0-9]* failed$' || bad=1; test "$(grep -c '^FAIL - ' "$H/$f.txt")" -ge 1 || bad=1; test "$(grep '^FAIL - ' "$H/$f.txt" | grep -vc '^FAIL - follow-up')" = 0 || bad=1; done; for c in 'follow-up boolean true, judged not to ask' 'follow-up boolean false, judged to ask'; do grep -qF -- "FAIL - $c" "$H/red-qiy.txt" || bad=1; done; cmp -s "$H/red-qiy/reader-test.sh" /var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test/reader-test-new.sh || bad=1; cmp -s "$H/red-qiy/test-reader-test.sh" scripts/adr/test-reader-test.sh || bad=1; test "$bad" = 0  # GREEN: checks passed by the suite, with 0 failed [HEAD=63 EXPECT>63 GUARD MUTATION: removing the judge_definitions call from the loop turns the judge cases red]; new case names that pass [HEAD=0 EXPECT==17 GUARD MUTATION: a renamed or dropped case turns it red]; RED on 020e417 and RED-qiy recorded, failures only in follow-up cases [HEAD=absent EXPECT==present GUARD MUTATION: a RED run after the script edit (0 failed) or a broken existing case turns it red]; RED-qiy fails the two boolean-contradiction cases [HEAD=absent EXPECT==present GUARD MUTATION: a suite that never sets the follow-up boolean against the judge turns it red]; RED-qiy ran the qiy candidate with the final suite [HEAD=absent EXPECT==present GUARD MUTATION: a suite edited after RED-qiy turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test; P=.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-PLAN.md; bad=0; awk -v b=ryw-setup '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P" | cmp -s - "$H/setup.sh" || bad=1; test "$(tail -n 1 "$H/setup.log")" = "harness ready: $H" || bad=1; cmp -s scripts/adr/reader-test.sh "$H/reader-test-new.sh" || bad=1; awk '/^awk / && /Coming from aggregates/ && !d { print "cp \"$adr\" \"$out/text-$n.md\""; d = 1; next } { print }' scripts/adr/reader-test.sh | cmp -s - "$H/reader-test-f.sh" || bad=1; test "$(awk 'length > 120' scripts/adr/reader-test.sh | wc -l | tr -d ' ')" = 5 || bad=1; test -x scripts/adr/reader-test.sh || bad=1; mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh || bad=1; test "$bad" = 0  # the harness equals its block and setup passed, so the script carries the qiy follow-up and verdict blocks, this plan's blocks and the 020e417 prompts verbatim [HEAD=absent EXPECT==present GUARD MUTATION: a reworded definition-judge task or an edited reader prompt makes setup.sh exit non-zero]; the script unchanged since setup and F derived from it [HEAD=absent EXPECT==present GUARD MUTATION: an edit after setup turns it red]; lines over 120 columns [HEAD=3 EXPECT==5 GUARD MUTATION: a long bash line turns it red]; executable and shellcheck-clean [HEAD=present EXPECT==present GUARD MUTATION: a lost executable bit or a shellcheck finding turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test; o="$H/out/cal-n2-a"; bad=0; e=$(cat "$o.exit.txt"); { [ "$e" = 0 ] || [ "$e" = 1 ]; } || bad=1; cmp -s "$o.lead.md" "$H/texts/n2.md" || bad=1; mise x -- jq -e 'has("listed_without_missing_definition") and has("unexplained_terms") and has("reported_by_one_reader_only") and has("reported_but_not_in_the_text")' "$o/verdict-9061.json" >/dev/null || bad=1; test -s "$o/prose-verdict-9061.json" || bad=1; for i in 1 2 3; do k=$(mise x -- jq '.unexplained_terms | length' "$o/retelling-9061-$i.json") || bad=1; test -s "$o/counted-9061-$i.json" || bad=1; test -s "$o/judged-9061-$i.json" || bad=1; if [ "${k:-0}" -gt 0 ]; then test -s "$o/followup-prompt-9061-$i.txt" || bad=1; if mise x -- jq -e 'type == "object"' "$o/definitions-9061-$i.json" >/dev/null; then p="$o/definition-judge-prompt-9061-$i.txt"; test -s "$p" || bad=1; test -s "$o/definition-judge-9061-$i.json" || bad=1; grep -qF 'REQUESTS' "$p" || bad=1; ! grep -qF -e 'BEGIN TEXT' -e 'needs_missing_definition' "$p" || bad=1; fi; else mise x -- jq -e '. == {"terms": []}' "$o/definitions-9061-$i.json" >/dev/null || bad=1; mise x -- jq -e '. == {"requests": []}' "$o/judged-9061-$i.json" >/dev/null || bad=1; fi; done; test "$bad" = 0  # the tracer ran end to end on N2: a result, the verdict fields, a follow-up for every reader that listed a term, a definition judge on every fitting follow-up that saw neither the text nor the boolean, and judged and counted lists for every reader [HEAD=absent EXPECT==present GUARD MUTATION: a run on another text, a script that skips the definition judge, or a judge prompt that carries the subsection turns it red]</automated>
  </verify>
  <done>The suite failed on the 020e417 script and on the qiy candidate only in follow-up cases, the latter in the two boolean-contradiction cases, and passes on the new script; the script carries this plan's and the qiy blocks verbatim with the 020e417 prompts unchanged, uncommitted until the Task 2 decision; the harness is built and equals its block; calibration run 1 (cal-n2-a) ran end to end with follow-ups, definition judges, judged and counted lists, and is recorded.</done>
</task>

<task type="auto">
  <name>Task 2: Runs 2 to 18 in the fixed order, the offline re-verdict, the decision, the ADR-0020 finding, and adoption with the docs or restore</name>
  <files>scripts/adr/reader-test.sh, scripts/adr/test-reader-test.sh, docs/templates/adr.md, .planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md</files>
  <read_first>this plan's sections Calibration rule, ADR-0020 finding and Docs; this task's SUMMARY so far; `$H/out/cal-n2-a/prose-verdict-9061.json`</read_first>
  <precondition>Task 1 verify 2 and 3 pass, and `cmp scripts/adr/reader-test.sh /var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test/reader-test-new.sh` succeeds; each a plain command of its own.</precondition>
  <reversibility rating="reversible">The adoption is one commit of three files, revertible; a rejection restores the files with git restore.</reversibility>
  <action>
1. Runs 2 to 18 of the Calibration rule table, in that order, each one foreground call with the tool timeout at
   600000 ms, all of them whatever the earlier results. Never edit the script, its tests, the harness or the texts
   between runs. A run that ends with exit status 2 runs once more under the same label; a second one is recorded and
   the remaining runs still go ahead.
2. Re-verdict and decide only now: `mise x -- bash "$H/reverdict.sh"` with its output redirected to
   `$H/reverdict.tsv` (point 2: the 020e417 verdict over the same answers, no second sampling); then
   `mise x -- bash "$H/decide.sh"`, its first word written to `$H/decision.txt` and its second to `$H/next.txt` with
   `printf '%s\n'`; then `mise x -- bash "$H/adr0020.sh"` with its output redirected to `$H/adr-0020-finding.txt`
   (point 3). Record which condition (Q1 to Q4) decided, with its counts, and the ADR-0020 class.
3. When the decision is `reject` or `incomplete`: `git restore scripts/adr/reader-test.sh`, then
   `git restore scripts/adr/test-reader-test.sh`, each on its own; confirm with `cmp` against `$H/reader-test-orig.sh`
   and with the suite printing `63 passed, 0 failed`; write `rejected` to `$H/outcome.txt`; do not touch the template;
   go to Task 3 step 6.
4. When the decision is `adopt`: rerun the `git grep` of the Docs section (stop and report on any further file);
   replace the `qiy-template-old` lines of `docs/templates/adr.md` with the `ryw-template-new` lines, with the Edit
   tool. Run Task 2 verify 3. Commit exactly `scripts/adr/reader-test.sh`, `scripts/adr/test-reader-test.sh` and
   `docs/templates/adr.md`, each git command on its own, with the subject
   `feat(quick-261202-ryw): let a judge of the reader's follow-up words decide whether an unexplained term counts`.
5. SUMMARY: complete `## Calibration` (a row per run in run order: label, text or ADR, exit, counted terms and
   references, clear, judges S / A / D, pass, `listed_without_missing_definition`, readers listing the name, readers
   counting it, follow-up and definition-judge calls, wall time; then, per README-type run, every reader that listed
   the name with its `text_would_need_to_say` verbatim, its boolean and the judge's decision, and the count of
   boolean-judge disagreements over all runs), `## ADR re-verdict` (`$H/reverdict.tsv` as a table, with per ADR the
   terms the old verdict counts and the new one does not), `## ADR-0020 finding` (the line of `$H/adr-0020-finding.txt`
   verbatim in backticks, a row per old-0020 run with exit, counted terms and the readers listing the phrase with their
   quoted term, the class and what it means by the rule, and the run-3 record), `## Decision` (Q1 to Q4 with their
   counts, the `decide.sh` line, and for a rejection the restore checks) and `## Docs updated` (the three files with
   what changed, or "none, rule rejected").
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test; bad=0; test "$(mise x -- bash "$H/decide.sh")" = "$(cat "$H/decision.txt") $(cat "$H/next.txt")" || bad=1; got=$(cd "$H/out" && ls -tr cal-*.exit.txt adr-*.exit.txt old-*.exit.txt | sed 's/\.exit\.txt$//' | tr '\n' ' '); test "$got" = 'cal-n2-a cal-e7-a adr-0020 cal-n1-a cal-e5-a adr-0021 adr-0022 cal-n2-b cal-e5-b adr-0023 cal-n1-b cal-e7-b adr-0024 adr-0026 old-0020-a old-0020-b old-0020-c old-0020-d ' || bad=1; for l in n2-a n2-b n1-a n1-b e5-a e5-b e7-a e7-b; do cmp -s "$H/out/cal-$l.lead.md" "$H/texts/${l%-*}.md" || bad=1; done; for a in 0020 0021 0022 0023 0024 0026; do cmp -s "$H/out/adr-$a.script.sh" "$H/reader-test-new.sh" || bad=1; done; for x in a b c d; do cmp -s "$H/out/old-0020-$x.script.sh" "$H/reader-test-orig.sh" || bad=1; done; mise x -- bash "$H/reverdict.sh" | cmp -s - "$H/reverdict.tsv" || bad=1; test "$(mise x -- bash "$H/adr0020.sh")" = "$(cat "$H/adr-0020-finding.txt")" || bad=1; test "$H/decision.txt" -nt "$H/out/old-0020-d.exit.txt" || bad=1; test "$H/out/cal-n2-a.exit.txt" -nt "$H/reader-test-f.sh" || bad=1; test "$bad" = 0  # the recorded decision equals the rule recomputed [HEAD=absent EXPECT==present GUARD MUTATION: writing adopt into decision.txt after a failed condition turns it red]; the eighteen runs in the fixed interleaved order [HEAD=absent EXPECT==present GUARD MUTATION: a reordered or missing run turns it red]; every README-type run read its text, every ADR run used the calibrated script and every old-0020 run the 020e417 script [HEAD=absent EXPECT==present GUARD MUTATION: a run on an edited script turns it red]; the re-verdict and the ADR-0020 finding equal their recomputation [HEAD=absent EXPECT==present GUARD MUTATION: a hand-edited reverdict.tsv or finding turns it red]; the decision after the last run and F unchanged since the first [HEAD=absent EXPECT==present GUARD MUTATION: a decision written before run 18 turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test; P=.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-PLAN.md; d=$(cat "$H/decision.txt"); bad=0; if [ "$d" = adopt ]; then c=$(git log -1 --format=%H -- scripts/adr/reader-test.sh) || bad=1; s=$(git log -1 --format=%s "$c") || bad=1; test "$s" = "feat(quick-261202-ryw): let a judge of the reader's follow-up words decide whether an unexplained term counts" || bad=1; f=$(git show --name-only --format= "$c") || bad=1; test "$(printf '%s\n' "$f" | grep -v '^$' | sort | tr '\n' ' ')" = 'docs/templates/adr.md scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh ' || bad=1; git show "$c:scripts/adr/reader-test.sh" >"$H/committed.sh" || bad=1; cmp -s "$H/committed.sh" "$H/reader-test-new.sh" || bad=1; git diff --quiet HEAD -- scripts docs || bad=1; awk -v b=ryw-template-new '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P" >"$H/template-new.txt"; awk -v p="$(head -n 1 "$H/template-new.txt")" -v l="$(wc -l <"$H/template-new.txt" | tr -d ' ')" 'index($0, p) == 1 { s = 1 } s && n < l { print; n++ }' docs/templates/adr.md | cmp -s - "$H/template-new.txt" || bad=1; test "$(cat "$H/outcome.txt" 2>/dev/null)" != rejected || bad=1; else git diff --quiet a74e409 HEAD -- scripts docs || bad=1; git diff --quiet -- scripts docs || bad=1; cmp -s scripts/adr/reader-test.sh "$H/reader-test-orig.sh" || bad=1; test "$(bash scripts/adr/test-reader-test.sh 2>&1 | tail -n 1)" = '63 passed, 0 failed' || bad=1; test "$(cat "$H/outcome.txt")" = rejected || bad=1; fi; test "$bad" = 0  # adopted: one commit of exactly the script, its tests and the template, the script as calibrated, the template sentence in place [HEAD=absent EXPECT==present GUARD MUTATION: a script edited after calibration, or a fourth file in the commit, turns it red]; rejected: scripts and docs as at a74e409, the script equal to 020e417 and the old suite at 63 passed [HEAD=absent EXPECT==present GUARD MUTATION: a rejected rule left in the tree turns it red]</automated>
    <automated>mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh && test "$(bash scripts/adr/test-reader-test.sh 2>&1 | tail -n 1 | sed 's/^[0-9]* passed, //')" = '0 failed' && mise x -- editorconfig-checker && mise x -- typos --isolated --config _typos.toml --force-exclude scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh docs/templates/adr.md && out=$(mise x -- vale --no-global --config .vale.ini --output=line docs/templates/adr.md) && test -z "$out" && mise x -- reuse lint && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain  # the checks of section 2 of verify-touched-modules for a changed shell script and a docs file outside every module: the suite, shellcheck, editorconfig-checker, typos, Vale on the template, reuse lint, checkUpstreamRecords and spotlessCheck (shfmt, Prettier) [HEAD=present EXPECT==present GUARD MUTATION: an unformatted shell line or a Vale alert in the template turns it red]</automated>
  </verify>
  <done>All eighteen runs ran in the fixed order before the decision; the re-verdict, the decision and the ADR-0020 finding equal their recomputation. Adopted: the script, its tests and the template are committed together, the script as calibrated, and every check passes. Rejected or incomplete: both scripts are restored byte-identical to 020e417, the template is untouched, the old suite passes, and the outcome is recorded as rejected. ADR-0020 is unchanged in every outcome.</done>
</task>

<task type="auto">
  <name>Task 3: README rounds under the adopted rule, the independent read and the confirming round; the SUMMARY and the open items</name>
  <files>README.md, .planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md, .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md, .planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md, .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md, .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md, .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md, .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md</files>
  <read_first>README.md lines 1 to 13; this plan's section Round rules; the p44 plan's sections Lead revision rules and Fact sources; the p44 SUMMARY sections Sources and Final lead; this task's SUMMARY so far; the qiy SUMMARY's `## Open items closed` and the `## Open item for the author` sections of the p44, kmv, jsj, idv and eq0 SUMMARYs</read_first>
  <precondition>`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test/decision.txt` exists and Task 2 verify 1 and 2 pass.</precondition>
  <reversibility rating="reversible">README revisions are separate, revertible commits; SUMMARY edits are planning records left uncommitted.</reversibility>
  <action>
1. When `$H/decision.txt` is not `adopt`, go to step 6.
2. Round loop, k from 1, by the Round rules: `mise x -- bash "$H/run-round.sh" f r<k>`; after a failed round, the real
   missing-definition check of each counted term, then a revision (Task 3 verify 1 and 2 pass before the commit) or a
   rerun of the same text, until a stop rule or a passing round.
3. Independent read k after a passing round (fresh `opus` agent, read-only tools), with fixes of anything false or
   misleading as the Round rules say.
4. Confirming round after a clean read, on that same text.
5. Write `passed` or `stopped` (with the stop reason on a second line) to `$H/outcome.txt`.
6. Final gates: run Task 3 verify 1, 2 and 4 on the final tree and record their results; when nothing under
   `backend/`, `build-logic/`, `docs/adr/`, `docs/event-model/`, `docs/catalogues/` or `tooling/` changed (Task 3
   verify 4 proves it), no module check, architecture suite, coverage rule or Qodana run applies; say so.
7. Complete the SUMMARY: `## Reader-test rounds` (a row per round: label, text commit, exit, prose verdict counted
   terms and references, `set_aside_badge_only`, clear, judges S / A / D, pass, the verdict as computed,
   `listed_without_missing_definition`, readers listing the name; after each failed round every counted term with each
   reader's `text_would_need_to_say` verbatim and the judge's decision, the real-missing-definition check with the
   lead's closest words, and the revision or rerun that followed), `## Independent reads` (per read every claim with
   verdict and evidence, the fixes with their commits, the executor's own checks), `## Final lead` (lines 7 to 11
   verbatim, word count, commit, and the first reader's `with_dcb` retelling of the last round), `## Environment`
   (`$H`, `claude --version`, `sonnet` for every reader, follow-up, definition-judge and judge call, `opus` for the
   reads, time span), `## Gates` (every verify command of this plan with its result; one that does not apply to the
   outcome named as such), `## Limitations` (the reader task still calls the text a subsection of an architecture
   decision record and names the abbreviation; the title uses the abbreviation; badge alt texts are set aside; three
   readers per run; the definition judge decides what the reader asks from the reader's words, not whether the text
   defines the term; the template's writing rule asks for an explanation where a term appears, while the count asks
   whether the reader says the text gives one anywhere; outside pages can change after their fetch time),
   `## Open items closed`, `## Follow-ups for the orchestrator` (the ADR-0020 item by the rule of the section ADR-0020
   finding, or "none" with the class; any other item the evidence raises), `## Commits` (each commit with its subject;
   the seven SUMMARY files left uncommitted for the quick-task orchestrator's docs commit, stated in so many words), and
   the front matter `outcome: passed` only when `$H/outcome.txt` says `passed`, otherwise `outcome: not-passed`.
8. Close the open items with the Edit tool, history otherwise unchanged. In the p44, kmv, jsj, idv and eq0 SUMMARYs
   insert, immediately before the sentence `The original text of this item follows.`, one or two sentences: "Then taken
   up by quick task 261202-ryw
   (`.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md`), ..." naming the
   author's decision it implemented (a separate judge of the reader's follow-up words decides whether a listed term
   counts; the ADR condition "no ADR gets worse"), that it ran the README rounds on E7 by the author's direction, and
   the outcome: "resolved" only when the outcome is `passed`, otherwise "not resolved" with the reason (the condition
   Qn that rejected the rule, or the stop rule that ended the rounds). In the qiy SUMMARY's `## Open items closed`, add
   one paragraph right after the paragraph that begins `Open item for the author, carried forward:`, with the same
   content and the ADR-0020 class (its carried-forward item named the boolean and the single-run ADR condition; this
   task replaced both).
  </action>
  <verify>
    <automated>r=README.md; v=config/vale/styles/config/vocabularies/Courses/accept.txt; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' "$r"); n=$(printf '%s\n' "$p" | wc -l | tr -d ' '); test "$(head -n 6 "$r" | shasum -a 256 | cut -c1-64)" = cb07b9532115da32812383dbbf5769d11d185ed44bfaf3b45d1ac901caa62eaf && test "$(sed -n '/^## Quick start$/,$p' "$r" | shasum -a 256 | cut -c1-64)" = bbb4f12e3347b1efa6160fc13897edf0376905fa815649669a29c0d8dbff5379 && test "$n" -ge 2 && test "$n" -le 3 && test "$(printf '%s\n' "$p" | grep -cE '^(#|[-*>|]|[0-9]+\.)')" = 0 && test "$(printf '%s\n' "$p" | wc -w | tr -d ' ')" -le 340 && miss=$(for s in 'Dynamic Consistency Boundaries (DCB)' 'Axon Framework 4' 'Axon Framework 5' 'aggregate' 'saga' 'capacity' 'three courses' 'unique' 'production' ' CI' 'Killing the Aggregate' '](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html)' 'Sara Pellegrini' 'usual Axon Framework 4' 'already holds two courses' 'collide on its version'; do printf '%s' "$p" | grep -qF -- "$s" || printf '%s\n' "$s"; done) && test -z "$miss" && printf '%s\n' "$p" | awk 'NR == 1 { ok = index($0, "seat") > 0 && index($0, "aggregate") > 0 } { if (!d && index($0, "DCB")) { d = NR; dok = index($0, "DCB") == index($0, "Dynamic Consistency Boundaries (DCB)") + 32 } if (!c && index(tolower($0), "consistency boundar")) c = NR } END { exit !(ok && d >= 2 && dok && c >= 2) }' && test "$(printf '%s\n' "$p" | grep -ciE 'transfer|schedul|waiting list|observab|Axon Server')" = 0 && test "$(printf '%s\n' "$p" | grep -ciE '(events?|them) (has |have )?(changed|change)|may change|none of those events|many concurrent|sequence number')" = 0 && printf '%s\n' "$p" | awk 'index($0, "this project") && $0 ~ /fixed number|up to [0-9]+ |bounded|limited number/ && $0 ~ /again|retr|rerun/ { ok = 1 } END { exit !ok }' && awk 'prev == "Paketo" && $0 == "Pellegrini" { ok = 1 } { prev = $0 } END { exit !ok }' "$v" && test "$(wc -l < "$v" | tr -d ' ')" = 76 && out=$(mise x -- vale --no-global --config .vale.ini --output=line "$r") && test -z "$out" && mise x -- typos --isolated --config _typos.toml --force-exclude "$r" && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- ./gradlew checkToolingInventory checkUpstreamRecords spotlessCheck --console=plain  # the jsj README gate, verbatim from the qiy plan (its non-Gradle part passes at HEAD a74e409; p44 recorded the Gradle part passing on f6bbf00): head and Quick start checksums [HEAD=present EXPECT==present GUARD MUTATION: an edited title, badge or line below the lead turns it red]; paragraphs, at least two [HEAD=3 EXPECT>=2 GUARD MUTATION: a one-paragraph lead turns it red]; paragraphs, at most three [HEAD=3 EXPECT<=3 GUARD MUTATION: a fourth paragraph turns it red]; list, table, heading or quote lines [HEAD=0 EXPECT==0 GUARD MUTATION: a bullet list in the lead turns it red]; words [HEAD=340 EXPECT<=340 GUARD MUTATION: one word over the cap turns it red]; missing required strings [HEAD=0 EXPECT==0 GUARD MUTATION: dropping the version wording or the chapter 1 link turns it red]; scenario first and the name defined where first used [HEAD=present EXPECT==present GUARD MUTATION: the fedc2c2 lead exits 1]; later-phase words [HEAD=0 EXPECT==0 GUARD MUTATION: naming the event-store product turns it red]; accuracy guard [HEAD=0 EXPECT==0 GUARD MUTATION: the eq0 round-4 text counts 1]; retry attributed and bounded [HEAD=present EXPECT==present GUARD MUTATION: an unbounded or Axon-attributed retry turns it red]; vocabulary [HEAD=76 EXPECT==76 GUARD MUTATION: a new vocabulary entry turns it red]; Vale, typos, editorconfig-checker, reuse lint, checkToolingInventory, checkUpstreamRecords and spotlessCheck [HEAD=present EXPECT==present GUARD MUTATION: a Vale alert on a new link text turns it red]</automated>
    <automated>HP=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test; t="$HP/sources/quotes.tsv"; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' README.md); bad=0; printf '%s\n' "$p" | awk 'NR == 2 { i = index($0, ". "); n = index($0, "Dynamic Consistency Boundaries (DCB)"); ok = n > 0 && (i == 0 || n < i) && index($0, "Sara Pellegrini") > 0 && index($0, "](https://") > 0 } END { exit !ok }' || bad=1; mise x -- bash "$HP/check-quotes.sh" >/dev/null || bad=1; u=$(printf '%s\n' "$p" | grep -oE '\]\(https://[^)]+\)' | sed 's/^](//; s/)$//'); test -n "$u" || bad=1; for x in $u; do cut -f2 "$t" | grep -qxF -- "$x" || bad=1; done; test "$bad" = 0  # the p44 content gate, verbatim from the qiy plan: the name in the first sentence of paragraph 2 with Sara Pellegrini and a link there [HEAD=present EXPECT==present GUARD MUTATION: the b1a894c lead exits 1]; every p44 quote still in its saved page [HEAD=present EXPECT==present GUARD MUTATION: one changed word in a quote row turns it red]; every link of the lead has a quoted p44 source [HEAD=present EXPECT==present GUARD MUTATION: a link to an unquoted page turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test; o=$(head -n 1 "$H/outcome.txt"); d=$(cat "$H/decision.txt"); bad=0; rs=$(ls -d "$H"/out/r[1-6] 2>/dev/null); n=$(printf '%s\n' "$rs" | grep -c .); last=$(printf '%s\n' "$rs" | tail -n 1); dup=$(for x in $rs; do mise x -- jq -r '(.unexplained_terms + .outside_references) | unique[]' "$x/prose-verdict-9061.json" 2>/dev/null; done | sort | uniq -d); lp=0; if [ -n "$last" ] && mise x -- jq -e .pass "$last/prose-verdict-9061.json" >/dev/null 2>&1; then lp=1; fi; case "$o" in rejected) test "$d" != adopt || bad=1; test "$n" = 0 || bad=1; git diff --quiet a74e409 HEAD -- README.md || bad=1 ;; passed) test "$d" = adopt || bad=1; test "$n" -ge 2 || bad=1; test "$lp" = 1 || bad=1; awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp -s - "$last.lead.md" || bad=1; early=0; for x in $rs; do if [ "$x" != "$last" ] && mise x -- jq -e .pass "$x/prose-verdict-9061.json" >/dev/null 2>&1; then early=1; fi; done; test "$early" = 1 || bad=1; test -z "$dup" || bad=1; rd=$(ls "$H"/indep/read-[1-3].json | tail -n 1); mise x -- jq -e '[.structured_output.claims[] | select(.verdict == "false" or .verdict == "misleading")] | length == 0' "$rd" >/dev/null || bad=1; awk 'NR > 6 && /^## /{exit} NR > 6' README.md | cmp -s - "${rd%.json}.text.md" || bad=1; for u in $(awk 'NR > 6 && /^## /{exit} NR > 6' README.md | grep -oE '\]\(https://[^)]+\)' | sed 's/^](//; s/)$//; s|/$||'); do mise x -- jq -e --arg u "$u" 'any(.structured_output.claims[]; .evidence | contains($u))' "$rd" >/dev/null || bad=1; done; test "$last.lead.md" -nt "$rd" || bad=1 ;; stopped) test "$d" = adopt || bad=1; test "$n" -ge 1 || bad=1; ok=0; if [ "$lp" = 0 ] && { [ -n "$dup" ] || [ "$n" -ge 5 ] || [ "$(cat "$last.exit.txt")" = 2 ]; }; then ok=1; fi; if [ -e "$H/indep/read-3.json" ]; then ok=1; fi; test "$ok" = 1 || bad=1 ;; *) bad=1 ;; esac; test "$bad" = 0  # rejected: no round and README unchanged since a74e409 [HEAD=absent EXPECT==present GUARD MUTATION: a round run after a rejection turns it red]; passed: two to six labels, the last passed and read the lead in the tree, an earlier round passed, no item counted in two rounds, the last read clean, on the lead in the tree, citing every link, and the confirming round after it [HEAD=absent EXPECT==present GUARD MUTATION: a single lucky round, a text change after the read, or a pass claimed after an item counted twice turns it red]; stopped: a stop rule holds (an item counted twice, r5 or r6 failed, a second exit 2, or read 3 not clean) [HEAD=absent EXPECT==present GUARD MUTATION: stopping early with labels left and no repeated item turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test; d=$(git diff --name-only a74e409 HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxF -e README.md -e scripts/adr/reader-test.sh -e scripts/adr/test-reader-test.sh -e docs/templates/adr.md | grep -v '^$')" && test -z "$(git status --porcelain -- . ':(exclude).planning')" && if [ "$(cat "$H/decision.txt")" = adopt ]; then cmp -s scripts/adr/reader-test.sh "$H/reader-test-new.sh"; else git diff --quiet a74e409 HEAD -- scripts docs README.md; fi  # files changed outside .planning since a74e409 beyond the four allowed, docs/adr included [HEAD=0 EXPECT==0 GUARD MUTATION: a harness file in the checkout, an edited ADR-0020 or vocabulary turns it red]; uncommitted or untracked files outside .planning [HEAD=0 EXPECT==0 GUARD MUTATION: a stray file in the repository root turns it red]; the script as calibrated when adopted, everything as at a74e409 when rejected [HEAD=present EXPECT==present GUARD MUTATION: a script edited after calibration, or a rejected rule left committed, turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test; S=.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md; Q=.planning/quick; bad=0; for f in 261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy 261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44 261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv 261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj 261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv 261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0; do grep -q '261202-ryw' "$Q/$f-SUMMARY.md" || bad=1; done; for h in 'Counting rule' 'Test-first' Calibration 'ADR re-verdict' 'ADR-0020 finding' Decision 'Docs updated' 'Reader-test rounds' 'Independent reads' 'Final lead' Environment Gates Limitations 'Open items closed' 'Follow-ups for the orchestrator' Commits; do grep -q "^## $h" "$S" || bad=1; done; grep -qF -- "$(cat "$H/adr-0020-finding.txt")" "$S" || bad=1; if [ "$(awk '{ print $4 }' "$H/adr-0020-finding.txt")" = stable ]; then awk '/^## Follow-ups for the orchestrator/ { s = 1; next } s && /^## / { exit } s' "$S" | grep -qF 'ADR-0020' || bad=1; fi; if [ "$(head -n 1 "$H/outcome.txt")" = passed ]; then grep -q '^outcome: passed$' "$S" || bad=1; else grep -q '^outcome: not-passed$' "$S" || bad=1; fi; mise x -- typos --isolated --config _typos.toml --force-exclude "$S" "$Q"/261202-qiy-*/261202-qiy-SUMMARY.md "$Q"/261202-p44-*/261202-p44-SUMMARY.md "$Q"/261202-kmv-*/261202-kmv-SUMMARY.md "$Q"/261202-jsj-*/261202-jsj-SUMMARY.md "$Q"/261202-idv-*/261202-idv-SUMMARY.md "$Q"/261202-eq0-*/261202-eq0-SUMMARY.md || bad=1; test "$bad" = 0  # the six earlier SUMMARYs point here [HEAD=0 EXPECT==6 GUARD MUTATION: an open item left without the ryw sentence turns it red]; this SUMMARY's sections [HEAD=absent EXPECT==present GUARD MUTATION: a missing section turns it red]; the ADR-0020 finding line recorded, and a stable class listed as a follow-up for the orchestrator [HEAD=absent EXPECT==present GUARD MUTATION: a stable finding without a follow-up item turns it red]; the outcome in the front matter matches outcome.txt [HEAD=absent EXPECT==present GUARD MUTATION: outcome passed on a stopped task turns it red]; spelling of the seven SUMMARYs [HEAD=present EXPECT==present GUARD MUTATION: a misspelling in a SUMMARY turns it red]</automated>
  </verify>
  <done>Adopted: a round passed, the last independent read of the final committed lead reports no false and no misleading claim and cites every link, and a confirming round on that same text passed, within six labels and three reads, no item counted in two rounds, every revision justified by a real missing definition or a read finding; or a round rule stopped the task and the SUMMARY records why. Rejected: no round ran and README is unchanged. In every outcome the SUMMARY is complete with the ADR-0020 finding and its follow-up, its outcome matches the harness, the six earlier open items point to it, and the seven SUMMARY files are left uncommitted for the orchestrator.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| ADR subsections, README texts, controls and points → reader, follow-up, definition-judge, judge and independent-read agents (`claude -p`) | Repository text goes to fresh print-mode agents; the independent read also fetches public pages |
| reader's follow-up words → definition judge | Model-written text becomes the only input of the agent that decides the count |
| agent answers → counted lists, verdicts, decision and SUMMARY | Model output is data; it reaches a count only through jq over schema-checked JSON |
| executor → measuring instrument | The executor that implements the rule also runs the calibration that decides on it, and revises the text it measures |
| shared script → every ADR consumer | `scripts/adr/reader-test.sh` is the gate of every ADR with a Coming from aggregates subsection |
| temporary harness → repository | Harness copies and raw answers live under `$TMPDIR`, outside the checkout |

## STRIDE Threat Register

Configured ASVS level 1, blocking threshold high (`workflow.security_asvs_level`, `workflow.security_block_on`): every
high threat below is mitigated, none is accepted.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-ryw-01 | Tampering | Counting rule or judge prompt tuned until the controls or the leads come out right | high | mitigate | The judge's system prompt, task, schema, check, counting program, function and loop lines are fixed as blocks before any run; `setup.sh` requires the script to carry them, the qiy follow-up and verdict blocks and the 020e417 prompts verbatim; one candidate, no prompt change; all eighteen runs in a fixed order before `decide.sh` decides (Task 2 verify 1) |
| T-ryw-02 | Elevation of privilege | Loosening of the ADR and README gate: an unexplained term no longer counted | high | mitigate | Each counted list is a subset of its listed list; only a well-formed judge false, naming the same term, for every follow-up entry of the term drops it; every missing, malformed, short or mismatched answer counts (suite cases); N1 and N2 must still fail with the name counted, N2 by at least two readers per run (Q1, Q2) |
| T-ryw-03 | Tampering | ADR results changed by the new rule | high | mitigate | Q4 re-verdicts every run offline with the 020e417 verdict over the same answers (`reverdict.sh`, recomputed in Task 2 verify 1): no extra term, same references, no pass turned into a fail; any failure rejects and restores both scripts byte-identical to 020e417 (Task 2 verify 2) |
| T-ryw-04 | Spoofing | A reader's follow-up words steering the definition judge | medium | mitigate | The judge has no tools, safe mode and no session persistence, sees only jq-projected `{term, request}` pairs, answers through a checked schema, can only keep or drop terms the reader listed, and defaults to true when the words do not settle it |
| T-ryw-05 | Repudiation | README pass by lucky rounds or by revising around the instrument | medium | mitigate | A pass needs a passing round, a clean independent read and a passing confirming round on the same text, within six labels; a revision only for a real missing definition checked against the lead and recorded; an item counted in two rounds stops the task (Task 3 verify 3) |
| T-ryw-06 | Spoofing | Instructions planted in a page fetched by the independent read | medium | mitigate | The read has Read, Grep, Glob and WebFetch only, in safe mode, so it cannot write or run anything; its output is data checked by jq; claim fixes rest on the repository or the p44 quotes, which `check-quotes.sh` re-verifies |
| T-ryw-07 | Elevation of privilege | Agents run by the script | low | mitigate | Reader, follow-up, definition judge and judge keep `--tools ""`, `--safe-mode`, `--no-session-persistence` and run from the output directory with model `sonnet`; the suite asserts it for follow-up and definition-judge calls too |
| T-ryw-08 | Repudiation | ADR-0020 finding misreported, or ADR-0020 edited to make the gate pass | medium | mitigate | The class comes from `adr0020.sh` under a rule fixed here, recomputed in Task 2 verify 1 and quoted in the SUMMARY (Task 3 verify 5); the scope gate forbids any change under `docs/adr` (Task 3 verify 4) |
| T-ryw-09 | Repudiation | Claims of the README lead | medium | mitigate | Every revision keeps the jsj README gate and the p44 content gate; outside claims rest only on p44 quote rows; the independent read checks code and sources with file, line or URL evidence |
| T-ryw-10 | Tampering | Unchanged README regions and other files | low | mitigate | SHA-256 of the first six lines and of the region from `## Quick start`; the scope gate allows four files outside `.planning` and nothing uncommitted |
| T-ryw-11 | Information disclosure | Text sent to the model provider and pages fetched | low | accept | The repository and the fetched pages are public; requests carry no personal data; the independent read is told to skip `.planning/` and `.claude/` |
| T-ryw-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is in scope; the work uses Claude Code and the tools pinned in `mise.toml` and `mise.lock` through `mise x --` |
</threat_model>

<verification>
- The suite failed on the 020e417 script and on the qiy candidate only in follow-up cases (the latter in the two
  boolean-contradiction cases) and passes on the new script; the script carries the blocks verbatim and the 020e417
  prompts unchanged; the tracer run on N2 went end to end (Task 1).
- The decision equals `decide.sh` over eighteen runs made in the fixed order before it, with the re-verdict and the
  ADR-0020 finding recomputed; adopted means one commit of the script, its tests and the template with every check
  passing; rejected means both scripts restored to 020e417 and the template untouched (Task 2).
- Adopted: the README lead passes a round, a clean independent read and a confirming round, or a round rule stopped the
  task; the jsj README gate and the p44 content gate pass on the final tree; nothing outside the four allowed files
  changed, ADR-0020 included (Task 3 verify 1 to 4).
- The SUMMARY has every section, the ADR-0020 finding and its follow-up, and the outcome of `$H/outcome.txt`; the six
  earlier open items point to it (Task 3 verify 5).
</verification>

<success_criteria>
- The reader test counts a listed term unless a separate judge of the reader's own follow-up words finds no request for
  a missing definition, with every failure or malformed answer failing safe and the reader's boolean ignored, in the
  one script the ADR gate and the README share, documented consistently in the script header, the test header and the
  ADR template; or, when the calibration rejects it, the script is exactly as before and the evidence says which
  condition failed.
- Under the adopted rule both negative controls still fail with the name counted, the explained leads E5 and E7 never
  count it, and no ADR or README-type run gets worse on its own answers.
- ADR-0020's phrase is classified over four runs of the unchanged test, and a stable result is handed to the
  orchestrator as a follow-up; ADR-0020 is not edited.
- The README lead passes the adopted reader test in a round, after a clean independent read and in a confirming round,
  with its title, badges and everything from `## Quick start` unchanged; or a rule stopped it with the evidence.
- The author gets every run, follow-up word, judge decision, re-verdict, decision, round and read in the SUMMARY, and
  the earlier open items point to it.
</success_criteria>

<output>
Create `.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md` (Task 1 step 7,
Task 2 step 5, Task 3 step 7) and update the open items of the qiy, p44, kmv, jsj, idv and eq0 SUMMARYs (Task 3 step
8); leave the seven SUMMARY files uncommitted for the quick-task orchestrator's docs commit, and say so in the SUMMARY.
When the task stops early (a failed harness check, a rejected or incomplete calibration, a round or read rule), the
SUMMARY records the evidence up to that point with `outcome: not-passed`; nothing is pushed in any case.
</output>
