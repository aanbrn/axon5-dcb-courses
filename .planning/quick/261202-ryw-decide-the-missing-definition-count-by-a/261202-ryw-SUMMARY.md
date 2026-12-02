---
phase: quick-261202-ryw
plan: 01
subsystem: docs-tooling
tags: [reader-test, adr, readme, calibration, dcb]
requires:
  - 261202-qiy follow-up blocks and candidate script
  - 020e417 reader test
provides:
  - reader test whose count of a listed term is decided by a separate judge of the reader's own follow-up words
  - ADR-0020 finding over four runs of the unchanged 020e417 test
affects:
  - every ADR with a Coming from aggregates subsection (scripts/adr/reader-test.sh is their gate)
  - README.md lead
tech-stack:
  added: []
  patterns:
    - fail-safe judged count (only a well-formed judge false for every entry of the term drops it)
    - offline re-verdict of the old rule over the same raw answers
key-files:
  created: []
  modified:
    - scripts/adr/reader-test.sh
    - scripts/adr/test-reader-test.sh
    - docs/templates/adr.md
    - README.md
decisions:
  - The definition-judge counting rule was adopted by decide.sh (adopt rounds) after all eighteen runs
  - ADR-0020 phrase "which events the decision asked for" classified not-reproduced (0 1 1)
  - The README rounds stopped because one item was counted in rounds r3 and r4
metrics:
  duration: 42 min
  completed: 2026-12-02
status: complete
outcome: not-passed
actuals:
  tokens: 30000
  tasks: 3
  commits: 3
commits: 3
plan_head_before: 5927623a1cc132f2410043ad1147af4344539757
plan_head_after: 68b6f6d
---

# Quick Task 261202-ryw: Decide the missing-definition count by a judge of the reader's own words Summary

The reader test now counts a quoted term unless a separate definition judge, reading only the term and the reader's own
follow-up words, finds no request for a missing definition. The calibration adopted the rule: N1 and N2 still fail
with the name counted, E5 and E7 never count it, and no run gets worse. ADR-0020's phrase was not reproduced. The
README lead passed round r1 under the new rule. Independent read 1 found three claims misleading. After those fixes,
read 2 was clean, but the confirming round r2 counted a phrase introduced by the fixes. Its rewording was then counted
in rounds r3 and r4, so the stop rule ended the rounds: `outcome: not-passed`.

## Counting rule

The rule of the plan's section The counting rule was fixed before any run and implemented verbatim. Its blocks are
`ryw-definition-system`, `ryw-definition-task`, `ryw-definition-schema`, `ryw-definition-check`, `ryw-counted`,
`ryw-judge-function`, `ryw-loop-counted`, `ryw-loop-print`, `ryw-header` and `ryw-exit`. The qiy follow-up and verdict
blocks, the qiy functions `conforms`, `call`, `ask` and `follow_up`, the six 020e417 prompts and `def norm` are
unchanged. `setup.sh` checked all of this and printed `harness ready`.

- Reader: unchanged (020e417).
- Follow-up: unchanged from the qiy candidate (same persona, same task and schema, boolean included). It runs only
  for a reader that lists a term, is asked once more on a failed check, and writes `null` when no answer fits twice.
- Definition judge: one call per reader whose follow-up fits, with its own system prompt. Its prompt is the task, a
  blank line, `REQUESTS` and the jq projection `[.terms[] | {term, request: .text_would_need_to_say}]`. It never sees
  the subsection, the retelling or the boolean. It is checked by `definition-judge-check.jq` with `$k` = the number of
  follow-up entries and asked once more on a failure. After two failures it writes `null`, every listed term of that
  reader counts, and it never exits 2.
- Count: a listed term is dropped only when the follow-up has at least one entry for it (in the `norm` form) and, for
  every such entry j, judgement entry j is an object naming the same term with `asks_for_missing_definition` false.
  Everything else keeps it. `needs_missing_definition` is never read.
- Verdict: the qiy verdict (counted lists in the term count, `listed_without_missing_definition`, every other field and
  the pass rule as 020e417).
- The planner's decisions, followed as written: the follow-up stays as qiy calibrated it; the judge reads only the
  reader's words; one judge call per reader; the judge echoes each term; "When the reader's words do not settle it,
  true"; four ADR-0020 runs that never decide; point 2 checked on all fourteen calibration runs.
- Cost, measured: every README-type run made 12 calls (3 readers, 3 follow-ups, 3 definition judges, 3 judges, every
  answer fitting the first time), in 55 to 66 s. ADR runs made 6 calls (no reader listed a term), except adr-0022 with 8
  (one follow-up, one definition judge), in 33 to 46 s. No follow-up or definition judge needed a second attempt in any
  run.

## Test-first

- RED, the final suite against the unchanged 020e417 script: `89 passed, 23 failed`. Every `FAIL` was in a
  `follow-up` case: isolation, judged to ask, judged not to ask, boolean true judged not to ask, one reader only judged
  to ask, without structured output, of the wrong shape, asked again, per term, judge without structured output, judge
  of the wrong shape, judge asked again. Every existing case passed. On 020e417 the cases "boolean false, judged to
  ask", "for another term" and "judge naming another term" pass, because 020e417 counts every listed term.
- RED-qiy, the final suite against the qiy candidate (`$H/red-qiy`): `93 passed, 19 failed`. Every `FAIL` was in a
  `follow-up` case: isolation, boolean false judged to ask, boolean true judged not to ask, without structured output,
  asked again, per term, judge without structured output, judge of the wrong shape, judge asked again, judge naming
  another term. Both boolean-contradiction cases are among them, so the suite tells the qiy rule from this one.
- GREEN, the final suite against the new script: `112 passed, 0 failed` (the 020e417 suite had 63). shellcheck is
  clean on both scripts, and shfmt (`-i 2`) is clean. The script has exactly 5 lines over 120 columns (the four schemas
  and `def norm`) and is executable.
- New suite pieces: the stand-in tells its role from the schema in the order the plan gives (`definition`,
  `followup`, reader, judge) and records `<role>.<k>.system` and `<role>.<k>.model`. The helpers `followup`,
  `definition`, `asks` (plus `request`, one marked follow-up entry) and `holds_null` are new. `every_call` reads a
  missing counter as 0 calls, and `no_agent_ran` covers all four roles. Case 1 asserts `clean runs: no follow-up call`
  and `clean runs: no definition judge call`. Cases 2 to 5 give every listing reader a follow-up and a judgement, both
  true. There are 15 new `follow-up` cases.

## Calibration

Eighteen runs in the fixed interleaved order, each one foreground call. None ended with exit status 2, and none was
repeated or archived. The term and reference columns of README-type runs come from the prose verdict (badge alt texts
set aside), and the next column gives the verdict as computed. Name pattern N: `dynamic consistency boundar|^dcb$`.
F = follow-up calls, DJ = definition-judge calls, both measured as answer files present, and no second attempt
occurred.

| # | Label | Text | Exit | Counted terms | Counted references | Clear | S / A / D | Pass | Pass computed | listed_without_missing_definition | Readers listing N | Readers counting N | F | DJ | Wall |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | cal-n2-a | N2 | 1 | dynamic consistency boundaries (dcb), sequence number | for the full argument, see sara pellegrini's series killing the aggregate; sara pellegrini's series killing the aggregate | 3 | 3 / 3 / 3 | false | false | [] | 1 2 3 | 1 2 3 | 3 | 3 | 59 s |
| 2 | cal-e7-a | E7 | 1 | save checks | none | 3 | 3 / 3 / 3 | false | false | boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb), its save checks | 1 2 3 | none | 3 | 3 | 65 s |
| 3 | adr-0020 | ADR-0020 | 0 | none | none | 3 | 3 / 3 / 2 | true | true | [] | none | none | 0 | 0 | 39 s |
| 4 | cal-n1-a | N1 | 1 | axon framework 5, dcb, dynamic consistency boundaries, dynamic consistency boundaries (dcb) | inspired by the article killing the aggregate | 0 | 0 / 0 / 0 | false | false | [] | 1 2 3 | 1 2 3 | 3 | 3 | 65 s |
| 5 | cal-e5-a | E5 | 0 | none | none | 3 | 3 / 3 / 2 | true | true | boundary, dynamic consistency boundaries (dcb) | 1 2 3 | none | 3 | 3 | 60 s |
| 6 | adr-0021 | ADR-0021 | 0 | none | none | 3 | 3 / 3 / 3 | true | true | [] | none | none | 0 | 0 | 36 s |
| 7 | adr-0022 | ADR-0022 | 0 | none | none | 3 | 3 / 3 / 3 | true | true | carries this name | none | none | 1 | 1 | 46 s |
| 8 | cal-n2-b | N2 | 1 | dynamic consistency boundaries (dcb), sequence number | sara pellegrini's series killing the aggregate | 3 | 3 / 3 / 2 | false | false | [] | 1 2 3 | 1 2 3 | 3 | 3 | 56 s |
| 9 | cal-e5-b | E5 | 1 | none | none | 3 | 3 / 3 / 2 | true | false (badges) | dynamic consistency boundaries, dynamic consistency boundaries (dcb) | 1 2 3 | none | 3 | 3 | 55 s |
| 10 | adr-0023 | ADR-0023 | 0 | none | none | 3 | 3 / 3 / 3 | true | true | [] | none | none | 0 | 0 | 33 s |
| 11 | cal-n1-b | N1 | 1 | axon framework 5, dynamic consistency boundaries (dcb) | inspired by the article killing the aggregate | 0 | 0 / 0 / 0 | false | false | observability | 1 2 3 | 1 2 3 | 3 | 3 | 56 s |
| 12 | cal-e7-b | E7 | 0 | none | none | 3 | 3 / 3 / 3 | true | true | boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb) | 1 2 3 | none | 3 | 3 | 61 s |
| 13 | adr-0024 | ADR-0024 | 0 | none | none | 3 | 3 / 3 / 3 | true | true | [] | none | none | 0 | 0 | 40 s |
| 14 | adr-0026 | ADR-0026 | 0 | none | none | 3 | 3 / 3 / 3 | true | true | [] | none | none | 0 | 0 | 40 s |
| 15 | old-0020-a | ADR-0020 (020e417) | 1 | none | none | 3 | 3 / 3 / 1 | false | false | n/a | n/a | n/a | n/a | n/a | 38 s |
| 16 | old-0020-b | ADR-0020 (020e417) | 0 | none | none | 3 | 3 / 3 / 3 | true | true | n/a | n/a | n/a | n/a | n/a | 37 s |
| 17 | old-0020-c | ADR-0020 (020e417) | 0 | none | none | 3 | 3 / 3 / 3 | true | true | n/a | n/a | n/a | n/a | n/a | 41 s |
| 18 | old-0020-d | ADR-0020 (020e417) | 0 | none | none | 3 | 3 / 3 / 3 | true | true | n/a | n/a | n/a | n/a | n/a | 44 s |

### Every reader that listed the name, with its follow-up words verbatim

Format: reader, term as quoted, follow-up boolean / definition judge `asks_for_missing_definition`, then the
`text_would_need_to_say`.

cal-n2-a (N2):

- r1, "Dynamic Consistency Boundaries (DCB)", true / true: "The text would need to say, right where it first names
  DCB, what it means: a way of guarding a decision by the events it depends on instead of by an aggregate. The later
  description of the project's approach describes it but never says that this is what DCB means."
- r2, "Dynamic Consistency Boundaries (DCB)", false / true: "The text would need to say, right where it first names
  DCB, what it is, for example that it is a way to guard a decision by checking only the events that decision depends
  on instead of a whole aggregate. The text does describe how a subscription works under it, and the last paragraph
  says each decision guards only the events it depends on, but it never says that this is what DCB means."
- r3, "Dynamic Consistency Boundaries (DCB)", false / true: "The text would need to say, right where it first names
  DCB, that it is an approach where each command guards only the events its decision depends on instead of a whole
  aggregate's stream. The text does say this later in the last paragraph (\"each decision should guard only the events
  it depends on\") and describes the mechanism in the second paragraph, but it never states that this is what DCB means
  or names."

cal-e7-a (E7):

- r1, "Dynamic Consistency Boundaries", false / false: "The text explains the name: each command chooses its own
  boundary, so the boundary is dynamic. It is a definition given in the same sentence, so nothing is missing."
- r2, "Dynamic Consistency Boundaries (DCB)", false / false: "The text explains it as each command choosing its own
  boundary, so it is defined; it would only help to say this in one plain sentence right at the first use of the name."
- r3, "Dynamic Consistency Boundaries (DCB)", false / false: "The text explains it as each command choosing its own
  boundary, so the boundary is dynamic. It could say more plainly where the name is first used, but a statement of what
  it names is given."

cal-n1-a (N1):

- r1, "Dynamic Consistency Boundaries", true / true: "The text would need to say, right after first mentioning it,
  what Dynamic Consistency Boundaries are and how they differ from an aggregate's fixed boundary, for example that they
  let a command define which events it needs to stay consistent with."
- r1, "DCB", true / true: "The text gives the abbreviation DCB for Dynamic Consistency Boundaries in the first
  sentence, but it would also need to say what the technique is, so this depends on the definition of the full name."
- r2, "Dynamic Consistency Boundaries", true / true: "The text would need to say, right where it first names the
  approach, what Dynamic Consistency Boundaries are, for example how they decide which events a command must be
  consistent with, in place of an aggregate."
- r2, "DCB", true / true: "The text would need to state that DCB is the abbreviation for Dynamic Consistency
  Boundaries. Together with that, it would need to say what the approach is."
- r3, "Dynamic Consistency Boundaries (DCB)", true / true: "The intro would need to say, right where it first names
  DCB, what it is and what it names, for example that it is a way to enforce consistency rules without fixed per-entity
  aggregates, and how that differs from an aggregate."

cal-e5-a (E5):

- r1, "Dynamic Consistency Boundaries (DCB)", false / false: "The text does say \"This technique is called Dynamic
  Consistency Boundaries (DCB)\" and explains each word, so it gives a definition; I would only have wanted it stated
  before the technique is used."
- r2, "Dynamic Consistency Boundaries (DCB)", false / false: "The text does say that this technique is called DCB and
  explains what boundary, consistency and dynamic each mean, so I would not need more; it could simply say the name
  earlier, where the technique is first described."
- r3, "Dynamic Consistency Boundaries (DCB)", false / false: "The text names the technique and then explains each
  word: boundary is the set of events a command reads and checks on save, consistency means the rules hold over that
  set, and dynamic means each command chooses its own set. That explanation is already there, though it comes after the
  name is first used."

cal-n2-b (N2):

- r1, "Dynamic Consistency Boundaries (DCB)", false / true: "The text would need to state in one sentence, where it
  first names DCB, what DCB is. The text does describe the mechanism (read the events of the course and student, save
  only if nothing new was stored, otherwise retry), but never says that this is what DCB means."
- r2, "Dynamic Consistency Boundaries (DCB)", true / true: "The text would need to state, where it first names DCB,
  what it means, for example that it is an approach where each command guards only the events it depends on instead of
  a whole aggregate. The text does describe how the project works, but it never says that DCB means or names that
  approach."
- r3, "Dynamic Consistency Boundaries (DCB)", false / true: "The text would need to say, right where it first mentions
  DCB, that DCB is an approach where each decision guards only the events it depends on instead of a whole aggregate.
  The text only says in passing that this is the argument of the series, but never says what the term names."

cal-e5-b (E5):

- r1, "Dynamic Consistency Boundaries", false / false: "The text already says this is the technique where a command
  reads and checks only the events with its labels, and it explains the words Boundary, Consistency and Dynamic.
  Nothing more is needed to know what it names."
- r2, "Dynamic Consistency Boundaries (DCB)", false / false: "The text does say this technique is called DCB and
  explains the three words, so I would only want the name tied to the mechanism a bit earlier, where the
  read-and-conditional-save is first described."
- r3, "Dynamic Consistency Boundaries", false / false: "The text does explain the name: it says DCB is the technique
  and defines \"Boundary\", \"Consistency\" and \"Dynamic\" right after naming it. I would not need anything more."

cal-n1-b (N1):

- r1, "Dynamic Consistency Boundaries (DCB)", true / true: "The text would need to say, in the first sentence where
  DCB appears, what DCB is and how it keeps data consistent without aggregates."
- r2, "Dynamic Consistency Boundaries (DCB)", true / true: "The text would need to say, in the first sentence where
  DCB appears, what DCB is and how it differs from an aggregate, for example that it lets each command define its own
  consistency boundary across events instead of using one aggregate stream."
- r3, "Dynamic Consistency Boundaries (DCB)", true / true: "The text would need to say, in the intro sentence where
  DCB first appears, what DCB is: for example, an approach to keeping data consistent without aggregates, and what it
  uses in place of them."

cal-e7-b (E7):

- r1, "Dynamic Consistency Boundaries (DCB)", false / false: "The text explains it as each command choosing its own
  boundary, so the name is defined; it could state more directly that the name refers to this technique at its first
  use."
- r2, "Dynamic Consistency Boundaries", false / false: "The text explains the name as each command choosing its own
  boundary, so it is dynamic; it would help to say this plainly as the meaning of the name, but it is already given."
- r3, "Dynamic Consistency Boundaries (DCB)", false / false: "The text does say it is a technique where each command
  keeps its rules consistent over a boundary it chooses itself, so the name is explained; nothing more is needed."

Boolean-judge disagreements over the fourteen calibration runs: 9 of 90 follow-up entries. All nine have the boolean
false and the judge true, so the judge kept a term that the boolean would have dropped: cal-n2-a r2 and r3 (the name),
cal-e7-a r2 ("save checks"), cal-e5-a r2 ("labels"), adr-0022 r2 ("full-width letters"), cal-n2-b r1 and r3 (the
name), cal-e5-b r2 ("labels") and cal-e7-b r1 ("its save checks"). Over rounds r1 to r4 there were 4 of 48, all of
the same kind.

## ADR re-verdict

`$H/reverdict.tsv` (label, old pass, new pass, terms the new verdict counts and the old one does not, same outside
references):

| Label | Old pass | New pass | New-only terms | Same references |
| --- | --- | --- | --- | --- |
| cal-n2-a | false | false | [] | true |
| cal-e7-a | false | false | [] | true |
| adr-0020 | true | true | [] | true |
| cal-n1-a | false | false | [] | true |
| cal-e5-a | false | true | [] | true |
| adr-0021 | true | true | [] | true |
| adr-0022 | true | true | [] | true |
| cal-n2-b | false | false | [] | true |
| cal-e5-b | false | false | [] | true |
| adr-0023 | true | true | [] | true |
| cal-n1-b | false | false | [] | true |
| cal-e7-b | false | true | [] | true |
| adr-0024 | true | true | [] | true |
| adr-0026 | true | true | [] | true |

For each of the six ADRs, the 020e417 verdict over the same answers counts no term and passes, and so does the new
one. No ADR has a term that the old verdict counts and the new one drops. Under the old verdict, cal-e5-a and cal-e7-b
fail on the name, and under the new one they pass. That is the effect the rule is for. No run moved from pass to fail.

## ADR-0020 finding

`$H/adr-0020-finding.txt`: `0 1 1 not-reproduced`

| Run | Exit | Counted terms | Readers listing the phrase |
| --- | --- | --- | --- |
| old-0020-a | 1 | none (failed on With DCB: 1 of 3 judges) | none |
| old-0020-b | 0 | none | none |
| old-0020-c | 0 | none | r1: "which events the decision asked for" (one reader only, so not counted) |
| old-0020-d | 0 | none | none |

Class not-reproduced: the unchanged 020e417 test counted the phrase in none of four runs, so the qiy failure on
ADR-0020 was not reproduced. One reader of twelve listed it. ADR-0020 is unchanged.

Run 3 (adr-0020 under the new rule): no reader listed any term, so no follow-up or definition judge ran, and the
verdict passed (D 2 of 3). The phrase was neither listed nor counted.

Separate observation: old-0020-a failed because two of three judges missed the With DCB point "This is a cost that
DCB adds, and the decision record pays it: one small diagnostic event per command attempt that notes what the decision
read, up to which point, and how it ended." In adr-0020 (new rule) one judge missed the same point. See Follow-ups.

## Decision

`decide.sh` printed `adopt rounds` after run 18 and the re-verdict.

- Q1 holds: cal-n1-a and cal-n1-b both fail with the name counted (`dcb`, `dynamic consistency boundaries`,
  `dynamic consistency boundaries (dcb)` in the first, `dynamic consistency boundaries (dcb)` in the second).
- Q2 holds: cal-n2-a and cal-n2-b both fail with the name counted, and 3 of 3 counted lists keep it in each.
- Q3 holds: none of cal-e5-a, cal-e5-b, cal-e7-a and cal-e7-b counts the name. cal-e7-a fails on `save checks`, which
  is not the name.
- Q4 holds for all 14 runs: every counted list is part of its listed list, no new-only term, the same references, no
  pass turned into a fail.

## Docs updated

- `scripts/adr/reader-test.sh`: header and exit-status comment (`ryw-header`, `ryw-exit`), the four definition-judge
  heredocs, the counting program, `judge_definitions` and the loop lines.
- `scripts/adr/test-reader-test.sh`: header (`ryw-test-header`), stand-in roles and recordings, helpers, fixtures of
  cases 2 to 5, and the 15 new `follow-up` cases.
- `docs/templates/adr.md`: the two `qiy-template-old` lines replaced by the four `ryw-template-new` lines. The `git
  grep` of the Docs section found no other file describing the reader test.

## Reader-test rounds

| Label | Text commit | Exit | Counted terms (prose) | Counted references | set_aside_badge_only | Clear | S / A / D | Pass | Pass computed | listed_without_missing_definition | Readers listing N |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| r1 | f6bbf00 (E7) | 1 | none | none | openssf scorecard, reuse status | 3 | 3 / 3 / 3 | true | false (badges) | boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb), its save checks | 1 2 3 |
| r2 | bd4bfc1 | 1 | matching that read; no event matching that read was stored meanwhile | none | none | 3 | 3 / 3 / 3 | false | false | boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb), its save checks | 1 2 3 |
| r3 | 68b6f6d | 1 | the same read would now return no new event | none | none | 3 | 3 / 3 / 3 | false | false | boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb) | 1 2 3 |
| r4 | 68b6f6d | 1 | the same read; the same read would now return no new event | none | none | 3 | 3 / 3 / 3 | false | false | boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb), its save checks, save checks | 1 2 3 |

All three readers listed the name in every round, and the definition judge dropped it every time: the name was never
counted. Each round made 12 calls in 62 to 66 s.

r1 passed the prose verdict, and independent read 1 followed. It was not clean, and its fixes were committed as bd4bfc1.
Independent read 2 on bd4bfc1 was clean, and r2 was its confirming round.

After r2 (failed), the counted terms:

- "no event matching that read was stored meanwhile": r1 false / false ("The text would need to say what it means for
  an event to match a read, for example that the read is described by a condition on events (such as belonging to this
  course or this student) and that the save is checked against that same condition. This is a how-it-works detail, not
  a missing name."); r2 true / true ("The text would have to say what it means for an event to match a read, that is,
  how a read selects events such as those of one course and one student. The text never says what makes an event
  match."). Counted for r2 only.
- "matching that read": r3 true / true ("The text would need to say what it means for a stored event to match a read,
  for example that it is an event the command's read would have returned. It never states what makes an event
  match.").
- Check against the lead: the missing definition is real. The closest words are "the subscription reads the events of
  both that it needs". The lead says nowhere what it means for an event to match that read. The phrase came from the
  read-1 fix.
- Revision (68b6f6d): "only if no event matching that read was stored meanwhile" became "only if the same read would
  now return no new event", the plain-words definition reader 3 asked for. Task 3 verify 1 and 2 passed before the
  commit (340 words). Because the text changed, a new clean read would have been needed before the next confirming
  round.

After r3 (failed), the counted term "the same read would now return no new event":

- r1 false / true: "The text would need to say what this read is, that it is the query over the course and student
  events the command used earlier, rerun at save time to see if anything was added since. It gives the phrase but not
  that explanation of what it refers to, though how the store works inside is not needed."
- r2 true / true: "The text would have to say what a read is and how it picks events, for example that it selects
  events by some stated property such as course or student. It only says the read covers the events of the course and
  the student, not how the read is defined."
- r3 true / true: "The text would need to say what this check means in plain terms, for example that the save is
  accepted only if no event matching what the command read has been added since it read. It gives only this short
  phrase, with no statement of what is compared."
- Check against the lead: no missing definition. "The same read" refers to the clause just before it, "the
  subscription reads the events of both that it needs", and "both" refers to "its course and its student" in the same
  sentence. "Would now return no new event" is plain words for "rerun at save time". Reader 2 confirms the lead says
  the read covers the course and student events. Reader 3 asks for a paraphrase of the phrase itself. So there was no
  text change, and r4 reran the same committed text. r3 also had "save checks", listed by reader 1 only (true / true),
  which was not counted.

After r4 (failed), the counted terms:

- "the same read would now return no new event": r1 false / false ("...the save succeeds only if no other command has
  appended an event matching what this command read since it read, and how the store knows this. It describes the
  condition but not how the store detects it."); r3 false / true ("The text would need to say what the read is and what
  it means for it to return a new event, namely that another command appended an event within the boundary after this
  command read. It describes the effect through the refused save, but does not state the mechanism.").
- "the same read": r2 false / true ("The text would need to say that it means repeating the query for the same events
  the command originally read to make its decision, and that the save fails if that repeated query now returns anything
  new.").
- Stop: "the same read would now return no new event" was counted in r3 and again in r4, the same item in its
  normalised form. The stop rule ends the task with outcome `stopped` (`$H/outcome.txt`). Labels r5 and r6 and
  independent read 3 were not used.

## Independent reads

Read 1, on f6bbf00 (E7): fresh `opus`, tools Read, Grep, Glob and WebFetch only, safe mode. 18 claims: 12 accurate, 3
misleading, 3 unverifiable. Both lead links were cited. Not clean.

- Misleading: "Both subscriptions change the course aggregate and collide on its version, so the seat is safe."
  Evidence: the Axon Framework 4 reference (commands infrastructure) says the bus locks an aggregate and routing sends
  commands with one routing key to one segment, so the commands run in turn. Fix: "Both subscriptions change the course
  aggregate, so Axon runs them in turn or they collide on its version: the seat is safe." I checked this in the Axon
  Framework 4 reference through Context7 (`/axoniq/reference-guide`): locking within one JVM, consistent routing, and a
  key-constraint violation on a second event with an existing aggregate and sequence number, translated to a
  `ConcurrencyException`, across JVMs. `collide on its version` is required by the jsj gate and the points, so it stays
  as the fallback case.
- Misleading: "Sara Pellegrini introduced it in her 2023 article series 'Killing the Aggregate'". A reader would think
  the series also named it, but the name came in the May 2023 naming post. Fix: "Sara Pellegrini introduced the
  technique, named later, in her 2023 article series". Sources: quote rows dcb-home 3, kta-ch1 1 and 2, naming-post 1,
  2 and 4. The series title stays "Killing the Aggregate", as dcb.events gives it (row dcb-home 3) and as the gate
  requires.
- Misleading: "the subscription reads only those events, decides, and saves its new event only if no new event about
  either was stored after it read them." The read is narrower (only the event types the decision folds) and wider (the
  idempotency-key criterion joins the condition): `SubscribeStudentSlice.kt` lines 144 to 153, ADR-0021 lines 83 to 87.
  Fix: "the subscription reads the events of both that it needs, decides, and saves its new event only if no event
  matching that read was stored meanwhile."
- Paying for the words: "The name is used beyond this project: dcb.events describes ... and this project's framework,
  Axon Framework 5, ..., supports it" became "dcb.events describes the technique and lists libraries implementing it,
  among them this project's framework, Axon Framework 5, the successor of Axon Framework 4". Source: quote row
  dcb-libraries 4. Also "the last free seat of a course" became "a course's last free seat", and "together" was
  dropped after "its course and its student". The result was 339 words, with Task 3 verify 1 and 2 passing. Commit
  bd4bfc1.
- Unverifiable claims, which I checked myself. (a) "the usual Axon Framework 4 design" (separate aggregates, the limit
  in the student aggregate, a subscription not changing it): this is a modelling convention, not a documented rule. It
  matches the reader persona's Axon Framework 4 model and ADR-0024 lines 17 to 24, and the jsj gate requires the
  wording. (b) "can end up with four until a saga notices": this follows from per-aggregate locking and versioning, and
  read 2 rated it accurate. (c) "built to production standards": this is a self-description, explained in the same
  sentence by the checks CI runs, which both reads rated accurate.

Read 2, on bd4bfc1: 14 claims: 12 accurate, 0 misleading, 0 false, 2 unverifiable ("the usual Axon Framework 4
design" and "production standards", checked as above). Both links were cited:
`https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html` and
`https://dcb.events`. Clean. It confirmed the three fixes: "run one after the other or collide on its version"
(Axon Framework 4.11 commands and events infrastructure pages), "it was named later" (naming post, May 15, 2023) and the
save condition (`SubscribeStudentSlice.kt` lines 53 to 66 and 141 to 155).

Read 3 was not used. The final text 68b6f6d differs from bd4bfc1 in one clause ("the same read would now return no new
event") and has had no independent read.

## Final lead

README.md lines 7 to 11 at 68b6f6d, 340 words. This text has not passed a round and has had no independent read.

```markdown
Two students press Subscribe for a course's last free seat at the same moment: one must get it and the other a clear "course full", and no student may hold more than three courses. In the usual Axon Framework 4 design, the course and each student are separate aggregates. Both subscriptions change the course aggregate, so Axon runs them in turn or they collide on its version: the seat is safe. But the three-course limit lives in the student aggregate, which a subscription does not change, so a student who already holds two courses and subscribes to two more at once can end up with four until a saga notices and undoes one.

This project replaces aggregates with a technique in which each command keeps its rules consistent over a boundary, the set of events it reads and its save checks, and chooses that boundary itself, so the boundary is dynamic: Dynamic Consistency Boundaries (DCB). Sara Pellegrini introduced the technique, named later, in her 2023 article series ["Killing the Aggregate"](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html), which argues that each decision should guard only the events it depends on, not a whole aggregate. [dcb.events](https://dcb.events/) describes the technique and lists libraries implementing it, among them this project's framework, Axon Framework 5, the successor of Axon Framework 4. A subscription's boundary holds the events of its course and its student, not one aggregate's, so one save guards both rules: the subscription reads the events of both that it needs, decides, and saves its new event only if the same read would now return no new event. The event store refuses the save otherwise; this project runs the command again, up to a fixed number of times, so the second student finds the course full and both rules hold.

The project enforces three rules this way, each tested with concurrent commands against a real event store: unique course names, course capacity and at most three courses per student. It is a reference implementation built to production standards: every change passes tests, formatting, static analysis and licence checks in CI.
```

The first reader's `with_dcb` retelling in r4: "Each command chooses its own boundary: the set of events it reads and
checks on save. A subscription's boundary includes the events of both its course and its student, so a single save
guards both rules. It reads the needed events from both, decides, and saves its new event only if re-running the same
read would return no new event. Otherwise the event store refuses the save and the project reruns the command, up to a
fixed number of times. The second student then sees the course full, and likewise the student limit is seen, so both
rules hold without a saga. The outcome differs because the check covers events of both course and student, not just
one aggregate."

## Environment

- `$H` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-ryw-reader-test`, absent before the task (no
  `.attempt-<n>` move). `$HQ` and `$HP` were read only. Extra harness files of this executor: `orig-020e417.sh` and
  `red-orig/` (RED, see Deviations).
- `claude --version`: `2.1.333 (Claude Code)`. The print-mode probe (`sonnet`, safe mode, no tools) answered `OK`.
- Model `sonnet` for every reader, follow-up, definition-judge and judge call. Model `opus` for independent reads 1 and
  2.
- Time span 2026-12-02T13:31:41Z to 14:13:43Z (local 20:31 to 21:13). Calibration 20:38 to 20:53, read 1 until
  21:01, read 2 until 21:07, r4 ended 21:12.

## Gates

Each verify command was extracted from the plan verbatim into the session scratchpad and run with `bash` from the
checkout root.

- Task 1 verify 1: pass. The suite prints `112 passed, 0 failed` with every new case name. RED and RED-qiy failed only
  in `follow-up` cases, RED-qiy in both contradiction cases, and the RED-qiy copies equal the qiy candidate and the
  final suite.
- Task 1 verify 2: pass. The harness equals its block, setup is ready, the script equals `reader-test-new.sh`, F is
  derived, there are 5 long lines, and the script is executable and shellcheck-clean.
- Task 1 verify 3: pass. The tracer cal-n2-a ran end to end.
- Task 2 verify 1: pass. The decision equals `decide.sh`, the eighteen runs are in order, every run used its
  instrument, the re-verdict and the finding equal their recomputation, and the decision came after run 18.
- Task 2 verify 2: pass, as adopted. One commit holds exactly the three files, the script is as calibrated, and the
  template sentence is in place.
- Task 2 verify 3: pass, on the adoption content and again on the final tree. It covers the suite, shellcheck,
  editorconfig-checker, typos, Vale on the template, `reuse lint`, and `checkUpstreamRecords spotlessCheck` (BUILD
  SUCCESSFUL).
- Task 3 verify 1 (jsj README gate): pass on bd4bfc1 before its commit (339 words), on 68b6f6d before its commit (340
  words) and on the final tree. This covers the checksums, paragraphs, words, required strings including
  `collide on its version`, guards, vocabulary 76, Vale, typos, editorconfig-checker, reuse lint, and
  `checkToolingInventory checkUpstreamRecords spotlessCheck` with BUILD SUCCESSFUL.
- Task 3 verify 2 (p44 content gate): pass on the same three trees.
- Task 3 verify 3: pass in its `stopped` branch: the last round did not pass and an item was counted in two rounds.
- Task 3 verify 4 (scope): pass. Only the four allowed files changed outside `.planning`, nothing outside `.planning`
  is uncommitted, and the script is as calibrated.
- Task 3 verify 5: pass (see Self-Check).
- verify-touched-modules: nothing under `backend/`, `build-logic/`, `docs/adr/`, `docs/event-model/`,
  `docs/catalogues/` or `tooling/` changed (Task 3 verify 4 proves it). So no module check, architecture suite,
  coverage rule or Qodana run applies. The section 2 checks for a shell script and root docs ran in Task 2 verify 3 and
  Task 3 verify 1. The lefthook pre-commit hook (format, gitleaks, reuse, typos, Vale, shellcheck) passed on all three
  commits.

## Limitations

- The reader task still calls the text "one subsection of an architecture decision record" and names the
  abbreviation. The title "Axon 5 DCB Courses" uses the abbreviation before any explanation. Badge alt texts are set
  aside by the prose verdict.
- Three readers per run. The calibration is two runs per text and one per ADR.
- The definition judge decides what the reader asks from the reader's words, not whether the text defines the term. In
  r3 and r4 it judged that readers asked for a definition that, by the executor's check against the lead, the lead
  gives in the preceding clause. A reader who asks for the same meaning in other words, or for the mechanism, reads as
  a missing definition to a judge that never sees the text. The rule accepts this by design ("When the reader's words
  do not settle it, true").
- The template's writing rule asks for an explanation where a term appears, while the count asks whether the reader
  says the text gives one anywhere.
- The executor that applied the read-1 fixes also wrote the phrase the later rounds counted. The final text has had no
  independent read.
- Outside pages can change after their fetch time. The p44 quotes hold for the saved copies in `$HP/sources`, and the
  Axon Framework 4 facts come from the reference through Context7.

## Open items closed

None is resolved. The `## Open item for the author` sections of the p44, kmv, jsj, idv and eq0 SUMMARYs now carry, before
`The original text of this item follows.`, a sentence that names this task, the author's decision it implemented (a
separate judge of the reader's follow-up words decides whether a listed term counts; the ADR condition "no ADR gets
worse"), the README rounds on E7 by the author's direction, and the outcome: not resolved, because the rounds stopped
on an item counted in r3 and r4. The qiy SUMMARY's `## Open items closed` carries a new paragraph after its
carried-forward item, with the same content and the ADR-0020 class. This task replaced both things that item named:
the boolean and the single-run ADR condition.

Part of the original open item is answered. Under the adopted rule the name is no longer counted in any README round:
in r1 to r4 all three readers listed it and the judge dropped it, twelve of twelve.

## Follow-ups for the orchestrator

- ADR-0020: class `not-reproduced` (`0 1 1 not-reproduced`), so there is no fix item for the phrase.
- Finding without a fix item: the ADR-0020 With DCB point on the diagnostic event ("This is a cost that DCB adds, and
  the decision record pays it: ...") is sample-sensitive under both rules. Two of three judges missed it in old-0020-a,
  which failed the 020e417 gate, and one of three in adr-0020 under the new rule. Whether to act is the author's call.
- README decision for the author: the tree holds 68b6f6d, which has not passed and has had no read. The options are to
  keep it, to restore E7 (f6bbf00), which passed r1 under the new rule but has three claims read 1 found misleading, or
  to keep bd4bfc1's accurate claims and choose new wording for the save condition, which the read-1 fix made the
  failing item. Each needs a new plan with its own budget, since this task's stop rule excludes further revision here.

Then taken up by quick task 261202-tld
(`.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md`), resolved, answering the
README decision above with its third option. It implemented the orchestrator decision to keep bd4bfc1's corrected
claims, reword the save condition from the code with no back-reference to an earlier read, use the committed reader
test (12109a1) unchanged and run N1 and N2 once (both still fail with the name counted); the lead passed round r1,
independent read 2 after the two read-1 claim fixes, and the confirming round r3 (README at 9c11332, passed).

## Commits

- 12109a1 `feat(quick-261202-ryw): let a judge of the reader's follow-up words decide whether an unexplained term
  counts` (`scripts/adr/reader-test.sh`, `scripts/adr/test-reader-test.sh`, `docs/templates/adr.md`).
- bd4bfc1 `docs(quick-261202-ryw): fix the README lead claims independent read 1 found misleading` (README.md only).
- 68b6f6d `docs(quick-261202-ryw): revise the README lead after reader-test round 2` (README.md only).

The seven SUMMARY files are left uncommitted for the quick-task orchestrator's docs commit: this one and the qiy, p44,
kmv, jsj, idv and eq0 SUMMARYs.

## Deviations from Plan

- RED was first run in the working tree as planned (`89 passed, 23 failed`). The suite then got two shellcheck SC2016
  fixes (a `holds_null` helper instead of `eval` with single quotes, no suppression) and two shfmt line-break fixes,
  after the script had been replaced. The final RED therefore ran the final suite against a byte copy of the 020e417
  script in `$H/red-orig`, which equals `$HQ/reader-test-orig.sh` (`cmp`). The result was the same `89 passed, 23
  failed`. RED-qiy and GREEN were rerun with the final suite as well.
- The plan-commit ledger file in the worktree git directory was refused by the sandbox. The commit count is measured
  from the known base 5927623 (`git log 5927623..HEAD`: 3 commits).
- Task 1 step 7 started the SUMMARY as a stub before Task 2. The full content was written after the rounds.
- The test case `follow-up per term` sets the follow-up booleans opposite to the judge (true for the first term, false
  for the second), which the plan leaves open, so the case also shows that the boolean is ignored term by term.

## Self-Check: PASSED

- The three commits exist on the branch (`git log 5927623..HEAD`). `scripts/adr/reader-test.sh` equals
  `$H/reader-test-new.sh`.
- `$H/decision.txt` (`adopt`), `$H/next.txt` (`rounds`), `$H/outcome.txt` (`stopped`), `$H/reverdict.tsv`,
  `$H/adr-0020-finding.txt`, `$H/red.txt`, `$H/red-qiy.txt`, `$H/green.txt`, `$H/setup.log`, the eighteen calibration
  runs, rounds r1 to r4 and reads 1 and 2 exist.
