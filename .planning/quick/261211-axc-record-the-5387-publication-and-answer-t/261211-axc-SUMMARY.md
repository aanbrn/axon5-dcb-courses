---
quick_id: 261211-axc
status: complete
---

# Quick task 261211-axc: summary

The publication of 2026-12-11 on AxonIQ/AxonFramework#5387 and #5392 is recorded, and the answer to the third
CodeRabbit review of #5387 (review 6290923839 at `4555efa250`) is prepared, reviewed and recorded in UP-0004. Nothing
was pushed or posted: publication waits for the author's approval and is recorded through `/gsd-fast`.

## Task 1: the publication record

- Live state read with GET only: both pull requests open at their published heads, no maintainer activity. Path:
  continue.
- UP-0004 records the fast-forward of the fork branch `96d4593207` to `4555efa250`, the body edit and the comments on
  #5392 and #5387, with the facts of the publishing session marked as such; UP-0020 points at both comments.

## Task 2: the fixes

- Verification of the three findings against the code, and a probe of finding 2 (a value class wrapping a `Map` or a
  `List`) before any wording.
- Four `[#5328]` commits on `4555efa250` in the upstream worktree, none rewriting it:
  - `66c516d0cf` separates delegation from failure in the guide and the KDoc (inline comment 4881477583);
  - `1798969d62` describes the old tags of value classes wrapping collections, with a test row (inline comment
    4881477590);
  - `8b12b4b139` restricts the migration options on `AggregateBasedJpaEventStorageEngine` (architecture finding);
  - `f2ec1bb865` states the contract boundary: beyond the listed differences, nothing that `AnnotationBasedTagResolver`
    does not support, and a tag that core rejects is rejected too. It also documents the boxed getter of
    `@JvmExposeBoxed` (author decisions of 2026-12-11).
- Gates on `f2ec1bb865` against live upstream `main`: `verify` on JDK 21, 41 resolver tests on JDK 25, each commit
  alone, formatter, Qodana with planted probe (one new accepted-kind `UnusedSymbol`), local CodeRabbit runs 18 to 21
  (the last without new findings).

## Task 3: texts, reviews and record

- Part 1: replies to both inline comments, a comment on the architecture finding, a comment that asks `@smcvb` whether
  tags on static members are intended (author decision), and the body edit. Fresh-agent rounds 1 to 3 (the author was
  asked after the major findings of rounds 1 and 2) and a Codex review, each finding fixed or answered.
- Deviation from the plan: the drafts verify line that forbids a line starting with `@` runs with
  `draft-comment-static-members.md` excluded, because the author decided to ask a maintainer and the comment must open
  with the mention (`handoff.md`, `## Deviation from the plan`).
- Part 2 (executor): the search right before the texts found nothing new; UP-0004 holds the verification, the commits
  with their final sentences, the gates, the reviews with their dispositions, the five texts verbatim and the
  publication plan; `checkUpstreamRecords`, `spotlessCheck` and `scripts/lint.sh` green.

## Verification

`261211-axc-VERIFICATION.md`: passed, 7 of 7 must-haves, with the recorded deviation accepted.

## Open points for the author's approval

- The four commits, the two replies, the two comments and the body edit, as recorded in UP-0004.
- The body edit also corrects "members declared in Java classes", an extra correction outside the new commits.
- Qodana: one new accepted-kind `UnusedSymbol` on the `ComputedLabel` fixture that only reflection reads.

## Publication plan

Read #5387 again right before and stop on a new head, a maintainer response, a new CodeRabbit review or a live body that
differs from the edit's base. Push the four commits as a fast-forward from `4555efa250` without a force-push and check
the head the pull request shows; edit the body; post the reply to 4881477583, the reply to 4881477590, the architecture
comment and the static-members comment, each with its paragraphs joined into one line and the words checked unchanged;
read everything back; record the publication through `/gsd-fast`.
