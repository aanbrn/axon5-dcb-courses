---
phase: 03-command-walking-skeleton
plan: 30
subsystem: docs
tags: [adr, doc-03, reader-test, shell-scripts, gap-closure]
requires:
  - phase: 03-command-walking-skeleton
    provides: plan 03-26 subsection Coming from aggregates (the text this plan rewrites)
provides:
  - "scripts/adr/reader-test.sh: standing fresh-agent reader test of the DOC-03 rule (three runs, majority verdict)"
  - "scripts/adr/shape-check.sh: standing shape check of the Coming from aggregates subsection"
  - "scripts/adr/test-reader-test.sh and scripts/adr/test-shape-check.sh: their tests (51 and 58 cases), run by the CI lint job"
  - "ADR-0022 with a scenario-led Coming from aggregates subsection at the start of its Context"
affects: [03-31, 03-32, later ADR plans, DOC-07, DOC-08]
status: complete
commits: 3
plan_head_before: 3a61b632696b4793989b4fcbe70625a7af9f7f8c
plan_head_after: 284f93bf62cc67d2d405aa3453be0915eb63080d
actuals:
  tokens: 14000
  tasks: 1
  commits: 3
tech-stack:
  added: []
  patterns:
    - "Fresh print-mode agent reader and judge, majority of three runs, verdict computed by a fixed jq program"
key-files:
  created:
    - scripts/adr/reader-test.sh
    - scripts/adr/shape-check.sh
    - scripts/adr/test-reader-test.sh
    - scripts/adr/test-shape-check.sh
  modified:
    - docs/adr/0022-valid-by-construction-command-values.md
key-decisions:
  - "A failing reader test is fixed in the ADR text, never in a prompt, point, script or test (the four scripts are byte-identical to the plan blocks)"
requirements-completed: [DOC-03]
---

# Phase 3 Plan 30: Standing DOC-03 gate and ADR-0022 rewrite Summary

The DOC-03 gate (reader test plus shape check, each with a test script) is committed under `scripts/adr/`, and ADR-0022
now opens its Context with a four-paragraph scenario of two administrators creating one course name at the same
moment, which passes the fresh-agent reader test by the majority rule of three runs.

## Accomplishments

- Created the four scripts byte for byte from the plan blocks, all committed as mode 100755; both tests pass before
  the commit that added them (`51 passed, 0 failed`, `58 passed, 0 failed`) and are picked up by the CI step that runs
  every tracked `scripts/*/test-*.sh`.
- Rewrote the subsection Coming from aggregates of ADR-0022 as a story: the race of two administrators, how an
  aggregate design models it and what visibly goes wrong (two courses with one name; the name table, the registry
  aggregate and the reservation saga with their visible costs), what the DCB design does (read the earlier
  course-created facts for the name, write with a condition, the store refuses the second write), and why the single
  canonical form of the name cannot change later. Moved it to the start of the Context and put the rest of the Context,
  unchanged, under `### In this project`.
- Appended one dated More Information note naming plan 03-30 and G-03-116; no decision changed (shape check against
  `2fa353d` passes).

## Task Commits

1. Task 1 (tracer), the gate scripts: `014e934` feat(03-30)
2. Task 1, ADR-0022 subsection and note: `3edecbd` docs(03-30)
3. Task 1, revision after a failed reader round: `284f93b` fix(03-30)

## Reader test

ADR-0022, four runs of `reader-test.sh` (output directories under `$TMPDIR`, kept until cleaned):

| Round | Text | Directory | Result |
|-------|------|-----------|--------|
| 1 | first text (commit `3edecbd`, before commit) | `tmp.yFxp3WeH3P` | PASS |
| 2 | same text as committed in `3edecbd` | `tmp.QLSwC0ClcL` | FAIL: 4 terms counted by two or more readers ("a matching fact", "the facts that matter to it", "what it looked at", "the store refuses the write if a matching fact was added since"); 3 of 3 readers clear, 3 of 3 judges found every heading conveyed |
| 3 | revised text (`284f93b`) | `tmp.4Swjs7jKAz` | PASS |
| 4 | revised text as committed (`284f93b`), the full verify command | `tmp.5MaVtnQLwV` | PASS |

The same text passed once and failed once, which is the run-to-run variance the majority rule is meant to absorb;
round 2 was a real failure by that rule (two or three readers agreed), so the DCB paragraph was rewritten in plain
words (the decision reads the earlier course-created facts for the name and writes with a stated condition).

Compact verdicts:

- Round 1: `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":["a matching fact","canonical form","tells the store what it looked at","the facts that matter to it"],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`
- Round 2: `{"pass":false,"unexplained_terms":["a matching fact","the facts that matter to it","the store refuses the write if a matching fact was added since","what it looked at"],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`
- Round 3: `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":["canonical form","carries this name","course created fact"],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`
- Round 4 (the passing round of record): `{"pass":true,"unexplained_terms":[],"outside_references":[],"reported_by_one_reader_only":[],"clear_runs":3,"scenario_conveyed_runs":3,"with_aggregates_conveyed_runs":3,"with_dcb_conveyed_runs":3}`

Reported by one reader only (for the author's re-reading at UAT test 116), passing round of record (round 4): none.
Earlier passes of the same text listed "canonical form", "carries this name", "course created fact" (round 3) and
"canonical form", "a matching fact" and two more phrases of the earlier wording (round 1) for one reader each, so
"canonical form" is the phrase most worth the author's own reading.

First reader's retelling in round 4:

- scenario: Two administrators fill in the course creation form at the same moment, one typing "Event Modeling" and
  the other "event modeling" (double space, lowercase e). A person would see these as the same name, and the system
  must never have two courses with the same name. Both press Create at nearly the same instant.
- with_aggregates: Each course is its own aggregate with its own stream, and a create command loads only the aggregate
  it creates. Each create starts a brand-new course, so nothing collides and both commands succeed. The catalogue then
  shows two courses with the same name. Teams patch this in three ways, each with a cost: (1) a table of names filled
  by an event handler after creation, which leaves a short window where a second course slips through; (2) one
  registry aggregate holding all names, which makes all course creations queue behind each other whatever the name;
  (3) a reservation saga that reserves the name, creates the course and releases the name if creation fails, which
  adds extra steps and states to design, test and repair.
- with_dcb: The create decision first reads the event store for every earlier "course created" fact carrying this
  name. If one exists, it rejects the command. If none exists, it writes the new "course created" fact with a
  condition: only write if no other course has been created under this name since the read. The store checks the
  condition at write time and refuses the write if it fails. So the first administrator gets the course, the second
  write is refused and that administrator is told the name is taken. [...] "Same name" is decided by a canonical form
  (trim, collapse spaces, lowercase, normalise look-alike characters such as full-width letters), and the store
  compares this value exactly. The value is stored with every course, so the normalisation rule can never change,
  otherwise old courses would get different values and duplicates would slip in unnoticed.

Judges' missed points in round 4: none (`[[],[],[]]`).

DCB terms that remain in the subsection, with the words that explain them where they appear:

- "event store" and "fact": background words of the reader definition; "course created" fact is named as the thing
  the decision reads and writes.
- The consistency check (what DCB calls an append condition) appears only as "a condition attached: write this only if
  no other course has been created under this name since the read", with the store checking it at the moment of
  writing; no DCB term (tag, criteria, consistency marker, append condition, sourcing, consistency boundary) is used.
- "canonical form" is explained in the same sentence (surrounding spaces removed, runs of spaces reduced to one, lower
  case, look-alike characters such as full-width letters made plain).

## Verification

All on the plan's last code commit `284f93b` (docs-only plan: no Kotlin or Gradle file changed, so Qodana is not
required, `.claude/skills/verify-touched-modules/SKILL.md` section 3):

- `mise x -- bash scripts/adr/test-reader-test.sh`: last line `51 passed, 0 failed`.
- `mise x -- bash scripts/adr/test-shape-check.sh`: last line `58 passed, 0 failed`.
- `scripts/adr/shape-check.sh docs/adr/0022-valid-by-construction-command-values.md 2fa353d`: `shape: PASS`.
- `mise x -- scripts/adr/reader-test.sh docs/adr/0022-valid-by-construction-command-values.md .planning/phases/03-command-walking-skeleton/03-30-PLAN.md <dir>`: `ADR-0022 reader test: PASS (majority of 3 runs)`.
- `mise x -- shellcheck scripts/adr/*.sh` (the four files): exit 0.
- `mise x -- ./gradlew checkAdrs spotlessCheck :tooling:architecture:architectureTest --console=plain`: BUILD SUCCESSFUL.
- `mise x -- editorconfig-checker`: exit 0.
- `mise x -- vale --no-global --config .vale.ini docs/adr/0022-valid-by-construction-command-values.md`: 0 errors, 0 warnings, 0 suggestions.
- `mise x -- typos --isolated --config _typos.toml --force-exclude docs/adr/0022-valid-by-construction-command-values.md scripts/adr/`: exit 0.
- Block equality: each of the four scripts is `cmp`-identical to its block in the plan; `git ls-files -s scripts/adr`
  shows mode 100755 for all four; `grep -c G-03-116` on ADR-0022 prints 1; `git diff --stat 2fa353d -- docs/ scripts/`
  lists exactly the five files of the plan.

## Deviations from Plan

None - plan executed exactly as written. One reader-test round failed and the ADR text (not a script) was revised, as
the plan prescribes; the cap of three failed rounds was not reached.

## Known Stubs

None.

## Threat Flags

None. The scripts run agents with no tools, in safe mode, from the output directory (T-03-53) and sit outside the
governed paths as the plan states.

## Self-Check: PASSED

- FOUND: scripts/adr/reader-test.sh, scripts/adr/shape-check.sh, scripts/adr/test-reader-test.sh, scripts/adr/test-shape-check.sh
- FOUND: docs/adr/0022-valid-by-construction-command-values.md
- FOUND commits: 014e934, 3edecbd, 284f93b
