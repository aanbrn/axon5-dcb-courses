---
phase: quick-261214-nzr
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - docs/tooling.md
  - .planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md
files_deleted:
  - .planning/todos/pending/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md
autonomous: true

must_haves:
  truths:
    - "The reader-pass command block of docs/tooling.md \"Reviews\" runs `claude -p` with `--model opus`, and no line of docs/tooling.md names the Sonnet alias in a `--model` option any more"
    - "The `claude -p` call of the reader pass, with the flags of the documented command and the alias read from docs/tooling.md (`opus`), was run from an empty directory and answered; the sentence that records the commands' runs (Claude Code 2.1.346 and codex-cli 0.177.1 on 2026-12-12) also records this run with the Claude Code version that `claude --version` printed and the date of the run"
    - "docs/tooling.md \"Reviews\" has a paragraph led by `**Which Claude model.**` that says the fresh-agent fact passes (Agent calls with `model: \"opus\"`) and reader passes (`claude -p --model opus`) run on Claude Opus by default and on Claude Fable only when the author asks for it, gives the reason (the UP-0035 review stage of quick task 261214-ad2 on 2026-12-14: three rounds, about 130,000 to 180,000 tokens per fact pass, usage limits hit too hard) and says why Opus and Codex stay the independent pair"
    - "The skills upstream-contribution, writing-for-readers and orchestrate-gsd, the templates under docs/templates/ and the ADRs name no Claude model, and no GSD template in the main checkout's `.claude/gsd-core/templates` holds a review brief or names the model of a review pass (checked, nothing to align); the todo outcome says so and names the historical quick-task briefs that name a model as left unchanged"
    - "The todo sits under `.planning/todos/completed/` with `status: completed`, a `completed:` date and an `## Outcome (<that date>)` section whose first sentence answers the todo; the commit that closes it records the pending file as deleted (`D` in `git show --name-status --no-renames`)"
    - "`mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain` and `mise x -- scripts/lint.sh` pass on the committed content"
  artifacts:
    - path: "docs/tooling.md"
      provides: "The model rule of the fresh-agent reviews and the reader-pass command on Opus"
      contains: "**Which Claude model.**"
    - path: ".planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md"
      provides: "The closed todo with the outcome of the change and of the model-name check"
      contains: "## Outcome ("
  key_links:
    - from: ".claude/skills/writing-for-readers/SKILL.md"
      to: "docs/tooling.md"
      via: "the section \"Reader pass in the reviews\" sends the reader to docs/tooling.md \"Reviews\" for the commands, whose `claude -p` line now sets `--model opus`"
    - from: ".claude/skills/upstream-contribution/SKILL.md"
      to: "docs/tooling.md"
      via: "the review-brief guidance under \"Writing the text\" names docs/tooling.md \"Reviews\", where the `**Which Claude model.**` paragraph holds the model rule"
    - from: ".planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md"
      to: "docs/tooling.md"
      via: "the Outcome section names the section \"Reviews\" and the changed reader-pass command"
---

<objective>
Do the todo `.planning/todos/pending/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md`: record in
docs/tooling.md, section "Reviews", that the fresh-agent review passes (the fact passes, run as Agent calls, and the
reader passes, run through `claude -p`) run on Claude Opus by default and on Claude Fable only when the author asks for
it; move the reader-pass command to the Opus alias and prove the changed command runs; check that no skill, template or
ADR names a Claude model of its own; close the todo with an outcome.

Purpose: in the UP-0035 review stage (quick task 261214-ad2, 2026-12-14) the fresh-agent passes ran on Fable. Each fact
pass took about 130,000 to 180,000 tokens over three rounds, and the author found that this hit the usage limits too
hard. Fable found the design-level problems and Codex found the task-level override cases that Fable missed, so Opus and
Codex stay the independent pair at a lower cost. The rule exists only as an auto-memory today; this plan puts it into
the repository, where reviews are run from.

Output: the changed section "Reviews" of docs/tooling.md and the closed todo under `.planning/todos/completed/`.

Out of scope: the auto-memory `fresh-agent-reviews-on-opus` (the next knowledge reconciliation routes it, per the
todo; the executor never edits memory files), the historical review briefs and plans of earlier quick tasks (records of
their own runs), `.planning/STATE.md` (the batch orchestrator updates it, and quick task 261214-nzt edits it in the same
batch), and `.claude/skills/writing-for-readers/SKILL.md` (quick task 261214-nzs edits it in the same batch; this plan
only reads it).
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/todos/pending/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md
@.claude/skills/writing-for-readers/SKILL.md
@.claude/skills/upstream-contribution/SKILL.md
@.claude/skills/verify-touched-modules/SKILL.md

Read docs/tooling.md from the heading `## Reviews` (line 616 at planning time) to the heading `## Knowledge
reconciliation` (line 729); that is the whole section this plan changes. Facts gathered at planning time (HEAD c78062c3):

- The reader-pass block (lines 696 to 704) starts `claude -p --safe-mode --tools "" --no-session-persistence` with the
  Sonnet alias as its `--model` value on line 701. It is the only `--model` option of a Claude command in the repository
  outside `.planning/`.
- Line 709 ends with the sentence "Both commands were run with Claude Code 2.1.346 and codex-cli 0.177.1 on 2026-12-12."
- `claude --help` of Claude Code 2.1.346 lists `fable`, `opus` and `sonnet` as aliases of `--model`.
- The paragraph `**Why Codex.**` (line 634) says Codex is a model of another family; the paragraph `**The reader pass.**`
  (line 691) introduces the commands.
- `git grep -niE '\b(sonnet|opus|fable|haiku)\b' -- .claude/skills docs/templates docs/adr` finds nothing. The only
  `--model` there is the Codex model in docs/adr/0004-gsd-configuration.md line 433. The skills upstream-contribution
  (lines 18, 38, 47, 107) and writing-for-readers (lines 15, 99) send the reader to docs/tooling.md "Reviews" for the
  commands and name no model.
- The GSD templates live in `.claude/gsd-core/templates/` of the main checkout: an installed GSD 1.24.0 release that
  `.gitignore` excludes, so `git grep` does not see it and a linked worktree has no copy. There,
  `grep -rniE '\b(sonnet|opus|fable|haiku)\b' .claude/gsd-core/templates` finds one line, `- Model mix: {X}% opus, {Y}%
  sonnet, {Z}% haiku` in `retrospective.md` (a cost field of the milestone retrospective), and no template holds a
  review brief; the one "fresh agent" in `planner-subagent-prompt.md` is GSD's planner continuation, not a review. The
  repository never edits that directory.
- `.planning/quick/261214-ad2-prepare-an-upstream-contribution-to-dete/REVIEW-BRIEF.md` (lines 637 to 639) ran its
  fresh-agent passes on Fable, and several earlier quick-task and phase plans name the Sonnet alias for the removed
  reader-test harness. They are records of past runs and stay as they are.
- docs/tooling.md is not a governed path. Prettier formats it with `proseWrap: preserve`, so new prose is wrapped by hand
  at 120 columns like the text around it. Vale lints it (Google style, British spelling, no serial comma, ISO dates,
  "for example" instead of the Latin abbreviation, no first person).
- docs/upstream/0033-gsd-commit-drops-file-deletion.md: sessions here close a todo through `todo complete` and commit the
  removal of the pending file with plain git, because a commit scoped with `--files` leaves a staged removal out.
</context>

<tasks>

<task type="tracer">
  <name>Task 1: End-to-end "the reader pass runs on Opus": change the documented command and run it</name>
  <files>docs/tooling.md</files>
  <precondition>`claude --version` exits 0 in the executor's shell (it printed `2.1.346 (Claude Code)` at planning time, and the executors of plan 03-30 and quick task 261201-hgj ran `claude -p` from a worktree).</precondition>
  <action>
In the reader-pass block of docs/tooling.md "Reviews" (the fenced bash block after the paragraph `**The reader pass.**`),
change the model alias of the `claude -p` line from the Sonnet alias to `opus`, so that the option reads `--model opus`.
Change nothing else in the block: the flags `--safe-mode --tools "" --no-session-persistence`, the empty working
directory and the Codex command stay as they are.

Prove the changed command form end to end. Run `claude --version` and keep its output. Create an empty directory with
`mktemp -d` (no `git init` is needed for this probe, which keeps git out of the compound command in the worktree), and
from it run the `claude -p` call with exactly the flags of the documented line, `--model opus`, the prompt "Reply with
the single word OK." and standard input from /dev/null. It must answer OK. Only that one sentence leaves the machine, no
repository content. If the call fails for any reason (authentication, sandbox, an unknown alias), stop and report the
task as blocked with the output; never record a run that did not happen.

After the run answers, extend the sentence "Both commands were run with Claude Code 2.1.346 and codex-cli 0.177.1 on
2026-12-12." so that it also records this run: and the Claude command again with `--model opus` on Claude Code
<the version that `claude --version` printed> on <the date of the run, 2026-12-14 at planning time>. Keep the paragraph
wrapped at 120 columns. The last gate of the verify block repeats the probe with the alias it reads from the changed
line, so it proves the documented command, not a copy of it.
  </action>
  <verify>
    <automated>grep -v '^#' docs/tooling.md | grep -c -- '--model sonnet' # [HEAD=1 EXPECT==0 @c78062c3]; grep -c 'and the Claude command again with `--model opus` on Claude Code' docs/tooling.md # [HEAD=0 EXPECT==1 @c78062c3]; M=$(grep -oE -- '--no-session-persistence --model [a-z]+' docs/tooling.md | awk '{print $NF}') && test "$M" = opus && P=$(mktemp -d) && (cd "$P" && claude -p --safe-mode --tools "" --no-session-persistence --model "$M" "Reply with the single word OK." </dev/null) | grep -c 'OK' # [HEAD=error:1 EXPECT>=1 @c78062c3]</automated>
  </verify>
  <done>The reader-pass block runs `claude -p` with `--model opus`; the last gate reads that alias from docs/tooling.md itself and runs the documented flags with it from an empty directory, and the answer contains OK; the run sentence records that run with the printed Claude Code version and the date of the run. Committed.</done>
</task>

<task type="auto">
  <name>Task 2: State the model rule of the fresh-agent reviews in docs/tooling.md "Reviews"</name>
  <files>docs/tooling.md</files>
  <action>
Insert one paragraph led by `**Which Claude model.**` directly after the paragraph `**Why Codex.**` of docs/tooling.md
"Reviews", so that it follows the question of which models review. Write it for a contributor who knows the fresh agent
and Codex from the bullets above it, from what they know to what is new, per the writing-for-readers skill (read its
"Check before showing a draft" and apply the questions to the paragraph). It says, in this order:

- The fresh agent runs on Claude Opus by default: the fact passes are Agent calls with `model: "opus"`, and the reader
  passes run `claude -p` with `--model opus` (the commands under "The reader pass" below). It runs on Claude Fable
  (`fable`) only when the author asks for it.
- Why: in the review stage of UP-0035 (quick task 261214-ad2, 2026-12-14) the fresh-agent passes ran on Fable. Each fact
  pass took about 130,000 to 180,000 tokens, there were three rounds, and together they hit the usage limits too hard.
- Why that loses no independence: on those reviews Fable found the design-level problems and Codex found the task-level
  cases that Fable missed, and the second view comes from Codex, a model of another family (the paragraph above), so
  Opus and Codex stay the independent pair at a lower cost.
- Where the rule lives: the review briefs in the skills `writing-for-readers` and `upstream-contribution` name no model
  and send the reader to this section, so a change of the model is made here.

Keep it to the facts of the todo; do not add rules that the todo does not state (no model for Codex, which the paragraph
`**Setup.**` already pins, and no model for GSD's own agents). Write British English without contractions, first person
or a serial comma, ISO dates, and wrap at 120 columns. Run `mise x -- ./gradlew spotlessApply --console=plain` if
spotlessCheck reports a formatting difference.
  </action>
  <verify>
    <automated>grep -c '^\*\*Which Claude model\.\*\*' docs/tooling.md # [HEAD=0 EXPECT==1 @c78062c3]; grep -v '^#' docs/tooling.md | grep -cF 'model: "opus"' # [HEAD=0 EXPECT>=1 @c78062c3]; grep -v '^#' docs/tooling.md | grep -ciE '\bfable\b' # [HEAD=0 EXPECT>=1 @c78062c3]; mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain && mise x -- scripts/lint.sh vale typos editorconfig latin-script</automated>
  </verify>
  <done>docs/tooling.md "Reviews" has the `**Which Claude model.**` paragraph after `**Why Codex.**` with the default, the Fable exception, the reason with its numbers and source, the independence argument and the place of the rule; checkToolingInventory, spotlessCheck and the Vale, typos, editorconfig and latin-script lint steps pass. Committed.</done>
</task>

<task type="auto">
  <name>Task 3: Check the skills, templates and ADRs for a model name and close the todo with an outcome</name>
  <files>.planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md, .planning/todos/pending/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md</files>
  <action>
Repeat the model-name check on the current tree: `git grep -niE '\b(sonnet|opus|fable|haiku)\b|--model ' -- .claude/skills docs/templates docs/adr`.
At planning time its only hit was the Codex model in docs/adr/0004-gsd-configuration.md (line 433). If a Claude model
name now appears in a skill, a template or an ADR (for example added by a sibling task of the batch), stop and report it
instead of editing that file, because the sibling owns it. Otherwise nothing needs aligning.

Check the GSD templates too, which the todo means by "any planning template". They sit in `.claude/gsd-core/templates/`
of the main checkout, which `.gitignore` excludes, so `git grep` does not see them and the worktree has no copy. Run
`git rev-parse --path-format=absolute --git-common-dir` as a git command on its own; the main checkout is the parent of
the directory it prints. Then run `grep -rniE '\b(sonnet|opus|fable|haiku)\b|fresh[- ]agent|review.?brief'` on
`<main checkout>/.claude/gsd-core/templates`, read-only. At planning time it found the `Model mix` line of
`retrospective.md` (a cost field of the milestone retrospective) and the planner continuation "spawn fresh agent" of
`planner-subagent-prompt.md`; neither is a review brief or names the model of a review pass. If a GSD template now holds
a review brief that names a model, stop and report it. Never edit `.claude/gsd-core`: it is the installed GSD release.

Close the todo with the GSD verb, from the worktree root, with the launcher of gsd-run-resolver.md:
`gsd_run query todo.complete 2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md`. It moves the file to
`.planning/todos/completed/` and sets `completed:` and `status: completed`. Check with `git status --short` that the move
happened in the worktree and that the main checkout is untouched.

Append `## Outcome (<date>)` to the completed todo, with the same date as its `completed:` key (2026-12-14 at planning
time). Its first sentence answers the todo: docs/tooling.md "Reviews" now says that the fresh-agent fact and reader passes
run on Opus by default and on Fable only when the author asks, and the reader-pass command uses `--model opus`. Then
short bullets:

- The probe of Task 1: the documented `claude -p` flags with `--model opus` answered from an empty directory on Claude
  Code <version> on <date>, and the run sentence of the section records it.
- The check, with the words "name no Claude model" verbatim: the skills `upstream-contribution`, `writing-for-readers`
  and `orchestrate-gsd`, the templates under `docs/templates/` and the ADRs name no Claude model; the skills send the
  reader to "Reviews", so nothing was aligned there.
- The GSD templates, naming `.claude/gsd-core/templates` verbatim: none holds a review brief or names the model of a
  review pass; the only model names are the `Model mix` cost field of `retrospective.md`, and the directory is the
  installed GSD release, which the repository does not edit.
- Left unchanged on purpose: the review brief of quick task 261214-ad2, which ran the passes on Fable, and the earlier
  plans that named the Sonnet alias for the removed reader-test harness, because they record past runs.
- The auto-memory `fresh-agent-reviews-on-opus` now duplicates a repository rule; the next knowledge reconciliation
  routes it, as the todo says.
- Done by quick task 261214-nzr.

Commit the closing with plain git, one git command per call (the worktree sandbox refuses compound git commands): stage
the completed file with `git add`, stage the removal of the pending path with `git add -A` on that path, then
`git commit`. Do not use `gsd_run query commit --files` for this commit, because it leaves the staged removal out
(UP-0033). Then, as a git command on its own, run
`git show --name-status --no-renames --format= HEAD -- .planning/todos/pending/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md`:
it must print exactly one line, starting with `D`. Then run `mise x -- scripts/lint.sh` on the committed tree.
  </action>
  <verify>
    <automated>test ! -e .planning/todos/pending/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md && grep -c -E '^(status: completed|completed: [0-9]{4}-[0-9]{2}-[0-9]{2}|## Outcome \([0-9]{4}-[0-9]{2}-[0-9]{2}\))$' .planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md # [HEAD=error:1 EXPECT==3 @c78062c3]; grep -c 'name no Claude model' .planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md # [HEAD=error:2 EXPECT==1 @c78062c3]; grep -cF '.claude/gsd-core/templates' .planning/todos/completed/2026-12-14-run-fresh-agent-reviews-on-opus-by-default.md # [HEAD=error:2 EXPECT>=1 @c78062c3]; mise x -- scripts/lint.sh</automated>
  </verify>
  <done>The todo is under `.planning/todos/completed/` with `status: completed`, a `completed:` date and an `## Outcome (<date>)` section that answers the todo, reports the probe and the check (with "name no Claude model") and names what stays unchanged; the pending file is gone; the standalone `git show --name-status --no-renames --format= HEAD -- <pending path>` prints one `D` line; the model-name check over `.claude/skills`, `docs/templates` and `docs/adr` found no Claude model, the check of the main checkout's `.claude/gsd-core/templates` found no review brief that names a model, and the outcome reports both; the full lint passes on the committed tree.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| executor shell to the Claude API | The Task 1 probe sends one prompt to Anthropic through `claude -p` |
| worktree to the main checkout | `todo complete` and the git commands must change only the executor's worktree |
| documentation and todo text to the public repository | docs/tooling.md and the closed todo become public on merge |

## STRIDE Threat Register

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-261214-nzr-01 | Information disclosure | Task 1 `claude -p` probe | low | mitigate | The probe runs from an empty `mktemp -d` directory with `--safe-mode --tools ""` and `--no-session-persistence`, so it reads no repository file, loads no `CLAUDE.md`, skill or MCP server and keeps no session; its only input is the fixed sentence "Reply with the single word OK." |
| T-261214-nzr-02 | Information disclosure | docs/tooling.md paragraph and the todo outcome | low | mitigate | The text names model aliases, a Claude Code version, token counts and quick-task ids only: no local path, user name, e-mail address or token; the Vale, typos and latin-script lint steps and the full `scripts/lint.sh` (gitleaks runs in the pre-commit hook) check the committed text |
| T-261214-nzr-03 | Tampering | `todo complete` and the closing commit | medium | mitigate | Run from the worktree root; `git status --short` confirms the move in the worktree; the removal is staged with `git add -A` on the pending path and committed with plain git, and `git show --name-status --no-renames HEAD` must list it as `D` (UP-0033) |
| T-261214-nzr-04 | Repudiation | the run sentence in docs/tooling.md | low | mitigate | The sentence records the Opus run only after the probe answered, with the version that `claude --version` printed; a failed probe stops the task as blocked instead of recording a run |
| T-261214-nzr-SC | Tampering | npm/pip/cargo installs | low | accept | This plan installs no package; it uses the installed Claude Code, GSD, git and mise tools |
</threat_model>

<verification>
- `grep -v '^#' docs/tooling.md | grep -c -- '--model opus'` is at least 1 and the same count for the Sonnet alias is 0.
- `grep -c '^\*\*Which Claude model\.\*\*' docs/tooling.md` is 1, and the paragraph sits directly after `**Why Codex.**`.
- The probe of Task 1, run with the alias read from the changed line, answered OK, and the run sentence names the
  printed Claude Code version and the date of the run.
- The model-name check over `.claude/skills`, `docs/templates` and `docs/adr` finds no Claude model, and the read-only
  check of the main checkout's `.claude/gsd-core/templates` finds no review brief that names a model.
- The todo is closed with `status: completed`, a `completed:` date and `## Outcome (<that date>)`; the closing commit
  lists the pending path as `D`.
- `mise x -- ./gradlew checkToolingInventory spotlessCheck --console=plain` and `mise x -- scripts/lint.sh` pass on the
  committed content. No Kotlin or Gradle file changes, so Qodana does not run (verify-touched-modules, section 3).
</verification>

<success_criteria>
- A contributor who opens docs/tooling.md "Reviews" learns which Claude model the fresh agent uses, when Fable is used
  instead, why, and that this section is the place to change it.
- The documented reader-pass command runs on Opus and was run in that form.
- No skill, template or ADR contradicts the rule, and the todo is closed with an outcome that says what changed, what was
  checked and what stays.
</success_criteria>

<output>
Create `.planning/quick/261214-nzr-do-the-todo-planning-todos-pending-2026-12-14-run-fresh-agen/261214-nzr-SUMMARY.md` when done
</output>
