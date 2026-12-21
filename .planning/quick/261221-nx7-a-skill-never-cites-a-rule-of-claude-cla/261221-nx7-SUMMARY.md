---
phase: quick-261221-nx7
plan: 01
subsystem: tooling
tags: [lint, claude-md, skills, adr-0029, shell-tests]

requires:
  - phase: quick-261221-k4z
    provides: the rule owners that the skills cite instead of .claude/CLAUDE.md
provides:
  - the claude-md-citations step of scripts/lint.sh with its fixture cases
  - ADR-0029 amendment of 2026-12-21 and the section What the citation check reads
  - skills that state their own step and never cite a rule of .claude/CLAUDE.md
affects: [orchestrate-gsd, reconcile-knowledge, spring-context-di-reasoning, scripts/lint.sh, docs/tooling.md]

actuals:
  tokens: 13000
  tasks: 3
  commits: 4
plan_head_before: d75feaad9562c53ba264e686162ba6aac0284f4a
plan_head_after: f60405371553afe63b217b0ac4c1ccd4cd5ad9a1

tech-stack:
  added: []
  patterns:
    - "A lint step reads its names from the file that owns them (no list) and reuses the splitter of the claude-md step"

key-files:
  created:
    - .planning/todos/completed/2026-12-21-a-skill-never-cites-a-rule-of-claude-claude-md.md
  modified:
    - scripts/lint.sh
    - scripts/test-lint.sh
    - docs/tooling.md
    - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
    - .claude/skills/orchestrate-gsd/SKILL.md
    - .claude/skills/reconcile-knowledge/SKILL.md
    - .claude/skills/spring-context-di-reasoning/SKILL.md
    - .planning/todos/pending/2026-12-20-split-shipping-ci-triage-and-outside-changes-out-of-orchestr.md
    - .planning/todos/pending/2026-12-20-drop-the-routing-line-and-restated-decisions-from-claude-cla.md

key-decisions:
  - "ADR-0029 owns the rule and the contract of the check; ADR-0048 is unchanged"
  - "The step comment in scripts/lint.sh describes the code only and cites ADR-0029 for the contract"

requirements-completed: [AIDEV-02]

coverage:
  - id: D1
    description: "A skill that quotes the name of a section or rule of .claude/CLAUDE.md fails the claude-md-citations step with file, line and name; a skill that names the file passes"
    requirement: "AIDEV-02"
    verification:
      - kind: integration
        ref: "scripts/test-lint.sh (cmc-allowed, cmc-planted, cmc-wrapped, cmc-bold, cmc-no-claude-md)"
        status: pass
    human_judgment: false
  - id: D2
    description: "ADR-0029 states the rule and the exact contract of the step"
    requirement: "AIDEV-02"
    verification:
      - kind: other
        ref: "mise x -- ./gradlew checkAdrs :architecture-rules:architectureTest :code-rules:architectureTest"
        status: pass
    human_judgment: true
    rationale: "Whether the ADR text reads clearly is confirmed by the author alone"
  - id: D3
    description: "Every citation under .claude/skills/ is reworded and the real tree passes the step"
    requirement: "AIDEV-02"
    verification:
      - kind: other
        ref: "mise x -- scripts/lint.sh claude-md-citations"
        status: pass
    human_judgment: false

duration: 20min
completed: 2026-12-21
status: complete
---

# Phase quick-261221-nx7 Plan 01: A skill never cites a rule of .claude/CLAUDE.md Summary

**A `claude-md-citations` lint step that fails on a skill quoting a section or rule name of `.claude/CLAUDE.md`, backed by an ADR-0029 amendment, five fixture cases under `env -i`, and nine reworded citations in two skills.**

## Performance

- **Duration:** about 20 min by the shell clock
- **Started:** 2026-12-21T10:33:00Z (approximate)
- **Completed:** 2026-12-21T10:53:30Z
- **Tasks:** 3
- **Files modified:** 11 (including the plan and the deleted pending todo)

## Accomplishments

- The step reads the names (22 today) from the hand-written lines of `.claude/CLAUDE.md`, reuses the claude-md splitter
  through an optional fourth argument, joins paragraphs so a wrapped name is found, and fails when the file is missing,
  cannot be split or yields no name.
- ADR-0029 owns the rule (amendment of "Choosing the direction of a link") and the contract (new section "What the
  citation check reads"), with a fourth check in Confirmation and an update note.
- Eight citations in `orchestrate-gsd` and one in `reconcile-knowledge` are reworded; the project note of
  `spring-context-di-reasoning` no longer points to the file and its upstream bytes keep their pinned blob.
- The todo is closed with an Outcome; the two pending todos that asked a skill to cite the file carry a note.

## Task Commits

1. **Task 1: claude-md-citations step, fixture cases, reference entry** - `dceb31cc` (ci)
2. **Task 2: ADR-0029 rule and contract, skills restated** - `8cfc1789` (docs)
3. **Task 3: close the todo and note the pending todos** - `f6040537` (docs)
4. **ADR-0029 review fix: comment of the step points to the ADR for the contract** - `44ce64d2` (docs)

## Real-tree output of the step

Before Task 2 (on `dceb31cc`), exit 1:

```text
claude-md-citations: .claude/skills/orchestrate-gsd/SKILL.md:14: "No deviation from GSD" names a section or rule of .claude/CLAUDE.md
claude-md-citations: .claude/skills/orchestrate-gsd/SKILL.md:24: "Starting quick tasks" names a section or rule of .claude/CLAUDE.md
claude-md-citations: .claude/skills/orchestrate-gsd/SKILL.md:24: "Working Rules" names a section or rule of .claude/CLAUDE.md
claude-md-citations: .claude/skills/orchestrate-gsd/SKILL.md:31: "Coupling and cohesion" names a section or rule of .claude/CLAUDE.md
claude-md-citations: .claude/skills/orchestrate-gsd/SKILL.md:123: "No half measures" names a section or rule of .claude/CLAUDE.md
claude-md-citations: .claude/skills/orchestrate-gsd/SKILL.md:240: "Working Rules" names a section or rule of .claude/CLAUDE.md
claude-md-citations: .claude/skills/orchestrate-gsd/SKILL.md:250: "Working Rules" names a section or rule of .claude/CLAUDE.md
claude-md-citations: .claude/skills/orchestrate-gsd/SKILL.md:298: "Working Rules" names a section or rule of .claude/CLAUDE.md
claude-md-citations: .claude/skills/reconcile-knowledge/SKILL.md:99: "Working Rules" names a section or rule of .claude/CLAUDE.md
claude-md-citations: citations: 9; every session loads .claude/CLAUDE.md, so a skill states its own step or cites the ADR that owns the rule (ADR-0029)
```

After Task 2 (on `8cfc1789` and later), exit 0:

```text
claude-md-citations: no citation of .claude/CLAUDE.md in .claude/skills/ (names: 22, files: 23)
```

The tree equals the plan's snapshot: exactly the nine findings of the plan, no difference.

## Remaining CLAUDE.md mentions under .claude/skills/

`git grep -n CLAUDE -- .claude/skills` prints eight lines in five files (sixteen in six on main), each a file the skill
works on:

| Skill and line                         | What it does with the file                                                   |
| -------------------------------------- | ---------------------------------------------------------------------------- |
| codebase-map-citations:16              | the map documents feed the generated sections                                |
| codebase-map-citations:48              | it searches the hand-written part for the owner of a rule                    |
| independent-reviews:113                | the safe mode of the review run does not load it                             |
| orchestrate-gsd:228                    | regenerate after the map refresh                                             |
| reconcile-knowledge:24, 72 and 141     | edit only as ADR-0028 allows, route a rule into it, regenerate               |
| update-dependencies:215                | regenerate with the new release                                              |

Strip-and-hash check of the vendored skill (the project note removed):
`git hash-object` prints `35c1f55c72ca404342f81a2d736708f81a05a949`, the pinned blob.

## Owner of each rule the change touches

| Rule                                                                  | Owner after this plan                                                          |
| --------------------------------------------------------------------- | ------------------------------------------------------------------------------ |
| A skill never cites `.claude/CLAUDE.md` or its rules                  | ADR-0029, "Choosing the direction of a link", amendment of 2026-12-21          |
| What the check reads and counts as a citation                         | ADR-0029, "What the citation check reads"; the step comment describes code     |
| The grammar of the GSD markers and the split of `.claude/CLAUDE.md`   | the claude-md step (`claude_md_awk_program`), reused, not copied               |
| Which lint steps exist and in which order                             | `scripts/lint.sh` (`STEP_IDS`, ADR-0036); `docs/tooling.md` lists them         |
| How an agent verifies and lints before a push                         | the `verify-before-commit` skill (reconcile-knowledge now names it)            |
| The quick-task, shipping and worktree steps of the orchestrating session | the `orchestrate-gsd` skill (now states each step itself)                   |
| The upstream bytes of a vendored skill                                | `config/agent-skills/kotlin-backend-agent-skills.properties` (ADR-0014)        |

## ADR-0029 review questions, per touched artifact

Q1 one purpose, Q2 one owner per rule, Q3 links to owners only, Q4 the name states the purpose.

| Artifact | Q1 | Q2 | Q3 | Q4 | Finding and where it goes |
| --- | --- | --- | --- | --- | --- |
| `scripts/lint.sh` | no | yes | yes | yes | Q1: one script holds every lint check; covered by the pending todos "Reduce scripts/lint.sh to a launcher of separate check scripts" and "Write the CLAUDE.md section map and marker grammar in one sourced file". The new step has one purpose and shares the splitter instead of copying it. A first version of the step comment restated the contract of the ADR (a Q2 "no" this plan would have introduced); fixed in `44ce64d2`. |
| `scripts/test-lint.sh` | yes | yes | yes | yes | none |
| `docs/tooling.md` | no | yes | yes | yes | Q1: tool reference mixed with how-tos; covered by "Trim docs/tooling.md to tool reference and person how-tos". The new entry names the step and links to ADR-0029, restating no part of the contract. |
| `docs/adr/0029-...md` | yes | no | yes | yes | Q2: the review question text and the Confirmation list repeat the trigger; covered by "Make ADR-0029 Confirmation the only text of the review trigger". The new section is written only here. |
| `orchestrate-gsd` | no | yes | yes | yes | Q1: shipping, CI triage and outside changes share one skill; covered by "Split shipping, CI triage and outside changes out of orchestrate-gsd". The edited texts now state their own steps. |
| `reconcile-knowledge` | no | yes | yes | yes | Q1: the steps of adding a project skill live here; covered by "Move the steps of adding a project skill into add-project-skill". Step 3 names the owner of verification and lint. |
| `spring-context-di-reasoning` | yes | yes | yes | yes | none; the project note points only to owners (ADRs, `verify-before-commit`) |
| the two noted pending todos and the closed todo | yes | yes | yes | yes | none |

No other "no" needs the orchestrator.

## Verification

Each command ran from the worktree root, through `mise x --` where it needs a pinned tool.

- `mise x -- bash scripts/test-lint.sh` on `dceb31cc`: `494 passed, 0 failed` (474 before the change; the RED run before
  the step existed printed `471 passed, 23 failed`, all in the new and renamed expectations, exit 2 for the unknown step).
- `mise x -- scripts/lint.sh shellcheck typos vale` on `dceb31cc`: 3 steps passed (Vale prints three pre-existing
  warnings in `docs/agent-skills-survey.md`).
- `mise x -- scripts/lint.sh claude-md-citations` on `dceb31cc`: exit 1 with the nine findings above.
- `mise x -- ./gradlew spotlessCheck checkToolingInventory --console=plain` on `dceb31cc`: `BUILD SUCCESSFUL`.
- `mise x -- scripts/lint.sh claude-md-citations link-cycles latin-script typos vale` on the tree of `8cfc1789`: 5 steps
  passed, the passing line above.
- `mise x -- ./gradlew checkAdrs spotlessCheck --console=plain` and
  `mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` on the tree of
  `8cfc1789`: `BUILD SUCCESSFUL` both times.
- `mise x -- scripts/lint.sh` on `f6040537`: `lint summary: 16 steps, 16 passed, 0 failed, 0 skipped, 0 partial`
  (zizmor ran online; the claude-md step used the GSD of the main checkout).
- `mise x -- ./gradlew spotlessCheck checkAdrs checkToolingInventory :architecture-rules:architectureTest :code-rules:architectureTest --console=plain`
  on `f6040537`: `BUILD SUCCESSFUL`.
- `git status --porcelain` on `f6040537`: empty. `git diff --name-status origin/main...HEAD` lists exactly the files of
  `files_modified` and `files_deleted` plus the plan.
- No Kotlin or Gradle file changed, so no module check and no Qodana run is due.

## Deviations from Plan

### Auto-fixed Issues

**1. [Rule 1 - Bug] Three more step-count expectations in the shell tests**
- **Found during:** Task 1 (first green run)
- **Issue:** the plan names the step counts of four cases, but the GitHub Actions case also counts one group, one
  closing group and one summary row per step (15 each), which become 16.
- **Fix:** the three expectations of the case "GitHub Actions" now expect 16.
- **Files modified:** `scripts/test-lint.sh`
- **Commit:** `dceb31cc`

**2. [Rule 2 - ADR-0029 Q2] The step comment restated the contract**
- **Found during:** Task 3 (review of the touched artifacts)
- **Issue:** Task 1 asked for the contract in the step comment while the owner table says the comment describes code
  only; a comment that restates the ADR is a second owner of the rule.
- **Fix:** the comment now describes the code and cites ADR-0029 for what a name is, what counts as a citation and when
  the step fails.
- **Files modified:** `scripts/lint.sh`
- **Commit:** `44ce64d2`

### Plan verify block flaw (reported, not changed)

The Task 2 line-length check `awk 'length > 120'` over `orchestrate-gsd` and `reconcile-knowledge` fails on the
untouched base too: the front-matter descriptions (line 3 of both) and three long lines of `orchestrate-gsd` (now 209,
221 and 226) were over 120 characters before this plan. No line this plan edited exceeds 120.

**Total deviations:** 2 auto-fixed (1 bug, 1 ADR-0029 finding). **Impact:** no scope change.

## Issues Encountered

None. The first `scripts/test-lint.sh` baseline passed (474) before any change, which met the precondition.

## Known Stubs

None.

## Threat Flags

None. The register of the plan is covered: T-261221-nx7-02 and -03 by the newline and no-name failures (the missing file
by `cmc-no-claude-md`), -04 by the unchanged claude-md cases, -05 by the pinned blob, -06 by editing the governed
`scripts/lint.sh` with the Edit tool only (the pull request still needs the `governance-approved` label).

## Next Phase Readiness

The branch is ready for the orchestrator's docs commit and the pull request. `scripts/lint.sh` is a governed path, so the
pull request needs the `governance-approved` label from the author.

## Self-Check: PASSED

- FOUND: `scripts/lint.sh`, `scripts/test-lint.sh`, `docs/tooling.md`, `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md`
- FOUND: `.planning/todos/completed/2026-12-21-a-skill-never-cites-a-rule-of-claude-claude-md.md`
- FOUND commits: `dceb31cc`, `8cfc1789`, `44ce64d2`, `f6040537` (each an ancestor of HEAD)

## Change after verification

The orchestrator applied two info notes of the verifier: item 3 of "Starting a quick task or batch" in `orchestrate-gsd`
no longer says "also", whose antecedent was the removed pointer, and three added lines over 120 columns are wrapped
(`docs/tooling.md`, the ADR-0029 front matter entry and its Revisit bullet).
