---
phase: quick-270101-i1o
verified: 2027-01-01T06:57:30Z
status: passed
score: 5/5 must-haves verified
covered_files:
  - .planning/quick/270101-i1o-a-planner-of-a-quick-task-or-a-batch-ite/270101-i1o-PLAN.md
  - .planning/quick/270101-i1o-a-planner-of-a-quick-task-or-a-batch-ite/270101-i1o-SUMMARY.md
  - .planning/todos/completed/2026-12-23-give-quick-planners-one-rule-that-every-verify-gate-fails-it.md
  - .planning/todos/pending/2027-01-01-report-the-verify-gates-of-up-0043-to-gsd.md
  - docs/upstream/0043-gsd-recommended-verify-gates-pass-on-failure.md
covered_digest: "v4:sha256:491783d5245380cf6a207ce710895aee23ce1eee6967b366852d4d6868656d11"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 4/5
  gaps_closed:
    - "The Outcome no longer says that no plan checker report names a shape. It names the two reports, and its trigger is reworded"
  gaps_remaining: []
  regressions: []
---

# Quick task 270101-i1o: Verification Report

**Goal:** it is settled with evidence whether quick planners need a rule that every gate of a verify block fails the
block and names itself. Without a false pass no rule is added, the todo is closed with the numbers, the GSD shortfall
has an upstream record, a pending todo holds its report, and nothing is published.

**Status:** passed, at `dde17bc3` with the SUMMARY as it stands uncommitted. Its section "After the Verification" names
that commit and says which of its statements describe `878569d8`.

**Re-verification:** Yes, after the correction of the one gap.

## Observable truths

| #   | Truth                                                                | Status   | Evidence                                                                                                                                               |
| --- | -------------------------------------------------------------------- | -------- | ------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 1   | The todo is closed without a rule, with numbers and an unknown cause | VERIFIED | The move, the front matter, the numbers and the sentence on the cause are there. The false statement is gone, see Gap 1.                               |
| 2   | The Outcome names the place of the rule                              | VERIFIED | Last paragraph: the entry "Acceptance criteria" of the Working Rules.                                                                                  |
| 3   | UP-0043 records two recommended gates that pass on a missing file    | VERIFIED | Both steps run here in `/bin/bash` 3.2.57, Homebrew bash and zsh 5.9. Without the files each exits 0. With differing values or a finding each exits 1. |
| 4   | Nothing is published, and a pending todo holds the report            | VERIFIED | `status: "open"`, `upstream: []`, `reported: null`, and the new todo is in `pending`.                                                                  |
| 5   | No skill, rule of `.claude/CLAUDE.md` or configuration changes       | VERIFIED | The task and the correction change the three files of the task only.                                                                                    |

**Score:** 5/5 truths verified, none behavior-unverified.

## Gap 1: closed

The first verification, at `978d2a2d`, found the Outcome saying that no plan checker report since 2026-12-24 names one
of the shapes. A pattern search of the subagent transcripts of the 123 plan checker runs found two that name the first:

- **261230-9bo**, agent `a1f810e72a674c097`, a warning: `scripts/lint.sh typos vale | tee "$log"` without pipefail.
- **261230-pv2**, agent `a1d2a5ffd59e754f4`, an info finding: a failing `diff` or `ls` is masked by a passing `lint.sh`.

Both plans were fixed before they ran. The changed sentences, checked at `dde17bc3`:

| Sentence                                                             | Result                                                                                  | Status   |
| -------------------------------------------------------------------- | --------------------------------------------------------------------------------------- | -------- |
| "at least two of its reports since 2026-12-24 name it"               | The two reports above. "At least" fits a search by pattern                              | VERIFIED |
| "Both plans were fixed before they ran"                              | The committed blocks have `set -euo pipefail` and an `&&` chain                         | VERIFIED |
| "the shape has become rare, and the checker stops it without a rule" | Two named reports, and no false pass in the committed plans                             | VERIFIED |
| The trigger of the last paragraph                                    | It no longer fires on the two reports, and it equals the key decision of the SUMMARY    | VERIFIED |
| UP-0043: "`set -e` stops the first gate but not the second"          | Run in bash and zsh without the files: the first gate exits 2, the second 0             | VERIFIED |
| UP-0043: #7315 is about "the planner, the executor and the checker"  | The title of the discussion reads "13 planner/checker/executor friction points"         | VERIFIED |

**"No rule"** is the recommendation of the orchestrator. The orchestrator says that the author confirms it, with these
two reports named, when approving the merge. This report does not record that confirmation.

## Numbers of the Outcome

The five scripts ran from a copy, at `12855039` with `261224`.

| Statement                                             | Result                                                                                | Status   |
| ----------------------------------------------------- | ------------------------------------------------------------------------------------- | -------- |
| 102 quick plans, 845 `<automated>` blocks             | 102 and 845                                                                           | VERIFIED |
| The parser sees hidden failures                       | `control.py` exits 0, with each case under HIDES reported and none under OK           | VERIFIED |
| A later command hides no failed gate                  | 126 candidate blocks with 304 commands read, no gate among them                       | VERIFIED |
| 22 blocks with `grep -c` and `-eq 0`, 20 in zsh       | 22 and 20, the last 261226-qa2, and 261224-lj9 and 261229-sju under `bash -c`         | VERIFIED |
| Every file that the counts read was there             | `files.py`: 23 reads, 0 of a missing file. Each `grep -c` pattern also gives a number | VERIFIED |
| Most blocks with several gates print no name          | About 33 of 329 print one (pattern count)                                             | VERIFIED |
| No summary or verification report says one was missed | Pattern search of the reports since 2026-12-24 found none                             | VERIFIED |
| GSD 1.25.0 installed since 2026-12-20                 | `d2f67d6d`, 2026-12-20, moved `governance/gsd-version`                                | VERIFIED |

Two limits of `measure.py` were closed by reading. It cannot evaluate 12 blocks (11 that its model cannot make pass and
one script built at run time), and its filter drops a command with a variable prefix such as `JAVA_HOME=... ./mvnw`.
Neither hides a gate.

## UP-0043, claim by claim

| Claim                                                  | Evidence                                                                                                                                   | Status   |
| ------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------ | -------- |
| Both gates pass without their files, in bash and zsh   | Exit 0 in all three shells, with the errors on the missing files                                                                           | VERIFIED |
| A `test -f` guard in front makes both fail             | Exit 1 in bash and zsh                                                                                                                     | VERIFIED |
| Without a pipe zsh passes and bash reports an error    | `n=$(wc -l <findings.txt)`: zsh 0, bash 2                                                                                                  | VERIFIED |
| Links and lines at v1.25.0                             | `5365a935` is the tag. Lines 218 to 223 hold the good example, 225 to 228 the guard, and line 265 holds R5                                 | VERIFIED |
| No planner guidance says the last command decides      | Search of the planner files at the tag found no such sentence                                                                              | VERIFIED |
| `next` had the same texts at `65c90e12`                | Same example, guard and R5. `next` has since moved to `543e16fc`, which changes neither file                                               | VERIFIED |
| #1479, #1482, #7276, #7868, #7315                      | States and contents match. #1482 is merged and its commit added the example. #7868 takes in 22 issues, none on these gates                 | VERIFIED |
| No issue, pull request or discussion reports the gates | Searches run again, the first 100 results of each, titles filtered by keyword. None is one of these gates                                  | VERIFIED |
| Workaround: no gate of these two forms passed falsely  | Counted below                                                                                                                              | VERIFIED |

### The Workaround sentence

The saved scripts do not cover these forms, so they were counted with a separate parse of every `test` and `[` command,
`bash -c` scripts included, at the same commit.

- **Two values compared with `=`, `==` or `!=`, both from a substitution or a variable:** 29 blocks. In all but one, an
  earlier gate or a literal keeps both sides from being empty together. The one is 261230-pv4 line 118, where both sides
  would be empty without the pin file. The file was there.
- **A count from `wc` or a pipe into `wc` compared with zero:** 3 blocks. 261225-qlf line 359 guards its file,
  261224-uh3 line 275 reads a log that the block wrote, and 261225-usx line 247 reads two pending todos. Both todos
  were still there when it ran. They moved on 2026-12-29, so the same gate would pass falsely today.

The sentence holds.

## Artifacts and key links

`verify.artifacts` passes 3 of 3 and `verify.key-links` 2 of 2.

## Commands

Run again at `dde17bc3`.

| Command                                                                | Result                                                                   |
| ---------------------------------------------------------------------- | ------------------------------------------------------------------------ |
| `mise x -- ./gradlew checkUpstreamRecords spotlessCheck --no-watch-fs` | BUILD SUCCESSFUL                                                         |
| `scripts/lint.sh typos vale editorconfig link-anchors link-cycles`     | 5 passed. The 5 Vale warnings are in files that this task does not change |

## Requirements

| Requirement | Status    | Evidence                                                                               |
| ----------- | --------- | -------------------------------------------------------------------------------------- |
| UPS-01      | SATISFIED | UP-0043 has its own record with the front matter and sections of ADR-0013              |
| UPS-03      | SATISFIED | Nothing is published, and the pending todo holds the report with the author's approval |

## Records, template and ADR-0029

UP-0043 has the eight keys and the sections of ADR-0013 and the template, no marker, and passes the record check. Prior
reports is not required for `open` and is not empty.

The five review questions of ADR-0029, for each whole artifact:

| Artifact     | One purpose | One owner per rule                                               | Links to owners                | Name | Place                                         |
| ------------ | ----------- | ---------------------------------------------------------------- | ------------------------------ | ---- | --------------------------------------------- |
| UP-0043      | yes         | yes                                                              | yes, it links to upstream only | yes  | yes, beside the other GSD records             |
| Closed todo  | yes         | yes                                                              | yes, it names the record       | yes  | yes, moved to `completed`                     |
| Pending todo | yes         | yes, its Problem sums up the record in one sentence and cites it | yes                            | yes  | yes, `pending`, which UPS-03 work starts from |

No debt marker is in the changed files.

## Other texts that ask for the rule

None in `.planning/notes`, `.planning/todos/pending`, `docs` or `.claude/skills`. `.planning/STATE.md` line 161 still
lists the closed todo, which the orchestrator handles.

## Notes, not gaps

- **"Rare" and "several".** The count of two is a lower bound from a search by pattern. The trigger says "several plans"
  without a number, and the two plans above were each named once.
- **Before the push** the whole `scripts/lint.sh` is still open, as the SUMMARY says.

## Not checked

- A reading of all 123 plan checker reports. They were searched by pattern.
- The full lint, the shell tests and any build beyond the two Gradle tasks.
- The state of each counted file at the moment its gate ran. The commit that added the SUMMARY of the task stands for it.
- The scripts, the GSD links and the issue searches after the correction, which changed nothing that they read.

## Human verification

None.

---

_Verified: 2027-01-01T06:57:30Z_
_Verifier: Claude (gsd-verifier)_
