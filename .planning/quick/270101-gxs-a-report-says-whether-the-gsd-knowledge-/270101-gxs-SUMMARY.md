---
phase: quick-270101-gxs
plan: 01
subsystem: tooling
tags: [gsd, graphify, knowledge-graph, planning, upstream]
requires: []
provides:
  - a report on 14 real changes that says what the GSD knowledge graph gives the planner
  - an issue draft for open-gsd/gsd-core and the record UP-0042
affects: [gsd-planning, upstream]
actuals:
  tokens: 7400
  tasks: 3
  commits: 1
plan_head_before: bd9c5cc6bc8f02ef945610210e7a2694c4ea4f60
plan_head_after: 55e907786a475dccec1e893fcdce6f197ed185e7
tech-stack:
  added: []
  patterns: []
key-files:
  created:
    - docs/upstream/0042-gsd-planning-graph.md
  modified: []
key-decisions:
  - "The graph is not enabled for planning now, although it passed the fixed rule (recommended by the report, agreed by the author on 2027-01-01)"
  - "The refusals of `graphify query` and `graphify affected` are one defect of GSD; UP-0042 and the draft cover both"
requirements-completed: [UPS-03]
coverage:
  - id: D1
    description: "The report and the recommendation say what the graph does for the planner and whether to enable it"
    verification:
      - kind: other
        ref: "python3 -I trial.py check <worktree>, in the evidence directory"
        status: pass
    human_judgment: true
    rationale: "The command compares the numbers and the sections. Whether the text is right, complete and clear is for a reader."
  - id: D2
    description: "Every number of the tables can be scored again from the saved answers"
    verification:
      - kind: other
        ref: "python3 -I trial.py score, in the evidence directory"
        status: pass
    human_judgment: false
  - id: D3
    description: "An issue draft and record UP-0042 for the defect; the issue is published after the task, with the approval of the author"
    verification:
      - kind: other
        ref: "./gradlew spotlessCheck checkUpstreamRecords"
        status: pass
    human_judgment: true
    rationale: "The draft needed the independent reviews and the approval of the author before its publication."
  - id: D4
    description: "No container, image, clone, command or setting of the trial stays on the machine"
    verification:
      - kind: other
        ref: "the second command of Task 3 of the plan"
        status: pass
    human_judgment: false
duration: 29min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-gxs: Does the GSD knowledge graph do for planning what it was introduced for?

**The graph passes the fixed rule narrowly: the planner saw a touched file for 9 of 14 keywords against 8 with
`git grep`, and `graphify affected`, the command that should name what a change affects, answered only 2 of the 14.**

## Report

GSD can give its planning agents a graph of the repository. An open-source tool, graphify, reads the files and writes
down what is in them (the nodes: files, classes, functions, headings) and what refers to what (the edges: a call, an
import, a link). The planner asks this graph about one keyword of the phase goal, with two commands: `query` shows what
stands around the word, and `affected` shows what depends on it. The question was whether those answers point to the
files that a change then touches. We replayed 14 real changes, seven of this repository and seven of open-gsd/gsd-core,
and asked the graph built before each of them.

The graph helps a little, and the part that should say what a change may affect does not work. The planner saw a file
that the change touched (a "right file") for 9 of the 14 keywords. For comparison we searched each keyword with `git
grep`, put the files with the most matches first and took as many files as the graph had named. That list held a right
file for 8 keywords. `affected` refused 12 of the 14 keywords. For one of the other two it found nothing, and for the
last one it named a single file, which the change did not touch.

By the rule that the plan fixed before the trial, the graph does its job: it showed a right file for more than half of
the keywords, and it had more right files than `git grep` for 5 keywords and fewer for 3. The pass is narrow:

- In total the planner saw 23 right files in 108 named files, and `git grep` 22 in 108.
- 9 of the 23 reached the planner only inside a refusal, as a list of the files that carry the word. The plan counts
  such a file as seen. Without those lists the planner has a right file for 6 keywords, which is not more than half.

### What GSD promised, and what the trial showed

GSD added the graph in April 2026 so that the planner learns what belongs to a topic and what a change may affect. In
September 2026 it began to prefer the command line of graphify over the reader of the graph that is built into GSD. The
planner runs one `graphify query "<keyword>"` and one `graphify affected "<keyword>"`. The researcher runs two or three
`query` with a smaller budget. Without the command `graphify`, both use the built-in reader.

**1. "Which modules/files are semantically related to this phase's domain"** (the text for the planner)

- `query` answered 6 keywords and refused 8. It refuses a word that two nodes in different files carry as their name.
- It named 94 files outside the planning history, and 19 of them were right, about one in five. 6 of the 19 come from
  refusals.
- It matches names, not meaning: for `subscription` it starts from `SubscriptionId`, `SubscriptionDecision` and
  `SubscriptionIdResolver`.

**2. "Which subsystems may be affected by changes in this phase"** (the text for the planner)

- `affected` answered 2 keywords. For `qodana` it said `No affected nodes found.`, and for `marker` it listed one file
  that the change did not touch.
- It refused the other 12, each time because the word names several nodes.
- GSD never gives it a file path. As a check, it got the path of the main file of each change and answered all 14 times.
  Those answers named 205 files. 16 of them were right, out of the 115 right files that there were besides the main
  files.

**3. "a design doc mentions a pattern that maps to code in a different module, but no import links them"** (GSD's
request #2140)

- The graph does join documents and code: 3615 edges here and 3967 in gsd-core. Most come from a name written in a
  document, such as `DecisionReferenceProvider` in ADR-0020, and some from a Markdown link, such as the one from
  ADR-0026 to `UnsubscribeStudentSlice.kt`.
- No question with the keyword brought a right file that `git grep` lacks. The check with a file path did once: `ci.yml`
  for `marker`.
- A name can mislead: a document of gsd-core writes the `package.json` field `scripts.start`, and the graph joins it to
  a function `start()` of an unrelated diagnostic script.
- Here 3210 of the 3615 edges start in planning records or in `.claude/`.

**4. "Relationship confidence"** (GSD's request #2140: each relation says how sure it is)

- The graph marks every edge as `EXTRACTED` or `INFERRED`.
- Little of it reaches the planner. `query` printed edges with their mark for 2 keywords, `marker` and `undo`. In its
  other four answers the cut at 2000 tokens left only node lines.
- `affected` prints no mark, and the built-in reader returned no edge at all for any of the 14 keywords.

**5. The command line "returns IDF-ranked, context-filtered results instead of substring matches"** (GSD's request
#4836)

- Its answers are shorter and denser. The six real answers of `query` have a median of 1632 tokens, a refusal takes 186,
  and 20.2 % of all named files are right. The built-in reader takes a median of 12628 tokens, although GSD asks for
  2000, and 3.6 % of its files are right.
- But the built-in reader answers every word, and showed a right file for all 14 keywords. `query` did so for 9, and for
  4 of them only in the list of files that comes with a refusal.
- The refusal of `query` arrived with graphify 0.9.93, after GSD had started to prefer the command line.

### What the planner would have read

For `subscription`, where the graph helped most, `query` showed 41 of 170 nodes and `affected` refused:

```text
Graph: .planning/graphs/graph.json (19087 nodes) | Traversal: BFS depth=2 | Start: ['SubscriptionId', 'SubscriptionDecision', 'SubscriptionIdResolver'] | 170 nodes found
Ambiguous: 'subscription' matches 5 nodes in different files.
```

Together the two answers named 11 files outside the planning history, 6 of the 9 right ones among them: the slice, two
of its tests, a test fixture, ADR-0026 and an upstream record. A `git grep` list of 11 files held 4.

For `idempotency`, where it failed, both commands gave the same refusal:

```text
Ambiguous: 'idempotency' matches 2 nodes in different files.
  docs/catalogues/business-rules.md
  .planning/REQUIREMENTS.md
```

Neither is a right file: the change only regenerated the first, which does not count, and it did not touch the second.
All 9 right files are in the graph, and with the path of `KotlinTagResolver.kt` `affected` named 6 of the other 8. The
graph held the answer, but the word did not reach it.

### One defect of GSD, seen in both commands

GSD gives a topic word to two commands that both refuse a word when it is the name of several nodes.

- **`affected` refuses almost every word.** All 14 keywords stand in the name of some node, and it took 2 of them.
- **`query` refuses a word that is the whole name of several nodes**, 8 of the 14.

The instructions of the planner do not say what to do after a refusal. Record UP-0042 and the published issue
cover both commands. The plan also asked whether the graph joins documents and code at all. It does, so that is no defect.

### Limits

- The keywords come from quick tasks and issues, not from phases. GSD asks once per phase, but a phase of this project
  is too large to have a right answer.
- The researcher asks two or three keywords per phase, and the trial asked one.
- A planner also needs files that a change only reads, and these count as wrong here.
- The words differ in kind: a domain here, picked by the plan, and names of large areas in gsd-core, picked by the
  reporters. Seven per repository show a direction, not a rate.
- In the tables `affected` has 17 right files for the keywords. None stood in a list of affected files: 16 come from
  refusals, and one is the file that it found nothing for.
- The list of `git grep` is ranked by plain match count, which favours large files such as a changelog, so a careful
  reader may do better with it.
- One version of graphify (0.9.133), no pass with a language model, and a Kotlin reading that is partial: its parser
  reported syntax errors in 45 files of this repository.

## Recommendation

**Verdict: the graph does its job.**

Do not enable it for planning now, although it passed the rule.

- **The gain is small.** One right file more than a `git grep` list over 14 keywords, better for 5 and worse for 3.
- **What `git grep` cannot do is missing.** `affected` refuses most keywords, and for the keywords of the planner the
  edges between documents and code added no right file.
- **The cost is real.** It takes a pinned Python tool (graphifyy and 30 other packages) on every machine that plans, and
  in CI when a check is to cover it; a change of the governed `.planning/config.json`; and, for each rebuild here, 17
  seconds on two processors and a `graphify-out/` of 76 MB at the repository root, which needs an ignore rule.
- **Waiting loses nothing.** Planning keeps the codebase map and `git grep`.

Look again when GSD gives `affected` something it accepts, or when graphify answers a topic word. The script and the
keywords in the plan repeat the trial.

The author decided on 2027-01-01 to follow this and not to enable the graph. The defect is
reported, without the offer of a fix.

## Numbers

In a cell such as `6 / 11`, the answer named 11 files outside the planning history, and 6 of them are right. "refused"
means that every command of that column refused the word.

| Question, fixed before the trial                                 | Result           |
| ---------------------------------------------------------------- | ---------------- |
| `affected` takes a keyword that stands in a label                | 2 of 14          |
| `affected` takes the path of the main file                       | 14 of 14         |
| `query` refuses the keyword                                      | 8 of 14          |
| The guess holds: `affected` needs a node                         | yes              |
| The planner sees a right file                                    | 9 of 14 keywords |
| It has more right files than a list of `git grep` of that length | 5 of 14 keywords |
| It has fewer                                                     | 3 of 14 keywords |
| The graph does its job                                           | yes              |
| Defect 1: GSD gives `affected` a word where it needs a node      | yes              |
| Defect 2: no edge joins a document and code                      | no               |

| Asked                                       | Keywords with a right file, courses | Same, gsd | Right files named | Files named | Share of right files | Right files that `git grep` lacks | Planning history named | Refused | Tokens, median |
| ------------------------------------------- | ----------------------------------- | --------- | ----------------- | ----------- | -------------------- | --------------------------------- | ---------------------- | ------- | -------------- |
| Planner, both commands                      | 5                                   | 4         | 23                | 108         | 21.3 %               | 0                                 | 61                     | 7       | 574            |
| `git grep`, a list as long as the planner's | 5                                   | 3         | 22                | 108         | 20.4 %               | 0                                 | 0                      | 0       | 65             |
| `query`, budget 2000                        | 5                                   | 4         | 19                | 94          | 20.2 %               | 0                                 | 30                     | 8       | 287            |
| `query`, budget 1500                        | 5                                   | 4         | 18                | 82          | 22.0 %               | 0                                 | 19                     | 8       | 287            |
| `affected`, keyword                         | 5                                   | 4         | 17                | 71          | 23.9 %               | 0                                 | 33                     | 12      | 238            |
| GSD reader, budget 2000                     | 7                                   | 7         | 56                | 1556        | 3.6 %                | 0                                 | 110                    | 0       | 12628          |
| GSD reader, budget 1500                     | 7                                   | 7         | 56                | 1556        | 3.6 %                | 0                                 | 110                    | 0       | 12628          |
| `git grep`, all files                       | 7                                   | 7         | 106               | 9987        | 1.1 %                | 0                                 | 2404                   | 0       | 11160          |

| Repository | Keyword      | Right files | In the graph | Planner, both commands | `git grep`, a list as long as the planner's | `query`, budget 2000 | `query`, budget 1500 | `affected`, keyword | GSD reader, budget 2000 | GSD reader, budget 1500 | `git grep`, all files |
| ---------- | ------------ | ----------- | ------------ | ---------------------- | ------------------------------------------- | -------------------- | -------------------- | ------------------- | ----------------------- | ----------------------- | --------------------- |
| courses    | qodana       | 10          | 8            | 2 / 3                  | 1 / 3                                       | 2 / 3, refused       | 2 / 3, refused       | 1 / 1               | 8 / 24                  | 8 / 24                  | 10 / 55               |
| courses    | marker       | 15          | 14           | 0 / 1                  | 0 / 1                                       | 0 / 1                | 0 / 1                | 0 / 1               | 4 / 15                  | 4 / 15                  | 11 / 123              |
| courses    | idempotency  | 9           | 9            | 0 / 1, refused         | 0 / 1                                       | 0 / 1, refused       | 0 / 1, refused       | 0 / 1, refused      | 4 / 17                  | 4 / 17                  | 9 / 69                |
| courses    | library      | 19          | 18           | 3 / 17                 | 4 / 17                                      | 2 / 14               | 1 / 12               | 2 / 6, refused      | 5 / 9                   | 5 / 9                   | 19 / 70               |
| courses    | width        | 13          | 8            | 1 / 17                 | 5 / 17                                      | 1 / 11               | 1 / 4                | 1 / 7, refused      | 5 / 11                  | 5 / 11                  | 6 / 37                |
| courses    | subscription | 9           | 9            | 6 / 11                 | 4 / 11                                      | 5 / 8                | 5 / 7                | 2 / 4, refused      | 3 / 14                  | 3 / 14                  | 7 / 47                |
| courses    | governed     | 19          | 18           | 4 / 6                  | 2 / 6                                       | 3 / 5                | 3 / 4                | 4 / 5, refused      | 9 / 20                  | 9 / 20                  | 14 / 58               |
| gsd        | hooks        | 9           | 9            | 0 / 8, refused         | 0 / 8                                       | 0 / 8, refused       | 0 / 8, refused       | 0 / 8, refused      | 1 / 152                 | 1 / 152                 | 9 / 1083              |
| gsd        | undo         | 7           | 7            | 3 / 10                 | 2 / 10                                      | 2 / 9                | 2 / 8                | 3 / 4, refused      | 4 / 24                  | 4 / 24                  | 4 / 281               |
| gsd        | dispatch     | 3           | 3            | 1 / 8, refused         | 1 / 8                                       | 1 / 8, refused       | 1 / 8, refused       | 1 / 8, refused      | 2 / 144                 | 2 / 144                 | 3 / 1073              |
| gsd        | template     | 6           | 6            | 0 / 3, refused         | 0 / 3                                       | 0 / 3, refused       | 0 / 3, refused       | 0 / 3, refused      | 4 / 123                 | 4 / 123                 | 4 / 1024              |
| gsd        | state        | 4           | 4            | 1 / 11, refused        | 3 / 11                                      | 1 / 11, refused      | 1 / 11, refused      | 1 / 11, refused     | 4 / 341                 | 4 / 341                 | 4 / 2179              |
| gsd        | review       | 2           | 2            | 0 / 9, refused         | 0 / 9                                       | 0 / 9, refused       | 0 / 9, refused       | 0 / 9, refused      | 1 / 270                 | 1 / 270                 | 2 / 1571              |
| gsd        | config       | 4           | 4            | 2 / 3, refused         | 0 / 3                                       | 2 / 3, refused       | 2 / 3, refused       | 2 / 3, refused      | 2 / 392                 | 2 / 392                 | 4 / 2317              |

| Repository | Keyword      | Labels with the word | Answer to the keyword  | Main file                                                                                                           | Answer to the main file | Other right files | Files named |
| ---------- | ------------ | -------------------- | ---------------------- | ------------------------------------------------------------------------------------------------------------------- | ----------------------- | ----------------- | ----------- |
| courses    | qodana       | 64                   | nothing affected       | `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/qodana/QodanaProfileCheck.kt`                      | answered                | 1 of 9            | 9           |
| courses    | marker       | 54                   | answered               | `scripts/upstream/changed-dependencies.sh`                                                                          | answered                | 1 of 14           | 1           |
| courses    | idempotency  | 53                   | refused, several nodes | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt`                     | answered                | 6 of 8            | 29          |
| courses    | library      | 10                   | refused, several nodes | `build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`                                                     | answered                | 0 of 18           | 2           |
| courses    | width        | 17                   | refused, several nodes | `scripts/lint.sh`                                                                                                   | answered                | 0 of 12           | 1           |
| courses    | subscription | 25                   | refused, several nodes | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentSlice.kt` | answered                | 4 of 8            | 33          |
| courses    | governed     | 84                   | refused, several nodes | `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/AskRulesCheck.kt`                       | answered                | 2 of 18           | 15          |
| gsd        | hooks        | 399                  | refused, several nodes | `hooks/gsd-secret-read-guard.js`                                                                                    | answered                | 0 of 8            | 0           |
| gsd        | undo         | 26                   | refused, several nodes | `src/undo-commit-selection.cts`                                                                                     | answered                | 0 of 6            | 1           |
| gsd        | dispatch     | 276                  | refused, several nodes | `gsd-core/bin/gsd-tools.cjs`                                                                                        | answered                | 0 of 2            | 26          |
| gsd        | template     | 217                  | refused, several nodes | `src/security.cts`                                                                                                  | answered                | 0 of 5            | 15          |
| gsd        | state        | 930                  | refused, several nodes | `src/state-document.cts`                                                                                            | answered                | 2 of 3            | 21          |
| gsd        | review       | 620                  | refused, several nodes | `gsd-core/bin/gsd-tools.cjs`                                                                                        | answered                | 0 of 1            | 26          |
| gsd        | config       | 854                  | refused, several nodes | `gsd-core/bin/gsd-tools.cjs`                                                                                        | answered                | 0 of 3            | 26          |

| Word in the text of GSD | Labels, courses | Answer, courses         | Labels, gsd | Answer, gsd             |
| ----------------------- | --------------- | ----------------------- | ----------- | ----------------------- |
| authentication          | 10              | refused, several nodes  | 7           | nothing affected        |
| payment                 | 0               | refused, no single node | 0           | refused, no single node |
| migration               | 1               | nothing affected        | 196         | refused, several nodes  |
| session                 | 13              | answered                | 235         | nothing affected        |
| token                   | 73              | refused, several nodes  | 221         | refused, several nodes  |
| billing                 | 0               | refused, no single node | 1           | nothing affected        |
| build                   | 173             | nothing affected        | 580         | nothing affected        |
| compile                 | 40              | refused, several nodes  | 59          | refused, several nodes  |

| Repository | Nodes | Edges | EXTRACTED | INFERRED | AMBIGUOUS | Document to code | Their relations                           | Bytes     |
| ---------- | ----- | ----- | --------- | -------- | --------- | ---------------- | ----------------------------------------- | --------- |
| courses    | 19087 | 28794 | 24898     | 3896     | 0         | 3615             | references EXTRACTED, references INFERRED | 25452929  |
| gsd        | 55198 | 98942 | 90454     | 8488     | 0         | 3967             | references EXTRACTED, references INFERRED | 114831181 |

### Build times and sizes

| Step                                             | courses | gsd        |
| ------------------------------------------------ | ------- | ---------- |
| `graphify update .`, wall time on two processors | 17 s    | 2 min 25 s |
| `graph.json`                                     | 25 MB   | 115 MB     |
| `graphify-out/` as a whole                       | 76 MB   | 226 MB     |

The installation of graphifyy in the container, with the image pull, took 5 minutes 27 seconds.

### Deviations from Plan

The keywords, right answers, rules and script are unchanged, and no count differed from the plan.

- After the verification the orchestrator corrected three statements of the report, explained its terms, and let the
  record and the draft cover `query` and `affected` together. The plan wanted a draft on `affected` alone, but both come
  from one place of the instructions, and a fix of one alone would leave the planner without one of its two answers.
- `out/other-defect.txt` holds the refusal of `query`, which the trial counted apart, as the rules of the plan allow.
- The report adds one figure that the plan did not ask for: the right files that come only from refusals. It changes no
  rule and no verdict.
- The orchestrator's constraints replaced step 6 of Task 3 in one point: the linters ran without the shell tests, which
  the orchestrator runs. `spotlessCheck` and `checkUpstreamRecords` ran as one Gradle call.
- The first commit of the record was stopped by the pre-commit hook: Vale found "graphify" outside a code span on three
  lines. The linters had passed before, because the record was not yet staged. The three lines were reworded.
- Some edits of the record and of this file were made with a script or `sed`. Neither path is governed.
- The executor's commit ledger in the git directory was not written, because that directory is outside the worktree. The
  base of the branch check is used instead.
- STATE.md, ROADMAP.md and REQUIREMENTS.md are unchanged, and this file is not committed, as the orchestrator asked.

### Checks

| Check                                                                   | Result                                |
| ----------------------------------------------------------------------- | ------------------------------------- |
| Task 1: the right answers and the first graph                           | passed                                |
| Task 2: the second graph and the score                                  | passed                                |
| `trial.py score` and `trial.py check`, from the evidence directory      | passed                                |
| Nothing of the trial left on the machine (the second command of Task 3) | passed                                |
| `scripts/lint.sh --skip shell-tests-and-isolation`                      | 19 of 19 steps passed                 |
| `spotlessCheck checkUpstreamRecords`                                    | passed                                |
| `git diff` against the merge base                                       | outside `.planning/`, only the record |

### What was left

The evidence is in `/private/tmp/claude-501/s/981678287455/scratchpad/gxs-evidence` (138 MB): `trial.py`, `out/` and two
links, `courses` to the worktree `lane-graph2` and `gsd` to `~/.cache/gsd-7297/wt`. The script can score again only while
both targets exist. The containers, both images and the clones are removed.

## Issue draft

Published on 2027-01-01 as [open-gsd/gsd-core#8167](https://github.com/open-gsd/gsd-core/issues/8167). Record UP-0042 holds the text and how it was published.

## Reviews of the draft

On 2027-01-01 a fresh Opus agent and Codex checked the facts of two versions in turn, and both read each version as the
maintainer. They hold the problem for a defect of GSD, and a new search found no report of it. The third version
answers the second round. The author read it and asked whether the defect belongs to GSD or to graphify. Two more rounds
followed, on the third and the fourth version.

Changed after the first round:

- **The title** said "most keywords", which nobody measured. It now names the condition.
- **The claim that the planner has nothing to plan with** was not observed, because no planner ran. The draft now says
  what the commands answer.
- **`next`** had changed on the same day (#8084), so the draft says so.
- **The phase researcher** asks with a keyword too. Its saved answers show the same six refusals.
- **Cut:** the sentence that the built-in reader answers all seven words, the configuration that is not ours, and the
  graph "there and up to date".

Changed after the second round:

- **That the commands ran by hand** now opens the text, because both expected it as the first question.
- **The condition** is exact: the keyword is the name of several nodes. The draft says why `undo` differs.
- **The instructions** are quoted with their condition, "when nothing comes back", and linked at the version in use.
- **The expected result** says what the planner needs, and the workaround names a way for `query` as well.
- **The container** stands with the steps, and the commit with its date.

Changed after the third round:

- **Why the report goes to GSD** is a point of its own. It answers the question of the author.
- **That no planner was run** is said in the text, because it is the first question that a maintainer would ask.
- **The link** covers the whole instruction, and the built-in reader is named with its condition, a graph turned on.

Changed after the fourth round, with no further round, as the author decided:

- **`next`** was said to leave the planner without an answer, which nobody observed. The draft now says what the
  instructions say and what they leave out.
- **`undo`** has its reason again, which the third round had removed.
- **The refusal** stands in the README of graphify, and the draft says so.
- **The workaround** is for a person and not for the planner.

Tried and not used: a question of several words for `query`. On 2027-01-01 thirteen such questions ran in a throwaway
container on the saved graph. Twelve were answered, but none of the three about `config` named a file such as
`src/config.cts`, which the built-in reader does name.

Declined:

- **The built-in reader as the main argument** (Codex). Its answers are long and unranked, which is why GSD moved to the
  CLI. It stands under the workaround.
- **Leaving out the phase researcher and the history of graphify** (Codex). Without the first a fix may cover the
  planner alone. The second answers whether this is a defect of graphify, and the Opus agent asked to keep it.
- **"Only happened once" as the frequency** (Codex). The refusal follows from the graph alone.
- **A title without the condition, or about the missing retry** (Codex, third and fourth round). The condition tells the
  reader when it happens, and no planner was run, so what it does after the error is unknown. That `affected` also
  refuses a part of names stands in the text, with `undo`.
- **The number of nodes in the place of "very long"** (Codex, third and fourth round). The answer of the
  built-in reader for `config` has 360,943 characters even with `--budget 2000`, and the slash command passes no budget.
  The reader of the issue needs only that it is long.
- **The environment on macOS and in the container as one sentence** (Codex, fourth round). The form asks for the
  installation of GSD, and the steps say where the commands ran.
- **Leaving out that the words come from issue titles** (Codex, fourth round). It shows that nobody picked them to fail.
- **Leaving out the disclosure at the end** (Codex, fourth round). ADR-0030 asks for it.

## Self-Check

- FOUND: `docs/upstream/0042-gsd-planning-graph.md`
- FOUND: commit `55e90778`
- FOUND: the evidence directory with `trial.py` and `out/tables.md`
- Checked against the saved answers: 9 of the 23 right files come only from refusals, without them 6 keywords have one;
  `query` printed edges for `marker` and `undo` only; the built-in reader returned no edge; the 11 files for
  `subscription`.

## Self-Check: PASSED
