---
phase: quick-261216-doc
plan: 01
subsystem: docs
tags: [adr, adr-0029, contracts, dependency-policy]
requires:
  - phase: ADR-0029
    provides: the four rules and the review question that this split applies to ADR-0009
provides:
  - ADR-0038, the framework policy of the contracts modules, split out of ADR-0009 in its current form
  - ADR-0009 narrowed to the repository layout, the project naming and the contracts split
affects: [codebase map, docs/tooling.md, ADR-0007, spike-findings skill]
actuals:
  tokens: 1550
  tasks: 3
  commits: 3
tech-stack:
  added: []
  patterns: [one ADR per reason to change, reason citations as plain-text IDs]
key-files:
  created:
    - docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md
    - .planning/todos/completed/2026-12-14-make-adr-0009-follow-adr-0029.md
  modified:
    - docs/adr/0009-repository-layout-and-project-naming.md
key-decisions:
  - "ADR-0038 owns the metadata-only rule of the contracts; ADR-0009 keeps the layout, the flat names and D-02 and D-43"
  - "The two records cite each other by plain-text ID only, never by Markdown link"
requirements-completed: []
duration: about 25 min
completed: 2026-12-16
status: complete
plan_head_before: bfa064355c10ea14c129ac79791f951b25cdc6d4
plan_head_after: 2fe39892f8cca304131c0294f1dac4e3c3018314
commits: 3
---

# Phase quick-261216-doc Plan 01: Make ADR-0009 follow ADR-0029 Summary

**The framework policy of the contracts (Axon and Jackson only as `compileOnly` annotations, D-04 and D-44 of Phase 2) now lives in ADR-0038; ADR-0009 decides only the backend layout, the flat project names and the contracts split by message kind.**

## Performance

- **Tasks:** 3 of 3
- **Files:** 2 ADRs changed (one new), 1 todo moved to `completed/`, this SUMMARY
- **Commits:** `14aed502` (Task 1), `2249492d` (Task 2), `2fe39892` (Task 3, the todo)

## Accomplishments

- ADR-0038 states the rule once: the libraries are `compileOnly` dependencies, so a contracts module has no framework
  at runtime; Spring is banned in every source set; Axon and Jackson imports are restricted to the annotation packages in
  `src/main`; a contracts build script declares an Axon or Jackson library only as `compileOnly`, `testImplementation`
  or `testRuntimeOnly`. It carries the driver, the option, the consequences (the test-scope allowance included), the
  confirmation, the pros and cons, the acceptance of 2026-11-23 and the revisit criterion.
- ADR-0009 keeps every layout rule, the flat names, the contracts split (D-02), the command service as a library
  (D-43), the amendment of 2026-12-05 and the revisit criterion for the flat names. It cites ADR-0038 at the D-02
  bullet and in a dated update note, and no line before its More Information names D-04 or D-44.
- The code matched the moved text before the move (Task 1, step 1): `ContractsArchitectureTest` and the four contracts
  build scripts say what the rule bullet and the confirmation said, so no decision changed.
- The todo is closed with an Outcome note.

## Decisions

The planning decisions applied as written:

- New record `docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md`, title
  `# ADR-0038: The contracts carry framework annotations as metadata only`, `status: "accepted"`, `date` the execution
  day (2026-12-16), `decision-makers: ["repository author"]`, no aggregate subsection, no template comment, no
  optional empty keys.
- ADR-0009 keeps its file name and title; its `date` is 2026-12-16.
- Plain-text IDs only between the two records; ADR-0038 does not name ADR-0007.
- The one reworded clause of the rule bullet ("and the author accepted its scope when it was written" became "with
  this scope") and the acceptance bullet with its date moved to More Information of ADR-0038.
- The todo moved with `git mv` and a plain `git commit`, not `gsd-tools query commit` (UP-0033).
- The starting commit of Task 1 is `bfa064355c10ea14c129ac79791f951b25cdc6d4` (the batch base `639cfc95` plus the plan
  commit), the same as `plan_head_before`.

One small choice made while writing: the Context of ADR-0038 says that Jackson reads "from an annotation which case of a
sealed command result it is", so a reader who never met `@JsonTypeInfo` knows why Jackson appears at all.

## Move map

Lines are those of `docs/adr/0009-repository-layout-and-project-naming.md` at `639cfc95`.

| ADR-0009 passage (line) | Destination | Form |
| --- | --- | --- |
| 16 "Four questions followed" | ADR-0009 "Three questions followed" | reworded, one question left |
| 20 question "How much framework may a contracts module carry?" | ADR-0038 Context, last sentence | reworded as a statement of the question |
| 28 driver "The contracts are shared by every service and by the BFF" | ADR-0038 Decision Drivers | verbatim |
| 47-48 option bullet (`compileOnly` metadata versus pure Kotlin versus spike) | ADR-0038 Considered Options | verbatim, rewrapped at 120 columns |
| 54-56 chosen-option sentence, "annotation-only framework use" | ADR-0009 sentence without that phrase; ADR-0038 has its own chosen-option sentence | split; the new ADR-0038 sentence is reasoned from the moved pros and cons |
| 83-85 D-02 bullet | ADR-0009, one sentence added: "Which framework a contracts module may carry is decided in ADR-0038." | kept, extended |
| 86-91 rule bullet "Metadata only (D-04, D-44)" | ADR-0038 Decision Outcome | verbatim, except "and the author accepted its scope when it was written" became "with this scope" (the acceptance keeps its date under More Information); rewrapped |
| 174-175 Good consequence (a consumer receives annotations and nothing else) | ADR-0038 Consequences | verbatim, rewrapped |
| 177-180 Bad consequence (looser than the strictest reading, test scope, vector test) | ADR-0038 Consequences | verbatim, rewrapped |
| 193-195 confirmation of `ContractsArchitectureTest` | import and configuration checks to ADR-0038 Confirmation; "exactly the four contracts modules have a build script" stays in ADR-0009 | split; both halves reworded to name only their own check |
| 256-261 section "`compileOnly` annotations" | ADR-0038 Pros and Cons of the Options | verbatim |
| 272 Decisions line "D-01, D-02, D-04, D-43, D-44" | ADR-0009 "D-01 (amends Phase 1 D-03), D-02, D-43."; ADR-0038 "D-04 and D-44 of Phase 2. Requirement: INFRA-02." | split; INFRA-02 is new in ADR-0038 (the header KDoc of `ContractsArchitectureTest` cites it) |
| 273-275 acceptance of 2026-11-23 | ADR-0038 More Information | verbatim |
| 280-283 revisit criterion, clause "and tighten the test-scope allowance ..." | ADR-0038 More Information, a sentence of its own | reworded into an imperative sentence; the flat-names part stays in ADR-0009 and ends with a full stop |
| front matter `date` | ADR-0009 `2026-12-16` | updated with the dated note |
| (new) update note | ADR-0009 More Information, last bullet; ADR-0038 More Information, first bullet | new, each names the other record by plain ID |

Not moved, deliberately: lines 58-63 (layout), 64-82 (flat names), 92-94 (D-43), 96-168 (amendment of 2026-12-05), the
Pros and Cons of the layout options, line 276-279 (amendment note) and line 285 (the `[empty-projects]` link).

## ADR-0029 review

The three questions of the Confirmation section of ADR-0029.

| Question | ADR-0009 | ADR-0038 |
| --- | --- | --- |
| 1. Purpose in one sentence, one reason to change? | Yes: where the backend code lives, how its projects are named and how its contracts are split by message kind; it changes for layout reasons. | Yes: how much framework a contracts module may carry; it changes for dependency-policy reasons. |
| 2. Every rule written only here, copied from no owner and by no other artifact? | No, and it predates the split: the codebase map restates the D-02 dependency rule and the `projectDir` mapping while citing ADR-0009 (`.planning/codebase/STRUCTURE.md:208`, `.planning/codebase/CONVENTIONS.md:53`). The record itself states each rule once. Owner: the todo `2026-12-14-make-the-codebase-map-follow-adr-0029.md`. | No, and it predates the split: the moved policy is restated in the codebase map, `docs/tooling.md:110`, ADR-0007 and the spike-findings reference (second table below). The record itself states each rule once. Owners: see the second table. D-44 has two owners by subject: ADR-0007 for the placement of `@JsonTypeInfo` on the sealed results, ADR-0038 for the `compileOnly` dependency. |
| 3. Every link points to the owner of something it uses, none back to a user or only mentioning another artifact? | Yes: the one new pointer, at the D-02 bullet, names the owner of the framework policy that the module split uses; the update note is a dated reason citation. No Markdown link was added. | Yes: ADR-0038 names ADR-0009 once as the owner of the contracts modules it applies to and once in its origin note; it does not name ADR-0007, which uses the policy. The two records cite each other by plain ID, which ADR-0029 (rule 4) treats as reason citations, not dependencies. |

A "no" here is a finding, never a verdict on clarity.

## Citations of ADR-0009

`git grep -n -e 'ADR-0009' -e '0009-repository-layout'` outside ADR-0009, ADR-0038, `.planning/todos`,
`.planning/quick`, `.planning/phases` and `.planning/quick-batches`, at the final commit.

Verdicts: (a) the moved policy, to repoint to ADR-0038 by its owner; (b) a layout, naming or D-02 citation that stays;
(c) no rule, a record or fixture; (d) a decision-ID citation that stays valid because the ID moved with its rule; (e) a
different decision that shares the ID.

| File and line | Cites | Lives now in | Verdict and owner |
| --- | --- | --- | --- |
| `.claude/CLAUDE.md:298` | "Contracts are framework-free at runtime (ADR-0009 D-04, D-44)" | ADR-0038 | (a) generated line, its source is `.planning/codebase/ARCHITECTURE.md:87` (ADR-0028); repointed when the codebase map is refreshed |
| `.planning/codebase/ARCHITECTURE.md:87` | the same sentence | ADR-0038 | (a) regenerated by `/gsd-map-codebase`; the todo `2026-12-14-make-the-codebase-map-follow-adr-0029.md` |
| `docs/adr/0007-kotlin-ids-tags-and-serialization.md:25` | "The contracts modules carry no framework at runtime (ADR-0009)" | ADR-0038 | (a) a record; no pending todo covers it (see the notes) |
| `docs/adr/0007-kotlin-ids-tags-and-serialization.md:118` | "contracts except as annotations (ADR-0009)" | ADR-0038 | (a) a record; no pending todo covers it |
| `.planning/codebase/CONVENTIONS.md:53` | `projectDir` mapping (ADR-0009) | ADR-0009 | (b) layout, stays |
| `.planning/codebase/STRUCTURE.md:13` | backend layout (ADR-0009) | ADR-0009 | (b) layout, stays |
| `.planning/codebase/STRUCTURE.md:57` | planned backend directories (ADR-0009) | ADR-0009 | (b) layout, stays |
| `.planning/codebase/STRUCTURE.md:208` | "never on events (ADR-0009 D-02)" | ADR-0009 | (b) D-02, stays |
| `docs/adr/0025-uuidv7-identifiers-from-one-generator.md:307` | "the module layout of ADR-0009" | ADR-0009 | (b) layout, stays |
| `.planning/STATE.md:158` | the todo line, path under `pending/` | the todo is now in `completed/` | (c) the batch completion updates it |
| `.planning/STATE.md:334` | quick task 261205-cel | no rule | (c) planning history, stays |
| `.planning/STATE.md:335` | quick task 261205-dbi | no rule | (c) planning history, stays |
| `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheckFunctionalTest.kt:121` | fixture string "superseded by ADR-0009" | no rule | (c) fixture, names ADR number 0009 only |
| `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/AdrCheckFunctionalTest.kt:127` | fixture message about `docs/adr/0009-<slug>.md` | no rule | (c) fixture |

Planning records that name ADR-0009 stay as they are (ADR-0029, rule 4): `.planning/quick/` 9 files with 103 lines
(`261127-d2o`, `261205-cel`, `261205-dbi`, `261205-k9d`, `261215-i6j`, `261216-anr`), `.planning/phases/` 4 files with 14
lines (`02-19-PLAN.md`, `02-23-PLAN.md`, `02-23-SUMMARY.md`, `03-28-PLAN.md`) and `.planning/todos/completed/` 2 files with
10 lines, besides this item's own plan and the closed todo.

Decision-ID citations in the backend (`git grep -n -w -e 'D-04' -e 'D-44' -- backend`). The Phase 2 IDs move with their
rule, so no file needs a change.

| File and line | IDs | Verdict |
| --- | --- | --- |
| `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContractsArchitectureTest.kt:15` | D-04, D-44 | (d) Phase 2, both IDs |
| `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContractsArchitectureTest.kt:91` | D-04, D-44 | (d) Phase 2, both IDs |
| `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt:39` | D-04 | (d) Phase 2, D-04 |
| `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt:49` | D-44 | (d) Phase 2, D-44 |
| `backend/contracts/commands/build.gradle.kts:7` | D-04, D-44 | (d) Phase 2, both IDs |
| `backend/contracts/events/build.gradle.kts:6` | D-04 | (d) Phase 2, D-04 |
| `backend/contracts/queries/build.gradle.kts:7` | D-04 (and D-02) | (d) Phase 2, D-04 |
| `backend/contracts/queries/build.gradle.kts:8` | D-44 | (d) Phase 2, D-44 |
| `backend/serialization-jackson/build.gradle.kts:9` | D-44 (and D-02) | (d) Phase 2, D-44 |
| `backend/serialization-jackson/build.gradle.kts:15` | D-04 (and D-23) | (d) Phase 2, D-04 |
| `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGenerator.kt:16` | "Phase 2 D-04" | (d) Phase 2, D-04 |
| `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt:60` | D-04 | (e) Phase 3, the decision reference of the capture (read in context) |
| `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceProvider.kt:11` | D-04 | (e) Phase 3, the decision reference |
| `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceProviderTest.kt:16` | D-04 | (e) Phase 3, the decision reference |
| `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt:37` | D-02, D-04 | (e) Phase 3, the decision reference |

ADR-0025 cites "Phase 2 D-04" on lines 29, 37, 50 and 272 (D-04 only), a valid decision-ID citation of the kernel
staying free of Axon (d).

Restatements of the moved policy that cite no ADR (copies under ADR-0029 rule 2), each with its owner:

| File and line | What it restates | Owner |
| --- | --- | --- |
| `.planning/codebase/ARCHITECTURE.md:102` | the contracts depend on Axon and Jackson annotations as `compileOnly` | `2026-12-14-make-the-codebase-map-follow-adr-0029.md`; the map is regenerated, so a hand edit does not last |
| `.planning/codebase/CONVENTIONS.md:169-171` | the import and configuration rule of the contracts | the same codebase-map todo |
| `.planning/codebase/STACK.md:146` | the contracts take Axon and Jackson `compileOnly` | the same codebase-map todo |
| `.planning/codebase/TESTING.md:307` | the contracts carry Axon only as `compileOnly` (a testing hint about reading contract annotations by reflection) | the same codebase-map todo |
| `docs/tooling.md:110` | a mention of `ContractsArchitectureTest` as "no framework logic in the contracts" | `2026-12-14-make-docs-tooling-md-follow-adr-0029.md` |
| `docs/adr/0007-kotlin-ids-tags-and-serialization.md:85-86` | the `compileOnly` half of D-44 | none: the ADR-0007 todo covers message naming only |
| `docs/adr/0007-kotlin-ids-tags-and-serialization.md:144` | the `compileOnly` dependency as a bad consequence | none, same reason |
| `.claude/skills/spike-findings-axon5-dcb-courses/references/kotlin-ids-tags-serialization.md:54` | "Contracts need no Jackson dependency", a spike-era statement that D-44 superseded | `2026-12-14-make-the-spike-findings-skill-follow-adr-0029.md` |

## Deviations from Plan

None - plan executed exactly as written.

## Issues Encountered

None. `checkAdrs` in this worktree reports exactly the gaps of the sibling items (ADR-0036 and ADR-0037), as planned.

## Notes for the orchestrator

- `checkAdrs` in this worktree reports exactly `docs/adr: ADR-0036 is missing; numbering runs from 0001 without gaps`
  and the same line for ADR-0037, the records of the sibling items 261216-doa and 261216-dob. The merged batch must
  run `mise x -- ./gradlew checkAdrs --console=plain` and find `build/reports/governance/adrs.txt` empty.
- `.planning/STATE.md:158` still points to `.planning/todos/pending/2026-12-14-make-adr-0009-follow-adr-0029.md`; the
  batch completion updates it to the `completed/` path.
- ADR-0007 lines 25 and 118 cite ADR-0009 for the contracts framework policy, and lines 85-86 and 144 restate its
  `compileOnly` half. No pending todo names them: `2026-12-14-make-adr-0007-follow-adr-0029.md` covers message naming
  only. The ADR-0007 todo should take them, or a new todo should.
- `.planning/codebase/ARCHITECTURE.md:87` and the generated line `.claude/CLAUDE.md:298` keep the old citation until the
  codebase map is refreshed.
- The sibling worktrees `261216-doa` and `261216-dob` create ADR-0036 and ADR-0037; ADR-0038 takes the next number on
  the assumption that they merge, as the plan says. Nothing in ADR-0038 names those numbers.

## Next Phase Readiness

Quick task, no next plan. After the batch merges: refresh the codebase map and the generated `CLAUDE.md` section, and
add the two ADR-0007 lines to a todo.

## Verification

Commands ran from the worktree root through `mise x --` unless noted, on the committed tree at the last item commit
`2fe39892` (the todo commit changes only the todo, not the ADRs).

- `mise x -- npx --yes prettier@3.10.2 --check docs/adr/0009-repository-layout-and-project-naming.md docs/adr/0038-contracts-carry-framework-annotations-as-metadata-only.md`
  (3.10.2 is the catalogue version): "All matched files use Prettier code style!", on `2fe39892`.
- `mise x -- ./gradlew checkAdrs --console=plain`: fails as planned, and `build/reports/governance/adrs.txt` holds exactly
  the two lines `docs/adr: ADR-0036 is missing; ...` and `docs/adr: ADR-0037 is missing; ...` (the sibling items), on
  `2fe39892`.
- `mise x -- ./gradlew spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`:
  `BUILD SUCCESSFUL in 4s` (14 executed, 15 from cache, 12 up to date), on `2fe39892`.
- `mise x -- scripts/lint.sh`: 14 steps, 14 passed, 0 failed, 0 skipped, 0 partial, on `2fe39892` (the SUMMARY was
  untracked, so the `eol` step saw a clean tracked tree). The four docs steps (`vale`, `typos`, `link-cycles`,
  `latin-script`) also passed on `14aed502` and `2249492d`.
- The scope and content gate of Task 3 (todo moved, SUMMARY sections and every citation listed, item commits touch only
  the declared files, no change to `backend`, `build-logic`, `docs/tooling.md`, ADR-0007, ADR-0025 or the codebase map
  since `639cfc95`): `CONTENT-GATE-OK`, on `2fe39892`.
- Qodana did not run: no Kotlin or Gradle file changed.

## Self-Check: PASSED

Created files exist (ADR-0038, the closed todo); commits 14aed502, 2249492d and 2fe39892 are ancestors of HEAD.
