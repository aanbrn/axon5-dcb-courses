---
id: "UP-0041"
product: "gsd"
product-version: "1.25.0"
status: "reported"
workaround: false
upstream: ["https://github.com/open-gsd/gsd-core/issues/7888"]
reported: "2026-12-30"
updated: "2027-01-01"
---

# UP-0041: `/gsd-quick-batch` cannot mark its items complete without a Quick Tasks Completed section

## Symptom

In a project where `/gsd-quick` has not run yet, `.planning/STATE.md` has no section "Quick Tasks Completed".
`/gsd-quick-batch` then commits the changes of its items, but the step that marks an item complete fails:

```text
Error: no Quick Tasks Completed section
```

The items stay `pending`, `STATE.md` gets no row for them, and items that depend on them never start.

Seen on 2026-12-26 with GSD 1.25.0 in three runs in throwaway projects, during the checks of UP-0036. In these runs
Claude noticed the error, added the section by hand and repeated the step, but nothing in the workflow tells it to. GSD
1.26.0 fails in the same way.

This repository is not affected, because its `STATE.md` has the section. The product `gsd` is pinned by no version key
that the dependency-update advisory matches.

## Minimal reproduction

In an empty directory, with `GSD` set to the path of `gsd-core/bin/gsd-tools.cjs`:

```bash
git init -q && mkdir .planning
printf '# Project State\n\n### Blockers/Concerns\n\nNone yet.\n' >.planning/STATE.md
printf -- '- First task\n- Second task\n' >.planning/tasks.md
node "$GSD" quick-batch create --file tasks.md
```

The last command prints the `batch_id` and the `quick_id` of each item. With the ID of the batch and of its first item:

```bash
node "$GSD" quick-batch complete --batch <batch_id> --quick-id <quick_id> \
  --description "First task" --date 2027-01-01 --commit 0123abc
```

It exits with 1 and the error above, and both items stay `pending` in `.planning/quick-batches/<batch_id>/BATCH.json`.
Now add the empty section, as `/gsd-quick` creates it:

```bash
cat >>.planning/STATE.md <<'E'

### Quick Tasks Completed

| # | Description | Date | Commit | Directory |
|---|-------------|------|--------|-----------|
E
```

The same `complete` command then exits with 0, adds the row and sets the item to `complete`.

Run on 2027-01-01 with GSD 1.25.0. With 1.26.0 the first `complete` command fails in the same way.

## Root cause

`/gsd-quick` creates the section when it is missing, and `/gsd-quick-batch` does not:

- [`gsd-core/workflows/quick.md` lines 642 to 646](https://github.com/open-gsd/gsd-core/blob/v1.25.0/gsd-core/workflows/quick.md#L642-L646)
  has the step that creates the section, and the
  [completion step of `/gsd-quick-batch`](https://github.com/open-gsd/gsd-core/blob/v1.25.0/gsd-core/workflows/quick-batch/steps/completion.md#L5-L12)
  has no such step.
- [`src/markdown-table.cts` lines 842 to 848](https://github.com/open-gsd/gsd-core/blob/v1.25.0/src/markdown-table.cts#L842-L848)
  refuses to add a row when the section is missing.
- [`src/quick-batch.cts` lines 977 to 985](https://github.com/open-gsd/gsd-core/blob/v1.25.0/src/quick-batch.cts#L977-L985)
  then returns before it stores the item as complete.

## Workaround

None in code, and no file carries a marker. Before the first batch of a project, run `/gsd-quick` once or add the empty
section to `STATE.md` by hand, as the last step of the Minimal reproduction does.

## Removal criteria

Not applicable while there is no workaround. The record moves to `fixed-upstream` when a GSD release creates the missing
section in `quick-batch complete`. If #7888 is closed without that, the defect needs an issue of its own.

## How to verify removal

Run the Minimal reproduction with the fixed release, without adding the section. `quick-batch complete` must exit with
0, `STATE.md` must have the section with a row for the first task, and the item must be `complete`.

## Prior reports

- 2026-12-26, when the defect was found, with the GitHub search API over the issues and pull requests of
  `open-gsd/gsd-core`: `"Quick Tasks Completed" section missing`, `quick-batch complete STATE.md section`,
  `completeQuickItem section not found` and `quick-tasks-append missing section`. They found no report, but the review
  of the issue draft did on the same day. trek-e's
  [review](https://github.com/open-gsd/gsd-core/pull/6653#pullrequestreview-6473022852) of 2026-12-23 on
  [#6653](https://github.com/open-gsd/gsd-core/pull/6653) of `abrauchli` names the failure for a batch with
  `--ws` (M2) and says that a missing section already failed this way on `next`. That pull request was open and had the
  fix, with a test, so no issue was published.
- 2026-12-31, after #6653 had been closed without a merge on 2026-12-29, with `gh search issues`: `quick-batch table`
  and `Quick Tasks Completed section`, and over the pull requests too `quick-batch`, `quick-batch complete` and
  `quick batch STATE.md`. #7888 was read, and #6532 and #7200 were searched for the defect. Only #6653 names it.
- 2027-01-01, with `gh search` over the issues and pull requests in every state: `no Quick Tasks Completed section`,
  `Quick Tasks Completed quick-batch`, `quick-batch complete STATE.md section`, `quick-batch`, `quick-tasks-append` and
  `"Quick Tasks Completed"`, and over the discussions `Quick Tasks Completed quick-batch` and `quick-batch`. Only the
  comment below, #6653 and the open fix #8151 (section "State" below) name the defect.

Related, but different: [#8146](https://github.com/open-gsd/gsd-core/issues/8146), open, is about a failed item that is
never stored as failed. [#2664](https://github.com/open-gsd/gsd-core/issues/2664), closed, is about a `quick.js` that
never writes the table.

## Upstream issue draft

The defect was reported in a comment on [#7888](https://github.com/open-gsd/gsd-core/issues/7888), the part of the epic
#7855 that takes over the work of #6653, and not in an issue of its own. trek-e had opened #7888 on 2026-12-30, and its
acceptance criteria do not name the defect. A comment instead of an own issue was proposed to the author and accepted.

An Opus agent, which reproduced the defect with 1.26.0, and Codex reviewed the text, and two reader passes followed.
Their findings on the wording and on the link to the test are in the text. The author approved it, and it was
[published](https://github.com/open-gsd/gsd-core/issues/7888#issuecomment-8246922693) on 2026-12-31 at 06:53:17Z:

<!-- prettier-ignore -->
````markdown
Could this issue also carry over one fix from #6653 that the acceptance criteria do not name?

In a project where `/gsd-quick` has not run yet, `/gsd-quick-batch` commits the changes of its items but cannot mark the items complete:

```
Error: no Quick Tasks Completed section
```

`/gsd-quick` adds that section to `STATE.md` with its first task, `/gsd-quick-batch` does not. So the items stay `pending`, and items that depend on them never start. This still happens in 1.26.0.

#6653 fixed it before it was closed, with [a test](https://github.com/open-gsd/gsd-core/blob/fb17e9b86766604844144f6dcf848c6205bd114d/tests/gsd-quick-batch-modes.test.cjs#L788-L813).

_Prepared with an AI coding agent; I reviewed and approved the text before posting._
````

### State

On 2026-12-31 at 21:03:54Z trek-e opened [#8151](https://github.com/open-gsd/gsd-core/pull/8151) for #7888. With it,
`quick-batch complete` creates the section when `STATE.md` has none, and its body says that the need was "also reported
in a comment of #7888". Rows 14 and 15 of `tests/quick-batch-modes.process.test.cjs` test it.

State on 2027-01-01: #7888 and #8151 are open, and #8151 conflicts with `next`. Next step: wait for the merge of #8151
and for a GSD release that contains it, then run How to verify removal with that release.
