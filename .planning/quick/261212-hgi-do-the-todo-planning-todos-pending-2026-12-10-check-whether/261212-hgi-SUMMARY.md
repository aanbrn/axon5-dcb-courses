---
phase: quick-261212-hgi
plan: 01
subsystem: tooling
tags: [gsd, upstream, query-commit, file-deletion, check-todos]
requires: []
provides:
  - "UP-0033: upstream record of the check-todos step that leaves its own removal out of the commit, with an unpublished issue draft"
  - "the todo on query commit and file deletions closed with an outcome"
affects: [docs/upstream, .planning/todos]
actuals:
  tokens: 5200
  tasks: 3
  commits: 1
plan_head_before: 48b2d65a156f3f57019e0e3c7e7777a91fe70dc9
plan_head_after: 3d943a3d1dd2008bb814aa5bae22f475dfb3bec0
tech-stack:
  added: []
  patterns: ["scratch-repository reproduction harness driven with env -i and an explicit allowlist"]
key-files:
  created:
    - docs/upstream/0033-gsd-commit-drops-file-deletion.md
    - .planning/todos/completed/2026-12-10-check-whether-gsd-query-commit-skips-file-deletions.md
  modified: []
  deleted:
    - .planning/todos/pending/2026-12-10-check-whether-gsd-query-commit-skips-file-deletions.md
key-decisions:
  - "The claim holds for the check-todos step only (case C5); the documented --files skip guard (C1, C2) and the complete-milestone shape (C6) do not make it hold"
  - "One record, status open, new issue draft: no existing upstream issue reports the check-todos step, the related closed ones (#2415, #4208, #4454) are about other workflows or the guard itself"
requirements-completed: [UPS-01, UPS-03]
duration: 40min
completed: 2026-12-12
status: complete
---

# Phase quick-261212-hgi Plan 01: Does `gsd_run query commit` drop a file deletion? Summary

**The `--files` skip is a documented guard, but the check-todos step of GSD 1.24.0 leaves its own staged removal out of the commit and `query commit` answers `committed: true`; recorded as UP-0033 with an unpublished issue draft, and the todo is closed.**

## Performance

- **Duration:** about 40 min (the start time was not recorded; estimated from the session)
- **Completed:** 2026-12-12T09:57Z
- **Tasks:** 3 (Tasks 1 and 2 change nothing in the checkout and make no commit; Task 3 is one commit)
- **Files modified:** 3 (one record created, one todo created under completed/, one todo removed from pending/)

## Accomplishments

- Built a reproduction harness in the session scratchpad (outside the checkout, never committed) that drives the
  installed GSD from scratch repositories, and ran six cases with it.
- Decided the todo's question with the plan's rule and the evidence: the claim holds only for the check-todos step.
- Searched `open-gsd/gsd-core` read-only (every call `gh api --method GET`): no report of that step.
- Wrote UP-0033 with the unpublished issue draft in a verbatim block, and closed the todo with an outcome that answers
  its question.

## Task Commits

1. **Task 1 (tracer): reproduce C1 and C4 end to end** - no commit (nothing in the checkout changes). Harness output:
   two `RESULT` lines, one `IDENTITY` line, ten evidence lines; `git status --porcelain --untracked-files=all` printed
   nothing afterwards.
2. **Task 2: full case matrix, entry points, upstream search, verdict** - no commit (same reason).
3. **Task 3: record, draft and todo closure** - `3d943a3d` (docs). `git show --name-status --no-renames --format= HEAD`:

```text
A	.planning/todos/completed/2026-12-10-check-whether-gsd-query-commit-skips-file-deletions.md
D	.planning/todos/pending/2026-12-10-check-whether-gsd-query-commit-skips-file-deletions.md
A	docs/upstream/0033-gsd-commit-drops-file-deletion.md
```

The first attempt of the commit was stopped by the Vale hook (two spelling findings in the record: "onwards" and
"git's"); the wording was changed and the hooks passed on the second attempt, so there is one commit.

**Plan metadata:** not committed here; the orchestrator commits the SUMMARY.

## Reproduction: output of `repro.sh all`

GSD under test: `@opengsd/gsd-core` 1.24.0 from the main checkout's gitignored install. Every git and node call of a
case ran from the case repository with `env -i`, an explicit `PATH`, `HOME` and `TMPDIR` inside the case directory,
`GIT_CONFIG_NOSYSTEM=1`, `GIT_CONFIG_GLOBAL=/dev/null` and a neutral identity under `.invalid`. `STDERR` was empty in
every case. The harness exit status was 0.

```text
NODE v24.20.0
GIT git version 2.54.0 (Apple Git-157)
IDENTITY {"packageName":"@opengsd/gsd-core","version":"1.24.0"}
C1 CALL query commit c1 --files .planning/notes.md
C1 ANSWER {   "committed": false,   "hash": null,   "reason": "nothing_to_commit",   "skipped_files": [     ".planning/notes.md"   ] }
C1 EXIT 0
C1 STDERR
C1 HEAD A	.planning/REQUIREMENTS.md;A	.planning/STATE.md;A	.planning/config.json;A	.planning/notes.md;A	.planning/todos/pending/t.md
C1 STATUS  D .planning/notes.md
RESULT C1 exit=0 committed=false reason=nothing_to_commit skipped=.planning/notes.md new_commit=no deletion_in_head=no deletion_left=unstaged
C2 CALL query commit c2 --files .planning/notes.md .planning/STATE.md
C2 ANSWER {   "committed": true,   "hash": "37861e3",   "reason": "committed",   "skipped_files": [     ".planning/notes.md"   ] }
C2 EXIT 0
C2 STDERR
C2 HEAD M	.planning/STATE.md
C2 STATUS  D .planning/notes.md
RESULT C2 exit=0 committed=true reason=committed skipped=.planning/notes.md new_commit=yes deletion_in_head=no deletion_left=unstaged
C3 CALL query commit c3 --files .planning/notes.md .planning/STATE.md --raw
C3 ANSWER 061044c
C3 EXIT 0
C3 STDERR
C3 HEAD M	.planning/STATE.md
C3 STATUS  D .planning/notes.md
RESULT C3 exit=0 committed=? reason=raw:061044c skipped=- new_commit=yes deletion_in_head=no deletion_left=unstaged
C4 CALL query commit c4 --files .planning/STATE.md --files-removed .planning/notes.md
C4 ANSWER {   "committed": true,   "hash": "4aedccb",   "reason": "committed" }
C4 EXIT 0
C4 STDERR
C4 HEAD M	.planning/STATE.md;D	.planning/notes.md
C4 STATUS
RESULT C4 exit=0 committed=true reason=committed skipped=- new_commit=yes deletion_in_head=yes deletion_left=none
C5 CALL query commit c5 --files .planning/todos/completed/t.md .planning/STATE.md
C5 ANSWER {   "committed": true,   "hash": "7479ddb",   "reason": "committed" }
C5 EXIT 0
C5 STDERR
C5 HEAD M	.planning/STATE.md;A	.planning/todos/completed/t.md
C5 STATUS D  .planning/todos/pending/t.md
RESULT C5 exit=0 committed=true reason=committed skipped=- new_commit=yes deletion_in_head=no deletion_left=staged
C6 CALL query commit c6 --files .planning/RETROSPECTIVE.md
C6 ANSWER {   "committed": true,   "hash": "a7a7cb5",   "reason": "committed" }
C6 EXIT 0
C6 STDERR
C6 HEAD A	.planning/RETROSPECTIVE.md
C6 STATUS D  .planning/REQUIREMENTS.md
RESULT C6 exit=0 committed=true reason=committed skipped=- new_commit=yes deletion_in_head=no deletion_left=staged
```

Two follow-ups on C5, run with the same harness (`C5B` and `C5C`, not part of `all`):

- `C5B`, a later `query commit` without `--files`: `committed: true`, HEAD lists `D` for `.planning/todos/pending/t.md`,
  status clean. The deletion is taken along under the later message.
- `C5C`, a later `query commit --files .planning/STATE.md`: `committed: true`, HEAD lists only `M` for `STATE.md`, the
  porcelain status still shows `D  .planning/todos/pending/t.md`, and `git ls-tree` of HEAD lists the todo under both
  `completed/` and `pending/`.

## Decision rule and verdict

Rule (Task 2): the claim holds when a deletion that the caller declared (C1 to C3) or that a shipped workflow staged for
that commit (C5, C6, with no later commit step in the same workflow) is missing from the commit while the answer does
not name the path, or when C4 does not record the declared removal. A deletion that the answer lists under
`skipped_files` is the documented guard (#2014 as the code comments cite it, reported since #4454, with `--files-removed`
from #4208 as the supported path) and does not by itself make it hold.

Verdict: **holds, for the check-todos step (C5) only.**

- C1, C2: the answer names the skipped path. The documented guard; C4 commits the same deletion. Not the defect.
- C3: the raw answer is the bare hash. No shipped workflow reads the raw answer of `query commit` (grep of the
  workflows, agents and commands of the install), so it stays an observation.
- C4: records the declared removal. The supported path works.
- C5: the workflow's own staged removal is missing from the commit, the answer is `committed: true` with nothing
  skipped, and no later step of check-todos commits it. This decides the verdict.
- C6: the removal is left out of the `--files RETROSPECTIVE.md` commit, but `complete-milestone.md` has a later step,
  `git_commit_milestone` (line 549 onwards in the install), that runs a plain `git commit` and takes it along. Not a
  defect of that workflow.

## Affected workflow and the command that reaches it

- `gsd-core/workflows/check-todos.md`: `mv` at line 139, `git_commit` step at lines 165 to 172 (`git rm --cached
  .planning/todos/pending/[filename] 2>/dev/null || true`, then `query commit ... --files
  .planning/todos/completed/[filename] "${PLANNING_ROOT}/STATE.md"`). Reached by `/gsd-capture --list`, action "Work on
  it now" (`commands/gsd-capture.md` routes `--list` to check-todos). Every use on a tracked todo with `commit_docs` on
  hits it.
- Other shipped callers that remove or move a tracked file: `execute-phase.md` (line 1387 in the install) and
  `resume-project.md` (lines 389 to 392) declare their removals with `--files-removed`; `cleanup.md` does too.
  `gsd-debugger.md` (around line 955) and `execute-phase/steps/gap-closure-artifacts.md` (line 45) `mv` a debug session
  file and commit only the new path with `--files`; same cause, not reproduced as a case and left out of the draft.

## Upstream search (2026-12-12, `gh api --method GET` only, nothing else touched upstream)

All calls were `gh api --method GET`:

- `search/issues` with `q=repo:open-gsd/gsd-core <terms>` for: `skipped_files`, `files-removed`, `git rm --cached`,
  `check-todos commit`, `todo pending completed commit`, `deletion nothing_to_commit`, `staged deletion commit`,
  `complete-milestone REQUIREMENTS git rm`, `check-todos "Work on it now"`, `capture --list todo moved completed pending
  deletion`, `todos pending completed deletion left staged`, `git rm --cached pending todo commit --files`,
  `gsd-debugger mv resolved commit deletion`, `debug resolved mv commit --files deletion`, `unstaged deletion dangling
  todo pending`, `moved file deletion not committed query commit`, `in:title check-todos`, `in:title files-removed`.
- `repos/open-gsd/gsd-core/issues/2415`, `/2014`, `/4208`, `/4454` (and their comments for #2415, #4208 and #4454) and
  `pulls/4253/files`.
- `releases/latest` (v1.24.0, 2026-11-29), `git/ref/tags/v1.24.0` (commit `9302bb79`), `branches/main` (`a2d97ec0`, the
  merge of the release PR), `commits?path=gsd-core/workflows/check-todos.md&sha=main`, `contents/<file>?ref=<tag, commit
  or main>` for `check-todos.md`, `complete-milestone.md`, `execute-phase.md`, `resume-project.md` and `src/commands.cts`,
  and `contents/.github/ISSUE_TEMPLATE/bug_report.yml?ref=main`.

Result: no report of the check-todos step. Related: #2415 (closed; the same symptom in `execute-phase.md`), #4208
(closed; introduced `--files-removed`, fixed `execute-phase.md` and `cleanup.md`, not `check-todos.md`), #4454 (closed;
`skipped_files`). `check-todos.md` has the same blob at the v1.24.0 tag, at `a2d97ec0` and at the head of `main`, so no
newer text fixes it. Two facts that differ from the plan's context: the tag `v1.24.0` points at `9302bb79`, the parent
of the commit `a2d97ec0` that UP-0031 cites, and the files that matter are identical in both; and `#2014` in this
repository is an unrelated pull request (unbalanced `<step>` tags), so the number that the code comments cite for the
skip guard does not point at the guard.

## Reader line and hand-over of the draft

Reader line (for the reader pass, not in the draft): a GSD maintainer who has not seen the problem, knows the workflows
and `query commit`, and asks first which user action hits it and how bad it is.

The draft is the block in the section "Upstream issue draft" of `docs/upstream/0033-gsd-commit-drops-file-deletion.md`
(status `open`, `upstream: []`, a new issue, not a comment). Its first paragraph enters through `/gsd-capture --list`
and "Work on it now", says what the user sees (HEAD keeps the pending file, the removal stays staged, `query commit`
says `committed: true`), that every use on a tracked todo does it and that nothing is lost. I answered the six
questions of "Check before showing a draft" on it myself and found no "no": the other workflows (debugger, gap
closure), the case matrix and the history of the work stay in the record.

Still pending with the orchestrator, none of it done here:

- the independent reviews of the draft: a fresh agent and Codex, each with a fact pass and a reader pass
  (`docs/tooling.md`, "Reviews");
- the repeated upstream search right before the text goes to the author;
- the author's approval, and then the publication.

Choices the reviewers may want to judge: the Impact is "Minor" (the removal rides along with the next commit without
`--files`, nothing is lost) and How often is "Every time"; the Additional context carries one sentence that points at
#4208.

## Decisions Made

- One record, open, new issue: the closed reports are about the guard itself or about other workflows, so a comment on
  one of them would not reach the maintainers of the check-todos step.
- The record also holds the full matrix (C1 to C6) and the follow-ups, because the todo's own observation (C1) turned
  out to be the documented guard and the record has to say so; the issue draft carries only C5.
- The debugger and gap-closure shapes stay out of the draft, because no case ran for them.
- The extra cases `C5B` and `C5C` were added to the harness to verify two statements of the draft (how bad it is)
  instead of asserting them; `all` still runs the six planned cases.

## Deviations from Plan

None. The plan's six cases, entry-point search, upstream search and record ran as written. Two additions inside the
plan's scope: the harness prints a `STDERR` line per case (evidence only), and the follow-up cases `C5B` and `C5C`
exist (see Decisions Made). The plan's acceptance counts (`2`, `1`, `10`, `6`, `30`) were met: the tracer printed `2`,
`1` and `10`, the full run printed `6` and `30` (the extra `STDERR` line has its own prefix and is not counted).

**Total deviations:** 0 auto-fixed. **Impact on plan:** none.

## Issues Encountered

- The Vale hook of the commit rejected "onwards" and "git's" in the record on the first attempt; reworded, committed on
  the second attempt.

## Known Stubs

None.

## Threat Flags

None. No new network endpoint, auth path or file access outside the plan; nothing was posted upstream.

## Verification

Every command ran in the worktree through `mise x --` where it needs a tool, with `--console=plain`.

| Command | Result | Commit |
| ------- | ------ | ------ |
| `bash <scratchpad>/261212-hgi-repro/repro.sh C1 C4 > tracer.out` and three greps | `2`, `1`, `10` | no repo change |
| `bash <scratchpad>/261212-hgi-repro/repro.sh all > matrix.out` and two greps | exit 0, `6`, `30` | no repo change |
| `git status --porcelain --untracked-files=all` after Tasks 1 and 2 | empty | base `48b2d65a` |
| `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` | first run: `spotlessPrettierCheck` failed on the table of the record; `spotlessApply` fixed it; second run `BUILD SUCCESSFUL` | content of `3d943a3d` (re-run with `spotlessApply checkUpstreamRecords` after the Vale rewording: `BUILD SUCCESSFUL`) |
| pre-commit hooks (format, gitleaks, reuse, typos, vale, editorconfig) | passed on the second attempt | `3d943a3d` |
| `mise x -- scripts/lint.sh` | `lint summary: 11 steps, 11 passed, 0 failed, 0 skipped, 0 partial`, exit 0 | `3d943a3d` |
| `git cat-file -e HEAD:<pending path>` | exit 128 (absent in the committed tree) | `3d943a3d` |
| `git cat-file -e HEAD:<completed path>` | exit 0 | `3d943a3d` |
| acceptance greps of Task 3 (front matter 4, sections 7, no Contract / CodeRabbit / comment 0, draft section 1, Target and Title 2, one block, entry point 1, footer 1, self-contained 0, status 1, UP-0033 in the todo 1, `status: completed` 1, `completed:` 1, `## Outcome (` 1) | all as expected | `3d943a3d` |
| `$HOME`, user name and e-mail pattern greps on the record and the todo | `0` for each | `3d943a3d` |

Qodana was not run: no Kotlin or Gradle file changed. The architecture suites did not apply: nothing under
`docs/event-model/`, `docs/catalogues/`, `docs/adr/`, `backend/` or `tooling/` changed.

## Next Phase Readiness

The draft is ready for the orchestrator's reviews. Nothing else in this repository depends on this plan.

## Self-Check: PASSED

- `docs/upstream/0033-gsd-commit-drops-file-deletion.md`: FOUND
- `.planning/todos/completed/2026-12-10-check-whether-gsd-query-commit-skips-file-deletions.md`: FOUND
- pending todo file: absent from the committed tree, as intended
- commit `3d943a3d`: FOUND in `HEAD`

## Orchestrator follow-up: reviews of the issue draft (2026-12-12)

Four runs reviewed the draft (`docs/tooling.md`, section Reviews): a fresh agent and Codex (`gpt-6.2-sol`, effort high)
for the facts, and `claude -p --safe-mode` (sonnet) and Codex for the reader pass, with the reader line "a GSD maintainer
who has not seen the problem, knows the workflows and `query commit`, and asks first which user action hits it and how
bad it is". Triage by one question: does the change make the meaning fuller or clearer for the reader.

Accepted:

- HIGH (fresh agent, Codex): the reproduction called `node .claude/gsd-core/bin/gsd-tools.cjs` in a fresh repository
  that has no install, so it failed with `MODULE_NOT_FOUND`. It now uses `"$GSD_TOOLS"`, the absolute path of the
  install, in the draft and in the record's Minimal reproduction.
- The setup and the workflow's own commands were one block, so neither reader could tell which lines the workflow runs
  (fresh agent, both reader passes). Two blocks now, the second named as the workflow's `mv`, `STATE.md` update and
  `git_commit` step.
- The log was not the full output and not labelled by command (fresh agent, Claude reader). It is now a transcript with
  `$` lines, the `rm '...'` line of `git rm --cached` included, rerun with `env -i` on 2026-12-12 (hash `65bf390`).
- The implementation sentence of "What happened?" moved to Additional context, which now also says what
  `--files-removed` does and cites #2415 (fresh agent, Claude reader).
- "leaves it out again" was unclear (Claude reader): rewritten as "leaves it staged once more".
- Expected no longer offers "or GSD says that it left the removal out" (Codex): one commit records the whole move.
- The workaround asked the user to change a call inside the workflow; it is now a recovery after the action, `git commit
  -m ... -- <pending path>`, verified in the same `env -i` run (Codex).
- The three optional form fields that said `_No response_` are left out (both reader passes); the form marks them not
  required.

Declined, with the reason:

- Cut "Nothing is lost ..." (Codex): the Claude reader named it the only sentence that says how bad the problem is, which
  is the first question of the reader line.
- Scope "Every time" to the reproduction (Codex): steps 1 to 3 state the setup, and the form's option is the plain
  value.
- Drop the AI footer (both reader passes): a project rule for every upstream text.
- Leave the privacy checkbox unchecked (Codex): the author checks the final body before approving it.
- New title wording (Codex): the current title already says what is left out.

For the author: the field "Installation Method: Updated from a previous version" could not be checked by any reviewer.
