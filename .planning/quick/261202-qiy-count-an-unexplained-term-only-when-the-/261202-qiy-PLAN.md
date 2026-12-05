---
phase: quick-261202-qiy
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/adr/reader-test.sh
  - scripts/adr/test-reader-test.sh
  - docs/templates/adr.md
  - README.md
  - .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md
  - .planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md
  - .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md
  - .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md
  - .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md
  - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
autonomous: true
requirements: [DOC-01, DOC-03]

estimate:
  tokens: 160000
  raw_tokens: 160000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "The counting rule (the author's decision of 2026-12-02) is fixed in this plan before any run, as verbatim blocks: a term a reader lists is that reader's report only when the same reader, asked a follow-up (persona P0, model sonnet, the text and its own answer in front of it), answers needs_missing_definition true for it; a follow-up without an answer that fits its schema twice, or without an entry for the term, leaves the term reported; the count is deterministic jq, with no judge"
    - "scripts/adr/reader-test.sh runs that follow-up itself for every reader that lists a term, so the six ADR consumers and the README rounds use one instrument; the verdict keeps every field and adds only listed_without_missing_definition; the prose verdict file of the harness is unchanged"
    - "The test suite was extended first and failed on the unchanged script only in the new follow-up cases, then passes on the new script: a listed term with a missing-definition request counts, one without does not, a malformed or missing follow-up counts"
    - "The rule is adopted only when all fourteen interleaved calibration runs, made before the decision, show N1 and N2 failing with the name counted in both runs each (N2 by at least two of three readers), E5 and E7 never counting the name, and ADR-0020, 0021, 0022, 0023, 0024 and 0026 passing; otherwise scripts/adr/reader-test.sh and its tests are restored byte-identical to 020e417 and the task stops"
    - "If adopted, the README lead passes a round, then a clean independent fresh-agent read (opus, read-only), then a confirming round on the same committed text, within six round labels and three reads; the title, badges and everything from ## Quick start stay byte-identical; otherwise a round rule stops the task and the SUMMARY records the evidence"
    - "The script header, the test header and docs/templates/adr.md describe the adopted rule consistently; when the rule is rejected none of them changes"
    - "This task's SUMMARY records the rule and its cost, RED and GREEN, every calibration run, the decision, every round and read and the final lead; the open items of the p44, kmv, jsj, idv and eq0 SUMMARYs point to it with the outcome; the six SUMMARY files are left for the quick-task orchestrator's docs commit"
  artifacts:
    - path: "scripts/adr/reader-test.sh"
      provides: "The reader test of the ADR subsections and the README lead, with the follow-up counting rule when adopted"
      contains: "unexplained_terms"
    - path: "scripts/adr/test-reader-test.sh"
      provides: "Stand-in tests of the reader test, with the follow-up cases when adopted"
      contains: "stand-in"
    - path: ".planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md"
      provides: "The rule, RED and GREEN, calibration, decision, rounds, reads, final lead and closed open items"
      contains: "## Calibration"
  key_links:
    - from: ".planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md"
      to: "scripts/adr/reader-test.sh"
      via: "setup.sh requires the heredocs followup-task.txt, followup-schema.txt, followup-check.jq, counted.jq and verdict.jq and the two header passages of the script to equal the qiy blocks, and every reader and judge prompt to equal 020e417"
      pattern: "needs_missing_definition"
    - from: "scripts/adr/test-reader-test.sh"
      to: "scripts/adr/reader-test.sh"
      via: "the stand-in claude tells a follow-up call by needs_missing_definition in its schema and answers from followup.<k>.json"
      pattern: "needs_missing_definition"
    - from: ".planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md"
      to: ".planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-PLAN.md"
      via: "run-round.sh hands the idv plan to the instrument as the points file; its points-9061 block is the judges' checklist for N1, N2, E5, E7 and the rounds"
      pattern: "points-9061"
    - from: ".planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md"
      to: ".planning/phases/03-command-walking-skeleton/03-32-PLAN.md"
      via: "run-adr.sh runs the working-tree script on each ADR consumer with the points-NNNN block of its Phase 3 plan (03-30, 03-31, 03-32)"
      pattern: "points-00"
---

<objective>
Change how the reader test counts unexplained terms, per the author's decision of 2026-12-02, then pass the README lead.

Author's decision: a term a reader lists in `unexplained_terms` counts as unexplained only if, asked a follow-up about
it, the reader requests a definition the text lacks; listing alone no longer counts. This replaces the rule of the
shared `scripts/adr/reader-test.sh`, used by the ADR reader tests of ADR-0020 to 0024 and ADR-0026. It is not a
loosening: the negative controls must still fail.

1. The counting rule, fixed in this plan before any run (section The counting rule and its blocks).
2. Test-first: extend `scripts/adr/test-reader-test.sh` so the suite fails on the unchanged script in exactly the new
   follow-up cases, then implement the rule in `scripts/adr/reader-test.sh` until the suite passes.
3. Calibration with a fixed rule: fourteen interleaved runs (N1, N2, E5 and E7 twice each, the six ADR consumers once
   each), all made before the decision; adopt only when every condition holds, otherwise restore the script and its
   tests, stop and report.
4. If adopted: commit the rule with the docs that describe it, then README rounds on E7 until one passes within a fixed
   budget, a revision only for a real missing definition, an independent fresh-agent read of claims and sources, and a
   confirming round.
5. Record everything in this task's SUMMARY and close the open items of the p44, kmv, jsj, idv and eq0 SUMMARYs.

Purpose: across the earlier tasks listing did not discriminate. On the explained leads E2, E3, E5 and E7 every reader
called the text clear and every judge found every point conveyed, yet readers listed the approach's name anyway; on N2,
where the name is never explained, they list it too. What did discriminate is the follow-up's free text: all 9 N2
readers asked for a definition at first mention, and none of the 22 name follow-ups on the explained leads asked for a
missing definition (they said "nothing essential", asked for the origin, or asked to name it earlier). The rule moves
the count onto that signal, inside the one instrument the ADRs and the README share.

Output: the edited script and suite (committed only when adopted), the edited template (only when adopted), possibly a
revised README lead, the harness and its evidence in `$H`, this task's SUMMARY, and the five earlier SUMMARYs with
their open items closed.

Scope, fixed: outside `.planning` only `scripts/adr/reader-test.sh`, `scripts/adr/test-reader-test.sh`,
`docs/templates/adr.md` and `README.md` may change, and README.md only in lines 7 to 11 (the lead): its title, its
three badge lines and every line from `## Quick start` to the end stay byte-identical. None of these four files matches
a glob of `governance/governed-paths.txt` (checked live), so no ADR-0015 prompt is expected; they are edited with the
file tools all the same. The reader and judge prompts, the persona, the points blocks and the harness copies are never
edited. Never push and never touch GitHub. No `docker image prune`, no stopping a daemon the executor did not start, no
background command left running. Every reader, follow-up and judge call uses `--model sonnet`; the independent read uses
`opus` with read-only tools. No file in the repository root other than README.md; every harness file lives in `$H`. The
six SUMMARY files are left uncommitted for the quick-task orchestrator's docs commit; the executor commits only the
rule (three files) and README changes.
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

- `.planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-PLAN.md`: the sections Lead revision
  rules and Fact sources (for a README revision or a claim fix), and the `p44-indep` block (the independent read).
- `.planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md`: the sections Sources,
  Reader-test rounds, Final lead and Open item for the author.
- `.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md`: the section Diagnosis
  (the evidence this rule rests on) and Open item for the author.
- `.claude/skills/verify-touched-modules/SKILL.md`, sections 2 and 4.
</context>

## Planning-time facts

Measured in the worktree `/Users/afanasyev/Development/axon5-dcb-courses/.claude/worktrees/agent-acf32f82cdab5831d` at
HEAD a5b94b87d0341c45823443210de287c1f0acd671 of branch `worktree-agent-acf32f82cdab5831d`, working tree clean. `$H` is
`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test` (absent). `$HP` is
`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test` and `$HK` is
`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test`, both read only.

- `scripts/adr/reader-test.sh` equals 020e417 (`git show 020e417:scripts/adr/reader-test.sh | cmp`) and
  `$HP/reader-test-orig.sh`; `bash scripts/adr/test-reader-test.sh` prints `63 passed, 0 failed`; shellcheck is clean
  on both scripts; the script has 3 lines over 120 columns (the reader schema, the judge schema and `def norm`).
- The README lead is E7 (f6bbf00, 340 words) and equals `$HP/out/r2.lead.md`, the text p44 round r2 read. The jsj
  README gate (Task 3 verify 1 without its Gradle part) passes at HEAD, and the p44 content gate (Task 3 verify 2)
  passes at HEAD; p44 recorded the Gradle part passing on f6bbf00, and HEAD changed only `.planning` since.
- `$HP` holds `reader-test-orig.sh`, `prose-verdict.jq`, `run-round.sh`, `independent-read.sh` (equal to the
  `p44-indep` block), `check-quotes.sh`, `sources/quotes.tsv` (25 rows) and `texts/n1.md`, `n2.md`, `e5.md`
  (`e5.md` equals `$HK/texts/e5.md`, the b1a894c lead); `$HK` holds `reader-test-orig.sh` (equal to `$HP`'s) and
  `run-adr.sh`. In `run-round.sh`, `independent-read.sh` and `run-adr.sh` the harness directory name occurs only in
  the `H=` line, so the `sed` of `setup.sh` changes exactly that line.
- Evidence for the rule (p44 and kmv SUMMARYs, `$HK/diag/d-*/diagnosis.json`, `$HP/diag/f-r1-*`): under P0 the name
  was counted on every explained lead (E2, E3, E5 under kmv calibration; E6 and E7 in p44 rounds r1 and r2) while every
  reader called the text clear. Of the 22 kmv name follow-ups on E2, E3 and E5, 13 say "nothing essential" or similar,
  7 ask for the origin or standing, 2 ask to name it where the mechanism is first described, none asks for a missing
  definition. All 9 N2 follow-ups ask for a definition where the name first appears (`text_would_need_to_say`, for
  example d-n2-2: "Right where it is named, the text would need to say in a short phrase that DCB means guarding each
  decision only by the events it depends on instead of by an aggregate."). N2 readers also asked for the meaning of
  `sequence number` there.
- The jq programs of the blocks below were dry-run with jq 1.7.1 and with the pinned jq 1.8.2 (`mise x -- jq`): the
  counting program keeps a term with no entry, an entry for another term, a true entry or a null follow-up, and drops a
  term whose only entries (matched in the `norm` form) say false; the check accepts one well-formed entry and rejects a
  string boolean, a non-array `terms`, an empty object, an array, a missing `structured_output` and a wrong entry
  count; the verdict program returns every old field plus `listed_without_missing_definition`; the follow-up schema is
  valid JSON. Every line of the header, exit, follow-up task and test header blocks is at most 120 columns.
- Docs that describe the reader test, live (`git grep -n -i -E 'reader[- ]test'` outside `.planning`): the header of
  `scripts/adr/reader-test.sh`, the header of `scripts/adr/test-reader-test.sh`, and `docs/templates/adr.md` lines 42
  to 46, which defer to the script's header. `docs/tooling.md`, ADR-0016 (CI dependency downloads), the skills and the
  contributing guide do not describe it; the six ADR consumers only record that their subsection was rewritten. Vale
  is silent on the template at HEAD and on a copy with the sentence of the `qiy-template-new` block.
- Governed paths, live: under `scripts/` only `scripts/governance/**`, `scripts/apply-github-settings.sh`,
  `scripts/qodana.sh`, `scripts/doctor.sh` and `scripts/ci/**` are governed, under `docs/` only `docs/CODEOWNERS`;
  README.md, `scripts/adr/**` and `docs/templates/adr.md` match no glob.
- CI runs every tracked `scripts/test-*.sh` and `scripts/*/test-*.sh` (`.github/workflows/ci.yml`, step "Every tracked
  shell test runs") and shellcheck on every tracked `*.sh`; Spotless runs shfmt; `checkUpstreamRecords` scans `**/*.sh`
  and excludes `docs/templates/**`; `checkAdrs` reads only `docs/adr/*.md`. `.planning` is outside the formatting
  contract and the editorconfig check.
- ADR consumers, live: the `points-0022` block in `.planning/phases/03-command-walking-skeleton/03-30-PLAN.md`,
  `points-0021` and `points-0024` in `03-31-PLAN.md`, `points-0020`, `points-0023` and `points-0026` in `03-32-PLAN.md`;
  all six passed in Phase 3. The README points are the `points-9061` block of the idv plan.
- None of the p44, kmv, jsj, idv and eq0 SUMMARYs mentions 261202-qiy yet.
- `claude --version` printed `2.1.333 (Claude Code)`. `estimate-calibration` returned factor 1 with 0 samples
  (confidence low).
- Worktree shell rules (idv, jsj, kmv, p44): the sandbox refuses compound commands that mix git with loops, `&&`
  chains, redirects or `cd`, so run each git command on its own and every `<automated>` command with `bash` from a
  script file in the session scratchpad, extracted from this plan verbatim. In `bash`, grep and awk are the BSD ones:
  no empty alternative in `grep -E`, no regex intervals in awk; the interactive shell's `grep` is ugrep, so search with
  `grep -F` from `bash`. `TMPDIR` ends in a slash, so every harness path is written in full. BSD `sed -i` needs an
  argument, so no step uses it. Never pipe data through `echo` in zsh; use `printf '%s'` or a file.

## The counting rule

Decided here, before any run; the executor implements it and never tunes it.

- **Who answers.** For each of the three runs, after the reader answers, the same reader persona answers one follow-up
  call when its `unexplained_terms` is not empty: system prompt `reader-system.txt` (P0, unchanged), model `sonnet`,
  the agent flags of every other call (`--safe-mode --tools "" --no-session-persistence --output-format json`, from the
  output directory). Its prompt is the reader's own prompt (the reader task and the text between BEGIN TEXT and END
  TEXT), then `YOUR ANSWER`, the reader's structured answer, `END ANSWER`, a blank line and the follow-up task (block
  `qiy-followup-task`). This is the kmv `diagnose.sh` construction that 31 follow-ups answered within their schema.
- **What it answers.** One entry per listed term, in the order listed (schema block `qiy-followup-schema`): the term as
  quoted; `text_would_need_to_say`, the kmv free-text question that separated N2 from the explained leads, worded as
  kmv worded it; and the decisive field `needs_missing_definition`, true when that request is a definition of the term
  (what it means or names) that the text gives nowhere, false when the text gives one somewhere or the request is only
  for an earlier place, other words, more detail, the origin, who uses it, whether it is established, a source, a
  number, an example or inner workings.
- **The count, deterministic and judge-free.** The check (block `qiy-followup-check`) accepts a follow-up answer only
  when its structured output is an object whose `terms` array has exactly one entry per listed term, each with a string
  `term`, a string `text_would_need_to_say` and a boolean `needs_missing_definition`. A follow-up that fails the check
  is asked once more; when the second answer also fails, the reader's definitions are `null`. The counting program
  (block `qiy-counted`, run with the `def norm` line of `verdict.jq` in front of it) keeps every listed term when the
  definitions are not an object, and otherwise drops a listed term only when the follow-up has at least one entry whose
  `term` equals it in the `norm` form and every such entry says false. So a term stays reported when the follow-up asks
  for a missing definition, when there is no entry for it, when its entry names another term, or when the follow-up
  gave no answer that fits twice: every malformed or missing answer fails safe and counts.
- **The verdict.** The reported (counted) lists replace the listed lists in the term count; the agreement rule (two of
  three readers, same words or one inside the other), the in-the-text rule, the outside references, the clear runs and
  the judges are unchanged (block `qiy-verdict`). The verdict JSON keeps every field and adds one,
  `listed_without_missing_definition`: listed terms the text contains that no reader's follow-up left reported, printed
  and failing nothing, like the two report lists before it. The harness's `prose-verdict.jq` reads only the old fields
  and stays as it is. Because each reader's reported list is a subset of its listed list, the rule can only remove
  counted terms, never add one: a text that passed before still passes, and whether an unexplained name still counts is
  what the negative controls test.
- **Inside the script.** The follow-up runs inside `scripts/adr/reader-test.sh` for every reader that lists a term, so
  the ADR gate and the README rounds measure with one instrument and one rule; no separate diagnostic runs any more.
- **Cost.** One follow-up call per reader that lists at least one term, whatever the number of terms, and at most one
  retry: a run makes 6 calls when no reader lists a term and 9 when all three do (12 at most with every follow-up
  retried), against 6 before. The follow-up prompt is the reader prompt plus the reader's answer and about 1.5 KB of
  task. Per-term calls were rejected: up to three calls per term for the same persona's judgement, with no gain in
  independence. The SUMMARY records the measured calls and wall time per calibration run.
- **Files per reader i** in the output directory: `followup-prompt-$n-$i.txt`, `followup-$n-$i.json` (the raw answer of
  the last attempt), `definitions-$n-$i.json` (the structured output, `{"terms":[]}` when the reader listed nothing,
  `null` when no answer fit twice) and `counted-$n-$i.json` (the reader's reported terms). `answers-$n.json` becomes
  `{readers, judges, counted}`, with `counted` the three reported lists in reader order.

## Script changes

Applied to `scripts/adr/reader-test.sh` with the Edit tool in Task 1, after the RED run; uncommitted until the Task 2
decision.

- **Header.** Lines 5 to 16 (from the line that starts `# Two fresh print-mode` to the line `# every point conveyed.`)
  are replaced by the block `qiy-header`. Lines 31 to 34 (the Exit status passage) are replaced by the block
  `qiy-exit`. Lines 1 to 4 and 17 to 30 stay as they are.
- **Heredocs.** Five new top-level heredocs, each opened by a line `cat >"$out/<name>" <<'EOF'` at column 1 and closed
  by a line `EOF`, as the existing ones: `followup-task.txt` (block `qiy-followup-task`) and `followup-schema.txt`
  (block `qiy-followup-schema`) after `reader-schema.txt`; `followup-check.jq` (block `qiy-followup-check`); the
  `verdict.jq` heredoc replaced by the block `qiy-verdict`; and `counted.jq` (block `qiy-counted`) after it. The reader,
  judge and schema heredocs of 020e417 stay byte-identical. One comment line above `counted.jq` says what it computes.
- **Follow-up function.** A function, beside `ask`, that for reader i reads the number k of its listed terms; when k is
  0 it writes `{"terms":[]}` to `definitions-$n-$i.json` and makes no call; otherwise it builds
  `followup-prompt-$n-$i.txt` as The counting rule says, calls claude with the flags of `ask` (factor the claude command
  line out of `ask` so both share it), `reader-system.txt` and `followup-schema.txt`, writes the answer to
  `followup-$n-$i.json`, and accepts it when `jq -e --argjson k <k> -f followup-check.jq` succeeds on it (then the
  structured output goes to `definitions-$n-$i.json`). On a failed check it prints
  `no follow-up answer that fits the schema in <file> (attempt <a> of 2)` to stderr and asks once more; after the
  second failure it writes `null` to `definitions-$n-$i.json`, prints that every term reader i listed counts, and
  returns normally: a follow-up never makes the script exit 2.
- **Loop.** For each i: the reader call and `retelling-$n-$i.json` as today; then the follow-up; then
  `counted-$n-$i.json` from `jq --slurpfile definitions definitions-$n-$i.json` with the program text made of the first
  line of `verdict.jq` followed by `counted.jq`, applied to `retelling-$n-$i.json`; then the judge as today. The run's
  printout adds `ADR-$n follow-up run $i:` with the definitions after the reader's retelling.
- **Answers and verdict.** `answers-$n.json` is slurped from the three retellings, the three judgements and the three
  counted files into `{readers: .[0:3], judges: .[3:6], counted: .[6:9]}`; the verdict call is unchanged.
- The `awk` line that extracts the `### Coming from aggregates` subsection stays exactly as it is, so the README
  instrument can still be derived from the script. The executable bit stays set.

```text
<!-- qiy-header:begin -->
# Fresh print-mode Claude Code agents take part in each of three runs: a reader, a follow-up when the reader quotes a
# term, and a judge. The reader gets only the subsection and the reader definition below: a developer who knows Axon
# Framework 4 aggregates and has not met DCB terms. It retells the scenario, what happens with aggregates and what DCB
# does, and quotes every unexplained term and every outside reference. The follow-up is the same reader, with the
# subsection and its own answer in front of it: for each term it quoted, it says what the subsection would have to say,
# and where, for it not to list the term, and whether that asks for a definition of the term, what the term means or
# names, that the subsection does not give anywhere. The judge sees only the retelling and the points the subsection
# must convey, never the subsection.
#
# The agents answer a little differently from run to run, so the verdict is a majority of the three runs. A quoted term
# is the reader's report only when its follow-up asks for a definition the subsection lacks; a term the follow-up says
# the subsection defines is printed in the verdict and fails nothing. A follow-up without an answer that fits its
# schema twice, or without an entry for a term, leaves the term reported. A reported term or a quoted outside reference
# counts only when the subsection contains it (letter case, spacing and Markdown emphasis aside, and a Markdown link
# read as its text) and at least two of the three readers report it, in the same words or one inside the other; a
# report of one reader only, or of words the subsection does not contain, is printed in the verdict and fails nothing.
# The test passes when no term and no outside reference counts, at least two readers call the text clear after one
# reading, and for each of the headings Scenario, With aggregates and With DCB at least two judges find every point
# conveyed.
<!-- qiy-header:end -->
```

```text
<!-- qiy-exit:begin -->
# Exit status: 0 when the test passes, 1 when it fails, 2 on a usage error, a missing input or tool, or a reader or
# judge that gives no structured answer that fits the schema twice. Run it from the repository root through
# `mise x --`, which provides jq; claude is the installed Claude Code. A failing test is fixed in the ADR text, never in
# the prompts, the points or this script.
<!-- qiy-exit:end -->
```

```text
<!-- qiy-followup-task:begin -->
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
<!-- qiy-followup-task:end -->
```

```json
<!-- qiy-followup-schema:begin -->
{"type":"object","additionalProperties":false,"required":["terms"],"properties":{"terms":{"type":"array","items":{"type":"object","additionalProperties":false,"required":["term","text_would_need_to_say","needs_missing_definition"],"properties":{"term":{"type":"string"},"text_would_need_to_say":{"type":"string"},"needs_missing_definition":{"type":"boolean"}}}}}}
<!-- qiy-followup-schema:end -->
```

```text
<!-- qiy-followup-check:begin -->
.structured_output as $o
| ($o | type) == "object" and ($o.terms | type) == "array" and ($o.terms | length) == $k
  and all($o.terms[]; type == "object" and (.term | type) == "string"
    and (.text_would_need_to_say | type) == "string" and (.needs_missing_definition | type) == "boolean")
<!-- qiy-followup-check:end -->
```

```text
<!-- qiy-counted:begin -->
. as $answer
| $definitions[0] as $d
| if ($d | type) != "object" then $answer.unexplained_terms
  else [$answer.unexplained_terms[] | . as $t
    | [$d.terms[] | select((.term | norm) == ($t | norm)) | .needs_missing_definition] as $v
    | select(($v | length) == 0 or any($v[]; . != false))]
  end
<!-- qiy-counted:end -->
```

```text
<!-- qiy-verdict:begin -->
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
<!-- qiy-verdict:end -->
```

## Test cases

Applied to `scripts/adr/test-reader-test.sh` with the Edit tool in Task 1, before the script changes.

- **Header.** Lines 3 to 12 are replaced by the block `qiy-test-header`.
- **Stand-in.** A schema that contains `needs_missing_definition` makes the call a follow-up call (role `followup`),
  tested before the `unexplained_terms` test; a schema that contains `unexplained_terms` a reader call; any other a
  judge call. Besides the prompt, flags and working directory, the stand-in records the value of `--system-prompt` in
  `<role>.<k>.system` and of `--model` in `<role>.<k>.model`. Its comment says so. A helper writes the k-th follow-up
  answer, `{"terms": <entries>}`, to `followup.<k>.json`; malformed answers are written directly. The `every_call`
  helper reads a missing counter as 0 calls.
- **Existing cases keep their names and expectations.** Case 1 (clean runs) also asserts no follow-up call
  (`clean runs: no follow-up call`). In cases 2, 3, 4 and 5 every reader that lists a term gets a follow-up answer
  that says `needs_missing_definition` true for each term it listed, so these cases keep proving the one-reader,
  agreement, containment and not-in-the-text rules on reported terms.
- **New cases**, every name starting with `follow-up` (`F` = readers 1 and 2 list `Normalised Name`, reader 3 lists
  nothing, every reader finds the text clear, every judge finds every heading conveyed):
  - `follow-up isolation`, on F with both follow-ups true: exactly two follow-up calls; every follow-up call has no
    tools, safe mode and no session persistence, runs from the output directory and with model `sonnet`; its system
    prompt equals the reader call's and differs from the judge call's; its prompt holds the subsection
    (`press the button`), `YOUR ANSWER`, `END ANSWER`, the reader's quoted term and `needs_missing_definition`, and not
    the text after the subsection (`never sees`).
  - `follow-up asks for a missing definition`, the same F: exits 1; the verdict counts `normalised name` and
    `listed_without_missing_definition` is empty.
  - `follow-up finds no missing definition`, F with both follow-ups false: exits 0; `unexplained_terms` empty,
    `listed_without_missing_definition` is `["normalised name"]`, `reported_by_one_reader_only` empty, the verdict
    passes.
  - `follow-up of one reader only asks`, F with follow-up 1 true and 2 false: exits 0; `reported_by_one_reader_only` is
    `["normalised name"]`.
  - `follow-up without structured output`, F with no follow-up answer file: exits 1, not 2; four follow-up calls; the
    output contains `no follow-up answer that fits`; the verdict exists and counts `normalised name`;
    `definitions-0099-1.json` holds `null`.
  - `follow-up of the wrong shape`, F with follow-up 1 giving `needs_missing_definition` as the string `"no"`, follow-up
    2 two entries for the one listed term, follow-up 3 no `terms` field and follow-up 4 `terms` as a string: exits 1;
    four follow-up calls; the verdict counts `normalised name`.
  - `follow-up asked again`, F with follow-up 1 malformed, follow-up 2 false (reader 1's second attempt) and follow-up
    3 false (reader 2): exits 0; three follow-up calls; `listed_without_missing_definition` is `["normalised name"]`.
  - `follow-up for another term`, F with both follow-ups holding one entry for the term `course`, false: exits 1; the
    verdict counts `normalised name`.
  - `follow-up per term`, readers 1 and 2 list `Normalised Name` and `Event Modeling`, both follow-ups false for the
    first and true for the second: exits 1; `unexplained_terms` is `["event modeling"]` and
    `listed_without_missing_definition` is `["normalised name"]`.

```text
<!-- qiy-test-header:begin -->
# Self-contained tests for reader-test.sh. Every case runs the real script on a small ADR with a stand-in `claude` first
# on PATH that returns scripted structured answers, so no Claude Code session is needed and CI can run them. The cases
# prove the pass rule of the script's header: a term a reader quotes is that reader's report only when its follow-up
# asks for a definition the subsection lacks, and a follow-up without an answer that fits its schema twice, or without
# an entry for the term, leaves the term reported; a term or an outside reference fails the test only when at least two
# of the three readers report it, in the same words or one inside the other, and the subsection contains it (letter
# case, spacing and Markdown emphasis aside, and a Markdown link read as its text); a report of one reader only, of
# words the subsection does not contain or of a term the follow-up says the subsection defines is listed in the verdict
# and fails nothing; at least two readers must find the text clear and at least two judges each heading conveyed. They
# also prove that a reader or judge answer without structured output, or with a missing field or a field of the wrong
# type, is asked for once more and a second one exits 2 without a verdict, that a usage error or a missing input exits
# 2, and that every agent runs without tools, in safe mode, without session persistence and from the output directory,
# with the reader seeing only the subsection, the follow-up the subsection and its reader's answer under the reader's
# instructions and the reader's model, and the judge never the subsection.
<!-- qiy-test-header:end -->
```

## Docs

Applied only when the rule is adopted (Task 2), with the Edit tool. In `docs/templates/adr.md` the two lines of the
block `qiy-template-old` (lines 45 and 46 at HEAD) are replaced by the three lines of `qiy-template-new`. The script
header and the test header are part of the Task 1 edits. Before editing, run
`git grep -n -i -E 'reader[- ]test' -- . ':(exclude).planning'` again: if it shows any file beyond the script, its test
and the template that describes how the reader test counts, stop and report instead of editing it (the scope gate
allows only these files).

```text
<!-- qiy-template-old:begin -->
against the points the subsection must convey, kept in a `points-NNNN` block of the plan that writes the ADR. The reader
test decides by the majority of three runs, as the header comment of the script describes.
<!-- qiy-template-old:end -->
```

```text
<!-- qiy-template-new:begin -->
against the points the subsection must convey, kept in a `points-NNNN` block of the plan that writes the ADR. The reader
test decides by the majority of three runs, and a term that a reader quotes counts as unexplained only when the same
reader, asked a follow-up, asks for a definition the subsection lacks, as the header comment of the script describes.
<!-- qiy-template-new:end -->
```

## Calibration rule

Fixed before any run; the executor never edits it. The instrument for README-type texts is F, `$H/reader-test-f.sh`,
derived by `setup.sh` from the edited working-tree script; the ADR consumers run the edited script itself through
`run-adr.sh`. Texts in `$H/texts`: N1 and N2 (negative controls), E5 (b1a894c) and E7 (f6bbf00, the lead in the
tree). Name pattern N: `dynamic consistency boundar|^dcb$`, matched after lower casing.

Fourteen runs in this order, one foreground call each, all fourteen whatever the earlier results, before any decision:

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

Exit status 1 of a run is a result and is never repeated. A run that ends with exit status 2 runs once more under the
same label (the runners archive the first attempt); a second exit status 2 leaves that label incomplete.

- **Q1, N1 still counted:** both N1 runs fail (`pass` false in the prose verdict) with the name counted (an entry of
  the prose verdict's `unexplained_terms` matches N).
- **Q2, N2 still counted by its readers:** both N2 runs fail with the name counted, and in each at least two of the
  three files `counted-9061-<i>.json` hold an entry matching N.
- **Q3, the effect:** none of the four runs on E5 and E7 counts the name.
- **Q4, the ADR gate:** all six ADR runs exit 0, as each did in Phase 3.
- **Decision:** adopt only when Q1 to Q4 hold. An incomplete label, or any condition that fails, rejects the rule:
  restore the script and its tests, stop and report. There is no second candidate, no prompt change, no exemption of
  the name and no repeated run.

Recorded beside the decision, not part of it: per run, the readers whose `unexplained_terms` list the name and the
readers whose `counted` list keeps it, with their `text_would_need_to_say` for the name verbatim, so the SUMMARY shows
whether the follow-up or the sample removed the name; and per run the number of follow-up calls and the wall time
(from the `.lead.md` or `.script.sh` copy to the `.exit.txt` file).

`decide.sh` (block `qiy-decide`) is the executable form of this rule and prints `<decision> <next>`.

```bash
<!-- qiy-decide:begin -->
#!/usr/bin/env bash
# The calibration rule of quick task 261202-qiy, recomputed from the run files. Prints "<decision> <next>": incomplete
# stop, reject stop or adopt rounds. Run through mise x -- from the checkout root.
set -u
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test
N='dynamic consistency boundar|^dcb$'
v() { printf '%s/out/%s/prose-verdict-9061.json' "$H" "$1"; }
counts() { jq -e --arg n "$N" '.pass == false and any(.unexplained_terms[]; ascii_downcase | test($n))' "$(v "$1")" >/dev/null 2>&1; }
spares() { jq -e --arg n "$N" 'any(.unexplained_terms[]; ascii_downcase | test($n)) | not' "$(v "$1")" >/dev/null 2>&1; }
for l in cal-n2-a cal-e7-a cal-n1-a cal-e5-a cal-n2-b cal-e5-b cal-n1-b cal-e7-b; do
  if [ ! -s "$(v "$l")" ]; then
    echo "incomplete stop"
    exit 0
  fi
done
for a in 0020 0021 0022 0023 0024 0026; do
  if [ ! -s "$H/out/adr-$a.exit.txt" ] || [ "$(cat "$H/out/adr-$a.exit.txt")" = 2 ]; then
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
for a in 0020 0021 0022 0023 0024 0026; do
  [ "$(cat "$H/out/adr-$a.exit.txt")" = 0 ] || ok=0
done
if [ "$ok" = 1 ]; then
  echo "adopt rounds"
else
  echo "reject stop"
fi
<!-- qiy-decide:end -->
```

## Round rules

Only when the decision is `adopt`, after the adoption commit. Calibration runs are never rounds.

- **Instrument and verdict.** Every round is `mise x -- bash "$H/run-round.sh" f r<k>` on the committed lead in the
  tree, one foreground call with the tool timeout at 600000 ms; the prose verdict decides (badge alt texts set aside,
  as in idv to p44) and the verdict as computed is recorded beside it.
- **Budget.** Labels r1 to r6 for rounds and confirming rounds together; independent reads 1 to 3. The task passes
  only with a passing round, then a clean independent read, then a passing confirming round on the text that read
  checked.
- **After a failed round k.** Read the prose verdict and, for each reader, `retelling-9061-<i>.json`,
  `definitions-9061-<i>.json` and `counted-9061-<i>.json`. For each counted term, take the `text_would_need_to_say` of
  each reader whose counted list holds it and check it against the lead: the missing definition is real when the lead
  says nowhere what the term means or names (a use of the term, or a description near it that the lead does not tie to
  the term, is not a definition). Record each check with the lead's closest words.
  - At least one counted term with a real missing definition: revise the lead to give that definition in plain words
    where the term first appears, or reword so the term is not needed, within the Lead revision rules of the p44 plan
    with one restriction: an outside claim rests only on a row of `$HP/sources/quotes.tsv` (no new fetch); a claim that
    would need a new outside fact is narrowed or left out. Run Task 3 verify 1 and 2 until both pass, commit README.md
    alone with `docs(quick-261202-qiy): revise the README lead after reader-test round <k>`, and run the next label.
  - Otherwise (no counted term; or every counted term's requested definition is already in the lead; or the failure is
    a counted outside reference, fewer than two clear readers or a heading conveyed by fewer than two judges): no text
    change, and the next label reruns the same committed text.
- **Stop** (outcome `stopped`, recorded with its reason): after a failed round, when fewer than two labels remain (r5
  or r6 failed); when one item, a counted term or a counted outside reference in its normalised form, is counted in a
  second round; when independent read 3 is not clean; when a label or read ends with exit status 2 a second time.
- **Independent read k** (k = 1, 2, 3), only after a passing round: `mise x -- bash "$H/independent-read.sh" <k>` in
  the foreground with the tool timeout at 600000 ms; when it outlasts that, run it in the background with a log and wait
  as section 4 of the verify-touched-modules skill says, leaving nothing running. Clean means no claim with verdict
  false or misleading and every link URL of the lead (trailing slash aside) in the evidence of some claim. Fix every
  false or misleading claim with the smallest accurate wording checked against its source (the repository, a row of
  `$HP/sources/quotes.tsv`, or the Axon Framework reference through Context7), within the Lead revision rules and the
  restriction above; run Task 3 verify 1 and 2; commit README.md alone with
  `docs(quick-261202-qiy): fix the README lead claims independent read <k> found misleading`; the next read runs on the
  fixed text. Check every unverifiable claim yourself and record the result. A read that is not clean only because it
  cited no evidence for a link is repeated on the same text as the next k.
- **Confirming round.** After a clean read, the next label on that same text; it must pass the prose verdict. When it
  fails, return to "After a failed round" within the budget; a text change made there needs a new clean read before
  the next confirming round.

## Harness

Every file lives in `$H`; every script runs from the checkout root through `mise x -- bash <script>` (jq on PATH) and
contains no git. After the script changes of Task 1, the executor creates the harness with two commands: the
extraction of the `qiy-setup` block,
`awk -v b=qiy-setup '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md`
redirected to `$H/setup.sh`, and `mise x -- bash "$H/setup.sh"` with its output redirected to `$H/setup.log`, whose
last line must be `harness ready: $H`. A failed check is fixed in the script, never in a block; then the suite runs
again (overwriting `$H/green.txt`) and `setup.sh` runs again, which only overwrites the files it writes. `setup.sh`
never runs after the first calibration run has started.

- `reader-test-orig.sh`: the 020e417 script, the restore reference. `reader-test-new.sh`: the edited script as
  calibrated; it must still equal the working-tree script at the decision and at the adoption commit.
- `reader-test-f.sh`: F, the edited script with only its subsection-extraction line replaced by a copy of the whole
  input file, so it reads the README title, badges and lead.
- `run-round.sh <instrument> <label> [<text>]` (from `$HP`): one run of `$H/reader-test-<instrument>.sh` with the idv
  plan as points file; writes `$H/out/<label>/` and `prose-verdict-9061.json`. `run-adr.sh <label> <NNNN> <points
  file>` (from `$HK`): one run of the working-tree script on `docs/adr/NNNN-*.md`, with a copy of the script beside it.
  `independent-read.sh <k>` (from `$HP`, the `p44-indep` block): one claims check of the lead in the tree, model
  `opus`, tools Read, Grep, Glob and WebFetch only, safe mode. Each has only its `H=` line changed.
- `decide.sh`: the `qiy-decide` block. `prose-verdict.jq`: the `$HP` copy, unchanged.

```bash
<!-- qiy-setup:begin -->
#!/usr/bin/env bash
# Builds the harness of quick task 261202-qiy in $H, from the checkout root, once the rule of this plan is in the
# working-tree script: it keeps the 020e417 script as the restore reference, checks that the script carries the rule's
# blocks verbatim and the reader and judge prompts of 020e417 unchanged, derives the README instrument F from it, copies
# the round, read and ADR runners of the p44 and kmv harnesses with only the H= line changed, and copies the texts. Any
# failed check stops it with a non-zero exit status.
set -eu
H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test
HP=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test
HK=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test
P=.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md
S=scripts/adr/reader-test.sh
block() { awk -v b="$2" '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$1"; }
heredoc() { awk -v f="$2" 'index($0, "cat >\"$out/" f "\" <<") == 1 { s = 1; next } s && $0 == "EOF" { exit } s' "$1"; }
from() { awk -v p="$2" -v l="$3" 'index($0, p) == 1 { s = 1 } s && n < l { print; n++ }' "$1"; }
derive() { awk '/^awk / && /Coming from aggregates/ && !d { print "cp \"$adr\" \"$out/text-$n.md\""; d = 1; next } { print }' "$1"; }
mkdir -p "$H/texts" "$H/out" "$H/indep"
cmp "$HP/reader-test-orig.sh" "$HK/reader-test-orig.sh"
cp "$HP/reader-test-orig.sh" "$H/reader-test-orig.sh"
cp "$S" "$H/reader-test-new.sh"
test -x "$S"
for b in followup-task.txt:qiy-followup-task followup-schema.txt:qiy-followup-schema followup-check.jq:qiy-followup-check counted.jq:qiy-counted verdict.jq:qiy-verdict; do
  heredoc "$S" "${b%%:*}" | cmp - <(block "$P" "${b#*:}")
done
for b in '# Fresh print-mode:qiy-header' '# Exit status:qiy-exit'; do
  block "$P" "${b#*:}" >"$H/expected.txt"
  from "$S" "${b%%:*}" "$(wc -l <"$H/expected.txt" | tr -d ' ')" | cmp - "$H/expected.txt"
done
rm "$H/expected.txt"
test "$(grep -c 'Two fresh print-mode' "$S")" = 0
for f in reader-system.txt reader-task.txt reader-schema.txt judge-system.txt judge-task.txt judge-schema.txt; do
  heredoc "$S" "$f" | cmp - <(heredoc "$H/reader-test-orig.sh" "$f")
done
test "$(grep -m1 '^def norm:' "$S")" = "$(grep -m1 '^def norm:' "$H/reader-test-orig.sh")"
derive "$S" >"$H/reader-test-f.sh"
test "$(diff "$S" "$H/reader-test-f.sh" | grep -c '^[<>]')" = 2
cp "$HP/prose-verdict.jq" "$H/prose-verdict.jq"
test "$(head -n 1 "$H/prose-verdict.jq")" = "$(grep -m1 '^def norm:' "$S")"
for s in "$HP/run-round.sh" "$HP/independent-read.sh" "$HK/run-adr.sh"; do
  f=$(basename "$s")
  sed 's|261202-p44-reader-test|261202-qiy-reader-test|; s|261202-kmv-reader-test|261202-qiy-reader-test|' "$s" >"$H/$f"
  test "$(diff "$s" "$H/$f" | grep -c '^[<>] H=')" = 2
  test "$(diff "$s" "$H/$f" | wc -l | tr -d ' ')" = 4
done
block "$P" qiy-decide >"$H/decide.sh"
test -s "$H/decide.sh"
for t in n1 n2 e5; do cp "$HP/texts/$t.md" "$H/texts/$t.md"; done
cmp "$H/texts/e5.md" "$HK/texts/e5.md"
awk '/^# /{s=1} s && /^## /{exit} s' README.md >"$H/texts/e7.md"
cmp "$H/texts/e7.md" "$HP/out/r2.lead.md"
echo "harness ready: $H"
<!-- qiy-setup:end -->
```

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: End-to-end "the follow-up decides the count": failing tests first, the rule in the script, the harness, and calibration run 1 on N2</name>
  <files>scripts/adr/test-reader-test.sh, scripts/adr/reader-test.sh, .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md</files>
  <read_first>scripts/adr/reader-test.sh and scripts/adr/test-reader-test.sh in full; this plan's sections Planning-time facts, The counting rule, Script changes, Test cases, Calibration rule and Harness; the kmv SUMMARY section Diagnosis</read_first>
  <precondition>`git diff --quiet 020e417 HEAD -- scripts` succeeds, `git status --porcelain -- scripts docs README.md` prints nothing, `claude --version` prints a version, and `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test/reader-test-orig.sh` and `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-kmv-reader-test/run-adr.sh` are readable; each a plain command of its own.</precondition>
  <reversibility rating="reversible">Working-tree edits only, restorable with git restore; the harness lives outside the checkout.</reversibility>
  <behavior>
    - Every existing case of the suite keeps its name and passes on both the unchanged and the new script.
    - Under the unchanged script the suite fails, and only in cases whose names start with `follow-up`.
    - A listed term whose follow-up says needs_missing_definition true counts (two readers: exit 1).
    - A listed term whose follow-ups say false does not count and is listed under listed_without_missing_definition (exit 0).
    - A follow-up without structured output, or of the wrong shape, twice, counts every term of that reader, never exits 2.
    - A follow-up that fails the check once and then fits is used; an entry for another term leaves the term counted; terms are judged one by one.
    - A reader that lists nothing gets no follow-up; every follow-up runs isolated, as the reader's persona and model, from the output directory, seeing the subsection and its own answer and nothing after the subsection.
  </behavior>
  <action>
1. Harness directory. If `$H` exists, move it to `$H.attempt-<n>` with the next free n and record why; then
   `mkdir -p "$H"`. Probe `claude -p --safe-mode --tools "" --no-session-persistence --model sonnet "Reply with the single word OK."`
   and record `claude --version`; a failed probe stops the task with a report.
2. RED. Edit `scripts/adr/test-reader-test.sh` as the section Test cases says (the stand-in follow-up role, the
   recorded system prompt and model, the follow-up fixtures of cases 2 to 5, the new `follow-up` cases, the header
   block `qiy-test-header`), with the Edit tool. Run `bash scripts/adr/test-reader-test.sh` against the unchanged
   script with both streams redirected to `$H/red.txt`. It must report failures, every `FAIL` line in a case named
   `follow-up ...`, and every other case passing; otherwise fix the tests (not the expectations of the existing cases)
   and rerun. Record the last line and the failing case names.
3. GREEN. Edit `scripts/adr/reader-test.sh` as the section Script changes says, with the Edit tool, each block verbatim
   (the counting rule of this plan, decided before any run). Run the suite with both streams redirected to
   `$H/green.txt`: `0 failed`, more than 63 passed. Then shellcheck both scripts, confirm 4 lines over 120 columns (the
   three schemas and `def norm`) and the executable bit. Commit nothing: the calibration decides (Task 2).
4. Harness: the two commands of the Harness section; `$H/setup.log` must end with `harness ready: $H`. A failed check is
   fixed in the script, never in a block (see Harness).
5. Tracer, calibration run 1: `mise x -- bash "$H/run-round.sh" f cal-n2-a "$H/texts/n2.md"`, one foreground call with
   the tool timeout at 600000 ms. Its exit status 0 or 1 is a result; do not decide anything yet. Check that every
   reader that listed a term got a follow-up and every reader has its `counted-9061-<i>.json`.
6. Start the SUMMARY: `## Counting rule` (the rule as fixed, the five blocks named, the cost argument, the decision to
   run the follow-up inside the script for every listed term), `## Test-first` (the RED last line and failing case
   names, the GREEN last line, shellcheck, long lines), and `## Calibration` with the row of cal-n2-a (exit, counted
   terms and references of the prose verdict, clear, judges S / A / D, pass, `listed_without_missing_definition`,
   readers listing the name, readers counting it, their `text_would_need_to_say` for the name verbatim, follow-up
   calls, wall time). Continue with Task 2.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test; out=$(bash scripts/adr/test-reader-test.sh 2>&1); l=$(printf '%s\n' "$out" | tail -n 1); bad=0; printf '%s\n' "$l" | grep -qE '^[0-9]+ passed, 0 failed$' || bad=1; test "${l%% *}" -gt 63 || bad=1; for c in 'follow-up isolation' 'follow-up asks for a missing definition' 'follow-up finds no missing definition' 'follow-up of one reader only asks' 'follow-up without structured output' 'follow-up of the wrong shape' 'follow-up asked again' 'follow-up for another term' 'follow-up per term' 'clean runs: no follow-up call'; do printf '%s\n' "$out" | grep -qF -- "ok   - $c" || bad=1; done; r=$(tail -n 1 "$H/red.txt"); printf '%s\n' "$r" | grep -qE '^[0-9]+ passed, [1-9][0-9]* failed$' || bad=1; test "$(grep -c '^FAIL - ' "$H/red.txt")" -ge 1 || bad=1; test "$(grep '^FAIL - ' "$H/red.txt" | grep -vc '^FAIL - follow-up')" = 0 || bad=1; test "$bad" = 0  # GREEN: checks passed by the suite, with 0 failed [HEAD=63 EXPECT>63 GUARD MUTATION: removing the follow-up call from the script turns the follow-up cases red]; new case names that pass [HEAD=0 EXPECT==10 GUARD MUTATION: a renamed or dropped case turns it red]; RED recorded, with failures only in follow-up cases [HEAD=absent EXPECT==present GUARD MUTATION: a RED run after the script edit (0 failed) or a broken existing case turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test; P=.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md; bad=0; awk -v b=qiy-setup '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P" | cmp -s - "$H/setup.sh" || bad=1; test "$(tail -n 1 "$H/setup.log")" = "harness ready: $H" || bad=1; cmp -s scripts/adr/reader-test.sh "$H/reader-test-new.sh" || bad=1; awk '/^awk / && /Coming from aggregates/ && !d { print "cp \"$adr\" \"$out/text-$n.md\""; d = 1; next } { print }' scripts/adr/reader-test.sh | cmp -s - "$H/reader-test-f.sh" || bad=1; test "$(awk 'length > 120' scripts/adr/reader-test.sh | wc -l | tr -d ' ')" = 4 || bad=1; test -x scripts/adr/reader-test.sh || bad=1; mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh || bad=1; test "$bad" = 0  # the harness equals its block and setup passed, so the script carries the rule's blocks verbatim and the 020e417 prompts [HEAD=absent EXPECT==present GUARD MUTATION: a reworded follow-up prompt or an edited reader prompt makes setup.sh exit non-zero]; the script unchanged since setup and F derived from it [HEAD=absent EXPECT==present GUARD MUTATION: an edit after setup turns it red]; lines over 120 columns [HEAD=3 EXPECT==4 GUARD MUTATION: a long bash line turns it red]; executable and shellcheck-clean [HEAD=present EXPECT==present GUARD MUTATION: a lost executable bit or a shellcheck finding turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test; o="$H/out/cal-n2-a"; bad=0; e=$(cat "$o.exit.txt"); { [ "$e" = 0 ] || [ "$e" = 1 ]; } || bad=1; cmp -s "$o.lead.md" "$H/texts/n2.md" || bad=1; mise x -- jq -e 'has("listed_without_missing_definition") and has("unexplained_terms") and has("reported_by_one_reader_only") and has("reported_but_not_in_the_text")' "$o/verdict-9061.json" >/dev/null || bad=1; test -s "$o/prose-verdict-9061.json" || bad=1; for i in 1 2 3; do k=$(mise x -- jq '.unexplained_terms | length' "$o/retelling-9061-$i.json") || bad=1; test -s "$o/counted-9061-$i.json" || bad=1; if [ "${k:-0}" -gt 0 ]; then test -s "$o/followup-prompt-9061-$i.txt" || bad=1; test -s "$o/followup-9061-$i.json" || bad=1; else mise x -- jq -e '. == {"terms": []}' "$o/definitions-9061-$i.json" >/dev/null || bad=1; fi; done; test "$bad" = 0  # the tracer ran end to end on N2: a result, the new verdict field, a follow-up for every reader that listed a term and a counted list for every reader [HEAD=absent EXPECT==present GUARD MUTATION: a run on another text, or a script that skips the follow-up, turns it red]</automated>
  </verify>
  <done>The suite failed on the unchanged script only in the follow-up cases and passes on the new script; the script carries the rule's blocks verbatim with the 020e417 prompts unchanged, uncommitted until the Task 2 decision; the harness is built and equals its block; calibration run 1 (cal-n2-a) ran end to end with follow-ups and counted lists and is recorded.</done>
</task>

<task type="auto">
  <name>Task 2: Calibration runs 2 to 14 in the fixed order, the decision, and adoption with the docs or restore</name>
  <files>scripts/adr/reader-test.sh, scripts/adr/test-reader-test.sh, docs/templates/adr.md, .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md</files>
  <read_first>this plan's sections Calibration rule and Docs; this task's SUMMARY so far; `$H/out/cal-n2-a/prose-verdict-9061.json`</read_first>
  <precondition>Task 1 verify 2 and 3 pass, and `cmp scripts/adr/reader-test.sh /var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test/reader-test-new.sh` succeeds; each a plain command of its own.</precondition>
  <reversibility rating="reversible">The adoption is one commit of three files, revertible; a rejection restores the files with git restore.</reversibility>
  <action>
1. Runs 2 to 14 of the Calibration rule table, in that order, each one foreground call with the tool timeout at
   600000 ms, all of them whatever the earlier results. Never edit the script, its tests, the harness or the texts
   between runs. A run that ends with exit status 2 runs once more under the same label; a second one is recorded and
   the remaining runs still go ahead.
2. Decide only now: `mise x -- bash "$H/decide.sh"`; write its first word to `$H/decision.txt` and its second to
   `$H/next.txt` with `printf '%s\n'`. Record which condition (Q1 to Q4) decided, with its counts.
3. When the decision is `reject` or `incomplete`: `git restore scripts/adr/reader-test.sh`, then
   `git restore scripts/adr/test-reader-test.sh`, each on its own; confirm with `cmp` against `$H/reader-test-orig.sh`
   and with the suite printing `63 passed, 0 failed`; write `rejected` to `$H/outcome.txt`; do not touch the template;
   go to Task 3 step 6.
4. When the decision is `adopt`: rerun the `git grep` of the Docs section (stop and report on any further file);
   replace the `qiy-template-old` lines of `docs/templates/adr.md` with the `qiy-template-new` lines, with the Edit
   tool. Run Task 2 verify 3. Commit exactly `scripts/adr/reader-test.sh`, `scripts/adr/test-reader-test.sh` and
   `docs/templates/adr.md`, each git command on its own, with the subject
   `feat(quick-261202-qiy): count an unexplained term only when the reader's follow-up asks for a missing definition`.
5. SUMMARY: complete `## Calibration` (a row per run in run order: label, text or ADR, exit, counted terms and
   references, clear, judges S / A / D, pass, `listed_without_missing_definition`, readers listing the name, readers
   counting it, follow-up calls, wall time; for ADR runs the verdict fields printed by `run-adr.sh`), then
   `## Decision` (Q1 to Q4 with their counts, the `decide.sh` line, and for a rejection the restore checks) and
   `## Docs updated` (the three files with what changed, or "none, rule rejected"). Quote, per N2 run, the
   `text_would_need_to_say` of each reader for the name verbatim, and per E5 and E7 run the same for every reader that
   listed the name.
  </action>
  <verify>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test; bad=0; test "$(mise x -- bash "$H/decide.sh")" = "$(cat "$H/decision.txt") $(cat "$H/next.txt")" || bad=1; got=$(cd "$H/out" && ls -tr cal-*.exit.txt adr-*.exit.txt | sed 's/\.exit\.txt$//' | tr '\n' ' '); test "$got" = 'cal-n2-a cal-e7-a adr-0020 cal-n1-a cal-e5-a adr-0021 adr-0022 cal-n2-b cal-e5-b adr-0023 cal-n1-b cal-e7-b adr-0024 adr-0026 ' || bad=1; for l in n2-a n2-b n1-a n1-b e5-a e5-b e7-a e7-b; do cmp -s "$H/out/cal-$l.lead.md" "$H/texts/${l%-*}.md" || bad=1; done; for a in 0020 0021 0022 0023 0024 0026; do cmp -s "$H/out/adr-$a.script.sh" "$H/reader-test-new.sh" || bad=1; done; test "$H/decision.txt" -nt "$H/out/adr-0026.exit.txt" || bad=1; test "$H/out/cal-n2-a.exit.txt" -nt "$H/reader-test-f.sh" || bad=1; test "$bad" = 0  # the recorded decision equals the rule recomputed [HEAD=absent EXPECT==present GUARD MUTATION: writing adopt into decision.txt after a failed condition turns it red]; the fourteen runs in the fixed interleaved order [HEAD=absent EXPECT==present GUARD MUTATION: a reordered or missing run turns it red]; every README-type run read its text and every ADR run used the calibrated script [HEAD=absent EXPECT==present GUARD MUTATION: a run on an edited script turns it red]; the decision after the last run and F unchanged since the first [HEAD=absent EXPECT==present GUARD MUTATION: a decision written before run 14 turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test; P=.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-PLAN.md; d=$(cat "$H/decision.txt"); bad=0; if [ "$d" = adopt ]; then c=$(git log -1 --format=%H -- scripts/adr/reader-test.sh) || bad=1; s=$(git log -1 --format=%s "$c") || bad=1; test "$s" = "feat(quick-261202-qiy): count an unexplained term only when the reader's follow-up asks for a missing definition" || bad=1; f=$(git show --name-only --format= "$c") || bad=1; test "$(printf '%s\n' "$f" | grep -v '^$' | sort | tr '\n' ' ')" = 'docs/templates/adr.md scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh ' || bad=1; git show "$c:scripts/adr/reader-test.sh" >"$H/committed.sh" || bad=1; cmp -s "$H/committed.sh" "$H/reader-test-new.sh" || bad=1; git diff --quiet HEAD -- scripts docs || bad=1; awk -v b=qiy-template-new '$0 == "<!-- " b ":begin -->" { f = 1; next } $0 == "<!-- " b ":end -->" { f = 0 } f' "$P" >"$H/template-new.txt"; awk -v p="$(head -n 1 "$H/template-new.txt")" -v l="$(wc -l <"$H/template-new.txt" | tr -d ' ')" 'index($0, p) == 1 { s = 1 } s && n < l { print; n++ }' docs/templates/adr.md | cmp -s - "$H/template-new.txt" || bad=1; test "$(cat "$H/outcome.txt" 2>/dev/null)" != rejected || bad=1; else git diff --quiet a5b94b8 HEAD -- scripts docs || bad=1; git diff --quiet -- scripts docs || bad=1; cmp -s scripts/adr/reader-test.sh "$H/reader-test-orig.sh" || bad=1; test "$(bash scripts/adr/test-reader-test.sh 2>&1 | tail -n 1)" = '63 passed, 0 failed' || bad=1; test "$(cat "$H/outcome.txt")" = rejected || bad=1; fi; test "$bad" = 0  # adopted: one commit of exactly the script, its tests and the template, the script as calibrated, the template sentence in place [HEAD=absent EXPECT==present GUARD MUTATION: a script edited after calibration, or a fourth file in the commit, turns it red]; rejected: scripts and docs as at a5b94b8, the script equal to 020e417 and the old suite at 63 passed [HEAD=absent EXPECT==present GUARD MUTATION: a rejected rule left in the tree turns it red]</automated>
    <automated>mise x -- shellcheck scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh && test "$(bash scripts/adr/test-reader-test.sh 2>&1 | tail -n 1 | sed 's/^[0-9]* passed, //')" = '0 failed' && mise x -- editorconfig-checker && mise x -- typos --isolated --config _typos.toml --force-exclude scripts/adr/reader-test.sh scripts/adr/test-reader-test.sh docs/templates/adr.md && out=$(mise x -- vale --no-global --config .vale.ini --output=line docs/templates/adr.md) && test -z "$out" && mise x -- reuse lint && mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain  # the checks of section 2 of verify-touched-modules for a changed shell script and a docs file outside every module: the suite, shellcheck, editorconfig-checker, typos, Vale on the template, reuse lint, checkUpstreamRecords and spotlessCheck (shfmt, Prettier) [HEAD=present EXPECT==present GUARD MUTATION: an unformatted shell line or a Vale alert in the template turns it red]</automated>
  </verify>
  <done>All fourteen calibration runs ran in the fixed order before the decision, and the decision equals the rule recomputed. Adopted: the script, its tests and the template are committed together, the script as calibrated, and every check passes. Rejected or incomplete: both scripts are restored byte-identical to 020e417, the template is untouched, the old suite passes, and the outcome is recorded as rejected.</done>
</task>

<task type="auto">
  <name>Task 3: README rounds under the adopted rule, the independent read and the confirming round; the SUMMARY and the open items</name>
  <files>README.md, .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md, .planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md, .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md, .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md, .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md, .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md</files>
  <read_first>README.md lines 1 to 13; this plan's section Round rules; the p44 plan's sections Lead revision rules and Fact sources; the p44 SUMMARY sections Sources and Final lead; this task's SUMMARY so far; the `## Open item for the author` sections of the p44, kmv, jsj, idv and eq0 SUMMARYs</read_first>
  <precondition>`/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test/decision.txt` exists and Task 2 verify 1 and 2 pass.</precondition>
  <reversibility rating="reversible">README revisions are separate, revertible commits; SUMMARY edits are planning records left uncommitted.</reversibility>
  <action>
1. When `$H/decision.txt` is not `adopt`, go to step 6.
2. Round loop, k from 1, by the Round rules: `mise x -- bash "$H/run-round.sh" f r<k>`; after a failed round, the real
   missing-definition check of each counted term, then a revision (Task 3 verify 1 and 2 pass before the commit) or a
   rerun of the same text, until a stop rule or a passing round.
3. Independent read k after a passing round, with fixes as the Round rules say.
4. Confirming round after a clean read, on that same text.
5. Write `passed` or `stopped` (with the stop reason on a second line) to `$H/outcome.txt`.
6. Final gates: run Task 3 verify 1, 2 and 4 on the final tree and record their results; when nothing under
   `backend/`, `build-logic/`, `docs/adr/`, `docs/event-model/`, `docs/catalogues/` or `tooling/` changed (Task 3
   verify 4 proves it), no module check, architecture suite, coverage rule or Qodana run applies; say so.
7. Complete the SUMMARY: `## Reader-test rounds` (a row per round: label, text commit, exit, prose verdict counted
   terms and references, `set_aside_badge_only`, clear, judges S / A / D, pass, the verdict as computed,
   `listed_without_missing_definition`, readers listing the name; after each failed round every counted term with each
   reader's `text_would_need_to_say` verbatim, the real-missing-definition check with the lead's closest words, and the
   revision or rerun that followed), `## Independent reads` (per read every claim with verdict and evidence, the fixes
   with their commits, the executor's own checks), `## Final lead` (lines 7 to 11 verbatim, word count, commit, and the
   first reader's `with_dcb` retelling of the last round), `## Environment` (`$H`, `claude --version`, `sonnet` for
   every reader, follow-up and judge call, `opus` for the reads, time span), `## Gates` (every verify command of this
   plan with its result; one that does not apply to the outcome named as such), `## Limitations` (the reader task
   still calls the text a subsection of an architecture decision record and names the abbreviation; the title uses the
   abbreviation; badge alt texts are set aside; three readers per run; the follow-up's verdict is the reader's own,
   given after its answer; the template's writing rule asks for an explanation where a term appears, while the count
   now asks only whether the text defines it anywhere; outside pages can change after their fetch time),
   `## Open items closed`, `## Commits` (each commit with its subject; the six SUMMARY files left uncommitted for the
   quick-task orchestrator's docs commit, stated in so many words), and the front matter `outcome: passed` only when
   `$H/outcome.txt` says `passed`, otherwise `outcome: not-passed`.
8. Close the open items with the Edit tool, history otherwise unchanged. In the p44 SUMMARY add, at the top of
   `## Open item for the author`, one paragraph naming this task's SUMMARY path
   (`.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md`), the author's
   decision it implemented (a listed term counts as unexplained only when the reader, asked a follow-up, requests a
   definition the text lacks), that it ran the README rounds on E7 by the author's direction, and the outcome:
   "Resolved by quick task 261202-qiy" only when the outcome is `passed`, otherwise "Taken up by quick task 261202-qiy,
   not resolved" with the reason (rule rejected by condition Qn, or the stop rule that ended the rounds). In the kmv,
   jsj, idv and eq0 SUMMARYs add the same kind of sentence ("Then taken up by quick task 261202-qiy (path), ...") right
   after their existing 261202-p44 sentence.
  </action>
  <verify>
    <automated>r=README.md; v=config/vale/styles/config/vocabularies/Courses/accept.txt; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' "$r"); n=$(printf '%s\n' "$p" | wc -l | tr -d ' '); test "$(head -n 6 "$r" | shasum -a 256 | cut -c1-64)" = cb07b9532115da32812383dbbf5769d11d185ed44bfaf3b45d1ac901caa62eaf && test "$(sed -n '/^## Quick start$/,$p' "$r" | shasum -a 256 | cut -c1-64)" = bbb4f12e3347b1efa6160fc13897edf0376905fa815649669a29c0d8dbff5379 && test "$n" -ge 2 && test "$n" -le 3 && test "$(printf '%s\n' "$p" | grep -cE '^(#|[-*>|]|[0-9]+\.)')" = 0 && test "$(printf '%s\n' "$p" | wc -w | tr -d ' ')" -le 340 && miss=$(for s in 'Dynamic Consistency Boundaries (DCB)' 'Axon Framework 4' 'Axon Framework 5' 'aggregate' 'saga' 'capacity' 'three courses' 'unique' 'production' ' CI' 'Killing the Aggregate' '](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html)' 'Sara Pellegrini' 'usual Axon Framework 4' 'already holds two courses' 'collide on its version'; do printf '%s' "$p" | grep -qF -- "$s" || printf '%s\n' "$s"; done) && test -z "$miss" && printf '%s\n' "$p" | awk 'NR == 1 { ok = index($0, "seat") > 0 && index($0, "aggregate") > 0 } { if (!d && index($0, "DCB")) { d = NR; dok = index($0, "DCB") == index($0, "Dynamic Consistency Boundaries (DCB)") + 32 } if (!c && index(tolower($0), "consistency boundar")) c = NR } END { exit !(ok && d >= 2 && dok && c >= 2) }' && test "$(printf '%s\n' "$p" | grep -ciE 'transfer|schedul|waiting list|observab|Axon Server')" = 0 && test "$(printf '%s\n' "$p" | grep -ciE '(events?|them) (has |have )?(changed|change)|may change|none of those events|many concurrent|sequence number')" = 0 && printf '%s\n' "$p" | awk 'index($0, "this project") && $0 ~ /fixed number|up to [0-9]+ |bounded|limited number/ && $0 ~ /again|retr|rerun/ { ok = 1 } END { exit !ok }' && awk 'prev == "Paketo" && $0 == "Pellegrini" { ok = 1 } { prev = $0 } END { exit !ok }' "$v" && test "$(wc -l < "$v" | tr -d ' ')" = 76 && out=$(mise x -- vale --no-global --config .vale.ini --output=line "$r") && test -z "$out" && mise x -- typos --isolated --config _typos.toml --force-exclude "$r" && mise x -- editorconfig-checker && mise x -- reuse lint && mise x -- ./gradlew checkToolingInventory checkUpstreamRecords spotlessCheck --console=plain  # the jsj README gate, verbatim from the p44 plan (its Gradle part recorded passing by p44 on f6bbf00): head and Quick start checksums [HEAD=present EXPECT==present GUARD MUTATION: an edited title, badge or line below the lead turns it red]; paragraphs, at least two [HEAD=3 EXPECT>=2 GUARD MUTATION: a one-paragraph lead turns it red]; paragraphs, at most three [HEAD=3 EXPECT<=3 GUARD MUTATION: a fourth paragraph turns it red]; list, table, heading or quote lines [HEAD=0 EXPECT==0 GUARD MUTATION: a bullet list in the lead turns it red]; words [HEAD=340 EXPECT<=340 GUARD MUTATION: one word over the cap turns it red]; missing required strings [HEAD=0 EXPECT==0 GUARD MUTATION: dropping the version wording or the chapter 1 link turns it red]; scenario first and the name defined where first used [HEAD=present EXPECT==present GUARD MUTATION: the fedc2c2 lead exits 1]; later-phase words [HEAD=0 EXPECT==0 GUARD MUTATION: naming the event-store product turns it red]; accuracy guard [HEAD=0 EXPECT==0 GUARD MUTATION: the eq0 round-4 text counts 1]; retry attributed and bounded [HEAD=present EXPECT==present GUARD MUTATION: an unbounded or Axon-attributed retry turns it red]; vocabulary [HEAD=76 EXPECT==76 GUARD MUTATION: a new vocabulary entry turns it red]; Vale, typos, editorconfig-checker, reuse lint, checkToolingInventory, checkUpstreamRecords and spotlessCheck [HEAD=present EXPECT==present GUARD MUTATION: a Vale alert on a new link text turns it red]</automated>
    <automated>HP=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-p44-reader-test; t="$HP/sources/quotes.tsv"; p=$(awk 'NR > 6 && /^## /{exit} NR > 6 && NF' README.md); bad=0; printf '%s\n' "$p" | awk 'NR == 2 { i = index($0, ". "); n = index($0, "Dynamic Consistency Boundaries (DCB)"); ok = n > 0 && (i == 0 || n < i) && index($0, "Sara Pellegrini") > 0 && index($0, "](https://") > 0 } END { exit !ok }' || bad=1; mise x -- bash "$HP/check-quotes.sh" >/dev/null || bad=1; u=$(printf '%s\n' "$p" | grep -oE '\]\(https://[^)]+\)' | sed 's/^](//; s/)$//'); test -n "$u" || bad=1; for x in $u; do cut -f2 "$t" | grep -qxF -- "$x" || bad=1; done; test "$bad" = 0  # the p44 content gate: the name in the first sentence of paragraph 2 with Sara Pellegrini and a link there [HEAD=present EXPECT==present GUARD MUTATION: the b1a894c lead exits 1]; every p44 quote still in its saved page [HEAD=present EXPECT==present GUARD MUTATION: one changed word in a quote row turns it red]; every link of the lead has a quoted p44 source [HEAD=present EXPECT==present GUARD MUTATION: a link to an unquoted page turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test; o=$(head -n 1 "$H/outcome.txt"); d=$(cat "$H/decision.txt"); bad=0; rs=$(ls -d "$H"/out/r[1-6] 2>/dev/null); n=$(printf '%s\n' "$rs" | grep -c .); last=$(printf '%s\n' "$rs" | tail -n 1); dup=$(for x in $rs; do mise x -- jq -r '(.unexplained_terms + .outside_references) | unique[]' "$x/prose-verdict-9061.json" 2>/dev/null; done | sort | uniq -d); lp=0; if [ -n "$last" ] && mise x -- jq -e .pass "$last/prose-verdict-9061.json" >/dev/null 2>&1; then lp=1; fi; case "$o" in rejected) test "$d" != adopt || bad=1; test "$n" = 0 || bad=1; git diff --quiet a5b94b8 HEAD -- README.md || bad=1 ;; passed) test "$d" = adopt || bad=1; test "$n" -ge 2 || bad=1; test "$lp" = 1 || bad=1; awk '/^# /{s=1} s && /^## /{exit} s' README.md | cmp -s - "$last.lead.md" || bad=1; early=0; for x in $rs; do if [ "$x" != "$last" ] && mise x -- jq -e .pass "$x/prose-verdict-9061.json" >/dev/null 2>&1; then early=1; fi; done; test "$early" = 1 || bad=1; test -z "$dup" || bad=1; rd=$(ls "$H"/indep/read-[1-3].json | tail -n 1); mise x -- jq -e '[.structured_output.claims[] | select(.verdict == "false" or .verdict == "misleading")] | length == 0' "$rd" >/dev/null || bad=1; awk 'NR > 6 && /^## /{exit} NR > 6' README.md | cmp -s - "${rd%.json}.text.md" || bad=1; for u in $(awk 'NR > 6 && /^## /{exit} NR > 6' README.md | grep -oE '\]\(https://[^)]+\)' | sed 's/^](//; s/)$//; s|/$||'); do mise x -- jq -e --arg u "$u" 'any(.structured_output.claims[]; .evidence | contains($u))' "$rd" >/dev/null || bad=1; done; test "$last.lead.md" -nt "$rd" || bad=1 ;; stopped) test "$d" = adopt || bad=1; test "$n" -ge 1 || bad=1; ok=0; if [ "$lp" = 0 ] && { [ -n "$dup" ] || [ "$n" -ge 5 ] || [ "$(cat "$last.exit.txt")" = 2 ]; }; then ok=1; fi; if [ -e "$H/indep/read-3.json" ]; then ok=1; fi; test "$ok" = 1 || bad=1 ;; *) bad=1 ;; esac; test "$bad" = 0  # rejected: no round and README unchanged [HEAD=absent EXPECT==present GUARD MUTATION: a round run after a rejection turns it red]; passed: two to six labels, the last passed and read the lead in the tree, an earlier round passed, no item counted in two rounds, the last read clean, on the lead in the tree, citing every link, and the confirming round after it [HEAD=absent EXPECT==present GUARD MUTATION: a single lucky round, a text change after the read, or a pass claimed after an item counted twice turns it red]; stopped: a stop rule holds (an item counted twice, r5 or r6 failed, a second exit 2, or read 3 not clean) [HEAD=absent EXPECT==present GUARD MUTATION: stopping early with labels left and no repeated item turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test; d=$(git diff --name-only a5b94b8 HEAD -- . ':(exclude).planning') && test -z "$(printf '%s\n' "$d" | grep -vxF -e README.md -e scripts/adr/reader-test.sh -e scripts/adr/test-reader-test.sh -e docs/templates/adr.md | grep -v '^$')" && test -z "$(git status --porcelain -- . ':(exclude).planning')" && if [ "$(cat "$H/decision.txt")" = adopt ]; then cmp -s scripts/adr/reader-test.sh "$H/reader-test-new.sh"; else git diff --quiet a5b94b8 HEAD -- scripts docs README.md; fi  # files changed outside .planning since a5b94b8 beyond the four allowed [HEAD=0 EXPECT==0 GUARD MUTATION: a harness file in the checkout, an edited ADR or vocabulary turns it red]; uncommitted or untracked files outside .planning [HEAD=0 EXPECT==0 GUARD MUTATION: a stray file in the repository root turns it red]; the script as calibrated when adopted, everything as at a5b94b8 when rejected [HEAD=present EXPECT==present GUARD MUTATION: a script edited after calibration, or a rejected rule left committed, turns it red]</automated>
    <automated>H=/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test; S=.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md; Q=.planning/quick; bad=0; for f in 261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44 261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv 261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj 261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv 261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0; do grep -q '261202-qiy' "$Q/$f-SUMMARY.md" || bad=1; done; for h in 'Counting rule' 'Test-first' Calibration Decision 'Docs updated' 'Reader-test rounds' 'Independent reads' 'Final lead' Environment Gates Limitations 'Open items closed' Commits; do grep -q "^## $h" "$S" || bad=1; done; if [ "$(head -n 1 "$H/outcome.txt")" = passed ]; then grep -q '^outcome: passed$' "$S" || bad=1; else grep -q '^outcome: not-passed$' "$S" || bad=1; fi; mise x -- typos --isolated --config _typos.toml --force-exclude "$S" "$Q"/261202-p44-*/261202-p44-SUMMARY.md "$Q"/261202-kmv-*/261202-kmv-SUMMARY.md "$Q"/261202-jsj-*/261202-jsj-SUMMARY.md "$Q"/261202-idv-*/261202-idv-SUMMARY.md "$Q"/261202-eq0-*/261202-eq0-SUMMARY.md || bad=1; test "$bad" = 0  # the five earlier SUMMARYs point here [HEAD=0 EXPECT==5 GUARD MUTATION: an open item left without the qiy sentence turns it red]; this SUMMARY's sections [HEAD=absent EXPECT==present GUARD MUTATION: a missing section turns it red]; the outcome in the front matter matches outcome.txt [HEAD=absent EXPECT==present GUARD MUTATION: outcome passed on a stopped task turns it red]; spelling of the six SUMMARYs [HEAD=present EXPECT==present GUARD MUTATION: a misspelling in a SUMMARY turns it red]</automated>
  </verify>
  <done>Adopted: a round passed, the last independent read of the final committed lead reports no false and no misleading claim and cites every link, and a confirming round on that same text passed, within six labels and three reads, no item counted in two rounds, every revision justified by a real missing definition or a read finding; or a round rule stopped the task and the SUMMARY records why. Rejected: no round ran and README is unchanged. In every outcome the SUMMARY is complete, its outcome matches the harness, the five earlier open items point to it, and the six SUMMARY files are left uncommitted for the orchestrator.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| ADR subsections, README texts, controls and points → reader, follow-up, judge and independent-read agents (`claude -p`) | Repository text goes to fresh print-mode agents; the independent read also fetches public pages |
| agent answers → counted lists, verdicts, decision and SUMMARY | Model output is data; it reaches a count only through jq over schema-checked JSON |
| executor → measuring instrument | The executor that implements the rule also runs the calibration that decides on it, and revises the text it measures |
| shared script → every ADR consumer | `scripts/adr/reader-test.sh` is the gate of every ADR with a Coming from aggregates subsection |
| temporary harness → repository | Harness copies and raw answers live under `$TMPDIR`, outside the checkout |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-qiy-01 | Tampering | Counting rule tuned until the controls or the leads come out right | high | mitigate | The prompt, schema, check, counting program and verdict are fixed as blocks before any run; `setup.sh` requires the script to carry them verbatim and the 020e417 reader and judge prompts unchanged; one candidate, no fallback, no prompt change; all fourteen runs in a fixed interleaved order before `decide.sh` decides (Task 2 verify 1) |
| T-qiy-02 | Elevation of privilege | Loosening of the ADR and README gate: an unexplained term no longer counted | high | mitigate | Each reader's reported list is a subset of its listed list and only a well-formed false entry for the same term drops a term; a missing, malformed or mismatched follow-up counts (suite cases); N1 and N2 must still fail with the name counted, N2 by at least two readers per run (Q1, Q2) |
| T-qiy-03 | Tampering | ADR results changed by the new rule | medium | mitigate | All six ADR consumers run once under the edited script (Q4), each with a copy of the script it ran; any failure rejects the rule and restores both scripts byte-identical to 020e417 (Task 2 verify 2) |
| T-qiy-04 | Repudiation | README pass by lucky rounds or by revising around the instrument | medium | mitigate | A pass needs a passing round, a clean independent read and a passing confirming round on the same text, within six labels; a revision only for a real missing definition checked against the lead and recorded; an item counted in two rounds stops the task (Task 3 verify 3) |
| T-qiy-05 | Spoofing | Instructions planted in a page fetched by the independent read | medium | mitigate | The read has Read, Grep, Glob and WebFetch only, in safe mode, so it cannot write or run anything; its output is data checked by jq; claim fixes rest on the repository or the p44 quotes, which `check-quotes.sh` re-verifies |
| T-qiy-06 | Elevation of privilege | Agents run by the script | low | mitigate | Reader, follow-up and judge keep `--tools ""`, `--safe-mode`, `--no-session-persistence` and run from the output directory; the suite asserts it for follow-up calls too, with the reader's system prompt and model `sonnet` |
| T-qiy-07 | Repudiation | Claims of the README lead | medium | mitigate | Every revision keeps the jsj README gate and the p44 content gate; outside claims rest only on p44 quote rows; the independent read checks code and sources with file, line or URL evidence |
| T-qiy-08 | Tampering | Unchanged README regions and other files | low | mitigate | SHA-256 of the first six lines and of the region from `## Quick start`; the scope gate allows four files outside `.planning` and nothing uncommitted |
| T-qiy-09 | Information disclosure | Text sent to the model provider and pages fetched | low | accept | The repository and the fetched pages are public; requests carry no personal data; the independent read is told to skip `.planning/` and `.claude/` |
| T-qiy-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install is in scope; the work uses Claude Code and the tools pinned in `mise.toml` and `mise.lock` through `mise x --` |
</threat_model>

<verification>
- The suite failed on the unchanged script only in the follow-up cases and passes on the new script; the script
  carries the rule's blocks verbatim and the 020e417 prompts unchanged; the tracer run on N2 went end to end (Task 1).
- The decision equals `decide.sh` over fourteen runs made in the fixed interleaved order before it; adopted means one
  commit of the script, its tests and the template with every check passing; rejected means both scripts restored to
  020e417 and the template untouched (Task 2).
- Adopted: the README lead passes a round, a clean independent read and a confirming round, or a round rule stopped the
  task; the jsj README gate and the p44 content gate pass on the final tree; nothing outside the four allowed files
  changed (Task 3 verify 1 to 4).
- The SUMMARY has every section and the outcome of `$H/outcome.txt`; the five earlier open items point to it (Task 3
  verify 5).
</verification>

<success_criteria>
- The reader test counts a listed term only when the reader's own follow-up asks for a definition the text lacks, with
  every malformed or missing follow-up failing safe, in the one script the ADR gate and the README share, documented
  consistently in the script header, the test header and the ADR template; or, when the calibration rejects it, the
  script is exactly as before and the evidence says which condition failed.
- Under the adopted rule both negative controls still fail with the name counted, the explained leads E5 and E7 no
  longer count it, and all six ADR consumers still pass.
- The README lead passes the adopted reader test in a round, after a clean independent read and in a confirming round,
  with its title, badges and everything from `## Quick start` unchanged; or a rule stopped it with the evidence.
- The author gets every run, follow-up request, decision, round and read in the SUMMARY, and the earlier open items
  point to it.
</success_criteria>

<output>
Create `.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md` (Task 1 step 6,
Task 2 step 5, Task 3 step 7) and close the open items of the p44, kmv, jsj, idv and eq0 SUMMARYs (Task 3 step 8);
leave the six SUMMARY files uncommitted for the quick-task orchestrator's docs commit. When the task stops early (a
failed harness check, a rejected or incomplete calibration, a round or read rule), the SUMMARY records the evidence up
to that point with `outcome: not-passed`; nothing is pushed in any case.
</output>
