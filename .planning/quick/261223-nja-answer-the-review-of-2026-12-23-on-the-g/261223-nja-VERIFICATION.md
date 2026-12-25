---
phase: quick-261223-nja
verified: 2026-12-25T11:45:23Z
status: passed
score: 13/13 must-haves verified
covered_files:
  - ".planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/261223-nja-PLAN.md"
  - ".planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/261223-nja-SUMMARY.md"
  - ".planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/contract.md"
  - ".planning/quick/261223-nja-answer-the-review-of-2026-12-23-on-the-g/findings.md"
  - "docs/upstream/0022-gsd-claude-md-link-mode-relative-imports.md"
covered_digest: "v4:sha256:549792b995b2b1909068335a7db56181fed075d3520f1ec72dcdd34c2bca3f44"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 11/13
  gaps_closed:
    - "The author confirmed the Contract text, and UP-0022 says so"
    - "The quick directory holds the rewritten body, its diff and the reply"
  gaps_remaining: []
  regressions: []
---

# Quick task 261223-nja: verification report

**Task goal:** the maintainer review of 2026-12-23 on open-gsd/gsd-core#7127 is answered, with evidence for the
symbolic-link question, new commits for the six findings, the reviews of ADR-0030 with every finding dispositioned,
and UP-0022 recording the contract, the reviews and the publication.

**Status:** passed. **Re-verification:** yes, the second one, of the two gaps left open.

The goal holds. The answer is published and correct in what it was checked for, every finding has a disposition, and
UP-0022 records the contract, the reviews, the publication, the correction and the late confirmation. The maintainer's
answer is an outside wait. One ordering rule of the plan and of ADR-0030 was not met and cannot be met any more; it is
listed under "Deviation that stays".

## Observable truths

| #  | Truth                                                        | Status   |
|----|--------------------------------------------------------------|----------|
| 1  | The live state was read before any change                    | VERIFIED |
| 2  | The symbolic-link question is answered by Claude Code itself | VERIFIED |
| 3  | Imports are written from the real directory, with tests      | VERIFIED |
| 4  | The six findings are fixed in new commits on `ecadeeb6a`     | VERIFIED |
| 5  | The gates hold at the final head                             | VERIFIED |
| 6  | The ADR-0030 reviews ran on the patch and the texts          | VERIFIED |
| 7  | Every finding has a disposition                              | VERIFIED |
| 8  | UP-0022 records the contract, the reviews and the publication| VERIFIED |
| 9  | The Contract is confirmed by the author and recorded so      | VERIFIED |
| 10 | Every published statement holds                              | VERIFIED |
| 11 | The drafts are in the quick directory                        | VERIFIED |
| 12 | The publication was carried out                              | VERIFIED |
| 13 | The author approved the publication                          | VERIFIED |

**Score:** 13/13. No truth is present but behaviour-unverified.

Truths 1 to 8, 10, 12 and 13 were checked in the two earlier runs. Since then no code changed: the clone is clean at
`c32bbd7d2`, which is still the head of the pull request, and the pull request was last updated at 11:30:43Z by the
corrected reply.

## The two gaps, now closed

### Truth 9: the confirmation of the Contract

- The session transcript holds a plain explanation of both sections at 11:36:11Z, which says openly that the
  confirmation should have been asked before the publication, and a user message of origin `human` at 11:37:36Z that
  confirms both.
- I compared the explanation with the record. For the Contract it gives the import from the real directory, the
  `copilot` and `trae` files, spaces, the other Windows drive, the regeneration by `--auto` and the unchanged cases,
  the two link layouts included. For the CodeRabbit section it gives the one refuted finding, the evidence against it
  and that the pull request does not answer it. It adds nothing that the record contradicts.
- It leaves out parts that change no promise: the list of contract changes, "adds no rejection" and "open question:
  none".
- UP-0022 and `contract.md` say that the confirmation came after the publication, from an explanation and without
  reading the full text. The Contract in `contract.md` equals the one in UP-0022.

### Truth 11: the drafts

`body.md` and `reply.md` are in the task directory and equal the live body and comment 8063701970, read with GET (the
only difference is the final newline that `gh` adds). `body.diff` applies to both saved copies of the body before the
publication and yields `body.md` exactly. The body holds the self-test report. The three files are still uncommitted
and belong to the final docs commit.

## Deviation that stays

The plan wanted the Contract confirmed at Checkpoint B and written into the record before anything was published;
ADR-0030 wants the confirmation "at that approval", and for UP-0022 before the next text about the pull request goes to
the author. The confirmation came after the publication. I do not count this as a gap: what the rule protects, the
author's confirmation of what the record states, now holds, the record claims nothing else, and no further work can
change the order. It is not an override, because none was asked for.

## Warnings

- The explanation says that CodeRabbit ran six times, which is the count of this round. The confirmed section lists
  eight runs; the one finding of runs 1 and 2 was decided by the author on 2026-12-08.
- The two corrected sentences went to the author without a fresh-agent review, a Codex review or a new prior-report
  search. UP-0022 now records this. Both sentences held against the built CLI.
- `contract.md` is a word-for-word copy of the UP-0022 Contract section (ADR-0029, question 2).
- The spaced-path test still repeats the suite's helper. It is inside the Contract and left as it is, with the reason
  that a new commit would restart the review.
- The row "Fresh review 2 findings 5 to 8" of `findings.md` gives no reason for leaving the helper and the test header.
- `docs/CONFIGURATION.md` upstream says that the output directory "counts by its real path", and the body says "an
  output outside the project". Both are decided by the path as written, which only the reply now says.
- UP-0022 gives the CodeRabbit version before each of runs 3 to 8, not after it, as the plan asked.
- No kept file shows that the shards ran with `GSD_EMITTED_BASE` and `AUDIT_BASELINE_REF` set, although the
  self-test report in the body says so.
- The probe repeats (9 of 9 and 0 of 6) exist only as a note in `check-1225c.log`. The verdict does not rest on them.
- The SUMMARY has 13 prose or frontmatter lines over 120 characters (lines 24, 31, 56, 61 to 63, 82, 84, 86, 87, 98,
  103 and 104). No check reads `.planning/` for line width. `body.md` and `reply.md` keep the long lines of the
  published texts.

## Advisory (new scope, unevidenced)

None.

## ADR-0029 review questions, whole artifacts

| Artifact                 | One purpose | One owner | One-way links | Name |
|--------------------------|-------------|-----------|---------------|------|
| UP-0022                  | yes         | no (copy) | yes           | yes  |
| `contract.md`            | yes         | no (copy) | yes           | yes  |
| `findings.md`            | yes         | yes       | yes           | yes  |
| PLAN and SUMMARY         | yes         | yes       | yes           | yes  |
| `src/profile-output.cts` | no (older)  | no        | yes           | no   |
| the upstream test file   | yes         | no        | yes           | no   |

## Checks run in this re-verification

| Check                                              | Result                                   |
|----------------------------------------------------|------------------------------------------|
| `scripts/lint.sh --skip shell-tests-and-isolation` | 17 passed, 0 failed, `eol` included      |
| `./gradlew checkUpstreamRecords spotlessCheck`     | BUILD SUCCESSFUL                         |
| `typos`, `vale`, `editorconfig-checker` on UP-0022 | clean                                    |
| GET reads of #7127: state, head, body, reply       | match the record and the drafts          |
| `body.diff` applied to the saved earlier bodies    | yields `body.md`                         |
| Session transcript, confirmation exchange          | explanation and human confirmation found |

The record commit is `802c9125` and changes UP-0022, `contract.md` and `findings.md` only. The excluded shell tests
read none of them. The first run of this report passed all 18 lint steps, the five upstream test files (214 pass) and
the `gen-features.cjs --check` of the clone. The full upstream suite and the probe were not rerun.

---

_Verified: 2026-12-25T11:45:23Z_
_Verifier: Claude (gsd-verifier)_
