---
phase: quick-261216-ans
plan: 01
subsystem: docs
tags: [adr, detekt, qodana, adr-0029, documentation]

requires:
  - phase: quick-261214-ssv
    provides: the audit that found a second purpose in ADR-0018
provides:
  - ADR-0035, the detekt rule set and the stale-suppression gate, with the merged detekt and Qodana overlap corpus
  - ADR-0018 reduced to its Qodana decisions, citing ADR-0035
  - the closed todo make-adr-0018-follow-adr-0029 with an Outcome note
affects: [docs/tooling.md repoint task, codebase map task, build-logic comment in build.gradle.kts]

actuals:
  tokens: 25000
  tasks: 3
  commits: 3
plan_head_before: 4cfa74a83a0752f078d637a60b10ce1e176dfaab
plan_head_after: 0a60b2f5f2b08e673d0d8698beb787204d406394
commits: 3

tech-stack:
  added: []
  patterns: [one ADR per purpose, reason citations between records]

key-files:
  created:
    - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
  modified:
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - .planning/todos/completed/2026-12-14-make-adr-0018-follow-adr-0029.md

key-decisions:
  - "The overlap corpus belongs to ADR-0035, not ADR-0018"
  - "The settings schema and the exclude-list pin stay in ADR-0018; no separate ADR for the build-logic compiler flag"

requirements-completed: [DOC-03]

duration: 35min
completed: 2026-12-16
status: complete
---

# Phase quick-261216-ans Plan 01: Make ADR-0018 follow ADR-0029 Summary

**ADR-0018 now decides only Qodana (381 lines, was 765), and the detekt rule set, the compiler-duplicate rules, the
overlap corpus with Qodana and the stale-suppression gate are stated once in the new ADR-0035.**

## Performance

- **Duration:** about 35 min
- **Started:** about 2026-12-16T00:45:00Z
- **Completed:** 2026-12-16T01:25:00Z
- **Tasks:** 3
- **Files modified:** 3 (one created, two changed, plus the todo move)

## Accomplishments

- ADR-0035 follows the ADR template in its six level-2 sections. Decision Outcome holds Active rules, Rules that repeat
  compiler warnings, Overlap with Qodana, Stale suppressions, Consequences and Confirmation. More Information holds the
  origin, the revisit criteria and the corpus: 41 duplicate rows (51 rules), 10 partial rows (11 rules), 10 rule-set
  rows (80 detekt-only rules, grouped by the rule sets of detekt 2.0.0-alpha.7), the Qodana-only inspections and the
  corpus notes.
- ADR-0018 keeps lines 1-230 of 39501581 word for word, the Gradle version freshness and pinned settings schema sections
  word for word, and the pinned `qodana.yaml` exclude list with the date lead "Amendment of 2026-11-28 (author
  decision): " and a Qodana-only confirmation. One new More Information bullet cites ADR-0035. Its date is 2026-12-16.
- The todo sits in `.planning/todos/completed/` with an Outcome note, and the pending copy is gone.
- Every count was checked against data, not copied: the rule set of each of the 80 detekt-only rules was read from the
  `default-detekt-config.yml` of the `detekt-core` 2.0.0-alpha.7 jar and gives exactly comments 6, complexity 7,
  coroutines 2, empty-blocks 4, exceptions 11, naming 3, performance 2, potential-bugs 9, standard-library 15 and style
  21, so no count had to be forced.

## Verdict: where the overlap corpus belongs

It went to ADR-0035, with its policy, the two-id suppression rule, the contradiction check, the tables and the
Qodana-only paragraph. Reasons:

- Every table row is keyed by an active detekt rule, and the totals (51 + 11 + 80) equal the active detekt rule count,
  142.
- The corpus grew by 17 probes because of the detekt upgrade, and it is re-run when the detekt version changes.
- The policy decides detekt's configuration (no rule switched off for overlap, a narrow `ignoreAnnotated` for a
  framework-invoked member) and which tool's id a suppression uses.
- Left in ADR-0018, every detekt release would change the Qodana ADR again, which is the failure rule 1 of ADR-0029
  removes. The Qodana side keeps its own rule in ADR-0018 (the pinned exclude list holds paths whose findings are
  expected, and no check that another tool owns), and ADR-0018's new bullet says that a change of the Qodana image also
  re-runs the corpus of ADR-0035.

## Passage map

Line ranges are those of ADR-0018 at commit 39501581.

| Range at 39501581 | Content                                                                | New place                                                                                                                          |
| ----------------- | ---------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------- |
| 1-230             | Qodana decision and the first two More Information bullets             | stays in ADR-0018 word for word (date line changed)                                                                                |
| 232-247           | stale-suppression amendment                                            | ADR-0035 Stale suppressions, Consequences, Confirmation, Pros and Cons (reproduce detekt's handling)                               |
| 249-261           | overlap policy, rejected wholesale de-duplication                      | ADR-0035 Overlap with Qodana, Considered Options, Pros and Cons (de-duplicate wholesale)                                           |
| 262-266           | suppression ids                                                        | ADR-0035 Overlap with Qodana; the shared-id sentence also in Stale suppressions                                                    |
| 267-278           | contradiction check                                                    | ADR-0035 Overlap with Qodana                                                                                                       |
| 280-297           | compiler-duplicate probe, first matrix                                 | ADR-0035 Rules that repeat compiler warnings (merged matrix)                                                                       |
| 299-305           | pinned `qodana.yaml` exclude list                                      | stays in ADR-0018 with a date lead                                                                                                 |
| 307-310           | confirmation of the overlap amendment                                  | Qodana half stays in ADR-0018; corpus half in ADR-0035 Confirmation; revisit sentence in ADR-0035 More Information                 |
| 312-315           | verdict legend                                                         | ADR-0035 Duplicates                                                                                                                |
| 316-350           | 32 duplicate rows                                                      | ADR-0035 Duplicates (41 rows with the nine of 2026-12-07)                                                                          |
| 352-365           | 10 partial rows                                                        | ADR-0035 Partial or disjoint overlaps (two pointers renamed)                                                                       |
| 367-381           | 72 detekt-only rules                                                   | ADR-0035 Rules that only detekt has (regrouped by alpha.7 rule sets)                                                               |
| 383-390           | Qodana-only inspections                                                | ADR-0035 Qodana-only inspections (no longer names the unused-import inspection)                                                    |
| 392-404           | build-logic compiler flag                                              | ADR-0035 Rules that repeat compiler warnings                                                                                       |
| 406-422           | `kotlin-dsl` language-version observation                              | ADR-0035 Rules that repeat compiler warnings                                                                                       |
| 424-445           | second matrix and its notes                                            | ADR-0035 merged matrix and notes                                                                                                   |
| 447-453           | rejected language-version raise                                        | ADR-0035 Considered Options, Pros and Cons                                                                                         |
| 455-471           | per-rule outcome, limits UP-0016 and UP-0017                           | ADR-0035 Rules that repeat compiler warnings                                                                                       |
| 473-481           | revisit, confirmation                                                  | ADR-0035 More Information, Confirmation                                                                                            |
| 483-542           | Gradle version freshness                                               | stays in ADR-0018 word for word                                                                                                    |
| 544-614           | pinned Claude Code settings schema                                     | stays in ADR-0018 word for word                                                                                                    |
| 616-662           | detekt 2.0.0-alpha.7, decisions CD-1 to CD-4, inactive rules           | ADR-0035 Active rules (CD-1 loosening reasons in Pros and Cons)                                                                    |
| 664-733           | corpus method, nine new duplicate rows, eight detekt-only rows, notes  | ADR-0035 Overlap with Qodana (method), Duplicates, Rules that only detekt has, Corpus notes                                        |
| 735-744           | alpha.6 to alpha.7 rule-set mapping                                    | left out as history (tables use the alpha.7 sets); remains in ADR-0018 at 39501581                                                 |
| 748-753           | catalogue parser, alpha.7 has no unused-suppression rule               | ADR-0035 Stale suppressions                                                                                                        |
| 753-756           | UP-0016 and UP-0017 re-verified with alpha.7                           | ADR-0035 Rules that repeat compiler warnings                                                                                       |
| 758-765           | evidence, revisit condition, confirmation                              | ADR-0035 Overlap with Qodana (evidence paths), More Information, Confirmation                                                      |

## History left out

Each item remains in ADR-0018 at 39501581 and in the SUMMARYs of quick tasks 261128-j6u, 261128-m4x, 261128-ol9 and
261207-d05:

- The trigger of the alpha.7 move: Renovate pull request 86, the renamed `classpath` to `libraries` property of the
  detekt task, and the rise of the count from 125 to 142 with the 119 defaults of alpha.6.
- The lines 735-746 narrative: the 33 moved rules with the 17 named, the 14 inactive moved rules, and the statement
  that the tables keep alpha.6 names as history.
- The report-processor key of alpha.6 that is gone.
- The first probe's build-logic row without the flag, the statement that build-logic did not set the flag, and the
  introduction of the build-logic section that described the state before the change.
- The "expected by the plan" framing of the corpus observations, "at HEAD" wording, and the old module name
  `tooling/architecture` of the probe suppression (now "a module").
- The detail that the stale-suppression task sets `libraries`.

## Citation inventory (places that cite ADR-0018)

Command: `git grep -n -E 'ADR-0018|0018-qodana' -- . ':!docs/adr/0018-*' ':!docs/adr/0035-*'`. No file was edited.

**Group a. Cites ADR-0018 for a moved rule; a later task repoints it to ADR-0035.**

| File and lines                                                                  | Cites ADR-0018 for                                                                                               | Repoint to                                                                    |
| ------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------- |
| `build-logic/build.gradle.kts` 24-28                                            | build-logic warnings as errors, detekt as the gate for three constructs                                          | ADR-0035 (a comment on the line it sits on; a Kotlin file, so a code task)    |
| `docs/tooling.md` 159-162, anchor `#duplicates-the-same-defect-in-both-tools-42-rules` | the overlap listed rule by rule. Anchor no longer resolves.                                                | `adr/0035-detekt-rule-set-and-stale-suppression-gate.md#duplicates-the-same-defect-in-both-tools-51-rules` |
| `docs/tooling.md` 163-165, anchor `#detekt-200-alpha7`                          | the corpus re-run for alpha.7. Anchor no longer resolves.                                                        | `adr/0035-detekt-rule-set-and-stale-suppression-gate.md#active-rules` (or `#overlap-with-qodana`) |
| `docs/tooling.md` 166-171, anchor `#compiler-warnings-in-build-logic`           | the compiler-duplicate rules and the probe matrix. Anchor no longer resolves.                                    | `adr/0035-detekt-rule-set-and-stale-suppression-gate.md#rules-that-repeat-compiler-warnings` |
| `docs/tooling.md` 295-296                                                       | the overlap is not excluded on the Qodana side                                                                   | ADR-0035 (Overlap with Qodana, "No Qodana inspection is excluded")            |
| `.planning/codebase/STACK.md` 15                                                | `build-logic` at the `kotlin-dsl` language level 2.2 (a generated codebase-map file)                             | ADR-0035                                                                      |
| `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md` 43-44 | line 44 cites the two-id rule, which moved to ADR-0035; line 43 cites the exclude pin, which stays but whose line numbers changed (now 238-244) | ADR-0035 (line 44); refresh the range (line 43) |

**Group b. Records that cite ADR-0018 as a reason; they stay as history.**

- `docs/upstream/0016-detekt-compiler-plugins.md` 27 (the `kotlin-dsl` language level, now in ADR-0035).
- `.planning/RETROSPECTIVE.md` 120 cites ADR-0018 for the quality gates (zero Qodana problems), a rule that stays, so it
  needs no change.
- The resolved debug sessions, the completed todos, the quick tasks and the phase artifacts: 3 debug sessions, 3
  completed todos, 33 quick-task files and 14 phase files at HEAD. List with
  `git grep -l -E 'ADR-0018|0018-qodana' -- .planning/debug .planning/todos/completed .planning/quick .planning/phases`.

**Group c. Cites ADR-0018 for a rule that stays.** `.qodana/axon-plugin.properties`, `.qodana/entry-points.xml`,
`.qodana/profiles/courses.xml`, `qodana.yaml`, `renovate.json5`, `scripts/governance/check-pr.sh`,
`governance/governed-paths.txt` 267, `config/json-schemas/claude-code-settings.properties`,
`build-logic/src/functionalTest/.../QodanaProfileCheckFunctionalTest.kt`, `build-logic/src/main/kotlin/courses.governance.gradle.kts`
(188-201), `QodanaProfileCheck.kt`, `docs/adr/0004-gsd-configuration.md` 257 and 330, the remaining `docs/tooling.md`
lines (65, 239, 261, 1167), `.claude/CLAUDE.md` 166, `.planning/codebase/CONVENTIONS.md` 138 and `STACK.md` 126,
`.planning/PROJECT.md` 146 and 151, `.planning/ROADMAP.md` 234, `.planning/STATE.md` 164 and 242.

**Unclassified hits:** none. `.planning/quick-batches/261216-ann/BATCH.json` 76 and the pending todo itself (now moved)
name ADR-0018 as the subject of this task.

## ADR-0029 review question

**ADR-0018, as it is now.**

1. One-sentence purpose, one reason to change: yes. It decides which inspections the Qodana gate runs and how its
   inputs are pinned (profile, Spring entry points, Axon Framework plugin, exclude list, the `LatestMinorVersion`
   switch, the settings schema).
2. Every rule written only here: no, and the cause predates this task. `docs/tooling.md` (lines 199-212 and 289-296)
   restates the Qodana profile and exclude rules, which belongs to
   `.planning/todos/pending/2026-12-14-make-docs-tooling-md-follow-adr-0029.md`, and
   `.planning/codebase/CONVENTIONS.md` (lines 148-154) to
   `.planning/todos/pending/2026-12-14-make-the-codebase-map-follow-adr-0029.md`. ADR-0018 itself copies no rule from an
   owner. The kept Gradle freshness sentence "`checkStaleSuppressions` is unaffected, because it checks detekt ids only"
   mentions a moved part as an ordinary plain-text citation; it stays because the item keeps that section word for word.
3. Every link points to an owner, none back: yes. The new links are a reason citation to ADR-0035 and to ADR-0029, both
   records, and ADR-0035 links back as a record citing a record, which the check does not read.

**ADR-0035.**

1. One-sentence purpose, one reason to change: yes. It decides which detekt rules run and how a detekt suppression is
   kept honest, and it changes when detekt, its configuration or a compilation it relies on changes. The corpus also
   re-runs when the Qodana image changes, but every row is keyed by a detekt rule, so the reason to change stays detekt.
2. Every rule written only here: no, for copies in other artifacts that predate this task:
   `docs/tooling.md` (lines 157-171 and 301-313) belongs to the tooling-page todo above, and
   `.planning/codebase/CONVENTIONS.md` (lines 148-154) to the codebase-map todo above. ADR-0035 restates `INFRA-12` and
   D-27 only as citations of their owners.
3. Every link points to an owner, none back: yes. Its links go to ADR-0018, ADR-0026, ADR-0029 and the two UP records,
   all records.

`scripts/adr/shape-check.sh` reports four failures for ADR-0035 because it checks for the optional "Coming from
aggregates" subsection, which the template says a tooling decision leaves out (the plan fixes this too). It is not part of
the gates of the plan or of `scripts/lint.sh`.

## Task Commits

1. **Task 1: ADR-0035 with the stale-suppression gate and the compiler-duplicate rules, cited from ADR-0018** - `a1922f15` (docs)
2. **Task 2: active rules, overlap with Qodana and corpus moved, ADR-0018 left with Qodana only** - `f807cba0` (docs)
3. **Task 3: todo closed with its Outcome note** - `0a60b2f5` (docs)

**Plan metadata:** not committed by the executor; the orchestrator commits this SUMMARY.

## Files Created/Modified

- `docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md` - the new ADR (469 lines)
- `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md` - Qodana decisions only, date 2026-12-16, 381 lines
- `.planning/todos/completed/2026-12-14-make-adr-0018-follow-adr-0029.md` - the closed todo with `## Outcome`

## Decisions Made

- The overlap corpus goes to ADR-0035 (reasons above).
- To state each reason once, the rejected loosenings of CD-1 and the costs of the wholesale de-duplication sit in Pros
  and Cons of the Options, and the reasons for the three inactive rules sit in Active rules, where they are the outcome.
- The audit's suggestion of separate ADRs for the settings schema and the build-logic compiler flag was not followed:
  the schema is the `JsonSchemaCompliance` Qodana inspection, and the flag has one recorded consequence, the verdict on
  the four detekt rules.

## Deviations from Plan

None - plan executed exactly as written.

Two notes that are not deviations:

- The Task 3 gate compares `git diff --name-only 39501581 HEAD` with four paths, including the deleted pending todo.
  Git collapses the move into one renamed path, so that list has three entries (the completed todo, ADR-0018 and
  ADR-0035) and no code, config or other document changed. I judged the changed-file set by `git diff --name-status` and
  checked the same condition, so no check was relaxed.
- In the isolated worktree `checkAdrs` reports exactly ADR-0030 to ADR-0034 as missing, as planned. It passes on main
  only when the sibling items of the batch (which add ADR-0030 to ADR-0034) have merged.

## Issues Encountered

None.

## Known Stubs

None.

## Threat Flags

None. The change touches only Markdown records.

## Verification

| Command                                                                                                           | Result                                                                                                  | Commit     |
| ----------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------- | ---------- |
| the positive and exact-structure gates of Task 1 and Task 2 (shell checks of headings, counts, tables, 1-230 and 483-614 equality with 39501581) | all pass (41 duplicate rows, 10 partial rows, 80 detekt-only rules, 15 kept ADR-0018 headings, 0 tables) | `f807cba0` |
| `mise x -- ./gradlew checkAdrs --console=plain`                                                                   | reports exactly ADR-0030 to ADR-0034 missing and nothing else (expected in the isolated worktree)       | `0a60b2f5` |
| `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest spotlessCheck --console=plain` | BUILD SUCCESSFUL                                                                                      | `0a60b2f5` |
| `mise x -- scripts/lint.sh`                                                                                       | 14 steps, 14 passed, 0 failed, 0 skipped                                                                | `0a60b2f5` |
| `git status --short` after the last commit                                                                        | clean                                                                                                   | `0a60b2f5` |

Qodana did not run: no Kotlin or Gradle file changed. No code, `config/detekt/**`, `docs/tooling.md`, other ADR or
`.planning/STATE.md` changed.

## Self-Check: PASSED

- `docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md`: FOUND
- `docs/adr/0018-qodana-profile-and-axon-framework-plugin.md`: FOUND
- `.planning/todos/completed/2026-12-14-make-adr-0018-follow-adr-0029.md`: FOUND
- Commits `a1922f15`, `f807cba0` and `0a60b2f5`: FOUND in `git log`
