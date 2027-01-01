---
phase: quick-270101-mvx
plan: 01
subsystem: docs
tags: [axon, upstream-records, releases]

requires: []
provides:
  - The records of Axon defects name the first release with their fix
  - UP-0032 compared with the release Axon Framework 5.4.4
affects: [G1 and the workaround of UP-0002]

actuals:
  tokens: 3217
  tasks: 1
  commits: 1
plan_head_before: 0269341566ee3c2b258a665faa2f5caab00c55fb
plan_head_after: 6026fd523b245413501176cca4edee912f673455

tech-stack:
  added: []
  patterns: []

key-files:
  created: []
  modified:
    - docs/upstream/0002-conflict-diagnosis-completion-exception.md
    - docs/upstream/0020-record-component-tag-resolved-twice.md
    - docs/upstream/0032-tag-resolver-contract.md
    - docs/upstream/0037-axoniq-testcontainer-compile-scope.md
    - docs/upstream/0039-conflict-diagnosis-lost-rejection.md
    - .planning/notes/2026-12-20-full-work-plan-to-phase-4.md

key-decisions:
  - "A release candidate counts as a released version for fixed-upstream; the removal of a workaround waits for the final 5.5.0 (plan decision)"

patterns-established: []

requirements-completed: [UPS-01, UPS-03]

coverage:
  - id: D1
    description: "UP-0002, UP-0020 and UP-0039 are fixed-upstream and name 5.5.0-RC1 as the first release with the fix, not contained in 5.4.4"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "gh api repos/AxonIQ/AxonFramework/compare/<commit>...<tag> for fb7b7bbfef, e2c31c5cb4, d38c9eaba6"
        status: pass
      - kind: other
        ref: "rerun of mvx/probe02, mvx/probe20 and mvx/jpa39 on 5.4.4 and 5.5.0-RC1"
        status: pass
    human_judgment: false
  - id: D2
    description: "UP-0032 is fixed-upstream and compares its record with 5.4.4, with what the docs leave open"
    requirement: UPS-01
    verification:
      - kind: other
        ref: "the python probe check of the plan (mvx/probe32 on 5.4.3, 5.4.4, 5.5.0-RC1)"
        status: pass
    human_judgment: true
    rationale: "Which points the Javadoc and the guide of 5.4.4 leave open is a reading of prose, which no test asserts"
  - id: D3
    description: "UP-0037 stays reported and names 5.4.4 as the newest release with the defect"
    requirement: UPS-03
    verification:
      - kind: other
        ref: "published POM of axoniq-spring-boot-autoconfigure 5.4.4, pom.xml at 1b72d03c, issue 889 and its timeline"
        status: pass
    human_judgment: false
  - id: D4
    description: "The Waits table has no row for UP-0032 and UP-0039 and keeps the row of the workaround of UP-0002"
    verification:
      - kind: other
        ref: "git apply -R --check records.diff"
        status: pass
    human_judgment: false

duration: about 6min
completed: 2027-01-01
status: complete
---

# Quick Task 270101-mvx: The records of Axon defects say which release holds their fix

**Four Axon records moved to `fixed-upstream` against the releases 5.4.4 and 5.5.0-RC1, UP-0032 was compared with 5.4.4, and 5.4.4 lets no workaround go.**

## Performance

- **Duration:** about 6 min from the patch write (2027-01-01T10:08:50Z); the reading before it was not timed
- **Tasks:** 1 of 1
- **Files modified:** 6
- **Task commit:** `6026fd52`, `docs(upstream): say which Axon release holds each fix (quick task 270101-mvx)`

## The seven records

| Record  | Verdict                                                                                             |
| ------- | --------------------------------------------------------------------------------------------------- |
| UP-0001 | Unchanged, `reported`: #5338 is open, milestone Release 5.6.0                                       |
| UP-0002 | `fixed-upstream`: first release 5.5.0-RC1, not in 5.4.4; the workaround stays until the final 5.5.0 |
| UP-0004 | Unchanged, `reported`: #5387 is open, milestone Release 5.6.0                                       |
| UP-0020 | `fixed-upstream`: first release 5.5.0-RC1, not in 5.4.4                                             |
| UP-0032 | `fixed-upstream`: first release 5.4.4, compared with it                                             |
| UP-0037 | Corrected, `reported`: 5.4.4 is the newest release and still declares the module in compile scope   |
| UP-0039 | `fixed-upstream`: first release 5.5.0-RC1, not in 5.4.4                                             |

- **Workarounds:** 5.4.4 lets none go. Those of UP-0001, UP-0002, UP-0004 and UP-0037 stay. No version and no code changed.
- **What the docs of 5.4.4 leave open in UP-0032:** G6 (a `null` map key is tagged with a key on the annotation;
  the Javadoc of 5.5.0-RC1 corrects the sentence), D1, E1, E3, F2, F3 and K12 (the value is read two or three times;
  5.5.0-RC1 reads it once), K3 to K5 (a Kotlin value class property is tagged as the JVM sees it; #5387 changes this)
  and K10 (an exception for a value class event; a known limit that #5387 does not change).
- **Reminder:** every build now prints the reminder for UP-0002, as for UP-0018, UP-0021 and UP-0026, until the
  workaround goes with the final 5.5.0.

## Review questions of ADR-0029

1. Purpose: each record still covers one defect, and the work plan one plan. Yes.
2. One owner: the new texts link UP-0020 and UP-0004 for their facts and do not repeat them beyond the one line per point. Yes.
3. Links: UP-0032 points to UP-0020 and UP-0004, which own the facts it uses. `link-cycles` passes. Yes.
4. Names: no file or title changed. Yes.
5. Place: the state of a fix stays in Removal criteria (UP-0002, UP-0039) or in the last dated section (UP-0020,
   UP-0037), where each record already kept it. The comparison of UP-0032 is a new dated section after the merge section
   that led to it, read by whoever follows the record to its status. Yes.

## Verification

"Staged" below is the staged tree before the commit, whose content is that of `6026fd52`. The commands, verbatim:

``````bash
# 1. Write the patch (verify 1). Exit 0, on the base 02693415.
P=.planning/quick/270101-mvx-the-records-of-axon-defects-say-what-axo/270101-mvx-PLAN.md; F=/private/tmp/claude-501/s/981678287455/scratchpad/mvx/records.diff; sed -n '/^`````diff records$/,/^`````$/p' "$P" | sed '1d;$d' > "$F"; test -s "$F"

# 2. The tree holds the patch (verify 2). Exit 0, staged and on 6026fd52.
git apply -R --check /private/tmp/claude-501/s/981678287455/scratchpad/mvx/records.diff

# 3. The probe check (verify 3). "the cases that UP-0032 names hold", staged. It reads only mvx/.
P=.planning/quick/270101-mvx-the-records-of-axon-defects-say-what-axo/270101-mvx-PLAN.md; OUT=$(sed -n '/^```python probe$/,/^```$/p' "$P" | sed '1d;$d' | python3 -I -); test "$OUT" = 'the cases that UP-0032 names hold'

# 4. BUILD SUCCESSFUL, staged and on 6026fd52.
mise x -- ./gradlew checkUpstreamRecords spotlessCheck --console=plain --no-watch-fs

# 5. 6 of 6 steps, "lint: all selected steps passed", staged.
env -u GH_TOKEN mise x -- scripts/lint.sh typos vale editorconfig latin-script link-anchors link-cycles

# 6. Exit 0, no output, on 6026fd52.
git diff --exit-code --name-status origin/main...HEAD -- ':(top)' ':(top,exclude)docs/upstream/0002-conflict-diagnosis-completion-exception.md' ':(top,exclude)docs/upstream/0020-record-component-tag-resolved-twice.md' ':(top,exclude)docs/upstream/0032-tag-resolver-contract.md' ':(top,exclude)docs/upstream/0037-axoniq-testcontainer-compile-scope.md' ':(top,exclude)docs/upstream/0039-conflict-diagnosis-lost-rejection.md' ':(top,exclude).planning/notes/2026-12-20-full-work-plan-to-phase-4.md' ':(top,exclude).planning/quick/270101-mvx-the-records-of-axon-defects-say-what-axo/'

# 7. 19 of 19 steps, "lint: all selected steps passed", on 6026fd52.
env -u GH_TOKEN mise x -- scripts/lint.sh --skip shell-tests-and-isolation

# 8. NOT RUN (verify 8): no script changes, as the orchestrator's prompt says.
env -u GH_TOKEN mise x -- scripts/lint.sh shell-tests-and-isolation
``````

Qodana was not run, because no code changed.

Each new statement was also compared with its source, read on 2027-01-01: the two GitHub releases, the containment of
the four merge commits in both tags, the state and milestone of the pull requests, `maven-metadata.xml`, the 404 of the
connector 5.5.0-RC1, the POM and issue of UP-0037, the `@EventTag` Javadoc and guide of both tags, and reruns of the
probes of UP-0002, UP-0020 and UP-0039. All matched.

## Decisions Made

None beyond the planning decisions of the plan.

## Deviations from Plan

**After the verification the orchestrator corrected three sentences of UP-0032** that the verifier named: the Javadoc of
which class is meant, what "no released version was probed" covers, and that the undefined behaviours are those of
2026-12-11. So the patch of the plan no longer reverses on that file, and its check holds for `6026fd52` only.

No auto-fixes: the patch applied as written. Differences from the plan's steps, each from the orchestrator's prompt:

- The shell test lint step was not run (no script changes).
- This summary is not committed; the orchestrator commits it. `.planning/STATE.md`, `ROADMAP.md` and
  `.planning/WINDOWS.md` are untouched.
- The commit ledger file of the executor protocol was not written; the base is the hash that the branch check verified.

## Observation outside the scope

The guide section "Event tagging" at tag `axon-5.5.0-RC1` does not have the sentences on arrays, `Optional`, enum
constants and a `toString()` that returns `null` that it has at `axon-5.4.4`; the Javadoc of `@EventTag` has them at
both. No record claims otherwise, and nothing was changed or published.

## Known Stubs

None.

## User Setup Required

None.

## Self-Check: PASSED

- FOUND: commit `6026fd523b245413501176cca4edee912f673455` is `HEAD` and holds the six files, with no deletion.
- FOUND: this summary in the directory of the task.
