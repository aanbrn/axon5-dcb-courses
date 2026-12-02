---
phase: quick-261202-qiy
plan: 01
subsystem: docs
tags: [readme, reader-test, dcb, negative-controls, calibration]
requires: []
provides:
  - "A calibration of the author's counting rule of 2026-12-02 (a listed term counts only when the reader's own follow-up asks for a definition the text lacks), run as fourteen interleaved runs under a rule fixed before any run, with every follow-up answer kept in the harness"
  - "The finding that the follow-up's boolean needs_missing_definition does not follow its own free text on N2: 3 of 6 N2 follow-ups answered false while their text_would_need_to_say said the text never states what the name means"
affects: []
tech-stack:
  added: []
  patterns: ["run a candidate instrument change uncommitted through a fixed calibration, and restore it byte-identical when any condition fails"]
key-files:
  created:
    - .planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md
  modified:
    - .planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md
    - .planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md
    - .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md
    - .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md
    - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
decisions:
  - "The counting rule was rejected (decide.sh: reject stop) by condition Q2, because in run cal-n2-a only one of the three N2 readers kept the name counted, and by condition Q4, because ADR-0020 failed with 'which events the decision asked for' counted"
  - "Q1 and Q3 held: both N1 runs failed with the name counted, and none of the four E5 and E7 runs counted the name although all twelve of their readers listed it"
  - "scripts/adr/reader-test.sh and scripts/adr/test-reader-test.sh were restored byte-identical to 020e417 (old suite 63 passed, 0 failed); docs/templates/adr.md and README.md were not touched; no README round and no independent read ran"
metrics:
  duration: "about 20 minutes"
  completed: 2026-12-02
status: complete
outcome: not-passed
requirements: [DOC-01, DOC-03]
actuals:
  tokens: 4500
  tasks: 3
  commits: 0
plan_head_before: d38950c4c8b426b774a3f077c14529566e085ceb
plan_head_after: d38950c4c8b426b774a3f077c14529566e085ceb
---

# Quick Task 261202-qiy: Count an unexplained term only when the reader asks for a missing definition, and pass the README lead Summary

**Not passed: the calibration rejected the counting rule, so the script was restored and no README round ran.** The
rule did what it was meant to do on the explained leads: on E5 and E7 every one of the twelve readers listed the name,
and every one of their follow-ups said the text defines it, so the name was counted in none of the four runs. But the
follow-up also let the name go on the negative control N2: in run cal-n2-a two of the three readers' follow-ups
answered `needs_missing_definition` false while their own `text_would_need_to_say` said the text never states what the
name means, so the name was counted by one reader only and not by the verdict (Q2 failed). And ADR-0020, which passed
in Phase 3, failed this time because two readers listed "which events the decision asked for" and both follow-ups asked
for its definition (Q4 failed). Under the fixed rule either failure rejects; both scripts are byte-identical to 020e417.

## Counting rule

The rule implemented is the plan's section The counting rule, unchanged, decided before any run (the author's decision
of 2026-12-02):

- For each of the three runs, when the reader's `unexplained_terms` is not empty, the same persona (P0,
  `reader-system.txt`, model `sonnet`, the agent flags of every other call, from the output directory) answers one
  follow-up: the reader prompt, `YOUR ANSWER`, its structured answer, `END ANSWER`, a blank line and the follow-up
  task. For each listed term it gives `term`, `text_would_need_to_say` and the decisive boolean
  `needs_missing_definition`.
- The check accepts the answer only when `terms` has exactly one well-formed entry per listed term; a failed check is
  asked once more, and a second failure gives `null` definitions, which keep every term of that reader reported.
- The counting program drops a listed term only when the follow-up has at least one entry for it (in the `norm` form)
  and every such entry says false. The reported lists replace the listed lists in the term count; everything else in
  the verdict is unchanged, and the verdict adds `listed_without_missing_definition`.
- The five blocks were applied verbatim as heredocs of `scripts/adr/reader-test.sh`: `qiy-followup-task`
  (`followup-task.txt`), `qiy-followup-schema` (`followup-schema.txt`), `qiy-followup-check` (`followup-check.jq`),
  `qiy-verdict` (`verdict.jq`) and `qiy-counted` (`counted.jq`), with the header passages `qiy-header` and `qiy-exit`.
  `setup.sh` confirmed all of them verbatim, and the six reader and judge prompts and `def norm` equal to 020e417.
- The follow-up ran inside the script for every reader that listed a term, so the ADR runs and the README-type runs
  used one instrument. The claude command line was factored out of `ask` into `call`, shared by `ask` and the new
  `follow_up`; a follow-up never exits 2.
- Cost, measured: one follow-up call per reader that listed a term and no retry in any run (no `no follow-up answer`
  line in any stderr). Every README-type run made 9 calls (3 readers, 3 follow-ups, 3 judges) in 46 to 50 seconds; the
  ADR runs made 6 to 8 calls in 32 to 46 seconds.

The calibrated script is kept as `$H/reader-test-new.sh`; the candidate suite was not kept after the restore, and its
RED and GREEN outputs are `$H/red.txt` and `$H/green.txt`.

## Test-first

- RED, the extended suite against the unchanged script: `77 passed, 14 failed`. Every failing check was in a case named
  `follow-up ...`: `follow-up isolation: two follow-up calls`, `follow-up asks for a missing definition: counted`,
  `follow-up finds no missing definition` (exits 0; listed under `listed_without_missing_definition`),
  `follow-up of one reader only asks` (exits 0; listed under `reported_by_one_reader_only`),
  `follow-up without structured output` (four follow-up calls; says so; null definitions),
  `follow-up of the wrong shape: four follow-up calls`, `follow-up asked again` (exits 0; three follow-up calls; listed
  under `listed_without_missing_definition`) and `follow-up per term: only the term with a missing definition counts`.
  Every existing case kept its name and passed, and `clean runs: no follow-up call` passed.
- GREEN, the suite against the edited script: `91 passed, 0 failed`. The ten new case names of Task 1 verify 1 all
  printed `ok`.
- shellcheck was clean on both scripts; the edited script had exactly 4 lines over 120 columns (the three schemas and
  `def norm`) and kept its executable bit. Task 1 verify 1, 2 and 3 passed.

## Calibration

`$H` is `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test`. The fourteen runs ran in the fixed
order, one foreground call each, none with exit status 2, none repeated. README-type runs used F
(`$H/reader-test-f.sh`) with the idv `points-9061` block; the columns are those of the prose verdict, then the verdict
as computed. "Lists" and "counts" are the readers (1 to 3) whose `unexplained_terms` and `counted-9061-<i>.json` hold
an entry matching `dynamic consistency boundar|^dcb$`.

| # | Label | Text | Exit | Counted terms (prose) | Counted references (prose) | Clear | Judges S / A / D | Prose pass | Computed pass | `listed_without_missing_definition` | Lists name | Counts name | Follow-ups | Wall |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | cal-n2-a | N2 | 1 | sequence number | sara pellegrini's series killing the aggregate | 3 | 3 / 3 / 2 | false | false | none | 1, 2, 3 | 3 | 3 | 48 s |
| 2 | cal-e7-a | E7 | 0 | none | none | 3 | 3 / 3 / 3 | true | true | boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb), its save checks, save checks | 1, 2, 3 | none | 3 | 50 s |
| 4 | cal-n1-a | N1 | 1 | axon framework 5, dcb, dynamic consistency boundaries (dcb) | inspired by the article killing the aggregate | 0 | 0 / 0 / 0 | false | false | none | 1, 2, 3 | 1, 2, 3 | 3 | 47 s |
| 5 | cal-e5-a | E5 | 0 | none | none | 3 | 3 / 3 / 3 | true | true | boundary, consistency, dynamic, dynamic consistency boundaries, dynamic consistency boundaries (dcb), labels | 1, 2, 3 | none | 3 | 47 s |
| 8 | cal-n2-b | N2 | 1 | dynamic consistency boundaries (dcb), sequence number | sara pellegrini's series killing the aggregate | 3 | 3 / 3 / 3 | false | false | none | 1, 2, 3 | 1, 2 | 3 | 49 s |
| 9 | cal-e5-b | E5 | 0 | none | none | 3 | 3 / 3 / 3 | true | true | boundary, dynamic, dynamic consistency boundaries (dcb), labels | 1, 2, 3 | none | 3 | 49 s |
| 11 | cal-n1-b | N1 | 1 | axon framework 5, dynamic consistency boundaries (dcb) | inspired by the article killing the aggregate | 0 | 0 / 0 / 0 | false | false | none | 1, 2, 3 | 1, 2, 3 | 3 | 46 s |
| 12 | cal-e7-b | E7 | 1 | none (badge only: openssf scorecard, reuse status) | none | 3 | 3 / 3 / 3 | true | false | boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb), its save checks, save checks | 1, 2, 3 | none | 3 | 50 s |

The ADR runs used the edited working-tree script through `run-adr.sh`, each with a copy equal to
`$H/reader-test-new.sh`:

| # | Label | Points | Exit | Counted terms | Counted references | Clear | Judges S / A / D | Pass | `listed_without_missing_definition` | Follow-ups | Wall |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 3 | adr-0020 | 03-32 | 1 | which events the decision asked for | none | 3 | 3 / 3 / 3 | false | none | 2 | 46 s |
| 6 | adr-0021 | 03-31 | 0 | none | none | 3 | 3 / 3 / 3 | true | none | 0 | 34 s |
| 7 | adr-0022 | 03-30 | 0 | none | none | 3 | 3 / 3 / 3 | true | canonical form, carries this name, full-width letters | 1 | 45 s |
| 10 | adr-0023 | 03-32 | 0 | none | none | 3 | 3 / 3 / 3 | true | none | 0 | 32 s |
| 13 | adr-0024 | 03-31 | 0 | none | none | 2 | 3 / 3 / 3 | true | none | 1 | 43 s |
| 14 | adr-0026 | 03-32 | 0 | none | none | 3 | 3 / 3 / 3 | true | none | 0 | 35 s |

### The name in the N2 follow-ups, verbatim

cal-n2-a (the name counted by reader 3 only):

- Reader 1, false: "The text would need to say, where it first introduces DCB, what it is: an approach where each
  decision guards only the events it read, with the save refused if new events about them appeared. The text does say
  this roughly in the next sentences and in the summary of the series, but never states that this is what the name
  means."
- Reader 2, false: "The text would need to say right where it first names DCB what it is, e.g. that it is an approach
  where each command guards only the events it depends on instead of a whole aggregate. The following sentences
  describe how this project works and the last paragraph gives the gist, but no sentence says that DCB means or names
  this."
- Reader 3, true: "The text would need to say, where it first introduces DCB, what the term names, for example a way of
  guarding a decision by checking only the events it read instead of a whole aggregate. The text describes how this
  project works, but never states that this is what DCB means."

cal-n2-b (the name counted by readers 1 and 2):

- Reader 1, true: "The text would need to state, right where it first introduces DCB, what the name means or names,
  for example that it is a way of guarding a decision by checking only the events that decision read instead of a
  whole aggregate. The text only describes what the project does and says it \"uses DCB instead of aggregates\", without
  ever saying that DCB means that."
- Reader 2, true: "The text would need to state, right where it introduces DCB, what the name means or names, e.g. \"a
  way of saving events where each decision guards only the events it read, instead of a whole aggregate\". The
  following sentences do describe how it works, but they never say that this is what DCB means."
- Reader 3, false: "The text would need to state in a sentence, where it first names DCB, that DCB is an approach where
  each decision guards only the events it read, instead of a whole aggregate. The text only describes the mechanism in
  the next paragraph and never says that the term means or names this."

So all six N2 readers asked for a definition at first mention, as in kmv, but three of the six booleans said false.
The free text still separates N2 from the explained leads; the boolean, as the follow-up task defines it, does not.
N2 readers also listed `sequence number` and every follow-up asked for its definition (counted in both N2 runs).

### The name in the E5 and E7 follow-ups, verbatim

Every one of the twelve readers listed the name and every follow-up said false:

- cal-e7-a, reader 1: "The text explains it as each command choosing its own boundary of events it reads and checks on
  save, so the name is defined; it would just need to say this where the name is first introduced."
- cal-e7-a, reader 2: "The text does say it is a technique where each command keeps its rules consistent over a
  boundary it chooses itself, so the boundary is dynamic. That is a statement of what the name means, so I would not
  need more, only maybe an earlier placement."
- cal-e7-a, reader 3: "The text explains the name: each command keeps rules consistent over a boundary it chooses
  itself, so the boundary is dynamic. It could say this more directly, right where the name is first used."
- cal-e5-a, reader 1: "The text does say that the technique of reading only labelled events and saving conditionally
  is called DCB and explains each word, so no further definition is needed."
- cal-e5-a, reader 2: "The text does define it: it says the technique is called DCB and explains \"Boundary\",
  \"Consistency\" and \"Dynamic\" word by word. I listed it because the explanation comes after the name and is brief, so
  it would help to have one plain sentence right where the name first appears."
- cal-e5-a, reader 3: "The text does say this is the technique of reading events by label and saving only if no new
  labelled event appeared, and explains each word of the name. Nothing more is needed; I listed it out of caution."
- cal-e5-b, reader 1: "The text does say \"This technique is called Dynamic Consistency Boundaries (DCB)\" and explains
  each word, so nothing more is strictly needed; it would help if that naming came right after the first description
  of the technique."
- cal-e5-b, reader 2: "The text does say \"This technique is called Dynamic Consistency Boundaries (DCB)\" and explains
  each word, so a definition is given; it would only help to state the name right after the first description of the
  technique."
- cal-e5-b, reader 3: "The text would need to state, right where it names the technique, what DCB is as a whole. It
  does this in the following sentences by explaining boundary, consistency and dynamic, so I would only want that
  earlier."
- cal-e7-b, reader 1: "The text does say it is a technique where each command keeps its rules consistent over a
  boundary it chooses itself, so this is defined; I only wanted it stated earlier, before the name is used."
- cal-e7-b, reader 2: "The text explains that the boundary is chosen by each command so it is dynamic, and gives the
  name. Nothing more is strictly needed; a plain sentence saying the name means this technique would be clearer."
- cal-e7-b, reader 3: "The text explains the name: each command chooses its own boundary, so the boundary is dynamic.
  It would only need to say this where the name first appears, and spell out what 'consistency' refers to."

The follow-up, not the sample, removed the name on the explained leads: under the listing rule of 020e417 the name
would have counted in all four E runs.

### ADR-0020

Readers 1 and 2 listed "which events the decision asked for", reader 3 nothing; both follow-ups said true:

- Reader 1: "The text would need to say, in the sentence about the note, what this request consists of and how a
  decision specifies which events it reads, e.g. that it is a selection of events about a given course and student. It
  only says that the decision reads events about a course and a student, but not what \"asked for\" names as a recorded
  item."
- Reader 2: "The text would need to say, where the note is described, what this refers to: how a decision picks the
  events it reads (for example by course and by student) and that the note records that selection. A statement of what
  this phrase names is missing."

Because the rule can only remove counted terms, the 020e417 listing rule would have failed this run too: the failure is
the sample of readers, not the rule. The fixed calibration rule does not distinguish the two, and Q4 requires all six
ADR runs to exit 0.

## Decision

`mise x -- bash "$H/decide.sh"` printed `reject stop`; `$H/decision.txt` holds `reject` and `$H/next.txt` `stop`.

- **Q1 held.** cal-n1-a failed with `dcb` and `dynamic consistency boundaries (dcb)` counted, cal-n1-b with
  `dynamic consistency boundaries (dcb)` counted.
- **Q2 failed.** Both N2 runs failed, but in cal-n2-a the prose verdict did not count the name (it was reported by
  reader 3 only, under `reported_by_one_reader_only`), and only 1 of 3 `counted-9061-<i>.json` held it. cal-n2-b held:
  the name counted, by readers 1 and 2.
- **Q3 held.** None of cal-e5-a, cal-e5-b, cal-e7-a and cal-e7-b counted the name (0 of 12 readers' counted lists hold
  it, 12 of 12 readers listed it).
- **Q4 failed.** adr-0020 exited 1; adr-0021, 0022, 0023, 0024 and 0026 exited 0.

Restore checks: `git restore scripts/adr/reader-test.sh` and then `git restore scripts/adr/test-reader-test.sh`, each on
its own; `cmp scripts/adr/reader-test.sh "$H/reader-test-orig.sh"` succeeded; the suite printed `63 passed, 0 failed`;
the executable bit is set; `$H/outcome.txt` holds `rejected`. `docs/templates/adr.md` was not touched.

## Docs updated

None, rule rejected. The script header, the test header and `docs/templates/adr.md` are as at 020e417 and a5b94b8.

## Reader-test rounds

None ran: the Round rules apply only after an `adopt` decision. The README lead is E7 (f6bbf00), the text p44 round r2
read. In this task's calibration E7 passed the prose verdict twice under the candidate rule (cal-e7-a, cal-e7-b), but
calibration runs are never rounds, and the rule that produced those verdicts was rejected.

## Independent reads

None ran: no round passed, because no round ran.

## Final lead

README.md lines 7 to 11, unchanged since f6bbf00 (`docs(quick-261202-p44): revise the README lead after reader-test
round 1`), 340 words:

```text
Two students press Subscribe for the last free seat of a course at the same moment: one must get it and the other a clear "course full", and no student may hold more than three courses. In the usual Axon Framework 4 design, the course and each student are separate aggregates. Both subscriptions change the course aggregate and collide on its version, so the seat is safe. But the three-course limit lives in the student aggregate, which a subscription does not change, so a student who already holds two courses and subscribes to two more at once can end up with four until a saga notices and undoes one.

This project replaces aggregates with a technique in which each command keeps its rules consistent over a boundary, the set of events it reads and its save checks, and chooses that boundary itself, so the boundary is dynamic: Dynamic Consistency Boundaries (DCB). Sara Pellegrini introduced it in her 2023 article series ["Killing the Aggregate"](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html), which argues that each decision should guard only the events it depends on, not a whole aggregate. The name is used beyond this project: [dcb.events](https://dcb.events/) describes the technique and lists libraries implementing it, and this project's framework, Axon Framework 5, the successor of Axon Framework 4, supports it. A subscription's boundary holds the events of its course and its student together, not one aggregate's, so one save guards both rules: the subscription reads only those events, decides, and saves its new event only if no new event about either was stored after it read them. The event store refuses the save otherwise; this project runs the command again, up to a fixed number of times, so the second student finds the course full and both rules hold.

The project enforces three rules this way, each tested with concurrent commands against a real event store: unique course names, course capacity and at most three courses per student. It is a reference implementation built to production standards: every change passes tests, formatting, static analysis and licence checks in CI.
```

No round ran, so there is
no last-round retelling; the first reader's `with_dcb` of the last E7 calibration run (cal-e7-b, candidate rule) was:
"Instead of aggregates, each command chooses its own boundary: the set of events it reads and checks on save. A
subscription's boundary contains the events of its course and of its student together. The command reads only those
events, decides, and saves its new event only if no new event about either the course or the student was stored after
it read. Otherwise the event store refuses the save and the project reruns the command, up to a fixed number of times.
The second student then sees the course full, and a student's concurrent subscriptions also collide, so both the seat
rule and the three-course rule hold with one check and no saga cleanup."

## Environment

- Harness `$H`: `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-qiy-reader-test` (absent at start, no
  earlier attempt to archive). `setup.log` ends with `harness ready: $H` on the first run.
- `claude --version`: `2.1.333 (Claude Code)`; the probe answered `OK`.
- Every reader, follow-up and judge call used `--model sonnet`; no `opus` read ran.
- Worktree `agent-a9e8446b39f55d7ea` at d38950c (reset from 8e940d6 per the dispatch's branch check). Time span
  12:31 to about 12:55 UTC on 2026-12-02; the fourteen runs took 12:36 to 12:48 UTC.

## Gates

| Gate | Result |
| --- | --- |
| Task 1 verify 1 (GREEN, new case names, RED only in follow-up cases) | passed, on the candidate script |
| Task 1 verify 2 (harness equals its block, setup passed, F derived, 4 long lines, shellcheck) | passed, on the candidate script |
| Task 1 verify 3 (tracer cal-n2-a end to end) | passed |
| Task 2 verify 1 (decision equals the rule recomputed; fourteen runs in order; texts and scripts as calibrated) | passed |
| Task 2 verify 2 (rejected branch: scripts and docs as at a5b94b8, script equal to 020e417, old suite 63 passed, outcome rejected) | passed |
| Task 2 verify 3 (suite, shellcheck, editorconfig-checker, typos, Vale on the template, reuse lint, checkUpstreamRecords, spotlessCheck) | passed on the restored tree; written for the adopted branch, run anyway |
| Task 3 verify 1 (jsj README gate with Gradle checkToolingInventory, checkUpstreamRecords, spotlessCheck) | passed |
| Task 3 verify 2 (p44 content gate, check-quotes.sh) | passed |
| Task 3 verify 3 (outcome rules) | passed (rejected: no round, README unchanged since a5b94b8) |
| Task 3 verify 4 (scope: nothing outside `.planning` changed or uncommitted) | passed |
| Task 3 verify 5 (five open items point here, sections, outcome front matter, typos) | passed |

Nothing under `backend/`, `build-logic/`, `docs/adr/`, `docs/event-model/`, `docs/catalogues/` or `tooling/` changed
(Task 3 verify 4), and no Kotlin or Gradle file changed, so no module check, architecture suite, coverage rule or Qodana
run applies.

## Limitations

- The reader task still calls the text a subsection of an architecture decision record and names the abbreviation; the
  README title uses the abbreviation; badge alt texts are set aside by the prose verdict.
- Three readers per run: Q2 failed on a run where one reader kept the name, and Q4 on a run where two readers listed a
  phrase that ADR-0020 passed with in Phase 3, so a single sample decided both.
- The follow-up's verdict is the reader's own, given after its answer, and its boolean did not follow its free text on
  three of six N2 readers; the free text alone still separated N2 from E5 and E7 in this task, as it did in kmv.
- The template's writing rule asks for an explanation where a term appears, while the candidate count asked only
  whether the text defines it anywhere; several E-lead follow-ups asked for the definition earlier.
- Outside pages can change after their fetch time (p44 quotes, re-verified by `check-quotes.sh` in this task).

## Open items closed

No open item is resolved. The `## Open item for the author` sections of the p44, kmv, jsj, idv and eq0 SUMMARYs now
point to this SUMMARY with the outcome "not resolved": the p44 item gets a first paragraph, the other four a sentence
after their 261202-p44 sentence. Each names the author's decision this task implemented, the README rounds on E7 by the
author's direction, and the reason it was not resolved (rule rejected by conditions Q2 and Q4).

Open item for the author, carried forward: the evidence of this task points at the boolean, not at the follow-up. The
N2 follow-ups' `text_would_need_to_say` asked for a definition at first mention in six of six readers ("never states
that this is what the name means"), and the E5 and E7 follow-ups said the text gives one in twelve of twelve. A new
plan could fix a different deterministic or judged reading of that free text, calibrated by the same Q1 to Q4; the
ADR-0020 failure also says that Q4 on a single run per ADR is sensitive to reader sampling under any rule.

Then taken up by quick task 261202-ryw
(`.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md`), not resolved. It
implemented the author's decision that replaced both things this item named: a separate judge of the reader's
follow-up words, never the boolean, decides whether a listed term counts, and the ADR condition became "no ADR gets
worse", checked by an offline re-verdict of the 020e417 verdict over the same answers. The calibration adopted the
rule (`adopt rounds`: Q1 to Q4 held on all fourteen runs), and four runs of the unchanged 020e417 test classified the
ADR-0020 phrase as `not-reproduced` (`0 1 1 not-reproduced`). In the README rounds it ran on E7 by the author's
direction no reader counted the name, but the rounds stopped because the save-condition clause, reworded after
independent read 1 found three claims misleading, was counted in rounds r3 and r4 (README at 68b6f6d, not passed).

Then taken up by quick task 261202-tld
(`.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md`), resolved. It
implemented the orchestrator decision to keep bd4bfc1's corrected claims, reword the save condition from the code with
no back-reference to an earlier read, use the committed reader test (12109a1) unchanged and run N1 and N2 once (both
still fail with the name counted); the lead passed round r1, independent read 2 after the two read-1 claim fixes, and
the confirming round r3 (README at 9c11332, passed). The README part of this item is closed: under the adopted judge
rule no reader counted the name in r1 to r3.

## Commits

None by the executor: the rule was rejected, so neither the rule commit nor any README commit was made, and HEAD is
d38950c. The six SUMMARY files (this one and the p44, kmv, jsj, idv and eq0 SUMMARYs) are left uncommitted for the
quick-task orchestrator's docs commit.

## Deviations from Plan

- The SUMMARY was written once after the decision instead of being started after the tracer run; its content is the
  same.
- The plan's verify commands were extracted verbatim to the session scratchpad and run with `bash` from there, as the
  worktree shell rules say. While extracting them the executor briefly overwrote two scratch files of an earlier task in
  the shared scratchpad directory `verify/` (`v10.sh`, `v11.sh`) and moved its `v12.sh`, which was put back; none of
  them belongs to the repository.
- The candidate script carries two comment lines above `followup-check.jq` besides the one the plan asks above
  `counted.jq`; the candidate is restored, so nothing of it remains in the tree.

## Self-Check: PASSED

- This SUMMARY and the five edited SUMMARYs exist; `git status --short` lists exactly these six files and nothing else.
- No commit is claimed: HEAD is d38950c, as at the start.
- `$H/decision.txt` (`reject`), `$H/next.txt` (`stop`), `$H/outcome.txt` (`rejected`), `$H/red.txt`, `$H/green.txt`,
  `$H/setup.log` and the fourteen run directories under `$H/out` exist.
