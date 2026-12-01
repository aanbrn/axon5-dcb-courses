---
phase: 03-command-walking-skeleton
plan: 31
subsystem: docs
tags: [adr, documentation, dcb, reader-test, gap-closure]

requires:
  - phase: 03-command-walking-skeleton
    provides: plan 03-30 reader-test.sh and shape-check.sh, and the ADR-0022 tracer rewrite
provides:
  - the scenario-led rule for every later ADR in docs/templates/adr.md and the ROADMAP DOC-03 row
  - ADR-0021 and ADR-0024 with a scenario-led Coming from aggregates subsection at the start of the Context
affects: [03-32, phase-13-docs, later ADR plans]

actuals:
  tokens: 3500
  tasks: 3
  commits: 3
plan_head_before: f9b7692a355dc1a317376f03c64fa70991324d58
plan_head_after: bc2e8754fc6e7f48830f4b8bd80f1c1d8d69bebc

tech-stack:
  added: []
  patterns:
    - "ADR subsection told as a scenario (moment, aggregate design, visible failure, DCB answer) and gated by a fresh-agent reader test with a majority rule"

key-files:
  created: []
  modified:
    - docs/templates/adr.md
    - .planning/ROADMAP.md
    - docs/adr/0021-idempotency-keys-inside-the-decision.md
    - docs/adr/0024-bounded-conflict-retry-and-typed-overload.md

key-decisions:
  - "Both ADRs passed the reader test in the first round; no text was revised after a failed round."

patterns-established:
  - "Template and DOC-03 row name scripts/adr/shape-check.sh and scripts/adr/reader-test.sh as the gate and name no plan of this phase"

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "ADR template and ROADMAP DOC-03 row carry the reader, room, placement, shape, inverted case, boundary with DOC-07 and DOC-08 and the two-script gate"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "bash /tmp/ac31-task1.sh (20 acceptance criteria of Task 1, all as wanted) plus spotlessCheck, editorconfig-checker, vale and typos"
        status: pass
    human_judgment: false
  - id: D2
    description: "ADR-0021 Coming from aggregates tells the resent subscription for a reader who knows aggregates and not DCB"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "scripts/adr/shape-check.sh docs/adr/0021-idempotency-keys-inside-the-decision.md 2fa353d; scripts/adr/reader-test.sh (PASS, majority of 3 runs)"
        status: pass
    human_judgment: true
    rationale: "The author re-reads the subsection at UAT test 116; the reader test is evidence for that reading, not a replacement"
  - id: D3
    description: "ADR-0024 Coming from aggregates tells the race for the last ten seats for a reader who knows aggregates and not DCB"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "scripts/adr/shape-check.sh docs/adr/0024-bounded-conflict-retry-and-typed-overload.md 2fa353d; scripts/adr/reader-test.sh (PASS, majority of 3 runs)"
        status: pass
    human_judgment: true
    rationale: "The author re-reads the subsection at UAT test 116; the reader test is evidence for that reading, not a replacement"

duration: 20min
completed: 2026-12-01
status: complete
---

# Phase 3 Plan 31: Scenario-led ADR rule, ADR-0021 and ADR-0024 Summary

**The ADR template and the ROADMAP DOC-03 row now carry the scenario-led Coming from aggregates rule with the two-script reader-test gate, and ADR-0021 (a resent subscription) and ADR-0024 (forty students for ten seats) are rewritten in the shape that passed on ADR-0022, each passing the fresh-agent reader test in its first round.**

## Performance

- **Duration:** about 20 min
- **Completed:** 2026-12-01
- **Tasks:** 3
- **Files modified:** 4

## Accomplishments

- `docs/templates/adr.md`: the comment block gives the reader, the room (two to four short paragraphs), the placement
  (first part of the Context, followed by `### In this project`), the shape, the inverted case (a cost that DCB adds),
  the boundary with DOC-07 and DOC-08 and the gate (`scripts/adr/shape-check.sh`, `scripts/adr/reader-test.sh`, majority
  of three runs); the body opens the Context with the subsection placeholder followed by `### In this project`. The old
  sentence cap and the old "comparison per scenario" sentence are gone.
- ROADMAP DOC-03 row: same rule on one line, reader test as the gate, no plan of this phase named, first sentence and
  upstream-record sentence kept. This is the only change to `.planning/ROADMAP.md`.
- ADR-0021 and ADR-0024: new `### Coming from aggregates` of three and four paragraphs at the start of the Context, the
  original Context unchanged under `### In this project`, one dated note each in More Information. The shape check
  against 2fa353d passes for ADR-0021, ADR-0022 and ADR-0024.
- `scripts/adr/reader-test.sh` and `scripts/adr/shape-check.sh` equal the blocks of plan 03-30 byte for byte.

## Task Commits

1. **Task 1: template guidance and DOC-03 clause** - `6024478` (docs)
2. **Task 2: ADR-0021 in the proven shape** - `687fde9` (docs)
3. **Task 3: ADR-0024 in the proven shape** - `bc2e875` (docs)

## Reader test

One round per ADR; both passed on the first text, so neither ADR was revised after a verdict. Output directories live
under `$TMPDIR` and are kept until cleaned.

| ADR | Rounds | Directory of the passing round |
|-----|--------|--------------------------------|
| 0021 | 1 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.fxQIuWrNsI` |
| 0024 | 1 | `/var/folders/rd/nw7pt03523dc_z_pzq1_rdjw0000gn/T/tmp.Skl8OdhcJp` |

Compact verdicts (passing round of record):

- ADR-0021: `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`
- ADR-0024: `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":["facts"],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`

Judges' missed points: ADR-0021 `[[],[],[]]`, ADR-0024 `[[],[],[]]`.

Reported by one reader only (for the author's re-reading at UAT test 116):

- ADR-0021: none.
- ADR-0024: "facts" (the subsection says "the facts that its decision depends on: the seats taken in this course and the
  courses this student already holds", and "wrote a fact that the other read"). Plan 03-30 recorded the same word as
  background vocabulary of the reader definition, and it passed there without a report.

First reader's retelling, ADR-0021:

- scenario: Alice subscribes to the course Event Modeling through a web form. The client sends one command with an
  idempotency key (a unique number made up for this one intention). The network times out with no answer, so the client
  resends the same command with the same key. The server must return the original success the second time, create no
  second subscription, and give no confusing error.
- with_aggregates: The command touches two aggregates, the course (seats) and the student (course limit), each with its
  own stream. Neither is a natural place to remember the key, so teams keep used keys in a deduplication table beside
  the event store. One command then makes two separate writes, key to the table and event to the store, with no
  transaction over both. If the service crashes between them there are two bad outcomes: key first gives a success for
  a subscription never stored; event first makes the repeat run again, so the aggregate says Alice is already
  subscribed and the client gets an "already subscribed" error instead of the original success.
- with_dcb: The key is stored on the subscription event itself as a label (a short name and value attached to an event,
  used to find events later), next to the course and student labels. The command reads the earlier events of that
  course and student to count seats, and in the same read looks for events carrying the key. It writes its new event
  only if nothing the read covered has changed, and the store checks this when writing and refuses otherwise. The key
  check and the write are one step, so a crash or two simultaneous requests cannot split them. The repeat finds the
  first event under its key, returns the original success and appends nothing.

First reader's retelling, ADR-0024:

- scenario: Forty students click Subscribe on the same course simultaneously while only ten seats remain. Exactly ten
  subscriptions must result, and the thirty losers must each get a clear answer rather than a raw event-store error. A
  second rule also applies: a student may hold at most three courses.
- with_aggregates: The course is one aggregate with one stream. All forty commands load the same state and try to
  append after the same version. The store accepts one and rejects 39, which are retried, so the seat count stays
  correct. The cost is that the whole course is one locking unit: unrelated changes such as fixing its title collide
  too. The three-courses-per-student rule is weaker: it lives in the student aggregate, but a subscription writes to
  the course stream, so two simultaneous subscriptions by one student do not collide. The student can exceed the limit,
  and teams add a saga that checks afterwards and undoes the extra subscription.
- with_dcb: A command is refused only if something it actually read has changed. Each subscription reads the facts its
  decision depends on: the seats taken in this course and the courses this student already holds. Two commands collide
  only if one wrote a fact the other read, so the forty students on one course collide, and two subscriptions by one
  student collide, while a subscription by another student to another course waits for nobody. A losing command
  re-reads the facts and decides again, so the first ten get seats and the rest see the course full. Retries use a
  short random wait that grows with the attempt number, with a fixed maximum number of attempts, after which the caller
  gets a clear "too busy, try again" answer.

DCB terms that remain in the subsections, with the words that explain them where they appear:

- ADR-0021: "label" stands for a DCB tag and is defined where it first appears ("a short name and value attached to an
  event, by which events can be found later"); the append condition is told as "writes its own new event only if nothing
  that the read covered has changed in the meantime, and the store checks that at the moment of writing"; "idempotency
  key" is defined in its first sentence ("a unique number that it makes up for this one intention, so that the server can
  recognise a resend"). No tag, criteria, consistency marker, append condition, sourcing or consistency boundary appears
  as a term.
- ADR-0024: "facts" is the only DCB-flavoured word, explained in place (the seats taken in this course and the courses
  this student already holds); the append condition is told as "a command is refused only when something it actually
  read has changed". No DCB term of the reader definition appears.

## Verification

All commands ran from the worktree root through `mise x --`, on the content of the commits named.

- `scripts/adr/shape-check.sh <ADR> 2fa353d` for ADR-0021, ADR-0022 and ADR-0024: `shape: PASS` each, on `bc2e875`.
- `scripts/adr/reader-test.sh` for ADR-0021 (on `687fde9`) and ADR-0024 (on `bc2e875`): `PASS (majority of 3 runs)`.
- `./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest --console=plain --rerun-tasks`:
  BUILD SUCCESSFUL, on `bc2e875`.
- `editorconfig-checker`: exit 0; `vale --no-global --config .vale.ini docs/adr/ docs/templates/adr.md`: 0 errors, 0
  warnings, 0 suggestions in 27 files; `typos --isolated --config _typos.toml --force-exclude docs/adr/
  docs/templates/adr.md`: exit 0; all on `bc2e875`.
- The 20 acceptance criteria of Task 1 all came out as wanted on `6024478`; the exactly-one `G-03-116` note per ADR
  holds, and both scripts equal the plan 03-30 blocks (`cmp`).
- `git diff --stat 2fa353d -- docs/ scripts/` lists exactly ADR-0021, 0022, 0024, `docs/templates/adr.md` and the four
  files under `scripts/adr/`.
- Qodana: not required, because no Kotlin or Gradle file changed.

## Decisions Made

None beyond the plan. The subsections are the executor's own words from the points and the cited sources; no draft text
was dictated.

## Deviations from Plan

None - plan executed exactly as written. One note of procedure: the first draft of the ADR-0024 subsection had five
paragraphs, and the last two were merged into one before the shape check ran, so the shape check never reported it.

## Issues Encountered

None. Compound git commands in a single Bash call were refused by the worktree sandbox, so the helper scripts for the
acceptance criteria and the reader-test extracts were kept under `/tmp` and run as plain commands.

## Known Stubs

None.

## Threat Flags

None. The changes add no network endpoint, auth path or schema; the reader test script was unchanged (T-03-62).

## Next Phase Readiness

Plan 03-32 can rewrite ADR-0020, 0023 and 0026 against the template and the DOC-03 row as they stand now, including the
inverted case for ADR-0020.

## Self-Check: PASSED

- Files modified exist: `docs/templates/adr.md`, `.planning/ROADMAP.md`, ADR-0021 and ADR-0024 (checked by the commits).
- Commits `6024478`, `687fde9` and `bc2e875` are on the branch (`git rev-list --count f9b7692..HEAD` printed 3).
