---
phase: quick-270101-dc7
plan: 01
subsystem: tooling
tags: [gsd, graphify, knowledge-graph, adr, citations]
requires:
  - phase: quick-261216-k8y
    provides: the table of 30 citations of ADR-0014 and of 11 copies of rules
  - phase: quick-261216-l5e
    provides: the table of repointed citations
provides:
  - a report on what the GSD knowledge graph finds, misses and costs on two base commits, with one recommendation
affects: [graphify setting of .planning/config.json, search for the citations of a moved rule]
actuals:
  tokens: 6200
  tasks: 2
  commits: 1
tech-stack:
  added: []
  patterns: []
key-files:
  created:
    - .planning/quick/270101-dc7-the-summary-of-this-task-reports-what-th/270101-dc7-SUMMARY.md
  modified:
    - .planning/todos/completed/2026-12-16-try-the-gsd-knowledge-graph-against-git-grep.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
key-decisions:
  - "Recommendation only, the author decides: keep the GSD knowledge graph disabled and keep git grep for the citations of a moved rule"
requirements-completed: [AIDEV-05]
coverage:
  - id: D1
    description: "A verdict for each of the 30 and 12 known citations and the 14 places that name no ADR, and the 16 numbers"
    verification:
      - kind: other
        ref: "report_check of 270101-dc7-PLAN.md against h3-evidence/rows.tsv"
        status: pass
    human_judgment: false
  - id: D2
    description: "One recommendation with its reasons, for the author to decide"
    verification: []
    human_judgment: true
    rationale: "Whether to enable the graph is the author's decision; no check can take it"
  - id: D3
    description: "No container, image, clone, command or setting of the trial is left on the machine, and graphify is enabled nowhere in the repository"
    verification:
      - kind: other
        ref: "second automated command of Task 2 of 270101-dc7-PLAN.md"
        status: pass
    human_judgment: false
  - id: D4
    description: "The todo of the trial is completed and unit H3 of the work plan says done"
    verification:
      - kind: other
        ref: "todo and work plan check in the third automated command of Task 2 of 270101-dc7-PLAN.md"
        status: pass
    human_judgment: false
duration: 70min
commits: 1
plan_head_before: 258523cedc669b2471971765a6e8a6e85cb860e3
plan_head_after: 4e8253c74549cc966b7160213455aafd26e865e4
completed: 2027-01-01
status: complete
---

# Quick Task 270101-dc7: Try the GSD knowledge graph against git grep Summary

**Of 13 known citations of ADR rules that had moved, the GSD knowledge graph led to the line for 1 and had nothing for 8. It found no citation that `git grep` had not printed, so the recommendation is to leave it disabled for this search.**

When a rule moves from one ADR to another, somebody has to find every place that cites it. Today that takes `git grep`
on the ADR number and then reading each hit. GSD can build a map of the repository, the knowledge graph, and answer
questions about it. This report says whether that map saves the work.

It does not. The graph sees only citations written as Markdown links, and most citations here are plain text such as
`ADR-0014`. It also never says which rule a place cites, so reading each place stays.

## What the trial did

- **The graph.** The command `graphify update .` reads the code and the Markdown without a model. It records points
  (files, headings, code symbols) and connections between them, such as a Markdown link from one page to another.
- **The question.** `gsd-tools graphify query ADR-0014` takes every point whose name holds that text and adds
  everything within two connections.
- **The known answers.** Two finished tasks left tables of citations. Each graph was built at the base commit of its
  task: `1d7cb5d3` for the 30 citations of ADR-0014 and 11 copies of its rules, and `99a5c051` for 12 citations of
  ADR-0014, ADR-0003 and ADR-0006 and 3 more copies.
- **The versions.** The package `graphifyy` 0.9.133 with 30 dependencies, and GSD 1.25.0.
- **The isolation.** The package ran in a container without network, on a copy of a throwaway clone. Nothing was
  installed on the machine, and the feature was enabled in that clone only.
- **The limits.** One version, two CPU cores of a busy machine, and no model pass over the documents. The trial asked
  about citations only. The GSD planner asks with a keyword of the phase goal, for related files, affected parts and links
  between documents, and the trial did not test that.
  The known citations had been collected with `git grep`, so the trial shows what the graph adds to them or misses, and
  not what `git grep` itself would miss.

## What the graph finds and misses

Each known citation has one of four verdicts:

- `line`: the graph leads to the cited line;
- `file`: it leads to the file, through another line of it;
- `listed`: the answer names the file, but holds no connection from the file to the ADR;
- `absent`: the answer does not have the file.

The two tables have 42 rows, and not every row cites a rule that had moved:

| Rows                                        | Number | `line` | `file` | `listed` | `absent` |
| ------------------------------------------- | ------ | ------ | ------ | -------- | -------- |
| The rule had moved                          | 13     | 1      | 3      | 1        | 8        |
| The same citation again, at the second base | 6      | 0      | 3      | 0        | 3        |
| The rule had stayed                         | 15     | 3      | 2      | 0        | 10       |
| A record that cites no rule                 | 8      | 0      | 0      | 0        | 8        |
| **All rows**                                | **42** | **4**  | **8**  | **1**    | **29**   |

The graph treats them all alike, so the five reasons below are counted over all 42.

1. **Only Markdown links count.** 11 of the 42 citations are links: 4 `line`, 6 `file`, 1 `listed`. The other 31 are
   plain text: 29 `absent` and 2 `file`, both only because another line of the same file holds a link.
2. **Two pages keep one connection.** `docs/tooling.md` links to ADR-0014 on lines 928 and 1025, and only line 928 is
   recorded. When two pages link to each other, one direction was lost: the citation of ADR-0006 in ADR-0024 and the
   citation of ADR-0003 in ADR-0015. Outside `.planning/`, 7 link lines of 3 files point to ADR-0014 and the graph has
   3 connections. For ADR-0003 it is 8 lines of 6 files and 5 connections, for ADR-0006 3 lines of 2 files and 1.
3. **Nothing new.** Every connection into the three ADRs is on a line that `git grep` prints. Of the 14 places that
   restate a rule without naming an ADR, the answers found none.
4. **No rule is named.** Each connection into an ADR goes from a whole page to a whole page and carries a line number
   and the word `references`. No answer can say which rule of the ADR a place cites.
5. **Some files are not read at all.** `.gitignore` and `.properties` files have no point in the graph. 5 of the 30
   citations and 1 of the 12 sit in such a file.

## The answers: size and noise

An answer is long, and much of it is the planning history of the project. Points and connections count everything in
the answer, the headings of the ADR included. The `git grep` column is a search for the ADR number and its file name,
without the planning history and the ADR itself. The search that prints all 42 citations has no such limit and is
longer: 265 to 607 lines, 91 to 187 KB for one ADR.

| Asked    | Base       | Points | From planning history | Connections | Bytes  | Tokens | With budget 2000: points, connections, tokens | `git grep`: lines, bytes |
| -------- | ---------- | ------ | --------------------- | ----------- | ------ | ------ | --------------------------------------------- | ------------------------ |
| ADR-0014 | `1d7cb5d3` | 33     | 4                     | 31          | 31893  | 7974   | 2, 0, 442                                     | 30, 6585                 |
| ADR-0014 | `99a5c051` | 46     | 21                    | 43          | 50166  | 12542  | 4, 0, 806                                     | 37, 8057                 |
| ADR-0003 | `99a5c051` | 179    | 146                   | 171         | 246177 | 61544  | 8, 0, 1721                                    | 38, 7611                 |
| ADR-0006 | `99a5c051` | 126    | 46                    | 129         | 177288 | 44322  | 5, 0, 944                                     | 19, 4465                 |

Two more things matter for daily use in GSD:

- **The GSD planner asks with a budget of 2000 tokens.** In all four answers this removed every connection at once and
  left the matching names alone.
- **With the command installed, the planner asks the command instead.** Its own `query` shows 30 to 37 points from two
  files: the ADR, and a Kotlin test that has a method named `adr()`. Its `affected` answers `No unique node match` for
  each of the three ADR numbers. Asked once without the budget, on the second base, it reached 1 of the 12 cited lines, the
  same one as GSD.

## What it costs

- **Time.** A build took 14.099 s and 16.545 s on two cores, while another test run loaded the machine (load average
  15.91 and 11.79 before the builds). A query took 0.472 s, `git grep` 0.054 s.
- **Tokens for a build.** None: the build uses no model. A model pass over the documents is a separate step that was
  not run. It would have 936 Markdown files, 20739380 bytes, to read (about 5.2 million tokens at four bytes each).
  Whether it would connect plain-text citations is unknown.
- **Disk in a checkout.** A build adds 1370 files of 60803007 bytes under `graphify-out/`, 1360 of them a cache. GSD's
  build then copies three of the results to `.planning/graphs/` and writes a snapshot there, 47031247 bytes at the
  first base.
  `.gitignore` covers neither directory.
- **Disk for the command.** 31 packages, 158.6 MB.

## Numbers

| Item                                        | Value    | `git grep` beside it |
| ------------------------------------------- | -------- | -------------------- |
| Build time at 1d7cb5d3, s                   | 14.099   | no build             |
| Build time at 99a5c051, s                   | 16.545   | no build             |
| Size of graph.json at 1d7cb5d3, bytes       | 20697427 | no file              |
| Size of graph.json at 99a5c051, bytes       | 20868833 | no file              |
| Files added at 1d7cb5d3                     | 1370     | none                 |
| Size of the files added at 1d7cb5d3, bytes  | 60803007 | none                 |
| Installed packages, MB                      | 158.6    | nothing to install   |
| Answer to ADR-0014, s                       | 0.472    | 0.054                |
| Answer to ADR-0014, bytes                   | 31893    | 6585                 |
| Answer to ADR-0014, tokens                  | 7974     | 1646                 |
| Answer to ADR-0014 with budget 2000, tokens | 442      | no budget            |
| git grep for ADR-0014, s                    | 0.054    |                      |
| git grep for ADR-0014, bytes                | 6585     |                      |
| git grep for ADR-0014, tokens               | 1646     |                      |
| Links that git grep did not print           | 0        |                      |
| Answer tells the cited rule                 | no       |                      |

Times are the median of five runs. Tokens are counted at four characters each.

## Citations of ADR-0014 from 261216-k8y

Graph of `1d7cb5d3`, answer to `ADR-0014` without a budget.

| Place                                                          | Verdict | Written as |
| -------------------------------------------------------------- | ------- | ---------- |
| `docs/tooling.md:1025`                                         | file    | link       |
| `docs/tooling.md:1034`                                         | file    | plain text |
| `.gitignore:13`                                                | absent  | plain text |
| `.gitignore:23`                                                | absent  | plain text |
| `scripts/doctor.sh:936`                                        | absent  | plain text |
| `.planning/REQUIREMENTS.md:213`                                | absent  | plain text |
| `docs/adr/0004-gsd-configuration.md:200`                       | file    | link       |
| `.planning/REQUIREMENTS.md:214`                                | absent  | plain text |
| `.claude/skills/dynamic-consistency-boundaries/README.md:14`   | absent  | plain text |
| `.claude/skills/dynamic-consistency-boundaries/README.md:19`   | absent  | plain text |
| `.claude/skills/dependency-conflict-resolver/SKILL.md:6`       | absent  | plain text |
| `.claude/skills/spring-context-di-reasoning/SKILL.md:6`        | absent  | plain text |
| `.gitignore:11`                                                | absent  | plain text |
| `.gitignore:15`                                                | absent  | plain text |
| `config/agent-skills/kotlin-backend-agent-skills.properties:2` | absent  | plain text |
| `docs/adr/0004-gsd-configuration.md:189`                       | line    | link       |
| `docs/adr/0004-gsd-configuration.md:203`                       | file    | link       |
| `docs/adr/0004-gsd-configuration.md:228`                       | file    | link       |
| `docs/adr/0012-dependency-licence-policy.md:83`                | absent  | plain text |
| `docs/adr/0028-generated-claude-md-sections.md:92`             | line    | link       |
| `.planning/codebase/INTEGRATIONS.md:188`                       | absent  | plain text |
| `docs/tooling.md:928`                                          | line    | link       |
| `.planning/STATE.md:158`                                       | absent  | plain text |
| `.planning/STATE.md:236`                                       | absent  | plain text |
| `.planning/ROADMAP.md:160`                                     | absent  | plain text |
| `.planning/RETROSPECTIVE.md:28`                                | absent  | plain text |
| `.planning/debug/knowledge-base.md:72`                         | absent  | plain text |
| `.planning/debug/knowledge-base.md:73`                         | absent  | plain text |
| `.planning/debug/resolved/subscribe-race-test-hang.md:334`     | absent  | plain text |
| `.planning/debug/resolved/subscribe-race-test-hang.md:364`     | absent  | plain text |

## Citations repointed by 261216-l5e

Graph of `99a5c051`, answer to the ADR in the last column without a budget. The places are written as the table of that
task writes them.

| Place                                                  | Verdict | Written as | Asked    |
| ------------------------------------------------------ | ------- | ---------- | -------- |
| `scripts/doctor.sh:936`                                | absent  | plain text | ADR-0014 |
| `docs/adr/0004-gsd-configuration.md:199-200`           | file    | link       | ADR-0014 |
| `docs/tooling.md:1025-1028`                            | file    | link       | ADR-0014 |
| `docs/tooling.md:1036`                                 | file    | plain text | ADR-0014 |
| `.gitignore:13`                                        | absent  | plain text | ADR-0014 |
| `.planning/REQUIREMENTS.md:213`                        | absent  | plain text | ADR-0014 |
| `.planning/todos/pending/2026-11-30-...md`             | absent  | plain text | ADR-0014 |
| `.planning/todos/pending/2026-12-12-...md`             | absent  | plain text | ADR-0014 |
| `scripts/governance/check-pr.sh:36`                    | absent  | plain text | ADR-0003 |
| `docs/adr/0019-prose-linting-and-spell-checking.md:16` | absent  | plain text | ADR-0003 |
| `docs/tooling.md:620-623`                              | line    | link       | ADR-0003 |
| `docs/adr/0024-...md:3`                                | listed  | link       | ADR-0006 |

## Places that name no ADR

A place counts as `found` only when an answer leads to its lines, or to the heading above them, and connects them to
the ADR.

| Place                                                                  | Verdict |
| ---------------------------------------------------------------------- | ------- |
| `docs/tooling.md:1026-1027`                                            | missed  |
| `docs/adr/0004-gsd-configuration.md:194-199`                           | missed  |
| `docs/adr/0004-gsd-configuration.md:519-520`                           | missed  |
| `.planning/codebase/STRUCTURE.md:45`                                   | missed  |
| `.planning/codebase/INTEGRATIONS.md:190`                               | missed  |
| `docs/tooling.md:811-812`                                              | missed  |
| `.claude/CLAUDE.md:535`                                                | missed  |
| `docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md:13-15` | missed  |
| `docs/tooling.md:890-897`                                              | missed  |
| `docs/tooling.md:931-944`                                              | missed  |
| `.planning/config.json`                                                | missed  |
| `backend/contracts/kernel/.../MessageNamespace.kt:7-9`                 | missed  |
| `backend/architecture-rules/.../MessageArchitectureTest.kt:12`         | missed  |
| `docs/adr/0004-gsd-configuration.md:520`                               | missed  |

## Performance

- **Duration:** about 70 min over two executors, the pause for the author's answer included
- **Started:** 2027-01-01T03:40:32Z
- **Completed:** 2027-01-01T04:50:00Z
- **Tasks:** 2 of 2
- **Files:** this SUMMARY, one todo moved to `completed/`, one note of the work plan

## Accomplishments

- A graph of each base commit answered the questions that the two earlier tasks had answered with `git grep`.
- The report above gives a verdict for every known citation and copy, and the cost.
- The todo of the trial is completed and unit H3 of the work plan is marked done.

## Task Commits

1. **Task 1: one graph, one rule** - no commit, because the task changes no file of the repository
2. **Task 2: second base, report, clean-up and records** - `4e8253c7` (docs); the SUMMARY stays for the orchestrator

## Decisions Made

- The second build copied the clone as it was, with the three lines of the setting in its configuration file. The first
  build ran before the setting existed. The difference does not touch a citation.
- The row `docs/tooling.md:1036` of the second table names a line of a later revision. At the base commit that
  citation stands on line 1034, which was scored. The place is written as the table has it.
- The two todo rows name no line. They were scored on the lines of the file that hold `ADR-0014`. The `.gitignore` row
  covers lines 13 and 23, and the ADR-0024 row lines 3, 133 to 135 and the last entry.

## Deviations from Plan

**1. [Rule 3 - Blocking] The setting was made with the GSD command instead of the Edit tool**

- **Found during:** Task 1, step 2
- **Issue:** the worktree path guard refused the edit of `.planning/config.json` in the clone.
- **Fix:** the first executor stopped. The author approved
  `gsd-tools config-set graphify.enabled true --cwd` on the clone, for that clone only, on 2027-01-01.
- **Verification:** only the configuration file of the clone changed. The worktree was clean, and the configuration
  files of the worktree and of the main checkout kept their hash and do not name graphify.

**2. Other changes of procedure**

- A `find` for `.env` files was refused. `git status --porcelain --ignored --untracked-files=all` on the clone
  printed nothing instead.
- Another test run used the machine during both builds, so every container of the trial was held to CPUs 8 and 9.
- The installation ran inside `sh -c`, which also recorded the sizes.
- The size of the snapshot of the first base was not recorded at first, so the snapshot was written once more from
  the same graph.

**3. Measurements beyond the plan**

The uncut answer of the installed command on the second base, the count of links outside `.planning/`, and the size of
the documents that a model pass would read.

**Total deviations:** 1 blocking, solved with the author's approval, and the smaller changes above. **Impact on plan:**
none on a verdict or a number.

## Issues Encountered

- Git on the main checkout is refused inside a worktree, so that checkout was not checked with `git status`.
- One step of the lint failed, `zizmor`: the `GH_TOKEN` of the shell is invalid, and GitHub answered its online audit
  with `401 Unauthorized`. See Verification.
- The plan gives 7815 bytes for `git grep` at the first base. That is the output with the commit written before each
  line. The search of the table prints 6585 bytes.

## Verification

| Check                                                | Result                                |
| ---------------------------------------------------- | ------------------------------------- |
| Report check of the plan against the saved rows      | passed                                |
| Nothing of the trial is left on the machine          | passed                                |
| Todo moved and closed, unit H3 marked done           | passed                                |
| `spotlessCheck`                                      | passed                                |
| Lint without the shell tests, before the commit      | 17 passed, `zizmor` failed, 1 skipped |
| Lint step `zizmor`, again with a working login       | passed                                |
| Lint step `eol`, skipped above, after the commit     | passed                                |
| Lint step `shell-tests-and-isolation`                | passed                                |
| `zizmor --offline` on the workflows                  | no findings                           |
| Diff against `origin/main` without `.planning/quick` | the moved todo and the work plan only |

The first run of `zizmor` failed because the `GH_TOKEN` of the shell was invalid. The orchestrator ran the step again on
the merged lane with the keyring login (`env -u GH_TOKEN`), and it passed.

No Kotlin or Gradle file changed, so Qodana did not run. The verifier checked the report against the saved outputs of
the trial, which are not in the repository.

## Self-Check

PASSED. The report, the moved todo and the work plan exist in the worktree, the pending todo is gone, and commit
`4e8253c7` is an ancestor of `HEAD`.

## Recommendation

**Leave the GSD knowledge graph disabled for this search, and keep `git grep` to find the places that cite a moved
rule.** The author
decides.

The reasons:

1. **It does not replace the search.** Of the 13 citations whose rule had moved it led to the line for 1 and had nothing
   for 8. Over all 42 rows that is 4 and 29. A `git grep` for the ADR number and its file name prints all 42.
2. **It adds nothing to the search.** No connection that `git grep` had not printed, and none of the 14 copies.
3. **It does not save the reading.** It never says which rule a place cites, and that reading is the work the todo
   wanted to save.
4. **Inside GSD it says even less.** With the planner's budget the answer has no connection, and `affected`
   refused the three ADR numbers that the trial asked for.
5. **It is not free.** A command on the machine, 60 MB of build files and 47 MB of copies in a checkout, and rebuilds.

Enabling it would take these steps:

- the `graphify` command, pinned, on every machine that builds the graph or runs a planner with it;
- a change of `.planning/config.json`, which is a governed path;
- `graphify-out/` and `.planning/graphs/` either ignored or committed;
- a rebuild after changes, by hand or by the opt-in `graphify.auto_update` hook, because GSD marks a graph as stale
  after 24 hours.

What would speak for another look: the build is quick and uses no tokens. The trial did not test what the GSD
planner asks the graph, and it did not run the model pass over the documents. Either would be a trial of its own.
