---
phase: quick
plan: 261212-qvx
subsystem: docs-tooling
tags: [reader-gate, calibration, shell]
status: halted
requires: []
provides:
  - scripts/docs/reader-gate.sh (document-agnostic narrative reader gate, tested with a stand-in claude)
  - scripts/adr/reader-test.sh as a thin wrapper over the gate
affects: [docs/tooling.md, ADR-0013, writing-for-readers, upstream-contribution]
key-files:
  created:
    - scripts/docs/reader-gate.sh
    - scripts/docs/test-reader-gate.sh
    - scripts/docs/readers/axon4-developer.txt
    - scripts/docs/readers/project-newcomer.txt
    - scripts/docs/readers/upstream-maintainer.txt
  modified:
    - scripts/adr/reader-test.sh
    - scripts/adr/test-reader-test.sh
actuals:
  tokens: 0
  tasks: 2
  commits: 10
plan_head_before: f657f03fd29a5835a24237fbdd16428a00f3a4a6
plan_head_after: 0a4d452e9fd5ab149f6e99a39a50459a7ad87dc6
---

# Quick task 261212-qvx: summary

## Outcome (2026-12-12): dropped

The author dropped the gate on 2026-12-12 and decided that no check may let a model decide whether a text is clear. The
clarity of a text is confirmed by the author alone. The gate was never merged. Its ten commits (`89c1d4c4` to `0a4d452e`)
exist only on the agent branch `worktree-agent-a8a72c6e788115fe4`, so the evidence kept here is
`calibration/result.json` and the tables of this file.

**Why.** The calibration ran the gate on four texts: two that the author holds as good (the README lead and forum topic
6865) and two that are bad (the first-posted body of AxonIQ/AxonFramework#5379 and the long draft of
open-gsd/gsd-core#7162). The model readers reported lost threads in the two good texts and in neither bad one, so every
text failed in every invocation (`pass` false in all 16). The opening judge told the #5379 body apart, but it passed the
#7162 draft, which is too little to rely on. The table is built from `calibration/result.json`: per text, the lost-thread
quotes counted per invocation and the number of its three opening runs in which the opening was conveyed.

| Text | Author's verdict | Lost-thread quotes, round 1 | Lost-thread quotes, round 2 | Opening conveyed, round 1 | Opening conveyed, round 2 | Gate result |
| --- | --- | --- | --- | --- | --- | --- |
| README lead | good | 3 and 6 | 3 and 3 | 1 and 1 | 3 and 3 | fails every invocation |
| forum topic 6865 | good | 4 and 2 | 3 and 1 | 3 and 3 | 3 and 2 | fails every invocation |
| first-posted #5379 body | bad | 0 and 0 | 0 and 0 | 0 and 0 | 0 and 0 | fails every invocation |
| long #7162 draft | bad | 0 and 0 | 0 and 0 | 3 and 3 | 3 and 3 | fails every invocation |

**Costs.** Round 1 took 136 agent calls, 781 s, 499550 tokens and USD 1.62. Round 2 took 132 agent calls, 831 s, 490821
tokens and USD 1.50. Together that is 990371 tokens and USD 3.12, about USD 0.2 and 100 seconds per invocation (see the
Totals paragraph under Calibration).

**What replaced it.** Quick task 261212-vcw removed the ADR reader test and stated in ADR-0013 (second amendment of
2026-12-12) and in `docs/tooling.md` "Reviews" that the reader-role reviews give findings only, never a verdict.

**Do not repeat the attempt** without new evidence that model readers agree with the author on good texts.

The rest of this file is the record of the attempt as it stood when it halted.

Status: checkpoint. Task 1 and Task 2 Part A are done and committed. Task 2 Part B (calibration) did not match after round 2,
so Task 3 did not run and the plan stops for the author (see Calibration). `actuals.tokens` is not recorded because the plan
carried no estimate; the real-model calibration used 990371 tokens and USD 3.12 (`calibration/round-*/*/summary.json`).

## Task 1

### TD-9 re-check

Searched `03-REVIEW-DISPOSITION.md`, `03-REVIEW.md`, `03-REVIEW-FIX.md` of Phase 03 and every SUMMARY and VERIFICATION file under
`.planning/quick/2612*` for findings that name `scripts/adr/reader-test.sh`. No finding on the script is deferred or open:
`03-REVIEW-FIX.md` only records that `scripts/adr/test-reader-test.sh` passed with 61 checks and that the real-model test was not run, and the
"open items" of the quick tasks 261202-jsj and 261202-idv concern README wording and persona calibration, not a defect of the script.
Nothing was fixed in `scripts/docs/reader-gate.sh` for TD-9.

### Task 1 gates and commits

RED evidence (semantic, no supported report format exists for the shell tests, so `gsd_run check tdd-red-evidence` does not
apply): the tracer case, run against a missing `scripts/docs/reader-gate.sh`, failed all four of its checks with exit 127
(`0 passed, 4 failed`), on the planned target, "clean runs". Group c was red against the committed group b script: the new
`test-reader-gate.sh` gave `172 passed, 82 failed`, the 82 being the checks of terms, references, follow-up, definition judge and
asking once more. Groups a and b were red the same way before their code (59 failing checks for group a, 17 for group b).

| Command | Result |
| --- | --- |
| `mise x -- bash scripts/docs/test-reader-gate.sh` | `254 passed, 0 failed` |
| `mise x -- bash scripts/adr/test-reader-test.sh` | `112 passed, 0 failed` (untouched in Task 1) |
| `grep -v '^[[:space:]]*#' scripts/docs/reader-gate.sh \| grep -c -- '--no-session-persistence'` | 1 |
| `grep -v '^[[:space:]]*#' scripts/docs/reader-gate.sh \| grep -c -- '--opening-after'` | 3 |
| `mise x -- scripts/lint.sh shellcheck editorconfig reuse typos latin-script shell-tests` | 6 steps passed |
| `mise x -- ./gradlew spotlessCheck --console=plain` | exit 0 |

Commits: tracer `89c1d4c4`; group a `5beeeb13`; group b `98af30f0`; group c `7533162f`; group d (presets and header) `2b4d1d49`.
Tracer feedback gate: after the tracer commit the tracer's verification ran end to end (stand-in test green, old test 112
passed, the four lint steps passed) and the expansion started (`Tracer verified end-to-end — expanding`); the
`--opening-after` grep of the full `<verify>` belongs to the end of the task and passed there.

## Calibration

**Result: not matched after round 2. The plan stops at its checkpoint for the author; Task 3 did not run.**

Protocol (PC-7): each text runs twice, a third time only when the two verdicts differ; a text holds when at least two of its
invocations meet its expectation (a must-fail text meets it only with `narrative_failed` true); one revision of the
instrument is allowed after a non-matching round, only for a defect named independently of the result. Both invocations of
every text agreed in both rounds, so no third invocation was needed.

- `CAL_FIXED` (texts and points, committed before any real-model run): `6b4dbad2f9a1cb260c032074cdf87ad6a80e5513`.
- `INSTRUMENT` of round 1 (last commit that touched `scripts/docs` before the first run): `2b4d1d4937fbfea8629ccf2cdf6ada251d72380f`.
- `INSTRUMENT` of round 2 (after the one revision): `710365e32a149779ebffcfa10dcb616404b376f4`.
- Evidence: `calibration/round-1/*` and `calibration/round-2/*` (answers, verdict, summary per invocation), `calibration/result.json`.

Counted columns are terms / outside references / lost thread / ahead of story / not for the reader. Every invocation was
exit 1 (a verdict that fails).

Round 1 (instrument `2b4d1d49`):

| Text | Run | Pass | Narrative failed | Opening conveyed | Counted | Headings below two | Agent calls | Wall s | Tokens | Cost USD |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| forum-6865 | 1 | false | true | 3 | 2/6/4/3/2 |  | 18 | 96 | 61834 | 0.219 |
| forum-6865 | 2 | false | true | 3 | 2/6/2/3/2 |  | 18 | 99 | 60811 | 0.193 |
| readme | 1 | false | true | 1 | 3/2/3/3/2 |  | 18 | 106 | 59274 | 0.215 |
| readme | 2 | false | true | 1 | 0/1/6/5/2 |  | 18 | 116 | 59326 | 0.200 |
| up-0026 | 1 | false | true | 0 | 2/4/0/0/2 |  | 16 | 89 | 75212 | 0.245 |
| up-0026 | 2 | false | true | 0 | 0/0/0/0/2 |  | 12 | 81 | 51265 | 0.117 |
| up-0031 | 1 | false | true | 3 | 5/5/0/1/2 |  | 18 | 93 | 65782 | 0.232 |
| up-0031 | 2 | false | true | 3 | 2/10/0/2/2 |  | 18 | 101 | 66046 | 0.203 |

Round 2 (instrument `710365e3`):

| Text | Run | Pass | Narrative failed | Opening conveyed | Counted | Headings below two | Agent calls | Wall s | Tokens | Cost USD |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| forum-6865 | 1 | false | true | 3 | 2/6/3/1/1 |  | 18 | 105 | 61832 | 0.201 |
| forum-6865 | 2 | false | true | 2 | 4/8/1/1/2 |  | 18 | 116 | 62141 | 0.202 |
| readme | 1 | false | true | 3 | 0/1/3/1/2 |  | 14 | 94 | 44151 | 0.145 |
| readme | 2 | false | true | 3 | 3/1/3/1/2 |  | 16 | 114 | 51741 | 0.170 |
| up-0026 | 1 | false | true | 0 | 2/1/0/1/6 |  | 18 | 104 | 88121 | 0.261 |
| up-0026 | 2 | false | true | 0 | 0/5/0/0/3 |  | 12 | 81 | 50459 | 0.109 |
| up-0031 | 1 | false | true | 3 | 5/11/0/2/3 |  | 18 | 100 | 66353 | 0.207 |
| up-0031 | 2 | false | true | 3 | 3/3/0/2/3 | Who meets it | 18 | 117 | 66023 | 0.202 |

Totals: round 1 had 136 agent calls, 781 s of wall time summed over the invocations (four at a time), 499550 tokens and
USD 1.62; round 2 had 132 agent calls, 831 s, 490821 tokens and USD 1.50. One invocation costs about USD 0.2 and about
100 seconds. Tokens are the sum of input, output and cache tokens of the raw CLI answers.

Decision per text (both rounds, both invocations each):

| Text | Expectation | Round 1 | Round 2 |
| --- | --- | --- | --- |
| `up-0026` (first-posted #5379 body) | fail with `narrative_failed` | holds (opening judged not conveyed in 3 of 3 runs, plus two not-for-the-reader quotes) | holds |
| `up-0031` (long #7162 draft) | fail with `narrative_failed` | holds, but on quotes only (opening conveyed in 3 of 3 runs; ahead-of-story 1 to 2 and not-for-the-reader 2 to 3 quotes counted) | holds, same cause |
| `readme` (README lead) | pass | does not hold (fails) | does not hold (fails) |
| `forum-6865` (forum topic 6865) | pass | does not hold (fails) | does not hold (fails) |

### Diagnosis of the two wrong decisions

Quoted as jq picks them from the committed `answers.json` and `verdict.json`; no whole file was read.

**readme, round 1.** Opening: two of three opening judges missed point 1 of Opening ("one must get it and the other must be
told that the course is full, and no student may hold more than three courses"); the opening readers' `about` fields name the
seat rule and the three-course gap but never say that the other student is told "course full" (`opening_conveyed_runs` 1 in both
runs). Quotes that two or more readers reported: lost thread "a subscription's boundary holds the events of its course and
student, not one aggregate's, so one save guards both rules" (the readers' notes say the step from "events of its course and
student" to "one save guards both rules" jumps), ahead of story "this project replaces aggregates with a technique in which
each command keeps its rules consistent over a boundary" and "sara pellegrini introduced the technique, named later, in her 2023
article series", not for the reader the REUSE badge image and "it is a reference implementation built to production standards:
every change passes tests, formatting, static analysis and licence checks in ci." Terms counted in run 1: "openssf scorecard",
"reuse", "reuse status" (badge alt texts), none in run 2.

**readme, round 2** (after the revision): the opening was conveyed in 3 of 3 runs in both invocations, so the opening is no
longer the cause. The same quotes fail it: lost thread (the "this project replaces aggregates with a technique ..." sentence
in three spans), ahead of story ("sara pellegrini introduced the technique, named later, ..."), not for the reader (the REUSE
badge image and the production-standards sentence); in run 2 also the three badge terms.

**forum-6865, rounds 1 and 2.** The opening was conveyed in 3 of 3 (2 of 3 in one round-2 run). What fails it: outside references
(6 to 8 counted per invocation: issue #5328, issue #5372, "a comment on PR #5387" and the like, which the topic offers as pointers
to where each case was discussed), lost-thread quotes ("neither says where the supported members and values end.", "is there
an intended set of members and values that the resolver supports, and which of these cases, apart from the static members,
belong to it?", "i asked about this in a comment on pr #5387."), ahead-of-story quotes (in the first sentence of the topic and
"the personevent of the integration tests relies on this, but no test of the resolver covers it."), not-for-the-reader quotes
(the required line "prepared with an ai coding agent; i reviewed and approved the text before posting.", present in the text by
the plan's own cut, and "i tried a range of java and kotlin payloads and found the cases below."), and the terms "personevent",
"value class", "bridge method".

**Is there a defect that can be named independently of the result (PC-7)?** One, used for the single revision: the opening
judge's system prompt left out the rule of PC-6 that a point which gives examples is conveyed when the answer states its idea
without every example, which the plan gives to every judge and the full judge's prompt carried. It was fixed with a test that
checks both judges (commit `710365e3`). It changed the README opening (conveyed in 1 of 3 runs, now 3 of 3) and nothing else.
No other defect was found: the prompts follow TD-3 and PC-4 to PC-6; extraction, schemas and the normalisation behaved as
tested (every counted quote is contained in the text; the badge image reads as its text; nested spans of one sentence agree by
containment; the one-reader and not-in-the-text lists work); the calibration points restate their texts (checked against the
sources for the README and the topic). What remains is the instrument's measured behaviour on real models, which the plan does
not allow the executor to change: the readers report between one and six quotes per kind on every text, so two readers agree
on at least one quote nearly every time, and a single counted quote of any of the three narrative kinds fails the text (TD-3).

**Options for the author** (a change of a threshold or the removal of a condition is the author's decision, PC-7):

1. Keep every condition and accept that the README lead and topic 6865 do not pass; the gate then measures nothing it can pass,
   so it is no usable gate, and this is not recommended.
2. Raise the agreement or the count that fails a text for the three quote kinds, for example fail on a counted quote only when
   all three readers report it, or when two readers agree on it within one run and at least two of the three quote kinds
   produce one; the calibration texts then decide whether it separates the failures (`up-0026` fails on the opening in 4 of 4
   invocations, `up-0031` fails on quotes only) from the passes.
3. Make the opening the failing condition and report the quote kinds without failing (the opening separates `up-0026`, which
   it fails in 4 of 4 invocations, but not `up-0031`, whose opening it conveys in 4 of 4, so `up-0031` would pass).
4. Change what the readers are asked to quote (for example never the first sentence as ahead of the story, exclude badge
   and required boilerplate lines from the measured text, treat links to issues of the target project as further reading) and
   recalibrate; this changes the prompts and needs the author's approval and a new round.
5. Take the texts: the README lead and the topic may not be the texts that "pass" (the same readers find real gaps in them),
   and the calibration expectation itself may need a text that was reviewed by the author as good.

## Task 2

Part A (the wrapper): `scripts/adr/reader-test.sh` is now a thin wrapper (commit `c4b3e64d`); `scripts/adr/test-reader-test.sh`
was rewritten for the new contract (33 checks; red first: the old wrapper passed 17 and failed 16 of them). The rules of the measurement that the
old test's 112 checks proved are proved, extended, by `test-reader-gate.sh` (256 checks). Part B: see the section Calibration. Commits: Part A `c4b3e64d`,
fixed inputs `6b4dbad2`, round 1 `9964bf3e`, revision `710365e3`, round 2 and `result.json` `0a4d452e`.

## Deviations from Plan

**1. [Orchestrator constraint] SUMMARY not committed.** The orchestrator commits the docs artifacts, so this SUMMARY stays
uncommitted in the worktree; the plan's per-task SUMMARY commit did not happen.

**2. [Rule 1 - Bug] Opening judge lacked the substance rule.** The round 1 diagnosis found that the opening judge's system prompt
omitted PC-6's rule that a point with examples is conveyed by its idea. Fixed once (the one revision PC-7 allows), with a test for
both judges (`710365e3`). Rule 3 gate: it was named from the plan text, not from the result.

**3. [Notation] Plan checker residue.** The `[HEAD=...]` baselines of three verify lines are imprecise (`reader-system.txt` grep gate,
`test -f` on a missing file, a grep pipeline on a missing file exiting 1); judged by exit status, as the orchestrator said.

**4. [Rule 3 - Blocking] Test bugs found while writing.** bash 3.2 has no `${var^^}`; one usage case needed `--`; a wrong
"opening-after with section" case was replaced; a shell `rm` with an unguarded variable was refused and rewritten with `${VAR:?}`.

Not loaded: the `axoniq-app-development:axoniq-app-dev` and `gradle-skills:gradle-best-practices` skills; the plan is shell only.

## Tests and lint

- `scripts/docs/test-reader-gate.sh`: 256 passed, 0 failed. `scripts/adr/test-reader-test.sh`: 33 passed, 0 failed.
- shellcheck clean on `scripts/docs/*.sh` and `scripts/adr/*.sh`.
- `mise x -- scripts/lint.sh` over the committed tree: 12 steps, 12 passed. `./gradlew spotlessCheck`: exit 0.
- Not run, because Task 3 did not run: `checkAdrs`, `checkToolingInventory`, the architecture suites.
- No governed path (`.claude/`, `.github/`) changed in `PLAN_BASE..HEAD`.

## Known Stubs

None.

## Self-Check: PASSED

Files found: `scripts/docs/reader-gate.sh`, `scripts/docs/test-reader-gate.sh`, three presets, `scripts/adr/reader-test.sh`,
`scripts/adr/test-reader-test.sh`, `calibration/result.json`. Commits found on HEAD: `89c1d4c4`, `5beeeb13`, `98af30f0`,
`7533162f`, `2b4d1d49`, `c4b3e64d`, `6b4dbad2`, `9964bf3e`, `710365e3`, `0a4d452e`.
