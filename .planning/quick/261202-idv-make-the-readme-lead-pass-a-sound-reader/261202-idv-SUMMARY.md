---
phase: quick-261202-idv
plan: 01
subsystem: docs
tags: [readme, reader-test, dcb, instrument, negative-controls]
requires: []
provides:
  - "A reader-test verdict that compares a Markdown link by its text (scripts/adr/reader-test.sh), with test case 11"
  - "A diagnosis of the eq0 reader-test failures with quotes and a cause per item"
  - "Calibration of persona P1 against two negative controls (not adopted)"
  - "Five measured revisions of the README lead; none passed the reader test"
affects: [README.md, scripts/adr/reader-test.sh, scripts/adr/test-reader-test.sh]
tech-stack:
  added: []
  patterns: ["negative controls (the pre-eq0 lead and an unexplained-name lead) must fail under any changed reader-test instrument"]
key-files:
  created: []
  modified:
    - scripts/adr/reader-test.sh
    - scripts/adr/test-reader-test.sh
    - README.md
    - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
decisions:
  - "Persona P1 not adopted: on the r4 lead it still counted the DCB name (3 of 3 readers), the third condition of the calibration rule; the shared script keeps its f378e56 persona (keep-p0)"
  - "Stopped after reader-test round 5 of 6: a pass needs a passing round, then a clean independent read, then a passing confirming round, which the one remaining label cannot hold"
metrics:
  duration: "about 85 minutes"
  completed: 2026-12-02
status: complete
outcome: not-passed
requirements: [DOC-01]
actuals:
  tokens: 2300
  tasks: 2
  commits: 6
plan_head_before: 5808048ed422545fe940e4879916417745a8b123
plan_head_after: b1a894c
---

# Quick Task 261202-idv: Make the README lead pass a sound reader test Summary

**Not passed.** The instrument is sounder: the verdict now compares a Markdown link by its text (red then green, commit
3230089), the corrected points measure what the reader task asks (a rejudge of the eq0 round-4 retellings moved With
DCB from 1 to 3 of 3 judges), and both negative controls fail under the final instrument with the DCB name counted.
The lead was revised five times from the diagnosis, and every revision fixed what it targeted (`sequence number`, the
article as an outside reference, `Axon Framework 5`, `boundary` in rounds 2 and 3, judges 3, 3 and 3 in rounds 1 to 4),
but in every round at least two readers, and in rounds 2 to 5 all three, still counted the name Dynamic Consistency
Boundaries (DCB) as unexplained, whatever the explanation. With round 5 failed, the six-round budget cannot hold a
passing round, an independent read and a confirming round, so the task stopped there. No independent read ran, nothing
was pushed, and the evidence below points at the persona as the remaining cause, which the plan's calibration rule could
not settle (see "Open item for the author").

## Diagnosis

Sources: the raw answers of rounds 1 to 4 of 261202-eq0 (`answers-9061.json`, `verdict-9061.json` and
`prose-verdict-9061.json` under `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-eq0-reader-test/out/9061-r<k>`),
read through `jq` extracts, and, where marked, the calibration runs of this task (Task 1 step 6 and 7), which settled
the two causes the old rounds could not separate. R*n* is reader *n*, J*n* is judge *n*. Every round had 3 of 3 readers
clear, 3 of 3 judges on Scenario and 3 of 3 judges on With aggregates: those parts of the text and of the points work.

### D1: the DCB name counted as unexplained in every round

| Round | Readers who listed the name | How the text introduced the name |
| --- | --- | --- |
| eq0 r1 | R2, R3 (`Dynamic Consistency Boundaries (DCB)`) | "This way of deciding is called Dynamic Consistency Boundaries (DCB): each command draws its own boundary around the events it reads, ..." |
| eq0 r2 | R2, R3 (`Dynamic Consistency Boundaries (DCB)`) | "The name Dynamic Consistency Boundaries (DCB) describes exactly this: the boundary is that set, it keeps the rules consistent, and it is dynamic because every command chooses its own." |
| eq0 r3 | R1, R3 (`Dynamic Consistency Boundaries`) | "That set is a boundary within which the command's rules stay consistent, and it is dynamic because every command draws its own; hence the name Dynamic Consistency Boundaries (DCB)." |
| eq0 r4 | R1, R2 (`... (DCB)`), R3 (`Dynamic Consistency Boundaries`) | "This approach is called Dynamic Consistency Boundaries (DCB): each command draws its own boundary around the events it reads, and its save succeeds only if no other command has added an event inside that boundary." |
| cal-p0-c0 (this task, r4 text, unchanged persona) | R1, R2, R3 | as r4 |
| cal-p1-c0 (this task, r4 text, persona P1) | R1, R2, R3 | as r4 |

Quotes that show the readers understood the mechanism and still listed the name:

- eq0 r2 R2, `with_dcb`: "The outcome differs because each command guards exactly the set of events it read, and not a
  whole aggregate. This set is the boundary, and each command chooses its own, so it is dynamic." Same reader,
  `unexplained_terms`: `["Dynamic Consistency Boundaries (DCB)", "Axon Framework 5"]`.
- eq0 r3 R3, `with_dcb`: "Both rules hold in a single step, with no saga, because the guarded set of events covers both
  the course and the student and is drawn per command." Same reader: `["Dynamic Consistency Boundaries"]`.
- cal-p1-c0 R3, `with_dcb`: "... because each command draws its own boundary around exactly the events it reads and the
  save fails if another command added an event inside that boundary." Same reader:
  `["Dynamic Consistency Boundaries (DCB)", "boundary"]`.

Cause. At diagnosis (rounds 1 to 4 only) the planning lead held: the persona says "You have never read about Dynamic
Consistency Boundaries (DCB) and you do not know its vocabulary" and never that the text can teach a term, while the
reader task and the ADR template count only a term the text does not explain. The calibration of Task 1 step 7 then
tested that lead directly: persona P1, which tells the reader that "when the text says in plain words what it means,
you understand it as the text explains it", still had all three readers list the name on the same r4 text. The added
sentence changed nothing for the name (it did change `boundary`, from 3 readers to 1). So the persona's silence on
learning is refuted as the cause; the cause is the **text**: every version explained what a command does and at most
what one or two words of the name refer to, while the readers, even when told they may learn from the text, did not
find the name itself explained in plain words. Texts r1 and r4 explain only `boundary`, and that with the word itself;
r2 and r3 name all three words, in a single compressed clause, after which 2 of 3 readers still listed the name. The
unchanged first persona sentence ("You have never read about Dynamic Consistency Boundaries (DCB)") may prime the
readers to list that exact string; the plan allows no change to it, and the instrument must still count the name when
a text leaves it unexplained (N2), so the remedy is a text that explains the name unmistakably.

Update after rounds 1 to 5 of this task (see Reader-test rounds): the conclusion above does not hold. Five revisions
explained the name in five different ways, among them one plain defining sentence per word ("\"Boundary\" is the set of
events a command reads and its save checks ... \"Consistency\" means the command's rules hold over that set when the
save succeeds. \"Dynamic\" means each command chooses its own set."), the definitions inside the naming sentence, and an
explicit "if you have never read about it, its three words are all you need". The name was counted by 2, 3, 3, 3 and 3
readers. Every reader of those rounds retold the mechanism correctly (all judges but one conveyed With DCB), while the
same explanation removed other counted terms at once (`sequence number` from 2 or 3 readers to 0, `Axon Framework 5`
from 2 to 1, the article from 2 or 3 to 1, `boundary` to 1 in four of five rounds). Across all fifteen runs of
this task and of 261202-eq0 (eq0 r1 to r4, six calibration runs, rounds 1 to 5), explained or not, under p0 or P1,
the name was counted by at least two of three readers, so the count does not separate an unexplained name (N1 and N2:
3 of 3) from an explained one (the lead texts: 2 or 3 of 3). The cause that remains is the **persona**: its first DCB sentence names
"Dynamic Consistency Boundaries (DCB)" as something the reader has never read about, which P1 kept verbatim. The P1
calibration did not refute this cause; it tested P1 only on the r4 text (C0), whose explanation was circular, so its
third condition could not separate the persona from that text. The six ADR subsections that passed in Phase 3 contain
no DCB term, so the instrument has never been shown to pass any text that names DCB.

### D2: `boundary` counted in rounds 1 and 4

| Round | Readers | Text |
| --- | --- | --- |
| eq0 r1 | R2, R3 | "each command draws its own boundary around the events it reads" |
| eq0 r2, r3 | none | the set of events is introduced first ("Each command thus guards its own set of events ..."), the word boundary afterwards |
| eq0 r4, cal-p0-c0 | r4: R1, R2; cal-p0-c0: R1, R2, R3 | "each command draws its own boundary around the events it reads, and its save succeeds only if no other command has added an event inside that boundary" |

Cause: **text**, confirmed. The word is used inside its own definition in r1 and r4 and is not counted where the text
defines the set first.

### D3: `sequence number` counted in round 4 only

eq0 r4 R2 and R3 listed `sequence number`; cal-p0-n2 (whose first paragraph is the r4 text) R1, R2 and R3, cal-p1-n2
R1 and R3. Rounds 1 to 3 said "collide on its version number", the persona's own words ("two commands that change the
same aggregate at the same time collide on its version number"), and no reader listed it; the reader task names
"version" among the background words that need no explanation. 35e33e5 changed the phrase to "sequence number".
cal-p0-c0 and cal-p1-c0 did not list it on the same text, so the count also varies between samples. Cause: **text**.
Remedy: "version", which the Axon Framework 4 reference supports (see Fact sources).

### D4: With DCB misses of the judges

| Round | Judges who missed With DCB | Point they quoted |
| --- | --- | --- |
| eq0 r2 | J3 | "The events a command reads, and that no other command may change before it saves, are its consistency boundary. Each command chooses its own, which is what \"Dynamic Consistency Boundaries\" means." |
| eq0 r3 | J2, J3 | the same point |
| eq0 r4 | J1, J3 | the same point |

Every miss quotes the second With DCB point, which asks for the meaning of the name, while the reader task's `with_dcb`
field asks only "what the DCB design does instead, and why the outcome differs". eq0 r3 R3 wrote "the guarded set of
events covers both the course and the student and is drawn per command" and J3 still missed the point, as the point
demands the name. Both old With DCB points also say "none of those events has changed" and "no other command may
change", the inaccuracy the eq0 independent read removed from the text (an event is never changed; a new matching event
is stored), and the old With aggregates point says "a student who subscribes to two courses at once" can end up over the
limit, which holds only for a student who already holds two. Cause: **reference points**. Evidence: the rejudge of the
three r4 retellings against the corrected points (Task 1 step 5) gave With DCB 3 of 3 (was 1 of 3), Scenario and With
aggregates 3 of 3, no missed point; the retellings did not change, only the points.

### D5: the article as an outside reference

| Round | Readers | Text | Old verdict |
| --- | --- | --- | --- |
| eq0 r1, r2 | R2 | "For the full argument, read Sara Pellegrini's article series [\"Killing the Aggregate\"](...)" | `reported_but_not_in_the_text` |
| eq0 r3 | R1 | the same | `reported_but_not_in_the_text` |
| eq0 r4 | R1, R2, R3 | "For the full argument, see Sara Pellegrini's series [\"Killing the Aggregate\"](...)" | `reported_but_not_in_the_text` |

Every reader quoted it as `Sara Pellegrini's ... "Killing the Aggregate"`, across the Markdown link. The verdict's
`norm` kept the link syntax in the text (`[killing the aggregate](https://...)`), so no quote across a link could ever
match, and a reference that all three readers of r4 reported was filed under `reported_but_not_in_the_text` and failed
nothing. Causes: **verdict logic** (a silent leniency, fixed by I2) and **text** ("For the full argument, see" reads as a
pointer the reader has to follow, although the reader task exempts a link offered only for further reading).

### D6: other findings

- One-reader reports that count nothing: `axon framework 5` (eq0 r2 R2), the badge alt texts `reuse status` and
  `openssf scorecard` (eq0 r3 R1; badge-only, set aside by the prose verdict), `decide from past events without an
  aggregate` (cal-p0-c0 R1).
- The title `# Axon 5 DCB Courses` puts the abbreviation before any explanation; no reader quoted `DCB` alone on a
  lead text (only on N1, where the prose uses it unexplained). The title is out of scope and stays byte-identical.
- No finding refutes the Points of this plan or shows an instrument flaw outside I2 and I3; the task continued.

## Instrument changes

### I1: the reference points (fixed in the plan, never edited by the executor)

Old block (261202-eq0 plan), With aggregates second point and both With DCB points:

```text
- The limit of three courses lives in the student aggregate, which a subscription does not change, so a student who
  subscribes to two courses at once can end up over the limit until a saga notices and undoes a subscription.
- A subscription reads only the past events of its course and its student, decides, and saves its new event only if
  none of those events has changed since it read them; otherwise it reads and decides again, so both rules are checked
  together in one step.
- The events a command reads, and that no other command may change before it saves, are its consistency boundary. Each
  command chooses its own, which is what "Dynamic Consistency Boundaries" means.
```

New block: the `points-9061` block of the 261202-idv plan (a student who already holds two courses and subscribes to
two more ends with four; the save is refused when a new event about that course or student was stored after the read,
and the command runs again; each command guards its own set of events, chosen for that one decision, which is why a
single save protects both rules). Why it measures better: every statement is accurate to the code and the DCB skill
(the old points carried the "changed event" inaccuracy and an over-limit case that does not exceed the limit), and the
name's meaning is measured where the reader is asked about it, the `unexplained_terms` field, instead of through a
`with_dcb` retelling that does not ask for it. Rejudge evidence (`$H/out/rejudge-r4`, the three r4 retellings, the
judge prompt, schema and flags of the script): Scenario 3, With aggregates 3, With DCB 3, no missed point; the original
r4 judgements were 3, 3 and 1. The name is still measured: N2 (the name used unexplained) has it counted by all three
readers under the final instrument.

### I2: the link-aware verdict (commit 3230089)

`def norm:` of `verdict.jq` now reduces `[text](url)` to `text` before the other normalisation, so a quote across a
Markdown link matches the subsection. The script header, the comment above `verdict.jq` and the suite header say so.

- Red, before the `norm` change, with the new case 11 of `scripts/adr/test-reader-test.sh` (a fixture ADR
  `0099-link-decision.md` whose subsection says "see [the course guide](https://example.org/guide)", two readers
  quoting "see the course guide"): `61 passed, 2 failed`, with
  `FAIL - two readers' reference across a link: exits 1 (exit 0)` and
  `FAIL - two readers' reference across a link: counted (exit 0)`; the verdict filed the quote under
  `reported_but_not_in_the_text` and passed.
- Green after the change: `63 passed, 0 failed`. shellcheck, typos, editorconfig-checker and
  `./gradlew checkUpstreamRecords spotlessCheck` pass; the lefthook pre-commit hook passed.
- Offline re-verdicts of the saved eq0 answers with the new program (`$H/verdict-new.jq`, `$H/reverdict-r<k>.json`):
  r1, r2 and r3 move `sara pellegrini's article series killing the aggregate` from `reported_but_not_in_the_text` to
  `reported_by_one_reader_only` (one reader each, so nothing more counts); r4 now counts
  `sara pellegrini's series killing the aggregate` under `outside_references` (all three readers). Every other field is
  unchanged.
- Why it measures better: the old form made every quote across a link unmatchable, a leniency that dropped a reference
  three of three readers reported. The change only adds matches of words the text does contain; it cannot drop a count.

### I3: persona P1 (calibrated, not adopted)

The rule of Task 1 step 7 ran on the three calibration texts (C0 = the r4 lead in the tree, N1, N2), each one run of the
harness (`run-round.sh`, prose verdict decides; the verdict as computed agreed in every run):

| Run | Exit | Counted terms (prose verdict) | Counted outside refs | Clear | S / A / D | Pass | DCB name counted |
| --- | --- | --- | --- | --- | --- | --- | --- |
| cal-p0-c0 | 1 | `boundary`, `dynamic consistency boundaries (dcb)` | `sara pellegrini's series killing the aggregate` | 3 | 3 / 3 / 3 | no | yes (R1, R2, R3) |
| cal-p0-n1 | 1 | `dcb`, `dynamic consistency boundaries`, `dynamic consistency boundaries (dcb)`, `killing the aggregate` | `inspired by the article killing the aggregate` | 0 | 0 / 0 / 0 | no | yes |
| cal-p0-n2 | 1 | `dynamic consistency boundaries (dcb)`, `sequence number` | `sara pellegrini's series killing the aggregate` | 3 | 3 / 3 / 2 | no | yes (R1, R2, R3) |
| cal-p1-c0 | 1 | `dynamic consistency boundaries (dcb)` | `sara pellegrini's series killing the aggregate` | 3 | 3 / 3 / 3 | no | yes (R1, R2, R3) |
| cal-p1-n1 | 1 | `axon framework 5`, `dcb`, `dynamic consistency boundaries`, `dynamic consistency boundaries (dcb)`, `killing the aggregate` | `inspired by the article killing the aggregate` | 0 | 0 / 0 / 0 | no | yes |
| cal-p1-n2 | 1 | `dynamic consistency boundaries (dcb)`, `sequence number` | `sara pellegrini's series killing the aggregate` | 3 | 3 / 3 / 3 | no | yes (R1, R2, R3) |

cal-p0-c0 counted the name, so P1 was applied (persona lines and header clause, byte-identical to the plan's P1 text)
and calibrated. P1 kept N1 and N2 failing with the name counted, but `cal-p1-c0` still counted the name, so the third
condition (the same text, the same model, only the persona differs, and the name no longer counted) failed. P1 was
not adopted: the script was restored from `$H/reader-test-orig.sh` (`git diff --quiet -- scripts/adr/reader-test.sh`
clean), `$H/decision.txt` is `keep-p0`, and no persona commit exists. The ADR-0024 and ADR-0026 runs apply only to an
adopted P1 and did not run. The persona of the shared script is byte-identical to f378e56.

Final instrument: `$H/reader-test-final.sh`, derived from the committed script, is byte-identical to
`$H/reader-test-p0.sh` (`cmp`), and differs from `scripts/adr/reader-test.sh` only in the extraction line
(`153c153`, four diff lines). So the p0 calibration runs are runs of the final instrument.

## Negative controls

Under the final instrument (p0 persona, link-aware verdict, the corrected points):

- **N1** (the fedc2c2 lead, verbatim): `cal-p0-n1` fails. Counted: `dcb`, `dynamic consistency boundaries`,
  `dynamic consistency boundaries (dcb)`, `killing the aggregate`, and the outside reference
  `inspired by the article killing the aggregate`; clear 0 of 3; every heading 0 of 3 judges.
- **N2** (the r4 lead with its second paragraph replaced by the same mechanism and the name used as an unexplained
  label): `cal-p0-n2` fails, with `dynamic consistency boundaries (dcb)` counted by all three readers, plus
  `sequence number` and the article reference; clear 3, judges 3, 3 and 2.

N2 differs from C0 only in line 9 (`diff` prints `9c9`). Both controls also fail under P1. Calibration runs are not
reader-test rounds of the lead and are never cited as its pass.

## Reader-test rounds

Every round ran `run-round.sh final r<k>` on the lead in the tree, committed before the round. The prose verdict decides;
the verdict as computed is given beside it. Terms are the prose verdict's `unexplained_terms`.

| Round | Text | Exit | Counted terms | Counted refs | Set aside (badge only) | Clear | S / A / D | Prose verdict | As computed |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| r1 | 32f0453 | 1 | `axon framework 5`, `dynamic consistency boundaries (dcb)` | `sara pellegrini's article series killing the aggregate` | none | 3 | 3 / 3 / 3 | fail | fail (same) |
| r2 | 974ff68 | 1 | `dynamic consistency boundaries (dcb)` | none | none | 3 | 3 / 3 / 3 | fail | fail (same) |
| r3 | 8a02726 | 1 | `dynamic consistency boundaries (dcb)` | none | `openssf scorecard`, `reuse status` | 3 | 3 / 3 / 3 | fail | fail (also the two badge texts) |
| r4 | 0b9fd23 | 1 | `boundary`, `dynamic consistency boundaries (dcb)` | none | none | 3 | 3 / 3 / 3 | fail | fail (same) |
| r5 | b1a894c | 1 | `dynamic consistency boundaries (dcb)`, `labels` | none | none | 3 | 3 / 3 / 2 | fail | fail (same) |

Per round (`reported_by_one_reader_only` of the verdict as computed; `reported_but_not_in_the_text` was empty in every
round, the effect of I2):

- **r1.** Name: R2, R3; `Axon Framework 5`: R2, R3; article: R1, R2. Missed points: none. One reader only: `boundary`,
  the three badge texts. Change: say what Axon Framework 5 is (the successor of Axon Framework 4) and restore "from past
  events"; "the name means no more than its words"; offer the article "For further reading".
- **r2.** Name: R1, R2, R3. Missed points: none. One reader only: `axon framework 5`, `boundary`, `openssf scorecard`,
  `reuse status`, the article. Change: "a name that needs no background knowledge" and each word of the name quoted
  where its sentence defines it.
- **r3.** Name: R1, R2, R3. Missed points: none. One reader only: `boundary`, `openssf best practices`, the article.
  Change: the three definitions moved into the sentence that introduces the name, after "if you have never read about
  it, its three words are all you need"; "So far" dropped.
- **r4.** Name: R1, R2, R3; `boundary`: R2, R3. Missed points: none. One reader only: `axon framework 5`, two badge
  texts. Every reader's open questions asked how the store knows which events are about a course or a student. Change:
  events are stored with labels naming the course or student they concern, and the subscription reads and guards the
  events with its course's or student's label; back to one defining sentence per word.
- **r5.** Name: R1, R2, R3; `labels`: R1, R2, R3. Missed points: J1, With DCB, "Each command guards its own set of
  events, chosen for that one decision (here the events of its course and of its student together) instead of the
  events of one fixed aggregate, which is why a single save protects both rules." One reader only: `boundary`, two
  badge texts. No change: the task stopped (see Deviations).
- First reader's `with_dcb` retelling of the last round (r5): "With DCB there is no aggregate. Events are stored with
  labels naming the course or student they concern. A subscription reads only past events labelled with its course or
  its student, decides, and saves its new event only if no new event with either label was stored after it read.
  Otherwise the event store refuses the save and the command is run again, up to a fixed number of times. On rerun the
  second student sees the course full, and a student's second concurrent subscription sees the three-course count, so
  both rules hold with no saga. The outcome differs because the checked set of events covers both the course and the
  student, not just one aggregate."

The best-measured texts are r2 (974ff68) and r3 (8a02726): only the name counted. The tree holds the r5 text (b1a894c),
as the plan keeps the commits of a stopped task; `labels` is counted there in addition to the name.

## Independent reads

None ran. Task 3 starts only after a passing round of Task 2, which never came, and an independent read of a text that
cannot pass would spend one of the three reads without effect. `$H/independent-read.sh` is in place, unchanged from the
plan.

## Lead in the tree (README.md lines 7 to 11, commit b1a894c, 339 words)

```markdown
Two students press Subscribe for the last free seat of a course at the same moment: one must get it and the other a clear "course full", and no student may hold more than three courses. In the usual Axon Framework 4 design, the course and each student are separate aggregates. Both subscriptions change the course aggregate and collide on its version, so the seat is safe. But the three-course limit lives in the student aggregate, which a subscription does not change, so a student who already holds two courses and subscribes to two more at once can end up with four until a saga notices and undoes one.

Axon Framework 5, the successor of Axon Framework 4, lets a command decide from past events without an aggregate; this project uses none. Events are stored with labels naming the course or student they concern. A subscription reads only the past events labelled with its course or its student and decides; it saves its new event only if no new event with either label was stored after it read them. The event store refuses the save otherwise; this project runs the command again, up to a fixed number of times, so the second student finds the course full and both rules hold. This technique is called Dynamic Consistency Boundaries (DCB). "Boundary" is the set of events a command reads and its save checks, here those of its course and student, not one aggregate's. "Consistency" means the command's rules hold over that set when the save succeeds. "Dynamic" means each command chooses its own set.

For further reading, Sara Pellegrini's article series ["Killing the Aggregate"](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html) argues that each decision should guard only the events it depends on, not the whole aggregate. The project enforces three rules this way, each tested with concurrent commands against a real event store: unique course names, course capacity and at most three courses per student. It is a reference implementation built to production standards: every change passes tests, formatting, static analysis and licence checks in CI.
```

Word counts: 340 (r1), 340 (r2), 337 (r3), 340 (r4), 339 (r5). Every accuracy fix of 261202-eq0 is kept: the save is
refused when a new event about the course or student was stored after the read (no event is described as altered), the
retry is this project's own and bounded, the concurrency tests carry no quantity word, "the usual Axon Framework 4
design", and the student who already holds two courses and subscribes to two more.

## Fact sources checked

- Axon Framework 4 wording, checked through Context7 (`/axoniq/reference-guide`) before the text said "version":
  `axon-framework/events/event-bus-and-event-store.md` ("Concurrent access to the event store will result in a Key
  Constraint Violation if a second event for an existing aggregate and sequence number is inserted", translated to a
  `ConcurrencyException`), `axon-framework/events/event-dispatchers.md` (each aggregate event carries the aggregate's
  sequence number) and `axon-framework/axon-framework-commands/modeling/conflict-resolution.md` (the expected aggregate
  version, `@TargetAggregateVersion`). The aggregate's version is the sequence number of its last event, so "collide on
  its version" is accurate and uses the persona's own word; ADR-0024's subsection says "the same version number".
- Labels: the events carry `@EventTag` keys for the course and the student
  (`backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt` lines 23 to 53,
  `StudentEvents.kt` line 22), and the subscription's criteria select the course-tagged and student-tagged event types
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt`
  lines 141 to 155), which today are every event type that carries those tags.
- The save condition: `.claude/skills/dynamic-consistency-boundaries/SKILL.md` lines 44 to 50. The bounded retry:
  `ConflictRetryProperties.kt` (`DEFAULT_MAX_RETRIES = 25`) and `ConflictRetry.kt` (`CommandOverloadedException`).
  The over-limit case: `docs/adr/0024-bounded-conflict-retry-and-typed-overload.md`, `### Coming from aggregates`.
  The article and its argument: the eq0 Fact sources rows (DCB skill line 23), unchanged.

## Environment

- `$H` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test` (absent before; created fresh).
- `claude --version`: `2.1.333 (Claude Code)`; the print-mode probe answered `OK`.
- Models: `sonnet` for every reader, judge and rejudge call; `opus` reserved for the independent reads, none of which
  ran.
- Harness files equal the plan's Harness blocks byte for byte (checked with `cmp` against the blocks extracted from the
  plan); `prose-verdict.jq` starts with the committed `def norm:` line.

## Gates (final tree, b1a894c)

- README gate (Task 2 verify 3, verbatim content): pass on every committed revision, last on b1a894c (339 words; head
  and Quick start checksums equal; 3 paragraphs; every required string; scenario first and DCB defined where first
  used; no later-phase word or product name; accuracy and retry guards; vocabulary 76 lines; Vale no alert; typos,
  editorconfig-checker, `reuse lint`, `checkToolingInventory checkUpstreamRecords spotlessCheck` pass). The lefthook
  pre-commit hook passed on all six commits.
- Task 1 verify commands 1 to 4: pass (run after Task 1 and unchanged since; no script change after 3230089).
- Every CI shell test (`git ls-files -z -- 'scripts/test-*.sh' 'scripts/*/test-*.sh' | xargs -0 -r -n1 bash`): eleven
  suites, all `0 failed`; the reader-test suite `63 passed, 0 failed`.
- File scope (Task 2 verify 2): the files changed outside `.planning` since f378e56 are exactly `README.md`,
  `scripts/adr/reader-test.sh` and `scripts/adr/test-reader-test.sh`. The verify's own command is vacuous on macOS:
  BSD grep rejects the empty last alternative of `'README.md|...|'` with "empty (sub)expression", prints nothing and the
  `test -z` passes regardless. The listed files were checked by eye instead; a portable form drops the trailing `|`
  and the blank line.
- Task 2 verify 1 and Task 3 verify 1: fail by design of the outcome (no round passed, no independent read).
- By the verify-touched-modules skill no module check, architecture suite, coverage rule or Qodana run applies: no
  Kotlin, Gradle, `docs/` or `tooling/` file changed; the changed shell scripts ran their test script, shellcheck,
  typos, editorconfig-checker and `checkUpstreamRecords spotlessCheck`.

## Open item for the author

Taken up by quick task 261202-jsj
(`.planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md`), not resolved. It
calibrated persona P2, which describes the approach without naming it. The rule was fixed before any run: sixteen
alternating P0 and P2 runs on N1, N2 and the explained texts r2, r3 and r5. P2 was not adopted (keep-p0): it kept N1 and
N2 failing with the name counted, but still counted the name in 5 of its 6 runs on the explained texts (15 of 18
readers, against 17 of 18 under P0). So the persona's naming of DCB, the cause this item names below, is refuted as the
main cause. The script is unchanged, and the lead in the tree is still r5 (b1a894c), with no passing round and no
independent read. Then taken up by quick task 261202-kmv
(`.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md`), not resolved. Its
diagnostic asked the readers why they list the name: all 22 who listed it on an explained text coded it as the name of
an approach they had not met and said they can say its meaning, so it calibrated a changed reader-task definition (T1)
instead of revising the lead. T1 was not adopted (`keep-p0 stop`), because it still counted the name in 6 of 6 runs on
the explained texts; the script and the lead are unchanged. Then taken up by quick task 261202-p44
(`.planning/quick/261202-p44-name-dcb-as-an-established-approach-in-t/261202-p44-SUMMARY.md`), not resolved. It
answered the readers' requests in the lead under P0, with quoted sources for the name's origin and use, but all three
readers still listed the name in both of its rounds (r1 on 9818b84, r2 on f6bbf00), so its stop rule ended it with no
independent read; the README now holds the r2 text, not passed. Then taken up by quick task 261202-qiy
(`.planning/quick/261202-qiy-count-an-unexplained-term-only-when-the-/261202-qiy-SUMMARY.md`), not resolved. It
implemented the author's decision of 2026-12-02, that a listed term counts as unexplained only when the reader, asked a
follow-up, requests a definition the text lacks, and was to run the README rounds on E7 by the author's direction. Its
calibration, fixed before any run, rejected the rule by condition Q2 (in run cal-n2-a only one of the three N2 readers
kept the name counted) and by condition Q4 (ADR-0020 failed), so both scripts were restored to 020e417, no round ran,
and the README still holds E7 (f6bbf00), not passed. Then taken up by quick task 261202-ryw
(`.planning/quick/261202-ryw-decide-the-missing-definition-count-by-a/261202-ryw-SUMMARY.md`), not resolved. It
implemented the author's decision that a separate judge of the reader's follow-up words decides whether a listed term
counts, with the ADR condition "no ADR gets worse"; the calibration adopted the rule, and in the README rounds it ran on
E7 by the author's direction no reader counted the name, but the rounds stopped because the save-condition clause,
reworded after independent read 1 found three claims misleading, was counted in rounds r3 and r4 (README at 68b6f6d,
not passed). Then taken up by quick task 261202-tld
(`.planning/quick/261202-tld-reword-the-save-condition-of-the-readme-/261202-tld-SUMMARY.md`), resolved. It
implemented the orchestrator decision to keep bd4bfc1's corrected claims, reword the save condition from the code with
no back-reference to an earlier read, use the committed reader test (12109a1) unchanged and run N1 and N2 once (both
still fail with the name counted); the lead passed round r1, independent read 2 after the two read-1 claim fixes, and
the confirming round r3 (README at 9c11332, passed). The original text of this item follows.

The README lead did not pass and the task stopped after round 5. The evidence (D1 and its update) says the remaining
failure is the instrument, not the text: the shared persona's sentence "You have never read about Dynamic Consistency
Boundaries (DCB)" makes readers list the name whether or not the text explains it, so the reader test cannot pass any
text that must name DCB, as the README content gate requires. The plan's only persona candidate, P1, kept that sentence
and was calibrated on the r4 text alone. Decisions for the author, each a new plan with its own fixed rule:

- Calibrate a persona that drops or rewrites the DCB-name sentence (for example "You have never read about the approach
  the text describes and do not know its vocabulary"), with the same three conditions, but on two explained texts (r2
  and r3 of this task) as well as C0, and with N1 and N2 still required to fail with the name counted.
- Or exempt the name from the term count in the README gate only, with N2 replaced by a control whose mechanism is also
  missing, if the content gate already guarantees the explanation; this is a loosening and needs the author's judgement.
- Choose the lead text: the tree holds r5 (b1a894c, `labels` also counted); r2 (974ff68) and r3 (8a02726) had only the
  name counted. Either way an independent read and a confirming round remain to be run on the chosen text.

## Limitations of the evidence

- The reader task still calls the text "one subsection of an architecture decision record", which the README lead is
  not.
- Badge alt texts are set aside in the prose verdict and counted in the verdict as computed (they decided nothing:
  every round failed on prose terms).
- One sample of three readers and three judges per round; the per-reader rate of counting the name is the stable
  signal, not any single round.
- Calibration runs are not evidence of the lead's pass, and the rejudge ran judges only, on saved retellings.

## Commits

| Task | Commit | Message |
| --- | --- | --- |
| 1 | 3230089 | fix(quick-261202-idv): compare a Markdown link by its text in the reader-test verdict |
| 2 | 32f0453 | docs(quick-261202-idv): revise the README lead from the reader-test diagnosis |
| 2 | 974ff68 | docs(quick-261202-idv): revise the README lead after reader-test round 1 |
| 2 | 8a02726 | docs(quick-261202-idv): revise the README lead after reader-test round 2 |
| 2 | 0b9fd23 | docs(quick-261202-idv): revise the README lead after reader-test round 3 |
| 2 | b1a894c | docs(quick-261202-idv): revise the README lead after reader-test round 4 |

Measured: `git rev-list --count 5808048..HEAD` = 6. No deletions.

## Deviations from Plan

**1. Stopped after round 5, label r6 unused.** The plan stops "when r6 fails". After r5 failed, a sound pass needed a
passing Task 2 round, then an independent read with no false or misleading claim, then a passing confirming round
(Task 3 step 3), which is two more round labels; only r6 remained. No outcome of r6 could produce a pass, and using r6
as both the Task 2 pass and the confirming round would halve the plan's measurement. The label is left unused.

**2. Task 3 not executed beyond its records.** No independent read and no confirming round ran (see above). Task 3
step 5 (the 261202-eq0 SUMMARY) was done, recording the outcome rather than a resolution.

**3. The Diagnosis' conclusion on D1 was revised by later evidence.** Task 1 assigned D1 to the text after the P1
calibration; rounds 1 to 5 refuted that, and the SUMMARY records both, with the update marked.

**4. Execution notes.** The `def norm:` line was replaced with a short Python string replacement (byte-identical to the
plan's line, checked by string comparison) instead of the Edit tool, because the line is dense with escapes; every
other repository edit used the file tools. The verify commands ran from script files in the scratchpad because the
sandbox refused them as inline compound commands; the README gate copy adds only `>/dev/null` on `reuse lint` and `-q`
on Gradle. The plan commit ledger could not be written to the git directory (sandbox); the base is the dispatch commit
5808048.

SUMMARY.md, STATE.md and ROADMAP.md are not committed or updated by this executor; the quick-task orchestrator owns the
docs commit.

## Self-Check: PASSED

- FOUND: README.md, scripts/adr/reader-test.sh, scripts/adr/test-reader-test.sh, this SUMMARY, the 261202-eq0 SUMMARY
- FOUND: 3230089, 32f0453, 974ff68, 8a02726, 0b9fd23, b1a894c (`git log --oneline 5808048..HEAD`)
- typos and editorconfig-checker pass on both SUMMARY files
- The self-check confirms the record; the task outcome is not passed.
