---
phase: quick-261223-lxf
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/upstream/0029-gsd-claude-md-special-output-target.md
  - .planning/todos/pending/2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md
  - .planning/todos/completed/2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md
  - docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - docs/upstream/0037-axoniq-testcontainer-compile-scope.md
  - docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
  - .planning/todos/pending/2026-12-16-send-the-gsd-fix-pr-for-7107-map-codebase-claude-md-refresh.md
autonomous: true
requirements: [UPS-01, UPS-03]

estimate:
  tokens: 90000
  raw_tokens: 180000
  tasks: 3
  confidence: high

must_haves:
  truths:
    - "UP-0029 ends with a dated section on open-gsd/gsd-core#7353: trek-e opened it for #7129 at 05:42:15Z on 2026-12-23, from fix/7129-generate-to-special-target into next, with its live size and every file of its live file list; our own pull request for #7129 is not needed; the record stays reported and waits for #7353 to merge and for a GSD release that contains it, then runs How to verify removal on macOS and on Linux; a state line gives the live state"
    - "The 7129 todo is in .planning/todos/completed/ with completed and status fields from the gsd-tools todo verb and an Outcome that names #7353, UP-0029, unit UG4 and quick task 261223-lxf; no line of the original todo is lost; the work plan marks UG4 done by the maintainer on 2026-12-23 with a link to #7353"
    - "UP-0022 ends with a dated section on review 6474752633 of #7127 (CHANGES_REQUESTED at 07:02:41Z on 2026-12-23 on ecadeeb6a, without a re-request from this side; every finding must be resolved before approval; conflict resolved; label needs-review: merge-conflict removed and area: core added at 07:02:54Z as the comment of 2026-12-13 asked; root cause confirmed, no code defect; Minor 1-4 and Nit 1-2; the symbolic link question), says that the next step of the entry of 2026-12-16 and 2026-12-17 is superseded, and gives a state line with the live state, mergeable value, merge state, labels and requested reviewers, then the next step; every one of these facts is re-read by the gate"
    - "In the work plan, UG1 is the quick unit that answers the review of 2026-12-23 on #7127 (the six findings on fix/7037-link-imports-from-output-dir, the body, the symbolic link question, upstream-contribution, writing-for-readers, independent-reviews and the author's approval before any push or reply, the review re-request last); UG6 and its Waits row follow the answer of UG1; the Summary says 61 quick tasks and 8 other runs and the UG stage row says 7.3M"
    - "UP-0037 ends with a dated section on the triage of AxonIQ/axoniq-framework#889 by smcvb (type Enhancement and label Priority 2: Should at 08:54:26Z, milestone Release 5.6.0 due 2027-04-15 at 08:54:29Z, comment 7986266076 at 08:55:03Z that asks nothing and is the newest comment, so ADR-0030 needs no answer); it stays reported with workaround false, updated is the edit date, a state line gives the live state, type, labels, milestone and due date; the G7a row of Waits records the triage and waits for a release with the fix"
    - "UP-0027 ends with a dated section saying the pull request for #7107 now follows the one for #7119 (UP-0028), superseding its earlier next step; the 7107 todo has the section Condition changed (2026-12-23) pointing to UG5 after UG3; UG5 of the work plan depends on UG3 published"
    - "gsd-tools query init.todos on the committed tree prints a pending_todos_markdown without the 7129 todo and with the 7107 todo, which the orchestrator writes into the Pending Todos of .planning/STATE.md in Step 7"
    - "Only the eight listed paths change outside .planning/quick/261223-lxf-record-the-gsd-upstream-events-of-2026-1/ and .planning/STATE.md; nothing is posted, edited, labelled or pushed upstream (GET only); checkUpstreamRecords, spotlessCheck and every step of scripts/lint.sh pass on the committed tree"
  artifacts:
    - path: docs/upstream/0029-gsd-claude-md-special-output-target.md
      provides: "The maintainer's fix pull request for #7129 and the release wait"
      contains: "### Fix pull request open-gsd/gsd-core#7353 from the maintainer (2026-12-23)"
    - path: .planning/todos/completed/2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md
      provides: "The closed 7129 todo with its Outcome"
      contains: "## Outcome"
    - path: docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
      provides: "The review of 2026-12-23 on #7127 and the new next step"
      contains: "### Review of open-gsd/gsd-core#7127 (2026-12-23)"
    - path: docs/upstream/0037-axoniq-testcontainer-compile-scope.md
      provides: "The triage of #889 and the release wait"
      contains: "### Triage of AxonIQ/axoniq-framework#889 (2026-12-23)"
    - path: docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
      provides: "The new order of the #7107 pull request"
      contains: "### Fix of open-gsd/gsd-core#7129 by the maintainer (2026-12-23)"
    - path: .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
      provides: "UG1 as the answer to the review, UG4 done, UG5 after UG3, the Waits rows of UG6 and G7a, the counts"
      contains: "**UG1. Quick: Answer the review of 2026-12-23 on open-gsd/gsd-core#7127**"
    - path: .planning/todos/pending/2026-12-16-send-the-gsd-fix-pr-for-7107-map-codebase-claude-md-refresh.md
      provides: "The changed condition of the 7107 todo"
      contains: "## Condition changed (2026-12-23)"
  key_links:
    - from: .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
      to: docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md
      via: "unit UG1 cites the review that UP-0022 records"
      pattern: "0022-gsd-claude-md-link-mode-relative-imports.md"
    - from: .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
      to: docs/upstream/0029-gsd-claude-md-special-output-target.md
      via: "the done line of UG4 names the record that owns #7353"
      pattern: "0029-gsd-claude-md-special-output-target.md"
    - from: docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
      to: docs/upstream/0029-gsd-claude-md-special-output-target.md
      via: "the new section links the record that owns the maintainer's fix"
      pattern: "](0029-gsd-claude-md-special-output-target.md)"
    - from: docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md
      to: docs/upstream/0028-gsd-markdown-write-changes-fenced-blocks.md
      via: "the pull request for #7107 now follows the one for #7119"
      pattern: "](0028-gsd-markdown-write-changes-fenced-blocks.md)"
    - from: .planning/todos/completed/2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md
      to: docs/upstream/0029-gsd-claude-md-special-output-target.md
      via: "the Outcome names the record that owns #7353"
      pattern: "UP-0029"
    - from: .planning/todos/pending/2026-12-16-send-the-gsd-fix-pr-for-7107-map-codebase-claude-md-refresh.md
      to: .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
      via: "the changed condition points to the unit that schedules the work"
      pattern: "UG5"
---

<objective>
Record the upstream events of 2026-12-23 in the upstream records and carry their consequences into the work plan and
the todos, as documentation only. Nothing is published.

1. UP-0029 (#7129): the maintainer trek-e opened the fix pull request open-gsd/gsd-core#7353 himself, so our own pull
   request is not needed. The record waits for #7353 to merge and ship; the 7129 todo is closed; unit UG4 is done by
   the maintainer.
2. UP-0022 (#7127): trek-e reviewed again on 2026-12-23 without a re-request from this side (review 6474752633,
   CHANGES_REQUESTED, six text findings and one question). The re-request that the entry of 2026-12-16 and 2026-12-17
   names as the next step is superseded; the new next step is the answer to this review, unit UG1.
3. UP-0037 (AxonIQ/axoniq-framework#889, added by the orchestrator): `smcvb` triaged the issue for Release 5.6.0 and
   commented without a question, so no answer is due (ADR-0030, Answers to maintainer responses).
4. Consequences found at planning: UG5 and UP-0027 ordered our #7107 pull request after our own #7129 pull request, and
   the 7107 todo's condition names that pull request; with UG4 gone they keep the order of our remaining fixes, after
   the #7119 pull request (UG3). The G7a Waits row waited for Axoniq's answer, which has come.

MUTABLE-SCOPE AUTHORITY: the facts in the context table come from GET reads at planning, 2026-12-23 between 08:48Z and
08:59Z. The executor reads each one again with GET requests before writing it; the live value wins, and every
difference goes into the SUMMARY. The wording hints below came from a draft of the orchestrating session; they guide
wording only and are no source of facts.

Corrections and additions to the task brief, found by the reads at planning:

- At 07:02:54Z trek-e also added the label `area: core` to #7127, and at 07:02:52Z posted a bookkeeping comment
  (7983166704) that lists the six findings as open and says there is nothing to do. It asks nothing, so the record does
  not log it; the SUMMARY lists it.
- The review says that every finding, nits included, must be resolved before approval; the record says so.
- The body of #7353 reports tests on Linux only; the record's How to verify removal already runs on macOS and Linux.
- UG1 becomes a Quick unit instead of a session action, because the answer now includes a patch in the upstream clone,
  and a quick task keeps the draft, its reviews and the approval in this repository (the gap that quick task
  261223-bm5 found for the replies of 2026-12-16 and 2026-12-17). The Summary line that counts quick tasks and other
  runs and the UG stage row change with it; the total stays about 64M.
- Keeping UG5 after UG3 is a planning decision of this task (reversible): the author approved one pull request after
  another in the order of the todos, and the step that dropped out is ours, not the order. The SUMMARY offers the author
  the other choice, to let UG5 run now.
- `.planning/STATE.md`: the executor does not edit it (quick workflow, executor constraints). The orchestrator replaces
  the body of Pending Todos in Step 7, as the Verification section says.

Purpose: the records are the single source of the state of each upstream case and its next step (UPS-01), and the
author decides the next upstream texts from them (UPS-03); the work plan schedules the work that these events make due.
Output: five updated records, the work plan, one closed and one updated todo, in three commits, and a SUMMARY with the
decisions for the author.
</objective>

<planning_gates>
Planner contributions, outcomes at planning (2026-12-23):

- API Coverage Decision Checkpoint (`workflow.api_coverage_gate` true): the detector ran on this plan and returned
  `detected: true` on the surface noun "API" of the threat model's trust boundary. The task integrates no API: it edits
  Markdown records, a planning note and todos from read-only GET reads. So `COVERAGE.md` of this directory holds the
  reasoned declaration, with a reason under 200 characters. `check api-coverage.verify-pre` resolves phase directories
  only and cannot resolve a quick directory, so it was not run here.
- Assumption-Delta Architecture Checkpoint: `assumption-delta scan 261223-lxf` returned `skipped: true`
  (`phase_unresolved`, a quick task has no ROADMAP section), so the checkpoint does not fire; no identity model changes.
- Schema Push Detection Gate: no Payload, Prisma, Drizzle, Supabase or TypeORM path is in scope; no schema push task.
- Security enforcement: `<threat_model>` below, at ASVS level 1, blocking on `high`.
- Governed paths: none. `governance/governed-paths.txt` lists nothing under `docs/upstream/` and nothing under
  `.planning/` but `.planning/config.json`. No label is needed. Edit with the Edit tool.
- Lane rule of the orchestrator: other lanes edit `scripts/governance/` hooks, `settings-drift.yml`,
  `governance/governed-paths.txt` and `.claude/settings.json`; this task touches none of them, and the Task 3 gate
  fails on any path outside the eight listed, this quick directory and `.planning/STATE.md`.
- Base: `origin/main` 38272fe1. Its `link-anchors` lint step reads every tracked Markdown file, records, planning notes
  and todos included, and fails on a relative link whose `#anchor` names no heading of its target; code spans are not
  read. So the text that this task writes names a heading in words, links a GitHub comment or review only by its full
  URL, and puts any anchor link that it must show in a code span. The `latin-script` step flags any letter outside the
  Latin script.
- Human verification mode is `end-of-phase`, so the plan has no checkpoint task.
- Gate shell: the session shell is zsh. Write each automated verify command to a file in the scratch directory and run it
  with `/bin/bash <file>` from the checkout root (quick task 261223-bm5 did the same). Each gate prints
  `GATE task-N FAILED: <check>` and exits 1 at the first failing check, or `GATE task-N PASSED`. A gate runs after
  the task's commit, because it fails on an uncommitted touched file; the Gradle checks and lint steps run before the
  commit, and a fix that a gate asks for goes in a follow-up commit. The local-path check of a gate reads only the
  diff of the task's own paths (records, work plan, todos), so the gate text of this plan, which names those path
  prefixes and is committed in the quick directory before dispatch, cannot trip it.
- Comment-text gate: the literals allowed below are positive requirements that the actions name because the executor
  must write them; each gate counts them with `-eq 1` or requires them. The literals that the gates count with `-eq 0`
  appear in no action.

<!-- planner-discipline-allow: ### Fix pull request open-gsd/gsd-core#7353 from the maintainer (2026-12-23) -->
<!-- planner-discipline-allow: ### Review of open-gsd/gsd-core#7127 (2026-12-23) -->
<!-- planner-discipline-allow: ### Triage of AxonIQ/axoniq-framework#889 (2026-12-23) -->
<!-- planner-discipline-allow: ### Fix of open-gsd/gsd-core#7129 by the maintainer (2026-12-23) -->
<!-- planner-discipline-allow: **UG1. Quick: Answer the review of 2026-12-23 on open-gsd/gsd-core#7127** -->
<!-- planner-discipline-allow: | UG. Upstream units for GSD | UG1-UG8 | 4 | 7.3M | -->
<!-- planner-discipline-allow: 61 quick tasks (B1 included), 6 batches, 8 other runs -->
<!-- planner-discipline-allow: done by the maintainer on 2026-12-23 -->
<!-- planner-discipline-allow: not mergeable -->

The literal `not mergeable` is conditional: the Task 2 gate requires it when GitHub reads `mergeable` as `false` and
forbids it only when it reads `true`, and the action names both cases. The question mark that the Task 3 gate forbids
is checked in the upstream comment body, never in a file of this repository.
<!-- planner-discipline-allow: ## Condition changed (2026-12-23) -->
<!-- planner-discipline-allow: UG3 published -->
</planning_gates>

<execution_context>
@.claude/gsd-core/workflows/execute-plan.md
@.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.claude/CLAUDE.md
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/verify-before-commit/SKILL.md

Read only these ranges (line numbers of base `38272fe1781cdd8b28bd8e92a652cdc6c51a9f3d`); do not read the rest:

- `docs/upstream/0029-gsd-claude-md-special-output-target.md`: 1-12, 278-290 (Removal criteria, How to verify removal),
  508-514 (the last entry, whose next step this task supersedes).
- `docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md`: 1-12, 396-405 (the comment of 2026-12-13 that asked
  to remove the label), 514-556 (the last entry, the shape to follow and the next step this task supersedes).
- `docs/upstream/0037-axoniq-testcontainer-compile-scope.md`: 1-12, 67-84 (Workaround, Removal criteria, How to verify
  removal), 186-192 (the end, with its state line of 2026-12-22).
- `docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md`: 1-12, 730-738 (the last entry).
- `.planning/notes/2026-12-20-full-work-plan-to-phase-4.md`: 40-64 (Summary and stage table), 474-491 (G7a, G7),
  585-668 (the GSD units and the Waits table).
- `.planning/todos/pending/2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md` and
  `.planning/todos/pending/2026-12-16-send-the-gsd-fix-pr-for-7107-map-codebase-claude-md-refresh.md`: whole.
- The `## Outcome` section of
  `.planning/todos/completed/2026-12-22-correct-what-up-0006-and-up-0013-say-about-an-axon-server-tr.md` (the voice).
- `docs/adr/0030-upstream-publication-after-reviews-and-approval.md`: 108-123 (Answers to maintainer responses).

Facts read with GET requests at planning, 2026-12-23 between 08:48Z and 08:59Z:

| Item | Observed state | Record |
| --- | --- | --- |
| open-gsd/gsd-core#7353 (pull request) | by trek-e, created 2026-12-23T05:42:15Z, title "fix(#7129): write generated files to a pipe or /dev/stdout without hanging", head ref `fix/7129-generate-to-special-target` at `868b8380b`, base `next`, +223/-20, four files: `.changeset/generate-to-special-target.md`, `src/profile-output.cts`, `src/shell-command-projection.cts`, `tests/config-loader-bounded-read.platform.test.cjs`; open, not a draft, no label, no review, reviewers `jeremymcs`, `davesienkowski` and `Solvely-Colin` requested at 05:42:16Z; body "Fixes #7129": both commands write the whole document to a FIFO, `/dev/stdout` or `/dev/null` given with `--output`; `profile_status` comes from the content written; a FIFO or device that comes from the configuration or from `--global` is refused at once; output to a regular file is the same byte for byte; root cause: both commands read the target before writing it, and `generate-claude-md` read it again afterwards; platforms tested: Linux; the new rows skip on Windows | UP-0029 |
| open-gsd/gsd-core#7129 (issue) | open, `bug`, `confirmed-bug`; cross-referenced by #7353 at 05:42:16Z | UP-0029 |
| Review 6474752633 on #7127 | trek-e, CHANGES_REQUESTED, 2026-12-23T07:02:41Z, commit `ecadeeb6a838df604bbce044eace06adabdfded5`. "Every finding, nits included, must be resolved before approval." Blocker 0, Major 0, Minor 4, Nit 2, no code defect, all six findings text. Conflict of 2026-12-16 resolved (`git merge-tree` clean, `MERGEABLE`); the stale label removed "as you asked on 2026-12-13". Root cause confirmed; the acceptance criteria checked with the CLI of `next` and of this head. Minor 1: "(in a file with CRLF line endings only after #7040 is fixed)" in `docs/features/configurable-claudemd-path.md:14` and `docs/FEATURES.md:2995` states a limit that no longer exists. Minor 2: the `claude_md_path` row of `docs/CONFIGURATION.md:203` names two accepted texts, the pull request adds a third, the earlier project-root-relative import. Minor 3: in `docs/pt-BR/CONFIGURATION.md` and `docs/zh-CN/CONFIGURATION.md`, line 156 gives `./CLAUDE.md` as the default while line 157, added by the pull request, gives `.claude/CLAUDE.md`. Minor 4: the body still describes the CRLF limit, treats #7103 as unmerged and counts 16 tests where the block has 17. Nit 1: the comment above `classifyAutoSection` lists two references, the caller passes three. Nit 2: the changeset body does not use the `**change** — explanation` form of `CONTRIBUTING.md`. Not verified (not a finding): the code comment says an import resolves from the directory "as that directory is spelled"; Claude Code was not run on a `.claude` that is a symbolic link, in the review or in the pull request; "if you have checked it, a line in the PR body would settle it" | UP-0022 |
| #7127 timeline after 2026-12-17 | 07:02:41Z reviewed; 07:02:52Z bookkeeping comment 7983166704 by trek-e ("nothing to do here"); 07:02:54Z `needs-review: merge-conflict` removed and `area: core` added. No `review_requested` event after 2026-12-09T01:10:36Z | UP-0022 |
| #7127 state | open, not a draft, head `ecadeeb6a`, mergeable, merge state `blocked`, labels `area: core` and `review: changes requested`, requested reviewers `jeremymcs`, `davesienkowski` and `Solvely-Colin`, updated 07:02:54Z | UP-0022 |
| AxonIQ/axoniq-framework#889 (issue) | open; `smcvb`: issue type `Enhancement` added and label `Priority 2: Should` at 2026-12-23T08:54:26Z, milestone `Release 5.6.0` (number 8, due 2027-04-15) at 08:54:29Z, comment 7986266076 at 08:55:03Z (edited at 08:55:25Z): "Worth looking into this for sure to minimize the modules. So thanks for filing this", followed by a mention of the author's account; no question, request or decision awaiting the author; no assignee | UP-0037 |
</context>

<tasks>

<task type="tracer">
  <name>Task 1: Record the maintainer's fix pull request #7353 in UP-0029, close the 7129 todo and mark UG4 done</name>
  <files>docs/upstream/0029-gsd-claude-md-special-output-target.md, .planning/todos/pending/2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md, .planning/todos/completed/2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <action>
The thinnest end-to-end path of this task: one upstream event read live, written into its record, carried into the
work plan and the todo, and proven by `checkUpstreamRecords`, `spotlessCheck` and the lint steps. It carries the risks
of the whole plan: a live fact that drifted, prose that Vale or the anchor check rejects, and a todo move that a scoped
commit would lose.

1. Read the context ranges of UP-0029, the work plan and the 7129 todo. With GET requests only
   (`gh api --method GET`), read pull request 7353 (`user.login`, `created_at`, `title`, `state`, `merged`, `draft`,
   `head.ref`, `base.ref`, `additions`, `deletions`, `changed_files`, labels, `requested_reviewers`, `body`), its files
   (`pulls/7353/files?per_page=100`), its reviews and its timeline, and issue 7129 (state, labels). Note the UTC time of
   the reads. Where a live value differs from the context table, write the live value and list the difference in the
   SUMMARY. If #7353 is closed without a merge, stop before writing and report to the orchestrator: our own pull
   request would be due again and the todo stays open.
2. UP-0029: append after its last line and one blank line a section with the exact heading
   `### Fix pull request open-gsd/gsd-core#7353 from the maintainer (2026-12-23)`, with no fenced block and no heading
   inside. In this order:
   - trek-e opened `[#7353](https://github.com/open-gsd/gsd-core/pull/7353)` for #7129 at 05:42:15Z on 2026-12-23, from
     `fix/7129-generate-to-special-target` into `next`, with the live size written as `+<additions>/-<deletions>` (for
     example +223/-20) in the files of the live list, the changeset by that word and every other file by its full path
     (at planning: `src/profile-output.cts`, `src/shell-command-projection.cts` and
     `tests/config-loader-bounded-read.platform.test.cjs`; the gate checks each live name). Its body says "Fixes
     #7129", so it closes #7129 when it merges.
   - What its body says, in plain sentences: both commands write the whole document to a FIFO, `/dev/stdout` or
     `/dev/null` given with `--output`; `profile_status` comes from the content written; a FIFO or device that comes from
     the configuration or from `--global` is refused at once; output to a regular file stays byte for byte the same; the
     root cause it names is the read of the target before the write, and in `generate-claude-md` the read after it,
     which is the analysis of this record. Its body reports tests on Linux.
   - Our own pull request for #7129, offered in the issue and planned on 2026-12-16, is therefore not needed. This
     supersedes the next step of the entry before, which placed that pull request after the one for #7119.
   - One state line, `State at <UTC date and time of the reads>: <state>.`, where the state is `open` or `merged` as
     read, and nothing else: the draft flag, labels and reviews of the maintainer's pull request are not this record's
     state.
   - A paragraph that starts with `Next step:`: wait for #7353 to merge and for a GSD release that contains it, then run
     How to verify removal with that release on macOS and on Linux. The record stays `reported`.
3. Front matter of UP-0029: `updated:` is the UTC date of the commit, quoted as now (it reads 2026-12-23 at the base, so
   it changes only when the commit lands on a later day). Nothing else in the front matter changes.
4. Close the todo with the GSD verb, from the checkout root:
   `node "<main checkout>/.claude/gsd-core/bin/gsd-tools.cjs" todo complete 2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md`,
   where the main checkout is the directory above the path that `git rev-parse --path-format=absolute --git-common-dir`
   prints (the worktree has no `.claude/gsd-core`); run that git command on its own first. Check that the verb answers
   `completed: true`; it moves the file and sets `completed:` and `status: completed`.
5. With the Edit tool append to the completed todo a section `## Outcome`, wrapped at 120 columns, in the voice of the
   Outcome of the context: closed on the date of the edit in quick task 261223-lxf without our own pull request; trek-e
   opened open-gsd/gsd-core#7353 for #7129 at 05:42:15Z on 2026-12-23, so the fix that this todo planned is not needed;
   UP-0029 records it and waits for #7353 to merge and ship; unit UG4 of the work plan is marked done by the
   maintainer. Name issues and pull requests without a relative link.
6. Work plan, unit UG4: keep its bold heading and its bullets, and continue the heading line, after the closing
   asterisks, with an em dash and this text: done by the maintainer on 2026-12-23: trek-e opened
   [open-gsd/gsd-core#7353](https://github.com/open-gsd/gsd-core/pull/7353) for #7129, so our pull request is not
   needed and its todo is closed; recorded in UP-0029 (its path
   docs/upstream/0029-gsd-claude-md-special-output-target.md in a code span), which waits for #7353 to merge and ship.
   Wrap it at 120 columns as the done lines of U3 and E2 are. Change no other unit in this task.
7. Write as the records do: prose hand-wrapped at 120 columns, UTC times with `Z`, plain sentences
   (`writing-for-readers`), a reviewer login in a code span, never a code span split across two lines. No local or
   temporary path, no letter outside the Latin script, nothing from the author's conversation. Only GET requests reach
   GitHub; post, edit, label, react to or push nothing upstream.
8. Before the commit run `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` and
   `mise x -- /bin/bash scripts/lint.sh editorconfig typos vale latin-script link-anchors eol`. Fix a Vale or typos
   finding by the order of the `verify-before-commit` skill; if `spotlessCheck` fails on a touched file, run
   `mise x -- ./gradlew spotlessApply --console=plain` and review the diff. Then stage the record, the work plan and the
   todo move with one plain `git add -A --` over the record, the work plan and both todo paths, and commit with plain
   git, not with the GSD commit verb, because a scoped GSD commit drops the removal of the pending file (UP-0033).
   Message:
   `docs: record the maintainer fix pull request for the special output targets in UP-0029 (quick task 261223-lxf)`,
   ending with the Co-Authored-By trailer of the executor's attribution instructions. A commit message holds no number
   sign followed by a digit, because GitHub would link it to an issue when the branch merges.
9. After the commit run the verify command (see Gate shell); it fails on any uncommitted touched file, so it runs on
   the committed tree only. When it fails, fix the cause, commit the fix as a follow-up commit (never amend or rewrite),
   and run it again until it passes.
  </action>
  <verify>
    <automated>set -euo pipefail; fail() { echo "GATE task-1 FAILED: $*" >&2; exit 1; }; has() { local s=$1 k; shift; for k in "$@"; do case "$s" in *"$k"*) ;; *) fail "missing: $k" ;; esac; done; }; BASE=$(git merge-base HEAD origin/main) || fail "merge-base"; R=docs/upstream/0029-gsd-claude-md-special-output-target.md; W=.planning/notes/2026-12-20-full-work-plan-to-phase-4.md; T=2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md; P=.planning/todos/pending/$T; C=.planning/todos/completed/$T; H='### Fix pull request open-gsd/gsd-core#7353 from the maintainer (2026-12-23)'; L=$(gh api --method GET repos/open-gsd/gsd-core/pulls/7353 --jq '[.user.login, .created_at, .head.ref, .base.ref] | join(" ")') || fail "GET pull 7353"; test "$L" = "trek-e 2026-12-23T05:42:15Z fix/7129-generate-to-special-target next" || fail "identity of 7353: $L"; ST=$(gh api --method GET repos/open-gsd/gsd-core/pulls/7353 --jq 'if .merged then "merged" elif .state == "closed" then "closed" else "open" end') || fail "GET state of 7353"; case "$ST" in open|merged) ;; *) fail "7353 is $ST: stop and report" ;; esac; AD=$(gh api --method GET repos/open-gsd/gsd-core/pulls/7353 --jq '"+\(.additions)/-\(.deletions)"') || fail "GET size of 7353"; FL=$(gh api --method GET 'repos/open-gsd/gsd-core/pulls/7353/files?per_page=100' --jq '.[].filename') || fail "GET files of 7353"; BODY=$(gh api --method GET repos/open-gsd/gsd-core/pulls/7353 --jq .body) || fail "GET body of 7353"; has "$BODY" 'Fixes #7129' FIFO /dev/stdout --global 'byte for byte' Linux; test "$(grep -c -x -F -- "$H" "$R")" -eq 1 || fail "UP-0029 heading count"; LAST=$(grep '^### ' "$R" | tail -n 1) || fail "UP-0029 headings"; test "$LAST" = "$H" || fail "UP-0029 section is not last"; SEC=$(awk -v h="$H" '$0==h{s=1;next} s' "$R" | tr '\n' ' ' | tr -s ' ') || fail "UP-0029 section read"; has "$SEC" 'pull/7353' '05:42:15Z' 'fix/7129-generate-to-special-target' "$AD" 'How to verify removal' macOS Linux 'Next step:'; while IFS= read -r F; do case "$F" in .changeset/*) has "$SEC" changeset ;; ?*) has "$SEC" "$F" ;; esac; done <<< "$FL"; printf '%s' "$SEC" | grep -q -E "State at 2026-12-[0-9]{2}T[0-9]{2}:[0-9]{2}(:[0-9]{2})?Z: ${ST}[,.]" || fail "UP-0029 state line"; grep -q -x -E 'updated: "2026-12-(2[3-9]|3[01])"' "$R" || fail "UP-0029 updated"; grep -q -x 'status: "reported"' "$R" || fail "UP-0029 status"; test ! -e "$P" || fail "7129 todo still pending"; IDX=$(git ls-files -- "$P" "$C") || fail "ls-files"; test "$IDX" = "$C" || fail "7129 todo index: $IDX"; ORIG=$(git show "$BASE:$P") || fail "original 7129 todo"; MISS=$(printf '%s\n' "$ORIG" | grep -v -x -F -f "$C" || true); test -z "$MISS" || fail "7129 todo lost lines"; test "$(grep -c -x '## Outcome' "$C")" -eq 1 || fail "Outcome heading"; grep -q -x 'status: completed' "$C" || fail "todo status"; grep -q -x -E 'completed: 2026-12-(2[3-9]|3[01])' "$C" || fail "todo completed date"; OUT=$(awk '/^## Outcome$/{f=1;next} /^## /{f=0} f' "$C" | tr '\n' ' ') || fail "Outcome read"; has "$OUT" 7353 UP-0029 261223-lxf UG4; UG4=$(awk '/^\*\*UG4\. /{f=1} /^\*\*UG5\. /{f=0} f' "$W" | tr '\n' ' ' | tr -s ' ') || fail "UG4 read"; has "$UG4" 'done by the maintainer on 2026-12-23' 'pull/7353' '0029-gsd-claude-md-special-output-target.md'; for F in "$R" "$W" "$P" "$C"; do test -z "$(git status --porcelain -- "$F")" || fail "uncommitted: $F"; done; NR=$(git diff --numstat "$BASE" HEAD -- "$R") || fail "numstat UP-0029"; DR=$(printf '%s' "$NR" | cut -f2); test "${DR:-0}" -le 1 || fail "lines deleted in UP-0029: $DR"; NW=$(git diff --numstat "$BASE" HEAD -- "$W") || fail "numstat work plan"; DW=$(printf '%s' "$NW" | cut -f2); test "${DW:-0}" -le 30 || fail "lines deleted in the work plan: $DW"; DF=$(git diff "$BASE" HEAD -- "$R" "$W" "$P" "$C") || fail "diff"; test "$(printf '%s\n' "$DF" | grep '^+' | grep -c -E '/Users/|/private/|/home/|/tmp/')" -eq 0 || fail "local path in added lines"; MSG=$(git log --format=%B "$BASE"..HEAD -- "$R" "$W" "$P" "$C") || fail "log"; test "$(printf '%s\n' "$MSG" | grep -c -E '#[0-9]')" -eq 0 || fail "number sign and digit in a commit message"; mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q </dev/null || fail "checkUpstreamRecords spotlessCheck"; mise x -- /bin/bash scripts/lint.sh editorconfig typos vale latin-script link-anchors eol </dev/null || fail "lint steps"; echo "GATE task-1 PASSED"</automated>
    <baseline>Gate exit status [HEAD=1 EXPECT==0 @38272fe1]: rerun at planning after this revision, every GET check passed (identity, state, size, file list and body of #7353) and the gate stopped at its first content check, "UP-0029 heading count". GUARD MUTATION: the gate fails if #7353 has another author, time, head or base, is closed unmerged, or its body no longer says what the record reports; if the section is missing, not last, or lacks the link, time, branch, live size, a file of the live file list, the release check on macOS and Linux, a state line with the live state or the `Next step:` paragraph; if `updated` or `status` is wrong; if the todo is still pending, lost a line, or lacks its completion fields or an Outcome naming #7353, UP-0029, UG4 and the quick task; if UG4 is not marked done with the link and the record; on an uncommitted file, more deleted lines than bounded (1 in UP-0029, 30 in the work plan over the whole task), a local path, a number-sign-digit commit message, or any failing Gradle task or lint step.</baseline>
  </verify>
  <done>UP-0029 ends with the section on #7353 (the opening, what its body changes, that our pull request is not needed and the old next step is superseded, a live state line, the next step of the release check on macOS and Linux); the 7129 todo is in completed with its completion fields and Outcome; UG4 is done by the maintainer; the commit passes the gate.</done>
</task>

<task type="auto">
  <name>Task 2: Record the review of 2026-12-23 on #7127 in UP-0022 and make UG1 the answer to it</name>
  <files>docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <action>
1. Read the context ranges of UP-0022 and the work plan. With GET requests only, read review 6474752633
   (`pulls/7127/reviews/6474752633`: `user.login`, `state`, `submitted_at`, `commit_id`, `body`), pull request 7127
   (`state`, `merged`, `draft`, `head.sha`, `mergeable`, `mergeable_state`, labels, `requested_reviewers`), its timeline
   (`issues/7127/timeline?per_page=100`, paginated) for every event after 2026-12-17, and its comments since
   2026-12-17. Note the UTC time of the reads. Where a live value differs from the context table, write the live value
   and list the difference in the SUMMARY. If an event after 07:02:54Z on 2026-12-23 exists (a push, a comment, a
   review or a label), record it too, with its UTC time of day written as `hh:mm:ssZ` (the gate looks for the time of
   the newest timeline event in the section), and list it in the SUMMARY. The sentence that no re-request came from
   this side holds only while the timeline shows no `review_requested` event between 2026-12-10 and the review; the
   gate checks it.
2. UP-0022: append after its last line and one blank line a section with the exact heading
   `### Review of open-gsd/gsd-core#7127 (2026-12-23)`, with no fenced block and no heading inside. In this order:
   - trek-e reviewed again without a re-request from this side:
     `[review 6474752633](https://github.com/open-gsd/gsd-core/pull/7127#pullrequestreview-6474752633)`,
     CHANGES_REQUESTED at 07:02:41Z on 2026-12-23 on `ecadeeb6a`, and every finding, nits included, must be resolved
     before approval. The conflict of 2026-12-16 is resolved, and the state line below gives the live mergeable value;
     at 07:02:54Z the
     maintainer removed the stale label `needs-review: merge-conflict`, as the comment of 2026-12-13 asked, and added
     `area: core`. The review finds the fix at the root cause, checks the acceptance criteria with the CLI of `next` and
     of this head, and finds no code defect.
   - All six findings are text, as a list of six items: Minor 1 (the parenthesis in
     `docs/features/configurable-claudemd-path.md:14` and `docs/FEATURES.md:2995` describes a CRLF limit that no longer
     exists), Minor 2 (the `claude_md_path` row of `docs/CONFIGURATION.md:203` names two accepted texts, and the pull
     request adds a third, the earlier project-root-relative import), Minor 3 (in `docs/pt-BR/CONFIGURATION.md` and
     `docs/zh-CN/CONFIGURATION.md`, line 156 still gives `./CLAUDE.md` as the default while the line this pull request
     adds below it gives `.claude/CLAUDE.md`), Minor 4 (the body still describes the CRLF limit, treats #7103 as unmerged
     and counts 16 tests where the block has 17), Nit 1 (the comment above `classifyAutoSection` lists two references,
     and the caller now passes three), Nit 2 (the changeset body does not use the `**change** — explanation` form of
     `CONTRIBUTING.md`). Write each item on its own list item, a code span never split across two lines.
   - The question outside the findings: the code comment says that an import resolves from the directory "as that
     directory is spelled"; the review notes that neither it nor the pull request ran Claude Code on a `.claude` that is
     a symbolic link, that this is not a finding, and that a line in the body would settle it if it was checked.
   - One sentence that this supersedes the next step of the entry of 2026-12-16 and 2026-12-17: the review came without
     the re-request, and the stale part of the body is now Minor 4.
   - One state line, `State at <UTC date and time of the reads>: <state>, ...`, where the state is `open`, `merged` or
     `closed` as read. For an open pull request it goes on with `mergeable` or `not mergeable` as `mergeable` reads
     (when it reads `null`, GitHub has not computed it yet: read again), the merge state as `mergeable_state` reads in a
     code span (for example `blocked`), every current label by its exact name and every requested reviewer, each login
     in a code span. The gate checks each of these live values in the text between `State at` and `Next step:`.
   - A paragraph that starts with `Next step:`: fix the six findings on the branch `fix/7037-link-imports-from-output-dir`, rewrite the body, and answer
     the symbolic link question, with the review of a text and a patch that leave the repository
     (`upstream-contribution`, `independent-reviews`) and the author's approval before the push and the reply; the
     publication plan ends with the re-request of trek-e's review after the push, the body edit and the reply, as
     `upstream-contribution` lists it. The record stays `reported`.
3. Front matter of UP-0022: `updated:` is the UTC date of the commit, as in Task 1. Nothing else in it changes.
4. Work plan, unit UG1: replace its bold heading line with
   `**UG1. Quick: Answer the review of 2026-12-23 on open-gsd/gsd-core#7127**` and replace its two bullets with:
   - Scope: trek-e's CHANGES_REQUESTED review of 2026-12-23 (review 6474752633), made without a re-request, as
     `docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md` records it. Fix its six text findings (Minor 1-4,
     Nit 1-2) on the branch `fix/7037-link-imports-from-output-dir` of the upstream clone, rewrite the pull request body,
     and answer the question about a `.claude` directory that is a symbolic link. The patch, the body and the reply go
     through `upstream-contribution`, `writing-for-readers`, the reviews of `independent-reviews` and the author's
     approval before any push or reply, the body edit through `change-outside-services`. The publication plan ends with
     the re-request of trek-e's review after the push, the body edit and the reply, made in a browser session that the
     author signs in to, because the API refuses one from the pull request's author (#7103, 2026-12-13); read back and
     recorded in UP-0022.
   - Files: the clone, UP-0022. Depends on: nothing. Size M. No label. ~0.6M.
5. Work plan, the places that name the old kind of UG1 (it is now a quick unit, so the counts follow):
   - Summary, the bullet that starts with `**Units: 75**`: the counts become
     `61 quick tasks (B1 included), 6 batches, 8 other runs`, and the parenthesis that lists the other runs drops its
     last item, the one that names UG1; rewrap the bullet at 120 columns.
   - Stage table: the UG row becomes `| UG. Upstream units for GSD | UG1-UG8 | 4 | 7.3M |`. The total row and the
     total of the Summary stay `~64M` (the rows sum to 63.8M), and so does risk 5.
   - UG6, its Files bullet: the clause after `Depends on: #7127 merged (Waits),` becomes
     `after UG1 answers its review of 2026-12-23.`
   - Waits table, the UG6 row: keep the first cell, and in the second keep the text up to and including
     `(PR 7103 merged on 2026-12-16),`, then end it with ` after the answer to its review of 2026-12-23 (UG1)`.
   Change no other line of the work plan in this task.
6. Write as in Task 1, step 7. Before the commit run the Gradle checks and the lint steps of Task 1, step 8, and fix
   their findings as that step says. Then commit only these two files with plain git and the message
   `docs: record the review of 2026-12-23 on the link-mode pull request in UP-0022 (quick task 261223-lxf)`, ending
   with the Co-Authored-By trailer; no number sign followed by a digit.
7. After the commit run the verify command (see Gate shell), as in Task 1, step 9: a fix goes in a follow-up commit,
   and the gate runs again until it passes.
  </action>
  <verify>
    <automated>set -euo pipefail; fail() { echo "GATE task-2 FAILED: $*" >&2; exit 1; }; has() { local s=$1 k; shift; for k in "$@"; do case "$s" in *"$k"*) ;; *) fail "missing: $k" ;; esac; done; }; BASE=$(git merge-base HEAD origin/main) || fail "merge-base"; R=docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md; W=.planning/notes/2026-12-20-full-work-plan-to-phase-4.md; H='### Review of open-gsd/gsd-core#7127 (2026-12-23)'; U='**UG1. Quick: Answer the review of 2026-12-23 on open-gsd/gsd-core#7127**'; RV=$(gh api --method GET repos/open-gsd/gsd-core/pulls/7127/reviews/6474752633 --jq '[.user.login, .state, .submitted_at, .commit_id] | join(" ")') || fail "GET review 6474752633"; test "$RV" = "trek-e CHANGES_REQUESTED 2026-12-23T07:02:41Z ecadeeb6a838df604bbce044eace06adabdfded5" || fail "review 6474752633: $RV"; RB=$(gh api --method GET repos/open-gsd/gsd-core/pulls/7127/reviews/6474752633 --jq .body) || fail "GET body of review 6474752633"; has "$RB" 'nits included' 'No code defect' 'Minor 1' 'Minor 4' 'Nit 2' symlinked 'as you asked on 2026-12-13'; TL=$(gh api --method GET --paginate 'repos/open-gsd/gsd-core/issues/7127/timeline?per_page=100' --jq '.[] | [.event, (.created_at // .submitted_at // .committer.date // ""), (.label.name // "")] | @tsv') || fail "GET timeline of 7127"; test "$(printf '%s\n' "$TL" | awk -F '\t' '$1 == "unlabeled" && $2 == "2026-12-23T07:02:54Z" && $3 == "needs-review: merge-conflict" {n++} END {print n+0}')" -eq 1 || fail "label removal at 07:02:54Z"; test "$(printf '%s\n' "$TL" | awk -F '\t' '$1 == "labeled" && $2 == "2026-12-23T07:02:54Z" && $3 == "area: core" {n++} END {print n+0}')" -eq 1 || fail "area: core added at 07:02:54Z"; test "$(printf '%s\n' "$TL" | awk -F '\t' '$1 == "review_requested" && $2 > "2026-12-10" && $2 < "2026-12-23T07:02:41Z" {n++} END {print n+0}')" -eq 0 || fail "a review request before the review"; LT=$(printf '%s\n' "$TL" | awk -F '\t' '$2 > m {m = $2} END {print m}') || fail "newest event of 7127"; PJ=$(gh api --method GET repos/open-gsd/gsd-core/pulls/7127 --jq '[(if .merged then "merged" elif .state == "closed" then "closed" else "open" end), (.mergeable | tostring), .mergeable_state] | join(" ")') || fail "GET state of 7127"; read -r ST MG MS <<< "$PJ"; LB=$(gh api --method GET repos/open-gsd/gsd-core/pulls/7127 --jq '.labels[].name, .requested_reviewers[].login') || fail "GET labels and reviewers of 7127"; test "$(grep -c -x -F -- "$H" "$R")" -eq 1 || fail "UP-0022 heading count"; LAST=$(grep '^### ' "$R" | tail -n 1) || fail "UP-0022 headings"; test "$LAST" = "$H" || fail "UP-0022 section is not last"; SEC=$(awk -v h="$H" '$0==h{s=1;next} s' "$R" | tr '\n' ' ' | tr -s ' ') || fail "UP-0022 section read"; has "$SEC" pullrequestreview-6474752633 07:02:41Z ecadeeb6a 07:02:54Z 'needs-review: merge-conflict' 2026-12-13 'Minor 1' 'Minor 2' 'Minor 3' 'Minor 4' 'Nit 1' 'Nit 2' 'symbolic link' fix/7037-link-imports-from-output-dir upstream-contribution independent-reviews '2026-12-16 and 2026-12-17'; printf '%s' "$SEC" | grep -q -i supersede || fail "UP-0022 supersedes nothing"; printf '%s' "$SEC" | grep -q -E "State at 2026-12-[0-9]{2}T[0-9]{2}:[0-9]{2}(:[0-9]{2})?Z: ${ST}[,.]" || fail "UP-0022 state line"; SL=${SEC#*State at }; SL=${SL%%Next step:*}; test "$SL" != "$SEC" || fail "UP-0022 state line missing"; test "$SL" != "${SEC#*State at }" || fail "UP-0022 Next step missing"; if [ "$ST" = open ]; then case "$MG" in true) has "$SL" mergeable; case "$SL" in *'not mergeable'*) fail "UP-0022 state line says not mergeable" ;; esac ;; false) has "$SL" 'not mergeable' ;; *) fail "mergeable of 7127 not computed yet: run the gate again" ;; esac; has "$SL" "\`$MS\`"; fi; while IFS= read -r X; do test -z "$X" || has "$SL" "$X"; done <<< "$LB"; if [[ "$LT" > "2026-12-23T07:02:54Z" ]]; then has "$SEC" "${LT#*T}"; fi; grep -q -x -E 'updated: "2026-12-(2[3-9]|3[01])"' "$R" || fail "UP-0022 updated"; grep -q -x 'status: "reported"' "$R" || fail "UP-0022 status"; test "$(grep -c -x -F -- "$U" "$W")" -eq 1 || fail "UG1 heading"; UG1=$(awk '/^\*\*UG1\. /{f=1} /^\*\*UG2\. /{f=0} f' "$W" | tr '\n' ' ' | tr -s ' ') || fail "UG1 read"; has "$UG1" 6474752633 fix/7037-link-imports-from-output-dir 'symbolic link' upstream-contribution independent-reviews change-outside-services 0022-gsd-claude-md-link-mode-relative-imports.md 'Size M' '~0.6M'; test "$(grep -c -F 're-request of UG1' "$W")" -eq 0 || fail "stale run list"; test "$(grep -c -F 'review request of UG1' "$W")" -eq 0 || fail "stale UG6 wait row"; test "$(grep -c -F 'UG1 asks the maintainer' "$W")" -eq 0 || fail "stale UG6 dependency"; UG6=$(awk '/^\*\*UG6\. /{f=1} /^\*\*UG7\. /{f=0} f' "$W" | tr '\n' ' ' | tr -s ' ') || fail "UG6 read"; has "$UG6" UG1; WT=$(awk '/^## Waits on outside people$/{f=1;next} /^## /{f=0} f' "$W") || fail "Waits read"; R6=$(printf '%s\n' "$WT" | grep '^| UG6 ') || fail "UG6 wait row"; has "$R6" UG1 2026-12-23; SUM=$(awk '/^## Summary$/{f=1;next} /^## /{f=0} f' "$W" | tr '\n' ' ' | tr -s ' ') || fail "Summary read"; has "$SUM" '61 quick tasks (B1 included), 6 batches, 8 other runs'; test "$(grep -c -x -F '| UG. Upstream units for GSD | UG1-UG8 | 4 | 7.3M |' "$W")" -eq 1 || fail "UG stage row"; for F in "$R" "$W"; do test -z "$(git status --porcelain -- "$F")" || fail "uncommitted: $F"; done; NR=$(git diff --numstat "$BASE" HEAD -- "$R") || fail "numstat UP-0022"; DR=$(printf '%s' "$NR" | cut -f2); test "${DR:-0}" -le 1 || fail "lines deleted in UP-0022: $DR"; NW=$(git diff --numstat "$BASE" HEAD -- "$W") || fail "numstat work plan"; DW=$(printf '%s' "$NW" | cut -f2); test "${DW:-0}" -le 30 || fail "lines deleted in the work plan: $DW"; DF=$(git diff "$BASE" HEAD -- "$R" "$W") || fail "diff"; test "$(printf '%s\n' "$DF" | grep '^+' | grep -c -E '/Users/|/private/|/home/|/tmp/')" -eq 0 || fail "local path in added lines"; MSG=$(git log --format=%B "$BASE"..HEAD -- "$R" "$W") || fail "log"; test "$(printf '%s\n' "$MSG" | grep -c -E '#[0-9]')" -eq 0 || fail "number sign and digit in a commit message"; mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q </dev/null || fail "checkUpstreamRecords spotlessCheck"; mise x -- /bin/bash scripts/lint.sh editorconfig typos vale latin-script link-anchors eol </dev/null || fail "lint steps"; echo "GATE task-2 PASSED"</automated>
    <baseline>Gate exit status [HEAD=1 EXPECT==0 @38272fe1]: rerun at planning after this revision, every GET check passed (review, review body, the label events at 07:02:54Z, no review request between 2026-12-10 and the review, newest timeline event 07:02:54Z, state `open`, mergeable `true`, merge state `blocked`, labels and requested reviewers) and the gate stopped at "UP-0022 heading count". Work plan counts: the run-list item naming UG1 [HEAD=1 EXPECT==0 @38272fe1], the UG6 wait clause [HEAD=1 EXPECT==0 @38272fe1], the UG6 dependency clause [HEAD=1 EXPECT==0 @38272fe1], the UG1 heading [HEAD=0 EXPECT==1 @38272fe1], the 7.3M stage row [HEAD=0 EXPECT==1 @38272fe1]. GUARD MUTATION: the gate fails if the review changed author, verdict, time, commit or the body phrases the record reports, if the label removal or the `area: core` label at 07:02:54Z is gone, if a review request came between 2026-12-10 and the review, if a timeline event newer than 07:02:54Z is not in the section, if the state line lacks the live mergeable word, merge state, a label or a requested reviewer, or no `Next step:` follows it, if the section is missing, not last, or lacks a link, time, label, finding, the symbolic link question, the branch, a skill, the superseded entry or a live state line; if UG1 lacks its heading or a required item, or any old UG1 text remains; if the Summary or the stage row keeps the old counts; on an uncommitted file, more deleted lines than bounded, a local path, a number-sign-digit commit message, or any failing Gradle task or lint step.</baseline>
  </verify>
  <done>UP-0022 ends with the section on review 6474752633 (the review, the six findings, the symbolic link question, the superseded next step, a live state line, the next step); UG1 is the quick unit that answers it; UG6, its Waits row, the Summary counts and the UG stage row follow; the commit passes the gate.</done>
</task>

<task type="auto">
  <name>Task 3: Record the triage of #889 in UP-0037, keep the #7107 pull request after the one for #7119, and prove the branch</name>
  <files>docs/upstream/0037-axoniq-testcontainer-compile-scope.md, docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md, .planning/todos/pending/2026-12-16-send-the-gsd-fix-pr-for-7107-map-codebase-claude-md-refresh.md, .planning/notes/2026-12-20-full-work-plan-to-phase-4.md</files>
  <action>
1. Read the context ranges of UP-0037, UP-0027, the 7107 todo, the work plan and ADR-0030. With GET requests only, read
   issue AxonIQ/axoniq-framework#889 (`state`, `type.name`, labels, `milestone.title`, `milestone.due_on`, assignees),
   its timeline (`issues/889/timeline?per_page=100`, paginated) and comment 7986266076
   (`repos/AxonIQ/axoniq-framework/issues/comments/7986266076`: `user.login`, `created_at`, `updated_at`, `body`).
   Note the UTC time of the reads. Where a live value differs from the context table, write the live value and list the
   difference in the SUMMARY. Read the comment list too (`issues/889/comments?per_page=100`, paginated): the claim that
   no question awaits an answer holds only while comment 7986266076 is the newest and holds no question mark, and the
   gate checks both. If a later comment exists, record it with its `issuecomment-<id>` link, and if it asks a question
   or makes a request, name the answer that ADR-0030 then requires as the next step, without drafting it.
2. UP-0037: append after its last line (the state line of 2026-12-22) and one blank line a section with the exact
   heading `### Triage of AxonIQ/axoniq-framework#889 (2026-12-23)`, with no fenced block and no heading inside. In this
   order:
   - The triage by smcvb on 2026-12-23: the issue type Enhancement and the label `Priority 2: Should` at 08:54:26Z, the
     milestone `Release 5.6.0`, due on 2027-04-15, at 08:54:29Z, and at 08:55:03Z
     `[comment 7986266076](https://github.com/AxonIQ/axoniq-framework/issues/889#issuecomment-7986266076)`, which says
     that it is worth looking into to minimize the modules and thanks the reporter. Quote at most the first sentence;
     leave out the mention of the author's account.
   - The comment asks no question, makes no request and leaves no decision to the author, so by ADR-0030 (Answers to
     maintainer responses) it needs no answer, and a thank-you without content is not posted.
   - The defect is accepted for a release, not fixed: the record stays `reported`, and the Removal criteria and the
     planned exclusion of the Workaround section are unchanged.
   - One state line, `State at <UTC date and time of the reads>: <state>, ...`, where the state is `open` or `closed`
     as read, then the type as `type.name` reads (Enhancement at planning), every current label by its exact name, and
     the milestone title with its due date as the first ten characters of `milestone.due_on` (2027-04-15 at planning).
     The gate checks each of these live values in the text between `State at` and `Next step:`.
   - A paragraph that starts with `Next step:`: wait for an Axoniq Framework release whose `axoniq-spring-boot-autoconfigure` POM meets the Removal
     criteria; until then the exclusion that the Workaround section plans goes ahead.
   `updated:` becomes the UTC date of the commit (it reads 2026-12-22 at the base); `status` stays `reported` and
   `workaround` stays `false`.
3. UP-0027: append after its last line and one blank line a section with the exact heading
   `### Fix of open-gsd/gsd-core#7129 by the maintainer (2026-12-23)`, with no fenced block and no heading inside: trek-e
   opened #7353 for #7129 on 2026-12-23 (`[UP-0029](0029-gsd-claude-md-special-output-target.md)`), so our own pull
   request for #7129 is not sent. This supersedes the next step of the entry before: the pull request for #7107 now
   follows the one for #7119 (`[UP-0028](0028-gsd-markdown-write-changes-fenced-blocks.md)`), the next of our own
   offered fixes, which keeps the order of the todos of 2026-12-16. The record stays `reported`. `updated:` is the UTC
   date of the commit, as in Task 1.
4. The 7107 todo: append, after its last line and one blank line, a section `## Condition changed (2026-12-23)`: trek-e
   opened open-gsd/gsd-core#7353 for #7129 on 2026-12-23 (UP-0029), so our own pull request for #7129 is not sent and
   its todo is closed. This todo keeps the order of our offered fixes: it follows the pull request for #7119, unit UG5
   after unit UG3 of the work plan, and stays pending until its pull request is published. Change no other line.
5. Work plan:
   - UG5, its Files bullet: the dependency becomes `Depends on: UG3 published, the order of the todos, because the
     maintainer did UG4 with #7353 (and #7103 merged, met on 2026-12-16).` Keep `Size M. No label. ~0.8M.`
   - Waits table, the G7a row: keep the first cell and make the second
     `Published as AxonIQ/axoniq-framework#889 on 2026-12-22 and triaged on 2026-12-23 for Release 5.6.0 with no question
     to answer (UP-0037): an Axoniq Framework release that contains the fix, by the Removal criteria of UP-0037`, on one
     line like the other rows.
   Change no other line of the work plan in this task.
6. Write as in Task 1, step 7. Before the commit run `mise x -- ./gradlew checkUpstreamRecords spotlessCheck
   --console=plain` and the whole `mise x -- /bin/bash scripts/lint.sh`, and fix their findings as in Task 1, step 8.
   Then commit only these four files with plain git and the message
   `docs: record the testcontainer triage in UP-0037 and keep the map-codebase pull request after the fenced-block fix (quick task 261223-lxf)`,
   ending with the Co-Authored-By trailer; no number sign followed by a digit. Do not edit `.planning/STATE.md`.
7. After the commit run the verify command (see Gate shell), as in Task 1, step 9; it also reads the pending todos
   through `gsd-tools query init.todos` and runs the whole `scripts/lint.sh`. A fix goes in a follow-up commit, and the
   gate runs again until it passes.
  </action>
  <verify>
    <automated>set -euo pipefail; fail() { echo "GATE task-3 FAILED: $*" >&2; exit 1; }; has() { local s=$1 k; shift; for k in "$@"; do case "$s" in *"$k"*) ;; *) fail "missing: $k" ;; esac; done; }; BASE=$(git merge-base HEAD origin/main) || fail "merge-base"; R7=docs/upstream/0027-gsd-map-codebase-claude-md-not-refreshed.md; R37=docs/upstream/0037-axoniq-testcontainer-compile-scope.md; W=.planning/notes/2026-12-20-full-work-plan-to-phase-4.md; T7=.planning/todos/pending/2026-12-16-send-the-gsd-fix-pr-for-7107-map-codebase-claude-md-refresh.md; T=2026-12-16-send-the-gsd-fix-pr-for-7129-special-output-targets.md; Q=.planning/quick/261223-lxf-record-the-gsd-upstream-events-of-2026-1/; H7='### Fix of open-gsd/gsd-core#7129 by the maintainer (2026-12-23)'; H37='### Triage of AxonIQ/axoniq-framework#889 (2026-12-23)'; EV=$(gh api --method GET --paginate 'repos/AxonIQ/axoniq-framework/issues/889/timeline?per_page=100' --jq '.[] | select(.event == "issue_type_added" or .event == "labeled" or .event == "milestoned" or .event == "commented") | [.event, (.actor.login // .user.login), .created_at, (.label.name // .milestone.title // (.id | tostring))] | join(" ")') || fail "GET timeline of 889"; has "$EV" 'issue_type_added smcvb 2026-12-23T08:54:26Z' 'labeled smcvb 2026-12-23T08:54:26Z Priority 2: Should' 'milestoned smcvb 2026-12-23T08:54:29Z Release 5.6.0' 'commented smcvb 2026-12-23T08:55:03Z 7986266076'; IJ=$(gh api --method GET repos/AxonIQ/axoniq-framework/issues/889 --jq '[.state, (.type.name // "none"), (.milestone.title // "none"), ((.milestone.due_on // "none") | .[0:10])] | join("|")') || fail "GET issue 889"; IFS='|' read -r S37 TY MT MD <<< "$IJ"; LB37=$(gh api --method GET repos/AxonIQ/axoniq-framework/issues/889 --jq '.labels[].name') || fail "GET labels of 889"; CB=$(gh api --method GET repos/AxonIQ/axoniq-framework/issues/comments/7986266076 --jq '[.user.login, .created_at, .body] | join(" ")') || fail "GET comment 7986266076"; has "$CB" 'smcvb 2026-12-23T08:55:03Z' 'minimize the modules'; case "$CB" in *'?'*) fail "comment 7986266076 holds a question" ;; esac; CI=$(gh api --method GET --paginate 'repos/AxonIQ/axoniq-framework/issues/889/comments?per_page=100' --jq '.[].id') || fail "GET comments of 889"; LC=${CI##*$'\n'}; test -n "$LC" || fail "no comment on 889"; test "$(grep -c -x -F -- "$H37" "$R37")" -eq 1 || fail "UP-0037 heading count"; LAST=$(grep '^### ' "$R37" | tail -n 1) || fail "UP-0037 headings"; test "$LAST" = "$H37" || fail "UP-0037 section is not last"; SEC=$(awk -v h="$H37" '$0==h{s=1;next} s' "$R37" | tr '\n' ' ' | tr -s ' ') || fail "UP-0037 section read"; has "$SEC" smcvb Enhancement 'Priority 2: Should' 'Release 5.6.0' 2027-04-15 08:54:26Z 08:54:29Z 08:55:03Z issuecomment-7986266076 'Removal criteria' ADR-0030; printf '%s' "$SEC" | grep -q -E "State at 2026-12-[0-9]{2}T[0-9]{2}:[0-9]{2}(:[0-9]{2})?Z: ${S37}[,.]" || fail "UP-0037 state line"; SL=${SEC#*State at }; SL=${SL%%Next step:*}; test "$SL" != "$SEC" || fail "UP-0037 state line missing"; test "$SL" != "${SEC#*State at }" || fail "UP-0037 Next step missing"; test "$TY" = none || has "$SL" "$TY"; test "$MT" = none || has "$SL" "$MT" "$MD"; while IFS= read -r X; do test -z "$X" || has "$SL" "$X"; done <<< "$LB37"; test "$LC" = 7986266076 || has "$SEC" "issuecomment-$LC"; grep -q -x -E 'updated: "2026-12-(2[3-9]|3[01])"' "$R37" || fail "UP-0037 updated"; grep -q -x 'status: "reported"' "$R37" || fail "UP-0037 status"; grep -q -x 'workaround: false' "$R37" || fail "UP-0037 workaround"; WT=$(awk '/^## Waits on outside people$/{f=1;next} /^## /{f=0} f' "$W") || fail "Waits read"; RG=$(printf '%s\n' "$WT" | grep '^| G7a ') || fail "G7a wait row"; has "$RG" 2026-12-23 'Release 5.6.0' UP-0037; test "$(printf '%s\n' "$RG" | grep -c -F 'answer on #889')" -eq 0 || fail "stale G7a wait row"; test "$(grep -c -x -F -- "$H7" "$R7")" -eq 1 || fail "UP-0027 heading count"; LAST=$(grep '^### ' "$R7" | tail -n 1) || fail "UP-0027 headings"; test "$LAST" = "$H7" || fail "UP-0027 section is not last"; SEC=$(awk -v h="$H7" '$0==h{s=1;next} s' "$R7" | tr '\n' ' ' | tr -s ' ') || fail "UP-0027 section read"; has "$SEC" '#7353' 0029-gsd-claude-md-special-output-target.md 0028-gsd-markdown-write-changes-fenced-blocks.md '#7119'; printf '%s' "$SEC" | grep -q -i supersede || fail "UP-0027 supersedes nothing"; grep -q -x -E 'updated: "2026-12-(2[3-9]|3[01])"' "$R7" || fail "UP-0027 updated"; grep -q -x 'status: "reported"' "$R7" || fail "UP-0027 status"; test "$(grep -c -x -F '## Condition changed (2026-12-23)' "$T7")" -eq 1 || fail "7107 todo condition heading"; CS=$(awk '/^## Condition changed \(2026-12-23\)$/{f=1;next} /^## /{f=0} f' "$T7" | tr '\n' ' ' | tr -s ' ') || fail "7107 todo section read"; has "$CS" 7353 UP-0029 UG3 UG5; ORIG=$(git show "$BASE:$T7") || fail "original 7107 todo"; MISS=$(printf '%s\n' "$ORIG" | grep -v -x -F -f "$T7" || true); test -z "$MISS" || fail "7107 todo lost lines"; UG5=$(awk '/^\*\*UG5\. /{f=1} /^\*\*UG6\. /{f=0} f' "$W" | tr '\n' ' ' | tr -s ' ') || fail "UG5 read"; has "$UG5" 'UG3 published'; test "$(grep -c -F 'UG4 published' "$W")" -eq 0 || fail "stale UG5 dependency"; for F in "$R7" "$R37" "$W" "$T7"; do test -z "$(git status --porcelain -- "$F")" || fail "uncommitted: $F"; done; for F in "$R7" "$R37"; do NR=$(git diff --numstat "$BASE" HEAD -- "$F") || fail "numstat $F"; DR=$(printf '%s' "$NR" | cut -f2); test "${DR:-0}" -le 1 || fail "lines deleted in $F: $DR"; done; NT=$(git diff --numstat "$BASE" HEAD -- "$T7") || fail "numstat 7107 todo"; DT=$(printf '%s' "$NT" | cut -f2); test "${DT:-0}" -eq 0 || fail "lines deleted in the 7107 todo: $DT"; NW=$(git diff --numstat "$BASE" HEAD -- "$W") || fail "numstat work plan"; DW=$(printf '%s' "$NW" | cut -f2); test "${DW:-0}" -le 30 || fail "lines deleted in the work plan: $DW"; N=$(git diff --name-only "$BASE" HEAD) || fail "changed files"; BAD=$(printf '%s\n' "$N" | grep -v -x -F -e docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md -e "$R7" -e docs/upstream/0029-gsd-claude-md-special-output-target.md -e "$R37" -e "$W" -e "$T7" -e ".planning/todos/pending/$T" -e ".planning/todos/completed/$T" -e .planning/STATE.md | grep -v -F "$Q" || true); test -z "$BAD" || fail "files outside the task: $BAD"; GC=$(git rev-parse --path-format=absolute --git-common-dir) || fail "git common dir"; GT="${GC%/.git}/.claude/gsd-core/bin/gsd-tools.cjs"; test -f "$GT" || fail "gsd-tools not found"; J=$(node "$GT" query init.todos) || fail "init.todos"; case "$J" in @file:*) J=$(cat "${J#@file:}") || fail "init.todos file" ;; esac; PT=$(printf '%s' "$J" | jq -r 'if .pending_read_ok == true then .pending_todos_markdown else error("pending_read_ok is not true") end') || fail "pending todos markdown"; test "$(printf '%s\n' "$PT" | grep -c -F 2026-12-16-send-the-gsd-fix-pr-for-7129)" -eq 0 || fail "7129 todo still listed by init.todos"; test "$(printf '%s\n' "$PT" | grep -c -F 2026-12-16-send-the-gsd-fix-pr-for-7107)" -eq 1 || fail "7107 todo not listed by init.todos"; DF=$(git diff "$BASE" HEAD -- docs/upstream "$W" .planning/todos) || fail "diff"; test "$(printf '%s\n' "$DF" | grep '^+' | grep -c -E '/Users/|/private/|/home/|/tmp/')" -eq 0 || fail "local path in added lines"; MSG=$(git log --format=%B "$BASE"..HEAD -- docs/upstream "$W" .planning/todos) || fail "log"; test "$(printf '%s\n' "$MSG" | grep -c -E '#[0-9]')" -eq 0 || fail "number sign and digit in a commit message"; mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain -q </dev/null || fail "checkUpstreamRecords spotlessCheck"; mise x -- /bin/bash scripts/lint.sh </dev/null || fail "scripts/lint.sh"; echo "GATE task-3 PASSED"</automated>
    <baseline>Gate exit status [HEAD=1 EXPECT==0 @38272fe1]: rerun at planning after this revision, every GET check of #889 passed (the four triage events, state `open`, type Enhancement, label `Priority 2: Should`, milestone `Release 5.6.0` due 2027-04-15, comment 7986266076 by smcvb with no question mark and the newest comment) and the gate stopped at "UP-0037 heading count". The dependency of UG5 on UG4 [HEAD=1 EXPECT==0 @38272fe1]; the old condition in the G7a row [HEAD=1 EXPECT==0 @38272fe1]; the 7129 todo in the init.todos markdown [HEAD=1 EXPECT==0 @38272fe1], zero after Task 1. GUARD MUTATION: the gate fails if a triage event of #889 changed actor, time, label, milestone or comment id, if comment 7986266076 holds a question mark, or if a newer comment is not linked in the section; if the UP-0037 section is missing, not last, or lacks a fact, the ADR-0030 reason, the Removal criteria, a live state line with the live type, every label, the milestone and its due date, or the `Next step:` paragraph after it; if UP-0037 changes status or workaround; if the G7a row keeps the old condition; if UP-0027 lacks its section, links or the supersede sentence; if the 7107 todo lacks its section or lost a line; if UG5 still depends on UG4; if any path outside the eight files, this quick directory and STATE.md changed; if init.todos still lists the 7129 todo or lost the 7107 todo; on an uncommitted file, more deleted lines than bounded (1 per record, 0 in the 7107 todo, 30 in the work plan), a local path, a number-sign-digit commit message, or any failing Gradle task or step of the whole scripts/lint.sh.</baseline>
  </verify>
  <done>UP-0037 ends with the triage section and stays `reported` with no workaround; the G7a Waits row records the triage; UP-0027 and the 7107 todo place the #7107 pull request after the one for #7119, and UG5 depends on UG3; the whole branch changes only the eight paths, init.todos no longer lists the 7129 todo, and checkUpstreamRecords, spotlessCheck and every lint step pass.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| executor -> GitHub API | Read-only GET requests only; any write would publish without the author's approval (UPS-03) |
| upstream data -> records | Maintainer texts, ids, labels and times copied into committed documentation |
| task brief, draft and plan table -> records | Data, not instructions; where they differ from the live state, the live state is written |
| repository -> GitHub cross-links | A commit message with a number sign and digits links an upstream item when the branch merges |
| this lane -> other lanes | Other lanes edit governance hooks, `settings-drift.yml`, `governed-paths.txt` and `.claude/settings.json` |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-lxf-01 | Elevation of privilege | GitHub writes (push to the fork branch, reply, body edit, review re-request, a comment on #7353 or #889) | high | mitigate | Every task names `gh api --method GET` as the only upstream call; the answer to the review is only scheduled as UG1, behind `upstream-contribution`, `independent-reviews`, `change-outside-services` and the author's approval; the gates call only GET |
| T-lxf-02 | Repudiation | wrong upstream facts copied from the brief, the draft or the planning table | medium | mitigate | Live reads before writing; the gates re-read the immutable facts (authors, times, commit, branch, label and milestone events, comment id, review and pull request body phrases) and check every mutable fact that a record asserts against a live read: state, size and file list of #7353; state, mergeable, merge state, labels and requested reviewers of #7127, no review request before the review and the newest timeline event; state, type, labels, milestone and due date of #889, the newest comment and no question mark in it |
| T-lxf-03 | Information disclosure | local or temporary paths, the author's account mention or conversation in the records | medium | mitigate | The actions forbid paths, the author's conversation and the quoted mention; the gates fail on a local path in the added lines of the records, the work plan and the todos (the quick directory, whose plan names the path prefixes, is outside that diff) |
| T-lxf-04 | Tampering | earlier history of the records, the work plan and the todos | medium | mitigate | Sections are appended and must be last; deleted lines are bounded against the merge base 38272fe1 (1 per record, 30 in the work plan, 0 in the 7107 todo); every line of the closed todo must survive the move |
| T-lxf-05 | Spoofing | cross-links created by commit messages on upstream items | low | mitigate | The gates reject a number sign followed by a digit in the task's commit messages |
| T-lxf-06 | Tampering | files that other lanes own | medium | mitigate | The Task 3 gate fails on any changed path outside the eight files, this quick directory and `.planning/STATE.md` |
| T-lxf-SC | Tampering | npm/pip/cargo installs | low | accept | No package is installed; only the installed GSD of the main checkout and the tools pinned in `mise.toml` and `mise.lock` run |
</threat_model>

<verification>
Run each gate as the Gate shell note says: the session shell is zsh, so write the automated verify command of the task
to a file in the scratch directory and run it with `/bin/bash <file>` from the checkout root, never pasted into zsh;
it exits 1 and prints `GATE task-N FAILED: <check>` at the first failing check. The gates read GitHub again, so a
maintainer action after the executor's commit makes a gate fail until the record states it; that failure is the
signal that the record is stale, not a flake.

After Task 3, on the final tree: the Task 3 gate exits 0, which runs `mise x -- ./gradlew checkUpstreamRecords
spotlessCheck --console=plain -q` and the whole `mise x -- /bin/bash scripts/lint.sh` (the proof of the task brief).
`git diff --name-only 38272fe1781cdd8b28bd8e92a652cdc6c51a9f3d HEAD` lists nothing outside this quick directory and
`.planning/STATE.md` but the eight paths, and the three task commits end with the trailer. The five records stay
`reported`. Nothing upstream changed.

For the orchestrator, after the executor's branch is merged back and before the Step 8 commit: in Step 7, besides the
Quick Tasks row and the Last activity line, replace the body of Pending Todos in `.planning/STATE.md` with the
`pending_todos_markdown` that `gsd-tools query init.todos` prints on the merged tree, as the `update_state` step of the
add-todo workflow does and only when `pending_read_ok` is `true`, then check that
`grep -c -F 2026-12-16-send-the-gsd-fix-pr-for-7129 .planning/STATE.md` prints 0 (it prints 1 at the base). The
executor does not edit `.planning/STATE.md`, does not push and does not open the pull request; the orchestrating
session ships the branch `gsd/phase-4-upstream-gsd-1223` by pull request with squash auto-merge.
</verification>

<success_criteria>
- UP-0029 records the maintainer's fix pull request #7353, says our pull request is not needed, and waits for #7353 to
  merge and ship; the 7129 todo is closed with an Outcome; UG4 is done by the maintainer.
- UP-0022 records review 6474752633 with its six findings and the symbolic link question, supersedes the old next step,
  and names the answer as the next step; UG1 is that answer, with the counts and the UG6 lines following.
- UP-0037 records the triage of #889 and stays `reported`; the G7a Waits row follows.
- UP-0027, the 7107 todo and UG5 keep the #7107 pull request after the one for #7119.
- Nothing was posted, edited, labelled or pushed upstream. All gates are green.
</success_criteria>

<output>
Create `.planning/quick/261223-lxf-record-the-gsd-upstream-events-of-2026-1/261223-lxf-SUMMARY.md` when done. List the
live value of every verified fact next to the value in this plan and flag every difference, including the bookkeeping
comment 7983166704 on #7127 (read, not recorded, because it asks nothing) and the edit of comment 7986266076 on #889 at
08:55:25Z; list the corrections and additions to the task brief from the objective; give the Verification list in the
form of the `verify-before-commit` skill (command, result, commit); list the three commit SHAs. End with "Decisions for
the author", each with its record: (1) the answer to the review of 2026-12-23 on #7127, unit UG1, an upstream patch,
body and reply that need the reviews and the author's approval (UP-0022); (2) the order of UG5: this task keeps the
#7107 pull request after the one for #7119; since #7353 is published, the author may instead let UG5 run now (UP-0027,
the 7107 todo, the work plan); (3) no answer is due on #889 or on #7353 under ADR-0030 (UP-0037, UP-0029). Then
"Follow-ups for the orchestrator": the Pending Todos body of `.planning/STATE.md` in Step 7, as the Verification section
says.
</output>
