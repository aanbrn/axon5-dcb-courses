---
phase: quick-261226-ump
verified: 2026-12-27T10:50:16Z
status: passed
score: 14/14 must-haves verified
covered_files:
  - ".claude/skills/contribute-to-gsd-core/SKILL.md"
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/261226-ump-record-a-fingerprint-of-each-managed-cla/261226-ump-PLAN.md"
  - ".planning/quick/261226-ump-record-a-fingerprint-of-each-managed-cla/261226-ump-SUMMARY.md"
  - "docs/upstream/0034-gsd-claude-md-section-fingerprint.md"
covered_digest: "v4:sha256:40c64fdb6ca2067669fd17637069e60c3a9517fb54ca3eee7b21c8ac143ecc11"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: passed
  previous_score: 14/14
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 261226-ump: verification report

**Goal:** `generate-claude-md --auto` of GSD tells a section that GSD wrote from one that a person edited, and the change
is ready except for the maintainer's answer, the author's approval and the push.

**Status:** `passed`. The notes below block nothing.

**Re-verification:** yes, of commit `de0c31b5` in UP-0034, of the merge `779d28c3` and of commit `63178c0e` in the work
plan. The patch is still `b38f76dc7e`, so its test, probe and lint results stand and were not repeated.

Below, U is `/Users/afanasyev/.cache/gsd-7206/wt`, base `c8727bc0c7`. Line numbers without a file name belong to
`docs/upstream/0034-gsd-claude-md-section-fingerprint.md`.

## The two sentences and the merge

| Item                                                                            | Result                                   |
| ------------------------------------------------------------------------------- | ---------------------------------------- |
| Line 424, the contract: a marker quoted in front of its section can be taken    | True: `updateSection` takes the first    |
| Line 924, the body: the second exception for the text outside the sections      | True, whoever quoted the marker          |
| Merge `779d28c3` of `origin/main` at `b7195a8d`, into the files of the task     | No change; no conflict was resolved      |

Both sentences rest on the own runs of the earlier reports. A quoted start marker made a plain run delete the text up to
the section, and a quoted end marker made it repeat that text. "Can" is right: in the usual order of sections a quote
from a source is gone before the quoted section is written. These close the two notes of the last report.

The SUMMARY changed after that, in two front matter fields, and both hold. `plan_head_after: de0c31b5` is the last commit
of the task before the merge. `commits: 9` is six non-merge commits of the lane in `7a458506..de0c31b5`, those of `main`
left out (`1d1a769e`, `b9f7ff9a`, `247cf79f`, `6166849a`, `ebc46c6f`, `de0c31b5`), and three in U (`5f289af785`,
`8027f8f883`, `b38f76dc7e`). The record commit of the SUMMARY and this report comes after them and is not counted, and
neither is `63178c0e`.

The line of unit UG2 in the work plan matches UP-0034. The record holds the contract, the reviews of 2026-12-27 with the
local CodeRabbit review, and the draft. Its list of what is left has the maintainer's answer, the rebase that the moved
`next` asks for, the author's approval and the push, in that order.

## Observable truths

| #   | Truth of the plan                                                               | Status   | Evidence                                                                                                        |
| --- | ------------------------------------------------------------------------------- | -------- | --------------------------------------------------------------------------------------------------------------- |
| 1   | A fingerprint of the text on disk in every managed start marker                 | VERIFIED | Tests take the digest from the file and pass                                                                    |
| 2   | `--auto` regenerates an unedited section, and a second run changes no byte      | VERIFIED | Tests pass, among them the property test over changing sources                                                  |
| 3   | `--auto` keeps and names an edited section, unless it holds the current text    | VERIFIED | Tests pass                                                                                                      |
| 4   | Without a recognized fingerprint, judged as on `next`                           | VERIFIED | Tests for the four malformed forms; `probe.cjs` skips the same sections as the base                             |
| 5   | Byte for byte beside a large section, above 2 MiB and with CRLF                 | VERIFIED | Earlier own run: the head keeps all three, the base changes each                                                |
| 6   | A run without `--auto` regenerates every section                                | VERIFIED | Test and code                                                                                                   |
| 7   | A merge conflicts on the start marker alone, and `--auto` corrects the hash     | VERIFIED | Earlier own run of `probe.cjs`: 3 merges, no violation                                                          |
| 8   | The new tests fail without the change, and the one that passes is a `(control)` | VERIFIED | 27 of 98 fail on the base, 70 of 70 old ones pass. The plan said 22 of 93; the reviews added tests              |
| 9   | The texts describe the change, and the three lints pass                         | VERIFIED | Sentences above. The three lints passed on a clone of the same commit                                           |
| 10  | The full suite passed on the last commit, in two halves                         | VERIFIED | Both halves name `b38f76dc7e`: 84,942 tests, 84,587 passed, 0 failed, 354 skipped                               |
| 11  | The skill names the newest `next` and holds what the later reviews add          | VERIFIED | It cites review 6513307949 and names `c8727bc0c7`, the newest at its commit, see note 1                         |
| 12  | All combinations and the merge ran against the base without violation           | VERIFIED | 240 combinations, 3 merges, 0 violations                                                                        |
| 13  | UP-0034 holds contract, comment, gate, declined variant, checks, reviews, draft | VERIFIED | All parts are there. The new commit adds no statement of the exception, so the declined list stays complete     |
| 14  | Nothing pushed, commented or edited on GitHub by this plan                      | VERIFIED | Earlier read: no branch in the fork, no pull request, the comment of 2026-12-26 on #7206 is the last, no answer |

**Score:** 14 of 14, with 0 truths present but not exercised.

Artifacts and key links are all present and wired, and none of their files in U changed.

## Meant to be open

No gaps: `<ANSWER>` in the body, the three empty scope boxes, the maintainer's answer, the author's approval and the
push.

## Notes

1. **Open on purpose: `next` moved** to `f75f491cbc` (#7774, #7778), none in a changed file. Step 3 of the record rebases
   and repeats the checks right before publication. #7774 changes the checks of shipped texts, so `lint:ci` counts
   again only after that rebase.
2. **Accepted by the orchestrating session: test placement.** Two property tests of #7206 stand under the title of #7040
   (`tests/claude-md.test.cjs` lines 1092, 1138-1188 in U), beside the tests of the behaviour that they extend. The
   helper `generate` also removes the fingerprints, and its comment says so.

## ADR-0029 review questions

| Artifact                              | One purpose | Rule written once | Links to owners | Name    |
| ------------------------------------- | ----------- | ----------------- | --------------- | ------- |
| `src/profile-output.cts`              | No, before  | No, 3             | Yes             | No, old |
| `src/shell-command-projection.cts`    | No, before  | Yes               | No, 4           | No, old |
| `tests/claude-md.test.cjs`            | Yes         | Yes               | Yes             | No, 2   |
| `map-codebase-instruction-refresh...` | Yes         | Yes               | Yes             | Yes     |
| `docs/CONFIGURATION.md`               | Yes         | No, 5             | Yes             | Yes     |
| Feature page and `docs/FEATURES.md`   | Yes         | No, 5             | Yes             | Yes     |
| Changeset                             | Yes         | No, 5             | Yes             | Yes     |
| Skill `contribute-to-gsd-core`        | Yes         | Yes               | Yes             | Yes     |
| UP-0034                               | Yes         | Yes               | Yes             | Yes     |
| Work plan                             | Yes         | Yes               | Yes             | Yes     |
| PLAN and SUMMARY of this task         | Yes         | Yes               | Yes             | Yes     |

3. The marker prefix is spelled in `updateSection`, `readSection`, `stampSection` and `classifyAutoSection`. The base
   spelled it in several places before.
4. The comment of `markdownWritePrior` names its caller, `generate-claude-md`. It did before the change.
5. The row, REQ-CMDPATH-06 and the changeset each state the rule of `--auto`. The target asks for all three.

"No, before" and "No, old" hold on the base too and belong to the upstream project.

## Behaviour of the verification itself

This run changed only this report. `git status` of U is clean. Nothing was posted or committed.

---

_Verified: 2026-12-27T10:50:16Z_

_Verifier: Claude (gsd-verifier)_
