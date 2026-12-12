---
created: 2026-12-10T10:09:30.000Z
title: Check whether GSD query commit skips file deletions
area: tooling
severity: minor
files:
  - docs/upstream/
  - docs/adr/0013-upstream-records-and-workaround-markers.md
completed: 2026-12-12
status: completed
---

## Problem

During the UP-0004 work, a `gsd_run query commit ... --files <deleted path>` call answered `nothing_to_commit` and listed
the deletion under `skipped_files`. A commit of a deleted file through the SDK may therefore be dropped silently.

## Solution

- Reproduce it on the pinned GSD in a scratch repository: commit the deletion of a tracked file through
  `gsd_run query commit` and read the answer.
- If it holds, record it under `docs/upstream/` and report it through ADR-0013 (search the upstream issues first).

## Outcome (2026-12-12)

Not through `--files` alone, but yes in one shipped workflow: `gsd_run query commit --files <deleted path>` names the skipped path in its answer, while the check-todos step ("Work on it now" in `/gsd-capture --list`) leaves out a removal that it staged itself and the answer says `committed: true` without a word about it. The claim holds for that step, and the record is UP-0033 (`docs/upstream/0033-gsd-commit-drops-file-deletion.md`).

- Versions: GSD 1.24.0 (`runtime-identity` answered `@opengsd/gsd-core` 1.24.0), git 2.54.0, Node.js v24.20.0. A scratch harness outside the checkout ran every case in its own repository, started with `env -i` and an explicit allowlist, and left this checkout untouched.
- C1, the todo's own shape, `--files <deleted path>`: `nothing_to_commit`, no commit, the path under `skipped_files`, the deletion left unstaged in the working tree.
- C2, a deleted path and a modified path under `--files`: `committed: true` with the deleted path under `skipped_files`. The deletion is not in HEAD.
- C3, C2 with `--raw`: only the abbreviated hash. No shipped workflow reads the raw answer of `query commit`, so this is an observation.
- C4, `--files STATE.md --files-removed <deleted path>`: `committed: true`, and HEAD lists `D` for the path. The supported path works.
- C5, the `git_commit` step of check-todos (`mv`, `git rm --cached`, then `--files <completed path> STATE.md`): `committed: true`, no skipped files, and HEAD has no `D` for the pending path. The removal stays staged. A later `query commit` without `--files` commits it; one with `--files` leaves it staged again.
- C6, the shape of complete-milestone (`git rm`, then `--files RETROSPECTIVE.md`): the removal is left out of that commit too, but the workflow's later step `git_commit_milestone` runs a plain `git commit` that takes it along, so this is not a defect.
- Verdict and rule: the claim holds when a deletion that the caller declared, or that a shipped workflow staged for that commit, is missing from the commit while the answer does not name it. C5 meets it. A deletion that the answer lists under `skipped_files` is the documented guard (C1, C2), and C4 commits the same deletion, so that part of the todo's claim does not hold.
- Entry point: `/gsd-capture --list`, action "Work on it now", reaches check-todos at `gsd-core/workflows/check-todos.md` lines 139 and 165 to 172. `execute-phase.md` and `resume-project.md` already declare their removals with `--files-removed`.
- Upstream search of 2026-12-12, `gh api --method GET` only: no report of the check-todos step. Related and closed: #2415 and #4208 (the same symptom in `execute-phase.md`, fixed by `--files-removed` for `execute-phase.md` and `cleanup.md`) and #4454 (the `skipped_files` answer). `check-todos.md` is the same blob at v1.24.0 and at the head of `main`, so no newer release changes it.
- Usage that commits a deletion through GSD: declare it with `--files-removed` next to `--files`, or stage it with `git add` on the removed path and commit with plain git.
- Second finding, for the author, not a second record: the code comments cite #2014 for the `--files` skip guard, but #2014 in `open-gsd/gsd-core` is an unrelated pull request about unbalanced `<step>` tags. `gsd-debugger.md` and `execute-phase/steps/gap-closure-artifacts.md` also `mv` a tracked debug file and commit only its new path; the same cause, not reproduced as a case, and left out of the issue draft.
- Nothing was published. The record carries the issue draft, which awaits the independent reviews (fresh agent and Codex, each with a fact pass and a reader pass), the repeated search right before the text goes to the author and the author's decision on publication.
