---
phase: quick-261202-tld
plan: 01
subsystem: docs
tags: [reader-test, readme, dcb, independent-read]
requires:
  - 261202-ryw adopted reader test (scripts/adr/reader-test.sh at 12109a1)
  - bd4bfc1 corrected claims of the README lead
provides:
  - README lead whose save condition names the events it checks by what they are about, with no back-reference
  - README lead that passed a round, a clean independent read and a confirming round on the same text
affects:
  - README.md lead (lines 7 to 11)
tech-stack:
  added: []
  patterns:
    - save condition worded from the append condition of SubscribeStudentSlice (criteria(id) plus the idempotency criterion)
key-files:
  created: []
  modified:
    - README.md
decisions:
  - The save condition reads "only if no event about that course's seats or that student's courses was stored meanwhile"
  - Read-1 student-aggregate finding fixed by narrowing ("does not change in the same save"), keeping the protected phrase
  - Read-1 tested-rules finding fixed as "enforces its rules this way and tests ... with concurrent commands"
  - r2 failed only on counted outside references, so r3 reran the same text, as the Round rules say, and passed
metrics:
  duration: 20 min
  completed: 2026-12-02
status: complete
outcome: passed
actuals:
  tokens: 9000
  tasks: 3
  commits: 2
commits: 2
plan_head_before: bbf96f49065ed64c3149da424d243b51c1d26374
plan_head_after: 9c113327da7ff523ea6b0052a3b23c4196cb87e3
---

# Quick Task 261202-tld: Reword the save condition of the README lead in plain terms and pass the reader test Summary

The README save condition now names the events it checks by what they are about: "only if no event about that
course's seats or that student's courses was stored meanwhile". That clause replaces the back-reference that rounds r3
and r4 of 261202-ryw counted. The committed reader test (12109a1) was used unchanged, and N1 and N2 still fail with the
name counted. The lead passed round r1. Independent read 1 found two other claims misleading, and both were fixed
(9c11332). Independent read 2 on 9c11332 was clean. The first confirming round r2 failed only because two readers
quoted two outside references. Under the Round rules that means no text change, so r3 reran the same text and passed.
`outcome: passed`, README at 9c11332.

## Harness

- `$H` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test`. It did not exist before the task,
  so no `.attempt-<n>` move was needed. It was created with `mkdir`. The `tld-setup` block was extracted with the plan's
  awk into `$H/setup.sh` and run once through `mise x -- bash`. It exited 0, and the last line of `$H/setup.log` is
  `harness ready: /var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test`.
- The setup checks hold the evidence. `scripts/adr/reader-test.sh` equals `$HR/reader-test-new.sh`, which is the ryw
  copy of 12109a1, and `$H/reader-test-committed.sh` keeps it. `$H/reader-test-f.sh` (F) is derived as ryw derived it
  and equals `$HR/reader-test-f.sh`, with only the two lines of the subsection extraction differing. The prose verdict
  is the ryw copy. `run-round.sh` and `independent-read.sh` are the ryw copies with only the `H=` line changed. N1 and
  N2 equal the qiy copies, and the points block holds `With DCB` once.
- `$H/notes.md` holds the running record of every label, check and read. `$H/outcome.txt` holds `passed`. The plan
  head ledger is `$H/plan-head-before.txt` (see Deviations).
- The instrument was never changed: Task 3 verify 1 compares `scripts/adr/reader-test.sh` with the harness copy and
  finds `scripts` and `docs` unchanged since 019679c.

## Negative controls

Each control ran once, before any README change, through `mise x -- bash "$H/run-round.sh" f ctl-<x> "$H/texts/<x>.md"`
(about 56 s each).

- ctl-n1: exit 1. The prose verdict counted the terms `axon framework 5`, `dcb`, `dynamic consistency boundaries (dcb)`
  and `killing the aggregate`, and the outside reference `inspired by the article killing the aggregate`. Badge-only
  items were set aside: `openssf scorecard` and `reuse status`. Clear 0, judges 0 / 0 / 0. All three readers listed
  the name:
  - Reader 1, `Dynamic Consistency Boundaries (DCB)`, judge true, follow-up true: "The intro would need to say, where it
    first names it, what DCB is: for example, an approach to enforcing consistency without fixed aggregates, and how it
    differs from them." Reader 1 also listed `DCB`, judge true: "The text would need to state what the abbreviation
    stands for and means, and what it does differently from aggregates, in the first sentence that uses it."
  - Reader 2, judge true, follow-up true: "The text would need to state, right where DCB is first named, what DCB is,
    for example that it is a way of enforcing consistency without aggregates, and what the boundary means."
  - Reader 3, judge true, follow-up true: "The text would need to say, in the first sentence where it appears, what DCB
    means: what kind of boundary it is and how it replaces the aggregate as the unit that keeps data consistent."
- ctl-n2: exit 1. The prose verdict counted the terms `dynamic consistency boundaries (dcb)` and `sequence number`, and
  the outside reference `sara pellegrini's series killing the aggregate`. Clear 3, judges 3 / 3 / 2. All three readers
  listed the name:
  - Reader 1, judge true, follow-up false: "The text would need to say, where it first introduces it, what DCB is, for
    example that it is an approach where each command guards only the events it depends on instead of a whole
    aggregate. The text only says Axon 5 supports it and that this project uses it instead of aggregates, and the last
    paragraph gives the gist only via the linked series."
  - Reader 2, judge true, follow-up false: "The text would need to state in one sentence, where it first names DCB,
    what the term means, for example that it is an approach where each command guards only the events it depends on
    instead of a whole aggregate. The text only describes the project's design and gives that idea in the last
    paragraph, attributed to the series, without saying that this is what DCB names."
  - Reader 3, judge false, follow-up false: "The text would need to say, where it first names DCB, what it is: an
    approach where each decision guards only the events it depends on instead of a whole aggregate. The text gives that
    gist only later, in the paragraph about Pellegrini's series, and the opening mention leaves the name itself
    undefined."
- Both controls exited 1 with the name counted, so no control stop applied.

## The new wording

The plan's section "The save condition, from the code" derived the wording, and the executor checked that derivation
against the code:

- `SubscribeStudentSlice.kt` lines 141 to 155: `criteria(id)` is an `EventCriteria.either` of two sets. The first is
  the events tagged `course=<id>` of the types `CourseCreated`, `StudentSubscribed` and `StudentUnsubscribed`. The
  second is the events tagged `student=<id>` of the types `StudentRegistered`, `StudentSubscribed` and
  `StudentUnsubscribed`. The KDoc (lines 50 to 66) states that the course exists, how many seats it has and how many
  are taken; that the student exists and how many courses it holds; and that "a subscription conflicts only with a
  concurrent event that changes one of these two counts".
- ADR-0021 lines 83 to 87: the idempotency interceptor sources the events tagged `idempotency=<key>`.
  `DefaultEventStoreTransaction.source` combines every source call of a unit of work into the append condition.
- The save-condition rule, kept by the wording: it states a necessary condition ("only if") and that the store refuses
  the save otherwise. It names only events that the append condition covers (the course's seats and the student's
  courses), and it does not name every event of the course or the student. The time is after the read ("stored
  meanwhile"). It has no back-reference: no "that" or "the same" before "read", and no "matching".
- Word accounting, from the plan: the condition grew by 4 words over the clause it replaced. "its course and its
  student" became "its course and student" (−1), and "reads the events of both that it needs" became "reads the events
  it needs" (−3). The comma in "decides, and saves" was dropped because the p44 rules forbid the serial comma. The lead
  stayed at 340 words.
- The clause it replaced, at 68b6f6d: "the subscription reads the events of both that it needs, decides, and saves its
  new event only if the same read would now return no new event".
- Lines 7 to 11 of the first README commit (6a6838e) equal the `tld-lead` block, SHA-256
  `459cae010a64309da4209181d11360e14abcf707d4a4867d92b9f81779ad8419`. The block was never edited.

## Reader-test rounds

Every label ran `mise x -- bash "$H/run-round.sh" f r<k>` on the committed lead in the tree. Each made 12 calls in 50 to
64 s.

| Label | Text commit | Exit | Counted terms (prose) | Counted references | set_aside_badge_only | Clear | S / A / D | Pass | Pass computed | listed_without_missing_definition | Readers listing N |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| r1 | 6a6838e | 0 | none | none | none | 3 | 3 / 3 / 3 | true | true | axon framework 5, boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb), its save checks, save checks | 1 2 3 |
| r2 | 9c11332 | 1 | none | dcb.events describes the technique and lists libraries implementing it; sara pellegrini introduced the technique, named later, in her 2023 article series killing the aggregate | none | 3 | 3 / 3 / 3 | false | false | axon framework 5, boundary, dynamic consistency boundaries, dynamic consistency boundaries (dcb) | 1 3 |
| r3 | 9c11332 | 0 | none | none | none | 3 | 3 / 3 / 3 | true | true | boundary, dynamic consistency boundaries | 1 2 3 |

The definition judge dropped the name for every reader who listed it, in all three rounds, so the name was never
counted.

- r1 passed on the first wording, and independent read 1 followed. In r1 the readers asked about the save checks, and
  each judge answered false. Reader 1: "The text would need to say what the checks on save are, namely that the store
  verifies no event matching the boundary was stored since the command read. It only says this later in the
  subscription example, so a statement tying the term to that check at first use is missing." Reader 3: "The later
  sentence about saving only if no event about the course's seats or student's courses was stored meanwhile partly says
  this, so it is a matter of placement." Reader 1 also listed `REUSE status` and `OpenSSF Scorecard` (judge true),
  each by one reader only, so neither counted.
- r2 was the confirming round after the clean read 2, and it failed. No term was counted. Readers 1 and 2 each quoted
  two outside references, verbatim: "Sara Pellegrini introduced the technique, named later, in her 2023 article series
  "Killing the Aggregate"" and "[dcb.events](https://dcb.events/) describes the technique and lists libraries
  implementing it". Reader 3 quoted none. In r1 only reader 3 had quoted the same two, on the same paragraph 2, which
  9c11332 did not touch. The real-missing-definition check does not apply, because no term was counted. The failure was
  a counted outside reference, so the Round rules call for no text change: the next label reruns the same committed
  text. Paragraph 2 states in full what both links support: the series' argument, and the libraries list with Axon
  Framework 5 in it. Read 2 had cited both links.
- r3 reran 9c11332, which read 2 had checked, as the confirming round, and it passed. Only reader 1 quoted the two
  references, so neither was counted again and the stop rule did not trigger. Two items had judge true but one reader
  each, so they fail nothing: `Axon Framework 5` from reader 2 ("It would need to say in a sentence what Axon
  Framework 5 provides for this technique.") and "the set of events it reads and its save checks" from reader 3 ("how a
  command picks that set and what 'save checks' means ... Later the text does describe the refusal condition, so this
  is about how and where it is said.").
- No item was counted in two rounds. Labels used: r1 to r3 of r1 to r6. Reads used: 1 and 2 of 1 to 3.

## Independent reads

Each read was a fresh `opus` agent run through `mise x -- bash "$H/independent-read.sh" <k>`, with the tools Read, Grep,
Glob and WebFetch only, in safe mode. Every claim, with its verdict, evidence and fix, is in
`$H/indep/read-<k>.claims.md` and `$H/indep/read-<k>.json`.

Read 1, on 6a6838e (3 min 17 s): 18 claims. 14 were accurate, 2 misleading and 2 unverifiable. Both links were cited.
Not clean. The save condition was rated accurate.

- Misleading: "But the three-course limit lives in the student aggregate, which a subscription does not change, so a
  student who already holds two courses and subscribes to two more at once can end up with four until a saga notices
  and undoes one."
  - Evidence: in the linked series (chapter 9), a subscription records an event in each of the two aggregates. The real
    gap is that one Axon 4 command changes one aggregate, so the two halves are not saved together.
  - The read's fix, "But an Axon 4 command changes one aggregate, and the three-course limit lives in the student
    aggregate; if the subscription changes only the course, ...", drops the protected phrase "which a subscription does
    not change" (Task 1 verify 4, and the judges' With aggregates point). The Lead revision rules therefore exclude it.
  - Fix within the rules: narrow the claim to "which a subscription does not change in the same save". Pay for the
    words in the same sentence: "can end up with four" became "can hold four".
  - Source: the Axon Framework 4 reference through Context7 (`/axoniq/reference-guide`, Command Handlers > Aggregate
    Command Handlers): "To ensure Axon identifies the correct Aggregate instance for a Command Message, the property
    containing the Aggregate Identifier in the command object must be annotated with @TargetAggregateIdentifier". The
    fix narrows the claim and needs no new outside fact.
- Misleading: "The project enforces three rules this way, each tested with concurrent commands against a real event
  store: unique course names, course capacity and at most three courses per student."
  - Evidence: every command uses a DCB boundary, and other rules are enforced and race-tested too.
  - The read's fix, "enforces all its rules this way; three of them are each tested", would itself imply that only three
    rules are tested.
  - My check: all four command slices (createcourse, registerstudent, subscribe and unsubscribe) declare an
    `@EventCriteriaBuilder`. `DecisionCaptureIntegrationTest` ("concurrent creations of one name conflict, are retried
    and end with exactly one course") and `SubscribeRaceIntegrationTest` ("forty students race for ten seats ..." and
    "one student races for four courses and exactly three are subscribed ...") race the three named rules.
    `IdempotencyIntegrationTest` also races registrations and course IDs.
  - Fix: "The project enforces its rules this way and tests unique course names, course capacity and the three-course
    limit with concurrent commands against a real event store." That is 26 words for 29, and "three courses" stays in
    paragraph 1.
- Unverifiable, checked myself:
  - "named later": p44 quote rows kta-ch1 (`2023-04-11T11:14:00+02:00`) and naming-post ("May 15, 2023", "After some
    time needed to find the best name for the concept,"). Accurate.
  - "built to production standards": a self-description, explained in the same sentence by the checks CI runs.
- The fixes were committed as 9c11332 at 339 words. Before that commit, Task 1 verify 2, 3 and 4 passed.

Read 2, on 9c11332 (2 min 27 s): 14 claims. 13 were accurate, 1 unverifiable, none false and none misleading. Both links
were cited (`https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html` and
`https://dcb.events`). The checked text equals the lead in the tree. Clean.

- Both read-1 fixes were rated accurate.
  - The student aggregate: "AF4 commits only one aggregate's events per command under its version check, so nothing in
    the framework stops the fourth subscription."
  - The tested rules: `DecisionCaptureIntegrationTest`, and `SubscribeRaceIntegrationTest` on Axon Server, run in the
    CI integration-test job.
- The save condition was rated accurate: "The condition is actually somewhat wider: it also includes CourseCreated and
  StudentRegistered for the pair, and the idempotency-key criterion ... 'Only if' still holds as stated." Naming fewer
  events than the condition covers is what rule 2 of the plan allows.
- Unverifiable, checked myself: "built to production standards" is a self-description, explained by the CI checks
  that the read rated accurate (ci.yml lines 86 to 101, 152 to 155, 376 to 377, 520 to 541 and 560 to 571). The
  ADR-0012 sentence the read cited is about licensing the Axoniq components for a production deployment, not about
  the build standard.

Read 3 was not used.

## Final lead

README.md lines 7 to 11 at 9c11332, 339 words. They passed round r1 (as 6a6838e, before the read-1 fixes), the clean
independent read 2 and the confirming round r3 on this same text.

```markdown
Two students press Subscribe for a course's last free seat at the same moment: one must get it and the other a clear "course full", and no student may hold more than three courses. In the usual Axon Framework 4 design, the course and each student are separate aggregates. Both subscriptions change the course aggregate, so Axon runs them in turn or they collide on its version: the seat is safe. But the three-course limit lives in the student aggregate, which a subscription does not change in the same save, so a student who already holds two courses and subscribes to two more at once can hold four until a saga notices and undoes one.

This project replaces aggregates with a technique in which each command keeps its rules consistent over a boundary, the set of events it reads and its save checks, and chooses that boundary itself, so the boundary is dynamic: Dynamic Consistency Boundaries (DCB). Sara Pellegrini introduced the technique, named later, in her 2023 article series ["Killing the Aggregate"](https://sara.event-thinking.io/2023/04/kill-aggregate-chapter-1-I-am-here-to-kill-the-aggregate.html), which argues that each decision should guard only the events it depends on, not a whole aggregate. [dcb.events](https://dcb.events/) describes the technique and lists libraries implementing it, among them this project's framework, Axon Framework 5, the successor of Axon Framework 4. A subscription's boundary holds the events of its course and student, not one aggregate's, so one save guards both rules: the subscription reads the events it needs, decides and saves its new event only if no event about that course's seats or that student's courses was stored meanwhile. The event store refuses the save otherwise; this project runs the command again, up to a fixed number of times, so the second student finds the course full and both rules hold.

The project enforces its rules this way and tests unique course names, course capacity and the three-course limit with concurrent commands against a real event store. It is a reference implementation built to production standards: every change passes tests, formatting, static analysis and licence checks in CI.
```

The first reader's `with_dcb` retelling in r3: "Instead of aggregates, each command chooses its own boundary: the
events it reads and that its save checks. A subscription's boundary covers the events about its course and its student,
so one save guards both rules. The command reads the events it needs, decides, and saves its new event only if no event
about that course's seats or that student's courses was stored in the meantime. Otherwise the event store refuses the
save and the command is run again, up to a fixed number of times. The second student then finds the course full, and
both rules hold. The outcome differs because the check spans both the course and the student, not one aggregate."

## Environment

- `$H` = `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/261202-tld-reader-test`. `$HR`, `$HQ` and `$HP` were only
  read.
- `claude --version`: `2.1.333 (Claude Code)`. The print-mode probe (`sonnet`, safe mode, no tools) answered.
- Model `sonnet` for every reader, follow-up, definition-judge and judge call, as the committed script sets it. Model
  `opus` for independent reads 1 and 2.
- Worktree `agent-a01852eb4652cda60` on branch `worktree-agent-a01852eb4652cda60`. It was reset to the plan commit
  bbf96f4, whose parent is 019679c.
- Time span 2026-12-02T14:35:49Z to about 14:56Z (local 21:35 to 21:56):
  - ctl-n1 ended 21:37 and ctl-n2 21:38.
  - r1 ended 21:41 and read 1 21:44.
  - 9c11332 was committed at about 21:47, and read 2 ended 21:50.
  - r2 ended 21:51 and r3 21:53.

## Gates

Each verify command was extracted from the plan verbatim into the session scratchpad subdirectory `tld-verify` and run
with `bash` from the checkout root.

- Task 1 verify 1: pass, after r1 and again on the final tree. The harness was built from its block on the committed
  script, and both controls ran. The first README commit (6a6838e) carries exactly the `tld-lead` block. r1 read that
  commit's lead and ended 0, after the controls.
- Task 1 verify 2 (the jsj README gate, verbatim): pass on 6a6838e before its commit (340 words), on 9c11332 before its
  commit (339 words) and on the final tree. It covers the head and Quick start checksums, the paragraphs, the words,
  every required string, the guards and the vocabulary (76 lines), plus Vale, typos, editorconfig-checker, `reuse lint`
  and `checkToolingInventory checkUpstreamRecords spotlessCheck` (BUILD SUCCESSFUL).
- Task 1 verify 3 (the p44 content gate, verbatim): pass on the same three trees.
- Task 1 verify 4 (protected phrases, back-reference count 0): pass on the same three trees.
- Task 2 verify 1: pass, in its `passed` branch:
  - both controls failed with the name counted;
  - three labels ran, the last (r3) passed and read the lead in the tree, and an earlier round (r1) passed;
  - no item was counted in two rounds;
  - the last read (read 2) was clean, on the lead in the tree, and cited every link;
  - r3 ran after it.
- Task 3 verify 1 (scope): pass. Outside `.planning`, only README.md changed since 019679c, and nothing outside
  `.planning` is uncommitted. `scripts`, `docs`, `backend`, `build-logic` and `tooling` are unchanged, and the reader
  test equals the harness copy.
- Task 3 verify 2: pass. It checks the five open items, the qiy and ryw sections, every section of this SUMMARY, the
  outcome against `outcome.txt`, the "left uncommitted" statement and typos over the eight SUMMARYs.
- verify-touched-modules: nothing under `backend/`, `build-logic/`, `docs/` or `tooling/` changed, as Task 3 verify 1
  proves. So no module check, architecture suite, coverage rule or Qodana run applies. The README checks of section 2
  ran inside Task 1 verify 2: `spotlessCheck`, the root tasks `checkToolingInventory` and `checkUpstreamRecords`, and
  `editorconfig-checker`. The lefthook pre-commit hook (format, gitleaks, reuse, typos and Vale) passed on both
  commits.
- No harness process is left running. The one Gradle daemon present (PID 60231) was started at 10:54 local, before this
  task, so it was left alone.

## Limitations

- The reader task still calls the text "one subsection of an architecture decision record" and names the
  abbreviation. The title "Axon 5 DCB Courses" uses the abbreviation before any explanation. The prose verdict sets
  badge alt texts aside.
- Three readers per run, and one run per control.
- The definition judge decides what the reader asks for from the reader's own words, not whether the text defines the
  term.
- Outside references are sample-sensitive. The two quoted in r2 were quoted by one reader in r1, two in r2 and one in
  r3, on an unchanged paragraph 2. The pass rests on r3. A rerun could count them again, and the rules give no text
  change for that case.
- The executor that applied the read-1 fixes also checked them. Read 2, a fresh agent, confirmed both as accurate.
- Outside pages can change after their fetch time. The p44 quotes hold for the saved copies in `$HP/sources`, and the
  Axon Framework 4 fact comes from the reference through Context7.

## Open items closed

The README item is resolved. Each `## Open item for the author` section of the p44, kmv, jsj, idv and eq0 SUMMARYs now
carries a sentence before `The original text of this item follows.`. The sentence names this task and the orchestrator
decision it implemented: bd4bfc1's corrected claims kept, the save condition reworded from the code with no
back-reference, the committed reader test unchanged, and N1 and N2 run once. It gives the outcome as resolved at README
9c11332. The qiy SUMMARY's `## Open items closed` has a new paragraph with the same content after its 261202-ryw
paragraph. The ryw SUMMARY's `## Follow-ups for the orchestrator` has a new paragraph at its end that answers its
README decision item with the third option.

## Follow-ups for the orchestrator

- None blocking. One note for the author: the two outside references counted in r2 ("Sara Pellegrini introduced the
  technique, named later, ..." and "dcb.events describes the technique ...") are a sampled reader reaction to a
  paragraph that states its facts in full. If a later run counts them again, the rules leave no text change for that
  case. Any rewording to avoid them would be a new decision.

## Commits

- 6a6838e `docs(quick-261202-tld): name the events the README save condition checks by what they are about`
- 9c11332 `docs(quick-261202-tld): fix the README lead claims independent read 1 found misleading`

The eight SUMMARY files are left uncommitted for the quick-task orchestrator's docs commit: this one and the ryw, qiy,
p44, kmv, jsj, idv and eq0 SUMMARYs.

## Deviations from Plan

- Plan commit ledger: the worktree sandbox refused a write under `.git/worktrees/`, so the plan-head ledger is
  `$H/plan-head-before.txt` (bbf96f4). The `commits: 2` in the front matter is `git rev-list --count bbf96f4..HEAD`.
- Read 1 outlasted the tool's 180 s foreground window, and the tool moved it to the background and reported its end.
  Read 2 was started in the background with a bounded wait on its log's exit line (verify-touched-modules section 4).
  No process was left running.
- Read-1 fix of the student-aggregate sentence: the read's own suggested wording was not used, because it drops a
  protected phrase. The claim was narrowed within the Lead revision rules instead, and read 2 rated it accurate.

Otherwise the plan was executed as written.

## Self-Check: PASSED

- Commits 6a6838e and 9c11332 are on HEAD. README.md, `$H/outcome.txt` and `$H/notes.md` exist.
