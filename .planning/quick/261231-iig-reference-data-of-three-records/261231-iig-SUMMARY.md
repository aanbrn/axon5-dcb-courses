---
phase: quick-261231-iig
plan: 01
subsystem: docs
tags: [adr, detekt, qodana, testkit]

requires: []
provides:
  - ADR-0018, ADR-0033 and ADR-0035 without copies of data that another place owns
  - ADR-0035 without the duty to run the probe corpus again for every release of detekt or Qodana
affects: [retellings todo of 2026-12-30, work plan unit F11]

actuals:
  tokens: 9740
  tasks: 3
  commits: 3
plan_head_before: 6f8832af0ca712b1d83948debb42d8e89591a2bb
plan_head_after: f8734c2859fe07911576a2c930653ee9daa0b240

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - .planning/todos/completed/2026-12-19-review-the-reference-appendices-of-adr-0035-0033-and-0018.md
  modified:
    - docs/adr/0018-qodana-profile-and-axon-framework-plugin.md
    - docs/adr/0033-execution-of-the-build-logic-testkit-suite.md
    - docs/adr/0035-detekt-rule-set-and-stale-suppression-gate.md
    - .claude/skills/update-dependencies/SKILL.md
    - .planning/todos/pending/2026-12-30-remove-every-retelling-of-a-decision-that-an-adr-owns.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "ADR-0035: the probe corpus no longer runs for every new release of detekt or Qodana; the overlap is revisited when somebody wants to switch off a rule or inspection because of it (recommended by the agent, agreed by the author on 2026-12-31)"
  - "ADR-0035: all four compiler-duplicate rules stay after the revisit for detekt 2.0.0-alpha.8"

patterns-established: []

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "ADR-0018, ADR-0033 and ADR-0035 cite the owner of the data instead of copying it, and the measurements that the plan lists name their day"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "git apply -R --check build/iig/copies.patch"
        status: pass
      - kind: other
        ref: "grep of the plugin checksum over docs finds nothing"
        status: pass
      - kind: other
        ref: "git diff -G'^[|]' 44f735e0 of ADR-0033 and ADR-0035 is empty"
        status: pass
      - kind: other
        ref: "./gradlew checkAdrs spotlessCheck architectureTest"
        status: pass
    human_judgment: true
    rationale: "Whether a reader still finds why each decision was made is a judgment about the text that no check asserts"
  - id: D2
    description: "No text asks for a run of the whole probe corpus, and the update-dependencies skill no longer copies the list of records with a year.minor trigger"
    requirement: "DOC-03"
    verification:
      - kind: other
        ref: "git apply -R --check build/iig/trigger.patch"
        status: pass
      - kind: other
        ref: "grep -q 'year.minor' on ADR-0035 exits 1"
        status: pass
      - kind: other
        ref: "./gradlew checkAdrs spotlessCheck architectureTest"
        status: pass
    human_judgment: false
  - id: D3
    description: "The todo of 2026-12-19 is closed with its outcome, unit F11 has its done line and the retellings todo holds the finds"
    verification:
      - kind: other
        ref: "git apply -R --check build/iig/records.patch"
        status: pass
      - kind: other
        ref: "mise x -- scripts/lint.sh, run as two halves"
        status: pass
    human_judgment: false

duration: 12min
completed: 2026-12-31
status: complete
---

# Phase quick-261231-iig Plan 01: Reference data of three records Summary

**ADR-0018, ADR-0033 and ADR-0035 now cite the owners of the data they copied, date what was measured, and ADR-0035 no
longer asks to run the detekt and Qodana probe corpus again for every release.**

## Performance

- **Duration:** 12 min
- **Started:** 2026-12-31T06:58:37Z
- **Completed:** 2026-12-31T07:10:43Z
- **Tasks:** 3
- **Files modified:** 8 paths, among them the old and the new path of the moved todo

## Task Commits

1. **Task 1: Take the copies out of the three records and date what was measured** - `36e65fdf` (docs)
2. **Task 2: End the regular runs of the probe corpus** - `50934bf6` (docs)
3. **Task 3: Close the todo and run the gates** - `f8734c28` (docs)

The tracer gate after Task 1: the run is interactive with `human_verify_mode` `end-of-phase`, and the task has only
automated checks. They passed on the content committed as `36e65fdf`, so the expansion tasks followed without a
checkpoint.

## Verification

"Tree of X" means that the command ran on the staged or working content that was then committed as X, before the commit.
Every Gradle call ran as `mise x -- ./gradlew <tasks> --no-watch-fs --console=plain`.

| Command | Result | Ran on |
|---|---|---|
| `git apply -R --check build/iig/copies.patch` | exit 0 | tree of `36e65fdf` |
| grep of the plugin checksum over `docs`, then `test $? -eq 1` | exit 0, no copy | tree of `36e65fdf`, again `f8734c28` |
| `git diff --quiet -G'^[\|]' 44f735e0 -- <ADR-0033> <ADR-0035>` | exit 0, no table row changed | tree of `36e65fdf`, again `50934bf6` and `f8734c28` |
| `checkAdrs spotlessCheck architectureTest` | BUILD SUCCESSFUL | tree of `36e65fdf` |
| `git apply --check build/iig/trigger.patch` (precondition) | exit 0 | `36e65fdf` |
| `git apply -R --check build/iig/trigger.patch` | exit 0 | tree of `50934bf6`, again `f8734c28` |
| `grep -q 'year.minor' <ADR-0035>`, then `test $? -eq 1` | exit 0, no trigger | tree of `50934bf6`, again `f8734c28` |
| `checkAdrs spotlessCheck architectureTest` | BUILD SUCCESSFUL | tree of `50934bf6` |
| `git apply -R --check build/iig/records.patch` | exit 0 | tree of `f8734c28`, again `f8734c28` |
| `test ! -e <pending todo of 2026-12-19>` | exit 0 | `f8734c28` |
| `spotlessCheck` | BUILD SUCCESSFUL | tree of `f8734c28` |
| `checkAdrs spotlessCheck architectureTest` | BUILD SUCCESSFUL | `f8734c28` |
| `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 19 steps passed, among them `claude-md` (with the GSD of the main checkout), `link-anchors` and `link-cycles` | `f8734c28` |
| `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step passed | `f8734c28` |

`checkAdrs` executed in the runs on the trees of `36e65fdf` and `50934bf6` and was up to date on `f8734c28`. The three
`architectureTest` tasks came from the build cache or were up to date in every run; a search of their sources and input
declarations found no rule that reads `docs/adr`.

No Qodana, as the plan says: no Kotlin, Gradle or other analysed file changed.

`git diff --stat --no-renames b30e044b` on `f8734c28` listed the eight paths of `files_modified` and the plan, nothing
else. `.claude/CLAUDE.md`, `.planning/STATE.md` and every governed file are unchanged.

## The cut inputs of ADR-0033 compared with the script

Each fact that left ADR-0033 stands in `scripts/ci/functional-test-inputs.sh`, so nothing was lost.

| Fact cut from the record | Where the script holds it |
|---|---|
| Group 1: `build-logic`, the settings, the properties, the version catalog, the wrapper, the daemon JVM criteria, `.java-version` | `INPUTS`, block 1 (also `gradlew`) |
| Group 3: the mise locations that `governance/governed-paths.txt` names | the loop over `governed_globs`, and header point 3 |
| Of `mise.toml` and `mise.lock` the job reads only `min_version`, `[settings]`, `[env]` and two tool entries | header point 3 |
| The two tools `aqua:mvdan/sh` and `aqua:tamasfe/taplo`, the `install_args` of setup-mise | `JOB_TOOLS` and its comment |
| Base and head compared with `tomllib` under `python3 -I` after dropping the other tools | header "The mise comparison", `TOML_COMPARE` and its comment |
| A change of `min_version`, another table or the job tools' entries counts | header point 3 and "The mise comparison" |
| `.mise/locks` holds sidecar lock files of npm and pipx tools and is no input | header point 3 |

For the included mode: `includeBuildLogic = true` stands in `CiMavenMirrorFunctionalTest` only, its four included-mode
tests share that fixture, and `a second run with the init script reuses the configuration cache` holds the lock across
both runs.

## Other facts checked against their owners

- The plugin jar checksum stands in the summary of quick task 261126-pf1, with `0f2e7e2`, 53 modules and about 2 minutes.
- ADR-0046 decides the seven days of the cooldown.
- UP-0016 and UP-0017 date their observations by release, and UP-0017 holds the count of 597.
- The summary of 261128-j6u holds the unchanged rerun (about 2 s) and the forced rerun (about 8 s).
- `m4x-evidence`, `d05-evidence` and `ol9-evidence` under `~/.cache/axon5-dcb-courses/` do not exist.
- detekt 2.0.0-alpha.8 arrived with `1e6345e9` on 2026-12-18.

## The alpha.8 probe

Copied from the plan. The planner made that run, and the executor did not repeat it.

The trigger of the compiler-duplicate rules was due for detekt 2.0.0-alpha.8, and ADR-0035 records its result. The
planner ran it on 2026-12-31 in a scratch clone of 44f735e0 with Gradle 9.9.4.

The probe was one file, `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/Probe.kt`. It held first
`value!!.length`, `value?.length` and `value as Int` on a `String` parameter and the continuation form
`val x = 1 + 2`, then `+ 3 + 4` on the next line; afterwards only the standalone `+2`. Every command ran as
`mise x -- ./gradlew -p build-logic <tasks> --no-watch-fs --console=plain`.

| Tasks | File | Printed |
|---|---|---|
| `compileKotlin` | the four constructs | `BUILD SUCCESSFUL`, no diagnostic |
| `detektMain` | the four constructs | 5:40 `UnnecessaryNotNullOperator`, 8:42 `UnnecessarySafeCall`, 11:37 `UnsafeCast`, 16:5 `UnusedUnaryOperator`, twice `MagicNumber`, `BUILD FAILED` |
| `compileKotlin` | `+2` | `Probe.kt:7:5 Expression is unused.`, `warnings found and -Werror specified`, `BUILD FAILED` |
| `detektMain -x compileKotlin` | `+2` | 7:5 `This '+2' is not used [UnusedUnaryOperator]`, `BUILD FAILED` |

One run of the second command failed without a finding and left a heap dump of the Gradle process. Its repetition
printed the findings above.

The rule sets came from `default-detekt-config.yml` in the two `detekt-core` jars, compared by a script. alpha.7 has 237
rules and alpha.8 has 238. By default the same 129 are active in both, and with `config/detekt/detekt.yml` the same 142.
The new rule, `RedundantExplicitOperatorCall`, is inactive. The only rule with "Suppress" in its name is
`ForbiddenSuppress`, so there is still none for an unused suppression.

Only the matrix rows build-logic `compileKotlin` at its own language version and `detektMain` of build-logic were
repeated. The rows of the modules, of the precompiled script plugins, of the two other compilations of build-logic and
of the raised language versions were not, and neither was anything with Qodana. The conclusion does not need them: a
rule goes only when every compilation fails on what it reports, so one compilation that stays silent keeps the rule.

## Decisions Made

None by the executor. The decision to end the regular runs of the corpus was recommended by the agent and agreed by the
author before execution.

## Deviations from Plan

No file differs from what the plan's patches and verb produce. The runs differ from the plan's commands as follows:

- `architectureTest` also ran before the commits of Tasks 1 and 2, because `verify-before-commit` asks for it when
  `docs/adr/` changes. `spotlessCheck` also ran before the commit of Task 3.
- Every Gradle call had `--no-watch-fs`, and the lint ran as two halves side by side, both as the dispatch asked.
- The table-row check of Task 2 was not run between applying its patch and the commit; it ran on `50934bf6` afterwards.

**Total deviations:** 0 auto-fixed.

## Issues Encountered

None that blocked. One thing seen while reading the changed sections, applied as the plan has it: in ADR-0033 the
first of the three input groups is now a bold title with no sentence under it, while the other two have one.

After the merge the orchestrator gave that group its sentence (`cebc150d`) and corrected what the first verification
found: a copied count and a copied tool list in ADR-0033, the place of the jar checksum and the version in the Sentry
finding in ADR-0018, and the reach of the alpha.8 probe in ADR-0035.

## Left for the orchestrator

- `.planning/STATE.md`, line 156, still lists the todo of 2026-12-19 as pending and links to its old path.
  `link-anchors` passed with it.

## User Setup Required

None - no external service configuration required.

---
*Phase: quick-261231-iig*
*Completed: 2026-12-31*

## Self-Check: PASSED

- FOUND: `36e65fdf`, `50934bf6` and `f8734c28` in the history of HEAD.
- FOUND: the completed todo of 2026-12-19 and the three records.
