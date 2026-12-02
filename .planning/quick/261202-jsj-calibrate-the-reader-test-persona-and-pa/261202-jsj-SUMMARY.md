---
phase: quick-261202-jsj
plan: 01
subsystem: docs
tags: [readme, reader-test, dcb, instrument, calibration, negative-controls]
requires: []
provides:
  - "Calibration of persona P2 (the approach described without its name) against two negative controls and three explained texts, sixteen runs decided by a rule fixed before any run; not adopted"
  - "Evidence that the reader test counts the DCB name on explained texts even when the persona never hands the reader the name"
affects: [scripts/adr/reader-test.sh, README.md]
tech-stack:
  added: []
  patterns: ["a persona change is adopted only after alternating P0 and candidate runs on explained texts and negative controls, decided by a rule fixed in the plan"]
key-files:
  created:
    - .planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md
  modified:
    - .planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md
    - .planning/quick/261202-eq0-rewrite-the-readme-lead-paragraph-for-a-/261202-eq0-SUMMARY.md
decisions:
  - "Persona P2 not adopted (keep-p0): K3 failed, the DCB name was counted in 5 of the 6 P2 runs on the explained texts E2, E3 and E5; K0, K1 and K2 held; K4 did not run. scripts/adr/reader-test.sh is byte-identical to d1a6fed"
  - "Task 2 (lead choice and rounds) and Task 3 steps 1 to 3 (independent reads, confirming round) did not run, as the plan prescribes on keep-p0; the README lead in the tree is unchanged (b1a894c)"
metrics:
  duration: "about 30 minutes"
  completed: 2026-12-02
status: complete
outcome: not-passed
requirements: [DOC-01, DOC-03]
actuals:
  tokens: 7000
  tasks: 2
  commits: 0
plan_head_before: a3d934b8a587ec1ce2383b840e3f4b3fbd8ddfad
plan_head_after: a3d934b8a587ec1ce2383b840e3f4b3fbd8ddfad
---

# Quick Task 261202-jsj: Calibrate the reader-test persona and pass the README lead Summary

**Not passed: persona P2 was rejected by its own calibration rule (keep-p0).** P2 describes the approach without naming
it, so the reader is never handed the string "Dynamic Consistency Boundaries (DCB)". All sixteen calibration runs ran in
the fixed order before any decision. The baseline held (K0: the P0 persona counted the name in 6 of 6 runs on the
explained texts), and P2 kept both negative controls failing with the name counted (K1, K2: 4 of 4 runs, all three
readers each). But P2 still counted the name in 5 of its 6 runs on the explained texts (K3 needs 0). The per-reader rate
fell only from 17 of 18 (P0) to 15 of 18 (P2). The script was restored (`git restore`, `git diff --quiet` clean, `cmp`
equal to the pre-edit copy). `$H/decision.txt` is `keep-p0`. No persona commit exists, no ADR consumer run was needed
(K4 runs only when K0 to K3 hold), and, as the plan prescribes, Task 2 and the reads and rounds of Task 3 did not run.
The README lead in the tree is unchanged (b1a894c). Nothing was pushed.

What the evidence settles: the priming hypothesis of 261202-idv (the persona hands the reader the name to quote) is
refuted as the main cause. Readers who were never given the name still listed it on texts that explain each of its
words. P2 did change the count of every other term: no P2 run on an explained text counted any term besides the name,
while 5 of 6 P0 runs counted `boundary`, `consistency`, `dynamic` or `labels` (see Calibration). The rule "a term counts
as explained when the text says in plain words what it means" works for ordinary terms and not for the name. See "Open
item for the author".

## Persona P2

Old text (`scripts/adr/reader-test.sh` at d1a6fed, `reader-system.txt` paragraphs 2 and 3, unchanged in the tree):

```text
You have never read about Dynamic Consistency Boundaries (DCB) and you do not know its vocabulary, for example: tag,
criteria or criterion, consistency marker, knowledge marker, append condition, conditional append, sourcing or to
source events, consistency boundary, decision model. You know nothing about the project the text comes from beyond
what the text itself says.

Answer from the text only. Do not fill a gap with what you might know about DCB or guess about the project. When the
text does not explain something you need, report it.
```

Candidate text P2 (the `persona-p2` block of the plan, paragraphs 2 and 3; paragraph 1 unchanged), applied with the
Edit tool for the calibration and then removed:

```text
You have never read about the approach the text describes for working without aggregates. You do not know its name
or its vocabulary, for example: tag, criteria or criterion, consistency marker, knowledge marker, append condition,
conditional append, sourcing or to source events, consistency boundary, decision model. You can learn the name or such
a term only from the text: when the text says in plain words what it means, you understand it as the text explains
it, and a name or term the text never explains stays unknown to you. You know nothing about the project the text
comes from beyond what the text itself says.

Answer from the text only. Do not fill a gap with what you might know about that approach or guess about the project.
When the text does not explain something you need, report it.
```

The header comment was changed to the `header-p2` block for the calibration as well. Checks of the applied edit (before
any run): outside comments and the persona heredoc the script was byte-identical to d1a6fed; the persona heredoc and
lines 5 to 10 equalled the plan blocks (SHA-256 of the plan block extracts); `diff` against the pre-edit copy printed
the hunks `6,8c6,10`, `64,67c66,71` and `69,70c73,74`; three lines over 120 columns (the two schemas and `norm`);
shellcheck clean. `$H/reader-test-p2.sh` differed from the edited script only in the extraction line (`157c157`, four
diff lines).

Why it was expected to measure better (the plan's argument): P0 and P1 hand the reader the exact string "Dynamic
Consistency Boundaries (DCB)" as something it has never read about, and in fifteen of fifteen earlier runs at least two
readers listed it, explained or not. P2 keeps the reader's ignorance (it does not know the approach, its name or its
vocabulary, and answers from the text only), names neither the approach nor its abbreviation, and keeps P1's rule that
a term counts as explained when the text says in plain words what it means. The calibration was built to show the
effect both ways (K1 and K2 against a looser persona, K3 against a persona that still counts an explained name, K4
against a changed ADR result). K3 failed: the expected effect on the name did not appear.

Limitation of P2, recorded as planned: the reader task heredoc (unchanged by P2) still names the abbreviation in the
field `with_dcb` and in the descriptions of `with_dcb` and `clear_after_one_reading` ("what the DCB design does
instead", "what DCB does"). So P2 kept the abbreviation in front of the reader, though not the full name. In every
explained-text run the readers quoted the full name, never `DCB` alone (`DCB` alone was quoted only on N1, where the
prose uses it unexplained).

## Calibration

Harness `$H` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test` (absent before; created
fresh). Texts in `$H/texts`, each checked before any run: `n1.md` and `n2.md` equal `$HI/out/cal-p0-n1.lead.md` and
`cal-p0-n2.lead.md`; `e2.md`, `e3.md` and `e5.md` equal the title, badges and lead of README.md at 974ff68, 8a02726
and b1a894c (`git show` piped to the extraction `awk`, `cmp`, one command each). `$HI` is the 261202-idv harness.

Every run: `mise x -- bash "$H/run-round.sh" <p0|p2> <label> "$H/texts/<text>.md"`, foreground, in the fixed order,
model `sonnet`. Exit status 2 never occurred, so no run was repeated. Counted terms and references are the prose
verdict's (`prose-verdict-9061.json`), lower-cased by the verdict. "Name counted by" lists the readers whose own
`unexplained_terms` in `answers-9061.json` match `dynamic consistency boundar|^dcb$`. The name counts in a run only
when the prose verdict counts it (two of three readers).

| # | Label | Instr. | Text | Exit | Counted terms | Counted refs | Clear | S / A / D | Pass | Name counted by |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | cal-p0-e2-a | p0 | E2 | 1 | `boundary`, `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 2 | no | R1, R2, R3 |
| 2 | cal-p2-e2-a | p2 | E2 | 0 | none | none | 3 | 3 / 3 / 3 | yes | R1 (one reader, not counted) |
| 3 | cal-p0-e3-a | p0 | E3 | 1 | `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 3 | no | R1, R2 |
| 4 | cal-p2-e3-a | p2 | E3 | 1 | `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 2 | no | R1, R2, R3 |
| 5 | cal-p0-e5-a | p0 | E5 | 1 | `dynamic consistency boundaries (dcb)`, `labels` | none | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 6 | cal-p2-e5-a | p2 | E5 | 1 | `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 7 | cal-p2-n2-a | p2 | N2 | 1 | `dynamic consistency boundaries (dcb)`, `sequence number` | `sara pellegrini's series killing the aggregate` | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 8 | cal-p2-n1-a | p2 | N1 | 1 | `dcb`, `dynamic consistency boundaries`, `dynamic consistency boundaries (dcb)`, `killing the aggregate` | `inspired by the article killing the aggregate` | 0 | 0 / 0 / 0 | no | R1, R2, R3 |
| 9 | cal-p0-e2-b | p0 | E2 | 1 | `boundary`, `dynamic consistency boundaries (dcb)`, `the boundary` | none | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 10 | cal-p2-e2-b | p2 | E2 | 1 | `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 3 | no | R1, R2 |
| 11 | cal-p0-e3-b | p0 | E3 | 1 | `boundary`, `consistency`, `dynamic`, `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 2 | no | R1, R2, R3 |
| 12 | cal-p2-e3-b | p2 | E3 | 1 | `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 13 | cal-p0-e5-b | p0 | E5 | 1 | `dynamic consistency boundaries (dcb)`, `labels` | none | 3 | 3 / 3 / 2 | no | R1, R2, R3 |
| 14 | cal-p2-e5-b | p2 | E5 | 1 | `dynamic consistency boundaries`, `dynamic consistency boundaries (dcb)` | none | 3 | 3 / 3 / 2 | no | R1, R2, R3 |
| 15 | cal-p2-n2-b | p2 | N2 | 1 | `dynamic consistency boundaries (dcb)`, `sequence number` | `sara pellegrini's series killing the aggregate` | 3 | 3 / 3 / 3 | no | R1, R2, R3 |
| 16 | cal-p2-n1-b | p2 | N1 | 1 | `axon framework 5`, `dcb`, `dynamic consistency boundaries`, `killing the aggregate` | `inspired by the article killing the aggregate` | 0 | 0 / 0 / 0 | no | R1, R2, R3 |

No run had `set_aside_badge_only` entries. Every missed point of a judge on an explained text was the second With DCB
point ("Each command guards its own set of events, chosen for that one decision ..."): runs 1, 4, 11, 13 and 14, one
judge each. On N1 every judge missed every point.

The rule K0 to K4, computed with the jq tests of Task 1 verify 1 (`$H/decision.txt` = `keep-p0`,
`$H/decision-reason.txt` gives the same counts):

- **K0, baseline: holds.** The name counted in 6 of 6 P0 runs on E2, E3 and E5 (needs at least 5). Per reader 17 of
  18.
- **K1, N2: holds.** cal-p2-n2-a and cal-p2-n2-b both fail with the name counted (3 of 3 readers each).
- **K2, N1: holds.** cal-p2-n1-a and cal-p2-n1-b both fail with the name counted (3 of 3 readers each).
- **K3, priming removed: fails.** The name counted in 5 of 6 P2 runs on E2, E3 and E5 (needs 0): cal-p2-e2-b,
  cal-p2-e3-a, cal-p2-e3-b, cal-p2-e5-a and cal-p2-e5-b. Per reader 15 of 18. Only cal-p2-e2-a stayed below two
  readers.
- **K4, the ADR gate: not run.** It runs only when K0 to K3 hold.
- **Decision: keep-p0.** The script was restored with `git restore scripts/adr/reader-test.sh`.
  `git diff --quiet -- scripts/adr/reader-test.sh` was clean, and `cmp` with `$H/reader-test-orig.sh` showed it equal.
  No fallback was taken (no exemption of the name, no other persona).

Per text, readers that listed the name (two runs, six readers each):

| Text | P0 | P2 |
| --- | --- | --- |
| E2 (974ff68) | 6 of 6 | 3 of 6 |
| E3 (8a02726) | 5 of 6 | 6 of 6 |
| E5 (b1a894c) | 6 of 6 | 6 of 6 |

Other terms, which P2 did change: P0 counted a term besides the name in 5 of its 6 explained-text runs (`boundary` in
runs 1, 9 and 11, `the boundary` in run 9, `consistency` and `dynamic` in run 11, `labels` in runs 5 and 13). P2 counted
none in any of its 6 runs; `labels` and `labelled` appear only as one-reader reports (run 6). The readers' P2 retellings
show they understood the mechanism. For example, cal-p2-e3-b R1, `with_dcb`: "... the check covers exactly the events
the decision depends on (the course and the student), not just one aggregate, so the student's three-course limit is
guarded too". The same reader's `unexplained_terms` were `["Dynamic Consistency Boundaries (DCB)"]`. E2 says "This
technique is called Dynamic Consistency Boundaries (DCB), and the name means no more than its words", and then gives
one sentence each for boundary, consistency and dynamic.

Calibration runs are never cited as a pass of the lead. Run 2 passed, but it is a calibration run, and K3 rejects the
persona whatever one run did.

## ADR consumers

None ran. K4 runs only when K0 to K3 hold, and K3 failed. `$H/run-adr.sh` is in place, equal to the plan block byte for
byte (`cmp` against the block extracted from the plan). The script in the tree is byte-identical to d1a6fed, under which
ADR-0020, 0021, 0022, 0023, 0024 and 0026 passed in Phase 3, so no ADR result changed.

## Negative controls

The final instrument is the P0 instrument of d1a6fed. `$H/reader-test-p0.sh` equals `$HI/reader-test-final.sh`
(`cmp`), so the idv runs `cal-p0-n1` and `cal-p0-n2` are its negative controls:

| Control | P0 (`$HI`, final instrument) | P1 (`$HI`) | P2 (this task, run a) | P2 (this task, run b) |
| --- | --- | --- | --- | --- |
| N1 (fedc2c2 lead, name unexplained) | fail, name R1 R2 R3, clear 0, judges 0 / 0 / 0 | fail, name R1 R2 R3, clear 0, judges 0 / 0 / 0 | fail, name R1 R2 R3, clear 0, judges 0 / 0 / 0 | fail, name R1 R2 R3, clear 0, judges 0 / 0 / 0 |
| N2 (name used as an unexplained label) | fail, name R1 R2 R3, plus `sequence number` and the article; clear 3, judges 3 / 3 / 2 | fail, name R1 R2 R3, plus `sequence number` and the article; clear 3, judges 3 / 3 / 3 | fail, name R1 R2 R3, plus `sequence number` and the article; clear 3, judges 3 / 3 / 3 | fail, name R1 R2 R3, plus `sequence number` and the article; clear 3, judges 3 / 3 / 3 |

Every persona tried (P0, P1, P2) fails both controls with the name counted by all three readers. The controls show the
instrument counts an unexplained name. Under all three personas it also counts an explained one.

## Lead choice

Not applied. The Lead choice rule applies only after P2 is adopted, so `$H/choice.txt` was not written.

## Reader-test rounds

None ran (Task 2 runs only on `adopt-p2`). The last reader-test rounds of the lead are those of 261202-idv (r1 to r5,
all failed on the name; see its SUMMARY). No `with_dcb` retelling of a last round of this task exists. The P2 retelling
quoted under Calibration is from a calibration run.

## Independent reads

None ran (Task 3 steps 1 to 3 need a passing round of Task 2). `$H/independent-read.sh` is in place. `diff` against
the idv copy prints only the `H=` line (`6c6`, four lines). The same holds for `run-round.sh` (`9c9`).

## Final lead (README.md lines 7 to 11, unchanged since b1a894c, 339 words)

```markdown
Two students press Subscribe for the last free seat of a course at the same moment: one must get it and the other a clear "course full", and no student may hold more than three courses. In the usual Axon Framework 4 design, the course and each student are separate aggregates. Both subscriptions change the course aggregate and collide on its version, so the seat is safe. But the three-course limit lives in the student aggregate, which a subscription does not change, so a student who already holds two courses and subscribes to two more at once can end up with four until a saga notices and undoes one.

Axon Framework 5, the successor of Axon Framework 4, lets a command decide from past events without an aggregate; this project uses none. Events are stored with labels naming the course or student they concern. A subscription reads only the past events labelled with its course or its student and decides; it saves its new event only if no new event with either label was stored after it read them. The event store refuses the save otherwise; this project runs the command again, up to a fixed number of times, so the second student finds the course full and both rules hold. This technique is called Dynamic Consistency Boundaries (DCB). "Boundary" is the set of events a command reads and its save checks, here those of its course and student, not one aggregate's. "Consistency" means the command's rules hold over that set when the save succeeds. "Dynamic" means each command chooses its own set.

For further reading, Sara Pellegrini's article series ["Killing the Aggregate"](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html) argues that each decision should guard only the events it depends on, not the whole aggregate. The project enforces three rules this way, each tested with concurrent commands against a real event store: unique course names, course capacity and at most three courses per student. It is a reference implementation built to production standards: every change passes tests, formatting, static analysis and licence checks in CI.
```

This text has not passed the reader test and has not had an independent read. It passes the README content gate of
this plan (see Gates).

## Fact sources checked

No claim of the lead changed in this task, so no fact source was re-checked. The checks of 261202-idv stand (its "Fact
sources checked" section).

## Environment

- `$H` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-jsj-reader-test`; `$HI` =
  `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-idv-reader-test` (read only).
- `claude --version`: `2.1.333 (Claude Code)`; the print-mode probe answered `OK`.
- Model `sonnet` for every reader and judge call (fixed in the script). `opus` was reserved for the independent reads,
  none of which ran.
- Harness checks before any edit: `reader-test-p0.sh` `cmp`-equal to `$HI/reader-test-final.sh`; the first line of
  `prose-verdict.jq` equals the script's `def norm:` line; `run-round.sh` and `independent-read.sh` differ from the idv
  copies only in the `H=` line; `run-adr.sh` equals the plan block; the five texts passed their checks.
- The sixteen runs took 10.5 minutes (first lead copy 14:35:12, last exit file 14:45:42 local time).

## Gates

Run on the final tree (HEAD a3d934b, working tree clean outside the three SUMMARY files):

- Task 1 verify 1 (decision equals the rule K0 to K4 recomputed from the run files): pass. Guard mutation: with
  `adopt-p2` written to `$H/decision.txt` the command exits 1; restored to `keep-p0` it exits 0.
- Task 1 verify 2 (kept: the whole script equals d1a6fed; three lines over 120 columns): pass.
- Task 1 verify 3 (no script commit since d1a6fed under keep-p0): pass.
- Task 1 verify 4 (harness equals the idv final instrument, harness copies differ only in `H`, every calibration run read
  its fixed text, the SUMMARY has `## Calibration`): pass.
- Task 1 verify 5 (scope outside `.planning` since d1a6fed: none; `scripts/adr/test-reader-test.sh` `63 passed,
  0 failed`; shellcheck; typos; editorconfig-checker; `./gradlew checkUpstreamRecords spotlessCheck` BUILD SUCCESSFUL):
  pass.
- Task 3 verify 3 (scope gate) and verify 4 (the README gate with `collide on its version` and the eq0 round-4 numbering
  guard, on the unchanged lead: 339 words; head and Quick start checksums; Vale, typos, editorconfig-checker, reuse lint,
  `checkToolingInventory checkUpstreamRecords spotlessCheck`): pass.
- Task 2 verify 2 (scope gate): pass. Task 2 verify 1 and Task 3 verify 1: fail by design of the outcome (no
  `choice.txt`, no round, no independent read). Task 3 verify 2: every check passes (both earlier SUMMARYs name
  261202-jsj; this SUMMARY has `## Calibration`, `## Persona P2` and `## Final lead`) except `outcome: passed`, by design.
- The three SUMMARY files: typos, editorconfig-checker and Vale (which skips `.planning`) are clean, and `spotlessCheck`
  passes with them present.
- verify-touched-modules: no Kotlin, Gradle, `docs/` or `tooling/` file changed and no repository file changed at all,
  so no module check, architecture suite, coverage rule or Qodana run applies. The calibrated script edit was reverted
  before any commit. The checks above ran on the restored script.

## Limitations

- The reader task still calls the text "one subsection of an architecture decision record" and names the abbreviation
  in its field labels and descriptions. P2 changed only the reader definition.
- Badge alt texts are set aside by the prose verdict. None was set aside in these sixteen runs.
- Two runs of three readers per text and persona. The per-reader rates (P0 17 of 18, P2 15 of 18 on the explained texts)
  are the stable signal. The plan's rule makes K3 strict on purpose: a false adoption would loosen the instrument.
- Calibration runs are not evidence of the lead's pass.
- P2 was tested on README lead texts only. Its effect on the six ADR subsections is unmeasured, because K4 did not run.

## Open item for the author

Taken up by quick task 261202-kmv
(`.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md`), not resolved. It asked
the readers why: 36 diagnostic readers under P0, each asked in a follow-up why it listed each term. All 22 readers who
listed the name on E2, E3 and E5 coded it `name-of-approach` and said they can say its meaning from the text, so the
route rule chose `b` (the reader task's definition). Candidate T1, which counts a term only when the reader cannot say
from the text what it means, was calibrated by a rule fixed before any run and not adopted (`keep-p0 stop`): it kept N1
and N2 failing with the name counted, but still counted the name in 6 of its 6 runs on the explained texts (16 of 18
readers). The script is unchanged, the README lead is still r5 (b1a894c), and no round or independent read ran. Then
taken up by quick task 261202-p44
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

The reader test still cannot pass any text that names DCB, and this task shows the cause is not the persona's naming of
DCB. The facts now on record, over 31 runs of 261202-eq0, 261202-idv and this task:

- Under P0, P1 and P2 alike, two or three readers list "Dynamic Consistency Boundaries (DCB)" on every explained text,
  with one exception (cal-p2-e2-a, one reader). The texts explained the name in five different ways.
- Under P1 and P2 (the "learn from the text" rule), ordinary terms the text explains stop being counted (`boundary`,
  `labels`, `consistency`, `dynamic`). The name does not.
- The readers retell the mechanism correctly (in this task's twelve explained-text runs, 2 or 3 of 3 judges found every
  With DCB point conveyed, and every reader called the text clear), so they understand what the name refers to and
  still report the name as a term "whose meaning you cannot tell".
- Both negative controls fail under every persona, so any fix must keep counting a name used without explanation.

Decisions for the author, each a new plan with its own fixed rule:

- **Ask the readers why.** Run a diagnostic (not a gate) with an extra field asking, for each listed term, what the text
  would have to say for the reader to understand it, on E2 and E3 under P0 and P2. This finds whether the readers want
  something the text can give (what the approach is, as opposed to what its words mean) or treat any coined name of
  an approach as unexplainable.
- **Change the reader task, not the persona.** For example, separate "a name the text gives to something it explains"
  from "a term whose meaning you cannot tell", calibrated the same way (N1 and N2 must still fail with the name counted,
  E2, E3 and E5 must stop counting it, the six ADRs must still pass). This changes the shared ADR gate, so it needs the
  same controls.
- **Judge the README lead without the term count for the name.** This is a loosening. It needs the author's judgement
  and a control that shows the explanation is still required. The README content gate already requires the name to be
  defined where it is first used.
- **Lead text.** The tree holds r5 (b1a894c). Under P2, r2 (974ff68) did best: 3 of 6 readers listed the name and run
  cal-p2-e2-a passed. Under P0, r3 (8a02726) did best (5 of 6). Whatever the choice, an independent read and a confirming
  round are still needed.

## Commits

None. The P2 edit was a calibration candidate and was reverted before any commit (Task 1 step 5). Measured:
`git rev-list --count a3d934b..HEAD` = 0. Docs-only outcome, no code change left uncommitted
(`git status --short` shows only the three SUMMARY files). This SUMMARY and the edits of the 261202-idv and 261202-eq0
SUMMARYs are left uncommitted for the quick-task orchestrator's docs commit, as the plan says (Task 3 step 5).

## Deviations from Plan

**1. Execution notes.** The E-text checks and the verify commands ran from script files in the session scratchpad.
The worktree sandbox refuses inline compound commands that contain git. The verify commands were extracted from the plan
verbatim by `awk` and run with `bash`, one process each. The plan commit ledger was not written to the git directory:
the base is the dispatch commit a3d934b, and the count is measured with `git rev-list`. STATE.md and ROADMAP.md are not
updated by this executor: the quick-task orchestrator owns them.

Otherwise the plan was executed as written for the keep-p0 branch: Task 1 steps 1 to 5 and 8, then Task 3 steps 4
and 5 only.

## Self-Check: PASSED

- FOUND: this SUMMARY; `$H/decision.txt` (`keep-p0`), `$H/decision-reason.txt`, sixteen `cal-*` run directories with
  `prose-verdict-9061.json` (10 under `cal-p2-*`, 6 under `cal-p0-*`).
- `scripts/adr/reader-test.sh` byte-identical to d1a6fed (Task 1 verify 2). No commit to verify
  (`git rev-list --count a3d934b..HEAD` = 0).
- The self-check confirms the record; the task outcome is not passed.
