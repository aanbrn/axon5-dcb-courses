---
phase: quick-261212-qvx
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/docs/reader-gate.sh
  - scripts/docs/test-reader-gate.sh
  - scripts/docs/readers/axon4-developer.txt
  - scripts/docs/readers/project-newcomer.txt
  - scripts/docs/readers/upstream-maintainer.txt
  - scripts/adr/reader-test.sh
  - scripts/adr/test-reader-test.sh
  - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/texts/
  - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/points/
  - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/round-1/
  - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json
  - .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md
  - docs/adr/0013-upstream-records-and-workaround-markers.md
  - docs/tooling.md
  - docs/templates/adr.md
  - docs/templates/upstream-issue.md
  - .claude/skills/writing-for-readers/SKILL.md
  - .claude/skills/upstream-contribution/SKILL.md
  - .planning/ROADMAP.md
  - .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md
  - .planning/todos/pending/2026-12-01-generalize-the-reader-gate-beyond-adrs.md
  - .planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md
autonomous: true
requirements: [DOC-03, UPS-03]

estimate:
  tokens: 220000
  raw_tokens: 220000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "`scripts/docs/reader-gate.sh` measures any Markdown file, or the own text of one section of it, for a reader given as a file and points given as a file, in three isolated runs decided by majority (TD-1, TD-2)"
    - "A fresh reader that sees only the opening paragraph says what the text is about, whom it concerns and how much it matters, and a judge that never sees the text checks that answer against the Opening points; at least two of three judges must find them conveyed (TD-3)"
    - "The full-text reader quotes where it lost the thread, which idea came before the text had led up to it and which passages it does not need; such a quote counts only when the text contains it and two readers report it, and any counted quote fails the text (TD-3)"
    - "The old checks keep their meaning: unexplained terms through the follow-up and the definition judge, outside references, clear after one reading and a majority of judges per points heading; every agent runs without tools, in safe mode, without session persistence and from the output directory, and every answer is schema-checked and asked for once more before exit 2 (TD-2)"
    - "Reader presets exist for a developer coming from Axon Framework 4 aggregates, a newcomer to the project and an upstream maintainer (TD-4)"
    - "`scripts/adr/reader-test.sh` keeps its usage, exit status and last line and hands the `Coming from aggregates` subsection and its points to the gate with the Axon Framework 4 preset, the Scenario points serving as Opening points when the block has none (TD-6)"
    - "The shell tests of the gate and the wrapper answer every agent call with a stand-in CLI, start each script with `env -i` and an explicit allowlist, and pass in the `shell-tests` lint step (TD-7)"
    - "With rules fixed and committed before any run, the first-posted body of AxonIQ/AxonFramework#5379 and the long first draft of open-gsd/gsd-core#7162 fail on a narrative condition and the README lead and forum topic 6865 pass, each decided by its invocations; the evidence is committed and in the SUMMARY (TD-5)"
    - "ADR-0013 carries a second amendment of 2026-12-12: a new upstream issue or topic and the body of a large upstream pull request pass the gate before the author sees the draft, and replies in running discussions do not (TD-8)"
    - "docs/tooling.md, the ADR and upstream issue templates, the ROADMAP DOC-03 row, SEED-261201-dw3 and the skills writing-for-readers and upstream-contribution name the new gate, and the todo sits under completed with an Outcome (TD-6, TD-10)"
  artifacts:
    - path: "scripts/docs/reader-gate.sh"
      provides: "The document-agnostic narrative reader gate"
      contains: "--opening-after"
    - path: "scripts/docs/test-reader-gate.sh"
      provides: "Stand-in tests of every rule of the gate"
      contains: "env -i"
    - path: "scripts/docs/readers/upstream-maintainer.txt"
      provides: "The reader preset for new upstream texts"
    - path: "scripts/docs/readers/axon4-developer.txt"
      provides: "The reader preset carried over from the ADR gate"
    - path: "scripts/docs/readers/project-newcomer.txt"
      provides: "The reader preset for a newcomer to the project"
    - path: "scripts/adr/reader-test.sh"
      provides: "The thin ADR wrapper over the gate"
      contains: "reader-gate.sh"
    - path: ".planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json"
      provides: "The calibration verdicts per invocation and the overall match"
      contains: "matched"
    - path: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      provides: "The second amendment of 2026-12-12"
      contains: "Second amendment of 2026-12-12"
    - path: ".planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md"
      provides: "The closed todo with its Outcome"
      contains: "## Outcome (2026-12-12)"
  key_links:
    - from: "scripts/adr/reader-test.sh"
      to: "scripts/docs/reader-gate.sh"
      via: "the wrapper runs the gate with --section and the Axon Framework 4 preset"
      pattern: "reader-gate.sh"
    - from: "scripts/docs/reader-gate.sh"
      to: "scripts/docs/readers/upstream-maintainer.txt"
      via: "the reader file argument; the preset text opens every reader system prompt"
      pattern: "readers/"
    - from: "docs/adr/0013-upstream-records-and-workaround-markers.md"
      to: "scripts/docs/reader-gate.sh"
      via: "the second amendment of 2026-12-12 names the gate and the upstream preset"
      pattern: "reader-gate.sh"
    - from: "docs/tooling.md"
      to: "scripts/docs/reader-gate.sh"
      via: "the paragraph The reader gate in section Reviews"
      pattern: "The reader gate"
    - from: ".claude/skills/writing-for-readers/SKILL.md"
      to: "scripts/docs/reader-gate.sh"
      via: "Start here and Not this skill name the measured gate"
      pattern: "reader-gate.sh"
---

<objective>
Turn the ADR-only reader test into a document-agnostic reader gate that measures the narrative of a text: what a reader
understands after the first paragraph, whether the reader's first question (does this concern me, and how much) is
answered there, where the reader loses the thread, which idea comes before the text has led up to it and which passages
the reader does not need. Keep the isolation, the schema-checked answers and the majority rule of the old gate, ship
reader presets for documentation and for new upstream texts, wrap the ADR caller, calibrate the gate on the four texts
of the note with rules fixed before any run, amend ADR-0013 so that new upstream issues and topics and the bodies of
large upstream pull requests pass the gate before the author sees them, and close the todo.

Purpose: the reviews check facts and completeness, and the old gate passes a wall of correct, defined terms. The
failures the author saw (AxonIQ/AxonFramework#5379, open-gsd/gsd-core#7162) were failures of the narrative, and only a
measured check of the narrative, calibrated on those texts, can stop the next one before the author reads it.

Output: `scripts/docs/reader-gate.sh` with its shell tests and three reader presets, the ADR wrapper with its tests,
committed calibration evidence, the ADR-0013 amendment, the documentation and skill updates, and the closed todo.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-01-generalize-the-reader-gate-beyond-adrs.md
@.planning/notes/explain-from-simple-to-complex.md
@scripts/adr/reader-test.sh
@scripts/adr/test-reader-test.sh
@.claude/skills/writing-for-readers/SKILL.md
@docs/adr/0013-upstream-records-and-workaround-markers.md
</context>

## Decisions of the todo, the note and the orchestrator (locked)

- **TD-1.** The gate is document-agnostic and lives under `scripts/docs/`. Its inputs are a Markdown file or one section
  of it, a reader-definition file and a points file (todo, Solution 1).
- **TD-2.** Keep the isolation (`--tools ""`, `--safe-mode`, `--no-session-persistence`, a working directory of its own),
  the schema-checked answers and the majority rule of three runs (todo, Solution 1).
- **TD-3.** Measure the narrative: what the reader understood after the first paragraph, whether the reader's first
  question (does this concern me, and how much) is answered at the start, where the reader lost the thread, and which
  idea came before the text had led up to it (todo, Solution 2; note, decision (b) and pattern points 1 to 5).
- **TD-4.** Reader presets for documentation (a developer coming from Axon Framework 4 aggregates, a newcomer to the
  project) and for a new upstream topic or issue (a maintainer who did not see our work). The points of an upstream
  text are nearly standard: what happened, who meets it, how much it matters, what is asked (todo, Solution 3).
- **TD-5.** Calibrate on the examples of the note before relying on the gate: the first versions of
  AxonIQ/AxonFramework#5379 and open-gsd/gsd-core#7162 must fail, the README lead and forum topic 6865 must pass, and
  these rules are fixed before any run. Calibration calls real models through the Claude Code CLI, costs tokens and is
  non-deterministic; its evidence goes into the SUMMARY (todo, Solution 4; orchestrator).
- **TD-6.** Keep `scripts/adr/reader-test.sh` as a thin wrapper or migrate its callers (the ADR template, the ROADMAP
  DOC-03 row) in the same change (todo, Solution 1).
- **TD-7.** Carry the shell tests over and extend them to the new inputs. Every shell test starts each repository
  script with `env -i` and an explicit allowlist (`.claude/CLAUDE.md`, Build Rules), and no shell test calls a real model
  (todo, Solution 6; orchestrator).
- **TD-8.** Amend ADR-0013 so that a new upstream topic or issue, and the body of a large upstream pull request, pass
  the gate before the author sees the draft; replies in running discussions do not (todo, Solution 5; note, decision
  (b)).
- **TD-9.** Address the open review findings on the current script if they are still deferred (todo, Solution 6).
  Observed at planning time: none is open. Phase 03 `03-REVIEW-DISPOSITION.md` has IN-39 (deferred, about the wording of
  ADR-0020, not the script) and IN-40 (skipped, not a defect: the Lint job runs both `scripts/adr` tests); no quick task
  summary records a deferred finding on the script. Task 1 re-checks this and records it.
- **TD-10.** Close the todo with an outcome: move it to `.planning/todos/completed/` with `completed`, `status:
  completed` and an `## Outcome (2026-12-12)` section (orchestrator).
- **TD-11.** The work happens on the existing branch `gsd/phase-4-reader-gate`. No file of this plan is a governed path
  (checked against `governance/governed-paths.txt` at planning: `scripts/docs/**`, `scripts/adr/**`, `docs/adr/**`,
  `docs/tooling.md`, `docs/templates/**`, `.claude/skills/**` and `.planning/**` apart from `.planning/config.json` are
  outside the list), so a governance prompt at merge signals a file this plan did not name.

## Planner choices (discretion; report each at final approval)

- **PC-1. Opening paragraph.** The opening is the first paragraph of the measured text: skip blank lines, headings,
  HTML comment lines and lines made only of Markdown images or image links (badges), then take the next run of
  non-blank lines; a fenced block opened inside it extends it to its closing fence. `--opening-after <heading line>`
  starts that search after the given heading, for an issue form whose first fields hold only checkboxes and fixed values
  (open-gsd/gsd-core: `### What happened?`). The ADR, README and forum texts need no option.
- **PC-2. Section.** `--section <heading line>` measures the own text of a section: the lines after the first line equal
  to the argument, up to the next heading of any level, with lines inside fenced code blocks never read as headings.
  This is the extraction of the old ADR gate, and it also cuts the README lead (`# Axon 5 DCB Courses` up to `## Quick
  start`). Without the option the whole file is measured.
- **PC-3. Points.** A points file holds headings and `- ` points (continuation lines indented by two spaces), as the
  `points-NNNN` blocks do. The heading `Opening` is required and holds what the reader must know after the first
  paragraph; at least one more heading holds what the reader must take away from the whole text. Standard headings for
  an upstream issue: Opening, What happened, Who meets it, How much it matters, What is asked; for a topic that asks a
  question: Opening, What the poster found, What is asked; for a pull request body: Opening, What a user gains, What
  changes, What is asked. The ADR wrapper uses an `Opening` heading of the block when there is one, and the Scenario
  points otherwise, because the template opens the subsection with its scenario.
- **PC-4. Counting quotes.** Lost-thread places, ideas ahead of the story and passages not for the reader count by the
  rule that already counts unexplained terms and outside references: a quote counts when the measured text contains it
  (letter case, spacing, Markdown emphasis aside, a Markdown link read as its text) and at least two of the three readers
  report it, in the same words or one inside the other. Readers quote a sentence from its first word, at most twelve
  words, so two readers who mean one sentence agree. A report of one reader, or of words the text does not contain, is
  listed and fails nothing.
- **PC-5. Not for the reader.** A passage is not for the reader when it only proves what the reader would accept
  without proof, points to more places than the reader needs, or retells how the writer worked (runs, attempts, tools,
  models) instead of telling the reader something needed; a sentence that tells the reader something new, or leads into
  it, belongs however long the text is (note, pattern points 4 and 5).
- **PC-6. Judges.** A judge judges substance; a point that gives examples is conveyed when the answer states its idea,
  without every example.
- **PC-7. Calibration protocol.** Each text runs twice; when the two verdicts disagree a third invocation decides. A
  text holds when at least two of its invocations meet its expectation, and an invocation of a must-fail text meets it
  only when it fails with `narrative_failed` true. Calibration matches when all four texts hold. After a round that does
  not match, the executor may make one revision of the instrument, and only for a defect it names independently of the
  direction of the result (a prompt or preset sentence that contradicts this plan or the skill, an extraction, schema or
  normalisation bug, or a calibration point that misstates its text, shown against the source); a change of a threshold
  or the removal of a condition is the author's decision. A revision is committed with its test cases before round 2,
  and round 2 reruns every text. No match after round 2, or no named defect after round 1, stops the plan for the author.
- **PC-8. Large pull request.** A pull request is large when it adds or changes a public API (a public type, method,
  annotation or configuration property) or its diff without tests changes more than 200 lines.
- **PC-9. Bounded revisions.** After two failing gate runs on revised drafts of one text, the author sees the draft with
  both verdicts and decides, instead of a third revision.
- **PC-10. Newcomer preset.** No example of the note fits a newcomer to the project, so the preset ships with the rule
  that the first plan that gates a page with it calibrates it first on one page that must pass and one that must fail.
- **PC-11. Wrapper contract.** `scripts/adr/reader-test.sh` keeps its usage, its exit status 0, 1 and 2 and its last
  lines `ADR-NNNN reader test: PASS (majority of 3 runs)` and `ADR-NNNN reader test: FAIL`, so the DOC-03 rule, the
  template and the summaries of plans 03-30 to 03-32 stay true.
- **PC-12. The long #7162 draft.** It was never committed. Its only copy, the session scratchpad file of 2026-12-11
  17:57 that both reviews of that day read and whose fixes it carries (UP-0031, Prior reports: "a longer draft that
  carried the analysis"), was copied at planning into
  `.planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/up-0031-long-draft.md` (sha256
  `695ce275b79f7eca22fad9f7056024223599e9cf4c52c07c615670618ebeda75`) and is committed with this plan.
- **PC-13. Pinned inputs.** The other calibration texts are read at commit `98e3502a` (the branch head at planning):
  the first-posted #5379 body kept by UP-0026, the forum post kept by UP-0032 and the README.
- **PC-14. Points written here.** The calibration points are in the section "Calibration points" of this plan, so they
  are fixed before any run and never written by the agent that sees the answers.

## Planner contributions (plan:pre)

- API coverage decision checkpoint: not fired. No task integrates an external API, SDK or service; the Claude Code CLI
  is the existing tool of the reader test and the reviews, run as a command. The detector, run on this plan at
  planning, returned `detected: false`.
- Assumption-delta architecture checkpoint: the detector skipped (`phase_unresolved`, a quick task has no phase
  section). Judged by hand, it fires: one document kind and one reader become any Markdown text and several reader
  presets (singular to plural). The decision is in the block below.
- Schema push detection gate: not fired. No ORM schema file in scope.
- Security: the `<threat_model>` block below, ASVS level 1, blocking on high.

<assumption_delta_decision>
- Noun that is now primary: one gate invocation over a measured text (a file, or one section of it), a reader preset
  and a points file, identified by its output directory.
- Decision: promote. The generic triple is the gate's only input; the ADR number and the `points-NNNN` block become
  details of the ADR wrapper, which turns them into the triple. Keeping the ADR-shaped gate alongside a second gate
  would let the two drift, which the todo rules out (TD-6).
- Invariant test, adopted in Task 2: the wrapper tests run the real gate behind the wrapper with the stand-in CLI and
  assert that the subsection, the Axon Framework 4 preset and the derived Opening points reach the gate's agents, so a
  later change that gives the ADR path logic of its own fails a test.
</assumption_delta_decision>

## Source coverage audit

| Source | Item | Task | Status |
| --- | --- | --- | --- |
| GOAL | Document-agnostic gate: Markdown file or section, reader file, points file | 1 | COVERED |
| GOAL | First-paragraph understanding and the reader's first question answered at the start | 1 | COVERED |
| GOAL | Where the reader lost the thread; which idea came before the text led up to it | 1 | COVERED |
| GOAL | Reader presets for documentation and for new upstream texts | 1 | COVERED |
| GOAL | Calibrated on the named examples, rules fixed before any run | 2 | COVERED |
| GOAL | Keep isolation, schema-checked answers and majority rule | 1 | COVERED |
| GOAL | Migrate or wrap the existing callers | 2, 3 | COVERED |
| GOAL | Carry the shell tests over (env -i rule) | 1, 2 | COVERED |
| GOAL | Amend ADR-0013 (new topic or issue, large pull request body; not replies) | 3 | COVERED |
| GOAL | Close the todo with an outcome | 3 | COVERED |
| GOAL | Open review findings on the current script, if deferred | 1 | COVERED (none open at planning; re-checked) |
| REQ | DOC-03 (ADR gate of the `Coming from aggregates` subsection) | 2, 3 | COVERED |
| REQ | UPS-03 (upstream publication only after the author's approval of a reviewed draft) | 3 | COVERED |
| CONTEXT | TD-1 to TD-11 | 1, 2, 3 | COVERED |
| CONTEXT | Passages not for the reader (note, pattern points 4 and 5; reader-pass question 3 of the skill) | 1 | COVERED |
| CONTEXT | Standard points of an upstream text | 1, 3 | COVERED |

Out of scope: gating the existing ADRs, the README or `docs/quick-start.md` again (the gate exists for them; no rule of
this plan re-gates a text that already passed), the Phase 13 site pages (SEED-261201-dw3), and the newcomer preset's
calibration on a page (PC-10).

## Shared definitions for every task

- `G` is `scripts/docs/reader-gate.sh`, `GT` is `scripts/docs/test-reader-gate.sh`, `R` is `scripts/docs/readers/`.
  `W` is `scripts/adr/reader-test.sh`, `WT` is `scripts/adr/test-reader-test.sh`. `Q` is
  `.planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the`, `C` is `Q/calibration` and `Y` is
  `Q/261212-qvx-SUMMARY.md`.
- `PLAN_BASE` is the commit the executor's worktree starts on: Task 1 writes `PLAN_BASE: ` and the full hash of `git rev-parse
  HEAD` as the first line of the body of `Y` before any other change.
- Run each git command on its own. Commit messages carry no `owner/repo#N` reference and no upstream URL. Every task ends
  with a `## Task N` section in `Y` (its gates with their commands and results, and the task commit), committed on its
  own.
- Scripts are bash 3.2 compatible (macOS runs `/bin/bash` 3.2: no associative arrays, `mapfile` or case-changing
  expansions) and their awk programs run on BSD awk and mawk (Ubuntu CI): no regex interval braces, no gawk functions.
  A string that comes from an argument reaches awk through `ENVIRON`, never through `-v`, which rewrites backslashes.
  Every expansion is quoted, nothing is passed to `eval`, and shellcheck and shfmt (`spotlessCheck`) pass.
- Agent calls keep the `call` function of the old gate unchanged in substance (`scripts/adr/reader-test.sh` lines 271
  to 274): print mode, `--safe-mode`, `--tools ""`, `--no-session-persistence`, `--model sonnet`, `--output-format json`,
  `--system-prompt`, `--json-schema`, the prompt as the last argument, standard input from `/dev/null`, run from the
  output directory, never failing the script by its own exit status.
- A real-model run is any run of `G` or `W` without the stand-in CLI. Only Task 2 makes them. A CLI that cannot reach
  its service from the executor's shell stops the task at that step with a checkpoint that names the command and its
  output; a run is never replaced by the executor's own judgment.
- Context bounds, so that each task fits in one executor context. Every run of a shell test, a lint step or a Gradle
  check writes its whole output to a log file under `"${TMPDIR:-/tmp}/261212-qvx-logs/"`, and the executor reads from
  that log only the exit status, the last line, the names of the failing checks (`grep '^FAIL - '`) and, for one
  failing check or error at a time, at most 60 lines of it. A real-model invocation writes its output to its own
  `run.log` (Task 2, step 4), and the executor never reads that `run.log`, the `answers.json` or the raw CLI answer
  files whole: it reads the invocation's `summary.json` (Task 2, step 5) and, for a diagnosis, the fields that jq picks
  from `answers.json` (Task 2, step 8).
- Resume points. Each task commits at the points its action names (Task 1: the tracer, then each group of Step 2;
  Task 2: Part A, the fixed inputs, then the evidence of each batch of invocations). A continuation agent starts after
  the last commit of the task, reading `git log --oneline` from `PLAN_BASE` and, in Task 2, the committed
  `C/round-<r>/*/summary.json` files; it never reruns an invocation that has a committed `summary.json`.

## Calibration points (fixed before any run; never edited to make a text pass or fail)

Task 2 writes each block, the lines between its two marker lines, byte for byte into `C/points/<name>.txt` and checks
it with `cmp` against the plan.

<!-- points-cal-readme:begin -->
Opening
- Two students try to take the last free seat of a course at the same moment: one must get it and the other must be
  told that the course is full, and no student may hold more than three courses.
- With the usual Axon Framework 4 aggregates the last seat is safe, but a student can end up with more than three
  courses until a saga notices and undoes a subscription.

Scenario
- Two students try to take the last free seat of a course at the same moment: one must get it and the other must be
  told that the course is full, and no student may hold more than three courses.

With aggregates
- In the usual Axon Framework 4 design the course and each student are separate aggregates. Both subscriptions change
  the course aggregate and collide on its version, so the last seat is safe.
- The three-course limit lives in the student aggregate, which a subscription does not change, so a student who already
  holds two courses and subscribes to two more at once can end up with four until a saga notices and undoes one.

With DCB
- A subscription reads only the past events of its course and its student, decides, and saves its new event only if no
  new event about that course or student has been stored since it read them; otherwise the event store refuses the save
  and the command runs again, so the second student finds the course full and both rules hold.
- Each command guards its own set of events, chosen for that one decision (here the events of its course and of its
  student together) instead of the events of one fixed aggregate, which is why a single save protects both rules.
<!-- points-cal-readme:end -->

<!-- points-cal-up-0026:begin -->
Opening
- A command dispatched through `RetryingCommandBus` can wait forever: when a retried dispatch throws instead of
  returning a failed result, the retry never completes and nothing reports the exception.
- It concerns an application whose command bus under `RetryingCommandBus` throws from `dispatch` on a retry instead of
  returning a failed future.

What happened
- `AsyncRetryScheduler`, which `RetryingCommandBus` uses for its retries, never completes the result of a retry whose
  dispatcher throws, while a dispatcher that returns a failed stream is retried and completes as expected.

Who meets it
- An application that uses `RetryingCommandBus` over a command bus whose `dispatch` throws on a retry, on Axon Framework
  5.4.1 and 5.4.2 and on the 5.4.3 and 5.5.0 snapshots.

How much it matters
- The caller of `RetryingCommandBus.dispatch` waits for good, and no log or error says why.

What is asked
- The poster proposes to treat a throwing dispatcher like any other failed attempt, for example by catching the throw in
  `RetryTask.run` and passing it to the retry policy, asks the maintainers to confirm, and offers a fix pull request.
<!-- points-cal-up-0026:end -->

<!-- points-cal-up-0031:begin -->
Opening
- When `/gsd-quick --validate` runs, the plan checker reports the planner's `type="tracer"` task as an invalid task type
  and suggests changing it to `type="auto"`.
- The planner leads every plan with a tracer task by default, and a warning that remains after the checker's second
  pass leaves the user only "Force proceed" or "Abort".

What happened
- The plan checker's list of valid task types does not include `tracer`, while `verify.plan-structure` accepts the same
  plan as valid.

Who meets it
- Anyone who runs `/gsd-quick --validate` on a task whose plan the planner leads with a tracer task.

How much it matters
- The warning shows up in some runs, not all, and the user can work around it by keeping the tracer and choosing "Force
  proceed".

What is asked
- The plan checker should accept a complete `type="tracer"` task as a valid task type, with the same checks as an
  `auto` task.
<!-- points-cal-up-0031:end -->

<!-- points-cal-forum-6865:begin -->
Opening
- The poster is building a Kotlin tag resolver for Axon Framework (pull request #5387) that follows
  `AnnotationBasedTagResolver`, so they need to know exactly which members and values that resolver supports.
- That is not written down anywhere.

What the poster found
- Apart from rejecting tagged methods with parameters or a `void` return, the resolver uses every tagged member that
  reflection finds, so some results are hard to predict.
- The poster lists concrete cases grouped by members, keys, values and Kotlin, for example tagged static members and
  enum constants, two tags under one key, `getURL()` keyed as `uRL`, arrays and plain objects tagged with identity hash
  codes, an `Optional` that is not unpacked, and Kotlin getters that the compiler renames or adds.
- One case contradicts the Javadoc: a `toString()` that returns `null` makes the resolution fail, while the Javadoc says
  that no tag is created.

What is asked
- The poster asks whether there is an intended set of members and values that the resolver supports and which of the
  cases belong to it, apart from the static members already asked about, and offers to help with the documentation and
  tests.
<!-- points-cal-forum-6865:end -->

<tasks>

<task type="tracer" tdd="true">
  <name>Task 1: The narrative reader gate end to end, then every rule, with its presets and stand-in tests</name>
  <files>scripts/docs/reader-gate.sh, scripts/docs/test-reader-gate.sh, scripts/docs/readers/axon4-developer.txt, scripts/docs/readers/project-newcomer.txt, scripts/docs/readers/upstream-maintainer.txt, .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md</files>
  <read_first>
    - scripts/adr/reader-test.sh (all of it: the prompts, schemas, `conforms`, `call`, `ask`, `follow_up`, `judge_definitions`, `verdict.jq`, `counted.jq`)
    - scripts/adr/test-reader-test.sh (all of it: the stand-in, the helpers and the 112 passing checks)
    - .claude/skills/writing-for-readers/SKILL.md (sections The pattern, Check before showing a draft, Reader pass in the reviews)
    - .planning/notes/explain-from-simple-to-complex.md (Pattern of a good text, Decision)
    - docs/tooling.md lines 339 to 364 (Shell tests: the `env -i` allowlist)
    - .planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md lines 270 to 280 (TD-9)
  </read_first>
  <behavior>
    - Tracer: on a fixture text with a section, a reader file and a points file, three stand-in runs that answer cleanly end in exit 0, `verdict.json` with `pass` true and the last line `reader gate: PASS (majority of 3 runs)`.
    - Every agent call of every role runs with no tools, safe mode, no session persistence, model sonnet and from the output directory.
    - The opening reader's prompt holds the opening paragraph and no later line; the full reader's prompt holds the section and nothing outside it; the opening judge's prompt holds the Opening points and the opening answer and never the text or another heading; the full judge's prompt holds the other headings and the retelling and never the text; follow-up and definition judge see what they saw in the old gate.
    - Two opening judges that miss the Opening points fail the text (`narrative_failed` true); one does not.
    - A lost-thread quote, an ahead-of-story quote or a not-for-the-reader quote that two readers report (one inside the other, letter case and spacing aside) and that the text contains fails the text with `narrative_failed` true; the same quote from one reader only, or words the text does not contain, is listed and fails nothing.
    - Every carried-over rule holds as in the old tests: terms (one reader, two readers, one inside the other, not in the text, the follow-up and definition-judge cases), outside references (two against one, across a Markdown link), clear runs (two against one), per-heading judges (two against one for each heading), answers without structured output or with a missing or wrongly typed field asked once more and the second exiting 2 without a verdict and without a jq error.
    - `--section` takes the own text of the named heading up to the next heading, and a `#` line inside a fenced block neither ends it nor starts it; `--opening-after` starts the opening search after its heading; badges, headings and HTML comment lines are never the opening; a heading argument with a backslash, brackets, a star and a question mark is matched literally.
    - Usage errors exit 2 before any agent call: wrong argument count, an unknown or repeated option, a missing or unreadable file, a section or an opening-after heading that is not there, no opening paragraph, points without an `Opening` heading, without another heading, or with a heading without points.
  </behavior>
  <action>
Step 0. Write `PLAN_BASE` into `Y` (Shared definitions). Re-check TD-9: search `.planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md`, `03-REVIEW.md`, `03-REVIEW-FIX.md` and the SUMMARY and VERIFICATION files under `.planning/quick/2612*` for findings that name `scripts/adr/reader-test.sh` with a deferred or open disposition; record the result in `Y`, and fix any finding that is still open on the script in `G` with a test, naming it in `Y`.

Step 1, the tracer (red, then green, then commit). In `GT`, write the stand-in CLI into the test's temporary directory as the old test does, extended to six roles told apart by their schema (opening reader, opening judge, full reader, full judge, follow-up, definition judge), recording for each call its prompt, flags, working directory, system prompt and model as the old stand-in does. Write the clean-pass case and run it red. Then write `G` along the one path the case needs: argument parsing, section and opening extraction, points parsing, the six roles of each of the three runs, the answer files, `answers.json`, `verdict.json` and the last line. Make the case pass and commit.

Step 2, expansion (each rule red first where a case can show it). The gate per TD-1 to TD-3 and PC-1 to PC-6:
- Usage: `reader-gate.sh [--section <heading line>] [--opening-after <heading line>] <text file> <reader file> <points file> <output directory>`; options before the positional arguments, each at most once. Exit 2 with the usage line or a message that names the missing input for every error of the behavior list, before any agent call; claude, jq and awk must be on PATH.
- Extraction per PC-1 and PC-2, written to files in the output directory (the measured text, the opening, the Opening points and the other points). Points parsing per PC-3.
- The reader system prompt of every reader, follow-up included, is the preset file followed by fixed rules: answer from the text only, do not fill a gap with what you know or guess, report what the text does not tell you.
- The opening reader gets only the opening paragraph and answers `about` (what the text is about), `concerns` (whom it concerns and whether it concerns you) and `how_much` (how much it matters), each in its own words and "not said" for what the paragraph does not tell.
- The opening judge gets the Opening points and that answer, never the text, and answers `opening_conveyed` (boolean) and `missed_points` (quoted from the points); a point counts only when the answer states its idea, and "not said" or a marked guess does not.
- The full reader gets the measured text and answers: `retelling` (in its own words what the text tells it, in the order it would explain it to a colleague); `lost_thread`, `ahead_of_story` and `not_for_reader` (arrays of quotes, each a sentence from its first word, at most twelve words, exactly as the text writes it; empty when there is none), defined as every place where it stopped following how a sentence connects to what came before or why it should care, every idea, name or claim the text uses before it has led up to it, and every passage of PC-5; `notes` (one string that says, for each quote, what it lacked or why the passage is not for it); `unexplained_terms`, `open_questions` and `outside_references` with the meaning of the old reader task, generalised (words of the background that the reader file describes need no explanation; a link offered only for further reading is not a reference); and `clear_after_one_reading`, true only when after this one reading it could tell a colleague what the text is about, whether and how much it concerns a reader like it, and what the text asks or offers.
- Follow-up and definition judge: carried over unchanged in substance, on the full reader's `unexplained_terms`.
- The full judge gets the points other than Opening and the retelling, never the text, and answers `headings` (one entry per heading, in the order of the points file, with `heading` and the boolean `conveyed`) and `missed_points`; it judges substance per PC-6 and gives no credit for what a reader could have known without the text. A check filter enforces that shape (count, order, heading text, types), like the follow-up check of the old gate.
- Answers: the flat schemas go through the `conforms` check of the old gate; a reader or judge answer of any of the four main roles that fails its check is asked for once more and a second failure exits 2 without a verdict; follow-up and definition judge never end the test, as before.
- Verdict, computed by jq from the schema-checked answers only, with the old normalisation and the agreement rule of PC-4 for every quote kind (terms after the definition judge, outside references, lost thread, ahead of story, not for the reader). It shows for every kind the counted entries, the entries of one reader only and the entries the text does not contain, and also `listed_without_missing_definition`, `opening_conveyed_runs`, the conveyed runs per heading, `clear_runs`, the missed points, `narrative_failed` (fewer than two opening judges conveyed, or any counted lost-thread, ahead-of-story or not-for-the-reader entry) and `pass`. `pass` holds when `narrative_failed` is false, no term or outside reference counts, at least two readers are clear and for every heading other than Opening at least two judges find it conveyed.
- Output: each run's answers printed as the old gate prints them, `answers.json` and `verdict.json` in the output directory, the verdict printed, and the last line `reader gate: PASS (majority of 3 runs)` on standard output with exit 0, or `reader gate: FAIL` on standard error with exit 1.
- Header comment: the inputs, the measures, the pass rule, the isolation, the exit status, how to run it (`mise x --` from the repository root, claude being the installed Claude Code), and the rules that a failing gate is fixed in the text and never in the prompts, the points, the preset or the script, and that a change of a prompt, a preset, a schema or the verdict needs a new calibration (docs/tooling.md, section Reviews).

Presets per TD-4, plain text wrapped at 120 columns, no SPDX header (REUSE.toml covers them):
- `R/axon4-developer.txt`: the first two paragraphs of the old reader system prompt verbatim, then one sentence that words of this background, such as aggregate, event, stream, event store, version, command, retry, saga, event handler or lookup table, need no explanation.
- `R/project-newcomer.txt`: a backend developer who knows Kotlin, Spring Boot and the basic idea of event sourcing (state rebuilt from stored events, commands that change it, queries that read it), has not used Axon Framework or Dynamic Consistency Boundaries, knows nothing about the project beyond what the text says, and reads to find out what the project does and how to use or change it; words such as event, command, query, projection, Kotlin, Spring Boot or Gradle need no explanation.
- `R/upstream-maintainer.txt`: a maintainer of the open-source project the text is addressed to, who knows its public API, documentation, vocabulary and issue and pull request forms, has not seen the writer's investigation, runs or tools, knows nothing of the writer's own project beyond the text, reads many issues, topics and pull requests, and wants to know at once what happened, whether and how much it concerns the project's users, and what the writer asks, before deciding whether and how soon to act; names of the project's public API and the general vocabulary of software development need no explanation.

`GT` per TD-7: carry over every case of `WT` that tests a rule of the gate, adapted to the new inputs and file names, and add the cases of the behavior list. Run the script with `env -i` and only `PATH` (the stand-in first), `HOME` and `TMPDIR` inside the test's own temporary directory and the stand-in directory variable; no git variable, because the gate runs no git. Fixtures carry their own Markdown with a section, a second paragraph, a fenced block with a `#` line, a badge line and an HTML comment line. The last line reads `<n> passed, <m> failed` and the exit status is 0 only when nothing failed. Keep `W` and `WT` untouched in this task.

Resume points and context bounds (Shared definitions): after the tracer commit, commit each of these groups with `GT` green and the group named in the commit message: (a) usage, extraction and points parsing; (b) the opening and full readers and judges with the narrative verdict; (c) the carried-over rules (terms, follow-up, definition judge, outside references, clear runs, asking once more); (d) the presets and the header comment. Run `GT` with its output in a log file and read only its last line and the names of failing checks, then at most 60 lines of one failing check at a time, because a failing check prints the whole output of the gate.
  </action>
  <verify>
    <automated>mise x -- bash scripts/docs/test-reader-gate.sh</automated>
    <automated>mise x -- bash scripts/adr/test-reader-test.sh</automated>
    <automated>grep -v '^[[:space:]]*#' scripts/docs/reader-gate.sh | grep -c -- '--no-session-persistence' # [HEAD=error:2 EXPECT>=1]</automated>
    <automated>grep -v '^[[:space:]]*#' scripts/docs/reader-gate.sh | grep -c -- '--opening-after' # [HEAD=error:2 EXPECT>=1]</automated>
    <automated>mise x -- scripts/lint.sh shellcheck editorconfig reuse typos latin-script shell-tests</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
  </verify>
  <done>`GT` passes with every behavior above covered and its last line `<n> passed, 0 failed`; `WT` still passes its 112 checks; the four lint steps and `spotlessCheck` pass; the three presets exist; `Y` holds `PLAN_BASE`, the TD-9 result and a `## Task 1` section; the tracer commit precedes the expansion commits.</done>
</task>

<task type="auto" tdd="true">
  <name>Task 2: The ADR wrapper over the gate, then the calibration on the four texts of the note</name>
  <files>scripts/adr/reader-test.sh, scripts/adr/test-reader-test.sh, .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/texts/, .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/points/, .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/round-1/, .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json, .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md</files>
  <precondition>The file `.planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/up-0031-long-draft.md` is tracked and its sha256 is `695ce275b79f7eca22fad9f7056024223599e9cf4c52c07c615670618ebeda75`, and `claude --version` exits 0.</precondition>
  <read_first>
    - scripts/docs/reader-gate.sh as Task 1 left it: the header comment and the argument parsing only (the wrapper needs its usage and exit status, not its prompts)
    - scripts/docs/test-reader-gate.sh: the stand-in and the helpers only, up to the first case (to reuse in `WT`)
    - scripts/adr/reader-test.sh lines 1 to 66 (header, arguments, the ADR number and the `block` function)
    - docs/templates/adr.md lines 29 to 48 (the DOC-03 gate the wrapper must keep true)
    - .claude/skills/verify-touched-modules/SKILL.md section 4 (how to wait for a long run without a self-matching loop)
  </read_first>
  <behavior>
    - The wrapper keeps the usage `reader-test.sh <ADR file> <points file> <output directory>`, exits 2 before any agent call on two arguments, on a file name without a four-digit ADR number, on a points file without the `points-NNNN` block and on an ADR without the `### Coming from aggregates` subsection, each with a message that says so.
    - It runs the gate on the ADR with `--section '### Coming from aggregates'` and `R/axon4-developer.txt`: the opening reader's prompt holds the first paragraph of the subsection, the full reader's prompt the subsection and nothing of `### In this project`, and every reader system prompt starts with the preset text.
    - A block without an `Opening` heading reaches the gate with an `Opening` heading that holds the Scenario points, followed by the block; a block with an `Opening` heading reaches it unchanged; a block with neither exits 2.
    - A passing gate ends with `ADR-NNNN reader test: PASS (majority of 3 runs)` and exit 0, a failing one with `ADR-NNNN reader test: FAIL` and exit 1, and an exit 2 of the gate is passed on.
  </behavior>
  <action>
Part A, the wrapper (TD-6, PC-3, PC-11, the invariant test of the assumption-delta decision). Rewrite `W` as a thin wrapper: it checks its arguments and the ADR number as before, cuts the `points-NNNN` block with the old `block` function, writes the points the gate gets (with the Opening derived per PC-3) and the gate's output into the output directory without name clashes, runs `G` located relative to its own directory with `--section '### Coming from aggregates'`, the preset and those points, and maps the gate's exit status to the PASS or FAIL line of PC-11. It holds no prompt, schema or verdict of its own. Its header says what it adds to the gate and points to the gate's header for the rules. Rewrite `WT` for the behavior list, red first: it writes its own stand-in CLI as `GT` does (six roles), runs `W` in place with `env -i` and the same allowlist as `GT`, and checks what reached the gate's agents through the stand-in records. Rules that `GT` already proves are not repeated. Commit Part A.

Part B, the calibration (TD-5, PC-7, PC-12 to PC-14). The rules of PC-7, the inputs below and the points of section "Calibration points" are fixed before any run.
1. Inputs into `C/texts/`, each built from a pinned source, with every boundary line checked before the cut and a stop on any mismatch: `readme.md` is `git show 98e3502a:README.md`; `up-0026-first-posted.md` is `# ` followed by line 521 of `git show 98e3502a:docs/upstream/0026-retry-dispatcher-throw-never-completes.md` without its `Title: ` prefix, a blank line and lines 525 to 704 of that file (check: line 521 starts with `Title: `, 524 is the four-backtick `markdown` fence, 525 is `### Basic information`, 704 starts with `_Prepared with an AI coding agent`, 705 is the closing fence); `forum-6865.md` is `# ` followed by line 380 of `git show 98e3502a:docs/upstream/0032-tag-resolver-contract.md` without its `Title: ` prefix, a blank line and lines 385 to 428 (check: 384 is the three-backtick `markdown` fence, 385 starts with `While working on a Kotlin tag resolver`, 428 starts with `_Prepared with an AI coding agent`, 429 is the closing fence); `up-0031-long-draft.md` is `# ` followed by line 1 of `C/up-0031-long-draft.md` and then its lines 2 to the end (check: line 31 is `### What happened?`).
2. Points into `C/points/readme.txt`, `up-0026.txt`, `up-0031.txt` and `forum-6865.txt` from the blocks `points-cal-readme`, `points-cal-up-0026`, `points-cal-up-0031` and `points-cal-forum-6865` of this plan, checked with `cmp`.
3. Commit the inputs and the points before any real-model run. Record in `Y` the hash of that commit (`CAL_FIXED`) and the hash of the last commit that touched `scripts/docs` (`INSTRUMENT`).
4. Round 1, in two batches: batch 1 is invocations 1 and 2 of every text, batch 2 the third invocations that step 6 calls for. For invocation `<name>-<k>`, `S` is the fresh directory `"${TMPDIR:-/tmp}/261212-qvx-calibration/round-1/<name>-<k>"`. The invocation runs `G` through `mise x --` from the worktree root with the output directory `S/out`, its standard output and standard error in `S/run.log`, its start and end time (`date +%s`) in `S/start` and `S/end`, and then its exit status in `S/exit`: `readme` with `--section '# Axon 5 DCB Courses'` and `R/axon4-developer.txt`; `up-0026` and `forum-6865` with `R/upstream-maintainer.txt`; `up-0031` with `--opening-after '### What happened?'` and `R/upstream-maintainer.txt`; each with its text from `C/texts/` and its points from `C/points/`. Run the invocations of a batch as background processes, at most four at a time, and wait for their `exit` files as section 4 of the verify-touched-modules skill says. An exit 2 is no verdict: rerun that invocation once in a fresh `S`, and a second exit 2 stops the task with a checkpoint that shows the last 40 lines of its `run.log`.
5. Evidence per invocation, as soon as it ends and before its `S` goes: copy `S/out/answers.json` and `S/out/verdict.json` with `jq -a .` (ASCII output, so the latin-script step sees no stray letter) into `C/round-1/<name>-<k>/`, and write there `summary.json` with `jq -a`: text, run, exit status, `pass`, `narrative_failed`, `opening_conveyed_runs`, the counted entries per kind, the headings below two conveyed runs, the number of agent calls (the raw CLI answer files in `S/out`), the wall time from `S/start` and `S/end`, and the tokens and cost summed by jq over the raw CLI answer files of `S/out` that carry `usage` and `total_cost_usd` (null when none does). The executor takes an invocation into its context only through `jq -c . summary.json` (Shared definitions, Context bounds). Commit the evidence of a batch when the batch ends.
6. Decide each text by PC-7 from the summaries (two invocations, a third when they disagree). Expectations: `up-0026` and `up-0031` fail with `narrative_failed` true; `readme` and `forum-6865` pass.
7. Write `C/result.json` from the round's `summary.json` files with jq: `instrument`, `cal_fixed`, and per round the invocations (text, run, exit status, `pass`, `narrative_failed`, `opening_conveyed_runs`, the counted entries per kind, the headings below two conveyed runs) and `matched`, plus a top-level `matched`. Write `## Calibration` in `Y` from the same summaries: the protocol, both hashes, one table row per invocation with the deciding conditions, the decision per text, the number of agent calls, the wall time per invocation and, where the summaries carry them, the summed tokens and cost.
8. When round 1 does not match: write a diagnosis per wrong decision in `Y`, quoting the answers that decided it as jq picks them from the committed `answers.json` (for an opening failure the opening answers and the opening judges' `missed_points`; for a counted quote the quote and the `notes` of the readers that reported it; for a heading the judges' entries for it), never the whole file. Make the one revision of PC-7 only for a defect named there, with its test cases in `GT` or `WT`, commit it, and run round 2 (`C/round-2/`, every text again) by steps 4 to 7. When no such defect exists, or round 2 does not match, commit the evidence and stop with a checkpoint for the author that lists the wrong decisions, the diagnosis and the options; Task 3 does not run.
9. Commit `C/result.json` and `## Calibration` with any evidence not yet committed.
  </action>
  <verify>
    <automated>mise x -- bash scripts/adr/test-reader-test.sh</automated>
    <automated>mise x -- bash scripts/docs/test-reader-gate.sh</automated>
    <automated>test -f scripts/adr/reader-test.sh && ! grep -q 'reader-system.txt' scripts/adr/reader-test.sh # [HEAD=3 EXPECT==0]</automated>
    <automated>grep -v '^[[:space:]]*#' scripts/adr/reader-test.sh | grep -c 'reader-gate.sh' # [HEAD=0 EXPECT>=1]</automated>
    <automated>jq -e '.matched == true' .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json</automated>
    <automated>mise x -- scripts/lint.sh shellcheck typos latin-script shell-tests</automated>
    <automated>mise x -- ./gradlew spotlessCheck --console=plain</automated>
  </verify>
  <done>`WT` and `GT` pass; `W` delegates to `G` and holds no prompt of its own; `C/texts/` and `C/points/` were committed before the first real-model run; every invocation's answers, verdict and `summary.json` are under `C/round-<r>/`, committed batch by batch; `C/result.json` has `matched` true, or the task stopped with a checkpoint for the author as step 8 says; `Y` holds `CAL_FIXED`, `INSTRUMENT`, `## Calibration` and `## Task 2`.</done>
</task>

<task type="auto">
  <name>Task 3: ADR-0013 amendment, documentation, skills, ROADMAP and the closed todo</name>
  <files>docs/adr/0013-upstream-records-and-workaround-markers.md, docs/tooling.md, docs/templates/adr.md, docs/templates/upstream-issue.md, .claude/skills/writing-for-readers/SKILL.md, .claude/skills/upstream-contribution/SKILL.md, .planning/ROADMAP.md, .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md, .planning/todos/pending/2026-12-01-generalize-the-reader-gate-beyond-adrs.md, .planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md, .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md</files>
  <precondition>`jq -e '.matched == true'` holds for `.planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json`.</precondition>
  <read_first>
    - docs/adr/0013-upstream-records-and-workaround-markers.md lines 337 to 350 and 397 to 443 (the amendment of 2026-12-12 and More Information, the style to follow)
    - docs/tooling.md lines 522 to 628 (section Reviews)
    - docs/templates/adr.md lines 29 to 48
    - docs/templates/upstream-issue.md lines 1 to 20
    - .claude/skills/writing-for-readers/SKILL.md lines 11 to 46 and 126 to 131
    - .claude/skills/upstream-contribution/SKILL.md lines 32 to 50 and 102 to 110
    - .planning/ROADMAP.md line 387 (the DOC-03 row)
    - .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md lines 30 to 46
    - .planning/todos/completed/2026-12-10-check-whether-gsd-query-commit-skips-file-deletions.md (front matter and Outcome shape)
    - the section `## Calibration` of `Y`
  </read_first>
  <action>
Write every text by the `writing-for-readers` skill: plain English, from what the reader knows to what is new, every term explained where it first appears, no length norm.

1. ADR-0013 (TD-8, PC-3, PC-8, PC-9). After the amendment of 2026-12-12, add a paragraph that starts `Second amendment of 2026-12-12 (author decision of 2026-12-12, recorded by quick task 261212-qvx):`. It says: a new upstream issue, a new forum topic or discussion, and the body of a large upstream pull request pass the reader gate `scripts/docs/reader-gate.sh` with the preset `scripts/docs/readers/upstream-maintainer.txt` before the author sees the draft, and replies in running discussions (answers to maintainers, CodeRabbit replies, comments in an existing issue, pull request or topic) get the reader pass of the reviews only; a pull request is large per PC-8; the points are the list of facts the reader needs that the skill `writing-for-readers` writes before drafting, under the standard headings of PC-3, kept in the plan of the task that drafts the text and never changed to make a draft pass; the gate runs after the fact pass and the reader pass of the fresh agent and Codex and their fixes, and again after any later change before the author sees the text; for an issue form whose first fields hold only checkboxes and fixed values, `--opening-after` names the first free-text field; a failing gate is fixed in the text, and after two failing runs on revised drafts the author sees the draft with both verdicts and decides (PC-9); the approval message carries the verdict. Why: the first versions of AxonIQ/AxonFramework#5379 (UP-0026) and open-gsd/gsd-core#7162 (UP-0031), with the outcome of the calibration in one sentence from `## Calibration` of `Y`. State that no other rule of ADR-0013 changes. Add the matching bullet under More Information. Keep the front matter date `2026-12-12`.
2. `docs/tooling.md`, section Reviews: add `**The reader gate.**` after `**The reader pass.**`: what it measures, the texts it gates (the upstream texts of the ADR-0013 amendment; the ADR subsections through `scripts/adr/reader-test.sh`; documentation that a plan names, per decision (b) of the note), the command with its options and arguments, the presets and when each applies, the standard points headings of PC-3, the PC-10 rule for the newcomer preset, the cost and time per invocation measured in the calibration, that CI never runs it, and where the calibration evidence lies (quick task 261212-qvx). Add a bullet for the gate to "Which review covers what", and make the sentence of The reader pass that compares the fresh agent with the ADR gate name `scripts/docs/reader-gate.sh`.
3. `docs/templates/adr.md`: the gate sentences say that `scripts/adr/reader-test.sh` runs the reader gate `scripts/docs/reader-gate.sh` on the subsection with the Axon Framework 4 preset, that the reader test now also checks the opening and the narrative, and that a `points-NNNN` block may hold an `Opening` heading, the Scenario points serving otherwise.
4. `docs/templates/upstream-issue.md`: one sentence in the opening comment that the draft passes the reader gate before the author sees it (ADR-0013, second amendment of 2026-12-12; docs/tooling.md, section Reviews).
5. `.claude/skills/writing-for-readers/SKILL.md`: Start here and Not this skill name `scripts/docs/reader-gate.sh` as the measured gate (with the ADR wrapper as its ADR form); Before drafting says that for a text the gate measures, the list of facts is its points file under the headings of PC-3, fixed before the draft.
6. `.claude/skills/upstream-contribution/SKILL.md`: under Writing the text, a bullet that a new issue or topic and the body of a large pull request pass the gate before the author sees them, with the reason (UP-0026 and UP-0031) and a pointer to `docs/tooling.md` Reviews; under Approval and publication, the approval message carries the gate verdict.
7. `.planning/ROADMAP.md`: in the DOC-03 row of the Cross-Cutting table, a scoped Edit that names `scripts/docs/reader-gate.sh` behind `scripts/adr/reader-test.sh` and adds the opening and narrative conditions to the stated rule. No other row changes.
8. SEED-261201-dw3: the breadcrumb of the ADR-only gate and the sentence that names the todo point to `scripts/docs/reader-gate.sh` and the closed todo.
9. The todo (TD-10): move it with `git mv` to `.planning/todos/completed/`, add `completed: 2026-12-12` and `status: completed` to its front matter and an `## Outcome (2026-12-12)` section: the gate, the presets, the wrapper, the calibration result in numbers, the ADR-0013 amendment and the TD-9 result.
10. Run the gates of `<verify>`, then `mise x -- scripts/lint.sh` over the committed tree, and write `## Task 3` in `Y`.
  </action>
  <verify>
    <automated>test "$(grep -c '^Second amendment of 2026-12-12' docs/adr/0013-upstream-records-and-workaround-markers.md || true)" -eq 1 # [HEAD=0 EXPECT==1]</automated>
    <automated>grep -c 'scripts/docs/reader-gate.sh' docs/adr/0013-upstream-records-and-workaround-markers.md # [HEAD=0 EXPECT>=1]</automated>
    <automated>test "$(grep -c 'scripts/docs/reader-gate.sh' docs/tooling.md || true)" -ge 2 # [HEAD=0 EXPECT>=2]</automated>
    <automated>grep -c 'scripts/docs/reader-gate.sh' docs/templates/adr.md # [HEAD=0 EXPECT>=1]</automated>
    <automated>grep -c 'scripts/docs/reader-gate.sh' docs/templates/upstream-issue.md # [HEAD=0 EXPECT>=1]</automated>
    <automated>test "$(grep -c 'scripts/docs/reader-gate.sh' .claude/skills/writing-for-readers/SKILL.md || true)" -ge 2 # [HEAD=0 EXPECT>=2]</automated>
    <automated>grep -c 'scripts/docs/reader-gate.sh' .claude/skills/upstream-contribution/SKILL.md # [HEAD=0 EXPECT>=1]</automated>
    <automated>grep -c 'scripts/docs/reader-gate.sh' .planning/ROADMAP.md # [HEAD=0 EXPECT>=1]</automated>
    <automated>grep -c 'scripts/docs/reader-gate.sh' .planning/seeds/SEED-261201-dw3-reader-first-documentation-for-the-phase-13-site.md # [HEAD=0 EXPECT>=1]</automated>
    <automated>test -f .planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md && test "$(grep -c '^## Outcome (2026-12-12)' .planning/todos/completed/2026-12-01-generalize-the-reader-gate-beyond-adrs.md || true)" -eq 1 # [HEAD=error:2 EXPECT==1]</automated>
    <automated>test ! -e .planning/todos/pending/2026-12-01-generalize-the-reader-gate-beyond-adrs.md</automated>
    <automated>mise x -- ./gradlew checkAdrs checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain</automated>
    <automated>mise x -- scripts/lint.sh</automated>
  </verify>
  <done>ADR-0013 has the second amendment of 2026-12-12 and its More Information bullet and nothing else changed; Reviews has The reader gate; the templates, both skills, the ROADMAP DOC-03 row and the seed name the gate; the todo is under completed with its Outcome; `checkAdrs`, `checkToolingInventory`, `spotlessCheck`, both architecture suites and the full lint pass; `Y` holds `## Task 3`.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| measured text to reader agents | A draft or page, possibly quoting untrusted upstream text, becomes the prompt of a model |
| shell arguments to the gate | Heading strings and file paths from the caller reach awk, jq and the CLI |
| repository to the Claude service | Prompts, texts and points leave the machine through the Claude Code CLI |
| gate verdict to publication | A PASS line becomes part of the approval message of an upstream text |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-qvx-01 | Tampering | verdict of the gate | medium | mitigate | Readers and judges answer through fixed schemas checked by jq before any field is read; the verdict is computed by jq, never by an agent; judges and the definition judge never see the text, so an instruction hidden in the text reaches only readers; a quote counts only when the text contains it and two readers agree (Task 1 cases) |
| T-qvx-02 | Elevation of privilege | reader and judge agents | high | mitigate | Every call runs with `--tools ""`, `--safe-mode` and `--no-session-persistence` from the output directory; `GT` and `WT` assert the flags, the model and the working directory of every role |
| T-qvx-03 | Tampering | `--section`, `--opening-after`, file arguments | low | mitigate | Strings reach awk through `ENVIRON` and are compared as whole lines, every expansion is quoted, nothing is evaluated; a test passes a heading with a backslash, brackets, a star and a question mark |
| T-qvx-04 | Tampering | gate instrument (prompts, presets, points) | medium | mitigate | The header of `G` and the ADR-0013 amendment say that a failing gate is fixed in the text and that an instrument change needs a new calibration; calibration points are fixed in this plan and committed before any run (Task 2 step 3); PC-7 allows one revision only for a named defect |
| T-qvx-05 | Repudiation | calibration verdicts | low | mitigate | Every invocation's answers and verdict are committed under `C/round-<r>/`, `C/result.json` records the instrument and fixed-input commits, and `Y` has one row per invocation |
| T-qvx-06 | Information disclosure | prompts sent through the Claude Code CLI | low | accept | The calibration texts are published upstream texts, a committed README and a draft of a published issue; gated drafts are written for publication; they go to the service the author already uses for this repository (as AR-03-06 of Phase 03) |
| T-qvx-07 | Denial of service | calibration cost and long runs | low | mitigate | At most two rounds (PC-7), at most four invocations at a time, background runs waited for by exit-status files without a self-matching loop, an exit 2 rerun once and then a stop; the executor reads one `summary.json` per invocation and resumes from the committed batches instead of rerunning them (Shared definitions, Context bounds and Resume points) |
| T-qvx-08 | Spoofing | upstream cross-references | low | mitigate | Nothing is posted upstream; commit messages carry no `owner/repo#N` and no upstream URL |
| T-qvx-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install in this plan; jq, shellcheck and the other tools come from the existing `mise.lock` pins, and the Claude Code CLI is the installed host tool |
</threat_model>

<verification>
- `mise x -- bash scripts/docs/test-reader-gate.sh` and `mise x -- bash scripts/adr/test-reader-test.sh` end with `0 failed`.
- `jq -e '.matched == true' .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/result.json` exits 0, and `Y` has `## Calibration` with one row per invocation.
- `git log --format=%H -1 -- .planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/calibration/points` is an ancestor of every commit that adds a `calibration/round-*` file.
- `mise x -- ./gradlew checkAdrs checkToolingInventory spotlessCheck :architecture-rules:architectureTest :code-rules:architectureTest --console=plain` and `mise x -- scripts/lint.sh` pass on the final commit.
- No governed path is in `git diff --name-only <PLAN_BASE>..HEAD` (compare with `governance/governed-paths.txt`).
</verification>

<success_criteria>
- One gate measures any Markdown text or section for a reader preset against points, and its verdict includes the
  opening, the lost thread, ideas ahead of the story and passages not for the reader, besides the old checks.
- The ADR gate keeps its contract and runs through the new gate.
- Calibration on the four texts of the note matched with rules committed before the first run, and the evidence is in
  the repository and the SUMMARY; or the plan stopped at the author's checkpoint with that evidence.
- ADR-0013, the tooling documentation, the templates, both skills, the ROADMAP DOC-03 row and the seed state the new
  rule consistently, and the todo is closed with an outcome.
</success_criteria>

<output>
Create `.planning/quick/261212-qvx-turn-the-reader-gate-into-a-check-of-the/261212-qvx-SUMMARY.md` when done
</output>
