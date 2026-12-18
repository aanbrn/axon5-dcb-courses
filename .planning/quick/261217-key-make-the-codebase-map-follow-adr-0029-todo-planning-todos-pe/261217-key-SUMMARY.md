---
phase: quick-261217-key
plan: 01
subsystem: docs
tags: [codebase-map, adr-0029, adr-0004, adr-0043, mapper-skill, citations]
requires:
  - phase: quick-261217-kez
    provides: ADR-0029 citations in the spike-findings skill
  - phase: quick-261217-kf3
    provides: the action-pin rule in ADR-0040
provides:
  - the project skill codebase-map-citations, injected into the four gsd-codebase-mapper prompts
  - the per-phase remap decision recorded in ADR-0004 and ADR-0043 and in orchestrate-gsd
  - a codebase map whose rules cite their owners
affects: [codebase map, .claude/CLAUDE.md, agent_skills mapping, governed config files]
status: complete
actuals:
  tokens: 28000
  tasks: 3
  commits: 4
plan_head_before: c2f27710e899f32043b57c04420feb2ac226bb71
plan_head_after: d76486495dfa07d5499be5daf09fd61b40d59152
tech-stack:
  added: []
  patterns: [cite the owner of a rule, never restate it (ADR-0029 rule 2)]
key-files:
  created:
    - .claude/skills/codebase-map-citations/SKILL.md
  modified:
    - .gitignore
    - scripts/doctor.sh
    - scripts/test-doctor.sh
    - .planning/config.json
    - governance/gsd-config-policy.json
    - .claude/CLAUDE.md
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0043-project-skills-in-claude-skills-until-the-plugin-exists.md
    - .planning/REQUIREMENTS.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .planning/codebase/ARCHITECTURE.md
    - .planning/codebase/CONVENTIONS.md
    - .planning/codebase/STACK.md
    - .planning/codebase/TESTING.md
    - .planning/codebase/STRUCTURE.md
    - .planning/codebase/INTEGRATIONS.md
    - .planning/codebase/CONCERNS.md
    - .planning/todos/completed/2026-12-14-make-the-codebase-map-follow-adr-0029.md
key-decisions:
  - "The codebase map is remapped at the start of every phase (author decision of 2026-12-17)"
  - "Option B: a project skill, codebase-map-citations, reaches the mapper through agent_skills (author decision of 2026-12-17)"
  - "The current map is converted once by hand (author decision of 2026-12-17)"
completed: 2026-12-18
---

# Phase quick-261217-key Plan 01: Make the codebase map follow ADR-0029 Summary

A project skill, `codebase-map-citations`, tells the codebase mapper to start from the committed map and cite rule
owners, and one hand conversion of the current map makes its rules cite ADR-0026, ADR-0010, ADR-0024, ADR-0038 and the
other owners instead of restating them.

## Performance

- Execution day: 2026-12-18. Four commits on top of `c2f27710`.
- No Kotlin changed, so the Qodana gate does not apply.

## Accomplishments

- Task 1 (tracer): the skill, its admission steps (`.gitignore` exception, `claude-tracking` allow-list and its
  `test-doctor.sh` case) and the `agent_skills.gsd-codebase-mapper` entry in both governed JSON files. The tracer gate
  was `gsd-tools query agent-skills gsd-codebase-mapper`, which emits the skill line.
- Task 2: ADR-0004 (decision, cost, options 34-36, consequences, revisit triggers, update note), ADR-0043 (six skills,
  admitted-skill bullet, update note), AIDEV-02 and one paragraph in `orchestrate-gsd`.
- Task 3: the citation conversion of seven map documents, the regenerated `.claude/CLAUDE.md` and the todo closure.

## Task Commits

| Task | Commit     | Message                                                                      |
| ---- | ---------- | ---------------------------------------------------------------------------- |
| 1    | `b5aa8cf9` | feat(261217-key): add the codebase-map-citations skill for the codebase mapper |
| 2    | `27ffe08c` | docs(261217-key): record the per-phase remap and the codebase-map-citations skill |
| 3a   | `e57eb107` | docs(261217-key): cite the owners in the CLAUDE.md sources of the codebase map |
| 3b   | `d7648649` | docs(261217-key): cite the owners in the rest of the codebase map and close the todo |

## Decisions

- D-A to D-E of the plan were applied as written. The skill's starting commit is `c2f27710`.
- The ADR dates are 2026-12-18 (execution day) and the update notes name the author's decision of 2026-12-17.
- The ADR-0004 prose says "codebase map citations skill" in plain words, so a code span never splits across a line.

## Routing table

Disposition: citation (the line now cites the owner), repointed (a stale owner replaced), kept (reason given).

| Map line                                                                | Owner               | Disposition                                       |
| ----------------------------------------------------------------------- | ------------------- | ------------------------------------------------- |
| ARCHITECTURE pattern overview: criteria restriction by event type       | ADR-0026            | citation, restatement dropped                     |
| ARCHITECTURE: always-initialised models, handlers hold only the rule    | ADR-0026            | citation                                          |
| ARCHITECTURE: contracts framework-free ("ADR-0009 D-04")                | ADR-0038            | repointed (stale owner)                           |
| ARCHITECTURE layers: contracts `compileOnly`                            | ADR-0038            | citation                                          |
| ARCHITECTURE: decision-model pattern                                    | ADR-0026            | citation, example kept                            |
| ARCHITECTURE: retry composes futures, no `RetryScheduler`               | ADR-0024            | citation                                          |
| ARCHITECTURE: test fixtures rule, anti-patterns (slice, model, retry, fixtures) | ADR-0026, ADR-0024, ADR-0010 | citation                           |
| ARCHITECTURE: composite key as plain data class                         | none                | kept, no ADR states it; the map owns it           |
| ARCHITECTURE: command-contract shape in Key Abstractions                | none                | kept, duplicated only inside the map              |
| ARCHITECTURE: upstream markers                                          | ADR-0013            | kept, already cites                               |
| CONVENTIONS: slice file rule                                            | ADR-0026            | citation                                          |
| CONVENTIONS: command, result and rejection file rule                    | none                | kept, ADR-0035 points to these lines              |
| CONVENTIONS: flat project names                                         | ADR-0009            | citation, `projectDir` detail dropped             |
| CONVENTIONS: detekt rule set                                            | ADR-0035            | citation, overrides list dropped                  |
| CONVENTIONS: contracts import rule                                      | ADR-0038            | citation                                          |
| CONVENTIONS: explicit message names and versions                        | ADR-0042            | citation                                          |
| CONVENTIONS: one decision model per slice, creator, markers             | ADR-0026            | citation                                          |
| CONVENTIONS: `eventName<T>()` rule                                      | none                | kept, only the generated CLAUDE.md and ADR-0026 mention the helper; no ADR states the ban on string literals |
| CONVENTIONS: business rule in a slice, workaround markers               | ADR-0026, ADR-0013  | citation                                          |
| CONVENTIONS: test fixtures paragraph                                    | ADR-0010            | citation                                          |
| CONVENTIONS: CI policy logic in a tested script                         | ADR-0040            | citation (event values through `env`)             |
| CONVENTIONS: `!!` ban, `proxyBeanMethods = false`                       | none                | kept, other artifacts point to them               |
| STACK: kotlin-dsl language level                                        | ADR-0035            | repointed from ADR-0018                           |
| STACK: contracts `compileOnly`                                          | ADR-0038            | citation                                          |
| STACK: doctor                                                           | ADR-0034            | repointed from ADR-0011                           |
| TESTING: contracts carry Axon `compileOnly`                             | ADR-0038            | citation, reflection fact kept                    |
| TESTING: test fixtures rule                                             | ADR-0010            | citation                                          |
| TESTING: check aggregates, suites, H2                                   | ADR-0010            | kept, already cite                                |
| STRUCTURE: `.claude/` tracked skills count and list                     | ADR-0014, ADR-0043  | citation, names dropped                           |
| STRUCTURE: slice file, fixtures in build script, utilities, markers     | ADR-0026, ADR-0010, ADR-0013 | citation                                 |
| STRUCTURE: contracts of a new service                                   | ADR-0009 D-02       | kept, already cites                               |
| INTEGRATIONS: Axon Server hostname, DCB context                         | ADR-0011            | citation                                          |
| INTEGRATIONS: platform token                                            | ADR-0005            | citation, 12-hour detail dropped                  |
| INTEGRATIONS: action pins, governance scripts, skills list              | ADR-0040, ADR-0041, ADR-0014, ADR-0043 | citation                       |
| CONCERNS: `:contracts-queries` and test fixtures, SHA pins              | ADR-0010, ADR-0040  | citation                                          |
| CONCERNS: ADR-0013, ADR-0026                                            | ADR-0013, ADR-0026  | kept, already cite                                |

Sweep outside the plan's files (a restated rule that was found and not edited):

- `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts:190` and
  `build-logic/.../governance/TestFixturesCheck.kt:70,133` restate the test-fixtures rule that ADR-0010 owns. They are
  the check's own comment and failure message, so the restatement belongs to the implementation. No change made.
- `docs/adr/0010-test-levels-as-jvm-test-suites.md:109-110` is the owner itself.

## ADR-0029 review

Findings, not a verdict.

- The new skill states the three questions a mapper meets: what to keep, what to cite and where the owner is. It lists
  no project skill by name and cites ADR-0043 for the list, so a new skill needs no change to it.
- The `orchestrate-gsd` paragraph cites ADR-0004 and the author's decision and adds no second copy of the remap rule.
- The map as a whole: the rules with an owner now cite it. The rules kept (composite key, command-contract shape,
  `eventName<T>()`, `!!`, `proxyBeanMethods = false`) have no ADR owner, so the map is their only home. A later ADR
  could take them, and the remap will then cite it.
- Dependencies point one way: `link-cycles` reported 120 dependencies from 210 links and no cycle.

## Notes for the orchestrator

- Governed paths changed: `.planning/config.json`, `governance/gsd-config-policy.json` and `scripts/doctor.sh`. They
  need the merge hook prompt and the `governance-approved` label. All three were edited with Edit/Write only.
- The author reviews the text of the new skill before the merge (ADR-0043).
- `.planning/STATE.md` still lists the todo under its pending path. It is not updated here.
- The kez to kf6 SUMMARYs were not in the repository, so owners were found by `git grep`, the ADRs and the earlier
  SUMMARYs under `.planning/quick/261216-*`.
- `.claude/CLAUDE.md` was regenerated twice with the main checkout's `gsd-tools` (a worktree has no
  `.claude/gsd-core`), plain run, never `--auto`.

## Deviations from Plan

None - plan executed as written. Adaptations to later content, reported as the batch asked:

- The execution day 2026-12-18 was used for the ADR `date` fields and the update notes, since the plan was written
  against base 827f9df1 on 2026-12-17.
- Sibling SUMMARYs were unavailable, so the owners of the kez to kf6 moves were located by grep and by reading the ADRs.
- INTEGRATIONS: the `AXONIQ_UPDATE_CHECKER_DISABLED` description was kept, because ADR-0025 mentions the variable only
  in passing and no owner states it.

## Known Stubs

None.

## Threat Flags

None.

## Verification

| Gate                                                                                        | Result                                  | Commit     |
| ------------------------------------------------------------------------------------------- | --------------------------------------- | ---------- |
| `gsd-tools query agent-skills gsd-codebase-mapper` emits the skill                          | pass                                    | `b5aa8cf9` |
| `DOCTOR_SKIP_GRADLE=1 scripts/doctor.sh --ci` claude-tracking                               | ok (68 files)                           | `b5aa8cf9` |
| `bash scripts/test-doctor.sh`                                                               | 478 passed, 0 failed                    | `b5aa8cf9` |
| `./gradlew checkGsdConfigPolicy spotlessCheck`                                              | BUILD SUCCESSFUL                        | `b5aa8cf9` |
| `scripts/lint.sh claude-md link-cycles`                                                     | pass                                    | `b5aa8cf9` |
| `./gradlew spotlessCheck checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest` | BUILD SUCCESSFUL              | `27ffe08c` |
| `scripts/lint.sh vale typos claude-md link-cycles`                                          | 4/4 passed                              | `27ffe08c` |
| Task 3 removed-phrase greps, present-citation greps, stamps unchanged, scope gate           | all as planned                          | `d7648649` |
| `scripts/lint.sh claude-md link-cycles` after regeneration                                  | pass (120 dependencies, no cycle)       | `e57eb107` |
| Full `mise x -- scripts/lint.sh` on the final commit (ADR-0036)                             | 14 steps, 14 passed                     | `d7648649` |

## Self-Check: PASSED

- Skill file, both JSON entries, the completed todo and the removal of the pending todo: found.
- Commits `b5aa8cf9`, `27ffe08c`, `e57eb107`, `d7648649`: ancestors of HEAD.
- Working tree clean apart from this uncommitted SUMMARY.
