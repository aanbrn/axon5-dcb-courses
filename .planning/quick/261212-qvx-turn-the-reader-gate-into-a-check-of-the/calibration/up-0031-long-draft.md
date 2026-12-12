bug(plan-checker): a `type="tracer"` task is reported as an invalid task type

### Pre-submission checklist

- [X] I have searched existing issues and this bug has not already been reported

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

I ran `/gsd-quick --validate` on a three-step task. The planner led the plan with a `type="tracer"` task, its default for every plan ([`agents/gsd-planner.md` lines 252 to 274](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-planner.md#L252-L274)), and `gsd-tools query verify.plan-structure` returned valid with the task types `tracer`, `auto`, `auto`. The plan checker then raised a `task_completeness` warning that `tracer` is not a valid task type, with the fix `<task type="auto" tdd="true">`. The quick workflow counts checker warnings toward its revision loop and offers only "Force proceed" or "Abort" when warnings remain after the second check ([`plan-checker-loop.md` lines 165 to 171](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/gsd-core/workflows/quick/steps/plan-checker-loop.md#L165-L171)). In my run this warning was one of the two left after the second check.

The checker's list of task types predates the tracer type, which #2294 added without touching the checker:

- [`agents/gsd-plan-checker.md` line 846](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-plan-checker.md#L846): "valid task type (auto, checkpoint:*, tdd), auto tasks have files/action/verify/done".
- [The "Required by task type" table (lines 158 to 163)](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-plan-checker.md#L158-L163) has rows for `auto`, `checkpoint:*` and `tdd` only.
- The Pi-packaged checker has the same list and table ([`pi/package-agents/gsd-plan-checker.md` lines 150 to 164 and 835 to 847](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/pi/package-agents/gsd-plan-checker.md#L150-L164)).

The rest of GSD treats `tracer` as a valid type with the fields of `auto`:

- [`docs/reference/plan-md.md` line 216](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/docs/reference/plan-md.md#L216) lists the same task fields for `auto` and `tracer`.
- [`src/verify.cts` lines 1204 to 1205](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/src/verify.cts#L1204-L1205) gives a tracer task the requirements of an `auto` task, and [`tests/tracer-bullet.test.cjs` lines 385 to 426](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/tests/tracer-bullet.test.cjs#L385-L426) test that.
- [`agents/gsd-executor.md` lines 161 to 166](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/agents/gsd-executor.md#L161-L166) and [`gsd-core/workflows/execute-plan.md` line 239](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/gsd-core/workflows/execute-plan.md#L239) execute it like `auto` and then run the tracer feedback gate before the expansion tasks.

So the suggested fix costs the plan its tracer feedback gate: an `auto` task is executed without it. In an earlier quick task the same warning led the planner's revision to change the tracer to `type="auto"`, and the executor ran that task as `auto`.

### What did you expect?

The checker applies the same task-completeness checks to `tracer` as to `auto` (files, action, verify, done), so a complete tracer task passes with `type="tracer"` intact and an incomplete one still gets a finding.

### Steps to reproduce

1. In a Claude Code project with GSD 1.24.0 installed locally, run `/gsd-quick --validate` with a task of several steps.
2. Check that Task 1 of the generated plan has `type="tracer"`, and run `node .claude/gsd-core/bin/gsd-tools.cjs query verify.plan-structure <path to the PLAN.md>`: it returns `valid: true`.
3. Read the `gsd-plan-checker` response: it reports the warning below.

### Error output / logs

```shell
**1. [task_completeness] Every task carries a type the executor dispatches (auto, checkpoint:*, tdd)**
- Plan: 261211-mho, Task 1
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

Moderate — Feature is broken but I have a workaround

### Workaround (if any)

Keep the tracer and choose "Force proceed" when the checker's last iteration leaves this warning.

### Additional context

The checker ran on `haiku`, the model that the `adaptive` profile resolves for it. It raised this warning in two of the three checks of tracer-first plans I ran, and did not mention the task type in the third.

The checker omits `tracer` in v1.24.0, on `main` at `a2d97ec040` (the links above) and on `next` at `25930f3c5`. Related, but not this defect: #1945 introduced tracer-first planning, #6595 proposes checking a tracer's assertions against later tasks, and #3299 led to #3390, which made the tracer gate honor `workflow.human_verify_mode`.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

### Privacy Checklist

- [X] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary
