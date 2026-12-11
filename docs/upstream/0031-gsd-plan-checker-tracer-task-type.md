---
id: "UP-0031"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7162"]
reported: "2026-12-11"
updated: "2026-12-11"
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
