---
phase: quick-270101-hyk
verified: 2027-01-01T06:49:59Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/270101-hyk-the-upstream-records-state-what-happened/270101-hyk-PLAN.md"
  - ".planning/quick/270101-hyk-the-upstream-records-state-what-happened/270101-hyk-SUMMARY.md"
  - ".planning/todos/pending/2026-12-24-check-the-gsd-records-whose-fixes-wait-for-a-gsd-release.md"
  - "docs/upstream/0004-tag-resolver-value-classes.md"
  - "docs/upstream/0036-gsd-quick-validate-default.md"
  - "docs/upstream/0041-gsd-quick-batch-missing-completed-section.md"
covered_digest: "v4:sha256:d4cd683d8bcc98179abd883ec532c3a333a55aac362992b4aab9cd3f8c4b5ad9"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: human_needed
  previous_score: 8/8
  gaps_closed: []
  gaps_remaining: []
  regressions: []
---

# Quick task 270101-hyk: verification report

**Goal:** the upstream records state what happened on GitHub up to 2027-01-01.
**Verified:** 2027-01-01T06:49:59Z, on `0db99c77`.
**Status:** passed.
**Re-verification:** yes, of the commit that answers the three warnings of the first pass on `a616b2d1`, and then to record
the author's confirmation.

No must-have failed, the three warnings of the first pass are closed, and the one human item, the confirmation that
ADR-0030 asks for, is closed too (section "Human verification").

## Human verification

One item, closed on 2027-01-01.

| Item                                                                             | Result    |
| -------------------------------------------------------------------------------- | --------- |
| The changed sections Contract and Local CodeRabbit review of UP-0004 and UP-0036 | Confirmed |

The orchestrator relayed the answer of the author, given in the chat of the main session; this verification did not see
that chat. Asked "Do you confirm the sections Contract and Local CodeRabbit review in the records UP-0004 and
UP-0036?", with these sections before and after open in the IDE, the author wrote "Yes, I confirm". Neither record
changed since `0db99c77`.

## Observable truths

| #   | Truth                                                      | Status   | Evidence                                                                                                        |
| --- | ---------------------------------------------------------- | -------- | --------------------------------------------------------------------------------------------------------------- |
| 1   | UP-0036 states the review, the five commits, checks, reply | VERIFIED | Section "Second review", against review 6576903840, the clone, the suite logs and the live pull request         |
| 2   | UP-0036 Contract: `--skip-validate` counts before the text | VERIFIED | Contract bullets and "Change of the contract"; no Limit bullet is left; `leadingSwitches` and `quick.md` match  |
| 3   | UP-0004 states the review, the change and who is awaited   | VERIFIED | Section "Review ... by `smcvb`", against review 6572244689, the five replies and the live review requests       |
| 4   | UP-0004 Contract names `valueReaderOf` and `b87991de24`    | VERIFIED | Contract section; the head is live; the quoted guide sentence is at line 73 of the guide at that commit         |
| 5   | Published bodies and comment are word for word             | VERIFIED | Compared with the live bodies of #7675 and #5387 and comment 8246922693: all three are equal                    |
| 6   | UP-0041 alone reproduces, finds the report, checks a fix   | VERIFIED | Reproduction run with GSD 1.25.0 in an empty scratch directory, removed afterwards                              |
| 7   | The todo brings UP-0041 back and says what is merged       | VERIFIED | Files list and paragraph; the six pull requests are in v1.26.0 and #8151 is open                      |
| 8   | No row of the work plan waits for a review that has come   | VERIFIED | UG7, U2 and A2 rows; a search for the reviewers and pull request numbers found no other waiting row             |

**Score:** 8/8.

## Warnings of the first pass

`0db99c77` changes three files by these sentences and nothing else. Each was read again against the source of the first
pass. All three are closed.

| #   | Warning                                                         | Now                                                                                              | Result |
| --- | --------------------------------------------------------------- | ------------------------------------------------------------------------------------------------ | ------ |
| W1  | The todo said that six released fixes wait for a GSD release    | Not in the pinned release; the six are in v1.26.0 of 2026-12-26, UP-0041 has an open fix         | closed |
| W2  | UP-0004 said "no open question" and asked one                   | None on the intent of a core behaviour; MateuszNaKodach is asked about the new hook              | closed |
| W3  | The design bullet of UP-0036 did not know of the position rule  | Since `422f42d3bf` the workflow of `/gsd-quick` decides whether the flag stands before the text  | closed |

The bullet of W3 holds for `/gsd-quick` alone, and that is right: the batch takes `skip_validate` from
`quick-batch parse-args`, so its workflow decides nothing.

### Advisory (new scope, unevidenced)

None.

## Notes, no change needed for this task

- A search for the error text of UP-0041 also returns
  [#3860](https://github.com/open-gsd/gsd-core/issues/3860), closed. The record leaves it out, because its cause is
  another one (a heading with a milestone suffix).
- Outside the five files, the records UP-0025, UP-0027, UP-0028, UP-0029, UP-0031 and UP-0033 still end with "wait for a
  GSD release that contains" their commit. v1.26.0 does. The todo brings them back when Renovate proposes the release,
  from about 2027-01-02T18:28Z.
- No other place in `docs/`, `.planning/notes`, `.planning/todos/pending`, `.planning/ROADMAP.md`, `.planning/STATE.md`
  or `.claude/skills` states an old state of #7675, #5387 or #7888. `.planning/STATE.md` has no row for this task yet.
- The orchestrator sentence of UP-0036 holds: at about 06:36Z the checks of #7675 read 51 pass, 5 skipping and 1 fail,
  which is `Reviewed or maintainer`.

## Sample of claims

| #   | Claim                                                                     | Checked against                              | Result |
| --- | ------------------------------------------------------------------------- | -------------------------------------------- | ------ |
| 1   | trek-e's second review at 17:25:29Z on `3694d053e2`                       | Snapshot of the reviews                      | holds  |
| 2   | "the next round can approve", Finding 1 and Finding 2                     | Review body                                  | holds  |
| 3   | The merge `12b9d07e72` had conflicts in five files                        | `git merge-tree` of its parents              | holds  |
| 4   | `72c6a90cba` takes in #8141, which changed `coverage-matrix.md`           | `git show`, `git merge-tree`                 | holds  |
| 5   | The five commits and what each changes                                    | Snapshot and `git show --stat`               | holds  |
| 6   | REQ-QUICK-11, because `next` has a REQ-QUICK-10                           | `docs/FEATURES.md` of the clone              | holds  |
| 7   | Twelve tests failed on `cbb00b685c`, in the two named areas               | Suite logs and the reflog times              | holds  |
| 8   | 91,687 tests, 91,326 passed, 0 failed, 360 skipped, 1 todo                | Sum of the two shard logs                    | holds  |
| 9   | CI passes on Linux, Windows and macOS except the maintainer check         | `gh pr checks`, live                         | holds  |
| 10  | CodeRabbit ran three times: 48, 48, 51 files and 4, 4, 5 unverified       | Task outputs and logs                        | holds  |
| 11  | Which question came in which CodeRabbit run                               | Questions of the three outputs               | holds  |
| 12  | GSD warns about a `config.json` that it cannot read                       | `init.quick` on a broken config              | holds  |
| 13  | Reply at 05:29:39Z, body at 05:29:37Z, review asked at 05:31:33Z          | Live timeline                                | holds  |
| 14  | #8151 moves to `run start`, which does not know `--skip-validate`         | `src/run-context.cts` at `a8066f298f`        | holds  |
| 15  | The guard exception names three lines that gain a token                   | The test at `72c6a90cba`                     | holds  |
| 16  | `smcvb` at 09:24:25Z on `88e376f211`, with the quoted words               | Snapshot of the reviews                      | holds  |
| 17  | `c5f03d03eb` merges `d94d8f7273`                                          | `git log` of the Axon clone                  | holds  |
| 18  | `b87991de24` differs from `3bb81863ae` only in tests, comments, message   | `git diff` of the two                        | holds  |
| 19  | `boxMethod` and `mangledPart` are `internal` in `common/reflect.kt`       | File at `b87991de24`                         | holds  |
| 20  | Runs 31 to 33: heads, base and finding counts                             | Run logs and `git log`                       | holds  |
| 21  | CI passes on JDK 21 and 25, the public CodeRabbit review skipped          | `gh pr checks`, live                         | holds  |
| 22  | Review asked again at 12:52Z; milestone Release 5.6.0, due 2027-04-15     | Live timeline and pull request               | holds  |
| 23  | #5422 touches the Kotlin extension only in tests for `@InjectEntity`      | Live file list                               | holds  |
| 24  | #7888 opened 2026-12-30 by trek-e, comment at 06:53:17Z on 2026-12-31     | Live issue and comment                       | holds  |
| 25  | #8151 at 21:03:54Z, its quoted words, rows 14 and 15, conflicting         | Live pull request                            | holds  |
| 26  | #6653 closed without a merge on 2026-12-29; its M2 says `next` failed too | Live issue and review 6473022852             | holds  |
| 27  | The four source links of UP-0041 show what the text says                  | Tag `v1.25.0`                                | holds  |
| 28  | 1.26.0 fails in the same way                                              | Source at `v1.26.0` only, not run            | holds  |
| 29  | Three runs in throwaway projects on 2026-12-26                            | The session transcript of that day           | holds  |
| 30  | #8146 open and #2664 closed, and what they are about                      | Live issues                                  | holds  |

## Review questions of ADR-0029, whole artifacts

| Artifact  | 1 purpose | 2 one owner          | 3 links | 4 name | 5 place |
| --------- | --------- | -------------------- | ------- | ------ | ------- |
| UP-0036   | yes       | yes                  | yes     | yes    | yes     |
| UP-0004   | yes       | yes                  | yes     | yes    | yes     |
| UP-0041   | yes       | yes                  | yes     | yes    | yes     |
| Todo      | yes       | yes, with a near-twin | yes    | yes    | yes     |
| Work plan | yes       | yes                  | yes     | yes    | yes     |

- The near-twin: the todo's "the defect may need an issue of its own" and the Removal criteria of UP-0041 say the same
  for two different closures (#8151 and #7888). The todo did the same for UP-0027 and UP-0031 before.
- Placement of what was added: UP-0041 is a record in `docs/upstream/`, beside the other forty. The other place was
  UP-0036, during whose checks the defect was found; ADR-0013 keeps one record for each defect. Its readers arrive from
  the todo and the generated index. The new sections of UP-0004 and UP-0036 stand after the earlier review sections of
  the same records. No code was added.
- ADR-0013 and the template: UP-0041 has the eight keys, the sections in the template's order, `reported` with the
  opening date of the linked issue and a non-empty Prior reports. It has no Contract and no Local CodeRabbit review,
  which is right with no fix of ours.

## Commands

| Command                                                                          | Result                              |
| -------------------------------------------------------------------------------- | ----------------------------------- |
| `git apply -R --check` of the plan's patch, on `a616b2d1`                        | exit 0                              |
| `verify.artifacts`, `verify.key-links`                                           | 3/3, 2/2                            |
| `./gradlew checkUpstreamRecords spotlessCheck --console=plain --no-watch-fs`     | BUILD SUCCESSFUL                    |
| `scripts/lint.sh typos vale editorconfig link-anchors link-cycles`               | 5 passed; 5 vale warnings elsewhere |
| Minimal reproduction of UP-0041, GSD 1.25.0                                      | fails as stated, then passes        |
| Search of the added lines for local paths, e-mail addresses and debt markers     | none                                |
| The plan's check of the published texts, on `0db99c77`                           | nothing missing                     |
| Gradle checks and the five lint steps again, on `0db99c77`                       | both pass                           |

## Not checked

- The author's approvals and decisions of 2026-12-31 and 2027-01-01, and that a comment was proposed and accepted.
- The full local set on `3bb81863ae` (integration tests, coverage, Javadoc, guide build, Qodana), and `lint:ci`, the
  language, changeset, documentation and security checks on `72c6a90cba`.
- The JDK 21 and 25 class unloading program, and a run of GSD 1.26.0.
- That the searches of Prior reports ran with the recorded queries; today's results of two of them were read.
- The full lint and the shell tests, which this verification did not run. The SUMMARY reports the full lint without the
  shell tests, and no script changed.

---

_Verified: 2027-01-01T06:49:59Z_
_Verifier: Claude (gsd-verifier)_
