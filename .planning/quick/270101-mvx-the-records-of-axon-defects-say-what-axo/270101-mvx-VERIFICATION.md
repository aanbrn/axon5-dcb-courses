---
phase: quick-270101-mvx
verified: 2027-01-01T10:26:51Z
status: passed
score: 6/6 must-haves verified
covered_files:
  - ".planning/notes/2026-12-20-full-work-plan-to-phase-4.md"
  - ".planning/quick/270101-mvx-the-records-of-axon-defects-say-what-axo/270101-mvx-PLAN.md"
  - ".planning/quick/270101-mvx-the-records-of-axon-defects-say-what-axo/270101-mvx-SUMMARY.md"
  - "docs/upstream/0002-conflict-diagnosis-completion-exception.md"
  - "docs/upstream/0020-record-component-tag-resolved-twice.md"
  - "docs/upstream/0032-tag-resolver-contract.md"
  - "docs/upstream/0037-axoniq-testcontainer-compile-scope.md"
  - "docs/upstream/0039-conflict-diagnosis-lost-rejection.md"
covered_digest: "v4:sha256:464c0be89f4a3c2a05d852035811f12bc846ff2152d7105e016747b2040dc0a7"
behavior_unverified: 0
overrides_applied: 0
---

# Quick Task 270101-mvx Verification Report

**Task goal:** seven records of Axon defects say which release holds their fix, and UP-0032 is compared with Axon
Framework 5.4.4.

**Verified:** 2027-01-01, at `87470dab88e5fd9faccafc09d2ba121521febbdb`, against `origin/main` (`22f554b3`)

**Status:** passed

**Re-verification:** No gaps to close. The report was first written at `02162ac5` and then brought up to `269a7474`
and `87470dab`, which change only UP-0032.

## Goal Achievement

### Observable Truths

| #   | Truth                                                                                          | Status   |
| --- | ---------------------------------------------------------------------------------------------- | -------- |
| 1   | UP-0032 names 5.4.4 as the first release, the changed cases and what the docs leave open       | VERIFIED |
| 2   | UP-0002, UP-0020 and UP-0039 name 5.5.0-RC1 as the first release with the fix, and not 5.4.4   | VERIFIED |
| 3   | UP-0002 keeps the workaround until the final 5.5.0 and says the fix is untested on Axon Server | VERIFIED |
| 4   | UP-0037 says that the newest release, 5.4.4, still declares the module in compile scope        | VERIFIED |
| 5   | UP-0001 and UP-0004 are unchanged, because no release holds their fix                          | VERIFIED |
| 6   | The Waits table holds no row whose condition is met and still holds the row of UP-0002         | VERIFIED |

**Score:** 6/6

### Evidence per truth

1. **UP-0032.**
   - Release `axon-5.4.4` (2026-12-30) contains the merge `b3bcd99f27` of #5440 (compare API, `behind_by` 0).
   - The probe ran again on the released jars, whose SHA-1 sums equal those of Maven Central, on Temurin 21.0.13.1 and
     Kotlin 2.5.0, with its output in a scratch directory of the verifier. Its 54 cases were compared with the matrix of
     the record itself: only A5, B3, G1, G2 and G8 give other tags (K5 differs in sort order only).
   - The read counts give D1, E1, E3, K12 two reads and F2, F3 three reads of one value in 5.4.4, and one in 5.5.0-RC1.
   - The `@EventTag` Javadoc, the resolver and the guide section were read at `axon-5.4.4`. No further row differs from
     them beyond the four points of the record. The G6 sentence is corrected in the 5.5.0-RC1 Javadoc.
   - The classes `MemberAndValueContractTests` and `EdgeCaseTests` are in the test at the tag, so the Removal criteria
     (documented and tested) are met.
   - Status `fixed-upstream` with `workaround: false` has precedent (UP-0013, UP-0024).
   - The three statements that `269a7474` adds or rewrites were checked. The docs named in "Symptom" are the
     resolver's class Javadoc and those of the annotations and the guide. "Minimal reproduction" and "Root cause"
     are tied to `a43b1e85`, as "Workaround" says too. The probe of the undefined behaviours is of 2026-12-11, and
     of its eight entries 5.4.4 settles five, leaves K4 and K5 open and documents `identity-tostring`.
   - `87470dab` dates the description in "Symptom" to `main` on 2026-12-11. That is true: #5437 merged on 2026-12-29,
     and the guide page has no commit on `main` after 2026-10-15 until 2026-12-28.
2. **First release with the fix.**
   - `fb7b7bbfef`, `e2c31c5cb4` and `d38c9eaba6` are contained in `axon-5.5.0-RC1` and not in `axon-5.4.4`.
   - `ConflictDiagnosingEventStorageEngine` at `axon-5.4.4` has neither the cause chain search nor the marker guard.
   - UP-0002 probe: the wrapped rejection has no conflicting event in 5.4.4 and has one in 5.5.0-RC1.
   - UP-0020: 2 reads in 5.4.4 and 1 in 5.5.0-RC1, `CourseCreated` tags equal, `UpperCased` keeps the accessor value.
   - UP-0039: both cases of the issue, JPA on H2, lose the rejection in 5.4.4 and end in it in 5.5.0-RC1.
3. **UP-0002.** #5423 says "Not tested against a real Axon Server". `axon-server-connector` ends at 5.4.4 on Maven
   Central. The `UPSTREAM: UP-0002` marker is still in `DecisionCaptureEngine.kt`.
4. **UP-0037.** The published POM of `axoniq-spring-boot-autoconfigure` 5.4.4 and `pom.xml` of `main` at `1b72d03c`
   (its head when read) declare `<scope>compile</scope>`; the lines 246 to 251 are right. Issue #889 is open, in
   Release 5.6.0, with its one comment of 2026-12-23 and no cross-reference.
5. **UP-0001, UP-0004.** Neither is in the diff. #5338 and #5387 are open, in the milestone Release 5.6.0, as both
   Removal criteria say.
6. **Waits table.** The two removed rows wait for nothing: 5.4.4 meets the UP-0032 row, 5.5.0-RC1 the UP-0039 row. The
   rows of UP-0002 and of UP-0018, UP-0021 and UP-0026 agree with those records after #421: each removal waits for the
   final 5.5.0 (UP-0021 through UP-0026). No pending todo contradicts a changed record.

### Artifacts and Key Links

- `verify.artifacts`: 5 of 5 passed. `verify.key-links`: 2 of 2 verified.
- The patch of the plan reverse-applied at `02162ac5`. Since `269a7474` it does not on UP-0032, which SUMMARY.md
  records as a deviation. The branch changes the six files and the task directory only.

### Review questions of ADR-0029

| Artifact                            | Purpose | One owner | Links | Name | Place |
| ----------------------------------- | ------- | --------- | ----- | ---- | ----- |
| UP-0002, UP-0020, UP-0037, UP-0039  | yes     | yes       | yes   | yes  | yes   |
| UP-0032                             | yes     | yes       | yes   | yes  | yes   |
| Work plan note                      | yes     | yes       | yes   | yes  | yes   |
| PLAN.md and SUMMARY.md of this task | yes     | yes       | yes   | yes  | yes   |

Question 5 for the one new section, the comparison in UP-0032: the places compared are the classification rows (read by
whoever checks one case, and tied to commit `a43b1e85`), "How to verify removal" (a procedure, not results) and the
dated sections at the end (the history of the record). The new section follows the merge section, which ended with what
the record waited for, and UP-0018 and UP-0026 keep a dated release state the same way. UP-0032 repeats one fact of
UP-0020 (5.5.0-RC1 reads a value once) in one line with a link. No code changes.

### Behavioral Spot-Checks and Probes

The behaviour claims of the records are covered by the probe runs above. The repository declares no `probe-*.sh` for
this task. The orchestrator reports that `checkUpstreamRecords`, `spotlessCheck` and the lint without the shell
tests (19 of 19) passed on `87470dab`; they were not repeated.

### Requirements Coverage

UPS-01 and UPS-03 (the ids of the plan): satisfied for the scope of this task. Each changed record keeps its links, and
nothing was published.

### Anti-Patterns Found

No debt marker in a changed file. No added sentence credits the author with a recommendation.

### Findings (none blocks the goal)

The findings on UP-0032 are fixed: three in `269a7474` and the one on the meta-annotations of "Symptom" in
`87470dab`. Nothing is wrong in the records. The infos that remain:

- Info: the guide section at `axon-5.5.0-RC1` lacks the sentences on arrays, `Optional`, enum constants and a `null`
  `toString()` that 5.4.4 has (confirmed by a diff). Only SUMMARY.md holds this; no record or todo does.
- Info: how the probe ran against the releases (a harness of its own on the released jars, Temurin 21) is written in
  PLAN.md only, and its sources are in the scratch directory `mvx/` that the plan lets the orchestrator delete.
- Info: that a release candidate counts as a released version for ADR-0013 is a plan decision, consistent with UP-0018
  and UP-0026; ADR-0013 does not say it.
- Info: verify command 8 of the plan (the shell test lint step) was not run by the executor; no script changes.

### Not checked

- The removal test of UP-0002 against a real Axon Server (the record says it has not run).
- The rendered guide and forum pages, and whether Renovate proposes the releases.
- `checkUpstreamRecords`, `spotlessCheck`, the lint and Qodana (see above; no code changes).

### Human Verification Required

None.

---

_Verifier: Claude (gsd-verifier)_
