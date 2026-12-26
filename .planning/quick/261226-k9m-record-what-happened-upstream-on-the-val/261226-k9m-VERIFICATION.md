---
phase: quick-261226-k9m
verified: 2026-12-26T11:20:00Z
status: passed
score: 8/8 must-haves verified
covered_files:
  - ".planning/quick/261226-k9m-record-what-happened-upstream-on-the-val/261226-k9m-PLAN.md"
  - ".planning/quick/261226-k9m-record-what-happened-upstream-on-the-val/261226-k9m-SUMMARY.md"
  - ".planning/todos/completed/2026-12-24-check-and-report-the-kotlin-property-access-strategy-failure.md"
  - ".planning/todos/pending/2026-12-26-check-a-pull-request-for-axonframework-3761-against-stored-t.md"
  - "docs/upstream/0004-tag-resolver-value-classes.md"
covered_digest: "v4:sha256:e1027246d377b6adbd78ecc5be8ae30c9eace38bfa2a3159ea5fd64e01e11418"
behavior_unverified: 0
overrides_applied: 0
re_verification:
  previous_status: gaps_found
  previous_score: 7/8
  gaps_closed:
    - "UP-0004 holds the two ideas that were probed and not proposed, each with its cost and what was not probed"
  gaps_remaining: []
  regressions: []
---

# Quick task 261226-k9m Verification Report

**Goal:** The records tell what happened in AxonIQ/AxonFramework on the value-class ids up to 2026-12-26, and only that.
**Verified:** 2026-12-26, lane at `c2b85539`
**Status:** passed, nothing open
**Re-verification:** Yes, after the fix commit `c2b85539`, which amends `4a635465`

## Goal Achievement

### Observable Truths

| #   | Truth                                                              | Status   | Evidence                                                                                                                                                      |
| --- | ------------------------------------------------------------------ | -------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | New description of #5387, its review, relation to #3761, two gaps  | VERIFIED | Initial run: equal to the live body without the CodeRabbit notes. Passage unchanged by the fix                                                                 |
| 2   | Answer on #5421, the reply, no last pass, condition to return      | VERIFIED | Initial run: equal to the live reply. Passage unchanged by the fix                                                                                             |
| 3   | Last draft on #3761, unpublished, objection, condition as proposal | VERIFIED | The draft fence still has the SHA-256 of the plan. The sentences around it changed (F-2, F-3)                                                                  |
| 4   | Two ideas, each with cost and what was not probed                  | VERIFIED | The new "Not probed" sentence matches `failfast-probe-report.md`: Spring Boot timing, custom definition, declarative module, the `@TargetEntityId` value path |
| 5   | Superseded passages say so; no separate warning is still asked for | VERIFIED | The block check of the plan exits 0                                                                                                                            |
| 6   | One pending todo waits for #3761 and probes before any comment     | VERIFIED | Unchanged; the record names it by its file name, which is unique in the repository                                                                             |
| 7   | The property access todo is completed, with why #4995 settles it   | VERIFIED | Unchanged since the initial run                                                                                                                                |
| 8   | Work plan rows name the conditions and the scope of U2             | VERIFIED | Unchanged since the initial run                                                                                                                                |

**Score:** 8/8 truths verified

### Checks Repeated on the Fix Commit

| Check                                                                                     | Result           |
| ----------------------------------------------------------------------------------------- | ---------------- |
| `mise x -- ./gradlew spotlessCheck checkUpstreamRecords --console=plain`                  | BUILD SUCCESSFUL |
| `mise x -- scripts/lint.sh typos vale editorconfig latin-script link-cycles link-anchors` | 6 passed         |
| Draft hash command of Task 2 and block check of Task 3                                    | exit 0           |
| `verify.artifacts` and `verify.key-links`                                                 | 4/4 and 3/3      |

The full `scripts/lint.sh` was not run, as instructed.

### Findings

| #   | State          | Severity | Finding                                                                                                                    |
| --- | -------------- | -------- | -------------------------------------------------------------------------------------------------------------------------- |
| F-1 | Resolved       | -        | The second idea now says what was not probed                                                                               |
| F-2 | Resolved       | -        | The record names both resolvers: the table used the one of core, and what the draft says about #5387 used the one of #5387 |
| F-3 | Resolved       | -        | The record names the todo without its folder, so moving the file leaves nothing stale. The other half is withdrawn (below) |
| F-4 | Accepted as is | INFO     | Some added prose lines are over 120 columns, and no check measures it                                                      |
| F-5 | Accepted as is | INFO     | The statements on the author's objection and knowledge come from the session with the author                               |
| F-6 | Accepted as is | INFO     | The `comment` and `ideas` blocks of the PLAN no longer match the record. The PLAN stays as history                         |

**F-2.** The sentence "What the draft says about #5387 comes from runs with the resolver of #5387." agrees with claims 5
and 6 of `opus-fact7-review.md`. The draft names #5387 only in the two paragraphs after its two runs. The amended commit
differs from `4a635465` in that sentence and its line wrapping alone.

**Withdrawn part of F-3.** The initial report said that the record and the todo pointing to each other fails question 3
of ADR-0029. That was wrong: by rule 4 of that ADR, a link out of a record is a reason citation and not a dependency.
Only the stale path was a defect.

### ADR-0029 Review Questions

| Artifact                 | 1. One purpose | 2. Rules only here                                                                         | 3. Links to owners only     | 4. Name states purpose |
| ------------------------ | -------------- | ------------------------------------------------------------------------------------------ | --------------------------- | ---------------------- |
| UP-0004                  | Yes            | Yes; the condition on #3761 is told as history, and the published texts are its own record | Yes; a record cites reasons | Yes                    |
| New todo                 | Yes            | Yes; it owns the check and cites the record for draft and results                          | Yes                         | Yes                    |
| Completed todo           | Yes            | Yes                                                                                        | Yes                         | Yes                    |
| Work plan (changed rows) | Yes            | Yes; its waits table repeats each condition by its existing design                         | Yes                         | Yes                    |

### Human Verification Required

None. The proposed severity `minor` of the new todo is already with the author.

---

_Verifier: Claude (gsd-verifier)_
