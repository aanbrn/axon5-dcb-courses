---
phase: quick-261212-hgi
verified: 2026-12-12T12:00:00Z
status: passed
score: 9/9 must-haves verified
covered_files:
  - ".planning/quick/261212-hgi-do-the-todo-planning-todos-pending-2026-12-10-check-whether/261212-hgi-PLAN.md"
  - ".planning/quick/261212-hgi-do-the-todo-planning-todos-pending-2026-12-10-check-whether/261212-hgi-SUMMARY.md"
  - ".planning/todos/completed/2026-12-10-check-whether-gsd-query-commit-skips-file-deletions.md"
  - "docs/upstream/0033-gsd-commit-drops-file-deletion.md"
covered_digest: "v4:sha256:8fd2f17717e31323d472c7b9127f1f11e8b0eb4bbd2885fd64ccf0614ddc101b"
behavior_unverified: 0
overrides_applied: 0
re_verification: false
---

# Quick 261212-hgi: Does `gsd query commit` drop a file deletion? Verification Report

**Goal:** Reproduce in a scratch repository whether `gsd query commit` drops a file deletion; if it holds, record an
upstream record under `docs/upstream/` per ADR-0013 without publishing anything; close the todo with an outcome.
**Verified:** 2026-12-12
**Status:** passed
**Re-verification:** No, initial verification

## Goal Achievement

### Observable Truths

| #   | Truth | Status | Evidence |
| --- | ----- | ------ | -------- |
| 1 | The reproduction ran on the pinned GSD in scratch repositories outside the checkout, with `env -i` and an allowlist, and left this checkout untouched | VERIFIED | I reran `repro.sh all` from the main checkout. It printed `IDENTITY {"packageName":"@opengsd/gsd-core","version":"1.24.0"}`, Node v24.20.0 and git 2.54.0, and exited 0. The harness reads the version from the install's `VERSION` file and exits 2 on a mismatch. `git status --short` before and after showed no change in tracked files from my runs (the untracked files that appeared are the sibling verifiers' reports). |
| 2 | Six cases ran and each has its evidence | VERIFIED | My rerun reproduces every case: C1 `nothing_to_commit`, `skipped_files=[notes.md]`, deletion left unstaged. C2 `committed:true` with `skipped_files`, no `D` in HEAD. C3 bare hash, no `D`. C4 `--files-removed` gives `D` in HEAD and a clean status. C5 `committed:true`, no skipped files, HEAD has only `M STATE.md` and `A completed/t.md`, status `D  pending/t.md`. C6 `committed:true`, status `D  REQUIREMENTS.md`. These match the SUMMARY, apart from the abbreviated hashes. |
| 3 | The verdict follows the decision rule | VERIFIED | C1 and C2 name the path under `skipped_files` and C4 commits the same deletion, so they are the documented guard. C5 is a staged deletion of a shipped workflow, missing from the commit with no skipped path in the answer. The installed `check-todos.md` has no later commit step. C6 is excluded because `complete-milestone.md` `git_commit_milestone` runs a plain `git commit -m` that takes the staged removal along. I confirmed this in the installed copy and at the upstream commit (line 549 and line 554). So "holds for check-todos only" is the correct verdict under the rule. |
| 4 | open-gsd/gsd-core was searched with GET requests only, nothing published | VERIFIED | I repeated the searches with `gh api --method GET`: `check-todos`, `todo pending completed removal commit`, `"git rm --cached"`, `Work on it now` and `start work on todo`. None finds a report of the check-todos step. Facts in the record check out: #2415 is closed (the same symptom in `close_phase_todos`), #4208 is closed and fixed by #4253 whose file list does not contain `check-todos.md`, #4454 is closed and fixed by #4538, and #2014 is an unrelated PR about `<step>` tags. #5817 and #6983 are closed and #7058 is open, and all three are about `--files-removed` in other checks. `check-todos.md` has the same blob sha (`c7b4243f`) at `a2d97ec0` and at `main`. `v1.24.0` points at `9302bb79`, the parent of `a2d97ec0`, as the record says. I wrote nothing upstream. |
| 5 | `docs/upstream/0033-...md` exists with the required front matter and sections, and no Contract, CodeRabbit section or template comment | VERIFIED | The front matter greps give 4 of 4 (`UP-0033`, `gsd`, `1.24.0`, `workaround: false`), `status: open`, `upstream: []`. The 7 required sections are present, plus Prior reports and Upstream issue draft. There is no `<!--`, no Contract and no Local CodeRabbit review. The Symptom starts from `/gsd-capture --list` and "Work on it now". A grep for `/Users/`, user name, e-mail, token and scratchpad paths finds nothing. `checkUpstreamRecords` passes (BUILD SUCCESSFUL on the current tree). |
| 6 | The Upstream issue draft is a verbatim publishable block in the form of the bug report form, entering through the public entry point, self-contained | VERIFIED | One four-backtick `markdown` block with `Target:`, `Status on 2026-12-12: not posted`, and `Title:`. The sections are the form's labels in order, and I confirmed against the form on `main` that the labels match, that the dropdown values (`Claude Code`, `Updated from a previous version`, `Every time (100% reproducible)`, `Minor — Cosmetic or edge case`) are real options, and that both checkboxes are ticked. The first paragraph of "What happened?" enters through `/gsd-capture --list` and "Work on it now", says what the user sees and that nothing is lost. It does not point at this repository. The permalinks (`check-todos.md` L165-L172, `commands.cts` L2846-L2853, L2413, `execute-phase.md` L1393, `resume-project.md` L389-L392) are correct at `a2d97ec0`; I fetched each file at that commit and read those lines. The draft's own claims (C5 transcript, C5B commit without `--files` takes the removal along, C5C commit with `--files` leaves it staged) reproduce. |
| 7 | The executor ran no review of the draft; the SUMMARY hands it over and says what is still pending | VERIFIED | The SUMMARY section "Reader line and hand-over of the draft" gives the reader line and lists the pending reviews, the repeated search and the author's approval. The orchestrator follow-up section records four review runs, and commit `cbf05d64` applied the accepted findings. The record states that the repeated search before the author and the author's approval are still to come. |
| 8 | The todo sits under `completed/` with `status: completed`, a `completed:` date, an `## Outcome (<date>)` section whose first sentence answers the question, and the closing commit records the pending file as `D` | VERIFIED | The file has `completed: 2026-12-12`, `status: completed` and `## Outcome (2026-12-12)`. Its first sentence is "Not through `--files` alone, but yes in one shipped workflow: ...", which answers the todo's question. The outcome names UP-0033 and the record path. Commit `3d943a3d` (an ancestor of HEAD) shows `A completed/...`, `D pending/...` and `A docs/upstream/0033-...`. `git cat-file -e HEAD:<pending path>` exits 128, and the pending path is absent on disk. |
| 9 | `checkUpstreamRecords spotlessCheck` and `scripts/lint.sh` pass on the committed content | VERIFIED (partly by claim) | I ran `mise x -- ./gradlew checkUpstreamRecords --console=plain` and it succeeded. I did not rerun `spotlessCheck` or `lint.sh`: a full Gradle build is running in the background. The SUMMARY records both as passed at `3d943a3d`, with lint at `11 passed, 0 failed`. The later commit `cbf05d64` changed only the draft text and went through the pre-commit hooks. |

**Score:** 9/9 truths verified (0 behavior-unverified)

### Required Artifacts

| Artifact | Expected | Status | Details |
| -------- | -------- | ------ | ------- |
| `docs/upstream/0033-gsd-commit-drops-file-deletion.md` | Upstream record with unpublished draft | VERIFIED | Exists, substantive (about 290 lines), validated by `checkUpstreamRecords`. |
| `.planning/todos/completed/2026-12-10-check-whether-gsd-query-commit-skips-file-deletions.md` | Closed todo with outcome | VERIFIED | Present in HEAD, with the outcome section. |
| `.planning/todos/pending/2026-12-10-...md` | Absent | VERIFIED | Absent on disk and in the HEAD tree. |

### Key Link Verification

| From | To | Via | Status | Details |
| ---- | -- | --- | ------ | ------- |
| Completed todo Outcome | UP-0033 record | names `UP-0033` and `docs/upstream/0033-gsd-commit-drops-file-deletion.md` | WIRED | The path exists. |
| UP-0033 record | `courses.governance.gradle.kts` `checkUpstreamRecords` | front matter and id/file-number validation | WIRED | The task passes. |

### Behavioral Spot-Checks

| Behavior | Command | Result | Status |
| -------- | ------- | ------ | ------ |
| Six cases and the pinned identity | `bash repro.sh all` (from the main checkout) | the same answers as the SUMMARY, exit 0 | PASS |
| Draft's follow-up claims | `bash repro.sh C5B C5C` | C5B: `D pending/t.md` in HEAD, clean status. C5C: still `D  pending/t.md` staged | PASS |
| Upstream record validation | `./gradlew checkUpstreamRecords` | BUILD SUCCESSFUL | PASS |

### Requirements Coverage

| Requirement | Source Plan | Status | Evidence |
| ----------- | ----------- | ------ | -------- |
| UPS-01 (upstream record per ADR-0013) | 261212-hgi-PLAN | SATISFIED | UP-0033 exists and validates. |
| UPS-03 (draft kept, nothing published) | 261212-hgi-PLAN | SATISFIED | The draft is in a verbatim block with status "not posted". All my upstream calls were GET. |

### Anti-Patterns Found

None blocking. No TODO, FIXME or XXX markers in the two files of the item. No secrets or local paths.

### Notes (non-blocking)

- Info: the draft omits the three optional form fields GSD Configuration, GSD State and Runtime settings.json. The plan's
  Task 3 action asked for `_No response_` for them. All three are `required: false` in the form, and the draft is
  complete for a `gh issue create` body without them, so this is not a gap. If the author wants a literal copy of the
  form, they can add three `_No response_` sections.
- Info: the "Observed with ... on macOS" and Runtime/Shell values in the draft describe the author's environment and are
  accurate for the run.
- Info: the Impact is "Minor" and the frequency "Every time"; both are supported by C5, C5B and C5C.
- Info: the second finding in the todo outcome (the #2014 number in the code comments points at an unrelated PR, and
  `gsd-debugger.md` and gap-closure `mv` a tracked file and commit only the new path) is recorded for the author and is
  not a second record, as the plan required.
- Boundary of this verification: the repeated upstream search just before the text goes to the author, and the author's
  approval, belong to the orchestrator and are still pending by design. My search today found no new report.

### Human Verification Required

None for the goal of this item. The publication decision is the author's and is outside the item's scope.

### Gaps Summary

No gaps. The reproduction is real and repeatable, the verdict follows the stated rule (the documented `--files` guard
does not make the claim hold, the check-todos step does), the record and the draft are accurate against the upstream
source at the cited commit, the todo is closed with the pending file recorded as deleted, and nothing was published.

---

_Verified: 2026-12-12_
_Verifier: Claude (gsd-verifier)_
