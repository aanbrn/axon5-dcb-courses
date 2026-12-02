---
phase: quick-261202-eq0
plan: 01
subsystem: docs
tags: [readme, reader-first, dcb, vale, reader-test]
requires: []
provides:
  - "Reader-first README lead: the last-seat and three-course scenario, the Axon Framework 4 aggregate consequence, the DCB answer, Axon 5 versus Axon 4, the article's argument with its link, the rules enforced today"
  - "Vale vocabulary entry Pellegrini"
affects: [README.md]
tech-stack:
  added: []
  patterns: ["reader test of a non-ADR section through a temporary harness copy that differs from scripts/adr/reader-test.sh only in line 152"]
key-files:
  created: []
  modified:
    - README.md
    - config/vale/styles/config/vocabularies/Courses/accept.txt
decisions:
  - "Kept the text round 3 read, as the plan requires at the round cap, although round 1 scored better with the judges; the choice between them is left to the author"
metrics:
  duration: "about 15 minutes"
  completed: 2026-12-02
status: complete
requirements: [DOC-01]
actuals:
  tokens: 820
  tasks: 2
  commits: 3
plan_head_before: f819eb399e376b8aa7d02e2f791c88a5d2ab42ed
plan_head_after: 911a47dc126ecd6a6d55b66adf7be15dedd7a5f8
---

# Quick Task 261202-eq0: Rewrite the README lead paragraph Summary

The README lead is now three paragraphs (334 words): two students racing for the last seat under a three-course limit,
why an Axon Framework 4 aggregate design keeps the seat safe but lets the limit break until a saga undoes a
subscription, and how a command that reads only its course's and its student's events and saves on condition keeps
both rules in one step, with the name Dynamic Consistency Boundaries explained word by word. Every lint gate passes.
The reader test did not pass in three rounds (the name stays counted as unexplained by two of three readers), and this
is recorded below as an open item for the author.

## Final lead (README.md lines 7 to 11)

```markdown
Two students press Subscribe for the last free seat of a course at the same moment: one must get it and the other a clear "course full", and no student may hold more than three courses. With Axon Framework 4, the course and each student are aggregates of their own. Both subscriptions change the course aggregate and collide on its version number, so the seat is safe. But the three-course limit lives in the student aggregate, which a subscription does not change, so a student who subscribes to two courses at once can end up over the limit until a saga notices and undoes one.

Axon Framework 5 lets a command decide from past events without an aggregate, which Axon Framework 4 did not, and this project uses no aggregates at all. A subscription reads only the past events of its course and its student, decides, and saves its new event only if none of those events has changed since it read them. The event store checks that and refuses the save otherwise; the subscription then reads and decides again, so the second student finds the course full and both rules hold in one step. Each command thus guards the set of events it read: no other command may change them before it saves. That set is a boundary within which the command's rules stay consistent, and it is dynamic because every command draws its own; hence the name Dynamic Consistency Boundaries (DCB).

For the full argument, read Sara Pellegrini's article series ["Killing the Aggregate"](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html); in short, it argues that each decision should guard only the events it depends on, not the whole aggregate. So far the project enforces three rules this way, each tested with many concurrent commands against a real event store: unique course names, course capacity and at most three courses per student. It is a reference implementation for developers who know Axon Framework 4, built to production standards: every change passes tests, formatting, static analysis and licence checks in CI.
```

Word count: 320 (Task 1, the Draft lead verbatim), 338 (after round 1), 334 (final, after round 2). Cap 340.

## Commits

| Task | Commit | Message |
| --- | --- | --- |
| 1 | 460ef70 | docs(quick-261202-eq0): rewrite the README lead for a reader coming from Axon 4 aggregates |
| 2 | 6610086 | docs(quick-261202-eq0): revise the README lead after reader-test round 1 |
| 2 | 911a47d | docs(quick-261202-eq0): revise the README lead after reader-test round 2 |

Measured: `git rev-list --count f819eb3..911a47d` = 3. No deletions.

## Fact sources check (Task 1 step 1)

Every row of the Fact sources table was checked against its source and holds: `docs/event-model/subscribe-student.md`
(rules 4 and 5, forty students for ten seats, one student racing for four courses), `docs/event-model/create-course.md`
(twelve admins, one name, a real Axon Server), the `### Coming from aggregates` subsections of ADR-0024 and ADR-0026
(seat safe through the version collision, the limit in the student aggregate, the saga), the DCB skill lines 19 to 27
(boundary per decision, Sara Pellegrini, "Killing the Aggregate"), the STATE.md decision of Phase 03, and the CI jobs of
`.github/workflows/ci.yml` (Gradle build, integration tests, REUSE, typos, Vale, Qodana). No row was changed or
dropped. The two revisions after rounds 1 and 2 restate the same facts (the set of events a command reads, which no
other command may change before it saves; each command chooses its own) and add no claim; the article sentence now
reads "each decision should guard only the events it depends on, not the whole aggregate", which is the skill's "moves
the boundary from the stream to a set of events selected by a query" without the undefined word boundary.

## Reader test (Task 2)

- `$H` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T//261202-eq0-reader-test` (`${TMPDIR}/261202-eq0-reader-test`;
  `TMPDIR` ends in a slash).
- `claude --version`: `2.1.333 (Claude Code)`; the print-mode probe answered `OK`. Model alias `sonnet`.
- Harness diff (`diff scripts/adr/reader-test.sh "$H/reader-test-section.sh"`, 4 lines):

  ```text
  152c152
  < awk '/^### Coming from aggregates$/ { s = 1; next } s && /^#/ { exit } s' "$adr" >"$out/text-$n.md"
  ---
  > cp "$adr" "$out/text-$n.md"
  ```

- The first line of `$H/prose-verdict.jq` equals line 121 of the script. Nothing under `scripts/adr/` changed; the
  Points block, the prompts, the harness copy and `prose-verdict.jq` were never edited.

| Round | Text read | Exit | Prose verdict: kept terms | Kept outside refs | Set aside (badge only) | Clear | Scenario | With aggregates | With DCB | Prose verdict | Verdict as computed |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | 460ef70 (Draft lead verbatim) | 1 | `boundary`, `dynamic consistency boundaries (dcb)` | none | none | 3 | 3 | 3 | 3 | fail | fail (same terms) |
| 2 | 6610086 | 1 | `dynamic consistency boundaries (dcb)` | none | none | 3 | 3 | 3 | 2 | fail | fail (same term) |
| 3 | 911a47d (final) | 1 | `dynamic consistency boundaries` | none | none | 3 | 3 | 3 | 1 | fail | fail (same term) |
| 4 | 35e33e5 (after the independent read of this task) | 1 | `boundary`, `dynamic consistency boundaries`, `dynamic consistency boundaries (dcb)`, `sequence number` | none | none | 3 | 3 | 3 | 1 | fail | fail (same terms; `reported_but_not_in_the_text`: `sara pellegrini's series killing the aggregate`) |

Round 4 (added by quick task 261202-idv from `9061-r4/prose-verdict-9061.json` and `9061-r4/verdict-9061.json`) read
the text of 35e33e5, which merged the drafts and fixed the claims the orchestrator's independent read found misleading.
Missed points: judges 1 and 3, With DCB, the boundary point. All three readers quoted "Sara Pellegrini's series
\"Killing the Aggregate\"" as an outside reference; the verdict could not match a quote across a Markdown link and filed
it as not in the text (fixed in `scripts/adr/reader-test.sh` by 261202-idv). The final lead shown above was superseded
by 35e33e5 and then by quick task 261202-idv. The points block of this plan was replaced, for the README lead, by the
corrected `points-9061` block of the 261202-idv plan.

Per round:

- **Round 1.** Missed points: none (all three judges conveyed every heading). `reported_by_one_reader_only`: none.
  `reported_but_not_in_the_text`: "sara pellegrini's article series killing the aggregate" (one reader quoted it as an
  outside reference; the normalised text contains the Markdown link brackets, so it does not match, and as a
  one-reader report it would not count anyway). Readers 2 and 3 listed "Dynamic Consistency Boundaries (DCB)" and
  "boundary". Change after the round: the name sentence was rewritten to define the set of events a command guards
  first and then explain the three words of the name; the article sentence dropped "draw its own boundary instead of
  inheriting the fixed boundary of an aggregate" for "guard only the events it depends on, not the whole aggregate".
- **Round 2.** Missed points: judge 3, With DCB, the boundary point ("The events a command reads ... which is what
  'Dynamic Consistency Boundaries' means."). `reported_by_one_reader_only`: "axon framework 5". Readers 2 and 3 listed
  "Dynamic Consistency Boundaries (DCB)". Change after the round: the name moved to the end of the sentence, after the
  explanation of boundary, consistency and dynamic ("That set is a boundary within which the command's rules stay
  consistent, and it is dynamic because every command draws its own; hence the name Dynamic Consistency Boundaries
  (DCB).").
- **Round 3.** Missed points: judges 2 and 3, With DCB, the same boundary point. `reported_by_one_reader_only`:
  "openssf scorecard", "reuse status" (badge alt texts, outside the prose). Readers 1 and 3 listed "Dynamic Consistency
  Boundaries". No change after the round (cap reached).
- First reader's `with_dcb` retelling of round 3: "With Axon 5 there are no aggregates. A subscription command reads
  only the past events of its course and its student, decides, and saves its new event only if none of those events
  have changed since it read them. The event store checks this and refuses the save otherwise. The command then reads
  and decides again, so the second student finds the course full. Both rules (seat and three-course limit) are
  enforced in one step, with no saga, because each command guards exactly the set of events it read, and that set is
  its own boundary."

## Open item for the author

Taken up by quick task 261202-idv
(`.planning/quick/261202-idv-make-the-readme-lead-pass-a-sound-reader/261202-idv-SUMMARY.md`), and not resolved there:
it made the verdict compare Markdown links by their text and corrected the points, but five more revisions of the lead
still had the DCB name counted by two or three readers each, and its evidence places the cause in the reader persona,
which needs a new decision of the author. Then taken up by quick task 261202-jsj
(`.planning/quick/261202-jsj-calibrate-the-reader-test-persona-and-pa/261202-jsj-SUMMARY.md`), not resolved. Its
calibrated persona P2 never names DCB. P2 was not adopted, because it still counted the name on 5 of 6 runs over the
explained lead texts. That refutes the persona's naming of DCB as the main cause, and the lead was not changed. Then
taken up by quick task 261202-kmv
(`.planning/quick/261202-kmv-find-what-readers-need-to-accept-the-dcb/261202-kmv-SUMMARY.md`), not resolved. Its
readers, asked why, called the name one of an approach they had not met while saying they could tell its meaning from
the text. A reader-task definition that counts a term only when the reader cannot say what it means (T1) was
calibrated and not adopted, because it still counted the name on 6 of 6 runs over the explained lead texts; the lead
was not changed. Then taken up by quick task 261202-p44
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

The reader test reached its three-round cap without the prose verdict passing. In all three rounds two of three
readers counted the name Dynamic Consistency Boundaries as unexplained, although rounds 2 and 3 explain each word of it
before or where it appears. The reader persona of `scripts/adr/reader-test.sh` (lines 62 to 63) names "Dynamic
Consistency Boundaries (DCB)" itself as unknown vocabulary, which the planning probes already named as the likely cause;
the extracted section also starts with the fixed title "# Axon 5 DCB Courses", where the abbreviation appears before any
explanation. Round 3 also lost two judges on the boundary point, so on the judges round 1 (the Draft lead, judges 3, 3
and 3) read better than the final text (judges 3, 3 and 1). Per the plan the tree keeps the text round 3 read, which
passes every Task 1 gate. Decisions for the author: keep the final text, restore the round 1 wording of the name
sentence (`git show 460ef70:README.md`), or treat the counted name as an artefact of the persona and rely on the
orchestrator's independent fresh-agent read. The points, prompts and harness were not weakened.

## Limitations of the evidence

- The reader task calls the text "one subsection of an architecture decision record", which the README lead is not.
- The badge alt texts are set aside in the prose verdict and counted in the verdict as computed; in these rounds no
  badge term reached the two-reader majority, so both verdicts agree.
- One round per text carries run-to-run variance (three readers, three judges each).
- The planner's four probe rounds ran on drafts in a scratch directory and are not evidence.

## Gates (final tree, 911a47d)

- Task 1 verify command, verbatim: pass (`head -n 6` and `## Quick start` region checksums equal the fedc2c2 values;
  3 paragraphs; no list, table, heading or quote line; 334 words; every required string present; scenario first and
  DCB defined where first used; no later-phase feature words; `Pellegrini` after `Paketo`; vocabulary 76 lines; Vale no
  alert on README.md; typos, editorconfig-checker and `reuse lint` pass; `./gradlew checkToolingInventory spotlessCheck`
  BUILD SUCCESSFUL). It also passed after Task 1 and after each revision before its commit.
- Task 2 verify 1 (harness diff, jq first line, last round has a prose verdict, round 3 reached, the last round read
  the lead now in the tree): pass.
- Task 2 verify 2 (`git diff --name-only fedc2c2 HEAD` outside `.planning` lists exactly README.md and the vocabulary
  file): pass.
- The lefthook pre-commit hook (format, gitleaks, reuse, typos, Vale) passed on all three commits.
- By the verify-touched-modules skill no module check, architecture suite, coverage rule or Qodana run applies: no
  Kotlin or Gradle file changed and no Gradle task or architecture rule reads README.md.

## Deviations from Plan

### Execution notes

**1. Harness files written with the Write tool instead of a shell heredoc.**
- **Found during:** Task 2 step 2.
- **Issue:** the worktree sandbox refused the compound shell command that wrote `prose-verdict.jq` and `run-round.sh`.
- **Fix:** both files were written with the Write tool with the exact content of the Harness section;
  `reader-test-section.sh` was produced by the plan's `awk`. The Task 2 verify checks (diff of 4 lines starting with
  `152c152`, first jq line equals script line 121) pass.

**2. Plan commit ledger kept in the record, not on disk.** The sandbox refused the ledger write of protocol 0c; the
base f819eb3 is the dispatch base and the count is measured with `git rev-list --count f819eb3..HEAD`.

Otherwise the plan was executed as written. SUMMARY.md, STATE.md and ROADMAP.md are not committed or updated by this
executor; the quick-task orchestrator owns the docs commit.

## Self-Check: PASSED

- FOUND: README.md, config/vale/styles/config/vocabularies/Courses/accept.txt
- FOUND: 460ef70, 6610086, 911a47d (ancestors of HEAD)
