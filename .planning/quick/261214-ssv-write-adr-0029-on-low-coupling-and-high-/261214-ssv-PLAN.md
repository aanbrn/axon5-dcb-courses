---
phase: quick-261214-ssv
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - scripts/lint.sh
  - scripts/test-lint.sh
  - docs/tooling.md
  - .claude/CLAUDE.md
  - .claude/skills/dynamic-consistency-boundaries/README.md
  - .claude/skills/reconcile-knowledge/SKILL.md
  - .claude/skills/verify-touched-modules/SKILL.md
  - config/vale/README.md
  - docs/templates/upstream-record.md
  - .planning/PROJECT.md
  - docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md
  - docs/templates/adr.md
  - docs/templates/doc-page.md
  - .planning/todos/pending/
  - .planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md
  - .planning/todos/pending/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md
  - .planning/todos/completed/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md
  - .planning/STATE.md
autonomous: true
requirements: [DOC-03, CICD-08]

estimate:
  tokens: 84500
  raw_tokens: 169000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "`mise x -- scripts/lint.sh link-cycles` passes on the committed tree, and a link added from an owner back to one of its users (a code span naming `docs/tooling.md` appended to `docs/templates/upstream-record.md`) makes it exit 1 and print the cycle with the file and line of every link in it"
    - "`scripts/lint.sh --list` names `link-cycles` between `claude-md` and `eol`; the CI Lint job runs it through its unchanged `scripts/lint.sh --ci --skip zizmor` invocation; `scripts/test-lint.sh` proves on fixture repositories, started under `env -i` through `run_lint`, that the step finds two- and three-artifact cycles across all three link forms, treats a skill directory as one artifact, and ignores plain-text reason citations, bare file names, URLs, anchors, self links, untracked files, the links out of a file of every entry of the record class (one fixture file per entry: `docs/adr/`, `docs/upstream/`, `docs/event-model/`, the planning history and `.planning/REQUIREMENTS.md`), and the generated sections of `.claude/CLAUDE.md`, while the links out of `.planning/PROJECT.md` and `.planning/codebase/STACK.md` count (CONTEXT, Automatic checks, alternative C)"
    - "Before the text fixes, the step reports exactly one cycle on the real tree, of the thirteen artifacts listed in this plan's context, `.planning/PROJECT.md` and `.planning/codebase/STACK.md` among them; after them it reports none, and every fix drops a link that only mentions the other artifact while every link that uses what the other artifact owns stays (CONTEXT, Automatic checks: the step reads the whole tracked scope with exactly the record class of alternative C and no other include or exclude list, and this task fixes the remaining cycle, the cuts in `.planning/PROJECT.md` line 128 and `docs/tooling.md` line 416 included); `.planning/REQUIREMENTS.md` and `.planning/codebase/` are unchanged"
    - "`docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` passes `checkAdrs` and states the scope, the owner definition, the four rules, how to choose the direction of a link, what a link is, the record class as the fixed list the step holds, the check, the policy for found violations and, once, the review question in its Confirmation section; its Considered Options hold alternatives A, B and D of the record class with their measured cost next to options 2 and 3 of the first scope decision (CONTEXT: Scope of artifacts, What an owner is, Automatic checks, Found violations)"
    - "`.claude/CLAUDE.md` has one Working Rules line outside the GSD markers that points to ADR-0029, and `docs/tooling.md` (\"Which review covers what\", \"Adding a project skill\"), `docs/templates/adr.md` and `docs/templates/doc-page.md` each point to the review question of ADR-0029 in one sentence without copying it; the `claude-md` step passes"
    - "Every audited artifact (each tracked skill directory, each ADR before ADR-0029, each template and `docs/tooling.md`, enumerated from the tree) has exactly one verdict line in the Audit verdicts list of the source todo's outcome, stating the verdict and the depth of reading behind it; each violating artifact except `writing-for-readers` (whose todo exists) has exactly one new pending todo that cites ADR-0029, groups all its violations and is named by its verdict line; every new todo appears in the Pending Todos section of `.planning/STATE.md`, which equals `pending_todos_markdown` of `init.todos`"
    - "The source todo carries `## Outcome (2026-12-14)` and sits in `.planning/todos/completed/`; the plan-phase-4 todo asks the author to decide `context_window` before `/gsd-plan-phase 4`; `.planning/config.json` is unchanged; `mise x -- scripts/lint.sh` passes every step after the last commit"
  artifacts:
    - path: "scripts/lint.sh"
      provides: "The link-cycles step: link extraction in three forms, one artifact per skill, Tarjan components in POSIX awk, deterministic report"
      contains: "link-cycles"
    - path: "scripts/test-lint.sh"
      provides: "Fixture cases of the link-cycles step and the step counts raised by one"
      contains: "link-cycles"
    - path: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      provides: "The owner of low coupling and high cohesion for every repository artifact, with the review question in Confirmation"
      contains: "# ADR-0029:"
    - path: "docs/tooling.md"
      provides: "The Lint step list and the Link cycles bullet, the pointers to the review question, the tracked-files list without skill names"
      contains: "Fourteen, in this order"
    - path: ".claude/CLAUDE.md"
      provides: "The Working Rules pointer to ADR-0029"
      contains: "ADR-0029"
    - path: ".planning/todos/completed/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md"
      provides: "The closed source todo with its outcome"
      contains: "## Outcome (2026-12-14)"
  key_links:
    - from: "scripts/test-lint.sh"
      to: "scripts/lint.sh"
      via: "`run_lint \"$D\" link-cycles` under `env -i` against fixture repositories with the real awk"
    - from: ".github/workflows/ci.yml"
      to: "scripts/lint.sh"
      via: "the unchanged `scripts/lint.sh --ci --skip zizmor` step of the Lint job runs every step, link-cycles included, and the shell-tests step runs scripts/test-lint.sh on the Linux runner"
    - from: "docs/tooling.md"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "the Link cycles bullet of Lint and one pointer sentence each in \"Which review covers what\" and \"Adding a project skill\""
    - from: ".claude/CLAUDE.md"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "the Coupling and cohesion bullet of Working Rules"
    - from: "docs/templates/adr.md"
      to: "docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md"
      via: "one sentence in the template comment (and the same in docs/templates/doc-page.md)"
---

<objective>
Make low coupling and high cohesion an explicit, checked rule for every repository artifact, as the author decided on
2026-12-14 (source todo `.planning/todos/pending/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md`).

Purpose: the code already follows the principle (ADR-0026, `SliceArchitectureTest`), but skills, documents, ADRs,
templates and planning procedures had no rule, and the `writing-for-readers` case showed the cost: three reasons to
change in one skill, links in both directions, copies that drift. From now on a violation is caught when an artifact is
created, by a lint step for cycles and by one review question.

Output: the `link-cycles` step of `scripts/lint.sh` with fixture tests, green on the tree after the thirteen-artifact
cycle is broken; ADR-0029 with the owner definition, the rules and the review question; one Working Rules pointer and
four pointer sentences; one todo per violating artifact; the closed source todo; the `context_window` note in the
plan-phase-4 todo.
</objective>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/quick/261214-ssv-write-adr-0029-on-low-coupling-and-high-/261214-ssv-CONTEXT.md
@.planning/todos/pending/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md
@.claude/skills/verify-touched-modules/SKILL.md

Read on demand, each once: `.claude/skills/writing-for-readers/SKILL.md` (Task 2, in full); `docs/templates/adr.md`
and `docs/adr/0028-generated-claude-md-sections.md` (Task 2, the shape to mirror); the research
`.planning/quick/261214-ssv-write-adr-0029-on-low-coupling-and-high-/261214-ssv-RESEARCH.md` section 4 (Task 3, the
first-pass audit list) and section 5 (pitfalls); `scripts/lint.sh` lines 1-150, 224-260, 399-449, 593-603 and 727-857;
`scripts/test-lint.sh` lines 1-60, 124-300, 380-500, 886-900 and 1233-1255.

## Decisions this plan carries (CONTEXT has no D-NN identifiers; citations name its headings)

- CONTEXT, Scope of artifacts: every artifact written and maintained in the repository; auto-memory never owns a
  project rule; generated sections of `.claude/CLAUDE.md` are owned by their sources (ADR-0028); installed GSD files
  are out of scope.
- CONTEXT, What an owner is: the one artifact where a rule is written (ADR, hand-written `.claude/CLAUDE.md`, project
  skill, page in `docs/`, template, `.planning/codebase/` document or another planning source); a comment in config or
  code owns only a fact about its line or block.
- CONTEXT, Automatic checks: a lint step finds cycles in the links between skills, documents, templates and the
  hand-written `.claude/CLAUDE.md`; links out of records are reason citations and links into them are dependencies;
  the record class is the ADRs, upstream records and Event Modeling pages (option 1, author 2026-12-14) plus the
  planning history and `.planning/REQUIREMENTS.md` (alternative C, author 2026-12-14), while `.planning/PROJECT.md`,
  `.planning/ROADMAP.md`, `.planning/STATE.md` and `.planning/codebase/*.md` are ordinary artifacts; the step reads the
  whole tracked scope with exactly this record class and no other include or exclude list; ADR-0029 states the record
  class and lists alternatives A, B and D in Considered Options; this task fixes the remaining cycle so the step
  passes, the cuts in `.planning/PROJECT.md` line 128 and `docs/tooling.md` line 416 included; the step lives in `scripts/lint.sh` with a
  shell test under the `env -i` rule; the review question is written once, in ADR-0029 Confirmation, with one pointer
  sentence each in `docs/tooling.md` ("Adding a project skill", "Reviews"), `docs/templates/adr.md` and
  `docs/templates/doc-page.md`; `.planning/config.json` is not edited.
- CONTEXT, Found violations: one todo per violating artifact, grouping all its violations, fixed after the ADR merges,
  each with its own review; the writing-for-readers todo counts as the first.

## What a link is (the definition the step implements and ADR-0029 records)

1. A Markdown link target: inline `](target)` or a reference definition `[label]: target` at the start of a line.
   Strip `#anchor` and anything after whitespace; skip a target with a URL scheme and an anchor-only target; a target
   that starts with `/` resolves from the repository root, any other from the directory of the source file.
2. A code span whose whole content is a path holding at least one `/` and ending in `.md`, optionally with `#anchor`.
   It resolves from the repository root first, then from the source's directory. A bare name such as `README.md` is
   not a link: several tracked files carry that name, and on 2026-12-14 a bare `README.md` in `docs/tooling.md` that
   meant the DCB skill's README resolved to the root README and pulled the root README and `docs/quick-start.md` into
   the cycle through a link that did not exist.
3. A code span whose whole content is the name of a skill (a directory `.claude/skills/<name>/` with a tracked
   `SKILL.md`), or any occurrence of `.claude/skills/<name>` on the line.

A resolved path counts when it is a tracked Markdown file or lies under a skill directory. A skill directory is one
artifact named `.claude/skills/<name>/`; every other Markdown file is its own artifact. Self links (one skill's files
included) are dropped. Plain-text citations (ADR-0013, UP-0035, D-16, a quick-task id, a date) match no form.

The scope is the whole tracked tree with one fixed record class, which the step holds as its only path list and
ADR-0029 states word for word (CONTEXT, Automatic checks, option 1 and alternative C):

- `docs/adr/`, `docs/upstream/` and `docs/event-model/`;
- the planning history: `.planning/phases/`, `.planning/quick/`, `.planning/todos/`, `.planning/debug/`,
  `.planning/spikes/`, `.planning/seeds/`, `.planning/research/`, `.planning/notes/`, `.planning/RETROSPECTIVE.md`,
  the knowledge reconciliation log `.planning/knowledge-reconciliation.md` and every milestone audit, a file directly
  under `.planning/` whose name ends in `-MILESTONE-AUDIT.md` (GSD names them `<version>-MILESTONE-AUDIT.md`; today
  `.planning/v1-phase-02-MILESTONE-AUDIT.md`);
- `.planning/REQUIREMENTS.md`: a requirement is an approved decision like an ADR, and naming the artifact that
  fulfils it is traceability.

A directory entry matches as a path prefix, a file entry exactly. A record stays in the artifact set, so a link into
it resolves and counts as a dependency; the step extracts no link out of it, because its links are reason citations.
This is not an exclusion: no file leaves the graph. Every other tracked Markdown file is read as an ordinary
artifact, `.planning/PROJECT.md`, `.planning/ROADMAP.md`, `.planning/STATE.md` and `.planning/codebase/*.md`
included. In `.claude/CLAUDE.md` the step reads only the lines outside the generated blocks (ADR-0028: their sources
own them).

## The graph measured at planning time (HEAD 6699acdc, live observation)

With the definition and the record class above, exactly one strongly connected component exists, of thirteen
artifacts, in byte order: `.claude/CLAUDE.md`, `.claude/skills/dependency-conflict-resolver/`,
`.claude/skills/dynamic-consistency-boundaries/`, `.claude/skills/orchestrate-gsd/`,
`.claude/skills/reconcile-knowledge/`, `.claude/skills/spring-context-di-reasoning/`,
`.claude/skills/upstream-contribution/`, `.claude/skills/verify-touched-modules/`, `.planning/PROJECT.md`,
`.planning/codebase/STACK.md`, `config/vale/README.md`, `docs/templates/upstream-record.md`, `docs/tooling.md`.
`.planning/PROJECT.md` joins through a code span `docs/tooling.md` in its Key Decisions row on CLI tools (line 128),
against `docs/tooling.md` lines 415 and 963 and `.claude/CLAUDE.md` lines 454 and 526; `.planning/codebase/STACK.md`
joins through lines 58 and 168 (what the inventory lists as not yet pinned) against `docs/tooling.md` line 416. The
research counted ten because its file set left out `config/vale/README.md`, `README.md`, `docs/quick-start.md` and
all of `.planning/`; the root README and `docs/quick-start.md` drop out once bare file names stop being links. A
simulation of all 28 cut locations of Task 1 step 6 over the same graph leaves no component.

For ADR-0029 (Considered Options and More Information), measured on the same tree with the same definition:

| Record class | Component before the cuts | Cut locations | What the extra cuts touch |
|--------------|---------------------------|---------------|---------------------------|
| D: `.planning/` left out by path | 11 artifacts | 26 | none, but a path exclusion the decision forbids, and the links of `.planning/PROJECT.md` and the codebase map, owners by the owner definition, go unchecked |
| C (chosen): history and `.planning/REQUIREMENTS.md` as records | 13 artifacts | 28 | `.planning/PROJECT.md:128`, `docs/tooling.md:416` |
| B: history as records, `.planning/REQUIREMENTS.md` ordinary | 14 artifacts | 31 | also `.planning/REQUIREMENTS.md` lines 205, 213 and 214: approved requirements TOOL-01, AIDEV-02 and AIDEV-03 lose the names of the artifacts that fulfil them |
| A: all of `.planning/` ordinary | 16 artifacts | 35 | also the three `.planning/REQUIREMENTS.md` lines of B, lines 3 and 13 of the knowledge reconciliation log and `docs/tooling.md` lines 777 and 1148: a record written once is edited, and every owner that cites a planning record risks a new cycle |
| Option 3 of the first decision: links out of every record counted | 59 artifacts plus a three-record cycle among upstream records 0004, 0005 and 0020 | not measured | the research estimated about 20 sentences plus 12 forward ADR links and about 35 ADR back links, measured without the planning files |

## The rule that picks each cut

When two artifacts link to each other, keep the link that uses a rule, command, shape or fact the other artifact owns,
and drop the link that only mentions the other: an inventory entry, a list of tracked files, a routing line to a skill,
or an owner's pointer to where it is described or applied. Claude Code loads a skill by its description, so no
artifact needs a routing line to one (ADR-0028 already decided that for the generated sections). The hand-written
`.claude/CLAUDE.md` holds always-on rules that skills and documents use, so it ends up at the bottom with the records.
When the link to drop sits in a file a GSD workflow regenerates (`.planning/codebase/*.md`, written by
`/gsd-map-codebase`), a cut there would not last: drop the other side's link instead and point to the record that
owns the fact, as `docs/tooling.md` line 416 does with ADR-0028.

## Hard rules for the executor

- `scripts/lint.sh` is a governed path: change it with the Edit or Write tool only, never with a shell write. In the
  agent worktree the edit hook does not ask; the merge hook asks the author once, and the pull request needs the
  `governance-approved` label, which only the author sets. No other touched path is governed (`governance/governed-paths.txt`).
- No suppression, baseline, exclusion list, allowlist file, skipped test or relaxed gate; no `shellcheck disable`
  directive. bash 3.2 compatibility (no associative arrays, `mapfile`, `realpath`, `${var,,}`).
- Never edit inside `<!-- GSD:... -->` blocks of `.claude/CLAUDE.md`; no skill `description` changes, so no
  regeneration is needed and the `claude-md` step must stay green.
- Vendored skill text is byte for byte upstream: in `.claude/skills/dynamic-consistency-boundaries/` only the
  project-owned `README.md` changes; nothing in `.claude/skills/dependency-conflict-resolver/` or
  `.claude/skills/spring-context-di-reasoning/` changes in this plan.
- `.planning/config.json` is not touched (governed, and CONTEXT says the `context_window` note goes only into the todo).
- In `.planning/PROJECT.md` only the Outcome cell of the Key Decisions row on CLI tools (line 128) changes; the Key
  Decisions table feeds no generated block of `.claude/CLAUDE.md` (the Project block reads the title, What This Is,
  Core Value and Constraints), so no regeneration is needed. `.planning/REQUIREMENTS.md` (a record under alternative
  C) and `.planning/codebase/` (regenerated by `/gsd-map-codebase`) are not edited.
- The author alone confirms that ADR-0029 is clear; no model verdict on clarity (ADR-0013, second amendment of
  2026-12-12). Run the `verify-touched-modules` checks before each commit.
- Shipping is the orchestrator's: pull request from the checked-out branch `gsd/phase-4-coupling-cohesion-adr` with
  squash auto-merge, the `governance-approved` label and the merge prompt for `scripts/lint.sh`.

## Planner contributions (plan:pre hooks)

- API coverage checkpoint: does not fire. The detector, run over this plan, returned `detected: false` with no signal,
  so no `COVERAGE.md` is written.
- Assumption-delta checkpoint: does not fire. The scan returned `skipped` with `phase_unresolved`: a quick task has no
  ROADMAP section, and nothing turns a singular identity into a plural one.
- Schema push gate: does not fire; no ORM schema file is in scope.
- Threat model: fires; `<threat_model>` below uses ASVS level 1 and blocks on `high` (`workflow.security_asvs_level`,
  `workflow.security_block_on`).

## Deviations from the research, with reasons

- Detection uses Tarjan's algorithm in POSIX awk instead of `tsort`: BSD `tsort` reports a loop on standard error with
  exit status 0, GNU `tsort` exits 1 (research assumption A1, unverified on the runner), and neither names the edge
  that closes a loop, which the author needs to know which sentence to change.
- Bare file names are not links (the false link above).
- The research's growing include list (its Open Question 1) is superseded by the CONTEXT decision: the whole scope from
  the start, records at the bottom.
- The research left `.planning/` and GSD files out of the scope; alternative C (author) replaces that with the
  planning record class, so `.planning/PROJECT.md`, `.planning/ROADMAP.md`, `.planning/STATE.md` and the codebase map
  are checked like any document. Installed GSD files stay out because they are untracked, not by a path list.
- The research's ADR items that rest on links out of ADRs (12 forward links, ADR to `docs/tooling.md` links, the
  upstream-record cycle) are no violations under option 1 and get no todo.

## Sizing and dispatch

Raw estimate about 169,000 tokens including the executor's fixed reading (Task 1 about 83,000 with the record class,
its fixture case and the two planning cuts, Task 2 about 31,000, Task 3 about 55,000 with the five templates read in
full); calibrated with factor 0.5 (83 samples, confidence high) to about 84,500. One executor in an isolated worktree runs all three tasks in order. Reading every ADR body in full
(about 80,000 words) would not fit next to Tasks 1 and 2, so Task 3 states the depth behind each verdict instead.

## Source coverage

| Source | Item | Task | Status |
|--------|------|------|--------|
| GOAL | Write ADR-0029 on low coupling and high cohesion for every repository artifact | 2 | COVERED |
| GOAL | Add the lint cycle check | 1 | COVERED |
| GOAL | Add the review question | 2 | COVERED |
| GOAL | Fix the remaining link cycle (thirteen artifacts by the live measurement under alternative C) | 1 | COVERED |
| GOAL | Audit skills, ADRs, templates and `docs/tooling.md`; one todo per violating artifact | 3 | COVERED |
| GOAL | Close the source todo | 3 | COVERED |
| GOAL | `context_window` note in the plan-phase-4 todo | 3 | COVERED |
| GOAL | Ship via pull request on `gsd/phase-4-coupling-cohesion-adr` | orchestrator | COVERED (orchestrator) |
| REQ | DOC-03 (ADRs record every significant decision) | 2 | COVERED |
| REQ | CICD-08 (scripts linted locally and in CI) | 1 | COVERED |
| CONTEXT | Scope of artifacts (four bullets) | 2 | COVERED |
| CONTEXT | What an owner is (two bullets) | 2 | COVERED |
| CONTEXT | Lint step for cycles; reason citations are not links | 1, 2 | COVERED |
| CONTEXT | Option 1: records at the bottom; whole scope; no include or exclude list; the remaining cycle fixed | 1, 2 | COVERED |
| CONTEXT | Alternative C: planning history and `.planning/REQUIREMENTS.md` join the record class; PROJECT, ROADMAP, STATE and the codebase map are ordinary; exactly this record class and no other list; ADR-0029 states it and lists A, B and D; cuts at `.planning/PROJECT.md:128` and `docs/tooling.md:416` | 1, 2 | COVERED |
| CONTEXT | Step in `scripts/lint.sh` with a shell test under `env -i`; governed-path label at merge | 1, orchestrator | COVERED |
| CONTEXT | Review question once in ADR-0029 Confirmation; four pointer sentences, no copy | 2 | COVERED |
| CONTEXT | Working Rules line outside the generated markers | 2 | COVERED |
| CONTEXT | `.planning/config.json` not edited | 3 (gate) | COVERED |
| CONTEXT | One todo per violating artifact; writing-for-readers todo counts as the first | 3 | COVERED |
| RESEARCH | ADR shape, number, front matter, sections, no Coming from aggregates | 2 | COVERED |
| RESEARCH | What changes together when a step is added (`STEP_IDS`, header, test counts, `docs/tooling.md`) | 1 | COVERED |
| RESEARCH | Link definition (three forms, skill as one node, CLAUDE.md outside markers) | 1, 2 | COVERED (refined: bare names) |
| RESEARCH | Detection and its portability | 1 | COVERED (Tarjan in awk, see deviations) |
| RESEARCH | Review question with one owner and pointers | 2 | COVERED |
| RESEARCH | First-pass audit list | 3 | COVERED (ADR link items void under option 1) |
| RESEARCH | Pitfalls (governed path, markers, vendored text, bash 3.2, `env -i`, todos through GSD, `context_window`) | all | COVERED |
</context>

<tasks>

<task type="tracer">
  <name>Task 1: The link-cycles step end to end: the check, its fixture tests, the fix of the thirteen-artifact cycle and the Lint documentation</name>
  <files>scripts/lint.sh, scripts/test-lint.sh, docs/tooling.md, .claude/CLAUDE.md, .claude/skills/dynamic-consistency-boundaries/README.md, .claude/skills/reconcile-knowledge/SKILL.md, .claude/skills/verify-touched-modules/SKILL.md, config/vale/README.md, docs/templates/upstream-record.md, .planning/PROJECT.md</files>
  <action>
Implements CONTEXT, Automatic checks: the lint step for cycles, option 1 and alternative C (the record class at the
bottom), the whole tracked scope with exactly that record class and no other include or exclude list, the shell test
under the `env -i` rule, and the fix of the remaining cycle with the two planning cuts.

1. Read once: `scripts/lint.sh` lines 1-150 (header, `STEP_IDS`, `binary_of`), 224-260 (the subshell, `mktemp`, trap
   and regular-file filtering of `step_latin_script`, and how it writes a program to the work directory with a quoted
   heredoc), 399-449 (`claude_md_awk_program`: the exact GSD marker syntax), 593-603 and 727-857 (`run_step`, `main`,
   which changes to `ROOT`); `scripts/test-lint.sh` lines 1-60, 124-300 (helpers `commit_all`, `write_claude_md`,
   `make_repo`, `make_env`, `run_lint`, the assertions), 380-500 (all-pass, CI union, `--skip`), 886-900 (one fixture
   case) and 1233-1255 (GitHub Actions counts).

2. Wire the step in `scripts/lint.sh` with the Edit tool: `link-cycles` goes into `STEP_IDS` after `claude-md`; the
   header line "Steps, in CI order" lists it; a header paragraph in the style of the latin-script and claude-md
   paragraphs says what it reads, that it fails on a cycle and prints each one with the file and line of every link in
   it, and that ADR-0029 defines links and scope. `binary_of` needs no entry and `MISE_TOOLS` stays unchanged: the
   step uses base-system tools only.

3. Write `step_link_cycles` as a subshell with `mktemp -d "${TMPDIR:-/tmp}/link-cycles.XXXXXX"`, the EXIT, INT and TERM
   traps of the other steps and `LC_ALL=C` for every sort and awk run. It implements "What a link is" in this plan's
   context exactly:
   a. List tracked files with `git ls-files -z`; keep regular files that are not symlinks and end in `.md`. A tracked
      Markdown path that holds a newline fails the step with one line naming that it exists (a line-based list cannot
      carry it). Skill directories are those with a tracked `SKILL.md`.
   b. Hold the record class of this plan's context as one fixed list in the step, entry for entry and in the order
      ADR-0029 states it, under a comment that names ADR-0029 as its owner: the three `docs/` record directories, the
      eight planning-history directories, `.planning/RETROSPECTIVE.md`, `.planning/knowledge-reconciliation.md`, a
      file directly under `.planning/` whose name ends in `-MILESTONE-AUDIT.md`, and `.planning/REQUIREMENTS.md`
      (directories match as prefixes, files exactly). It is the step's only path list. A record stays in the artifact
      set, so links into it resolve and count; the step extracts no link out of it. Extract links from every other
      listed file, `.planning/PROJECT.md`, `.planning/ROADMAP.md`, `.planning/STATE.md` and `.planning/codebase/*.md`
      included. In `.claude/CLAUDE.md` skip each block from a line that begins with `<!-- GSD:<name>-start` to the
      line that is exactly `<!-- GSD:<name>-end -->`, as `claude_md_awk_program` delimits them (a marker inside a
      sentence is text), keeping the file's real line numbers.
   c. Extract the three forms per line, resolve them (normalise `.` and `..` segments in awk, no `realpath`), map
      targets to artifacts, drop self links and keep every location as `file:line`. Read each file with `getline` from
      inside awk from a list file, or pass paths prefixed with `./`, because awk treats an argument shaped `name=value`
      as an assignment. Put the awk programs in the work directory through a quoted heredoc so the shell does not touch
      backticks or dollar signs.
   d. Find strongly connected components with Tarjan's algorithm in POSIX awk: recursion with scalar locals passed as
      extra parameters works in BSD awk on macOS and in mawk and gawk on the ubuntu runner; use no gawk-only function
      and no regular-expression interval braces. A component of two or more artifacts is a cycle. Do not use `tsort`
      (see the deviations in this plan's context).
   e. Report in ASCII, byte for byte deterministic. Without a cycle: one line `link-cycles: <E> links between <V>
      artifacts, no cycle`, status 0. With cycles: for each, in byte order of its smallest member, the line
      `cycle of <N> artifacts:`, then one line per edge inside it, two spaces, `<from> -> <to>: ` and its locations
      separated by single spaces, edges sorted and locations sorted by file and then numerically by line; finally
      `link-cycles: <K> cycle(s); keep the link that uses what the other artifact owns and drop the one that only
      mentions it (ADR-0029)`, status 1. Never print file contents. Use only the tools that the `SYSBIN` loop of
      `scripts/test-lint.sh` links (git, awk, sed, grep, sort, tr, mktemp, cat and the rest of that list); if one more
      is truly needed, add it to that loop.

4. Extend `scripts/test-lint.sh`: add `link-cycles` to `STEPS` after `claude-md` and to the `--skip` list of every step;
   raise every step count by one (lines 410, 455 and 491: 14, 13 and 14-with-13-passed; lines 1241, 1242 and 1245:
   14); add `assert_out "all pass: link-cycles" '^ok +link-cycles'` next to the latin-script one and the same check
   inside the CI union loop; add one header sentence that the link-cycles cases run the real awk. Add a section of
   fixture cases, each with `make_env`, its files committed with `commit_all`, and `run_lint "$D" link-cycles` (only
   through `run_lint`, which starts the script under `env -i`, as the Build Rules of `.claude/CLAUDE.md` require),
   asserting the code and exact output lines:
   - two artifacts through inline Markdown links (`docs/a.md` to `b.md`, `docs/b.md` to `a.md#top`): status 1,
     `cycle of 2 artifacts:` and both edge lines with their `file:line`;
   - three artifacts across the three forms and a skill as one artifact: `docs/a.md` holds a code span with
     `docs/b.md`, `docs/b.md` a code span with the skill name `alpha`, `.claude/skills/alpha/SKILL.md` exists and
     `.claude/skills/alpha/references/r.md` links back to `docs/a.md` with a relative Markdown link: status 1, the edge
     line starts with `.claude/skills/alpha/ -> docs/a.md: .claude/skills/alpha/references/r.md:`;
   - a reference definition `[ref]: b.md` closes a cycle with `docs/b.md` linking to `a.md`: status 1;
   - nothing counts that is not a link: plain-text ADR-0001, UP-0001, D-16, 261214-ssv and 2026-12-14, a bare code
     span `README.md` while the root `README.md` links to `docs/a.md`, a URL ending in `docs/b.md`, an anchor-only
     link, a self link, a link to a missing file, links between `SKILL.md` and `references/r.md` of one skill, and an
     untracked file that would close a cycle: status 0 and `^ok +link-cycles`;
   - records are the bottom: one fixture file per entry of the record class, written in a loop (for example
     `docs/adr/0001-x.md`, `.planning/todos/pending/t.md`, `.planning/RETROSPECTIVE.md`,
     `.planning/knowledge-reconciliation.md`, `.planning/v9-MILESTONE-AUDIT.md` and `.planning/REQUIREMENTS.md`),
     each linked from `docs/a.md` by a code span and each linking back to `docs/a.md`: status 0 and
     `^ok +link-cycles`, so an entry dropped from the list fails a test;
   - ordinary planning artifacts count: `docs/a.md` holds code spans with `.planning/PROJECT.md` and
     `.planning/codebase/STACK.md`, and each of them links back to `docs/a.md`: status 1, `cycle of 3 artifacts:` and
     the four edge lines;
   - generated sections: a code span with `docs/a.md` inside a GSD block of the fixture `.claude/CLAUDE.md` while
     `docs/a.md` links to `.claude/CLAUDE.md`: status 0; the same reference on a hand-written line: status 1 and a
     location `.claude/CLAUDE.md:<line>`;
   - a tracked Markdown path with a newline: status 1 with the naming line;
   - the same failing fixture run twice gives identical output, and the output holds only printable ASCII.
   Run `mise x -- bash scripts/test-lint.sh` until it is green.

5. Before any text fix, run `mise x -- scripts/lint.sh link-cycles` on the real tree: it must exit 1 and report one
   cycle of exactly the thirteen artifacts listed in this plan's context, `.planning/PROJECT.md` and
   `.planning/codebase/STACK.md` among them. Any other result means the implementation and
   the definition disagree: fix the implementation, unless the difference is a link the planning measurement missed;
   then apply the rule that picks each cut to it and report it in the SUMMARY.

6. Break the cycle with the Edit tool by the rule that picks each cut (ADR-0029's direction rule), keeping the
   surrounding text:
   - `.claude/CLAUDE.md`, Build Rules, the shell-test bullet: end the sentence after "in the Lint job and locally" and
     remove the parenthesised Markdown link to the Shell tests description in `docs/tooling.md` (the Build Rule is the
     owner; the tooling page describes the step).
   - `.claude/CLAUDE.md`, the Working Rules intro (lines 510-511): replace the list of four skill names with "project
     skills, which Claude Code loads by their descriptions".
   - `.claude/CLAUDE.md`, the Shipping bullet (lines 513-514): end it after "squash auto-merge" and remove the clause
     that names the skill holding the steps. Leave the "Verify after every fix round" bullet as it is: it uses the
     verification skill, which links to nothing that leads back once the cut below is made.
   - `docs/tooling.md`, "Which Claude model" (lines 647-648): the sentence naming the two skills' review briefs becomes
     "No review brief in a project skill names a model, so a change of the model is made here."
   - `docs/tooling.md`, Knowledge reconciliation, "How it is delivered" (lines 749-751): keep the sentence about the
     capability source; replace the sentence that names the reconciliation skill and its path with one saying the
     contribution asks the orchestrator to run the project skill that holds the procedure, without name or path.
   - `docs/tooling.md`, line 764: end with "look for the contribution of this capability".
   - `docs/tooling.md`, Tracked Claude Code files (lines 982-996): replace the bullet of the verification skill and the
     bullet of the project skills with one bullet placed after the Kotlin backend skills bullet that names no skill:
     the project skills (keep the ADR-0014 link), each admitted by name in `.gitignore`, the whole directory of one and
     only the `SKILL.md` of every other, a narrow exception until the repository-local plugin exists; keep the ordinal
     words consecutive; in the paragraph after the list replace the sentence listing five skills with "Every project
     skill moves there then."; in "Adding a project skill" remove "the list above" from the places that change
     together, since that list no longer names a skill.
   - `docs/tooling.md`, Upstream pull request review (lines 1014-1015): delete the sentence that names the upstream
     skill and its path.
   - `.claude/skills/reconcile-knowledge/SKILL.md`, route c (lines 72-73): "A long or rare procedure goes to the
     project skill that owns its topic, or to a new skill." Step 8 item 3, which uses the verification skill, stays.
   - `.claude/skills/verify-touched-modules/SKILL.md`, lines 71-73: drop the third example so the parenthesis reads
     "for example `checkAdrs` for `docs/adr/` and `checkGsdConfigPolicy` for `.planning/config.json`".
   - `.claude/skills/dynamic-consistency-boundaries/README.md`: lines 14-15 become "Approval: by the repository author
     on 2026-11-25 (ADR-0014, Vendored skill)"; delete the sentence of lines 19-20 saying that a marketplace plugin
     replaces the directory (the Vendored skills section of `docs/tooling.md` owns that rule); lines 60-61 end after
     "No Renovate manager tracks this skill."
   - `config/vale/README.md`: lines 68-70 end "then run both gates over every tracked file with
     `mise x -- scripts/lint.sh typos vale`."; lines 72-73 end after "No Renovate manager tracks the style."
   - `docs/templates/upstream-record.md`, lines 127-128: "checked against the pin in `mise.upstream.toml` (ADR-0013,
     amendment of 2026-12-08);" (the CodeRabbit pin lives there, `[tools."http:coderabbit"]`).
   - `.planning/PROJECT.md`, Key Decisions, the Outcome cell of the row on CLI tools pinned via mise (line 128):
     replace the code span naming `docs/tooling.md` with "the tooling inventory", so the cell reads "... for four
     platforms, the tooling inventory kept in sync by `checkToolingInventory`; `doctor` check pending". The row only
     mentions where the inventory lives; `docs/tooling.md` uses what `.planning/PROJECT.md` owns (line 415, the
     source of the generated Project block; line 963, no authentication in v1), and those links stay.
   - `docs/tooling.md`, Generated CLAUDE.md sections, the source list (lines 416-417): the item for Technology Stack,
     Conventions and Architecture names its sources without a path to one of them, as "`STACK.md`, `CONVENTIONS.md`
     and `ARCHITECTURE.md` of the codebase map in `.planning/codebase/`, which
     [ADR-0028](adr/0028-generated-claude-md-sections.md) names as their source". The cut sits on this side because
     `.planning/codebase/STACK.md` lines 58 and 168 use a fact `docs/tooling.md` owns (what the inventory lists as
     not yet pinned) and `/gsd-map-codebase` regenerates that file, so a cut there would not last; ADR-0028 is a
     record and owns the mapping from block to source. Bare names hold no `/` and `.planning/codebase/` does not end
     in `.md`, so neither forms a link; the `_Project_` item on line 415 stays as it is.
   Then `mise x -- scripts/lint.sh link-cycles` must exit 0.

7. Document the step in the Lint section of `docs/tooling.md`: "Thirteen, in this order" becomes "Fourteen, in this
   order"; insert `link-cycles` (cycles in the links between the Markdown artifacts, see **Link cycles** below) after
   the claude-md entry; the sentence "Each step but `latin-script` and `claude-md`" names `link-cycles` too; add a
   bullet **Link cycles.** after **Generated CLAUDE.md sections** that says in a few sentences what the step reads,
   that it implements the link definition and scope of [ADR-0029](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md)
   without restating them, what a failure prints, and how to resolve one (keep the link that uses, drop the one that
   only mentions). The ADR file arrives in Task 2; the step ignores a link to a missing file. Run
   `git grep -n 'claude-md' -- '*.md' ':!.planning'` and update any other list that enumerates the lint steps.

8. Commit the task. Then prove the step on the committed tree: append a line holding a code span with
   `docs/tooling.md` to `docs/templates/upstream-record.md`, run `mise x -- scripts/lint.sh link-cycles` (exit 1, a
   cycle whose edge lines include `docs/templates/upstream-record.md:<line>`), restore the file with
   `git checkout -- docs/templates/upstream-record.md` and run again (exit 0). Put both outputs in the SUMMARY with
   the pre-fix report of step 5 and the list of cuts.
  </action>
  <verify>
    <automated>mise x -- bash scripts/test-lint.sh && mise x -- scripts/lint.sh shellcheck typos vale latin-script claude-md link-cycles && test "$(scripts/lint.sh --list | grep -c '^link-cycles$')" = 1 && test "$(grep -c 'Fourteen, in this order' docs/tooling.md)" = 1 && test "$(grep -v '^[[:space:]]*#' scripts/lint.sh | grep -c 'planning/REQUIREMENTS')" -ge 1 && git diff --quiet 6699acdc -- .planning/REQUIREMENTS.md .planning/codebase/ && mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain</automated>
    <!-- Baselines at HEAD 6699acdc: `scripts/lint.sh --list | grep -c '^link-cycles$'` [HEAD=0 EXPECT==1]; `grep -c 'Fourteen, in this order' docs/tooling.md` [HEAD=0 EXPECT==1]; `grep -v '^[[:space:]]*#' scripts/lint.sh | grep -c 'planning/REQUIREMENTS'` [HEAD=0 EXPECT>=1] (the record class entry in the step's code, comments filtered out); exit status of `git diff --quiet 6699acdc -- .planning/REQUIREMENTS.md .planning/codebase/` [HEAD=0 EXPECT==0 GUARD MUTATION: any edit of `.planning/REQUIREMENTS.md` line 205 or of `.planning/codebase/STACK.md` line 58 turns it to 1] (a preservation gate like the config.json gate of Task 3: the record and the regenerated codebase map are not edited); exit status of `scripts/lint.sh link-cycles` [HEAD=error:2 EXPECT==0] (at HEAD the step is unknown, a usage error). -->
  </verify>
  <done>`scripts/test-lint.sh` is green with the new fixture cases and the raised counts; the step reported the
  thirteen-artifact cycle before the cuts and passes after them, with the record class of ADR-0029 as its only path
  list and `.planning/REQUIREMENTS.md` and `.planning/codebase/` unchanged; the mutation run failed with the file and line and the
  restored tree passed; `docs/tooling.md` lists fourteen steps and describes Link cycles; shellcheck, typos, vale,
  latin-script and claude-md pass; `checkToolingInventory` and `spotlessCheck` pass.</done>
</task>

<task type="auto">
  <name>Task 2: ADR-0029, the Working Rules pointer and the four pointers to its review question</name>
  <files>docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md, .claude/CLAUDE.md, docs/tooling.md, docs/templates/adr.md, docs/templates/doc-page.md</files>
  <action>
Implements CONTEXT, Task Boundary (the ADR and the Working Rules line), Scope of artifacts, What an owner is,
Automatic checks (the review question written once, the pointers) and Found violations (the policy).

1. Read `.claude/skills/writing-for-readers/SKILL.md` in full and follow it for the ADR text: a story from what the
   reader knows to what is new, general to specific. Read `docs/templates/adr.md` and
   `docs/adr/0028-generated-claude-md-sections.md` as the shape to mirror (Context and Problem Statement, Decision
   Drivers, Considered Options, Decision Outcome with Consequences and Confirmation, Pros and Cons of the Options, More
   Information). Leave out "Coming from aggregates" and "In this project": an aggregate design decides this the same
   way, as for most tooling decisions.

2. Write `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md` with front matter `status: "accepted"`,
   `date: "2026-12-14"`, `decision-makers: ["repository author (quick task 261214-ssv, 2026-12-14)"]` and the title
   `# ADR-0029: Low coupling and high cohesion for every repository artifact`. It must hold:
   - Context and Problem Statement: the code follows the principle (ADR-0026, `SliceArchitectureTest`); the other
     artifacts had no rule; the `writing-for-readers` case of 2026-12-14 (three reasons to change, links in both
     directions with `upstream-contribution`, `docs/tooling.md`, ADR-0013 and two templates, copies that drifted;
     quick batch 261214-nzq removed its navigation links); the thirteen-artifact cycle measured that day; the
     question how every artifact keeps one purpose and one-way dependencies, caught when it is created.
   - Decision Drivers: catch a violation at creation, not by a clean-up; change a rule in one place; a check where the
     form of the text decides reliably, a review question where judgment is needed; models give findings only, never a
     verdict on clarity (ADR-0013, second amendment of 2026-12-12); no baseline, exclusion or relaxed gate; installed
     GSD files cannot be edited.
   - Considered Options, seven, from the least checked to the chosen one and its variants, each with its measured
     cost from the table in this plan's context: a review question only; a cycle check whose scope starts with skills
     and templates and widens with each audit todo (option 2 of the scope decision after research); a cycle check
     over every link with the links out of records counted (option 3 of that decision: 59 artifacts in one
     component); a cycle check over the whole tracked scope with records at the bottom, the record class being the
     ADRs, upstream records, Event Modeling pages, the planning history and `.planning/REQUIREMENTS.md` (chosen by
     the author on 2026-12-14: option 1 with alternative C, 13 artifacts, 28 cut locations); the same with all of
     `.planning/` read as ordinary artifacts (alternative A: 16 artifacts, 35 cut locations, among them edits of the
     knowledge reconciliation log, a record written once, and of approved requirements); the same with the planning
     history as records but `.planning/REQUIREMENTS.md` ordinary (alternative B: 14 artifacts, 31 cut locations,
     three of which strip TOOL-01, AIDEV-02 and AIDEV-03 of the artifacts that fulfil them); the same with `.planning/`
     left out by path (alternative D: 11 artifacts, 26 cut locations, but a path exclusion, and the links of
     `.planning/PROJECT.md` and the codebase map, owners by the owner definition, go unchecked).
   - Decision Outcome: the chosen option and why; the scope (CONTEXT, Scope of artifacts, all four bullets); what an
     owner is (CONTEXT, What an owner is, both bullets); the four rules: one purpose and one reason to change per
     artifact, stated in one sentence (a skill's description, an ADR's title, a document's purpose); one owner per
     rule, written once and never copied, other artifacts depend on the owner; dependencies point one way, from the
     artifact that uses a rule to its owner, never back, with no cycle; reason citations (a record ID, a decision ID, a
     date, and every link out of a record) justify a rule and are not dependencies, so records are the bottom of the
     graph and links into them are dependencies; the record class, stated as the fixed list the step holds, entry for
     entry as in this plan's "What a link is" (the three `docs/` record directories, the planning history with its
     eight directories, `.planning/RETROSPECTIVE.md`, the knowledge reconciliation log and the milestone audits, and
     `.planning/REQUIREMENTS.md` because a requirement is an approved decision like an ADR and naming the artifact
     that fulfils it is traceability), and that `.planning/PROJECT.md`, `.planning/ROADMAP.md`, `.planning/STATE.md`
     and `.planning/codebase/*.md` are ordinary artifacts; a change of the record class amends this ADR and the step
     together; how to choose the direction (this plan's "The rule that picks each cut", including that when both
     links are uses a rule sits in the wrong artifact and moves to its owner, and that a link in a file a GSD
     workflow regenerates is cut on the other side); what a link is (this plan's definition, with the reason for the
     bare-name form); the check (the `link-cycles` step of `scripts/lint.sh`, the whole tracked scope from the start
     with exactly the record class and no other include or exclude list and no baseline, each cycle printed with
     file and line; installed GSD files are untracked and never read); found violations (one todo per violating artifact, grouping all its violations, fixed after this ADR merges,
     each with its own review; the writing-for-readers todo is the first).
   - Consequences: good, a rule changes in one place, a cycle fails CI when it is written, the owner definition gives
     the routing of learnings its targets; bad, links that only mention go away, so a reader sometimes finds a related
     artifact through its directory or description; the check is lexical, so a dependency written in plain text
     escapes it and the review question covers that; existing violations remain until their todos close.
   - Confirmation: the `link-cycles` step in the CI Lint job and in `mise x -- scripts/lint.sh`; and the review
     question, written only here, as three yes-or-no questions: Can the artifact's purpose be stated in one sentence,
     with one reason to change? Is every rule it states written only here, copied from no owner and copied by no other
     artifact? Does every link point to the owner of something the artifact uses, with none pointing back to a user or
     only mentioning another artifact? Name the reviews that ask it: the author's review of a new or changed project
     skill, the review of a new ADR, documentation page or template, and the fresh-agent and Codex reviews of a decision
     document. A "no" is a finding, never a verdict on clarity.
   - Pros and Cons of the Options: one short level-3 subsection per option.
   - More Information: the measurement of 2026-12-14 on HEAD 6699acdc (the table in this plan's context: the
     chosen record class gives the thirteen artifacts, alternatives D, B and A give 11, 14 and 16, links out of
     records counted give 59 plus a three-record cycle; the bare `README.md` false link); the cuts by kind (the
     hand-written CLAUDE.md names no skill to route to and no description of its own rule; `docs/tooling.md` names no
     project skill; the owners of a pin or a procedure no longer point back to the page that lists them; the
     reconciliation skill's route lists no skills; the verification skill's example names no document;
     `.planning/PROJECT.md` no longer names the page that holds the tooling inventory; `docs/tooling.md` names the
     codebase-map sources of the generated sections through ADR-0028, because `/gsd-map-codebase` regenerates
     `.planning/codebase/STACK.md`); the audit todos that quick task 261214-ssv filed, without titles (Task 3 does
     not edit the ADR); the pending todos that build on it (routing the learnings of phases 1-3, the agent skills
     survey's architecture track), named in plain text.
   Links out of an ADR are reason citations, so link where it helps the reader, as ADR-0028 does.

3. In `.claude/CLAUDE.md`, append one bullet at the end of the Working Rules list, outside every GSD marker block, with
   the Edit tool and at most two lines at 120 columns: **Coupling and cohesion.** followed by a pointer to
   [ADR-0029](../docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md) as the owner of low coupling and
   high cohesion for every repository artifact. It restates none of the rules.

4. Add one pointer sentence each, never a copy of the question: in `docs/tooling.md`, "Which review covers what", a
   last bullet saying that every review of a new or changed skill, document, ADR or template also answers the review
   question in the Confirmation section of
   [ADR-0029](adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md); in `docs/tooling.md`, the paragraph
   "Adding a project skill", one sentence that the review question of ADR-0029 is answered for the new skill before it
   is committed; in the comment of `docs/templates/adr.md` and of `docs/templates/doc-page.md`, one sentence each that
   the review question of ADR-0029 (section Confirmation) is answered for the new record or page before its review.

5. Run `mise x -- ./gradlew spotlessApply --console=plain`, then the checks below. Fix every Vale error in the ADR in
   the text (British spelling, no first person); add no vocabulary entry for a word that is simply misspelt.
  </action>
  <verify>
    <automated>test -f docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md && mise x -- ./gradlew checkAdrs checkToolingInventory spotlessCheck --console=plain && mise x -- scripts/lint.sh typos vale latin-script claude-md link-cycles && test "$(grep -c 'ADR-0029' .claude/CLAUDE.md)" -ge 1 && test "$(grep -c 'ADR-0029' docs/tooling.md)" -ge 3 && test "$(grep -c 'ADR-0029' docs/templates/adr.md)" -ge 1 && test "$(grep -c 'ADR-0029' docs/templates/doc-page.md)" -ge 1 && test "$(grep -c '^### Confirmation' docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md)" = 1 && test "$(grep -c 'planning/REQUIREMENTS' docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md)" -ge 1 && test "$(grep -c 'planning/knowledge-reconciliation' docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md)" -ge 1</automated>
    <!-- Baselines at HEAD 6699acdc: the ADR file [HEAD=absent EXPECT==present]; `grep -c 'planning/REQUIREMENTS'` and `grep -c 'planning/knowledge-reconciliation'` in the ADR [HEAD=absent EXPECT>=1] (the record class stated in the ADR); `grep -c 'ADR-0029'` in .claude/CLAUDE.md [HEAD=0 EXPECT>=1], docs/tooling.md [HEAD=0 EXPECT>=3] (the Task 1 Link cycles bullet and the two pointers), docs/templates/adr.md [HEAD=0 EXPECT>=1], docs/templates/doc-page.md [HEAD=0 EXPECT>=1]. -->
    <human-check>At the pull request, the author reads ADR-0029 and alone confirms that it is clear; no model gives a verdict on its clarity (ADR-0013, second amendment of 2026-12-12).</human-check>
  </verify>
  <done>ADR-0029 passes `checkAdrs`, Vale, typos and latin-script and holds every point of step 2, the review question
  only in its Confirmation; the Working Rules bullet sits outside the markers and the `claude-md` step passes; the four
  pointer sentences exist and copy none of the question; `link-cycles` still passes.</done>
</task>

<task type="auto">
  <name>Task 3: Audit the skills, ADRs, templates and docs/tooling.md, file one todo per violating artifact, close the source todo and note context_window</name>
  <files>.planning/todos/pending/, .planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md, .planning/todos/pending/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md, .planning/todos/completed/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md, .planning/STATE.md</files>
  <action>
Implements CONTEXT, Found violations, the closing of the todo and the `context_window` note of the Task Boundary.

1. Audit against ADR-0029 as written in Task 2: rule 1 (one purpose), rule 2 (one owner, no copy) and rule 3 (one-way
   links). Under rule 4, links out of every member of the record class of ADR-0029 (ADRs among them) are reason
   citations, so the research's ADR link items get no todo. Rules 1 and 2 are properties of the body text, so the depth of reading
   decides how much a verdict can claim, and every verdict states it (step 3). Read the five templates in full (about
   3,500 words together). For the skills, `docs/tooling.md` and the ADRs (about 80,000 words, more than one context can
   hold next to Tasks 1 and 2), read the headings with one `grep -n '^#'` pass, the lines cited in research section 4
   and every section a heading or cited line points to, and read a whole file wherever a violation is suspected; record
   the line ranges actually read. A verdict without a violation at partial depth says "no violation found" with that
   depth, never a bare "clean". Judge with
   these points: a template owns its own shape, so restating what its validator enforces is no copy, and a check's
   comment that describes what it enforces owns a fact about its block; a vendored skill body is upstream text, so only
   its project note or project-owned README can violate; an ADR whose amendments refine one decision has one purpose,
   an ADR that records independent decisions changing for different reasons does not. Audit every artifact:
   - skills: `writing-for-readers` (todo exists, counts as the first, no new todo); `upstream-contribution` (rule 2:
     lines 38-48 restate the review brief owned by ADR-0013, amendment of 2026-12-12, which `docs/tooling.md` Reviews
     also restates; judge rule 1 over its six sections); `orchestrate-gsd` (judge rule 1 over its ten sections and rule
     2 for the label and auto-merge rules near lines 120-150 against `.claude/CLAUDE.md`, Agent Git Workflow, and
     ADR-0015); `reconcile-knowledge` (line 11 points to `docs/tooling.md`, which restates its procedure; route b
     restates the frequency rule that `docs/tooling.md` lines 773-774 repeat); `verify-touched-modules` (likely clean);
     `dependency-conflict-resolver` (rule 2: its project note restates the version authority of `.claude/CLAUDE.md`,
     Decision Precedence, and the Key Decisions of `.planning/PROJECT.md`); `spring-context-di-reasoning` (rule 2: its
     note restates the `proxyBeanMethods = false` rule and the no-suppression rule); `dynamic-consistency-boundaries`
     (README after Task 1, likely clean); `spike-findings-axon5-dcb-courses` (rule 2: whether its `references/` state
     as rules decisions that ADR-0006, 0007, 0008, 0020 and 0024 own; GSD's spike wrap-up generated it and may
     regenerate it, which the todo says);
   - ADRs 0001 to 0028 by title and headings, deeper for ADR-0004, 0010, 0013 (headings at lines 42, 69 and 81: records
     and markers, the dependency-update advisory, publication), 0014 (tracked files, third-party, vendored and project
     skills, MCP servers) and 0018;
   - templates, each read in full: `adr.md`, `doc-page.md`, `event-model-slice.md` (likely clean by the template point above),
     `upstream-issue.md` (rule 2: lines 8-12 restate the review brief and ADR-0013 rules) and `upstream-record.md`
     (rule 2: amendments of ADR-0013 restated, for example lines 124-132);
   - `docs/tooling.md` (rule 1: Tools, Qodana, Lint, Prose and spelling, Docker, doctor, MCP servers, GSD updates,
     Reviews, Knowledge reconciliation, Claude Code skills, Tracked Claude Code files, Upstream pull request review,
     Upstream test suites; rule 2: "The procedure in brief" restates the reconciliation skill, the Shell tests bullet
     restates the Build Rule of `.claude/CLAUDE.md`, and Reviews restates the review brief of ADR-0013).

2. File one todo per violating artifact with the add-todo conventions: check duplicates with
   `grep -l -i "<key words>" .planning/todos/pending/*.md`; take `date` and `timestamp` from `gsd_run query init.todos`
   (unwrap an `@file:` reply); `slug=$(gsd_run query generate-slug "<title>" --raw)`; write
   `.planning/todos/pending/<date>-<slug>.md` with the Write tool. Front matter: `created` (the timestamp), `title`
   ("Make <artifact> follow ADR-0029", the artifact named as people say it, for example "Make docs/tooling.md follow
   ADR-0029"), `area` (`tooling` for a skill, `docs` for an ADR, a template or `docs/tooling.md`), `severity: minor`
   (this plan answers the add-todo confirmation step; the author may change it at the review), `files` (the artifact
   path and `docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md`). Body: `## Problem` with one bullet
   per violation, naming the rule, the evidence as `file:line` and the owner it copies or the user it points back to;
   `## Solution` with the fix by ADR-0029 (move the rule to its owner and point to it, split by purpose, or drop the
   mention), done after ADR-0029 merges, with its own review that answers ADR-0029's review question.

3. Close the source todo: append `## Outcome (2026-12-14)` to
   `.planning/todos/pending/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md` with bullets for ADR-0029,
   the Working Rules line, the `link-cycles` step and its tests, the record class of alternative C, the
   thirteen-artifact cycle and how it was broken (the two planning cuts included), the
   review question and its four pointers, the `context_window` note, and that the todo "Route the learnings of phases
   1-3 to their owners" can now use the owner definition. Name this quick task by its id in plain text, never by a
   path to its plan or summary. End the outcome with a `### Audit verdicts` list holding exactly one bullet per
   audited artifact, whose first line reads ``- `<artifact>`: <verdict>; read <depth>``: `<artifact>` is the skill
   directory with its trailing slash (`.claude/skills/<name>/`), the ADR path, the template path or `docs/tooling.md`;
   `<verdict>` is ``todo `<file name>` `` for a todo filed in step 2, ``existing todo `<file name>` `` for
   `writing-for-readers`, or `no violation found`; `<depth>` is `in full` or `headings and lines <ranges>`, the ranges
   actually read. The todo is named by its bare file name, which holds no `/`. Indented continuation lines give the
   rule and the evidence as `file:line`, or the reason why nothing violates. Then run `gsd_run query todo complete 2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md`
   and confirm that the file sits in `.planning/todos/completed/`.

4. In `.planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md`, add `.planning/config.json`
   to `files` and a first Solution bullet: before `/gsd-plan-phase 4`, the author decides `context_window` in
   `.planning/config.json`, because `plan-phase.md` loads the CONTEXT, SUMMARY and LEARNINGS files of the three most
   recent earlier phases only when the value is at least 500000, and the key is unset (default 200000); the agent
   proposes a value with its trade-off at that point. Do not edit `.planning/config.json`.

5. Refresh the Pending Todos section of `.planning/STATE.md` once, after every todo change: re-run
   `gsd_run query init.todos`; when `pending_read_ok` is true and `pending_todos_markdown` is a string, replace the whole
   body of `### Pending Todos` with that value verbatim (Edit tool), otherwise leave the section as it is and report it.

6. Commit the task. Then run `mise x -- scripts/lint.sh` over the committed tree; every step must pass (a local
   fallback, such as zizmor offline or compose without docker, is reported in the SUMMARY, not hidden). The SUMMARY
   points to the Audit verdicts list of the completed source todo and gives the number of todos filed, of verdicts
   read in full and of verdicts at partial depth; it does not repeat the list.
  </action>
  <verify>
    <automated>c=.planning/todos/completed/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md && test ! -e .planning/todos/pending/2026-12-14-follow-low-coupling-and-high-cohesion-explicitly.md && test "$(grep -c '^## Outcome (2026-12-14)' "$c")" = 1 && test "$(grep -c '^### Audit verdicts' "$c")" = 1 && test "$(grep -c 'context_window' .planning/todos/pending/2026-12-10-plan-phase-4-and-review-its-plans-with-codex.md)" -ge 1 && git diff --quiet 6699acdc -- .planning/config.json && files=$(git ls-files -- '.claude/skills/*/SKILL.md' 'docs/adr/00*.md' 'docs/templates/*.md') && arts=$(printf '%s\n' "$files" | sed 's|SKILL\.md$||' | grep -v '/0029-') && test -n "$arts" && for a in $(printf '%s\n' "$arts") docs/tooling.md; do test "$(grep -cF -- "- \`$a\`: " "$c")" = 1 && grep -F -- "- \`$a\`: " "$c" | grep -qE '; read (in full|headings and lines [0-9])' || { echo "verdict line of $a"; exit 1; }; done && added=$(git diff --name-only --diff-filter=A 6699acdc -- .planning/todos/pending/) && for f in $(printf '%s\n' "$added"); do b=$(basename "$f"); grep -q 'ADR-0029' "$f" && grep -qF -- "todo \`$b\`" "$c" && grep -qF -- "$b" .planning/STATE.md || { echo "new todo $f"; exit 1; }; done && for t in $(grep -oE 'todo `[^`]+`' "$c" | sed 's/^todo `//; s/`$//'); do test -f ".planning/todos/pending/$t" || { echo "missing todo $t"; exit 1; }; done && out=$(gsd_run query init.todos) && case $out in @file:*) out=$(cat "${out#@file:}");; esac && diff <(awk '/^### Pending Todos/{f=1;next}/^### /{f=0}f' .planning/STATE.md | sed '/^$/d') <(printf '%s' "$out" | jq -r .pending_todos_markdown | sed '/^$/d') && mise x -- scripts/lint.sh</automated>
    <!-- Baselines at HEAD 6699acdc: the completed source todo [HEAD=absent EXPECT==present] and the pending one [HEAD=present EXPECT==absent]; `grep -c '^### Audit verdicts'` in the completed todo [HEAD=absent EXPECT==1]; `grep -c 'context_window'` in the plan-phase-4 todo [HEAD=0 EXPECT>=1]; verdict lines per audited artifact, enumerated from the tree (9 skill directories, 28 ADRs, 5 templates and docs/tooling.md at HEAD), each line counted with `grep -cF` [HEAD=0 EXPECT==1], each with a depth; the git listings are captured before any pipeline so a failing git fails the gate, and an empty listing fails it too. New pending todos have no predicted count: each one must cite ADR-0029, be named by a verdict line and appear in STATE.md, and every todo a verdict names must exist in pending/; at HEAD there are no new todos and no verdicts. The STATE.md block equals init.todos at HEAD too, so the equality gate is meaningful only together with the per-todo STATE.md check. The verdict loop was dry-run under zsh and bash against a generated outcome over the HEAD tree: it passes with 43 complete lines and fails on the first line without a depth. -->
  </verify>
  <done>Every audited artifact has exactly one verdict line, with the depth of reading behind it, in the Audit verdicts
  list of the completed source todo; each violating artifact but `writing-for-readers` has one pending todo citing
  ADR-0029 with all its violations, named by its verdict line; the source todo is completed with its outcome; the plan-phase-4
  todo carries the `context_window` step; `.planning/config.json` is unchanged; STATE.md's Pending Todos equals
  `init.todos`; the full `mise x -- scripts/lint.sh` passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| tracked file names and text to the link-cycles step | the step parses paths and Markdown that any contributor can commit |
| branch to `main` through the required Lint job | an edit of the governed `scripts/lint.sh` can weaken a required gate |
| check result to the author's confidence | a false green would let cycles back in unnoticed |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-ssv-01 | Tampering | path and text parsing in `step_link_cycles` | low | mitigate | `git ls-files -z`, regular non-symlink files only, a Markdown path with a newline fails the step, awk reads files by `getline` (or `./`-prefixed paths) so no `name=value` path becomes an assignment, every shell path quoted |
| T-ssv-02 | Elevation of Privilege | `scripts/lint.sh` (governed) | medium | mitigate | edited with the file tools only; the merge hook asks the author; the pull request needs the author's `governance-approved` label; the CI Lint job runs the new step under `--ci` |
| T-ssv-03 | Repudiation | false green from awk differences between BSD awk and mawk or gawk | medium | mitigate | POSIX awk only; the fixture cycle cases in `scripts/test-lint.sh` run locally with BSD awk and in CI's shell-tests step on the ubuntu runner, so a portability break fails a required job; the pre-fix run must report the known thirteen-artifact cycle |
| T-ssv-04 | Information Disclosure | step output in CI logs | low | mitigate | the report prints paths and line numbers only, never file contents |
| T-ssv-05 | Tampering | rewording a real dependency into plain text to pass the check | low | mitigate | ADR-0029's review question covers dependencies the lexical check cannot see; every cut of Task 1 is listed in the SUMMARY with the rule that picked it |
| T-ssv-06 | Tampering | `.planning/config.json` (governed) | low | mitigate | not edited; Task 3 gate `git diff --quiet 6699acdc -- .planning/config.json` |
| T-ssv-07 | Tampering | the record class list in `step_link_cycles` | medium | mitigate | widening the list would turn a real dependency into a citation and hide a cycle; the list is fixed in the step, stated entry for entry in ADR-0029 (a change amends the ADR), covered by one fixture file per entry in `scripts/test-lint.sh`, and lives in the governed `scripts/lint.sh`, so a change needs the author's `governance-approved` label |
| T-ssv-SC | Tampering | npm/pip/cargo installs | high | accept | no package-manager install in this plan; the step uses only base-system tools already linked by `scripts/test-lint.sh` |
</threat_model>

<verification>
- `mise x -- bash scripts/test-lint.sh` green; `mise x -- scripts/lint.sh` green on the final commit, the new step
  included (local fallbacks reported).
- The pre-fix report named exactly the thirteen artifacts; the mutation run failed with `file:line`; the restored tree
  passed; `.planning/REQUIREMENTS.md` and `.planning/codebase/` are unchanged.
- `mise x -- ./gradlew checkAdrs checkToolingInventory spotlessCheck --console=plain` green.
- ADR-0029 holds the review question once, in Confirmation; the four pointers copy none of it.
- STATE.md's Pending Todos equals `init.todos`; the source todo is in `completed/` with one verdict line and its
  reading depth per audited artifact; `.planning/config.json` unchanged.
- For the orchestrator: the pull request touches the governed `scripts/lint.sh`, so it needs the author's
  `governance-approved` label and the merge prompt; the author confirms ADR-0029's clarity.
</verification>

<success_criteria>
- A cycle in the links between skills, documents, templates, the ordinary planning sources and the hand-written
  `.claude/CLAUDE.md` fails the required Lint job, records sit at the bottom by the fixed record class of ADR-0029,
  and the tree has none.
- ADR-0029 is the one owner of low coupling and high cohesion for every repository artifact, with the owner definition
  and the review question; CLAUDE.md, `docs/tooling.md` and two templates point to it.
- Every existing violation found by the audit has its own todo, and the source todo is closed with its outcome.
</success_criteria>

<output>
Create `.planning/quick/261214-ssv-write-adr-0029-on-low-coupling-and-high-/261214-ssv-SUMMARY.md` when done
</output>
