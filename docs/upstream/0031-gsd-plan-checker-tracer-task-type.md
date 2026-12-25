---
id: "UP-0031"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7162"]
reported: "2026-12-11"
updated: "2026-12-24"
---

# UP-0031: The GSD plan checker reports a `type="tracer"` task as an invalid task type

## Symptom

In `/gsd-quick --validate`, GSD 1.24.0, the planner leads every plan with a `type="tracer"` task, its default, and
`gsd-tools query verify.plan-structure` accepts the plan. The plan checker then raises a `task_completeness` warning
that `tracer` is not a valid task type and suggests `type="auto"`:

```text
**1. [task_completeness] Every task carries a type the executor dispatches (auto, checkpoint:*, tdd)**
- Plan: 261211-mho, Task 1
- Evidence: `<task type="tracer" tdd="true">`. `tracer` is not one of the valid types.
- Example fix (non-binding): `<task type="auto" tdd="true">`.
```

Seen on 2026-12-11 in three checks of tracer-first plans with the checker on `haiku`, the model that the `adaptive`
profile resolves for it: the first check of quick task 261211-k1a raised it, the first check of 261211-mho did not
mention the task type, and the second check of 261211-mho raised it.

The impact on this repository:

- The warning counts toward the quick workflow's revision loop. In 261211-mho it was one of two warnings left after the
  second check, so the workflow offered only "Force proceed" or "Abort".
- Following the suggested fix costs the plan its tracer feedback gate. In 261211-k1a the planner's revision changed
  the tracer to `type="auto"`, and the executor ran that task as `auto`, without the gate.

The product `gsd` is pinned by no version key that the dependency-update advisory matches.

## Minimal reproduction

1. In a project with GSD 1.24.0 installed locally for Claude Code, run `/gsd-quick --validate` with a task of several
   steps.
2. Task 1 of the plan has `type="tracer"`, and `node .claude/gsd-core/bin/gsd-tools.cjs query verify.plan-structure
<PLAN.md>` returns `valid: true` (for the plan of 261211-mho with the task types `tracer`, `auto`, `auto`).
3. The `gsd-plan-checker` response reports the warning above. The checker is a model, so it raises the warning in
   some checks and not in others.

## Root cause

The checker's list of task types predates the tracer type, which open-gsd/gsd-core pull request #2294 (issue #1945)
added to the planner and the executor without changing the checker. At `main`
`a2d97ec04071a9d309e0304f11ba23a0c27b2631` (the v1.24.0 release) and on `next` at
`25930f3c5f3c3aeea19e1df0ce53063bc017187b`:

- [`agents/gsd-plan-checker.md` line 846](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-plan-checker.md#L846):
  `valid task type (auto, checkpoint:*, tdd), auto tasks have files/action/verify/done`.
- [The "Required by task type" table, lines 158 to 163](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-plan-checker.md#L158-L163),
  has rows for `auto`, `checkpoint:*` and `tdd` only.
- The Pi-packaged checker has the same list and table
  ([`pi/package-agents/gsd-plan-checker.md` lines 150 to 164 and 835 to 847](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/pi/package-agents/gsd-plan-checker.md#L150-L164)).

The rest of GSD treats `tracer` as a valid type with the fields of `auto`:

- [`agents/gsd-planner.md` lines 252 to 274](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-planner.md#L252-L274):
  tracer-first is the default decomposition, with an opt-out.
- [`docs/reference/plan-md.md` line 216](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/docs/reference/plan-md.md#L216)
  lists the same task fields for `type="auto"` and `type="tracer"`.
- [`src/verify.cts` lines 1204 to 1205](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/src/verify.cts#L1204-L1205)
  gives a tracer task the requirements of an `auto` task, tested in
  [`tests/tracer-bullet.test.cjs` lines 385 to 426](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/tests/tracer-bullet.test.cjs#L385-L426).
- [`agents/gsd-executor.md` lines 161 to 166](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-executor.md#L161-L166)
  and [`gsd-core/workflows/execute-plan.md` line 239](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/gsd-core/workflows/execute-plan.md#L239)
  execute a tracer like `auto` and then run the tracer feedback gate before the expansion tasks; an `auto` task gets no
  such gate (line 238).
- [`gsd-core/workflows/quick/steps/plan-checker-loop.md` lines 165 to 171](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/gsd-core/workflows/quick/steps/plan-checker-loop.md#L165-L171)
  offer only "Force proceed" or "Abort" when issues remain after the second check.

## Workaround

None in code, and no file carries a marker. When the checker raises this warning, the orchestrating session keeps
`type="tracer"`; when it is the only reason left after the second check, it chooses "Force proceed" as the
`orchestrate-gsd` skill prescribes (`.claude/skills/orchestrate-gsd/SKILL.md`, section "Plan checker"), by the author's
decision of 2026-12-11, instead of asking for an approval each time.

## Removal criteria

Not applicable while there is no workaround in code. The record moved to `reported` on 2026-12-11, when the issue was
posted, and moves to `fixed-upstream` when a GSD release accepts `tracer` in the plan checker.

## How to verify removal

On the fixed release, `agents/gsd-plan-checker.md` lists `tracer` among the valid task types with the fields of `auto`,
and a `/gsd-quick --validate` run on a tracer-first plan gets no task-type warning.

## Prior reports

Search of 2026-12-11, GET requests only, over the issues and pull requests of `open-gsd/gsd-core`, with
`gh search issues` and `gh search prs` for `tracer plan-checker`, `type="tracer"`, `tracer task type`,
`plan checker valid task type` and `tracer checker`. Two reviews of the draft repeated the search with further queries
(`task_completeness`, `invalid task type`, `valid task type`, comment searches and pull requests into `next`) and found
nothing more. The checker text is the same in v1.24.0, on `main` and on `next`.

Result: no duplicate. Related reports:

- [#1945](https://github.com/open-gsd/gsd-core/issues/1945), closed: introduced tracer-first planning, fixed by pull
  request #2294, which did not change the checker.
- [#6595](https://github.com/open-gsd/gsd-core/issues/6595), open: asks the planner to check a tracer's assertions
  against later tasks. A different check.
- [#3299](https://github.com/open-gsd/gsd-core/issues/3299), closed, and pull request #3390: the tracer feedback gate
  honors `workflow.human_verify_mode`. Not the checker.

Reviews of 2026-12-11: an independent fresh agent and Codex (`gpt-6.2-sol`, reasoning effort high) reviewed a longer
draft that carried the analysis above. Both said to publish after fixes; their findings (wrong line numbers taken from
`next`, the wording of the 261211-k1a history and of the frequency, and missing evidence) are applied in this record.
The author then asked for a plain problem description instead of an analysis, and the draft below keeps only what a
user who hit the problem would write; the analysis stays in this record. The author approved that draft for publication
on 2026-12-11.

## Upstream issue draft

Target: `open-gsd/gsd-core`, created with `gh issue create`, the body writing out the fields of the Bug Report form
(`.github/ISSUE_TEMPLATE/bug_report.yml`) as `### <label>` sections, as in #7037.

Status on 2026-12-11: posted as [open-gsd/gsd-core#7162](https://github.com/open-gsd/gsd-core/issues/7162) at
11:33:43Z with `gh issue create`, after a repeated search right before posting found no new report. The title line
and the block below match the posted title and body, read back with
`gh issue view 7162 -R open-gsd/gsd-core --json title,body,labels` on 2026-12-11. Prettier writes the two checkboxes as
`[x]`, so the issue was posted from this block. A non-collaborator cannot set the form's `bug` label; the issue carried
the label `needs-triage`, added automatically.

Maintainer triage on 2026-12-12 ([comment](https://github.com/open-gsd/gsd-core/issues/7162#issuecomment-7653745350)),
which the comment marks as generated by AI during triage: the maintainer (trek-e) confirmed the bug. Read back on
2026-12-13 from the timeline of the issue, the comment came at 14:59:24Z and one second later, at 14:59:25Z, the
maintainer removed `needs-triage` and set `bug` and `confirmed-bug`. The triage did not re-run the checker agent. It
checked that the shipped validator (`gsd-tools verify plan-structure`) accepts a plan with a `tracer` task, so the
warning comes from the text the checker reads. Root cause as the comment gives it: the type list and the "Required by
task type" table in `agents/gsd-plan-checker.md` omit `tracer`, at line 846 (the valid-task-type check) and at lines 158
to 163 (the table). The list dates from `d44c7dcc9` (2026-02-07), and `tracer` became the planning default in
`315d94f6d` (2026-07-15, #1945), which updated the planner and the executor but not the checker. The comment rates the
blast radius low (one agent file), but notes that the false warning fires on most default plans. Desired behaviour in
the Agent Brief: the checker treats `tracer` as a valid task type with the fields of `auto` (files, action, verify,
done) and raises no type finding for it. Acceptance: a plan led by a tracer task, with or without `tdd="true"`, gets no
invalid-type finding; a tracer task without `<verify>` or `<done>` and a task with an unknown type are still flagged;
and a parity test fails when a task type that the plan reference documents as valid is missing from the checker's list.
The comment puts `verify plan-structure`, `checkpoint:*`, `--no-tracer` and the executor's tracer feedback gate out of
scope. It names the same two places as the Root cause section above and adds the history of the list and the parity
test; it does not mention the Pi-packaged copy of the checker that the Root cause section lists.

No answer in the issue is due under the ADR-0013 amendment of 2026-11-28, because the comment contains no question,
request or decision awaiting the author, and nothing was posted. The issue offered no pull request, so the next step is
the maintainers' fix. The record stays `reported`, because the lifecycle of ADR-0013 has no state for a confirmed bug
and moves it to `fixed-upstream` only when a released GSD version contains the fix. Until a release accepts `tracer` in
the plan checker, the practice of the Workaround section stays.

Title: bug(plan-checker): a `type="tracer"` task is reported as an invalid task type

````markdown
### Pre-submission checklist

- [x] I have searched existing issues and this bug has not already been reported

### GSD Version

1.24.0

### Runtime

Claude Code

### Operating System

macOS

### Node.js Version

v24.20.0

### Shell

/bin/zsh

### Installation Method

Updated from a previous version

### What happened?

When I ran `/gsd-quick --validate`, the planner started the plan with a `type="tracer"` task, and the plan checker flagged it as an invalid task type and suggested changing it to `type="auto"`. The checker's list of valid types seems not to include `tracer` yet ([`agents/gsd-plan-checker.md` line 846](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-plan-checker.md#L846)).

### What did you expect?

A tracer task passes the check as a valid task type.

### Steps to reproduce

1. Run `/gsd-quick --validate` with a task of several steps.
2. The plan's first task has `type="tracer"`.
3. The plan checker reports the warning below.

### Error output / logs

```shell
**1. [task_completeness] Every task carries a type the executor dispatches (auto, checkpoint:*, tdd)**
- Evidence: `<task type="tracer" tdd="true">`. `tracer` is not one of the valid types.
- Example fix (non-binding): `<task type="auto" tdd="true">`.
```

### GSD Configuration

_No response_

### GSD State (if relevant)

_No response_

### Runtime settings.json (if relevant)

_No response_

### How often does this happen?

Sometimes / intermittent

### Impact

Minor — Cosmetic or edge case

### Workaround (if any)

Keep the tracer and choose "Force proceed" if the warning is still there after the last check.

### Additional context

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

### Privacy Checklist

- [x] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary
````

### Fix pull request open-gsd/gsd-core#7359 from the maintainer (2026-12-23)

trek-e opened [#7359](https://github.com/open-gsd/gsd-core/pull/7359) for #7162 at 11:19:19Z on 2026-12-23, from
`fix/7162-plan-checker-tracer-type` into `next`. At +73/-11 in 6 files, it changes among others
`agents/gsd-plan-checker.md` and `pi/package-agents/gsd-plan-checker.md`, the two copies of the checker that the Root
cause section lists. Its body says "Fixes #7162".

Its body says what the change does:

- The checker's table and its type check list `tracer` with the required fields of `auto`.
- A tracer task without a verify or done field is still flagged, and so is an unknown type.
- Some wording elsewhere in the file is shorter to stay within the agent's size limit, with no rule changed.
- A test compares the checker's two lists with the task-type table of `docs/reference/plan-md.md`.

The root cause that it names is that the type reached the planner, the executor and the reference page but not the
checker, as in this record. Its body reports tests on Linux and no live run of the plan checker, which How to verify
removal includes.

This supersedes the next step of the triage entry of 2026-12-12, the maintainers' fix. The practice of the Workaround
section stays until the project runs a release that contains the fix.

State at 2026-12-24T07:57Z: open.

Next step: wait for #7359 to merge and for a GSD release that contains it, then run How to verify removal with that
release. The record then moves to `fixed-upstream`. The record stays `reported`.

### Merge of open-gsd/gsd-core#7359 (2026-12-24)

#7359 merged into `next` at 12:59:37Z as merge commit `1793832734`, and the closing reference closed #7162 as completed
at 12:59:38Z. This supersedes the next step of the entry before.

v1.25.0, the version that `governance/gsd-version` pins, does not contain it: the compare `v1.25.0...1793832734` reads
`ahead` by 131 commits. The practice of the Workaround section stays until the project runs a release that contains it.

State at 2026-12-24T15:10Z: merged.

Next step: wait for a GSD release that contains `1793832734`, then run How to verify removal with that release. The
record then moves to `fixed-upstream`. The record stays `reported`.
