---
id: "UP-0036"
product: "gsd"
product-version: "1.25.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7297", "https://github.com/open-gsd/gsd-core/pull/7675"]
reported: "2026-12-20"
updated: "2026-12-31"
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

The search ran again on 2026-12-26 before the code was written, with GET requests: `quick validate default`,
`"skip-validate"` and `7297` on `open-gsd/gsd-core`, issues and pull requests in every state. It found no other request
for the default and no pull request for #7297. The search before the texts went to the author, later on the same day and
with `quick_validate` added, had the same result.

## Contract

The contract of the change for open-gsd/gsd-core#7297. The author confirmed it on 2026-12-26 together with the pull
request. Core is the behaviour of `next` at
`37980e4569c08d4f08e54a3e6187c053ea326340`.

- Promise: with `workflow.quick_validate: true` in `.planning/config.json`, every new `/gsd-quick` task and every new
  `/gsd-quick-batch` run has the modes and the workflow sections of a run with `--validate`. Other mode flags add to it.
- Differences from core:
  - `--skip-validate` removes the validation that the key adds, and nothing else. An explicit `--validate`
    wins over it, and so does the `--full` of `/gsd-quick`; without the key it has no effect.
  - `init.quick` and `init.quick-batch` report the modes of the run as `modes`, and both workflows take their modes from
    there.
  - `init.quick-batch` accepts `--resume <id>`, which only says that the batch is not new, both init commands accept
    `--skip-validate`, and `quick-batch parse-args` reports it as `skip_validate`.
- Boundary: everything else behaves as core. A project without the key sees no change, and a resumed task or batch uses
  its own flags only. The row `workflow.quick_validate` of `docs/CONFIGURATION.md` says so, with commit `98f6617014`.
- Rejection: `config-set workflow.quick_validate` stores only `true` or `false`, because init reads only the boolean
  `true`. `null` clears the key, as for every key. A string that someone writes into the file by hand leaves the
  validation off.
- Limit: `--skip-validate` is read like every other flag of the two commands, so a task text that contains it as a word
  of its own turns the added validation off. The author decided on 2026-12-26 to keep this, because a rule of its own
  for one flag would be harder to understand, and a change for all flags is a separate matter of GSD.
- No change of the contract against the decision of 2026-12-22, and no open question to the maintainer.

## Local CodeRabbit review

Run on 2026-12-26 on `4091f22fa0` with CLI 1.0.0, the pinned version, before and after which the version was checked. The
CLI replaced itself during the run, so the pin was installed again. The CLI said that the repository is not connected to
an organization of the account and used the free allowance. It reviewed 43 files.

| Finding                                                                                            | Inside contract? | Disposition                                                                                                                                                                 |
| -------------------------------------------------------------------------------------------------- | ---------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Minor: `gsd-tools config-set` in the how-to guide fails, because `gsd-tools` runs the SDK CLI      | yes              | Wrong. The `bin` entry `gsd-tools` of `package.json` is `gsd-core/bin/gsd-tools.cjs`, the repository has no SDK, and the command stored the key in a scratch project        |
| Unverified: is `gsd-tools` on the path of a user?                                                  | yes              | The same `bin` entry installs it, and other guides show commands in this form                                                                                               |
| Unverified, twice: do the sections and the steps follow the key, or only the flags of the command? | yes              | They follow the key. Without a flag both init commands return `modes` with `validate` and a manifest with the verification sections, and the real runs below ran the checks |

There was no run on `7e1d798c30` and `3694d053e2`, the merge of `next` and the commit after it. The agent recommended to
leave it out for these commits, and the author agreed on 2026-12-31.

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
The pull request that implements the decision is
[open-gsd/gsd-core#7675](https://github.com/open-gsd/gsd-core/pull/7675), which the section "Pull request
open-gsd/gsd-core#7675" describes. The record stays `reported` until a GSD release ships the setting; then its Removal
criteria apply.

State at 2026-12-23T02:23Z: #7297 is open, labeled `enhancement` and `approved-enhancement`.

### Pull request open-gsd/gsd-core#7675 (published on 2026-12-26)

The author approved the diff, the contract, the title and the body on 2026-12-26, and later that day one more commit
with the test of the instruction that hands the modes on, together with its place in the body. The branch
`enhance/7297-quick-validate-default` of the fork aanbrn/gsd-core starts from `next` at
`c8727bc0c710ec4b194f6dbf1151afdfded70921` and has had `next` at `9a68b8cefa` merged in since 2026-12-31.

It was published on `37980e4569` and first rebased on 2026-12-26 with the author's approval, because #7676 had changed the
generated table `docs/reference/coverage-matrix.md` too and GitHub reported a conflict. The table was generated again.
`git range-diff` shows no other difference. The commits before that rebase were `f965ef27b5`, `d5c1366e07`, `98f6617014`,
`f0ce9ca81a` and `eecab5906d`, in the order of the table.

On 2026-12-27 it was rebased again with the author's approval, because #7727 had changed many of the files that the
branch changes too, and two of them conflicted. The guard test `tests/gsd-quick-batch-quick-regression.test.cjs` keeps the exceptions of both changes, and
the generated `docs/CLI-SURFACE-MANIFEST.json` was generated again. The commits before were `e13b826848`, `44c6e43d11`,
`f67b18219c`, `cc54fd5600` and `c611b76804`.

| Commit       | Content                                                                                           |
| ------------ | ------------------------------------------------------------------------------------------------- |
| `99cf9c0816` | The tests, which fail without the change                                                          |
| `c232139e43` | The key, the flag, the rule and both workflows, with the two trailers that explain why these grow |
| `1dfd266dee` | The documentation, the help, `CONTEXT.md`, the changeset and the generated files                  |
| `e43f6c99b4` | The number of the pull request in the changeset, after the publication                            |
| `eef17fa968` | The test that both workflows take their modes from init, after the publication                    |
| `7e1d798c30` | The merge of `next`, after the review of 2026-12-30                                               |
| `3694d053e2` | What the new rules of `next` ask for, after the same review                                       |

The design in short:

- **One function owns the rule.** `quickRunModes` in `src/init.cts` turns the flags, the key, `--skip-validate` and
  `--resume` into the modes of a run. Both init commands build their sections from its result, so no workflow
  decides the rule a second time.
- **The workflows read the result.** Their first step still knows only the flags. After init they take their modes from
  `modes`, so the banner and the later steps agree with the sections.
- **The guard of ordinary `/gsd-quick` has an exception for the change.** Row 48 of
  `tests/gsd-quick-batch-quick-regression.test.cjs` rejects a branch that edits the files of `/gsd-quick` and
  `/gsd-quick-batch` together. This change has to do that, so the test lists its added and removed lines and the three
  lines that only gain a token, as it does for earlier changes to both.

The overlap with the open pull requests, read on 2026-12-26:

- [#6653](https://github.com/open-gsd/gsd-core/pull/6653) at `8b339fed72` makes a batch store its modes when it is
  created and use them on every resume. A trial merge of the two branches conflicts in 13 files. trek-e
  [closed it unmerged](https://github.com/open-gsd/gsd-core/pull/6653#issuecomment-8203969041) on 2026-12-29, because
  the epic [#7855](https://github.com/open-gsd/gsd-core/issues/7855) fixes the cause once.
- [#7070](https://github.com/open-gsd/gsd-core/pull/7070) at `ab1ec5f59c` changes other functions of `src/init.cts`. Its
  conflicts come from its own older base and the generated files.

The checks:

- Without the change, 47 test cases in seven files fail on the test commit. None fails with it. Two of them, in
  `tests/no-bare-gsd-tools-command-position.test.cjs`, fail only until the code commit, because the test commit already
  moves the line number of an allowed text.
- `npm run lint:ci` passed.
- The changeset lint and the documentation lint pass with the number of the pull request in the changeset.
- The full suite in a `node:24` container with `jq`, `GSD_EMITTED_BASE` at the base above, in two halves: 84,955 tests,
  84,601 passed, 0 failed, 353 skipped, on `eef17fa968`. On the earlier heads, when the halves ran side by side, one test
  of `tests/stall-leftovers.test.cjs` failed, so its half ran again alone each time. That test is unstable under load: on
  the base of that time without the change it passed 642 runs of 642 on idle processors and failed 37 of 132 on busy ones. An earlier
  run, before the last wording fix and without `jq`, failed four cases of three files: two for the missing `jq`, one of
  the unstable file and one whose cause was not isolated. With `jq` the three files pass, twice each, on the branch and
  on the base.
- Real runs in Claude Code with the text of `c611b76804`, before the second rebase, in three new projects with the key on: `/gsd-quick` and
  `/gsd-quick-batch` ran the plan checker and the verifier, and `/gsd-quick --skip-validate` ran neither.

The reviews before publication, every finding with its answer:

- **Fresh agent, facts and code, three rounds.** The findings of the first two are fixed in the commits. The last one, on
  the rebased branch, found nothing.
- **Codex, facts and code, three rounds.** Fixed from the last one: the completion step of a batch named `--validate` as
  the condition for committing `VERIFICATION.md`, and two sentences of the body claimed too much, that a batch takes
  `--full` and that the guard rejects every other edit. Declined over the rounds:
  - _A batch without worktrees skips its verification._ It does not. The text of the verification step names only merged
    items, but in two real runs of GSD 1.25.0 with `workflow.use_worktrees: false` the agent verified every item.
  - _A task text that contains `--skip-validate` turns the validation off._ See the Limit in the Contract.
  - _`--ws=<name>` is not passed on._ It was a gap of the two commands, and `next` has closed it since.
  - _The introduction of the table in `docs/CONFIGURATION.md` says that absent keys count as on._ It was wrong for other
    keys before; the row of the key gives its own default.
  - _The final checklists of the workflows still say `(--validate)`._ They label the modes for a reader, and the real
    runs did the checks with the key alone.
  - _The two how-to guides link to each other and repeat the rule._ That is how the documentation of GSD is laid out.
  - _The exception for the init line in the guard is redundant._ Wrong: the test fails without it.
- **Reader passes of the body, a fresh agent and Codex, three rounds.** Accepted: the text says each thing once, the
  implementation starts with its idea, the three review points name their kind, and #6653 is explained. Kept: the
  checklist of the template and the list of tests, which the template asks for.
- **Local CodeRabbit review:** the section above.

The reviews after publication, on the last commit and the sentence of the body about it:

- **Codex, a finding of the first two rounds that had no answer.** No test noticed a workflow that ignores `modes`. It
  was right: without the paragraph that reads them every test passed. `tests/quick-validate-modes.test.cjs` closes the
  gap. `CONTRIBUTING.md` of gsd-core allows such a test on workflow text.
- **Fresh agent and Codex on that test, one round.** Fixed: the test did not notice swapped values, and the new sentence
  of the body claimed that the key would have no effect at all without the instruction. Declined: the test does not
  notice when the sentence of the same paragraph that normalizes `$FULL_MODE` goes. The agent rated the finding low and
  warned that pinning more prose makes a test brittle, and the test guards the reading of the modes from `init`, not
  every sentence of the workflow.

The published title and body, last edited at 03:42:08Z on 2026-12-31 and read back on that day:

Title: enhance(#7297): let a project validate quick tasks by default

<!-- prettier-ignore -->
````markdown
## Enhancement PR

---

## Linked Issue

Closes #7297

---

## What this enhancement improves

`/gsd-quick` and `/gsd-quick-batch`: a project can turn on `--validate` once for all its new quick tasks, so nobody has to remember the flag. The setting is off by default.

## Before / After

**Before:** a quick task gets the plan checker and the verifier only when its own command line carries `--validate` or `--full`.

**After:** a project sets one key in `.planning/config.json`:

```json
{ "workflow": { "quick_validate": true } }
```

A new flag, `--skip-validate`, turns this default off for one run:

| Command | Runs with |
|---|---|
| `/gsd-quick "fix the login"` | validation |
| `/gsd-quick --research "fix the login"` | research and validation |
| `/gsd-quick --skip-validate "fix a typo"` | neither |

`/gsd-quick-batch` works the same way. Two rules decide the remaining cases:

- **An explicit `--validate` wins over `--skip-validate`, and so does the `--full` of `/gsd-quick`.** The new flag removes only what the key adds.
- **The key does not affect a resume.** As today, a resumed task or batch is validated only when the resume command itself asks for it.

## How it was implemented

Both commands now learn the modes of a run (discuss, research, validate) from one place, the function `quickRunModes` in `src/init.cts`. It combines the flags with the key before the workflow sections are chosen, as ADR-1671 asks. The two init commands return the result in a new field, `modes`, and the workflows read it from there.

`init.quick-batch` now also takes `--resume`, so that it knows when a batch is not new.

## Behavior to know when reviewing

- **`--skip-validate` also counts inside the task text.** `/gsd-quick Document the --skip-validate flag` runs without the validation that the key adds. The other flags of the two commands are read the same way, so I kept one rule for all of them. Since this one turns a check off, I can make it stricter if you prefer.
- **An existing guard has a new exception.** `tests/gsd-quick-batch-quick-regression.test.cjs` keeps work on `/gsd-quick-batch` from changing `/gsd-quick` by accident. This change edits both on purpose, so the test now has an exception for the lines it changes in `/gsd-quick`.

## Testing

### How I verified the enhancement works

- **The modes of a run:** `tests/section-manifest-init-facts.test.cjs` runs both init commands with the combinations of the key and the flags, and separately a resume and a workstream with its own config.
- **The workflows:** `tests/quick-validate-init-lines.process.test.cjs` runs the shell lines of both workflows that call init.
- **The later steps:** `tests/quick-validate-modes.test.cjs` checks that both workflows still tell the agent to take the modes from init instead of the flags. Without that instruction, those steps would skip the validation that the key adds.
- **The key:** `tests/config.test.cjs` covers its default and the values that `config-set` takes and refuses.
- **Real runs in Claude Code**, in a small project with the key on: `/gsd-quick` and `/gsd-quick-batch` ran the plan checker and the verifier, and `/gsd-quick --skip-validate` ran neither.

The full test suite passes on Linux (Node 24) on commit `3694d053e2`.

### Platforms tested

- [x] macOS (the test files above)
- [ ] Windows (including backslash path handling)
- [x] Linux
- [ ] N/A (not platform-specific)

### Runtimes tested

- [x] Claude Code
- [ ] Antigravity
- [ ] OpenCode
- [ ] Other: ___
- [ ] N/A (not runtime-specific)

---

## Scope confirmation

- [x] The implementation matches the scope approved in the linked issue — no additions or removals
- [ ] If scope changed during implementation, I updated the issue and got re-approval before continuing (it did not change)

---

## Documentation

- [x] Updated the relevant file(s) under `docs/` to reflect this change
- [x] All `docs/` content added in this PR is written in English

## Checklist

- [x] Issue linked above with `Closes #NNN`
- [x] Linked issue has the `approved-enhancement` label
- [x] Changes are scoped to the approved enhancement — nothing extra included
- [x] All existing tests pass (`npm test`)
- [x] New or updated tests cover the enhanced behavior
- [x] `.changeset/` fragment added
- [x] No unnecessary dependencies added

## Breaking changes

None. The JSON of `init.quick` and `init.quick-batch` gains the field `modes`, and that of `quick-batch parse-args` gains `skip_validate`.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### Review of open-gsd/gsd-core#7675 (2026-12-30)

[trek-e's review](https://github.com/open-gsd/gsd-core/pull/7675#pullrequestreview-6564648486) of 18:29:15Z, on
`eef17fa968`, covers the conflict with `next` alone. #7850 and #7911 caused it in seven files. The full review follows
on the first head that merges cleanly.

`7e1d798c30` merges `next` at `9a68b8cefa`. `tests/no-bare-gsd-tools-command-position.test.cjs` took the version of
`next`, which has no list of allowed texts any more. `3694d053e2` then does what the new rules of `next` ask for, and
the contract stays the same:

- It shortens the lines that the language lint reported, and gives the tests in two files clearer names.
- It lists the `--resume` of `init.quick-batch` as no path in `tests/fixtures/launcher-not-path-inputs.json`, because
  the registry test of [#7875](https://github.com/open-gsd/gsd-core/issues/7875) asks for it.
- It takes the row of `--skip-validate` out of the flag table of the how-to page, because that table lists what a flag
  adds.

The body lost its paragraph on #6653 and names the new commit.

The checks on `3694d053e2`: `npm run lint:ci`, the language lint and both scans pass. The full suite, in the same
container and halves with the base `9a68b8cefa`: 88,686 tests, 88,324 passed, 0 failed, 361 skipped.

A fresh Opus agent and Codex reviewed the merge, the body, the reply and the commit at `af853a3ffc`, a local version of
`3694d053e2`. The findings of Codex:

- **Fixed:** the shorter REQ-QUICK-10 made the validation unconditional, the comment of the exception in the guard did
  not say that a project has to turn the key on, and `tests/quick-validate-modes.test.cjs` did not notice when the
  sentence goes that replaces the flags with `modes`. The body claimed the full suite before it had run on the new
  commit, and it ran before the publication.
- **Declined:** the introduction of the table in `docs/CONFIGURATION.md` says that every absent key defaults to `true`.
  The sentence is already wrong on `next`.
- **Not changed:** both workflows still say when `modes` holds `validate`, although `quickRunModes` decides it.

No reviewer read what came after `af853a3ffc`: the fixes of these findings, the line on `--resume` with its sentence in
the reply, and a second wording of the pattern in `tests/quick-validate-modes.test.cjs`, simpler than the first fix and
stricter than the pattern that the reviews had read. The author was told of the line on `--resume` and of the simplified
pattern, and approved the publication without a repeat review. The push, the body and the
[reply](https://github.com/open-gsd/gsd-core/pull/7675#issuecomment-8243295986) followed on 2026-12-31, the reply at
03:42:10Z.

What is left:

- The full review of trek-e.
- The check `Reviewed or maintainer` fails until a maintainer approves the pull request.
- When the maintainer requests changes, answer in time: gate 5 of `contribute-to-gsd-core`.
