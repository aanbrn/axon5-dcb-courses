---
phase: quick-261230-of1
verified: 2026-12-30T11:14:48Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md
  - .planning/quick/261230-of1-record-the-lost-append-rejection-reporte/261230-of1-PLAN.md
  - .planning/quick/261230-of1-record-the-lost-append-rejection-reporte/261230-of1-SUMMARY.md
  - docs/upstream/0002-conflict-diagnosis-completion-exception.md
  - docs/upstream/0039-conflict-diagnosis-lost-rejection.md
covered_digest: "v4:sha256:afeef4f0bc058c011cbf0fa49d2e74f294bb90a05a70cdc06477df03c3f38f45"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 7/8
  gaps_closed:
    - "What UP-0039 says about upstream code, about this repository and about the test is true and not misleading"
  gaps_remaining: []
  regressions: []
---

# Quick Task 261230-of1: Verification Report

**Goal:** `docs/upstream/0039-conflict-diagnosis-lost-rejection.md` records AxonIQ/AxonFramework#5446 by ADR-0013,
ADR-0030 and the record template; what it says about upstream code, about this repository and about the test logs is
true, and what was only read is marked; its draft is the published text; the fix applies to the class at `04b3deade8`;
UP-0002 and the work plan point to it.

**Status:** passed, with two notes. **Re-verification:** yes, at HEAD `22d54254`, whose commit corrects the gap, the
warning and one note of the first pass at `fdbf9308`.

## Observable truths

| # | Truth (must_haves, then the goal)                    | Status   | Evidence                                |
| - | ---------------------------------------------------- | -------- | --------------------------------------- |
| 1 | Symptom: what a user sees, two cases, why unaffected | VERIFIED | Search of `backend/`, probe logs        |
| 2 | The check accepts `reported` without a workaround    | VERIFIED | BUILD SUCCESSFUL; no marker             |
| 3 | The draft is the title and body of #5446             | VERIFIED | `published` block, exit 0               |
| 4 | Run and read are apart; the diff applies             | VERIFIED | `git apply --check`; equals `fix.patch` |
| 5 | UP-0002 says why UP-0039 is no obstacle              | VERIFIED | Line 114                                |
| 6 | The table of waits names what brings #5446 back      | VERIFIED | Work plan, line 805                     |
| 7 | Statements on upstream, repository and test hold     | VERIFIED | Lines 38 to 43 against the probe test   |
| 8 | Record follows ADR-0013, ADR-0030, the template      | VERIFIED | Keys, sections, permalinks, searches    |

**Score:** 8/8.

## Closed since the first pass

- **Minimal reproduction, lines 38 to 43.** It names the two scenarios that the issue gives and the three that ran in
  the test only, and it says that a handler that loads one or two entities sends the competing command. Both statements
  match `ConflictDiagnosisProbeTest.java`.
- **Contract section, lines 94 to 96.** ADR-0030 asks for the section in every record of "an upstream fix that this
  repository prepares", and the template says to delete it "for a record without such a fix". The record now says that
  the diff proves the cause and is no fix that this repository prepares, and that the section comes with a pull request.
  That fits the wording. ADR-0030 does not define "prepares", so this rests on the stated intent: once a pull request is
  asked for, the section is due.
- **Codex findings, lines 260 and 261.** The list names the full test, which the saved review asks for, so the exception
  on line 270 has its request.

## Difference from the plan, by intention

The `cmp` block of the plan now fails: the record differs from the plan text on lines 38 to 43, 94 to 96 and 260 to 261,
which are the three corrections and nothing else. The SUMMARY describes the record before them. The blocks
`git apply -R --check` and `published` still exit 0.

## What was checked against its source

The first pass checked these; `22d54254` changes none of the statements.

- **Upstream lines.** All seven links, fetched with `gh api`, show what the record says, and the diff applies to the
  class at `04b3deade8`.
- **Test logs** in `~/.cache/af-5327`. The table and the statement on the class before #5423 match them.
- **Issues.** #5446 is still open with no label, milestone, assignee or comment, read again today. The related issues
  and forum topics match, and the seven issue searches found no other report.
- **This repository.** No aggregate-based or JPA engine; tests without a server use the in-memory engine.
- **Not verifiable here.** The searches before the publication, the counts of the Opus fact pass, the approval of the
  author, the dropped issue type and the date of the finding rest on the publishing session. Discussions and forum were
  not searched again.

## ADR-0029 Confirmation

| File    | Purpose | Rules | Links | Name | Place | Note                                                              |
| ------- | ------- | ----- | ----- | ---- | ----- | ----------------------------------------------------------------- |
| UP-0039 | Yes     | Yes   | Yes   | Yes  | Yes   | Beside the other records                                          |
| UP-0002 | Yes     | Yes   | Yes   | Yes  | Yes   | The new line stands where the reader is about to use Axon's class |
| Plan    | Yes     | Yes   | Yes   | Yes  | Yes   | The row stands in the table of waits, after the row of #5338      |

The links between UP-0002 and UP-0039 are citations between records.

## Checks run on HEAD `22d54254`

| Command                                                                  | Result           |
| ------------------------------------------------------------------------ | ---------------- |
| The `git apply -R --check` and `published` blocks of the plan            | exit 0, each     |
| The `cmp` block of the plan                                              | differs, above   |
| `./gradlew checkUpstreamRecords spotlessCheck --no-watch-fs`             | BUILD SUCCESSFUL |
| `scripts/lint.sh typos vale editorconfig link-anchors link-cycles reuse` | 6 steps passed   |

Vale reports 0 errors and 5 warnings, all in files that the change leaves alone. `TBD` on line 869 of the work plan is
a quotation that predates this task, not a debt marker.

## Findings

No gap and no warning is open.

- **Note, predates the task, `docs/upstream/0002-...md`, How to verify removal.** It says to delete `diagnose`, which is
  the only way to the repeated read of UP-0015 (`firstEventOf`). UP-0015 says that Axon's class reads once. The new
  line on UP-0039 is correct.
- **Note, related.** The second reply on #5338, quoted in UP-0001, offers a Javadoc sentence that points users to this
  class, and UP-0001 does not mention the defect.

---

_Verifier: Claude (gsd-verifier)_
