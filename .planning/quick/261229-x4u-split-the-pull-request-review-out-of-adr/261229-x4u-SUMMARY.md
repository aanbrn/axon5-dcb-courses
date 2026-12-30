---
phase: quick-261229-x4u
plan: 01
subsystem: docs
tags: [adr, dependency-review, dependency-submission, dependabot]

requires: []
provides:
  - "ADR-0057, the record of the required dependency review of pull requests and of the graph of a pull request"
  - "ADR-0045 narrowed to the vulnerability alerts, under the title it had before the review came in"
  - "Every live citation on the record that owns the cited rule, and the todo of 2026-12-20 closed"
affects: [quick-task F6 (ADR numbers), quick-task G7 (axoniq-testcontainer)]

actuals:
  tokens: 12348
  tasks: 2
  commits: 2
commits: 2
plan_head_before: dd0c1b32350efaf77fc55620aaeeeaa663026cb1
plan_head_after: 31dd7765cdce2bc34f6855c022c2cb818693fc3a

tech-stack:
  added: []
  patterns: []

key-files:
  created:
    - docs/adr/0057-required-dependency-review-of-pull-requests.md
    - .planning/todos/completed/2026-12-20-split-the-pull-request-review-out-of-adr-0045-or-rename-its.md
  modified:
    - docs/adr/0045-dependency-vulnerability-alerts-from-a-submitted-gradle-graph.md
    - .github/workflows/ci.yml
    - .github/workflows/dependency-submission.yml
    - scripts/ci/wait-for-dependency-snapshots.sh
    - .planning/codebase/ARCHITECTURE.md
    - .planning/codebase/INTEGRATIONS.md
    - .claude/CLAUDE.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "No new decision: the texts of the plan were applied as they stand"

requirements-completed: [DOC-03]

coverage:
  - id: D1
    description: "ADR-0057 holds the decision on the review of pull requests, and ADR-0045 holds the alerts under its first title"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "./gradlew checkAdrs on 31dd7765"
        status: pass
      - kind: other
        ref: "ADR-0057 equals the block adr-0057 of the plan, and the block adr-0045 reverse-applies, on b7952d1d"
        status: pass
    human_judgment: false
  - id: D2
    description: "Every sentence of the old ADR-0045 stands word for word in exactly one record, except the 24 listed below"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "comparison script of the plan against 8396ff1f, on 31dd7765"
        status: pass
    human_judgment: false
  - id: D3
    description: "The two workflows and the wait script differ in comment lines only, and the test of the wait and its wiring passes"
    verification:
      - kind: other
        ref: "comparison of the lines that are no comment with the merge base, on b7952d1d"
        status: pass
      - kind: other
        ref: "bash scripts/ci/test-wait-for-dependency-snapshots.sh on b7952d1d, 167 passed, 0 failed"
        status: pass
    human_judgment: false
  - id: D4
    description: "Every live citation of ADR-0045 names the record that owns the cited rule"
    requirement: DOC-03
    verification:
      - kind: other
        ref: "git grep for the citations, each hit read next to its section"
        status: pass
    human_judgment: true
    rationale: "No check compares a citation with the meaning of the section it cites. The executor read each one."
  - id: D5
    description: "The todo of 2026-12-20 lies in completed with its outcome, and unit F5 of the work plan is marked done"
    verification:
      - kind: other
        ref: "status, outcome and pending-path test, and grep for the done mark of F5, on 31dd7765"
        status: pass
    human_judgment: false

duration: 24min
completed: 2026-12-30
status: complete
---

# Phase quick-261229-x4u Plan 01: Split the pull request review out of ADR-0045 Summary

**The required dependency review of pull requests has a record of its own, ADR-0057, ADR-0045 is about the
vulnerability alerts again, and every live citation points to the record that owns what it cites.**

## Performance

- **Duration:** 24 min
- **Started:** 2026-12-29T23:35:26Z
- **Completed:** 2026-12-29T23:59:18Z
- **Tasks:** 2 of 2
- **Files changed:** 10 (220 insertions, 153 deletions), this summary not counted

## Accomplishments

- ADR-0057 decides the required job `Dependency review`, its wait and the submission of the graph of a pull request.
- ADR-0045 decides the alerts only, under the title it had before the review came in.
- The comments of `ci.yml`, `dependency-submission.yml` and the wait script, the map and `.claude/CLAUDE.md` cite the
  owning record. No workflow step and no script line changed.
- The todo of 2026-12-20 is closed and unit F5 of the work plan is marked done.

## Task Commits

1. **Task 1: The review has its own record** - `b7952d1d` (docs)
2. **Task 2: The map and CLAUDE.md name the right record, the todo is closed** - `31dd7765` (docs)

The orchestrator commits this summary.

## Old passage to new place

Line numbers mean ADR-0045 at commit 8396ff1f.

| Lines of the old ADR-0045 | Content | New place |
|---|---|---|
| 1-9 | Front matter | Stays, with the date 2026-12-30. The author's decisions of 2026-12-18 stand in both records, because the alert email was one of them |
| 11 | Title | The title of commit 0e97603f |
| 13-29 | Context: the chain, the empty graph, the Guava alert | Stays |
| 31-34 | The two open questions of the first version | The graph from `main` only: ADR-0057, Context. The alert found by hand: stays |
| 36-38 | The question | Stays without the pull request. That part is the question of ADR-0057, and a link leads there |
| 42-44, 48-52 | Six drivers (the plan says seven) | Stay |
| 45-47 | Three drivers: before the merge, forks, a graph not seen | ADR-0057 |
| 56-64, 74-80 | Options of the alerts | Stay |
| 65-73 | Options of the review | ADR-0057, one level up |
| 84-92 | Chosen options, count of the rules | Split between both |
| 94-105 | Alerts and security pull requests, transitive dependencies | Stay |
| 106-114 | The submission | Stays for `main`, with the job key. The snapshot of a pull request: ADR-0057 |
| 115-132 | Test libraries, two jobs, a workflow of its own | Stay. The last sentence, on the review that waits: ADR-0057 |
| 133-163 | The review of a pull request | ADR-0057 |
| 164-180 | Email, what is left out, OSV alerts, the Gradle run | Stay. The last sentence on the email names ADR-0057 |
| 184-189 | Four good consequences | Stay |
| 190-192 | Three good consequences of the review | ADR-0057 |
| 193-196 | A run that resolves no graph | Stays for `main`. Its sentence on pull requests goes, because line 191, now in ADR-0057, says the same |
| 197-207 | Five bad consequences of the review | ADR-0057 |
| 208-215 | Four bad consequences | Stay, one corrected |
| 219-220 | actionlint and zizmor | Stay |
| 221-224 | The shell test | ADR-0057. The guard of the job `submit`: ADR-0045 |
| 225-226 | The zizmor triggers | ADR-0057 |
| 227-229 | The proof on a pull request that changes the review or the submission | ADR-0057. ADR-0045 says in a sentence of its own that a change of the submission needs this proof, and links there |
| 230-242 | Settings drift, SBOM, constraint, no planted dependency | Stay |
| 246-260 | Measurement of 2026-12-16, the POM, GitHub's own submission | Stay |
| 261-289 | The rejected submission, measurements of 2026-12-18, both actions, no forks | ADR-0057 |
| 290-291 | The pin of the action | Stays, without the version |
| 292-298 | Revisit | The first sentence stays, the second goes to ADR-0057 |
| 299-309, 315-316 | The Guava alert, the note of 2026-12-20 | Stay |
| 310-314 | The note of 2026-12-18 | Split: the email stays, the review is ADR-0057 |
| 317-320 | The notes of 2026-12-23 and 2026-12-26 | ADR-0057 |

These 24 sentences stand word for word in neither record:

| Old sentence, by its beginning | What became of it |
|---|---|
| The title | The title of commit 0e97603f |
| "That first version left two questions open." | Dropped, because each record names its own question |
| "The graph is submitted from `main` only, so ..." | ADR-0057, Context, in the past tense |
| "And the Guava alert was found by hand, ..." | ADR-0045, Context: "The alert was found by hand, ..." |
| "The question is how the resolved dependencies ..." | Split as line 36-38 above |
| "How a pull request is reviewed:" | Dropped, because all options of ADR-0057 are about that |
| "Chosen options: the action in a workflow of its own, ...", "Then an alert exists ..." | Split between both records |
| "Eleven rules follow." | "Ten rules follow." |
| "**The submission.** ... runs on every push to `main` and on every pull request ..." | ADR-0045 for `main`, as its first version said it, ADR-0057 for pull requests |
| "The snapshot of a pull request carries ..." | ADR-0057 without the job key, which ADR-0045 explains |
| "That is what would raise a Dependabot alert ..." | "this ADR fixes every alert" is "ADR-0045 fixes every alert" |
| "Only that decision adds an `allow-ghsas` entry, ..." | "as for a dismissed alert" is "as ADR-0045 asks for a dismissed alert", and stands next to the decision it is about |
| "The review above covers the other path, ..." | "The review of ADR-0057 covers the other path, ..." |
| "On a pull request the wait then fails the review." | Dropped, as line 193-196 above says |
| "Only writers of the repository ..." | "which this ADR already accepts" is "which ADR-0045 already accepts" |
| "Bad, because the test libraries of the third rule ..." | "Bad, because the test libraries that ship today ..." |
| "`ci-success` needs `dependency-review`, ..." | Split as line 221-224 above |
| "The first version of this record rejected ..." | "The first version of ADR-0045 rejected ..." |
| "The action stays at v6.4.1 ..." | "`gradle/actions/dependency-submission` uses the commit that the `setup-gradle` and wrapper validation pins use." |
| "For the review: when the review action ..." | "Revisit when the review action ..." |
| The three sentences of the note of 2026-12-18 | ADR-0045 keeps the email and names ADR-0057. The reversed rejection is told in ADR-0057, first version of ADR-0045 |

After the first verification, commit 788eed98 made four more sentences clearer without changing what they say:

- ADR-0057, the bound of the wait: "the two submission jobs" became "the job that generates the graph and the job that
  submits it".
- ADR-0057, Consequences: "the Gradle generation" became "the Gradle build that generates the graph".
- ADR-0057, Confirmation: "ends with both jobs" became "generates and submits the graph".
- ADR-0045, Consequences: "still" went from "On `main` a missing graph shows only in the check below".

The new sentences of ADR-0057 stand in its Context and in the bullet "The graph of a pull request".

## Citations

Each citation was read next to the section it means, on the content of `31dd7765`. "Fits" means that the cited record
holds that rule.

| Place | What it means | Record | Result of reading |
|---|---|---|---|
| `ci.yml`, comment above `dependency-review` | The review | ADR-0057 (moved) | Fits |
| `ci.yml`, `fail-on-severity` | ADR-0045 fixes every alert | ADR-0045 | Fits |
| `dependency-submission.yml`, first paragraph; `dependency-graph-exclude-projects` | What is submitted, two jobs, own workflow; the excluded projects | ADR-0045 | Fits |
| `dependency-submission.yml`, second paragraph | Pull requests and forks | ADR-0057 (moved) | Fits |
| `wait-for-dependency-snapshots.sh`, header | The review | ADR-0057 (moved) | Fits |
| `ARCHITECTURE.md` and `.claude/CLAUDE.md`, `ci.yml` | The review | ADR-0057 (moved) | Fits |
| `ARCHITECTURE.md` and `.claude/CLAUDE.md`, `dependency-submission.yml` | The graph of `main`; of pull requests | ADR-0045; ADR-0057 | Fits |
| `INTEGRATIONS.md`, `ci.yml` | The review and its wait | ADR-0057 (moved) | Fits |
| `INTEGRATIONS.md`, `dependency-submission.yml` | Every push to `main`; every pull request | ADR-0045; ADR-0057 | Fits |
| `.github/SECURITY.md`; `docs/tooling.md`, GSD updates | What the alerts leave out and cover | ADR-0045 | Fits |
| `renovate.json5`; ADR-0046; ADR-0050 | How a security pull request is treated | ADR-0045 | Fits |
| `platform/build.gradle.kts`; `.planning/PROJECT.md`, INFRA-11; `STACK.md`, Jackson | The constraint in `:platform` | ADR-0045 | Fits |
| UP-0037; the todo on `axoniq-testcontainer`; unit G7 of the work plan | The bullet "Test libraries that ship today" | ADR-0045 | Fits |
| ADR-0005 | Known vulnerabilities come from the dependency alerts | ADR-0045 | Fits |

The search found no citation that this table does not list, apart from history: the audit note of 2026-12-20, the line
of unit F5 itself and the closed todo.

## Verification

Task 1. Verify 1 to 7 passed on the working tree before the commit (content of `b7952d1d`), and all of them passed again
on `b7952d1d` as the tracer gate.

| # | Command | Result | Commit |
|---|---|---|---|
| 1 | Comparison script of the plan, `python3 -I -c` | `fidelity: ok` | `b7952d1d` |
| 2 | Block adr-0057 `diff` against ADR-0057 | No difference, exit 0 | `b7952d1d` |
| 3 | `git apply -R --check` of the blocks adr-0045 and citations-ci | Exit 0 | `b7952d1d` |
| 4 | Lines that are no comment, against the merge base with `origin/main` (dcecc4a4) | No difference, exit 0 | `b7952d1d` |
| 5 | `mise x -- bash scripts/ci/test-wait-for-dependency-snapshots.sh` | 167 passed, 0 failed | `b7952d1d` |
| 6 | `mise x -- ./gradlew checkAdrs checkUpstreamRecords spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain --no-watch-fs` | BUILD SUCCESSFUL (both architecture suites FROM-CACHE on the first run, UP-TO-DATE on the second) | `b7952d1d` |
| 7 | `mise x -- scripts/lint.sh actionlint zizmor shellcheck editorconfig typos vale link-cycles link-anchors` | 8 steps, 8 passed | `b7952d1d` |

Task 2, all on the clean committed tree.

| # | Command | Result | Commit |
|---|---|---|---|
| 1 | `git apply -R --check` of the block map | Exit 0 | `31dd7765` |
| 2 | Status, outcome and pending-path test of the todo | Exit 0 | `31dd7765` |
| 3 | `grep -c` of the done mark of unit F5 | 1 | `31dd7765` |
| 4 | Comparison script of the plan | `fidelity: ok` | `31dd7765` |
| 5 | `mise x -- ./gradlew checkAdrs checkUpstreamRecords checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain --no-watch-fs` | BUILD SUCCESSFUL, `checkAdrs` and both architecture suites UP-TO-DATE | `31dd7765` |
| 6a | `mise x -- scripts/lint.sh --skip shell-tests-and-isolation` | 18 steps, 18 passed, 0 skipped | `31dd7765` |
| 6b | `mise x -- scripts/lint.sh shell-tests-and-isolation` | 1 step, 1 passed | `31dd7765` |

No Qodana, as the plan says: no Kotlin source, build script or configuration changed.

## Decisions Made

None. The texts of the plan were applied as they stand.

## Deviations from Plan

No auto-fix under rules 1 to 4. The differences from the plan:

1. Every Gradle call has `--no-watch-fs`, and the whole lint ran as two halves side by side, both as the dispatch asked.
2. The old-to-new table says six drivers where the plan says seven. Lines 42-44 and 48-52 of the old record hold six, and
   so does the new ADR-0045. The records themselves match the plan's texts.
3. The Citations table of the plan says that ADR-0005 cites ADR-0045 only on `main`. This branch now sits on dcecc4a4, so
   the citation is in the checkout. It cites a part that stays.

## Issues Encountered

- `checkUpstreamRecords` reminds that UP-0018, UP-0021 and UP-0026 are fixed upstream while their workarounds stand.
  Not caused by this task and not touched.
- Vale printed five warnings in ADR-0030, ADR-0050 and `docs/agent-skills-survey.md`. None of these files changed.
- Seen and left as it is: ADR-0045 still links `gradle/actions` sources at 8da46b539 (v6.4.1), and ADR-0057 holds the
  measurement that names v6.4.1, while the pins are at v6.5.0. Both texts moved or stayed word for word.

## Known Stubs

None.

## User Setup Required

None - no external service configuration required.

## Next Phase Readiness

- The pull request changes three governed files (`ci.yml`, `dependency-submission.yml`,
  `scripts/ci/wait-for-dependency-snapshots.sh`), so it needs the `governance-approved` label.
- `.planning/STATE.md`, `.planning/ROADMAP.md` and `.planning/REQUIREMENTS.md` are untouched. They belong to the
  orchestrator.

---
*Phase: quick-261229-x4u*
*Completed: 2026-12-30*

## Self-Check: PASSED

The created files exist, and `b7952d1d` and `31dd7765` are ancestors of HEAD.
