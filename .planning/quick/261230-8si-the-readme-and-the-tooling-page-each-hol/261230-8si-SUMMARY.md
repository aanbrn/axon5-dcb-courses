---
phase: quick-261230-8si
plan: 01
subsystem: docs
tags: [documentation, adr, renovate, readme]

requires: []
provides:
  - "One list of the install-and-build steps: Getting started of docs/tooling.md, linked from the README"
  - "docs/local-runtime.md in the place of docs/quick-start.md"
  - "ADR-0050 as the owner of the Renovate rebase rule"
  - "ADR-0029 as the only text that says when the review questions are asked"
affects: [codebase-map, openssf-best-practices-entry, unit-F8, unit-F10]

actuals:
  tokens: 9960
  tasks: 3
  commits: 4

plan_head_before: 48553c781ae97e294186d89640121480a76c83f4
plan_head_after: 8e2a30a9a4615158b996f743ffa5319887fcb221

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - docs/local-runtime.md
  modified:
    - README.md
    - docs/tooling.md
    - .github/CONTRIBUTING.md
    - docs/adr/0050-routine-renovate-updates-cost-little-review-and-ci-time.md
    - docs/adr/0005-axon-server-licence-and-platform-token.md
    - renovate.json5
    - .claude/skills/update-dependencies/SKILL.md
    - .claude/skills/add-project-skill/SKILL.md
    - docs/templates/adr.md
    - docs/templates/doc-page.md
    - backend/command-service/src/main/resources/application.yml
    - .planning/PROJECT.md

key-decisions:
  - "ADR-0050, not ADR-0046, owns the Renovate rebase rule (the plan records the author's confirmation of 2026-12-30)"

requirements-completed: [DOC-03, TOOL-01, CICD-04]

coverage:
  - id: D1
    description: "A newcomer goes from the README to one list of install-and-build steps and to the page Local runtime; the README, the contributing guide and the runtime page repeat none of the steps"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "git apply -R --check of the blocks start and contributing"
        status: pass
      - kind: other
        ref: "git grep -nE 'quick-start\\.md' outside .planning, ADR-0005 and ADR-0029 (exit 1)"
        status: pass
      - kind: other
        ref: "scripts/lint.sh link-cycles link-anchors"
        status: pass
    human_judgment: true
    rationale: "Whether the pages lead a newcomer clearly is the author's judgment; the steps were not followed again on a fresh clone by the executor (the planner did that, see the evidence of the plan)"
  - id: D2
    description: "The tooling page, the two templates and the skill add-project-skill no longer say when to ask the review questions"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "git apply -R --check of the block trigger"
        status: pass
      - kind: other
        ref: "scripts/lint.sh skill-mapping claude-md link-cycles link-anchors"
        status: pass
    human_judgment: false
  - id: D3
    description: "Renovate reads the same configuration as before"
    requirement: "CICD-04"
    verification:
      - kind: other
        ref: "json5 parse of renovate.json5 at dcecc4a4 and now, assert.deepStrictEqual"
        status: pass
      - kind: other
        ref: "scripts/lint.sh renovate"
        status: pass
    human_judgment: false
  - id: D4
    description: "ADR-0050 holds the rebase rule with its reason, limits, consequences and evidence, and the other places cite it"
    requirement: "CICD-04"
    verification:
      - kind: other
        ref: "git grep -l -e rebaseWhen -e prHourlyLimit -e commitHourlyLimit lists only ADR-0050 and renovate.json5 outside .planning"
        status: pass
      - kind: other
        ref: "./gradlew checkAdrs"
        status: pass
    human_judgment: true
    rationale: "No test reads the meaning of the record; its clarity is confirmed by the author alone"
  - id: D5
    description: "The four todos are in .planning/todos/completed with their outcomes, and unit F7 of the work plan is marked done"
    verification:
      - kind: other
        ref: "git apply of the block records, then ls of .planning/todos (the four in completed, none in pending)"
        status: pass
    human_judgment: false

duration: 20min
completed: 2026-12-30
status: complete
---

# Quick task 261230-8si: one owner for each subject of the README and the tooling page Summary

**The README links one list of install-and-build steps, the runtime page is `docs/local-runtime.md`, ADR-0050 owns the
Renovate rebase rule, and only ADR-0029 says when the review questions are asked.**

## Performance

- **Duration:** about 20 minutes, the SUMMARY and the last lint excluded
- **Started:** 2026-12-30T00:21:46Z
- **Tasks:** 3
- **Files changed:** 19, renames counted once

## Task Commits

1. **Task 1: one list of steps and the page Local runtime** - `7c220534` (docs)
2. **Task 2: only ADR-0029 says when the review questions are asked** - `4351efa9` (docs)
3. **Task 3: ADR-0050 owns the rebase rule** - `9f42568a` (docs)
4. **Task 3: the four todos are closed** - `8e2a30a9` (docs)

## Verification

Each pre-commit command ran on the staged content that became the named commit. Every Gradle call also had
`--console=plain --no-watch-fs`.

**Task 1, `7c220534`** (run before the commit and again after it, as the tracer gate)

- `git apply -R --check` of the blocks start and contributing: ok.
- `git grep -nE 'quick-start\.md' -- . ':!.planning' ':!docs/adr/0005-*' ':!docs/adr/0029-*'`: exit 1, no live mention.
- `./gradlew checkAdrs checkToolingInventory spotlessCheck :architecture-rules:architectureTest
  :code-rules:architectureTest :command-service:check`: `BUILD SUCCESSFUL`, 90 actionable tasks, 35 executed, 51 from
  cache. The `test`, `componentTest` and `integrationTest` of `:command-service` and both architecture suites came from
  the Gradle build cache, so this run started no Axon Server container.
- `scripts/lint.sh typos vale editorconfig link-cycles link-anchors`: 5 passed.

**Task 2, `4351efa9`**

- `git apply -R --check` of the block trigger: ok.
- `./gradlew checkAdrs checkToolingInventory spotlessCheck`: `BUILD SUCCESSFUL`.
- `scripts/lint.sh typos vale editorconfig skill-mapping claude-md link-cycles link-anchors`: 7 passed.

**Task 3, `9f42568a`**

- Precondition: the `grep -c` of the author's answer printed 1.
- `git apply -R --check` of the blocks renovate and rebase: ok.
- Comparison of the parsed `renovate.json5` with `dcecc4a4`: equal (exit 0).
- The owner grep of the plan: exit 0, only ADR-0050 and `renovate.json5`.
- `./gradlew checkAdrs checkToolingInventory spotlessCheck :architecture-rules:architectureTest
  :code-rules:architectureTest`: `BUILD SUCCESSFUL`.
- `./gradlew checkUpstreamRecords`: `BUILD SUCCESSFUL`.
- `scripts/lint.sh renovate typos vale editorconfig claude-md link-cycles link-anchors`: 7 passed. The validator warns
  that RE2 is not usable and exits 0.
- `renovate --platform=local --dry-run=extract` and `--dry-run=lookup` (pinned 45.44.5): both exit 0, 198 dependencies
  in 58 files over six managers.

**`8e2a30a9`**

- `scripts/lint.sh typos vale editorconfig` on the staged records: 3 passed.
- The whole lint on the clean committed tree, in two halves side by side: `scripts/lint.sh --skip
  shell-tests-and-isolation` 18 of 18 passed, and `scripts/lint.sh shell-tests-and-isolation` passed in 789 s. Both exit
  0, and `HEAD` was the same before and after.

Vale reports 0 errors and 5 warnings on the whole tree. Its warning on ADR-0050 (the range of dates in Consequences)
was there before this task changed the file.

Qodana was not run, as the plan decides: no Kotlin or Gradle file changed.

## Decisions Made

None beyond the plan. The texts of its six blocks were applied as they stand.

## Deviations from Plan

**1. [Rule 2 - required check] Renovate dry runs added to Task 3**

- **Found during:** Task 3
- **Issue:** the skill verify-before-commit asks for extract and lookup dry runs after a change of `renovate.json5`, and
  the plan does not name them.
- **Fix:** ran both on the staged tree, without a token.
- **Limit:** without a GitHub token Renovate warns `GitHub token is required for some dependencies`, so the lookups that
  need GitHub are missing from the run. No run compared the old and the new configuration: the parsed values are equal.
- **Files modified:** none

**Total deviations:** 1 (an added check). No change of scope.

## Issues Encountered

None.

## Steps of the orchestrator

Not run by the executor. Before the pull request, which needs the label `governance-approved` for `renovate.json5` and
`.github/CONTRIBUTING.md`:

1. Remove the rows of the four todos from `.planning/STATE.md`.
2. After `main` has been merged into the branch, repeat the second verify command of Task 1.
3. After the lane that owns the codebase map has merged, change line 37 of `.planning/codebase/STRUCTURE.md`:
   `quick-start.md` becomes `local-runtime.md`. When that lane merges later, the line goes into the next docs change.

After the merge, three answers of the [OpenSSF Best Practices entry](https://www.bestpractices.dev/projects/17370) link
`docs/quick-start.md` on `main`. The skill change-outside-services applies, so the author sees this delta first:

| Answer | Change |
| ------ | ------ |
| `documentation_basics_justification` | "The README and the quick start explain" becomes "The README and the pages it links explain", and the link names `docs/local-runtime.md` |
| `test_justification` | "The README and quick start show how to run them" becomes "The tooling page shows how to run them", and the link names `docs/tooling.md` |
| `test_invocation_justification` | the link names `docs/tooling.md` |

## Known Stubs

None.

---
*Quick task: 261230-8si*
*Completed: 2026-12-30*

## Self-Check: PASSED

The four commits are ancestors of `HEAD`, `docs/local-runtime.md` exists, `docs/quick-start.md` is gone, the four todos
are in `.planning/todos/completed` and unit F7 is marked done.
