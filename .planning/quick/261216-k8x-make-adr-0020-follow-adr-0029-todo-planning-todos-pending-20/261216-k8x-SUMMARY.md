---
phase: quick-261216-k8x
plan: 01
subsystem: docs
tags: [adr, adr-0029, adr-0020, adr-0026, type-restriction]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this change applies to ADR-0020
provides:
  - ADR-0020 states only its own decision, with the type restriction named as the narrow-boundary rule of ADR-0026
  - the todo that makes ADR-0020 follow ADR-0029 closed with an Outcome note
affects: [docs/adr/0020-decision-records-as-diagnostic-events.md]
actuals:
  tasks: 2
  commits: 2
tech-stack:
  added: []
  patterns: [a restated rule becomes one citation of its owner, a link only from the user of a rule]
key-files:
  created:
    - .planning/todos/completed/2026-12-14-make-adr-0020-follow-adr-0029.md
  modified:
    - docs/adr/0020-decision-records-as-diagnostic-events.md
key-decisions:
  - "The replacement is one plain sentence after the list, not a bullet, and holds the only link to ADR-0026"
  - "The sentence names the criteria of the decision models, because the idempotency criterion carries no type restriction"
  - "The Phase 8 example is dropped, not moved: ADR-0026 owns the reason and COURSE-04 owns the outcome"
requirements-completed: []
duration: about 30 min
completed: 2026-12-16
status: complete
plan_head_before: 1d7cb5d308e54b5ca48b8123a3ff40e2cfb2736c
plan_head_after: 974dcad5
commits: 2
---

# Phase quick-261216-k8x Plan 01: Make ADR-0020 follow ADR-0029 Summary

**ADR-0020 no longer states the type restriction of decision criteria as its own rule: one sentence after the list of its Decision Outcome names it as the narrow-boundary rule of ADR-0026, which owns it, and says the isolation of the records does not need it.**

## Performance

- **Tasks:** 2 of 2
- **Files:** 1 ADR edited, 1 todo moved to `completed/` with an Outcome note, this SUMMARY
- **Commits:** `50f73b63` (Task 1, the ADR), `974dcad5` (Task 2, the todo)

## Accomplishments

- The bullet Type restriction (three lines at f256b067) is gone from the list under "How the pieces fit:". The list now
  ends with The knowledge marker, and one plain sentence follows it: "The type restriction in the criteria of the
  decision models (`andBeingOneOfTypes`) is the narrow-boundary rule of [ADR-0026](0026-one-narrow-decision-model-per-slice.md)
  and is not needed for the isolation of the records."
- The diff against f256b067 removes exactly the old `date` line and the three lines of the old bullet, and adds the new
  `date`, the sentence (with its blank line) and one dated update note at the end of More Information. No added line is
  wider than 120 columns. No other line of ADR-0020 changed.
- The todo is in `.planning/todos/completed/` with its text unchanged and one `## Outcome` section.

## Task Commits

1. **Task 1: replace the type-restriction bullet of ADR-0020 with one sentence that cites ADR-0026** - `50f73b63` (docs)
2. **Task 2: close the todo (SUMMARY left uncommitted for the orchestrator)** - `974dcad5` (docs)

The commit trailer names Claude Sonnet 5.5, the model that executed the plan, as the session attribution asks, not the
Opus 5.5 of the dispatch constraints.

## Decisions

- **Planning decisions applied as written.** A paragraph and no bullet, because the list is introduced by "How the
  pieces fit:" and the type restriction is no piece of this decision. The sentence names the criteria of the decision
  models and no example. ADR-0026 is cited by Markdown link, as ADR-0020 cites ADR-0005, ADR-0006 and ADR-0025. The
  update note names ADR-0026 and ADR-0029 as plain IDs, so the sentence holds the only link. The todo was closed with
  `git mv` and plain git commits, not `gsd-tools query commit` (UP-0033).
- **No wording change.** The sentence and the update note are the wording of the plan. The check of `writing-for-readers`
  on these two texts, read as a developer who sees `andBeingOneOfTypes` in a slice and asks whether the records need it,
  found nothing to change.
- **Starting commit of Task 1:** `1d7cb5d308e54b5ca48b8123a3ff40e2cfb2736c` (the dispatch commit on top of the batch
  base f256b067).
- **Current form checked (Task 1, step 1).** ADR-0026 still states the narrow-boundary rule in its first Decision Driver
  and in the criteria table of its Considered Options. `andBeingOneOfTypes` is called in the four slice files
  (`CreateCourseSlice.kt`, `RegisterStudentSlice.kt`, `SubscribeStudentSlice.kt`, `UnsubscribeStudentSlice.kt`). The
  idempotency criterion in `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt`
  is `EventCriteria.havingTags(Tag.of(Tags.IDEMPOTENCY, key.toString()))` with no type restriction. The code matches
  the plan.

## Change map

Lines are those of ADR-0020 at f256b067.

| Part of the old text | Where it is now |
| --- | --- |
| Front matter `date`, line 3 ("2026-12-15") | "2026-12-16", the execution day |
| Bullet label and the claim "Every decision criterion also restricts by event type (`andBeingOneOfTypes`)", lines 116-117 | Narrowed to the criteria of the decision models and named as the narrow-boundary rule of ADR-0026, in the one sentence after the list. The evidence for the narrowing is `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt`: its criterion carries no type restriction, so the old claim about all decision criteria was wider than the code |
| "This is not needed for the isolation above", lines 117-118 | Kept: the sentence says the type restriction "is not needed for the isolation of the records" |
| "it keeps later events that share a tag, such as the rename of a course in Phase 8, outside the boundary of a decision that does not need them", lines 117-118 | Dropped with the Phase 8 example. It illustrates the first Decision Driver of ADR-0026, and requirement COURSE-04 (`.planning/REQUIREMENTS.md`, planned for Phase 8) owns the outcome. No rule is lost |
| More Information, after the update note of 2026-12-15 | One new dated update note naming 261216-k8x, ADR-0026 and ADR-0029 as plain IDs |

## ADR-0029 review

**ADR-0020.** Purpose: decision records are stored as the technical event `DecisionRecorded` in the context `default`,
kept out of every business decision.

1. One purpose and one reason to change: yes. It changes when the storage of the records or their isolation changes. The
   type restriction was the one part that changed for another reason, and it is now a citation.
2. Every rule written only here: yes. The type restriction is stated in ADR-0026 and named here only as that record's
   rule. The audit of quick task 261214-ssv found this one copy in ADR-0020, and I re-read the Decision Outcome and More
   Information of the edited file and found no other restated rule.
3. Every link points to the owner of something the ADR uses: yes. The new link points to ADR-0026, the owner of the rule
   that the sentence names. ADR-0026 links back to ADR-0020 for the decision records that its boundary tests read. Both
   are records, whose outgoing links are reason citations (rule 4), and `link-cycles` follows neither, so the pair forms
   no cycle.

No "no" in this review, so no fix commit and no todo to report. Findings outside ADR-0020: none that this item needs.
The generated sections and the codebase map restate the type restriction, and the second table below lists them. They
are outside the scope of this item.

## Citations of ADR-0020

Every tracked file outside the planning history that cites ADR-0020 (the `git grep` of the plan, with ADR-0020 itself
and `.planning/todos`, `.planning/quick`, `.planning/phases` and `.planning/quick-batches` excluded). Verdicts: (a) cites
ADR-0020 for the type restriction, to repoint; (b) cites ADR-0020 for the decision records, which stays; (c) no rule.
No row is (a), so no repointing is owed to any owner. GEN marks a line inside a generated section of
`.claude/CLAUDE.md` (ADR-0028).

| File:line | Cited for | Verdict |
| --- | --- | --- |
| `.claude/CLAUDE.md:278` (GEN, source `.planning/codebase/ARCHITECTURE.md:64`) | the workaround record of `DecisionCaptureEngine` | (b) |
| `.planning/PROJECT.md:116` | the Key Decision "Decision records as diagnostic events" | (b) |
| `.planning/RETROSPECTIVE.md:33` | the range ADR-0020 to ADR-0026 written in Phase 3 | (c) a planning record, stays (ADR-0029, rule 4) |
| `.planning/RETROSPECTIVE.md:126` | owners of the Phase 3 patterns (ADR-0007, ADR-0020 to ADR-0026) | (c) a planning record, stays |
| `.planning/ROADMAP.md:183` | plan 03-26, the subsection Coming from aggregates | (c) records a finished plan |
| `.planning/ROADMAP.md:189` | plan 03-32, the same subsection for ADR-0020, ADR-0023, ADR-0026 | (c) records a finished plan |
| `.planning/ROADMAP.md:225` | plan 03-20, ADR-0020 to ADR-0024 | (c) records a finished plan |
| `.planning/STATE.md:132` | the Phase 3 decision "Decision records are diagnostic events kept out of business criteria" | (b) |
| `.planning/STATE.md:159` | the todo that this item closes, with a link to the pending path | (c) not a rule; the orchestrator updates the line at batch completion |
| `.planning/codebase/ARCHITECTURE.md:64` | the workaround record of `DecisionCaptureEngine` (source of the generated line) | (b) |
| `.planning/codebase/CONVENTIONS.md:249` | decision capture and decision references applied by the enhancer | (b) |
| `.planning/codebase/CONVENTIONS.md:331` | decision outcomes observed through decision records | (b) |
| `.planning/codebase/INTEGRATIONS.md:42` | `DecisionRecordPublisher` appends `DecisionRecorded` best effort | (b) |
| `.planning/debug/adrs-lack-aggregate-bridge.md:3` (and lines 17, 37, 69, 73, 149, 155) | the aggregate bridge of ADR-0020 to ADR-0024 | (c) a debug record, stays (ADR-0029, rule 4) |
| `.planning/debug/coming-from-aggregates-sections-too-technical.md:3` (and lines 27, 38, 40, 76, 87, 99, 104, 167) | the subsection Coming from aggregates | (c) a debug record, stays |
| `.planning/debug/identifiers-not-uuidv7.md:30` (and lines 106, 140) | `commandId` as tag value and metadata | (c) a debug record, stays |
| `.planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md:14` | the rewritten subsection Coming from aggregates | (c) a seed, stays |
| `docs/adr/0019-prose-linting-and-spell-checking.md:127` | the number range that the Phase 3 decision records moved to | (c) a numbering note |
| `docs/adr/0023-event-catalogue-and-versioning.md:71` | the technical events use their own namespace | (b) |
| `docs/adr/0023-event-catalogue-and-versioning.md:90` | `DecisionRecorded` is the record core of ADR-0020 | (b) |
| `docs/adr/0023-event-catalogue-and-versioning.md:169` | the diagnostics event | (b) |
| `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:22` | `commandId` is the `decision` tag and the `commandId` metadata | (b) |
| `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:147` | message identifiers are no secret, decision records are diagnostics | (b) |
| `docs/adr/0026-one-narrow-decision-model-per-slice.md:39` | decision capture is applied around a slice (D-10) | (b) |
| `docs/adr/0026-one-narrow-decision-model-per-slice.md:170` | the decision records that the boundary tests read | (b) |
| `docs/event-model/create-course.md:128` | the Decisions list | (b) |
| `docs/event-model/register-student.md:85` | the Decisions list | (b) |
| `docs/event-model/subscribe-student.md:271` | the Decisions list | (b) |
| `docs/event-model/unsubscribe-student.md:129` | the Decisions list | (b) |

That is 20 files. None cites ADR-0020 for the type restriction. The 0020 title in the four event-model pages is the
current title of ADR-0020 ("Decision records are diagnostic events in the DCB context"), so no link text is stale.

The planning history holds further citations, counted on this tree: `.planning/phases/` 22 files (181 lines),
`.planning/quick/` 23 files (199 lines, which includes the plans and SUMMARY files of sibling items of this batch),
`.planning/todos/` 3 files (7 lines) and `.planning/quick-batches/` 2 files (3 lines). They stay: a link out of a record
is a reason citation (ADR-0029, rule 4), and a record is not rewritten when a decision moves.

**Origin of the old bullet.** `.planning/phases/03-command-walking-skeleton/03-RESEARCH.md` line 560 states "Type
restriction: restrict every decision criterion with `andBeingOneOfTypes(...)`. It is not needed for isolation, but it is
what keeps `CourseRenamed` (Phase 8, same `course` tag) outside the subscribe boundary (COURSE-04)." It cites no ADR and
stays as it is.

### Restatements of the type restriction that cite no ADR-0020

The owner of the rule is ADR-0026 in every row. "Cites ADR-0026" says whether the line, or the paragraph it belongs to,
names the owner. None of these files is edited by this item.

| File:line | What it says | Cites ADR-0026 |
| --- | --- | --- |
| `.claude/CLAUDE.md:292` (GEN, source `.planning/codebase/ARCHITECTURE.md:81`) | the criteria of `SubscriptionDecision` are restricted by `andBeingOneOfTypes` | yes |
| `.claude/CLAUDE.md:347` (GEN, source `.planning/codebase/ARCHITECTURE.md:170`) | the pattern of a decision model, with `andBeingOneOfTypes` | no |
| `.planning/codebase/ARCHITECTURE.md:81` | the same as `.claude/CLAUDE.md:292` | yes |
| `.planning/codebase/ARCHITECTURE.md:170` | the pattern of a decision model, with `andBeingOneOfTypes` | no |
| `.planning/codebase/ARCHITECTURE.md:187` and `:189` | the code example of the pattern | no |
| `.planning/codebase/ARCHITECTURE.md:277` | the anti-pattern "Shared or wide decision models": criteria restricted by `andBeingOneOfTypes` | yes, one line above, at `:276` |

The vendored DCB skill (`.claude/skills/dynamic-consistency-boundaries/`) explains `andBeingOneOfTypes` in general terms
and states no project rule.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None.

## Notes for the orchestrator

- `checkAdrs` in this worktree reported an empty `build/reports/governance/adrs.txt`, because this item creates no ADR
  and the worktree starts from a base that holds ADR-0001 to ADR-0039. The merged batch holds the new ADR-0040 to
  ADR-0043 of the sibling items, so run `mise x -- ./gradlew checkAdrs --console=plain` after the merge and expect an
  empty report.
- The todo line `.planning/STATE.md:159` points to the pending path until the batch completion updates it to
  `.planning/todos/completed/2026-12-14-make-adr-0020-follow-adr-0029.md`.
- Item 261216-k8v may edit ADR-0026. The merged tree should still show its first Decision Driver and its criteria
  table, which the new sentence relies on, and the file name `0026-one-narrow-decision-model-per-slice.md`.
- The generated sections and the codebase map restate the type restriction (second table above). They name their owner
  or sit beside a paragraph that does, so they are outside this item. A later pass over the codebase map can decide
  whether to cut `.planning/codebase/ARCHITECTURE.md:170`, `:187` and `:189` to a citation.
- The commits carry `Co-Authored-By: Claude Sonnet 5.5`, which the session attribution asks for, where the dispatch
  constraints name Opus 5.5.

## Known Stubs

None.

## Verification

Every command ran in the worktree. No Kotlin or Gradle file changed, so Qodana did not run. The SUMMARY is untracked, so
the committed tree is the content of both commits.

- Task 1 gate of the plan (diff against f256b067, added line width, date, the paragraph and its single sentence, the
  one link, the absent old texts, More Information, shape-check, Prettier at the catalog version, `vale typos
  link-cycles latin-script` through `mise x -- scripts/lint.sh`, `checkAdrs`): exit 0 on the staged content of
  `50f73b63`. `shape: PASS`, Prettier "All matched files use Prettier code style!", lint "4 steps, 4 passed",
  `link-cycles: 116 dependencies from 194 links between 71 artifacts, no cycle`, and an empty
  `build/reports/governance/adrs.txt`.
- Task 2 gate of the plan (todo state and text, SUMMARY sections, every citing file, item commits and their file scope,
  shape-check, Prettier, `checkAdrs` with an empty report, `mise x -- ./gradlew spotlessCheck
  :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`, `mise x -- scripts/lint.sh`):
  `GATE-EXIT 0` on HEAD `974dcad5`. Both Gradle runs ended `BUILD SUCCESSFUL`.
- `mise x -- scripts/lint.sh` on HEAD `974dcad5`: "lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial".
- `mise x -- ./gradlew :architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun --console=plain`
  on HEAD `974dcad5`: `BUILD SUCCESSFUL`. The suites came from the build cache in the first run, so they ran again
  with `--rerun`.

## Self-Check: PASSED

- Files: `docs/adr/0020-decision-records-as-diagnostic-events.md` and
  `.planning/todos/completed/2026-12-14-make-adr-0020-follow-adr-0029.md` exist; the pending todo is gone.
- Commits: `50f73b63` and `974dcad5` are ancestors of HEAD; `git rev-list --count 1d7cb5d3..HEAD` is 2.
