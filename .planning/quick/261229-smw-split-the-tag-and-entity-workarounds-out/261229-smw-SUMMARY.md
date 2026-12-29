---
phase: quick-261229-smw
plan: 01
subsystem: docs
tags: [adr, axon, event-tag, kotlin-value-class, codebase-map]

requires: []
provides:
  - ADR-0056 as the one owner of the workarounds for Axon Framework with tags and entities in Kotlin
  - ADR-0007 narrowed to the ID codec, the ID classes, the tag keys and the Jackson serialization, under a new title
  - Live citations that name the record that holds what they cite, and map passages that match KotlinTagResolver today
affects: [UP-0004, UP-0005, work plan units F4 and F5, spike-findings skill]

actuals:
  tokens: 10306
  tasks: 3
  commits: 3
plan_head_before: 10a22e4e3005c506471adbd6b481bd0333b47497
plan_head_after: 0cb406416097362c53037076bd192c7a08809711

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md
  modified:
    - docs/adr/0007-kotlin-ids-tags-and-serialization.md
    - docs/adr/0021-idempotency-keys-inside-the-decision.md
    - docs/event-model/register-student.md
    - .claude/skills/spike-findings-axon5-dcb-courses/SKILL.md
    - .claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md
    - .planning/codebase/ARCHITECTURE.md
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/CONCERNS.md
    - .claude/CLAUDE.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .planning/todos/completed/2026-12-20-split-the-tag-and-entity-workarounds-out-of-adr-0007.md

key-decisions:
  - "ADR-0007 keeps what stays true when Axon fixes the defects; ADR-0056 holds what goes then"
  - "ADR-0007 stays accepted and ADR-0056 supersedes that part of it, as in earlier ADR splits"
  - "The spike reference points to the resolver of the command service instead of holding a copy"

patterns-established: []

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "ADR-0056 owns the three workarounds, names UP-0004 and UP-0005 and says when it becomes deprecated"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "diff of the plan block adr-0056 against docs/adr/0056-axon-workarounds-for-tags-and-entities-in-kotlin.md"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs --console=plain"
        status: pass
    human_judgment: false
  - id: D2
    description: "Every sentence of the old ADR-0007 stands in ADR-0007 or ADR-0056, except the four with listed new wording"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "fidelity-check block of the plan run with python3 -I"
        status: pass
    human_judgment: false
  - id: D3
    description: "The map, the generated sections of .claude/CLAUDE.md and the spike skill name the right record and say what the resolver does"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh (steps claude-md, claude-md-citations, skill-mapping)"
        status: pass
    human_judgment: false
  - id: D4
    description: "The todo is completed with its outcome and unit F4 is marked done"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "file and grep checks of task 3 (status, Outcome heading, one F4 line with the done mark)"
        status: pass
    human_judgment: false
  - id: D5
    description: "The two records read clearly on their own and each title says its decision"
    requirement: DOC-03
    verification: []
    human_judgment: true
    rationale: "Clarity of a decision record is confirmed by the author; no check reads for it"

duration: 32 min
completed: 2026-12-29
status: complete
---

# Quick Task 261229-smw: Split the tag and entity workarounds out of ADR-0007 Summary

**The workarounds for Axon Framework with tags and entities in Kotlin now have their own record, ADR-0056, and ADR-0007
keeps the IDs, their tag keys and their JSON; no decision, Kotlin source or configuration changed.**

## Performance

- **Duration:** 32 min
- **Started:** 2026-12-29T14:34:21Z
- **Completed:** 2026-12-29T15:06:15Z
- **Tasks:** 3 of 3
- **Files:** 12 (1 created, 10 modified, 1 moved from pending to completed)

## Task Commits

1. **Task 1: the workarounds have their own record, and the first citations lead to it** - `92dd92d2` (docs)
2. **Task 2: the map, the spike skill and CLAUDE.md name the right record** - `c9b9f5ee` (docs)
3. **Task 3: the todo is closed and unit F4 is marked done** - `0cb40641` (docs)

This summary is not committed: the plan leaves that to the orchestrator.

## Old passage to new place

Line numbers mean ADR-0007 at commit d0aff450. The work did not differ from the tables of the plan.

| Lines of the old ADR-0007 | Content | New place |
|---|---|---|
| 1-7 | Front matter, title | ADR-0007, with a new title; the date was 2026-12-29 already |
| 9-19 | Context | ADR-0007, without the question on tags and entities, which stands in the Context of ADR-0056; a pointer leads there |
| 21-33 | Drivers and options | ADR-0007 |
| 35-56 | Codec and ID classes | ADR-0007 |
| 58-61 | Registry of the tag keys | ADR-0007, under the heading "Tag keys" |
| 62-75 | `KotlinTagResolver`, Entities register with `UUID`, `axon-kotlin` | ADR-0056, Decision Outcome |
| 77-92 | Serialization, first consequence | ADR-0007 |
| 93-94 | Consequence on the one `toString()` | ADR-0056, Consequences |
| 95-97 | Two consequences | ADR-0007 |
| 98-99 | Consequence on the three defects | ADR-0056, Consequences |
| 101-103, 106-109 | Confirmation of the IDs, the serialization and the contracts | ADR-0007, with `EventTagValueArchitectureTest` added |
| 104-105 | `KotlinTagResolverTest` | ADR-0056, Confirmation |
| 111-143 | Pros and cons, spike, decisions | ADR-0007 |
| 144-145 | Upstream records | ADR-0056, More Information |
| 146-147 | Revisit triggers | The first sentence stays in ADR-0007, the second went to ADR-0056 |
| 148-155, 159-161 | Notes of 2026-11-30, 2026-12-16 and 2026-12-29 (261229-asq) | ADR-0007 |
| 156-158 | Note of 2026-12-26 on the idempotency tag | ADR-0056, More Information |

Four sentences do not stand word for word in one of the two records:

| Old wording | New wording |
|---|---|
| The title "… tagged and serialized through Kotlin-aware wiring" | "… serialized by one shared Jackson module" |
| "Three places have to agree on that string, and spike 002 found that the Axon defaults do not agree with it:" | "Two questions follow:" in ADR-0007, whose pointer says that the Axon defaults do not agree with that string; ADR-0056 says that spike 002 found it, and why |
| The heading "Tags and entity IDs" | "Tag keys" |
| "The short `KotlinTagResolver` reads the property …" | The same sentence without "The short" |

The sentence of the spike bullet, "two defaults do not", stands word for word in ADR-0007, and a new sentence behind it
names the two.

## Citations

| Place | Record it names now | Result of reading it next to its target |
|---|---|---|
| ADR-0021, bullet The tag and the metadata | ADR-0056 | Matches: ADR-0056 registers `KotlinTagResolver` as the `TagResolver` component and says the idempotency tag comes from a decorator |
| `docs/event-model/register-student.md`, link text | ADR-0007, new title | Matches the heading of ADR-0007; the target is unchanged, because the page needs the ID text |
| `CONVENTIONS.md`, marker of UP-0005 on a decision class | ADR-0056 | Matches the bullet Entities register with `UUID`, tracked as UP-0005 |
| `ARCHITECTURE.md`, row `KotlinTagResolver` | ADR-0056 and UP-0004 | Matches the KDoc of the class: one tag for each element of a tagged collection that is not null, none for a null value |
| `CONCERNS.md`, line numbers of the resolver | UP-0004 | Line 44 holds the marker, lines 55 to 102 hold `resolve` and its helpers |
| `CONVENTIONS.md`, bullet on `@EventTag` keys | `EventTagValueArchitectureTest` | Matches the test and its KDoc |
| `ARCHITECTURE.md`, bullet Architecture rules fail the build | `EventTagValueArchitectureTest` | The file is in the listed directory |
| Spike reference, steps 3 and 6 and three bullets of What to Avoid | ADR-0056 | Each named bullet exists in ADR-0056 and says what the line claims |
| Spike reference, step 3, the path of the resolver | `KotlinTagResolver.kt` | The file exists; the resolver of the spike does write one tag for a whole collection |
| Spike reference, Requirements and step 7, and the table of its `SKILL.md` | ADR-0007 and ADR-0056 | Both records have a Confirmation section and own the named parts |

The search of task 3 for the number and the file name of ADR-0007 outside `.planning` found no citation that main added
since d0aff450. Every other hit is one that the plan lists as staying, test data or history.

## Verification

The Gradle calls carried `--no-watch-fs`, as the task asked. Gradle answered some tasks from its cache or as up to date
because their inputs had not changed; no architecture rule reads `docs/adr/`.

| Command | Commit or content | Result |
|---|---|---|
| Fidelity check, diff of block adr-0056, `git apply -R --check` of adr-0007 and citations-docs | content of `92dd92d2`, again on `92dd92d2` | pass (`fidelity: ok`) |
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs --console=plain` | content of `92dd92d2`, again on `92dd92d2` | BUILD SUCCESSFUL; architecture tests from cache |
| `mise x -- scripts/lint.sh typos vale editorconfig link-cycles link-anchors` | content of `92dd92d2`, again on `92dd92d2` | 5 of 5 steps passed |
| `git apply -R --check` of map-and-skill; lines 44 and 55 of the resolver | content of `c9b9f5ee` | pass |
| `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs --console=plain` | content of `c9b9f5ee` | BUILD SUCCESSFUL; architecture tests up to date |
| `mise x -- scripts/lint.sh typos vale editorconfig link-cycles claude-tracking skill-mapping claude-md claude-md-citations` | content of `c9b9f5ee` | 8 of 8 steps passed |
| Todo checks, count of the F4 line (1), `git diff --quiet` of code, upstream records and testing map against the merge base 0c432e20, fidelity check | `0cb40641` | pass |
| `mise x -- ./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --no-watch-fs --console=plain` | `0cb40641` | BUILD SUCCESSFUL |
| `mise x -- scripts/lint.sh` | `0cb40641` | 18 of 18 steps passed, none skipped or partial |

Dokka, the coverage rules and Qodana were not run, because no Kotlin source, build script or configuration of theirs
changed.

## Decisions Made

None beyond the decisions of the plan.

## Deviations from Plan

No file differs from what the plan says, and no fix was needed.

One difference concerns the commits. They end with `Co-Authored-By: Claude Opus 5.6`, as the task prompt of the
orchestrator required. The plan says to take the trailer from the attribution reminder of the executing session, and that
reminder names Claude Sonnet 5.6, the model that ran this task.

## Issues Encountered

Vale reports five warnings, no error, in ADR-0030, ADR-0050 and `docs/agent-skills-survey.md`, which this work did not
touch.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- The orchestrator records the task: this summary, `.planning/STATE.md`, whose line 194 still lists the todo as pending
  under its old path, and `ROADMAP.md`.
- DOC-03 was already marked complete in `.planning/REQUIREMENTS.md`, so it was not touched.
- Unit F5 of the work plan depended on F4.

## Self-Check: PASSED
