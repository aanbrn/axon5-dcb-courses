---
id: "UP-0033"
product: "gsd"
product-version: "1.24.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7182"]
reported: "2026-12-12"
updated: "2026-12-24"
---

# UP-0033: "Work on it now" commits the moved todo but not the removal of the pending file

## Symptom

In `/gsd-capture --list`, GSD 1.24.0, choosing "Work on it now" for a todo moves the file from
`.planning/todos/pending/` to `.planning/todos/completed/` and then commits with the message `docs: start work on todo -
<title>`. The commit holds the new copy under `completed/` and `STATE.md`, and nothing else. `gsd_run query commit`
answers `{"committed": true, "hash": "...", "reason": "committed"}`, so the step looks complete. The removal of the
pending file is not in the commit: HEAD still has the todo under both `pending/` and `completed/`, and `git status`
shows the removal staged (`D `). Observed with Node.js v24.20.0 and git 2.54.0 on macOS.

Every use of the action on a tracked todo does this while `commit_docs` is on. Nothing is lost: the next commit without
`--files`, or any plain `git commit`, takes the staged removal along under its own message, and a later commit that is
scoped with `--files` leaves it out again.

The todo that started this record was a different observation. During the UP-0004 work a `gsd_run query commit ...
--files <deleted path>` call answered `nothing_to_commit` with the path under `skipped_files`. That is documented
behaviour and is not the defect: a path named under `--files` that is missing from disk is skipped on purpose (a guard
that the code comments cite as #2014) and reported in the answer since #4454, and `--files-removed` (#4208) records a
deletion. The reproduction (cases C1 to C4 below) confirmed it. The defect is the one shipped workflow whose own staged
removal the commit leaves out without a word.

The impact on this repository: its planning directory is tracked with `commit_docs` on, and its pending todos are
tracked files, so the action hits it. Sessions here close a todo through `gsd_run query todo complete` and commit the
removal with plain git, as the quick task that produced this record did.

The product `gsd` is pinned by no version key that the dependency-update advisory matches.

## Minimal reproduction

The six cases ran on 2026-12-12 in scratch repositories, each started with `env -i` and an explicit allowlist, against
the installed GSD 1.24.0 (`runtime-identity` answered `@opengsd/gsd-core` 1.24.0). Every case starts from a repository
with one commit that tracks `.planning/STATE.md`, `.planning/notes.md`, `.planning/REQUIREMENTS.md` and
`.planning/todos/pending/t.md`, with `commit_docs` true:

| Case | Shape                                                                                            | Answer                                                      | Deletion in the new HEAD     |
| ---- | ------------------------------------------------------------------------------------------------ | ----------------------------------------------------------- | ---------------------------- |
| C1   | `rm notes.md`, then `--files notes.md`                                                           | `nothing_to_commit`, `skipped_files: [notes.md]`, no commit | not applicable               |
| C2   | `rm notes.md`, change `STATE.md`, then `--files notes.md STATE.md`                               | `committed: true`, `skipped_files: [notes.md]`              | no, and the answer says      |
| C3   | C2 with `--raw`                                                                                  | the abbreviated hash only                                   | no                           |
| C4   | C2 with `--files STATE.md --files-removed notes.md`                                              | `committed: true`, no skipped files                         | yes                          |
| C5   | the `git_commit` step of check-todos: `mv`, `git rm --cached`, `--files completed/t.md STATE.md` | `committed: true`, no skipped files                         | no, and the answer is silent |
| C6   | the shape of complete-milestone: `git rm REQUIREMENTS.md`, then `--files RETROSPECTIVE.md`       | `committed: true`, no skipped files                         | no, and the answer is silent |

C1 to C4 are the documented guard and its supported path: the answer names the skipped path, and C4 records the same
deletion. C6 is not a defect of that workflow, because its step `git_commit_milestone` runs a plain `git commit` after
the retrospective commit and takes the staged removal along (`complete-milestone.md`, from line 549 at v1.24.0).
C5 is the defect: nothing later in check-todos commits the removal. Two follow-ups on C5: a later `query commit` without
`--files` commits the removal (HEAD shows `D` for the pending path), and a later `query commit --files STATE.md` leaves
it staged again.

The smallest steps for C5, in an empty directory, with the user name and e-mail of git configured and `GSD_TOOLS` set
to the absolute path of the installed `gsd-tools.cjs`. The first block sets up a committed todo:

```shell
git init -q -b main
mkdir -p .planning/todos/pending .planning/todos/completed
echo '{"commit_docs": true}' > .planning/config.json
echo state > .planning/STATE.md
echo todo > .planning/todos/pending/t.md
git add -A
git commit -q -m initial
```

The second block is what the workflow does, followed by the checks:

```shell
mv .planning/todos/pending/t.md .planning/todos/completed/
echo more >> .planning/STATE.md
git rm --cached .planning/todos/pending/t.md
node "$GSD_TOOLS" query commit "docs: start work on todo - t" --files .planning/todos/completed/t.md .planning/STATE.md
git show --name-status --no-renames --format= HEAD
git status --porcelain
git ls-tree -r --name-only HEAD .planning/todos
```

The output of the second block, verbatim from the run of 2026-12-12 with `env -i` (the answer of `query commit` ends
without a newline, so it is shown on lines of its own here):

```text
$ git rm --cached .planning/todos/pending/t.md
rm '.planning/todos/pending/t.md'
$ node "$GSD_TOOLS" query commit "docs: start work on todo - t" --files .planning/todos/completed/t.md .planning/STATE.md
{
  "committed": true,
  "hash": "65bf390",
  "reason": "committed"
}
$ git show --name-status --no-renames --format= HEAD
M	.planning/STATE.md
A	.planning/todos/completed/t.md
$ git status --porcelain
D  .planning/todos/pending/t.md
$ git ls-tree -r --name-only HEAD .planning/todos
.planning/todos/completed/t.md
.planning/todos/pending/t.md
```

After that state, `git commit -q -m "docs: remove the started todo from pending" -- .planning/todos/pending/t.md`
commits the removal alone: `git status --porcelain` prints nothing and HEAD lists only the `completed/` path. That is
the workaround of the issue draft.

## Root cause

The step stages the removal itself and then names only the other paths to the commit. At `main`
`a2d97ec04071a9d309e0304f11ba23a0c27b2631`, the merge of the v1.24.0 release, which is still the head of `main` on
2026-12-12. The tag `v1.24.0` points at its parent `9302bb79b05978f2f061cbaf0cfe4e9929dac960`, and both commits hold
the same `check-todos.md` and `src/commands.cts` (identical blob ids). Permalinks below use the `main` commit, as
UP-0031 does:

- [`gsd-core/workflows/check-todos.md` lines 165 to 172](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/gsd-core/workflows/check-todos.md#L165-L172):
  `git rm --cached .planning/todos/pending/[filename] 2>/dev/null || true`, then
  `gsd_run query commit "docs: start work on todo - [title]" --files .planning/todos/completed/[filename] "${PLANNING_ROOT}/STATE.md"`.
  The `mv` of the file is on line 139.
- [`src/commands.cts` lines 2846 to 2853](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/src/commands.cts#L2846-L2853):
  with explicit `--files`, the commit is `git commit -m <message> -- <staged paths>`, which, in the default `--only`
  mode of `git commit`, records only those paths and leaves other index entries staged.
- [`src/commands.cts` line 2413](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/src/commands.cts#L2413):
  a `--files` path that is missing from disk is skipped (#2014) and listed in `skipped_files` (#4454). The removal in C5
  is not named in `--files` at all, so the answer has nothing to list.

The pattern that records a removal is already used by other workflows: `--files-removed` in
[`execute-phase.md` line 1393](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/gsd-core/workflows/execute-phase.md#L1393)
and [`resume-project.md` lines 389 to 392](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/gsd-core/workflows/resume-project.md#L389-L392).
open-gsd/gsd-core#4208 introduced it for the same shape (a moved todo) in `execute-phase.md` and `cleanup.md`. The
check-todos step predates that and was not changed.

One more shape that the grep of the shipped workflows found and the reproduction did not cover: `gsd-debugger.md` and
`gsd-core/workflows/execute-phase/steps/gap-closure-artifacts.md` move a debug session file to
`.planning/debug/resolved/` with `mv` and commit only the new path with `--files`. That is C2 without a staged removal:
the old path, when it is tracked, stays deleted in the working tree and in HEAD. It is the same cause, not a second
one, and it is not in the issue draft because no case ran for it.

No shipped caller reads the `--raw` answer of `query commit` (C3), so its bare hash is an observation only.

## Workaround

None in code, and no file carries a marker. A session of this repository that must commit a deletion through GSD
declares it with `--files-removed` next to `--files`, or stages the removal with `git add` on the removed path and
commits with plain git.

## Removal criteria

Not applicable while there is no workaround in code. The record moved to `reported` on 2026-12-12, when the issue was
posted, and moves to `fixed-upstream` when a GSD release makes the step record the removal in its commit.

## How to verify removal

On the fixed release, run the steps of C5 above. `git show --name-status --no-renames --format= HEAD` lists `D` for
`.planning/todos/pending/t.md`, `git status --porcelain` prints nothing, and `git ls-tree -r --name-only HEAD
.planning/todos` lists only the `completed/` path.

## Prior reports

Search of 2026-12-12, GET requests only (`gh api --method GET`), over the issues and pull requests of
`open-gsd/gsd-core`, open and closed, with `search/issues` for `skipped_files`, `files-removed`, `git rm --cached`,
`check-todos commit`, `todo pending completed commit`, `deletion nothing_to_commit`, `staged deletion commit`,
`complete-milestone REQUIREMENTS git rm`, `check-todos "Work on it now"`, `capture --list todo moved completed pending
deletion`, `todos pending completed deletion left staged`, `git rm --cached pending todo commit --files`,
`gsd-debugger mv resolved commit deletion`, `debug resolved mv commit --files deletion`, `unstaged deletion dangling
todo pending`, `moved file deletion not committed query commit`, `in:title check-todos` and `in:title files-removed`.
The latest release is v1.24.0 (2026-11-29), and `check-todos.md` is the same blob at the tag, at the merge commit of the
release and at the head of `main`.

Result: no report of the check-todos step. Related reports, none of them about it:

- [#2415](https://github.com/open-gsd/gsd-core/issues/2415), closed: `close_phase_todos` of `execute-phase.md` moves
  todos with `mv` and commits only the destination, so the removal at `pending/` is never staged. The same symptom in
  another workflow.
- [#4208](https://github.com/open-gsd/gsd-core/issues/4208), closed, fixed by pull request #4253: `query commit --files`
  cannot express a move. It added `--files-removed` and rewrote the calls in `execute-phase.md` and `cleanup.md`; the
  files of that pull request do not include `check-todos.md`.
- [#4454](https://github.com/open-gsd/gsd-core/issues/4454), closed, fixed by pull request #4538: a `--files` path that
  is missing from disk is now named under `skipped_files`. This is the answer of C1 and C2.
- [#2014](https://github.com/open-gsd/gsd-core/pull/2014), closed pull request: the number that the code comments cite
  for the skip guard. In this repository it is a fix of unbalanced `<step>` tags in `settings-advanced.md`, so the
  guard's history here is #4208 and #4454.
- [#5817](https://github.com/open-gsd/gsd-core/issues/5817), #6983 and #7058: the commit-scope guard and the phase arm
  of `cmdCommit` with `--files-removed`. Different checks.

The independent reviews of the draft below (a fresh agent and Codex, each with a fact pass and a reader pass) ran on
2026-12-12, and the draft carries their accepted findings. A repeated search right before the text went to the author
(the same day, `search/issues` for `check-todos`, `"Work on it now"`, `todo pending completed commit removal`,
`files-removed check-todos` and `git rm --cached pending todo`) found no new report; v1.24.0 was still the latest
release and `main` still at `a2d97ec0`.

## Upstream issue draft

Target: `open-gsd/gsd-core`, created with `gh issue create`, the body writing out the fields of the Bug Report form
(`.github/ISSUE_TEMPLATE/bug_report.yml`) as `### <label>` sections, as in #7037.

Status on 2026-12-12: approved by the author and posted as
[open-gsd/gsd-core#7182](https://github.com/open-gsd/gsd-core/issues/7182) at 11:30:20Z. The body read back from
GitHub equals the draft below.

Maintainer triage on 2026-12-12 ([comment](https://github.com/open-gsd/gsd-core/issues/7182#issuecomment-7653743645)),
which the comment marks as generated by AI during triage: the maintainer (trek-e) confirmed the bug. Read back on
2026-12-13 from the timeline of the issue, the comment came at 14:59:18Z and at 14:59:20Z the maintainer removed
`needs-triage` and set `bug` and `confirmed-bug`. The triage reproduced the bug in a scratch git repository with the
built `gsd-tools.cjs`: the sequence of the step (`mv`, the STATE.md edit, `git rm --cached`, then `query commit` with
`--files` for the `completed/` path and STATE.md) returns `committed: true`, HEAD holds only `M STATE.md` and
`A completed/t.md`, and `git status --porcelain` still shows `D  pending/t.md` staged. The same sequence with
`--files-removed .planning/todos/pending/t.md` commits the `D` as well and leaves the status clean. Root cause as the
comment gives it: the `git_commit` step of `gsd-core/workflows/check-todos.md` declares the new path but not the removed
one, at line 172, because `git rm --cached` at line 169 only stages the deletion; the verb (`cmdCommit`, cited as
`src/commands.cts:2166`) already handles `--files-removed`, so the defect is the workflow. The step dates from
`8f26bfa47` (2026-02-07) and became wrong when `--files-removed` shipped (#4208, 2026-09-04). The comment rates the
blast radius low: HEAD keeps the todo in both directories until a later commit takes the staged removal, and nothing is
lost. Desired behaviour in the Agent Brief: the commit that records the move also records the removal, HEAD has the todo
only under `completed/`, and nothing is left staged. Acceptance: HEAD and `git status --porcelain` as in the
reproduction, one commit with the existing message and the STATE.md update, the step still skipping without error when
`commit_docs` is off or `.planning` is ignored, and a regression test that fails before the change. The comment puts
auto-staging in `query commit`, the other workflows that already pass `--files-removed` and the commit message out of
scope. It names the same step and the same `--files-removed` pattern as the Root cause section above; it lists
`execute-phase`, `cleanup`, `resume-project` and `code-review-fix` as the callers that already pass the flag, and it
does not mention the moves of debug session files that the Root cause section describes as the same cause.

No answer in the issue is due under the ADR-0013 amendment of 2026-11-28, because the comment contains no question,
request or decision awaiting the author, and nothing was posted. The issue offered no pull request, so the next step is
the maintainers' fix. The record stays `reported`, because the lifecycle of ADR-0013 has no state for a confirmed bug
and moves it to `fixed-upstream` only when a released GSD version contains the fix. Until a release makes the step
record the removal, the Workaround section stays: `--files-removed` next to `--files`, or plain git.

Title: bug(check-todos): "Work on it now" commits the moved todo but leaves out the removal of the pending file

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

When I choose "Work on it now" for a todo in `/gsd-capture --list`, GSD moves the todo file from `.planning/todos/pending/` to `.planning/todos/completed/` and commits with `docs: start work on todo - <title>`. That commit adds the file under `completed/` but leaves out the removal of the file under `pending/`, and `query commit` answers `committed: true` without mentioning it. Afterwards HEAD has the todo in both directories, and `git status` shows the removal still staged. Nothing is lost: the removal stays staged until a later commit picks it up. A commit without `--files` takes it along under that commit's own message, and a commit with `--files` leaves it staged once more.

### What did you expect?

The commit that records the move also records the removal, so HEAD has the todo only under `completed/` and nothing is left staged.

### Steps to reproduce

1. In a project with `commit_docs` on, have a todo under `.planning/todos/pending/` that is committed.
2. Run `/gsd-capture --list`, pick the todo and choose "Work on it now".
3. Run `git status --porcelain` and `git ls-tree -r --name-only HEAD .planning/todos`.

The same commit from a terminal, in an empty directory, with a git user name and e-mail configured and `GSD_TOOLS` set to the absolute path of the installed `gsd-tools.cjs`. The first block sets up a committed todo:

```shell
git init -q -b main
mkdir -p .planning/todos/pending .planning/todos/completed
echo '{"commit_docs": true}' > .planning/config.json
echo state > .planning/STATE.md
echo todo > .planning/todos/pending/t.md
git add -A
git commit -q -m initial
```

The second block is what the workflow does: the `mv` of its `execute_action` step, an update of `STATE.md`, and its `git_commit` step:

```shell
mv .planning/todos/pending/t.md .planning/todos/completed/
echo more >> .planning/STATE.md
git rm --cached .planning/todos/pending/t.md
node "$GSD_TOOLS" query commit "docs: start work on todo - t" --files .planning/todos/completed/t.md .planning/STATE.md
```

### Error output / logs

The second block, then the checks (the hash differs per run):

```shell
$ git rm --cached .planning/todos/pending/t.md
rm '.planning/todos/pending/t.md'
$ node "$GSD_TOOLS" query commit "docs: start work on todo - t" --files .planning/todos/completed/t.md .planning/STATE.md
{
  "committed": true,
  "hash": "65bf390",
  "reason": "committed"
}
$ git show --name-status --no-renames --format= HEAD
M	.planning/STATE.md
A	.planning/todos/completed/t.md
$ git status --porcelain
D  .planning/todos/pending/t.md
$ git ls-tree -r --name-only HEAD .planning/todos
.planning/todos/completed/t.md
.planning/todos/pending/t.md
```

### How often does this happen?

Every time (100% reproducible)

### Impact

Minor — Cosmetic or edge case

### Workaround (if any)

After "Work on it now", commit the staged removal on its own: `git commit -m "docs: remove the started todo from pending" -- .planning/todos/pending/<file>`.

### Additional context

The `git_commit` step stages the removal with `git rm --cached` and then passes only the new path and `STATE.md` to `query commit --files` ([`check-todos.md` lines 165 to 172](https://github.com/open-gsd/gsd-core/blob/a2d97ec04071a9d309e0304f11ba23a0c27b2631/gsd-core/workflows/check-todos.md#L165-L172)). Since #4208, `query commit` takes such a removal with `--files-removed`, and `execute-phase` and `cleanup` already pass it; #2415 was the same symptom in `close_phase_todos`.

_Prepared with an AI coding agent; I reviewed and approved the text before posting._

### Privacy Checklist

- [x] I have reviewed all pasted output for PII (usernames, paths, API keys) and redacted where necessary
````

### Fix pull request open-gsd/gsd-core#7369 from the maintainer (2026-12-23)

trek-e opened [#7369](https://github.com/open-gsd/gsd-core/pull/7369) for #7182 at 11:21:32Z on 2026-12-23, from
`fix/7182-check-todos-commit-removal` into `next`. At +145/-2 in 5 files, it changes among others
`gsd-core/workflows/check-todos.md`. Its body says "Fixes #7182".

Its body says what the change does:

- The commit step now passes the old path with `--files-removed`, so one commit records the whole move and `STATE.md`.
- Both paths are quoted, so a todo whose file name has a space commits too.
- A todo that was added to git but never committed is unstaged first.
- With `commit_docs` off or `.planning` ignored, the step still commits nothing.

The root cause that it names is that the step removed the old path from the index itself, then gave the commit command
only the new path, as in this record. Its body reports tests on Linux.

It merged into `next` at 20:40:26Z as merge commit `79ac57eb2`, and the closing reference closed #7182 as completed at
20:40:29Z. This supersedes the next step of the triage entry of 2026-12-12, the maintainers' fix.

v1.25.0, the version that `governance/gsd-version` pins, does not contain it: the compare `v1.25.0...79ac57eb2` reads
`ahead` by 94 commits. The practice of the Workaround section stays until the project runs a release that contains it.

State at 2026-12-24T07:59Z: merged.

Next step: wait for a GSD release that contains `79ac57eb2`, then run How to verify removal with that release. The record
then moves to `fixed-upstream`. The record stays `reported`.
