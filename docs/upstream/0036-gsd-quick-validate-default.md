---
id: "UP-0036"
product: "gsd"
product-version: "1.25.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7297"]
reported: "2026-12-20"
updated: "2026-12-23"
---

# UP-0036: GSD has no project setting that runs `/gsd-quick` and `/gsd-quick-batch` with `--validate` by default

## Symptom

In GSD 1.25.0 a quick task gets the plan checker and the verifier only when the command line carries `--validate` (or
`--full` for `/gsd-quick`). No key of `.planning/config.json` turns them on for quick tasks: `workflow.plan_check` and
`workflow.verifier` apply to phases. A run started without the flag skips both checks, and the flag cannot be added
once the workflow runs.

The impact on this repository:

- Quick tasks that ran without the checks left loose ends that were found later by hand, and the verifier of a
  validated quick task catches such gaps while the task is open: in quick task 261220-ovo it found a rule restated in a
  second document instead of cited, closed by commit `e28d2bea`.
- So the Working Rule "Starting quick tasks" of `.claude/CLAUDE.md` requires `--validate` on every quick task and
  batch (quick task 261220-ovo, author decision of 2026-12-19). Only that written rule enforces it.
- GSD's own hints and routes name the command without the flag (`/gsd-fast` redirect, `/gsd-add-tests` follow-up,
  `/gsd-do` dispatch), so the orchestrating session must catch each omission and ask the author to restart the run
  (`.claude/skills/orchestrate-gsd/SKILL.md`, section "Starting a quick task or batch").

This is a missing feature, not a defect: upstream requires the checks to stay off by default (REQ-QUICK-03), so the
request is an opt-in setting. The product `gsd` is pinned by no version key that the dependency-update advisory
matches.

## Minimal reproduction

1. In a project with GSD 1.25.0 installed for Claude Code, set `workflow.plan_check` and `workflow.verifier` to `true`
   in `.planning/config.json` (their defaults).
2. Run `node .claude/gsd-core/bin/gsd-tools.cjs query init.quick "<task>"`, the call that `/gsd-quick` makes, without
   flags and with `--validate`, and the same for `query init.quick-batch`.
3. Without flags, `section_manifest.included` is `["worktree-pre-dispatch-commit"]` for the quick task and `[]` for the
   batch, so the workflows run neither the plan checker nor the verifier and write no `<id>-VERIFICATION.md`. With
   `--validate` it is `["plan-checker-loop", "worktree-pre-dispatch-commit", "quick-verification"]` and
   `["verification-wave"]`. Run on 2026-12-20 in a throwaway project with GSD 1.25.0.

## Root cause

The quick workflows read their modes from the arguments only. At the v1.25.0 tag
(`5365a9354b15c454167748b730aa17e7079d4d76`):

- [`src/init.cts` lines 1910 to 1915](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/src/init.cts#L1910-L1915):
  `cmdInitQuick` folds `--full` into `discuss`, `research` and `validate` and builds the section manifest from the
  options alone; no config key takes part. Same code on `next` at `f1da29a2b28bcb1defeb1ff72e6bdb327d94601d`, lines
  1786 to 1791. The installed copy is `.claude/gsd-core/bin/lib/init.cjs` lines 1634 to 1638.
- [`gsd-core/workflows/quick.md` line 34](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/gsd-core/workflows/quick.md#L34),
  [line 126](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/gsd-core/workflows/quick.md#L126),
  [line 371](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/gsd-core/workflows/quick.md#L371)
  and [line 632](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/gsd-core/workflows/quick.md#L632):
  `$VALIDATE_MODE` and `VALIDATE_PARAM` come from the arguments, and `plan-checker-loop` and `quick-verification` are
  gated on `flag:--validate`.
- [`src/quick-batch-dispatch.cts` line 85](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/src/quick-batch-dispatch.cts#L85)
  and [`gsd-core/workflows/quick-batch.md` line 184](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/gsd-core/workflows/quick-batch.md#L184):
  the batch reads `--validate` from its arguments and gates `verification-wave` on it.
- [`docs/FEATURES.md` line 548](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/docs/FEATURES.md#L548):
  REQ-QUICK-03, "System MUST skip research, plan checker, and verifier by default".
- [`docs/CONFIGURATION.md` lines 442 to 443](https://github.com/open-gsd/gsd-core/blob/5365a9354b15c454167748b730aa17e7079d4d76/docs/CONFIGURATION.md#L442-L443):
  `workflow.plan_check` and `workflow.verifier`, both about phases; the only quick key is `git.quick_branch_template`.
- Precedent for a config key paired with a per-run opt-out: `/gsd-plan-phase` has `workflow.research` and
  `--skip-research`. Its research question is asked whenever neither research flag is given, and the config key is read
  only under `--auto` (installed `.claude/gsd-core/workflows/plan-phase.md` lines 358 and 388), so the request borrows
  the pairing, not the question; asking is one of its alternatives. `review.default_reviewers` is no precedent for the
  merge: there explicit reviewer flags replace the configured list (`docs/CONFIGURATION.md` line 361 on `next`), while
  quick modes add up.

## Workaround

None in code, and no file carries a marker. The todo "Refuse a quick task started without validation"
(`.planning/todos/pending/2026-12-20-refuse-a-quick-task-started-without-validation.md`) plans a Claude Code hook that
refuses such a run. The Working Rule "Starting quick tasks" of `.claude/CLAUDE.md` requires
`--validate`, and the `orchestrate-gsd` skill (section "Starting a quick task or batch") has the session ask the author
to restart a run started without it.

## Removal criteria

Not applicable while there is no workaround in code. When a GSD release ships an opt-in setting with this effect, this
repository sets it in `.planning/config.json` and the Working Rule and the skill steps that only exist to catch a
missing flag go.

## How to verify removal

On the release with the setting, set it in `.planning/config.json` and run `gsd-tools query init.quick "<task>"` and
`gsd-tools query init.quick-batch` without flags: the section manifests include `plan-checker-loop`,
`quick-verification` and `verification-wave`.

## Prior reports

Search of 2026-12-20, GET requests only, paced at one request every 2.5 seconds.

- Issues and pull requests in every state, through the GitHub search API, of `open-gsd/gsd-core` and
  `gsd-build/get-shit-done`: `quick validate config`, `quick validate default`, `"--validate" default`,
  `quick plan_check`, `quick verifier default`, `quick config key flags`, `workflow.quick`, `quick_validate`,
  `default flags quick`, `quick always validate`, `quick checker verifier config`, `"--full" default config quick`; on
  `open-gsd/gsd-core` also `quick "plan checker" "by default"`, `quick validate in:comments config` and
  `quick-batch validate default`.
- Discussions, through the discussion search pages: `quick validate` and `quick config default` in `open-gsd/gsd-core`,
  `quick validate` in `gsd-build/get-shit-done` (archived).

Result: no existing request. Related items, none of which solves it:

- [#6178](https://github.com/open-gsd/gsd-core/issues/6178), open, and its increments #6533, #6534 and #6535: opt-in
  lifecycle hooks for quick tasks; they add capability steps, they do not turn on the built-in checks.
- [#6532](https://github.com/open-gsd/gsd-core/issues/6532), open, with pull request #6653 and the approved feature
  issue #7200: a batch stores its modes at create and reuses them on `--resume`; a setting would supply the stored mode.
- [#6943](https://github.com/open-gsd/gsd-core/issues/6943), open, with pull request #7070: `workflow.verifier: false`
  is ignored in execute-phase. Phases, not quick tasks.
- [#6530](https://github.com/open-gsd/gsd-core/issues/6530), open: `/gsd-quick resume <slug>` keeps the task's quick id;
  how a resume takes its modes stays with #6530 and #6532, and the request changes nothing about resuming.
- gsd-build/get-shit-done #1518 (merged pull request) introduced `--validate`.
- Discussion gsd-build/get-shit-done #726 is about routing bug reports at a human-verify checkpoint, not about quick
  defaults.

The search ran again right before publication on 2026-12-20 and found no duplicate.

## Upstream issue draft

Published on 2026-12-20 as [open-gsd/gsd-core#7297](https://github.com/open-gsd/gsd-core/issues/7297), with
`gh issue create`, the body writing out the fields of the Enhancement Proposal form (`.github/ISSUE_TEMPLATE/enhancement.yml`)
as `### <label>` sections; the form's labels `enhancement` and `needs-review` are left to the maintainers. CONTRIBUTING
puts a change of existing behavior without a new command, workflow or concept under Enhancement, which needs the label
`approved-enhancement` before any code. The form asks for a concrete approach and a complete scope, so the text works
out one mechanism as an example and lists the others as equal; the author decided that the text describes the problem
and the wanted behavior and insists on no mechanism, and that it requires a per-run opt-out. Five review rounds (fact
pass and reader pass by a fresh agent and by Codex) shaped it; the last round fixed two fact errors (resume, the
`/gsd-plan-phase` comparison) under the stopping rule agreed with the author. The published text:

Title: enhance(quick): let a project make `--validate` the default for `/gsd-quick` and `/gsd-quick-batch`

````markdown
### Pre-submission checklist

- [x] I have confirmed this improves existing behavior — it does not add a new command, workflow, or concept
- [x] I have searched existing issues and this enhancement has not already been proposed
- [x] I have read CONTRIBUTING.md and understand I must wait for `approved-enhancement` before writing any code
- [x] I can clearly describe the concrete benefit — not just "it would be nicer"

### What existing feature or behavior does this improve?

The `--validate` mode of `/gsd-quick` and `/gsd-quick-batch`

### Current behavior

A quick task gets the plan checker before execution and the verifier after it only from the flags of its own run: `--validate`, or `--full` on `/gsd-quick`. The project config cannot turn them on: `workflow.plan_check` and `workflow.verifier` apply to phases, and both quick commands take their modes from the command line only.

So the checks are easy to miss. I forget the flag, or the agent starts a quick task for me without it, or it follows one of GSD's own suggestions, such as `/gsd-fast` suggesting `/gsd-quick "{task description}"` for a larger task. Once the run has started without the flag, getting both checks means starting the task again.

### Proposed behavior

A project can turn validation on for quick tasks in `.planning/config.json`. Then:

- every new `/gsd-quick` task and every new `/gsd-quick-batch` run behaves as if `--validate` had been added to its flags: other mode flags such as `--research` add to it and do not replace it;
- one run can opt out with an explicit flag, for a change that really needs no checks; the opt-out removes only the validation that the project setting adds, so it is not combined with `--validate` or `--full`;
- the setting only decides the modes a new task or batch starts with; resuming keeps today's behavior;
- a project without the setting sees no change.

This is the pairing `/gsd-plan-phase` already has for research: a config key (`workflow.research`) and a per-run `--skip-research`.

For example, a list of default modes per command:

```json
{
  "workflow": {
    "quick_default_modes": ["validate"],
    "quick_batch_default_modes": ["validate"]
  }
}
```

With this config, `/gsd-quick "fix the login redirect"` runs the plan checker and the verifier, `/gsd-quick --research "..."` runs research and both checks, and a new opt-out flag, for example `/gsd-quick --skip-validate "fix a typo"`, skips the checks for that run. Each list takes the granular modes of its command: `discuss`, `research` and `validate` for `/gsd-quick` (`--full` is the shorthand for all three), `research` and `validate` for `/gsd-quick-batch`. I chose a list because one key per command covers all of its modes; any of the ideas under Alternatives considered would solve my problem as well, and the choice is yours.

### Reason and benefit

**Why the current behavior is a problem:** In my project, quick tasks that ran without the checks left loose ends that we found only later, by hand. With `--validate` the verifier finds such things while the task is still open; in one recent run it found a rule copied into a second document instead of referenced, and the task was fixed before it closed. So the project now asks for `--validate` on every quick task, and every run depends on someone remembering it.

**Concrete benefit:** The project decides once, and quick tasks are checked before they close.

### Scope of changes

For the example above:

- `gsd-core/workflows/quick.md`, `gsd-core/workflows/quick-batch.md`, `src/quick-batch-dispatch.cts`: merge the default modes with the flags of a new run and accept the opt-out flag
- `src/init.cts`: `init.quick` and `init.quick-batch` build their section manifests from the merged modes
- `commands/gsd/quick.md`, `commands/gsd/quick-batch.md`, `docs/COMMANDS.md`: the opt-out flag
- `gsd-core/bin/shared/config-schema.manifest.json`, `gsd-core/bin/shared/config-defaults.manifest.json`, `docs/CONFIGURATION.md`: the keys
- `docs/features/quick-mode.md` (REQ-QUICK-03), `docs/features/quick-batch.md`, `docs/how-to/handle-quick-and-fast-tasks.md`, `docs/how-to/batch-quick-tasks.md`
- tests: with the default set, both commands run the checks, also together with `--research`, and skip them with the opt-out flag; without the keys they behave as today
- a `.changeset/` fragment

### Breaking changes

None for projects without the setting. A project that turns it on gets on those runs the same completion rules as with an explicit `--validate`: a batch item completes only with a passing verification.

### Alternatives considered

Other ways a project could state it:

1. A boolean per mode, such as `workflow.quick_validate`, as `workflow.plan_chunked` is for `--chunked`. Each further mode that a project wants on by default would need its own key.
2. Asking, as `/gsd-plan-phase` asks about research when neither research flag is given: a run with no validation flag asks whether to validate. It keeps the choice conscious, at the cost of a question on every run.

Ruled out:

- Reusing `workflow.plan_check` and `workflow.verifier`: they are phase settings that default to true, so quick tasks of projects using the defaults would suddenly get the checks.
- A capability hook from the quick lifecycle hooks (#6178): hooks can add checks of their own, but I want the existing `--validate` checks.

### Area affected

Core workflow (init, plan, build, verify)

### Additional context

Related: #6530 and #6532 cover resuming a quick task and a batch, including which modes a resume uses. This proposal does not depend on them and changes nothing about resuming.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Maintainer decision on open-gsd/gsd-core#7297 (2026-12-22)

trek-e answered at 23:19:42Z on 2026-12-22 in
[comment 7971558266](https://github.com/open-gsd/gsd-core/issues/7297#issuecomment-7971558266), which the comment marks
as generated by AI during triage, opening "Maintainer decision (2026-12-22): approved, with a boolean key." At
23:19:48Z the issue lost `needs-triage` and got `enhancement` and `approved-enhancement`.

The decision:

- One boolean key, such as `workflow.quick_validate`, default off, for both `/gsd-quick` and `/gsd-quick-batch`. The
  list-valued keys of the example in the issue are not used.
- A per-run flag removes only the validation that the setting adds.
- Explicit mode flags add to the default, resuming keeps today's behavior, and a project without the key sees no change.

The issue described the problem and named a mechanism only as an example. The decision picks one boolean key and drops
the list-valued keys, and the per-run opt-out that the author required is part of it. The name of the key is an example,
so the name in the merged pull request counts, and "How to verify removal" keeps its meaning.

By ADR-0030 (Answer to an approach suggestion) the answer to the decision is the prepared pull request, not a comment.
Next step: our pull request that implements the decision, through `upstream-contribution`, `writing-for-readers`, the
reviews of `independent-reviews`, a local CodeRabbit review and the author's approval before publication. Before
publication, check the overlap with the open pull requests
[#6653](https://github.com/open-gsd/gsd-core/pull/6653) (stored quick-batch modes; it changes
`gsd-core/workflows/quick-batch.md` and `src/init.cts`) and
[#7070](https://github.com/open-gsd/gsd-core/pull/7070) (`src/init.cts`). The record stays `reported` until a GSD
release ships the setting; then its Removal criteria apply.

State at 2026-12-23T02:23Z: #7297 is open, labeled `enhancement` and `approved-enhancement`.
