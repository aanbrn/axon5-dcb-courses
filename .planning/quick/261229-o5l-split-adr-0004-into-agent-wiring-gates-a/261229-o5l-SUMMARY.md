---
phase: quick-261229-o5l
plan: 01
subsystem: docs
tags: [adr, gsd-configuration, codex, qodana, gradle]

requires:
  - phase: quick-261229-knc
    provides: the convention plugin rename, which edits files that Task 3 also edits
  - phase: quick-261229-kne
    provides: the one owner of the line width and the prose-check commands, which edits files that Task 3 also edits
provides:
  - ADR-0054, the execute-phase gates of GSD
  - ADR-0055, Codex as the default cross-AI reviewer
  - ADR-0004 as the record of the pinned file and the agent wiring
  - the update-dependencies skill as the one place of the steps of the GSD update review
affects: [F4, F5, gsd-update-review, gate-changes, reviewer-changes]

actuals:
  tokens: 25914
  tasks: 3
  commits: 4

plan_head_before: 767c613fa988fa89cfc322172c7bb7f8b61d4bbe
plan_head_after: 8bcc5268c3620d0b32aa961c9f84f95dc88b6e90

tech-stack:
  added: []
  patterns:
    - a split record stays for the decisions that stay, and each new record supersedes its part

key-files:
  created:
    - docs/adr/0054-gsd-execute-phase-gates-run-gradle-and-qodana.md
    - docs/adr/0055-codex-as-the-default-cross-ai-reviewer.md
    - .planning/todos/completed/2026-12-20-split-adr-0004-into-agent-wiring-gates-and-review-tooling.md
  modified:
    - docs/adr/0004-gsd-configuration.md
    - docs/adr/0010-test-levels-as-jvm-test-suites.md
    - docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md
    - docs/adr/0048-documentation-for-people-and-skills-for-agents.md
    - docs/agent-skills-survey.md
    - docs/tooling.md
    - scripts/doctor.sh
    - .claude/skills/independent-reviews/SKILL.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .claude/skills/update-dependencies/SKILL.md
    - .claude/skills/verify-before-commit/SKILL.md
    - .planning/seeds/SEED-261128-fjg-mise-tasks-as-developer-entry-points.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
    - .planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md

key-decisions:
  - "ADR-0004 is kept, not superseded: it holds the pin and the agent wiring, and ADR-0054 and ADR-0055 each supersede their part"

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "ADR-0004, ADR-0054 and ADR-0055 each own their decisions, and no sentence of the old record is lost beyond the 28 listed ones"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "the fidelity check of the plan (python3 -I -c), on 8bcc5268"
        status: pass
      - kind: other
        ref: "./gradlew checkAdrs checkGsdConfigPolicy checkToolingInventory spotlessCheck, on 8bcc5268"
        status: pass
    human_judgment: false
  - id: D2
    description: "Every live citation names the record that owns the cited part"
    verification:
      - kind: other
        ref: "git grep of ADR-0004 and 0004-gsd outside .planning, and scripts/lint.sh link-anchors, on 8bcc5268"
        status: pass
      - kind: manual_procedural
        ref: "each citation read next to its target, table The citations"
        status: pass
    human_judgment: false
  - id: D3
    description: "The update-dependencies skill alone holds the steps of the GSD update review, and its search lists every revisit trigger that names GSD"
    verification:
      - kind: other
        ref: "the search of step 7 run from the skill, and git grep 'during the GSD update review'"
        status: pass
    human_judgment: false
  - id: D4
    description: "Only a comment differs in scripts/doctor.sh"
    verification:
      - kind: other
        ref: "git diff -U0 d9e32504 -- scripts/doctor.sh, on 8bcc5268"
        status: pass
      - kind: unit
        ref: "scripts/test-doctor.sh, 442 passed, on 8bcc5268"
        status: pass
    human_judgment: false
  - id: D5
    description: "The todo of 2026-12-20 is completed with its outcome, and unit F3 of the work plan is marked done"
    verification:
      - kind: other
        ref: "grep of status, Outcome and the absent pending file; F3 compared with its block of the plan"
        status: pass
    human_judgment: false

duration: 19min
completed: 2026-12-29
status: complete
---

# Quick task 261229-o5l: Split ADR-0004 Summary

**ADR-0004 now holds the pinned GSD configuration file and the agent wiring, ADR-0054 the execute-phase gates and
ADR-0055 Codex as the default cross-AI reviewer, and every live citation names the record that owns the cited part.**

## Performance

- **Duration:** about 19 min
- **Started:** 2026-12-29T11:51:57Z
- **Completed:** 2026-12-29T12:10:42Z
- **Tasks:** 3 of 3
- **Files:** 17 changed by the four task commits

## Task Commits

1. **Task 1: records of their own for the gates and the reviewer** - `49706749` (docs)
2. **Task 2: citations and the review steps** - `cf53326b` (docs)
3. **Task 3: tooling page, ADR-0010 and doctor** - `418a2216` (docs)
4. **Task 3: the closed todo and unit F3** - `8bcc5268` (docs)

## Old section to new place

No difference from the plan showed in the work. Line numbers mean the old ADR-0004 at commit d9e32504.

| Lines of the old ADR-0004 | Content | New place |
|---|---|---|
| 1-23 | Front matter, title, context | Stay. The date, the title and the last paragraph of the context are new |
| 24-31 | Options 1 to 4 | Stay |
| 32-62 | Options 5 to 18, the gates | ADR-0054, options 1 to 12, 15 and 16, by the part of the decision |
| 63-73 | Options 19 to 22, runtime and model IDs | Stay as options 5 to 8 |
| 74-78 | Options 23 and 24, the gates | ADR-0054, options 13 and 14 |
| 79-96 | Options 25 to 33, the reviewer | ADR-0055, options 1 to 9 |
| 97-108 | Options 34 to 38, mapper and plan checker | Stay as options 9 to 13 |
| 110-252 | Policy, web search, `agent_skills` | Stay |
| 253-375 | The execute-phase gates | ADR-0054, Context and Decision Outcome |
| 376-460 | Runtime and model IDs, mapper, plan checker | Stay |
| 461-518 | Codex as the reviewer | ADR-0055, Context and Decision Outcome |
| 527-536 | Consequences of the gates | ADR-0054, Consequences |
| 543-547 | Consequences of the reviewer | ADR-0055, Consequences |
| 567-572, 588-592 | Notes of 2026-12-19 (261219-bp9, 261219-gtk) and 2026-12-21 (261221-hto) on the reviewer | ADR-0055, More Information |
| 612-620 | Revisit trigger "Gate commands" | ADR-0054, When to revisit, as a list |
| 633-640 | Revisit trigger "The default reviewer" | ADR-0055, When to revisit, as a list |
| The rest of 519-642 | The other consequences, notes and triggers | Stay |

28 sentences do not stand word for word in one of the three records. Each keeps its content, except where the second
column says that a value or a procedure left the text on purpose:

| Old wording | New wording | Sentences |
|---|---|---|
| The title "GSD configuration as a decision" | "One pinned configuration file wires the GSD agents" | 1 |
| The reason for every non-obvious key is recorded in this ADR | The same, "or in ADR-0054 for a gate key and in ADR-0055 for a reviewer key" | 1 |
| The exception for `workflow._auto_chain_active`, with a link to the gates section | The same, with a link to ADR-0054 | 1 |
| The skills "at commit `59e7beb`", "`00b7790`", "`f521585`" and "`fd0ed52`" | Each names the file that holds the pin: `extraKnownMarketplaces` of `.claude/settings.json`, the README of the skill, the pin file. The short hashes repeat these pins, and ADR-0014 keeps the approvals with their commits | 3 |
| The heading "Decision: the execute-phase gates run the Gradle build" | The title of ADR-0054 | 1 |
| `workflow.build_command` and `workflow.test_command` with their command strings | What each command runs; `.planning/config.json` holds the strings | 2 |
| Two citations of the ADR-0010 amendments of 2026-12-02, and "CI is unchanged … as ADR-0010 records them" | ADR-0033, its sections The lanes and More Information, which hold this since 2026-12-16; ADR-0010 stays for the exclusion in the `build` job | 3 |
| Options 14 to 18, 23, 30, 34 to 36, 37 and 38 in the text | 7 to 11 and 13 in ADR-0054, 6 in ADR-0055, 9 to 11, 12 and 13 in ADR-0004 | 7 |
| The labels "What the test gate covers:", "Timeouts:" and "The pinned auto-chain flag:" | Headings of ADR-0054 with the same words | 3 |
| "(check this during the GSD update review …)" at the mapper, and the consequence "a GSD update review must check …" | The check is step 4 of the section The GSD pin of the skill; the consequence says that the override has to survive every GSD update | 2 |
| "Why: an independent model family should review the plans …" | The same sentence without "Why:", in the context of ADR-0055 | 1 |
| The triggers "Gate commands", "Explicit runtime and model-ID keys" and "The default reviewer" | Without "(check this during the GSD update review …)"; the two that moved are lists | 3 |

## The citations

### Moved

Each was read next to its target, and each target says what the citing text claims.

| Place | Names now | Result of the reading |
|---|---|---|
| `verify-before-commit`, the TestKit suite in the gate | ADR-0054 | The record says the suite joined the gate on 2026-12-02 |
| The seed SEED-261128-fjg, twice | ADR-0054 | The record says how GSD detects build commands |
| `independent-reviews`, three times | ADR-0055 | The record holds the pinned model and effort, the other model family and what goes to OpenAI |
| `orchestrate-gsd`, Cross-AI plan review, twice | ADR-0055 | The record holds the run time, the Bash cap and the two size limits |
| `orchestrate-gsd`, step 2 of Changing the GSD configuration | ADR-0054, ADR-0055, ADR-0004 | Each key group has the named owner |
| `update-dependencies`, step 4 | ADR-0004 | The mapper decision holds the effort override |
| `update-dependencies`, step 7 | No record by number; a search | The search lists triggers in 0004, 0014, 0015, 0028, 0032, 0049, 0054 and 0055; its other hits, in the notes of ADR-0004, are no triggers |
| ADR-0048, twice | ADR-0055 | The record decides the reviewer role and holds the content of `AGENTS.md` |
| `docs/agent-skills-survey.md`, Related decisions | ADR-0004, new title | The `agent_skills` entries are there |
| The todo on Phase 4 and Codex, twice | ADR-0055 | Codex as the default reviewer |
| `docs/tooling.md`, the Qodana gate | ADR-0054 | The record holds the Qodana step of the gate |
| `docs/tooling.md`, section Reviews and `BASH_MAX_TIMEOUT_MS` | ADR-0055 | The record holds the default reviewer, the pins, the limits, `AGENTS.md`, what leaves the machine and the cap |
| ADR-0010, three times | ADR-0054 | The record holds the gate side of the integration suite re-run; the command itself stands in `.planning/config.json`, which the record names |
| `scripts/doctor.sh`, comment of the codex check | ADR-0055 | The record decides the default reviewer |

### Staying with ADR-0004

Read next to the part each one means: the policy pin, `agent_skills`, the mapper or the map cadence, all of which
ADR-0004 keeps, or a statement of history.

- `add-project-skill` (twice), `dynamic-consistency-boundaries/README.md`, `select-agent-skills` (twice),
  `write-codebase-map` (twice), `orchestrate-gsd` (the other places), `update-dependencies` step 4.
- `governance/unmapped-skills.txt`, `scripts/lint/skill-mapping.sh`, ADR-0014, ADR-0032, ADR-0043, ADR-0048 (two places
  of history), `docs/agent-skills-survey.md` (two rows), `docs/tooling.md` (three places),
  `.planning/codebase/INTEGRATIONS.md`.

No citation that arrived with `main` needed a change.

## Verification

Every command ran from the worktree root. The checks of Tasks 1 and 2 ran on the staged content, which each commit then
holds unchanged (the pre-commit format step reported `IS CLEAN`).

| Command | Result | Content |
|---|---|---|
| Task 1: fidelity check | `fidelity: ok` | `49706749` |
| Task 1: both ADR blocks equal the files | exit 0 | `49706749` |
| Task 1: `git apply -R --check` of adr-0004 and citations-gates | exit 0 | `49706749` |
| Task 1: `mise x -- ./gradlew checkAdrs checkGsdConfigPolicy checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` | BUILD SUCCESSFUL | `49706749` |
| Task 1: `mise x -- scripts/lint.sh typos vale editorconfig link-cycles claude-md-citations` | 5 passed | `49706749` |
| Task 2: `git apply -R --check` of citations | exit 0 | `cf53326b` |
| Task 2: search of step 7 lists the eight records | exit 0 | `cf53326b` |
| Task 2: `git grep -n 'during the GSD update review' -- docs/adr .claude/skills` | no line | `cf53326b` |
| Task 2: `git grep -nE 'ADR-0004\|0004-gsd'` over the moved places | no line | `cf53326b` |
| Task 2: `git diff --quiet d9e32504 -- .planning/config.json governance/gsd-config-policy.json AGENTS.md` | exit 0 | `cf53326b` |
| Task 2: the Gradle command of Task 1 | BUILD SUCCESSFUL | `cf53326b` |
| Task 2: `mise x -- scripts/lint.sh typos vale editorconfig link-cycles claude-tracking skill-mapping claude-md claude-md-citations` | 8 passed | `cf53326b` |
| Task 2: `node .claude/gsd-core/bin/gsd-tools.cjs effort sync` in the main checkout, dry run | `changes: []` | main checkout |
| Task 3: `git grep` of ADR-0004 in ADR-0010 and `scripts/doctor.sh` | no line | `8bcc5268` |
| Task 3: lines of `docs/tooling.md` that cite ADR-0004 | 3 | `8bcc5268` |
| Task 3: diff of `scripts/doctor.sh` | one comment line | `8bcc5268` |
| Task 3: `mise x -- bash scripts/test-doctor.sh` | 442 passed, 0 failed | `8bcc5268` |
| Task 3: todo completed, with outcome, pending file gone | exit 0 | `8bcc5268` |
| Task 3: fidelity check | `fidelity: ok` | `8bcc5268` |
| Task 3: the Gradle command of Task 1 | BUILD SUCCESSFUL | `8bcc5268` |
| `mise x -- ./gradlew :architecture-rules:architectureTest --rerun :code-rules:architectureTest --rerun --console=plain` | BUILD SUCCESSFUL, both suites executed | `8bcc5268` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 17 passed, 0 failed | `8bcc5268` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 passed, 0 failed | `8bcc5268` |

Qodana and the coverage rules did not run: no Kotlin source, build script or configuration of theirs changed.

## Governed path

`scripts/doctor.sh`: one comment line, edited with the Edit tool. The pull request needs the `governance-approved`
label.

## Decisions Made

None beyond the plan.

## Deviations from Plan

No auto-fixed issue. The patches applied as written and every gate passed on its first run.

1. The full lint ran as two halves at the same time instead of one `mise x -- scripts/lint.sh`, as the dispatch asked.
2. The architecture suites got one extra forced run, because the three planned runs took their results from the build
   cache or found them up to date.
3. Commit trailer: the four task commits end with `Co-Authored-By: Claude Opus 5.6`, as the dispatch asked, while the
   attribution rule of the executing session names `Claude Sonnet 5.6`, the model that ran this task. The commit of this
   summary carries the latter.
4. The executor committed this summary, not the orchestrator, as the dispatch asked. `.planning/STATE.md` is unchanged.

## Issues Encountered

None. One remark on text that the plan takes over unchanged: in ADR-0054, under Timeouts, the measurement of 2026-11-28
speaks of "this change" and means quick task 261128-fk7, which that bullet does not name.

## Corrections after the verification

The verifier passed the split and named sentences that had lost what they refer to, or that said more than the record
holds. They were corrected after `4a531d24`, so the numbers above describe the state before:

- ADR-0054: `&&` joins the two parts of `workflow.test_command`, the option on the build cache names Phase 3, the
  measurement of 2026-11-28 names quick task 261128-fk7 instead of "this change", and Confirmation says why no check is
  planned. With the first three, 31 sentences and not 28 differ in words from the old record.
- ADR-0055: the reason for the pinned values speaks of the values only, because each machine still adds its own
  `~/.codex/AGENTS.md`, and the moved notes say which record "this ADR" means.
- ADR-0010: the gate command is the one that ADR-0054 describes, not holds.
- `orchestrate-gsd`: the owner of a key is named by ADR-0004 alone. `update-dependencies`: the effort check also reads
  `reason`.

## Next Phase Readiness

The branch is ready for the orchestrator to merge back and ship. Unit F4 of the work plan can take the next free ADR
number, 0056.

## Self-Check: PASSED

The new and moved files exist, and `49706749`, `cf53326b`, `418a2216` and `8bcc5268` are ancestors of HEAD.
