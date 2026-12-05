---
phase: quick-261202-vo2
plan: 01
subsystem: upstream-contribution
tags: [upstream, axon-framework, kotlin, property-access, jmh, pull-request-preparation]
requires:
  - phase: quick-261202-r60
    provides: JMH method, the m2 numbers of the pull request body and the helper scripts
provides:
  - "Control review findings 1 to 5 of the UP-0004 pull request branch fixed (code, tests, body)"
  - "Branch synced onto upstream/main 1f080bdd91 and fully re-verified (unpublished)"
  - "UP-0004 record with the Control review and Final sync paragraphs and the final Target note"
affects: [UP-0004 final review (ADR-0013 step 6), publication (step 7)]
key-files:
  created: []
  modified:
    - docs/upstream/0004-tag-resolver-value-classes.md
decisions:
  - "D-01 to D-07 as planned (see Decisions for the Author)"
metrics:
  tasks: 3
  commits: 1
  plan_head_before: 6ce9b196370a72156a8ec4b8459ab202ebc72fc1
  plan_head_after: 3fa59f2b8e38a383e58983af6cead03da8009b5d
status: complete
actuals:
  tokens: 0
  tasks: 3
  commits: 1
---

# Phase quick-261202-vo2 Plan 01: Fix the control review findings on the UP-0004 branch and sync it Summary

The five control review findings are fixed (the Kotlin strategy's exception behaviour now equals `kotlin-reflect` on both
read paths, proven test-first; the fast path has a guarding test; the body is accurate and offers the JMH benchmark on
request), the fix lives in commit 4, and the branch is rebased without conflict and patch-identical onto the current
`upstream/main` `1f080bdd91` and fully re-verified. Nothing is published.

The `actuals.tokens` value is 0 because no `estimate` token scale was measured for this resumed run; the plan carried an
estimate of 180000 tokens and the figure would not be a measurement.

## Resume

The plan was started on 2026-12-02 by an executor that the orchestrator stopped when the usage limit ran out. This run
resumed it on 2026-12-04 in a fresh worktree of this repository (no commit of the first run exists here; its work lives
in the AxonFramework clone and in `/Users/afanasyev/.cache/af-5328/evidence/vo2/`).

Reused after verification:

- Task 1 (control review findings 1 to 3, tests first, one fixup folded into commit 4): the plan's Task 1 verify block
  was run against the recorded evidence (`ALLPASS`): old head `29ac5ccabd`, pre-rebase head `e1d0dffdc5`, new head `N1`
  `8892ceeb99`; red run `test-red.log` (exit 1, exactly the `String` getter test and the inaccessible value class test
  failed), green run `test-green.log`, `N1` build and report, the control reviewer's probes `ctl1-n1.log` and
  `ctl2-n1.log` (the getter's `IllegalAccessException` as is, `IllegalCallableAccessException` for the inaccessible value
  class property through the public constructor, five `through kotlin-reflect: false` lines). The fix diff of commit 4
  was read: `unwrapInvocationTarget { callableAccess { getter.invoke(target) } }` in `memberReaderOf` and in `readingOf`,
  `callableAccess { field.get(target) }` for the field reads, `box-impl` call unchanged, KDoc updated; only the two Kotlin
  files changed.
- The probe and harness sources copied by the first run (hiding, getter, JMH `kt` and `java`, reviewer probes) were
  checked byte-equal to their originals.

Not reused: everything the first run produced after the fetch of 2026-12-02 (Task 2 B to D, the interrupted step E).
When this run fetched `upstream/main` first (Task 2 A), it had moved from `0aaf78b8e3` to `1f080bdd91`, so the sync, the
builds, the probes and the reproduction of 2026-12-02 no longer described the final sync. Those files were moved, not
deleted, to `/Users/afanasyev/.cache/af-5328/evidence/vo2/superseded-2026-12-02/` (the interrupted
`jmh-rc-21-base-ext-r1.json` and `.log` included), and Task 2 was redone from step A on `1f080bdd91`.

## Performance

Task 1 and 2 evidence lives outside the repository under `/Users/afanasyev/.cache/af-5328/evidence/vo2/`; this repository
changed in one file.

## What was done

### Task 1 (tracer, reused): fix, tests, fixup into commit 4

- Four tests in `KotlinReflectPropertyAccessStrategyTest` (40 `@Test` after, 36 before): the getter's
  `IllegalAccessException` for a `String` property and a value class property, the inaccessible value class property
  through the public constructor (backing field only and private getter), and the fast path for public, private,
  internal, protected and inherited properties with the `kProperty.call` control. Red on `29ac5ccabd`: exactly the `String`
  getter test and the inaccessible value class test.
- One `fixup!` of the two Kotlin files (`K/fix-kind.txt`: `fixup`), message of commit 4 unchanged (its two exception
  statements become true); `rebase --autosquash` on `24867d5533`; commits 1 to 3 keep their SHAs and trees, range-diff `!`
  only for commit 4.
- Heads: `N` `29ac5ccabd`, pre-rebase `e1d0dffdc5`, `N1` `8892ceeb99`.

### Task 2 (redone on `1f080bdd91`): fetch, sync, re-verification, JMH re-check

- Fetch: `upstream/main` moved `0aaf78b8e3` to `1f080bdd91`. Since `24867d5533` it changed 50 files (repeated handler
  annotations and the `@MetadataValue` parameter check in `messaging`/`eventsourcing`/`modelling`, snapshot docs,
  `SnapshottingEntityLifecycleHandler`, `CommandExecutionException`, `QueryExecutionException`); none of the 17 files of
  the branch. `ls-remote` of `origin` for `refs/heads/enhancement/5328/*`: empty (also at the end).
- #4995 read with GET only: `PR open true false fcd62f6b8181aaf2ae8999d98d127eaac61fe9b9`, 2 comments, 1 review, as at
  planning.
- Sync: `git rebase 1f080bdd915bd2744cbe486dd46a9f7e64fcf9a0` without conflict; `HEAD~7` = `1f080bdd91`; messages
  byte-equal; `range-diff` `U..N1` against `UM..HEAD`: seven of seven `=`; changed files still exactly the 17.

| # | Before (`N1` line) | After sync | Subject |
| - | ------------------ | ---------- | ------- |
| 1 | `fc56f9c08e` | `686086abee` | Let KotlinReflectPropertyAccessStrategy defer to other strategies |
| 2 | `aadf38ba92` | `84cf2adc63` | Make public fields of non-public types readable |
| 3 | `0153ce78ea` | `c268005094` | Ignore static methods as property accessors |
| 4 | `b323fd6910` | `62426ef87b` | Read private and value class properties in the Kotlin strategy |
| 5 | `eb9e330491` | `7e43d0fa8c` | Read tagged fields through the PropertyAccessStrategy |
| 6 | `8daf76991e` | `2d99c516e0` | Verify how tagged Kotlin properties are read |
| 7 | `8892ceeb99` | `c3ecd4a9cb` | Document how tagged fields and properties are read |

- Builds: base (`X` at `1f080bdd91`) and head (`W`) `clean package -DskipTests` with the build classpath: BUILD SUCCESS,
  no `~/.m2` Axon jar on either classpath, 6 reactor entries each.
- Probes on the synced head: hiding 12 `CASE` lines and getter 6 `CASE` lines, with and without the extension, equal to
  the earlier `pwi` evidence; the six tag checks (Temurin 21 and 25) equal to r60's `PAYLOAD` lines (value class tagged
  `course_c-1` only with the extension on the branch).
- Reproduction: base 2 `MISMATCH` (exit 2), head 2 `MATCH` (exit 0), head without the extension 2 `MISMATCH` (exit 2).
- Each commit alone (`verify -DskipTests` with `checkstyle`): 7 of 7 BUILD SUCCESS.
- `verify` on Temurin 21.0.13.1: BUILD SUCCESS, 8,177 tests, 0 failures, 0 errors, 682 skipped (r60: 8,098 plus the four
  new tests plus tests upstream added in these modules).
- Five changed test classes on Temurin 25.0.5.1: 119 tests, 0 failures (115 plus four).
- Formatter (IntelliJ IDEA 2026.3 with `axon_code_style.xml`): `ADDED_LINES_REFORMATTED_JAVA=10`, `..._UNAPPROVED=0`,
  `..._KOTLIN=0`; formatter diff has no added tab-indented line; the branch has exactly the 9 tab-indented added lines of
  the approved exception.
- Qodana for JVM 2026.3 (`qodana.recommended`, scoped, `--diff-start=1f080bdd91`): `Analysis results: 0 problem detected`.
- JMH re-check (`rc`, Temurin 21 with the extension, four interleaved single-fork rounds, base first in odd rounds, load
  1.45 to 2.49): RESULT `hold`.

| Payload | Side | Body (n=6) | Now (n=4) | Now minus body (99%) | Verdict |
| ------- | ---- | ---------- | --------- | -------------------- | ------- |
| Kotlin property | base | 112.0 +/- 7.7 | 113.8 +/- 12.8 | 1.9 +/- 10.7 | hold |
| Kotlin property | head | 126.1 +/- 1.8 | 125.1 +/- 24.5 | -1.0 +/- 24.6 | hold |
| Kotlin value class | base | 114.9 +/- 7.8 | 116.8 +/- 8.3 | 2.0 +/- 8.4 | hold |
| Kotlin value class | head | 145.9 +/- 8.7 | 147.8 +/- 3.8 | 1.9 +/- 9.1 | hold |

Head minus base within the re-check: Kotlin property 11.3 +/- 21.8 (same), value class 31.0 +/- 7.2 (slower, one of the
three cases the body already explains). `OUTCOME hold`: the body's measurement sentences stay byte-identical; no `m3`.

### Task 3: body, notes, commit

- Body (three edits only, 16 paragraphs unchanged in count): "read through its getter, when it has one, instead of its
  backing field"; one sentence at the end of the numbers paragraph that the JMH benchmark is not included because the
  repository has no JMH setup and is available on request; the commit-4 item names the read through the getter or
  backing field instead of the `call` of `kotlin-reflect`.
- Notes: `updated: "2026-12-04"`, Target with first commit `686086abee`, head `c3ecd4a9cb`, base `1f080bdd91`, "the state
  of the final sync on 2026-12-04", the `Control review on 2026-12-04:` and `Final sync on 2026-12-04:` paragraphs after
  the second cost table and before the Publication note.
- `REVIEW-BRIEF.md` unchanged (blob `d945076fad`): it names no SHA, base or head.
- Task 3 verify block: `ALLPASS` (Vale, typos, editorconfig-checker, `checkUpstreamRecords`, `spotlessCheck`, body
  structure gates). Task 2's verify block re-run after Task 3: `ALLPASS`.
- Commit `3fa59f2` `docs(quick-261202-vo2): fix the control review findings and record the final sync of the UP-0004 pull
  request draft`.

## Deviations from Plan

**1. [Rule 3 - Blocking] Upstream moved before the resumed run reached Task 2 A**
- **Found during:** resume verification (the first run's `upstream.txt` held `0aaf78b8e3`).
- **Issue:** the `fetch` of Task 2 A returned `1f080bdd91`; the sync and its re-verification of 2026-12-02 on `0aaf78b8e3`
  would not have been the final sync the plan requires.
- **Fix:** moved the first run's Task 2 evidence to `evidence/vo2/superseded-2026-12-02/` and redid Task 2 A to J, and the
  JMH re-check, on `1f080bdd91`. The record says so in the Final sync paragraph.
- **Commit:** record commit `3fa59f2`.

**2. [Rule 3 - Blocking] Pre-sync head is the first run's synced head, not `N1`**
- **Issue:** `W` stood on the first run's synced head `781c0f160c` (7 commits on `0aaf78b8e3`), not on `N1`.
- **Fix:** `git rebase 1f080bdd91` from there replays exactly the same seven commits (they are the only ones not in
  upstream); `L/pre-sync-head.txt` holds `781c0f160c`; the `range-diff` compares the `U..N1` range with `UM..HEAD`
  (`N1` stays reachable by SHA), seven of seven `=`. The literal check `pre-sync-head == N1` in Task 2's verify was
  replaced by `== 781c0f160c`; every other clause ran as written.

**3. [Rule 1 - Bug] Helper scripts of the first run had the old base hard-coded**
- `qodana.sh` (`--diff-start=0aaf78b8e3...`) and `format-append.sh` (a label) now read the base from
  `cap/upstream.txt`; Qodana's log shows `--diff-start=1f080bdd91...`.

**4. Process slips, no effect on the result**
- The first base-build used five modules (`-pl PL`) instead of the plan's `-pl KM`; the logs were overwritten by the run
  the plan specifies.
- The build of commit 1 ran concurrently with a checkout of `X` (two tool calls in one block); the result was discarded
  and commit 1 rebuilt on its own, sequentially.
- The Task 1 verify could not be run live (the captures it reads describe the state after Task 1); it was run against the
  recorded captures. `cap/refs.txt` and `cap/worktrees.txt` were overwritten by Task 2 J, as the plan prescribes.
- The two new record paragraphs were wrapped and reflowed with a `python3 -I` script, the three body edits with the Edit
  tool.
- The date in `Control review on 2026-12-04:` is the date of the log entry; the fix and its evidence are dated
  2026-12-02 in the paragraph.

## Decisions for the Author (D-01 to D-07)

- D-01 Nesting: `unwrapInvocationTarget { callableAccess { getter.invoke(target) } }` on every reflective getter read;
  `Method.invoke` wraps the getter's own exceptions in `InvocationTargetException`, so only the access failure becomes an
  `IllegalCallableAccessException`, as in `kotlin-reflect`.
- D-02 Value class reader: guarded getter and field reads; `box-impl` call stays unguarded because `BOX_IMPL` only returns
  an accessible `box-impl`.
- D-03 Four tests, red on T1 and T3 only.
- D-04 One `fixup!` into commit 4, message unchanged (both exception statements became true).
- D-05 Benchmark offered on request, not included: the repository has no JMH module or dependency; including it would be
  build infrastructure beyond the fix, and a gist would be a publication outside the approval gate.
- D-06 JMH re-check held; no re-measurement.
- D-07 Record: body edits limited to the three; Target, Control review and Final sync paragraphs added; brief unchanged.

## Known Stubs

None.

## Threat Flags

None. No push, no GitHub write (GET only for #4995), no branch other than `enhancement/5328/event-tag-property-access`
changed; the six other refs, the main working tree, the af-5350 and af-qodana worktrees and `review6-todo.md` match their
planning checksums (gated in Task 2's verify).

## Next

The final review by a fresh agent (ADR-0013 step 6) follows; publication (step 7) only after the author approves the
final diff and text. The branch `enhancement/5328/event-tag-property-access` in `/Users/afanasyev/Development/AxonFramework`
is at `c3ecd4a9cb2c7f0c222b816af7ed8cf63e80e9ec`, not pushed, with no upstream tracking.

## Self-Check: PASSED

- Record `docs/upstream/0004-tag-resolver-value-classes.md` modified and committed in `3fa59f2`.
- Clone head `c3ecd4a9cb` equals line 7 of `cap/shas-s.txt`; evidence files named above exist.
