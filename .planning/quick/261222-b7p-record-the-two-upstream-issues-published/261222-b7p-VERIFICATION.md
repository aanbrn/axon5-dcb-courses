---
phase: quick-261222-b7p
verified: 2026-12-22T02:30:00Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/quick/261222-b7p-record-the-two-upstream-issues-published/261222-b7p-PLAN.md
  - .planning/quick/261222-b7p-record-the-two-upstream-issues-published/261222-b7p-SUMMARY.md
  - .planning/todos/pending/2026-12-17-keep-axoniq-testcontainer-off-the-runtime-classpath.md
  - docs/upstream/0004-tag-resolver-value-classes.md
  - docs/upstream/0037-axoniq-testcontainer-compile-scope.md
covered_digest: "v4:sha256:7cd18693097d6e70e4dc80eec70b1c1a90f508fdf7f0565cf2f6f4b8101fa0f3"
behavior_unverified: 0
---

# Quick task 261222-b7p: Verification Report

**Goal:** Record the two upstream issues published on 2026-12-22 (AxonIQ/axoniq-framework#889, AxonIQ/AxonFramework#5421 with the reply 5010200101), as UP-0037 and an extended UP-0004, and mark G7a and U3 done in the work plan, one owner per fact (ADR-0029).
**Verified:** 2026-12-22 on branch `gsd/phase-4-upstream-1222`, HEAD `3c31c8cf`
**Status:** passed
**Re-verification:** No

## Observable truths

| # | Truth | Status | Evidence |
| - | ----- | ------ | -------- |
| 1 | UP-0037 records the defect, #889, the posted text equal to the live body, both searches, the reproducer, the review table, the facts for the author | VERIFIED | Front matter has id UP-0037, product axon, 5.4.3, reported, `workaround: false`, upstream #889, reported 2026-12-22. One four-backtick fence under `<!-- prettier-ignore -->`; its content equals the live body of #889 (read with GET: open, no label, 0 comments, created 00:40:53Z, `updated_at` equal to `created_at`). 21 jars and 66,476,940 / 39,379,484 are present. The review table has 11 rows, which match the 11 rows of `review-dispositions.md` one for one. The search section holds both searches in order. The facts for the author on `@ServiceConnection` are in Root cause. |
| 2 | UP-0004 records #5421 and reply 5010200101 (posted texts equal to the live bodies), the review table, the approval, the search before #5421, #5421 in the front matter, step 3 done | VERIFIED | The new section is the last heading of the file. Fences 4 and 5 of the file equal the live #5421 body and the live reply 5010200101 body (reply: created 01:04:08Z, `in_reply_to_id` 4966347274). The table has 16 Issue/Reply rows, and spot checks of the Codex fact, reader and reply outputs agree with the rows. Front matter lists #5421. Item 3 of the Next steps of 2026-12-21 starts "Done on 2026-12-22". Prior reports has the #5421 search and #3761. |
| 3 | Work plan marks G7a and U3 done with links, the Waits rows are current, G7 cites UP-0037; the todo points to UP-0037 and stays pending | VERIFIED | The `git diff` shows exactly these edits: 9 added lines and 4 deleted lines in the note, 7 added lines and 0 deleted in the todo. The todo is still under `pending/`. |
| 4 | One owner per fact (ADR-0029) | VERIFIED | The defect, #889 and its numbers live only in UP-0037. #5421 and the reply live only in UP-0004. The work plan and the todo carry the link, the date and a one-line state. The Gson correction in the todo is a one-sentence pointer to UP-0037 (Root cause). |
| 5 | Only the four files change outside `.planning/quick`; nothing posted, edited or pushed upstream; all checks pass | VERIFIED | `git diff --name-only` from the merge base `8a8ebc3c` lists the four files plus the `.planning/quick` PLAN and COVERAGE. The live issues show no edit (`updated_at` equals `created_at`) and no comment. The task commits are not on `origin`; the remote branch is at the plan commit `40564f99`. |

## Checks run

| Check | Result |
| ----- | ------ |
| Task 1, 2 and 3 verify commands of the PLAN (run as written, with the trailing gradle and lint calls cut and run once below) | exit 0 each |
| Byte equality, independent re-check in Python: fence of UP-0037 against the body of #889, last two fences of UP-0004 against the body of #5421 and the reply (GET only) | all three equal without the final newline |
| `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain` | BUILD SUCCESSFUL |
| `mise x -- scripts/lint.sh editorconfig typos vale latin-script eol link-cycles` | 6 steps passed, 0 failed (Vale: 3 warnings in `docs/agent-skills-survey.md`, outside this task) |
| POM facts read live: autoconfigure lines 224-229 compile and 235-245 optional at `axoniq-5.4.3`; `axoniq-testcontainer` POM gson 38-41, testcontainers 43-48, junit 50-54, awaitility 55-59; connector 75-80 test; `main` at `0c5ac52f` lines 235-240; #566 closed PR, #221 and #3761 open issues | all match the records |
| Local paths in added lines, `#<digit>` in the three commit messages, Co-Authored-By trailer on each | none, none, present |

## Requirements

UPS-01 and UPS-03: satisfied. The records hold the state and the next step of each case, and nothing was published without the author's approval.

## Anti-patterns

None. No debt markers were added.

## Notes (information only)

- The reproducer numbers, the search queries of 2026-12-21 and the review dispositions of #889 come from the orchestrator's inputs and `review-dispositions.md`. They cannot be re-run here. The record matches those inputs.
- Gradle daemons from earlier builds were running before this check. No background command was started by the verifier.

## Gaps

None.
