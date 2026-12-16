---
phase: quick-261216-k8w
plan: 01
subsystem: docs
tags: [adr, adr-0029, message-naming, versioning]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this split applies to ADR-0007 and ADR-0023
provides:
  - ADR-0042, the message naming and versioning rule of every message, split out of ADR-0007 in its current form
  - ADR-0007 narrowed to entity IDs, tags and serialization, citing ADR-0042 and ADR-0038
  - ADR-0023 citing ADR-0042 for the naming rule and keeping the event names, catalogue and versioning
affects: [codebase map, docs/tooling.md, spike-findings skill, MessageArchitectureTest and MessageNamespace comments]
key-files:
  created:
    - docs/adr/0042-explicit-message-names-and-versions.md
  modified:
    - docs/adr/0007-kotlin-ids-tags-and-serialization.md
    - docs/adr/0023-event-catalogue-and-versioning.md
    - .planning/todos/completed/2026-12-14-make-adr-0007-follow-adr-0029.md
key-decisions:
  - "ADR-0042 owns the message naming and versioning rule, stated in the form MessageArchitectureTest checks today"
  - "D-44 keeps two owners by subject: ADR-0007 the placement of @JsonTypeInfo, ADR-0038 the compileOnly dependency"
  - "Every new citation of ADR-0042 and ADR-0038 is a plain-text ID, not a Markdown link"
requirements-completed: []
commits: 3
plan_head_before: 1d7cb5d308e54b5ca48b8123a3ff40e2cfb2736c
plan_head_after: c619b093ea89f6f0b4036ecc16bca4542073bf94
duration: 35min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-k8w Plan 01: Make ADR-0007 follow ADR-0029 Summary

**ADR-0042 now owns the namespace, name and version rule of every message (in the form `MessageArchitectureTest` checks today), ADR-0007 keeps only IDs, tags and serialization, and ADR-0023 cites ADR-0042 instead of restating the rule.**

## Performance

- **Duration:** about 35 min
- **Completed:** 2026-12-16
- **Tasks:** 3
- **Files modified:** 4 (one created, two edited, one todo moved and extended); the SUMMARY is the fifth

## Accomplishments

- ADR-0042 holds the rule with its driver, option, consequences, confirmation, pros and cons, D-03 of Phase 2, the
  revisit criterion and an origin note. It names ADR-0020 for the diagnostics namespace and ADR-0007 only in the origin
  note, and never ADR-0023.
- ADR-0007 lost the naming question, driver, option, rule bullet, Bad consequence, pros and cons section and revisit
  clause. Its Serialization subsection keeps the payload clause as a `**Stored form.**` bullet that names ADR-0042.
- The two restatements of ADR-0038's dependency rule in ADR-0007 became citations of ADR-0038, with D-44 kept for the
  placement of `@JsonTypeInfo`.
- ADR-0023 replaced its four restatements of the naming rule with citations of ADR-0042 and kept D-19, D-20, D-22,
  D-23, the golden files, the catalogue and the aggregate-comparison subsection (shape check passes).
- The todo is in `.planning/todos/completed/` with an Outcome note and is gone from `pending/`.

## Task Commits

1. **Task 1: ADR-0042 with the naming rule, cited by ADR-0007 and ADR-0023** - `e28a3191` (docs)
2. **Task 2: the rest of the rule, ADR-0038 citations, ADR-0023 finished** - `599a6ebd` (docs)
3. **Task 3: close the todo** - `c619b093` (docs)

The orchestrator commits this SUMMARY and the PLAN.

## Decisions

Planning decisions applied as written: new file name and title; `status: "accepted"` and the execution day (2026-12-16)
as `date` in all three ADRs; ADR-0007 and ADR-0023 keep their file names and titles; the rule is stated in the current
form with three additions taken from the code; the payload clause stays in ADR-0007 as a stored-form bullet; new
citations are plain IDs; ADR-0042 cites ADR-0020 and, only in its origin note, ADR-0007; ADR-0007 line 101 (contracts
free of framework runtime) stays; "in Phase 3" became a statement about every new message; the todo was closed with
`git mv` and plain git.

Starting commit of Task 1: `1d7cb5d308e54b5ca48b8123a3ff40e2cfb2736c` (the dispatch commit; the plan's line numbers
are those of f256b067, its parent chain). Task 1 step 1 found the code in the form the plan predicted: named arguments,
`MessageNamespace.COURSES` and the diagnostics exception (`DecisionRecorded` only), and a non-empty string literal as
`version`, over every backend source set. No further difference, so the item moved a decision and changed none.

## Move map

Line numbers are those of f256b067.

| Source | Passage | Destination | Form |
| ------ | ------- | ----------- | ---- |
| ADR-0007:20 | question "Which names do messages carry ..." | ADR-0042 Context | reworded into a statement that starts from the stored type name |
| ADR-0007:27 | naming driver | ADR-0042 Decision Drivers | verbatim |
| ADR-0007:36 | naming option | ADR-0042 Considered Options | verbatim |
| ADR-0007:89-93 | `**Message names and versions.**` bullet | ADR-0042 Decision Outcome | brought to the current form: named arguments, `MessageNamespace.COURSES` and the diagnostics exception (ADR-0020), all from `MessageArchitectureTest` and `MessageNamespace`; the one-way sentence and breaks-replay clause verbatim; the payload clause split off |
| ADR-0007:91 | payload clause "the Jackson JSON with the TypeID strings" | ADR-0007 `**Stored form.**` bullet | verbatim clause, with a citation of ADR-0042 for the type name |
| ADR-0007:106-107 | Bad consequence on names | ADR-0042 Consequences | reworded: "every message in Phase 3" became "every new message", because Phase 3 shipped and the rule binds later messages |
| ADR-0007:116-117 | naming half of the `MessageArchitectureTest` confirmation | ADR-0042 Confirmation | brought to the current form (source sets, registry namespace, named arguments); the tag-key half and the `ContractsArchitectureTest` sentence stay in ADR-0007 |
| ADR-0007:148-151 | Pros and Cons of names and versions | ADR-0042 Pros and Cons | verbatim |
| ADR-0007:160-162 | revisit clause "and the message naming only with upcasters in hand" | ADR-0042 More Information | split into the sentence "Revisit the message naming only with upcasters in hand." |
| ADR-0007:157 | Decisions line naming D-03 | ADR-0042 More Information | split: D-03 of Phase 2 moved, the rest of the line stays |
| ADR-0007:85-86 | `compileOnly` metadata dependency clause | ADR-0007 sealed-results bullet | replaced by a citation of ADR-0038, D-44 kept for the placement |
| ADR-0007:144 | Bad bullet "depend on `jackson-annotations` as `compileOnly` metadata" | ADR-0007 `@JsonTypeInfo` pros and cons | replaced by a citation of ADR-0038 |
| ADR-0023:70-71 | last sentence of the Naming (D-19) bullet | ADR-0023 Naming bullet | replaced by a citation of ADR-0042 |
| ADR-0023:123 | one-way consequence for names, fields and versions | ADR-0023 Consequences | split: the fields half stays (D-23), names and versions cite ADR-0042 |
| ADR-0023:135 | naming confirmation | ADR-0042 Confirmation | removed here, stated once in ADR-0042 |
| ADR-0023:168-169 | one-way pointer to ADR-0007 | ADR-0023 More Information | tags pointer keeps its Markdown link to ADR-0007; names and one-way persistence point to ADR-0042 as a plain ID |
| ADR-0023:34-35 | "Phase 2 D-03" in the Context | stays | reason citation |
| ADR-0023:121-122 | naming convention is mostly a convention | stays | D-19's own consequence |

## Citations of ADR-0007 and ADR-0023

Outside the three ADRs and the planning history. Verdicts: (a) the naming rule, to repoint to its owner; (b) an ID, tag,
serialization, catalogue, versioning or golden-file citation that stays; (c) no rule, or a record under ADR-0029 rule 4;
(d) a decision-ID citation that stays valid because the ID moved with its rule.

| File and line | Cites | For | Verdict |
| ------------- | ----- | --- | ------- |
| `docs/adr/0023-event-catalogue-and-versioning.md` lines 70-71, 123, 135, 168-169 | ADR-0007, ADR-0042 | the naming rule and its one-way persistence | (a) done in this item, owner ADR-0042 |
| `.claude/CLAUDE.md:285` | ADR-0007 | `CoursesJsonModule`, serialization (generated line) | (b) stays |
| `.claude/CLAUDE.md:360` | ADR-0023 | golden files of the event pattern (generated line) | (b) stays |
| `.planning/REQUIREMENTS.md:84` | ADR-0007 | IDEM-04, the TypeID codec | (b) stays |
| `.planning/codebase/ARCHITECTURE.md:71` | ADR-0007 | `CoursesJsonModule` | (b) stays |
| `.planning/codebase/ARCHITECTURE.md:208` | ADR-0023 | golden files of the event pattern | (b) stays |
| `.planning/codebase/CONVENTIONS.md:88` | ADR-0007 | the ID value class | (b) stays |
| `.planning/codebase/CONVENTIONS.md:210` | ADR-0023 | golden file per version | (b) stays |
| `.planning/codebase/STRUCTURE.md:189` | ADR-0023 | golden file of a new event | (b) stays |
| `docs/adr/0022-valid-by-construction-command-values.md:122` | ADR-0007 | Jackson wiring | (b) stays |
| `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:11` | ADR-0007 | UUIDv7 entity IDs | (b) stays |
| `docs/adr/0026-one-narrow-decision-model-per-slice.md:168` | ADR-0007 | tags of the identifiers | (b) stays |
| `docs/adr/0039-one-normalisation-for-course-names.md:74` | ADR-0023 | the event that carries the normalised name (D-21) | (b) stays |
| `docs/catalogues/business-rules.md:53` | ADR-0007 | IDEM-04 (generated) | (b) stays |
| `docs/tooling.md:985` | ADR-0007, ADR-0023 | "Event and tag serialization is settled by ADR-0007 and ADR-0023" (the Jackson skill row) | (b) stays |
| `.planning/STATE.md:155` | ADR-0007 | the todo line, still pointing to the pending path | (c) the batch completion updates it |
| `.planning/ROADMAP.md:186`, `.planning/ROADMAP.md:189` | ADR-0023 | plan lines of phase 3 | (c) record |
| `.planning/RETROSPECTIVE.md:77`, `.planning/RETROSPECTIVE.md:126` | ADR-0023, ADR-0007 | history | (c) record |
| `.planning/debug/adrs-lack-aggregate-bridge.md:167` | ADR-0023 | history | (c) record |
| `.planning/debug/coming-from-aggregates-sections-too-technical.md:43`, `:88`, `:170` | ADR-0023 | history | (c) record |
| `.planning/debug/identifiers-not-uuidv7.md` (lines 3, 11, 23, 30, 36, 105, 106, 140) | ADR-0007 | history of the UUIDv7 scope | (c) record |
| `.planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md:49` | ADR-0023 | history | (c) record |
| `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/EventModelPageArchitectureTest.kt:215` | ADR-0007 | fixture string of a Decisions list | (c) fixture |
| `scripts/adr/test-shape-check.sh:161` | ADR-0007 | fixture literal | (c) fixture |
| `docs/event-model/create-course.md:131` | ADR-0023 | Decisions list: the event pattern and golden files | (c) record under ADR-0029 rule 4; none names ADR-0042 |
| `docs/event-model/register-student.md:83`, `:88` | ADR-0007, ADR-0023 | Decisions list: IDs and tags, event pattern | (c) record; none names ADR-0042 |
| `docs/event-model/subscribe-student.md:273` | ADR-0023 | Decisions list: the event pattern | (c) record; none names ADR-0042 |
| `docs/event-model/unsubscribe-student.md:131` | ADR-0023 | Decisions list: the event pattern | (c) record; none names ADR-0042 |
| `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/MessageArchitectureTest.kt:10` | D-03 | the header KDoc: every message names itself explicitly | (d) stays valid, the ID moved with its rule to ADR-0042 |

The four Event Modeling pages name ADR-0007 or ADR-0023 in their Decisions lists for IDs, tags and the event pattern,
all of which those ADRs still own. They name no ADR for the message naming rule, so nothing to repoint (a note, not an
edit).

### Restatements of the naming rule that cite no ADR

| File and line | What it states | Owner of the fix |
| ------------- | -------------- | ---------------- |
| `.planning/codebase/CONVENTIONS.md:192-194` | `@Event`, `@Command`, `@Query` declare namespace, name and version as named arguments | `2026-12-14-make-the-codebase-map-follow-adr-0029.md` (the map is regenerated by `/gsd-map-codebase`) |
| `.claude/CLAUDE.md:186-188` | the generated copy of the same convention | the same todo, through regeneration |
| `docs/tooling.md:111` | `MessageArchitectureTest` as "explicit message names and versions" | `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` |
| `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/MessageArchitectureTest.kt:10-16` | KDoc that states the rule and the one-way persistence | none |
| `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/MessageNamespace.kt:7-10` | KDoc that states the namespaces and the one-way rule | none |
| `.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md:49-50` | spike observation of the stored form | `2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md` |
| `.claude/skills/spike-findings-axon5-dcb-courses/references/axon-server-runtime.md:66` | spike observation of the stored type format | the same todo |

None of these files was edited.

## ADR-0029 review

| ADR | 1. One purpose, one reason to change | 2. Every rule written only here | 3. Every link points to an owner, none back |
| --- | ------------------------------------ | ------------------------------- | ------------------------------------------- |
| ADR-0007 | yes: how an entity ID is represented, tagged and serialized | yes for the item's own rules. D-44 keeps two owners by subject: ADR-0007 the placement of `@JsonTypeInfo`, ADR-0038 the dependency. One copy that predates it: the codebase map and the spike-findings references restate the tag and codec rules, owned by the pending todos | yes: ADR-0038 and ADR-0042 are plain-text reason citations of owners, the existing links to UP records and ADR-0025 stay |
| ADR-0023 | yes: how events are named, shaped, catalogued and versioned | yes: the naming rule and its one-way persistence are cited from ADR-0042, the versioning policy D-23 and the golden files stay here | yes: ADR-0042 as a plain ID, links to ADR-0007 (tags), ADR-0020 and ADR-0022 point to owners |
| ADR-0042 | yes: how every message declares its namespace, name and version, and when they freeze | yes in the records; copies outside them predate this item and stay with the todos above (the codebase map and its generated `.claude/CLAUDE.md` lines, `docs/tooling.md`, the spike-findings references) and with no todo (the KDoc of `MessageArchitectureTest` and `MessageNamespace`). The diagnostics namespace is ADR-0020's, cited by ADR-0042 | yes: it cites ADR-0020 (the owner of the diagnostics namespace) and, in its origin note, ADR-0007 as history; it does not cite ADR-0023, which uses its rule |

The "no" entries of question 2 are findings that predate the item, not verdicts on clarity.

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None.

## Notes for the orchestrator

- `checkAdrs` in this worktree reports exactly `docs/adr: ADR-0040 is missing; numbering runs from 0001 without gaps`
  and the same line for ADR-0041, the gaps that the sibling items 261216-k8z and 261216-k90 fill. This item merges
  before them, so the batch branch shows the same two lines until both merge. The final batch must run
  `mise x -- ./gradlew checkAdrs --console=plain` with an empty `build/reports/governance/adrs.txt`.
- `.planning/STATE.md:155` points to the pending path of the todo until the batch completion updates it.
- The codebase map and the generated `.claude/CLAUDE.md` lines keep their restatement of the naming rule until the
  codebase map is refreshed (`2026-12-14-make-the-codebase-map-follow-adr-0029.md`).
- The two code comments restating the one-way rule (`MessageArchitectureTest.kt:10-16`, `MessageNamespace.kt:7-10`)
  have no owning todo.
- The Event Modeling pages name ADR-0007 and ADR-0023 but not ADR-0042; they cite those records for IDs, tags and the
  event pattern, which stay there.

## Verification

All commands ran from the worktree root on commit `c619b093` (the content of the three ADR commits is the same as at
`599a6ebd`; the todo commit changed only `.planning/todos/`).

| Command | Result | Commit |
| ------- | ------ | ------ |
| `scripts/adr/shape-check.sh docs/adr/0023-event-catalogue-and-versioning.md` | `shape: PASS` | `c619b093` |
| `mise x -- npx --yes prettier@<catalog version> --check` on the three ADRs | `All matched files use Prettier code style!` | `c619b093` |
| `mise x -- ./gradlew checkAdrs --console=plain` | fails by design in this worktree; `build/reports/governance/adrs.txt` holds only `docs/adr: ADR-0040 is missing; numbering runs from 0001 without gaps` and the same line for ADR-0041 (the sibling items 261216-k8z and 261216-k90) | `c619b093` |
| `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | `BUILD SUCCESSFUL` | `c619b093` |
| `mise x -- scripts/lint.sh` | `lint summary: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial` (exit 0) | `c619b093` |
| the content, scope and citation gates of Tasks 1 to 3 (phrase presence and absence, item commits, files outside the declared set, unchanged code, build, tooling, scripts, governance, `docs/tooling.md`, Event Modeling pages, catalogues, codebase map, `.claude`, ADR-0020 and ADR-0038 since f256b067) | all pass | `c619b093` |

No Kotlin or Gradle file changed, so Qodana did not run.

## Self-Check: PASSED

- `docs/adr/0042-explicit-message-names-and-versions.md`: found.
- `.planning/todos/completed/2026-12-14-make-adr-0007-follow-adr-0029.md`: found; the pending path is gone.
- Commits `e28a3191`, `599a6ebd` and `c619b093`: found on the branch (3 commits since the starting commit).
