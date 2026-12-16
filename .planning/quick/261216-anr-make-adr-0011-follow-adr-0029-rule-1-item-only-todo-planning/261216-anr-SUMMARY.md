---
phase: quick-261216-anr
plan: 01
subsystem: docs
tags: [adr, adr-0029, doctor, compose, decision-records]
requires: []
provides:
  - "ADR-0034: the environment-check (`doctor`) decision, split out of ADR-0011 in its current form"
  - "ADR-0011 reduced to the local runtime decision"
  - "Outcome note on the pending todo: only the docs/tooling.md item remains, citing ADR-0034"
affects: [docs/tooling.md, scripts/doctor.sh, docs/adr/0009-repository-layout-and-project-naming.md]
actuals:
  tokens: 5200
  tasks: 3
  commits: 3
plan_head_before: 4cfa74a83a0752f078d637a60b10ce1e176dfaab
plan_head_after: a50872f354204b7926debff1a4019c92e5370bbd
tech-stack:
  added: []
  patterns: ["one decision per ADR; the split records cite each other's ID only as the reason, with no link"]
key-files:
  created:
    - docs/adr/0034-doctor-diagnoses-the-environment.md
  modified:
    - docs/adr/0011-local-runtime-and-doctor.md
    - .planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md
key-decisions:
  - "ADR-0011 keeps its file name and number; only its title states the narrower purpose."
  - "ADR-0034 is `accepted`: the decision was accepted in Phase 2 and the split changes none."
  - "The check lists of the Entry point and `--ci` bullets move as they stand; docs/tooling.md owns the living inventory."
  - "Spike 004 and UP-0013 stay in ADR-0011 (runtime facts); UP-0011, UP-0012 and ADR-0008 move to ADR-0034."
requirements-completed: []
duration: 40min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-anr Plan 01: Make ADR-0011 follow ADR-0029, Rule 1 item Summary

**ADR-0011 now answers only how the local runtime is composed; the `doctor` decision, with its state-file rule folded in as a plain rule, lives in the new ADR-0034, and each names the other only as the reason of the split.**

## Performance

- **Duration:** about 40 min
- **Tasks:** 3
- **Files modified:** 3 (one created, two modified; the SUMMARY is uncommitted by design)

## Accomplishments

- ADR-0034 (`docs/adr/0034-doctor-diagnoses-the-environment.md`) holds the whole environment-check decision: the context, the
  driver, three options, the chosen option, the five rules (Entry point, One implementation per check, Diagnose only,
  Another tool's state file, `--ci` mode), consequences, confirmation, pros and cons, and More Information (origin,
  reason of the state-file rule, decisions, upstream records). The dated lead and the closing sentence of the amendment of
  2026-12-15 are the only words that were dropped.
- ADR-0011 holds the runtime only: no line before More Information mentions `doctor`; every runtime bullet, the
  consequences, the open Platform token concern, both spikes and the loopback threat-model sentence are unchanged.
- The todo stays in `pending/` with an Outcome note naming ADR-0034 and the two behaviours of the doctor section of
  `docs/tooling.md` that no ADR records.

## Task Commits

1. **Task 1 (tracer): move the diagnose-only rule into ADR-0034** - `74c8263d` (docs)
2. **Task 2: split the rest of the doctor decision out of ADR-0011** - `6b51aa4b` (docs)
3. **Task 3: note the remaining tooling item of the todo** - `a50872f3` (docs)

Starting commit of Task 1: `4cfa74a83a0752f078d637a60b10ce1e176dfaab` (the plan commit; the batch base 39501581 is its
parent). The orchestrator commits this SUMMARY and the PLAN.

## Files Created/Modified

- `docs/adr/0034-doctor-diagnoses-the-environment.md` - the doctor decision in its current form.
- `docs/adr/0011-local-runtime-and-doctor.md` - the local runtime decision only; new title, date 2026-12-16, update note.
- `.planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md` - front matter files and the Outcome note.

## Decisions Made

- File name of ADR-0011 kept: planning records cite the path and the number is the identity; the title states the purpose.
- ADR-0034 status `accepted`, decision-makers as ADR-0011, no aggregate-comparison subsection.
- Check lists of Entry point and `--ci` moved as they stand (no copy of the `docs/tooling.md` inventory into the record).
- Spike 004 and UP-0013 stay in ADR-0011; UP-0011, UP-0012 and ADR-0008 go with the checks to ADR-0034.
- The chosen-option sentences were reasoned from the moved text: ADR-0034 names the three chosen options and the
  "runs when Java or mise is missing" reason; ADR-0011 names the compose project and the self-creating DCB context.

## Citations of ADR-0011

Command: `git grep -n -e 'ADR-0011' -e '0011-local-runtime'` outside the two ADRs, the todo and this item's own files.
No script, Kotlin source, build script, workflow or skill cites ADR-0011. `docs/tooling.md` restates the moved doctor
rules without citing any ADR (the remaining item of the todo). No file in this table was edited.

| File and line | What it cites | Verdict |
| ------------- | ------------- | ------- |
| `.planning/codebase/STACK.md:224` | "`scripts/doctor.sh` plus `./gradlew doctor` ... diagnose the environment (ADR-0011)" | (a) moved rule, repoint to ADR-0034; owner: `/gsd-map-codebase` regenerates STACK.md, covered by the codebase-map todo |
| `docs/adr/0009-repository-layout-and-project-naming.md:109` | the `:doctor` project path "appears in ... ADR-0011" | (a) moved fact, now in ADR-0034 (Entry point bullet); owner: a record, changed only by an amendment that the author decides |
| `docs/adr/0009-repository-layout-and-project-naming.md:189` | the same fact, amendment of 2026-12-05 | (a) same as line 109 |
| `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md:49` | "restate the doctor rules of ADR-0011:70-83" | (a) moved rule, repoint to ADR-0034; owner: that todo (and the remaining item of the ADR-0011 todo) |
| `.planning/todos/pending/2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md:24` | `references/axon-server-runtime.md` lines 45-59 restate what ADR-0005 and ADR-0011 own | (b) runtime citation that stays; those rules are still in ADR-0011 |
| `.planning/STATE.md:161` | the title of this todo, "Make ADR-0011 follow ADR-0029" | (b) no rule, only the todo's title |
| `.planning/phases/` (2 files, 10 lines), `.planning/quick/` (13 files, 43 lines), `.planning/quick-batches/` (2 files, 2 lines), `.planning/todos/completed/` (2 files, 3 lines) | planning records of earlier work | (c) left as they are; a record cites the reason of its date (ADR-0029 rule 4) |

## ADR-0029 review question

| Question | ADR-0011 | ADR-0034 |
| -------- | -------- | -------- |
| 1. Purpose stated in one sentence, one reason to change? | yes (how the local runtime is composed) | yes (how the environment is checked) |
| 2. Every rule written only here, copied from no owner and by no other artifact? | no (pre-existing): `references/axon-server-runtime.md` of the spike-findings skill restates the init-container, hostname and healthcheck rules; owner of the fix: the todo `2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md` | no (pre-existing): `docs/tooling.md` section Environment check (doctor) restates the doctor rules without citing an ADR; owners: the remaining item of the ADR-0011 todo and line 49 of the docs/tooling.md todo |
| 3. Every link points to the owner of something used, none back, none a bare mention? | yes (one link, to UP-0013, a citation out of a record; ADR-0034 is a plain ID, no link) | yes (links to UP-0011 and UP-0012 are citations out of a record; ADR-0011 is a plain ID, no link) |

No "no" was caused by this item, so none needed a fix. Both "no" answers are findings that predate it and are left unfixed
by design.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None. One planning fact differed in a harmless way: HEAD was `4cfa74a8` (the plan commit), not 39501581, so the plan file
was in the worktree.

## Notes for the orchestrator

- `checkAdrs` in this worktree reports exactly the gaps ADR-0030 to ADR-0033 of the sibling items and nothing else. The
  merged batch must run `mise x -- ./gradlew checkAdrs --console=plain` and find an empty
  `build/reports/governance/adrs.txt`.
- ADR-0009 lines 109 and 189 now point at ADR-0011 for a fact that ADR-0034 holds. It is a record; an amendment is the
  author's decision.
- The remaining item of the todo (the `docs/tooling.md` copy) stays pending and must cite ADR-0034.

## Known Stubs

None.

## Threat Flags

None. No file touched introduces network, auth or schema surface; no governed path changed.

## Verification

Commit column: the commit the command ran on.

| Command | Result | Commit |
| ------- | ------ | ------ |
| Task 1 automated gate (content greps, Prettier `--check` at the catalog version on both ADRs, `scripts/lint.sh vale typos link-cycles latin-script`, `checkAdrs` report) | content OK; Prettier clean; 4 of 4 lint steps passed; report held only the gaps ADR-0030 to ADR-0033 | `74c8263d` |
| Task 2 automated gate (title, dates, doctor-free ADR-0011, plain-ID-only citations with no link, runtime and moved-rule phrase lists, Prettier, the four lint steps, `checkAdrs` report) | content OK; Prettier clean; 4 of 4 lint steps passed; report held only the gaps ADR-0030 to ADR-0033 | `6b51aa4b` |
| `mise x -- npx --yes prettier@<catalog version> --check .planning/todos/pending/2026-12-14-make-adr-0011-follow-adr-0029.md` | all matched files use Prettier code style | `a50872f3` |
| `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | `a50872f3` |
| `mise x -- ./gradlew checkAdrs --console=plain` | fails only on the report lines `docs/adr: ADR-0030 is missing ...` to ADR-0033 (sibling items of batch 261216-ann); no other line | `6b51aa4b` |
| `mise x -- scripts/lint.sh` | 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial (shell-tests: 70 passed, 0 failed) | `a50872f3` |
| `git diff --quiet 4cfa74a8 HEAD -- docs/tooling.md scripts/doctor.sh tooling/doctor` | no change in these paths | `a50872f3` |

No Kotlin or Gradle file changed, so Qodana did not run.

## Self-Check: PASSED

- `docs/adr/0034-doctor-diagnoses-the-environment.md` exists.
- Commits `74c8263d`, `6b51aa4b` and `a50872f3` are ancestors of HEAD.
