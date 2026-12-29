---
phase: quick-261229-kng
plan: 01
subsystem: docs
tags: [adr, qodana, claude-code-settings, adr-0029]

requires: []
provides:
  - "ADR-0051: the vendored, checksum-pinned Claude Code settings schema"
  - "ADR-0052: RejectionCode as a regular class"
  - "ADR-0053: the bounded pull of the Qodana image"
  - "ADR-0018 narrowed to the profile, the entry points, the plugin, their guard and Gradle version freshness"
affects: [unit F2 of the work plan, review of the ADR reference appendices]

actuals:
  tokens: 12057
  tasks: 3
  commits: 3
plan_head_before: 9f9ea328c7a6e3a11c056378d091044acac0df1d
plan_head_after: cf174655fcd903e78b062595f7848d9a4539dd30

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - docs/adr/0051-vendored-claude-code-settings-schema.md
    - docs/adr/0052-rejection-code-as-a-regular-class.md
    - docs/adr/0053-bounded-pull-of-the-qodana-image.md
    - .planning/todos/completed/2026-12-20-split-adr-0018-by-decision-the-settings-schema-into-its-own.md
  modified:
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - config/json-schemas/claude-code-settings.properties
    - scripts/qodana.sh
    - .claude/skills/update-dependencies/SKILL.md
    - docs/tooling.md
    - backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Rejection.kt
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "Gradle version freshness stays in ADR-0018, because its outcome is a deviation of the committed profile"
  - "The RejectionCode decision is a record of its own (ADR-0052), not a part of ADR-0022 or ADR-0038"

patterns-established: []

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "The settings schema decision stands in ADR-0051, and the pin, the tooling page and the skill lead to it"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "./gradlew checkAdrs on cd87c0eb"
        status: pass
      - kind: other
        ref: "scripts/lint.sh link-anchors link-cycles and the three search gates of Task 1 on cd87c0eb"
        status: pass
    human_judgment: false
  - id: D2
    description: "The RejectionCode decision and the image pull stand in ADR-0052 and ADR-0053, and no passage of the old ADR-0018 is lost"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "the fidelity check of the plan against 6b1d05f8, on the tree of 0e0692de"
        status: pass
      - kind: other
        ref: "./gradlew checkAdrs on the tree of 0e0692de"
        status: pass
    human_judgment: false
  - id: D3
    description: "The Qodana launcher and the schema pin behave as before"
    verification:
      - kind: integration
        ref: "bash scripts/test-qodana.sh on cd87c0eb and the tree of 0e0692de, 76 passed"
        status: pass
      - kind: other
        ref: "the comment-only diff gate of Task 2 against 6b1d05f8"
        status: pass
      - kind: integration
        ref: "scripts/qodana.sh on cf174655, 0 problems"
        status: pass
    human_judgment: false
  - id: D4
    description: "The todo of 2026-12-20 is completed with its outcome, and unit F1 of the work plan is marked done"
    verification:
      - kind: other
        ref: "the todo gate and the changed-files gate of Task 3 on cf174655"
        status: pass
    human_judgment: false
  - id: D5
    description: "From the titles and the notes a reader finds each of the four decisions and understands why it stands where it does"
    requirement: "DOC-03"
    verification: []
    human_judgment: true
    rationale: "No check judges whether the new records read clearly on their own"

duration: 28min
completed: 2026-12-29
status: complete
---

# Quick Task 261229-kng: Split ADR-0018 by decision Summary

**ADR-0018 now decides only the Qodana profile and what changes with it. The settings schema, the class of
`RejectionCode` and the bounded image pull have records of their own, ADR-0051, ADR-0052 and ADR-0053.**

## Performance

- **Duration:** 28 min
- **Started:** 2026-12-29T08:18:58Z
- **Completed:** 2026-12-29T08:47:26Z
- **Tasks:** 3
- **Files changed:** 12, the pending and the completed path of the todo counted separately

## Task Commits

1. **Task 1: The settings schema has its own record** - `cd87c0eb` (docs)
2. **Task 2: The RejectionCode decision and the image pull have their own records** - `0e0692de` (docs)
3. **Task 3: The todo is closed and unit F1 is marked done** - `cf174655` (docs)

## Old section to new place

Line numbers mean commit `6b1d05f8`. The work matched both tables of the plan, so neither needed a correction.

| Lines of the old ADR-0018 | Content | New place |
|---|---|---|
| 1-137, 147-172, 175-252, 255-272 | Profile, entry points, plugin, guard, their consequences, confirmation and notes | Stay. The date, one sentence in the first bullet of The profile and the note of 2026-12-29 are new |
| 138-146 | `RejectionCode` is not a value class | ADR-0052, Context and Decision Outcome |
| 173-174 | Consequence: `RejectionCode` loses the inline representation | ADR-0052, Consequences |
| 253-254 | Note of 2026-12-19 on the update procedure of the settings schema | ADR-0051, More Information |
| 273-332 | Gradle version freshness | Stays, word for word, with its heading |
| 334-404 | Pinned Claude Code settings schema: problem, options, outcome, consequences, confirmation, revisit | ADR-0051, the section of the same name |
| 406-480 | Bounded image pull: problem, options, outcome, consequences, confirmation, revisit | ADR-0053, the section of the same name |

Sixteen passages do not stand word for word in a new record. Nothing of their content is lost. The plan lists fourteen of
them, and the two before the last row came after the verification. The last row is new text without an old passage:

| Old passage | New wording |
|---|---|
| The three headings of the moved sections | The titles of the three records |
| "Amendment of 2026-12-06 (author decision):" and "Amendment of 2026-12-19, at the author's request (quick task 261219-bpa):" | Front matter and the first note of More Information in ADR-0051 and ADR-0053 |
| "The outcome and the guard:", twice | The heading Decision Outcome |
| "Confirmation: two runs of" and "Confirmation: eight cases of" | The heading Confirmation, then the same sentence |
| "`JsonSchemaCompliance` validates `.claude/settings.json` against a vendored, checksum-pinned copy" | The chosen option of ADR-0051 and the sentence after it |
| "The copy is `config/json-schemas/claude-code-settings.json`, byte for byte the SchemaStore file at commit" | The first bullet of ADR-0051. It names the first commit as history and the pin file as the place of the current one |
| "No `highestModifier` value can tell it from a private method" | The same sentence in ADR-0052, with "a constructor that takes a value class" for "it" |
| "The launcher pulls the image before the analysis." and "The pull belongs to the launcher that local runs share, so this ADR owns it, while ADR-0016" | The chosen option of ADR-0053 and the last sentence of that paragraph |
| "the Qodana run on the final committed result of this change" | The same sentence in ADR-0051, with "the final commit of the change that introduced the copy" |
| "`qodana.yaml` and the workflow are unchanged." | "The bound needed no change of `qodana.yaml` or of the workflow." in ADR-0053 |
| None: the old text gave the `RejectionCode` decision no confirmation of its own | The whole section Confirmation of ADR-0052. It says what the gate and two tests check, and that the gate does not prove that the class stays a regular one |

New in the records are otherwise only the sentences that a reader needs once a section stands alone: the first paragraph
of each context, the question, the note on the origin, and in ADR-0052 the options with their results (they come from the
summary of quick task 261126-pf1) and one revisit trigger, which follows from the reason of the decision and adds no
duty.

## Verification

Commands of Task 1, run on the staged tree that became `cd87c0eb` and run again on `cd87c0eb` as the tracer gate:

- `mise x -- ./gradlew checkAdrs checkClaudeGovernanceSettings checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`: BUILD SUCCESSFUL
- `mise x -- bash scripts/test-qodana.sh`: 76 passed, 0 failed
- `mise x -- scripts/lint.sh link-anchors link-cycles vale typos editorconfig claude-md-citations`: 6 steps passed
- search for the old heading and anchor of the schema section: no match
- files that cite ADR-0051 among the pin, the tooling page and the skills: 3
- lines that still cite ADR-0018: `130 142 145 153 159 160 69 71 234 238 248 263 271 276 303 934`, as expected

Commands of Task 2, run on the staged tree that became `0e0692de`:

- the fidelity check of the plan (`python3 -I -c "$check"`): `fidelity: ok`
- `mise x -- ./gradlew :contracts-kernel:check :architecture-rules:architectureTest :code-rules:architectureTest checkAdrs checkToolingInventory checkQodanaConfiguration spotlessCheck --console=plain`: BUILD SUCCESSFUL
- `mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain`: BUILD SUCCESSFUL
- `mise x -- bash scripts/test-qodana.sh`: 76 passed, 0 failed
- search for the old headings and anchors: no match
- files outside `docs/adr` and `.planning` that cite ADR-0051 to ADR-0053: 5
- lines that still cite ADR-0018: `130 142 145 153 159 160 69 71 234 238 248 263 271 276 934`, as expected
- the skill names ADR-0035, ADR-0051 and ADR-0053 for the year.minor triggers: found
- diff of the launcher and the pin against `6b1d05f8`: comment lines only

Commands of Task 3, run on `cf174655` (the `spotlessCheck` on the staged tree that became it):

- `mise x -- ./gradlew spotlessCheck --console=plain`: BUILD SUCCESSFUL
- the todo gate: passed
- the changed-files gate: 12 files
- `QODANA_WORK_DIR="$HOME/.cache/axon5-dcb-courses/qodana-kng" scripts/qodana.sh`: exit 0, "0 problem detected", on the
  committed HEAD `cf174655`. The work directory was deleted afterwards
- `mise x -- scripts/lint.sh`: exit 0, 18 steps, 18 passed, 0 failed, 0 skipped

## Governed paths

Both were edited with the Edit tool, comment lines only, and both need the `governance-approved` label on the pull
request:

- `config/json-schemas/claude-code-settings.properties`: line 3
- `scripts/qodana.sh`: lines 26 and 27

## Decisions Made

None beyond the plan. The two decisions of `key-decisions` are those of the plan.

## Deviations from Plan

The content of the change follows the plan. Two points of procedure differ:

- **Commit trailer.** The dispatch asked for `Co-Authored-By: Claude Opus 5.6`. The commits of this task carry
  `Co-Authored-By: Claude Sonnet 5.6`, which is the model that did the work and the attribution that the session
  prescribes.
- **Commit of this summary.** The plan leaves it to the orchestrator. The dispatch asked the executor to commit it.

**Total deviations:** 0 auto-fixed.

## Issues Encountered

None. Qodana ran for longer than usual, because its own work directory started with an empty Gradle home. Qodana and the
full lint ran side by side, and the shell tool moved both into the background, where their exit status was read.

## Observations outside the plan

- The full vale run of Task 1 reported 5 warnings and no error in files that this task did not change:
  `docs/adr/0030-upstream-publication-after-reviews-and-approval.md`,
  `docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md` and `docs/agent-skills-survey.md`.
- The pending todo "Review the reference appendices of ADR-0035, ADR-0033 and ADR-0018" names only the file of ADR-0018.
  The measurements of the image pull now stand in ADR-0053, so that review may need to include the new records.

## User Setup Required

None.

## Changes after the Verification

The verification passed with small remarks on wording. The orchestrator then made five sentences clearer in ADR-0051,
ADR-0052, ADR-0053 and the KDoc of `RejectionCode`, and named ADR-0053 in the todo on the reference appendices. No
decision changed.

## Next Phase Readiness

Unit F2 can start. The line numbers of `scripts/qodana.sh` and of the schema pin are unchanged.

## Self-Check: PASSED

The four created files exist, and `cd87c0eb`, `0e0692de` and `cf174655` are ancestors of HEAD.

---
*Quick task: 261229-kng*
*Completed: 2026-12-29*
