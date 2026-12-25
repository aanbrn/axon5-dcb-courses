---
phase: quick-261225-kyd
plan: 01
subsystem: infra
tags: [detekt, yaml-anchor, static-analysis]

requires: []
provides:
  - "One list of test source globs in config/detekt/detekt.yml, taken by five rules through the YAML anchor testSources"
affects: [tooling, test-suites]

actuals:
  tokens: 1152
  tasks: 1
  commits: 1
commits: 1
plan_head_before: 2651acfdd1456074c8ac970d576945be68023a4e
plan_head_after: d7eece5d1ae0d4ffcad357fbda13d0dcd2903004

tech-stack:
  added: []
  patterns:
    - "A list that several detekt rules share is anchored at its first use, because detekt rejects an unknown top-level key"

key-files:
  created: []
  modified:
    - config/detekt/detekt.yml

key-decisions:
  - "The list is anchored at UndocumentedPublicFunction, its first use, and not at a top-level key (planner probe: detekt rejects an unknown key)"

patterns-established: []

requirements-completed: [TEST-13]

coverage:
  - id: D1
    description: "The test source globs stand once and four rules take them by alias"
    requirement: TEST-13
    verification:
      - kind: other
        ref: "grep -cF '\"**/test/**\"' config/detekt/detekt.yml (1); grep -cF 'excludes: *testSources' config/detekt/detekt.yml (4)"
        status: pass
    human_judgment: false
  - id: D2
    description: "detekt gets the same configuration as before for every rule"
    requirement: TEST-13
    verification:
      - kind: other
        ref: "ruby -ryaml comparison of the parsed file with git show origin/main:config/detekt/detekt.yml (exit 0)"
        status: pass
    human_judgment: false
  - id: D3
    description: "All five rules still report in main code and stay silent in the test sources, and every module passes with the changed file"
    requirement: TEST-13
    verification:
      - kind: other
        ref: "planted-findings run through the detekt tasks of six source sets"
        status: pass
      - kind: other
        ref: "mise x -- ./gradlew build spotlessCheck --console=plain"
        status: pass
    human_judgment: false

duration: 23min
completed: 2026-12-25
status: complete
---

# Quick task 261225-kyd: Write the test source globs of config/detekt/detekt.yml once

**The five detekt rules that skip test sources now share one list of twelve globs through the YAML anchor
`testSources`, and the parsed configuration is the same as before.**

## Performance

- **Duration:** 23 min, of which two full builds took about 20
- **Started:** 2026-12-25T11:00:28Z
- **Completed:** 2026-12-25T11:23:04Z
- **Tasks:** 1
- **Files modified:** 1

## Accomplishments

- A new or renamed test suite now needs one edit in `config/detekt/detekt.yml` instead of five.
- A planted class proved that no rule lost its excludes and that all five still report in main code.
- The two comments of the file say why the list stands inside a rule and cite the convention plugins that own the suite
  names.

## Task Commits

1. **Task 1: Anchor the test source globs once and prove that every rule keeps its excludes** - `d7eece5d` (refactor)

SUMMARY.md is not committed, as the batch brief says.

## Planted run

The command, with the script of the plan's `<planted_findings>` saved outside the checkout:

```text
bash /private/tmp/claude-501/s/981678287455/scratchpad/kyd.KQi9VH/planted.sh
```

Its table, equal to the expected one row by row. It ran twice, before and after the comment fix of Deviations, with the
same result. `git status --porcelain` listed only `config/detekt/detekt.yml` after each run.

```text
gradle exit: 1
   1 PlantedArchitectureTest.kt EndOfSentenceFormat
   1 PlantedComponentTest.kt EndOfSentenceFormat
   1 PlantedFunctionalTest.kt EndOfSentenceFormat
   1 PlantedIntegrationTest.kt EndOfSentenceFormat
   1 PlantedMain.kt EndOfSentenceFormat
   1 PlantedMain.kt FunctionNaming
   1 PlantedMain.kt SpreadOperator
   1 PlantedMain.kt TooManyFunctions
  12 PlantedMain.kt UndocumentedPublicFunction
   1 PlantedMain.kt UndocumentedPublicProperty
   1 PlantedTest.kt EndOfSentenceFormat
```

## Verification

Every command ran on the content that `d7eece5d` commits (SHA-1 of the file `de58d756cacf3e0cc3d806817fc3121d694420cb`).

| Command | Result |
| --- | --- |
| `ruby -ryaml -e 'old = YAML.load(IO.popen(%w[git show origin/main:config/detekt/detekt.yml], &:read)); exit(old == YAML.load_file("config/detekt/detekt.yml"))'` | exit 0 (`origin/main` at `245e3001`) |
| `grep -cF '"**/test/**"' config/detekt/detekt.yml` | 1 |
| `grep -cF 'excludes: *testSources' config/detekt/detekt.yml` | 4 |
| `bash .../planted.sh` | the table above |
| `mise x -- ./gradlew build spotlessCheck --console=plain` | `BUILD SUCCESSFUL in 9m 37s`, the four TestKit lanes of `:build-logic:check` executed |
| pre-commit hook of the commit | format, gitleaks, reuse, typos and editorconfig passed |

Not run:

- Qodana, because no Kotlin or Gradle file changes (plan).
- `mise x -- scripts/lint.sh`, which the orchestrator runs before the push of the batch branch (plan).

ADR-0029 review questions on the whole file: yes to all four. It has one purpose (the overrides of detekt's defaults),
the globs stand once, the comments cite only owners, and `detekt.yml` is the name detekt's documentation uses.

## Decisions Made

None beyond the plan.

## Deviations from Plan

**1. [Rule 1 - Bug] Doubled blank comment line in the header**

- **Found during:** Task 1, reading the diff while the first full build ran
- **Issue:** my edit left two bare `#` lines where the plan's target shape has one
- **Fix:** removed one line, then repeated the tree comparison, both counts, the planted run and the full build
- **Committed in:** `d7eece5d` (fixed before the commit)

**2. Commit trailer names another model than the batch brief**

- The brief asks for `Claude Opus 5.6`. The commit says `Co-Authored-By: Claude Sonnet 5.6`, the model that wrote it and
  the line that the harness attribution gave this agent.

**3. `gradle-skills:gradle-best-practices` loaded, no audit run**

- The task asked to load it. Its audit covers build scripts and properties, and this item changes only a detekt YAML
  file.

**Impact on plan:** none on the result.

## Citations of the moved list outside this item

No other copy of the globs exists. These places cite the list, stay true and need no edit:

- `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`, the comment above `checkStaleSuppressions`: the
  shared config excludes rules per source set.
- `docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md`: the `naming.FunctionNaming` exclude for test sources.
- `.planning/STATE.md`, the decisions of Phase 01 and of quick task 261127-8xv on the test exclusions (records).
- `GradleFixture.kt` of the build-logic functional tests copies the whole file into its fixtures and names no glob.

## Left for the follow-up task of the batch

- `governance/governed-paths.txt` and `.claude/settings.json` need nothing for this item.
- The orchestrator moves the todo `2026-12-20-write-the-test-source-globs-of-config-detekt-detekt-yml-once` after the
  merge. `.planning/STATE.md` lists it as pending.
- The pull request of the batch needs the `governance-approved` label, because `config/detekt/**` is governed.

## Observation, not acted on

The defaults of detekt 2.0.0-alpha.8 name two more test source sets, `androidHostTest` and `webTest` (planner probe).
The shared list leaves them out as before, because the item keeps the same excludes and no module of this JVM
repository has such a source set.

## Self-Check: PASSED

- FOUND: `config/detekt/detekt.yml` with the anchor, committed
- FOUND: `d7eece5d` as the one commit since `2651acfd`
